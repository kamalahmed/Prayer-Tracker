package com.kamalahmed.prayerapp.summary

import androidx.room.withTransaction
import com.kamalahmed.prayerapp.history.HistoryBuilder
import com.kamalahmed.prayerapp.history.HistoryRepository
import com.kamalahmed.prayerapp.nafl.*
import com.kamalahmed.prayerapp.qada.QadaEntry
import com.kamalahmed.prayerapp.tracker.*
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

data class SummaryHistory(val tracker: TrackerData,val items: List<NaflItem>,val logs: List<NaflLog>,val qada: List<QadaEntry>) {
    fun report(start: LocalDate,end: LocalDate,today: LocalDate,passed: List<com.kamalahmed.prayerapp.core.model.Prayer>)=
        WorshipSummary.build(tracker,items,logs,qada,start,end,today,passed)
}

@Singleton
class SummarySource @Inject constructor(private val db: TrackerDatabase) {
    /** Only the rows of [from]..[to]; qada comes back as one aggregate row per day. */
    suspend fun read(from: LocalDate,to: LocalDate,today: LocalDate): SummaryHistory=db.withTransaction {
        val dao=db.history();val f=from.toString();val t=to.toString()
        val prayerLogs=dao.prayers(f,t).filter { HistoryBuilder.parse(it.date)!=null }.toTrackerData()
        val first=HistoryBuilder.parse(dao.firstPrayerDay(today.toString()))
        SummaryHistory(HistoryRepository.withFirstDay(prayerLogs,first),db.nafl().items(),dao.nafl(f,t),
            dao.qadaDays(f,t).map { QadaEntry(prayer="DAY",count=it.total.coerceIn(0,Int.MAX_VALUE.toLong()).toInt(),date=it.date,at=0) })
    }
}
