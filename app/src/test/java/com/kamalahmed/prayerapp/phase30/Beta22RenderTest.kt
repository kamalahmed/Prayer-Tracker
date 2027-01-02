package com.kamalahmed.prayerapp.phase30

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.room.Room
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.kamalahmed.prayerapp.MainActivity
import com.kamalahmed.prayerapp.R
import com.kamalahmed.prayerapp.core.i18n.AppLanguage
import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.core.i18n.LanguageManager
import com.kamalahmed.prayerapp.data.settings.SettingsRepository
import com.kamalahmed.prayerapp.history.HistoryRange
import com.kamalahmed.prayerapp.tracker.TrackerDatabase
import com.kamalahmed.prayerapp.ui.OnboardedRule
import com.kamalahmed.prayerapp.ui.SeedTrackerRule
import com.kamalahmed.prayerapp.ui.history.nameRes
import com.kamalahmed.prayerapp.ui.nafl.TasbihActivity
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
import java.time.LocalDate

private fun shot(activity: android.app.Activity, name: String) {
    val v = activity.window.decorView
    val b = Bitmap.createBitmap(v.width.coerceAtLeast(1), v.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
    v.draw(Canvas(b))
    val dir = File("build/beta22-renders").apply { mkdirs() }
    File(dir, "$name.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
}

private fun allWindows(activity: android.app.Activity): List<android.view.View> =
    (android.view.inspector.WindowInspector.getGlobalWindowViews() + activity.window.decorView).distinct()

private fun dumpAll(activity: android.app.Activity): String {
    val out = mutableListOf<String>()
    for (w in allWindows(activity)) {
        val roots = mutableListOf<android.view.View>()
        composeRoots(w, roots)
        for (root in roots) {
            fun walk(n: androidx.compose.ui.semantics.SemanticsNode) { out += nodeText(n).joinToString("/"); n.children.forEach { walk(it) } }
            walk((root as androidx.compose.ui.node.RootForTest).semanticsOwner.unmergedRootSemanticsNode)
        }
    }
    return out.filter { it.isNotEmpty() }.joinToString(" | ")
}


private fun composeRoots(v: android.view.View, out: MutableList<android.view.View>) {
    if (v is androidx.compose.ui.node.RootForTest) out += v
    if (v is android.view.ViewGroup) for (i in 0 until v.childCount) composeRoots(v.getChildAt(i), out)
}

private fun nodeText(n: androidx.compose.ui.semantics.SemanticsNode): List<String> {
    val t = n.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsProperties.Text) { null }?.map { it.text }.orEmpty()
    val d = n.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription) { null }.orEmpty()
    val e = n.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsProperties.EditableText) { null }?.text?.let { listOf(it) }.orEmpty()
    return (t + d + e).map { it.trim() }
}

/** Finds a Compose node showing [text] in the activity or any dialog window, without Compose test synchronization. */
private fun findSemanticsText(activity: android.app.Activity, text: String): Pair<android.view.View, androidx.compose.ui.semantics.SemanticsNode>? {
    for (w in allWindows(activity)) {
        val roots = mutableListOf<android.view.View>()
        composeRoots(w, roots)
        for (root in roots) {
            fun walk(n: androidx.compose.ui.semantics.SemanticsNode): androidx.compose.ui.semantics.SemanticsNode? {
                if (text in nodeText(n)) return n
                n.children.forEach { c -> walk(c)?.let { return it } }
                return null
            }
            val owner = (root as androidx.compose.ui.node.RootForTest).semanticsOwner
            walk(owner.unmergedRootSemanticsNode)?.let { return root to it }
        }
    }
    return null
}

private fun hasViewText(text: String, activity: android.app.Activity): Boolean = findSemanticsText(activity, text) != null

/** Taps the centre of the Compose node showing [text]. */
private fun clickViewText(activity: android.app.Activity, text: String) {
    val (root, node) = findSemanticsText(activity, text) ?: error("no node with text $text :: " + dumpAll(activity))
    // Prefer the semantics click action: synthetic touches are unreliable on dialog windows.
    var clickNode: androidx.compose.ui.semantics.SemanticsNode? = node
    while (clickNode != null && clickNode.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsActions.OnClick) { null } == null) clickNode = clickNode.parent
    val onClick = clickNode?.config?.getOrElseNullable(androidx.compose.ui.semantics.SemanticsActions.OnClick) { null }?.action
    if (onClick != null) {
        onClick()
        org.robolectric.shadows.ShadowLooper.idleMainLooper()
        org.robolectric.shadows.ShadowLooper.idleMainLooper()
        return
    }
    val b = node.boundsInRoot
    val x = b.center.x; val y = b.center.y
    val down = android.os.SystemClock.uptimeMillis()
    for (action in listOf(android.view.MotionEvent.ACTION_DOWN, android.view.MotionEvent.ACTION_UP)) {
        val e = android.view.MotionEvent.obtain(down, android.os.SystemClock.uptimeMillis(), action, x, y, 0)
        root.dispatchTouchEvent(e); e.recycle()
        org.robolectric.shadows.ShadowLooper.idleMainLooper()
    }
    org.robolectric.shadows.ShadowLooper.idleMainLooper()
}

private class LanguageRule(private val lang: AppLanguage) : TestRule {
    override fun apply(base: Statement, d: org.junit.runner.Description) = object : Statement() {
        override fun evaluate() {
            val ctx = ApplicationProvider.getApplicationContext<Context>()
            val repo = SettingsRepository(ctx)
            val db = Room.databaseBuilder(ctx, TrackerDatabase::class.java, "tracker.db")
                .addMigrations(*TrackerDatabase.MIGRATIONS).allowMainThreadQueries().build()
            try {
                runBlocking { db.nafl().insertDefaults(com.kamalahmed.prayerapp.nafl.NaflDefaults.items) }
                runBlocking { repo.update { it.copy(language = lang.key) } }
                LanguageManager.set(ctx, lang)
                base.evaluate()
            } finally {
                db.close()
                runBlocking { repo.update { it.copy(language = "en") } }
                LanguageManager.set(ctx, AppLanguage.ENGLISH)
                L.reset()
            }
        }
    }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
abstract class Beta22TasbihRender(private val prefix: String, private val lang: AppLanguage) {
    @get:Rule val compose = createEmptyComposeRule()
    @get:Rule val language: TestRule = LanguageRule(lang)

    // Dialog text fields blink a cursor forever, so never wait for full idle once a dialog is open.
    private fun settle() {
        runCatching { compose.mainClock.advanceTimeByFrame(); compose.mainClock.advanceTimeBy(500) }
        Thread.sleep(300)
        compose.mainClock.advanceTimeBy(500)
        org.robolectric.shadows.ShadowLooper.idleMainLooper()
        Thread.sleep(300)
        org.robolectric.shadows.ShadowLooper.idleMainLooper()
    }
    private fun dialogShot(name: String, activity: android.app.Activity) {
        settle()
        val v = activity.window.decorView
        val b = Bitmap.createBitmap(v.width.coerceAtLeast(1), v.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(b)
        v.draw(canvas)
        val windows = android.view.inspector.WindowInspector.getGlobalWindowViews()
        var painted = 0
        windows.filter { it !== v && it.isShown && it.width > 0 }.forEach { w ->
            canvas.drawColor(0x99000000.toInt())
            canvas.save(); canvas.translate((b.width - w.width) / 2f, (b.height - w.height) / 2f); w.draw(canvas); canvas.restore()
            painted++
        }
        assertTrue("dialog window not found for $name", painted > 0)
        val dir = File("build/beta22-renders").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
    private fun count(): Int {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.databaseBuilder(ctx, TrackerDatabase::class.java, "tracker.db").allowMainThreadQueries().build()
        return try { runBlocking { db.nafl().log(LocalDate.now().toString(), "subhanallah")?.count ?: 0 } } finally { db.close() }
    }
    private fun awaitCount(n: Int) = compose.waitUntil(10_000) { org.robolectric.shadows.ShadowLooper.idleMainLooper(); count() == n }

    @Test fun tasbihBulkAddAndCustomDialog() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val intent = Intent(ctx, TasbihActivity::class.java).putExtra("counterId", "subhanallah")
        ActivityScenario.launch<TasbihActivity>(intent).use { scenario ->
            settle()
            val start = count()
            scenario.onActivity { shot(it, "${prefix}_tasbih") }
            compose.onNodeWithText("+" + L.n(33)).performScrollTo().performClick()
            awaitCount(start + 33)
            settle()
            compose.onNodeWithText(L.s(R.string.tasbih_undo_amount, L.n(33))).assertExists()
            scenario.onActivity { shot(it, "${prefix}_tasbih_after_33") }
            compose.onNodeWithText(L.s(R.string.tasbih_undo_amount, L.n(33))).performScrollTo().performClick()
            awaitCount(start)
            // Dialog text fields blink a cursor, which keeps Compose from ever going idle on the phone layout,
            // so the dialog steps drive the real views directly instead of Compose test interactions.
            scenario.onActivity { clickViewText(it, L.s(R.string.tasbih_custom_amount)) }
            settle()
            scenario.onActivity { assertTrue("custom dialog not shown", hasViewText(L.s(R.string.tasbih_custom_title), it)) }
            scenario.onActivity { clickViewText(it, "+" + L.n(100)) }
            settle()
            scenario.onActivity { dialogShot("${prefix}_tasbih_custom", it) }
            scenario.onActivity { clickViewText(it, L.s(R.string.tasbih_custom_add_n, L.n(100))) }
            awaitCount(start + 100)
            settle()
            runCatching { compose.waitForIdle() }
            scenario.onActivity { clickViewText(it, L.s(R.string.tasbih_undo_amount, L.n(100))) }
            awaitCount(start)
            scenario.onActivity { clickViewText(it, L.s(R.string.tasbih_quick_edit_short)) }
            settle()
            scenario.onActivity { assertTrue("quick-add dialog not shown", hasViewText(L.s(R.string.tasbih_quick_title), it)) }
            scenario.onActivity { dialogShot("${prefix}_tasbih_edit", it) }
        }
    }
}

@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class Beta22TasbihPhoneRender : Beta22TasbihRender("phone", AppLanguage.ENGLISH)
@Config(sdk = [34], qualifiers = "w840dp-h700dp-xhdpi")
class Beta22TasbihFoldRender : Beta22TasbihRender("fold", AppLanguage.ENGLISH)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class Beta22TasbihBanglaPhoneRender : Beta22TasbihRender("bn_phone", AppLanguage.BANGLA)
@Config(sdk = [34], qualifiers = "w840dp-h700dp-xhdpi")
class Beta22TasbihBanglaFoldRender : Beta22TasbihRender("bn_fold", AppLanguage.BANGLA)

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
abstract class Beta22HistoryDayRender(private val prefix: String, private val lang: AppLanguage) {
    val compose = createAndroidComposeRule<MainActivity>()
    @get:Rule val chain: RuleChain = RuleChain.outerRule(OnboardedRule()).around(SeedTrackerRule()).around(LanguageRule(lang)).around(compose)

    private fun t(id: Int) = L.s(id)
    private fun settle() { compose.waitForIdle(); Thread.sleep(200); compose.mainClock.advanceTimeBy(1_000); compose.waitForIdle() }
    private fun click(text: String) {
        compose.waitUntil(15_000) { compose.onAllNodes(hasText(text) and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodes(hasText(text) and hasClickAction()).onLast().performClick()
        settle()
    }
    private fun scroller(): SemanticsNodeInteraction {
        val all = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
        val nodes = all.fetchSemanticsNodes()
        return all[nodes.indices.maxByOrNull { nodes[it].size.width * nodes[it].size.height } ?: error("no scroller")]
    }
    private fun section(id: Int) {
        val m = hasText(t(id)) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)
        compose.waitUntil(15_000) { compose.onAllNodes(m, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        val y = compose.onAllNodes(m, useUnmergedTree = true).onFirst().fetchSemanticsNode().positionInRoot.y
        val start = scroller().fetchSemanticsNode().positionInRoot.y
        scroller().performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, y - start - 48f) }
        settle()
    }
    private fun log(id: String): Int {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.databaseBuilder(ctx, TrackerDatabase::class.java, "tracker.db").allowMainThreadQueries().build()
        return try { runBlocking { db.nafl().log(LocalDate.now().toString(), id)?.count ?: 0 } } finally { db.close() }
    }

    @Test fun daySunnahRowsToggleInPlaceAndDetailsKeepDay() {
        settle()
        click(t(R.string.streaks_title))
        compose.waitUntil(20_000) { compose.onAllNodes(hasText(t(R.string.history_subtitle))).fetchSemanticsNodes().isNotEmpty() }
        click(t(HistoryRange.DAY.nameRes()))
        section(R.string.sec_sunnah)
        compose.activityRule.scenario.onActivity { shot(it, "${prefix}_history_day_sunnah") }

        val name = t(R.string.nafl_item_fajr_before)
        val before = log("fajr_before")
        val row = compose.onAllNodes(hasContentDescription(name) and isToggleable().not() or (hasContentDescription(name) and hasClickAction()), useUnmergedTree = false)
        compose.onAllNodes(hasContentDescription(name)).onFirst().performClick()
        compose.waitUntil(10_000) { compose.waitForIdle(); log("fajr_before") != before }
        settle()
        // Still on the Day view, not a detail page.
        compose.onAllNodes(hasText(t(R.string.history_subtitle))).assertCountEquals(1)
        compose.onNodeWithText(t(R.string.history_day_undo)).assertExists()
        compose.activityRule.scenario.onActivity { shot(it, "${prefix}_history_day_sunnah_marked") }
        compose.onNodeWithText(t(R.string.history_day_undo)).performClick()
        compose.waitUntil(10_000) { compose.waitForIdle(); log("fajr_before") == before }

        compose.onAllNodes(hasContentDescription(L.s(R.string.history_day_details, name))).onFirst().performClick()
        settle()
        compose.waitUntil(15_000) { compose.onAllNodes(hasContentDescription(t(R.string.back))).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodes(hasText(t(HistoryRange.DAY.nameRes())) and isSelected()).assertCountEquals(1)
        compose.activityRule.scenario.onActivity { shot(it, "${prefix}_history_day_detail") }
        row.fetchSemanticsNodes()
    }
}

@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class Beta22HistoryPhoneRender : Beta22HistoryDayRender("phone", AppLanguage.ENGLISH)
@Config(sdk = [34], qualifiers = "w840dp-h700dp-xhdpi")
class Beta22HistoryFoldRender : Beta22HistoryDayRender("fold", AppLanguage.ENGLISH)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class Beta22HistoryBanglaPhoneRender : Beta22HistoryDayRender("bn_phone", AppLanguage.BANGLA)
@Config(sdk = [34], qualifiers = "w840dp-h700dp-xhdpi")
class Beta22HistoryBanglaFoldRender : Beta22HistoryDayRender("bn_fold", AppLanguage.BANGLA)
