package com.kamalahmed.prayerapp.ui.streaks

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kamalahmed.prayerapp.history.HistoryNav
import com.kamalahmed.prayerapp.insights.CoachAction
import com.kamalahmed.prayerapp.ui.history.HistoryScreen
import com.kamalahmed.prayerapp.ui.history.HistoryViewModel
import com.kamalahmed.prayerapp.ui.nav.ImmersiveNav
import com.kamalahmed.prayerapp.ui.nav.LogTarget
import com.kamalahmed.prayerapp.ui.settings.SettingsDest

@Composable
fun StreaksScreen(vm: HistoryViewModel = hiltViewModel(), onOpenSettings: (SettingsDest) -> Unit = {}) {
    var reset by rememberSaveable { mutableLongStateOf(0L) }
    val request by HistoryNav.pending.collectAsStateWithLifecycle()
    LaunchedEffect(request) {
        request?.let {
            vm.open(it); reset = it.id
            HistoryNav.consume(it)
        }
    }
    Column(Modifier.fillMaxSize()) {
        com.kamalahmed.prayerapp.hafezi.ProvideHafeziDays {
            HistoryScreen(vm, reset, onOpenSettings = onOpenSettings) { action ->
                when (action) {
                    CoachAction.IQAMAH_ALARM -> onOpenSettings(SettingsDest.IQAMA)
                    CoachAction.PRAYER_ALERTS -> onOpenSettings(SettingsDest.NOTIFICATIONS)
                    CoachAction.NAFL -> ImmersiveNav.openLog(LogTarget.NAFL, fromHistory = true)
                    CoachAction.QADA -> ImmersiveNav.openLog(LogTarget.QADA, fromHistory = true)
                    CoachAction.STATS -> Unit
                }
            }
        }
    }
}
