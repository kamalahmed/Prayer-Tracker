package com.kamalahmed.prayerapp.hafezi

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Sync settings and last status, in their own SharedPreferences file (not part of backups). */
class HafeziSyncPrefs(context: Context) {
    private val p = context.applicationContext.getSharedPreferences("hafezi_sync", Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(read())
    val state: StateFlow<HafeziSyncState> = _state

    data class HafeziSyncState(
        /** null = the user never chose; sync is on by default once Hafezi has been detected. */
        val userChoice: Boolean?,
        val detected: Boolean,
        val status: HafeziStatus,
        val lastSyncAt: Long,
        val backfillAsked: Boolean,
        val backfillDone: Boolean,
    ) {
        val enabled: Boolean get() = userChoice ?: detected
        /** Offer the one-time 365-day import. */
        val offerBackfill: Boolean get() = enabled && detected && !backfillAsked
    }

    private fun read() = HafeziSyncState(
        userChoice = if (p.contains(KEY_ENABLED)) p.getBoolean(KEY_ENABLED, false) else null,
        detected = p.getBoolean(KEY_DETECTED, false),
        status = runCatching { HafeziStatus.valueOf(p.getString(KEY_STATUS, null) ?: "UNKNOWN") }.getOrDefault(HafeziStatus.UNKNOWN),
        lastSyncAt = p.getLong(KEY_LAST, 0L),
        backfillAsked = p.getBoolean(KEY_BACKFILL_ASKED, false),
        backfillDone = p.getBoolean(KEY_BACKFILL_DONE, false),
    )

    @Synchronized private fun edit(block: android.content.SharedPreferences.Editor.() -> Unit) {
        p.edit().apply(block).commit()
        _state.value = read()
    }

    fun setEnabled(on: Boolean) = edit { putBoolean(KEY_ENABLED, on) }
    fun markDetected() { if (!p.getBoolean(KEY_DETECTED, false)) edit { putBoolean(KEY_DETECTED, true) } }
    fun setStatus(s: HafeziStatus) = edit { putString(KEY_STATUS, s.name) }
    fun setLastSync(at: Long) = edit { putLong(KEY_LAST, at) }
    fun setBackfillAsked(done: Boolean) = edit { putBoolean(KEY_BACKFILL_ASKED, true); putBoolean(KEY_BACKFILL_DONE, done) }

    private companion object {
        const val KEY_ENABLED = "enabled"
        const val KEY_DETECTED = "detected"
        const val KEY_STATUS = "status"
        const val KEY_LAST = "last_sync"
        const val KEY_BACKFILL_ASKED = "backfill_asked"
        const val KEY_BACKFILL_DONE = "backfill_done"
    }
}
