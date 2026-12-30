# Critical self-review — beta.17 / Phase 25

## Scope
Baseline `28a96e7` (beta.16). Version **0.1.0-beta.17 / 18**.
Bangla feedback: AM/PM wording, the shortened মাগ. on the home page, হিজরি তারিখ, and translations that looked cut off in the review file.

This is a local self-review (JVM/Robolectric), not a hardware or third-party audit. Room stays **v4**. Compass logic is unchanged.

## Findings
- **Cut-off translations:** not present in the app. The underlined entries are complete in `values-bn/strings.xml` and in the old review file. The wide three-column table was clipped at the right edge of the phone viewer.
- **মাগ. on the home page:** the home tracker always used the short prayer names, whatever the available space.
- **AM/PM:** পূর্বাহ্ণ/অপরাহ্ণ came from the Bangla strings. The last-update time and the system clock picker used the platform's own AM/PM words.

## Changes
- 63 Bangla strings changed: এএম / পিএম, হিজরি তারিখ, লাইট, consistent ধারাবাহিকতা and more natural wording. Full list in `docs/BANGLA_FIXES_beta17.md`.
- The home page always shows full Bangla prayer names. Other Bangla labels and widgets measure the full name and shorten it only when it does not fit. English labels are unchanged.
- The last-update time and the clock pickers use এএম / পিএম in Bangla.
- Letter spacing is off for Bangla headings.
- `docs/BANGLA_STRINGS_REVIEW.md` is now a stacked list that wraps on a phone.

## Verification
Fresh clean serial gate (build cache disabled):
```
./gradlew --no-daemon --no-build-cache --no-parallel --max-workers=1 clean testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest
./gradlew --no-daemon assembleRelease   # after commit (embeds the git revision)
```
- **392 unit/Robolectric tests: 0 failures, 0 errors, 0 skipped.** 9 are new in `phase25/` (`BanglaTruncationTest` 4, `BanglaLabelsTest` 5).
- `lintDebug`: **0 errors**, 137 warnings, 3 hints.

## Known limits
- The truncation test catches common cut-off patterns; it cannot judge whether a translation is natural.
- The clock picker relabels the system picker's AM/PM views. A phone maker's custom picker may keep its own words.
- Widget fitting relies on the size the launcher reports.
- Not run on a real phone.

No push or publication is part of this phase.
