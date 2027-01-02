package com.kamalahmed.prayerapp.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kamalahmed.prayerapp.R
import com.kamalahmed.prayerapp.core.i18n.stringResource
import com.kamalahmed.prayerapp.insights.InsightsPrefs
import com.kamalahmed.prayerapp.ui.common.SubScreen
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HistoryTipsSettings(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember { InsightsPrefs(ctx.applicationContext) }
    val coach by prefs.coach.collectAsStateWithLifecycle()
    SubScreen(stringResource(R.string.settings_history), onBack) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.settings_history_tips))
                Text(stringResource(R.string.settings_history_tips_sub), style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
            }
            Switch(checked = !coach.hidden, onCheckedChange = { prefs.setHidden(!it) })
        }
    }
}
