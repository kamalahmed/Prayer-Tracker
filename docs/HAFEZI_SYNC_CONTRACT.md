# Hafezi Quran reading-stats sync contract

Agreed between the Prayer App (reader) and Hafezi Quran (provider). Both sides must match this document exactly.

## Provider (Hafezi Quran, `com.kamalahmed.hafeziquran`)

- Authority: `com.kamalahmed.hafeziquran.readingstats`. Exported, **read-only** `ContentProvider` (insert/update/delete not supported).
- Access control: only the caller `com.kamalahmed.prayerapp` whose signing certificate SHA-256 is
  `022dddfbdf9c07eef5f47e4cdf141782fbbeb2559ff7a1691ea381333dce481d` may read. Any other caller gets `SecurityException`.
- Hafezi calls `ContentResolver.notifyChange` on the days URI when stats change: at most once a minute, plus a trailing notification so the last change is delivered. A change of the sharing toggle is notified right away.
- Dates are local calendar days in the device's time zone. Rows are sorted by date ascending. Days with no reading time and no pages are skipped.
- `IllegalArgumentException` is thrown for a range longer than 400 days (exactly 400 is allowed), a bad date, `from` after `to`, or only one of `from`/`to`. Send both parameters or neither.
- MIME types: `vnd.android.cursor.dir/vnd.com.kamalahmed.hafeziquran.readingstats.days` and `vnd.android.cursor.item/vnd.com.kamalahmed.hafeziquran.readingstats.meta`.
- The caller check runs on every call, including `getType`, and accepts only the Prayer app's **current** signer (`apkContentsSigners` on API 28+, legacy `signatures` below). Hafezi declares `<queries><package android:name="com.kamalahmed.prayerapp"/></queries>` so it can see the caller.
- With sharing off, `/days` returns an empty cursor with the same columns, and `meta.sharing_enabled = 0`. Sharing is on by default.
- `updated_at` is when that day's totals last changed (epoch ms). Days saved by an older Hafezi use the end of the latest stored session on that day, or else the stats file's last write time.

### `content://com.kamalahmed.hafeziquran.readingstats/days?from=YYYY-MM-DD&to=YYYY-MM-DD`

- `from` and `to` are inclusive. Range is at most 400 days. With no parameters: the last 30 days.
- Columns:

| Column | Type | Meaning |
|---|---|---|
| `date` | TEXT | `yyyy-MM-dd`, the local calendar day as recorded by Hafezi |
| `reading_ms` | INTEGER | reading time that day, milliseconds |
| `pages` | INTEGER | pages read that day |
| `updated_at` | INTEGER | epoch milliseconds of the last change |

- Only days with data are returned.

### `content://com.kamalahmed.hafeziquran.readingstats/meta`

One row:

| Column | Type | Meaning |
|---|---|---|
| `schema_version` | INTEGER | `1` |
| `sharing_enabled` | INTEGER | `0` or `1` |

## Reader (Prayer App)

1. Manifest declares `<queries><package android:name="com.kamalahmed.hafeziquran"/></queries>`.
2. Before every query the reader checks the installed Hafezi signing certificate SHA-256 equals
   `00a5c0057d93be99ee557a8cd8524f35118ea5fd648784323d527a587e63e1e3`
   (`signingInfo` on API 28+: rotation history for a single signer, current signers when there are multiple; legacy `signatures` below API 28).
3. The reader reads `/meta` first. It imports only when `schema_version == 1` and `sharing_enabled == 1`.
4. The reader always sends both `from` and `to`, and splits longer windows into queries of at most 400 days. `IllegalArgumentException` from Hafezi is caught and shown as a quiet error status.
5. Status mapping:

| Situation | Status shown |
|---|---|
| Hafezi not installed | Hafezi not installed |
| Certificate mismatch | Verification failed |
| Provider missing (older Hafezi) | Update Hafezi |
| `SecurityException` | Verification failed |
| `sharing_enabled = 0` | Sharing off in Hafezi |
| `schema_version` not 1 | Update needed / unsupported format |
| Success | Connected, with last synced time |

   Every failure is quiet: nothing is written and the app never crashes.
6. Reads happen on app open/resume (throttled to once a minute), through a `ContentObserver` on the days URI while the app runs, once a day with WorkManager, and once after boot or app update.
7. Window: the last 30 days (today and the previous 29). The first sync offers a one-time backfill of up to 365 days, which runs only after the user agrees. After a backfill, later syncs keep the 365-day window refreshed.

## Merge rules (Prayer App Quran log, `nafl_log` rows with `itemId = 'quran'`)

Each Quran row has `countSource`, `pagesSource`, `minutesSource`: `""`, `"manual"` or `"hafezi"`.

- A user edit marks a field `manual` when its value changes, or when the user saves a non-zero value that had no source. Rows from before beta.20 (`""`) with a non-zero value are treated as manual.
- Manual fields are never overwritten or deleted.
- Auto data fills only empty fields (value 0 and not manual). A filled field is marked `hafezi`.
- A `hafezi` field follows Hafezi upwards only: `max(stored, Hafezi)`. It is never lowered, even if Hafezi later reports less or no longer returns the day.
- Minutes = `reading_ms` rounded to the nearest minute (`(ms + 30000) / 60000`).
- **Quran read** (`count = 1`) is set by Hafezi only when the day is not manually set and `reading_ms >= 60 000` (60 s, the same threshold Hafezi uses for its streak) **or** `pages >= 1`. Hafezi never unchecks a day.
- The date string is used as-is as the local day; it is never converted through a time zone. Days after today are ignored. Malformed rows are skipped.
- Each sync applies all days in one database transaction and is idempotent.
- Database v4 → v5 adds the three source columns with default `""`; every existing row is kept.
- Backups (database version 5) include the source columns. Backups from versions 1–4 restore with empty sources.

## Test harness

Prayer App: `app/src/test/java/com/kamalahmed/prayerapp/phase28/HafeziSyncTest.kt` registers `FakeHafeziProvider` with Robolectric for authority `com.kamalahmed.hafeziquran.readingstats`, installs a fake `com.kamalahmed.hafeziquran` package, and points the verifier at the fake certificate digest.

```
./gradlew testDebugUnitTest --tests '*phase28*'
```

Covered: happy path, IllegalArgumentException from the provider, range parameters, wrong certificate, missing package, older Hafezi without the provider, `SecurityException`, sharing off, unknown schema, manual wins, legacy rows treated as manual, monotonic update, idempotence, read threshold, time zones and future days, 365-day backfill, sync off, backup round trip, v4 → v5 migration keeping every row.

For a device test against the real Hafezi APK: install both release builds, open Settings › Quran, check the status reads Connected, read in Hafezi, return to the Prayer app and check the Quran log shows the minutes/pages with “From Hafezi Quran”.
