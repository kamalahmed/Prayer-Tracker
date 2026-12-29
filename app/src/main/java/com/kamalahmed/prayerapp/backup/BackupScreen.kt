package com.kamalahmed.prayerapp.backup

import com.kamalahmed.prayerapp.R

import com.kamalahmed.prayerapp.core.i18n.L

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupScreen(vm: BackupViewModel,onBack: () -> Unit) {
    val ui by vm.state.collectAsStateWithLifecycle()
    var exportSnapshot by remember { mutableStateOf<File?>(null) }
    var mode by remember { mutableStateOf(RestoreMode.MERGE) }
    val create=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri -> if(uri!=null) vm.export(uri,exportSnapshot) }
    val open=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if(uri!=null) vm.open(uri) }
    val tree=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri -> if(uri!=null) vm.chooseFolder(uri) }
    fun export(file: File?=null) {
        exportSnapshot=file
        try { create.launch("prayer-backup-${LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)}.json") } catch(e: Exception) { vm.pickerError(e) }
    }
    val snackbar=remember { SnackbarHostState() }
    val ctx=androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(ui.message) { ui.message?.let { snackbar.showSnackbar(it,withDismissAction=true) } }
    fun date(at: Long)=if(at==0L) L.s(R.string.backup_not_yet_recorded) else if (L.isBangla) { val z = Instant.ofEpochMilli(at).atZone(ZoneId.systemDefault()); L.date(z, "d MMM yyyy") + ", " + com.kamalahmed.prayerapp.core.model.TimeFormat.time(z, false) + " " + L.date(z, "z") } else DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a z").withZone(ZoneId.systemDefault()).format(Instant.ofEpochMilli(at))
    fun backupSettings() {
        com.kamalahmed.prayerapp.core.safety.guard("Backup","device backup settings") {
            val candidates=listOf(android.content.Intent("android.settings.BACKUP_SETTINGS"),android.content.Intent(android.provider.Settings.ACTION_PRIVACY_SETTINGS),android.content.Intent(android.provider.Settings.ACTION_SETTINGS))
            val intent=candidates.firstOrNull { it.resolveActivity(ctx.packageManager)!=null } ?: candidates.last()
            ctx.startActivity(intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
    Scaffold(snackbarHost={ SnackbarHost(snackbar) },topBar={ TopAppBar(title={ Text(L.s(R.string.backup_backup_restore)) },navigationIcon={ TextButton(onClick=onBack) { Text(L.s(R.string.backup_back)) } }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
            Text(L.s(R.string.backup_know_what_is_saved_know),style=MaterialTheme.typography.titleLarge)
            Text(L.s(R.string.backup_your_prayer_logs_qada_nafl),style=MaterialTheme.typography.bodySmall)
            Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                Text(L.s(R.string.backup_on_this_phone),style=MaterialTheme.typography.titleMedium)
                Text(if(ui.status.localAt>0) L.s(R.string.backup_saved, L.arg(date(ui.status.localAt))) else L.s(R.string.backup_no_local_snapshot_recorded_yet),color=MaterialTheme.colorScheme.primary)
                ui.status.localName?.let { Text(it,style=MaterialTheme.typography.bodySmall) }
                Text(L.s(R.string.backup_7_daily_snapshots_plus_recovery),style=MaterialTheme.typography.bodySmall)
                HorizontalDivider()
                Text(L.s(R.string.backup_your_chosen_folder),style=MaterialTheme.typography.titleMedium)
                Text(ui.folder?.let(::backupFolderLabel) ?: L.s(R.string.backup_not_configured),style=MaterialTheme.typography.bodyMedium)
                Text(if(ui.status.folderAt>0) L.s(R.string.backup_last_verified_copy, L.arg(date(ui.status.folderAt))) else L.s(R.string.backup_no_verified_folder_copy_recorded),color=if(ui.status.folderError!=null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,style=MaterialTheme.typography.bodySmall)
                ui.status.folderError?.let { Text(L.s(R.string.backup_copy_failed_phone_snapshots_are, L.arg(it)),color=MaterialTheme.colorScheme.error,style=MaterialTheme.typography.bodySmall) }
                Text(L.s(R.string.backup_folder_copies_survive_uninstall_grant),style=MaterialTheme.typography.bodySmall)
                OutlinedButton(onClick={ try { tree.launch(null) } catch(e: Exception) { vm.pickerError(e) } },enabled=!ui.busy) { Text(L.s(R.string.backup_choose_automatic_export_folder)) }
                if(ui.folder!=null) TextButton(onClick={ vm.chooseFolder(null) },enabled=!ui.busy) { Text(L.s(R.string.backup_disable_folder_auto_export)) }
            } }
            Button(onClick=vm::snapshotNow,enabled=!ui.busy,modifier=Modifier.fillMaxWidth()) { Text(if(ui.busy) ui.operation ?: L.s(R.string.backup_working) else L.s(R.string.backup_take_snapshot_now)) }
            Text(if(ui.folder==null) L.s(R.string.backup_saves_a_verified_copy_on) else L.s(R.string.backup_saves_on_this_phone_your),style=MaterialTheme.typography.bodySmall)
            // Keep progress and the lasting receipt at the action, not off-screen above it.
            if(ui.busy) Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                LinearProgressIndicator(Modifier.fillMaxWidth()); Text(ui.operation ?: L.s(R.string.backup_working),style=MaterialTheme.typography.bodySmall)
            }
            ui.message?.let { Text(it,color=if(ui.error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,style=MaterialTheme.typography.bodyMedium) }
            Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                Text(L.s(R.string.backup_android_auto_backup_android_managed),style=MaterialTheme.typography.titleMedium)
                Text(L.s(R.string.backup_last_successful_android_backup),style=MaterialTheme.typography.bodySmall)
                Text(L.s(R.string.backup_not_reported_to_this_app),style=MaterialTheme.typography.titleLarge)
                Text(L.s(R.string.backup_android_schedules_cloud_device_backup),style=MaterialTheme.typography.bodySmall)
                TextButton(onClick=::backupSettings) { Text(L.s(R.string.backup_open_device_backup_settings)) }
            } }
            Text(L.s(R.string.backup_recovery_options),style=MaterialTheme.typography.titleMedium)
            Text(L.s(R.string.backup_last_backup_export_snapshot, L.arg(date(ui.lastBackup))),style=MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick={ export() },enabled=!ui.busy,modifier=Modifier.fillMaxWidth()) { Text(L.s(R.string.backup_export_backup)) }
            OutlinedButton(onClick={ try { open.launch(arrayOf("application/json","text/plain","application/octet-stream")) } catch(e: Exception) { vm.pickerError(e) } },enabled=!ui.busy,modifier=Modifier.fillMaxWidth()) { Text(L.s(R.string.backup_import_backup)) }
            Text(L.s(R.string.backup_restore_from_snapshot),style=MaterialTheme.typography.titleMedium)
            var showSnapshots by rememberSaveable { mutableStateOf(false) }
            TextButton(onClick={ showSnapshots=!showSnapshots }) { Text(if(showSnapshots) L.s(R.string.backup_hide_phone_snapshots) else L.s(R.string.backup_view_saved_phone_snapshots, L.arg(ui.snapshots.size))) }
            if(showSnapshots) {
                if(ui.snapshots.isEmpty()) Text(L.s(R.string.backup_no_snapshots_yet_take_one))
                ui.snapshots.forEach { file -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
                    Text(file.name,style=MaterialTheme.typography.bodySmall)
                    Text(date(file.lastModified()),style=MaterialTheme.typography.labelSmall)
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick={ vm.openSnapshot(file) },enabled=!ui.busy) { Text(L.s(R.string.backup_restore)) }
                        TextButton(onClick={ export(file) },enabled=!ui.busy) { Text(L.s(R.string.backup_export_copy)) }
                    }
                } } }
            }
            Text(L.s(R.string.backup_backups_are_unencrypted_personal_json),style=MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(24.dp))
        }
    }
    ui.preview?.let { summary ->
        AlertDialog(onDismissRequest=vm::dismissPreview,title={ Text(L.s(R.string.backup_review_backup)) },text={ Column(Modifier.verticalScroll(rememberScrollState())) {
            Text(summary)
            Text(L.s(R.string.backup_widget_appearance_is_included_but),style=MaterialTheme.typography.bodySmall)
            RestoreMode.entries.forEach { choice -> Row {
                RadioButton(selected=mode==choice,onClick={mode=choice},enabled=!ui.busy)
                TextButton(onClick={mode=choice},enabled=!ui.busy) { Text(if(choice==RestoreMode.MERGE) L.s(R.string.backup_merge) else L.s(R.string.backup_replace)) }
            } }
            Text(if(mode==RestoreMode.MERGE) L.s(R.string.backup_merge_keeps_current_settings_newer) else L.s(R.string.backup_replace_removes_current_data_and))
        } },confirmButton={ TextButton(onClick={vm.restore(mode)},enabled=!ui.busy) { Text(L.s(R.string.backup_restore_now)) } },dismissButton={ TextButton(onClick=vm::dismissPreview,enabled=!ui.busy) { Text(L.s(R.string.backup_cancel)) } })
    }
}

fun backupFolderLabel(value: String): String=try {
    android.provider.DocumentsContract.getTreeDocumentId(android.net.Uri.parse(value)).substringAfter(':').replace("/"," / ").ifBlank { L.s(R.string.backup_chosen_document_folder) }
} catch(_: Exception) { L.s(R.string.backup_chosen_document_folder) }
