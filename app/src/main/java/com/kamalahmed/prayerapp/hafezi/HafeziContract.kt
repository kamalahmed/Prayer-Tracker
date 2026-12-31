package com.kamalahmed.prayerapp.hafezi

import android.net.Uri
import java.time.LocalDate

/** The agreed read-only contract with Hafezi Quran. See docs/HAFEZI_SYNC_CONTRACT.md. */
object HafeziContract {
    const val PACKAGE = "com.kamalahmed.hafeziquran"
    const val AUTHORITY = "com.kamalahmed.hafeziquran.readingstats"
    /** SHA-256 of Hafezi Quran's signing certificate (lowercase hex). */
    const val CERT_SHA256 = "00a5c0057d93be99ee557a8cd8524f35118ea5fd648784323d527a587e63e1e3"
    const val SCHEMA_VERSION = 1
    const val MAX_QUERY_DAYS = 400
    const val ROLLING_DAYS = 30
    const val BACKFILL_DAYS = 365

    const val COL_DATE = "date"
    const val COL_READING_MS = "reading_ms"
    const val COL_PAGES = "pages"
    const val COL_UPDATED_AT = "updated_at"
    const val COL_SCHEMA_VERSION = "schema_version"
    const val COL_SHARING_ENABLED = "sharing_enabled"

    val DAYS_URI: Uri = Uri.parse("content://$AUTHORITY/days")
    val META_URI: Uri = Uri.parse("content://$AUTHORITY/meta")

    fun daysUri(from: LocalDate, to: LocalDate): Uri = DAYS_URI.buildUpon()
        .appendQueryParameter("from", from.toString())
        .appendQueryParameter("to", to.toString())
        .build()
}

/** Result of checking whether Hafezi can be read. */
enum class HafeziStatus {
    /** Not checked yet. */
    UNKNOWN,
    /** Sync switched off by the user. */
    OFF,
    NOT_INSTALLED,
    /** Installed, but its signing certificate is not the expected Hafezi certificate. */
    VERIFICATION_FAILED,
    /** Installed and verified, but it has no reading-stats provider (older Hafezi). */
    PROVIDER_MISSING,
    SHARING_OFF,
    /** Hafezi refused the query (SecurityException). */
    ACCESS_DENIED,
    /** schema_version is not 1. */
    UNSUPPORTED_SCHEMA,
    /** Last read succeeded. */
    CONNECTED,
    /** Any other failure (I/O, malformed data). */
    ERROR,
}

data class HafeziDay(val date: LocalDate, val readingMs: Long, val pages: Int, val updatedAt: Long)

sealed class HafeziRead {
    data class Ok(val days: List<HafeziDay>) : HafeziRead()
    data class Failed(val status: HafeziStatus) : HafeziRead()
}
