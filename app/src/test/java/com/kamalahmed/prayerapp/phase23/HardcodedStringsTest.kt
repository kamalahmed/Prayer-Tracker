package com.kamalahmed.prayerapp.phase23

import org.junit.Assert.*
import org.junit.Test
import java.io.File

/**
 * Guard against new hardcoded UI text: user-facing strings belong in res/values/strings.xml (and values-bn).
 * Flags English-looking literals passed straight to UI and notification APIs.
 */
class HardcodedStringsTest {
    private val uiCall = Regex("""(?:\bText|\bListRow|\bSectionHeader|\bSwitchRow|\bStepperRow|\bSliderRow|\bSubScreen|\bPanel|\bPill|\bToast\.makeText\([^,]+,|contentDescription\s*=|subtitle\s*=|title\s*=|\.setContentTitle|\.setContentText|\.addAction\([^,]+,|NotificationChannel\([^,]+,|description\s*=|showSnackbar|AppErrors\.report|UpdateState\.Error|baseNotification\([^,]+,[^,]+,)\s*\(?\s*"""")

    private fun looksLikeWords(literal: String) = Regex("[A-Za-z]{2,}").containsMatchIn(literal)

    /** Reads a Kotlin string literal starting after its opening quote, dropping $x and ${...} templates. */
    private fun literalAt(line: String, start: Int): Pair<String, Int> {
        val out = StringBuilder()
        var i = start
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' -> return out.toString() to i + 1
                c == '\\' -> { out.append(' '); i += 2 }
                c == '$' && line.getOrNull(i + 1) == '{' -> {
                    var depth = 1; i += 2
                    while (i < line.length && depth > 0) {
                        when (line[i]) {
                            '"' -> { i = literalAt(line, i + 1).second; continue }
                            '{' -> depth++
                            '}' -> depth--
                        }
                        i++
                    }
                }
                c == '$' && line.getOrNull(i + 1)?.isLetter() == true -> { i++; while (i < line.length && (line[i].isLetterOrDigit() || line[i] == '_')) i++ }
                else -> { out.append(c); i++ }
            }
        }
        return out.toString() to i
    }

    fun offenders(source: String): List<String> = source.lineSequence().filterNot { it.trimStart().startsWith("//") || it.trimStart().startsWith("*") }
        .flatMap { line -> uiCall.findAll(line).map { literalAt(line, it.range.last + 1).first } }.filter(::looksLikeWords).toList()

    @Test fun noHardcodedUiStrings() {
        val root = File("src/main/java/com/kamalahmed/prayerapp")
        val found = root.walkTopDown().filter { it.extension == "kt" }.flatMap { f ->
            offenders(f.readText()).map { "${f.relativeTo(root)}: \"$it\"" }
        }.toList()
        assertTrue("Move these to strings.xml:\n" + found.joinToString("\n"), found.isEmpty())
    }

    @Test fun detectorCatchesNewLiterals() {
        assertEquals(listOf("Hello there"), offenders("""Text("Hello there")"""))
        assertEquals(listOf("Close"), offenders("""Icon(x, contentDescription = "Close")"""))
        assertTrue(offenders("""Text("${'$'}{d.format(L.formatter("EEE"))} · ${'$'}n")""").isEmpty())
        assertTrue(offenders("""Text(L.s(R.string.app_name)); Text("${'$'}n")""").isEmpty())
    }

    @Test fun layoutsUseStringResources() {
        File("src/main/res/layout").listFiles().orEmpty().forEach { f ->
            val bad = Regex("""android:(?:text|contentDescription)="([^@"][^"]*)"""").findAll(f.readText()).map { it.groupValues[1] }.filter(::looksLikeWords).toList()
            assertTrue("${f.name}: $bad", bad.isEmpty())
        }
    }
}
