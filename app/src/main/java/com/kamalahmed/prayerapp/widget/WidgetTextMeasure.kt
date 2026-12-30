package com.kamalahmed.prayerapp.widget

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.util.DisplayMetrics
import android.util.TypedValue

/** Measures widget text the way the launcher's TextView will draw it. */
class WidgetTextMeasure(private val metrics: DisplayMetrics, val contentWidth: Float) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    fun width(text: String, sp: Float, weight: WidgetWeight): Float {
        paint.typeface = when (weight) {
            WidgetWeight.NORMAL -> Typeface.DEFAULT
            WidgetWeight.MEDIUM -> Typeface.create("sans-serif-medium", Typeface.NORMAL)
            WidgetWeight.BOLD -> Typeface.DEFAULT_BOLD
        }
        paint.textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, metrics)
        return paint.measureText(text) / metrics.density
    }

    companion object {
        fun of(context: Context, contentWidth: Float) = WidgetTextMeasure(context.resources.displayMetrics, contentWidth)
    }
}
