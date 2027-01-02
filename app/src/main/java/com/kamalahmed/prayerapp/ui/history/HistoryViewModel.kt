package com.kamalahmed.prayerapp.ui.history

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kamalahmed.prayerapp.core.model.Prayer
import com.kamalahmed.prayerapp.core.safety.CrashLog
import com.kamalahmed.prayerapp.core.safety.safeHandler
import com.kamalahmed.prayerapp.data.prayer.PrayerRepository
import com.kamalahmed.prayerapp.data.settings.AppSettings
import com.kamalahmed.prayerapp.data.settings.SettingsRepository
import com.kamalahmed.prayerapp.history.HistoryBuilder
import com.kamalahmed.prayerapp.history.HistoryRange
import com.kamalahmed.prayerapp.history.HistoryRanges
import com.kamalahmed.prayerapp.history.HistoryReport
import com.kamalahmed.prayerapp.history.HistoryRepository
import com.kamalahmed.prayerapp.history.HistoryRequest
import com.kamalahmed.prayerapp.insights.InsightsPrefs
import com.kamalahmed.prayerapp.insights.InsightsReport
import com.kamalahmed.prayerapp.nafl.NaflRepository
import com.kamalahmed.prayerapp.summary.SummaryKind
import com.kamalahmed.prayerapp.tracker.PrayerStatus
import com.kamalahmed.prayerapp.tracker.TrackerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZonedDateTime
import javax.inject.Inject

data class HistoryUi(val report: HistoryReport, val settings: AppSettings)
data class CoachUi(val report: InsightsReport?, val hidden: Boolean)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repo: HistoryRepository,
    prayers: PrayerRepository,
    private val settings: SettingsRepository,
    private val tracker: TrackerRepository,
    private val prefs: InsightsPrefs,
    private val nafl: NaflRepository,
    private val saved: SavedStateHandle,
) : ViewModel() {
    /** "RANGE|date" in one value so a change is applied in a single step. */
    private val selection = saved.getStateFlow(KEY, HistoryRange.DAY.name + "|")
    private fun select(r: HistoryRange, a: LocalDate?) { saved[KEY] = r.name + "|" + (a?.toString() ?: "") }
    private val reload = MutableStateFlow(0)
    val failed = MutableStateFlow(false)

    private val clock = flow { while (true) { emit(ZonedDateTime.now()); delay(30_000) } }
    /** Only re-query when the day or the set of due prayers changes. */
    private val moment = combine(prayers.schedule, clock) { sched, now ->
        val local = now.withZoneSameInstant(sched.zone)
        local.toLocalDate() to sched.passedToday(local)
    }.distinctUntilChanged()

    init { viewModelScope.launch(safeHandler("History")) { nafl.ensureDefaults() } }

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<HistoryUi?> = reload.flatMapLatest {
        failed.value = false
        val report = combine(repo.changes, moment, selection) { _, (today, passed), sel ->
            val rr = HistoryRange.entries.firstOrNull { it.name == sel.substringBefore('|') } ?: HistoryRange.DAY
            repo.report(rr, (HistoryBuilder.parse(sel.substringAfter('|')) ?: today).coerceAtMost(today), today, passed)
        }
        combine(report, settings.settings) { r, s -> HistoryUi(r, s) as HistoryUi? }.catch { e ->
            if (e is CancellationException) throw e
            CrashLog.nonFatal("History", "Read failed", e)
            failed.value = true
            emit(null)
        }
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val coach: StateFlow<CoachUi?> = combine(repo.changes, moment, prefs.coach) { _, (today, passed), c ->
        if (c.hidden) CoachUi(null, true)
        else CoachUi(repo.insights(today, passed, System.currentTimeMillis(), c.muted(today)), false) as CoachUi?
    }.catch { e ->
        if (e is CancellationException) throw e
        CrashLog.nonFatal("History", "Coach failed", e)
        emit(null)
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun retry() { reload.value += 1 }

    fun open(request: HistoryRequest) {
        select(request.range, request.anchor)
    }

    /** Switching range keeps the date being looked at. */
    fun range(r: HistoryRange) {
        val cur = state.value?.report
        select(r, cur?.let { if (it.today in it.span) null else it.span.start })
    }

    fun shift(by: Long) {
        val cur = state.value?.report ?: return
        if (cur.range == HistoryRange.ALL) return
        val next = HistoryRanges.shift(cur.range, cur.span.start, by)
        select(cur.range, if (next.isAfter(cur.today)) null else next)
    }

    fun today() { state.value?.report?.let { select(it.range, null) } }

    fun set(date: LocalDate, p: Prayer, status: PrayerStatus?) = viewModelScope.launch(safeHandler("History")) {
        val today = state.value?.report?.today ?: LocalDate.now()
        if (!date.isAfter(today)) tracker.set(date, p, status)
    }

    /**
     * Marks a Sunnah or Nafl checkbox item done or not done on [date], through the same save path as the Prayers logger.
     * Quran pages and minutes are kept. Returns the previous row so the change can be undone, or null on failure.
     */
    suspend fun toggleItem(date: LocalDate, item: com.kamalahmed.prayerapp.nafl.NaflItem): DayItemChange? = try {
        if (date.isAfter(LocalDate.now()) || item.isCounter) null
        else {
            val old = nafl.logOn(date, item.id)
            val done = (old?.count ?: 0) > 0
            nafl.saveLog(date, item.id, if (done) 0 else 1, old?.pages ?: 0, old?.minutes ?: 0)
            DayItemChange(date, item, old, !done)
        }
    } catch (e: CancellationException) { throw e } catch (e: Exception) { CrashLog.nonFatal("History", "Day item toggle", e); null }

    /** Restores the row exactly as it was before [change], including Quran pages, minutes and their sources. */
    suspend fun undoItem(change: DayItemChange): Boolean = try { nafl.restoreLog(change.date, change.item.id, change.before); true }
        catch (e: CancellationException) { throw e } catch (e: Exception) { CrashLog.nonFatal("History", "Day item undo", e); false }

    fun cycle(date: LocalDate, p: Prayer) = viewModelScope.launch(safeHandler("History")) { tracker.cycle(date, p) }

    suspend fun itemStreak(id: String, today: LocalDate): Int? = try { repo.itemStreak(id, today) }
        catch (e: CancellationException) { throw e } catch (e: Exception) { CrashLog.nonFatal("History", "item streak", e); null }

    fun hideCoach(hidden: Boolean) = prefs.setHidden(hidden)
    fun notHelpful(ids: List<String>) = prefs.mute(ids)

    fun notify(kind: SummaryKind, enabled: Boolean) = viewModelScope.launch(safeHandler("Summary settings")) {
        settings.update { if (kind == SummaryKind.DAY) it.copy(summaryDaily = enabled) else it.copy(summaryWeekly = enabled) }
    }
    fun time(kind: SummaryKind, minute: Int) = viewModelScope.launch(safeHandler("Summary time")) {
        settings.update { if (kind == SummaryKind.DAY) it.copy(summaryDailyMinute = minute.coerceIn(0, 1439)) else it.copy(summaryWeeklyMinute = minute.coerceIn(0, 1439)) }
    }

    private companion object { const val KEY = "historySelection" }
}

/** A Day-view mark that can be undone. [before] is the stored row before the change, or null if there was none. */
data class DayItemChange(val date: LocalDate, val item: com.kamalahmed.prayerapp.nafl.NaflItem, val before: com.kamalahmed.prayerapp.nafl.NaflLog?, val done: Boolean)
