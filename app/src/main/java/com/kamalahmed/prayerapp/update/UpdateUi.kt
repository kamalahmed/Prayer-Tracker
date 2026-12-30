package com.kamalahmed.prayerapp.update

import com.kamalahmed.prayerapp.R

import com.kamalahmed.prayerapp.core.i18n.L

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.kamalahmed.prayerapp.ui.common.CardGroup
import com.kamalahmed.prayerapp.ui.common.ListRow
import com.kamalahmed.prayerapp.ui.common.RowDivider
import com.kamalahmed.prayerapp.ui.common.SectionHeader
import com.kamalahmed.prayerapp.ui.common.SwitchRow
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date
import javax.inject.Inject

/** One-shot request (e.g. from the update notification) to open Settings > App. */
object UpdateNav { val openRequested = MutableStateFlow(false) }

@HiltViewModel
class UpdateViewModel @Inject constructor(val manager: UpdateManager) : ViewModel() {
    val state = manager.state
    val prefs = manager.prefs
    fun check() = viewModelScope.launch(com.kamalahmed.prayerapp.core.safety.safeHandler("UpdateUi")) { manager.check() }
    fun setAutoCheck(ctx: android.content.Context, v: Boolean) { prefs.setAutoCheck(v); UpdateWorker.schedule(ctx, v, prefs.wifiOnly.value, replace = true) }
    fun setWifiOnly(ctx: android.content.Context, v: Boolean) { prefs.setWifiOnly(v); UpdateWorker.schedule(ctx, prefs.autoCheck.value, v, replace = true) }
    fun setIncludeBeta(v: Boolean) { prefs.setIncludeBeta(v); check() }
}

private fun UpdateState.release(): ReleaseInfo? = when (this) {
    is UpdateState.Available -> release
    is UpdateState.Downloading -> release
    is UpdateState.Downloaded -> release
    is UpdateState.Installing -> release
    is UpdateState.Error -> release
    else -> null
}

/** Small banner for Settings / More; hidden unless an update is known. */
@Composable
fun UpdateBanner(vm: UpdateViewModel, onOpen: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val rel = s.release() ?: return
    if (s is UpdateState.Error) return
    Row(
        Modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth()
            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(16.dp))
            .clickable(onClick = onOpen).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.SystemUpdate, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(L.s(R.string.update_ui_update_available), fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Text(L.s(if (rel.prerelease) R.string.update_version_beta else R.string.update_version, rel.version.toString()), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
        Text(if (s is UpdateState.Downloading) L.s(R.string.update_ui_downloading) else L.s(R.string.update_ui_view), color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
    }
}

/** "Updates" section for Settings > App. */
@Composable
fun UpdateSection(vm: UpdateViewModel) {
    val ctx = LocalContext.current
    val s by vm.state.collectAsStateWithLifecycle()
    val auto by vm.prefs.autoCheck.collectAsStateWithLifecycle()
    val wifi by vm.prefs.wifiOnly.collectAsStateWithLifecycle()
    val beta by vm.prefs.includeBeta.collectAsStateWithLifecycle()
    var showNotes by remember { mutableStateOf(false) }

    SectionHeader(L.s(R.string.update_ui_updates))
    CardGroup {
        val last = vm.prefs.lastCheck
        ListRow(L.s(R.string.update_ui_current_version), subtitle = L.s(R.string.update_ui_build, vm.manager.currentVersion.toString(), L.arg(vm.manager.currentCode)))
        RowDivider()
        val statusText = when (val st = s) {
            UpdateState.Idle -> if (last > 0) L.s(R.string.update_ui_last_checked, L.arg(lastCheckedText(last))) else L.s(R.string.update_ui_not_checked_yet)
            UpdateState.Checking -> L.s(R.string.update_ui_checking_github)
            UpdateState.UpToDate -> L.s(R.string.update_ui_you_re_on_the_latest)
            is UpdateState.Error -> st.message
            else -> null
        }
        ListRow(L.s(R.string.update_ui_check_for_updates), subtitle = statusText, onClick = if (s is UpdateState.Checking || s is UpdateState.Downloading || s is UpdateState.Installing) null else ({ vm.check() })) {
            if (s is UpdateState.Checking) CircularProgressIndicator(Modifier.width(22.dp), strokeWidth = 2.dp)
        }
        val rel = s.release()
        if (rel != null) {
            RowDivider()
            Column(Modifier.padding(16.dp)) {
                Text(L.s(if (rel.prerelease) R.string.update_available_beta else R.string.update_available_version, rel.version.toString()), fontWeight = FontWeight.SemiBold)
                rel.apk?.let { Text(L.s(R.string.update_size, L.f("%.1f", it.size / 1_048_576.0)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                if (rel.notes.isNotBlank()) {
                    Spacer(Modifier.padding(top = 6.dp))
                    Text(rel.notes.take(280) + if (rel.notes.length > 280) "…" else "", style = MaterialTheme.typography.bodyMedium)
                    if (rel.notes.length > 280) TextButton(onClick = { showNotes = true }) { Text(L.s(R.string.update_ui_full_release_notes)) }
                }
                Spacer(Modifier.padding(top = 10.dp))
                when (val st = s) {
                    is UpdateState.Downloading -> {
                        LinearProgressIndicator(progress = { st.fraction }, modifier = Modifier.fillMaxWidth())
                        Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(L.s(R.string.update_progress_size, L.f("%.1f", st.bytes / 1_048_576.0), L.f("%.1f", st.total / 1_048_576.0)), style = MaterialTheme.typography.bodySmall)
                            TextButton(onClick = { vm.manager.cancelDownload() }) { Text(L.s(R.string.update_ui_pause)) }
                            TextButton(onClick = { vm.manager.discardDownload(st.release) }) { Text(L.s(R.string.backup_cancel)) }
                        }
                    }
                    is UpdateState.Downloaded -> Button(onClick = { vm.manager.acceptUpdate(st.release) }, Modifier.fillMaxWidth()) { Text(L.s(R.string.update_ui_install_update)) }
                    is UpdateState.Installing -> Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.width(20.dp), strokeWidth = 2.dp); Spacer(Modifier.width(10.dp)); Text(L.s(R.string.update_ui_installing_confirm_in_the_system))
                    }
                    else -> Button(onClick = { vm.manager.acceptUpdate(rel) }, Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                        Text(if (st is UpdateState.Error) L.s(R.string.update_ui_retry_download) else L.s(R.string.update_ui_download_install))
                    }
                }
            }
        }
        RowDivider()
        SwitchRow(L.s(R.string.update_ui_auto_check_for_updates), auto, subtitle = L.s(R.string.update_ui_on_app_resume_5_minute)) { vm.setAutoCheck(ctx, it) }
        if (auto) { RowDivider(); SwitchRow(L.s(R.string.update_ui_wi_fi_only), wifi, subtitle = L.s(R.string.update_ui_check_only_on_unmetered_networks)) { vm.setWifiOnly(ctx, it) } }
        RowDivider()
        SwitchRow(L.s(R.string.update_ui_include_beta_releases), beta, subtitle = L.s(R.string.update_ui_get_pre_release_builds_from)) { vm.setIncludeBeta(it) }
    }

    if (showNotes) {
        val r = s.release()
        AlertDialog(
            onDismissRequest = { showNotes = false },
            title = { Text(r?.name ?: L.s(R.string.update_ui_release_notes)) },
            text = { Text(r?.notes.orEmpty(), Modifier.verticalScroll(rememberScrollState())) },
            confirmButton = { TextButton(onClick = { showNotes = false }) { Text(L.s(R.string.prayer_settings_close)) } },
        )
    }
}

/** Date and time of the last update check; Bangla uses the app's own AM/PM words. */
internal fun lastCheckedText(at: Long): String {
    if (!L.isBangla) return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, L.locale).format(Date(at))
    val z = java.time.Instant.ofEpochMilli(at).atZone(java.time.ZoneId.systemDefault())
    return L.date(z, "d MMM yyyy") + ", " + com.kamalahmed.prayerapp.core.model.TimeFormat.time(z, false)
}
