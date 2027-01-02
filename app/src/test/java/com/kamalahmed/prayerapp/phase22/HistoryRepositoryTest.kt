package com.kamalahmed.prayerapp.phase22

import android.app.Application
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.kamalahmed.prayerapp.core.model.Prayer
import com.kamalahmed.prayerapp.history.HistoryRange
import com.kamalahmed.prayerapp.history.HistoryRepository
import com.kamalahmed.prayerapp.nafl.NaflDefaults
import com.kamalahmed.prayerapp.nafl.NaflLog
import com.kamalahmed.prayerapp.qada.QadaConfig
import com.kamalahmed.prayerapp.qada.QadaDebt
import com.kamalahmed.prayerapp.qada.QadaEntry
import com.kamalahmed.prayerapp.qada.QadaPrayer
import com.kamalahmed.prayerapp.summary.SummarySource
import com.kamalahmed.prayerapp.tracker.*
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
class HistoryRepositoryTest {
    private lateinit var db: TrackerDatabase
    private val today = LocalDate.of(2026, 11, 11)

    @Before fun open() { db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), TrackerDatabase::class.java).allowMainThreadQueries().build() }
    @After fun close() = db.close()

    private suspend fun fullDay(d: LocalDate, s: PrayerStatus = PrayerStatus.ON_TIME) = Prayer.obligatory.forEach { db.dao().upsert(PrayerLog(d.toString(), it.name, s)) }

    @Test fun readsEveryKindOfWorshipAndLeavesDataUntouched() = runBlocking {
        db.nafl().insertDefaults(NaflDefaults.items)
        (1L..10L).forEach { fullDay(today.minusDays(it)) }
        db.nafl().saveLog(NaflLog(today.toString(), "istighfar", 33))
        db.nafl().saveLog(NaflLog(today.minusDays(1).toString(), "istighfar", 10))
        db.qada().upsertDebt(listOf(QadaDebt("FAJR", 100)))
        db.qada().upsertConfig(QadaConfig(setupDone = true))
        repeat(3) { db.qada().insert(QadaEntry(prayer = "FAJR", count = 2, date = today.toString())) }
        db.qada().insert(QadaEntry(prayer = "FAJR", count = 4, date = today.minusDays(200).toString()))
        val repo = HistoryRepository(db, ApplicationProvider.getApplicationContext())
        val r = repo.report(HistoryRange.DAY, today, today, listOf(Prayer.FAJR))
        assertEquals(10, r.streaks.current)
        assertEquals(50, r.streaks.inRow)
        assertEquals(today.minusDays(10), r.firstDay)
        assertEquals(33L, r.totals.dhikr); assertEquals(10L, r.previous.dhikr)
        assertEquals(6, r.totals.qada[QadaPrayer.FAJR])
        assertEquals(90, r.qada!!.remaining)
        assertEquals(2, repo.itemStreak("istighfar", today))
        val week = repo.report(HistoryRange.WEEK, today, today, Prayer.obligatory)
        assertEquals(10, week.totals.fard.prayed)
        assertEquals(5, db.openHelper.readableDatabase.version)
        assertEquals(50, db.dao().all().size); assertEquals(4, db.qada().entryCount())
    }

    @Test fun boundedReadsStillKnowWhenTrackingStarted() = runBlocking {
        fullDay(today.minusDays(100))
        val repo = HistoryRepository(db, ApplicationProvider.getApplicationContext())
        val r = repo.report(HistoryRange.WEEK, today.minusWeeks(1), today, emptyList())
        assertEquals(35, r.totals.fard.missed)
        val insights = repo.insights(today, Prayer.obligatory, System.currentTimeMillis(), emptySet())
        assertEquals(35, insights.fardWeek.due)
        val s = SummarySource(db).read(today.minusDays(6), today, today).report(today.minusDays(6), today, today, Prayer.obligatory)
        assertEquals(35, s.fard.due)
    }

    @Test fun malformedRowsDoNotBreakHistory() = runBlocking {
        db.dao().upsert(PrayerLog("broken", "FAJR", PrayerStatus.ON_TIME))
        db.nafl().saveLog(NaflLog("broken", "quran", 1))
        db.qada().insert(QadaEntry(prayer = "NOPE", count = 1, date = today.toString()))
        val r = HistoryRepository(db, ApplicationProvider.getApplicationContext()).report(HistoryRange.YEAR, today, today, emptyList())
        assertEquals(0, r.totals.qadaTotal)
        assertEquals(12, r.buckets.size)
    }
}
