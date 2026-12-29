package com.kamalahmed.prayerapp.phase23

import android.app.Application
import android.app.LocaleManager
import android.app.NotificationManager
import android.content.Context
import android.os.LocaleList
import androidx.test.core.app.ApplicationProvider
import com.kamalahmed.prayerapp.R
import com.kamalahmed.prayerapp.alarm.Channels
import com.kamalahmed.prayerapp.alarm.Iqamah
import com.kamalahmed.prayerapp.alarm.Sounds
import com.kamalahmed.prayerapp.core.hijri.HijriDate
import com.kamalahmed.prayerapp.core.hijri.IslamicHolidays
import com.kamalahmed.prayerapp.core.i18n.AppLanguage
import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.core.i18n.LanguageManager
import com.kamalahmed.prayerapp.core.i18n.cityLabel
import com.kamalahmed.prayerapp.core.model.Prayer
import com.kamalahmed.prayerapp.core.model.TimeFormat
import com.kamalahmed.prayerapp.core.prayer.PrayerSchedule
import com.kamalahmed.prayerapp.data.prayer.toCalcParams
import com.kamalahmed.prayerapp.data.settings.AppSettings
import com.kamalahmed.prayerapp.data.settings.SettingsRepository
import com.kamalahmed.prayerapp.nafl.Clock12
import com.kamalahmed.prayerapp.nafl.NaflDefaults
import com.kamalahmed.prayerapp.nafl.NaflItem
import com.kamalahmed.prayerapp.qada.QadaPrayer
import com.kamalahmed.prayerapp.qada.Span
import com.kamalahmed.prayerapp.widget.WidgetData
import com.kamalahmed.prayerapp.widget.WidgetKind
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class LocalizationTest {
    private val ctx = ApplicationProvider.getApplicationContext<Context>()
    private val lm get() = ctx.getSystemService(LocaleManager::class.java)

    @Before fun clean() {
        ctx.getSharedPreferences("app_language", Context.MODE_PRIVATE).edit().clear().commit()
        lm.applicationLocales = LocaleList.getEmptyLocaleList()
        LanguageManager.onChanged = null
        L.reset()
    }
    @After fun restore() { LanguageManager.onChanged = null; L.reset() }

    @Test fun englishIsTheDefaultEvenOnABanglaPhone() {
        assertEquals("en", AppSettings().language)
        assertEquals(AppLanguage.ENGLISH, LanguageManager.stored(ctx))
        assertEquals(Locale.ENGLISH, L.resolve(AppLanguage.DEFAULT, Locale.forLanguageTag("bn-BD")))
        LanguageManager.init(ctx)
        assertEquals(AppLanguage.ENGLISH, L.choice)
        assertEquals("en", lm.applicationLocales.toLanguageTags())
        assertEquals("Fajr", Prayer.FAJR.displayName)
    }

    @Test fun systemDefaultFollowsTheDevice() {
        assertEquals(L.BANGLA, L.resolve(AppLanguage.SYSTEM, Locale.forLanguageTag("bn-BD")))
        assertEquals(Locale.ENGLISH, L.resolve(AppLanguage.SYSTEM, Locale.FRANCE))
        L.apply(ctx, AppLanguage.SYSTEM, Locale.forLanguageTag("bn"))
        assertTrue(L.isBangla)
        assertEquals("ফজর", Prayer.FAJR.displayName)
    }

    @Test fun switchingIsPersistedAndPushedToAndroid() {
        LanguageManager.init(ctx)
        val seen = mutableListOf<AppLanguage>()
        LanguageManager.onChanged = { seen += it }
        LanguageManager.set(ctx, AppLanguage.BANGLA)
        assertEquals(listOf(AppLanguage.BANGLA), seen)
        assertEquals(AppLanguage.BANGLA, LanguageManager.stored(ctx))
        assertEquals("bn-BD", lm.applicationLocales.toLanguageTags())
        assertEquals("যোহর", Prayer.DHUHR.displayName)
        L.reset()
        LanguageManager.init(ctx)
        assertEquals(AppLanguage.BANGLA, L.choice)
        LanguageManager.set(ctx, AppLanguage.SYSTEM)
        assertEquals("", lm.applicationLocales.toLanguageTags())
        assertEquals(AppLanguage.SYSTEM, LanguageManager.stored(ctx))
    }

    @Test fun androidPerAppLanguageChangesAreAdopted() {
        LanguageManager.init(ctx)
        lm.applicationLocales = LocaleList.forLanguageTags("bn-BD")
        assertTrue(LanguageManager.syncFromSystem(ctx))
        assertEquals(AppLanguage.BANGLA, L.choice)
        assertFalse(LanguageManager.syncFromSystem(ctx))
        lm.applicationLocales = LocaleList.getEmptyLocaleList()
        LanguageManager.init(ctx)
        assertEquals(AppLanguage.SYSTEM, L.choice)
        assertTrue(LanguageManager.pendingExternal)
    }

    @Test fun languageSurvivesBackupExportAndImport() = runBlocking {
        val repo = SettingsRepository(ctx)
        repo.update { it.copy(language = "bn") }
        val backup = repo.backupExport()
        assertEquals("bn", backup.getJSONObject("language").getString("value"))
        repo.update { it.copy(language = "en") }
        repo.backupRestore(backup, merge = false)
        assertEquals("bn", repo.current().language)
        backup.remove("language")
        repo.backupRestore(backup, merge = false)
        assertEquals("older backups keep the current language", "bn", repo.current().language)
        val bad = repo.backupExport().apply { getJSONObject("language").put("value", "xx") }
        assertThrows(IllegalArgumentException::class.java) { repo.validateBackup(bad) }
        repo.update { it.copy(language = "en") }
    }

    @Test fun banglaTimesAndNumbers() {
        L.apply(ctx, AppLanguage.BANGLA)
        assertEquals("৫:০৮ পূর্বাহ্ণ", TimeFormat.time(LocalTime.of(5, 8), false))
        assertEquals("৭:৩০ অপরাহ্ণ", TimeFormat.time(LocalTime.of(19, 30), false))
        assertEquals("১৯:৩০", TimeFormat.time(LocalTime.of(19, 30), true))
        assertEquals("০১:০৫:৫২", TimeFormat.countdown(Duration.ofSeconds(3952)))
        assertEquals("১২ মি.", TimeFormat.shortCountdown(Duration.ofMinutes(12)))
        assertEquals("১:০৫ অপরাহ্ণ", Clock12.label(13 * 60 + 5))
        assertEquals("১২৩", L.n(123))
        assertEquals("123", L.ascii("১২৩"))
        assertEquals("কিবলা উত্তর দিক থেকে ২৫৮°", L.s(R.string.qibla_from_north, 258))
        val d = LocalDate.of(2026, 12, 30)
        val text = L.date(d, "EEEE, d MMMM yyyy")
        assertTrue(text, text.contains("৩০") && text.contains("২০২৬"))
        assertFalse(text, text.any { it in '0'..'9' || it in 'A'..'z' })
    }

    @Test fun englishFormattingIsUnchanged() {
        L.apply(ctx, AppLanguage.ENGLISH)
        assertEquals("5:08 am", TimeFormat.time(LocalTime.of(5, 8), false))
        assertEquals("1:05 PM", Clock12.label(13 * 60 + 5))
        assertEquals("1h 05m", TimeFormat.shortCountdown(Duration.ofMinutes(65)))
        assertEquals("10 Muharram 1448 AH", HijriDate(1448, 1, 10).format())
    }

    @Test fun hijriAndHolidaysInBangla() {
        L.apply(ctx, AppLanguage.BANGLA)
        assertEquals("১০ মহররম ১৪৪৮ হিজরি", HijriDate(1448, 1, 10).format())
        assertEquals("রমজান", HijriDate.MONTHS[8])
        assertEquals("ঈদুল ফিতর", IslamicHolidays.all.first { it.hijriMonth == 10 }.name)
    }

    @Test fun pluralsInBothLanguages() {
        L.apply(ctx, AppLanguage.ENGLISH)
        assertEquals("1 day", L.p(R.plurals.days, 1))
        assertEquals("3 days", L.p(R.plurals.days, 3))
        assertEquals("1 year 2 months 3 days", Span(1, 2, 3).toString())
        L.apply(ctx, AppLanguage.BANGLA)
        assertEquals("৩ দিন", L.p(R.plurals.days, 3))
        assertEquals("১ বছর ২ মাস ৩ দিন", Span(1, 2, 3).toString())
        assertEquals("আজকের ৫-এর লক্ষ্যে পৌঁছাতে আরও ২টি কাযা নামাজ বাকি।", L.p(R.plurals.qada_goal_left, 2, 2, 5))
    }

    @Test fun builtInNaflNamesTranslateButRenamedOnesStay() {
        L.apply(ctx, AppLanguage.BANGLA)
        val tahajjud = NaflDefaults.items.first { it.id == "tahajjud" }
        assertEquals("তাহাজ্জুদ", tahajjud.displayName)
        assertEquals("Tahajjud", tahajjud.name)
        assertEquals("Night prayer", tahajjud.copy(name = "Night prayer").displayName)
        assertEquals("Tahajjud", NaflItem("custom_1", "Tahajjud").displayName)
        NaflDefaults.items.forEach { assertNotEquals(it.id, it.name, it.displayName) }
    }

    @Test fun storedSoundAndCityNamesStayLocaleIndependent() {
        L.apply(ctx, AppLanguage.BANGLA)
        val full = Sounds.bundled.first()
        assertEquals("Adhan (full, ~2.5 min)", full.stored)
        assertEquals("আযান (পূর্ণ)", Sounds.displayName("Adhan (full)"))
        assertEquals("my-adhan.mp3", Sounds.displayName("my-adhan.mp3"))
        assertEquals("শারজাহ", cityLabel("Sharjah"))
        assertEquals("Dhaka এলাকার কাছে", cityLabel("Near Dhaka"))
    }

    @Test fun widgetsAndNotificationsUseBangla() {
        L.apply(ctx, AppLanguage.BANGLA)
        val s = AppSettings(jumuahEnabled = true)
        val now = ZonedDateTime.parse("2026-11-06T08:00:00+04:00[Asia/Dubai]")
        val data = WidgetData.build(PrayerSchedule(s.toCalcParams()), s, emptyMap(), now)
        assertTrue(data.rows.any { it.prayer == Prayer.ASR && it.name == "আসর" })
        assertEquals("পরবর্তী নামাজ", WidgetKind.NEXT_SMALL.label)
        assertEquals("জুমআ", Iqamah.label(s, Prayer.DHUHR, now))
        assertEquals("বিতর", QadaPrayer.WITR.displayName)
        Channels.create(ctx)
        val nm = ctx.getSystemService(NotificationManager::class.java)
        assertEquals("আযান (বাজছে)", nm.getNotificationChannel(Channels.ADHAN).name.toString())
        L.apply(ctx, AppLanguage.ENGLISH)
        Channels.create(ctx)
        assertEquals("Adhan (playing)", nm.getNotificationChannel(Channels.ADHAN).name.toString())
    }
}
