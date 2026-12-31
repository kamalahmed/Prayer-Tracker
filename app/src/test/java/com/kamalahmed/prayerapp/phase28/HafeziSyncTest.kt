package com.kamalahmed.prayerapp.phase28

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.ProviderInfo
import android.content.pm.Signature
import android.database.Cursor
import android.database.MatrixCursor
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.kamalahmed.prayerapp.backup.BackupRepository
import com.kamalahmed.prayerapp.backup.RestoreMode
import com.kamalahmed.prayerapp.hafezi.*
import com.kamalahmed.prayerapp.nafl.NaflLog
import com.kamalahmed.prayerapp.nafl.NaflRepository
import com.kamalahmed.prayerapp.tracker.TrackerDatabase
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowContentResolver
import java.io.File
import java.security.MessageDigest
import java.time.LocalDate
import java.util.TimeZone

/** Fake Hafezi Quran provider implementing docs/HAFEZI_SYNC_CONTRACT.md. */
class FakeHafeziProvider : ContentProvider() {
    override fun onCreate() = true
    override fun query(uri: Uri, p: Array<String>?, s: String?, a: Array<String>?, o: String?): Cursor? {
        queries++
        if (securityError) throw SecurityException("caller not allowed")
        if (argumentError) throw IllegalArgumentException("bad range")
        return when (uri.path) {
            "/meta" -> MatrixCursor(arrayOf("schema_version", "sharing_enabled")).apply { addRow(arrayOf<Any>(schema, if (sharing) 1 else 0)) }
            "/days" -> {
                val qFrom = uri.getQueryParameter("from"); val qTo = uri.getQueryParameter("to")
                // Same validation as the real Hafezi provider.
                if ((qFrom == null) != (qTo == null)) throw IllegalArgumentException("from and to must be given together")
                if (qFrom != null && qTo != null) {
                    val f = LocalDate.parse(qFrom); val tt = LocalDate.parse(qTo)
                    if (f.isAfter(tt)) throw IllegalArgumentException("from is after to")
                    if (java.time.temporal.ChronoUnit.DAYS.between(f, tt) + 1 > 400) throw IllegalArgumentException("range is longer than 400 days")
                }
                val today = LocalDate.parse(fakeToday)
                val from = uri.getQueryParameter("from")?.let(LocalDate::parse) ?: today.minusDays(29)
                val to = uri.getQueryParameter("to")?.let(LocalDate::parse) ?: today
                ranges += from to to
                MatrixCursor(arrayOf("date", "reading_ms", "pages", "updated_at")).apply {
                    days.filter { !it.key.isBefore(from) && !it.key.isAfter(to) }.forEach { (d, v) -> addRow(arrayOf<Any>(d.toString(), v.first, v.second, 1L)) }
                }
            }
            else -> null
        }
    }
    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = throw UnsupportedOperationException()
    override fun delete(uri: Uri, s: String?, a: Array<String>?) = throw UnsupportedOperationException()
    override fun update(uri: Uri, v: ContentValues?, s: String?, a: Array<String>?) = throw UnsupportedOperationException()

    companion object {
        var schema = 1
        var sharing = true
        var securityError = false
        var argumentError = false
        var queries = 0
        var fakeToday = "2026-12-30"
        val days = sortedMapOf<LocalDate, Pair<Long, Int>>()
        val ranges = mutableListOf<Pair<LocalDate, LocalDate>>()
        fun reset() { schema = 1; sharing = true; securityError = false; argumentError = false; queries = 0; days.clear(); ranges.clear() }
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HafeziSyncTest {
    private val ctx: Context = ApplicationProvider.getApplicationContext()
    private lateinit var db: TrackerDatabase
    private lateinit var sync: HafeziReadingSync
    private lateinit var repo: NaflRepository
    private val today = LocalDate.parse("2026-12-30")
    private val certBytes = "fake-hafezi-cert".toByteArray()
    private val certHex = MessageDigest.getInstance("SHA-256").digest(certBytes).joinToString("") { "%02x".format(it) }
    private val defaultZone = TimeZone.getDefault()

    @Before fun setup() {
        FakeHafeziProvider.reset()
        ctx.deleteDatabase("hafezi-test.db")
        db = Room.databaseBuilder(ctx, TrackerDatabase::class.java, "hafezi-test.db").allowMainThreadQueries().build()
        repo = NaflRepository(db.nafl())
        runBlocking { repo.ensureDefaults() }
        sync = HafeziReadingSync(ctx, db).also { it.today = { today }; it.clock = { 1_000_000L } }
        ctx.getSharedPreferences("hafezi_sync", Context.MODE_PRIVATE).edit().clear().commit()
        sync.prefs.setEnabled(true)
    }

    @After fun tearDown() { db.close(); TimeZone.setDefault(defaultZone) }

    private fun installHafezi(cert: ByteArray = certBytes, withProvider: Boolean = true) {
        val pm = shadowOf(ctx.packageManager)
        val pi = PackageInfo().apply {
            packageName = HafeziContract.PACKAGE
            @Suppress("DEPRECATION") signatures = arrayOf(Signature(cert))
        }
        pm.installPackage(pi)
        if (withProvider) {
            Robolectric.buildContentProvider(FakeHafeziProvider::class.java).create(ProviderInfo().apply { authority = HafeziContract.AUTHORITY })
            pm.addOrUpdateProvider(ProviderInfo().apply {
                authority = HafeziContract.AUTHORITY
                packageName = HafeziContract.PACKAGE
                name = FakeHafeziProvider::class.java.name
            })
        }
        sync.client = HafeziClient(ctx, HafeziVerifier(ctx, certHex))
    }

    private suspend fun quran(d: LocalDate) = db.nafl().log(d.toString(), "quran")

    @Test fun happyPathFillsEmptyDaysAndMarksSource() = runBlocking {
        installHafezi()
        FakeHafeziProvider.days[today] = 25 * 60_000L to 6
        FakeHafeziProvider.days[today.minusDays(3)] = 90_000L to 2
        val r = sync.sync(force = true)
        assertEquals(HafeziStatus.CONNECTED, r.status)
        assertEquals(2, r.changedDays)
        val t = quran(today)!!
        assertEquals(25, t.minutes); assertEquals(6, t.pages); assertEquals(1, t.count)
        assertEquals(NaflLog.HAFEZI, t.minutesSource); assertEquals(NaflLog.HAFEZI, t.pagesSource); assertEquals(NaflLog.HAFEZI, t.countSource)
        assertTrue(t.fromHafezi)
        assertEquals(HafeziStatus.CONNECTED, sync.prefs.state.value.status)
        assertEquals(1_000_000L, sync.prefs.state.value.lastSyncAt)
        // Rolling window is the last 30 days.
        assertEquals(today.minusDays(29) to today, FakeHafeziProvider.ranges.first())
    }

    @Test fun wrongCertificateNeverQueriesProvider() = runBlocking {
        installHafezi(cert = "someone-else".toByteArray())
        val r = sync.sync(force = true)
        assertEquals(HafeziStatus.VERIFICATION_FAILED, r.status)
        assertEquals(0, FakeHafeziProvider.queries)
        assertTrue(db.nafl().logs().isEmpty())
    }

    @Test fun realDigestIsPinnedAndMatchingIsExact() {
        assertEquals("00a5c0057d93be99ee557a8cd8524f35118ea5fd648784323d527a587e63e1e3", HafeziContract.CERT_SHA256)
        assertTrue(HafeziVerifier.matches(listOf("old".toByteArray(), certBytes), certHex.uppercase()))
        assertFalse(HafeziVerifier.matches(emptyList(), certHex))
        assertFalse(HafeziVerifier.matches(listOf("x".toByteArray()), certHex))
        // The prayer app's own certificate is not accepted as Hafezi.
        assertFalse(HafeziVerifier.matches(listOf(certBytes), "022dddfbdf9c07eef5f47e4cdf141782fbbeb2559ff7a1691ea381333dce481d"))
    }

    @Test fun missingPackageFailsQuietly() = runBlocking {
        val r = sync.sync(force = true)
        assertEquals(HafeziStatus.NOT_INSTALLED, r.status)
    }

    @Test fun olderHafeziWithoutProviderAsksForUpdate() = runBlocking {
        installHafezi(withProvider = false)
        assertEquals(HafeziStatus.PROVIDER_MISSING, sync.sync(force = true).status)
    }

    @Test fun securityExceptionIsReportedAsVerificationFailure() = runBlocking {
        installHafezi()
        FakeHafeziProvider.securityError = true
        assertEquals(HafeziStatus.ACCESS_DENIED, sync.sync(force = true).status)
        assertTrue(db.nafl().logs().isEmpty())
    }

    @Test fun illegalArgumentFromProviderIsHandledQuietly() = runBlocking {
        installHafezi()
        FakeHafeziProvider.argumentError = true
        assertEquals(HafeziStatus.ERROR, sync.sync(force = true).status)
        assertTrue(db.nafl().logs().isEmpty())
    }

    @Test fun queriesAlwaysSendBothDatesAndAtMost400Days() = runBlocking {
        installHafezi()
        sync.sync(backfill = true)
        assertTrue(FakeHafeziProvider.ranges.isNotEmpty())
        FakeHafeziProvider.ranges.forEach { (f, t) ->
            assertTrue(!f.isAfter(t))
            assertTrue(java.time.temporal.ChronoUnit.DAYS.between(f, t) + 1 <= 400)
        }
        val uri = HafeziContract.daysUri(today.minusDays(399), today)
        assertEquals(today.minusDays(399).toString(), uri.getQueryParameter("from"))
        assertEquals(today.toString(), uri.getQueryParameter("to"))
    }

    @Test fun sharingOffDoesNotImport() = runBlocking {
        installHafezi()
        FakeHafeziProvider.sharing = false
        FakeHafeziProvider.days[today] = 600_000L to 10
        assertEquals(HafeziStatus.SHARING_OFF, sync.sync(force = true).status)
        assertNull(quran(today))
    }

    @Test fun unknownSchemaDoesNotImport() = runBlocking {
        installHafezi()
        FakeHafeziProvider.schema = 2
        FakeHafeziProvider.days[today] = 600_000L to 10
        assertEquals(HafeziStatus.UNSUPPORTED_SCHEMA, sync.sync(force = true).status)
        assertNull(quran(today))
    }

    @Test fun manualEntriesAlwaysWin() = runBlocking {
        installHafezi()
        val d = today.minusDays(1)
        repo.saveLog(d, "quran", 1, 3, 10)
        // A day the user unchecked: it was marked read, then the user cleared it.
        repo.saveLog(today, "quran", 1, 0, 0)
        repo.saveLog(today, "quran", 0, 0, 0)
        FakeHafeziProvider.days[d] = 60 * 60_000L to 20
        FakeHafeziProvider.days[today] = 60 * 60_000L to 20
        sync.sync(force = true)
        val a = quran(d)!!
        assertEquals(10, a.minutes); assertEquals(3, a.pages)
        assertEquals(NaflLog.MANUAL, a.minutesSource)
        val b = quran(today)!!
        // The unchecked mark stays unchecked; the still-empty minutes/pages may be filled.
        assertEquals(0, b.count); assertEquals(NaflLog.MANUAL, b.countSource)
    }

    @Test fun legacyRowsWithValuesAreTreatedAsManual() = runBlocking {
        installHafezi()
        db.openHelper.writableDatabase.execSQL("INSERT INTO nafl_log (date,itemId,count,pages,minutes) VALUES ('$today','quran',1,4,12)")
        FakeHafeziProvider.days[today] = 60 * 60_000L to 30
        sync.sync(force = true)
        val a = quran(today)!!
        assertEquals(12, a.minutes); assertEquals(4, a.pages)
    }

    @Test fun autoValuesGrowButNeverShrinkAndManualEditStopsUpdates() = runBlocking {
        installHafezi()
        FakeHafeziProvider.days[today] = 10 * 60_000L to 3
        sync.sync(force = true)
        FakeHafeziProvider.days[today] = 18 * 60_000L to 5
        sync.sync(force = true)
        assertEquals(18, quran(today)!!.minutes); assertEquals(5, quran(today)!!.pages)
        // Hafezi reports less (e.g. data reset): keep what was imported.
        FakeHafeziProvider.days[today] = 2 * 60_000L to 1
        sync.sync(force = true)
        assertEquals(18, quran(today)!!.minutes); assertEquals(5, quran(today)!!.pages)
        FakeHafeziProvider.days.clear()
        sync.sync(force = true)
        assertEquals(18, quran(today)!!.minutes)

        // User edits minutes: minutes become manual, pages stay Hafezi.
        repo.saveLog(today, "quran", 1, 5, 40)
        assertEquals(NaflLog.MANUAL, quran(today)!!.minutesSource)
        assertEquals(NaflLog.HAFEZI, quran(today)!!.pagesSource)
        FakeHafeziProvider.days[today] = 90 * 60_000L to 9
        sync.sync(force = true)
        assertEquals(40, quran(today)!!.minutes); assertEquals(9, quran(today)!!.pages)
    }

    @Test fun syncIsIdempotent() = runBlocking {
        installHafezi()
        FakeHafeziProvider.days[today] = 7 * 60_000L to 2
        FakeHafeziProvider.days[today.minusDays(2)] = 20_000L to 0
        sync.sync(force = true)
        val first = db.nafl().logs()
        assertEquals(0, sync.sync(force = true).changedDays)
        assertEquals(first, db.nafl().logs())
    }

    @Test fun readThresholdIsOneMinuteOrOnePage() = runBlocking {
        installHafezi()
        val a = today.minusDays(1); val b = today.minusDays(2); val c = today.minusDays(3)
        FakeHafeziProvider.days[a] = 59_000L to 0
        FakeHafeziProvider.days[b] = 60_000L to 0
        FakeHafeziProvider.days[c] = 20_000L to 1
        sync.sync(force = true)
        assertEquals(0, quran(a)?.count ?: 0)
        assertEquals(1, quran(b)!!.count)
        assertEquals(1, quran(c)!!.count); assertEquals(1, quran(c)!!.pages)
        assertEquals(2, HafeziMerge.minutesOf(90_000)); assertEquals(1, HafeziMerge.minutesOf(89_999)); assertEquals(1, HafeziMerge.minutesOf(30_000))
    }

    @Test fun datesAreUsedAsLocalDaysAcrossTimeZonesAndFutureDaysIgnored() = runBlocking {
        installHafezi()
        FakeHafeziProvider.days[LocalDate.parse("2026-12-29")] = 5 * 60_000L to 1
        FakeHafeziProvider.days[LocalDate.parse("2026-12-31")] = 5 * 60_000L to 1
        for (z in listOf("Pacific/Kiritimati", "Pacific/Pago_Pago", "Asia/Dhaka")) {
            TimeZone.setDefault(TimeZone.getTimeZone(z))
            sync.sync(force = true)
        }
        val rows = db.nafl().logs().filter { it.itemId == "quran" }
        assertEquals(listOf("2026-12-29"), rows.map { it.date })
    }

    @Test fun backfillReadsUpTo365Days() = runBlocking {
        installHafezi()
        FakeHafeziProvider.days[today.minusDays(200)] = 5 * 60_000L to 1
        FakeHafeziProvider.days[today.minusDays(40)] = 5 * 60_000L to 1
        sync.sync(force = true)
        assertNull(quran(today.minusDays(40)))
        sync.sync(backfill = true)
        assertEquals(5, quran(today.minusDays(200))!!.minutes)
        assertEquals(5, quran(today.minusDays(40))!!.minutes)
        assertTrue(sync.prefs.state.value.backfillDone)
        assertEquals(today.minusDays(364) to today, FakeHafeziProvider.ranges.last())
    }

    @Test fun disabledSyncDoesNotImport() = runBlocking {
        installHafezi()
        sync.setEnabled(false)
        FakeHafeziProvider.days[today] = 5 * 60_000L to 1
        assertEquals(HafeziStatus.OFF, sync.sync(force = true).status)
        assertNull(quran(today))
    }

    @Test fun backupRoundTripKeepsSources() = runBlocking {
        installHafezi()
        FakeHafeziProvider.days[today] = 12 * 60_000L to 4
        sync.sync(force = true)
        repo.saveLog(today.minusDays(1), "quran", 1, 2, 8)
        val backups = BackupRepository(ctx, db, com.kamalahmed.prayerapp.data.settings.SettingsRepository(ctx), com.kamalahmed.prayerapp.widget.WidgetStyleStore(ctx), com.kamalahmed.prayerapp.update.UpdatePrefs(ctx))
        val json = backups.exportJson()
        assertTrue(json.contains("\"minutesSource\":\"hafezi\""))
        assertEquals(5, org.json.JSONObject(json).getInt("databaseVersion"))
        db.nafl().logs().forEach { }
        backups.restore(json, RestoreMode.REPLACE)
        val t = quran(today)!!
        assertEquals(NaflLog.HAFEZI, t.minutesSource); assertEquals(12, t.minutes)
        assertEquals(NaflLog.MANUAL, quran(today.minusDays(1))!!.minutesSource)
    }

    @Test fun migrationFromV4KeepsEveryRow() = runBlocking {
        val name = "hafezi-migrate.db"
        ctx.deleteDatabase(name)
        val schema = org.json.JSONObject(File("schemas/com.kamalahmed.prayerapp.tracker.TrackerDatabase/4.json").readText()).getJSONObject("database")
        val path = ctx.getDatabasePath(name).apply { parentFile?.mkdirs() }
        SQLiteDatabase.openOrCreateDatabase(path, null).use { old ->
            val entities = schema.getJSONArray("entities")
            for (i in 0 until entities.length()) {
                val ent = entities.getJSONObject(i)
                old.execSQL(ent.getString("createSql").replace("\${TABLE_NAME}", ent.getString("tableName")))
                val indices = ent.optJSONArray("indices") ?: org.json.JSONArray()
                for (j in 0 until indices.length()) old.execSQL(indices.getJSONObject(j).getString("createSql").replace("\${TABLE_NAME}", ent.getString("tableName")))
            }
            val setup = schema.getJSONArray("setupQueries")
            for (i in 0 until setup.length()) old.execSQL(setup.getString(i))
            old.execSQL("INSERT INTO prayer_log VALUES ('2026-11-01','FAJR','ON_TIME',1)")
            old.execSQL("INSERT INTO nafl_log VALUES ('2026-12-01','quran',1,7,21)")
            old.execSQL("INSERT INTO nafl_log VALUES ('2026-12-02','witr',1,0,0)")
            old.execSQL("INSERT INTO quran_reminder (minute,enabled,alarmSound) VALUES (1200,1,0)")
            old.version = 4
        }
        val room = Room.databaseBuilder(ctx, TrackerDatabase::class.java, name).addMigrations(*TrackerDatabase.MIGRATIONS).allowMainThreadQueries().build()
        try {
            assertEquals(5, room.openHelper.readableDatabase.version)
            assertEquals(1, room.dao().all().size)
            val logs = room.nafl().logs()
            assertEquals(2, logs.size)
            val q = logs.first { it.itemId == "quran" }
            assertEquals(7, q.pages); assertEquals(21, q.minutes); assertEquals(1, q.count)
            assertEquals("", q.minutesSource)
            assertEquals(1, room.nafl().reminders().size)
        } finally { room.close(); ctx.deleteDatabase(name) }
    }
}
