package com.kamalahmed.prayerapp.ui.nav

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kamalahmed.prayerapp.R
import com.kamalahmed.prayerapp.core.i18n.stringResource
import com.kamalahmed.prayerapp.history.HistoryRange
import com.kamalahmed.prayerapp.ui.nafl.NaflScreen
import com.kamalahmed.prayerapp.ui.qada.QadaScreen
import com.kamalahmed.prayerapp.ui.theme.AccentGreen
import com.kamalahmed.prayerapp.ui.theme.Card

/** Full-screen Qada or Nafl logging, opened from Prayers or History. */
@Composable
fun LogHost(target: LogTarget, onBack: () -> Unit, onHistory: (HistoryRange) -> Unit) {
    BackHandler(onBack = onBack)
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).pointerInput(Unit) {}) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp).heightIn(min = 48.dp)
                .clickable(role = Role.Button, onClick = onBack),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), tint = AccentGreen)
            Spacer(Modifier.width(8.dp))
            Text(
                stringResource(if (target == LogTarget.QADA) R.string.prayers_log_qada else R.string.prayers_log_nafl),
                fontSize = 22.sp, fontWeight = FontWeight.Bold,
            )
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (target) {
                LogTarget.QADA -> QadaScreen(onHistory = { onHistory(HistoryRange.MONTH) })
                LogTarget.NAFL -> NaflScreen(onHistory = { onHistory(HistoryRange.WEEK) })
            }
        }
    }
}

@Composable
fun PrayersLogLinks() {
    Column(Modifier.fillMaxWidth().padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LogLink(R.string.prayers_log_qada, R.string.prayers_log_qada_sub, Modifier.weight(1f).fillMaxHeight()) { ImmersiveNav.openLog(LogTarget.QADA, fromHistory = false) }
            LogLink(R.string.prayers_log_nafl, R.string.prayers_log_nafl_sub, Modifier.weight(1f).fillMaxHeight()) { ImmersiveNav.openLog(LogTarget.NAFL, fromHistory = false) }
        }
    }
}

@Composable
private fun LogLink(title: Int, sub: Int, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Card)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(title), fontWeight = FontWeight.SemiBold)
            Text(stringResource(sub), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = AccentGreen)
    }
}
