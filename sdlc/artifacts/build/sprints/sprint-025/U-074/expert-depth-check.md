---
artifact_type: gate-result
gate: expert-depth-check
gate_id: "expert-depth-check"
checkpoint: plan-gate
pipeline: story-build
story_id: "U-074"
artifact_under_review: sdlc/artifacts/build/sprints/sprint-025/U-074/plan.md
artifact_reviewed: sdlc/artifacts/build/sprints/sprint-025/U-074/plan.md
producing_agent: amp/agents/solution-architect
verdict: PASS
severity: warning
agent: "Solution Architect"
reviewer_agent: amp/agents/solution-architect
reviewer_mode: separate_instance
iteration: 1
timestamp: "2026-12-22T20:59:31Z"
produced_at: 2026-12-22T20:59:31Z
recommendations_count: 2
criterion_results:
  - criterion: "Pattern grounding"
    verdict: satisfied
    deficit_present: false
  - criterion: "Anti-pattern recognition"
    verdict: satisfied
    deficit_present: false
  - criterion: "Trade-off articulation"
    verdict: satisfied
    deficit_present: false
  - criterion: "Citation depth"
    verdict: satisfied
    deficit_present: false
  - criterion: "NFR and quality-attribute coverage"
    verdict: satisfied
    deficit_present: false
  - criterion: "Tooling evidence"
    verdict: satisfied_with_recommendation
    deficit_present: false
  - criterion: "Sequencing rigor"
    verdict: satisfied
    deficit_present: false
  - criterion: "Anti-AI-slop check"
    verdict: satisfied_with_recommendation
    deficit_present: false
---

# Gate Report: expert-depth-check — U-074

## Verdict: PASS with recommendations (severity warning, observe-only)

The design is right and the production change can be built as written. Six criteria are satisfied. Two carry a
recommendation, which together hold three "should" items:

| Id | Criterion | Finding |
|----|-----------|---------|
| **S-1** | 8 | Section 2.4 says every stopped run writes `run cancelled`. Several stopped runs do not. The one that matters is a backup stopped because the network went away: it ends in the typed `MailException` catch. Later device checks are told to rely on that line |
| **S-2** | 8 | A system stop uses up a retry attempt. After four stopped runs the fifth returns `failure("backoff_cap_exceeded")`. The plan does not mention this, and it makes the contract sentence of SC-1 ("neither surfaces as `Failed`") false |
| **S-3** | 6 | Two of the helper's behaviours have no mutation of their own: the warning line and the final `ensureActive()`. Two more targeted runs close that |

S-1 and S-2 change plan and hand-over text only. S-3 adds two runs. No production line, test or count of tests changes.

## How this review was done

- **Read in full:** the plan, the story, BUG-024, the gate definition, the depth standard, both worker files (U-070's
  working-tree state) and `WorkManagerCancelCollector.kt`.
- **Read in part:** U-075's plan (2.6 and searches), Records 24 to 26, `K9MailTransport.java`, `MainViewModel.kt`,
  `MainActivity.java`, `State.java`, `SharedPreferencesCheckpointStore.kt`, `App.java`, searches of the scheduler and
  of CNTR-MODERNIZATION-004.
- **Library facts, read here:** `javap` on `work-runtime` 2.9.1 (`WorkerWrapper`, `WorkerWrapper$2`, `CoroutineWorker`,
  `ListenableWorker`, the DAO's SQL) and on `kotlinx-coroutines-core-jvm` 1.7.3 (`SharedFlowImpl`,
  `AbstractSharedFlow`); the 2.12.0 sources of `WorkerWrapper.kt`.
- **Not run:** Gradle, builds, tests, devices, network. `app/build` was not read.

## Answers to the seven questions

### 1. Is the job's state the right rule?

**Yes.** `currentCoroutineContext()` in a `suspend` function gives the caller's own context, so the helper asks about the
job that is running the catch. This is right in both workers and in the collector's `launch`.

| Case | Outcome under the plan | Correct? | Does the plan say so? |
|------|------------------------|----------|-----------------------|
| `withTimeout` inside the run | Not used in `app/src/main` (search confirmed). Caught outside the timeout block, the job is active, so the run is a failure | Yes | Yes (2.2, L20) |
| Cancelled `Deferred` awaited, or a child scope's `CancellationException`, job active | Handled as today: failure with the error line | Yes; both library versions record FAILED | Yes, as case 2 (2.2) |
| `Job.join` on a cancelled job | Returns normally; throws only if the caller is cancelled | Yes | Not stated; no use in the workers |
| Nested `withContext` | None in `app/src/main`. If added later, a parent's cancel reaches the child job, so `isActive` is false there too | Yes | Not stated ("could" C-1) |
| Catch inside a `coroutineScope` whose sibling failed | That scope's job is cancelling while the run's is not, so the helper would call a real failure a cancel | Not reachable today | Not stated (C-1) |
| Thread interruption | WorkManager stops a `CoroutineWorker` by cancelling futures and a job; no code read here interrupts the worker's thread. `K9MailTransport.java:672` turns an interrupt into a `MessagingException`, hence a `MailException` | Yes, as today | Not stated |
| `CancellationException` with a real cause, job cancelled | Rethrown silently; the cause is not in the app's log | Acceptable; rare | Not stated |
| Real exception reaching a **broad** catch during a cancel | One warning, then cancelled | Yes | Yes (AC-4) |
| Real exception reaching a **typed** catch during a cancel | Mapped as today (ruled) | Yes for the result | Partly: 2.7 item 3 gives the result, 2.4 omits the log (**S-1**) |

One consequence is worth knowing: the blocking mail call is not interrupted by a cancel. The run ends only when that call
returns, or at the next check.

### 2. Cleanup after cancellation

**Sound. No `NonCancellable` is needed.**
- The `finally` blocks call `transport.closeFolders()` and `cursors?.close()`. Neither suspends, so a cancelled job
  cannot cut them short.
- The watermark write in `appendBatchAndUpdateWatermark` is an ordinary function.
- `checkpointStore.write` is `suspend` by signature, but `SharedPreferencesCheckpointStore` never suspends: it commits
  synchronously. A cancel therefore cannot fall between the insert and its checkpoint. The plan does not say this; it
  would stop being true if the store moved to another dispatcher (C-2).
- The workers publish no state event. The status screen and the hand-back of the default-SMS-app role both follow
  `WorkInfo`: `CANCELLED` becomes `CANCELED_RESTORE`, `isFinished()` is true for it (`State.java:86`), and
  `MainActivity.java:312` hands the role back. Rethrowing earlier skips nothing there.
- The code skipped by the throw is only the error line and the `Result.failure`.
- Leaving out the thread refresh is sound. It is skipped today, it is ruled out (bug SC-1), and adding it would import
  BUG-018's failure into the cancel path.

### 3. WorkManager semantics

**2.9.1 against 2.12.0.** The plan's reading holds. The code is already robust to both, because a rethrow happens only
when the worker's own job is cancelled. Nothing more belongs in this story; hand-over H-2 is sufficient.

**The attempt counter is a real gap (S-2).** Read in 2.9.1 bytecode:
- `trySetRunning()` calls `incrementWorkSpecRunAttemptCount` on every start.
- A stop goes through `tryCheckForInterruptionAndResolve()` to `resolve(true)`. That sets ENQUEUED, the stop reason and
  the schedule marker. It does not reset the count.
- The worker's `runAttemptCount` is that stored count.

The workers refuse to run when `30 << attempt` exceeds 300, so from attempt 4 (`BackupWorker.kt:128-137`,
`RestoreWorker.kt:151-158`). Runs 0 to 3 may work. If all four are stopped, the fifth returns
`failure("backoff_cap_exceeded")` without uploading anything. `MailException` retries use the same counter.

| Work | Effect of the fifth run |
|------|-------------------------|
| `INCOMING`, one-off | FAILED. The rest of the backlog waits for the next SMS, whose REPLACE starts a new count |
| `REGULAR`, periodic | `handleResult` resets the count and waits for the next period |

- **No message is lost:** the watermark keeps what was confirmed.
- **Why now:** U-075 makes automatic backups ordinary jobs, which the system can stop, and their size is unlimited by
  default. A backlog needing more than about four job windows meets the cap. The ten-minute window is recalled, not
  verified.
- **Not caused by U-074,** and not fixable inside AC-17. It needs its own bug. INV-3 caps the *retry delay*; a system stop
  is not a retry of a failure.
- **2.12.0:** `WorkerWrapper.kt:481` also increments at start, and the ordinary stop branch does not reset the count.
  There is also an optional `backOffOnSystemInterruptions` branch.

### 4. Test design

**The cancellation points are deterministic.** The worker tests cancel from inside a synchronous callback, on
`runBlocking`'s single thread, and the harness's futures are already complete. There is no sleep and no race.

**K1's open point (N3) can be closed now.** In 1.7.3:
- `collect` first calls `allocateSlot()`, which increments the subscription count, inside the collector's `try`.
- It then waits in `awaitValue`, a cancellable continuation, or passes `ensureActive`.

So once `subscriptionCount` is above 0, a cancel at any later moment ends in a `CancellationException` in that same catch.
Whether the collector has fully suspended does not matter. The only bad window, a cancel before the coroutine starts, is
exactly what the test's wait excludes. `withTimeout` is only an upper bound. `runTest` or a test dispatcher would not
help, because the collector fixes `Dispatchers.IO` itself.

**Edge cases.** A test for a typed exception during a cancel would pin S-1's row. It is a "could" (C-3), since the mapping
is ruled unchanged.

### 5. Observability

**One line is enough to say "not a failure". It is not enough to say who stopped the run.** The other lines help:

| Stop | How to read it |
|------|----------------|
| User cancel | The collector's `Cancel received, cancelling …` comes first |
| REPLACE | A new `starting backup …, attempt=0` of the same type follows |
| System stop | Neither; the same work later starts with a higher `attempt=` |

**The stop reason is better left as a follow-up:**
- In 2.9.1 `WorkerWrapper.interrupt` cancels the result future **before** it calls `ListenableWorker.stop(reason)`, which
  stores the reason. The worker can therefore still read `-256` (not stopped). By the plan's L10 the order is the other
  way round in 2.12.0.
- A user cancel and a REPLACE both go through the same cancel path, so the reason would not separate them.
- The method is marked for API 31. The project's lint treats warnings as errors, so it needs a guard.
- It would change the fixed text of AC-7 and the greps anchored on it.

### 6. Proportion and risk

**High for six statements, but justified.** 11 of the 20 mutation runs are ordered by AC-11 and AC-12, and eight more by
AC-15. M-C9 earns its place: it is the only proof that the green tests detect anything. The full gates are the minimum of
two. I would remove nothing. Two mutations are missing (S-3).

### 7. What the plan cannot prove

**It says so well:** the Verdict, 2.2, section 9 and L9 name the real system stop, `WorkInfo.State`, 2.12.0 at run time
and the emulator. Two things are missing: the stopped runs that never write the new line (S-1), and the attempt counter
(S-2).

## Criteria

| # | Criterion | Verdict | Evidence present | Missing |
|---|-----------|---------|------------------|---------|
| 1 | Pattern grounding | satisfied | 2.0 names cooperative cancellation, deciding on the authority rather than the symptom, characterisation then failing-first then mutation analysis, each applied to this code | (none) |
| 2 | Anti-pattern recognition | satisfied | Swallowed cancellation in a broad catch is the named root defect; false error lines as an operational defect; Assertion Roulette; IC-1 lists all 19 catches with a status | (none) |
| 3 | Trade-off articulation | satisfied | 2.5 gives seven rejected alternatives with reasons; the type rule is rejected with a concrete failing test and kept as mutation M-C6; R12 names what gives way | (none) |
| 4 | Citation depth | satisfied | Goetz ch. 7, Nygard ch. 4 and 10, Bloch Item 77, Feathers ch. 13; library facts anchored to class, member and line; "not re-read" stated. Elizarov and Beck carry a title only | (none at criterion level) |
| 5 | NFR and quality-attribute coverage | satisfied | Section 12 covers all eight ISO/IEC 25010 characteristics with findings of this story | (none at criterion level; Reliability gains S-2's sentence) |
| 6 | Tooling evidence | satisfied_with_recommendation | Bytecode and source readings, scratch compile, simulated blobs and hunks, JaCoCo line prediction, 23 derived failing sets, 20 self-tests | Mutations for two helper behaviours (S-3); N3 left open although the cached jar settles it |
| 7 | Sequencing rigor | satisfied | I0 to I9 ordered with reasons (baseline, red, fix, regression, pristine copies, mutations, gate); decision rows; stopping points; parallel runs excluded with the reason | (none) |
| 8 | Anti-AI-slop check | satisfied_with_recommendation | The rule is argued case by case on both library versions; the innermost-site warning is exact; no hedging | S-1 and S-2 |

## Recommendations

### S-1 (should) — Section 2.4: name the stopped runs that do not write `run cancelled`

**Passage:** 2.4, table rows 1 and 2, the first grep and the "Consequence for U-075's tool"; section 10 item 4.

**Why.** Automatic backups carry a network constraint. When the network goes away the system stops the run, and the
blocking mail call usually fails at the same moment. That failure is a `MailException`, so it ends in a typed catch: one
`BackupWorker: MailException — retrying` warning, `Result.retry()`, and no `run cancelled` line. A device check that
counts only the new line would miss this stop.

**Replace** the first two rows' label with "… and the stop is seen at a cancellation check or in a broad catch", and
**add after the table:**

> Stopped runs that write **no** `run cancelled` line (unchanged by this story; the library ignores their result):
> (a) a typed exception met the stop, typically a lost network: `W BackupWorker: MailException — retrying`, or for a
> restore `E RestoreWorker: MailException`; (b) a manual run or a restore cancelled while `setForeground` is suspended,
> before the `try`; (c) a SKIP run, which has no cancellation check, and any run that reaches its end before a check:
> its normal completion line.
> The sign that covers every stopped run is WorkManager's own information line:
> `grep -cE ' I WM-WorkerWrapper: .* was cancelled' <log>` (2.9.1 `WorkerWrapper$2`; 2.12.0 `WorkerWrapper.kt:377`).
> A device check decides "stopped" by that line and the absence of a `Worker result` line, and uses `run cancelled` as
> confirmation, not as the only sign.

**Change section 10 item 4** to the same rule. Self-test the new grep as in 14.9.

### S-2 (should) — Record that a system stop counts as a retry attempt, and correct the contract sentence

**Passage:** 2.2 (table row "System stop"), 2.7, 8.2 SC-1, section 10 item 5, section 12 Reliability.

**Add to 2.7:**

> 8. **A system stop uses up an attempt (not changed here).** WorkManager 2.9.1 increments the attempt count at every
>    start (`trySetRunning`) and does not reset it when it re-enqueues stopped work (`resolve(true)`). Both workers refuse
>    to run from attempt 4 (`backoff_cap_exceeded`). Work stopped four times in a row therefore ends FAILED at its fifth
>    start: an `INCOMING` backup waits for the next SMS, a periodic `REGULAR` one for its next period. Nothing confirmed
>    is lost. Since U-075 automatic backups can be stopped as ordinary jobs, so a large backlog can reach this. In the
>    log: up to four `run cancelled` lines, then `W BackupWorker: backoff cap exceeded at attempt 4`.

**Replace the end of SC-1's contract sentence** ("neither surfaces as `Failed`") with:

> "neither surfaces as `Failed` by itself. A system stop does count as a run attempt, so work stopped repeatedly can reach
> the worker's INV-3 cap and then end `Failed`."

**Add to section 10:**

> 7. **New bug to raise (orchestrator):** the INV-3 cap counts system stops as failed retries, in both workers. Decide the
>    fix (for example, count only the worker's own `Result.retry()`), and its place, before story U-073 is planned.

SC-1 was ruled with the old wording (ruling 77), so the changed sentence needs the orchestrator's agreement.

### S-3 (should) — Two mutations for the helper's untested lines

**Passage:** 4.8, `failsets.txt`; AC-15's own heading asks for "one mutation per site, per rule, per line".

**Why.** B6 and R8 assert exactly one warning. No run shows that this assertion can fail when the warning is missing:
in M-C6 both tests already fail on the thrown exception. The closing `ensureActive()`, which turns a real exception into a
cancel, has no mutation either.

**Add to table 4.8:**

| Id | File | Exact edit | Classes | Complete failing set |
|----|------|------------|---------|----------------------|
| M-C10 | `$WC` | Delete the three lines `    if (e !is CancellationException) {` / `        Log.w(tag, "$site: exception while the run was being cancelled; the run ends cancelled", e)` / `    }` | MUT | B6, R8: 2 |
| M-C11 | `$WC` | Delete the line `    context.ensureActive()` | MUT | B6, R8: 2 |

Derivation: only B6 and R8 throw a non-cancellation exception with the job cancelled. Under M-C10 the warning is missing.
Under M-C11 the helper returns, the error line is written and a `Result.failure` comes back.

**Follow through:** two sections in `failsets.txt` (new blob; 25 sections), 22 mutation runs, 27 Gradle runs, the "20 and
20" of I8 step 0, six more evidence files in 4.9, two `oldtext_check.py fixed` anchors (new blob).

**Record as equivalent:** deleting `if (e is CancellationException) throw e`. `ensureActive()` then throws the job's own
exception, which no test distinguishes.

### Could (not counted)

- **C-1.** Add to the helper's KDoc: "Call it from the run's own coroutine; inside a `coroutineScope` or `withTimeout`
  block the inner job decides." This changes the file's blob, line numbers and L18.
- **C-2.** Add to 2.1 "Cleanup": "`checkpointStore.write` commits synchronously and never suspends, so a cancel cannot
  separate an insert from its checkpoint; no `NonCancellable` is needed."
- **C-3.** One test, `MailException` thrown from append 2 after `job.cancel()`: `Result.Retry`, one `MailException`
  warning, no `run cancelled` line. It would pin S-1 (a) as intended behaviour and raise the test count to 20.
- **C-4.** Change N3 to "verified" with the reading in answer 4.
- **C-5.** Follow-up for story U-073: log the stop reason on the `run cancelled` line, on 2.12.0 only, behind an API 31
  guard, with the greps adjusted.

## What I could not verify

- **Recalled, not verified:** the ten-minute limit of ordinary jobs and when the system applies it.
- **Reasoned, not observed:** that a lost network reaches the worker as a `MailException` before the next check. The
  mapping in `K9MailTransport.java` was read; the order in a real stop was not seen.
- **Predicted, not run:** the failing sets of M-C10 and M-C11, and every red or green result in the plan.
- **Not re-checked:** the book chapters, the scratch compile, the blobs, and the path from the system's stop callbacks to
  `interrupt` (the plan's L9 says the same).
- **Read from the plan only:** U-075's edits, which are not in the working tree.

## Overall Verdict

**Verdict:** PASS (with recommendations on 2 criteria)

**Rationale:** The central decision, asking the running job rather than the exception, is right for every case the code can
reach. It holds on both library versions and is defended by a mutation of the obvious alternative. Cleanup needs no change,
and the tests cancel at deterministic points. What is missing sits around the change: the plan promises a log line that some
stopped runs do not write, it does not see that stops consume the retry budget, and two lines of the helper lack a
mutation. None of these blocks the build. S-1 and S-2 should be settled before the next device checks and the contract
change rely on them.

**Iteration:** 1

**Rework routing (FAIL only):** Not applicable (PASS).

## Phase Completion Report
---
artifact_id: "U-074"
phase: "plan-gate/expert-depth-check"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-074/expert-depth-check.md"
---
