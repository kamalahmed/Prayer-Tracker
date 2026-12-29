package com.kamalahmed.prayerapp.core.i18n

import com.kamalahmed.prayerapp.R

/** Display form of a stored city name. Storage keeps the original, locale-independent text. */
fun cityLabel(stored: String): String = when {
    !L.isBangla -> stored
    stored == "Sharjah" -> L.s(R.string.city_sharjah)
    stored.startsWith("Near ") -> L.s(R.string.city_near, stored.removePrefix("Near "))
    stored.isNotEmpty() && stored.all { it.isDigit() || it in ".,- " } -> L.digits(stored)
    else -> stored
}
