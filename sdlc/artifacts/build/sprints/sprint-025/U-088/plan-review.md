---
artifact_type: plan-review
story_id: "U-088"
gate_id: "plan-review"
checkpoint: "plan-gate"
verdict: "PASS"
agent: "Solution Architect (separate reviewer instance)"
timestamp: "2026-12-26T09:49:00Z"
iteration: 2
reviewed_artifact: "sdlc/artifacts/build/sprints/sprint-025/U-088/plan.md (blob 817d5090a69eff3c9022385089df5bea172a7dff, 4480 lines, iteration 1 with Amendment A1, working tree; tool 36f0258c0b27e45da08403633f5e752358f13ea2)"
base_commit: "44c94c51"
blockers: 0
shoulds: 1
coulds: 3
observations: 4
---

# Plan Review: U-088 (pass 2, plan with Amendment A1)

## Verdict: PASS

No Blocker. One Should, three Coulds, four Observations; none holds up the build.

- **Both Blockers of pass 1 are cured,** and so are both Shoulds and the four Coulds.
- **Everything new holds.** The edits apply, every blob is the stated one for both states of BUG-057's part, everything compiles, and the three new sets (M-34, M-35, M-36) and the new last line of K1 and K2 come out as the tool expects by my own derivation.
- **The repeat now works as written.** I ran the "Repeat" commands of I0 and I4 and an injection's repeat with the plan's own helper block against a stand-in for Gradle: the tests run again, the `-r2` files are written, and the first run's files stay byte for byte.
- **The one Should (S-3) is a clause in the decision table:** in a run that row D16 covers, the tool also prints `BAD` and `DOES NOT MATCH`, which row D6 answers with a stop.

Nothing of this was run as a test of the app.

## How it was checked

**Read:** the whole difference between the two plan blobs (`git diff --no-index`, 185 places, 555 lines added and 341 removed), so every changed line of the plan and of its tool; ruling 224 in the story's notes; the amended comments once more in the files the tool writes.

**Run, in a second fresh clone of `44c94c51` outside the repository (no Gradle, no network, no device, no test of the app):**

| What | Result |
|---|---|
| The tool taken out of the amended plan by I0's command; `state start`, `tests`, `stub`, `fix`, `b57tests`, `b57fix`, `pristine`; each of the 44 faults applied and restored | Blob of the tool `36f0258c…`; 24 lines `ok` at the start; every step `ok`; 44 times `APPLIED` and `RESTORED`; 1163 `@Test` after `fix`, 1164 at the end |
| The same with `PART_B57 = False`, from `fixed` | `pristine` `ok`; the 41 faults that stay applied and restored with the blobs of `INJECTED['without']`; `MB-1`, `R-49-14`, `R-49-16` refused by the tool |
| The numstat pairs after `stub`, after `fix`, at the end | Those of section 4 (`75 0`, `174 2` and `180 2` for `BackupWorker.kt`; `44 0` and `45 0` for `DataTypePreferences.java`; `8 5` for `MailTransport.java`) |
| I6's fifteen searches, the four pairs, count A | 2, 1, 1, 3, 3, 3, 1, 2, 2, 6, 1, 2, 1; 1 and 2; `19 3`, `8 5`, `3 2`, `43 1`; 10, 12, 20, 5, 1 |
| The five blobs of start condition C2, by I0's command | Equal to the five the plan states |
| **Compiled** (a helper instance under my brief; JDK 25, Kotlin 2.4.21, as in pass 1) | No error: main and tests of the end state; main and the seven test files of `stub`; the tests of `b57tests` on `fixed`; the whole of both modules and of the test tree in the three states; each of the 44 injected files. The app's Java files, the injected ones included, also with `-Werror -Xlint:unchecked`: no message. M-34, M-35 and M-36: no warning |
| Line tables and JaCoCo 0.8.16's analyser on the classes before and after A1 | Every count equal to pass 1's; the multiset of the source texts of `BackupWorker.kt`'s lines with code is the same; apart from constant-pool indices the bytecode of the ten classes that changed is the same |
| **The plan's helper block of section 7.0, taken out of the plan by a script, with a stand-in for `./gradlew`** that writes made-up result files and a made-up coverage report (in the scratch clone only) | Section 2 below |

## 1. Pass 1, point by point

| Point of pass 1 | State | Seen where |
|---|---|---|
| **B-1 (a)** row 9 and what is handed to U-089 | **Cured** | Section 11 no longer proposes texts and points to CR-025; hand-over 1 gives "gone through" as "of a pass that ended without another failure" and both things about the record after a second pass |
| **B-1 (b)** the comment of `backupCursors` | **Cured** | "A pass in which a kind was refused never ends in success", with the one case in which a run can. True of the code: after a refusal a pass ends by `endRefused`, by another exception or by a cancellation |
| **B-1 (c)** "for the rest of the run", three places | **Cured** | "for the rest of the pass" in U-13, U-14 and the port's javadoc; "any other failure ends the pass". The old words are left in one place of the plan, where it quotes the contract's own example comment |
| **B-1 (d)** the filter's javadoc | **Cured** | "cut so that it has at most that many and ends in an ellipsis; no surrogate pair is split"; the two stated limits of the user name stand in it |
| **B-1 (e)** the comment of `BackupAttempt` | **Cured** | "when a pass that ended without another failure queried it"; "after a second pass … those of the second pass alone". The five field comments say "the last pass". Checked against `begin`, `beginPass`, `endPass`: true, also when the token cannot be renewed (no second pass begins, the first pass's values stay) |
| **B-2** the repeat of rows D5 and D16 | **Cured** | Each step has a "Repeat" command; `BASE`; `newm` and `pris` refuse after a failed run. Followed by hand and run: section 2 |
| S-1 the screen tests' wait | Cured | `3 * TURN_LIMIT_MS`; the message reads "… has ended within 30000 ms"; `NEVER_ENDS` follows in RED, M-1 and M-15; row D11 names the text |
| S-2 AC-2's count | Cured | The last line of K1 and K2 and injection M-36: section 3 |
| C-1 the totals | Taken | The totals of pass 1's count, now a stop row (O-1) |
| C-2, C-4 | Taken | Row D11; `NOT_THE_TYPE = 'MailException: <none>'` |
| C-3 two more injections | Taken | M-34 and M-35: section 3 |
| O-1 to O-7 | Stated or noted | The head, 3.2, 3.7, section 6, hand-over 1 |

**Searched in the amended plan and in the tool's texts** for "never", "rest of the run", "this attempt", "gone through", "inside a character", "cut to 200", "ends the run", "such a run", "refused attempt": every hit read. What is left says something true (a cancelled run "ends the run as a cancellation"; "what this attempt did"; "a mark that this attempt writes itself"), is a quotation of the first text or of the contract, or is the one sentence of C-5.

## 2. The repeat, followed and run

The clone stood in the end state. The stand-in for Gradle failed the first run with the known timing fault alone and passed the second.

| Step | First run with the timing fault | The "Repeat" command |
|---|---|---|
| I0 | `failed tests: 1 \| only the known timing fault: row D16`; `no coverage: the run of I0 did not pass`; one evidence file, `I0-gate.txt` | Runs the gate alone; writes `I0-r2-gate.txt`, `I0-r2-coverage.txt`, `I0-r2-missed.txt`; `I0-gate.txt` has the same blob before and after. With `BASE=I0-r2` the later `newm` reads the `-r2` baseline |
| I4 (I2 has the same form without `pris`) | `BAD Gradle ended with ['exit=1']`, `RESULT run=FINAL cases=102 expected-failures=0 DOES NOT MATCH`, `judge-exit=1`; then the line that names row D16; `cov` and `pris` refuse, `newm` is not reached | `u state final` first, no edit step; the tests run again; `RESULT … matches`; the three coverage files with `-r2`; `RESULT newmissed none beyond the expected`; `pristine-exit=0`; `I4-suite.txt` unchanged |
| I1, I3 | — | The same form with `u state stub` and `u state b57tests` (read, not run: the clone was in the end state) |
| I6 | — | The same form as I4's, with `GATE` (read) |
| An injection | `inj M-34`: `APPLIED`, `RESTORED`, `restore-exit=0`, `RESULT run=M-34 cases=62 expected-failures=1 matches` | `inj M-34 M-34-r2`: applied and restored again; `M-34-r2.txt` written; `M-34.txt` unchanged; the session's check takes the later of the two lines |

- **After a failed test task** `cov`, `newm` and `pris` each print one line and do nothing; no traceback, no stale file read.
- **No injection before the pristine copies:** `pris` is the only caller of `u pristine`, and it refuses after a failed run.
- **The tool's judging on made-up results:** RED 72 and 39, B57-RED 30 and 3, M-1 62 and 20, M-15 62 and 10, M-33 62 and 21, M-34 62 and 1, M-35 62 and 1, M-36 62 and 2, each `matches`; a run of M-35 in which the guard passes gives `DOES NOT MATCH`. That shows the tool agrees with its own tables, not that the app does.

## 3. What changed with the cures

**The new last line of K1 and K2** (derived by me): the fixture now gives the worker a progress updater that records each publication with the state `BACKUP` and hands it on to the test library's updater, so a publication still returns at once. The worker publishes after each stored message: `1 of 5 SMS`; the refusal takes two rows from the five; `2 of 3 MMS`; `3 of 3 CALLLOG`. The expected text is right. On the version that does nothing both tests still fail at their first line, so the red labels and messages stand.

**The three new sets, each derived as a full set over the five classes:**

| Id | The fault | Fails, and only these | Equal |
|---|---|---|---|
| M-34 | The loop's catch without `rethrowIfCancelled` | W14, at "marks after a refusal in a cancelled run", `[SMS]`: the refusal is noted and marked, the loop ends, and `endRefused`'s check ends the run as a cancellation, so the line before it passes | yes |
| M-35 | The cut without the look for a high surrogate | X10, at its second line, `200 true false`; its first line passes (the 199th unit is a low surrogate there) | yes |
| M-36 | The count is not reduced | K1 and K2, at the new line, `2 of 5 MMS`; every line before it passes | yes |

No other test of the five classes meets a refusal in a cancelled run, cuts a text of surrogate pairs, or reads a published count. Truth prints all three pairs in full.

**No earlier set changes.** In every earlier injection under which K1 or K2 fails, it fails at a line before the new one (the server's messages, the end, or what was left), with the fragment the tool had. In every earlier injection under which they pass, the published counts are those of the complete change. W13 still reaches `endRefused` in a cancelled job: the new updater answers at once, like the library's default.

**The changed wait:** S5 names the new message at `stub`, under M-1 and under M-15, through one constant; it waits 30 s there.

**The red run and the counts:** 39 of 72 and 3 of 30 as before; 62 cases and 1, 1 and 2 failures for the new runs; 36 and 1 injections and 7 runs again are 44.

**Coverage:** A1 changes comments, one javadoc and test classes whose names all hold "Test" (the one new class file is `RefusedTestAttempt$worker$2$1`). The line tables and the analyser's counts are those of pass 1, so the totals the plan now states are right: `service` 1759 and 1761 with 160 missed, `mail.transport` 410 with 42, `preferences` 601, `service.exception` 24, `activity` 1037; and the eight `FILE` lines of I0.

**The session plan:** 17, 17 and 16 runs (1 to 17: I0 to I4 and M-1 to M-12; 18 to 34: M-13 to M-29; 35 to 50: M-30 to M-36, MB-1, the seven runs again, I6); 45 without the part. The checks ask for twelve and for 29 lines.

## Should

**S-3 (new). Rows D6 and D16 both answer a run with the known timing fault, and differently** (section 9; seen in the dry run of section 2).

At I2, I4 and I6 a run whose only failed test is the timing fault makes the tool print `BAD Gradle ended with ['exit=1']`, `RESULT … DOES NOT MATCH` and `judge-exit=1`, because Gradle's exit is 1 where no failure is expected. Row D6: "The tool prints `BAD`, or one of its commands fails: stop and report. Nothing else runs." Row D16: the step's "Repeat" command, once. Row D2 has the words "Except in D5 and D16"; row D6 has not. The same holds for row D5. The tool's own next line names row D16, so a developer will most likely take it; the table should not leave that to the developer. By the stated rate, one of these three runs meets the fault in about half of all builds.

The amendment should add to row D6: "except the judge's lines of a run that row D5 or row D16 covers", and to rows D5 and D16 that the judge then prints `BAD Gradle ended with` and `DOES NOT MATCH`.

## Coulds

- **C-5.** Section 14, "Reliability": "after any other error it ends before another call on a transport" is said of the run; after a refused XOAUTH2 login with a renewed token the run goes on with a second pass on a new transport. "The pass ends" is true. The same table's "one function ends a refused attempt" means a pass.
- **C-6.** Row D11's "one of the new classes takes more than 60 s" stands behind "in a run that must pass". In RED, M-1 and M-15 the screen class takes about 40 to 45 s by the times of its model (a start of 5 to 9 s, the 30 s of S5, the rest under 3 s). The row could say that the 60 s do not hold for those three runs.
- **C-7.** I6 expects the four pairs as "`3 2`, `43 1`, `19 3` and `8 5`". Git prints them in the order of the paths: `19 3`, `8 5`, `3 2`, `43 1`. The paragraph could give that order, or name each file.

## Observations

- **O-1.** The totals and `lines=` figures are now stop rows (D9) and rest on my count with JaCoCo's analyser on plain compiler output, not on the class folders the Gradle task reads. The same method gives the last gate's own figures for the state before the change (`BackupWorker.kt` 200, `K9MailTransport.java` 247, `ScriptedImapServer.kt` 77, the five package totals), which is what the prediction rests on.
- **O-2.** `known` now reads the results of the last run, whichever it was; it stands right behind `save` in every step, so nothing can come between.
- **O-3.** The stand-in's coverage report showed `newm` printing "none beyond the expected" for made-up lines; that says nothing about the app's coverage.
- **O-4.** The plan's own timestamp for A1 is later than this review's clock; the blob is the one named above.

## Not verified (pass 2)

- **No test of the app was run, by me or by anybody.** The three new sets and the new line are derived by reading, now by the planner and by me.
- **The 41 earlier sets were not derived again.** I checked that the new line of K1 and K2 and the new updater change none of them, and that only two fragments of the tool changed.
- **Truth was not run on the three new pairs;** that it prints them in full is reckoned from its rule (no 60 characters to hide).
- **The repeats of I1, I2, I3 and I6** were read, not run (the dry run's clone stood in the end state); those of I0, I4 and an injection were run with a stand-in for Gradle.
- **Gradle's own compile,** as in pass 1.
- **The sets for the state without BUG-057's part:** blobs only, as in pass 1.
- **The plan's sections on the screen after a second tap, the rotation, the device step's log lines, and the contracts' texts:** the other gates'. I read none of their artifacts, in either round.

## Artifacts Consulted (pass 2)

| Artifact | Path | Purpose |
|---|---|---|
| The amended plan: every line that differs from the first text; the helper block and the steps of section 7; section 9 | `sdlc/artifacts/build/sprints/sprint-025/U-088/plan.md` | The reviewed artifact |
| Story U-088, ruling 224 | `sdlc/artifacts/build/sprints/sprint-025/U-088-a-refused-message-holds-back-only-its-own-kind-and-the-owner-is-told.md` | What was ruled on pass 1's findings |
| `BackupWorker.kt`, `MailTransport.java`, `DataTypePreferences.java`, `MessageRefusedException.java`, `RefusedKindsTest.kt`, `RefusedBackupResultTest.kt`, `RefusedBackupScreenTest.kt`, `RefusalTextTest.kt` as the amended tool writes them | `app/src/main/java/com/zegoggles/smssync/`, `app/src/test/java/com/zegoggles/smssync/` | The cured comments against the code; the new assertion and its fixture |
| `sanitize.py`, `jacoco_pkgs.py` | `sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools/` | Used by the helper block in the dry run |
| The five documents of start condition C2 (their blobs only) | `sdlc/artifacts/design/contracts/`, `sdlc/artifacts/design/modernization/` | C2's check |
| The class files of the last build and the jars of the Gradle cache (read only) | `app/build`, `k9mail-vendored/build`, the cache | The compiles and the line counts |

## Phase Completion Report (pass 2)
---
story_id: "U-088"
phase: "plan-gate/plan-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-088/plan-review.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "Pass 2 on the plan with Amendment A1 (blob 817d5090…, tool 36f0258c…). Both Blockers of pass 1 are cured (the sentences and comments say 'pass' and 'in a pass that ended without another failure'; each step has its repeat as a command), and so are its Shoulds and Coulds. All blobs, the numstat pairs, the 44 injected states for both states of BUG-057's part, CR-025's fifteen searches and the five blobs of C2 confirmed in a fresh clone of 44c94c51; main, tests, the red-run states and all 44 injected files compile; line tables and JaCoCo's counts unchanged. M-34, M-35, M-36 and the new last line of K1 and K2 derived as full sets, equal to the tool's; no earlier set changes. The repeat commands of I0, I4 and an injection run with the plan's helper block and a stand-in for Gradle: the first run's files stay. One Should (rows D6 and D16 answer the same run differently), three Coulds, four Observations. No Gradle, no test of the app."
---

# Pass 1 (plan blob `f29fe1f8…`, tool `939b90be…`): the first round's text, as it was written

## Verdict of pass 1: FAIL

Two Blockers, two Shoulds, four Coulds, seven Observations. Both Blockers are cured by words and commands; neither touches the design, the loop or a test's logic.

- **The plan's code and tests stand.** Every edit applies, every blob is the one the tool states (both states of BUG-057's part), everything compiles, and I found no criterion of the story that the planned code misses.
- **Every expected set is the one I derive.** The red run (39 of 72), the complete change (0 failures), the red run of BUG-057's part (3 of 30) and all 41 injections and runs again come out as the tool expects, test by test and fragment by fragment. Nothing of that was run as a test of the app.
- **B-1 (known, ruling 223; confirmed and widened by reading):** sentences of the plan and comments of the planned code say more than the code does. IC-6 asks that the comments are true, and the comments are in the tool's blobs.
- **B-2:** the repeat that rows D16 and D5 order ("the same step once more, its files named with `-r2`") cannot be done with the steps as written. At I2 and I4 a literal repeat does not run the tests again and writes over the first run's evidence. By the stated rate of the known timing fault, one of the four whole-suite runs meets it in more than half of all builds.

## How it was checked

**Read in full:** the plan (all 4266 lines); the story with rulings 221 to 223 and its two addenda; the gates' common ground; BUG-049's plan review as the form. **Read at `44c94c51` and in the plan's end state:** `BackupWorker.kt`, `WorkerCancellation.kt`, `WorkerRetry.kt`, `BackupCursors.java`, `BulkFetcher.java`, `DataTypePreferences.java`; `K9MailTransport.java` (the port's operations, the store delegate, the folder's creation and opening), `MailException.java`, `RequiresLoginException.java`; `ImapFolder.java` (open, append, the search for the id, the I/O handler), `ImapResponseParser.java` (`:95-200`), `Commands.java`; `MainViewModel.kt` (`:120-330`), `StatusPreference.java` (`:388-470`), `State.java`; `HeaderGenerator.java`, `DataType.java`; `app/build.gradle` (lint, the coverage block), `build.gradle` (the test forks), `app/lint.xml`. **Fixtures and tests read:** `LateVisibleSmsFixtures.kt`, `BackupTurnFixtures.kt`, `ScriptedImapServer.kt`, `RetryCapFixtures.kt`, `WorkerLogs.kt`, `SmsBinaryColumnFixtures.kt` (all in full); `RefusedAppendTest.kt` (end state, in full), `HungConnectionTest.kt` (`:60-275`, `:284-490`), `FinishedRunScreenTest.kt` (`:60-273`), `BackupWorkerLoopCancellationTest.kt` (`:60-190`); parts of `SmsRecordOverlapTest.kt`, `SmsBinaryColumnTest.kt`, `SmsShortReadTest.kt`, `BackupWorkerRetryCapTest.kt`, `BackupsWaitTest.kt`, `LateVisibleSmsBackupTest.kt`. **Read in part:** CR-025 (its three rounds, "Against the plan's proposed texts", hand-over 1); BUG-049's and BUG-045's evidence and BUG-045's code review (the wait of the screen tests).

**Run, in a fresh clone of `44c94c51` outside the repository (no Gradle, no network, no device, no test of the app):**

| What | Result |
|---|---|
| The tool taken out of the plan by I0's command; `state start`; `tests`, `stub`, `fix`, `b57tests`, `b57fix`, `pristine`; each of the 41 faults applied and restored | Blob of the tool `939b90be…`; 24 lines `ok` at the start (7 `absent`); every step `ok`; all 41 `APPLIED` and `RESTORED`; 1163 `@Test` after `fix`, 1164 at the end |
| The same with `PART_B57 = False`, from the state `fixed` | `pristine` `ok`; the 38 faults that stay applied and restored with the blobs of `INJECTED['without']`; `MB-1`, `R-49-14`, `R-49-16` refused by the tool, as planned |
| The numstat pairs after `stub`, after `fix` and at the end | Those of section 4, all three lists |
| I6's fifteen searches on the end state | 2, 1, 1, 3, 3, 3, 1, 2, 2, 6, 1, 2, 1; 1 and 2 for BUG-057's part; nothing between the two markers |
| A second `fix` and a second `b57fix` on the end state (for B-2) | Exit 1, eleven and one `BAD` lines, nothing written |
| **Compiled** (by a helper instance under my brief): `javac` of JDK 25 (`-source 17 -target 17 -Xlint:unchecked`; the vendored module `-source 8`) and the Kotlin compiler 2.4.21 of the Gradle cache, against the class files of the last build, the dependency jars and a stand-in `R` with the two new ids | No error: the changed main files and the ten changed or new test files of the end state; the same for the state `stub` with its seven test files (so the red run compiles); the test files of `b57tests` on the main code of `fixed`; and the whole of both modules and of the test tree in those three states. No `unchecked` warning. Two "cast is redundant" warnings in `LateVisibleSmsBackupTest.kt`, which `HEAD` has too |
| Each of the 41 injected files compiled alone, in front of the end state's classes | No error, no compiler message |
| JaCoCo 0.8.16's analyser (no execution data, the gate's `*Test*` filter) on the classes before and after | Section 6 |
| Truth 1.4.5 on 37 pairs of expected and found value with the tool's fragments (a parallel instance, plain JVM) | 37 of 37 fragments found |
| The class files of work-runtime and work-testing 2.9.1 read (a parallel instance) | A retried work stays enqueued in the test library; `setProgress` returns at once when the test updater's future is done |

**How the sets were derived.** By reading the planned code, the injected text and the fixtures, never the plan's ledger. The red run and the complete change, all 48 new tests and the six changed ones: by me. The 41 injections and runs again: **all 41 as full sets** over the classes each run executes, none as "the named tests only". Six of them I traced in full myself (M-9, M-10, M-11, M-12, M-29, MB-1) and single tests of five more (M-1, M-3, M-4, M-5, M-16); the other 35 were traced in full by two parallel instances of this reviewer, which started from this review's reading and had no part in the plan.

**Not done:** see "Not verified".

## 1. The edits apply and compile

- **Every old text is found once.** The tool refuses otherwise, and it refused nowhere.
- **Every blob is the stated one:** the six states, the 38 and 41 injected states, the parser and the helper file.
- **Both states of the part.** With the part the end is `final` (`BackupWorker.kt` `65e26330…`), without it `fixed` (`75a92b3b…`).
- **The red runs compile.** The four new test classes compile against the version that does nothing; `CancelBeforeUploadTest.kt` compiles against `fixed`.
- **Not reproduced:** Gradle's own compile (`-Werror`, the boot classes of the Android plugin), Hilt's generated code, the resource compile. The two strings are well-formed XML by reading; `app/lint.xml` sets `MissingTranslation` to `ignore`, which closes the plan's "Not verified" 11 by reading.

## 2. The story's criteria, read in the planned code

Line numbers are those of `BackupWorker.kt` in the end state.

| Criterion | Where the code meets it | Result |
|---|---|---|
| AC-1 (a) to (e) | The typed catch around the upload (`:433-437`); the pass over a held-back kind (`:410`) | Met. Traced for K1 to K6: the refused message is offered once, no row behind it reaches the upload, the other kinds are stored |
| AC-2 | `holdBack` writes the mark only (`:487-492`); the calendar entry stands behind the `try` (`:439-442`) | Met by reading. **Its words on the count have no test (S-2)** |
| AC-3, rows 1 to 7 | One caught type; `RequiresLoginException` is no `MailException`; an unchecked exception passes every typed catch; `endRefused` asks first (`:514`) | Met |
| AC-4 (a) to (h) | `endRefused` (`:513-528`); the marks; `beginPass` (`:626`) | Met. AC-4's premise "nothing else failed" keeps the one case of B-1 outside the criterion |
| AC-5 | `Folder` throws the nested type at one place; one catch in `appendMessages`; `textToShow` | Met. The eight rows traced through the parser's code and the filter |
| AC-6 | `refusalData` (`:535-541`): three keys; the kinds from an `EnumMap`, so in the worker's order | Met. The size is the plan's probe, not mine |
| AC-7 (a) to (e) | `failureOf`; the row's branch and `refusedDetails` | Met by reading. The headline and the buttons are those of every error |
| AC-8 | R-2 to R-4, R-9 | Met. Every command the library sends on that test's way (connect, login, `LIST`, `STATUS`, `SELECT`, `NOOP`, `APPEND`, `UID SEARCH`) begins with one of the 31 words (read in `Commands.java`, `ImapConnection.java` and `ImapFolder.java`); the library's other commands were not listed by me |
| AC-9 | Section 4 below | Every injection is caught; every new test but X10 and W14 fails under one (C-3) |
| AC-10 | Section 5 below | Six places and, for the part, four; no other found |
| AC-11 | I0, I6 | The file list is inside "Affected Code" with rulings 222 (2) and (3) |
| IC-1, IC-2, IC-3 | One throw, one catch, one filter; three vendored files; `retryOrGiveUp` with a default third parameter | Met |
| IC-5 | `BackupAttempt`; `begin` only in `backUpAtItsTurn`; `endPass` at the three normal ends of a pass | Met. Its comment says more than it does (B-1 (e)) |
| **IC-6** | The planned comments | **Not met: B-1** |
| P-1 to P-7 | Sections 3.4, 3.1, 3.3, 3.2, 2.4 | Present. P-7's count of readers of the failure reason was not checked by me |
| Ruling 221 | The part of 3.7; no use of a transport outside `closingTransport`; the double passes `close()` on | Met |
| Ruling 222 | H-1; `queried()`; the nested public type; the 31 words; M-33 | Met |

**The loop, traced for the plan's table of cases:**

| Case | What the code does |
|---|---|
| A refusal in the first, a middle, the last kind | The catch notes and marks the kind; `currentItemsToSync` loses `count - position` rows; each later row of the kind passes the head check and `continue`; the other kinds are uploaded; `passEnded`, then `endRefused` |
| Known from an earlier run | `knownAtStart` is read once, after the wait for the turn; quiet at attempt 0: failure with the data; at attempt 1 and later: a retry |
| Then a connection error | The `MailException` leaves the loop; the result is the error's; the mark stays; `failedOtherwise` stays true |
| Then a refused login | `auth_failed`; with status 400 and a renewed token a second pass begins anew (B-1) |
| A cancel at the loop's head, at a passed-over row, at the part's check, in the catch, at `endRefused`, during an upload | A cancellation at each; in the catch without a mark. A cancel after the last check of a run without a refusal returns the result, as today |
| A second pass | `beginPass` forgets what the first pass noted; a refusal in it ends as in a first pass; a second pass without rows goes through its kinds |
| A limit per backup | A kind the limit left out is not in `queried()` and keeps its mark |
| A kind without rows | Queried, so gone through; it loses its mark |
| **A kind switched off** | Not fetched, so never gone through: **it keeps its mark** until Reset or the removal of the account. CR-025's sentence, which ruling 223 (5) left to the gates, is true of the planned code (reading) |

## 3. The 48 new tests

**On the complete change all 48 pass, and so do the existing tests the plan edits** (derived). **On the version that does nothing** I derive the plan's labels: 31 red and 16 guards in X, K, W and S; seven red in `RefusedAppendTest`; one in `HungConnectionTest`: 39 of 72. Each fails at the line and with the value the tool asks for. C1 fails on `fixed` with one upload against none; the two edited tests of the part fail beside it: 3 of 30.

**The MMS and call-log rows (the plan's R2): closed by reading, as far as the converter goes.**

- The provider double answers the app's own MMS selection (`date > ? AND m_type <> ?`) and call-log selection (`date > ?`), and throws on any other.
- `MmsWithAddressAndText` answers the converter's two queries for a message.
- **Three existing tests already send exactly these rows through the real converter** (`SmsRecordOverlapTest.logLine_lateSms`, `SmsShortReadTest`, `SmsBinaryColumnTest`): an MMS at `D / 1000 + …` of type sent, a call of the incoming type.
- The date header of an MMS is the provider's value in seconds (`HeaderGenerator.java:78`), the kind header is the `DataType`'s name (`:52`), and `getMaxSyncedDate` returns an MMS watermark in milliseconds, so `MMS D+120` in `left()` is right.
- **Still not run by anybody:** such a message written by the real library to the scripted server. The existing tests end at a recording transport.

**No test can hang** (reading): each attempt of K and W has `withTimeoutOrNull` of 60 s where it suspends; a thread in a socket read is freed by the server's 30 s; the screen waits 10 s (S-1); C1 uses the bench's limits and its closing rule. No test of K, W or S starts a second backup beside its thread, so none can leave the turn taken.

## 4. The injections

| Run | The tool's count | Derived | Equal |
|---|---|---|---|
| RED | 39 of 72 | 39 | yes |
| B57-RED | 3 of 30 | 3 | yes |
| M-1 to M-33 | 20, 7, 16, 8, 4, 5, 1, 1, 12, 4, 1, 3, 4, 1, 10, 12, 5, 7, 7, 4, 3, 2, 1, 1, 1, 2, 3, 1, 1, 1, 2, 2, 21 | the same 33 numbers | yes |
| MB-1 | 1 of 30 | 1 | yes |
| R-51-5, R-49-3, R-49-4, R-49-5, R-86-13, R-49-14, R-49-16 | 7, 1, 1, 2, 4, 1, 1 | the same | yes |

- **No injection is left uncaught, and none breaks a test the tool does not expect.**
- **Every fragment is in the failure text.** Truth cuts long equal ends only when it can hide 60 characters or more. That happens in three places (M-11 on X5; M-16 and M-32 on S5), and the fragment survives in each.
- **S3 under M-12** is not predictable, as the plan says: the row's collector throws, the exception goes to the thread's handler, and the test then most likely fails at its own line. The tool takes any failure.
- **The sets were derived for the state with the part.** For the state without it I checked the blobs only; that the sets are the same is reasoned (the part's two lines stand inside the same `try`).

## 5. The existing tests

Searched in the test tree: `openFolder`, `onOpenFolder`, `.count("`, `.calls`, every double of the port, every construction of a `BackupWorker`, mocks of the preferences, the library's exception by name, the retry line of the log, `"retry;`, `Result.retry()`, every user of the scripted server.

- **Beyond the six places and the part's four I found no test that the change breaks.** Searched and read, not run.
- **The part's second `openFolder`** is seen only by a double that records calls. Only the two edited tests assert a list with `openFolder` in it; every other assertion on a call list expects an empty one. The tests that count `appendMessages` or `closeFolders` cancel inside the upload, behind the new check.
- **`backupCursors` called without `doWork`** (two tests and `backupBelowTheTurn`): `passEnded` then clears nothing, because nothing is marked.
- **Tests that count commits:** an ordinary backup makes no new write; `clearRefused` asks `contains` first.
- **The scripted server's `SELECT`:** the default reply is the two lines it sent before.
- **`afterARefusedBackup_…`:** its second line stays "0 of 3 still open"; that test registers no MMS provider and calls are off, so no further folder is opened.

## 6. Coverage

Counted with JaCoCo's own analyser on the classes compiled from the plan's text, the gate's filter applied; which lines are run is my reading.

| File | Lines before | `fixed` | End |
|---|---|---|---|
| `BackupWorker.kt` (with `BackupAttempt`, 22) | 200 | 260 | 262 |
| `WorkerRetry.kt` | 4 | 5 | 5 |
| `BackupCursors.java` | 44 | 45 | 45 |
| `K9MailTransport.java` | 247 | 251 | 251 |
| `MessageRefusedException.java` | – | 28 | 28 |
| `ScriptedImapServer.kt` | 77 | 88 | 88 |
| `DataTypePreferences.java` | 145 | 163 | 163 |
| `RefusedBackupException.java` | – | 5 | 5 |
| `MainViewModel.kt` | 144 | 148 | 148 |
| `StatusPreference.java` | 297 | 307 | 307 |

- **The missed counts are predicted rightly.** `BackupWorker.kt` misses seven lines at the last gate (BUG-049's `I4-missed.txt`); two of them are the calendar entry and the second pass that finds nothing, which W18 and W20 run. `service` 162 becomes 160; `mail.transport` stays 42; `service.exception` stays 4.
- **Every new line is run to a normal return by some test.** The upload in the `try`, the part's check, `rethrowIfCancelled` in the catch and the check of `endRefused` each return normally in K1, W1 or W13. So `newmissed` prints "none beyond the expected".
- **The totals come out a little below the plan's "up to" figures:** `service` 1759 at `fixed` and 1761 at the end (the plan: 1761 and 1763), `preferences` 601 (602), `mail.transport` 410, `service.exception` 24, `activity` 1037. By section 7 that is recorded with both numbers and is no stop (C-1).
- **Classes with "Test" in their names:** all new test-side classes have it, the file's top-level function included (`RefusedBackupResultTestKt`). No new production class has it. `ScriptedImapServer` has not and is counted; its eleven new lines are all run.

## 7. The steps, the decision table, the log and scan

- **`--rerun`** stands in every call that is to execute tests: `TEST` is in `GATE` and in every `run`.
- **No coverage after a failed test task:** `run` deletes the old report first and `cov` refuses. `newmissed` has no such condition (B-2).
- **The run counts** are right: 16, 16 and 15; 42 without the part. The expected `files=` and `tests=` are right: 113 and 1116, 117 and 1163, 118 and 1164.
- **The sums of "What each run must print"** agree with the tool for every run.
- **The scan and its two controls** read as in BUG-049's plan.
- **One judgment is left to the developer: B-2.**

## 8. The plan's "Not verified" and risks

| Item | State |
|---|---|
| 1. No test of the app was run | Open. Derived a second time, independently, with the same result |
| 2. MMS and call rows; the `SELECT` reply | Closed by reading, except the real library's write of an MMS to the scripted server |
| 3. The JaCoCo totals | Closed by a count (section 6) |
| 4, 5, 7 | Open |
| 6. WorkManager and a failed periodic work | Open. Read in the class files only: the test library does not run a backed-off work again |
| 8. The approved corpus | Not mine: the contract verification |
| 9, 10 | The depth check's, by ruling 222 (7) |
| 11. Lint and the two strings | Closed by reading |
| R4 (M-14 and the scripted server) | Traced: the server reads the header lines as commands and its connection's thread ends at the empty line with an unchecked exception; the library takes a new connection for the next upload; no other test of the five classes changes its result |

## Blockers

**B-1. Sentences of the plan and comments of the planned code say more than the code does** (known in part: ruling 223 (1) and (2), CR-025's hand-over 1 (d); the places (c) to (e) are from this review; all by reading).

The case: a first pass notes a refusal, a later upload of the same pass meets the refused XOAUTH2 login with status 400, the token is renewed. `beginPass()` then forgets what the first pass noted, the second pass fetches and tries every kind again, and it can end in success.

| | Place | Words | True is |
|---|---|---|---|
| (a) | Section 11, row 9; "At the close", item 4 ("the term 'gone through' as #9 has it") | "Such a run never returns `Result.success()`"; "A mark is removed when a run has gone through its kind" | A pass with a refusal never ends in success; a kind is gone through, and loses its mark, in a pass that ended without another failure |
| (b) | U-13, the comment of `backupCursors` | "Such a run never ends in success" | The same |
| (c) | U-13, U-14 and the port's javadoc (U-7) | "for the rest of the run" (once in each); U-7: "after any other failure it ends" | For the rest of the pass; after a refused XOAUTH2 login with a renewed token the run goes on with a second pass, as before |
| (d) | F-1, the filter's javadoc | "is cut, never inside a character" | No surrogate pair is split (the contract's words) |
| (e) | N-4, the comment of `BackupAttempt`; section 3.3 | "A kind is 'gone through' when the attempt queried it and went through every row the query returned without a refusal" | Only in a pass that ended without another failure. The plan's own W19 expects `through=[]` after a connection error at the MMS, although the SMS were queried and no row of them was refused |

Why a Blocker: IC-6 asks that the comments say what a refusal does now; (e) is the form IC-5 hands to story U-089; and (b) to (e) are text of `BackupWorker.kt`, `MailTransport.java` and `MessageRefusedException.java`, so the blobs of `stub`, `fixed`, `final` and of every injected `BackupWorker.kt` change with the cure.

The amendment should word the five places as the right column has them, take the first paragraph's "The end of a refused attempt is never a success" with them, and state the new blobs from a clone.

**B-2. The repeat of rows D16 and D5 cannot be done with the steps as written** (section 9; steps I0 to I4 and I6; the tool's second `fix` run by me, the rest reading).

Row D16: "The same step **once** more, its files named with `-r2`; the first run's files are kept". No step has a command for that, and the steps as written do other things:

- **I2 and I4.** The step's first line is `u fix` (or `u b57fix`). On the changed tree it exits 1 with `BAD` lines, which go into the blobs file, not to the screen. The `&&` then skips `run`: no test is executed. `save`, `known` and `cov` still run, on the first run's results: `known` prints the timing fault again, and `save` writes over `I2-suite.txt`. The developer sees a "second occurrence" that is the first one, and row D6 ("the tool prints `BAD` … nothing else runs") orders a stop.
- **I1 and I3** (row D5): the same with `u tests`, `u stub` and `u b57tests`.
- **I0 and I6** can be run again, but under the same names, so the first run's files are not kept. After a repeat of I0 the baseline of every later `newmissed` has another name than the steps use.
- **`newmissed`** stands behind the run without a condition. After a failed whole-suite run it reads a file that `cov` did not write and ends with a traceback: by row D6 a stop, by row D16 a repeat.

How likely: the common ground gives the timing fault as about 1 in 5 whole-suite runs. With four such runs that is about 0.59 for the build and about 0.36 for I2 or I4. In BUG-049's build it came at I2 and ended the session.

The amendment should give the repeat as commands for each of the six steps: for I2 and I4 only the lines from `run` on with the `-r2` names (for instance `run I2-suite-r2 $TEST :app:jacocoTestReport; save FIXED I2-suite-r2; known I2-suite-r2; cov I2-suite-r2` and `newmissed` on the `-r2` file), never the line with `u fix`; the like for I1 and I3; for I0 and I6 the lines with `-r2` names. It should say which file is the baseline after a repeat of I0, give `newmissed` the condition `cov` has, and name the `-r2` files in section 8's list.

## Shoulds

**S-1. The screen tests wait 10 s where their model waits 30 s, for a recorded reason** (F-7, `waitForTheEnd`; reading, and BUG-045's records).

`RefusedBackupScreenTest` waits `TURN_LIMIT_MS`. `FinishedRunScreenTest`, which it follows, waits three times that, and its comment says why: "the first test of a process also loads the worker's classes in here". BUG-045's code review raised exactly this as its S-1 and closed it with the 30 s. Its evidence: the first test of that class took 6.96, 7.12 and 12.22 s, of which at most about 3.4 s lay in set-up and wait together; every other test took under 0.7 s.

With 10 s the room on a loaded gate is a factor of about three, where the model has nine. A wait that runs out in a run that must pass is a stop (rows D2 and D4).

The amendment should either take `3 * TURN_LIMIT_MS` (the message, the fragment `NEVER_ENDS` and the sentence "waits its 10 s" follow: S5 then waits 30 s at `stub`, under M-1 and under M-15) or say why 10 s are enough here.

**S-2. AC-2's words on the count rest on reading alone, and the plan does not say so** (section 1's ledger; section 8's lists; reading).

AC-2: "nothing of that kind behind the refused message was … counted. For every other kind, watermark, record and progress count are those of an ordinary backup." The code is `currentItemsToSync -= holdBack(…)` with `count - position`, which is right by my reading: 5 rows with the second of three SMS refused become 3. No planned test reads a published progress or a count after a refusal: `left()` holds watermarks, record and marks, and the failure's data hold no count. No injection touches the line, so a fault there (the count not reduced, or reduced by one too few) is caught by nothing.

The amendment should either add one assertion on the published progress of a refused run with an injection for it, or name the count in section 8's third list ("only read").

## Coulds

- **C-1.** Section 7 could state the totals JaCoCo's analyser gives (section 6 above) in place of "up to" figures from line tables; D9 then needs no second number.
- **C-2.** Row D11 lists the text "has not ended within". The screen tests' own text is "… has ended within 10000 ms; state …". The row could name it.
- **C-3.** W14 and X10 are guards "that no injection breaks" (ruling 222 (5)). Each has a one-line fault that it would catch, by my trace: the loop's catch without `rethrowIfCancelled` leaves `[SMS]` in W14's last line; the cut without the look for a high surrogate gives `200 true false` in X10's second line. Two more injections would move both to the list "seen failing".
- **C-4.** The fragment `': MailException: <none>'` leans on Truth printing colon and space right before a one-line value; a value with a line break is printed on lines of its own. `'MailException: <none>'` is enough: the other type's text does not contain it.

## Observations

- **O-1.** The plan's front matter and section 11 name the contracts at v4 and v7 and the base `70fb7261`. Since CR-025 they are v5 and v8 at `44c94c51`; the code is the same.
- **O-2.** M-28's only detector, W13, reaches `endRefused` in a cancelled job because the test library's progress updater returns a finished future. Under the real WorkManager the progress call itself would end the run there. The result is a cancellation either way.
- **O-3.** Under M-14 the later assertion of the same test (three `APPEND` on connection 1) would fail too; it is not reached.
- **O-4.** R-49-14 is caught only while the close comes before the server's reply, about half a second of room, as in BUG-049's review (its C-1).
- **O-5.** The part changes what a recording double sees for every message (two `openFolder`), which the story's "same transport calls" does not allow by its letter; ruling 221 and BUG-057's AC-6 cover it, and the real adapter sends nothing more (read: the store hands out the folder it has).
- **O-6.** A kind that is switched off keeps its mark (section 2). Story U-089 reads the marks next and should know it.
- **O-7.** A literal repeat aside, `save` at an injection whose `inject` failed would judge the results of the run before; row D6 stops there first.

## Not verified

- **No test of the app was run, by me or by anybody.** Every set above is derived by reading.
- **Gradle's own compile** (`-Werror`, the Android boot classes, Hilt, resources, lint) was not reproduced; the compile was `javac` and the Kotlin compiler against the last build's class files, with a stand-in `R`.
- **The sets for the state without BUG-057's part** are reasoned, not derived test by test.
- **35 of the 41 injection sets** were traced by two parallel instances of this reviewer; I traced six in full and parts of five.
- **An MMS and a call written by the real library to the scripted server;** everything with TLS, a real server, a device.
- **That the 1116 existing tests stay green:** searched and read, not run.
- **P-7's counts** (nine test files that read the failure reason; six catches of `MailException`).
- **The contracts' texts as CR-025 left them** beyond three status lines and one sentence, **the approved corpus,** `WorkManagerScheduler.kt`, `BackupTriggerWorker.kt` and the plan's item 10: the two other gates. I read neither of their artifacts.
- **The run time** the new classes add.

## Artifacts Consulted

| Artifact | Path | Purpose |
|---|---|---|
| The plan, in full | `sdlc/artifacts/build/sprints/sprint-025/U-088/plan.md` | The reviewed artifact; its tool and its eight files |
| Story U-088, in full | `sdlc/artifacts/build/sprints/sprint-025/U-088-a-refused-message-holds-back-only-its-own-kind-and-the-owner-is-told.md` | Criteria, rulings 221 to 223, addenda |
| CR-025 (in part) | `sdlc/artifacts/build/change-records/CR-025-a-refused-message-holds-back-only-its-own-kind-before-u-088.md` | What it did not take from the plan; hand-over 1 |
| CNTR-MODERNIZATION-007, -004, -006 (status lines; one sentence of -004) | `sdlc/artifacts/design/contracts/` | The contract gate's precondition: all three `approved` |
| BUG-049's plan review, evidence and log | `sdlc/artifacts/build/sprints/sprint-025/BUG-049/` | The form; the coverage of the last gate; how the timing fault ended a session |
| BUG-045's code review, log and evidence | `sdlc/artifacts/build/sprints/sprint-025/BUG-045/` | The wait of the screen tests |
| `BackupWorker.kt`, `WorkerCancellation.kt`, `WorkerRetry.kt`, `BackupCursors.java`, `BulkFetcher.java` | `app/src/main/java/com/zegoggles/smssync/service/` | The loop and its exits, before and after |
| `K9MailTransport.java`, `MailException.java`, `MessageRefusedException.java` (planned) | `app/src/main/java/com/zegoggles/smssync/mail/transport/` | The adapter, the new type, the filter |
| `ImapFolder.java`, `ImapResponseParser.java`, `Commands.java`, `NegativeImapResponseException.java` (planned) | `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/` | The refusal below the port; the command words |
| `DataTypePreferences.java`, `MainViewModel.kt`, `StatusPreference.java`, `State.java`, `HeaderGenerator.java`, `DataType.java`, `RequiresLoginException.java`, `strings.xml` | `app/src/main/` | The marks, the screen, the headers |
| `LateVisibleSmsFixtures.kt`, `BackupTurnFixtures.kt`, `RetryCapFixtures.kt`, `WorkerLogs.kt`, `SmsBinaryColumnFixtures.kt`, `ScriptedImapServer.kt`, `RefusedAppendTest.kt`, `HungConnectionTest.kt`, `FinishedRunScreenTest.kt`, `BackupWorkerLoopCancellationTest.kt` and the tests named in section 5 | `app/src/test/java/com/zegoggles/smssync/` | What the new tests build on; what the change could break |
| `build.gradle`, `app/build.gradle`, `app/lint.xml` | the repository | The forks, the coverage filter and floors, lint |
| The class files of the last build and the jars of the Gradle cache (read only) | `app/build`, `k9mail-vendored/build`, the cache | The compiles, the analyser, the Truth probe |

## Phase Completion Report (pass 1)
---
story_id: "U-088"
phase: "plan-gate/plan-review"
verdict: "FAIL"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-088/plan-review.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "Pass 1 on plan blob f29fe1f8…. All edits apply and all blobs match in a fresh clone of 44c94c51, for both states of BUG-057's part; main code, tests and all 41 injected files compile outside Gradle (JDK 25, Kotlin 2.4.21). The red run (39 of 72), the complete change, B57-RED (3 of 30) and all 41 injection and run-again sets derived as full sets and equal to the tool's; coverage predictions confirmed with JaCoCo's analyser (totals slightly below the plan's 'up to' figures). No criterion found unmet by the planned code. Blockers: B-1 untrue sentences and code comments (known by ruling 223, widened: 'rest of the run', the comment of BackupAttempt), which IC-6 forbids and which change the tool's blobs; B-2 the repeat of rows D16 and D5 cannot be executed with the steps as written (a second 'u fix' exits 1, the tests are not run again, the first evidence is overwritten). Shoulds: the screen tests' wait of 10 s against the model's 30 s; AC-2's count has no test. No Gradle, no test of the app, no device."
---
