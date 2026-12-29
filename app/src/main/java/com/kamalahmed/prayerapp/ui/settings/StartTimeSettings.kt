package com.kamalahmed.prayerapp.ui.settings

import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.R

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.kamalahmed.prayerapp.core.model.Prayer
import com.kamalahmed.prayerapp.core.model.TimeFormat
import com.kamalahmed.prayerapp.core.prayer.PrayerDay
import com.kamalahmed.prayerapp.core.prayer.PrayerSchedule
import com.kamalahmed.prayerapp.core.prayer.StartTimeLimits
import com.kamalahmed.prayerapp.core.safety.guard
import com.kamalahmed.prayerapp.data.prayer.toCalcParams
import com.kamalahmed.prayerapp.data.settings.AppSettings
import com.kamalahmed.prayerapp.ui.common.*
import java.time.LocalDate
import java.time.ZonedDateTime

/** Pure helpers for the start-time editor (unit-tested). */
object StartTimeText {
    fun offset(min: Int): String {
        if (min == 0) return L.s(R.string.start_time_0_min)
        val sign = if (min > 0) "+" else "−"
        val a = kotlin.math.abs(min)
        return if (a < 60) L.s(R.string.start_time_min, L.arg(sign), L.arg(a)) else L.s(R.string.start_time_min_h_min, L.arg(sign), L.arg(a), L.arg(a / 60), L.arg(a % 60))
    }

    /** Offset that moves [calcMinute] to the masjid clock time [pickedMinute], taking the shorter way round midnight. */
    fun offsetFor(calcMinute: Int, pickedMinute: Int): Int {
        var d = pickedMinute - calcMinute
        if (d > 720) d -= 1440
        if (d < -720) d += 1440
        return d.coerceIn(StartTimeLimits.offsetRange)
    }

    fun summary(offset: Int, fixed: Int?, calculated: String?, final: String?, limited: Boolean): String {
        val base = when {
            fixed != null -> L.s(R.string.start_time_fixed_calculated, L.arg(final ?: ""), L.arg(calculated ?: "—"))
            offset != 0 -> L.s(R.string.start_time_calculated_2, L.arg(calculated ?: "—"), L.arg(offset(offset)), L.arg(final ?: "—"))
            else -> L.s(R.string.start_time_calculated, L.arg(calculated ?: "—"))
        }
        return if (limited) L.s(R.string.start_time_limited_to_keep_prayer_order, L.arg(base)) else base
    }
}

private fun minuteOf(z: ZonedDateTime) = z.hour * 60 + z.minute

@Composable
fun StartTimeAdjustments(s: AppSettings, update: ((AppSettings) -> AppSettings) -> Unit) {
    val today = remember { LocalDate.now() }
    val calculated: PrayerDay? = remember(s.calcMethod, s.latitude, s.longitude, s.timeZoneId, s.asrMethod, s.highLatRule) {
        runCatching { PrayerSchedule(s.copy(adjustments = emptyMap(), startFixed = emptyMap()).toCalcParams()).day(today) }.getOrNull()
    }
    val adjusted: PrayerDay? = remember(s) { runCatching { PrayerSchedule(s.toCalcParams()).day(today) }.getOrNull() }
    var editing by remember { mutableStateOf<Prayer?>(null) }
    SectionHeader(L.s(R.string.start_time_prayer_start_time_adhan))
    CardGroup {
        Text(
            L.s(R.string.start_time_these_change_when_each_prayer),
            Modifier.padding(16.dp), style = MaterialTheme.typography.bodySmall,
        )
        Prayer.entries.forEachIndexed { i, p ->
            RowDivider()
            val calc = calculated?.get(p)?.let { TimeFormat.time(it, s.use24h) }
            val fin = adjusted?.get(p)?.let { TimeFormat.time(it, s.use24h) }
            ListRow(p.displayName,
                subtitle = StartTimeText.summary(s.adjustment(p), s.startFixed[p], calc, fin, adjusted?.limited?.contains(p) == true),
                onClick = { editing = p })
        }
    }
    editing?.let { p ->
        StartTimeDialog(p, s, calculated?.get(p), onDismiss = { editing = null }) { offset, fixed ->
            update { old ->
                old.copy(
                    adjustments = old.adjustments + (p to offset.coerceIn(StartTimeLimits.offsetRange)),
                    startFixed = if (fixed != null && p.isPrayer) old.startFixed + (p to fixed.coerceIn(0, 1439)) else old.startFixed - p,
                )
            }
            editing = null
        }
    }
}

@Composable
private fun StartTimeDialog(p: Prayer, s: AppSettings, calculated: ZonedDateTime?, onDismiss: () -> Unit, onSave: (Int, Int?) -> Unit) {
    val context = LocalContext.current
    var fixedMode by remember { mutableStateOf(p.isPrayer && s.startFixed[p] != null) }
    var offset by remember { mutableIntStateOf(s.adjustment(p)) }
    var fixed by remember { mutableIntStateOf(s.startFixed[p] ?: calculated?.let { minuteOf(it.plusMinutes(s.adjustment(p).toLong())) } ?: 780) }
    fun setOffset(v: Int) { offset = v.coerceIn(StartTimeLimits.offsetRange) }
    fun pick(initial: Int, save: (Int) -> Unit) = guard("StartTime", "clock picker") {
        TimePickerDialog(context, { _, h, m -> save(h * 60 + m) }, initial / 60, initial % 60, s.use24h).show()
    }
    fun label(minute: Int) = TimeFormat.time(java.time.LocalTime.of(minute / 60, minute % 60), s.use24h)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(L.s(R.string.start_time_start_time, L.arg(p.displayName))) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(L.s(R.string.start_time_calculated_today, L.arg(calculated?.let { TimeFormat.time(it, s.use24h) } ?: "—")), style = MaterialTheme.typography.bodyMedium)
                ModeRow(L.s(R.string.start_time_calculated_time_offset), !fixedMode) { fixedMode = false }
                if (p.isPrayer) ModeRow(L.s(R.string.start_time_fixed_clock_time_every_day), fixedMode) { fixedMode = true }
                if (!fixedMode) {
                    Text(StartTimeText.offset(offset), style = MaterialTheme.typography.titleMedium)
                    listOf(listOf(-60, -15, -1), listOf(1, 15, 60)).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEach { d ->
                                OutlinedButton(onClick = { setOffset(offset + d) }, Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp)) {
                                    Text(if (d > 0) L.digits("+$d") else L.digits("−${-d}"))
                                }
                            }
                        }
                    }
                    Text(L.s(R.string.start_time_allowed_360_to_360_min), style = MaterialTheme.typography.bodySmall)
                    if (calculated != null) TextButton(onClick = {
                        pick(minuteOf(calculated.plusMinutes(offset.toLong()))) { m -> setOffset(StartTimeText.offsetFor(minuteOf(calculated), m)) }
                    }) { Text(L.s(R.string.start_time_set_from_the_masjid_s)) }
                    Text(L.s(R.string.start_time_new_start_today, L.arg(calculated?.plusMinutes(offset.toLong())?.let { TimeFormat.time(it, s.use24h) } ?: "—")), style = MaterialTheme.typography.bodySmall)
                } else {
                    OutlinedButton(onClick = { pick(fixed) { fixed = it } }) { Text(L.s(R.string.start_time_starts_at, L.arg(label(fixed)))) }
                    if (p == Prayer.ISHA) Text(L.s(R.string.start_time_isha_before_12_00_pm), style = MaterialTheme.typography.bodySmall)
                }
                Text(L.s(R.string.start_time_times_are_kept_in_order), style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { TextButton(onClick = { onSave(if (fixedMode) s.adjustment(p) else offset, if (fixedMode) fixed else null) }) { Text(L.s(R.string.nafl_save)) } },
        dismissButton = {
            Row {
                TextButton(onClick = { onSave(0, null) }) { Text(L.s(R.string.qada_reset_2)) }
                TextButton(onClick = onDismiss) { Text(L.s(R.string.backup_cancel)) }
            }
        },
    )
}

@Composable
private fun ModeRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().selectable(selected = selected, role = androidx.compose.ui.semantics.Role.RadioButton, onClick = onClick).padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected = selected, onClick = null); Spacer(Modifier.width(8.dp)); Text(label)
    }
}
