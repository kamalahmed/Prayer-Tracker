package com.kamalahmed.prayerapp.ui.settings

import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.R

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kamalahmed.prayerapp.alarm.SystemStatus
import com.kamalahmed.prayerapp.ui.common.CardGroup
import com.kamalahmed.prayerapp.ui.common.ListRow
import com.kamalahmed.prayerapp.ui.common.RowDivider
import com.kamalahmed.prayerapp.ui.common.SectionHeader
import com.kamalahmed.prayerapp.ui.common.SubScreen
import com.kamalahmed.prayerapp.ui.theme.AccentGreen
import com.kamalahmed.prayerapp.ui.theme.Danger

@Composable
fun SystemScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refreshStatus() }
    val status by vm.status.collectAsStateWithLifecycle()
    val s by vm.settings.collectAsStateWithLifecycle()
    val ctx = LocalContext.current

    @Composable
    fun item(title: String, ok: Boolean, okText: String, badText: String, fix: () -> Unit) {
        ListRow(
            title, subtitle = if (ok) okText else badText,
            leading = if (ok) Icons.Filled.CheckCircle else Icons.Filled.Error,
            leadingTint = if (ok) AccentGreen else Danger,
            onClick = fix,
        )
    }

    SubScreen(L.s(R.string.settings_system), onBack) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Text(
                L.s(R.string.system_these_system_settings_can_stop),
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            )
            CardGroup {
                item(L.s(R.string.onboarding_notifications), status.notificationsAllowed, L.s(R.string.onboarding_allowed), L.s(R.string.system_blocked_tap_to_allow)) {
                    SystemStatus.open(ctx, SystemStatus.notificationSettings(ctx))
                }
                RowDivider()
                item(L.s(R.string.system_adhan_notification_channel), !status.adhanChannelBlocked, L.s(R.string.system_enabled), L.s(R.string.system_turned_off_tap_to_enable)) {
                    SystemStatus.open(ctx, SystemStatus.notificationSettings(ctx))
                }
                RowDivider()
                item(L.s(R.string.system_alarms_reminders_exact_alarms), status.exactAlarmsAllowed, L.s(R.string.system_allowed_adhan_is_on_time), L.s(R.string.system_not_allowed_adhan_may_be)) {
                    SystemStatus.open(ctx, SystemStatus.exactAlarmSettings(ctx))
                }
                RowDivider()
                item(L.s(R.string.system_battery_optimisation), status.batteryUnrestricted, L.s(R.string.system_unrestricted), L.s(R.string.system_restricted_may_delay_or_kill)) {
                    SystemStatus.open(ctx, SystemStatus.batterySettings(ctx))
                }
                RowDivider()
                item(
                    L.s(R.string.system_full_screen_notifications), status.fullScreenAllowed || s?.fullScreenAlarm != true,
                    if (status.fullScreenAllowed) L.s(R.string.onboarding_allowed) else L.s(R.string.system_not_needed_setting_off), L.s(R.string.system_needed_for_the_lock_screen),
                ) { SystemStatus.open(ctx, SystemStatus.fullScreenSettings(ctx)) }
                RowDivider()
                item(L.s(R.string.prayer_settings_location), status.locationAllowed || s?.autoLocation != true, if (status.locationAllowed) L.s(R.string.onboarding_allowed) else L.s(R.string.system_manual_city_in_use), L.s(R.string.system_needed_for_automatic_location)) {
                    SystemStatus.open(ctx, SystemStatus.appDetails(ctx))
                }
            }
            SectionHeader(L.s(R.string.system_phone_maker_tips))
            Text(
                L.s(R.string.system_xiaomi_redmi_poco_settings_apps),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}
