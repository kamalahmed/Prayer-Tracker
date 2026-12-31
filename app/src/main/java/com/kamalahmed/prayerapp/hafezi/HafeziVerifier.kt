package com.kamalahmed.prayerapp.hafezi

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.security.MessageDigest

/** Checks that the installed Hafezi Quran is the genuine app before any query is sent to it. */
class HafeziVerifier(
    private val context: Context,
    private val expectedSha256: String = HafeziContract.CERT_SHA256,
) {
    enum class Result { OK, NOT_INSTALLED, WRONG_CERT, PROVIDER_MISSING }

    fun check(): Result = try {
        val pm = context.packageManager
        val certs = certificates(pm) ?: return Result.NOT_INSTALLED
        if (!matches(certs, expectedSha256)) Result.WRONG_CERT
        else if (!providerPresent(pm)) Result.PROVIDER_MISSING
        else Result.OK
    } catch (e: Exception) {
        Result.WRONG_CERT
    }

    /** Current signer(s), plus the rotation history for a single signer. Null when not installed/visible. */
    @Suppress("DEPRECATION")
    private fun certificates(pm: PackageManager): List<ByteArray>? = try {
        if (Build.VERSION.SDK_INT >= 28) {
            val info = pm.getPackageInfo(HafeziContract.PACKAGE, PackageManager.GET_SIGNING_CERTIFICATES)
            val si = info.signingInfo
            // Some environments do not fill signingInfo; the legacy signatures are the same certificates.
            if (si == null) legacy(pm)
            else if (si.hasMultipleSigners()) si.apkContentsSigners.orEmpty().map { it.toByteArray() }
            else si.signingCertificateHistory.orEmpty().ifEmpty { si.apkContentsSigners.orEmpty() }.map { it.toByteArray() }
        } else {
            legacy(pm)
        }
    } catch (e: PackageManager.NameNotFoundException) {
        null
    }

    @Suppress("DEPRECATION")
    private fun legacy(pm: PackageManager): List<ByteArray> =
        pm.getPackageInfo(HafeziContract.PACKAGE, PackageManager.GET_SIGNATURES).signatures.orEmpty().map { it.toByteArray() }

    private fun providerPresent(pm: PackageManager): Boolean = try {
        val pi = pm.resolveContentProvider(HafeziContract.AUTHORITY, 0)
        pi != null && pi.packageName == HafeziContract.PACKAGE
    } catch (e: Exception) {
        false
    }

    companion object {
        fun sha256Hex(bytes: ByteArray): String =
            MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

        /** True when any certificate of the installed app has the expected digest. */
        fun matches(certs: List<ByteArray>, expectedSha256: String): Boolean {
            if (certs.isEmpty()) return false
            val want = expectedSha256.lowercase()
            return certs.any { MessageDigest.isEqual(sha256Hex(it).toByteArray(), want.toByteArray()) }
        }
    }
}
