package com.kamalahmed.prayerapp.ui.nafl

import com.kamalahmed.prayerapp.R

import com.kamalahmed.prayerapp.core.i18n.L

import android.Manifest
import android.app.DatePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kamalahmed.prayerapp.core.safety.AppErrors
import com.kamalahmed.prayerapp.core.safety.guard
import com.kamalahmed.prayerapp.nafl.*
import com.kamalahmed.prayerapp.ui.adaptive.LocalAdaptive
import com.kamalahmed.prayerapp.ui.streaks.*
import com.kamalahmed.prayerapp.ui.theme.AccentGreen
import com.kamalahmed.prayerapp.ui.theme.Gold
import com.kamalahmed.prayerapp.ui.theme.Danger
import com.kamalahmed.prayerapp.ui.theme.CardHigh
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun NaflScreen(vm: NaflViewModel = hiltViewModel(), onHistory: (() -> Unit)? = null) {
    val state by vm.state.collectAsStateWithLifecycle()
    val failed by vm.loadFailed.collectAsStateWithLifecycle()
    val s = state
    if (s == null) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(if (failed) L.s(R.string.nafl_could_not_load_optional_worship) else L.s(R.string.nafl_loading_optional_worship))
            if (failed) Button(onClick = { vm.retry() }) { Text(L.s(R.string.action_retry)) }
        }
        return
    }
    NaflContent(s, vm::log, vm::item, vm::add, vm::reminder, vm::removeReminder, vm::day, vm::addTyped, onHistory)
}

/** Stateless dashboard boundary so every editor and layout can be exercised without Hilt. */
@Composable
fun NaflContent(
    s: NaflUi,
    onLog: (NaflItem, Int, Int, Int) -> Unit = { _, _, _, _ -> },
    onItem: (NaflItem) -> Unit = {},
    onAdd: (String) -> Unit = {},
    onReminder: (QuranReminder) -> Unit = {},
    onRemoveReminder: (Long) -> Unit = {},
    onDay: (LocalDate) -> Unit = {},
    onAddTyped: (String,String,Int) -> Unit = { name, _, _ -> onAdd(name) },
    onHistory: (() -> Unit)? = null,
) {
    var editingLog by remember { mutableStateOf<NaflItem?>(null) }
    var customize by rememberSaveable { mutableStateOf(false) }
    var editItem by remember { mutableStateOf<NaflItem?>(null) }
    var adding by rememberSaveable { mutableStateOf(false) }
    var reminder by remember { mutableStateOf<QuranReminder?>(null) }
    var pendingPermission by remember { mutableStateOf<QuranReminder?>(null) }
    val ctx = LocalContext.current
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        pendingPermission?.let { onReminder(it.copy(enabled = granted)) }
        pendingPermission = null
        if (!granted) AppErrors.report(L.s(R.string.nafl_notifications_are_not_allowed_the))
    }
    fun saveReminder(r: QuranReminder) {
        if (r.enabled && Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            pendingPermission = r
            guard("NaflScreen", "notification permission") { permission.launch(Manifest.permission.POST_NOTIFICATIONS) }
        } else onReminder(r)
    }
    val dayLogs = s.logs.filter { it.date == s.day.toString() }.associateBy { it.itemId }
    editingLog?.let { item ->
        LogEditor(item, dayLogs[item.id], { editingLog = null }) { n, p, m -> onLog(item, n, p, m); editingLog = null }
        return
    }
    if (customize) {
        EditorPage(L.s(R.string.nafl_customize_worship), { customize = false }, { customize = false }, confirmLabel = L.s(R.string.action_done)) {
            Text(L.s(R.string.nafl_hide_items_without_losing_history), style = MaterialTheme.typography.bodySmall)
            s.items.forEach { item ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { editItem = item; customize = false }, modifier = Modifier.weight(1f)) { Text(item.displayName) }
                    Switch(checked = item.enabled, onCheckedChange = { onItem(item.copy(enabled = it)) }, modifier = Modifier.semantics { contentDescription = L.s(R.string.nafl_show, L.arg(item.displayName)) })
                }
            }
            TextButton(onClick = { adding = true; customize = false }) { Text(L.s(R.string.nafl_add_custom_item)) }
        }
        return
    }
    if (adding || editItem != null) { NameEditor(editItem, { adding = false; editItem = null }) { name, type, target ->
        editItem?.let { onItem(it.copy(name = name, type = type, dailyTarget = target)) } ?: onAddTyped(name,type,target)
        adding = false; editItem = null
    }; return
    }
    reminder?.let { r -> ReminderEditor(r, { reminder = null }) { saveReminder(it); reminder = null }; return }
    val done = NaflStats.rakaat(dayLogs.values.toList())
    Column(Modifier.fillMaxSize()) {
      Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProgressRing(done / 12f, 108.dp, AccentGreen, stroke = 12.dp) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(L.digits("$done / 12"), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = AccentGreen)
                        Text(L.s(R.string.nafl_sunnah_rakaat), style = MaterialTheme.typography.labelSmall)
                    }
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(L.s(R.string.nafl_small_deeds_steady_habits), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(L.s(R.string.nafl_a_private_space_for_optional), style = MaterialTheme.typography.bodySmall)
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { onDay(s.day.minusDays(1)) }, modifier = Modifier.semantics { contentDescription = L.s(R.string.nafl_previous_logging_day) }) { Text("‹") }
                TextButton(onClick = {
                    guard("NaflScreen", "date picker") {
                        DatePickerDialog(ctx, { _, y, m, d -> onDay(LocalDate.of(y, m + 1, d)) }, s.day.year, s.day.monthValue - 1, s.day.dayOfMonth)
                            .apply { datePicker.maxDate = System.currentTimeMillis() }.show()
                    }
                }) { Text(if (s.day == s.today) L.s(R.string.history_today) else L.date(s.day, "d MMM yyyy")) }
                TextButton(onClick = { onDay(s.day.plusDays(1)) }, enabled = s.day < s.today, modifier = Modifier.semantics { contentDescription = L.s(R.string.nafl_next_logging_day) }) { Text("›") }
            }
            if (s.day != s.today) TextButton(onClick = { onDay(s.today) }) { Text(L.s(R.string.history_back_today)) }
            if (onHistory != null) TextButton(onClick = onHistory) { Text(com.kamalahmed.prayerapp.core.i18n.stringResource(com.kamalahmed.prayerapp.R.string.nafl_see_history)) }
        }
        val blocks = listOf<@Composable () -> Unit>(
            { Panel(L.s(R.string.nafl_daily_sunnah_2), L.s(R.string.nafl_12_rakaat_2_before_fajr)) {
                s.items.filter { it.group == "SUNNAH" && it.enabled }.forEach { item ->
                    val log = dayLogs[item.id]
                    WorshipRow(item, log, { onLog(item, if ((log?.count ?: 0) > 0) 0 else 1, 0, 0) }, { editingLog = item })
                }
                Text(L.s(R.string.nafl_optional_slots_never_increase_the), style = MaterialTheme.typography.bodySmall)
            } },
            { Panel(L.s(R.string.nafl_other_worship), L.s(R.string.nafl_check_off_a_deed_count)) {
                s.items.filter { it.group != "SUNNAH" && it.enabled }.forEach { item ->
                    val log = dayLogs[item.id]
                    WorshipRow(item, log, { onLog(item, if ((log?.count ?: 0) > 0) 0 else 1, log?.pages ?: 0, log?.minutes ?: 0) }, { editingLog = item })
                }
                OutlinedButton(onClick = { customize = true }, modifier = Modifier.fillMaxWidth()) { Text(L.s(R.string.nafl_customize_worship)) }
            } },
            { Panel(L.s(R.string.nafl_calendar), L.s(R.string.nafl_tap_a_past_day_to)) {
                ContributionGrid(s.report.daily.map { it.date to it.completed }, s.today, AccentGreen, CardHigh, onDay,
                    maxCount = s.items.size.coerceAtLeast(1), unit = L.s(R.string.nafl_worship_items))
                Text(L.s(R.string.nafl_more_green_more_items_completed), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 10.dp))
            } },
            { Panel(L.s(R.string.quran_reminders), L.s(R.string.nafl_off_by_default_choose_one)) {
                s.reminders.forEach { r ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).clickable { reminder = r }.padding(vertical = 8.dp)) {
                            Text(timeLabel(r.minute), fontWeight = FontWeight.Bold)
                            Text(if (r.alarmSound) L.s(R.string.nafl_alarm_sound_tap_to_edit) else L.s(R.string.nafl_notification_tap_to_edit), style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(checked = r.enabled, onCheckedChange = { saveReminder(r.copy(enabled = it)) }, modifier = Modifier.semantics { contentDescription = L.s(R.string.nafl_enable_quran_reminder_at, L.arg(timeLabel(r.minute))) })
                        TextButton(onClick = { onRemoveReminder(r.id) }) { Text(L.s(R.string.nafl_delete)) }
                    }
                }
                if (s.reminders.isEmpty()) Text(L.s(R.string.nafl_no_reminders_set), style = MaterialTheme.typography.bodyMedium)
                OutlinedButton(onClick = { reminder = QuranReminder(minute = 20 * 60) }, enabled = s.reminders.size < 12, modifier = Modifier.fillMaxWidth()) { Text(L.s(R.string.nafl_add_reminder)) }
                Text(L.s(R.string.nafl_delivery_follows_your_device_time), style = MaterialTheme.typography.bodySmall)
                if (!NotificationManagerCompat.from(ctx).areNotificationsEnabled()) Text(L.s(R.string.nafl_notifications_are_blocked_allow_them), color = Gold, style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = { guard("NaflScreen", "notification settings") { ctx.startActivity(Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, ctx.packageName)) } }) { Text(L.s(R.string.nafl_notification_settings)) }
            } },
        )
        val cols = LocalAdaptive.current.dashboardColumns.coerceIn(1, 2)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(cols) { c ->
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    blocks.filterIndexed { i, _ -> i % cols == c }.forEach { it() }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
      }
    }
}

@Composable
private fun WorshipRow(item: NaflItem, log: NaflLog?, toggle: () -> Unit, edit: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        val context = LocalContext.current
        val openCounter: () -> Unit = { guard("Nafl", "open counter") { context.startActivity(Intent(context,TasbihActivity::class.java).putExtra("counterId",item.id)) } }
        if (item.isCounter) TextButton(onClick = openCounter) { Text(L.s(R.string.nafl_count)) }
        else Checkbox(checked = (log?.count ?: 0) > 0, onCheckedChange = { toggle() }, modifier = Modifier.semantics { contentDescription = L.s(R.string.nafl_mark, L.arg(item.displayName)) })
        Column(Modifier.weight(1f).clickable(onClick = if (item.isCounter) openCounter else toggle).padding(vertical = 8.dp)) {
            Text(item.displayName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(when {
                item.rakaat > 0 -> L.s(if (item.baseline) R.string.nafl_daily_sunnah else R.string.nafl_optional_slot, L.p(R.plurals.rakaat, item.rakaat))
                item.id == "quran" -> L.s(R.string.nafl_pages_duration, L.arg(log?.pages ?: 0), com.kamalahmed.prayerapp.core.i18n.DurationFormat.format(log?.minutes ?: 0)) + if (log?.fromHafezi == true) " · " + L.s(R.string.hafezi_from) else ""
                item.isCounter -> if (item.dailyTarget > 0) L.s(R.string.nafl_count_target, L.n(log?.count ?: 0), L.n(item.dailyTarget)) else L.s(R.string.nafl_counted, L.n(log?.count ?: 0))
                else -> L.s(R.string.nafl_logged, L.arg(log?.count ?: 0))
            }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        TextButton(onClick = edit, modifier = Modifier.semantics { contentDescription = L.s(R.string.nafl_edit_2, L.arg(item.displayName)) }) { Text(L.s(R.string.nafl_edit)) }
    }
}

@Composable
private fun LogEditor(item: NaflItem, log: NaflLog?, dismiss: () -> Unit, save: (Int, Int, Int) -> Unit) {
    val checkboxOnly = item.rakaat > 0 || item.id == "quran"
    var count by rememberSaveable { mutableStateOf((log?.count ?: 0).toString()) }
    var pages by rememberSaveable { mutableStateOf((log?.pages ?: 0).toString()) }
    var minutes by rememberSaveable { mutableStateOf((log?.minutes ?: 0).toString()) }
    val valid = count.toIntOrNull() in 0..(if (checkboxOnly) 1 else if (item.isCounter) 1_000_000 else 10000) && pages.ifBlank { "0" }.toIntOrNull() in 0..10000 && minutes.ifBlank { "0" }.toIntOrNull() in 0..1440
    EditorPage(item.displayName, dismiss, { save(count.toIntOrNull() ?: 0, pages.ifBlank { "0" }.toIntOrNull() ?: 0, minutes.ifBlank { "0" }.toIntOrNull() ?: 0) }, valid) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (checkboxOnly) Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = count == "1", onCheckedChange = { count = if (it) "1" else "0" }); Text(L.s(R.string.nafl_completed))
            } else NumberField(if (item.isCounter) L.s(R.string.nafl_count_0_1000000) else L.s(R.string.nafl_count_0_10000), count, { count = it })
            if (item.id == "quran") {
                NumberField(L.s(R.string.nafl_pages_optional), pages, { pages = it })
                NumberField(L.s(R.string.nafl_minutes_optional), minutes, { minutes = it })
                minutes.toIntOrNull()?.takeIf { it >= 60 && it <= 1440 }?.let {
                    Text(com.kamalahmed.prayerapp.core.i18n.DurationFormat.format(it), style = MaterialTheme.typography.bodySmall)
                }
                Text(L.s(R.string.nafl_pages_minutes_do_not_check), style = MaterialTheme.typography.bodySmall)
            }
            if (!valid) Text(L.s(R.string.nafl_enter_a_valid_count_up), color = Danger, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun NumberField(label: String, value: String, change: (String) -> Unit) {
    OutlinedTextField(value, { if (it.length <= 7) change(L.ascii(it)) }, label = { Text(label) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
}

@Composable
private fun NameEditor(initial: NaflItem?, dismiss: () -> Unit, save: (String,String,Int) -> Unit) {
    var name by rememberSaveable { mutableStateOf(initial?.displayName.orEmpty()) }
    var counter by rememberSaveable { mutableStateOf(initial?.isCounter ?: false) }
    var target by rememberSaveable { mutableStateOf((initial?.dailyTarget ?: 0).takeIf { it > 0 }?.toString().orEmpty()) }
    val valid = name.isNotBlank() && (!counter || target.ifBlank { "0" }.toIntOrNull() in 0..1_000_000)
    EditorPage(if (initial == null) L.s(R.string.nafl_add_custom_item) else L.s(R.string.nafl_rename_item), dismiss,
        { save(if (initial != null && name.trim() == initial.displayName) initial.name else name.trim(),if (counter) "COUNTER" else "CHECKBOX", if (counter) target.toIntOrNull() ?: 0 else 0) },valid) {
        OutlinedTextField(name, { if (it.length <= 60) name = it }, label = { Text(L.s(R.string.nafl_name)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        if (initial == null || (initial.rakaat == 0 && initial.id != "quran")) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(checked = counter,onCheckedChange = { counter = it }); Text(L.s(R.string.nafl_counter_item))
            }
            Text(if (counter) L.s(R.string.nafl_tap_counter_counts_persist_each) else L.s(R.string.nafl_daily_checkbox_manual_count),style = MaterialTheme.typography.bodySmall)
        }
        if (counter) NumberField(L.s(R.string.nafl_daily_target_optional),target,{ target = it })
        Text(L.s(R.string.nafl_changing_type_or_target_keeps),style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ReminderEditor(initial: QuranReminder, dismiss: () -> Unit, save: (QuranReminder) -> Unit) {
    var hour by rememberSaveable { mutableStateOf(((initial.minute / 60 % 12).let { if (it == 0) 12 else it }).toString()) }
    var minute by rememberSaveable { mutableStateOf((initial.minute % 60).toString()) }
    var pm by rememberSaveable { mutableStateOf(initial.minute >= 720) }
    var sound by rememberSaveable { mutableStateOf(initial.alarmSound) }
    var enabled by rememberSaveable { mutableStateOf(initial.enabled) }
    val valid = hour.toIntOrNull() in 1..12 && minute.toIntOrNull() in 0..59
    EditorPage(L.s(R.string.nafl_quran_reading_reminder), dismiss, { save(initial.copy(minute = Clock12.minute(hour.toIntOrNull() ?: 12,minute.toIntOrNull() ?: 0,pm), enabled = enabled, alarmSound = sound)) }, valid) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(L.s(R.string.nafl_daily_time_12_hour_clock))
            NumberField(L.s(R.string.nafl_hour_1_12), hour, { hour = it })
            NumberField(L.s(R.string.nafl_minute_0_59), minute, { minute = it })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !pm,onClick = { pm = false },label = { Text(L.s(R.string.time_am_upper)) })
                FilterChip(selected = pm,onClick = { pm = true },label = { Text(L.s(R.string.time_pm_upper)) })
            }
            Row(verticalAlignment = Alignment.CenterVertically) { Switch(checked = enabled, onCheckedChange = { enabled = it }); Text(L.s(R.string.nafl_enable_reminder)) }
            Row(verticalAlignment = Alignment.CenterVertically) { Switch(checked = sound, onCheckedChange = { sound = it }); Text(L.s(R.string.nafl_use_alarm_sound)) }
            Text(L.s(R.string.nafl_sound_uses_the_android_default), style = MaterialTheme.typography.bodySmall)
            if (!valid) Text(L.s(R.string.nafl_enter_an_hour_from_1), color = Danger)
        }
    }
}

private fun timeLabel(minute: Int): String = Clock12.label(minute)

/** Full-page editors keep forms usable with large fonts, split-screen and an open keyboard. */
@Composable
private fun EditorPage(title: String, dismiss: () -> Unit, save: () -> Unit, valid: Boolean = true, confirmLabel: String = L.s(R.string.nafl_save), content: @Composable ColumnScope.() -> Unit) {
    androidx.activity.compose.BackHandler(onBack = dismiss)
    Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Panel(title) { content() }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(enabled = valid, onClick = save) { Text(confirmLabel) }
            OutlinedButton(onClick = dismiss) { Text(L.s(R.string.backup_cancel)) }
        }
        Spacer(Modifier.height(24.dp))
    }
}
