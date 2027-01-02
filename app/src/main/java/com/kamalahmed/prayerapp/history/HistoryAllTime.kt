package com.kamalahmed.prayerapp.history

import androidx.room.Dao
import androidx.room.Query
import com.kamalahmed.prayerapp.core.model.Prayer
import com.kamalahmed.prayerapp.nafl.NaflDefaults
import com.kamalahmed.prayerapp.tracker.Counts
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

data class PrayerStatusCount(val prayer: String, val status: String, val n: Int)
data class PrayerMonthCount(val ym: String, val prayer: String, val status: String, val n: Int)
data class NaflItemAgg(val itemId: String, val total: Long, val days: Int, val pages: Long, val minutes: Long)
data class NaflMonthAgg(val ym: String, val itemId: String, val total: Long, val days: Int, val pages: Long, val minutes: Long)
data class QadaPrayerAgg(val prayer: String, val total: Long)
data class QadaMonthAgg(val ym: String, val prayer: String, val total: Long)
data class PrayerWeekdayCount(val wd: Int, val prayer: String, val onTime: Int, val todayMarks: Int, val todayOnTime: Int)
data class DayPrayed(val date: String, val prayed: Int)

/** Lifetime aggregates. Every query returns grouped rows, never the raw log. */
@Dao
interface HistoryAllTimeDao {
    @Query("""SELECT prayer, status, COUNT(*) AS n FROM prayer_log
        WHERE date >= :from AND date <= :to AND prayer IN ('FAJR','DHUHR','ASR','MAGHRIB','ISHA')
        GROUP BY prayer, status""")
    suspend fun prayerStatus(from: String, to: String): List<PrayerStatusCount>

    @Query("""SELECT substr(date, 1, 7) AS ym, prayer, status, COUNT(*) AS n FROM prayer_log
        WHERE date >= :from AND date <= :to AND prayer IN ('FAJR','DHUHR','ASR','MAGHRIB','ISHA')
        GROUP BY ym, prayer, status""")
    suspend fun prayerStatusByMonth(from: String, to: String): List<PrayerMonthCount>

    @Query("""SELECT prayer, status, COUNT(*) AS n FROM prayer_log
        WHERE date = :day AND prayer IN ('FAJR','DHUHR','ASR','MAGHRIB','ISHA')
        GROUP BY prayer, status""")
    suspend fun prayerStatusOn(day: String): List<PrayerStatusCount>

    @Query("""SELECT prayer, status, COUNT(*) AS n FROM prayer_log
        WHERE date >= :from AND date < :today AND prayer IN ('FAJR','DHUHR','ASR','MAGHRIB','ISHA')
        GROUP BY prayer, status""")
    suspend fun prayerStatusBefore(from: String, today: String): List<PrayerStatusCount>

    @Query("""SELECT itemId, COALESCE(SUM(count), 0) AS total,
        COALESCE(SUM(CASE WHEN count > 0 THEN 1 ELSE 0 END), 0) AS days,
        COALESCE(SUM(pages), 0) AS pages, COALESCE(SUM(minutes), 0) AS minutes
        FROM nafl_log WHERE date >= :from AND date <= :to GROUP BY itemId""")
    suspend fun naflTotals(from: String, to: String): List<NaflItemAgg>

    @Query("""SELECT substr(date, 1, 7) AS ym, itemId, COALESCE(SUM(count), 0) AS total,
        COALESCE(SUM(CASE WHEN count > 0 THEN 1 ELSE 0 END), 0) AS days,
        COALESCE(SUM(pages), 0) AS pages, COALESCE(SUM(minutes), 0) AS minutes
        FROM nafl_log WHERE date >= :from AND date <= :to GROUP BY ym, itemId""")
    suspend fun naflByMonth(from: String, to: String): List<NaflMonthAgg>

    @Query("SELECT prayer, COALESCE(SUM(count), 0) AS total FROM qada_entry WHERE date >= :from AND date <= :to GROUP BY prayer")
    suspend fun qadaTotals(from: String, to: String): List<QadaPrayerAgg>

    @Query("SELECT substr(date, 1, 7) AS ym, prayer, COALESCE(SUM(count), 0) AS total FROM qada_entry WHERE date >= :from AND date <= :to GROUP BY ym, prayer")
    suspend fun qadaByMonth(from: String, to: String): List<QadaMonthAgg>

    @Query("SELECT MIN(date) FROM nafl_log WHERE date <= :today")
    suspend fun firstNaflDay(today: String): String?

    @Query("SELECT MIN(date) FROM qada_entry WHERE date <= :today")
    suspend fun firstQadaDay(today: String): String?

    @Query("""SELECT date, COUNT(*) AS prayed FROM prayer_log
        WHERE date >= :from AND date <= :to AND status IN ('ON_TIME','LATE')
        AND prayer IN ('FAJR','DHUHR','ASR','MAGHRIB','ISHA')
        GROUP BY date ORDER BY prayed DESC, date DESC LIMIT 1""")
    suspend fun bestFardDay(from: String, to: String): DayPrayed?

    @Query("""SELECT CAST(strftime('%w', date) AS INTEGER) AS wd, prayer,
        SUM(CASE WHEN status = 'ON_TIME' THEN 1 ELSE 0 END) AS onTime,
        SUM(CASE WHEN date = :today THEN 1 ELSE 0 END) AS todayMarks,
        SUM(CASE WHEN date = :today AND status = 'ON_TIME' THEN 1 ELSE 0 END) AS todayOnTime
        FROM prayer_log
        WHERE date >= :from AND date <= :today
        AND prayer IN ('FAJR','DHUHR','ASR','MAGHRIB','ISHA')
        GROUP BY wd, prayer""")
    suspend fun prayerWeekdays(from: String, today: String): List<PrayerWeekdayCount>

    @Query("SELECT date FROM nafl_log WHERE itemId = 'quran' AND count > 0 AND date >= :from AND date <= :to ORDER BY date")
    suspend fun quranDays(from: String, to: String): List<String>

    @Query("""SELECT date FROM prayer_log WHERE date >= :from AND date <= :to AND status IN ('ON_TIME','LATE')
        AND prayer IN ('FAJR','DHUHR','ASR','MAGHRIB','ISHA') GROUP BY date HAVING COUNT(*) = 5 ORDER BY date""")
    suspend fun fullDays(from: String, to: String): List<String>
}

object AllTimeHistory {
    private val baseline = NaflDefaults.items.filter { it.baseline }.associate { it.id to it.rakaat }

    fun startOf(firstLogged: LocalDate?, install: LocalDate?, today: LocalDate): LocalDate {
        val candidates = listOfNotNull(firstLogged, install).filter { !it.isAfter(today) }
        return candidates.minOrNull() ?: today
    }

    fun months(start: LocalDate, today: LocalDate): List<YearMonth> {
        val out = ArrayList<YearMonth>()
        var m = YearMonth.from(start)
        val end = YearMonth.from(today)
        while (!m.isAfter(end)) { out += m; m = m.plusMonths(1) }
        return out
    }

    /** Due prayers on each day, matching [com.kamalahmed.prayerapp.tracker.Stats.dayCounts]. */
    fun dueOn(d: LocalDate, today: LocalDate, passed: List<Prayer>, firstPrayer: LocalDate): List<Prayer> = when {
        d.isBefore(firstPrayer) || d.isAfter(today) -> emptyList()
        d == today -> Prayer.obligatory.filter { it in passed }
        else -> Prayer.obligatory
    }

    /**
     * Lifetime fard counts. [past] is every mark before [today]; [todayRows] is today's marks.
     * Past days from the first tracked day are all due. Today, a prayer is due once it has passed,
     * and a mark always counts even if it was entered early.
     */
    fun counts(
        past: List<PrayerStatusCount>,
        todayRows: List<PrayerStatusCount>,
        today: LocalDate,
        passed: List<Prayer>,
        firstPrayer: LocalDate,
        only: Prayer? = null,
    ): Counts {
        var on = 0; var late = 0; var missed = 0; var due = 0
        val pastDays = if (firstPrayer.isBefore(today)) ChronoUnit.DAYS.between(firstPrayer, today).toInt() else 0
        for (p in Prayer.obligatory) {
            if (only != null && p != only) continue
            fun n(rows: List<PrayerStatusCount>, status: String) = rows.filter { it.prayer == p.name && it.status == status }.sumOf { it.n }
            val onP = n(past, "ON_TIME") + n(todayRows, "ON_TIME")
            val lateP = n(past, "LATE") + n(todayRows, "LATE")
            val missedMarked = n(past, "MISSED") + n(todayRows, "MISSED")
            val markedPast = n(past, "ON_TIME") + n(past, "LATE") + n(past, "MISSED")
            val unmarkedPast = (pastDays - markedPast).coerceAtLeast(0)
            val todayMarked = todayRows.any { it.prayer == p.name }
            val todayDue = p in passed || todayMarked
            val unmarkedToday = if (todayDue && !todayMarked) 1 else 0
            // Today marked as missed is already in missedMarked.
            on += onP
            late += lateP
            missed += missedMarked + unmarkedPast + unmarkedToday
            due += onP + lateP + missedMarked + unmarkedPast + unmarkedToday
        }
        return Counts(on, late, missed, due)
    }

    fun itemTotals(rows: List<NaflItemAgg>, counterIds: Set<String>): Pair<Map<String, ItemTotal>, TotalsExtra> {
        val items = HashMap<String, ItemTotal>()
        var sunnah = 0
        var dhikr = 0L
        var pages = 0
        var minutes = 0
        var quranDays = 0
        rows.forEach { r ->
            val cap = if (r.itemId in counterIds) 1_000_000L else 10_000L
            val count = r.total.coerceIn(0, cap * r.days.coerceAtLeast(1))
            items[r.itemId] = ItemTotal(count, r.days)
            baseline[r.itemId]?.let { sunnah += it * r.days }
            if (r.itemId in counterIds) dhikr += count
            if (r.itemId == "quran") {
                pages += r.pages.coerceIn(0, 10_000L * r.days.coerceAtLeast(1)).toInt()
                minutes += r.minutes.coerceIn(0, 1440L * r.days.coerceAtLeast(1)).toInt()
                quranDays = r.days
            }
        }
        return items to TotalsExtra(sunnah, dhikr, pages, minutes, quranDays)
    }

    data class TotalsExtra(val sunnah: Int, val dhikr: Long, val pages: Int, val minutes: Int, val quranDays: Int)

    /** SQLite weekday: 0 = Sunday. Counts occurrences per weekday without loading daily rows. */
    fun weekdayOnTime(p: Prayer, rows: List<PrayerWeekdayCount>, today: LocalDate, passed: List<Prayer>, first: LocalDate): List<Pair<java.time.DayOfWeek, Int?>> =
        java.time.DayOfWeek.entries.map { wd ->
            val end = today.minusDays(1)
            var due = 0
            if (!end.isBefore(first)) {
                val length = ChronoUnit.DAYS.between(first, end) + 1
                val offset = (wd.value - first.dayOfWeek.value + 7) % 7
                if (offset < length) due = ((length - 1 - offset) / 7 + 1).toInt()
            }
            val match = rows.filter { it.prayer == p.name && it.wd == wd.value % 7 }
            val on = match.sumOf { it.onTime }
            if (today.dayOfWeek == wd && ((p in passed && !today.isBefore(first)) || match.any { it.todayMarks > 0 })) due++
            wd to if (due == 0) null else Math.round(on * 100f / due)
        }

    fun longestRun(dates: List<LocalDate>): Int {
        var best = 0; var n = 0; var prev: LocalDate? = null
        dates.sorted().forEach { d ->
            n = if (prev != null && prev!!.plusDays(1) == d) n + 1 else 1
            best = maxOf(best, n)
            prev = d
        }
        return best
    }

    fun bucketByYear(start: LocalDate, today: LocalDate): Boolean =
        ChronoUnit.MONTHS.between(YearMonth.from(start), YearMonth.from(today)) + 1 > 24
}
