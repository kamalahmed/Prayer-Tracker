package com.kamalahmed.prayerapp.ui.nafl

import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.R

import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.KeyEvent
import android.view.HapticFeedbackConstants
import com.kamalahmed.prayerapp.core.i18n.LocalizedActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kamalahmed.prayerapp.core.safety.guard
import com.kamalahmed.prayerapp.ui.theme.PrayerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TasbihActivity : LocalizedActivity() {
    private val vm: TasbihViewModel by viewModels()
    private val prefs by lazy { getSharedPreferences("tasbih",MODE_PRIVATE) }
    private var useVolume = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) vm.select(intent.getStringExtra("counterId"))
        useVolume = guard("Tasbih","volume preference") { prefs.getBoolean("volume",false) } ?: false
        setContent {
            PrayerTheme {
                val ui by vm.state.collectAsStateWithLifecycle()
                val error by com.kamalahmed.prayerapp.core.safety.AppErrors.latest.collectAsStateWithLifecycle()
                var haptics by remember { mutableStateOf(guard("Tasbih","haptics preference") { prefs.getBoolean("haptics",true) } ?: true) }
                var volume by remember { mutableStateOf(useVolume) }
                LaunchedEffect(haptics) {
                    vm.feedback.collect { target ->
                        guard("Tasbih","vibration") {
                            if(haptics) com.kamalahmed.prayerapp.nafl.CounterFeedback.play(this@TasbihActivity,target)
                        }
                    }
                }
                Surface(Modifier.fillMaxSize()) {
                    TasbihContent(ui,vm::select,{ vm.change(1) },{ vm.undo() },{ vm.change(0,true) },
                        haptics,{ haptics = it; guard("Tasbih","save haptics") { prefs.edit().putBoolean("haptics",it).apply() } },
                        volume,{ volume = it; useVolume = it; guard("Tasbih","save volume keys") { prefs.edit().putBoolean("volume",it).apply() } },{ finish() },error,vm::add,vm::saveQuickAdds)
                }
            }
        }
    }
    override fun onKeyDown(keyCode: Int,event: KeyEvent?): Boolean {
        if (useVolume && (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN)) {
            if (event?.repeatCount == 0) vm.change(1)
            return true
        }
        return super.onKeyDown(keyCode,event)
    }
    override fun onKeyUp(keyCode: Int,event: KeyEvent?): Boolean =
        if (useVolume && (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN)) true else super.onKeyUp(keyCode,event)
}

@Composable
fun TasbihContent(ui: TasbihUi?,select: (String)->Unit,plus: ()->Unit,minus: ()->Unit,reset: ()->Unit,
    haptics: Boolean,onHaptics: (Boolean)->Unit,volume: Boolean,onVolume: (Boolean)->Unit,back: ()->Unit,error: String? = null,
    add: (Int)->Unit = {},saveQuick: (List<Int>)->Unit = {}) {
    var confirmReset by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(),verticalAlignment = Alignment.CenterVertically) {
            Text(L.s(R.string.tasbih_activity_tasbih),Modifier.weight(1f),style = MaterialTheme.typography.headlineMedium,fontWeight = FontWeight.Bold)
            TextButton(onClick = back) { Text(L.s(R.string.backup_back)) }
        }
        if (error != null) Text(error,color = MaterialTheme.colorScheme.error,style = MaterialTheme.typography.bodySmall)
        if (ui == null) { Text(L.s(R.string.tasbih_activity_loading_counters)); return@Column }
        if (ui.item == null) { Text(L.s(R.string.tasbih_activity_no_enabled_counters_add_or)); return@Column }
        Text(ui.item.displayName,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.SemiBold)
        Text(L.s(R.string.tasbih_daily_total, if (L.isBangla) L.date(ui.day, "d MMM yyyy") else ui.day.toString()),style = MaterialTheme.typography.labelLarge)
        if (ui.item.dailyTarget > 0) {
            Text(L.s(if (ui.count >= ui.item.dailyTarget) R.string.tasbih_target_reached else R.string.tasbih_daily_target, L.n(ui.count), L.n(ui.item.dailyTarget)))
        }
        val pulse=remember { androidx.compose.animation.core.Animatable(1f) }
        LaunchedEffect(ui.count,ui.item.id) { pulse.snapTo(1.035f);pulse.animateTo(1f,androidx.compose.animation.core.tween(180)) }
        val progress=com.kamalahmed.prayerapp.nafl.CounterProgress.of(ui.count,ui.item.dailyTarget)
        Box(Modifier.fillMaxWidth().heightIn(min=260.dp).background(MaterialTheme.colorScheme.surfaceContainer,RoundedCornerShape(32.dp))
            .clickable(onClick=plus).semantics { contentDescription=L.s(R.string.tasbih_activity_count_today_tap_to_add, L.arg(ui.item.displayName), L.arg(ui.count)) },contentAlignment=Alignment.Center) {
            Box(Modifier.padding(12.dp).size(236.dp).graphicsLayer { scaleX=pulse.value;scaleY=pulse.value },contentAlignment=Alignment.Center) {
                CounterRing(ui.count,ui.item.dailyTarget,Modifier.fillMaxSize())
                Column(horizontalAlignment=Alignment.CenterHorizontally) {
                    Text(L.digits("${ui.count}"),fontSize=if(ui.count>=100000) 36.sp else 52.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.primary)
                    Text(if(progress.hasTarget && progress.laps>0) L.s(R.string.tasbih_activity_complete, L.arg(progress.laps)) else if(progress.hasTarget) L.s(R.string.tasbih_activity_of, L.arg(progress.target)) else L.s(R.string.tasbih_activity_free_count),style=MaterialTheme.typography.labelLarge)
                    Text(L.s(R.string.tasbih_activity_tap_1),style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Text(if(progress.hasTarget) L.s(R.string.tasbih_activity_each_lap_your_daily_total, L.arg(progress.target)) else L.s(R.string.tasbih_activity_no_daily_target_every_tap),style=MaterialTheme.typography.bodySmall)
        var customOpen by rememberSaveable { mutableStateOf(false) }
        var quickOpen by rememberSaveable { mutableStateOf(false) }
        TasbihBulkRow(ui.quickAdds, { add(it) }, { customOpen = true }, { quickOpen = true })
        if (customOpen) TasbihCustomDialog(ui, onAdd = { customOpen = false; add(it) }, onDismiss = { customOpen = false })
        if (quickOpen) TasbihQuickDialog(ui.quickAdds, onSave = { quickOpen = false; saveQuick(it) }, onDismiss = { quickOpen = false })
        Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = minus,modifier = Modifier.weight(1f),enabled = ui.count > 0) { Text(L.s(R.string.tasbih_undo_amount, L.n(ui.undoAmount))) }
            OutlinedButton(onClick = { confirmReset = true },modifier = Modifier.weight(1f),enabled = ui.session > 0) { Text(L.s(R.string.tasbih_activity_reset_session)) }
        }
        Text(L.s(R.string.tasbih_activity_session_reset_removes_only_this, L.arg(ui.session)),style = MaterialTheme.typography.bodySmall)
        if (confirmReset) {
            Text(L.s(R.string.tasbih_activity_remove_taps_from_this_session, L.arg(ui.session)))
            Row { Button(onClick = { reset(); confirmReset = false }) { Text(L.s(R.string.tasbih_activity_confirm_reset)) }; TextButton(onClick = { confirmReset = false }) { Text(L.s(R.string.backup_cancel)) } }
        }
        Text(L.s(R.string.tasbih_activity_switch_counter),style=MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ui.items.forEach { item -> FilterChip(selected = item.id == ui.item.id,onClick = { confirmReset = false; select(item.id) },label = { Text(item.displayName) }) }
        }
        Row(verticalAlignment = Alignment.CenterVertically) { Switch(checked = haptics,onCheckedChange = onHaptics); Text(L.s(R.string.tasbih_activity_tap_haptics)) }
        Row(verticalAlignment = Alignment.CenterVertically) { Switch(checked = volume,onCheckedChange = onVolume); Text(L.s(R.string.tasbih_activity_count_with_volume_keys)) }
        Text(L.s(R.string.tasbih_activity_both_volume_keys_add_one),style = MaterialTheme.typography.bodySmall)
    }
}

private val BulkGreen = Color(0xFF5BC16B)
private val BulkOnGreen = Color(0xFF04160A)

@Composable
private fun TasbihBulkRow(quick: List<Int>, onQuick: (Int) -> Unit, onCustom: () -> Unit, onEdit: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        quick.forEachIndexed { index, value ->
            val primary = index == 0
            Button(
                onClick = { onQuick(value) },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = if (primary) ButtonDefaults.buttonColors(containerColor = BulkGreen, contentColor = BulkOnGreen)
                    else ButtonDefaults.buttonColors(containerColor = Color(0xFF142818), contentColor = Color(0xFF72D47F)),
                border = if (primary) null else BorderStroke(1.dp, Color(0xFF2E5E36)),
            ) { Text("+" + L.n(value), fontSize = 17.sp, fontWeight = FontWeight.SemiBold) }
        }
        OutlinedButton(
            onClick = onCustom,
            modifier = Modifier.weight(if (quick.size > 1) 1.2f else 1f).heightIn(min = 48.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFF142818), contentColor = Color(0xFF72D47F)),
            border = BorderStroke(1.dp, Color(0xFF2E5E36)),
            contentPadding = PaddingValues(horizontal = 8.dp),
        ) { Text(L.s(R.string.tasbih_custom_amount), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 2) }
        OutlinedButton(
            onClick = onEdit,
            modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = L.s(R.string.tasbih_quick_edit) },
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFF3A3A3C)),
            contentPadding = PaddingValues(horizontal = 12.dp),
        ) {
            Icon(Icons.Outlined.Edit, null, tint = Color(0xFFC7C7CC), modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text(L.s(R.string.tasbih_quick_edit_short), color = Color(0xFFC7C7CC), fontSize = 13.sp)
        }
    }
}

@Composable
private fun TasbihCustomDialog(ui: TasbihUi, onAdd: (Int) -> Unit, onDismiss: () -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    val amount = com.kamalahmed.prayerapp.nafl.TasbihBulk.parseAmount(text)
    val valid = amount != null && ui.count.toLong() + amount <= 1_000_000L
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(L.s(R.string.tasbih_custom_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(L.s(R.string.tasbih_custom_sub, L.arg(ui.item?.displayName ?: "")), style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = text,
                    onValueChange = { v -> if (v.length <= 8) text = v },
                    label = { Text(L.s(R.string.tasbih_custom_field)) },
                    singleLine = true,
                    isError = text.isNotBlank() && !valid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    if (text.isNotBlank() && !valid) L.s(R.string.tasbih_custom_invalid) else L.s(R.string.tasbih_custom_hint),
                    color = if (text.isNotBlank() && !valid) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(L.s(R.string.tasbih_custom_presets), style = MaterialTheme.typography.labelLarge)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    com.kamalahmed.prayerapp.nafl.TasbihBulk.PRESETS.forEach { p ->
                        OutlinedButton(onClick = { text = p.toString() }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp),
                            border = BorderStroke(1.dp, if (amount == p) BulkGreen else Color(0xFF444444))) { Text("+" + L.n(p)) }
                    }
                }
                val target = ui.item?.dailyTarget ?: 0
                Row(Modifier.fillMaxWidth().background(Color(0xFF111111), RoundedCornerShape(14.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(L.s(R.string.tasbih_custom_today), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(if (valid) L.s(R.string.tasbih_custom_preview, L.n(ui.count), L.n(ui.count + amount!!)) else L.s(R.string.tasbih_custom_preview, L.n(ui.count), "—"), fontWeight = FontWeight.SemiBold, fontSize = 20.sp)
                    }
                    if (valid && target > 0) {
                        val before = ui.count / target; val after = (ui.count + amount!!) / target
                        Text(when {
                            after == before -> if (after == 0) L.s(R.string.tasbih_custom_no_cycle) else L.s(R.string.tasbih_activity_complete, L.arg(after))
                            after - before == 1 -> L.s(R.string.tasbih_custom_cycle_one, L.arg(after))
                            else -> L.s(R.string.tasbih_custom_cycles, L.arg(after - before), L.arg(after))
                        }, color = Color(0xFFE0B66E), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = { Button(onClick = { if (valid) onAdd(amount!!) }, enabled = valid) { Text(if (valid) L.s(R.string.tasbih_custom_add_n, L.n(amount!!)) else L.s(R.string.tasbih_custom_add)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(L.s(R.string.backup_cancel)) } },
    )
}

@Composable
private fun TasbihQuickDialog(current: List<Int>, onSave: (List<Int>) -> Unit, onDismiss: () -> Unit) {
    var fields by rememberSaveable { mutableStateOf(List(3) { i -> current.getOrNull(i)?.toString() ?: "" }) }
    val parsed = fields.map { if (it.isBlank()) null else com.kamalahmed.prayerapp.nafl.TasbihBulk.parseAmount(it) }
    val filled = fields.indices.filter { fields[it].isNotBlank() }
    val values = filled.mapNotNull { parsed[it] }
    val valid = filled.isNotEmpty() && filled.all { parsed[it] != null } && values.distinct().size == values.size
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(L.s(R.string.tasbih_quick_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(L.s(R.string.tasbih_quick_sub), style = MaterialTheme.typography.bodySmall)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    fields.forEachIndexed { i, v ->
                        OutlinedTextField(value = v, onValueChange = { nv -> if (nv.length <= 8) fields = fields.toMutableList().also { it[i] = nv } },
                            singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    }
                }
                Text(L.s(R.string.tasbih_quick_hint), color = if (filled.isNotEmpty() && !valid) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { Button(onClick = { if (valid) onSave(values) }, enabled = valid) { Text(L.s(R.string.tasbih_quick_save)) } },
        dismissButton = {
            Row {
                TextButton(onClick = { fields = listOf("33", "", "") }) { Text(L.s(R.string.tasbih_quick_restore)) }
                TextButton(onClick = onDismiss) { Text(L.s(R.string.backup_cancel)) }
            }
        },
    )
}
