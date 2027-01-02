package com.kamalahmed.prayerapp.phase30

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.kamalahmed.prayerapp.nafl.*
import com.kamalahmed.prayerapp.tracker.TrackerDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class) @Config(sdk = [34], application = Application::class)
class TasbihBulkTest {
    private lateinit var db: TrackerDatabase
    private val ctx: Context get() = ApplicationProvider.getApplicationContext()

    @Before fun open() {
        db = Room.inMemoryDatabaseBuilder(ctx, com.kamalahmed.prayerapp.tracker.TrackerDatabase::class.java).allowMainThreadQueries().build()
    }
    @After fun close() = db.close()

    @Test fun amountsAcceptLatinAndBanglaDigitsWithinBounds() {
        assertEquals(25, TasbihBulk.parseAmount("25"))
        assertEquals(25, TasbihBulk.parseAmount("২৫"))
        assertEquals(10000, TasbihBulk.parseAmount("10000"))
        assertEquals(33, TasbihBulk.parseAmount(" ৩৩ "))
        listOf("", "0", "০", "-5", "1.5", "abc", "10001", "১০০০১", "12a").forEach { assertNull(it, TasbihBulk.parseAmount(it)) }
    }

    @Test fun quickAddSettingsFallBackTo33AndStayWithinThreeValues() {
        assertEquals(listOf(33), TasbihBulk.decodeQuick(null))
        assertEquals(listOf(33), TasbihBulk.decodeQuick(""))
        assertEquals(listOf(33), TasbihBulk.decodeQuick("0,-4,x"))
        assertEquals(listOf(10, 33, 100), TasbihBulk.decodeQuick("10,33,100,34"))
        assertEquals(listOf(33, 100), TasbihBulk.decodeQuick("33,33,100"))
        assertEquals("33,100,34", TasbihBulk.encodeQuick(listOf(33, 100, 34, 10)))
    }

    @Test fun undoReversesTheLatestIncreaseIncludingABulkAdd() {
        val ledger = CounterSession()
        val day = "2027-01-02"
        assertEquals(1, ledger.undoAmount(day, "subhanallah"))
        ledger.record(day, "subhanallah", 1)
        ledger.record(day, "subhanallah", 33)
        assertEquals(34, ledger.count(day, "subhanallah"))
        assertEquals(33, ledger.undoAmount(day, "subhanallah"))
        ledger.record(day, "subhanallah", -33); ledger.popStep(day, "subhanallah")
        assertEquals(1, ledger.count(day, "subhanallah"))
        assertEquals(1, ledger.undoAmount(day, "subhanallah"))
        ledger.record(day, "subhanallah", -1); ledger.popStep(day, "subhanallah")
        assertEquals(0, ledger.count(day, "subhanallah"))
        assertEquals(1, ledger.undoAmount(day, "subhanallah"))
        ledger.record(day, "subhanallah", 25)
        ledger.clear(day, "subhanallah")
        assertEquals(1, ledger.undoAmount(day, "subhanallah"))
        assertEquals(1, ledger.undoAmount(day, "alhamdulillah"))
    }

    @Test fun bulkAddUpdatesDailyTotalAndCyclesWithCarryOver() = runBlocking {
        db.nafl().insertDefaults(NaflDefaults.items)
        val repo = NaflRepository(db.nafl())
        val day = LocalDate.now()
        repo.adjustCounter("subhanallah", 20, day)
        val added = repo.adjustCounter("subhanallah", 25, day)
        assertEquals(45, added.after)
        val progress = CounterProgress.of(added.after, 33)
        assertEquals(1, progress.laps)
        assertEquals(12f / 33f, progress.fraction, 0.0001f)
        val undone = repo.adjustCounter("subhanallah", -25, day)
        assertEquals(20, undone.after)
        assertEquals(0, CounterProgress.of(undone.after, 33).laps)
    }

    @Test fun quickAddButtonsAreSharedStoredAndIncludedInSettingsBackup() = runBlocking {
        val store = TasbihQuickAddStore(ctx)
        assertEquals(listOf(33), store.values.first())
        store.save(listOf(33, 100))
        assertEquals(listOf(33, 100), TasbihQuickAddStore(ctx).values.first())
        val settings = com.kamalahmed.prayerapp.data.settings.SettingsRepository(ctx)
        val exported = settings.backupExport()
        assertTrue(exported.toString().contains("tasbih_quick_add"))
        store.save(listOf(10))
        settings.backupRestore(exported, false)
        assertEquals(listOf(33, 100), store.values.first())
        // Changing other settings keeps the quick-add buttons.
        settings.update { it }
        assertEquals(listOf(33, 100), store.values.first())
    }
}
