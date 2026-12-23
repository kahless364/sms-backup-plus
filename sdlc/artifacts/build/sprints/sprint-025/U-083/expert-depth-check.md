---
artifact_type: gate-result
gate: expert-depth-check
gate_id: "expert-depth-check"
checkpoint: plan-gate
story_id: "U-083"
verdict: PASS
verdict_detail: "PASS with recommendations (0 must, 4 should, 7 could)"
severity: warning
iteration: 2
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-23T22:50:00Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-083/plan.md (Amendment A2, working tree, blob 9a62a5b28f7973cac848581ec0310d5467675ace)"
base_commit: "addddad1"
blockers: 0
---

# Gate Report: expert-depth-check — U-083, second pass (Amendment A2)

## Verdict: PASS with recommendations

The amendment is sound. Its reading of WorkManager 2.9.1 is right where I checked it, the held-run test is deterministic, no test can hang the build, and the tool does not pass blindly. Nothing here has to block.
Two faults would still pass all 970 tests; one of them would freeze WorkManager on a phone. Each can be closed with a few lines of test code.

- **S-1:** test S12 does not notice a listener that waits for its own cancel. On a phone that is a deadlock.
- **S-2:** the retry-cap refusal, put back for another app's backup only, passes every test.
- **S-3:** M-A29, the only injection for AC-5, runs last, behind the guards of another story.
- **S-4:** the device check does not read back the incoming schedule it restores.

S-1 and S-2 change test text, so they change blobs, and S-2 changes counts. If the planner does not take them now, they can go to a later story.

## 1. What I did

- **Read:** the plan in full; the three orchestrator notes; `WorkManagerScheduler.kt`, `BackupWorker.kt`, `WorkerRetry.kt` in full; `App.java` in part; the U-076 test class, the U-081 fixtures and tests, and the SMS harness.
- **Read as byte code** (`javap`, copies in a scratch folder): `WorkerUpdater`, `WorkerWrapper`, `Processor`, `CancelWorkRunnable`, `WorkSpec`, `WorkInfo`, `SerialExecutorImpl`, `AbstractFuture`; from work-testing `TestScheduler` and `SynchronousSerialExecutor`. All of version 2.9.1, in part.
- **Ran in the scratch folder:** the plan's tool, extracted from the plan (its blob is the stated one), on made-up reports; two small Java programs (sections 3 and 6).
- **Not done:** no Gradle, no test, no device. Statements on test results are derived.

## 2. Point 1: the held periodic run (G1)

| Question | Answer |
|----------|--------|
| How is it started? | `WorkManagerTestInitHelper` with a synchronous task executor and one real worker thread. No `TestDriver` call is needed: `TestScheduler` starts a periodic entry at once when it has no constraint, no delay and has not run yet |
| How is it held? | A `Worker` on a latch, released by the test or in `tearDown`, at most 60 s |
| What does `UPDATE` do to a `RUNNING` entry? | `updateWorkImpl` asks `Processor.isEnqueued(id)`. That is true, so it neither calls `Scheduler.cancel` nor schedules again. It rewrites the entry with the old state, attempt, last enqueue time and period count, and generation + 1. The result is `APPLIED_FOR_NEXT_RUN`. It does not stop, re-run or throw. L15 is right |
| Is the assertion right and sufficient? | Yes for the claim. Same id excludes the fallback, `isStopped` excludes a stop, and generation + 1 proves that the update arrived. The end state alone is weaker: C-3 |
| Is it deterministic? | Yes. `RUNNING` is written before `doWork`, the wait for the start is limited to 10 s, and the end is awaited through the single worker thread. There is no sleep |
| Can the run loop after its release? | No. The next period needs `periodDelayMet`, which nobody sets; and the updated entry has a network constraint |
| Can it leak? | Hardly. Each test has its own `HeldRun`, database and executor. `tearDown` does not wait for the thread: C-6 |

## 3. Point 2: the three tests "the caller does not wait"

The open results are `SettableFuture`s handed out by a stand-in for `WorkManagerImpl`. The call runs on a thread of its own and is awaited for 10 s. If the production code blocks, the assertion fails with "still waiting after 10 s".
**There is no hung Gradle run**; the longest case is about 20 s. This is better than a JUnit timeout rule, which would move the whole Robolectric test off its main thread. I recommend against such a rule.

Two gaps:

1. **S12 completes the state on the test thread, and its cancels return `null`.** Suppose the listener did `cancelWorkById(it.id).result.get()`. On a phone the listener runs on WorkManager's serial executor, and the cancel is queued behind it: it waits for ever, and with
   it all further work of WorkManager in that process. In the harness every task runs at once, so S1 to S10 pass. In S12 the `null` causes a `NullPointerException`, which the future logs and swallows (shown with Guava in scratch), after the cancel was recorded. S12 passes too. G8 does it right. → **S-1**
2. **Under M-A29 the caller's thread does not end.** `end()` interrupts once. `failureOf` catches that, the loop goes on to the second name and waits again. A small program with the same shape printed `terminated=false`. The test still fails as expected; one thread is left over. → C-1

## 4. Points 3 and 4: the matrix and the delays

**Matrix.** Sound.
- The attempt is set with `setRunAttemptCount`, and each case goes through the real `doWork`. The provider double and the recording transport replace the outside. The worker's start has no check of a permission or of the default SMS app.
- The tests cannot pass because a run ended early. "Backs up" asks for the uploaded SMS by its id. "Ends at once" asks for exactly one line, no query and no transport; afterwards a manual backup must upload the same SMS.
- Attempt 0 with auto backup off is covered for all three types (R1, R2, R8).
- **Missing:** `BROADCAST_INTENT` at attempt 4 or later. R7 runs it at attempt 0 only. M-A18 also refuses this type, yet its expected set is R15 and R16 only: the plan's own table shows the gap. The two older tests at attempt 4 without a type tag end in the same failure with or without the refusal. → **S-2**

**Delays.** The tests read `WorkInfo.initialDelayMillis`, which exists in 2.9.1. It is the stored delay of the request, not the time left. In G2 to G6 the entry is newly inserted, so the field means what the tests assume. After an in-place update of an entry that has not run, the next run is
the kept last enqueue time plus the *new* delay (`calculateNextRunTime`). That confirms the new javadoc sentence of E-11, which no test pins: C-5.

## 5. Point 5: the injections

- **Equivalent mutants:** none found. M-A13 is reachable only through a chain the test builds itself, as the plan says.
- **Compilation:** the plan reports that all 29 compile; I saw nothing against it.
- **Order or timing:** no expected set depends on the order of tests. M-A27 to M-A29 depend on the 10 s limit only in the safe direction.

| Fault | Caught? |
|-------|---------|
| Wrong name or wrong state in the cancel; the running run cancelled too | Yes: M-A1 to M-A5, M-A13, M-A14 |
| The rule applied to manual runs | Yes: R8, R17 |
| The refusal back for `INCOMING` only, or `REGULAR` only | Yes: R15 and R16 are separate |
| The refusal back for `BROADCAST_INTENT` only | **No**: S-2 |
| The listener waits for its own cancel | **No**: S-1 |
| The new operation does nothing on a device with degraded encryption (the gate every `schedule…` method has, copied) | **No**: every new test stubs "not degraded". C-4 |
| The settings page emits no event for the switch | Not by a unit test. Existing code; device step 5 shows it (`event`) |

## 6. Points 6 and 7: the tool, cost and order

Results of the tool on made-up reports:

| Input | Result |
|-------|--------|
| The right failure with the right reason | matches |
| The right test, failing with a set-up error | does not match: "failed for another reason" |
| A class with only the lock-file failure (`classMethod`) | does not match: "not run" for each test |
| The injected fault survives | does not match: "expected to fail, passed" |
| M-A16, the eight U-081 tests failing with a set-up error | **matches**: no reason is stored for them (the plan says so) |

A missing class, a renamed test and an empty folder are caught as well (by reading). Every other expected failure has a reason. The lock-file rule is in the decision table (D12), but D5 to D7 do not refer to it, and a surviving fault gets the same verdict word as a disturbed run: C-2.

**Cost.** 34 runs are proportionate. One injection per file could share a run without losing attribution, because each of the three basic test classes sees only one production file. That would save at most ten minutes and make `inj` and its restore more complicated. I advise against it.
**Order.** The story's own faults come first, with one exception: S-3.

## 7. Point 8: the device check

- **A waiting backup** is produced reliably: with one hour instead of 60 s there is time for two readings and the switch. The content trigger can take 15 minutes; three waits of 450 s cover that.
- **The cancel** is seen in WorkManager's database, by the noted id, with a control against a blind reading. That is the right source. `dumpsys jobscheduler` could confirm the system's side: C-7.
- **A running backup** cannot be observed sensibly: a run lasts about a second. The plan does not claim it, and S5 to S7 carry it.
- **"Not conclusive"** is defined for each reading. The `sync` rule stands in the commands of steps 1 and 7, the filtered extract in "Record". The restore is step 6, without a reading back: **S-4**.

## 8. Recommendations

### Must

None.

### Should

**S-1. Section 3.2, N-1, test S12.** Let the stand-in answer `cancelUniqueWork` and `cancelWorkById` with a mocked `Operation` whose `result` is a `SettableFuture` that stays open, instead of `null`. Replace `state.set(listOf(waiting))` by
`caller.assertReturns("the listener while its cancels are open") { state.set(listOf(waiting)) }`. Keep `contains` in the last assertion: `containsExactly` would change the sets of M-A1, M-A2 and M-A5. No failing set changes; both blobs of `$SWT` and the tool's do.
Optional: an injection in which the listener waits for the cancel (`cancelWorkById(it.id).result.get()`), expected set S12.

**S-2. Section 3.2, N-2.** Add `autoBackupOff_broadcastAtHighAttempts_backsUp() = assertBacksUpAtAttempts(BackupType.BROADCAST_INTENT, false, 4, 10)`. It is a guard. It joins the sets of M-A10, M-A16 and M-A18. The counts change: 43 new tests, 971 at the end, and the case counts of the runs.
Add a row to the matrix in 5.1. `SKIP` at a high attempt has the same gap; it is worth one line if the file is changed anyway.

**S-3. Section 4.8 and I4, the order.** Run M-A29 directly after M-A15. Then M-A18 to M-A20, the re-runs M-A16 and M-A17, then M-A21 and M-A25 to M-A28, and last M-A22 to M-A24. An early stop then costs only guards of U-076. The ids stay; only the sentence on the order changes.

**S-4. Section 9a, step 6.** After `tap "<NOTED>"` open "Incoming schedule" once more, run `ui checked`, expect `checked=<NOTED>`, and leave with `KEYCODE_BACK`. `trigger` at least 1 proves only that some setting changed, not that the owner's value is back.

### Could

**C-1. 3.2, `CallerThread`.** Make its thread a daemon thread, and correct the comment of `end()`: it returns after at most ten seconds, and a call that waits a second time is left behind (M-A29).

**C-2. 3.3, 4.0 and section 7.** Let `inj` write `survived` when the tool prints "expected to fail, passed" and nothing else is wrong; that is a finding, not a disturbance. Add "except row D12" to D5, D6 and D7. For the eight U-081 tests of M-A16, a reason such as `end of the run` where it fits would close the last gap.

**C-3. 3.2, G1 and S5.** Compare the end as `ENQUEUED after 0`, with `runAttemptCount`, as S2 does. A run that ended in a retry or a stop is also `ENQUEUED`, but keeps its attempt number.

**C-4. 3.2, N-1.** One guard: encryption degraded, auto backup switched off, a waiting `INCOMING` entry is still cancelled. It protects against a later "alignment" with the gates of the `schedule…` methods.

**C-5. 3.2, N-4.** One guard for the first new sentence of E-11: `scheduleRegular()`, then `scheduleBootup()` on an entry that has not run; same id, delay 60,000 ms.

**C-6. 3.2, `tearDown` of N-1 and N-4.** After `shutdownNow()` add `awaitTermination(10, SECONDS)`, so that a held run of a failed test has ended before the next test starts.

**C-7. 9a, step 5.** Record the number of the app's jobs in `dumpsys jobscheduler` before and after the switch, as information and not as a pass criterion.

## Overall Verdict

**Verdict:** PASS with recommendations

**Rationale:** The library facts behind the new tests hold, the waits are bounded, and the evidence supports the plan's claims. The recommendations close two gaps in the tests, improve the order and complete one restore.

**Iteration:** 2

## Not verified

- No test was run: whether G1, G7, G8 and S12 behave as labelled on Robolectric is first shown at I1 (D6).
- That the two faults of S-1 and S-2 survive is derived from the test text and the byte code, not observed.
- I did not compile the plan's Kotlin again or derive the 29 failing sets a second time in full; I read them and found no error.
- The device procedure was read only.

## Phase Completion Report
---
story_id: "U-083"
phase: "plan-gate/expert-depth-check"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-083/expert-depth-check.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
---
