---
type: bug
status: done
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
updated_at: '2026-12-25T00:54:26.775Z'
resolution: done
updated_date: 2026-12-25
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

**Orchestrator note, 2026-12-24 (work item closed; rulings 193 and 194; the product owner's decisions PO-U, PO-V, PO-W; decision appendix, Records 88 and 89).**

- **Built as planned, in one developer session.** Code commit `2098f2e0`: six lines in the vendored `ImapFolder.appendMessages`, javadoc in `MailTransport.java` and `K9MailTransport.java`, a line in `k9mail-vendored/NOTICE`; `BackupWorker.kt` unchanged; two new test files with 15 tests. 1073 tests, 0 failures, 2 skipped (1058 at the start). Nine of the 15 failed against the old code for the planned reason (no exception; success reported with nothing on the server); nine failure injections, each caught by exactly its planned tests. 13 Gradle runs by the developer, one by QA; no repeat.
- **AC-5 is met in its first half only, and that is decided.** After a refusal the run fails and is retried (30, 60, 120, 240 s, then failure); nothing is passed over; a manual backup ends in "Error" without the server's reason and an automatic one shows nothing. A message refused every time holds back what is behind it (a refused SMS: the later SMS and all MMS and call-log entries). **The product owner decided (PO-U, PO-V, PO-W):** this rule stays, the app never skips a message on its own; a follow-up work item of this sprint, before story U-073, makes a refused message hold back only its own kind, shows the server's reason after a manual backup, and notifies the owner when automatic backups have failed for about a day. The second half of AC-5 is built there. QA counts the criterion neither as passed nor as failed.
- **Ruling 193:** the end gate's coverage total of package `mail.transport` (314 of 357) includes the 70 lines of the tests' scripted mail server, because the coverage tasks keep test classes out only by the name pattern "*Test*"; production code alone reads 244 of 287. Accepted as explained; the condition is older and wider (18 test-only source files, 837 lines) and is BUG-039, item 10.
- **Ruling 194: the code review's one "Should" goes to the follow-up work item.** The check at `RefusedAppendTest.kt:78` (that the message's text is not sent after a refusal that comes instead of the go-ahead) cannot fail, because the scripted server records received text only after a "+" step. AC-2 is shown without it (the asserted throw; `secondOfThreeSmsRefused_…` through the real worker). The follow-up works in the same test file and replaces the check by one on the commands the server received.
- **The contract:** change record CR-021's close-out edits Z-1 and Z-2 are applied (commit of this close): CNTR-MODERNIZATION-007 version 3 no longer carries the note of open code. Its three conditions were read on the end commit (the `git grep` line at `ImapFolder.java:1197`; AC-1 to AC-4 in the developer's and QA's gate; the contract's blob unchanged since the record was applied; nothing is passed over under the owner's decision). Two phrases of Rule 6's known gap are dated since PO-U ("The product owner has not decided otherwise"; that a refused SMS holds back "all MMS and call-log entries" will end with the follow-up): the follow-up's change record rewrites that gap.
- **Device:** a regression check only (`BUG-051/evidence/device-check.txt`): with the fixed build one unsent SMS and "Backup" gave "Done" and "Successfully backed up 1 item."; no refusal was seen. The defect itself cannot be shown on a device without a server that refuses on purpose.
- **Bug records raised from this work item:** BUG-052 (low: an MMS or call-log entry with the same date as the last stored one is never backed up; three ways there) and BUG-053 (low: an MMS whose addresses cannot be read is skipped for good; a missing attachment is uploaded empty and counted). Notes added to BUG-049 (a failed size calculation announces 0; connections left open after a run), BUG-036 (the restore's fetch does not test its reply) and BUG-032, item 4 (answered by PO-V).
- **What the security review still names as ways to a silent gap in the backup, none through a refused reply:** BUG-052 and BUG-053; a server that answers `OK` without keeping the message, or a forged `OK` when the owner sets connection security to "None"; a restore or a Skip that raises the SMS watermark past a held-back SMS (for the follow-up).
- **Not verified by anyone:** what a real mail server sends when it refuses; the screen's texts during the retries.

## Review Findings
<!-- Summarized from workspace artifacts -->

- **Plan gates** (`BUG-051/plan-review.md`, `contract-verification.md`, `expert-depth-check.md`): all PASS, on the plan as amended after change record CR-021. The six lines are right in place, test and exception; every reply case re-derived from the code; no stored message is newly refused.
- **Code review** (`BUG-051/review-code.md`): PASS. S-1 (a test assertion that cannot fail, `RefusedAppendTest.kt:78`): the follow-up work item (ruling 194). C-1 to C-3: taken in the log's addendum, in this record's note and in BUG-039. The code differs from CNTR-MODERNIZATION-007 version 3 only where the contract states a limit or a gap.
- **Security review** (`BUG-051/review-security.md`): PASS; no Critical or High. The finding this work item came from is closed. SR-1 (Medium: a message refused every time holds everything behind it back, unseen): the follow-up work item, as the product owner decided. SR-2: BUG-052. SR-3: BUG-053. SR-4, SR-5: BUG-049 and the follow-up. Seven points for the follow-up are listed at the report's end.
- **QA** (`BUG-051/qa-results.md`): PASS; eight of nine criteria; AC-5's second half "not met here", counted neither as passed nor as failed; its own gate run green (1073 tests, 0 failures, 2 skipped); three injections rebuilt by hand; CR-021's three close-out conditions met.

## Notes

Raised on 2026-12-24 from the security review of BUG-045 (which rated it Medium and said the rating was a judgement). Rated high here, because the loss is silent and lasting and the status says the opposite. The product owner has not yet said when it is to be fixed.

### Addendum of 2026-12-26 (from the close of story U-088)

**Two things the mail library does with a server that does not keep to the protocol, seen in the depth check of story U-088's plan** (`sdlc/artifacts/build/sprints/sprint-025/U-088/expert-depth-check.md`, O-2; run there on the library's class files against a scripted server, on the planned files and on those of the build before; **not read by the orchestrator in the code**): a tagged `OK` in place of the go-ahead counts as stored although the message's text was never sent; and a second go-ahead sends the text twice. Both belong to this record's accepted limit "the tag is not compared". A server that keeps to the protocol does neither. Story U-088 changed neither.

**What story U-088 built on this record's fix:** a refused upload now has a type of its own at the mail port (`MessageRefusedException`); the run goes on with the other kinds and holds the refused kind back; nothing is recorded for the refused message, as this record's fix has it. One test of this record changed on purpose (`RefusedAppendTest`: the assertion of the exact class; the two tests whose refused manual backup now ends as a failure and not as a retry).

### Addendum of 2026-12-26 (from the close of story U-089)

**AC-5, its second half, is met** (story U-089, code commit `e3c39fe0`): when automatic backups fail for about a day, because of a refused message or for another reason, the owner gets one notification. The limits are in CNTR-MODERNIZATION-004, Error Handling.
