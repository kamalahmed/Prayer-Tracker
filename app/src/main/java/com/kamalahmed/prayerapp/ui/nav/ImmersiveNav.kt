package com.kamalahmed.prayerapp.ui.nav

import kotlinx.coroutines.flow.MutableStateFlow

enum class LogTarget { QADA, NAFL }

/** Full-screen pages hide the bottom bar and side rail. */
object ImmersiveNav {
    val detail = MutableStateFlow(false)
    val log = MutableStateFlow<LogTarget?>(null)
    /** Where a logging page was opened from, so Back returns there. */
    val logFromHistory = MutableStateFlow(false)

    fun openLog(target: LogTarget, fromHistory: Boolean) {
        logFromHistory.value = fromHistory
        log.value = target
    }

    fun closeLog() { log.value = null }

    fun reset() { detail.value = false; log.value = null; logFromHistory.value = false }
}
