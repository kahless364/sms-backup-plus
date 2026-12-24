---
type: bug
status: in-progress
sprint: '025'
artifact_type: bug
severity: high
priority: high
complexity: medium
parallel_eligible: true
iteration: 1
requirements:
  - REQ-MODERNIZATION-020
design_docs:
  - DES-MODERNIZATION-009
integration_contracts:
  - CNTR-MODERNIZATION-007
dependencies: []
related_items:
  - BUG-045
  - BUG-010
  - BUG-049
  - U-042
platforms: []
tags: []
id: BUG-051
title: A message the mail server refuses is counted as backed up, the watermark moves past it, and it is never sent again
domain: build
origin: code-review
updated_at: '2026-12-24T20:51:20.011Z'
---

# BUG-051: A Message the Mail Server Refuses Is Counted as Backed Up, the Watermark Moves Past It, and It Is Never Sent Again

## Description

When the app uploads a message, the mail library sends an IMAP `APPEND` and reads the server's replies until the final (tagged) one. **It never looks at whether that final reply is `OK`.** If the server refuses the message (`NO` or `BAD`: the mailbox is over quota, the message is too large, the server throttles uploads, the folder is gone), nothing is thrown. The library goes on as if the message had been stored.

The app then does what it does after a stored message: it advances the watermark of that data type to the message's date, enters an SMS into the look-back record, counts the message as backed up, and ends the run with success. **The message is not in the mailbox and no later backup takes it again**, because the watermark has passed it. The screen says "Done" and, since bug record BUG-045 was fixed, "Successfully backed up N items."; before that fix it said "There were no items to backup.". Neither tells the owner that a message was refused.

Nothing is lost on the phone. What is lost is the backup of that message: it is missing from the mailbox for good unless the owner uses "Reset" and backs up again while the server accepts uploads.

The app's own code calls the value it gets back from the upload "the confirmed max-date" and takes it for proof that the messages were stored (`BackupWorker.appendBatchAndUpdateWatermark`, the comments of BUG-010's fix in story U-042; the javadoc of `MailTransport.appendMessages`). For a refused upload that is not true.

Found by reading in the security review of BUG-045 (finding SR-1) and confirmed by reading by the orchestrator. **Not reproduced**: it needs a server that refuses an upload. The defect is in the vendored mail library as it was taken over; it is older than this engagement.

## Steps to Reproduce

Not reproduced. By reading:

1. A mail account whose server answers `APPEND` with a tagged `NO` (for example a full mailbox), or a test server that does.
2. One SMS on the phone that is not backed up.
3. Tap "Backup".

A unit test can show it on the real adapter with a scripted server (the vendored module's tests have such a server for other commands; the planner says which).

## Expected Behavior

A refused upload is a failed upload: the run ends as a failure of the kind the mail error rules give (retry or error), the watermark and the look-back record do not move for that message, the message is not counted, and the next backup tries it again.

## Actual Behavior

The run ends with success, the message is counted, the watermark is at or past its date, and the message is never uploaded.

## Evidence

At the commit that closes BUG-045:

- `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java:1179-1194` (`appendMessages`): the loop `do { response = connection.readResponse(); … } while (response.getTag() == null);` ends at the first tagged reply. The code after it (`:1196-1233`) looks only for an `APPENDUID` code and otherwise searches the folder for the message's id; no branch tests the reply's status. When the server refuses before it asks for the message's text, the text is not even sent.
- `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapConnection.java:718-734` (`readResponse`): returns the parsed reply; it does not throw on `NO` or `BAD`. (The other commands of the folder go through `executeSimpleCommand` and `readStatusResponse`, which do throw `NegativeImapResponseException`; `APPEND` does not use them.)
- `app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java:197-201`: calls `folder.folder.appendMessages(messages)` and returns the highest date of the messages as the "confirmed" date.
- `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt`, `appendBatchAndUpdateWatermark` (about `:466-486`): writes the watermark from that date; the caller adds the batch to the count (about `:405`).
- `sdlc/artifacts/build/sprints/sprint-025/BUG-045/review-security.md`, finding SR-1.

## Acceptance Criteria

- [ ] AC-1: Given a server that answers `APPEND` with a tagged `NO`, when a backup uploads a message, then the upload throws, the run does not end with success, the watermark and (for SMS) the look-back record are unchanged for that message, and the count of backed-up items does not include it. A test on the real `ImapFolder` with a scripted server proves the throw and fails on today's code; a test of the worker with a transport that throws that error proves the rest (or names the existing test that does).
- [ ] AC-2: The same for a tagged `BAD`, and for a `NO` that comes instead of the continuation request (before the message's text is sent).
- [ ] AC-3: A tagged `OK`, with and without an `APPENDUID` code, behaves as today. Guards.
- [ ] AC-4: In a batch of several messages of which a later one is refused, the earlier ones that the server accepted are treated as stored and the refused one and those after it are not: the planner states what the watermark and the look-back record hold afterwards (the app uploads one message per `appendMessages` call today, or it does not: read it) and a test proves it.
- [ ] AC-5: What the owner sees after a refused upload is stated (which state and text the screen shows for a manual backup; which result an automatic one returns, with the retry rules of stories U-074 and U-081), and a refusal that will never succeed by retrying (a message too large) does not make every later backup fail for good without the owner being told: the planner proposes, and a scope concern goes to the product owner if a choice is needed.
- [ ] AC-6: The comments and javadoc that call the returned date "confirmed" are true after the fix, or corrected.
- [ ] AC-7: Every other place in the vendored IMAP code that reads a tagged reply with `readResponse` and does not test its status is listed, with whether the app uses it (the restore's fetch; folder creation; login) and whether it is right.

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: The change to the vendored module is the smallest that does it and is listed with that module's other local changes.
- [ ] IC-2: The `MailTransport` port's contract for `appendMessages` (returns only after the server has stored the messages; throws otherwise) is stated in its javadoc and, if an approved contract describes the port, there, by change record.

## Impact Analysis

- **Who is affected:** the owner, whenever the mail server refuses an upload: a full mailbox, a message above the provider's size limit (an MMS with a large attachment), a provider that throttles uploads.
- **What is lost:** the backup copy of each refused message, silently and for good; the messages stay on the phone. A phone lost afterwards loses them.
- **How likely:** not known. A mailbox at its quota refuses every upload, so a single backup at that moment could pass over many messages.
- **Why high:** the app's purpose is the backup; this is a silent, lasting gap in it, and the status says the opposite.
- **Until it is fixed:** keep the mail account below its quota. After a time when it was full, "Reset" in the app's settings and a new backup upload everything again (the server then holds some messages twice).

## Suggested Approach

After the loop in `appendMessages`, test the tagged reply: anything but `OK` throws `NegativeImapResponseException` (the class exists in the module) with the server's text. The current upstream version of this library is believed to do so (general knowledge; not checked here). Then make sure the worker treats that exception as a failed upload of that message (it is a `MessagingException`, which the worker's mail-error path already handles: the planner reads which result it gives and whether the retry rules fit a refusal that cannot succeed).

## Affected Code

- `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java` (`appendMessages`)
- `app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java`, `MailTransport.java` (javadoc)
- `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` (read; changed only if AC-5 needs it)
- Tests in the vendored module and under `app/src/test/java/com/zegoggles/smssync/mail/transport/` and `service/`

## Existing Behavior to Preserve

- An accepted upload: watermark, look-back record, count and texts as today (stories U-070 to U-086, BUG-045).
- The rules for a cancelled run (U-074), the retry cap (U-081) and one backup at a time (U-086).

## Verification Steps

- The tests of AC-1 to AC-4, each seen failing against today's code where the criteria say so.
- The gate: `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification`.
- A device check is not possible without a server that refuses on purpose; the record of the fix says so.

## Root Cause Analysis

`APPEND` is written as a hand-made read loop, because the client must answer the server's continuation request with the message's text, and that loop left out the status test that the module's ordinary command path has.

## Technical Context

- BUG-010 (story U-042) made the watermark follow "the confirmed max-date"; its tests use a transport double that throws or returns, so they could not see that the real adapter never throws on a refusal.
- BUG-049 (a hung network call keeps the turn) is about the same module's reads and writes; the two can be planned together or apart.
- The later move to the current mail libraries would replace this code; this record should not wait for it.

## Supporting Documentation

- `sdlc/artifacts/build/sprints/sprint-025/BUG-045/review-security.md` (SR-1)
- BUG-010 and story U-042 (the confirmed-append rule); BUG-045 (the finished text)
- Decision appendix, the Record that closes BUG-045

## Implementation Notes
<!-- Added by agents during build -->

**The product owner's decision, 2026-12-24 (PO-R; decision appendix, Record 84): "Next, before U-085".** This record is fixed as a work item of its own in sprint 025, wave 15 (plan Revision 7), before story U-085. For its planner, from the Sprint Manager's reading: the approved contract CNTR-MODERNIZATION-007 describes the mail transport's port and gives `appendMessages` a `void` return where the code returns a `long`; this record's IC-2 therefore needs a change record for that contract (this record's front matter lists no contract yet). A device check of the defect is not possible without a server that refuses on purpose.

**Orchestrator note, 2026-12-24 (rulings 191 and 192; decision appendix, Records 86 and 87): the plan is written and gated.** Plan review PASS, contract verification PASS, depth check PASS with recommendations; Amendments A1 (after change record CR-021) and A2 (after the gates) take every finding. Binding on the developer in addition to the plan's text:

- **Planned size:** six lines in the vendored `ImapFolder.appendMessages` (a final reply to `APPEND` that is not `OK` throws `NegativeImapResponseException`, by the test the library's other commands use); javadoc in `MailTransport.java` and `K9MailTransport.java` (the units of the returned date; a pointer to CNTR-MODERNIZATION-007 v3, Rule 6); a line in `k9mail-vendored/NOTICE`. `BackupWorker.kt` is unchanged. 15 new tests (nine fail first, six guards) through a scripted IMAP server on the loopback address in the test sources; nine failure injections; 13 Gradle runs in one session; 1058 tests at the start, 1073 at the end.
- **The contract first:** CR-021 put CNTR-MODERNIZATION-007 at version 3 before the gates; its close-out edits Z-1 and Z-2 are applied when this record closes, under their three conditions.
- **Ruling 191 on the plan's scope concerns.** SC-1: the build is "stop and keep trying": a refusal fails the run and nothing is passed over. **AC-5 is therefore met in its first half only** (what the owner sees and which result comes back, by reading); its second half is not met by this build: a message the server refuses every time makes every later backup of what is behind it fail, an automatic backup tells the owner nothing, and a manual one gives no reason. That half is the product owner's to decide (the options are in the plan's section 2 and in Record 87) and is not reported as met. SC-2 (the same date): a low bug record at the close. SC-3 (an `OK` under another command's tag): accepted, stated in the contract. SC-4 (the restore's `fetch`): BUG-036.
- **What the gates read:** every refusal reaches the six lines; no stored message is newly refused; the search for the message's id after an `OK` already throws today when it is refused (the fix changes nothing there); a message refused because its folder was deleted is lost today, and after the fix the retry creates the folder and uploads it; the retries are 30, 60, 120 and 240 s for every type of run.
- **Not verified before the build:** none of the 15 tests has run; they open a real socket on the loopback address, which is new for this plan's tool. A test that does not behave as planned, or a socket that cannot be opened, stops the build; no test is adjusted.
- **A device check of the defect is not possible** without a server that refuses on purpose; a regression check of an ordinary backup on the virtual device is the orchestrator's (plan, section 9).

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

Raised on 2026-12-24 from the security review of BUG-045 (which rated it Medium and said the rating was a judgement). Rated high here, because the loss is silent and lasting and the status says the opposite. The product owner has not yet said when it is to be fixed.
