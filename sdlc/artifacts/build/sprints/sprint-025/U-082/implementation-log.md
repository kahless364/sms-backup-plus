---
artifact_type: implementation-log
story_id: "U-082"
verdict: "PASS"
agent: "Developer"
timestamp: "2026-12-24T01:57:26Z"
files_changed: 3
files_created: 3
tests_added: 18
tests_passing: 993   # end gate: 995 tests, 0 failures, 0 errors, 2 skipped
---

# Implementation Log: U-082

Plan: `sdlc/artifacts/build/sprints/sprint-025/U-082/plan.md` (iteration 1 with Amendments A1 to A4). Session 1 (I0 to I3, stopped) worked from blob `662fb7f5ac1c5a3e8707d03a19a59b09a588c5b6`, before Amendment A4; session 2 from blob `52f709bb31a65ccc1cd09f471ccd3b38afcc5102`.

## Hand-over

| Item | Value |
|------|-------|
| Last finished step | **I7 (session 2). The build is complete** |
| Next step | None for the developer. The orchestrator commits (plan, section 10), then the reviews |
| `START` | `91faada18948939ee7ffa325c22b8d2592512861` |
| `C0`, `T0`, `S0` | 977, 977, 2 |
| `F0`, `P0` (missed lines of `BackupItemsFetcher`, `DataTypePreferences`) | 3, 13 |
| L6 and L7 (does a binary date throw, does it sort first) | **Both yes** on Robolectric's database (I1): `getLong` throws `SQLiteException`, and the binary date is the first row of `date DESC` |
| State of the tree | The fix, E-10 and the three new test files are in the working tree, uncommitted; `u82 text end` prints `RESULT mode=end mismatches=0`. No injection applied: 22 applied, 22 restored |
| Repeats (`r2`) and rows of section 7 that fired | no repeat. **D7 at I3** (stop of session 1), settled by ruling 173 and Amendment A4. D15 (information): the framework's hook changed the story's front matter when this log was first written (`updated_at`, and `current_build_phase` from `implementation` to `review`); left as it is |
| Gradle runs so far | **28** (session 1: 4; session 2: 24, the whole suite, 22 injections and the end gate); no repeat; `refusal=none` after each |

## I0: Start State and Baseline

| Item | Read | Plan |
|------|------|------|
| `START` | `91faada1`, a descendant of `f1c0c52e` (documentation commit on top of it) | a descendant of `f1c0c52e` |
| Ruling 132 in the story | present | present |
| The two tools | written from the plan's text; blobs `a988b0da…` and `7cde151f…`; `syntax-exit=0` | the same |
| Nine earlier stories | all `done` | `done` |
| `Fetcher`, `Prefs`, `Builder` against `b39a3970` | no difference | none |
| `git status` on the checked paths | empty | empty |
| `u82 text start` | `mismatches=0` | the same |
| Count at `START` (`C0`) | 977 | 977 |
| Daemon | none running | none `BUSY` |
| Baseline gate | `exit=0`, `refusal=none`, BUILD SUCCESSFUL in 1 min 51 s | `exit=0` |
| `T0`, `S0` | 977 tests, 0 failures, 0 errors, 2 skipped | 977 and 2 |
| Missed lines `F0`, `P0` | 3 of 89; 13 of 109 | 3 and 13 |
| Packages | `service` 1216/1384, `preferences` 449/547, `activity` 197/1008 | `preferences` 449 or 444 (BUG-039, item 3); `activity` 188, 197 or 198 (item 4) |

Evidence: `evidence/I0-start.txt`, `I0-gate.txt`, `I0-junit-totals.txt`, `I0-jacoco-packages.txt`, `I0-classes.txt`.

## I1: Failing First (AC-9)

No production edit. The tool wrote the three new test files with the plan's blobs; `u82 text red`: `mismatches=0`. Run on the unchanged code: `exit=1`, `refusal=none`,
`RESULT run=RED cases=18 failed=16 expected=16 matches`. The tool also checked the reason of each failure. Evidence: `evidence/I1-red.txt`.

**The two platform questions, answered by `realBinaryNewestDate_skip`** (its assertions on the platform's cursor passed; it failed only afterwards, at "Skip warnings", as planned):
- **L6: yes.** Reading a binary date with `getLong` throws `SQLiteException` on the SQLite database Robolectric carries (SDK 29).
- **L7: yes.** The binary date sorts above the number: it is the first row of `ORDER BY date DESC LIMIT 1`, with the cell type BLOB.

| Test | Criterion | Label | Failed at the start with |
|------|-----------|-------|--------------------------|
| `failedSeed_upgrade_noCursor`, `failedSeed_upgrade_exception` | AC-1 | red | `unexpected (2): SMS 1, SMS 2` |
| `failedSeed_upgrade_restoredSmsAboveTheWatermark_notUploaded` | added (plan 2.1) | guard | passed |
| `failedSeed_skip_noCursor`, `failedSeed_skip_exception` | AC-2 | red | expected instance of `Result.Failure`, was `Result.Success` |
| `failedNewest_skip_noCursor`, `failedNewest_skip_exception` | AC-2 | red | the same |
| `emptyPhone_skip` | AC-2 | guard | passed |
| `failedWindow_nothingPassedOver_noCursor`, `failedWindow_nothingPassedOver_exception` | AC-3 | red | `unexpected (1): SMS 3` (the new SMS was uploaded) |
| `overlappingUpgradeSeeding_lateSmsUploaded` | AC-4 | red | `missing (1): SMS 2` (never uploaded) |
| `binaryNewestDate_skip` | AC-5 | red | Skip warnings: expected 1, was 0 |
| `realBinaryNewestDate_skip` | AC-5, L6, L7 | red | the same |
| `lateException_window`, `lateException_forward` | AC-6 | red | "window cursor closed", expected to be true |
| `forwardRowsNotRead_nothingLate`, `forwardRowsNotRead_oneLateSms` | AC-7 | red | moves of the forward cursor: expected 10, was 100 |
| `markerLookedForAgain_anotherBackupsWriteWaitsForTheSeeding` | added (A2), AC-4 | red | expected "waits", was "not started, no second look" |

## I2: Part 1, Failed Queries

E-1 to E-7 by the tool: two `ok` lines (`BackupItemsFetcher.java` `d19d7acd…`, `DataTypePreferences.java` `59575cd3…`); `u82 text part1`: `mismatches=0`. Run: `exit=1`, `refusal=none`,
`RESULT run=PART1 cases=18 failed=4 expected=4 matches`: only `lateException_window`, `lateException_forward` ("window cursor closed") and the two `forwardRowsNotRead` tests (100 moves against 10) still fail.
The other twelve red tests pass, `UpgradeSeedLockTest` among them: the second thread was seen waiting. Evidence: `evidence/I2-part1.txt`.

## I3: Part 2, Cursors, and the Regression: Stopped at Row D7

| Step | Result |
|------|--------|
| E-8 and E-9 by the tool | one `ok` line, `BackupItemsFetcher.java` `10f5afba…` |
| `u82 text fixed` | `mismatches=0` |
| numstat against `START` | `DataTypePreferences.java` 14/0, `BackupItemsFetcher.java` 96/24: the plan's |
| `git status` under `app` | ` M` for the two production files, `??` for the three new test files |
| The 18 new tests | all pass: `RESULT run=GREEN cases=18 failed=0 expected=0 matches` |
| The whole run | **`exit=1`**, `refusal=none`; `files=18 tests=163 failures=1 errors=0 skipped=0`. Expected: `exit=0`, 0 failures |

Evidence: `evidence/I3-checks.txt`, `evidence/I3-green.txt` (the word "matches" in it covers the 18 new tests only; its last line shows the failure),
`evidence/I3-regression-failure.txt` (all 18 classes, and the failure).

**The failure:** `BackupWorkerIntegrationTest#doWork_skipTag_executesSkipWithoutConnectingToImap` (line 293), an existing test. It expects `Result.Success` and gets
`Failure {failure_reason : Skip not done, the newest-date query failed (no cursor)}`. It passed in the baseline gate.

**The cause** (read, and shown by the failure's text): this test class registers no provider for `sms`. The query for the newest date therefore returns null. Until now null counted
as "no SMS"; AC-2 (edit E-3) makes it a failure on purpose, and `failedNewest_skip_noCursor` requires exactly that. The test's comment speaks of "an empty Robolectric provider",
but there is none: an absent provider and a phone without SMS looked the same to the old code. `emptyPhone_skip` shows that Skip on an empty provider still succeeds.

**So two criteria contradict each other here:** AC-2 (a null cursor makes Skip fail) and AC-11 (every existing test passes unedited). The plan did not see it; its regression set holds this class,
but no plan step had run that class against the fix before (plan section 11, S6). It is not a chance failure: the outcome follows from the code. The run was not repeated and nothing was adjusted.

**Other tests that run Skip through the worker** (by search): `AutoBackupOffRunTest`, `LateVisibleSmsSkipResetRestoreTest` and `SmsBinaryColumnTest` passed in this run. `BackupWorkerForegroundTest` is not in the
regression set and has not run on the fix; by reading, it uses the harness that registers an `sms` provider, so it should not be affected.

### I3, continued (session 2)

**Ruling 173** (orchestrator, 2026-12-24): AC-11, "every existing test passes unedited", is read with one exception: in the one test above an empty `sms` provider is registered, so that the premise the test states is true. The plan's Amendment A4 carries it as edit E-10.

| Step | Result |
|------|--------|
| First checks | `START` is HEAD and the log's; no code or build commit since; `u82 text fixed`: `mismatches=0` |
| Tools written again from the plan | `u082.py` `88155ccc59c6b0f2c5161fa23a033213913ff404` (Amendment A4), `u082_inject.sh` `7cde151f…` (unchanged); `syntax-exit=0` |
| E-10 by the tool (part 3) | one `ok` line, `BackupWorkerIntegrationTest.kt` `2572525b3fc857d792a8cf8c6d1ad3a8042e4fd5`, `apply-exit=0`; numstat 4/1. **One added line and a corrected comment; no assertion changed** |
| `u82 text end` | `mismatches=0`; one `M` under `app/src/test`, three ` M` and three `??` under `app` |
| The whole unit-test suite on the fix, first attempt | `exit=0`, `refusal=none` |

```
ok  other classes=101 tests=977 failed=0 skipped=2
RESULT run=SUITE cases=18 failed=0 expected=0 matches
judged: OK (Gradle exit=0)
files=103 tests=995 failures=0 errors=0 skipped=2
```

`doWork_skipTag_executesSkipWithoutConnectingToImap` passes. `BackupWorkerForegroundTest` (12 tests) and `BackupWorkerCancelledRunTest` (7), which had not run on the fix before, pass too.
Evidence: `evidence/I3-e10-checks.txt`, `evidence/I3-suite.txt`.

## I4: Pristine Copies and Mutation Log

Copies of the two fixed files taken; blobs `10f5afba…` and `59575cd3…`, both `i/lf w/crlf`; `evidence/mutation-log.md` begun with the recovery note, `START` and the two sha256 lines (count 3). `u82 next`: `applied=0 restored=0`, `next=M-F1`.

## I5: Thirteen Injections (AC-10)

Each by one call of `u082_inject.sh`, in the order `u82 next` gave: write-ahead entry, one edit, one Gradle run (`exit=1`), restore by copy with sha256 and porcelain proof, comparison of the failing set **and of each failure's reason**. No repeat.

| Id | Edit | Result | Verdict | Restored |
|----|------|--------|---------|----------|
| M-F1 | `9097a17b…` in `BackupItemsFetcher` | 2 of 18 failed, 2 expected: matches | detected | yes |
| M-F2 | `5ccdd664…` in `BackupItemsFetcher` | 2 of 18 failed, 2 expected: matches | detected | yes |
| M-F3 | `f855e34f…` in `BackupItemsFetcher` | 2 of 18 failed, 2 expected: matches | detected | yes |
| M-F4 | `9aa3c27b…` in `BackupItemsFetcher` | 1 of 18 failed, 1 expected: matches | detected | yes |
| M-F5 | `f72ef5fb…` in `BackupItemsFetcher` | 2 of 18 failed, 2 expected: matches | detected | yes |
| M-F6 | `c1d61e83…` in `DataTypePreferences` | 2 of 18 failed, 2 expected: matches | detected | yes |
| M-F7 | `a55034ed…` in `BackupItemsFetcher` | 2 of 18 failed, 2 expected: matches | detected | yes |
| M-F8 | `e2e026ac…` in `BackupItemsFetcher` | 2 of 18 failed, 2 expected: matches | detected | yes |
| M-F9 | `219c6f81…` in `BackupItemsFetcher` | 2 of 18 failed, 2 expected: matches | detected | yes |
| M-F10 | `2f8908a3…` in `BackupItemsFetcher` | 2 of 18 failed, 2 expected: matches | detected | yes |
| M-F11 | `c55a5548…` in `BackupItemsFetcher` | 6 of 18 failed, 6 expected: matches | detected | yes |
| M-F12 | `a8e7f4f9…` in `BackupItemsFetcher` | 1 of 18 failed, 1 expected: matches | detected | yes |
| M-F13 | `4f237aef…` in `DataTypePreferences` | 1 of 18 failed, 1 expected: matches | detected | yes |

Every one of the 18 new tests fails under at least one of them. The lock test ended with "has written" under M-F13, not with "has not arrived". Evidence: `evidence/mutation-log.md`, `evidence/mutations/`.

## I6: Nine of Story U-070's Injections Again

The failing sets and the leading words of the messages are those story U-070 recorded; no wording differs on today's libraries (row D10 did not fire). No repeat.

| Id | Edit | Result | Verdict | Restored |
|----|------|--------|---------|----------|
| M-L1 | `1485e50f…` in `BackupItemsFetcher` | 23 of 49 failed, 23 expected: matches | detected | yes |
| M-L5 | `6fbfdfdd…` in `BackupItemsFetcher` | 33 of 49 failed, 33 expected: matches | detected | yes |
| M-L15 | `2a759d13…` in `BackupItemsFetcher` | 3 of 49 failed, 3 expected: matches | detected | yes |
| M-L17 | `1c26c793…` in `BackupItemsFetcher` | 2 of 49 failed, 2 expected: matches | detected | yes |
| M-L18a | `1dfa4d0f…` in `BackupItemsFetcher` | 3 of 49 failed, 3 expected: matches | detected | yes |
| M-L18b | `e8a1d117…` in `DataTypePreferences` | 25 of 49 failed, 25 expected: matches | detected | yes |
| M-L19i | `6bcd87fe…` in `BackupItemsFetcher` | 1 of 49 failed, 1 expected: matches | detected | yes |
| M-L19ii | `53e4c15d…` in `BackupItemsFetcher` | 3 of 49 failed, 3 expected: matches | detected | yes |
| M-L26 | `6613778d…` in `BackupItemsFetcher` | 1 of 49 failed, 1 expected: matches | detected | yes |

`u82 next`: `applied=22 restored=22 detected=22 survived=0 not-conclusive=0 no-verdict=0`, `next=none: go to I7`.

## I7: End Gate and Final Checks

| Item | Start (I0) | End (I7) | Expected |
|------|-----------|----------|----------|
| Gate | `exit=0` | `exit=0`, `refusal=none`, BUILD SUCCESSFUL in 2 min 31 s; coverage floors held | `exit=0` |
| Tests | 977, 0 failures, 0 errors, 2 skipped | **995, 0 failures, 0 errors, 2 skipped** | 977 + 18, 2 |
| Class `BackupItemsFetcher` | 86 of 89 lines, 3 missed | 110 of 110, 0 missed | 110 lines, at most 4 missed |
| Class `BackupItemsFetcher$QueryFailedException` | - | 2 of 2 | 2, 0 missed |
| Class `DataTypePreferences` | 96 of 109, 13 missed | 98 of 111, 13 missed | 111, 13 missed |
| Package `preferences` | 449/547 | 451/549 | 451 or 446 of 549 |
| Package `service` | 1216/1384 | 1290/1459 | grows |
| Package `activity` | 197/1008 | 198/1008 | 188, 197 or 198 (BUG-039, item 4): recorded, not this story's effect |

No other package differs. **Final checks:** `u82 text end` `mismatches=0`; `sha-exit=0`; three ` M` and three `??` under `app`; the production diff lists the two files only; **exactly one existing test file is modified, `BackupWorkerIntegrationTest.kt`, 4/1**;
no change to a build file, design or requirement; no commit since `START`; count of `@Test` in the working tree 995 (AC-13: 977 + this story's 18, listed in I1); four `performQuery(` and six `queryOrFail(` lines.
The commands were run on the working tree, because the developer does not commit; those that name the end commit are the orchestrator's (plan, section 10).
Evidence: `evidence/I7-gate.txt`, `I7-junit-totals.txt`, `I7-jacoco-packages.txt`, `I7-classes.txt`, `I7-final-checks.txt`.

**AC-15 (device): not run: not reachable.** A provider failure or a binary date cannot be produced on the emulator with the app's own state; it would need another app that writes to, or replaces, the SMS provider.

## Files Changed

| File | Change | Why |
|------|--------|-----|
| `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java` | modified, 96/24, `10f5afba…` | Items 2 a to c, 3 and 9 of BUG-031 (E-1 to E-6, E-8, E-9) |
| `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java` | modified, 14/0, `59575cd3…` | Item 2 d: the second look for the marker (E-7) |
| `app/src/test/java/com/zegoggles/smssync/service/BackupWorkerIntegrationTest.kt` | modified, 4/1, `2572525b…` | Ruling 173 (E-10): an empty provider in one test |
| `app/src/test/java/com/zegoggles/smssync/service/SmsProviderFaults.kt` | new, `81bc4458…` | The failing provider (AC-8) |
| `app/src/test/java/com/zegoggles/smssync/service/SmsProviderFaultsTest.kt` | new, `26b6707e…` | 17 tests |
| `app/src/test/java/com/zegoggles/smssync/service/UpgradeSeedLockTest.kt` | new, `f2307dc2…` | 1 test |

## Integration

`BackupWorker` calls `getItemsForDataType` through `BulkFetcher`, and that calls the look-back, `selectRows` and `seedSmsBackupRecordUnlessMarked`. `BackupWorker.executeSkip` calls `skipSms` (`BackupWorker.kt:212`), which calls `newestSmsDate` and `entriesOf`. All signatures that existed before are unchanged (IC-1); nothing is to be registered.

**Who treats a failed query how (IC-2),** lines of `BackupItemsFetcher.java`:

| Line | Query | A failure means |
|------|-------|-----------------|
| 79, `queryOrFail` | seed query at the upgrade | warning, no marker, no look-back in this run |
| 97, `queryOrFail` | window query | warning, no SMS in this run |
| 187, `queryOrFail` | seed query of Skip | Skip warning, `Result.Failure`, nothing written |
| 202, `queryOrFail` | newest SMS date of Skip | the same |
| 268, `queryOrFail` | inside `performQuery` | empty cursor, "nothing found" |
| 57, `performQuery` | first run without a watermark, MMS, call log | "nothing found", as before |
| 114, `performQuery` | forward query | "nothing found", as before |
| 242, `performQuery` | `getMostRecentTimestamp` (Skip for MMS and call log) | "nothing found" (-1), as before |

The other two of the four and six lines are the declarations (265, 277).

## Contract Adherence

`integration_contracts` is empty; no contract is touched. A Skip that fails returns `Result.failure()`, as CNTR-MODERNIZATION-004 (Error Handling) has it for a failure that is not retried.

## Capabilities Inventory (existing behaviour of the two changed files)

| Capability | State |
|------------|-------|
| Late SMS first, in date order, within the limit; recorded rows not counted; forward LIMIT widened by the entries above the watermark | RETAINED, `BackupItemsFetcher.java:104-165`; U-070's tests, and I6 |
| Second read of the record after both queries | RETAINED, `:120`; M-L26 |
| Forward cursor handed over as it is when nothing is late or dropped | RETAINED, `:160-164` |
| First run without a watermark, MMS and call log: the plain query | RETAINED, `:57` |
| Null, `SQLiteException`, `NullPointerException` give an empty cursor, with the log line "error querying DB" for an exception | RETAINED for forward, MMS, call log and `getMostRecentTimestamp`, `:265-273`. CHANGED ON PURPOSE for the seed, window and newest SMS date queries (AC-1 to AC-3) |
| `SecurityException` passes through to the worker | RETAINED, `:277-292` catches only the two named classes |
| Skip sets the watermark outright, -1 on a phone without SMS, one commit | RETAINED, `:194`, `:204`; `emptyPhone_skip` |
| Upgrade seeding with its log line | RETAINED, `:74-90`; the line is written only when this run did the seeding (AC-4) |
| `seedSmsBackupRecord` and every other method of `DataTypePreferences` | RETAINED, byte-equal; one method added, `DataTypePreferences.java:174` |
| Moving once through all forward rows when no entry lies above the watermark | INTENTIONALLY REMOVED (AC-7), `:153` |

No regression.

## Deviations

- **AC-11, by ruling 173:** `BackupWorkerIntegrationTest#doWork_skipTag_executesSkipWithoutConnectingToImap` is the one existing test that is edited (its set-up and comment; no assertion). The criterion's "lists added files only" is read as three added files and this one modified.
- **AC-12, by ruling 132 (SC-1):** the second look for the marker stands in the added method `seedSmsBackupRecordUnlessMarked`; `seedSmsBackupRecord` is unchanged.
- **`evidence/I3-green.txt` says "matches" for a run that failed.** The tool then judged only this story's classes; Amendment A4 corrected it. The file is kept as it was written.
- **Sessions:** I5 to I7 were done in session 2 and not in a third one, by the orchestrator's decision, because the suite run of I3 was green at its first attempt.

## Runtime Claims

Seven claims, each with a probe that was seen failing; no escape-hatch entry. A probe's command is a function or script of the plan (sections 3.3 and 4.0); its raw output stands in `evidence/` under the same name.

- **Claim:** After an upgrade or with a stored watermark, a seed or window query that gives no cursor or throws `SQLiteException` is not taken for "no SMS": no marker after a failed seeding; no SMS uploaded and the watermark unchanged after a failed window query; the next run catches up, and an SMS that becomes visible after the run that seeds is uploaded once.
  **Class:** other: reaction to a failing provider
  **Probe design:** The whole worker (`doWork`) over a provider registered for `sms` that answers null or throws for one chosen query, then works again. It can fail: at the start commit all four did, and under M-F1, M-F5 and M-F12.
  **Probe command + raw output:** `tests I1-red $NEW`: `unexpected (2): SMS 1, SMS 2 / --- / expected      : [SMS 3] / but was       : [SMS 1, SMS 2, SMS 3]` (`failedSeed_upgrade_noCursor`), `unexpected (1): SMS 3 / --- / expected      : [MMS 1, CALLLOG 1] / but was       : [SMS 3, MMS 1, CALLLOG 1]` (`failedWindow_nothingPassedOver_noCursor`); `tests I3-suite`: `RESULT run=SUITE cases=18 failed=0 expected=0 matches`; `u082_inject.sh M-F1`, `M-F5`, `M-F12`: `RESULT run=M-F1 cases=18 failed=2 expected=2 matches`, `RESULT run=M-F5 cases=18 failed=2 expected=2 matches`, `RESULT run=M-F12 cases=18 failed=1 expected=1 matches`
  **Limits:** the provider runs in the app's process; how a phone's provider fails is read, not observed.
- **Claim:** A Skip whose newest-date query or seed query fails (no cursor, or `SQLiteException`), or whose newest date is binary, returns a failure, changes none of the three watermarks, the record or the marker, and writes one warning without address or text. *(Wording narrowed by the orchestrator on 2026-12-24 after the code review, W-1: the probes cover a failed query and a binary newest date. Not claimed: a seed query that answers and a row of it that then cannot be read; there Skip also fails and changes nothing, but writes no Skip warning, and the provider's exception text reaches the log and the failure reason. That case is story U-085's, AC-4.)*
  **Class:** other: reaction to a failing provider
  **Probe design:** As above, with an SMS, an MMS and a call newer than the stored watermarks, so that a half-done Skip would show, and an exception whose text quotes an address and a message. It can fail: at the start commit, and under M-F2, M-F3, M-F4 and M-F11.
  **Probe command + raw output:** `tests I1-red $NEW`: `expected instance of: androidx.work.ListenableWorker.Result.Failure / but was instance of : androidx.work.ListenableWorker.Result.Success / with value          : Success {mOutputData=Data {backed_up : 0, items_to_sync : 0, }}` (`failedSeed_skip_noCursor`), `expected instance of: androidx.work.ListenableWorker.Result.Failure / but was instance of : androidx.work.ListenableWorker.Result.Success / with value          : Success {mOutputData=Data {backed_up : 0, items_to_sync : 0, }}` (`failedNewest_skip_noCursor`); `tests I3-suite`: `RESULT run=SUITE cases=18 failed=0 expected=0 matches`; `u082_inject.sh M-F2`, `M-F3`, `M-F4`, `M-F11`: `RESULT run=M-F2 cases=18 failed=2 expected=2 matches`, `RESULT run=M-F3 cases=18 failed=2 expected=2 matches`, `RESULT run=M-F4 cases=18 failed=1 expected=1 matches`, `RESULT run=M-F11 cases=18 failed=6 expected=6 matches`. The other side, an existing test: `doWork_skipTag_executesSkipWithoutConnectingToImap` failed without any `sms` provider: `expected instance of: androidx.work.ListenableWorker.Result.Success / but was instance of : androidx.work.ListenableWorker.Result.Failure / with value          : Failure {mOutputData=Data {failure_reason : Skip not done, the newest-date query failed (no cursor), }}`; with an empty provider (E-10) it passes in `I3-suite`: Skip succeeds with 0 and 0
- **Claim:** A newest SMS date stored as a binary value makes `getLong` throw `SQLiteException`, sorts above the number in the probe's table, and ends Skip as above. *(Wording narrowed on 2026-12-24, W-1: the probe has one number beside the binary value; that a binary value sorts above every number is SQLite's documented order, read, not observed here.)*
  **Class:** other: library behaviour
  **Probe design:** An in-memory table of the SQLite that Robolectric 4.18.1 carries; the test asserts the cell's type, the exception and the order before it runs Skip on that cursor. It can fail: under M-F7 Skip succeeds.
  **Probe command + raw output:** `tests I1-red $NEW`: `Skip warnings / value of    : iterable.size() / expected    : 1 / but was     : 0 / iterable was: []` (`realBinaryNewestDate_skip`); `tests I3-suite`: `RESULT run=SUITE cases=18 failed=0 expected=0 matches`; `u082_inject.sh M-F7`: `RESULT run=M-F7 cases=18 failed=2 expected=2 matches`, `expected instance of: androidx.work.ListenableWorker.Result.Failure / but was instance of : androidx.work.ListenableWorker.Result.Success / with value          : Success {mOutputData=Data {backed_up : 0, items_to_sync : 0, }}` (`realBinaryNewestDate_skip`)
  **Limits:** no phone's database and no process boundary.
- **Claim:** An exception while rows are read, after both queries have returned, leaves neither the window nor the forward cursor open.
  **Class:** other: resource
  **Probe design:** The fetcher over cursors that throw at one marked cell, in the second pass over the window rows and in the pass over the forward rows; both cursors are asked whether they are closed. It can fail: at the start commit, and under M-F8 (window) and M-F9 (forward).
  **Probe command + raw output:** `tests I2-part1 $NEW`: `window cursor closed / expected to be true` (`lateException_window`), `window cursor closed / expected to be true` (`lateException_forward`); `tests I3-suite`: `RESULT run=SUITE cases=18 failed=0 expected=0 matches`; `u082_inject.sh M-F8`: `RESULT run=M-F8 cases=18 failed=2 expected=2 matches`, `window cursor closed / expected to be true` (`lateException_window`); `u082_inject.sh M-F9`: `RESULT run=M-F9 cases=18 failed=2 expected=2 matches`, `forward cursor closed / expected to be true` (`lateException_forward`)
- **Claim:** If a second backup seeds and writes the marker after the first one looked for it and before the first one's query, an SMS that becomes visible directly afterwards is uploaded once.
  **Class:** concurrency/races
  **Probe design:** A complete second backup runs at the start of the first one's seed query and the hidden SMS is released behind it; the order is fixed by the provider's hook and asserted. It can fail: at the start commit and under M-F6 the SMS is never uploaded.
  **Probe command + raw output:** `tests I1-red $NEW`: `missing (1): SMS 2 / --- / expected   : [SMS 2] / but was    : []` (`overlappingUpgradeSeeding_lateSmsUploaded`); `tests I3-suite`: `RESULT run=SUITE cases=18 failed=0 expected=0 matches`; `u082_inject.sh M-F6`: `missing (1): SMS 2 / --- / expected   : [SMS 2] / but was    : []` (`overlappingUpgradeSeeding_lateSmsUploaded`), `RESULT run=M-F6 cases=18 failed=2 expected=2 matches`
  **Limits:** this one order, on one thread. The order that needs two threads is the next claim.
- **Claim:** While the seeding looks for the marker a second time it holds the record's lock: another backup's write that starts then has to wait, and ends after the seeding.
  **Class:** concurrency/races
  **Probe design:** `UpgradeSeedLockTest`: at that look a second thread with its own preferences object starts the write every seeding uses. Its arrival is checked: it must be `BLOCKED`, the state of a thread that waits for a `synchronized` block, at 50 looks in a row, and must end after the seeding. A thread that does not arrive within 10 s fails the test. It can fail: with the lock taken away around the look and the write (M-F13) the other thread has written.
  **Probe command + raw output:** `tests I3-suite`: `RESULT run=SUITE cases=18 failed=0 expected=0 matches`; `u082_inject.sh M-F13`: `the other backup's write at the second look for the marker / expected: waits / but was : has written` (`markerLookedForAgain_anotherBackupsWriteWaitsForTheSeeding`), `RESULT run=M-F13 cases=18 failed=1 expected=1 matches`. At the start commit it fails for another reason, there is no second look: `tests I1-red $NEW`: `the other backup's write at the second look for the marker / expected: waits / but was : not started, no second look` (`markerLookedForAgain_anotherBackupsWriteWaitsForTheSeeding`)
  **Limits:** that the seeding's write is under the same hold as the look is read, not observed (one `synchronized` block in `seedSmsBackupRecordUnlessMarked`); two separate holds would pass, so the code review has to read that method. Preferences in memory, not the file.
- **Claim:** With no record entry above the watermark, the fetch hands over the forward rows without moving through them: as many moves for 100 rows as for 10, with the same rows, order and limit.
  **Class:** other: calls to the platform's cursor
  **Probe design:** The fetcher over a cursor that counts its moves (`onMove`), with nothing late and with one late SMS. It can fail: at the start commit and under M-F10 there are 100 moves against 10.
  **Probe command + raw output:** `tests I1-red $NEW`: `moves of the forward cursor for 100 rows, compared with 10 / expected: 10 / but was : 100` (`forwardRowsNotRead_nothingLate`), `moves of the forward cursor for 100 rows, compared with 10 / expected: 10 / but was : 100` (`forwardRowsNotRead_oneLateSms`); `tests I3-suite`: `RESULT run=SUITE cases=18 failed=0 expected=0 matches`; `u082_inject.sh M-F10`: `RESULT run=M-F10 cases=18 failed=2 expected=2 matches`, `moves of the forward cursor for 100 rows, compared with 10 / expected: 10 / but was : 100` (`forwardRowsNotRead_nothingLate`)
  **Limits:** moves, not time.

**Not claimed:**
- *How a phone's provider fails.* That the platform answers null when the provider is dead is read in the SDK source. The probes give the app what the story defines as a failed query.
- *A provider that dies between two pages of rows:* not cured here; story U-085.
- *The seed cursor is closed when a row cannot be read:* settled by reading, an unchanged `finally` around the loop. `realBinaryNewestDate_skip` shows the close of the newest-date cursor.
- *One hold of the lock, not two:* the probe passes also if the look and the write each take the lock by themselves. That both stand in one `synchronized` block is read. The code review has to read `seedSmsBackupRecordUnlessMarked` for this, and so does whoever edits it later.
- *Process death.* Skip writes once, in one commit, after both queries: read, not probed. This log does not say "survives a crash".
- *What the screen shows* after a failed Skip or a failed window query: read in the code.
- *A binary date across a process boundary, or a vendor's provider:* AC-15.

## Phase Completion Report
---
story_id: "U-082"
phase: "implementation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-082/implementation-log.md"
story_status: "in-progress"
current_build_phase: "code-review"
files_changed:
  - "app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java"
  - "app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java"
  - "app/src/test/java/com/zegoggles/smssync/service/BackupWorkerIntegrationTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/SmsProviderFaults.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/SmsProviderFaultsTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/UpgradeSeedLockTest.kt"
tests_run: 995
tests_passed: 993
errors: []
notes: "2 tests skipped, as at the start. One existing test edited under ruling 173. AC-15 not run: not reachable."
---
