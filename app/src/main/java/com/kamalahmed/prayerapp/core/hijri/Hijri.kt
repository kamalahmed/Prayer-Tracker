package com.kamalahmed.prayerapp.core.hijri

import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.R

import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

data class HijriDate(val year: Int, val month: Int, val day: Int) {
    val monthName: String get() = L.s(MONTH_RES[month - 1])
    fun format(): String = L.s(R.string.hijri_format, L.n(day), monthName, L.n(year))

    companion object {
        private val MONTH_RES = intArrayOf(R.string.hijri_month_1, R.string.hijri_month_2, R.string.hijri_month_3, R.string.hijri_month_4, R.string.hijri_month_5, R.string.hijri_month_6, R.string.hijri_month_7, R.string.hijri_month_8, R.string.hijri_month_9, R.string.hijri_month_10, R.string.hijri_month_11, R.string.hijri_month_12)
        val MONTHS: List<String> get() = MONTH_RES.map { L.s(it) }
    }
}

object HijriCalendar {
    /** Umm al-Qura (java.time HijrahDate) with manual day adjustment. */
    fun of(date: LocalDate, adjustDays: Int = 0): HijriDate {
        val h = HijrahDate.from(date.plusDays(adjustDays.toLong()))
        return HijriDate(h.get(ChronoField.YEAR), h.get(ChronoField.MONTH_OF_YEAR), h.get(ChronoField.DAY_OF_MONTH))
    }

    /**
     * Hijri date for a moment. With [autoIncrementAfterMaghrib], the Islamic day rolls over at Maghrib.
     */
    fun at(now: ZonedDateTime, maghrib: ZonedDateTime, adjustDays: Int, autoIncrementAfterMaghrib: Boolean): HijriDate {
        val extra = if (autoIncrementAfterMaghrib && !now.isBefore(maghrib)) 1 else 0
        return of(now.toLocalDate(), adjustDays + extra)
    }

    /** Gregorian date for a hijri date (inverse of [of]); null if outside the supported range. */
    fun toGregorian(year: Int, month: Int, day: Int, adjustDays: Int = 0): LocalDate? = runCatching {
        LocalDate.from(HijrahDate.of(year, month, day)).minusDays(adjustDays.toLong())
    }.getOrNull()
}

data class IslamicHoliday(val nameRes: Int, val hijriMonth: Int, val hijriDay: Int) { val name: String get() = L.s(nameRes) }

data class HolidayOccurrence(val holiday: IslamicHoliday, val date: LocalDate, val hijri: HijriDate)

object IslamicHolidays {
    val all = listOf(
        IslamicHoliday(R.string.holiday_islamic_new_year, 1, 1),
        IslamicHoliday(R.string.holiday_ashura, 1, 10),
        IslamicHoliday(R.string.holiday_mawlid_an_nabi, 3, 12),
        IslamicHoliday(R.string.holiday_isra_and_mi_raj, 7, 27),
        IslamicHoliday(R.string.holiday_mid_sha_ban, 8, 15),
        IslamicHoliday(R.string.holiday_first_day_of_ramadan, 9, 1),
        IslamicHoliday(R.string.holiday_laylat_al_qadr_27th, 9, 27),
        IslamicHoliday(R.string.holiday_eid_al_fitr, 10, 1),
        IslamicHoliday(R.string.holiday_day_of_arafah, 12, 9),
        IslamicHoliday(R.string.holiday_eid_al_adha, 12, 10),
    )

    /** Upcoming holidays on or after [from], sorted, spanning roughly a year. */
    fun upcoming(from: LocalDate, adjustDays: Int = 0, count: Int = 10): List<HolidayOccurrence> {
        val h = HijriCalendar.of(from, adjustDays)
        return listOf(h.year, h.year + 1).flatMap { y ->
            all.mapNotNull { hol ->
                HijriCalendar.toGregorian(y, hol.hijriMonth, hol.hijriDay, adjustDays)?.let {
                    HolidayOccurrence(hol, it, HijriDate(y, hol.hijriMonth, hol.hijriDay))
                }
            }
        }.filter { !it.date.isBefore(from) }.sortedBy { it.date }.take(count)
    }
}
