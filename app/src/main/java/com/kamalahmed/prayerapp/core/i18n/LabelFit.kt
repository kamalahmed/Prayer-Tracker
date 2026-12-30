package com.kamalahmed.prayerapp.core.i18n

/** Chooses between a full and a short label from measured widths. */
object LabelFit {
    /** The full label whenever it fits in [available]; the short one only when it truly does not. */
    fun pick(full: String, short: String, available: Float, width: (String) -> Float): String =
        if (full == short || width(full) <= available) full else short

    /** Scale (at most 1) that makes a label of [needed] width fit in [available]. */
    fun shrink(needed: Float, available: Float): Float =
        if (needed <= available || needed <= 0f || available <= 0f) 1f else available / needed
}
