package com.kamalahmed.prayerapp.core.i18n

/** Shared display format for worship durations stored as minutes. */
object DurationFormat {
    fun format(minutes: Long): String = format(minutes, L.isBangla)

    fun format(minutes: Int): String = format(minutes.toLong())

    /** Pure form used by tests. [bangla] selects ঘণ্টা/মিনিট and Bangla digits. */
    fun format(minutes: Long, bangla: Boolean): String {
        val m = minutes.coerceAtLeast(0)
        val h = m / 60
        val r = m % 60
        fun n(v: Long) = if (bangla) banglaDigits(v) else v.toString()
        return when {
            h == 0L -> if (bangla) "${n(r)} মিনিট" else "${r} min"
            r == 0L -> if (bangla) "${n(h)} ঘণ্টা" else "${h} h"
            bangla -> "${n(h)} ঘণ্টা ${n(r)} মিনিট"
            else -> "${h} h ${r} min"
        }
    }

    private fun banglaDigits(v: Long): String = v.toString().map { c ->
        if (c in '0'..'9') ('০' + (c - '0')) else c
    }.joinToString("")
}
