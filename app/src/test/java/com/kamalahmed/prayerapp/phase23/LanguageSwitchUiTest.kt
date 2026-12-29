package com.kamalahmed.prayerapp.phase23

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import com.kamalahmed.prayerapp.MainActivity
import com.kamalahmed.prayerapp.core.i18n.AppLanguage
import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.core.i18n.LanguageManager
import com.kamalahmed.prayerapp.data.settings.SettingsRepository
import com.kamalahmed.prayerapp.ui.OnboardedRule
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp")
class LanguageSwitchUiTest {
    private val rule = createAndroidComposeRule<MainActivity>()
    @get:Rule val chain: RuleChain = RuleChain.outerRule(OnboardedRule()).around(rule)
    private val repo get() = SettingsRepository(ApplicationProvider.getApplicationContext())

    private fun await(t: String) = rule.waitUntil(20_000) { rule.onAllNodesWithText(t).fetchSemanticsNodes().isNotEmpty() }
    private fun click(t: String) {
        rule.waitUntil(20_000) { rule.onAllNodes(hasText(t) and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
        val n = rule.onAllNodes(hasText(t) and hasClickAction()).onFirst()
        runCatching { n.performScrollTo() }
        n.performClick(); rule.waitForIdle()
    }

    @Test fun choosingBanglaInSettingsSwitchesTheWholeApp() {
        try {
            click("Settings")
            click("Language")
            await("System default")
            click("বাংলা")
            rule.waitUntil(20_000) { L.choice == AppLanguage.BANGLA && runBlocking { repo.current().language } == "bn" }
            await("সেটিংস")
            click("কিবলা")
            await(L.s(com.kamalahmed.prayerapp.R.string.qibla_got_it))
            assertTrue(rule.onAllNodesWithText("Got it").fetchSemanticsNodes().isEmpty())
            assertEquals("bn", L.locale.language)
        } finally {
            runBlocking { repo.update { it.copy(language = "en") } }
            LanguageManager.set(ApplicationProvider.getApplicationContext(), AppLanguage.ENGLISH)
            L.reset()
        }
    }
}
