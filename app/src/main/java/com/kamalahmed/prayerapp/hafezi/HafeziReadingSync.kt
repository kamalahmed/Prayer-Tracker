package com.kamalahmed.prayerapp.hafezi

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import androidx.room.withTransaction
import com.kamalahmed.prayerapp.tracker.TrackerDatabase
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/** Imports Hafezi Quran reading stats into the Quran reading log. */
@Singleton
class HafeziReadingSync @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: TrackerDatabase,
) {
    val prefs = HafeziSyncPrefs(context)
    internal var client: HafeziClient = HafeziClient(context)
    internal var today: () -> LocalDate = { LocalDate.now() }
    internal var clock: () -> Long = { System.currentTimeMillis() }

    private val mutex = Mutex()
    private val scope = CoroutineScope(Dispatchers.IO + kotlinx.coroutines.SupervisorJob())
    private var observer: ContentObserver? = null
    private var debounce: Job? = null
    @Volatile private var lastAttempt = 0L

    data class Outcome(val status: HafeziStatus, val changedDays: Int = 0)

    /** Refresh detection/status without importing (used by the settings screen). */
    suspend fun refreshStatus(): HafeziStatus = withContext(Dispatchers.IO) {
        mutex.withLock {
            val r = client.read(today(), today())
            val s = statusOf(r)
            record(s, success = r is HafeziRead.Ok, touchTime = false)
            if (!prefs.state.value.enabled && s != HafeziStatus.NOT_INSTALLED) HafeziStatus.OFF else s
        }
    }

    /**
     * Imports the rolling window (last 30 days), or up to 365 days when [backfill] is set.
     * [force] skips the resume throttle and runs even right after another sync.
     */
    suspend fun sync(force: Boolean = false, backfill: Boolean = false): Outcome = withContext(Dispatchers.IO) {
        mutex.withLock {
            try {
                if (!prefs.state.value.enabled) {
                    // Keep detection fresh so the toggle can default to on once Hafezi appears.
                    val probe = client.read(today(), today())
                    record(statusOf(probe), success = false, touchTime = false)
                    // Still off if the user switched it off, or Hafezi was not detected.
                    if (!prefs.state.value.enabled) {
                        return@withLock Outcome(if (statusOf(probe) == HafeziStatus.NOT_INSTALLED) HafeziStatus.NOT_INSTALLED else HafeziStatus.OFF)
                    }
                }
                val now = clock()
                if (!force && !backfill && now - lastAttempt in 0 until THROTTLE_MS) return@withLock Outcome(prefs.state.value.status)
                lastAttempt = now
                val end = today()
                val span = if (backfill || prefs.state.value.backfillDone) HafeziContract.BACKFILL_DAYS else HafeziContract.ROLLING_DAYS
                val start = end.minusDays(span - 1L)
                when (val r = client.read(start, end)) {
                    is HafeziRead.Failed -> { record(r.status, success = false, touchTime = false); Outcome(r.status) }
                    is HafeziRead.Ok -> {
                        val changed = apply(r.days, end)
                        record(HafeziStatus.CONNECTED, success = true, touchTime = true)
                        if (backfill) prefs.setBackfillAsked(true)
                        Outcome(HafeziStatus.CONNECTED, changed)
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                com.kamalahmed.prayerapp.core.safety.CrashLog.nonFatal("HafeziSync", "sync failed", e)
                prefs.setStatus(HafeziStatus.ERROR)
                Outcome(HafeziStatus.ERROR)
            }
        }
    }

    suspend fun setEnabled(on: Boolean) {
        prefs.setEnabled(on)
        if (on) sync(force = true) else prefs.setStatus(HafeziStatus.OFF)
    }

    suspend fun declineBackfill() = prefs.setBackfillAsked(done = false)

    /** Applies Hafezi days in one transaction. Days after [today] are ignored. */
    internal suspend fun apply(days: List<HafeziDay>, today: LocalDate): Int = db.withTransaction {
        val dao = db.nafl()
        var changed = 0
        for (d in days) {
            if (d.date.isAfter(today)) continue
            val existing = dao.log(d.date.toString(), "quran")
            val merged = HafeziMerge.merge(existing, d) ?: continue
            dao.saveLog(merged)
            changed++
        }
        changed
    }

    private fun statusOf(r: HafeziRead) = when (r) { is HafeziRead.Ok -> HafeziStatus.CONNECTED; is HafeziRead.Failed -> r.status }

    private fun record(s: HafeziStatus, success: Boolean, touchTime: Boolean) {
        if (s != HafeziStatus.NOT_INSTALLED) prefs.markDetected()
        prefs.setStatus(s)
        if (success && touchTime) prefs.setLastSync(clock())
    }

    /** Called on app resume: throttled sync. */
    fun onResume() {
        scope.launch {
            com.kamalahmed.prayerapp.core.safety.guard("HafeziSync", "resume") { sync() }
            // Hafezi may have been installed or updated since the app started.
            com.kamalahmed.prayerapp.core.safety.guard("HafeziSync", "observer") { startObserving() }
        }
    }

    /** Watches Hafezi's days URI while the app process runs. Safe when Hafezi or its provider is missing. */
    fun startObserving() {
        if (observer != null) return
        try {
            if (HafeziVerifier(context).check() != HafeziVerifier.Result.OK) return
            val o = object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean) {
                    debounce?.cancel()
                    debounce = scope.launch { delay(1_500); sync(force = true) }
                }
            }
            context.contentResolver.registerContentObserver(HafeziContract.DAYS_URI, true, o)
            observer = o
        } catch (e: Exception) {
            com.kamalahmed.prayerapp.core.safety.CrashLog.nonFatal("HafeziSync", "observer", e)
        }
    }

    companion object { const val THROTTLE_MS = 60_000L }
}
