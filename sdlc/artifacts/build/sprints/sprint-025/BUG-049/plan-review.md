---
artifact_type: plan-review
story_id: "BUG-049"
gate_id: "plan-review"
checkpoint: "plan-gate"
verdict: "PASS"
agent: "Solution Architect (separate reviewer instance)"
timestamp: "2026-12-26T01:31:45Z"
iteration: 2
reviewed_artifact: "sdlc/artifacts/build/sprints/sprint-025/BUG-049/plan.md (blob eb67d59ea38de0f9252edc54ab9aad3fc591e7ca, iteration 1 with Amendments A1 to A4, working tree; tool 0c75d813132f131f8504f5d7687524193af5ea0c)"
base_commit: "1286951b"
blockers: 0
shoulds: 0
coulds: 1
observations: 6
---

# Plan Review: BUG-049 (pass 2, plan with Amendments A3 and A4)

## Verdict: PASS

No Blocker and no Should. One Could and six Observations; none holds up the build.

- **Both Blockers of pass 1 are cured,** and so are both Shoulds, the three Coulds and the Observations that asked for something.
- **Everything new holds:** the edits apply, all blobs are right, the grace behaves as section 3 says, and I derived the plan's set for the red run, for all sixteen injections and for the three runs again.
- **The coverage step is now predicted rightly.** I0's `FILE` lines are those the last gate's report gives, every new line of the two worker files is run to a normal return by some test, and `newmissed` will print `none`.
- **I found no order of events in the new code that leaves a connection open, closes another run's connection, or sends an unchecked exception across the port after a close.**

## How it was checked

**Read:** Amendments A3 and A4; sections 1, 3.1, 3.3, 3.7, 6, 7, 8 (the scan) and 9 of the plan; rulings 213 to 216 in the bug record; the dated addition of CR-023; the amended helper file and the test class in full; the diffs of the two library files, the worker, the port and `NOTICE`; the tool's injections and expected sets.

**Run, in a fresh clone of `1286951b` and outside the repository:**

| What | Result |
|---|---|
| The tool and the test class taken out of the plan by the commands of I0 and I1; `state start`, `tests`, `fix`; all nineteen faults applied and restored | All `ok`; the eight numstat pairs (`9 0`, `24 0`, `10 2`, `61 0`, `15 2`, `19 0`, `108 3`, `52 1`); 1116 `@Test` |
| Every blob again with `git hash-object` | Equal: the tool, the test class, the eight changed files, `BackupTurn.kt`, nineteen injected states |
| The end step's thirteen searches on the fixed state | 3, 3, 1, 1, 1, 2, 2, 1; nothing under "not touched"; `9 0`; 1; and 1, 1, 1, 1 under "amendment A3" |
| `javac` (JDK 25, `--release 17`) | The two library files, fixed and as M-7 to M-13 and M-15; the port and the adapter with `-Werror -Xlint:unchecked`, fixed and as M-6: no error |
| Kotlin 2.4.21 | The amended `WorkerCancellation.kt` unchanged, with stand-ins; the three test doubles word for word, against the fixed and against the unfixed port; the scripted server, fixed and at HEAD: no error |
| A model of the grace, kotlinx-coroutines 1.7.3, around the amended helper file | Section 2 below |
| My library probe on the amended library | A blocked read ended 5 ms after the abort; "0 of 3"; a folder that was open, asked three times after the abort: a `MessagingException` over "The connection was closed by the app" each time, no new connection; six connections whose close throws among real ones: the abort returned normally and "0 of 2 still open" |
| The same probe on the library as Amendment A2 had it, and on M-15 | The second and the third call threw `IllegalStateException`; under M-15 also two new connections. On M-7, M-8, M-9: "returned normally". On M-10: as fixed. On M-11, M-13: the trickle not cut |
| The race run on the amended library | 9,500 rounds, about 14,800 connections, 427,500 operations begun after the abort had returned: **none succeeded, no connection left open.** On M-7, M-8 and M-9 the same run found the fault |
| JaCoCo 0.8.16 on classes compiled from the amended text | `WorkerCancellation.kt` 24 lines, `K9MailTransport.java` 247, `MailTransport.java` 1, `ScriptedImapServer.kt` 77 (70 at HEAD). In the model's run every one of the helper file's fifteen new lines was covered |

**Not done:** no Gradle, no build or test of the project, no device, no network beyond the loopback address. `BackupWorker.kt` and `HungConnectionTest.kt` were read, not compiled as a whole. No test of the new class ran.

## 1. The first round, point by point

| Point of pass 1 | State | Seen where |
|---|---|---|
| **B-1.** I0 expected `BackupWorker.kt lines=224` and `MailTransport.java not in the report` | **Cured** | I0 now expects the five lines the plan's `cover` printed for me on the last gate's report, with their `missed=`: 197 and 10, 9 and 2, 245 and 43, 0 and 0, 70 and 0. The table says 197 → 200 |
| **B-2.** `newmissed` would name E-21's line | **Cured, by a test** | `secondAttemptFailsWhileTheRunIsNotCancelled_…` runs that line in a run nobody cancelled, so it returns normally once. Traced below; I derive 7 missed lines for `BackupWorker.kt`, all of them texts of I0 |
| S-1. `newmissed` at I2 too | Cured | I2 |
| S-2. "A slow machine", three points | Cured | The words; the trickle's limit 1.5 s; the guard 3 s under 4.5 s. One file name is wrong (O-1) |
| C-1. The scan's control | Cured | A count of the evidence files that hold a `RESULT` line |
| C-2. The `FILE` lines at I2 and I4 | Cured | 200, 24, 247, 1, 77; I counted four of the five |
| C-3. The first `failIfAborted()` | Cured | M-15, and half a second before the server's connections are counted |
| O-1. CR-023's ninth search | Cured | I4 and section 11; the record's addition and the end step agree in all thirteen |
| O-2, O-3 | Stated | 3.1; "Not detected, and stated" |
| O-4, O-5 | No change asked | - |

## 2. The grace as code

Run in the model (the helper file unchanged; the cancel from another thread; one pass of the loop as the worker has it: the upload, the record, the loop's check, and E-19's catch):

| Case | Result |
|---|---|
| The server answers 500 ms after the cancel | recorded; "cancelled" after 500 ms; one close, by the run; no closing thread left; the turn free |
| The server never answers | closed by the closing thread 2001 ms after the cancel; "cancelled" after 2004 ms; a second close by the run |
| The server would answer after 2500 ms | cut at 2000 ms; nothing recorded |
| Cancelled before the helper, a work of 300 ms | the work ran to its end; one close, by the run |
| Cancelled before the helper, the server never answers | closed by the closing thread after 2001 ms; "cancelled" |
| A normal end inside `withTimeoutOrNull`, then a cancel | one close, by the run; no closing thread before, at the end or after the late cancel; the job has no child left |
| **240 works that end 1994 to 2005 ms after the cancel** | closed by the run alone 133 times, by the run and the closing thread 107 times; every run "cancelled"; nothing else; no thread left |
| 300 runs cancelled at random moments of a work of 0 to 40 ms | no close by a closing thread; none left 2.6 s later |
| `cancel()` | returned in 0.02 to 2.5 ms; the thread that cancels never waits |

**The edge of the grace.** A work that ends as the 2 s run out is closed by both threads. That is harmless: `abortConnections()` copies its set under the lock and closing a socket twice does nothing; the model shows no other outcome.

**Traced in `BackupWorker.kt` for a cancel during an upload that the server confirms within the grace:**

1. The upload returns; `appendBatchAndUpdateWatermark` writes the watermark and the record.
2. The loop publishes its progress. With WorkManager that suspends and throws the job's `CancellationException`; with the tests' updater the future is done and the call returns.
3. If a further message waits, the check at the head of the loop throws. **If it was the run's last message, the tests' path returns the run's normal result,** which is the contract's "a run that meets no further cancellation check may finish normally". The grace test has a second SMS for that reason.
4. The `CancellationException` passes the four typed catches of `fetchAndBackupItems`; the helper's `finally` counts the latch down, completes the child job and closes on the run's thread; the closing thread wakes and closes nothing; the turn is given back; `doWork` writes "run cancelled".

**When the work throws a `MailException` after the close:** as traced in pass 1, through E-19 or E-21, and the run ends cancelled.

**The head check of `open()`.** An aborted connection now throws the `IOException` however often it is asked: with a pooled connection, with the folder's own, and with one that `open()`'s `finally` has closed. A close that falls between the head check and `connect()` is caught by the check after `connect()`. `skip` goes by way of the watched read and cannot loop: a read of one byte or more returns at least one or the end. The `try` in `abortConnections()` stands around each connection.

## 3. The ten tests

| Test | Unfixed | Fixed |
|---|---|---|
| `cancelledWhileItWaitsForTheServer_…` | "still runs" after 10 s | passes after about 2 s; 3 s of room under the 5 s |
| `cancelledDuringAnUploadTheServerConfirmsInTime_…` | **passes (guard):** the old code closes nothing, the reply comes, the loop's check ends the run | passes after about 0.5 s; "0 by the closing thread" |
| `cancelledInTheSecondAttempt…` | `failure(auth_error_after_refresh)` after 6 s | passes after about 2 s; the double's own limit is 6 s |
| `secondAttemptFailsWhileTheRunIsNotCancelled_…` | "closes of the second transport": "closed 0 time(s)" | passes; the whole run is on the test's thread, so the close is too, and the turn is taken then |
| `afterABackup_…`, `afterARefusedBackup_…` | "2 of 3 still open" | "0 of 3 still open" |
| `closedTransport_…` | "returned normally" | passes; "0 new" |
| `afterClose_everyLaterOperationFails…` | "the first upload after close()": "returned normally" | passes: three times the `MailException`, the server has "[0]" |
| `serverThatNeverEndsItsAnswer_…` | "[the connection ended first: …]" after 8 s | passes; cut about 1.6 s after the text |
| `answerThatComesInTime_…` | passes (guard) | passes after 9 s |

- **No test can hang.** The new waits are bounded and name themselves: `awaitThat` and `finish()` (10 s), `bounded` (60 s), `awaitEnd()` ("no result", 10 s), the join of each closing thread (10 s). `afterClose_…` calls the real adapter against a server that answers every command.
- **Every assertion has its own message,** also the three new tests'. The count of new connections is compared as a text ("0 new"), so its fragment does not depend on padding.
- **The eighth test** has no wait and no second thread.
- **Room on a machine with four test processes:** the grace test 1.5 s (the reply at 0.5 s against the grace of 2 s); the guard 1.5 s in both directions (each read begins 3 s after the last byte sent, limit 4.5 s); the 5 s of AC-1 about 3 s.
- **M-12 is certain to be caught:** without the restart the third read begins 6 s after the streams were set up, limit 4.5 s; if the second read is late too, the failure text is the same.
- **Run time:** by my sum about 17 s of waits in the class (9, 2, 2, 1.6, 0.6, 0.5 and small ones); the plan says about 25 s with the set-up. The red run about 40 to 45 s.

## 4. The sets

Derived by hand from the amended code and the test's text; the library's part of M-7 to M-11, M-13 and M-15 also seen in my probe, M-14's and M-16's mechanism in the model.

| Run | The plan's set | Mine | Equal |
|---|---|---|---|
| RED | cancel; second attempt; second attempt fails ("closed 0 time(s)"); the two `after…_noConnection…`; `closedTransport…`; `afterClose_…` ("the first upload after close()", "returned normally"); trickle. Guards pass: the grace test, the slow answer | the same, 8 of 10 | yes |
| M-1 | cancel ("still runs"); second attempt ("the fixture's own limit") | the same. A normal end starts a thread that finds the latch counted and closes nothing | yes |
| M-2 | the two `after…_noConnection…`; second attempt fails ("closed 0 time(s)") | the same | yes |
| M-3 | cancel: "retry" | the same; the grace test has no `MailException` and passes | yes |
| M-4 | second attempt: `failure(auth_error_after_refresh)` | the same; the eighth test gives that result with or without the line | yes |
| M-5 | second attempt ("the fixture's own limit"); second attempt fails ("closed 0 time(s)") | the same | yes |
| M-6 | cancel; the two `after…_noConnection…`; `closedTransport…`; `afterClose_…` ("returned normally") | the same, 5 | yes |
| M-7 | cancel; the two `after…_noConnection…`; `afterClose_…` ("returned normally") | the same; `closedTransport…` passes on the store's flag | yes |
| M-8 | `closedTransport…`; `afterClose_…` (both "returned normally") | the same; the upload goes over a new connection | yes |
| M-9 | `closedTransport…`; `afterClose_…` (both "returned normally") | the same | yes |
| M-10 | cancel; the two `after…_noConnection…` | the same; `afterClose_…` passes, the flag fails every `open()` | yes |
| M-11, M-13 | trickle ("the connection ended first") | the same | yes |
| M-12 | the slow answer ("retry; watermark none; 0 recorded") | the same | yes |
| **M-14** | the grace test: "what the backup left that was cancelled during its upload", "watermark none; 0 recorded" | the same: the close comes at the cancel, the read is cut, nothing is recorded; the run still ends "cancelled", so that assertion is the first to fail. See C-1 | yes |
| **M-15** | `afterClose_…`: "the second upload after close()", "IllegalStateException"; `closedTransport…`: "connections the server has accepted since the close", "1 new" | the same. The first upload still fails rightly, over one connection that is made and closed; the second meets the connection `open()` has closed | yes |
| **M-16** | the grace test: "closes after a work that ended inside the grace", "1 by the closing thread" | the same, and certain: the test joins the closing thread, which closes 2 s after the cancel | yes |
| R-86-6 | cancel ("end of the next backup", "no result"); the grace test ("end of the backup after the cancelled upload", "no result"); second attempt ("the turn was still taken after the test"); three of `BackupsWaitTest` | the same; the eighth test returns normally and gives the turn back | yes |
| R-86-13 | second attempt ("fixture: the upload of the second transport was not reached"); second attempt fails ("end of the backup whose second attempt failed", "no result"); two of `BackupsWaitTest` | the same; the failing assertion cancels the run that waits for itself, and it gives the turn back | yes |
| R-51-5 | cancel ("watermark D+0; 1 recorded"); `afterARefusedBackup_…`; trickle; four of `RefusedAppendTest` | the same; the grace test passes, its message is recorded either way | yes |

The counts follow: 8; 2, 3, 1, 1, 2, 5, 4, 2, 2, 3, 1, 1, 1; 1, 2, 1; 6, 4, 7; cases 10, 40, 40, 25.

## 5. The coverage predictions

- **I0.** The five `FILE` lines are the ones I read in pass 1.
- **`BackupWorker.kt`.** At HEAD 10 lines are missed. The eighth test runs the `catch` line of `handleAuthError`, E-21's line to a normal return, and the two lines behind it. 7 remain, each a text of I0's list. E-19's line returns normally in every run that asks for a retry.
- **`WorkerCancellation.kt`.** 24 lines (counted). The fifteen new ones are all run to a normal return: the latch, the job, the handler and its thread by every cancelled run; the `finally` by every run; the wait of the closing thread by every cancelled run. The two missed texts of I0 stay.
- **The library's new lines** (`skip`, the `catch (RuntimeException)`, the head check) are outside the gate's report and outside the tool's list. No test of the app reaches `skip` or that `catch`; the plan says so under "Not detected, and stated".
- **`mail.transport`.** 357 and 7, 2, 1 make 367 (counted: 77, 247, 1); the adapter's two lines are run by the two `after…_noConnection…` tests, the port's one by every run with a double.
- **`service`.** 1679 and 15 and 3 make 1697; 165 missed less 3 make 162. The 3 of `BackupWorker.kt` are the planner's count.

So `newmissed` prints `none` at I2 and I4, and no row of D9 or D15 fires on these figures.

## 6. The steps, the decision table, the start conditions

- **The steps** read correctly: 23 runs (1, 1, 1, 13; 3, 3, 1); `newmissed` after I2 and I4; the check of session 2 asks for thirteen `matches`; the expected counts of each run agree with the tool.
- **The end step** has every search of CR-023's table as its addition of 2026-12-25 leaves it, in the same order and with the same paths.
- **The decision table** names CR-024 in D1, the new totals in D9 and the new `lines=` in D15. No row is a repair.
- **The start conditions,** run at `1286951b`:

```
porcelain-end
ancestor-exit=0
changed-since-end
status: implemented
CR-024: status: implemented
close() in the port's contract: 1
Rule 7 there: 1
the old limit of Rule 9: 0
CNTR-007 in the record's front matter: 1
CNTR-004 at v7: yes
the tenth limit of Rule 9: yes
Rule 9, a transport that was used: yes
CNTR-007 at v4: yes
the eighth known gap of Rule 7: yes
Rule 7, has used: yes
Rule 7, the grace: yes
Rule 9, the grace: yes
known gap 1, the full send buffer: yes
limit (1), the full send buffer: yes
U-085 status: done
U-086 status: done
BUG-051 status: done
1106
```

## Could

**C-1. M-14 is caught only while the close comes before the server's reply.** With no grace the closing thread closes at the cancel; the reply comes half a second after the server has the text; the test cancels within some 20 ms of that. The room is a little under 0.5 s, in a run of this class alone. If it is ever lost, the grace test passes under M-14 and row D4 fires. The M-14 row could say so, as the M-12 row does. The fragment itself is safe: it leaves the server's part out.

## Observations

- **O-1.** `maxParallelForks = 4` stands in the root `build.gradle`, not in `app/build.gradle` (section 6, "A slow machine").
- **O-2.** Start condition C3 names rulings 208 to 215. Ruling 216 stands in the bug record's working copy, not at `1286951b`, and says of itself that it is no start condition. The brief should say so, and `START` should hold the record with it.
- **O-3.** The grace test's last assertion joins every thread named `transport-close` of the test process, also those of earlier classes; each lives 2 s at most with a double.
- **O-4.** At the edge of the grace a transport is closed twice in about half of the cases (section 2). Rule 7 allows it.
- **O-5.** My race run no longer shows M-10: with the head check the workers close an aborted connection themselves at their next use. The blocked read and the pooled connections after a run still show it, which is what the tests use.
- **O-6.** CR-023's addition names the plan's blob of Amendment A3 and "the amendment current at the build"; the plan is at A4 now.

## Not verified

- **No test of the new class has run.** Its failure texts and all twenty sets are derived.
- `BackupWorker.kt` and the test class as a whole are not compiled by me; the plan says it compiled them. The 200 lines of `BackupWorker.kt` are not counted by me.
- The covered counts 1535 and 324 are derived, not counted.
- Everything on Android and everything about TLS, the full send buffer included; a connect in flight; STARTTLS and compression.
- `skip` was read, not run.
- The contracts' texts as CR-024 left them, beyond the searches of C2, and the depth of the plan: two other gates.
- That no existing test turns red: searched in pass 1, not run. New since then: a cancelled run of an existing test starts a thread that waits 2 s at most.

## Artifacts Consulted

| Artifact | Path | Purpose |
|---|---|---|
| The plan (Amendments A3, A4; sections 1, 3.1, 3.3, 3.7, 6 to 9; the tool; the test class) | `sdlc/artifacts/build/sprints/sprint-025/BUG-049/plan.md` | The reviewed artifact |
| BUG-049 (rulings 213 to 216) | `sdlc/artifacts/build/sprints/sprint-025/BUG-049-one-hung-network-call-stops-all-later-backups-until-the-process-ends.md` | The rulings |
| CR-023 (the addition of 2026-12-25; its `status`); CR-024 (its `status`) | `sdlc/artifacts/build/change-records/` | The end step against the table; C2 |
| CNTR-MODERNIZATION-004, CNTR-MODERNIZATION-007 (the fourteen searches of C2 only) | `sdlc/artifacts/design/contracts/` | C2 |
| `ImapConnection.java`, `ImapStore.java`, `NOTICE` as amended; `ImapFolder.java` (open, append, the error handler) | `k9mail-vendored/` | The head check, `skip`, the `try`; the path of an upload after a close |
| `WorkerCancellation.kt`, `BackupWorker.kt`, `MailTransport.java`, `K9MailTransport.java` as amended | `app/src/main/java/com/zegoggles/smssync/` | The grace; the trace of section 2 |
| `ScriptedImapServer.kt`, `BackupTurnFixtures.kt`, `RetryCapFixtures.kt`, `LateVisibleSmsFixtures.kt` | `app/src/test/java/com/zegoggles/smssync/` | What the new tests build on |
| `build.gradle`, `app/build.gradle` | the repository | The parallel test processes; the coverage filter |
| The coverage report and the class files of the last gate (read only) | `app/build/` | I0's lines; the classpath for the compilations |

## Phase Completion Report
---
story_id: "BUG-049"
phase: "plan-gate/plan-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/BUG-049/plan-review.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "Pass 2 on the plan with Amendments A3 and A4 (blob eb67d59e…). Both Blockers of pass 1 are cured (I0's FILE lines; the eighth test for E-21's line), and so are its Shoulds and Coulds. All blobs, the eight numstat pairs, the nineteen injected states and the end step's thirteen searches confirmed in a fresh clone of 1286951b. The red run's set, all sixteen injections' sets and the three runs again derived equal to the plan's. The grace modelled with kotlinx-coroutines 1.7.3; the library probed and raced again (9,500 rounds, nothing left open). One Could (M-14's room of half a second), six Observations. No Gradle, no test of the app."
---
