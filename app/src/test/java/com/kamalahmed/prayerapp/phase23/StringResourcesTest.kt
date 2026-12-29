package com.kamalahmed.prayerapp.phase23

import org.junit.Assert.*
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** Every English string has a Bangla translation with the same placeholders. */
class StringResourcesTest {
    private data class Res(val strings: Map<String, String>, val plurals: Map<String, Map<String, String>>)

    private fun load(dir: String): Res {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File("src/main/res/$dir/strings.xml"))
        val s = doc.getElementsByTagName("string")
        val strings = (0 until s.length).map { s.item(it) as Element }.associate { it.getAttribute("name") to it.textContent }
        assertEquals("duplicate string names in $dir", s.length, strings.size)
        val p = doc.getElementsByTagName("plurals")
        val plurals = (0 until p.length).map { p.item(it) as Element }.associate { e ->
            val items = e.getElementsByTagName("item")
            e.getAttribute("name") to (0 until items.length).map { items.item(it) as Element }.associate { it.getAttribute("quantity") to it.textContent }
        }
        return Res(strings, plurals)
    }

    private val en = load("values")
    private val bn = load("values-bn")
    private fun holders(v: String) = Regex("%\\d+\\$[sd]").findAll(v).map { it.value }.sorted().toList()

    @Test fun everyEnglishKeyHasBangla() {
        assertEquals("missing Bangla strings", emptySet<String>(), en.strings.keys - bn.strings.keys)
        assertEquals("extra Bangla strings", emptySet<String>(), bn.strings.keys - en.strings.keys)
        assertEquals("missing Bangla plurals", emptySet<String>(), en.plurals.keys - bn.plurals.keys)
        assertEquals("extra Bangla plurals", emptySet<String>(), bn.plurals.keys - en.plurals.keys)
        bn.strings.forEach { (k, v) -> assertTrue("$k is empty", v.isNotBlank()) }
    }

    @Test fun placeholdersMatch() {
        en.strings.forEach { (k, v) ->
            val b = bn.strings.getValue(k)
            assertEquals("placeholders of $k", holders(v), holders(b))
            assertEquals("percent escapes of $k", v.split("%%").size, b.split("%%").size)
        }
    }

    @Test fun pluralsAreComplete() {
        en.plurals.forEach { (k, items) ->
            val b = bn.plurals.getValue(k)
            assertTrue("$k needs one and other", "one" in items && "other" in items)
            assertEquals("quantities of $k", items.keys, b.keys)
            items.forEach { (q, v) -> assertEquals("placeholders of $k/$q", holders(v), holders(b.getValue(q))) }
        }
    }

    @Test fun islamicTermsUseBangladeshiSpelling() {
        val expected = mapOf("prayer_fajr" to "ফজর", "prayer_dhuhr" to "যোহর", "prayer_asr" to "আসর", "prayer_maghrib" to "মাগরিব",
            "prayer_isha" to "এশা", "prayer_jumuah" to "জুমআ", "prayer_sunrise" to "সূর্যোদয়", "nafl_item_tahajjud" to "তাহাজ্জুদ",
            "tab_qada" to "কাযা", "tab_nafl" to "নফল", "kpi_sunnah" to "সুন্নত", "kpi_fard" to "ফরজ", "settings_iqama" to "ইকামত",
            "qibla_title" to "কিবলা", "tasbih_activity_tasbih" to "তাসবিহ", "kpi_dhikr" to "যিকির", "nafl_item_salawat" to "দরুদ",
            "nafl_item_istighfar" to "ইস্তিগফার", "kpi_quran" to "কুরআন", "nafl_item_ruqyah" to "রুকইয়াহ",
            "qibla_aligned" to "আপনি কিবলার দিকে মুখ করে আছেন")
        expected.forEach { (k, v) -> assertEquals(k, v, bn.strings[k]) }
        assertTrue(bn.strings.getValue("start_time_set_from_the_masjid_s").contains("মসজিদ"))
    }

    @Test fun localeConfigListsBothLanguages() {
        val cfg = File("src/main/res/xml/locales_config.xml").readText()
        assertTrue(cfg.contains("\"en\"") && cfg.contains("\"bn-BD\""))
        assertTrue(File("src/main/AndroidManifest.xml").readText().contains("android:localeConfig=\"@xml/locales_config\""))
    }
}
