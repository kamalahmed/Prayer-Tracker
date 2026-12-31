package com.kamalahmed.prayerapp.hafezi

import com.kamalahmed.prayerapp.nafl.NaflLog

/** Pure merge rules for one Quran day. See docs/HAFEZI_SYNC_CONTRACT.md. */
object HafeziMerge {
    /** A day counts as "Quran read" when Hafezi recorded at least 60 s of reading or at least one page. */
    const val READ_THRESHOLD_MS = 60_000L

    fun minutesOf(ms: Long): Int = if (ms <= 0) 0 else ((ms + 30_000) / 60_000).coerceIn(0, 1440).toInt()

    fun qualifiesAsRead(day: HafeziDay): Boolean = day.readingMs >= READ_THRESHOLD_MS || day.pages > 0

    /** "" with a non-zero value predates the source columns, so it is the user's own entry. */
    private fun manual(source: String, value: Int) = source == NaflLog.MANUAL || (source.isEmpty() && value > 0)

    /**
     * Returns the merged row, or null when nothing changes.
     * - Manual fields are never changed.
     * - Empty fields (0) are filled from Hafezi and marked "hafezi".
     * - Hafezi fields follow Hafezi upwards only: max(current, Hafezi).
     * - Nothing is ever deleted or lowered.
     */
    fun merge(existing: NaflLog?, day: HafeziDay): NaflLog? {
        val date = day.date.toString()
        val row = existing ?: NaflLog(date, "quran")
        if (row.itemId != "quran") return null
        var next = row

        val hMin = minutesOf(day.readingMs)
        if (!manual(row.minutesSource, row.minutes) && hMin > 0) {
            val v = if (row.minutesSource == NaflLog.HAFEZI) maxOf(row.minutes, hMin) else hMin
            next = next.copy(minutes = v, minutesSource = NaflLog.HAFEZI)
        }
        if (!manual(row.pagesSource, row.pages) && day.pages > 0) {
            val v = if (row.pagesSource == NaflLog.HAFEZI) maxOf(row.pages, day.pages) else day.pages
            next = next.copy(pages = v, pagesSource = NaflLog.HAFEZI)
        }
        if (!manual(row.countSource, row.count) && row.count == 0 && qualifiesAsRead(day)) {
            next = next.copy(count = 1, countSource = NaflLog.HAFEZI)
        }
        return if (next == row && existing != null) null else if (next == row) null else next
    }
}
