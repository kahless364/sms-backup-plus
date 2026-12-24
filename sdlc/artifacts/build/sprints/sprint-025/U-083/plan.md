---
artifact_type: plan
story_id: "U-083"
gate_id: "planning"
checkpoint: "planning"
verdict: "PASS"
agent: "Solution Architect"
timestamp: "2026-12-24T00:06:00Z"
iteration: 1
amendment: "A4"
base_commit: "6df7393f"   # PLAN_HEAD of iteration 1 and A1; A2 and A3 were written at addddad1, where every start blob is met; the start commit is read at I0
contracts_verified:
  - CNTR-MODERNIZATION-004   # version 5, approved
risks_identified: 14
---

# Implementation Plan: U-083 — Switching Auto Backup Off Cancels the Automatic Backups That Are Waiting and Lets One That Is Running Finish (CNTR-MODERNIZATION-004 v5, Rule 4b)

**The change in two sentences.** When the settings event arrives with auto backup off, `App` calls a new scheduler operation,
`cancelWaitingAutomatic()`, which cancels the content trigger by name and each *waiting* `REGULAR` and `INCOMING` entry by its id.
Every `INCOMING` or `REGULAR` run that starts while auto backup is off ends at once with success and one log line.

**Planning state.** Planned at `6df7393f` on `sdlc/modernization-plan`; the start texts were those the plans of U-076, U-077 and U-081 produce. **Amended (A2) at `addddad1`:** those three stories are built and closed, and the start
blobs are exactly the predicted ones. Nothing was built or run with Gradle, and no test was run. All Kotlin and Java below was compiled for A2, and what A3 changed again for A3, in a scratch folder with the build's compiler and library versions (section 10, S22, S29).

## Amendment A4 (after the code review; a rework step, I6)

I0 to I5 are done and confirmed: 14 of 46 tests red at the start, 30 of 30 injections detected, 974 tests green, all blobs as planned. The code review found no fault in the code and one blocker in the evidence (B-1): the log calls the order of reading, cancel and start untestable, and that is not true for work-testing 2.9.1. **A4 plans one step, I6, for a third developer session.**
**Nothing recorded in I0 to I5 changes:** the four production files, the five test files and M-A1 to M-A30 keep their blobs. New: `$ORT`, M-A31. Changed: the tool.

| Point | Change | Place |
|-------|--------|-------|
| B-1, S-5: the unverified claim | A probe with a task executor the test steps by hand: a start before the reading, between the reading and the cancel, and behind the cancel. Three tests in a fifth new file; M-A31 breaks all three. One run as written; otherwise the fallback, which restores the tree of I5 | I6; N-5; M-A31; D16; 2.2; L19 |
| The log | The replacement of the last runtime claim, for both outcomes | I6, "The log" |
| The tool | Writes and checks N-5; `text end`, and with it `clean`, is right with and without the probe and says which (`probe=yes`, `probe=no`) | 3.3; section 3 |
| The end gate | Once more if the probe is kept (977 tests). The APK of record stays I5's: same production blobs | I6 step 5 |
| Counts for both outcomes | Kept: 49 new tests, 977, 31 injections, 38 Gradle runs. Fallback: 46, 974, 30, 36 | 5.3 |
| W-2: the step from the switch to the event | Declined here, with reasons and a sketch; to story U-086 | 8.5 |
| W-3: what U-073 has to read again | The list in full | Section 9 |
| Commit list and commands | Both outcomes | Section 9 |
| S31, and the remark on `App` in I5 step 2 | Corrected | Section 10; I5 |

## Amendment A3 (2026-12-23, after the plan gates' second pass; ruling 171; before the build)

Gates on Amendment A2: plan review PASS, contract verification PASS, depth check PASS with recommendations; no blocker. Ruling 171 accepts SC-8 to SC-11. The changes are worked into the sections; the text there governs. **No production file changes:** the end blobs of the four
production files and of `$FGT`, `$APT`, and the injections M-A1 to M-A29, are byte-equal to A2. Changed blobs: `$SWT`, `$RNT`, `$RGT`, the tool. New figures: **46 new tests (14 red), 974 at the end, 30 injections, 35 Gradle runs, two sessions.**

| Recommendation | Taken? | Change, and where |
|----------------|--------|-------------------|
| Depth S-1: S12 misses a listener that waits for its own cancel | Taken, with the injection | N-1: the cancels return an open `Operation`, the state is completed on the caller's thread; M-A30 (4.8), expected set S12 |
| Depth S-2: the old refusal back for another app's backup only | Taken, `SKIP` too | N-2: R19, R20. `SKIP` runs through `doWork` like the others but uploads nothing, so R10's body became the helper `assertSkipSetsTheWatermark` and each test is one line. Sets of M-A10, M-A16 (R19, R20) and M-A18 (R19) |
| Depth S-3: the order of the injections | Taken | Table 4.8 stands in the order of the runs; `ORDER` in 4.0; I4 |
| Depth S-4: the restored schedule is not read back | Taken | 9a, step 6 |
| Plan review F-1: the hand-over between two sessions | Taken; two sessions are the normal case | Section 9 (trigger, what is written, what runs first); I0 step 4; I1 step 2; `nxt` in 4.0 |
| Plan review F-2, depth C-1: the thread left behind | Taken | N-1, `CallerThread`: daemon thread, comment of `end()`; 4.8, below the table |
| Plan review F-3: the screen may be off | Taken | 9a, steps 5 and 6 |
| Plan review F-4: SC-8 to SC-11 "to be ruled" | Taken | 8.4, Verdict, completion report |
| Plan review F-5 to F-8 | Nothing to do here | F-5 and F-6 are the orchestrator's (the story file); F-7 and F-8 ask for nothing |
| Depth C-2: a surviving fault, the lock-file row, U-081's eight tests | Taken | 3.3 (`SURVIVED`, `CAPWHY`), 4.0 (`inj`), D5 to D7, D10a. The eight reasons come from U-081's own evidence of the same fault |
| Depth C-3: the end of a held run | Taken: two words more tell a success from a retry or a stop | N-1, S5; N-4, G1: `ENQUEUED after 0` |
| Depth C-4: degraded encryption | Taken: Rule 4b has no such condition, and copying the neighbours' gate is a likely slip. It is **red** at the start, not a guard, because `cancelAll()` never named `INCOMING` | N-1: S13; in the sets RED and M-A1 |
| Depth C-5: E-11's first sentence | Taken: it pins the one new statement of the javadoc no test watched, at no extra run | N-4: G9; in the set of M-A21 |
| Depth C-6: the end of the worker thread | Taken | `tearDown` of N-1 and N-4 |
| Depth C-7: the app's jobs before and after the switch | Taken as information only | 9a, step 5 and block |
| Contract R-1: the known limit in Rules 4a and 4b | Taken | 8.2 (X-10, X-11); 8.1 names the gap; SC-8; 2.2, Q6 |
| Contract R-3: a pointer to the removed list in the v4 changelog | Taken; A2's statement that none remains was wrong | 8.2 (X-12, X-13); S27 |
| Contract R-2, O-1 | The orchestrator's (BUG-043; the story's front matter) | SC-8 |
| Contract R-4, R-5 | Noted for a later change | Section 9, "Hand-over" |

## Amendment A2 (2026-12-23, after stories U-076, U-077 and U-081; rulings 169 and 170's sprint; before the build)

(Counts, blobs, sets and "to be ruled" in this section are those of A2; where they differ, Amendment A3 and the sections govern.)

The design and the eight production edits of iteration 1 stand. A2 adds 17 tests, 12 injections and one javadoc edit, and brings the conventions, the decision table and the device check up to the engagement's newer rules. The changes are worked into the sections; the text there governs.
**No statement of production code is added.** Changed blobs: the port (javadoc), `$SWT`, `$RNT`, `$APT`, the tool; new: `$RGT`. The end blobs of `App.java`, `WorkManagerScheduler.kt`, `BackupWorker.kt` and `$FGT`, and the injections M-A1 to M-A17, are byte-equal to A1, so story U-084's expected
start of `BackupWorker.kt` still holds.

| Addition or correction | Change | Place |
|------------------------|--------|-------|
| Ruling 169, point 1: a running regular backup and a restart's registration | Test G1, injection M-A21; what it proves and what not | N-4; 4.8; 5.1; L15, L17; 8.1 |
| Point 2: first-run delays; no blocking read | G2 to G6 with M-A25, M-A26; G7, G8 with M-A27, M-A28 | N-4; 4.8; 5.1 |
| Point 2, applied to this story's own operation | S12 with M-A29: AC-5 was checked by reading only | N-1; 4.8; section 6 |
| Point 3: the race of SR-2 | Closed for "auto backup off" by E-8; **not closed for "Never"**: the window is stated, SC-8 | 2.2 (Q3, Q6, the paragraph below the table); R13; SC-8 |
| Point 4: U-076's guards T24 to T30 | All seven: M-A21 to M-A24, three runs beyond the one G1 needs; reasons given | 4.8, below the table |
| U-081 F-1 and Q-1 | R13 to R18 (attempts 4 and 10; the manual type too); M-A18 (QA's fault), M-A19; M-A16 now runs `$RNT` as well | N-2; 4.8; the matrix in 5.1 |
| U-081 O-4: its tool judged injections by test name only, and counted a skip as a failure | The tool checks the reason of every expected failure except those of U-081's own set; a skipped test is a mismatch | 3.3 |
| U-077 F-3 | A3, A4, M-A20; which conditions there are | N-3; 5.1, last paragraph |
| U-076 R-10 | E-11, javadoc of `scheduleBootup()` | 3.1; SC-9 |
| Moved lines | Table of the lines the story quotes; the plan itself quotes none | 1.1 |
| Counts | 928 at the start; 42 new tests, 13 of them red; 970 at the end; 29 injections; 34 Gradle runs | I0, I1, I2, I4, I5; 5.1, 5.3; D5; section 9 |
| Rulings 136 and 138 | `ref` after every run; no refresh or write of the verification file | 4.0; D11; section 9 |
| Ruling 133 | The work folder comes from the brief | 4.0; section 9 |
| The framework's hooks | Not the developer's files; no check trips on them | 4.0; D15; section 9 |
| The APK is not byte-reproducible | The end APK is saved at the gate and installed from there; no hash is compared across builds | 4.0; I5 step 2; 9a step 1 |
| Ruling 168 (Truth's nested failure class) | The tool does not judge by class | 4.0 |
| Today's device checks | `sync` and a wait; `adb reboot`; a narrow log extract; the device's settings and what the check does with each | 9a |
| Close-out edits | K-4 is the last item; every old text checked on the contract as it is now | 8.2 |
| Not taken over | SR-6 (an optional change of a log line in the protected registration path) | SC-11 |

New scope concerns: SC-8 to SC-11. The inexact comment that Amendment A1 names below stays: this amendment does not touch the scheduler's text.

## Amendment A1 (after the plan gates)

(Counts and blobs in this section are those of A1; where they differ, Amendment A2 and the sections govern.)

Gates on iteration 1: plan review PASS (no blockers), contract verification PASS, depth check PASS with recommendations. The seven scope concerns are accepted (ruling 137; dated
note in the story). The changes are worked into the sections; the text there governs. **Text and commands only:** the new files N-1 to N-3, the edits E-1 to E-10, the tool and
the 17 injections are byte-equal to iteration 1, with the same blobs. Nothing is declined.

| Finding | Change, and where |
|---------|-------------------|
| Plan review O-1: from step 3 the first tap of step 6 would switch auto backup **off** | 9a, steps 3 and 6: step 6 opens the app, reads from the database whether auto backup is on, and taps "Auto backup" only if it is off |
| Plan review O-2: a missed tap read as a failure | 9a, step 5: without a tap the block prints `NOT CONCLUSIVE` and makes no reading. Added: `event`, which shows that the tap reached `App` |
| Plan review O-3: `agree=yes` does not exclude a short copy | 9a, "When a reading counts": both values are read |
| Plan review O-4: the LF recovery form gives `clean=NO` here | I3, recovery note: the `--filters` form |
| Plan review O-5: Q2 with auto backup on again | 2.2, Q2 |
| Depth S-1: a late cancel can stop an `INCOMING` run after off and on at once | 2.2 (second bullet, the "no case" sentence, Q4); R10; SC-7; section 11, Reliability. The KDoc in E-7 leaves this case out: see below |
| Depth S-2: missing alternatives | 2.6 (five rows); 2.3 (the reason against self-cancelling) |
| Depth S-3: the process dies before the listener runs | 2.2, Q5 |
| Depth S-4: what the user sees | Section 11, Usability |
| Depth C-1: L9 only half shown at I1 | L9 |
| Depth C-2: the leftover's cost | 2.3, R5 |
| Depth C-3: which lines the AC-8 test counts | 5.1, below the table |
| Depth C-4, contract O-4: `\|` in the commands of 8.2 | The commands moved out of the table into one fenced block; the table keeps condition and result, so no unusable copy is left |
| Depth C-5: a way out for SC-3 | SC-3 |
| Contract O-2: a pointer to the removed list | 8.2, "Together with X-5b" |
| Contract O-1, O-3 | The orchestrator's; nothing here |
| Ruling 137: SC-3 is a known limit the owner is told | 8.5 |

**One comment stays less exact than this plan.** The KDoc of E-7 says that a run which starts between the reading and the cancel is ended at once by the worker "anyway". That holds unless auto backup is
switched on again in the same moment (Q4). Correcting it would change the scheduler's end blob and eight injection blobs, all checked by the gates, for two taps within milliseconds. A
later edit of that file can add the half-sentence.

## 0. Binding Inputs

| Input | What it binds |
|-------|---------------|
| Story `sdlc/artifacts/build/sprints/sprint-025/U-083-auto-backup-off-cancels-waiting-backups.md` | AC-1 to AC-17, IC-1 to IC-3, five start conditions, P-1 to P-5, the Terms |
| The owner's decision of 2026-12-22 (decision appendix, Record 26) | "a backup that is already running finishes"; not decided again here |
| Ruling 119 (Record 33) | Another app's backup is not automatic here; a leftover `REGULAR` registration that starts and ends at once is acceptable |
| CNTR-MODERNIZATION-004 version 5 (approved) | Rules 1, 4, 4b, 7; the cancellation block; K-4; the caller note; the port javadoc note |
| DES-MODERNIZATION-005 (approved) | The validation row "Auto backup switched off" |
| `sdlc/artifacts/build/change-records/CR-018-cntr-004-v5-cancellation-waiting-backups-retry-cap.md` (implemented) | Close-out edits X-5a, X-7, X-8, X-5b: the orchestrator's (8.2) |
| Plan of U-081, concern SC-2, accepted by ruling 129 | The stale KDoc on the retry cap in `WorkManagerScheduler.kt` is corrected here (E-6) |
| Rulings 73, 81, 104, 116, 118, 121, 122; Record 18 | Self-test; dependency checks; patterns section; scratch guard; lock-file rule; coverage by production file; no `diff` or `cmp` |
| REQ-MODERNIZATION-015 AC-13 (as amended by CR-016) | The counting rule (5.3) |
| (A2) The story's three orchestrator notes of 2026-12-23; ruling 169 (Record 62) | The additions of Amendment A2 |
| (A4) `review-code.md` (B-1, W-2, W-3), `review-security.md` (S-5) | Step I6 |
| (A3) Ruling 171 (2026-12-23), and the three gate reports at iteration 2 | SC-8 to SC-11 accepted; the changes of Amendment A3 |
| (A2) Rulings 133, 136, 138, 168; Records 20, 62, 63, 65 | Work folder; repository refusals; Truth's class; device settings, the flush after an installation, the APK, the log extract |

## 1. Assumption Ledger

"read" = read for this plan, at `6df7393f`, in the predicted start tree, or in WorkManager **2.9.1** and work-testing 2.9.1 (`javap -p -c` on
the AARs of the local Gradle cache).

| # | Statement | Status |
|---|-----------|--------|
| L1 | `cancelWorkById` and `cancelUniqueWork` set every entry that is not `SUCCEEDED` or `FAILED` to `CANCELLED`, then call `Processor.stopAndCancelWork`; neither looks at the state | read (`CancelWorkRunnable`) |
| L2 | `getWorkInfosForUniqueWork` runs its query on the serial task executor and completes a future; a listener with a direct executor runs there, right after the query, or on the caller's thread if the future is already complete | read (`WorkManagerImpl`, `StatusRunnable`) |
| L3 | Both cancels are posted to the same serial executor, so they run in the order of the calls | read |
| L4 | `trySetRunning` writes `RUNNING` **before** `doWork` can be called; it starts only an `ENQUEUED` entry | read (`WorkerWrapper`) |
| L5 | A finished period sets `ENQUEUED`, attempt 0, `periodCount` + 1 (`resetPeriodicAndResolve`) | read |
| L6 | The handler runs on the main thread: `FlowCollectHelper` collects on `Dispatchers.Main.immediate` | read |
| L7 | The setting is stored before the handler sees the event: the listener posts the event, and the preference stores its value when the listener returns | read in the app; the library part read by the story, not observed |
| L8 | Harness: the task executor is synchronous, the worker executor is the test's single thread. A plain `Worker` without constraint or delay starts inside `enqueue`, and its entry stays `RUNNING` while `doWork` waits | read (`TestScheduler`, `SynchronousSerialExecutor`, U-076's L8 to L13); **shown at I1** (5.2) |
| L9 | In the harness an entry that asked for a retry stays `ENQUEUED` (`TestScheduler.schedule` passes over an entry that is backed off) and a finished period does not start the next one | read; the retry half shown at I1 (S2), the periodic half at I2 (S5 after its release) |
| L10 | Robolectric creates the real `App`, Hilt injects it, and `onCreate` subscribes to the event. Evidence: the manifest names `App`; `WorkerLogs.kt` records that the migration `App.onCreate` starts with the *injected* `preferences` runs in every test | read; **shown at I1** by the guard test for "on" |
| L11 | `App.scheduler` is package-private and not final, so a test in `com.zegoggles.smssync` can replace it | read |
| L12 | U-076's `failureOf(Future<*>)` and the imports `Executor`, `Future` are in the start text; `androidx.work.*` covers `WorkInfo` | read |
| L13 | No other class implements `BackupScheduler`; tests use Mockito mocks of it | read (`git grep`) |
| L14 | The Kotlin and Java compile, and the red, guard and failing sets are right | compiled outside Gradle for A2 (S22); the sets derived twice (section 10, S10, S23); proved at I1 to I4 |
| L15 | (A2) `UPDATE` over a running periodic entry: `Processor.isEnqueued(id)` is true, so neither the scheduler's cancel nor a new scheduling runs; the entry is rewritten with its old state, attempt and period count and with generation + 1; nothing stops a worker | read (`WorkerUpdater.updateWorkImpl`); **shown by G1** |
| L16 | (A2) `UPDATE` asks for the type (one-time or periodic) before it asks for the state, so a one-time entry fails it in every state; over a `CANCELLED` periodic entry it deletes it and inserts the new request | read (`WorkerUpdater.enqueueUniquelyNamedPeriodic`); G3 to G6 |
| L17 | (A2) A run that ends after its entry was updated is resolved by its id, not by its generation: it goes back to `ENQUEUED` with the next period | read (`WorkerWrapper.onWorkFinished`, `resetPeriodicAndResolve`); **shown by G1** |
| L18 | (A2) With the stand-in, `scheduleBootup()`, the listener on the `UPDATE` and `cancelWaitingAutomatic()` run on whatever thread calls them, and an open `SettableFuture` holds a reader until it is completed or interrupted | read; **shown by G7, G8, S12** at the red run and M-A27 to M-A30 |
| L19 | (A4) With a configured task executor the test helper builds `SerialExecutorImpl` over it (first in, first out, one task handed over at a time) and keeps its main-thread step synchronous; a start is two tasks, and a reading and a cancel are one task each | read (`WorkManagerTestInitHelper`, `TestWorkManagerImplKt`, `SerialExecutorImpl`, `WorkLauncherImpl`, `StartWorkRunnable`, `Processor.startWork`, `WorkerWrapper`, `CancelWorkRunnable`, `StatusRunnable`); **shown or not at I6** (O1 to O3) |

### 1.1 The start text of each file

| File | Touched before by | Start blob (predicted; **met at `addddad1`**, A2) |
|------|-------------------|------------------------|
| `App.java` | U-077 (E-2 to E-4) | `474f54a6d800c2e814934df3ae3c74e28551c2f6` |
| `scheduler/BackupScheduler.java` | U-076, then U-077 (E-5) | `c804cb4701f9f645036d4d76f0258a7f30cdf861` |
| `scheduler/WorkManagerScheduler.kt` | U-076 | `bc397dda565d19272bb8b651b9103a384bfb32be` |
| `service/BackupWorker.kt` | U-081 (E-1 to E-5) | `e59f4e6dd3293c6f49102c95d4c6c0ef01f201a7` |
| `BackupWorkerForegroundTest.kt` | nobody | `4eddf9226a10d3b311334e430eea5a08dbdb0fe0` |

All eight stories before this one are `done` at `addddad1`, U-071, U-072 and U-078 among them, and none left another text in these files. Each old text of E-1 to E-8, E-10 and E-11 stands there exactly once. U-076's test class,
which M-A21 to M-A24 run, is at `d37fa56ca079a4d7a1a2acc84741d12453211208`. If any blob differs, I0 stops (D2).

**Lines the story quotes, as they stand at `addddad1`** (for the reader; every edit is located by its text):

| File | In the story | Now |
|------|--------------|-----|
| `App.java` | `:120`, `:141`; `:290`; `:358-361`; `:373-385` | `:119`, `:140`; `:289`; `:357-359`; `:371-383` |
| `scheduler/BackupScheduler.java` | `:36`; `:145-165` | `:36`; `:158-178` |
| `scheduler/WorkManagerScheduler.kt` | `:139`; `:309-316`; `:398-432`; `:403-407` | `:148`; `:399-406`; `:488-522`; `:493-497` |
| `service/BackupWorker.kt` | `:122`; `:125` | `:125`; `:124`; the anchor of E-8 is `:129` |
| `BackupWorkerForegroundTest.kt` | `:205`; `:326`; `:346` | the same |

### 1.2 Tests that start an automatic run (story P-4)

`git grep` over `app/src/test` at `6df7393f`, repeated at `addddad1` with the tests of U-076 and U-081: only `BackupWorkerForegroundTest` builds a `BackupWorker` with the tag
`INCOMING` or `REGULAR`, in the two tests AC-11 names. All others use `MANUAL`, `SKIP` or no tag; in the scheduler tests `BackupWorker` never runs, because its
network constraint is never met. The later plan of U-082 uses `MANUAL` and `SKIP` only (its L4).

## 2. Design

### 2.1 What is read, cancelled and left

| Unique name | At the switch-off | Later starts while off |
|-------------|-------------------|------------------------|
| `CONTENT_TRIGGER` | cancelled by name, in every state | none (cancelled) |
| `REGULAR`, `INCOMING`: `ENQUEUED`, `BLOCKED` | **cancelled by id** | none |
| `REGULAR`, `INCOMING`: `RUNNING` | **left**; its worker is not stopped | end at once (2.3) |
| `REGULAR`, `INCOMING`: finished | nothing | - |
| `BROADCAST_INTENT`, `MANUAL`, `SKIP`, `RESTORE` | not read, not cancelled | run as today |

`BackupType.isBackground()` is also true for `BROADCAST_INTENT`, so it is not used (contract, Rule 4b). `BLOCKED` cannot occur with the
app's own requests (it builds no chains); it is covered because the contract names it.

**The operation never blocks.** The handler runs on the main thread (L6), so `get()` on an open future would wait there for the
database. Instead the operation adds a listener with a direct executor and returns; the listener calls `get()` on a completed future (AC-5).
It is the technique U-076 uses for the result of its `UPDATE`, and it reuses that story's `failureOf`.

**If the state cannot be read,** one warning per name gives the failure's class, never its text, and nothing is cancelled by state: cancelling by
name could stop a running backup. The rule at the start (2.3) still holds. An uncaught `ExecutionException` in that listener could end the app, because
WorkManager's future catches only `RuntimeException` from a listener.

### 2.2 The race, and what remains of it

Facts: the setting is stored (L7), *then* the handler posts the reading (L2). A run writes `RUNNING` (L4), *then* `doWork` reads the setting.

- **A run that passed the check at its start** read "on", so before the setting was stored. It was `RUNNING` before that. The reading comes later, so
  it sees `RUNNING` and leaves the run. Or the run is over and its entry waits again; then it is cancelled, as the decision says.
- **An entry read as waiting that starts before its cancel runs** is stopped. That run reads the setting after "off" was stored, so it would have ended at once. The one exception is Q4.

As long as auto backup is not switched on again in the same moment, the two rules together leave no case in which a backup that has begun to work is stopped by the switch. The contract's known limit (1)
stays true as written (such a run is stopped), and apart from Q4 it costs nothing. The tests of I1 to I5 run every task at once and cannot show this order. Step I6 probes it on WorkManager's own queue (N-5): O2 for the first bullet, O1 for the second, O3 for a start that comes behind the cancel. If the probe has to be
taken out again, the order rests on reading, and the log says what was tried.

What remains:

| # | Case | Effect |
|---|------|--------|
| Q1 | Read as `RUNNING`, ends a moment later and waits again (a retry, the next period, a stop by the system) | Nobody cancels it then. Its next start ends at once |
| Q2 | The content trigger's worker read "on" just before the switch and enqueues `INCOMING` after the reading | The entry waits for its delay (at most one hour); its start ends at once. If auto backup is on again by then, it runs as an ordinary incoming backup |
| Q3 | U-076's repair registers `REGULAR` just after the switch (its R4; security review SR-2): the repair has read "on", the switch then posts its reading and its cancels, and the repair's enqueue comes behind them | **No backup runs:** each start ends at once (E-8). The registration stays, like the leftover of 2.3, until the next settings event or app update; a restart does not remove it, because `BootReceiver` is off with auto backup |
| Q4 | **Off and on again within milliseconds** | `REGULAR`: a late cancel meets only the old id, which `cancelAll()` has ended; the new registration has another id. That is why the operation cancels by id (AC-4). `INCOMING`: `cancelAll()` does not touch it, so a late cancel can still end the old entry, **also one that has just started and read "on"**. Accepted: the watermark covers only confirmed messages, and the new regular registration, or the next trigger when the regular schedule is "Never", takes the rest |
| Q5 | The process dies before the listener has run | The waiting entries are stored in WorkManager's database and survive, and so does the content trigger if its cancel had not run either. Starting the process does not emit the event, so they stay registered until the next settings event or app update. `scheduleIncoming()` declines while auto backup is off, and each `INCOMING` or `REGULAR` start ends at once |
| Q6 | The same race as Q3, but the owner sets the regular schedule to **"Never"** while auto backup stays on | **Not closed by this story, and against the contract's Rule 4a** (8.1; ruling 171). The user would see "Never" and still get regular backups at the old interval. It ends at the next restart, app update or change of an automatic-backup setting, each of which cancels `REGULAR` |

**SR-2 (ruling 169, point 3): closed for "auto backup off", stated for "Never".** The window lies between two statements of `onRegularUpdateResult`, and exists only when an `UPDATE` has failed: normally once, on the first restart, update or
settings event after an upgrade from a build before U-076, and otherwise after an error inside WorkManager. The owner would have to use the setting within that instant. The switch-off path cannot close it: whatever `cancelWaitingAutomatic()` posts
can be overtaken by an enqueue posted later. Only the repair itself can, by reading its gates once more after its enqueue has completed. That is a change of U-076's registration path, which AC-14 forbids here: SC-8. No test
pins Q6, because it would pin a fault; the closed half is held by R2 and R14, since the start rule does not ask who registered the run.

### 2.3 The rule at the start of a run

In `doWork`, after the type is known and the user-started foreground request is behind, directly before `val runAttempt`: if the type is `INCOMING` or
`REGULAR` and `preferences.isAutoBackupEnabled` is false, write `BackupWorker: skipped, auto backup is off (type=…)` at INFO and return
`Result.success()`. Nothing before this line reads a message or connects, and automatic types never ask for the foreground (story P-3).
- **Success, not failure or retry:** a retry would come back for ever; a failure would be recorded as one although nothing failed.
- **Read once.** A run in progress is not cut short when the switch is used.
- **Nothing is lost.** The watermark and the look-back record stay, so the next backup selects the same messages.

**Periodic work left to finish (the leftover).** A `REGULAR` run that was running at the switch returns to `ENQUEUED` (L5) and stays registered. Each
period starts, writes the line, ends with success and is registered again, until the next settings event with auto backup off or an app update
cancels it (contract, known limit (2); ruling 119). **Its cost:** 24 h / 30 min = at most 48 empty starts a day, 24 h / 2 h = 12 with the default schedule; each waits for its network constraint, reads one setting and writes one line. **The worker does not cancel its own entry:** the ruling accepts the leftover, the
contract describes it, and the run has to end with success (2.6).

### 2.4 The handler in `App`

`rescheduleJobs()` runs for every settings event: a changed setting, the call-log permission granted in the settings, an app update.

| Auto backup | Calls to the scheduler | Change |
|-------------|------------------------|--------|
| on | `cancelAll()`, `scheduleRegular()`, `scheduleContentTrigger()` if the incoming delay is above 0 | none |
| off | `cancelWaitingAutomatic()` | was `cancelAll()` |

`setBroadcastReceiversEnabled` runs before it, unchanged: `BootReceiver` is disabled while auto backup is off.

**Switching on again while a left run is still running.** `cancelAll()` stops a running `REGULAR` run, as every settings event does today (out of scope by
the story). `scheduleRegular()` then finds a `CANCELLED` entry, deletes it and registers a new one, so there is one registration and it starts soon; it
continues above the watermark. A left `INCOMING` run is not touched. See SC-3.

### 2.5 The two feasibility points

| Point | Outcome |
|-------|---------|
| **P-1: can the harness hold a job in `RUNNING`?** | **Yes, by reading (L8).** A plain `Worker` waits on a latch on the harness's worker thread. The probe is the red run itself: two tests assert `RUNNING, worker stopped: false` as a precondition before the call, and the `REGULAR` test must then fail with `CANCELLED, worker stopped: true`, which shows that `cancelAll()` stops it. No throw-away file. Stop rule: D6 |
| **P-2: can `App`'s handler be driven?** | **Yes, by reading (L10, L11), without a seam.** The test takes the real `App`, replaces its injected `scheduler` with a mock, emits the event and idles the main looper. The guard test for "on" is the probe: it passes at I1 only if the event reaches the handler. Stop rule: D6; then a scope concern, never a seam in `App` |

**What the tests of Amendments A2 and A3 add to that risk** (compiled and reasoned, not run; the red run is their probe too):

| Tests | What only the first Robolectric run can show |
|-------|----------------------------------------------|
| G1 | That WorkManager's own `UPDATE` leaves the held run alone in the harness and that the run ends normally after it (L15, L17). It stands on the same hold as S5 and S6: if they fail at a precondition, so does G1 |
| G2 to G6, G9, S13 | Little: U-076's tests use the same seeds, barrier and accessor |
| G7, G8, S12 | That scheduler calls from a second thread and a stand-in whose results stay open behave as read (L18). U-076's T32 used the stand-in on the test thread |
| R13 to R20, A3, A4 | Little: the same paths as R1 to R12, A1 and A2, with other numbers |

If one does not behave as labelled, row D6 stops the build; nothing is adjusted.

**What the held-worker tests prove, and what not.** They run against WorkManager's own database, processor and cancel code, so they show that the
operation leaves a truly running entry alone and that its worker is not stopped. They do not show the order of tasks (2.2; for that N-5, step I6), the
behaviour of the real `BackupWorker` while held (a plain worker stands in; the operation never looks at the class), or anything about Android's job scheduler.

### 2.6 Alternatives not chosen

| Alternative | Why not |
|-------------|---------|
| `cancel(INCOMING)` in `App`, or `INCOMING` in `cancelAll()` | Both stop a running backup; the second would also drop a waiting backup at every settings change |
| No cancel at all, only the rule at the start | It would be enough for "no automatic backup starts", and it is the part that carries the guarantee. It is not enough for the owner's word "cancelled": entries would stay registered, wake the app only to do nothing, and an `INCOMING` entry could still run if auto backup came on again within its delay. Rule 4b and AC-1 ask for `CANCELLED` |
| The worker cancels its own entry by its `id` when it finds auto backup off | Safe against a new registration, and it would remove the leftover. But the run would end as `CANCELLED`, while the contract asks for `Result.success()` and describes the leftover (limit 2; ruling 119). The gain is only the leftover's empty starts |
| `cancelAllWorkByTag` | Also stops running work, like the cancel by name |
| `UPDATE` with a long delay or a constraint that is never met | The entry stays registered instead of being cancelled, and switching on again would have to undo it |
| `pruneWork` | Removes only records of finished work; cancels nothing |
| `get()` on a background executor | A second thread and an executor to own, for a call the library already makes asynchronous |
| `getWorkInfosForUniqueWorkFlow` or LiveData | Needs a scope and an end; one reading is enough |
| `WorkQuery` over both names and two states | One reading instead of two, but the count of running entries for the log line would need another; no gain |
| A fake `WorkManager` for the tests of a running entry | Would prove only the decision, not that the entry keeps running. Used for one case that cannot be produced otherwise: an unreadable state |

## 2a. Patterns, Anti-Patterns and Sources

Books are recalled, not opened.

**Patterns**
- **Ports and Adapters** (Cockburn, 2005; recalled). The port states the intent, "cancel what waits"; the states and ids stay in the adapter.
- **Guard Clause** (Fowler, *Refactoring*, ch. 10, "Replace Nested Conditional with Guard Clauses"; recalled): the rule at the start of `doWork`.
- **Idempotent Receiver** (Hohpe and Woolf, *Enterprise Integration Patterns*, ch. 10; recalled): the operation may run for every settings event with auto backup off.
- **Observer** (Gamma et al., *Design Patterns*, ch. 5; recalled): a listener on the future instead of a wait on the main thread.
- **Test Double** and **Test Spy** (Meszaros, *xUnit Test Patterns*, ch. 23; recalled): the held worker; the mock scheduler whose calls are compared by name and order.

**Anti-patterns**
- **Check-then-act** (Goetz et al., *Java Concurrency in Practice*, section 2.2; recalled). It cannot be avoided here: the library has no conditional cancel. It is made harmless by a second
  check at the point of use (2.2).
- **Ignored failure** (Bloch, *Effective Java*, Item 77; recalled): the reading's failure is logged.
- **Sleeping test** (recalled): no test waits for time to pass; two latches with a limit replace it.

**Sources:** WorkManager 2.9.1 and work-testing 2.9.1 (section 1); the contract, version 5; the plans of U-076 and U-081.

## 3. Exact Changes

Short names: `$APP`, `$BS`, `$WMS`, `$BW` are the four production files of 1.1 under `app/src/main/java/com/zegoggles/smssync/`. Tests, under
`app/src/test/java/com/zegoggles/smssync/`: `$SWT` = `service/AutoBackupOffSwitchTest.kt`, `$RNT` = `service/AutoBackupOffRunTest.kt`,
`$APT` = `AppSettingsEventTest.java`, `$RGT` = `service/RegularRegistrationTest.kt`, `$FGT` = `service/BackupWorkerForegroundTest.kt`. `$RBT` in the tool is U-076's
`service/WorkManagerSchedulerRegularBootTest.kt`, which is checked and run but never edited. `$ORT` = `service/AutoBackupOffOrderTest.kt`, the probe of step I6.

| File | Edits | End blob | numstat |
|------|-------|----------|---------|
| `$APP` | E-1, E-2 | `fdad0ea2dabab19d5a464815c9ece6dad90110ef` | `5 2` |
| `$BS` | E-3 to E-5, E-11 | `fc0f2472d4b521d6e399370d7f4d357f820da5bf` | `23 7` |
| `$WMS` | E-6, E-7 | `352de240704597caf7ea55f7667bda053d0708e8` | `42 3` |
| `$BW` | E-8 | `ced4ea5341d4608f2ab945f770ec76e10c553c28` | `9 0` |
| `$FGT` | E-10 | `020e764b10cc4bdfbb4a0550b4ede8a2a76757c4` | `1 0` |
| `$SWT` (new) | N-1, then E-9 | `048e5edc0f8f4769d8b8f37002dea23f2735fbee` before E-9, `3300853fb596a73a2f4dfa81d2322f2f4a37a5c9` after | - |
| `$RNT` (new) | N-2 | `8068b9b3d8ae379ad277924b77b3325c4d2c4761` | - |
| `$APT` (new) | N-3 | `f0326b2310adfb6d0d41d7c1f4c555c359be0405` | - |
| `$RGT` (new) | N-4 | `3b6e8ad1452809b56531ccc79b7193c98b175430` | - |
| `$ORT` (new, step I6; absent in the fallback) | N-5 | `5ef3549f5878322473bed6df1ed2a2b574ed0fda` | - |
| `$TL/u083_tool.py` (new, evidence) | - | `4402c7d5315b7225714e4e5be580e4ebb22ca4e4` from I6 on; I0 to I5 ran with `76926b586f1b9c1b1a26ccaed9a3b639e187f339` (the plan's text at Amendment A3) | - |

The tool of 3.3 writes the new files and applies the edits **from this plan's text**, so nothing is typed twice. It checks every old text (exactly once) and
every blob. Blobs are those of the LF form.

### 3.1 The edits

**E-1**, `$APP`, old:
```java
    private void rescheduleJobs() {
        scheduler.cancelAll();

        if (preferences.isAutoBackupEnabled()) {
            scheduler.scheduleRegular();
```
new:
```java
    private void rescheduleJobs() {
        if (preferences.isAutoBackupEnabled()) {
            scheduler.cancelAll();
            scheduler.scheduleRegular();
```

**E-2**, `$APP`, old:
```java
                scheduler.scheduleContentTrigger();
            }
        }
    }
```
new:
```java
                scheduler.scheduleContentTrigger();
            }
        } else {
            // U-083 (CNTR-MODERNIZATION-004 v5, Rule 4b): cancel what waits, let a running backup
            // finish. cancelAll() would stop a running regular backup and leave a waiting incoming one.
            scheduler.cancelWaitingAutomatic();
        }
    }
```

**E-3**, `$BS`, old:
```java
 * <strong>Contract: CNTR-MODERNIZATION-004 v4</strong> — all ten operations below,
```
new:
```java
 * <strong>Contract: CNTR-MODERNIZATION-004 v5</strong> — all eleven operations below,
```

**E-4**, `$BS`, old:
```java
     * of the content-trigger job).
     */
    void cancelAll();
```
new:
```java
     * of the content-trigger job). It also stops a running regular backup, and it does not touch
     * a waiting incoming one; switching auto backup off uses {@link #cancelWaitingAutomatic()}.
     */
    void cancelAll();
```

**E-5**, `$BS`, old:
```java
    void cancelRegular();
```
new:
```java
    void cancelRegular();

    /**
     * Cancels the content-trigger job and every automatic backup that is waiting, and leaves an
     * automatic backup that is running (CNTR-MODERNIZATION-004 v5, Rule 4b). Used when auto
     * backup is switched off.
     * <p>
     * Automatic backups are {@link BackupType#INCOMING} and {@link BackupType#REGULAR}. One is
     * waiting when it is not running and not finished: in its delay, between two periods, without
     * a network, or after a retry or a stop by the system. Backups started by another app, manual
     * backups, Skip and restores are not affected. This method does not block.
     */
    void cancelWaitingAutomatic();
```

**E-6**, `$WMS`, old:
```kotlin
 *   layer by [BackupWorker] in U-015 (by checking run attempt count and returning
 *   [ListenableWorker.Result.failure] when effective delay would exceed 300s). This is not
 *   implementable here because the WorkManager API does not provide a cap parameter.
```
new:
```kotlin
 *   layer, where a run asks for a retry (`retryOrGiveUp` in service/WorkerRetry.kt, U-081): it
 *   returns [ListenableWorker.Result.failure] instead when WorkManager would delay the retry by
 *   more than 300s, and it never refuses a start. This is not implementable here because the
 *   WorkManager API does not provide a cap parameter.
```

**E-7**, `$WMS`, old:
```kotlin
        Log.d(TAG, "WorkManagerScheduler.cancelRegular: cancelled REGULAR")
    }
```
new:
```kotlin
        Log.d(TAG, "WorkManagerScheduler.cancelRegular: cancelled REGULAR")
    }

    /**
     * Auto backup was switched off (CNTR-MODERNIZATION-004 v5, Rule 4b; U-083): cancels the content
     * trigger and every REGULAR and INCOMING entry that waits, and leaves a running one.
     *
     * WorkManager has no call that cancels only what is not running: cancelUniqueWork and
     * cancelWorkById both stop a running worker. So the state of each entry is read first and a
     * waiting one is cancelled by its id. The state arrives on WorkManager's task thread through a
     * listener; nothing here blocks the caller, which is the main thread.
     *
     * A backup can start between the reading and the cancel. It started after the setting was
     * stored, so [BackupWorker] ends it at once anyway; a run that has passed that check was already
     * RUNNING when its state was read, and is left. [BackupWorker] also ends the later starts of a
     * run left here (the next period, a retry).
     */
    override fun cancelWaitingAutomatic() {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelUniqueWork(CONTENT_TRIGGER_UNIQUE_NAME)
        for (name in listOf(BackupType.REGULAR.name, BackupType.INCOMING.name)) {
            val entries = workManager.getWorkInfosForUniqueWork(name)
            entries.addListener({ cancelWaitingEntries(workManager, name, entries) }, Executor { it.run() })
        }
    }

    /** Listener on the entries of one unique name: [entries] is complete, so get() does not wait. */
    private fun cancelWaitingEntries(workManager: WorkManager, name: String, entries: Future<out List<WorkInfo>>) {
        val failure = failureOf(entries)
        if (failure != null) {
            Log.w(TAG, "WorkManagerScheduler: auto backup is off, $name: state not readable " +
                    "(${failure.javaClass.simpleName}); nothing cancelled, a later start ends at once")
            return
        }
        val infos = entries.get()
        val waiting = infos.filter { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.BLOCKED }
        waiting.forEach { workManager.cancelWorkById(it.id) }
        val running = infos.count { it.state == WorkInfo.State.RUNNING }
        Log.d(TAG, "WorkManagerScheduler: auto backup is off, $name: cancelled ${waiting.size} waiting, left $running running")
    }
```

**E-8**, `$BW`, old:
```kotlin
        val runAttempt = runAttemptCount
```
new:
```kotlin
        // U-083 (CNTR-MODERNIZATION-004 v5, Rule 4b): no automatic backup starts while auto backup
        // is off. Switching it off cancels only what waits; a run left to finish can come back for
        // its next period or a retry, and ends here. BROADCAST_INTENT has its own setting. The
        // setting is read once, so a run that has started is not cut short.
        if ((backupType == BackupType.INCOMING || backupType == BackupType.REGULAR) && !preferences.isAutoBackupEnabled) {
            Log.i(TAG, "BackupWorker: skipped, auto backup is off (type=$backupType)")
            return Result.success()
        }

        val runAttempt = runAttemptCount
```

**E-9**, `$SWT`, old:
```kotlin
        scheduler.cancelAll() // red run only: what App calls before the fix
```
new:
```kotlin
        scheduler.cancelWaitingAutomatic()
```

**E-10**, `$FGT`, old:
```kotlin
            .putString("imap_folder_calllog", CALL_FOLDER)
```
new:
```kotlin
            .putString("imap_folder_calllog", CALL_FOLDER)
            .putBoolean("enable_auto_sync", true) // U-083: with auto backup off, INCOMING and REGULAR end at once
```

**E-11**, `$BS` (Amendment A2; comment only), old:
```java
     * a running regular backup is not cancelled. It never schedules a one-off regular backup and
     * starts no separate boot backup. A regular schedule of "Never" (a non-positive interval)
     * registers nothing, cancels an existing regular backup and returns {@code null}
     * (CNTR-MODERNIZATION-004 v4, Rule 4). Legacy source: {@code BackupJobs.java:86-97}, both
     * branches.
```
new:
```java
     * a running regular backup is not cancelled. A registration that has not run yet gets a new
     * first run, 60 seconds after it was first registered. When WorkManager reports a storage or
     * scheduling error, the registration is replaced as a one-off left by an earlier build is,
     * also a healthy or a running one, and its period starts again. It never schedules a one-off
     * regular backup and starts no separate boot backup. A regular schedule of "Never" (a
     * non-positive interval) registers nothing, cancels an existing regular backup and returns
     * {@code null} (CNTR-MODERNIZATION-004 v5, Rule 4). Legacy source:
     * {@code BackupJobs.java:86-97}, both branches.
```

**What does not change** (AC-14): the bodies of `cancelAll()`, `cancelRegular()`, `cancel()`, every `schedule…` method and U-076's private functions. In `$WMS` the
only removed lines are three comment lines (E-6); I2 step 2 shows it. `cancelAll()`'s javadoc in the port gains one sentence (E-4), which the contract has. E-11 puts two conditions of the contract's Rule 4 (v5) into the
javadoc of `scheduleBootup()` (code review R-10 of U-076). AC-14 allows it: the file is on its list and it protects bodies; a javadoc of an interface has none.

### 3.2 The new test files

**N-1**, `$SWT` (13 tests; it also holds the helpers `CallerThread` and `withWorkManagerStandIn`, which N-4 uses):
```kotlin
package com.zegoggles.smssync.service

import android.content.Context
import android.util.Log
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.ListenableWorker
import androidx.work.OneTimeWorkRequest
import androidx.work.Operation
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.testing.WorkManagerTestInitHelper
import com.google.common.truth.Truth.assertWithMessage
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.SettableFuture
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.preferences.DataTypePreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.preferences.SecretStore
import com.zegoggles.smssync.scheduler.WorkManagerScheduler
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations
import org.mockito.stubbing.Answer
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

/**
 * U-083 (CNTR-MODERNIZATION-004 v5, Rule 4b): switching auto backup off cancels the automatic
 * backups that wait and the content trigger, and leaves a running one alone.
 *
 * The harness is WorkManagerSchedulerTest's, with a handle on its single worker thread. WorkManager's
 * task executor is synchronous there, so the scheduler call has taken effect when it returns. A run is
 * held in the state RUNNING by a plain Worker that waits on a latch on that worker thread; the scheduler
 * decides by unique name and state, not by worker class. What this cannot show is the order of tasks on
 * a phone, where a waiting backup can start between the reading of its state and its cancellation.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class AutoBackupOffSwitchTest {

    private lateinit var context: Context
    private lateinit var scheduler: WorkManagerScheduler
    private lateinit var workerExecutor: ExecutorService

    @Mock private lateinit var preferences: Preferences
    @Mock private lateinit var dataTypePreferences: DataTypePreferences
    @Mock private lateinit var secretStore: SecretStore

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        HeldRun.current = HeldRun()

        workerExecutor = Executors.newSingleThreadExecutor()
        val config = Configuration.Builder()
            .setMinimumLoggingLevel(Log.DEBUG)
            .setExecutor(workerExecutor)
            .setWorkerFactory(BackupWorker.TestableBackupWorkerFactory())
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)

        `when`(preferences.dataTypePreferences).thenReturn(dataTypePreferences)
        `when`(preferences.isAutoBackupEnabled).thenReturn(true)
        `when`(preferences.incomingTimeoutSecs).thenReturn(60)
        `when`(preferences.regularTimeoutSecs).thenReturn(3600)
        `when`(preferences.isWifiOnly).thenReturn(false)
        `when`(preferences.isCallLogBackupAfterCallEnabled()).thenReturn(false)
        `when`(dataTypePreferences.isBackupEnabled(DataType.CALLLOG)).thenReturn(false)
        `when`(secretStore.isEncryptionDegraded()).thenReturn(false)

        scheduler = WorkManagerScheduler(context, preferences, secretStore)
    }

    @After
    fun tearDown() {
        HeldRun.current.release.countDown()
        workerExecutor.shutdownNow()
        workerExecutor.awaitTermination(10L, TimeUnit.SECONDS)
    }

    /** The call under test. */
    private fun switchOff() {
        `when`(preferences.isAutoBackupEnabled).thenReturn(false)
        scheduler.cancelAll() // red run only: what App calls before the fix
    }

    // ---- AC-1, AC-2: what waits is cancelled ------------------------------------------------

    @Test
    fun switchOff_waitingIncoming_inItsDelay_cancelled() {
        scheduler.scheduleIncoming()
        val waiting = entries(INCOMING).single()
        assertWithMessage("precondition: state").that(waiting.state).isEqualTo(WorkInfo.State.ENQUEUED)

        switchOff()

        assertWithMessage("state of the entry in its delay").that(state(waiting.id)).isEqualTo("CANCELLED")
        assertWithMessage("unfinished entries under INCOMING").that(unfinished(INCOMING)).isEmpty()
    }

    @Test
    fun switchOff_waitingIncoming_afterRetry_cancelled() {
        val request = OneTimeWorkRequest.Builder(RetryingSeedWorker::class.java).build()
        workManager().enqueueUniqueWork(INCOMING, ExistingWorkPolicy.REPLACE, request).result.get()
        workerIsIdle()
        val waiting = entries(INCOMING).single()
        assertWithMessage("precondition: it ran once and waits again")
            .that("${waiting.state} after ${waiting.runAttemptCount}").isEqualTo("ENQUEUED after 1")

        switchOff()

        assertWithMessage("state of the entry after its retry").that(state(request.id)).isEqualTo("CANCELLED")
        assertWithMessage("unfinished entries under INCOMING").that(unfinished(INCOMING)).isEmpty()
    }

    /** Guard: cancelAll() did this too. The first call has nothing to cancel. */
    @Test
    fun switchOff_regularAndContentTrigger_cancelled() {
        switchOff()
        for (name in listOf(REGULAR, INCOMING, CONTENT_TRIGGER)) {
            assertWithMessage("entries under $name after a call with nothing enqueued").that(entries(name)).isEmpty()
        }
        `when`(preferences.isAutoBackupEnabled).thenReturn(true)
        scheduler.scheduleRegular()
        scheduler.scheduleContentTrigger()
        assertWithMessage("precondition: REGULAR").that(unfinished(REGULAR)).hasSize(1)
        assertWithMessage("precondition: CONTENT_TRIGGER").that(unfinished(CONTENT_TRIGGER)).hasSize(1)

        switchOff()

        assertWithMessage("unfinished entries under REGULAR").that(unfinished(REGULAR)).isEmpty()
        assertWithMessage("unfinished entries under CONTENT_TRIGGER").that(unfinished(CONTENT_TRIGGER)).isEmpty()
    }

    /** Guard. Builds before story U-076 left a one-time entry under REGULAR at every restart. */
    @Test
    fun switchOff_oneTimeRegularOfAnEarlierBuild_cancelled() {
        val id = seedWaiting(REGULAR)

        switchOff()

        assertWithMessage("state of the one-time REGULAR entry").that(state(id)).isEqualTo("CANCELLED")
        assertWithMessage("unfinished entries under REGULAR").that(unfinished(REGULAR)).isEmpty()
    }

    // ---- AC-3, AC-4: what runs finishes; the decision is made per entry ---------------------

    @Test
    fun switchOff_runningRegular_finishes() {
        val request = PeriodicWorkRequest.Builder(HeldSeedWorker::class.java, 3600L, TimeUnit.SECONDS).build()
        workManager().enqueueUniquePeriodicWork(REGULAR, ExistingPeriodicWorkPolicy.UPDATE, request).result.get()
        awaitHeldRun(request.id)

        switchOff()

        assertWithMessage("the running REGULAR entry").that(heldRun(request.id)).isEqualTo(STILL_RUNNING)
        releaseHeldRun()
        val ended = entries(REGULAR).single()
        assertWithMessage("REGULAR after its run (a retry or a stop would keep its attempt number)")
            .that("${ended.id} ${ended.state} after ${ended.runAttemptCount}").isEqualTo("${request.id} ENQUEUED after 0")
    }

    /** Guard: cancelAll() never named INCOMING. */
    @Test
    fun switchOff_runningIncoming_finishes() {
        val request = OneTimeWorkRequest.Builder(HeldSeedWorker::class.java).build()
        workManager().enqueueUniqueWork(INCOMING, ExistingWorkPolicy.REPLACE, request).result.get()
        awaitHeldRun(request.id)

        switchOff()

        assertWithMessage("the running INCOMING entry").that(heldRun(request.id)).isEqualTo(STILL_RUNNING)
        releaseHeldRun()
        assertWithMessage("INCOMING after its run").that(state(request.id)).isEqualTo("SUCCEEDED")
    }

    /**
     * Two entries under one name, one running and one BLOCKED behind it. The app builds no such chain;
     * the test shows that BLOCKED counts as waiting and that an entry is cancelled by its id: a cancel by
     * name would stop the running one too.
     */
    @Test
    fun switchOff_blockedIncoming_cancelled_theRunningOneFinishes() {
        val running = OneTimeWorkRequest.Builder(HeldSeedWorker::class.java).build()
        val blocked = OneTimeWorkRequest.Builder(IdleSeedWorker::class.java).build()
        workManager().beginUniqueWork(INCOMING, ExistingWorkPolicy.REPLACE, running).then(blocked).enqueue().result.get()
        awaitHeldRun(running.id)
        assertWithMessage("precondition: the second entry").that(state(blocked.id)).isEqualTo("BLOCKED")

        switchOff()

        assertWithMessage("state of the blocked entry").that(state(blocked.id)).isEqualTo("CANCELLED")
        assertWithMessage("the running entry of the same name").that(heldRun(running.id)).isEqualTo(STILL_RUNNING)
        releaseHeldRun()
        assertWithMessage("the running entry after its run").that(state(running.id)).isEqualTo("SUCCEEDED")
    }

    /** Guard. The harness runs every task at once, so this does not show the order of a phone. */
    @Test
    fun switchOff_thenOnAgain_oneRegistrationEach() {
        scheduler.scheduleRegular()
        scheduler.scheduleContentTrigger()

        switchOff()
        `when`(preferences.isAutoBackupEnabled).thenReturn(true)
        scheduler.cancelAll()
        scheduler.scheduleRegular()
        scheduler.scheduleContentTrigger()

        assertWithMessage("unfinished entries under REGULAR").that(unfinished(REGULAR)).hasSize(1)
        assertWithMessage("unfinished entries under CONTENT_TRIGGER").that(unfinished(CONTENT_TRIGGER)).hasSize(1)
    }

    // ---- AC-6: other work is untouched ------------------------------------------------------

    /** Guard (ruling 119): a backup asked for by another app is not an automatic backup here. */
    @Test
    fun switchOff_waitingBroadcastBackup_untouched() = assertUntouched("BROADCAST_INTENT")

    /** Guard. */
    @Test
    fun switchOff_waitingManualSkipRestore_untouched() = assertUntouched("MANUAL", "SKIP", "RESTORE")

    // ---- The state cannot be read -----------------------------------------------------------

    /** WorkManager's database fails: one warning per name, nothing thrown, the content trigger still cancelled. */
    @Test
    fun switchOff_stateUnreadable_warnsAndCancelsNothingByState() {
        val implClass = Class.forName("androidx.work.impl.WorkManagerImpl")
        val setDelegate = implClass.getMethod("setDelegate", implClass)
        val real = workManager()
        val cancels = mutableListOf<String>()
        val operation = Mockito.mock(Operation::class.java)
        val unreadable: Any = Mockito.mock(implClass, Answer<Any?> { call ->
            when (call.method.name) {
                "getWorkInfosForUniqueWork" -> Futures.immediateFailedFuture<List<WorkInfo>>(IllegalStateException("u083 private text"))
                "cancelUniqueWork", "cancelWorkById" -> {
                    cancels.add("${call.method.name} ${call.arguments[0]}")
                    operation
                }
                else -> null
            }
        })
        ShadowLog.clear()
        setDelegate.invoke(null, unreadable)
        try {
            switchOff()
        } finally {
            setDelegate.invoke(null, real)
        }

        val warnings = ShadowLog.getLogsForTag(BackupWorker.TAG)
            .filter { it.type == Log.WARN && it.msg?.contains("state not readable") == true }
        assertWithMessage("warnings about the unreadable state").that(warnings).hasSize(2)
        for (warning in warnings) {
            assertWithMessage("the warning names the failure's class").that(warning.msg).contains("(IllegalStateException)")
            assertWithMessage("the warning does not carry its text").that(warning.msg).doesNotContain("private text")
        }
        assertWithMessage("cancels").that(cancels).containsExactly("cancelUniqueWork CONTENT_TRIGGER")
    }

    /** Rule 4b has no condition on the encryption, so the gate of the scheduling operations does not belong here. */
    @Test
    fun switchOff_encryptionDegraded_waitingIncoming_cancelled() {
        scheduler.scheduleIncoming()
        val waiting = entries(INCOMING).single()
        `when`(secretStore.isEncryptionDegraded()).thenReturn(true)

        switchOff()

        assertWithMessage("state of the waiting entry, encryption degraded").that(state(waiting.id)).isEqualTo("CANCELLED")
    }

    /**
     * AC-5: the state arrives later than the call returns, so the caller, the main thread, must not wait for it.
     * The listener must not wait for its cancels either: on a phone it runs on WorkManager's serial thread, where
     * a cancel is queued behind it, and the wait would never end.
     */
    @Test
    fun switchOff_stateStillOpen_callerDoesNotWait() {
        val waiting = WorkInfo(UUID.randomUUID(), WorkInfo.State.ENQUEUED, emptySet())
        val state = SettableFuture.create<List<WorkInfo>>()
        val openCancel = Mockito.mock(Operation::class.java)
        `when`(openCancel.result).thenReturn(SettableFuture.create<Operation.State.SUCCESS>())
        val cancels = mutableListOf<String>()
        val caller = CallerThread()
        withWorkManagerStandIn(workManager(), caller, { name, arguments ->
            when (name) {
                "getWorkInfosForUniqueWork" -> state
                "cancelUniqueWork", "cancelWorkById" -> {
                    cancels.add("$name ${arguments[0]}")
                    openCancel
                }
                else -> null
            }
        }) {
            caller.assertReturns("the switch-off while the state is open") { switchOff() }
            assertWithMessage("cancels while the state is open").that(cancels).containsExactly("cancelUniqueWork CONTENT_TRIGGER")

            caller.assertReturns("the listener while its cancels are open") { state.set(listOf(waiting)) }

            assertWithMessage("cancels once the state is there").that(cancels).contains("cancelWorkById ${waiting.id}")
        }
    }

    // ---- Helpers ----------------------------------------------------------------------------

    private fun workManager(): WorkManager = WorkManager.getInstance(context)

    private fun entries(name: String): List<WorkInfo> = workManager().getWorkInfosForUniqueWork(name).get()

    private fun unfinished(name: String): List<WorkInfo> = entries(name).filter { !it.state.isFinished }

    private fun state(id: UUID): String = workManager().getWorkInfoById(id).get()?.state?.name ?: "no entry"

    /** An entry under [name] that waits one hour for its first run. */
    private fun seedWaiting(name: String): UUID {
        val request = OneTimeWorkRequest.Builder(IdleSeedWorker::class.java).setInitialDelay(1L, TimeUnit.HOURS).build()
        workManager().enqueueUniqueWork(name, ExistingWorkPolicy.REPLACE, request).result.get()
        assertWithMessage("precondition: $name").that(state(request.id)).isEqualTo("ENQUEUED")
        return request.id
    }

    private fun assertUntouched(vararg names: String) {
        val ids = names.associateWith { seedWaiting(it) }

        switchOff()

        for ((name, id) in ids) {
            assertWithMessage("entries under $name").that(entries(name).map { "${it.id} ${it.state}" }).containsExactly("$id ENQUEUED")
        }
    }

    private fun awaitHeldRun(id: UUID) {
        assertWithMessage("precondition: the held worker started")
            .that(HeldRun.current.started.await(10L, TimeUnit.SECONDS)).isTrue()
        assertWithMessage("precondition: the held entry").that(heldRun(id)).isEqualTo(STILL_RUNNING)
    }

    private fun heldRun(id: UUID): String = "${state(id)}, worker stopped: ${HeldRun.current.worker!!.isStopped}"

    private fun releaseHeldRun() {
        HeldRun.current.release.countDown()
        workerIsIdle()
    }

    /** Completion barrier: the runs handed to the single worker thread before this task have ended. */
    private fun workerIsIdle() {
        workerExecutor.submit(Runnable {}).get(10L, TimeUnit.SECONDS)
    }

    private companion object {
        /** The persisted unique names, written out so that a rename fails here. */
        const val REGULAR = "REGULAR"
        const val INCOMING = "INCOMING"
        const val CONTENT_TRIGGER = "CONTENT_TRIGGER"
        const val STILL_RUNNING = "RUNNING, worker stopped: false"
    }
}

/** U-083: what a held worker shares with its test; a new one for each test. */
internal class HeldRun {
    val started = CountDownLatch(1)
    val release = CountDownLatch(1)
    @Volatile var worker: ListenableWorker? = null

    companion object {
        @Volatile var current = HeldRun()
    }
}

/** U-083: keeps its entry RUNNING until the test releases it, then succeeds. Built by reflection. */
class HeldSeedWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val run = HeldRun.current
        run.worker = this
        run.started.countDown()
        run.release.await(60L, TimeUnit.SECONDS)
        return Result.success()
    }
}

/** U-083: asks for a retry. Built by reflection. */
class RetryingSeedWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result = Result.retry()
}

/** U-083: the worker of the entries that only wait. */
class IdleSeedWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result = Result.success()
}

/**
 * U-083: a thread in the place of the app's main thread. A call that waits there for a result that does
 * not come is reported after ten seconds; the test itself never hangs.
 */
internal class CallerThread {
    private val executor = Executors.newSingleThreadExecutor { task -> Thread(task).apply { isDaemon = true } }

    fun assertReturns(label: String, call: () -> Unit) {
        val done = executor.submit(Runnable { call() })
        val outcome = try {
            done.get(10L, TimeUnit.SECONDS)
            "returned"
        } catch (e: TimeoutException) {
            "still waiting after 10 s"
        }
        assertWithMessage(label).that(outcome).isEqualTo("returned")
    }

    /**
     * Interrupts a call that still waits, and returns when the thread has ended, after ten seconds at the
     * latest. A call that waits a second time is left behind, on a daemon thread.
     */
    fun end() {
        executor.shutdownNow()
        executor.awaitTermination(10L, TimeUnit.SECONDS)
    }
}

/**
 * U-083: runs [test] while a stand-in answers in place of [real], as in U-076's test of a failed fallback;
 * [answer] gets the method's name and its arguments. [caller] is ended before [real] is put back, so that no
 * call of the test starts on it late.
 */
internal fun withWorkManagerStandIn(
    real: WorkManager, caller: CallerThread, answer: (String, Array<Any?>) -> Any?, test: () -> Unit
) {
    val implClass = Class.forName("androidx.work.impl.WorkManagerImpl")
    val setDelegate = implClass.getMethod("setDelegate", implClass)
    val standIn: Any = Mockito.mock(implClass, Answer<Any?> { call -> answer(call.method.name, call.arguments) })
    setDelegate.invoke(null, standIn)
    try {
        test()
    } finally {
        caller.end()
        setDelegate.invoke(null, real)
    }
}
```

**N-2**, `$RNT` (20 tests):
```kotlin
package com.zegoggles.smssync.service

import android.content.Context
import android.util.Log
import androidx.preference.PreferenceManager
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
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/**
 * U-083 (CNTR-MODERNIZATION-004 v5, Rule 4b): an INCOMING or REGULAR run that starts while auto backup
 * is off ends at once; every other run, and a run that has already started, is not affected. The worker
 * runs over story U-070's SMS provider double and recording transport, with its type tag and its attempt
 * number always given (the builder's own default attempt is 1).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class AutoBackupOffRunTest {

    private lateinit var context: Context
    private lateinit var harness: LateSmsHarness
    private var transportsCreated = 0

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        harness = LateSmsHarness(context)
        ShadowLog.clear()
    }

    // ---- AC-8: an automatic run that starts while auto backup is off ------------------------

    @Test
    fun autoBackupOff_startingIncoming_endsAtOnce() = assertSkippedAndNothingLost(BackupType.INCOMING)

    @Test
    fun autoBackupOff_startingRegular_endsAtOnce() = assertSkippedAndNothingLost(BackupType.REGULAR)

    @Test
    fun autoBackupOff_incomingAtHighAttempts_endsAtOnce() = assertSkippedAndNothingLost(BackupType.INCOMING, 4, 10)

    @Test
    fun autoBackupOff_regularAtHighAttempts_endsAtOnce() = assertSkippedAndNothingLost(BackupType.REGULAR, 4, 10)

    // ---- AC-9: the rule holds after a run that was left alone -------------------------------

    @Test
    fun switchedOffDuringFailingIncoming_retries_nextStartEndsAtOnce() = assertRetryThenSkipped(BackupType.INCOMING)

    @Test
    fun switchedOffDuringFailingRegular_retries_nextStartEndsAtOnce() = assertRetryThenSkipped(BackupType.REGULAR)

    /** Guard: the setting is read once, at the start. */
    @Test
    fun switchedOffDuringIncoming_theRunFinishes() = assertRunFinishes(BackupType.INCOMING)

    /** Guard: the setting is read once, at the start. */
    @Test
    fun switchedOffDuringRegular_theRunFinishes() = assertRunFinishes(BackupType.REGULAR)

    // ---- AC-10: only INCOMING and REGULAR are subject to the rule (guards) ------------------

    @Test
    fun autoBackupOff_startingBroadcastBackup_backsUp() = assertBacksUp(BackupType.BROADCAST_INTENT.name, autoBackup = false)

    @Test
    fun autoBackupOff_startingManualBackup_backsUp() = assertBacksUp(BackupType.MANUAL.name, autoBackup = false)

    @Test
    fun autoBackupOff_startingRunWithoutTypeTag_backsUp() = assertBacksUp(null, autoBackup = false)

    @Test
    fun autoBackupOff_startingSkip_setsTheWatermark() = assertSkipSetsTheWatermark(0)

    @Test
    fun autoBackupOn_startingIncoming_backsUp() = assertBacksUp(BackupType.INCOMING.name, autoBackup = true)

    @Test
    fun autoBackupOn_startingRegular_backsUp() = assertBacksUp(BackupType.REGULAR.name, autoBackup = true)

    // ---- The type and the setting decide, never the attempt number (U-081, F-1 and Q-1; guards) ----
    // An automatic run that Android stopped four times or more must still start (INV-3, story U-081).

    @Test
    fun autoBackupOn_incomingAtHighAttempts_backsUp() = assertBacksUpAtAttempts(BackupType.INCOMING, true, 4, 10)

    @Test
    fun autoBackupOn_regularAtHighAttempts_backsUp() = assertBacksUpAtAttempts(BackupType.REGULAR, true, 4, 10)

    @Test
    fun autoBackupOff_manualAtHighAttempts_backsUp() = assertBacksUpAtAttempts(BackupType.MANUAL, false, 4, 10)

    @Test
    fun autoBackupOn_manualAtAnyAttempt_backsUp() = assertBacksUpAtAttempts(BackupType.MANUAL, true, 0, 4, 10)

    @Test
    fun autoBackupOff_broadcastAtHighAttempts_backsUp() = assertBacksUpAtAttempts(BackupType.BROADCAST_INTENT, false, 4, 10)

    @Test
    fun autoBackupOff_skipAtHighAttempts_setsTheWatermark() = assertSkipSetsTheWatermark(4, 10)

    // ---- Helpers ----------------------------------------------------------------------------

    private fun assertSkippedAndNothingLost(type: BackupType, vararg attempts: Int = intArrayOf(0)) {
        setAutoBackup(false)
        val id = addSms(0)

        for (attempt in attempts) assertEndsAtOnce(type, attempt)

        val transport = RecordingTransport()
        run(BackupType.MANUAL.name, 0, transport)
        assertWithMessage("SMS a manual backup uploads afterwards").that(transport.appended.map { it.smsId }).containsExactly(id)
    }

    private fun assertRetryThenSkipped(type: BackupType) {
        setAutoBackup(true)
        addSms(0)
        val failing = RecordingTransport().apply {
            onCheckSettings = {
                setAutoBackup(false)
                throw MailException("u083 checkSettings")
            }
        }

        val first = run(type.name, 0, failing)
        assertWithMessage("Result of the run in progress at the switch").that(first).isEqualTo(ListenableWorker.Result.retry())
        assertWithMessage("checkSettings calls of that run").that(failing.count("checkSettings")).isEqualTo(1)

        assertEndsAtOnce(type, 1)
    }

    private fun assertRunFinishes(type: BackupType) {
        setAutoBackup(true)
        val ids = listOf(addSms(0), addSms(1))
        val transport = RecordingTransport().apply { beforeAppend = { setAutoBackup(false) } }

        val result = run(type.name, 0, transport)

        assertWithMessage("Result").that(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
        assertWithMessage("uploaded SMS").that(transport.appended.map { it.smsId }).containsExactlyElementsIn(ids).inOrder()
    }

    private fun assertBacksUp(type: String?, autoBackup: Boolean) {
        setAutoBackup(autoBackup)
        val id = addSms(0)
        val transport = RecordingTransport()

        val result = run(type, 0, transport)

        assertWithMessage("Result").that(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
        assertWithMessage("uploaded SMS").that(transport.appended.map { it.smsId }).containsExactly(id)
        assertWithMessage("skipped entries").that(skippedLines()).isEmpty()
    }

    /** One new SMS and one run for each attempt number: the run uploads that SMS, whatever its number. */
    private fun assertBacksUpAtAttempts(type: BackupType, autoBackup: Boolean, vararg attempts: Int) {
        setAutoBackup(autoBackup)
        for ((n, attempt) in attempts.withIndex()) {
            val id = addSms(n)
            val transport = RecordingTransport()

            val result = run(type.name, attempt, transport)

            assertWithMessage("Result at attempt $attempt").that(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
            assertWithMessage("uploaded SMS at attempt $attempt").that(transport.appended.map { it.smsId }).containsExactly(id)
        }
        assertWithMessage("skipped entries").that(skippedLines()).isEmpty()
    }

    /** Skip with auto backup off: one new SMS and one run for each attempt number, and the watermark follows. */
    private fun assertSkipSetsTheWatermark(vararg attempts: Int) {
        setAutoBackup(false)
        for ((n, attempt) in attempts.withIndex()) {
            addSms(n)

            val result = run(BackupType.SKIP.name, attempt, RecordingTransport())

            assertWithMessage("Result at attempt $attempt").that(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
            assertWithMessage("SMS watermark at attempt $attempt").that(harness.watermark()).isEqualTo(SmsFixture.D + n * 1000L)
        }
        assertWithMessage("skipped entries").that(skippedLines()).isEmpty()
    }

    /** "Ends at once", as the story's Terms define it. */
    private fun assertEndsAtOnce(type: BackupType, attempt: Int) {
        ShadowLog.clear()
        harness.sms.clearQueries()
        transportsCreated = 0
        val before = storedProgress()
        val transport = RecordingTransport()

        val result = run(type.name, attempt, transport)

        assertWithMessage("Result of a start with auto backup off").that(result).isEqualTo(ListenableWorker.Result.success())
        val lines = ShadowLog.getLogsForTag(BackupWorker.TAG).filter { it.msg?.startsWith("BackupWorker") == true }
        assertWithMessage("entries of the run").that(lines).hasSize(1)
        assertWithMessage("text of the entry").that(lines.single().msg).startsWith(SKIPPED)
        assertWithMessage("level of the entry").that(lines.single().type).isEqualTo(Log.INFO)
        assertWithMessage("provider queries").that(harness.sms.queries).isEmpty()
        assertWithMessage("transports created").that(transportsCreated).isEqualTo(0)
        assertWithMessage("transport calls").that(transport.calls).isEmpty()
        assertWithMessage("watermark, look-back record, marker").that(storedProgress()).isEqualTo(before)
    }

    private fun storedProgress(): List<Any> = listOf(
        harness.watermark(),
        harness.dataTypePreferences.smsBackupRecord,
        harness.dataTypePreferences.hasSmsBackupRecordMarker()
    )

    private fun skippedLines(): List<ShadowLog.LogItem> =
        ShadowLog.getLogsForTag(BackupWorker.TAG).filter { it.msg?.startsWith(SKIPPED) == true }

    private fun setAutoBackup(on: Boolean) {
        PreferenceManager.getDefaultSharedPreferences(context).edit().putBoolean("enable_auto_sync", on).commit()
    }

    /** Adds the SMS number [n], dated D + n seconds, and returns its row id as the transport records it. */
    private fun addSms(n: Int): String =
        harness.sms.add(date = SmsFixture.D + n * 1000L, address = "+1555083000$n", body = "u083 row $n").toString()

    private fun run(type: String?, attempt: Int, transport: RecordingTransport): ListenableWorker.Result {
        val factory = object : WorkerFactory() {
            override fun createWorker(appContext: Context, workerClassName: String,
                                      workerParameters: WorkerParameters): ListenableWorker? {
                if (workerClassName != BackupWorker::class.java.name) return null
                val prefs = Preferences(appContext)
                val authPrefs = AuthPreferences(appContext)
                val transportFactory = MailTransportFactory {
                    transportsCreated++
                    transport
                }
                return BackupWorker(appContext, workerParameters, prefs, authPrefs, transportFactory,
                    ContactAccessor(), WorkerEngineFactory(appContext, prefs, authPrefs))
            }
        }
        val worker = TestListenableWorkerBuilder<BackupWorker>(context)
            .setWorkerFactory(factory)
            .setTags(listOfNotNull(BackupWorker::class.java.name, type))
            .setRunAttemptCount(attempt)
            .build()
        return runBlocking { worker.doWork() }
    }

    private companion object {
        const val SKIPPED = "BackupWorker: skipped, auto backup is off"
    }
}
```

**N-3**, `$APT` (4 tests):
```java
package com.zegoggles.smssync;

import android.content.ComponentName;
import android.os.Looper;
import androidx.preference.PreferenceManager;
import com.zegoggles.smssync.receiver.BootReceiver;
import com.zegoggles.smssync.scheduler.BackupScheduler;
import com.zegoggles.smssync.service.state.SyncEvent;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.List;
import java.util.stream.Collectors;

import static android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
import static android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
import static com.google.common.truth.Truth.assertWithMessage;
import static org.robolectric.Shadows.shadowOf;

/**
 * U-083 (AC-7; CNTR-MODERNIZATION-004 v5, Rule 4b): what App asks of the scheduler when the settings
 * event arrives. This is the real App: Robolectric creates it from the manifest, Hilt injects it, and its
 * onCreate() subscribes to the event on the main thread. Only its scheduler is replaced, through the
 * package-private injected field. The calls are compared by name and in order, so an extra call fails too.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 29)
public class AppSettingsEventTest {
    private App app;
    private BackupScheduler scheduler;

    @Before public void setUp() {
        app = (App) RuntimeEnvironment.application;
        scheduler = Mockito.mock(BackupScheduler.class);
        app.scheduler = scheduler;
    }

    @Test public void settingsEvent_autoBackupOff_cancelsOnlyWhatWaits() {
        store("enable_auto_sync", false);

        assertWithMessage("calls to the scheduler").that(callsAfterSettingsEvent())
            .containsExactly("cancelWaitingAutomatic");
        assertWithMessage("BootReceiver").that(bootReceiverState()).isEqualTo(COMPONENT_ENABLED_STATE_DISABLED);
    }

    /** Guard: with auto backup on, nothing changes. */
    @Test public void settingsEvent_autoBackupOn_cancelsAllAndSchedulesAgain() {
        store("enable_auto_sync", true);

        assertWithMessage("calls to the scheduler").that(callsAfterSettingsEvent())
            .containsExactly("cancelAll", "scheduleRegular", "scheduleContentTrigger").inOrder();
        assertWithMessage("BootReceiver").that(bootReceiverState()).isEqualTo(COMPONENT_ENABLED_STATE_ENABLED);

        PreferenceManager.getDefaultSharedPreferences(app).edit().putString("auto_backup_incoming_schedule", "-1").commit();
        assertWithMessage("calls to the scheduler, incoming schedule Never").that(callsAfterSettingsEvent())
            .containsExactly("cancelAll", "scheduleRegular").inOrder();
    }

    /** Guard: the condition is "above 0". The settings do not offer 0; "Never" is -1 (the test above). */
    @Test public void settingsEvent_autoBackupOn_incomingDelayZero_noContentTrigger() {
        store("enable_auto_sync", true);
        PreferenceManager.getDefaultSharedPreferences(app).edit().putString("auto_backup_incoming_schedule", "0").commit();

        assertWithMessage("calls to the scheduler, incoming delay 0").that(callsAfterSettingsEvent())
            .containsExactly("cancelAll", "scheduleRegular").inOrder();
    }

    /** Guard: App does not judge the regular schedule; "Never" is the scheduler's rule (Rule 4a). */
    @Test public void settingsEvent_autoBackupOn_regularNever_isLeftToTheScheduler() {
        store("enable_auto_sync", true);
        PreferenceManager.getDefaultSharedPreferences(app).edit().putString("auto_backup_schedule", "-1").commit();

        assertWithMessage("calls to the scheduler, regular schedule Never").that(callsAfterSettingsEvent())
            .containsExactly("cancelAll", "scheduleRegular", "scheduleContentTrigger").inOrder();
    }

    private void store(String key, boolean value) {
        PreferenceManager.getDefaultSharedPreferences(app).edit().putBoolean(key, value).commit();
    }

    private List<String> callsAfterSettingsEvent() {
        Mockito.clearInvocations(scheduler);
        assertWithMessage("the event is accepted")
            .that(App.syncStateRepository().tryEmitEvent(SyncEvent.AutoBackupSettingsChanged.INSTANCE)).isTrue();
        shadowOf(Looper.getMainLooper()).idle();
        return Mockito.mockingDetails(scheduler).getInvocations().stream()
            .map(invocation -> invocation.getMethod().getName()).collect(Collectors.toList());
    }

    private int bootReceiverState() {
        return app.getPackageManager().getComponentEnabledSetting(new ComponentName(app, BootReceiver.class));
    }
}
```

**N-4**, `$RGT` (9 tests, all guards; Amendments A2 and A3; ruling 169, points 1 and 2):
```kotlin
package com.zegoggles.smssync.service

import android.content.Context
import android.util.Log
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.Operation
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import com.google.common.truth.Truth.assertWithMessage
import com.google.common.util.concurrent.SettableFuture
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.preferences.SecretStore
import com.zegoggles.smssync.scheduler.WorkManagerScheduler
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * U-083 (ruling 169; CNTR-MODERNIZATION-004 v5, Rule 4): what story U-076's tests leave open about the
 * registration of the regular backup. A run in progress is not stopped by the registration at a restart;
 * the first-run delay is that of the caller, also after the fallback; and no result of WorkManager is
 * waited for on the caller's thread, which is the main thread in the boot receiver.
 *
 * Every test here is a guard: story U-076's code passes them, and each one is seen failing under an
 * injection. The harness is AutoBackupOffSwitchTest's, and so are HeldRun, the seed workers, CallerThread
 * and withWorkManagerStandIn. The running worker is a plain Worker in place of BackupWorker, and the
 * restart is the call that BootReceiver makes: no process ends here.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class RegularRegistrationTest {

    private lateinit var context: Context
    private lateinit var scheduler: WorkManagerScheduler
    private lateinit var workerExecutor: ExecutorService
    private val caller = CallerThread()

    @Mock private lateinit var preferences: Preferences
    @Mock private lateinit var secretStore: SecretStore

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        HeldRun.current = HeldRun()

        workerExecutor = Executors.newSingleThreadExecutor()
        val config = Configuration.Builder()
            .setMinimumLoggingLevel(Log.DEBUG)
            .setExecutor(workerExecutor)
            .setWorkerFactory(BackupWorker.TestableBackupWorkerFactory())
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)

        `when`(preferences.isAutoBackupEnabled).thenReturn(true)
        `when`(preferences.regularTimeoutSecs).thenReturn(3600)
        `when`(preferences.isWifiOnly).thenReturn(false)
        `when`(secretStore.isEncryptionDegraded()).thenReturn(false)

        scheduler = WorkManagerScheduler(context, preferences, secretStore)
    }

    @After
    fun tearDown() {
        HeldRun.current.release.countDown()
        workerExecutor.shutdownNow()
        workerExecutor.awaitTermination(10L, TimeUnit.SECONDS)
        caller.end()
    }

    // ---- Ruling 169, point 1: a running regular backup and the registration at a restart ----

    @Test
    fun boot_whileRegularIsRunning_leavesItRunning() {
        val request = PeriodicWorkRequest.Builder(HeldSeedWorker::class.java, 3600L, TimeUnit.SECONDS).build()
        workManager().enqueueUniquePeriodicWork(REGULAR, ExistingPeriodicWorkPolicy.UPDATE, request).result.get()
        assertWithMessage("precondition: the held worker started")
            .that(HeldRun.current.started.await(10L, TimeUnit.SECONDS)).isTrue()
        val before = onlyEntry()
        assertWithMessage("precondition: the held entry").that(describe(before)).isEqualTo("${request.id} RUNNING, worker stopped: false")

        scheduler.scheduleBootup()

        val after = onlyEntry()
        assertWithMessage("the running REGULAR entry").that(describe(after)).isEqualTo("${request.id} RUNNING, worker stopped: false")
        assertWithMessage("generation (the UPDATE did reach the entry)").that(after.generation).isEqualTo(before.generation + 1)
        HeldRun.current.release.countDown()
        workerIsIdle()
        val ended = onlyEntry()
        assertWithMessage("REGULAR after its run (a retry or a stop would keep its attempt number)")
            .that("${ended.id} ${ended.state} after ${ended.runAttemptCount}").isEqualTo("${request.id} ENQUEUED after 0")
    }

    // ---- Ruling 169, point 2: the first-run delay --------------------------------------------

    @Test
    fun regular_nothingRegistered_firstRunHasNoDelay() {
        scheduler.scheduleRegular()

        assertFirstRunDelay(0L)
    }

    @Test
    fun regular_overOneTimeSeed_firstRunHasNoDelay() {
        seedOneTime(WorkInfo.State.ENQUEUED)

        scheduler.scheduleRegular()

        assertFirstRunDelay(0L)
    }

    @Test
    fun boot_overOneTimeSeed_enqueued_firstRunAfter60s() = assertBootOverSeedDelays(WorkInfo.State.ENQUEUED)

    @Test
    fun boot_overOneTimeSeed_cancelled_firstRunAfter60s() = assertBootOverSeedDelays(WorkInfo.State.CANCELLED)

    @Test
    fun boot_overOneTimeSeed_succeeded_firstRunAfter60s() = assertBootOverSeedDelays(WorkInfo.State.SUCCEEDED)

    /** The port's javadoc: a registration that has not run yet is kept and gets a new first run at a restart. */
    @Test
    fun boot_beforeTheFirstRun_keepsTheEntry_firstRunAfter60s() {
        scheduler.scheduleRegular()
        val registered = onlyEntry()

        scheduler.scheduleBootup()

        assertWithMessage("id (an in-place UPDATE keeps it)").that(onlyEntry().id).isEqualTo(registered.id)
        assertFirstRunDelay(60_000L)
    }

    // ---- Ruling 169, point 2: no result is waited for on the caller's thread -----------------

    @Test
    fun boot_updateStillOpen_callerDoesNotWait() = withOpenOperations { _, _, policies ->
        caller.assertReturns("scheduleBootup() while its UPDATE is open") { scheduler.scheduleBootup() }

        assertWithMessage("enqueues while the UPDATE is open").that(policies).containsExactly(ExistingPeriodicWorkPolicy.UPDATE)
    }

    @Test
    fun fallback_enqueueStillOpen_callerDoesNotWait() = withOpenOperations { update, fallback, policies ->
        caller.assertReturns("scheduleBootup() while its UPDATE is open") { scheduler.scheduleBootup() }
        caller.assertReturns("the listener on the failed UPDATE while the fallback's enqueue is open") {
            update.setException(UnsupportedOperationException("u083 one-time entry"))
        }
        assertWithMessage("enqueues after the UPDATE has failed").that(policies)
            .containsExactly(ExistingPeriodicWorkPolicy.UPDATE, ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE).inOrder()
        assertWithMessage("failed-fallback warnings while the enqueue is open").that(failedFallbackWarnings()).isEmpty()

        fallback.setException(IllegalStateException("u083 storage"))

        assertWithMessage("failed-fallback warnings").that(failedFallbackWarnings()).hasSize(1)
        assertWithMessage("enqueues at the end").that(policies).hasSize(2)
    }

    // ---- Helpers ----------------------------------------------------------------------------

    private fun workManager(): WorkManager = WorkManager.getInstance(context)

    private fun onlyEntry(): WorkInfo {
        val entries = workManager().getWorkInfosForUniqueWork(REGULAR).get()
        assertWithMessage("entries under REGULAR").that(entries).hasSize(1)
        return entries.single()
    }

    private fun describe(entry: WorkInfo) = "${entry.id} ${entry.state}, worker stopped: ${HeldRun.current.worker!!.isStopped}"

    private fun assertFirstRunDelay(millis: Long) {
        val entry = onlyEntry()
        assertWithMessage("the entry is periodic").that(entry.periodicityInfo).isNotNull()
        assertWithMessage("state").that(entry.state).isEqualTo(WorkInfo.State.ENQUEUED)
        assertWithMessage("first-run delay in ms").that(entry.initialDelayMillis).isEqualTo(millis)
    }

    private fun assertBootOverSeedDelays(state: WorkInfo.State) {
        seedOneTime(state)

        scheduler.scheduleBootup()

        assertFirstRunDelay(60_000L)
    }

    /** A one-time entry under REGULAR, as builds before story U-076 left one, in [state]. */
    private fun seedOneTime(state: WorkInfo.State) {
        val builder = OneTimeWorkRequest.Builder(IdleSeedWorker::class.java)
        if (state != WorkInfo.State.SUCCEEDED) builder.setInitialDelay(1L, TimeUnit.HOURS)
        val request = builder.build()
        workManager().enqueueUniqueWork(REGULAR, ExistingWorkPolicy.REPLACE, request).result.get()
        if (state == WorkInfo.State.CANCELLED) workManager().cancelWorkById(request.id).result.get()
        workerIsIdle()
        assertWithMessage("precondition: the seed's state").that(onlyEntry().state).isEqualTo(state)
    }

    /**
     * Runs [test] with a WorkManager whose periodic enqueues return operations that are still open: the
     * first one for the UPDATE, the second for the fallback. [test] gets the two results, which it can
     * complete, and the list of the policies asked for.
     */
    private fun withOpenOperations(
        test: (SettableFuture<Operation.State.SUCCESS>, SettableFuture<Operation.State.SUCCESS>, List<Any?>) -> Unit
    ) {
        val results = List(2) { SettableFuture.create<Operation.State.SUCCESS>() }
        val operations = results.map { result ->
            Mockito.mock(Operation::class.java).also { `when`(it.result).thenReturn(result) }
        }
        val policies = mutableListOf<Any?>()
        ShadowLog.clear()
        withWorkManagerStandIn(workManager(), caller, { name, arguments ->
            if (name == "enqueueUniquePeriodicWork") {
                policies.add(arguments[1])
                operations[policies.size - 1]
            } else null
        }) { test(results[0], results[1], policies) }
    }

    private fun failedFallbackWarnings(): List<ShadowLog.LogItem> = ShadowLog.getLogsForTag(BackupWorker.TAG)
        .filter { it.type == Log.WARN && it.msg?.contains("re-registration of REGULAR failed (IllegalStateException)") == true }

    /** Completion barrier: the runs handed to the single worker thread before this task have ended. */
    private fun workerIsIdle() {
        workerExecutor.submit(Runnable {}).get(10L, TimeUnit.SECONDS)
    }

    private companion object {
        /** The persisted unique name, written out so that a rename fails here. */
        const val REGULAR = "REGULAR"
    }
}
```

**What the running test of N-4 proves, and what not.** It runs WorkManager 2.9.1's own `UPDATE` over a truly running entry, in its own database: the entry keeps its id and its state, takes the
new request (generation + 1), the worker is not stopped, and the run ends into the next period. It does **not** show the boot path of a phone (a restart ends the process, WorkManager first puts interrupted
work back to waiting, and `BootReceiver` then calls while a run may have begun), Android's job scheduler, the real `BackupWorker`, or WorkManager 2.12.0; there story U-073 runs this test again.

**N-5**, `$ORT` (3 tests; Amendment A4, step I6 only: the probe of the order in 2.2, kept as a test if it works):
```kotlin
package com.zegoggles.smssync.service

import android.content.Context
import android.util.Log
import androidx.work.Configuration
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.preferences.SecretStore
import com.zegoggles.smssync.scheduler.WorkManagerScheduler
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog
import java.util.UUID
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.Executor
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * U-083 (CNTR-MODERNIZATION-004 v5, Rule 4b, known limit (1)): the switch-off reads the state of an entry and
 * cancels it in a later task, so a start can come before the reading, between the two, or after the cancel.
 *
 * WorkManager runs its tasks one after the other on a serial executor over Configuration's task executor. The
 * test helper replaces that executor by a synchronous one only when none is configured. Here it is
 * [SteppedExecutor]: a task waits until the test runs it, so the test decides what comes between two tasks.
 * Nothing is counted: each test checks by the scheduler's own line and by the stored state that the order it
 * means is the order it got. The worker is AutoBackupOffSwitchTest's held one.
 *
 * Not shown: Android's job scheduler, and the main looper, which on a phone lies between the state RUNNING and
 * the call of doWork (the test helper runs that step at once).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class AutoBackupOffOrderTest {

    private lateinit var context: Context
    private lateinit var scheduler: WorkManagerScheduler
    private lateinit var workerExecutor: ExecutorService
    private val tasks = SteppedExecutor()

    @Mock private lateinit var preferences: Preferences
    @Mock private lateinit var secretStore: SecretStore

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        HeldRun.current = HeldRun()

        workerExecutor = Executors.newSingleThreadExecutor()
        val config = Configuration.Builder()
            .setMinimumLoggingLevel(Log.DEBUG)
            .setExecutor(workerExecutor)
            .setTaskExecutor(tasks)
            .setWorkerFactory(BackupWorker.TestableBackupWorkerFactory())
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)
        tasks.runAll()

        // "off" is stored before the switch-off is handled, so every run in these tests starts after it.
        `when`(preferences.isAutoBackupEnabled).thenReturn(false)
        scheduler = WorkManagerScheduler(context, preferences, secretStore)
        ShadowLog.clear()
    }

    @After
    fun tearDown() {
        HeldRun.current.release.countDown()
        workerExecutor.shutdownNow()
        workerExecutor.awaitTermination(10L, TimeUnit.SECONDS)
    }

    /** Known limit (1). The run began after "off" was stored; the start rule would have ended it at once. */
    @Test
    fun startBetweenTheReadingAndTheCancel_isStopped() {
        val id = seedWaitingIncoming()

        askForStart(id)
        scheduler.cancelWaitingAutomatic()
        tasks.runUntil("the entry runs") { state(id) == "RUNNING" }

        assertWithMessage("placement: the start came before the cancel").that(run(id)).isEqualTo("RUNNING, worker stopped: false")
        assertWithMessage("placement: the reading came before the start").that(readings()).containsExactly("left 0 running")

        tasks.runAll()

        assertWithMessage("the entry after its cancel").that(run(id)).isEqualTo("CANCELLED, worker stopped: true")
        endTheRun()
        assertWithMessage("the entry after its run (it does not come back)").that(state(id)).isEqualTo("CANCELLED")
    }

    /** The start is under way when the switch-off is handled, and overtakes the reading. */
    @Test
    fun startBeforeTheReading_isLeft_andFinishes() {
        val id = seedWaitingIncoming()

        askForStart(id)
        runUpToHere()
        assertWithMessage("placement: the entry still waits at the switch-off").that(state(id)).isEqualTo("ENQUEUED")
        scheduler.cancelWaitingAutomatic()
        tasks.runAll()

        assertWithMessage("the entry that ran before the reading").that(run(id)).isEqualTo("RUNNING, worker stopped: false")
        assertWithMessage("placement: the start came before the reading").that(readings()).containsExactly("left 1 running")
        endTheRun()
        assertWithMessage("the entry after its run").that(state(id)).isEqualTo("SUCCEEDED")
    }

    /** The start is asked for after the switch-off, but before the cancel has run. */
    @Test
    fun cancelBeforeTheStart_theWorkerNeverRuns() {
        val id = seedWaitingIncoming()

        scheduler.cancelWaitingAutomatic()
        askForStart(id)
        assertWithMessage("placement: the entry still waits when its start is asked for").that(state(id)).isEqualTo("ENQUEUED")
        tasks.runAll()

        assertWithMessage("the entry whose cancel came first").that(state(id)).isEqualTo("CANCELLED")
        workerExecutor.submit(Runnable {}).get(10L, TimeUnit.SECONDS)
        assertWithMessage("a worker was started").that(HeldRun.current.worker != null).isFalse()
    }

    // ---- Helpers ----------------------------------------------------------------------------

    private fun workManager(): WorkManager = WorkManager.getInstance(context)

    /** An entry under INCOMING that waits one hour; when it is started, it is held until the test releases it. */
    private fun seedWaitingIncoming(): UUID {
        val request = OneTimeWorkRequest.Builder(HeldSeedWorker::class.java).setInitialDelay(1L, TimeUnit.HOURS).build()
        workManager().enqueueUniqueWork("INCOMING", ExistingWorkPolicy.REPLACE, request)
        tasks.runAll()
        assertWithMessage("precondition: the seed").that(state(request.id)).isEqualTo("ENQUEUED")
        return request.id
    }

    /** What the end of the delay does: WorkManager is asked to start the entry. The start itself is two later tasks. */
    private fun askForStart(id: UUID) = WorkManagerTestInitHelper.getTestDriver(context)!!.setInitialDelayMet(id)

    /** Runs the tasks that are queued now, and none of those they queue. */
    private fun runUpToHere() {
        var reached = false
        val taskExecutor = Class.forName(IMPL + "WorkManagerImpl").getMethod("getWorkTaskExecutor").invoke(workManager())
        val serial = Class.forName(IMPL + "utils.taskexecutor.TaskExecutor").getMethod("getSerialTaskExecutor").invoke(taskExecutor)
        (serial as Executor).execute { reached = true }
        tasks.runUntil("the tasks queued so far") { reached }
    }

    /** The stored state, read past the queue: getWorkInfoById would itself be a task and wait behind the others. */
    private fun state(id: UUID): String {
        val database = Class.forName(IMPL + "WorkManagerImpl").getMethod("getWorkDatabase").invoke(workManager())
        val dao = Class.forName(IMPL + "WorkDatabase").getMethod("workSpecDao").invoke(database)
        val stored = Class.forName(IMPL + "model.WorkSpecDao").getMethod("getState", String::class.java).invoke(dao, id.toString())
        return "$stored"
    }

    private fun run(id: UUID): String {
        assertWithMessage("the held worker started").that(HeldRun.current.started.await(10L, TimeUnit.SECONDS)).isTrue()
        return "${state(id)}, worker stopped: ${HeldRun.current.worker!!.isStopped}"
    }

    /** What the switch-off has read under INCOMING so far: the end of the line it writes with the reading. */
    private fun readings(): List<String> = ShadowLog.getLogsForTag(BackupWorker.TAG).mapNotNull { it.msg }
        .filter { it.startsWith("WorkManagerScheduler: auto backup is off, INCOMING: ") }.map { it.substringAfterLast(", ") }

    private fun endTheRun() {
        HeldRun.current.release.countDown()
        workerExecutor.submit(Runnable {}).get(10L, TimeUnit.SECONDS)
        tasks.runAll()
    }

    private companion object {
        const val IMPL = "androidx.work.impl."
    }
}

/** U-083: an executor whose tasks wait until the test runs them, in their order, on the test's thread. */
internal class SteppedExecutor : Executor {
    private val queue = ConcurrentLinkedQueue<Runnable>()

    override fun execute(command: Runnable) {
        queue.add(command)
    }

    /** Runs one task after the other until [reached]; fails when none is left, or after a thousand. */
    fun runUntil(label: String, reached: () -> Boolean) {
        var left = 1000
        while (!reached()) {
            val task = queue.poll()
            assertWithMessage("a task is left to run until: $label").that(task != null && left-- > 0).isTrue()
            task!!.run()
        }
    }

    /** Runs every task, those included that are queued meanwhile. */
    fun runAll() = runUntil("nothing is queued") { queue.isEmpty() }
}
```

**Why these orders come out (read in WorkManager and work-testing 2.9.1).** `initializeTestWorkManager(context, config)` puts in its synchronous executors only if `isUsingDefaultTaskExecutor()`; with `setTaskExecutor` it builds the library's own
`SerialExecutorImpl` over the given one, which hands over one task at a time, in the order of arrival. A start is two tasks: `StartWorkRunnable`, which queues `WorkerWrapper.run`, which writes `RUNNING` and starts the worker. The switch-off queues the
cancel of the trigger and two readings; the listener on a reading queues the cancel of the entry.

| Test | Queue, in order | What the library gives |
|------|-----------------|------------------------|
| O1 | start asked, trigger cancel, readings (`ENQUEUED`), **run**, **cancel** | the worker starts and is stopped by the cancel: `CANCELLED` |
| O2 | start asked, **run**, trigger cancel, readings (`RUNNING`) | left; the run ends `SUCCEEDED` |
| O3 | trigger cancel, readings (`ENQUEUED`), start asked, **cancel**, run | the run finds itself interrupted; the worker never starts |

`PRESERVE_EXECUTORS` was not chosen: it also puts the main-thread step on the real main looper, which the test would have to idle in step with the queue, for no further order of these tasks.

**What the probe proves, and what not.** It proves the order argument of 2.2 for WorkManager's own queue, database, processor and cancel, on the same serial executor class a phone uses: in all three orders the switch-off does what 2.2 says. The run is a held plain worker;
that a real automatic run which starts with auto backup off does nothing is proved by R1, R2, R13 and R14, and that "off" is stored before the switch-off is handled is still read (L7). It does not show the real main looper (on a phone the call of `doWork` waits there after
`RUNNING`, so a cancel can also fall in between; then the worker never works), Android's job scheduler, several threads at once, or a phone.

**Test toolchain.** The tests use APIs that existing tests already use (`TestListenableWorkerBuilder` with tag and attempt always set, `WorkManagerTestInitHelper`,
`ShadowLog`, Mockito mocks with an `Answer`, U-076's `setDelegate` stand-in, Guava's `SettableFuture`), and four that none uses yet: `Mockito.mockingDetails`, `Mockito.clearInvocations`,
`Shadows.shadowOf(Looper)` and `WorkInfo`'s public constructor. All were compiled for Amendment A2 against Mockito 5.24.0, Robolectric 4.18.1 and WorkManager 2.9.1 (section 10, S22).

### 3.3 The tool: `$TL/u083_tool.py` (Write tool, exactly as below, final newline)

```python
"""U-083: the plan's edits, injections and checks. From the repository root:
  python -I -X utf8 u083_tool.py text start|red|noset|end    every blob and every relied-on text, against the plan
  python -I -X utf8 u083_tool.py files PLAN                  write the new test files N-1 to N-4
  python -I -X utf8 u083_tool.py files PLAN N-5              write the probe of step I6 (N-5)
  python -I -X utf8 u083_tool.py apply PLAN E-1 [E-2 ...]    apply edits; checks all old texts first, then writes
  python -I -X utf8 u083_tool.py mutate PLAN M-A1            apply one injection to a file that has its end blob
  python -I -X utf8 u083_tool.py cases RUN RESULTS           the failing set of one run against plan table 4.8
States: start = before the story; red = start plus the new files; noset = everything but E-10; end = everything.
Exit 0 only when everything matches; on a mismatch nothing is written. A missing file is a mismatch. Files keep
their line endings; blobs are those of the LF form, as Git stores them."""
import hashlib, os, re, sys
import xml.etree.ElementTree as ET

S, T = 'app/src/main/java/com/zegoggles/smssync/', 'app/src/test/java/com/zegoggles/smssync/'
FILES = {'$APP': S + 'App.java', '$BS': S + 'scheduler/BackupScheduler.java', '$WMS': S + 'scheduler/WorkManagerScheduler.kt',
         '$BW': S + 'service/BackupWorker.kt', '$FGT': T + 'service/BackupWorkerForegroundTest.kt',
         '$SWT': T + 'service/AutoBackupOffSwitchTest.kt', '$RNT': T + 'service/AutoBackupOffRunTest.kt', '$APT': T + 'AppSettingsEventTest.java',
         '$RGT': T + 'service/RegularRegistrationTest.kt', '$RBT': T + 'service/WorkManagerSchedulerRegularBootTest.kt',
         '$ORT': T + 'service/AutoBackupOffOrderTest.kt'}
PROBE = '5ef3549f5878322473bed6df1ed2a2b574ed0fda'   # $ORT, step I6; the end state is right with it and without it
RBT = 'd37fa56ca079a4d7a1a2acc84741d12453211208'   # U-076's tests, never edited; M-A21 to M-A24 run them
START = {'$RBT': RBT,
         '$APP': '474f54a6d800c2e814934df3ae3c74e28551c2f6',
         '$BS': 'c804cb4701f9f645036d4d76f0258a7f30cdf861',
         '$WMS': 'bc397dda565d19272bb8b651b9103a384bfb32be',
         '$BW': 'e59f4e6dd3293c6f49102c95d4c6c0ef01f201a7',
         '$FGT': '4eddf9226a10d3b311334e430eea5a08dbdb0fe0'}
END = {'$RBT': RBT,
         '$APP': 'fdad0ea2dabab19d5a464815c9ece6dad90110ef',
         '$BS': 'fc0f2472d4b521d6e399370d7f4d357f820da5bf',
         '$WMS': '352de240704597caf7ea55f7667bda053d0708e8',
         '$BW': 'ced4ea5341d4608f2ab945f770ec76e10c553c28',
         '$FGT': '020e764b10cc4bdfbb4a0550b4ede8a2a76757c4',
         '$SWT': '3300853fb596a73a2f4dfa81d2322f2f4a37a5c9',
         '$RNT': '8068b9b3d8ae379ad277924b77b3325c4d2c4761',
         '$APT': 'f0326b2310adfb6d0d41d7c1f4c555c359be0405',
         '$RGT': '3b6e8ad1452809b56531ccc79b7193c98b175430'}
NEWFILES = ('$SWT', '$RNT', '$APT', '$RGT')
RED = dict({k: END[k] for k in NEWFILES}, **{'$SWT': '048e5edc0f8f4769d8b8f37002dea23f2735fbee'})   # N-1 as written, before E-9
MUT = {'M-A1': '1dc50e1c74d93e1558fe523d8d5010d85699570b',
         'M-A2': '3f1bfe442009eaf514b7fc71fcb9135a44d4c349',
         'M-A3': 'e02b072bd225eee54cf17b74a0d185f908b6feab',
         'M-A4': '9b42eb293ed6e2b2c4c48fc639dde687f105139f',
         'M-A5': 'f392335ebe07f6f36b0e50e52358257f90cf4ce0',
         'M-A6': 'eb3d33ac07d174337cdea942a3e5a01a3d9a8353',
         'M-A7': '8bddf818cc19499f1270c92d62bcd63a362254da',
         'M-A8': '40debb01ee6b279d9771d23a8b5b663860fb226d',
         'M-A9': '0923538e181ebbfb41011edbb21d2fda6e3479c7',
         'M-A10': 'd5fb7386a42d4a6cb247035fd86256340ed1575a',
         'M-A11': '74753fa3b428d8509f8e9df9c7db3982f19a64bc',
         'M-A12': '891be0bb788e48717ce3bd80830f2e4ee0574f27',
         'M-A13': 'e5ebdd5764a181cbfd4f03af4e7ceeea8ce5ef3a',
         'M-A14': '047f09ebefe90214be23711a6c9fc147230ec000',
         'M-A15': '41906a36e5769cdf543c0dd762b66145b486d834',
         'M-A16': 'dbc6f49fcb58a849c0df7d918e7e9a5873018809',
         'M-A17': 'cabab6c22a080fcedc7b25b25f778051b188ae4e',
         'M-A18': '918c7fb10403bb38af365100fdcfd03793ecd75e',
         'M-A19': '00e32d46ba502d10530818034f2fda9af81185e5',
         'M-A20': '661a3edf6fdc3b499301f91a42cf121ad8d2af77',
         'M-A21': '80f67edd75c908caa25b6ed9c5ce6c7614f7d253',
         'M-A22': '61f645073f95bdbd1ac7ab51dd605e091e43143c',
         'M-A23': 'a66477d1ceb8ef1f3e7f2d8d48c9553861fdc0c5',
         'M-A24': '6e2f07ccdc2b7dd28e661484767efe89d241288d',
         'M-A25': 'a590a00c25fc126a9c629dff0f84835cf7681031',
         'M-A26': '3f985fae9679aadaa2e385ab6f81dc4e1ccdc56d',
         'M-A27': '6bd863877b236c5ef3064fc59060ed41a13c1c1e',
         'M-A28': '2b46faee2e294cd1fe197c3880b26f9c46d70a7c',
         'M-A29': '6944a1dadf25c57b8aeb36a72be73f4dff5d9406',
         'M-A30': 'e0e49c0a91186f904a2924d8479f15e8914dfd49',
         'M-A31': '203d1706c59e41073d4ede1940954193bdb10f9f'}
# texts of files this story does not change: (file, text)
RELY = [
    (T + 'service/LateVisibleSmsFixtures.kt', 'internal class LateSmsHarness(val context: Context) {\n'),
    (T + 'service/LateVisibleSmsFixtures.kt', '    var onCheckSettings: (() -> Unit)? = null\n    var onOpenFolder: (() -> Unit)? = null\n    var beforeAppend: (() -> Unit)? = null\n'),
    (S + 'service/WorkerRetry.kt', 'internal fun ListenableWorker.retryOrGiveUp(tag: String, site: String): ListenableWorker.Result {\n'),
    (S + 'service/RestoreWorker.kt', '        const val RESTORE_WORK_NAME = "RESTORE"\n'),
    (S + 'preferences/Preferences.java', '        ENABLE_AUTO_BACKUP("enable_auto_sync"),\n'),
    (S + 'preferences/Preferences.java', '        INCOMING_TIMEOUT_SECONDS("auto_backup_incoming_schedule"),\n'),
    (S + 'FlowCollectHelper.kt', '        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)\n'),
    ('app/build.gradle', "    implementation 'androidx.work:work-runtime-ktx:2.9.1'\n"),
    ('app/build.gradle', "    testImplementation 'androidx.work:work-testing:2.9.1'\n"),
]

P = 'com.zegoggles.smssync.'
W, R, A = 'service.AutoBackupOffSwitchTest.', 'service.AutoBackupOffRunTest.', 'AppSettingsEventTest.'
F, C = 'service.BackupWorkerForegroundTest.', 'service.BackupWorkerRetryCapTest.'
G, B = 'service.RegularRegistrationTest.', 'service.WorkManagerSchedulerRegularBootTest.'
W1, W2 = W + 'switchOff_waitingIncoming_inItsDelay_cancelled', W + 'switchOff_waitingIncoming_afterRetry_cancelled'
W3, W4 = W + 'switchOff_regularAndContentTrigger_cancelled', W + 'switchOff_oneTimeRegularOfAnEarlierBuild_cancelled'
W5, W6 = W + 'switchOff_runningRegular_finishes', W + 'switchOff_runningIncoming_finishes'
W7, W8 = W + 'switchOff_blockedIncoming_cancelled_theRunningOneFinishes', W + 'switchOff_thenOnAgain_oneRegistrationEach'
W9, W10 = W + 'switchOff_waitingBroadcastBackup_untouched', W + 'switchOff_waitingManualSkipRestore_untouched'
W11 = W + 'switchOff_stateUnreadable_warnsAndCancelsNothingByState'
R1, R2 = (R + f'autoBackupOff_starting{x}_endsAtOnce' for x in ('Incoming', 'Regular'))
R3, R4 = (R + f'switchedOffDuringFailing{x}_retries_nextStartEndsAtOnce' for x in ('Incoming', 'Regular'))
R5, R6 = (R + f'switchedOffDuring{x}_theRunFinishes' for x in ('Incoming', 'Regular'))
R7, R8 = R + 'autoBackupOff_startingBroadcastBackup_backsUp', R + 'autoBackupOff_startingManualBackup_backsUp'
R9, R10 = R + 'autoBackupOff_startingRunWithoutTypeTag_backsUp', R + 'autoBackupOff_startingSkip_setsTheWatermark'
R11, R12 = (R + f'autoBackupOn_starting{x}_backsUp' for x in ('Incoming', 'Regular'))
A1, A2 = A + 'settingsEvent_autoBackupOff_cancelsOnlyWhatWaits', A + 'settingsEvent_autoBackupOn_cancelsAllAndSchedulesAgain'
W12, W13 = W + 'switchOff_stateStillOpen_callerDoesNotWait', W + 'switchOff_encryptionDegraded_waitingIncoming_cancelled'
R19, R20 = R + 'autoBackupOff_broadcastAtHighAttempts_backsUp', R + 'autoBackupOff_skipAtHighAttempts_setsTheWatermark'
G9 = G + 'boot_beforeTheFirstRun_keepsTheEntry_firstRunAfter60s'
O = 'service.AutoBackupOffOrderTest.'
O1, O2 = O + 'startBetweenTheReadingAndTheCancel_isStopped', O + 'startBeforeTheReading_isLeft_andFinishes'
O3 = O + 'cancelBeforeTheStart_theWorkerNeverRuns'
ORD = {O1, O2, O3}
R13, R14 = (R + f'autoBackupOff_{x}AtHighAttempts_endsAtOnce' for x in ('incoming', 'regular'))
R15, R16 = (R + f'autoBackupOn_{x}AtHighAttempts_backsUp' for x in ('incoming', 'regular'))
R17, R18 = R + 'autoBackupOff_manualAtHighAttempts_backsUp', R + 'autoBackupOn_manualAtAnyAttempt_backsUp'
A3, A4 = A + 'settingsEvent_autoBackupOn_incomingDelayZero_noContentTrigger', A + 'settingsEvent_autoBackupOn_regularNever_isLeftToTheScheduler'
G1, G2, G3 = G + 'boot_whileRegularIsRunning_leavesItRunning', G + 'regular_nothingRegistered_firstRunHasNoDelay', G + 'regular_overOneTimeSeed_firstRunHasNoDelay'
G4, G5, G6 = (G + f'boot_overOneTimeSeed_{x}_firstRunAfter60s' for x in ('enqueued', 'cancelled', 'succeeded'))
G7, G8 = G + 'boot_updateStillOpen_callerDoesNotWait', G + 'fallback_enqueueStillOpen_callerDoesNotWait'
NEW = {W1, W2, W3, W4, W5, W6, W7, W8, W9, W10, W11, W12, W13, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, R13, R14, R15, R16, R17, R18,
       R19, R20, A1, A2, A3, A4, G1, G2, G3, G4, G5, G6, G7, G8, G9}
T1, T31 = B + 'boot_afterRegisteredRegular_keepsSamePeriodicEntry', B + 'boot_afterRegularHasRun_keepsTheSchedule'   # U-076's numbers
T24, T25 = B + 'regular_belowMinimum_raisedTo900s', B + 'regular_offeredValues_useOwnInterval'
T26, T27 = B + 'never_incomingPathUnchanged', B + 'boot_degraded_afterRegistered_leavesItUnchanged'
T28, T29 = B + 'boot_degraded_never_cancelsNothing', B + 'boot_leavesContentTriggerUnchanged'
T30 = B + 'boot_autoBackupOff_cancelsAll'
BOOT = {T1, T24, T25, T26, T27, T28, T29, T30, T31}
F6, F7 = F + 'automaticTypes_doNotRequestForeground', F + 'automaticTypes_foregroundRefused_runAsToday'
CAP = {C + n for n in ('start_afterManyAttempts_backsUp_attempt4', 'start_afterManyAttempts_backsUp_attempt10',
                       'start_afterManyAttempts_backsUp_attempt64', 'ownRetry_beyondCap_fails_p1_attempt64',
                       'ownRetry_beyondCap_fails_p2_attempt4', 'ownRetry_beyondCap_fails_p2_attempt64',
                       'stoppedRun_thenAttempt4_continuesAboveTheWatermark', 'cancelledRun_atAttempt4_endsCancelled')}
SETS = {
    'RED': {W1, W2, W5, W7, W11, W12, W13, R1, R2, R3, R4, R13, R14, A1}, 'NOSET': {F6, F7}, 'GREEN': set(),
    'M-A1': {W1, W2, W7, W11, W13}, 'M-A2': {W3, W4, W11}, 'M-A3': {W3, W11, W12}, 'M-A4': {W5, W6, W7}, 'M-A5': {W9, W10, W11},
    'M-A6': {A1}, 'M-A7': {A2, A3, A4}, 'M-A8': {R1, R2, R3, R4, R13, R14}, 'M-A9': {R2, R4, R14},
    'M-A10': {R1, R2, R7, R8, R9, R10, R13, R14, R17, R19, R20}, 'M-A11': {R1, R2, R3, R4, R13, R14},
    'M-A12': {R3, R4, R5, R6, R11, R12, R15, R16}, 'M-A13': {W7}, 'M-A14': {W7, W12}, 'M-A15': {W11},
    'M-A16': CAP | {R15, R16, R17, R18, R19, R20}, 'M-A17': {F6, F7}, 'M-A18': {R15, R16, R19}, 'M-A19': {R13, R14}, 'M-A20': {A3},
    'M-A21': {G1, G9, T1, T29, T31}, 'M-A22': {T27, T28, T30}, 'M-A23': {T24, T25}, 'M-A24': {T26},
    'M-A25': {G2, G3}, 'M-A26': {G4, G5, G6}, 'M-A27': {G7, G8}, 'M-A28': {G8}, 'M-A29': {W12}, 'M-A30': {W12},
    'PROBE': set(), 'M-A31': ORD,
}
THREE = [W[:-1], R[:-1], A[:-1]]
FOUR = THREE + [G[:-1]]
CLASSES = {'RED': FOUR, 'NOSET': FOUR + [F[:-1]], 'GREEN': FOUR + [F[:-1], C[:-1], B[:-1]], 'M-A16': [C[:-1], R[:-1]], 'M-A17': [F[:-1]]}   # others: THREE
CLASSES.update({f'M-A{i}': FOUR + ([B[:-1]] if i < 25 else []) for i in range(21, 29)})
CLASSES.update({'PROBE': [O[:-1]], 'M-A31': [O[:-1]]})
AFTER, MANUAL = r'Result of a start with auto backup off', r'SMS a manual backup uploads afterwards'
AT4, OPEN = r'Result at attempt 4', r'scheduleBootup\(\) while its UPDATE is open.*still waiting'
UNREAD, DELAY = r'warnings about the unreadable state', r'first-run delay in ms'
S1C, S2C, S7B = r'in its delay.*CANCELLED.*ENQUEUED', r'after its retry.*CANCELLED.*ENQUEUED', r'state of the blocked entry.*BLOCKED'
S13C, KEPT = r'encryption degraded.*CANCELLED.*ENQUEUED', r'an in-place UPDATE keeps it'
# U-081's eight tests under M-A16: the first assertion each one missed when that story ran the same fault as its M-R13
CAPWHY = {n: r'starting entries' if n.endswith('_p1_attempt64') else r'checkSettings calls' if '_p2_' in n else r'end of the run at attempt \d+.*backoff_cap_exceeded' for n in CAP}
# what the failure message must say, for every expected failure
WHY = {'RED': {W1: S1C, W2: S2C, W5: r'the running REGULAR entry.*CANCELLED, worker stopped: true', W7: S7B, W11: UNREAD,
               W12: r'cancels while the state is open.*cancelUniqueWork REGULAR', W13: S13C,
               R1: AFTER, R2: AFTER, R3: AFTER, R4: AFTER, R13: AFTER, R14: AFTER, A1: r'calls to the scheduler.*cancelAll'},
       'NOSET': {F6: r'INCOMING: transport factory create\(\) calls', F7: r'INCOMING: Result'},
       'M-A1': {W1: S1C, W2: S2C, W7: S7B, W11: UNREAD, W13: S13C},
       'M-A2': {W3: r'unfinished entries under REGULAR', W4: r'state of the one-time REGULAR entry', W11: UNREAD},
       'M-A3': {W3: r'unfinished entries under CONTENT_TRIGGER', W11: r'\bcancels / ', W12: r'cancels while the state is open'},
       'M-A4': {W5: r'the running REGULAR entry.*CANCELLED', W6: r'the running INCOMING entry.*CANCELLED', W7: r'the running entry of the same name'},
       'M-A5': {W9: r'entries under BROADCAST_INTENT', W10: r'entries under MANUAL', W11: UNREAD},
       'M-A6': {A1: r'calls to the scheduler.*cancelAll'},
       'M-A7': {k: r'calls to the scheduler.*cancelWaitingAutomatic' for k in (A2, A3, A4)},
       'M-A8': {k: AFTER for k in (R1, R2, R3, R4, R13, R14)}, 'M-A9': {k: AFTER for k in (R2, R4, R14)},
       'M-A10': {R1: MANUAL, R2: MANUAL, R13: MANUAL, R14: MANUAL, R7: r'uploaded SMS', R8: r'uploaded SMS', R9: r'uploaded SMS',
                 R10: r'SMS watermark at attempt 0', R17: r'uploaded SMS at attempt 4', R19: r'uploaded SMS at attempt 4', R20: r'SMS watermark at attempt 4'},
       'M-A11': {k: AFTER for k in (R1, R2, R3, R4, R13, R14)},
       'M-A12': {R3: r'Result of the run in progress', R4: r'Result of the run in progress', R5: r'uploaded SMS', R6: r'uploaded SMS',
                 R11: r'uploaded SMS', R12: r'uploaded SMS', R15: r'uploaded SMS at attempt 4', R16: r'uploaded SMS at attempt 4'},
       'M-A13': {W7: S7B}, 'M-A14': {W7: r'the running entry of the same name', W12: r'cancels once the state is there'}, 'M-A15': {W11: UNREAD},
       'M-A16': dict({k: AT4 for k in (R15, R16, R17, R18, R19, R20)}, **CAPWHY), 'M-A17': {F6: r'INCOMING: foreground requests', F7: r'INCOMING: refusal warnings'},
       'M-A18': {R15: AT4, R16: AT4, R19: AT4}, 'M-A19': {R13: AFTER, R14: AFTER}, 'M-A20': {A3: r'incoming delay 0.*scheduleContentTrigger'},
       'M-A21': {G1: r'the running REGULAR entry', G9: KEPT, T1: KEPT, T31: KEPT, T29: r'CONTENT_TRIGGER state'},
       'M-A22': {T27: r'scheduleBootup\(\) while degraded', T28: r'state.*ENQUEUED.*CANCELLED', T30: r'scheduleBootup\(\) with auto backup off'},
       'M-A23': {T24: r'regularTimeoutSecs=60: repeatIntervalMillis', T25: r'regularTimeoutSecs=1800: repeatIntervalMillis'},
       'M-A24': {T26: r'scheduleIncoming\(\)'}, 'M-A25': {G2: DELAY, G3: DELAY}, 'M-A26': {G4: DELAY, G5: DELAY, G6: DELAY},
       'M-A27': {G7: OPEN, G8: OPEN}, 'M-A28': {G8: r'the listener on the failed UPDATE.*still waiting'},
       'M-A29': {W12: r'the switch-off while the state is open.*still waiting'},
       'M-A30': {W12: r'the listener while its cancels are open.*still waiting'},
       'M-A31': {O1: r'the entry after its cancel.*RUNNING, worker stopped: false', O2: r'the entry that ran before the reading.*CANCELLED, worker stopped: true',
                 O3: r'the entry whose cancel came first.*RUNNING'}}


def read(path):
    with open(path, encoding='utf-8', newline='') as f:
        raw = f.read()
    return raw.replace('\r\n', '\n'), '\r\n' in raw


def blob(text):
    data = text.encode('utf-8')
    return hashlib.sha1(b'blob %d\x00' % len(data) + data).hexdigest()


def write(path, text, crlf):
    with open(path, 'w', encoding='utf-8', newline='') as f:
        f.write(text.replace('\n', '\r\n') if crlf else text)


def is_blob(path, want):
    if not os.path.isfile(path):
        print(f'BAD MISSING {path}')
        return False
    got = blob(read(path)[0])
    print(f"{'ok ' if got == want else 'BAD'} {got} {path}" + ('' if got == want else f' expected {want}'))
    return got == want


def text_state(state):
    want = {k: START[k] for k in START} if state in ('start', 'red') else dict(END)
    if state == 'red':
        want.update(RED)
    if state == 'noset':
        want['$FGT'] = START['$FGT']
    bad = sum(not is_blob(FILES[k], v) for k, v in want.items())
    for k in NEWFILES:
        if state == 'start' and os.path.exists(FILES[k]):
            bad += 1
            print(f'BAD exists already: {FILES[k]}')
    for path, needle in RELY:
        n = read(path)[0].count(needle) if os.path.isfile(path) else -1
        bad += n != 1
        print(f"{'ok ' if n == 1 else 'BAD'} found={n} expected=1 {path}: {needle.strip().splitlines()[0]}")
    probe = os.path.exists(FILES['$ORT'])   # step I6: the probe belongs to the end state, or is absent
    if probe:
        bad += not is_blob(FILES['$ORT'], PROBE) or state != 'end'
    print(f"RESULT text {state} mismatches={bad} probe={'yes' if probe else 'no'}")
    return bad == 0


def block(plan, key, count):
    """The file key and the first `count` fenced texts of the plan entry that starts '**key**, `$FILE`'."""
    heads = re.findall(r'^\*\*' + re.escape(key) + r'\*\*, `(\$\w+)`(.*)$', plan, re.M)
    if len(heads) != 1:
        raise SystemExit(f'BAD plan entry {key}: found {len(heads)} times')
    start = re.search(r'^\*\*' + re.escape(key) + r'\*\*, `', plan, re.M).start()
    after = re.search(r'^(\*\*[NEM]-\w+\*\*, `|#)', plan[start + 1:], re.M)
    part = plan[start:start + 1 + after.start()] if after and count == 2 else plan[start:]
    texts = re.findall(r'^```\w+\n(.*?)^```$', part, re.S | re.M)
    if count == 2 and len(texts) == 1 and re.search(r'^new: nothing$', part, re.M):
        texts.append('')
    if len(texts) < count:
        raise SystemExit(f'BAD plan entry {key}: {len(texts)} texts')
    return FILES[heads[0][0]], texts[:count]


def files(plan, keys):
    todo = [(k, *block(plan, k, 1)) for k in keys]
    there = [path for _, path, _ in todo if os.path.exists(path)]
    if there:
        print(f'BAD exists already, nothing written: {there}')
        return False
    ok = True
    for _, path, (text,) in todo:
        write(path, text, False)
        ok &= is_blob(path, dict(RED, **{'$ORT': PROBE})[next(k for k in FILES if FILES[k] == path)])
    return ok


def edit(plan, keys):
    now, bad = {}, 0
    for key in keys:
        path, (old, new) = block(plan, key, 2)
        if path not in now:
            if not os.path.isfile(path):
                print(f'BAD {key} MISSING {path}')
                bad += 1
                continue
            now[path] = read(path)
        text, crlf = now[path]
        n = text.count(old)
        print(f"{'ok ' if n == 1 else 'BAD'} {key} old text found={n} expected=1 {path}")
        bad += n != 1
        now[path] = (text.replace(old, new), crlf)
    if bad:
        print(f'RESULT mismatches={bad}, nothing written')
        return False
    for path, (text, crlf) in now.items():
        write(path, text, crlf)
        print(f'wrote {blob(text)} {path}')
    return True


def mutate(plan, key):
    path = block(plan, key, 2)[0]
    if not is_blob(path, END[next(k for k in FILES if FILES[k] == path)]) or not edit(plan, [key]):
        return False
    return is_blob(path, MUT[key])


def cases(run, results):
    classes, failed, seen, bad = CLASSES.get(run, THREE), set(), set(), []
    for c in classes:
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
            if el.tag == 'skipped':
                bad.append(f'skipped: {name}')
                continue
            failed.add(name)
            message = ' / '.join((el.get('message') or '').split('\n'))[:400]
            print(f"FAIL {name} [{el.get('type')}] {message}")
            want = WHY.get(run, {}).get(name)
            if want and not re.search(want, message):
                bad.append(f'failed for another reason: {name}')
    due = {n for n in NEW | {F6, F7} | CAP | BOOT | ORD if n.rsplit('.', 1)[0] in classes}
    bad += [f'not run: {n}' for n in sorted(due - seen)]
    bad += [f'unknown test in a new class: {n}' for n in sorted(seen - NEW - ORD) if n.startswith((W, R, A, G, O))]
    bad += [f'expected to fail, passed: {n}' for n in sorted(SETS[run] - failed)]
    bad += [f'failed, not expected: {n}' for n in sorted(failed - SETS[run])]
    for b in bad:
        print('BAD ' + b)
    survived = run in MUT and bad and all(b.startswith('expected to fail, passed') for b in bad)   # the run is sound, the fault was not seen
    print(f"RESULT run={run} cases={len(seen)} failed={len(failed)} expected={len(SETS[run])} "
          f"{'SURVIVED' if survived else 'DOES NOT MATCH' if bad else 'matches'}")
    return not bad


if __name__ == '__main__':
    a = sys.argv[1:]
    ok = None
    if len(a) == 2 and a[0] == 'text' and a[1] in ('start', 'red', 'noset', 'end'):
        ok = text_state(a[1])
    elif len(a) == 2 and a[0] == 'files':
        ok = files(read(a[1])[0], ('N-1', 'N-2', 'N-3', 'N-4'))
    elif len(a) == 3 and a[0] == 'files' and a[2] == 'N-5':
        ok = files(read(a[1])[0], ('N-5',))
    elif len(a) > 2 and a[0] == 'apply':
        ok = edit(read(a[1])[0], a[2:])
    elif len(a) == 3 and a[0] == 'mutate' and a[2] in MUT:
        ok = mutate(read(a[1])[0], a[2])
    elif len(a) == 3 and a[0] == 'cases' and a[1] in SETS:
        ok = cases(a[1], a[2])
    sys.exit(__doc__ if ok is None else 0 if ok else 1)
```

## 4. Steps

### 4.0 Conventions: this block opens every shell call

```bash
unset MSYS_NO_PATHCONV          # from the repository root
W=sdlc/artifacts/build/sprints/sprint-025/U-083; E=$W/evidence; M=$E/mutations; TL=$E/tools; ML=$E/mutation-log.md
PLAN=$W/plan.md; U83="python -I -X utf8 $TL/u083_tool.py"
T=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools          # read-only: sanitize.py, junit_totals.py, jacoco_pkgs.py
U69T=sdlc/artifacts/build/sprints/sprint-024/U-069/evidence/tools       # read-only: jacoco_classes.py
MS=app/src/main/java/com/zegoggles/smssync; TS=app/src/test/java/com/zegoggles/smssync
APP=$MS/App.java; BS=$MS/scheduler/BackupScheduler.java; WMS=$MS/scheduler/WorkManagerScheduler.kt; BW=$MS/service/BackupWorker.kt
FGT=$TS/service/BackupWorkerForegroundTest.kt; NEW="$TS/service/AutoBackupOffSwitchTest.kt $TS/service/AutoBackupOffRunTest.kt $TS/AppSettingsEventTest.java $TS/service/RegularRegistrationTest.kt"
CN=sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md
R=app/build/test-results/testDebugUnitTest; JX=app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml
P=com.zegoggles.smssync
RN="--tests $P.service.AutoBackupOffRunTest"; THREE="--tests $P.service.AutoBackupOffSwitchTest $RN --tests $P.AppSettingsEventTest"
FOUR="$THREE --tests $P.service.RegularRegistrationTest"; RB="--tests $P.service.WorkManagerSchedulerRegularBootTest"
ORT=$TS/service/AutoBackupOffOrderTest.kt; OT="--tests $P.service.AutoBackupOffOrderTest"   # step I6
FG="--tests $P.service.BackupWorkerForegroundTest"; CAP="--tests $P.service.BackupWorkerRetryCapTest"
REG="--tests $P.service.WorkManagerScheduler* --tests $P.receiver.BootReceiverTest --tests $P.worker.BackupTriggerWorkerTest --tests $P.activity.MainViewModelTest --tests $P.service.BackupWorker*"
WORK="<the work folder the orchestrator's brief names>"   # raw logs, pristine copies, the end APK; never chosen by the developer, never named in a repository file
L=$WORK/logs; set -f   # set -f: the * in REG must reach Gradle
ref() { if grep -nE 'HTTP[^ ]* (403|429)|status code (403|429)|Too Many Requests|Could not (GET|HEAD)|[Rr]ate.?limit' "$1"; then echo "refusal=YES: row D11, the session ends"; return 1; else echo "refusal=none"; fi; }
gate() { rm -rf "$R" "$JX"; ./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport > "$L/$1.log" 2>&1; echo "exit=$?" >> "$L/$1.log"; tail -n 1 "$L/$1.log"; ref "$L/$1.log"; }
tests() { local n=$1; shift; rm -rf "$R"; ./gradlew --console=plain :app:testDebugUnitTest "$@" > "$L/$n.log" 2>&1; echo "exit=$?" >> "$L/$n.log"; tail -n 1 "$L/$n.log"; ref "$L/$n.log"; }
san() { [ -s "$1" ] || { echo "san: no input $1"; return 1; }; python -I -X utf8 $T/sanitize.py "$@"; }
cases() { rm -f "$L/cases.log" "$2"; $U83 cases "$1" $R > "$L/cases.log"; echo "cases-exit=$?" >> "$L/cases.log"; san "$L/cases.log" "$2" && tail -n 2 "$2"; }
clean() { local f; ( cd "$WORK/pristine" 2>/dev/null && sha256sum -c --quiet pristine.sha256 ) || { echo "clean=NO pristine copies"; return 1; }
  for f in $APP $BS $WMS $BW; do [ -f "$f" ] && [ "$(sha256sum < "$f")" = "$(sha256sum < "$WORK/pristine/$(basename "$f")")" ] || { echo "clean=NO $f"; return 1; }; done
  $U83 text end > "$L/clean.log" || { echo "clean=NO blobs"; grep BAD "$L/clean.log"; return 1; }
  [ "$(git status --porcelain --untracked-files=all -- app/src/main)" = "$(printf ' M %s\n M %s\n M %s\n M %s' $APP $BS $WMS $BW)" ] || { echo "clean=NO porcelain"; return 1; }
  echo "clean=yes"; }
back() { cp "$WORK/pristine/$(basename "$1")" "$1" && clean; }
inj() { local id=$1 run=${2:-$1} f c k s v; now() { date -u +%Y-%m-%dT%H:%M:%SZ; }
  case $id in M-A6|M-A7|M-A20) f=$APP;; M-A8|M-A9|M-A10|M-A11|M-A12|M-A16|M-A17|M-A18|M-A19) f=$BW;; *) f=$WMS;; esac
  case $id in M-A16) c="$CAP $RN";; M-A17) c=$FG;; M-A21|M-A22|M-A23|M-A24) c="$FOUR $RB";; M-A25|M-A26|M-A27|M-A28) c=$FOUR;; M-A31) c=$OT;; *) c=$THREE;; esac
  clean || return 1
  printf '\n### %s APPLYING %s\n- file: %s, sha256 %s\n- edit and expected failing set: plan, row %s of table 4.8\n' "$run" "$(now)" "$f" "$(sha256sum < "$f" | cut -c1-64)" "$id" >> $ML
  if $U83 mutate $PLAN $id > "$L/$run-mutate.log"; then if tests "$run" $c; then k=$(tail -n 1 "$L/$run.log"); else k="not judged: a repository refused (D11)"; fi; else k="not run: the edit does not match"; tail -n 3 "$L/$run-mutate.log"; fi
  s=$(back "$f" | tail -n 1); echo "$s"
  v="not conclusive"; case $k in exit=*) rm -f "$M/$run.txt"; cases $id "$M/$run.txt" && [ "$k" = "exit=1" ] && grep -q '^cases-exit=0$' "$M/$run.txt" && v=detected; grep -qs '^RESULT .* SURVIVED$' "$M/$run.txt" && v=survived;; esac
  printf -- '- run: %s\n- result: %s\n- verdict: %s\n- restored: %s %s\n' "$k" "$(grep '^RESULT' "$M/$run.txt" 2>/dev/null)" "$v" "$(now)" "$s" >> $ML; tail -n 4 $ML; }
ORDER="M-A1 M-A2 M-A3 M-A4 M-A5 M-A6 M-A7 M-A8 M-A9 M-A10 M-A11 M-A12 M-A13 M-A14 M-A15 M-A29 M-A30 M-A18 M-A19 M-A20 M-A16 M-A17 M-A21 M-A25 M-A26 M-A27 M-A28 M-A22 M-A23 M-A24"
nxt() { local id; for id in $ORDER; do grep -A 5 -E "^### $id(-r2)? APPLYING " $ML 2>/dev/null | grep -q '^- verdict: detected$' || { echo "next=$id"; return; }; done; echo "next=none: go to I5"; }
GF='^(BUILD |FAILURE|> Task :app:(assemble|test|jacoco|lintVital|compile)|exit=)|tests completed|FAILED$|^e: |error:'
```

- Git's warning "LF will be replaced by CRLF" is expected and harmless.
- Each Gradle call runs alone, in the foreground, with a tool timeout of 600000 ms. If the harness moves it to the background, wait for the
  notice and start nothing else. A log whose last line is not `exit=<n>` is a cut-off run (D9).
- `tests` and `gate` delete the old results first, and `cases` reports a class without a result file, so an earlier run is never read.
- **No Gradle command with `--refresh-dependencies` or `--write-verification-metadata`, ever** (rulings 136 and 138). After every run `ref` searches the log for a repository's refusal; anything but
  `refusal=none` ends the session at once (D11). A bare `403` is not a refusal: a stack trace holds lines such as `SandboxTestRunner.java:403` (a false alarm in U-081), and `ref` does not match them.
- **The work folder is the one the orchestrator's brief names** (ruling 133). A brief without one: ask, start nothing.
- **The framework's hooks change files while the session runs:** the front matter of the story file, this story's row in the sprint plan, `sdlc/.skill-context.json`. They are not the developer's, are never
  edited back or staged, and are no unclean tree. Every `git status` of this plan names paths under `app`, `k9mail-vendored`, `gradle` or the build files, so none of them trips on such a change.
- **An APK's hash identifies a file, not its source** (Record 62). Two builds of one source differ in the order of the entries and, in one `classes*.dex`, in a parameter name in the debug information of
  Hilt's generated `DaggerApp_HiltComponents_SingletonC$SingletonCImpl`. What ties an APK to the code is the blobs recorded beside it. No step compares APK hashes across two builds.
- **Truth 1.4.5** reports a failed comparison as the nested class `com.google.common.truth.Platform$ComparisonFailureWithFacts` (ruling 168). `u083_tool.py` prints that type as the report gives it and
  judges by test name and message only, never by class, so nothing in it can misread the name.

### I0 — Start state and baseline

1. `mkdir -p "$L" "$WORK/pristine" "$WORK/apk" $M $TL`; write the tool of 3.3; `git hash-object $TL/u083_tool.py` equals its blob in section 3 (D4).
2. Run, then `san "$L/I0-start.log" $E/I0-start.txt; cat $E/I0-start.txt`:
   ```bash
   { date -u +%Y-%m-%dT%H:%M:%SZ; git rev-parse HEAD; git merge-base --is-ancestor 6df7393f HEAD; echo "plan-head-ancestor-exit=$?"
   for s in U-074 U-079 U-071 U-072 U-076 U-077 U-078 U-081; do for g in $(git ls-files "sdlc/artifacts/build/sprints/sprint-025/$s-*.md"); do echo "$s $(git show "HEAD:$g" | grep -m1 '^status')"; done; done
   git show HEAD:$CN | grep -m1 '^status'; git show HEAD:$CN | grep -c '^4b\. \*\*Switching auto backup off cancels what is waiting'; git show HEAD:$CN | grep -c 'K-4, until story U-083'
   git status --porcelain --untracked-files=all -- app k9mail-vendored build.gradle settings.gradle gradle; echo "porcelain-end"
   $U83 text start; echo "text-exit=$?"
   git grep -n -e 'cancelWaitingAutomatic' -e 'auto backup is off' HEAD -- app; echo "new-names-exit=$?"
   git grep -h "@Test" HEAD -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"
   ./gradlew --status; } > "$L/I0-start.log" 2>&1
   ```
   Expected: ancestor exit 0; eight times `status: done`; `status: approved`, `1`, `1`; nothing before `porcelain-end`; `RESULT text start
   mismatches=0`, `text-exit=0`; `new-names-exit=1`; the count, recorded as `C0` with the commit id (**928** at `addddad1`; another number means a commit under `app` that this plan does not know: D1); no
   daemon `BUSY`. `git rev-parse HEAD > "$WORK/start.txt"`; later calls use `START=$(cat "$WORK/start.txt")`. Rows D1 to D3.
3. `gate I0-gate`, then
   ```bash
   san "$L/I0-gate.log" $E/I0-gate.txt --grep "$GF"
   python -I -X utf8 $T/junit_totals.py $R > $E/I0-junit-totals.txt; python -I -X utf8 $T/jacoco_pkgs.py $JX > $E/I0-jacoco-packages.txt
   for k in scheduler service; do python -I -X utf8 $U69T/jacoco_classes.py $JX $(echo $P/$k | tr . /); done > "$L/I0-classes.log"; grep -E '\.(WorkManagerScheduler|BackupWorker) |^PACKAGE' "$L/I0-classes.log" > $E/I0-classes.txt; cat $E/I0-junit-totals.txt $E/I0-classes.txt
   ```
   Expected `exit=0`, `refusal=none`, failures and errors 0, `tests=T0`, `skipped=S0` (928 and 2 in U-081's last gate). Record them. D5.
4. Begin `$W/implementation-log.md` now, not at the end: `START`, `C0`, `T0`, `S0`, and a section "Hand-over" (section 9), which is brought up to date after every finished step.

### I1 — Failing first (AC-12), and the two feasibility probes; no production edit

1. `$U83 files $PLAN; echo "files-exit=$?"` gives four `ok` lines and 0; `$U83 text red` ends `mismatches=0`; `git status --porcelain --untracked-files=all -- app` lists exactly the four new files as `??`. D4.
2. `tests I1-red $FOUR` (expected `exit=1`), then `cases RED $E/I1-red.txt`. Expected `RESULT run=RED cases=46 failed=14 expected=14 matches`, `cases-exit=0`.
   The tool also checks the reason of each failure. This run answers P-1 and P-2 (2.5) and the four points of A2 in 2.5. Write both outcomes into the implementation log at once. D6.

### I2 — The change

1. `$U83 apply $PLAN E-1 E-2 E-3 E-4 E-5 E-6 E-7 E-8 E-9 E-11; echo "apply-exit=$?"` gives ten `ok` lines, five `wrote` lines and 0. `$U83 text noset` ends `mismatches=0`. D4.
2. `START=$(cat "$WORK/start.txt"); git diff --numstat $START -- app; git diff -U0 $START -- $WMS | grep '^-[^-]'`: the numstat of section 3 without `$FGT`; exactly three removed lines, all comment lines (` *`). D4.
3. **The old test before its change** (AC-11): `tests I2-noset $FOUR $FG` (expected `exit=1`), `cases NOSET $E/I2-noset.txt`. Expected: exactly the two tests AC-11 names fail,
   because their `INCOMING` case now ends at once; the 46 new tests pass. D7.
4. `$U83 apply $PLAN E-10`; `$U83 text end > "$L/I2-text.log"; echo "text-exit=$?"; san "$L/I2-text.log" $E/I2-text-end.txt; tail -n 1 $E/I2-text-end.txt` gives `text-exit=0`, `mismatches=0`. D4.
5. `tests I2-green $FOUR $REG` (expected `exit=0`), `cases GREEN $E/I2-green.txt`, `python -I -X utf8 $T/junit_totals.py $R >> $E/I2-green.txt`. Expected `failed=0 … matches`; failures 0, errors 0. D7.

### I3 — Pristine copies

```bash
cp $APP $BS $WMS $BW "$WORK/pristine/" && ( cd "$WORK/pristine" && sha256sum App.java BackupScheduler.java WorkManagerScheduler.kt BackupWorker.kt > pristine.sha256 ); git hash-object -w $APP $BS $WMS $BW; clean
```
Expected: the four end blobs, `clean=yes`. Write the header of `$ML`: this protocol in a few lines, `START`, the four blobs, and: "An entry with
`APPLYING` and no `restored … clean=yes` line: nothing else runs until `back <file>` prints `clean=yes`. If the pristine copy is lost: `git cat-file --filters --path=<path> <blob> > <path>`
(on this machine the working copies are CRLF; the plain `git cat-file blob` form writes LF, and `clean` then says NO although the blob is right), then `clean`. Never `git checkout` or `git restore`: they would remove the change."

### I4 — Thirty injections, in the order of table 4.8

`nxt` prints the next one: the first id of `ORDER` without a `verdict: detected` entry in `$ML`. One call each: `inj M-A1` … `inj M-A15`, `inj M-A29`, `inj M-A30`, `inj M-A18`, `M-A19`, `M-A20`, `M-A16`, `M-A17`, `M-A21`, `M-A25` … `M-A28`, `M-A22`, `M-A23`, `M-A24` (about one
minute each, measured in U-081). `inj` checks the tree, writes the `APPLYING` entry, applies one edit (its blob is checked), runs Gradle once, **restores at once whatever the
result**, proves the restore (hash, blob, porcelain list) and only then judges the result. Each must end `verdict: detected` and `restored: … clean=yes`. `survived` means that the run was sound and a test that should have failed passed: a finding about the tests; `not conclusive` means that the run
shows nothing. D8, D10.

### I5 — End

1. `clean`; `r2=$(grep -c '^### [^ ]*-r2 APPLYING ' $ML); echo "due=$((30 + r2)) applied=$(grep -c '^### .* APPLYING ' $ML) restored=$(grep -c '^- restored: .* clean=yes$' $ML) detected=$(grep -c '^- verdict: detected$' $ML)"`.
   Expected `clean=yes`; `applied` and `restored` equal `due` (30 plus the lock-file repeats); `detected=30`; `nxt` prints `next=none: go to I5`. D8.
2. `gate I5-gate && cp app/build/outputs/apk/debug/app-debug.apk "$WORK/apk/end-app-debug.apk" && sha256sum < "$WORK/apk/end-app-debug.apk"`: this copy, saved at once, is the one the device check installs; a later build replaces the
   one under `app/build` with other bytes. Evidence as at I0 step 3 with the prefix `I5-`. Expected `exit=0`; `tests=T0 + 46` (974); failures 0; skipped not above `S0`; **coverage of the production files:** `WorkManagerScheduler` and
   `BackupWorker` with `missed` not above I0's. A line that is missed and new is named with the test that shows it runs; a line that always throws may stay unmarked by JaCoCo.
   The class `App` itself is not in the measured classes (U-077 plan, 2.5); its nested classes are (`App.java`, 14 of 20 lines in this gate), and nothing depends on them. D5.
3. Final checks:
   ```bash
   START=$(cat "$WORK/start.txt")
   { $U83 text end; echo "text-exit=$?"; clean
   git diff --name-only $START -- app/src/main; echo "main-end"; git diff --name-only $START -- app/src/test; git ls-files --others --exclude-standard -- app; echo "tests-end"
   git diff --name-only $START -- build.gradle app/build.gradle k9mail-vendored settings.gradle gradle sdlc/artifacts/design sdlc/artifacts/requirements; echo "must-be-empty-end"
   git log --oneline $START..HEAD -- app k9mail-vendored build.gradle settings.gradle gradle; echo "no-commit-end"
   git grep -n 'cancelWaitingAutomatic' -- app/src/main; grep -c '@Ignore' $NEW
   git grep --untracked -h "@Test" -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"; } > "$L/I5-final.log" 2>&1
   san "$L/I5-final.log" $E/I5-final-checks.txt; cat $E/I5-final-checks.txt
   ```
   Expected: `mismatches=0`; `clean=yes`; the four production files; `$FGT` and the four new files; two empty lists; four lines with the operation's name (the call in `App`, the
   declaration, one `{@link}` in the port's javadoc, the implementation); four times `0`; `C0 + 46` (974). These are working-tree forms. D8.
4. `python -I -X utf8 sdlc/artifacts/build/sprints/sprint-025/U-076/evidence/tools/u076_edits.py . mutants > "$L/I5-u076.log"; echo "u076-exit=$?"; tail -n 1 "$L/I5-u076.log"` gives 0 and `mismatches=0`: U-076's nine injections still find their places.
5. Read the diff for AC-4 (cancel by id only), AC-5 (`get()` only in the listener, and only on the state it was called for) and IC-2 (no parameter, no `androidx.work` type in the port). Finish `$W/implementation-log.md` (begun at I0 step 4): the 46 tests with
   their labels; the outcomes of P-3 to P-5 (P-1 and P-2 are there since I1); the reading; the `sha256sum` of the saved end APK with the four production blobs beside it, and where in the work folder the copy lies.
6. Hygiene scan, last: `grep -rnE '[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+\.[A-Za-z]{2,}|Users[/\\]|AppData' $W/implementation-log.md $E; echo "scan-exit=$?"` gives `scan-exit=1`. D13.

### I6 — Rework: a probe of the order (Amendment A4; code review B-1); a third developer session

I0 to I5 stand as they are recorded; nothing of them is run again or rewritten. **The session starts only when the orchestrator's brief says so:** the device check must be over or no Gradle run may touch it. Work folder, constraints and decision table as before.

1. **Before the tool changes:** block 4.0; `START=$(cat "$WORK/start.txt")` equals the log's; `git log --oneline $START..HEAD -- app k9mail-vendored build.gradle settings.gradle gradle` prints nothing; `git status --porcelain --untracked-files=all -- app` lists the nine files; `clean` prints `clean=yes`. D8, D14.
2. **The tool.** Write the tool of 3.3 again over `$TL/u083_tool.py`; `git hash-object $TL/u083_tool.py` equals its blob in section 3 (D4). `$U83 text end | tail -n 1` gives `RESULT text end mismatches=0 probe=no`; `clean` gives `clean=yes`.
3. **The probe.** `$U83 files $PLAN N-5; echo "files-exit=$?"` gives one `ok` line and 0; `$U83 text end | tail -n 1` gives `mismatches=0 probe=yes`. Then **one run as written:** `tests I6-probe $OT` (expected `exit=0`), `cases PROBE $E/I6-probe.txt`.
   Expected `RESULT run=PROBE cases=3 failed=0 expected=0 matches`, `cases-exit=0`. Otherwise D16.
4. **It can fail.** `inj M-A31`: `RESULT run=M-A31 cases=3 failed=3 expected=3 matches`, `verdict: detected`, `restored: … clean=yes`. Otherwise D16. `applied`, `restored` and `detected` in `$ML` are then 31.
5. **The end gate again,** because the tree has three tests more: `gate I6-gate`; evidence as at I0 step 3 with the prefix `I6-`. Expected `exit=0`, `refusal=none`, **977 tests**, 0 failures, 0 errors, 2 skipped, floors held; `WorkManagerScheduler` missed 25 and `BackupWorker` 16 as at I5
   (JaCoCo counts the new helper `SteppedExecutor` in package `service`, as it does the other test helpers). A failure of one of the three new tests: D16; any other mismatch: D5.
   **The APK of record stays that of I5.** The four production blobs are the same, so this gate's APK holds the same code; it is not copied, and `$WORK/apk/end-app-debug.apk` is not touched.
6. **Final checks:** the block of I5 step 3 with `I5-` replaced by `I6-` and `$NEW` by `$NEW $ORT`. Expected as there, but `probe=yes`, **five** new files, five times `0`, and `@Test` count **977**.
7. **The log** (below), then the hygiene scan of I5 step 6. D13.

**Outcome A, the probe is kept:** 49 new tests in five files, 977 at the end, 31 injections, **38 Gradle runs** (35 and probe, M-A31, gate).

**Outcome B, the fallback (D16).** No second try and no correction: the plan names none in advance, because every library call of N-5 was read and compiled. Whatever the reason, the steps are:
```bash
san "$L/I6-probe.log" $E/I6-probe-failed.txt --grep "$GF|AutoBackupOffOrderTest|Exception|Error"   # the log of the run that failed: I6-probe, M-A31 or I6-gate
rm app/src/test/java/com/zegoggles/smssync/service/AutoBackupOffOrderTest.kt
{ $U83 text end; echo "text-exit=$?"; clean; git status --porcelain --untracked-files=all -- app
git grep --untracked -h "@Test" -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"; } > "$L/I6-fallback.log" 2>&1; san "$L/I6-fallback.log" $E/I6-fallback.txt; tail -n 13 $E/I6-fallback.txt
```
Expected `mismatches=0 probe=no`, `clean=yes`, the nine files, **974**: byte for byte the tree of I5, so I5's gate stands and no gate is run. 46 new tests, 30 injections (31 if M-A31 had been applied), 36 Gradle runs (37 or 38 if the probe failed later).
`$E/I6-probe.txt`, if `cases` wrote it, stays as evidence.

**The log.** In both outcomes: a section "I6: Rework" (the steps, their results, the runs), "Hand-over" brought up to date, the front matter's `timestamp`. In outcome A also `tests_added: 49`, `tests_passing: 975`, `files_created: 5`; the heading "The 49 New Tests" with a row `AutoBackupOffOrderTest` (3), red none, guard O1 to O3;
the file in "Files", in the blob table (marked: added at I6, after the APK) and in the completion report (`tests_run: 977`, `tests_passed: 975`). The **last entry of "Runtime Claims" is replaced** as follows; `<…>` is filled from the evidence, nothing else is changed.

*Outcome A:*
~~~markdown
- **Claim:** Whichever of the reading, the cancel and a starting run comes first, the switch-off does what plan section 2.2 says: a start before the reading is left and finishes; a start between the reading and the cancel is stopped; a start behind the cancel never runs its worker.
  **Class:** concurrency/races
  **Probe design:** `AutoBackupOffOrderTest` gives WorkManager a task executor whose tasks the test runs one by one (`Configuration.Builder.setTaskExecutor`; work-testing then keeps the library's own `SerialExecutorImpl`). O1 to O3 place the start at the three points and check the place by the stored state and by the line written at the reading. It can fail: with the states swapped in the operation (M-A31) all three did.
  **Probe command + raw output:** `tests I6-probe $OT`: `<RESULT line of I6-probe.txt>`; `inj M-A31`: `<the three FAIL lines of mutations/M-A31.txt, message only>`, `<its RESULT line>`; the gate I6: `<totals>`
  **What it shows about a phone:** the order argument on WorkManager 2.9.1's own queue, database, processor and cancel. **What it does not:** the real main looper (there a cancel can also fall between the state RUNNING and the call of doWork), Android's job scheduler, several threads at once. The worker is a held stand-in; that a real automatic run started with auto backup off does nothing is shown by R1, R2, R13 and R14. That "off" is stored before the event is handled is read, not observed.
~~~
*Outcome B:*
~~~markdown
- **Claim:** On a phone, the order of the reading, the cancels and a starting run is the one of plan section 2.2.
  **Class:** concurrency/races
  **Escape-hatch justification:** UNVERIFIED, rests on reading. A probe was written and run once: `AutoBackupOffOrderTest` (plan, N-5) gives WorkManager a task executor whose tasks the test runs one by one and places a start before the reading, between the reading and the cancel, and behind the cancel. It did not work: `<command>`: `<the FAIL lines or the error, from I6-probe-failed.txt>`. `<One sentence: at which point it failed: set-up, placement, or a claim itself.>` A narrower probe fails too: with the synchronous executor the reading and the cancel run inside one call, so nothing can come between them; `PRESERVE_EXECUTORS` uses the same queue and adds the real main looper; and a stand-in for WorkManager would show the test's own order, not the library's. What is proved without the order: a running entry is left (S5 to S7), and an automatic run that starts with auto backup off does nothing (R1, R2, R13, R14). No device step is allowed to the developer, and the device check does not cover this order.
~~~
If the test failed at a **claim** and its "placement" assertions held, the library or the code does not do what 2.2 says: then outcome B's text is not used; stop and report (D16).

### 4.8 The injections

Each runs `$SWT`, `$RNT` and `$APT`, except: M-A16 (`BackupWorkerRetryCapTest` and `$RNT`); M-A17 (`BackupWorkerForegroundTest`); M-A21 to M-A24 (the four new classes and U-076's
`WorkManagerSchedulerRegularBootTest`, 78 cases); M-A25 to M-A28 (the four new classes). The failing set is complete over the classes run, and the tool checks **the reason** of every failure (for U-081's
eight tests the reasons are those its own evidence `mutations/M-R13.txt` shows). The full test names are in the tool. S1 to S13 are the tests of `$SWT`, R1 to R20 those of `$RNT`, A1 to A4 those of `$APT`, G1 to G9 those of `$RGT`, as in 5.1; T1 to T32 are U-076's own numbers.

| Id | File | Injection | Blob while applied | Failing set |
|----|------|-----------|--------------------|-------------|
| M-A1 | `$WMS` | leaves out `INCOMING` | `1dc50e1c74d93e1558fe523d8d5010d85699570b` | S1, S2, S7, S11, S13 |
| M-A2 | `$WMS` | leaves out `REGULAR` | `3f1bfe442009eaf514b7fc71fcb9135a44d4c349` | S3, S4, S11 |
| M-A3 | `$WMS` | leaves the content trigger registered | `e02b072bd225eee54cf17b74a0d185f908b6feab` | S3, S11, S12 |
| M-A4 | `$WMS` | cancels running entries too (the state is ignored) | `9b42eb293ed6e2b2c4c48fc639dde687f105139f` | S5, S6, S7 |
| M-A5 | `$WMS` | also cancels `BROADCAST_INTENT`, `MANUAL`, `SKIP`, `RESTORE` | `f392335ebe07f6f36b0e50e52358257f90cf4ce0` | S9, S10, S11 |
| M-A6 | `$APP` | `cancelAll()` when auto backup is off (the operation is not called) | `eb3d33ac07d174337cdea942a3e5a01a3d9a8353` | A1 |
| M-A7 | `$APP` | the operation instead of `cancelAll()` when it is on | `8bddf818cc19499f1270c92d62bcd63a362254da` | A2, A3, A4 |
| M-A8 | `$BW` | the rule at the start removed | `40debb01ee6b279d9771d23a8b5b663860fb226d` | R1 to R4, R13, R14 |
| M-A9 | `$BW` | the rule covers `INCOMING` only | `0923538e181ebbfb41011edbb21d2fda6e3479c7` | R2, R4, R14 |
| M-A10 | `$BW` | the rule covers every type | `d5fb7386a42d4a6cb247035fd86256340ed1575a` | R1, R2, R13, R14 (the manual backup afterwards), R7 to R10, R17, R19, R20 |
| M-A11 | `$BW` | the rule returns a retry | `74753fa3b428d8509f8e9df9c7db3982f19a64bc` | R1 to R4, R13, R14 |
| M-A12 | `$BW` | the rule ignores the setting | `891be0bb788e48717ce3bd80830f2e4ee0574f27` | R3 to R6, R11, R12, R15, R16 |
| M-A13 | `$WMS` | `BLOCKED` does not count as waiting | `e5ebdd5764a181cbfd4f03af4e7ceeea8ce5ef3a` | S7 |
| M-A14 | `$WMS` | cancels by name when something waits | `047f09ebefe90214be23711a6c9fc147230ec000` | S7, S12 |
| M-A15 | `$WMS` | an unreadable state is not logged | `41906a36e5769cdf543c0dd762b66145b486d834` | S11 |
| M-A29 | `$WMS` | the operation reads the state before the listener is added | `6944a1dadf25c57b8aeb36a72be73f4dff5d9406` | S12 |
| M-A30 | `$WMS` | the listener waits for the result of its own cancel (on a phone: a deadlock) | `e0e49c0a91186f904a2924d8479f15e8914dfd49` | S12 |
| M-A18 | `$BW` | **U-081's old refusal put back for automatic types only** (QA's fault Q-1; another app's backup included) | `918c7fb10403bb38af365100fdcfd03793ecd75e` | R15, R16, R19 |
| M-A19 | `$BW` | the rule holds only below attempt 4 | `00e32d46ba502d10530818034f2fda9af81185e5` | R13, R14 |
| M-A20 | `$APP` | the incoming condition is "0 or more" | `661a3edf6fdc3b499301f91a42cf121ad8d2af77` | A3 |
| M-A16 | `$BW` | re-run of U-081's M-R13: a retry-cap check at the start | `dbc6f49fcb58a849c0df7d918e7e9a5873018809` | the eight of that story's set; R15 to R20 |
| M-A17 | `$BW` | re-run of U-075's M-F4: every type asks for the foreground | `cabab6c22a080fcedc7b25b25f778051b188ae4e` | the two tests of AC-11 |
| M-A21 | `$WMS` | the boot path calls `cancelAll()` before it registers | `80f67edd75c908caa25b6ed9c5ce6c7614f7d253` | G1, G9; T1, T31, **T29** |
| M-A25 | `$WMS` | `scheduleRegular()` uses the boot delay | `a590a00c25fc126a9c629dff0f84835cf7681031` | G2, G3 |
| M-A26 | `$WMS` | the fallback loses the first-run delay | `3f985fae9679aadaa2e385ab6f81dc4e1ccdc56d` | G4, G5, G6 |
| M-A27 | `$WMS` | the `UPDATE`'s result is read before the listener is added (QA's own fault, U-076) | `6bd863877b236c5ef3064fc59060ed41a13c1c1e` | G7, G8 |
| M-A28 | `$WMS` | the fallback's result is read before the listener is added | `2b46faee2e294cd1fe197c3880b26f9c46d70a7c` | G8 |
| M-A22 | `$WMS` | the boot path has no gates | `61f645073f95bdbd1ac7ab51dd605e091e43143c` | **T27, T28, T30** |
| M-A23 | `$WMS` | the smallest interval is 60 minutes | `a66477d1ceb8ef1f3e7f2d8d48c9553861fdc0c5` | **T24, T25** |
| M-A24 | `$WMS` | the regular schedule "Never" also stops the incoming path | `6e2f07ccdc2b7dd28e661484767efe89d241288d` | **T26** |

**The rows stand in the order of the runs** (`ORDER` in block 4.0): this story's own faults first, U-076's guards last, so that an early stop costs only those. The ids are not renumbered.
M-A1 to M-A12 are the story's; M-A13 to M-A15 are added so that each decision in the operation, and test S11, has an injection. S8 fails under none: AC-13 allows that. M-A18 to M-A29 are Amendment A2's, M-A30 is A3's.
Injection M-A31 (Amendment A4) belongs to step I6 only and is not in `ORDER`: `$WMS`, the two states are swapped (what runs is cancelled, what waits is left), blob `203d1706c59e41073d4ede1940954193bdb10f9f`, run on `$ORT` alone, failing set O1, O2, O3, each at the claim, after its placement assertions have passed.
Under M-A27 to M-A30 a call waits for ten seconds before the test fails. Under M-A29 and M-A30 the run takes about 20 s longer than others: the interrupt of `CallerThread.end()` ends only the wait for the first name, the call then waits for the second one,
and `end()` gives up after its own ten seconds. One idle daemon thread is left until the test process ends; it holds the stand-in, never the real WorkManager.

**U-076's seven guards (ruling 169, point 4).** No injection of iteration 1 can break one: M-A1 to M-A5 and M-A13 to M-A15 change only the new operation, which those tests never call. Four can be broken
almost for nothing: M-A21 is needed anyway for G1 and breaks T29, and M-A22 breaks T27, T28 and T30 in one run. T24 to T26 take two more runs. **Decided: all seven, three runs beyond M-A21.** Reasons: a run takes
about a minute; the harness for judging reasons exists; and story U-073 relies on these guards when it changes the library under this class.

**M-A1**, `$WMS`, old:
```kotlin
        for (name in listOf(BackupType.REGULAR.name, BackupType.INCOMING.name)) {
```
new:
```kotlin
        for (name in listOf(BackupType.REGULAR.name)) {
```

**M-A2**, `$WMS`, old:
```kotlin
        for (name in listOf(BackupType.REGULAR.name, BackupType.INCOMING.name)) {
```
new:
```kotlin
        for (name in listOf(BackupType.INCOMING.name)) {
```

**M-A3**, `$WMS`, old:
```kotlin
        workManager.cancelUniqueWork(CONTENT_TRIGGER_UNIQUE_NAME)
```
new: nothing

**M-A4**, `$WMS`, old:
```kotlin
        val waiting = infos.filter { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.BLOCKED }
```
new:
```kotlin
        val waiting = infos.filter { !it.state.isFinished }
```

**M-A5**, `$WMS`, old:
```kotlin
        for (name in listOf(BackupType.REGULAR.name, BackupType.INCOMING.name)) {
```
new:
```kotlin
        for (name in listOf("REGULAR", "INCOMING", "BROADCAST_INTENT", "MANUAL", "SKIP", "RESTORE")) {
```

**M-A6**, `$APP`, old:
```java
            scheduler.cancelWaitingAutomatic();
```
new:
```java
            scheduler.cancelAll();
```

**M-A7**, `$APP`, old:
```java
            scheduler.cancelAll();
```
new:
```java
            scheduler.cancelWaitingAutomatic();
```

**M-A8**, `$BW`, old:
```kotlin
        if ((backupType == BackupType.INCOMING || backupType == BackupType.REGULAR) && !preferences.isAutoBackupEnabled) {
```
new:
```kotlin
        if (false) {
```

**M-A9**, `$BW`, old:
```kotlin
        if ((backupType == BackupType.INCOMING || backupType == BackupType.REGULAR) && !preferences.isAutoBackupEnabled) {
```
new:
```kotlin
        if (backupType == BackupType.INCOMING && !preferences.isAutoBackupEnabled) {
```

**M-A10**, `$BW`, old:
```kotlin
        if ((backupType == BackupType.INCOMING || backupType == BackupType.REGULAR) && !preferences.isAutoBackupEnabled) {
```
new:
```kotlin
        if (!preferences.isAutoBackupEnabled) {
```

**M-A11**, `$BW`, old:
```kotlin
            Log.i(TAG, "BackupWorker: skipped, auto backup is off (type=$backupType)")
            return Result.success()
```
new:
```kotlin
            Log.i(TAG, "BackupWorker: skipped, auto backup is off (type=$backupType)")
            return Result.retry()
```

**M-A12**, `$BW`, old:
```kotlin
        if ((backupType == BackupType.INCOMING || backupType == BackupType.REGULAR) && !preferences.isAutoBackupEnabled) {
```
new:
```kotlin
        if (backupType == BackupType.INCOMING || backupType == BackupType.REGULAR) {
```

**M-A13**, `$WMS`, old:
```kotlin
        val waiting = infos.filter { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.BLOCKED }
```
new:
```kotlin
        val waiting = infos.filter { it.state == WorkInfo.State.ENQUEUED }
```

**M-A14**, `$WMS`, old:
```kotlin
        waiting.forEach { workManager.cancelWorkById(it.id) }
```
new:
```kotlin
        if (waiting.isNotEmpty()) workManager.cancelUniqueWork(name)
```

**M-A15**, `$WMS`, old:
```kotlin
            Log.w(TAG, "WorkManagerScheduler: auto backup is off, $name: state not readable " +
                    "(${failure.javaClass.simpleName}); nothing cancelled, a later start ends at once")
            return
```
new:
```kotlin
            return
```

**M-A16**, `$BW`, old:
```kotlin
        val runAttempt = runAttemptCount
```
new:
```kotlin
        val runAttempt = runAttemptCount
        if (runAttempt >= 4) return retryOrGiveUp(TAG, "BackupWorker")
```

**M-A17**, `$BW`, old:
```kotlin
        if (!backupType.isBackground()) {
            setForegroundOrContinue(createBackupForegroundInfo(), TAG, "BackupWorker")
        }
```
new:
```kotlin
        setForegroundOrContinue(createBackupForegroundInfo(), TAG, "BackupWorker")
```

**M-A18**, `$BW`, old:
```kotlin
        val runAttempt = runAttemptCount
```
new:
```kotlin
        val runAttempt = runAttemptCount
        if (backupType.isBackground() && runAttempt >= 4) return retryOrGiveUp(TAG, "BackupWorker")
```

**M-A19**, `$BW`, old:
```kotlin
        if ((backupType == BackupType.INCOMING || backupType == BackupType.REGULAR) && !preferences.isAutoBackupEnabled) {
```
new:
```kotlin
        if ((backupType == BackupType.INCOMING || backupType == BackupType.REGULAR) && !preferences.isAutoBackupEnabled && runAttemptCount < 4) {
```

**M-A20**, `$APP`, old:
```java
            if (preferences.getIncomingTimeoutSecs() > 0) {
```
new:
```java
            if (preferences.getIncomingTimeoutSecs() >= 0) {
```

**M-A21**, `$WMS`, old:
```kotlin
        return registerRegular("scheduleBootup", BOOT_BACKUP_DELAY_SECS)
```
new:
```kotlin
        cancelAll()
        return registerRegular("scheduleBootup", BOOT_BACKUP_DELAY_SECS)
```

**M-A22**, `$WMS`, old:
```kotlin
        if (secretStore.isEncryptionDegraded()) {
            Log.w(TAG, "WorkManagerScheduler.scheduleBootup: blocked — encryption degraded, credentials in plaintext")
            return null
        }
        if (!preferences.isAutoBackupEnabled) {
            Log.d(TAG, "WorkManagerScheduler.scheduleBootup: autoBackup disabled, cancelling all")
            cancelAll()
            return null
        }
```
new: nothing

**M-A23**, `$WMS`, old:
```kotlin
        private val PERIODIC_MIN_INTERVAL_SECS = TimeUnit.MINUTES.toSeconds(15)
```
new:
```kotlin
        private val PERIODIC_MIN_INTERVAL_SECS = TimeUnit.MINUTES.toSeconds(60)
```

**M-A24**, `$WMS`, old:
```kotlin
        if (!preferences.isAutoBackupEnabled || timeoutSecs <= 0) {
```
new:
```kotlin
        if (!preferences.isAutoBackupEnabled || timeoutSecs <= 0 || preferences.regularTimeoutSecs <= 0) {
```

**M-A25**, `$WMS`, old:
```kotlin
        return registerRegular("scheduleRegular", 0L)
```
new:
```kotlin
        return registerRegular("scheduleRegular", BOOT_BACKUP_DELAY_SECS)
```

**M-A26**, `$WMS`, old:
```kotlin
                ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
                request
```
new:
```kotlin
                ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
                PeriodicWorkRequest.Builder(BackupWorker::class.java, regularSecs.toLong(), TimeUnit.SECONDS)
                    .setConstraints(networkConstraints(BackupType.REGULAR)).addTag(BackupType.REGULAR.name).build()
```

**M-A27**, `$WMS`, old:
```kotlin
        result.addListener({ onRegularUpdateResult(caller, result, request) }, Executor { it.run() })
```
new:
```kotlin
        failureOf(result)
        result.addListener({ onRegularUpdateResult(caller, result, request) }, Executor { it.run() })
```

**M-A28**, `$WMS`, old:
```kotlin
        retry.addListener({ logFailedReRegistration(caller, retry) }, Executor { it.run() })
```
new:
```kotlin
        failureOf(retry)
        retry.addListener({ logFailedReRegistration(caller, retry) }, Executor { it.run() })
```

**M-A29**, `$WMS`, old:
```kotlin
            entries.addListener({ cancelWaitingEntries(workManager, name, entries) }, Executor { it.run() })
```
new:
```kotlin
            failureOf(entries)
            entries.addListener({ cancelWaitingEntries(workManager, name, entries) }, Executor { it.run() })
```

**M-A30**, `$WMS`, old:
```kotlin
        waiting.forEach { workManager.cancelWorkById(it.id) }
```
new:
```kotlin
        waiting.forEach { workManager.cancelWorkById(it.id).result.get() }
```

**M-A31**, `$WMS`, old:
```kotlin
        val waiting = infos.filter { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.BLOCKED }
```
new:
```kotlin
        val waiting = infos.filter { it.state == WorkInfo.State.RUNNING }
```

**A repeat after a lock-file failure** (D12): `inj M-A5 M-A5-r2`; for another run `tests I1-red-r2 $FOUR`, `cases RED $E/I1-red-r2.txt`, and so on.

**Earlier stories' injections**

| Injection | Decision |
|-----------|----------|
| U-081 M-R13 and M-R1 (both anchor on `val runAttempt = runAttemptCount`, the line below E-8) | M-R13 **re-run** as M-A16. M-R1 is not: same line, and its failing set is part of M-R13's |
| U-075 M-F4 (the foreground condition, the lines above E-8; its two tests get the new `setUp`) | **Re-run** as M-A17: it shows that E-10 has not weakened them |
| U-075 M-F1a, M-F5 (the request itself) | Not re-run: line unchanged, tests are user-started runs, which the rule does not touch |
| U-076 M-1 to M-9 (the scheduler) | Not re-run: none anchors in a line this story changes (I5 step 4), and the registration path they break is unchanged. M-A21 to M-A28 are new faults of that path, not repeats |
| U-081 M-R3, M-R4, M-R10, M-C1, M-1b; U-070 M-L11, M-L20, M-L22 | Cannot be affected: other lines of `$BW`, reached only after the rule, by tests that run as `MANUAL` or `SKIP` |

## 5. Tests

### 5.1 The 46 new tests

| Id | Test | Criterion | At the start commit |
|----|------|-----------|---------------------|
| S1 | `switchOff_waitingIncoming_inItsDelay_cancelled` | AC-1 (a) | red: still `ENQUEUED` |
| S2 | `switchOff_waitingIncoming_afterRetry_cancelled` | AC-1 (b) | red: still `ENQUEUED` |
| S3 | `switchOff_regularAndContentTrigger_cancelled` (first a call with nothing enqueued) | AC-2 | guard |
| S4 | `switchOff_oneTimeRegularOfAnEarlierBuild_cancelled` | AC-2 | guard |
| S5 | `switchOff_runningRegular_finishes` | AC-3, P-1 | red: `CANCELLED`, worker stopped |
| S6 | `switchOff_runningIncoming_finishes` | AC-3, P-1 | guard |
| S7 | `switchOff_blockedIncoming_cancelled_theRunningOneFinishes` | Terms ("Waiting"), AC-4 (by id) | red: still `BLOCKED` |
| S8 | `switchOff_thenOnAgain_oneRegistrationEach` | AC-4 | guard |
| S9 | `switchOff_waitingBroadcastBackup_untouched` | AC-6 | guard |
| S10 | `switchOff_waitingManualSkipRestore_untouched` | AC-6 | guard |
| S11 | `switchOff_stateUnreadable_warnsAndCancelsNothingByState` | 2.1 | red: no warning |
| R1, R2 | `autoBackupOff_startingIncoming_endsAtOnce`, `…startingRegular…` | AC-8 | red: the run backs up |
| R3, R4 | `switchedOffDuringFailingIncoming_retries_nextStartEndsAtOnce`, `…Regular…` | AC-9 | red: the next start backs up |
| R5, R6 | `switchedOffDuringIncoming_theRunFinishes`, `…Regular…` | AC-9, last sentence | guard |
| R7 | `autoBackupOff_startingBroadcastBackup_backsUp` | AC-10 | guard |
| R8, R9, R10 | `…startingManualBackup_backsUp`, `…startingRunWithoutTypeTag_backsUp`, `…startingSkip_setsTheWatermark` | AC-10 | guard |
| R11, R12 | `autoBackupOn_startingIncoming_backsUp`, `…startingRegular…` | AC-10 | guard |
| A1 | `settingsEvent_autoBackupOff_cancelsOnlyWhatWaits` | AC-7 (a), P-2 | red: `cancelAll` |
| A2 | `settingsEvent_autoBackupOn_cancelsAllAndSchedulesAgain` | AC-7 (b), P-2 | guard |
| | **Amendment A2** | | |
| S12 | `switchOff_stateStillOpen_callerDoesNotWait` | AC-5 | red: `cancelAll()` cancels `REGULAR` by name while the state is open |
| R13, R14 | `autoBackupOff_incomingAtHighAttempts_endsAtOnce`, `…regular…` (attempts 4 and 10) | AC-8; U-081 F-1 | red: the run backs up |
| R15, R16 | `autoBackupOn_incomingAtHighAttempts_backsUp`, `…regular…` (attempts 4 and 10) | AC-10; U-081 F-1, Q-1 | guard |
| R17 | `autoBackupOff_manualAtHighAttempts_backsUp` (4 and 10) | AC-10; U-081 F-1 | guard |
| R18 | `autoBackupOn_manualAtAnyAttempt_backsUp` (0, 4 and 10) | AC-10; U-081 F-1 | guard |
| A3 | `settingsEvent_autoBackupOn_incomingDelayZero_noContentTrigger` | AC-7 (b); U-077 F-3 | guard |
| A4 | `settingsEvent_autoBackupOn_regularNever_isLeftToTheScheduler` | AC-7 (b); U-077 F-3 | guard |
| G1 | `boot_whileRegularIsRunning_leavesItRunning` | ruling 169, point 1 | guard |
| G2, G3 | `regular_nothingRegistered_firstRunHasNoDelay`, `regular_overOneTimeSeed_firstRunHasNoDelay` | ruling 169, point 2 | guard |
| G4, G5, G6 | `boot_overOneTimeSeed_enqueued_firstRunAfter60s`, `…_cancelled_…`, `…_succeeded_…` (all through the fallback) | ruling 169, point 2 | guard |
| G7 | `boot_updateStillOpen_callerDoesNotWait` | ruling 169, point 2 | guard |
| G8 | `fallback_enqueueStillOpen_callerDoesNotWait` | ruling 169, point 2 | guard |

| | **Amendment A3** | | |
| S13 | `switchOff_encryptionDegraded_waitingIncoming_cancelled` | AC-1; Rule 4b | red: still `ENQUEUED` |
| R19 | `autoBackupOff_broadcastAtHighAttempts_backsUp` (4 and 10) | AC-10; U-081 F-1 | guard |
| R20 | `autoBackupOff_skipAtHighAttempts_setsTheWatermark` (4 and 10) | AC-10; U-081 F-1 | guard |
| G9 | `boot_beforeTheFirstRun_keepsTheEntry_firstRunAfter60s` | Rule 4; E-11, first new sentence | guard |

| | **Amendment A4 (step I6; not in the fallback)** | | |
| O1 | `startBetweenTheReadingAndTheCancel_isStopped` | 2.2; the contract's known limit (1) | written after the change; it calls the new operation, so it does not compile at the start commit |
| O2 | `startBeforeTheReading_isLeft_andFinishes` | AC-3; 2.2 | the same |
| O3 | `cancelBeforeTheStart_theWorkerNeverRuns` | AC-1; 2.2 | the same |

14 red, 32 guards; O1 to O3 are seen failing under M-A31 only.

**The start rule by type, setting and attempt number:**

| Type | Off, attempt 0 | Off, 4 and 10 | On, attempt 0 | On, 4 and 10 |
|------|----------------|---------------|---------------|--------------|
| `INCOMING` | R1: ends at once | R13: ends at once | R11: backs up | R15: backs up |
| `REGULAR` | R2: ends at once | R14: ends at once | R12: backs up | R16: backs up |
| `MANUAL` | R8: backs up | R17: backs up | R18: backs up | R18: backs up |
| `BROADCAST_INTENT` | R7: backs up | R19: backs up | not tested: the rule never reads its type | the same |
| `SKIP` | R10: sets the watermark | R20: sets the watermark | the same | the same |

**The conditions of `App.rescheduleJobs()`** (`App.java:371-383` at `addddad1`): there are two, auto backup on, and inside it the incoming delay above 0. A1 and A2 take both sides of the first, and of the second the values 60
and -1. Missing were the boundary 0 (A3) and proof that the regular schedule is no condition here (A4). `cancelAll()` before the first condition is what E-1 moves; A1 and A2 watch it.

**What "exactly one line" counts (AC-8).** R1 to R4, R13 and R14 count the lines with the app's tag that begin with `BackupWorker`, at every level. `App` writes lines with the same tag from a background thread in every
test (the credential migration), at any moment; they are not the run's. A `starting backup` line begins with `BackupWorker` and would be counted.

### 5.2 How tests of an operation that does not exist yet can run red

- **Scheduler tests:** one private function, `switchOff()`, holds the call. As written (N-1) it calls `cancelAll()`, today's path; E-9 replaces that one line.
- **`App` tests:** the calls on the mock are compared as method *names*, so the file compiles before the operation exists. No edit.
- **Worker tests, and the registration tests of N-4:** they use only what exists.

### 5.3 Counts and Gradle runs

The end count is `C0 + 46` and `T0 + 46`: 928 + 46 = **974**, 2 skipped; none is deleted; the changed set-up adds no test. **35 Gradle runs:** two gates (I0, I5), three test runs (red, without the set-up line, green), 30 injections; 4 in the first session, 31 in the second.

**With step I6:**

| | Tests of this story | End count | Injections | Gradle runs |
|---|---|---|---|---|
| After I5 (done) | 46 in four files | 974 | 30 | 35 |
| Outcome A, probe kept | 49 in five files | `C0 + 49` = **977** | 31 | **38** |
| Outcome B, fallback | 46 in four files | **974** | 30 (31 if the probe failed after M-A31) | **36** (37 or 38 if it failed later) |

2 skipped in every row.
Lock-file repeats come on top. `./gradlew --status` is not counted.

## 6. Criterion-to-Step Map

| Criterion | Met by |
|-----------|--------|
| AC-1, AC-2, AC-3, AC-6 | S1 to S7, S9, S10, S13: I1, I2; M-A1 to M-A5, M-A13 |
| AC-4 | S7 with M-A14 (by id); S8; the reading at I5 step 5 |
| AC-5 | The reading at I5 step 5; S12 with M-A29 and M-A30 |
| AC-7 | A1 to A4; M-A6, M-A7, M-A20 |
| AC-8, AC-9, AC-10 | R1 to R20; M-A8 to M-A12, M-A16, M-A18, M-A19 |
| Ruling 169, point 1 (a criterion since 2026-12-23) | G1; M-A21; 2.5 |
| Code review B-1 (the unverified runtime claim) | I6: O1 to O3 with M-A31, or D16 and the rewritten claim |
| Ruling 169, points 2 to 4 | G2 to G8, M-A25 to M-A28; 2.2 (Q3, Q6) and SC-8; M-A21 to M-A24 |
| U-081 F-1 and Q-1; U-077 F-3; U-076 R-10 | R13 to R20, M-A18, M-A19; A3, A4, M-A20; E-11 with G9 |
| AC-11 | 1.2; I2 steps 3 to 5; the I5 gate; M-A17 |
| AC-12 | I1; the labels in the implementation log |
| AC-13 | I3, I4, `mutation-log.md` |
| AC-14 | I2 step 2; I5 step 3; section 9 on the committed range |
| AC-15, AC-16 | I0 steps 2 and 3; I5 steps 2 and 3; section 9 |
| AC-17 | Section 9a, orchestrator |
| IC-1, IC-2 | I5 steps 3 and 5; `:app:assembleDebug` |
| IC-3 | 8.1, 8.2 |
| P-1, P-2 | 2.5; I1 |
| P-3, P-4, P-5 | 2.3; 1.2; E-3 |

## 7. Decision Table

| Row | Observation | What the developer does |
|-----|-------------|-------------------------|
| D1 | A story of I0 is not `done`; HEAD is not a descendant of `6df7393f`; the contract is not `approved`, or Rule 4b or K-4 is missing; an uncommitted change under the checked paths; a new name already exists | Stop and report. Never stash or restore someone else's change |
| D2 | `text start` reports any `BAD` line: a blob, a missing file or a relied-on text | Stop with the tool's output. The planner writes a re-anchoring amendment with new blobs; the developer adapts nothing |
| D3 | A daemon is `BUSY` | Start nothing, report. An `IDLE` daemon is not a build in progress |
| D4 | The tool's blob, a written file's blob or a check of I1 step 1 or I2 differs | Correct the tool until it equals this plan and repeat. If the plan's text is the cause: stop and report |
| D5 | A gate fails; failures above 0; a count other than `T0 + 46`; more skipped tests; a production file with more missed lines than at I0 that 5.1 does not explain | Except in row D12: stop and report. No floor is lowered |
| D6 | The red run does not match | Except in row D12: stop and report; add no seam. **P-1 not met:** S5 or S6 fails at a line "precondition: the held …". **P-2 not met:** A2 fails, or A1 shows an empty list. **A new test of Amendments A2 and A3 (S12, S13, R13 to R20, A3, A4, G1 to G9) that does not behave as labelled**, a guard that fails above all: it can be a wrong reading of the library or a real fault of the shipped code; report the test, its message and which of the points in 2.5 it touches. In every case a stop for a ruling: no test, label, wait or expectation is adjusted |
| D7 | The run without the set-up line or the green run does not match; another existing test fails | Except in row D12: stop and report before editing it (AC-11). Never change an assertion |
| D8 | `clean` does not print `clean=yes`, or a final check differs | Restore by the recovery note; a gate that ran on that tree is void; stop and report |
| D9 | A log without `exit=`; a killed process; a missing tool | Inside an injection first `back <file>`. Then stop and report. No rerun on a guess |
| D10 | An injection ends `not conclusive`, or it does not compile | It is already restored. Stop and report with the output, except in row D12 |
| D10a | An injection ends `survived` | It is already restored. A finding about the tests, not a disturbance: no repeat, no change to a test. Stop and report the injection and the tests that passed; the planner amends |
| D11 | Gradle downloads a dependency | Not a stop if verification accepts it. A verification failure is always a stop (ruling 81). **`refusal=YES`** (HTTP 429, "Too Many Requests", "Could not GET", "rate limit"; rulings 136 and 138): the session ends at once. No second run, no other mirror, order, download or proxy, and never `--refresh-dependencies` or `--write-verification-metadata`. Inside an injection `inj` has already restored the file; report the matched lines. A bare `403` in a stack-trace line is no refusal |
| D12 | A class fails before its first test with "Couldn't create lock file" (rulings 118 and 122) | Repeat the run **once**, as its own run and entry (`-r2`). A second time on the same run: stop. No setting is changed. In the final gate every class must run |
| D13 | The hygiene scan finds a line | Write the file again through `sanitize.py`; scan again |
| D14 | A code or build commit after `START` | Stop and report |
| D15 | The front matter of the story file, this story's row in the sprint plan or `sdlc/.skill-context.json` changes during the session | The framework's hooks did it. Leave it, do not stage it, go on; name it in the log |
| D16 | I6: the probe's run, M-A31 or the gate does not give the expected result for `AutoBackupOffOrderTest` (a compile or set-up error, a "placement" assertion, a missing failure under M-A31) | **Outcome B at once:** no correction, no second run (except D12; D9 and D11 as always). **One exception, no fallback:** O1, O2 or O3 fails in I6-probe or in the gate at an assertion whose label does not begin with "placement", "precondition", "the held worker" or "a task is left": the order claim itself may be wrong. Leave the file, `clean`, stop and report |

## 8. Contracts, Risks, Scope Concerns

### 8.1 Contract CNTR-MODERNIZATION-004, version 5 (approved; read, not edited)

| Sentence of the contract | The code after this story |
|--------------------------|---------------------------|
| Rule 4b: waiting `INCOMING` and `REGULAR` "MUST be cancelled, and the content trigger MUST be cancelled" | The operation; S1 to S4, S7 |
| Rule 4b: "an automatic backup that is running MUST NOT be stopped by the switch" | Read as `RUNNING`: left; S5 to S7; 2.2 |
| Rule 4b: a run that starts while off "MUST end at once with `Result.success()`, without reading messages or connecting" | E-8; R1 to R4 |
| Rule 4b: `BROADCAST_INTENT`, `MANUAL`, `SKIP` and restore work are not affected | Never named; S9, S10, R7 to R10 |
| Rule 4b: "The operation is then `cancelWaitingAutomatic()`" | A1; the contract's name is kept |
| "`cancelWaitingAutomatic()` cancels `CONTENT_TRIGGER` by name and each waiting … entry by its id" | E-7; S7 with M-A14 |
| Rule 1: no scheduler type in the port | No parameter, `void` |
| Rule 4: `scheduleBootup` with auto backup off calls `cancelAll()` | Unchanged; T30 with M-A22 |
| Rule 4: it "MUST NOT cancel or reset a registered or running regular backup" | Unchanged; now tested for a running one: G1 with M-A21 |
| Rule 4: the first run of a registration that has not run yet; the fallback after a storage or scheduling error | Unchanged; the port's javadoc now says both (E-11) |
| Rule 4a: under "Never", `scheduleRegular()` "MUST register no regular backup" | **Not met in one window, before and after this story:** the repair of story U-076 can register the backup at the old interval (2.2, Q6; SC-8; BUG-043). The contract gets a known-limit sentence at the close (8.2, X-10) |
| INV-3: "The cap never refuses a start" | R15 to R20 with M-A16, M-A18 |
| Notes: the javadoc names eleven operations and v5 | E-3 |

**Standards.** No requirement has `type: standard`. The validation row of DES-MODERNIZATION-005 asks for exactly the tests of 5.1. REQ-MODERNIZATION-005 and REQ-MODERNIZATION-020 (no message is lost) are kept:
a cancelled or skipped backup writes no watermark. No change of this story conflicts with an approved artifact; the one gap found, against Rule 4a, is in committed code and stays by ruling 171.

### 8.2 When each close-out edit of CR-018 may be applied (orchestrator)

All four wait for this story to be `done` after its reviews and QA. **State at `addddad1` (A2):** X-1, X-2, X-9 and X-4 are applied; K-4 is the only item left in the list "Code not yet at v5", so X-5b follows at once here. Checked by script on the contract as it is now: the old texts of
X-5a (the restated one of CR-018's Amendment 1), X-7 and X-8 stand exactly once each; X-5b's stands once after X-5a. Two changelog sentences would then still point to the removed list; X-12 and X-13 below correct them. `END` is its last commit. Run `git diff` for AC-14 (section 9) **first**: these edits change a file under `sdlc/artifacts/design`.

| Edit | Condition | Result of its check below |
|------|-----------|---------------------------|
| X-5a (deletes K-4; the restated text of Amendment 1) | The operation exists and is used for the switch-off, and the worker reads the setting | four lines: `App.java` (the call), two in `BackupScheduler.java` (a `{@link}` and the declaration), `WorkManagerScheduler.kt`; then `BackupWorker.kt:1` |
| X-7 (caller note) | `App` calls exactly the four operations the new text lists | `cancelAll`, `cancelWaitingAutomatic`, `scheduleContentTrigger`, `scheduleRegular` |
| X-8 (port javadoc note) | The javadoc says v5 and eleven, and the port has eleven operations besides `observe` | 1, then 11 |
| X-5b (the list's first line) | After X-5a no item is left (U-076, U-077 and U-081 are closed) | 0 in the edited contract (1 before X-5a). Above 0 after X-5a: stop, something else was added |

Block 4.0 first, `END` typed out:
```bash
echo "X-5a"; git grep -n "cancelWaitingAutomatic()" $END -- app/src/main; git grep -c "skipped, auto backup is off" $END -- app/src/main
echo "X-7"; git show $END:$APP | grep -oE 'scheduler\.[a-zA-Z]+\(' | sort -u
echo "X-8"; git show $END:$BS | grep -c "CNTR-MODERNIZATION-004 v5</strong> — all eleven operations"; git show $END:$BS | grep -cE '^    (void|ScheduledJob) [a-zA-Z]+\('
echo "X-5b, after X-5a"; grep -cE '^> - \*\*K-[0-9]' $CN
```

**After X-5a, X-7, X-8 and X-5b, in this order: four further edits of the contract, under a dated addition to CR-018** (Amendment A3; ruling 171; contract verification R-1 and R-3). They are not among CR-018's 18 close-out edits, so the
addition to the record names them first, with these texts; the ids X-10 to X-13 are free there. The contract stays `approved` at version 5, and **no new item goes into the list of open code:** an item K-5 would keep the list alive, stop X-5b and stop story U-073.

**X-10** (Rule 4a: the known limit). Old:
~~~text
The encryption-degraded check comes first and changes nothing (U-054). (v4, CR-017; the legacy rule, `BackupJobs.java:132`.
~~~
New:
~~~text
The encryption-degraded check comes first and changes nothing (U-054). Known limit: when an `UPDATE` has failed, the gates are read again before the `CANCEL_AND_REENQUEUE` fallback. If the schedule is set to "Never" between that reading and the fallback's enqueue, the regular backup is registered at the old interval; the next restart, app update or settings event cancels it (BUG-043). (v4, CR-017; the legacy rule, `BackupJobs.java:132`.
~~~
**X-11** (Rule 4b, the end of known limit (2)). Old:
~~~text
each later start ends at once, until the next settings event or app update cancels it. (3) Disconnecting
~~~
New:
~~~text
each later start ends at once, until the next settings event or app update cancels it. The same holds for an entry that is enqueued just after the switch by a call that had still read "on". (3) Disconnecting
~~~
**X-12** (changelog v5, item 9). Old:
~~~text
9. Story U-081 brings the code to item 3 and story U-083 to item 2; an open one is listed under "Code not yet at v5".
~~~
New:
~~~text
9. Story U-081 brought the code to item 3 and story U-083 to item 2; both are done.
~~~
**X-13** (changelog v4, item 7). Old:
~~~text
; until then see "Code not yet at v4".
~~~
New:
~~~text
; both are done (stories U-076 and U-077).
~~~
Each old text is a part of a longer line; take it without a line break. Simulated on a scratch copy in this order after X-5b: each old text occurs once before its edit and not after it, each new text once; "Code not yet at" then occurs nowhere in the contract.

The operation keeps the contract's name, so no name has to be corrected.

### 8.3 Risks

| # | Risk | Likelihood / impact | Mitigation |
|---|------|---------------------|------------|
| R1 | A start text differs from the predicted one | Very low / low: all met at `addddad1` | I0; D2 |
| R2 | The new code does not compile in Gradle | Very low / low | Compiled for A2 with the build's compiler and library versions (S22); I1, I2; D10 |
| R3 | A running entry cannot be held, or the event does not reach `App` in a test | Low / medium | I1; D6 |
| R4 | A failing set is wrong | Low / low | Derived twice; D10 |
| R5 | A leftover `REGULAR` registration starts and ends for as long as auto backup is off | Low / low | Accepted (ruling 119); one log line per period, at most 48 a day (2.3) |
| R6 | A new automatic type is added later and not to the two lists (operation, rule) | Low / medium | The contract's Rule 4b names the types; both places cite it |
| R7 | An injection stays in the tree | Low / high | `inj` restores before it judges; `clean`; final blobs |
| R8 | On a phone the event is handled before the setting is stored (L7 wrong) | Very low / medium | Then `App` would see "on" and register again; device step 5 would show it |
| R9 | Another test's leftover coroutine or a background log line disturbs a new test | Low / low | A fresh repository and mock per test; assertions match exact texts |
| R10 | Off and on again within milliseconds stops an `INCOMING` run that has just started (2.2, Q4) | Very low / low | Accepted; nothing confirmed is lost, and the next backup takes the rest |
| R11 | (A2) A guard of A2 fails on the unchanged code: a library fact read wrongly, or a fault of U-076's code (G1 above all) | Low / medium | 2.5; the red run; D6 |
| R12 | (A2) A ten-second limit in `CallerThread` or a held-run test runs out on a very slow machine and fails a sound test | Very low / low | The calls take milliseconds; D6, D10 |
| R13 | (A2) The repair's race under "Never" registers a backup the owner has switched off (2.2, Q6) | Very low / medium | Stated; SC-8 |
| R14 | (A4) The probe does not behave on Robolectric as read, or needs a second try | Low / low: evidence only | One run as written; D16 |

### 8.4 Scope concerns for the orchestrator (all accepted: SC-1 to SC-7 by ruling 137, SC-8 to SC-11 by ruling 171)

| # | Concern | Recommendation |
|---|---------|----------------|
| SC-1 | **E-6** corrects three KDoc lines on the retry cap, handed over by U-081 (ruling 129). The story's criteria do not mention it | Accept; AC-14 forbids changes of bodies, not of comments |
| SC-2 | Three new test files instead of the two the story names: the scheduler tests need mocks, the worker tests real preferences | Accept; the names were working names (A2 adds a fourth: SC-10) |
| SC-3 | **Off and on again during a running regular backup still stops it**, because switching on is a settings event and calls `cancelAll()`. The story puts that out of scope | Leave it: a known limit (8.5). *Observation for a later story, not work of this one:* U-076's `UPDATE` does not stop a running regular backup, so `App` could leave out `cancelAll()` when auto backup is on, and cancel only the content trigger when the incoming schedule is "Never". That changes AC-7 (b) |
| SC-4 | Five injections more than the story's twelve (three new, two re-runs), so 22 Gradle runs instead of about 17 | Accept |
| SC-5 | P-1's throw-away probe is replaced by the red run, which asserts the same two facts | Accept; nothing has to be deleted later |
| SC-6 | The story's frontmatter has `integration_contracts: []`, and its reference section cites version 4 | Add CNTR-MODERNIZATION-004 |
| SC-7 | The contract's known limit (1) sounds as if work could be lost. By 2.2 such a run would have ended at once, except in case Q4, where the next backup takes the rest | No edit needed; a later record may add the half-sentence |
| SC-8 | **SR-2 stays open for "Never"** (2.2, Q6), and in the "off" case the late registration stays although no backup runs (Q3). Closing both needs a change of `onRegularUpdateResult`'s path, which AC-14 forbids here | Accept and hand over to the next story that may edit that path (BUG-043's fix is the natural one: it already covers a registration that does not match the settings). The change: in the listener on the repair's own result, read the three gates again and, if one is closed, cancel the entry by the request's id. A switch made before that reading is seen by it; one made after it posts its cancels behind the finished enqueue. Tests: the gate closed at the third reading. **Accepted (ruling 171):** the orchestrator writes it into BUG-043 as an item with an acceptance criterion; the window breaks Rule 4a, so the contract names it at this story's close (8.2, X-10, X-11), and BUG-043's fix takes the sentence out again |
| SC-9 | A ninth production edit, **E-11**: javadoc only, in a file and beside texts the story already edits (U-076 R-10) | Accept |
| SC-10 | **Twelve more injections and one more test file: 34 Gradle runs instead of 22** (with M-A30 of Amendment A3: thirteen, 35), about a quarter of an hour more by U-081's pace (about a minute a run). Three of the runs exist only for U-076's guards | Accept. If runs are to be saved: M-A23 and M-A24 first (guards T24 to T26), then the counts 30, 35, `ORDER` and `detected=` change with them, by the planner |
| SC-11 | Not taken over: U-076's SR-6 (the fallback's warning prints the library's exception text), offered to this story as optional. It is a line inside the registration path that AC-14 protects | Leave it for the story of SC-8 |

### 8.5 Not in this story

**Known limit, told to the product owner (ruling 137, SC-3).** Switching auto backup off and on again while a regular backup is running still stops that backup; a new one starts as soon as the network allows and continues where
it stopped. The same happens when any other automatic-backup setting is changed during a regular backup, as today.

BUG-033: disconnecting the account stores "off" without the event. Its registrations stay, and with E-8 each start ends at once. Not fixed here.

**Code review W-2, the step from the switch to the settings event: no test in this story (Amendment A4); it goes to story U-086, which works on the same screen.** It looks feasible. `MainSettings.onResume()` puts the listener on `enable_auto_sync`; `SMSBackupPreferenceFragment` posts the event with a handler. A test would add the real `MainSettings` to a
themed host activity (`EnrollmentDialogThemeTest` has one), call the preference's public `performClick()`, idle the main looper and expect the stored value false and `cancelWaitingAutomatic` on a mock scheduler; its injection is another key in `addPreferenceListener`. Reasons against it here: the wiring is unchanged code; no test of this app
has yet brought a settings fragment to its resumed state (the preference tree with the app's own status row, its bindings and its collectors), so the first run is an experiment of its own; and beside the probe it would give this step four outcomes instead of two. Until then the device check covers the step (9a, step 5: `event` at least 1 and the
operation's two lines), so AC-17 must not be closed as "not run" for step 5 without telling the owner that this wiring is unproved.

## 9. Files, Session, Hand-over

**For the orchestrator's commit** (the developer commits nothing): the nine files under `app/` of section 3 (five changed, four new), **in outcome A of I6 ten (five new, `$ORT` with them)**; `$W/implementation-log.md`; `$E/tools/u083_tool.py`;
`$E/I0-{start,gate,junit-totals,jacoco-packages,classes}.txt`; `$E/I1-red.txt`; `$E/I2-{noset,text-end,green}.txt`; `$E/mutation-log.md`; `$M/*.txt` (30, plus one per repeat);
`$E/I5-{gate,junit-totals,jacoco-packages,classes,final-checks}.txt`; outcome A: `$E/I6-{probe,gate,junit-totals,jacoco-packages,classes,final-checks}.txt` and `$M/M-A31.txt`; outcome B: `$E/I6-{probe-failed,fallback}.txt` and whatever `I6-` file or `$M/M-A31.txt` was written before. Not in it: `sdlc/.skill-context.json`, and what the framework's hooks write into the story's front matter and the sprint plan, unless the orchestrator wants it.

**After the commit, before any close-out edit** (`START`, `END` = the commits; block 4.0 first):
```bash
git diff --name-only $START $END -- app/src/main        # the four production files
git diff --name-status $START $END -- app/src/test      # M BackupWorkerForegroundTest.kt and five A; in the fallback of I6 four A
git diff --name-only $START $END -- build.gradle app/build.gradle k9mail-vendored settings.gradle gradle sdlc/artifacts/design sdlc/artifacts/requirements; echo "ac14-end"   # nothing before ac14-end
git grep -h "@Test" $END -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"      # C0 + 49 = 977; in the fallback of I6 C0 + 46 = 974
```

**A third developer session** (Amendment A4) does step I6 alone: 1 to 3 Gradle runs. If it has to stop, it stops with `clean=yes`, never between `APPLYING` and `restored`, and writes the finished step of I6 into "Hand-over"; `text end` then says by `probe=yes` or `probe=no` which state the tree is in.

**Two developer sessions** (Amendment A3; done): the first I0 to I3 (4 Gradle runs; it ends with the change in place, the green run recorded and the pristine copies taken), the second I4 and I5 (31 runs). Both use the same `WORK` folder, the one the orchestrator's brief names.

*When the first session stops.* **After I3: the default hand-over point.** It goes on into I4 only if all three hold when `clean=yes` of I3 is printed: (a) every step ended as expected at the first attempt (no row of section 7 fired, no `-r2`); (b) at most 60 minutes have passed since the time in the first line of `$E/I0-start.txt`;
(c) nothing of its own work is known to it only from a summary (its context was not shortened). Once in I4 it stops after the injection during which (c) ceases to hold, or 150 minutes after that first line, whichever comes first. A session that has to stop earlier (a stop row, or (c) fails) stops at the next safe point: after I0, I1, I2 or I3, or after a finished
injection (its `restored … clean=yes` line is written). Never while Gradle runs, never between `APPLYING` and `restored`.

*What the stopping session has written* into `$W/implementation-log.md`, section "Hand-over": the last finished step; `START`, `C0`, `T0`, `S0`; the outcomes of P-1 and P-2 (known since I1); the next step; and any `-r2` or row that fired.

*What the next session runs first,* after block 4.0 and `START=$(cat "$WORK/start.txt")` (equal to the log's): `git log --oneline $START..HEAD -- app k9mail-vendored build.gradle settings.gradle gradle` prints nothing (D14); then, by the last finished step:

| Stopped after | Command | Expected | Next step |
|---------------|---------|----------|-----------|
| I0 | `$U83 text start` | `RESULT text start mismatches=0` | I1 |
| I1 | `$U83 text red` | `RESULT text red mismatches=0` | I2 |
| I2 | `$U83 text end` | `RESULT text end mismatches=0` | I3 |
| I3, or an injection | `clean`; `tail -n 1 $ML`; `nxt` | `clean=yes`; after I3 the header's last line, otherwise `- restored: … clean=yes`; `next=<id>` | `inj <id>`, and so on in the order of table 4.8; at `next=none` I5 |

Another result: D8; nothing is repaired by hand. If the folder is lost: `START` is in the log and in `$E/I0-start.txt`; make the folder, `$L` and `apk` again, `$U83 text end` must pass (`back` by the recovery note if not), then repeat I3 (its commands, not the header of `$ML`).

**Hand-over.** U-082: no file shared. U-084: `BackupWorker.kt` starts from the end blob of section 3. U-073: see the list below; the 46 tests, and in outcome A the 49, carry Rule 4b, and the part of Rule 4 on a running backup, across WorkManager 2.12.0; they depend on the synchronous task executor of the test helper, on the single worker thread as completion barrier (U-076's R-5), on `setDelegate`, on `WorkInfo`'s public constructor
and on L2 to L5 and L15 to L17, which its plan re-reads. BUG-043 or the next story in the registration path: SC-8 and SC-11. The next contract change (contract verification R-4): a call of the port does not wait for WorkManager; if the state of the entries cannot be read, nothing is cancelled by state. The next edit of the port
(R-5): the javadoc of `scheduleRegular()` gets the condition on the fallback that E-11 gives `scheduleBootup()`.

**For U-073, in full** (code review W-3; its hand-over item 6 names L2 to L5 only, and its AC-23 has to name `RegularRegistrationTest` and `AutoBackupOffOrderTest` beside the tests "for switching auto backup off"):

| What the tests rely on in WorkManager 2.9.1 | Used by |
|---------------------------------------------|---------|
| The library facts L1 to L5, L8, L9 and L15 to L18 of section 1 | S1 to S13, G1 to G9 |
| The helper's synchronous task executor when none is configured | all but O1 to O3 |
| The single worker thread as completion barrier: a run's end reaches the task executor before the next task of that thread | S2, S5 to S7, G1, G6, O1 to O3 |
| `WorkManagerImpl.setDelegate`, and the method **names** `enqueueUniquePeriodicWork`, `getWorkInfosForUniqueWork`, `cancelUniqueWork`, `cancelWorkById` on that class: a stand-in answers by name, and an unknown name gives null | S11, S12, G7, G8 |
| `WorkInfo`'s public constructor with id, state and tags | S12 |
| `WorkInfo.generation`, `periodicityInfo`, `initialDelayMillis`, `runAttemptCount` | S2, S5, G1 to G6, G9 |
| `Operation.result` of a mocked `Operation` | S12, G7, G8 |
| *With the probe:* the helper keeps a task executor set with `setTaskExecutor` and builds `SerialExecutorImpl` over it; its main-thread step stays synchronous | O1 to O3 |
| *With the probe:* the three kinds of task are queued separately: a reading, a cancel, and a start in two tasks (`StartWorkRunnable`, then `WorkerWrapper.run`). In 2.12.0 `WorkerWrapper` is a coroutine on the task dispatcher (code review of U-076, R-5). If the places move, a "placement" assertion fails, not the claim | O1 to O3 |
| *With the probe:* by reflection `WorkManagerImpl.getWorkTaskExecutor`, `getWorkDatabase`, `TaskExecutor.getSerialTaskExecutor`, `WorkDatabase.workSpecDao`, `WorkSpecDao.getState(String)`; `TestDriver.setInitialDelayMet` starts the entry | O1 to O3 |

**Constraints for the developer.** Gradle one run at a time, never with `--refresh-dependencies` or `--write-verification-metadata`; a repository's refusal ends the session (D11); no device; no external `diff` or `cmp`; no `unzip` or `zipinfo`; production and existing test files change only through the tool, restores only through `back`; no commit, stash, reset or
checkout; no change to a build file, a floor or another test; no e-mail address, host name, user name or profile path in a repository file; raw logs stay in `$WORK`; stop and report when a tool disappears or a process is killed.

## 9a. AC-17 — Device Check (orchestrator only, after the reviews)

**Conditions.** Only the AVD `Pixel_9_Pro` (`Pixel_10_Pro` is never started or touched). Only the app's own state changes: `install -r`, two of its settings (put back), one test SMS. No system setting, permission or standby-bucket command; no
uninstall, no data cleared; only the owner enters a password. Not while Gradle runs. UI dumps stay in `OW`, outside the repository, and are read only by a tool that prints coordinates or one label. An unobserved result is never a pass.

**The device as the last checks left it (Records 62 to 64), and what this check does with it.** The owner allowed on 2026-11-21 that app settings are changed and put back on this device (Record 20).

| State | In this check |
|-------|---------------|
| Auto backup on | Switched off in step 5 and on again in step 6 |
| Incoming schedule 60 s (`1 min`) | Set to `1 h` in step 2, back to `NOTED` in step 6 |
| Regular schedule 2 h | Not changed. Every registration without a first-run delay starts a regular backup within seconds: after the installation, after step 2 and after step 6. Each ends in about a second when nothing is new; at step 5 the entry waits for its next period |
| "3rd party integration" on | Not changed and not used: no `BACKUP` broadcast is sent. That such a backup is left alone is shown by S9 and R7, not here |
| Test SMS of earlier checks | They stay and are backed up already; every reading here goes by the id of this check's own entry, so their number does not matter |

**An installation has to reach the virtual disk** (the incident of U-076's check, Record 62: an installation followed at once by `emu kill` left the installed file unreadable at the next boot). After every `adb install`, and again before any shutdown or restart: `"$ADB" -s $SER shell sync; "$ADB" -s $SER shell sleep 10`.
No step here needs a restart. If one becomes necessary, it is `"$ADB" -s $SER reboot`, never `emu kill`; `emu kill` stands only at the very end, after that `sync` and wait.

**Why one hour.** With the usual delay of one minute the backup waits too briefly to be caught. With "1 h" it waits long enough for two database readings and the switch.
The content trigger fires at most once per fifteen minutes (BUG-025), so the trigger is awaited with up to three waits of 450 s from one SMS.

**Shell.** Every call sets these again; `SER`, `OW`, `D2` to `D6`, `H` and `ID8` are typed out as recorded. `OW` is a **new, empty** folder for this run.
```bash
T=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools; TL76=sdlc/artifacts/build/sprints/sprint-025/U-076/evidence/tools   # workdb_rows.py, ui_find.py
SDK="$(python -I -X utf8 sdlc/artifacts/build/sprints/sprint-024/U-068/evidence/tools/sdk_dir.py)"; ADB="$SDK/platform-tools/adb"; PK=com.zegoggles.smssync
dt() { "$ADB" -s $SER shell "date '+%m-%d %H:%M:%S.000'" | tr -d '\r'; }
mark() { "$ADB" -s $SER shell log -t U083 "$1"; }
pids() { "$ADB" -s $SER shell pidof $PK | tr -d '\r'; }
log() { rm -f "$OW/$1.txt"; "$ADB" -s $SER logcat -d -v threadtime -T "$2" > "$OW/$1.txt"; echo "mark=$(grep -c "U083 *: $3" "$OW/$1.txt") crash=$(grep -cE "E AndroidRuntime: Process: $PK" "$OW/$1.txt")"; }
n() { echo "$2=$(grep -cE "$3" "$OW/$1.txt")"; }
db() { [ -d "$OW" ] || { echo "no OW"; return 1; }; for i in 1 2; do d="$OW/db-$1-$i"; rm -rf "$d" "$d.txt"; mkdir -p "$d"
    MSYS_NO_PATHCONV=1 "$ADB" -s $SER shell run-as $PK ls -l no_backup | tr -d '\r' > "$d/ls.txt"
    for f in $(grep -oE 'androidx\.work\.workdb(-wal)?$' "$d/ls.txt" | sort -r); do MSYS_NO_PATHCONV=1 "$ADB" -s $SER exec-out run-as $PK cat "no_backup/$f" > "$d/$f"; done
    ok=$(awk '$NF ~ /^androidx\.work\.workdb(-wal)?$/ {print $5, $NF}' "$d/ls.txt" | while read -r s f; do [ "$(wc -c < "$d/$f" | tr -d ' ')" = "$s" ] && echo ok; done | wc -l | tr -d ' ')
    python -I -X utf8 $TL76/workdb_rows.py "$d" | tr -d '\r' > "$d.txt"; rm -f "$d"/androidx.work.workdb*
    echo "copy=$i listed=$(grep -cE 'androidx\.work\.workdb(-wal)?$' "$d/ls.txt") size-ok=$ok summary=$(grep -c '^SUMMARY' "$d.txt")"; done
  [ "$(grep -c '^SUMMARY' "$OW/db-$1-1.txt")" = 1 ] && [ "$(grep -E '^(ENTRY|SUMMARY)' "$OW/db-$1-1.txt" | sha256sum)" = "$(grep -E '^(ENTRY|SUMMARY)' "$OW/db-$1-2.txt" | sha256sum)" ] && echo "agree=yes" || echo "agree=NO"
  grep -E '^(ENTRY|SUMMARY)' "$OW/db-$1-1.txt"; }
ui() { rm -f "$OW/ui.xml" "$OW/ui.txt"; MSYS_NO_PATHCONV=1 "$ADB" -s $SER shell rm -f /sdcard/u083-ui.xml; MSYS_NO_PATHCONV=1 "$ADB" -s $SER shell uiautomator dump /sdcard/u083-ui.xml > /dev/null
  MSYS_NO_PATHCONV=1 "$ADB" -s $SER exec-out cat /sdcard/u083-ui.xml > "$OW/ui.xml"; MSYS_NO_PATHCONV=1 "$ADB" -s $SER shell rm -f /sdcard/u083-ui.xml
  python -I -X utf8 $TL76/ui_find.py "$OW/ui.xml" "$@" | tr -d '\r' > "$OW/ui.txt"; head -n 1 "$OW/ui.txt"; }
tap() { ui text "$1" > /dev/null; if grep -qE '^[0-9]+ [0-9]+$' "$OW/ui.txt"; then read -r X Y < "$OW/ui.txt"; "$ADB" -s $SER shell input tap $X $Y; "$ADB" -s $SER shell sleep 2; echo "tapped: $1"; else echo "NOT TAPPED: $1 ($(head -n 1 "$OW/ui.txt"))"; return 1; fi; }
```
`jobs() { echo "jobs-$1=$("$ADB" -s $SER shell dumpsys jobscheduler | tr -d '\r' | grep -cE "^ *JOB #.*$PK/")"; }` belongs to the block too (Amendment A3). `MSYS_NO_PATHCONV=1` stands only on the `adb` commands with a device path. No command waits longer than 540 s.

**When a reading counts.** *Database:* both copies with `size-ok` equal to `listed` and at least 1, `summary=1`, and `agree=yes`; read both, because two copies cut short in the same way also agree; else once more, then "not run: database not stable". *Log:* `mark=1`, so that the dump reaches back to the start of the step; else "not
conclusive: the log is not complete". `crash` above 0 is a **fail** in every step. *Tap:* `NOT TAPPED`: one swipe up, once more, then "not run: <label> not found"; no coordinate is guessed.

**Device:** `"$ADB" devices | grep -E '^emulator-[0-9]+[[:space:]]+device$' | cut -f1 | while read -r s; do echo "$s $("$ADB" -s "$s" emu avd name | head -1 | tr -d '\r')"; done`. `SER` is the one serial named `Pixel_9_Pro`; none: ask the owner to start it. To any other serial nothing more is sent.

1. **Install and precondition.** `[ -d "$OW" ] && [ -z "$(command ls -A "$OW")" ] && echo "OW empty"`. Copy the end APK into `OW` **from the copy the developer saved at the end gate** (`apk/end-app-debug.apk` in the work folder), not from `app/build`; the SHA-256 of this file equals the hand-off's.
   A build made later has another hash with the same code, so a different hash of *another* build proves nothing. That the code is the committed one is shown by the four production blobs of the end commit, which equal those of section 3. If two builds must be
   compared all the same: the entries by name, size and CRC, their order ignored; an entry `classes*.dex` that differs, class by class, where only `DaggerApp_HiltComponents_SingletonC$SingletonCImpl` may differ, in a parameter name (4.0).
   ```bash
   D1=$(dt); mark MARK-1; "$ADB" -s $SER install -r "$OW/end-app-debug.apk"; "$ADB" -s $SER shell sync; "$ADB" -s $SER shell sleep 10
   timeout 120 "$ADB" -s $SER logcat -T "$D1" -m 1 -e 'WorkManagerScheduler\.scheduleContentTrigger: enqueued' > /dev/null; echo "exit=$?"
   "$ADB" -s $SER shell am start -W -n $PK/.activity.MainActivity | grep Status; "$ADB" -s $SER shell sleep 3; db before
   ```
   → `Success`, `Status: ok`, `content-trigger-nonterminal=1`, `regular-nonterminal-periodic=1`: auto backup is on. `exit=124` with that database is recorded and is no fail (the update event can be lost). Otherwise "not run: auto backup is not on".
2. **Incoming schedule to one hour.**
   ```bash
   D2=$(dt); echo "D2=$D2"; mark MARK-2; tap "Auto backup settings" && tap "Incoming schedule" && ui checked
   ```
   `checked=<label>` is recorded as `NOTED` (values: `1 min`, `3 mins`, `30 mins`, `1 h`, `Never`). Then `tap "1 h"; log two "$D2" MARK-2; n two registered 'scheduleContentTrigger: enqueued'; "$ADB" -s $SER shell input keyevent KEYCODE_HOME` → `registered` at least 1
   (0 only if `NOTED` was already `1 h`).
3. **One SMS.** `H=$(dt); echo "H=$H"; mark MARK-3; "$ADB" -s $SER emu sms send 5550100 "U-083 test"`. Then, in its own call:
   ```bash
   rm -f "$OW/enq.txt"; timeout 450 "$ADB" -s $SER logcat -T "$H" -m 1 -e 'WorkManagerScheduler\.scheduleIncoming: enqueued INCOMING with delay=3600s' > "$OW/enq.txt"; echo "exit=$? lines=$(grep -c 'enqueued INCOMING' "$OW/enq.txt")"
   ```
   On `exit=124` again, at most three times in all, always from the same `$H`; no second SMS. Then: "not run: no trigger", with the app's lines of `dumpsys jobscheduler`; go to step 6, which on this route leaves auto backup on and puts back only the incoming schedule.
4. **It waits.** `db waiting; ID8=$(grep -E '^ENTRY name=INCOMING .*state=ENQUEUED' "$OW/db-waiting-1.txt" | grep -oE 'id8=[0-9a-f]+' | cut -d= -f2); echo "ID8=$ID8"` → `incoming-nonterminal=1` and one id. `REGULAR` with `state=RUNNING`: wait two minutes and
   read again, so that the switch meets a waiting one.
5. **The switch.**
   ```bash
   P5=$(pids); echo "P5=$P5"; D5=$(dt); echo "D5=$D5"; mark MARK-5; jobs before
   "$ADB" -s $SER shell input keyevent KEYCODE_WAKEUP; "$ADB" -s $SER shell am start -W -n $PK/.activity.MainActivity | grep Status; "$ADB" -s $SER shell sleep 2
   if tap "Auto backup"; then
     "$ADB" -s $SER shell sleep 5; db off; echo "noted-cancelled=$(grep -cE "^ENTRY name=INCOMING id8=$ID8 state=CANCELLED" "$OW/db-off-1.txt")"
     log off "$D5" MARK-5; echo "pids now: $(pids)"; n off event 'enableOrDisableComponent\((true|false), BootReceiver\)'
     n off incoming 'WorkManagerScheduler: auto backup is off, INCOMING: cancelled 1 waiting, left 0 running'; n off regular 'WorkManagerScheduler: auto backup is off, REGULAR: cancelled [01] waiting, left 0 running'
     n off started 'BackupWorker\.doWork: starting backup, type=(INCOMING|REGULAR)'; n off unreadable 'state not readable'; jobs after
   else echo "step 5 NOT CONCLUSIVE: the tap did not happen, nothing was switched"; fi
   ```
   If the app opens on the settings page of step 2, `input keyevent KEYCODE_BACK` first. The wake key is a key press, no system setting: step 3 can wait up to 22 minutes, and with the screen off the dump would lack the labels.
   `jobs before` and `jobs after` (the app's jobs in Android's job scheduler) are recorded as information, never as a pass or fail: the form of `dumpsys` is not fixed, and the database decides.
   **Read first:** `NOT CONCLUSIVE`: one swipe up and the call once more; the second time "not run: Auto backup not found", then step 6. `event=0` (`tapped`, but `App` handled no settings event): not conclusive too. Only with `tapped: Auto backup` and `event` at least 1 do the next lines apply.
   **Pass:** `incoming-nonterminal=0 … regular-nonterminal=0 … content-trigger-nonterminal=0`, **and** `noted-cancelled=1` (the positive control: it shows that the reading sees the entry), `mark=1 crash=0`, `incoming=1`, `regular=1`, `started=0`, `unreadable=0`.
   **Not conclusive:** the entry with the noted id is missing; `REGULAR` was running (`left 1 running`): switch on, wait for its end, start again at step 3, once. Another pid than `P5`: the process was restarted; recorded, it changes nothing in the reading.
   **Fail:** the noted entry is `ENQUEUED`, or a nonterminal count is above 0 while nothing was running.
6. **Back**, from step 5 or directly from step 3. The database, not the route, decides whether auto backup has to be switched on: with the "1 h" of step 2 the content trigger is registered exactly while it is on.
   ```bash
   D6=$(dt); echo "D6=$D6"; mark MARK-6; "$ADB" -s $SER shell input keyevent KEYCODE_WAKEUP; "$ADB" -s $SER shell am start -W -n $PK/.activity.MainActivity | grep Status; "$ADB" -s $SER shell sleep 2
   db now > "$OW/now.txt"; grep -E '^(copy|agree)' "$OW/now.txt"
   c=unknown; grep -q '^agree=yes' "$OW/now.txt" && c=$(grep -oE 'content-trigger-nonterminal=[0-9]+' "$OW/db-now-1.txt" | cut -d= -f2)
   case "$c" in 0) echo "auto backup is off: switching it on"; tap "Auto backup";; 1) echo "auto backup is on: left on";; *) echo "NOT CONCLUSIVE: nothing tapped, repeat the call"; false;; esac \
     && tap "Auto backup settings" && tap "Incoming schedule" && tap "<NOTED>" \
     && { "$ADB" -s $SER shell sleep 3; tap "Incoming schedule" && ui checked && "$ADB" -s $SER shell input keyevent KEYCODE_BACK; }   # reads the restored value back
   db on; log on "$D6" MARK-6; n on trigger 'scheduleContentTrigger: enqueued'
   ```
   On the route from step 3 the first tap must be missing (`auto backup is on: left on`). If the app opens on the settings page of step 2, `KEYCODE_BACK` first. `NOT TAPPED` in the chain: one swipe up and again; "Incoming schedule" cannot be reached while auto backup is off, so a wrong decision shows here.
   Expected at the end: **`checked=<NOTED>`** (only this shows that the owner's value is back; `trigger` shows that some setting changed), `regular-nonterminal-periodic=1`, `content-trigger-nonterminal=1`, `mark=1 crash=0`, `trigger` at least 1 (0 only if `NOTED` was `1 h` and auto backup was on). The step is not complete until both settings are back; if that fails, tell the owner. The test SMS is backed up by the next automatic backup.
7. `rm -f "$OW/ui.xml" "$OW/ui.txt"`; `command ls -1 "$OW"/db-*/` shows only `ls.txt` files. If the device is shut down now: `"$ADB" -s $SER shell sync; "$ADB" -s $SER shell sleep 10; "$ADB" -s $SER emu kill`.

**Record.** `$E/AC17-emulator.txt`, written in `OW` and copied through `sanitize.py`: UTC time, AVD, SDK level, APK hash and the four production blobs beside it, the times, `NOTED`, `ID8`, each step's output and outcome. `$E/AC17-log.txt`, from `off.txt` and `on.txt`, holds only the scheduler's, the trigger's and the workers' fixed lines and WorkManager's result lines for the app's own workers:
```bash
KEEP='SMSBackup\+: (WorkManagerScheduler|BackupTriggerWorker\.doWork: content-URI|enableOrDisableComponent|autoBackupSettingsChanged|BackupWorker\.doWork: starting backup|BackupWorker: (skipped, auto backup is off|nothing to backup))|WM-WorkerWrapper: (Worker result|Work \[).*com\.zegoggles\.smssync'
for s in off on; do python -I -X utf8 $T/sanitize.py "$OW/$s.txt" "$OW/$s-log.txt" --grep "$KEEP" 1>&2 && { echo "=== $s"; cat "$OW/$s-log.txt"; }; done > "$OW/AC17-log.txt"; grep -cE 'Exception|@|[0-9]{7,}' "$OW/AC17-log.txt"
```
No other line of the app goes in: an exception's text or a verbose line can hold a server name, an account name or a phone number, and the sanitiser does not recognise a server name (security reviews of U-076, SR-4, and U-077, SR-1). Read the extract before it is copied to `$E`; the last
command counts lines worth a second look (0 expected apart from work ids). Raw files stay in `OW`.

**What it does not prove:** that a *running* backup finishes (S5 to S7 carry it), the order inside the race of 2.2, a skipped start on a phone, other Android versions, the owner's phones.

## 10. Self-Test of the Plan's Commands (ruling 73)

Run in Git Bash on this machine, in a scratch clone outside the repository (`git clone --shared`, `core.autocrlf=true`) whose HEAD is `6df7393f` plus one commit with the code changes of U-076 (its
own tool), U-077 and U-081 (their edits and files, taken from their plans). Every scratch script stops if it is not in that folder. Block 4.0, the block of 9a, the new files, the edits, the injections and the tool were extracted from this plan.
Gradle was a stand-in that recognises the state of the tree by its blobs and writes the matching result files; `adb` was a stand-in that serves constructed databases, logs and UI dumps.

| # | Command as it stands in the plan | Input | Expected | Observed |
|---|----------------------------------|-------|----------|----------|
| S1 | The predicted start tree | the three earlier plans | the blobs those plans state | equal: 12 files of the three plans |
| S2 | `u083_tool.py text start` | start tree; an empty folder. Also `text end` and `text red` on the start tree | 0 mismatches; exit 1 with `MISSING`; mismatches | 0; 14, exit 1; 8 and 3 |
| S3 | `files`; `text red` | start tree; a second time | three blobs, exit 0; refused, nothing written, exit 1 | as expected |
| S4 | `apply` E-1 to E-9, `text noset`, numstat, removed lines of `$WMS`; `apply E-10`, `text end` | red tree; E-1 a second time | each old text once; blobs and numstat of section 3; three comment lines; the second time exit 1 | as expected |
| S5 | `tests`, `cases RED`, `NOSET`, `GREEN` | the right sets | `matches`, `cases-exit=0`; `$THREE $REG` reaches Gradle unexpanded | as expected |
| S6 | `cases RED` | a class missing; one extra failure; one failure missing; another reason; no result folder | exit 1 each time | as expected |
| S7 | I3; `inj M-A1` to `inj M-A17` | the changed tree | old text once; the blob of table 4.8; `detected`; `clean=yes` after each; `due=17 applied=17 restored=17 detected=17` | as expected. **A first version failed here:** a shared loop variable made `inj` restore the wrong file; `clean` stopped every further injection. The variables are now local |
| S8 | A repeat: `inj M-A5` with a class missing, then `inj M-A5 M-A5-r2` | stand-in | `not conclusive`, restored; then `detected`; `due` one higher | as expected |
| S9 | Recovery: `back`, both `git cat-file` forms, `clean` | a damaged file; a missing file; a missing pristine copy; a stray file; an LF copy; `inj` on a damaged tree | `clean=NO …` while wrong, `clean=yes` after; `inj` refuses | as expected |
| S10 | The failing sets, second derivation: a model of the operation, `App`, the worker's rule and the 25 tests | RED, GREEN, M-A1 to M-A15 | equal to the tool's sets; every new test but S8 is hit | 17 of 17 equal; 24 of 25 hit |
| S11 | I0 step 2; evidence commands of I0 step 3 | the clone | the values of I0 | as expected; count 928 on the predicted start (881 + 32 − 4 + 19). Six stories are not `done` today, so D1 would stop |
| S12 | I5 steps 1 to 4 and 6 | the changed tree; for the scan also a file with a profile path | the listed values; 928 + 25 = 953; U-076's nine injections found; scan exit 1, and 0 with the bad file | as expected |
| S13 | Section 9 "After the commit"; the checks of 8.2 | the start commit and a scratch end commit | on the end commit the values of 8.2; on the start commit none, none, three operations, 0 and 10 | as expected; the contract lists 4 items today |
| S14 | 9a: `db` | right; the entry still waiting; the entry missing; a cut-off copy; a database that changes between the copies; no database; no `OW` | `agree=yes` and `1`; then `0`, `0`; `size-ok=0`, `agree=NO`; `agree=NO`; `agree=NO`; refused | as expected; the copies are deleted |
| S15 | 9a: `log`, `n` | a right log; one with a crash, a started backup and no mark | `mark=1 crash=0 incoming=1 regular=1 started=0`; `mark=0 crash=1 … started=1` | as expected |
| S16 | 9a: `ui`, `tap` | a dump with both labels; a missing label; an unreadable dump | the centre of the right node; `NOT TAPPED`, exit 1 | as expected |
| S17 | `javap -p -c` | WorkManager 2.9.1, work-testing 2.9.1, unpacked with Python's `zipfile` | section 1 | as stated there |
| S18 | (A1) 9a, step 5 as a whole | an `adb` stand-in that switches auto backup when the label is tapped; then a screen without the label | `event=1 noted-cancelled=1 incoming=1 regular=1 started=0`; `NOT TAPPED`, `step 5 NOT CONCLUSIVE`, no database or log reading made, auto backup still on | as expected |
| S19 | (A1) 9a, step 6 as a whole | after step 5 (off); from step 3 (on); off with a screen without the label; an unreadable database | switched on, then the incoming schedule: four taps; **`left on`, three taps, auto backup still on**; `NOT TAPPED` and no further tap; `NOT CONCLUSIVE` and no tap | as expected |
| S20 | (A1) The fenced block of 8.2 | the scratch end commit; the start commit; for X-5b the contract without its `K-` lines | 4 lines, 1, four operations, 1, 11, and 4 items today; none, none, three operations, 0, 10; then 0 | as expected |
| S21 | (A1) N-1 to N-3, E-1 to E-10, the 17 injections and the tool, extracted from the amended plan | the same from iteration 1 | byte-equal | equal: 30 entries and the tool |

**Amendment A2.** Rows S1 to S21 are those of iteration 1 and A1; their counts (25 tests, 17 injections, 953) are of that time. For A2 the same set-up was made again: a scratch clone at `addddad1`, block 4.0 and the tool extracted from the amended plan, a new Gradle stand-in.

| # | Command or text | Input | Expected | Observed |
|---|-----------------|-------|----------|----------|
| S22 | Compile without Gradle: Kotlin 2.4.21 (`kotlin-compiler-embeddable`), JDK 25 `javac` for the Java files, target 17 | WorkManager and work-testing 2.9.1, Robolectric 4.18.1, Truth 1.4.5, Mockito 5.24.0, Hilt 2.60.1 from the local cache, the app's own classes of `addddad1`; no Room on the class path. The four changed production files; N-1 to N-4 as written against the unchanged classes, and after the edits; `$FGT` after E-10; each of the 29 injected files | exit 0 | exit 0 for all. The class path was put together by hand, not by Gradle; Guava came as 33.7.2 |
| S23 | The failing sets, second derivation for all runs: a model of the worker's rule, `App`, the operation, the registration path and the fallback, with the 42 tests and U-076's 32 as assertions on it | RED, GREEN, M-A1 to M-A16, M-A18 to M-A29 | equal to the tool's sets; every new test but S8 is hit | 30 of 30 equal; 41 of 42 hit. By hand, not modelled: S11, S12, G7, G8, T32; in M-A16 the eight of U-081 |
| S24 | I0 (`text start`, the count, the greps); I1; I2; I3; all 29 `inj`; I5 steps 1 to 4 | the clone; stand-in for Gradle | the plan's values | as expected: 928; `cases=42 failed=13`; `cases=55 failed=2`; `cases=98 failed=0`; `due=29 applied=29 restored=29 detected=29`; 970; U-076's nine injections found. **A first version failed here:** the heading of E-11 did not have the form the tool looks for; nothing was written |
| S25 | `inj` with a refusing repository; a missing class; a wrong reason; a skipped test; one extra failure. `ref` alone | stand-in; five log texts | restored and `not conclusive` each time; `refusal=YES` for 403, 429, "rate limit" and "Could not HEAD"; `refusal=none` for `SandboxTestRunner.java:403` | as expected |
| S26 | The reasons the tool asks for | 30 messages made by calling Truth 1.4.5 itself with the tests' labels and values | each is matched by its pattern | 30 of 30 |
| S27 | 8.2 and section 9 "After the commit" on a scratch end commit; the close-out edits applied in memory, in order | the contract of `addddad1` | the values of 8.2; each old text once | as expected: four lines, 1, four operations, 1, 11; X-5a, X-7, X-8, X-5b and the changelog sentence once each; no item and no pointer left |
| S28 | The log filter of 9a, "Record" | U-077's log extract with two added lines (a mail exception, a line with a phone number) | the two lines are dropped | dropped |

**Amendment A3.** Rows S22 to S28 are A2's, with its counts; in S27 "no pointer left" was wrong (contract verification R-3), see S32.

| # | Command or text | Input | Expected | Observed |
|---|-----------------|-------|----------|----------|
| S29 | Compile as in S22 | N-1, N-2 and N-4 against the unchanged classes and after the edits; the scheduler with M-A30; as a control N-1 with a wrong name. The production files, N-3 and M-A1 to M-A29 are byte-equal to A2 and were not compiled again | exit 0; the control fails | as expected |
| S30 | The failing sets, second derivation as in S23, with the four new tests and M-A30 | RED, GREEN, M-A1 to M-A16, M-A18 to M-A30 | equal to the tool's sets | 31 of 31 equal; 45 of 46 tests hit, S8 not. S12 by hand as before. The reasons for U-081's eight tests match all eight messages of its evidence `M-R13.txt` |
| S31 | I0 to I5 as in S24, in the new order; before every injection `nxt`; the disturbances of S25; a run in which one expected failure passes, alone and together with a wrong reason; `nxt` with an entry that is not `detected`, with its `-r2` repeat, and without `$ML` | the clone; a new stand-in for Gradle | `cases=46 failed=14`; `58` and 2; `101` and 0 (Amendment A4: this row first said 59 and 102. The stand-in counted the thirteenth `@Test` of `BackupWorkerForegroundTest.kt`, which belongs to a second class in that file, `BackupWorkerForegroundApi24Test`; S24's 55 and 98 were one too high for the same reason. The real runs read 58 and 101); `due=30 applied=30 restored=30 detected=30`; 974; `nxt` names each id of `ORDER` in turn, then `none`; `survived` only when nothing else is wrong | as expected. In a first pass M-A16 was `not conclusive`, because the stand-in's messages for U-081's tests were made up badly; with that story's real messages it matches |
| S32 | X-5a, X-7, X-8, X-5b, then X-10 to X-13, in memory on the contract of `addddad1` | - | each old text once before its edit, 0 after all; each new text once; no "Code not yet at"; the ids unused in CR-018 | as expected |
| S33 | 9a, steps 5 and 6 as extracted, `jobs` | an `adb` stand-in and simplified helpers: auto backup off; on; another value than `NOTED` shown; the label missing | wake key before `am start`; the schedule read back, then `KEYCODE_BACK`; the wrong value shows as `checked=1 h`; no reading back after `NOT TAPPED`; one job counted of two apps' | as expected |

**Amendment A4.** The real runs of I0 to I5 have since confirmed the rows above, as far as Gradle was needed (implementation log).

| # | Command or text | Input | Expected | Observed |
|---|-----------------|-------|----------|----------|
| S34 | Compile as in S22 | N-5 beside the end texts; the scheduler with M-A31 | exit 0 | exit 0 |
| S35 | O1 to O3: a model of the serial queue, once with extra tasks of the database thrown in | as built; M-A31 | every placement holds in both; every claim holds as built and fails under M-A31 | as expected, 12 of 12 |
| S36 | I6, outcome A, from the tree and the tool of I5 | the clone; the stand-in for Gradle | the plan's values | as expected: `probe=no`, then `probe=yes`; `cases=3 failed=0`; M-A31 `detected`, `clean=yes`; 977; the APK copy untouched |
| S37 | I6, outcome B: after a failing probe run, and once after a kept probe | the same | `probe=no`, `clean=yes`, nine files, 974; the tree under `app/src` byte-equal to I5 | as expected both times |
| S38 | I5's tool on the new plan, and the new tool on I5's tree | - | the old tool still says `clean=yes` before it is replaced | as expected |

**Not verified for A4:** N-5 on Robolectric (whether the helper takes the stepped executor as read, and whether the queue holds what the model holds); that Gradle's class path compiles it; the figures 25 and 16 at the gate of I6.

**Not tested, and not verified before the build, in one place** (state of Amendment A3). Every real Gradle command; that the Kotlin and Java compile **on Gradle's own class path**; the tests on Robolectric, and with them L8 to L10 (P-1, P-2) and L15, L17, L18 (G1, G7, G8, S12); L7's library half; `sdk_dir.py`, every real `adb` command, the
labels on the real screen; that Android delivers the SMS trigger in the time allowed; that WorkManager 2.12.0 behaves like 2.9.1 (story U-073); the order argument of 2.2 on a phone.

## 11. Quality Attribute Coverage (ISO/IEC 25010)

| Characteristic | Finding |
|----------------|---------|
| Functional Suitability | Both halves of the owner's decision hold: what waits is cancelled, what runs finishes; later starts end at once |
| Performance Efficiency | Two short queries off the main thread per switch-off; one preference read per start |
| Compatibility | One added port operation; no existing signature, stored key, unique name or library version changes |
| Usability | No new text. Switching off now does what the word says. An automatic backup that is running goes on unseen until it ends: automatic runs show no progress, the cancel button acts only on runs started on the screen, and the app offers no other way to stop it than switching on again (8.5). The messages of a cancelled waiting backup wait for the next backup: a manual one, or after switching on again the new regular registration, or the next message when the regular schedule is "Never" |
| Reliability | The remaining races end in a run that does nothing, except Q4, after which the next backup takes the rest, and Q6, which this story does not change (2.2). That a running regular backup survives the registration at a restart is now tested (G1). An unreadable database is logged and the start rule still holds. No message is lost |
| Security | Log lines hold a type name, counts and an exception's class name; no message content, account or exception text |
| Maintainability | The operation is one function and one listener, the rule one condition; 28 injections show that the tests bite, U-076's guards included, and two re-runs that earlier ones still do |
| Portability | No API-level branch; the same on every supported level (minSdk 24) |

## 12. Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| Story U-083 | path in section 0 (working copy) | In full |
| CNTR-MODERNIZATION-004 v5 | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` | In full |
| CR-018 | path in section 0 | X-1 to X-9 and every line naming U-083 |
| DES-MODERNIZATION-005 | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-005-workmanager-scheduler-design.md` | The validation row and every line naming U-083 |
| Requirements of the domain | `sdlc/artifacts/requirements/modernization/` | By search (auto backup, `type: standard`); not in full |
| Decision appendix | `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md` | Records 33, 35 to 39 and the rulings of section 0, by search |
| Plans U-081 (full); U-076, U-077 (design, edits, injections, device sections); U-075 (injections, device step); U-082 (by search) | `sdlc/artifacts/build/sprints/sprint-025/`, `sprint-024/` | Start texts, form, anchors, device procedures |
| Production code at HEAD | `App.java`, `scheduler/BackupScheduler.java`, `scheduler/WorkManagerScheduler.kt`, `FlowCollectHelper.kt`, `service/state/FlowSyncStateRepository.kt` (full); `service/BackupWorker.kt`, `worker/BackupTriggerWorker.kt`, `preferences/Preferences.java`, `preferences/DataTypePreferences.java`, `preferences/EncryptedPrefsSecretStore.java`, `activity/fragments/MainSettings.java`, `activity/fragments/SMSBackupPreferenceFragment.java`, `res/xml/preferences.xml` (parts) | The change and its neighbours |
| Tests at HEAD | `LateVisibleSmsFixtures.kt`, `WorkerLogs.kt`, `AppTest.java`, `BootReceiverTest.java` (full); `WorkManagerSchedulerTest.kt`, `BackupWorkerForegroundTest.kt` (parts) | Harness, precedents |
| WorkManager 2.9.1, work-testing 2.9.1 | local Gradle cache | Section 1 |
| Gate reports on iteration 1 | `plan-review.md`, `contract-verification.md`, `expert-depth-check.md` beside this plan | Amendment A1; in full |
| (A2) Production code at `addddad1` | `App.java` (from `:110`), `scheduler/BackupScheduler.java`, `scheduler/WorkManagerScheduler.kt`, `service/WorkerRetry.kt` (full); `service/BackupWorker.kt` (`:60-300`); `preferences/Preferences.java`, `preferences/Defaults.java`, `res/values/arrays.xml` (parts) | The start state; the additions |
| (A2) Tests at `addddad1` | `service/WorkManagerSchedulerRegularBootTest.kt`, `service/BackupWorkerRetryCapTest.kt`, `service/RetryCapFixtures.kt`, `service/LateVisibleSmsFixtures.kt`, `AppTest.java` (full, or nearly); `service/BackupWorkerForegroundTest.kt` (`:185-365`) | Techniques reused; the failing sets of M-A21 to M-A24 |
| (A2) Reviews and QA | `U-076/review-code.md`, `review-security.md`, `qa-results.md`; `U-081/review-code.md` (full); `U-077/qa-results.md`, `U-081/qa-results.md`, `U-081/review-security.md` (the findings named, by search) | Sources of the additions |
| (A2) Decision appendix | Records 62 to 65 (full); 20; rulings 129, 133, 136 to 138 | Newer rules |
| (A2) CR-018, the contract | The close-out edits; the `scheduleBootup()` block, Rules 1 to 8, the list of open code | 8.1, 8.2, E-11 |
| (A2) BUG-043; device evidence of U-076 and U-077 | `sdlc/artifacts/stories/BUG-043-*.md` (by search); `AC21-emulator.txt`, `IC3-emulator.txt`, `IC3-log.txt` | SC-8; 9a |
| (A2) WorkManager 2.9.1, work-testing 2.9.1 | `WorkerUpdater`, `WorkerWrapper`, `Processor`, `ForceStopRunnable`, `TestScheduler` with `javap` | L15 to L17; N-4 |
| (A4) Code review; security review (S-5); implementation log; mutation log (part) | beside this plan, working tree | The blocker; the log's text; the state after I5 |
| (A4) work-testing and WorkManager 2.9.1 | the classes of L19, `WorkDatabase.Companion`, `Schedulers`, `WorkManagerTaskExecutor`, `WorkerWrapper$1`, with `javap` | N-5 |
| (A4) `MainSettings.java`, `SMSBackupPreferenceFragment.java`, `MainSettingsFlowHelper.kt`, `ThemeActivity.java` (full or nearly), `StatusPreference.java`, `preferences.xml`, `EnrollmentDialogThemeTest.java` (parts); `Preference` and `TwoStatePreference` 1.1.0 with `javap` | under `app/src/` | W-2 (8.5) |
| (A3) Gate reports on Amendment A2 (iteration 2) | the same three files, in the working tree | In full; their recommendations |
| (A3) `BackupItemsFetcher.java` (`skipSms`); U-081's `evidence/mutations/M-R13.txt`; `ui_find.py` | under `service/`; `sprint-025/U-081/`; `sprint-025/U-076/evidence/tools/` | R20; the reasons in `CAPWHY`; the reading back in 9a |
| Tools of earlier stories | `sanitize.py`, `junit_totals.py`, `jacoco_pkgs.py`, `jacoco_classes.py`, `workdb_rows.py`, `ui_find.py`, `u076_edits.py` | Used unchanged |

## Verdict

**PASS.** I0 to I5 are built as planned and confirmed by the log; the rework step I6 (Amendment A4) can be done as written, with a fallback that restores the tree of I5. It touches no production file. Open until it runs: whether the probe behaves on Robolectric as read (D16).

*Before the build (Amendment A3):* the story can be built as planned (iteration 1 with Amendments A1 to A3). The contract is approved and says what the code will do; the start state is the predicted one, blob by blob, at `addddad1`; every old text occurs once; all new code compiles outside Gradle; the feasibility points have a
positive answer by reading, a probe in the first test run and a stop rule; every criterion and every binding addition has a step or a stated reason (SC-8). All eleven scope concerns are accepted (rulings 137 and 171). Open until the build: the behaviour of the tests on Robolectric (D6).

## Phase Completion Report
---
story_id: "U-083"
phase: "planning"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-083/plan.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "Amendment A4: rework step I6 for code review B-1, a probe of the order of reading, cancel and start (three tests in a fifth new file, injection M-A31), third session; probe kept: 49 new tests, 977, 31 injections, 38 Gradle runs; fallback: 46, 974, 30, 36. No production file changes; compiled outside Gradle, no test run. W-2 declined, to U-086. Before it, Amendments A2 (ruling 169 and the hand-overs of U-077 and U-081) and A3 (the plan gates' second pass): one new port operation, nine production edits in four files (the ninth is javadoc), two test edits, four new test files with 46 tests (14 red, 32 guards), 30 injections, 35 Gradle runs, two sessions; 928 tests before, 974 after. SC-1 to SC-7 accepted by ruling 137, SC-8 to SC-11 by ruling 171. All new code was compiled outside Gradle; nothing was run with Gradle and no test was run."
---
