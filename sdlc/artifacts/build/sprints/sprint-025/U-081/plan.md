---
artifact_type: plan
story_id: "U-081"
gate_id: "planning"
checkpoint: "planning"
verdict: "PASS"
agent: "Solution Architect"
timestamp: "2026-12-23T02:54:36Z"
iteration: 1
amendment: "A1"
base_commit: "9a455b6b"   # PLAN_HEAD: all code was read here with git show; the start commit is read at I0
contracts_verified:
  - CNTR-MODERNIZATION-004   # version 5, approved
risks_identified: 9
---

# Implementation Plan: U-081 — A Backup or Restore Is Never Refused at Its Start; the 300-Second Retry Cap Is Applied Only Where a Run Asks for a Retry (BUG-030)

**The fix in one sentence.** The check at the start of both `doWork` functions goes, and the four places that return a
retry call one new helper, which returns the retry, or a failure when WorkManager would delay that retry by more than 300 s.

**Planning state.** Planned at `9a455b6b` on `sdlc/modernization-plan`. Code was read with `git show HEAD:<path>` only; the
working tree under `app/`, `app/build`, `gradle/` and the build files were not read (story U-071 is being built). Nothing
was built or run with Gradle, and the Kotlin was checked by reading only. Line numbers are those of `9a455b6b`; the
developer locates every place by its text.

## Amendment A1 (after the plan gates)

Gates on iteration 1: plan review PASS (no blockers), contract verification PASS, depth check PASS with recommendations. The six
scope concerns are accepted as recommended (ruling 129). The changes are worked into the sections; the text there governs.
Text and commands only: the five new files, E-1 to E-9 and the 17 injection edits are unchanged, with the same blobs.
Nothing is declined.

| Finding | Change, and where |
|---------|-------------------|
| Depth S-1: "WorkManager ignores its result" holds only if the stop came first | 2.2 (both orders, and what the accepted limitation means in each); 1.2 (stop row); R6; SC-1 |
| Depth S-2: who is told | 2.1 "Who is told", traced from the result to the screen; section 11, Usability |
| Depth C-1: why a repeated run is safe | 1.2, last paragraph, with what is not verified |
| Depth C-2: tie the arithmetic to the library | Section 9, hand-over to story U-073. Not work of this story |
| Depth C-3: closer source; jitter and retry budget | 1a |
| Contract O-1: AC-14's diff on the committed range | Section 9, "After the commit", to be run before X-4 |
| Contract O-2: search for the reason text | 8.1, condition of X-4: two lines, both in `WorkerRetry.kt`; the command is in section 9 |
| Contract O-3: a sentence of INV-3 missing in table 8.1 | 8.1, one row |
| Plan review O-1: the helper's class under another name | I5 step 2 finds it by its source file name; it is a stop (D5) only if no class of `WorkerRetry.kt` is listed |
| Plan review O-2: the count after a lock-file repeat | 4.8 and I5 step 1: 17 plus the number of `-r2` entries; D12 |
| Plan review O-3: story note and record | Done by the orchestrator (ruling 129; the note is in the story) |
| Plan review O-4: an unexpected start blob | D3: the remaining checks are enough; new predicted blobs are asked for if an earlier story touched a worker |
| Plan review O-5: stories not yet done | Nothing needed: D1 stops as intended |
| Plan review O-6: a heading that stays wrong | SC-2: it stays until story U-084, by ruling; no effect on behaviour |
| Depth check, outside this story | 8.4, one line |

## 0. Binding Inputs

| Input | What it binds |
|-------|---------------|
| Story `sdlc/artifacts/build/sprints/sprint-025/U-081-retry-cap-counts-only-runs-that-asked-for-a-retry.md` | AC-1 to AC-15, IC-1 to IC-3, five start conditions, P-1 to P-3, the accepted limitation |
| `sdlc/artifacts/stories/BUG-030-retry-cap-counts-stopped-runs.md` | Option (e) and its three consequences |
| CNTR-MODERNIZATION-004 version 5 (approved) | INV-3, Error Handling, open item K-3 |
| `sdlc/artifacts/build/change-records/CR-018-cntr-004-v5-cancellation-waiting-backups-retry-cap.md` (implemented) | Close-out edit X-4: the orchestrator's (section 8.1) |
| Decision appendix `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md` | Record 18; rulings 73, 81, 85, 93, 96, 104, 116, 118 to 122, 127, 129 |
| REQ-MODERNIZATION-015 AC-13 (as amended by CR-016); REQ-MODERNIZATION-005 AC-3(b) | Counting rule (5.3); the 30 s / 300 s backoff |
| Story U-074 (done) | `rethrowIfCancelled` stays the first statement of the broad catches |

## 1. Assumption Ledger

"read" = read for this plan, at `9a455b6b` or in the named library file.

| # | Statement | Status |
|---|-----------|--------|
| L1 | The start check stands at `BackupWorker.kt:130-142` and `RestoreWorker.kt:150-158`, before the `try` | read |
| L2 | `Result.retry()` occurs four times in `app/src/main`: `BackupWorker.kt:171` (P1), `:287` (P2), `RestoreWorker.kt:197` (P3), `:272` (P4). Nothing the workers call returns one | read (`git grep`); again at I0 |
| L3 | Start blobs: `BackupWorker.kt` `523c77a1…`, `RestoreWorker.kt` `1a6a6209…`, `BackupWorkerIntegrationTest.kt` `04402f14…` | read; whether they still hold: I0 |
| L4 | The stories before this one leave the old texts alone (table 1.1) | plans read; U-072 has no plan: I0 decides |
| L5 | WorkManager counts starts, not retries (section 1.2) | read in 2.9.1 bytecode and 2.12.0 sources |
| L6 | A retry of attempt N waits 30 s × 2^N, at most 5 h | read, both versions |
| L7 | The test builder starts a worker at attempt 1 unless told otherwise | read (work-testing 2.9.1, constructor: `iconst_1` into `mRunAttemptCount`). Every new test sets the number |
| L8 | A `MailException` from `checkSettings` reaches P2 (one SMS in the provider) and P4 (story P-1) | derived: `backupCursors` calls it before its `try` (`:333`), `executeRestore` inside its `try` (`RestoreWorker.kt:235`). Proved at I1: the within-cap tests pass at the start commit and count one `checkSettings` call |
| L9 | `RecordingTransport.restoreItems` feeds a whole restore through `doWork` (story P-2) | read: `LateVisibleSmsSkipResetRestoreTest.ac14a_…` does it. No fixture is edited |
| L10 | The new code compiles and the red, guard and failing sets are right | derived twice (section 10, S5); proved at I1 to I4 |
| L11 | `KEY_FAILURE_REASON` is `"failure_reason"` in both workers | read |
| L12 | After E-1 the scheduler import is unused in `BackupWorker.kt`; in `RestoreWorker.kt` a KDoc link still uses it (`:742`) | read; so only the first goes |

### 1.1 Why each old text survives the stories before this one

| Story | Touches `BackupWorker.kt`, `RestoreWorker.kt` or `BackupWorkerIntegrationTest.kt`? |
|-------|--------------------------------------------------------------------------------------|
| U-071 | No lasting edit. M-1 to M-3 sit on the loop-check lines (`BackupWorker.kt:344`, `RestoreWorker.kt:313`, `:402`) and are restored. None of the nine old texts contains such a line |
| U-072 | No plan yet. Its AC-12 lists the files it may change: a build line, the lint baseline, `robolectric.properties` and CI. No worker is named. A newly deprecated platform call would be fixed at its call site; the nine old texts contain no platform call but `Log.w` |
| U-076 | Its plan lists `service/BackupWorker.kt` under "not changed" and checks it. It edits `WorkManagerScheduler.kt`; the two constants keep name and value (it uses `BACKOFF_INITIAL_SECS`). I0 counts both |
| U-077 | No: the receiver, its test, `App.java`, the manifest and the port's javadoc |
| U-078 | No: strings and the README |

### 1.2 What raises, keeps and resets the attempt count

Read for this plan: WorkManager **2.9.1**, `classes.jar` in the AAR of the local Gradle cache, with `javap -p -c`
(`WorkerWrapper`, `WorkSpecDao_Impl*`, `ForceStopRunnable`, `WorkerUpdater*`, `WorkSpec$Companion`); WorkManager **2.12.0**,
the sources JAR of the same cache (`WorkerWrapper.kt`, `WorkSpec.kt`, `WorkerUpdater.kt`, `WorkRequest.kt`). Method names
are those of 2.9.1. From BUG-030, not read again: `EnqueueRunnable` (the `REPLACE` row).

| Event | Effect on the count | One-time | Periodic (`REGULAR`) |
|-------|---------------------|----------|----------------------|
| A start (`trySetRunning`) | **+1, always; the only place that raises it** (`run_attempt_count=run_attempt_count+1`). The worker gets the value from before: read at offset 363, raised at 573 | same | same |
| The run returns a retry (`rescheduleAndResolve`) | kept; the enqueue time becomes now | same | same; the period is not over |
| The system stops the run: time limit, quota, **a constraint no longer met** (`tryCheckForInterruptionAndResolve`, `resolve(true)`) | kept; the enqueue time is not moved; the run's `Result` is ignored, if the stop came before `doWork` returned (2.2) | same | same |
| The process dies (`ForceStopRunnable.cleanUp`) | kept; `RUNNING` becomes `ENQUEUED` | same | same |
| Success or failure | - | the work ends | **reset to 0** (`resetPeriodicAndResolve`); a failure is not recorded as `FAILED`, and the next run comes one interval later |
| `REPLACE` | a new record, count 0 | each new message (`INCOMING`), each manual start | - |
| `UPDATE` | kept (`runAttemptCount = old`) | - | a settings event, or a restart after story U-076 |

A start cut off before `trySetRunning` is not counted; one cut off just after it is, even if `doWork` never ran.

**The accepted limitation, precisely.** Let k be the starts of the same work that ended in a stop or a process death.
- The run may ask for only 4 − k retries of its own, and their delays start at 30 s × 2^k. With k = 1 there are three (60,
  120, 240 s); from k = 4 on, none.
- So after four stops the first `MailException` of one-time work ends it as `FAILED` with `backoff_cap_exceeded`. A
  backup continues above the watermark at the next trigger. A restore has no trigger; it continues from its checkpoint when
  the user starts it again.
- `REGULAR` has the same limit **within one period** and then loses only that period: the count is 0 at the next one.

**What the fix does not solve.** (a) The limitation above. (b) WorkManager also delays stopped work, by 30 s × 2^(count − 1)
after the last enqueue, at most 5 h: from about the ninth start of a long backlog the wait grows. (c) Nothing limits the
number of starts, so a run that kills its process every time is restarted for ever.

**Why a repeated run is safe** (the fix allows more of them).
- *Backup:* at-least-once. The watermark, and the look-back entry of an uploaded row, are written only after a confirmed
  append, so an SMS that was not confirmed is selected again and an SMS that was is not. If the server stored a message and
  the confirmation was lost, the next run uploads it a second time, as today.
- *Restore:* the checkpoint is written after each insert, and `smsExists` and `callLogExists` reject a row that is already there.
- *Not verified:* a lost confirmation (no test here simulates one); that the server lists the same messages in the same order at the
  next run, on which the checkpoint's index rests. A list that grew is covered by the duplicate checks; one that shrank could
  skip a message. Both are older than this story.

**Is there a better signal? (observation, no redesign; ruling 93)** No, for the rule as it stands: the cap limits a *delay*,
and WorkManager computes the delay from the full count. A private counter of the app's own retries would let a retry
through that waits 480 s.
- The stored stop reason of the previous start is overwritten by `trySetRunning` before `doWork` runs. It is still in the
  database when the worker is constructed (offset 456, before 573), but names only the last stop.
- Going on after the cap would need a **new** one-time request with a 300 s initial delay, whose count is 0 (the
  alternative story U-015 named). That is another behaviour. `setInitialRunAttemptCount` is restricted to the library.
- `setBackoffForSystemInterruptions()` (2.12.0, experimental) makes (b) worse. Story U-073 leaves it off.

## 1a. Patterns, Anti-Patterns and Sources

Books are recalled, not opened.

**Patterns**
- **Retry with exponential backoff and a limit** (Beyer et al., *Site Reliability Engineering*, ch. 22, "Addressing
  Cascading Failures"; recalled. Nygard, *Release It!*, 2nd ed., ch. 5, treats stability in general; recalled). The limit
  belongs to the decision to try again, not to the start of an attempt whose wait is already over.
- **Extract Function** (Fowler, *Refactoring*, ch. 6; recalled). One rule stands in one function; IC-1 finds a bypass by a search.
- **Extension on the worker**, as `setForegroundOrContinue` (story U-075, read): the helper reads the attempt count itself.
- **Test Spy** and **Fake Object** (Meszaros, *xUnit Test Patterns*, ch. 23; recalled): story U-070's `RecordingTransport`
  and `ProviderDouble`, unchanged.

**Anti-patterns**
- **Test that cannot tell two designs apart.** Story U-015's test at attempt 4 passed with the check in either place. Here
  every beyond-cap test, except the two that must be guards, also shows that the run worked before it gave up.
- **Duplicated Code** (Fowler, ch. 3; recalled): the same check in two workers. It goes.
- **Unbounded retry** (recalled): applies to consequence (c); BUG-030 recommends no limit here.

**Jitter and a retry budget: not needed.** Jitter spreads many clients that fail together; here one user has one device. The
limit on the delay is the budget: at most four retries and 450 s of waiting.

**Sources:** the library files of 1.2; CNTR-MODERNIZATION-004 version 5; BUG-030.

## 2. Design

### 2.1 The decision

New file `service/WorkerRetry.kt` with one function:
`internal fun ListenableWorker.retryOrGiveUp(tag: String, site: String): ListenableWorker.Result`.

- **Rule.** `30 s shl N <= 300 s` gives `ListenableWorker.Result.retry()`; anything longer gives the failure. N is limited to
  32 before the shift, because shifting a `Long` by 64 shifts it by 0. The delay never equals 300 s, so `<` and `<=` are the same.
- **Log.** One `Log.WARN` line, tag `SMSBackup+`:
  `<site>: backoff cap exceeded at attempt N; a retry would wait more than 300s, returning failure`. Its beginning is
  today's, so the search patterns of stories U-074 and U-076 still match. It holds no message content.
- **Result data.** `failure_reason = backoff_cap_exceeded`, as today.
- **Who is told** (read, not run; this story changes none of it).
  - *A manual backup or a restore:* the general error, without the reason. The work ends `FAILED`; `MainViewModel` observes the
    unique work it started and emits the state `ERROR` with `MailException("BackupWorker failed")` or `("RestoreWorker failed")`
    (`:248-251`, `:288-291`); it does not read `failure_reason`. `StatusPreference` (`:398-418`) then shows the headline "Error" and
    the detail "Error during backup/restore:" followed by "Error" again: `State.getErrorMessage` takes the general text of a
    `MailException`, not its message. Only the screen that started the work observes it: if it is
    gone when the work ends, nothing is shown.
  - *An automatic backup* (`INCOMING`, `REGULAR`, `BROADCAST_INTENT`): nobody. Only the log and, for one-time work,
    WorkManager's record have it (BUG-032 item 4; the owner's question Q-2). The kept reason lets a later notification tell
    this ending from a failed login.
- **What changes for the user.** Attempt 4 now works. A permanently failing one-time run therefore makes one more real
  attempt before the same failure.

### 2.2 The order of statements in each catch, after the fix

| Catch | Order | Can a cancelled run reach the cap? |
|-------|-------|------------------------------------|
| P1 `doWork`, `MailException` | log "MailException — retrying"; `retryOrGiveUp` | only if the cancel arrives as a `MailException` |
| P2 `fetchAndBackupItems`, `MailException` | the same | the same |
| P3 `RestoreWorker.doWork`, `MailException` | the same | the same |
| P4 `executeRestore`, `MailException` | log "MailException"; refresh the threads; `retryOrGiveUp` | the same |
| The five broad catches of story U-074 | `rethrowIfCancelled`; today's handling | **No**: they never call the helper |

A run that ends by a cancellation check meets only the broad catches, so it cannot log the cap line or return a failure
(`cancelledRun_atAttempt4_endsCancelled`, one per worker; M-R10 and M-R11 break exactly that). A run whose *network* goes
away can meet a `MailException` instead; at attempt 4 or later it writes the cap line. What follows depends on the order:

| Order | At attempt 4 or later | The accepted limitation |
|-------|-----------------------|-------------------------|
| WorkManager had already stopped the run when `doWork` returns | The result is ignored; the work goes back to `ENQUEUED` and starts again | Does not apply: the work goes on. The stop counts as one more start |
| The mail error came first, no stop is recorded when `doWork` returns | The failure is applied: one-time work ends `FAILED`; `REGULAR` waits for its next period | **Applies.** It is a real mail failure, although its cause is the same lost network that would have stopped the run |

The error can win, because a lost network breaks the socket directly while the stop comes through the system. So work that lost
its network four times is likely to meet the limitation in just this way. That is no worse than today, where that start is
refused. This race exists only for `INCOMING` and `REGULAR`, which have a network constraint; manual, broadcast and restore work
has none (contract, INV-2 and the unique-name table), so a lost network never stops it and its mail error always counts. The app's line is the same in both orders; WorkManager's own line tells them apart (ruling 85). Below attempt 4 both
orders lead to another start. (Read in `onWorkFinished`, which asks for the stop before `handleResult`; how often each order
happens is not known.)

The contract keeps that mapping ("an exception that is caught by its own type … keeps its mapping"), and AC-12 allows no new
`rethrowIfCancelled` call. Concern SC-1.

### 2.3 Alternatives not chosen

| Alternative | Why not |
|-------------|---------|
| A function with the attempt as a parameter (BUG-030's sketch) | Each call could pass a wrong number; the extension cannot |
| A wrapper around `doWork` that converts a returned retry | One place, but it hides the rule from the reader of each catch, and IC-1's search would no longer show a bypass |
| `coerceIn(0, 32)` | The count is never negative (`@IntRange(from = 0)`); the lower limit could not be tested |
| The capped delay in the log line | From attempt 10 on the real delay is WorkManager's 5 h; a computed number would be wrong |
| A separate counter, elapsed time, the stop reason, no cap | BUG-030, "Options compared"; ruled |

## 3. Exact Changes

Short names: `$BW`, `$RW`, `$WR` = `BackupWorker.kt`, `RestoreWorker.kt`, `WorkerRetry.kt` under
`app/src/main/java/com/zegoggles/smssync/service/`; `$IT` = `BackupWorkerIntegrationTest.kt` and `$TS` = its folder,
`app/src/test/java/com/zegoggles/smssync/service/`.

| File | Start blob | End blob | numstat |
|------|-----------|----------|---------|
| `$BW` | `523c77a11577ca976ac4c7f2f0896372c883092d` | `e59f4e6dd3293c6f49102c95d4c6c0ef01f201a7` | `5 18` |
| `$RW` | `1a6a6209d81609f4c470fa9055cf8f351da2415d` | `e85596146031b02dabf471fa76d075821ace3616` | `2 10` |
| `$WR` (new) | - | `ae5fc6aa8ce74874a9f942ea973640f10f9d42c2` | - |
| `$IT` | `04402f14f22dd1aa5515e5515e2207fd2049c81e` | `104a39b8e750fcf60e85c371996d24356866a472` | `8 5` |
| `$TS/RetryCapFixtures.kt` (new) | - | `d4650cb79c309de49f1077a4ae1dd150ad376e84` | - |
| `$TS/BackupWorkerRetryCapTest.kt` (new) | - | `9fe80a30fa421f6e0549b0509c0b34b037eecdf4` | - |
| `$TS/RestoreWorkerRetryCapTest.kt` (new) | - | `247b77f7a1b84ad020fdc7e08ac249b326f5f30e` | - |
| `$TL/u081_check.py` (new, evidence) | - | `382964bdb411983eb7a2b1b245c04d5e72cedf78` | - |

New files: Write tool, text exactly as below, LF, final newline. `git hash-object <path>` gives the LF blob whatever the
line endings of the working copy are.

### 3.1 New file `$WR`

```kotlin
package com.zegoggles.smssync.service

import android.util.Log
import androidx.work.ListenableWorker
import androidx.work.workDataOf
import com.zegoggles.smssync.scheduler.WorkManagerScheduler

/**
 * U-081 (BUG-030): what a run that wants to be tried again returns. It is a retry, or a failure
 * with the reason "backoff_cap_exceeded" when WorkManager would delay that retry by more than
 * 300 s (CNTR-MODERNIZATION-004, INV-3). Then one warning is written with [tag], naming [site].
 *
 * WorkManager delays a retry of attempt N by 30 s * 2^N, whatever ended the earlier starts
 * (N is runAttemptCount; the first start is attempt 0): 30, 60, 120 and 240 s for attempts 0
 * to 3, 480 s for attempt 4. So the first four attempts may be retried and later ones may not.
 *
 * WorkManager counts every start, also one that the system stopped or whose process died, and
 * sets the count back only at the end of a period of periodic work. Stops therefore never
 * refuse a start, but they lengthen the delay of a later retry: after four of them the first
 * real mail failure ends the work without a retry (periodic work waits for its next period).
 *
 * Call this only where a run asks for a retry, never at its start.
 */
internal fun ListenableWorker.retryOrGiveUp(tag: String, site: String): ListenableWorker.Result {
    // Shifting a Long by 64 shifts it by 0: without the limit, attempt 64 would count as 30 s.
    val delaySecs = WorkManagerScheduler.BACKOFF_INITIAL_SECS shl runAttemptCount.coerceAtMost(MAX_SHIFT)
    if (delaySecs <= WorkManagerScheduler.BACKOFF_MAX_SECS) return ListenableWorker.Result.retry()
    Log.w(tag, "$site: backoff cap exceeded at attempt $runAttemptCount; " +
        "a retry would wait more than ${WorkManagerScheduler.BACKOFF_MAX_SECS}s, returning failure")
    // RestoreWorker.KEY_FAILURE_REASON is the same key.
    return ListenableWorker.Result.failure(workDataOf(BackupWorker.KEY_FAILURE_REASON to "backoff_cap_exceeded"))
}

/** 30 s * 2^32 is far above the limit and does not overflow a Long. */
private const val MAX_SHIFT = 32
```

### 3.2 Edits E-1 to E-9 (each old text occurs exactly once)

**E-1**, `$BW`, old:
```kotlin
import com.zegoggles.smssync.scheduler.WorkManagerScheduler
import com.zegoggles.smssync.service.exception.RequiresLoginException
```
new:
```kotlin
import com.zegoggles.smssync.service.exception.RequiresLoginException
```

**E-2**, `$BW`, old:
```kotlin
 * §INV-3, the 300s cap is enforced at the worker: once effective exponential backoff would
 * exceed [WorkManagerScheduler.BACKOFF_MAX_SECS], worker returns Result.failure().
 * Effective delay at attempt N = BACKOFF_INITIAL_SECS * 2^N. Cap exceeded when N >= 4
 * (30 * 16 = 480 > 300).
```
new:
```kotlin
 * §INV-3 (v5), the 300s cap is applied where a run asks for a retry and never refuses a start:
 * [retryOrGiveUp] (WorkerRetry.kt) returns the retry, or Result.failure() when WorkManager would
 * delay it by more than 300s. The delay after attempt N is 30s * 2^N, so that is from N = 4 on
 * (30 * 16 = 480 > 300).
```

**E-3**, `$BW`, old:
```kotlin
        // INV-3 backoff cap: cap effective retry delay at 300s.
        // At attempt N, effective delay = 30 * 2^N seconds.
        // N=0: 30s, N=1: 60s, N=2: 120s, N=3: 240s, N=4: 480s → cap exceeded.
        val runAttempt = runAttemptCount
        if (runAttempt > 0) {
            val effectiveDelaySecs = WorkManagerScheduler.BACKOFF_INITIAL_SECS shl runAttempt
            if (effectiveDelaySecs > WorkManagerScheduler.BACKOFF_MAX_SECS) {
                Log.w(TAG, "BackupWorker: backoff cap exceeded at attempt $runAttempt " +
                        "(effective=${effectiveDelaySecs}s > max=${WorkManagerScheduler.BACKOFF_MAX_SECS}s); " +
                        "returning failure to prevent further retries beyond 300s cap")
                return Result.failure(workDataOf(KEY_FAILURE_REASON to "backoff_cap_exceeded"))
            }
        }
```
new:
```kotlin
        val runAttempt = runAttemptCount
```

**E-4**, `$BW`, old:
```kotlin
            Result.retry()
        } catch (e: Exception) {
```
new:
```kotlin
            retryOrGiveUp(TAG, "BackupWorker")
        } catch (e: Exception) {
```

**E-5**, `$BW`, old:
```kotlin
            Result.retry()
        } catch (e: SecurityException) {
```
new:
```kotlin
            retryOrGiveUp(TAG, "BackupWorker")
        } catch (e: SecurityException) {
```

**E-6**, `$RW`, old:
```kotlin
        // INV-3 backoff cap: cap effective retry delay at 300s (same logic as BackupWorker)
        val runAttempt = runAttemptCount
        if (runAttempt > 0) {
            val effectiveDelaySecs = WorkManagerScheduler.BACKOFF_INITIAL_SECS shl runAttempt
            if (effectiveDelaySecs > WorkManagerScheduler.BACKOFF_MAX_SECS) {
                Log.w(TAG, "RestoreWorker: backoff cap exceeded at attempt $runAttempt; returning failure")
                return Result.failure(workDataOf(KEY_FAILURE_REASON to "backoff_cap_exceeded"))
            }
        }
```
new:
```kotlin
        val runAttempt = runAttemptCount
```

**E-7**, `$RW`, old:
```kotlin
            Result.retry()
        } catch (e: Exception) {
```
new:
```kotlin
            retryOrGiveUp(TAG, "RestoreWorker")
        } catch (e: Exception) {
```

**E-8**, `$RW`, old:
```kotlin
            return Result.retry()
```
new:
```kotlin
            return retryOrGiveUp(TAG, "RestoreWorker")
```

**E-9**, `$IT`, old:
```kotlin
     * INV-3: At attempt 4, effective delay = 30 * 2^4 = 480s > 300s.
     * The worker returns [Result.failure] with reason "backoff_cap_exceeded" without
     * calling the transport at all.
     *
     * Exercises the INV-3 early-return branch in [BackupWorker.doWork].
     */
    @Test
    fun doWork_backoffCapExceeded_returnsFailureWithReason() {
        // Transport is irrelevant; cap check runs before any transport call
```
new:
```kotlin
     * INV-3: At attempt 4, the delay of a retry = 30 * 2^4 = 480s > 300s.
     * The run ends in a [MailException], so it asks for a retry, and the worker returns
     * [Result.failure] with reason "backoff_cap_exceeded" instead of the retry.
     *
     * U-081: exercises the cap at the MailException catch of [BackupWorker.doWork].
     */
    @Test
    fun doWork_backoffCapExceeded_returnsFailureWithReason() {
        // All backup types off: getEnabledBackupTypes() throws MailException, so the run asks for a retry
        dataTypePreferences.setBackupEnabled(false, DataType.SMS)
        dataTypePreferences.setBackupEnabled(false, DataType.MMS)
        dataTypePreferences.setBackupEnabled(false, DataType.CALLLOG)
```

`runAttempt` stays for the `starting` line. No signature, constructor, binding or test seam changes. The four retry sites
use the extension, so they need no import.

### 3.3 New file `$TS/RetryCapFixtures.kt`

```kotlin
package com.zegoggles.smssync.service

import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import com.google.common.truth.Truth.assertWithMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.robolectric.shadows.ShadowLog

/** U-081: what one run of doWork() did: the Result it returned, or what it threw, and its job. */
internal class RetryCapRun {
    lateinit var job: Job
    var result: ListenableWorker.Result? = null
    var thrown: Throwable? = null

    /** The end of the run in one text, so that a failed assertion names what happened instead. */
    val end: String
        get() {
            val t = thrown
            val r = result
            return when {
                t is CancellationException -> "cancelled"
                t != null -> "threw ${t.javaClass.name}"
                r is ListenableWorker.Result.Success -> "success"
                r is ListenableWorker.Result.Retry -> "retry"
                r is ListenableWorker.Result.Failure -> "failure(${r.outputData.getString("failure_reason")})"
                else -> "no result"
            }
        }
}

/** U-081: story U-067's harness: doWork() in a lazily started child of this scope, joined. */
internal suspend fun CoroutineScope.runToEnd(run: RetryCapRun, worker: CoroutineWorker) {
    run.job = launch(start = CoroutineStart.LAZY) {
        try {
            run.result = worker.doWork()
        } catch (t: Throwable) {
            run.thrown = t
            throw t
        }
    }
    run.job.join()
}

/** U-081: the entries with the app's tag, at any level, whose text is exactly [text]. */
internal fun appLines(text: String): List<ShadowLog.LogItem> =
    ShadowLog.getLogsForTag(BackupWorker.TAG).filter { it.msg == text }

/** U-081: the entries with the app's tag, at any level, that speak of the retry cap. */
internal fun capLines(): List<ShadowLog.LogItem> =
    ShadowLog.getLogsForTag(BackupWorker.TAG).filter { it.msg?.contains("backoff cap exceeded") == true }

/** U-081 (AC-3, AC-6): the run gave its retry up: the failure, its reason and exactly one warning. */
internal fun assertGivenUp(run: RetryCapRun, site: String, attempt: Int) {
    assertWithMessage("end of the run at attempt $attempt").that(run.end).isEqualTo("failure(backoff_cap_exceeded)")
    val lines = capLines()
    assertWithMessage("entries about the cap").that(lines).hasSize(1)
    assertWithMessage("level of the entry about the cap").that(lines.single().type).isEqualTo(Log.WARN)
    assertWithMessage("text of the entry about the cap").that(lines.single().msg)
        .matches("$site: backoff cap exceeded at attempt $attempt\\b.*")
}
```

### 3.4 New file `$TS/BackupWorkerRetryCapTest.kt` (11 tests)

```kotlin
package com.zegoggles.smssync.service

import android.content.Context
import android.util.Log
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.mail.transport.MailException
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/**
 * U-081 (BUG-030, CNTR-MODERNIZATION-004 INV-3): BackupWorker never refuses a start, and applies
 * the 300 s cap where a run asks for a retry. Place P1 is doWork's MailException catch (the
 * transport factory fails), P2 is fetchAndBackupItems' (checkSettings fails). Every worker is
 * built with an explicit attempt number; the first start is attempt 0. The worker runs over story
 * U-070's SMS provider double and recording transport.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class BackupWorkerRetryCapTest {

    private lateinit var context: Context
    private lateinit var harness: LateSmsHarness

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        harness = LateSmsHarness(context)
        ShadowLog.clear()
    }

    // ---- AC-1: a start is never refused ----------------------------------------------------

    @Test
    fun start_afterManyAttempts_backsUp_attempt4() = assertStartBacksUp(4)

    @Test
    fun start_afterManyAttempts_backsUp_attempt10() = assertStartBacksUp(10)

    /** A guard before the fix: 30L shl 64 is 30 again, so the old check let this start through. */
    @Test
    fun start_afterManyAttempts_backsUp_attempt64() = assertStartBacksUp(64)

    // ---- AC-3, AC-6: the cap where the run asks for a retry --------------------------------

    @Test
    fun ownRetry_withinCap_retries_p1() = runBlocking<Unit> {
        for (attempt in 0..3) {
            assertRetries(attempt, FAILING_FACTORY)
        }
    }

    @Test
    fun ownRetry_withinCap_retries_p2() = runBlocking<Unit> {
        addSms(1)
        for (attempt in 0..3) {
            val transport = failingCheckSettings()
            assertRetries(attempt, MailTransportFactory { transport })
            assertWithMessage("checkSettings calls").that(transport.count("checkSettings")).isEqualTo(1)
        }
    }

    /** Passes before the fix too: the refused start gave the same result and the same beginning of the line. */
    @Test
    fun ownRetry_beyondCap_fails_p1_attempt4() = runBlocking<Unit> {
        val run = RetryCapRun()
        runToEnd(run, worker(4, FAILING_FACTORY))
        assertGivenUp(run, "BackupWorker", 4)
    }

    @Test
    fun ownRetry_beyondCap_fails_p1_attempt64() = runBlocking<Unit> {
        val run = RetryCapRun()
        runToEnd(run, worker(64, FAILING_FACTORY))
        assertGivenUp(run, "BackupWorker", 64)
        assertWorkedFirst(64)
    }

    @Test
    fun ownRetry_beyondCap_fails_p2_attempt4() = assertP2GivesUp(4)

    @Test
    fun ownRetry_beyondCap_fails_p2_attempt64() = assertP2GivesUp(64)

    // ---- AC-4: a stopped run, then the next start ------------------------------------------

    /** Attempt 3 is cancelled after its first confirmed append; attempt 4 backs up the rest, nothing twice. */
    @Test
    fun stoppedRun_thenAttempt4_continuesAboveTheWatermark() = runBlocking<Unit> {
        val ids = addSms(3)
        val first = RetryCapRun()
        val firstTransport = RecordingTransport().apply { afterAppendRecorded = { first.job.cancel() } }
        runToEnd(first, worker(3, MailTransportFactory { firstTransport }))
        assertWithMessage("end of the stopped run").that(first.end).isEqualTo("cancelled")
        assertWithMessage("SMS appended by the stopped run").that(smsIds(firstTransport)).containsExactly(ids[0])
        assertWithMessage("watermark after the stopped run").that(harness.watermark()).isEqualTo(SmsFixture.D)

        val second = RetryCapRun()
        val secondTransport = RecordingTransport()
        runToEnd(second, worker(4, MailTransportFactory { secondTransport }))
        assertWithMessage("end of the run at attempt 4").that(second.end).isEqualTo("success")
        assertWithMessage("SMS appended by both runs").that(smsIds(firstTransport) + smsIds(secondTransport))
            .containsExactlyElementsIn(ids).inOrder()
        assertWithMessage("watermark after both runs").that(harness.watermark()).isEqualTo(SmsFixture.D + 2 * STEP)
    }

    // ---- AC-5: a cancelled run does not meet the cap ---------------------------------------

    @Test
    fun cancelledRun_atAttempt4_endsCancelled() = runBlocking<Unit> {
        addSms(3)
        val run = RetryCapRun()
        var appends = 0
        val transport = RecordingTransport().apply { beforeAppend = { if (++appends == 2) run.job.cancel() } }
        runToEnd(run, worker(4, MailTransportFactory { transport }))
        assertWithMessage("end of the run at attempt 4").that(run.end).isEqualTo("cancelled")
        assertWithMessage("Result of the cancelled run").that(run.result).isNull()
        assertWithMessage("appendMessages calls").that(transport.count("appendMessages")).isEqualTo(2)
        assertWithMessage("run cancelled entries").that(appLines("BackupWorker: run cancelled").map { it.type })
            .containsExactly(Log.INFO)
        assertWithMessage("entries about the cap").that(capLines()).isEmpty()
    }

    // ---- Helpers ---------------------------------------------------------------------------

    /** Adds [count] SMS dated D, D + STEP, ... and returns their row ids in that order. */
    private fun addSms(count: Int): List<Long> = (0 until count).map {
        harness.sms.add(date = SmsFixture.D + it * STEP, address = "+1555081000$it", body = "u081 row $it")
    }

    private fun smsIds(transport: RecordingTransport): List<Long> = transport.appended.map { it.smsId!!.toLong() }

    private fun failingCheckSettings() =
        RecordingTransport().apply { onCheckSettings = { throw MailException("u081 checkSettings") } }

    private fun assertStartBacksUp(attempt: Int) = runBlocking<Unit> {
        addSms(1)
        val run = RetryCapRun()
        val transport = RecordingTransport()
        runToEnd(run, worker(attempt, MailTransportFactory { transport }))
        assertWithMessage("end of the run at attempt $attempt").that(run.end).isEqualTo("success")
        assertWithMessage("appendMessages calls").that(transport.count("appendMessages")).isEqualTo(1)
        assertWithMessage("appended messages").that(transport.appended).hasSize(1)
        assertWithMessage("SMS watermark").that(harness.watermark()).isEqualTo(SmsFixture.D)
        assertWithMessage("entries about the cap").that(capLines()).isEmpty()
        assertWithMessage("starting entries").that(appLines(startingLine(attempt))).hasSize(1)
    }

    private suspend fun CoroutineScope.assertRetries(attempt: Int, factory: MailTransportFactory) {
        ShadowLog.clear()
        val run = RetryCapRun()
        runToEnd(run, worker(attempt, factory))
        assertWithMessage("end of the run at attempt $attempt").that(run.end).isEqualTo("retry")
        assertWithMessage("entries about the cap at attempt $attempt").that(capLines()).isEmpty()
        assertWithMessage("MailException entries at attempt $attempt").that(appLines(MAIL_LINE).map { it.type })
            .containsExactly(Log.WARN)
    }

    private fun assertP2GivesUp(attempt: Int) = runBlocking<Unit> {
        addSms(1)
        val run = RetryCapRun()
        val transport = failingCheckSettings()
        runToEnd(run, worker(attempt, MailTransportFactory { transport }))
        assertGivenUp(run, "BackupWorker", attempt)
        assertWithMessage("checkSettings calls").that(transport.count("checkSettings")).isEqualTo(1)
        assertWorkedFirst(attempt)
    }

    /** The run started as usual and met its MailException before it gave up. */
    private fun assertWorkedFirst(attempt: Int) {
        assertWithMessage("starting entries").that(appLines(startingLine(attempt))).hasSize(1)
        assertWithMessage("MailException entries").that(appLines(MAIL_LINE).map { it.type }).containsExactly(Log.WARN)
    }

    private fun startingLine(attempt: Int) = "BackupWorker.doWork: starting backup, type=MANUAL, attempt=$attempt"

    /** The worker story U-070's harness builds (tag MANUAL), at [attempt], with [transportFactory]. */
    private fun worker(attempt: Int, transportFactory: MailTransportFactory): BackupWorker {
        val factory = object : WorkerFactory() {
            override fun createWorker(appContext: Context, workerClassName: String,
                                      workerParameters: WorkerParameters): ListenableWorker? {
                if (workerClassName != BackupWorker::class.java.name) return null
                val prefs = Preferences(appContext)
                val authPrefs = AuthPreferences(appContext)
                return BackupWorker(appContext, workerParameters, prefs, authPrefs, transportFactory,
                    ContactAccessor(), WorkerEngineFactory(appContext, prefs, authPrefs))
            }
        }
        return TestListenableWorkerBuilder<BackupWorker>(context)
            .setWorkerFactory(factory)
            .setTags(listOf(BackupType.MANUAL.name))
            .setRunAttemptCount(attempt)
            .build()
    }

    private companion object {
        const val STEP = 1000L
        const val MAIL_LINE = "BackupWorker: MailException — retrying"
        val FAILING_FACTORY = MailTransportFactory { throw MailException("u081 transport factory") }
    }
}
```

### 3.5 New file `$TS/RestoreWorkerRetryCapTest.kt` (8 tests)

```kotlin
package com.zegoggles.smssync.service

import android.content.ContentValues
import android.content.Context
import android.util.Log
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.mail.MessageConverter
import com.zegoggles.smssync.mail.transport.BackupFolderHandle
import com.zegoggles.smssync.mail.transport.MailException
import com.zegoggles.smssync.mail.transport.MailMessageHandle
import com.zegoggles.smssync.mail.transport.MailTransport
import com.zegoggles.smssync.mail.transport.MessageImportResult
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/**
 * U-081 (BUG-030, CNTR-MODERNIZATION-004 INV-3): RestoreWorker never refuses a start, and applies
 * the 300 s cap where a run asks for a retry. Place P3 is doWork's MailException catch (the
 * transport factory fails), P4 is executeRestore's (checkSettings fails). Every worker is built
 * with an explicit attempt number; the first start is attempt 0. The messages come from story
 * U-070's recording transport and go into its SMS provider double.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class RestoreWorkerRetryCapTest {

    private lateinit var context: Context
    private lateinit var harness: LateSmsHarness
    private lateinit var checkpoints: RecordingCheckpointStore

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        harness = LateSmsHarness(context)
        checkpoints = RecordingCheckpointStore()
        ShadowLog.clear()
    }

    // ---- AC-2: a start is never refused ----------------------------------------------------

    @Test
    fun start_afterManyAttempts_restores() = runBlocking<Unit> {
        val run = RetryCapRun()
        val transport = RecordingTransport().apply { restoreItems = smsItems(1) }
        runToEnd(run, worker(4, MailTransportFactory { transport }))
        assertWithMessage("end of the run at attempt 4").that(run.end).isEqualTo("success")
        assertWithMessage("restored rows").that(harness.sms.rows.map { it.body }).containsExactly("u081 item 0")
        assertWithMessage("checkpoint calls").that(checkpoints.calls).containsExactly("write 0", "clear").inOrder()
        assertWithMessage("entries about the cap").that(capLines()).isEmpty()
        assertWithMessage("starting entries").that(appLines(startingLine(4))).hasSize(1)
    }

    // ---- AC-3, AC-6: the cap where the run asks for a retry --------------------------------

    @Test
    fun ownRetry_withinCap_retries_p3() = runBlocking<Unit> {
        for (attempt in 0..3) {
            assertRetries(attempt, FAILING_FACTORY, P3_LINE, Log.WARN)
        }
    }

    @Test
    fun ownRetry_withinCap_retries_p4() = runBlocking<Unit> {
        for (attempt in 0..3) {
            val transport = failingCheckSettings()
            assertRetries(attempt, MailTransportFactory { transport }, P4_LINE, Log.ERROR)
            assertWithMessage("checkSettings calls").that(transport.count("checkSettings")).isEqualTo(1)
        }
    }

    /** Passes before the fix too: the refused start gave the same result and the same beginning of the line. */
    @Test
    fun ownRetry_beyondCap_fails_p3_attempt4() = runBlocking<Unit> {
        val run = RetryCapRun()
        runToEnd(run, worker(4, FAILING_FACTORY))
        assertGivenUp(run, "RestoreWorker", 4)
    }

    @Test
    fun ownRetry_beyondCap_fails_p3_attempt64() = runBlocking<Unit> {
        val run = RetryCapRun()
        runToEnd(run, worker(64, FAILING_FACTORY))
        assertGivenUp(run, "RestoreWorker", 64)
        assertWorkedFirst(64, P3_LINE, Log.WARN)
    }

    @Test
    fun ownRetry_beyondCap_fails_p4_attempt4() = assertP4GivesUp(4)

    @Test
    fun ownRetry_beyondCap_fails_p4_attempt64() = assertP4GivesUp(64)

    // ---- AC-5: a cancelled run does not meet the cap ---------------------------------------

    /** Cancelled during the second of three imports; the loop's own check ends the run. */
    @Test
    fun cancelledRun_atAttempt4_endsCancelled() = runBlocking<Unit> {
        val run = RetryCapRun()
        val recording = RecordingTransport().apply { restoreItems = smsItems(3) }
        var imports = 0
        val transport = object : MailTransport by recording {
            override fun importMessageBody(folder: BackupFolderHandle?, handle: MailMessageHandle?,
                                           converter: MessageConverter?): MessageImportResult {
                if (++imports == 2) run.job.cancel()
                return recording.importMessageBody(folder, handle, converter)
            }
        }
        runToEnd(run, worker(4, MailTransportFactory { transport }))
        assertWithMessage("end of the run at attempt 4").that(run.end).isEqualTo("cancelled")
        assertWithMessage("Result of the cancelled run").that(run.result).isNull()
        assertWithMessage("importMessageBody calls").that(imports).isEqualTo(2)
        assertWithMessage("checkpoint calls (not cleared)").that(checkpoints.calls)
            .containsExactly("write 0", "write 1").inOrder()
        assertWithMessage("run cancelled entries").that(appLines("RestoreWorker: run cancelled").map { it.type })
            .containsExactly(Log.INFO)
        assertWithMessage("entries about the cap").that(capLines()).isEmpty()
    }

    // ---- Helpers ---------------------------------------------------------------------------

    /** The checkpoint store of the tests, recording its calls: NO_CHECKPOINT and index 0 are both 0. */
    private class RecordingCheckpointStore : InMemoryCheckpointStore() {
        val calls = mutableListOf<String>()

        override suspend fun write(workName: String, index: Int) {
            calls.add("write $index")
            super.write(workName, index)
        }

        override suspend fun clear(workName: String) {
            calls.add("clear")
            super.clear(workName)
        }
    }

    private fun smsItems(count: Int): List<ContentValues> = (0 until count).map {
        ContentValues().apply {
            put("date", SmsFixture.D + it * 1000L)
            put("address", "+1555081100$it")
            put("body", "u081 item $it")
            put("type", SmsFixture.INBOX)
            put("read", 1)
        }
    }

    private fun failingCheckSettings() =
        RecordingTransport().apply { onCheckSettings = { throw MailException("u081 checkSettings") } }

    private suspend fun CoroutineScope.assertRetries(attempt: Int, factory: MailTransportFactory, mailLine: String, level: Int) {
        ShadowLog.clear()
        val run = RetryCapRun()
        runToEnd(run, worker(attempt, factory))
        assertWithMessage("end of the run at attempt $attempt").that(run.end).isEqualTo("retry")
        assertWithMessage("entries about the cap at attempt $attempt").that(capLines()).isEmpty()
        assertWithMessage("MailException entries at attempt $attempt").that(appLines(mailLine).map { it.type })
            .containsExactly(level)
    }

    private fun assertP4GivesUp(attempt: Int) = runBlocking<Unit> {
        val run = RetryCapRun()
        val transport = failingCheckSettings()
        runToEnd(run, worker(attempt, MailTransportFactory { transport }))
        assertGivenUp(run, "RestoreWorker", attempt)
        assertWithMessage("checkSettings calls").that(transport.count("checkSettings")).isEqualTo(1)
        assertWorkedFirst(attempt, P4_LINE, Log.ERROR)
    }

    /** The run started as usual and met its MailException before it gave up. */
    private fun assertWorkedFirst(attempt: Int, mailLine: String, level: Int) {
        assertWithMessage("starting entries").that(appLines(startingLine(attempt))).hasSize(1)
        assertWithMessage("MailException entries").that(appLines(mailLine).map { it.type }).containsExactly(level)
    }

    private fun startingLine(attempt: Int) = "RestoreWorker.doWork: starting restore, attempt=$attempt"

    private fun worker(attempt: Int, transportFactory: MailTransportFactory): RestoreWorker {
        val factory = object : WorkerFactory() {
            override fun createWorker(appContext: Context, workerClassName: String,
                                      workerParameters: WorkerParameters): ListenableWorker? {
                if (workerClassName != RestoreWorker::class.java.name) return null
                val prefs = Preferences(appContext)
                val authPrefs = AuthPreferences(appContext)
                return RestoreWorker(appContext, workerParameters, prefs, authPrefs, transportFactory,
                    checkpoints, RestoreInsertInterceptor.NoOp, ContactAccessor(),
                    WorkerEngineFactory(appContext, prefs, authPrefs))
            }
        }
        return TestListenableWorkerBuilder<RestoreWorker>(context)
            .setWorkerFactory(factory)
            .setRunAttemptCount(attempt)
            .build()
    }

    private companion object {
        const val P3_LINE = "RestoreWorker: MailException — retrying"
        const val P4_LINE = "RestoreWorker: MailException"
        val FAILING_FACTORY = MailTransportFactory { throw MailException("u081 transport factory") }
    }
}
```

**Does the newer test toolchain matter?** The tests use no Mockito. They use `TestListenableWorkerBuilder` (attempt number
always set), `ShadowLog.getLogsForTag` and `clear`, `RuntimeEnvironment.application` and `@Config(sdk = [29])`, all of which
the existing worker tests already use; story U-071 must keep those green. WorkManager stays 2.9.1 until story U-073.

### 3.6 New file `$TL/u081_check.py`

`text` counts every anchor. `cases` compares a run's failing set with table 4.8, and in the red run also the reason of each
failure. A missing file is reported and is a mismatch; it proves nothing about that file's content.

```python
"""U-081 checks. From the repository root:
  python -I -X utf8 u081_check.py text start|end        every anchor of the plan, counted in the working tree
  python -I -X utf8 u081_check.py cases <id> <results>  the failing set of one run against plan table 4.8
Exit 0 only when everything matches. Line endings are normalised before counting. A file that is not
there is reported as MISSING and counts as a mismatch: nothing was checked in it."""
import os, re, sys
import xml.etree.ElementTree as ET

S = 'app/src/main/java/com/zegoggles/smssync/'
T = 'app/src/test/java/com/zegoggles/smssync/service/'
BW, RW, WR = S + 'service/BackupWorker.kt', S + 'service/RestoreWorker.kt', S + 'service/WorkerRetry.kt'
WC, SC = S + 'service/WorkerCancellation.kt', S + 'scheduler/WorkManagerScheduler.kt'
IT, FX, CP = T + 'BackupWorkerIntegrationTest.kt', T + 'LateVisibleSmsFixtures.kt', T + 'RestoreWorkerCheckpointTest.kt'
NEW_FILES = [WR, T + 'RetryCapFixtures.kt', T + 'BackupWorkerRetryCapTest.kt', T + 'RestoreWorkerRetryCapTest.kt']
CATCH_ALL, CATCH_SEC = '        } catch (e: Exception) {\n', '        } catch (e: SecurityException) {\n'
# (name, file, text, count at start, count at the end); a text that starts and ends with \n is a whole line
ANCHORS = [
    ('E-1 old', BW, 'import com.zegoggles.smssync.scheduler.WorkManagerScheduler\n', 1, 0),
    ('E-2 old', BW, ' * §INV-3, the 300s cap is enforced at the worker: once effective exponential backoff would\n', 1, 0),
    ('E-2 new', BW, ' * §INV-3 (v5), the 300s cap is applied where a run asks for a retry and never refuses a start:\n', 0, 1),
    ('E-3 old', BW, '        val runAttempt = runAttemptCount\n        if (runAttempt > 0) {\n', 1, 0),
    ('E-3 new', BW, '\n        val runAttempt = runAttemptCount\n\n        val ctx = applicationContext\n', 0, 1),
    ('E-4 old', BW, '            Result.retry()\n' + CATCH_ALL, 1, 0),
    ('E-4 new', BW, '            retryOrGiveUp(TAG, "BackupWorker")\n' + CATCH_ALL, 0, 1),
    ('E-5 old', BW, '            Result.retry()\n' + CATCH_SEC, 1, 0),
    ('E-5 new', BW, '            retryOrGiveUp(TAG, "BackupWorker")\n' + CATCH_SEC, 0, 1),
    ('E-6 old', RW, '        val runAttempt = runAttemptCount\n        if (runAttempt > 0) {\n', 1, 0),
    ('E-6 new', RW, '\n        val runAttempt = runAttemptCount\n\n        val ctx = applicationContext\n', 0, 1),
    ('E-7 old', RW, '            Result.retry()\n' + CATCH_ALL, 1, 0),
    ('E-7 new', RW, '            retryOrGiveUp(TAG, "RestoreWorker")\n' + CATCH_ALL, 0, 1),
    ('E-8 old', RW, '\n            return Result.retry()\n', 1, 0),
    ('E-8 new', RW, '\n            return retryOrGiveUp(TAG, "RestoreWorker")\n', 0, 1),
    ('E-9 old', IT, '        // Transport is irrelevant; cap check runs before any transport call\n', 1, 0),
    ('E-9 new', IT, '        // All backup types off: getEnabledBackupTypes() throws MailException, so the run asks for a retry\n', 0, 1),
    ('retry BW', BW, 'Result.retry()', 2, 0), ('retry RW', RW, 'Result.retry()', 2, 0),
    ('reason BW', BW, 'backoff_cap_exceeded', 1, 0), ('reason RW', RW, 'backoff_cap_exceeded', 1, 0),
    ('key BW', BW, 'const val KEY_FAILURE_REASON = "failure_reason"', 1, 1),
    ('key RW', RW, 'const val KEY_FAILURE_REASON = "failure_reason"', 1, 1),
    ('RW import', RW, 'import com.zegoggles.smssync.scheduler.WorkManagerScheduler\n', 1, 1),
    ('start line BW', BW, 'Log.d(TAG, "BackupWorker.doWork: starting backup, type=$backupType, attempt=$runAttempt")', 1, 1),
    ('start line RW', RW, 'Log.d(TAG, "RestoreWorker.doWork: starting restore, attempt=$runAttempt")', 1, 1),
    ('mail line BW', BW, 'Log.w(TAG, "BackupWorker: MailException — retrying", e)', 2, 2),
    ('mail line P3', RW, 'Log.w(TAG, "RestoreWorker: MailException — retrying", e)', 1, 1),
    ('mail line P4', RW, 'Log.e(TAG, "RestoreWorker: MailException", e)\n            updateAllThreadsIfAnySmsRestored(ctx)\n', 1, 1),
    ('AC-12 BW', BW, 'rethrowIfCancelled(', 1, 1), ('AC-12 RW', RW, 'rethrowIfCancelled(', 4, 4),
    ('AC-12 first BW', BW, CATCH_ALL + '            rethrowIfCancelled(e, TAG, "BackupWorker", logCancel = true)\n', 1, 1),
    ('AC-12 first RW', RW, CATCH_ALL + '            rethrowIfCancelled(e, TAG, "RestoreWorker", logCancel = true)\n', 1, 1),
    ('AC-12 ISE RW', RW, 'catch (e: IllegalStateException) {\n            rethrowIfCancelled(e, TAG, "RestoreWorker.', 3, 3),
    ('M-1 BW', BW, '\n                currentCoroutineContext().ensureActive()\n', 1, 1),
    ('M-2 RW', RW, '\n                    currentCoroutineContext().ensureActive()\n\n                    val item = msgs[currentRestoredItem]\n', 1, 1),
    ('M-L11', BW, '\n        val confirmedMaxDate: Long = transport.appendMessages(folder, result)\n', 1, 1),
    ('M-L20', BW, '\n                    if (cursor.type == DataType.SMS) {\n', 1, 1),
    ('M-L22', BW, '\n                if (type == DataType.SMS) {\n', 1, 1),
    ('constant 30', SC, 'const val BACKOFF_INITIAL_SECS = 30L\n', 1, 1),
    ('constant 300', SC, 'const val BACKOFF_MAX_SECS = 300L\n', 1, 1),
    ('U-074 helper', WC, 'internal suspend fun rethrowIfCancelled(e: Exception, tag: String, site: String, logCancel: Boolean = false) {\n', 1, 1),
    ('FX harness', FX, 'internal class LateSmsHarness(val context: Context) {\n', 1, 1),
    ('FX sms', FX, '    val sms = ProviderDouble(DataType.SMS)\n', 1, 1),
    ('FX transport', FX, 'internal class RecordingTransport : MailTransport {\n', 1, 1),
    ('FX hooks', FX, '    var onCheckSettings: (() -> Unit)? = null\n    var onOpenFolder: (() -> Unit)? = null\n    var beforeAppend: (() -> Unit)? = null\n    var afterAppendRecorded: (() -> Unit)? = null\n', 1, 1),
    ('FX items', FX, '    var restoreItems: List<ContentValues> = emptyList()\n', 1, 1),
    ('FX store', CP, 'open class InMemoryCheckpointStore : RestoreCheckpointStore {\n', 1, 1),
]

P = 'com.zegoggles.smssync.service.'
B, R = 'BackupWorkerRetryCapTest.', 'RestoreWorkerRetryCapTest.'
BT, RT = 'BackupWorkerTest.', 'RestoreWorkerTest.'
BI, RI = 'BackupWorkerIntegrationTest.', 'RestoreWorkerIntegrationTest.'
BC, BL = 'BackupWorkerCancelledRunTest.', 'BackupWorkerLoopCancellationTest.'
S4, S10, S64 = (B + 'start_afterManyAttempts_backsUp_attempt' + n for n in ('4', '10', '64'))
W1, W2 = (B + 'ownRetry_withinCap_retries_p' + n for n in '12')
P14, P164, P24, P264 = (B + 'ownRetry_beyondCap_fails_p' + n for n in ('1_attempt4', '1_attempt64', '2_attempt4', '2_attempt64'))
STOP, CB = B + 'stoppedRun_thenAttempt4_continuesAboveTheWatermark', B + 'cancelledRun_atAttempt4_endsCancelled'
SR = R + 'start_afterManyAttempts_restores'
W3, W4 = (R + 'ownRetry_withinCap_retries_p' + n for n in '34')
P34, P364, P44, P464 = (R + 'ownRetry_beyondCap_fails_p' + n for n in ('3_attempt4', '3_attempt64', '4_attempt4', '4_attempt64'))
CR = R + 'cancelledRun_atAttempt4_endsCancelled'
NEW = {S4, S10, S64, W1, W2, P14, P164, P24, P264, STOP, CB, SR, W3, W4, P34, P364, P44, P464, CR}
BT4, BT3 = BT + 'inv3_backoffCap_atAttempt4_returnsFailure', BT + 'inv3_backoffCap_atAttempt3_doesNotCapYet'
RT4, RT3 = RT + 'inv3_backoffCap_atAttempt4_returnsFailure', RT + 'inv3_backoffCap_atAttempt3_doesNotCapYet'
BI4, RI4 = BI + 'doWork_backoffCapExceeded_returnsFailureWithReason', RI + 'doWork_backoffCapExceeded_returnsFailureWithReason'
B1 = BC + 'doWork_cancelledDuringSecondAppend_endsCancelledWithoutErrorLine'
B2 = BC + 'doWork_cancellationThrownByAppend_endsCancelled'
B6 = BC + 'doWork_realExceptionWhileCancelled_endsCancelledWithOneWarning'
L1 = BL + 'backupCursors_cancelledAfterSecondAppend_stopsAtNextPass'
L2 = RI + 'doWork_imapRestore_cancelledDuringSecondImport_stopsAtNextPass'
R1 = RI + 'doWork_imapRestore_cancelledDuringSecondImport_endsCancelledWithoutErrorLine'
R2 = RI + 'doWork_imapRestore_cancellationFromCheckSettings_endsCancelled'
R3 = RI + 'doWork_imapRestore_cancellationFromImport_endsCancelled'
R4 = RI + 'doWork_imapRestore_cancellationFromTransportFactory_endsCancelled'
R8 = RI + 'doWork_imapRestore_realExceptionWhileCancelled_endsCancelledWithOneWarning'
KNOWN = NEW | {BT4, BT3, RT4, RT3, BI4, RI4, B1, B2, B6, L1, L2, R1, R2, R3, R4, R8}
SETS = {
    'RED': {S4, S10, P164, P24, P264, STOP, CB, SR, P364, P44, P464, CR},
    'OLD': {BI4}, 'GREEN': set(),
    'M-R1': {S4, S10, P24, STOP, CB}, 'M-R2': {SR, P44, CR},
    'M-R3': {P14, P164, BT4, BI4}, 'M-R4': {P24, P264}, 'M-R5': {P34, P364, RT4, RI4}, 'M-R6': {P44, P464},
    'M-R7': {P164, P264, P364, P464}, 'M-R8': {W1, W2, W3, W4, BT3, RT3},
    'M-R9': {P14, P164, P24, P264, P34, P364, P44, P464},
    'M-R10': {CB}, 'M-R11': {CR}, 'M-R12': {P14, P24, P34, P44, BT4, BI4, RT4, RI4},
    'M-R13': {S4, S10, S64, P164, P24, P264, STOP, CB},
    'M-C1': {B1, B2, B6, STOP, CB}, 'M-C2': {R1, R2, R3, R4, R8, CR},
    'M-1b': {L1, B1, STOP, CB}, 'M-2b': {L2, R1, CR},
}
TWO = ['BackupWorkerRetryCapTest', 'RestoreWorkerRetryCapTest']
EIGHT = TWO + [c[:-1] for c in (BT, BI, RT, RI, BC, BL)]
CLASSES = {'RED': TWO, 'OLD': TWO + ['BackupWorkerIntegrationTest']}      # every other run: the eight classes
REFUSED, CALLS, PLAIN = r'backoff_cap_exceeded', r'checkSettings calls', r'end of the run at attempt 64.*retry'
REASONS = {'RED': dict([(t, REFUSED) for t in (S4, S10, STOP, CB, SR, CR)] + [(t, CALLS) for t in (P24, P44)]
                       + [(t, PLAIN) for t in (P164, P264, P364, P464)]),
           'OLD': {BI4: r'Success'}}


def text(mode):
    bad = 0
    for name, path, needle, *counts in ANCHORS:
        want = counts[mode == 'end']
        if not os.path.isfile(path):
            bad += 1
            print(f'BAD {name} MISSING {path}')
            continue
        with open(path, encoding='utf-8', newline='') as f:
            found = f.read().replace('\r\n', '\n').count(needle)
        bad += found != want
        print(f"{'ok ' if found == want else 'BAD'} {name} found={found} expected={want} {path}")
    for p in NEW_FILES:
        there, want = os.path.isfile(p), mode == 'end'
        bad += there != want
        print(f"{'ok ' if there == want else 'BAD'} exists={there} expected={want} {p}")
    print(f'RESULT mode={mode} mismatches={bad}')
    return bad == 0


def cases(run, results):
    failed, seen, bad = set(), set(), []
    for c in CLASSES.get(run, EIGHT):
        path = os.path.join(results, f'TEST-{P}{c}.xml')
        if not os.path.isfile(path):
            bad.append(f'class did not run: {c}')
            continue
        for tc in ET.parse(path).getroot().iter('testcase'):
            name = f"{c}.{tc.get('name')}"
            seen.add(name)
            el = next((e for e in (tc.find('failure'), tc.find('error'), tc.find('skipped')) if e is not None), None)
            if el is None:
                continue
            failed.add(name)
            message = ' / '.join((el.get('message') or '').split('\n'))[:300]
            print(f"FAIL {name} [{el.get('type')}] {message}")
            want = REASONS.get(run, {}).get(name)
            if want and not re.search(want, message):
                bad.append(f'failed for another reason: {name}')
    due = {n for n in KNOWN if n.split('.')[0] in CLASSES.get(run, EIGHT)}
    bad += [f'not run: {n}' for n in sorted(due - seen)]
    bad += [f'unknown test in a new class: {n}' for n in sorted(seen - NEW) if n.startswith((B, R))]
    bad += [f'expected to fail, passed: {n}' for n in sorted(SETS[run] - failed)]
    bad += [f'failed, not expected: {n}' for n in sorted(failed - SETS[run])]
    for b in bad:
        print('BAD ' + b)
    print(f"RESULT run={run} cases={len(seen)} failed={len(failed)} expected={len(SETS[run])} {'DOES NOT MATCH' if bad else 'matches'}")
    return not bad


if __name__ == '__main__':
    a = sys.argv[1:]
    if len(a) == 2 and a[0] == 'text' and a[1] in ('start', 'end'):
        sys.exit(0 if text(a[1]) else 1)
    if len(a) == 3 and a[0] == 'cases' and a[1] in SETS:
        sys.exit(0 if cases(a[1], a[2]) else 1)
    sys.exit(__doc__)
```

## 4. Steps

### 4.0 Conventions: this block opens every shell call

```bash
unset MSYS_NO_PATHCONV          # from the repository root
W=sdlc/artifacts/build/sprints/sprint-025/U-081; E=$W/evidence; M=$E/mutations; TL=$E/tools
T=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools          # read-only: sanitize.py, junit_totals.py, jacoco_pkgs.py
U69T=sdlc/artifacts/build/sprints/sprint-024/U-069/evidence/tools       # read-only: jacoco_classes.py
MS=app/src/main/java/com/zegoggles/smssync/service; TS=app/src/test/java/com/zegoggles/smssync/service
BW=$MS/BackupWorker.kt; RW=$MS/RestoreWorker.kt; WR=$MS/WorkerRetry.kt; IT=$TS/BackupWorkerIntegrationTest.kt
CN=sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md
R=app/build/test-results/testDebugUnitTest; JX=app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml
P=com.zegoggles.smssync.service
TWO="--tests $P.BackupWorkerRetryCapTest --tests $P.RestoreWorkerRetryCapTest"
EIGHT="$TWO --tests $P.BackupWorkerTest --tests $P.BackupWorkerIntegrationTest --tests $P.RestoreWorkerTest --tests $P.RestoreWorkerIntegrationTest --tests $P.BackupWorkerCancelledRunTest --tests $P.BackupWorkerLoopCancellationTest"
REG="--tests $P.BackupWorkerForegroundTest --tests $P.RestoreWorkerForegroundTest --tests $P.BackupWorkerWatermarkTest --tests $P.RestoreWorkerCheckpointTest --tests $P.LateVisibleSms* --tests $P.SmsBackupRecordSizeTest --tests $P.SmsBinaryColumnTest"
WORK="<a u081-work folder in the developer's own session scratch folder>"   # raw logs, pristine copies; never named in a repository file
L=$WORK/logs; set -f   # set -f: the * in REG must reach Gradle
gate() { rm -rf "$R" "$JX"; ./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport > "$L/$1.log" 2>&1; echo "exit=$?" >> "$L/$1.log"; tail -n 1 "$L/$1.log"; }
tests() { n=$1; shift; rm -rf "$R"; ./gradlew --console=plain :app:testDebugUnitTest "$@" > "$L/$n.log" 2>&1; echo "exit=$?" >> "$L/$n.log"; tail -n 1 "$L/$n.log"; }
cases() { rm -f "$L/$1-cases.log" "$2"; python -I -X utf8 $TL/u081_check.py cases "$1" $R > "$L/$1-cases.log"; echo "cases-exit=$?" >> "$L/$1-cases.log"; san "$L/$1-cases.log" "$2" && tail -n 2 "$2"; }
san() { [ -s "$1" ] || { echo "san: no input $1"; return 1; }; python -I -X utf8 $T/sanitize.py "$@"; }
clean() { for f in $BW $RW $WR; do [ -f "$f" ] || { echo "clean=NO missing $f"; return 1; }; done
  sha256sum -c --quiet "$WORK/pristine.sha256" || { echo "clean=NO sha"; return 1; }
  [ "$(git hash-object $BW $RW $WR)" = "$(cat "$WORK/pristine.blobs")" ] || { echo "clean=NO blob"; return 1; }
  [ "$(git status --porcelain --untracked-files=all -- app/src/main)" = "$(printf ' M %s\n M %s\n?? %s' $BW $RW $WR)" ] || { echo "clean=NO porcelain"; return 1; }
  echo "clean=yes"; }
back() { cp "$WORK/pristine/$(basename "$1")" "$1" && clean; }
GF='^(BUILD |FAILURE|> Task :app:(assemble|test|jacoco|lintVital|compile)|exit=)|tests completed|FAILED$|^e: |error:'
```

- Git's warning "LF will be replaced by CRLF" is expected and harmless.
- Each Gradle call runs alone, in the foreground, with a tool timeout of 600000 ms. If the harness moves it to the
  background, wait for the notice and start nothing else. A log whose last line is not `exit=<n>` is a cut-off run (row D9).
- `tests` and `gate` delete the old results first, so `cases` can never read an earlier run.
- The production change is uncommitted during the injections. So restores come from pristine copies, not from HEAD, and the
  porcelain line that proves them is the exact list of this story's three files, not an empty one.

### I0 — Start state and baseline

1. `mkdir -p "$L" "$WORK/pristine" $M $TL`; write 3.6; `git hash-object $TL/u081_check.py` equals its blob (row D4).
2. Run, then `san "$L/I0-start.log" $E/I0-start.txt`:
   ```bash
   { date -u +%Y-%m-%dT%H:%M:%SZ; git rev-parse HEAD; git merge-base --is-ancestor 9a455b6b HEAD; echo "plan-head-ancestor-exit=$?"
   for s in 024/U-075 025/U-074 025/U-079 025/U-071 025/U-072 025/U-076 025/U-077 025/U-078; do git show "HEAD:$(git ls-files "sdlc/artifacts/build/sprints/sprint-$s-*.md")" | grep -m1 '^status' | sed "s|^|$s |"; done
   git log --oneline 9a455b6b..HEAD -- $BW $RW $IT; echo "worker-commits-end"
   git show HEAD:$CN | grep -m1 '^status'; git show HEAD:$CN | grep -c 'K-3, until story U-081 (BUG-030)'; git show HEAD:$CN | grep -c 'The cap never refuses a start\.'
   git status --porcelain --untracked-files=all -- app k9mail-vendored build.gradle settings.gradle gradle; echo "porcelain-end"
   python -I -X utf8 $TL/u081_check.py text start; echo "text-exit=$?"
   git rev-parse HEAD:$BW HEAD:$RW HEAD:$IT; git ls-files --eol $BW $RW $IT
   git grep -n "Result.retry()" HEAD -- app/src/main; git grep -n "backoff_cap_exceeded" HEAD -- app/src/main
   for f in $BW $RW; do git show HEAD:$f | grep -c "rethrowIfCancelled("; done
   git grep -h "@Test" HEAD -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"
   ./gradlew --status; } > "$L/I0-start.log" 2>&1
   ```
   Expected: ancestor exit 0; eight times `status: done`; no worker commit; `status: approved`, `1`, `1`; nothing before
   `porcelain-end`; `RESULT mode=start mismatches=0`, `text-exit=0`; the start blobs of section 3; four retry lines and two
   reason lines; `1` and `4`; the count, recorded as `C0` with the commit id (881 on the planning day; **not a condition**); no
   daemon `BUSY`. Save `git rev-parse HEAD > "$WORK/start.txt"`; later calls use `START=$(cat "$WORK/start.txt")`. Rows D1 to D3.
3. `gate I0-gate`, then
   ```bash
   san "$L/I0-gate.log" $E/I0-gate.txt --grep "$GF"
   python -I -X utf8 $T/junit_totals.py $R > $E/I0-junit-totals.txt; python -I -X utf8 $T/jacoco_pkgs.py $JX > $E/I0-jacoco-packages.txt
   python -I -X utf8 $U69T/jacoco_classes.py $JX com/zegoggles/smssync/service > "$L/I0-classes.log"; grep -E 'service\.(BackupWorker|RestoreWorker|WorkerRetryKt) |^PACKAGE' "$L/I0-classes.log" > $E/I0-service-classes.txt; cat $E/I0-junit-totals.txt $E/I0-service-classes.txt
   ```
   Expected `exit=0`, failures and errors 0, `tests=T0`, `skipped=S0` (at most 2). Record them. Row D5.

### I1 — Failing first (AC-8; no production edit)

1. Write 3.3, 3.4 and 3.5; their blobs match; `git status --porcelain --untracked-files=all -- app` lists exactly these three as `??`.
2. `tests I1-red $TWO` (expected `exit=1`), then `cases RED $E/I1-red.txt`.
   Expected `RESULT run=RED cases=19 failed=12 expected=12 matches`, `cases-exit=0`. The tool also checks each reason: six
   refused starts, two missing `checkSettings` calls, four plain retries. Row D6.

### I2 — The fix

1. Write 3.1; apply E-1 to E-8 with the Edit tool. `git hash-object $BW $RW $WR` gives the three end blobs. Row D4.
2. **The old test before its change** (story verification step 4): `tests I2-old $TWO --tests $P.BackupWorkerIntegrationTest`
   (expected `exit=1`), `cases OLD $E/I2-old.txt`. Expected exactly one failure, `doWork_backoffCapExceeded_returnsFailureWithReason`,
   because the run now succeeds. Row D7.
3. Apply E-9. Then, with `START=$(cat "$WORK/start.txt")`:
   ```bash
   { python -I -X utf8 $TL/u081_check.py text end; echo "text-exit=$?"; git hash-object $BW $RW $WR $IT; git diff --numstat $START -- app
   git status --porcelain --untracked-files=all -- app; } > "$L/I2-checks.log" 2>&1; san "$L/I2-checks.log" $E/I2-checks.txt; cat $E/I2-checks.txt
   ```
   Expected `mismatches=0`, the blobs and numstat of section 3, three ` M` and four `??` lines. Row D4.
4. `tests I2-green $EIGHT $REG` (expected `exit=0`), `cases GREEN $E/I2-green.txt`, `python -I -X utf8 $T/junit_totals.py $R >> $E/I2-green.txt`.
   Expected `failed=0 … matches`; failures 0, errors 0. Row D7.

### I3 — Pristine copies

```bash
cp $BW $RW $WR "$WORK/pristine/" && sha256sum $BW $RW $WR > "$WORK/pristine.sha256" && git hash-object -w $BW $RW $WR > "$WORK/pristine.blobs"; cat "$WORK/pristine.sha256" "$WORK/pristine.blobs"; clean
```
Expected `clean=yes`. Hashes and blobs go into the header of `$E/mutation-log.md`.

### I4 — Seventeen failure injections, in the order of table 4.8

### I5 — End

1. `clean` gives `clean=yes`. Then:
   ```bash
   ML=$E/mutation-log.md; r2=$(grep -c '^### [^ ]*-r2 APPLYING ' $ML); echo "repeats=$r2 due=$((17 + r2)) applied=$(grep -c '^### .* APPLYING ' $ML) restored=$(grep -c '^- restored: ' $ML) detected=$(grep -c '^- verdict: detected$' $ML)"
   ```
   Expected: `applied` and `restored` equal `due`, which is 17 plus the number of `-r2` entries (ruling 118), and `detected=17`. Row D8.
2. `gate I5-gate`; evidence as at I0 with the prefix `I5-`. Expected `exit=0`; `tests=T0 + 19`; failures 0; skipped not above
   `S0`. **Coverage of the production files:** `BackupWorker` and `RestoreWorker` with `missed` not above I0's; the helper
   with at most 1 line missed (0 expected; none of its calls always throws). The helper is found by its **source file**, not by
   an expected class name (`WorkerRetryKt` is Kotlin's rule, recalled):
   ```bash
   python -I -X utf8 -c "import sys, xml.etree.ElementTree as ET; [print('HELPER', c.get('name'), *('covered=%s missed=%s' % (k.get('covered'), k.get('missed')) for k in c.findall('counter') if k.get('type') == 'LINE')) for c in ET.parse(sys.argv[1]).getroot().iter('class') if c.get('sourcefilename') == 'WorkerRetry.kt']" $JX > $E/I5-helper-class.txt; echo "helper-exit=$? classes=$(grep -c '^HELPER ' $E/I5-helper-class.txt)"; cat $E/I5-helper-class.txt
   ```
   Expected `helper-exit=0 classes=1`. `classes=0` means that no class of `WorkerRetry.kt` is in the report: stop (D5). A missed line is named with the test or
   injection that shows it is exercised. The package figure also counts test classes and is only recorded (ruling 121). Row D5.
3. Final checks:
   ```bash
   START=$(cat "$WORK/start.txt")
   { python -I -X utf8 $TL/u081_check.py text end; echo "text-exit=$?"; clean
   git hash-object $BW $RW $WR $IT $TS/RetryCapFixtures.kt $TS/BackupWorkerRetryCapTest.kt $TS/RestoreWorkerRetryCapTest.kt
   git status --porcelain --untracked-files=all -- app
   git diff --name-only $START -- app/src/test; echo "changed-tests-end"
   git diff --name-only $START -- build.gradle app/build.gradle k9mail-vendored settings.gradle gradle sdlc/artifacts/design sdlc/artifacts/requirements; echo "must-be-empty-end"
   git log --oneline $START..HEAD -- app k9mail-vendored build.gradle settings.gradle gradle; echo "no-commit-end"
   git grep --untracked -n "Result.retry()" -- app/src/main; git grep --untracked -n "retryOrGiveUp(" -- app/src/main
   git grep --untracked -n -e "@Ignore" -- $TS/RetryCapFixtures.kt $TS/BackupWorkerRetryCapTest.kt $TS/RestoreWorkerRetryCapTest.kt; echo "ignore-exit=$?"
   git grep --untracked -h "@Test" -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"; } > "$L/I5-final.log" 2>&1
   san "$L/I5-final.log" $E/I5-final-checks.txt; cat $E/I5-final-checks.txt
   ```
   Expected: `mismatches=0`; `clean=yes`; the seven blobs; three ` M`, four `??`; one changed test file (`$IT`); two empty
   lists; **one** retry line, in `$WR` (IC-1); five helper lines: the definition and P1 to P4 (IC-2); `ignore-exit=1`;
   `C0 + 19`. These are working-tree forms, and the log says so. Row D8.
4. Finish `$W/implementation-log.md`: `START`, `C0`, `T0`, `S0`; the 19 tests with their labels (5.1); P-1 to P-3; AC-15 as
   "not run: not required" with the reason (section 6.1); the reading of the contract (table 8.1).
5. Hygiene scan, last: `grep -rnE '[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+\.[A-Za-z]{2,}|Users[/\\]|AppData' $W/implementation-log.md $E; echo "scan-exit=$?"` gives `scan-exit=1`. Row D13.

### 4.8 Injection protocol and table

Header of `$E/mutation-log.md`: this protocol in a few lines, `START`, the hashes and blobs of I3, and the recovery note:
"An entry with `APPLYING` and no `restored` line: nothing else runs until `back <file>` prints `clean=yes`. If the pristine
copy is lost, write the file from its blob: `git cat-file --filters --path=<path> <blob> > <path>` where I0 or I3 showed a
CRLF working copy, `git cat-file blob <blob> > <path>` where it showed LF; then `clean`. Never `git checkout` or
`git restore`: they would remove the fix."

**Each entry:** (1) `clean`. (2) Write `### <id> APPLYING <date -u>` with the file, its `sha256sum`, the edit and the
expected failing set. (3) One Edit; `git hash-object <file>` equals the table's blob. (4) `tests <id> $EIGHT`, then
`cases <id> $M/<id>.txt`. (5) `back <file>` at once, whatever the result. (6) Append `- run: exit=<n>`, `- result: <RESULT
line>`, `- verdict: detected` (or
`- verdict: not conclusive`, row D12), and last `- restored: <date -u> clean=yes`. No injection is present at a gate, a review or a commit.

Every run covers the same eight classes; the failing set is complete over them. Tests are named by place and attempt
(`P2@64`); W1 to W4 are the within-cap tests; "cap tests" are the older tests at attempt 4 of the class named. B1, R1 and so on are story U-074's
names (its plan, 5.1); the full names of every set are in `u081_check.py`.

| Id | File | Edit | Blob while applied | Failing set |
|----|------|------|--------------------|-------------|
| M-R1 | `$BW` | the old check back at the start | `b5270cfb281ff9d6cedb82ce943a034557354199` | backup `start` @4 and @10, P2@4, `stoppedRun`, `cancelledRun`: 5 |
| M-R2 | `$RW` | the same in the restore | `e3a5e3f11409ed4309ff9d04d60a94073463ed2f` | restore `start`, P4@4, `cancelledRun`: 3 |
| M-R3 | `$BW` | plain retry at P1 | `1e416e6b9f2c19b4ff31aa7121b782a8d5f79be3` | P1@4, P1@64; cap tests of `BackupWorkerTest`, `BackupWorkerIntegrationTest`: 4 |
| M-R4 | `$BW` | plain retry at P2 | `0e15d03ff792f2f5c83d6a0aead3a03387306e37` | P2@4, P2@64: 2 |
| M-R5 | `$RW` | plain retry at P3 | `a09c572e87d8021e0603a27865f558b0005135e2` | P3@4, P3@64; cap tests of `RestoreWorkerTest`, `RestoreWorkerIntegrationTest`: 4 |
| M-R6 | `$RW` | plain retry at P4 | `47cde7cbdf07a269bfcd7b93123250798f339486` | P4@4, P4@64: 2 |
| M-R7 | `$WR` | no overflow guard | `95f38f7f911082e4e17b0d2b8d28b79fb6f61d32` | P1@64 to P4@64: 4 |
| M-R8 | `$WR` | the delay of the next attempt | `53a2837287b9288c10ba3089d2a63360b216209e` | W1 to W4; `…atAttempt3_doesNotCapYet` in both worker tests: 6 |
| M-R9 | `$WR` | no log line | `7ef3ee396c5f7a13746ff16a15f439e864cbbdc7` | P1 to P4 at @4 and @64: 8 |
| M-R10 | `$BW` | the cap before `rethrowIfCancelled` | `d70b96c08b2ac9ee0764d243f09f9b3b67582bf7` | backup `cancelledRun`: 1 |
| M-R11 | `$RW` | the same in the restore | `33fcd5971a4bb8a8b23c72c8e8311ba6d1bc2f48` | restore `cancelledRun`: 1 |
| M-R12 | `$WR` | the delay of the previous attempt | `e54609e2fd7b3822879641a1a18db968bcb46de0` | P1@4 to P4@4; the four older cap tests: 8 |
| M-R13 | `$BW` | a start check through the new helper | `bbc4ff6aafe664aa6699bc3bf9a0d429e916ce87` | backup `start` @4, @10, @64, P1@64, P2@4, P2@64, `stoppedRun`, `cancelledRun`: 8 |
| M-C1 | `$BW` | re-run, U-074: site 1 removed | `b58e85850dba858780aea135ea8024ce2624d873` | `stoppedRun`, backup `cancelledRun`; U-074 B1, B2, B6: 5 |
| M-C2 | `$RW` | re-run, U-074: site 2 removed | `be1999cc55869a65fd38b8860c22657fac3ea043` | restore `cancelledRun`; U-074 R1, R2, R3, R4, R8: 6 |
| M-1b | `$BW` | re-run, U-067: backup loop check off | `f329bbeb460b06039d9e8f5fcb5cc4a326275bc1` | `stoppedRun`, backup `cancelledRun`; U-067 backup loop test; U-074 B1: 4 |
| M-2b | `$RW` | re-run, U-067: restore loop check off | `85f0ee995f8910619c15fa5d6c8ddadd1f1888fa` | restore `cancelledRun`; U-067 restore loop test; U-074 R1: 3 |

**The edits as text** (each old text occurs once in the fixed file):

**M-R1**, `$BW`, old:
```kotlin
        val runAttempt = runAttemptCount
```
new:
```kotlin
        val runAttempt = runAttemptCount
        if (runAttempt > 0 && (30L shl runAttempt) > 300L) {
            Log.w(TAG, "BackupWorker: backoff cap exceeded at attempt $runAttempt")
            return Result.failure(workDataOf(KEY_FAILURE_REASON to "backoff_cap_exceeded"))
        }
```

**M-R2**, `$RW`, old:
```kotlin
        val runAttempt = runAttemptCount
```
new:
```kotlin
        val runAttempt = runAttemptCount
        if (runAttempt > 0 && (30L shl runAttempt) > 300L) {
            Log.w(TAG, "RestoreWorker: backoff cap exceeded at attempt $runAttempt")
            return Result.failure(workDataOf(KEY_FAILURE_REASON to "backoff_cap_exceeded"))
        }
```

**M-R3**, `$BW`, old:
```kotlin
            retryOrGiveUp(TAG, "BackupWorker")
        } catch (e: Exception) {
```
new:
```kotlin
            Result.retry()
        } catch (e: Exception) {
```

**M-R4**, `$BW`, old:
```kotlin
            retryOrGiveUp(TAG, "BackupWorker")
        } catch (e: SecurityException) {
```
new:
```kotlin
            Result.retry()
        } catch (e: SecurityException) {
```

**M-R5**, `$RW`, old:
```kotlin
            retryOrGiveUp(TAG, "RestoreWorker")
        } catch (e: Exception) {
```
new:
```kotlin
            Result.retry()
        } catch (e: Exception) {
```

**M-R6**, `$RW`, old:
```kotlin
            return retryOrGiveUp(TAG, "RestoreWorker")
```
new:
```kotlin
            return Result.retry()
```

**M-R7**, `$WR`, old:
```kotlin
runAttemptCount.coerceAtMost(MAX_SHIFT)
```
new:
```kotlin
runAttemptCount
```

**M-R8**, `$WR`, old:
```kotlin
runAttemptCount.coerceAtMost(MAX_SHIFT)
```
new:
```kotlin
(runAttemptCount + 1).coerceAtMost(MAX_SHIFT)
```

**M-R9**, `$WR`, old:
```kotlin
    Log.w(tag, "$site: backoff cap exceeded at attempt $runAttemptCount; " +
        "a retry would wait more than ${WorkManagerScheduler.BACKOFF_MAX_SECS}s, returning failure")
```
new: nothing (deleted with the line break).

**M-R10**, `$BW`, old:
```kotlin
            rethrowIfCancelled(e, TAG, "BackupWorker", logCancel = true)
```
new:
```kotlin
            if (runAttemptCount >= 4) return retryOrGiveUp(TAG, "BackupWorker")
            rethrowIfCancelled(e, TAG, "BackupWorker", logCancel = true)
```

**M-R11**, `$RW`, old:
```kotlin
            rethrowIfCancelled(e, TAG, "RestoreWorker", logCancel = true)
```
new:
```kotlin
            if (runAttemptCount >= 4) return retryOrGiveUp(TAG, "RestoreWorker")
            rethrowIfCancelled(e, TAG, "RestoreWorker", logCancel = true)
```

**M-R12**, `$WR`, old:
```kotlin
runAttemptCount.coerceAtMost(MAX_SHIFT)
```
new:
```kotlin
(runAttemptCount - 1).coerceAtMost(MAX_SHIFT)
```

**M-R13**, `$BW`, old:
```kotlin
        val runAttempt = runAttemptCount
```
new:
```kotlin
        val runAttempt = runAttemptCount
        if (runAttempt >= 4) return retryOrGiveUp(TAG, "BackupWorker")
```

**M-C1**, `$BW`, old:
```kotlin
            rethrowIfCancelled(e, TAG, "BackupWorker", logCancel = true)
```
new: nothing (deleted with the line break).

**M-C2**, `$RW`, old:
```kotlin
            rethrowIfCancelled(e, TAG, "RestoreWorker", logCancel = true)
```
new: nothing (deleted with the line break).

**M-1b**, `$BW`, old:
```kotlin
                currentCoroutineContext().ensureActive()
```
new:
```kotlin
                if (false) currentCoroutineContext().ensureActive()
```

**M-2b**, `$RW`, old:
```kotlin
                    currentCoroutineContext().ensureActive()

                    val item = msgs[currentRestoredItem]
```
new:
```kotlin
                    if (false) currentCoroutineContext().ensureActive()

                    val item = msgs[currentRestoredItem]
```

**A repeat after a lock-file failure** (D12) is an entry of its own with the heading `### <id>-r2 APPLYING …`: `tests <id>-r2 $EIGHT`,
then `cases <id> $M/<id>-r2.txt` (the set keeps the plain id). For a run outside the injections: `tests I1-red-r2 $TWO`, then
`cases RED $E/I1-red-r2.txt`, and so on.

**Notes**
- M-R1 to M-R9 are the story's. M-R10 to M-R13 are added: the cap before `rethrowIfCancelled` in each worker, the other
  off-by-one, and a start check that uses the new helper. Without M-R13 no injection would break
  `…backsUp_attempt64`, because the old check lets attempt 64 through (AC-9 asks that every new test fails at least once).
- M-R12 at attempt 0 shifts by −1, that is by 63: 30 becomes 0, and the retry is still returned. So W1 to W4 pass.
- Equivalent, not run: `<` for `<=`; another limit than 32 between 4 and 58.

**Earlier stories' mutations.** Their anchor lines are all unchanged (I0 and I5 count them), and so are the functions they
sit in, except `BackupWorker.doWork`, `RestoreWorker.doWork`, `fetchAndBackupItems` and `executeRestore`.

| Mutation | Decision |
|----------|----------|
| U-074 M-C1, M-C2 (the broad catch of each `doWork`, directly below P1 and P3) | **Re-run**: next to edited lines, and the new tests end there |
| U-067 M-1b, M-2b (the loop checks of the backup and the IMAP restore) | **Re-run**: AC-4 and AC-5 rest on them |
| U-067 M-1a, M-2a | Not re-run: they fail the same tests as M-1b and M-2b, and `coroutineContext` may no longer compile there after Kotlin 2.4.21 |
| U-067 M-3a, M-3b; U-074 M-C5 | Cannot be affected: `executeRestoreWithValues` is unchanged and never asks for a retry |
| U-074 M-C3, M-C4 | Cannot be affected: the `IllegalStateException` catches are unchanged; P4 is another branch of the same `try` |
| U-074 M-C6 to M-C11 | Cannot be affected: `WorkerCancellation.kt` and the cancel collector are unchanged |
| U-070 M-L11, M-L16a, M-L16b, M-L20, M-L22 | Cannot be affected: they change what is recorded, not what a run returns; lines unchanged |

## 5. Tests

### 5.1 The 19 new tests

| Test | Criterion | At the start commit |
|------|-----------|---------------------|
| Backup `start_afterManyAttempts_backsUp_attempt4`, `_attempt10` | AC-1, AC-6 | red: refused |
| Backup `start_afterManyAttempts_backsUp_attempt64` | AC-1 | guard |
| Restore `start_afterManyAttempts_restores` | AC-2, AC-6 | red: refused |
| `ownRetry_withinCap_retries_p1`, `_p2`, `_p3`, `_p4` (attempts 0 to 3 each) | AC-3, AC-6 | guard |
| `ownRetry_beyondCap_fails_p1_attempt4`, `_p3_attempt4` | AC-3, AC-6 | guard: same result and same beginning of the line |
| `ownRetry_beyondCap_fails_p2_attempt4`, `_p4_attempt4` | AC-3, AC-6 | red: `checkSettings` never called |
| `ownRetry_beyondCap_fails_p1_attempt64`, `_p2_`, `_p3_`, `_p4_attempt64` | AC-3, AC-6 | red: a plain retry |
| `stoppedRun_thenAttempt4_continuesAboveTheWatermark` | AC-4 | red: the second run is refused |
| `cancelledRun_atAttempt4_endsCancelled` (one per worker) | AC-5 | red: refused before the first append or import |

12 red, 7 guards, as the story labels them. `p1@4` and `p3@4` must stay guards, so they do not assert the `starting` line; the
tests at attempt 64 do. The restore test records the calls to the checkpoint store, because index 0 and "no checkpoint" are both 0.

### 5.2 Existing tests that touch the cap (`git grep` over `app/src/test` at `9a455b6b`)

| Test | After the fix | Change |
|------|---------------|--------|
| `BackupWorkerIntegrationTest.doWork_backoffCapExceeded_returnsFailureWithReason` (`:177`) | would fail: nothing fails in its run | **Setup and comment (E-9)**; its three assertions stay word for word |
| `BackupWorkerTest.inv3_backoffCap_atAttempt4_returnsFailure`, `RestoreWorkerTest.inv3_backoffCap_atAttempt4_returnsFailure`, `RestoreWorkerIntegrationTest.doWork_backoffCapExceeded_returnsFailureWithReason` | pass: their factory throws `MailException`, so the run asks for a retry | none |
| `BackupWorkerTest` and `RestoreWorkerTest`, `inv3_backoffCap_atAttempt3_doesNotCapYet` | pass | none |
| `BackupWorkerTest.inv3_backoffConstants_matchExpected`; `WorkManagerSchedulerTest` (three INV-3 tests); `BackupTriggerWorkerTest` | pass: constants and requests | none |

No test asserts the text of the old log line. No test is deleted or ignored.

### 5.3 Counts (REQ-MODERNIZATION-015 AC-13 as amended by CR-016)

The rule: the end count is "equal to that start count, plus the tests added, minus only the tests deleted under AC-7; each
added and each deleted test is listed by name", and "No fixed baseline is stated". Here: `C0 + 19`, `T0 + 19`, none deleted;
the changed test keeps its name and is not counted. At most 2 skipped.

### 5.4 Gradle runs: 22

Two gates (I0, I5), three test runs (red, old, green), 17 injections. `./gradlew --status` is not counted.

## 6. Criterion-to-Step Map

| Criterion | Met by |
|-----------|--------|
| AC-1, AC-2 | The `start_…` tests: I1, I2 |
| AC-3 | The `ownRetry_…` tests, one per place, within and beyond the cap |
| AC-4 | `stoppedRun_…` |
| AC-5 | `cancelledRun_…`, both; M-R10, M-R11, M-C1, M-C2, M-1b, M-2b |
| AC-6 | `assertGivenUp`, `appLines`, `capLines` in those tests; M-R9 |
| AC-7 | E-9; I2 steps 2 and 4; I5 step 3 (`changed-tests-end`) |
| AC-8 | I1; labels in the implementation log |
| AC-9 | I3, I4, `mutation-log.md` |
| AC-10 | I2 step 4 (`$REG`, `$EIGHT`); I5 gate |
| AC-11 | I2 step 3; I5 step 3; section 9 |
| AC-12 | `u081_check.py text`, rows `AC-12 …` and `M-L…`, at I0 and I5; section 9 |
| AC-13 | I0 step 2; I5 step 3; section 9 |
| AC-14 | I0 step 3; I5 steps 2 and 3; section 9 (committed range) |
| AC-15 | 6.1 |
| IC-1, IC-2 | I5 step 3; `:app:assembleDebug`; M-R3 to M-R6 |
| IC-3 | Table 8.1, read again at I5 step 4 |
| P-1, P-2, P-3 | L8 with I1; L9; I0 step 2 |

### 6.1 Device: not run (AC-15)

No step is planned for the orchestrator. What could be provoked on `Pixel_9_Pro` with the app's own state only:
- **A retry of its own: yes, in principle.** A manual backup against a server address that does not answer would ask for
  retries after 30, 60, 120 and 240 s and give up at attempt 4. That needs the account settings changed and put back, takes
  more than seven and a half minutes, and shows nothing the tests at P2 do not show.
- **A system stop: no.** A user-started run asks for the foreground. An automatic run would have to exceed its job time or lose
  its network, five times for the same work, without a system setting or airplane mode.

The QA record says "not run: not required", with this reason. If a later device log shows a start at attempt 4 or higher, it is kept.

## 7. Decision Table

| Row | Observation | What the developer does |
|-----|-------------|-------------------------|
| D1 | A story of I0 is not `done`; HEAD is not a descendant of `9a455b6b`; the contract is not `approved`, or K-3 or the INV-3 sentence is missing; an uncommitted change under the checked paths; four retry or two reason lines not found | Stop and report. Never stash or restore someone else's change |
| D2 | `text start` reports a mismatch or `MISSING`, or an old text is not found exactly once | Stop with the tool's output. The planner writes a re-anchoring amendment; the developer never adapts an anchor |
| D3 | A start blob differs although `text start` passes; or a daemon is `BUSY` | Blob: record it and continue; for that file the end blob and the injection blobs are then not predicted, while text, numstat, the one-place edit and the failing sets still apply, which is enough. If an earlier story touched a worker, say so in the report, so that the planner can supply new predicted blobs. `BUSY`: start nothing, report. An `IDLE` daemon is not a build in progress |
| D4 | A written file's blob or a check of I2 differs | Correct the file until it equals this plan. If the plan's text is the cause: stop and report |
| D5 | A gate fails; failures above 0; `S0` above 2; a count other than `T0 + 19`; more skipped tests; a worker with more missed lines than at I0; the helper with more than 1, or no class of `WorkerRetry.kt` in the report | Stop and report. No floor is lowered |
| D6 | The red run does not match: a red test passes, a guard fails, or another reason | Stop and report. A guard W2 or W4 that fails means place P2 or P4 is not reached (P-1): report it as a scope concern; add no seam |
| D7 | The old-test run or the green run does not match | Stop and report. Never change an assertion |
| D8 | `clean` does not print `clean=yes`, or a final check differs | Restore by the recovery note; a gate that ran on that tree is void; stop and report |
| D9 | A log without `exit=`; a killed process; a missing tool | Inside an injection first `back <file>`. Then stop and report. No rerun on a guess |
| D10 | An injection's blob or failing set does not match, or it does not compile | `back <file>` first. Then stop and report with the output |
| D11 | Gradle downloads a dependency | Not a stop if verification accepts it. A verification failure is always a stop (ruling 81) |
| D12 | A class fails before its first test with "Couldn't create lock file" (rulings 118 and 122) | Close the entry as not conclusive (`back <file>` first inside an injection) and repeat the run **once**, as its own run and entry (`-r2`, 4.8). A second time on the same run: stop. No setting is changed. In the final gate every class must run |
| D13 | The hygiene scan finds a line | Fix the file through `sanitize.py`; scan again |
| D14 | A code or build commit after `START` | Stop and report |
| D15 | A compiler warning about the unused `MAX_SHIFT` during M-R7 | Expected; continue |
| D16 | The Edit tool asks for a file to be read again after a restore | Read it and repeat the same edit |

## 8. Contracts, Risks, Scope Concerns

### 8.1 Contract CNTR-MODERNIZATION-004, version 5 (approved; read, not edited)

| Sentence of the contract | The code after this story |
|--------------------------|---------------------------|
| INV-3: "The effective retry delay MUST never exceed 300s." | Only the helper returns a retry (IC-1), and only up to 240 s |
| INV-3: "A start that resumes work the system stopped, or work whose process died, is not a retry." | No start is refused |
| INV-3: "Its wait is WorkManager's own, at most 5h after the last enqueue." | Not touched by the code; section 1.2, "What the fix does not solve" (b) |
| INV-3: "the 300s cap is re-imposed at the worker, at the point where a run asks for a retry … returns `Result.failure()` instead of `Result.retry()`. The cap never refuses a start." | P1 to P4 |
| Error Handling: "a run whose retry would be delayed by more than 300s returns `Result.failure()` instead (INV-3)" | The same |
| Error Handling: "Stops therefore lengthen the delay of a later retry and can bring it over the INV-3 cap, but no number of stops refuses a start. Accepted limit: …" | Section 1.2; the helper's KDoc |

**When X-4 may be applied.** X-4 deletes the line of item K-3. Its condition is met when this story is `done` after its reviews
and QA, and at its last commit `git grep -n "Result.retry()" <end> -- app/src/main` prints one line, in `WorkerRetry.kt`, 
`git grep -n "effectiveDelaySecs" <end> -- app/src/main` prints none, and `git grep -n "backoff_cap_exceeded" <end> -- app/src/main`
prints **two** lines, both in `WorkerRetry.kt` (one in the KDoc, one in the code; at the start commit there are also two, one
in each worker). The last search finds an old check that came back with its reason. Not before: until then K-3 describes the code. The list
itself stays while K-4 (story U-083) is open.

**Standards.** No requirement has `type: standard`. REQ-MODERNIZATION-005 AC-3(b) and the INV-3 row of DES-MODERNIZATION-005's
validation table ask for exactly the tests of 5.1. No conflict with an approved artifact was found.

### 8.2 Risks

| # | Risk | Likelihood / impact | Mitigation |
|---|------|---------------------|------------|
| R1 | An earlier story moves an old text | Low / low | I0; D2 |
| R2 | The new Kotlin does not compile (checked by reading only) | Low / low | Every construct has a precedent in the existing tests or workers; I1, I2; D4 |
| R3 | A failing set is wrong | Low / low | Derived twice (S5); D10 |
| R4 | Stops use up the app's own retries | Accepted | Rulings 93 and 119 |
| R5 | A run that kills its process every time is restarted without end | Very low / medium | Accepted (BUG-030, consequence 2) |
| R6 | A cap line in a device log is misread: as the end of the work although WorkManager had already stopped the run and ignored the result, or as harmless although the mail error came before the stop and the failure was applied (2.2) | Low / low | Device checks decide by WorkManager's own line (ruling 85); SC-1 |
| R7 | A later retry bypasses the helper | Low / medium | IC-1's search; the KDoc |
| R8 | An injection stays in the tree | Low / high | Write-ahead entry, `back`, `clean`, final blobs |
| R9 | Background noise in the log breaks an assertion | Low / low | Assertions match exact texts, or the words of the cap line, never "no warning at all" |

### 8.3 Scope concerns for the orchestrator (all accepted as recommended: ruling 129)

| # | Concern | Recommendation |
|---|---------|----------------|
| SC-1 | A stopped or cancelled run that ends in a `MailException` does reach the cap at attempt 4 or later and writes its line. If the stop was first, the result is ignored; if the mail error was first, it is applied (2.2). The brief says a stopped run must not reach it at all; the story and the contract accept it. A `rethrowIfCancelled` in the four typed catches would close it, but AC-12 fixes the number of calls and the contract keeps the mapping | Leave it; decide separately if a device log ever misleads |
| SC-2 | Comments outside the allowed files become imprecise: `WorkManagerScheduler.kt:51-55` ("by checking run attempt count"), `BackupWorkerIntegrationTest.kt:166` ("early-return branch"), `RestoreWorkerIntegrationTest.kt:110` and `:115-116` ("before calling any transport methods"). CR-018 names this story for the scheduler's KDoc, but AC-11 forbids the file | Give the scheduler's KDoc to story U-083, which edits that file, and the test comments to story U-084. Until then the heading above the changed test (`:166`) stays wrong; no effect on behaviour |
| SC-3 | Four injections and four re-runs more than the story lists, so 22 Gradle runs instead of about 14 | Accept; M-R13 is needed by AC-9 itself |
| SC-4 | A third new test file, `RetryCapFixtures.kt`, holds what both classes share. AC-7 allows new files | Accept |
| SC-5 | The story's frontmatter has `integration_contracts: []`, and its text cites version 4. The contract was read at version 5 | Add CNTR-MODERNIZATION-004 to the frontmatter |
| SC-6 | At attempt 4 the log says "MailException — retrying" and then "backoff cap exceeded". AC-6 keeps the first line | Leave it |

### 8.4 Observations outside this story

- A mail server lost in the middle of a restore ends the restore as finished; reported to the orchestrator, not handled here.

## 9. Files, Session, Hand-over

**For the orchestrator's commit** (the developer commits nothing): the seven files under `app/` of section 3;
`$W/implementation-log.md`; `$E/tools/u081_check.py`; `$E/I0-{start,gate,junit-totals,jacoco-packages,service-classes}.txt`;
`$E/I1-red.txt`; `$E/I2-{old,checks,green}.txt`; `$E/mutation-log.md`; `$M/*.txt` (17, plus one per repeat); `$E/I5-{gate,junit-totals,jacoco-packages,service-classes,helper-class,final-checks}.txt`.

**After the commit** (`END` = that commit; block 4.0 first). For the orchestrator, **before X-4 is applied**: X-4 edits a file
under `sdlc/artifacts/design`, which AC-14's search must show unchanged.
```bash
git diff --name-status $START $END -- app/src/main      # M BackupWorker.kt, M RestoreWorker.kt, A WorkerRetry.kt
git diff --name-status $START $END -- app/src/test      # M BackupWorkerIntegrationTest.kt and three A
git grep -n "Result.retry()" $END -- app/src/main       # one line, WorkerRetry.kt
git grep -n "effectiveDelaySecs" $END -- app/src/main; echo "old-check-exit=$?"      # no line, 1
git grep -n "backoff_cap_exceeded" $END -- app/src/main  # two lines, both WorkerRetry.kt
git diff --name-only $START $END -- build.gradle app/build.gradle k9mail-vendored settings.gradle gradle sdlc/artifacts/design sdlc/artifacts/requirements; echo "ac14-end"   # nothing before ac14-end
for f in $BW $RW; do for c in $START $END; do git show $c:$f | grep -c "rethrowIfCancelled("; done; done   # 1 1 4 4
for l in '        val confirmedMaxDate: Long = transport.appendMessages(folder, result)' '                    if (cursor.type == DataType.SMS) {' '                if (type == DataType.SMS) {'; do git show $END:$BW | grep -c -x -F -- "$l"; done   # 1 1 1
git grep -h "@Test" $END -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"               # C0 + 19
```

**One developer session.** Safe stopping points, never while Gradle runs: after I0, I1 or I3, between two injections, before
I5. On resuming: no commit under `app` since `START`, no open `APPLYING` entry, and `clean` prints `clean=yes`.

**Hand-over.** U-083: its rule goes directly above `val runAttempt = runAttemptCount`, and the start text of `$BW` is the end
blob of section 3. U-073: `BackupWorkerRetryCapTest` and `RestoreWorkerRetryCapTest` are the "retry-cap tests of U-081" of its
AC-23; `setBackoffForSystemInterruptions()` stays off. **U-073, one test to consider** (it raises WorkManager to 2.12.0): no test ties
the helper's arithmetic to the library's real delay. A worker returns a retry under the test WorkManager, and
`WorkInfo.nextScheduleTimeMillis` (public in 2.9.1, read) lies 30 s × 2^N after the return; it would notice a change of the formula.
Whether the test library lets the attempt number and the clock be controlled well enough is not verified.

**Constraints for the developer.** Gradle one run at a time; no device; no external `diff` or `cmp` (use
`git diff --no-index`, `git hash-object`, `sha256sum`); no `unzip` or `zipinfo`; edits only with Write and Edit, restores
only with `back`; no commit, stash, reset or checkout; no change to a build file, a floor or another test; no e-mail address,
host name, user name or profile path in a repository file; raw logs stay in `$WORK`; stop and report when a tool disappears
or a process is killed.

## 10. Self-Test of the Plan's Commands (ruling 73)

Run in Git Bash on this machine, in a scratch clone outside the repository (`git clone --shared`, `core.autocrlf=true`, checked
out at `9a455b6b`). The scripts stop if the current directory is inside the repository. The new files, the edits and block 4.0
were extracted from this plan. Gradle was replaced by a stub that writes constructed result files.

| # | Command as it stands in the plan | Input | Expected | Observed |
|---|----------------------------------|-------|----------|----------|
| S1 | `git hash-object` of the five new files (3.1, 3.3 to 3.6) | the fenced text of this file | the blobs of section 3 | equal, all five |
| S2 | E-1 to E-9 | the three files at `9a455b6b`, CRLF working copies | each old text once; end blobs; numstat `5 18`, `2 10`, `8 5` | as expected |
| S3 | `u081_check.py text start` and `text end` | the start tree; the fixed tree; `text start` on the fixed tree; an empty folder | exit 0; exit 0; exit 1; exit 1 with `MISSING` | as expected (25 and 48 mismatches in the last two) |
| S4 | The 17 edits of 4.8, each by the protocol: `clean`, edit, blob, `tests`, `cases`, `back` | the fixed tree; stub results with the expected set | old text once; `clean=NO` while applied; the listed blob; `matches`; `clean=yes` | as expected, 17 times |
| S5 | The expected sets, second derivation: a small model of both workers, the helper and 35 tests | the 20 sets of `u081_check.py` | equal; each of the 19 new tests fails under at least one injection | 20 of 20 equal; 19 of 19 hit |
| S6 | `cases RED` | right set; one extra failure; one missing; another reason; one class not run; no results | exit 0, then exit 1 five times | as expected |
| S7 | I0 step 2 | the clone; `./gradlew` a stub | the values of I0; five stories not yet `done` | as expected; count 881; U-071, U-072, U-076 to U-078 are not `done` today (row D1 would stop) |
| S8 | `gate`, `tests`, `san`, the I0 step 3 commands, `$EIGHT $REG` unquoted | stub | last line `exit=<n>`; `LateVisibleSms*` reaches Gradle unexpanded; class lines printed; `san` refuses a missing input | as expected |
| S9 | I2 step 3, I3 | the fixed tree | the listed values; `clean=yes` | as expected; git prints its LF/CRLF warning |
| S10 | Recovery: both `git cat-file` forms; `back`; `clean` | `$WR` missing (LF form); `$BW` damaged (CRLF form); `$RW` damaged; a stray file; a missing pristine copy | `clean=NO …` while wrong, `clean=yes` after; `back` fails without its copy | as expected |
| S11 | I5 steps 1 and 3; "After the commit"; the X-4 searches | the clone before and after a scratch commit | 17 and 17; one retry line; five helper lines; 881 + 19 = 900; `1 1 4 4`; `1 1 1`; no `effectiveDelaySecs` line | as expected |
| S12 | The hygiene scan | clean evidence; a file with a profile path | exit 1; a line and exit 0 | as expected |
| S13 | `javap -p -c` and the sources JAR | WorkManager 2.9.1 and 2.12.0, work-testing 2.9.1, unpacked with Python's `zipfile` | section 1.2, L7 | as stated there |
| S14 | (A1) I5 step 1, the counting line | logs with 17 entries; with one more, not conclusive, and its `-r2` repeat; with an entry left open | `due=17` and `due=18`, `applied` and `restored` equal, `detected=17`; `restored` one short | as expected |
| S15 | (A1) I5 step 2, the helper found by its source file | reports with the class as `WorkerRetryKt`, under another name, absent; no report | `classes=1`, `classes=1`, `classes=0`; `helper-exit=1 classes=0` | as expected |
| S16 | (A1) "After the commit" with the three added searches | the scratch commit; a second commit that edits the contract (as X-4 does); a commit with the old check put back | `old-check-exit=1`, two reason lines in `WorkerRetry.kt`, nothing before `ac14-end`; the contract file is listed; a third reason line, in `BackupWorker.kt` | as expected |
| S17 | (A1) A repeat: `tests M-R4-r2 $EIGHT`, `cases M-R4 $M/M-R4-r2.txt` | first run with a class missing, then the right set (stub) | `DOES NOT MATCH`, then `matches`; both evidence files kept | as expected |
| S18 | (A1) The five new files, E-1 to E-9 and the 17 injection edits, extracted from the amended plan | the texts tested for iteration 1 | byte-equal | equal |

**Not tested:** every real Gradle command; that the Kotlin compiles; the tests on Robolectric; `jacoco_pkgs.py` and
`jacoco_classes.py` on a new report (they are used unchanged from earlier stories); the step commands on the real start commit.

**What is not verified, in one place.** L4 for U-072; L10; that any test runs the
workers under WorkManager itself (none does: "ignored", "applied" and the delays rest on reading the library); that work-testing 2.12.0 behaves like 2.9.1 (not in the cache; story U-073); how often the system stops a backup.

## 11. Quality Attribute Coverage (ISO/IEC 25010)

| Characteristic | Finding |
|----------------|---------|
| Functional Suitability | Stopped work continues at any start; the app's own retries wait 30 to 240 s; INV-3 holds exactly |
| Performance Efficiency | One comparison where a run already failed; one more real attempt before a permanent failure ends |
| Compatibility | No contract signature, stored state or library call changes; the same in WorkManager 2.9.1 and 2.12.0 |
| Usability | No new text or screen. A large backlog no longer ends in an error that has no cause. A capped manual run or restore shows the general error; a capped automatic backup is shown nowhere, as today (2.1) |
| Reliability | Recoverability improves: a stop costs a retry at most, never the work. Known limits in 1.2 |
| Security | The log line holds a worker name and numbers, no message content or account; no new input |
| Maintainability | One rule in one function; a bypass is found by one search; 17 injections show the tests bite |
| Portability | No API-level branch; plain arithmetic on every supported level (minSdk 24) |

## 12. Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| Story U-081, BUG-030 | paths in section 0 | In full |
| CNTR-MODERNIZATION-004 v5 | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` | In full |
| CR-018 | path in section 0 | By search: K-3, X-4, every line naming U-081 |
| REQ-MODERNIZATION-015, -005 | `sdlc/artifacts/requirements/modernization/` | AC-13; AC-3(b) and the CR-018 note |
| DES-MODERNIZATION-005 | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-005-workmanager-scheduler-design.md` | By search: every line on backoff, cap and retry |
| Other approved REQ, DES, CNTR of the domain | `sdlc/artifacts/requirements/modernization/`, `sdlc/artifacts/design/` | Status, and in the requirements a search for backoff and retry; not in full |
| Decision appendix | path in section 0 | The rulings of section 0, by search |
| Sprint plan, stories U-072, U-082, U-083, U-084 | `sdlc/artifacts/build/sprints/sprint-025/` | Order, touched files, references to this story (by search) |
| Plans U-071, U-074, U-076, U-077, U-078, U-079 | `sdlc/artifacts/build/sprints/sprint-025/` | Form; touched files; U-074's 4.8; U-071's 4.0 |
| Gate reports on iteration 1 | `plan-review.md`, `contract-verification.md`, `expert-depth-check.md` beside this plan | Amendment A1; in full |
| BUG-032 | `sdlc/artifacts/stories/` | Item 4 and question Q-2 |
| Status display at HEAD (A1) | `activity/StatusPreference.java`, `activity/MainViewModel.kt`, `service/state/State.java` (parts) | "Who is told" |
| Production code at HEAD | `service/BackupWorker.kt`, `service/RestoreWorker.kt`, `service/WorkerCancellation.kt`, `service/WorkerForeground.kt` (full); `scheduler/WorkManagerScheduler.kt`, `service/RestoreCheckpointStore.kt`, `activity/MainViewModel.kt`, `mail/DataType.java`, `di/MailModule.kt`, `mail/transport/MailException.java` (parts) | The change and its neighbours |
| Tests at HEAD | `LateVisibleSmsFixtures.kt`, `BackupWorkerCancelledRunTest.kt`, `BackupWorkerLoopCancellationTest.kt`, `RestoreWorkerForegroundTest.kt`, `WorkerLogs.kt` (full); `BackupWorkerIntegrationTest.kt`, `RestoreWorkerIntegrationTest.kt`, `BackupWorkerTest.kt`, `RestoreWorkerTest.kt`, `RestoreWorkerCheckpointTest.kt`, `LateVisibleSmsSkipResetRestoreTest.kt`, `LateVisibleSmsBackupTest.kt` (parts) | Fixtures, patterns, cap tests |
| Build file at HEAD | `app/build.gradle` | Coverage rule of the `service` package |
| WorkManager 2.9.1 (AAR), 2.12.0 (sources), work-testing 2.9.1 (AAR) | local Gradle cache | Section 1.2; L7 |
| Tools of earlier stories | `sanitize.py`, `junit_totals.py`, `jacoco_pkgs.py`, `jacoco_classes.py` | Used unchanged |

## Verdict

**PASS.** The story can be built as planned (iteration 1 with Amendment A1). The contract it is built against is approved and says what the code will do; the
attempt-count semantics were read in both library versions; every old text occurs once and every end blob is known for the
predicted start state; the red set and the 19 other expected sets were derived in two ways; every criterion has a step. Open
until the build: the start state after stories U-071 to U-078 (I0, D2), and that the new Kotlin compiles (I1, I2).

## Phase Completion Report
---
story_id: "U-081"
phase: "planning"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-081/plan.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "One new helper, eight production edits, one edited test, 19 new tests (12 red, 7 guards), 17 injections (13 of this story, 4 re-runs), 22 Gradle runs, one session. Six scope concerns, accepted (ruling 129). Amendment A1 after the plan gates: text and commands only, no blob changed. Nothing was run with Gradle."
---
