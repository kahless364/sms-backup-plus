---
artifact_type: gate-result
story_id: "U-076"
gate: plan-review
gate_id: "plan-review"
checkpoint: plan-gate
verdict: PASS
iteration: 1
agent: "Solution Architect (separate instance, plan-review)"
timestamp: "2026-12-22T21:36:04Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-076/plan.md"
base_commit: "e28d83f9f3497967686811e4607ea70edaabf4eb"
blockers: 0
observations: 4
amendment_reviewed: "A1"
superseded_iterations:
  - iteration: 1
    amendment: none
    verdict: PASS
    timestamp: "2026-12-22T21:08:18Z"
    base_commit: "708c0c407825497f265b65f930ab551147a270b3"
    blockers: 0
    observations: 6
---

# Gate Report: gate-result — U-076

## Gate: plan-review @ plan-gate, delta re-check of Amendment A1

Verdict: PASS

There are no blockers. Amendment A1's edits, tests, injections and device rules hold, and I found nothing it broke. Four observations are open (A1.9); none lets a check pass falsely. The record of iteration 1 before the amendment follows below, unchanged.

### A1.1 Edits and hashes

All files were extracted again from the plan text into a new scratch folder. The first fenced block after each marker gives the stated hash:

| File | Blob | Note |
|------|------|------|
| E1, the test class | `d37fa56c…` | 645 lines, 32 tests |
| E2, the probe | `a2ecf0bc…` | 238 lines, 6 tests |
| E3 `u076_edits.py` | `e1ef1740…` | 571 lines |
| E4 `u076_sets.py` | `902c7589…` | 237 lines |
| E5 `workdb_rows.py` | `44a2df51…` | 84 lines |
| E6 `ui_find.py` | `6df2733a…` | unchanged |
| E1 under row D12 | `e22e7370…` | 30 tests |

On the files at `HEAD` (scratch repository with CRLF working files):
- `start`, `apply`, `fixed` and `mutants` each end with `mismatches=0`. A second `apply` is refused.
- The fixed scheduler is `bc397dda565d19272bb8b651b9103a384bfb32be` with 571 lines and numstat `134 44`. The port is still `bbb2945f…`, `21 8`.
- `hunks` reports 21 hunks, all in allowed places.
- The SC-1 annotation variant gives `b54d61bc…`, as row D3 says.
- M-1 to M-9 each apply once, give nine different blobs, and restore to the saved SHA-256. The recovery command restores a destroyed file.
- The line references I checked in the fixed file are right, including `OneTimeWorkRequest` at 154, 399, 440 and 475.

### A1.2 The log-only listener

It is correct and harmless.
- **Thread.** A direct executor: it runs on WorkManager's serial thread, or on the calling thread if the result is already there. `get()` runs only on a completed result.
- **State.** It uses only the caller's name and the result. The scheduler has no mutable state.
- **Output.** One warning with the failure's class name, no message text and no personal data.
- **Double logging.** Each listener runs once. A failed `UPDATE` followed by a failed fallback gives two different lines, one from each. A closed gate gives one line only, because no second enqueue exists.
- **Effects.** The return value and the first listener's decisions do not change. The move of the `try` block into `failureOf` keeps the behaviour. It never enqueues, so there is no loop.
- **Need.** `EnqueueRunnable.run` contains no `Logger` call in 2.9.1, so the failure would otherwise be silent.
- **Contract.** Rules 4 and 4a do not speak about a failing fallback. Nothing they state changes.

### A1.3 T31 and probe `p1d` (a registration that has run)

- **The right API.** In work-testing 2.9.1 a first period (`periodCount` 0, no attempt) needs only `setAllConstraintsMet`. Starting the work removes the driver's stored state for it, so neither the rescheduling after the run nor the later `UPDATE` can start a second run.
- **State left as by a real run.** The library's own `resetPeriodicAndResolve` writes it: last enqueue time, state `ENQUEUED`, attempts reset, period count raised.
- **No timed wait.** The barrier is a task on the single worker thread, as for P-3.
- **Red for the right reason.** At `HEAD` the boot path replaces the entry with a one-time one, and the test fails at "after scheduleBootup(): the entry is periodic".
- **Not vacuous.** The preconditions fix one period run and "next run = last finish + interval". With `periodCount` 1 the next run is the stored time plus the interval, so a reset would show. No injection can reach the last two assertions while the id is kept; the plan says so.
- **Row D21 is exact.** A failed seed in T31 or `p1d` makes `u076_sets.py` report a mismatch (tried for both), and the row stops before any production edit.

### A1.4 T32 (the fallback fails too)

- **Injection of the stand-in.** `WorkManagerImpl.setDelegate` is public and static, and `getInstance(context)` returns the delegate first. The scheduler calls `WorkManager.getInstance(context)` each time, so no production change is needed. The real instance is restored in a `finally` block.
- **Without the listener it fails.** Under M-9 the first two assertions pass and "failed-fallback warnings" finds none. T32 is then the only failing test.
- **At `HEAD` it fails** at "the enqueues", because only `UPDATE` is called.
- **What the stand-in could hide.** It returns an operation that really failed, made by the real library, but one that is already complete. A result that completes later on another thread is not shown; the plan states that limit for the whole harness. T4 to T9 run the fallback against the real library, so the stand-in does not replace that evidence.
- If Mockito cannot make the stand-in in the sandbox, I2 shows it before any production edit (N6, row D14).

### A1.5 Failing sets

I derived all of them from the test text and then compared. All agree:

| Id | Tests | Count |
|----|-------|-------|
| Red at the start | T1 to T23, T31, T32 | 25 |
| M-1 | T1 to T3, T7 to T10, T19 to T22, T31 | 12 |
| M-2 | T4 to T9, T13 to T15, T32 | 10 |
| M-3 | T1, T7 to T9, T31 | 5 |
| M-9 | T32 | 1 |

M-4 to M-8 are unchanged (8, 2, 4, 3, 2): neither new test fails under them. The seven guards stay green. `u076_sets.py` accepts all eleven sets with first failing labels I assigned from the test text, and rejects M-9 with nothing failing.

### A1.6 Device section

- **Step (i), "schedule kept".** The planner's departure is right. A retry writes a new enqueue time (`rescheduleAndResolve`), so comparing it after a retry would fail a correct build. The attempt count returns to 0 only when the period count rises, so "both equal" does mean that no run and no retry took place. It cannot pass vacuously: a registration that had not run, or a run in between, is recorded as "not shown", not as kept.
- **Step (iv), "stopped".** The anchored search counts the real line once and ignores the stack line and an `INCOMING` stop.
- **File sizes.** A cut-off or empty WAL is reported as `size-differs`, although the reader ends with `exit=0` and all zeros.
- **Waiting for the old emulator.** It ends when the serial leaves the list, and gives 124 when it stays.

Self-test rows re-run on my own inputs, with the DB block taken from the plan text and a stand-in for `adb`:

| Row | Result |
|-----|--------|
| 14.18 | Three of three probe lines, the first one behind `<![CDATA[` |
| 14.19 | Stop line 1 (the bare text counts 3), `REFAIL` 1, `FALLBACK` 1. I did not repeat the RETRY and cap searches |
| 14.20 | `gone-exit=0` after three polls; 124 when the serial stays |
| 14.21 | `size-ok` twice; `size-differs` for a WAL cut to 100 bytes and to 0; the two new columns are printed, the `output` text is not |

### A1.7 My iteration-1 observations

O-1 to O-6 are closed. R4 now says that a boot does not end a leftover registration while auto backup is off, and the point is handed to the PO-D story. Rulings 81 and 84 are in section 0, row D20 and section 11. Rulings 87 and 88 are taken in as well.

### A1.8 Consistency

- The counts (32 tests, 25 and 7, 6 probes, 9 injections, 13 Gradle runs, `C0` + 32, or + 30 under D12) agree in every place I searched. No old hash is left.
- `PLAN_HEAD` `e2a9df01` is an ancestor of `HEAD`. U-070's commit `20035bfb` touches no scheduler, receiver, `App.java` or scheduler-test file.
- I found no file read before it is written. The changed shell commands that can run without a device or Gradle ran in Git Bash.

### A1.9 Open observations

- **A1-O-1 (2.2, last sentence of "Harness"): wrong row.** It sends a failed P-2 probe to row D12. The right row is D11: the message starts with `STOP`, and I2 step 4 and row D11 both say stop. Correct the reference.
- **A1-O-2 (N1 and section 13): old version.** Both still say Robolectric 4.16.1 for the scratch compile; A1 repeated it with 4.15.1.
- **A1-O-3 (`failureOf`, also in iteration 1): an interrupted thread counts as a failure.** In 2.9.1 `get()` throws `InterruptedException` on an interrupted thread even when the result is complete. The first listener would then replace a healthy registration. I know of nothing that interrupts the main thread or WorkManager's thread, so this is a limitation to name beside 2.4 item 10, not a defect to fix now.
- **A1-O-4 (COLD): an `adb` error reads as "gone".** If `adb devices` itself fails, the wait ends with 0. The next start then fails and the step is "not run".

### A1.10 What I could not check

- The planner's repeated scratch compile, which I did not run again, and the real compile on Gradle's classpath. I judged the new Kotlin code by reading.
- Whether T31, T32 and `p1d` behave at run time as read in the bytecode, and whether Mockito can make the stand-in in the sandbox.
- JaCoCo's numbers, Robolectric 4.18.1, Truth 1.4.5 and every device step.
- The depth check's own items: I read them only as the amendment table lists them, and closing its FAIL is that gate's decision.

I ran no Gradle, test, device or network command and did not read `app/build`. The only repository file written is this report.

---

# Iteration 1 before Amendment A1 (superseded record)

## Gate: plan-review @ plan-gate

Verdict: PASS

There are no blockers. The edits apply exactly once and give the blobs the plan states. The design matches contract v4, and the 23/7 red/guard split and all eight failing sets agree with my own derivation. The library facts I spot-checked in the 2.9.1 bytecode are as the plan says. The six observations below are matters of precision or can only cause a false stop. None lets a check pass falsely.

## 1. Start state

- `git status --short` is empty for `scheduler/`, `receiver/`, `App.java` and `WorkManagerSchedulerTest.kt`. `git diff fd70325a HEAD -- app` is empty. The `scheduler/` folder has no difference between `74b31759` and `HEAD`.
- `HEAD` blobs: scheduler `0194308c…`, port `17522557…`, as the plan says. The authoritative count is 771. The new class names are free.
- **The claim that no earlier story edits the scheduler holds, with one limit.**
  - The plans of U-070, U-075 and U-074 mention `WorkManagerScheduler.kt` only as read or not changed.
  - U-071 edits it only under its row D58, on the one `@ApplicationContext` line.
  - U-072 has no plan yet. Its story names no scheduler file. I0's `s3-end` check covers this at Start.

## 2. Edits and embedded files

All six embedded files were extracted from the plan text (first fenced block after each marker, LF) and hashed two ways. All equal the plan: E1 `eac2af9f…` (557 lines, 30 `@Test`), E2 `d1441186…`, E3 `5f418cdd…`, E4 `006b0061…`, E5 `48e0e5fd…`, E6 `6df2733a…`. The D12 variant is `176d4dc8…` with 28 tests.

`u076_edits.py`, run on scratch copies (LF, and a scratch repository with CRLF working files):

| Mode | Result |
|------|--------|
| `start`, `apply`, `fixed`, `mutants` | `mismatches=0` each |
| Fixed blobs | `3d4fe760…` and `bbb2945f…`, equal to the plan; numstat `117 44` and `21 8` |
| `hunks` | 21 hunks, 0 mismatches |
| `mutate` M-1 to M-8 | Each anchor occurs once; eight different blobs; each restore returns to `3d4fe760…` |
| Second `apply` | Refused, `mismatches=9 written=0` |
| SC-1 variant (row D3) | Start `aa76ac7b…`, fixed `2e1936e0…`, both as the plan says |

`OneTimeWorkRequest` occurs in the fixed file at 154, 382, 423 and 458 only, none of them in the boot or registration path.

## 3. Design against contract v4

| Clause | Finding |
|--------|---------|
| One request and policy for both methods (Rule 4) | Met: both reach `registerRegular` |
| Degraded check first, changes nothing (Rules 4, 4a) | Met: the first statement of both methods, unchanged |
| Auto backup off at boot cancels all | Met, unchanged |
| "Never" registers nothing, cancels `REGULAR`, returns no job (Rule 4a) | Met: the interval is read once; `<= 0` cancels and returns `null` |
| `UPDATE`, then `CANCEL_AND_REENQUEUE` only when it fails | Met: the second policy is reached only from the failure branch |
| 60 s as the first-run delay of a new registration | Met. A never-run registration also moves; the plan hands this over as H-2 |
| No one-time `REGULAR` work, no `BOOT` name | Met |

**Races and threads**
- **Boot and a settings change together.** Both calls run on the main thread, and their tasks run in order on WorkManager's serial executor. If both `UPDATE`s meet the one-time entry, both fail and both fallbacks run in call order. The later call's request wins and one periodic entry remains.
- **A second call before the first fallback completes.** This is the same case. An `UPDATE` that runs before the first fallback also fails, and one that runs after it succeeds in place.
- **The listener after a gate closed.** The three gates are read again before the enqueue. The remaining window between that read and the enqueue is stated as R4 (see O-1).
- **State touched on the listener's thread.** The scheduler has no mutable state. The listener reads `SharedPreferences` values only; `isEncryptionDegraded()` is one `getBoolean`. This is safe off the main thread.
- **Return value while the fallback is pending.** The method returns the `REGULAR` job, as today. The contract's port text makes no promise about completion, and both production callers ignore the value.
- **Callers.** Nothing else observable changes for `App.rescheduleJobs`, `BootReceiver` or the settings listeners, except the log texts the plan lists.
- **Compile classpath.** `result.addListener` needs `ListenableFuture` on the main compile classpath. The 2.9.1 module metadata lists `listenablefuture` in its API variant, so it is there.

## 4. Library facts (P-1)

Version 2.9.1 is in the cache again, so I read it with `javap`:
- `enqueueUniquePeriodicWork` sends only `UPDATE` to `WorkerUpdater`; every other policy takes the continuation path.
- In the updater, the periodic check (offset 183) comes before the `CANCELLED` check (offset 202). A one-time entry therefore fails in every state, and the failure is delivered through `OperationImpl.markState`.
- The `copy$default` mask in the update transaction is `4447229`, as the plan states.
- `EnqueueRunnable` runs `CancelWorkRunnable.forName` and then deletes the entries.
- `initializeTestWorkManager(context, config)` uses the legacy synchronous mode, and the serial executor drains on the calling thread.

**Would a wrong fact be detected?** Yes, for everything the harness can reach. The five probes check the id, generation, `lastEnqueueTime`, `periodCount`, the failure through the `Operation`, the replacement, the cancelled case and the listener's timing, all before any production edit. "A running worker is not stopped" cannot be reached in the harness. The plan says so and does not claim it as tested.

## 5. Tests and failure injections

- **Seeds.** S1 repeats today's boot request (`WorkManagerScheduler.kt:273-281`) and S2 repeats what `:180-197` registers for -1. Each seed's type and state are asserted as preconditions.
- **Red tests.** I followed all 23 through the scheduler at `HEAD`. Each fails at the labelled assertion. T13 to T15 fail because no "not re-registered" line exists.
- **Guards.** The 7 guards pass at `HEAD`.
- **Consecutive stubs.** Each gate is read once by the first pass and once by the fallback, so `thenReturn(open, closed)` closes the gate where the test intends.
- **Timed waits.** None. The worker-thread barrier waits for a completion.
- **Reflective reads.** They fail loudly: a missing member throws, and a missing spec fails `isNotNull`.
- **Failing sets.** I derived all eight from the test text before comparing. All agree with table 4.8:

| Id | My set | Count |
|----|--------|-------|
| M-1 | T1 to T3, T7 to T10, T19 to T22 | 11 |
| M-2 | T4 to T9, T13 to T15 | 9 |
| M-3 | T1, T7 to T9 | 4 |
| M-4 | T16 to T23 | 8 |
| M-5 | T17, T20 | 2 |
| M-6 | T18, T21 to T23 | 4 |
| M-7 | T13 to T15 | 3 |
| M-8 | T2, T3 | 2 |

The 4.8 recovery command was tested on a destroyed scheduler file. Both blobs and both SHA-256 values came back.

## 6. Self-test rows re-run

| Row | Result |
|-----|--------|
| 14.1, 14.2, 14.3, 14.4 | As stated (section 2). Not repeated: the bad-argument and wrong-diff cases of 14.4 |
| 14.5 | Recovery command only, as stated. The scratch compile was not repeated |
| 14.6 | As stated, on my own sample log |
| 14.7 | JUnit XML written from my own sets: ten of ten match. A missing failure and a wrong set each give exit 1. The D12 forms were not repeated |
| 14.8 | My own database with rows only in the WAL: the full copy reads correctly and the `output` text is not printed. A missing or empty WAL reads as all zeros with `exit=0` and `content-trigger-nonterminal=0`, which the positive control rejects. An empty folder gives exit 1 |
| 14.9, 14.11 | As stated: `640 1450`, `checked=2 h`, no CR left; `exit=124` |
| 14.13 | In part: ancestor, scheduler difference, blobs, count and free names as stated |
| 14.16 | As stated: two files, 30 tests, `boot` exit 1. The mail search gives 1 when clean and 0 on a bad file |

## 7. Steps, decision table, device check, criterion map

- **Steps.** I found no file read before it is written. Exit codes are taken from commands that write to files, not from pipelines. Full gates are run and waited for as AC-18 asks. No step calls `diff` or `cmp`.
- **Decision table.** No row lets the developer change a floor, an existing test, the manifest, `app/build.gradle` or the contract. Row D3 is exact: one line and two blobs, both confirmed. Row D20 follows ruling 81.
- **Section 9.**
  - The database is read from `no_backup`, and that folder is listed first rather than assumed.
  - The positive control, the file count and the two agreeing copies together stop a copy without its WAL from reading as "no regular backup".
  - The reader selects only the columns it prints, and the copies are deleted after each read.
  - The labels used in step (iii) exist in `strings.xml`, and the interval map equals `arrays.xml`.
  - `MSYS_NO_PATHCONV=1` is set only on `adb` commands with a device path. No wait exceeds 540 s. Unobserved outcomes are recorded as "not run".
- **Conformance.** Every K-1 clause and "Affected here" item, AC-1 to AC-21, IC-1 and IC-2 map to code and to a step that can fail, or to a named reader (AC-16, AC-17).

## 8. Blockers

None.

## 9. Observations

- **O-1 (2.4 item 9 and risk R4: the stated end of the race is wrong for one case).** R4 says a backup wrongly left registered after auto backup was switched off lasts "until the next settings event or boot". A boot does not end it: `App.setBroadcastReceiversEnabled(false)` disables `BootReceiver` when auto backup is off (`App.java`, `enableOrDisableComponent`), and `BackupWorker` does not check the auto-backup setting. The next settings event or app update ends it. The race is as narrow as the plan says, so the design stands. Suggested text for R4 and for the PO-D story (ruling 82): "until the next settings event or app update; a boot ends it only for 'Never'".
- **O-2 (I2 step 2: one probe line can be missing from the evidence).** `grep -E '^P-(1a|1b|1c|3) '` misses the first line of the captured output when it follows `<system-out><![CDATA[` on the same line. Checked on a constructed sample: one of two lines was found. The probe's verdict comes from its assertions, so nothing passes falsely. Better: `grep -ohE 'P-(1a|1b|1c|3) .*'`. A missing first line is not a stop.
- **O-3 (section 9, DB: file sizes are not compared).** `copied` counts files, so an empty or cut-off WAL copy counts as copied. The positive control catches this unless the main file already holds the content trigger's row from an earlier checkpoint. A wrong reading would then need the same fault in both copies, and the log lines each step also requires would still have to be right. Cheap addition: compare each copied file's size with the size in `ls.txt`.
- **O-4 (I0 step 2: "and nothing else").** Ruling 83 allows a small test story before U-071, and ruling 80 adds a maintenance commit. The `-- app` log may therefore show another closing commit. If S-3 and the anchor check pass, record the commit. It is not a stop.
- **O-5 (section 9, COLD).** The emulator is started directly after `emu kill`. If the old process still holds the virtual device, the start fails. Wait until the serial has gone from `adb devices` first. The effect is at most "not run".
- **O-6 (the SUCCEEDED seed).** If the barrier ever fails intermittently, it can pass in I2 and fail later as "precondition: the seed's state". That is a false stop under D14 or D18, not a false pass.

## 10. What I ran and what I could not check

**Ran:** read-only `git` commands; Python tools and a scratch git repository outside the repository; `javap` on scratch copies of the `work-runtime` and `work-testing` 2.9.1 classes. I read the story and the plan in full. Of the appendix I read Records 18, 25 and 26 only. I read the parts of the contract, the design and the neighbouring plans that bear on this story, but not CR-017 or the two bug files, whose content I took from the story and the plan.

**Not checked:**
- the compile on Gradle's classpath and the planner's scratch compile (I judged the code by reading; the first real compile is I2);
- the tests' and probes' run-time behaviour, and JaCoCo's numbers;
- Robolectric 4.18.1 and Truth 1.4.5;
- every device step and the real formats of `run-as … ls -l`, `uiautomator dump` and `dumpsys`;
- `CancelWorkRunnable` stopping a running worker, `TestScheduler` and the diagnostics worker (taken from the plan).

I did not read `app/build` or run Gradle, a test, a device or a network command. The only repository file written is this report.

## Phase Completion Report
---
story_id: "U-076"
phase: "plan-gate/plan-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-076/plan-review.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
---
