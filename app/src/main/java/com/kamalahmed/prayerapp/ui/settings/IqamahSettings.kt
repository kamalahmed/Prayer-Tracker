package com.kamalahmed.prayerapp.ui.settings

import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.R

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.kamalahmed.prayerapp.alarm.Iqamah
import com.kamalahmed.prayerapp.alarm.Sounds
import com.kamalahmed.prayerapp.core.model.Prayer
import com.kamalahmed.prayerapp.core.safety.guard
import com.kamalahmed.prayerapp.core.prayer.PrayerSchedule
import com.kamalahmed.prayerapp.data.prayer.toCalcParams
import com.kamalahmed.prayerapp.data.settings.AppSettings
import com.kamalahmed.prayerapp.nafl.Clock12
import com.kamalahmed.prayerapp.ui.common.*
import java.time.LocalDate

/** Quick choices for "minutes before iqamah"; the stepper still allows any 0–180 value. */
val IqamahLeadPresets = listOf(0, 5, 10, 15, 20)

fun iqamahLeadLabel(lead: Int) = if (lead == 0) L.s(R.string.iqamah_at_iqamah) else L.s(R.string.iqamah_min_before, L.arg(lead))

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LeadChips(lead: Int, onPick: (Int) -> Unit) {
    FlowRow(Modifier.padding(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        IqamahLeadPresets.forEach { m ->
            FilterChip(selected = lead == m, onClick = { onPick(m) }, label = { Text(if (m == 0) L.s(R.string.iqamah_at_iqamah) else L.s(R.string.iqamah_min, L.arg(m))) })
        }
    }
}

@Composable
fun IqamahSettingsContent(
    s: AppSettings,
    update: ((AppSettings)->AppSettings)->Unit,
    notify: (Prayer?,Boolean)->Unit,
    onPickRingtone: () -> Unit = {},
    onPreview: (Boolean) -> Unit = {},
    previewing: Boolean = false,
) {
    val context = LocalContext.current
    fun pick(minute: Int,save: (Int)->Unit) {
        guard("Iqamah","clock picker") {
            TimePickerDialog(context,{ _,h,m -> save(h*60+m) },minute/60,minute%60,false).show()
        }
    }
    val day = remember(s) { runCatching { PrayerSchedule(s.toCalcParams()).day(LocalDate.now()) }.getOrNull() }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
        CardGroup {
            SwitchRow(L.s(R.string.iqamah_show_iqamah_times),s.iqamaEnabled,subtitle = L.s(R.string.iqamah_display_on_times_today_does)) { on -> update { it.copy(iqamaEnabled = on) } }
            Text(L.s(R.string.iqamah_two_separate_alerts_per_prayer),Modifier.padding(16.dp),style = MaterialTheme.typography.bodySmall)
        }
        Prayer.obligatory.forEach { p ->
            SectionHeader(p.displayName)
            val fixed = s.iqamaFixed[p]
            val offset = s.iqama(p).coerceIn(0,180)
            CardGroup {
                SwitchRow(L.s(R.string.iqamah_fixed_clock_time),fixed != null,subtitle = if (fixed == null) L.s(R.string.iqamah_minutes_after_adhan) else Clock12.label(fixed)) { on ->
                    update { old ->
                        val initial = day?.let { Iqamah.time(old,p,it[p]) }?.let { it.hour*60+it.minute } ?: 780
                        old.copy(iqamaFixed = if (on) old.iqamaFixed + (p to initial) else old.iqamaFixed - p)
                    }
                }
                if (fixed != null) ListRow(L.s(R.string.alarm_receiver_iqamah_at, L.arg(Clock12.label(fixed))),subtitle = L.s(R.string.iqamah_tap_to_set_am_pm),onClick = { pick(fixed) { minute -> update { it.copy(iqamaFixed = it.iqamaFixed + (p to minute)) } } })
                else StepperRow(L.s(R.string.iqamah_after_adhan),L.s(R.string.iqamah_min, L.arg(offset)),onMinus = { update { it.copy(iqamaMinutes = it.iqamaMinutes + (p to (offset-1).coerceAtLeast(0))) } },onPlus = { update { it.copy(iqamaMinutes = it.iqamaMinutes + (p to (offset+1).coerceAtMost(180))) } })
                val lead = (s.iqamaBefore[p] ?: 0).coerceIn(0,180)
                val enabled = p in s.iqamaNotifications
                day?.let { times ->
                    val at = Iqamah.time(s,p,times[p])
                    val alert = at?.minusMinutes(lead.toLong())
                    val nextDay = at != null && at.toLocalDate() > times[p].toLocalDate()
                    Text(when {
                        at == null -> L.s(R.string.iqamah_time_is_before_adhan_today)
                        enabled -> L.s(R.string.iqamah_today_iqamah_alarm, L.arg(Clock12.label(at.hour*60+at.minute)), L.arg((if (nextDay) L.s(R.string.iqamah_next_day) else "")), L.arg(Clock12.label(alert!!.hour*60+alert.minute)))
                        else -> L.s(R.string.iqamah_today_iqamah, L.arg(Clock12.label(at.hour*60+at.minute)), L.arg((if (nextDay) L.s(R.string.iqamah_next_day) else "")))
                    },Modifier.padding(16.dp),style = MaterialTheme.typography.bodySmall)
                }
                RowDivider()
                SwitchRow(L.s(R.string.notifications_before_iqamah_alarm),enabled,subtitle = L.s(R.string.iqamah_off_by_default_separate_from)) { notify(p,it) }
                if (enabled) {
                    LeadChips(lead) { m -> update { it.copy(iqamaBefore = it.iqamaBefore + (p to m)) } }
                    StepperRow(L.s(R.string.iqamah_custom_minutes_before),iqamahLeadLabel(lead),onMinus = { update { it.copy(iqamaBefore = it.iqamaBefore + (p to (lead-1).coerceAtLeast(0))) } },onPlus = { update { it.copy(iqamaBefore = it.iqamaBefore + (p to (lead+1).coerceAtMost(180))) } })
                    val loud = p !in s.iqamaQuiet
                    SwitchRow(L.s(R.string.iqamah_full_alarm_sound),loud,subtitle = if (loud) L.s(R.string.iqamah_alarm_volume_plays_the_iqamah) else L.s(R.string.iqamah_quiet_notification_uses_notification_volu)) { on ->
                        update { it.copy(iqamaQuiet = if (on) it.iqamaQuiet - p else it.iqamaQuiet + p) }
                    }
                }
            }
        }
        SectionHeader(L.s(R.string.iqamah_friday_jumu_ah_optional))
        CardGroup {
            SwitchRow(L.s(R.string.iqamah_jumu_ah_override),s.jumuahEnabled,subtitle = L.s(R.string.iqamah_replaces_friday_dhuhr_iqamah_only)) { on -> update { it.copy(jumuahEnabled = on) } }
            if (s.jumuahEnabled) {
                SwitchRow(L.s(R.string.iqamah_fixed_jumu_ah_time),s.jumuahFixed,subtitle = L.s(R.string.iqamah_clock_time_or_minutes_after)) { on -> update { it.copy(jumuahFixed = on) } }
                if (!s.jumuahFixed) StepperRow(L.s(R.string.iqamah_after_dhuhr_adhan),L.s(R.string.iqamah_min, L.arg(s.jumuahOffset)),onMinus = { update { it.copy(jumuahOffset = (it.jumuahOffset-1).coerceAtLeast(0)) } },onPlus = { update { it.copy(jumuahOffset = (it.jumuahOffset+1).coerceAtMost(180)) } })
                else ListRow(L.s(R.string.iqamah_jumu_ah_at, L.arg(Clock12.label(s.jumuahMinute))),subtitle = L.s(R.string.iqamah_fixed_clock_time_am_pm),onClick = { pick(s.jumuahMinute) { minute -> update { it.copy(jumuahMinute = minute) } } })
                SwitchRow(L.s(R.string.iqamah_before_jumu_ah_alarm),s.jumuahNotify,subtitle = L.s(R.string.iqamah_separate_friday_opt_in)) { notify(null,it) }
                if (s.jumuahNotify) {
                    LeadChips(s.jumuahBefore) { m -> update { it.copy(jumuahBefore = m) } }
                    StepperRow(L.s(R.string.iqamah_custom_minutes_before),iqamahLeadLabel(s.jumuahBefore),onMinus = { update { it.copy(jumuahBefore = (it.jumuahBefore-1).coerceAtLeast(0)) } },onPlus = { update { it.copy(jumuahBefore = (it.jumuahBefore+1).coerceAtMost(180)) } })
                    SwitchRow(L.s(R.string.iqamah_full_alarm_sound),!s.jumuahQuiet,subtitle = if (!s.jumuahQuiet) L.s(R.string.iqamah_alarm_volume) else L.s(R.string.iqamah_quiet_notification)) { on -> update { it.copy(jumuahQuiet = !on) } }
                }
            }
        }
        SectionHeader(L.s(R.string.iqamah_iqamah_alarm_sound))
        CardGroup {
            val choices = listOf(AppSettings.IQAMAH_SYSTEM_ALARM to Sounds.SYSTEM_ALARM_STORED) + Sounds.bundled.map { it.id to it.stored }
            choices.forEachIndexed { i, (id, label) ->
                if (i > 0) RowDivider()
                ListRow(Sounds.displayName(label), onClick = { update { it.copy(iqamahSound = id, iqamahSoundName = label) } }, showChevron = false) {
                    RadioButton(selected = s.iqamahSound == id, onClick = null)
                }
            }
            RowDivider()
            ListRow(L.s(R.string.iqamah_ringtone_alarm), subtitle = if (s.iqamahSound == AppSettings.IQAMAH_RINGTONE) Sounds.displayName(s.iqamahSoundName) else L.s(R.string.iqamah_pick_any_system_sound), onClick = onPickRingtone) {
                RadioButton(selected = s.iqamahSound == AppSettings.IQAMAH_RINGTONE, onClick = null)
            }
            RowDivider()
            ListRow(if (previewing) L.s(R.string.iqamah_stop_preview) else L.s(R.string.iqamah_preview_iqamah_alarm), subtitle = L.s(R.string.iqamah_plays_on_the_alarm_stream), onClick = { onPreview(!previewing) }, showChevron = false)
            RowDivider()
            SliderRow(L.s(R.string.iqamah_volume), s.iqamahVolume.toFloat(), 10f..100f, L.digits("${s.iqamahVolume}%")) { v -> update { it.copy(iqamahVolume = v.toInt().coerceIn(10,100)) } }
            SliderRow(L.s(R.string.iqamah_stop_after), s.iqamahMaxPlaySeconds.toFloat(), 10f..600f, L.s(R.string.iqamah_s, L.arg(s.iqamahMaxPlaySeconds))) { v -> update { it.copy(iqamahMaxPlaySeconds = v.toInt().coerceIn(10,600)) } }
            SwitchRow(L.s(R.string.iqamah_repeat_sound), s.iqamahLoop, subtitle = L.s(R.string.iqamah_loop_until_stop_or_the)) { on -> update { it.copy(iqamahLoop = on) } }
            SwitchRow(L.s(R.string.iqamah_full_screen_alarm), s.iqamahFullScreen, subtitle = L.s(R.string.iqamah_lock_screen_stop_button_like)) { on -> update { it.copy(iqamahFullScreen = on) } }
        }
        Text(L.s(R.string.iqamah_fixed_iqamah_times_before_adhan),Modifier.padding(16.dp),style = MaterialTheme.typography.bodySmall)
    }
}
