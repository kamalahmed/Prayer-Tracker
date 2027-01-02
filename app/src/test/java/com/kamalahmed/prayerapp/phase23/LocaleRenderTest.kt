package com.kamalahmed.prayerapp.phase23

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.ExperimentalGlanceRemoteViewsApi
import androidx.glance.appwidget.GlanceRemoteViews
import androidx.test.core.app.ApplicationProvider
import com.kamalahmed.prayerapp.MainActivity
import com.kamalahmed.prayerapp.R
import com.kamalahmed.prayerapp.alarm.AlarmActivity
import com.kamalahmed.prayerapp.core.i18n.AppLanguage
import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.core.i18n.LanguageManager
import com.kamalahmed.prayerapp.core.model.Prayer
import com.kamalahmed.prayerapp.core.prayer.PrayerSchedule
import com.kamalahmed.prayerapp.core.safety.AppErrors
import com.kamalahmed.prayerapp.data.prayer.toCalcParams
import com.kamalahmed.prayerapp.data.settings.AppSettings
import com.kamalahmed.prayerapp.data.settings.SettingsRepository
import com.kamalahmed.prayerapp.nafl.NaflDefaults
import com.kamalahmed.prayerapp.nafl.NaflLog
import com.kamalahmed.prayerapp.ui.OnboardedRule
import com.kamalahmed.prayerapp.ui.SeedTrackerRule
import com.kamalahmed.prayerapp.ui.nafl.TasbihActivity
import com.kamalahmed.prayerapp.ui.nav.TopDest
import com.kamalahmed.prayerapp.widget.*
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.RunWith
import org.junit.runners.model.Statement
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.ZoneId
import java.time.ZonedDateTime

private val outDir get() = File(System.getProperty("prayer.locale.renders", "build/locale-renders")).apply { mkdirs() }
private fun save(b: Bitmap, name: String) = File(outDir, "$name.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }

/** Renders the key screens in one language and records any clipped or ellipsized text. */
abstract class LocaleScreenRender(private val lang: AppLanguage) {
    private val compose: AndroidComposeTestRule<*, MainActivity> = createAndroidComposeRule<MainActivity>()
    private val language = TestRule { base, _ ->
        object : Statement() {
            override fun evaluate() {
                val ctx = ApplicationProvider.getApplicationContext<Context>()
                val repo = SettingsRepository(ctx)
                runBlocking { repo.update { it.copy(language = lang.key) } }
                LanguageManager.set(ctx, lang)
                try { base.evaluate() } finally {
                    runBlocking { repo.update { it.copy(language = "en") } }
                    LanguageManager.set(ctx, AppLanguage.ENGLISH)
                    L.reset()
                }
            }
        }
    }
    @get:Rule val chain: RuleChain = RuleChain.outerRule(OnboardedRule()).around(SeedTrackerRule()).around(language).around(compose)
    private val report = StringBuilder()

    private fun settle() { compose.waitForIdle(); compose.mainClock.advanceTimeBy(1_500); compose.waitForIdle() }
    private fun click(text: String) {
        compose.waitUntil(15_000) { compose.onAllNodes(hasText(text) and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
        val n = compose.onAllNodes(hasText(text) and hasClickAction()).onFirst()
        runCatching { n.performScrollTo() }
        n.performClick(); settle()
    }
    private fun await(id: Int) = compose.waitUntil(20_000) { compose.onAllNodesWithText(L.s(id), substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
    private fun back() { compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }; settle() }

    private fun walk(n: SemanticsNode, f: (SemanticsNode) -> Unit) { f(n); n.children.forEach { walk(it, f) } }

    private fun shot(name: String, activity: Activity = compose.activity) {
        settle()
        assertNull("error on $name: ${AppErrors.latest.value}", AppErrors.latest.value)
        val v = activity.window.decorView
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        compose.runOnUiThread {
            val canvas = Canvas(b)
            v.draw(canvas)
            // Dialogs and sheets live in their own windows; paint those on top.
            val windows = if (android.os.Build.VERSION.SDK_INT >= 29) android.view.inspector.WindowInspector.getGlobalWindowViews() else emptyList()
            windows.filter { it !== v && it.isShown && it.width > 0 && it.rootView.findViewById<View>(android.R.id.content) != null && it !== compose.activity.window.decorView }.forEach { w ->
                canvas.drawColor(0x99000000.toInt())
                canvas.save(); canvas.translate((b.width - w.width) / 2f, (b.height - w.height) / 2f); w.draw(canvas); canvas.restore()
            }
        }
        save(b, "${lang.key}_$name")
        compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach { root ->
            walk(root) { node ->
                val action = node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action ?: return@walk
                val results = mutableListOf<TextLayoutResult>()
                action(results)
                val r = results.firstOrNull() ?: return@walk
                val text = node.config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text } ?: return@walk
                val clipped = r.didOverflowHeight || (0 until r.lineCount).any { r.isLineEllipsized(it) } ||
                    (r.lineCount > 0 && r.getLineRight(0) > r.size.width + 2)
                if (clipped) report.appendLine("$name\t$text")
            }
        }
    }

    private fun secondary(name: String, cls: Class<out Activity>, intent: Intent) {
        val c = Robolectric.buildActivity(cls, intent).setup()
        try { shot(name, c.get()) } finally { c.pause().stop().destroy() }
        settle()
    }

    @Test fun keyScreensRender() {
        AppErrors.latest.value = null
        settle()
        assertEquals(lang, L.choice)
        assertEquals(lang == AppLanguage.BANGLA, L.isBangla)
        click(TopDest.PRAYERS.label); shot("01_prayers")
        if (lang == AppLanguage.BANGLA) {
            compose.waitUntil(15_000) { compose.onAllNodesWithText(Prayer.MAGHRIB.displayName, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
            assertTrue(compose.onAllNodesWithText(Prayer.MAGHRIB.abbr, useUnmergedTree = true).fetchSemanticsNodes().isEmpty())
        }
        click(TopDest.TIMES.label); shot("02_times")
        click(TopDest.STREAKS.label); await(R.string.history_title); shot("03_history")
        click(TopDest.PRAYERS.label); click(L.s(R.string.prayers_log_nafl)); await(R.string.nafl_daily_sunnah_2); shot("04_nafl"); back()
        click(L.s(R.string.prayers_log_qada)); await(R.string.qada_make_up_missed_prayers); shot("05_qada_setup")
        click(L.s(R.string.qada_yr, L.arg(1))); click(L.s(R.string.nafl_save)); await(R.string.qada_prayers_still_to_go); shot("06_qada"); back()
        click(TopDest.QIBLA.label); shot("07_qibla_help")
        click(L.s(R.string.qibla_got_it)); shot("08_qibla")
        click(TopDest.SETTINGS.label); shot("09_settings")
        val langTitle = L.s(R.string.language_title)
        compose.onAllNodes(hasScrollAction()).onFirst().performScrollToNode(hasText(langTitle) and hasClickAction())
        click(langTitle); await(R.string.language_system); shot("10_settings_language")
        click(L.s(R.string.backup_cancel))
        for ((id, name) in listOf(R.string.settings_widget_studio to "11_widget_studio", R.string.backup_backup_restore to "12_backup")) {
            compose.onAllNodes(hasScrollAction()).onFirst().performScrollToNode(hasText(L.s(id)) and hasClickAction())
            click(L.s(id)); shot(name); back()
        }
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        secondary("13_tasbih", TasbihActivity::class.java, Intent(ctx, TasbihActivity::class.java).putExtra("counterId", "istighfar"))
        secondary("14_alarm", AlarmActivity::class.java, Intent(ctx, AlarmActivity::class.java).putExtra("prayer", Prayer.MAGHRIB.name).putExtra("time", System.currentTimeMillis()))
        File(outDir, "${lang.key}_overflow.txt").writeText(report.toString())
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h780dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class EnglishScreenRenderTest : LocaleScreenRender(AppLanguage.ENGLISH)

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h780dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BanglaScreenRenderTest : LocaleScreenRender(AppLanguage.BANGLA)

@OptIn(ExperimentalGlanceRemoteViewsApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LocaleWidgetRenderTest {
    private fun nodes(v: View): List<View> = listOf(v) + if (v is ViewGroup) (0 until v.childCount).flatMap { nodes(v.getChildAt(it)) } else emptyList()

    @Test fun widgetsRenderInBothLanguages() {
        val app = ApplicationProvider.getApplicationContext<Context>()
        val sizes = listOf(
            Triple(WidgetKind.NEXT_SMALL, 150, 150), Triple(WidgetKind.ALL_WIDE, 320, 100), Triple(WidgetKind.NEXT_STREAK, 300, 170),
            Triple(WidgetKind.TRACKER, 320, 110), Triple(WidgetKind.LARGE, 320, 380), Triple(WidgetKind.MINIMAL, 320, 70),
            Triple(WidgetKind.TASBIH, 170, 170), Triple(WidgetKind.IQAMAH_TABLE, 320, 280),
        )
        try {
            for (lang in listOf(AppLanguage.ENGLISH, AppLanguage.BANGLA)) {
                L.apply(app, lang)
                val ctx = L.localized(app)
                val settings = AppSettings()
                val base = WidgetData.build(PrayerSchedule(settings.toCalcParams()), settings, emptyMap(), ZonedDateTime.parse("2026-11-08T14:00:00+04:00[Asia/Dubai]"))
                val data = base.copy(
                    rows = base.rows.map { it.copy(iqamah = if (it.prayer == Prayer.SUNRISE) null else it.time.plusMinutes(20)) },
                    todayIqamah = base.todayTimes.filterKeys { it != Prayer.SUNRISE }.mapValues { it.value.plusMinutes(20) },
                    counterItems = NaflDefaults.items,
                    counterLogs = listOf(NaflLog(base.now.withZoneSameInstant(ZoneId.systemDefault()).toLocalDate().toString(), "istighfar", 33)),
                )
                android.os.SystemClock.setCurrentTimeMillis(base.now.toInstant().toEpochMilli())
                val report = StringBuilder()
                for ((k, w, h) in sizes) {
                    val st = WidgetStyle.defaults(k).copy(theme = WidgetTheme.SOLID, opacity = 100)
                    val rv = runBlocking { withTimeout(20_000) { GlanceRemoteViews().compose(ctx, DpSize(w.dp, h.dp)) { WidgetContent(k, st, data, interactive = false) }.remoteViews } }
                    val root = FrameLayout(ctx)
                    root.addView(rv.apply(ctx, root))
                    val pw = w * 2; val ph = h * 2
                    root.measure(View.MeasureSpec.makeMeasureSpec(pw, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(ph, View.MeasureSpec.EXACTLY))
                    root.layout(0, 0, pw, ph)
                    val b = Bitmap.createBitmap(pw, ph, Bitmap.Config.ARGB_8888)
                    root.draw(Canvas(b))
                    save(b, "${lang.key}_w_${k.name.lowercase()}")
                    val texts = nodes(root).filterIsInstance<TextView>().filter { it.text.isNotEmpty() }
                    assertTrue("$k has text", texts.isNotEmpty())
                    if (lang == AppLanguage.BANGLA) assertTrue("$k is Bangla", texts.any { t -> t.text.any { it in '\u0980'..'\u09FF' } })
                    texts.forEach { t ->
                        val l = t.layout ?: return@forEach
                        val ell = (0 until l.lineCount).any { l.getEllipsisCount(it) > 0 }
                        val tall = l.height > t.height + 2
                        if (ell || tall) report.appendLine("${k.name}\t${t.text}\t${if (ell) "ellipsis" else "tall"}")
                    }
                }
                File(outDir, "${lang.key}_widget_overflow.txt").writeText(report.toString())
            }
        } finally { L.reset() }
    }
}
