package com.kamalahmed.prayerapp.ui.history

import com.kamalahmed.prayerapp.core.i18n.L

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import com.kamalahmed.prayerapp.core.i18n.pluralStringResource
import com.kamalahmed.prayerapp.core.i18n.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kamalahmed.prayerapp.R
import com.kamalahmed.prayerapp.core.model.Prayer
import com.kamalahmed.prayerapp.history.HistoryBucket
import com.kamalahmed.prayerapp.history.HistoryRange
import com.kamalahmed.prayerapp.history.HistoryReport
import com.kamalahmed.prayerapp.qada.QadaPrayer
import com.kamalahmed.prayerapp.tracker.Counts
import com.kamalahmed.prayerapp.tracker.PrayerStatus
import com.kamalahmed.prayerapp.ui.qada.prayerColors
import com.kamalahmed.prayerapp.ui.theme.*
import java.text.NumberFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs

internal val DhikrBlue = Color(0xFF7FB2FF)

@StringRes fun Prayer.nameRes(): Int = when (this) {
    Prayer.FAJR -> R.string.prayer_fajr
    Prayer.SUNRISE -> R.string.prayer_sunrise
    Prayer.DHUHR -> R.string.prayer_dhuhr
    Prayer.ASR -> R.string.prayer_asr
    Prayer.MAGHRIB -> R.string.prayer_maghrib
    Prayer.ISHA -> R.string.prayer_isha
}

@StringRes fun QadaPrayer.nameRes(): Int = when (this) {
    QadaPrayer.WITR -> R.string.prayer_witr
    else -> Prayer.valueOf(name).nameRes()
}

@StringRes fun PrayerStatus?.nameRes(): Int = when (this) {
    PrayerStatus.ON_TIME -> R.string.status_on_time
    PrayerStatus.LATE -> R.string.status_late
    PrayerStatus.MISSED -> R.string.status_missed
    null -> R.string.status_not_marked
}

@StringRes fun HistoryRange.nameRes(): Int = when (this) {
    HistoryRange.DAY -> R.string.range_day
    HistoryRange.WEEK -> R.string.range_week
    HistoryRange.MONTH -> R.string.range_month
    HistoryRange.YEAR -> R.string.range_year
    HistoryRange.ALL -> R.string.range_all
}

fun Prayer.tint(): Color = prayerColors[QadaPrayer.of(name)] ?: AccentGreen

@Composable internal fun locale(): Locale = if (L.isBangla) L.BANGLA else (LocalConfiguration.current.locales[0] ?: L.locale).let { if (it.language == "bn") Locale.ENGLISH else it }

@Composable internal fun num(n: Number): String = NumberFormat.getIntegerInstance(locale()).format(n.toLong())

@Composable internal fun short(n: Long): String {
    val l = locale()
    if (L.isBangla) return when {
        n >= 10_000_000 -> stringResource(R.string.fmt_crore, String.format(l, if (n >= 1_000_000_000) "%.0f" else "%.1f", n / 1e7))
        n >= 100_000 -> stringResource(R.string.fmt_lakh, String.format(l, "%.1f", n / 1e5))
        n >= 10_000 -> stringResource(R.string.fmt_k, String.format(l, "%.0f", n / 1e3))
        else -> num(n)
    }
    return when {
        n >= 1_000_000_000 -> stringResource(R.string.fmt_b, String.format(l, "%.1f", n / 1e9))
        n >= 1_000_000 -> stringResource(R.string.fmt_m, String.format(l, "%.1f", n / 1e6))
        n >= 100_000 -> stringResource(R.string.fmt_k, String.format(l, "%.0f", n / 1e3))
        n >= 10_000 -> stringResource(R.string.fmt_k, String.format(l, "%.1f", n / 1e3))
        else -> num(n)
    }
}

@Composable internal fun date(d: LocalDate, @StringRes pattern: Int): String {
    val p = stringResource(pattern); val l = locale()
    val f = remember(p, l) { runCatching { DateTimeFormatter.ofPattern(p, l).let { if (l.language == "bn") it.withDecimalStyle(java.time.format.DecimalStyle.of(l)) else it } }.getOrElse { DateTimeFormatter.ISO_LOCAL_DATE } }
    return d.format(f)
}

@Composable internal fun days(n: Int) = pluralStringResource(R.plurals.days, n, n)

@Composable internal fun weekday(d: DayOfWeek, style: TextStyle = TextStyle.SHORT): String = d.getDisplayName(style, locale())

@Composable internal fun spanTitle(r: HistoryReport): String = when (r.range) {
    HistoryRange.DAY -> date(r.span.start, R.string.date_day)
    HistoryRange.WEEK -> stringResource(R.string.fmt_range, date(r.span.start, R.string.date_short), date(r.span.end, R.string.date_short))
    HistoryRange.MONTH -> date(r.span.start, R.string.date_month)
    HistoryRange.YEAR -> date(r.span.start, R.string.date_year)
    HistoryRange.ALL -> stringResource(R.string.history_since, date(r.span.start, R.string.date_short_year))
}

@Composable internal fun versus(r: HistoryReport): String = when (r.range) {
    HistoryRange.DAY -> stringResource(if (r.span.start == r.today) R.string.history_vs_yesterday else R.string.history_vs_prev_day)
    HistoryRange.WEEK -> stringResource(if (r.today in r.span) R.string.history_vs_last_week else R.string.history_vs_prev_week)
    HistoryRange.MONTH -> r.prevSpan.start.month.getDisplayName(TextStyle.SHORT, locale())
    HistoryRange.YEAR -> date(r.prevSpan.start, R.string.date_year)
    HistoryRange.ALL -> ""
}

@Composable internal fun spanSubtitle(r: HistoryReport): String {
    val v = versus(r)
    val partial = r.range != HistoryRange.DAY && r.today in r.span && r.today != r.span.end
    val vs = stringResource(R.string.history_vs, if (partial) stringResource(R.string.history_same_days, v) else v)
    return if (r.range == HistoryRange.DAY) stringResource(R.string.fmt_dot, date(r.span.start, R.string.date_day_long), vs) else vs
}

@Composable internal fun bucketLabel(r: HistoryReport, b: HistoryBucket): String = when (r.range) {
    HistoryRange.YEAR -> b.start.month.getDisplayName(TextStyle.NARROW, locale())
    HistoryRange.MONTH -> num(b.start.dayOfMonth)
    HistoryRange.ALL -> if (r.byYearBuckets) date(b.start, R.string.date_year)
        else if (r.buckets.size > 7) b.start.month.getDisplayName(TextStyle.NARROW, locale())
        else b.start.month.getDisplayName(TextStyle.SHORT, locale())
    else -> weekday(b.start.dayOfWeek)
}

@Composable internal fun bucketName(r: HistoryReport, b: HistoryBucket): String =
    if (r.range == HistoryRange.ALL && r.byYearBuckets) date(b.start, R.string.date_year)
    else if (r.range == HistoryRange.YEAR || r.range == HistoryRange.ALL) date(b.start, if (b.start.month == b.end.month && b.start.year == b.end.year) R.string.date_month else R.string.date_year)
    else date(b.start, R.string.date_day)

internal val LocalDetailPeriod = androidx.compose.runtime.staticCompositionLocalOf<String?> { null }

internal val LocalCardHeader = androidx.compose.runtime.staticCompositionLocalOf<(@Composable () -> Unit)?> { null }

@Composable internal fun HCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val period = LocalDetailPeriod.current
    val header = LocalCardHeader.current
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Card).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (header != null) header()
        else if (period != null) Text(period, color = TextSecondary, fontSize = 11.sp, modifier = Modifier.align(Alignment.End))
        if (header != null) androidx.compose.runtime.CompositionLocalProvider(LocalCardHeader provides null) { content() }
        else content()
    }
}

@Composable internal fun Sub(text: String) {
    Text(text, color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = if (L.isBangla) 0.sp else 0.8.sp, modifier = Modifier.padding(top = 6.dp))
}

@Composable internal fun Note(text: String, modifier: Modifier = Modifier, align: TextAlign? = null) {
    Text(text, color = TextSecondary, style = MaterialTheme.typography.bodySmall, modifier = modifier, textAlign = align)
}

@Composable internal fun Delta(d: Long) {
    val v = short(abs(d))
    val (t, c) = when {
        d > 0 -> stringResource(R.string.fmt_plus, v) to AccentGreen
        d < 0 -> stringResource(R.string.fmt_minus, v) to Danger
        else -> num(0) to TextSecondary
    }
    Text(t, color = c, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
}

@Composable internal fun Compare(r: HistoryReport, d: Long) {
    if (!r.comparable) return
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Delta(d)
        Note(stringResource(R.string.history_vs, versus(r)))
    }
}

@Composable internal fun Big(value: String, unit: String) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Spacer(Modifier.width(6.dp))
        Text(unit, color = TextSecondary, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 4.dp))
    }
}

@Composable internal fun Ring(parts: List<Pair<Float, Color>>, size: Dp, value: String, label: String) {
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val sw = size.toPx() * 0.11f
            val d = this.size.minDimension - sw
            val tl = Offset(sw / 2, sw / 2)
            drawArc(CardHigh, 0f, 360f, false, tl, Size(d, d), style = Stroke(sw))
            var at = -90f
            parts.forEach { (f, c) ->
                val sweep = 360f * f.coerceIn(0f, 1f)
                if (sweep > 0f) { drawArc(c, at, sweep, false, tl, Size(d, d), style = Stroke(sw)); at += sweep }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(label, color = TextSecondary, fontSize = 10.sp, maxLines = 1)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable internal fun Legend(items: List<Pair<Color, String>>) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        items.forEach { (c, t) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(c))
                Spacer(Modifier.width(5.dp))
                Text(t, fontSize = 12.sp, color = TextSecondary)
            }
        }
    }
}

@Composable internal fun CountLegend(c: Counts) = Legend(listOf(
    AccentGreen to stringResource(R.string.label_on_time_n, num(c.onTime)),
    Gold to stringResource(R.string.label_late_n, num(c.late)),
    Danger to stringResource(R.string.label_missed_n, num(c.missed)),
))

internal fun Counts.segments() = listOf(onTime.toLong() to AccentGreen, late.toLong() to Gold, missed.toLong() to Danger)

internal data class Bar(val label: String, val name: String, val segments: List<Pair<Long, Color>>, val present: Boolean = true, val onClick: (() -> Unit)? = null, val axis: String? = null)

@Composable internal fun Bars(bars: List<Bar>, max: Long? = null, showValues: Boolean = false, height: Dp = 110.dp) {
    if (bars.isEmpty()) return
    val top = (max ?: bars.maxOf { b -> b.segments.sumOf { it.first } }).coerceAtLeast(1)
    val dense = bars.size > 14
    val every = if (bars.size > 14) 5 else 1
    val lifetime = bars.any { it.axis != null }
    Column(Modifier.fillMaxWidth()) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(if (dense) 2.dp else 6.dp)) {
        bars.forEachIndexed { i, b ->
            val total = b.segments.sumOf { it.first }
            val desc = if (b.present) stringResource(R.string.chart_value, b.name, num(total)) else stringResource(R.string.chart_none, b.name)
            Column(
                Modifier.weight(1f).then(if (b.onClick != null && b.present) Modifier.clickable(onClick = b.onClick) else Modifier).semantics { contentDescription = desc },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (showValues) Text(if (b.present) short(total) else "", fontSize = 10.sp, color = TextSecondary, maxLines = 1, softWrap = false)
                Column(Modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(4.dp)).background(CardHigh.copy(alpha = if (b.present) 0.6f else 0.2f)),
                    verticalArrangement = Arrangement.Bottom) {
                    b.segments.asReversed().forEach { (v, c) ->
                        if (v > 0) Box(Modifier.fillMaxWidth().height(height * (v.toFloat() / top).coerceIn(0f, 1f)).background(c))
                    }
                }
                val show = every == 1 || i == 0 || (i + 1) % every == 0
                if (!lifetime) Text(if (show) b.label else "", fontSize = 10.sp, color = TextSecondary, maxLines = 1, softWrap = false, overflow = TextOverflow.Visible, modifier = Modifier.padding(top = 3.dp))
            }
        }
    }
    if (lifetime) LifetimeAxis(bars)
    }
}

@Composable private fun LifetimeAxis(bars: List<Bar>) {
    val scale = androidx.compose.ui.platform.LocalDensity.current.fontScale
    BoxWithConstraints(Modifier.fillMaxWidth().padding(top = 4.dp)) {
        val count = (maxWidth / ((if (L.isBangla) 54.dp else 40.dp) * scale)).toInt().coerceIn(2, 6).coerceAtMost(bars.size)
        val indices = if (count <= 1) listOf(0) else (0 until count).map {
            Math.round(it * (bars.size - 1).toFloat() / (count - 1))
        }.distinct()
        androidx.compose.ui.layout.Layout(
            content = {
                indices.forEach { i ->
                    Text(bars[i].axis.orEmpty(), fontSize = 10.sp, lineHeight = 13.sp, color = TextSecondary, maxLines = 2,
                        textAlign = when {
                            indices.size > 1 && i == 0 -> TextAlign.Start
                            indices.size > 1 && i == bars.lastIndex -> TextAlign.End
                            else -> TextAlign.Center
                        })
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) { measurables, c ->
            val ps = measurables.map { it.measure(c.copy(minWidth = 0, minHeight = 0)) }
            val w = c.maxWidth
            val gap = 4.dp.roundToPx()
            val xs = ps.mapIndexed { k, p ->
                val center = ((indices[k] + 0.5f) / bars.size * w).toInt()
                (center - p.width / 2).coerceIn(0, (w - p.width).coerceAtLeast(0))
            }
            layout(w, ps.maxOfOrNull { it.height } ?: 0) {
                var previousEnd = -gap
                ps.forEachIndexed { k, p ->
                    val last = k == ps.lastIndex
                    val fitsPrevious = xs[k] >= previousEnd + gap
                    val fitsLast = last || k == 0 || xs[k] + p.width + gap <= xs.last()
                    if (k == 0 || (last && ps.size > 1) || (fitsPrevious && fitsLast)) {
                        p.placeRelative(xs[k], 0)
                        previousEnd = xs[k] + p.width
                    }
                }
            }
        }
    }
}

@Composable internal fun bucketBars(r: HistoryReport, onDay: ((LocalDate) -> Unit)? = null, f: (HistoryBucket) -> List<Pair<Long, Color>>): List<Bar> =
    r.buckets.map { b ->
        Bar(bucketLabel(r, b), bucketName(r, b), f(b), b.elapsed, if (onDay != null && b.start == b.end) ({ onDay(b.start) }) else null,
            axis = if (r.range == HistoryRange.ALL) {
                val year = date(b.start, R.string.date_year)
                if (r.byYearBuckets) year else b.start.month.getDisplayName(if (L.isBangla) TextStyle.FULL else TextStyle.SHORT, locale()) + "\n" + year
            } else null)
    }

@Composable internal fun Stack(parts: List<Pair<Float, Color>>, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)).background(CardHigh)) {
        var used = 0f
        parts.forEach { (f, c) ->
            val w = f.coerceIn(0f, 1f - used)
            if (w > 0.001f) { Box(Modifier.weight(w).fillMaxHeight().background(c)); used += w }
        }
        if (used < 0.999f) Spacer(Modifier.weight(1f - used))
    }
}

@Composable internal fun Spark(values: List<Long>, color: Color) {
    Canvas(Modifier.size(52.dp, 20.dp)) {
        if (values.size < 2) return@Canvas
        val mx = values.max().coerceAtLeast(1)
        val p = Path()
        values.forEachIndexed { i, v ->
            val x = i * size.width / (values.size - 1)
            val y = size.height - 2f - (v.toFloat() / mx) * (size.height - 4f)
            if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        drawPath(p, color, style = Stroke(1.6.dp.toPx()))
    }
}

internal fun trend(values: List<Long>): List<Long> {
    if (values.size <= 12) return values
    val k = (values.size + 7) / 8
    return values.chunked(k).map { it.sum() }
}

@Composable internal fun ItemRow(
    color: Color, name: String, sub: String?, value: String, valueColor: Color = Color.Unspecified, delta: Long? = null,
    spark: List<Long>? = null, onClick: (() -> Unit)? = null, extra: (@Composable () -> Unit)? = null,
) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .heightIn(min = 44.dp).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(9.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(name, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (!sub.isNullOrEmpty()) Note(sub)
            extra?.invoke()
        }
        if (spark != null) { Spacer(Modifier.width(8.dp)); Spark(spark, color) }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(value, fontWeight = FontWeight.SemiBold, color = valueColor, maxLines = 1)
            if (delta != null) Delta(delta)
        }
        if (onClick != null) Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
    }
}

@Composable internal fun Link(text: String, onClick: () -> Unit) {
    Row(Modifier.clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button, onClick = onClick).heightIn(min = 40.dp).padding(end = 4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(text, color = AccentGreen, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = AccentGreen, modifier = Modifier.size(18.dp))
    }
}

@Composable internal fun Mini(value: String, label: String, modifier: Modifier, color: Color = Color.Unspecified) {
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(CardHigh).padding(10.dp)) {
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = color, maxLines = 1)
        Text(label, color = TextSecondary, fontSize = 11.sp, lineHeight = 13.sp)
    }
}

internal fun heat(f: Float?): Color = when {
    f == null -> CardHigh.copy(alpha = 0.25f)
    f <= 0f -> CardHigh
    else -> AccentGreen.copy(alpha = 0.2f + 0.8f * f.coerceIn(0f, 1f))
}

/** Month calendar with one tappable cell per day. */
@Composable internal fun MonthCalendar(start: LocalDate, end: LocalDate, today: LocalDate, color: (LocalDate) -> Color, describe: @Composable (LocalDate) -> String, onDay: (LocalDate) -> Unit) {
    val lead = start.dayOfWeek.value - 1
    val cells: List<LocalDate?> = List(lead) { null } + (0 until end.dayOfMonth).map { start.plusDays(it.toLong()) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            DayOfWeek.entries.forEach { Text(weekday(it, TextStyle.NARROW), Modifier.weight(1f), textAlign = TextAlign.Center, color = TextSecondary, fontSize = 11.sp) }
        }
        cells.chunked(7).forEach { week ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                (0 until 7).forEach { i ->
                    val d = week.getOrNull(i)
                    if (d == null) Spacer(Modifier.weight(1f))
                    else {
                        val future = d.isAfter(today)
                        val desc = describe(d)
                        Box(Modifier.weight(1f).aspectRatio(1f).clip(RoundedCornerShape(8.dp)).background(if (future) CardHigh.copy(alpha = 0.2f) else color(d))
                            .clickable(enabled = !future) { onDay(d) }.semantics { contentDescription = desc }, contentAlignment = Alignment.Center) {
                            Text(num(d.dayOfMonth), fontSize = 11.sp, color = if (future) TextSecondary.copy(alpha = 0.5f) else Color.White)
                        }
                    }
                }
            }
        }
    }
}

/** Year grid: one column per week, scrolls sideways on narrow screens. */
@Composable internal fun YearGrid(start: LocalDate, end: LocalDate, today: LocalDate, color: (LocalDate) -> Color, describe: @Composable (LocalDate) -> String, onDay: (LocalDate) -> Unit) {
    val lead = start.dayOfWeek.value - 1
    val all = generateSequence(start) { it.plusDays(1) }.takeWhile { !it.isAfter(end) }.toList()
    val cells: List<LocalDate?> = List(lead) { null } + all
    val l = locale()
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val weeks = cells.chunked(7)
        val cell = ((maxWidth - 2.dp * weeks.size) / weeks.size).coerceIn(9.dp, 16.dp)
        Row(Modifier.horizontalScroll(rememberScrollState(if (today.year == start.year) Int.MAX_VALUE / 2 else 0)), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            weeks.forEach { w ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    val first = w.firstOrNull { it != null && it.dayOfMonth == 1 }
                    Text(first?.month?.getDisplayName(TextStyle.NARROW, l) ?: "", fontSize = 9.sp, color = TextSecondary, maxLines = 1, softWrap = false, modifier = Modifier.width(cell))
                    (0 until 7).forEach { i ->
                        val d = w.getOrNull(i)
                        if (d == null) Spacer(Modifier.size(cell))
                        else {
                            val future = d.isAfter(today)
                            val desc = describe(d)
                            Box(Modifier.size(cell).clip(RoundedCornerShape(2.dp)).background(if (future) CardHigh.copy(alpha = 0.2f) else color(d))
                                .clickable(enabled = !future) { onDay(d) }.semantics { contentDescription = desc })
                        }
                    }
                }
            }
        }
    }
}

@Composable internal fun Segmented(labels: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Card).padding(3.dp)) {
        labels.forEachIndexed { i, l ->
            val on = i == selected
            Box(Modifier.weight(1f).clip(RoundedCornerShape(11.dp)).background(if (on) CardHigh else Color.Transparent)
                .clickable(role = Role.Tab) { onSelect(i) }.heightIn(min = 38.dp).semantics { selected(on) }, contentAlignment = Alignment.Center) {
                Text(l, color = if (on) Color.White else TextSecondary, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal, maxLines = 1, fontSize = 14.sp)
            }
        }
    }
}

private fun androidx.compose.ui.semantics.SemanticsPropertyReceiver.selected(on: Boolean) {
    this[androidx.compose.ui.semantics.SemanticsProperties.Selected] = on
}
