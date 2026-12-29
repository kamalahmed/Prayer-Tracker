package com.kamalahmed.prayerapp.core.model

import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.R

/** The five daily prayers plus Sunrise (shown in lists but not a prayer). */
enum class Prayer(private val nameRes: Int, private val abbrRes: Int) {
    FAJR(R.string.prayer_fajr, R.string.prayer_abbr_fajr),
    SUNRISE(R.string.prayer_sunrise, R.string.prayer_abbr_sunrise),
    DHUHR(R.string.prayer_dhuhr, R.string.prayer_abbr_dhuhr),
    ASR(R.string.prayer_asr, R.string.prayer_abbr_asr),
    MAGHRIB(R.string.prayer_maghrib, R.string.prayer_abbr_maghrib),
    ISHA(R.string.prayer_isha, R.string.prayer_abbr_isha);

    val displayName: String get() = L.s(nameRes)
    val abbr: String get() = L.s(abbrRes)

    val isPrayer: Boolean get() = this != SUNRISE

    fun label(abbreviated: Boolean) = if (abbreviated) abbr else displayName

    companion object {
        val obligatory = listOf(FAJR, DHUHR, ASR, MAGHRIB, ISHA)
    }
}

/** What happens when a prayer time arrives. */
enum class NotifyMode(private val labelRes: Int) {
    OFF(R.string.mode_off),
    SILENT(R.string.mode_silent_notification),
    BEEP(R.string.mode_beep),
    ADHAN(R.string.mode_adhan_sound),;
    val label: String get() = L.s(labelRes)
}

enum class AsrMethod(private val labelRes: Int, val shadowFactor: Int) {
    STANDARD(R.string.asr_standard_shafi_i_maliki_hanbali, 1),
    HANAFI(R.string.asr_hanafi, 2),;
    val label: String get() = L.s(labelRes)
}

enum class HighLatitudeRule(private val labelRes: Int) {
    NONE(R.string.highlat_none),
    MIDDLE_OF_NIGHT(R.string.highlat_middle_of_the_night),
    SEVENTH_OF_NIGHT(R.string.highlat_one_seventh_of_the_night),
    TWILIGHT_ANGLE(R.string.highlat_twilight_angle),;
    val label: String get() = L.s(labelRes)
}

/** Where the adhan / alarm sound comes from. */
enum class SoundSource { BUNDLED, RINGTONE, CUSTOM_FILE }
