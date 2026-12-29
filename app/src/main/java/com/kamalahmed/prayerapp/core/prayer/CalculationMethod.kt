package com.kamalahmed.prayerapp.core.prayer

import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.R

import com.kamalahmed.prayerapp.core.model.Prayer

/**
 * Calculation method parameters.
 * @param ishaInterval if > 0, Isha = Maghrib + this many minutes instead of using [ishaAngle].
 * @param methodAdjustments built-in minute offsets (as published by the authority / adhan library).
 */
enum class CalculationMethod(
    private val labelRes: Int,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaInterval: Int = 0,
    val maghribAngle: Double = 0.0,
    val methodAdjustments: Map<Prayer, Int> = emptyMap(),
) {
    /** IACAD Dubai: 18.2° / 18.2°. Verified against published Sharjah times (no extra offsets). */
    DUBAI(R.string.calc_authority_of_dubai_uae, 18.2, 18.2),
    MUSLIM_WORLD_LEAGUE(R.string.calc_muslim_world_league, 18.0, 17.0, methodAdjustments = mapOf(Prayer.DHUHR to 1)),
    UMM_AL_QURA(R.string.calc_umm_al_qura_makkah, 18.5, 0.0, ishaInterval = 90),
    EGYPTIAN(R.string.calc_egyptian_general_authority, 19.5, 17.5, methodAdjustments = mapOf(Prayer.DHUHR to 1)),
    KARACHI(R.string.calc_university_of_islamic_sciences_karachi, 18.0, 18.0, methodAdjustments = mapOf(Prayer.DHUHR to 1)),
    NORTH_AMERICA(R.string.calc_isna_north_america, 15.0, 15.0, methodAdjustments = mapOf(Prayer.DHUHR to 1)),
    KUWAIT(R.string.calc_kuwait, 18.0, 17.5),
    QATAR(R.string.calc_qatar, 18.0, 0.0, ishaInterval = 90),
    GULF(R.string.calc_gulf_region, 19.5, 0.0, ishaInterval = 90),
    SINGAPORE(R.string.calc_singapore_malaysia, 20.0, 18.0, methodAdjustments = mapOf(Prayer.DHUHR to 1)),
    TURKEY(R.string.calc_diyanet_turkey, 18.0, 17.0,
        methodAdjustments = mapOf(Prayer.SUNRISE to -7, Prayer.DHUHR to 5, Prayer.ASR to 4, Prayer.MAGHRIB to 7)),
    TEHRAN(R.string.calc_institute_of_geophysics_tehran, 17.7, 14.0, maghribAngle = 4.5),
    MOONSIGHTING(R.string.calc_moonsighting_committee, 18.0, 18.0,
        methodAdjustments = mapOf(Prayer.DHUHR to 5, Prayer.MAGHRIB to 3));
    val label: String get() = L.s(labelRes)


    companion object {
        fun fromId(id: String): CalculationMethod = entries.firstOrNull { it.name == id } ?: DUBAI
    }
}
