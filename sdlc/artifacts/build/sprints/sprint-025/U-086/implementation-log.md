---
artifact_type: implementation-log
story_id: "U-086"
verdict: "PASS"
agent: "Developer"
timestamp: "2026-12-24T18:43:28Z"
files_changed: 10
files_created: 4
tests_added: 32
tests_passing: 1047   # end gate: 1049 tests, 0 failures, 0 errors, 2 skipped
---

# Implementation Log: U-086

Plan: `sdlc/artifacts/build/sprints/sprint-025/U-086/plan.md` (iteration 1 with Amendments A1 and A2). Session 1: I0 to I4. Session 2: I5 and I6. Session 3: I7 (Amendment A2, after the code review; tests and tools only). **Finished as planned; no stop row fired.** The sections I0 to I6 say what sessions 1 and 2 saw, with the A1 forms of three test files; what changed since is in "Session 3 (Amendment A2)".

## Hand-over

| Item | Value |
|------|-------|
| Last finished step; next step | **I7, the end of the build**; next: the orchestrator's; `u86 next` prints `next=none: go to the end gate`, and that gate has run (I7 step 5) |
| The plan's blob | `0cf8a3bf452784ed8d9276906c02763e5c08338f` (A2; sessions 1 and 2: `99a3365c36e4ffd3a68c62186f58ff303c52fd2f`) |
| `START` | `e4200ee44030380658a6735b1c1b75a98c1581a1` |
| `C0`, `T0`, `S0` | 1017, 1017, 2 |
| Missed lines at the start | `BackupWorker` 16, `RestoreWorker` 42, `State` 0, `SmsSyncState` 0 |
| State of the tree | `u86 text fixed`: `RESULT mode=fixed mismatches=0`; ten ` M` and four `??` under `app` and `README.md`, uncommitted; no injection applied (`applied=34 restored=34`); the ten pristine copies and their sha256 list are in the work folder, the list also in `evidence/mutation-log.md` |
| Repeats (`r2`) and rows of section 7 that fired | no repeat, no stop row in any of the three sessions, no unplanned time bound (I2: see there). D15 (information): when this log was first written, after I0, the framework's hook changed the story's front matter (`updated_at`; `current_build_phase` to `review`); left as it is |
| Gradle runs; `refusal=none` after each | 41: 4 in session 1 (I0 to I3), 30 in session 2 (29 injections, the end gate), 7 in session 3 (the suite, five injection runs, the end gate); yes |

## I0: Start State and Baseline

| Item | Read | Plan |
|------|------|------|
| `START` | `e4200ee4`, a descendant of `f0c5c96a` | a descendant of `f0c5c96a` |
| The three tools | written from the plan's text; blobs `befcf07b…`, `1814249b…`, `d4f56984…`; `syntax-exit=0` | the same |
| U-074, U-081, U-082, U-083, U-084, U-087, read from the commit | all `done` | `done` |
| CR-020 implemented; K-5 in the contract | 1; 1 | 1; 1 |
| `git status` on the checked paths | empty | empty |
| `u86 text start` | `mismatches=0` | the same |
| WorkManager, kotlinx-coroutines | 2.9.1, 1.7.3 | the same |
| Count at `START` (`C0`) | 1017 | 1017 |
| Daemon | none running | none `BUSY` |
| Baseline gate | `exit=0`, `refusal=none`, BUILD SUCCESSFUL in 1 min 26 s | `exit=0` |
| `T0`, `S0` | 104 files, 1017 tests, 0 failures, 0 errors, 2 skipped | the same |
| Missed lines | `BackupWorker` 16 of 188, `RestoreWorker` 42 of 258, `State` 0, `SmsSyncState` 0 | 16, -, 0, 0 |
| Packages | `service` 1336/1505, `service.state` 115/122, `preferences` 476/574, `activity` 198/1008 | `preferences` 476 or 471, `activity` 188 to 198 (BUG-039, items 3 and 4) |

Evidence: `evidence/I0-start.txt`, `I0-gate.txt`, `I0-junit-totals.txt`, `I0-jacoco-packages.txt`, `I0-classes.txt`.

## I1: Failing First

No production edit: `git status` on `app/src/main` and `README.md` was empty. The tool wrote part 0: six `ok` lines; `u86 text red`: `mismatches=0`. The first run of these tests on Robolectric: `exit=1`, `refusal=none`, `RESULT run=RED cases=77 failed=21 expected=21 matches`, `judged: OK (Gradle exit=1)`.

- **20 of the 32 new tests failed, each for its planned reason; the 12 guards passed.** Sixteen say that a backup beside a busy one "has ended" instead of "waits" (15 "has ended: success"; the run at attempt 4, whose login fails, "has ended: failure(backoff_cap_exceeded)"). The other four: T1 uploaded rows 2 and 4, row 3 is missing; a second start began with `LOGIN` instead of `CALC`; there was no state `WAITING_BACKUP`; the screen showed `FINISHED_BACKUP`.
- **The rewritten places.** `overlap_secondBackupInsideTheFirst_…` failed as planned at its first place ("the second backup while the first is held": "has ended: success"); its second place comes after that and was not reached at I1. The three places below the turn (`overlappingUpgradeSeeding_lateSmsUploaded`, `otherBackupsUploadAndPrune_newSmsUploaded`, `twoBackupsChooseAtOnce_bothHear`) passed, as planned.
- **What a red run does not show:** a test stops at its first failed assertion. The assertions after "waits" were met for the first time at I2 and I3; which of them the injections showed failing: "What Is Shown, and by What".

Evidence: `evidence/I1-red.txt`.

## I2: Part 1, the Lock and the Worker; the Whole Suite

Two `ok` lines; `u86 text part1`: `mismatches=0`. Run in 1 min 58 s: `exit=1` as expected, `refusal=none`; `ok  other classes=101 tests=972 failed=0 skipped=2`, `RESULT run=PART1 cases=77 failed=2 expected=2 matches`, `judged: OK (Gradle exit=1)`. All 30 tests of `BackupsWaitTest` and all five rewritten places pass; only the two screen tests still fail, for the lack of the state (the whole-way test after its own 10 s wait for that state had run out: 12.5 s, the screen still at `INITIAL`; its planned failure). No existing test failed or hung. Evidence: `evidence/I2-part1.txt`.

## I3: Part 2, the Screen; the Whole Suite on the Complete Change

Six `ok` lines; `u86 text fixed`: `mismatches=0`; the numstat equals plan section 3; ten ` M`, four `??`. Run in 1 min 51 s: `exit=0`, `refusal=none`; `ok  other classes=101 tests=972 failed=0 skipped=2`, `RESULT run=SUITE cases=77 failed=0 expected=0 matches`, `judged: OK (Gradle exit=0)`; `files=106 tests=1049 failures=0 errors=0 skipped=2`. The longest of the new tests took 1.7 s (the whole-way screen test). Evidence: `evidence/I3-checks.txt`, `evidence/I3-suite.txt`.

## I4: Pristine Copies and the Mutation Log's Header

`copy-exit=0`; the ten blobs are those of the plan; nine tracked files `i/lf w/crlf`, `BackupTurn.kt` LF and untracked. The header holds `START` and ten sha256 lines (count 11). `u86 next`: `applied=0 restored=0 detected=0 survived=0 not-conclusive=0 no-verdict=0`, `next=M-1`.

## I5: The 29 Injections (and, as further rows, the five runs of session 3)

Resume check first: `resume-ok applied=0 restored=0`, `RESULT mode=fixed mismatches=0`, `next=M-1`, nothing before `commits-end`. Then one call of the plan's script per id, in the order `u86 next` gave, from 2026-12-24T17:23:04Z to 2026-12-24T17:57:57Z. **All 29 `detected`; every observed set equals the expected one, every reason is the planned one, Gradle's exit code was 1 each time, `refusal=none` after each; no repeat.** After each run the script restored the files (`sha-exit=0`, porcelain as before), and `u86 text … fixed` printed `mismatches=0` before the next one. No test failed outside a planned set. At the end: `applied=29 restored=29 detected=29 survived=0 not-conclusive=0 no-verdict=0`, `next=none: go to I6`.

**W** = the 16 tests in which a run waits (`arriveAndWait`): `cancelledInsideAnUpload_theReplacementWaitsUntilItHasReturned`, `incomingBusy_broadcastWaits`, `manualThatWaits_foregroundOnce_waitPublished_replacedBeforeTheLogin`, `manualWhoseWaitIsNotStoredYet_keepsItsPlace`, `refusedLogin_theSecondAttemptIsInsideTheTurn`, `regularBusy_incomingWaits`, `regularBusy_manualWaits`, `smsDuringTheWait_uploadedByTheWaitingBackup`, `switchedOffAndOnAgainDuringTheWait_theRunWorks`, `switchedOffDuringTheWait_broadcastAndManualBackUp`, `switchedOffDuringTheWait_incomingEndsAtItsTurn`, `switchedOffDuringTheWait_regularEndsAtItsTurn`, `waitAtAttemptsFourAndTen_eachRunReturnsItsOwnResult`, `waitingBackup_cancelledAsItsTurnComes_theNextOneIsServed`, `waitingBackup_cancelled_endsAtOnce_theNextOneIsServed`, `waitingBackups_workInOrderOfArrival`. Time = the whole call: checks, edit, Gradle, restore, judgement.

| Run | The one change | Expected | Observed failing set | Verdict | Time |
|-----|----------------|----------|----------------------|---------|------|
| M-1 | the lock is not taken | 20 | 20, the same: **W** (16), `limitOne_secondBeginsBeforeTheFirstHasStored_nothingPassedOver`, `manualBackupThatWaits_isShown_andStoppedFromTheScreen`, `manualStartedAgain_replacesAnOldWaitingState`, `overlap_secondBackupInsideTheFirst_noRowLost_atMostTwice_thirdRunUploadsNothing` | detected | 77 s |
| M-3 | each run has a lock of its own | 18 | 18, the same: **W** (16), `limitOne_secondBeginsBeforeTheFirstHasStored_nothingPassedOver`, `manualBackupThatWaits_isShown_andStoppedFromTheScreen` | detected | 85 s |
| M-2 | the lock only around the upload, after the fetch | 19 | 19, the same: **W** (16), `limitOne_secondBeginsBeforeTheFirstHasStored_nothingPassedOver`, `manualBackupThatWaits_isShown_andStoppedFromTheScreen`, `manualStartedAgain_replacesAnOldWaitingState` | detected | 70 s |
| M-6 | the lock is not given back after an exception | 3 | 3, the same: `cancelledInsideAnUpload_theReplacementWaitsUntilItHasReturned`, `turnIsGivenBack_afterACancelDuringAnUpload`, `turnIsGivenBack_afterSuccess_nothing_retry_failure` | detected | 107 s |
| M-13 | the lock is taken a second time after a refused login | 2 | 2, the same: `refusedLogin_theRunDoesNotWaitForItself_andGivesTheTurnBack`, `refusedLogin_theSecondAttemptIsInsideTheTurn` | detected | 112 s |
| M-7 | the wait stands outside the `try` | 3 | 3, the same: `manualBackupThatWaits_isShown_andStoppedFromTheScreen`, `waitingBackup_cancelledAsItsTurnComes_theNextOneIsServed`, `waitingBackup_cancelled_endsAtOnce_theNextOneIsServed` | detected | 96 s |
| M-8 | no check of the setting after the wait | 2 | 2, the same: `switchedOffDuringTheWait_incomingEndsAtItsTurn`, `switchedOffDuringTheWait_regularEndsAtItsTurn` | detected | 76 s |
| M-9 | the check after the wait covers every type | 1 | 1, the same: `switchedOffDuringTheWait_broadcastAndManualBackUp` | detected | 54 s |
| M-10 | no waiting state is published | 3 | 3, the same: `manualBackupThatWaits_isShown_andStoppedFromTheScreen`, `manualThatWaits_foregroundOnce_waitPublished_replacedBeforeTheLogin`, `regularBusy_manualWaits` | detected | 60 s |
| M-11 | the waiting state is always published | 6 | 6, the same: `incomingBusy_broadcastWaits`, `manualStartedAgain_replacesAnOldWaitingState`, `manualThatDoesNotWait_neverPublishesTheWait`, `manualThatWaits_foregroundOnce_waitPublished_replacedBeforeTheLogin`, `regularBusy_incomingWaits`, `regularBusy_manualWaits` | detected | 51 s |
| M-12 | `RestoreWorker` takes the lock | 2 | 2, the same: `backupBesideAHeldRestore_ends`, `restoreBesideABusyBackup_ends` | detected | 81 s |
| M-15 | a `SKIP` run takes the lock | 2 | 2, the same: `backupBesideAHeldSkip_ends`, `skipBesideABusyBackup_ends` | detected | 78 s |
| M-14 | a waiting `MANUAL` run goes ahead | 2 | 2, the same: `switchedOffDuringTheWait_broadcastAndManualBackUp`, `waitingBackups_workInOrderOfArrival` | detected | 59 s |
| M-4 | a run that finds another busy ends with success | 19 | 19, the same: **W** (16), `limitOne_secondBeginsBeforeTheFirstHasStored_nothingPassedOver`, `manualBackupThatWaits_isShown_andStoppedFromTheScreen`, `smsBeforeTheWait_uploadedByTheSecondBackup` | detected | 62 s |
| M-5 | the same, with `Result.retry()` | 19 | 19, the same: **W** (16), `limitOne_secondBeginsBeforeTheFirstHasStored_nothingPassedOver`, `manualBackupThatWaits_isShown_andStoppedFromTheScreen`, `smsBeforeTheWait_uploadedByTheSecondBackup` | detected | 51 s |
| M-16 | an old waiting state is not replaced | 1 | 1, the same: `manualStartedAgain_replacesAnOldWaitingState` | detected | 53 s |
| M-17 | the run waits for its state to be stored before it gets into the line | 1 | 1, the same: `manualWhoseWaitIsNotStoredYet_keepsItsPlace` | detected | 73 s |
| M-18 | no check of the setting at the start | 1 | 1, the same: `autoBackupOff_startBesideABusyBackup_endsWithoutWaiting` | detected | 64 s |
| M-19 | the start rule also ends a run whose schedule is "Never" | 2 | 2, the same: `autoBackupOn_incomingScheduleNever_backsUp`, `autoBackupOn_regularScheduleNever_backsUp` | detected | 52 s |
| M-20 | the row leaves the buttons alone for a waiting backup | 2 | 2, the same: `manualBackupThatWaits_isShown_andStoppedFromTheScreen`, `row_whileABackupWaits_thenAtItsLogin_thenStopped` | detected | 50 s |
| M-21 | the state does not count as running | 2 | 2, the same: `manualBackupThatWaits_isShown_andStoppedFromTheScreen`, `row_whileABackupWaits_thenAtItsLogin_thenStopped` | detected | 47 s |
| M-22 | a switch-off during the wait is remembered | 1 | 1, the same: `switchedOffAndOnAgainDuringTheWait_theRunWorks` | detected | 71 s |
| M-F6 | U-082: the marker is not looked for again | 1 | 1, the same: `overlappingUpgradeSeeding_lateSmsUploaded` | detected | 72 s |
| M-G11 | U-084: no look before the forward query | 4 | 4, the same: `otherBackupsUploadAndPrune_newSmsUploaded`, `raiseDuringWindowQuery_smsAboveItFirst_thenTheOldest`, `restoredRowPrunedAtOnce_newSmsUploaded`, `restoredRowsAboveTheWatermark_duringWindowQuery_newSmsUploaded` | detected | 51 s |
| M-G12 | U-084: told after pruning | 3 | 3, the same: `everyWayIntoTheRecord_isHeard`, `twoBackupsChooseAtOnce_bothHear`, `upgradeSeeding_restorePrunesDuringTheSeedQuery_nothingUploaded` | detected | 54 s |
| M-G14 | U-084: the end of one selection ends all | 2 | 2, the same: `otherBackupsUploadAndPrune_newSmsUploaded`, `twoBackupsChooseAtOnce_bothHear` | detected | 51 s |
| M-G3 | U-084: the record at the end only | 11 | 11, the same: `everyWayIntoTheRecord_isHeard`, `otherBackupsUploadAndPrune_newSmsUploaded`, `resetBetweenTheQueries`, `resetBetweenWatermarkAndRecord`, `resetDuringTheForwardQuery`, `restorePrunes_betweenWatermarkAndRecord_lateSmsUploaded`, `restorePrunes_duringForwardQuery_lateSmsUploaded`, `restorePrunes_duringWindowQuery_lateSmsUploaded`, `restoredRowPrunedAtOnce_newSmsUploaded`, `twoBackupsChooseAtOnce_bothHear`, `upgradeSeeding_restorePrunesDuringTheSeedQuery_nothingUploaded` | detected | 47 s |
| M-G4 | U-084: the record of the start only | 7 | 7, the same: `everyWayIntoTheRecord_isHeard`, `recordedRowAboveARaise_olderSmsIsNotPassedOver`, `restorePrunes_betweenWatermarkAndRecord_lateSmsUploaded`, `restorePrunes_duringForwardQuery_lateSmsUploaded`, `restorePrunes_duringWindowQuery_lateSmsUploaded`, `restoredRowsAboveTheWatermark_duringWindowQuery_newSmsUploaded`, `twoBackupsChooseAtOnce_bothHear` | detected | 42 s |
| M-G7 | U-084: the widened `LIMIT` | 5 | 5, the same: `limitOne_twoRowsShareARecordedKey_laterSmsUploaded`, `otherBackupsUploadAndPrune_newSmsUploaded`, `raiseDuringWindowQuery_smsAboveItFirst_thenTheOldest`, `restoredRowPrunedAtOnce_newSmsUploaded`, `restoredRowsAboveTheWatermark_duringWindowQuery_newSmsUploaded` | detected | 44 s |
| M-23 (session 3) | the check after the wait stands between `lock()` and the `try`, with a `return` there | 2 | 2, the same: `switchedOffDuringTheWait_incomingEndsAtItsTurn`, `switchedOffDuringTheWait_regularEndsAtItsTurn` | detected | 93 s |
| M-24 (session 3) | no waiting case in `setViewAttributes` | 2 | 2, the same: `manualBackupThatWaits_isShown_andStoppedFromTheScreen`, `row_whileABackupWaits_thenAtItsLogin_thenStopped` | detected | 64 s |
| M-25 (session 3) | a run that had to wait does not give the turn back | 19 | 19, the same: **W** (16), `limitOne_secondBeginsBeforeTheFirstHasStored_nothingPassedOver`, `overlap_secondBackupInsideTheFirst_noRowLost_atMostTwice_thirdRunUploadsNothing`, `smsBeforeTheWait_uploadedByTheSecondBackup` | detected | 154 s |
| M-6-a2 (session 3) | M-6 again, with the A2 forms of the tests | 3 | 3, the same as M-6 | detected | 74 s |
| M-13-a2 (session 3) | M-13 again, with the A2 forms of the tests | 2 | 2, the same as M-13 | detected | 85 s |

M-1 to M-22 ran `BackupsWaitTest` (30) and `WaitingBackupScreenTest` (2), M-1 also `LateVisibleSmsOverlapAndGuardsTest` (6); M-23 to M-25 and the two `a2` runs the same two classes, M-25 also the overlap class; M-F6 `SmsProviderFaultsTest` (17); the M-G `SmsRecordOverlapTest` (22). Evidence: `evidence/mutation-log.md`, `evidence/mutations/<id>.txt`.

**The injections that hang on purpose.** The test's own 10 s limits ended every one; the 60 s of `bounded` and the six minutes of the init script were never reached. Times are those of the test cases:

| Run | Test | Ended by | Time |
|-----|------|----------|------|
| M-6 | `turnIsGivenBack_afterACancelDuringAnUpload` | `awaitEnd()`, 10 s, "no result"; then 2 s in `close()`, which frees the turn. It is the first test of its JVM, so the JVM's start-up is in its time | 20.1 s |
| M-6 | `turnIsGivenBack_afterSuccess_nothing_retry_failure`; `cancelledInsideAnUpload_…` | the same | 12.3 s; 12.2 s |
| M-13 | `refusedLogin_theRunDoesNotWaitForItself_…` | `awaitEnd()`, 10 s; the cancel of the test's coroutine then gives the turn back | 10.2 s |
| M-13 | `refusedLogin_theSecondAttemptIsInsideTheTurn` | the gate's 10 s ("the run has not reached the gate"); then `close()` waits 10 s for the run's thread and 2 s for a rightful holder, and frees the turn | 22.3 s |
| M-12, M-15, M-17 | their five tests | `awaitEnd()`, 10 s | 10.1 to 10.4 s |

The split of a time between the limits is read from the fixture, not measured. The other tests of these runs passed, those that came later in the same JVM included, so the freed turn did not poison them.

## I6: End

| Item | Read | Plan |
|------|------|------|
| `u86 next` | 29 applied, restored, detected; `next=none: go to I6` | the same |
| End gate | `exit=0`, `refusal=none`, BUILD SUCCESSFUL in 2 min 24 s | `exit=0` |
| Totals | 106 files, **1049 tests, 0 failures, 0 errors, 2 skipped** | the same |
| `u86 check SUITE` on the end gate's own results | `ok  other classes=101 tests=972 failed=0 skipped=2`; `RESULT run=SUITE cases=77 failed=0 expected=0 matches`; `cases-exit=0` | the same |
| `u86 text … fixed`; hashes | `mismatches=0`, `text-exit=0`; `sha-exit=0` | the same |
| Tree | ten ` M`, four `??`; under `app/src/main` six changed files and `BackupTurn.kt` | the same |
| `build-end`, `ic2-end`, `commits-end` | nothing before any of them | nothing |
| `@Test` count, working tree | 1049 = `C0` + 32 | 1049 |
| `BackupTurn` in `app/src/main` | two lines: `service/BackupTurn.kt:35`, `service/BackupWorker.kt:154` | two lines |
| `Mutex()`; `WAITING_BACKUP` | one file; the five files the plan names | the same |
| `@Ignore` | 6 lines, 6 at `START` | equal |
| End APK (debug), SHA-256 | `3c17d145b250e673a64c4a840c8a368cb19104ca6c95009aed194aa186c0e2a2` | for section 9a |

**Coverage (lines).**

| | I0 | I6 | Reading |
|---|----|----|---------|
| `BackupTurn` | - | 0 of 9 missed | as planned |
| `BackupWorker` | 16 of 188 missed | 16 of 199 missed (`:262-264`, `:327-329`, `:402`, `:532`, `:534`, `:536-538`, `:540`, `:543`, `:546`, `:548`) | not more; none is in the code this story added or moved |
| `State`, `SmsSyncState` | 0, 0 | 0, 0 | as planned |
| `RestoreWorker` | 42 | 42 | as planned |
| package `service` | 1336/1505 | 1472/1641 | the change, and the test fixtures, which this package's count includes. Two of the new lines are the cancel collector's (`WorkManagerCancelCollector`, 8 of 10 to 10 of 10) |
| package `activity` | 198/1008 | 295/1016 | `StatusPreference` 45 to 130 covered; `MainViewModel` 52 to 61; its collector 6 to 9 |
| package `preferences` | 476/574 | **481/574** | **not one of the two figures the plan named then; since A2 it expects 481 or 476.** The five ruled lines are not the cause: `CredentialMigrationGate` has 24 covered and 6 missed both times. Four lines are `DataTypePreferences.getMostRecentSyncedDate()`; its only caller is the status row (`activity/StatusPreference.java:376`), which no test bound before. The fifth line is `Preferences.java:205`, which `autoBackupOn_regularScheduleNever_backsUp` reads (code review, section 6). More coverage, not a judged class: recorded, not acted on |

The "floor" printed in `I0-classes.txt` and `I6-classes.txt` is what the script would suggest for the ratio, not a setting. No floor and no build file changed.

Evidence: `evidence/I6-gate.txt`, `I6-junit-totals.txt`, `I6-jacoco-packages.txt`, `I6-classes.txt`, `I6-suite.txt`, `I6-final-checks.txt`.

## Session 3 (Amendment A2)

Tests, fixtures and tools only; no production line changed. Reason: the code review's one "Should" (S-1). A turn that was not given back on one early way out passed every test, because the bench freed it silently.

**Start checks (step 1).** HEAD `e4200ee4`; `resume-ok applied=29 restored=29`; `u86 text … a1`: `RESULT mode=a1 mismatches=0`, `text-exit=0`; `applied=29 restored=29 detected=29`, `next=M-23`; ten ` M`, four `??`; nothing before `commits-end`; no daemon running.

| File | Blob in sessions 1 and 2 | Blob now | What changed |
|------|--------------------------|----------|--------------|
| `app/src/test/java/com/zegoggles/smssync/service/BackupTurnFixtures.kt` | `d3217d99…` | `b46ffae4…` | `TurnBench.close()` throws when it had to take the turn away |
| `app/src/test/java/com/zegoggles/smssync/service/BackupsWaitTest.kt` | `97603d06…` | `f1c0d1a6…` | a rule closes the bench: it fails a passed test, and keeps a failed one's own failure; the two `switchedOffDuringTheWait_…EndsAtItsTurn` end with one more backup that must be served; `runAlone` cancels a run that still waits |
| `app/src/test/java/com/zegoggles/smssync/activity/WaitingBackupScreenTest.kt` | `23b5cf27…` | `9e1f9900…` | the icon and the moving bar during the wait |
| `evidence/tools/u086.py` | `befcf07b…` | `68df69fc…` | `renew`, the mode `a1`, M-23 to M-25, the re-runs |
| `evidence/tools/u086_inject.sh` | `1814249b…` | `ea8b9739…` | the arguments `a2` and `a2r2` |

`syntax-exit=0`; `evidence/tools/u086_limit.init.gradle` unchanged (`d4f56984…`). `u86 renew`: three `ok`; `u86 text … fixed`: `mismatches=0`; `sha-exit=0` on the ten pristine files (step 2).

**The whole suite on the unchanged production code (step 3).** 2 min 3 s, `exit=0`, `refusal=none`; `ok  other classes=101 tests=972 failed=0 skipped=2`, `RESULT run=SUITE cases=77 failed=0 expected=0 matches`, `judged: OK (Gradle exit=0)`; `files=106 tests=1049 failures=0 errors=0 skipped=2`. No test failed with the bench's message (D21 did not fire). The end gate's coverage report says the same another way: the two lines that take the turn away (`BackupTurnFixtures.kt:227-228`) were not executed.

**The five injection runs (step 4),** further rows of the table of I5. All `detected`, no repeat, `refusal=none` after each, restored and `mismatches=0` before the next; afterwards `applied=34 restored=34 detected=34 survived=0 not-conclusive=0 no-verdict=0`, `next=none: go to the end gate`.

| Run | The messages | The bench's complaint |
|-----|--------------|-----------------------|
| M-23 | both tests: "end of a backup after one that ended at its turn", expected success, "no result" | not in the results: the rule dropped it |
| M-24 | both tests: "icon and moving bar while the backup waits", expected `[SYNCING, true]`, was `[IDLE, true]` | none; the turn was free |
| M-25 | **8 tests:** a later run got no turn, "no result": the two `…EndsAtItsTurn`, `limitOne_…`, `waitingBackups_workInOrderOfArrival`, `manualWhoseWaitIsNotStoredYet_…`, `switchedOffDuringTheWait_broadcastAndManualBackUp`, `waitAtAttemptsFourAndTen_…`, the overlap test | **the only failure of 11 tests:** "the turn was still taken after the test: a run has not given it back". In the overlap test, which closes the bench with `use`, it stands below the test's own failure as `Suppressed`; in the other seven it was dropped |
| M-6-a2 | the three messages of M-6 in session 2; the evidence files are equal | not in the results |
| M-13-a2 | the two messages of M-13 in session 2 ("fixture: the run has not reached the gate"; "end of a backup with a refused login", "no result"); the evidence files are equal | not in the results |

So a failed test keeps its own failure on the real JUnit and Robolectric, both with the rule and with `use`.

**Bounds.** Only the tests' own 10 s limits and the bench's 2 s fired, in the injection runs, as planned: M-23 12.2 and 12.3 s; M-25 12.2 to 12.5 s for each of the 8 and 2.2 to 2.6 s for each of the 11; M-6-a2 18.3, 12.2 and 12.2 s; M-13-a2 22.3 and 10.1 s. The 60 s of `bounded` and the six minutes of the init script were not reached.

**The end gate (step 5).** `exit=0`, `refusal=none`, BUILD SUCCESSFUL in 1 min 54 s; 106 files, **1049 tests, 0 failures, 0 errors, 2 skipped**; `u86 check SUITE` on its own results: `RESULT run=SUITE cases=77 failed=0 expected=0 matches`, `cases-exit=0`.

| Coverage (lines) | I6 | I7 | Expected in A2 |
|------------------|----|----|----------------|
| `BackupTurn`, `State`, `SmsSyncState` missed | 0, 0, 0 | 0, 0, 0 | 0 |
| `BackupWorker`; `RestoreWorker` missed | 16; 42 | 16; 42 | 16; 42 |
| package `preferences` | 481/574 | 481/574 | 481, or 476 |
| package `activity` | 295/1016 | 295/1016 | not below I6 but for the flicker |
| package `service` | 1472/1641 | 1474/1645 | no figure: the count includes the fixtures, which have four more lines; the two missed ones are those that take the turn away |

**Final checks.** `mismatches=0`, `text-exit=0`, `sha-exit=0`; `applied=34 restored=34`; ten ` M`, four `??`; nothing before `build-end`, `ic2-end` and `commits-end`; 1049 `@Test`; `BackupTurn` in two lines of `app/src/main`. The end APK is still the one of I6: production is unchanged.

**On A2 (nothing was changed for it):** its estimate for M-25 counts 10 s for each of the 8; each takes 12 s, because the bench's 2 s come on top.

**Deviation:** the injections were again called through a small script in the work folder, as in session 2. It calls the plan's script unchanged, copies the result files to the work folder and prints; it writes nothing to the repository.

Evidence: `evidence/I7-start.txt`, `I7-suite.txt`, `I7-gate.txt`, `I7-end-suite.txt`, `I7-junit-totals.txt`, `I7-jacoco-packages.txt`, `I7-classes.txt`, `I7-final-checks.txt`; `evidence/mutations/M-23.txt`, `M-24.txt`, `M-25.txt`, `M-6-a2.txt`, `M-13-a2.txt`.

## Files

All written by the plan's tool, each with the plan's end blob (`git hash-object`). Three test files have their A2 blobs here; the A1 blobs are in "Session 3 (Amendment A2)".

| File | Part | New? | Blob |
|------|------|------|------|
| `app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsOverlapAndGuardsTest.kt` | 0 | changed | `1ccf5ed053ad423137c37b0ec79db1b85028e417` |
| `app/src/test/java/com/zegoggles/smssync/service/SmsProviderFaultsTest.kt` | 0 | changed | `279b0258ca455247bfe0f142a60abb6d34aa7749` |
| `app/src/test/java/com/zegoggles/smssync/service/SmsRecordOverlapTest.kt` | 0 | changed | `0441b8f47735d0323819d5504be2720f80e2e7dc` |
| `app/src/test/java/com/zegoggles/smssync/service/BackupTurnFixtures.kt` | 0 | new | `b46ffae48715df1666ee3fa08cd7a73bafe5aa18` |
| `app/src/test/java/com/zegoggles/smssync/service/BackupsWaitTest.kt` | 0 | new | `f1c0d1a6ab2476a8d0b3b3e675c404b525f48ea8` |
| `app/src/test/java/com/zegoggles/smssync/activity/WaitingBackupScreenTest.kt` | 0 | new | `9e1f99000ecbdbdae18ee3b42af4bb1b4c8ba30c` |
| `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` | 1 | changed | `d01ac664b88b0eee86022141b7987d602d714a28` |
| `app/src/main/java/com/zegoggles/smssync/service/BackupTurn.kt` | 1 | new | `0e892529f97c43bb685e2ce7cbae4dd2377151d4` |
| `app/src/main/java/com/zegoggles/smssync/service/state/SmsSyncState.java` | 2 | changed | `cdcfc087b4eb1311e1e58633e50da096ff63ea08` |
| `app/src/main/java/com/zegoggles/smssync/service/state/State.java` | 2 | changed | `cd0668da3d335d32b9b221999165bf310540f836` |
| `app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt` | 2 | changed | `73d7ecba4fe976b250bdef001080525dc40fabd9` |
| `app/src/main/java/com/zegoggles/smssync/activity/StatusPreference.java` | 2 | changed | `c3e0693c7f9bd8bc6450eb89ca8763f6efe91850` |
| `app/src/main/res/values/strings.xml` | 2 | changed | `a480bb22d8613ac328d5b4e75b36e02ae243d752` |
| `README.md` | 2 | changed | `8e1e2e1c3693995b63ba24781968c667c9a51917` |

**Integration path:** WorkManager (all entry points: the scheduler, the receivers, the screen) → `BackupWorker.doWork()` → `BackupTurn.take` (`service/BackupWorker.kt:154`, the only use) → `backUpAtItsTurn` → `backUp` → `executeBackup`; `SKIP` → `backUp` directly. The waiting state: `announceWait` → WorkManager's progress → `MainViewModel.mapBackupProgressState` (`activity/MainViewModel.kt:272`) → `SyncStateRepository` → `StatusPreference` (`:242`, `:404`, `:437`). No signature with callers outside the file changed.

## The 32 New Tests

| Test | Criterion | Label |
|------|-----------|-------|
| `regularBusy_incomingWaits`, `incomingBusy_broadcastWaits`, `regularBusy_manualWaits` | AC-1; the last also AC-8 (b) | red |
| `smsBeforeTheWait_uploadedByTheSecondBackup` | AC-2 (a) | guard |
| `smsDuringTheWait_uploadedByTheWaitingBackup` | AC-2 (a), to the letter | red |
| `limitOne_secondBeginsBeforeTheFirstHasStored_nothingPassedOver` | AC-2 (b), T1 | red |
| `waitingBackups_workInOrderOfArrival` | AC-3 | red |
| `manualWhoseWaitIsNotStoredYet_keepsItsPlace` | P-5 | red |
| `turnIsGivenBack_afterSuccess_nothing_retry_failure` | AC-4 (a) to (d) | guard |
| `turnIsGivenBack_afterACancelDuringAnUpload` | AC-4 (e) | guard |
| `refusedLogin_theRunDoesNotWaitForItself_andGivesTheTurnBack` | AC-4 (f) | guard |
| `refusedLogin_theSecondAttemptIsInsideTheTurn` | the Terms ("the second fetch and upload … included"), Rule 9 (depth check, S-1) | red |
| `waitingBackup_cancelled_endsAtOnce_theNextOneIsServed` | AC-5 (a) | red |
| `waitingBackup_cancelledAsItsTurnComes_theNextOneIsServed` | AC-5 (a), P-1 | red |
| `cancelledInsideAnUpload_theReplacementWaitsUntilItHasReturned` | AC-5 (b) | red |
| `switchedOffDuringTheWait_incomingEndsAtItsTurn`, `…regularEndsAtItsTurn` | AC-6 | red |
| `switchedOffAndOnAgainDuringTheWait_theRunWorks` | AC-6, Rule 4b: "if auto backup is off *then*" | red |
| `switchedOffDuringTheWait_broadcastAndManualBackUp` | AC-6; also the limit, which is set during the wait and must be read at the turn | red |
| `autoBackupOff_startBesideABusyBackup_endsWithoutWaiting` | AC-6, last sentence | guard |
| `autoBackupOn_incomingScheduleNever_backsUp`, `…regularScheduleNever…` | handed over by U-083 (QA, Q-1) | guard |
| `waitAtAttemptsFourAndTen_eachRunReturnsItsOwnResult` | AC-7 ("attempt 4 or later") | red |
| `manualThatWaits_foregroundOnce_waitPublished_replacedBeforeTheLogin` | AC-8 (a), (b), (d) | red |
| `manualThatDoesNotWait_neverPublishesTheWait` | AC-8 (d) | guard |
| `manualStartedAgain_replacesAnOldWaitingState` | AC-8 (d), L9 | red |
| `restoreBesideABusyBackup_ends`, `backupBesideAHeldRestore_ends`, `skipBesideABusyBackup_ends`, `backupBesideAHeldSkip_ends` | AC-9, its four clauses | guard |
| `row_whileABackupWaits_thenAtItsLogin_thenStopped` | AC-8 (b), (c), the row | red |
| `manualBackupThatWaits_isShown_andStoppedFromTheScreen` | AC-8 (b), (c), the whole way | red |

## What Is Shown, and by What

A test stops at its first failed assertion, so a red test proves only the assertion it stopped at. This is the answer to what I1 left open. "Never seen failing" means: it held in every run that reached it, and no run has shown that it can fail.

**Seen failing beyond the first assertion ("waits").** In the 16 tests of W, `arriveAndWait` asserts first "waits" (I1, M-1, M-3, M-4, M-5) and then "provider queries before its turn" (M-2, 15 of the 16).

| Red test | Later assertion seen failing, by | Never seen failing |
|----------|----------------------------------|--------------------|
| the three of AC-1 | states published while it waits (M-11; the manual one also M-10) | both ends; **"uploads of both"**; one transport at its turn; 0 items reported |
| `smsDuringTheWait_…` | none | uploads of each run (its guard `smsBeforeTheWait_…` fails on the same point under M-4) |
| `limitOne_…` | uploads of three backups (I1, M-1 to M-4); end of the second (M-5) | - |
| `waitingBackups_workInOrderOfArrival` | order of work (M-14) | the ends |
| `manualWhoseWaitIsNotStoredYet_…` | end of the manual backup (M-17) | the order of work in this test |
| `refusedLogin_theSecondAttemptIsInsideTheTurn` | the gate is not reached (M-13); M-2 shows "waits" failing for the second attempt alone | two logins; uploads of both |
| the two `waitingBackup_cancelled…` | one line `run cancelled` (M-7) | no query after the cancel; **the next one waits on and is served**; no "unrecoverable error" line |
| `cancelledInsideAnUpload_…` | end of the replacement (M-6) | **uploads of the two runs** |
| `switchedOffDuringTheWait_incoming…`, `…regular…` | queries at its turn (M-8); a backup afterwards is served (M-23) | watermark, record, marker; no transport; exactly one line |
| `switchedOffAndOnAgain…` | uploads (M-22) | no line |
| `switchedOffDuringTheWait_broadcastAndManualBackUp` | uploads, one by each (M-9, M-14) | no line |
| `waitAtAttemptsFourAndTen_…` | **none** | **the two runs' own results and the upload at attempt 10** |
| `manualThatWaits_…` | what it did before its turn (M-10, M-11) | **what it did in all: `CALC` before the login after a wait** (for a second start it is seen: M-16) |
| `manualStartedAgain_…` | its one assertion on the states (I1, M-1, M-2, M-11, M-16) | - |
| `row_whileABackupWaits_…` | the row during the wait (M-20); counts as running (M-21); the icon (M-24); the bar never seen failing; the colour not asserted | the row at the login, after the button and after the cancel; the event |
| `manualBackupThatWaits_…` | the row (M-20); state after the button (M-21); `run cancelled` (M-7); no transport (M-2); the icon (M-24); the bar never seen failing; the colour not asserted | headline; the one event; end of the busy backup |
| `overlap_secondBackupInsideTheFirst_…` (rewritten) | none; it stops at its first place (I1, M-1) | **its second place, "once" for every row, the watermark, the empty third run** |

**Guards.** All 12 were seen failing, each at one assertion: `smsBeforeTheWait_…` (M-4, M-5), the two `turnIsGivenBack_…` (M-6), `refusedLogin_theRunDoesNotWait…` (M-13), `manualThatDoesNotWait_…` (M-11), the four of AC-9 (M-12, M-15), `autoBackupOff_startBeside…` (M-18), the two `…ScheduleNever…` (M-19). What stays a guard inside them: in AC-4 the turn after success, after nothing to back up and after a retry; in `autoBackupOff_startBeside…` the `REGULAR` half, because M-18 stops the test at `INCOMING`; in `skipBeside…` the watermark, the record and "no transport calls".

So every one of the 32 tests, and the rewritten overlap test, fails under at least one injection (AC-11). The three other rewritten places detect what they did before (M-F6 and the six M-G). The bold entries above are the ones the reviews should read rather than take from a red run.

Since session 3 every test that uses the bench also asserts that no run has kept the turn; seen failing alone in 11 tests by M-25.

The table above is the state of session 2 but for the entries that name M-23 or M-24. M-25 also showed these ends failing ("no result") for the first time: the `REGULAR` one in `waitingBackups_workInOrderOfArrival`, the `INCOMING` one in `manualWhoseWaitIsNotStoredYet_…`, the third backup's in `limitOne_…`, the `MANUAL` one in `switchedOffDuringTheWait_broadcastAndManualBackUp`, that of the run at attempt 10 in `waitAtAttemptsFourAndTen_…`, and the third backup's at the first place of the overlap test. The overlap test's second place is still not reached by any failing run.

## Runtime Claims

Twelve claims, each with a probe; no escape-hatch entry. Every probe was seen failing in at least one part; which part, and what only held, is in the section above. Raw output stands in `evidence/` under the name of the run.

- **C1. Claim:** While one backup is held inside an upload, a second one of another type makes no provider query, creates no transport and makes no transport call; when the first has returned it runs and ends with its own result, and the SMS both could have chosen is uploaded once (three pairs of types)
  **Class:** concurrency/races
  **Probe design:** The busy backup stands on a thread of its own at a gate inside its upload; the other one is started undispatched in the test's coroutine, so when the call returns it has ended or is suspended; "waits" needs the worker's own waiting line. It can fail: at the start commit the second one has ended; so under M-1 and M-3; under M-2 it has queried.
  **Probe command + raw output:** `tests I1-red`:
  `FAIL com.zegoggles.smssync.service.BackupsWaitTest#regularBusy_incomingWaits [com.google.common.truth.Platform$ComparisonFailureWithFacts] com.google.common.truth.Platform$ComparisonFailureWithFacts: a INCOMING backup beside a busy one / expected: waits / but was : has ended: success`
  `FAIL com.zegoggles.smssync.service.BackupsWaitTest#incomingBusy_broadcastWaits [com.google.common.truth.Platform$ComparisonFailureWithFacts] com.google.common.truth.Platform$ComparisonFailureWithFacts: a BROADCAST_INTENT backup beside a busy one / expected: waits / but was : has ended: success`
  `FAIL com.zegoggles.smssync.service.BackupsWaitTest#regularBusy_manualWaits [com.google.common.truth.Platform$ComparisonFailureWithFacts] com.google.common.truth.Platform$ComparisonFailureWithFacts: a MANUAL backup beside a busy one / expected: waits / but was : has ended: success`
  `tests I3-suite`: `RESULT run=SUITE cases=77 failed=0 expected=0 matches`
  `u086_inject.sh M-1`: `RESULT run=M-1 cases=38 failed=20 expected=20 matches`; of this claim's tests:
  `FAIL regularBusy_incomingWaits: a INCOMING backup beside a busy one / expected: waits / but was : has ended: success`
  `FAIL incomingBusy_broadcastWaits: a BROADCAST_INTENT backup beside a busy one / expected: waits / but was : has ended: success`
  `FAIL regularBusy_manualWaits: a MANUAL backup beside a busy one / expected: waits / but was : has ended: success`
  `u086_inject.sh M-2`: `RESULT run=M-2 cases=32 failed=19 expected=19 matches`; of this claim's tests:
  `FAIL regularBusy_incomingWaits: provider queries before its turn / expected: 0 / but was : 1`
  `FAIL incomingBusy_broadcastWaits: provider queries before its turn / expected: 0 / but was : 1`
  `FAIL regularBusy_manualWaits: provider queries before its turn / expected: 0 / but was : 1`
  `u086_inject.sh M-3`: `RESULT run=M-3 cases=32 failed=18 expected=18 matches`; of this claim's tests:
  `FAIL regularBusy_incomingWaits: a INCOMING backup beside a busy one / expected: waits / but was : has ended: success`
  `FAIL incomingBusy_broadcastWaits: a BROADCAST_INTENT backup beside a busy one / expected: waits / but was : has ended: success`
  `FAIL regularBusy_manualWaits: a MANUAL backup beside a busy one / expected: waits / but was : has ended: success`
  **Limits:** three pairs of types, one point of holding.
- **C2. Claim:** The waiting backup finds what arrived before and during its wait; in case T1 with a limit of 1 no SMS is passed over
  **Class:** concurrency/races
  **Probe design:** The busy backup stands on a thread of its own at a gate inside its upload; the other one is started undispatched in the test's coroutine, so when the call returns it has ended or is suspended; "waits" needs the worker's own waiting line. The new SMS is added before or during the wait; in T1 the first run is released at the second one's window query, or by the test when the second one waits. It can fail: at the start commit the second and the third do; the first is a guard and must fail under M-4.
  **Probe command + raw output:** `tests I1-red`:
  `FAIL com.zegoggles.smssync.service.BackupsWaitTest#smsDuringTheWait_uploadedByTheWaitingBackup [com.google.common.truth.Platform$ComparisonFailureWithFacts] com.google.common.truth.Platform$ComparisonFailureWithFacts: a INCOMING backup beside a busy one / expected: waits / but was : has ended: success`
  `FAIL com.zegoggles.smssync.service.BackupsWaitTest#limitOne_secondBeginsBeforeTheFirstHasStored_nothingPassedOver [com.google.common.truth.AssertionErrorWithFacts] com.google.common.truth.AssertionErrorWithFacts: uploads of three backups / missing (1): 3 / --- / expected   : [2, 3, 4] / but was    : [2, 4]`
  Passed at I1 (guard): `smsBeforeTheWait_uploadedByTheSecondBackup`.
  `tests I3-suite`: `RESULT run=SUITE cases=77 failed=0 expected=0 matches`
  `u086_inject.sh M-4`: `RESULT run=M-4 cases=32 failed=19 expected=19 matches`; of this claim's tests:
  `FAIL smsBeforeTheWait_uploadedByTheSecondBackup: uploads of the second backup / expected to contain: 2 / but was            : []`
  `FAIL smsDuringTheWait_uploadedByTheWaitingBackup: a INCOMING backup beside a busy one / expected: waits / but was : has ended: success`
  `FAIL limitOne_secondBeginsBeforeTheFirstHasStored_nothingPassedOver: uploads of three backups / missing (1): 4 / --- / expected   : [2, 3, 4] / but was    : [2, 3]`
  **Limits:** one late SMS each; T1 is one order.
- **C3. Claim:** Three waiting backups work one after the other in order of arrival; a manual one whose waiting state WorkManager has not stored yet keeps its place
  **Class:** concurrency/races
  **Probe design:** The busy backup stands on a thread of its own at a gate inside its upload; the other one is started undispatched in the test's coroutine, so when the call returns it has ended or is suspended; "waits" needs the worker's own waiting line. Several runs arrive one after the other; a shared diary holds who begins and ends when. In the second test the answer to the published waiting state never comes. It can fail: at the start commit nothing waits; the order itself must break under M-14 and M-17.
  **Probe command + raw output:** `tests I1-red`:
  `FAIL com.zegoggles.smssync.service.BackupsWaitTest#waitingBackups_workInOrderOfArrival [com.google.common.truth.Platform$ComparisonFailureWithFacts] com.google.common.truth.Platform$ComparisonFailureWithFacts: a INCOMING backup beside a busy one / expected: waits / but was : has ended: success`
  `FAIL com.zegoggles.smssync.service.BackupsWaitTest#manualWhoseWaitIsNotStoredYet_keepsItsPlace [com.google.common.truth.Platform$ComparisonFailureWithFacts] com.google.common.truth.Platform$ComparisonFailureWithFacts: a MANUAL backup beside a busy one / expected: waits / but was : has ended: success`
  `tests I3-suite`: `RESULT run=SUITE cases=77 failed=0 expected=0 matches`
  `u086_inject.sh M-14`: `RESULT run=M-14 cases=32 failed=2 expected=2 matches`; of this claim's tests:
  `FAIL waitingBackups_workInOrderOfArrival: order of work / contents match, but order was wrong / expected: [INCOMING begins, INCOMING ends, REGULAR begins, REGULAR ends, MANUAL begins, MANUAL ends] / but was : [MANUAL begins, MANUAL ends, INCOMING begins, INCOMING ends, REGULAR begins, REGULAR ends]`
  `u086_inject.sh M-17`: `RESULT run=M-17 cases=32 failed=1 expected=1 matches`; of this claim's tests:
  `FAIL manualWhoseWaitIsNotStoredYet_keepsItsPlace: end of the MANUAL backup / expected: success / but was : no result`
  **Limits:** two forced orders.
- **C4. Claim:** After a run that ended with success, with nothing to back up, with a retry, with a failure after an unexpected exception, or cancelled during an upload, the next backup works
  **Class:** concurrency/races
  **Probe design:** Runs one after the other over the worker's own ways out: success, nothing to back up, a refused login stage, an exception from the upload, a cancel between two uploads. Each following run must end within 10 s. Guards: they pass at the start commit; they must fail under M-6.
  **Probe command + raw output:** `tests I1-red`.
  Passed at I1 (guard): `turnIsGivenBack_afterSuccess_nothing_retry_failure`, `turnIsGivenBack_afterACancelDuringAnUpload`.
  `tests I3-suite`: `RESULT run=SUITE cases=77 failed=0 expected=0 matches`
  `u086_inject.sh M-6`: `RESULT run=M-6 cases=32 failed=3 expected=3 matches`; of this claim's tests:
  `FAIL turnIsGivenBack_afterSuccess_nothing_retry_failure: end of a backup after an unexpected exception / expected: success / but was : no result`
  `FAIL turnIsGivenBack_afterACancelDuringAnUpload: end of a backup after a cancelled one / expected: success / but was : no result`
  `u086_inject.sh M-25`: `RESULT run=M-25 cases=38 failed=19 expected=19 matches` (session 3; another set of tests: a run that *waited* and then returned normally keeps the turn)
  `u086_inject.sh M-6 a2` (session 3): `RESULT run=M-6 cases=32 failed=3 expected=3 matches`, the same three messages as M-6
  **Limits:** one run of each kind; the ways out by a normal return (success, nothing to back up, retry) are guards in these two tests, no injection makes them fail. For a run that waited, M-25 shows the normal return failing.
- **C5. Claim:** A run whose login is refused with status 400 fetches and uploads again without waiting for itself, and the next backup works; while it is held in that second upload, another backup waits
  **Class:** concurrency/races
  **Probe design:** The first login is refused with status 400, the token refresh is a stand-in, the run fetches and uploads again; in the second test it is held in that second upload while another backup arrives. It can fail: at the start commit the second test does; the first is a guard and must fail under M-13.
  **Probe command + raw output:** `tests I1-red`:
  `FAIL com.zegoggles.smssync.service.BackupsWaitTest#refusedLogin_theSecondAttemptIsInsideTheTurn [com.google.common.truth.Platform$ComparisonFailureWithFacts] com.google.common.truth.Platform$ComparisonFailureWithFacts: a INCOMING backup beside a busy one / expected: waits / but was : has ended: success`
  Passed at I1 (guard): `refusedLogin_theRunDoesNotWaitForItself_andGivesTheTurnBack`.
  `tests I3-suite`: `RESULT run=SUITE cases=77 failed=0 expected=0 matches`
  `u086_inject.sh M-13`: `RESULT run=M-13 cases=32 failed=2 expected=2 matches`; of this claim's tests:
  `FAIL refusedLogin_theRunDoesNotWaitForItself_andGivesTheTurnBack: end of a backup with a refused login / expected: success / but was : no result`
  `FAIL refusedLogin_theSecondAttemptIsInsideTheTurn: fixture: the run has not reached the gate`
  `u086_inject.sh M-2`: `RESULT run=M-2 cases=32 failed=19 expected=19 matches`; of this claim's tests:
  `FAIL refusedLogin_theSecondAttemptIsInsideTheTurn: a INCOMING backup beside a busy one / expected: waits / but was : has ended: success`
  **Limits:** one run each; the token refresh is a stand-in.
- **C6. Claim:** A waiting backup that is cancelled ends as a cancellation while the busy one is still held, having read nothing (no provider query after the cancel either), with one line `run cancelled`; the next one waits on and is served. The same if it is cancelled when it has been given the turn and has not gone on yet
  **Class:** concurrency/races
  **Probe design:** The busy backup stands on a thread of its own at a gate inside its upload; the other one is started undispatched in the test's coroutine, so when the call returns it has ended or is suspended; "waits" needs the worker's own waiting line. The job of the waiting run is cancelled while the busy one is held, or after it was served and before it went on (the test's coroutine has not suspended since). It can fail: at the start commit nothing waits.
  **Probe command + raw output:** `tests I1-red`:
  `FAIL com.zegoggles.smssync.service.BackupsWaitTest#waitingBackup_cancelled_endsAtOnce_theNextOneIsServed [com.google.common.truth.Platform$ComparisonFailureWithFacts] com.google.common.truth.Platform$ComparisonFailureWithFacts: a INCOMING backup beside a busy one / expected: waits / but was : has ended: success`
  `FAIL com.zegoggles.smssync.service.BackupsWaitTest#waitingBackup_cancelledAsItsTurnComes_theNextOneIsServed [com.google.common.truth.Platform$ComparisonFailureWithFacts] com.google.common.truth.Platform$ComparisonFailureWithFacts: a INCOMING backup beside a busy one / expected: waits / but was : has ended: success`
  `tests I3-suite`: `RESULT run=SUITE cases=77 failed=0 expected=0 matches`
  `u086_inject.sh M-1`: `RESULT run=M-1 cases=38 failed=20 expected=20 matches`; of this claim's tests:
  `FAIL waitingBackup_cancelled_endsAtOnce_theNextOneIsServed: a INCOMING backup beside a busy one / expected: waits / but was : has ended: success`
  `FAIL waitingBackup_cancelledAsItsTurnComes_theNextOneIsServed: a INCOMING backup beside a busy one / expected: waits / but was : has ended: success`
  `u086_inject.sh M-7`: `RESULT run=M-7 cases=32 failed=3 expected=3 matches`; of this claim's tests:
  `FAIL waitingBackup_cancelled_endsAtOnce_theNextOneIsServed: "run cancelled" lines / value of    : iterable.size() / expected    : 1 / but was     : 0 / iterable was: []`
  `FAIL waitingBackup_cancelledAsItsTurnComes_theNextOneIsServed: "run cancelled" lines / value of    : iterable.size() / expected    : 1 / but was     : 0 / iterable was: []`
  **Limits:** the job is cancelled by the test, not by WorkManager.
- **C7. Claim:** A backup that is cancelled inside a blocked upload keeps the turn until it has returned; its replacement then uploads what is left, not the SMS that was in flight
  **Class:** concurrency/races
  **Probe design:** The busy backup stands on a thread of its own at a gate inside its upload; the other one is started undispatched in the test's coroutine, so when the call returns it has ended or is suspended; "waits" needs the worker's own waiting line. Here the busy run is cancelled while its call blocks, and its replacement arrives. It can fail: at the start commit the replacement has ended beside it.
  **Probe command + raw output:** `tests I1-red`:
  `FAIL com.zegoggles.smssync.service.BackupsWaitTest#cancelledInsideAnUpload_theReplacementWaitsUntilItHasReturned [com.google.common.truth.Platform$ComparisonFailureWithFacts] com.google.common.truth.Platform$ComparisonFailureWithFacts: a INCOMING backup beside a busy one / expected: waits / but was : has ended: success`
  `tests I3-suite`: `RESULT run=SUITE cases=77 failed=0 expected=0 matches`
  `u086_inject.sh M-1`: `RESULT run=M-1 cases=38 failed=20 expected=20 matches`; of this claim's tests:
  `FAIL cancelledInsideAnUpload_theReplacementWaitsUntilItHasReturned: a INCOMING backup beside a busy one / expected: waits / but was : has ended: success`
  `u086_inject.sh M-6`: `RESULT run=M-6 cases=32 failed=3 expected=3 matches`; of this claim's tests:
  `FAIL cancelledInsideAnUpload_theReplacementWaitsUntilItHasReturned: end of the replacement / expected: success / but was : no result`
  **Limits:** the job is cancelled by the test, not by WorkManager.
- **C8. Claim:** If auto backup is switched off during the wait, an `INCOMING` or `REGULAR` run ends at its turn with success and one line, having read and changed nothing, and the next backup is served; `BROADCAST_INTENT` and `MANUAL` back up. If it is on again when the turn comes, the run backs up. An automatic run that starts while it is off ends without waiting
  **Class:** concurrency/races
  **Probe design:** The busy backup stands on a thread of its own at a gate inside its upload; the other one is started undispatched in the test's coroutine, so when the call returns it has ended or is suspended; "waits" needs the worker's own waiting line. The stored setting is changed during the wait, or before the start. It can fail: at the start commit nothing waits (the last test is a guard and must fail under M-18).
  **Probe command + raw output:** `tests I1-red`:
  `FAIL com.zegoggles.smssync.service.BackupsWaitTest#switchedOffDuringTheWait_incomingEndsAtItsTurn [com.google.common.truth.Platform$ComparisonFailureWithFacts] com.google.common.truth.Platform$ComparisonFailureWithFacts: a INCOMING backup beside a busy one / expected: waits / but was : has ended: success`
  `FAIL com.zegoggles.smssync.service.BackupsWaitTest#switchedOffDuringTheWait_regularEndsAtItsTurn [com.google.common.truth.Platform$ComparisonFailureWithFacts] com.google.common.truth.Platform$ComparisonFailureWithFacts: a REGULAR backup beside a busy one / expected: waits / but was : has ended: success`
  `FAIL com.zegoggles.smssync.service.BackupsWaitTest#switchedOffAndOnAgainDuringTheWait_theRunWorks [com.google.common.truth.Platform$ComparisonFailureWithFacts] com.google.common.truth.Platform$ComparisonFailureWithFacts: a INCOMING backup beside a busy one / expected: waits / but was : has ended: success`
  `FAIL com.zegoggles.smssync.service.BackupsWaitTest#switchedOffDuringTheWait_broadcastAndManualBackUp [com.google.common.truth.Platform$ComparisonFailureWithFacts] com.google.common.truth.Platform$ComparisonFailureWithFacts: a BROADCAST_INTENT backup beside a busy one / expected: waits / but was : has ended: success`
  Passed at I1 (guard): `autoBackupOff_startBesideABusyBackup_endsWithoutWaiting`.
  `tests I3-suite`: `RESULT run=SUITE cases=77 failed=0 expected=0 matches`
  `u086_inject.sh M-8`: `RESULT run=M-8 cases=32 failed=2 expected=2 matches`; of this claim's tests:
  `FAIL switchedOffDuringTheWait_incomingEndsAtItsTurn: provider queries at its turn / expected: 0 / but was : 2`
  `FAIL switchedOffDuringTheWait_regularEndsAtItsTurn: provider queries at its turn / expected: 0 / but was : 2`
  `u086_inject.sh M-9`: `RESULT run=M-9 cases=32 failed=1 expected=1 matches`; of this claim's tests:
  `FAIL switchedOffDuringTheWait_broadcastAndManualBackUp: uploads, one by each / missing (2)   : [2], [3] / unexpected (2): [] [2 copies] / --- / expected      : [[2], [3]] / but was       : [[], []]`
  `u086_inject.sh M-18`: `RESULT run=M-18 cases=32 failed=1 expected=1 matches`; of this claim's tests:
  `FAIL autoBackupOff_startBesideABusyBackup_endsWithoutWaiting: a INCOMING backup that starts with auto backup off / expected: has ended: success / but was : waits`
  `u086_inject.sh M-22`: `RESULT run=M-22 cases=32 failed=1 expected=1 matches`; of this claim's tests:
  `FAIL switchedOffAndOnAgainDuringTheWait_theRunWorks: uploads with auto backup on again / missing (1): 2 / --- / expected   : [2] / but was    : []`
  `u086_inject.sh M-23`: `RESULT run=M-23 cases=32 failed=2 expected=2 matches`; of this claim's tests (session 3):
  `FAIL switchedOffDuringTheWait_incomingEndsAtItsTurn: end of a backup after one that ended at its turn / expected: success / but was : no result`
  `FAIL switchedOffDuringTheWait_regularEndsAtItsTurn: end of a backup after one that ended at its turn / expected: success / but was : no result`
  **Limits:** the setting is changed during the wait, once, or off and on.
- **C9. Claim:** Two runs that wait at attempts 4 and 10 return their own results: one gives up after its own failed login, the other backs up
  **Class:** concurrency/races
  **Probe design:** The busy backup stands on a thread of its own at a gate inside its upload; the other one is started undispatched in the test's coroutine, so when the call returns it has ended or is suspended; "waits" needs the worker's own waiting line. Two runs at attempts 4 and 10 wait; the first then fails at its own login. It can fail: at the start commit the first has ended.
  **Probe command + raw output:** `tests I1-red`:
  `FAIL com.zegoggles.smssync.service.BackupsWaitTest#waitAtAttemptsFourAndTen_eachRunReturnsItsOwnResult [com.google.common.truth.Platform$ComparisonFailureWithFacts] com.google.common.truth.Platform$ComparisonFailureWithFacts: a BROADCAST_INTENT backup beside a busy one / expected: waits / but was : has ended: failure(backoff_cap_exceeded)`
  `tests I3-suite`: `RESULT run=SUITE cases=77 failed=0 expected=0 matches`
  `u086_inject.sh M-5`: `RESULT run=M-5 cases=32 failed=19 expected=19 matches`; of this claim's tests:
  `FAIL waitAtAttemptsFourAndTen_eachRunReturnsItsOwnResult: a BROADCAST_INTENT backup beside a busy one / expected: waits / but was : has ended: retry`
  **Limits:** attempts 4 and 10.
- **C10. Claim:** A manual backup asks for the foreground once, before it waits; publishes the waiting state only when it waits; and replaces it before its login, also an old one at a second start
  **Class:** other: what the screen is told
  **Probe design:** One list holds, in order, the foreground request, each published state, the transport's creation and the login of a manual run that waits, of one that does not, and of a second start. It can fail: at the start commit the first and the third do; the second is a guard and must fail under M-11.
  **Probe command + raw output:** `tests I1-red`:
  `FAIL com.zegoggles.smssync.service.BackupsWaitTest#manualThatWaits_foregroundOnce_waitPublished_replacedBeforeTheLogin [com.google.common.truth.Platform$ComparisonFailureWithFacts] com.google.common.truth.Platform$ComparisonFailureWithFacts: a MANUAL backup beside a busy one / expected: waits / but was : has ended: success`
  `FAIL com.zegoggles.smssync.service.BackupsWaitTest#manualStartedAgain_replacesAnOldWaitingState [com.google.common.truth.AssertionErrorWithFacts] com.google.common.truth.AssertionErrorWithFacts: states of a second start / missing (1): state CALC / --- / expected   : [state CALC, state LOGIN, state CALC, state BACKUP] / but was    : [state LOGIN, state CALC, state BACKUP]`
  Passed at I1 (guard): `manualThatDoesNotWait_neverPublishesTheWait`.
  `tests I3-suite`: `RESULT run=SUITE cases=77 failed=0 expected=0 matches`
  `u086_inject.sh M-10`: `RESULT run=M-10 cases=32 failed=3 expected=3 matches`; of this claim's tests:
  `FAIL manualThatWaits_foregroundOnce_waitPublished_replacedBeforeTheLogin: what it did before its turn / missing (1): state WAITING_BACKUP / --- / expected   : [foreground, state WAITING_BACKUP] / but was    : [foreground]`
  `u086_inject.sh M-11`: `RESULT run=M-11 cases=32 failed=6 expected=6 matches`; of this claim's tests:
  `FAIL manualThatWaits_foregroundOnce_waitPublished_replacedBeforeTheLogin: what it did before its turn / unexpected (1): state WAITING_BACKUP / --- / expected      : [foreground, state WAITING_BACKUP] / but was       : [foreground, state WAITING_BACKUP, state WAITING_BACKUP]`
  `FAIL manualThatDoesNotWait_neverPublishesTheWait: what it did / unexpected (1): state WAITING_BACKUP / --- / expected      : [foreground, create, state LOGIN, state CALC, state BACKUP] / but was       : [foreground, state WAITING_BACKUP, create, state LOGIN, state CALC, state BACKUP]`
  `FAIL manualStartedAgain_replacesAnOldWaitingState: states of a second start / unexpected (1): state WAITING_BACKUP / --- / expected      : [state CALC, state LOGIN, state CALC, state BACKUP] / but was       : [state WAITING_BACKUP, state CALC, state LOGIN, state CALC, state BACKUP]`
  `u086_inject.sh M-16`: `RESULT run=M-16 cases=32 failed=1 expected=1 matches`; of this claim's tests:
  `FAIL manualStartedAgain_replacesAnOldWaitingState: states of a second start / missing (1): state CALC / --- / expected   : [state CALC, state LOGIN, state CALC, state BACKUP] / but was    : [state LOGIN, state CALC, state BACKUP]`
  **Limits:** the states the worker hands over, not what WorkManager stores.
- **C11. Claim:** The screen shows the waiting state as decided; its button cancels the waiting backup and asks for no second one; the screen then says "Canceled" while the other backup is still held
  **Class:** other: what the screen is told
  **Probe design:** The real status row, bound to its layout, over the app's repository: once state by state, once the whole way through MainViewModel, the scheduler, WorkManager's test library and the real worker while another backup is held. It can fail: at the start commit there is no such state, and the manual backup has finished.
  **Probe command + raw output:** `tests I1-red`:
  `FAIL com.zegoggles.smssync.activity.WaitingBackupScreenTest#row_whileABackupWaits_thenAtItsLogin_thenStopped [com.google.common.truth.AssertionErrorWithFacts] com.google.common.truth.AssertionErrorWithFacts: states of the screen / expected to contain: WAITING_BACKUP / but was            : [INITIAL, CALC, LOGIN, BACKUP, RESTORE, ERROR, CANCELED_BACKUP, CANCELED_RESTORE, FINISHED_BACKUP, FINISHED_RESTORE, UPDATING_THREADS]`
  `FAIL com.zegoggles.smssync.activity.WaitingBackupScreenTest#manualBackupThatWaits_isShown_andStoppedFromTheScreen [com.google.common.truth.Platform$ComparisonFailureWithFacts] com.google.common.truth.Platform$ComparisonFailureWithFacts: state of the screen while the backup waits / expected: WAITING_BACKUP / but was : FINISHED_BACKUP`
  `tests I3-suite`: `RESULT run=SUITE cases=77 failed=0 expected=0 matches`
  `u086_inject.sh M-10`: `RESULT run=M-10 cases=32 failed=3 expected=3 matches`; of this claim's tests:
  `FAIL manualBackupThatWaits_isShown_andStoppedFromTheScreen: state of the screen while the backup waits / expected: WAITING_BACKUP / but was : INITIAL`
  `u086_inject.sh M-20`: `RESULT run=M-20 cases=32 failed=2 expected=2 matches`; of this claim's tests:
  `FAIL row_whileABackupWaits_thenAtItsLogin_thenStopped: the row while the backup waits / value of      : shown() / missing (2)   : Stop, Restore disabled / unexpected (2): Backup, Restore enabled / --- / expected      : [Working, Waiting for another backup to finish…, Stop, enabled, Restore disabled] / but was       : [Working, Waiting for another backup to finish…, Backup, enabled, Restore enabled]`
  `FAIL manualBackupThatWaits_isShown_andStoppedFromTheScreen: the row while the backup waits / value of      : shown() / missing (2)   : Stop, Restore disabled / unexpected (2): Backup, Restore enabled / --- / expected      : [Working, Waiting for another backup to finish…, Stop, enabled, Restore disabled] / but was       : [Working, Waiting for another backup to finish…, Backup, enabled, Restore enabled]`
  `u086_inject.sh M-21`: `RESULT run=M-21 cases=32 failed=2 expected=2 matches`; of this claim's tests:
  `FAIL row_whileABackupWaits_thenAtItsLogin_thenStopped: a waiting backup counts as running, as finished / contents match, but order was wrong / expected: [true, false] / but was : [false, true]`
  `FAIL manualBackupThatWaits_isShown_andStoppedFromTheScreen: state of the screen after the button / expected: CANCELED_BACKUP / but was : WAITING_BACKUP`
  `u086_inject.sh M-24`: `RESULT run=M-24 cases=32 failed=2 expected=2 matches`; of this claim's tests (session 3):
  `FAIL row_whileABackupWaits_thenAtItsLogin_thenStopped: icon and moving bar while the backup waits / missing (1)   : SYNCING / unexpected (1): IDLE / --- / expected      : [SYNCING, true] / but was       : [IDLE, true]`
  `FAIL manualBackupThatWaits_isShown_andStoppedFromTheScreen: icon and moving bar while the backup waits / missing (1)   : SYNCING / unexpected (1): IDLE / --- / expected      : [SYNCING, true] / but was       : [IDLE, true]`
  **Limits:** the moving bar is a guard, no run has shown it failing; the colour is not asserted; the row bound to its layout under Robolectric; WorkManager's test library, which stores progress synchronously: not the order in which WorkManager stores progress.
- **C12. Claim:** A restore and a Skip end while a backup is held; a backup ends while a restore or a Skip is held
  **Class:** concurrency/races
  **Probe design:** One of the two runs stands at a gate on a thread of its own (the backup in its upload, the restore at the opening of its folder, the Skip at its first query); the other one must end within 10 s. Guards: they pass at the start commit; they must fail under M-12 and M-15.
  **Probe command + raw output:** `tests I1-red`.
  Passed at I1 (guard): `restoreBesideABusyBackup_ends`, `backupBesideAHeldRestore_ends`, `skipBesideABusyBackup_ends`, `backupBesideAHeldSkip_ends`.
  `tests I3-suite`: `RESULT run=SUITE cases=77 failed=0 expected=0 matches`
  `u086_inject.sh M-12`: `RESULT run=M-12 cases=32 failed=2 expected=2 matches`; of this claim's tests:
  `FAIL restoreBesideABusyBackup_ends: end of the restore while the backup is held / expected: success / but was : no result`
  `FAIL backupBesideAHeldRestore_ends: end of the backup while the restore is held / expected: success / but was : no result`
  `u086_inject.sh M-15`: `RESULT run=M-15 cases=32 failed=2 expected=2 matches`; of this claim's tests:
  `FAIL skipBesideABusyBackup_ends: end of the Skip while the backup is held / expected: success / but was : no result`
  `FAIL backupBesideAHeldSkip_ends: end of the backup while the Skip is held / expected: success / but was : no result`
  **Limits:** one point of holding each.

**Met by reading, not tested:** a broadcast that replaces a waiting broadcast, as one sequence.

**Only read** (for the code review):
- *One lock for the process in the shipped app, however WorkManager creates a worker:* `BackupTurn` is an `object`, taken in one place. That all workers run in the app's process is recalled (L12).
- *The order of arrival is the order of reaching `lock()`,* a moment after the failed `tryLock()`: "the caller gets into the line at once; two runs that arrive in the same instant may do so in either order" (the comment of `take`; IC-4 asks that it is true).
- *A broadcast that replaces a waiting broadcast, as one sequence:* `REPLACE` (existing test `inv1_replace_immediate_…`), the cancel of a waiting run and the place at the end of the line are each tested, not the three in a row.
- *Fairness beyond the forced orders:* L4. The tests force three waiters and two.
- *The turn covers everything from the first reading:* that nothing before `BackupTurn.take` reads the watermark, the record, the limit, the types or the account. Read `doWork()` for this.
- *Between `lock()` returning and the `try` in `take` nothing can lose the lock.*
- *What WorkManager does to a waiting run on a stop or `REPLACE`:* L7, L8; and that it keeps old progress: L9. The test of C10 starts a run at attempt 1; it does not make WorkManager stop one.

**Not claimed:** how long a run waits on a phone; when Android stops a waiting one; that a waiting run blocks no thread (it follows from `suspend`, and in the tests the test's own thread goes on); anything about a restore beside a backup but C12; what the screen shows when it is closed and opened again during a wait (2.4); the look of the row on a real screen.

## Edits in Existing Tests

Six edits (E-13 to E-18) in the five places the story names; every other existing test is unedited and passes.

| Test | Now |
|------|-----|
| `overlap_secondBackupInsideTheFirst_noRowLost_atMostTwice_thirdRunUploadsNothing`, two places (`LateVisibleSmsOverlapAndGuardsTest`) | the second backup starts beside the first and waits; every row once; the watermark assertions and the empty third run stay |
| `overlappingUpgradeSeeding_lateSmsUploaded` (`SmsProviderFaultsTest`) | the inner backup runs below the turn; guards the second look for the marker (M-F6) |
| `otherBackupsUploadAndPrune_newSmsUploaded` (`SmsRecordOverlapTest`) | both inner backups run below the turn (M-G3, M-G7, M-G11, M-G14) |
| `twoBackupsChooseAtOnce_bothHear` (`SmsRecordOverlapTest`) | the same (M-G3, M-G4, M-G12, M-G14) |

Count: 1017 at `e4200ee4`, 1049 in the working tree; 32 added (the table above), none removed.

## Capabilities Inventory: `BackupWorker.kt`

`doWork()` at `START` against the end text; lines are of `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt`. The diff touches nothing below `:216` but the new constant (`:625-626`).

| Capability at `START` | State |
|-----------------------|-------|
| Type from the tags | RETAINED `:124`, `:568-574` |
| Foreground request for `MANUAL` and `SKIP` only, before all else; a refusal does not end the run | RETAINED `:125-127` |
| U-083: an automatic run ends at once with success and one line while auto backup is off | RETAINED `:134`, `:168-173`, wording of the line unchanged |
| "starting backup" line with type and attempt | RETAINED `:141` |
| A fresh transport per run | RETAINED `:202` |
| Enabled types; `MailException` if there is none | RETAINED `:203`, `:556-562` |
| Limit, contact group, debug flag in the configuration | RETAINED `:205-213` |
| `SKIP` without IMAP; fetch and upload for the others | RETAINED `:144-145`, `:215`, `:231-235` |
| `MailException`: retry or give up at the cap | RETAINED `:156-159` |
| Cancel is thrown on, one line | RETAINED `:161` |
| Unexpected exception: error line, `Result.failure` with the reason | RETAINED `:162-163` |
| Token refresh and second attempt after status 400 | RETAINED `:500-549`, unchanged; now inside the turn |
| Two backups can work at the same time; the setting is read only once | INTENTIONALLY REMOVED (AC-1; AC-6; Rules 9 and 4b) |

No REGRESSION. In `MainViewModel.kt`, `StatusPreference.java`, `State.java`, `SmsSyncState.java` and `strings.xml` the diff only adds cases and values; nothing is taken away.

## Contract Adherence

The story's `integration_contracts` is empty; its body names three contracts. Read against the end text (`BW` = `service/BackupWorker.kt`, `Turn` = `service/BackupTurn.kt`). No deviation.

| Clause | Code |
|--------|------|
| CNTR-MODERNIZATION-004 v6, Rule 9: the four types one at a time, in order of arrival | `BW:144-155`; `Turn:35-56` (`tryLock`, then `lock` of a fair `Mutex`) |
| Rule 9: no failure, retry or end because another is busy | `Turn:44-55` waits; no result is made there |
| Rule 9: the wait can be cancelled; busy until returned | the wait inside the `try`, `BW:143-164`; given back in the `finally` of `Turn` |
| Rule 9: a restore and `SKIP` outside | `BW:144-145`; `RestoreWorker.kt` unchanged |
| Rule 4b: at the start, and again at the turn after a wait | `BW:134`, `:188` |
| Rules 3 and 8, INV-1 to INV-4 | `scheduler/` unchanged (`ic2-end`) |
| Known gap: a waiting `MANUAL` run publishes a progress state | `BW:182`, mapped at `activity/MainViewModel.kt:272` |
| CNTR-MODERNIZATION-005, post-condition: enqueued at once, the backup may wait | receiver and scheduler unchanged |
| CNTR-MODERNIZATION-006: name `WAITING_BACKUP`; counts as running | `service/state/SmsSyncState.java`; `service/state/State.java:77-85` |
| CNTR-006: "Stop", Restore disabled; only a waiting `MANUAL` run | `activity/StatusPreference.java:242-247`, `:404-408`, `:437`; `BW:182` |
| CNTR-006: replaced before the first transport call or by the end | `BW:191-193` before `:202`. After a stop by the system, a second start shows the old state until this line has run |

**IC-1 (read):** one `object`, one use on the path of `doWork()`, no binding. **IC-4 (read):** the comment of U-083's check says that the setting is read again after a wait (`BW:129-133`); the comments at the lock name what it covers, that a restore and `SKIP` do not take it, and that it must not be taken twice (`BW:147-153`, `Turn:21-33`). **IC-3:** the contracts agree with the code except for their own notes "not yet in the code" (K-5 in CNTR-004; the marker in CNTR-006), which CR-020's close-out edits remove; the closing reading is the orchestrator's.

**AC-12, device: not run.** A wait needs a backup that is busy at the moment another one starts; on a phone nothing holds a backup there. How long a run waits on a phone, and when Android stops a waiting one, is not claimed.

## Notes on the Plan, and Deviations

**Wrong or unclear in the plan (nothing was changed for it):**
1. Step I6 expects 476 or 471 for `preferences` and says that no class of this story is in it. The bound status row reads `getMostRecentSyncedDate()` there (four lines), and `autoBackupOn_regularScheduleNever_backsUp` reads `Preferences.java:205` (the fifth; code review, section 6): 481. Corrected in A2.
2. Section 5.2 gives "nothing waits" as the reason of the AC-7 test at the start. Its message is "has ended: failure(backoff_cap_exceeded)", not "success": the run at attempt 4 reaches its own failed login. The tool asks only for "has ended", so it accepted this.
3. Step I3 shows its evidence with `tail -n 20`, which cuts the `RESULT … mismatches` line off; session 1 read it from the file.
4. The cover table speaks of tests, not of assertions; what that leaves open is in "What Is Shown, and by What".

**Deviations in session 2:**
1. The injections were called through a small script in the work folder. It checks that the id is the tool's `next`, calls the plan's `u086_inject.sh` unchanged, then prints the time, the evidence file and `u86 text … fixed`. It writes nothing to the repository.
2. After the end gate the two class listings and the coverage report were read once more to explain the `preferences` figure. No further Gradle run.

**D15 (information):** the story's front matter is still changed by the framework's hook, and `sdlc/.skill-context.json` is untracked; both left as they are.

## Phase Completion Report
---
story_id: "U-086"
phase: "implementation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-086/implementation-log.md"
story_status: "in-progress"
current_build_phase: "code-review"
files_changed:
  - "app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsOverlapAndGuardsTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/SmsProviderFaultsTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/SmsRecordOverlapTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/BackupTurnFixtures.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/BackupsWaitTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/activity/WaitingBackupScreenTest.kt"
  - "app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt"
  - "app/src/main/java/com/zegoggles/smssync/service/BackupTurn.kt"
  - "app/src/main/java/com/zegoggles/smssync/service/state/SmsSyncState.java"
  - "app/src/main/java/com/zegoggles/smssync/service/state/State.java"
  - "app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt"
  - "app/src/main/java/com/zegoggles/smssync/activity/StatusPreference.java"
  - "app/src/main/res/values/strings.xml"
  - "README.md"
tests_run: 1049
tests_passed: 1047
errors: []
notes: "2 tests skipped, as at the start. 34 of 34 injection runs detected with their planned sets (29 in session 2; M-23 to M-25, M-6 and M-13 again in session 3), no repeat. 41 Gradle runs (4, 30 and 7). Nothing committed."
---
