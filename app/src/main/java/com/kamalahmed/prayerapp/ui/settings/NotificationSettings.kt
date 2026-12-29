package com.kamalahmed.prayerapp.ui.settings

import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.R

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kamalahmed.prayerapp.alarm.AdhanService
import com.kamalahmed.prayerapp.alarm.Sounds
import com.kamalahmed.prayerapp.alarm.SystemStatus
import com.kamalahmed.prayerapp.core.model.NotifyMode
import com.kamalahmed.prayerapp.core.model.Prayer
import com.kamalahmed.prayerapp.core.model.SoundSource
import com.kamalahmed.prayerapp.ui.common.CardGroup
import com.kamalahmed.prayerapp.ui.common.ListRow
import com.kamalahmed.prayerapp.ui.common.RowDivider
import com.kamalahmed.prayerapp.ui.common.SectionHeader
import com.kamalahmed.prayerapp.ui.common.SliderRow
import com.kamalahmed.prayerapp.ui.common.StepperRow
import com.kamalahmed.prayerapp.ui.common.SubScreen
import com.kamalahmed.prayerapp.ui.common.SwitchRow
import com.kamalahmed.prayerapp.ui.times.icon

@Composable
fun NotificationSettingsScreen(vm: SettingsViewModel, onBack: () -> Unit, onSound: () -> Unit) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val st = s ?: return
    val ctx = LocalContext.current
    var fullScreenPrompt by remember { mutableStateOf(false) }
    SubScreen(L.s(R.string.notification_notifications_adhan), onBack) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            SectionHeader(L.s(R.string.notification_per_prayer))
            CardGroup {
                Prayer.entries.forEachIndexed { i, p ->
                    var open by remember { mutableStateOf(false) }
                    ListRow(p.displayName, subtitle = st.mode(p).label, leading = st.mode(p).icon(), onClick = { open = true }) {
                        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                            NotifyMode.entries.forEach { m ->
                                DropdownMenuItem(text = { Text(m.label) }, leadingIcon = { Icon(m.icon(), null) }, onClick = {
                                    open = false
                                    vm.update { it.copy(notifyModes = it.notifyModes + (p to m)) }
                                })
                            }
                        }
                    }
                    if (i < Prayer.entries.lastIndex) RowDivider()
                }
            }
            SectionHeader(L.s(R.string.notification_adhan_sound))
            CardGroup {
                ListRow(L.s(R.string.notification_sound), subtitle = Sounds.displayName(st.soundName), onClick = onSound)
                RowDivider()
                SwitchRow(L.s(R.string.notification_show_full_screen_notification), st.fullScreenAlarm, L.s(R.string.notification_lock_screen_alarm_with_stop)) { on ->
                    vm.update { it.copy(fullScreenAlarm = on) }
                    if (on && !AdhanService.canUseFullScreen(ctx)) fullScreenPrompt = true
                }
                RowDivider()
                StepperRow(L.s(R.string.alarm_activity_snooze), L.s(R.string.iqamah_min, L.arg(st.snoozeMinutes)),
                    onMinus = { vm.update { it.copy(snoozeMinutes = (it.snoozeMinutes - 1).coerceAtLeast(1)) } },
                    onPlus = { vm.update { it.copy(snoozeMinutes = (it.snoozeMinutes + 1).coerceAtMost(60)) } })
                RowDivider()
                SwitchRow(L.s(R.string.notification_vibrate), st.vibrate) { on -> vm.update { it.copy(vibrate = on) } }
                RowDivider()
                SwitchRow(L.s(R.string.notification_adhan_dua), st.adhanDua, L.s(R.string.notification_show_the_dua_after_the)) { on -> vm.update { it.copy(adhanDua = on) } }
            }
            SectionHeader(L.s(R.string.sec_reminders))
            CardGroup {
                StepperRow(L.s(R.string.notification_pre_prayer_reminder), if (st.preReminderMinutes == 0) L.s(R.string.off_lower) else L.s(R.string.iqamah_min_before, L.arg(st.preReminderMinutes)),
                    onMinus = { vm.update { it.copy(preReminderMinutes = (it.preReminderMinutes - 5).coerceAtLeast(0)) } },
                    onPlus = { vm.update { it.copy(preReminderMinutes = (it.preReminderMinutes + 5).coerceAtMost(60)) } })
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    if (fullScreenPrompt) {
        AlertDialog(
            onDismissRequest = { fullScreenPrompt = false },
            title = { Text(L.s(R.string.notification_allow_full_screen_alarms)) },
            text = {
                Text(
                    L.s(R.string.notification_android_14_requires_you_to),
                )
            },
            confirmButton = {
                TextButton(onClick = { fullScreenPrompt = false; SystemStatus.open(ctx, SystemStatus.fullScreenSettings(ctx)) }) { Text(L.s(R.string.notification_open_settings)) }
            },
            dismissButton = { TextButton(onClick = { fullScreenPrompt = false }) { Text(L.s(R.string.notification_later)) } },
        )
    }
}

@Composable
fun SoundSettingsScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val playing by vm.playing.collectAsStateWithLifecycle()
    val st = s ?: return
    val ctx = LocalContext.current

    val ringtoneLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val uri: Uri? = if (Build.VERSION.SDK_INT >= 33)
                res.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            else @Suppress("DEPRECATION") res.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            val title = uri?.let { RingtoneManager.getRingtone(ctx, it)?.getTitle(ctx) } ?: "Ringtone"
            vm.setRingtone(uri, title)
        }
    }
    val fileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importCustom(uri)
    }

    SubScreen(L.s(R.string.notification_adhan_sound), onBack) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            SectionHeader(L.s(R.string.notification_built_in))
            CardGroup {
                Sounds.bundled.forEachIndexed { i, b ->
                    val selected = st.soundSource == SoundSource.BUNDLED && st.bundledSound == b.id
                    ListRow(b.label, onClick = {
                        vm.update { it.copy(soundSource = SoundSource.BUNDLED, bundledSound = b.id, fajrBundledSound = b.id, soundName = b.stored) }
                    }, showChevron = false) { RadioButton(selected = selected, onClick = null) }
                    if (i < Sounds.bundled.lastIndex) RowDivider()
                }
            }
            SectionHeader(L.s(R.string.notification_your_sounds))
            CardGroup {
                ListRow(
                    L.s(R.string.notification_system_ringtone_alarm),
                    subtitle = if (st.soundSource == SoundSource.RINGTONE) Sounds.displayName(st.soundName) else L.s(R.string.notification_pick_any_ringtone_alarm_or),
                    onClick = {
                        ringtoneLauncher.launch(Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                            putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALL)
                            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                            putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, L.s(R.string.notification_adhan_sound))
                            if (st.soundSource == SoundSource.RINGTONE) putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, st.soundUri?.let(Uri::parse))
                        })
                    },
                ) { RadioButton(selected = st.soundSource == SoundSource.RINGTONE, onClick = null) }
                RowDivider()
                ListRow(
                    L.s(R.string.notification_custom_audio_file),
                    subtitle = if (st.soundSource == SoundSource.CUSTOM_FILE) Sounds.displayName(st.soundName) else L.s(R.string.notification_mp3_ogg_m4a_wav_from),
                    onClick = { fileLauncher.launch(arrayOf("audio/*")) },
                ) { RadioButton(selected = st.soundSource == SoundSource.CUSTOM_FILE, onClick = null) }
            }
            SectionHeader(L.s(R.string.notification_playback))
            CardGroup {
                SliderRow(L.s(R.string.notification_maximum_play_time), st.maxPlaySeconds.toFloat(), 15f..900f, formatDuration(st.maxPlaySeconds), onChange = { v ->
                    vm.update { it.copy(maxPlaySeconds = (v / 15).toInt() * 15) }
                })
                RowDivider()
                SwitchRow(L.s(R.string.notification_loop_until_stopped_max_time), st.loopSound) { on -> vm.update { it.copy(loopSound = on) } }
                RowDivider()
                SwitchRow(L.s(R.string.notification_use_alarm_volume), st.useAlarmStream, if (st.useAlarmStream) L.s(R.string.notification_plays_even_when_the_phone) else L.s(R.string.notification_uses_media_volume)) { on ->
                    vm.update { it.copy(useAlarmStream = on) }
                }
                RowDivider()
                SliderRow(L.s(R.string.iqamah_volume), st.volumePercent.toFloat(), 10f..100f, L.digits("${st.volumePercent}%"), onChange = { v ->
                    vm.update { it.copy(volumePercent = v.toInt()) }
                })
            }
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                if (playing != null) {
                    Button(onClick = vm::stopPreview) { Icon(Icons.Filled.Stop, null); Text(L.s(R.string.notification_stop_preview)) }
                } else {
                    Button(onClick = vm::preview) { Icon(Icons.Filled.PlayArrow, null); Text(L.s(R.string.notification_play_preview)) }
                }
            }
            Text(
                L.s(R.string.notification_the_adhan_is_played_by),
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

fun formatDuration(sec: Int): String = when {
    sec < 60 -> L.s(R.string.iqamah_s, L.arg(sec))
    sec % 60 == 0 -> L.s(R.string.iqamah_min, L.arg(sec / 60))
    else -> L.s(R.string.notification_min_s, L.arg(sec / 60), L.arg(sec % 60))
}
