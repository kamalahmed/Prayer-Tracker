package com.kamalahmed.prayerapp.phase25

import org.junit.Assert.*
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** Guards against Bangla translations that stop before their last word. */
class BanglaTruncationTest {
    private fun load(dir: String): Map<String, String> {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File("src/main/res/$dir/strings.xml"))
        val out = linkedMapOf<String, String>()
        val s = doc.getElementsByTagName("string")
        for (i in 0 until s.length) (s.item(i) as Element).let { out[it.getAttribute("name")] = it.textContent.trim('"') }
        val p = doc.getElementsByTagName("plurals")
        for (i in 0 until p.length) {
            val e = p.item(i) as Element
            val items = e.getElementsByTagName("item")
            for (j in 0 until items.length) (items.item(j) as Element).let { out["${e.getAttribute("name")}.${it.getAttribute("quantity")}"] = it.textContent.trim('"') }
        }
        return out
    }

    private val en = load("values")
    private val bn = load("values-bn")
    private val holder = Regex("%\\d+\\$[sd]")

    private val connectors = setOf("ও", "এবং", "বা", "অথবা", "কিন্তু", "যে", "আর")
    private val dangling = setOf("সব", "শুধু", "পরবর্তী", "চলমান", "প্রতিটি", "একটি", "নতুন", "বর্তমান", "সেরা")
    /** Nouns that simply end in র and are not possessives. */
    private val nouns = setOf("রিমাইন্ডার", "বছর", "কাউন্টার", "আকার", "বিতর", "যিকির", "দরকার", "ফজর", "যোহর", "আসর", "বার",
        "ট্র্যাকার", "পর", "ফোল্ডার", "ক্যালেন্ডার", "ভেক্টর", "ম্যাগনেটোমিটার", "হাজার", "কাতার", "সফর", "ফিতর", "সুর",
        "ইস্তিগফার", "আকবার", "পুনরুদ্ধার", "পরিসর", "বর্গাকার", "সেন্সর")
    /** Deliberately compact translations. */
    private val compact = setOf("hijri_month_11", "hijri_month_12", "nafl_item_salawat", "nafl_worship_items")

    private fun problem(key: String, english: String, bangla: String): String? {
        val b = bangla.trim()
        val e = english.trim()
        if (b.endsWith("+") && !e.endsWith("+")) return "ends with +"
        val words = b.split(Regex("\\s+"))
        val last = words.last()
        val enWords = Regex("[A-Za-z0-9]+").findAll(e.replace(holder, "X")).count()
        val shorter = words.size < enWords
        if (last in connectors) return "ends with connector $last"
        if (last.endsWith("ের") || last.endsWith("-র")) return "ends with possessive $last"
        if (shorter && last.endsWith("র") && last !in nouns) return "ends with possessive $last"
        if (shorter && last in dangling) return "ends with dangling $last"
        if (key !in compact && e.length > 12 && b.length < e.length * 0.4) return "much shorter than English"
        return null
    }

    @Test fun noBanglaStringLooksTruncated() {
        val bad = en.mapNotNull { (k, v) -> problem(k, v, bn.getValue(k))?.let { "$k: $it (${bn.getValue(k)})" } }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    @Test fun detectorCatchesCutOffTranslations() {
        val cut = listOf(
            "Next prayer with live countdown" to "পরবর্তী নামাজ ও চলমান",
            "Start time" to "শুরুর",
            "Iqamah time" to "ইকামতের",
            "Adhan + Iqamah" to "আযান +",
            "Above tick" to "টিকের",
            "Next + streak" to "পরবর্তী +",
            "All prayers" to "সব",
            "Next prayer" to "পরবর্তী",
            "Minimal text" to "শুধু",
            "Adhan and iqamah" to "আযান ও",
        )
        cut.forEach { (e, b) -> assertNotNull(b, problem("x", e, b)) }
        assertNull(problem("x", "Start time", "শুরুর সময়"))
        assertNull(problem("x", "Quran reading reminders", "কুরআন তিলাওয়াতের রিমাইন্ডার"))
    }

    @Test fun reportedStringsAreComplete() {
        val expected = mapOf(
            "widget_desc_next" to "পরবর্তী নামাজ ও চলমান কাউন্টডাউন",
            "widget_customize" to "উইজেট সাজান",
            "widget_iqamah" to "আযান + ইকামত",
            "widget_start_time" to "শুরুর সময়",
            "widget_iqamah_time" to "ইকামতের সময়",
            "widget_above_tick" to "টিকের ওপরে",
            "widget_below_tick" to "টিকের নিচে",
            "widget_follow_app" to "অ্যাপ অনুযায়ী",
            "widget_kind_next_prayer" to "পরবর্তী নামাজ",
            "widget_kind_all_prayers" to "সব নামাজ",
            "widget_kind_next_streak" to "পরবর্তী নামাজ + ধারাবাহিকতা",
            "widget_desc_minimal" to "শুধু পরবর্তী নামাজ, লেখা আকারে",
            "widget_kind_minimal_text" to "মিনিমাল লেখা",
            "widget_light" to "লাইট",
        )
        expected.forEach { (k, v) -> assertEquals(k, v, bn[k]) }
    }

    @Test fun amPmAndHijriWording() {
        assertEquals("am", bn["time_am"]); assertEquals("pm", bn["time_pm"])
        assertEquals("am", bn["time_am_upper"]); assertEquals("pm", bn["time_pm_upper"])
        bn.forEach { (k, v) ->
            assertFalse(k, v.contains("পূর্বাহ্ণ") || v.contains("অপরাহ্ণ") || v.contains("এএম") || v.contains("পিএম"))
            assertFalse(k, v.contains("হিজরি দিন"))
        }
        en.filter { Regex("hijri (day|date)", RegexOption.IGNORE_CASE).containsMatchIn(it.value) }.keys.forEach {
            assertTrue(it, bn.getValue(it).contains("হিজরি তারিখ"))
        }
    }
}
