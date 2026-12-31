package com.kamalahmed.prayerapp.hafezi

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

/** Daily background import from Hafezi Quran. Failures are recorded as status and never crash. */
@HiltWorker
class HafeziSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val sync: HafeziReadingSync,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = try {
        sync.sync(force = true)
        Result.success()
    } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
    } catch (e: Exception) {
        com.kamalahmed.prayerapp.core.safety.CrashLog.nonFatal("HafeziSync", "worker", e)
        Result.success()
    }

    companion object {
        const val DAILY = "hafezi-daily-sync"
        const val ONCE = "hafezi-startup-sync"

        fun scheduleDaily(ctx: Context) {
            WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(
                DAILY, ExistingPeriodicWorkPolicy.KEEP,
                PeriodicWorkRequestBuilder<HafeziSyncWorker>(1, TimeUnit.DAYS).build(),
            )
        }

        /** Once after boot or app update. */
        fun runOnce(ctx: Context) {
            WorkManager.getInstance(ctx).enqueueUniqueWork(
                ONCE, ExistingWorkPolicy.REPLACE,
                OneTimeWorkRequestBuilder<HafeziSyncWorker>().build(),
            )
        }
    }
}
