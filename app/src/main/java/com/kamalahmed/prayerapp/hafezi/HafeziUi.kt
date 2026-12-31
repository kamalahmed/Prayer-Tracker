package com.kamalahmed.prayerapp.hafezi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.kamalahmed.prayerapp.R
import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.nafl.NaflDao
import com.kamalahmed.prayerapp.nafl.NaflLog
import com.kamalahmed.prayerapp.ui.common.CardGroup
import com.kamalahmed.prayerapp.ui.common.ListRow
import com.kamalahmed.prayerapp.ui.common.RowDivider
import com.kamalahmed.prayerapp.ui.common.SubScreen
import com.kamalahmed.prayerapp.ui.common.SwitchRow
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class HafeziSyncViewModel @Inject constructor(private val sync: HafeziReadingSync, dao: NaflDao) : ViewModel() {
    val state = sync.prefs.state
    private val _busy = kotlinx.coroutines.flow.MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy
    /** Quran logs keyed by ISO date, for "From Hafezi Quran" labels. */
    val quranLogs: StateFlow<Map<String, NaflLog>> = dao.observeLogs()
        .map { logs -> logs.filter { it.itemId == "quran" }.associateBy { it.date } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    fun refresh() = viewModelScope.launch { runCatching { sync.refreshStatus() } }
    fun setEnabled(on: Boolean) = viewModelScope.launch { _busy.value = true; try { runCatching { sync.setEnabled(on) } } finally { _busy.value = false } }
    fun syncNow() = viewModelScope.launch { _busy.value = true; try { runCatching { sync.sync(force = true) } } finally { _busy.value = false } }
    fun backfill() = viewModelScope.launch { _busy.value = true; try { runCatching { sync.sync(force = true, backfill = true) } } finally { _busy.value = false } }
    fun declineBackfill() = viewModelScope.launch { runCatching { sync.declineBackfill() } }
}

fun hafeziStatusText(s: HafeziStatus): String = L.s(
    when (s) {
        HafeziStatus.CONNECTED -> R.string.hafezi_status_connected
        HafeziStatus.OFF -> R.string.hafezi_status_off
        HafeziStatus.NOT_INSTALLED -> R.string.hafezi_status_not_installed
        HafeziStatus.PROVIDER_MISSING -> R.string.hafezi_status_update
        HafeziStatus.SHARING_OFF -> R.string.hafezi_status_sharing_off
        HafeziStatus.VERIFICATION_FAILED, HafeziStatus.ACCESS_DENIED -> R.string.hafezi_status_verification_failed
        HafeziStatus.UNSUPPORTED_SCHEMA -> R.string.hafezi_status_unsupported
        HafeziStatus.ERROR -> R.string.hafezi_status_error
        HafeziStatus.UNKNOWN -> R.string.hafezi_status_unknown
    },
)

fun hafeziLastSyncedText(at: Long): String {
    if (at <= 0L) return L.s(R.string.hafezi_never_synced)
    val z = Instant.ofEpochMilli(at).atZone(ZoneId.systemDefault())
    val time = com.kamalahmed.prayerapp.core.model.TimeFormat.time(z, false)
    return L.s(R.string.hafezi_last_synced, L.arg(L.date(z, "d MMM yyyy") + ", " + time))
}

@Composable
fun QuranSettingsScreen(onBack: () -> Unit, vm: HafeziSyncViewModel = hiltViewModel()) {
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refresh() }
    val st by vm.state.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    var askBackfill by remember { mutableStateOf(false) }
    LaunchedEffect(st.offerBackfill, st.status) { if (st.offerBackfill && st.status == HafeziStatus.CONNECTED) askBackfill = true }

    SubScreen(L.s(R.string.settings_quran), onBack) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            CardGroup {
                SwitchRow(L.s(R.string.hafezi_sync_toggle), st.enabled, L.s(R.string.hafezi_sync_toggle_desc)) { vm.setEnabled(it) }
                RowDivider()
                val shown = if (!st.enabled && st.status != HafeziStatus.NOT_INSTALLED) HafeziStatus.OFF else st.status
                ListRow(L.s(R.string.hafezi_status_title), subtitle = hafeziStatusText(shown), showChevron = false)
                RowDivider()
                ListRow(hafeziLastSyncedText(st.lastSyncAt), showChevron = false)
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { vm.syncNow() }, enabled = st.enabled && !busy) { Text(if (busy) L.s(R.string.hafezi_syncing) else L.s(R.string.hafezi_sync_now)) }
                if (st.enabled && st.detected && !st.backfillDone) {
                    OutlinedButton(onClick = { vm.backfill() }, enabled = !busy) { Text(L.s(R.string.hafezi_backfill_action)) }
                }
            }
            Text(
                L.s(R.string.hafezi_rule_note),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )
        }
    }
    if (askBackfill && st.offerBackfill) {
        AlertDialog(
            onDismissRequest = { askBackfill = false; vm.declineBackfill() },
            title = { Text(L.s(R.string.hafezi_backfill_title)) },
            text = { Text(L.s(R.string.hafezi_backfill_body)) },
            confirmButton = { TextButton(onClick = { askBackfill = false; vm.backfill() }) { Text(L.s(R.string.hafezi_backfill_import)) } },
            dismissButton = { TextButton(onClick = { askBackfill = false; vm.declineBackfill() }) { Text(L.s(R.string.hafezi_backfill_skip)) } },
        )
    }
}

/** ISO dates of Quran days with any Hafezi-sourced field. Provided by the History host; empty in previews/tests without Hilt. */
val LocalHafeziDays = androidx.compose.runtime.staticCompositionLocalOf<Set<String>> { emptySet() }

@Composable
fun ProvideHafeziDays(content: @Composable () -> Unit) {
    val vm: HafeziSyncViewModel = hiltViewModel()
    val logs by vm.quranLogs.collectAsStateWithLifecycle()
    val days = androidx.compose.runtime.remember(logs) { logs.values.filter { it.fromHafezi }.map { it.date }.toSet() }
    androidx.compose.runtime.CompositionLocalProvider(LocalHafeziDays provides days, content = content)
}

/** Small label shown where Quran minutes/pages came from Hafezi Quran. */
@Composable
fun HafeziSourceLabel(text: String = L.s(R.string.hafezi_from), modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, modifier = modifier)
}
