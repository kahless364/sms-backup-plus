---
artifact_type: gate-result
gate: expert-depth-check
gate_id: "expert-depth-check"
checkpoint: plan-gate
story_id: "BUG-049"
verdict: PASS
verdict_detail: "PASS with recommendations (0 must, 2 should, 4 could); the grace as built has no defect and cut no upload on a fast link in 400 random cancels; a second copy stays possible from a cancel in a run's first message, as ruling 215 (2) reasons and a run now shows"
severity: warning
iteration: 2
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-26T01:59:18Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/BUG-049/plan.md (iteration 1 with Amendments A1 to A4, working tree, blob eb67d59ea38de0f9252edc54ab9aad3fc591e7ca)"
base_commit: "1286951b"
blockers: 0
---

# Gate Report: expert-depth-check — BUG-049, pass 2

## Verdict: PASS with recommendations

**The plan is sound to build as it stands.** The four changes of the code hold in runs of my own.

- **The library as now planned** went through 23,000 runs with a close at a random moment: no connection left open, no hang, no exception of an unexpected class, and after every close each later call failed with the library's own exception, also two uploads on a folder that had been open.
- **The grace** does what ruling 213 (4) wants. Without it about a third of random cancels left a message on the server that the run had not recorded. With it, none did on a fast link (0 of 400).
- **Ruling 215 (2) is right, and a run now shows it.** On a link like a mobile network the second copies that stay come only from a cancel in the first message's pass: 32 of 164 such cancels in my model, none of 175 in a later pass.
- **The state without a cancel (ruling 216)** is as the planner ran it, on both desktop TLS implementations, and it is the same on the code of HEAD.

**Two sentences of my first report were wrong.** Both were caught by others, and section 2 names them.

The two "should" items are for the device step and for the second-copy record. Neither changes the build.

## 1. What I did in this pass

- **Checked the plan's blob** (`eb67d59e…`) and the tool's (`0c75d813…`), and applied the plan with its own tool in a new clone of `1286951b`: `state start`, `tests`, `fix`, `state fixed`. The eight numstat pairs and the blobs of the two library files, the helper and the test class are as Amendments A3 and A4 state.
- **Read as they will be:** the helper with the grace, `ImapConnection.open()` with the check at its head, the watched `skip`, `abortConnections()` with its `try`, the three new tests and their doubles, sections 3.3 to 3.7, 6, 10 and 12 of the plan, Rule 9 as CR-024 left it, and the scheduler (`WorkManagerScheduler.kt`, `BackupTriggerWorker.kt`).
- **The library probe again,** with the two library files compiled from the plan's new text. The race run has a new check after each close: two uploads on the run's folder.
- **A model of the grace, new.** The planned `WorkerCancellation.kt`, word for word (blob `0c10fc21…`), compiled with Kotlin 2.4.21 against kotlinx-coroutines 1.7.3 and started in the shape of `CoroutineWorker`. Its work is a stand-in for the worker's loop (one check for a cancellation at the head of each pass) that uploads through the mail library to my scripted server. The server can delay each answer, each login and each confirmation. For comparison a copy of the helper with the grace set to 0.
- **The state without a cancel,** on the planned code and on the class files of the last build, which are the code of HEAD (their `ImapConnection` has none of the planned members).
- **Not done:** no Gradle, no build or test of the project, no device, no network beyond the loopback address. No test of the app has run. I applied none of the injections.

**Three kinds of evidence are kept apart:** *run* (mine, desktop Windows, JDK 25, the JDK's TLS and Conscrypt 2.8.0's desktop build), *source* (the platform's or a library's source or class files, or the app's code), *general* (general knowledge, not checked here).

## 2. The first round: each finding and its answer

| Finding | Answer | Judged now |
|---|---|---|
| **M-1** A close does not free a reader behind a full send buffer | A stated limit: limit (1) case (b), known gap 1, the planned comments, 3.4. The 120 s are conditioned on the kind of TLS socket | **Answered.** The condition is right: it rests on my own run with the JDK's TLS, which I had reported and not carried into the proposed sentence |
| **S-1** A cancel cuts an upload before its confirmation | Built: the grace of 2 s | **Answered, and run:** section 3 |
| S-1, one sentence: "an SMS that arrives while an `INCOMING` backup uploads cancels it" | Corrected by ruling 215 (1) | **My sentence was wrong.** I read the `REPLACE` at `WorkManagerScheduler.kt:163` and not its caller. Read now: only `BackupTriggerWorker` calls `scheduleIncoming()`, and the trigger is a periodic request of 15 minutes. The plan's and the contract's words are right |
| S-2 A device step | Step 5 of section 10 | **Answered in form; the grace changes what it shows:** S-2 below |
| S-3 Which kind of socket Android makes | 3.4, section 8 | Answered |
| S-4 The closing thread that stays | The helper's comment, R1 | Answered |
| C-1 `abortConnections()` and a close that throws | Built | Answered (read; the planner ran it) |
| C-2 A connection the library drops without closing | Stated | Answered |
| C-3 The handler cannot start a thread | Accepted and stated (R8) | Answered; the reason given is fair |
| C-4 More room for the guard: "a limit of 5 s and waits of 2 s" | Taken with 4.5 s and waits of 3 s | **My figures were wrong.** The planner ran them: under M-12 the guard passed, because the third read begins 4 s after the streams were set up and a read that has begun is not cut. The planner's figures are right: under M-12 the third read begins at 6 s, beyond 4.5 s |
| C-5, C-6, C-7 | Stated, handed over, taken | Answered |

## 3. My figures

### 3.1 The races, on the library as now planned

The same run as in the first round: `checkSettings`, two folders with `exists`, `open` and uploads (every other iteration without `APPENDUID`), their `close`, and the store's close at the end on the run's thread; a second thread, in every third iteration two, closes the store at a random moment. New: after each run two uploads on the run's first folder.

| | Runs | Cut by the close | Left open after 3 s | Hangs | Unexpected exception class |
|---|---|---|---|---|---|
| plain | 11,000 | 2,626 | 0 | 0 | 0 |
| JDK TLS | 6,000 | 1,394 | 0 | 0 | 0 |
| Conscrypt (engine socket) | 6,000 | 1,263 | 0 | 0 | 0 |
| **all, this round** | **23,000** | **5,283** | **0** | **0** | **0** |
| first round, for comparison (A2's code) | 30,000 | 6,151 | 0 | 0 | 0 |

- **After every close:** `checkSettings()`, a connection asked from the store, and **both uploads on the folder** failed with a `MessagingException` over "The connection was closed by the app": 23,000 of 23,000. In the first round a second call on such a folder threw `IllegalStateException`; I ran that again on both builds: A2's code threw it, the planned code does not.
- **One outcome is new:** "Could not find UID…" over "The connection was closed by the app". That is the check at the head of `open()` at work, when the close falls between an upload's `OK` and the search for its id.
- No run failed for want of a loopback port this time (three processes at most, the swallowed reasons captured: none). No connection reached the server after a close had returned.
- One batch was lost to my own set-up and is not counted: its window for the close was measured while three processes started at once and came out eight times too long, so I stopped that process and ran it again with a fixed window.

### 3.2 The grace, run

**One upload waits for its confirmation; the cancel comes when the server has the text.** Three runs each; the helper as planned; the cancel from a second thread.

| The confirmation comes | What the work sees | Closes | The helper returned after | Closing threads left |
|---|---|---|---|---|
| after 0.3 s | the upload returns and is recorded; no error; the run ends cancelled at its next check | one, by the run's thread | 300 to 304 ms | 0 |
| after 1 s | the same | one, by the run's thread | 1000 to 1001 ms | 0 |
| after 1.9 s | the same | one, by the run's thread | 1900 to 1901 ms | 0 |
| after 2.1 s | `MessagingException("IO Error")` over "Socket closed"; nothing recorded; the server has the text and confirms it | the closing thread at 2000 to 2002 ms, then the run's thread 1 to 5 ms later | 2001 to 2007 ms | 0 |
| never | the same; the server has the text | the same, at 2001 to 2003 ms | 2002 to 2004 ms | 0 |

"Closing threads left" was counted at the helper's return and 2.3 s later: none either time. The latch is held by that thread only and goes with it.

| Case | Result |
|---|---|
| **A cancel before entry** | the work still starts; in my model it makes one login before the loop's check ends it. One close, by the run's thread. The closing thread, started at entry, ends at the latch and closes nothing |
| **The work ends in the moment the grace runs out** (the confirmation 1950 to 2050 ms after the cancel, 300 runs) | 218 recorded with one close; 77 cut with two closes; **5 recorded with two closes and no error:** both closes fell together and did no harm. No hang, no exception of another class, no thread left |
| **A cancel while the first message opens its folder,** mobile-like link | cancel at the start of the pass: the close after 2 s found the run in its upload before the text was out; cut, nothing on the server. Cancel 0.3 s into the pass: the close found the run in its upload **after** the text was out; cut, nothing recorded, the server has the text. Cancel 0.6 s or 1.2 s in: the pass ended inside the grace (1.8 s and 1.2 s after the cancel), recorded, nothing cut |
| The same on a poor link | every time the close found the run still in its logins: cut, nothing on the server |

The server counted three logins for a run's first message (one for the check of the settings, two for the folder), as the planner's count says.

### 3.3 Second copies, with and without the grace

Each run uploads six small messages (four on the two slow links). The cancel comes at a random moment of the whole run. **"Second copy" here means: at the end the server has the whole text of a message that the run did not record.** Whether the owner's server then stores it, and keeps one copy or two, the model cannot say.

| Link (my model) | Cancels | No grace | Grace of 2 s (the plan) | Grace and a check right before the upload |
|---|---|---|---|---|
| fast: login 0.33 s, first pass 0.95 s, later pass 0.23 s | 400 | 132 | **0** | not run |
| mobile-like: 0.8 s, 2.55 s, 0.65 s | 400 | 133 | **32** | 0 |
| poor: 2.0 s, 7.0 s, 1.8 s | 200 | 54 | **13** | 0 |
| a server that confirms after 2.5 s (link as mobile-like) | 200 | 156 | **66** | 52 |

**Where the cancel fell, with the grace:**

| Link | In the check of the settings | In the first message's pass | In a later message's pass |
|---|---|---|---|
| fast | 0 of 110 | 0 of 160 | 0 of 130 |
| mobile-like | 0 of 61 | **32 of 164** | 0 of 175 |
| poor | 0 of 35 | **13 of 77** | 0 of 82 |
| slow to confirm | 0 of 17 | 27 of 60 | 39 of 122 |

- **Without the grace** every cancel in a pass cut a call, and about a third of all cancels left a text the run had not recorded: that is what round 1's S-1 was about.
- **With the grace** a later message's pass always ended in time unless the server itself took longer than the grace.
- **What stays is the first message of a run,** as ruling 215 (2) says: its pass holds two logins, and when more than 2 s of it are left at the cancel, the close falls into its tail. On the mobile-like link every one of the 32 cuts fell after the text was out.
- The runs are short, so the first pass has a large share of them (four in ten cancels). In a run of thirty messages its share is about one in ten.

### 3.4 The state without a cancel (ruling 216)

Through the library; a server that reads nothing after its go-ahead; an upload whose end fills the send buffer; the read's time-out set to 5 s on the connection in place of the 120 s; no close by the app.

| | Conscrypt 2.8.0, engine socket | The JDK's TLS |
|---|---|---|
| After the time-out (looked at 13 s after the upload began; two runs each) | the run's thread had not returned: it stood in `ImapConnection.close()`, in a socket write under the TLS socket's close | the same |
| A close by the app then | returned within 1.4 to 6.2 ms and ended nothing: 6 s later the thread was still there | did not return within 4 s; the thread was still there |
| When the server dropped the connection | the thread returned within 1.8 to 7.1 ms, with the read's time-out as its error | within 1.0 to 1.7 ms, the same |
| With 1 KiB less in the buffer | returned at the time-out, after 5.0 s | returned after 10.0 s (its close waits once more for the peer) |
| **On the code of HEAD** | **the same,** to the frame | **the same** |

**I see what the planner saw.** The run does not return, the turn would stay taken, a later cancel does not help, and it is as at HEAD: the planned code does not touch that `close()`. Limit (6) of Rule 9 says it; its words "reasoned …, run by nobody" are overtaken, as the plan's section 11 already tells the orchestrator.

## 4. The points asked

**1. The races again.** Section 3.1. They hold on the code as it now is.

**2. The grace.** Sections 3.2 and 3.3. No closing thread and no latch is left behind; the thread that cancels never waits; two closes at the edge are harmless.

**3. Ruling 215 (2).** Right, in each part, and now run in a model.

- **Is 2 s a sound figure?** For a later message, yes. Its pass is one `NOOP`, the `APPEND` and the confirmation: some tenths of a second to about a second on a mobile network against a large provider (general). For the first message of a run, no figure of a few seconds is safe: two logins, each with a connect, a TLS handshake and the server's own time to check a password, take about one to three seconds together (general). The device step measures both.
- **What an expert would build to narrow it:** S-1 below. A check right before the upload removes the first-message case entirely in my model. A longer grace does not: it helps only a slow confirmation, and it lengthens the time a run that really hangs keeps its turn. A grace that looks whether the upload is past its last byte needs the library to say so and a second limit behind it; more code in the vendored library for less than the check gives.
- **Not a demand to rebuild.** The grace as built has no defect.

**4. The state without a cancel.** Section 3.4.

**5. Android.** Section 6.

**6. The device step.** Section 7.

**7. The tests.**

- **The grace test** (a reply half a second after the cancel) fails only if the machine stalls for 1.5 s between the cancel and the reply's read. In my runs the grace's edge was sharp: a reply 1.9 s after the cancel was recorded every time, and the helper's own overhead was 4 ms at most.
- **The eighth test and the test after `close()`** have no timing in them at all. The eighth runs on the test's own thread, so "on the run's own thread" compares the right two threads (read).
- **The widened margins** (1.5 s on either side of the guard, about 3 s under AC-1's bound) are right in their arithmetic; I checked the planner's reckoning under M-12 where mine had been wrong.
- **Would I trust them with four test processes at once?** Yes, with row D12 as the answer to the rest. One caution from this pass: on this machine a sequence of 0.2 s once took 1.7 s on average while three Java processes started together. Stalls of more than a second do happen at a process's start. The timed parts of these tests come after the class's set-up and after the connection's first commands, which is where they should be.

**8. Anything else.** C-1 to C-4 below. And one observation without a recommendation: the check at the head of `open()` also means that the run's thread sends no further command on an aborted connection whose socket is not closed yet, which is the tidier behaviour.

## 5. Findings

**Must:** none.

### Should

**S-1. Give the second-copy record the run's figures and a cheaper form of its option (a).**

- **What the texts say.** 3.7, R11, the hand-over's record 4 and Rule 9 say of the second copy after a cancel: "Reasoned; run by nobody." And record 4 prices option (a), a check right before the upload, at a change of `appendBatchAndUpdateWatermark` into a suspend function, with thirty direct calls in three test classes.
- **Run.** Section 3.3: the case is real in a model of the planned helper around the library, it comes from the first message's pass, and a check before the upload removed it (0 of 400 and 0 of 200, against 32 and 13). It did not remove the slow confirmation (52 of 200 against 66).
- **Source.** The check needs no change of that function. `backupCursors` is a suspend function already. It can call `transport.openFolder(type, …)` itself, ask `ensureActive()`, and then call the function as it stands: the adapter hands out the folder it has (`K9MailTransport.java`, `openFolders.get(type)`), so the second call makes no command. Two lines. Searched in the tests: one expected list of calls (`LateVisibleSmsBackupTest.kt:408`) and one ordered Mockito check name `openFolder`; a transport double would see one more `openFolder` for each message.
- **Recommended.** In record 4: these figures, this form of option (a) beside the plan's, and "run in the depth check's model" in place of "run by nobody". The contract's sentence waits for the orchestrator, as the one of limit (6) does. Nothing in the build changes.

**S-2. The device step will usually not show what it was added for; add one tap that does.**

- **Why.** Step 5 taps "Stop" at a count of 3, in a later message's pass. With the grace that pass ends in time (section 3.3: 0 of 387 later-pass cancels on the three links with a normal server). The plan says so itself: "none is expected", and "if nothing is cut, it shows the grace on Android but not that a close ends a read there". So the base of the whole cure, that a close from another thread ends a read on Android's TLS socket, stays unseen.
- **Recommended: a step 5b,** after step 5 has been judged. Thirty more SMS; `tap "Backup"`; `tap "Stop"` as soon as the screen shows the backup at work and before its count shows 1. That tap falls in the check of the settings or in the first message's pass. If more than 2 s of that pass are left, the close comes under it and the capture has the line of the cut call with the exception's class and text: the first sight of the close on Android. Judge it by step 5's own table. "Observed" without a cut means the pass was short or the tap fell in the check of the settings: repeat at most twice.
- **Cost.** A second copy of the first test SMS is possible; in my mobile-like model one such cancel in five left one. It is a test SMS, and the step's count shows it.
- **A second way, if the allowance permits it** (general; I do not know whether the present emulator honours it): the emulator console's own network delay, set before step 5 and taken back after it. It changes nothing in the phone's image. Every pass then lasts longer than the grace, and step 5 as written gets its cut.

### Could

**C-1. The closing thread's wait can end the process if that thread is ever interrupted.** `workEnded.await(…)` throws `InterruptedException`, and it stands outside `closeQuietly`'s `runCatching`. An exception that leaves a plain thread ends an Android app (general). Nobody holds that thread, so nobody interrupts it today. If the helper is touched again: the wait inside the same `runCatching`.

**C-2. The 2 s and the 5 s are of running time.** The grace is waited on a monotonic clock that stops while the phone sleeps (general). After a stop by the system no wake lock is left, and the phone may sleep or the process may be frozen before the grace is over (general). The close then comes when the process next runs, which is also when the next backup starts and asks for the turn. Harmless; one clause for "within 5 s of the cancel" if the contracts are opened again.

**C-3. Step 5's table has no row for a tap that falls too early.** If "Stop" lands before the count shows 1, the outcome is not "not conclusive": it is step 5b's case, and it is judged as "Observed, with a cut" or "Observed". One line.

**C-4. The log may cite this pass** for the grace and for the second copies, as a model outside the app: the planned helper, the real library, a scripted server with assumed delays.

## 6. Android: the list brought up to date

Unchanged from the first round unless named here.

| Point | Kind | Finding |
|---|---|---|
| The kind of TLS socket by API level; the order of the engine socket's close; the signal to blocked threads on a plain close; `SO_LINGER`; StrictMode | source | as in round 1; now in the plan's 3.4 and in Rule 9 |
| A cancel from WorkManager's task thread | source (class files 2.9.1, round 1) | the handler runs there and only starts a thread; with the grace it still returns at once (`job.cancel()` 0.1 to 1.5 ms in round 1's model; the grace is waited on the closing thread) |
| A thread that waits up to 2 s for each cancel | run; general | one daemon thread for each helper a cancelled run is in, two at most; it ended at the latch in every run of mine. It holds the transport and the latch, nothing else |
| The latch | source | a plain `CountDownLatch` of the helper's frame; no reference outside the helper and the closing thread |
| The wait on a sleeping phone or in a frozen process | general | C-2 |
| An interrupt of the closing thread | general | C-1 |
| The file-descriptor kind of socket (Android 7 to 10) | **unknown** | never run; the plan and the contracts say so |
| A close that ends a TLS read on Android | **unknown until run** | step 5 as written will usually not show it: S-2 |
| How long a pass lasts on the owner's phone and server | **unknown until run** | step 5 records it; it decides how often the first-message case arises |
| A blocked write, a full send buffer with or without a cancel, a trickled record on Android | **unknown** | each needs a server that misbehaves |

## 7. The device step as the plan now writes it

**Sound, with S-2 and C-3.**

- **The capture.** The tag is `SMSBackup+`; the two lines that begin a pass are written with `Log.v`, the confirming lines with `Log.d` (read in `BackupWorker.kt`). The step's command and its table of levels are right.
- **The times.** First line to third is the pass; second to third is the folder, the upload and the confirmation. For the first message of each backup by itself, and the smallest, middle and largest of the later ones: these are the figures the grace needs.
- **"Observed", "with a cut", "not conclusive", "a finding"** are told apart by things the capture and the count can show, and "a later message's pass of more than 2 s" is rightly a finding.
- **"One of the thirty texts is there twice, the one whose upload was in flight at the tap"** is right: after the cancel the run begins no further pass.
- **Does it show what I wanted?** The helper under the real WorkManager, the turn, the next backup, the pass times: yes. The close on Android's TLS: only if a cut happens, and at a count of 3 it will usually not (S-2).

**If "Stop" lands in the first message's pass and a second copy appears.** It is the case of ruling 215 (2), seen on the device, and by the step's table no finding. What the orchestrator should do:

1. Record it as "Observed, with a cut", with the exception's class and text, the first pass's times, and how long after the tap the cut came.
2. Not repeat the step to get a clean run. The run with the cut is the more valuable one.
3. Put it into the second-copy record as its first measured case, with the pass times: they say whether option (a) is worth its cost.
4. Leave the second test SMS in the owner's label, and note it, so that a later check's count expects it.
5. Tell the owner in the hand-over's words that "Stop" in the first seconds of a backup can leave its first message twice.

## 8. What rests on what

| Statement | Basis |
|---|---|
| Blobs and edits | run: the plan's tool in a clone of `1286951b` |
| The races; the calls after a close; the state without a cancel, on both builds | run: my probe, through the mail library, loopback |
| The grace's table; the edge; the cancel before entry; the second copies | run: a model. The helper is the planned text; the work is my stand-in for the worker's loop; the connections are unencrypted; the server's delays are assumed |
| How long a login and an upload take on a mobile network | general knowledge; the device step will measure it |
| The scheduler; the levels of the log lines; the adapter's kept folder; the tests that name `openFolder` | source, read or searched in this pass |
| Android | as section 6 |
| The results of the app's tests | read; first real trial at the red run |

**Not verified.**

- Nothing on Android. No test of the app has run.
- The worker itself under a cancel early in a pass: my model has no conversion, no progress and no preferences between its check and its upload.
- What the owner's server does when a client goes away after the last byte of an upload, and what it does with one Message-ID twice.
- The check before the upload as a change of `BackupWorker.kt`: it is one line of my model and a search of the tests, not a compiled edit.
- The grace on an encrypted connection: the model's server is plain. The close itself ran on TLS in the races.
- Whether the emulator honours its console's network delay.
- The file-descriptor kind of socket; API 30 to 32.
- The injections, and the plan's steps beyond `tests`, `fix` and the two `state` calls.

## Phase Completion Report
---
story_id: "BUG-049"
phase: "plan-gate/expert-depth-check"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/BUG-049/expert-depth-check.md"
errors: []
notes: "Pass 2: PASS with recommendations, 0 must, 2 should, 4 could. Round 1's must and shoulds are answered; two sentences of round 1 were mine and wrong (the INCOMING replace; the guard's figures) and are named. Runs on the code as now planned: 23,000 race runs without a connection left open, a hang or an unexpected exception class, and every call after a close failed with the library's own exception. The grace, run with the planned helper around the library: confirmations after 0.3, 1 and 1.9 s recorded, after 2.1 s and never cut at 2.0 s; no thread or latch left. Second copies in the model: without a grace about a third of random cancels; with it 0 of 400 on a fast link, 32 of 400 on a mobile-like link, all from the first message's pass, as ruling 215 (2) reasons. The state without a cancel is as the planner ran it and as at HEAD. S-1: figures and a cheaper form of the check before the upload for the second-copy record. S-2: the device step at a count of 3 will usually show no cut; one more tap in the first message's pass would show the close on Android."
---
