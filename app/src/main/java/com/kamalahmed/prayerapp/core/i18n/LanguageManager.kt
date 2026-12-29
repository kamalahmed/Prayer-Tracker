package com.kamalahmed.prayerapp.core.i18n

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.kamalahmed.prayerapp.core.safety.guard

/**
 * Keeps three copies of the language choice in step: settings (DataStore, backed up), a synchronous
 * SharedPreferences mirror for process start, and AppCompat/Android per-app locales.
 */
object LanguageManager {
    private const val TAG = "LanguageManager"
    private const val PREFS = "app_language"
    private const val KEY = "language"
    private const val APPLIED = "applied"

    /** True when Android's per-app language was changed while the app was not running. */
    @Volatile var pendingExternal = false
        private set
    @Volatile var onChanged: ((AppLanguage) -> Unit)? = null

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun stored(ctx: Context): AppLanguage = guard(TAG, "read") { AppLanguage.fromKey(prefs(ctx).getString(KEY, null)) } ?: AppLanguage.DEFAULT

    /** Call first thing in Application.onCreate. */
    fun init(ctx: Context) {
        guard(TAG, "init") {
            var choice = stored(ctx)
            pendingExternal = false
            val external = externalChange(ctx)
            if (external != null) {
                choice = external
                pendingExternal = true
                prefs(ctx).edit().putString(KEY, choice.key).putString(APPLIED, choice.key).apply()
            }
            L.apply(ctx, choice)
            push(ctx, choice)
        }
    }

    /** Android 13+: the user may change the app language in system settings. */
    private fun externalChange(ctx: Context): AppLanguage? {
        if (Build.VERSION.SDK_INT < 33) return null
        val applied = prefs(ctx).getString(APPLIED, null) ?: return null
        val lm = ctx.getSystemService(LocaleManager::class.java) ?: return null
        val now = AppLanguage.fromTags(lm.applicationLocales.toLanguageTags())
        return now.takeIf { it.key != applied }
    }

    /** Adopts a change made in Android's per-app language settings. Returns true when something changed. */
    fun syncFromSystem(ctx: Context): Boolean = guard(TAG, "sync") {
        val external = externalChange(ctx) ?: return@guard false
        prefs(ctx).edit().putString(KEY, external.key).putString(APPLIED, external.key).apply()
        L.apply(ctx, external)
        onChanged?.invoke(external)
        true
    } ?: false

    /** Re-resolves "System default" after the device language changed. */
    fun onSystemLocaleChanged(ctx: Context) {
        guard(TAG, "system locale") {
            if (syncFromSystem(ctx)) return@guard
            val choice = L.choice
            if (choice == AppLanguage.SYSTEM) {
                val before = L.isBangla
                L.apply(ctx, choice)
                if (before != L.isBangla) onChanged?.invoke(choice)
            }
        }
    }

    fun set(ctx: Context, choice: AppLanguage) {
        guard(TAG, "set") {
            val changed = choice != L.choice || prefs(ctx).getString(KEY, null) != choice.key
            prefs(ctx).edit().putString(KEY, choice.key).apply()
            L.apply(ctx, choice)
            push(ctx, choice)
            if (changed) onChanged?.invoke(choice)
        }
    }

    private fun push(ctx: Context, choice: AppLanguage) {
        val run = Runnable {
            guard(TAG, "apply locales") {
                val wanted = LocaleListCompat.forLanguageTags(choice.tags)
                if (Build.VERSION.SDK_INT >= 33) {
                    val lm = ctx.getSystemService(LocaleManager::class.java)
                    prefs(ctx).edit().putString(APPLIED, choice.key).apply()
                    if (lm != null && lm.applicationLocales.toLanguageTags() != wanted.toLanguageTags()) {
                        AppCompatDelegate.setApplicationLocales(wanted)
                        // AppCompat needs a live activity on 13+; at process start use the same system service directly.
                        if (lm.applicationLocales.toLanguageTags() != wanted.toLanguageTags())
                            lm.applicationLocales = android.os.LocaleList.forLanguageTags(choice.tags)
                    }
                } else if (AppCompatDelegate.getApplicationLocales().toLanguageTags() != wanted.toLanguageTags()) {
                    AppCompatDelegate.setApplicationLocales(wanted)
                }
            }
        }
        if (Looper.myLooper() == Looper.getMainLooper()) run.run() else Handler(Looper.getMainLooper()).post(run)
    }

    /** Applies a choice made inside the app through AppCompat, which recreates the open activities. */
    fun choose(ctx: Context, choice: AppLanguage) {
        guard(TAG, "choose") {
            prefs(ctx).edit().putString(KEY, choice.key).apply()
            if (Build.VERSION.SDK_INT >= 33) prefs(ctx).edit().putString(APPLIED, choice.key).apply()
            L.apply(ctx, choice)
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(choice.tags))
            onChanged?.invoke(choice)
        }
    }
}

/** Base for every activity so the chosen app language applies on all Android versions. */
abstract class LocalizedActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        LanguageManager.syncFromSystem(applicationContext)
        super.onCreate(savedInstanceState)
    }
}
