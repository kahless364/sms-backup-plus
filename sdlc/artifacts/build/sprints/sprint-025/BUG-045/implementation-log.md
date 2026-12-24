---
artifact_type: implementation-log
story_id: "BUG-045"
verdict: "PASS"
agent: "Developer"
timestamp: "2026-12-24T20:16:00Z"
files_changed: 1
files_created: 1
tests_added: 9
tests_passing: 1056   # end gate: 1058 tests, 0 failures, 0 errors, 2 skipped
---

# Implementation Log: BUG-045

## Summary

After a backup or a restore that was started on the main screen, the status now shows the counts the worker returned, not a literal 0. Plan: `sdlc/artifacts/build/sprints/sprint-025/BUG-045/plan.md`, blob `d51bef300ffec73ab08af1a6d015309ac41682ca` (iteration 1 with Amendment A1) in session 1, `4e615011f9988e021aafc0c3836682d823331960` (with Amendment A2) in session 2. **I0 to I4 ended as planned in session 1, I5 in session 2; no stop row of section 6 fired.** AC-6 (device): **not run by the developer**.

| Item | Value |
|------|-------|
| Plan, blob now | `4e615011f9988e021aafc0c3836682d823331960` (Amendment A2) |
| `START` | `a569a1e4902f96ba835117dec3ba5389d4333d19` |
| `MainViewModel.kt` | start `73d7ecba4fe976b250bdef001080525dc40fabd9`, end `b70e0d004e177af6b3167c934e5537b9e0150324`, numstat `12 4` (as planned) |
| `FinishedRunScreenTest.kt` | `058d5e90d46e5d6e30f244afd651e673aeead9fd` (as planned); in session 1 `aaccd8d405c20d1fe622b42e4722df31fcf1f314` |
| `evidence/tools/bug045.py` | `3c1a164d44c56b0418b73e2db296d0e1f74a893d` (as planned); in session 1 `ad2b1ddecd55cb1e3d6e5b23fa7e08c865332227` |
| Saved debug APK of session 2's end gate (in the work folder, `apk/end-app-debug.apk`), sha256 | `d4d02fa28ce973c01b6aa188588d02b4ee40cd4423226ea7d25028ad70dcf0fb` (the same as session 1's) |
| Gradle runs; repeats; refusals | 15 (12 and 3); none; `refusal=none` after each |
| State of the tree | the fixed state; no injection applied; nothing staged or committed |

## Files Modified

| File | Why |
|------|-----|
| `app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt` | `:248-251`: the finished backup takes both counts from `workInfo.outputData`. `:293-297`: the finished restore takes its three counts from there. Two comments that named deleted classes are corrected |

## Files Created

| File | Why |
|------|-----|
| `app/src/test/java/com/zegoggles/smssync/activity/FinishedRunScreenTest.kt` | The nine tests |
| `sdlc/artifacts/build/sprints/sprint-025/BUG-045/evidence/` | The plan's tool and the sanitized results named below |

No existing test, no build file and no coverage floor was changed.

**Integration path (no new production code unit):** `MainActivity` calls `MainViewModel.startBackup` / `startRestore`; these start `observeBackupWork` / `observeRestoreWork`, which call the two corrected mappings; the state goes through `SyncStateRepository` and `StatusPreferenceFlowHelper` to `StatusPreference`. No signature changed.

## Test Results

| Step | Result | Gradle's time | Evidence (`evidence/`) |
|------|--------|---------------|----------|
| I0, baseline gate | `exit=0`; 106 files, 1049 tests, 0 failures, 0 errors, 2 skipped; `cover start OK`, no line of `MainViewModel.kt` missed beyond the 295 state | 1 min 25 s | `I0-start.txt`, `I0-totals.txt`, `I0-coverage.txt`, `I0-lines.txt` |
| I1, red run on the unchanged production code | `exit=1`; nine cases, five failed with the planned texts, four guards passed; `matches` | 37 s | `I1-red.txt` |
| I2, the whole suite after the fix | `exit=0`; 107 files, **1058 tests, 0 failures, 0 errors, 2 skipped**; the nine pass | 1 min 50 s | `I2-suite.txt` |
| I3, eight injections | all eight as planned, see below | 35 to 43 s each | `M-1.txt` to `M-8.txt` |
| I4, end gate | `exit=0`; 107 files, **1058 tests, 0 failures, 0 errors, 2 skipped**; `cover end OK` | 1 min 38 s | `I4-totals.txt`, `I4-coverage.txt`, `I4-lines.txt`, `I4-final.txt` |

Gradle's times in this section, and `refusal=none` after each run, were in session 1 read from the console and the result files, not saved.

### The red run (I1)

| Test | Result | Seen instead |
|------|--------|--------------|
| `backupOfOneSms_saysOneItem` | failed | 0 of 0, "There were no items to backup." |
| `backupResultWithTwoDifferentCounts_showsTheItemsBackedUp` | failed | the same |
| `backupOfTwoSms_showsOneOfTwo_thenTwoItems` | failed in its second half (the running text "1 of 2" was right) | the same |
| `backupThatStopsAtTheLimit_saysSo` | failed | the same |
| `restoreOfTwoSms_saysTwoItems` | failed | 0 of 0, "Successfully restored 0 items (0 dups)." |
| `backupOfNothing_saysNoItems`, `backupResultWithoutData_saysNoItems`, `failedBackup_isStillAnError`, `restoreResultWithoutCounts_saysZeroItems` | passed (guards) | - |

### The injections (I3)

Each was applied to the fixed file, its blob checked, run, restored from the pristine copy, and the restored blob checked. Every test outside the "failed" column passed.

| Id | Fault | Failed, as planned | Seen | Verdict |
|----|-------|--------------------|------|---------|
| M-1 | The backup's literal zeros back | the four backup tests of the red run | 0 of 0, "no items" | detected, 43 s |
| M-2 | The backup's counts from `progress` | the same four | the same | detected, 42 s |
| M-3 | The backup's two keys swapped | `backupResultWithTwoDifferentCounts_…` | 5 of 3, "5 items" | detected, 35 s |
| M-4 | Default -1 for the items backed up | `backupResultWithoutData_…` | -1 of 0, "Maximum of -1 items…" | detected, 35 s |
| M-5 | The restore's literal zeros back | `restoreOfTwoSms_…` | 0 of 0, "0 items" | detected, 39 s |
| M-6 | The restored number from the current item | `restoreOfTwoSms_…` | 3 of 3, "3 items" | detected, 39 s |
| M-7 | Default -2 for the restored number | `restoreResultWithoutCounts_…` | -2 of 0, "-2 items" | detected, 38 s |
| M-8 | The failed branch reads a count | `failedBackup_isStillAnError` | `ERROR 3 of 0` | detected, 36 s |

### Waits

No bounded wait ran out in the red run, the suite or the end gate: in the red run every text seen is that of a finished state, and in the other two all nine tests passed. The limit was 10 s in session 1 and is 30 s since session 2; a wait that runs out now fails by name.

**An observation:** the class's first test took 11.4 s in the suite and 10.4 s in the end gate (5.9 s in the red run, where the class ran alone). In the suite the class was the first one of its test process, and four such processes started within a tenth of a second; its later tests took 0.2 to 1.1 s. So the time is read as start-up. How much of it lies inside the test's wait was not measured; the code review infers about 3 s at most for the end gate (S-1). The 11.4 s, the 5.9 s and the start times of the processes were read from the console and the result files, not saved; the 10.4 s was confirmed by the code review.

## Regression Results

| Package | I0 | I4 |
|---------|----|----|
| `activity` | 295 of 1016 | **418 of 1023** (range: 390 to 420) |
| `preferences` | 481 of 574 | 481 of 574 |
| `service` | 1474 of 1645 | 1474 of 1645 |

- **Judged lines:** none of the nine lines of the two finished branches is missed.
- **The 30 timing-dependent lines, in this run:** 28 covered; missed are `MainViewModel.kt:269` (a backup that is only enqueued) and `:312` (the same for a restore). All 14 of `StatusPreference.java` are covered.
- **Missed lines outside the plan's lists:** none, in either file.
- **The range is 390 to 420 of 1023;** the plan said 389 to 419 until its Amendment A2. The 30 named lines are right. The one further line is `StatusPreferenceFlowHelper.kt:34` (a restore's state handed to the row). It is certain in every run, because two tests read the row's text after a restore, so it raises both ends. Inferred here in session 1, confirmed by reading in the code review (S-2).

## What Is Shown, and by What

| Criterion | Shown by a test that was seen failing | Rests on a guard | Only read |
|-----------|---------------------------------------|------------------|-----------|
| AC-1, IC-1 | The three tests with N items (I1, M-1, M-2; the keys: M-3) | - | - |
| AC-2 | - | `backupOfNothing_saysNoItems`; no fault was found to fail it | - |
| AC-3 | `backupThatStopsAtTheLimit_saysSo` (I1, M-1, M-2) | - | - |
| AC-4 | `backupResultWithoutData_saysNoItems` (M-4) | - | - |
| AC-5 | The failed backup (M-8) | The running display, "1 of 2" (first half of the held test); the cancelled backup, state and headline only (`WaitingBackupScreenTest`); the whole suite, no test edited | The restore's failed, cancelled and running branches, unchanged in the diff |
| AC-6 | - | - | **Not run by the developer** (the orchestrator's step) |
| AC-7 | The restore's number (I1, M-5, M-6); its default (M-7) | - | The list of places in the plan's section 2; **the number of duplicates**; periodic work; a second tap |

A backup's count is that of its last attempt: items uploaded before a retry or before a renewed login are not in it (plan, section 2; `BackupWorker.kt:377`).

**The number of duplicates after a restore is not shown to be right by any test, and it is not right:** it is the literal 0, because `RestoreWorker` does not return the number. The restore test has one message that was already on the phone, and the text still says "(0 dups)". A wrong number would not be detected: the tests take it from the state on purpose (SC-1, ruling 188).

Swapping the restore's current and total number would not be detected either; no text of a finished restore shows them.

## Runtime Claims

- **Claim:** When a one-time backup or restore ends with success, WorkManager 2.9.1 delivers the finished state together with the worker's counts in `outputData`, and no longer in `progress`, so the status row shows the real number.
  - **Class:** concurrency/races
  - **Probe design:** The path is the app's own: view model, scheduler, WorkManager (its test library), the observing flow, repository, bound row; the real workers over fixtures. The state is asserted at the first finished state seen. Without the change (I1), with the literals back (M-1, M-5) or with the counts read from `progress` (M-2) the tests fail. Limit: the test library runs WorkManager's tasks on its own executors with an in-memory database; a device was not used.
  - **Probe command + raw output:** `./gradlew --console=plain :app:testDebugUnitTest --tests com.zegoggles.smssync.activity.FinishedRunScreenTest`; from `evidence/M-2.txt` and `evidence/I2-suite.txt` (the latter the whole suite):
    ```text
    ok  failed backupOfOneSms_saysOneItem
          … expected: FINISHED_BACKUP 1 of 1: Done, Successfully backed up 1 item.
          but was : FINISHED_BACKUP 0 of 0: Done, There were no items to backup.
    RESULT run=M-2 cases=9 expected-failures=4 matches
    ```
    ```text
    exit=0
    ok  passed backupOfOneSms_saysOneItem
    ok  passed restoreOfTwoSms_saysTwoItems
    RESULT run=FIXED cases=9 expected-failures=0 matches
    ```
- **Claim:** While a backup runs, the row still shows its progress ("Backed up 1/2 items…").
  - **Class:** concurrency/races
  - **Probe design:** The real worker is held in its second upload until the row has shown the first; both texts are asserted after the end. Limit: no fault was injected into the running branch, so this half was never seen failing.
  - **Probe command + raw output:** the same command; `evidence/I2-suite.txt`:
    ```text
    ok  passed backupOfTwoSms_showsOneOfTwo_thenTwoItems
    ```

Not claimed, only inferred in the plan (R5): that a second tap cannot deliver the last run's count.

## Capabilities Inventory: the Two Mappings in `MainViewModel.kt`

| Capability | Now |
|------------|-----|
| Backup: succeeded | RETAINED, with the real counts: `:247-251` |
| Backup: failed, cancelled, running, other states; the progress names | RETAINED, text unchanged: from `:252` to the end of `mapBackupProgressState` |
| Restore: succeeded | RETAINED, with the real counts: `:292-297` |
| Restore: failed, cancelled, running, other states; the progress names | RETAINED, text unchanged: from `:298` to the end of `mapRestoreProgressState` |

The diff touches nothing else in the file.

## Contract Adherence

The record lists no contract. Two touch the ground, and neither is deviated from:

- **CNTR-MODERNIZATION-006:** the state types and their fields are unchanged; `BackupState` and `RestoreState` are built with the same parameters (`MainViewModel.kt:248-251`, `:293-297`). `WAITING_BACKUP` is mapped as before.
- **CNTR-MODERNIZATION-004 (v6):** no scheduling, work name or worker result changed; `BackupWorker.kt` and `RestoreWorker.kt` have no diff.

IC-1: the keys are the constants the workers write (`BackupWorker.kt:427-431`, `RestoreWorker.kt:336-341`).

## Notes

- Deviations from the plan: none in what was run or judged. Block 5.0 was taken from the plan's text into a file in the work folder and read from there by each call after the baseline gate.
- `judge` prints each failure text twice (Gradle's message, then the stack trace's first lines), so the second "expected" follows on the end of the first text. The content is right.
- The coverage range for later work items: 390 to 420 of 1023; the 30 named lines; `StatusPreferenceFlowHelper.kt:34` is certain. See Regression Results.

**Files for the commit:** `MainViewModel.kt`; `FinishedRunScreenTest.kt`; this log; `evidence/tools/bug045.py`; `evidence/I0-start.txt`, `I0-totals.txt`, `I0-coverage.txt`, `I0-lines.txt`, `I1-red.txt`, `I2-suite.txt`, `M-1.txt` to `M-8.txt`, `I4-totals.txt`, `I4-coverage.txt`, `I4-lines.txt`, `I4-final.txt`; of session 2 `I5-start.txt`, `I5-class.txt`, `M-1-a2.txt`, `I5-gate.txt`, `I5-gate-totals.txt`, `I5-gate-coverage.txt`, `I5-gate-lines.txt`, `I5-final.txt`.

## Session 2 (Amendment A2)

Step I5, after the code review: the tests' bounded wait is three times as long, and a wait that runs out fails by name. **No production line changed.**

**Start checks** (`I5-start.txt`): HEAD `a569a1e4902f96ba835117dec3ba5389d4333d19`; the plan's blob as in the summary; the old tool; under the checked paths only the changed `MainViewModel.kt` and the new test; no fault applied; the pristine copy present and at the fixed blob; no Gradle daemon running.

**The edit:** the tool was extracted again from the plan (`3c1a164d44c56b0418b73e2db296d0e1f74a893d`); its `retest` took `FinishedRunScreenTest.kt` from `aaccd8d405c20d1fe622b42e4722df31fcf1f314` to `058d5e90d46e5d6e30f244afd651e673aeead9fd`. `MainViewModel.kt` was at `b70e0d004e177af6b3167c934e5537b9e0150324` before and after.

| Run | Result | Gradle's time | Evidence (`evidence/`) |
|-----|--------|---------------|----------|
| 13, the class alone | `exit=0`, `refusal=none`; nine cases passed; `matches` | 37 s | `I5-class.txt` |
| 14, injection M-1 again | `exit=1`, `refusal=none`; the planned four backup tests failed, each having seen "FINISHED_BACKUP 0 of 0: Done, There were no items to backup."; the other five passed; `matches`. Restored, blob checked | 58 s | `M-1-a2.txt` |
| 15, end gate | `exit=0`, `refusal=none`; 107 files, **1058 tests, 0 failures, 0 errors, 2 skipped**; the nine passed; `cover end OK` | 1 min 54 s | `I5-gate.txt`, `I5-gate-totals.txt`, `I5-gate-coverage.txt`, `I5-gate-lines.txt`, `I5-final.txt` |

**Coverage at the end:** `activity` 419 of 1023, `preferences` 481 of 574, `service` 1474 of 1645. Of the 30 timing-dependent lines one was missed, `MainViewModel.kt:312`. No missed line outside the plan's lists in either file.

**Times per test, in seconds** (whole test, with set-up, not the wait alone):

| Test, in the order run | Run 13 | Run 14 (M-1) | Run 15 |
|------|--------|--------|--------|
| `backupOfOneSms_saysOneItem` | 6.957 | 7.118 | 12.22 |
| `restoreOfTwoSms_saysTwoItems` | 0.393 | 0.481 | 0.632 |
| `backupThatStopsAtTheLimit_saysSo` | 0.18 | 0.238 | 0.453 |
| `backupOfTwoSms_showsOneOfTwo_thenTwoItems` | 0.17 | 0.216 | 0.745 |
| `backupOfNothing_saysNoItems` | 0.137 | 0.145 | 0.458 |
| `failedBackup_isStillAnError` | 0.096 | 0.115 | 0.356 |
| `backupResultWithoutData_saysNoItems` | 0.095 | 0.112 | 0.368 |
| `backupResultWithTwoDifferentCounts_showsTheItemsBackedUp` | 0.096 | 0.112 | 0.365 |
| `restoreResultWithoutCounts_saysZeroItems` | 0.115 | 0.152 | 0.307 |
| The class | 9.008 | 9.657 | 17.645 |

In runs 13 and 14 the first test was the first of its process. In run 15 the class was among the first of four parallel processes; by the start times in the result files (read, not saved) at most one small class without Robolectric, `NetworkSecurityConfigTest`, ran before it in its process.

The new assertion has not been seen failing; that the results of session 1 stand for the changed file is read from the test's code (plan, Amendment A2).

## Phase Completion Report
---
story_id: "BUG-045"
phase: "implementation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/BUG-045/implementation-log.md"
story_status: "in-progress"
current_build_phase: "code-review"
files_changed:
  - "app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt"
  - "app/src/test/java/com/zegoggles/smssync/activity/FinishedRunScreenTest.kt"
tests_run: 1058
tests_passed: 1056
errors: []
notes: "I0 to I5 as planned, 15 Gradle runs (12 and 3), no repeat, no stop row. 2 tests are skipped, as before. AC-6 (device) not run by the developer."
---

## Addendum by the Orchestrator After QA (2026-12-24)

Two statements of this log rest on output that no evidence file holds; QA asked for that to be said here (`qa-results.md`, corrections asked, 1):

- **The blob checks of the injections and of their restores** (M-1 to M-8 in session 1, `M-1-a2` in session 2) were read from the tool's console output and are in no evidence file. QA rebuilt the faults M-3, M-6 and M-8 in a folder of its own without the developer's tool and got the logged blobs; the blobs of M-1 and M-2 matched too.
- **The totals of the whole-suite run after the fix (I2)** are not in `evidence/I2-suite.txt`. QA confirmed them from the raw output in the developer's work folder.

Nothing else in the log is changed by this addendum.
