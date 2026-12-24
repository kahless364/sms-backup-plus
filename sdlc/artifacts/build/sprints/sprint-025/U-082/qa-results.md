---
artifact_type: qa-results
story_id: "U-082"
verdict: "PASS"
agent: "QA Analyst"
timestamp: "2026-12-24T02:15:00Z"
ac_total: 17     # AC-1 to AC-15, IC-1, IC-2
ac_passed: 16    # AC-15 is "not run: not reachable", as the criterion asks; it is not counted as passed
ac_failed: 0
tests_run: 995
tests_passed: 993   # 2 skipped, as at the start
---

# QA Validation: U-082

## Verdict: PASS

16 criteria are met: 13 as worded, three (AC-10, AC-11, AC-12) with a reading that is ruled or stated. None fails. AC-15 is recorded as **not run: not reachable** and is not reported as passed.

One gap in the tests was found (F-1, low): a fault of my own passes all 163 tests of the new classes and the regression set. The production code is right at that place.

**Checked state.** HEAD `91faada1`, change uncommitted. The six blobs under `app/` were as stated before my first run and after my last. Nothing else under `app/` differs from HEAD. Commands worded for a commit range were run in their working-tree form; the orchestrator repeats the commands of plan section 10, "After the commit", on the commit.

Short names: `Fetcher` = `service/BackupItemsFetcher.java`, `Prefs` = `preferences/DataTypePreferences.java`, `BW` = `service/BackupWorker.kt`, under `app/src/main/java/com/zegoggles/smssync/`; `Faults` = `SmsProviderFaultsTest.kt`, under `app/src/test/java/com/zegoggles/smssync/service/`.

## Acceptance Criteria Results

| AC | Status | What I verified, and where |
|----|--------|----------------------------|
| AC-1, failed seeding at the upgrade | Met | `Fetcher:78-90`: a failure writes no marker, gives one warning, `lookBack = false`; the forward query still runs (`:114`) and the run succeeds. The commit after the upload writes no marker, because the watermark is above 0 and none is there (`Prefs:125`). `Faults:77-101` asserts all steps, the late SMS after the second run included. Both cases passed in my gate; red at the start in `I1-red.txt` ("unexpected (2): SMS 1, SMS 2") |
| AC-2, Skip | Met | `Fetcher:184-193`: both queries come before the only write (`:194`); one warning; `IllegalStateException` without a cause, so no provider text reaches the log. `BW:168` turns it into `Result.failure`. SMS is first in the enum (`mail/DataType.java:16`), so MMS and call log are not reached. `Faults:127-185` compares the three watermarks, the record and the marker before and after, and searches the log and the reason for address and text. Guard `emptyPhone_skip` passes |
| AC-3, failed window query | Met | `Fetcher:96-103` returns an empty cursor before the forward query is sent; no SMS row, so no SMS write. `BulkFetcher.java:24-35` goes on with MMS and calls. `Faults:218-244`, both cases |
| AC-4, overlapping first runs | Met | `Fetcher:81` with `Prefs:174-178`. `Faults:250`: the released SMS is uploaded exactly once. Red at the start: "missing (1): SMS 2" |
| AC-5, binary date | Met | `Fetcher:201-211`: the `SQLiteException` of `getLong` becomes the Skip failure and the cursor is closed. `Faults:189` (fixture) and `Faults:199` (real SQLite of Robolectric; also asserts type, exception and order) |
| AC-6, cursors closed | Met | `Fetcher:106-127`: one `try` from the first window row to the hand-over; the `catch` closes both. `Faults:273-291`. I confirmed the probe with M-F8. Every other path is listed under "Every cursor"; one of them has no test (F-1) |
| AC-7, backlog not read | Met | `Fetcher:153`: without an entry above the watermark the loop counts to `getCount()` and makes no move. `Faults:293-317`: same moves for 10 and 100 rows; rows and order right without a limit and with limit 5. At the start the same assertions on rows and order passed and only the count of moves failed (100 against 10), so rows and order are as at the start |
| AC-8, fixture | Met | `SmsProviderFaults.kt`: null, exception or any cursor for a chosen query (`answer`), a cell that throws from `getString` or `getLong` from a chosen read on (`markCell`), closed state and moves (`lastCursor`). `:73-75` says what is not modelled, both points the criterion names. `LateVisibleSmsFixtures.kt` and `SmsBinaryColumnFixtures.kt` equal HEAD. "Every other existing test file": see AC-11 |
| AC-9, failing first | Met | `I1-red.txt` read line by line: 16 of 18 fail, each for the reason in plan 5.1; the two guards pass. `I2-part1.txt`: only the four cursor tests still fail. The log lists all 18 with their labels |
| AC-10, injections | Met, with a stated reading | `mutation-log.md`: 22 entries, each with write-ahead line, edit blob, restore and verdict; 22 detected. From `evidence/mutations/` I counted: **no new test failed under no injection.** Reading: M-F1 and M-F5 change the reaction to the failure, not the query call (SC-4, ruling 132). Three repeated by me, same sets and messages |
| AC-11, nothing else breaks | Met with ruling 173 | See "AC-11 in detail". 995 tests, 0 failures in my own gate |
| AC-12, smallest change | Met with ruling 132 (SC-1) | `git diff --name-only HEAD -- app/src/main` lists exactly the two files, 96/24 and 14/0. In `Prefs` one method is added (`:166-178`); `seedSmsBackupRecord` is unchanged. Reading: the check stands beside the method, because `LateVisibleSmsOverlapAndGuardsTest.kt:215` seeds while the marker is present and must keep every entry. No build, design or requirement file differs. No new preference key |
| AC-13, test count | Met | 977 at `91faada1` (`git grep -h "@Test" HEAD`), 995 in the working tree (`git grep --untracked -h "@Test"`, same paths). Difference 18 = 17 + 1, all this story's; the names are in the log's I1 table. The JUnit totals agree |
| AC-14, gate | Met | Start: `I0-gate.txt` `exit=0`, 977 tests, 2 skipped. End: my own gate from a clean tree, `exit=0`, 995, 0, 0, 2. `app/build.gradle` unchanged, so no floor moved. `@Ignore`: 6 lines before and after |
| AC-15, device: none | **Not run: not reachable** | A provider failure or a binary date cannot be produced on the emulator with the app's own state. No device step replaces it. Not reported as passed |
| IC-1, signatures | Met | The diff changes no signature that existed; the private `queryEntries` is replaced. `getMostRecentTimestamp` (`Fetcher:237-252`) still answers -1; `BackupItemsFetcherTest` passes unedited |
| IC-2, failure told from empty | Met | My `git grep`: four `performQuery(` and six `queryOrFail(` lines, as in the log's table; each caller read. Next section |

### Which queries are strict

| Query | Kind | A failure stores | Returns |
|-------|------|------------------|---------|
| Upgrade seed, `Fetcher:79` | strict | nothing at the seeding. A later upload of the same run writes watermark and record as usual, no marker | run goes on |
| Window, `:97` | strict | nothing for SMS; MMS and calls as usual | success |
| Skip, newest date `:202` and seed `:187` | strict | nothing | failure |
| Forward `:114`; first run, MMS, call log `:57` | tolerant | nothing | "nothing found", as before |
| Newest date of MMS and calls in Skip, `:242` | tolerant | **-1, as before** (not in this story) | success |

"Failed" means null, `SQLiteException` or `NullPointerException` (`:288-291`). A `SecurityException` passes through and ends as `missing_permission` (`BW:219`, `:284`).

### The lock: one hold or two

**I read one hold.** `Prefs:175-177` is a single `synchronized (SMS_RECORD_LOCK)` block around the look and the call of `seedSmsBackupRecord`. That method takes the same monitor again (`:155`), which the same thread may do without releasing the outer hold. No test can tell this from two separate holds; whoever edits the method has to read it again.

### Every cursor

| Cursor | Closed by |
|--------|-----------|
| Seed (upgrade, Skip) | `finally`, `Fetcher:221-223` |
| Newest date of Skip | `finally`, `:208-210` |
| Window | exception: `:124`, also when the forward query itself throws; nothing late: `:161`; otherwise with the merged cursor, by the worker (`BW:288`) |
| Forward | exception: `:125`; otherwise by the worker |
| Window query failed | nothing is open at the early return, `:102` |

Two gaps outside this story: cursors already fetched when a *later* type throws in `BulkFetcher`, and those of the retry after a token refresh (BUG-035, item 2).

### AC-11 in detail

`git diff HEAD --name-status -- app/src/test` gives one line, `M BackupWorkerIntegrationTest.kt`; untracked are the three new files only. **No other existing test file differs from HEAD.** The diff, line by line:

| Line | Content |
|------|---------|
| removed, comment | "watermark; with an empty Robolectric provider the timestamps default to 0." |
| added, comment | "watermark; with an empty SMS provider that is -1, "no message"." |
| added, comment (2 lines) | says that the empty provider is registered here, and why |
| added, code | `registerProvider(context, "sms", ProviderDouble(DataType.SMS))` as the first statement of `doWork_skipTag_executesSkipWithoutConnectingToImap` |

**No assertion changed:** success, 0 and 0, and the transport that throws when it is touched are as at HEAD. The new comment is true. The exception is right in substance: the old premise, an "empty provider", did not hold.

## My Runs

Five Gradle runs. None was refused by a repository, none hit the lock-file case, none was repeated. No version check and no reserve was used.

| # | Run | Duration | Result |
|---|-----|----------|--------|
| 1 | `clean :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport` | 187 s | `exit=0`, 152 of 160 tasks executed |
| 2 | M-F3, two new classes | 58 s | `exit=1`, 2 of 18 failed |
| 3 | M-F8, two new classes | 59 s | `exit=1`, 2 of 18 failed |
| 4 | M-F13, two new classes | 54 s | `exit=1`, 1 of 18 failed |
| 5 | QA-1, two new classes and the plan's `REG` | 73 s | `exit=0`, 163 tests, **no failure** |

**Gate against `evidence/I7-*.txt`:**

| Item | Mine | I7 | Expected |
|------|------|----|----------|
| Tests, failures, errors, skipped | 995, 0, 0, 2 | same | same |
| New classes; edited test | 17 and 1, all passed; passed | same | same |
| `BackupItemsFetcher` | 110 of 110 | 110 of 110 | 110 of 110 |
| `BackupItemsFetcher$QueryFailedException` | 2 of 2 | 2 of 2 | 2 of 2 |
| `DataTypePreferences` | 98 of 111 | 98 of 111 | 98 of 111 |
| Package `preferences` | **446** of 549 | 451 | 451 or 446 |
| Package `activity` | 198 of 1008 | 198 | 188, 197 or 198 |
| Package `service` | 1290 of 1459 | 1290 | - |

The difference of 5 in `preferences` is `CredentialMigrationGate` (19 covered lines against 24): the known unstable coverage of BUG-039, item 3. The plan had only derived the value 446; it is now seen. All other packages equal I7. The two skipped tests are in `AppTest` and `AuthPreferencesTest`.

## Injection Spot Checks

Applied by a script of my own with the plan's exact texts, restored from my own byte copies taken before the first edit. I did not use the developer's work folder, copies or restore. In each run `:app:compileDebugJavaWithJavac` was executed, so the injected code ran.

| Id | Blob while applied (as planned) | Failing set (= plan = developer) | Message (= developer's file) | Restore |
|----|------|------|------|------|
| M-F3 | `f855e34f…` | `failedNewest_skip_noCursor`, `failedNewest_skip_exception` | expected `Result.Failure`, was `Result.Success` | proven |
| M-F8 | `e2e026ac…` | `lateException_window`, `lateException_forward` | "window cursor closed / expected to be true" | proven |
| M-F13 | `4f237aef…` (`Prefs`) | `markerLookedForAgain_anotherBackupsWriteWaitsForTheSeeding` | "expected: waits / but was : has written" | proven |
| QA-1 | `a04f252b…` (not in the plan) | **none** | - | proven |

*Proven* means: after the restore `git hash-object` gave `10f5afba…` and `59575cd3…`; at the end the sha256 of both files equals that of my copies. M-F13 was conclusive at the first attempt.

### F-1 (low): no test notices a window cursor left open when no forward cursor exists yet

**QA-1:** in the `catch` at `Fetcher:122-127` the window cursor is closed only if a forward cursor was opened:

```java
if (forward != null) {
    window.close();
    forward.close();
}
```

- **What it breaks:** the window cursor stays open when the *forward query* throws something other than the three tolerated failures (for example `SecurityException`), or when the first pass over the window rows throws.
- **Why nothing sees it:** both AC-6 tests throw after the forward cursor exists. By a search for `isClosed`, no other test looks at these cursors, so I expect the full suite to pass too (not run).
- **Why it matters a little:** the code at the start closed the window cursor here, so this is old behaviour without a guard, and story U-084 edits this method next.
- **Harm if it happened:** one cursor left to the garbage collector. No SMS is lost or doubled.
- **The missing test:** answer `SmsQuery.FORWARD` with an `IllegalStateException`, assert that the exception leaves the fetch and that `lastCursor(WINDOW).isClosed`; a second case with `markCell(WINDOW, …, atRead = 1)`. The fixture can do both today.

AC-6 names only the second pass over the window and the pass over the forward rows, so the criterion is met.

## Failing-First Evidence

- **I1:** 16 red, 2 guards, reasons as planned. Both `lateException` tests stop at their first assertion ("window cursor closed"), so that the *forward* cursor was left open is not shown separately there. M-F9 shows it.
- **I2:** four red left, as planned.
- **I3, first attempt:** `I3-green.txt` says "matches" beside `failures=1`. `I3-regression-failure.txt` shows the failure and its reason, "Skip not done, the newest-date query failed (no cursor)". The log says plainly that the first file misleads.
- **I3, after E-10:** `I3-suite.txt`: 995 tests, 0 failures, `judged: OK`. By the timestamps the first injection (01:33:22Z) came after it.

## Runtime Claims

All seven have a probe that was seen failing; there is no escape-hatch entry. The quoted output matches the evidence files.

| # | Claim | Does the evidence carry it, and no more? |
|---|-------|------------------------------------------|
| C1 | Failed seed or window query is not "no SMS" | Yes. Limit stated: the provider runs in the app's process |
| C2 | A failed Skip changes nothing, one warning, no private text | Yes; the exception in the test quotes an address and a text. Repeated in part by me (M-F3) |
| C3 | Binary date throws, sorts first, ends Skip | Yes, for Robolectric's SQLite; the log says no phone is meant |
| C4 | Late exception leaves no cursor open | Yes: "after both queries have returned". The case of F-1 is outside its words |
| C5 | Overlap in one order, one thread | Yes; the limit is stated |
| C6 | The lock is held at the second look | Yes; M-F13 repeated by me. **The log does not claim one hold as observed:** it says "read, not observed" and "two separate holds would pass" |
| C7 | No moves without an entry above the watermark | Yes; "moves, not time" |

No criterion about runtime behaviour lacks an entry.

## Four User Cases (read in the code; no device)

**(a) First backup after the upgrade; the seeding query gets no answer**
- *Now:* new SMS are uploaded; watermark and their entries are stored, no marker. The worker returns success and the screen shows "Done". The next run seeds and writes the marker.
- *Before:* the marker was stored with an empty record, and the SMS of the last six hours were uploaded a second time.
- *Twice:* no. *Missed:* possible. An SMS that becomes visible before the run that seeds, dated within its window, counts as backed up and is never uploaded.
- *Recovers by itself:* yes, apart from such an SMS.

**(b) Ordinary backup; the window query fails**
- *Now:* nothing is stored for SMS; MMS and calls are backed up; the worker returns success. The screen shows "Done" and "There were no items to backup."
- *Before:* new SMS were uploaded, and a late one near the edge could be lost for good.
- *Missed or twice:* neither. *Recovers:* yes, at the next run whose query works. If the query fails every time, SMS backup stands still and only the system log says so.

**(c) Skip; no cursor for the newest date, or a binary date**
- *Now:* nothing is stored; the worker returns failure with "Skip not done, …". The screen shows "Error" and "Error during backup/restore: BackupWorker failed". The next tap on Backup asks the first-backup question again (`Preferences.java:220`, `MainActivity.java:395`).
- *Before, no cursor:* success; -1 and the marker were stored, and the next backup uploaded every SMS.
- *Before, binary date:* also a failure without a change, but with the database's own text in the log.
- *Recovers:* no cursor: yes, at the next attempt. **Binary date: no.** Skip fails every time until that SMS is deleted; "Backup" in the same question still works.

**(d) Two first backups overlap**
- *Now:* the second look finds the other run's marker and writes nothing, so an SMS released in between is uploaded once. Both runs return success.
- *Before:* that SMS was recorded without an upload and lost.
- *Twice:* **still possible, as before.** (1) Both runs can read the same new SMS and both upload it. (2) If the other run has already raised the watermark, its commit has pruned entries near the lower edge; this run still looks back from the watermark it read first and takes those SMS for late ones. The old code pruned in the same way, so this is no regression. U-084 (its plan, order 13) and U-086 carry it.
- *Recovers:* yes; at worst a duplicate remains in the mailbox.

**Are the owner's sentences (plan 10.4) accurate?** Yes for Skip without an answer: when Skip is offered, what was stored, what is shown, that nothing changes, that the question returns, and that a missing SMS permission gives the same words.

**What they do not tell the owner:**
1. Case (b): "Done" and "There were no items to backup." can also mean that the SMS could not be read.
2. Case (a): after a failed seeding a late SMS can be missed for good.
3. Case (c): with a binary date, trying Skip again does not help.
4. The protection covers SMS only. If the newest-date query for MMS or calls gets no answer, Skip still reports success, stores -1, and the next backup uploads all of them.

The story's notes hold 1 and 2; its "Technical Context" holds 3; its "Not in this story" holds 4.

## Integration Path Verification

| Component | Entry point | Call path | Verified |
|-----------|-------------|-----------|----------|
| `queryOrFail`, `selectRows` | every backup | `BW:259` → `BulkFetcher.fetch` → `Fetcher:45` → `:71` → `:79`, `:97`, `:121` | yes |
| `seedSmsBackupRecordUnlessMarked` | first backup after the upgrade | the same → `Fetcher:81` → `Prefs:174` | yes |
| `newestSmsDate`, `entriesOf` | Skip | `BW` `executeSkip` → `Fetcher:181` → `:185`, `:187` | yes |

## Behavioral Contract Verification

The story references no integration contract (`integration_contracts: []`).

| Contract | Clause | Implementation | Match |
|----------|--------|----------------|-------|
| `skipSms` | same signature; throws unchecked before any write; -1 on a phone without SMS | `Fetcher:181-198`, `:204` | yes |
| `getItemsForDataType` | same signature; late SMS first, limit, order; first run unchanged | `Fetcher:45-58`, `:131-166` | yes |
| `getMostRecentTimestamp` | -1 for no rows and for a failure, every type | `Fetcher:237-252` | yes |
| `seedSmsBackupRecord` | unchanged, seeds although the marker is there | `Prefs:154-164` | yes |
| CNTR-MODERNIZATION-004, Error Handling | a failure that is not retried returns `Result.failure()` | `BW:168` | yes |

## Capabilities Inventory

The nine RETAINED rows of the log were read at their lines and hold. The one row INTENTIONALLY REMOVED (moving through all forward rows) is what AC-7 asks for. "Changed on purpose" matches AC-1 to AC-3.

## Requirement Scope Coverage

| Requirement | Scope item | Covered | Evidence |
|-------------|------------|---------|----------|
| BUG-031, 2 (a) to (d) | failed queries, overlap | yes | `Fetcher:79-103`, `:181-211`; `Prefs:174` |
| BUG-031, 3 | cursors, unneeded read | yes | `Fetcher:106-127`, `:153` |
| BUG-031, 7 row I-6 | failing fixtures | yes | `SmsProviderFaults.kt` |
| BUG-031, 9 | binary date in Skip | yes | `Fetcher:206` |
| BUG-031, 4 to 6, 8, 10 to 12, rest of 7 | - | tracked in U-084 and U-085 | see below |
| REQ-MODERNIZATION-020 AC-1, AC-18 | "the first backup …" | yes, read as the first whose queries are answered (ruling 132) | H-1 |
| REQ-MODERNIZATION-020 AC-7, AC-13, AC-16, AC-17 | limit, Skip, restored rows, first run | yes | `LateVisibleSms…Test` classes and the restored-row guard pass |
| REQ-MODERNIZATION-015 AC-13 | count rule | yes | AC-13 above |

## Open Items and Hand-Overs

| # | Item | Goes to |
|---|------|---------|
| 1 | Repeat the commands of plan section 10 on the commit | Orchestrator |
| 2 | **H-1**, note in REQ-MODERNIZATION-020 under "Completeness of the SMS backup". Not yet there. Present exactly once: that heading; AC-1 "the first backup that completes without error after it became visible uploads it"; AC-14 "is uploaded by the first backup after it became visible"; AC-18 "the first backup after the upgrade". **The shorter AC-1 phrase without "uploads it" occurs twice** (AC-1 and AC-4), so it cannot serve as a unique anchor | Orchestrator, after the commit |
| 3 | **H-2**, condition (iv) in the stop rule of D14, DES-MODERNIZATION-014. Not yet there. The bullet "- (iii) at M3 the line …" stands exactly once. **Not listed so far:** three outcome rows below it ("Measured not affected", "Gap confirmed", "Gap not ruled out") begin "(i) to (iii) hold" and must become "(i) to (iv)", or the new condition does not bind them | Orchestrator, after the commit |
| 4 | F-1: one or two tests for the window cursor | U-084, which edits this method; otherwise U-085 |
| 5 | BUG-031 stays open: items 4, 5, 6, 8, 10 and the rest of 7 | U-084 |
| 6 | BUG-031 items 11 and 12; read error in the seed's rows; marker after a failed seeding; converter test on a real binary cell | U-085, with which the bug closes |
| 7 | U-084's plan: its expected start blobs `10f5afba…` and `59575cd3…` are this story's end blobs. Its `REG` (plan line 1949) does **not** name `UpgradeSeedLockTest`; add it. A test that runs Skip, or a backup above a watermark, must register an `sms` provider (ledger L15) | U-084 |
| 8 | A failed window query ends in "Done" and "no items" | BUG-032, item 4 (there already) |
| 9 | Cursors of the second fetch after a token refresh ("with or after U-082") | BUG-035, item 2 |
| 10 | Overlapping backups upload the same SMS twice | U-086; BUG-032, item 2 |
| 11 | Skip stores -1 for MMS or calls after a failed query; an SMS with a binary date is uploaded by every backup | No home yet: U-085, question SC-8, waits for a ruling |
| 12 | The four points the owner's text leaves out | Orchestrator, at the close |
| 13 | **New, not this story's:** `MainViewModel.mapWorkInfoToBackupState` maps every `SUCCEEDED` backup to 0 items, although the worker returns the real number. By reading, the screen can therefore end on "There were no items to backup." after a manual backup that uploaded SMS too. BUG-018 describes the same for the restore; I found no record for the backup. Not observed on a device | Orchestrator: BUG-032, item 4, or a bug of its own |

## Not Verified

- Anything on a phone or emulator: how a real SMS provider fails, a binary date across a process boundary, what the screen shows.
- One hold of the lock by a test: read only.
- QA-1 against the full suite: run against the two new classes and `REG` (163 tests) only.
- The other 19 injections, the red run and the part-1 run: judged from the evidence, not repeated.
- The time saved by AC-7: moves were counted, not time.
- `review-code.md` and `review-security.md`: written while I ran; not read, so this result is independent of them.
