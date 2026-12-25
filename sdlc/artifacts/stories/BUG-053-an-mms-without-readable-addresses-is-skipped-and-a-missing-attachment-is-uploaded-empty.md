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
  - BUG-051
  - BUG-052
  - BUG-031
  - U-082
platforms: []
tags: []
id: BUG-053
title: An MMS whose addresses cannot be read is skipped for good, and a missing attachment is uploaded empty and counted
domain: build
origin: code-review
updated_at: '2026-12-25T00:52:59.478Z'
---

# BUG-053: An MMS Whose Addresses Cannot Be Read Is Skipped for Good, and a Missing Attachment Is Uploaded Empty and Counted

## Description

Two places in the conversion of an MMS turn a failure to read the phone's data into a quiet "nothing here", after which the backup goes on and the watermark moves past the message:

1. **An MMS without readable addresses is skipped.** `mail/MessageGenerator.messageFromMapMms` asks `MmsSupport.getDetails` for the message's addresses; if none come back (`details.isEmpty()`), it logs "no recipients found" and returns no message. The query for the addresses (`…/mms/<id>/addr`) can return nothing because the message really has none, but also because the provider returned no cursor or failed. The worker treats a row that converts to nothing as examined; the next MMS that is stored moves the MMS watermark past the skipped one, and it is never taken again. (For SMS, stories U-082 and U-085 already tell "the phone could not be read" from "nothing there"; MMS have no such rule.)
2. **An attachment that cannot be opened is uploaded as an empty one.** `mail/Attachment.java` (`ResolverBody.getInputStream`, about `:76-86`) catches `FileNotFoundException` and returns an empty stream, with the comment that it is normal for attachments to have been "blown away". The MMS is uploaded with an empty part, counted as backed up, and the watermark moves on. If the part was only unreadable at that moment, the picture or video is missing from the backup for good, and nothing says so.

Nothing is lost on the phone. Found by reading in BUG-051's security review (SR-3). **Not reproduced.** Both are older than this engagement.

## Steps to Reproduce

Not reproduced. Unit tests can show both with a provider double: (1) an MMS row whose `addr` query returns no cursor, followed by a normal MMS; back up; the first is never uploaded, also in later runs. (2) An MMS with a part whose content URI throws `FileNotFoundException`; the uploaded message has an empty part and the run reports it as backed up.

## Expected Behavior

A failure to read an MMS's addresses or a part is told apart from "there is none": the message is not passed over while the failure may be temporary, or the owner is told what was left out.

## Actual Behavior

The MMS is skipped, or uploaded with an empty attachment, without a sign.

## Evidence

At the commit that closes BUG-051: `app/src/main/java/com/zegoggles/smssync/mail/MessageGenerator.java` (about `:122-135`); `app/src/main/java/com/zegoggles/smssync/mail/MmsSupport.java` (`getDetails`, about `:91-129`: a null cursor gives an empty result); `app/src/main/java/com/zegoggles/smssync/mail/Attachment.java` (about `:76-86`); `sdlc/artifacts/build/sprints/sprint-025/BUG-051/review-security.md`, SR-3.

## Acceptance Criteria

- [ ] AC-1: When the addresses of an MMS cannot be read (no cursor, or the query throws), the MMS is not passed by the watermark in that run; a test proves it and fails on today's code. An MMS that really has no address is treated as today, or as the planner proposes with a reason.
- [ ] AC-2: When a part of an MMS cannot be opened, the backup does not count an MMS with an empty part as a complete backup of that message: either it is not uploaded in that run and tried again, or it is uploaded and the owner is told that a part was missing; the planner proposes, and a scope concern goes to the product owner for the choice.
- [ ] AC-3: A part that is gone for good (the comment's case) does not hold the backup of later MMS back for ever; what happens is stated and tested.
- [ ] AC-4: The SMS path and the call log are unchanged; existing tests pass unedited.

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: If "could not be read" becomes a result the worker must act on, it is expressed as the SMS path expresses it since story U-082 (the same kind of signal, not a second mechanism).

## Impact Analysis

- **Who is affected:** the owner, for MMS at a moment when the phone's MMS provider does not answer or a part's file is not readable (during a download, a storage hiccup, a permission change).
- **What is lost:** the backup copy of an MMS, or of its picture or video, silently.
- **Why low:** it needs a failure of the phone's own provider at the moment of the backup; how often that happens is not known.

## Suggested Approach

Plan it with BUG-052 (the MMS watermark) and with the follow-up of BUG-051 that holds back by type: a temporary failure to read should hold back the MMS type as a refusal does, and a part that is gone for good needs the product owner's word on "upload without it and say so".

## Affected Code

- `app/src/main/java/com/zegoggles/smssync/mail/MessageGenerator.java`, `MmsSupport.java`, `Attachment.java`
- `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` (how a row that converts to nothing is treated)

## Existing Behavior to Preserve

- MMS that convert today convert as before; the SMS rules of stories U-070 to U-085; the confirmed append (BUG-051).

## Verification Steps

- The tests of AC-1 to AC-3, seen failing first where they can; the gate.

## Root Cause Analysis

Reading the phone's MMS data treats every failure as "absent", in code that is older than the rules this engagement gave the SMS path.

## Technical Context

- A second, unverified observation of the same review for a later reading: `Message.calculateSize()` returns 0 after a read error (`k9mail-vendored/…/Message.java:198-212`); it is handed to BUG-049.

## Supporting Documentation

- `sdlc/artifacts/build/sprints/sprint-025/BUG-051/review-security.md` (SR-3, SR-4)
- BUG-052; BUG-031 and stories U-082, U-085 (the SMS rules)
- Decision appendix, the Record that closes BUG-051

## Implementation Notes
<!-- Added by agents during build -->

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

Raised on 2026-12-24 at the close of BUG-051 from its security review. Not placed.
