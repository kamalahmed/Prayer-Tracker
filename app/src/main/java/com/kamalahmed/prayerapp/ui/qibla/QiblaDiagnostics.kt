package com.kamalahmed.prayerapp.ui.qibla

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kamalahmed.prayerapp.R
import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.core.i18n.stringResource
import com.kamalahmed.prayerapp.core.prayer.CompassHeading
import com.kamalahmed.prayerapp.core.safety.guard
import com.kamalahmed.prayerapp.ui.theme.*

enum class FoldPosture { CLOSED, HALF, OPEN, UNKNOWN }

/** Posture from the hinge-angle sensor (0° closed, 180° flat). */
fun foldPosture(hingeAngle: Float?): FoldPosture = when {
    hingeAngle == null || !hingeAngle.isFinite() -> FoldPosture.UNKNOWN
    hingeAngle < 30f -> FoldPosture.CLOSED
    hingeAngle < 150f -> FoldPosture.HALF
    else -> FoldPosture.OPEN
}

private fun one(v: Float) = L.digits(String.format(java.util.Locale.US, "%.1f", v))
private fun deg(v: Float?) = v?.let { L.s(R.string.qibla_diag_deg, one(it)) } ?: L.s(R.string.qibla_diag_none)
private fun acc(v: Int?) = when (v) {
    0 -> L.s(R.string.qibla_acc_unreliable)
    1 -> L.s(R.string.qibla_acc_low)
    2 -> L.s(R.string.qibla_acc_medium)
    3 -> L.s(R.string.qibla_acc_high)
    else -> L.s(R.string.qibla_diag_none)
}

/** Label/value rows of the diagnostics panel. */
fun diagnosticRows(d: CompassDiagnostics, ui: QiblaUi): List<Pair<String, String>> {
    val none = L.s(R.string.qibla_diag_none)
    val posture = L.s(when (foldPosture(d.hingeAngle)) {
        FoldPosture.CLOSED -> R.string.qibla_fold_closed
        FoldPosture.HALF -> R.string.qibla_fold_half
        FoldPosture.OPEN -> R.string.qibla_fold_open
        FoldPosture.UNKNOWN -> R.string.qibla_fold_unknown
    })
    val status = L.s(when (ui.quality) {
        CompassHeading.Quality.GOOD -> R.string.qibla_q_good
        CompassHeading.Quality.FAIR -> R.string.qibla_q_fair
        CompassHeading.Quality.CALIBRATE -> R.string.qibla_q_low
        CompassHeading.Quality.INTERFERENCE -> R.string.qibla_q_interference
    })
    return listOf(
        R.string.qibla_diag_source to (ui.source?.label ?: none),
        R.string.qibla_diag_sensor to (d.sensorType?.let { L.s(R.string.qibla_diag_sensor_value, d.sensorName, L.n(it)) } ?: none),
        R.string.qibla_diag_magnetic to deg(d.magneticAzimuth),
        R.string.qibla_diag_rv to deg(d.rotationVectorAzimuth),
        R.string.qibla_diag_drift to deg(d.drift),
        R.string.qibla_diag_shown to deg(d.trueHeading),
        R.string.qibla_diag_decl to deg(d.declination),
        R.string.qibla_diag_field to (d.field?.let { L.s(R.string.qibla_diag_ut, one(it)) } ?: none),
        R.string.qibla_diag_mag_acc to acc(d.magAccuracy),
        R.string.qibla_diag_rv_acc to acc(d.fusedAccuracy),
        R.string.qibla_diag_err to deg(d.headingError),
        R.string.qibla_diag_pitch to deg(d.pitch),
        R.string.qibla_diag_roll to deg(d.roll),
        R.string.qibla_diag_rotation to L.s(R.string.qibla_diag_deg, L.n(d.displayRotation * 90)),
        R.string.qibla_diag_screen to L.s(R.string.qibla_diag_screen_value, L.n(d.screenWidthDp), L.n(d.screenHeightDp), d.displayId?.let { L.n(it) } ?: none),
        R.string.qibla_diag_fold to (d.hingeAngle?.let { L.s(R.string.qibla_fold_value, posture, one(it)) } ?: posture),
        R.string.qibla_diag_status to status,
    ).map { (k, v) -> L.s(k) to v }
}

/** Hidden panel for comparing the compass on a device. Opened by long-pressing the help button. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QiblaDiagnosticsSheet(d: CompassDiagnostics, ui: QiblaUi, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val rows = diagnosticRows(d, ui)
    ModalBottomSheet(onDismissRequest = onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = Card) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.qibla_diag_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.qibla_diag_note), color = TextSecondary, style = MaterialTheme.typography.bodySmall)
            rows.forEach { (label, value) ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(label, Modifier.weight(1f), color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                    Text(value, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End)
                }
            }
            OutlinedButton(onClick = {
                guard("Qibla", "copy diagnostics") {
                    val text = rows.joinToString("\n") { "${it.first}: ${it.second}" }
                    ctx.getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText("compass", text))
                }
            }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.qibla_diag_copy)) }
            Button(onClick = onClose, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentGreen, contentColor = Color.Black)) {
                Text(stringResource(R.string.action_done), fontWeight = FontWeight.Bold)
            }
        }
    }
}
