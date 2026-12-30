# Critical self-review — beta.19 / Phase 27

## Scope
Baseline `c9d459c` (beta.18). Version **0.1.0-beta.19 / 20**.
Fix blank Widget Studio previews; Bangla AM/PM → Latin `am` / `pm`. Room stays **v4**.

## Root cause (blank previews)
Widget Studio launched a concurrent `LaunchedEffect` Glance compose for every preview card. Concurrent Glance compositions cancelled each other; `runCatching` / `catch (Exception)` swallowed `CancellationException`, so `RemoteViews` stayed null and the host showed only the wallpaper gradient. Affects **English and Bangla** equally. Present since the studio preview existed (beta.15 locale renders already noted empty studio cards). Not caused by Bangla fonts, digits, or missing `bn` resources.

## Fix
- `WidgetPreviewHost.kt`: serialize Glance compose with a `Mutex`, rethrow `CancellationException`, draw `RemoteViews` to a `Bitmap`, show via Compose `Image`.
- `WidgetStudioScreen.kt`: load prayer data once (`LaunchedEffect(Unit)`); resume refresh only updates placed-widget lists.
- `WidgetUi.kt`: `stackAmPm = !use24h && style.showAmPm` so 12h `am`/`pm` is not clipped in tight widgets (EN and BN).

## Bangla am/pm
- `values-bn`: `time_am` / `time_pm` (and upper variants) → `am` / `pm`; related clock labels use Latin `am` / `pm`.
- Numbers stay Bangla digits next to Latin am/pm.
- Tests and `docs/BANGLA_STRINGS_REVIEW.md` updated (terms: AM / PM → am / pm).

## Verification
Fresh clean serial gate (build cache disabled):
```
./gradlew --no-daemon --no-build-cache --no-parallel --max-workers=1 clean testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest
./gradlew --no-daemon assembleRelease   # after commit (embeds the git revision)
```
- **397 unit/Robolectric tests: 0 failures, 0 errors, 0 skipped.** New: `phase27/WidgetStudioRenderTest` (EN+BN variance) and `WidgetPreviewBitmapTest` (every kind non-flat in both languages).
- `lintDebug`: **0 errors**, 138 warnings.
- Renders: `widget-renders/beta19/` (studio EN/BN + contact sheet).

## Known limits
- Not run on a real phone (Galaxy Z Fold report was the trigger).
- Previews still serialize; first open of Studio can take a second or two while bitmaps fill in.

No push or publication is part of this phase.
