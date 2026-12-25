---
type: bug
status: planned
sprint: '025'
artifact_type: bug
severity: medium
priority: medium
complexity: medium
parallel_eligible: true
iteration: 1
requirements: []
design_docs: []
integration_contracts:
  - CNTR-MODERNIZATION-004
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
updated_at: '2026-12-24T20:31:04.790Z'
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
- **AC-5:** The wording of limit 1 in story U-086's text and of the contract's accepted limit (CNTR-MODERNIZATION-004, Rule 9) is corrected by a change record to what the fix makes true.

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

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

Raised on 2026-12-24 from the security review of story U-086. The owner has not yet said when it is to be fixed.

### Addendum of 2026-12-25 (from the close of story U-085)

For the planner: `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` has the blob `2d479c4dfea36440e6fa84eff57e4faa7d973400` since U-085 (3 lines added, 5 removed: the first-run marker is now written by `DataTypePreferences.markFirstRunDone()`, `:310`); the lines below `:309` moved up by two, nothing else changed. Line references in this record that point below that place are to be read again.
