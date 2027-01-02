package com.kamalahmed.prayerapp.phase29

import com.kamalahmed.prayerapp.core.i18n.DurationFormat
import org.junit.Assert.assertEquals
import org.junit.Test

class DurationFormatTest {
    @Test fun englishHoursAndMinutes() {
        assertEquals("0 min", DurationFormat.format(0, false))
        assertEquals("49 min", DurationFormat.format(49, false))
        assertEquals("1 h", DurationFormat.format(60, false))
        assertEquals("2 h 9 min", DurationFormat.format(129, false))
        assertEquals("0 min", DurationFormat.format(-5, false))
    }

    @Test fun banglaHoursAndMinutesUseBanglaDigits() {
        assertEquals("৪৯ মিনিট", DurationFormat.format(49, true))
        assertEquals("১ ঘণ্টা", DurationFormat.format(60, true))
        assertEquals("২ ঘণ্টা ৯ মিনিট", DurationFormat.format(129, true))
        assertEquals("০ মিনিট", DurationFormat.format(0, true))
    }
}
