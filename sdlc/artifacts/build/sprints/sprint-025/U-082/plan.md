---
artifact_type: plan
story_id: "U-082"
gate_id: "planning"
checkpoint: "planning"
verdict: "PASS"
agent: "Solution Architect"
timestamp: "2026-12-23T03:03:44Z"
iteration: 1
amendment: "A1"
base_commit: "9a455b6b"   # PLAN_HEAD; the start commit is read at I0
contracts_verified: ["CNTR-MODERNIZATION-004 v5 (approved; no change needed)"]
risks_identified: 9
---

# Implementation Plan: U-082 — A Failed SMS Query Is Not "No SMS", Skip Fails Cleanly, Every Cursor Is Closed (BUG-031, items 2, 3, 9, row I-6 of 7)

**The fix in short.** A new private method, `queryOrFail`, reports a failed query by a checked exception, so each caller must
say what a failure means. Upgrade seeding: no marker, no look-back in this run. Window query: no SMS in this run. Skip: one
warning, a failure, nothing written. The marker is looked for again under the record's lock. The second half of the
look-back moves into its own method, so that one `catch` closes both cursors. Forward rows are counted, not read, when the
record cannot hold any of them.

**SC-1 (section 9) is ruled:** ruling 132 (decision appendix, Record 37; dated note in the story) accepts the added method. The story's AC-12 wants the marker check inside
`seedSmsBackupRecord`. An existing test, which AC-11 says must pass unedited, forbids exactly that. The plan adds a method
beside it, which is what IC-1 asks for.

**Planning state.** Code was read with `git show HEAD:<path>` at `9a455b6b`. The working tree under `app/`, the build files
and `app/build` were not read. Nothing was run with Gradle. Line numbers are those of `9a455b6b`; tools locate places by text.

Short names: `Fetcher` = `service/BackupItemsFetcher.java`, `Prefs` = `preferences/DataTypePreferences.java`, `BW` =
`service/BackupWorker.kt`, `Builder` = `service/BackupQueryBuilder.java`, `Window` = `preferences/SmsBackupWindow.java`, all
under `app/src/main/java/com/zegoggles/smssync/`.

## Amendment A1 (after the plan gates)

Gates on iteration 1: plan-review PASS (nine observations), contract-verification PASS (four), expert-depth-check PASS (three "should", five
"could"). Written at `52fbf53d`; `git diff --stat 9a455b6b 52fbf53d -- app` is empty. The changes are worked into the sections, whose text governs.
**No embedded file changed:** E-1 to E-9, F-1, F-2, T-1 and T-2 keep their text and their blobs, and so do all 21 injections. Counts are as before:
17 tests, 12 injections, 9 re-runs, 26 Gradle runs, two sessions.

| Finding | Change, and where |
|---------|-------------------|
| Plan-review O-1; one work folder for both sessions | I5, "Resume check": a function `resume` that makes the folders, writes `pristine.sha256` from the log and the copies from the proven tree. 4.0: `WORK` is one folder, made by session 1. I4 writes the sha256 lines into the log by command. A lost folder: I5 |
| Plan-review O-2 (kill between the two writes of `apply 1`) | D9 names it. No tool change: nothing passes in that state, as the report says |
| Plan-review O-3 (the entry's own success is not checked) | **Script not changed:** in that case the files are restored and the script stops, only its message is wrong; a change would give T-2 a new blob for that. `resume` checks that the log can be written before the first injection; D10 explains the message |
| Plan-review O-4 (what moves for U-084) | 2.5 |
| Plan-review O-5 (provider dies after answering) | With depth S-1 |
| Plan-review O-6 (the reason of a failure in an injection run) | I5: the developer reads the `FAIL` lines; D10. Not put into T-1: its reason check is for the red run, and Truth's wording may change |
| Plan-review O-7 (no test for the seed cursor on a failing read) | "Not verified" 7. No test: the `finally` is unchanged and AC-6 does not name this cursor |
| Plan-review O-8, O-9 | I7 step 1: approved repeats count too; I5: the same path list as I7 |
| Contract O-1, H-1, H-2 | Section 10: the third command of AC-12; when H-1 and H-2 may be applied |
| Contract O-2, O-3 (U-084's item list; Record 37) | For the orchestrator. Record 37 is there now |
| Contract O-4: SC-1 is ruled | Introduction, I0 step 1, D1, section 9, verdict |
| Depth S-1, the silent short read | 2.1 "A short read", R9, "Not verified" 8, reliability row. **Not fixed here:** the story defines a failed query as null, `SQLiteException` or `NullPointerException`, and no criterion asks for more. Handed to U-084 as item 11 of BUG-031 |
| Depth S-2, what a failed seeding can lose | R3 replaced; new row in 2.4 |
| Depth S-3, "Done" after a failed window query | R1, usability row; handed to BUG-032, item 4 |
| Depth C-1 (`SQLiteException` while seed rows are read) | **Declined here, handed to U-084 with S-1.** Checked against the criteria: AC-5 is about the newest date ("throws `SQLiteException` from `getLong(0)`") and is met. AC-6 asks that an exception "leaves the method and both cursors are closed", for the window and forward rows. AC-1 and AC-2 speak of a query that fails, as defined. A cell of a seed row that throws `SQLiteException` is already read as `[BLOB]` (U-079), so only a failing *move* is left. It ends the run or Skip with nothing written. A test for it needs a cursor whose move throws, which the fixture's comment lists as not modelled. U-084 changes these loops for S-1 anyway |
| Depth C-2, a table of failure kinds | 2.1 |
| Depth C-3, C-4 | 2.3 |
| Depth C-5 (look for the marker again after a failed seeding) | **Declined here, noted for U-084** (2.5). It needs a failed query and an overlapping backup in the same moment, no criterion asks for it, and it would be a line without a test. What remains without it: that one run raises the watermark without looking back although a record exists |
| Depth, section 5: a successful seed followed by a later failure | One sentence in 2.1, "A partly processed run" |

## 0. Binding Inputs

- Story `sdlc/artifacts/build/sprints/sprint-025/U-082-late-visible-sms-look-back-robustness.md` (15 criteria, 2 integration criteria).
- BUG-031 items 2, 3, 7 (I-6), 9 and rulings 89 to 92, 119 (Q-2: Skip fails cleanly on a binary date).
- Conduct: rulings 18, 73, 81, 96, 100, 104, 116, 118 and 122 (lock-file rule, standing), 120 and 121 (coverage).
- REQ-MODERNIZATION-020 (AC-1, 7, 13, 16 to 18, 20), REQ-MODERNIZATION-015 AC-13 with CR-016.

## 1. Assumption Ledger

| # | Statement | How it is known |
|---|-----------|-----------------|
| L1 | Start blobs: `Fetcher` `6af6f455…`, `Prefs` `38de9961…`; both unchanged since `b39a3970` | `git rev-parse`, `git diff --name-only b39a3970 HEAD -- app` |
| L2 | **No earlier unbuilt story changes `Fetcher` or `Prefs`.** U-071: its plan edits build files, CI and documents; it names the two files only in a list of what other stories changed. U-072: story only, build files. U-076, U-077, U-078: neither is in their lists of edits (U-076 cites `Prefs` as read). U-081: plan edits `BW`, `RestoreWorker.kt`, a new `WorkerRetry.kt`, one test. U-083: story AC-14 lists `App.java`, two scheduler files and `BW` | read in the plans and stories; I0 is the judge |
| L3 | This plan edits **no line of `BW`**. It relies on five of its lines (the Skip call, the newest-date call, the two failure mappings, the broad catch). U-081 edits the start check and the two `Result.retry()` places, U-083 adds a check after `inferBackupType()` for `INCOMING` and `REGULAR` only; neither touches those lines | read; counted at I0 |
| L4 | The tests run as `MANUAL` or `SKIP`, so U-083's check never applies. `LateSmsHarness.backup` does not set the run attempt; `TestListenableWorkerBuilder` starts at **1**, not 0. No new test depends on it: there is no retry in any of them | read; U-075 Amendment A1 |
| L5 | `ContentResolver.query` returns null when no provider is found and for every `RemoteException`, `DeadObjectException` included; it calls `getCount()` before returning, so a failing database throws there | SDK 36 source |
| L6 | `CursorWindow.getLong` is documented to throw `SQLiteException` for a BLOB. That Robolectric's native SQLite does so is **proved by `realBinaryNewestDate_skip`**, not before. `MatrixCursor.getLong` instead parses the value's text (a byte array gives `NumberFormatException`), and U-079's `UnreadableCellCursor` returns the stored number, as its comment says | SDK 36 source; test |
| L7 | A binary date sorts above every number | U-079 S17 (desktop SQLite); proved again by the same test |
| L8 | `AbstractCursor.moveToPosition` is final and calls `onMove` once per real move; a move to the current position, before the first or behind the last row does not call it (story P-1) | SDK 36 source |
| L9 | U-079's `MmsWithAddressAndText` converts a whole MMS and can be used unedited (story P-2) | its tests are green at HEAD |
| L10 | `MainViewModel.kt:249` maps `WorkInfo.State.FAILED` to an error state, so a failed Skip shows as a failure, without its reason | read; contract, "Known gap" |
| L11 | Test count at `9a455b6b`: 881. At the start: recorded at I0, never a condition | `git grep` |
| L12 | Floors: `service` 0.70, `preferences` 0.65. At U-079's end: 1152/1316 and 448/547; both also count test classes in the package | `app/build.gradle`; evidence |

## 2. Design

### 2.1 Every SMS query of the look-back, the seeding and Skip

"Fails" is the story's term: null, `SQLiteException` or `NullPointerException`.

| Query, place at HEAD | A failure today | Harm today | After the fix |
|----------------------|-----------------|------------|---------------|
| Upgrade seed: `queryEntries(queryBuilder.buildSmsSeedQuery(watermark))` (`:77`) | an empty set; the marker is written | the SMS of the last six hours are uploaded again | one WARN; no marker; empty window; the forward query runs; **success**. The next run seeds |
| Window: `performQuery(queryBuilder.buildSmsWindowQuery(group, watermark))` (`:85`) | an empty cursor | **loss:** newer SMS raise the watermark; a late one leaves the window | one WARN; no SMS; MMS and calls go on; **success**; watermark and record untouched |
| Skip, newest date: `getMostRecentTimestamp(DataType.SMS)` (`:151`) | -1 is stored | the next backup uploads **every** SMS | the Skip warning; `IllegalStateException`; **failure**; nothing written |
| Skip, seed: `queryEntries(queryBuilder.buildSmsSeedQuery(newest))` (`:153`) | the watermark is set, nothing recorded | skipped SMS are uploaded | as above |
| Forward (`:57`, `:96`), MMS, call log (`:57`, `:190`) | "nothing found"; "error querying DB" for an exception | none for a backup | unchanged, same log line |

**The danger to exclude is real at HEAD** in the second and third row: `failedWindow_…` and `failedNewest_…` show it.

**Other exceptions.** `SecurityException` (a permission revoked during the run) already leaves the fetch and ends as
`missing_permission` (`BW:223`, `:288`). `IllegalStateException` and the rest reach the broad catch (`BW:172`) and end as a
failure. Both happen before anything is written, for the backup and for Skip, where the write is the last step. Unchanged.

**No retry.** Today only mail failures are retried (`BW:171`, `:287`); the contract's Error Handling gives a failure that is not
retried as `Result.failure()`, and U-081 puts a cap on the retries there are. A failed window query is not a failed run: MMS and calls were backed up, and the next trigger catches up. A failed
Skip was asked for on the screen and is pressed again. So U-081's helper is not involved.

**Every kind of failure.** The rule: what the old code took for "empty" is caught; everything else already stopped the run and still does. Nothing that
throws can store a wrong fact, because Skip writes last and the watermark is written only after an upload.

| Kind | At the query | Later, while rows are read |
|------|--------------|-----------------------------|
| null: no such provider, or any `RemoteException` | **Caught** | A dead provider gives no error at all: "A short read" |
| `DeadObjectException` | The platform asks once more, then answers null: **caught**. Wrapped in a `RuntimeException` by a provider: let through, the run fails | The same |
| `SQLiteException` (disk, corrupt or locked database) | **Caught.** The platform counts the rows inside `query`, so most such errors appear here | Newest date: **caught** (item 9). A cell in the look-back: read as `[BLOB]` (U-079). A failing move: let through; nothing is written; both cursors are closed. In Skip without its warning, and the provider's own text reaches the log, as today: for U-084 (C-1) |
| `NullPointerException` | **Caught**, as before this story | Let through |
| `SecurityException` (permission revoked) | Let through on purpose: `missing_permission` tells the user what to do; "failed, try again" would hide it | The same |
| `IllegalArgumentException` (a provider rejects a column or selection) | Let through: an error that repeating does not cure must not look like a passing one. The run fails, MMS and calls included, as today | The same |
| `OperationCanceledException` | Cannot come from the app, which passes no cancellation signal. From a provider: let through, the run fails | The same |
| `IllegalStateException` (a row does not fit the cursor's window) | - | Let through; both cursors are closed (AC-6) |

The window query reads the same columns as the forward query, so a provider that rejects a column has always stopped SMS backup.

**A short read: not cured here.** If the provider dies while rows are being read, or gives no further page, the platform's cursor does not throw.
`BulkCursorToCursorAdaptor.onMove` returns false, and `moveToNext` answers as at the end of the rows (read, SDK 36). The seed loop then stores
an incomplete record, so the missing SMS are uploaded again. The window loops do not see a late SMS, and newer ones raise the watermark past it: the loss of AC-3 by
another door. `newestSmsDate` would store -1; that is practically excluded, because a database cursor arrives with its first page (recalled).
- *What helps already:* a provider that is dead **at the query** is caught. The forward rows are safe: they are uploaded in date order, so what is not
  read stays above the watermark.
- *What does not help:* `queryOrFail` cannot see it, and nothing compares the number of rows read with the number announced.
- *What would:* that comparison. On the app's side `getCount()` of a provider's cursor returns the number sent along with the cursor; it neither fills a
  window nor fails unless the cursor is closed (read). The filling happens in the provider, inside `query`. A `SQLiteCursor` used directly does fill on its
  first `getCount()` and can throw there.
- *How likely:* it needs more rows than one cursor window holds, and a death between two pages. Android normally ends the app too when such a provider
  dies (a comment in `ContentResolver.query`; not observed).

It is item 11 of BUG-031, for story U-084, which changes the same loops.

**A partly processed run.** The fetch ends before the first upload (`BW:263`), so no item of the run is uploaded when an SMS
query fails. What earlier runs recorded stays; so does a successful seeding of the same run, which is true whatever
fails after it. The second fetch after a token refresh (`BW:478`) takes the same path.

**Item 9.** The newest date is read inside the same method; `SQLiteException` from `getLong` counts as a failed query. The
seed rows need nothing new: their reader (U-079) gives no entry for a binary date. A row of the *seed* query that cannot be
read for another reason (for example `IllegalStateException`) fails Skip without a change, but without the Skip warning;
the story asks for no more.

**What is logged.** One WARN per failure, with the query's name and the exception's class: `BackupItemsFetcher: Skip not
done, nothing is changed, the seed query failed (SQLiteException)`. The exception thrown out of Skip has no cause on purpose:
the worker logs it with its stack and puts its message into the result, and a provider's message may quote a row.

**Upgrade with a failed seeding, precisely.** The window is empty, not skipped: the forward rows are still compared with the
record, so a row a restore has just inserted above the watermark is not uploaded (REQ-020 AC-16). The guard
`failedSeed_upgrade_restoredSmsAboveTheWatermark_notUploaded` pins this; injection M-F12 is the simpler form that breaks it.

### 2.2 The marker under the lock (item 2 d)

`seedSmsBackupRecordUnlessMarked(entries)` in `Prefs` holds `SMS_RECORD_LOCK`, looks for the marker, and only without one
calls the unchanged `seedSmsBackupRecord` (Java locks can be taken again by the same thread). If an overlapping backup has
written the marker, nothing is written, and the run goes on with that backup's record.

**Why not inside `seedSmsBackupRecord`, as the story words it.** `LateVisibleSmsOverlapAndGuardsTest.kt:215` calls that
method while another thread's first append has already written the marker, and expects every entry to be kept (`:227`).
BUG-031 asked to check this ("Not verified", 2). Run on the real `Prefs` with stand-in Android classes: 0 of 600 entries lost
with the new method beside it; **150 of 600 lost** with the check inside, in three runs out of three.

### 2.3 Every cursor

| Cursor | Opened (HEAD) | Closed today | After the fix |
|--------|---------------|--------------|---------------|
| Seed (upgrade, Skip) | `:163` | `finally`, `:170` | the same `finally`, in `entriesOf` |
| Newest date | `:190` | `finally`, `:198` | Skip's own reader has the same `finally`; the old one is unchanged |
| Window | `:85` | normal path without late rows `:133`; with late rows by the worker's `finally` (`BW:292`) through the merged cursor; exception only up to `:102` | exception anywhere until the rows are handed over |
| Forward | `:96` | by the worker; **on an exception: never** | the same `catch` closes it |

- *Early return* (window failed): nothing is open. *No forward query* (limit used up): nothing to close.
- *Cancellation* (U-074): the fetch does not suspend, so no cancellation can arise in it. Later the worker's `finally` runs.
- The `catch` is for `RuntimeException`; an `Error` ends the process.
- *Why by hand:* `try`-with-resources (the code level is Java 17) would fit the seed and newest-date cursors, where `finally` is kept as in the existing code; it
  does not fit the window and forward cursors, which must stay open on success because the worker closes them.
- Not here: cursors of `BulkFetcher` when a later type throws, and the second fetch after a token refresh (BUG-035).

**The unneeded read** is `for (int i = 0; forward.moveToPosition(i); i++)` (`:125`). With no entry above the watermark its
body never reads a row, but on a phone each move can fetch a page of the backlog from the provider. The new condition counts
to `getCount()`, which `:132` already asks for. The rows, their order and the limit stay. The plan measures moves (0 for 10
and for 100 rows, was 10 and 100), **not time**. Two side effects, both harmless: `getCount()` is asked once per row, but only returns a stored number; and a
forward row that cannot be loaded now fails when the upload reaches it, after the rows before it are uploaded and recorded, and no longer in the fetch.

### 2.4 Alternatives not chosen

| Alternative | Why not |
|-------------|---------|
| A nullable result instead of an exception | Loses the exception's class for the log, and a forgotten null check brings the defect back |
| Fail the whole run on a failed window query | MMS and calls would stop too; ruling 92 (Q-2) says "takes no SMS" |
| Retry | See 2.1 |
| Give `getMostRecentTimestamp` a failure | IC-1 and `BackupItemsFetcherTest` freeze -1; Skip for MMS and calls is outside this story |
| A second newest-date query that ignores binary dates | Ruled out (story, item 9) |
| Edit the lock test | AC-11 |
| Take no SMS after a failed seeding, as after a failed window query | It would lose less (R3): the watermark would stay, and the forward query of the next run would still find an SMS dated above it. But AC-1 asks for the SMS above the watermark, and a seeding that fails on every run would stop SMS backup altogether. Before U-070 such an SMS was lost too |
| Look for the marker again after a failed seeding | Amendment A1, C-5 |
| Indent the whole second half into the `try` | About 35 changed lines, and U-084 edits them next. The extracted method keeps every line of it |

### 2.5 What stays for story U-084, and what it will find

| U-084's item | Place | Touched here? |
|--------------|-------|---------------|
| The restore's raise outside the lock | `RestoreWorker.kt`, the raise after the insert | No |
| Forward query reads the watermark again | `Builder:113`, `Fetcher:96-97` | No; both lines unchanged |
| Rows compared with both reads of the record; the per-run limit (items 8, 10) | `Fetcher:83`, `:106`, `:110`, `:126` | `:83`, `:110`, `:126` unchanged. **`:106` moves into the `try`** (four more spaces) and its result is passed to `selectRows`, so U-084 can pass the union of both reads there |
| Comments `Fetcher:51-55`, `:66-68`; log line and comments in `BW`, `K9MailTransport`, `MessageConverter` | - | No |

U-084 must anchor on the text after this story; its start conditions say so. Its P-5 (`forwardRowsNotRead`) holds as long as
the count of entries above the watermark is taken from the set the rows are compared with.

Also for U-084:
- The comment above the second read is indented with it. The filtering and the "late SMS" log line now stand in the static method `selectRows`, which gets the
  record as a parameter. U-084's line numbers shift.
- New work from this story's gates: item 11 of BUG-031 (the short read) with C-1 (a `SQLiteException` from a move over the seed rows, treated as a failed
  query); and C-5 (after a failed seeding, use the record of a backup that has seeded meanwhile).

## 2a. Patterns, Anti-Patterns and Sources

Books recalled, not opened; SDK sources read.

- **Special Case / Null Object** (Fowler, *Patterns of Enterprise Application Architecture*; recalled). `performQuery` returns
  an empty cursor for a failure. Right where both cases mean the same; the defect came from reusing it where the answer is
  stored. It stays for the first kind only.
- **Fail fast; checked exceptions for recoverable conditions** (Bloch, *Effective Java*, items 70 and 73; recalled). The
  exception is private, translated at the boundary, and names the query.
- **Double-checked test under a lock** (Goetz, *Java Concurrency in Practice*, "check-then-act"; recalled). The upgrade path
  was check, query, act without a lock; the query must stay outside it, so the check is repeated inside.
- **Execute-around / resource owner** (recalled). One frame owns both cursors until they are handed over.
- **Decorator and Saboteur** (Meszaros, *xUnit Test Patterns*; recalled): `SmsProviderFaults`.
- *Anti-patterns avoided:* error hiding (a catch that returns a plausible value); duplicated knowledge (the set of
  "failures" is decided in `queryOrFail` only, and `performQuery` calls it); a message copied from a foreign exception.
- Sources read: `AbstractCursor`, `MatrixCursor`, `MergeCursor`, `CursorWindow`, `ContentResolver` of SDK 36.

## 3. Exact Changes

Each old text occurs exactly once. The tool of section 3.3 reads the edits from this file and applies them; it refuses if a
text does not occur exactly once, keeps the file's line endings and compares the result's blob.

| State | `Fetcher` | `Prefs` | numstat against the start |
|-------|-----------|---------|---------------------------|
| start | `6af6f4551e551b23bc056a08afef53e694a4900d` | `38de99619791a23222c6db1b26f6e49a6a8ae2bb` | - |
| after part 1 | `d19d7acdd977dfb364ad376166926cca0d616fbd` | `59575cd3494a4d7ad258f5808a8bdb47a1132068` | - |
| after part 2 (fixed) | `10f5afbab75dddf79ad682bba122b7d337624ba4` | `59575cd3494a4d7ad258f5808a8bdb47a1132068` | `96 24` and `14 0` |

### 3.1 Edits

#### E-1 Fetcher part 1 (item 2 a, d, c: the seeding and the window query)

old:
```java
            final Set<String> seed = queryEntries(queryBuilder.buildSmsSeedQuery(watermark));
            preferences.seedSmsBackupRecord(seed);
            Log.i(TAG, String.format(Locale.ENGLISH,
                    "BackupItemsFetcher: look-back seeded %d SMS already on the phone (upgrade)", seed.size()));
        }
        // First read: only to size the forward query's LIMIT.
        final Set<String> before = preferences.getSmsBackupRecord();

        final Cursor window = performQuery(queryBuilder.buildSmsWindowQuery(group, watermark));
```
new:
```java
            try {
                final Set<String> seed = entriesOf(queryOrFail(queryBuilder.buildSmsSeedQuery(watermark), "seed query"));
                // U-082: false when an overlapping backup has seeded in the meantime; its record is used.
                if (preferences.seedSmsBackupRecordUnlessMarked(seed)) {
                    Log.i(TAG, String.format(Locale.ENGLISH,
                            "BackupItemsFetcher: look-back seeded %d SMS already on the phone (upgrade)", seed.size()));
                }
            } catch (QueryFailedException e) {
                // U-082: a failed query is not "no SMS". No marker is written and this run does not
                // look back; the next run seeds. Rows a restore recorded are still filtered below.
                Log.w(TAG, "BackupItemsFetcher: this backup does not look back, " + e.getMessage());
                lookBack = false;
            }
        }
        // First read: only to size the forward query's LIMIT.
        final Set<String> before = preferences.getSmsBackupRecord();

        final Cursor window;
        try {
            window = lookBack ? queryOrFail(queryBuilder.buildSmsWindowQuery(group, watermark), "window query") : emptyCursor();
        } catch (QueryFailedException e) {
            // U-082: newer SMS would raise the watermark past a late one nobody has looked for, so
            // this run takes no SMS at all and the next one catches up.
            Log.w(TAG, "BackupItemsFetcher: SMS are left to the next backup, " + e.getMessage());
            return emptyCursor();
        }
```

#### E-2 Fetcher part 1 (the flag)

old:
```java
        if (!preferences.hasSmsBackupRecordMarker()) {
```
new:
```java
        boolean lookBack = true;
        if (!preferences.hasSmsBackupRecordMarker()) {
```

#### E-3 Fetcher part 1 (items 2 b and 9: Skip)

old:
```java
     * @return the number of SMS recorded
     * @throws SecurityException if app does not hold necessary permissions
     */
    public int skipSms(@NonNull DataTypePreferences preferences) {
        final long newest = getMostRecentTimestamp(DataType.SMS);
        final Set<String> seed = newest > 0
                ? queryEntries(queryBuilder.buildSmsSeedQuery(newest))
                : new HashSet<String>();
        preferences.setSmsWatermarkAndSeed(newest, seed);
```
new:
```java
     * <p>U-082: when a query fails, or the newest date is not a number, nothing is written.
     *
     * @return the number of SMS recorded
     * @throws SecurityException if app does not hold necessary permissions
     * @throws IllegalStateException if the phone's SMS cannot be read; the message carries no provider text
     */
    public int skipSms(@NonNull DataTypePreferences preferences) {
        final long newest;
        final Set<String> seed;
        try {
            newest = newestSmsDate();
            seed = newest > 0
                    ? entriesOf(queryOrFail(queryBuilder.buildSmsSeedQuery(newest), "seed query"))
                    : new HashSet<String>();
        } catch (QueryFailedException e) {
            Log.w(TAG, "BackupItemsFetcher: Skip not done, nothing is changed, " + e.getMessage());
            // Without the cause: the worker logs this exception, and a provider's message may quote a row.
            throw new IllegalStateException("Skip not done, " + e.getMessage());
        }
        preferences.setSmsWatermarkAndSeed(newest, seed);
```

#### E-4 Fetcher part 1 (the reader of the seed rows takes an open cursor)

old:
```java
    private @NonNull Set<String> queryEntries(@Nullable BackupQueryBuilder.Query query) {
        final Set<String> entries = new HashSet<String>();
        final Cursor cursor = performQuery(query);
        try {
```
new:
```java
    /** Skip's newest SMS date; -1 only when the phone has no SMS (getMostRecentTimestamp also answers -1 for a failure). */
    private long newestSmsDate() throws QueryFailedException {
        final Cursor cursor = queryOrFail(queryBuilder.buildMostRecentQueryForDataType(DataType.SMS), "newest-date query");
        try {
            if (!cursor.moveToFirst()) return DataType.Defaults.MAX_SYNCED_DATE;
            return cursor.getLong(0);
        } catch (SQLiteException e) { // BUG-031 item 9: a binary date cannot be read as a number
            throw new QueryFailedException("newest-date query", e);
        } finally {
            cursor.close();
        }
    }

    /** Reads the record entries of the rows and closes the cursor. */
    private static @NonNull Set<String> entriesOf(@NonNull Cursor cursor) {
        final Set<String> entries = new HashSet<String>();
        try {
```

#### E-5 Fetcher part 1 (one place that decides what a failed query is)

old:
```java
    @SuppressLint("Recycle")
    private @NonNull Cursor performQuery(@Nullable BackupQueryBuilder.Query query) {
        if (query == null) return emptyCursor();
        try {
            final Cursor cursor = resolver.query(
```
new:
```java
    /**
     * U-082: a query got no answer. The message names the query and the class of the exception,
     * never the exception's own text. Checked, so that every caller states what a failure means.
     */
    private static final class QueryFailedException extends Exception {
        QueryFailedException(@NonNull String query, @Nullable RuntimeException cause) {
            super("the " + query + " failed (" + (cause == null ? "no cursor" : cause.getClass().getSimpleName()) + ")", cause);
        }
    }

    /** For callers to whom "failed" and "nothing found" are the same: forward SMS, MMS, call log. */
    private @NonNull Cursor performQuery(@Nullable BackupQueryBuilder.Query query) {
        if (query == null) return emptyCursor();
        try {
            return queryOrFail(query, "query");
        } catch (QueryFailedException e) {
            if (e.getCause() != null) Log.w(TAG, "error querying DB", e.getCause());
            return emptyCursor();
        }
    }

    /** U-082: for callers that store or act on the answer; {@code name} is for the log. */
    @SuppressLint("Recycle")
    private @NonNull Cursor queryOrFail(@NonNull BackupQueryBuilder.Query query, @NonNull String name)
            throws QueryFailedException {
        final Cursor cursor;
        try {
            cursor = resolver.query(
```

#### E-6 Fetcher part 1 (the end of the same method)

old:
```java
            return cursor == null ? emptyCursor() : cursor;
        } catch (SQLiteException e) {
            Log.w(TAG, "error querying DB", e);
            return emptyCursor();
        } catch (NullPointerException e) {
            Log.w(TAG, "error querying DB", e);
            return emptyCursor();
        }
    }
```
new:
```java
        } catch (SQLiteException | NullPointerException e) {
            throw new QueryFailedException(name, e);
        }
        if (cursor == null) throw new QueryFailedException(name, null);
        return cursor;
    }
```

#### E-7 Prefs part 1 (item 2 d: the marker is looked for again under the lock)

old:
```java
    /**
     * Skip (REQ-MODERNIZATION-020 AC-13): the SMS watermark is set outright, as Skip always did,
```
new:
```java
    /**
     * U-082 (BUG-031, item 2 d): {@link #seedSmsBackupRecord} for a backup that found no marker and
     * then queried the phone. If an overlapping backup has written the marker since, nothing is
     * written: an SMS that became visible in between would be recorded although nobody uploaded it.
     * The check and the write are under one hold of the lock, which this thread may take again.
     *
     * @return true when the entries and the marker were written
     */
    public boolean seedSmsBackupRecordUnlessMarked(@NonNull Collection<String> entries) {
        synchronized (SMS_RECORD_LOCK) {
            return !hasSmsBackupRecordMarker() && seedSmsBackupRecord(entries);
        }
    }

    /**
     * Skip (REQ-MODERNIZATION-020 AC-13): the SMS watermark is set outright, as Skip always did,
```

#### E-8 Fetcher part 2 (item 3: both cursors are closed on an exception)

old:
```java
        } catch (RuntimeException e) {
            window.close();
            throw e;
        }

        // Second read, after both queries have returned (REQ-MODERNIZATION-020 AC-16 with a restore
        // running at the same time): every restored row these queries returned is in this read.
        final Set<String> record = preferences.getSmsBackupRecord();
```
new:
```java

            // Second read, after both queries have returned (REQ-MODERNIZATION-020 AC-16 with a restore
            // running at the same time): every restored row these queries returned is in this read.
            final Set<String> record = preferences.getSmsBackupRecord();
            return selectRows(record, watermark, max, remaining, window, forward);
        } catch (RuntimeException e) {
            // U-082: until the rows are handed over, nobody else can close these cursors.
            window.close();
            if (forward != null) forward.close();
            throw e;
        }
    }

    /** The rows of both queries that the record does not hold. If it throws, the caller closes both cursors. */
    private static @NonNull Cursor selectRows(@NonNull Set<String> record, long watermark, int max, int remaining,
                                              @NonNull Cursor window, @Nullable Cursor forward) {
```

#### E-9 Fetcher part 2 (item 3: the backlog is not read for nothing)

old:
```java
            for (int i = 0; forward.moveToPosition(i); i++) {
```
new:
```java
            // U-082: without an entry above the watermark no forward row can be recorded, so the rows
            // are only counted here; moving through them would read the whole backlog once for nothing.
            for (int i = 0; entriesAbove > 0 ? forward.moveToPosition(i) : i < forward.getCount(); i++) {
```

### 3.2 New files

Written by the tool (LF). Blobs: F-1 `81bc44588cce30dc3fe4b0ac58f65f65324d132c`, F-2 `26b6707e2655d20225a06d69d5a4e0165f3804ce`.
F-1 wraps `ProviderDouble` and is registered over it for `sms`, as U-079's `BinaryCellProvider` is. Its cursor throws from `getLong` as well as
from `getString`, which the older fixture does not; `realBinaryNewestDate_skip` compares it with the platform's cursor.

#### F-1 `app/src/test/java/com/zegoggles/smssync/service/SmsProviderFaults.kt`

```kotlin
package com.zegoggles.smssync.service

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri

/** U-082: the SMS queries the app sends, told apart by their projection and selection. */
internal enum class SmsQuery {
    /** Skip: the date of the newest SMS. */
    NEWEST_DATE,
    /** Upgrade and Skip: the SMS that count as backed up. */
    SEED,
    /** The look-back below the watermark. */
    WINDOW,
    /** The SMS above the watermark. */
    FORWARD;

    companion object {
        fun of(projection: Array<out String>?, selection: String?): SmsQuery = when {
            selection == "type <> ?" -> NEWEST_DATE
            selection?.startsWith("date > ? AND date <= ? AND type <> ?") == true -> if (projection == null) WINDOW else SEED
            selection?.startsWith("date > ? AND type <> ?") == true -> FORWARD
            else -> throw AssertionError("SmsQuery: unrecognised selection [$selection]")
        }
    }
}

/** U-082: the cell ([row], [column]) throws from its read number [atRead] on (1 is the first). */
internal class CellFault(val row: Int, val column: String, val atRead: Int, val exception: () -> RuntimeException)

/**
 * U-082: a MatrixCursor that counts its moves and throws when the cell of [fault] is read with
 * getString or getLong. AbstractCursor.moveToPosition is final and calls onMove for every real move,
 * so onMove is where moves are counted; a move to where the cursor already is, before the first row
 * or behind the last one is not a move. Whether it was closed is isClosed.
 */
internal class WatchedCursor(private val names: Array<String>, private val fault: CellFault?) : MatrixCursor(names) {
    var moves = 0
        private set
    private var reads = 0

    override fun onMove(oldPosition: Int, newPosition: Int): Boolean {
        moves++
        return super.onMove(oldPosition, newPosition)
    }

    override fun getString(column: Int): String? {
        failIfMarked(column)
        return super.getString(column)
    }

    override fun getLong(column: Int): Long {
        failIfMarked(column)
        return super.getLong(column)
    }

    private fun failIfMarked(column: Int) {
        val f = fault ?: return
        if (position != f.row || names[column] != f.column) return
        reads++
        if (reads >= f.atRead) throw f.exception()
    }
}

/**
 * U-082 (BUG-031, item 7, row I-6): the SMS authority of a [ProviderDouble] that can fail. Every
 * call goes to [rows], which selects, sorts and records as before, and the result is copied into a
 * [WatchedCursor]. For a chosen query it can instead give another answer (null, an exception, or any
 * cursor), or return a cursor with one unreadable cell.
 *
 * Still not modelled: the paging of a real cursor window (a row too big for it, or a window that
 * cannot be filled, fails in the move and not in the read), and the database's own ordering of a
 * binary date (above every number); [rows] compares and sorts by the row's stored date.
 */
internal class SmsProviderFaults(private val rows: ProviderDouble) : ContentProvider() {
    private val answers = mutableMapOf<SmsQuery, () -> Cursor?>()
    private val cells = mutableMapOf<SmsQuery, CellFault>()
    private val returned = mutableListOf<Pair<SmsQuery, WatchedCursor>>()

    /** From now on [query] is answered by [answer], which returns a cursor or null, or throws. */
    fun answer(query: SmsQuery, answer: () -> Cursor?) { answers[query] = answer }

    /** From now on the cursors of [query] have an unreadable cell. */
    fun markCell(query: SmsQuery, fault: CellFault) { cells[query] = fault }

    /** Ends every fault. */
    fun clear() {
        answers.clear()
        cells.clear()
    }

    /** The cursor the last [query] returned. */
    fun lastCursor(query: SmsQuery): WatchedCursor = returned.last { it.first == query }.second

    override fun onCreate() = true
    override fun getType(uri: Uri): String? = rows.getType(uri)
    override fun insert(uri: Uri, values: ContentValues?): Uri? = rows.insert(uri, values)
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?) =
        rows.update(uri, values, selection, selectionArgs)
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?) =
        rows.delete(uri, selection, selectionArgs)

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?,
                       selectionArgs: Array<out String>?, sortOrder: String?): Cursor? {
        val query = SmsQuery.of(projection, selection)
        answers[query]?.let { return it() }
        val source = rows.query(uri, projection, selection, selectionArgs, sortOrder) ?: return null
        val copy = WatchedCursor(source.columnNames, cells[query])
        while (source.moveToNext()) {
            copy.addRow(Array<Any?>(source.columnCount) { column ->
                when (source.getType(column)) {
                    Cursor.FIELD_TYPE_NULL -> null
                    Cursor.FIELD_TYPE_INTEGER -> source.getLong(column)
                    else -> source.getString(column)
                }
            })
        }
        source.close()
        returned.add(query to copy)
        return copy
    }
}
```

#### F-2 `app/src/test/java/com/zegoggles/smssync/service/SmsProviderFaultsTest.kt`

```kotlin
package com.zegoggles.smssync.service

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.provider.CallLog
import android.util.Log
import androidx.work.ListenableWorker
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.preferences.DataTypePreferences
import com.zegoggles.smssync.service.SmsFixture.D
import com.zegoggles.smssync.service.SmsFixture.HOUR
import com.zegoggles.smssync.service.SmsFixture.INBOX
import com.zegoggles.smssync.service.SmsFixture.SENT
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/**
 * U-082 (BUG-031, items 2, 3 and 9): a failed SMS query is not taken for "no SMS", Skip changes
 * nothing when it cannot read the phone's messages, and the look-back closes what it opens. Driven
 * through BackupWorker.doWork, except the cursor tests (AC-6, AC-7), which call the fetcher.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class SmsProviderFaultsTest {

    private lateinit var h: LateSmsHarness
    private lateinit var faults: SmsProviderFaults
    private val preferences: DataTypePreferences get() = h.dataTypePreferences

    /** The two ways a query fails: no cursor, and an exception whose own text quotes a message. */
    private val noCursor: () -> Cursor? = { null }
    private val exception: () -> Cursor? = { throw SQLiteException("fixture: $SENDER $TEXT") }

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        h = LateSmsHarness(RuntimeEnvironment.application)
        faults = SmsProviderFaults(h.sms)
        registerProvider(h.context, "sms", faults)
    }

    /** One backup, which must succeed. */
    private fun backup(): RecordingTransport {
        val transport = RecordingTransport()
        assertThat(h.backup(transport)).isInstanceOf(ListenableWorker.Result.Success::class.java)
        return transport
    }

    /** What a backup uploaded, in order, as "TYPE id". */
    private fun uploads(t: RecordingTransport) = t.appended.map {
        Regex("X-smssync-datatype=([A-Z]+)").find(it.canonical)!!.groupValues[1] + " " + it.smsId
    }

    private fun values(date: Long, text: String) = ContentValues().apply {
        put("date", date); put("address", SENDER); put("body", text); put("type", INBOX); put("read", 1)
    }

    private fun establishWatermarkAtD() {
        val id = h.sms.add(D, SENDER, "watermark row")
        assertThat(uploads(backup())).containsExactly("SMS $id")
        assertThat(h.watermark()).isEqualTo(D)
        assertThat(preferences.hasSmsBackupRecordMarker()).isTrue()
    }

    // ---- AC-1: the upgrade -----------------------------------------------------------------------

    private fun failedSeedAtUpgrade(failure: () -> Cursor?) {
        preferences.setMaxSyncedDate(DataType.SMS, D)
        h.sms.add(D - 2 * HOUR, SENDER, "old 1")
        h.sms.add(D - HOUR, SENDER, "old 2")
        val above = h.sms.add(D + MINUTE, SENDER, "above the watermark")
        faults.answer(SmsQuery.SEED, failure)
        assertThat(uploads(backup())).containsExactly("SMS $above")
        assertWithMessage("marker after the failed seeding").that(preferences.hasSmsBackupRecordMarker()).isFalse()

        faults.clear()
        assertWithMessage("transport calls of the run that seeds").that(backup().calls).isEmpty()
        assertWithMessage("marker after the seeding").that(preferences.hasSmsBackupRecordMarker()).isTrue()

        val late = h.sms.add(D - 3 * HOUR, SENDER, "visible late")
        assertThat(uploads(backup())).containsExactly("SMS $late")
        assertThat(backup().calls).isEmpty()
    }

    /** AC-1, the query returns null. */
    @Test
    fun failedSeed_upgrade_noCursor() = failedSeedAtUpgrade(noCursor)

    /** AC-1, the query throws. */
    @Test
    fun failedSeed_upgrade_exception() = failedSeedAtUpgrade(exception)

    /** Guard: also in the run without a look-back, a restored SMS above the watermark is not uploaded. */
    @Test
    fun failedSeed_upgrade_restoredSmsAboveTheWatermark_notUploaded() {
        preferences.setMaxSyncedDate(DataType.SMS, D)
        preferences.recordRestoredSms(values(D + MINUTE, "restored"))
        h.sms.add(D + MINUTE, SENDER, "restored")
        val new = h.sms.add(D + 2 * MINUTE, SENDER, "new")
        faults.answer(SmsQuery.SEED, noCursor)
        assertThat(uploads(backup())).containsExactly("SMS $new")
    }

    // ---- AC-2, AC-5: Skip ------------------------------------------------------------------------

    /** Everything Skip can change: the three watermarks, the record and the marker. */
    private fun state(): List<Any> =
        DataType.values().map { preferences.getMaxSyncedDate(it) } +
            preferences.getSmsBackupRecord() + preferences.hasSmsBackupRecordMarker()

    private fun skipWarnings() = workerLogs(Log.WARN).map { it.msg }.filter { it.startsWith("BackupItemsFetcher: Skip not done") }

    /**
     * Skip on a phone with SMS, an MMS and a call newer than the stored watermarks, a record and no
     * marker (so that a written marker shows); [query] fails for the reason [cause] once [arrange] ran.
     */
    private fun skipFails(query: String, cause: String, arrange: () -> Unit) {
        h.sms.add(D - HOUR, SENDER, TEXT)
        h.sms.add(D + HOUR, SENDER, TEXT)
        h.registerMms().add(D / 1000 + 60, null, null, type = SENT)
        h.registerCallLog().add(D + MINUTE, SENDER, null, type = CallLog.Calls.INCOMING_TYPE)
        preferences.setBackupEnabled(true, DataType.CALLLOG)
        preferences.setMaxSyncedDate(DataType.SMS, D)
        preferences.setMaxSyncedDate(DataType.MMS, D / 1000)
        preferences.setMaxSyncedDate(DataType.CALLLOG, D)
        preferences.recordRestoredSms(values(D - HOUR, TEXT))
        val before = state()
        arrange()
        ShadowLog.clear()

        val transport = RecordingTransport()
        val result = h.backup(transport, skip = true)
        assertThat(result).isInstanceOf(ListenableWorker.Result.Failure::class.java)
        assertWithMessage("watermarks, record and marker after Skip").that(state()).isEqualTo(before)
        assertThat(transport.calls).isEmpty()
        assertWithMessage("Skip warnings").that(skipWarnings()).hasSize(1)
        assertThat(skipWarnings().single()).contains("the $query failed ($cause)")

        val reason = (result as ListenableWorker.Result.Failure).outputData.getString(BackupWorker.KEY_FAILURE_REASON)
        val logged = ShadowLog.getLogs().filter { it.type >= Log.DEBUG }
            .flatMap { item -> listOf(item.msg) + generateSequence(item.throwable) { it.cause }.map { it.message } }
        (logged + reason).filterNotNull().forEach {
            assertThat(it).doesNotContain(SENDER)
            assertThat(it).doesNotContain(TEXT)
        }
    }

    /** AC-2, the seed query returns null. */
    @Test
    fun failedSeed_skip_noCursor() = skipFails("seed query", "no cursor") { faults.answer(SmsQuery.SEED, noCursor) }

    /** AC-2, the seed query throws. */
    @Test
    fun failedSeed_skip_exception() = skipFails("seed query", "SQLiteException") { faults.answer(SmsQuery.SEED, exception) }

    /** AC-2, the newest-date query returns null. */
    @Test
    fun failedNewest_skip_noCursor() =
        skipFails("newest-date query", "no cursor") { faults.answer(SmsQuery.NEWEST_DATE, noCursor) }

    /** AC-2, the newest-date query throws. */
    @Test
    fun failedNewest_skip_exception() =
        skipFails("newest-date query", "SQLiteException") { faults.answer(SmsQuery.NEWEST_DATE, exception) }

    /** AC-2, guard: a phone without SMS is not a failure. */
    @Test
    fun emptyPhone_skip() {
        preferences.setMaxSyncedDate(DataType.SMS, D)
        ShadowLog.clear()
        assertThat(h.backup(RecordingTransport(), skip = true)).isInstanceOf(ListenableWorker.Result.Success::class.java)
        assertThat(h.watermark()).isEqualTo(-1L)
        assertThat(preferences.hasSmsBackupRecordMarker()).isTrue()
        assertThat(skipWarnings()).isEmpty()
    }

    /** AC-5: the newest date throws from getLong, as Android's cursor does for a binary value. */
    @Test
    fun binaryNewestDate_skip() = skipFails("newest-date query", "SQLiteException") {
        faults.markCell(SmsQuery.NEWEST_DATE, CellFault(0, "date", 1) { SQLiteException("fixture: $SENDER $TEXT") })
    }

    /**
     * AC-5 with the platform's own cursor: a binary date in an in-memory SQLite database. It is the
     * newest (it sorts above every number) and getLong throws SQLiteException, as [WatchedCursor]
     * does. The database is Robolectric's; no phone and no vendor's SMS provider is involved.
     */
    @Test
    fun realBinaryNewestDate_skip() {
        SQLiteDatabase.create(null).use { db ->
            db.execSQL("CREATE TABLE sms (date INTEGER)")
            db.insertOrThrow("sms", null, ContentValues().apply { put("date", D + 2 * HOUR) })
            db.insertOrThrow("sms", null, ContentValues().apply { put("date", byteArrayOf(1, 2, 3)) })
            fun newest(): Cursor = db.query("sms", arrayOf("date"), null, null, null, null, "date DESC", "1")
            newest().use { row ->
                assertThat(row.moveToFirst()).isTrue()
                assertThat(row.getType(0)).isEqualTo(Cursor.FIELD_TYPE_BLOB)
                assertThrows(SQLiteException::class.java) { row.getLong(0) }
            }
            val handedOver = newest()
            skipFails("newest-date query", "SQLiteException") { faults.answer(SmsQuery.NEWEST_DATE) { handedOver } }
            assertWithMessage("the newest-date cursor is closed").that(handedOver.isClosed).isTrue()
        }
    }

    // ---- AC-3: the window query ------------------------------------------------------------------

    private fun failedWindow(failure: () -> Cursor?) {
        establishWatermarkAtD()
        val mms = h.registerMms()
        registerProvider(h.context, "mms", MmsWithAddressAndText(mms, SENDER))
        val calls = h.registerCallLog()
        preferences.setBackupEnabled(true, DataType.CALLLOG)
        val late = h.sms.add(D - 5 * HOUR, SENDER, "late")
        val new = h.sms.add(D + 2 * HOUR, SENDER, "new")
        val waitingMms = mms.add(D / 1000 + 60, null, null, type = SENT)
        val waitingCall = calls.add(D + MINUTE, SENDER, null, type = CallLog.Calls.INCOMING_TYPE)

        faults.answer(SmsQuery.WINDOW, failure)
        assertThat(uploads(backup())).containsExactly("MMS $waitingMms", "CALLLOG $waitingCall").inOrder()
        assertThat(h.watermark()).isEqualTo(D)

        faults.clear()
        assertThat(uploads(backup())).containsExactly("SMS $late", "SMS $new").inOrder()
        assertThat(backup().calls).isEmpty()
    }

    /** AC-3, the query returns null. */
    @Test
    fun failedWindow_nothingPassedOver_noCursor() = failedWindow(noCursor)

    /** AC-3, the query throws. */
    @Test
    fun failedWindow_nothingPassedOver_exception() = failedWindow(exception)

    // ---- AC-4: overlapping first runs after an upgrade ---------------------------------------------

    /** AC-4: the second backup seeds and writes the marker while the first one is about to query. */
    @Test
    fun overlappingUpgradeSeeding_lateSmsUploaded() {
        preferences.setMaxSyncedDate(DataType.SMS, D)
        h.sms.add(D - HOUR, SENDER, "visible at the upgrade")
        val hidden = h.sms.add(D - 2 * HOUR, SENDER, "hidden")
        h.sms.hide(hidden)
        val inner = RecordingTransport()
        h.sms.beforeQuery = {
            h.sms.beforeQuery = null
            h.backup(inner)
            assertWithMessage("marker after the second backup").that(preferences.hasSmsBackupRecordMarker()).isTrue()
            h.sms.release(hidden)
        }
        val outer = backup()
        assertWithMessage("the second backup ran inside the first").that(h.sms.beforeQuery).isNull()
        assertThat(uploads(inner) + uploads(outer) + uploads(backup())).containsExactly("SMS $hidden")
    }

    // ---- AC-6, AC-7: cursors -----------------------------------------------------------------------

    private fun fetch(max: Int): Cursor =
        BackupItemsFetcher(h.context.contentResolver, BackupQueryBuilder(preferences)).getItemsForDataType(DataType.SMS, null, max)

    /** The body of the first row of [query] cannot be read from read number [atRead] on. */
    private fun lateException(query: SmsQuery, atRead: Int) {
        establishWatermarkAtD()
        h.sms.add(D + MINUTE, SENDER, "new")
        // An entry above the watermark, so that the forward rows are looked up in the record.
        preferences.recordRestoredSms(values(D + 2 * MINUTE, "restored"))
        faults.markCell(query, CellFault(0, "body", atRead) { IllegalStateException("fixture: row not readable") })
        val thrown = assertThrows(IllegalStateException::class.java) { fetch(-1) }
        assertThat(thrown).hasMessageThat().isEqualTo("fixture: row not readable")
        assertWithMessage("window cursor closed").that(faults.lastCursor(SmsQuery.WINDOW).isClosed).isTrue()
        assertWithMessage("forward cursor closed").that(faults.lastCursor(SmsQuery.FORWARD).isClosed).isTrue()
    }

    /** AC-6 (a): the second pass over the window rows throws. */
    @Test
    fun lateException_window() = lateException(SmsQuery.WINDOW, atRead = 2)

    /** AC-6 (b): the pass over the forward rows throws. */
    @Test
    fun lateException_forward() = lateException(SmsQuery.FORWARD, atRead = 1)

    private fun forwardRowsNotRead(withLateSms: Boolean) {
        establishWatermarkAtD()
        val expected = mutableListOf<Long>()
        if (withLateSms) expected += h.sms.add(D - HOUR, SENDER, "late")
        var moves = 0
        fun rows(max: Int): List<Long> = fetch(max).use { cursor ->
            moves = faults.lastCursor(SmsQuery.FORWARD).moves
            generateSequence { if (cursor.moveToNext()) cursor.getLong(cursor.getColumnIndexOrThrow("_id")) else null }.toList()
        }
        (1..10).forEach { expected += h.sms.add(D + it * MINUTE, SENDER, "new $it") }
        assertThat(rows(-1)).isEqualTo(expected)
        val movesFor10 = moves
        (11..100).forEach { expected += h.sms.add(D + it * MINUTE, SENDER, "new $it") }
        assertThat(rows(5)).isEqualTo(expected.take(5))
        assertThat(rows(-1)).isEqualTo(expected)
        assertWithMessage("moves of the forward cursor for 100 rows, compared with 10").that(moves).isEqualTo(movesFor10)
    }

    /** AC-7: nothing is late. */
    @Test
    fun forwardRowsNotRead_nothingLate() = forwardRowsNotRead(withLateSms = false)

    /** AC-7: one late SMS. */
    @Test
    fun forwardRowsNotRead_oneLateSms() = forwardRowsNotRead(withLateSms = true)

    private companion object {
        const val MINUTE = 60_000L
        const val SENDER = "+15550200001"
        /** The text of a message; it must never reach a log line or a failure reason. */
        const val TEXT = "private text 314159"
    }
}
```

### 3.3 Tools

Blobs: T-1 `e057adc4edb401d51964735332461d0adb955345`, T-2 `0c01d8ecd967793d4209d2dff91d31e20851cd27`. T-1 applies the edits, counts anchors and compares failing
sets. T-2 runs one injection: clean check, write-ahead entry with the expected set, one edit, one Gradle run, restore by copy, proof
(sha256 of both files and the exact porcelain lines), `- restored:` line, comparison. It refuses to start while an entry is open.

#### T-1 `sdlc/artifacts/build/sprints/sprint-025/U-082/evidence/tools/u082.py`

```python
"""U-082 tool. From the repository root, always: python -I -X utf8 u082.py <command> ...
  files <plan.md>            write F-1 and F-2 (LF); refuses if one exists
  apply <plan.md> <part>     apply the edits of part 1 or 2; all or none
  text start|part1|fixed     count every anchor and compare blobs
  inject <id>                apply one injection and compare the blob; refuses if the file is not the fixed one
  expect <run>               print the expected failing set of a run
  cases <run> <results>      failing set of SmsProviderFaultsTest against SETS
  recorded <M-L..> <results> failing set of U-070's five classes against the set U-070 recorded
Exit 0 only when everything matches. Files keep their line endings (CRLF or LF)."""
import hashlib, os, re, sys
import xml.etree.ElementTree as ET

S = 'app/src/main/java/com/zegoggles/smssync/'
T = 'app/src/test/java/com/zegoggles/smssync/service/'
FE, PR = S + 'service/BackupItemsFetcher.java', S + 'preferences/DataTypePreferences.java'
BW, OG, FX = S + 'service/BackupWorker.kt', T + 'LateVisibleSmsOverlapAndGuardsTest.kt', T + 'LateVisibleSmsFixtures.kt'
NAMES = {'Fetcher': FE, 'Prefs': PR}
REC = 'sdlc/artifacts/build/sprints/sprint-024/U-070/evidence/mutations/'
BLOBS = {  # state -> (Fetcher, Prefs)
    'start': ('6af6f4551e551b23bc056a08afef53e694a4900d', '38de99619791a23222c6db1b26f6e49a6a8ae2bb'),
    'part1': ('d19d7acdd977dfb364ad376166926cca0d616fbd', '59575cd3494a4d7ad258f5808a8bdb47a1132068'),
    'fixed': ('10f5afbab75dddf79ad682bba122b7d337624ba4', '59575cd3494a4d7ad258f5808a8bdb47a1132068'),
}
NEW = {T + 'SmsProviderFaults.kt': '81bc44588cce30dc3fe4b0ac58f65f65324d132c',
       T + 'SmsProviderFaultsTest.kt': '26b6707e2655d20225a06d69d5a4e0165f3804ce'}
EMPTY = '            return emptyCursor();\n'
LEFT = '            Log.w(TAG, "BackupItemsFetcher: SMS are left to the next backup, " + e.getMessage());\n'
SEED = 'entriesOf(queryOrFail(queryBuilder.buildSmsSeedQuery(newest), "seed query"))'
FLAG = '                lookBack = false;\n'
LOOP = '            for (int i = 0; entriesAbove > 0 ? forward.moveToPosition(i) : i < forward.getCount(); i++) {\n'
CLOSE = '            window.close();\n            if (forward != null) forward.close();\n'
SKIP = '            Log.w(TAG, "BackupItemsFetcher: Skip not done, nothing is changed, " + e.getMessage());\n'
FORWARD = 'return performQuery(queryBuilder.buildQueryForDataType(DataType.SMS, group, max));\n'
# id -> (file, old, new). M-F1 to M-F12 are this story's; M-L are U-070's, re-anchored where noted in the plan.
INJ = {
    'M-F1': (FE, FLAG, '                preferences.seedSmsBackupRecord(new HashSet<String>());\n'),
    'M-F2': (FE, SEED, 'entriesOf(performQuery(queryBuilder.buildSmsSeedQuery(newest)))'),
    'M-F3': (FE, 'queryOrFail(queryBuilder.buildMostRecentQueryForDataType(DataType.SMS), "newest-date query")',
             'performQuery(queryBuilder.buildMostRecentQueryForDataType(DataType.SMS))'),
    'M-F4': (FE, 'if (!cursor.moveToFirst()) return DataType.Defaults.MAX_SYNCED_DATE;',
             'if (!cursor.moveToFirst()) throw new QueryFailedException("newest-date query", null);'),
    'M-F5': (FE, LEFT + EMPTY, LEFT + '            ' + FORWARD),
    'M-F6': (PR, 'return !hasSmsBackupRecordMarker() && seedSmsBackupRecord(entries);', 'return seedSmsBackupRecord(entries);'),
    'M-F7': (FE, 'throw new QueryFailedException("newest-date query", e);', 'return DataType.Defaults.MAX_SYNCED_DATE;'),
    'M-F8': (FE, CLOSE, '            if (forward != null) forward.close();\n'),
    'M-F9': (FE, CLOSE, '            window.close();\n'),
    'M-F10': (FE, LOOP, '            for (int i = 0; forward.moveToPosition(i); i++) {\n'),
    'M-F11': (FE, SKIP, ''),
    'M-F12': (FE, FLAG, '                ' + FORWARD),
    'M-L1': (FE, '        boolean lookBack = true;\n', '        boolean lookBack = false;\n'),
    'M-L5': (FE, '            if (isRecorded(record, SmsBackupWindow.entryOf(window))) {\n', '            if (false) {\n'),
    'M-L15': (FE, SEED, 'new HashSet<String>()'),
    'M-L17': (FE, '                if (entriesAbove > 0 && isRecorded(record, SmsBackupWindow.entryOf(forward))) continue;\n',
              '                if (false) continue;\n'),
    'M-L18a': (FE, '        if (!preferences.hasSmsBackupRecordMarker()) {\n', '        if (false) {\n'),
    'M-L18b': (PR, '        return sharedPreferences.contains(SmsBackupWindow.MARKER_KEY);\n', '        return false;\n'),
    'M-L19i': (FE, '            remaining = max > 0 ? max - Math.min(lateBefore, max) : max;\n', '            remaining = max;\n'),
    'M-L19ii': (FE, '                if (!isRecorded(before, SmsBackupWindow.entryOf(window))) lateBefore++;\n', '                lateBefore++;\n'),
    'M-L26': (FE, '            final Set<String> record = preferences.getSmsBackupRecord();\n', '            final Set<String> record = before;\n'),
}
INJ_BLOBS = {
    'M-F1': '9097a17b6110', 'M-F2': '5ccdd664074e', 'M-F3': 'f855e34fc259', 'M-F4': '9aa3c27be048',
    'M-F5': 'f72ef5fb80f4', 'M-F6': 'c1d61e835850', 'M-F7': 'a55034ed241f', 'M-F8': 'e2e026ac1874',
    'M-F9': '219c6f81492e', 'M-F10': '2f8908a31b77', 'M-F11': 'c55a55485b95', 'M-F12': 'a8e7f4f93bec',
    'M-L1': '1485e50fc642', 'M-L5': '6fbfdfdd68f0', 'M-L15': '2a759d136c62', 'M-L17': '1c26c7934c9b',
    'M-L18a': '1dfa4d0ffa52', 'M-L18b': 'e8a1d117ab85', 'M-L19i': '6bcd87fe98fc', 'M-L19ii': '53e4c15d43a6',
    'M-L26': '6613778d3ecb',
}
UPGRADE = {'failedSeed_upgrade_noCursor', 'failedSeed_upgrade_exception'}
GUARDS = {'failedSeed_upgrade_restoredSmsAboveTheWatermark_notUploaded', 'emptyPhone_skip'}
SKIPSEED = {'failedSeed_skip_noCursor', 'failedSeed_skip_exception'}
SKIPNEW = {'failedNewest_skip_noCursor', 'failedNewest_skip_exception'}
BINARY = {'binaryNewestDate_skip', 'realBinaryNewestDate_skip'}
WINDOW = {'failedWindow_nothingPassedOver_noCursor', 'failedWindow_nothingPassedOver_exception'}
OVERLAP = {'overlappingUpgradeSeeding_lateSmsUploaded'}
CLOSED = {'lateException_window', 'lateException_forward'}
MOVES = {'forwardRowsNotRead_nothingLate', 'forwardRowsNotRead_oneLateSms'}
RED = UPGRADE | SKIPSEED | SKIPNEW | BINARY | WINDOW | OVERLAP | CLOSED | MOVES
ALL = RED | GUARDS
SETS = {'RED': RED, 'PART1': CLOSED | MOVES, 'GREEN': set(),
        'M-F1': UPGRADE, 'M-F2': SKIPSEED, 'M-F3': SKIPNEW, 'M-F4': {'emptyPhone_skip'}, 'M-F5': WINDOW, 'M-F6': OVERLAP,
        'M-F7': BINARY, 'M-F8': CLOSED, 'M-F9': CLOSED, 'M-F10': MOVES, 'M-F11': SKIPSEED | SKIPNEW | BINARY,
        'M-F12': GUARDS - {'emptyPhone_skip'}}
# RED: what the first line of the failure must contain, so that a test does not fail for another reason
REASON = {**{n: 'unexpected (' for n in UPGRADE | WINDOW}, **{n: 'instance of' for n in SKIPSEED | SKIPNEW},
          **{n: 'Skip warnings' for n in BINARY}, **{n: 'missing (1)' for n in OVERLAP},
          **{n: 'cursor closed' for n in CLOSED}, **{n: 'moves of the forward cursor' for n in MOVES}}
# (name, file, text, count at start, after part 1, after part 2); old and new texts of the edits are checked by apply
ANCHORS = [
    ('lock-test-seeds', OG, 'restorePreferences.seedSmsBackupRecord(listOf(expected[i]))', 1, 1, 1),
    ('seed-method', PR, '    public boolean seedSmsBackupRecord(@NonNull Collection<String> entries) {\n', 1, 1, 1),
    ('unless-marked', PR, 'seedSmsBackupRecordUnlessMarked(', 0, 1, 1),
    ('unless-marked-use', FE, 'seedSmsBackupRecordUnlessMarked(', 0, 1, 1),
    ('queryOrFail', FE, 'queryOrFail(', 0, 6, 6),
    ('performQuery', FE, 'performQuery(', 6, 4, 4),
    ('selectRows', FE, 'selectRows(', 0, 0, 2),
    ('key-window', FE, 'SmsBackupWindow.entryOf(window)', 2, 2, 2),
    ('key-forward', FE, 'SmsBackupWindow.entryOf(forward)', 1, 1, 1),
    ('key-seed', FE, 'SmsBackupWindow.entryOf(cursor)', 1, 1, 1),
    ('BW-skip', BW, 'fetcher.skipSms(preferences.dataTypePreferences)', 1, 1, 1),
    ('BW-newest', BW, 'fetcher.getMostRecentTimestamp(type)', 1, 1, 1),
    ('BW-broad-catch', BW, 'Log.e(TAG, "BackupWorker: unrecoverable error", e)', 1, 1, 1),
    ('BW-reason', BW, 'Result.failure(workDataOf(KEY_FAILURE_REASON to (e.message ?: "unknown")))', 1, 1, 1),
    ('BW-permission', BW, 'Log.w(TAG, "BackupWorker: SecurityException during SKIP for $type", e)', 1, 1, 1),
    ('FX-double', FX, 'internal class ProviderDouble(private val kind: DataType) : ContentProvider() {\n', 1, 1, 1),
    ('FX-hook', FX, '    var beforeQuery: ((String) -> Unit)? = null\n', 1, 1, 1),
    ('FX-backup', FX, '    fun backup(transport: MailTransport, skip: Boolean = false,', 1, 1, 1),
    ('MMS-fixture', T + 'SmsBinaryColumnFixtures.kt', 'internal class MmsWithAddressAndText(private val rows: ProviderDouble, private val recipient: String)', 1, 1, 1),
    ('log-helper', T + 'WorkerLogs.kt', 'internal fun workerLogs(priority: Int): List<ShadowLog.LogItem> =\n', 1, 1, 1),
]


def load(path):
    """-> (text with LF, True if the file has CRLF); a missing file ends the tool."""
    if not os.path.isfile(path):
        sys.exit(f'BAD no such file: {path}')
    raw = open(path, 'rb').read()
    crlf = b'\r\n' in raw
    if crlf and raw.count(b'\n') != raw.count(b'\r\n'):
        sys.exit(f'BAD mixed line endings: {path}')
    return raw.decode('utf-8').replace('\r\n', '\n'), crlf


def write(results):
    """Writes (path, text, crlf, expected blob or its beginning) only if every blob is the expected one."""
    ok = all(blob(text).startswith(want) for _, text, _, want in results)
    for path, text, crlf, want in results:
        if ok:
            with open(path, 'wb') as f:
                f.write((text.replace('\n', '\r\n') if crlf else text).encode('utf-8'))
        print(f"{'ok ' if blob(text).startswith(want) else 'BAD'} {blob(text)} {'' if ok else 'NOT WRITTEN '}{path}")
    return ok


def blob(text):
    b = text.encode('utf-8')
    return hashlib.sha1(b'blob %d\0' % len(b) + b).hexdigest()


def swap(path, pairs):
    text, crlf = load(path)
    for name, old, new in pairs:
        if text.count(old) != 1:
            sys.exit(f'BAD {name}: old text found {text.count(old)} times in {path}; nothing written')
        text = text.replace(old, new)
    return text, crlf


def files(plan):
    found = re.findall(r'^#### F-\d+ `([^`]+)`\n+```kotlin\n(.*?)^```$', load(plan)[0], re.S | re.M)
    if [p for p, _ in found] != list(NEW) or any(os.path.exists(p) for p in NEW):
        sys.exit('BAD the plan does not hold exactly F-1 and F-2, or one of them exists already; nothing written')
    return write([(path, text, False, NEW[path]) for path, text in found])


def apply(plan, part):
    found = re.findall(r'^#### (E-\d+) (Fetcher|Prefs) part (\d)[^\n]*\n+old:\n```java\n(.*?)^```\nnew:\n```java\n(.*?)^```$',
                       load(plan)[0], re.S | re.M)
    if [e[0] for e in found] != [f'E-{i}' for i in range(1, 10)]:
        sys.exit('BAD the plan does not hold exactly E-1 to E-9; nothing written')
    done = {}
    for name, path in NAMES.items():
        pairs = [(i, old, new) for i, f, p, old, new in found if f == name and p == part]
        if pairs:
            done[path] = swap(path, pairs)
    want = dict(zip((FE, PR), BLOBS['part1' if part == '1' else 'fixed']))
    return write([(path, text, crlf, want[path]) for path, (text, crlf) in done.items()])


def text(mode):
    bad = 0
    for path, want in zip((FE, PR), BLOBS[mode]):
        got = blob(load(path)[0])
        bad += got != want
        print(f"{'ok ' if got == want else 'BAD'} blob={got[:8]} expected={want[:8]} {path}")
    for name, path, needle, *counts in ANCHORS:
        n, want = load(path)[0].count(needle), counts[('start', 'part1', 'fixed').index(mode)]
        bad += n != want
        print(f"{'ok ' if n == want else 'BAD'} {name} found={n} expected={want} {path}")
    for path, want in NEW.items():
        got = blob(load(path)[0]) if os.path.isfile(path) else 'absent'
        fine = got == ('absent' if mode == 'start' else want)
        bad += not fine
        print(f"{'ok ' if fine else 'BAD'} {got[:8]} {path}")
    print(f'RESULT mode={mode} mismatches={bad}')
    return bad == 0


def inject(name):
    path, old, new = INJ[name]
    if blob(load(path)[0]) != BLOBS['fixed'][(FE, PR).index(path)]:
        sys.exit(f'BAD {path} is not the fixed file; nothing written')
    got, crlf = swap(path, [(name, old, new)])
    return write([(path, got, crlf, INJ_BLOBS[name])])


def recording(name):
    rows = [l.split() for l in load(f'{REC}{name}-cases.txt')[0].split('\n') if l.startswith('com.') and '#' in l]
    return {r[0] for r in rows}, {r[0] for r in rows if r[1] in ('FAIL', 'ERROR')}


def expect(run):
    names = recording(run)[1] if run.startswith('M-L') else SETS[run]
    print(f'expected failing set ({len(names)}): ' + ', '.join(sorted(n.rsplit('.', 1)[-1] for n in names)))
    return True


def failing(results, classes):
    failed, seen = {}, set()
    for cls in classes:
        path = os.path.join(results, f'TEST-{cls}.xml')
        if not os.path.isfile(path):
            print(f'BAD no result file for {cls}')
            continue
        for tc in ET.parse(path).getroot().iter('testcase'):
            key = f"{cls}#{tc.get('name')}"
            seen.add(key)
            el = next((e for e in (tc.find('failure'), tc.find('error'), tc.find('skipped')) if e is not None), None)
            if el is not None:
                failed[key] = ' / '.join((el.get('message') or '').split('\n'))
                print(f'FAIL {key} {failed[key][:200]}')
    return failed, seen


def compare(run, seen, every, failed, want, wrong):
    lists = (('not run', every - seen), ('unknown', seen - every), ('expected to fail, passed', want - failed),
             ('failed, not expected', failed - want), ('failed for another reason', wrong))
    for label, names in lists:
        for n in sorted(names):
            print(f'BAD {label}: {n}')
    ok = not any(names for _, names in lists)
    print(f"RESULT run={run} cases={len(seen)} failed={len(failed)} expected={len(want)} {'matches' if ok else 'DOES NOT MATCH'}")
    return ok


def cases(run, results):
    cls = 'com.zegoggles.smssync.service.SmsProviderFaultsTest'
    failed, seen = failing(results, [cls])
    short = {k.split('#')[1]: v for k, v in failed.items()}
    wrong = {n for n, m in short.items() if run == 'RED' and REASON.get(n, '') not in m}
    return compare(run, {k.split('#')[1] for k in seen}, ALL, set(short), SETS[run], wrong)


def recorded(name, results):
    every, want = recording(name)
    failed, seen = failing(results, sorted({k.split('#')[0] for k in every}))
    return compare(name, seen, every, set(failed), want, set())


if __name__ == '__main__':
    a = sys.argv[1:]
    here = (len(a) == 2 and a[0] == 'files' and files, len(a) == 3 and a[0] == 'apply' and a[2] in '12' and apply,
            len(a) == 2 and a[0] == 'text' and a[1] in BLOBS and text, len(a) == 2 and a[0] == 'inject' and a[1] in INJ and inject,
            len(a) == 2 and a[0] == 'expect' and (a[1] in SETS or a[1] in INJ) and expect,
            len(a) == 3 and a[0] == 'cases' and a[1] in SETS and cases,
            len(a) == 3 and a[0] == 'recorded' and a[1] in INJ and a[1].startswith('M-L') and recorded)
    run = next((f for f in here if f), None)
    if run is None:
        sys.exit(__doc__)
    sys.exit(0 if run(*a[1:]) else 1)
```

#### T-2 `sdlc/artifacts/build/sprints/sprint-025/U-082/evidence/tools/u082_inject.sh`

```bash
#!/usr/bin/env bash
# U-082: one failure injection, start to end. From the repository root, one id per call:
#   WORK=<work folder> bash sdlc/artifacts/build/sprints/sprint-025/U-082/evidence/tools/u082_inject.sh <id>
# Order: clean check, write-ahead entry, edit, one Gradle run, restore at once, proof, comparison.
# "restore" as the only argument puts the fixed files back (after an interrupted call) and proves it.
set -u
unset MSYS_NO_PATHCONV
id=${1:?id or restore}; : "${WORK:?}"
U=sdlc/artifacts/build/sprints/sprint-025/U-082/evidence
LOG=$U/mutation-log.md; TOOL=$U/tools/u082.py
SAN=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools/sanitize.py
R=app/build/test-results/testDebugUnitTest
FE=app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java
PR=app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java
P=com.zegoggles.smssync
now() { date -u +%Y-%m-%dT%H:%M:%SZ; }
stop() { echo "STOP $id: $*"; exit 1; }
clean() { sha256sum -c --quiet "$WORK/pristine.sha256" && [ "$(git status --porcelain -- app/src/main)" = " M $PR"$'\n'" M $FE" ]; }
restore() {
  cp "$WORK/pristine/BackupItemsFetcher.java" "$FE" && cp "$WORK/pristine/DataTypePreferences.java" "$PR" && clean || return 1
  echo "- restored: $(now) sha-exit=0, porcelain as before" >> "$LOG"
}
entries() { echo "$(grep -c '^### .* APPLYING ' "$LOG") $(grep -c '^- restored: ' "$LOG")"; }
[ -f "$LOG" ] && [ -f "$WORK/pristine.sha256" ] || stop "no log or no pristine copies (step I4)"
read -r applied restored <<< "$(entries)"
if [ "$id" = restore ]; then
  [ "$applied" -eq $((restored + 1)) ] || stop "no open entry ($applied applied, $restored restored)"
  restore || stop "RESTORE FAILED: recovery note of the log"
  echo "restored"; exit 0
fi
case $id in
  M-F*) mode=cases; T="--tests $P.service.SmsProviderFaultsTest" ;;
  M-L*) mode=recorded; T="--tests $P.service.LateVisibleSmsRegressionTest --tests $P.service.LateVisibleSmsBackupTest --tests $P.service.LateVisibleSmsSkipResetRestoreTest --tests $P.service.BackupQueryBuilderWindowTest --tests $P.preferences.SmsBackupWindowTest" ;;
  *) stop "unknown id" ;;
esac
[ "$applied" -eq "$restored" ] || stop "an entry is open ($applied applied, $restored restored)"
clean || stop "not clean before the injection; nothing done"
expected=$(python -I -X utf8 "$TOOL" expect "$id") || stop "no expected set; nothing done"
{ echo; echo "### $id APPLYING $(now)"; echo "- $expected"; } >> "$LOG"
if python -I -X utf8 "$TOOL" inject "$id" > "$WORK/logs/$id-edit.log" 2>&1; then
  rm -rf "${R:?}"
  # shellcheck disable=SC2086
  ./gradlew --console=plain :app:testDebugUnitTest $T > "$WORK/logs/$id.log" 2>&1; g=$?
  echo "exit=$g" >> "$WORK/logs/$id.log"
else
  g=none
fi
restore || stop "RESTORE FAILED: recovery note of the log; nothing else runs"
cat "$WORK/logs/$id-edit.log"
echo "- edit: $(tail -n 1 "$WORK/logs/$id-edit.log"); Gradle exit=$g" >> "$LOG"
[ "$g" != none ] || stop "the edit was refused or gave another blob"
python -I -X utf8 "$TOOL" "$mode" "$id" "$R" > "$WORK/logs/$id-cases.log" 2>&1; c=$?
echo "- $(tail -n 1 "$WORK/logs/$id-cases.log" | tr -d '\r')" >> "$LOG"
tail -n 1 "$WORK/logs/$id-cases.log"
mkdir -p "$U/mutations"
python -I -X utf8 "$SAN" "$WORK/logs/$id-cases.log" "$U/mutations/$id.txt" || stop "sanitize refused"
[ "$c" -eq 0 ] || stop "failing set does not match"
```

## 4. Steps

### 4.0 Conventions

```bash
unset MSYS_NO_PATHCONV          # from the repository root, in every call; shell state does not persist
W=sdlc/artifacts/build/sprints/sprint-025/U-082; E=$W/evidence; TL=$E/tools
T=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools          # read-only: sanitize.py, junit_totals.py, jacoco_pkgs.py
U69T=sdlc/artifacts/build/sprints/sprint-024/U-069/evidence/tools       # read-only: jacoco_classes.py
R=app/build/test-results/testDebugUnitTest; JX=app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml
MS=app/src/main/java/com/zegoggles/smssync; TS=app/src/test/java/com/zegoggles/smssync/service
FE=$MS/service/BackupItemsFetcher.java; PR=$MS/preferences/DataTypePreferences.java
P=com.zegoggles.smssync.service; NEW="--tests $P.SmsProviderFaultsTest"
REG="--tests $P.LateVisibleSmsBackupTest --tests $P.LateVisibleSmsRegressionTest --tests $P.LateVisibleSmsSkipResetRestoreTest --tests $P.LateVisibleSmsOverlapAndGuardsTest --tests $P.BackupQueryBuilderWindowTest --tests $P.SmsBackupRecordSizeTest --tests $P.SmsBinaryColumnTest --tests $P.BackupItemsFetcherTest --tests $P.BackupQueryBuilderTest --tests $P.BulkFetcherTest --tests $P.BackupCursorsTest --tests $P.BackupWorkerWatermarkTest --tests $P.BackupWorkerIntegrationTest --tests com.zegoggles.smssync.preferences.SmsBackupWindowTest"
WORK=<the work folder session 1 created>  # one folder for BOTH sessions: raw logs, pristine copies; never named in a repository file
START=<the commit recorded in I0>
u82() { python -I -X utf8 $TL/u082.py "$@"; }
```

- **GATE(name)** (I0, I7 only): `rm -rf app/build/test-results/testDebugUnitTest; ./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport > $WORK/logs/<name>.log 2>&1; echo "exit=$?" >> $WORK/logs/<name>.log`
- **TR(name, classes)**: `rm -rf app/build/test-results/testDebugUnitTest; ./gradlew --console=plain :app:testDebugUnitTest $NEW > $WORK/logs/<name>.log 2>&1; echo "exit=$?" >> $WORK/logs/<name>.log`
  (`$NEW $REG` where stated, unquoted).
- **The work folder** is made by session 1 in I0, outside the repository, in a place that outlives the session. Session 1 gives its full path in its closing
  report, and the brief of session 2 repeats it. Session 2 uses that folder, not one of its own.
- One Gradle run at a time, in the foreground, tool timeout 600000 ms. If the harness moves it to the background, wait for the
  notice and start nothing else. A log whose last line is not `exit=<n>` is a cut-off run (D9).
- The results folder is removed before every run, so a result file is always from that run. The path is written out: a harness may
  refuse a removal whose target is a shell variable.
- **SAN(in, out)**: `rm -f <out>; python -I -X utf8 $T/sanitize.py <in> <out>; echo "san-exit=$?"`, expected `0`. For gate logs add
  `--grep '^(BUILD |FAILURE|> Task :app:(assemble|test|jacoco|lintVital|compile)|exit=)|tests completed|FAILED$|^e: |error:'`.

### I0 — Start state and baseline (1 Gradle run)

1. `grep -c "ruling 132" sdlc/artifacts/build/sprints/sprint-025/U-082-late-visible-sms-look-back-robustness.md` prints 1 or more: the story carries the ruling
   on SC-1 (D1).
2. `mkdir -p $WORK/logs $WORK/pristine $E/mutations $TL`, then write the two tools from this plan:
```bash
python -I -X utf8 -c "
import re, sys
t = open(sys.argv[1], encoding='utf-8', newline='').read().replace('\r\n', '\n')
for p, b in re.findall(r'^#### T-\d \x60([^\x60]+)\x60\n+\x60{3}\w+\n(.*?)^\x60{3}$', t, re.S | re.M):
    open(p, 'wb').write(b.encode()); print(p)
" $W/plan.md
git hash-object --no-filters $TL/u082.py $TL/u082_inject.sh; bash -n $TL/u082_inject.sh; echo "syntax-exit=$?"
```
   Expected: two paths, the two blobs of 3.3, `syntax-exit=0` (D4).
3. Into `$WORK/logs/I0-start.log`, then SAN to `$E/I0-start.txt`:
   ```bash
   date -u +%Y-%m-%dT%H:%M:%SZ; git rev-parse HEAD; git merge-base --is-ancestor 9a455b6b HEAD; echo "plan-head-ancestor-exit=$?"
   grep -n '^status' sdlc/artifacts/build/sprints/sprint-025/U-07[1246789]-*.md sdlc/artifacts/build/sprints/sprint-025/U-08[13]-*.md
   git diff --name-only b39a3970 HEAD -- $FE $PR $MS/service/BackupQueryBuilder.java; echo "three-files-end"
   git status --porcelain --untracked-files=all -- app k9mail-vendored build.gradle settings.gradle gradle; echo "porcelain-end"
   u82 text start; echo "text-exit=$?"
   git grep -h "@Test" HEAD -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"
   ./gradlew --status
   ```
   Expected: `plan-head-ancestor-exit=0`; each of U-071, U-072, U-074, U-076 to U-079, U-081, U-083 `done`; nothing before
   `three-files-end` and `porcelain-end`; `RESULT mode=start mismatches=0`, `text-exit=0`; the count, recorded as `C0`; no
   daemon `BUSY` (`IDLE` is normal). `START` is the printed commit. Rows D1 to D3. `--status` is not counted as a run.
4. GATE(`I0-gate`); SAN to `$E/I0-gate.txt`;
   `python -I -X utf8 $T/junit_totals.py $R > $E/I0-junit-totals.txt; python -I -X utf8 $T/jacoco_pkgs.py $JX > $E/I0-jacoco-packages.txt`;
   `python -I -X utf8 $U69T/jacoco_classes.py $JX com/zegoggles/smssync/service | grep 'service.BackupItemsFetcher' > $E/I0-fetcher.txt`.
   Expected `exit=0`, `failures=0 errors=0`; record `T0`, `S0` (2 or less), the lines of `…preferences` and `…service`, and
   `Fetcher`'s missed lines `F0` (3 after U-074). Row D5.
5. Start `$W/implementation-log.md` with these values.

### I1 — Tests first (1 run)

`u82 files $W/plan.md` → two `ok` lines. `git status --porcelain --untracked-files=all -- app` lists exactly the two files as
`??`. TR(`I1-red`), expected `exit=1`. `u82 cases RED $R > $WORK/logs/I1-cases.log; echo "cases-exit=$?" >> $WORK/logs/I1-cases.log`,
SAN to `$E/I1-red.txt`. Expected `RESULT run=RED cases=17 failed=15 expected=15 matches`, `cases-exit=0`: 15 red, 2 guards
passing, each failure with the reason of 5.1. Row D6. No production file has been edited.

### I2 — Part 1: failed queries (1 run)

`u82 apply $W/plan.md 1` → two `ok` lines; `u82 text part1` → `mismatches=0` (D4). TR(`I2-part1`), expected `exit=1`:
`u82 cases PART1 $R` → `failed=4 expected=4 matches`: only the four cursor tests still fail. SAN to `$E/I2-part1.txt`. Row D7.

### I3 — Part 2: cursors, and the regression (1 run)

`u82 apply $W/plan.md 2` → one `ok` line. Into `$WORK/logs/I3-checks.log`, SAN to `$E/I3-checks.txt`:
```bash
u82 text fixed; echo "text-exit=$?"
git diff --numstat HEAD -- app/src/main; git status --porcelain --untracked-files=all -- app
```
Expected `mismatches=0`; the numstat of section 3; ` M` for `$PR` and `$FE`, `??` for the two new files. TR(`I3-green`, `$NEW $REG`),
expected `exit=0`; `u82 cases GREEN $R` → `failed=0 … matches`; `python -I -X utf8 $T/junit_totals.py $R` → `files=15`,
`failures=0 errors=0 skipped=0`; tests = 17 + 114, if no earlier story changed the count of the 14 classes (recorded). All into
`$E/I3-green.txt`. Row D7.

### I4 — Pristine copies and the log's header (0 runs); end of session 1

```bash
cp $FE $PR $WORK/pristine/ && sha256sum $FE $PR > $WORK/pristine.sha256; cat $WORK/pristine.sha256
git hash-object -w $FE $PR; git ls-files --eol $FE $PR
```
Write `$E/mutation-log.md` with: the protocol in one sentence (3.3, T-2), `START`, the two blobs, the
line endings, and the recovery note: "An entry with `APPLYING` and without `- restored:` means nothing else runs until
`WORK=… bash $TL/u082_inject.sh restore` prints `restored`. If the copies are lost: `git cat-file --filters --path=<file> <blob> >
<file>` (for a file shown as `w/lf`: `git cat-file blob <blob> > <file>`), then `sha256sum -c`. Never `git checkout` or
`git restore`: they would remove the fix." Neither `APPLYING ` after `### ` nor a line starting `- restored: ` may occur in the header.
Then add the two sha256 lines as they are, because the resume check reads them from there:
```bash
cat $WORK/pristine.sha256 >> $E/mutation-log.md; grep -cE '^[0-9a-f]{64} [ *]app/src/main/' $E/mutation-log.md      # 2
```

**Hand-over point.** Session 1 ends here with the fix in the working tree, all tests green, no injection applied.

### I5 — This story's twelve injections (12 runs)

**Resume check**, at the start of session 2 and of every later one (4.0 first):
```bash
resume() {
  [ -d "${WORK:?}" ] || echo "work folder lost: made again"
  mkdir -p "$WORK/logs" "$WORK/pristine" || return 1
  [ -w "$E/mutation-log.md" ] || { echo "STOP: the log is missing or not writable"; return 1; }
  grep -E '^[0-9a-f]{64} [ *]app/src/main/' "$E/mutation-log.md" > "$WORK/pristine.sha256"
  [ "$(wc -l < "$WORK/pristine.sha256")" -eq 2 ] || { echo "STOP: the log does not hold the two sha256 lines"; return 1; }
  sha256sum -c --quiet "$WORK/pristine.sha256" || { echo "STOP: the tree is not the fixed one"; return 1; }
  cp "$FE" "$PR" "$WORK/pristine/" || return 1
  echo "resume-ok applied=$(grep -c '^### .* APPLYING ' "$E/mutation-log.md") restored=$(grep -c '^- restored: ' "$E/mutation-log.md")"
}
resume; u82 text fixed | tail -n 1
git log --oneline $START..HEAD -- app k9mail-vendored build.gradle settings.gradle gradle; echo "commits-end"
```
Expected: `resume-ok` with two equal numbers (0 and 0 before the first injection), `mismatches=0`, nothing before `commits-end`. The copies are taken from the tree
only after the tree has passed the recorded sha256 values. Otherwise:
- **The work folder is lost:** `resume` makes it again from the log and the proven tree, and the work goes on. The raw logs are gone; the evidence is the
  sanitised files in `$E`, and no run is repeated for them. The log of the story says so.
- **`STOP: the tree is not the fixed one`:** an injection is still in place. If the pristine copies exist: `WORK=$WORK bash $TL/u082_inject.sh restore`. If they are
  lost: the recovery note's `git cat-file` commands with the blobs in the log. Then `resume` again.
- **`resume-ok` with unequal numbers:** the files are right but an entry is open: `WORK=$WORK bash $TL/u082_inject.sh restore` closes it.
- Any other `STOP`, or a commit listed: stop and report (D9, D13).

Then, one call per id, in table order: `WORK=$WORK bash $TL/u082_inject.sh M-F1` … `M-F12`. Expected:
an `ok` line with the blob, `RESULT run=<id> … matches`, `written <n> lines`, exit 0. The script writes the entry before the edit, runs Gradle once, restores directly
afterwards and proves it, then compares. The set alone does not show **why** a test failed: read the `FAIL` lines in `$E/mutations/<id>.txt`. Each must be
an assertion that fits the change in the table. Rows D8 to D10.

| Id | The one change (exact text: `INJ` in T-1) | Blob while applied | Failing set (exact) |
|----|-------------------------------------------|--------------------|---------------------|
| M-F1 | the failed upgrade seeding stores an empty seed and looks back | `9097a17b…` | `failedSeed_upgrade_noCursor`, `…_exception` |
| M-F2 | Skip's seed query through `performQuery` | `5ccdd664…` | `failedSeed_skip` ×2 |
| M-F3 | Skip's newest-date query through `performQuery` | `f855e34f…` | `failedNewest_skip` ×2 |
| M-F4 | an empty newest-date result is a failure | `9aa3c27b…` | `emptyPhone_skip` |
| M-F5 | after a failed window query the forward rows are taken | `f72ef5fb…` | `failedWindow_nothingPassedOver` ×2 |
| M-F6 | the marker is not looked for again (`Prefs`) | `c1d61e83…` | `overlappingUpgradeSeeding_lateSmsUploaded` |
| M-F7 | `SQLiteException` of the newest date gives -1 | `a55034ed…` | `binaryNewestDate_skip`, `realBinaryNewestDate_skip` |
| M-F8 | the window cursor is not closed on an exception | `e2e026ac…` | `lateException_window`, `lateException_forward` |
| M-F9 | the forward cursor is not closed on an exception | `219c6f81…` | the same two |
| M-F10 | the full loop over the forward rows | `2f8908a3…` | `forwardRowsNotRead` ×2 |
| M-F11 | no Skip warning | `c55a5548…` | `failedSeed_skip` ×2, `failedNewest_skip` ×2, `binaryNewestDate_skip`, `realBinaryNewestDate_skip` |
| M-F12 (added) | a failed seeding returns the plain forward query | `a8e7f4f9…` | `failedSeed_upgrade_restoredSmsAboveTheWatermark_notUploaded` |

Each of the 17 tests fails under at least one. M-F1 to M-F11 are the story's rows.

### I6 — Nine of story U-070's mutations again (9 runs)

Same script: `M-L1`, `M-L5`, `M-L15`, `M-L17`, `M-L18a`, `M-L18b`, `M-L19i`, `M-L19ii`, `M-L26`. The run covers U-070's 49 cases, and the failing set
must equal the one U-070 recorded in `sprint-024/U-070/evidence/mutations/<id>-cases.txt` (23, 33, 3, 2, 3, 25, 1, 3 and 1 cases).

| Id | Why again | Anchor |
|----|-----------|--------|
| M-L1, M-L15 | their lines are rewritten | **re-anchored**, same effect: `lookBack = false`; Skip's seed replaced by an empty set |
| M-L5, M-L17, M-L18a, M-L19i, M-L19ii, M-L26 | their lines stand in the method that is changed | same text (M-L26: four more spaces) |
| M-L18b | the new `Prefs` method reads the marker through the mutated line | same text |

**Not repeated, with the reason.** `Fetcher`: M-L8a, M-L21 (conditions in `getItemsForDataType`, which is not edited).
`Prefs`: M-L8b, M-L10, M-L12a, M-L12b, M-L14a, M-L14b, M-L23, M-L25 (this story only inserts one method; these lines and the methods around
them are byte-equal, each old text still occurs once). `Builder`, `Window`, `BW`, `RestoreWorker.kt`: the other ids; these files are
not edited. **U-079's M-B1 to M-B7** stand in `Window` and `MessageConverter.java`, not edited; the calls into the reader are
the same (`key-…` anchors of T-1), and `SmsBinaryColumnTest` passes in I3.

### I7 — End (1 run)

1. `grep -c '^### .* APPLYING ' $E/mutation-log.md` and `grep -c '^- restored: ' $E/mutation-log.md`: equal, 21 and 21, plus
   one for each repeat by D11 or approved by the orchestrator, each named in the implementation log.
2. GATE(`I7-gate`); evidence as in I0 step 4 (`I7-…`). Expected `exit=0`; tests `T0 + 17`, failures 0, skipped not above `S0`;
   the class `BackupItemsFetcher` with at most `F0 + 1` missed lines and `BackupItemsFetcher$QueryFailedException` with 0. The two packages' figures
   are reported, with the remark that they count test classes too. One line may be reported as missed although it runs, when a
   call on it always throws (ruling 120). Row D5.
3. Into `$WORK/logs/I7-final.log`, SAN to `$E/I7-final-checks.txt`:
   ```bash
   u82 text fixed; echo "text-exit=$?"; sha256sum -c --quiet $WORK/pristine.sha256; echo "sha-exit=$?"
   git status --porcelain --untracked-files=all -- app; git diff --name-only $START -- app/src/main
   git diff --quiet $START -- app/src/test; echo "tests-unchanged-exit=$?"
   git diff --name-only $START -- build.gradle app/build.gradle k9mail-vendored settings.gradle gradle sdlc/artifacts/design sdlc/artifacts/requirements; echo "build-end"
   git log --oneline $START..HEAD -- app k9mail-vendored build.gradle settings.gradle gradle; echo "commits-end"
   git grep --untracked -h "@Test" -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"
   git grep -nE "performQuery\(|queryOrFail\(" -- app/src/main
   ```
   Expected: `mismatches=0`; `sha-exit=0`; ` M` for `$PR` and `$FE` and two `??`; the two files; `tests-unchanged-exit=0`; nothing before
   `build-end` and `commits-end`; `C0 + 17`; four `performQuery(` lines and six `queryOrFail(` lines. Row D8.
4. Finish the implementation log: the 17 tests with label and criterion (5.1), the counts, the list of IC-2 (5.2), SC-1's ruling, and for
   AC-15: "**not run: not reachable**. A provider failure or a binary date cannot be produced on the emulator with the app's
   own state; it would need another app that writes to, or replaces, the SMS provider."
5. Hygiene, last: `grep -rnE '[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+\.[A-Za-z]{2,}|Users[/\\]|AppData' $W/implementation-log.md $E --include='*.txt' --include='*.md'; echo "scan-exit=$?"` → `scan-exit=1`.

**Gradle runs: 26.** Session 1: I0, I1, I2, I3 (4). Session 2: 12 + 9 + 1 (22). The story estimated 17; the nine re-runs and M-F12 are the
difference, minus one (regression and second green run are one).

## 5. Tests

### 5.1 The 17 tests

| Test | Criterion | Start | Reason of the failure at the start |
|------|-----------|-------|------------------------------------|
| `failedSeed_upgrade_noCursor`, `…_exception` | AC-1 | red | the two SMS below D are uploaded ("unexpected (2)") |
| `failedSeed_upgrade_restoredSmsAboveTheWatermark_notUploaded` | added (2.1) | guard | - |
| `failedSeed_skip_noCursor`, `…_exception` | AC-2 | red | Skip returns `Success` |
| `failedNewest_skip_noCursor`, `…_exception` | AC-2 | red | Skip returns `Success` |
| `emptyPhone_skip` | AC-2 | guard | - |
| `failedWindow_nothingPassedOver_noCursor`, `…_exception` | AC-3 | red | the new SMS is uploaded |
| `overlappingUpgradeSeeding_lateSmsUploaded` | AC-4 | red | "missing (1)": never uploaded |
| `binaryNewestDate_skip` | AC-5 | red | no Skip warning (failure and state are right already) |
| `realBinaryNewestDate_skip` | AC-5, L6, L7 | red | the same, after the assertions on the platform's cursor pass |
| `lateException_window`, `lateException_forward` | AC-6 | red | "window cursor closed" is false |
| `forwardRowsNotRead_nothingLate`, `…_oneLateSms` | AC-7 | red | 100 moves against 10; the assertions on rows, order and limit before it pass |

15 red, 2 guards. The story names ten tests; the null and the exception case are separate tests here, so that one cannot hide the
other, and three are added (the restored row, the real database, the split of AC-7). In the `…_exception` tests the exception's text
quotes an address and a message, so the check that neither reaches the log or the failure reason can fail.

**Toolchain.** The new files compile with Kotlin 2.3.21 and 2.4.21, and against API 36 and 37 (S5). APIs a raise could move:
`RuntimeEnvironment.application`, `ShadowLog.LogItem`, Robolectric's default SQLite mode, Truth's words "unexpected" and "missing" (only in the
tool's reason check). The first three are used by existing tests in the same way.

### 5.2 Who treats a failure how (IC-2)

`queryOrFail`: upgrade seed (no marker, no look-back), window (no SMS), Skip's newest date and seed (`Failure`), and `performQuery`
itself. `performQuery`: `getItemsForDataType` (first run, MMS, call log), the forward query, `getMostRecentTimestamp` (Skip for MMS and call
log): "nothing found", as today.

## 6. Criterion-to-Step Map

| Criterion | Met by |
|-----------|--------|
| AC-1 to AC-7 | the tests of 5.1: I1 red or guard, I2 and I3 green |
| AC-8 | F-1; `tests-unchanged-exit` (I7) |
| AC-9 | I1: `I1-red.txt` with the reason check |
| AC-10 | I5, `mutation-log.md`; I6 in addition |
| AC-11 | I3 (`$REG`), I7 (gate, `tests-unchanged-exit`) |
| AC-12 | I7 step 3; its sentence on `Prefs`: SC-1 |
| AC-13, AC-14 | I0, I7 |
| AC-15 | I7 step 4 |
| IC-1 | 2.2; the gate |
| IC-2 | 5.2; I7 steps 3 and 4 |
| Start conditions 1 to 3 | I0 step 3 and 4 |
| P-1 to P-4 | L8; L9; L7; 2.4 last row and 2.5 |

## 7. Decision Table

| Row | Observation | What the developer does |
|-----|-------------|-------------------------|
| D1 | The story carries no note of ruling 132; an earlier story not `done`; HEAD not a descendant of `9a455b6b`; an uncommitted change under the checked paths | Stop and report. Never stash or restore someone else's change |
| D2 | `text start` reports any mismatch, a blob included, or the three files differ from `b39a3970` | Stop and report the output: the planner writes a re-anchoring amendment. The developer adapts nothing |
| D3 | A Gradle daemon is `BUSY` | Start nothing and report. An `IDLE` daemon is not a build in progress |
| D4 | A blob, or a check after `apply` or `files`, differs | Stop and report. `apply` and `files` write nothing when a text or file is not as expected |
| D5 | A gate fails; failures above 0; `S0` above 2; another count than `T0 + 17`; more missed lines than stated | Stop and report. No floor is lowered |
| D6 | The red run does not match | Stop and report. A guard that fails or a red test that passes means the analysis is wrong; `realBinaryNewestDate_skip` failing before "Skip warnings" means L6 or L7 is wrong. If **only** `failed for another reason` lines appear and each printed failure states the reason of 5.1 in other words, record it and go on |
| D7 | I2 or I3 does not match | Stop and report. Never change an assertion |
| D8 | A final check, a hash or the porcelain differs | Stop; `restore` if an entry is open; a gate that ran on that tree is void; report |
| D9 | A log without `exit=`; a killed process; a missing tool | With an open entry first `restore` (after `./gradlew --status` shows no `BUSY` daemon). Then stop and report. No rerun on a guess. A call that was cut off by the 600000 ms limit is this row, and so is a kill during `apply 1`: the two files are written one after the other, and `u82 text` then reports mismatches in every mode |
| D10 | An injection's set does not match, a test failed for a reason that has nothing to do with the change, or `STOP` is printed | If `RESTORE FAILED`: first `sha256sum -c $WORK/pristine.sha256`; if both files are right, only the log could not be written; otherwise the recovery note. Nothing else runs. Then stop and report |
| D11 | The only extra failures are class-level ones with "Couldn't create lock file" (Robolectric; rulings 118, 122) | The entry is not conclusive; run the same step once more as its own run and entry (first rename `$E/mutations/<id>.txt` to `<id>-attempt1.txt`). A second occurrence on the same step: stop. No setting is changed. The final gate must have every class run |
| D12 | Gradle downloads a dependency | Not a stop if verification accepts it. A verification failure is always a stop |
| D13 | A code or build commit after `START` | Stop and report |
| D14 | `sanitize.py` refuses, or the scan finds a line | Correct the input file's machine details and repeat; never edit a result by hand |

## 8. Risks

| # | Risk | Likelihood / impact | Mitigation |
|---|------|---------------------|------------|
| R1 | A window query that fails on every run stops SMS backup, with a warning only | Very low / medium | Ruled (Q-2). A failed forward query has always done the same. **What the user sees is not true:** a manual backup shows "Done" and "There were no items to backup."; an automatic one shows nothing. The only trace is the warning in the system log. Handed to BUG-032, item 4, where the decision is the product owner's |
| R2 | A seeding that fails on every run means no look-back at all | Very low / low | A WARN in every run; the state before U-070 |
| R3 | After a failed seeding, every SMS that becomes visible before the run that seeds, and is dated at or below the watermark **of that run**, counts as backed up. The failed run may have raised the watermark, so this includes SMS dated above the old one | Very low / one or a few SMS lost | SC-2, ruling 132; alternative in 2.4 |
| R4 | Failing sets derived wrongly | Low / low | Derived by hand and by running the real test text and production code (S6); D10 |
| R5 | U-070's sets change through the changed method | Low / low | Derived by hand only; D10 stops |
| R6 | Robolectric's database behaves otherwise (L6) | Low / low | U-079's `p1` proves `getString`; D6 |
| R7 | The build toolchain changes something the tests use | Low / medium | 5.1, "Toolchain"; the red run shows it before any edit |
| R9 | A provider that dies between two pages of rows ends the seed or window loop early without an error (2.1, "A short read"): duplicates, or a late SMS lost | Very low / one or a few SMS | Not cured here; item 11 of BUG-031, story U-084 |
| R8 | The injection script fails between edit and restore | Low / medium | Write-ahead entry, `restore`, blobs in the object store; tested with a killed run (S9) |

## 9. Scope Concerns (all ruled: ruling 132, decision appendix, Record 37)

SC-1 to SC-5 are accepted as recommended; the story carries the dated note. The nine re-runs of I6 stay.

| # | Concern | Recommended, and ruled |
|---|---------|--------------------|
| **SC-1** (ruled) | **The story contradicts itself.** AC-12: "In `Prefs` only `seedSmsBackupRecord` and its comment change." AC-11: `LateVisibleSmsOverlapAndGuardsTest` passes unedited. The check inside that method makes its lock test lose 150 of 600 entries (2.2) | Accept the added method `seedSmsBackupRecordUnlessMarked`; `seedSmsBackupRecord` stays unchanged and is still used in production. IC-1 already says "New methods stand beside the old ones". A dated note in the story for QA |
| SC-2 | After a failed seeding, "the first backup after the upgrade" of REQ-020 AC-18 is read as the first one whose seeding works | Accept; BUG-031 (item 2 a) argues the same |
| SC-3 | 17 tests, 12 injections and 26 Gradle runs instead of about 10, 11 and 17. A targeted run took about 50 seconds in U-079 | Accept; I6 can be dropped without touching a criterion |
| SC-4 | M-F1 and M-F5 change the reaction to the failure, not the query call: with a checked exception the direct form does not compile. The effect is the story's | Accept |
| SC-5 | The edits and new files are written by a tool that reads this plan, and the injections by a script, instead of the Edit tool | Accept; every result is checked against a blob |

## 10. Files, Hand-over, Constraints

**For the orchestrator's commit** (the developer commits nothing): `$FE`, `$PR`, the two new test files; `$W/implementation-log.md`;
`$E/tools/` (2); `$E/I0-*`, `I1-red`, `I2-part1`, `I3-checks`, `I3-green`, `I7-*`; `$E/mutation-log.md`; `$E/mutations/` (21).

**After the commit** (`END` = that commit; orchestrator or QA):
```bash
git diff --name-status $START $END -- app/src/test        # two lines, both A
git diff --name-only $START $END -- app/src/main          # Prefs and Fetcher
git diff --name-only $START $END -- build.gradle app/build.gradle k9mail-vendored settings.gradle gradle sdlc/artifacts/design sdlc/artifacts/requirements   # nothing
git grep -h "@Test" $END -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"     # C0 + 17
git grep -nE "performQuery\(|queryOrFail\(" $END -- app/src/main                                  # 4 and 6 lines
```
**Two document corrections wait for this commit** (orchestrator; texts in `contract-verification.md`, section 4): H-1, a dated note in REQ-MODERNIZATION-020 on "the first
backup…", and H-2, a condition in D14's stop rule of DES-MODERNIZATION-014 that excludes runs which log a failed query. They are applied **only after `$END`** and
are not in the working tree before it, because AC-12 and I7 step 3 expect no change to designs or requirements between `$START` and `$END`.

**Safe stopping points** (never while Gradle runs): after I0, I1, I2, I4 (the session split), between two injections, before I7.

**Constraints.** No external `diff` or `cmp`, no `unzip` or `zipinfo`. No adb, no device. No commit, stash, reset, checkout or
restore by Git. No change to an existing test, a build file, the verification file or a floor. No `@Ignore`. No e-mail address, host
name, user name or profile path in a repository file. Scratch work outside the repository behind a guard (ruling 116).

## 11. Self-Test of the Plan's Commands (ruling 73)

Run in Git Bash on this machine, in the planner's scratch folder outside the repository, behind the guard of ruling 116. The scratch
repository was filled with `git archive HEAD` and cloned with `core.autocrlf=true`, so the two production files were CRLF. Tools and
files were taken out of this plan's text by the plan's own command.

| # | Command as it stands in the plan | Input | Expected | Observed |
|---|----------------------------------|-------|----------|----------|
| S1 | the extraction of I0 step 2, `git hash-object --no-filters`, `bash -n` | this plan | two paths; the blobs of 3.3; `syntax-exit=0` | as expected |
| S2 | `u82 text start`, `part1`, `fixed` | right state; the other states | `mismatches=0`, exit 0; otherwise mismatches, exit 1 | as expected, all three modes |
| S3 | `u82 files`, `u82 apply … 1`, `… 2` | the start state; a second time; part 2 before part 1 | `ok` and the blobs of section 3, CRLF kept; refused; refused, nothing written | first version of the tool wrote a wrong file in the last case; corrected (blob checked before writing), then as expected |
| S4 | `git diff --numstat`, porcelain, `git ls-files --eol` of I3, I4 | the fixed tree | `14 0`, `96 24`; two ` M`, two `??`; `w/crlf` | as expected |
| S5 | Compile: production files and each of the 21 injections with `javac --release 17 -Werror -Xlint:unchecked`; F-1, F-2 with Kotlin 2.3.21 and 2.4.21 | real: API 36 (also 37), WorkManager 2.9.1, Robolectric 4.15.1, Truth 1.4.4, JUnit 4.13.2; stand-ins: `App`, `R`, `PersonRecord`, harness, transport | no error | no error |
| S6 | The 17 tests and all failing sets, by simulation | the real `Fetcher`, `Prefs`, `Window`, `Builder`, `BulkFetcher`, `BackupCursors`, `LateVisibleSmsCursor`, the real `ProviderDouble`, F-1 and F-2, on a plain JVM; hand-written stand-ins for the Android classes, Robolectric and the worker's loop | the sets of T-1 | start 15 of 17 with the reasons of 5.1; part 1: 4; fixed: 0; M-F1 to M-F12: 2, 2, 2, 1, 2, 1, 2, 2, 2, 2, 6, 1; all equal |
| S7 | SC-1: the lock test's steps on the real `Prefs` | the new method beside the old; the check inside | 0 lost; entries lost | 0 and 150 of 600, three times |
| S8 | `u82_inject.sh` for all 21 ids | a stand-in `gradlew`: the simulation for M-F, **a replay of U-070's recorded results** for M-L | `matches`, exit 0; 21 entries, 21 restored; 21 evidence files | as expected. For M-L this tests the tool, not the behaviour |
| S9 | `u82_inject.sh` before I4; killed during Gradle; next id; `restore` twice; a damaged file | - | refused; entry open; refused; `restored`, then refused; refused | as expected |
| S10 | Recovery: `git cat-file --filters --path=<file> <blob> > <file>` | both files overwritten | `sha256sum -c` fails, then passes | as expected |
| S11 | `u82 cases` | right set; another run's id; no result file; unknown id; no argument | exit 0; then exit 1 | as expected |
| S12 | The final checks of I7 and the commands of section 10 | before and after a commit | as stated; 881 → 898; 4 and 6 lines | as expected; Git prints its LF/CRLF warning |
| S13 | SAN with and without the filter; the hygiene scan | a gate log; a profile path; the evidence folder | 3 of 4 lines, `0`; refused, `1`; `scan-exit=1` | as expected |
| S15 | (A1) `resume` with the three commands around it (I5), taken from this file | everything there; a work folder without `logs`, `pristine` and `pristine.sha256`; the work folder lost; only `pristine.sha256` missing | `resume-ok` with equal numbers, `mismatches=0`; the files made again; for a lost folder the line `work folder lost: made again`; the next injection runs | as expected; M-F6 ran on the rebuilt folder, exit 0 |
| S16 | (A1) `resume` with an injection left in the tree (script killed during the stand-in Gradle run) | copies there; work folder lost as well | `STOP: the tree is not the fixed one`, nothing copied. Then `restore` and `resume-ok`; or `git cat-file`, `resume-ok applied=3 restored=2`, `restore`, equal numbers | as expected |
| S17 | (A1) `resume` on wrong input; the commit list | log missing; log without the sha256 lines; `WORK` unset; a commit that changes `app/build.gradle` | `STOP`, exit 1 (three times); the commit is listed | as expected |
| S18 | (A1) the command of I4 that writes the sha256 lines | the real two files | `2` | `2` |
| S19 | (A1) the added command of "After the commit" | the story's commit; a range that also holds a design file | nothing; the file's path | as expected |
| S20 | (A1) `grep -c "ruling 132"` (I0 step 1) | the story; another story | 1 or more; 0 | 1; 0 |
| S21 | (A1) the embedded parts: extraction, then S2 and S3 again on this text | the amended file; compared with iteration 1 | the same bytes and blobs | equal: 9 edits, F-1, F-2, T-1, T-2 |
| S14 | The other U-070 anchors in `Prefs` and `Fetcher` | the fixed files | each once | as expected (9 texts) |

The restore is tested on CRLF files with uncommitted changes, which is the state at the build. `rs` of U-071 restores files to HEAD and is not
usable here, because HEAD does not hold the fix.

**Not verified**
1. Nothing ran on Robolectric or with Gradle, `--status` included. S6 uses stand-ins; its database stand-in throws by construction, so L6 and L7
   are open until I1.
2. The behaviour under U-070's nine mutations is derived by hand: they change the same decisions, and none of U-070's scenarios contains a failed query.
3. `jacoco_classes.py` on the new report, and the missed-line figure.
4. When a phone's SMS provider fails, and how long the unneeded read took.
5. The state after U-071, U-072, U-076 to U-078, U-081 and U-083: read from plans and stories; U-072 and U-083 have no plan yet.
6. That a debug build with these changes runs on a phone: AC-15, not run.
7. That the seed cursor is closed when reading a row fails: no test; the `finally` is unchanged and was read.
8. The short read of 2.1: seen in the SDK source, never observed; no test shows it, and the fixture does not model it. That Android ends the app when the
   provider dies, and that a cursor arrives with its first page, are recalled.
9. The two texts on the screen in R1: read by the gates in the code, not seen.

## 12. Contracts and Quality Attributes

**Contracts.** The story crosses no component boundary: no port, scheduler, preference key or stored format changes, so
`integration_contracts: []` is right. CNTR-MODERNIZATION-004 (v5, approved), Error Handling: a failure that is not retried returns
`Result.failure()`; Skip does. **REQ-MODERNIZATION-020:** AC-13 (Skip), AC-16, AC-17, AC-20 kept; AC-1 now also holds after a failed window
query; AC-18: SC-2. No approved requirement has `type: standard`. DES-MODERNIZATION-014 (D14) reads the "watermark advanced" line, which is unchanged.

| Characteristic (ISO/IEC 25010) | Finding |
|--------------------------------|---------|
| Functional suitability | Two losses and two sources of duplicates removed; each has a failing test |
| Performance efficiency | One full pass over the forward rows less; no added query. Moves are measured, time is not |
| Compatibility | Preference keys, record format and query texts unchanged |
| Usability | A failed Skip shows as a failure and can be repeated; the screen does not give the reason (known gap of the contract). After a failed window query a manual backup shows "Done" and "There were no items to backup." (R1) |
| Reliability | A failed query is never stored as a fact; the next run recovers without the user. A read that ends early without an error is not noticed (R9). Every cursor has an owner |
| Security | No provider text in a log line, exception or result; tested with an exception that quotes a message |
| Maintainability | One place defines a failed query; the checked exception makes a new caller decide; `selectRows` depends on its arguments only |
| Portability | Only API available at the minimum level 24; compiled against 36 and 37 |

## 13. Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| Story U-082; stories U-081, U-083, U-084 | `sdlc/artifacts/build/sprints/sprint-025/` | U-082, U-084 in full; the others' scope and criteria |
| BUG-031 | `sdlc/artifacts/stories/BUG-031-late-visible-sms-robustness-findings-of-the-u-070-reviews.md` | In full |
| Plan U-079, its evidence | `sdlc/artifacts/build/sprints/sprint-025/U-079/` | Plan in full; form, fixtures, coverage |
| Plans U-071, U-076, U-077, U-078, U-081 | `sdlc/artifacts/build/sprints/sprint-025/` | Searched for the files of this story; U-071 4.0 |
| Story U-070: plan, mutation log and records | `sdlc/artifacts/build/sprints/sprint-024/U-070/` | Plan: by search; log and the nine recorded sets: read |
| Gate reports on iteration 1 | `sdlc/artifacts/build/sprints/sprint-025/U-082/plan-review.md`, `contract-verification.md`, `expert-depth-check.md` | In full (Amendment A1) |
| Sprint plan; decision appendix | `sdlc/artifacts/build/sprints/sprint-025/sprint-plan.md`; `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md` | Order; Records 31 to 36 in full, ruling 132 |
| REQ-MODERNIZATION-020, -015 | `sdlc/artifacts/requirements/modernization/` | 020: criteria AC-1 to AC-25; 015: AC-13 |
| CNTR-MODERNIZATION-004 | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` | Status, Error Handling |
| Other approved requirements and designs | `sdlc/artifacts/requirements/`, `sdlc/artifacts/design/` | Searched for the look-back only; not read in full |
| Production code at HEAD | `Fetcher`, `Prefs`, `Builder`, `Window`, `LateVisibleSmsCursor.java`, `BulkFetcher.java`, `BackupCursors.java`, `BackupWorker.kt`, `mail/DataType.java` (full); `activity/MainViewModel.kt` (part) | Sections 1 and 2 |
| Tests at HEAD | `LateVisibleSmsFixtures.kt`, `SmsBinaryColumnFixtures.kt`, `SmsBinaryColumnTest.kt`, `LateVisibleSmsOverlapAndGuardsTest.kt`, `LateVisibleSmsSkipResetRestoreTest.kt`, `BackupItemsFetcherTest.java`, `WorkerLogs.kt` (full); `LateVisibleSmsBackupTest.kt`, `SmsBackupWindowTest.kt` (parts) | Fixtures; SC-1 |
| Build file at HEAD | `app/build.gradle` (parts) | Floors, compiler flags, versions |
| SDK sources, API 36 | `AbstractCursor`, `MatrixCursor`, `MergeCursor`, `CursorWindow`, `AbstractWindowedCursor`, `ContentResolver`, `BulkCursorToCursorAdaptor`, `CursorToBulkCursorAdaptor`, `SQLiteCursor` (parts) | L5, L6, L8, 2.1 |

## Verdict

**PASS.** The story can be built as planned. Each of the four query failures and both cursor defects has a test that fails on today's code for the
stated reason; the fix is two files, and every injection is detected in the simulation. SC-1 to SC-5 are ruled (ruling 132); no condition
is open. Amendment A1 answers every finding of the three gates without a change to an embedded file. Open until the build: the tests have not run on Robolectric (D6, D7).

## Phase Completion Report
---
story_id: "U-082"
phase: "planning"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-082/plan.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "Two production files (9 edits in two parts), two new test files with 17 tests (15 red, 2 guards), 12 injections, 9 re-runs of U-070's mutations, 26 Gradle runs, two sessions split after I4. SC-1 to SC-5 ruled (ruling 132). Amendment A1 after the plan gates: text and commands only (resume check, one work folder, one post-commit command, failure table, short read handed to U-084 as BUG-031 item 11); all embedded blobs unchanged. Nothing was run with Gradle."
---
