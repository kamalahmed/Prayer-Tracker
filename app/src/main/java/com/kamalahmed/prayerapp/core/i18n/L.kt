package com.kamalahmed.prayerapp.core.i18n

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.LocaleList
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import com.kamalahmed.prayerapp.R
import java.io.File
import java.text.NumberFormat
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle
import java.time.temporal.TemporalAccessor
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import javax.xml.parsers.DocumentBuilderFactory

/** The language choice stored in settings and backups. [key] is locale-independent. */
enum class AppLanguage(val key: String) {
    SYSTEM("system"), ENGLISH("en"), BANGLA("bn");

    companion object {
        val DEFAULT = ENGLISH
        fun fromKey(key: String?): AppLanguage = entries.firstOrNull { it.key == key } ?: DEFAULT
        fun isValid(key: String?) = entries.any { it.key == key }

        /** Maps an Android per-app locale list (empty = follow system) back to a choice. */
        fun fromTags(tags: String?): AppLanguage {
            val first = tags.orEmpty().substringBefore(',').trim()
            if (first.isEmpty()) return SYSTEM
            return if (Locale.forLanguageTag(first).language == "bn") BANGLA else ENGLISH
        }
    }

    val tags: String get() = when (this) { SYSTEM -> ""; ENGLISH -> "en"; BANGLA -> "bn-BD" }
}

/**
 * Process-wide access to the app's strings in the chosen language. Works from Compose, view models,
 * notifications and widgets alike, independent of the context those happen to hold.
 */
object L {
    val BANGLA: Locale = Locale.forLanguageTag("bn-BD")

    @Volatile private var resources: Resources? = null
    @Volatile private var active: Locale = Locale.ENGLISH
    @Volatile var choice: AppLanguage = AppLanguage.DEFAULT
        private set
    private val formatters = ConcurrentHashMap<String, DateTimeFormatter>()

    val isBangla: Boolean get() = active.language == "bn"

    /** Locale for numbers and dates: bn-BD for Bangla, otherwise the previous behaviour (system default). */
    val locale: Locale get() = if (isBangla) BANGLA else Locale.getDefault().let { if (it.language == "bn") Locale.ENGLISH else it }

    fun resolve(choice: AppLanguage, system: Locale): Locale = when (choice) {
        AppLanguage.ENGLISH -> Locale.ENGLISH
        AppLanguage.BANGLA -> BANGLA
        AppLanguage.SYSTEM -> if (system.language == "bn") BANGLA else Locale.ENGLISH
    }

    fun systemLocale(): Locale = runCatching { Resources.getSystem().configuration.locales[0] }.getOrNull() ?: Locale.ENGLISH

    /** Switches the strings served by [s] and [p]. */
    fun apply(context: Context, choice: AppLanguage, system: Locale = systemLocale()) {
        val target = resolve(choice, system)
        resources = localized(context, target).resources
        this.choice = choice
        active = target
        formatters.clear()
    }

    fun localized(context: Context, locale: Locale = active): Context {
        val config = Configuration(context.resources.configuration)
        config.setLocales(LocaleList(locale))
        return context.createConfigurationContext(config)
    }

    /** Test hook: back to English without an Android context. */
    fun reset() { resources = null; active = Locale.ENGLISH; choice = AppLanguage.DEFAULT; formatters.clear() }

    fun s(@StringRes id: Int): String = try {
        resources?.getString(id) ?: Fallback.string(id)
    } catch (e: Exception) { "" }

    fun s(@StringRes id: Int, vararg args: Any?): String = format(s(id), args)

    fun p(@PluralsRes id: Int, count: Int, vararg args: Any?): String =
        format(rawPlural(id, count), if (args.isEmpty()) arrayOf(count) else args)

    fun rawPlural(@PluralsRes id: Int, count: Int): String = try {
        resources?.getQuantityString(id, count) ?: Fallback.plural(id, count)
    } catch (e: Exception) { "" }

    private fun format(raw: String, args: Array<out Any?>): String = try {
        String.format(if (isBangla) BANGLA else Locale.US, raw, *args)
    } catch (e: Exception) { raw }

    /** Display text for a value placed into a sentence; numbers get the active digits. */
    fun arg(value: Any?): String = when (value) {
        is Int -> n(value)
        is Long -> n(value)
        is Double, is Float -> digits(value.toString())
        else -> value.toString()
    }

    /** Plain integer/number in the active digits. */
    fun n(value: Number): String = if (isBangla) digits(value.toString()) else value.toString()
    fun n(value: Int): String = if (isBangla) digits(value.toString()) else value.toString()
    fun n(value: Long): String = if (isBangla) digits(value.toString()) else value.toString()

    /** Grouped integer, e.g. 12,345 / ১২,৩৪৫. */
    fun grouped(value: Long): String = NumberFormat.getIntegerInstance(locale).format(value)

    /** printf-style number formatting in the active digits. */
    fun f(pattern: String, vararg args: Any?): String = try {
        if (isBangla) String.format(BANGLA, pattern, *args) else String.format(locale, pattern, *args)
    } catch (e: Exception) { pattern }

    /** Replaces ASCII digits with Bangla digits when Bangla is active. Display only. */
    fun digits(text: String): String {
        if (!isBangla) return text
        val sb = StringBuilder(text.length)
        for (c in text) sb.append(if (c in '0'..'9') ('০' + (c - '0')) else c)
        return sb.toString()
    }

    /** Normalises Bangla digits typed by the user back to ASCII before parsing. */
    fun ascii(text: String): String {
        if (text.none { it in '০'..'৯' }) return text
        val sb = StringBuilder(text.length)
        for (c in text) sb.append(if (c in '০'..'৯') ('0' + (c - '০')) else c)
        return sb.toString()
    }

    fun formatter(pattern: String): DateTimeFormatter = formatters.getOrPut(pattern) {
        try {
            val loc = locale
            val f = DateTimeFormatter.ofPattern(pattern, loc)
            if (isBangla) f.withDecimalStyle(DecimalStyle.of(BANGLA)) else f
        } catch (e: Exception) { DateTimeFormatter.ISO_LOCAL_DATE }
    }

    fun date(t: TemporalAccessor, pattern: String): String = try {
        formatter(pattern).format(t)
    } catch (e: Exception) { digits(t.toString()) }

    /** Used only by plain JVM unit tests, where no Android resources exist. */
    private object Fallback {
        private val strings = HashMap<String, String>()
        private val plurals = HashMap<String, Map<String, String>>()
        private val names = HashMap<Int, String>()
        @Volatile private var loaded = false

        @Synchronized private fun load() {
            if (loaded) return
            loaded = true
            runCatching {
                val file = listOf("src/main/res/values/strings.xml", "app/src/main/res/values/strings.xml").map(::File).first { it.isFile }
                val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
                val s = doc.getElementsByTagName("string")
                for (i in 0 until s.length) {
                    val e = s.item(i) as org.w3c.dom.Element
                    strings[e.getAttribute("name")] = unescape(e.textContent)
                }
                val p = doc.getElementsByTagName("plurals")
                for (i in 0 until p.length) {
                    val e = p.item(i) as org.w3c.dom.Element
                    val items = e.getElementsByTagName("item")
                    plurals[e.getAttribute("name")] = (0 until items.length).associate {
                        val it2 = items.item(it) as org.w3c.dom.Element
                        it2.getAttribute("quantity") to unescape(it2.textContent)
                    }
                }
                for (c in listOf(R.string::class.java, R.plurals::class.java)) c.fields.forEach { names[it.getInt(null)] = it.name }
            }
        }

        private fun unescape(v: String): String {
            val t = if (v.length >= 2 && v.startsWith('"') && v.endsWith('"')) v.substring(1, v.length - 1) else v
            val sb = StringBuilder()
            var i = 0
            while (i < t.length) {
                val c = t[i]
                if (c == '\\' && i + 1 < t.length) {
                    when (val nx = t[i + 1]) {
                        'n' -> sb.append('\n')
                        't' -> sb.append('\t')
                        'u' -> { sb.append(t.substring(i + 2, i + 6).toInt(16).toChar()); i += 4 }
                        else -> sb.append(nx)
                    }
                    i += 2
                } else { sb.append(c); i++ }
            }
            return sb.toString()
        }

        fun string(id: Int): String { if (!loaded) load(); return strings[names[id]].orEmpty() }
        fun plural(id: Int, count: Int): String {
            if (!loaded) load()
            val m = plurals[names[id]] ?: return ""
            return (if (count == 1) m["one"] else null) ?: m["other"].orEmpty()
        }
    }
}
