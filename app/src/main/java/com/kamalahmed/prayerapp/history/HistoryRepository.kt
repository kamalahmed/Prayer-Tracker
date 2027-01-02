package com.kamalahmed.prayerapp.history

import android.content.Context
import androidx.room.withTransaction
import dagger.hilt.android.qualifiers.ApplicationContext
import com.kamalahmed.prayerapp.core.model.Prayer
import com.kamalahmed.prayerapp.nafl.NaflItem
import com.kamalahmed.prayerapp.tracker.Counts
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
class HistoryRepository @Inject constructor(private val db: TrackerDatabase, @ApplicationContext private val context: Context) {
    private val dao get() = db.history()

    /** Emits once and again after any change to worship data. */
    val changes: Flow<Unit> = db.invalidationTracker.createFlow(
        "prayer_log", "nafl_item", "nafl_log", "qada_entry", "qada_debt", "qada_config", emitInitialState = true,
    ).map { }

    private fun List<PrayerLog>.safe(): TrackerData = filter { HistoryBuilder.parse(it.date) != null }.toTrackerData()

    suspend fun report(range: HistoryRange, anchor: LocalDate, today: LocalDate, passed: List<Prayer>): HistoryReport {
        if (range == HistoryRange.ALL) return allTime(today, passed)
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

    private suspend fun allTime(today: LocalDate, passed: List<Prayer>): HistoryReport = db.withTransaction {
        val t = today.toString()
        val all = db.historyAllTime()
        val firstPrayer = HistoryBuilder.parse(dao.firstPrayerDay(t))
        val firstNafl = HistoryBuilder.parse(all.firstNaflDay(t))
        val firstQada = HistoryBuilder.parse(all.firstQadaDay(t))
        val firstLogged = listOfNotNull(firstPrayer, firstNafl, firstQada).minOrNull()
        val install = runCatching {
            val ms = context.packageManager.getPackageInfo(context.packageName, 0).firstInstallTime
            if (ms <= 0L) null else java.time.Instant.ofEpochMilli(ms).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        }.getOrNull()
        val start = AllTimeHistory.startOf(firstLogged, install, today)
        val from = start.toString()
        val defs = (NaflDefaultsItems().associateBy { it.id } + db.nafl().items().associateBy { it.id }).values.sortedBy { it.position }
        val counterIds = defs.filter { it.isCounter }.map { it.id }.toSet()
        val past = all.prayerStatusBefore(from, t)
        val todayRows = all.prayerStatusOn(t)
        val fard = AllTimeHistory.counts(past, todayRows, today, passed, firstPrayer ?: today)
        val per = Prayer.obligatory.associateWith { p -> AllTimeHistory.counts(past, todayRows, today, passed, firstPrayer ?: today, p) }
        val nafl = all.naflTotals(from, t)
        val (items, extra) = AllTimeHistory.itemTotals(nafl, counterIds)
        val qada = all.qadaTotals(from, t).mapNotNull { r -> QadaPrayer.of(r.prayer)?.let { it to r.total.coerceIn(0, Int.MAX_VALUE.toLong()).toInt() } }.toMap()
        val daysCount = (java.time.temporal.ChronoUnit.DAYS.between(start, today) + 1).toInt().coerceAtLeast(1)
        val full = all.fullDays(from, t)
        val totals = HistoryTotals(daysCount, fard, per, full.size, extra.sunnah, items, extra.dhikr, extra.pages, extra.minutes, extra.quranDays, qada)
        val byYear = AllTimeHistory.bucketByYear(start, today)
        val monthRows = all.prayerStatusByMonth(from, t)
        val naflMonths = all.naflByMonth(from, t)
        val qadaMonths = all.qadaByMonth(from, t)
        val buckets = if (byYear) {
            (start.year..today.year).map { y ->
                val s = maxOf(start, LocalDate.of(y, 1, 1))
                val e = minOf(today, LocalDate.of(y, 12, 31))
                HistoryBucket(s, e, bucketTotals(s, e, monthRows, naflMonths, qadaMonths, counterIds, today, passed, firstPrayer ?: today, todayRows), true)
            }
        } else {
            AllTimeHistory.months(start, today).map { ym ->
                val s = maxOf(start, ym.atDay(1))
                val e = minOf(today, ym.atEndOfMonth())
                HistoryBucket(s, e, bucketTotals(s, e, monthRows, naflMonths, qadaMonths, counterIds, today, passed, firstPrayer ?: today, todayRows), true)
            }
        }
        val complete = dao.completeDays(t).mapNotNull(HistoryBuilder::parse)
        val edge = dao.prayers(HistoryBuilder.edgeStart(complete.toSet(), today).toString(), t).safe()
        val streaks = HistoryBuilder.streaks(complete, edge, today, passed, firstPrayer)
        val best = all.bestFardDay(from, t)
        val quranDates = all.quranDays(from, t).mapNotNull(HistoryBuilder::parse)
        val fullDates = full.mapNotNull(HistoryBuilder::parse)
        val weekdays = all.prayerWeekdays(from, t)
        val weekday = Prayer.obligatory.associateWith { p ->
            AllTimeHistory.weekdayOnTime(p, weekdays, today, passed, firstPrayer ?: today)
        }
        fun shown(i: NaflItem) = i.enabled || totals.item(i.id).count > 0
        HistoryReport(
            HistorySpan(HistoryRange.ALL, start, today),
            HistorySpan(HistoryRange.ALL, start, today),
            today, passed, firstPrayer, emptyList(), totals, HistoryTotals(), buckets, emptyList(),
            defs.filter { it.baseline && shown(it) },
            defs.filter { !it.baseline && !it.isCounter && it.id != "quran" && shown(it) },
            defs.filter { it.isCounter && shown(it) }.sortedByDescending { totals.item(it.id).count },
            defs.firstOrNull { it.id == "quran" },
            streaks, qadaReport(today),
            bestDayOverride = best?.let { HistoryBuilder.parse(it.date)?.let { d -> d to it.prayed } },
            quranRunOverride = AllTimeHistory.longestRun(quranDates),
            fardRunOverride = AllTimeHistory.longestRun(fullDates),
            byYearBuckets = byYear,
            weekdayOverride = weekday,
        )
    }

    private fun NaflDefaultsItems() = com.kamalahmed.prayerapp.nafl.NaflDefaults.items

    private fun bucketTotals(
        s: LocalDate, e: LocalDate,
        prayers: List<PrayerMonthCount>, nafl: List<NaflMonthAgg>, qada: List<QadaMonthAgg>,
        counterIds: Set<String>, today: LocalDate, passed: List<Prayer>, firstPrayer: LocalDate,
        todayRows: List<PrayerStatusCount>,
    ): HistoryTotals {
        val months = AllTimeHistory.months(s, e).map { it.toString() }.toSet()
        val rows = prayers.filter { it.ym in months }.map { PrayerStatusCount(it.prayer, it.status, it.n) }
        // Month buckets include today only in the current month. Split is unnecessary if we treat marks as counts
        // and compute due from the calendar, including early marks via the same lifetime rules on this slice.
        val fard = sliceCounts(rows, s, e, today, passed, firstPrayer, todayRows)
        val n = nafl.filter { it.ym in months }.groupBy { it.itemId }.map { (id, list) ->
            NaflItemAgg(id, list.sumOf { it.total }, list.sumOf { it.days }, list.sumOf { it.pages }, list.sumOf { it.minutes })
        }
        val (items, extra) = AllTimeHistory.itemTotals(n, counterIds)
        val qmap = qada.filter { it.ym in months }.mapNotNull { row ->
            QadaPrayer.of(row.prayer)?.let { it to row.total.coerceIn(0, Int.MAX_VALUE.toLong()).toInt() }
        }.groupBy({ it.first }, { it.second }).mapValues { it.value.sum() }
        val days = (java.time.temporal.ChronoUnit.DAYS.between(s, e) + 1).toInt()
        val per = Prayer.obligatory.associateWith { p -> sliceCounts(rows.filter { it.prayer == p.name }, s, e, today, passed, firstPrayer, todayRows, p) }
        return HistoryTotals(days, fard, per, 0, extra.sunnah, items, extra.dhikr, extra.pages, extra.minutes, extra.quranDays, qmap)
    }

    private fun sliceCounts(rows: List<PrayerStatusCount>, s: LocalDate, e: LocalDate, today: LocalDate, passed: List<Prayer>, firstPrayer: LocalDate, todayRows: List<PrayerStatusCount>, only: Prayer? = null): Counts {
        // rows are month aggregates without separating today. Count marks, then add unmarked due prayers in the slice.
        var on = 0; var late = 0; var missedMarked = 0
        val markedBy = HashMap<Prayer, Int>()
        rows.forEach { r ->
            val p = Prayer.entries.firstOrNull { it.name == r.prayer } ?: return@forEach
            when (r.status) {
                "ON_TIME" -> on += r.n
                "LATE" -> late += r.n
                "MISSED" -> missedMarked += r.n
            }
            markedBy[p] = (markedBy[p] ?: 0) + r.n
        }
        var unmarked = 0
        var d = s
        while (!d.isAfter(e)) {
            for (p in Prayer.obligatory) {
                if (only != null && p != only) continue
                if (p in AllTimeHistory.dueOn(d, today, passed, firstPrayer)) unmarked++
            }
            d = d.plusDays(1)
        }
        val marked = on + late + missedMarked
        // A mark entered today before its prayer is due still counts as prayed, but it must not hide an unmarked due prayer.
        val includesToday = !today.isBefore(s) && !today.isAfter(e)
        val early = if (!includesToday) 0 else todayRows.filter { r ->
            val p = Prayer.entries.firstOrNull { it.name == r.prayer }
            p != null && (only == null || p == only) && p !in passed
        }.sumOf { it.n }
        unmarked = (unmarked - (marked - early)).coerceAtLeast(0)
        // Early marks can make marked > due; they still count as prayed.
        return Counts(on, late, missedMarked + unmarked, on + late + missedMarked + unmarked)
    }

    companion object {
        const val COACH_DAYS = 36L

        /** Keeps the true first tracked day when only a window of rows was read. */
        fun withFirstDay(data: TrackerData, first: LocalDate?): TrackerData =
            if (first == null || first in data) data else data + (first to emptyMap())
    }
}
