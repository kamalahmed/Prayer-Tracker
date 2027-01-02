package com.kamalahmed.prayerapp.ui.settings

import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.R

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kamalahmed.prayerapp.core.prayer.CalculationMethod
import com.kamalahmed.prayerapp.ui.common.CardGroup
import com.kamalahmed.prayerapp.ui.common.ListRow
import com.kamalahmed.prayerapp.ui.common.RowDivider
import com.kamalahmed.prayerapp.ui.common.SectionHeader
import com.kamalahmed.prayerapp.ui.theme.Danger

/** Destinations reachable from the Settings root. */
enum class SettingsDest(val route: String) {
    NOTIFICATIONS("settings/notifications"),
    SOUND("settings/sound"),
    SYSTEM("settings/system"),
    CALCULATION("settings/calculation"),
    LOCATION("settings/location"),
    TIME("settings/time"),
    IQAMA("settings/iqama"),
    APP("settings/app"),
    BACKUP("settings/backup"),
    WIDGETS("settings/widgets"),
    QURAN("settings/quran"),
    HISTORY("settings/history"),
}

@Composable
fun SettingsScreen(vm: SettingsViewModel, open: (SettingsDest) -> Unit, available: Set<SettingsDest>, selected: SettingsDest? = null, banner: @Composable () -> Unit = {}) {
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refreshStatus() }
    val s by vm.settings.collectAsStateWithLifecycle()
    val status by vm.status.collectAsStateWithLifecycle()
    val st = s ?: return
    SettingsContent(st, status.hasProblem(st.fullScreenAlarm), open, available, selected, banner, onLanguage = { vm.setLanguage(it) })
}

/** Stateless settings list (testable without a ViewModel). [selected] is highlighted in list-detail mode. */
@Composable
fun SettingsContent(
    st: com.kamalahmed.prayerapp.data.settings.AppSettings, systemProblem: Boolean, open: (SettingsDest) -> Unit,
    available: Set<SettingsDest>, selected: SettingsDest? = null, banner: @Composable () -> Unit = {},
    onLanguage: (com.kamalahmed.prayerapp.core.i18n.AppLanguage) -> Unit = {},
) {
    fun go(d: SettingsDest): (() -> Unit)? = if (d in available) ({ open(d) }) else null

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text(L.s(R.string.nav_settings), fontSize = 30.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, top = 16.dp))
        banner()
        SectionHeader(L.s(R.string.settings_notification))
        CardGroup {
            ListRow(L.s(R.string.settings_prayer_alerts_adhan), subtitle = L.s(R.string.settings_per_prayer_mode_full_screen), onClick = go(SettingsDest.NOTIFICATIONS), selected = selected == SettingsDest.NOTIFICATIONS)
            RowDivider()
            ListRow(L.s(R.string.notification_adhan_sound), subtitle = com.kamalahmed.prayerapp.alarm.Sounds.displayName(st.soundName), onClick = go(SettingsDest.SOUND), selected = selected == SettingsDest.SOUND)
        }
        SectionHeader(L.s(R.string.alarm_activity_prayer))
        CardGroup {
            ListRow(L.s(R.string.prayer_settings_calculation), subtitle = CalculationMethod.fromId(st.calcMethod).label, onClick = go(SettingsDest.CALCULATION), selected = selected == SettingsDest.CALCULATION)
            RowDivider()
            ListRow(L.s(R.string.prayer_settings_location), subtitle = com.kamalahmed.prayerapp.core.i18n.cityLabel(st.cityName).let { if (st.autoLocation) L.s(R.string.settings_city_auto, it) else it }, onClick = go(SettingsDest.LOCATION), selected = selected == SettingsDest.LOCATION)
            RowDivider()
            ListRow(L.s(R.string.prayer_settings_time), subtitle = L.s(R.string.settings_24_hour_hijri_abbreviations_count), onClick = go(SettingsDest.TIME), selected = selected == SettingsDest.TIME)
            RowDivider()
            ListRow(L.s(R.string.settings_iqama), subtitle = if (st.iqamaEnabled) L.s(R.string.widget_on) else L.s(R.string.mode_off), onClick = go(SettingsDest.IQAMA), selected = selected == SettingsDest.IQAMA)
        }
        LanguageSetting(com.kamalahmed.prayerapp.core.i18n.AppLanguage.fromKey(st.language), onLanguage)
        SectionHeader(L.s(R.string.settings_device))
        CardGroup {
            ListRow(L.s(R.string.settings_system), onClick = go(SettingsDest.SYSTEM), selected = selected == SettingsDest.SYSTEM) {
                if (systemProblem) {
                    Box(Modifier.size(22.dp).background(Danger, CircleShape), contentAlignment = Alignment.Center) {
                        Text("!", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
            RowDivider()
            ListRow(L.s(R.string.backup_backup_restore), subtitle = L.s(R.string.settings_export_import_and_automatic_snapshots), onClick = go(SettingsDest.BACKUP), selected = selected == SettingsDest.BACKUP)
            RowDivider()
            ListRow(L.s(R.string.prayer_settings_app), subtitle = L.s(R.string.settings_about_updates_onboarding_reset), onClick = go(SettingsDest.APP), selected = selected == SettingsDest.APP)
        }
        SectionHeader(L.s(R.string.settings_widgets))
        CardGroup {
            ListRow(L.s(R.string.settings_widget_studio), subtitle = L.s(R.string.settings_themes_transparency_sizes_spacing), onClick = go(SettingsDest.WIDGETS), selected = selected == SettingsDest.WIDGETS)
            RowDivider()
            ListRow(L.s(R.string.settings_quran), subtitle = L.s(R.string.settings_quran_subtitle), onClick = go(SettingsDest.QURAN), selected = selected == SettingsDest.QURAN)
            ListRow(L.s(R.string.settings_history), subtitle = L.s(R.string.settings_history_tips), onClick = go(SettingsDest.HISTORY), selected = selected == SettingsDest.HISTORY)
        }
        Spacer(Modifier.height(24.dp))
        Text(
            L.s(R.string.settings_prayer_app, com.kamalahmed.prayerapp.BuildConfig.VERSION_NAME.toString()),
            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 24.dp),
        )
    }
}
