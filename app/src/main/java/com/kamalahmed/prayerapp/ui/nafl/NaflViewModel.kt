package com.kamalahmed.prayerapp.ui.nafl

import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.R

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kamalahmed.prayerapp.core.safety.AppErrors
import com.kamalahmed.prayerapp.core.safety.CrashLog
import com.kamalahmed.prayerapp.core.safety.safeHandler
import com.kamalahmed.prayerapp.nafl.*
import com.kamalahmed.prayerapp.tracker.Stats
import com.kamalahmed.prayerapp.tracker.StatsPeriod
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import javax.inject.Inject

data class NaflUi(val items: List<NaflItem>, val logs: List<NaflLog>, val reminders: List<QuranReminder>,
    val period: StatsPeriod, val anchor: LocalDate, val day: LocalDate, val today: LocalDate, val report: NaflReport)

@HiltViewModel
class NaflViewModel @Inject constructor(private val repo: NaflRepository, private val scheduler: QuranReminders) : ViewModel() {
    private val selectedDay = MutableStateFlow<LocalDate?>(null)
    private val edits = Mutex()
    private val today = flow { while (true) { emit(LocalDate.now()); delay(30_000) } }.distinctUntilChanged()
    private val dates = combine(today, selectedDay) { t, d -> t to (d ?: t).coerceAtMost(t) }
    private val reload = MutableStateFlow(0)
    private val failed = MutableStateFlow(false)
    val loadFailed: StateFlow<Boolean> = failed.asStateFlow()
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val state: StateFlow<NaflUi?> = reload.flatMapLatest {
        failed.value = false
        // Logging only needs the month around the chosen day.
        dates.flatMapLatest { (t, d) ->
            val (from, to) = Stats.range(StatsPeriod.MONTH, d)
            combine(repo.items, repo.logsIn(from, to), repo.reminders, repo.firstDay(t)) { i, l, r, first ->
                val f = first?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
                NaflUi(i, l, r, StatsPeriod.MONTH, d, d, t, NaflStats.report(i, l, StatsPeriod.MONTH, d, t, f)) as NaflUi?
            }
        }.catch { e ->
            if (e is kotlinx.coroutines.CancellationException) throw e
            CrashLog.nonFatal("NaflViewModel", "Could not load Nafl tracker", e)
            failed.value = true
            AppErrors.report(L.s(R.string.nafl_could_not_load_your_nafl))
            emit(null)
        }
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    fun retry() = io { repo.ensureDefaults(); reload.value += 1 }
    init { io { repo.ensureDefaults() } }
    private fun io(block: suspend () -> Unit) = viewModelScope.launch(safeHandler("NaflViewModel")) {
        try { edits.withLock { block() } }
        catch (e: IllegalArgumentException) { AppErrors.report(e.message ?: L.s(R.string.nafl_please_check_the_entered_value)) }
    }
    fun day(d: LocalDate) { selectedDay.value = d.coerceAtMost(LocalDate.now()) }
    fun log(item: NaflItem, count: Int, pages: Int, minutes: Int) {
        val date = state.value?.day ?: LocalDate.now()
        io { repo.saveLog(date, item.id, count, pages, minutes) }
    }
    fun item(item: NaflItem) = io { repo.saveItem(item) }
    fun addTyped(name: String, type: String, target: Int) = io { repo.addItem(name,type,target) }
    fun add(name: String) = io { repo.addItem(name) }
    fun reminder(r: QuranReminder) = io { repo.saveReminder(r); scheduler.reschedule() }
    fun removeReminder(id: Long) = io { scheduler.remove(id) }
}
