package com.kamalahmed.prayerapp.history

import com.kamalahmed.prayerapp.core.model.Prayer
import com.kamalahmed.prayerapp.nafl.NaflDefaults
import com.kamalahmed.prayerapp.nafl.NaflItem
import com.kamalahmed.prayerapp.nafl.NaflLog
import com.kamalahmed.prayerapp.qada.QadaPrayer
import com.kamalahmed.prayerapp.qada.QadaReport
import com.kamalahmed.prayerapp.tracker.Counts
import com.kamalahmed.prayerapp.tracker.PrayerStatus
import com.kamalahmed.prayerapp.tracker.Stats
import com.kamalahmed.prayerapp.tracker.StreakCalculator
import com.kamalahmed.prayerapp.tracker.StreakRun
import com.kamalahmed.prayerapp.tracker.TrackerData
import java.time.DayOfWeek
import java.time.LocalDate

/** One day's worship, each kind in its own unit. */
data class HistoryDay(
    val date: LocalDate,
    val fard: Counts,
    val statuses: Map<Prayer, PrayerStatus>,
    val sunnah: Int,
    val items: Map<String, Int>,
    val dhikr: Long,
    val quran: Boolean,
    val pages: Int,
    val minutes: Int,
    val qada: Map<QadaPrayer, Int>,
) {
    val qadaTotal: Int get() = qada.values.sum()
    val allFive: Boolean get() = fard.prayed == 5
}

data class HistoryTotals(
    val days: Int = 0,
    val fard: Counts = Counts(),
    val perPrayer: Map<Prayer, Counts> = emptyMap(),
    val fullDays: Int = 0,
    val sunnah: Int = 0,
    /** item id -> (sum of counts, active days) */
    val items: Map<String, ItemTotal> = emptyMap(),
    val dhikr: Long = 0,
    val pages: Int = 0,
    val minutes: Int = 0,
    val quranDays: Int = 0,
    val qada: Map<QadaPrayer, Int> = emptyMap(),
) {
    val qadaTotal: Int get() = qada.values.sum()
    fun item(id: String) = items[id] ?: ItemTotal()
    fun prayer(p: Prayer) = perPrayer[p] ?: Counts()
    val isEmpty get() = fard.due == 0 && items.values.all { it.count == 0L } && qadaTotal == 0
}

data class ItemTotal(val count: Long = 0, val days: Int = 0)

data class HistoryBucket(val start: LocalDate, val end: LocalDate, val totals: HistoryTotals, val elapsed: Boolean)

data class HistoryStreaks(val current: Int = 0, val best: Int = 0, val inRow: Int = 0, val runs: List<StreakRun> = emptyList())

data class HistoryReport(
    val span: HistorySpan,
    val prevSpan: HistorySpan,
    val today: LocalDate,
    val passed: List<Prayer>,
    val firstDay: LocalDate?,
    /** Elapsed days of [span]. */
    val days: List<HistoryDay>,
    val totals: HistoryTotals,
    val previous: HistoryTotals,
    val buckets: List<HistoryBucket>,
    /** The 7 days ending on the selected day (Day view Quran strip). */
    val last7: List<HistoryDay>,
    val sunnahItems: List<NaflItem>,
    val otherItems: List<NaflItem>,
    val counters: List<NaflItem>,
    val quranItem: NaflItem?,
    val streaks: HistoryStreaks,
    val qada: QadaReport?,
    val bestDayOverride: Pair<LocalDate, Int>? = null,
    val quranRunOverride: Int? = null,
    val fardRunOverride: Int? = null,
    val byYearBuckets: Boolean = false,
    val weekdayOverride: Map<Prayer, List<Pair<DayOfWeek, Int?>>>? = null,
) {
    val range get() = span.range
    val sunnahPossible get() = totals.days * 12
    val comparable get() = range != HistoryRange.ALL && !previous.isEmpty
    val bestDay: HistoryDay? get() = days.filter { it.fard.prayed > 0 }
        .maxWithOrNull(compareBy<HistoryDay> { it.fard.prayed }.thenBy { it.fard.onTime }.thenByDescending { it.date })
    val quranRun: Int get() = quranRunOverride ?: longestRun(days) { it.quran }
    val fardRun: Int get() = fardRunOverride ?: longestRun(days) { it.allFive }
    val otherDays: Int get() = otherItems.sumOf { totals.item(it.id).days }
    fun day(d: LocalDate) = days.firstOrNull { it.date == d }

    /** On-time share (0..100) of [p] per weekday; null when that weekday had nothing due. */
    fun weekdayOnTime(p: Prayer): List<Pair<DayOfWeek, Int?>> = weekdayOverride?.get(p) ?: DayOfWeek.entries.map { wd ->
        val c = days.filter { it.date.dayOfWeek == wd }.fold(Counts()) { a, d -> a + countsFor(d, p) }
        wd to if (c.due == 0) null else Math.round(c.onTime * 100f / c.due)
    }

    fun countsFor(d: HistoryDay, p: Prayer): Counts = Stats.dayCounts(mapOf(d.date to d.statuses), d.date, today, passed, firstDay ?: today, p)

    companion object {
        fun <T> longestRun(list: List<T>, test: (T) -> Boolean): Int {
            var n = 0; var best = 0
            list.forEach { n = if (test(it)) n + 1 else 0; best = maxOf(best, n) }
            return best
        }
    }
}

data class HistoryInput(
    val tracker: TrackerData,
    val items: List<NaflItem>,
    val logs: List<NaflLog>,
    val qada: Map<LocalDate, Map<QadaPrayer, Int>>,
    val today: LocalDate,
    val passed: List<Prayer>,
    val firstDay: LocalDate?,
    val streaks: HistoryStreaks = HistoryStreaks(),
    val qadaReport: QadaReport? = null,
)

/** Pure aggregation over a bounded window of rows. */
object HistoryBuilder {
    private val baseline = NaflDefaults.items.filter { it.baseline }.associate { it.id to it.rakaat }

    fun parse(s: String?): LocalDate? = s?.let { try { LocalDate.parse(it) } catch (_: Exception) { null } }

    fun build(input: HistoryInput, range: HistoryRange, anchor: LocalDate): HistoryReport {
        val today = input.today
        val span = HistoryRanges.span(range, anchor.coerceAtMost(today))
        val prev = HistoryRanges.previous(span, today)
        val defs = (NaflDefaults.items.associateBy { it.id } + input.items.associateBy { it.id }).values.sortedBy { it.position }
        val counterIds = defs.filter { it.isCounter }.map { it.id }.toSet()
        val first = input.firstDay?.coerceAtMost(today)
        val logsByDay = input.logs.groupBy { it.date }

        fun day(d: LocalDate): HistoryDay {
            val rows = logsByDay[d.toString()].orEmpty()
            val items = HashMap<String, Int>()
            rows.forEach { l ->
                val c = l.count.coerceIn(0, if (l.itemId in counterIds) 1_000_000 else 10_000)
                if (c > 0) items[l.itemId] = (items[l.itemId] ?: 0) + c
            }
            val q = rows.firstOrNull { it.itemId == "quran" }
            return HistoryDay(
                d, Stats.dayCounts(input.tracker, d, today, input.passed, first ?: today), input.tracker[d].orEmpty(),
                baseline.entries.sumOf { (id, r) -> if ((items[id] ?: 0) > 0) r else 0 }, items,
                items.entries.sumOf { (id, c) -> if (id in counterIds) c.toLong() else 0L },
                (q?.count ?: 0) > 0, q?.pages?.coerceIn(0, 10_000) ?: 0, q?.minutes?.coerceIn(0, 1440) ?: 0,
                input.qada[d].orEmpty().filterValues { it > 0 },
            )
        }
        fun totals(days: List<HistoryDay>): HistoryTotals {
            if (days.isEmpty()) return HistoryTotals()
            val per = Prayer.obligatory.associateWith { p ->
                days.fold(Counts()) { a, d -> a + Stats.dayCounts(input.tracker, d.date, today, input.passed, first ?: today, p) }
            }
            val items = HashMap<String, ItemTotal>()
            val qada = HashMap<QadaPrayer, Int>()
            days.forEach { d ->
                d.items.forEach { (id, c) -> val o = items[id] ?: ItemTotal(); items[id] = ItemTotal(o.count + c, o.days + 1) }
                d.qada.forEach { (p, c) -> qada[p] = (qada[p] ?: 0) + c }
            }
            return HistoryTotals(days.size, days.fold(Counts()) { a, d -> a + d.fard }, per, days.count { it.allFive },
                days.sumOf { it.sunnah }, items, days.sumOf { it.dhikr }, days.sumOf { it.pages }, days.sumOf { it.minutes },
                days.count { it.quran }, qada)
        }
        val days = span.days().takeWhile { !it.isAfter(today) }.map(::day)
        val t = totals(days)
        val p = totals(prev.days().takeWhile { !it.isAfter(today) }.map(::day))
        val buckets = if (range == HistoryRange.DAY) emptyList() else HistoryRanges.buckets(span).map { (s, e) ->
            val inB = days.filter { !it.date.isBefore(s) && !it.date.isAfter(e) }
            HistoryBucket(s, e, totals(inB), inB.isNotEmpty())
        }
        val last7 = if (range == HistoryRange.DAY) (6 downTo 0).map { day(span.start.minusDays(it.toLong())) } else emptyList()
        fun shown(i: NaflItem) = i.enabled || t.item(i.id).count > 0
        return HistoryReport(
            span, prev, today, input.passed, first, days, t, p, buckets, last7,
            defs.filter { it.baseline && shown(it) },
            defs.filter { !it.baseline && !it.isCounter && it.id != "quran" && shown(it) },
            defs.filter { it.isCounter && shown(it) }.sortedByDescending { t.item(it.id).count },
            defs.firstOrNull { it.id == "quran" },
            input.streaks, input.qadaReport,
        )
    }

    /**
     * Lifetime streaks from the aggregated list of complete days plus the few rows around the current run.
     * [edge] must hold today and the day before the current run.
     */
    fun streaks(complete: List<LocalDate>, edge: TrackerData, today: LocalDate, passed: List<Prayer>, firstDay: LocalDate?): HistoryStreaks {
        val set = complete.filter { !it.isAfter(today) }.toSortedSet()
        val runs = ArrayList<StreakRun>()
        var s: LocalDate? = null; var e: LocalDate? = null
        for (d in set) {
            if (e != null && e.plusDays(1) == d) e = d
            else { if (s != null) runs += StreakRun(s, e!!); s = d; e = d }
        }
        if (s != null) runs += StreakRun(s, e!!)
        val current = currentRun(set, today)
        val best = maxOf(runs.maxOfOrNull { it.days } ?: 0, current)
        // Prayer-level streak, same rules as StreakCalculator.
        var inRow = 0
        var day = today
        var list = passed.sortedByDescending { it.ordinal }
        var skip = true
        loop@ while (true) {
            for (p in list) {
                val st = if (day != today && day in set) PrayerStatus.ON_TIME else edge[day]?.get(p)
                if (StreakCalculator.prayed(st)) { inRow++; skip = false }
                else if (st == null && skip) skip = false
                else break@loop
            }
            day = day.minusDays(1)
            if (firstDay == null || day.isBefore(firstDay)) break
            list = Prayer.obligatory.sortedByDescending { it.ordinal }
        }
        return HistoryStreaks(current, best, inRow, runs.reversed())
    }

    fun currentRun(complete: Set<LocalDate>, today: LocalDate): Int {
        var d = if (today in complete) today else today.minusDays(1)
        var n = 0
        while (d in complete) { n++; d = d.minusDays(1) }
        return n
    }

    /** First day that needs raw rows for the prayer-level streak. */
    fun edgeStart(complete: Set<LocalDate>, today: LocalDate): LocalDate {
        val end = if (today in complete) today else today.minusDays(1)
        return end.minusDays(currentRun(complete, today).toLong())
    }

    fun itemStreak(days: List<LocalDate>, today: LocalDate): Int = currentRun(days.toSet(), today)
}
