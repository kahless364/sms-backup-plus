---
artifact_type: qa-results
story_id: "U-086"
verdict: "PASS"
agent: "QA Analyst"
timestamp: "2026-12-24T18:54:00Z"
ac_total: 16     # AC-1 to AC-12, IC-1 to IC-4
ac_passed: 16    # AC-12 with its device line "not run", as the criterion asks
ac_failed: 0
tests_run: 1049
tests_passed: 1047   # 2 skipped, as at the start
---

# QA Validation: U-086

## Verdict: PASS

All 16 criteria are met on the working tree over `e4200ee4`. The device line of AC-12 is **not run**, as the criterion asks. The gate I ran is green. I found no statement in the implementation log that says more than its evidence.

**Still to do outside this validation (the orchestrator's steps):**
1. The commands of AC-12, IC-1 and IC-2 that name `<end>` were run in their working-tree form (story, Verification Step 6). They are repeated on the commit.
2. The contracts still say "not yet in the code" (K-5 in CNTR-MODERNIZATION-004, the last bullet on `WAITING_BACKUP` in CNTR-MODERNIZATION-006). Close-out edits Z-1 to Z-8 of CR-020 remove that after the end commit.
3. `evidence/tools/__pycache__/` is not ignored by Git and must be deleted before staging (correction 1).

Short names: `BW` = `service/BackupWorker.kt`, `Turn` = `service/BackupTurn.kt`, `VM` = `activity/MainViewModel.kt`, `Row` = `activity/StatusPreference.java`, all under `app/src/main/java/com/zegoggles/smssync/`. `Wait` = `service/BackupsWaitTest.kt`, `Fix` = `service/BackupTurnFixtures.kt`, `Screen` = `activity/WaitingBackupScreenTest.kt`, all under `app/src/test/java/com/zegoggles/smssync/`. `evidence/` is `sdlc/artifacts/build/sprints/sprint-025/U-086/evidence/`. "Read" means I read it and no test shows it.

## Acceptance Criteria Results

Every test named here passed in my own gate run. "Seen failing" gives the evidence that the test can fail.

| Criterion, part | Status | Evidence: test, and what it asserts | Seen failing |
|---|---|---|---|
| **AC-1** three pairs of types | PASS | `regularBusy_incomingWaits` (`Wait:77`), `incomingBusy_broadcastWaits` (`:80`), `regularBusy_manualWaits` (`:83`), body from `:85`. While the first is held in its upload, the second waits and has made no query, no transport and no transport call. Then both end with success, the one SMS is uploaded once, and the second reports 0 items. Code: `BW:154`, `Turn:44-55` | `evidence/I1-red.txt:14`, `:15`, `:17`; M-1, M-2, M-3 |
| **AC-1** "until the first has returned" | PASS | The counts are taken while the first is held. After the gate opens, the second goes on only when the test's coroutine suspends, which is after `finish()` (`Fix`, header comment and `awaitEnd`). So the last stretch holds by the construction of the test and by reading `Turn:50-54` | as above |
| **AC-2 (a)** SMS that arrives during the wait | PASS | `smsDuringTheWait_uploadedByTheWaitingBackup` (`Wait:122`): the new SMS is added after "waits"; the busy run uploads only the old one, the waiting run only the new one. Guard beside it: `smsBeforeTheWait_…` (`:106`) | I1; M-4 fails both |
| **AC-2 (b)** case T1 | PASS | `limitOne_secondBeginsBeforeTheFirstHasStored_nothingPassedOver` (`Wait:145`): limit 1, D + 4 h twice, D + 12 h; the uploads of three backups are exactly a, b, c in order | I1: uploaded `[2, 4]`, row 3 (b) missing |
| **AC-3** order of arrival | PASS | `waitingBackups_workInOrderOfArrival` (`Wait:174`): a shared diary of begins and ends, in order. Also `manualWhoseWaitIsNotStoredYet_keepsItsPlace` (`:191`) | I1; M-14 (order wrong); M-17 |
| **AC-4 (a) to (d)** | PASS | `turnIsGivenBack_afterSuccess_nothing_retry_failure` (`Wait:214`): five runs one after another end with success, success (nothing left), retry, failure "u086 upload", success. Each starts after the one before has returned, so a run in its backoff holds no lock | (d) by M-6. The turn after (a), (b) and (c) held in every run; the log says so. M-25 shows a kept turn after a normal end of a run that waited |
| **AC-4 (e)** cancelled in an upload | PASS | `turnIsGivenBack_afterACancelDuringAnUpload` (`Wait:227`) | M-6 |
| **AC-4 (f)** refused login, status 400 | PASS | `refusedLogin_theRunDoesNotWaitForItself_andGivesTheTurnBack` (`Wait:240`): two logins, one upload, the next backup works. `refusedLogin_theSecondAttemptIsInsideTheTurn` (`:256`): another run waits while the second attempt is held | M-13 (10 s limit, "no result"); M-2 for the second test |
| **AC-5 (a)** cancel while waiting | PASS | `waitingBackup_cancelled_endsAtOnce_theNextOneIsServed` (`Wait:279`), with the helper `assertEndedCancelledHavingDoneNothing`: a `CancellationException`, no `Result`, no transport, no query after the cancel, one line `run cancelled`, no line `unrecoverable error`. The next one still waits and is then served. `waitingBackup_cancelledAsItsTurnComes_…` (`:300`) covers the hand-over | I1; M-7 |
| **AC-5 (b)** cancelled inside a blocked upload | PASS | `cancelledInsideAnUpload_theReplacementWaitsUntilItHasReturned` (`Wait:319`): the replacement waits without a query; the SMS in flight is uploaded only by the cancelled run, the other only by the replacement | I1; M-6 |
| **AC-6** switched off during the wait, `INCOMING` and `REGULAR` | PASS | `switchedOffDuringTheWait_incomingEndsAtItsTurn` (`Wait:337`), `…regularEndsAtItsTurn` (`:340`): success, 0 queries, no transport, watermark, record and marker unchanged, exactly one line. The busy run ends with success. The next backup is served. Code: `BW:188` | I1; M-8, M-23 |
| **AC-6** `BROADCAST_INTENT`, `MANUAL` do their work | PASS | `switchedOffDuringTheWait_broadcastAndManualBackUp` (`Wait:389`): one upload by each, no "skipped" line. Also `switchedOffAndOnAgain…` (`:370`) | M-9; M-22 |
| **AC-6** start with auto backup off beside a busy one | PASS | `autoBackupOff_startBesideABusyBackup_endsWithoutWaiting` (`Wait:411`), both types. Code: `BW:134`, before the lock | M-18 (stops at `INCOMING`; the `REGULAR` half only held, as the log says) |
| **AC-7** | PASS | `waitAtAttemptsFourAndTen_eachRunReturnsItsOwnResult` (`Wait:450`): at attempt 4 the run gives up only after its own failed login; at attempt 10 it uploads | I1; M-5. The own results were seen failing by M-25 only for attempt 10 |
| **AC-8 (a)** foreground | PASS | `manualThatWaits_foregroundOnce_waitPublished_replacedBeforeTheLogin` (`Wait:470`): one request, before the waiting state. "The notification as today": the function is unchanged (read), and the existing `BackupWorkerForegroundTest.userStartedTypes_requestForegroundOnce` checks its id and channel | M-10, M-11 |
| **AC-8 (b)** state and row | PASS | `row_whileABackupWaits_thenAtItsLogin_thenStopped` (`Screen:102`): running, not finished; "Working", "Waiting for another backup to finish…", "Stop", Restore disabled, icon, moving bar. `manualBackupThatWaits_isShown_andStoppedFromTheScreen` (`:133`): the same through `MainViewModel`, the scheduler and the real worker. Code: `VM:272`, `Row:242-247`, `:404-408`, `:437` | I1; M-10, M-20, M-21, M-24 |
| **AC-8 (c)** the button | PASS | The same two tests: the only event is `Cancel(USER)`; the state becomes `CANCELED_BACKUP`, the headline "Canceled"; one `run cancelled` line, no transport, while the other backup is still held | M-21, M-7, M-2 |
| **AC-8 (d)** never without a wait; replaced in time | PASS | `manualThatDoesNotWait_neverPublishesTheWait` (`Wait:489`) and `manualThatWaits_…` (`:470`): exact event lists; `CALC` comes before the transport is created and before the login. `manualStartedAgain_…` (`:499`). Code: `BW:191-193` before `:202` | M-11, M-16. The `CALC` after a wait was never seen failing (the log says so); right by reading |
| **AC-9** restore beside a busy backup | PASS | `restoreBesideABusyBackup_ends` (`Wait:510`): success and its SMS inserted while the backup is held | M-12 |
| **AC-9** backup beside a held restore | PASS | `backupBesideAHeldRestore_ends` (`Wait:524`) | M-12 |
| **AC-9** Skip beside a busy backup | PASS | `skipBesideABusyBackup_ends` (`Wait:541`): success, watermark and record stored, no transport call | M-15 |
| **AC-9** backup beside a held Skip | PASS | `backupBesideAHeldSkip_ends` (`Wait:557`) | M-15 |
| **AC-10** five places, nothing else edited | PASS | `git diff` of the three files, see "The five rewritten places". No other existing test file differs from HEAD, and my whole-suite run is green | I1; M-1, M-F6, six M-G |
| **AC-10** time limits | PASS, with a limit | The new tests and the rewritten overlap test end by `awaitEnd()`, the gate or `bounded` (`Fix:92`, `:63`, `:184`). Shown by M-13. **Limit:** older tests that run `doWork()` alone have none. They cannot wait on the delivered code. If production lost the turn, or took it twice, `LateVisibleSmsBackupTest.ic2_xoauthRetryPath_alsoRunsTheLookBack` would hang without naming itself (code review C-2, handed to U-085) | M-13 |
| **AC-11** | PASS | See "Fail-first" and "The injections" | - |
| **AC-12** scope | PASS (working tree) | Under `app/src/main`: six changed files and `service/BackupTurn.kt`, all in the story's table. Nothing differs or is new under `build.gradle`, `app/build.gradle`, `settings.gradle`, `gradle`, `k9mail-vendored`, `sdlc/artifacts/design`, `sdlc/artifacts/requirements`. No new preference key, unique name or dependency in the diff | - |
| **AC-12** files the table does not name | recorded | `README.md` and `WaitingBackupScreenTest.kt`: ruling 184 (SC-3, SC-5). `BackupTurnFixtures.kt` is a test fixture | - |
| **AC-12** count | PASS (working tree) | 1017 at `e4200ee4` (`git grep` on the commit), 1049 now (`grep -rh` on the working tree). 32 added, none removed; the 32 names in the log are those in the two new test classes | - |
| **AC-12** gate | PASS | Start: `evidence/I0-gate.txt:19` (`exit=0`), 1017 tests, 2 skipped. End: my own run, below. No floor lowered (build files unchanged). `@Ignore`: 6 lines before and after | - |
| **AC-12** device | **not run** | The criterion asks for exactly this. Reason: a wait needs a backup that is busy at the moment another one starts, and nothing on a phone holds one there. How long a run waits on a phone, and when Android stops a waiting one, is not claimed. The optional check was not run either (`evidence/device-check.txt:5-8`: the virtual device had too little storage) | - |
| **IC-1** one lock | PASS | `grep -rn "BackupTurn" app/src/main`: `Turn:35` (the object) and `BW:154` (the one use). `Mutex()` once, `Turn:36`. An `object` does not depend on how WorkManager creates a worker. No manifest names `android:process` | M-3 |
| **IC-2** nobody else | PASS (working tree) | `git status` prints nothing for `scheduler/`, `worker/`, `service/RestoreWorker.kt` | M-12 |
| **IC-3** contracts and code | PASS (read) | See "Behavioral Contract Verification" | - |
| **IC-4** comments | PASS (read) | `BW:129-133`: the setting is read again at the turn after a wait. `BW:147-153` and `Turn:21-33`: what the lock covers, that `SKIP` and a restore do not take it, that it must not be taken twice. **Not taken twice on any path:** `backUpAtItsTurn`, `backUp`, `executeBackup`, `fetchAndBackupItems`, `backupCursors` and `handleAuthError` (`BW:500-549`, second upload at `:530`) contain no call of `take` | M-13 |

## Fail-First (AC-10, AC-11)

- `evidence/I1-red.txt` holds 21 failures on the unchanged production code: 20 new tests and the rewritten overlap test. The other 12 new tests passed.
- **The reasons are the story's defect, not a set-up error.** Fifteen new tests and the overlap test say that a second backup beside the held one "has ended: success"; one says "has ended: failure(backoff_cap_exceeded)", because that run got as far as its own failing login. T1 lost row 3. A second start published no `CALC`. There was no state `WAITING_BACKUP`. The manual backup had already finished.
- **The 12 guards are right as guards.** They describe what already held and must stay: the turn is free after each kind of end (3 tests), a restore and a Skip are independent (4), an automatic run started with auto backup off ends at once, a run that does not wait publishes no waiting state, the schedule "Never" does not end a run (2), and the plain form of AC-2 (a). Each was seen failing under an injection.
- **Labels.** Two differ from the story's by ruling 184 (SC-1): AC-2 (a) has a guard and a red test, AC-7 is red. Two single parts of criteria labelled red are guards too: the last sentence of AC-6 and the first half of AC-8 (d). Neither can fail where nothing waits; the log labels them correctly.

## The Injections (AC-11)

By script I compared the 34 entries of `evidence/mutation-log.md` with the 34 files under `evidence/mutations/`. In every entry the expected set stands before the edit, the observed set is exactly the expected one, and there is a `restored` line and the verdict `detected`. The raw logs in the developer's work folder end with Gradle's `exit=1` and show the same result lines.

| Id | The story's cell | Observed | Met |
|----|------------------|----------|-----|
| M-1 | AC-1, AC-2 (b), AC-3, AC-5 | 20, all of these among them | yes |
| M-2 | AC-1 | 19, the three of AC-1 among them | yes |
| M-3 | AC-1 | 18, the same | yes |
| M-4 | AC-2 (a) | 19, both tests of AC-2 (a) among them | yes |
| M-5 | AC-7 | 19, `waitAtAttemptsFourAndTen_…` among them | yes |
| M-6 | AC-4 | 3, (d) and (e) among them | yes |
| M-7 | AC-5 (a), the `run cancelled` line | 3, all for this line | yes |
| M-8 | AC-6 | 2, both types | yes |
| M-9 | AC-6, `BROADCAST_INTENT` and `MANUAL` | 1; both runs uploaded nothing | yes |
| M-10 | AC-8 (b) | 3 | yes |
| M-11 | AC-8 (d) | 6 | yes |
| M-12 | AC-9 | 2, both restore cases | yes |
| M-13 | AC-4 (f), by its time limit | 2; the second one by ruling 185 | yes |
| M-14 | AC-3 | 2 | yes |
| M-15 | AC-9, both Skip cases | 2 | yes |

**Added:** M-16 to M-25 failed 1, 1, 1, 2, 2, 2, 1, 2, 2 and 19 tests, as planned. **Re-runs of U-082 and U-084:** M-F6 (1), M-G11 (4), M-G12 (3), M-G14 (2), M-G3 (11), M-G4 (7), M-G7 (5). **Run again after Amendment A2:** M-6 and M-13; their evidence files equal those of the first run.

**Cover:** every one of the 32 new tests fails under at least one injection, by the per-run files. Eleven tests depend on a single injected fault: the two `turnIsGivenBack_…` on M-6, `refusedLogin_theRunDoesNotWait…` on M-13, `manualThatDoesNotWait_…` on M-11, `autoBackupOff_…` on M-18, the two `…ScheduleNever…` on M-19, and one pair each for M-12 and M-15.

### Five runs checked in depth

I applied each injection with the story's tool to a copy of `app/src/main` outside the repository and read the result. Each gave the blob in the log.

| Run | Blob | What the edit does | The failures |
|-----|------|--------------------|--------------|
| M-2 | `b8d26e46…` | Every type goes past the lock; only the first upload call is wrapped in it. This is "only around the upload, after the fetch" | 15 of the 16 waiting tests: "provider queries before its turn", 0 expected, 1 found. The second-attempt test: "has ended: success". T1 loses row 3. The other two: a missing `CALC`, and a transport created before the turn |
| M-13 | `a68f44ba…` | The upload after the token refresh takes the lock again | The run waits for itself: "no result" after 10 s, and the gate of the second attempt is never reached |
| M-25 | `08bd4807…` | `if (!waited) mutex.unlock()`: a run that waited keeps the turn | 11 tests only by the bench's check "the turn was still taken after the test"; 8 because a later run gets no turn |
| M-7 | `fdda9065…` | The lock is taken before the `try`; only the work has the old error handling | Three tests: 0 `run cancelled` lines instead of 1 |
| M-14 | `d806618a…` | All types but `MANUAL` go through the line twice, so a manual run passes them | Order of work is `MANUAL`, `INCOMING`, `REGULAR` |

**Restored:** 34 of 34. The 14 files have the plan's A2 blobs, checked before and after my gate.

## Test Results

My run: the plan's `gate` command of steps 4.0 and I6, once, to a log of my own. By the plan the six-minute init script belongs to the test runs, not to the gate, so I did not use it.

| Item | Result |
|------|--------|
| Tasks | `assembleDebug`, `testDebugUnitTest`, `jacocoTestCoverageVerification`, `assembleRelease`, `jacocoTestReport`: BUILD SUCCESSFUL in 1 min 58 s, `exit=0`, no refusal by a repository. Compilation was up to date; the tests ran (18:46:56Z to 18:48:32Z) |
| Tests, counted from the JUnit XML | 106 files, **1049 tests, 0 failures, 0 errors, 2 skipped** (`AppTest.shouldGetVersionName`, one smoke test of `AuthPreferencesTest`) |
| Lock-file failures of Robolectric | none |
| `preferences` | 481 of 574 (`CredentialMigrationGate` 6 missed) |
| `activity` | 294 of 1016; one line of `MainViewModel` fewer than the developer's 295, inside the ruled ten |
| `service`; `service.state` | 1474 of 1645; 116 of 123 |
| Missed lines | `BackupTurn` 0, `State` 0, `SmsSyncState` 0, `BackupWorker` 16, `RestoreWorker` 42 |

The two fixture lines that take a kept turn away (`Fix:227-228`) were not executed: no test needed the bench's help.

## Integration Path Verification

| Component | Entry point | Call path | Verified |
|-----------|-------------|-----------|----------|
| `BackupTurn` | WorkManager, for every one of the four types | `BW.doWork()` → `BackupTurn.take` (`BW:154`) → `backUpAtItsTurn` (`:186`) → `backUp` (`:198`) → `executeBackup` | yes, `Wait` |
| Second reading of the setting | the same | `backUpAtItsTurn` → `endsBecauseAutoBackupIsOff` (`BW:188`, `:168`) | yes, `Wait:337`, `:340` |
| Waiting state | the backup button | `announceWait` (`BW:180-183`) → WorkManager's progress → `VM:272` → repository → `Row:242`, `:404`, `:437` | yes, `Screen:133` |
| "Stop" during the wait | the backup button | `Row.onBackup` → `Cancel(USER)` → cancel of the unique work → `BW:161` | yes, `Screen:133` |
| `SKIP` | WorkManager | `BW:144-145` → `backUp`, past the lock | yes, `Wait:541`, `:557` |

## Behavioral Contract Verification

| Contract, clause | Code | Match |
|------------------|------|-------|
| CNTR-004 Rule 9: one run of the four types at a time; wait in order of arrival, then run | `BW:144-155`, `Turn:44-55` | yes. That the library's lock is fair was read by the plan's gates, not again by me; two forced orders are tested |
| Rule 9: no failure, retry or end because another is busy | no result is made in `Turn` | yes |
| Rule 9: the wait can be cancelled; busy until returned | the wait is inside the `try` (`BW:143-164`); `finally` (`Turn:52-54`) | yes |
| Rule 9: a restore and `SKIP` outside | `BW:144-145`; `RestoreWorker.kt` unchanged | yes |
| Rule 4b: start, and again when the turn comes | `BW:134`, `:188` | yes |
| Rules 3 and 8, "immediate" describes the enqueueing; INV-1 to INV-4 | `scheduler/` unchanged; no retry comes from a wait | yes |
| Error Handling: stops during a wait count as attempts; a waiting run is `RUNNING` | behaviour of WorkManager, no code | read in the library by the gates; not observed |
| Error Handling: a waiting `MANUAL` run publishes a state, mapped to the screen | `BW:182`, `VM:272` | yes |
| CNTR-005: the broadcast's backup is enqueued at once and may wait | receiver and scheduler unchanged; `Wait:80` | yes. A broadcast that replaces a waiting broadcast is met in its parts, not tested as one sequence (the log says so) |
| CNTR-006: counts as running; "Stop"; Restore disabled | `State.java:77-85`, `Row:242-247` | yes |
| CNTR-006: only a waiting `MANUAL` run; how it ends | `BW:182`, `:191-193` before `:202` | yes. After a stop by the system the old state can show until the next start reaches `:192`; the log says so |

## Requirement Scope Coverage

The story's front matter names no requirement or design; its text names these.

| Document | Scope | Covered | Evidence |
|----------|-------|---------|----------|
| REQ-MODERNIZATION-020, note on overlapping operations | "two backups running at the same time have both selected" no longer happens; the restore cases stay | yes | `Wait:77-83`, `:145`; the note's text follows by Z-4 to Z-7 |
| REQ-MODERNIZATION-015, AC-13 | no failures, at most 2 skipped tests, count rule | yes | my gate |
| DES-MODERNIZATION-005, rows on Rules 4b and 9 (`:387`, `:389`) | the statements on one backup at a time, and the switch-off during a wait | yes, each has a test | AC-1 to AC-9 above |

## The Five Rewritten Places

| Test | As the table says | Weaker than before? |
|------|-------------------|---------------------|
| `overlap_secondBackupInsideTheFirst_…`, at the forward query and at the login | The second backup starts beside the first and waits. The uploads of both are exactly the rows, each once. The watermark assertions (D + 2000, D + 4000) and the empty third run stay | No, stronger: "once" instead of "once or twice". It no longer catches U-070's injection on the higher watermark, because that order cannot occur; other tests guard it (plan, I5) |
| `overlappingUpgradeSeeding_lateSmsUploaded` | The inner backup runs below the lock; no assertion changed | No; M-F6 is still detected |
| `otherBackupsUploadAndPrune_newSmsUploaded` | Both inner backups below the lock; the same comparison | No; M-G3, M-G7, M-G11 and M-G14 are still detected |
| `twoBackupsChooseAtOnce_bothHear` | The inner backup below the lock | No; M-G3, M-G4, M-G12 and M-G14 are still detected |

`backupBelowTheTurn` (`Fix:247`) uses the real fetch and the real upload loop. It leaves out `doWork()` and the first-backup marker for an empty run, and these tests rely on neither.

## What the Tests Do Not Show

The log's sections "What Is Shown, and by What" and "Only read" agree with the evidence. I checked their entries against the per-run files and found none that claims a reading as a test. The main open points, all stated there:

- never seen failing: "uploads of both" in AC-1, the uploads in AC-5 (b), the second place of the overlap test, the moving bar; the colour is not asserted;
- only read: one process, fairness beyond the forced orders, what WorkManager does to a waiting run on a stop;
- not claimed: any behaviour on a phone.

**Stated limits.** No test and no code contradicts them, but limit 1 is worded too favourably: the 120 s hold for each read, not for a server command. BUG-049 says so and carries the correction.

**The reviews' open points have a home:** the hung call is BUG-049; the older tests' missing limit and the outdated comments go to U-085; the reopened screen goes to the later story on the screen (PO-P). I read `review-code.md` at the end of my work in its **second pass** (PASS, Should 0, Could 2, 159 lines).

**The README sentence and the string.** Both are true. "If another backup is already running, yours starts when that one has finished" fits the plain tone around it; the "also" in the next sentence still reads well. "Waiting for another backup to finish…" is the owner's wording (PO-N) and matches "Calculating…". Other languages fall back to English.

## The Implementation Log Against the Evidence

- Totals, coverage, the 34 rows, the blobs and the times I compared agree.
- **The wrapper scripts** of sessions 2 and 3 are disclosed. I read both: they check the next id, call the plan's script unchanged, copy result files into the work folder and print. Harmless.
- The code review noted (O-7) that two statements have no kept evidence: the `Suppressed` note in the overlap test under M-25, and the single test times of session 3. **I checked both against the raw result files in the work folder; both are right.** The bench's complaint is absent from the other failures, as the log says.
- **Private data:** a search of the log, the evidence, the tools and the new files for e-mail addresses, user names, profile paths and the host name found nothing.
- `evidence/device-check.txt` claims nothing it does not show. The build's hash and size match the current debug APK. Its statements about the device are the orchestrator's own observations without raw output.

## Edge Cases

| Case | Result |
|------|--------|
| Cancel at the moment the turn is handed over | the next one is served (`Wait:300`) |
| Setting off and on again during the wait | the run backs up (`Wait:370`) |
| Per-run limit changed during the wait | the new value counts (`Wait:389`) |
| Waiting state not stored yet | the place in the line is kept (`Wait:191`) |
| No type enabled, or the transport cannot be created, inside the turn | read: leaves through the same `finally` |

## Issues Found

No blocker and no failure. No runtime claim uses the escape hatch, so none is UNVERIFIED in that sense; all twelve carry a probe with raw output.

### Corrections asked (none touches a criterion)

1. **Before staging:** delete `evidence/tools/__pycache__/` (a compiled copy of the older tool; no private data in it).
2. **Story, note on rulings 184 and 185:** "every start of a manual run publishes its first ordinary state before anything else" is true only after a wait or from attempt 1 on (`BW:191`). A first start that does not wait publishes `LOGIN` after the fetch, as before.
3. **Story, limit 1 and F-12:** the wording on reads, as BUG-049's AC-5 already plans.
4. **For U-085, already handed over:** the class comment of `LateVisibleSmsOverlapAndGuardsTest.kt` ("at most twice", "on one thread") and the test's name are out of date.

### Not verified

- Anything on a device, and what Android or WorkManager does to a waiting run there.
- The fairness of the library's lock beyond the tested orders, and WorkManager's stop behaviour: taken from the plan's gate reports.
- The commands that name `<end>`: there is no commit yet.
- I did not run any injection again. I rebuilt five injected texts and read the evidence for all 34.
