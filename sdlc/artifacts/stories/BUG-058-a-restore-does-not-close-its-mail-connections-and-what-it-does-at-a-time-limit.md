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
  - BUG-054
  - BUG-056
platforms: []
tags: []
id: BUG-058
title: A restore does not close its mail connections, and what it does at a time limit
domain: build
origin: code-review
updated_at: '2026-12-26T05:01:15.891Z'
---

# BUG-058: A Restore Does Not Close Its Mail Connections, and What It Does at a Time Limit

## Description

BUG-049 changed what a backup does with its mail connections. A restore uses the same mail library and was left as it is (ruling 208, SC-6): nobody waits behind a restore, because a restore is outside the one-backup turn. Three things about a restore are therefore stated and not built:

1. **A restore closes no connection,** neither at its end nor at a cancel. Its connections stay logged in until the server drops them (the finding SR-5 of BUG-051's security review, which BUG-049 closed for a backup only). A cancelled restore whose thread waits in the mail library does not end until that call returns.
2. **What a restore does when the answer limit of 300 s ends a call** (the limit lives in the shared library, so a restore has it since BUG-049). In the check of the settings, the opening of the folder or the list of messages: the restore is tried again and then fails. In the body of one message: `importMessageBody` reports a failure and does not throw, so that message is not restored; the library has closed the folder and nothing reopens it, so **no later message of the same folder is restored either**; messages of the other kind go on; and **the restore ends as a success with a smaller count.** With a server that still answers the later messages fail at once; with one that has stopped answering each waits again for its own time limits. Traced by reading; the library's part run in a probe outside the app.
3. **Unchecked exceptions can cross the mail port in a restore** (as before BUG-049; by reading): a literal's callback that fails without an I/O error is rethrown by the parser as a `RuntimeException` (`k9mail-vendored/…/imap/ImapResponseParser.java:47-49`): a body the MIME parser refuses, or a `FETCH` reply that names its literal before its `UID`, which is valid IMAP; and a further call on a folder whose cut connection could not be replaced throws an `IllegalStateException`. Neither the library nor the adapter's `fetch`, `getMessages` or `importMessageBody` catches them. CNTR-MODERNIZATION-007's Error Handling names these as known and says that the count is not complete: nobody has searched the vendored library for every unchecked throw.

The answer limit can also cut a legitimate restore: by the reckoning of BUG-049's plan the largest answer is the list of a very large folder, and a server that works on that search for more than 300 s while it sends progress lines is cut at each attempt (code review of BUG-049, W-5). Run by nobody.

## Steps to Reproduce

Not reproduced through the app. With the scripted server of `ScriptedImapServer.kt` and a short answer limit: let the server hold the body of the second of five messages; the restore's result and count are read. For point 3: a `FETCH` reply with its literal before its `UID`.

## Expected Behavior

A restore that could not fetch every message says so: it does not end as a success with messages missing; it closes its connections when it ends or is cancelled; and no unchecked exception of the mail library ends it.

## Actual Behavior

As described.

## Evidence

- `sdlc/artifacts/build/sprints/sprint-025/BUG-049/plan.md`, section 3.8 and risk R2 (the trace; `mail/transport/K9MailTransport.java:309-311`, `service/RestoreWorker.kt:522-525`); `contract-verification.md`, second round (S-5); `review-code.md` (W-5); `review-security.md` (earlier findings: SR-5 open for a restore).
- CNTR-MODERNIZATION-007 version 4, Rule 7 ("A call that a limit ends") and Error Handling.

## Acceptance Criteria

- [ ] AC-1: A restore closes its transport when its work has ended and when it is cancelled, by the helper of BUG-049 (`closingTransport`) or as the planner proposes with a reason; a test with the scripted server shows that no connection stays open after a restore, and fails first.
- [ ] AC-2: A restore in which the body of a message could not be fetched does not end as a plain success: the planner proposes what it ends as and what the screen says, and a scope concern goes to the product owner for the words. A test shows the count and the result.
- [ ] AC-3: After a failed body the later messages of the same folder are fetched again on a new connection, or the restore stops there and says so; a test shows which.
- [ ] AC-4: The unchecked exceptions of point 3 reach the worker as a `MailException` or as the import's report of a failure; a test for each input; the vendored library is searched for further unchecked throws on the paths the adapter calls, and the result is stated.
- [ ] AC-5: The planner says whether the answer limit of 300 s is right for a restore's list of a very large folder, with a measurement or a reason.
- [ ] AC-6: A backup is unchanged (BUG-049's tests pass unedited).

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: CNTR-MODERNIZATION-007 (Rule 7, "Who closes"; Error Handling) and CNTR-MODERNIZATION-004 are corrected by a change record to what the fix makes true.

## Impact Analysis

- **Who is affected:** the owner during a restore, when the server is slow or stops answering, or sends a reply in an unusual but valid order.
- **What is lost:** messages are missing from a restore that reports success; a later restore brings them. Connections stay open at the server for a while.
- **Why low:** a restore is rare and run by hand; nothing on the server is lost.

## Suggested Approach

Weigh it with the later story on Restore beside a running backup (the product owner's decision PO-P) and with BUG-054.

## Affected Code

- `app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt`
- `app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java` (`fetch`, `getMessages`, `importMessageBody`)
- `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapResponseParser.java`, `ImapFolder.java`

## Existing Behavior to Preserve

- A restore neither waits for a backup nor is waited for (CNTR-MODERNIZATION-004, Rule 9); the rules of stories U-084 and U-085 for the watermark a restore raises.

## Verification Steps

- The tests of AC-1 to AC-4, seen failing first; the gate.

## Root Cause Analysis

BUG-049 was scoped to what keeps the one-backup turn; a restore shares the library and got the limit without the close.

## Technical Context

- CNTR-MODERNIZATION-007 still does not list the port's operation `importMessageBody`, and its consumers' names are those of deleted classes (found by CR-021 and CR-023, not corrected).

## Supporting Documentation

- `sdlc/artifacts/build/sprints/sprint-025/BUG-049/` (plan, contract verification, reviews); BUG-049, BUG-051, BUG-054, BUG-056

## Implementation Notes
<!-- Added by agents during build -->

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

Raised on 2026-12-25 at the close of BUG-049 (rulings 208 (SC-6), 209 (3), 211, 217 (4), 219). Not placed. Nothing in it was run through the app.
