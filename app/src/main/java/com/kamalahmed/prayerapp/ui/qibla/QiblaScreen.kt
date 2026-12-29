package com.kamalahmed.prayerapp.ui.qibla

import com.kamalahmed.prayerapp.core.i18n.L

import android.content.Context
import android.hardware.GeomagneticField
import android.os.SystemClock
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import com.kamalahmed.prayerapp.core.i18n.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kamalahmed.prayerapp.R
import com.kamalahmed.prayerapp.core.prayer.CompassHaptics
import com.kamalahmed.prayerapp.core.prayer.CompassHeading
import com.kamalahmed.prayerapp.core.prayer.Qibla
import com.kamalahmed.prayerapp.core.safety.guard
import com.kamalahmed.prayerapp.data.settings.AppSettings
import com.kamalahmed.prayerapp.data.settings.SettingsRepository
import com.kamalahmed.prayerapp.qada.QadaFeedback
import com.kamalahmed.prayerapp.ui.adaptive.AdaptiveMath
import com.kamalahmed.prayerapp.ui.adaptive.LocalAdaptive
import com.kamalahmed.prayerapp.ui.adaptive.SizedBox
import com.kamalahmed.prayerapp.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import java.text.NumberFormat
import javax.inject.Inject
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@HiltViewModel
class QiblaViewModel @Inject constructor(repo: SettingsRepository) : ViewModel() {
    val settings: Flow<AppSettings> = repo.settings
}

/** Shortest signed angle difference a-b in (-180, 180]. */
fun angleDiff(a: Float, b: Float): Float { var d = (a - b) % 360f; if (d > 180) d -= 360; if (d <= -180) d += 360; return d }

private const val PREFS = "qibla"
private const val KEY_HOWTO = "howto_seen"

/** Everything the Qibla layout draws, so it can be rendered without sensors. */
data class QiblaUi(
    val qibla: Float,
    val distanceKm: Int,
    val city: String,
    val heading: Float,
    val unwrapped: Float,
    val status: CompassStatus,
    val quality: CompassHeading.Quality = CompassHeading.Quality.GOOD,
    val accuracyPct: Int = 90,
    val aligned: Boolean = false,
    val haptics: Boolean = true,
    val source: CompassSource? = CompassSource.ROTATION_VECTOR,
    val field: Float? = null,
) {
    val live get() = status == CompassStatus.OK || status == CompassStatus.CALIBRATE || status == CompassStatus.INTERFERENCE
    val turn get() = CompassHeading.diff(qibla, heading)
    val unreliable get() = status == CompassStatus.CALIBRATE || status == CompassStatus.INTERFERENCE
}

@Composable
fun QiblaScreen(vm: QiblaViewModel = hiltViewModel(), onOpenLocation: () -> Unit = {}) {
    val settings by vm.settings.collectAsStateWithLifecycle(initialValue = null)
    val s = settings ?: return
    val ctx = LocalContext.current
    val declination = remember(s.latitude, s.longitude) {
        guard("Qibla", "declination") { GeomagneticField(s.latitude.toFloat(), s.longitude.toFloat(), 0f, System.currentTimeMillis()).declination } ?: 0f
    }
    val qibla = remember(s.latitude, s.longitude) { Qibla.bearing(s.latitude, s.longitude).toFloat() }
    val distance = remember(s.latitude, s.longitude) { Qibla.distanceKm(s.latitude, s.longitude).roundToInt() }
    val reading = rememberCompassReading(ctx, declination)
    val status = reading.status
    val live = status == CompassStatus.OK || status == CompassStatus.CALIBRATE || status == CompassStatus.INTERFERENCE

    var hapticsOn by remember { mutableStateOf(QadaFeedback.enabled(ctx)) }
    val cues = remember(qibla) { CompassHaptics() }
    var aligned by remember(qibla) { mutableStateOf(false) }
    val heading = reading.heading
    val trusted = reading.trusted
    LaunchedEffect(heading, live, trusted, cues) {
        if (!live) { cues.update(heading, qibla, SystemClock.elapsedRealtime(), false); aligned = false; return@LaunchedEffect }
        when (cues.update(heading, qibla, SystemClock.elapsedRealtime(), trusted)) {
            CompassHaptics.Cue.TICK -> if (hapticsOn) QadaFeedback.play(ctx, QadaFeedback.Kind.UNDO)
            CompassHaptics.Cue.ALIGNED -> if (hapticsOn) QadaFeedback.play(ctx, QadaFeedback.Kind.GOAL)
            CompassHaptics.Cue.NONE -> Unit
        }
        aligned = cues.aligned
    }

    var sheet by rememberSaveable { mutableStateOf<String?>(null) }
    var calibrationShown by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val seen = guard("Qibla", "read help flag") { ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_HOWTO, false) } ?: true
        if (!seen && sheet == null) sheet = "help"
    }
    val needsFix = status == CompassStatus.CALIBRATE || status == CompassStatus.INTERFERENCE
    LaunchedEffect(needsFix) {
        // Give the sensor a moment to settle before interrupting, and only once per visit.
        if (needsFix && !calibrationShown) {
            delay(2_500)
            if (sheet == null) { sheet = "calibrate"; calibrationShown = true }
        }
    }

    val ui = QiblaUi(
        qibla, distance, com.kamalahmed.prayerapp.core.i18n.cityLabel(s.cityName), heading, reading.unwrapped, status, reading.quality,
        reading.accuracyPct, aligned && trusted, hapticsOn, reading.source, reading.field,
    )
    val diag = sheet == "diagnostics"
    LaunchedEffect(diag) { reading.diagnosticsOn = diag }
    QiblaContent(ui, onOpenLocation, onHelp = { sheet = "help" }, onCalibrate = { sheet = "calibrate" }, onDiagnostics = { sheet = "diagnostics" }) { LocationNote(s) }
    when (sheet) {
        "help" -> QiblaHelpSheet(hapticsOn, { hapticsOn = it; QadaFeedback.setEnabled(ctx, it) }) {
            sheet = null
            guard("Qibla", "save help flag") { ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_HOWTO, true).apply() }
        }
        "calibrate" -> QiblaCalibrateSheet(ui) { sheet = null }
        "diagnostics" -> QiblaDiagnosticsSheet(reading.diagnostics, ui) { sheet = null }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun QiblaContent(
    ui: QiblaUi,
    onOpenLocation: () -> Unit = {},
    onHelp: () -> Unit = {},
    onCalibrate: () -> Unit = {},
    onDiagnostics: () -> Unit = {},
    locationNote: @Composable () -> Unit = {},
) {
    // Whatever the caller passes, an untrustworthy compass never shows "aligned".
    @Suppress("NAME_SHADOWING")
    val ui = if (ui.aligned && ui.status != CompassStatus.OK) ui.copy(aligned = false) else ui
    val deg = ui.qibla.roundToInt() % 360
    val km = remember(ui.distanceKm, L.isBangla) { NumberFormat.getIntegerInstance(L.locale).format(ui.distanceKm) }
    val topBar: @Composable () -> Unit = {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier.clip(RoundedCornerShape(50)).background(Card).clickable(role = Role.Button, onClick = onOpenLocation)
                    .heightIn(min = 40.dp).padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.LocationOn, null, tint = Gold, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.qibla_change_location), style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.weight(1f))
            Box(
                Modifier.size(44.dp).clip(CircleShape).background(Card)
                    .combinedClickable(role = Role.Button, onClick = onHelp, onLongClick = onDiagnostics),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.AutoMirrored.Outlined.HelpOutline, stringResource(R.string.qibla_help))
            }
        }
    }
    if (LocalAdaptive.current.twoPane) {
        Row(Modifier.fillMaxSize().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            SizedBox(Modifier.weight(1.1f).fillMaxHeight()) { w, h ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Dial(ui, AdaptiveMath.dialDiameter(w, h)) }
            }
            Spacer(Modifier.width(20.dp))
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                topBar()
                Text(stringResource(R.string.qibla_title), fontSize = 26.sp, color = Gold, fontWeight = FontWeight.SemiBold)
                if (ui.city.isNotBlank()) Text(ui.city, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Fact(stringResource(R.string.qibla_degrees, deg), stringResource(R.string.qibla_from_north_label), Gold, Modifier.weight(1f))
                    Fact(stringResource(R.string.qibla_km, km), stringResource(R.string.qibla_to_makkah), Color.White, Modifier.weight(1f))
                }
                Instructions(ui, TextAlign.Start, onCalibrate)
                Accuracy(ui, onCalibrate)
                if (ui.live && !ui.unreliable) HapticHint(ui)
                locationNote()
                OrientationCard(onHelp)
            }
        }
    } else {
        SizedBox(Modifier.fillMaxSize()) { w, h ->
            val dial = (minOf(w - 40f, h * 0.46f)).coerceIn(180f, 420f).coerceAtMost(w - 16f)
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                topBar()
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.qibla_from_north, deg), fontSize = 22.sp, color = Gold, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                    if (ui.city.isNotBlank()) Text(ui.city, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                }
                Dial(ui, dial)
                Instructions(ui, TextAlign.Center, onCalibrate)
                Text(stringResource(R.string.qibla_summary, deg, km), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                Accuracy(ui, onCalibrate)
                if (ui.live && !ui.unreliable) HapticHint(ui)
                locationNote()
                Spacer(Modifier.height(4.dp))
                OrientationCard(onHelp)
            }
        }
    }
}

@Composable
private fun Fact(value: String, label: String, color: Color, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(16.dp)).background(Card).padding(14.dp)) {
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = color)
        Text(label, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun turnLabel(ui: QiblaUi): String {
    val off = abs(ui.turn).roundToInt()
    return when {
        ui.unreliable -> stringResource(R.string.qibla_unreliable)
        ui.aligned -> stringResource(R.string.qibla_aligned)
        ui.turn > 0 -> stringResource(R.string.qibla_turn_right_deg, off)
        else -> stringResource(R.string.qibla_turn_left_deg, off)
    }
}

@Composable
private fun Instructions(ui: QiblaUi, align: TextAlign, onCalibrate: () -> Unit) {
    Column(horizontalAlignment = if (align == TextAlign.Center) Alignment.CenterHorizontally else Alignment.Start) {
        if (ui.unreliable) {
            if (align == TextAlign.Start) Text(turnLabel(ui), fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = Gold, textAlign = align)
            Text(stringResource(R.string.qibla_unreliable_hint), color = TextSecondary, style = MaterialTheme.typography.bodyMedium, textAlign = align)
            Spacer(Modifier.height(8.dp))
            Button(onClick = onCalibrate, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black)) {
                Text(stringResource(R.string.qibla_fix_now), fontWeight = FontWeight.Bold)
            }
        } else if (ui.live) {
            if (!ui.aligned || align == TextAlign.Start) {
                Text(turnLabel(ui), fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = if (ui.aligned) AccentGreen else Color.White, textAlign = align)
            }
            Text(stringResource(if (ui.aligned) R.string.qibla_aligned_hint else R.string.qibla_turn_hint), color = TextSecondary, style = MaterialTheme.typography.bodyMedium, textAlign = align)
        } else {
            Text(stringResource(R.string.qibla_static_hint), color = TextSecondary, style = MaterialTheme.typography.bodyMedium, textAlign = align)
        }
    }
}

@Composable
private fun Accuracy(ui: QiblaUi, onCalibrate: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        when (ui.status) {
            CompassStatus.OK -> Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.qibla_accuracy, ui.accuracyPct), color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.width(6.dp))
                Icon(Icons.Filled.Check, null, tint = if (ui.quality == CompassHeading.Quality.GOOD) AccentGreen else Gold, modifier = Modifier.size(16.dp))
            }
            CompassStatus.CALIBRATE, CompassStatus.INTERFERENCE -> TextButton(onClick = onCalibrate) {
                Text(stringResource(if (ui.status == CompassStatus.CALIBRATE) R.string.qibla_calibrate_needed else R.string.qibla_interference), color = Gold, textAlign = TextAlign.Center)
            }
            CompassStatus.WAITING -> Text(stringResource(R.string.qibla_waiting), color = Gold, style = MaterialTheme.typography.labelLarge)
            CompassStatus.NO_DATA -> Text(stringResource(R.string.qibla_no_data), color = Danger, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
            CompassStatus.NO_MAGNETOMETER -> Text(stringResource(R.string.qibla_no_sensor), color = Danger, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
        }
        val src = ui.source
        if (src != null && src != CompassSource.ROTATION_VECTOR && ui.status != CompassStatus.NO_MAGNETOMETER) {
            val name = stringResource(if (src == CompassSource.GEOMAGNETIC_ROTATION_VECTOR) R.string.qibla_sensor_geomag else R.string.qibla_sensor_accel)
            Text(stringResource(R.string.qibla_sensor, name), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
    }
}

@Composable
private fun HapticHint(ui: QiblaUi) {
    val (res, color) = when {
        !ui.haptics -> R.string.qibla_haptics_off to TextSecondary
        ui.aligned -> R.string.qibla_aligned_haptic to AccentGreen
        else -> R.string.qibla_tick_hint to TextSecondary
    }
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(if (ui.aligned && ui.haptics) AccentGreen.copy(alpha = 0.15f) else Card).padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(if (ui.aligned && ui.haptics) Icons.Filled.Check else Icons.Outlined.Vibration, null, tint = color, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(6.dp))
        Text(stringResource(res), color = color, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun OrientationCard(onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Card).clickable(role = Role.Button, onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PoseIcon(0, Modifier.size(36.dp))
        PoseIcon(1, Modifier.size(36.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.qibla_any_orientation), fontWeight = FontWeight.SemiBold)
            Text(stringResource(R.string.qibla_any_orientation_body), color = TextSecondary, style = MaterialTheme.typography.bodySmall)
        }
    }
}

/** Point on a circle at [deg] clockwise from the top. */
private fun DrawScope.at(deg: Float, r: Float): Offset {
    val a = Math.toRadians(deg.toDouble())
    return Offset(center.x + (r * sin(a)).toFloat(), center.y - (r * cos(a)).toFloat())
}

@Composable
private fun Dial(ui: QiblaUi, d: Float) {
    val target = if (ui.live) -ui.unwrapped else 0f
    // Animate the unwrapped angle so crossing north never spins the dial the long way round.
    val rot by animateFloatAsState(target, tween(80), label = "compass")
    val measurer = rememberTextMeasurer()
    val labels = listOf(stringResource(R.string.qibla_north), stringResource(R.string.qibla_east), stringResource(R.string.qibla_south), stringResource(R.string.qibla_west))
    val labelStyle = TextStyle(color = Color.White, fontSize = (d / 20f).coerceIn(11f, 20f).sp, fontWeight = FontWeight.Bold)
    val measured = remember(labels, labelStyle) { labels.map { measurer.measure(it, labelStyle) } }
    val desc = if (ui.live) turnLabel(ui) else stringResource(R.string.qibla_from_north, ui.qibla.roundToInt() % 360)
    Box(Modifier.size(d.dp).semantics { contentDescription = desc }, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension / 2 * 0.94f
            val band = r * 0.2f
            if (ui.aligned) drawCircle(AccentGreen.copy(alpha = 0.25f), r + 4.dp.toPx(), style = Stroke(8.dp.toPx()))
            drawCircle(CardHigh, r - band / 2, style = Stroke(band))
            drawCircle(Bg, r - band)
            drawCircle(CardHigh, r * 0.55f)
            rotate(rot) {
                for (i in 0 until 72) {
                    val major = i % 9 == 0
                    val north = i == 0
                    val len = if (north || major) band * 0.8f else band * 0.4f
                    val a = i * 5f
                    drawLine(
                        if (north) Gold else if (major) Color.White else Color(0xFF6E6E73),
                        at(a, r - 3.dp.toPx()), at(a, r - 3.dp.toPx() - len),
                        strokeWidth = (if (north) 3.5f else if (major) 2f else 1f).dp.toPx(),
                    )
                }
                drawLine(AccentGreen, at(ui.qibla, r * 0.55f), at(ui.qibla, r - band / 2), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
            }
            // Cardinal letters stay upright while the ring turns.
            measured.forEachIndexed { i, m ->
                val p = at(rot + i * 90f, r - band - (r - band - r * 0.55f) / 2)
                drawText(m, topLeft = Offset(p.x - m.size.width / 2f, p.y - m.size.height / 2f))
            }
            val arcR = r + 2.dp.toPx()
            if (ui.aligned) drawCircle(AccentGreen, arcR, style = Stroke(3.dp.toPx()))
            else if (ui.live && !ui.unreliable) drawArc(AccentGreen.copy(alpha = 0.7f), -90f, ui.turn, false, Offset(center.x - arcR, center.y - arcR), Size(arcR * 2, arcR * 2), style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
            // Fixed pointer at the top.
            val tw = r * 0.07f
            val tip = Offset(center.x, center.y - r - 3.dp.toPx())
            drawPath(Path().apply { moveTo(tip.x, tip.y); lineTo(tip.x + tw, tip.y + tw * 1.6f); lineTo(tip.x - tw, tip.y + tw * 1.6f); close() }, if (ui.aligned) AccentGreen else Color.White)
            // Kaaba marker on the ring.
            val k = at(rot + ui.qibla, r - band / 2)
            val kr = (band * 0.55f).coerceAtLeast(12.dp.toPx())
            drawCircle(Bg, kr + 3.dp.toPx(), k)
            drawCircle(AccentGreen, kr, k)
            drawKaaba(k, kr * 0.55f)
        }
        Column(Modifier.width((d * 0.46f).dp), horizontalAlignment = Alignment.CenterHorizontally) {
            when {
                !ui.live -> {
                    Text(stringResource(R.string.qibla_degrees, ui.qibla.roundToInt() % 360), fontSize = (d / 8f).coerceIn(24f, 52f).sp, fontWeight = FontWeight.Medium, color = Gold)
                    Text(stringResource(R.string.qibla_static_center), style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
                }
                ui.unreliable -> Text(stringResource(R.string.qibla_unreliable), color = Gold, fontWeight = FontWeight.SemiBold, fontSize = (d / 16f).coerceIn(13f, 24f).sp,
                    lineHeight = (d / 13f).coerceIn(16f, 28f).sp, textAlign = TextAlign.Center)
                ui.aligned -> {
                    Box(Modifier.size((d / 8f).coerceIn(26f, 48f).dp).clip(CircleShape).background(AccentGreen), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Check, null, tint = Color.Black)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(stringResource(R.string.qibla_aligned), color = AccentGreen, fontWeight = FontWeight.SemiBold, fontSize = (d / 16f).coerceIn(13f, 24f).sp,
                        lineHeight = (d / 13f).coerceIn(16f, 28f).sp, textAlign = TextAlign.Center)
                }
                else -> {
                    Text(stringResource(R.string.qibla_degrees, abs(ui.turn).roundToInt()), fontSize = (d / 7f).coerceIn(26f, 60f).sp, fontWeight = FontWeight.Medium, color = Color.White)
                    Text(stringResource(if (ui.turn > 0) R.string.qibla_turn_right else R.string.qibla_turn_left), fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

private fun DrawScope.drawKaaba(c: Offset, s: Float) {
    val top = Path().apply { moveTo(c.x, c.y - s); lineTo(c.x + s, c.y - s * 0.5f); lineTo(c.x, c.y); lineTo(c.x - s, c.y - s * 0.5f); close() }
    val left = Path().apply { moveTo(c.x - s, c.y - s * 0.5f); lineTo(c.x, c.y); lineTo(c.x, c.y + s); lineTo(c.x - s, c.y + s * 0.5f); close() }
    val right = Path().apply { moveTo(c.x + s, c.y - s * 0.5f); lineTo(c.x, c.y); lineTo(c.x, c.y + s); lineTo(c.x + s, c.y + s * 0.5f); close() }
    drawPath(top, Color(0xFF2A2A2A)); drawPath(left, Color.Black); drawPath(right, Color(0xFF151515))
    val band = Path().apply { moveTo(c.x - s, c.y - s * 0.15f); lineTo(c.x, c.y + s * 0.35f); lineTo(c.x + s, c.y - s * 0.15f) }
    drawPath(band, Gold, style = Stroke(s * 0.2f))
}

@Composable
private fun PoseIcon(kind: Int, modifier: Modifier) {
    Canvas(modifier) {
        val w = size.width; val h = size.height
        val st = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round)
        val c = Color.White
        when (kind) {
            0 -> {
                drawPath(Path().apply { moveTo(w * .3f, h * .55f); lineTo(w * .9f, h * .55f); lineTo(w * .7f, h * .8f); lineTo(w * .1f, h * .8f); close() }, c, style = st)
                drawLine(Gold, Offset(w * .5f, h * .45f), Offset(w * .5f, h * .15f), st.width, StrokeCap.Round)
                drawLine(Gold, Offset(w * .5f, h * .15f), Offset(w * .4f, h * .25f), st.width, StrokeCap.Round)
                drawLine(Gold, Offset(w * .5f, h * .15f), Offset(w * .6f, h * .25f), st.width, StrokeCap.Round)
            }
            1 -> {
                drawRoundRect(c, Offset(w * .3f, h * .1f), Size(w * .4f, h * .8f), CornerRadius(4.dp.toPx()), style = st)
                drawLine(Gold, Offset(w * .5f, h * .4f), Offset(w * .5f, h * .6f), st.width, StrokeCap.Round)
            }
            2 -> {
                drawRoundRect(c, Offset(w * .1f, h * .3f), Size(w * .8f, h * .4f), CornerRadius(4.dp.toPx()), style = st)
                drawLine(Gold, Offset(w * .5f, h * .42f), Offset(w * .5f, h * .58f), st.width, StrokeCap.Round)
            }
            else -> {
                drawRoundRect(c, Offset(w * .32f, h * .1f), Size(w * .36f, h * .62f), CornerRadius(4.dp.toPx()), style = st)
                drawArc(Gold, 0f, 180f, false, Offset(w * .18f, h * .35f), Size(w * .64f, h * .55f), style = st)
            }
        }
    }
}

@Composable
private fun Step(n: Int, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(Modifier.size(22.dp).clip(CircleShape).background(AccentGreenDim), contentAlignment = Alignment.Center) {
            Text(NumberFormat.getIntegerInstance(L.locale).format(n), fontSize = 12.sp, color = AccentGreen, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QiblaHelpSheet(haptics: Boolean, onHaptics: (Boolean) -> Unit, onClose: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = Card) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.qibla_help), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.qibla_howto_sub), color = TextSecondary)
            val poses = listOf(R.string.qibla_pose_flat to R.string.qibla_pose_flat_sub, R.string.qibla_pose_upright to R.string.qibla_pose_upright_sub,
                R.string.qibla_pose_landscape to R.string.qibla_pose_landscape_sub, R.string.qibla_pose_hand to R.string.qibla_pose_hand_sub)
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                poses.forEachIndexed { i, (t, sub) ->
                    Column(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(14.dp)).background(CardHigh).padding(vertical = 10.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        PoseIcon(i, Modifier.size(36.dp))
                        Text(stringResource(t), fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Center)
                        Text(stringResource(sub), color = TextSecondary, fontSize = 10.sp, lineHeight = 12.sp, textAlign = TextAlign.Center)
                    }
                }
            }
            listOf(R.string.qibla_step1, R.string.qibla_step2, R.string.qibla_step3, R.string.qibla_step4).forEachIndexed { i, r -> Step(i + 1, stringResource(r)) }
            val toggle = stringResource(R.string.qibla_haptics_toggle)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(toggle, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                Switch(haptics, onHaptics, Modifier.semantics { contentDescription = toggle })
            }
            Button(onClick = onClose, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentGreen, contentColor = Color.Black)) {
                Text(stringResource(R.string.qibla_got_it), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QiblaCalibrateSheet(ui: QiblaUi, onClose: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = Card) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.qibla_calibrate_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(stringResource(if (ui.quality == CompassHeading.Quality.INTERFERENCE) R.string.qibla_interference_sub else R.string.qibla_calibrate_sub), color = TextSecondary)
            Canvas(Modifier.fillMaxWidth().height(110.dp)) {
                val a = size.width * 0.25f; val b = size.height * 0.6f
                val p = Path()
                for (i in 0..120) {
                    val t = i / 120.0 * 2 * PI
                    val x = center.x + (a * cos(t)).toFloat(); val y = center.y + (b * sin(2 * t) / 2).toFloat()
                    if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                }
                drawPath(p, Gold, style = Stroke(3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10.dp.toPx(), 7.dp.toPx()))))
                val ph = Offset(center.x + a * 0.45f, center.y - b * 0.55f)
                rotate(20f, ph) {
                    drawRoundRect(Card, Offset(ph.x - 11.dp.toPx(), ph.y - 18.dp.toPx()), Size(22.dp.toPx(), 36.dp.toPx()), CornerRadius(5.dp.toPx()))
                    drawRoundRect(Color.White, Offset(ph.x - 11.dp.toPx(), ph.y - 18.dp.toPx()), Size(22.dp.toPx(), 36.dp.toPx()), CornerRadius(5.dp.toPx()), style = Stroke(2.dp.toPx()))
                }
            }
            val (level, label, color) = when (ui.quality) {
                CompassHeading.Quality.GOOD -> Triple(3, R.string.qibla_q_good, AccentGreen)
                CompassHeading.Quality.FAIR -> Triple(2, R.string.qibla_q_fair, Gold)
                CompassHeading.Quality.CALIBRATE -> Triple(1, R.string.qibla_q_low, Gold)
                CompassHeading.Quality.INTERFERENCE -> Triple(1, R.string.qibla_q_interference, Danger)
            }
            Row(Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.qibla_compass_accuracy), Modifier.weight(1f))
                Text(stringResource(label), color = color, fontWeight = FontWeight.Bold)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(3) { i -> Box(Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(3.dp)).background(if (i < level) color else CardHigh)) }
            }
            ui.field?.let { Text(stringResource(R.string.qibla_field, it.roundToInt()), color = TextSecondary, style = MaterialTheme.typography.bodySmall) }
            Step(1, stringResource(R.string.qibla_cal1))
            Step(2, stringResource(R.string.qibla_cal2))
            Step(3, stringResource(R.string.qibla_cal3))
            Button(onClick = onClose, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentGreen, contentColor = Color.Black)) {
                Text(stringResource(R.string.action_done), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun LocationNote(s: AppSettings) {
    val ctx = LocalContext.current
    var granted by remember { mutableStateOf(hasLocationPermission(ctx)) }
    val launcher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions(),
    ) { granted = hasLocationPermission(ctx) }
    if (s.autoLocation && !granted) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(stringResource(R.string.qibla_location_permission), style = MaterialTheme.typography.bodySmall, color = Gold, textAlign = TextAlign.Center)
            TextButton(onClick = {
                guard("Qibla", "location permission") {
                    launcher.launch(arrayOf(android.Manifest.permission.ACCESS_COARSE_LOCATION, android.Manifest.permission.ACCESS_FINE_LOCATION))
                }
            }) { Text(stringResource(R.string.qibla_allow_location)) }
        }
    }
}

private fun hasLocationPermission(ctx: Context) =
    androidx.core.content.ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.ACCESS_COARSE_LOCATION) ==
        android.content.pm.PackageManager.PERMISSION_GRANTED
