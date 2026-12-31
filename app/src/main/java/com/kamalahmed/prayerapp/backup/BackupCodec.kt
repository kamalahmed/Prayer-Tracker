package com.kamalahmed.prayerapp.backup

import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.R

import androidx.sqlite.db.SupportSQLiteDatabase
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/** A portable whitelist format: no SQL, filenames, classes or executable instructions from the input. */
object BackupCodec {
    const val MAX_BYTES = 32 * 1024 * 1024
    val columns = linkedMapOf(
        "prayer_log" to "date:S,prayer:S,status:S,updatedAt:N",
        "qada_debt" to "prayer:S,owed:N",
        "qada_entry" to "id:N,prayer:S,count:N,date:S,at:N",
        "qada_config" to "id:N,witr:N,dailyGoal:N,reminder:N,reminderMinute:N,setupDone:N",
        "nafl_item" to "id:S,name:S,group:S,rakaat:N,baseline:N,enabled:N,position:N,type:S,dailyTarget:N",
        "nafl_log" to "date:S,itemId:S,count:N,pages:N,minutes:N,countSource:S,pagesSource:S,minutesSource:S",
        "quran_reminder" to "id:N,minute:N,enabled:N,alarmSound:N",
    ).mapValues { (_,v) -> v.split(',').associate { it.substringBefore(':') to it.substringAfter(':') } }

    fun capture(db: SupportSQLiteDatabase, version: Int, preferences: JSONObject): String {
        val tables = JSONObject()
        columns.keys.forEach { table ->
            val exists = db.query("SELECT name FROM sqlite_master WHERE type='table' AND name=?", arrayOf(table)).use { it.moveToFirst() }
            if (exists) {
                val rows = JSONArray()
                db.query("SELECT * FROM `$table`").use { c -> while (c.moveToNext()) {
                    val row=JSONObject()
                    c.columnNames.forEachIndexed { i,name -> row.put(name, if (c.getType(i)==android.database.Cursor.FIELD_TYPE_INTEGER) c.getLong(i) else c.getString(i)) }
                    rows.put(row)
                } }
                tables.put(table,rows)
            }
        }
        return JSONObject().put("format","prayer-app-backup").put("formatVersion",1).put("databaseVersion",version)
            .put("createdAt",System.currentTimeMillis()).put("tables",tables).put("preferences",preferences).toString().also { require(it.toByteArray(Charsets.UTF_8).size <= MAX_BYTES) { L.s(R.string.backup_codec_backup_exceeds_32_mb) } }
    }

    fun decode(text: String): JSONObject {
        require(text.toByteArray(Charsets.UTF_8).size <= MAX_BYTES) { L.s(R.string.backup_codec_backup_exceeds_32_mb) }
        val root=JSONObject(text)
        require(root.getString("format")=="prayer-app-backup") { L.s(R.string.backup_codec_not_a_prayer_app_backup) }
        require(root.get("formatVersion") is Number && root.getDouble("formatVersion")==root.getInt("formatVersion").toDouble())
        require(root.get("databaseVersion") is Number && root.getDouble("databaseVersion")==root.getInt("databaseVersion").toDouble())
        require(root.getInt("formatVersion") in 0..1) { L.s(R.string.backup_codec_unsupported_backup_format_version) }
        val version=root.getInt("databaseVersion")
        require(version in 1..5) { L.s(R.string.backup_codec_unsupported_database_version) }
        val tables=root.getJSONObject("tables")
        require(tables.keys().asSequence().all { it in columns }) { L.s(R.string.backup_codec_unknown_table) }
        val required=when(version) { 1 -> setOf("prayer_log"); 2 -> columns.keys.take(4).toSet(); else -> columns.keys }
        require(required.all { tables.has(it) }) { L.s(R.string.backup_codec_backup_is_missing_a_table) }
        var total=0
        columns.forEach { (table,spec) ->
            val rows=if(tables.has(table)) tables.getJSONArray(table) else JSONArray().also { tables.put(table,it) }
            total += rows.length(); require(total<=250_000) { L.s(R.string.backup_codec_too_many_backup_rows) }
            val seen=HashSet<String>()
            for (i in 0 until rows.length()) {
                val row=rows.getJSONObject(i)
                if (table=="nafl_log" && version<5) for (k in listOf("countSource","pagesSource","minutesSource")) if (!row.has(k)) row.put(k,"")
                if (table=="nafl_item" && version<4) {
                    if (!row.has("type")) row.put("type",if(row.optString("id")=="dhikr") "COUNTER" else "CHECKBOX")
                    if (!row.has("dailyTarget")) row.put("dailyTarget",0)
                }
                require(row.keys().asSequence().toSet()==spec.keys) { L.s(R.string.backup_codec_invalid_columns, table.toString()) }
                spec.forEach { (key,type) ->
                    val value=row.get(key)
                    if (type=="S") require(value is String && value.length<=2000) { L.s(R.string.backup_codec_invalid, table.toString(), key.toString()) }
                    else {
                        require(value is Number && value.toDouble().isFinite() && value.toDouble()==value.toLong().toDouble() && value.toLong()>=0) { L.s(R.string.backup_codec_invalid, table.toString(), key.toString()) }
                        if (key !in setOf("at","updatedAt","id")) require(value.toLong()<=1_000_000) { L.s(R.string.backup_codec_out_of_range, table.toString(), key.toString()) }
                    }
                }
                if (row.has("date")) { require(row.getString("date").matches(Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}"))); LocalDate.parse(row.getString("date")) }
                if (table=="qada_config") require(row.getLong("id")==0L)
                if (row.has("prayer")) require(row.getString("prayer") in if(table.startsWith("qada")) setOf("FAJR","DHUHR","ASR","MAGHRIB","ISHA","WITR") else com.kamalahmed.prayerapp.core.model.Prayer.entries.map { it.name }.toSet())
                if (table=="prayer_log") require(row.getString("status") in setOf("ON_TIME","LATE","MISSED"))
                if (table=="nafl_log") for (k in listOf("countSource","pagesSource","minutesSource")) require(row.getString(k) in setOf("","manual","hafezi")) { L.s(R.string.backup_codec_invalid, table.toString(), k) }
                if (table=="nafl_item") {
                    require(row.getString("type") in setOf("CHECKBOX","COUNTER"))
                    require(row.getString("group") in setOf("SUNNAH","WORSHIP"))
                    require(row.getString("id").matches(Regex("[A-Za-z0-9_-]{1,80}")))
                    require(row.getString("name").isNotBlank() && row.getString("name").length<=100)
                }
                for (key in listOf("witr","reminder","setupDone","baseline","enabled","alarmSound")) if(row.has(key)) require(row.getInt(key) in 0..1)
                for (key in listOf("minute","reminderMinute")) if(row.has(key)) require(row.getInt(key) in 0..1439)
                val pk=when(table) { "prayer_log" -> "${row.getString("date")}/${row.getString("prayer")}"; "nafl_log" -> "${row.getString("date")}/${row.getString("itemId")}"; "qada_debt" -> row.getString("prayer"); else -> row.get("id").toString() }
                require(seen.add(pk)) { L.s(R.string.backup_codec_duplicate_record, table.toString()) }
            }
        }
        val itemIds=tables.getJSONArray("nafl_item").let { a -> (0 until a.length()).map { a.getJSONObject(it).getString("id") }.toSet() }
        tables.getJSONArray("nafl_log").let { a -> for(i in 0 until a.length()) require(a.getJSONObject(i).getString("itemId") in itemIds) { L.s(R.string.backup_codec_orphan_worship_log) } }
        require(root.optJSONObject("preferences") != null) { L.s(R.string.backup_codec_missing_preferences) }
        return root
    }

    private val tableNames = mapOf("prayer_log" to R.string.backup_table_prayer_log, "qada_debt" to R.string.backup_table_qada_debt, "qada_entry" to R.string.backup_table_qada_entry, "qada_config" to R.string.backup_table_qada_config, "nafl_item" to R.string.backup_table_nafl_item, "nafl_log" to R.string.backup_table_nafl_log, "quran_reminder" to R.string.backup_table_quran_reminder)

    fun summary(root: JSONObject): String {
        val tables=root.getJSONObject("tables")
        val dates=columns.keys.flatMap { t -> val a=tables.getJSONArray(t); (0 until a.length()).mapNotNull { a.getJSONObject(it).optString("date").takeIf(String::isNotEmpty) } }.sorted()
        fun day(d: String?) = d?.let { if (L.isBangla) L.date(LocalDate.parse(it), "d MMM yyyy") else it } ?: L.s(R.string.backup_summary_none)
        return L.s(R.string.backup_summary_version, L.n(root.getInt("databaseVersion")), L.n(root.getInt("formatVersion"))) + "\n" +
            columns.keys.joinToString("\n") { "${L.s(tableNames.getValue(it))}: ${L.n(tables.getJSONArray(it).length())}" } + "\n" +
            L.s(R.string.backup_summary_range, day(dates.firstOrNull()), day(dates.lastOrNull()))
    }
}
