---
type: bug
status: done
sprint: '025'
artifact_type: bug
severity: medium
priority: medium
complexity: medium
parallel_eligible: true
iteration: 1
requirements: []
design_docs:
  - DES-MODERNIZATION-005
  - DES-MODERNIZATION-009
integration_contracts:
  - CNTR-MODERNIZATION-004
  - CNTR-MODERNIZATION-007
dependencies: []
related_items:
  - U-086
  - U-074
platforms: []
tags: []
id: BUG-049
title: One hung network call stops all later backups until the app's process ends
domain: build
origin: code-review
updated_at: '2026-12-26T05:03:52.128Z'
resolution: done
updated_date: 2026-12-26
---

# BUG-049: One Hung Network Call Stops All Later Backups Until the App's Process Ends

## Description

Since story U-086, one lock for the whole process stands around the work of a backup run: a second backup waits until the first has returned. The lock is given back only when the run that holds it returns. **A run whose thread is blocked in a network call does not return when it is cancelled**: cancelling a coroutine does not interrupt a thread that sits in a socket read or write. So a backup that hangs in the mail library keeps the turn, and every later backup of every type (incoming, regular, started by the `BACKUP` broadcast, manual) waits behind it **until the app's process ends**.

Before U-086 each type could hang separately, and a new start ran beside the hung one, so the app recovered at the next trigger once the server or the network was sound again. Now it does not recover by itself. Nothing is lost: the messages stay on the phone and the watermark does not move. But the failure is silent for automatic backups, and after "Stop" the screen says "Canceled" while the next manual backup shows "Waiting for another backup to finish…".

Story U-086 states this as its limit 1 and the owner's decisions and ruling 182 accept it for that story. **The limit is worded too favourably there:** it says reads end after 120 s. The 120 s apply to each single read from the socket, not to a server command; a server (or someone on the network path) that sends a byte or an untagged response before each 120 s is up keeps the mail library's read loops going without end. Writes have no limit at all, as the story says.

Found by reading in the security review of story U-086 (finding S-1, Medium); the lines were confirmed by the orchestrator. **Not reproduced.**

## Steps to Reproduce

Not reproduced. By reading, a test double would show it: a transport whose upload blocks its thread (not a suspension) and ignores cancellation; start a backup, cancel it, start a second one: the second waits until the first thread is released.

On a device it needs a mail server or a network path that accepts the connection and then stops reading, or answers a command with a trickle of untagged responses.

## Expected Behavior

A backup that is cancelled, stopped by the system or stuck on the network gives the turn back within a bounded time, so that the next backup runs without the owner having to end the app.

## Actual Behavior

The turn stays taken until the blocked call returns by itself or the process ends:

| Case | Effect |
|------|--------|
| Automatic run or one started by the broadcast | Android's limit of about ten minutes cancels the job; the blocked thread keeps the turn |
| Manual run with an accepted foreground request | WorkManager ignores the system's stop, and the foreground service keeps the process alive |
| "Stop" on the screen | The screen says "Canceled"; the turn stays taken; the next manual backup shows the waiting state |
| End of the process (force stop, restart of the phone, Android ending the app) | Always frees the turn |

A plain network fault normally ends by itself after roughly fifteen minutes, when the operating system gives up on the connection (general knowledge, not measured here).

## Evidence

At the commit that closes story U-086:

- `app/src/main/java/com/zegoggles/smssync/service/BackupTurn.kt`: the turn is given back in a `finally` around the work; that `finally` runs only when the work's call returns.
- `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt`: the one call of `BackupTurn.take`; the upload inside it calls the mail library on the worker's thread.
- `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapConnection.java:229`: `socket.setSoTimeout(socketReadTimeout)`: a limit for each read (`RemoteStore.SOCKET_READ_TIMEOUT = 120000`), not for a command; `:744-763` (`readContinuationResponse`) and `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java:1181-1194` (the append loop) read responses in loops with no total limit. No write limit is set anywhere.
- `sdlc/artifacts/build/sprints/sprint-025/U-086/review-security.md`, finding S-1 and question 2 ("No path found where a bug keeps it … What remains is a blocked call").

## Acceptance Criteria

- **AC-1:** When a backup run is cancelled (by "Stop", by a replacing request or by the system) while its thread is blocked in a call of the mail library, the turn is free again within a stated bound (the planner proposes the figure; a few seconds is the aim), shown by a test with a transport that blocks its thread until its connection is closed.
- **AC-2:** A single server command cannot keep a run for longer than a stated total time, whatever the server sends meanwhile; shown by a test with a server double that trickles untagged responses.
- **AC-3:** A run ended under AC-1 or AC-2 ends as a cancelled or failed run as today's rules say (story U-074's rule for a cancelled run; story U-081's retry cap): nothing counts as backed up that was not stored, and the watermark and the record stay right (stories U-082 and U-084).
- **AC-4:** The next backup in line is served after the bound, shown in the same tests.
- **AC-5:** The wording of limit 1 in story U-086's text and of the contract's accepted limit (CNTR-MODERNIZATION-004, Rule 9) is corrected by a change record to what the fix makes true. The record is CR-023; CR-024 corrects its texts after the first round of the plan gates (rulings 213 to 215) and is applied before their second round. The first part of CR-023 is applied before the plan gates: it also adds the operation `close()` and a Rule 7 to CNTR-MODERNIZATION-007 (version 4) and corrects DES-MODERNIZATION-005 and DES-MODERNIZATION-009. Its close-out edits are applied when this record closes, under the conditions stated there.

### Integration Criteria (if fix modifies component boundaries)

- **IC-1:** If the fix changes the vendored mail library, the change is the smallest that does it, is listed with the other local changes of that module, and is kept in mind for the later move to the current mail libraries (decision appendix, the feasibility analysis).

## Impact Analysis

- **Who is affected:** the owner, when the mail server or the network hangs in the middle of a backup. Automatic backups then stop silently until the app's process ends; Android ends an idle app's process sooner or later, which is why this is not higher.
- **What is lost:** nothing; backups are late. The messages stay on the phone and are taken by the next backup that runs.
- **Who can cause it on purpose:** the mail server, or someone on the network path who can hold a connection open without breaking its encryption. For the owner's mail provider that is not a realistic attacker.
- **Why medium:** silent, and new with U-086 in this form; bounded by the process's life and, for a plain network fault, by the operating system's own time limit.
- **Until it is fixed, the owner's remedy:** force-stop the app (Android's app settings), open it and back up again.

## Suggested Approach

Two parts, to be judged by the planner:

1. **Close the connection when the run is cancelled.** The worker registers a cancellation handler for its turn that closes the transport's socket; the blocked call then fails with an I/O error, the thread unwinds, and the `finally` gives the turn back. The run's result is decided by the cancellation, not by that I/O error (story U-074's rule).
2. **A total time limit for each server command**, so that a run that nobody cancels cannot hang for ever either.

The second touches the vendored mail library; the first may be possible from the app's side alone (the transport's `close`).

## Affected Code

- `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` and the transport it uses (`app/src/main/java/com/zegoggles/smssync/mail/`)
- `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapConnection.java`, `ImapFolder.java` (if a total limit per command is set there)
- Tests beside `app/src/test/java/com/zegoggles/smssync/service/BackupsWaitTest.kt` and its fixtures

## Existing Behavior to Preserve

- Everything story U-086 built: one backup at a time, the order of arrival, the cancellable wait, the waiting state.
- A cancelled run's rules (story U-074), the retry cap (story U-081), the rules for the watermark and the record (stories U-082 and U-084).
- A restore is outside the lock and is not changed by this record, though the same mail library calls can hang there (the planner says whether a restore gets the same cure or a note).

## Verification Steps

- The tests of AC-1 to AC-4, each seen failing against the code before the fix.
- A device check is not possible without a server that misbehaves on purpose; the record of the fix says so.

## Root Cause Analysis

A coroutine's cancellation is cooperative; the mail library is blocking code with a time limit per read only. Before U-086 a hung run harmed only itself. The lock makes every later run depend on the hung one's return.

## Technical Context

- kotlinx-coroutines 1.7.3; WorkManager 2.9.1 ignores the system's stop for a worker in the foreground (read by U-086's depth check).
- The same blocked thread also keeps U-084's record lock if it is held at that moment (the planner checks).
- The later move to the current mail libraries may bring time limits of its own; this record should not wait for it.

## Supporting Documentation

- `sdlc/artifacts/build/sprints/sprint-025/U-086/review-security.md` (S-1)
- `sdlc/artifacts/build/sprints/sprint-025/U-086/expert-depth-check.md` (points 3 and 4: starvation; "a write has no limit in the mail library")
- Story U-086, limit 1; CNTR-MODERNIZATION-004 version 6, Rule 9 ("Accepted limit")
- Decision appendix, the Record that closes story U-086

## Implementation Notes
<!-- Added by agents during build -->

**The product owner's decision, 2026-12-24 (PO-S; decision appendix, Record 84): "This sprint, before U-073".** This record is fixed as a work item of its own in sprint 025, wave 17 (plan Revision 7), after story U-085 and before story U-073, and not together with BUG-051. Its line references are those of the commit that closes story U-086; BUG-051 (in `ImapFolder.appendMessages`) and U-085 (in `BackupWorker.kt`) run before it, so its planner reads the lines again.

**Added by the orchestrator on 2026-12-24 (BUG-051 closed, commit `2098f2e0`; its security review SR-4, SR-5 and code review O-1 to O-3; depth check C-5): neighbours in the same module for this record's planner.**

- **A failed size calculation announces a message of size 0.** `Message.calculateSize()` logs and returns 0 after a read error (`k9mail-vendored/…/Message.java:198-212`); `appendMessages` then announces a literal of 0 bytes. If the text is sent after all, the server reads it as commands, and an `OK` to the empty message would count as stored. Unverified beyond reading. A failed size calculation should be a failed upload. Decide here or raise a record of its own.
- **Connections are not closed at the end of a run.** `K9MailTransport` closes folders but not the store's pooled connections (`K9MailTransport.java:447-457`, `ImapStore.java:342-369`): up to two connections per attempt stay logged in until the server drops them; with the retries of a refused or failed run that is up to ten. Calling `closePooledConnections()` after `closeFolders()` is the reviewers' proposal. It belongs with this record's cure "close the connection when the run is cancelled".
- **A connection lost during the search for a new message's id** leaves the folder with a closed connection; using it again would throw an unchecked exception (`ImapFolder.java:1285-1287`). The app does not reach this today; the follow-up of BUG-051 that goes on with other kinds after a refusal could.
- **Since BUG-051 a refused upload throws and returns:** it never holds the one-backup lock, and the lock is free between retries (security review of BUG-051). The start state for this record is commit `2098f2e0`: `ImapFolder.appendMessages` has six lines more; 1073 tests.

**Orchestrator note, 2026-12-25: the plan's scope concerns are ruled (ruling 208), before the change record and the plan gates.** The plan (`BUG-049/plan.md`, blob `8ae594d5…`) builds both parts of the Suggested Approach: the worker closes each mail transport it made, at the end of its work and at once when its job is cancelled (a new operation `close()` at the port; `ImapStore.abortConnections()` in the vendored library), and the server's answer to one command has a limit of 300 s counted from the last byte the app sent.

**Ruling 208 (orchestrator), each as the plan recommends:**
- **SC-1 (a):** both parts are built, with 123 added lines in two files of the vendored library, listed in its `NOTICE` (IC-1). The close cannot be built from outside the library, and the limit has one place in it.
- **SC-2 (a):** a write that the server does not take keeps no limit of its own. It is a stated limit of this fix (the corrected contract says so) and gets a low bug record at the close. After the fix such a write ends when the run is cancelled; AC-2 is met for what the server sends, and the record of the fix says that it is not met for a write.
- **SC-3 (a):** 300 s, for a backup and a restore alike (the limit lives in the shared library). The owner is told: a difference shows only if an answer takes more than five minutes; then the run ends, is tried again as a failed run is, and shows "Error" after the retries instead of waiting.
- **SC-4 (a):** `close()` is a new operation of the port with a default that does nothing (CNTR-MODERNIZATION-007 to version 4, by the change record).
- **SC-5 (a):** a `MailException` in a backup whose job is cancelled ends the run as a cancellation: story U-074's rule ("the state of the job decides") applied to the one typed exception that a cancel now causes. By the change record (CNTR-MODERNIZATION-004, Error Handling).
- **SC-6 (a):** a restore gets the answer limit through the library but no close at a cancel or at its end: nobody waits behind a restore. A low bug record at the close.
- **SC-7:** the neighbours of the notes above: (a) a failed size calculation that announces 0 bytes: a low bug record at the close; (b) pooled connections are closed at the end of a run: **built here; story U-088's start condition 5 is answered yes;** (c) a connection lost during the search for a new message's id: handed to U-088; (d) checked true.
- **SC-8 (a):** a cancel during a TCP connect waits out the rest of the connect's 30 s; the cheaper cure goes into the record of SC-2.
- **SC-9:** calls outside the mail library (token refresh, calendar, contacts, the phone's providers) keep the turn while they block; the corrected Rule 9 keeps this as the accepted limit.

None of these is the product owner's to decide: no screen, text or setting changes, and the figure of SC-3 replaces a wait without end. The owner is told of SC-2 and SC-3.

**Orchestrator note, 2026-12-25, later: rulings 209 and 210, after the change record CR-023 was drafted and the plan was amended (Amendment A1, plan blob `34fe27a2…`).** The analyst who wrote CR-023 found three statements of the plan that said more than was shown; the planner then ran them on loopback (the JDK's TLS and Conscrypt's desktop build; nothing on Android, nothing through the app) and confirmed all three, and found a fourth that goes against ruling 208's own words.

**Ruling 209 (orchestrator):**
1. **The answer limit of 300 s does not bound a read that is under way on an encrypted connection** (the app's default): one read of the stream lasts until a whole TLS record has arrived, and bytes that arrive one at a time keep it (run: a read with a time-out of 1 s stayed blocked for about 20 s). It is a stated known gap of the limit. AC-2 is reported as met for a server that sends whole responses, on a connection of any kind, and not "whatever the server sends". "420 s" holds for an unencrypted connection only.
2. **A server that repeats its request to go on** makes the library send the message's text again, and each write starts the 300 s anew (run: twenty repeats, twenty sends, a normal return). A stated known gap; only the server can do it; `ImapFolder.java` stays untouched.
3. **A restore at the limit:** if the limit ends the check of the settings, the opening of the folder or the list of messages, the restore is tried again and then fails. If it ends the body of one message, that message is not restored, **every later message of the same folder fails at once** (the library has closed the folder and nothing reopens it), messages of the other kind go on, and the restore ends as a success with a smaller count (traced; the library's part run). Stated in the contract; a restore is not changed by this item (ruling 208, SC-6, stands). **This corrects the words of ruling 208, SC-3,** which said that such a restore "ends, is tried again … and shows Error".
4. The bound of 5 s, the two of three catch sites, the host-name lookup and the adapter's pause of up to 8 s: as the change record words them.

**Ruling 210 (orchestrator), on the plan's new scope concern SC-10: (a).** **A cancel does not end a write that is blocked on an encrypted connection** (run on both TLS implementations: the close itself had not returned after 5 s; a blocked read and a handshake in flight ended in 1 to 5 ms). The library holds only the TLS socket, and its close waits for the writer. So AC-1 is met for a thread that waits in a read or a TLS handshake, and **not** for a blocked write on an encrypted connection: there "Stop" and Android's stop of a job still leave the turn taken until the write ends by itself (for a plain network fault when the operating system gives up on the connection; with a peer that keeps the connection alive without reading, not before the process ends), as before this fix. It is a stated limit of Rule 9 and Rule 7. **This corrects ruling 208, SC-2,** which said that such a write "ends when the run is cancelled". The cure (connect a plain socket first, lay TLS over it, and close the plain socket at a cancel) changes how every encrypted connection of the app is made and has no test in the app without an encrypted scripted server; it is not built here and goes into the bug record of the close for a watchdog, which must close the plain socket under the TLS layer (this corrects ruling 209 (1) as first sent to the planner). The owner is told, and can ask for the cure in this item instead; that would be a second amendment of the plan before the build.

**Orchestrator note, 2026-12-25, third: ruling 211, after the first review pass of CR-023 (FAIL on three Blockers, all in words; the mechanics of the record hold).**

**Ruling 211 (orchestrator):**
1. **Ruling 209 (3) said too much in one point.** After the limit has ended the body of one message in a restore, every later message of the same folder fails as well, but "at once" only while the server still answers: each later message first asks the folder whether it is open, which sends a `NOOP` on a pooled connection or opens a new one. With a server that has stopped answering, each later message waits again for its own time limit before it fails. Read by the reviewer in the library, run by nobody. The contract says exactly this; the bug record for a restore (ruling 208, SC-6) takes it.
2. **The reviewer's Blockers B-1 and B-3 and its nine Shoulds are taken as written:** the reason why an interrupted append is not a confirmed one (the `OK` may have been read when the search for the new message's id fails; the duty and the outcome stand); story U-086's limit 1 also names the host-name lookup and the adapter's pause; "has used" instead of "has created"; "of that transport"; the typed catches that keep their mapping in a cancelled backup (`XOAuth2FailedException`, a failed token refresh); the close at the end of a run as an accepted limit; the owner's remedy (force-stop) stated wherever a limit ends only with the process; the TLS handshake has no limit of its own, and a compressed connection is outside the 420 s; the evidence named exactly (encrypted from the start, not STARTTLS; one kind of Conscrypt socket; the second-pass test uses doubles; the tests set 0.5 s and 3 s, the default of 300 s is read).
3. The author's four remarks on rulings 209 and 210 and on the amended plan, with the reviewer's additions, go to the planner as a second text amendment.

**Orchestrator note, 2026-12-25, fourth: ruling 212, after the second review pass of CR-023 (PASS; no Blocker stands; five further Shoulds and five Coulds).**

**Ruling 212 (orchestrator):** (1) The reviewer's Shoulds 22 to 25 and Coulds 27 to 31 are taken by the record's author in a last round of words. (2) **Should 26: the javadoc the plan writes for the port's new operation (its edit E-13) and the comment of the helper (E-17) are corrected before the plan gates, by a second amendment of the plan,** so that they say what Rule 7 of CNTR-MODERNIZATION-007 says: which calls a close ends (a read or a TLS handshake, or a write on an unencrypted connection; not a write blocked on an encrypted one) and which transports are closed (each one the run has used). New code does not go in with a comment that the approved contract contradicts. The plan's blobs for these files, and the injected states made from them, are computed again. (3) The author's four remarks and the reviewer's additions to them are taken into the same amendment.

**Orchestrator note, 2026-12-25, fifth: the plan has Amendment A2 (blob `016bfb58…`; tool `35939554…`).** Fifteen comments of the planned code and of the test class now say what Rule 7 of CNTR-MODERNIZATION-007 and Rule 9 of CNTR-MODERNIZATION-004 say; no statement of code changed; 7 tests, 13 injections and 3 run again, 20 Gradle runs, as before. **The figure in ruling 208 (SC-1) is now 136 added lines in the vendored library, not 123:** thirteen more lines of comment.

**Orchestrator note, 2026-12-25, sixth: the plan gates' first round, and ruling 213.** All three gates ended FAIL (`BUG-049/plan-review.md`, `contract-verification.md`, `expert-depth-check.md`), none on the design: the plan review found every edit, blob and all sixteen expected sets right and two wrong predictions of the coverage step; the contract verification found one sentence of the contract untrue of the planned code; the depth check forced 30,000 race runs without a connection left open, a hang or an unexpected exception, and refuted one sentence by a run.

**Ruling 213 (orchestrator):**
1. **Contract verification, B-1** (after `close()`, a second upload to a folder that was open throws an unchecked `IllegalStateException` across the port, against Rule 7's "every later operation that needs the server fails with a `MailException`"): **cured in the code,** by the few lines in `ImapConnection.open()` that ask the abort flag first. The contract's sentence stays as it is and becomes true. A simple promise that the code keeps is better than a sentence with an exception.
2. **Plan review, B-1 and B-2** (the coverage step's expected lines at the start; the one new line that only a cancelled run reaches, which the coverage tool reports as missed): the expectations are corrected; for B-2 **an eighth test** (the second pass fails while the run is not cancelled, and keeps its mapping), unless the planner shows a reason against it; the check for newly missed lines also runs right after the fix (run 3).
3. **Depth check, M-1** (a close does not free a thread that waits in a read while the connection's send buffer is full: the closing alert is written before the socket is closed; run: the run's thread ended 117.5 s after the close began, by the read's own limit of 120 s; the closing thread stayed): **a stated limit,** bounded by the 120 s of a read, joined to limit (1); the six planned texts and the two contracts say so.
4. **Depth check, S-1** (a cancel would now cut an upload between its last byte and the server's confirmation, where a run spends most of its time; the server has the message, the app records nothing, and the next backup uploads it again; an SMS that arrives while an automatic backup uploads cancels that backup, so this would be a usual event and not a rare one): **taken, and built: the close at a cancel first gives the work a short time to end by itself** (the planner proposes the figure so that the bound of 5 s for a read or a handshake stands), so that with a server that answers the upload in flight ends as before the fix, its result is recorded, and the run stops at the loop's next check. A test shows it and an injection proves the test. A second copy then needs a server that takes longer than that time to confirm; the texts say so.
5. **Depth check, S-2: one more step in the orchestrator's device check:** a manual backup of thirty SMS is stopped during its upload; the log is read for the close and the cancelled run within the bound, the next backup must end in "Done", and the count is compared with the SMS sent. It is the only step that shows the cure's base on Android.
6. The other Shoulds are taken: the answer limit also watches `skip`; known gap 8 names the XOAUTH2 login; the duties of Rule 7 that nothing shows get a test or stand in "What was shown"; the kind of socket Android makes at each level; the picture of the closing thread that stays; the words on a slow machine; `abortConnections()` closes every connection even if one close throws.
7. **The two contracts are corrected by a further change record (CR-024) before the gates' second round;** CR-023's close-out table is corrected with it where a count moves.

**Orchestrator note, 2026-12-25, seventh: the plan has Amendment A3 (blob `a2173d5f…`), and ruling 214.** A3 builds ruling 213: `ImapConnection.open()` asks the abort flag first; the close at a cancel comes after a grace of 2 s in which the run's work may end by itself (the 5 s of the bound are now the grace, the close, and room); the answer limit also watches `skip`; `abortConnections()` closes every connection also if one close throws. Ten tests (eight fail first, two guards), 1116 in all; sixteen injections and three run again; 23 Gradle runs in two sessions.

**Ruling 214 (orchestrator):** (1) The grace is 2 s, as the planner proposes; how long the owner's mail server takes to confirm an upload is first seen in the device step of ruling 213 (5). (2) **No version step in CR-024:** versions 7 and 4 of the two contracts state a target that no code has reached yet; CR-024 corrects them in place, with a line in each changelog. (3) CR-023's close-out table is corrected by a dated addition in CR-023 (its words on search 6, the number of tests, the rulings and the amendment it names, and four new searches); no count of its searches moves.

**Orchestrator note, 2026-12-25, eighth: ruling 215, after the review of CR-024 (FAIL on one Blocker in words; the mechanics hold).**

**Ruling 215 (orchestrator):**
1. **Ruling 213 (4) gave a wrong reason, and it is corrected.** It said that an SMS which arrives while an automatic backup uploads cancels that backup, so that a cancel during an upload would be a usual event. Read by the orchestrator in `scheduler/WorkManagerScheduler.kt` and `worker/BackupTriggerWorker.kt`: a change of the phone's messages fires the content trigger, which is a periodic request of 15 minutes and enqueues one delayed `INCOMING` backup with `REPLACE`; it does not reach a running backup with every SMS. A cancel during an upload comes from "Stop", from a new start of the same kind, from the system's stop of a long run, or from the trigger firing again while an `INCOMING` backup still runs. It is an ordinary event, but not a frequent one. **The grace of 2 s stays:** it costs nothing where the server answers.
2. **What a second copy after a cancel needs (the reviewer's Blocker):** not a slow server. The 2 s run from the cancel, and what must end in them is the rest of the loop's pass in flight: reading and converting the message, opening its folder (for the first message of a run two logins and a `SELECT`), the upload and its confirmation; there is no check for a cancel between the head of the loop and the upload. A second copy arises when that rest lasts longer than 2 s **and** the close then lands between the upload's last byte and its confirmation: a large message on a slow uplink, or the first message of a run, can do it. Reasoned from the planned code; run by nobody. The contracts say exactly this. A check for a cancel right before the upload, or a longer grace, would narrow it further; both go into the bug record of the close, and the device step of ruling 213 (5) shows first how long a pass lasts on the owner's server.
3. **The reviewer's Shoulds are taken:** the bound of 120 s for a read behind a full send buffer is conditioned in the sentence that states it (shown with Conscrypt's engine socket; with the JDK's TLS the run's thread had not ended after 131 s); **the same state without a cancel** (a read that times out behind a full send buffer is followed by the library's own close on the run's thread, which waits and keeps the turn; a later cancel does not help; as at HEAD, not new with the fix; reasoned, run by nobody) is stated under "Without a cancel" as reasoned, and the depth check is asked to run it at the gates' second round; the planner's third probe is cited whole (with the server gone after a cut by the limit, a third upload still throws an unchecked exception across the port: Error Handling says so); "a change of meaning for the user" compares with today's app: a cancel can now leave a second copy, which it could not before.

**Orchestrator note, 2026-12-25, ninth: the plan has Amendment A4 (blob `eb67d59e…`; tool `0c75d813…`), and ruling 216.** Words and one planned comment; no statement of code, test, injection or step changed; ten tests, sixteen injections and three run again, 23 Gradle runs, as in A3. The planner ran the state that the contracts give as reasoned: **without a cancel, a read that times out behind a full send buffer is followed by the library's own close on the run's thread, and that close waited** (both desktop TLS implementations, through the mail library, on loopback; a later close by the app ended nothing; the thread returned when the server dropped the connection). The planner also read how many logins a first message costs: two new connections with two logins, a `STATUS`, a `NOOP` and the `SELECT`, then the upload.

**Ruling 216 (orchestrator):** the words "reasoned …, run by nobody" for that state in limit (6) of CNTR-MODERNIZATION-004 and known gap 6 of CNTR-MODERNIZATION-007 are corrected to what the planner's probe ran, **at the close, by a further close-out edit added to CR-023 in a dated addition** (as CR-022 was given two at U-085's close). It is no start condition of the build: the sentence says less than is known, not more.

**Orchestrator note, 2026-12-25, tenth: all three plan gates passed at their second round (plan blob `eb67d59e…`), and ruling 217.** Plan review: PASS, no Blocker and no Should; all twenty expected sets derived independently and equal; the library raced again on the amended code (9,500 rounds, nothing left open). Contract verification: PASS; all thirteen close-out searches counted in a clone; one Should (a third unchecked exception across the port in a restore, as at HEAD). Depth check: PASS with recommendations (0 must, 2 should); 23,000 further race runs on the code as now planned without a connection left open, a hang or an unexpected exception class; the planned helper run around the mail library: confirmations after 0.3, 1 and 1.9 s recorded, after 2.1 s and never cut at 2.0 s, no thread or latch left; the state without a cancel seen as the planner saw it, and the same at HEAD.

**The depth check's model of second copies** (cancels at random moments of a whole run; the server has the whole text of a message the run did not record; a model with assumed delays on unencrypted connections, not the worker itself): without a grace about a third of the cancels; with the grace of 2 s none of 400 on a fast link, 32 of 400 on a mobile-like link and 13 of 200 on a poor one, **every one of them from a cancel in the pass of a run's first message** and none from a later pass; with the grace and a check for a cancel right before the upload none on either.

**Ruling 217 (orchestrator):** (1) The build starts on the plan as it stands; rulings 216 and 217 are no start conditions. (2) **The check for a cancel right before the upload is not built in this item.** It goes into a bug record at the close with the depth check's figures and its cheaper form (two lines in `backupCursors`: open the folder, ask for a cancel, then call the function as it stands), and **the product owner is asked when it is to be built**; story U-088, which changes the same loop, is the natural place. Until then a "Stop" during the first message of a backup can leave that one message twice in the mail account. (3) The device check gains a step 5b (thirty more SMS, "Backup", "Stop" before the count shows 1): a tap at a count of 3 falls in a later pass, which ends inside the grace, so only 5b can show on Android that a close ends a read. A second copy of one test SMS is possible there and is recorded, not repeated away. (4) The contract verification's Should (a third unchecked exception across the port, in a restore) gets its clause in the contract's Error Handling with the close-out's dated addition (ruling 216) and goes into the restore's bug record. (5) If injection M-14 is not caught because the close lost its room of half a second against the scripted server's reply on a loaded machine, that is the decision table's stop; the orchestrator then rules on a repeat.

**Orchestrator note, 2026-12-25, eleventh: the build stopped at its third Gradle run, and ruling 218.** Session 1: the start state and the baseline as planned (1106 tests, 0 failures, 2 skipped); the red run exactly as planned (ten tests, the eight expected failures with the planned messages, both guards passed); the fix applied with every blob as planned. **The whole suite on the fix: 1116 tests, 1 failure, 2 skipped: all ten new tests passed; the failure is in an existing test that uses no transport, worker or socket,** `AuthPreferencesTest.u035_oauth2User_notLoggedOut_tokensAvailableAfterMigration` (expected the migrated token, read nothing). The developer stopped at the decision table's row D2 and repeated nothing.

**Ruling 218 (orchestrator):**
1. **The failure is judged a timing fault of that existing test, by reading; not proven.** The test resets the process-wide `CredentialMigrationGate` and starts its own migration, and a second thread reads behind the gate. The app's own start-up (`App.onCreate()`, which Robolectric runs for each test) also migrates on a background thread and signals the same gate. If that signal comes after the test's reset, the gate opens before the test's migration has ended and the reader finds nothing. None of the changed files is in that path. Ruling 164 (Record 54's time) already records that the tests of this gate vary with thread timing. Whether the new test class, which ran in another test process at the same time, made the window wider on this machine is not known.
2. **The suite of step I2 is run once more on the unchanged tree.** If it gives 1116 tests, 0 failures, 2 skipped, the build goes on from there; the first run stays in the log and the evidence as it happened. If the same test or any other fails, the session stops again.
3. For the rest of this build: a failure of exactly this test, with exactly this message, in a run of the whole suite is "not conclusive: known timing fault of an existing test" and has one repeat; a second failure in the same step is a stop. It is never part of an injection's verdict.
4. After a Gradle run whose test task failed, the plan's coverage and `newmissed` lines are not run (there is no coverage report, and they would write tracebacks with machine paths and a false "none"); the developer's move of the four void files out of the repository stands.
5. The test's race gets a record at the close (a test debt: BUG-039, a new item), with a count of how often it showed in this build.

**Orchestrator note, 2026-12-25, twelfth: the build ended, and ruling 219 for the close.** Code `0846512f`: ten new tests (eight failed first), 1116 in all, 0 failures, 2 skipped; nineteen injection runs, all detected; code review, security review and QA: PASS; QA's own gate run executed the tests (1116, 0, 2). The existing test of ruling 218 failed in 1 of 5 runs of the whole suite. Device (`BUG-049/evidence/device-check.txt`): regression observed over the owner's encrypted connection; a manual backup stopped at its third message and three times in or before its first message ended as a cancellation within a second or two of the tap, **each time without a cut, so that a close ends a read on Android's TLS was not run**; measured: the pass of a backup's first message lasted 2.1 to 3.0 s (ten backups), longer than the grace of 2 s; later messages 0.4 to 1.0 s.

**Ruling 219 (orchestrator), for the close:**
1. **Four bug records, all low and not placed:** BUG-056 (no watchdog: a write blocked on an encrypted connection, a read behind a full send buffer with and without a cancel, a connect, a TLS record that trickles, a repeated go-ahead; the cure with a plain socket under the TLS layer; the closing threads that stay are neither counted nor logged; the two unguarded places of the helper); BUG-057 (a cancel during the first message of a backup can leave a second copy: the check for a cancel right before the upload, with the depth check's figures and the device's measurement; a loop of replacing starts by another app; an upload longer than the time Android gives a job; a search after an upload that takes longer than the limit on a server that names no id); BUG-058 (a restore closes no connection and what it does at a time limit; unchecked exceptions across the port in a restore); BUG-059 (a failed size calculation announces an upload of 0 bytes).
2. **The same-date gap (security review, S-3; QA):** an MMS or a call-log entry whose upload is cut, and which has the date of the one stored before it, is never taken again (the queries ask for a later date: BUG-052). Before this item a cancel never made an upload in flight fail; now it can, after the grace. It is accepted as a part of BUG-052's gap, which gets an addendum; the two contract sentences that say "a later backup uploads it again" get the clause at the close-out. SMS are not affected (the look-back takes them).
3. **The contracts at the close-out (CR-023's dated addition, further close-out edits):** the state without a cancel as run by the planner's and the depth check's probes (ruling 216); a third unchecked exception across the port (ruling 217 (4)); the same-date clause (2); a server that works on a search for more than 300 s while it sends progress lines (code review, W-5); what the device check saw and did not see, in place of "nothing had been run on Android"; who on the path can do what where the contracts do not tell a delay from a forged segment (security review's table), if it can be said shortly. Written by the change record's author and reviewed once before it is applied.
4. **Story U-089** gets the hand-over that a backup which is stopped by the system at every attempt now ends as a cancellation each time and is counted by nothing (security review, S-2), with the wider class the review names. **Stories U-088 and U-089:** Kotlin's delegation does not forward the port's default `close()` (code review, W-1); every transport is used inside `closingTransport`. **Story U-073:** the three properties of the coroutine library that the helper relies on are run again on the new versions.
5. **The test of ruling 218** becomes item 11 of BUG-039 (a test debt), with the code review's two cures.
6. **The product owner is asked** when BUG-057's check before the upload is built (ruling 217 (2)); the recommendation is with story U-088. Until then, and after: the owner's remedy for a backup that hangs is to force-stop the app and back up again.

**Orchestrator note at the close (2026-12-25; ruling 220; Record 100).** Built in two developer sessions (24 Gradle runs) on the plan with Amendments A1 to A4, after two change records (CR-023, CR-024) and two rounds of plan gates; code `0846512f`. **What this item cures:** a backup whose thread waits for the mail server's reply no longer keeps the one-backup turn until the app's process ends: when the run is cancelled ("Stop", a replacing start, the system's stop of a job) and its work has not ended by itself within 2 s, its connections are closed, the call fails, the run ends as a cancellation and the next backup is served; a server that sends whole responses slowly is cut 300 s after the app's last byte; and connections are no longer left logged in after a run. **What it does not cure** stands in CNTR-MODERNIZATION-004, Rule 9 (ten accepted limits) and CNTR-MODERNIZATION-007, Rule 7 (eight known gaps), and in BUG-056: above all a write that is blocked on an encrypted connection, which a cancel does not end. **AC-1 and AC-2 are met in the parts rulings 208 to 215 name and not in full; AC-5's close-out edits are applied** (CR-023: thirty-three close-out edits in five documents; the notes of open code are gone). **Not verified:** nothing of the cure has run on TLS through the app, and on Android only this: ordinary backups work with the build, and four stopped backups ended as cancellations without a cut; that a close ends a read on Android's TLS was not run.

**The owner's advice, worded anew** (it replaces "Until it is fixed, the owner's remedy" in the Impact Analysis above): if a backup hangs, press "Stop" and start it again; that now helps when the app was waiting for the mail server's reply. If "Stop" does not free it (the next backup shows "Waiting for another backup to finish…" for more than a few seconds), the app was stuck sending, which this fix does not reach: force-stop the app in Android's app settings, open it and back up again. An automatic backup that hangs still tells nobody (story U-089). And: a "Stop" in the first second or two of a backup can leave that backup's first message twice in the mail account (BUG-057).

## Review Findings
<!-- Summarized from workspace artifacts -->

- **Plan gates** (`BUG-049/plan-review.md`, `contract-verification.md`, `expert-depth-check.md`): round one: three times FAIL, none on the design (two wrong predictions of the coverage step; one contract sentence untrue of the planned code; one sentence refuted by a run: a close does not free a reader behind a full send buffer), and the depth check's finding that a cancel would cut an upload after its last byte, which became the grace of 2 s. Round two, on Amendments A3 and A4: three times PASS. Outside the app the gates raced the library (9,500 rounds; 30,000 and 23,000 runs with a close at a random moment: no connection left open, no hang, no unexpected exception class) and ran the helper around the mail library.
- **Code review** (`BUG-049/review-code.md`): PASS, no blocker. W-1 (Kotlin's delegation does not forward the port's default `close()`): the contract's new sentence on wrappers and the hand-overs to U-088 and U-089. W-2 (the log's claims wider than their probes): the log's orchestrator addendum. W-3 (the existing test that failed once): BUG-039, item 11. W-4 (two unguarded places in the helper): BUG-056. W-5 (a search of more than 300 s with progress lines): the contract at the close-out, BUG-057 and BUG-058. Observations: the clocks are of running time (the contract); `retryCursors` never closed (U-088's addendum; BUG-035).
- **Security review** (`BUG-049/review-security.md`): PASS; no Critical or High. S-1 (Medium): nothing of the cure has run on Android or on TLS through the app; the device check produced no cut: stated in the contracts and asked of BUG-056's device step. S-2 (Medium): an automatic backup that is stopped at every attempt ends as a cancellation and is counted by nothing: U-089's addendum. S-3 (Low): a cut can lose an MMS or call-log entry with the date of the one before it: BUG-052's addendum and the contracts. S-4 (Low): a loop of replacing starts by another app can make copies: BUG-057, BUG-035. S-5 (Low): an upload longer than a job's time never completes in an automatic run: BUG-057, U-089. S-6 (Low): the closing threads that stay are not counted: BUG-056. Its table "Who can still keep the turn" found the ten limits worded accurately.
- **QA** (`BUG-049/qa-results.md`): PASS; six criteria, two of them met in part by ruling and reported so; its own executed gate run green (1116, 0, 2); all nineteen injection files compared with the plan and the log. For the close, all done: the four bug records (BUG-056 to BUG-059), ruling 218 in the decision appendix, the same-date clause, the device record's three reserves kept in the contracts' words. Its remark that the bound of 5 s was never the assertion that failed under an injection stands: the bound is asserted and observed, not proven by a fault.
- **Device** (`BUG-049/evidence/device-check.txt`): regression observed; step 5 and step 5b observed without a cut; the first message's pass measured at 2.1 to 3.0 s.
- **Change records:** CR-023 (four rounds, two review passes; a dated addition after the gates; an addition at the close with twenty-seven further close-out edits, reviewed once and corrected) and CR-024 (three rounds, two passes). In them the author and the reviewer found the plan's and the orchestrator's words too favourable or wrong eleven times; each was settled by a reading or a run.

## Notes

Raised on 2026-12-24 from the security review of story U-086. The owner has not yet said when it is to be fixed.

### Addendum of 2026-12-25 (from the close of story U-085)

For the planner: `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` has the blob `2d479c4dfea36440e6fa84eff57e4faa7d973400` since U-085 (3 lines added, 5 removed: the first-run marker is now written by `DataTypePreferences.markFirstRunDone()`, `:310`); the lines below `:309` moved up by two, nothing else changed. Line references in this record that point below that place are to be read again.
