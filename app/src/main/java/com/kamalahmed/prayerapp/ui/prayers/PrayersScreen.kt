package com.kamalahmed.prayerapp.ui.prayers

import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.R

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kamalahmed.prayerapp.core.model.TimeFormat
import com.kamalahmed.prayerapp.core.prayer.PrayerEvent
import com.kamalahmed.prayerapp.ui.adaptive.AdaptiveMath
import com.kamalahmed.prayerapp.ui.adaptive.LocalAdaptive
import com.kamalahmed.prayerapp.ui.adaptive.SizedBox
import com.kamalahmed.prayerapp.ui.common.CardGroup
import com.kamalahmed.prayerapp.ui.common.ListRow
import com.kamalahmed.prayerapp.ui.common.RowDivider
import com.kamalahmed.prayerapp.ui.theme.AccentGreen
import com.kamalahmed.prayerapp.ui.theme.AccentGreenDim
import com.kamalahmed.prayerapp.ui.theme.Gold
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PrayersScreen(
    vm: PrayersViewModel = hiltViewModel(),
    trackerContent: @Composable () -> Unit = {},
) {
    val st by vm.state.collectAsStateWithLifecycle()
    val s = st ?: return
    if (LocalAdaptive.current.twoPane) PrayersTwoPane(s, trackerContent) else PrayersSinglePane(s, trackerContent)
}

private fun PrayersUiState.ev(e: PrayerEvent, short: Boolean = settings.abbreviations) = L.digits("${e.prayer.label(short)}  ${TimeFormat.time(e.time, settings.use24h)}")

@Composable
private fun CornerTimes(s: PrayersUiState, first: Int, modifier: Modifier = Modifier) {
    val a = s.others.getOrNull(first)
    val b = s.others.getOrNull(first + 1)
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    if (!L.isBangla) Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        a?.let { Text(s.ev(it), color = color) }
        b?.let { Text(s.ev(it), color = color) }
    } else BoxWithConstraints(modifier.fillMaxWidth()) {
        val measurer = rememberTextMeasurer()
        val style = LocalTextStyle.current
        val width = { t: String -> measurer.measure(t, style, maxLines = 1, softWrap = false).size.width.toFloat() }
        val events = listOfNotNull(a, b)
        // Full names unless the pair cannot share one line and abbreviations are on.
        val fits = events.sumOf { width(s.ev(it, false)).toDouble() } <= constraints.maxWidth
        val short = !fits && s.settings.abbreviations
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            a?.let { Text(s.ev(it, short), color = color) }
            b?.let { Text(s.ev(it, short), color = color) }
        }
    }
}

@Composable
private fun PrayersSinglePane(s: PrayersUiState, trackerContent: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp)) {
        CornerTimes(s, 0)
        Spacer(Modifier.height(8.dp))
        Text(s.hijri, color = Gold, fontSize = 26.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        Text(com.kamalahmed.prayerapp.core.i18n.cityLabel(s.settings.cityName), color = Gold, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(12.dp))
        // The ring takes whatever is left, sized to the smaller dimension so it is never cropped.
        SizedBox(Modifier.fillMaxWidth().weight(1f)) { w, h ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Ring(s, AdaptiveMath.dialDiameter(w, h, minDp = 160f))
            }
        }
        trackerContent()
        CornerTimes(s, 2, Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun PrayersTwoPane(s: PrayersUiState, trackerContent: @Composable () -> Unit) {
    Row(Modifier.fillMaxSize().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        SizedBox(Modifier.weight(1.1f).fillMaxHeight()) { w, h ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Ring(s, AdaptiveMath.dialDiameter(w, h)) }
        }
        Spacer(Modifier.size(16.dp))
        Column(
            Modifier.weight(1f).widthIn(max = 520.dp).fillMaxHeight().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(s.hijri, color = Gold, fontSize = 26.sp)
            Text(com.kamalahmed.prayerapp.core.i18n.cityLabel(s.settings.cityName), color = Gold, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(16.dp))
            CardGroup {
                s.day.forEachIndexed { i, e ->
                    if (i > 0) RowDivider()
                    val isNext = e.prayer == s.next.prayer
                    ListRow(if (L.isBangla) e.prayer.displayName else e.prayer.label(s.settings.abbreviations), shortTitle = if (L.isBangla && s.settings.abbreviations) e.prayer.abbr else null, showChevron = false) {
                        Text(
                            TimeFormat.time(e.time, s.settings.use24h),
                            color = if (isNext) AccentGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal,
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            trackerContent()
        }
    }
}

@Composable
private fun Ring(s: PrayersUiState, diameter: Float) {
    val use24 = s.settings.use24h
    val label = if (s.countUp != null) L.s(R.string.prayers_since, L.arg(s.previous.prayer.displayName)) else L.s(R.string.prayers_left_until)
    val big = if (s.countUp != null) "+" + TimeFormat.countdown(s.countUp) else TimeFormat.countdown(s.remaining)
    // Text scales with the ring so it always fits inside it.
    val k = (diameter / 340f).coerceIn(0.55f, 1.5f)
    Box(
        Modifier.size(diameter.dp).semantics {
            contentDescription = L.s(R.string.prayers_at, L.arg(big), L.arg(label), L.arg(s.next.prayer.displayName), L.arg(TimeFormat.time(s.next.time, use24)))
        },
        contentAlignment = Alignment.Center,
    ) {
        CountdownRing(s.progress, (26f * k).coerceIn(14f, 32f))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(big, fontSize = (38 * k).sp, fontWeight = FontWeight.Light)
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height((8 * k).dp))
            Text(s.next.prayer.displayName, fontSize = (44 * k).sp, fontWeight = FontWeight.Bold)
            Text(TimeFormat.time(s.next.time, use24), style = MaterialTheme.typography.bodyLarge)
            s.iqamaRemaining?.let {
                Spacer(Modifier.height(6.dp))
                Text(L.s(R.string.prayers_iqama_in, L.arg(TimeFormat.countdown(it))), color = AccentGreen, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun CountdownRing(progress: Float, strokeDp: Float) {
    Canvas(Modifier.fillMaxSize().padding(4.dp)) {
        val stroke = strokeDp.dp.toPx()
        val r = (size.minDimension - stroke * 1.2f) / 2
        val tl = Offset(center.x - r, center.y - r)
        val arc = androidx.compose.ui.geometry.Size(r * 2, r * 2)
        drawArc(AccentGreenDim.copy(alpha = 0.45f), 0f, 360f, false, tl, arc, style = Stroke(stroke))
        drawArc(AccentGreen, -90f, 360f * progress, false, tl, arc, style = Stroke(stroke, cap = StrokeCap.Round))
        val ang = Math.toRadians((-90.0 + 360.0 * progress))
        drawCircle(Gold, stroke * 0.55f, Offset(center.x + r * cos(ang).toFloat(), center.y + r * sin(ang).toFloat()))
    }
}
