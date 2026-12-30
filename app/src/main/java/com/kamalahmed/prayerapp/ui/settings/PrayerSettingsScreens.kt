package com.kamalahmed.prayerapp.ui.settings

import com.kamalahmed.prayerapp.R

import com.kamalahmed.prayerapp.core.i18n.L

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.widget.Toast
import com.kamalahmed.prayerapp.core.model.AsrMethod
import com.kamalahmed.prayerapp.core.model.HighLatitudeRule
import com.kamalahmed.prayerapp.core.model.Prayer
import com.kamalahmed.prayerapp.core.model.TimeFormat
import com.kamalahmed.prayerapp.core.prayer.CalculationMethod
import com.kamalahmed.prayerapp.core.prayer.PrayerSchedule
import com.kamalahmed.prayerapp.data.prayer.toCalcParams
import com.kamalahmed.prayerapp.data.settings.AppSettings
import com.kamalahmed.prayerapp.ui.common.CardGroup
import com.kamalahmed.prayerapp.ui.common.FittedLabel
import com.kamalahmed.prayerapp.ui.common.ListRow
import com.kamalahmed.prayerapp.ui.common.RowDivider
import com.kamalahmed.prayerapp.ui.common.SectionHeader
import com.kamalahmed.prayerapp.ui.common.SliderRow
import com.kamalahmed.prayerapp.ui.common.StepperRow
import com.kamalahmed.prayerapp.ui.common.SubScreen
import com.kamalahmed.prayerapp.ui.common.SwitchRow
import java.time.LocalDate
import java.util.Locale
import kotlin.math.roundToInt

@Composable
private fun RadioRow(title: String, selected: Boolean, subtitle: String? = null, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().selectable(selected = selected, onClick = onClick, role = Role.RadioButton).padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null, modifier = Modifier.padding(8.dp))
        Column(Modifier.padding(vertical = 8.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun Messages(vm: SettingsViewModel) {
    val ctx = LocalContext.current
    val msg by vm.message.collectAsStateWithLifecycle()
    LaunchedEffect(msg) { msg?.let { Toast.makeText(ctx, it, Toast.LENGTH_SHORT).show(); vm.message.value = null } }
}

/** Today's times for the current settings — shown live while changing calculation options. */
@Composable
private fun TodayPreview(s: AppSettings) {
    val day = remember(s) { runCatching { PrayerSchedule(s.toCalcParams()).day(LocalDate.now()) }.getOrNull() }
    CardGroup {
        Row(Modifier.fillMaxWidth().padding(12.dp)) {
            if (day == null) Text(L.s(R.string.prayer_settings_invalid_settings)) else Prayer.entries.forEach { p ->
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (L.isBangla) FittedLabel(p.displayName, p.abbr, MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    else Text(p.abbr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(TimeFormat.time(day[p], s.use24h, showAmPm = false), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun CalculationScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    val s = vm.settings.collectAsStateWithLifecycle().value ?: return
    SubScreen(L.s(R.string.prayer_settings_calculation), onBack) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            SectionHeader(L.s(R.string.prayer_settings_today_with_these_settings))
            TodayPreview(s)
            SectionHeader(L.s(R.string.prayer_settings_method))
            CardGroup {
                CalculationMethod.entries.forEach { m ->
                    val angles = if (m.ishaInterval > 0) L.s(R.string.prayer_settings_fajr_isha_min, L.arg(m.fajrAngle), L.arg(m.ishaInterval)) else L.s(R.string.prayer_settings_fajr_isha, L.arg(m.fajrAngle), L.arg(m.ishaAngle))
                    RadioRow(m.label, s.calcMethod == m.name, angles) { vm.update { it.copy(calcMethod = m.name) } }
                }
            }
            SectionHeader(L.s(R.string.prayer_asr))
            CardGroup {
                AsrMethod.entries.forEach { a -> RadioRow(a.label, s.asrMethod == a) { vm.update { it.copy(asrMethod = a) } } }
            }
            SectionHeader(L.s(R.string.prayer_settings_high_latitude_rule))
            CardGroup {
                HighLatitudeRule.entries.forEach { r -> RadioRow(r.label, s.highLatRule == r) { vm.update { it.copy(highLatRule = r) } } }
            }
            StartTimeAdjustments(s) { change -> vm.update(change) }
        }
    }
}

@Composable
fun LocationScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    val s = vm.settings.collectAsStateWithLifecycle().value ?: return
    Messages(vm)
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { r ->
        if (r.values.any { it }) { vm.update { it.copy(autoLocation = true) }; vm.refreshLocation() }
        else vm.message.value = L.s(R.string.prayer_settings_location_permission_denied_choos)
    }
    fun enableAuto() {
        if (vm.hasLocationPermission()) { vm.update { it.copy(autoLocation = true) }; vm.refreshLocation() }
        else permission.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
    }
    SubScreen(L.s(R.string.prayer_settings_location), onBack) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            SectionHeader(L.s(R.string.prayer_settings_current))
            CardGroup {
                ListRow(com.kamalahmed.prayerapp.core.i18n.cityLabel(s.cityName), subtitle = L.digits(String.format(Locale.US, "%.4f, %.4f · %s", s.latitude, s.longitude, s.timeZoneId)), leading = Icons.Filled.MyLocation)
            }
            SectionHeader(L.s(R.string.onboarding_automatic))
            CardGroup {
                SwitchRow(L.s(R.string.prayer_settings_automatic_location), s.autoLocation, subtitle = L.s(R.string.prayer_settings_uses_network_gps_occasionally_lo)) { on ->
                    if (on) enableAuto() else vm.update { it.copy(autoLocation = false) }
                }
                if (s.autoLocation) {
                    RowDivider()
                    ListRow(L.s(R.string.prayer_settings_update_now), onClick = { vm.refreshLocation() })
                    RowDivider()
                    SliderRow(L.s(R.string.prayer_settings_geofence), s.geofenceKm.toFloat(), 1f..50f, L.s(R.string.qibla_km, L.arg(s.geofenceKm))) { v ->
                        vm.update { it.copy(geofenceKm = v.roundToInt()) }
                    }
                    Text(
                        L.s(R.string.prayer_settings_times_are_only_recalculated_when),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                    )
                }
            }
            SectionHeader(L.s(R.string.prayer_settings_choose_a_city))
            CardGroup {
                CitySearch(selectedLabel = s.cityName.takeIf { !s.autoLocation }, onPick = { vm.setCity(it) })
            }
            SectionHeader(L.s(R.string.prayer_settings_enter_coordinates))
            CardGroup {
                ManualCoordinates { la, lo -> vm.setManualLocation(la, lo, null) }
            }
        }
    }
}

@Composable
fun TimeSettingsScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    val s = vm.settings.collectAsStateWithLifecycle().value ?: return
    SubScreen(L.s(R.string.prayer_settings_time), onBack) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            SectionHeader(L.s(R.string.prayer_settings_format))
            CardGroup {
                SwitchRow(L.s(R.string.prayer_settings_24_hour_clock), s.use24h) { v -> vm.update { it.copy(use24h = v) } }
                RowDivider()
                SwitchRow(L.s(R.string.prayer_settings_abbreviated_prayer_names), s.abbreviations, subtitle = L.s(R.string.prayer_settings_fjr_dhr_asr_mgb_ish)) { v -> vm.update { it.copy(abbreviations = v) } }
            }
            SectionHeader(L.s(R.string.prayer_settings_hijri_date))
            CardGroup {
                StepperRow(L.s(R.string.prayer_settings_adjustment), if (s.hijriAdjust > 0) L.s(R.string.prayer_settings_day_2, L.arg(s.hijriAdjust)) else L.s(R.string.prayer_settings_day, L.arg(s.hijriAdjust)),
                    onMinus = { vm.update { it.copy(hijriAdjust = (it.hijriAdjust - 1).coerceAtLeast(-2)) } },
                    onPlus = { vm.update { it.copy(hijriAdjust = (it.hijriAdjust + 1).coerceAtMost(2)) } })
                RowDivider()
                SwitchRow(L.s(R.string.prayer_settings_advance_after_maghrib), s.autoIncrementHijri, subtitle = L.s(R.string.prayer_settings_the_islamic_day_starts_at)) { v ->
                    vm.update { it.copy(autoIncrementHijri = v) }
                }
            }
            SectionHeader(L.s(R.string.prayer_settings_after_a_prayer_starts))
            CardGroup {
                StepperRow(L.s(R.string.prayer_settings_count_up), if (s.countUpMinutes == 0) L.s(R.string.mode_off) else L.s(R.string.iqamah_min, L.arg(s.countUpMinutes)),
                    onMinus = { vm.update { it.copy(countUpMinutes = (it.countUpMinutes - 5).coerceAtLeast(0)) } },
                    onPlus = { vm.update { it.copy(countUpMinutes = (it.countUpMinutes + 5).coerceAtMost(90)) } })
                Text(
                    L.s(R.string.prayer_settings_shows_time_elapsed_since_the),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                )
            }
        }
    }
}

@Composable
fun IqamaScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    val s = vm.settings.collectAsStateWithLifecycle().value ?: return
    val ctx = LocalContext.current
    var pending by remember { mutableStateOf<Prayer?>(null) }
    var fridayPending by remember { mutableStateOf(false) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val prayer = pending
        val friday = fridayPending // Snapshot before resetting state; the ViewModel update is asynchronous.
        if (granted) vm.update { old -> if (friday) old.copy(jumuahNotify = true) else old.copy(iqamaNotifications = old.iqamaNotifications + listOfNotNull(prayer)) }
        else vm.message.value = L.s(R.string.prayer_settings_notifications_are_not_allowed_th)
        pending = null; fridayPending = false
    }
    fun notify(prayer: Prayer?, on: Boolean) {
        if (on && android.os.Build.VERSION.SDK_INT >= 33 && androidx.core.content.ContextCompat.checkSelfPermission(ctx,Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            pending = prayer; fridayPending = prayer == null
            com.kamalahmed.prayerapp.core.safety.guard("Iqamah","notification permission") { permission.launch(Manifest.permission.POST_NOTIFICATIONS) }
        } else vm.update { old ->
            if (prayer == null) old.copy(jumuahNotify = on)
            else old.copy(iqamaNotifications = if (on) old.iqamaNotifications + prayer else old.iqamaNotifications - prayer)
        }
    }
    val playing by vm.playing.collectAsStateWithLifecycle()
    val ringtone = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        com.kamalahmed.prayerapp.core.safety.guard("Iqamah","ringtone result") {
            if (res.resultCode == android.app.Activity.RESULT_OK) {
                val uri: android.net.Uri? = if (android.os.Build.VERSION.SDK_INT >= 33)
                    res.data?.getParcelableExtra(android.media.RingtoneManager.EXTRA_RINGTONE_PICKED_URI, android.net.Uri::class.java)
                else @Suppress("DEPRECATION") res.data?.getParcelableExtra(android.media.RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
                if (uri != null) {
                    val title = runCatching { android.media.RingtoneManager.getRingtone(ctx, uri)?.getTitle(ctx) }.getOrNull() ?: "Ringtone"
                    vm.update { it.copy(iqamahSound = AppSettings.IQAMAH_RINGTONE, iqamahSoundUri = uri.toString(), iqamahSoundName = title) }
                }
            }
        }
    }
    Messages(vm)
    SubScreen(L.s(R.string.prayer_settings_iqamah),onBack) {
        IqamahSettingsContent(s,{ change -> vm.update(change) },::notify,
            onPickRingtone = {
                com.kamalahmed.prayerapp.core.safety.guard("Iqamah","ringtone picker") {
                    ringtone.launch(android.content.Intent(android.media.RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                        putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_TYPE, android.media.RingtoneManager.TYPE_ALARM or android.media.RingtoneManager.TYPE_RINGTONE)
                        putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                        putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                        putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_TITLE, L.s(R.string.iqamah_iqamah_alarm_sound))
                        s.iqamahSoundUri?.takeIf { s.iqamahSound == AppSettings.IQAMAH_RINGTONE }?.let { putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, android.net.Uri.parse(it)) }
                    })
                }
            },
            onPreview = { on -> if (on) vm.previewIqamah() else vm.stopPreview() },
            previewing = playing?.let { it.preview && it.isIqamah } == true)
    }
}

@Composable
fun AppScreen(vm: SettingsViewModel, onBack: () -> Unit, onOnboarding: () -> Unit, updateVm: com.kamalahmed.prayerapp.update.UpdateViewModel? = null) {
    var confirmReset by remember { mutableStateOf(false) }
    SubScreen(L.s(R.string.prayer_settings_app), onBack) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            SectionHeader(L.s(R.string.prayer_settings_about))
            CardGroup {
                ListRow(L.s(R.string.prayer_settings_prayer_app), subtitle = L.s(R.string.prayer_settings_version_offline_prayer_times_adh, com.kamalahmed.prayerapp.BuildConfig.VERSION_NAME.toString()))
                RowDivider()
                ListRow(L.s(R.string.prayer_settings_adhan_recordings), subtitle = L.s(R.string.prayer_settings_beautiful_adhan_ogg_by_adam))
                RowDivider()
                ListRow(L.s(R.string.prayer_settings_city_database), subtitle = L.s(R.string.prayer_settings_world_cities_from_geonames_geona))
                RowDivider()
                ListRow(L.s(R.string.prayer_settings_privacy), subtitle = L.s(R.string.prayer_settings_no_accounts_no_analytics_locatio))
            }
            if (updateVm != null) com.kamalahmed.prayerapp.update.UpdateSection(updateVm)
            DiagnosticsSection()
            SectionHeader(L.s(R.string.prayer_settings_manage))
            CardGroup {
                ListRow(L.s(R.string.prayer_settings_show_onboarding_again), onClick = onOnboarding)
                RowDivider()
                ListRow(L.s(R.string.prayer_settings_reset_all_settings_2), subtitle = L.s(R.string.prayer_settings_prayer_log_and_widgets_are), onClick = { confirmReset = true })
            }
            Spacer(Modifier.height(8.dp))
        }
    }
    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text(L.s(R.string.prayer_settings_reset_all_settings)) },
            text = { Text(L.s(R.string.prayer_settings_calculation_location_notificatio)) },
            confirmButton = { TextButton(onClick = { vm.resetAll(); confirmReset = false }) { Text(L.s(R.string.qada_reset_2)) } },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text(L.s(R.string.backup_cancel)) } },
        )
    }
}

/** Settings > App > Diagnostics: last crash and recent handled errors, stored only on this device. */
@Composable
fun DiagnosticsSection() {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
    var version by remember { mutableStateOf(0) }
    val last = remember(version) { com.kamalahmed.prayerapp.core.safety.CrashLog.lastCrash(ctx) }
    var show by remember { mutableStateOf(false) }
    SectionHeader(L.s(R.string.prayer_settings_diagnostics))
    CardGroup {
        ListRow(
            L.s(R.string.prayer_settings_last_crash_report),
            subtitle = last?.lineSequence()?.firstOrNull()?.removePrefix("CRASH at ") ?: L.s(R.string.prayer_settings_no_crashes_recorded),
            onClick = if (last != null) ({ show = true }) else null,
        )
        RowDivider()
        ListRow(L.s(R.string.prayer_settings_copy_diagnostics), subtitle = L.s(R.string.prayer_settings_copies_the_crash_and_error), onClick = {
            clipboard.setText(androidx.compose.ui.text.AnnotatedString(com.kamalahmed.prayerapp.core.safety.CrashLog.diagnostics(ctx)))
            Toast.makeText(ctx, L.s(R.string.prayer_settings_diagnostics_copied), Toast.LENGTH_SHORT).show()
        })
        RowDivider()
        ListRow(L.s(R.string.prayer_settings_clear_diagnostics), onClick = { com.kamalahmed.prayerapp.core.safety.CrashLog.clear(ctx); version++ })
    }
    if (show && last != null) {
        AlertDialog(
            onDismissRequest = { show = false },
            title = { Text(L.s(R.string.prayer_settings_last_crash)) },
            text = { Text(last.take(3_000), modifier = Modifier.verticalScroll(rememberScrollState()), style = MaterialTheme.typography.bodySmall) },
            confirmButton = { TextButton(onClick = { show = false }) { Text(L.s(R.string.prayer_settings_close)) } },
        )
    }
}
