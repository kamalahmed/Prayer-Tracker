package com.kamalahmed.prayerapp.nafl

import com.kamalahmed.prayerapp.core.i18n.L

import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object Clock12 {
    fun minute(hour: Int, minute: Int, pm: Boolean): Int {
        require(hour in 1..12 && minute in 0..59)
        return (hour % 12 + if (pm) 12 else 0) * 60 + minute
    }
    fun label(minute: Int): String {
        val t = LocalTime.ofSecondOfDay(minute.coerceIn(0, 1439) * 60L)
        if (!L.isBangla) return t.format(DateTimeFormatter.ofPattern("h:mm a", Locale.US))
        return com.kamalahmed.prayerapp.core.model.TimeFormat.time(t, false)
    }
}
