package com.kamalahmed.prayerapp.ui.streaks

import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.R

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kamalahmed.prayerapp.core.model.Prayer
import com.kamalahmed.prayerapp.data.prayer.PrayerRepository
import com.kamalahmed.prayerapp.tracker.PrayerStatus
import com.kamalahmed.prayerapp.tracker.StreakCalculator
import com.kamalahmed.prayerapp.tracker.StreakStats
import com.kamalahmed.prayerapp.tracker.TrackerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZonedDateTime
import com.kamalahmed.prayerapp.core.safety.reportErrors
import javax.inject.Inject

data class StreaksUi(
    val today: LocalDate,
    val todayStatus: Map<Prayer, PrayerStatus>,
    val passed: List<Prayer>,
    val stats: StreakStats,
)

@HiltViewModel
class StreaksViewModel @Inject constructor(
    private val tracker: TrackerRepository,
    prayers: PrayerRepository,
) : ViewModel() {

    val state: StateFlow<StreaksUi?> = combine(tracker.all, prayers.schedule) { data, sched ->
        val now = ZonedDateTime.now(sched.zone)
        val today = now.toLocalDate()
        val passed = sched.passedToday(now)
        StreaksUi(today, data[today].orEmpty(), passed, StreakCalculator.compute(data, today, passed))
    }.reportErrors("StreaksViewModel", R.string.streaks_could_not_load_your_prayer).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun toggle(p: Prayer) = viewModelScope.launch(com.kamalahmed.prayerapp.core.safety.safeHandler("StreaksViewModel")) { tracker.togglePrayed(state.value?.today ?: LocalDate.now(), p) }
    fun cycle(date: LocalDate, p: Prayer) = viewModelScope.launch(com.kamalahmed.prayerapp.core.safety.safeHandler("StreaksViewModel")) { tracker.cycle(date, p) }
}
