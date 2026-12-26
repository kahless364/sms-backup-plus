---
type: bug
status: ready
artifact_type: bug
severity: low
priority: medium
complexity: medium
parallel_eligible: true
iteration: 1
requirements: []
design_docs: []
integration_contracts: []
dependencies: []
related_items:
  - BUG-049
  - BUG-057
  - BUG-058
  - U-089
  - U-086
platforms: []
tags: []
id: BUG-056
title: A backup that waits in a blocked network call is not ended by a watchdog
domain: build
origin: code-review
updated_at: '2026-12-26T05:01:15.877Z'
---

# BUG-056: A Backup That Waits in a Blocked Network Call Is Not Ended by a Watchdog

## Description

BUG-049 made a backup run close its mail connections at its end and, after a grace of 2 s, when it is cancelled. That frees the one-backup turn when the run's thread waits for the server in a read. It does not end every blocked call. What remains is stated as accepted limits (1) to (8) of CNTR-MODERNIZATION-004, Rule 9, and as known gaps 1 to 8 of CNTR-MODERNIZATION-007, Rule 7. This record gathers them, because one cure reaches most of them: a watchdog that ends a connection at a deadline by closing a plain socket under the TLS layer. The table names all eight limits (rows 1 to 8b; limit (1) is rows 1 and 2, limit (6) rows 3 and 8, limit (2) row 4, limit (3) row 5, limit (7) row 6, limit (8) row 7, limit (4) row 8a, limit (5) row 8b) and says for each what ends it today; a plain socket under the TLS layer, closed by a cancel or by a watchdog at a deadline, would end rows 1, 2, 3, 4, 6, 7, 8 and 8b; row 5 needs a lookup on a thread that can be left; row 8a needs nothing.

| # | State | What ends it today | Evidence |
|---|-------|--------------------|----------|
| 1 | **A write that is blocked on an encrypted connection** (the app's default): a cancel does not end it; the close itself waits, and so does the thread that closes | A plain network fault: when the operating system gives the connection up. A peer that keeps the connection alive without reading: not before the process ends | Run in probes outside the app on two desktop TLS implementations (the close had not returned after 5 s); not on Android |
| 2 | **A read behind a full send buffer, at a cancel:** the close writes its closing alert first and waits; the read ends by its own 120 s; with the engine kind of TLS socket the run then ends and gives its turn back, and the closing thread and its socket stay; with a TLS whose second close waits the turn stays taken | The read's 120 s; then as 1 | Run in the depth check's probe (the run's thread ended 117.5 s after the close began; with the other implementation it had not ended after 131 s) |
| 3 | **The same without a cancel:** the read times out, the library closes the connection on the run's own thread, and that close waits; a later cancel ends nothing | As 1. As before BUG-049 | Run in the planner's probe and again in the depth check's |
| 4 | A TCP connect in flight is not interrupted | Its 30 s | Read |
| 5 | A host-name lookup | The resolver's own time | Read |
| 6 | **A read under way on an encrypted or compressed connection** (the TLS handshake included) lasts until a whole record has arrived, however slowly; the answer limit of 300 s only refuses a read that would begin later | A cancel | Run in a probe (a read with a time-out of 1 s stayed blocked about 20 s while a record arrived a byte at a time) |
| 7 | **An upload whose go-ahead the server repeats** (and the same in a login by XOAUTH2): each repeat makes the library send again, and each write starts the 300 s anew | A cancel | Run in a probe for the upload; read for the login |
| 8 | A write that the server does not take has no time limit of its own | As 1 | Read |
| 8a | **The adapter's pause** between two tries to open a folder it has just created: a thread in it is not ended by a close | Up to 8 s; after a close the next try fails at once | Read. A watchdog is not needed for it |
| 8b | **The close at the end of a run,** on the run's own thread and inside the turn: if it waits (a full send buffer after a failed upload), the turn stays taken and no cancel ends it | As 1 | A second close on an idle encrypted connection returned in a millisecond in the probes; the waiting case is state 2's, seen there. A plain socket under the TLS layer would end it |
| 9 | **The closing threads that stay** (state 2): one daemon thread and one socket for each such cancel; nothing counts or logs them. By chance the state is narrow; a hostile server can aim for it, no faster than once in 120 s | The operating system, or the end of the process | Reasoned (security review of BUG-049, S-6) |
| 10 | **Two unguarded places in the helper** (`service/WorkerCancellation.kt`): if the completion handler cannot start its thread, it throws, which the coroutine library treats as an uncaught exception, and the call in flight is not ended; the wait on the latch stands outside the guard, so an interrupt of the closing thread would end the process | - | Reasoned, not run (code review of BUG-049, W-4) |

Nothing is lost in any of these: backups are late. For an automatic backup Android's stop of the job after about ten minutes cancels the run, which ends states 6 and 7; for a manual backup only "Stop" does. Where a state ends only with the process, the owner's remedy is to force-stop the app and back up again; nothing in the app does it, and an automatic backup that waits tells nobody (that silence is story U-089's and BUG-032's).

## Steps to Reproduce

Not reproduced through the app or on a device. The probes of BUG-049's planner and depth check (a scripted server on loopback behind a relay that can hold or trickle bytes; a key pair made with the JDK's `keytool`) show states 1, 2, 3, 6 and 7 through the mail library. As tests of the app they need a scripted server that speaks TLS, which `ScriptedImapServer.kt` does not.

## Expected Behavior

A backup that is cancelled, or that makes no progress for a stated time, gives the turn back within a stated bound whatever its thread waits in, and leaves no thread or socket behind.

## Actual Behavior

As the table says.

## Evidence

- `sdlc/artifacts/build/sprints/sprint-025/BUG-049/plan.md`, sections 3.4 to 3.6, 12 (hand-overs) and 13 (the probes); `expert-depth-check.md` (both rounds: the figures; "what an expert would have built differently"); `review-security.md` (the table "Who can still keep the turn"; S-6); `review-code.md` (W-4).
- CNTR-MODERNIZATION-004 version 7, Rule 9; CNTR-MODERNIZATION-007 version 4, Rule 7.
- Decision appendix, Records 97 to 100 (rulings 208 to 219).

## Acceptance Criteria

- [ ] AC-1: The planner states the design: the library connects a plain socket first and lays TLS over it, keeps the plain socket, and closes that one at an abort (run in the planner's probe: a TLS socket over a plain socket that was connected first is released 1 ms after the plain socket is closed); a deadline per command that a single scheduled task enforces by the same close; and what each costs: how every encrypted connection of the app is then made (host-name checking, the name sent in the handshake, the STARTTLS path), one more thread, and what a legitimate slow upload must not suffer.
- [ ] AC-2: A scripted server that speaks TLS exists for the tests, so that states 1, 2, 3 and 6 fail first as tests of the app.
- [ ] AC-3: Each state of the table is cured with a test that fails first, or stays a stated limit of the two contracts, by a change record before the build.
- [ ] AC-4: The closing thread cannot stay: it ends within a stated time in every state, or the thread and its socket are counted and one warning line says so.
- [ ] AC-5: The two unguarded places of the helper are guarded, each with a test.
- [ ] AC-6: Certificate and host-name checking, the protocol versions and the login paths are unchanged, shown by a test with a certificate for another host and by the device check against the owner's server.
- [ ] AC-7: The device check stops a backup in the first second of its first message, until a cut is seen or five tries have passed, so that "a close ends a read on Android's TLS" is run on a device (it was not in BUG-049: no try produced a cut).

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: The change to the vendored library is listed in its `NOTICE`, and what the later move to the current mail libraries must carry is stated.

## Impact Analysis

- **Who is affected:** the owner, when the mail server or the network stops taking data in the middle of a large upload, or when someone who can hold the connection wants to stop backups.
- **What is lost:** nothing; backups are late, silently for automatic ones.
- **Why low:** the usual hang, a wait for the server's reply, is cured by BUG-049; a plain network fault in a write ends by itself; the states that last until the process ends need a hostile server or someone on the network path who can forge or re-cut segments.

## Suggested Approach

Start from the depth check's section on what an expert would have built: a plain socket under the TLS layer is the sound base (`shutdownInput()` and `shutdownOutput()` before the close did not end a blocked write in its run). Build the TLS scripted server first; it also lets story tests run the handshake and the socket kinds.

## Affected Code

- `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapConnection.java` (`connectToAddress`, `abort()`), `ImapStore.java`
- `app/src/main/java/com/zegoggles/smssync/service/WorkerCancellation.kt`
- `app/src/test/java/com/zegoggles/smssync/mail/transport/ScriptedImapServer.kt`, `HungConnectionTest.kt`

## Existing Behavior to Preserve

- Everything BUG-049 built and its ten tests; the confirmed append (CNTR-MODERNIZATION-007, Rule 6); one backup at a time (CNTR-MODERNIZATION-004, Rule 9).

## Verification Steps

- The tests of AC-2 to AC-5, seen failing first; the injections of BUG-049 run again; the device steps of AC-6 and AC-7.

## Root Cause Analysis

The mail library holds only the TLS socket of an encrypted connection, and closing a TLS socket writes a closing alert first; and the answer limit acts between reads of the stream, not inside one.

## Technical Context

- The limits of 2 s, 5 s and 300 s are of running time (`System.nanoTime()`, a latch's wait): on a sleeping phone or in a frozen process they last longer (general knowledge; run by nobody).
- Which kind of TLS socket Android makes (the depth check's reading of the platform's source): the engine kind on Android 13 to 17; the kind over the file descriptor on Android 7 to 10, which interrupts a pending read and write before it sends the alert and so may end state 1 there; API levels 30 to 32 were not read; the second kind ran nowhere.
- For story U-073: the three properties of the coroutine library the helper relies on (`Job(parent)`, `invokeOnCompletion`, `complete()`) are run again on the new versions.

## Supporting Documentation

- `sdlc/artifacts/build/sprints/sprint-025/BUG-049/` (plan, gate reports, reviews, QA results, the device record)
- BUG-049, BUG-057, BUG-058; story U-089; BUG-032 (item 4)

## Implementation Notes
<!-- Added by agents during build -->

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

Raised on 2026-12-25 at the close of BUG-049 (rulings 208 (SC-2, SC-8), 209, 210, 213 (3), 216, 219). Not placed.

### Addendum of 2026-12-26 (from the close of story U-089)

**A backup that hangs, or that the system stops at every attempt, tells nobody, also after story U-089:** its notification counts results that say "failed", and such a run returns none, or one that is a cancellation (CNTR-MODERNIZATION-004, Error Handling, the bullet on the notification; Rule 9). A mail server, or somebody on the network path, can bring this about (story U-089, security review, S-2). So the absence of the notification is no proof that backups work. A rule that asks "has an automatic backup been complete within about a day although one was due" would report it; it is described with its cost in the plan of story U-089, section 3.8, was not built, and is put to the product owner.
