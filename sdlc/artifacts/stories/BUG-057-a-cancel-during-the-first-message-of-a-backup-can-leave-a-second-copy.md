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
  - BUG-052
  - BUG-035
  - U-088
  - U-089
platforms: []
tags: []
id: BUG-057
title: A cancel during the first message of a backup can leave a second copy
domain: build
origin: code-review
updated_at: '2026-12-26T05:01:15.886Z'
---

# BUG-057: A Cancel during the First Message of a Backup Can Leave a Second Copy

## Description

Since BUG-049 a cancelled backup closes its mail connections when its work has not ended by itself within a grace of 2 s. Before, a cancelled run always finished the upload in flight, recorded it, and stopped at the loop's next check. Now, if the rest of the loop's pass in flight lasts longer than the grace, the close cuts it. **If the close falls between the last byte of the upload and the return of its call** (before the server's confirmation is read, or in the search for the new message's id that follows it), the server has the message, the app has recorded nothing, and the next backup uploads the message again: a second copy in the mail account. That is the outcome CNTR-MODERNIZATION-007's Rule 6 names as possible; a cancel is a new way to it (CNTR-MODERNIZATION-004, Rule 9; CNTR-MODERNIZATION-007, Rule 7, "Rule 6 stands").

**The pass of a backup's first message is the one that lasts longer than the grace.** It opens the folder first: two new connections with two logins, a `STATUS`, a `NOOP` and the `SELECT`, then the upload. Between the loop's check for a cancel at its head and the upload there is no further check (`service/BackupWorker.kt`, the loop of `backupCursors` and `appendBatchAndUpdateWatermark`).

- **Measured on the virtual device against the owner's server** (BUG-049's device check, API level 36, the desktop's network): the first message's pass lasted 2.1 to 3.0 s in ten backups; later messages 0.4 to 1.0 s in 142 passes. A phone on a mobile network is slower.
- **Modelled by BUG-049's depth check** (cancels at random moments of a whole run; assumed delays; not the worker itself): with the grace, 0 of 400 cancels left a second copy on a fast link, 32 of 400 on a mobile-like link and 13 of 200 on a poor one, **every one from a cancel in the first message's pass**; with a check for a cancel right before the upload as well, none.
- **Not seen:** no run of the app, on the device or in a test, has produced a cut or a second copy. Three taps of "Stop" in or before a first message's pass on the device ended inside the grace (by 0.28 s and 0.14 s) or before the pass began. Whether the owner's server keeps two copies of one Message-ID is not known.

Where a cancel comes from: "Stop"; a new start of the same kind; the system's stop of a long automatic run; the content trigger firing again while an `INCOMING` backup still runs. Ordinary, not frequent.

Three neighbours, by reading and reasoning in BUG-049's reviews, none run:

1. **Another app can make copies in a loop** (security review, S-4): with the setting "3rd party integration" on (off by default), the `BACKUP` broadcast replaces the running backup of its kind, and so does the main-screen entry of BUG-035; each replacement now cuts that run after 2 s, and a loop can leave one more copy of the same first message at each cut.
2. **An upload that lasts longer than the time Android gives a job never completes in an automatic run** (S-5): it is cut at each stop and begun again at each start. A manual backup is the way out.
3. **A server that names no id for a new message and then works on the search for it for more than 300 s** is cut by the answer limit after the message is stored: one more copy at each run (code review, W-5). A server that names the id (`APPENDUID`) is not searched.

**Also in this record, because the same cut causes it: an MMS or a call-log entry can be lost, not doubled** (security review, S-3). Their queries ask for a date later than the stored one, so an entry whose upload is cut and which has the date of the entry stored before it is not taken again. That is BUG-052's gap, with a cancel as a new way into it; it is cured there. SMS are taken by the look-back.

## Steps to Reproduce

Not reproduced through the app. A unit test can take the steps in a fixed order with the scripted server of `ScriptedImapServer.kt`: let the server hold the `SELECT` (or the second login) of a first message for longer than the grace less the upload's time, cancel at the head of the pass, and read what the server has and what the worker recorded; then run a further backup and list its uploads.

## Expected Behavior

A cancel never leaves the server with a message the app has not recorded, as long as the server answers: either the upload in flight ends and is recorded, or it has not begun.

## Actual Behavior

A cancel early in the first message's pass can be cut after the upload's last byte.

## Evidence

- `sdlc/artifacts/build/sprints/sprint-025/BUG-049/evidence/device-check.txt` (the pass times; the three taps); `expert-depth-check.md`, second round (the model's table; the cheaper form of the check); `plan.md`, sections 3.7 and 12; `review-security.md` (S-3, S-4, S-5); `review-code.md` (W-5); `qa-results.md`.
- Decision appendix, Records 98 to 100 (rulings 213 (4), 215, 217 (2), 219).

## Acceptance Criteria

- [ ] AC-1: **A check for a cancel right before the upload.** The depth check's form: `backupCursors` opens the folder itself, asks whether the run is cancelled, and then calls `appendBatchAndUpdateWatermark` as it stands (the adapter hands out the folder it has); about two lines. A test: a run that is cancelled while a transport double waits in `openFolder` never uploads; it fails on the code before the fix.
- [ ] AC-2: The test of this record's Steps to Reproduce shows that a cancel at the head of a first message's pass leaves the message once on the server and recorded once, or not uploaded; it fails on the code before the fix with the message on the server and nothing recorded.
- [ ] AC-3: The planner says what is left after AC-1 (an upload that itself lasts longer than the grace: a large message on a slow uplink) and whether the grace should then count from the upload's last byte; a scope concern if that changes the bound of 5 s in CNTR-MODERNIZATION-004, Rule 9.
- [ ] AC-4: The three neighbours: each cured with a test that fails first, or stated as a limit with the ruling named.
- [ ] AC-5: The sentence of CNTR-MODERNIZATION-004, Rule 9, on what must end within the grace is corrected by a change record to what AC-1 makes true.
- [ ] AC-6: BUG-049's ten tests and its injections M-14 and M-16 (the grace) pass or are detected as before; one expected call list and one ordered check of existing tests that name `openFolder` are the only existing tests that change, and each edit is named.

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: The write after the append stays the one call after a normal return (CNTR-MODERNIZATION-007, Rule 6); the new check stands before the upload and nowhere between the upload and that write.

## Impact Analysis

- **Who is affected:** the owner, when a backup is stopped or replaced in the first second or two of its first message.
- **What is lost:** nothing; one message can be in the mail account twice. For an MMS or call-log entry with the date of the one before it: see BUG-052.
- **Why low:** a cancel in that window is rare; the model's rate with the grace is 8 % of random cancels on a mobile-like link.

## Suggested Approach

Build AC-1 with story U-088, which changes the same loop (the product owner is asked when: ruling 217 (2)). A longer grace is no cure: the bound of 5 s and the time a hung run keeps the turn grow by the same seconds, and the first pass on a slow network can still be longer.

## Affected Code

- `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` (`backupCursors`, `appendBatchAndUpdateWatermark`)
- `app/src/test/java/com/zegoggles/smssync/mail/transport/HungConnectionTest.kt` and the tests that name `openFolder`

## Existing Behavior to Preserve

- Everything BUG-049 built; the confirmed append (BUG-051); the rules for the watermark and the record (stories U-082, U-084, U-085).

## Verification Steps

- The tests of AC-1 and AC-2, seen failing first; BUG-049's injections run again; on the device, a backup stopped in the first second of its first message, with the mail account's label read by the owner for a text that is there twice.

## Root Cause Analysis

The grace counts from the cancel, and one pass of the loop does several things with the server before its upload without asking for a cancel between them.

## Technical Context

- The upload seam `appendBatchAndUpdateWatermark` is no suspend function, and about thirty calls in three test classes use it (BUG-049's plan, section 12): the depth check's form of the check avoids changing it.
- The mail account's label was not read in BUG-049's device check; the app's own count cannot show a second copy.

## Supporting Documentation

- `sdlc/artifacts/build/sprints/sprint-025/BUG-049/` (the device record, the depth check, the reviews)
- BUG-049, BUG-052, BUG-035, BUG-056; stories U-088 and U-089

## Implementation Notes
<!-- Added by agents during build -->

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

Raised on 2026-12-25 at the close of BUG-049 (rulings 213 (4), 215 (2), 217 (2), 219). Not placed; the product owner is asked when it is built.

### Addendum of 2026-12-26 (from the close of story U-088)

**AC-1 of this record is built with story U-088** (the orchestrator's ruling 221; the product owner was asked and has not answered; if the owner says no, the part is taken out by an amendment and a correction of CR-025). `backupCursors` opens the message's folder, asks `ensureActive()`, and then calls the upload as it stands (`BackupWorker.kt`; one test, `CancelBeforeUploadTest`, with a transport double; one injection, MB-1, which the test caught; BUG-049's injections M-14 and M-16 run again and caught as before). Of AC-6: the two existing tests that count `openFolder` now expect two calls for each message.

**On the device** (the story's `evidence/device-check.txt`; the virtual device, Android 16, the owner's server over TLS): three manual backups were stopped by a tap on "Stop" 0.21 to 0.22 s after the first message's "sending" line, while its folder was being opened. Each run ended as a cancellation 1.423, 1.560 and 1.888 s after the tap, with no line for a stored message and no warning, and the next backup took both messages. The code writes no line at the check; that the run ended there is concluded from the lines around it. The mail account's label was not read.

**Still open:** AC-2 to AC-5 of this record (an upload that itself outlasts the grace is still cut; nothing with real sockets in a test; no tap after the check was tried on the device). CNTR-MODERNIZATION-004 v8, Rule 9, and CNTR-MODERNIZATION-007 v5, "Rule 6 stands", say what is built and what is not (CR-025).
