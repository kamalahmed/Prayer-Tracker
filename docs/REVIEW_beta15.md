# Critical self-review — beta.15 / Phase 23

## Scope
Baseline `fa8a576` (beta.14). Version **0.1.0-beta.15 / 16**.
1. **Strings:** user-facing text moved into `res/values/strings.xml`.
2. **Bangla:** a full `res/values-bn/strings.xml` in Bangladeshi Bangla.
3. **Language setting:** System default / English / বাংলা, with English as the default.
4. **Formatting:** Bangla digits, month and day names, AM/PM and Hijri months.

This is a local self-review (JVM/Robolectric), not a hardware or third-party audit. Room stays **v4**. No schema change and no migration.

## Strings
- 1,227 entries (1,221 strings and 6 plurals). English wording is unchanged, so the existing UI tests still pass.
- Covers every screen, dialogs, snackbars, errors, notifications and channels, the full-screen alarm, Glance widgets, widget picker descriptions, coach tips, Qibla, History, Qada, Nafl, Tasbih, Settings, the updater and backup.
- Enum labels (prayers, methods, widget options and so on) are read from resources when shown.
- `HardcodedStringsTest` fails if a new English literal is passed straight to common UI or notification calls, or if a layout uses literal text.
- `docs/BANGLA_STRINGS_REVIEW.md` lists every English / Bangla pair for review.

## Language
- `AppLanguage` is stored as `system`, `en` or `bn`. The default is `en`, even on a Bangla phone.
- `LanguageManager` keeps the DataStore setting, a small synchronous preference for process start, and `AppCompatDelegate.setApplicationLocales` in step.
- `res/xml/locales_config.xml` (`android:localeConfig`) offers English and bn-BD in Android 13+ per-app language settings. A change made there is adopted by the app.
- All four activities extend `LocalizedActivity` (an `AppCompatActivity`).
- `L` serves strings in the chosen language to Compose, view models, notifications and widgets. Compose screens use the same source, so a screen cannot be half translated.
- Changing language recreates notification channel names and refreshes widgets.
- Backup export includes the language, and a full restore applies it. Backups made before beta.15 keep the current language. Reset all settings keeps the language.

## Formatting and data
- Bangla uses `bn-BD`: Bangla digits, Bangla month and weekday names, পূর্বাহ্ণ/অপরাহ্ণ, and Bangla Hijri month names. Compact numbers use হাজার, লাখ and কোটি.
- Stored data stays locale-independent. Bangla digits typed into number fields are converted to ASCII before parsing.
- Built-in Nafl and tasbih names, built-in sound names and the default city are translated only for display. Renamed items stay as typed. Saving the name editor without changes keeps the original stored name.

## Layout
- 14 screens and 8 widgets were rendered in both languages at 360 dp width.
- The Bangla time on the Next prayer widget was cut off and the Dashboard ring's time touched the ring. AM/PM is now on its own line or smaller there.
- Slider titles now wrap instead of pushing the value off screen.

## Findings fixed during review
| ID | Severity | Finding | Fix |
|---|---|---|---|
| B15-01 | Medium | Compose `stringResource` followed the host context, so it could disagree with `L`. | Compose lookups now read from `L`. |
| B15-02 | Medium | Bangla times overflowed two widgets. | AM/PM placed separately in those spots. |
| B15-03 | Medium | The coach's Sunnah item name could stay in the old language after switching. | Resolved when drawn. |
| B15-04 | Low | Bangla's `one` plural also covers 0, which lint rejects without a number. | Two labels became paired strings. |
| B15-05 | Low | A locale broadcast that started the process did not refresh widgets. | The receiver refreshes channels and widgets. |
| B15-06 | Low | A finished test app's language collector could change the next test's language. | Stopped in `onTerminate`. |
| B15-07 | Low | Play app bundles could split off a language. | Language splits disabled. |

## Verification
Fresh clean serial gate (build cache disabled):
```
./gradlew --no-daemon --no-build-cache --no-parallel --max-workers=1 clean testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest
./gradlew --no-daemon assembleRelease   # after commit (embeds the git revision)
```
- **366 unit/Robolectric tests: 0 failures, 0 errors, 0 skipped.** 24 are new in `phase23/`: `LocalizationTest` 12, `StringResourcesTest` 5, `HardcodedStringsTest` 3, `LanguageSwitchUiTest` 1 and three render tests.
- `lintDebug`: **0 errors**, 137 warnings, 3 hints.
- Debug APK, instrumentation APK and the signed/minified release all build.

## Known limits
- The Bangla text has not yet been reviewed by a native speaker.
- Not run on a real phone. Robolectric does not apply Android 13+ per-app locales to activities, so that system path was checked through `LocaleManager` state rather than a real activity recreation.
- The live countdown digits in widgets and notifications, and the widget picker labels, follow the launcher or system language.
- Notifications already showing keep their old text until they are posted again.
- The city list is in English, so city search needs English input. Other city names are shown as stored.
- Number input fields show ASCII digits.
- Release notes from GitHub, diagnostics and crash logs stay in English.
- The hardcoded-string check only catches literals passed directly to known UI calls.
- Layouts were checked at one phone width. Very large font scales were not rendered.

No push or publication is part of this phase.
