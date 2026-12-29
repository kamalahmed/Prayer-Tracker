package com.kamalahmed.prayerapp.phase22

import com.kamalahmed.prayerapp.core.model.Prayer
import com.kamalahmed.prayerapp.history.*
import com.kamalahmed.prayerapp.nafl.NaflDefaults
import com.kamalahmed.prayerapp.nafl.NaflItem
import com.kamalahmed.prayerapp.nafl.NaflLog
import com.kamalahmed.prayerapp.qada.QadaPrayer
import com.kamalahmed.prayerapp.summary.SummaryKind
import com.kamalahmed.prayerapp.summary.SummaryRequest
import com.kamalahmed.prayerapp.tracker.*
import org.junit.Assert.*
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class HistoryTest {
    private val wed = LocalDate.of(2026, 11, 11)
    private fun d(y: Int, m: Int, day: Int) = LocalDate.of(y, m, day)

    @Test fun rangesCoverCalendarPeriods() {
        HistoryRanges.span(HistoryRange.DAY, wed).let { assertEquals(wed, it.start); assertEquals(wed, it.end) }
        HistoryRanges.span(HistoryRange.WEEK, wed).let { assertEquals(d(2026, 11, 9), it.start); assertEquals(d(2026, 11, 15), it.end) }
        HistoryRanges.span(HistoryRange.MONTH, d(2024, 2, 10)).let { assertEquals(29, it.length) }
        HistoryRanges.span(HistoryRange.YEAR, d(2024, 6, 1)).let { assertEquals(366, it.length) }
        assertEquals(d(2025, 12, 29), HistoryRanges.span(HistoryRange.WEEK, d(2026, 1, 1)).start)
    }

    @Test fun shiftingMovesByOnePeriod() {
        assertEquals(wed.minusDays(1), HistoryRanges.shift(HistoryRange.DAY, wed, -1))
        assertEquals(wed.plusWeeks(1), HistoryRanges.shift(HistoryRange.WEEK, wed, 1))
        assertEquals(d(2026, 2, 28), HistoryRanges.shift(HistoryRange.MONTH, d(2026, 1, 31), 1))
        assertEquals(d(2025, 11, 11), HistoryRanges.shift(HistoryRange.YEAR, wed, -1))
    }

    @Test fun runningPeriodsCompareWithTheSameDays() {
        val week = HistoryRanges.previous(HistoryRanges.span(HistoryRange.WEEK, wed), wed)
        assertEquals(d(2026, 11, 2), week.start); assertEquals(d(2026, 11, 4), week.end)
        val month = HistoryRanges.previous(HistoryRanges.span(HistoryRange.MONTH, wed), wed)
        assertEquals(d(2026, 10, 1), month.start); assertEquals(d(2026, 10, 11), month.end)
        val year = HistoryRanges.previous(HistoryRanges.span(HistoryRange.YEAR, wed), wed)
        assertEquals(d(2025, 11, 11), year.end)
        // March 30 compares with all of February, never spilling into March.
        val mar = HistoryRanges.previous(HistoryRanges.span(HistoryRange.MONTH, d(2026, 3, 30)), d(2026, 3, 30))
        assertEquals(d(2026, 2, 28), mar.end)
    }

    @Test fun finishedPeriodsCompareWithTheWholePreviousOne() {
        val prev = HistoryRanges.previous(HistoryRanges.span(HistoryRange.MONTH, d(2026, 10, 5)), wed)
        assertEquals(d(2026, 9, 1), prev.start); assertEquals(d(2026, 9, 30), prev.end)
        val day = HistoryRanges.previous(HistoryRanges.span(HistoryRange.DAY, wed), wed)
        assertEquals(wed.minusDays(1), day.start)
    }

    @Test fun bucketsAndReadWindowAreBounded() {
        assertEquals(7, HistoryRanges.buckets(HistoryRanges.span(HistoryRange.WEEK, wed)).size)
        assertEquals(30, HistoryRanges.buckets(HistoryRanges.span(HistoryRange.MONTH, wed)).size)
        assertEquals(12, HistoryRanges.buckets(HistoryRanges.span(HistoryRange.YEAR, wed)).size)
        assertEquals(wed.minusDays(6) to wed, HistoryRanges.readWindow(HistoryRanges.span(HistoryRange.DAY, wed), wed))
        assertEquals(d(2025, 1, 1) to wed, HistoryRanges.readWindow(HistoryRanges.span(HistoryRange.YEAR, wed), wed))
        assertFalse(HistoryRanges.canGoNext(HistoryRanges.span(HistoryRange.WEEK, wed), wed))
        assertTrue(HistoryRanges.canGoNext(HistoryRanges.span(HistoryRange.WEEK, wed.minusWeeks(1)), wed))
    }

    @Test fun summaryLinksRedirectToTheMatchingHistoryRange() {
        val day = HistoryNav.fromSummary(SummaryRequest(SummaryKind.DAY, wed.minusDays(2)), wed)
        assertEquals(HistoryRange.DAY, day.range); assertEquals(wed.minusDays(2), day.anchor)
        val week = HistoryNav.fromSummary(SummaryRequest(SummaryKind.WEEK, d(2026, 11, 2)), wed)
        assertEquals(HistoryRange.WEEK, week.range); assertEquals(d(2026, 11, 2), week.anchor)
        // A non-Monday anchor still lands on its week.
        assertEquals(d(2026, 11, 2), HistoryNav.fromSummary(SummaryRequest(SummaryKind.WEEK, d(2026, 11, 8)), wed).anchor)
        assertEquals(wed, HistoryNav.fromSummary(SummaryRequest(SummaryKind.DAY, wed.plusDays(3)), wed).anchor)
    }

    @Test fun legacyRouteArgumentsAreValidated() {
        HistoryNav.fromLegacyRoute("WEEK", "2026-11-02", wed).let { assertEquals(HistoryRange.WEEK, it.range); assertEquals(d(2026, 11, 2), it.anchor) }
        HistoryNav.fromLegacyRoute("DAY", "", wed).let { assertEquals(HistoryRange.DAY, it.range); assertEquals(wed, it.anchor) }
        HistoryNav.fromLegacyRoute("bogus", "nope", wed).let { assertEquals(HistoryRange.DAY, it.range); assertEquals(wed, it.anchor) }
        HistoryNav.fromLegacyRoute(null, null, wed).let { assertEquals(wed, it.anchor) }
        HistoryNav.fromLegacyRoute("WEEK", null, wed).let { assertEquals(d(2026, 11, 9), it.anchor) }
    }

    @Test fun repeatedRequestsAreDistinctAndOnlyTheHandledOneIsCleared() {
        val a = HistoryNav.today(wed); val b = HistoryNav.today(wed)
        assertNotEquals(a, b)
        HistoryNav.open(b); HistoryNav.consume(a)
        assertEquals(b, HistoryNav.pending.value)
        HistoryNav.consume(b)
        assertNull(HistoryNav.pending.value)
    }

    private fun full(s: PrayerStatus = PrayerStatus.ON_TIME) = Prayer.obligatory.associateWith { s }

    @Test fun reportKeepsEachKindInItsOwnUnit() {
        val mon = d(2026, 11, 9)
        val tracker = mapOf(mon to full(), mon.plusDays(1) to full(PrayerStatus.LATE), mon.minusWeeks(1) to full())
        val logs = listOf(
            NaflLog(mon.toString(), "fajr_before", 1), NaflLog(mon.toString(), "istighfar", 100),
            NaflLog(mon.toString(), "quran", 1, 4, 10), NaflLog(mon.toString(), "duha", 1),
            NaflLog(mon.minusWeeks(1).toString(), "istighfar", 40), NaflLog(mon.minusDays(1).toString(), "istighfar", 999),
        )
        val qada = mapOf(mon to mapOf(QadaPrayer.FAJR to 2, QadaPrayer.ASR to 1))
        val r = HistoryBuilder.build(HistoryInput(tracker, NaflDefaults.items, logs, qada, wed, listOf(Prayer.FAJR), mon.minusWeeks(1)), HistoryRange.WEEK, wed)
        assertEquals(3, r.totals.days)
        assertEquals(Counts(5, 5, 1, 11), r.totals.fard)
        assertEquals(2, r.totals.fullDays)
        assertEquals(2, r.totals.sunnah)
        assertEquals(36, r.sunnahPossible)
        assertEquals(100L, r.totals.dhikr)
        assertEquals(40L, r.previous.dhikr) // Sunday of last week is outside the same-days comparison
        assertEquals(4, r.totals.pages); assertEquals(10, r.totals.minutes); assertEquals(1, r.totals.quranDays)
        assertEquals(3, r.totals.qadaTotal)
        assertEquals(1, r.otherDays)
        assertEquals(mon, r.bestDay?.date)
        assertEquals(7, r.buckets.size); assertEquals(3, r.buckets.count { it.elapsed })
        assertEquals("istighfar", r.counters.first().id)
        assertTrue(r.comparable)
        assertEquals(100, r.weekdayOnTime(Prayer.FAJR).first { it.first == DayOfWeek.MONDAY }.second)
        assertNull(r.weekdayOnTime(Prayer.FAJR).first { it.first == DayOfWeek.SUNDAY }.second)
    }

    @Test fun hiddenItemsWithHistoryStayVisible() {
        val hidden = NaflItem("x", "Old counter", enabled = false, type = "COUNTER")
        val gone = NaflItem("y", "Unused", enabled = false, type = "COUNTER")
        val r = HistoryBuilder.build(HistoryInput(emptyMap(), listOf(hidden, gone), listOf(NaflLog(wed.toString(), "x", 5)), emptyMap(), wed, emptyList(), null), HistoryRange.DAY, wed)
        assertTrue(r.counters.any { it.id == "x" }); assertFalse(r.counters.any { it.id == "y" })
        assertEquals(7, r.last7.size)
        assertFalse(r.comparable)
    }

    @Test fun futureAnchorIsClampedToToday() {
        val r = HistoryBuilder.build(HistoryInput(emptyMap(), emptyList(), emptyList(), emptyMap(), wed, emptyList(), null), HistoryRange.DAY, wed.plusDays(5))
        assertEquals(wed, r.span.start)
    }

    @Test fun aggregatedStreaksMatchTheFullCalculation() {
        val data = HashMap<LocalDate, Map<Prayer, PrayerStatus>>()
        for (i in 1..40) {
            val day = wed.minusDays(i.toLong())
            data[day] = if (i == 6 || i == 20) full() + (Prayer.ASR to PrayerStatus.MISSED) else full()
        }
        data[wed] = mapOf(Prayer.FAJR to PrayerStatus.ON_TIME)
        val passed = listOf(Prayer.FAJR, Prayer.DHUHR)
        val expected = StreakCalculator.compute(data, wed, passed)
        val complete = data.filterValues { StreakCalculator.dayComplete(it) }.keys.toList()
        val from = HistoryBuilder.edgeStart(complete.toSet(), wed)
        val edge = data.filterKeys { !it.isBefore(from) }
        val got = HistoryBuilder.streaks(complete, edge, wed, passed, data.keys.min())
        assertEquals(expected.currentDays, got.current)
        assertEquals(expected.bestDays, got.best)
        assertEquals(expected.currentPrayers, got.inRow)
        assertEquals(Stats.streakHistory(data), got.runs)
    }

    @Test fun emptyStreaks() {
        assertEquals(HistoryStreaks(), HistoryBuilder.streaks(emptyList(), emptyMap(), wed, listOf(Prayer.FAJR), null))
    }
}
