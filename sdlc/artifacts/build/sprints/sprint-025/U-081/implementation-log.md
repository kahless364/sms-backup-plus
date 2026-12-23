---
artifact_type: implementation-log
story_id: "U-081"
verdict: "PASS"
agent: "Developer"
timestamp: "2026-12-23T21:50:51Z"
files_changed: 3
files_created: 4
tests_added: 19
tests_passing: 926
---

# Implementation Log: U-081

Plan: `sdlc/artifacts/build/sprints/sprint-025/U-081/plan.md` (iteration 1 with Amendment A1).

## Summary

**I0 to I5 are complete, in one session. Nothing is committed.** Neither worker refuses a start any more. The four places that ask for a
retry call one helper, `retryOrGiveUp`, which returns the retry, or `backoff_cap_exceeded` when WorkManager would delay
that retry by more than 300 s. The end gate has 928 tests, 0 failures, 2 skipped. All 17 injections were detected with exactly the
expected failing set and restored. No row of the decision table stopped the work.

| Step | Result |
|------|--------|
| I0 start state, baseline gate | As planned; `exit=0` in 1 min 3 s |
| I1 failing first, no production edit | 12 red, 7 guards, each for its expected reason |
| I2 the fix | All blobs and numstats equal the plan's; old cap test fails before E-9 as expected; green run 184 tests, 0 failures |
| I3 pristine copies | `clean=yes` |
| I4 injections | 17 of 17 detected, 17 restored, no repeat |
| I5 end gate, coverage, final checks | `exit=0` in 1 min 49 s; every check as expected |

## I0: Start State and Baseline

| Item | Read | Plan |
|------|------|------|
| `START` | `f6f88f677dbf8e102ab772d6ac3fe83d40642344`, descendant of `9a455b6b` | the commit that closes U-078 |
| Eight earlier stories | all `done` | `done` |
| Commits on the three edited files since `9a455b6b` | none | none |
| Contract | `approved`; K-3 and the INV-3 sentence once each | the same |
| `git status` on the checked paths | empty | empty |
| `u081_check.py text start` | `mismatches=0` | the same |
| Blobs of `BackupWorker.kt`, `RestoreWorker.kt`, `BackupWorkerIntegrationTest.kt` | `523c77a1…`, `1a6a6209…`, `04402f14…` | equal |
| `BACKOFF_INITIAL_SECS = 30L`, `BACKOFF_MAX_SECS = 300L` | once each, `WorkManagerScheduler.kt:110` and `:118` | once each; the story's `:102` and `:110` moved in U-076, the text did not |
| `Result.retry()`; `backoff_cap_exceeded` in `app/src/main` | 4; 2 | 4; 2 |
| `rethrowIfCancelled(` in the two workers | 1; 4 | 1; 4 |
| `C0`, at `START` | 909 | recorded |
| `T0`, `S0` | 909 tests, 0 failures, 0 errors, 2 skipped | `S0` at most 2 |
| `service` package | 1154/1318 lines, 87.6 % | recorded |

In the baseline gate the compile tasks were up to date; the unit tests ran. The end gate compiled the changed code.

## I1: Failing First (AC-8)

Run on the unchanged workers. `RESULT run=RED cases=19 failed=12 expected=12 matches`. Evidence: `evidence/I1-red.txt`, frozen by its
hash before the first production edit.

| # | Test | Label | At `START` |
|---|------|-------|------------|
| 1 | `BackupWorkerRetryCapTest.start_afterManyAttempts_backsUp_attempt4` | red | end of the run: `failure(backoff_cap_exceeded)` instead of `success` |
| 2 | `….start_afterManyAttempts_backsUp_attempt10` | red | the same |
| 3 | `….start_afterManyAttempts_backsUp_attempt64` | guard | passed: `30L shl 64` is 30, so the old check let it through |
| 4 | `….ownRetry_withinCap_retries_p1` | guard | passed |
| 5 | `….ownRetry_withinCap_retries_p2` | guard | passed; place P2 is reached (P-1) |
| 6 | `….ownRetry_beyondCap_fails_p1_attempt4` | guard | passed: the refusal gives the same result and beginning of the line |
| 7 | `….ownRetry_beyondCap_fails_p1_attempt64` | red | end of the run: `retry` instead of the failure |
| 8 | `….ownRetry_beyondCap_fails_p2_attempt4` | red | `checkSettings` calls: 0 instead of 1 |
| 9 | `….ownRetry_beyondCap_fails_p2_attempt64` | red | `retry` instead of the failure |
| 10 | `….stoppedRun_thenAttempt4_continuesAboveTheWatermark` | red | second run: `failure(backoff_cap_exceeded)` instead of `success` |
| 11 | `….cancelledRun_atAttempt4_endsCancelled` | red | `failure(backoff_cap_exceeded)` instead of `cancelled` |
| 12 | `RestoreWorkerRetryCapTest.start_afterManyAttempts_restores` | red | `failure(backoff_cap_exceeded)` instead of `success` |
| 13 | `….ownRetry_withinCap_retries_p3` | guard | passed |
| 14 | `….ownRetry_withinCap_retries_p4` | guard | passed; place P4 is reached (P-1) |
| 15 | `….ownRetry_beyondCap_fails_p3_attempt4` | guard | passed, as number 6 |
| 16 | `….ownRetry_beyondCap_fails_p3_attempt64` | red | `retry` instead of the failure |
| 17 | `….ownRetry_beyondCap_fails_p4_attempt4` | red | `checkSettings` calls: 0 instead of 1 |
| 18 | `….ownRetry_beyondCap_fails_p4_attempt64` | red | `retry` instead of the failure |
| 19 | `….cancelledRun_atAttempt4_endsCancelled` | red | `failure(backoff_cap_exceeded)` instead of `cancelled` |

**Plan obligations.** P-1: tests 5 and 14 pass at `START` with one `checkSettings` call each. P-2: the restore tests take their
messages from `RecordingTransport.restoreItems`; no fixture file was edited. P-3: every old text was found once at I0.

## Files Modified

| File | Why | numstat | End blob (equals the plan's) |
|------|-----|---------|----------|
| `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` | E-1 to E-5: start check removed, P1 and P2 through the helper, KDoc, unused import | `5 18` | `e59f4e6dd3293c6f49102c95d4c6c0ef01f201a7` |
| `app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt` | E-6 to E-8: start check removed, P3 and P4 through the helper | `2 10` | `e85596146031b02dabf471fa76d075821ace3616` |
| `app/src/test/java/com/zegoggles/smssync/service/BackupWorkerIntegrationTest.kt` | E-9: setup and comment of one test; its three assertions are unchanged | `8 5` | `104a39b8e750fcf60e85c371996d24356866a472` |

## Files Created

| File | Why | Blob (equals the plan's) |
|------|-----|------|
| `app/src/main/java/com/zegoggles/smssync/service/WorkerRetry.kt` | The helper | `ae5fc6aa8ce74874a9f942ea973640f10f9d42c2` |
| `app/src/test/java/com/zegoggles/smssync/service/RetryCapFixtures.kt` | What both test classes share | `d4650cb79c309de49f1077a4ae1dd150ad376e84` |
| `app/src/test/java/com/zegoggles/smssync/service/BackupWorkerRetryCapTest.kt` | 11 tests | `9fe80a30fa421f6e0549b0509c0b34b037eecdf4` |
| `app/src/test/java/com/zegoggles/smssync/service/RestoreWorkerRetryCapTest.kt` | 8 tests | `247b77f7a1b84ad020fdc7e08ac249b326f5f30e` |

Evidence tool: `evidence/tools/u081_check.py`, blob `382964bdb411983eb7a2b1b245c04d5e72cedf78` (equals the plan's; not edited).

## Test Results

| Run | Result |
|-----|--------|
| I2, old cap test before E-9 | `run=OLD cases=27 failed=1 expected=1 matches`: only `BackupWorkerIntegrationTest.doWork_backoffCapExceeded_returnsFailureWithReason`, because its run now succeeds |
| I2, green | `run=GREEN cases=77 failed=0 expected=0 matches`; with the regression classes 184 tests, 0 failures, 0 skipped |
| I5, end gate | 928 tests, 0 failures, 0 errors, 2 skipped: `T0 + 19`; skipped as at I0 |

**Counts (AC-13).** `C0` 909 at `START`; 928 in the working tree at the end: `C0 + 19`, the 19 tests listed above. None deleted, none ignored. The
count at the commit is the orchestrator's (plan section 9).

**Coverage, lines**

| | I0 | I5 |
|---|----|----|
| `BackupWorker` | 172 covered, 16 missed | 166 covered, 16 missed |
| `RestoreWorker` | 222 covered, 42 missed | 217 covered, 42 missed |
| `WorkerRetryKt` (found by its source file) | - | 4 covered, 0 missed |
| Package `service`, floor 0.85 | 1154/1318, 87.6 % | 1176/1342, 87.6 % |

The package figure also counts test classes (ruling 121). Every other package has the same figure at I0 and I5, `preferences` (448/547) and
`activity` (198/1008) included, so the flicker of BUG-039 did not show. `jacocoTestCoverageVerification` passed with
every floor unchanged.

## Regression Results

| Existing test that touches the cap | After the fix |
|------|------|
| `BackupWorkerTest` and `RestoreWorkerTest`, `inv3_backoffCap_atAttempt4_returnsFailure` | pass, unedited |
| `BackupWorkerTest` and `RestoreWorkerTest`, `inv3_backoffCap_atAttempt3_doesNotCapYet` | pass, unedited |
| `RestoreWorkerIntegrationTest.doWork_backoffCapExceeded_returnsFailureWithReason` | pass, unedited |
| `BackupWorkerIntegrationTest.doWork_backoffCapExceeded_returnsFailureWithReason` | pass with the new setup |
| Constants and scheduler tests (`BackupWorkerTest`, `WorkManagerSchedulerTest`, `BackupTriggerWorkerTest`) | pass in the end gate |

AC-10: `BackupWorkerWatermarkTest`, the U-070, U-067 and U-074 tests pass unedited.

## Injections (AC-9)

Full entries: `evidence/mutation-log.md`; failing tests: `evidence/mutations/`. `repeats=0 due=17 applied=17 restored=17 detected=17`.

| Id | Failed / expected | Id | Failed / expected | Id | Failed / expected |
|----|----|----|----|----|----|
| M-R1 | 5 / 5 | M-R7 | 4 / 4 | M-R13 | 8 / 8 |
| M-R2 | 3 / 3 | M-R8 | 6 / 6 | M-C1 | 5 / 5 |
| M-R3 | 4 / 4 | M-R9 | 8 / 8 | M-C2 | 6 / 6 |
| M-R4 | 2 / 2 | M-R10 | 1 / 1 | M-1b | 4 / 4 |
| M-R5 | 4 / 4 | M-R11 | 1 / 1 | M-2b | 3 / 3 |
| M-R6 | 2 / 2 | M-R12 | 8 / 8 | | |

In each case the blob while applied equalled the plan's and the tool printed `matches`. Every one of the 19 new tests failed under at least one injection.

## Integration Path

`BackupWorker.doWork` and `RestoreWorker.doWork` are started by WorkManager through `WorkManagerScheduler`. `retryOrGiveUp`
(`WorkerRetry.kt:24`) is called from `BackupWorker.kt:158` (P1) and `:274` (P2), and from `RestoreWorker.kt:189` (P3) and `:264` (P4).
IC-1: `Result.retry()` occurs once in `app/src/main`, at `WorkerRetry.kt:27`. No signature, constructor, Hilt binding or test
seam changed. These searches and those of `evidence/I5-final-checks.txt` are working-tree forms; the committed forms are in plan section 9.

## Contract Adherence

CNTR-MODERNIZATION-004, version 5 (approved), read and not edited. No deviation. Read again after the fix (IC-3):

| Sentence | Code |
|----------|------|
| INV-3: the effective retry delay never exceeds 300 s | `WorkerRetry.kt:26-27`; the only retry in the app, up to 240 s |
| INV-3: a start after a stop or a process death is not a retry; the cap never refuses a start | `doWork` has no start check: `BackupWorker.kt:129`, `RestoreWorker.kt:150` only read the number for the `starting` line |
| INV-3: its wait is WorkManager's own, at most 5 h | not touched by the code |
| INV-3 and Error Handling: a run whose retry would be delayed by more than 300 s returns `Result.failure()` | `WorkerRetry.kt:28-31`, called at P1 to P4 |
| Error Handling: stops lengthen the delay of a later retry but refuse no start; the accepted limit | the KDoc of the helper, `WorkerRetry.kt:17-20` |

Item K-3 no longer describes the code. The orchestrator deletes it (X-4) under the condition of plan section 8.1.

## Capabilities Inventory

| Capability of the changed code | State |
|----|----|
| Refusal of a start from attempt 4 on, both workers | INTENTIONALLY REMOVED: AC-1, AC-2, BUG-030 |
| Failure reason `backoff_cap_exceeded` and the beginning of its warning | RETAINED: `WorkerRetry.kt:28-31` |
| Tail of the old backup warning (the computed delay) | INTENTIONALLY REMOVED: AC-6 fixes the beginning only; plan 2.1 and 2.3 |
| Retry at attempts 0 to 3 at P1 to P4 | RETAINED: `WorkerRetry.kt:27` |
| Attempt number in the `starting` lines | RETAINED: both `doWork` functions |
| The three `MailException` log lines; thread refresh before the retry at P4 | RETAINED: counted by `u081_check.py text end` |
| `rethrowIfCancelled` first in each broad catch (1 and 4 calls) | RETAINED: the same check; M-R10, M-R11, M-C1, M-C2 |

## Runtime Claims

- **Claim:** A backup that is cancelled after its first confirmed append and started again at attempt 4 backs up the rest, nothing twice.
  - **Class:** crash/interrupt resilience
  - **Probe design:** `stoppedRun_thenAttempt4_continuesAboveTheWatermark` runs the real `doWork` twice over the same provider and
    preferences. The job is really cancelled from the transport's callback during attempt 3. It is falsifiable: it fails under M-R1, M-R13, M-C1
    and M-1b. Limit of its topology: the job is cancelled by the test, not by WorkManager or the system, and the process does not die.
  - **Probe command + raw output:** `tests I2-green $EIGHT $REG` (plan 4.0): `RESULT run=GREEN cases=77 failed=0 expected=0 matches`;
    on the unchanged code `end of the run at attempt 4 / expected: success / but was : failure(backoff_cap_exceeded)`
- **Claim:** A run cancelled at attempt 4 ends cancelled, returns no `Result` and does not write the cap line.
  - **Class:** crash/interrupt resilience
  - **Probe design:** `cancelledRun_atAttempt4_endsCancelled`, one per worker: the job is cancelled during the second append or import, and
    the loop's own check ends the run. Fails under M-R10 (backup) and M-R11 (restore), which put the cap before the cancellation check. Same limit as above.
  - **Probe command + raw output:** the same run and result line; under M-R10 `RESULT run=M-R10 cases=77 failed=1 expected=1 matches`,
    under M-R11 `RESULT run=M-R11 cases=77 failed=1 expected=1 matches`

Not claimed, because nothing here ran it: what WorkManager itself records and how long it waits after a stop or a retry. That rests on the
planner's reading of the library (plan 1.2).

## Device (AC-15)

Not run: not required. The change is fully visible to unit tests, and four stops of the same work cannot be produced on the emulator with the
app's own settings (plan 6.1).

## Notes

- **Gradle:** 22 runs, as planned: two gates, three test runs, 17 injections. `--refresh-dependencies` and `--write-verification-metadata` were not used. No log
  shows a download or a refusal by a repository.
- **A false hit of the refusal search.** In the I2 old-test run the pattern `403` matched the stack-trace line number
  `SandboxTestRunner.java:403`, printed by Robolectric's notices about unclosed resources. The log was read and holds no network message. From then on the search left out stack-trace lines, and
  the three earlier logs were searched again: no hit.
- **How block 4.0 was used.** It was kept as a script in the story's work folder and loaded at the start of each call. A wrapper there ran each
  injection: it checked the write-ahead entry, that the entry was older than the edit, and the blob, before `tests`, `cases` and `back`.
- **Rows of the decision table:** none fired. The lock-file rule was not used. No repeat was needed.
- **Compiler:** the only warnings in this story's runs are three "Cast is redundant" in `BackupWorkerIntegrationTest.kt`, in lines this story did not touch.
- **Still imprecise by ruling 129 (SC-2):** the heading above the changed test, two comments in `RestoreWorkerIntegrationTest.kt` and the KDoc of
  `WorkManagerScheduler.kt`; handed to stories U-084 and U-083.
- **Not verified:** the workers under WorkManager itself; the delays WorkManager really applies; the behaviour with work-testing 2.12.0 (story U-073); how often the system stops a backup.

## Phase Completion Report
---
story_id: "U-081"
phase: "implementation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-081/implementation-log.md"
story_status: "in-progress"
current_build_phase: "code-review"
files_changed:
  - "app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt"
  - "app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt"
  - "app/src/main/java/com/zegoggles/smssync/service/WorkerRetry.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/BackupWorkerIntegrationTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/RetryCapFixtures.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/BackupWorkerRetryCapTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/RestoreWorkerRetryCapTest.kt"
tests_run: 928
tests_passed: 926
errors: []
---
