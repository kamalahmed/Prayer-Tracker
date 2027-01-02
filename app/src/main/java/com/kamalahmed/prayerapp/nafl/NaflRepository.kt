package com.kamalahmed.prayerapp.nafl

import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.R

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NaflRepository @Inject constructor(private val dao: NaflDao) {
    val items = dao.observeItems()
    val logs = dao.observeLogs()
    val reminders = dao.observeReminders()
    fun logsIn(from: LocalDate, to: LocalDate) = dao.observeLogsIn(from.toString(), to.toString())
    fun firstDay(today: LocalDate) = dao.observeFirstDay(today.toString())
    private val mutex = Mutex()
    suspend fun logOn(date: LocalDate, id: String) = dao.log(date.toString(), id)
    /** Puts back a previously read row, or removes the row if there was none. Used by undo. */
    suspend fun restoreLog(date: LocalDate, id: String, before: NaflLog?) = mutex.withLock {
        require(!date.isAfter(LocalDate.now())) { L.s(R.string.nafl_future_days_cannot_be_logged) }
        if (before == null) dao.deleteLog(date.toString(), id) else dao.saveLog(before)
    }
    suspend fun ensureDefaults() = dao.insertDefaults(NaflDefaults.items)
    suspend fun saveLog(date: LocalDate, id: String, count: Int, pages: Int = 0, minutes: Int = 0) = mutex.withLock {
        require(!date.isAfter(LocalDate.now())) { L.s(R.string.nafl_future_days_cannot_be_logged) }
        val item = dao.items().firstOrNull { it.id == id } ?: throw IllegalArgumentException(L.s(R.string.nafl_unknown_worship_item))
        require(count in 0..(if (item.rakaat > 0 || id == "quran") 1 else if (item.isCounter) 1_000_000 else 10_000))
        require(pages in 0..10_000 && minutes in 0..1440)
        if (id != "quran") { dao.saveLog(NaflLog(date.toString(), id, count, 0, 0)); return@withLock }
        val old = dao.log(date.toString(), id)
        val p = pages; val m = minutes
        dao.saveLog(NaflLog(
            date.toString(), id, count, p, m,
            countSource = manualSource(old?.countSource, old?.count, count, old != null),
            pagesSource = manualSource(old?.pagesSource, old?.pages, p, old != null),
            minutesSource = manualSource(old?.minutesSource, old?.minutes, m, old != null),
        ))
    }
    suspend fun saveItem(item: NaflItem) = mutex.withLock {
        val old = dao.items().firstOrNull { it.id == item.id } ?: throw IllegalArgumentException(L.s(R.string.nafl_unknown_worship_item))
        require(item.name.trim().isNotEmpty() && item.name.trim().length <= 60)
        // Metadata is immutable: editing labels must never change historical baseline totals.
        require(item.type in setOf("CHECKBOX", "COUNTER") && item.dailyTarget in 0..1_000_000)
        require((old.rakaat == 0 && old.id != "quran") || item.type == "CHECKBOX")
        dao.saveItem(old.copy(name = item.name.trim(), enabled = item.enabled, type = item.type, dailyTarget = if (item.isCounter) item.dailyTarget else 0))
    }
    suspend fun addItem(name: String, type: String = "CHECKBOX", target: Int = 0) = mutex.withLock {
        require(name.trim().isNotEmpty() && name.trim().length <= 60)
        val current = dao.items()
        require(current.size < NaflDefaults.items.size + 50) { L.s(R.string.nafl_limit_reached_50_custom_items) }
        require(type in setOf("CHECKBOX", "COUNTER") && target in 0..1_000_000)
        dao.saveItem(NaflItem(UUID.randomUUID().toString(), name.trim(), position = (current.maxOfOrNull { it.position } ?: 0) + 1, type = type, dailyTarget = if (type == "COUNTER") target else 0))
    }
    suspend fun adjustCounter(id: String, delta: Int, date: LocalDate = LocalDate.now()): CounterResult {
        require(!date.isAfter(LocalDate.now()) && delta in -1_000_000..1_000_000)
        return dao.adjustCounter(date.toString(), id, delta)
    }
    suspend fun saveReminder(r: QuranReminder) = mutex.withLock {
        require(r.minute in 0..1439)
        require(r.id >= 0)
        val all = dao.reminders()
        require(r.id != 0L || all.size < 12) { L.s(R.string.nafl_you_can_set_up_to) }
        require(r.id == 0L || all.any { it.id == r.id })
        require(all.none { it.id != r.id && it.minute == r.minute }) { L.s(R.string.nafl_a_reminder_already_exists_at) }
        dao.saveReminder(r)
    }

    companion object {
        /**
         * A user edit marks a Quran field as manual when its value changes, or when the user saves a non-zero value
         * that had no source yet. Unchanged Hafezi values stay "hafezi", so they keep following Hafezi as it grows.
         */
        fun manualSource(oldSource: String?, oldValue: Int?, newValue: Int, existed: Boolean): String {
            val src = oldSource.orEmpty()
            if (!existed) return if (newValue > 0) NaflLog.MANUAL else ""
            if (oldValue != newValue) return NaflLog.MANUAL
            if (src.isEmpty() && newValue > 0) return NaflLog.MANUAL
            return src
        }
    }
}
