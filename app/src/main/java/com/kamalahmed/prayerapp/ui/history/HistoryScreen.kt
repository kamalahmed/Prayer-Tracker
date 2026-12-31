package com.kamalahmed.prayerapp.ui.history

import com.kamalahmed.prayerapp.core.i18n.L

import android.Manifest
import android.app.NotificationManager
import com.kamalahmed.prayerapp.ui.common.showClockPicker
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.kamalahmed.prayerapp.core.i18n.pluralStringResource
import com.kamalahmed.prayerapp.core.i18n.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kamalahmed.prayerapp.R
import com.kamalahmed.prayerapp.core.model.Prayer
import com.kamalahmed.prayerapp.core.safety.AppErrors
import com.kamalahmed.prayerapp.core.safety.guard
import com.kamalahmed.prayerapp.data.settings.AppSettings
import com.kamalahmed.prayerapp.history.HistoryRange
import com.kamalahmed.prayerapp.history.HistoryRanges
import com.kamalahmed.prayerapp.history.HistoryReport
import com.kamalahmed.prayerapp.history.HistoryRequest
import com.kamalahmed.prayerapp.insights.CoachAction
import com.kamalahmed.prayerapp.insights.Health
import com.kamalahmed.prayerapp.nafl.Clock12
import com.kamalahmed.prayerapp.nafl.NaflItem
import com.kamalahmed.prayerapp.qada.QadaPrayer
import com.kamalahmed.prayerapp.summary.SummaryKind
import com.kamalahmed.prayerapp.summary.SummaryNotifier
import com.kamalahmed.prayerapp.tracker.PrayerStatus
import com.kamalahmed.prayerapp.ui.adaptive.LocalAdaptive
import com.kamalahmed.prayerapp.ui.qada.SectionTitle
import com.kamalahmed.prayerapp.ui.qada.prayerColors
import com.kamalahmed.prayerapp.ui.streaks.color
import com.kamalahmed.prayerapp.ui.theme.*
import java.time.LocalDate

/** Callbacks from the stateless History layout. */
class HistoryActions(
    val range: (HistoryRange) -> Unit = {},
    val shift: (Long) -> Unit = {},
    val today: () -> Unit = {},
    val openDay: (LocalDate) -> Unit = {},
    val cycle: (LocalDate, Prayer) -> Unit = { _, _ -> },
    val set: (LocalDate, Prayer, PrayerStatus?) -> Unit = { _, _, _ -> },
    val coach: (CoachAction) -> Unit = {},
    val notHelpful: (List<String>) -> Unit = {},
    val hideCoach: (Boolean) -> Unit = {},
    val notify: (SummaryKind, Boolean) -> Unit = { _, _ -> },
    val time: (SummaryKind, Int) -> Unit = { _, _ -> },
    val itemStreak: suspend (String, LocalDate) -> Int? = { _, _ -> null },
)

@Composable
fun HistoryScreen(vm: HistoryViewModel, resetKey: Long = 0, onAction: (CoachAction) -> Unit) {
    val st by vm.state.collectAsStateWithLifecycle()
    val failed by vm.failed.collectAsStateWithLifecycle()
    val coach by vm.coach.collectAsStateWithLifecycle()
    val ui = st
    if (ui == null) {
        Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(if (failed) R.string.history_error else R.string.history_loading))
            if (failed) Button(onClick = vm::retry) { Text(stringResource(R.string.action_retry)) }
        }
        return
    }
    val actions = HistoryActions(
        range = vm::range, shift = vm::shift, today = vm::today,
        openDay = { vm.open(HistoryRequest(HistoryRange.DAY, it)) },
        cycle = { d, p -> vm.cycle(d, p) }, set = { d, p, s -> vm.set(d, p, s) },
        coach = { a -> if (a == CoachAction.STATS) vm.open(HistoryRequest(HistoryRange.DAY, ui.report.today)) else onAction(a) },
        notHelpful = vm::notHelpful, hideCoach = vm::hideCoach,
        notify = { k, on -> vm.notify(k, on) }, time = { k, m -> vm.time(k, m) },
        itemStreak = vm::itemStreak,
    )
    key(resetKey) { HistoryContent(ui, coach, actions) }
}

@Composable
fun HistoryContent(ui: HistoryUi, coach: CoachUi?, a: HistoryActions) {
    val r = ui.report
    var drill by rememberSaveable { mutableStateOf<String?>(null) }
    var edit by rememberSaveable { mutableStateOf<String?>(null) }
    val onEdit: (LocalDate) -> Unit = { edit = it.toString() }
    val open: (String) -> Unit = { key ->
        if (r.range == HistoryRange.DAY) a.range(HistoryRange.WEEK)
        drill = key
    }
    edit?.let { e ->
        val d = runCatching { LocalDate.parse(e) }.getOrNull()
        if (d == null || d !in r.span) LaunchedEffect(e) { edit = null }
        else DayEditor(d, r.day(d)?.statuses.orEmpty(), { p, s -> a.set(d, p, s) }, { edit = null; drill = null; a.openDay(d) }) { edit = null }
    }
    val key = drill
    if (key != null) {
        BackHandler { drill = null }
        DrillDown(r, key, a, onPick = { drill = it }, onBack = { drill = null }, onEdit = onEdit)
        return
    }
    val health = coach?.report?.scorecards?.associate { it.id to it.health }.orEmpty()
    val attention = stringResource(R.string.health_attention)
    fun hint(id: String, fallback: String = "") = if (health[id] == Health.ATTENTION && r.today in r.span) attention else fallback
    val sections = listOf<@Composable () -> Unit>(
        { Section(1, stringResource(R.string.sec_fard), hint("fard", if (r.range == HistoryRange.DAY) "" else stringResource(R.string.hint_tap_prayer))) { FardCard(r, a, open, onEdit) } },
        { Section(2, stringResource(R.string.sec_sunnah), hint("sunnah")) { SunnahCard(r, a, open) } },
        { Section(3, stringResource(R.string.sec_dhikr), hint("dhikr", pluralStringResource(R.plurals.counters, r.counters.size, r.counters.size))) { DhikrCard(r, a, open) } },
        { Section(4, stringResource(R.string.sec_quran), hint("quran")) { QuranCard(r, a, open) } },
        { Section(5, stringResource(R.string.sec_qada), hint("qada")) { QadaCard(r, a, open) } },
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        RangeBar(r, HistoryRange.entries, a)
        Spacer(Modifier.height(8.dp))
        if (coach != null) { CoachCard(coach, a.coach, a.notHelpful, a.hideCoach); Spacer(Modifier.height(12.dp)) }
        val cols = LocalAdaptive.current.dashboardColumns.coerceIn(1, 2)
        Kpis(r, if (cols > 1) 6 else 3)
        if (cols == 1) sections.forEach { it() }
        else Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(Modifier.weight(1f)) { sections[0](); sections[2](); sections[4]() }
            Column(Modifier.weight(1f)) { sections[1](); sections[3]() }
        }
        Row(Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 20.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.sec_reminders), fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
            Text(stringResource(R.string.hint_optional), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
        RemindersCard(ui.settings, a.notify, a.time)
        Note(stringResource(R.string.history_note), Modifier.fillMaxWidth().padding(vertical = 16.dp), TextAlign.Center)
        Spacer(Modifier.height(16.dp))
    }
}

@Composable private fun Section(n: Int, title: String, hint: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth()) { SectionTitle(n, title, hint); content() }
}

@Composable internal fun RangeBar(r: HistoryReport, ranges: List<HistoryRange>, a: HistoryActions) {
    Segmented(ranges.map { stringResource(it.nameRes()) }, ranges.indexOf(r.range), { a.range(ranges[it]) })
    Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { a.shift(-1) }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.history_prev)) }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(spanTitle(r), fontWeight = FontWeight.SemiBold, fontSize = 17.sp, textAlign = TextAlign.Center)
            Note(spanSubtitle(r), align = TextAlign.Center)
            if (r.today !in r.span) Text(stringResource(R.string.history_back_today), color = AccentGreen, fontSize = 12.sp,
                modifier = Modifier.clickable(role = Role.Button, onClick = a.today).padding(6.dp))
        }
        IconButton(onClick = { a.shift(1) }, enabled = HistoryRanges.canGoNext(r.span, r.today)) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.history_next))
        }
    }
}

@Composable private fun Kpis(r: HistoryReport, perRow: Int) {
    val t = r.totals; val p = r.previous
    fun d(x: Number, y: Number) = if (r.comparable) x.toLong() - y.toLong() else null
    data class K(val label: Int, val value: String, val unit: String, val delta: Long?, val color: Color, val foot: String? = null)
    val list = listOf(
        K(R.string.kpi_fard, num(t.fard.prayed), stringResource(R.string.fmt_slash_of, num(t.fard.due)), d(t.fard.prayed, p.fard.prayed), AccentGreen),
        K(R.string.kpi_sunnah, short(t.sunnah.toLong()), stringResource(R.string.unit_rk), d(t.sunnah, p.sunnah), AccentGreen),
        K(R.string.kpi_dhikr, short(t.dhikr), "", d(t.dhikr, p.dhikr), DhikrBlue),
        K(R.string.kpi_quran, short(t.pages.toLong()), stringResource(R.string.unit_pg), d(t.pages, p.pages), Gold),
        K(R.string.kpi_qada, short(t.qadaTotal.toLong()), "", d(t.qadaTotal, p.qadaTotal), Gold),
        K(R.string.kpi_streak, num(r.streaks.current), stringResource(R.string.unit_days), null, Gold, stringResource(R.string.kpi_best, r.streaks.best)),
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        list.chunked(perRow).forEach { row ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { k ->
                    Column(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(16.dp)).background(Card).padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(k.color)); Spacer(Modifier.width(5.dp))
                            Text(stringResource(k.label), color = TextSecondary, fontSize = 12.sp, maxLines = if (L.isBangla) 2 else 1, overflow = TextOverflow.Ellipsis)
                        }
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(k.value, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            if (k.unit.isNotEmpty()) Text(k.unit, color = TextSecondary, fontSize = 11.sp, maxLines = 1, modifier = Modifier.padding(start = 2.dp, bottom = 3.dp))
                        }
                        if (k.delta != null) Delta(k.delta) else if (k.foot != null) Text(k.foot, color = TextSecondary, fontSize = 11.sp, maxLines = 1)
                    }
                }
            }
        }
    }
}

internal fun fardHeat(c: com.kamalahmed.prayerapp.tracker.Counts): Color =
    if (c.due == 0) heat(null) else heat((c.onTime + c.late * 0.5f) / 5f)

@Composable private fun FardCard(r: HistoryReport, a: HistoryActions, open: (String) -> Unit, onEdit: (LocalDate) -> Unit) = HCard {
    val c = r.totals.fard
    val due = c.due.coerceAtLeast(1).toFloat()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Ring(listOf(c.onTime / due to AccentGreen, c.late / due to Gold), 92.dp, stringResource(R.string.fmt_percent, c.completionPct), stringResource(R.string.label_prayed))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Big(num(c.prayed), stringResource(R.string.fmt_out_of, num(c.due)))
            Compare(r, (c.prayed - r.previous.fard.prayed).toLong())
            CountLegend(c)
        }
    }
    if (c.due == 0 && r.range != HistoryRange.DAY) Note(stringResource(R.string.fard_empty))
    if (r.range == HistoryRange.DAY) {
        val day = r.days.firstOrNull()
        val d = r.span.start
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Prayer.obligatory.forEach { p ->
                val s = day?.statuses?.get(p)
                val enabled = d < r.today || p in r.passed || s != null
                val name = stringResource(p.nameRes())
                val desc = stringResource(R.string.fmt_pair, name, stringResource(if (enabled) s.nameRes() else R.string.status_upcoming))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(44.dp).clip(CircleShape).background(if (s != null) s.color() else Color.Transparent)
                        .border(2.dp, if (s != null) s.color() else if (enabled) AccentGreen else CardHigh, CircleShape)
                        .clickable(enabled = enabled, role = Role.Checkbox) { a.cycle(d, p) }.semantics { contentDescription = desc },
                        contentAlignment = Alignment.Center) {
                        when (s) {
                            PrayerStatus.ON_TIME -> Icon(Icons.Filled.Check, null, tint = Color.Black)
                            PrayerStatus.LATE -> Icon(Icons.Filled.Schedule, null, tint = Color.Black)
                            PrayerStatus.MISSED -> Icon(Icons.Filled.Close, null, tint = Color.Black)
                            null -> Unit
                        }
                    }
                    Text(name, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp).clickable(role = Role.Button) { open("p:${p.name}") })
                }
            }
        }
        Note(stringResource(R.string.fard_tap_hint), Modifier.fillMaxWidth(), TextAlign.Center)
    } else {
        Bars(bucketBars(r, onEdit) { it.totals.fard.segments() }, max = if (r.range == HistoryRange.YEAR) null else 5, showValues = r.range == HistoryRange.WEEK)
        val describe: @Composable (LocalDate) -> String = { d ->
            val n = date(d, R.string.date_day)
            val x = r.day(d)?.fard
            if (x == null || x.due == 0) stringResource(R.string.chart_none, n) else stringResource(R.string.chart_value, n, stringResource(R.string.fmt_of_short, num(x.prayed), num(x.due)))
        }
        if (r.range == HistoryRange.MONTH) {
            Sub(stringResource(R.string.sub_calendar))
            MonthCalendar(r.span.start, r.span.end, r.today, { fardHeat(r.day(it)?.fard ?: com.kamalahmed.prayerapp.tracker.Counts()) }, describe, onEdit)
        }
        if (r.range == HistoryRange.YEAR) {
            Sub(stringResource(R.string.sub_year))
            val byDay = remember(r) { r.days.associateBy { it.date } }
            YearGrid(r.span.start, r.span.end, r.today, { fardHeat(byDay[it]?.fard ?: com.kamalahmed.prayerapp.tracker.Counts()) }, describe, onEdit)
        }
        Sub(stringResource(R.string.sub_by_prayer))
        Prayer.obligatory.forEach { p ->
            val x = r.totals.prayer(p); val y = r.previous.prayer(p)
            ItemRow(p.tint(), stringResource(p.nameRes()), stringResource(R.string.fard_breakdown, num(x.onTime), num(x.late), num(x.missed)),
                stringResource(R.string.fmt_of_short, num(x.prayed), num(x.due)), delta = if (r.comparable) (x.prayed - y.prayed).toLong() else null,
                onClick = { open("p:${p.name}") }) {
                if (r.range == HistoryRange.WEEK) Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    r.buckets.forEach { b ->
                        val day = r.day(b.start)
                        val cc = day?.let { r.countsFor(it, p) }
                        val col = when { cc == null || cc.due == 0 -> CardHigh; cc.onTime > 0 -> AccentGreen; cc.late > 0 -> Gold; else -> Danger }
                        Box(Modifier.size(12.dp, 6.dp).clip(RoundedCornerShape(2.dp)).background(col))
                    }
                } else if (x.due > 0) Stack(x.segments().map { (v, col) -> v.toFloat() / x.due to col })
            }
        }
    }
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Mini(num(r.streaks.current), stringResource(R.string.streak_current), Modifier.weight(1f).fillMaxHeight(), Gold)
        Mini(num(r.streaks.best), stringResource(R.string.streak_best), Modifier.weight(1f).fillMaxHeight(), Gold)
        if (r.range == HistoryRange.DAY) Mini(num(r.streaks.inRow), stringResource(R.string.streak_in_row), Modifier.weight(1f).fillMaxHeight(), AccentGreen)
        else Mini(num(r.totals.fullDays), stringResource(R.string.streak_full), Modifier.weight(1f).fillMaxHeight(), AccentGreen)
    }
    if (r.range != HistoryRange.DAY) {
        r.bestDay?.let { Note(stringResource(R.string.best_day, date(it.date, R.string.date_day), it.fard.prayed)) }
        if (r.fardRun > 0) Note(stringResource(R.string.fard_run, days(r.fardRun)))
    }
    var runs by rememberSaveable { mutableStateOf(false) }
    Link(stringResource(if (runs) R.string.streak_history_hide else R.string.streak_history)) { runs = !runs }
    if (runs) {
        val all = r.streaks.runs
        if (all.isEmpty()) Note(stringResource(R.string.streak_none))
        all.take(20).forEach { run ->
            val span = if (run.start == run.end) date(run.start, R.string.date_short_year)
                else stringResource(R.string.fmt_range, date(run.start, R.string.date_short), date(run.end, R.string.date_short_year))
            Text(stringResource(R.string.streak_run, days(run.days), span), style = MaterialTheme.typography.bodySmall)
        }
        if (all.size > 20) Note(stringResource(R.string.streak_more, 20, all.size))
    }
}

@Composable internal fun itemName(i: NaflItem) = if (i.enabled) i.displayName else stringResource(R.string.hidden_item, i.displayName)

@Composable private fun SunnahCard(r: HistoryReport, a: HistoryActions, open: (String) -> Unit) = HCard {
    val t = r.totals; val p = r.previous
    val possible = r.sunnahPossible.coerceAtLeast(1)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Ring(listOf(t.sunnah.toFloat() / possible to AccentGreen), 84.dp, stringResource(R.string.fmt_percent, Math.round(t.sunnah * 100f / possible)), stringResource(R.string.sunnah_of_daily))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Big(num(t.sunnah), stringResource(R.string.fmt_out_of, stringResource(R.string.rakaat_n, num(r.sunnahPossible))))
            Compare(r, (t.sunnah - p.sunnah).toLong())
        }
    }
    if (r.range != HistoryRange.DAY) Bars(bucketBars(r) { listOf(it.totals.sunnah.toLong() to AccentGreen) }, max = if (r.range == HistoryRange.YEAR) null else 12, showValues = r.range == HistoryRange.WEEK)
    Sub(stringResource(R.string.sub_sunnah))
    r.sunnahItems.forEach { i ->
        val x = t.item(i.id); val y = p.item(i.id)
        if (r.range == HistoryRange.DAY) DoneRow(i, stringResource(R.string.rakaat_n, num(i.rakaat)), x.days > 0, AccentGreen) { open("i:${i.id}") }
        else ItemRow(AccentGreen, itemName(i), stringResource(R.string.rakaat_n, num(x.days * i.rakaat)), stringResource(R.string.days_of, num(x.days), num(t.days)),
            delta = if (r.comparable) (x.days - y.days).toLong() else null, onClick = { open("i:${i.id}") }) {
            Stack(listOf(x.days.toFloat() / t.days.coerceAtLeast(1) to AccentGreen))
        }
    }
    if (r.otherItems.isNotEmpty()) {
        Sub(stringResource(R.string.sub_other, num(r.otherDays)))
        r.otherItems.forEach { i ->
            val x = t.item(i.id); val y = p.item(i.id)
            if (r.range == HistoryRange.DAY) DoneRow(i, if (x.count > 1) num(x.count) else null, x.days > 0, Gold) { open("i:${i.id}") }
            else ItemRow(Gold, itemName(i), if (x.count > x.days) stringResource(R.string.fmt_dot, num(x.count), stringResource(R.string.unit_counts)) else null,
                days(x.days), delta = if (r.comparable) (x.days - y.days).toLong() else null, onClick = { open("i:${i.id}") })
        }
    }
    Link(stringResource(R.string.log_nafl)) { a.coach(CoachAction.NAFL) }
}

@Composable private fun DoneRow(i: NaflItem, sub: String?, done: Boolean, color: Color, onClick: () -> Unit) =
    ItemRow(if (done) color else CardHigh, itemName(i), sub, stringResource(if (done) R.string.label_done else R.string.fmt_dash), if (done) color else TextSecondary, onClick = onClick)

@Composable private fun DhikrCard(r: HistoryReport, a: HistoryActions, open: (String) -> Unit) = HCard {
    val t = r.totals; val p = r.previous
    Column { Big(num(t.dhikr), stringResource(R.string.unit_counts)); Compare(r, t.dhikr - p.dhikr) }
    if (r.range != HistoryRange.DAY) Bars(bucketBars(r) { listOf(it.totals.dhikr to DhikrBlue) }, showValues = r.range == HistoryRange.WEEK)
    Sub(stringResource(R.string.sub_counters))
    var all by rememberSaveable { mutableStateOf(false) }
    val limit = 8
    (if (all) r.counters else r.counters.take(limit)).forEach { i ->
        val x = t.item(i.id).count; val y = p.item(i.id).count
        val delta = if (r.comparable) x - y else null
        if (r.range == HistoryRange.DAY) {
            ItemRow(DhikrBlue, itemName(i), if (i.dailyTarget > 0) stringResource(R.string.target_n, num(i.dailyTarget)) else stringResource(R.string.no_target),
                num(x), delta = delta, onClick = { open("i:${i.id}") },
                extra = if (i.dailyTarget > 0) ({ Stack(listOf(x.toFloat() / i.dailyTarget to DhikrBlue)) }) else null)
        } else {
            val spark = trend(r.buckets.filter { it.elapsed }.map { it.totals.item(i.id).count })
            ItemRow(DhikrBlue, itemName(i), stringResource(R.string.avg_day, num(x / t.days.coerceAtLeast(1))), num(x), delta = delta, spark = spark, onClick = { open("i:${i.id}") })
        }
    }
    if (r.counters.size > limit) TextButton(onClick = { all = !all }) {
        Text(if (all) stringResource(R.string.show_less) else stringResource(R.string.show_more, r.counters.size - limit))
    }
    Note(stringResource(R.string.counters_note))
    Link(stringResource(R.string.tip_dhikr_action)) { a.coach(CoachAction.NAFL) }
}

@Composable private fun QuranCard(r: HistoryReport, a: HistoryActions, open: (String) -> Unit) = HCard {
    val t = r.totals
    Column { Big(num(t.pages), stringResource(R.string.unit_pages)); Compare(r, (t.pages - r.previous.pages).toLong()) }
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Mini(num(t.minutes), stringResource(R.string.quran_minutes), Modifier.weight(1f).fillMaxHeight())
        if (r.range == HistoryRange.DAY) Mini(stringResource(if (t.quranDays > 0) R.string.label_done else R.string.fmt_dash), stringResource(R.string.quran_mark), Modifier.weight(1f).fillMaxHeight())
        else Mini(stringResource(R.string.fmt_of_short, num(t.quranDays), num(t.days)), stringResource(R.string.quran_days), Modifier.weight(1f).fillMaxHeight())
    }
    when (r.range) {
        HistoryRange.DAY -> {
            Sub(stringResource(R.string.sub_last7))
            Bars(r.last7.map { d -> Bar(weekday(d.date.dayOfWeek), date(d.date, R.string.date_day), listOf(d.pages.toLong() to Gold), onClick = { a.openDay(d.date) }) }, showValues = true, height = 80.dp)
        }
        HistoryRange.MONTH -> {
            val top = r.days.maxOfOrNull { it.pages }?.coerceAtLeast(1) ?: 1
            MonthCalendar(r.span.start, r.span.end, r.today, { d ->
                val x = r.day(d)
                when { x == null -> heat(null); x.pages > 0 -> heat(x.pages.toFloat() / top); x.quran -> heat(0.3f); else -> heat(0f) }
            }, { d -> stringResource(R.string.chart_value, date(d, R.string.date_day), num(r.day(d)?.pages ?: 0)) }, a.openDay)
        }
        else -> Bars(bucketBars(r, a.openDay) { listOf(it.totals.pages.toLong() to Gold) }, showValues = r.range == HistoryRange.WEEK)
    }
    if (r.range != HistoryRange.DAY) Note(stringResource(R.string.quran_run, days(r.quranRun)))
    HafeziHistoryNote(r)
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Link(stringResource(R.string.quran_detail)) { open("quran") }
        Link(stringResource(R.string.quran_reminders)) { a.coach(CoachAction.NAFL) }
    }
}

@Composable private fun QadaCard(r: HistoryReport, a: HistoryActions, open: (String) -> Unit) = HCard {
    val q = r.qada
    val t = r.totals
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (q != null && q.hasDebt) {
            Ring(listOf(q.progress to Gold), 84.dp, stringResource(R.string.fmt_percent, Math.round(q.progress * 100)), stringResource(R.string.qada_made_up))
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Big(num(t.qadaTotal), stringResource(R.string.qada_made_up))
            Compare(r, (t.qadaTotal - r.previous.qadaTotal).toLong())
            when {
                q == null || !q.hasDebt -> Note(stringResource(R.string.qada_none_set))
                q.finishDate != null -> Note(stringResource(R.string.qada_left_finish, num(q.remaining), date(q.finishDate, R.string.date_month_short)))
                else -> Note(stringResource(R.string.qada_left, num(q.remaining)))
            }
        }
    }
    val prayers = QadaPrayer.entries.filter { it in QadaPrayer.fard || (t.qada[it] ?: 0) > 0 }
    if (r.range != HistoryRange.DAY) Bars(bucketBars(r) { b -> prayers.map { (b.totals.qada[it] ?: 0).toLong() to prayerColors.getValue(it) } }, showValues = r.range == HistoryRange.WEEK)
    Legend(prayers.map { prayerColors.getValue(it) to stringResource(R.string.fmt_sentences, stringResource(it.nameRes()), num(t.qada[it] ?: 0)) })
    Note(stringResource(R.string.qada_separate))
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Link(stringResource(R.string.qada_detail)) { open("qada") }
        Link(stringResource(R.string.log_qada)) { a.coach(CoachAction.QADA) }
    }
}

@Composable private fun RemindersCard(s: AppSettings, onNotify: (SummaryKind, Boolean) -> Unit, onTime: (SummaryKind, Int) -> Unit) = HCard {
    val ctx = LocalContext.current
    val denied = stringResource(R.string.reminder_denied)
    var pending by remember { mutableStateOf<SummaryKind?>(null) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        pending?.let { onNotify(it, granted) }; pending = null
        if (!granted) AppErrors.report(denied)
    }
    SummaryKind.entries.forEach { kind ->
        val weekly = kind == SummaryKind.WEEK
        val enabled = if (weekly) s.summaryWeekly else s.summaryDaily
        val minute = if (weekly) s.summaryWeeklyMinute else s.summaryDailyMinute
        val toggle = stringResource(if (weekly) R.string.reminder_weekly_toggle else R.string.reminder_daily_toggle)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(if (weekly) R.string.reminder_weekly else R.string.reminder_daily), fontWeight = FontWeight.SemiBold)
                Note(stringResource(if (weekly) R.string.reminder_weekly_sub else R.string.reminder_daily_sub, Clock12.label(minute)))
                Text(stringResource(R.string.reminder_change_time), color = AccentGreen, fontSize = 12.sp, modifier = Modifier.clickable(role = Role.Button) {
                    guard("History", "time picker") { showClockPicker(ctx, minute, false) { onTime(kind, it) } }
                }.padding(vertical = 6.dp))
            }
            Switch(enabled, { value ->
                guard("History", "notification permission") {
                    if (value) SummaryNotifier.createChannel(ctx)
                    if (value && Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                        pending = kind; permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else onNotify(kind, value)
                }
            }, Modifier.semantics { contentDescription = toggle })
        }
    }
    Note(stringResource(R.string.reminder_note))
    val blocked = guard("History", "notification state") {
        !NotificationManagerCompat.from(ctx).areNotificationsEnabled() ||
            ctx.getSystemService(NotificationManager::class.java).getNotificationChannel(SummaryNotifier.CHANNEL)?.importance == NotificationManager.IMPORTANCE_NONE
    } ?: false
    if (blocked) {
        Text(stringResource(R.string.reminder_blocked), style = MaterialTheme.typography.bodySmall, color = Gold)
        TextButton(onClick = { guard("History", "notification settings") { ctx.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName)) } }) {
            Text(stringResource(R.string.reminder_open_settings))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable private fun DayEditor(d: LocalDate, day: Map<Prayer, PrayerStatus>, onSet: (Prayer, PrayerStatus?) -> Unit, onOpen: () -> Unit, onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(date(d, R.string.date_day_full)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Prayer.obligatory.forEach { p ->
                    Text(stringResource(p.nameRes()), fontWeight = FontWeight.Medium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(PrayerStatus.ON_TIME, PrayerStatus.LATE, PrayerStatus.MISSED, null).forEach { v ->
                            FilterChip(selected = day[p] == v, onClick = { onSet(p, v) },
                                label = { Text(stringResource(if (v == null) R.string.status_clear else v.nameRes()), fontSize = 12.sp) })
                        }
                    }
                }
            }
        },
        dismissButton = { TextButton(onClick = onOpen) { Text(stringResource(R.string.open_day)) } },
        confirmButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.action_done)) } },
    )
}

/** Shows how much of the visible Quran history was filled from Hafezi Quran. */
@Composable private fun HafeziHistoryNote(r: com.kamalahmed.prayerapp.history.HistoryReport) {
    val hafezi = com.kamalahmed.prayerapp.hafezi.LocalHafeziDays.current
    val dates = r.days.map { it.date.toString() }.toSet()
    val n = hafezi.count { it in dates }
    if (n > 0) com.kamalahmed.prayerapp.hafezi.HafeziSourceLabel(
        if (r.range == com.kamalahmed.prayerapp.history.HistoryRange.DAY && n == 1) stringResource(R.string.hafezi_from)
        else stringResource(R.string.hafezi_from_days, num(n)),
    )
}
