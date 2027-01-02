package com.kamalahmed.prayerapp.nafl

/** Session ownership is independent per item/day. Widget counts are never added to this ledger. */
class CounterSession {
    private val entries = mutableMapOf<Pair<String,String>,Int>()
    /** Each saved increase in this session, so Undo can reverse a whole bulk add in one step. */
    private val steps = mutableMapOf<Pair<String,String>,ArrayDeque<Int>>()
    fun count(day: String, id: String): Int = entries[day to id] ?: 0
    fun record(day: String, id: String, actualDelta: Int) {
        entries[day to id] = (count(day,id).toLong() + actualDelta).coerceIn(0,1_000_000).toInt()
        if (actualDelta > 0) steps.getOrPut(day to id) { ArrayDeque() }.addLast(actualDelta)
    }
    /** Amount the next Undo removes: the latest increase of this session, or 1 when there is none. */
    fun undoAmount(day: String, id: String): Int = steps[day to id]?.lastOrNull()?.coerceAtLeast(1) ?: 1
    /** Removes the latest increase from the undo history after it was reversed. */
    fun popStep(day: String, id: String) {
        val list = steps[day to id] ?: return
        if (list.isNotEmpty()) list.removeLast()
        if (list.isEmpty()) steps.remove(day to id)
    }
    fun clear(day: String,id: String) { entries.remove(day to id); steps.remove(day to id) }
}
