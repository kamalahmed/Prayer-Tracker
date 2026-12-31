package com.kamalahmed.prayerapp.ui.streaks

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.kamalahmed.prayerapp.core.i18n.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kamalahmed.prayerapp.R
import com.kamalahmed.prayerapp.history.HistoryNav
import com.kamalahmed.prayerapp.history.HistoryRange
import com.kamalahmed.prayerapp.history.HistoryRequest
import com.kamalahmed.prayerapp.insights.CoachAction
import com.kamalahmed.prayerapp.ui.history.HistoryScreen
import com.kamalahmed.prayerapp.ui.history.HistoryViewModel
import com.kamalahmed.prayerapp.ui.history.Segmented
import com.kamalahmed.prayerapp.ui.settings.SettingsDest
import java.time.LocalDate

enum class StreaksTab(@param:StringRes @get:StringRes val label: Int) { HISTORY(R.string.tab_history), QADA(R.string.tab_qada), NAFL(R.string.tab_nafl) }

@Composable
fun StreaksScreen(vm: HistoryViewModel = hiltViewModel(), onOpenSettings: (SettingsDest) -> Unit = {}) {
    var tab by rememberSaveable { mutableStateOf(StreaksTab.HISTORY) }
    var reset by rememberSaveable { mutableLongStateOf(0L) }
    val request by HistoryNav.pending.collectAsStateWithLifecycle()
    LaunchedEffect(request) {
        request?.let {
            vm.open(it); tab = StreaksTab.HISTORY; reset = it.id
            HistoryNav.consume(it)
        }
    }
    val toHistory: (HistoryRange) -> Unit = { r -> vm.open(HistoryRequest(r, LocalDate.now())); reset++; tab = StreaksTab.HISTORY }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.streaks_title), fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Segmented(StreaksTab.entries.map { stringResource(it.label) }, tab.ordinal, { tab = StreaksTab.entries[it] })
        }
        when (tab) {
            StreaksTab.HISTORY -> com.kamalahmed.prayerapp.hafezi.ProvideHafeziDays { HistoryScreen(vm, reset) { action ->
                when (action) {
                    CoachAction.IQAMAH_ALARM -> onOpenSettings(SettingsDest.IQAMA)
                    CoachAction.PRAYER_ALERTS -> onOpenSettings(SettingsDest.NOTIFICATIONS)
                    CoachAction.NAFL -> tab = StreaksTab.NAFL
                    CoachAction.QADA -> tab = StreaksTab.QADA
                    CoachAction.STATS -> tab = StreaksTab.HISTORY
                }
            } }
            StreaksTab.QADA -> com.kamalahmed.prayerapp.ui.qada.QadaScreen(onHistory = { toHistory(HistoryRange.MONTH) })
            StreaksTab.NAFL -> com.kamalahmed.prayerapp.ui.nafl.NaflScreen(onHistory = { toHistory(HistoryRange.WEEK) })
        }
    }
}
