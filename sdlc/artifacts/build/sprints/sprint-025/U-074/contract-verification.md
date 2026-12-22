---
artifact_type: gate-result
gate: contract-verification
gate_id: "contract-verification"
checkpoint: plan-gate
story_id: "U-074"
verdict: PASS
iteration: 1
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-22T20:59:39Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-074/plan.md (iteration 1, blob 7f48966656ee579bdd0f9cc934909a858b1df164)"
base_commit: "708c0c40"
contracts_checked:
  - CNTR-MODERNIZATION-004 (v4; read in full)
  - CNTR-MODERNIZATION-006 (payload, SyncEvent.Cancel, Rules 1 to 7, Error Handling)
  - CNTR-MODERNIZATION-005 (failure-surfacing sentence)
  - CNTR-MODERNIZATION-007 (closeFolders, engine example)
  - CNTR-MODERNIZATION-001, -002, -003, -008 (searched for "cancel"; only the enrolment dialog of -002)
designs_checked:
  - DES-MODERNIZATION-005, -007, -012, -014 (every "cancel" match)
requirements_checked:
  - all of sdlc/artifacts/requirements (searched for "cancel"; no statement on a cancelled worker run)
---

# Gate Report: contract-verification — U-074

Verdict: PASS

- **Blockers for the planner:** none. Every contract sentence the plan relies on exists at the line it cites.
- **Blockers for the orchestrator:** none for the build. No contract or design sentence becomes false.
- **Needed before the v5 change record is written:** the sentence in SC-1 is not accurate as worded (O-1). Use the text
  in section 3. This does not hold the build, because the story edits no contract.
- **Needed before U-073 is planned:** its story does not mention U-074 (O-4).

Code read: the working tree, `BackupWorker.kt` at `ba667c43…` as required. The contract, design, requirement and
change-record folders are clean at `708c0c40`.

## 1. Statement table

"Today" is the code with U-070 (U-075 does not alter these rows). "After" is with the plan applied.

### CNTR-MODERNIZATION-004 v4

| Line | Statement (short) | Today | After | Note |
|------|-------------------|-------|-------|------|
| `:78-81`, `:319` (Rule 4) | The boot path does not cancel a running regular backup | Not yet (K-1, U-076) | Same | Not touched |
| `:106-109` | `cancelAll`, `cancelRegular` | True | True | They also stop a running `REGULAR` run. This matters for v5 (O-3) |
| `:110-112` | `cancel(jobKind)` structured-cancels the coroutine and clears a scheduled retry | True | True | WorkManager's cancel plus the U-067 checks |
| `:114-117` | `observe` gives observable state and progress from `WorkInfo` | **False** | False | Stub: constant `Enqueued` (`WorkManagerScheduler.kt:448-449`). Known gap |
| `:259-268` | `SchedulerState` variants; maps the `WorkInfo` lifecycle; progress through `observe()` | **False** as emitted | False | Same stub. The code type is a flat enum with an extra `Unknown` and no `cause` |
| `:278` (INV-1) | At most one non-terminal work item per unique name | True | True | Concerns records, not the worker's result |
| `:280` (INV-3), `:317` (Rule 2) | Exponential, 30 s, delay never above 300 s, cap at the worker | True | True | Section 2 |
| `:323` (Rule 7) | `cancel` is structured, unwinds at the next suspension point, clears the retry | True | True | The plan stops the catches from turning the unwinding into a result |
| `:328`, first part | A failed `doWork()` returns `Result.retry()` | True | True | `MailException` mapping unchanged |
| `:328`, last sentence | "Non-retryable failures return `Result.failure()` and surface as `SchedulerState.Failed(cause)`." | First half true, but the worker also returns `failure()` for a cancel. Second half **false** (stub) | First half true, and no longer applied to a cancel caught by a broad catch. Second half still false | For periodic work a returned failure is not recorded `FAILED` at all (O-5) |
| `:329` | "No silent swallowing across the port. Failures surface to consumers via `observe(jobKind)` emitting `SchedulerState.Failed`…"; the cause carries the app-owned reason | **False** | False | See "The claim about `:329` and `:331`" below |
| `:330` | Process death is not an error; the work is re-executed | True | True | Not touched |
| `:331` | "**Cancellation is terminal, not failure.** A structured-cancelled job emits `SchedulerState.Cancelled`, distinct from `Failed`." | Meaning broken by the worker's report; emission **false** (stub) | Meaning **made true by the plan** for the worker's report; emission still false | Silent on a system stop, which is not terminal |
| — | What a worker returns or throws when cancelled; what a system stop does; whether a stop counts as an attempt | Silent | Silent | v5 (section 3) |

**The claim about `:329` and `:331`.** The plan says they are met today only through `MainViewModel`'s mapping, for runs
started on screen, because `observe()` is a stub. This is confirmed for `:331` (`MainViewModel.kt:252`, `:292`) and only
partly right for `:329`:
- `FAILED` is mapped to `ERROR` (`:249`, `:289`), but with a fixed `MailException("BackupWorker failed")` or
  `("RestoreWorker failed")`.
- `KEY_FAILURE_REASON` is read by no production class outside the workers, so the reason `:329` promises reaches nobody.
- The mapping also works only while the view model is alive.

### Other contracts and designs

| Where | Statement (short) | Result |
|-------|-------------------|--------|
| CNTR-006 `:294-297` (Rule 6) | No silent failure in `tryEmitEvent` and `emitState` | True, unchanged. The rule is about producers. The collector still logs a real error |
| CNTR-006 `:298-301` (Rule 7) | A consumer that drives interruption branches on `mayInterruptIfRunning()` | **Not met today, not touched**: the collector cancels on any origin (O-7) |
| CNTR-006 `:305-308` | Engine failures are carried as a `State` with `ERROR` | Met by `MainViewModel` for on-screen runs. The workers publish no `SyncState`, as the plan says |
| CNTR-006 `:313-335` (examples) | The engine emits progress through `emitState` | Illustrative. Progress goes through `setProgress`; unchanged |
| CNTR-005 `:212-213` | A failed broadcast backup is surfaced through the app's notification and state channels | Not met today (nobody observes automatic runs); unchanged. The plan is right that -005 says nothing on cancellation |
| CNTR-007 `:129-130`, `:365-366` | `closeFolders()` does not throw and may stand in a `finally` | True. The plan's cleanup assertions rest on it |
| CNTR-007 `:378` | Example loop with `isCancelled()` | Old example code; not affected |
| DES-005 `:217-220` | Cancellation unwinds the loop at the next suspension point | True; now matched by the worker's report |
| DES-005 `:378-381` | INV-1 to INV-4 tests | None assumes a `Result` from a stopped run |
| DES-005 `:445`, `:464-465` | `cancel` stops the job and clears the retry | True |
| DES-005 `:97`, `:416`, `:446` | `observe` is a flow of the work's states, and a test asserts it | False today (stub); unchanged. Name these lines in the v5 change record's gap note |
| DES-007 `:112-114`, `:142`, `:376` | `SyncEvent.Cancel` replaces `CancelEvent` | True; unchanged |
| DES-012 `:429-446`, R-4 | UI cancel reaches `cancelUniqueWork`; the worker's checks observe it; `WorkInfo` reaches `CANCELLED` | True in effect; the path is not edited |
| DES-014 A20, F-1, D10 stop rule (`:261`, `:1111-1145`) | `setProgress` is a suspension point; the BUG-022 tests pass unmodified | True; the plan keeps the seven tests and re-runs the six mutations |

The plan's 8.1 calls its table "every statement". It leaves out `:114-117`, INV-1, INV-3, Rule 2, CNTR-005 `:212-213` and
the DES-007 and DES-012 rows. None of them changes the result.

## 2. Behaviour against the invariants and rules

Library facts were re-read for this gate in the cached **2.9.1** classes (`javap`; the version is present) and the
**2.12.0** sources. Nothing was run.

**The plan's reading of 2.9.1 is confirmed:**
- `interrupt` resolves the record first, then cancels the result future, then calls `stop`.
- `resolve(true)` sets `ENQUEUED`.
- `onWorkFinished` returns before `handleResult` for an interrupted run.
- `CancelWorkRunnable` sets the cancelled state before `stopAndCancelWork`.
- A throw from `doWork` becomes `future.setException`, which a cancelled future ignores.

So rethrowing changes nothing that WorkManager records for a stopped run.

| Rule | Finding |
|------|---------|
| INV-1, `REPLACE` | Not affected. The old run's record is cancelled and deleted whatever the worker does |
| INV-3, cap check | The check stands before the `try`, so the plan does not reach it. Its tests set `runAttemptCount` through the builder; none involves a stopped run |
| `runAttemptCount` after a stop | **A stop counts as an attempt.** `trySetRunning` increments the count, and the re-enqueue after a stop does not reset it (both versions). Four starts that end in a stop, a retry or process death bring the next one to attempt 4, which returns `backoff_cap_exceeded`. One-time work is then `FAILED`. This is so today and the plan does not change it; the contract is silent (O-2) |
| Delay after a stop | `lastEnqueueTime` is not moved, so the backoff is counted from the original enqueue. The 300 s limit is not broken |
| Rules 4, 4a | Not affected |
| `:328`, what a worker returns | No rule or test requires a `Result` from a stopped run |

**WorkManager 2.12.0.**
- The plan's reading is confirmed. A stop gives `Resolution.Stopped`; any other `CancellationException` gives
  `Resolution.Failed`. The rule on the job's state meets both.
- `resetWorkerStatus` has a new branch, `backOffOnSystemInterruptions`. It defaults to `false` and the app does not set
  it, so a stop is handled as in 2.9.1.
- No v4 sentence on cancellation depends on the version. The v5 text should name the versions it was read in.

## 3. The proposed v5 sentence

**Not accepted as worded.**

| Part of the SC-1 sentence | Problem |
|---------------------------|---------|
| "A worker whose job is cancelled ends by rethrowing the `CancellationException`; it returns no `Result`" | Too absolute, and the plan's own 2.7 item 3 contradicts it. A typed exception (`MailException`, `RequiresLoginException`, `SecurityException`) still returns a `Result`. So does a run cancelled after its last check, and a SKIP run, which has no check. For a real exception the job's own exception is thrown, not rethrown |
| "WorkManager records `CANCELLED` for a cancel or a REPLACE" | True, but a `REPLACE` then deletes the record, so an observer of the unique name never sees it |
| "re-enqueues the work after a system stop; neither surfaces as `Failed`" | True for the stopped run. It omits that the stop counts towards the cap, after which the work can fail |
| Fit with `:331` | `:331` calls a "structured-cancelled job" terminal. A system stop also cancels the coroutine, so the text must separate the two |

**Wording I would accept.** Leave `:331` as it is and insert directly after it, in Error Handling:

> - **What the worker does when its job is cancelled (v5).** The state of the job running the worker decides, not the type of the exception. When an exception reaches one of the worker's broad catches while that job is cancelled, the run ends by throwing a `CancellationException` and returns no `Result`; an exception that is not a cancellation is logged once as a warning first. A typed exception (`MailException`, `RequiresLoginException`, `SecurityException`) keeps its mapping, and a run that meets no further cancellation check may finish normally; WorkManager does not apply the `Result` of a stopped run. A `CancellationException` thrown while the job is active is a failure. (Read in WorkManager 2.9.1 and 2.12.0.)
> - **A cancel and a system stop end differently (v5).** For a cancel or a `REPLACE`, WorkManager sets the work to `CANCELLED` before it stops the run; a `REPLACE` then deletes that record, so an observer of the unique name sees only the new work. A stop by the system (constraints lost, quota, time limit) is not terminal: the work returns to `ENQUEUED` and runs again. Neither is recorded as `FAILED`. A stopped run counts as a run attempt, so stops count towards the worker's INV-3 cap, and the attempt that exceeds the cap returns `Result.failure()`.
> - **Known gap (v5).** `WorkManagerScheduler.observe()` is a stub that always holds `SchedulerState.Enqueued`, and no production code calls it. `SchedulerState.Failed` and `SchedulerState.Cancelled` are therefore not emitted. For a backup or restore started on the screen, `MainViewModel` maps `WorkInfo.State` to the status shown, without the failure reason; the end of an automatic run is not observed.

**Also in that change record:**
- a v5 Changelog entry, "Current version", the Status note and `change_records`;
- the statement that it is non-breaking: no signature, `BackupType`, `SchedulerState` variant or invariant changes;
- not the "Code not yet at v4" block for the gap, because items there are deleted when a named story closes and no story
  owns `observe()`;
- optionally, one clause at `:328`: "For periodic work WorkManager does not record `FAILED`; the work waits for its next
  period."

## 4. Interfaces other stories consume

| Consumer | Check | Result |
|----------|-------|--------|
| U-075, helper catch | Its plan has the rethrow as the first statement of the catch and names U-074 as the reader ("left on purpose") | Agrees. F12 and R5 exist as described |
| U-075, evidence tool | `unrecoverable-cancel` depends on the old error line | The plan's statement is right; not edited (ruling 77) |
| U-071 | I0 step 13, D64 and the M-1a to M-3b rows | Agrees. The site numbers match, B1 is outside its three classes, and the anchor is matched by text |
| U-073 | Hand-over H-2 and the 19-test guard | **Not in the story file** (O-4) |
| U-076 | Section 9 (iv) reads "run cancelled" and no result line as "stopped by the system"; plan `:211`, `:233` | Agrees with the plan's log text. The rule misses some stops (O-6) |
| U-077, U-078 | Searched for U-074, cancel, stopped, unrecoverable | No dependency |

## 5. Contracts the plan lists as verified

`contracts_verified` names -004, -006 and -005. That matches what can be verified, and the plan's line references into
them are correct at HEAD. CNTR-007 could be added, because the `closeFolders` assertions rest on it. The story's
`integration_contracts` is empty; this is acceptable, because the change stays inside one package and crosses no
component boundary.

## 6. Blockers

None.

## 7. Observations

- **O-1 (orchestrator, before v5).** Replace the SC-1 sentence with the text of section 3.
- **O-2 (orchestrator, with v5 or as a bug).** Stops count towards the backoff cap. After U-075 automatic backups run as
  ordinary jobs, which the system can stop, so a long first backup that is stopped four times ends as `FAILED` without
  a real failure. A later trigger starts new work, and the watermark keeps what was confirmed. Not caused by this story.
- **O-3 (orchestrator, with v5).** The owner decided that switching auto backup off cancels *waiting* automatic backups
  and that a running one finishes (Record 26). `cancelUniqueWork` also stops a running run, and `App.rescheduleJobs()`
  already calls `cancelAll()` on that path, which stops a running `REGULAR` backup. The v5 text and its story need a rule
  that tells waiting from running work; Rule 7 and `:106-112` as they stand say the opposite.
- **O-4 (orchestrator, before U-073 is planned).** The U-073 story has no mention of U-074, BUG-024 or H-2, does not list
  U-074 in `dependencies`, and cites CNTR-004 as v3 (`:213`, `:322`). Add the dependency, the WorkManager-level
  cancel and `REPLACE` test, the 19-test guard and the current contract version. Until then the plan's 2.8 line on U-073
  describes a hand-over, not something U-073 contains.
- **O-5 (planner, optional).** Plan 2.2 (case 2) and the helper's KDoc say WorkManager records such a run as `FAILED`.
  That holds for one-time work. For periodic work (`REGULAR`) both versions call `resetPeriodic`, and the work is
  `ENQUEUED` for its next period. The conclusion stands, because the library treats it as a failure either way. If the
  KDoc is corrected, use "treats … as failed (one-time work is recorded FAILED; periodic work waits for its next
  period)" and re-derive the blob. Not worth a new iteration by itself.
- **O-6 (orchestrator, for the device-check briefs).** The plan's 2.4 table says a stopped run writes `run cancelled`
  "once" and no error or warning. Some stopped runs differ:
  - a lost network can surface first as a `MailException`, which writes the retry warning, or in a restore the error line
    `RestoreWorker: MailException` (`RestoreWorker.kt:269`), and no `run cancelled`;
  - a SKIP run, or a stop before `doWork`'s `try`, writes no line.

  Read a missing `run cancelled` line as "not conclusive", not as "not stopped". The library's own line
  `I WM-WorkerWrapper: … was cancelled` with no `Worker result` line is the more general sign, in both versions.
- **O-7 (recorded, not this story).** `WorkManagerCancelCollector` cancels on any origin, while CNTR-006 Rule 7 asks
  consumers to branch on `mayInterruptIfRunning()`. Older than this story, and its IC-3 forbids changing the path.
- **O-8 (recorded).** The story's own contract references (`:279`, `:284`, `:285`, `:287`, "v4") predate CR-017. The plan
  corrects them; the close-out should cite `:323`, `:328`, `:329`, `:331` and v5.

## 8. Not verified

- Nothing was run: no Gradle, test or device. Library behaviour is read, not observed.
- The path from the system's stop callbacks to `WorkerWrapper.interrupt`, in either version (the plan says the same).
- 2.12.0's `CancelWorkRunnable` and `EnqueueRunnable`: taken from BUG-024 (L12), not re-read.
- The deletion of the record on `REPLACE` in 2.9.1 (`EnqueueRunnable`): taken from BUG-024 (L7), not re-read.
- U-075's code: read as plan text only. The plan's simulated blobs and embedded tests were not re-derived; that belongs to
  the plan review.
- `app/build` was not read.
