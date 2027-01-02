package com.kamalahmed.prayerapp.ui.nafl

import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.R

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kamalahmed.prayerapp.nafl.*
import com.kamalahmed.prayerapp.core.safety.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import javax.inject.Inject

data class TasbihUi(val items: List<NaflItem>,val item: NaflItem?,val count: Int,val session: Int,val day: LocalDate,val undoAmount: Int = 1,val quickAdds: List<Int> = TasbihBulk.DEFAULT_QUICK)
@HiltViewModel
class TasbihViewModel @Inject constructor(private val repo: NaflRepository, savedState: androidx.lifecycle.SavedStateHandle, @dagger.hilt.android.qualifiers.ApplicationContext private val repoContext: android.content.Context) : ViewModel() {
    private val saved = savedState
    private val selected = saved.getStateFlow("counterId","istighfar")
    private val ledger = CounterSession()
    private val revision = MutableStateFlow(0)
    private val lock = Mutex()
    private val quickStore = TasbihQuickAddStore(repoContext)
    private val dates = flow { while (true) { emit(LocalDate.now()); delay(1000) } }.distinctUntilChanged()
    private val choice = combine(selected,dates,revision) { id,date,_ -> id to date }
    private val _feedback = MutableSharedFlow<Boolean>(extraBufferCapacity = 64)
    val feedback = _feedback.asSharedFlow()
    val state = combine(repo.items,repo.logs,choice,quickStore.values) { items,logs,(id,date),quick ->
        val counters = items.filter { it.isCounter && it.enabled }
        val item = counters.firstOrNull { it.id == id } ?: counters.firstOrNull()
        TasbihUi(counters,item,logs.firstOrNull { it.date == date.toString() && it.itemId == item?.id }?.count ?: 0,
            item?.let { ledger.count(date.toString(),it.id) } ?: 0,date,
            item?.let { ledger.undoAmount(date.toString(),it.id) } ?: 1,quick)
    }.catch { e ->
        if (e is CancellationException) throw e
        CrashLog.nonFatal("Tasbih","read counters",e)
        AppErrors.report(L.s(R.string.tasbih_could_not_load_counters_reopen))
        emit(TasbihUi(emptyList(),null,0,0,LocalDate.now()))
    }.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),null)
    init { viewModelScope.launch(safeHandler("Tasbih")) { repo.ensureDefaults() } }
    fun select(id: String?) { if (!id.isNullOrBlank()) saved["counterId"] = id }
    fun change(delta: Int, reset: Boolean = false) {
        if (reset) apply(null, reset = true) else if (delta > 0) apply(1) else undo()
    }

    /** Adds several counts at once. Amounts outside 1..10,000 are ignored. */
    fun add(amount: Int) { if (amount in 1..TasbihBulk.MAX_ADD) apply(amount) }

    /** Reverses the latest increase of this session in one step, or removes 1 when there is none. */
    fun undo() {
        val id = state.value?.item?.id ?: return
        apply(-ledger.undoAmount(LocalDate.now().toString(), id), undo = true)
    }

    fun saveQuickAdds(values: List<Int>) = viewModelScope.launch(safeHandler("Tasbih")) {
        try { quickStore.save(values) } catch (e: CancellationException) { throw e }
        catch (e: Exception) { CrashLog.nonFatal("Tasbih", "Quick-add settings save failed", e); AppErrors.report(L.s(R.string.tasbih_quick_save_failed)) }
    }

    private fun apply(delta: Int?, reset: Boolean = false, undo: Boolean = false) {
        val id = state.value?.item?.id ?: return
        viewModelScope.launch(safeHandler("Tasbih")) {
            lock.withLock {
                val date = LocalDate.now()
                val day = date.toString()
                val amount = if (reset) -ledger.count(day,id) else delta ?: 0
                if (amount == 0) return@withLock
                val result = repo.adjustCounter(id,amount,date)
                if (reset) ledger.clear(day,id) else {
                    ledger.record(day,id,result.after - result.before)
                    if (undo) ledger.popStep(day,id)
                }
                revision.value += 1
                if (result.after > result.before) _feedback.emit(result.targetReached)
            }
        }
    }
}
