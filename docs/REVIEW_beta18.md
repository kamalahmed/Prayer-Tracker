# Critical self-review — beta.18 / Phase 26

## Scope
Baseline `10115fa` (beta.17). Version **0.1.0-beta.18 / 19**.
Use এলার্ম for "alarm" in Bangla. Room stays **v4**.

## Changes
- 49 occurrences of অ্যালার্ম in 42 strings of `values-bn/strings.xml` became এলার্ম, including inflections such as এলার্মের. No other Bangla text in the app used the old word.
- Notification channels keep their ids. The prayer channels were already re-created on every app start, which updates their names and descriptions. The Quran reminder channels were only re-created when a reminder fired or the language changed, so app start now also refreshes them when they already exist.
- `docs/BANGLA_STRINGS_REVIEW.md` is regenerated. `docs/BANGLA_FIXES_beta17.md` is left as the historical record of beta.17.

## Verification
Fresh clean serial gate (build cache disabled):
```
./gradlew --no-daemon --no-build-cache --no-parallel --max-workers=1 clean testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest
./gradlew --no-daemon assembleRelease   # after commit (embeds the git revision)
```
- **394 unit/Robolectric tests: 0 failures, 0 errors, 0 skipped.** 2 are new in `phase26/BanglaAlarmTest.kt`.
- `lintDebug`: **0 errors**, 137 warnings, 3 hints.

## Known limits
- Notifications already showing keep their old text until replaced.
- Not run on a real phone.

No push or publication is part of this phase.
