---
artifact_type: plan   # the value every other plan of this sprint and the framework's template carry
story_id: "BUG-049"
gate_id: "planning"
checkpoint: "planning"
verdict: "PASS"
agent: "Solution Architect"
timestamp: "2026-12-26T01:11:09Z"
iteration: 1
amendment: "A4"   # after CR-024 and ruling 215: words and one comment of the planned code (A3: code, tests, injections; A2: comments and words; A1: words only)
base_commit: "1286951b"   # CR-024 implemented (documents only); the code is as at 8e441332
contracts_verified:
  - CNTR-MODERNIZATION-004   # v7, corrected in place by CR-024 (implemented): Rule 9 and Error Handling read again for A4
  - CNTR-MODERNIZATION-007   # v4, corrected in place by CR-024 (implemented): Rule 7 read again for A4
  - CNTR-MODERNIZATION-006
risks_identified: 11
---

# Implementation Plan: BUG-049 — A Backup That Waits for the Mail Server Gives Its Turn Back

**The cure, part 1 (AC-1):** the worker closes each mail transport a backup run has used: when the run's work has ended, and **when the run is cancelled, after a grace of 2 s in which the work may end by itself** (Amendment A3; ruling 213 (4)), from a thread of its own. Closing ends every connection the transport has made (pooled or in use; one whose connect is in flight as soon as it is connected) and lets it open none afterwards. A thread that waits for the server in a read or a TLS handshake, or in a write on an unencrypted connection, gets an I/O error, the run unwinds, and the turn is given back. A cancelled run ends as a cancellation, not as a mail failure. **A write that is blocked on an encrypted connection is not ended by the close** (Amendment A1; ruling 210). **Nor is a read on such a connection while its send buffer is full:** it ends by its own 120 s, and whether the turn is free then depends on the kind of TLS socket (Amendment A3; ruling 213 (3); 3.4 as Amendment A4 has it). After a close every later operation fails with a `MailException`, also a second upload to a folder that was open (Amendment A3; ruling 213 (1)).
**Part 2 (AC-2):** **no read of the server's answer begins later than 300 s after the last byte the app has sent.** It is no total for a command. It lives in the vendored `ImapConnection`, at the one place where a connection's streams are set up, and needs no thread. The upload of a message's text is not counted: every block that is sent starts the time anew, so the size of a message and the speed of the link do not matter. **Three ways past the limit stay, as known gaps** (Amendment A1): a write the server does not take, a read under way on an encrypted or a compressed connection, and a go-ahead that the server repeats (3.5, 3.6).
**The price:** the mail port gets one operation, `close()` (CNTR-MODERNIZATION-007), two approved sentences of CNTR-MODERNIZATION-004 change, and the vendored library gets 160 lines in two files (SC-1; 136 before Amendment A3, 123 before Amendment A2). The change record CR-023 came before the plan gates; a second one, CR-024, has corrected the two contracts to Amendment A3 and is implemented (section 11); Amendment A4 brings the plan's words, and one planned comment, to the contracts as they now stand.
**The tests:** one new class, 10 tests with real threads and real sockets on the loopback address (1106 becomes **1116**): 8 fail first, 2 are guards. 16 injections, and 3 of earlier work items run again. **23 Gradle runs in two developer sessions** (16 and 7). (Before Amendment A3: 7 tests, 13 injections, 20 runs.)
**What was done for this plan:** the mechanism was run in two models outside the repository (section 13): the library's own class files against a scripted server, as at HEAD and with the planned changes, and the worker's helper with kotlinx-coroutines 1.7.3. **The read side of the defect is reproduced at the library's level for the first time.** For Amendment A1 a TLS probe and a second library probe were added. For Amendment A3 a third library probe (uploads after a close, the limit and the folder, `skip`, a close that throws), a model of the grace and a run of the widened guard were added. For Amendment A4 a sixth probe ran a read behind a full send buffer on two desktop TLS implementations, with and without a close by the app. No test of the app was run.

Short names: `IMAP/` = `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/`; `Conn`, `Store`, `Folder` = `IMAP/ImapConnection.java`, `IMAP/ImapStore.java`, `IMAP/ImapFolder.java`; `Adapter`, `Port` = `K9MailTransport.java`, `MailTransport.java` in `app/src/main/java/com/zegoggles/smssync/mail/transport/`; `BW`, `WC`, `Turn`, `RW` = `BackupWorker.kt`, `WorkerCancellation.kt`, `BackupTurn.kt`, `RestoreWorker.kt` in `app/src/main/java/com/zegoggles/smssync/service/`; `Server` = `app/src/test/java/com/zegoggles/smssync/mail/transport/ScriptedImapServer.kt`. Line numbers are those of HEAD `51537844`; the code of `05c80659` and of `1286951b` is the same. "Probe" and "model" = section 13. Every statement about the code says how it is known: **read**, **traced** (followed call by call), **modelled** (run in a model), or **not run**.

## Amendment A4 (after CR-024; ruling 215)

CR-024 is implemented (commit `1286951b`, documents only; the code is as at `8e441332`). The two contracts now say what Amendment A3 builds, in three points more exactly than the plan did, and ruling 215 corrects a reason that ruling 213 (4) had taken from the depth check. **A4 changes words and one comment of the planned code. No statement of code, no test, no injection, no step and no expected set changes.**

| Point of the brief | Result | Place |
|--------------------|--------|-------|
| 1. Ruling 215 (1): an arriving SMS does not cancel a running `INCOMING` backup | **Corrected.** Read in the scheduler: the trigger's worker is the only caller of `scheduleIncoming()`; the trigger is a periodic request of 15 minutes; it enqueues one delayed `INCOMING` backup with `REPLACE`. A cancel during an upload comes from "Stop", a new start of the same kind, the system's stop of a long run, or the trigger firing again while an `INCOMING` backup still runs: ordinary, not frequent. The wrong sentence stood in 3.7 and in one row of section 15; no planned comment and no test comment had it | 3.7; section 15 |
| 2. Ruling 215 (2): when a second copy can arise | **Corrected:** not "a server that takes longer than 2 s to confirm". The 2 s count from the cancel; what must end in them is the rest of the loop's pass in flight; a second copy can arise when it does not and the close then falls between the upload's last byte and the return of its call. **The logins of a first message, as read and run:** the folder of a run's first message is opened over **two new connections: two logins, a `STATUS`, a `NOOP` and the `SELECT`;** a later message of the same kind has a `NOOP` and its `APPEND` only; the first message of a second kind has one login. The hand-over has a second-copy record with the two options, their costs, and what each means for the tests | 3.3; 3.7; "The grace's figure"; section 8 (AC-3); section 10, step 5; R11; section 12, hand-overs (U-089; record 4) |
| 3. The full send buffer at a cancel, stated flatly | **Conditioned, as the contracts have it:** the read ends by its 120 s; with the engine kind of socket the run then ends and the turn is free; with a TLS whose second close waits behind the first the turn stays taken; the kind over the file descriptor is not known. **One planned comment changes: the helper's (E-17).** The javadocs of `abort()`, `abortConnections()` and the port's `close()`, the comment in `BW`, `NOTICE` and the test class speak of the read only, or not of it, and stand: read again, word for word | E-17; 3.4; R1; section 8 (AC-1); section 11, row 5 |
| 4. The same state without a cancel | **Stated, and run.** The sixth probe ran it through the library on both desktop TLS implementations: after the read's time-out the run's thread stayed in the library's own close of the connection, and a later close by the app did not end it. It agrees with what limit (6) and known gap 6 state as reasoned | 3.6; section 8; R1; the watchdog record; section 13 |
| 5. Section 8 | The tests' limits are 1.5 s and 4.5 s in the words for AC-2; the "only read" list has a cancel early in a pass, the pass times, and the state without a cancel as run in a probe only; rulings 208 to 215 in section 8, in C3 and in the verdict | Section 8; C3; Verdict |
| 6. Section 10, step 5 | The capture at verbose level with the exact command; the three lines of a pass with their levels; what to record for a first and for a later message; what a second copy looks like in the count, and that it can arise and need not | Section 10 |
| 7. Section 11 | CR-024 is implemented and the contracts' texts govern; rows 5, 10, 11 and 19 corrected as the record departs; no version step (ruling 214 (2)); CR-023's table names rulings 208 to 215 and the amendment current at the build; the point on `"transport-close"` corrected (SC-4 (5)); one sentence of the contracts that this amendment's probe overtakes, for the orchestrator | Section 11 |
| 8. Start conditions | C2 reads both records as `implemented` and was checked on the documents of `1286951b`: `1`, `1`, `0`, `1`, and ten times `yes`. The replay's base is that commit | C2; section 13 |

**The nine points of CR-024 for the plan** (Scope Concern SC-4, (1) to (5); the review's second pass, 6 to 9): (1) and (8) in point 5; (2) and (6) in point 3; (3) and (5) in point 7; (4) and (7) in points 1 and 2; (9) in points 5 and 6.

### The comment of E-17 that changed (its third paragraph)

Before:

```
 * itself; or while its send buffer is full, when a read of the work ends by its own limit of
 * 120 s, the turn is then given back, and the closing thread and its socket stay until the
 * operating system gives the connection up: one of each for every such cancel.
```

Now:

```
 * itself; or while its send buffer is full, when a read of the work ends by its own limit of
 * 120 s. What follows then depends on the kind of TLS socket. With the engine kind, as far as
 * it was run, the run ends and gives its turn back, and the closing thread and its socket stay
 * until the operating system gives the connection up: one of each for every such cancel. With
 * a TLS whose second close waits behind the first, the run stays in its own close of the
 * connection and keeps its turn. What the socket over the file descriptor does (Android 7 to
 * 10) is not known.
```

### What moved, and what did not

| File or state | Amendment A3 | Amendment A4 | numstat |
|---------------|--------------|--------------|---------|
| `WC` | `ffc0734baed3265fc382cf29ef3881702a0a2d7c` | `0c10fc2105e1b3b431ba0b158c16c1d7ac9bf727` | `57 0` → `61 0` |
| `bug049.py` (T-1) | `58d57f2bbaf6e0d3fd418fabad5b331de608ca8a` | `0c75d813132f131f8504f5d7687524193af5ea0c` | - |
| M-1 | `739468034d1e81e24be65a8e1a081fa9f0f80b54` | `e38cd20b1693d776f1d8f393a19d273db0838b67` | |
| M-2 | `c108f3df9cf57ab5602c67833d78b264a6f2b62c` | `d1ecd5abf3780da5b290ac36614670810d8a1c5d` | |
| M-14 | `3cf491c649395c3f9bfacd90405f5fb99f3a0b0d` | `005150228f59b3255bb7338392a7030944e070bf` | |
| M-16 | `e7a91ac8fb83f1afe2caf828e4b41e0992326891` | `382802c26dbacf3d6ba9adef34f5b9197e8611fa` | |

**Did not move, checked by extraction from this text and by the tool in a fresh clone:** `Conn` (`30f38e37…`, `108 3`), `Store` (`d2b326c4…`, `52 1`), `NOTICE` (`84940f38…`, `19 0`), `Adapter` (`b13fe7a7…`, `9 0`), `Port` (`6234feb2…`, `24 0`), `BW` (`e0f4b4fa…`, `10 2`), `Server` (`ba850354…`, `15 2`), `Turn` (`0e892529…`), `HungConnectionTest.kt` (`f91e8969d51fa4d1fa02a4610c33a0e367aff8f9`), and the fifteen injected states M-3 to M-13, M-15, R-86-6, R-86-13 and R-51-5. The JaCoCo line counts, the close-out searches and every expected set are those of Amendment A3: a comment has no line of code.

**What was run for this amendment** is in section 13 ("For Amendment A4"): the sixth probe, the count of the logins, the reading of the scheduler, and the replay on a clone of `1286951b`.

## Amendment A3 (after the plan gates' first round; ruling 213)

The three plan gates ended FAIL at their first round, none on the design (`plan-review.md`, `contract-verification.md`, `expert-depth-check.md` in this folder). Ruling 213 decided what follows from them. **This amendment changes the planned code in four places,** adds three tests and three injections, corrects six planned comments and the plan's words, and lists for a second change record (CR-024) every sentence of the two contracts that it makes untrue or incomplete. The contracts are corrected by CR-024 before the gates' second round (ruling 213 (7)); start condition C2 reads them as CR-024 leaves them.

### The four changes of the code

| # | Change | Lines | Edit | Why |
|---|--------|-------|------|-----|
| 1 | **`ImapConnection.open()` asks the abort flag first,** before `if (open)` and before the check for "open() called after close()". The check before `connect()` is gone (the head has taken its place); the one after `connect()` stays | 3 added (two of them a comment), 1 moved | E-4, in two places | Contract verification B-1; ruling 213 (1). An aborted connection now fails with an `IOException` however often it is asked, so every later operation fails with a `MailException`. `ImapFolder.java` is not touched |
| 2 | **The grace:** the thread that a cancel starts first waits for the work's end, for `CANCEL_GRACE_MS = 2_000L` at most (a latch that the helper's `finally` counts down), and closes only if the work has not ended | 8 of code in `WC`, two of them imports | E-16, E-17 | Depth check S-1; ruling 213 (4). A cancel no longer cuts an upload that ends within 2 s of the cancel (A4: the 2 s hold the rest of the loop's pass in flight, 3.7) |
| 3 | **`AnswerInput.skip(long)`** skips by way of the watched reads | 13 | E-6 | Contract verification S-1. The stream's own `skip` would read from the socket without the limit being asked |
| 4 | **`abortConnections()`** closes every connection also if the close of one throws a `RuntimeException` | 4 | E-10 | Depth check C-1. `close()` MUST NOT throw, and the other connections must not stay open |

The words are in section 4 (E-4, E-6, E-10, E-13, E-17) and, in full, in `T-1`.

### The grace's figure: 2 s

- **What must end within it (corrected by A4; ruling 215 (2)).** Not only the server's confirmation. The 2 s count from the cancel, and what must end in them is the rest of the loop's pass in flight: the conversion of the message, the opening of its folder, the upload and its confirmation (3.7). For a later message of a kind that is one `NOOP`, the upload and the confirmation: tenths of a second on a healthy link (general knowledge; no network was used for this plan). For the first message of a kind the folder is opened first: two logins and a `SELECT` for the first kind of a run. How long a pass lasts on the owner's phone and server is not known; step 5 of section 10 records it.
- **Low enough that the bound of 5 s stands.** The bound is now made of: the grace of 2 s; the close and the release of the blocked thread (0 to 15 ms in the planner's models; in the depth check's runs through the library 0.2 to 3.5 ms for a thread that waits for a reply and 73.5 ms at worst for a connection that was being opened; 30 ms at most for a close under five processes of load); the run's own unwinding, which makes no network call. What is left of the 5 s, close to 3 s, is room for a loaded machine. The test asserts 5 s and expects about 2 s.
- **The thread that cancels never waits:** the grace is spent on the closing thread, which a cancel starts as before. `job.cancel()` took 0.2 to 3.9 ms in the model.
- **1 s** would leave more room and cut more uploads; **3 s** would leave 2 s of room, which four test processes at once can use up. The depth check proposed 2 s.
- **When a second copy can still arise (corrected by A4; ruling 215 (2)):** when the rest of the pass in flight lasts longer than 2 s from the cancel and the close then falls between the upload's last byte and the return of its call. That needs no slow server. Before this fix a cancel could not leave a second copy: the cancelled run finished its upload however long it took, and that is also why it could hang.

### The gates' findings, one by one

| Gate, finding | Result | Place |
|---------------|--------|-------|
| Plan review **B-1** (I0's `FILE` lines) | **Taken.** `BackupWorker.kt lines=197`, `MailTransport.java lines=0 missed=0`. The lines are counted again with the gate's class filter (`'**/*Test*.*'`, which leaves out the two `BackupWorker$TestableBackupWorkerFactory…` classes): 197 at HEAD, as the gate's own report has it | Section 7, I0 and the coverage table |
| Plan review **B-2** (`newmissed` at E-21's line) | **Taken, by the eighth test** (ruling 213 (2)): `secondAttemptFailsWhileTheRunIsNotCancelled_…`. No reason against it was found: it needs two transport doubles and no wait. E-21's line then returns normally once, and the two lines behind it, missed today, are run | F-1; sections 6 and 7 |
| Plan review S-1 (`newmissed` at I2 too) | Taken | I2 |
| Plan review S-2 ("A slow machine", three points) | **Taken, and two margins widened.** The words are corrected. The trickle's limit is 1.5 s (0.5 s before), so M-12's set holds while the upload's connection is younger than 1.5 s at its `APPEND`. The guard has three waits of 3 s under a limit of 4.5 s (2 s and 3 s before): 1.5 s of room on either side | Section 6 |
| Plan review C-1 (the scan's control) | Taken: a count of `RESULT` lines under the evidence folder | Section 8 |
| Plan review C-2 (the `FILE` lines at I2 and I4) | Taken | I2, I4 |
| Plan review C-3 (the first `failIfAborted()`) | Taken: the check at the head of `open()` has an injection of its own (M-15), and `closedTransport_…` waits half a second before it counts the server's connections | Section 6 |
| Plan review O-1 (CR-023's ninth search) | Taken: the words in I4 and in section 11 | Sections 7, 11 |
| Plan review O-2 (`harness.backup` runs inside `withTimeoutOrNull`) | Noted in 3.1: the helper's job is then a child of that scope's job; the reviewer's model shows that the scope ends normally | 3.1 |
| Plan review O-3; contract verification C-1; depth check C-2 (a connection the library drops without closing leaves the weak set) | Stated under "Not detected, and stated"; a clause for CR-024 | Sections 6, 11 |
| Plan review O-4, O-5 | No change: the forms the steps use work as written; `./gradlew --status` builds nothing | - |
| Contract verification **B-1** (an unchecked exception across the port after `close()`) | **Taken, in the code** (ruling 213 (1)). Test `afterClose_everyLaterOperationFailsWithAMailException_alsoOnAFolderThatWasOpen`, injection M-15. Run in the third library probe: before, the second upload threw `IllegalStateException`; now all three fail with "The connection was closed by the app". 3.9 (c) is corrected | E-4; 3.2; 3.9 (c); section 6 |
| Contract verification S-1 (`skip`) | Taken, in the code. No test of the app: no input was found that reaches the place. Run in the probe on the class itself | E-6; 3.5 |
| Contract verification S-2 (the XOAUTH2 login repeats a continuation too) | Taken, in words: known gap 8 and limit (8) name it (CR-024); the watchdog record's member (iv). No code | 3.5; sections 11, 12 |
| Contract verification S-3 (three duties of Rule 7 that nothing shows) | **Two shown, one read.** "Every later operation fails with a `MailException`": the new test and M-15. "The close at the end on the run's own thread, before the turn is given back": asserted by the eighth test ("closed 1 time(s), on the run's own thread, inside its turn"); M-2 and M-5 prove the count, no injection proves the thread and the turn. "`close()` MUST NOT throw": read only, and made harder to break by change 4 | Section 6; section 8 |
| Contract verification S-4 (U-089 never sees a run that hangs) | Taken: the hand-over | Section 12 |
| Contract verification C-2 (the bracket in Error Handling) | For CR-024: one clause | Section 11 |
| Contract verification C-3 (the adapter's javadoc lacks "it can wait") | **Declined,** as the report itself leaves it: the javadoc points to Rule 7, and the adapter keeps its blob and its pair `9 0` | - |
| Contract verification O-1 (`BackupWorker` as "the one caller") | For CR-024: the call stands in the worker's helper | Section 11 |
| Contract verification O-2; depth check C-3 (the handler cannot start a thread) | **Accepted and stated; not wrapped.** An app that cannot start a thread cannot upload either, and a swallowed error would hide a cancel whose close never came | R8 |
| Depth check **M-1** (a close does not free a reader behind a full send buffer) | **Taken, as a stated limit** (ruling 213 (3)): 3.4 has a row for it; the six planned texts say it (`abort()`, `abortConnections()`, `close()`, the helper, `NOTICE`; 3.4's first row); R1; section 8's words; CR-024 | 3.4; E-6, E-10, E-11, E-13, E-17; sections 8, 11, 12 |
| Depth check **S-1** (a cancel cuts an upload before its confirmation) | **Taken, and built: the grace** (ruling 213 (4)). Test `cancelledDuringAnUploadTheServerConfirmsInTime_…`; injections M-14 (no grace) and M-16 (the work's end is not told to the closing thread) | E-17; 3.3; 3.7; section 6 |
| Depth check S-2 (a device step) | Taken, as the orchestrator's (ruling 213 (5)) | Section 10, step 5 |
| Depth check S-3 (which kind of socket Android makes) | Taken, in words | 3.4; sections 8, 13 |
| Depth check S-4 (the closing thread that stays) | Taken: the helper's comment and R1 | E-17; R1 |
| Depth check C-1 (`abortConnections()`) | Taken, in the code | E-10 |
| Depth check C-4 (more room for the guard) | **Taken with other figures.** With the proposed 5 s and waits of 2 s the guard passes under M-12 (run in the probe: returned normally after 6187 ms): the third read begins 4 s after the streams were set up, inside the 5 s, and a read that began in time is not cut. With 4.5 s and waits of 3 s it is cut after 6280 ms under M-12 and returns after 9272 ms on the planned code | Section 6 |
| Depth check C-5 (`LOGIN`, not `AUTHENTICATE PLAIN`) | Stated under "only read" | Section 8 |
| Depth check C-6 (WorkManager 2.9.1's foreground service has no `onTimeout`) | Taken: the hand-over to U-073 | Section 12 |
| Depth check C-7 (the log may cite the gate's runs) | Taken: the log names them as the depth check's probes on desktop, not as tests of the app | Section 8 |

### What moved, and what did not

| File | Amendment A2 | Amendment A3 | numstat |
|------|--------------|--------------|---------|
| `Conn` | `7c8eb6fd66958494387cfc60698c5f65884a93c5` | `30f38e37f1327385835f1805537cd2b50414e865` | `89 3` → `108 3` |
| `Store` | `4cba7fe4e61282eddfbe7f003df885d4f51dd2b6` | `d2b326c4a42e373ce93edfd77e2a0186044d07d8` | `47 1` → `52 1` |
| `NOTICE` | `cc5ff0e9f57b3290cbbcd15a7a378bb686854cfb` | `84940f3873423457dea2b5a03baf210424ceae41` | `15 0` → `19 0` |
| `Port` | `82b397e4abbd380a79fad33cbcd50024bb7cb7ee` | `6234feb262155bf7e2da61605609058e5457bcae` | `20 0` → `24 0` |
| `BW` (one comment) | `950c7b680aa5d4574c55bccb90bbd91e88205353` | `e0f4b4fafd5f44c11405839e43571ca33f04bad2` | `10 2`, the same |
| `WC` | `ca4667f41f347cd47bad510d6e50fb7dd321dd6d` | `ffc0734baed3265fc382cf29ef3881702a0a2d7c` | `38 0` → `57 0` |
| `HungConnectionTest.kt` (F-1) | `b09aaf20e8160d6ea10bb27a08be12be7df97a51` | `f91e8969d51fa4d1fa02a4610c33a0e367aff8f9` | 340 → 490 lines |
| `bug049.py` (T-1) | `3593955427576fdeca0355694756f16eb4bf6c72` | `58d57f2bbaf6e0d3fd418fabad5b331de608ca8a` | - |

**Did not move:** `Adapter` (`b13fe7a7b1ef45779f4906d170fd5152ae03a941`, `9 0`: the pair CR-023's close-out table names), `Server` (`ba850354f2deb38f308c9c8d7528fef418175005`, `15 2`), `Turn` (`0e892529f97c43bb685e2ce7cbae4dd2377151d4`), and the injected states M-6 (`9047f5831f4406ac0da39a4340b2c63fc8e44066`) and R-86-6 (`ab5bc6de20824dd15f08524a46e7dad5991c664b`). Every other injected state has a new blob, and M-14 to M-16 are new:

| State | Blob | State | Blob |
|-------|------|-------|------|
| M-1 | `739468034d1e81e24be65a8e1a081fa9f0f80b54` | M-11 | `793e86648e1af38a4ce82d37cc33b4adc7c49e76` |
| M-2 | `c108f3df9cf57ab5602c67833d78b264a6f2b62c` | M-12 | `57deb3f05b63d9fcfd5d306a5a087a824306300d` |
| M-3 | `2f17607e6430eb760933bb980e3f03ae0fadf91c` | M-13 | `228528ee79e61dbb3a19b6b609cecc29e624eefa` |
| M-4 | `73ec189e1a4dea90cb36d66ee69095ba8310143e` | M-14 | `3cf491c649395c3f9bfacd90405f5fb99f3a0b0d` |
| M-5 | `34b4d7b03086aceaa899e6f0d66a78b29819941f` | M-15 | `4b07c75d5e7b9ba6843b7e5a17053cff8a6fed62` |
| M-6 | `9047f5831f4406ac0da39a4340b2c63fc8e44066` | M-16 | `e7a91ac8fb83f1afe2caf828e4b41e0992326891` |
| M-7 | `d68d8384ccffb7374c99319b7b6d173b1c0a65d0` | R-86-6 | `ab5bc6de20824dd15f08524a46e7dad5991c664b` |
| M-8 | `c8041c8ad5af67acc0fa4971cf7f22e94893301e` | R-86-13 | `b0bf5d9e5952312ba8db28c0488a2d7cc11470cf` |
| M-9 | `ce2c28582a4d1403d9353228e7827e4356988885` | R-51-5 | `c09049c07ca5cd3b047c40f5c07987fc59394408` |
| M-10 | `6860008186dfa313bdf86a97e5b9eeb5560f4b60` |  |  |

**Checked by extraction from this text:** F-1 and T-1 have the blobs above; the tool taken from the plan applies every edit in a fresh clone of `05c80659` and gives the end blobs and the eight numstat pairs of section 4; each of the nineteen injected states is applied and restored with its blob.

### What was run for this amendment (outside the repository; no Gradle, no test of the app, no device, no network beyond the loopback address)

- **The third library probe,** on the library's class files with `ImapConnection` and `ImapStore` compiled from this text, and for comparison as Amendment A2 had them:
  - *A folder that is open, a close, three uploads.* A2: the first upload failed with `MessagingException("Unable to get IMAP prefix")` over "The connection was closed by the app"; **the second and the third threw `IllegalStateException("open() called after close()…")`.** A3: all three failed with the `MessagingException`; `checkSettings()` failed the same way; no new connection reached the server; the folder's `close()` returned.
  - *The same under the injections:* M-15 (no check at the head): the first upload failed as it should but made one connection to the server, the second threw the `IllegalStateException`. M-7: both uploads returned normally. M-8 and M-9: both returned normally, over one new connection. M-10: both failed with the `MessagingException`, so that test passes there.
  - *The answer limit and the folder that held the cut connection* (the question of ruling 213 (1)): after an upload the limit had cut, the second and the third upload on the same folder returned normally, on the store's other pooled connection. **The limit alone does not lead into that state.** With the server gone after the cut, the second upload failed with a `MessagingException` ("Cannot connect to host") and the third threw the `IllegalStateException`: that is neighbour (c) of 3.9 as it is at HEAD after any I/O error that is followed by a connection that cannot be made; the limit is one more I/O error that can begin it, and the worker makes no second call (3.9 (c)).
  - *`skip`:* 3000 bytes skipped in three watched reads and none by the stream's own `skip`; `skip(0)` and a negative count gave 0; a skip beyond the end gave what was left; after the limit `skip` threw the limit's `SocketTimeoutException`, also through a `BufferedInputStream` as the library has it.
  - *A close that throws:* a store with five real connections and six whose `abort()` throws: `abortConnections()` returned normally and all five real connections had ended at the server.
- **The model of the grace** (Kotlin 2.4.21, kotlinx-coroutines 1.7.3, assertions on; the helper word for word on a stand-in port; the cancel from a second thread):

  | Case | Result |
  |------|--------|
  | The server answers 500 ms after the cancel | the upload is recorded; the run ends cancelled after 514 ms; one close, on the run's thread; the closing thread closed nothing |
  | The server never answers | the closing thread closes 2000 ms after the cancel; the run ends cancelled after 2002 ms; a second close on the run's thread |
  | The server would answer after 2500 ms | the same as "never": cut at 2000 ms, nothing recorded |
  | The server answers at once | recorded; cancelled after 1 ms; one close |
  | A cancel after the helper has returned | one close, by the `finally`; no closing thread |
  | A run cancelled before it enters the helper, work of 300 ms | the work ran to its end; one close, by the `finally`; the closing thread, started at once, closed nothing |
  | 300 runs cancelled at random moments of a work of 0 to 40 ms | 292 closed once, 0 twice, 8 never entered the helper; no close by a closing thread; no closing thread left 2.6 s later |

- **The widened guard and trickle,** through the library and the edited `ScriptedImapServer`: planned code, limit 4.5 s and three waits of 3 s: returned after 9272 ms; under M-12 cut after 6280 ms; the trickle under a limit of 1.5 s was cut after 1784 ms, and after 1398 ms under M-12.
- **Compiled again, without an error:** the two library files; `Port` and `Adapter` with `-Werror -Xlint:unchecked`; `WC` and `BW`; the test class and `Server` against the fixed classes and against those of HEAD; every one of the nineteen injected states.
- **Counted** with JaCoCo 0.8.16's analyser and the gate's class filter: `BackupWorker.kt` 197 → 200, `WorkerCancellation.kt` 9 → 24, `K9MailTransport.java` 245 → 247, `MailTransport.java` 0 → 1, `ScriptedImapServer.kt` 70 → 77.
- **Replayed** in a fresh clone with a stand-in for Gradle: section 13 says which steps.

## Amendment A2 (after CR-023's review; rulings 210 to 212)

Ruling 210 took SC-10 as (a). Change record CR-023 has had three rounds and passed its second review pass; its edits A-7, A-9, C-4, C-9 and C-10 are the approved words-to-be. Rulings 211 and 212 took the reviewer's points, and ruling 212 (2) asks that no new comment go in that the contract contradicts. A2 corrects **fifteen comments** (eleven in the planned code and in `NOTICE`, four in the test class), and the plan's own words, to what Rule 9 of CNTR-MODERNIZATION-004 and Rule 7 of CNTR-MODERNIZATION-007 now say. **No statement of code changes:** every changed line is a comment, a javadoc or a line of `NOTICE`. The class files compiled from the new text have the same line counts as before (section 7).

| Point of the brief | Result | Place |
|--------------------|--------|-------|
| 1. The javadoc of `close()` (E-13) and the helper's comment (E-17) contradict Rule 7 | **Corrected,** and with them thirteen more: in `ImapConnection` the javadoc of `abort()`, of `setAnswerTimeout` and of the read wrapper, and the comment at its new fields; in `ImapStore` the javadoc of `ANSWER_TIMEOUT` and of `abortConnections()`; the entry in `NOTICE`; two comments in `BackupWorker.kt` (E-18, E-19); four comments of the test class. The adapter's javadoc (E-12) says nothing the rule contradicts and is unchanged, so its pair stays `9 0`. **No injection's old text lay in a changed comment:** each replaces statements only. The faults that were found: "a call … that waits for the server then ends" and "gets an I/O error from its read or write" without the write on an encrypted connection; "has created" and "its work with it"; "the server's whole answer has a time limit" (three times); "also one that is … being opened" | 4; F-1; T-1 |
| 2. The author's four remarks and the reviewer's additions | (a) AC-2 is "met where each read of the answer returns", and the path is named: 3.5, section 8, 14. (b) The owner's advice is written as Rule 9's remedy: hand-overs. (c) Section 11: every row is superseded by its edit of the record; rows 7, 10 and 12 corrected. (d) The evidence for the 5 s names what ran: 3.4, section 8, 13. (e) Section 14, "Functional Suitability" and "Usability" | as named |
| 3. Ruling 211 (1): later bodies fail "at once" only while the server answers | **Confirmed by reading** `Folder:668`, `:1377-1380`, `:86-110` and `Store:318-334`: before each later body fails, the folder's name is built with a connection: a `NOOP` on a pooled one, or a new one with its own lookup, connect and handshake. Run only with a server that answers | 3.8; R2; hand-overs |
| 4. The reviewer's Should 1: transports that are created and never closed | **Confirmed, and the planned code agrees with "has used".** The run calls the port only inside `backupCursors`, and both calls of it stand inside a helper. A transport on which nothing was called is not closed in two cases and has no connection | 3.1 |
| 5. Shoulds 6 and 7: the compressed connection; the limits of the tests; the doubles | Stated: a compressed connection is outside the 420 s (2.2, 3.5); the tests set 0.5 s and 3 s, the default of 300 s is read; the second-pass test uses two transport doubles (6, 8, 13) | as named |
| 6. The close-out conditions | The end step also saves the search for `"transport-close"` (`lines=1`, in `WorkerCancellation.kt`). `RestoreWorker.kt`, `ImapFolder.java`, `BackupTurn.kt` and `RemoteStore.java` were there since A1. No count moved with the new comments: recounted in the replay | 7, I4; 11 |
| 7. C2 and C3 | C2: six more searches against the documents as CR-023 leaves them. C3 names rulings 208 to 212 | 1; 7, I0 |

**The blobs.** A file's blob is what Git would store. Computed by applying the tool from this text in a fresh clone of `51537844`.

| File or injected state | Amendment A1 | Amendment A2 |
|------------------------|--------------|--------------|
| `ImapConnection.java`, end (numstat) | `7c1b4cbd9c423ace109b5858186498ca273ef236` (`81 3`) | `7c8eb6fd66958494387cfc60698c5f65884a93c5` (`89 3`) |
| `ImapStore.java`, end | `a33680b2c3da14a34e04a5c24dab8e9763bfa2dd` (`42 1`) | `4cba7fe4e61282eddfbe7f003df885d4f51dd2b6` (`47 1`) |
| `k9mail-vendored/NOTICE`, end | `b4f3a2d86aadef50d35bddf14236368dd715d3ea` (`10 0`) | `cc5ff0e9f57b3290cbbcd15a7a378bb686854cfb` (`15 0`) |
| `MailTransport.java`, end | `2ea50b3cdbff71fbbfe1d62c4f8a99ee7bda8898` (`14 0`) | `82b397e4abbd380a79fad33cbcd50024bb7cb7ee` (`20 0`) |
| `BackupWorker.kt`, end | `eb1ba36b1be3ad7d1e4e1c39f8aa85c0d423d2be` (`10 2`) | `950c7b680aa5d4574c55bccb90bbd91e88205353` (`10 2`) |
| `WorkerCancellation.kt`, end | `f881aec1ba4839ce7753db335af6706c1c1ed1d0` (`32 0`) | `ca4667f41f347cd47bad510d6e50fb7dd321dd6d` (`38 0`) |
| `HungConnectionTest.kt` (F-1) | `404f969d07751c105c5e7d6d5d0559e3045e81ae` | `b09aaf20e8160d6ea10bb27a08be12be7df97a51` |
| `bug049.py` (T-1) | `3e2f3f469ecde67f8ca506d374ee3d77bf47c8a9` | `3593955427576fdeca0355694756f16eb4bf6c72` |
| M-1, M-2 (`WorkerCancellation.kt`) | `ffe243ab…`, `ff9a6085…` | `929b8d8d9650b0a19acd6aa74d78834e86ab8ccc`, `feeaf7c4a784ea16d8a8e25d1439447969443bf6` |
| M-3, M-4, M-5 (`BackupWorker.kt`) | `9455b71d…`, `27a0db36…`, `57c67a4b…` | `4ce61ff52cd7051765475ec6639a8a6d6251bc7b`, `3f3f6d28d730859a9f7f90cf7f6b91ff438c8df4`, `e828000e02e07af3389eecf2eead9659cfe78895` |
| M-7, M-8, M-13 (`ImapStore.java`) | `956efd5e…`, `0c4a7387…`, `ddcd4da2…` | `05eb7a7bdd6a34a09963bd1ceab52848fd65a1bd`, `eda71944085adf692b3198905aae6949b6ad331a`, `12af646dbe2ae57ed80d042890312a30baf8aa4d` |
| M-9, M-10, M-11, M-12 (`ImapConnection.java`) | `c4508850…`, `0183d4b1…`, `825ba165…`, `b6d9b0fe…` | `18e5f40578cc807adaa01bc866be14c641a68fdc`, `c5c815b07504fe927993d343fe96f9b01f8fec6b`, `d5ca1c48aac824989b65d3ecc55933e0167e637e`, `9b6411a54432c4845a7718ea45fb492af0ab606d` |
| R-86-13, R-51-5 (`BackupWorker.kt`) | `e78ba852…`, `c979167e…` | `c724cb1879476d16e499449eaa013b73c655a71e`, `9e7f4ba2d1f0ceaf9ddb75e7b3678808ee15b724` |
| **Did not move** (by extraction and by the tool's own check): `K9MailTransport.java`, end | `b13fe7a7b1ef45779f4906d170fd5152ae03a941` (`9 0`) | the same |
| `ScriptedImapServer.kt`, after the test side | `ba850354f2deb38f308c9c8d7528fef418175005` (`15 2`) | the same |
| `BackupTurn.kt`; the ten start blobs | `0e892529f97c43bb685e2ce7cbae4dd2377151d4` | the same |
| M-6 (`K9MailTransport.java`); R-86-6 (`BackupTurn.kt`) | `9047f5831f4406ac0da39a4340b2c63fc8e44066`; `ab5bc6de20824dd15f08524a46e7dad5991c664b` | the same |

The vendored library now gets 136 added lines in its two source files (89 and 47; 123 before): thirteen more lines of comment, the same statements. Ruling 208 (SC-1) names 123.

**Replayed** in a fresh clone of `51537844`, with a stand-in for Gradle that writes result files and has no gate and no coverage: the tool and F-1 taken out of this text by the commands of I0 and I1 (blobs as above); the ten start blobs; `tests`; the red verdict; `fix` with the eight numstat pairs; every one of the sixteen faults applied and restored with the blobs above; the verdicts of M-1 and R-86-6; the check of session 2; the end step's nine searches, with 3, 3, 1, 1, 1, 2, 2, 1, nothing under "not touched", `9 0`, and 1. The two library files, the port and the adapter (with `-Werror -Xlint:unchecked`), the two Kotlin files and the test class (against the fixed classes and against those of the last build) were compiled again from the new text, without an error. The injected files were not compiled again: their statements are those compiled for the first text.

**The tests, the injections, the expected failures, the runs and the sessions are unchanged:** 7 tests with the same names, 13 injections and 3 run again, 20 Gradle runs.

## Amendment A1 (after the change record; rulings 208 and 209)

(Blobs, counts and the state of the scope concerns in this section are those of A1. Where they differ, Amendment A2 and the sections govern.)

Ruling 208 (orchestrator; the bug record's note of 2026-12-25) took every scope concern as recommended. Change record CR-023 (`sdlc/artifacts/build/change-records/CR-023-a-backup-run-closes-its-mail-connections-before-bug-049.md`) is drafted, not yet reviewed or applied. Its analyst found three statements of this plan that say more than is shown; ruling 209 answers them and asks for a check of seven points. They were checked by reading and by runs in the planner's scratch folder: a TLS probe on the loopback address and a second library probe (section 13).

**No source, test, tool or injected blob changes.** Checked by extraction from this text: F-1 is `404f969d07751c105c5e7d6d5d0559e3045e81ae`, T-1 is `3e2f3f469ecde67f8ca506d374ee3d77bf47c8a9`, and section 4 with its table of blobs is the same text as before. What changes is words, and three shell lines of section 7 (the record's file name in 7.0; two lines of the end step, for the record's close-out table). The plan's own blob changes; the brief names the new one.

**One finding goes beyond the seven points, and it is against this plan's own first text: a cancel does not end a write on an encrypted connection.** The library's encrypted socket is the TLS socket itself, and its close waits for a thread that is blocked in a write on it. Run on the JDK's TLS and on Conscrypt's desktop build; not on Android. The plan said "a read, a write or a TLS handshake: 5 s", and ruling 208 (SC-2) and CR-023 (A-7, C-10) took that over. It is corrected here, and raised as SC-10 with its options. The code does not change under the recommended option.

| Point | Result | How it is known | Corrected in |
|-------|--------|-----------------|--------------|
| 1. "420 s with the read in flight" is a total only on an unencrypted connection | **Confirmed.** With a read time-out of 1 s, one `read()` of an encrypted stream stayed blocked for **20.7 s** (the JDK's TLS; the record's 138 bytes arrived one every 150 ms) and **18.3 s** (Conscrypt 2.8.0's desktop build, its engine socket). A close ends such a read, 3 to 5 ms. No sound cure of a few lines exists at the level of the stream (SC-10, option (c)) | run (TLS probe, cases A and H) | the ledger; 2.2; 3.5; section 8; 14 |
| 2. A server that repeats its go-ahead keeps an upload going | **Confirmed.** `Folder:1187-1193` writes the text at every continuation request. With a limit of 500 ms and twenty go-aheads 300 ms apart, `appendMessages` went on for 6064 ms, sent the text twenty times and returned normally. The scripted server can show it as it is: a later test (hand-overs) | read; run (second library probe) | 3.5; section 8; 14 |
| 3. A restore at the limit | **Confirmed, and it reaches further than the record says.** In the first answers: a retry, then a failure. In a message's body: that message is skipped, **every later body of the same folder fails at once** (the library does not open the folder again: 0 ms each, one `NOOP`, no new connection), and **the restore ends as a success** with a smaller count | traced through `Adapter` and `RW`; the library's part run | 3.8; R2; SC-3 |
| 4. The 5 s bound was shown for an unencrypted read | **Confirmed, and measured for TLS:** a blocked read 2 to 4 ms, a read in the middle of a record 3 to 5 ms, a handshake in flight 1 to 2 ms, on both TLS implementations. **A blocked write on an encrypted connection: not ended; the close had not returned after 5 s** | run (TLS probe, cases B, C, E, H) | 3.4; 3.6; section 13 |
| 5. The cancel check stands in two of the three typed catch sites | **Agreed.** `doWork`'s typed catch (`BW:156`) receives only what is thrown before the transport is used | read | 3.3; section 11, row 2 |
| 6. The lookup and the adapter's pause are outside the 5 s | **Checked:** the ledger and the criteria table now name them | read | the ledger; section 8; 14 |
| 7. The close at the end of a run, on the run's own thread | Stated. An idle encrypted connection whose peer never answers the closing alert closed in 0 to 1 ms. A close whose alert cannot be written was not run. **The close does not close a raw socket:** there is none beside the TLS socket, and its close can wait (case E) | run (case D); read | R5; section 13 |

| Section | What changed |
|---------|--------------|
| Summary; front matter | The two gaps named; `amendment`, the time, ten risks |
| 1 | C2 names CR-023; C3 names the rulings and the open SC-10; the ledger's rows for AC-1 and AC-2 |
| 2.2 | The read limit is of one read from the socket; a row for one read of an encrypted stream |
| 3.1, 3.3 | Why the close at a cancel has a thread of its own (it was run); the third catch site |
| 3.4 | The bound's table: a read and a handshake; a write by the kind of connection |
| 3.5 | What the limit measures; "420 s" for an unencrypted connection; the known gaps; what AC-2 is met for |
| 3.6 | When a write that is not taken ends; what a watchdog would have to close |
| 3.8 | The restore at the limit, as a table |
| 7 | `CR` is the record's path; the end step also shows `RemoteStore.java` untouched and the adapter's numstat pair |
| 8 | The sentences for the log and the QA record, for AC-1 and AC-2; the list "only read" |
| 10 | What the device check shows of an encrypted connection |
| 11 | The record governs; rows 1, 2 and 6 corrected; two searches added; **what A1 found against CR-023** |
| 12 | R1, R2, R5 rewritten, R10 new; the scope concerns marked as ruled, **SC-10 new and open**; the bug records of the close with their members |
| 13, 14, 15 | The two new probes; what is not verified; the criteria table; the record among the artifacts |

**The start checks and CR-023's table.** The four searches of C2 are those the record's check expects (1, 1, 0, 1). The end step's searches are the record's ten; A1 adds the record's own condition (`RemoteStore.java` unchanged, the adapter's pair `9 0`). The record's three stop cases are already stops here: a fourth `rethrowIfCancelled(` line (another `lines=` than 3), another figure than 300000 (`lines=1` for it), a changed `ImapFolder.java` (a line under "not touched"): row D15.

## 1. Start Conditions, and the Ledger of the Record's Items

Each condition has a stop rule: if it does not hold, the developer stops and reports, and changes nothing.

| # | Condition | Checked by |
|---|-----------|------------|
| C1 | `START` is a commit on `sdlc/modernization-plan` that holds this plan and the two change records as far as they are applied before the build (CR-023, its first part; CR-024), and whose code is that of `8e441332`: no file under `app`, `k9mail-vendored`, `build.gradle`, `settings.gradle`, `gradle` or `gradle.properties` has changed since | I0: `changed-since-end` prints nothing before it; the ten start blobs |
| C2 | **Change record CR-023 is `implemented` in its first part and CR-024 is `implemented`** (section 11; both are at `1286951b`): CNTR-MODERNIZATION-007 is at v4 and has the operation `close()` and Rule 7 with its eight known gaps and "has used"; CNTR-MODERNIZATION-004 is at v7 and has Rule 9 with its ten accepted limits; both say what CR-024 added: the grace of 2 s before the close at a cancel, and the full send buffer in limit (1) and known gap 1; the bug record's front matter lists CNTR-MODERNIZATION-007 | I0: the two records' `status:`; the four searches CR-023's own script tests (1, 1, 0, 1); ten more that answer `yes`. **Checked for A4 on the documents of `1286951b`, in the replay: `status: implemented` twice, `1`, `1`, `0`, `1`, and ten times `yes`** (section 13). If one of them fails at the start, this plan is amended first |
| C3 | Rulings 208 to 215 stand: SC-1 to SC-9 as recommended (208), SC-10 as (a) (210), the analyst's and the reviewer's points as the contracts now word them (209, 211, 212), the gates' findings as Amendment A3 takes them (213), the grace of 2 s and no version step (214), the reason for the grace and the condition of a second copy as Amendment A4 has them (215). Another ruling changes the build: this plan is amended first | The bug record's notes; the brief |
| C4 | Stories U-085 and U-086 and work item BUG-051 are `done`; 1106 tests; no other work item is being built | I0 |
| C5 | The brief names a work folder outside the repository | Row D13 |

**Ledger.** Every item of the record, and where it is answered.

| Item of the record | Answer | Where |
|--------------------|--------|-------|
| AC-1: cancelled while blocked in the mail library, the turn free within a stated bound | Built **for a thread that waits in a read or a TLS handshake, or in a write on an unencrypted connection: 5 s,** of which up to 2 s are the grace before the close (A3). Not within the 5 s: a connect in flight (the rest of its 30 s), a host-name lookup (the resolver's time, then the connect), the adapter's pause after it created a folder (up to 8 s), a close that waits. **Not ended at all: a write that is blocked on an encrypted connection** (ruling 210; Rule 9, limits (1) to (5)); **and a read on an encrypted connection whose send buffer is full is not ended by the close but by its own 120 s** (A3; ruling 213 (3)); whether the turn is free then depends on the kind of TLS socket (A4; 3.4) | 3.1 to 3.4; test `cancelledWhileItWaitsForTheServer_…`; SC-10 |
| AC-2: a total time for one server command, whatever the server sends | Built **where each read of the answer returns:** no read begins later than 300 s after the app's last byte. That is so always on a connection that is neither encrypted nor compressed, and on an encrypted or a compressed one as long as the records arrive whole. **Not met "whatever the server sends",** nor whatever somebody on the path does who only delays genuine bytes: Rule 7's known gaps 6 to 8 (a write the server does not take; a read under way on an encrypted or a compressed connection, the TLS handshake included; a go-ahead that is repeated) | 3.5, 3.6; SC-2; rulings 209 and 211 |
| AC-3: ends as cancelled or failed by today's rules; nothing counted that was not stored | A cancelled run ends cancelled; a timed-out one asks for a retry under U-081's cap; Rule 6 stands | 3.3, 3.7 |
| AC-4: the next backup is served after the bound | Shown in the same tests | 6 |
| AC-5: the wording of U-086's limit 1 and of Rule 9's accepted limit | The orchestrator's change record; this plan gives every sentence | 11 |
| IC-1: the smallest change in the vendored library, listed, kept in mind for the library move | Two files, `NOTICE` (E-11); what the move must carry | 4; 12, hand-overs |
| Suggested approach 1 (close at the cancel) and 2 (a total limit) | Both, with the limits above | 3 |
| "A restore … the planner says" | No cancel cure for a restore; it gets the answer limit through the shared library. A low record | 3.8; SC-6 |
| Technical Context: the record's lock (U-084) | Cannot be held during a mail call | 2.4 |
| Technical Context: WorkManager and the foreground | Read again in the class files | 2.3 |
| Note: a failed size calculation announces 0 | Left; a record of its own | 3.9 (a) |
| Note: pooled connections are not closed at the end of a run | **Built: yes.** U-088's start condition 5 is met | 3.1; 3.9 (b); test `afterABackup_…` |
| Note: a connection lost during the search for a new message's id | Left; handed to U-088. A closed transport does not lead into it (A3: `open()` asks the flag first) | 3.9 (c) |
| Note: a refused upload returns and never holds the turn | Checked: true | 3.9 (d) |
| Note PO-S, the addendum | `BW` has the blob `2d479c4d…`; all lines read again | 2 |

## 2. What Is True at HEAD

### 2.1 Where the turn waits (traced)

`BackupWorker.doWork` takes the turn once, at `BW:154`. `Turn:50-54` is `try { return work(waited) } finally { mutex.unlock() }`: the turn is given back when `work` returns, not before. Inside it the calls go `backUpAtItsTurn` (`BW:186`) → `backUp` (`:198`; the transport is created at `:202`) → `executeBackup` → `fetchAndBackupItems` (`:277`) → `backupCursors` (`:355`), which calls the transport at `:370` (`checkSettings`) and, through `appendBatchAndUpdateWatermark`, at `:472` (`openFolder`) and `:473` (`appendMessages`). After a refused login `handleAuthError` creates a second transport (`:518`) and calls `backupCursors` again (`:528`). These are plain calls on the worker's thread. The loop asks for cancellation only between two messages (`:381`). So a thread that sits inside one of these calls keeps the turn until the call returns, whatever happens to the job.

### 2.2 What a call can wait for, and for how long (read; the trickle and the blocked read modelled)

| The thread sits in | Limit today | Where |
|--------------------|-------------|-------|
| a DNS lookup | the resolver's own (general knowledge: tens of seconds) | `Conn:186` |
| a TCP connect | 30 s for all tries together | `Conn:203-225`, `:775-784`; `RemoteStore.java:20` |
| the TLS handshake | none of its own. The socket is made unconnected (`DefaultTrustedSocketFactory.java:213`, `PinnedCertificateSocketFactory.java:94`) and no code starts the handshake, so it runs inside the first read, after the read limit is set (general knowledge of the platform; the search for `startHandshake` and `getSession()` has no hit) | `Conn:229-233` |
| one read from the socket | 120 s of silence | `Conn:229`; `RemoteStore.java:21` |
| one read of an encrypted or a compressed connection's stream | none of its own (A1, A2): it lasts until a whole TLS record has arrived, and the first read until the handshake has ended; on a compressed connection until the stream can give out data. That can be many reads from the socket, each with its 120 s. The app asks for no compression (`BackupStoreConfig.java:21-23`), but the library compresses all the same when Android reports no active network and the server offers it (`Conn:494-519`; read, not run) | TLS probe, encrypted only: with a read time-out of 1 s, one `read()` stayed blocked for 20.7 s (the JDK's TLS) and 18.3 s (Conscrypt 2.8.0's desktop build) while the record arrived a byte every 150 ms |
| **the answer to one command** | **none.** The loops read response after response until one has a tag: `ImapResponseParser.java:86-117` (every ordinary command), `Folder:1181-1194` (the upload), `Conn:744-758` (the go-ahead of a login), the fetch loop of a restore (`Folder:721` onwards). Inside one response the parser reads byte by byte (`ImapResponseParser.java:415-428`), so one byte before each 120 s is enough | probe: a server that sends an untagged line every 100 ms for 4 s held `appendMessages` for 4036 ms, until the server ended |
| a write | none. It ends when the operating system gives the connection up (general knowledge: about 15 minutes for a dead path; no end while the other side acknowledges without reading) | no `setSoTimeout` covers a write |
| the adapter's wait after it has created a label | 1, 2, 4, 8, 8 s between six tries | `Adapter:536-542`, `:672-680` |
| the token refresh, the calendar, the contacts, the phone's message store | not the mail library; unchanged by this item | story U-086, limit 1 |

The probe on the library's class files as at HEAD: a thread that waited for the final reply to its upload was still blocked 3 s after everything a cancel can do today, and returned only when the server ended (`IO Error`, caused by `readStringUntil(): end of stream reached`).

### 2.3 What WorkManager does with a stopped worker (read in the class files of work-runtime 2.9.1)

- **A cancel and a `REPLACE`** go through `Processor.stopAndCancelWork`, which interrupts the run whether it is in the foreground or not. **A stop by the system** goes through `Processor.stopWork`: if the run is in the foreground it logs "Ignored stopWork. WorkerWrapper … is in foreground" and does nothing. So a `MANUAL` run whose foreground request was accepted is never stopped by Android's time limit for jobs or by a lost constraint.
- `WorkerWrapper.interrupt(int)` calls `ListenableWorker.stop(int)`, and `CoroutineWorker.onStopped()` cancels the worker's future. A listener, registered in the constructor on the **serial task executor**, then calls `job.cancel()`. So the worker's job is cancelled on a thread of WorkManager's, never on the main thread and never on the worker's own.
- WorkManager does not wait for the worker's thread (U-086, fact F-4) and does not apply the `Result` of a stopped run (CNTR-MODERNIZATION-004, Error Handling).

| Run | Cancelled by | Today, if a call is blocked |
|-----|--------------|-----------------------------|
| `INCOMING`, `REGULAR`, `BROADCAST_INTENT` (never in the foreground, `BW:125`) | the system's stop (about ten minutes, a lost constraint), a `REPLACE`, the switch-off of Rule 4b only while it waits | the job is cancelled, the thread and the turn stay |
| `MANUAL` in the foreground | "Stop" on the screen, a `REPLACE` | the same; and the system's stop does not arrive at all |
| `MANUAL` whose foreground request was refused | as an automatic run | the same |

### 2.4 The record's lock (read)

`SMS_RECORD_LOCK` (`DataTypePreferences.java:87`) is a monitor that is taken in twelve `synchronized` blocks, all in that file, around reads and writes of the preferences. The file imports nothing of the mail transport, and no other file names the lock. `BW:472-473` call the transport before `BW:481` enters the preferences. **The record's lock cannot be held while a thread sits in a call of the mail library.**

### 2.5 The connections of a run (traced; the count run in the probe)

A backup of one kind into an existing label makes **three** connections: one in `checkSettings`, closed there (`Store:306-316`); one that `Folder.exists()` takes for its `STATUS` (`Folder:253-289`); and one that `getPrefixedName()` takes meanwhile, because the first is not back in the pool yet (`Folder:86-115`). The last carries `SELECT` and the uploads. `closeFolders()` (`Adapter:447-457`) hands the folder's connection to the pool (`Folder:213-231`, `Store:342-348`); nothing closes the pool. Probe at HEAD: "2 of 3 still open" after the folders were closed. Each further kind adds one. A connection is known to the store only while it lies in the pool: one that a folder holds, one that waits in `checkSettings`, and one that is being opened are local to the thread that uses them. `ImapConnection` is not visible outside the library's package, so the adapter cannot reach them.

### 2.6 Skip and a restore (read)

**Skip makes no network call:** `executeBackup` sends a `SKIP` run to `executeSkip` (`BW:231-232`), which uses the content resolver, the fetcher and the preferences only (`:242-269`). The transport that `backUp` has created for it (`:202`) is never used. Skip does not take the turn (`BW:144-145`).

**A restore** creates its transport at `RW:159` and calls `checkSettings` (`:227`), `openFolder` and `getMessages` (`:235-244`) and, for each message, `importMessageBody` (`:516`). It is outside the turn: a restore that hangs keeps nobody waiting, and a new restore replaces the old entry and runs beside the blocked thread.

## 3. The Cure

### 3.1 Who closes what

| Who | Does what | From which thread | Where |
|-----|-----------|-------------------|-------|
| `closingTransport(transport) { work }` (new, in `WC`) | makes a latch and a child job of the run's job, and registers a completion handler on that job; runs `work`; in `finally` counts the latch down, completes the child job and closes the transport | the run's own | E-17 |
| the handler | when the run's job is cancelled, the child job ends with a cause: the handler starts a thread. **That thread waits for the latch, 2 s at most (the grace, A3), and closes the transport only if the work has not ended by then** | the thread that cancels (2.3: WorkManager's serial task executor) starts it; **the grace and the close run on a thread of their own**, because the grace is a wait, closing an encrypted connection can wait as well, and that executor must not (A1, TLS probe: the close waits for as long as another thread's write on that connection is blocked) | E-17 |
| `MailTransport.close()` (new port operation, default: nothing) | "ends this transport's use of the network" | any | E-13 |
| `K9MailTransport.close()` | `store.abortConnections()` | any | E-12 |
| `ImapStore.abortConnections()` (new) | sets the store's flag, then aborts every connection the store has made and somebody still holds, each in a `try` of its own, so that a close that throws does not keep the others open (A3) | any | E-10 |
| `ImapStore.createImapConnection()` | enters each new connection into the store's set and, if the flag is set, aborts it at once | the run's own | E-10 |
| `ImapConnection.abort()` (new) | sets the connection's flag and closes the socket, nothing else | any | E-6 |
| `ImapConnection.open()` | **fails at its head if the flag is set, before anything else** (A3), and after `connect()`. An aborted connection therefore answers every `open()` with an `IOException`, also after it was closed, and never with the unchecked "open() called after close()" | the run's own | E-4 |

**Registered where:** in `backUp()` around the whole work with the first transport (E-18), and in `handleAuthError` around the second pass (E-20). **Unregistered where:** in the helper's `finally`: the latch is counted down, so a closing thread that is still in its grace closes nothing; the child job is completed without a cause, so the handler does nothing; then the transport is closed on the run's own thread. One operation serves the cancel and the end of the run: that is why the pooled connections are closed at the end of every run (3.9 (b)).

**Which transports are closed** (A2; the reviewer's Should 1; ruling 211): each one on which the run calls an operation, which is what Rule 7 asks for ("has used"). The run calls the port only inside `backupCursors` (`BW:370`, `:432`, `:472-473`), and both calls of `backupCursors` stand inside a helper (E-18, E-20). In two cases a transport is created and not closed; nothing was called on it and it has no connection: the first transport when no backup type is enabled (`BW:203` throws before the helper is reached), and the second when the second pass has nothing to upload or fails before its upload (`BW:520-531`). After a refused login the first transport is closed when the run's work has ended, not when the second pass begins. Skip's transport stands inside the helper and is closed without having been used (2.6).

**Public API only.** `Job(parent)`, `CompletableJob.complete()` and `Job.invokeOnCompletion(handler)` are stable API of kotlinx-coroutines. No scope is opened around the work, so `rethrowIfCancelled` inside it still asks the run's own job (its KDoc warns of scopes), and no exception is copied on the way out. Model, with 1.7.3: a cancel from another thread released a blocked call after 10 to 15 ms and the run ended cancelled; a normal end closed once, on the run's thread; an exception of the work came out as the same object; with a second transport inside the first both were closed; a run cancelled before it reached the helper was closed too; a `close()` that throws left the result standing. **The grace (A3)** needs a `CountDownLatch` and nothing of the coroutine library; its model is in the section of Amendment A3. **Closed twice?** A cancel that comes when the work has ended closes nothing: after the helper has returned there is no handler; between the work's end and the `finally` the closing thread finds the latch counted down. Only a work that ends in the very moment the grace runs out can be closed by both, and `close()` may be called more than once (Rule 7). In four of the new tests `LateSmsHarness.backup` runs `doWork` inside `withTimeoutOrNull`, so the helper's job is a child of that scope's job; the scope ends normally (the plan review's model).

### 3.2 Why no race leaves a connection open, a fresh one closed, or a closed one in a pool

- **A connection made while the store is being aborted.** `abortConnections()` writes the flag and then copies the set under its lock. `createImapConnection()` adds to the set under the same lock and then reads the flag. Either the new connection is in the copy, or the reader sees the flag: one of the two always aborts it.
- **A connection that is being opened.** `abort()` writes the connection's flag and then reads the socket field; `open()` writes the socket field and then reads the flag (`failIfAborted()` after `connect()`). Both fields are volatile. Either `abort()` sees the socket and closes it, or `open()` sees the flag and throws; `open()`'s own `finally` then closes what it had (`Conn:138-143`). A connect that is in flight is not interrupted: it ends by itself within the 30 s of 2.2, and the check follows.
- **A later run's fresh connection.** A transport is made for one run (`BW:202`, `:518`; `MailModule.kt:78-98`), and its constructor makes its own store (`Adapter:119-125`), with its own pool and its own set. `close()` touches only the set of its own store. The thread that a cancel starts holds its own transport and nothing else, so it can run after the next backup has begun and still close nothing of it.
- **A closed connection in a pool.** It can lie only in the pool of the transport that was closed. That transport is not used by a later run. Inside the same run `getConnection()` tests a pooled connection with `NOOP`, drops it at the I/O error (`Store:318-334`), and the new one it makes is aborted when it is opened. Probe: after the abort `checkSettings()` failed with "The connection was closed by the app" and the server had accepted no further connection.
- **`abort()` does not call `ImapConnection.close()`.** That method sets fields to null that the run's thread is using (`Conn:635-646`). The run's thread closes its connection itself, on its usual path for an I/O error (`Conn:672-675`, `:701-704`, `:731-734`).
- **A closed connection that a folder still holds** (A3; contract verification B-1; ruling 213 (1)). `abort()` creates no such state, but the library does on its way out: after a close, the first upload to a folder that was open drops the folder's connection at its `NOOP`, takes a new one from the store, which is aborted at once, and fails when it builds the folder's name (`Folder:128-151`, `:90-102`); the folder keeps that new connection (`Folder:170-175`, `:203-205`). Until A3 that connection had been through `open()`'s own `finally` and was closed, so the next `NOOP` on it threw the unchecked `IllegalStateException` of `Conn:107-112` across the port. **Now `open()` asks the flag first:** the new connection is never opened and never closed, each later `NOOP` on it fails with the `IOException`, the folder drops it and takes another, and every call ends in a `MailException`. Run in the third library probe: three uploads after a close, three times the same `MessagingException`. `Folder` is not touched.

### 3.3 The run's result is decided by the cancellation (traced; modelled)

A run is cancelled while it waits for the final reply to an upload. The first three steps are the same for every server:

1. `job.cancel()` runs the handler on the thread that cancels; the handler starts the closing thread and returns. The thread that cancels has not waited.
2. The closing thread waits for the latch, 2 s at most (the grace; E-17).
3. The run's thread still sits in its read. Nothing has been closed.

**With a server that answers within the grace** (the usual case; ruling 213 (4)):

4. The reply arrives and `appendMessages` returns (`BW:473`). `BW:481` writes the watermark and the record: the message counts, as before this fix.
5. The loop's next check (`BW:381`, or the publishing of the progress before it) throws the job's `CancellationException`. No exception of the mail library has occurred, so no warning "… exception while the run was being cancelled" is written.
6. `backupCursors`' `finally` closes the folders (no network call). The helper's `finally` counts the latch down, completes the child job and closes the transport on the run's own thread. The closing thread wakes, finds the work ended, and closes nothing.
7. `Turn:52-54` gives the turn back; `BW:160-161` writes "BackupWorker: run cancelled" and rethrows. The run ends as story U-074 defines a cancelled run. The next backup finds the message recorded and does not upload it again. Model: answer after 500 ms, the run ended cancelled after 514 ms with one close, on its own thread.

**With a server that does not answer within the grace:**

4. After 2 s the closing thread calls `close()`: the socket is closed.
5. The read throws a `SocketException` (probe: "Socket closed", 3 to 9 ms after the abort). `Conn:731-734` closes the connection and rethrows; `Folder:1248-1250` makes it `MessagingException("IO Error")`; `Adapter:213-217` makes it a `MailException`.
6. `BW:473` has not returned, so `:481` (watermark and record) is not reached. `backupCursors`' `finally` closes the folders (no network call).
7. **`BW:321`, the catch of `MailException`, now begins with `rethrowIfCancelled(e, TAG, "BackupWorker.fetchAndBackupItems")` (E-19).** The job is cancelled, so it writes one warning with the I/O error ("… exception while the run was being cancelled; the run ends cancelled") and throws the job's `CancellationException`. Neither "MailException — retrying" nor the retry cap's line is written, and `retryOrGiveUp` is not asked: a cancelled run does not meet the cap (U-081, AC-5).
8. The helper's `finally` closes the transport once more, which does nothing; `Turn:52-54` gives the turn back; `BW:160-161` writes "BackupWorker: run cancelled" and rethrows. Model: the close 2000 ms after the cancel, the run ended cancelled after 2002 ms.

If the server had stored the message and its confirmation had not been read when the close came, the next backup uploads it a second time (3.7). A server that would have answered after 2.5 s is cut like one that never answers (model). **The same holds for a cancel that falls earlier in the pass** (A4; ruling 215 (2)): the grace counts from the cancel; the run goes on through the conversion, the opening of the folder and the upload without a further check; and if the close then finds it between the upload's last byte and the return of its call, the trace is that of steps 4 to 8.

The same line stands in `handleAuthError`'s catch (E-21); without it a run cancelled in its second pass would end as `failure("auth_error_after_refresh")`. **The check stands in these two of the three typed catch sites** (A1; ruling 209 (5)). `doWork`'s own catch of `MailException` (`BW:156`) is not changed: it receives only what is thrown before the transport is used (the transport cannot be created, `BW:202`; no backup type is enabled, `BW:203`), which a close cannot produce. Such a run keeps its mapping, as CR-023's edit A-9 says.

**This changes a rule of U-074 on purpose:** until now a `MailException` in a cancelled run kept its mapping, "because the library ignores what a stopped worker returns" (U-074, AC-9; CNTR-MODERNIZATION-004, Error Handling). That was harmless while such an exception was rare. Now every cancel of a run that waits for the server produces one, and the worker's own report would say "retry" or, at attempt 4, "failure". Story U-089 will count the worker's own results. `RequiresLoginException` and `SecurityException` keep their mapping: a closed connection cannot produce them. Section 11 has the sentence; SC-5 the alternative.

### 3.4 The bound of AC-1, and what it rests on

| The cancelled run's thread sits in | The turn is free after | Rests on |
|------------------------------------|------------------------|----------|
| a read of a connection, also in the middle of a TLS record, or its TLS handshake | **5 s at most** (the test's limit): the grace of 2 s (A3), then the close, which released the thread after 0 to 15 ms in the models; the rest is room. **Not while the connection's send buffer is full:** the row after the next | closing a socket from another thread ends a call that is blocked on it. What ran (A2: named exactly): a read on an unencrypted connection (library probe, 3 to 9 ms; the new test); a read, a read in the middle of a trickled record and a handshake in flight on **a connection that was encrypted from the start**, made as the library makes it, **not on one encrypted after STARTTLS** (TLS probe: 1 to 5 ms, with the desktop Java runtime's TLS and with **one of the two kinds of socket** of Conscrypt 2.8.0's desktop build). **Which kind (A3; the depth check, from the platform's class files and sources):** the one that ran is the engine kind, which Android 13 to 17 make by default; Android 7 has only the other kind, over the file descriptor, and Android 8 to 10 default to it (API 30 to 32 were not looked at). That other kind closes in another order (it interrupts the pending read and write first) and nobody ran it. The depth check also ran, through the mail library on both implementations, a thread that waits for a reply (0.3 to 3.5 ms) and a connection that is being opened (0.1 to 36.2 ms; on an unencrypted one 73.5 ms at worst). On Android: **not run** |
| a write on an unencrypted connection | the same | TLS probe, case F: 0 to 1 ms. No test of the app |
| **a write on an encrypted connection** (A1; ruling 210) | **not by the close.** The turn stays taken until the write ends by itself (3.6) | TLS probe, case E, on both TLS implementations: the close of the TLS socket had not returned after 5 s and the writer was still blocked. The thread that the cancel started stays in that close; this is what its own thread is for. On Android: not run. Rule 9, limit (1) |
| **a read on an encrypted connection whose send buffer is full** (A3; ruling 213 (3); depth check M-1; conditioned by A4 as the contracts have it): the end of an upload that the network has not taken, while the run already waits for the reply | **not by the close. The read ends by its own 120 s; what follows depends on the kind of TLS socket.** With the engine kind, as far as it was run: the run's own close of the connection returns, the run ends as a cancellation and the turn is free then; the closing thread stays in the close, and its socket with it, until the operating system gives the connection up: one thread and one socket for each such cancel, with no bound of the app's. With a TLS whose second close waits behind the first (the JDK's): the run's thread stays in its own close of the connection and **the turn stays taken,** as with a blocked write. The kind over the file descriptor (Android 7 to 10): not known | The close of an encrypted connection writes a closing alert before it closes the socket; while the send buffer is full that write waits, and the socket is not closed. **Run by the depth check** through the library: with Conscrypt's engine socket the run's thread ended 117.5 s after the close began, with "Read timed out", and the closing thread was still in the alert's write; with the JDK's TLS the run's thread had not ended 131 s after it. **Run again by the planner for A4** (sixth probe; the read's time-out set to 5 s): engine socket: the close had not returned after 3 s, the run's thread ended 3.5 s after the close began, by its time-out, and the closing thread stayed in the close; the JDK's TLS: the close had not returned, and 16 s after it the run's thread stood in its own close and ended only when the server dropped the connection. With a few bytes less in the buffer the close returned within 4 ms and released the reader. On Android: not run. Narrow: it needs a message whose end fills the send buffer just when the network stops taking data. Rule 9, limit (1), case (b); Rule 7, known gap 1 |
| any connection whose close stands behind a close that waits (A2) | when that close has returned | `abortConnections` closes the store's connections one after the other on the thread that called it (E-10). Rule 9, limit (5); Rule 7, known gap 5. Read |
| a TCP connect | the rest of the 30 s for the TCP connect, then at once | 3.2; SC-8 has the three lines that would end it at once |
| a DNS lookup | the resolver's own limit, and then the connect's: up to 30 s more | the lookup stands inside `connect()` (`Conn:185-187`); the flag is asked before and after that call, not inside it. Not run |
| the adapter's wait after it created a label | 8 s at most; the next try fails at once and is not repeated (`Adapter:654-660`) | read |
| a call outside the mail library (2.2, last row) | as today: when the call returns | not this item; the corrected text keeps it (section 11) |

### 3.5 The answer limit of AC-2

**Where:** `ImapConnection.setUpStreamsAndParser` (`Conn:236-240`), the one place through which every stream of a connection passes (the plain socket, the socket after STARTTLS, the compressed streams). Two small inner classes wrap the raw streams (E-5, E-6): the output one restarts the clock after every write; the input one throws a `SocketTimeoutException` when a read is about to begin after the clock has run out. **A `skip` on that stream is done by way of the same reads** (A3; contract verification S-1): the library skips on a connection's stream in one place, after a literal whose callback has read only a part of it (`ImapResponseParser.java:368-375`), and the stream's own `skip` would read from the socket without the limit being asked. No input was found that reaches that place (the contract verification looked for one); the method is run in the third library probe, on the class itself. No other place of the library changes, no thread is needed, and a connection that lies idle is not touched: its next command restarts the clock before anything is read.

**What it measures:** the time from the last byte the app has sent on a connection (or from the moment the connection's streams were set up, for the greeting) to the moment a read of the connection's stream begins. Each command's answer is read after its command was sent, so no part of an answer is asked for later than 300 s after the app's last byte. **It is no total for a command or a call** (A1; ruling 209 (1) and (2)): a read that began in time is not cut off, and everything the app sends starts the 300 s anew. On a connection that is neither encrypted nor compressed a read of the stream is one read from the socket, with its 120 s: there a call never waits for the server longer than **420 s** after the app's last byte, whatever the server sends meanwhile. An answer that needs more than 300 s to arrive is cut off, however steadily it comes. An upload has two answers, the go-ahead and the final reply.

**Known gaps of the limit** (CNTR-MODERNIZATION-007, Rule 7; they join the bug record of SC-2):

- **A read under way on an encrypted or a compressed connection** (known gap 7); encrypted is the app's default. One read of the stream lasts until a whole TLS record has arrived, and the first read until the handshake has ended, which has no limit of its own (2.2); on a compressed connection until the stream can give out data. A server, or somebody on the path who only delays genuine bytes, can let a record arrive a byte at a time, each byte before the 120 s are up, and so keep one read, and the call, without a limit. Run in the TLS probe (2.2). A close ends such a read (3.4); a limit at the level of the stream cannot (SC-10, option (c)).
- **A go-ahead that is repeated** (known gap 8). The append loop writes the message's text at every continuation request (`Folder:1187-1193`), and each write restarts the clock. A server that answers each text with another go-ahead keeps one upload going. Read, and run in the second library probe: with a limit of 500 ms and twenty go-aheads 300 ms apart, `appendMessages` went on for 6064 ms, sent the text twenty times and returned normally at the final `OK`. Only the server can do this; on an unencrypted connection also somebody on the path. `Folder` is not changed (ruling 209 (2)). **The XOAUTH2 login does the same** (A3; contract verification S-2; read): for every continuation request during `AUTHENTICATE XOAUTH2` the library writes an empty line (`Conn:388-394`), each write starts the 300 s anew, and a server that answers each empty line with another continuation request keeps `checkSettings` and every operation that opens a connection going, for an account that logs in with XOAUTH2. The owner uses a password. Known gap 8 and limit (8) name the login too (CR-024).
- **A write the server does not take** (known gap 6): 3.6.

**AC-2 is therefore met where each read of the answer returns** (A2; the author's remark 1): always on a connection that is neither encrypted nor compressed; on an encrypted or a compressed one as long as the records arrive whole. Whether they do is not the server's alone to decide: somebody on the path who only delays genuine bytes makes a whole response arrive in pieces. The test's server sends an untagged line every 100 ms on an unencrypted connection; each read of a line returns, and the first read that would begin after the limit is refused. AC-2 is not met "whatever the server sends", nor whatever such a third party does.

**The figure, 300 s (`ImapStore.ANSWER_TIMEOUT`).** A silent server is cut off after 120 s as before. Every answer the app asks for during a backup is a few lines. The largest answers belong to a restore: the list of all message ids of a folder (about 7 bytes for each message) and the bodies of single SMS and call entries. 300 s is two and a half times the read limit and leaves room for a slow link. SC-3 has the alternatives.

**The message's size.** The upload of a message's text is not an answer: the library writes it in blocks of 1024 bytes (`Conn:63`, `:239`), and each block that the socket has taken restarts the clock. A large MMS on a slow link is therefore never cut off by this limit, however long it takes. After its last byte the server has 300 s for the final reply. That is why a watchdog on the server's part is better here than a fixed total for the command: a fixed total would have to guess the largest message and the slowest link.

**What the run ends as.** The exception takes the path of 3.3, steps 2 and 3. The job is not cancelled, so `BW:321-324` writes "MailException — retrying" and asks `retryOrGiveUp`: **a retry at attempts 0 to 3** (after 30, 60, 120 and 240 s), **a failure at attempt 4** (`WorkerRetry.kt:24-32`). Between two attempts the turn is free. In the second pass after a renewed login the run fails at once (`BW:532-535`). The log names the reason: "No end of the server's answer within 300000 ms". What a restore does: 3.8.

**Not used by the app, and cut off by the limit:** the IDLE code of `ImapFolderPusher` waits for the server for minutes without sending. No class of the app refers to it (search: no hit). `NOTICE` says so.

### 3.6 A write that never returns

**It still has no limit of the app's.** Java offers none for a socket's write; only another thread can end it. After this fix:

| Run | A write the server does not take ends |
|-----|---------------------------------------|
| any, on an unencrypted connection | at a cancel, within the bound of 3.4 (TLS probe, case F) |
| any, on an encrypted connection, the app's default (A1) | **not at a cancel** (3.4). When the operating system gives the connection up (general knowledge: about 15 minutes for a dead path), or with the process; not by itself while the server acknowledges without reading |
| outside the foreground | the system's stop (general knowledge: about ten minutes; or a lost network constraint) cancels the job, which ends the write on an unencrypted connection only |
| `MANUAL` in the foreground | "Stop" cancels the job, with the same effect; the system's stop does not arrive (2.3) |

**The same full send buffer without a cancel** (A4; ruling 215 (3); CNTR-MODERNIZATION-004, limit (6); CNTR-MODERNIZATION-007, known gap 6). When a read has ended by its 120 s behind a full send buffer and no close by the worker came first, the library closes the connection itself, on the run's own thread, before the call throws (`Conn:722-735`, `:635-646`), and that close writes the closing alert first. The contracts state it as reasoned and run by nobody. **Run for this amendment in the planner's sixth probe:** through the library on the loopback address, a server that reads nothing after its go-ahead, an upload whose end fills the send buffer, the read's time-out set to 4 s on the connection's socket in place of the 120 s, and no close by the app (section 13 has the set-up).

| TLS | What the run's thread did |
|-----|---------------------------|
| Conscrypt 2.8.0, engine socket (two alignments of the upload, two runs each) | The read timed out after 4 s. 13.5 s after the upload began the thread had not returned: it stood in `ImapConnection.close()`, in a socket write under `ConscryptEngineSocket.close`. A close by the app from another thread then returned within 1 ms and ended nothing: 6 s later the thread was still there. It returned in the millisecond in which the server dropped the connection, with the read's time-out as its error |
| the JDK's TLS (two runs) | The same, in a socket write under `SSLSocketImpl.close`; the later close by the app did not return either (3 s) |

So with both desktop implementations **the run does not return, the turn would stay taken, and a later cancel does not help,** until the operating system gives the connection up or the peer drops it. This is as at HEAD and not new with the fix: today no close by the worker comes first either. On Android: not run. The state is as narrow as that of 3.4. The watchdog record takes it (section 12).

A watchdog thread that closes a connection whose write makes no progress would close this gap **only if it closes a plain socket under the TLS layer** (A1). In the TLS probe (case G) a blocked write on a TLS socket that was layered over a connected plain socket ended 1 ms after the plain socket was closed, on both TLS implementations; the close of the TLS socket itself waited (case E). The library makes its encrypted socket unconnected and connects that (`Conn:207-215`), so today there is no plain socket to close. A watchdog also needs a thread, progress marks in the library and a test with a write that really blocks. SC-2 and SC-10 put it into a record of its own. The words for the log and the QA record are in section 8.

### 3.7 AC-3 and AC-4

- **Nothing counts as backed up that was not stored.** CNTR-MODERNIZATION-007, Rule 6, stands unchanged: `appendMessages` returns only after the final `OK` was read (`Folder:1196-1200`). An upload that the close or the limit interrupts throws; `BW:481` is one call after a normal return of `BW:473` and is not reached. The message is taken by the next backup.
- **A message can be uploaded twice,** as Rule 6 already accepts. A call that a close or the limit ends throws, and the cut can fall in two places (A2; the record's edit C-9, and "Rule 6 stands" in Rule 7): before the final `OK` of the message is read, when the server may have stored it; or after it, in the search for the new message's id that follows an `OK` without `APPENDUID` (`Folder:1231`, `:1254-1288`), when the server has stored it. In both cases nothing is recorded, and a later backup uploads the message again. **After a cancel a second copy needs no slow server** (corrected by A4; ruling 215 (2)). The grace of 2 s counts from the cancel, and what must end in it is the rest of the loop's pass in flight: the reading and the conversion of the message, the opening of its folder, the upload, and its confirmation. Between the check at the head of the loop (`BW:381`) and the upload (`BW:472-473`) there is no further check (`BW:383-396`). **The opening of the folder is the long part for the first message of a kind.** Run at the library's level as the adapter calls it (`Adapter:580-595`: `exists()`, then `open()`): for the first message of a run it made **two new connections with two logins, a `STATUS` on one, and a `NOOP` and the `SELECT` on the other,** before the upload's own `NOOP` and `APPEND`. For a later message of the same kind the adapter hands out the folder it has (`Adapter:431-441`), and the pass has the `NOOP` and the `APPEND` only. The first message of a second kind made one new connection with one login. On the owner's server each login also holds a connect and a TLS handshake. **A second copy can arise when that rest lasts longer than 2 s and the close then falls between the upload's last byte and the return of its call:** before the confirmation is read, or in the search for the new message's id that follows it. A large message on a slow uplink can do it, and so can the first message of a run; a server that is slow to confirm does it too. If the rest of the pass ends within the grace, the upload ends as before this fix, its message is recorded once, and the run stops at the loop's next check (3.3). Reasoned from the planned code; run by nobody: no test and no probe cancels a run early in a pass. **Where such a cancel comes from** (corrected by A4; ruling 215 (1)): "Stop" on the screen, a new start of the same kind, the system's stop of a long automatic run, and the content trigger when it fires again while an `INCOMING` backup still runs. This plan said that an SMS which arrives while an `INCOMING` backup uploads cancels that backup: that was wrong. Read in the scheduler: the only caller of `scheduleIncoming()` is the trigger's worker (`worker/BackupTriggerWorker.kt:68`); the trigger is a periodic request of 15 minutes with the content URIs as its constraint (`scheduler/WorkManagerScheduler.kt:122-126`, `:211-240`); and `scheduleIncoming()` enqueues one delayed `INCOMING` backup with `REPLACE` (`:155-163`), which replaces one that still runs. A cancel during an upload is therefore an ordinary event, not a frequent one. How WorkManager times a periodic request that carries a content trigger was not read in the library. The two uploads of one message carry the same Message-ID; whether the owner's server keeps one copy or two is not known (section 10, step 5).
- **If the close comes after an `OK` with `APPENDUID` was read,** the call makes no further read and returns normally, watermark and record are written, and the run ends cancelled at its next check (`BW:381`, or the publishing of the progress). The message is stored and recorded once. Read.
- **The next backup is served:** the turn is given back in `Turn:52-54` on every way out, also for the `CancellationException` (U-086's injection M-6 is run again and makes the new test fail).

### 3.8 A restore

- **It gets the answer limit,** because it uses the same connections. No answer a restore asks for comes near 300 s on a usable link (3.5). SC-3. **What a restore does when the limit ends a call** (A1; ruling 209 (3); traced through `Adapter` and `RW`, the library's part run in the second library probe):

| The limit ends | What follows |
|----------------|--------------|
| `checkSettings`, `openFolder`, or the list of messages (`getMessages`: the search, `Folder:624-655`, and the fetch of the dates when more messages are found than asked for) | a `MailException` (`Adapter:163-168`, `:180-185`, `:239-244`). The restore asks for a retry at attempts 0 to 3 and fails at attempt 4 (`RW:260-264`); the screen then shows "Error" |
| the body of one message (`importMessageBody`, `RW:516`) | **no exception.** The adapter reports that message as failed (`Adapter:309-311`) and the restore skips it (`RW:522-525`). The library has closed the connection and the folder (`Folder:791`, `:1383-1393`) and nothing opens them again, so **no later body of the same folder is fetched: each fails** with "Folder … is not open." Before it fails, the library asks the server once more on another connection of the transport, only to name the folder in that text: `fetch` asks whether the folder is open (`Folder:668`), and that check builds the folder's name with a connection (`Folder:1377-1380`, `:86-110`): a `NOOP` on a pooled one, or a new connection with its own lookup, connect and handshake (`Store:318-334`). **With a server that answers, this is at once** (probe: 0 ms each; one `NOOP`, no new connection). **With one that has stopped answering, each later message waits again,** up to the limits of 2.2, before it fails (ruling 211 (1); read by the reviewer, confirmed by reading for A2, run by nobody). Messages of the other kind have their own folder and go on. **The restore ends as a success** (`RW:325-341`), with the count of what it did restore, and its checkpoint is cleared. A later restore inserts what is missing (the duplicate guard, `RW:455`) |

  The second row is what any I/O error in a body does today, a read that is silent for 120 s included; the limit adds one cause. It is not "the run retries and fails", which this plan said first and ruling 208 (SC-3) told the owner. CNTR-MODERNIZATION-007, Rule 7, states it. The restore is then not tried again. A restore is not changed (SC-6).
- **It does not get the close at a cancel or at its end.** Reason: nobody waits behind a restore that hangs (2.6), so the record's defect does not arise there. What stays: the thread of a cancelled restore lives until its call returns, at the latest by the read limit, the new answer limit or the operating system; and a restore leaves its pooled connections open, as a backup did. That is tidiness, with tests of its own to write, and "changes to a restore" are outside this record. **Home: a low bug record, raised by the orchestrator at the close.** SC-6. `RW` is not touched; a `MailException` in a cancelled restore keeps its mapping.

### 3.9 The four neighbours

| | Neighbour | Decision | Reason, and home |
|---|-----------|----------|------------------|
| (a) | A failed size calculation announces a literal of 0 bytes (`Message.java:198-212`, `Folder:1166`) | **Left** | It is no hang: it belongs to the confirmed append (Rule 6) and needs a message whose size cannot be computed as its failing test. Home: a low bug record of its own |
| (b) | Pooled connections are not closed at the end of a run | **Built: yes** | The same `close()` in the helper's `finally`, for a successful, a refused and a failed run. Probe: "2 of 3 still open" becomes "0 of 3". Tests `afterABackup_…`, `afterARefusedBackup_…`. **U-088:** every transport the worker creates must be used inside `closingTransport`; it must not call `closePooledConnections()` itself |
| (c) | A connection lost during the search for a new message's id leaves the folder with a closed connection (`Folder:1285-1287`) | **Left** | **Corrected by A3.** This plan said "`abort()` does not call `ImapConnection.close()`, so it creates no such state itself". That was untrue of the code as planned: `abort()` creates none, but after a close the library left a folder that was open with a connection that `open()` had closed in its own `finally`, and a second upload threw the unchecked exception (contract verification B-1). **Cured in `open()`** (E-4; 3.2): after a close no call leads into that state. **By the answer limit** the state is reached only as after any other I/O error: when the connection that should replace the cut one cannot be made (probe: with the server answering, the folder took the other pooled connection and the next uploads returned normally; with the server gone, the second upload failed with a `MessagingException` and the third threw). That is the neighbour as it is at HEAD; the worker ends its loop at the first `MailException` and does not use the transport again. Home, as ruled (208): U-088, the story that goes on with other kinds after a failure; its plan must use a new transport or open the folder again |
| (d) | Since BUG-051 a refused upload throws and returns; it never holds the turn | **Checked: true** | `Folder:1196-1200` throws after the reply was read, without a further read. Guarded by `RefusedAppendTest`, which is unchanged |

## 4. Exact Changes

`T-1` holds every old and new text word for word (`S_EDITS`, `E_EDITS`, in this order), checks each file's blob before and after, and injects and restores the faults. Each old text is found exactly once. A file keeps its line ends (CRLF in the working tree, LF in Git).

**The test side (applied before the red run).**

| Edit | In `Server` | Old text | New text |
|------|-------------|----------|----------|
| S-1 | class comment | `…; [CLOSE] closes the connection.` | `…; [CLOSE] closes the connection; [pause] waits (BUG-049).` |
| S-2 | imports | `import java.util.concurrent.CopyOnWriteArrayList` | that line and `import java.util.concurrent.atomic.AtomicInteger` |
| S-3 | after `val stored = …` | - | `val accepted: Int get() = sockets.size` and `val ended = AtomicInteger()`, with one comment line |
| S-4 | `serve` | `} catch (ended: IOException) { … }` | the parameter is named `gone`; `finally { ended.incrementAndGet() }` |
| S-5 | `append` | `if (step == CLOSE) return false` | that line and: a step that begins with `PAUSE` sleeps for the number behind it and goes on |
| S-6 | companion | `const val CLOSE = "<close>"` | that line, `fun pause(ms: Long) = "$PAUSE$ms"` and `private const val PAUSE = "<pause>"` |

**The fix.**

| Edit | File | Old text | New text |
|------|------|----------|----------|
| E-1 | `Conn` | `import java.io.BufferedOutputStream;` / `import java.io.IOException;` | between them `FilterInputStream` and `FilterOutputStream` |
| E-2 | `Conn:71` | `private Socket socket;` | `private volatile Socket socket;` with a comment |
| E-3 | `Conn:79` | `private boolean open = false;` | that line, a comment, `private volatile boolean aborted = false;`, `private int answerTimeout = 0;`, `private long answerDeadline;` |
| E-4 | `Conn:99-100`, `:115` | `public void open() … {` / `if (open) {`; `socket = connect();` | **in two places (A3):** a comment of two lines and `failIfAborted();` between the method's first line and `if (open) {`; and `failIfAborted();` after `socket = connect();` (before A3: before and after it) |
| E-5 | `Conn:237-239` | the three assignments of `setUpStreamsAndParser` | `restartAnswerClock();` first; the input wrapped in `new AnswerInput(input)`, the output in `new AnswerClock(output)` |
| E-6 | `Conn`, before `ConnectableAddress` | - | `abort()`, `failIfAborted()`, `setAnswerTimeout(int)`, `restartAnswerClock()`, the inner classes `AnswerInput` (with `skip(long)`, A3) and `AnswerClock` (below) |
| E-7, E-8 | `Store`, imports | - | `java.util.Collections`, `java.util.WeakHashMap` |
| E-9 | `Store:56` | `private FolderNameCodec folderNameCodec;` | that line; `ANSWER_TIMEOUT = 300000`; the set `madeConnections` (weak, so that a dropped connection leaves it); `aborted`; `answerTimeout` |
| E-10 | `Store:371-373` | `createImapConnection()` with its one `return new ImapConnection(…)` | the new `createImapConnection()`, `abortConnections()` (each close in a `try` of its own, A3), `setAnswerTimeout(int)` (below) |
| E-11 | `k9mail-vendored/NOTICE` | the head line of the list of changes | that line and the entry BUG-049 (nineteen lines; IC-1) |
| E-12 | `Adapter:275-278` | `closeFolders()` | that method and `close()` with its javadoc |
| E-13 | `Port:128` | `void closeFolders();` | that line and `default void close() { }` with its javadoc |
| E-14 to E-16 | `WC`, imports | - | `MailTransport`, `kotlinx.coroutines.Job`, `kotlinx.coroutines.job`, and with the last `java.util.concurrent.CountDownLatch` and `java.util.concurrent.TimeUnit` (A3) |
| E-17 | `WC`, end | the end of `rethrowIfCancelled` | that and `CANCEL_GRACE_MS`, `closingTransport`, `closeUnlessTheWorkEnds`, `closeQuietly` (below) |
| E-18 | `BW:215` | `return executeBackup(config, preferences, authPreferences, applicationContext)` | `return closingTransport(transport) { executeBackup(…) }`, with two comment lines |
| E-19 | `BW:322-323` | the comment "U-026: MailException replaces k-9 MessagingException" and the `Log.w` after it | between them a comment line and `rethrowIfCancelled(e, TAG, "BackupWorker.fetchAndBackupItems")` |
| E-20 | `BW:528` | `backupCursors(retryCursors, retryConfig, …)` | the same call inside `closingTransport(newTransport) { … }`, with one comment line |
| E-21 | `BW:533-534` | the comment "U-026: MailException replaces MessagingException" and the `Log.w` after it | between them `rethrowIfCancelled(ignored, TAG, "BackupWorker.handleAuthError")` |

E-17, the worker's helper (A3: the grace; **A4: the comment's third paragraph says of the full send buffer what the contracts say:** the read ends by its 120 s, and what follows depends on the kind of TLS socket):

```kotlin
/** BUG-049: how long the work of a cancelled run gets to end by itself before its transport is closed. */
internal const val CANCEL_GRACE_MS = 2_000L

/**
 * BUG-049: [work] is what a backup run does with [transport]. The transport is closed when the
 * work has ended, however it ended, and when the job running the caller is cancelled meanwhile
 * (CNTR-MODERNIZATION-007, Rule 7; CNTR-MODERNIZATION-004, Rule 9).
 *
 * At a cancel the work first gets [CANCEL_GRACE_MS] to end by itself: an upload whose reply
 * comes in that time is recorded as before, and the run stops at its next check. Then the
 * transport is closed. That ends a call of [work] that waits in a read or a TLS handshake on
 * one of the transport's connections, or in a write on an unencrypted one: the call fails with
 * a MailException, and the catch that receives it asks [rethrowIfCancelled].
 *
 * The close of an encrypted connection writes a closing alert first. While that cannot be
 * written, the close waits and ends nothing on that connection (Rule 7, known gap 1): while
 * the work is blocked in a write on it, when the run keeps its turn until that write ends by
 * itself; or while its send buffer is full, when a read of the work ends by its own limit of
 * 120 s. What follows then depends on the kind of TLS socket. With the engine kind, as far as
 * it was run, the run ends and gives its turn back, and the closing thread and its socket stay
 * until the operating system gives the connection up: one of each for every such cancel. With
 * a TLS whose second close waits behind the first, the run stays in its own close of the
 * connection and keeps its turn. What the socket over the file descriptor does (Android 7 to
 * 10) is not known.
 *
 * A cancel reaches this on the thread that cancels (for a worker, a thread of WorkManager's),
 * which must not wait. So the grace and the close after a cancel run on a thread of their own.
 * The close at the end runs on the caller's thread. A cancel that comes when the work has ended
 * closes nothing itself. [work] runs in the caller's own coroutine: no scope is opened around
 * it, so [rethrowIfCancelled] inside it asks the run's own job.
 */
internal suspend fun <T> closingTransport(transport: MailTransport, work: suspend () -> T): T {
    val workEnded = CountDownLatch(1)
    val cancelWatch = Job(currentCoroutineContext().job)
    cancelWatch.invokeOnCompletion { cause ->
        if (cause != null) Thread({ closeUnlessTheWorkEnds(transport, workEnded) }, "transport-close").apply { isDaemon = true }.start()
    }
    try {
        return work()
    } finally {
        workEnded.countDown()
        cancelWatch.complete()
        closeQuietly(transport)
    }
}

/** On the closing thread: the grace, then the close. Once the work has ended nothing is closed here: its finally does that. */
private fun closeUnlessTheWorkEnds(transport: MailTransport, workEnded: CountDownLatch) {
    if (!workEnded.await(CANCEL_GRACE_MS, TimeUnit.MILLISECONDS)) closeQuietly(transport)
}

/** The port's close() does not throw. An implementation that does must not end the app or replace the run's result. */
private fun closeQuietly(transport: MailTransport) {
    runCatching { transport.close() }.onFailure { Log.w(BackupWorker.TAG, "closing the mail transport failed", it) }
}
```

E-13, the port (A3: the closing alert, the full send buffer, the grace; before it the javadoc as A2 corrected it):

```java
/**
 * Ends this transport's use of the network (BUG-049; CNTR-MODERNIZATION-007, Rule 7). May be called from
 * any thread and more than once, and does <strong>not</strong> throw. Every connection the transport has
 * made is closed, pooled or in use, and none is opened afterwards: every later operation that needs the
 * server fails, with a {@link MailException} or, for {@link #importMessageBody}, with its report of a
 * failure. {@link #closeFolders()} may still be called.
 *
 * <p>A call of another thread that waits in a read or in a TLS handshake on one of these connections, or
 * in a write on an unencrypted one, ends in the same way. <strong>The close of an encrypted connection
 * first writes a closing alert. While that cannot be written, this call does not return and ends nothing
 * on that connection:</strong> while a thread is blocked in a write on it, or while its send buffer is
 * full; a read that waits behind a full send buffer then ends by its own limit of 120 s (Rule 7, known
 * gap 1). A connect in flight, a host-name lookup and the adapter's pause after it has created a folder
 * end by themselves first (known gaps 2 to 4). A caller that must not wait calls this from a thread of
 * its own.
 *
 * <p>The worker closes each transport a backup run has used: when the run's work has ended, and when the
 * run is cancelled, after a grace of 2 s in which the work may end by itself. A restore does not close
 * its transport. The default does nothing: for an implementation that makes no connection. One that makes
 * connections must override it.
 */
default void close() {
}
```

E-4, the head of `open()` (A3; the lines between are unchanged):

```java
public void open() throws IOException, MessagingException {
    // BUG-049 (see NOTICE): an aborted connection is never opened, and it never answers with the unchecked
    // "open() called after close()" below: its caller gets an I/O error, however often it asks.
    failIfAborted();
    if (open) {
        return;
    } else if (stacktraceForClose != null) {
        throw new IllegalStateException("open() called after close(). " +
                "Check wrapped exception to see where close() was called.", stacktraceForClose);
    }
    // … unchanged …
        socket = connect();
        failIfAborted();
```

E-6, `AnswerInput.skip` (A3; the rest of E-6, the connection's part, is in `T-1` as `CONN_NEW`):

```java
/** By way of the reads above: the stream's own skip would read from the socket without being asked. */
@Override
public long skip(long count) throws IOException {
    byte[] buffer = new byte[BUFFER_SIZE];
    long skipped = 0;
    while (skipped < count) {
        int read = read(buffer, 0, (int) Math.min(buffer.length, count - skipped));
        if (read < 0) {
            break;
        }
        skipped += read;
    }
    return skipped;
}
```

E-10, the store (A3: the `try` in `abortConnections()`):

```java
ImapConnection createImapConnection() {
    ImapConnection connection =
            new ImapConnection(new StoreImapSettings(), mTrustedSocketFactory, connectivityManager);
    connection.setAnswerTimeout(answerTimeout);
    synchronized (madeConnections) {
        madeConnections.add(connection);
    }
    if (aborted) {
        connection.abort();
    }
    return connection;
}

/**
 * BUG-049 (see NOTICE): ends this store's use of the network, from any thread. Every connection the store
 * has made is closed, pooled or in use, one after the other, also if the close of one throws; one that is
 * made or connected later fails when it is opened. A thread that waits on one of them in a read or a TLS
 * handshake, or in a write on an unencrypted connection, gets an I/O error. While the closing alert of an
 * encrypted connection cannot be written (a write is blocked on it, or its send buffer is full), this
 * call waits there and ends nothing on that connection (ImapConnection.abort).
 */
public void abortConnections() {
    aborted = true;
    List<ImapConnection> made;
    synchronized (madeConnections) {
        made = new ArrayList<ImapConnection>(madeConnections);
    }
    for (ImapConnection connection : made) {
        try {
            connection.abort();
        } catch (RuntimeException e) {
            Log.w(LOG_TAG, "BUG-049: the close of a connection has thrown; the others are closed all the same", e);
        }
    }
}

/** BUG-049 (see NOTICE): for the connections made from now on, in milliseconds; 0 or below: no limit. */
public void setAnswerTimeout(int millis) {
    answerTimeout = millis;
}
```

| File | Start blob | After the test side | End blob | numstat |
|------|-----------|---------------------|----------|---------|
| `Conn` | `cca3f642444a7a219e0a4c41e2cb097ff42a48b6` | | `30f38e37f1327385835f1805537cd2b50414e865` | `108 3` |
| `Store` | `f20d94a9b9e0dd142dbbe68370c662c75cf4b7b4` | | `d2b326c4a42e373ce93edfd77e2a0186044d07d8` | `52 1` |
| `NOTICE` | `c2cf4a7271ebcc6516c562b2417eee3029900b1b` | | `84940f3873423457dea2b5a03baf210424ceae41` | `19 0` |
| `Adapter` | `761edcd89de154d5de34f9e77a87ffe05643244c` | | `b13fe7a7b1ef45779f4906d170fd5152ae03a941` | `9 0` |
| `Port` | `5f439147e0ccdd7598a088c75baa41a9dd57b26f` | | `6234feb262155bf7e2da61605609058e5457bcae` | `24 0` |
| `BW` | `2d479c4dfea36440e6fa84eff57e4faa7d973400` | | `e0f4b4fafd5f44c11405839e43571ca33f04bad2` | `10 2` |
| `WC` | `76b4224989d70c8710c09d61784c713d9eead4c3` | | `0c10fc2105e1b3b431ba0b158c16c1d7ac9bf727` | `61 0` |
| `Server` | `e2593edac2d216b06472bd68dd78cc8e06c8df7b` | `ba850354f2deb38f308c9c8d7528fef418175005` | the same | `15 2` |
| `HungConnectionTest.kt` (new) | absent | `f91e8969d51fa4d1fa02a4610c33a0e367aff8f9` | the same | - |
| `Turn` (not changed; an injection edits it) | `0e892529f97c43bb685e2ce7cbae4dd2377151d4` | | the same | - |

**Not changed:** `Folder` (`3424c53b…`), `RW`, `BackupImapStore.java`, `MailModule.kt`, every existing test, every build file, the lint baseline and the dependency verification.

**Alternatives not taken.** *A watcher coroutine, or `coroutineScope`, around the work:* the first needs a free thread of the run's dispatcher, which the blocked call holds in the tests' `runBlocking`; the second changes whose job `rethrowIfCancelled` asks. *`invokeOnCompletion(onCancelling = true)`:* internal API, and story U-073 raises the coroutines library. *`runInterruptible`:* an interrupt does not end a socket read. *Closing from the adapter alone* (`folder.close()` and `closePooledConnections()`): it reaches neither the connection of `checkSettings` nor one that `exists()` holds, and it waits for the folder's monitor while the folder tests a connection (`Folder:143-145`). *A limit for each call of the port:* a restore's `getMessages` and a large upload are legitimately long. *Checks of the time in each read loop:* four places, and a single response that trickles byte by byte passes them all.

**The build.** `:app` compiles `:k9mail-vendored`. The app's Java is compiled with `-Werror -Xlint:unchecked` (`app/build.gradle:209`): `Port` and `Adapter` were compiled with these flags in the model, without a warning. The module itself has no `-Werror`. The coverage gate does not include the module. No build file, dependency or lint baseline changes; `:app:assembleRelease` in the gate runs the release lint on the new lines (not modelled: row D2).

## 5. New Files

#### F-1 `app/src/test/java/com/zegoggles/smssync/mail/transport/HungConnectionTest.kt`

Blob `f91e8969d51fa4d1fa02a4610c33a0e367aff8f9`. Every class in it has "Test" in its name, so the coverage tasks leave it out (`app/build.gradle:243`).

```kotlin
package com.zegoggles.smssync.mail.transport

import android.content.Context
import androidx.preference.PreferenceManager
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import com.fsck.k9.mail.internet.MimeMessage
import com.fsck.k9.mail.internet.MimeMessageHelper
import com.fsck.k9.mail.internet.TextBody
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.auth.TokenRefresher
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.mail.ConversionResult
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.mail.TlsTrustPolicy
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.CLOSE
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.GO_AHEAD
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.TAG
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.pause
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.service.BackupType
import com.zegoggles.smssync.service.BackupWorker
import com.zegoggles.smssync.service.LateSmsHarness
import com.zegoggles.smssync.service.RecordingTransport
import com.zegoggles.smssync.service.SmsFixture
import com.zegoggles.smssync.service.TURN_LIMIT_MS
import com.zegoggles.smssync.service.TurnBackup
import com.zegoggles.smssync.service.TurnBench
import com.zegoggles.smssync.service.TurnRun
import com.zegoggles.smssync.service.WorkerEngineFactory
import com.zegoggles.smssync.service.appLines
import com.zegoggles.smssync.service.arrive
import com.zegoggles.smssync.service.bounded
import java.io.IOException
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.sync.Mutex
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/**
 * BUG-049: a backup that waits for the mail server in a read gives its turn back when it is cancelled, after a
 * grace in which an upload the server confirms still counts; no read of the server's answer begins after the
 * limit; a run leaves no connection open; and a closed transport fails every later call with a MailException.
 * The adapter, the vendored mail library and the sockets are the real ones, on the loopback address; only the
 * server is scripted. The worker is the real BackupWorker; how two runs are brought together is described in
 * BackupTurnFixtures.kt.
 *
 * Every connection here is unencrypted, and the limit is set to 1.5 s or to 4.5 s. What these tests do
 * not show (a write that is blocked on an encrypted connection, a read under way there, a go-ahead that the
 * server repeats, the default of 300 s) is stated in CNTR-MODERNIZATION-007, Rule 7.
 *
 * Every wait has a limit that fails the test by name: a connection the client leaves alone is closed by the
 * server after 30 s, the trickle ends by itself, and [BlockedTestTransport] lets go after [BLOCK_LIMIT_MS].
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class HungConnectionTest {

    private lateinit var context: Context
    private lateinit var harness: LateSmsHarness
    private lateinit var server: ScriptedImapServer
    private lateinit var bench: TurnBench

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        harness = LateSmsHarness(context)
        // Rule 4b: a REGULAR or INCOMING run ends at once while auto backup is off, and off is the default.
        PreferenceManager.getDefaultSharedPreferences(context).edit().putBoolean("enable_auto_sync", true).commit()
        server = ScriptedImapServer()
        ShadowLog.clear()
        bench = TurnBench(harness)
    }

    /** Runs before the rule below: a run that still waits for the server is released by the server's end. */
    @After
    fun tearDown() {
        if (::server.isInitialized) server.close()
    }

    /** Every test here ends with this check: no run has kept the turn. It fails only a test that had passed. */
    @get:Rule
    val everyRunGivesTheTurnBack: TestWatcher = object : TestWatcher() {
        override fun succeeded(description: Description) = bench.close()
        override fun failed(e: Throwable, description: Description) {
            if (::bench.isInitialized) runCatching { bench.close() }
        }
    }

    // ---- AC-1, AC-3, AC-4: a cancelled run that waits for the server ---------------------------------------

    /** The server takes the text of the upload and then says nothing: the run's thread sits in a socket read. */
    @Test
    fun cancelledWhileItWaitsForTheServer_endsCancelled_andTheNextBackupIsServed() {
        val id = harness.sms.add(D, PHONE, "sms 0")
        server.onAppend(GO_AHEAD)
        val hung = runOf(BackupType.REGULAR, newTransport())
        bench.beside(hung)
        awaitThat("the server has the text of the upload") { server.received.size == 1 }
        val next = TurnBackup(harness, BackupType.INCOMING)
        bounded {
            arrive(next)
            assertWithMessage("the next backup while the first waits for the server").that(next.situation()).isEqualTo("waits")
            val cancelledAt = System.nanoTime()
            hung.run.job.cancel()
            assertWithMessage("end of the cancelled backup").that(hung.finish()).isEqualTo("cancelled")
            assertWithMessage("ms from the cancel to the end of the cancelled backup")
                .that((System.nanoTime() - cancelledAt) / 1_000_000).isAtMost(FREE_LIMIT_MS)
            // The next backup goes on only when this coroutine suspends, so this is what the cancelled one left.
            assertWithMessage("what the cancelled backup left").that(left()).isEqualTo("watermark none; 0 recorded; on the server []")
            assertWithMessage("end of the next backup").that(next.awaitEnd()).isEqualTo("success")
        }
        assertWithMessage("uploads of the next backup").that(next.uploads.toString()).isEqualTo("[$id]")
        assertWithMessage("lines that name the I/O error of the cancelled run")
            .that(appLines("BackupWorker.fetchAndBackupItems: exception while the run was being cancelled; the run ends cancelled").size).isEqualTo(1)
        assertWithMessage("\"MailException — retrying\" lines").that(appLines("BackupWorker: MailException — retrying").size).isEqualTo(0)
        assertWithMessage("\"run cancelled\" lines").that(appLines("BackupWorker: run cancelled").size).isEqualTo(1)
    }

    /**
     * The server confirms the upload half a second after the cancel, inside the grace: nothing is cut. The message
     * counts, as it did before BUG-049, the run stops at the loop's next check, the next backup does not upload
     * the message again, and the thread that would have closed the transport closes nothing, because the work
     * has ended. Guard: it passes on the code before the fix, which closed nothing.
     */
    @Test
    fun cancelledDuringAnUploadTheServerConfirmsInTime_theMessageCounts_andIsNotUploadedAgain() {
        harness.sms.add(D, PHONE, "sms 0")
        val later = harness.sms.add(D + 1000, PHONE, "sms 1")
        server.onAppend(GO_AHEAD, pause(REPLY_AFTER_MS), "$TAG OK [APPENDUID 1 7] stored")
        val transport = CountingTestTransport(newTransport())
        val cancelled = runOf(BackupType.REGULAR, transport)
        bench.beside(cancelled)
        awaitThat("the server has the text of the first upload") { server.received.size == 1 }
        cancelled.run.job.cancel()
        assertWithMessage("end of the backup that was cancelled during its upload").that(cancelled.finish()).isEqualTo("cancelled")
        assertWithMessage("what the backup left that was cancelled during its upload").that(left())
            .isEqualTo("watermark D+0; 1 recorded; on the server [0]")
        assertWithMessage("lines of a cut call, in a run whose call was not cut")
            .that(appLines("BackupWorker.fetchAndBackupItems: exception while the run was being cancelled; the run ends cancelled").size).isEqualTo(0)
        val next = TurnBackup(harness, BackupType.INCOMING)
        bounded {
            arrive(next)
            assertWithMessage("end of the backup after the cancelled upload").that(next.awaitEnd()).isEqualTo("success")
        }
        assertWithMessage("uploads of the backup after the cancelled upload").that(next.uploads.toString()).isEqualTo("[$later]")
        assertWithMessage("closes after a work that ended inside the grace").that(transport.closesByTheClosingThread())
            .isEqualTo("0 by the closing thread")
    }

    /**
     * Status 400, a token refresh and a second transport: the run is cancelled while that one's upload blocks.
     * Both transports are doubles: the scripted server cannot refuse a login.
     */
    @Test
    fun cancelledInTheSecondAttemptAfterARefusedLogin_theSecondTransportIsClosedToo() {
        harness.sms.add(D, PHONE, "sms 0")
        val first = RecordingTransport().apply { onCheckSettings = { throw XOAuth2FailedException(400, null) } }
        val second = BlockedTestTransport()
        val refused = runOf(BackupType.REGULAR, first, second, engine = ::withAnEasyTokenRefresh)
        bench.beside(refused)
        second.awaitUpload()
        refused.run.job.cancel()
        assertWithMessage("end of the backup that was cancelled in its second attempt").that(refused.finish()).isEqualTo("cancelled")
        assertWithMessage("what ended the upload of the second transport").that(second.endedBy).isEqualTo("close()")
    }

    /**
     * The same second attempt fails with a mail error while nobody has cancelled the run: it keeps its mapping,
     * and its transport is closed at the end, on the run's own thread and before the run gives its turn back.
     * Both transports are doubles.
     */
    @Test
    fun secondAttemptFailsWhileTheRunIsNotCancelled_keepsItsMapping_andItsTransportIsClosedOnTheRunsThread() {
        harness.sms.add(D, PHONE, "sms 0")
        val first = RecordingTransport().apply { onCheckSettings = { throw XOAuth2FailedException(400, null) } }
        val second = FailingTestTransport()
        val failing = runOf(BackupType.REGULAR, first, second, engine = ::withAnEasyTokenRefresh)
        val ownThread = Thread.currentThread()
        bounded {
            arrive(failing)
            assertWithMessage("end of the backup whose second attempt failed").that(failing.awaitEnd())
                .isEqualTo("failure(auth_error_after_refresh)")
        }
        assertWithMessage("closes of the second transport").that(second.closes(ownThread))
            .isEqualTo("closed 1 time(s), on the run's own thread, inside its turn")
    }

    // ---- The end of a run: no connection is left open (U-088 builds on it) ----------------------------------

    @Test
    fun afterABackup_noConnectionOfTheRunIsLeftOpen() {
        harness.sms.add(D, PHONE, "sms 0")
        assertWithMessage("the backup").that(backup(newTransport()))
            .isEqualTo("success, 1 backed up; watermark D+0; 1 recorded; on the server [0]")
        assertWithMessage("connections of the run after its end").that(stillOpen()).isEqualTo("0 of 3 still open")
    }

    @Test
    fun afterARefusedBackup_noConnectionOfTheRunIsLeftOpen() {
        harness.sms.add(D, PHONE, "sms 0")
        server.onAppend(GO_AHEAD, "$TAG NO [OVERQUOTA] Mailbox is full")
        assertWithMessage("the refused backup").that(backup(newTransport()))
            .isEqualTo("retry; watermark none; 0 recorded; on the server []")
        assertWithMessage("connections of the run after its end").that(stillOpen()).isEqualTo("0 of 3 still open")
    }

    /** After close() a transport reaches the server no more, and says so at once. A second close() does nothing. */
    @Test
    fun closedTransport_makesNoNewConnection_andItsCallsFailAtOnce() {
        val transport = newTransport()
        transport.checkSettings()
        val before = server.accepted
        close(transport)
        close(transport)
        assertWithMessage("checkSettings() after close()").that(endOf { transport.checkSettings() })
            .isEqualTo("MailException: The connection was closed by the app")
        Thread.sleep(SETTLE_MS) // a connection made in spite of the close has reached the server's count by now
        assertWithMessage("connections the server has accepted since the close").that("${server.accepted - before} new").isEqualTo("0 new")
    }

    /**
     * CNTR-MODERNIZATION-007, Rule 7: after close() every later operation that needs the server fails with a
     * MailException, however often it is asked: also a second upload to a folder that was open at the close.
     */
    @Test
    fun afterClose_everyLaterOperationFailsWithAMailException_alsoOnAFolderThatWasOpen() {
        val transport = newTransport()
        val folder = transport.openFolder(DataType.SMS, Preferences(context).dataTypePreferences)
        assertWithMessage("an upload before close()").that(endOf { upload(transport, folder, D) }).isEqualTo("returned normally")
        close(transport)
        assertWithMessage("the first upload after close()").that(endOf { upload(transport, folder, D + 1000) }).isEqualTo(CLOSED_BY_THE_APP)
        assertWithMessage("the second upload after close()").that(endOf { upload(transport, folder, D + 2000) }).isEqualTo(CLOSED_BY_THE_APP)
        assertWithMessage("checkSettings() after two failed uploads").that(endOf { transport.checkSettings() }).isEqualTo(CLOSED_BY_THE_APP)
        assertWithMessage("messages the server has stored").that(server.stored.map { (it - D) / 1000 }.toString()).isEqualTo("[0]")
    }

    // ---- AC-2: no read of the server's answer begins after the limit ----------------------------------------

    /** After the text the server sends an untagged line every 100 ms and never the final reply. */
    @Test
    fun serverThatNeverEndsItsAnswer_theUploadFailsAtTheLimit_andTheNextBackupTakesTheSms() {
        harness.sms.add(D, PHONE, "sms 0")
        server.onAppend(GO_AHEAD, *trickle(), CLOSE)
        val limited = newTransport().also { limitAnswers(it, TRICKLE_LIMIT_MS) }
        assertWithMessage("the backup against the server that never ends its answer").that(backup(limited))
            .isEqualTo("retry; watermark none; 0 recorded; on the server []")
        assertWithMessage("why the upload ended").that(retryReasons())
            .isEqualTo("[No end of the server's answer within $TRICKLE_LIMIT_MS ms]")
        assertWithMessage("the next backup").that(backup(newTransport()))
            .isEqualTo("success, 1 backed up; watermark D+0; 1 recorded; on the server [0]")
    }

    /**
     * Guard: the limit counts from the last byte the app has sent, not from the connection's or the command's
     * start. The go-ahead, an untagged line and the final reply each come 3 s after the app's last byte or the
     * line before, 9 s in all, and each inside the limit of 4.5 s.
     */
    @Test
    fun answerThatComesInTime_isNotCutOff_thoughTheUploadTakesLongerThanTheLimit() {
        harness.sms.add(D, PHONE, "sms 0")
        server.onAppend(pause(SLOW_MS), GO_AHEAD, pause(SLOW_MS), "* 1 EXISTS", pause(SLOW_MS), "$TAG OK [APPENDUID 1 7] stored")
        val limited = newTransport().also { limitAnswers(it, SLOW_LIMIT_MS) }
        assertWithMessage("the backup against the slow server").that(backup(limited))
            .isEqualTo("success, 1 backed up; watermark D+0; 1 recorded; on the server [0]")
    }

    // ---- Helpers ---------------------------------------------------------------------------------------------

    private fun newTransport() = K9MailTransport(context, MailTransportConfig(server.uri, TlsTrustPolicy.SYSTEM_VALIDATED))

    /** A run of BackupWorker beside the test; it gets [transports] in this order, one each time it asks for one. */
    private fun runOf(type: BackupType, vararg transports: MailTransport,
                      engine: (WorkerEngineFactory) -> WorkerEngineFactory = { it }): TurnRun {
        val waiting = ArrayDeque(transports.toList())
        val factory = object : WorkerFactory() {
            override fun createWorker(appContext: Context, workerClassName: String,
                                      workerParameters: WorkerParameters): ListenableWorker? {
                if (workerClassName != BackupWorker::class.java.name) return null
                val prefs = Preferences(appContext)
                val authPrefs = AuthPreferences(appContext)
                return BackupWorker(appContext, workerParameters, prefs, authPrefs, MailTransportFactory { waiting.removeFirst() },
                    ContactAccessor(), engine(WorkerEngineFactory(appContext, prefs, authPrefs)))
            }
        }
        return TurnRun(type.name) {
            TestListenableWorkerBuilder<BackupWorker>(harness.context)
                .setWorkerFactory(factory)
                .setTags(listOf(BackupWorker::class.java.name, type.name))
                .build()
        }
    }

    /** The token refresh after a refused login succeeds and does nothing. */
    private fun withAnEasyTokenRefresh(real: WorkerEngineFactory): WorkerEngineFactory = Mockito.spy(real).also {
        Mockito.doReturn(Mockito.mock(TokenRefresher::class.java)).`when`(it).createTokenRefresher()
    }

    /** One backup through BackupWorker.doWork on the test's thread, and what it left behind. */
    private fun backup(transport: MailTransport): String {
        val result = harness.backup(transport)
        val end = when (result) {
            is ListenableWorker.Result.Success ->
                "success, ${result.outputData.getInt(BackupWorker.PROGRESS_KEY_BACKED_UP, -1)} backed up"
            ListenableWorker.Result.retry() -> "retry"
            else -> "failure"
        }
        return "$end; ${left()}"
    }

    private fun left(): String {
        val watermark = harness.watermark().let { if (it < 0) "none" else "D+${(it - D) / 1000}" }
        return "watermark $watermark; ${harness.dataTypePreferences.getSmsBackupRecord().size} recorded; " +
            "on the server ${server.stored.map { (it - D) / 1000 }}"
    }

    /** Waits until every connection the server has accepted has ended, for [CLOSE_LIMIT_MS] at most. */
    private fun stillOpen(): String {
        val limit = System.nanoTime() + CLOSE_LIMIT_MS * 1_000_000
        while (server.ended.get() < server.accepted && System.nanoTime() < limit) Thread.sleep(20)
        return "${server.accepted - server.ended.get()} of ${server.accepted} still open"
    }

    private fun awaitThat(what: String, reached: () -> Boolean) {
        val limit = System.nanoTime() + TURN_LIMIT_MS * 1_000_000
        while (!reached() && System.nanoTime() < limit) Thread.sleep(20)
        check(reached()) { "fixture: not within $TURN_LIMIT_MS ms: $what" }
    }

    /** An untagged line every 100 ms, for [TRICKLE_MS] in all. */
    private fun trickle(): Array<String> =
        (1..TRICKLE_MS / 100).flatMap { listOf("* $it EXISTS", pause(100)) }.toTypedArray()

    /** The innermost cause of each "MailException — retrying" line; an I/O error that is not the limit's is named as such. */
    private fun retryReasons(): String = appLines("BackupWorker: MailException — retrying").map { line ->
        val text = generateSequence(line.throwable) { it.cause }.last().message.orEmpty()
        if (text.startsWith("No end of the server's answer")) text else "the connection ended first: $text"
    }.toString()

    private fun endOf(call: () -> Unit): String = try {
        call()
        "returned normally"
    } catch (e: MailException) {
        "MailException: " + generateSequence<Throwable>(e) { it.cause }.last().message
    } catch (e: RuntimeException) {
        e.javaClass.simpleName + ": " + e.message
    }

    /** One call of appendMessages with one message, dated [date], as RefusedAppendTest makes it. */
    private fun upload(transport: K9MailTransport, folder: BackupFolderHandle, date: Long) {
        val result = ConversionResult(DataType.SMS)
        val message = MimeMessage()
        message.setHeader("Message-ID", "<$date@test>")
        message.setHeader("X-smssync-date", date.toString())
        MimeMessageHelper.setBody(message, TextBody("text"))
        result.add(message, emptyMap())
        transport.appendMessages(folder, result)
    }

    /**
     * The port's close() and the store's setAnswerTimeout(int) are called by name, so that this class also
     * compiles on the code before BUG-049 and its tests fail there by what the app does (as TurnBench finds
     * the lock). On that code these two calls do nothing.
     */
    private fun close(transport: MailTransport) {
        MailTransport::class.java.methods.firstOrNull { it.name == "close" }?.invoke(transport)
    }

    private fun limitAnswers(transport: K9MailTransport, ms: Int) {
        val store = transport.storeDelegate
        store.javaClass.methods.firstOrNull { it.name == "setAnswerTimeout" }?.invoke(store, ms)
    }

    private companion object {
        const val D = SmsFixture.D
        const val PHONE = "+15550490001"
        /** AC-1's bound for a run that waits in a read: the grace of 2 s, then the close; the rest is room for a slow machine. */
        const val FREE_LIMIT_MS = 5_000L
        /** How long after the cancel the server confirms the upload: well inside the grace (CANCEL_GRACE_MS, 2 s). */
        const val REPLY_AFTER_MS = 500L
        const val CLOSE_LIMIT_MS = 3_000L
        const val SETTLE_MS = 500L
        const val TRICKLE_LIMIT_MS = 1_500
        const val TRICKLE_MS = 8_000
        const val SLOW_LIMIT_MS = 4_500
        const val SLOW_MS = 3_000L
        const val CLOSED_BY_THE_APP = "MailException: The connection was closed by the app"
    }
}

/** How long [BlockedTestTransport] blocks when nobody closes it: below the bench's limit, so that a test names it. */
internal const val BLOCK_LIMIT_MS = 6_000L

/**
 * BUG-049: a transport whose upload blocks its thread, as a read from a socket does, until the transport is
 * closed; then the upload fails as the real adapter's does. Everything else is a [RecordingTransport]'s.
 * It is also an AutoCloseable, so that close() is an override before and after the port has that operation.
 */
internal class BlockedTestTransport : MailTransport by RecordingTransport(), AutoCloseable {
    private val reached = CountDownLatch(1)
    private val closed = CountDownLatch(1)

    @Volatile
    var endedBy = "nothing yet"
        private set

    override fun appendMessages(folder: BackupFolderHandle?, result: ConversionResult?): Long {
        reached.countDown()
        endedBy = if (closed.await(BLOCK_LIMIT_MS, TimeUnit.MILLISECONDS)) "close()" else "the fixture's own limit"
        throw MailException(IOException("Socket closed"))
    }

    override fun close() = closed.countDown()

    fun awaitUpload() =
        check(reached.await(TURN_LIMIT_MS, TimeUnit.MILLISECONDS)) { "fixture: the upload of the second transport was not reached" }
}

/**
 * BUG-049: a transport whose upload fails at once, as after a mail error, and that remembers which threads have
 * closed it and whether the turn was taken then. Everything else is a [RecordingTransport]'s.
 */
internal class FailingTestTransport : MailTransport by RecordingTransport(), AutoCloseable {
    private val closedOn = CopyOnWriteArrayList<Thread>()
    private val insideTheTurn = CopyOnWriteArrayList<Boolean>()

    override fun appendMessages(folder: BackupFolderHandle?, result: ConversionResult?): Long =
        throw MailException("the second attempt fails")

    override fun close() {
        closedOn.add(Thread.currentThread())
        insideTheTurn.add(turn().isLocked)
    }

    /** "closed n time(s)", on [own], the thread the run was on, or on others by their names, and whether inside the turn. */
    fun closes(own: Thread): String = "closed ${closedOn.size} time(s)" + when {
        closedOn.isEmpty() -> ""
        closedOn.all { it === own } -> ", on the run's own thread"
        else -> ", on ${closedOn.map { it.name }}"
    } + when {
        closedOn.isEmpty() -> ""
        insideTheTurn.all { it } -> ", inside its turn"
        else -> ", after its turn"
    }

    /** The lock itself, by reflection, as TurnBench finds it. */
    private fun turn() =
        Class.forName("com.zegoggles.smssync.service.BackupTurn").getDeclaredField("mutex").apply { isAccessible = true }.get(null) as Mutex
}

/**
 * BUG-049: a transport that hands every call on to [real] and counts the closes of the thread that closes after
 * a cancel. Its close() calls the port's by name, as HungConnectionTest does, and is an override before and
 * after the port has that operation.
 */
internal class CountingTestTransport(private val real: MailTransport) : MailTransport by real, AutoCloseable {
    private val closedOn = CopyOnWriteArrayList<String>()

    override fun close() {
        closedOn.add(Thread.currentThread().name)
        MailTransport::class.java.methods.firstOrNull { it.name == "close" }?.invoke(real)
    }

    /** Waits until the threads that close after a cancel have ended; then: how many of the closes were theirs. */
    fun closesByTheClosingThread(): String {
        Thread.getAllStackTraces().keys.filter { it.name == CLOSING_THREAD }.forEach { it.join(TURN_LIMIT_MS) }
        return "${closedOn.count { it == CLOSING_THREAD }} by the closing thread"
    }

    private companion object {
        const val CLOSING_THREAD = "transport-close"
    }
}
```

#### T-1 `sdlc/artifacts/build/sprints/sprint-025/BUG-049/evidence/tools/bug049.py`

Blob `0c75d813132f131f8504f5d7687524193af5ea0c`.

```python
"""BUG-049: the test side, the fix, the injections and the verdict on a run. From the repository root:
  python -B -I -X utf8 bug049.py state start|tests|fixed    blobs of all files, nothing written
  python -B -I -X utf8 bug049.py tests <plan.md>            F-1 written from the plan, S-1 to S-6 (the scripted server)
  python -B -I -X utf8 bug049.py fix <WORK>                 E-1 to E-21 (E-4 in two places), then the pristine copies
  python -B -I -X utf8 bug049.py inject <WORK> <id>         one fault, only on the fixed files
  python -B -I -X utf8 bug049.py restore <WORK>             the pristine copies back
  python -B -I -X utf8 bug049.py classes <run>              the --tests arguments of a run
  python -B -I -X utf8 bug049.py judge <run> <test-results-dir> <Gradle's log>
  python -B -I -X utf8 bug049.py totals <test-results-dir>  the sums and one line for each class
  python -B -I -X utf8 bug049.py cover <jacoco.xml>         the missed lines of the changed files, with their text
  python -B -I -X utf8 bug049.py newmissed <cover of I0> <cover of the end>
Texts are compared with LF; a file keeps the line ends it has. A blob is what Git would store."""
import glob, hashlib, os, re, sys
import xml.etree.ElementTree as ET

IMAP = 'k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/'
CONN, STORE, NOTICE = IMAP + 'ImapConnection.java', IMAP + 'ImapStore.java', 'k9mail-vendored/NOTICE'
MAIN = 'app/src/main/java/com/zegoggles/smssync/'
ADAPTER, PORT = MAIN + 'mail/transport/K9MailTransport.java', MAIN + 'mail/transport/MailTransport.java'
BW, WC, TURN = MAIN + 'service/BackupWorker.kt', MAIN + 'service/WorkerCancellation.kt', MAIN + 'service/BackupTurn.kt'
TESTS = 'app/src/test/java/com/zegoggles/smssync/mail/transport/'
SERVER, NEW = TESTS + 'ScriptedImapServer.kt', TESTS + 'HungConnectionTest.kt'
HUNG = 'com.zegoggles.smssync.mail.transport.HungConnectionTest'
REFUSED = 'com.zegoggles.smssync.mail.transport.RefusedAppendTest'
WAIT = 'com.zegoggles.smssync.service.BackupsWaitTest'
BLOBS = {
    'start': {CONN: 'cca3f642444a7a219e0a4c41e2cb097ff42a48b6', STORE: 'f20d94a9b9e0dd142dbbe68370c662c75cf4b7b4',
              NOTICE: 'c2cf4a7271ebcc6516c562b2417eee3029900b1b', ADAPTER: '761edcd89de154d5de34f9e77a87ffe05643244c',
              PORT: '5f439147e0ccdd7598a088c75baa41a9dd57b26f', BW: '2d479c4dfea36440e6fa84eff57e4faa7d973400',
              WC: '76b4224989d70c8710c09d61784c713d9eead4c3', TURN: '0e892529f97c43bb685e2ce7cbae4dd2377151d4',
              SERVER: 'e2593edac2d216b06472bd68dd78cc8e06c8df7b', NEW: 'absent'},
    'tests': {SERVER: 'ba850354f2deb38f308c9c8d7528fef418175005', NEW: 'f91e8969d51fa4d1fa02a4610c33a0e367aff8f9'},
    'fixed': {CONN: '30f38e37f1327385835f1805537cd2b50414e865', STORE: 'd2b326c4a42e373ce93edfd77e2a0186044d07d8', NOTICE: '84940f3873423457dea2b5a03baf210424ceae41', ADAPTER: 'b13fe7a7b1ef45779f4906d170fd5152ae03a941', PORT: '6234feb262155bf7e2da61605609058e5457bcae', BW: 'e0f4b4fafd5f44c11405839e43571ca33f04bad2', WC: '0c10fc2105e1b3b431ba0b158c16c1d7ac9bf727'},
}
BLOBS['tests'] = {**BLOBS['start'], **BLOBS['tests']}
BLOBS['fixed'] = {**BLOBS['tests'], **BLOBS['fixed']}
FIXED = BLOBS['fixed']

# ---- the test side: the scripted server gets a pause, and counts its connections ---------------------------
S_EDITS = [
    (SERVER, '''begins with "+" also reads the message's text; [CLOSE] closes the connection.
''', '''begins with "+" also reads the message's text; [CLOSE] closes the connection; [pause] waits (BUG-049).
'''),
    (SERVER, '''import java.util.concurrent.CopyOnWriteArrayList
''', '''import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger
'''),
    (SERVER, '''    val stored = CopyOnWriteArrayList<Long>()
''', '''    val stored = CopyOnWriteArrayList<Long>()
    /** BUG-049: the connections accepted so far, and how many of them have ended, from either side. */
    val accepted: Int get() = sockets.size
    val ended = AtomicInteger()
'''),
    (SERVER, '''    } catch (ended: IOException) {
        // the client has gone, or was silent for too long
    }
''', '''    } catch (gone: IOException) {
        // the client has gone, or was silent for too long
    } finally {
        ended.incrementAndGet()
    }
'''),
    (SERVER, '''                if (step == CLOSE) return false
''', '''                if (step == CLOSE) return false
                if (step.startsWith(PAUSE)) {
                    Thread.sleep(step.removePrefix(PAUSE).toLong())
                    continue
                }
'''),
    (SERVER, '''        const val CLOSE = "<close>"
''', '''        const val CLOSE = "<close>"
        /** BUG-049: a step that waits for [ms] before the next one. */
        fun pause(ms: Long) = "$PAUSE$ms"
        private const val PAUSE = "<pause>"
'''),
]

# ---- the fix ----------------------------------------------------------------------------------------------
HANDLER = '''        if (cause != null) Thread({ closeUnlessTheWorkEnds(transport, workEnded) }, "transport-close").apply { isDaemon = true }.start()
'''
AT_END = '''        workEnded.countDown()
        cancelWatch.complete()
        closeQuietly(transport)
'''
GRACE = '''    if (!workEnded.await(CANCEL_GRACE_MS, TimeUnit.MILLISECONDS)) closeQuietly(transport)
'''
HELPER = '''
/** BUG-049: how long the work of a cancelled run gets to end by itself before its transport is closed. */
internal const val CANCEL_GRACE_MS = 2_000L

/**
 * BUG-049: [work] is what a backup run does with [transport]. The transport is closed when the
 * work has ended, however it ended, and when the job running the caller is cancelled meanwhile
 * (CNTR-MODERNIZATION-007, Rule 7; CNTR-MODERNIZATION-004, Rule 9).
 *
 * At a cancel the work first gets [CANCEL_GRACE_MS] to end by itself: an upload whose reply
 * comes in that time is recorded as before, and the run stops at its next check. Then the
 * transport is closed. That ends a call of [work] that waits in a read or a TLS handshake on
 * one of the transport's connections, or in a write on an unencrypted one: the call fails with
 * a MailException, and the catch that receives it asks [rethrowIfCancelled].
 *
 * The close of an encrypted connection writes a closing alert first. While that cannot be
 * written, the close waits and ends nothing on that connection (Rule 7, known gap 1): while
 * the work is blocked in a write on it, when the run keeps its turn until that write ends by
 * itself; or while its send buffer is full, when a read of the work ends by its own limit of
 * 120 s. What follows then depends on the kind of TLS socket. With the engine kind, as far as
 * it was run, the run ends and gives its turn back, and the closing thread and its socket stay
 * until the operating system gives the connection up: one of each for every such cancel. With
 * a TLS whose second close waits behind the first, the run stays in its own close of the
 * connection and keeps its turn. What the socket over the file descriptor does (Android 7 to
 * 10) is not known.
 *
 * A cancel reaches this on the thread that cancels (for a worker, a thread of WorkManager's),
 * which must not wait. So the grace and the close after a cancel run on a thread of their own.
 * The close at the end runs on the caller's thread. A cancel that comes when the work has ended
 * closes nothing itself. [work] runs in the caller's own coroutine: no scope is opened around
 * it, so [rethrowIfCancelled] inside it asks the run's own job.
 */
internal suspend fun <T> closingTransport(transport: MailTransport, work: suspend () -> T): T {
    val workEnded = CountDownLatch(1)
    val cancelWatch = Job(currentCoroutineContext().job)
    cancelWatch.invokeOnCompletion { cause ->
''' + HANDLER + '''    }
    try {
        return work()
    } finally {
''' + AT_END + '''    }
}

/** On the closing thread: the grace, then the close. Once the work has ended nothing is closed here: its finally does that. */
private fun closeUnlessTheWorkEnds(transport: MailTransport, workEnded: CountDownLatch) {
''' + GRACE + '''}

/** The port's close() does not throw. An implementation that does must not end the app or replace the run's result. */
private fun closeQuietly(transport: MailTransport) {
    runCatching { transport.close() }.onFailure { Log.w(BackupWorker.TAG, "closing the mail transport failed", it) }
}
'''
RETHROW_1 = '''            rethrowIfCancelled(e, TAG, "BackupWorker.fetchAndBackupItems")
'''
RETHROW_2 = '''                    rethrowIfCancelled(ignored, TAG, "BackupWorker.handleAuthError")   // BUG-049, as in fetchAndBackupItems
'''
AGAIN = 'backupCursors(retryCursors, retryConfig, preferences, converter, calendarSyncer, retryItemsToSync)\n'
SECOND = '''                        closingTransport(newTransport) {
                            ''' + AGAIN + '''                        }
'''
ADAPTER_CLOSE = '''    public void close() {
        store.abortConnections();
    }
'''
OPEN_HEAD = '''        // BUG-049 (see NOTICE): an aborted connection is never opened, and it never answers with the unchecked
        // "open() called after close()" below: its caller gets an I/O error, however often it asks.
        failIfAborted();
'''
AFTER_CONNECT = '''            socket = connect();
            failIfAborted();
'''
ABORT_BODY = '''        aborted = true;
        IOUtils.closeQuietly(socket);
'''
LATE = '            if (answerTimeout > 0 && System.nanoTime() - answerDeadline > 0) {\n'
WRITE_1 = '''            out.write(oneByte);
            restartAnswerClock();
'''
WRITE_N = '''            out.write(buffer, offset, length);
            restartAnswerClock();
'''
CONN_NEW = '''    /**
     * BUG-049 (see NOTICE): closes this connection's socket, from any thread, and nothing else. A thread that
     * waits on it in a read or a TLS handshake, or in a write on an unencrypted connection, gets an I/O error
     * and does the rest, as after any other one. The close of an encrypted connection first writes a closing
     * alert. While that cannot be written, this call does not return and ends nothing: while a thread is
     * blocked in a write on the connection, or while its send buffer is full. In the second case a thread
     * that waits in a read is not released either: its read ends by the read limit. A connect in flight is
     * not interrupted: the connection fails as soon as it is connected.
     */
    void abort() {
''' + ABORT_BODY + '''    }

    private void failIfAborted() throws IOException {
        if (aborted) {
            throw new IOException("The connection was closed by the app");
        }
    }

    /**
     * BUG-049 (see NOTICE): how long after the last byte sent a read of the server's answer may still begin, in
     * milliseconds; 0 or below: no limit.
     */
    void setAnswerTimeout(int millis) {
        answerTimeout = millis;
    }

    private void restartAnswerClock() {
        answerDeadline = System.nanoTime() + answerTimeout * 1000000L;
    }

    /**
     * BUG-049 (see NOTICE): no read begins after the time for the server's answer is up. A read that has begun
     * is not cut off.
     */
    private class AnswerInput extends FilterInputStream {
        AnswerInput(InputStream in) {
            super(in);
        }

        @Override
        public int read() throws IOException {
            failIfLate();
            return in.read();
        }

        @Override
        public int read(byte[] buffer, int offset, int length) throws IOException {
            failIfLate();
            return in.read(buffer, offset, length);
        }

        /** By way of the reads above: the stream's own skip would read from the socket without being asked. */
        @Override
        public long skip(long count) throws IOException {
            byte[] buffer = new byte[BUFFER_SIZE];
            long skipped = 0;
            while (skipped < count) {
                int read = read(buffer, 0, (int) Math.min(buffer.length, count - skipped));
                if (read < 0) {
                    break;
                }
                skipped += read;
            }
            return skipped;
        }

        private void failIfLate() throws IOException {
''' + LATE + '''                throw new SocketTimeoutException("No end of the server's answer within " + answerTimeout + " ms");
            }
        }
    }

    /** BUG-049 (see NOTICE): the time for the server's answer begins anew with everything that is sent. */
    private class AnswerClock extends FilterOutputStream {
        AnswerClock(OutputStream out) {
            super(out);
        }

        @Override
        public void write(int oneByte) throws IOException {
''' + WRITE_1 + '''        }

        @Override
        public void write(byte[] buffer, int offset, int length) throws IOException {
''' + WRITE_N + '''        }
    }

'''
HAND_LIMIT = '''        connection.setAnswerTimeout(answerTimeout);
'''
HAND_FLAG = '''        if (aborted) {
            connection.abort();
        }
'''
ABORT_ALL = '''        for (ImapConnection connection : made) {
            try {
                connection.abort();
            } catch (RuntimeException e) {
                Log.w(LOG_TAG, "BUG-049: the close of a connection has thrown; the others are closed all the same", e);
            }
        }
'''
STORE_NEW = '''    ImapConnection createImapConnection() {
        ImapConnection connection =
                new ImapConnection(new StoreImapSettings(), mTrustedSocketFactory, connectivityManager);
''' + HAND_LIMIT + '''        synchronized (madeConnections) {
            madeConnections.add(connection);
        }
''' + HAND_FLAG + '''        return connection;
    }

    /**
     * BUG-049 (see NOTICE): ends this store's use of the network, from any thread. Every connection the store
     * has made is closed, pooled or in use, one after the other, also if the close of one throws; one that is
     * made or connected later fails when it is opened. A thread that waits on one of them in a read or a TLS
     * handshake, or in a write on an unencrypted connection, gets an I/O error. While the closing alert of an
     * encrypted connection cannot be written (a write is blocked on it, or its send buffer is full), this
     * call waits there and ends nothing on that connection (ImapConnection.abort).
     */
    public void abortConnections() {
        aborted = true;
        List<ImapConnection> made;
        synchronized (madeConnections) {
            made = new ArrayList<ImapConnection>(madeConnections);
        }
''' + ABORT_ALL + '''    }

    /** BUG-049 (see NOTICE): for the connections made from now on, in milliseconds; 0 or below: no limit. */
    public void setAnswerTimeout(int millis) {
        answerTimeout = millis;
    }
'''
E_EDITS = [
    # E-1 to E-6: ImapConnection
    (CONN, '''import java.io.BufferedOutputStream;
import java.io.IOException;
''', '''import java.io.BufferedOutputStream;
import java.io.FilterInputStream;
import java.io.FilterOutputStream;
import java.io.IOException;
'''),
    (CONN, '''    private Socket socket;
''', '''    private volatile Socket socket;   // BUG-049 (see NOTICE): abort() reads it from another thread
'''),
    (CONN, '''    private boolean open = false;

''', '''    private boolean open = false;
    // BUG-049 (see NOTICE): set by abort(); and the limit for the server's answer (no read begins after it)
    private volatile boolean aborted = false;
    private int answerTimeout = 0;
    private long answerDeadline;

'''),
    (CONN, '''    public void open() throws IOException, MessagingException {
        if (open) {
''', '''    public void open() throws IOException, MessagingException {
''' + OPEN_HEAD + '''        if (open) {
'''),
    (CONN, '''            socket = connect();
''', AFTER_CONNECT),
    (CONN, '''        inputStream = new PeekableInputStream(new BufferedInputStream(input, BUFFER_SIZE));
        responseParser = new ImapResponseParser(inputStream);
        outputStream = new BufferedOutputStream(output, BUFFER_SIZE);
''', '''        restartAnswerClock();
        inputStream = new PeekableInputStream(new BufferedInputStream(new AnswerInput(input), BUFFER_SIZE));
        responseParser = new ImapResponseParser(inputStream);
        outputStream = new BufferedOutputStream(new AnswerClock(output), BUFFER_SIZE);
'''),
    (CONN, '''    private static class ConnectableAddress implements''', CONN_NEW + '''    private static class ConnectableAddress implements'''),
    # E-7 to E-10: ImapStore
    (STORE, '''import java.util.Collection;
import java.util.EnumSet;
''', '''import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
'''),
    (STORE, '''import java.util.Set;

''', '''import java.util.Set;
import java.util.WeakHashMap;

'''),
    (STORE, '''    private FolderNameCodec folderNameCodec;
''', '''    private FolderNameCodec folderNameCodec;

    /**
     * BUG-049 (see NOTICE): no read of a server's answer begins later than this after the last byte sent to it,
     * in milliseconds. It is no total for a command: a read that has begun is not cut off.
     */
    public static final int ANSWER_TIMEOUT = 300000;

    // BUG-049 (see NOTICE): the connections this store has made and that somebody still holds, pooled or in use
    private final Set<ImapConnection> madeConnections =
            Collections.newSetFromMap(new WeakHashMap<ImapConnection, Boolean>());
    private volatile boolean aborted = false;
    private volatile int answerTimeout = ANSWER_TIMEOUT;
'''),
    (STORE, '''    ImapConnection createImapConnection() {
        return new ImapConnection(new StoreImapSettings(), mTrustedSocketFactory, connectivityManager);
    }
''', STORE_NEW),
    # E-11: NOTICE (IC-1)
    (NOTICE, '''Changes made since then, by SMS Backup+ (behavior changes unless noted):

''', '''Changes made since then, by SMS Backup+ (behavior changes unless noted):

  BUG-049  ImapStore.abortConnections, ImapConnection.abort: added, so that the app
           can close every connection of a store from another thread, pooled or in
           use; none can be opened afterwards, and one whose connect is in flight
           fails as soon as it is connected. A thread that waits on such a
           connection in a read or a TLS handshake, or in a write on an unencrypted
           connection, gets an I/O error. The close of an encrypted connection first
           writes a closing alert: while a write is blocked on the connection, or
           its send buffer is full, the closing call waits and ends nothing on it.
           An aborted connection's open() throws an IOException, never the unchecked
           "open() called after close()". The connection's socket field is volatile
           for it.
           ImapStore.ANSWER_TIMEOUT, ImapStore.setAnswerTimeout, ImapConnection: no
           read of a server's answer begins later than 300 s after the last byte
           sent to it (SocketTimeoutException). A read that has begun is not cut
           off, and every byte sent starts the 300 s anew: it is no total for a
           command. A skip on the stream is done by way of its reads, so that it
           is asked as well. Before, only each single read from the socket had a limit
           (120 s of silence). The IDLE code of ImapFolderPusher, which the app does
           not use, waits longer than that for the server and would be cut off.
'''),
    # E-12, E-13: the adapter and the port
    (ADAPTER, '''    public void closeFolders() {
        store.closeFolders();
    }
''', '''    public void closeFolders() {
        store.closeFolders();
    }

    /**
     * BUG-049: closes every connection of the k-9 store, pooled or in use, from any thread, and lets it open
     * none afterwards. The rule: CNTR-MODERNIZATION-007, Rule 7.
     */
    @Override
''' + ADAPTER_CLOSE),
    (PORT, '''    void closeFolders();
''', '''    void closeFolders();

    /**
     * Ends this transport's use of the network (BUG-049; CNTR-MODERNIZATION-007, Rule 7). May be called from
     * any thread and more than once, and does <strong>not</strong> throw. Every connection the transport has
     * made is closed, pooled or in use, and none is opened afterwards: every later operation that needs the
     * server fails, with a {@link MailException} or, for {@link #importMessageBody}, with its report of a
     * failure. {@link #closeFolders()} may still be called.
     *
     * <p>A call of another thread that waits in a read or in a TLS handshake on one of these connections, or
     * in a write on an unencrypted one, ends in the same way. <strong>The close of an encrypted connection
     * first writes a closing alert. While that cannot be written, this call does not return and ends nothing
     * on that connection:</strong> while a thread is blocked in a write on it, or while its send buffer is
     * full; a read that waits behind a full send buffer then ends by its own limit of 120 s (Rule 7, known
     * gap 1). A connect in flight, a host-name lookup and the adapter's pause after it has created a folder
     * end by themselves first (known gaps 2 to 4). A caller that must not wait calls this from a thread of
     * its own.
     *
     * <p>The worker closes each transport a backup run has used: when the run's work has ended, and when the
     * run is cancelled, after a grace of 2 s in which the work may end by itself. A restore does not close
     * its transport. The default does nothing: for an implementation that makes no connection. One that makes
     * connections must override it.
     */
    default void close() {
    }
'''),
    # E-14 to E-17: the worker's helper
    (WC, '''import android.util.Log
''', '''import android.util.Log
import com.zegoggles.smssync.mail.transport.MailTransport
'''),
    (WC, '''import kotlinx.coroutines.CancellationException
''', '''import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
'''),
    (WC, '''import kotlinx.coroutines.isActive
''', '''import kotlinx.coroutines.isActive
import kotlinx.coroutines.job
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
'''),
    (WC, '''    if (e is CancellationException) throw e
    context.ensureActive()
}
''', '''    if (e is CancellationException) throw e
    context.ensureActive()
}
''' + HELPER),
    # E-18 to E-21: the worker
    (BW, '''        return executeBackup(config, preferences, authPreferences, applicationContext)
''', '''        // BUG-049: the transport is closed when the run's work has ended, and after a short grace when the run is
        // cancelled (closingTransport says which waiting calls that ends; CNTR-MODERNIZATION-007, Rule 7).
        return closingTransport(transport) { executeBackup(config, preferences, authPreferences, applicationContext) }
'''),
    (BW, '''            // U-026: MailException replaces k-9 MessagingException
            Log.w(TAG, "BackupWorker: MailException — retrying", e)
''', '''            // U-026: MailException replaces k-9 MessagingException
            // BUG-049: a cancelled run ends as a cancellation here too; closing its transport causes such an exception.
''' + RETHROW_1 + '''            Log.w(TAG, "BackupWorker: MailException — retrying", e)
'''),
    (BW, '''                        ''' + AGAIN, '''                        // BUG-049: the second transport is closed like the first.
''' + SECOND),
    (BW, '''                    // U-026: MailException replaces MessagingException
                    Log.w(TAG, "BackupWorker: MailException during token refresh", ignored)
''', '''                    // U-026: MailException replaces MessagingException
''' + RETHROW_2 + '''                    Log.w(TAG, "BackupWorker: MailException during token refresh", ignored)
'''),
]

# ---- the injections: id -> [(file, old, new), ...] ---------------------------------------------------------
BACK = '        try {\n            return work(waited)\n        } finally {\n            mutex.unlock()\n        }\n'
UPLOAD = '        val confirmedMaxDate: Long = transport.appendMessages(folder, result)\n'
INJ = {
    'M-1': [(WC, HANDLER, HANDLER.replace('cause != null', 'cause == null'))],
    'M-2': [(WC, AT_END, '        workEnded.countDown()\n        cancelWatch.complete()\n')],
    'M-3': [(BW, RETHROW_1, '')],
    'M-4': [(BW, RETHROW_2, '')],
    'M-5': [(BW, SECOND, '                        ' + AGAIN)],
    'M-6': [(ADAPTER, ADAPTER_CLOSE, '    public void close() {\n    }\n')],
    'M-7': [(STORE, ABORT_ALL, '')],
    'M-8': [(STORE, HAND_FLAG, '')],
    'M-9': [(CONN, OPEN_HEAD, ''), (CONN, AFTER_CONNECT, '            socket = connect();\n')],
    'M-10': [(CONN, ABORT_BODY, '        aborted = true;\n')],
    'M-11': [(CONN, LATE, LATE.replace('answerTimeout > 0', 'answerTimeout < 0'))],
    'M-12': [(CONN, WRITE_1, '            out.write(oneByte);\n'), (CONN, WRITE_N, '            out.write(buffer, offset, length);\n')],
    'M-13': [(STORE, HAND_LIMIT, '')],
    'M-14': [(WC, GRACE, '    closeQuietly(transport)\n')],
    'M-15': [(CONN, OPEN_HEAD, '')],
    'M-16': [(WC, AT_END, '        cancelWatch.complete()\n        closeQuietly(transport)\n')],
    # run again: U-086's M-6 and M-13 (the turn), BUG-051's M-5 (the caller's duty of Rule 6), word for word
    'R-86-6': [(TURN, BACK, '        return work(waited).also { mutex.unlock() }\n')],
    'R-86-13': [(BW, AGAIN, 'BackupTurn.take({}) { ' + AGAIN[:-1] + ' }\n')],
    'R-51-5': [(BW, UPLOAD, '        dataTypePreferences.setMaxSyncedDateAfterAppend(type, result.maxDate, result.mapList)\n' + UPLOAD)],
}
INJECTED = {
    'M-1': 'e38cd20b1693d776f1d8f393a19d273db0838b67', 'M-2': 'd1ecd5abf3780da5b290ac36614670810d8a1c5d', 'M-3': '2f17607e6430eb760933bb980e3f03ae0fadf91c', 'M-4': '73ec189e1a4dea90cb36d66ee69095ba8310143e',
    'M-5': '34b4d7b03086aceaa899e6f0d66a78b29819941f', 'M-6': '9047f5831f4406ac0da39a4340b2c63fc8e44066', 'M-7': 'd68d8384ccffb7374c99319b7b6d173b1c0a65d0', 'M-8': 'c8041c8ad5af67acc0fa4971cf7f22e94893301e',
    'M-9': 'ce2c28582a4d1403d9353228e7827e4356988885', 'M-10': '6860008186dfa313bdf86a97e5b9eeb5560f4b60', 'M-11': '793e86648e1af38a4ce82d37cc33b4adc7c49e76', 'M-12': '57deb3f05b63d9fcfd5d306a5a087a824306300d',
    'M-13': '228528ee79e61dbb3a19b6b609cecc29e624eefa', 'M-14': '005150228f59b3255bb7338392a7030944e070bf', 'M-15': '4b07c75d5e7b9ba6843b7e5a17053cff8a6fed62', 'M-16': '382802c26dbacf3d6ba9adef34f5b9197e8611fa',
    'R-86-6': 'ab5bc6de20824dd15f08524a46e7dad5991c664b', 'R-86-13': 'b0bf5d9e5952312ba8db28c0488a2d7cc11470cf', 'R-51-5': 'c09049c07ca5cd3b047c40f5c07987fc59394408',
}

# ---- the tests, and what each run must show ----------------------------------------------------------------
CANCEL = 'cancelledWhileItWaitsForTheServer_endsCancelled_andTheNextBackupIsServed'
IN_TIME = 'cancelledDuringAnUploadTheServerConfirmsInTime_theMessageCounts_andIsNotUploadedAgain'
SECOND_TRY = 'cancelledInTheSecondAttemptAfterARefusedLogin_theSecondTransportIsClosedToo'
SECOND_FAILS = 'secondAttemptFailsWhileTheRunIsNotCancelled_keepsItsMapping_andItsTransportIsClosedOnTheRunsThread'
END, END_REFUSED = 'afterABackup_noConnectionOfTheRunIsLeftOpen', 'afterARefusedBackup_noConnectionOfTheRunIsLeftOpen'
CLOSED = 'closedTransport_makesNoNewConnection_andItsCallsFailAtOnce'
AFTER_CLOSE = 'afterClose_everyLaterOperationFailsWithAMailException_alsoOnAFolderThatWasOpen'
TRICKLE = 'serverThatNeverEndsItsAnswer_theUploadFailsAtTheLimit_andTheNextBackupTakesTheSms'
SLOW = 'answerThatComesInTime_isNotCutOff_thoughTheUploadTakesLongerThanTheLimit'
CASES = {
    HUNG: {CANCEL, IN_TIME, SECOND_TRY, SECOND_FAILS, END, END_REFUSED, CLOSED, AFTER_CLOSE, TRICKLE, SLOW},
    REFUSED: 15,   # the other classes: the number of their tests
    WAIT: 30,
}
STILL = ('end of the cancelled backup', 'still runs')
OPEN = ('connections of the run after its end', '2 of 3 still open')
OWN_LIMIT = ('what ended the upload of the second transport', "the fixture's own limit")
NOT_CLOSED = ('checkSettings() after close()', 'returned normally')
STILL_UPLOADS = ('the first upload after close()', 'returned normally')
NO_LIMIT = ('why the upload ended', 'the connection ended first')
AFTER_REFRESH = ('end of the backup that was cancelled in its second attempt', 'failure(auth_error_after_refresh)')
NEVER_CLOSED = ('closes of the second transport', 'closed 0 time(s)')
# run -> class -> the tests that must fail, each with the texts its failure must hold ('' = any); every other test must pass
WANT = {
    'RED': {HUNG: {CANCEL: STILL, SECOND_TRY: AFTER_REFRESH, SECOND_FAILS: NEVER_CLOSED, END: OPEN, END_REFUSED: OPEN, CLOSED: NOT_CLOSED,
                   AFTER_CLOSE: STILL_UPLOADS, TRICKLE: NO_LIMIT}},
    'FIXED': {HUNG: {}},
    'M-1': {HUNG: {CANCEL: STILL, SECOND_TRY: OWN_LIMIT}},
    'M-2': {HUNG: {END: OPEN, END_REFUSED: OPEN, SECOND_FAILS: NEVER_CLOSED}},
    'M-3': {HUNG: {CANCEL: ('end of the cancelled backup', 'retry')}},
    'M-4': {HUNG: {SECOND_TRY: AFTER_REFRESH}},
    'M-5': {HUNG: {SECOND_TRY: OWN_LIMIT, SECOND_FAILS: NEVER_CLOSED}},
    'M-6': {HUNG: {CANCEL: STILL, END: OPEN, END_REFUSED: OPEN, CLOSED: NOT_CLOSED, AFTER_CLOSE: STILL_UPLOADS}},
    'M-7': {HUNG: {CANCEL: STILL, END: OPEN, END_REFUSED: OPEN, AFTER_CLOSE: STILL_UPLOADS}},
    'M-8': {HUNG: {CLOSED: NOT_CLOSED, AFTER_CLOSE: STILL_UPLOADS}},
    'M-9': {HUNG: {CLOSED: NOT_CLOSED, AFTER_CLOSE: STILL_UPLOADS}},
    'M-10': {HUNG: {CANCEL: STILL, END: OPEN, END_REFUSED: OPEN}},
    'M-11': {HUNG: {TRICKLE: NO_LIMIT}},
    'M-12': {HUNG: {SLOW: ('the backup against the slow server', 'retry; watermark none; 0 recorded')}},
    'M-13': {HUNG: {TRICKLE: NO_LIMIT}},
    'M-14': {HUNG: {IN_TIME: ('what the backup left that was cancelled during its upload', 'watermark none; 0 recorded')}},
    'M-15': {HUNG: {AFTER_CLOSE: ('the second upload after close()', 'IllegalStateException'),
                    CLOSED: ('connections the server has accepted since the close', '1 new')}},
    'M-16': {HUNG: {IN_TIME: ('closes after a work that ended inside the grace', '1 by the closing thread')}},
    'R-86-6': {WAIT: {'turnIsGivenBack_afterSuccess_nothing_retry_failure': '', 'turnIsGivenBack_afterACancelDuringAnUpload': '',
                      'cancelledInsideAnUpload_theReplacementWaitsUntilItHasReturned': ''},
               HUNG: {CANCEL: ('end of the next backup', 'no result'), IN_TIME: ('end of the backup after the cancelled upload', 'no result'),
                      SECOND_TRY: ('the turn was still taken after the test',)}},
    'R-86-13': {WAIT: {'refusedLogin_theRunDoesNotWaitForItself_andGivesTheTurnBack': '', 'refusedLogin_theSecondAttemptIsInsideTheTurn': ''},
                HUNG: {SECOND_TRY: ('fixture: the upload of the second transport was not reached',),
                       SECOND_FAILS: ('end of the backup whose second attempt failed', 'no result')}},
    'R-51-5': {REFUSED: {'refusedSms_leavesNoTrace_andTheNextBackupTakesIt': '', 'secondOfThreeSmsRefused_theFirstCounts_theOthersWaitForTheNextBackup': '',
                         'searchRefusedAfterTheOk_theUploadFails_andIsRepeated': '', 'malformedReply_failsTheBackupAtOnce_andLeavesNoTrace': ''},
               HUNG: {CANCEL: ('what the cancelled backup left', 'watermark D+0; 1 recorded'),
                      END_REFUSED: ('the refused backup', 'retry; watermark D+0; 1 recorded'),
                      TRICKLE: ('the backup against the server that never ends its answer', 'retry; watermark D+0; 1 recorded')}},
}
# the files whose missed lines 'cover' lists: (package in the report, source folder)
COVERED = [('com/zegoggles/smssync/service', BW), ('com/zegoggles/smssync/service', WC),
           ('com/zegoggles/smssync/mail/transport', ADAPTER), ('com/zegoggles/smssync/mail/transport', PORT),
           ('com/zegoggles/smssync/mail/transport', SERVER)]


def read(path):
    with open(path, 'rb') as f:
        return f.read()


def write(path, data):
    with open(path, 'wb') as f:
        f.write(data)


def blob(data):
    data = data.replace(b'\r\n', b'\n')
    return hashlib.sha1(b'blob %d\0' % len(data) + data).hexdigest()


def must(wanted):
    bad = 0
    for path, want in wanted.items():
        found = blob(read(path)) if os.path.exists(path) else 'absent'
        bad += found != want
        print('ok ' if found == want else 'BAD', found, path if path.startswith(('app/', 'k9mail-vendored/')) else os.path.basename(path))
    if bad:
        sys.exit(1)


def swap(edits):
    """All old texts are looked for before anything is written."""
    texts, crlf = {}, {}
    for path, old, new in edits:
        if path not in texts:
            data = read(path)
            crlf[path] = b'\r\n' in data
            texts[path] = data.decode('utf-8').replace('\r\n', '\n')
        if texts[path].count(old) != 1:
            sys.exit(f'BAD old text found {texts[path].count(old)} times in {path}, nothing written:\n{old}')
        texts[path] = texts[path].replace(old, new)
    for path, text in texts.items():
        write(path, (text.replace('\n', '\r\n') if crlf[path] else text).encode('utf-8'))


def judge(run, results, log):
    bad, cases, expected = 0, 0, 0
    for cls, want in WANT[run].items():
        files = glob.glob(os.path.join(results, f'TEST-{cls}.xml'))
        suite = ET.parse(files[0]).getroot() if files else ET.Element('none')
        seen = set()
        for case in suite.iter('testcase'):
            name = case.get('name')
            seen.add(name)
            fault = case.find('failure') if case.find('failure') is not None else case.find('error')
            text = '' if fault is None else ((fault.get('message') or '') + '\n' + (fault.text or '')).split('\n\tat ')[0]
            texts = want.get(name)
            texts = (texts,) if isinstance(texts, str) else texts
            good = (fault is None and case.find('skipped') is None) if texts is None else fault is not None and all(t in text for t in texts)
            bad += not good
            print('ok ' if good else 'BAD', 'passed' if fault is None else 'failed', case.get('time') + ' s', name)
            if fault is not None:
                print('      ' + '\n      '.join(text.strip().splitlines()[:6]))
        known = CASES[cls]
        if (seen != known) if isinstance(known, set) else (len(seen) != known) or not set(want) <= seen:
            bad += 1
            print(f'BAD cases of {cls}: {len(seen)} seen;', sorted(seen ^ known) if isinstance(known, set) else f'{known} expected, or an expected one is missing')
        cases, expected = cases + len(seen), expected + len(want)
        print(f"class {cls.split('.')[-1]} time {suite.get('time')} s")
    end = [x for x in read(log).decode('utf-8', 'replace').splitlines() if x.startswith('exit=')]
    if len(end) != 1 or (end[0] == 'exit=0') != (expected == 0):
        bad += 1
        print('BAD Gradle ended with', end or 'no exit line')
    print(f'RESULT run={run} cases={cases} expected-failures={expected}', 'matches' if not bad else 'DOES NOT MATCH')
    sys.exit(1 if bad else 0)


def totals(results):
    sums, lines = [0, 0, 0, 0], []
    for path in sorted(glob.glob(os.path.join(results, 'TEST-*.xml'))):
        suite = ET.parse(path).getroot()
        counts = [int(suite.get(k, 0)) for k in ('tests', 'failures', 'errors', 'skipped')]
        sums = [a + b for a, b in zip(sums, counts)]
        lines.append(f"  {suite.get('name')} tests={counts[0]} failures={counts[1]} errors={counts[2]} skipped={counts[3]} {suite.get('time')} s")
    print(f'files={len(lines)} tests={sums[0]} failures={sums[1]} errors={sums[2]} skipped={sums[3]}', *lines, sep='\n')
    sys.exit(0 if lines else 1)


def cover(report):
    """For each changed file: its lines in the report, and each missed line with its text (not its number, which moves)."""
    packages = {p.get('name'): p for p in ET.parse(report).getroot().iter('package')}
    for package, path in COVERED:
        name = os.path.basename(path)
        source = [s for s in packages[package].iter('sourcefile') if s.get('name') == name] if package in packages else []
        if not source:
            print(f'FILE {name} not in the report')
            continue
        text = read(path).decode('utf-8').replace('\r\n', '\n').split('\n')
        lines = list(source[0].iter('line'))
        missed = [text[int(x.get('nr')) - 1].strip() for x in lines if x.get('ci') == '0']
        print(f'FILE {name} lines={len(lines)} missed={len(missed)}')
        for m in missed:
            print(f'MISSED {name} | {m}')


def newmissed(before, after):
    def missed(path):
        found = {}
        for line in read(path).decode('utf-8').replace('\r\n', '\n').split('\n'):
            if line.startswith('MISSED '):
                found[line] = found.get(line, 0) + 1
        return found
    old, new = missed(before), missed(after)
    more = [(line, n - old.get(line, 0)) for line, n in sorted(new.items()) if n > old.get(line, 0)]
    for line, n in more:
        print(f'NEW x{n} {line}')
    print('RESULT newmissed', 'none' if not more else f'{len(more)} texts: NOT OK')
    sys.exit(1 if more else 0)


def main():
    cmd = sys.argv[1]
    if cmd == 'judge':
        judge(sys.argv[2], sys.argv[3], sys.argv[4])
    elif cmd == 'totals':
        totals(sys.argv[2])
    elif cmd == 'cover':
        cover(sys.argv[2])
    elif cmd == 'newmissed':
        newmissed(sys.argv[2], sys.argv[3])
    elif cmd == 'classes':
        print(' '.join('--tests ' + cls for cls in WANT[sys.argv[2]]))
    elif cmd == 'state':
        must(BLOBS[sys.argv[2]])
    elif cmd == 'tests':
        must(BLOBS['start'])
        plan = read(sys.argv[2]).decode('utf-8').replace('\r\n', '\n')
        found = re.search(r'^#### F-1 .*?^\x60{3}kotlin\n(.*?)^\x60{3}$', plan, re.S | re.M)
        write(NEW, found.group(1).encode('utf-8'))
        swap(S_EDITS)
        must(BLOBS['tests'])
    else:
        copies = {path: os.path.join(sys.argv[2], 'fixed-' + os.path.basename(path)) for path in FIXED if path != NEW}
        saved = {copies[path]: FIXED[path] for path in copies}
        if cmd == 'fix':
            must(BLOBS['tests'])
            swap(E_EDITS)
            must(FIXED)
            for path, copy in copies.items():
                write(copy, read(path))
            must(saved)
        elif cmd == 'inject':
            must(FIXED)
            must(saved)
            faults = INJ[sys.argv[3]]
            swap(faults)
            must({**FIXED, faults[0][0]: INJECTED[sys.argv[3]]})
            print('APPLIED', sys.argv[3])
        elif cmd == 'restore':
            must(saved)
            for path, copy in copies.items():
                if read(path) != read(copy):
                    write(path, read(copy))
            must(FIXED)
            print('RESTORED')
        else:
            sys.exit('unknown command')


main()
```

## 6. Tests

**The means.** `ScriptedImapServer` (BUG-051) drives the real `K9MailTransport`, `ImapStore`, `ImapFolder` and `ImapConnection` over real sockets on the loopback address. It gets a pause step and two counters (S-1 to S-6; its seven new lines count in the coverage of `mail.transport`, section 7). A second backup comes from U-086's bench (`TurnBench`, `TurnRun`, `TurnBackup`, `arrive`, `bounded`), unchanged. No existing test file changes.

**"A transport that blocks its thread until its connection is closed"** (AC-1) is the real adapter: the scripted server takes the upload's text and then says nothing, so the run's thread sits in a socket read. Two tests, of the second pass after a refused login, use two transport doubles and not the real adapter, because the scripted server cannot refuse a login: they show the worker's part (E-20, E-21), not the library's. A third double, `CountingTestTransport`, hands every call on to the real adapter and only notes which thread closes it (A3).

**What the tests do not show** (A2; the reviewer's Shoulds 6 and 7). Every connection is unencrypted and not compressed. The limit is set to 1.5 s and to 4.5 s (A3; half a second and 3 s before); that the default is 300 s is read in `ANSWER_TIMEOUT` and found by the end step's search. No test has a blocked write, a handshake, a connect or a lookup in flight, a read under way in a TLS record, a full send buffer (3.4), or a go-ahead that is repeated. The grace is shown with a server that answers half a second after the cancel and with one that never answers; nothing is tried near its 2 s. **No test cancels a run early in a pass of the loop** (while it converts a message or opens its folder), which is where a second copy can still arise (3.7; A4).

**The class compiles on the code before the fix.** `close()` and `setAnswerTimeout(int)` do not exist there, so the tests call them by name, and `BlockedTestTransport`, `FailingTestTransport` and `CountingTestTransport` are also `AutoCloseable`, so that their `close()` is an override before and after. On the old code those calls do nothing, and the tests fail by what the app does. (The same idea as `TurnBench.mutex()`.) Compiled with Kotlin 2.4.21 against the class files of the last build in the working copy (the code of HEAD) and against the fixed ones.

| Test | Shows | Before the fix |
|------|-------|----------------|
| `cancelledWhileItWaitsForTheServer_endsCancelled_andTheNextBackupIsServed` | AC-1, AC-3, AC-4; the path of 3.3 for a server that never answers, by its three log lines; the bound of 5 s, which now holds the grace (about 2 s are expected) | **fails:** "end of the cancelled backup", was "still runs" (after 10 s) |
| `cancelledDuringAnUploadTheServerConfirmsInTime_theMessageCounts_andIsNotUploadedAgain` (A3) | the grace (ruling 213 (4)): the server confirms the upload half a second after the cancel; the run ends cancelled, "watermark D+0; 1 recorded; on the server [0]", no line of a cut call, the next backup uploads only the other SMS, and the closing thread has closed nothing ("0 by the closing thread") | **guard:** passes, because the code before the fix closes nothing. M-14, M-16 |
| `cancelledInTheSecondAttemptAfterARefusedLogin_theSecondTransportIsClosedToo` | E-20, E-21 | **fails:** "end of the backup that was cancelled in its second attempt", was "failure(auth_error_after_refresh)" (after 6 s) |
| `secondAttemptFailsWhileTheRunIsNotCancelled_keepsItsMapping_andItsTransportIsClosedOnTheRunsThread` (A3) | the eighth test of ruling 213 (2): a mail error in the second pass of a run nobody cancelled keeps "failure(auth_error_after_refresh)", so E-21's line returns normally once; and Rule 7's duty that the close at the end runs on the run's own thread, before the turn is given back ("closed 1 time(s), on the run's own thread, inside its turn") | **fails:** "closes of the second transport", was "closed 0 time(s)" |
| `afterABackup_noConnectionOfTheRunIsLeftOpen` | 3.9 (b) | **fails:** "connections of the run after its end", was "2 of 3 still open" |
| `afterARefusedBackup_noConnectionOfTheRunIsLeftOpen` | the same after a refusal (U-088) | **fails**, the same text |
| `closedTransport_makesNoNewConnection_andItsCallsFailAtOnce` | 3.2: nothing is opened after `close()`; a second `close()`. The count of the server's connections is taken half a second later (A3; plan review C-3) | **fails:** "checkSettings() after close()", was "returned normally" |
| `afterClose_everyLaterOperationFailsWithAMailException_alsoOnAFolderThatWasOpen` (A3) | Rule 7 (ruling 213 (1)): a folder is open and has taken an upload; after `close()` a first and a second upload and `checkSettings()` each fail with "MailException: The connection was closed by the app", and the server has stored the one message | **fails:** "the first upload after close()", was "returned normally" |
| `serverThatNeverEndsItsAnswer_theUploadFailsAtTheLimit_andTheNextBackupTakesTheSms` | AC-2, AC-3, AC-4: an untagged line every 100 ms for 8 s, limit 1.5 s | **fails:** "why the upload ended", was "[the connection ended first: …]" (after 8 s) |
| `answerThatComesInTime_isNotCutOff_thoughTheUploadTakesLongerThanTheLimit` | the clock starts anew with what the app sends: three waits of 3 s, limit 4.5 s | guard; M-12 |

**No test can hang.** A connection the client leaves alone is closed by the server after 30 s; `tearDown` closes the server before the bench's check, which releases a run that still waits; the trickle ends by itself; the double lets go after 6 s; `TurnRun.finish()`, `awaitEnd()` and `awaitThat` have 10 s, `bounded` 60 s, `LateSmsHarness.backup` 60 s. Each of these names itself in the failure. The bench's rule fails a test that has passed and left the turn taken.

**A slow machine** (A3; plan review S-2; depth check C-4). No assertion compares with "but was". The suite runs in four test processes at once (`app/build.gradle`, `maxParallelForks = 4`), so every room named here is measured against that load at I2 and I4, not against an idle machine. **AC-1's 5 s** are the only time asserted upwards: about 2 s are expected (the grace, then some milliseconds), so the room is close to 3 s. **The grace test** needs the server's reply, half a second after the cancel, to arrive before the grace of 2 s runs out: 1.5 s of room; a stall beyond that cuts the upload and fails the test at "what the backup left …". **The trickle test** passes as long as the client reaches its limit of 1.5 s before the server has trickled for 8 s. If the machine stalls at another command of that backup (the login, the `SELECT`), the limit can fall there: the backup then ends with the same result and the same reason, so the first two assertions hold, but the trickle script stays queued, the next backup's upload takes it, and the third assertion ("the next backup") fails: row D12. **Under M-12** the limit counts from the moment the connection's streams were set up, so that test passes there only while the upload's connection is younger than 1.5 s when its `APPEND` is answered (its login, the other connection's login and `STATUS`, two `NOOP`, the `SELECT`: some milliseconds; by JUnit's default order, computed from the method names, the test runs ninth of ten in its class, on warm code). If that does not hold, M-12's set gets a second test and row D4 fires. **The guard** has 1.5 s of room on either side: on the planned code each of its three reads begins at once and waits 3 s under a limit of 4.5 s; under M-12 its third read begins 6 s after the streams were set up and is refused. A stall of more than 1.5 s fails it: row D12. (With the depth check's figures, 5 s and 2 s, the guard passes under M-12: run in the probe.)

**Existing tests the change could turn red:** none expected. Searched: every implementation of `MailTransport` in the tests (six classes, the delegating objects, the Mockito mocks) keeps compiling, because the new operation has a default; none records it, so the counts of `closeFolders` and the lists of calls stand; no test verifies "no more interactions" with a transport; no test cancels a run and then lets a `MailException` reach the worker; `BackupWorkerLoopCancellationTest` calls `backupCursors` below the helper. A cancelled run of an existing test now starts one daemon thread that waits for the work's end, 2 s at most, and calls the double's default `close()`, which does nothing, only if the work has not ended by then. The whole suite (I2) shows it: row D2.

**Run time.** The new class takes about 25 s (the guard 9 s, the two cancelled runs that wait for the server 2 s each) on top of the suite's 2 min 10 s. The red run takes about 45 s for the class; an injection up to 35 s.

### Injections (one at a time, on the fixed files)

| Id | Fault | Must fail |
|----|-------|-----------|
| M-1 | `WC`: the handler acts when there is no cause | `cancelledWhileItWaits…` ("still runs"); `cancelledInTheSecondAttempt…` ("the fixture's own limit") |
| M-2 | `WC`: no close at the end of the work | the two `after…_noConnection…` ("2 of 3 still open"); `secondAttemptFails…` ("closed 0 time(s)") |
| M-3 | `BW`: no `rethrowIfCancelled` in `fetchAndBackupItems` | `cancelledWhileItWaits…`: end "retry" |
| M-4 | `BW`: none in `handleAuthError` | `cancelledInTheSecondAttempt…`: "failure(auth_error_after_refresh)" |
| M-5 | `BW`: the second transport is not registered | `cancelledInTheSecondAttempt…`: ended by "the fixture's own limit"; `secondAttemptFails…` ("closed 0 time(s)") |
| M-6 | `Adapter`: `close()` does nothing | `cancelledWhileItWaits…`, the two `after…_noConnection…`, `closedTransport…`, `afterClose_…` ("the first upload after close()", "returned normally") |
| M-7 | `Store`: the connections made so far are not aborted | `cancelledWhileItWaits…`, the two `after…_noConnection…`, `afterClose_…` ("returned normally": the folder's connection was made before the close) |
| M-8 | `Store`: the flag is not handed to a new connection | `closedTransport…` ("returned normally"), `afterClose_…` ("returned normally", over a new connection) |
| M-9 | `Conn`: `open()` does not ask the flag, neither at its head nor after `connect()` | `closedTransport…`, `afterClose_…` (both "returned normally") |
| M-10 | `Conn`: `abort()` sets the flag and closes nothing | `cancelledWhileItWaits…`, the two `after…_noConnection…`. (`afterClose_…` passes: the flag alone fails every `open()`) |
| M-11 | `Conn`: no read is refused | `serverThatNeverEnds…` ("the connection ended first") |
| M-12 | `Conn`: a write does not restart the clock | `answerThatComesInTime…` ("retry; watermark none; 0 recorded") |
| M-13 | `Store`: the limit is not handed to the connections | `serverThatNeverEnds…` |
| M-14 (A3) | `WC`: no grace: the closing thread closes at once | `cancelledDuringAnUpload…`: "what the backup left that was cancelled during its upload", "watermark none; 0 recorded" |
| M-15 (A3) | `Conn`: `open()` does not ask the flag at its head (the check after `connect()` stays) | `afterClose_…`: "the second upload after close()", "IllegalStateException"; `closedTransport…`: "connections the server has accepted since the close", "1 new" |
| M-16 (A3) | `WC`: the work's end is not told to the closing thread (the latch is not counted down) | `cancelledDuringAnUpload…`: "closes after a work that ended inside the grace", "1 by the closing thread" (after the grace's 2 s) |

M-7 to M-13 and M-15 were compiled into the library and run in the probes: each showed, at the library's level, exactly the effect its row needs (for `afterClose_…`: the section of Amendment A3). M-14 and M-16 are the model's cases "the server never answers" and "the server answers after 500 ms" with the line changed; they were compiled, not run.

**Run again, word for word from the earlier tools, with the earlier class beside the new one:**

| Id | From | Fault | Must fail |
|----|------|-------|-----------|
| R-86-6 | `u086.py`, M-6 | `Turn`: the turn is not given back after an exception. The injected file has U-086's own blob `ab5bc6de…` | `BackupsWaitTest`: `turnIsGivenBack_afterSuccess_…`, `turnIsGivenBack_afterACancelDuringAnUpload`, `cancelledInsideAnUpload_…`; new class: `cancelledWhileItWaits…` ("end of the next backup", "no result"), `cancelledDuringAnUpload…` ("end of the backup after the cancelled upload", "no result"), `cancelledInTheSecondAttempt…` ("the turn was still taken after the test") |
| R-86-13 | `u086.py`, M-13 | `BW`, `handleAuthError`, where E-20 stands: the turn is taken a second time | `BackupsWaitTest`: the two `refusedLogin_…`; new class: `cancelledInTheSecondAttempt…` ("fixture: the upload of the second transport was not reached"), `secondAttemptFails…` ("end of the backup whose second attempt failed", "no result") |
| R-51-5 | `bug051.py`, M-5 | `BW`: watermark and record written before the upload, the caller's duty of Rule 6 | `RefusedAppendTest`: its four tests with the worker; new class: `cancelledWhileItWaits…` ("watermark D+0; 1 recorded"), `afterARefusedBackup_…`, `serverThatNeverEnds…` |

U-086's other injections edit `doWork`, `BackupTurn`, `announceWait`, `backUpAtItsTurn` or the screen, none of which this change touches; its M-2 edits a line of `fetchAndBackupItems` that E-19 does not touch. None of BUG-051's nine injections stands in a method this change touches (seven in `Folder`, one in `Adapter.appendMessages`, one in `appendBatchAndUpdateWatermark`). R-51-5 is run all the same, because AC-3 rests on that duty. For the earlier classes the tool asks for the failing tests by name only: their texts are those plans'.

**Not detected, and stated:** the check after `connect()` alone (it matters only for a close that falls into a connect); the volatile on the socket field; the weakness of the set, and with it that **a connection the library drops without closing it is not closed by `close()`** once the garbage collector has cleared it (one such path exists: `checkSettings()` does not close its connection when its `autoconfigureFolders` throws something that is no I/O error; the platform closes such a socket when it is collected; A3, from all three gates); that the close after a cancel runs on a thread of its own; **that the close at the end runs on the run's own thread and inside the turn** (asserted by `secondAttemptFails…`; M-2 and M-5 prove that test's count, no injection moves the close to another thread or behind the turn); `skip` (no input reaches it; run in the probe on the class); the `try` around each close in `abortConnections()` (run in the probe with connections whose close throws); that `close()` does not throw (read).

## 7. Steps

### 7.0 This block opens every shell call (from the repository root)

```bash
unset MSYS_NO_PATHCONV
W=sdlc/artifacts/build/sprints/sprint-025/BUG-049; E=$W/evidence; TL=$E/tools; PL=$W/plan.md
T=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools      # read-only: sanitize.py, jacoco_pkgs.py
B45=sdlc/artifacts/build/sprints/sprint-025/BUG-045/evidence/tools/bug045.py      # read-only: the named lines of package activity
R=app/build/test-results/testDebugUnitTest; JX=app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml
CODE="app k9mail-vendored build.gradle settings.gradle gradle gradle.properties"
C4=sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md; C7=sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-007-mail-transport.md
BR=sdlc/artifacts/build/sprints/sprint-025/BUG-049-one-hung-network-call-stops-all-later-backups-until-the-process-ends.md
CR=sdlc/artifacts/build/change-records/CR-023-a-backup-run-closes-its-mail-connections-before-bug-049.md
CR2=$(command ls -1 sdlc/artifacts/build/change-records/CR-024-*.md 2>/dev/null | head -1)      # the second change record (A3); its file name is the orchestrator's
WORK="<the work folder the brief names>"; L=$WORK/logs              # raw logs, pristine copies; never named in a repository file
py() { python -B -I -X utf8 "$@"; }
bug() { py $TL/bug049.py "$@"; }
san() { rm -f "$2"; py $T/sanitize.py "$@"; echo "san-exit=$?"; }
ref() { if grep -nE 'HTTP[^ ]* (403|429)|status code (403|429)|Too Many Requests|Could not (GET|HEAD)|[Rr]ate.?limit' "$L/$1.log"; then echo "refusal=YES: row D7"; else echo "refusal=none"; fi; }
run() { local n=$1; shift; rm -rf app/build/test-results/testDebugUnitTest app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml
  ./gradlew --console=plain "$@" > "$L/$n.log" 2>&1; echo "exit=$?" >> "$L/$n.log"
  { grep -E '^BUILD |^exit=' "$L/$n.log"; ref "$n"; bug totals $R; } > "$L/$n-run.txt" 2>&1; }
# save <verdict's name> <run>: Gradle's time and exit, the refusal check, the totals for each class and the verdict, in one evidence file
save() { { cat "$L/$2-blobs.txt" 2>/dev/null; cat "$L/$2-run.txt"; bug judge "$1" $R "$L/$2.log"; echo "judge-exit=$?"; } > "$L/$2-all.txt" 2>&1
  san "$L/$2-all.txt" "$E/$2.txt"; grep -vE '^  com\.' "$E/$2.txt"; }
cov() { py $T/jacoco_pkgs.py $JX > "$E/$1-coverage.txt"; grep -E 'smssync\.(activity|mail|mail\.transport|preferences|service) ' "$E/$1-coverage.txt"
  py $B45 cover end $JX > "$E/$1-lines.txt" 2>&1; echo "cover-exit=$?" >> "$E/$1-lines.txt"; cat "$E/$1-lines.txt"
  bug cover $JX > "$E/$1-missed.txt" 2>&1; grep '^FILE' "$E/$1-missed.txt"; }
TEST=":app:testDebugUnitTest --rerun"
GATE=":app:assembleDebug $TEST :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport"
```

- One Gradle run at a time, in the foreground, tool timeout 600000 ms, never with `MSYS_NO_PATHCONV` set. If the harness moves it to the background, wait for the notice. **Never `--refresh-dependencies` or `--write-verification-metadata`.** A repository's refusal ends the session.
- **Every run that is to execute tests says `:app:testDebugUnitTest --rerun`** (`TEST`): after a build the test task is otherwise up to date and runs nothing.
- **Never the programs `diff` or `cmp`**; `git diff` and `git diff --no-index` are fine. No `unzip`/`zipinfo` (Python `zipfile`); `javap` only by a JDK's full path; `command ls -1`; Python writes CRLF in text mode (the tool writes bytes); Python always with `-B`. A planned `rm -rf` names its path, as in `run`.
- No commit, `git stash`, `reset`, `checkout` or `restore`. No process is stopped that this session did not start. No user-profile path, user name, host name or e-mail address in a repository file.
- The framework's hooks change the bug record's front matter, its row in `sprint-plan.md` and `sdlc/.skill-context.json`. Not the developer's; never edited back, never staged.
- **Every figure the log states stands in an evidence file.** What does not is left out of the log.
- **Never a stop between `inject` and `restore`:** both stand in one call.
- **The whole suite runs on the complete change before any injection** (I2).

### Session 1 (runs 1 to 16)

### I0 — Start (run 1)

```bash
mkdir -p "$L" $TL
py -c "
import re, sys
t = open(sys.argv[1], encoding='utf-8', newline='').read().replace('\r\n', '\n')
b = re.search(r'^#### T-1 .*?^\x60{3}python\n(.*?)^\x60{3}$', t, re.S | re.M).group(1)
open(sys.argv[2], 'wb').write(b.encode()); print('written')
" $PL $TL/bug049.py
{ git rev-parse HEAD; git status --porcelain --untracked-files=all -- $CODE; echo "porcelain-end"
git merge-base --is-ancestor 8e441332 HEAD; echo "ancestor-exit=$?"; git diff --name-only 8e441332 HEAD -- $CODE; echo "changed-since-end"
grep -m1 '^status:' "$CR"; echo "CR-024: $(grep -m1 '^status:' "$CR2")"; echo "close() in the port's contract: $(grep -c -- '- close(): void' $C7)"; echo "Rule 7 there: $(grep -c '^7\. \*\*' $C7)"
echo "the old limit of Rule 9: $(grep -c 'Accepted limit: while a call of such a run is blocked, later backups wait' $C4)"; echo "CNTR-007 in the record's front matter: $(awk '/^---$/{n++; next} n==1' $BR | grep -c 'CNTR-MODERNIZATION-007')"
yn() { if grep -qF -- "$2" "$3"; then echo "$1: yes"; else echo "$1: no"; fi; }
yn "CNTR-004 at v7" 'Current version:** v7' $C4; yn "the tenth limit of Rule 9" '(10) A stop by the system does not reach' $C4; yn "Rule 9, a transport that was used" 'on which the run has called an operation' $C4
yn "CNTR-007 at v4" 'Current version:** v4' $C7; yn "the eighth known gap of Rule 7" 'Known gap 8:' $C7; yn "Rule 7, has used" 'MUST close each transport it has used for a backup' $C7
yn "Rule 7, the grace" 'a grace of 2 s' $C7; yn "Rule 9, the grace" 'a grace of 2 s' $C4; yn "known gap 1, the full send buffer" 'send buffer is full' $C7; yn "limit (1), the full send buffer" 'send buffer is full' $C4
git hash-object --no-filters $TL/bug049.py; bug state start; echo "state-exit=$?"
for s in U-085 U-086 BUG-051; do echo "$s $(grep -m1 '^status:' sdlc/artifacts/build/sprints/sprint-025/$s-*.md)"; done
git grep -h "@Test" HEAD -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"; ./gradlew --status; } > "$L/I0-start.log" 2>&1; san "$L/I0-start.log" $E/I0-start.txt; cat $E/I0-start.txt
run I0 $GATE; san "$L/I0-run.txt" "$E/I0-gate.txt"; grep -vE '^  com\.' "$E/I0-gate.txt"; cov I0
```

Expected: `written`; HEAD, noted as `START`; nothing before `porcelain-end`; `ancestor-exit=0` and nothing before `changed-since-end`; `status: implemented`; `CR-024: status: implemented`; `close()` `1`, Rule 7 `1`, the old limit `0`, the front matter `1`, and ten times `yes` (another number in one of the four, a `no`, or no CR-024: C2, row D1); the tool's blob `0c75d813132f131f8504f5d7687524193af5ea0c`; ten lines `ok`, `state-exit=0`; three times `status: done`; `1106`; no daemon `BUSY`. Gate: `BUILD SUCCESSFUL`, `exit=0`, `refusal=none`, `files=112 tests=1106 failures=0 errors=0 skipped=2`. Coverage: `activity` 390 to 420 of 1023 with `RESULT cover end OK`; `mail` 600 of 746; `mail.transport` 314 of 357; `preferences` 490 (or 485) of 583; `service` 1514 of 1679. The `FILE` lines (A3; plan review B-1; the gate leaves out classes whose name holds "Test", so the two `BackupWorker$TestableBackupWorkerFactory…` classes do not count): `BackupWorker.kt lines=197 missed=10`, `WorkerCancellation.kt lines=9 missed=2`, `K9MailTransport.java lines=245 missed=43`, `MailTransport.java lines=0 missed=0` (the report has the file, without a line), `ScriptedImapServer.kt lines=70 missed=0`. They are those of the last gate's report, which the plan review read. **Begin the implementation log now.**

### I1 — Red (run 2)

```bash
{ bug tests $PL; echo "tests-exit=$?"; } > "$L/I1-red-blobs.txt" 2>&1
grep -q "^tests-exit=0" "$L/I1-red-blobs.txt" && run I1-red $TEST $(bug classes RED); save RED I1-red
```

Expected: twenty lines `ok`, `tests-exit=0`; `exit=1`; 10 cases, eight failed with the texts of section 6 and the two guards passed; `RESULT run=RED cases=10 expected-failures=8 matches`; `judge-exit=0`. The production code is untouched: only `Server` is changed and the new class added.

### I2 — The fix, and the whole suite before any injection (run 3)

```bash
{ bug fix "$WORK"; echo "fix-exit=$?"; git diff --numstat -- $CODE; } > "$L/I2-suite-blobs.txt" 2>&1
grep -q "^fix-exit=0" "$L/I2-suite-blobs.txt" && run I2-suite $TEST :app:jacocoTestReport; save FIXED I2-suite; cov I2
{ bug newmissed $E/I0-missed.txt $E/I2-missed.txt; echo "newmissed-exit=$?"; } > "$E/I2-newmissed.txt" 2>&1; cat $E/I2-newmissed.txt
```

Expected: only `ok`; `fix-exit=0`; the eight numstat pairs of section 4 and no other line (Git's notes about line ends are no finding); `exit=0`; **`files=113 tests=1116 failures=0 errors=0 skipped=2`**; `RESULT run=FIXED cases=10 expected-failures=0 matches`; the coverage totals of I4 already now (another total: row D9, here and not at the last run); the `FILE` lines `BackupWorker.kt lines=200`, `WorkerCancellation.kt lines=24`, `K9MailTransport.java lines=247`, `MailTransport.java lines=1`, `ScriptedImapServer.kt lines=77` (another `lines=`: row D15; the `missed=` behind them are expected at 7, 2, 43, 0 and 0, derived by reading: another one is judged by `newmissed` and by row D9, not by itself); **`RESULT newmissed none`, `newmissed-exit=0`** (A3; plan review S-1: a new line that no test runs to a normal return shows here, at run 3).

### I3 — Injections M-1 to M-13 (runs 4 to 16), each in one call of its own

```bash
I=M-1; bug inject "$WORK" $I > "$L/$I-blobs.txt" 2>&1; if grep -qx "APPLIED $I" "$L/$I-blobs.txt"; then run $I $TEST $(bug classes $I); fi
{ bug restore "$WORK"; echo "restore-exit=$?"; } >> "$L/$I-blobs.txt" 2>&1; save $I $I
```

Expected each time: only `ok`, `APPLIED M-n`, `RESTORED`, `restore-exit=0`; `exit=1`; `RESULT run=M-n cases=10 expected-failures=… matches` (the numbers of section 6: 2, 3, 1, 1, 2, 5, 4, 2, 2, 3, 1, 1, 1); `judge-exit=0`. After an interrupted call the first command is `bug restore "$WORK"`.

**End of session 1.** The log holds: `START`; the blobs; the totals of I0 to I2; the coverage of I0 and I2; one line for each injection; rows that fired. `./gradlew --status` shows no daemon `BUSY`. If the session has to end earlier: after I1, after I2 or between two injections, never elsewhere.

### Session 2 (runs 17 to 23)

### I3, continued — Check, then M-14 to M-16 (runs 17 to 19) and the three runs again (runs 20 to 22)

```bash
{ git rev-parse HEAD; git status --porcelain --untracked-files=all -- $CODE; git hash-object --no-filters $TL/bug049.py; bug state fixed; echo "state-exit=$?"
for i in $(seq 1 13); do echo "M-$i $(grep -h '^RESULT' $E/M-$i.txt)"; done; ./gradlew --status; } > "$L/I3-check.log" 2>&1; san "$L/I3-check.log" $E/I3-check.txt; cat $E/I3-check.txt
```

Expected: `START` (another HEAD is right only if the brief names it); eight ` M` and one `??` under `app` and `k9mail-vendored`, nothing else; the tool's blob; only `ok`, `state-exit=0`; thirteen `matches`; no daemon `BUSY`. Then the call of I3 for `M-14`, `M-15` and `M-16`, one by one (A3): `cases=10`; `expected-failures=1`, `2` and `1`. Then for `R-86-6`, `R-86-13` and `R-51-5`: `cases=40`, `40` and `25`; `expected-failures=6`, `4` and `7`. R-86-6 and R-86-13 take longer: the bench waits for its limits.

### I4 — End (run 23)

```bash
bug state fixed > "$L/I4-gate-blobs.txt" 2>&1; run I4-gate $GATE; save FIXED I4-gate; cov I4
{ bug newmissed $E/I0-missed.txt $E/I4-missed.txt; echo "newmissed-exit=$?"; } > "$E/I4-newmissed.txt" 2>&1; cat $E/I4-newmissed.txt
# the change record's close-out: its code searches, here on the end state
{ q() { echo "--- $1"; git grep -nF -- "$1" -- $2; echo "lines=$(git grep -hF -- "$1" -- $2 | wc -l)"; }
q 'closingTransport(' app/src/main; q 'rethrowIfCancelled(' app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt; q 'store.abortConnections()' app/src/main
q 'default void close()' app/src/main; q 'ANSWER_TIMEOUT = 300000' k9mail-vendored; q 'failIfAborted();' k9mail-vendored; q 'connection.abort();' k9mail-vendored; q 'BUG-049' k9mail-vendored/NOTICE
echo "--- not touched"; git diff --numstat -- app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java app/src/main/java/com/zegoggles/smssync/service/BackupTurn.kt k9mail-vendored/src/main/java/com/fsck/k9/mail/store/RemoteStore.java; echo "not-touched-end"
echo "--- the adapter"; git diff --numstat -- app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java
echo "--- the thread of the close"; q '"transport-close"' app/src/main
echo "--- amendment A3"; q 'CANCEL_GRACE_MS = 2_000L' app/src/main; q 'workEnded.await(CANCEL_GRACE_MS' app/src/main; q 'public long skip(long count)' k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapConnection.java; q 'catch (RuntimeException e)' k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapStore.java; } > "$L/I4-cr.log" 2>&1; san "$L/I4-cr.log" $E/I4-cr.txt; cat $E/I4-cr.txt
mkdir -p "$WORK/apk"; cp app/build/outputs/apk/debug/*.apk "$WORK/apk/end-app-debug.apk"
{ sha256sum < "$WORK/apk/end-app-debug.apk"; bug state fixed; git status --porcelain --untracked-files=all -- $CODE; git diff --numstat -- $CODE
git grep --untracked -h "@Test" -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"; } > "$L/I4-final.log" 2>&1; san "$L/I4-final.log" $E/I4-final.txt; cat $E/I4-final.txt
```

Expected: `exit=0`, `refusal=none`, `files=113 tests=1116 failures=0 errors=0 skipped=2`, `RESULT run=FIXED … matches`; the `FILE` lines of I2; `RESULT newmissed none`, `newmissed-exit=0`. **`I4-cr.txt`:** `lines=3` (the helper and its two uses), `3` (`doWork`, `fetchAndBackupItems`, `handleAuthError`), `1`, `1`, `1`, `2` (A3: at the head of `open()` and after `connect()`), `2`, `1`; nothing between `--- not touched` and `not-touched-end` (`RestoreWorker.kt`, `ImapFolder.java`, `BackupTurn.kt` and, for CR-023's close-out, `RemoteStore.java`); under `--- the adapter` the pair `9 0`; under `--- the thread of the close` one line, in `WorkerCancellation.kt`, and `lines=1` (A2). Under `--- amendment A3` four searches with `lines=1` each: the grace's figure and its wait in `WorkerCancellation.kt`, `skip` in `ImapConnection.java`, the `try` in `ImapStore.java`. The first nine are all the searches of CR-023's close-out table: its eight, "not touched", the adapter, and the one for `"transport-close"`, the table's ninth since the record's fourth round (A3; plan review O-1). None of their counts moves with Amendment A3; CR-024 corrects the table's words and adds the four new ones (section 11). `I4-final.txt`: the hash; only `ok`; eight ` M` and one `??`, nothing else; the eight numstat pairs; `1116`. The checks read the working tree; after the commit the orchestrator repeats the searches with `<end>`.

**Coverage, counted with JaCoCo's own analyser (0.8.16) on the classes compiled from this plan's text:**

| Package | I0 | End | From |
|---------|----|----|------|
| `service` | 1514 of 1679 | **1535 of 1697** | `WorkerCancellation.kt` 9 → 24 lines, `BackupWorker.kt` 197 → 200 (with the gate's class filter; 224 → 227 without it, which this plan counted before A3). Every new line is run by the new tests to a normal return, and the eighth test also runs the three lines of `handleAuthError`'s catch that are missed today: 165 missed become 162 |
| `mail.transport` | 314 of 357 | **324 of 367** | `ScriptedImapServer.kt` 70 → 77, `K9MailTransport.java` 245 → 247, `MailTransport.java` 0 → 1 |
| `mail` | 600 of 746 | the same | no change |
| `preferences` | 490 (or 485) of 583 | as at I0 | no change |
| `activity` | 390 to 420 of 1023 | 390 to 420, `cover end OK` | BUG-045's thirty named lines depend on timing |

**How a difference is judged.** The totals (1697, 367) are fixed by the compiler: another total is row D9. The covered counts are derived by reading, not counted, and are judged by what is missed: `service` and `mail.transport` must miss no more lines than at I0 (165 and 43; 162 and 43 are expected), and `newmissed` must print `none`, at I2 and at I4: it compares, by their text, the missed lines of the five changed files at I0 and afterwards, so a new line that no test ran to a normal return is named. JaCoCo reports a line as missed when each of its executions ends in an exception from its call; that is why E-21's line needed a run that is not cancelled (plan review B-2). A covered count above the prediction is no stop. No floor and no build file changes.

## 8. The Implementation Log, the Scan, the Files

**The log** (`$W/implementation-log.md`) says: `START`, blobs, totals, coverage with the `FILE` lines, the hash of the saved APK, the table of the 23 Gradle runs with their times and verdicts, rows that fired; every test with its label (fails first, guard) and what became of it; then, in three lists:

- **Shown by a probe that was seen failing:** AC-1 and AC-4 for a run that waits in a read (the red run; M-1, M-6, M-7, M-10); that such a run ends as a cancellation and writes the three lines of 3.3 (M-3); the second transport (M-4, M-5); that a closed transport opens nothing (M-8, M-9, M-15); **that every later operation after a close fails with a `MailException`, also a second upload to a folder that was open** (the red run; M-6 to M-9, M-15); the end of a run, also a refused one (the red run; M-2, M-6, M-7, M-10); **that the close at the end comes at all for a second transport** (the red run; M-2, M-5); **the grace: a cancel does not cut an upload the server confirms in time, and the closing thread then closes nothing** (M-14, M-16); AC-2 for a server that never ends its answer (the red run; M-11, M-13); that the upload's time does not count (M-12); AC-3's "nothing counted" for both ways an upload is interrupted (R-51-5); that the turn's `finally` carries the new way out (R-86-6).
- **Rests on a guard that no injection makes fail:** none planned. If a planned failure did not come, it stands here with its row. **Asserted, with no injection that proves the words:** that the close at the end runs on the run's own thread and inside the turn (`secondAttemptFails…`; M-2 and M-5 prove the count only).
- **Only read, or run only in the planner's models or in the gates' probes:** a run that waits in a write, in a TLS handshake or in the middle of a TLS record (the planner's TLS probe; the depth check's runs through the library; desktop TLS only), in a connect or in a host-name lookup (read) (3.4); **a read behind a full send buffer at a cancel** (the depth check's probe and, for A4, the planner's sixth probe, on desktop TLS: the read ends by its time-out; with the engine kind of socket the run then ends, with the JDK's TLS it stays in its own close; 3.4); **the same full send buffer without a cancel** (A4; the planner's sixth probe on both desktop TLS implementations: the run's thread stays in the library's own close and a later close by the app does not end it; 3.6; not on Android, and by no test); the known gaps of the limit (the planner's probes, 3.5), **the XOAUTH2 login's repeated continuation among them (read)**; a compressed connection, and a connection encrypted after STARTTLS (read); what a restore does at the limit (3.8), and all of it with a server that has stopped answering (read); everything about Android's sockets and its TLS, **also which kind of socket each Android version makes (the depth check, from the platform's class files and sources; the kind of Android 7 to 10 ran nowhere)**; that WorkManager cancels the job on its serial executor and ignores the system's stop in the foreground (2.3, class files); that the close after a cancel runs on a thread of its own; the two races of 3.2 (argued; **forced by the depth check in 30,000 runs through the library, on an unencrypted connection and on both desktop TLS implementations, without a connection left open, a hang or an unexpected exception class**); that the record's lock is not held (2.4); the close after the `OK` (3.7); the answer limit in a restore; the limit's default of 300 s (the tests use 1.5 s and 4.5 s); the retry after a timeout at attempts 1 to 4; the check after `connect()`; **`skip` (the probe, on the class); the `try` around each close (the probe); that `close()` does not throw (read); the grace near its 2 s (the model: a server that would answer after 2.5 s is cut at 2.0 s); a login by `AUTHENTICATE PLAIN`, which the owner's server offers (the tests' server and the probes log in with `LOGIN`; the reads go through the same two methods: read)**; **a cancel that falls early in a pass of the loop, during the conversion or the opening of the folder, and a large message on a slow link: when a cancel still leaves a second copy (A4; ruling 215 (2): reasoned from the code, run by nobody); how long a pass lasts on a phone (the device step records it)**; Skip.

**In these words, in the log and in the QA record** (A4; rulings 208 to 215): "AC-1: met for a run whose thread waits in a read or in a TLS handshake, or in a write on an unencrypted connection: the turn is free within 5 s of the cancel. The close comes after a grace of 2 s in which the run's work may end by itself, so a cancel does not cut an upload that the server confirms in that time. Shown by tests for a read on an unencrypted loopback connection. Seen in the planner's probe, outside the app: a read and a handshake ended within milliseconds on a connection encrypted from the start (not on one encrypted after STARTTLS), with the desktop Java runtime's TLS and one of the two kinds of socket of Conscrypt's desktop build (the engine kind, which Android 13 to 17 make by default; the kind of Android 7 to 10 was not run). Nothing was run on Android. Not within the 5 s: a connect in flight (its 30 s), a host-name lookup (the resolver's time, then the connect), the adapter's pause after it created a folder (8 s), a close that waits. Not met for a write that is blocked on an encrypted connection: the close does not end it, and the turn stays taken until the write ends by itself or the process ends. Not met within the 5 s for a read on an encrypted connection whose send buffer is full: the close does not end it, and it ends by its own limit of 120 s. What follows depends on the kind of TLS socket: with the engine kind, as far as it was run, the run then ends as a cancellation and the turn is free, and the thread that closes stays with its socket until the operating system gives the connection up; with a TLS whose second close waits behind the first, the run stays in its own close and the turn stays taken; for the kind over the file descriptor (Android 7 to 10) it is not known (seen in probes on desktop TLS, the depth check's and the planner's; not on Android) (Rule 9, limits (1) to (5); rulings 210, 213 and 215)." And: "AC-2: met where each read of the answer returns: no read begins later than 300 s after the app's last byte. That is so always on a connection that is neither encrypted nor compressed, where a call waits for the server 420 s at most; on an encrypted or a compressed connection as long as the records arrive whole, whoever delays them. Not met whatever the server sends, nor whatever somebody on the network path does who only delays genuine bytes: a write the server does not take, a read under way on an encrypted or a compressed connection (the TLS handshake included) and a go-ahead that the server repeats have no limit (CNTR-MODERNIZATION-007, Rule 7, known gaps 6 to 8). The tests set the limit to 1.5 s and 4.5 s on unencrypted connections; the default of 300 s is read." Neither criterion's box is reported as fully met. And: "Device: not run for the defect: it needs a server that misbehaves on purpose. A regression check only."

**And for AC-3** (A4; rulings 213 (4) and 215 (2)): "Nothing counts as backed up that the server has not confirmed. A message can be uploaded a second time, as Rule 6 accepts: after a time limit, and after a cancel. At a cancel the worker closes after a grace of 2 s, counted from the cancel; a second copy can arise when the rest of the loop's pass in flight (the conversion of the message, the opening of its folder, the upload and its confirmation) lasts longer than that and the close then falls between the upload's last byte and the return of its call. That needs no slow server: the first message of a run, or a large message on a slow uplink, can do it. Before this fix a cancel could not leave a second copy. Shown by a test: a cancel during an upload that the server confirms half a second later records the message once, and the next backup does not upload it again. Not shown by any run: a cancel early in a pass, or near the 2 s."

**The gates' runs** (A3; depth check C-7). The log may cite, as probes on desktop that are no tests of the app, what `expert-depth-check.md` records: a read and a connection being opened ended through the library on both TLS implementations; the trickle cut on TLS; the races forced in 30,000 runs; the closing alert that cannot be written.

**AC-5:** "by the change record named in the brief; its close-out edits are the orchestrator's; `I4-cr.txt` holds the searches".

Last:

```bash
grep -rnE '[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+\.[A-Za-z]{2,}|Users[/\\]|AppData' $W/implementation-log.md $E --exclude-dir=tools; echo "scan-exit=$?"     # 1 = nothing found
grep -rnE 'scan|START' $W/implementation-log.md $E --exclude-dir=tools | grep -c "implementation-log.md"     # above 0: the scan's form reads the log
grep -rc '^RESULT' $E --exclude-dir=tools | grep -vc ':0$'     # above 0: the scan's form reads the evidence too (A3; plan review C-1)
command ls -1 $TL     # bug049.py only
```

**Files for the orchestrator's commit:** the eight files of section 4; `HungConnectionTest.kt`; `$W/implementation-log.md`; `$TL/bug049.py`; `$E/I0-{start,gate,coverage,lines,missed}.txt`, `I1-red.txt`, `I2-{suite,coverage,lines,missed,newmissed}.txt`, `M-1.txt` to `M-16.txt`, `I3-check.txt`, `R-86-6.txt`, `R-86-13.txt`, `R-51-5.txt`, `I4-{gate,coverage,lines,missed,newmissed,cr,final}.txt`.

## 9. Decision Table (every row is binding; no row is a repair)

| Row | Observation | What the developer does |
|-----|-------------|-------------------------|
| D1 | At I0 or at the check of session 2: another HEAD than expected, another blob (the tool's included), another count, a change under `CODE` since `8e441332`, a change record not `implemented` or CR-024 not found, one of the four contract searches with another number or one of the ten with `no`, a story of C4 not `done`, a daemon `BUSY`, or a sign that another work item is being built | Stop and report |
| D2 | A gate or the suite fails (a compiler or lint message included), or another total of tests | Except in D5: stop and report. A failing **existing** test is a stop, never an edit |
| D3 | The red run does not match: a test that must fail passes, the guard fails, another text | Except in D5: **stop and report** the case and its text. Nothing is adjusted: no test, no wait, no limit, no code |
| D4 | An injection or a run-again does not match | It is restored already (check with `bug state fixed`). Stop and report; no repeat |
| D5 | The only extra failures are class-level ones with no test case run and "Couldn't create lock file … `.robolectric-download-lock`" | Not conclusive: infrastructure. The same step **once** more, its files named with `-r2`. A second occurrence is a stop |
| D6 | The tool prints `BAD`, or `tests`, `fix` or `restore` fails | Stop and report. Nothing else runs; never by Git |
| D7 | `refusal=YES`, or a dependency's verification fails | The session ends at once |
| D8 | A log without `exit=`, a run that reaches the 600000 ms, or the shell or a tool ends without a visible reason | With a fault injected first `bug restore "$WORK"`, once `./gradlew --status` shows no `BUSY` daemon. Then stop, no second try, report |
| D9 | Coverage: another **total** than 1697 for `service` or 367 for `mail.transport` (after I2 and at I4), another total for `mail` or `preferences`; `service` or `mail.transport` missing more lines than at I0 (165 and 43 there); `newmissed` not `none`, at I2 or at I4; `cover end NOT OK` | Stop and report. **No stop:** `activity` inside the thirty named lines; a covered count above the prediction |
| D10 | `sanitize.py` refuses, or the scan finds a line | Leave the file out, stop and report the line numbers |
| D11 | In a run that must pass: a failure text "the turn was still taken", "fixture:", "has not ended within", "still runs", "no result" or `TimeoutCancellationException`; or the new class takes more than 60 s | Stop and report the text and the times; no repeat |
| D12 | A test passes in one run and fails in another on the same code | Stop and report: a finding, also if a repeat would pass. For `answerThatComesInTime_…` the report names the times of the run |
| D13 | The brief names no work folder | Ask; start nothing |
| D14 | A failure text "Cannot connect to host", "Unable to connect" where section 6 does not expect it, "Address already in use" or another socket error at the first command; or every test of the new class takes 30 s | The loopback connection is blocked or does not answer as read (endpoint security?). Stop, no second try, report the text and the times |
| D15 | **Any other difference from an "Expected" paragraph:** another numstat pair, another `lines=` in `I4-cr.txt`, a line between `--- not touched` and its end, another `lines=` in a `FILE` line at I0, I2 or I4, another `lines=` under `--- amendment A3` | Stop and report |

## 10. Device: a Regression Check Only (the orchestrator's, after the reviews)

**What cannot be shown there, and why.** The defect needs a mail server, or a network path, that takes a connection and then stops answering or trickles. Nothing inside the allowance makes one: the owner's account must not be disturbed and no system setting is changed. "Stop" during the upload of one SMS cannot be hit on purpose: one SMS is uploaded in about a second. With thirty SMS in a row it can (step 5; A3, ruling 213 (5)). A restore is not changed. All of this is "not run", with these reasons.

**Worth a short check:** that an ordinary backup still works, because every command now passes the two new streams, every connection is entered into the store's set, and every run closes its transport at its end. The owner's connection is encrypted, so this is also the first time the new streams and the close at the end run over TLS on Android: a backup that ends in "Done" shows that the handshake, the commands and that close work there. It shows nothing about a blocked call. Only `Pixel_9_Pro`, never `Pixel_10_Pro`. No system setting, no permission taken away, no uninstall, no clearing of app data, nothing written into the app's data from outside. The shell block, `ui`, `tap`, `mark`, `log` and `n` are those of `U-083/plan.md`, section 9a; `OW` is a new empty folder outside the repository.

1. `MSYS_NO_PATHCONV=1 "$ADB" -s $SER shell df /data` shows at least 1 GB available, else "not run: storage".
2. Copy the saved APK to `OW`, compare its hash with the log's; `install -r`, then `shell sync` and `shell sleep 10`: `Success`.
3. Steps 2 and 3 of `BUG-045/plan.md`, section 7, with the text "BUG-049 test 1", and judge by its table. **Observed** means: "Done", "Successfully backed up 1 item.", one log line `backedUp=1`, and **no** line that holds `MailException`, `No end of the server's answer`, `closing the mail transport failed` or `exception while the run was being cancelled`.
4. The same once more with "BUG-049 test 2": a second backup right after the first shows that the first has given the turn back and that its closed connections do not disturb the next login. Observed as in step 3.
5. **A manual backup that is stopped during its upload** (A3; ruling 213 (5); the depth check's step; the orchestrator's; A4: it also records how long a pass lasts, ruling 215 (2)). About ten minutes, and thirty more test SMS in the owner's label. It is the only step that shows the cure's base on Android.
   1. **The capture must hold the app's tag at verbose level,** with milliseconds: `"$ADB" -s $SER logcat -v threadtime -s 'SMSBackup+:V'` from before the first tap to after the second backup. The two lines that begin a pass are written at verbose level and the two that end it at debug level; a capture at info level shows neither.
   2. Send thirty SMS in a row with the check's own command (`emu sms send`), texts "BUG-049 cancel 1" to "BUG-049 cancel 30"; then `tap "Backup"` at once.
   3. When the screen's count has reached 3, `tap "Stop"`, and `mark` the time of the tap.
   4. Read the capture from the mark on, for these fixed texts:
      - `BackupWorker: run cancelled`: **one line, within 5 s of the tap.**
      - `BackupWorker.fetchAndBackupItems: exception while the run was being cancelled; the run ends cancelled`: **none is expected,** because the rest of the pass in flight is expected to end within the grace, so that nothing is cut. If there is one, it is no earlier than 2 s and no later than 5 s after the tap, and the class and the text of its exception go into the record.
      - `closing the mail transport failed`, `MailException — retrying`, `FATAL EXCEPTION`: none.
   5. `tap "Backup"` again. It ends in "Done", with the SMS that were left. A line `BackupWorker: waiting for another backup to finish (type=MANUAL)` may appear; the backup then starts within a few seconds.
   6. **How long a pass lasts** (A4). In the capture each uploaded message has these lines, in this order:

      | Line | Level | Written |
      |------|-------|---------|
      | `BackupWorker: backing up: …` | verbose | at the head of a pass, right after the loop's check for a cancellation |
      | `BackupWorker: sending 1 SMS message(s) to server.` | verbose | when the message is converted; the opening of the folder and the upload follow |
      | `BackupWorker: watermark advanced for SMS to …`, or `BackupWorker: append confirmed for SMS dated …, watermark stays at …` | debug | when the upload is confirmed and recorded |

      Record, in milliseconds, from the first line to the third (the pass) and from the second to the third (the folder, the upload and its confirmation): **for the first message of each of the two backups by itself** (its pass opens the folder: two logins and a `SELECT`), **and for the later messages** the smallest, the middle and the largest value. Record also, for the cancelled run, how long after the tap its last third line came. These figures say how much of the grace of 2 s a pass uses on the owner's phone and server; nothing in the contracts was measured.
   7. Compare the label's count with the SMS sent: the thirty of this step and those of steps 3 and 4.

   | Outcome | Means |
   |---------|-------|
   | **Observed** | one line `run cancelled` within 5 s of the tap; no line of a cut call; the second backup ends in "Done"; the count equals the SMS sent; the pass times are recorded. It shows that the helper works under the real WorkManager, that the turn is given back and the next backup is served, and that this cancel left each message once on the owner's server |
   | **Observed, with a cut** | the same, and one line of a cut call between 2 s and 5 s after the tap: the rest of the pass in flight lasted longer than the grace (the pass times say which part), and the close ended a read of an encrypted connection on Android, which nobody has seen before. **A second copy can then arise; it need not.** In the count it looks like this: the label holds one message more than were sent, and one of the thirty texts is there twice, the one whose upload was in flight at the tap. An equal count after a cut means that the server had not stored the message, or that it keeps one copy of one Message-ID; which of the two is not known. Either is recorded with the API level; it is no finding |
   | **Not conclusive** | the first backup ended in "Done" before the tap took effect, or the count never showed 3: repeat from 2, at most twice more, with thirty more SMS each time; then "not conclusive". A capture without the verbose lines: the pass times are "not recorded", the rest stands |
   | **A finding** | no line `run cancelled` within 5 s; a line of a cut call earlier than 2 s after the tap; the second backup does not end in "Done", or waits for longer than half a minute; a count below the SMS sent, or more than one above; a line `closing the mail transport failed`; a crash; **a later message's pass of more than 2 s** (the grace would then cut uploads as a rule: a reason to look at the second-copy record's options, section 12) |

   **What it cannot show:** a blocked write, a trickle, the answer limit, a full send buffer with or without a cancel, a cancel early in a pass on purpose. And if nothing is cut, it shows the grace on Android but not that a close ends a read there: that stays "not run".
6. Delete the raw captures; `sync` and `sleep 10` before any shutdown. Record: `$E/device-check.txt` through `sanitize.py`: date, device, SDK level, APK hash, label counts, fixed log lines, the outcome of each step, and for step 5 the times and, if there is one, the exception's class and text. View dumps and pictures show the account's address and never go in.

A line `No end of the server's answer` with the owner's provider would be a **finding of value:** an answer that really took more than five minutes, and a reason to look at the figure (SC-3).

## 11. Contracts and Approved Texts; For the Change Record

**The contract gate.** The item crosses the mail port (CNTR-MODERNIZATION-007, approved, v3) with a new operation, and changes what CNTR-MODERNIZATION-004 (approved, v6) says of a blocked run and of a typed exception in a cancelled run. Both are approved; neither has the new text yet. The orchestrator has the change record written and approved before the plan gates run, as CR-021 was for BUG-051 and CR-022 for U-085. Start condition C2 checks it; the build does not start without it. The bug record's front matter lists CNTR-MODERNIZATION-004 only: the record adds CNTR-MODERNIZATION-007. CNTR-MODERNIZATION-006 (approved): no state changes. No requirement of `type: standard` exists (searched).

**Searched:** the requirements, the designs and the contracts for every sentence on a blocked call, a cancelled run's exceptions, the pooled connections, the read limit and the port's operations (`git grep` for "blocked", "until its call returns", "until it has returned", "keeps its mapping", "counts as busy", "time limit on writes", "pooled", "120 s", "closeFolders"), and `README.md`. Scope verified by search. REQ-MODERNIZATION-020 and the README say nothing of it.

**Since Amendment A4.** **CR-024 is implemented** (commit `1286951b`: 43 edits in six documents; versions 7 and 4 corrected in place; CR-023's close-out table amended). **The contracts' texts govern.** They say what Amendment A3 builds, in three points more exactly than A3 said it; A4 takes these over: what a second copy after a cancel needs (ruling 215 (2)); what follows a read's time-out behind a full send buffer, by the kind of TLS socket; and the same state without a cancel. One planned comment changes with them (E-17). Start condition C2's searches answer on the documents of that commit (section 13).

**Since Amendment A3.** CR-023 is implemented in its first part (commit `05c80659`): the two contracts are at v7 and v4, each with its note of open code, and six close-out edits wait for the close of BUG-049. Amendment A3 changes the planned code, so some of the approved words are no longer true of it. **"For the change record CR-024" below lists them;** ruling 213 (7) has that record applied before the gates' second round, and start condition C2 reads the documents as it leaves them. The table of proposed texts further down is history: where it says "at once", the list below governs.

**Since Amendment A2.** CR-023 has passed its review (three rounds, two passes). Its edits are the approved words-to-be: A-7 (Rule 9 with ten accepted limits and the owner's remedy), A-9, C-4, C-9 and C-10 (Rule 7 with eight known gaps). **Every row of the table below is superseded by the record's edit named here:** 1 by A-7; 2 by A-9; 3 by A-6; 4 by A-2 to A-5 and A-10 to A-12; 5 by C-4; 6 by C-10; 7 by C-9; 8 by C-5 and C-8; 9 by E-2; 10 by D-4; 11 by D-2; 12 and 13 by T-2 to T-4; 14 by W-1 and W-2. The rows stay as the record of what this plan proposed. Rows 7, 10 and 12 are corrected here, because as proposed they mislead a reader of the plan alone (the author's remark 3).

**Since Amendment A1.** The change record is CR-023, drafted. Its section "Against the plan's proposed texts" says where it departs from the table below (narrowed in rows 1, 2 and 6, with additions of its own); **where they differ, the record governs.** It keeps Rule 7's number, the figures 300 s, 5 s, 30 s and 120 s, and the operation's line, so E-12, E-13 and the searches of I0 stand. Rows 1, 2 and 6 are corrected here to what A1 found. What A1 found against the record as drafted follows the table of searches.

### Sentences that become untrue, or need an addition

| # | Document, place | The words | True after the fix | When |
|---|-----------------|-----------|--------------------|------|
| 1 | CNTR-MODERNIZATION-004, Rule 9 (`:346`) | "Accepted limit: while a call of such a run is blocked, later backups wait (ruling 182)." | "When a run is cancelled or stopped, the worker closes its mail transport at once (CNTR-MODERNIZATION-007, Rule 7): a thread that waits in a read or a TLS handshake on a mail connection gets an error, and the turn is free within 5 s; a connect in flight ends within its 30 s, a host-name lookup in the resolver's time, the adapter's pause within 8 s. **A write on an encrypted connection is not ended by the close** (A1). Limits that stay: a call outside the mail transport (the token refresh, the calendar, the contacts, the phone's message store) keeps the turn until it returns. A run that nobody cancels is bounded by the mail transport's time limits (there, Rule 7): the server's answer, not a write. The system's stop does not reach a `MANUAL` run in the foreground." The sentence before it ("counts as busy until it has returned") stays | before the gates, with a note of open code |
| 2 | CNTR-MODERNIZATION-004, Error Handling, "What the worker does when its job is cancelled" (`:354`) | "An exception that is caught by its own type before that (`MailException`, `RequiresLoginException`, in a backup also `SecurityException`) keeps its mapping, and a run that meets no further cancellation check may finish normally" | "In a backup a `MailException` that is caught in the run's work with its transport (`fetchAndBackupItems`, `handleAuthError`) while its job is cancelled ends the run as a cancellation too, after one warning: closing the transport at the cancel produces it. One that is thrown before that work (`doWork`'s typed catch) keeps its mapping (A1). In a restore it keeps its mapping. `RequiresLoginException` and, in a backup, `SecurityException` keep theirs, and a run that meets no further cancellation check may finish normally" | before the gates |
| 3 | CNTR-MODERNIZATION-004, Rule 7 (`:344`) | "It MUST cooperatively cancel the running coroutine (unwinding at the next suspension point)" | stays true. Addition: "a backup's mail transport is closed at the cancel, so a call that waits for the mail server unwinds too" | before the gates |
| 4 | CNTR-MODERNIZATION-004, version and changelog | v6 | **v7**, non-breaking for consumers: no operation, signature, `BackupType` value, `SchedulerState` variant or invariant changes. U-088's and U-089's own records then take the versions after it (the sprint plan says "to version 7" for U-088) | before the gates |
| 5 | CNTR-MODERNIZATION-007, "Interface: `MailTransport`" (`:97-137`) | six operations, the last `closeFolders(): void` | a seventh: `  - close(): void`, "ends this transport's use of the network; from any thread, more than once, no throw (Rule 7)". (`importMessageBody` is still missing there, as CR-021 noted) | before the gates |
| 6 | CNTR-MODERNIZATION-007, Validation Rules (`:355-411`) | six rules | **Rule 7, "Closing a transport, and its time limits":** (a) `close()` ends every connection the transport has made, pooled or in use or being opened, and none is opened afterwards; a call of another thread that waits for the server in a read or a TLS handshake ends with a `MailException` (A1: not a write on an encrypted connection); it does not throw, may be called from any thread and more than once, and may itself wait for the network. (b) The engine closes each transport it has used for a backup, when the run's work has ended and at once when the run is cancelled (A2: "has used", not "has created"); a restore does not yet (a known gap, with its record). (c) No read of the server's answer begins later than 300 s after the last byte the transport has sent; on an unencrypted connection a call waits 420 s at most. A call that the limit ends throws a `MailException`, except a restore's import of a message body, which reports the message as failed (3.8). The upload of a message's text is not counted. Known gaps: a read in flight on an encrypted connection; a go-ahead that is repeated (A1). (d) Known gap: a write the server does not take has no limit, and on an encrypted connection a close does not end it either (A1). (e) An implementation without connections may leave `close()` empty | before the gates |
| 7 | CNTR-MODERNIZATION-007, Rule 6, "a message can be uploaded twice" (`:394-397`) | "the connection fails before the `OK` is read; the search for the new message's id fails after the `OK`" | stays true. A close by the app and the time limit for the answer are two more ways to these two: the cut can fall before the final `OK` is read, or after it in the search for the id (A2; superseded by C-9) | before the gates |
| 8 | CNTR-MODERNIZATION-007, Versioning, Breaking change policy (`:347`), Backward compatibility (`:350-353`) | "Adding a new port operation … is breaking for the engine"; "as long as the port signatures, the exception mapping and the confirmed append (Rule 6) are preserved" | **v4.** The new operation has a default that does nothing, so no implementation and no caller has to change; the one caller is the worker. "…, the confirmed append (Rule 6) and the closing of a transport with its time limits (Rule 7) are preserved" | before the gates |
| 9 | DES-MODERNIZATION-009, the port's table (`:151`) | "`closeFolders()` / `close()` \| `store.closeFolders()` …" | two rows: `closeFolders()` as it stands; `close()`: "ends the transport's use of the network (CNTR-MODERNIZATION-007 v4, Rule 7; BUG-049)" | before the gates |
| 10 | DES-MODERNIZATION-005, risk row (`:523`) | "A backup that is blocked in an upload keeps every later backup waiting until its call returns, also after a cancel (Rule 9) … A time limit on writes in the mail transport would be a story of its own (CR-020)" | **Superseded by D-4** (A2). This plan proposed "after a cancel … the call returns at once", which is untrue in the cases of Rule 9's limits (1) to (5). True: after a cancel a call that waits in a read or a TLS handshake, or in a write on an unencrypted connection, ends, and the turn is free within 5 s; without a cancel no read of the server's answer begins later than 300 s after the app's last byte, and a write has no limit | before the gates |
| 11 | DES-MODERNIZATION-005, Design Validation, the row of Rule 9 (`:389`) | "The replacement of a run that is blocked in an upload waits until that run has returned." | stays true (its test is unchanged). Addition: "A run that is cancelled while it waits for the mail server ends as a cancellation within the bound, and the next backup is served (BUG-049, `HungConnectionTest`)" | before the gates |
| 12 | Story U-086, "Stated limits", 1 (`:258`) | "**A blocked upload holds the lock** until its call returns, also after a cancel. Connecting and reading are bounded for each call (F-12); a write into a dead connection is not, …" | **Superseded by T-2** (A2). This plan proposed "the turn is free within the bound" without its cases. True: a dated addition that says the 120 s held for each read and not for a call, and that names Rule 9's bound together with its accepted limits (a write on an encrypted connection, a connect, a host-name lookup, the adapter's pause) | before the gates |
| 13 | Story U-086, SC-6's ruling (`:367`) and the note of 2026-12-24 (`:389`) | "A blocked upload holds the lock until its call returns; a known limit of this story"; "The corrected wording … comes with BUG-049's change record" | a pointer to the change record | before the gates |
| 14 | The bug record BUG-049, front matter | `integration_contracts: [CNTR-MODERNIZATION-004]` | also CNTR-MODERNIZATION-007; `design_docs`: DES-MODERNIZATION-005, DES-MODERNIZATION-009 | before the gates |

**Not untrue, checked:** CNTR-MODERNIZATION-004 "A cancel and a system stop end differently" and "Stops … count as a run attempt"; Rules 4b and 8; CNTR-MODERNIZATION-007, Rule 6's other sentences and "`closeFolders()` does not throw"; `Turn`'s KDoc ("keeps the turn until it has really ended"); story U-086's fact F-12; U-081's "a stopped or cancelled run is never ended by the cap", which the fix keeps true for the new case.

**Edits that wait for the close** (a note of open code until this item is done, as Z-1 and Z-2 of CR-021): the note "Code not yet at v7" in CNTR-MODERNIZATION-004 and "Code not yet at v4" in CNTR-MODERNIZATION-007 are removed, and each changelog gets "BUG-049 brought the code to it; it is done".

**The code searches that show at the close that the fix is as stated** (saved by I4 in `I4-cr.txt`; repeated on `<end>`):

| Search | Must print |
|--------|------------|
| `git grep -nF 'closingTransport(' -- app/src/main` | 3 lines: the helper in `WC`, `backUp` and `handleAuthError` in `BW` |
| `git grep -nF 'rethrowIfCancelled(' -- BW` | 3 lines: `doWork`, `fetchAndBackupItems`, `handleAuthError` |
| `git grep -nF 'store.abortConnections()' -- app/src/main` | 1 line, in `Adapter.close()` |
| `git grep -nF 'default void close()' -- app/src/main` | 1 line, in `Port` |
| `git grep -nF 'ANSWER_TIMEOUT = 300000' -- k9mail-vendored` | 1 line, in `Store` |
| `git grep -nF 'failIfAborted();' -- k9mail-vendored` | 2 lines: at the head of `open()` and after `connect()` (A3; before: before and after `connect()`) |
| `git grep -nF 'connection.abort();' -- k9mail-vendored` | 2 lines, in `createImapConnection` and `abortConnections` |
| `git grep -nF 'BUG-049' -- k9mail-vendored/NOTICE` | 1 line |
| `git diff --numstat <start> <end> -- RW Folder Turn` | nothing |
| `git diff --numstat <start> <end> -- k9mail-vendored/src/main/java/com/fsck/k9/mail/store/RemoteStore.java` (CR-023's own condition; A1) | nothing |
| `git diff --numstat <start> <end> -- Adapter` (the same) | `9 0` |
| `git grep -nF 'CANCEL_GRACE_MS = 2_000L' -- app/src/main` (A3) | 1 line, in `WC` |
| `git grep -nF 'workEnded.await(CANCEL_GRACE_MS' -- app/src/main` (A3) | 1 line, in `WC` |
| `git grep -nF 'public long skip(long count)' -- Conn` (A3) | 1 line |
| `git grep -nF 'catch (RuntimeException e)' -- Store` (A3) | 1 line, in `abortConnections()` |
| the end gate | the ten tests of `HungConnectionTest` passed |

### For the change record CR-024 (Amendment A3; ruling 213 (7))

**CR-024 is implemented, and the contracts' texts govern** (A4). This table is the record of what the plan proposed, with the places as the documents stood at `05c80659`; the record's section "Against the plan's twenty rows" says how each row was taken. Where the record departs from a row, the row is corrected here: 5, 10, 11 and 19. `C4` and `C7` are the two contracts.

| # | Document, place | The words | True of the code as planned |
|---|-----------------|-----------|-----------------------------|
| 1 | `C7`, Rule 7, "Who closes" (`:446-448`) | "when the run's work has ended, however it ended, and at once when the run's job is cancelled" | **Untrue.** "…, and, when the run's job is cancelled, after **a grace of 2 s** in which the run's work may end by itself. If the work ends in that time, nothing is cut: an upload in flight that the server confirms is recorded as before, the run stops at its next check, and the close is the one at the end." |
| 2 | `C7`, Rule 7, "Who closes" (`:448-450`) | "The close at a cancel runs on a thread of its own, and that thread stays blocked in the close in the case of known gap 1." | **Incomplete.** The grace is spent on that thread too; the thread that cancels never waits. In case (b) of known gap 1 (row 5), with the engine kind of socket (A4), the turn is given back and the thread stays, with its socket, until the operating system gives the connection up: one thread and one socket for each such cancel |
| 3 | `C7`, Rule 7, "Who closes" (`:451-453`) | "When a close has returned, no connection of that transport is left open, except one whose TCP connect was in flight" | **Incomplete** (all three gates). "…, and except one that the mail library has dropped without closing it: the transport no longer knows it once it has been collected, and the platform closes its socket then." One such path exists (a failed folder discovery in `checkSettings`) |
| 4 | `C7`, Rule 7, "`close()`" (`:438-441`) | "It can wait: the close of an encrypted connection does not return while another thread's write on that connection is blocked (known gap 1)" | **Incomplete** (ruling 213 (3)). "…while another thread's write on that connection is blocked **or while its send buffer is full** (known gap 1)" |
| 5 | `C7`, known gap 1 (`:493-498`); `C4`, Rule 9, limit (1) | "the close of a TLS socket waits for a thread that is blocked in a write on it. So a close does not end such a write, and `close()` itself does not return, until the write ends by itself"; limit (1): "A write that is blocked on an encrypted connection … The close does not end it, and the thread that closes stays blocked in the close as well" | **Incomplete, and the reason is another** (the depth check's M-1): the close of an encrypted connection writes a closing alert before it closes the socket; while that write cannot be completed, the close waits and ends nothing on that connection: (a) while a thread is blocked in a write on it; (b) while its send buffer is full although no thread writes. Taken by G-8 and H-8. **Corrected by A4, as the record departs:** this row said of case (b) "the run then ends as a cancellation and the turn is free". The read ends by its 120 s; what follows depends on the kind of TLS socket: with the engine kind, as far as it was run, the run ends and the turn is free; with a TLS whose second close waits behind the first, the run stays in its own close and the turn stays taken; the kind over the file descriptor is not known |
| 6 | `C4`, Rule 9, "Giving the turn back" (`:352`) | "the worker MUST close every mail transport on which the run has called an operation, at once (CNTR-MODERNIZATION-007 v4, its Rule 7; from a thread of its own, because the close can wait and the thread that cancels must not)" | **Untrue.** "…, after **a grace of 2 s** in which the run's work may end by itself (…; from a thread of its own, because the grace and the close wait and the thread that cancels must not)". C2 searches both documents for "a grace of 2 s" |
| 7 | `C4`, Rule 9 (`:352`) | "A thread of the run that waits in a read or in a TLS handshake on a mail connection, or in a write on an unencrypted one, then gets an error; the run ends as a cancellation (Error Handling), and its turn is free within 5 s of the cancel." | **True, with its composition and one exception.** The 5 s hold the grace of 2 s; the rest is the close (milliseconds in every probe) and room. Exception: a read behind a full send buffer on an encrypted connection (limit (1), case (b)): there the read ends by its 120 s, and whether the turn is free then depends on the kind of TLS socket (row 5; A4) |
| 8 | `C4`, Rule 9, "What this rests on" (`:352`); `C7`, "What was shown" (b) (`:547-549`) | "one of the two kinds of socket of Conscrypt's desktop build" | **Incomplete** (depth check S-3). "…: the engine kind, which Android 13 to 17 make by default. Android 7 has only the other kind, over the file descriptor, and Android 8 to 10 default to it; it closes in another order and was run nowhere" (from the platform's class files and sources; API 30 to 32 not looked at) |
| 9 | `C7`, known gap 5 (`:509-511`); `C4`, limit (5) | "A close whose closing alert cannot be written was not run." | **Untrue.** The depth check ran it on both desktop TLS implementations, through the library: the close did not return (row 5). Still not run: on Android |
| 10 | `C7`, known gap 8 (`:522-527`); `C4`, limit (8) | "a go-ahead that is repeated. During an upload …"; "(8) an upload whose go-ahead the server repeats" | **Incomplete** (contract verification S-2): the login by XOAUTH2 has the same loop. Taken by G-10 and H-10. **Corrected by A4:** this row said the gap's title may change. It stays "Known gap 8: a go-ahead that is repeated": CR-023's script searches these words when it applies the close-out. C2's search for "Known gap 8:" holds |
| 11 | `C7`, "Rule 6 stands" (`:528-533`); Rule 6, "a message can be uploaded twice" | "An `appendMessages` call that a close or a time limit ends throws and returns no date … A later backup then uploads it again" | **True; an addition.** Taken by H-11 and G-6 with another condition, and **corrected by A4** (ruling 215 (2)): this row said a second copy needs a server that takes longer than the grace "to confirm the upload in flight". What must end within the grace, counted from the cancel, is **the rest of the loop's pass in flight;** a second copy can arise when it does not and the close then falls between the upload's last byte and the return of its call. No slow server is needed (3.7) |
| 12 | `C7`, the comment in the backup example (`:608-609`) | "when the run's work has ended, and at once, from a thread of its own, when the run is cancelled" | **Untrue.** "…, and, after a grace of 2 s, from a thread of its own, when the run is cancelled" |
| 13 | `C7`, Versioning (`:331`) | "its one caller is `BackupWorker`" | **Inexact** (contract verification O-1). The call stands in the worker's helper `closingTransport` (`WorkerCancellation.kt`), which only `BackupWorker` uses |
| 14 | `C4`, Error Handling (`:360`) | "Closing the transport at the cancel (Rule 9) produces such an exception"; "A `MailException` that is thrown in a backup before that work (no backup type is enabled, or the transport cannot be created) keeps its mapping." | **The first: true when the work does not end within the grace.** **The second reads too wide** (contract verification C-2): it holds for the first transport. A `MailException` in the second pass, also one because the second transport cannot be created or the second login is refused, reaches the catch of the work and ends a cancelled run as a cancellation. One clause: "(…, or the first transport cannot be created)" |
| 15 | `C7`, "What was shown" (a) (`:539-546`) | "a close ends a blocked read; no connection is left open after a backup; no connection is opened after a close; … (with the limit set to half a second) … (with the limit set to 3 s). That a backup cancelled in its second pass closes its second transport is shown with transport doubles" | **Incomplete, and two figures are others.** Ten tests. Added: every later operation after a close fails with a `MailException`, also a second upload to a folder that was open; a cancel during an upload that the server confirms within the grace cuts nothing, the message is recorded once, and the closing thread closes nothing. The limits are set to **1.5 s** and **4.5 s**. With transport doubles also: a second pass that fails while the run is not cancelled keeps its mapping, and its transport is closed at the end on the run's own thread, inside the turn |
| 16 | `C7`, "What was shown" (b) (`:546-556`) | the planner's probes | **Additions.** By the planner: after a close three uploads to a folder that was open each failed with a `MessagingException`; after a cut by the limit the same folder took the store's other connection; `skip` on the watched stream; a close that throws does not keep the other connections open; the grace in a coroutine model. By the plan gates (`expert-depth-check.md`): **30,000 forced runs of a close beside a run** (12,500 unencrypted, 6,000 with the JDK's TLS, 11,500 with Conscrypt's engine socket) without a connection left open, a hang or an unexpected exception class; through the library on both TLS implementations a thread that waits for a reply was released within 0.3 to 3.5 ms and a connection being opened within 0.1 to 36.2 ms; a read behind a full send buffer was not released (row 5) |
| 17 | `C7`, "What was shown" (c) (`:557-562`) | "a close whose closing alert cannot be written" among what was only read | **Untrue for desktop** (row 9): it moves to (b). **To add under (c):** that `close()` does not throw; that the close at the end runs on the run's own thread and inside the turn has an assertion and no injection; `skip`'s place in the library, which no input was found to reach; the grace near its 2 s; the socket kind of Android 7 to 10 |
| 18 | DES-MODERNIZATION-005, Design Validation (`:391`) | "A transport that was closed opens no connection, and its calls fail at once. … (with the limit set to half a second; …)" | **Incomplete; one figure is another.** "…, each with a `MailException`, also a second upload to a folder that was open. A backup that is cancelled during an upload that the server confirms within 2 s records that message, ends as a cancellation, and the next backup does not upload it again." The limit is set to 1.5 s. "within 5 s" stands |
| 19 | DES-MODERNIZATION-005 (`:482`, `:525`, `:548`); DES-MODERNIZATION-009, the row of `close()`; DES-MODERNIZATION-014 | "When a backup's job is cancelled, the worker closes its mail transport"; "a cancel closes the run's mail transport; … the turn is free within 5 s"; DES-MODERNIZATION-009: "It can wait: the close of an encrypted connection does not return while another thread's write on it is blocked" | **Corrected by A4 in two points, as the record departs** (J-4, J-5, N-2). This row called the grace optional in DES-MODERNIZATION-005: the record adds it to both sentences that say when the worker closes, and the full send buffer to the accepted limits named there. And this row said that DES-MODERNIZATION-009 has no sentence A3 touches: its row of `close()` names one case of two in which a close waits, and N-2 adds the other. DES-MODERNIZATION-014: no edit |
| 20 | Story U-086, "Stated limits", 1, the addition of CR-023 (`:259`) | "and a close that waits would hold the lock too (CNTR-MODERNIZATION-004, Rule 9, limit (5); none was seen)" | **"none was seen" is untrue:** one was seen in the depth check's probe, with a full send buffer; the blocked read then ends by its 120 s, and whether the lock is free then depends on the kind of TLS socket (row 5; A4). The rest of the addition stands ("closes a run's mail transport when the run is cancelled", "within 5 s") |

**CR-023's close-out table** (`CR-023`, "Close-out edits for the close of BUG-049"). **No count moves:** the nine searches still print 3, 3, 1, 1, 1, 2, 2, 1 and 1 lines, the four files of "not touched" print nothing, and the adapter's pair is `9 0` (counted in a clone with the tool applied). What CR-024 corrects there:

| Row of the table | Now | With Amendment A3 |
|------------------|-----|-------------------|
| Search 6, `failIfAborted();` | "prints 2 lines, before and after `connect()`" | "prints 2 lines, at the head of `open()` and after `connect()`" |
| "The seven tests of `HungConnectionTest` passed" | seven | **ten** |
| The tests named for Z-1 to Z-4 | seven names | add `cancelledDuringAnUploadTheServerConfirmsInTime_theMessageCounts_andIsNotUploadedAgain` (the grace), `secondAttemptFailsWhileTheRunIsNotCancelled_keepsItsMapping_andItsTransportIsClosedOnTheRunsThread` (the mapping in the second pass; the close at the end) and `afterClose_everyLaterOperationFailsWithAMailException_alsoOnAFolderThatWasOpen` (every later operation) |
| "Rulings 208 to 212 stand … QA reports AC-1 and AC-2 in the words of the plan's section 8 as its Amendment A2 has them" | 208 to 212; A2 | **208 to 215; the amendment that is current at the build** (the table as CR-024 amended it): today Amendment A4; AC-1, AC-2 and AC-3. The table tells QA not to copy two sentences of Amendment A3 (the tests' limits; what a second copy needs): A4 has corrected both in section 8 |
| New rows, saved by the end step under `--- amendment A3` | - | `git grep -nF 'CANCEL_GRACE_MS = 2_000L' <end> -- app/src/main` prints 1 line (**with another figure, rows 1, 6, 11 and 12 are untrue: the close-out stops**); `git grep -nF 'workEnded.await(CANCEL_GRACE_MS' <end> -- app/src/main` prints 1 line; `git grep -nF 'public long skip(long count)' <end> -- k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapConnection.java` prints 1 line; `git grep -nF 'catch (RuntimeException e)' <end> -- k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapStore.java` prints 1 line |
| The introduction: "eight searches … then … a ninth search with `lines=1`" | nine | then, under `--- amendment A3`, four more with `lines=1` each |

**No version step** (ruling 214 (2), as this plan recommended): CR-024 corrected v7 and v4 in place, with an item 7 in each changelog.

**One sentence of the contracts that this amendment's probe overtakes; for the orchestrator.** Limit (6) of Rule 9, known gap 6 of Rule 7 and "What was shown", (c), say of the full send buffer without a cancel: "reasoned …; run by nobody". Since A4 it is run in a probe outside the app, through the library on two desktop TLS implementations, and the run agrees with the reasoning (3.6). The sentences were true when they were written and state nothing that is untrue of the code; a clause can be added with CR-023's close-out or left. Not a start condition.

**The notes of open code** (`C4:315-316`, K-6; `C7:335`) stay true of the code at `05c80659`. K-6's sentence that limit (1) "describe[s] the code as it is" stays true with case (b): today nothing closes at all, and such a read ends by its 120 s.

### What Amendment A2 still finds against CR-023

The record's second and third rounds took all seven findings of A1 (rulings 210 and 211). What is left is small, and none of it is in a contract text:

1. **The close-out table's row for `"transport-close"`** (corrected by A4; CR-024, Scope Concern SC-4 (5)): this point said that the table calls that search "Not in the plan's file". Since the record's fourth round the table has it as its ninth search, with `lines=1`, and the end step saves it; since CR-024 the table has four more (searches 10 to 13), which the end step saves under `--- amendment A3`. Nothing is open here.
2. **"Against the plan's proposed texts"** says of E-12 and E-13 that they "need no change" (the reviewer's Should 26 says the same), and the record names the plan's blob `34fe27a2…` in five places. Since A2: E-13, E-17 and thirteen other comments are corrected, E-12 is not, and the plan has a new blob.
3. **Ruling 208 (SC-1) and the bug record's note name 123 added lines** in the vendored library; with A2's longer comments it is 136. No contract text names the figure (searched in the record).

Read for A2 and found to agree with the planned code and with the probes: A-7 with its ten limits and "What this rests on"; A-9; C-4; C-9; C-10 with its eight known gaps, "Who closes" ("has used": 3.1), "A call that a limit ends" (3.8) and "What was shown".

### What Amendment A1 found against CR-023 as drafted

(A2: all seven are taken in the record as it now stands. Kept as the record of A1.) For the orchestrator, who has the record corrected. Each rests on a run in the planner's scratch folder (section 13), on desktop TLS only.

1. **A blocked write on an encrypted connection is not ended by `close()`.** Untrue as drafted: A-7 ("A thread of the run that is blocked in a read, a write or a TLS handshake on a mail connection then gets an error"; and limit (4), "until it is cancelled or the operating system gives the connection up"); C-10 ("A call in flight. A call of another thread that is blocked in a read, a write or a TLS handshake … ends with a `MailException`"; "Known gap: a write. … It ends when the transport is closed"). True: a read and a TLS handshake are ended; a write is ended on an unencrypted connection; on an encrypted connection the close itself waits for the writer (the JDK's TLS and Conscrypt 2.8.0's desktop build; Android not run). The fault is this plan's (3.4 and 3.6 as first written). Ruling 208's sentence on SC-2 ("After the fix such a write ends when the run is cancelled") has it too. Where D-4, T-2 and "Is this a change of meaning" repeat it, they follow.
2. **The known gap "a read in flight on an encrypted connection"** says "not read in the platform's TLS code and not run". It is now run: confirmed (20.7 s and 18.3 s for one read under a read time-out of 1 s). "No time limit ends it; a close does" holds: 3 to 5 ms.
3. **The known gap "a go-ahead that is repeated"** says "Read in the code, not run". It is now run: confirmed (6064 ms under a limit of 500 ms; the text sent twenty times).
4. **A restore's message body.** "That message counts as not restored and the restore does not fail" ("Is this a change of meaning"; C-10, "A call that a limit ends") is true and incomplete: every later body of the same folder fails at once, because the library has closed the folder and nothing opens it again, and the restore ends as a success with a smaller count (3.8).
5. **"What was shown"** in C-10 lists a blocked write, a TLS handshake and an encrypted connection under "Not run". By tests that stays true. The planner's probe has run them on desktop TLS; the rule should say that a close was seen to end a read and a handshake on an encrypted connection there, and seen not to end a write.
6. **The record's close-out table and this plan's end step agree** after A1's two added lines (`RemoteStore.java`; the adapter's `9 0`). Nothing else differs: the ten searches, their counts and the three stop cases are the same.
7. **Ruling 209 (1) on the watchdog record** ("a watchdog that closes the socket at a deadline cures the blocked write, the connect and this together") holds for the read in flight. For the blocked write on an encrypted connection it holds only if the socket it closes is a plain socket under the TLS layer (case G).

## 12. Risks, Scope Concerns, Hand-Overs

| # | Risk | Answer |
|---|------|--------|
| R1 | A cancel does not free the turn at once when the closing alert of an encrypted connection cannot be written. **(a) The run's thread is blocked in a write on it:** the close waits, the turn stays taken, and both threads stay until the write ends by itself. **(b) The connection's send buffer is full and the run waits in a read:** the close waits and does not end the read; the read ends by its own 120 s, and **what follows depends on the kind of TLS socket** (A4, as the contracts have it): with the engine kind, as far as it was run, the run ends as a cancellation and the turn is free, and the closing thread and its socket stay until the operating system gives the connection up; with a TLS whose second close waits behind the first, the run stays in its own close and the turn stays taken; the kind over the file descriptor (Android 7 to 10) is not known. **(c) The same full send buffer without a cancel** (A4; 3.6): the library's own close after the read's time-out waits on the run's thread, the turn stays taken, and a later cancel does not help; as at HEAD. Nothing of this was run on Android | Stated: 3.4, 3.6, SC-10; the planned comments; the contracts as CR-024 has them. The close after a cancel runs on a thread of its own, so nothing of WorkManager's waits. **How many threads can stay:** in case (a), and in case (b) where the turn stays taken, two in all, because no later run reaches the helper; in case (b) with the engine kind **one thread and one socket for each such cancel, with no bound of the app's** (depth check S-4), each until the operating system gives its connection up. None holds a lock that a later run needs: a later run has its own store. Cases (b) and (c) are narrow: a message whose end fills the send buffer just when the network stops taking data. Seen in probes on two desktop TLS implementations (the TLS probe, case E; the depth check; the planner's sixth probe). The watchdog record takes all three: a plain socket under the TLS layer, closed instead of the TLS socket, would end them (hand-overs) |
| R2 | The answer limit cuts a legitimate answer that takes more than five minutes | Only a restore asks for large answers, and none near that (3.5). A backup then retries and fails, and the log names the limit. A restore does so only in its first answers; in a message's body it skips that message and the later ones of its kind and ends as a success with a smaller count; with a server that has stopped answering, each later message waits again before it fails (3.8; ruling 211 (1)). SC-3 |
| R3 | The new tests are sensitive to a slow machine | Section 6 ("A slow machine", corrected and with wider margins in A3); rows D11, D12. The red run is their first trial |
| R4 | Story U-073 raises kotlinx-coroutines and WorkManager | The helper uses stable API only; the tests go through the worker. U-073 reads 2.3 again in the new class files (hand-over) |
| R5 | The close at the end of a run waits for the network. It runs on the run's own thread, before the turn is given back, and no cancel would end it | It closes connections that lie idle: in the TLS probe (case D) such a close took 0 to 1 ms although the peer never answered the closing alert. A close whose alert cannot be written waits (the depth check ran it): that needs a full send buffer, which an idle connection does not have, and which a connection has at the end of a run only if its last upload was never taken, when the run has failed before. After a failed run the library has closed the failed connection itself, on the same thread, as today |
| R6 | An existing test depends on the transport not being closed | Searched (section 6); the suite at I2 shows it |
| R7 | The move to the current mail libraries loses the cure | The tests go through the port against a server. Two calls are by name (`close` exists on the port; `setAnswerTimeout` is the adapter's store): the hand-over names them |
| R8 | A cancel arrives after the run has ended, and the thread closes late. Or the handler cannot start its thread (A3; contract verification O-2; depth check C-3) | It closes its own transport only (3.2); and since A3 a cancel that comes when the work has ended closes nothing at all (3.1). **A thread that cannot be started** (an `OutOfMemoryError` from `Thread.start()`) is raised inside the coroutine machinery and ends the process on Android. **Accepted and not wrapped:** an app that cannot start a thread cannot upload either, and a swallowed error would hide a cancel whose close never came |
| R9 | 160 lines in a vendored library (136 before A3, 123 before A2; A3 adds `skip`, the `try` in `abortConnections()`, the check at the head of `open()` and longer comments) | SC-1. They are in one place each, behind three entry points, and listed |
| R10 | The known gaps of the limit and of the close are open to the attacker the bug record names: the server, or somebody on the path who delays genuine bytes (A1) | Stated in Rule 7, in the status of AC-1 and AC-2 (section 8), and in the security row of section 14. A cancel ends a read in flight. The watchdog record |
| R11 | **A second copy after a cancel** (A3; depth check S-1; rulings 213 (4) and 215 (2)): the close falls between an upload's last byte and the return of its call; the server has the message, the app records nothing, and the next backup uploads it again. Before this fix a cancel could not do that | **The grace of 2 s:** when the rest of the pass in flight ends within it, nothing is cut and the message is recorded once (a test, for a confirmation half a second after the cancel; M-14). **What stays (A4): a pass whose rest lasts longer than 2 s from the cancel:** the first message of a kind (two logins and a `SELECT` before its upload), a large message on a slow uplink, a server that is slow to confirm. Reasoned; run by nobody. Such cancels are ordinary, not frequent (3.7). The two uploads carry the same Message-ID; what the owner's server does with them is not known. Step 5 of section 10 records how long a pass lasts; the second-copy record has the two options that would narrow it (hand-overs). Rule 6 accepts a second copy; U-089 is told |

**Scope concerns.** Each with options and a recommendation. **Ruling 208 (orchestrator) took SC-1 to SC-9 as recommended;** none was the product owner's to decide, and the owner is told of SC-2 and SC-3. Ruling 209 made the analyst's points 1 and 2 known gaps. **SC-10, new with Amendment A1, is ruled (a) by ruling 210.** Rulings 211 and 212 took the reviewer's points into the contracts' words and into Amendment A2.

| # | Concern | Options | Recommendation |
|---|---------|---------|----------------|
| **SC-1** | **The vendored library gets more than a few lines:** 160 added in two files (136 before A3, 123 before A2), about 40 lines of code for the close and about 70 for the answer limit | (a) Both, as planned. (b) The close only; the answer limit gets a record of its own, and AC-2 stays open. (c) The limit on the app's side: not sound (section 4, alternatives) | **Ruled (208): (a).** The close cannot be built from outside the library (2.5), and the limit has one place in it |
| **SC-2** | **A write the server does not take has no limit** (3.6). AC-2's wording is met, the record's description is not | (a) A stated limit, and a low bug record for a watchdog. (b) The watchdog here: a thread, progress marks in the library, and a test whose write really blocks, which depends on the machine's buffers | **Ruled (208): (a).** A1 corrects the reason this plan gave: a cancel ends such a write on an unencrypted connection only (3.6; SC-10). By ruling 209 the record of the write also takes the connect in flight (SC-8), the read in flight on an encrypted connection and the repeated go-ahead. The owner is told |
| **SC-3** | **The figure, and that a restore gets the limit too** | (a) 300 s for backup and restore. (b) 120 s, as the read limit. (c) 600 s. (d) Backups only: the worker would have to tell the transport what it is for | **Ruled (208): (a).** A1 corrects the words for the owner (3.8): a difference shows only if an answer takes more than five minutes. A backup then shows "Error" after the retries. A restore does so only if the limit ends its first answers; if it ends a message's body, that message and the later ones of its kind are not restored and the restore ends as finished with a smaller count, as after any other mail error in a body today |
| **SC-4** | **A new operation of the port,** `close()`, with a default that does nothing (CNTR-MODERNIZATION-007 to v4) | (a) As planned. (b) A second interface beside the port, which the worker asks for by a cast: the same boundary, less visible. (c) No default: five test doubles and several mocks change | **Ruled (208): (a).** DES-MODERNIZATION-009 already names `close()` in the port's table. CR-023 |
| **SC-5** | **A `MailException` in a cancelled backup ends the run as a cancellation** (3.3); U-074 had left the typed catches alone on purpose | (a) As planned: two lines. (b) Leave the mapping: WorkManager ignores the result, but the worker returns "retry" or "failure", the log says "retrying", and U-089 would have to tell such a run from a failed one | **Ruled (208): (a),** read as it is built (ruling 209 (5)): in the two catch sites of the work with the transport, not in `doWork`'s. It is U-074's own rule ("the state of the job decides") applied to the one typed exception a cancel now causes. CR-023, edit A-9 |
| **SC-6** | **A restore gets no close at a cancel and none at its end** (3.8) | (a) A low bug record. (b) The same cure now: three edits in `RW`, two tests, two injections, two more runs | **Ruled (208): (a).** Nobody waits behind a restore |
| SC-7 | Neighbours (a) and (c) of 3.9 | as decided there | **Ruled (208):** a low record for (a); U-088 for (c) |
| SC-8 | A cancel during a TCP connect waits for the rest of the 30 s | (a) As planned. (b) Three more lines in `connectToAddress`: the socket is entered into the field before it connects, and the loop asks the flag | **Ruled (208): (a);** (b) goes into the record of SC-2. Today such a run ends after the same 30 s |
| SC-9 | Calls outside the mail library keep the turn while they block (the token refresh, the calendar, the contacts, the provider) | not this record | **Ruled (208):** kept as an accepted limit of Rule 9. The owner uses a password, so the token refresh is not on the owner's path |
| **SC-10** (new with A1) | **A cancel does not end a write on an encrypted connection, and no limit at the level of the stream ends a read in flight there.** The library's encrypted socket is the TLS socket itself; its close waits for a blocked writer (TLS probe, case E, on the JDK's TLS and on Conscrypt's desktop build; not run on Android, whose newer versions use the same kind of socket by the comments at `DefaultTrustedSocketFactory.java:249-252` and `:317`). AC-1 is then met for a read and a handshake, not for such a write | (a) A stated limit: Rule 9 and Rule 7 say "a read or a TLS handshake"; the write on an encrypted connection joins the known gaps and the watchdog record, with the cure the probe shows (case G): the encrypted connection is made over a plain socket that was connected first, as the STARTTLS path already does, and the plain socket is what gets closed. (b) That cure in this item: about 8 lines in `connectToAddress` and `abort()`. Every encrypted connection of a backup and a restore is then made in another way; `Conn` and seven injected files get new blobs; no test of the app can show it without a scripted server that speaks TLS; the device check would be its first trial against the owner's provider. (c) For the read in flight, a limit under the TLS layer: only through a socket class of the app's own between the plain socket and TLS. Whether the platform's TLS reads through it depends on its kind of socket; not a few lines, and not sound without a run on Android | **Ruled (210): (a).** The case is the one ruling 208 accepted for SC-2, a write the server does not take. What is new is that "Stop" does not end it on an encrypted connection: it ends when the operating system gives the connection up, or with the process. (b) belongs to the watchdog record, where the same plain socket serves the deadline. The owner is told, and can ask for (b) in this item; that would be a further amendment before the build |

**Hand-overs.**

- **U-088 (next):** start condition 5 is met: **the pooled connections are closed at the end of a run, by `closingTransport`.** `BW` has the blob `e0f4b4fa…` and 8 lines more; every place is to be located by its text. Every transport on which the worker calls an operation must be used inside `closingTransport`, also one made for a further kind. A `MailException` that the worker catches while its job is cancelled ends the run as a cancellation: U-088's outcome of an attempt must not count it as a refusal. Neighbour (c) of 3.9 is U-088's to avoid: after a close no call leads into it any more (A3), but after any other I/O error whose replacement connection cannot be made a second call on the same folder still throws the unchecked exception. The versions: this item takes CNTR-MODERNIZATION-004 v7 and CNTR-MODERNIZATION-007 v4. `ScriptedImapServer` now has `pause`, `accepted` and `ended`.
- **U-089:** a run that is cancelled while it waits for the server does not return a result; a run that the answer limit ends returns a retry or, at attempt 4, a failure, and its log line names the limit. **A backup that hangs in one of the limits (1), (6) or (9) of Rule 9 returns no result at all,** so a count of failed attempts never sees it (A3; contract verification S-4): U-089's plan states it as a limit of the notification. **A message can be uploaded a second time after a cancel,** when the rest of the pass in flight lasted longer than the grace of 2 s (R11; A4): a count of uploaded messages must not take the two for two messages.
- **U-073:** 2.3 was read in work-runtime 2.9.1: the job is cancelled on the serial task executor, and `Processor.stopWork` ignores a run in the foreground. Read both again in the raised version. `closingTransport` uses `Job(parent)`, `complete()` and `invokeOnCompletion(handler)`. WorkManager 2.9.1's foreground service has no `onTimeout` (A3; the depth check's point 4): read it again in the raised version, together with limit (10) of Rule 9.
- **The move to the current mail libraries (REQ-MODERNIZATION-019):** Rule 7 binds the replacement. Its adapter must close every connection from another thread and refuse new ones, and must bound the server's answer or the contract is changed. `HungConnectionTest` tests it through the port; `limitAnswers` reaches the vendored store by name and must be pointed at the new library's setting. `NOTICE` lists what was added.
- **New bug records at the close (the orchestrator's; rulings 208 and 209):**
  1. **The watchdog record (low),** with the four members of ruling 209 and one thing to see: (i) **a write the server does not take** (SC-2), which on an encrypted connection a cancel does not end either (SC-10); (ii) **a connect in flight** at a cancel (SC-8: three lines in `connectToAddress`); (iii) **a TLS record that is trickled:** a read in flight on an encrypted connection; (iv) **a go-ahead that is repeated, in an upload and in the XOAUTH2 login** (A3; contract verification S-2) (the text sent at the first continuation request only: two or three lines in `Folder`; a test can use the scripted server as it is, with a script of several go-aheads and pauses: each go-ahead takes the text again, and the upload goes on beyond the limit); (v) to be seen on Android when a server that misbehaves is at hand: that a close ends a blocked read and a handshake there, and what it does to a blocked write. **For its planner:** a watchdog that closes the TLS socket at a deadline cures (iii) and a blocked read, **not (i)**: that close waits for the writer. What the probe shows to work for (i) is a plain socket under the TLS layer, closed by the watchdog and by `abort()` (TLS probe, case G: 1 ms).
     **For that record (A3; the depth check's point 8):** the right base is **a plain socket under the TLS layer,** closed by `abort()` instead of the TLS socket. A plain close writes nothing and cannot wait: it would end the blocked write and the read behind a full send buffer (R1, both cases). It changes how every encrypted connection is made, so it needs a run on Android for both kinds of socket. `shutdownInput()` and `shutdownOutput()` before the close did not help in the depth check's runs; an interrupt ends no socket call; `SO_LINGER` of 0 comes too late, because the alert is written before the socket's own close. The record also takes the closing thread that stays (R1, case (b)), and **the full send buffer without a cancel** (R1, case (c); 3.6; A4): there the library's own close, on the run's thread, is the one that waits, so only a socket that can be closed without a write, or a limit on the close itself, ends it.
  2. **The restore record (low):** a restore closes its transport neither at a cancel nor at its end (SC-6); and what a time limit, or any I/O error, in a message's body does: that message and every later one of its kind are skipped, and the restore ends as a success and is not tried again; with a server that has stopped answering, each later message waits again for its own time limits before it fails (3.8; ruling 211 (1); read, not run).
  3. **The size-0 record (low):** a failed size calculation announces a literal of 0 bytes (3.9 (a)).
  4. **The second-copy record (low; A4; ruling 215 (2)):** after a cancel a message can be on the server twice when the rest of the loop's pass in flight lasts longer than the grace and the close then falls between the upload's last byte and the return of its call (3.7; R11). Two options would narrow it. Neither closes it, and neither is built now; the pass times of the device step say whether one is worth its cost.
     - **(a) A check for a cancel right before the upload** (between `openFolder` and `appendMessages`, `BW:472-473`; a second one before `openFolder` would also save the logins of a run that is already cancelled). A run that is cancelled before its upload begins then ends without uploading, so the cases "the first message of a kind" and "a slow conversion" are gone. What stays: an upload that is itself slow, and a confirmation that is slow. **Cost:** `appendBatchAndUpdateWatermark` is no suspend function, and thirty calls in three test classes call it directly (`BackupWorkerIntegrationTest`, `BackupWorkerWatermarkTest`, `LateVisibleSmsBackupTest`): it becomes one, or it is given the run's job; and the sentence "Between the check for a cancellation at the head of the loop and the upload there is no further check" in Rule 9, with its twin in Rule 7, becomes untrue: a change record. **This plan's grace test would still pass:** its cancel comes when the server already has the text, behind the new check. **Further test:** a run that is cancelled while a transport double waits in `openFolder` ends as a cancellation and its `appendMessages` is never called (before the change the upload goes out); one injection, the check removed.
     - **(b) A longer grace** (5 s or 10 s). A slow pass gets more time. **Cost:** the bound for the turn grows by the same seconds (Rule 9's "within 5 s" and every text that names it; `FREE_LIMIT_MS`), and so does the time for which a run that really hangs keeps its turn after a cancel, which is the defect this item cures; the contracts' "a grace of 2 s" and the close-out's search for `CANCEL_GRACE_MS = 2_000L` change: a change record. **This plan's grace test would still pass** unchanged (its reply comes after half a second). `cancelledWhileItWaits…` and `cancelledInTheSecondAttempt…` would last longer by the difference, the first one's bound would have to rise, and M-16's failure would come after the new grace. **Further test:** none of a new kind; a test at the edge of any grace would depend on the machine's timing.
- **The owner's advice** (A2; the author's remark 2; Rule 9, "the owner's remedy"). After this fix the force-stop is no longer needed for a backup that waits for the mail server in a read: "Stop", or Android's stop of the job, frees the turn, and the next backup runs. **The remedy stays** where a limit ends only with the process: a backup whose upload is blocked in a write on an encrypted connection, which a plain network fault in a large upload can cause (the turn then stays taken until the operating system gives the connection up, and with a peer that keeps the connection alive without reading until the process ends), and a call outside the mail transport. There the owner ends the app (force stop) and backs up again. Nothing in the app does it, and an automatic backup that waits tells nobody. The bug record's sentence is reworded so at the close.

## 13. What Was Tried, and What Is Not Verified

**Done outside the repository, in the planner's scratch folder, on a clone of `51537844`; no Gradle, no build of the project, no test of the project, no device, no network beyond the loopback address:**

- **The library probe.** A small Java program drove `ImapStore` and `ImapFolder` from the class files of the last build, with stand-ins for `android.util.Log` and `TextUtils`, against a scripted server on the loopback address (JDK 25). Once with the library as at HEAD, once with `ImapConnection` and `ImapStore` compiled from this plan's text, once for each of M-7 to M-13. At HEAD: a thread that waited for the reply to its upload stayed blocked; 2 of 3 connections stayed open after the folders were closed; a trickle held the upload for its whole 4 s. Fixed: the abort released the thread after 3 to 9 ms with `IO Error`, caused by `SocketException: Socket closed`; 0 of 3 connections stayed open; `checkSettings()` after the abort failed with "The connection was closed by the app" and no new connection reached the server; the trickle was cut off after 505 ms with the limit's text; three waits of 1 s under a limit of 1.5 s passed. A second probe used the edited `ScriptedImapServer` itself (compiled from S-1 to S-6) with the test's figures: 538 ms for the trickle, 6004 ms for the guard, and 4002 ms with the limit's text under M-12.
- **The TLS probe (Amendment A1).** A Java program on the loopback address: a TLS server, a relay between client and server that can hold the server's bytes back or pass them one at a time, and a client socket made as the mail library makes it (unconnected, then connected): **a connection encrypted from the start.** A connection encrypted after STARTTLS is a TLS socket laid over the connected plain one; that kind ran in case G only (A2). The key pair came from the JDK's `keytool`. Run on JDK 25 with the JDK's own TLS and with the desktop build of Conscrypt 2.8.0 (its engine socket; TLS 1.3 both times):

  | Case | The JDK's TLS | Conscrypt 2.8.0 (desktop) |
  |------|---------------|---------------------------|
  | A: one `read()` of the stream, read time-out 1 s, one record of 100 bytes of data passed at 150 ms a byte | returned after 20678 ms (138 bytes on the wire) | 18267 ms and 18279 ms (122 and 121 bytes) |
  | B: a read that waits for the server; the socket closed from another thread | the read ended after 3 ms; the close took 3 ms | 2 to 4 ms; 2 to 4 ms |
  | C: a handshake in flight (the server's answer held back); the same | 2 ms; 1 ms | 1 to 2 ms; 0 to 2 ms |
  | D: an idle connection whose peer never answers the closing alert; closed | the close took 0 ms | 0 to 1 ms |
  | E: a write the server does not take (blocked after 320 KiB); the same | **the close had not returned after 5000 ms; the writer was still blocked** | **the same** (blocked after 320 and 384 KiB) |
  | F: the same on an unencrypted connection | the write ended after 0 ms | (the same run: 1 ms) |
  | G: TLS layered over a plain socket that was connected first; the plain socket closed | the write ended after 1 ms | 1 ms |
  | H: a read in the middle of a trickled record; the TLS socket closed | the read ended after 3 ms | 4 ms |

- **The second library probe (Amendment A1),** on the library's class files with the planned `ImapConnection` and `ImapStore`: (1) three message bodies fetched one after the other from one folder, the first answered with a trickle under a limit of 500 ms: the first failed after 550 ms with the limit's text; the second and the third failed after 0 ms with "Folder SMS is not open.", each after one `NOOP` on the other pooled connection and without a new connection. (2) An upload answered with twenty go-aheads 300 ms apart under a limit of 500 ms: returned normally after 6064 ms; the server had taken the text twenty times.
- **For Amendment A2:** the tool with the corrected comments applied in a fresh clone; the blobs of the A2 table; the changed files and the test class compiled again; the lines counted again with JaCoCo's analyser (the same: 227, 20, 247, 1, 77); the steps replayed with a stand-in for Gradle (the A2 section says which). Nothing of the probes was run again: no statement changed.
- **For Amendment A3,** on a fresh clone of `05c80659`: the third library probe, the model of the grace and the run of the widened guard and trickle (results in the section of Amendment A3); the tool applied, every blob of the A3 tables, the nineteen injected states applied and restored; everything compiled again, each injected state included; the lines counted again with JaCoCo's analyser **and the gate's class filter** (197 → 200, 9 → 24, 245 → 247, 0 → 1, 70 → 77); the close-out searches counted on the end state (3, 3, 1, 1, 1, 2, 2, 1; 1; and the four new ones, 1 each); JUnit's default order of the ten methods computed from their names. **Replayed with a stand-in for Gradle** that writes result files and has no gate and no coverage: the tool and F-1 taken out of this text, I1 with made-up results for the red run (8 of 10 failed: `matches`), I2 with the numstat pairs, the injections M-1, M-14, M-15 and M-16 and the run again R-86-6 with made-up results (`matches`; a wrong set refused), the check of session 2, and I4's searches (3, 3, 1, 1, 1, 2, 2, 1; nothing under "not touched"; `9 0`; 1; and 1 for each of the four of A3); every other fault applied and restored, and a second fault on top of one refused. I0 ran without its gate: its ancestor check cannot run in a clone without history, and **its four searches for CR-024 answered `no` on the contracts as they stand, which is right before that record exists, and `yes` on a made-up record that holds the proposed words.** The TLS probe and the second library probe were not run again: no statement of theirs changed.
- **For Amendment A4,** on a fresh clone of `1286951b`:
  - **The sixth probe: a read behind a full send buffer, through the mail library, on TLS** (JDK 25; the JDK's own TLS, and Conscrypt 2.8.0's desktop build with its engine socket; a TLS server on the loopback address that answers as the scripted one and reads nothing after its go-ahead to an `APPEND`; the client's socket made as the library makes it, by a socket factory handed to the store). The size of the upload was searched in steps down to two characters for the largest one whose write still returns; the state "the write has returned and a close waits" was then confirmed by a close from another thread. For the engine socket that state was found only after a header of 300 or of 600 characters had shifted the library's blocks of 1024 bytes against the end of the buffer (185,816 and 184,820 characters); without it the largest upload whose write returned left room for the alert, and the close returned within 4 ms. For the JDK's TLS it was found at 181,824 characters. The read's time-out was set on the connection's socket by reflection (5 s and 4 s for the library's 120 s). **With a close by the app** (the depth check's case): 3.4. **Without one:** 3.6. Each case ran twice on each implementation, for the engine socket at both alignments.
  - **The logins of a pass, counted** at the library's level with the edited `ScriptedImapServer`, in the calls the adapter makes: `checkSettings()` one connection (`LOGIN`, `LIST`); the folder of a run's first message two new connections (`LOGIN`, `LOGIN`, `STATUS`, `NOOP`, `SELECT`); its upload `NOOP`, `APPEND`; a later upload to the same folder `NOOP`, `APPEND`; the first message of a second kind one new connection (`NOOP`, `LOGIN`, `STATUS`, `NOOP`, `SELECT`, `NOOP`, `APPEND`). Not through the adapter itself, which needs Android; its two calls were read (`Adapter:580-595`).
  - **The scheduler read** (`scheduler/WorkManagerScheduler.kt:116-168`, `:196-240`; `worker/BackupTriggerWorker.kt`; the search for callers of `scheduleIncoming()`): 3.7.
  - **The tool with the corrected comment applied;** the blobs of the A4 table; the four injected states made from `WC` applied and restored, and the other fifteen checked unmoved; `WC` compiled again. **Replayed with the stand-in for Gradle** on that clone, the tool and F-1 taken out of this text: **I0's searches on the documents as they stand: `status: implemented` for both records, `1`, `1`, `0`, `1`, and ten times `yes`;** I1 (8 of 10 failed: `matches`); I2 with the eight numstat pairs (`61 0` for `WC`); M-1, M-14, M-16 and R-86-6 (`matches`); every other fault applied and restored; the check of session 2; I4's searches (3, 3, 1, 1, 1, 2, 2, 1; nothing under "not touched"; `9 0`; 1; and 1 for each of the four of A3). I0 ran without its gate, and its ancestor check cannot run in a clone without history.
- **The coroutine model** (Kotlin 2.4.21, kotlinx-coroutines 1.7.3, assertions on): the helper's text with a stand-in transport, in the shapes of the bench's thread, of the worker's dispatcher, of `LateSmsHarness.backup` and of `arrive`. Results in 3.1.
- **Compiled, without an error:** the two library files with the JDK's compiler; `Port` and `Adapter` with `-Werror -Xlint:unchecked`; `WC` and `BW` with Kotlin 2.4.21 against the class files of the last build; `Server` and the new test class against the fixed classes and against those of HEAD; every injected file of M-1 to M-16 and of the three runs again.
- **Counted:** the lines of the five changed files with JaCoCo 0.8.16's analyser, on the classes of the last build and on those compiled from this plan (section 7). At HEAD it gives 70 lines for `ScriptedImapServer.kt`, as the gate does.
- **The class files of work-runtime 2.9.1** read with the JDK's `javap` (2.3).
- **The tool,** taken from this text, in the clone: every state, every injection applied and restored with the stated blobs, a second injection on top of one refused; its verdicts on made-up result files for RED, FIXED, M-1, R-86-6 and R-51-5, and a wrong set and a wrong exit refused; `cover` and `newmissed` on a made-up report. The injected `Turn` of R-86-6 has the blob U-086's tool recorded. This tests the commands, not the tests.

**Not verified.**

- **No test of the new class has run.** Its ten tests are compiled and reasoned; the two mechanisms under them are modelled. The red run is their first trial. Derived by hand, not run: every failure text of section 6, the three runs again, and that no existing test turns red. The plan gates derived the sixteen sets of Amendment A2 independently; **the sets of A3 (the red run with ten tests, M-2, M-5 to M-9, M-14 to M-16, the three runs again) have been derived by the planner only.**
- **Nothing on Android:** closing a socket from another thread there, its TLS (the handshake inside the first read; what closing an encrypted socket waits for; how long one read of an encrypted stream can last), and the real WorkManager's cancel. General knowledge, class files and the two desktop TLS implementations of the probe. Android's Conscrypt is the same project as the desktop build that was run, in another version and with the platform's own sockets under it: **nobody ran it there, and it could differ** in each of the cases A to H.
- **Conscrypt's other kind of socket** (over the file descriptor) was asked for in the probe and not given on this machine, also not to the depth check; only its engine socket ran. By the depth check's reading of the platform's class files and sources the engine kind is what Android 13 to 17 make by default, and the other kind is the only one of Android 7 and the default of Android 8 to 10; API 30 to 32 were not looked at, and a phone's Conscrypt can be newer than those files (A3). **The planner has not read those class files; the statement is the depth check's.**
- **A blocked connect and a host-name lookup:** not modelled. A blocked write, a handshake in flight and a read of an encrypted stream were run in the TLS probe only, not through the mail library and not by a test.
- **A close of an encrypted connection whose closing alert cannot be written** (a full send buffer): run by the depth check and, for A4, by the planner, through the library on both desktop TLS implementations: the close did not return, and a thread that waited in a read on that connection was not released by it; the read ended by its time-out, and then the engine socket let the run's own close return while the JDK's TLS kept the run in it (3.4). Without any close by the app the run's thread stayed in the library's own close on both (3.6). **On Android: not run,** and the kind of socket of Android 7 to 10 ran nowhere. **The close does not close a raw socket:** for an encrypted connection the library holds the TLS socket only, and its close goes through the TLS layer and can wait (case E).
- **The restore at the limit** is traced through the adapter and the worker by reading; only the library's part was run, and only with a server that answers. With a server that has stopped answering, that each later message waits again is read (ruling 211 (1)). What the screen shows at the end of such a restore was not read.
- **A compressed connection** (the library compresses when Android reports no active network and the server offers it): read, not run; whether Android reports no active network while a connection can be made was not looked at.
- **A close of a TLS socket laid over a plain one** (a connection encrypted after STARTTLS) while a read or a handshake waits: not run. Case G closed the plain socket under it, for a write.
- **The default of 300 s** is read; the tests set 1.5 s and 4.5 s, the probes 0.3 s, 0.5 s, 1.5 s, 3 s and 4.5 s.
- **The two races of 3.2** are argued from the order of two volatile accesses each; the planner's models do not force the orders. The depth check forced them in 30,000 runs of a close beside a run (its report), on the code of Amendment A2; the head check of A3 and the `try` in `abortConnections()` have not been through such runs.
- **The shell blocks of section 7** were not run as a whole against the real build; they were replayed with a stand-in for Gradle (above), which has no gate and no coverage, so `cov`, the coverage figures and the `FILE` lines of I2 and I4 were not produced by a run.
- **The coverage's covered counts** are derived; the totals are counted, with the gate's class filter. That the eighth test turns the three missed lines of `handleAuthError`'s catch into covered ones is the plan review's reading of the last gate's report and the planner's of the code.
- **What any real mail server does.** Nothing in the bug record was ever reproduced on a device; the read side is now reproduced at the library's level, in the probe.
- **The grace on a device, and how long the owner's server takes to confirm an upload:** not known. Step 5 of section 10 is its first trial.
- **When a cancel still leaves a second copy** (A4; ruling 215 (2)): reasoned from the planned code. No test and no probe cancels a run during the conversion or the opening of a folder, or uploads a large message over a slow link. How long a pass lasts on a phone is not known.
- **How WorkManager times a periodic request that carries a content trigger** was not read in the library; that the trigger's worker is the only caller of `scheduleIncoming()` is read and searched.
- **The sets of A3** have still been derived by the planner only; the comment that A4 changes cannot move a set.
- **`skip`:** no input was found that makes the library skip on a connection's stream; the method ran on the class alone.

## 14. Criteria, Quality

| Criterion | Where | Kind |
|-----------|-------|------|
| AC-1 | E-4, E-6, E-10, E-12, E-13, E-17 to E-21; `cancelledWhileItWaits…`, `cancelledDuringAnUpload…` (the grace), `cancelledInTheSecondAttempt…` and `secondAttemptFails…` (with transport doubles), `closedTransport…`, `afterClose_…`; M-1, M-3 to M-10, M-14 to M-16 | seen failing for a read on an unencrypted connection. Seen in the planner's TLS probe: a read and a handshake on a connection encrypted from the start, on desktop TLS. Read: a connect in flight (its 30 s), a host-name lookup (the resolver's time), the adapter's pause (8 s), a close that waits: not within the 5 s. **Not met for a write that is blocked on an encrypted connection, and not within the 5 s for a read behind a full send buffer there** (rulings 210 and 213; Rule 9, limit (1)). Not to be reported as fully met |
| AC-2 | E-3, E-5, E-6, E-9, E-10; `serverThatNeverEnds…`, `answerThatComesInTime…` (limits of 1.5 s and 4.5 s, unencrypted); M-11 to M-13 | seen failing. **Met where each read of the answer returns:** always on a connection that is neither encrypted nor compressed; on an encrypted or a compressed one as long as the records arrive whole. **Not met "whatever the server sends",** nor whatever somebody on the path does: Rule 7's known gaps 6 to 8 (3.5, 3.6; SC-2; rulings 209 and 211). Not to be reported as fully met |
| AC-3 | 3.3, 3.5, 3.7; the "left" and result texts of the tests, `cancelledDuringAnUpload…` and `secondAttemptFails…` among them; M-3, M-4, M-14; R-51-5 | seen failing; the close after the `OK` read |
| AC-4 | `cancelledWhileItWaits…` (the next backup, its upload), `serverThatNeverEnds…` (the next backup); R-86-6 | seen failing |
| AC-5 | section 11; the orchestrator's change record | by the record |
| IC-1 | E-1 to E-11; SC-1; the hand-over for the library move | read |

**Quality Attribute Coverage (ISO/IEC 25010)**

| Characteristic | Finding |
|----------------|---------|
| Functional Suitability | A cancelled backup that waits for the mail server in a read ends, and its end is reported as a cancellation: "Stop" on the screen and the next "Backup" then agree. Not in the cases of Rule 9's limits (1) to (5): with a write that is blocked on an encrypted connection the screen still says "Canceled" while the turn stays taken, as before this fix. A cancel during an upload that the server confirms within 2 s records the message, as before this fix (A3) |
| Performance Efficiency | One comparison of the clock for each read and one assignment for each write of up to 1024 bytes; a small set for each store; one thread for each cancel, which lives for the grace of 2 s at most, or for as long as its close waits (R1). A run leaves no logged-in connection behind (before: two or more for each attempt) |
| Compatibility | The port's new operation has a default; no stored data, key or schedule changes. Servers see connections that end without a goodbye, as they did whenever the library closed one |
| Usability | After a hang in a read the owner no longer has to force-stop the app. **The remedy stays** where a limit ends only with the process (a write blocked on an encrypted connection whose peer keeps it alive; a call outside the mail transport): end the app and back up again. Nothing in the app does it, and an automatic backup that waits tells nobody (Rule 9, "the owner's remedy"; U-089). A server that never ends its answer gives "Error" after the retries, and the log names the limit |
| Reliability | The heart of the change: after a cancel the turn no longer depends on a read that may never return, and a server that goes on sending whole responses is cut off. After a close every later call fails in the checked way (A3). The gaps that stay are named (3.4 to 3.6; calls outside the mail library), the closing thread that can stay among them (R1) |
| Security | The finding S-1 of U-086's security review is cured for a server that is silent or sends whole responses, and for every cancelled run that waits in a read. **It is not closed for the attacker it names** (A1): somebody who delays genuine bytes can keep a read in flight on an encrypted connection, the server can repeat its go-ahead, and a write that is not taken ends neither by a limit nor, on an encrypted connection, by a cancel. A cancel ends the first of these. No new surface, no credential, no message text in a log line |
| Maintainability | The cure has one entry point at each layer (`closingTransport`, `close()`, `abortConnections()`), the limit one place. The vendored changes are listed in `NOTICE`. Stable coroutine API only |
| Portability | Plain Java and Kotlin at every supported level. What rests on the platform's sockets is named as not run (R1) |

## 15. Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| BUG-049 (full; for A1 its note with ruling 208; for A2 the notes with rulings 210 to 212; for A3 the sixth note of 2026-12-25 with ruling 213; for A4 the eighth with ruling 215, and ruling 214) | `sdlc/artifacts/build/sprints/sprint-025/BUG-049-one-hung-network-call-stops-all-later-backups-until-the-process-ends.md` | The specification; the rulings |
| The plan gates' reports of the first round: `plan-review.md` (its findings in full), `contract-verification.md` (B-1, the Shoulds, the Coulds and the table of Rule 7), `expert-depth-check.md` (its figures, points 3, 6, 7 and 8, the findings, the device step, the table on Android) | `sdlc/artifacts/build/sprints/sprint-025/BUG-049/` | What Amendment A3 answers; the runs the planner did not make |
| CR-023 (for A1: "Is this a change of meaning", "Against the plan's proposed texts", A-7 to A-9, C-4, C-10, W-1, the close-out table, the hand-overs, the scope concerns, "Not verified". For A2, as it stands after its review: A-7, A-8, A-9, C-4, C-9, C-10, the close-out table, the review's Shoulds 1 to 9 and 26, "The author's four remarks"; the rest searched. For A3: `status: implemented`; the close-out table in full. For A4: the table's rows as CR-024 amended them (searches 10 to 13; ten tests; rulings 208 to 215)) | `sdlc/artifacts/build/change-records/CR-023-a-backup-run-closes-its-mail-connections-before-bug-049.md` | What the record took, narrowed and added; the approved words-to-be; its close-out conditions |
| CR-024 (for A4: Scope Concern SC-4; "Against the plan's twenty rows" and "Beyond the twenty rows"; the review's Observations for the planner and its second pass, points 6 to 9; the rest searched) and the texts it applied, read in the contracts themselves | `sdlc/artifacts/build/change-records/CR-024-cntr-004-and-cntr-007-after-the-plan-gates-of-bug-049.md` | What the contracts now say more exactly than Amendment A3; the nine points for the plan |
| CNTR-MODERNIZATION-004 (full), CNTR-MODERNIZATION-007 (full) | `sdlc/artifacts/design/contracts/` | Rule 9, Error Handling, Rule 7; the port, Rule 6, the policies. For A3, as they stand at v7 and v4: Rule 9 with its limits and Error Handling; Rule 7 in full; both notes of open code; the versioning lines. For A4, as CR-024 left them at `1286951b`: Rule 9 from "Giving the turn back" to limit (8); Rule 7's "Who closes", known gaps 1 to 8, "Rule 6 stands" and the end of "What was shown" |
| DES-MODERNIZATION-005, DES-MODERNIZATION-009 (the worker, the port, the risk and validation rows); the other designs and the requirements searched | `sdlc/artifacts/design/modernization/`, `sdlc/artifacts/requirements/modernization/` | Sentences on the behaviour |
| U-086 (limits, facts, rulings), `U-086/review-security.md` (S-1), `U-086/expert-depth-check.md` (points 3 and 4), `U-086/plan.md` (injections), `U-086/evidence/tools/u086.py` | `sdlc/artifacts/build/sprints/sprint-025/` | The turn; the injections run again |
| `BUG-051/plan.md` (most), its security and code reviews (SR-4, SR-5, O-1 to O-3), `bug051.py` | the same | Form, the scripted server, the neighbours |
| `U-085/plan.md` (steps, log, decision table, device, coverage) | the same | Form, the lessons |
| U-074 (AC-9, IC-1), U-081 (AC-5), U-088 (start conditions, SC-6), U-089 (its IC-1), `sprint-plan.md` (Revisions 7 and 8) | the same | Rules, the next stories |
| `BackupWorker.kt`, `BackupTurn.kt`, `WorkerCancellation.kt`, `WorkerRetry.kt` (full); `RestoreWorker.kt` (most) | `app/src/main/java/com/zegoggles/smssync/service/` | The worker |
| `WorkManagerScheduler.kt` (`:116-168`, `:196-240`, and the searches for `ExistingWorkPolicy.REPLACE` and for callers of `scheduleIncoming()`); `BackupTriggerWorker.kt` (A4) | `app/src/main/java/com/zegoggles/smssync/scheduler/`, `…/worker/` | Where a cancel of a running `INCOMING` backup comes from: the content trigger, a periodic request of 15 minutes, when it fires again; not every arriving SMS (ruling 215 (1)) |
| `MailTransport.java`, `K9MailTransport.java`, `BackupImapStore.java` (full); `PinnedCertificateSocketFactory.java`, `BackupStoreConfig.java`, `MailModule.kt` (parts) | `app/src/main/java/com/zegoggles/smssync/` | The port, the adapter, the factory |
| `DataTypePreferences.java` (the record's lock), `Preferences.java`, `Defaults.java` (auto backup) | `app/src/main/java/com/zegoggles/smssync/preferences/` | 2.4; the test's set-up |
| `ImapConnection.java`, `ImapStore.java`, `ImapResponseParser.java`, `RemoteStore.java` (full); `ImapFolder.java` (open, close, append, the id search, the error handler; for A3 again `:86-176` and `:201-206`); for A3 again `ImapResponseParser.java:364-376` and `ImapConnection.java:99-112`, `:383-408`; `DefaultTrustedSocketFactory.java`, `Message.java` (parts); `NOTICE` | `k9mail-vendored/` | The library |
| `BackupsWaitTest.kt`, `BackupTurnFixtures.kt`, `RefusedAppendTest.kt`, `ScriptedImapServer.kt`, `LateVisibleSmsFixtures.kt`, `RetryCapFixtures.kt`, `WorkerLogs.kt` (full; for A3 `BackupTurnFixtures.kt` and `RetryCapFixtures.kt:15-51` again); `BackupWorkerCancelledRunTest.kt`, `BackupWorkerRetryCapTest.kt`, `BackupWorkerLoopCancellationTest.kt` (searched) | `app/src/test/java/com/zegoggles/smssync/` | What the new tests build on; what could turn red |
| `app/build.gradle` (dependencies, compiler flags, coverage), `k9mail-vendored/build.gradle` | the repository | The build, the gate |
| Class files of work-runtime 2.9.1 (`Processor`, `WorkerWrapper`, `CoroutineWorker`) | the build's dependency cache | 2.3 |

## Verdict

**PASS,** for a build that starts after CR-023's first part and CR-024 are implemented, which they are at `1286951b` (start condition C2, checked for Amendment A4); rulings 208 to 215 have settled every scope concern and every finding of the plan gates' first round (C3; the section of Amendment A3 says where each is taken, and which two are declined and why). The defect's cause is traced call by call, its read side is reproduced on the library's own class files, and the cure's mechanisms are run in models. Every criterion has a test that fails first, a reading or a named decision. **Neither AC-1 nor AC-2 is met in full, and the plan, the planned comments and the contracts say the same about where:** AC-1 for a thread that waits in a read or a TLS handshake, or in a write on an unencrypted connection, not for a write that is blocked on an encrypted one; AC-2 where each read of the answer returns, not "whatever the server sends". Amendment A2 changes comments and words: six files, the test class, the tool and fourteen injected states have new blobs, and no statement changed. No test of the app has run: the red run is the first trial of the new class, and every row of section 9 that says stop is a stop.

## Phase Completion Report
---
story_id: "BUG-049"
phase: "planning"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/BUG-049/plan.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "Amendment A4 after CR-024 (implemented at 1286951b) and ruling 215: words and one comment. The helper's comment (E-17) now says of a read behind a full send buffer what the contracts say: it ends by its 120 s, and what follows depends on the kind of TLS socket. Corrected in words: where a cancel during an upload comes from (not every arriving SMS; the content trigger is a periodic request of 15 minutes); when a second copy can arise (the rest of the loop's pass in flight lasts longer than the grace of 2 s, counted from the cancel, and the close falls between the upload's last byte and the return of its call); the state without a cancel, run for this amendment in a probe on two desktop TLS implementations (the run's thread stays in the library's own close; a later close by the app does not end it). New blobs for WorkerCancellation.kt, the tool and four injected states; everything else unmoved. 10 tests, 1116 in all; 16 injections and 3 run again; 23 Gradle runs in two sessions. Start condition C2 answers on the documents at 1286951b. No test of the app was run; nothing was run on Android. AC-1 and AC-2 are not met in full and the plan says where."
---
