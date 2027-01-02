package com.kamalahmed.prayerapp.phase30

import android.app.Application
import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.kamalahmed.prayerapp.data.settings.SettingsRepository
import com.kamalahmed.prayerapp.nafl.*
import com.kamalahmed.prayerapp.tracker.TrackerDatabase
import com.kamalahmed.prayerapp.ui.history.HistoryViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class) @Config(sdk = [34], application = Application::class)
class HistoryDayLogTest {
    private lateinit var db: TrackerDatabase
    private lateinit var nafl: NaflRepository
    private lateinit var vm: HistoryViewModel
    private val ctx: Context get() = ApplicationProvider.getApplicationContext()

    @Before fun open() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        db = Room.inMemoryDatabaseBuilder(ctx, TrackerDatabase::class.java).allowMainThreadQueries().build()
        nafl = NaflRepository(db.nafl())
        runBlocking { db.nafl().insertDefaults(NaflDefaults.items) }
        val prayers = com.kamalahmed.prayerapp.data.prayer.PrayerRepository(SettingsRepository(ctx))
        vm = HistoryViewModel(
            com.kamalahmed.prayerapp.history.HistoryRepository(db, ctx),
            prayers, SettingsRepository(ctx),
            com.kamalahmed.prayerapp.tracker.TrackerRepository(db.dao(), prayers),
            com.kamalahmed.prayerapp.insights.InsightsPrefs(ctx),
            nafl, SavedStateHandle(),
        )
    }

    @After fun close() { db.close(); Dispatchers.resetMain() }

    private suspend fun item(id: String) = db.nafl().item(id)!!
    private suspend fun count(d: LocalDate, id: String) = db.nafl().log(d.toString(), id)?.count ?: 0

    @Test fun dayRowMarksAndUnmarksSunnahOnPastDaysAndUndoRestores() = runBlocking {
        val past = LocalDate.now().minusDays(3)
        val fajr = item("fajr_before")
        val marked = vm.toggleItem(past, fajr)!!
        assertTrue(marked.done)
        assertEquals(1, count(past, "fajr_before"))
        assertTrue(vm.undoItem(marked))
        assertEquals(0, count(past, "fajr_before"))
        assertNull(nafl.logOn(past, "fajr_before"))

        vm.toggleItem(past, fajr)
        val unmarked = vm.toggleItem(past, fajr)!!
        assertFalse(unmarked.done)
        assertEquals(0, count(past, "fajr_before"))
        vm.undoItem(unmarked)
        assertEquals(1, count(past, "fajr_before"))
    }

    @Test fun futureDaysAndCountersAreNotChangedFromHistoryRows() = runBlocking {
        val fajr = item("fajr_before")
        assertNull(vm.toggleItem(LocalDate.now().plusDays(1), fajr))
        assertEquals(0, count(LocalDate.now().plusDays(1), "fajr_before"))
        val counter = (NaflDefaults.items.first { it.isCounter })
        nafl.adjustCounter(counter.id, 12, LocalDate.now())
        assertNull(vm.toggleItem(LocalDate.now(), item(counter.id)))
        assertEquals(12, count(LocalDate.now(), counter.id))
    }

    @Test fun undoKeepsQuranPagesMinutesAndSources() = runBlocking {
        val day = LocalDate.now().minusDays(1)
        nafl.saveLog(day, "quran", 1, pages = 7, minutes = 15)
        val before = nafl.logOn(day, "quran")!!
        val change = vm.toggleItem(day, item("quran"))!!
        assertFalse(change.done)
        vm.undoItem(change)
        assertEquals(before, nafl.logOn(day, "quran"))
    }
}
