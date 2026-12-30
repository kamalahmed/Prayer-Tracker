package com.kamalahmed.prayerapp.phase27

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.kamalahmed.prayerapp.MainActivity
import com.kamalahmed.prayerapp.R
import com.kamalahmed.prayerapp.core.i18n.AppLanguage
import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.core.i18n.LanguageManager
import com.kamalahmed.prayerapp.core.safety.AppErrors
import com.kamalahmed.prayerapp.data.prayer.toCalcParams
import com.kamalahmed.prayerapp.data.settings.SettingsRepository
import com.kamalahmed.prayerapp.ui.OnboardedRule
import com.kamalahmed.prayerapp.ui.nav.TopDest
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.RunWith
import org.junit.runners.model.Statement
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.math.sqrt

/**
 * Widget Studio must show real widget content in both languages, not only the wallpaper gradient.
 * Renders are written under build/locale-renders for the contact sheet.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h780dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
abstract class WidgetStudioRenderTest(private val lang: AppLanguage) {
    private val compose = createAndroidComposeRule<MainActivity>()
    private val language = TestRule { base, _ ->
        object : Statement() {
            override fun evaluate() {
                val ctx = ApplicationProvider.getApplicationContext<Context>()
                runBlocking { SettingsRepository(ctx).update { it.copy(language = lang.key) } }
                LanguageManager.set(ctx, lang)
                try { base.evaluate() } finally {
                    runBlocking { SettingsRepository(ctx).update { it.copy(language = "en") } }
                    LanguageManager.set(ctx, AppLanguage.ENGLISH)
                    L.reset()
                }
            }
        }
    }
    @get:Rule val chain: RuleChain = RuleChain.outerRule(OnboardedRule()).around(language).around(compose)

    private fun settle(ms: Long = 2_000) { compose.waitForIdle(); compose.mainClock.advanceTimeBy(ms); compose.waitForIdle() }
    private fun click(text: String) {
        compose.waitUntil(15_000) { compose.onAllNodes(hasText(text) and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
        val n = compose.onAllNodes(hasText(text) and hasClickAction()).onFirst()
        runCatching { n.performScrollTo() }
        n.performClick(); settle()
    }

    private fun variance(b: Bitmap, left: Int, top: Int, right: Int, bottom: Int): Double {
        var n = 0; var sum = 0.0; var sum2 = 0.0
        for (y in top until bottom) for (x in left until right) {
            val c = b.getPixel(x, y)
            val v = ((c shr 16) and 0xff) + ((c shr 8) and 0xff) + (c and 0xff)
            sum += v; sum2 += v * v; n++
        }
        return if (n == 0) 0.0 else sum2 / n - (sum / n) * (sum / n)
    }

    @Test fun studioPreviewsShowWidgetContent() {
        AppErrors.latest.value = null
        settle()
        click(TopDest.SETTINGS.label)
        val title = L.s(R.string.settings_widget_studio)
        compose.onAllNodes(hasScrollAction()).onFirst().performScrollToNode(hasText(title) and hasClickAction())
        click(title)
        // Serialized Glance previews need time for every kind.
        settle(8_000); settle(4_000)
        val root = compose.activity.window.decorView
        val b = Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888)
        compose.runOnUiThread { root.draw(Canvas(b)) }
        val dir = File(System.getProperty("prayer.locale.renders", "build/locale-renders")).apply { mkdirs() }
        File(dir, "${lang.key}_11_widget_studio.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        // First preview card area (below the intro text). A wallpaper-only gradient is smooth; real widgets add text/icons.
        val v = variance(b, 40, 220, b.width - 40, 520)
        assertTrue("$lang studio preview looks empty (variance=$v)", v > 2_500)
        assertNull(AppErrors.latest.value)
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h780dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class EnglishWidgetStudioRenderTest : WidgetStudioRenderTest(AppLanguage.ENGLISH)

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h780dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BanglaWidgetStudioRenderTest : WidgetStudioRenderTest(AppLanguage.BANGLA)

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WidgetPreviewBitmapTest {
    private val app = ApplicationProvider.getApplicationContext<Context>()
    @org.junit.After fun reset() = L.reset()

    @Test fun everyKindProducesNonFlatBitmapInBothLanguages() = kotlinx.coroutines.runBlocking {
        val settings = com.kamalahmed.prayerapp.data.settings.AppSettings()
        val data = com.kamalahmed.prayerapp.widget.WidgetData.build(
            com.kamalahmed.prayerapp.core.prayer.PrayerSchedule(settings.toCalcParams()),
            settings,
            emptyMap(),
            java.time.ZonedDateTime.parse("2026-12-30T10:00:00+04:00[Asia/Dubai]"),
        )
        for (lang in listOf(AppLanguage.ENGLISH, AppLanguage.BANGLA)) {
            L.apply(app, lang)
            for (kind in com.kamalahmed.prayerapp.widget.WidgetKind.entries) {
                val bmp = com.kamalahmed.prayerapp.widget.WidgetPreviewRenderer.bitmap(
                    app, kind, com.kamalahmed.prayerapp.widget.WidgetStyle.defaults(kind), data,
                    com.kamalahmed.prayerapp.widget.previewSize(kind),
                )
                val seen = HashSet<Int>()
                for (y in 0 until bmp.height step 4) for (x in 0 until bmp.width step 4) seen.add(bmp.getPixel(x, y))
                assertTrue("$lang $kind flat bitmap colors=${seen.size}", seen.size > 8)
            }
        }
    }
}
