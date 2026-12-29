package com.kamalahmed.prayerapp.history

import androidx.room.withTransaction
import com.kamalahmed.prayerapp.core.model.Prayer
import com.kamalahmed.prayerapp.insights.InsightsEngine
import com.kamalahmed.prayerapp.insights.InsightsInput
import com.kamalahmed.prayerapp.insights.InsightsReport
import com.kamalahmed.prayerapp.qada.QadaConfig
import com.kamalahmed.prayerapp.qada.QadaEntry
import com.kamalahmed.prayerapp.qada.QadaPrayer
import com.kamalahmed.prayerapp.qada.QadaRepository
import com.kamalahmed.prayerapp.qada.QadaStats
import com.kamalahmed.prayerapp.tracker.PrayerLog
import com.kamalahmed.prayerapp.tracker.TrackerData
import com.kamalahmed.prayerapp.tracker.TrackerDatabase
import com.kamalahmed.prayerapp.tracker.toTrackerData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HistoryRepository @Inject constructor(private val db: TrackerDatabase) {
    private val dao get() = db.history()

    /** Emits once and again after any change to worship data. */
    val changes: Flow<Unit> = db.invalidationTracker.createFlow(
        "prayer_log", "nafl_item", "nafl_log", "qada_entry", "qada_debt", "qada_config", emitInitialState = true,
    ).map { }

    private fun List<PrayerLog>.safe(): TrackerData = filter { HistoryBuilder.parse(it.date) != null }.toTrackerData()

    suspend fun report(range: HistoryRange, anchor: LocalDate, today: LocalDate, passed: List<Prayer>): HistoryReport {
        val span = HistoryRanges.span(range, anchor.coerceAtMost(today))
        val (from, to) = HistoryRanges.readWindow(span, today)
        val input = db.withTransaction {
            val t = today.toString()
            val first = HistoryBuilder.parse(dao.firstPrayerDay(t))
            val complete = dao.completeDays(t).mapNotNull(HistoryBuilder::parse)
            val edge = dao.prayers(HistoryBuilder.edgeStart(complete.toSet(), today).toString(), t).safe()
            val qada = dao.qada(from.toString(), to.toString()).mapNotNull { r ->
                val d = HistoryBuilder.parse(r.date) ?: return@mapNotNull null
                val p = QadaPrayer.of(r.prayer) ?: return@mapNotNull null
                Triple(d, p, r.total.coerceIn(0, Int.MAX_VALUE.toLong()).toInt())
            }.groupBy { it.first }.mapValues { (_, l) -> l.associate { it.second to it.third } }
            HistoryInput(
                dao.prayers(from.toString(), to.toString()).safe(), db.nafl().items(), dao.nafl(from.toString(), to.toString()),
                qada, today, passed, first, HistoryBuilder.streaks(complete, edge, today, passed, first), qadaReport(today),
            )
        }
        return HistoryBuilder.build(input, range, anchor)
    }

    private suspend fun qadaReport(today: LocalDate) = QadaStats.report(
        dao.qadaDebt(),
        dao.qadaTotals().mapNotNull { r -> QadaPrayer.of(r.prayer)?.let { it to r.total.coerceIn(0, Int.MAX_VALUE.toLong()).toInt() } }.toMap(),
        QadaRepository.parseDays(dao.qadaAllDays()),
        db.qada().config() ?: QadaConfig(), today,
    )

    /** Coach input is limited to the five weeks the engine looks at. */
    suspend fun insights(today: LocalDate, passed: List<Prayer>, nowMs: Long, muted: Set<String>): InsightsReport {
        val from = today.minusDays(COACH_DAYS).toString(); val to = today.toString()
        val input = db.withTransaction {
            val first = HistoryBuilder.parse(dao.firstPrayerDay(to))
            val q = qadaReport(today)
            InsightsInput(
                withFirstDay(dao.prayers(from, to).safe(), first), db.nafl().items(), dao.nafl(from, to),
                dao.qadaDays(from, to).map { QadaEntry(prayer = "DAY", count = it.total.coerceIn(0, Int.MAX_VALUE.toLong()).toInt(), date = it.date, at = 0) },
                today, passed, qadaToday = q.today,
                qadaYesterdaySameTime = db.qada().countOnUntil(today.minusDays(1).toString(), nowMs - 86_400_000L),
                qadaRemaining = q.remaining, qadaGoal = q.goal, muted = muted,
            )
        }
        return InsightsEngine.build(input)
    }

    suspend fun itemStreak(id: String, today: LocalDate): Int =
        HistoryBuilder.itemStreak(dao.itemDays(id, today.toString(), 800).mapNotNull(HistoryBuilder::parse), today)

    companion object {
        const val COACH_DAYS = 36L

        /** Keeps the true first tracked day when only a window of rows was read. */
        fun withFirstDay(data: TrackerData, first: LocalDate?): TrackerData =
            if (first == null || first in data) data else data + (first to emptyMap())
    }
}
