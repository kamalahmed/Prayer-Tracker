package com.kamalahmed.prayerapp.ui.history

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kamalahmed.prayerapp.R
import com.kamalahmed.prayerapp.core.i18n.stringResource
import com.kamalahmed.prayerapp.core.safety.AppErrors
import com.kamalahmed.prayerapp.core.safety.guard
import com.kamalahmed.prayerapp.history.HistoryReport
import com.kamalahmed.prayerapp.nafl.NaflItem
import com.kamalahmed.prayerapp.ui.nafl.TasbihActivity
import com.kamalahmed.prayerapp.ui.theme.*
import kotlinx.coroutines.launch

/** Day-view logging from History rows: toggles, counter opening and the undo snackbar. */
internal class DayLog(
    val toggle: (NaflItem) -> Unit,
    val openCounter: (NaflItem) -> Unit,
    val snackbar: SnackbarHostState,
)

@Composable
internal fun rememberDayLog(r: HistoryReport, a: HistoryActions): DayLog {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current
    val day = r.span.start
    val marked = stringResource(R.string.history_day_marked)
    val unmarked = stringResource(R.string.history_day_unmarked)
    val undo = stringResource(R.string.history_day_undo)
    var busy by remember { mutableStateOf(false) }
    return DayLog(
        toggle = { item ->
            if (!busy && !day.isAfter(r.today)) {
                busy = true
                scope.launch {
                    try {
                        val change = a.toggleItem(day, item)
                        if (change != null) {
                            guard("History", "haptic") { haptics.performHapticFeedback(HapticFeedbackType.LongPress) }
                            val name = item.displayName
                            val text = (if (change.done) marked else unmarked).replace("%1\$s", name)
                            snackbar.currentSnackbarData?.dismiss()
                            val result = snackbar.showSnackbar(text, actionLabel = undo, duration = SnackbarDuration.Short)
                            if (result == SnackbarResult.ActionPerformed) a.undoItem(change)
                        }
                    } finally { busy = false }
                }
            }
        },
        openCounter = { item ->
            guard("History", "open counter") {
                context.startActivity(Intent(context, TasbihActivity::class.java).putExtra("counterId", item.id))
            }
        },
        snackbar = snackbar,
    )
}

@Composable
internal fun DayLogSnackbar(dayLog: DayLog, modifier: Modifier = Modifier) {
    SnackbarHost(dayLog.snackbar, modifier.padding(12.dp)) { data -> DaySnackbar(data) }
}

/** Day view row for a Sunnah or Nafl item: tap marks it done or not done; the chevron opens its details. */
@Composable
internal fun DayItemRow(r: HistoryReport, i: NaflItem, sub: String?, done: Boolean, color: Color, dayLog: DayLog, open: (String) -> Unit) {
    val editable = r.span.start <= r.today
    val name = itemName(i)
    val state = stringResource(if (done) R.string.label_done else R.string.status_not_marked)
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                .clickable(enabled = editable, role = Role.Checkbox) { dayLog.toggle(i) }
                .semantics { contentDescription = name; stateDescription = state }
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(26.dp).clip(CircleShape).background(if (done) color else CardHigh), contentAlignment = Alignment.Center) {
                if (done) Icon(Icons.Filled.Check, null, tint = Color.Black, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(name, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (!sub.isNullOrEmpty()) Note(sub)
            }
            Text(stringResource(if (done) R.string.label_done else R.string.fmt_dash), fontWeight = FontWeight.SemiBold,
                color = if (done) color else TextSecondary, maxLines = 1)
        }
        IconButton(onClick = { open("i:${i.id}") }) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.history_day_details, name), tint = TextSecondary, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun DaySnackbar(data: SnackbarData) {
    Snackbar(snackbarData = data, containerColor = CardHigh, contentColor = Color.White, actionColor = AccentGreen)
}
