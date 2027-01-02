package com.kamalahmed.prayerapp.phase29

import android.app.Application
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.kamalahmed.prayerapp.core.model.Prayer
import com.kamalahmed.prayerapp.history.AllTimeHistory
import com.kamalahmed.prayerapp.history.HistoryRange
import com.kamalahmed.prayerapp.history.HistoryRepository
import com.kamalahmed.prayerapp.history.PrayerStatusCount
import com.kamalahmed.prayerapp.nafl.NaflDefaults
import com.kamalahmed.prayerapp.nafl.NaflLog
import com.kamalahmed.prayerapp.qada.QadaEntry
import com.kamalahmed.prayerapp.qada.QadaPrayer
import com.kamalahmed.prayerapp.tracker.*
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class) @Config(sdk = [34], application = Application::class)
class AllTimeHistoryTest {
    private lateinit var db: TrackerDatabase
    private val today = LocalDate.of(2027, 1, 2)

    @Before fun open() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), TrackerDatabase::class.java).allowMainThreadQueries().build()
    }
    @After fun close() = db.close()

    private fun repo() = HistoryRepository(db, ApplicationProvider.getApplicationContext())

    @Test fun startIsTheEarliestRealDateAndIgnoresTheFuture() {
        val first = LocalDate.of(2026, 11, 12)
        assertEquals(first, AllTimeHistory.startOf(first, LocalDate.of(2026, 12, 1), today))
        assertEquals(LocalDate.of(2026, 10, 1), AllTimeHistory.startOf(first, LocalDate.of(2026, 10, 1), today))
        assertEquals(today, AllTimeHistory.startOf(null, null, today))
        assertEquals(first, AllTimeHistory.startOf(first, today.plusDays(3), today))
    }

    @Test fun lifetimeCountsMatchDayByDayRulesIncludingAnEarlyMarkToday() {
        val first = today.minusDays(4)
        val past = listOf(
            PrayerStatusCount("FAJR", "ON_TIME", 3),
            PrayerStatusCount("FAJR", "LATE", 1),
            PrayerStatusCount("DHUHR", "MISSED", 1),
        )
        val todayRows = listOf(PrayerStatusCount("ISHA", "ON_TIME", 1))
        val passed = listOf(Prayer.FAJR, Prayer.DHUHR)
        val all = AllTimeHistory.counts(past, todayRows, today, passed, first)
        // 4 past days * 5 prayers = 20 due, plus today Fajr and Dhuhr due, plus early Isha.
        assertEquals(4, all.onTime) // 3 Fajr + early Isha
        assertEquals(1, all.late)
        assertEquals(23, all.due)
        assertEquals(18, all.missed)
        val isha = AllTimeHistory.counts(past, todayRows, today, passed, first, Prayer.ISHA)
        assertEquals(1, isha.onTime)
        assertEquals(4, isha.missed)
        assertEquals(5, isha.due)
    }

    @Test fun allTimeTotalsMatchTheSumOfYearReports() = runBlocking {
        db.nafl().insertDefaults(NaflDefaults.items)
        val start = LocalDate.of(2024, 6, 10)
        var d = start
        while (!d.isAfter(today.minusDays(1))) {
            Prayer.obligatory.forEachIndexed { i, p ->
                val status = when ((d.dayOfYear + i) % 5) {
                    0 -> PrayerStatus.MISSED
                    1 -> PrayerStatus.LATE
                    else -> PrayerStatus.ON_TIME
                }
                if ((d.dayOfYear + i) % 7 != 0) db.dao().upsert(PrayerLog(d.toString(), p.name, status))
            }
            if (d.dayOfMonth % 2 == 0) db.nafl().saveLog(NaflLog(d.toString(), "fajr_sunnah", 1))
            if (d.dayOfMonth % 3 == 0) db.nafl().saveLog(NaflLog(d.toString(), "istighfar", 33))
            if (d.dayOfMonth % 4 == 0) db.nafl().saveLog(NaflLog(d.toString(), "quran", 1, pages = 2, minutes = 15))
            if (d.dayOfMonth == 1) db.qada().insert(QadaEntry(prayer = "FAJR", count = 2, date = d.toString()))
            d = d.plusDays(1)
        }
        db.dao().upsert(PrayerLog(today.toString(), Prayer.ISHA.name, PrayerStatus.ON_TIME))
        val passed = listOf(Prayer.FAJR, Prayer.DHUHR)
        val all = repo().report(HistoryRange.ALL, today, today, passed)
        assertEquals(HistoryRange.ALL, all.range)
        assertEquals(start, all.span.start)
        assertEquals(today, all.span.end)
        assertFalse(all.comparable)

        var prayed = 0; var on = 0; var late = 0; var missed = 0; var due = 0
        var sunnah = 0; var dhikr = 0L; var pages = 0; var minutes = 0; var qada = 0
        val per = Prayer.obligatory.associateWith { intArrayOf(0, 0, 0, 0) }.toMutableMap()
        for (year in start.year..today.year) {
            val y = repo().report(HistoryRange.YEAR, LocalDate.of(year, 6, 1), today, passed)
            prayed += y.totals.fard.prayed; on += y.totals.fard.onTime; late += y.totals.fard.late
            missed += y.totals.fard.missed; due += y.totals.fard.due
            sunnah += y.totals.sunnah; dhikr += y.totals.dhikr; pages += y.totals.pages; minutes += y.totals.minutes
            qada += y.totals.qadaTotal
            Prayer.obligatory.forEach { p ->
                val c = y.totals.prayer(p)
                val a = per.getValue(p)
                a[0] += c.prayed; a[1] += c.onTime; a[2] += c.late; a[3] += c.missed
            }
        }
        assertEquals(prayed, all.totals.fard.prayed)
        assertEquals(on, all.totals.fard.onTime)
        assertEquals(late, all.totals.fard.late)
        assertEquals(missed, all.totals.fard.missed)
        assertEquals(due, all.totals.fard.due)
        assertEquals(sunnah, all.totals.sunnah)
        assertEquals(dhikr, all.totals.dhikr)
        assertEquals(pages, all.totals.pages)
        assertEquals(minutes, all.totals.minutes)
        assertEquals(qada, all.totals.qadaTotal)
        Prayer.obligatory.forEach { p ->
            val c = all.totals.prayer(p)
            val a = per.getValue(p)
            assertEquals(p.name, a[0], c.prayed)
            assertEquals(p.name, a[1], c.onTime)
            assertEquals(p.name, a[2], c.late)
            assertEquals(p.name, a[3], c.missed)
        }
        assertTrue(all.byYearBuckets)
        assertEquals(start.year, all.buckets.first().start.year)
        assertEquals(today.year, all.buckets.last().end.year)
        assertEquals(all.totals.fard.prayed, all.buckets.sumOf { it.totals.fard.prayed })
        assertEquals(all.totals.qada[QadaPrayer.FAJR], all.buckets.sumOf { it.totals.qada[QadaPrayer.FAJR] ?: 0 })
        assertTrue(all.streaks.best >= 0)
        assertTrue(all.quranRun > 0)
    }

    @Test fun shortHistoryUsesMonthlyBuckets() = runBlocking {
        val start = today.minusMonths(3)
        db.dao().upsert(PrayerLog(start.toString(), Prayer.FAJR.name, PrayerStatus.ON_TIME))
        val all = repo().report(HistoryRange.ALL, today, today, emptyList())
        assertEquals(start, all.span.start)
        assertFalse(all.byYearBuckets)
        assertEquals(4, all.buckets.size)
    }

    @Test fun eighteenThousandQadaRowsStayAggregatedAndFast() = runBlocking {
        val start = today.minusYears(3)
        db.dao().upsert(PrayerLog(start.toString(), Prayer.FAJR.name, PrayerStatus.LATE))
        val sql = db.openHelper.writableDatabase
        sql.beginTransaction()
        try {
            repeat(18_000) { i ->
                val date = start.plusDays((i % 1000).toLong()).toString()
                sql.execSQL("INSERT INTO qada_entry (prayer, count, date, at) VALUES ('ISHA', 1, ?, 0)", arrayOf(date))
            }
            sql.setTransactionSuccessful()
        } finally { sql.endTransaction() }
        val t0 = System.nanoTime()
        val all = repo().report(HistoryRange.ALL, today, today, Prayer.obligatory)
        val ms = (System.nanoTime() - t0) / 1_000_000
        assertEquals(18_000, all.totals.qada[QadaPrayer.ISHA])
        assertEquals(18_000, all.buckets.sumOf { it.totals.qada[QadaPrayer.ISHA] ?: 0 })
        assertTrue("all-time report took ${ms} ms", ms < 5_000)
        assertEquals(18_000, db.qada().entryCount())
    }
    @Test fun lifetimeWeekdayStatisticsMatchDailyHistory() = runBlocking {
        for (i in 20 downTo 0) {
            val d = today.minusDays(i.toLong())
            val status = when (i % 4) {
                0 -> PrayerStatus.ON_TIME
                1 -> PrayerStatus.LATE
                2 -> PrayerStatus.MISSED
                else -> null
            }
            if (status != null) db.dao().upsert(PrayerLog(d.toString(), Prayer.FAJR.name, status))
        }
        db.dao().upsert(PrayerLog(today.toString(), Prayer.ISHA.name, PrayerStatus.ON_TIME))
        val passed = listOf(Prayer.FAJR, Prayer.DHUHR)
        val all = repo().report(HistoryRange.ALL, today, today, passed)
        val year = repo().report(HistoryRange.YEAR, today, today, passed)
        val previous = repo().report(HistoryRange.YEAR, today.minusYears(1), today, passed)
        val daily = previous.days + year.days
        for (p in Prayer.obligatory) {
            for ((wd, value) in all.weekdayOnTime(p)) {
                val c = daily.filter { it.date.dayOfWeek == wd }.fold(Counts()) { acc, d -> acc + year.countsFor(d, p) }
                val want = if (c.due == 0) null else Math.round(c.onTime * 100f / c.due)
                assertEquals("$p $wd", want, value)
            }
        }
    }

}
