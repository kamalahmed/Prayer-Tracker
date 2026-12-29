package com.kamalahmed.prayerapp.history

import androidx.room.Dao
import androidx.room.Query
import com.kamalahmed.prayerapp.nafl.NaflLog
import com.kamalahmed.prayerapp.qada.QadaDayPrayerTotal
import com.kamalahmed.prayerapp.qada.QadaDayTotal
import com.kamalahmed.prayerapp.qada.QadaDebt
import com.kamalahmed.prayerapp.qada.QadaPrayerTotal
import com.kamalahmed.prayerapp.tracker.PrayerLog

/** Read-only queries for History. Rows are only read for a bounded date window; everything else is aggregated in SQL. */
@Dao
interface HistoryDao {
    @Query("SELECT * FROM prayer_log WHERE date >= :from AND date <= :to")
    suspend fun prayers(from: String, to: String): List<PrayerLog>

    @Query("SELECT MIN(date) FROM prayer_log WHERE date <= :today")
    suspend fun firstPrayerDay(today: String): String?

    /** Days on which all five fard prayers were prayed. */
    @Query("""SELECT date FROM prayer_log WHERE date <= :today AND status IN ('ON_TIME','LATE')
        AND prayer IN ('FAJR','DHUHR','ASR','MAGHRIB','ISHA') GROUP BY date HAVING COUNT(*) = 5 ORDER BY date""")
    suspend fun completeDays(today: String): List<String>

    @Query("SELECT * FROM nafl_log WHERE date >= :from AND date <= :to")
    suspend fun nafl(from: String, to: String): List<NaflLog>

    /** Days with any activity for one item, newest first (bounded), for that item's current streak. */
    @Query("SELECT date FROM nafl_log WHERE itemId = :id AND count > 0 AND date <= :today ORDER BY date DESC LIMIT :limit")
    suspend fun itemDays(id: String, today: String, limit: Int): List<String>

    @Query("SELECT date, prayer, COALESCE(SUM(count), 0) AS total FROM qada_entry WHERE date >= :from AND date <= :to GROUP BY date, prayer")
    suspend fun qada(from: String, to: String): List<QadaDayPrayerTotal>

    @Query("SELECT date, COALESCE(SUM(count), 0) AS total FROM qada_entry WHERE date >= :from AND date <= :to GROUP BY date")
    suspend fun qadaDays(from: String, to: String): List<QadaDayTotal>

    @Query("SELECT prayer, COALESCE(SUM(count), 0) AS total FROM qada_entry GROUP BY prayer")
    suspend fun qadaTotals(): List<QadaPrayerTotal>

    @Query("SELECT date, COALESCE(SUM(count), 0) AS total FROM qada_entry GROUP BY date")
    suspend fun qadaAllDays(): List<QadaDayTotal>

    @Query("SELECT * FROM qada_debt")
    suspend fun qadaDebt(): List<QadaDebt>
}
