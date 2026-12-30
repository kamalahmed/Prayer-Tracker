package com.kamalahmed.prayerapp.phase25

import android.app.Activity
import android.app.Application
import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.ExperimentalGlanceRemoteViewsApi
import androidx.glance.appwidget.GlanceRemoteViews
import androidx.test.core.app.ApplicationProvider
import com.kamalahmed.prayerapp.core.i18n.AppLanguage
import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.core.i18n.LabelFit
import com.kamalahmed.prayerapp.core.model.Prayer
import com.kamalahmed.prayerapp.core.prayer.PrayerSchedule
import com.kamalahmed.prayerapp.data.prayer.toCalcParams
import com.kamalahmed.prayerapp.data.settings.AppSettings
import com.kamalahmed.prayerapp.ui.common.showClockPicker
import com.kamalahmed.prayerapp.update.lastCheckedText
import com.kamalahmed.prayerapp.widget.*
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper
import java.time.ZonedDateTime

@OptIn(ExperimentalGlanceRemoteViewsApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BanglaLabelsTest {
    private val app = ApplicationProvider.getApplicationContext<Context>()
    @Before fun bangla() = L.apply(app, AppLanguage.BANGLA)
    @After fun reset() = L.reset()

    private fun nodes(v: View): List<View> = listOf(v) + if (v is ViewGroup) (0 until v.childCount).flatMap { nodes(v.getChildAt(it)) } else emptyList()

    private fun widget(kind: WidgetKind, w: Int, h: Int, textScale: Float = 1f): List<TextView> {
        val ctx = L.localized(app)
        val s = AppSettings(abbreviations = true)
        val data = WidgetData.build(PrayerSchedule(s.toCalcParams()), s, emptyMap(), ZonedDateTime.parse("2026-11-08T16:30:00+04:00[Asia/Dubai]"))
        val style = WidgetStyle.defaults(kind).copy(abbreviations = Tri.ON, showAmPm = true, textScale = textScale)
        val rv = runBlocking { withTimeout(20_000) { GlanceRemoteViews().compose(ctx, DpSize(w.dp, h.dp)) { WidgetContent(kind, style, data, interactive = false) }.remoteViews } }
        val root = FrameLayout(ctx)
        root.addView(rv.apply(ctx, root))
        root.measure(View.MeasureSpec.makeMeasureSpec(w * 2, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h * 2, View.MeasureSpec.EXACTLY))
        root.layout(0, 0, w * 2, h * 2)
        return nodes(root).filterIsInstance<TextView>().filter { it.text.isNotEmpty() }
    }

    @Test fun fitChoosesFullNameWhenItFits() {
        val w = { s: String -> s.length * 10f }
        assertEquals("abcdef", LabelFit.pick("abcdef", "ab", 60f, w))
        assertEquals("ab", LabelFit.pick("abcdef", "ab", 59f, w))
        assertEquals(1f, LabelFit.shrink(50f, 60f))
        assertEquals(0.5f, LabelFit.shrink(100f, 50f))
    }

    @Test fun widgetsUseFullMaghribWhenThereIsRoom() {
        for ((k, size) in listOf(WidgetKind.ALL_WIDE to (360 to 110), WidgetKind.TRACKER to (360 to 120), WidgetKind.NEXT_STREAK to (320 to 180),
            WidgetKind.LARGE to (360 to 400), WidgetKind.IQAMAH_TABLE to (360 to 300), WidgetKind.MINIMAL to (400 to 70))) {
            val texts = widget(k, size.first, size.second)
            val all = texts.joinToString(" | ") { it.text }
            assertFalse("$k abbreviated: $all", all.contains(Prayer.MAGHRIB.abbr))
            val full = texts.filter { it.text.contains(Prayer.MAGHRIB.displayName) }
            assertTrue("$k missing Maghrib: $all", full.isNotEmpty())
            full.forEach { t -> assertEquals("$k clipped ${t.text}", 0, (0 until t.layout.lineCount).sumOf { t.layout.getEllipsisCount(it) }) }
            assertFalse(all.contains("অপরাহ্ণ"))
        }
    }

    @Test fun narrowWidgetsStillAbbreviate() {
        val all = widget(WidgetKind.TRACKER, 320, 110, 1.8f).joinToString(" | ") { it.text }
        assertTrue(all, all.contains(Prayer.MAGHRIB.abbr))
    }

    @Test fun englishWidgetsKeepAbbreviations() {
        L.apply(app, AppLanguage.ENGLISH)
        val all = widget(WidgetKind.TRACKER, 360, 120).map { it.text.toString() }
        assertTrue(all.toString(), Prayer.MAGHRIB.abbr in all)
    }

    @Test fun clockPickerAndUpdateCheckUseBanglaAmPm() {
        assertTrue(lastCheckedText(1_800_000_000_000L).let { it.endsWith("এএম") || it.endsWith("পিএম") })
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        var picked = -1
        val bnDialog = showClockPicker(L.localized(activity), 9 * 60, false) {}
        ShadowLooper.idleMainLooper()
        val bnLabels = nodes(bnDialog.window!!.decorView).filterIsInstance<TextView>().map { it.text.toString() }
        assertTrue(bnLabels.toString(), "এএম" in bnLabels && "পিএম" in bnLabels)
        bnDialog.dismiss()
        val d = showClockPicker(activity, 14 * 60 + 5, false) { picked = it }
        ShadowLooper.idleMainLooper()
        val labels = nodes(d.window!!.decorView).filterIsInstance<TextView>().map { it.text.toString() }
        assertTrue(labels.toString(), "এএম" in labels && "পিএম" in labels)
        d.getButton(android.content.DialogInterface.BUTTON_POSITIVE).performClick()
        ShadowLooper.idleMainLooper()
        assertEquals(14 * 60 + 5, picked)
    }
}
