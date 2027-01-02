package com.kamalahmed.prayerapp.ui.history
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.kamalahmed.prayerapp.core.i18n.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kamalahmed.prayerapp.R
import com.kamalahmed.prayerapp.core.model.Prayer
import com.kamalahmed.prayerapp.history.HistoryBucket
import com.kamalahmed.prayerapp.history.HistoryDay
import com.kamalahmed.prayerapp.history.HistoryRange
import com.kamalahmed.prayerapp.history.HistoryReport
import com.kamalahmed.prayerapp.history.HistoryTotals
import com.kamalahmed.prayerapp.insights.CoachAction
import com.kamalahmed.prayerapp.insights.InsightsEngine
import com.kamalahmed.prayerapp.nafl.NaflItem
import com.kamalahmed.prayerapp.qada.QadaPrayer
import com.kamalahmed.prayerapp.ui.qada.prayerColors
import com.kamalahmed.prayerapp.ui.theme.*
import java.time.LocalDate

/** Detail view for one prayer ("p:FAJR"), one nafl item or counter ("i:id"), "quran" or "qada". */
@Composable internal fun DrillDown(r: HistoryReport, key: String, actions: HistoryActions, onPick: (String) -> Unit, onBack: () -> Unit, onEdit: (LocalDate) -> Unit) {
    val a = with(actions) { HistoryActions(range, shift, today, { onBack(); openDay(it) }, cycle, set, coach, notHelpful, hideCoach, notify, time, itemStreak) }
    val prayer = if (key.startsWith("p:")) Prayer.entries.firstOrNull { it.name == key.drop(2) } else null
    val items = r.sunnahItems + r.otherItems + r.counters
    val item = if (key.startsWith("i:")) items.firstOrNull { it.id == key.drop(2) } else null
    if (prayer == null && item == null && key != "quran" && key != "qada") {
        // A hidden item may vanish when the range changes; wait for the new report before leaving.
        if (r.range != HistoryRange.DAY) LaunchedEffect(key, r.span) { onBack() }
        return
    }
    val (title, color) = when {
        prayer != null -> stringResource(prayer.nameRes()) to prayer.tint()
        item != null -> itemName(item) to if (item.isCounter) DhikrBlue else if (item.baseline) AccentGreen else Gold
        key == "quran" -> stringResource(R.string.sec_quran) to Gold
        else -> stringResource(R.string.sec_qada) to Gold
    }
    CompositionLocalProvider(LocalDetailPeriod provides spanTitle(r)) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.clickable(role = Role.Button, onClick = onBack).heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), tint = AccentGreen)
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, color = color, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(spanTitle(r), color = TextSecondary, fontSize = 12.sp)
            }
        }
        val chips: List<Pair<String, String>> = when {
            prayer != null -> Prayer.obligatory.map { "p:${it.name}" to stringResource(it.nameRes()) }
            item != null -> (if (item.isCounter) r.counters else if (item.baseline) r.sunnahItems else r.otherItems).map { "i:${it.id}" to it.displayName }
            else -> emptyList()
        }
        if (chips.size > 1) Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            chips.forEach { (k, l) ->
                Text(l, fontSize = 13.sp, color = if (k == key) Color.Black else Color.White, modifier = Modifier.clip(RoundedCornerShape(50))
                    .background(if (k == key) color else Card).clickable(role = Role.Tab) { onPick(k) }.padding(horizontal = 12.dp, vertical = 8.dp))
            }
        }
        Column { RangeBar(r, HistoryRange.entries.filter { it != HistoryRange.DAY || r.range == HistoryRange.DAY }, a) }
        when {
            prayer != null -> PrayerDetail(r, prayer, a, onPick, onEdit)
            item != null -> ItemDetail(r, item, color, a, onPick)
            key == "quran" -> SimpleDetail(r, "quran", Gold, a, stringResource(R.string.unit_pages), { it.pages.toLong() }, { it.pages.toLong() }, { it.quran }, daily = { d ->
                if (d.pages > 0 || d.minutes > 0) stringResource(R.string.fmt_dot, num(d.pages), com.kamalahmed.prayerapp.core.i18n.DurationFormat.format(d.minutes))
                else num(d.pages)
            }, bucket = { b ->
                if (b.totals.pages > 0 || b.totals.minutes > 0) stringResource(R.string.fmt_dot, num(b.totals.pages), com.kamalahmed.prayerapp.core.i18n.DurationFormat.format(b.totals.minutes))
                else num(b.totals.pages)
            }) {
                Note(stringResource(R.string.fmt_pair, stringResource(R.string.duration_reading), com.kamalahmed.prayerapp.core.i18n.DurationFormat.format(r.totals.minutes)))
                HafeziDetailNote(r)
                Note(stringResource(R.string.quran_run, days(r.quranRun)))
                Link(stringResource(R.string.quran_reminders)) { a.coach(CoachAction.NAFL) }
            }
            else -> QadaDetail(r, a)
        }
        Spacer(Modifier.height(24.dp))
    }
    }
}

@Composable private fun PrayerDetail(r: HistoryReport, p: Prayer, a: HistoryActions, onPick: (String) -> Unit, onEdit: (LocalDate) -> Unit) {
    val x = r.totals.prayer(p); val y = r.previous.prayer(p)
    val due = x.due.coerceAtLeast(1).toFloat()
    val name = stringResource(p.nameRes())
    HCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Ring(listOf(x.onTime / due to AccentGreen, x.late / due to Gold), 92.dp, stringResource(R.string.fmt_percent, Math.round(x.onTime * 100f / due)), stringResource(R.string.label_on_time))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Big(num(x.onTime), stringResource(R.string.fmt_out_of, stringResource(R.string.label_on_time_n, num(x.due))))
                Compare(r, (x.onTime - y.onTime).toLong())
                Legend(listOf(Gold to stringResource(R.string.label_late_n, num(x.late)), Danger to stringResource(R.string.label_missed_n, num(x.missed))))
            }
        }
        val describe: @Composable (LocalDate) -> String = { d ->
            val day = r.day(d); val c = day?.let { r.countsFor(it, p) }
            val n = date(d, R.string.date_day)
            when {
                c == null || c.due == 0 -> stringResource(R.string.chart_none, n)
                c.onTime > 0 -> stringResource(R.string.fmt_pair, n, stringResource(R.string.status_on_time))
                c.late > 0 -> stringResource(R.string.fmt_pair, n, stringResource(R.string.status_late))
                else -> stringResource(R.string.fmt_pair, n, stringResource(R.string.status_missed))
            }
        }
        val byDay = remember(r) { r.days.associateBy { it.date } }
        val cell: (LocalDate) -> Color = { d ->
            val c = byDay[d]?.let { r.countsFor(it, p) }
            when { c == null || c.due == 0 -> heat(null); c.onTime > 0 -> AccentGreen.copy(alpha = 0.8f); c.late > 0 -> Gold.copy(alpha = 0.8f); else -> Danger.copy(alpha = 0.7f) }
        }
        when (r.range) {
            HistoryRange.MONTH -> MonthCalendar(r.span.start, r.span.end, r.today, cell, describe, onEdit)
            HistoryRange.YEAR -> {
                Bars(bucketBars(r) { it.totals.prayer(p).segments() })
                YearGrid(r.span.start, r.span.end, r.today, cell, describe, onEdit)
            }
            HistoryRange.ALL -> {
                Sub(stringResource(if (r.byYearBuckets) R.string.all_time_by_year else R.string.all_time_by_month))
                Bars(bucketBars(r) { it.totals.prayer(p).segments() })
            }
            else -> Bars(bucketBars(r, onEdit) { it.totals.prayer(p).segments() }, max = 1, height = 70.dp)
        }
    }
    HCard {
        Sub(stringResource(R.string.sub_weekday))
        Bars(r.weekdayOnTime(p).map { (wd, v) -> Bar(weekday(wd), weekday(wd, java.time.format.TextStyle.FULL), listOf((v ?: 0).toLong() to p.tint()), v != null) }, max = 100, showValues = true, height = 80.dp)
    }
    HCard {
        Sub(stringResource(R.string.sub_related))
        (r.sunnahItems + r.otherItems).filter { InsightsEngine.sunnahPrayer[it.id] == p }.forEach { i ->
            val n = r.totals.item(i.id).days
            ItemRow(AccentGreen, stringResource(R.string.drill_related_sunnah, i.displayName), null, stringResource(R.string.days_of, num(n), num(r.totals.days)),
                delta = if (r.comparable) (n - r.previous.item(i.id).days).toLong() else null, onClick = { onPick("i:${i.id}") })
        }
        val qp = QadaPrayer.of(p.name)
        if (qp != null) {
            val n = r.totals.qada[qp] ?: 0
            ItemRow(Gold, stringResource(R.string.drill_related_qada, name), null, num(n), delta = if (r.comparable) (n - (r.previous.qada[qp] ?: 0)).toLong() else null, onClick = { onPick("qada") })
        }
        Button(onClick = { a.coach(CoachAction.IQAMAH_ALARM) }, colors = ButtonDefaults.buttonColors(containerColor = AccentGreen, contentColor = Color.Black)) {
            Icon(Icons.Outlined.NotificationsActive, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.drill_alarm, name))
        }
    }
}

@Composable private fun ItemDetail(r: HistoryReport, i: NaflItem, color: Color, a: HistoryActions, onPick: (String) -> Unit) {
    val counter = i.isCounter
    val total: (HistoryTotals) -> Long = { if (counter) it.item(i.id).count else it.item(i.id).days.toLong() }
    val perDay: (HistoryDay) -> Long = { (it.items[i.id] ?: 0).toLong() }
    SimpleDetail(r, i.id, color, a, stringResource(if (counter) R.string.unit_counts else R.string.drill_active_days), total, perDay, { (it.items[i.id] ?: 0) > 0 }) {
        if (counter) Note(if (i.dailyTarget > 0) stringResource(R.string.drill_target, num(i.dailyTarget)) else stringResource(R.string.drill_free))
        if (i.rakaat > 0) Note(stringResource(R.string.rakaat_n, num(r.totals.item(i.id).days * i.rakaat)))
        InsightsEngine.sunnahPrayer[i.id]?.let { p ->
            val c = r.totals.prayer(p)
            ItemRow(p.tint(), stringResource(R.string.drill_related_fard, stringResource(p.nameRes())), null, stringResource(R.string.fmt_of_short, num(c.prayed), num(c.due)), onClick = { onPick("p:${p.name}") })
        }
        Link(stringResource(R.string.log_nafl)) { a.coach(CoachAction.NAFL) }
    }
}

@Composable private fun SimpleDetail(
    r: HistoryReport, id: String, color: Color, a: HistoryActions, unit: String,
    total: (HistoryTotals) -> Long, perDay: (HistoryDay) -> Long, active: (HistoryDay) -> Boolean,
    daily: (@Composable (HistoryDay) -> String)? = null,
    bucket: (@Composable (HistoryBucket) -> String)? = null,
    footer: @Composable ColumnScope.() -> Unit,
) {
    val streak by produceState<Int?>(null, id, r.today, r.totals) { value = a.itemStreak(id, r.today) }
    val activeDays = if (r.range == HistoryRange.ALL) r.totals.item(id).days else r.days.count(active)
    HCard {
        Column { Big(num(total(r.totals)), unit); Compare(r, total(r.totals) - total(r.previous)) }
        Note(stringResource(R.string.fmt_dot, days(activeDays), stringResource(R.string.drill_rate, activeDays * 100 / r.totals.days.coerceAtLeast(1))))
        streak?.let { Note(stringResource(R.string.drill_streak, days(it))) }
        if (r.range == HistoryRange.MONTH) {
            val top = r.days.maxOfOrNull(perDay)?.coerceAtLeast(1) ?: 1
            MonthCalendar(r.span.start, r.span.end, r.today, { d ->
                val x = r.day(d)
                when { x == null -> heat(null); !active(x) -> heat(0f); else -> color.copy(alpha = 0.3f + 0.6f * (perDay(x).toFloat() / top)) }
            }, { d -> stringResource(R.string.chart_value, date(d, R.string.date_day), num(r.day(d)?.let(perDay) ?: 0)) }, a.openDay)
        } else {
            if (r.range == HistoryRange.ALL) Sub(stringResource(if (r.byYearBuckets) R.string.all_time_by_year else R.string.all_time_by_month))
            Bars(bucketBars(r, a.openDay) { listOf(total(it.totals) to color) }, showValues = r.range == HistoryRange.WEEK)
        }
        footer()
    }
    DailyList(r, a, bucket = { b -> bucket?.invoke(b) ?: num(total(b.totals)) }) { d -> daily?.invoke(d) ?: num(perDay(d)) }
}

@Composable private fun QadaDetail(r: HistoryReport, a: HistoryActions) {
    val prayers = QadaPrayer.entries.filter { it in QadaPrayer.fard || (r.totals.qada[it] ?: 0) > 0 }
    HCard {
        Column { Big(num(r.totals.qadaTotal), stringResource(R.string.qada_made_up)); Compare(r, (r.totals.qadaTotal - r.previous.qadaTotal).toLong()) }
        Bars(bucketBars(r, a.openDay) { b -> prayers.map { (b.totals.qada[it] ?: 0).toLong() to prayerColors.getValue(it) } }, showValues = r.range == HistoryRange.WEEK)
        prayers.forEach { p ->
            val n = r.totals.qada[p] ?: 0
            val line = r.qada?.lines?.firstOrNull { it.prayer == p }
            ItemRow(prayerColors.getValue(p), stringResource(p.nameRes()), line?.takeIf { it.owed > 0 }?.let { stringResource(R.string.fmt_of, num(it.done), num(it.owed)) },
                num(n), delta = if (r.comparable) (n - (r.previous.qada[p] ?: 0)).toLong() else null,
                extra = line?.takeIf { it.owed > 0 }?.let { l -> { Stack(listOf(l.pct to prayerColors.getValue(p))) } })
        }
        r.qada?.goal?.takeIf { it > 0 }?.let { Note(stringResource(R.string.qada_goal, it)) }
        Note(stringResource(R.string.qada_separate))
        Link(stringResource(R.string.log_qada)) { a.coach(CoachAction.QADA) }
    }
    DailyList(r, a, bucket = { num(it.totals.qadaTotal) }) { num(it.qadaTotal) }
}

@Composable private fun DailyList(r: HistoryReport, a: HistoryActions, bucket: @Composable (HistoryBucket) -> String = { num(it.totals.fard.prayed) }, value: @Composable (HistoryDay) -> String) {
    var open by rememberSaveable { mutableStateOf(false) }
    HCard {
        Sub(stringResource(if (r.range != HistoryRange.ALL) R.string.sub_daily else if (r.byYearBuckets) R.string.all_time_by_year else R.string.all_time_by_month))
        TextButton(onClick = { open = !open }) {
            val label = when {
                r.range == HistoryRange.ALL && open -> R.string.all_time_hide_list
                r.range == HistoryRange.ALL && r.byYearBuckets -> R.string.all_time_show_years
                r.range == HistoryRange.ALL -> R.string.all_time_show_months
                open -> R.string.drill_hide_daily
                else -> R.string.drill_show_daily
            }
            Text(stringResource(label))
        }
        if (open && r.range == HistoryRange.ALL) r.buckets.asReversed().forEach { b ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text(bucketName(r, b), Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                Text(bucket(b), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
            }
        } else if (open) r.days.asReversed().forEach { d ->
            Row(Modifier.fillMaxWidth().clickable { a.openDay(d.date) }.padding(vertical = 4.dp)) {
                Text(date(d.date, R.string.date_day_long), Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                Text(value(d), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable private fun HafeziDetailNote(r: com.kamalahmed.prayerapp.history.HistoryReport) {
    val hafezi = com.kamalahmed.prayerapp.hafezi.LocalHafeziDays.current
    val dates = r.days.map { it.date.toString() }.toSet()
    val n = hafezi.count { d ->
        if (r.range == HistoryRange.ALL) com.kamalahmed.prayerapp.history.HistoryBuilder.parse(d)?.let { it in r.span } == true
        else d in dates
    }
    if (n > 0) com.kamalahmed.prayerapp.hafezi.HafeziSourceLabel(stringResource(R.string.hafezi_from_days, num(n)))
}

@Composable internal fun StreakDetail(r: HistoryReport, onBack: () -> Unit) {
    CompositionLocalProvider(LocalDetailPeriod provides spanTitle(r)) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.clickable(role = Role.Button, onClick = onBack).heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), tint = AccentGreen)
            Spacer(Modifier.width(10.dp))
            Column {
                Text(stringResource(R.string.streak_history), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(spanTitle(r), color = TextSecondary, fontSize = 12.sp)
            }
        }
        HCard {
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Mini(num(r.streaks.current), stringResource(R.string.streak_current), Modifier.weight(1f).fillMaxHeight(), Gold)
                Mini(num(r.streaks.best), stringResource(R.string.streak_best), Modifier.weight(1f).fillMaxHeight(), Gold)
                Mini(num(r.totals.fullDays), stringResource(R.string.streak_full), Modifier.weight(1f).fillMaxHeight(), AccentGreen)
            }
            val all = r.streaks.runs
            if (all.isEmpty()) Note(stringResource(R.string.streak_none))
            all.take(40).forEach { run ->
                val span = if (run.start == run.end) date(run.start, R.string.date_short_year)
                    else stringResource(R.string.fmt_range, date(run.start, R.string.date_short), date(run.end, R.string.date_short_year))
                Text(stringResource(R.string.streak_run, days(run.days), span), style = MaterialTheme.typography.bodySmall)
            }
            if (all.size > 40) Note(stringResource(R.string.streak_more, 40, all.size))
        }
        Spacer(Modifier.height(24.dp))
    }
    }
}
