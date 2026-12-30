package com.kamalahmed.prayerapp.ui.times

import com.kamalahmed.prayerapp.R

import com.kamalahmed.prayerapp.core.i18n.L

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kamalahmed.prayerapp.core.hijri.HijriCalendar
import com.kamalahmed.prayerapp.core.model.Prayer
import com.kamalahmed.prayerapp.core.model.TimeFormat
import com.kamalahmed.prayerapp.ui.common.CardGroup
import com.kamalahmed.prayerapp.ui.common.FittedLabel
import com.kamalahmed.prayerapp.ui.common.ListRow
import com.kamalahmed.prayerapp.ui.common.RowDivider
import com.kamalahmed.prayerapp.ui.common.SubScreen
import com.kamalahmed.prayerapp.ui.theme.CardHigh
import com.kamalahmed.prayerapp.ui.theme.Gold
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

@Composable
fun MonthlyCalendarScreen(onBack: () -> Unit, vm: TimesViewModel = hiltViewModel()) {
    val st by vm.state.collectAsStateWithLifecycle()
    val month by vm.month.collectAsStateWithLifecycle()
    val s = st ?: return
    val today = LocalDate.now()
    SubScreen(L.s(R.string.calendar_monthly_calendar), onBack) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { vm.month.value = month.minusMonths(1) }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, L.s(R.string.calendar_previous_month)) }
            Text(
                month.format(L.formatter("MMMM yyyy")),
                color = Gold, fontSize = 20.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
            )
            IconButton(onClick = { vm.month.value = month.plusMonths(1) }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, L.s(R.string.calendar_next_month)) }
        }
        val cols = listOf(L.s(R.string.range_day)) + Prayer.entries.map { it.abbr }
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
            cols.forEachIndexed { i, c ->
                if (L.isBangla && i > 0) FittedLabel(Prayer.entries[i - 1].displayName, c, MaterialTheme.typography.labelMedium, Modifier.weight(1f), color = MaterialTheme.colorScheme.primary)
                else Text(c, Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
            }
        }
        LazyColumn {
            items((1..month.lengthOfMonth()).toList()) { d ->
                val date = month.atDay(d)
                val day = s.schedule.day(date)
                val h = HijriCalendar.of(date, s.settings.hijriAdjust)
                val isToday = date == today
                Row(
                    Modifier.fillMaxWidth()
                        .then(if (isToday) Modifier.background(CardHigh) else Modifier)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(L.digits("$d"), fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal)
                        Text(L.digits("${h.day}/${h.month}"), style = MaterialTheme.typography.labelMedium, color = Gold)
                    }
                    Prayer.entries.forEach { p ->
                        Text(
                            TimeFormat.time(day[p], s.settings.use24h, showAmPm = false),
                            Modifier.weight(1f), fontSize = 13.sp, textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HolidaysScreen(onBack: () -> Unit, vm: TimesViewModel = hiltViewModel()) {
    val st by vm.state.collectAsStateWithLifecycle()
    val s = st ?: return
    val today = LocalDate.now()
    SubScreen(L.s(R.string.calendar_islamic_holidays), onBack) {
        Text(
            if (s.settings.hijriAdjust != 0) L.s(R.string.holidays_note_adjusted, L.n(s.settings.hijriAdjust)) else L.s(R.string.holidays_note),
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            item {
                CardGroup {
                    s.holidays.forEachIndexed { i, h ->
                        val days = ChronoUnit.DAYS.between(today, h.date)
                        ListRow(
                            h.holiday.name,
                            subtitle = "${h.date.format(L.formatter("EEE, d MMM yyyy"))} · ${L.n(h.hijri.day)} ${h.hijri.monthName} ${L.n(h.hijri.year)}",
                        ) {
                            Text(if (days == 0L) L.s(R.string.history_today) else L.s(R.string.calendar_in_d, L.arg(days)), color = Gold)
                        }
                        if (i < s.holidays.lastIndex) RowDivider()
                    }
                }
            }
        }
    }
}
