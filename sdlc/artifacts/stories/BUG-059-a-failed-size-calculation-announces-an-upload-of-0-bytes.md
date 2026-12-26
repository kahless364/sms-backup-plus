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
  - BUG-051
  - BUG-053
platforms: []
tags: []
id: BUG-059
title: A failed size calculation announces an upload of 0 bytes
domain: build
origin: code-review
updated_at: '2026-12-26T05:01:15.895Z'
---

# BUG-059: A Failed Size Calculation Announces an Upload of 0 Bytes

## Description

Before the mail library uploads a message it asks for the message's size and announces a literal of that many bytes to the server. `Message.calculateSize()` (`k9mail-vendored/src/main/java/com/fsck/k9/mail/Message.java`, about `:198-212`) catches a read error, logs it and returns 0. `ImapFolder.appendMessages` then announces a literal of 0 bytes. If the message's text is sent after the server's go-ahead all the same, the server reads that text as commands; and a final `OK` to the empty message would count as a stored message (CNTR-MODERNIZATION-007, Rule 6: the caller records a message after a normal return of the upload).

Found by reading in the security review of BUG-051 (SR-4) and handed to BUG-049, whose plan left it out: it is no hang (ruling 208, SC-7 (a)). **Not reproduced.** When the size calculation can fail for a message the app builds itself is not known: the message's parts are made in memory from the phone's data; an MMS part is read from a content provider (see BUG-053 for a part that cannot be opened).

## Steps to Reproduce

Not reproduced. A unit test can show it with the scripted server of `ScriptedImapServer.kt` and a message whose body throws an `IOException` when it is written: the announced literal is `{0}`, and what the worker records afterwards is read.

## Expected Behavior

A message whose size cannot be calculated is not uploaded: the upload fails, nothing is recorded as backed up, and the failure is of the kind the worker already handles.

## Actual Behavior

A size of 0 is announced and the upload goes on.

## Evidence

At the commit that closes BUG-049: `k9mail-vendored/src/main/java/com/fsck/k9/mail/Message.java` (`calculateSize`); `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java` (`appendMessages`, the `APPEND` command with the literal's size); `sdlc/artifacts/build/sprints/sprint-025/BUG-051/review-security.md` (SR-4); `sdlc/artifacts/build/sprints/sprint-025/BUG-049/plan.md`, section 3.9 (a).

## Acceptance Criteria

- [ ] AC-1: A test with the scripted server shows what happens today when the size calculation fails (the announced size, what the server gets, what the worker records), and fails after the fix where it must.
- [ ] AC-2: A failed size calculation fails the upload with a `MailException` before anything is announced; nothing is recorded; the watermark does not move.
- [ ] AC-3: The change to the vendored library is the smallest that does it and is listed in its `NOTICE`.
- [ ] AC-4: An ordinary upload is unchanged (the tests of BUG-051 and BUG-049 pass unedited).

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: Rule 6 of CNTR-MODERNIZATION-007 is kept as it reads; if a sentence on the announced size is needed, by a change record.

## Impact Analysis

- **Who is affected:** the owner, if a message's own data cannot be read at the moment of its upload.
- **What is lost:** possibly the backup copy of that message, counted as stored; and the connection's command stream is out of step.
- **Why low:** not reproduced; whether the app's own messages can fail there is not known.

## Suggested Approach

Let `calculateSize()` throw, or let `appendMessages` treat a size of 0 for a message with a body as a failure. Plan it with BUG-053 (an MMS part that cannot be opened is uploaded empty).

## Affected Code

- `k9mail-vendored/src/main/java/com/fsck/k9/mail/Message.java`, `…/store/imap/ImapFolder.java`

## Existing Behavior to Preserve

- The confirmed append (BUG-051); the close and the answer limit (BUG-049).

## Verification Steps

- The tests of AC-1 and AC-2, seen failing first; the gate.

## Root Cause Analysis

A read error is turned into a value that is valid for an empty message.

## Technical Context

- `ImapFolder.java` was not changed by BUG-049 (a condition of its change record's close-out).

## Supporting Documentation

- `sdlc/artifacts/build/sprints/sprint-025/BUG-051/review-security.md` (SR-4); BUG-051; BUG-053; BUG-049

## Implementation Notes
<!-- Added by agents during build -->

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

Raised on 2026-12-25 at the close of BUG-049 (ruling 208, SC-7 (a); ruling 219). Not placed. Nothing in it was run.
