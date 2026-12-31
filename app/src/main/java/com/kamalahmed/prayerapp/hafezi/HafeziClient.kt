package com.kamalahmed.prayerapp.hafezi

import android.content.Context
import android.database.Cursor
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Reads Hafezi Quran's reading stats. Every call verifies the installed app first and never throws. */
class HafeziClient(
    private val context: Context,
    private val verifier: HafeziVerifier = HafeziVerifier(context),
) {
    /** Verifies Hafezi, reads /meta and then /days for [from]..[to] (inclusive). */
    fun read(from: LocalDate, to: LocalDate): HafeziRead {
        try {
            when (verifier.check()) {
                HafeziVerifier.Result.NOT_INSTALLED -> return HafeziRead.Failed(HafeziStatus.NOT_INSTALLED)
                HafeziVerifier.Result.WRONG_CERT -> return HafeziRead.Failed(HafeziStatus.VERIFICATION_FAILED)
                HafeziVerifier.Result.PROVIDER_MISSING -> return HafeziRead.Failed(HafeziStatus.PROVIDER_MISSING)
                HafeziVerifier.Result.OK -> Unit
            }
            val meta = readMeta()
            if (meta is HafeziRead.Failed) return meta
            return readDays(from, to)
        } catch (e: SecurityException) {
            return HafeziRead.Failed(HafeziStatus.ACCESS_DENIED)
        } catch (e: IllegalArgumentException) {
            // Hafezi rejects a bad range this way. We always send both dates and at most 400 days, so this is unexpected.
            android.util.Log.w("HafeziSync", "Hafezi rejected the query", e)
            return HafeziRead.Failed(HafeziStatus.ERROR)
        } catch (e: Exception) {
            return HafeziRead.Failed(HafeziStatus.ERROR)
        } catch (e: LinkageError) {
            return HafeziRead.Failed(HafeziStatus.ERROR)
        }
    }

    private fun readMeta(): HafeziRead {
        val cursor = try {
            context.contentResolver.query(HafeziContract.META_URI, null, null, null, null)
        } catch (e: SecurityException) {
            return HafeziRead.Failed(HafeziStatus.ACCESS_DENIED)
        } catch (e: IllegalArgumentException) {
            return HafeziRead.Failed(HafeziStatus.ERROR)
        } ?: return HafeziRead.Failed(HafeziStatus.PROVIDER_MISSING)
        cursor.use { c ->
            val sv = c.getColumnIndex(HafeziContract.COL_SCHEMA_VERSION)
            val se = c.getColumnIndex(HafeziContract.COL_SHARING_ENABLED)
            if (sv < 0 || se < 0 || !c.moveToFirst()) return HafeziRead.Failed(HafeziStatus.UNSUPPORTED_SCHEMA)
            val schema = c.getLong(sv)
            if (schema != HafeziContract.SCHEMA_VERSION.toLong()) return HafeziRead.Failed(HafeziStatus.UNSUPPORTED_SCHEMA)
            if (c.getLong(se) != 1L) return HafeziRead.Failed(HafeziStatus.SHARING_OFF)
        }
        return HafeziRead.Ok(emptyList())
    }

    private fun readDays(from: LocalDate, to: LocalDate): HafeziRead {
        if (to.isBefore(from)) return HafeziRead.Ok(emptyList())
        val out = LinkedHashMap<LocalDate, HafeziDay>()
        // Split long ranges so no single query exceeds the 400-day contract limit.
        var start = from
        while (!start.isAfter(to)) {
            val end = minOf(start.plusDays(HafeziContract.MAX_QUERY_DAYS - 1L), to)
            val cursor = try {
                context.contentResolver.query(HafeziContract.daysUri(start, end), null, null, null, null)
            } catch (e: SecurityException) {
                return HafeziRead.Failed(HafeziStatus.ACCESS_DENIED)
            } catch (e: IllegalArgumentException) {
                return HafeziRead.Failed(HafeziStatus.ERROR)
            } ?: return HafeziRead.Failed(HafeziStatus.PROVIDER_MISSING)
            cursor.use { c -> parse(c, start, end, out) }
            start = end.plusDays(1)
        }
        return HafeziRead.Ok(out.values.sortedBy { it.date })
    }

    private fun parse(c: Cursor, from: LocalDate, to: LocalDate, out: MutableMap<LocalDate, HafeziDay>) {
        val di = c.getColumnIndex(HafeziContract.COL_DATE)
        val mi = c.getColumnIndex(HafeziContract.COL_READING_MS)
        val pi = c.getColumnIndex(HafeziContract.COL_PAGES)
        val ui = c.getColumnIndex(HafeziContract.COL_UPDATED_AT)
        if (di < 0 || mi < 0 || pi < 0) return
        while (c.moveToNext()) {
            val raw = c.getString(di) ?: continue
            if (!DATE.matches(raw)) continue
            val date = try { LocalDate.parse(raw, DateTimeFormatter.ISO_LOCAL_DATE) } catch (e: Exception) { continue }
            // The date string is a local calendar day in Hafezi; it is used as-is, never shifted by time zone.
            if (date.isBefore(from) || date.isAfter(to)) continue
            val ms = if (c.isNull(mi)) 0L else c.getLong(mi).coerceIn(0L, 86_400_000L * 2)
            val pages = if (c.isNull(pi)) 0 else c.getLong(pi).coerceIn(0L, 10_000L).toInt()
            val updated = if (ui < 0 || c.isNull(ui)) 0L else c.getLong(ui)
            val prev = out[date]
            out[date] = if (prev == null) HafeziDay(date, ms, pages, updated)
            else HafeziDay(date, maxOf(prev.readingMs, ms), maxOf(prev.pages, pages), maxOf(prev.updatedAt, updated))
        }
    }

    private companion object {
        val DATE = Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}")
    }
}
