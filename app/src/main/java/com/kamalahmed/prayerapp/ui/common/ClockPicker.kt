package com.kamalahmed.prayerapp.ui.common

import android.app.TimePickerDialog
import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.NumberPicker
import android.widget.Spinner
import android.widget.ArrayAdapter
import android.widget.TextView
import com.kamalahmed.prayerapp.R
import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.core.safety.guard
import java.text.DateFormatSymbols

/** Shows the system clock picker; in Bangla its AM/PM labels use the app's own words. */
fun showClockPicker(context: Context, minute: Int, use24h: Boolean, onPicked: (Int) -> Unit): TimePickerDialog {
    val dialog = TimePickerDialog(context, { _, h, m -> onPicked(h * 60 + m) }, minute / 60, minute % 60, use24h)
    if (L.isBangla && !use24h) dialog.setOnShowListener {
        guard("ClockPicker", "am/pm labels") {
            val root = dialog.window?.decorView ?: return@guard
            val system = DateFormatSymbols.getInstance(context.resources.configuration.locales[0]).amPmStrings
            relabel(root, system[0], system[1])
        }
    }
    dialog.show()
    return dialog
}

private fun relabel(v: View, am: String, pm: String) {
    val newAm = L.s(R.string.time_am_upper)
    val newPm = L.s(R.string.time_pm_upper)
    when (v) {
        is NumberPicker -> {
            val values = v.displayedValues
            if (values != null && values.size == 2 && values[0] == am && values[1] == pm) v.displayedValues = arrayOf(newAm, newPm)
        }
        is Spinner -> {
            val a = v.adapter
            if (a != null && a.count == 2 && a.getItem(0)?.toString() == am && a.getItem(1)?.toString() == pm) {
                val selected = v.selectedItemPosition
                v.adapter = ArrayAdapter(v.context, android.R.layout.simple_spinner_item, arrayOf(newAm, newPm)).apply {
                    setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                }
                v.setSelection(selected, false)
            }
        }
        is TextView -> when (v.text?.toString()) {
            am -> v.text = newAm
            pm -> v.text = newPm
        }
        is ViewGroup -> for (i in 0 until v.childCount) relabel(v.getChildAt(i), am, pm)
    }
}
