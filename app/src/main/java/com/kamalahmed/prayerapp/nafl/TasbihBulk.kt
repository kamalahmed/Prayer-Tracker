package com.kamalahmed.prayerapp.nafl

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.kamalahmed.prayerapp.data.settings.settingsDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/** Rules for adding several tasbih counts at once. */
object TasbihBulk {
    const val MAX_ADD = 10_000
    const val MAX_QUICK = 3
    val DEFAULT_QUICK = listOf(33)
    val PRESETS = listOf(10, 33, 34, 100)

    /** Parses Latin or Bangla digits. Returns null unless the value is a whole number in 1..[MAX_ADD]. */
    fun parseAmount(text: String): Int? {
        val s = text.trim().map { c -> if (c in '০'..'৯') '0' + (c - '০') else c }.joinToString("")
        if (s.isEmpty() || s.length > 6 || !s.all { it in '0'..'9' }) return null
        return s.toIntOrNull()?.takeIf { it in 1..MAX_ADD }
    }

    /** Stored quick-add values: 1 to 3 distinct amounts, otherwise the default +33. */
    fun decodeQuick(raw: String?): List<Int> {
        if (raw == null) return DEFAULT_QUICK
        val values = raw.split(',').mapNotNull { it.trim().toIntOrNull()?.takeIf { v -> v in 1..MAX_ADD } }.distinct()
        return if (values.isEmpty()) DEFAULT_QUICK else values.take(MAX_QUICK)
    }

    fun encodeQuick(values: List<Int>): String = values.filter { it in 1..MAX_ADD }.distinct().take(MAX_QUICK).joinToString(",")
}

/** Quick-add buttons shared by all counters, stored in the settings DataStore so backups include them. */
class TasbihQuickAddStore(private val context: Context) {
    private val key = stringPreferencesKey(KEY)
    val values: Flow<List<Int>> = context.settingsDataStore.data
        .map { TasbihBulk.decodeQuick(it[key]) }
        .catch { e ->
            if (e is java.io.IOException) {
                com.kamalahmed.prayerapp.core.safety.CrashLog.nonFatal("Tasbih", "Quick-add settings read failed", e)
                emit(TasbihBulk.DEFAULT_QUICK)
            } else throw e
        }

    suspend fun save(values: List<Int>) {
        val clean = values.filter { it in 1..TasbihBulk.MAX_ADD }.distinct().take(TasbihBulk.MAX_QUICK)
        require(clean.isNotEmpty())
        context.settingsDataStore.edit { it[key] = TasbihBulk.encodeQuick(clean) }
    }

    companion object { const val KEY = "tasbih_quick_add" }
}
