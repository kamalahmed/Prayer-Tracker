package com.kamalahmed.prayerapp.core.model

import com.kamalahmed.prayerapp.R
import com.kamalahmed.prayerapp.core.i18n.L
import java.time.Duration
import java.time.LocalTime
import java.time.temporal.TemporalAccessor
import java.util.Locale

object TimeFormat {
    /** "5:08 am" / "17:08" (Bangla: "৫:০৮ পূর্বাহ্ণ") */
    fun time(t: TemporalAccessor, use24h: Boolean, showAmPm: Boolean = true): String {
        val lt = LocalTime.from(t)
        return if (use24h) L.digits(String.format(Locale.US, "%02d:%02d", lt.hour, lt.minute))
        else {
            val h = if (lt.hour % 12 == 0) 12 else lt.hour % 12
            val base = L.digits(String.format(Locale.US, "%d:%02d", h, lt.minute))
            if (showAmPm) "$base ${amPm(lt)}" else base
        }
    }

    fun amPm(t: TemporalAccessor): String = L.s(if (LocalTime.from(t).hour < 12) R.string.time_am else R.string.time_pm)

    /** "01:05:52" */
    fun countdown(d: Duration): String {
        val s = d.seconds.coerceAtLeast(0)
        return L.digits(String.format(Locale.US, "%02d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60))
    }

    /** "1h 05m" / "12m" */
    fun shortCountdown(d: Duration): String {
        val m = (d.seconds.coerceAtLeast(0) + 59) / 60
        return if (m >= 60) L.s(R.string.countdown_hm, L.n(m / 60), L.digits(String.format(Locale.US, "%02d", m % 60)))
        else L.s(R.string.countdown_m, L.n(m))
    }
}
