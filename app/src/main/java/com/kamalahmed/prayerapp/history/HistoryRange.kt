package com.kamalahmed.prayerapp.history

import com.kamalahmed.prayerapp.summary.SummaryKind
import com.kamalahmed.prayerapp.summary.SummaryRequest
import kotlinx.coroutines.flow.MutableStateFlow
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

enum class HistoryRange { DAY, WEEK, MONTH, YEAR, ALL }

/** A concrete span on the History page. Weeks start on Monday, like the rest of the app. */
data class HistorySpan(val range: HistoryRange, val start: LocalDate, val end: LocalDate) {
    val length: Int get() = (ChronoUnit.DAYS.between(start, end) + 1).toInt()
    operator fun contains(d: LocalDate) = !d.isBefore(start) && !d.isAfter(end)
    fun days(): List<LocalDate> = (0 until length).map { start.plusDays(it.toLong()) }
    /** Days of this span that have happened by [today]. */
    fun elapsed(today: LocalDate): Int = when {
        today.isBefore(start) -> 0
        today.isAfter(end) -> length
        else -> (ChronoUnit.DAYS.between(start, today) + 1).toInt()
    }
}

object HistoryRanges {
    fun span(range: HistoryRange, anchor: LocalDate): HistorySpan {
        val (s, e) = when (range) {
            HistoryRange.DAY -> anchor to anchor
            HistoryRange.WEEK -> anchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).let { it to it.plusDays(6) }
            HistoryRange.MONTH -> anchor.withDayOfMonth(1).let { it to it.plusMonths(1).minusDays(1) }
            HistoryRange.YEAR -> anchor.withDayOfYear(1).let { it to it.plusYears(1).minusDays(1) }
            // Placeholder; the repository replaces the start with the first logged day or install day.
            HistoryRange.ALL -> anchor to anchor
        }
        return HistorySpan(range, s, e)
    }

    fun shift(range: HistoryRange, anchor: LocalDate, by: Long): LocalDate = when (range) {
        HistoryRange.DAY -> anchor.plusDays(by)
        HistoryRange.WEEK -> anchor.plusWeeks(by)
        HistoryRange.MONTH -> anchor.plusMonths(by)
        HistoryRange.YEAR -> anchor.plusYears(by)
        HistoryRange.ALL -> anchor
    }

    /**
     * The previous period to compare with. While [span] is still running, only the same number of elapsed days is
     * used, so a half-finished week is not compared with a whole one.
     */
    fun previous(span: HistorySpan, today: LocalDate): HistorySpan {
        val prev = span(span.range, shift(span.range, span.start, -1))
        if (today !in span || today == span.end) return prev
        val n = span.elapsed(today)
        return prev.copy(end = minOf(prev.end, prev.start.plusDays(n - 1L)))
    }

    /** Chart buckets: one per day for week/month, one per month for year. */
    fun buckets(span: HistorySpan): List<Pair<LocalDate, LocalDate>> = when (span.range) {
        HistoryRange.YEAR -> (0 until 12).map { i -> span.start.plusMonths(i.toLong()).let { it to it.plusMonths(1).minusDays(1) } }
        HistoryRange.ALL -> emptyList()
        else -> span.days().map { it to it }
    }

    /** Earliest and latest day the page needs rows for (previous period, the span, and the 7-day Quran strip). */
    fun readWindow(span: HistorySpan, today: LocalDate): Pair<LocalDate, LocalDate> {
        val prev = previous(span, today)
        val from = if (span.range == HistoryRange.DAY) span.start.minusDays(6) else prev.start
        return from to minOf(span.end, today)
    }

    fun canGoNext(span: HistorySpan, today: LocalDate) = span.range != HistoryRange.ALL && span.end.isBefore(today)
}

/** Where a link wants History to open. [id] makes repeated identical requests distinct. */
data class HistoryRequest(val range: HistoryRange, val anchor: LocalDate, val id: Long = System.nanoTime())

/** Redirects for the retired Your day / Your week page and the home link. */
object HistoryNav {
    val pending = MutableStateFlow<HistoryRequest?>(null)

    fun open(request: HistoryRequest) { pending.value = request }

    fun consume(request: HistoryRequest) { pending.compareAndSet(request, null) }

    fun today(today: LocalDate = LocalDate.now()) = HistoryRequest(HistoryRange.DAY, today)

    fun fromSummary(request: SummaryRequest, today: LocalDate = LocalDate.now()): HistoryRequest {
        val anchor = request.anchor.coerceAtMost(today)
        return when (request.kind) {
            SummaryKind.DAY -> HistoryRequest(HistoryRange.DAY, anchor)
            SummaryKind.WEEK -> HistoryRequest(HistoryRange.WEEK, HistoryRanges.span(HistoryRange.WEEK, anchor).start)
        }
    }

    /** Old `summaries?kind=&date=` route arguments. Missing or bad values fall back to today. */
    fun fromLegacyRoute(kind: String?, date: String?, today: LocalDate = LocalDate.now()): HistoryRequest {
        val k = SummaryKind.entries.firstOrNull { it.name == kind } ?: SummaryKind.DAY
        val d = date?.let { runCatching { LocalDate.parse(it) }.getOrNull() }?.takeIf { it.year in 1900..2200 } ?: today
        return fromSummary(SummaryRequest(k, d), today)
    }
}
