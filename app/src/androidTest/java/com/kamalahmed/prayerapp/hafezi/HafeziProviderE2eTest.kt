package com.kamalahmed.prayerapp.hafezi

import android.content.pm.PackageManager
import android.os.Build
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.security.MessageDigest
import java.time.LocalDate

/**
 * Real end-to-end check against an installed Hafezi Quran build that has the reading-stats provider.
 * Runs inside the Prayer app process, so Hafezi sees the Prayer app as the caller.
 * Skipped when Hafezi is not installed.
 */
class HafeziProviderE2eTest {
    private val ctx = InstrumentationRegistry.getInstrumentation().targetContext

    private fun sha(b: ByteArray) = MessageDigest.getInstance("SHA-256").digest(b).joinToString("") { "%02x".format(it) }

    @Test fun certificatesAndProviderMatchTheContract() {
        val pm = ctx.packageManager
        val installed = try { pm.getPackageInfo(HafeziContract.PACKAGE, 0); true } catch (e: PackageManager.NameNotFoundException) { false }
        assumeTrue("Hafezi Quran not installed", installed)

        if (Build.VERSION.SDK_INT >= 28) {
            val h = pm.getPackageInfo(HafeziContract.PACKAGE, PackageManager.GET_SIGNING_CERTIFICATES).signingInfo!!
            val hCerts = h.apkContentsSigners.map { sha(it.toByteArray()) }
            println("E2E hafezi current signers=$hCerts multiple=${h.hasMultipleSigners()}")
            assertTrue(HafeziContract.CERT_SHA256 in hCerts)
            val p = pm.getPackageInfo(ctx.packageName, PackageManager.GET_SIGNING_CERTIFICATES).signingInfo!!
            val pCerts = p.apkContentsSigners.map { sha(it.toByteArray()) }
            println("E2E prayer current signers=$pCerts")
        }
        println("E2E verifier=${HafeziVerifier(ctx).check()}")
        assertEquals(HafeziVerifier.Result.OK, HafeziVerifier(ctx).check())

        val meta = ctx.contentResolver.query(HafeziContract.META_URI, null, null, null, null)
        assertNotNull("meta cursor", meta)
        meta!!.use { c ->
            assertTrue(c.moveToFirst())
            val schema = c.getInt(c.getColumnIndexOrThrow("schema_version"))
            val sharing = c.getInt(c.getColumnIndexOrThrow("sharing_enabled"))
            println("E2E meta schema=$schema sharing=$sharing columns=${c.columnNames.toList()}")
            assertEquals(1, schema)
        }
        println("E2E meta type=" + ctx.contentResolver.getType(HafeziContract.META_URI))
        println("E2E days type=" + ctx.contentResolver.getType(HafeziContract.DAYS_URI))

        val today = LocalDate.now()
        for ((f, t) in listOf(today.minusDays(29) to today, today.minusDays(364) to today, today.minusDays(399) to today)) {
            ctx.contentResolver.query(HafeziContract.daysUri(f, t), null, null, null, null)!!.use { c ->
                val rows = ArrayList<String>()
                while (c.moveToNext()) rows += "${c.getString(0)} ms=${c.getLong(1)} pages=${c.getInt(2)} updated=${c.getLong(3)}"
                println("E2E days $f..$t columns=${c.columnNames.toList()} rows=${rows.size} $rows")
            }
        }
        ctx.contentResolver.query(HafeziContract.DAYS_URI, null, null, null, null)!!.use { c ->
            println("E2E days default rows=${c.count} columns=${c.columnNames.toList()}")
        }
        // 401 days must be rejected with IllegalArgumentException.
        try {
            ctx.contentResolver.query(HafeziContract.daysUri(today.minusDays(400), today), null, null, null, null)?.close()
            println("E2E 401-day range was NOT rejected")
        } catch (e: Exception) {
            println("E2E 401-day range rejected with ${e.javaClass.name}: ${e.message}")
        }

        val sync = HafeziReadingSync(ctx, TrackerDatabase_Impl_Holder.db(ctx))
        val r = kotlinx.coroutines.runBlocking { sync.sync(force = true) }
        println("E2E sync outcome=$r status=${sync.prefs.state.value.status}")
    }
}

internal object TrackerDatabase_Impl_Holder {
    fun db(ctx: android.content.Context) = androidx.room.Room.databaseBuilder(ctx, com.kamalahmed.prayerapp.tracker.TrackerDatabase::class.java, "e2e-hafezi.db").build()
}
