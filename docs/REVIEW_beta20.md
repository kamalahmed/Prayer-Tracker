# Critical self-review — beta.20 / Phase 28

## Scope
Baseline `130f045` (beta.19). Version **0.1.0-beta.20 / 21**.
Fill the Quran reading log automatically from Hafezi Quran through its read-only provider. Database v4 → v5 (three source columns on `nafl_log`).

## Design
- `hafezi/HafeziVerifier`: before every read, checks the installed Hafezi certificate SHA-256 is `00a5c005…63e1e3`. API 28+: `signingInfo` (rotation history for one signer, current signers for multiple); legacy `signatures` below 28 or when `signingInfo` is missing. Then checks the provider is present.
- `hafezi/HafeziClient`: reads `/meta` (schema 1, sharing on), then `/days` with both `from` and `to`, split into chunks of at most 400 days. SecurityException, IllegalArgumentException and any other failure become a status, never a crash.
- `hafezi/HafeziReadingSync`: resume (throttled to once a minute), ContentObserver on the days URI while the app runs (debounced 1.5 s), daily WorkManager job, and one run after boot or app update. Window: last 30 days; optional one-time backfill of 365 days after the user agrees; after that, syncs keep 365 days refreshed.
- Merge (`HafeziMerge`): see `docs/HAFEZI_SYNC_CONTRACT.md`.
- Settings › Quran: toggle (on by default once Hafezi is detected), status, last synced time, Sync now, backfill. "From Hafezi Quran" labels on the Nafl Quran row and in History › Quran and its detail.
- Backup: database version 5 includes the source columns; versions 1–4 restore with empty sources. Merge restore lets the source follow whichever value wins, so a manual value stays manual.

## Merge rules chosen
- Manual fields are never overwritten or deleted. A field is manual when the user changes it, or saves a non-zero value that had no source. Rows from before beta.20 with a non-zero value count as manual.
- Hafezi fills only empty fields (0 and not manual) and marks them `hafezi`.
- A `hafezi` field grows with Hafezi but is never lowered.
- Minutes = reading_ms rounded to the nearest minute.
- Quran read is marked when reading_ms ≥ 60 s or pages ≥ 1, and only if the mark is not manual. Hafezi never unchecks a day.
- Dates are used as local day strings; future days are ignored.

## Verification
```
./gradlew --no-daemon --no-build-cache --no-parallel --max-workers=1 clean testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest
```
- **417 unit/Robolectric tests, 0 failures** (20 new in `phase28`).
- lintDebug: 0 errors, 141 warnings.

## Known limits
- The real end-to-end result against the Hafezi test APK is recorded in the release notes / report.
- A day the user saves as completely empty (never marked, 0 pages, 0 minutes) cannot be told apart from a day never touched, so Hafezi may fill it.

No push or publication is part of this phase.
