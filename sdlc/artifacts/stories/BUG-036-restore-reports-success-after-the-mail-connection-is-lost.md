---
type: bug
status: ready
artifact_type: bug
severity: medium
priority: medium
complexity: medium
parallel_eligible: true
iteration: 1
requirements:
  - REQ-MODERNIZATION-013
design_docs: []
integration_contracts: []
dependencies: []
related_items:
  - U-081
  - BUG-030
  - BUG-032
  - U-074
  - CNTR-MODERNIZATION-004
platforms: []
tags:
  - restore
  - imap
  - silent-failure
  - checkpoint
id: BUG-036
title: A restore that loses its mail connection part-way skips every remaining message and still reports success
domain: build
origin: code-review
updated_at: '2026-12-23T02:56:33.310Z'
---

# BUG-036: A restore that loses its mail connection part-way skips every remaining message and still reports success

## Description

During a restore the worker fetches each message's body from the mail server and inserts it into the phone. If a fetch fails, the message is skipped and the loop goes on. If the failure is a lost connection, every later fetch fails too, so the loop skips all remaining messages, then clears the restore checkpoint and returns success. The screen then shows a finished restore. The user is not told that messages are missing.

Found by the depth-check gate of story U-081's plan (2026-12-22) and confirmed by that plan's author and by the orchestrator, each by reading the code at commit `9a455b6b`. **Not run**: no test and no device observation.

What the code does, step by step:

1. **The fetch error is swallowed.** `app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java:299-316`, `importMessageBody`: a `MessagingException`, an `IOException` or an `IllegalArgumentException` is logged as an error and turned into a failed import result.
2. **Every later message fails too.** By the planner's reading of the vendored mail library, an I/O error closes the IMAP folder (`ImapFolder.java:1377-1387`) and each later fetch then fails at once because the folder is not open (`:668`, `:1371-1375`). Nothing in the restore loop reopens it.
3. **The loop goes on.** `app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt:530-533`, `importMessage`: a failed import returns without an insert and without a checkpoint write; the only trace is a line written when verbose logging is on.
4. **It ends as finished.** The checkpoint is cleared (`RestoreWorker.kt:342`) and `Result.success` is returned (`:344-349`) with the state "finished". The result carries the count of rows actually restored, but nothing says that others failed.
5. **No retry is asked for,** so the retry cap of BUG-030 and story U-081 plays no part. A restore has no network constraint, so WorkManager does not stop it when the network goes either.

The same path makes a single unreadable message a silent skip. That may be wanted for one malformed message; it is not wanted for a lost connection.

## Steps to Reproduce

By reading; a device run needs the network to be cut during a restore, which is a system setting on the emulator.

1. Start a restore of a mailbox with many messages.
2. Cut the connection to the mail server after some messages are restored.
3. Observe: error lines `importMessageBody: … for uid=…` for each remaining message, then `RestoreWorker: finished (restored=<n>, …)` with a count below the number of messages, a cleared checkpoint, and the screen showing a finished restore.

## Expected Behavior

A restore that could not fetch messages because the connection was lost does not end as a success. It asks for a retry (within the rule of story U-081) or ends as a failure the user sees, and keeps its checkpoint so that the next attempt resumes. A message that is itself unreadable may still be skipped, but the result says how many were skipped.

## Actual Behavior

Success, with the checkpoint cleared and no sign of the missing messages.

## Evidence

- `sdlc/artifacts/build/sprints/sprint-025/U-081/expert-depth-check.md`, "Observation for the orchestrator, outside this story".
- The plan author's reading in the hand-back of the plan's Amendment A1 (story U-081, plan section 8.4 has one line on it).
- Code at `9a455b6b`: the lines named above.

## Acceptance Criteria

- [ ] AC-1: a restore whose message fetches fail because the folder or connection is closed does not return success; a test with a transport that fails every fetch after the n-th proves it and fails on today's code.
- [ ] AC-2: the checkpoint written before the failure is kept, and a later restore resumes after it; a test proves it.
- [ ] AC-3: a single message whose fetch or conversion fails while the connection is good is skipped as today, and the result data carries the number of skipped messages; the screen shows it (wording to be settled with the product owner if a new text is needed).
- [ ] AC-4: a cancelled restore still ends as a cancellation (story U-074), and a retry request goes through the helper of story U-081.
- [ ] AC-5: existing tests pass unchanged except where a criterion above names a change; the count rule applies.

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: if the import result gains a reason (connection lost versus message unreadable), the transport port's contract and every implementation and test double follow.

## Impact Analysis

The restore worker, the mail transport's import result and their tests; possibly one new string for the number of skipped messages. The scheduler contract's error handling names what a restore reports: check it at version 5 before the fix is designed.

## Suggested Approach

Advisory. Tell a connection-level failure from a message-level one in the import result (the exception's type, or whether the folder is still open); on a connection-level failure stop the loop, keep the checkpoint and ask for a retry through the helper of story U-081; count message-level skips and return the count. Build after story U-081.

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java` | Every fetch error becomes the same failed import | Tell the two kinds apart |
| `app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt` | Skips a failed import and finishes as success | Stop on a lost connection; count skips |

## Existing Behavior to Preserve

- A restore resumes from its checkpoint after a stop or a retry.
- Duplicate checks keep a repeated restore from inserting a message twice.
- One unreadable message does not stop a restore.

## Verification Steps

Written with the story that takes this bug.

## Root Cause Analysis

Not done beyond the Description. Whether the legacy restore service behaved the same way was not checked.

## Technical Context

- Recovery today: starting the restore again begins at the first message, and the duplicate checks skip rows that are already on the phone, so nothing is lost for good; the user just is not told to do it.

## Supporting Documentation

- Story U-081 and its plan; BUG-030; contract CNTR-MODERNIZATION-004 (error handling of a restore).

## Implementation Notes
<!-- Added by agents during build -->

**Added by the orchestrator on 2026-12-24 (BUG-045 closed, commit `0f6934be`; its security review, SR-2, and code review, O-1):** since BUG-045 the screen shows the number a restore really inserted ("Successfully restored k items") instead of a fixed 0. For the case of this record that makes the text more exact and no more honest: after a lost connection it gives the true k, still as a success, with no sign that other messages were not restored. Unverified, from the code review: if the app loses the default-SMS role during a restore, a rejected insert could be counted as one restored item (`RestoreWorker.kt:461-463`); the planner of this record's fix reads it.

**Added by the orchestrator on 2026-12-24 (BUG-051 closed, commit `2098f2e0`; its plan, section 6 and SC-4; ruling 191):** the upload's sibling in the restore. `ImapFolder.fetch` (`:734`) and `fetchPart` (`:821`) read the server's replies by hand and do not test the final one, as `appendMessages` did not before BUG-051. A fetch the server refuses is taken for done: the message is skipped and the restore still reports success. BUG-051 corrected `APPEND` only (its AC-7 lists every such place). The cure there, six lines that throw on a final reply that is not `OK`, is the model; the tests' scripted mail server (`ScriptedImapServer.kt`) can play a refused fetch.

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

- Severity medium: a restore can end incomplete while the app says it finished; the data is still on the mail server and a second restore completes it.
- Placement: after story U-081 (the retry helper) and before story U-073's device checks if the sprint has room; otherwise the next sprint. Not yet planned.
- Not verified: a run of this case; whether an existing test covers part of it; how long the first failing fetch waits before it errors.

### Addendum of 2026-12-27

The product owner takes this bug into sprint 026, together with BUG-018 and BUG-040, because all three change the restore worker.
