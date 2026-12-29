# Critical self-review — beta.14 / Phase 22

## Scope
Baseline `a021401` (beta.13). Version **0.1.0-beta.14 / 15**. Built from the approved mockups `qibla.html` and `history.html`.
1. **Qibla:** a heading that works in any orientation, and a redesigned compass screen (dark theme only).
2. **History:** one page in Streaks that replaces Stats, Insights, the separate Your day / Your week page and Nafl › Overview.
3. **Strings:** all new UI text lives in `res/values/strings.xml`, ready for Bangla in the next phase.

This is a local self-review (JVM/Robolectric), not a hardware or third-party audit. Room stays **v4**. No schema change and no migration.

## Qibla
### Root cause
- The old heading projected only the screen's top edge onto the ground. Held upright, that edge points at the sky, so a small lean swung the reading wildly (the reported 19° while a reference app showed 157°).
- The 90° and 270° display-rotation mapping was swapped, and the old unit test asserted the swapped values.

### Fix (`core/prayer/CompassHeading.kt`)
- Screen axes follow Android's `remapCoordinateSystem`: ROTATION_90 → device +X is screen-up, ROTATION_270 → device −X.
- The heading blends the top edge (flat) with the back of the phone, −Z (upright), using a smoothstep on the top edge's vertical component.
- Display rotation is read from the view's own display on every sample, so foldables and rotation changes are picked up.
- `HeadingFilter` is a time-based adaptive smoother: heavy damping while still, quick response while turning. It keeps an unwrapped angle, and the dial animates that, so crossing north never spins the long way.
- Declination is read on every sample and recomputed when latitude/longitude change.
- Accuracy combines magnetometer accuracy, the rotation vector's heading-error estimate and magnetic field strength (outside 20–70 µT is treated as interference).
- The figure-8 calibration sheet opens once per visit after 2.5 s of poor accuracy and can be reopened from the status line.
- Haptics: a light tick every 10° (rate-limited to one per 80 ms) and a distinct double pulse on entering alignment. Alignment enters at 3° and leaves at 6°. Both follow the shared `tasbih/haptics` preference, which can also be toggled in the help sheet.

### Screen
- Location chip and help button, "Qibla is N° from North", dial with N/E/S/W, gold north tick, green arc, Kaaba marker on the ring and a fixed top pointer.
- Centre shows the turn amount or "You're facing the Qibla". Below: instruction, distance, accuracy, haptic hint and the "Works in any orientation" card.
- Help sheet on first open and from the ? button. Side-by-side layout on wide screens.
- Without a sensor the dial shows the fixed bearing with north at the top.

## History
- Streaks tabs are now **History · Qada · Nafl**.
- Day / Week / Month / Year with previous/next. Weeks start on Monday. A running period is compared with the same number of days in the previous one.
- Six tiles, then five sections: Fard prayers, Sunnah & nafl, Tasbih & dhikr, Quran, Qada. Each kind keeps its own unit.
- Fard: mark on the Day view, bars, month calendar, year grid, per-prayer breakdown, streaks, best day, streak history, and a day editor for backfill.
- Drill-down for a prayer, any nafl item or counter, Quran and Qada, with daily history. Prayer drill-down adds on-time by weekday, related Sunnah and qada, and the alarm link.
- Coach is a compact card with the same deep links, Not helpful and Hide coach. Sections that need attention are labelled.
- Summary notification settings are at the bottom.
- Redirects: summary notifications and the old `summaries?kind=&date=` route open History on that day or week. The home link "Your history" opens History on today.
- Nafl is logging only. Qada keeps logging; its chart moved to History.

## Data and performance
- `HistoryDao` is read-only. `prayer_log` and `nafl_log` rows are read only for the selected and previous periods.
- Lifetime values are SQL aggregates: `MIN(date)` for the first tracked day and `GROUP BY date HAVING COUNT(*) = 5` for complete days.
- Qada is read as `GROUP BY date, prayer` in the window plus the existing totals.
- The coach reads only the last 36 days. Summary notifications and the Nafl tab also read a bounded window.
- Each History read runs in one transaction and refreshes on table changes.

## Findings during review
| ID | Severity | Finding | Action |
|---|---|---|---|
| B14-01 | Important | Upright heading was unstable and landscape mapping was inverted. | New `CompassHeading`; tests reproduce both old errors. |
| B14-02 | Important | A bounded read would lose the first tracked day, so untracked gaps would look like no data. | `MIN(date)` is carried into every bounded read; repository test. |
| B14-03 | Medium | Range and date in separate state values could trigger a mixed intermediate query. | Stored as one value. |
| B14-04 | Medium | Repeated identical notification taps must still reset the view. | Each request has a unique id. |
| B14-05 | Low | Sensor redraw at full rate would recompose the whole screen. | Redraw capped at about 30 per second. |
| B14-06 | Low | Some drivers report accuracy 0 on every sample. | Sample accuracy 0 is ignored; `onAccuracyChanged` still applies. |
| B14-07 | Low | Opening a day from a drill-down left the drill-down open. | Drill-down closes first. |
| B14-08 | Low | `NaflRecoveryTest` injected its failure into the old all-rows query. | Moved to the bounded query. |

## Verification
Fresh clean serial gate (build cache disabled):
```
./gradlew --no-daemon --no-build-cache --no-parallel --max-workers=1 clean testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest
./gradlew --no-daemon assembleRelease   # after commit (embeds the git revision)
```
- **342 unit/Robolectric tests: 0 failures, 0 errors, 0 skipped.** 36 are new in `phase22/` (`CompassHeadingTest` 15, `HistoryTest` 13, `HistoryRepositoryTest` 3, `Phase22UiTest` 5) and one redirect test was added to `SummaryNavigationTest`.
- `lintDebug`: **0 errors**, 131 warnings, 3 hints.
- Debug APK, instrumentation APK and the signed/minified release all build.

## Known limits
- The compass has not been run on a real phone. Heading accuracy, smoothing, the calibration thresholds and haptic feel need a device check, especially on the Fold's cover and inner screens.
- The accuracy percentage is an approximation from the sensor's reported quality.
- On the Day view, today so far is compared with the whole of yesterday.
- The old Insights "vs yesterday at the same time" table and the separate 5-week trend charts are not shown as their own panels; comparisons and charts are inside each section.
- Nafl item names are stored data and are shown as saved. Screens that were not changed still contain hardcoded English.
- The year grid draws one cell per day; smoothness on low-end phones is unverified.

No push or publication is part of this phase.
