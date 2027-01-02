package com.kamalahmed.prayerapp.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.kamalahmed.prayerapp.core.i18n.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.kamalahmed.prayerapp.R
import com.kamalahmed.prayerapp.insights.BestArea
import com.kamalahmed.prayerapp.insights.Coach
import com.kamalahmed.prayerapp.insights.CoachAction
import com.kamalahmed.prayerapp.insights.Praise
import com.kamalahmed.prayerapp.insights.Suggestion
import com.kamalahmed.prayerapp.ui.theme.*

private data class Tip(val title: String, val body: String, val action: String)

@Composable private fun praise(c: Coach): String {
    val parts = mutableListOf(when (c.kind) {
        Praise.WELCOME -> stringResource(R.string.coach_welcome)
        Praise.STARTING -> stringResource(R.string.coach_starting)
        Praise.ALL -> stringResource(R.string.coach_all, c.prayed, c.due)
        Praise.STRONG -> stringResource(R.string.coach_strong, c.prayed, c.due)
        Praise.SOME -> stringResource(R.string.coach_some, c.prayed, c.due)
    })
    c.perfect?.let { parts += stringResource(R.string.coach_perfect, stringResource(it.nameRes())) }
    c.best?.let { b ->
        val area = stringResource(when (b) { BestArea.QADA -> R.string.coach_best_qada; BestArea.QURAN -> R.string.coach_best_quran; BestArea.SUNNAH -> R.string.coach_best_sunnah })
        parts += stringResource(R.string.coach_best, area)
    }
    var out = parts.first()
    parts.drop(1).forEach { out = stringResource(R.string.fmt_sentences, out, it) }
    return out
}

@Composable private fun tip(s: Suggestion): Tip {
    val p = s.prayer?.let { stringResource(it.nameRes()) }
    return when (s.id.substringBefore(':')) {
        "start_tracking" -> Tip(stringResource(R.string.tip_start_title), stringResource(R.string.tip_start_body), stringResource(R.string.tip_start_action))
        "ontime" -> {
            val n = p.orEmpty()
            Tip(stringResource(R.string.tip_ontime_title, n),
                if (s.flag) stringResource(R.string.tip_ontime_drop, s.now, s.before, n) else stringResource(R.string.tip_ontime_low, s.now, s.total, n),
                stringResource(R.string.tip_ontime_action, n))
        }
        "missed" -> Tip(if (s.now == 1) stringResource(R.string.tip_missed_title_one) else stringResource(R.string.tip_missed_title_many, s.now), stringResource(R.string.tip_missed_body), stringResource(R.string.tip_qada_action))
        "quran" -> Tip(
            if (p != null) stringResource(R.string.tip_quran_title, p) else stringResource(R.string.tip_quran_title_any),
            stringResource(R.string.fmt_sentences, if (s.flag) stringResource(R.string.tip_quran_drop, s.now, s.before) else stringResource(R.string.tip_quran_low, s.now),
                if (p != null) stringResource(R.string.tip_quran_anchor, p) else stringResource(R.string.tip_quran_any)),
            stringResource(R.string.tip_quran_action))
        "sunnah" -> Tip(
            s.item?.let { stringResource(R.string.tip_sunnah_title, s.itemId?.let { id -> com.kamalahmed.prayerapp.nafl.NaflDefaults.displayName(id, it) } ?: it) } ?: stringResource(R.string.tip_sunnah_title_any),
            stringResource(R.string.fmt_sentences, stringResource(R.string.tip_sunnah_body, s.before, s.now),
                if (s.flag && p != null) stringResource(R.string.tip_sunnah_linked, p) else stringResource(R.string.tip_sunnah_beside)),
            stringResource(R.string.tip_nafl_action))
        "dhikr" -> Tip(stringResource(R.string.tip_dhikr_title), stringResource(R.string.tip_dhikr_body), stringResource(R.string.tip_dhikr_action))
        "qada_goal" -> Tip(stringResource(R.string.tip_goal_title), stringResource(R.string.tip_goal_body, num(s.now)), stringResource(R.string.tip_qada_action))
        else -> Tip(s.title, s.body, s.actionLabel.orEmpty())
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable internal fun CoachCard(
    ui: CoachUi,
    onAction: (CoachAction) -> Unit,
    onNotHelpful: (List<String>) -> Unit,
    onHide: (Boolean) -> Unit,
    onOpenSettings: (com.kamalahmed.prayerapp.ui.settings.SettingsDest) -> Unit = {},
) {
    if (ui.hidden) return
    val coach = ui.report?.coach ?: return
    var open by rememberSaveable { mutableStateOf(false) }
    val tips = coach.suggestions
    val wide = com.kamalahmed.prayerapp.ui.adaptive.LocalAdaptive.current.contentWidthDp >= 600f
    val controls: @Composable () -> Unit = {
            Column(horizontalAlignment = Alignment.End) {
            var menu by rememberSaveable { mutableStateOf(false) }
            Row {
                Box {
                    IconButton(onClick = { menu = true }) {
                        Icon(Icons.Filled.MoreVert, stringResource(R.string.tips_options))
                    }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        DropdownMenuItem(text = { Text(stringResource(R.string.tips_hide)) }, onClick = { menu = false; onHide(true) })
                        if (tips.isNotEmpty()) DropdownMenuItem(text = { Text(stringResource(R.string.coach_not_helpful)) }, onClick = { menu = false; onNotHelpful(tips.map { it.id }) })
                        DropdownMenuItem(text = { Text(stringResource(R.string.tips_settings)) }, onClick = { menu = false; onOpenSettings(com.kamalahmed.prayerapp.ui.settings.SettingsDest.HISTORY) })
                    }
                }
                IconButton(onClick = { onHide(true) }) {
                    Icon(Icons.Filled.Close, stringResource(R.string.tips_hide))
                }
            }
            }
    }
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(AccentGreen.copy(alpha = 0.08f))
        .border(1.dp, AccentGreen.copy(alpha = 0.25f), RoundedCornerShape(20.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Box(Modifier.size(32.dp).clip(CircleShape).background(AccentGreenDim), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.AutoAwesome, null, tint = AccentGreen, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(10.dp))
            Text(praise(coach), Modifier.weight(1f).align(Alignment.CenterVertically), style = MaterialTheme.typography.bodyMedium)
            if (wide) controls()
        }
            val first = tips.firstOrNull()
            if (first != null) {
                val t = tip(first)
                val join = stringResource(R.string.fmt_tip_join)
                Text(buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color.White)) { append(t.title) }
                    append(join); append(t.body)
                }, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (first?.action != null) {
                    Button(onClick = { onAction(first.action) }, colors = ButtonDefaults.buttonColors(containerColor = AccentGreen, contentColor = Color.Black),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) { Text(tip(first).action, fontWeight = FontWeight.SemiBold) }
                }
                OutlinedButton(onClick = { open = !open }, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) {
                    Text(stringResource(if (open) R.string.coach_less else R.string.coach_more))
                }
                if (!wide) controls()
            }
            if (open) {
                tips.drop(1).forEach { s ->
                    val t = tip(s)
                    Column {
                        Text(t.title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                        Note(t.body)
                        s.action?.let { a -> Link(t.action) { onAction(a) } }
                    }
                }
                Note(stringResource(R.string.coach_quote))
                Note(stringResource(R.string.coach_private))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (tips.isNotEmpty()) TextButton(onClick = { onNotHelpful(tips.map { it.id }); open = false }) { Text(stringResource(R.string.coach_not_helpful)) }
                    TextButton(onClick = { onHide(true); open = false }) { Text(stringResource(R.string.tips_hide)) }
                }
            }
    }
}
