---
artifact_type: plan-review
story_id: "U-083"
gate_id: "plan-review"
checkpoint: "plan-gate"
verdict: "PASS"
agent: "Solution Architect (separate reviewer instance)"
timestamp: "2026-12-23T22:46:00Z"
iteration: 2
reviewed_artifact: "sdlc/artifacts/build/sprints/sprint-025/U-083/plan.md (blob 9a62a5b28f7973cac848581ec0310d5467675ace, Amendment A2, working tree)"
base_commit: "addddad1"
blockers: 0
observations: 8
---

# Plan Review: U-083 (plan iteration 1 with Amendment A2, second pass)

## Verdict: PASS

No blocker. One Should (F-1, the hand-over between two sessions), three Could, four observations. None changes a blob, a count or an expected set.
Every binding addition is planned so that a developer needs no decision of their own, and each new test tests what its addition asks for.
Rulings 171 (SC-8 to SC-11) are right on the facts.

**How it was checked.** The amended plan, the story and the source and test files named in the brief were read. In a scratch clone at `addddad1` outside the repository (folder guard) I ran the plan's own tool, extracted from section 3.3.
WorkManager and work-testing 2.9.1 were read with `javap`. A 20-line Java program checked one point on interrupts (F-2). No Gradle, test, device or network.

## Findings

| # | Severity | Where | Finding | Suggested correction |
|---|----------|-------|---------|----------------------|
| F-1 | **Should** | Section 9, lines 2573-2575 | "A second if the first gets long" names safe stopping points, but no trigger for stopping, nothing the first session must leave in writing, and an incomplete resume check. For a stop after I0 or I2 the check says only "no commit under `app` since `START`"; neither state of the tree is verified, and nothing says how to find the next injection. `C0`, `T0`, `S0` and the outcomes of P-1 and P-2 reach the implementation log only at I5 step 5 | Name one default hand-over point (after I3, or after a finished injection) and when to take it. Before stopping, the first session writes into `implementation-log.md`: last finished step, `START`, `C0`, `T0`, `S0`, next step. The second session first runs `$U83 text start` (stopped after I0) or `$U83 text end` (after I2), or `clean` (after I3), each with 0 mismatches or `clean=yes`; in I4 the next injection is the first id of table 4.8 without a `verdict: detected` entry in `$ML` |
| F-2 | Could | N-1, `CallerThread.end()`, lines 935-939; 4.8, line 2066 | Under M-A29 the thread does **not** end after the interrupt. The mutated loop reads twice (`REGULAR`, `INCOMING`), `failureOf` swallows the interrupt, and the second read waits again (reproduced with a small program). `end()` gives up after 10 s, so the run takes 20 s, within the plan's "at most 20 s", and one blocked thread stays until the test JVM ends. It is harmless: it holds the stand-in, not the real WorkManager, and Gradle 9.5.1's worker main calls `System.exit(0)` | One sentence below table 4.8. No change to the test text, which would change blobs |
| F-3 | Could | 9a, steps 5 and 6 | Step 3 can wait up to 22 minutes without a touch. If the emulator's screen has gone off, `am start` does not wake it, the UI dump lacks the label, and the step ends "not run". Never a false result, but a lost check. The earlier checks waited far less for the trigger | Before `am start` in steps 5 and 6: `"$ADB" -s $SER shell input keyevent KEYCODE_WAKEUP`. This is a key press, not a system setting |
| F-4 | Could | 8.4 heading (line 2536), Verdict (line 2779), completion report (line 2790) | They still say that SC-8 to SC-11 are "to be ruled". Ruling 171 has accepted them | Name ruling 171 in the three places |
| F-5 | Observation | Story front matter, `integration_contracts: []` | See item 7. Blocks nothing | Orchestrator: add `CNTR-MODERNIZATION-004` |
| F-6 | Observation | Story, Implementation Notes ("Planned size") | Still 25 tests, 17 injections and 22 runs, those of A1. The plan governs | Orchestrator: a dated note with 42, 29 and 34 |
| F-7 | Observation | `BackupScheduler.java:66` | After E-3 and E-11 the port's header names v5, while `scheduleRegular()` still cites "v4, Rule 4a". Not false: that rule came with v4 and is unchanged | None needed |
| F-8 | Observation | M-A22 | One edit removes both boot gates. T27 and T28 fail through the "degraded" gate, T30 through the "auto backup" gate, so each guard is still seen failing for its own reason | None |

## 1. Completeness against the binding additions

| Addition | Planned as | Judgement |
|----------|------------|-----------|
| Ruling 169, point 1 | G1, M-A21 | **Met.** It holds a periodic `REGULAR` run in `RUNNING`, calls `scheduleBootup()`, and asserts the same id, `RUNNING` and "not stopped". Generation + 1 proves that the `UPDATE` reached the entry, so the test cannot pass because nothing happened. In the bytecode, `updateWorkImpl` skips the schedulers' cancel and the new scheduling while `Processor.isEnqueued(id)` is true, and a finished period is resolved by id |
| Point 2, delays | G2 to G6, M-A25, M-A26 | **Met.** 0 ms after `scheduleRegular()`, also through the fallback; 60 000 ms over all three seed states |
| Point 2, no blocking read | G7, G8, S12; M-A27 to M-A29 | **Met.** See below |
| Point 3, SR-2 | 2.2 (Q3, Q6), R13, SC-8 | **Met.** "Closed or stated" is what the ruling asks. BUG-043 already records the "Never" case and says that it is not U-083's work |
| Point 4, guards T24 to T30 | M-A21 to M-A24 | **Met.** All seven are broken |
| U-081 F-1, Q-1 | R13 to R18, M-A18, M-A19 | **Met,** see the matrix |
| U-077 F-3 | A1 to A4, M-A20 | **Met.** The method has two conditions; both sides of each are tested, with the boundary 0 |
| U-076 R-10 | E-11 | **Met.** Both omitted conditions are there and agree with the contract's `scheduleBootup()` block and Rule 4 |

**The three "caller does not wait" tests.** An open Guava `SettableFuture` stands for the result; a stand-in set with `setDelegate` returns it, for G7 and G8 through a mocked `Operation`. The production call runs on a second thread, and the test waits for it at most 10 s.
If the code blocked, the test would fail with "still waiting after 10 s"; it would not hang. `end()` adds at most 10 s (F-2). In G8 the failed `UPDATE` is completed on that second thread, so the listener and its enqueue run there, as on WorkManager's task thread.

**Attempt 0 is covered,** by iteration 1's tests and one new one:

| | Off, 0 | Off, 4 and 10 | On, 0 | On, 4 and 10 |
|---|---|---|---|---|
| `INCOMING` | R1 `autoBackupOff_startingIncoming_endsAtOnce` | R13 | R11 `autoBackupOn_startingIncoming_backsUp` | R15 |
| `REGULAR` | R2 `autoBackupOff_startingRegular_endsAtOnce` | R14 | R12 `autoBackupOn_startingRegular_backsUp` | R16 |
| `MANUAL` | R8 `autoBackupOff_startingManualBackup_backsUp` | R17 | R18 (new) | R18 |

## 2. The injections

I derived the sets of all 29 from the test and production text; all equal the plan's. The three asked for:

- **M-A18 (QA's fault).** The refusal stands below E-8's rule and applies when `isBackground()` and attempt >= 4. With auto backup off, R13 and R14 end at the rule first and pass. With it on, attempt 4 returns a failure: R15 and R16 fail at "Result at attempt 4". `MANUAL` is not a background type, so R17 and R18 pass; R7 runs at attempt 0. **Set: R15, R16.**
- **M-A21.** `cancelAll()` ends the entry, and the `UPDATE` over a cancelled periodic entry inserts a new id: G1, T1 and T31 fail on the id. `CONTENT_TRIGGER` is cancelled: T29 fails on the state. The boot-over-seed tests still reach the fallback, because the type check comes before the state check. **Set: G1, T1, T29, T31.**
- **M-A22.** T27: a job is returned while degraded. T28: "Never" is reached, null is returned as expected, but the entry is now `CANCELLED`. T30: a job is returned with auto backup off. The fallback-gate tests use `scheduleRegular()`. **Set: T27, T28, T30.**

**The old injections with the 17 new tests.** Additions needed and present: S12 in M-A3 and M-A14; A3, A4 in M-A7; R13, R14 in M-A8, M-A10 and M-A11; R14 in M-A9; R17 in M-A10; R15, R16 in M-A12; R15 to R18 in M-A16. S12 rightly passes under M-A1, M-A2, M-A4, M-A5, M-A13 and M-A15.
M-A6 stays A1 only, and M-A17 runs only the foreground class. Every new test except S8 is hit, which AC-13 allows.

## 3. Consistency

- **Replayed in the scratch clone:** `text start` 0 mismatches at `addddad1`; the four new files, `text red`, ten edits, `text noset`, E-10 and `text end` all with 0; the numstat of section 3 (`5 2`, `23 7`, `42 3`, `9 0`). All 29 injections find their text once and give the blob of table 4.8. The tool's own blob is `4fdf1cbc…`.
- **Counts:** 12 + 18 + 4 + 8 = 42 tests; 13 red (S1, S2, S5, S7, S11, S12, R1 to R4, R13, R14, A1); 928 + 42 = 970, counted on the end tree; 2 + 3 + 29 = 34 runs. They agree in the amendment table, I0 to I5, 5.1, 5.3, D5, 9 and the completion report. The case counts 55, 74 and 98 are right.
- **Stale figures:** 953, 25, 17 and 22 stand only in A1's section, SC-4 and rows S1 to S21, each marked as of its time. "v4" stands only in the old texts of E-3 and E-11.
- **Tool and steps:** the modes, class lists and target files of `inj` agree with the tool's. D11 and D15 contradict no older row; D11 keeps ruling 81.
- **Criterion map:** AC-1 to AC-17, IC-1 to IC-3, P-1 to P-5 and the binding additions each have a step.

## 4. Executability

One session is realistic: U-081 completed the same protocol with 17 injections in one session, at about a minute a run. The stop rules are defined: D8 to D12 inside the injections, D9 for a cut-off run, D11 for a refusal.
`inj` restores before it judges, so a stop never leaves a fault in the tree unless the process dies, and the recovery note covers that. What is missing concerns the second session only: F-1.

## 5. The newer rules

| Rule | Present | Judgement |
|------|---------|-----------|
| No refresh or write of the verification file; a refusal ends the session; the false alarm | 4.0, D11, 9 | Clear; `ref` does not match `SandboxTestRunner.java:403` |
| Work folder from the brief | 4.0, 9 | Clear; without one: ask, start nothing |
| Hooks change the story and the sprint plan | 4.0, D15, 9 | Clear; no `git status` of the plan covers those paths |
| APK not byte-reproducible | 4.0, I5 step 2, 9a step 1 | Consistent: one saved file, tied to the code by blobs |
| `sync` and a wait | 9a, steps 1 and 7 | Present after the install and before a shutdown |
| Filtered log extract | 9a, "Record" | Present, with a reading before it is copied |
| Third-party setting, schedules, restore | 9a, state table, steps 2 and 6 | Third-party integration and the regular schedule are not changed; auto backup and the incoming schedule are put back, and the step is not complete until both are |

Every step of 9a can be done with `adb` and the app's screens, without a password and without a system setting. See F-3 for the screen.

## 6. Risk of the first Robolectric run

In falling order of risk; I expect all of them to pass.

| Tests | Why |
|-------|-----|
| G1 | The longest chain of facts that were only read: a held run, a real `UPDATE` over it, then the end of an updated run. A failure could also be a real fault of the shipped code |
| S5, S6, S7 | First tests to hold a run in `RUNNING`; they need the worker on its own thread and the task executor on the caller's. U-076's tests already use the same barrier for short runs |
| G7, G8, S12 | First use of the stand-in from a second thread, with results that stay open |
| A1, A2 (then A3, A4) | First tests to drive the real `App` handler: Hilt injection, the subscription on `Main.immediate`, the paused looper |

R13 to R18 and G2 to G6 are low risk; they repeat paths that existing tests run. **D6 stops the build cleanly in every case:** any mismatch of the red run is a stop, it forbids adjusting a test, label, wait or expectation, it adds no seam, and it says that a failing guard may be a real fault. The tool also compares the message, so a failure for another reason does not pass as red. D7 does the same for the later runs.

## 7. The story's front matter

`integration_contracts` is read by the framework's opening check `contracts_approved` (AMP 1.9.0, `lib/engine/bookend-executor.mjs`, line 398). An empty list passes without checking anything; a listed contract must exist and be `approved`.
CNTR-MODERNIZATION-004 is approved, so filling the field would pass and make the check real. The empty field blocks neither the build nor the close. Ruling 137 accepted the change, and it has not been made (F-5).

## Not checked

- That the new code compiles: taken from the plan's S22, not repeated. No test, Gradle task or device command was run.
- The tool's 30 message patterns against real Truth output (the plan's S26); I read them against the labels only.
- Coverage figures; the labels on the real screen; WorkManager 2.12.0.

## Pass 1 (2026-12-22)

Verdict PASS on plan iteration 1 (base commit `6df7393f`): 0 blockers, 5 observations (O-1 to O-5).
Amendment A1 took up all five; the full report is in this file's history at `addddad1`.
