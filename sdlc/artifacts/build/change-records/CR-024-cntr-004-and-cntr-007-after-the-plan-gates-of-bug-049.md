---
status: implemented
severity: medium
artifact_type: change-request
requirements: []
design_docs:
  - DES-MODERNIZATION-005
  - DES-MODERNIZATION-009
related_stories:
  - BUG-049
  - U-086
  - U-088
  - U-089
tags:
  - change-record
  - modernization
  - cntr-004
  - cntr-007
  - backup-scheduler
  - mail-transport
  - cancellation
id: CR-024
title: 'CNTR-MODERNIZATION-004 v7 and CNTR-MODERNIZATION-007 v4 corrected in place after the plan gates of BUG-049: the close at a cancel comes after a grace of 2 s; a read behind a full send buffer is not ended by a close; what was shown'
type: DCR
domain: change-records
summary: 'CNTR-MODERNIZATION-004 (v7) and CNTR-MODERNIZATION-007 (v4), which CR-023 corrected before BUG-049 is built, are corrected again in place after the first round of the plan gates of BUG-049 (ruling 213): the close at a cancel comes after a grace of 2 s in which the work of the run may end by itself, so that an upload the server confirms in time is recorded and not uploaded again; a read behind a full send buffer on an encrypted connection is not ended by a close; known gap 8 also names the XOAUTH2 login; what was shown (ten tests; the runs of the plan gates). No version step.'
updated_at: '2026-12-26T00:49:39.076Z'
---

# CR-024: The close at a cancel comes after a grace of 2 s; a close does not end a read behind a full send buffer; CNTR-MODERNIZATION-004 v7 and CNTR-MODERNIZATION-007 v4 are corrected in place before BUG-049 is built

## Metadata

| Field | Value |
|-------|-------|
| **CR Number** | CR-024 |
| **Type** | DCR (Design Correction): texts that CR-023 wrote into two approved contracts, two designs and a story say what the planned code of BUG-049 no longer does, or say less than a run of the plan gates has shown |
| **Severity** | Medium |
| **Status** | Draft, third round of 2026-12-25 (the second review pass: PASS, no Blocker and no Should; its five Coulds taken); before it two rounds; frontmatter `status` is the record of state |
| **Reported By** | Requirements Analyst, on the orchestrator's instruction (ruling 213 (7)) |
| **Date Reported** | 2026-12-25 |
| **Source** | Sprint work: the first round of the plan gates of bug record BUG-049 (`plan-review.md`, `contract-verification.md`, `expert-depth-check.md`, all three FAIL, none on the design); the orchestrator's rulings 213 and 214 (the sixth and the seventh note of 2026-12-25 in the bug record); the plan's Amendment A3 (blob `a2173d5f5599a3b625f3828f2295706727507bc6`), its section 11, "For the change record CR-024"; the review of this record and the orchestrator's ruling 215 (the eighth note) |

**This record corrects in place** the texts that the first part of CR-023 wrote, in the documents as they stand at `05c80659`. **It takes no version step** (ruling 214 (2)): CNTR-MODERNIZATION-004 stays at v7 and CNTR-MODERNIZATION-007 at v4, each with one new item in its changelog. It is applied before the second round of the plan gates. It has no close-out edits of its own; it leaves the six close-out edits of CR-023 as they are and says how CR-023's close-out is run after it. **The record changes no code and no test.**

Line numbers of documents are at `05c80659` (`HEAD` when this was written); line numbers of code are at the same commit, whose code is that of `8e441332`. "The bug record" = BUG-049; "the plan" = `sdlc/artifacts/build/sprints/sprint-025/BUG-049/plan.md` with its Amendment A3; "the three reports" = `plan-review.md`, `contract-verification.md` and `expert-depth-check.md` in the same folder, all written against the plan's Amendment A2 (blob `016bfb58215b88cab9884960e49facb07a531eec`). `BW`, `WC` = `BackupWorker.kt`, `WorkerCancellation.kt` in `app/src/main/java/com/zegoggles/smssync/service/`; `Conn`, `Store` = `ImapConnection.java`, `ImapStore.java` in `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/`. Rulings are the orchestrator's; the one decision of the product owner in this matter is PO-S (BUG-049 is fixed in this sprint, before story U-073).

**Two rules are called "Rule 7".** CNTR-MODERNIZATION-004 has a Rule 7 (`cancel` is structured), and CNTR-MODERNIZATION-007 has a Rule 7 (closing a transport, and the time limits of a call). Every text here that crosses from one contract to the other names the contract.

---

## Third round (2026-12-25)

The second review pass (below, "Second pass") ended PASS, with no Blocker and no Should. This round takes its five Coulds and answers its three Observations. The reviewer's sections are not edited.

**The edits are 43, as in the second round. No id and no old text changed; no old text of CR-023's Z-1 to Z-6 is touched; the limits are ten and the known gaps eight.** Five new texts differ from the second round's: G-6, H-4, H-11, H-16 and H-17. The end blobs of the two contracts changed, and with them two of the four arguments for CR-023's close-out (those of CNTR-MODERNIZATION-004 and CNTR-MODERNIZATION-007); the table of blobs, the arguments and both outputs are those of this round. CR-023 is as the second round left it.

| Point | What changed | Edit |
|-------|--------------|------|
| Could 11 (the span in which a close leaves a stored message unrecorded) | "between the last byte of the upload and the return of its call: before the confirmation is read or, where the server names no id for the new message, in the search for that id which follows the confirmation" (read for this round: `ImapFolder.java:1231`). The same span in "Is this a change of meaning" and in the hand-over to U-089, 3 | G-6, H-11 |
| Could 12 ("arises") | "A second copy can arise when …": the server may not have stored the message, and whether it keeps two copies of one Message-ID is not known | G-6 |
| Could 13 (one phrase in both contracts) | "A cancel during an upload is an ordinary event, though not a frequent one" | H-11 |
| Could 14 ("after such an end") | "after a call that a limit has ended, as after any other I/O error" | H-16 |
| Could 15 ("the two known exceptions" read as a complete count) | "the known exceptions are two: …. The adapter translates only the library's checked exceptions, and nobody has searched the vendored library for every unchecked one; one more stands in the adapter itself and is not reached today: `openFolder` for a kind of message that has no folder name" (read for this round: `K9MailTransport.java:435-436`). Item 7 of the changelog of v4 says the same in short | H-17, H-4 |
| Observation, the levels of the four log lines | Taken: the hand-over to the device check, 2, names them (two at the verbose level, two at the debug level) | - |
| Observation, three long lines in Error Handling after H-17 | The new lines of H-17 are 103 characters at most; the section was not wrapped evenly before, and none of the plan's phrases is searched there. Rule 7 stays within 96 | - |
| Observation, DES-MODERNIZATION-005's risk row and the new part of limit (6) | No edit, as the reviewer judges: "a write that the server does not take" covers it as the contract now defines that limit | - |
| "For the planner", points 6 to 9 | Not this record's to cure. Scope Concern SC-4 points to them | - |

---

## Second round (2026-12-25)

The review of this record (below, "Review (2026-12-25)") ended FAIL on one Blocker in words; its runs of both scripts ended as this record said. Ruling 215 decided the points the review put to the orchestrator. This round takes the Blocker, all five Shoulds, all five Coulds and what the Observations ask of this record. The reviewer's section is not edited.

**Counts, ids and old texts.**

- **The edits are 43, not 39.** Four are new: **G-14** (limit (6)), **H-15** (known gap 6), **H-16** ("A call that a limit ends") and **H-17** (Error Handling of CNTR-MODERNIZATION-007). The script's first test asks for 43.
- **No id changed, and no old text of the 39 edits of the first round changed.** Fifteen of them have a new text that differs from the first round's: G-3, G-5, G-6, G-7, G-8, H-4, H-5, H-6, H-7, H-8, H-11, H-12, J-3, L-2 and Y-1 (G-5, G-7, H-5, H-7 and Y-1 only in the rulings they name).
- **No old text of CR-023's Z-1 to Z-6 is touched,** as before; the script tests it.
- **The accepted limits of Rule 9 are still ten and the known gaps of Rule 7 still eight,** with the same numbers. The state without a cancel is a part of limit (6) and of known gap 6, not a limit of its own. The plan's searches for "(10) A stop by the system does not reach" and "Known gap 8:" answer as before.
- **All end blobs changed** but those of DES-MODERNIZATION-009, and with them three of the four arguments for CR-023's close-out. The table of blobs, the arguments and both outputs are those of this round.
- **In CR-023** the close-out table's row on the rulings and two rows and one paragraph of the addition changed (rulings 208 to 215; the two sentences of the plan that QA does not copy; a line on the row of search 2). Nothing else.

**The Blocker and the Shoulds.**

| Point | What it said | What changed | Edit |
|-------|--------------|--------------|------|
| B-1; ruling 215 (2) | "a server that takes longer than 2 s over what the run has in flight" names the wrong measure and the wrong party | Both contracts now say: the 2 s count from the cancel; what must end in them is the rest of the pass of the loop that is in flight (reading and converting the message, opening its folder, the upload, its confirmation); there is no check for a cancel between the head of the loop and the upload; a second copy arises when that rest lasts longer than 2 s and the close then falls between the upload's last byte and its confirmation; a large message on a slow uplink or the first message of a run can do it; reasoned, run by nobody | G-6, H-11; H-12 (c); J-3; L-2; "Is this a change of meaning"; the hand-overs to U-089 and to the device check |
| Should 1; ruling 215 (3) | The 120 s of case (b) stated flat, limited only at the end of a bracket | The sentence that states what follows the read's end now carries the condition: with the engine kind the run ends and the turn is free; with a TLS whose second close waits behind the first the run's thread stays and the turn stays taken; unknown for the file-descriptor kind. That the read itself ends by its 120 s stands flat (shown on both) | G-8, H-8, H-6, L-2; the hand-over to U-089, 2 |
| Should 2; ruling 215 (3) | The same state without a cancel is a further case, older than the fix; the reason given for leaving K-6 was doubtful | Stated under "Without a cancel", as a part of limit (6) and of known gap 6, marked "reasoned …, run by nobody; as before v7" (v4 in the other contract). Limit (1) and known gap 1, case (b), point to it. "Not edited, and why" corrected | G-14, H-15; G-8, H-8; H-12 (c) |
| Should 3; ruling 215 (1) | "A change of the phone's messages … enqueues `INCOMING` anew" is wider than the code; "an automatic backup" took in `REGULAR` | "Why a grace" names the cancels that there are ("Stop", a new start of the same kind, a stop by the system of a long automatic run, the content trigger firing again while an `INCOMING` backup still runs; the trigger is a periodic request of 15 minutes) and calls a cancel during an upload ordinary, not frequent. No text says that an arriving SMS cancels a running backup. H-11 says "no rare event" and points to Rule 9 | G-6, H-11; "Description" |
| Should 4; ruling 215 (3) | The planner's third probe cited for its good half only; "the one known exception is a malformed reply" contradicted by it | H-12 (b) cites the probe whole; "A call that a limit ends" says what a later call on the same folder can do; Error Handling names it as the second known exception | H-12, H-16, H-17 |
| Should 5; ruling 215 (3) | "Is this a change of meaning" compared with CR-023's words, not with the app as it is | Rewritten: against today's app a cancel can now leave a second copy, which it could not before | the section |

**The Coulds and the Observations.**

| Point | Taken? | Where, or why not |
|-------|--------|-------------------|
| Could 6 (the times of limits (2) to (4) count from when?) | Taken, in other words | G-6: "A connect, a lookup or a pause of limits (2) to (4) can still begin inside the grace, so counted from the cancel their times can be up to 2 s longer." The reviewer's "count from the close" is not exact for a connect that began before the close |
| Could 7 (a second path on which the library drops a connection) | Taken | H-6: "two such paths (read, not run)"; read for this round in `Store:318-334`: `getConnection()` closes a pooled connection only at an I/O error |
| Could 8 (J-3: "both shown with transport doubles") | Taken | J-3 |
| Could 9 (H-12 (c): "the grace near its 2 s in the app") | Taken | H-12 (c): "through the worker (the model in (b) is of the helper alone)" |
| Could 10 (the lines `exit code`) | Taken | "The output": they stand in brackets, and the text above the first block says whose they are |
| Observation, the brief's nine remarks | Nothing to do | - |
| Observation, CR-023's script | Nothing to do | - |
| Observation, items 6 and 7 after CR-023's close-out | Taken in part | Item 7 of each changelog now says "before bug record BUG-049 was built" and no longer "before any code had reached v7", so it reads right before and after the close. The order of the two items stays: item 6 cannot be moved without an old text of a Z edit |
| Observation, CR-023's row for search 2 | Taken | A paragraph in CR-023's addition names the sentence meant; the row is not changed |
| Observation, for the planner | Passed on | Scope Concern SC-4 now has five points |

---

## Finding

### Description

CR-023 brought the two contracts to v7 and v4 before BUG-049 is built: they state the target, and a note of open code in each says that the code is not there yet. The plan gates then read the plan against those texts, and ran the planned code outside the app. Three things followed, and ruling 213 decided each.

1. **The planned code changed in four places** (the plan's Amendment A3), and one of them changes a MUST of both contracts. The close at a cancel no longer comes "at once": the thread that a cancel starts first waits up to 2 s for the run's work to end by itself, and closes only if it has not (ruling 213 (4); the figure: ruling 214 (1)). The reason is the depth check's finding S-1: a close that comes at once cuts an upload between its last byte and the server's confirmation, which is where a run spends most of its time; the server has the message, the app records nothing, and the next backup uploads it again. Such a cancel is an ordinary event, though not a frequent one (ruling 215 (1), which corrects the reason that ruling 213 (4) gave: an SMS that arrives does not cancel a running backup; the cancels are "Stop", a new start of the same kind, a stop by the system of a long run, and the content trigger firing again while an `INCOMING` backup still runs). The three other changes of the code make sentences of the contracts true that were not (every later operation after a close fails with a `MailException`; no read begins after the limit for the answer, also where the library skips; a close closes every connection although one close throws) and need no new words there.
2. **A run of the depth check refutes one sentence that both contracts share** (its finding M-1; ruling 213 (3)). Rule 9 and Rule 7 say that a thread which waits in a read gets an error at the close. That is untrue while the send buffer of an encrypted connection is full: the close of a TLS socket writes a closing alert before it closes the socket, that write waits for room, the close does not return, and the reader is not released. And "a close whose closing alert cannot be written was not run", in accepted limit (5), in known gap 5 and in "What was shown", is no longer true: it was run, on both desktop TLS implementations, through the mail library.
3. **Several sentences say less than is known, or name one case of two:** known gap 8 names the upload and not the XOAUTH2 login, which answers a repeated continuation request in the same way (contract verification, S-2); "no connection of that transport is left open" lacks the connection that the library drops without closing it (all three reports); "its one caller is `BackupWorker`" and the bracket "(no backup type is enabled, or the transport cannot be created)" read wider than the code (contract verification, O-1 and C-2); "What was shown" names seven tests' worth of evidence where there will be ten, two figures of the tests that have changed, and "one of the two kinds of socket" where the platform's sources now say which kind each Android level makes (depth check, S-3).

The plan lists twenty rows of such sentences. This record takes all twenty, words them itself, and adds what the three reports and a reading of the documents show beyond them ("Against the plan's twenty rows", below).

### Is this a change of meaning for the user?

Yes. The comparison that matters is with the app as the owner runs it today, not with CR-023's words, which were never built (the review's Should 5; ruling 215 (3)).

- **Against the app as it is: a cancel can now leave a second copy of a message, which it could not before.** Today a cancelled backup finishes the upload in flight, however long that takes, and records it; that is also why it can hang and keep every later backup waiting. With BUG-049 a cancel waits 2 s. If what the run has in flight ends in that time, nothing changes. If not, the connection is closed; when the close falls between the last byte of an upload and the return of its call (before the confirmation is read, or in the search for the new message's id that can follow it), the message can be on the server without being recorded, and the next backup then stores it a second time. That needs no slow server: a large message on a slow uplink, or the first message of a run, whose folder has to be opened first, can do it (reasoned from the planned code; run by nobody). This is the price of giving the turn back, and it is what the owner is told. Whether the owner's server keeps one copy or two of the same message is not known; both uploads carry the same Message-ID.
- **Against CR-023's words ("at once") it is the smaller price:** with a close at once, every cancel that fell into the wait for a confirmation would have cut it. The grace costs up to 2 s more before a hung run gives its turn back; the bound of 5 s stands and holds those 2 s.
- **One more case is stated in which a cancel does not free the turn within 5 s:** a read on an encrypted connection whose send buffer is full. It is narrow. With the kind of socket that current Android makes, as far as it was run, the turn is free when the read ends by its 120 s; with the other outcome that was seen, it stays taken.
- **One case is stated that is as old as the code and has nothing to do with a cancel:** the same full send buffer in a run that nobody cancels (limit (6)). Reasoned, run by nobody.

No operation, signature, value, variant, invariant or exception mapping changes.

### Source of Truth

| Statement | Source |
|-----------|--------|
| The grace of 2 s before the close at a cancel; an eighth test and two more; the texts say when a second copy now arises | Ruling 213 (2) and (4); ruling 214 (1); the plan's Amendment A3, "The grace's figure: 2 s", and its sections 3.1, 3.3 and 3.7 |
| A read behind a full send buffer is a stated limit, joined to limit (1) and known gap 1 | Ruling 213 (3); `expert-depth-check.md`, finding M-1 and section 2 |
| "Every later operation … fails, with a `MailException`" stays and becomes true by code | Ruling 213 (1); the plan's change 1 (`Conn`, the check at the head of `open()`) |
| Known gap 8 names the XOAUTH2 login; the duties that nothing shows stand in "What was shown"; the kind of socket Android makes; the closing thread that stays | Ruling 213 (6); `contract-verification.md`, S-2 and S-3; `expert-depth-check.md`, S-3 and S-4 |
| This record exists, corrects in place, takes no version step, and is applied before the gates' second round | Ruling 213 (7); ruling 214 (2) |
| CR-023's close-out table is corrected by a dated addition in CR-023 | Ruling 214 (3) |
| Where a cancel during an upload comes from; that it is ordinary and not frequent; no text says that an arriving SMS cancels a running backup | Ruling 215 (1) |
| What a second copy after a cancel needs: the rest of the pass in flight lasts longer than 2 s, and the close falls between the upload's last byte and its confirmation | Ruling 215 (2); the review, B-1 |
| The 120 s of case (b) conditioned where they are stated; the same state without a cancel stated as reasoned; the third probe cited whole; the comparison with today's app | Ruling 215 (3); the review, Shoulds 1, 2, 4 and 5 |

### Evidence

What the three reports ran or read is theirs; this record repeated none of it. What this record read itself is marked.

| # | Fact | Where | Kind |
|---|------|-------|------|
| 1 | With a full send buffer on an encrypted connection the close did not return and the reader was not released. Conscrypt 2.8.0's engine socket: the run's thread ended 117.5 s after the close began, with "Read timed out", and its own close took 0.5 ms; the first closing thread was still in the write of the alert. The desktop Java runtime's TLS: the run's thread had not ended 131 s later; after its time-out its own close waited behind the first one. With 8 KiB less in the buffer the close took about 2 ms and the reader was released | `expert-depth-check.md`, M-1 | run by the gate, desktop, loopback |
| 2 | A blocked write on TLS, through the library, on both implementations: the close had not returned after 5 s. A second close beside it waited too (desktop Java runtime) or returned at once (Conscrypt) | the same, section 2 | run by the gate |
| 3 | 30,000 runs of a backup's sequence of calls with a close at a random moment (12,500 unencrypted, 6,000 and 11,500 on the two TLS implementations): none left a connection open, hung, or ended with another class than the library's checked exception. A waiting thread was released within 0.24 to 3.54 ms; a connection being opened within 73.5 ms (unencrypted), 36.2 ms and 24.6 ms | the same, section 2 | run by the gate, **on the planned code of Amendment A2** |
| 4 | A race run of 6,400 rounds, three threads beside the close: of 288,000 operations begun after the close had returned none succeeded, and no connection was left open | `plan-review.md`, "How it was checked" | run by the gate, on the code of Amendment A2 |
| 5 | Which kind of TLS socket Android makes: API 24 has only the file-descriptor kind; API 26, 28 and 29 default to it; API 33 to 37 default to the engine kind; API 30 to 32 were not available. The engine socket's close writes what is pending before it closes the socket. The file-descriptor kind interrupts the pending read and write first; it ran nowhere | `expert-depth-check.md`, S-3 and section 5 | read by the gate in the platform's class files (API 24, 26, 28, 29, 33 to 37) and sources (API 34, 36, 36.1) |
| 6 | After a close, a second upload to a folder that was open threw an unchecked exception across the port in the code of Amendment A2; with the check at the head of `open()` all three uploads fail with the library's checked exception | `contract-verification.md`, B-1 (read); the plan, Amendment A3, the third library probe (run by the planner) | read, then run |
| 7 | The XOAUTH2 login writes an empty line for every continuation request that carries one element, and goes on reading until a tagged reply | `Conn:374-399` (the write at `:391-393`) | **read for this record** |
| 8 | The check of the settings opens a connection, runs the discovery of the special folders and closes the connection only if that discovery returns; its one `catch` is for an I/O error and closes nothing. The discovery sends a `LIST` only if the server offers SPECIAL-USE | `Store:306-316`, `:243-256` | **read for this record** |
| 9 | In the second pass after a refused login the second transport is created inside the `try` whose `catch` is for `MailException`; a refused XOAUTH2 login is a `MailException` by type and has no catch of its own there | `BW:511-535` (the creation at `:518`, the catch at `:532`) | **read for this record** |
| 10 | One pass of the loop: the check for a cancellation stands at its head; then the message is read and converted, its folder opened and the message uploaded, with no further check before the upload has returned. The next check after it is the publishing of the progress | `BW:381`, `:383-396`, `:472-473`, `:416` | **read for this record** |
| 11 | `INCOMING` is enqueued as unique work with `REPLACE` by the worker that the content trigger starts. The content trigger is a periodic request with the smallest period WorkManager allows, 15 minutes; story U-086's fact F-3 records that it "runs at most every 15 minutes". How WorkManager times a periodic request that carries a content trigger was not read in the library | `scheduler/WorkManagerScheduler.kt:126`, `:163`, `:226-240`; `worker/BackupTriggerWorker.kt:68` | **read for this record** (second round) |
| 12 | The planned code has `CANCEL_GRACE_MS = 2_000L` and `workEnded.await(CANCEL_GRACE_MS` once each in `WC`, `public long skip(long count)` once in `Conn`, `catch (RuntimeException e)` once in `Store`, and `failIfAborted();` twice in `Conn`. None of the first four strings stands in those files at `05c80659` | the plan, section 4 (`:481`, `:524`, `:584`, `:631`, `:567`, `:576`); `git grep` at `HEAD` | counted in the plan's text for this record; the plan's tool was not applied |
| 13 | The tests set the limit for the answer to 1.5 s and 4.5 s (`TRICKLE_LIMIT_MS = 1_500`, `SLOW_LIMIT_MS = 4_500`) | the plan, the text of `HungConnectionTest.kt` (`:1068`, `:1070`) | read for this record |
| 14 | A read that fails with an I/O error, a time-out among them, makes the connection close itself before the error is thrown on: first the input stream, then the output stream, then the socket, on the calling thread | `Conn:722-735`, `:635-646` | **read for this record** (second round); what that close then does behind a full send buffer is reasoning, the review's and this record's |
| 15 | `getConnection()` tests a pooled connection with `NOOP` and closes it only at an I/O error; a `NO` or `BAD` leaves the method by a checked exception, and the connection is neither closed nor pooled | `Store:318-334` | **read for this record** (second round) |
| 16 | The planner's third probe, the limit for the answer and the folder that held the cut connection: the second and the third upload returned normally on the store's other pooled connection; with the server gone after the cut, the second upload failed with the checked exception and the third threw the unchecked "open() called after close()" | the plan, Amendment A3, "What was run" | run by the planner |

---

## Triage

- **Classification:** DCR, Medium. Two approved contracts hold a MUST ("at once") that the code as planned will not keep, and a sentence that a run has refuted. Nobody has built on v7 or v4: both carry their note of open code, no code has reached them, and the stories that follow (U-088, U-089, U-073) take their versions after them.
- **Why before the gates' second round:** the plan's start condition C2 reads both contracts for the grace and for the full send buffer, and reads this record's `status`. The gates verify the plan against the contracts as this record leaves them.
- **Why a record of its own and not a fifth round of CR-023:** CR-023's first part is applied (`05c80659`). Ruling 213 (7).

---

## Impact Analysis

### Layer Impact Matrix

| # | Layer | Affected? | Files | Occurrences | Action Needed |
|---|-------|-----------|-------|-------------|---------------|
| 1 | Rulings 213 and 214; the three reports; the plan's Amendment A3 | - | the bug record; `BUG-049/` | - | Ground truth |
| 2 | Contracts | YES | CNTR-MODERNIZATION-004 (Rules 7 and 9, Error Handling, Versioning, Changelog, Notes); CNTR-MODERNIZATION-007 (Rule 7, Versioning, Changelog, the backup example, Notes) | 14 and 17 edits | G-1 to G-14, H-1 to H-17 |
| 3 | Designs | YES | DES-MODERNIZATION-005 (the validation row, cancellation in the binding invariants, the risk row, the paragraph of CR-023); DES-MODERNIZATION-009 (the row of `close()`) | 7 and 2 edits | J-1 to J-7, N-1 and N-2 |
| 4 | Designs | NO | DES-MODERNIZATION-014 | 0 | Its note of CR-023 names the versions and Rule 9 "with the accepted limits stated there"; nothing in it is touched by rulings 213 and 214 |
| 5 | Requirements | NO | REQ-MODERNIZATION-020 and the other approved requirements of the domain | 0 | None speaks of closing, of a cancel's timing or of a send buffer (searched: "at once", "grace", "send buffer"); no requirement of `type: standard` exists |
| 6 | Story text (done) | YES | Story U-086, "Stated limits", 1, the addition of CR-023 | 2 edits | L-1 and L-2 |
| 7 | Bug record | YES | BUG-049, AC-5 | 1 edit | Y-1 |
| 8 | Change records | YES, by hand | CR-023: its close-out table and a dated addition (ruling 214 (3)) | - | Written into CR-023 by this record's author; see "CR-023's close-out after this record" |
| 9 | Change records | NO | CR-005, CR-006 (draft; their notes on the next free version) | 0 | No version step, so their notes stand. The passages of CNTR-MODERNIZATION-007 that they quote lie outside the lines this record changes (checked: see "Not verified", last item, for what was not) |
| 10 | Plan | For the planner | `BUG-049/plan.md` | 3 points | See "Against the plan", and Scope Concern SC-4 |
| 11 | Code, tests | NO | - | 0 | The code follows in BUG-049 |

### No version step (ruling 214 (2))

v7 and v4 state a target that no code has reached. This record corrects them in place: the "Current version" bullet of each contract says so, each changelog entry gets an item 7 that names this record, rulings 213 and 214 and what changed, and the Notes of each contract say it once more. One MUST of each contract is narrowed in time ("at once" became "after a grace of 2 s"); nothing else of the interface changes. The notes of the next free version in CR-005 and CR-006, the sprint plan's lines for U-088 and U-089 and the plan's start condition C2 keep their version numbers.

### Who reads the contracts

- **The plan gates of BUG-049, second round,** and the plan's start condition C2: four new searches, which the script of this record tests ("Applier's check").
- **Stories U-088 and U-089** (planned after BUG-049): hand-overs below.
- **Story U-073** (the raise of the libraries): hand-over below.
- **The move to the current mail libraries** (REQ-MODERNIZATION-019, Part B): Rule 7 binds the replacement. Known gap 1 now says what has to be found out anew for a new library: whether its close writes before it closes the socket.

---

## Proposed Change

### How the edits are written

As in CR-023. Each edit names its document by a key, its place at `05c80659`, an old text and a new text. The old text stands exactly once in its document; the new text takes its place. The edits of one document do not overlap; their order does not matter (the script tries both directions). No edit leaves its old text standing. A document keeps its own line endings.

| Key | Document |
|-----|----------|
| `CNTR-004` | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` |
| `CNTR-007` | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-007-mail-transport.md` |
| `DES-005` | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-005-workmanager-scheduler-design.md` |
| `DES-009` | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-009-mail-acl-k9-unpin-design.md` |
| `U-086` | `sdlc/artifacts/build/sprints/sprint-025/U-086-backups-wait-for-one-another.md` |
| `BUG-049` | `sdlc/artifacts/build/sprints/sprint-025/BUG-049-one-hung-network-call-stops-all-later-backups-until-the-process-ends.md` |

**Forty-three edits in six documents:**

| Edit | Document | What |
|------|----------|------|
| G-1 | CNTR-MODERNIZATION-004 | Frontmatter, `change_records` |
| G-2 | CNTR-MODERNIZATION-004 | Versioning, Current version: corrected in place |
| G-3 | CNTR-MODERNIZATION-004 | Changelog of v7: a new item 7 after item 6 (item 6, which Z-2 of CR-023 changes, stays as it is) |
| G-4 | CNTR-MODERNIZATION-004 | Rule 7: when the worker closes, and the read that a close does not end |
| G-5 | CNTR-MODERNIZATION-004 | Rule 9, "Giving the turn back": the records and rulings it names |
| G-6 | CNTR-MODERNIZATION-004 | Rule 9: the close at a cancel comes after a grace of 2 s; the bound of 5 s and what it is made of; what this rests on |
| G-7 | CNTR-MODERNIZATION-004 | Rule 9, the accepted limits: the rulings they rest on |
| G-8 | CNTR-MODERNIZATION-004 | Rule 9, limit (1): two cases, a blocked write and a full send buffer |
| G-9 | CNTR-MODERNIZATION-004 | Rule 9, limit (5): a close that cannot write its closing alert was run |
| G-10 | CNTR-MODERNIZATION-004 | Rule 9, limit (8): the login by XOAUTH2; what a cancel ends |
| G-11 | CNTR-MODERNIZATION-004 | Error Handling, "What the worker does when its job is cancelled": when a close produces the exception; the second pass |
| G-12 | CNTR-MODERNIZATION-004 | Notes, Status bullet |
| G-13 | CNTR-MODERNIZATION-004 | Notes, the bullet of v7: the correction |
| G-14 | CNTR-MODERNIZATION-004 | Rule 9, limit (6): the same state without a cancel, where the library's own close waits (reasoned; run by nobody) |
| H-1 | CNTR-MODERNIZATION-007 | Frontmatter, `change_records` |
| H-2 | CNTR-MODERNIZATION-007 | Versioning, Current version: corrected in place |
| H-3 | CNTR-MODERNIZATION-007 | Versioning, Current version: where `close()` is called |
| H-4 | CNTR-MODERNIZATION-007 | Changelog of v4: a new item 7 after item 6 (item 6, which Z-4 of CR-023 changes, stays as it is) |
| H-5 | CNTR-MODERNIZATION-007 | Rule 7, its heading: the records and rulings it names |
| H-6 | CNTR-MODERNIZATION-007 | Rule 7, "`close()`", "A call in flight" and "Who closes": the full send buffer; the grace of 2 s; who waits; a connection the library drops |
| H-7 | CNTR-MODERNIZATION-007 | Rule 7, "Known gaps": the rulings they rest on |
| H-8 | CNTR-MODERNIZATION-007 | Rule 7, known gap 1: two cases, a blocked write and a full send buffer |
| H-9 | CNTR-MODERNIZATION-007 | Rule 7, known gap 5: a close that cannot write its closing alert was run |
| H-10 | CNTR-MODERNIZATION-007 | Rule 7, known gap 8: the login by XOAUTH2 repeats too (the title stays) |
| H-11 | CNTR-MODERNIZATION-007 | Rule 7, "Rule 6 stands": when a cancel now leaves a second copy |
| H-12 | CNTR-MODERNIZATION-007 | Rule 7, "What was shown": ten tests; the planner's probes and those of the plan gates; what nothing shows; the kind of socket on Android |
| H-13 | CNTR-MODERNIZATION-007 | Example, backup write path: when the worker calls `close()` |
| H-14 | CNTR-MODERNIZATION-007 | Notes, the one-line note |
| H-15 | CNTR-MODERNIZATION-007 | Rule 7, known gap 6: the same state without a close by the engine, where the library's own close waits (reasoned; run by nobody) |
| H-16 | CNTR-MODERNIZATION-007 | Rule 7, "A call that a limit ends": what a later call on the same folder can do |
| H-17 | CNTR-MODERNIZATION-007 | Error Handling: a second known exception to "all failures are a `MailException`"; the two are not a complete count |
| J-1 | DES-MODERNIZATION-005 | Frontmatter, `change_records` |
| J-2 | DES-MODERNIZATION-005 | Design Validation, the row of BUG-049: the record it names; the reply that never comes; the 5 s hold the grace |
| J-3 | DES-MODERNIZATION-005 | Design Validation, the same row: ten tests, the grace, every later call, the limits of the tests, what no test shows |
| J-4 | DES-MODERNIZATION-005 | Binding invariants, cancellation: the grace, and the read that a close does not end |
| J-5 | DES-MODERNIZATION-005 | Risks table, the row on a blocked call: the grace, and the full send buffer |
| J-6 | DES-MODERNIZATION-005 | Risks table, the same row: a close that waits was seen |
| J-7 | DES-MODERNIZATION-005 | Notes, the paragraph of CR-023: the correction (the sentence that Z-5 of CR-023 changes stays as it is) |
| N-1 | DES-MODERNIZATION-009 | Frontmatter, `change_records` |
| N-2 | DES-MODERNIZATION-009 | The table of port operations, the row of `close()`: when it can wait (the end of the row, which Z-6 of CR-023 changes, stays as it is) |
| L-1 | story U-086 | Frontmatter, `change_records` |
| L-2 | story U-086 | Stated limits, 1, the addition of CR-023: a close that waits was seen; the grace |
| Y-1 | bug record BUG-049 | AC-5 names the second change record |

### The words for the grace and for the full send buffer

The plan's start condition C2 searches both contracts for two phrases, each on one line. This record uses them as proposed, so C2 needs no amendment:

- **"a grace of 2 s"**: in CNTR-MODERNIZATION-004, Rule 9 (G-6: "the worker MUST close every mail transport on which the run has called an operation, after a grace of 2 s in which the run's work may end by itself") and Rule 7 (G-4); in CNTR-MODERNIZATION-007, Rule 7, "Who closes" (H-6: "At a cancel it closes after a grace of 2 s in which the run's work may end by itself, and not before"), and in the comment of the backup example (H-13).
- **"send buffer is full"**: in CNTR-MODERNIZATION-004, Rule 9, limit (1), case (b) (G-8: "no thread writes, but the connection's send buffer is full"); in CNTR-MODERNIZATION-007, Rule 7, known gap 1, case (b) (H-8, the same words), and in "`close()`" and "A call in flight" (H-6).

Rule 9 of CNTR-MODERNIZATION-004 is one line, so every phrase of it is found on one line. CNTR-MODERNIZATION-007 is wrapped at 96 columns; the script tests that each phrase stands unbroken on a line there, together with the six phrases that CR-023's script and the plan's C2 already search ("Known gap 8: a go-ahead that is repeated" and "MUST close each transport it has used for a backup" among them, which is why H-10 keeps the title of known gap 8 and H-6 the first line of "Who closes").

### Against the plan's twenty rows

The rows are those of the plan's section 11, "For the change record CR-024". "Taken" means the substance; the words are this record's.

| Row | Edit | Taken, and where this record departs |
|-----|------|--------------------------------------|
| 1, 2 | H-6 | Taken. "Who closes" also says who waits (the thread of the close, never the thread that cancels) and that the MUST is "after the grace, and not before" |
| 3 | H-6 | Taken, with the one path named as this record read it (Evidence, 8): the library leaves the connection of its check of the settings open when the server offers the listing of the special folders and then refuses it |
| 4 | H-6 | Taken |
| 5 | G-8, H-8 | Taken, **with one departure.** The row says of case (b) "its read ends by the 120 s limit …, the run then ends as a cancellation and the turn is free". That is what the run with Conscrypt's engine socket showed. The run with the desktop Java runtime's TLS showed the opposite end: the read's time-out came, and the run's thread then waited in its own close behind the first and had not ended 131 s after the close began (Evidence, 1; the plan's own section 3.4 has it). Both texts say flat that the read ends by its 120 s, and say in the sentence after it that what follows depends on the kind of socket (second round; the review's Should 1; ruling 215 (3)) |
| 6, 7 | G-6 | Taken. The 5 s are said to hold the grace, the close and the unwinding, and room; the exception of limit (1), case (b), is named in the same place |
| 8 | G-6, H-12 | Taken, with the API levels as the report has them: read for API 24, 26, 28, 29 and 33 to 37, so API 25 and 27 are named as not read beside API 30 to 32 |
| 9 | G-9, H-9, H-12 | Taken. The two limits now say what a second close of such a connection did on each implementation |
| 10 | G-10, H-10 | Taken. **The title of known gap 8 stays as it is,** against the row's remark that it "may change": CR-023's script searches "Known gap 8: a go-ahead that is repeated" when it simulates and applies the close-out, and would report `BAD` |
| 11 | H-11, G-6 | Taken, **with another condition** (second round; the review's Blocker; ruling 215 (2)). The row says a second copy needs a server that takes longer than the grace "to confirm the upload in flight". It needs no slow server: the 2 s count from the cancel, what must end in them is the rest of the pass of the loop in flight, and one pass reads, converts, opens the folder and uploads without a check between (Evidence, 10). The texts say so, and say that it is reasoned and run by nobody |
| 12 | H-13 | Taken |
| 13 | H-3 | Taken; the helper is named, its file is not |
| 14 | G-11 | Taken, both halves: when a close produces the exception; and that only the run's first transport is created before the work |
| 15 | H-12 (a) | Taken. Ten tests; the figures 1.5 s and 4.5 s; what the eighth test asserts and that no injected fault proves the words on the thread and the turn |
| 16 | H-12 (b) | Taken, with the planner's third probe cited whole (second round; Evidence, 16), and **with one addition the row lacks:** the plan gates ran the planned library code as Amendment A2 had it, before ruling 213 changed it in three places. The text says so. The plan review's race run is named beside the depth check's. Scope Concern SC-3 |
| 17 | H-12 (c) | Taken, and two more things are named as reasoned and run by nobody: when a cancel still leaves a second copy, and what the library's own close of a connection does after a read's time-out behind a full send buffer when no close by the engine came first (stated in limit (6) and known gap 6 since the second round: G-14, H-15) |
| 18 | J-2, J-3 | Taken |
| 19 | J-4, J-5, N-2 | **Departs in two points.** The row calls the grace optional in DES-MODERNIZATION-005; this record adds it to both sentences that say when the worker closes, and adds the full send buffer to the accepted limits named there. The row says DES-MODERNIZATION-009 has no sentence that Amendment A3 touches; its row of `close()` says "It can wait: the close of an encrypted connection does not return while another thread's write on it is blocked", which is one case of two (N-2). DES-MODERNIZATION-014: no edit, as the row says |
| 20 | L-2 | Taken; the words "none was seen" are removed, and the correction is dated |

**Beyond the twenty rows:**

| What | Edit | From |
|------|------|------|
| CNTR-MODERNIZATION-004, Rule 7, says when the worker closes and which calls end; it needs the grace and the read that does not end | G-4 | this record's search for every sentence on when the close at a cancel happens |
| "A call in flight" and Rule 9 each say that a thread which waits in a read gets an error; each gets its exception in the same place | H-6, G-6 | depth check, M-1 ("the same in Rule 7, 'A call in flight'") |
| "A cancel ends (7) and (8)" is untrue behind a full send buffer | G-10 | this record |
| The same full send buffer in a run that nobody cancels: the library's own close after the read's time-out waits, on the run's thread, and the turn stays taken. Reasoned, run by nobody; as at `05c80659`. A part of limit (6) and of known gap 6, so that the limits stay ten and the gaps eight | G-14, H-15 | the review, Should 2; ruling 215 (3) |
| After an I/O error and a connection that cannot be made again, a third call on the same folder throws an unchecked exception across the port; Error Handling called a malformed reply "the one known exception" | H-16, H-17 | the review, Should 4; ruling 215 (3); Evidence, 16 |
| The times of limits (2) to (4), counted from the cancel, can be up to 2 s longer | G-6 | the review, Could 6 |
| DES-MODERNIZATION-005's risk row says of a close that waits at the end of a run "not seen" | J-6 | Evidence, 1 (the desktop Java runtime's TLS) |
| "Nothing was run on Android" becomes untrue when the device step of ruling 213 (5) has run. The two places that this record rewrites anyway now say "nothing had been run on Android when this was written (2026-12-25)" and point to the bug record for what its check on a device saw | G-6, H-12 | this record; Scope Concern SC-5 |
| The frontmatter, the "Current version" bullets, the changelogs, the Notes, the paragraph of CR-023 in DES-MODERNIZATION-005, and AC-5 of the bug record name this record | G-1 to G-3, G-12, G-13, H-1, H-2, H-4, H-14, J-1, J-7, N-1, L-1, Y-1 | ruling 214 (2) |

**Not edited, and why:**

- **The two notes of open code** (CNTR-MODERNIZATION-004, item K-6; CNTR-MODERNIZATION-007) are not edited: K-6 cannot be changed without the old text of Z-1 of CR-023. K-6 says that the accepted limits (1), (6), (9) and (10) "describe the code as it is". For (6), (9) and (10) that holds, and limit (6) as G-14 has it says "as before v7" of its new part. For limit (1) it holds of case (a). Of case (b) it does not hold as the first round of this record claimed ("the turn, which today is free when such a read ends by its 120 s"): today no close by the worker comes first, so the library's own close is the first, and by the reasoning of limit (6) the turn then stays taken. Whether it does is not known (Scope Concern SC-2). Limit (1), case (b), therefore says so itself, in its last sentence before the bracket: "Without a cancel the same state is that of limit (6); so it is in the code that has not reached v7, where nothing closes at a cancel." With that sentence K-6's words are not misleading.
- **"Every later operation that needs the server fails, with a `MailException`"** (Rule 7, "`close()`"): ruling 213 (1). H-6 rewraps the bullet around it and keeps the sentence word for word.
- **Rule 6 of CNTR-MODERNIZATION-007 itself.** Its bracket on the two new ways to a second copy points to Rule 7, and "Rule 6 stands" there says when a cancel leads to one (H-11).
- **"The time limits of a call"** in Rule 7: the limit for the answer holds for a skip too, by code (the plan's change 3); the sentence "no read of the connection's stream begins later than 300 s" needs no new word.
- **The changelog entries of v7 and v4, items 1 to 6:** they record what CR-023 did. Item 7 of each records this record.
- **The adapter's javadoc** (contract verification, C-3): code, declined by the planner; no contract text.

### CNTR-MODERNIZATION-004, edits G-1 to G-14

**G-1. [CNTR-004] `:18-19` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-023
id: CNTR-MODERNIZATION-004
~~~
New:
~~~text
  - CR-023
  - CR-024
id: CNTR-MODERNIZATION-004
~~~

**G-2. [CNTR-004] `:310` — Versioning, Current version: corrected in place**
Old:
~~~text
- **Current version:** v7 (amended in place by CR-023, 2026-12-25). v7 is non-breaking
~~~
New:
~~~text
- **Current version:** v7 (amended in place by CR-023, 2026-12-25, and corrected in place by CR-024 on the same day, before any code had reached it). v7 is non-breaking
~~~

**G-3. [CNTR-004] `:320-321` — Changelog of v7: a new item 7 after item 6 (item 6, which Z-2 of CR-023 changes, stays as it is)**
Old:
~~~text
says how it differs.
- **v6
~~~
New:
~~~text
says how it differs. 7. **Corrected in place by CR-024 (2026-12-25; the orchestrator's rulings 213 to 215, after the first round of the plan gates of BUG-049), before bug record BUG-049 was built; no version step.** The close at a cancel comes after a grace of 2 s in which the run's work may end by itself, so that an upload which is confirmed in that time is recorded and not uploaded again; the 5 s of the bound hold the grace, and the rule says when a cancel can still leave a second copy (Rule 9; Rule 7). Accepted limit (1) has a second case, a read on an encrypted connection whose send buffer is full, which a close does not end; limit (5) no longer says that such a close was not run; limit (6) also names the library's own close of a connection after an I/O error; limit (8) also names the login by XOAUTH2. The limits are ten, as before. What Rule 9 rests on is named anew, with the runs of the plan gates and the kind of TLS socket that each Android level makes. Error Handling says when a close produces the `MailException` of a cancelled run, and that of a run's two transports only the first is created before the work. No operation, signature, `BackupType` value, `SchedulerState` variant or invariant changes; one MUST is narrowed in time ("at once" became "after a grace of 2 s"). Frontmatter: `CR-024` in `change_records`.
- **v6
~~~

**G-4. [CNTR-004] `:350` — Rule 7: when the worker closes, and the read that a close does not end**
Old:
~~~text
The worker therefore closes a backup's mail transports when the run's job is cancelled, whatever cancelled it: a call that waits for the mail server in a read or a TLS handshake then ends, and the run unwinds. A write that is blocked on an encrypted connection does not end, nor does a call outside the mail transport: such a run unwinds only when its call returns (Rule 9, "Giving the turn back" and its accepted limits; v7, CR-023).
~~~
New:
~~~text
The worker therefore closes a backup's mail transports when the run's job is cancelled, whatever cancelled it, after a grace of 2 s in which the run's work may end by itself: a call that then still waits for the mail server in a read or a TLS handshake ends, and the run unwinds. A write that is blocked on an encrypted connection does not end, nor does a call outside the mail transport: such a run unwinds only when its call returns. A read on an encrypted connection whose send buffer is full does not end either; it ends by its own time limit of 120 s (Rule 9, "Giving the turn back" and its accepted limits; v7, CR-023 and CR-024).
~~~

**G-5. [CNTR-004] `:352` — Rule 9, "Giving the turn back": the records and rulings it names**
Old:
~~~text
**Giving the turn back (v7, CR-023; bug record BUG-049; rulings 208 to 211).**
~~~
New:
~~~text
**Giving the turn back (v7, CR-023 and CR-024; bug record BUG-049; rulings 208 to 211 and 213 to 215).**
~~~

**G-6. [CNTR-004] `:352` — Rule 9: the close at a cancel comes after a grace of 2 s; the bound of 5 s and what it is made of; what this rests on**
Old:
~~~text
the worker MUST close every mail transport on which the run has called an operation, at once (CNTR-MODERNIZATION-007 v4, its Rule 7; from a thread of its own, because the close can wait and the thread that cancels must not). A thread of the run that waits in a read or in a TLS handshake on a mail connection, or in a write on an unencrypted one, then gets an error; the run ends as a cancellation (Error Handling), and its turn is free within 5 s of the cancel. What this rests on: a test of the app shows it for a read on an unencrypted connection to the loopback address. A probe outside the app saw a read and a handshake end within milliseconds of the close on a connection that was encrypted from the start (not on one encrypted after STARTTLS), with the desktop Java runtime's TLS and with one of the two kinds of socket of Conscrypt's desktop build, and a write on an unencrypted connection likewise. Nothing was run on Android.
~~~
New:
~~~text
the worker MUST close every mail transport on which the run has called an operation, after a grace of 2 s in which the run's work may end by itself (CNTR-MODERNIZATION-007 v4, its Rule 7; the grace and the close run on a thread of their own, because both wait and the thread that cancels must not). If the work ends within the grace, nothing is cut: a call in flight returns as it would have without the cancel, an upload that the server confirms in that time is recorded, the run stops at its next check for a cancellation and ends as one, and its transports are closed once, at the end (limit (5)). If the work has not ended after the grace, its transports are closed under it: a thread of the run that waits in a read or in a TLS handshake on a mail connection, or in a write on an unencrypted one, then gets an error; the run ends as a cancellation (Error Handling), and its turn is free within 5 s of the cancel. The 5 s hold the grace; the rest is the close and the unwinding of the run, which took milliseconds in every probe in which the close did not wait, and room for a loaded phone. A connect, a lookup or a pause of limits (2) to (4) can still begin inside the grace, so counted from the cancel their times can be up to 2 s longer. The exception is a read on an encrypted connection whose send buffer is full: limit (1), case (b). Why a grace: a cancel finds a run wherever it stands, and a run that uploads many messages spends most of its time in uploads. "Stop" on the screen, a new start of the same kind and a stop by the system of a long automatic run are such cancels; so is the content trigger when it fires again while an `INCOMING` backup still runs (the trigger is a periodic request of 15 minutes), because the `INCOMING` backup that it enqueues replaces the running one (INV-1). A cancel during an upload is therefore an ordinary event, though not a frequent one; and an upload that a close cuts before the server's confirmation has been read may be stored on the server all the same, while nothing is recorded for it and a later backup uploads it again (CNTR-MODERNIZATION-007, its Rule 6). When a cancel still leaves a second copy: the 2 s count from the cancel, and what must end in them is the rest of the pass of the run's loop that is in flight: the reading and the conversion of the message, the opening of its folder (for the first message of a run two logins and a `SELECT`), the upload, and its confirmation. Between the check for a cancellation at the head of the loop and the upload there is no further check. A second copy can arise when that rest lasts longer than 2 s and the close then falls between the last byte of the upload and the return of its call: before the confirmation is read or, where the server names no id for the new message, in the search for that id which follows the confirmation. That needs no slow server: a large message on a slow uplink can do it, and so can the first message of a run; a server that is slow to confirm does it too. Reasoned from the planned code; run by nobody. How long a pass lasts on a phone was not measured for this rule. What this rests on, in three kinds (in full: CNTR-MODERNIZATION-007, its Rule 7, "What was shown"). Tests of the app, on an unencrypted connection to the loopback address: a run that is cancelled while it waits in a read for a reply that never comes ends as a cancellation, and its turn is free within the 5 s; a run that is cancelled during an upload which the server confirms half a second later records the message once, and nothing is closed under its work. Nothing is tried near the 2 s. Probes outside the app, on a desktop Java runtime: a read and a handshake ended within milliseconds of the close on a connection that was encrypted from the start (not on one encrypted after STARTTLS), with that runtime's TLS and with the engine kind of socket of Conscrypt's desktop build, and a write on an unencrypted connection likewise; through the mail library, with both, a thread that waited for a reply was released within 0.3 to 3.5 ms and one that was opening a connection within 36.2 ms. Read in the platform's class files and sources: Android makes the engine kind of socket by default from API 33 (Android 13) on; API 24 (Android 7) has only the other kind, over the file descriptor, which is also the default at API 26, 28 and 29 (Android 8, 9 and 10); API 25, 27 and 30 to 32 were not read. The other kind closes in another order and was run nowhere. Nothing had been run on Android when this was written (2026-12-25); what bug record BUG-049's check on a device saw afterwards is recorded there.
~~~

**G-7. [CNTR-004] `:352` — Rule 9, the accepted limits: the rulings they rest on**
Old:
~~~text
**Accepted limits (rulings 208 to 211; they take the place
~~~
New:
~~~text
**Accepted limits (rulings 208 to 211, 213 and 215; they take the place
~~~

**G-8. [CNTR-004] `:352` — Rule 9, limit (1): two cases, a blocked write and a full send buffer**
Old:
~~~text
(1) A write that is blocked on an encrypted connection, which is the app's default. The close does not end it, and the thread that closes stays blocked in the close as well. The turn stays taken until the write ends by itself: after a plain network fault when the operating system gives the connection up; with a peer that keeps the connection alive without reading, not before the process ends. For this case a cancel frees nothing, as before v7 (seen in the probe on desktop TLS; not run on Android).
~~~
New:
~~~text
(1) An encrypted connection, which is the app's default, whose close cannot write its closing alert. The close of an encrypted connection writes that alert before it closes the socket; while the alert cannot be written, the close waits and ends nothing on that connection. Case (a): a thread of the run is blocked in a write on the connection. The close does not end the write, and the thread that closes stays blocked in the close as well. The turn stays taken until the write ends by itself: after a plain network fault when the operating system gives the connection up; with a peer that keeps the connection alive without reading, not before the process ends. For this case a cancel frees nothing, as before v7. Case (b): no thread writes, but the connection's send buffer is full, for instance with the end of an upload that the network has not taken, while the run's thread already waits in a read for the server's reply. The close does not end that read either. The read ends by its own limit of 120 s. What follows depends on the kind of socket. With the engine kind, as far as it was run, the run's own close of the connection returns, the run ends as a cancellation and the turn is free then, not within the 5 s; the thread that closes stays in the close, with the connection's socket, until the operating system gives the connection up: the turn has been given back and that thread remains, one thread and one socket for each such cancel, and nothing in the app bounds their number. With a TLS whose second close waits behind the first, the run's thread stays in its own close of the connection and the turn stays taken, as in case (a). Which of the two the other kind of Android's sockets does, the one over the file descriptor, is not known. Case (b) is narrow: it needs a message whose end fills the send buffer just when the network stops taking data. Without a cancel the same state is that of limit (6); so it is in the code that has not reached v7, where nothing closes at a cancel. (Both cases were seen in probes outside the app, through the mail library on desktop TLS, and neither on Android. In case (b) the read ended by its time-out with both implementations. With Conscrypt's engine socket the run's thread ended 117.5 s after the close began, and its own close of the connection returned within a millisecond; with the desktop Java runtime's TLS the run's thread then waited in its own close of the connection, behind the first close, and had not ended 131 s after the close began. The file-descriptor kind was run nowhere.)
~~~

**G-9. [CNTR-004] `:352` — Rule 9, limit (5): a close that cannot write its closing alert was run**
Old:
~~~text
(In the probe an idle encrypted connection closed within a millisecond; a close whose closing alert cannot be written was not run; nothing on Android.)
~~~
New:
~~~text
(In the probes an idle encrypted connection closed within a millisecond. A close whose closing alert cannot be written waits, as limit (1) says; a second close of such a connection, by the run's own thread, waited behind it with the desktop Java runtime's TLS and returned within a millisecond with Conscrypt's engine socket. Nothing on Android.)
~~~

**G-10. [CNTR-004] `:352` — Rule 9, limit (8): the login by XOAUTH2; what a cancel ends**
Old:
~~~text
(8) an upload whose go-ahead the server repeats. A cancel ends (7) and (8), and (6) on an unencrypted connection only;
~~~
New:
~~~text
(8) an upload whose go-ahead the server repeats, and a login by XOAUTH2 whose continuation request the server repeats (the library answers each with an empty line, and what it sends starts the 300 s anew; read, not run). A cancel ends (7) and (8), unless the connection's send buffer is full (limit (1), case (b)), and (6) on an unencrypted connection only;
~~~

**G-11. [CNTR-004] `:360` — Error Handling, "What the worker does when its job is cancelled": when a close produces the exception; the second pass**
Old:
~~~text
Closing the transport at the cancel (Rule 9) produces such an exception; the run is then neither a mail failure nor a retry, and it does not meet the cap of INV-3. A `MailException` that is thrown in a backup before that work (no backup type is enabled, or the transport cannot be created) keeps its mapping.
~~~
New:
~~~text
Closing the transport at the cancel (Rule 9) produces such an exception when the run's work has not ended within the grace; the run is then neither a mail failure nor a retry, and it does not meet the cap of INV-3. If the work ends within the grace, nothing is closed under it and no such exception arises: the run ends at its next check for a cancellation. A `MailException` that is thrown in a backup before that work (no backup type is enabled, or the run's first transport cannot be created) keeps its mapping. In the second pass every `MailException` reaches that catch, also one that is thrown because the second transport cannot be created or because the server refuses the XOAUTH2 login a second time: in a cancelled run each ends as a cancellation.
~~~

**G-12. [CNTR-004] `:489` — Notes, Status bullet**
Old:
~~~text
- **Status:** approved (v7 amended in place by CR-023; v6 amended
~~~
New:
~~~text
- **Status:** approved (v7 amended in place by CR-023 and corrected in place by CR-024; v6 amended
~~~

**G-13. [CNTR-004] `:495` — Notes, the bullet of v7: the correction**
Old:
~~~text
what a cancel does to a thread that is blocked in a call (Rule 7). See the Changelog, v7.
~~~
New:
~~~text
what a cancel does to a thread that is blocked in a call (Rule 7). Corrected in place by CR-024 on the same day, before any code had reached v7: the close at a cancel comes after a grace of 2 s in which the run's work may end by itself, and a read behind a full send buffer on an encrypted connection is a second case of accepted limit (1). See the Changelog, v7.
~~~

**G-14. [CNTR-004] `:352` — Rule 9, limit (6): the same state without a cancel, where the library's own close waits (reasoned; run by nobody)**
Old:
~~~text
(6) a write that the server does not take, which has no time limit;
~~~
New:
~~~text
(6) a write that the server does not take, which has no time limit (the library's own close of an encrypted connection after an I/O error is such a write too, because it writes the closing alert first: when a read has ended by its 120 s behind a full send buffer and no close by the worker came first, that close waits on the run's own thread, and the run keeps its turn until the operating system gives the connection up, whatever is cancelled later; reasoned from the probes of limit (1), run by nobody; as before v7);
~~~

### CNTR-MODERNIZATION-007, edits H-1 to H-17

**H-1. [CNTR-007] `:14-15` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-023
id: CNTR-MODERNIZATION-007
~~~
New:
~~~text
  - CR-023
  - CR-024
id: CNTR-MODERNIZATION-007
~~~

**H-2. [CNTR-007] `:331` — Versioning, Current version: corrected in place**
Old:
~~~text
- **Current version:** v4 (amended in place by CR-023, 2026-12-25). v4 adds one operation,
~~~
New:
~~~text
- **Current version:** v4 (amended in place by CR-023, 2026-12-25, and corrected in place by CR-024 on the same day, before any code had reached it). v4 adds one operation,
~~~

**H-3. [CNTR-007] `:331` — Versioning, Current version: where `close()` is called**
Old:
~~~text
compiles as it is, and its one caller is `BackupWorker`, with bug record BUG-049.
~~~
New:
~~~text
compiles as it is, and it is called in one place, a helper of the backup worker (`closingTransport`) that only `BackupWorker` uses, with bug record BUG-049.
~~~

**H-4. [CNTR-007] `:345-346` — Changelog of v4: a new item 7 after item 6 (item 6, which Z-4 of CR-023 changes, stays as it is)**
Old:
~~~text
says how it differs.
- **v3
~~~
New:
~~~text
says how it differs.
  7. **Corrected in place by CR-024 (2026-12-25; the orchestrator's rulings 213 to 215, after the first round of the plan gates of BUG-049), before bug record BUG-049 was built; no version step.** Rule 7: the engine closes at a cancel after a grace of 2 s in which the run's work may end by itself, and when a cancel can still leave a second copy ("Who closes", "Rule 6 stands"); known gap 1 has a second case, a read behind a full send buffer on an encrypted connection, which a close does not end; known gap 5 no longer says that such a close was not run; known gap 6 also names the library's own close of a connection after an I/O error; known gap 8 also names the login by XOAUTH2; the known gaps are eight, as before; connections that the mail library drops without closing them are named; "A call that a limit ends" says what a later call on the same folder can do, and Error Handling names it as a known exception beside the malformed reply, and says that the two are not a complete count; "What was shown" is written anew (ten tests; the runs of the plan gates; the kind of TLS socket that each Android level makes; what nothing shows). Versioning names the one place that calls `close()`. No operation, signature or exception mapping changes; one MUST of the engine is narrowed in time ("at once" became "after a grace of 2 s"). Frontmatter: `CR-024` in `change_records`.
- **v3
~~~

**H-5. [CNTR-007] `:430-432` — Rule 7, its heading: the records and rulings it names**
Old:
~~~text
7. **Closing a transport, and the time limits of a call (v4, CR-023; bug record BUG-049; rulings
   208 to 211).** The rule holds for a backup and a restore alike, except where it names one of
   them.
~~~
New:
~~~text
7. **Closing a transport, and the time limits of a call (v4, CR-023 and CR-024; bug record
   BUG-049; rulings 208 to 211 and 213 to 215).** The rule holds for a backup and a restore
   alike, except where it names one of them.
~~~

**H-6. [CNTR-007] `:433-456` — Rule 7, "`close()`", "A call in flight" and "Who closes": the full send buffer; the grace of 2 s; who waits; a connection the library drops**
Old:
~~~text
   - **`close()`.** Ends the transport's use of the network. Every connection the transport has
     made is closed, whether it lies in the pool, is in use or is being opened, and no connection
     is opened afterwards: every later operation that needs the server fails, with a
     `MailException` (the import of a message body reports a failure instead: below).
     `closeFolders()` may still be called. `close()` MUST NOT throw. It may be called from any
     thread and more than once. It can wait: the close of an encrypted connection does not
     return while another thread's write on that connection is blocked (known gap 1), and the
     connections are closed one after the other (known gap 5). A caller that must not wait
     therefore calls it from a thread of its own.
   - **A call in flight.** A call of another thread that waits in a read or in a TLS handshake
     on one of these connections, or in a write on an unencrypted one, ends: with a
     `MailException`, or, for the import of a message body, with its report of a failure. The
     known gaps 1 to 5 name the calls that a close does not end, or not at once.
   - **Who closes.** The engine MUST close each transport it has used for a backup: when the
     run's work has ended, however it ended, and at once when the run's job is cancelled
     (CNTR-MODERNIZATION-004 v7, its Rule 9, with the bound for the turn). The close at a cancel
     runs on a thread of its own, and that thread stays blocked in the close in the case of
     known gap 1. The close at the end runs on the run's own thread, before the turn is given
     back (known gap 5). When a close has returned, no connection of that transport is left
     open, except one whose TCP connect was in flight: it is closed as soon as it is connected
     (known gap 2). **A restore** does not close its transport, neither at a cancel nor at its
     end (ruling 208): the thread of a cancelled restore goes on until its call returns, and a
     restore leaves its pooled connections open until the server drops them. No backup waits
     for a restore.
~~~
New:
~~~text
   - **`close()`.** Ends the transport's use of the network. Every connection the transport has
     made is closed, whether it lies in the pool, is in use or is being opened, and no
     connection is opened afterwards: every later operation that needs the server fails, with a
     `MailException` (the import of a message body reports a failure instead: below).
     `closeFolders()` may still be called. `close()` MUST NOT throw. It may be called from any
     thread and more than once. It can wait: the close of an encrypted connection does not
     return while another thread's write on that connection is blocked, or while the
     connection's send buffer is full (known gap 1), and the connections are closed one after
     the other (known gap 5). A caller that must not wait therefore calls it from a thread of
     its own.
   - **A call in flight.** A call of another thread that waits in a read or in a TLS handshake
     on one of these connections, or in a write on an unencrypted one, ends: with a
     `MailException`, or, for the import of a message body, with its report of a failure. The
     exception is a read on an encrypted connection whose send buffer is full, which a close
     does not end (known gap 1, case (b)). The known gaps 1 to 5 name the calls that a close
     does not end, or not at once.
   - **Who closes.** The engine MUST close each transport it has used for a backup: when the
     run's work has ended, however it ended, and when the run's job is cancelled. At a cancel it
     closes after a grace of 2 s in which the run's work may end by itself, and not before
     (CNTR-MODERNIZATION-004 v7, its Rule 9, with the bound for the turn, which holds the
     grace). If the work ends within the grace, the cancel cuts nothing: a call in flight
     returns as it would have without the cancel, the caller records an upload that the server
     has confirmed in that time (Rule 6), and the transport is closed once, at the end. If the
     work has not ended after the grace, the transport is closed under it, and a call in flight
     ends as said above. The grace and the close at a cancel run on a thread of their own; the
     thread that cancels waits for neither. The thread of that close stays blocked in it in the
     cases of known gap 1. In case (b), with the engine kind of socket, the run ends and gives
     its turn back while that thread remains, with the connection's socket, until the operating
     system gives the connection up: one thread and one socket for each such cancel, and nothing
     in the app bounds their number. The close at the end runs on the run's own thread, before
     the turn is given back (known gap 5). When a close has returned, no connection of that
     transport is left open, with two exceptions. One whose TCP connect was in flight is closed
     as soon as it is connected (known gap 2). One that the mail library has dropped without
     closing it is no longer known to the transport once nothing holds it and the garbage
     collector has cleared it; the platform closes its socket when it collects it (read, not
     run). The vendored library has two such paths (read, not run): its check of the settings
     leaves its connection open when the server offers the listing of the special folders and
     then refuses it; and a pooled connection whose `NOOP` the server refuses is neither closed
     nor put back into the pool. **A restore** does not close its transport, neither at a cancel
     nor at its end (ruling 208): the thread of a cancelled restore goes on until its call
     returns, and a restore leaves its pooled connections open until the server drops them. No
     backup waits for a restore.
~~~

**H-7. [CNTR-007] `:488` — Rule 7, "Known gaps": the rulings they rest on**
Old:
~~~text
   - **Known gaps (rulings 208 to 211).** They are the accepted limits (1) to (8) of
~~~
New:
~~~text
   - **Known gaps (rulings 208 to 211, 213, 215).** They are the accepted limits (1) to (8) of
~~~

**H-8. [CNTR-007] `:493-498` — Rule 7, known gap 1: two cases, a blocked write and a full send buffer**
Old:
~~~text
   - **Known gap 1: a write that is blocked on an encrypted connection** (TLS from the start,
     or after STARTTLS; the app's default). The transport holds only the TLS socket, and the
     close of a TLS socket waits for a thread that is blocked in a write on it. So a close does
     not end such a write, and `close()` itself does not return, until the write ends by
     itself: when the operating system gives the connection up; while the peer acknowledges
     without reading, not at all.
~~~
New:
~~~text
   - **Known gap 1: an encrypted connection whose close cannot write its closing alert** (TLS
     from the start, or after STARTTLS; the app's default). The transport holds only the TLS
     socket, and the close of a TLS socket writes a closing alert before it closes the socket.
     While that alert cannot be written, the close waits and ends nothing on that connection.
     Case (a): a thread is blocked in a write on the connection. A close does not end such a
     write, and `close()` itself does not return, until the write ends by itself: when the
     operating system gives the connection up; while the peer acknowledges without reading, not
     at all. Case (b): no thread writes, but the connection's send buffer is full, for instance
     with the end of an upload that the network has not taken, while the caller's thread already
     waits in a read for the server's reply. A close does not end that read either. The read
     ends by its own limit of 120 s. What follows depends on the kind of socket. With the engine
     kind, as far as it was run, the reading thread's own close of the connection returns and
     its call throws then; `close()` does not return, and the thread that called it stays in the
     close, with the socket, until the operating system gives the connection up. With a TLS
     whose second close waits behind the first, the reading thread stays in its own close of the
     connection, and its call does not return either, as in case (a). Which of the two the other
     kind of Android's sockets does, the one over the file descriptor, is not known. Case (b) is
     narrow: it needs a message whose end fills the send buffer just when the network stops
     taking data. Without a `close()` the same state is that of known gap 6. Both cases were
     seen in probes outside the app, on desktop TLS ("What was shown", (b)). In case (b) the
     read ended by its time-out with both implementations; with Conscrypt's engine socket the
     reading thread ended 117.5 s after the close began, and its own close of the connection
     returned within a millisecond; with the desktop Java runtime's TLS the thread then waited
     in its own close of the connection, behind the first close, and had not ended 131 s after
     the close began; with 8 KiB less in the send buffer the close took about 2 ms and released
     the reader. The file-descriptor kind was run nowhere.
~~~

**H-9. [CNTR-007] `:510-511` — Rule 7, known gap 5: a close that cannot write its closing alert was run**
Old:
~~~text
     millisecond although its peer never answered the closing alert. A close whose closing
     alert cannot be written was not run.
~~~
New:
~~~text
     millisecond although its peer never answered the closing alert. A close whose closing
     alert cannot be written waits (known gap 1); a second close of such a connection, by the
     caller's own thread, waited behind it with the desktop Java runtime's TLS and returned
     within a millisecond with Conscrypt's engine socket.
~~~

**H-10. [CNTR-007] `:522-527` — Rule 7, known gap 8: the login by XOAUTH2 repeats too (the title stays)**
Old:
~~~text
   - **Known gap 8: a go-ahead that is repeated.** During an upload the vendored library sends
     the message's text each time the server asks for it with a continuation request, and what
     it sends starts the 300 s anew. A server that answers each text with another go-ahead
     instead of the final reply keeps one `appendMessages` call going without end. Only the
     server can do it; on an unencrypted connection also somebody on the network path. No time
     limit ends it; a close does.
~~~
New:
~~~text
   - **Known gap 8: a go-ahead that is repeated.** During an upload the vendored library sends
     the message's text each time the server asks for it with a continuation request, and what
     it sends starts the 300 s anew. A server that answers each text with another go-ahead
     instead of the final reply keeps one `appendMessages` call going without end. The login by
     XOAUTH2 has the same loop: for every continuation request that carries a challenge the
     library sends an empty line, which starts the 300 s anew, so a server that repeats the
     request keeps the check of the settings, and every operation that opens a connection, going
     without end (read, not run). Only the server can do either; on an unencrypted connection
     also somebody on the network path. No time limit ends them; a close does.
~~~

**H-11. [CNTR-007] `:528-533` — Rule 7, "Rule 6 stands": when a cancel now leaves a second copy**
Old:
~~~text
   - **Rule 6 stands.** An `appendMessages` call that a close or a time limit ends throws and
     returns no date, and the caller records nothing for that call. The cut can fall before the
     final `OK` of a message is read, or after it: in the search for the new message's id, or
     at a later message of the same call. In the first case the server may have stored the
     message, in the others it has. A later backup then uploads it again (Rule 6, "a message
     can be uploaded twice").
~~~
New:
~~~text
   - **Rule 6 stands.** An `appendMessages` call that a close or a time limit ends throws and
     returns no date, and the caller records nothing for that call. The cut can fall before the
     final `OK` of a message is read, or after it: in the search for the new message's id, or at
     a later message of the same call. In the first case the server may have stored the message,
     in the others it has. A later backup then uploads it again (Rule 6, "a message can be
     uploaded twice"). At a cancel this needs that what the caller has in flight ("Who closes")
     does not end within the grace, counted from the cancel, and that the close then falls
     between the last byte of an upload and the return of the call: before the confirmation is
     read or, where the server names no id for the new message, in the search that follows it.
     That needs no slow server: an upload that is itself slow does it, and so does one that
     begins late in the grace because the calls before it, the opening of a folder with its
     logins, took their time; a server that is slow to confirm does it too. If the call returns
     within the grace, the message is stored and recorded once. A cancel during an upload is an
     ordinary event, though not a frequent one (CNTR-MODERNIZATION-004, Rule 9, which names
     where such cancels come from). Reasoned from the planned code; run by nobody.
~~~

**H-12. [CNTR-007] `:539-562` — Rule 7, "What was shown": ten tests; the planner's probes and those of the plan gates; what nothing shows; the kind of socket on Android**
Old:
~~~text
   - **What was shown,** in three kinds that are not to be mixed. (a) By tests of the app
     (bug record BUG-049), through the port, with the real adapter and library and real
     sockets on the loopback address, all unencrypted: a close ends a blocked read; no
     connection is left open after a backup; no connection is opened after a close; the limit
     for the answer cuts off a server that goes on sending whole lines and never ends its
     answer (with the limit set to half a second), and does not cut off an answer that comes
     in time (with the limit set to 3 s). That a backup cancelled in its second pass closes
     its second transport is shown with transport doubles, not with the library. (b) By probes
     outside the app (the plan of BUG-049; the library's classes, the desktop Java runtime's
     TLS and one of the two kinds of socket of Conscrypt's desktop build, on the loopback
     address). On a connection that was encrypted from the start (not on one encrypted after
     STARTTLS) a close ended a read, a read in the middle of a record and a handshake within
     milliseconds; it did not end a blocked write, nor did the close return; and an idle one
     closed within a millisecond although its peer never answered the closing alert. On an
     unencrypted connection a close ended a blocked write. One read of an encrypted stream
     stayed blocked for about 20 s under a read time-out of 1 s while a record arrived a byte
     at a time. Twenty go-aheads made the library send a text twenty times. After a limit in
     one message body the later bodies of that folder failed at once, the server answering.
     (c) By reading or general knowledge only: a connect and a lookup in flight; the adapter's
     pause; the figure of 300 s, which is the default in the code; that the close at a cancel
     has a thread of its own; the retry after a limit; a close whose closing alert cannot be
     written; a connection encrypted after STARTTLS; a compressed connection; a restore beyond
     the library's part, and one whose server has stopped answering; and everything on
     Android, where nothing was run and each of the cases of (b) could differ.
~~~
New:
~~~text
   - **What was shown,** in three kinds that are not to be mixed. (a) By tests of the app (bug
     record BUG-049; ten tests), through the port, with the real adapter and library and real
     sockets on the loopback address, all unencrypted. A close ends a blocked read: a backup
     that is cancelled while it waits for a reply that never comes ends as a cancellation and
     gives its turn back within 5 s, the grace included. A cancel during an upload that the
     server confirms half a second later cuts nothing: the message is recorded once, the next
     backup does not upload it again, and the thread of the close at a cancel closes nothing. No
     connection is left open after a backup, also after one whose upload the server refused. No
     connection is opened after a close, and every later operation fails with a `MailException`:
     the check of the settings, and a first and a second upload to a folder that was open. The
     limit for the answer cuts off a server that goes on sending whole lines and never ends its
     answer (with the limit set to 1.5 s), and does not cut off an answer that comes in time
     (with the limit set to 4.5 s). Shown with transport doubles, not with the library: a backup
     cancelled in its second pass closes its second transport; a second pass that fails while
     the run is not cancelled keeps its mapping, and its transport is closed once, at the end.
     That this close runs on the run's own thread and inside the turn is asserted by that test,
     but none of the faults that were put into the code to prove the tests moves the close to
     another thread or behind the turn, so those words of the assertion are not proven. Nothing
     is tried near the 2 s of the grace: the server of the tests answers after half a second or
     never. (b) By probes outside the app, on a desktop Java runtime and the loopback address;
     none of them is a test of the app. The planner's (the plan of BUG-049; the library's
     classes, the desktop Java runtime's TLS and the engine kind of socket of Conscrypt's
     desktop build): on a connection that was encrypted from the start (not on one encrypted
     after STARTTLS) a close ended a read, a read in the middle of a record and a handshake
     within milliseconds; it did not end a blocked write, nor did the close return; and an idle
     one closed within a millisecond although its peer never answered the closing alert. On an
     unencrypted connection a close ended a blocked write. One read of an encrypted stream
     stayed blocked for about 20 s under a read time-out of 1 s while a record arrived a byte at
     a time. Twenty go-aheads made the library send a text twenty times. After a limit in one
     message body the later bodies of that folder failed at once, the server answering. After a
     close, three uploads to a folder that was open each failed with the library's checked
     exception; after a cut by the limit for the answer the same folder went on with the
     transport's other connection; with the server gone after that cut, the second upload failed
     with the checked exception and the third threw an unchecked one across the port ("A call
     that a limit ends"). A skip on the watched stream was refused after the limit. A close in
     which the close of one connection throws left none of the other connections open. In a
     model of the worker's helper a reply that came half a second after the cancel was recorded
     and nothing was closed under the work, and a reply that would have come after two and a
     half seconds was cut at 2 s. The plan gates' (the reports `expert-depth-check.md` and
     `plan-review.md` beside the plan; they ran the planned library code as it stood before
     ruling 213 changed it in three places: the check at the head of the opening of a
     connection, the skip, and the close of every connection although one throws): 30,000 runs
     of a backup's sequence of calls with a close at a random moment (12,500 unencrypted, 6,000
     with the desktop Java runtime's TLS, 11,500 with Conscrypt's engine socket) left no
     connection open and never hung, and every run that the close cut ended with the library's
     checked exception and no other; a second race run of 6,400 rounds found no operation that
     succeeded after the close had returned. Through the library, with both TLS implementations,
     a close released a thread that waited for a reply within 0.3 to 3.5 ms and one that was
     opening a connection within 36.2 ms (unencrypted: 73.5 ms at worst). A blocked write on an
     encrypted connection was not ended, and neither was a read behind a full send buffer: known
     gap 1, with its figures. (c) By reading or general knowledge only: a connect and a lookup
     in flight; the adapter's pause; the figure of 300 s, which is the default in the code; the
     grace near its 2 s through the worker (the model in (b) is of the helper alone); when a
     cancel still leaves a second copy ("Rule 6 stands": nobody ran a cancel early in a pass of
     the loop, or a large message on a slow link); that the close at a cancel has a thread of
     its own; that `close()` does not throw; the retry after a limit; the login by XOAUTH2 in
     known gap 8; the one place where the library skips on a connection's stream, which no input
     was found to reach; a connection that the library drops without closing it (two paths were
     read); what the library's own close of a connection does after a read's time-out behind a
     full send buffer when no close by the engine came first (known gap 6: reasoned, run by
     nobody); a connection encrypted after STARTTLS; a compressed connection; a restore beyond
     the library's part, and one whose server has stopped answering. Which kind of TLS socket
     Android makes was read in the platform's class files and sources (API 24, 26, 28, 29 and 33
     to 37; not API 25, 27 and 30 to 32): the engine kind, which is the one that ran in (b), by
     default from API 33 (Android 13) on; at API 24 (Android 7) only the other kind, over the
     file descriptor, which is also the default at API 26, 28 and 29 (Android 8, 9 and 10). That
     other kind closes in another order (it interrupts the pending read and write first) and was
     run nowhere; and a phone's copy of the TLS library can be newer than the files that were
     read. And everything on Android: nothing had been run there when this was written
     (2026-12-25), and each of the cases of (b) could differ; what bug record BUG-049's check on
     a device saw afterwards is recorded there.
~~~

**H-13. [CNTR-007] `:608-609` — Example, backup write path: when the worker calls `close()`**
Old:
~~~text
// The worker that created the transport also calls transport.close(): when the run's work has
// ended, and at once, from a thread of its own, when the run is cancelled (Rule 7; v4, CR-023).
~~~
New:
~~~text
// The worker that created the transport also calls transport.close(): when the run's work has
// ended; and, when the run is cancelled, from a thread of its own after a grace of 2 s in which
// that work may end by itself (Rule 7; v4, CR-023 and CR-024).
~~~

**H-14. [CNTR-007] `:678` — Notes, the one-line note**
Old:
~~~text
v4 amended in place per CR-023 (the operation `close()` and Rule 7). Status: approved.
~~~
New:
~~~text
v4 amended in place per CR-023 (the operation `close()` and Rule 7) and corrected in place per CR-024. Status: approved.
~~~

**H-15. [CNTR-007] `:512-513` — Rule 7, known gap 6: the same state without a close by the engine, where the library's own close waits (reasoned; run by nobody)**
Old:
~~~text
   - **Known gap 6: a write that the server does not take** has no time limit. A close ends it
     on an unencrypted connection only (known gap 1).
~~~
New:
~~~text
   - **Known gap 6: a write that the server does not take** has no time limit, and a close ends
     it on an unencrypted connection only (known gap 1). On an encrypted connection the
     library's own close of the connection after an I/O error is such a write too: it runs on
     the caller's thread before the call throws, and it writes the closing alert first. When a
     read has ended by its 120 s behind a full send buffer and no close by the engine came
     first, that close waits, the call does not return, and a later `close()` by the engine does
     not end it (reasoned from the probes of known gap 1; run by nobody; as before v4).
~~~

**H-16. [CNTR-007] `:486-487` — Rule 7, "A call that a limit ends": what a later call on the same folder can do**
Old:
~~~text
     and their known gaps 3 and 7 (read, not run). Messages of the other kind go on, and the
     restore ends as a success with a smaller count (rulings 209 and 211).
~~~
New:
~~~text
     and their known gaps 3 and 7 (read, not run). Messages of the other kind go on, and
     the restore ends as a success with a smaller count (rulings 209 and 211). What a later
     call on the same folder does after a call that a limit has ended, as after any other I/O
     error, is not promised: if the connection that should replace the cut one cannot be made,
     the next upload to that folder fails with a `MailException`, and a further one can throw
     an unchecked exception across the port (seen in a probe, with the server gone after the
     cut; as before v4; the engine makes no such call).
~~~

**H-17. [CNTR-007] `:567-568` — Error Handling: a second known exception to "all failures are a `MailException`"; the two are not a complete count**
Old:
~~~text
the one known
exception is a malformed reply (Rule 6). `checkSettings`
~~~
New:
~~~text
the known
exceptions are two: a malformed reply (Rule 6) and a further call on a folder whose cut connection
could not be replaced (Rule 7, "A call that a limit ends"; v4, CR-024). The adapter translates only the
library's checked exceptions, and nobody has searched the vendored library for every unchecked one; one
more stands in the adapter itself and is not reached today: `openFolder` for a kind of message that has
no folder name. `checkSettings`
~~~

### DES-MODERNIZATION-005, edits J-1 to J-7

**J-1. [DES-005] `:20-22` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-023
type: ''
id: DES-MODERNIZATION-005
~~~
New:
~~~text
  - CR-023
  - CR-024
type: ''
id: DES-MODERNIZATION-005
~~~

**J-2. [DES-005] `:391` — Design Validation, the row of BUG-049: the record it names; the reply that never comes; the 5 s hold the grace**
Old:
~~~text
its Rule 7; CR-023)** | Through the real adapter and mail library, against a scripted server on the loopback address: a backup that is cancelled while its thread waits in a read for the server's reply to an upload ends as a cancellation within 5 s, with one warning
~~~
New:
~~~text
its Rule 7; CR-023 and CR-024)** | Through the real adapter and mail library, against a scripted server on the loopback address: a backup that is cancelled while its thread waits in a read for a reply to an upload that the server never sends ends as a cancellation within 5 s, which hold the grace of 2 s before the close, with one warning
~~~

**J-3. [DES-005] `:391` — Design Validation, the same row: ten tests, the grace, every later call, the limits of the tests, what no test shows**
Old:
~~~text
A backup that is cancelled in its second pass after a refused login ends as a cancellation too, and its second transport is closed (shown with transport doubles). After a backup, also one whose upload the server refused, no connection of the run is open. A transport that was closed opens no connection, and its calls fail at once. A server that goes on sending whole lines and never ends its answer makes the upload fail at the limit for the answer, as a retry, and the next backup uploads the message (with the limit set to half a second; the figure of 300 s is read in the code). An answer that comes in time is not cut off, although the upload as a whole takes longer than the limit. Added by bug record BUG-049 (its AC-1 to AC-4), which records which of them fail before the change. Not shown by a test of the app: anything on an encrypted connection, a blocked write, a connect in flight, anything on a device. Seen only in probes outside the app, on desktop TLS: a close ends a read and a handshake on a connection that was encrypted from the start, and does not end a blocked write there (CNTR-MODERNIZATION-007, its Rule 7, "What was shown" and known gap 1). |
~~~
New:
~~~text
A backup that is cancelled during an upload which the server confirms half a second later, inside the grace of 2 s, ends as a cancellation with that message recorded once; nothing is closed under its work, and the next backup does not upload the message again. A backup that is cancelled in its second pass after a refused login ends as a cancellation too, and its second transport is closed; a second pass that fails while the run is not cancelled keeps its result, a failure, and its transport is closed once, at the end, on the run's own thread and inside its turn (both shown with transport doubles; the thread and the turn are asserted, and no injected fault proves them). After a backup, also one whose upload the server refused, no connection of the run is open. A transport that was closed opens no connection, and each of its later calls fails with a `MailException`: the check of the settings, and a first and a second upload to a folder that was open. A server that goes on sending whole lines and never ends its answer makes the upload fail at the limit for the answer, as a retry, and the next backup uploads the message (with the limit set to 1.5 s; the figure of 300 s is read in the code). An answer that comes in time is not cut off, although the upload as a whole takes longer than the limit (set to 4.5 s). Ten tests, added by bug record BUG-049 (its AC-1 to AC-4), which records which of them fail before the change. Not shown by a test of the app: anything on an encrypted connection, a blocked write, a full send buffer, a connect in flight, a reply that comes near the end of the grace, a cancel that falls early in a pass of the loop, anything on a device. Seen only in probes outside the app, on desktop TLS: a close ends a read and a handshake on a connection that was encrypted from the start, and ends neither a blocked write there nor a read behind a full send buffer (CNTR-MODERNIZATION-007, its Rule 7, "What was shown" and known gap 1). |
~~~

**J-4. [DES-005] `:482` — Binding invariants, cancellation: the grace, and the read that a close does not end**
Old:
~~~text
When a backup's job is cancelled, the worker closes its mail transport, so that a thread which waits for the mail server in a read or a TLS handshake ends and the turn is given back; a write that is blocked on an encrypted connection does not end (an accepted limit); a mail error that the close produces is part of the cancellation (CNTR-MODERNIZATION-004 v7, Rule 9 and Error Handling; CR-023).
~~~
New:
~~~text
When a backup's job is cancelled, the worker closes its mail transport after a grace of 2 s in which the run's work may end by itself, so that an upload which the server confirms in that time is recorded and not cut, and a thread which then still waits for the mail server in a read or a TLS handshake ends and the turn is given back; a write that is blocked on an encrypted connection does not end, and a read on one whose send buffer is full ends only by its own 120 s (accepted limits); a mail error that the close produces is part of the cancellation (CNTR-MODERNIZATION-004 v7, Rule 9 and Error Handling; CR-023 and CR-024).
~~~

**J-5. [DES-005] `:525` — Risks table, the row on a blocked call: the grace, and the full send buffer**
Old:
~~~text
a cancel closes the run's mail transport; a thread that waits for the mail server in a read or a TLS handshake returns, and the turn is free within 5 s. What stays, accepted by rulings 208 to 211 and numbered in Rule 9: a cancel does not end a write that is blocked on an encrypted connection, which is the app's default (the turn then stays taken until the operating system gives the connection up or the process ends, as before);
~~~
New:
~~~text
a cancel closes the run's mail transport, after a grace of 2 s in which the run's work may end by itself; a thread that then still waits for the mail server in a read or a TLS handshake returns, and the turn is free within 5 s. What stays, accepted by rulings 208 to 211 and 213 and numbered in Rule 9: a cancel does not end a write that is blocked on an encrypted connection, which is the app's default (the turn then stays taken until the operating system gives the connection up or the process ends, as before), nor a read on such a connection while its send buffer is full (that read ends by its own 120 s, and the thread that closes stays behind with the socket);
~~~

**J-6. [DES-005] `:525` — Risks table, the same row: a close that waits was seen**
Old:
~~~text
a close that waits at the end of a run, which nothing ends (not seen: in the probe an idle encrypted connection closed within a millisecond);
~~~
New:
~~~text
a close that waits at the end of a run, which nothing ends (in the probes an idle encrypted connection closed within a millisecond; with the desktop Java runtime's TLS a run's own close waited behind the close of a cancel that could not write its closing alert);
~~~

**J-7. [DES-005] `:548` — Notes, the paragraph of CR-023: the correction (the sentence that Z-5 of CR-023 changes stays as it is)**
Old:
~~~text
the risk row on a blocked call). Bug record BUG-049 brings
~~~
New:
~~~text
the risk row on a blocked call). Corrected on the same day by CR-024, before any code had reached it: the close at a cancel comes after a grace of 2 s, a read behind a full send buffer on an encrypted connection is among the accepted limits, and the validation row names ten tests. Bug record BUG-049 brings
~~~

### DES-MODERNIZATION-009, edits N-1 and N-2

**N-1. [DES-009] `:17-19` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-023
type: ''
id: DES-MODERNIZATION-009
~~~
New:
~~~text
  - CR-023
  - CR-024
type: ''
id: DES-MODERNIZATION-009
~~~

**N-2. [DES-009] `:153` — The table of port operations, the row of `close()`: when it can wait (the end of the row, which Z-6 of CR-023 changes, stays as it is)**
Old:
~~~text
does not return while another thread's write on it is blocked |
~~~
New:
~~~text
does not return while another thread's write on it is blocked or while its send buffer is full |
~~~

### Story U-086 (done), edits L-1 and L-2

**L-1. [U-086] `:21-22` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-023
related_items:
~~~
New:
~~~text
  - CR-023
  - CR-024
related_items:
~~~

**L-2. [U-086] `:259` — Stated limits, 1, the addition of CR-023: a close that waits was seen; the grace**
Old:
~~~text
and a close that waits would hold the lock too (CNTR-MODERNIZATION-004, Rule 9, limit (5); none was seen). A write still has no limit, and on an encrypted connection, which is the app's default, a cancel does not end a blocked write either: for that case the first sentence of this limit holds as it stands.
~~~
New:
~~~text
and a close that waits would hold the lock too (CNTR-MODERNIZATION-004, Rule 9, limit (5)). A write still has no limit, and on an encrypted connection, which is the app's default, a cancel does not end a blocked write either: for that case the first sentence of this limit holds as it stands. (Corrected on 2026-12-25 by change record CR-024, before bug record BUG-049 was built. The close at a cancel comes after a grace of 2 s in which the run's work may end by itself, and the 5 s hold that grace. After "limit (5)" this text said that no close that waits had been seen; one has been seen since, in a probe on desktop TLS: while the send buffer of an encrypted connection is full, a close does not end a read on it either, the lock is free at the earliest when that read ends by its own 120 s, and the thread that closes stays behind (Rule 9, limit (1)). A cancel can also leave a message on the server that is not recorded, so that the next backup stores it a second time: when what the run has in flight lasts longer than the 2 s (Rule 9).)
~~~

### The bug record BUG-049, edit Y-1

**Y-1. [BUG-049] `:82` — AC-5 names the second change record**
Old:
~~~text
The record is CR-023. Its first part is applied before the plan gates:
~~~
New:
~~~text
The record is CR-023; CR-024 corrects its texts after the first round of the plan gates (rulings 213 to 215) and is applied before their second round. The first part of CR-023 is applied before the plan gates:
~~~

---

## CR-023's close-out after this record

### No old text of Z-1 to Z-6 is touched

The six close-out edits of CR-023 wait for the close of BUG-049. This record changes texts in the four documents they edit, and **changes none of their old texts.** Four edits of this record stand next to one: G-3 puts item 7 after the changelog item that Z-2 rewrites; H-4 does the same beside Z-4; J-7 puts a sentence before the one that Z-5 rewrites; N-2 changes the middle of the table row whose end Z-6 rewrites. The script of this record reads Z-1 to Z-6 from the record of CR-023 and tests, on the documents before and after this record's edits, that each old text stands exactly once; then it applies the six in both orders to the documents as this record leaves them, and compares the result with the blobs "After CR-023's close-out" below.

**So the six Z edits of CR-023 read as before.** What changes is what their script must be told.

### The blobs CR-023's close-out is to be given

CR-023's script compares each of the four documents with the blob that CR-023 recorded as "End, LF", and writes nothing if one differs, unless the present blob is given as `KEY=<blob>` after the record's path. After this record all four differ, on purpose. The arguments are the "End, LF" blobs of this record's table:

| Argument | Document |
|----------|----------|
| `CNTR-004=0e6853457dc92878ee8f56f133aa76cd6b17c6e8` | CNTR-MODERNIZATION-004 |
| `CNTR-007=838ed82118dda0fd40951e3977f06d67b6d3c080` | CNTR-MODERNIZATION-007 |
| `DES-005=75b4b925dda1a6c4c45af15a0f797bcdd3ad449d` | DES-MODERNIZATION-005 |
| `DES-009=6f81ab6b5c63dd640edb701dde2927ca4946f314` | DES-MODERNIZATION-009 |

```text
python -I -X utf8 cr023.py <repository> closeout <record> CNTR-004=0e6853457dc92878ee8f56f133aa76cd6b17c6e8 CNTR-007=838ed82118dda0fd40951e3977f06d67b6d3c080 DES-005=75b4b925dda1a6c4c45af15a0f797bcdd3ad449d DES-009=6f81ab6b5c63dd640edb701dde2927ca4946f314
python -I -X utf8 cr023.py <repository> close <record> CNTR-004=0e6853457dc92878ee8f56f133aa76cd6b17c6e8 CNTR-007=838ed82118dda0fd40951e3977f06d67b6d3c080 DES-005=75b4b925dda1a6c4c45af15a0f797bcdd3ad449d DES-009=6f81ab6b5c63dd640edb701dde2927ca4946f314
```

`<record>` is the path of CR-023's record; it must be given, because the blobs follow it. The script of this record prints the same four arguments as its last line but one, computed from the documents it was run on. After `close`, `git hash-object` of the four documents gives the blobs "After CR-023's close-out" of this record's table, not those of CR-023's own table, which no longer hold.

If a hook of the framework changes a document when it is written, or if another change record edits one of the four before BUG-049 closes, the arguments are the blobs of the documents as they then are (LF form), given that `git log` explains the difference.

### What this record's author changed in CR-023

Only its close-out table, and a new section "Addition of 2026-12-25, after the plan gates' first round (rulings 213 and 214)" before "Order of application", which lists each change (ruling 214 (3)). No Z edit, no other section, neither the script nor the table of blobs nor the reviewer's sections. In short: the words on search 6; ten tests instead of seven, with the three new tests named in the rows they belong to; rulings 208 to 215 and the plan's Amendment A3, with the two sentences of that amendment that QA does not copy; four new searches (10 to 13); the last row, which now says that the four arguments above are needed; and, in the addition, a paragraph on the row of search 2, which is not changed. **No count of a search moves** (ruling 214 (3)), and the stop cases are as they were.

### CR-023's `closeout` on copies with this record applied

Run on 2026-12-25 on copies of the documents in a scratch folder outside the repository: this record's script in mode `apply`, then CR-023's script, taken from CR-023's record as it stands with the addition, in mode `closeout` with the four arguments. Nothing was written to the repository.

```text
ok  paths, edits, close-out edits and blobs read from the record
ok  CNTR-004 is as expected before the close-out; blob, LF form 0e6853457dc92878ee8f56f133aa76cd6b17c6e8
ok  CNTR-007 is as expected before the close-out; blob, LF form 838ed82118dda0fd40951e3977f06d67b6d3c080
ok  DES-005 is as expected before the close-out; blob, LF form 75b4b925dda1a6c4c45af15a0f797bcdd3ad449d
ok  DES-009 is as expected before the close-out; blob, LF form 6f81ab6b5c63dd640edb701dde2927ca4946f314
ok  Z-1 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-2 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-3 CNTR-007 old at start 1, old before 1, new before 1; old after 0, new after 1
ok  Z-4 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-5 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-6 DES-009 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  close-out: reverse order gives the same texts
ok  close: CR-018 X-6 finds its old text once
ok  close: the current versions are v7 and v4
ok  close: close() in the port, Rule 7, the old limit, the bug record's front matter: 1 1 0 1
ok  close: the six further searches of the plan's start condition C2: yes yes yes yes yes yes
ok  close: notes of open code: 0 0 0 0 0
mode closeout texts 42 close-out 6 bad 0
```

Exit code 0. `closeout` writes nothing: the copies had the same blobs before and after it. Then `close` with the same arguments wrote the four documents (`written: 4 documents`, `bad 0`), and `git hash-object` of the copies gave the blobs "After CR-023's close-out" of this record's table, in both forms. Without the four arguments `closeout` ends in `bad 4` and `close` writes nothing.

---

## Order of application

G, H, J, N, L and Y in any order; the script tries both directions. **After** CR-023's first part (it is applied: `05c80659`) and **before** the second round of BUG-049's plan gates and before its start commit: the plan's start conditions C1 and C2 want a start commit that holds this record as `implemented`. **Before** CR-023's close-out edits, which stay open until BUG-049 closes.

- G-5 to G-10 and G-14 change seven places of one line, Rule 9; they share no word.
- G-3, H-4, J-7 and N-2 stand next to an old text of a Z edit of CR-023 and leave it whole (above).
- J-2 and J-3 change two places of one table row, J-5 and J-6 two places of another.
- H-6, H-8, H-10, H-11 and H-12 replace whole bullets of Rule 7 and wrap them anew at 96 columns; H-15 does the same for known gap 6; H-5, H-9, H-13, H-16 and H-17 change lines by hand. H-9, H-15 and H-16 stand next to one another and to H-7 and share no line.

---

## Applier's check

### The script

Save it as `cr024.py` in a folder outside every repository and run it from there. It reads edits, paths and blobs from this record, and the six close-out edits from the record of CR-023. A document keeps its own line endings, mixed ones too; an inserted line gets the ending of its place.

```python
"""CR-024 applier. Usage, from a folder outside every repository:
   python -I -X utf8 cr024.py <root> check|apply|applied [record [record of CR-023]]
<root>:  the repository, or a folder with copies of the documents under the same relative paths.
check:   applies the edits in memory, both ways round, compares the blobs, and simulates CR-023's
         close-out edits Z-1 to Z-6 on the result. Writes nothing.
apply:   the same check; writes the six documents only if nothing is bad.
applied: reads the documents as they are: old texts gone, new texts once, end blobs; simulates
         CR-023's close-out on them. Writes nothing."""
import hashlib, os, re, sys
here = os.path.abspath(os.getcwd())
while True:
    if os.path.exists(os.path.join(here, '.git')): sys.exit('stop: the current directory is inside a repository')
    if os.path.dirname(here) == here: break
    here = os.path.dirname(here)
if len(sys.argv) < 3 or sys.argv[2] not in ('check', 'apply', 'applied'): sys.exit(__doc__)
root, mode = sys.argv[1], sys.argv[2]
REC = 'sdlc/artifacts/build/change-records/CR-024-cntr-004-and-cntr-007-after-the-plan-gates-of-bug-049.md'
R23 = 'sdlc/artifacts/build/change-records/CR-023-a-backup-run-closes-its-mail-connections-before-bug-049.md'
X6 = 'These states are read in the library, not observed on a device; story U-073 observes them.'
OLD_LIMIT = 'Accepted limit: while a call of such a run is blocked, later backups wait'
EDIT = (r'^\*\*([A-Z]-\d+)\. \[([A-Z]+-\d+)\][^\n]*\*\*\nOld:\n~~~text\n(.*?)\n~~~\n'
        r'New:\n~~~text\n(.*?)\n~~~$')
def raw(p):
    with open(p, 'rb') as f: return f.read().decode('utf8')
def lf(t): return t.replace('\r\n', '\n')
def blob(t): return hashlib.sha1(b'blob %d\0' % len(t.encode('utf8')) + t.encode('utf8')).hexdigest()
def style(t):
    n, c = t.count('\n'), t.count('\r\n')
    return 'lf' if c == 0 else 'crlf' if c == n else 'mixed'
rec = lf(raw(sys.argv[3] if len(sys.argv) > 3 else os.path.join(root, REC)))
r23 = lf(raw(sys.argv[4] if len(sys.argv) > 4 else os.path.join(root, R23)))
paths = dict(re.findall(r'^\| `([A-Z]+-\d+)` \| `(sdlc/[^`]+)` \|', rec, re.M))
# key -> line endings of the working copy; start LF, start working copy, end LF, end working copy,
# after CR-023's close-out LF, after CR-023's close-out working copy
want = {k: (s, re.findall(r'`(\w{40})`', r)) for k, s, r in re.findall(r'^\| `([A-Z]+-\d+)` blobs \| (\w+) (\|.*)$', rec, re.M)}
edits = re.findall(EDIT, rec, re.M | re.S)
close = [r for r in re.findall(EDIT, r23, re.M | re.S) if r[0][0] == 'Z']
docs, part2 = sorted({r[1] for r in edits}), sorted({r[1] for r in close})
bad = 0
def test(ok, *what):
    global bad
    bad += not ok
    print('ok ' if ok else 'BAD', *what)
def do(text, old, new):
    m = re.search('\r?\n'.join(re.escape(l) for l in old.split('\n')), text)
    i = text.find('\n', m.start())
    end = '\r\n' if i > 0 and text[i - 1] == '\r' else '\n'
    return text[:m.start()] + new.replace('\n', end) + text[m.end():]
def run(text, order, show):
    first, text = text, dict(text)
    for i, k, o, n in order:
        # Z-3 of CR-023 only deletes: its new text is the end of its old one.
        s, b, was = lf(first[k]).count(o), lf(text[k]).count(o), lf(text[k]).count(n)
        good = s == b == 1 and was == o.count(n)
        if b == 1: text[k] = do(text[k], o, n)
        a = lf(text[k]).count(o), lf(text[k]).count(n)
        good = good and a == (n.count(o), 1)
        if show or not good:
            test(good, i, k, 'old at start %d, old before %d, new before %d; old after %d, new after %d' % ((s, b, was) + a))
    return text
def compare(text, at, name):
    for k, (kind, w) in want.items():
        test(blob(lf(text[k])) == w[at], k, name, 'blob, LF form', blob(lf(text[k])))
        if style(text[k]) == kind: test(blob(text[k]) == w[at + 1], k, name, 'blob, working copy (%s)' % kind, blob(text[k]))
        else: print('    ', k, name, 'working copy has other line endings than recorded; not compared')
def on_a_line(s, d): return any(s in l for l in d.split('\n'))
def words(found): return ' '.join('yes' if y else 'no' for y in found)
def marks(text, stage):
    c4, c7 = lf(text['CNTR-004']), lf(text['CNTR-007'])
    test(c4.count(X6) == 1, stage + ': CR-018 X-6 finds its old text once')
    v = (len(re.findall(r'^- \*\*Current version:\*\* v7 ', c4, re.M)), len(re.findall(r'^- \*\*Current version:\*\* v4 ', c7, re.M)))
    test(v == (1, 1), stage + ': the current versions are v7 and v4')
    # what start condition C2 of BUG-049's plan reads: the ten things CR-023's script tests, and four for this record
    front = lf(text['BUG-049']).split('\n---\n')[0]
    c2 = (c7.count('- close(): void'), len(re.findall(r'^7\. \*\*', c7, re.M)), c4.count(OLD_LIMIT), front.count('CNTR-MODERNIZATION-007'))
    test(c2 == (1, 1, 0, 1), stage + ': close() in the port, Rule 7, the old limit, the bug record\'s front matter: %d %d %d %d' % c2)
    six = [('Current version:** v7', c4), ('(10) A stop by the system does not reach', c4), ('on which the run has called an operation', c4),
           ('Current version:** v4', c7), ('Known gap 8: a go-ahead that is repeated', c7), ('MUST close each transport it has used for a backup', c7)]
    yes = [on_a_line(s, d) for s, d in six]
    test(all(yes), stage + ': the six searches of the plan\'s start condition C2 that CR-023\'s script tests too: ' + words(yes))
    four = [('a grace of 2 s', c7), ('a grace of 2 s', c4), ('send buffer is full', c7), ('send buffer is full', c4)]
    yes = [on_a_line(s, d) for s, d in four]
    test(yes == [stage == 'end'] * 4, stage + ': the four searches that start condition C2 adds for this record (the grace in Rule 7 and in Rule 9; the full send buffer in known gap 1 and in limit (1)): ' + words(yes))
    notes = (c4.count('Code not yet at v'), c4.count('> - **K-'), c7.count('Code not yet at v'),
             lf(text['DES-009']).count('Not in the code until'), lf(text['DES-005']).count('until it is done the notes of open code'))
    test(notes == (1, 1, 1, 1, 1), stage + ': notes of open code: %d %d %d %d %d' % notes)
    gone = (c4.count('at once (CNTR-MODERNIZATION-007'), c7.count('at once when the run'), c7.count('and at once, from a thread'),
            c4.count('written was not run'), c7.count('written was not run'), lf(text['U-086']).count('none was seen'))
    test(gone == ((0,) * 6 if stage == 'end' else (1,) * 6), stage + ': "at once" at a cancel (three places), "was not run" (two), "none was seen": %d %d %d %d %d %d' % gone)
def closing(text):
    out = run(text, close, True)
    test(run(text, close[::-1], False) == out, 'CR-023\'s close-out: reverse order gives the same texts')
    c4, c7 = lf(out['CNTR-004']), lf(out['CNTR-007'])
    notes = (c4.count('Code not yet at v'), c4.count('> - **K-'), c7.count('Code not yet at v'),
             lf(out['DES-009']).count('Not in the code until'), lf(out['DES-005']).count('until it is done the notes of open code'))
    test(notes == (0, 0, 0, 0, 0), 'CR-023\'s close-out: notes of open code: %d %d %d %d %d' % notes)
    return out
def store(text, keys):
    for k in keys:
        with open(os.path.join(root, paths[k]), 'wb') as f: f.write(text[k].encode('utf8'))
    print('written: %d documents' % len(keys))
test(len(paths) == 6 and len(edits) == 43 and len({r[0] for r in edits}) == 43 and len(docs) == 6
     and all(r[1] in paths for r in edits) and all('..' not in p for p in paths.values())
     and len(want) == 5 and all(len(w) == 6 for kind, w in want.values())
     and len(close) == 6 and part2 == ['CNTR-004', 'CNTR-007', 'DES-005', 'DES-009'] and all(k in paths for k in part2),
     'paths, edits and blobs read from this record; Z-1 to Z-6 read from the record of CR-023')
start = {k: raw(os.path.join(root, p)) for k, p in paths.items()}
if mode == 'applied':
    for i, k, o, n in edits: test((lf(start[k]).count(o), lf(start[k]).count(n)) == (0, 1), i, k, 'old text gone, new text once')
    end = start
    compare(end, 2, 'end')
    marks(end, 'end')
    compare(closing(end), 4, 'close')
else:
    compare(start, 0, 'start')
    marks(start, 'start')
    end = run(start, edits, True)
    test(run(start, edits[::-1], False) == end, 'reverse order gives the same texts')
    compare(end, 2, 'end')
    marks(end, 'end')
    compare(closing(end), 4, 'close')
    if mode == 'apply' and not bad: store(end, docs)
print('for the close-out of CR-023:', ' '.join('%s=%s' % (k, blob(lf(end[k]))) for k in part2))
print('mode', mode, 'texts', len(edits), 'bad', bad)
sys.exit(1 if bad else 0)
```

- **Before applying:** `python -I -X utf8 cr024.py <repository> check` ends in `bad 0`, exit code 0.
- **Applying:** `… apply` ends in `written: 6 documents` and `bad 0`; then `… applied` ends in `bad 0`. A further `check` reports `BAD`, as it must.
- **For CR-023's close-out:** the last line but one of every mode gives the four arguments.

**What the script also tests,** before and after the edits: CR-018's open close-out edit X-6 finds its old text once in CNTR-MODERNIZATION-004; the current versions are v7 and v4; the ten things that the plan's start condition C2 has read since Amendment A2 (four counts, `1 1 0 1`, and six searches); the four searches that C2 adds for this record, which answer `no` before and `yes` after; the five marks of open code, which stand before and after (`1 1 1 1 1`) and are gone after CR-023's close-out (`0 0 0 0 0`); and six strings that must be gone afterwards: "at once" at a cancel in three places, "was not run" in two, "none was seen" in one.

### The blobs

| Document | Line endings | Start, LF | Start, working copy | End, LF | End, working copy | After CR-023's close-out, LF | After CR-023's close-out, working copy |
|----------|--------------|-----------|---------------------|---------|-------------------|------------------------------|----------------------------------------|
| `CNTR-004` blobs | crlf | `62ba00722c11cca5d40cd2d467d634d7720db2a0` | `321404d5f5b7b0ef080eb1ba53c1e19d534a191c` | `0e6853457dc92878ee8f56f133aa76cd6b17c6e8` | `5b498aa4af0e54814c8b250cedd9f81bf248ea12` | `4b418999c06aaf79d186a4f598e068b76f369832` | `d24f19fd0ad64a5c4e74af1cf26fa8b5dcbbbae9` |
| `CNTR-007` blobs | crlf | `4711147bb520be4223ae17f8f3e302dbe102c3cf` | `b96eec476c4805098f8499e7f8d21ed749bd7ae7` | `838ed82118dda0fd40951e3977f06d67b6d3c080` | `b1079365176399fdddb44e217471affabae4a3ca` | `de0941f2edfa6f3585fb44b36c101f25bcbe6b30` | `267f2918d688b107143cc4d68ee048690ff5721e` |
| `DES-005` blobs | crlf | `943692ca8ce71423a2ae1db60a51a6e77e7e68c1` | `05122699fcac302590d7f8fefc8c852acf193415` | `75b4b925dda1a6c4c45af15a0f797bcdd3ad449d` | `592e47058d83ce627841b74980be54190fac34a8` | `52e130ef5ad8d7dfe4c86c5df99f2bb311126f77` | `4b4953e63f07e55d95cd5f4d62997267a3fef0d0` |
| `DES-009` blobs | mixed | `fc94aec9e82125e7f558553dd4153560d0b213f9` | `74dda7bbc1636ea730edea6c3345170efe63c03d` | `6f81ab6b5c63dd640edb701dde2927ca4946f314` | `635e1b07f3951684383ab9deda9bf5afc00a49d1` | `a149b3e01aac7a764ec9acabaa1969d10db484d3` | `e2edf6cb1cc82108ebae28e0618e147a3fd7d3ab` |
| `U-086` blobs | mixed | `e48497bc7db70f237b4d4a6368df2ca8f38cd0f3` | `c39b03227e8a6a5a700ac6137a706783b85b706a` | `45a0d5761a3f8e9248f0325677cade52e16ca2d2` | `690aea12bb88dff5e40d9427289a601d39baa511` | `45a0d5761a3f8e9248f0325677cade52e16ca2d2` | `690aea12bb88dff5e40d9427289a601d39baa511` |

**How they were computed:** the six documents and the two records were copied from the working copy to a scratch folder outside the repository, and the scripts were run on the copies (this record's `apply`, then CR-023's `close` with the four arguments). "Working copy" is `git hash-object --no-filters` of the copy; "LF" is the same on the text with every CRLF turned into LF. The start values, LF, are the blobs of `HEAD` (`git ls-files -s` at `05c80659`) and the "End, LF" values of CR-023's table. Story U-086 is not changed by CR-023's close-out; its last two columns repeat the end values. The script compares the working-copy form only when a document's line endings are of the recorded kind.

**The bug record's file is not compared by blob:** it has uncommitted changes that belong to the orchestrator and to the framework's hooks. The old text of Y-1 must be there once, which the script tests. As it is today (LF: `f7d8f3e9d4ec3f9632333a2d32749ff638a12104`), Y-1 gives `7ebfa5ddd34bb5eb9be4d6993585b5312375cb94`.

If a hook of the framework changes `updated_at` when a document is written, `applied` reports a wrong blob; `git diff` must then show that line as the only surplus.

### The output

Run on 2026-12-25 on fresh copies in a scratch folder outside the repository, with the script taken from this record. Mode `check`, in full; the last line, in brackets, is the author's note and not the script's:

```text
ok  paths, edits and blobs read from this record; Z-1 to Z-6 read from the record of CR-023
ok  CNTR-004 start blob, LF form 62ba00722c11cca5d40cd2d467d634d7720db2a0
ok  CNTR-004 start blob, working copy (crlf) 321404d5f5b7b0ef080eb1ba53c1e19d534a191c
ok  CNTR-007 start blob, LF form 4711147bb520be4223ae17f8f3e302dbe102c3cf
ok  CNTR-007 start blob, working copy (crlf) b96eec476c4805098f8499e7f8d21ed749bd7ae7
ok  DES-005 start blob, LF form 943692ca8ce71423a2ae1db60a51a6e77e7e68c1
ok  DES-005 start blob, working copy (crlf) 05122699fcac302590d7f8fefc8c852acf193415
ok  DES-009 start blob, LF form fc94aec9e82125e7f558553dd4153560d0b213f9
ok  DES-009 start blob, working copy (mixed) 74dda7bbc1636ea730edea6c3345170efe63c03d
ok  U-086 start blob, LF form e48497bc7db70f237b4d4a6368df2ca8f38cd0f3
ok  U-086 start blob, working copy (mixed) c39b03227e8a6a5a700ac6137a706783b85b706a
ok  start: CR-018 X-6 finds its old text once
ok  start: the current versions are v7 and v4
ok  start: close() in the port, Rule 7, the old limit, the bug record's front matter: 1 1 0 1
ok  start: the six searches of the plan's start condition C2 that CR-023's script tests too: yes yes yes yes yes yes
ok  start: the four searches that start condition C2 adds for this record (the grace in Rule 7 and in Rule 9; the full send buffer in known gap 1 and in limit (1)): no no no no
ok  start: notes of open code: 1 1 1 1 1
ok  start: "at once" at a cancel (three places), "was not run" (two), "none was seen": 1 1 1 1 1 1
ok  G-1 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-2 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-3 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-4 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-5 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-6 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-7 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-8 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-9 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-10 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-11 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-12 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-13 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-14 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  H-1 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  H-2 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  H-3 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  H-4 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  H-5 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  H-6 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  H-7 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  H-8 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  H-9 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  H-10 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  H-11 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  H-12 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  H-13 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  H-14 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  H-15 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  H-16 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  H-17 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  J-1 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  J-2 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  J-3 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  J-4 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  J-5 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  J-6 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  J-7 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  N-1 DES-009 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  N-2 DES-009 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  L-1 U-086 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  L-2 U-086 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Y-1 BUG-049 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  reverse order gives the same texts
ok  CNTR-004 end blob, LF form 0e6853457dc92878ee8f56f133aa76cd6b17c6e8
ok  CNTR-004 end blob, working copy (crlf) 5b498aa4af0e54814c8b250cedd9f81bf248ea12
ok  CNTR-007 end blob, LF form 838ed82118dda0fd40951e3977f06d67b6d3c080
ok  CNTR-007 end blob, working copy (crlf) b1079365176399fdddb44e217471affabae4a3ca
ok  DES-005 end blob, LF form 75b4b925dda1a6c4c45af15a0f797bcdd3ad449d
ok  DES-005 end blob, working copy (crlf) 592e47058d83ce627841b74980be54190fac34a8
ok  DES-009 end blob, LF form 6f81ab6b5c63dd640edb701dde2927ca4946f314
ok  DES-009 end blob, working copy (mixed) 635e1b07f3951684383ab9deda9bf5afc00a49d1
ok  U-086 end blob, LF form 45a0d5761a3f8e9248f0325677cade52e16ca2d2
ok  U-086 end blob, working copy (mixed) 690aea12bb88dff5e40d9427289a601d39baa511
ok  end: CR-018 X-6 finds its old text once
ok  end: the current versions are v7 and v4
ok  end: close() in the port, Rule 7, the old limit, the bug record's front matter: 1 1 0 1
ok  end: the six searches of the plan's start condition C2 that CR-023's script tests too: yes yes yes yes yes yes
ok  end: the four searches that start condition C2 adds for this record (the grace in Rule 7 and in Rule 9; the full send buffer in known gap 1 and in limit (1)): yes yes yes yes
ok  end: notes of open code: 1 1 1 1 1
ok  end: "at once" at a cancel (three places), "was not run" (two), "none was seen": 0 0 0 0 0 0
ok  Z-1 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-2 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-3 CNTR-007 old at start 1, old before 1, new before 1; old after 0, new after 1
ok  Z-4 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-5 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-6 DES-009 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  CR-023's close-out: reverse order gives the same texts
ok  CR-023's close-out: notes of open code: 0 0 0 0 0
ok  CNTR-004 close blob, LF form 4b418999c06aaf79d186a4f598e068b76f369832
ok  CNTR-004 close blob, working copy (crlf) d24f19fd0ad64a5c4e74af1cf26fa8b5dcbbbae9
ok  CNTR-007 close blob, LF form de0941f2edfa6f3585fb44b36c101f25bcbe6b30
ok  CNTR-007 close blob, working copy (crlf) 267f2918d688b107143cc4d68ee048690ff5721e
ok  DES-005 close blob, LF form 52e130ef5ad8d7dfe4c86c5df99f2bb311126f77
ok  DES-005 close blob, working copy (crlf) 4b4953e63f07e55d95cd5f4d62997267a3fef0d0
ok  DES-009 close blob, LF form a149b3e01aac7a764ec9acabaa1969d10db484d3
ok  DES-009 close blob, working copy (mixed) e2edf6cb1cc82108ebae28e0618e147a3fd7d3ab
ok  U-086 close blob, LF form 45a0d5761a3f8e9248f0325677cade52e16ca2d2
ok  U-086 close blob, working copy (mixed) 690aea12bb88dff5e40d9427289a601d39baa511
for the close-out of CR-023: CNTR-004=0e6853457dc92878ee8f56f133aa76cd6b17c6e8 CNTR-007=838ed82118dda0fd40951e3977f06d67b6d3c080 DES-005=75b4b925dda1a6c4c45af15a0f797bcdd3ad449d DES-009=6f81ab6b5c63dd640edb701dde2927ca4946f314
mode check texts 43 bad 0
(exit code 0)
```

The other modes, on the same copies, in this order (the last lines of each; the lines that begin with `$` and the lines in brackets are the author's notes):

```text
$ cr023.py <copies> closeout <record>          (before this record is applied; no arguments)
mode closeout texts 42 close-out 6 bad 0
(exit code 0)
$ cr024.py <copies> apply
written: 6 documents
for the close-out of CR-023: CNTR-004=0e6853457dc92878ee8f56f133aa76cd6b17c6e8 CNTR-007=838ed82118dda0fd40951e3977f06d67b6d3c080 DES-005=75b4b925dda1a6c4c45af15a0f797bcdd3ad449d DES-009=6f81ab6b5c63dd640edb701dde2927ca4946f314
mode apply texts 43 bad 0
(exit code 0)
$ cr024.py <copies> applied
for the close-out of CR-023: CNTR-004=0e6853457dc92878ee8f56f133aa76cd6b17c6e8 CNTR-007=838ed82118dda0fd40951e3977f06d67b6d3c080 DES-005=75b4b925dda1a6c4c45af15a0f797bcdd3ad449d DES-009=6f81ab6b5c63dd640edb701dde2927ca4946f314
mode applied texts 43 bad 0
(exit code 0)
$ cr024.py <copies> check          (a second time, after apply)
mode check texts 43 bad 98
(exit code 1)
$ cr023.py <copies> closeout <record>          (after apply, without the four arguments)
mode closeout texts 42 close-out 6 bad 4
(exit code 1)
$ cr023.py <copies> close <record> <the four arguments>
written: 4 documents
mode close texts 42 close-out 6 bad 0
(exit code 0)
$ cr023.py <copies> close <record> <the four arguments>          (a second time)
mode close texts 42 close-out 6 bad 16
(exit code 1)
$ cr024.py <copies> applied          (after CR-023's close-out: the end blobs of four documents no longer hold)
mode applied texts 43 bad 24
(exit code 1)
```

Mode `check` was also run read-only with the repository as `<root>`: the same lines. Neither `apply` nor any mode of CR-023's script that writes was run on the repository.

---

## Cascade Analysis

**Scope verified by search.** Both contracts, the three designs that CR-023 edited, story U-086 and the bug record's criteria were searched for "at once", "grace", "send buffer", "was not run", "none was seen", "not seen", "one caller", "seven", "half a second", "3 s", "cannot be created", "kinds of socket" and "Nothing was run", and every sentence on when the close at a cancel happens was read. Every hit is edited above or listed under "Not edited, and why". The other approved requirements, contracts and designs of the domain were searched for "at once when", "grace" and "send buffer": no hit that concerns a mail transport.

### Propagation Path

| Step | From Layer | To Layer | Propagated? | Evidence |
|------|-----------|----------|-------------|----------|
| 1 | Rulings 213 and 214 | The plan (Amendment A3) | Yes | the plan's blob `a2173d5f…`; its section 11 |
| 2 | The plan, the three reports | The two contracts | With this record | G-1 to G-14, H-1 to H-17 |
| 3 | The contracts | DES-MODERNIZATION-005, DES-MODERNIZATION-009 | With this record | J-1 to J-7, N-1, N-2 |
| 4 | The contracts | Story U-086's stated limit; the bug record's AC-5 | With this record | L-1, L-2, Y-1 |
| 5 | The plan's end step | CR-023's close-out table | By the dated addition in CR-023 | CR-023, "Addition of 2026-12-25, after the plan gates' first round" |
| 6 | The contracts | Code and tests | With BUG-049 | CR-023's close-out conditions, searches 1 to 13 |

### Fix Order

This record, then the second round of the plan gates, then the build of BUG-049, then CR-023's close-out with the four arguments.

### Hand-overs (the orchestrator writes them; no story is edited by this record)

**To story U-089** (contract verification, S-4; depth check, S-1; the review, B-1 and Should 1):
1. A backup that hangs in one of the accepted limits (1), case (a), (6) or (9) of Rule 9 returns no result at all for as long as it hangs, so a count of failed attempts never sees it; and the backups that wait behind it have not begun, so they return nothing either. Rule 9 says "an automatic backup that waits tells nobody". U-089's plan states this as a limit of its notification.
2. A run that is cancelled and whose work ends inside the grace ends as a cancellation without any mail error; one whose work does not end in time ends as a cancellation after one warning. Neither is a failed attempt (its AC-2 (b)). In limit (1), case (b), with the engine kind of socket as far as it was run, the cancelled run ends as a cancellation too, up to 120 s after the cancel; with the other outcome that was seen it hangs as in case (a) and returns nothing.
3. After a cancel a message can be uploaded a second time when the rest of the pass in flight lasted longer than the grace and the close fell between the upload's last byte and the return of its call (before the confirmation was read, or in the search for the new message's id that can follow it). No slow server is needed for it. CR-023's hand-over 2 to U-089 stands.

**To the orchestrator's device check of BUG-049** (ruling 213 (5); ruling 214 (1); ruling 215 (2); the plan, section 10, step 5):
1. The step is the first run of the cure's base on Android: a close from another thread ends a read on Android's TLS, for the kind of socket of the API level it runs on. Its record names the API level, the times of the cancel, of the warning and of "run cancelled", and the count of messages in the label against the SMS sent.
2. **What it measures for the grace is how long a pass of the loop lasts,** from the head of the loop to the return of the upload, for the first message of a run and for a later one: not only how long the server takes to confirm. The log has the lines to read it from: "backing up" and "sending … message(s) to server" are written at the verbose level (`BW:384`, `:390-392`), "watermark advanced" and "append confirmed" at the debug level (`BW:486-488`). The device's log is therefore read at the verbose level, or the first two lines are missing (the review's second pass, first Observation).
3. Both contracts now say that nothing had been run on Android when they were written, and point to the bug record for what its check on a device saw. The bug record must therefore say it, whichever way it ends, also "not conclusive" or "not run".
4. **If the step shows something that a sentence of Rule 9 or Rule 7 contradicts** (the close does not end the read; the cancelled run does not end within the 5 s), that is the case of CR-023's close-out paragraph "If BUG-049 is built otherwise than …": a change record first, then the close. A pass that lasts longer than 2 s contradicts no sentence: the texts say that it can.

**To story U-088:** CR-023's six hand-overs stand. One addition: after a close every later call on the transport fails with a `MailException`, also a second upload to a folder that was open (ruling 213 (1)). The older state that contract verification B-1 ran into, a folder that holds a closed connection after an I/O error followed by a connection that cannot be made, is as CR-023's hand-over 6 says; the planner's probe saw it once more without any close (the plan, Amendment A3, the third library probe).

**To story U-073:** the tests that carry the contract across the raise of the libraries are ten, not seven (CR-023's hand-over 1 to U-073 says seven). The depth check's remark that WorkManager 2.9.1's foreground service has no `onTimeout` is in the plan's hand-over (its section 12).

**To the bug record of BUG-049's close on the second copy** (ruling 215 (2)): two ways to narrow it further, neither built by BUG-049: a check for a cancellation right before the upload, so that a cancel which falls early in a pass ends the run before anything is sent; and a longer grace. The device check's figures for a pass belong with it.

**To the watchdog bug record at BUG-049's close** (rulings 208 to 211; CR-023, "New bug records", 1), three more members:
1. Accepted limit (1), case (b): a read behind a full send buffer, with the closing thread and its socket that stay for each such cancel.
2. The XOAUTH2 login's repeated continuation request (limit (8); the plan calls it member (iv)).
3. The same state without a cancel (limit (6) as G-14 has it): the library's own close of a connection after a read's time-out behind a full send buffer waits, on the run's thread, and the turn stays taken; reasoned, run by nobody. **Ruling 215 (3) asks the depth check to run it at the gates' second round.** If it is run, the brackets "reasoned …, run by nobody" in limit (6), in known gap 6 and in "What was shown", (c), are corrected to what the run shows, by a further change record or a close-out edit. The depth check's point 8 names the cure for all three and for limit (1), case (a): a plain socket under the TLS layer, which a close can end without writing.

### Affected In-Progress Work

| Story | Sprint | Phase | Action |
|-------|--------|-------|--------|
| BUG-049 | 025 | Planning (the plan gates' second round is next) | This record is applied first; the gates read the contracts as it leaves them. Nine points for the planner: the five of Scope Concern SC-4 and the four of the review's second pass |
| U-088, U-089, U-073 | 025 | Not started | The hand-overs above, written by the orchestrator when each is planned |

---

## Plan

- **Execution Window:** inline, after approval, before the second round of BUG-049's plan gates and before its start commit
- **Assigned To:** Orchestrator
- **Sprint:** 025

### Fix Checklist

1. [x] Independent review, first pass (FAIL on one Blocker in words; ruling 215); the second round. [x] Second pass (PASS); the third round. [x] Approval of this record (2026-12-25)
2. [x] **Rulings 213, 214 and 215 are recorded in the decision appendix,** each named once in the singular, with the commit that applies this record: G-3, G-5, G-7, H-4, H-5, H-7, J-5, Y-1 and a close-out condition of CR-023 cite them by number
3. [x] The five documents of the table of blobs have no uncommitted change; the bug record's file holds the orchestrator's and the hooks' uncommitted changes, which Y-1 leaves alone
4. [x] Script, mode `check`: `bad 0`
5. [x] Script, mode `apply`: `written: 6 documents`, `bad 0`; mode `applied`: `bad 0`
6. [x] `git hash-object` of each of the five documents gives its "End, LF" blob; the front matter of all six loads as YAML; "Code not yet at v7" stands in CNTR-MODERNIZATION-004 once and "Code not yet at v4" in CNTR-MODERNIZATION-007 once; both contracts are still `approved`
7. [x] The plan's start condition C2 on the documents as applied: `1 1 0 1` and ten times `yes`
8. [x] CR-023's script, mode `closeout`, with the record's path and the four arguments: `bad 0` (it writes nothing)
9. [ ] The plan is amended in the five points of Scope Concern SC-4 and the four of the review's second pass before its gates run again, or the orchestrator rules otherwise
10. [x] "Execution" filled in; this record set to implemented; commit, before BUG-049's plan gates
11. [ ] **Stays open, in CR-023:** Z-1 to Z-6, when BUG-049 closes, under the conditions of CR-023's table as its addition has them, with the four arguments

If a text is changed in the review, the end blobs change too: `check` then reports `BAD` and prints the new ones, and the four arguments change with them.

---

## Scope Concerns

Each was raised, not acted on, in the first round; the review judged each and ruling 215 decided. The last column says what was ruled and what the texts do now.

| # | Concern | Options | Ruled, and what the texts do now |
|---|---------|---------|----------------------------------|
| SC-1 | **Ruling 213 (3) calls the full send buffer "a stated limit, bounded by the 120 s of a read".** The run that shows the bound used Conscrypt's engine socket. The run with the desktop Java runtime's TLS showed no bound: after the read's time-out the run's thread waited in its own close behind the first one and had not ended 131 s after the close began (Evidence, 1). The app does not use that TLS on a phone; which of the two ends the file-descriptor kind of socket shows (Android 7, and the default on Android 8 to 10; the app's lowest level is API 24) is not known | (a) state the 120 s and what they rest on; (b) state the limit without a bound for Android 7 to 10; (c) no addition | **(a), and in the sentence that states the bound** (the review's Should 1; ruling 215 (3)). G-8 and H-8: "The read ends by its own limit of 120 s. What follows depends on the kind of socket. …"; H-6 and L-2 carry the condition too |
| SC-2 | **A case that no report names: the same state without a cancel.** A run nobody cancels, whose read times out behind a full send buffer, closes that connection itself (the library's own close after an I/O error, on the run's thread: Evidence, 14). By the reasoning of M-1 that close waits in the write of the alert, as the closing thread did; the run then keeps its turn, and a later cancel does not help. As at `05c80659`; not new with the fix. Reasoned; nobody ran it | (a) only under "by reading"; (b) a sentence in the contracts, marked as reasoned; (c) a run first | **(b) now, and the depth check is asked to run it at the gates' second round** (the review's Should 2; ruling 215 (3)). It stands under "Without a cancel", as a part of limit (6) and of known gap 6 (G-14, H-15), so the limits stay ten and the gaps eight. If it is run, the brackets are corrected to the result (hand-over to the watchdog record, 3) |
| SC-3 | **The plan gates' runs used the code of Amendment A2.** The 30,000 race runs, the 6,400 rounds and the release times ran before ruling 213 changed `open()`, added the skip and changed `abortConnections()`. The planner's third library probe ran the changed code on single sequences, not the races | (a) say so in the text; (b) drop the bracket when the gates' second round has repeated the runs | **(a)** (the review agrees). H-12 (b) says so in a bracket. (b) is the orchestrator's when the second round's reports are in |
| SC-4 | **Five points of the plan's Amendment A3 that this record cannot cure** (the plan is the planner's). (1) Its section 8 gives QA the words for AC-2 with "The tests set the limit to 0.5 s and 3 s"; since A3 the tests set 1.5 s and 4.5 s (Evidence, 13). (2) Its section 8, AC-1, and its section 11, row 5, state the 120 s of the full send buffer without the run that showed no bound; its section 3.4 has it. (3) Its section 11 says of CR-023's table "208 to 213"; the table now names 208 to 215. (4) Its section 3.7 and the words its section 8 gives QA for AC-3 have the condition that ruling 215 (2) corrects ("only if the server took longer than the grace of 2 s to confirm the upload in flight"); so has its section "The grace's figure". (5) Its section 11 still says that CR-023's table calls the search for `"transport-close"` "Not in the plan's file" (the review's last Observation) | The planner amends; or the orchestrator rules that CR-023's table suffices | **Amend** (the review agrees). Until then CR-023's close-out table says which two sentences of Amendment A3 QA does not copy, (1) and (4). **Four more points for the planner stand in the review's second pass (6 to 9),** among them a comment of the planned code (the helper's, E-17) that states the 120 s of the full send buffer without the condition the contracts now carry |
| SC-5 | **"Nothing was run on Android" will be untrue after the device step of ruling 213 (5),** which runs before BUG-049 closes, and no close-out edit of CR-023 touches the sentence | (a) word the two sentences so that they stay true; (b) a further close-out edit when the step's result is known | **(a)** (the review agrees). G-6 and H-12 (c) say "had been run … when this was written (2026-12-25)" and point to the bug record |
| SC-6 | **A MUST of two approved contracts changes without a version step.** Ruled (214 (2)); recorded because it is the first time in this engagement | - | **As ruled** (the review agrees). Each "Current version" bullet and each item 7 says why it is safe |

**Two remarks, no concern** (the review agrees with both).

1. **The grace is a wait of the thread of the close, and the texts say what it costs:** every cancel of a run that waits for a server which will not answer frees the turn about 2 s later than CR-023's words promised, and the times of limits (2) to (4), counted from the cancel, can be up to 2 s longer (G-6, since the second round).
2. **The four new searches of CR-023's table get no stop case of their own,** as instructed. The row of search 10 names the figure 2 s as what must be true, so another figure fails the row, and the paragraph under the table then applies.

**One new remark of the second round.** The words "for the first message of a run two logins and a `SELECT`" in G-6 are ruling 215 (2)'s and the review's; this record did not count the commands of an opening folder itself.

---

## Not verified

- **Nothing of the app was built or run:** no Gradle, test, device or network. Code was read at `05c80659` in the places the Evidence table marks.
- **No run of the three reports or of the planner was repeated.** Every figure of a probe in the two contracts is taken from `expert-depth-check.md`, `plan-review.md` or the plan, and each text says whose it is. The depth check relays the coroutine model and the reading of WorkManager from a fork of its own reviewer; this record uses neither.
- **Which kind of socket Android makes** is the depth check's reading of the platform's class files and sources; this record did not open them.
- **The planned code is read from the plan's text, not from code:** the plan's tool was not applied in a clone for this record. The counts of the four new close-out searches and of search 6 were counted in the plan's section 4 and its tool's text (Evidence, 12).
- **The ten tests do not exist yet.** "What was shown", (a), and the validation row of DES-MODERNIZATION-005 state what the plan's test class asserts; CR-023's close-out conditions check that the ten pass. That eight of them fail before the fix and that each injected fault fails its tests are the plan's statements, first tried at its red run.
- **That the platform closes the socket of a connection the library has dropped** when it collects it is the three reports' reading; nobody ran it.
- **Two statements of the contracts are reasoning, and say so:** when a cancel still leaves a second copy (nobody ran a cancel early in a pass of the loop, a large message on a slow link, or the first message of a run), and the same full send buffer without a cancel (limit (6); known gap 6). The second is to be run by the depth check at the gates' second round (ruling 215 (3)).
- **How WorkManager times a periodic request that carries a content trigger** was not read in the library; "a periodic request of 15 minutes" is ruling 215 (1)'s reading and story U-086's fact F-3, and the code names the period (Evidence, 11).
- **"Two logins and a `SELECT`" for the first message of a run** is the review's and the ruling's; not counted here (the second pass names the plan's own trace for it, its 2.5).
- **Nobody has searched the vendored library and the adapter for every unchecked exception that can cross the port.** Error Handling of CNTR-MODERNIZATION-007 says so since the third round (H-17); the third one it names, in the adapter's `openFolder`, was read (`K9MailTransport.java:435-436`), and that it is not reached today is the reviewer's reading of the preferences.
- **Rulings 213, 214 and 215 are not in the decision appendix yet** (its last Record is 97). CR-023's close-out condition on them is checked at the close.
- **The passages that CR-005 and CR-006 quote from CNTR-MODERNIZATION-007** were not identified one by one. Checked in the first round and again in the second: every line of CR-005 and CR-006 that stands in CNTR-MODERNIZATION-007 at `05c80659` still stands after this record's edits. The lines this record changes there are the frontmatter's `change_records`, the "Current version" bullet, the changelog entry of v4, Rule 7, two lines of Error Handling, three comment lines of the backup example and the last line of the Notes; CR-005 names Rule 1, the translation row and lines of the Overview, the boundary and the clauses of v2, and CR-006 the XOAUTH2 status. Neither set lies in a line this record changes.

---

## Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| The bug record, its notes of 2026-12-25 (rulings 208 to 215) and AC-5 | `sdlc/artifacts/build/sprints/sprint-025/BUG-049-one-hung-network-call-stops-all-later-backups-until-the-process-ends.md` | The rulings; Y-1 |
| The plan, Amendment A3 (the amendment's section; sections 1, 3.1 to 3.7, 6, 7 (I0, I4), 8 and 11) | `sdlc/artifacts/build/sprints/sprint-025/BUG-049/plan.md` | The twenty rows; the start condition C2; the end step; the tests; the planned code |
| The three reports (contract verification and depth check in full; the plan review's findings and its checks) | `sdlc/artifacts/build/sprints/sprint-025/BUG-049/plan-review.md`, `contract-verification.md`, `expert-depth-check.md` | The findings on the contracts' texts; the runs |
| CNTR-MODERNIZATION-004 (Versioning, Changelog, Rules 7 and 9, Error Handling, Notes) | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` | G-1 to G-14 |
| CNTR-MODERNIZATION-007 (the interface, Versioning, Changelog, Rules 6 and 7, Error Handling, the examples, Notes) | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-007-mail-transport.md` | H-1 to H-17 |
| DES-MODERNIZATION-005, DES-MODERNIZATION-009, DES-MODERNIZATION-014 (the places CR-023 edited) | `sdlc/artifacts/design/modernization/` | J-1 to J-7, N-1, N-2; no edit of DES-MODERNIZATION-014 |
| Story U-086 ("Stated limits", 1; the notes CR-023 added to) | `sdlc/artifacts/build/sprints/sprint-025/U-086-backups-wait-for-one-another.md` | L-1, L-2 |
| CR-023 (its close-out section, script, table of blobs, hand-overs); CR-022 (its dated addition, as the form) | `sdlc/artifacts/build/change-records/` | The Z edits; the script's form; the addition |
| The decision appendix (its last Records) | `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md` | Which rulings are recorded |
| `ImapConnection.java` (the XOAUTH2 login; `readResponse` and `close`), `ImapStore.java` (the check of the settings, the discovery of folders, `getConnection`), `ImapFolder.java` (the search for a new message's id, `:1231`) | `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/` | Evidence, 7, 8, 14 and 15; the third round |
| `K9MailTransport.java` (`openFolder`, `:431-438`) | `app/src/main/java/com/zegoggles/smssync/mail/transport/` | H-17 |
| `BackupWorker.kt` (the loop, the upload, the second pass), `WorkManagerScheduler.kt` (`scheduleIncoming`), `BackupTriggerWorker.kt` | `app/src/main/java/com/zegoggles/smssync/` | Evidence, 9 to 11 |

---

## Review (2026-12-25)

**Verdict: FAIL.** One Blocker, five Shoulds, five Coulds, five Observations. The Blocker is one sentence, in both contracts, that names the wrong condition for the thing this record is mainly for: when a cancel still leaves a second copy. It is cured by words. Everything else holds up: the 39 texts apply by text and in both orders, every blob of the table is the one computed, CR-023's close-out runs on the result with the four arguments and refuses without them, and the figures in the texts are those of the three reports and of the plan's Amendment A3.

Short names as in this record. Line numbers are of the code or the document named, at `05c80659`. "The planned code" is the plan's section 4 as Amendment A3 has it; none of it exists yet.

### Blocker

| # | Edit | Finding | Expected words |
|---|------|---------|----------------|
| B-1 | G-6; H-11; with them the hand-over to U-089, 3, and "Is this a change of meaning", first point | **"With the grace this needs a server that takes longer than 2 s over what the run has in flight" names the wrong measure and the wrong party.** The 2 s run from the cancel, on the closing thread (`workEnded.await(CANCEL_GRACE_MS …)`, the plan's E-17), and what has to end in them is the rest of one pass of the loop, not the server's confirmation: after the check at the head of the loop (`BW:381`) a run reads and converts a message, opens its folder and uploads, without a further check (`BW:383-396`, `:472-473`), and its work has ended only when it reaches the next one. A cancel that falls early in such a pass starts the 2 s before the upload has begun. So a second copy needs no slow server. Two ordinary cases: (1) a message whose sending takes longer than the rest of the 2 s, a picture message on a slow uplink, with a server that confirms in a tenth of a second: the grace ends while the last bytes are on their way or just after, the close cuts the read of the confirmation, and the server has, or still gets, the whole text; (2) the first message of a run on a phone's connection, where the opening of the folder alone is two logins and a `SELECT`: the pass takes longer than 2 s with a sound server, and a cancel that came during the logins ends its grace in the wait for the confirmation. The author saw half of this (the bracket "an upload and, before it, the opening of its folder") and kept "a server that takes longer". The texts on what happens inside the grace are right; only this condition is not. Reasoned from the planned code and from how a pass runs; nobody ran it, and the device step of ruling 213 (5) would measure the wrong time if it measured only the server's confirmation | G-6: "With the grace a second copy needs that what the run has in flight when it is cancelled does not end within 2 s of the cancel, and that the close then falls after the server has got the whole message: the rest of one pass of its loop, which is the reading of a message, the opening of its folder, the upload and the server's confirmation. A server that is slow to confirm does that; so does a large message on a slow link, and so can the first message of a run, whose folder has to be opened first. How long a pass takes on a phone was not measured for this rule." H-11: "At a cancel this needs that what the caller has in flight ("Who closes") does not end within the grace, counted from the cancel: a server that is slow to confirm, or an upload that is itself slow. If the confirmation comes in time, the call returns, and the message is stored and recorded once." The hand-over to U-089 and the first point of "Is this a change of meaning" follow. The words are ruling 213 (4)'s: to be ruled, 1 |

### Shoulds

| # | Edit | Finding | Expected words |
|---|------|---------|----------------|
| 1 | G-8; H-8; H-6, "Who closes"; L-2; the hand-over to U-089, 2 | **The bound of case (b) is stated flat and limited only at the end of a long bracket.** "The read ends by its own limit of 120 s, and the turn is free then" (G-8), "and the call throws then" (H-8), "In case (b) the run ends and gives its turn back while that thread remains" (H-6), "the lock is free only when that read ends by its own 120 s" (L-2) and "ends up to 120 s after the cancel" (the hand-over) each say more than the one run that shows it: Conscrypt's engine socket, desktop build. With the desktop Java runtime's TLS the read timed out too and the run's thread then had not ended 131 s after the close began. The last sentence of G-8 and of H-8 says so; a reader of the first sentence, or of H-6 alone, does not get there. That the read itself ends by its 120 s is shown on both and can stand flat (G-4, J-4, J-5 are right as they are) | G-8: "The read ends by its own limit of 120 s. What follows depends on the kind of socket: with the engine kind the run's own close of the connection returns, the run ends as a cancellation and the turn is free then, not within the 5 s; with a TLS whose second close waits behind the first (seen with the desktop Java runtime's) the run's thread stays in that close and the turn stays taken, as in case (a)." H-8 the same for "the call throws then". H-6: "In case (b), with the engine kind of socket, the run ends …". L-2: "the lock is free at the earliest when that read ends by its own 120 s" |
| 2 | Scope Concern SC-2; H-12 (c); G-9, H-9; "Not edited, and why", first point | **The same state without a cancel is a further case, it is older than the fix, and the record's reason for leaving K-6 contradicts it.** Judged under "The author's remarks", SC-2. In short: the reasoning is right by the code; the case is not inside limit (1) as worded, which stands under "At a cancel"; and it is as at `05c80659`, not new. By the same reasoning the sentence under "Not edited" ("the turn, which today is free when such a read ends by its 120 s") is doubtful: today no close by the engine comes first, so the library's own close is the first and would wait | Option (b) of SC-2 now, marked as reasoned, and (c) if a run is cheap. In the list "Without a cancel", at limit (6), and in known gap 6: "The library's own close of a connection after an I/O error is such a write too: when a read has ended by its 120 s behind a full send buffer and no close by the engine came first, that close writes the closing alert, waits on the run's own thread, and the run keeps its turn until the operating system gives the connection up; a later cancel does not help (reasoned from the probes of limit (1); run by nobody; as before v7)." Under "Not edited": "whether the turn is free then today is not known (Scope Concern SC-2); K-6 cannot be changed without the old text of Z-1" |
| 3 | G-6, "Why a grace"; H-11, last sentence | **The reason given for "an ordinary event" is wider than the code, and H-11 is wider than G-6.** A change of the phone's messages does not enqueue `INCOMING`; the content trigger does, and it is a periodic request of 15 minutes (`WorkManagerScheduler.kt:126`, `:226-240`), which by story U-086's fact F-3 "runs at most every 15 minutes". So a change while an `INCOMING` backup uploads replaces that backup only if the trigger's next period has come, which needs a backup that is still uploading about a quarter of an hour after the change that started it. H-11 says "an automatic backup", which also takes in `REGULAR`, and a change never replaces that. The depth check's S-1 and ruling 213 (4) have the same premise. A cancel during an upload is ordinary all the same, for other reasons: "Stop" on the screen, a new start of the same kind, and the system's stop of an automatic run that has uploaded for about ten minutes. How WorkManager times a periodic request with a content trigger was not read again here; F-3 is the engagement's own record | G-6: "Why a grace: a cancel finds a run wherever it stands, and a run that uploads many messages spends most of its time in uploads. "Stop" on the screen, a new start of the same kind and a stop by the system of a long automatic run are such cancels; so is a change of the phone's messages that the content trigger passes on while an `INCOMING` backup still uploads (the trigger runs at most every 15 minutes), which replaces that backup (INV-1)." H-11: "… and such a cancel is no rare event (CNTR-MODERNIZATION-004, Rule 9)." To be ruled, 4 |
| 4 | H-12 (b); "A call that a limit ends" and Error Handling of CNTR-MODERNIZATION-007 (not edited) | **The planner's third probe is cited for its good half only, and a sentence of the contract that it contradicts stays.** H-12 (b): "after a cut by the limit for the answer the same folder went on with the transport's other connection". The same probe, with the server gone after the cut: the second upload failed with the checked exception and the third threw the unchecked "open() called after close()" across the port (the plan, Amendment A3, "What was run", and 3.9 (c)). That is the older state of a folder that holds a closed connection, as at `05c80659`, and the worker makes no such call. But Error Handling says "the one known exception is a malformed reply", and a run has now shown a second. The sentence "every later operation that needs the server fails, with a `MailException`" is not touched by this: it stands in "`close()`" and speaks of operations after a close, where the check at the head of `open()` makes it true (traced for a connection the library had closed before the close as well) | H-12 (b), after "the transport's other connection": "; with the server gone after the cut, the second upload failed with the checked exception and the third threw an unchecked one". In "A call that a limit ends": "What a later call on the same folder does is not promised: if the connection that should replace the cut one cannot be made, a further call on that folder can throw an unchecked exception across the port (seen in a probe; as before v4; the engine makes no such call)." Error Handling: "the two known exceptions are a malformed reply (Rule 6) and that call (Rule 7)" |
| 5 | "Is this a change of meaning for the user?" | **It compares with CR-023's words, which were never built, and so calls both points "towards what the owner would expect".** Against the app as the owner runs it the first point is the other way round: today a cancelled backup finishes the upload in flight, however long it takes, and records it (`BW:472-481`; the plan, "The grace's figure"), so a cancel never leaves a second copy. With BUG-049 it can, whenever the rest of the pass takes longer than 2 s (B-1). That is the price of freeing the turn, and it is a fair one, but it is what the owner has to be told, and no text of CR-023 or of this record says it against today's app | First point: "Against the app as it is: a cancel no longer waits for the upload in flight without a limit. It waits 2 s. If the upload is confirmed in that time, nothing changes; if not, the upload is cut, and the message can be on the server without being recorded, so that the next backup stores a second copy. Before BUG-049 that could not follow from a cancel. Against CR-023's words ("at once") it is the smaller price: …" |

### Coulds

| # | Edit | Finding | Proposed |
|---|------|---------|----------|
| 6 | Rule 9, limits (2) to (4) (not edited); G-6 | With the grace the close comes up to 2 s after the cancel, and until then the run goes on: a connect or a pause that begins inside the grace ends up to 2 s later than "30 s" and "8 s" counted from the cancel. The limits do not say from when they count | In G-6, after "The 5 s hold the grace": "The times of limits (2) to (4) count from the close, so from the cancel they can be up to 2 s longer" |
| 7 | H-6, "Who closes" | "The vendored library has one such path": a second one is in plain sight. `getConnection()` closes a pooled connection only at an I/O error (`Store:318-327`); a `NO` or `BAD` to its `NOOP` is a `MessagingException`, leaves the method, and the connection is neither closed nor pooled. Read, not run | "One such path was found, and a second is like it: …; and a pooled connection whose `NOOP` the server refuses" |
| 8 | J-3 | "… its transport is closed once, at the end, on the run's own thread and inside its turn (both shown with transport doubles)": H-12 (a) says rightly that no injected fault proves the words on the thread and the turn | "(both shown with transport doubles; the thread and the turn are asserted, and no injected fault proves them)" |
| 9 | H-12 (c) | "the grace near its 2 s in the app" stands under reading; the planner's model ran it (a reply after 2.5 s was cut at 2 s), and (b) says so. Under (c) it is the app that nothing ran near the 2 s | "the grace near its 2 s through the worker (the model in (b) is of the helper alone)" |
| 10 | "The output" | The lines `exit code 0` and `exit code 1` in the two blocks are the author's notes; the script prints none of them. The first block is headed "in full" | Say so above the first block, or put them in brackets |

### Observations

- **The brief for this review speaks of nine remarks;** the record has six scope concerns and two remarks. All eight are answered below.
- **CR-023's script is not the one of the two passes on CR-023** (it now tests six searches of start condition C2 as well). It was taken from CR-023 as it stands and run as it is.
- **After CR-023's close-out,** item 6 of each changelog will read "Bug record BUG-049 brought the code to items 1 to 4; it is done." and item 7 after it "before any code had reached v7". Each is true of its time; the order reads oddly and cannot be changed without an old text of a Z edit.
- **CR-023's row for search 2** calls the sentence on `doWork`'s typed catch "the last sentence but one of A-9's new text". After G-11 two sentences follow it in the contract; the row still names it by A-9, which is enough.
- **For the planner, with SC-4:** the plan's 3.7 and the words its section 8 gives QA for AC-3 have B-1's condition ("only if the server took longer than the grace of 2 s to confirm the upload in flight"), and its section 11 still says that CR-023's table calls the search for `"transport-close"` "Not in the plan's file".

### The author's remarks

| Remark | Judgement |
|--------|-----------|
| SC-1 (the 120 s rest on one kind of socket) | **Agreed, option (a), with Should 1:** the addition is right and necessary; it has to stand in the sentence that states the bound, not after it. Ruling 213 (3) says "bounded by the 120 s of a read" without the condition: to be ruled, 2 |
| SC-2 (the same state without a cancel) | **Right, by my reading; a further case; not new.** `readResponse` catches the read's time-out and calls the connection's own `close()` before it rethrows (`Conn:722-735`); that closes the input stream, the output stream and the socket, in this order, on the caller's thread (`Conn:635-646`), and the folder's handler calls it once more (`Folder:1383-1393`). The first of these is the first close that the TLS socket sees. By the depth check's reading of the engine socket (state, engine, write what is pending, then close the socket; no lock) it writes the closing alert and waits for room, as the closing thread did in M-1; in that run the reader's own close returned in half a millisecond only because the closing thread's close had come first and had set the state. With the desktop Java runtime's TLS the first close waits likewise. **Not inside limit (1) as worded:** its first two sentences would cover any close, but the limit stands under "At a cancel", its two cases are a cancel's, and its outcome differs: here the run's own thread waits, the turn stays taken, and a later cancel does not help with the engine kind. It belongs under "Without a cancel", beside limit (6), whose outcome it shares. **As at `05c80659`, not new with the fix:** the planned code does not touch `Conn`'s `close()`, and today the same thread would wait in the same close and keep the turn (since story U-086; before it, only itself). With the fix a cancel that comes first even helps, with the engine kind. Recommended: (b) now, marked as reasoned, in the words of Should 2; (c) if the depth check's probe can leave the cancel out at little cost. Nobody ran it, and I did not |
| SC-3 (the gates ran the code of Amendment A2) | **Agreed, (a).** H-12 (b) says it in the right place and names the three changes; the fourth, the grace, is not library code |
| SC-4 (three points of the plan) | **Agreed: amend.** A fourth and a fifth point: Observations, last |
| SC-5 ("Nothing was run on Android") | **Agreed, (a).** "Had been run … when this was written (2026-12-25)", with the pointer to the bug record, stays true whatever the device step shows |
| SC-6 (a MUST changes without a version step) | **Agreed as ruled.** Both "Current version" bullets and both items 7 say why it is safe; nothing has been built on v7 or v4 |
| Remark 1 (what the grace costs) | **Agreed,** with Could 6 |
| Remark 2 (no stop case for the four new searches) | **Agreed.** The row of search 10 names the figure, and the paragraph under CR-023's table covers a row that does not hold |

### Read and found right

| Text | Against |
|------|---------|
| Inside the grace: "nothing is cut … the run stops at its next check … closed once, at the end" (G-6, H-6, G-11) | The plan's E-17: the latch is counted down in the helper's `finally`, and the closing thread closes only if its wait ran out; the plan's model (a reply after 500 ms: recorded, one close, on the run's thread). The next check is the publishing of the progress or the head of the loop (`BW:381`, `:416`) |
| After the grace: the 5 s, what they hold, and for which calls (G-6, J-2) | The plan, "The grace's figure" and 3.4; the test's bound. A read, a handshake, a write on an unencrypted connection; the exception of case (b) stands in the same place |
| Limit (1) and known gap 1, case (a) and the figures of case (b); limit (5) and known gap 5 (G-8, G-9, H-8, H-9) | `expert-depth-check.md`, M-1 and section 2, figure by figure: 117.5 s, 0.5 ms, 131 s, 8 KiB, about 2 ms; a second close waits (the desktop Java runtime) or returns at once (Conscrypt) |
| Limit (8) and known gap 8 with the XOAUTH2 login (G-10, H-10) | `Conn:374-399`: an empty line for every continuation request of one element, inside the loop that reads until a tagged reply. "Read, not run" is right |
| G-11: the first transport, the second pass | `BW:202-203`; `BW:511-535`: the second transport is made inside the `try` whose catch is for `MailException`, and a refused XOAUTH2 login is one by type. No clash with CR-023's sentence on the first pass |
| H-6: the connection of the check of the settings | `Store:306-316`, `:243-256` |
| H-12 (a) and J-2, J-3: ten tests, 1.5 s and 4.5 s, half a second, which tests use doubles | The plan's section 6, test by test, and its `TRICKLE_LIMIT_MS`, `SLOW_LIMIT_MS` |
| H-12 (b) and G-6: the planner's probes apart from the gates'; 30,000 runs and their three parts; 6,400 rounds; 0.3 to 3.5 ms; 36.2 ms and 73.5 ms | `expert-depth-check.md`, section 2; `plan-review.md`, "How it was checked"; the plan, Amendment A3, "What was run" |
| The kind of socket for each API level; API 25, 27 and 30 to 32 named as not read (G-6, H-12 (c)) | `expert-depth-check.md`, S-3 and section 5 |
| The two lists after the edits | Ten limits, once each and in order, in Rule 9; eight known gaps in Rule 7 with the same numbers and titles; every "limit (n)", "known gap n" and "case (b)" points where it should; rulings 208 to 211, 213 and 214 named alike in both. Read on copies after `apply` |
| Items 6 and 7 of both changelogs; the "Current version" bullets; the Notes | Item 6 is whole and is found once by Z-2 and Z-4; item 7 follows it in each |
| The phrases of start condition C2 | "a grace of 2 s" and "send buffer is full" each stand unbroken on a line in both contracts; no line of Rule 7 is longer than 96 characters |
| CR-023's close-out table as its addition has it | The plan's end step (section 7, I4) and section 11: thirteen searches in the plan's order with 3, 3, 1, 1, 1, 2, 2, 1, then 1, then four times 1; the four files of "not touched"; the adapter's `9 0`; ten tests; rulings 208 to 214, each in the singular. At `05c80659` the four new searches and the search for rulings 213 and 214 print nothing, as expected |
| The cascade | Own search over the designs, the contracts, the requirements, the sprint plan and stories U-073, U-088 and U-089 for the close at a cancel, "at once", the 5 s, the number of tests, a send buffer and a closing alert: no sentence found outside the six documents that the grace, the full send buffer or the new counts make untrue. DES-MODERNIZATION-014's note stays true |

### Script

Both scripts were taken freshly from their records and run in a new folder outside every repository, by a helper agent on the reviewer's instruction, because the reviewer had no shell. The reviewer read this record's script and the results. In the repository only this record's `check` was run; `git status --short` was the same before and after, and nothing is staged.

| Run | Result |
|-----|--------|
| This record's `check` on the repository | `mode check texts 39 bad 0`, exit 0; 93 lines `ok`, none `BAD`; the 95 lines are the record's block, line for line (Could 10 for the 96th) |
| The blobs | All 30 of the table equal those computed; the five "Start, LF" equal the blobs of `05c80659`. The bug record: `fafc1a69…` before, `b5b8b079…` after. The plan is `a2173d5f…` |
| On copies: CR-023's `closeout` before this record is applied | `bad 0` |
| `apply`; `applied` | `written: 6 documents`, `bad 0`; `bad 0` |
| `check` and `apply` once more | `bad 90`; nothing written |
| CR-023's `closeout` and `close` without the four arguments | `bad 4` each, the four blobs of this record printed; nothing written |
| CR-023's `closeout` with the four arguments | `bad 0`; the output is the block of "CR-023's `closeout` on copies", line for line |
| CR-023's `close` with them; once more | `written: 4 documents`, `bad 0`, and the four "After CR-023's close-out" blobs in both forms; then `bad 16`, nothing written |
| This record's `applied` after that | `bad 24`, as the record says |
| Line endings | The three CRLF documents stay CRLF; DES-MODERNIZATION-009 keeps LF in lines 12 to 14; story U-086 has LF in lines 1 to 49 and the bug record in lines 1 to 30 |
| Front matter | All six, and both records, load as YAML after `apply` and after CR-023's `close` |

### To be ruled by the orchestrator

1. **Ruling 213 (4), "A second copy then needs a server that takes longer than that time to confirm":** corrected as B-1 says, in the contracts and in what the owner is told.
2. **Ruling 213 (3), "bounded by the 120 s of a read":** for the engine kind of socket, as run on the desktop build (SC-1; Should 1).
3. **SC-2:** stated now as reasoned (recommended), or run first.
4. **Ruling 213 (4), "an SMS that arrives while an automatic backup uploads cancels that backup, so this would be a usual event":** the reason is narrower than that (Should 3); the grace stands on the other cancels.
5. **What the owner is told** (Should 5): that a cancel during an upload can now leave a second copy, which it could not before.
6. **For the planner:** SC-4, with the two further points of the Observations.
7. Texts that are taken change the end blobs and the four arguments: `check`, the table of blobs and CR-023's `closeout` on copies are done again.

### Not verified in the review

- **Nothing of the app was built or run.** The planned code is read from the plan's section 4, not from code. No run of the three reports or of the planner was repeated.
- **B-1 and Should 2 are reasoning:** nobody ran a cancel early in a pass, a large message on a slow link, or a read that times out behind a full send buffer without a cancel.
- **How WorkManager times a periodic request that carries a content trigger** (Should 3) was not read in the library; story U-086's fact F-3 is taken as recorded.
- **Nothing on Android;** which kind of socket each level makes, and the close order of the engine socket, are the depth check's reading.
- **The plan review and the contract verification** were read in their findings and in the places this record cites; the depth check in its sections 2 to 5.
- **Read by search hits only:** the requirements, the designs other than the two edited, stories U-073, U-088 and U-089, the sprint plan.
- **The script's runs and the counts on the copies** are the helper agent's; the reviewer did not see the copies.
- **Rulings 213 and 214** were read in the bug record's sixth and seventh note of 2026-12-25; they are not in the decision appendix yet.

### Second pass

**Verdict: PASS.** No Blocker stands. The Blocker and all five Shoulds are cured in the edits as they now read, and the five Coulds and the Observations are answered. New with the second round: no Should against this record, five Coulds (11 to 15) and three Observations; and four points more for the planner, one of which changes a comment of the planned code. The record can be approved and applied as it stands; if Coulds are taken, `check` has to end in `bad 0` with new blobs and new arguments, and no third pass is needed for that.

Read for this pass: the section "Second round"; "Description", "Is this a change of meaning", the evidence table, "Not edited, and why", the scope concerns and the hand-overs as they now stand; Rule 9 of CNTR-MODERNIZATION-004 and the whole of Rule 7 and of Error Handling of CNTR-MODERNIZATION-007 as the 43 edits leave them, on a copy after `apply`; ruling 215 in the bug record's eighth note of 2026-12-25; CR-023 as `git diff` shows it against `05c80659`.

**The first pass, point by point**

| Point | Judged | Where, and what is left |
|-------|--------|-------------------------|
| B-1 | **Cured** | G-6 ("When a cancel still leaves a second copy"), H-11, L-2, J-3, "Is this a change of meaning", the hand-overs to U-089 and to the device check. The measure is the rest of the pass in flight, counted from the cancel; no text says "a server that takes longer" any more (searched on the copy). "Two logins and a `SELECT`" for the first message of a run is the plan's own trace (its 2.5: one connection for the check that the folder exists, one for its name, then the `SELECT`), so the author's new remark needs no further count. Coulds 11 and 12 for two words |
| Should 1 | **Cured** | G-8, H-8: "The read ends by its own limit of 120 s. What follows depends on the kind of socket …", with both outcomes and "not known" for the file-descriptor kind. H-6 ("with the engine kind of socket"), L-2 ("at the earliest"), the hand-over to U-089, 2 |
| Should 2 | **Cured** | G-14 and H-15: under "Without a cancel", as a part of limit (6) and of known gap 6, "reasoned …, run by nobody; as before v7" and "as before v4". Against the code at `05c80659`: `Conn:722-735` and `:635-646`, as in the first pass. Case (b) of limit (1) and of known gap 1 points to it rightly ("Without a cancel the same state is that of limit (6)"), and with that sentence K-6's "describe the code as it is" no longer misleads; "Not edited, and why" says so. "Whatever is cancelled later" and "a later `close()` by the engine does not end it" agree with both outcomes that were seen for a second close |
| Should 3 | **Cured** | G-6, "Why a grace": the four cancels, the trigger as a periodic request of 15 minutes, "ordinary …, though not a frequent one". H-11 points to Rule 9. No text says any longer that an arriving SMS cancels a running backup; ruling 215 (1) corrects ruling 213 (4). Could 13 for one word |
| Should 4 | **Cured** | H-12 (b) cites the probe whole; H-16 says what a later call on the same folder can do; H-17 names it in Error Handling. Coulds 14 and 15 |
| Should 5 | **Cured** | "Is this a change of meaning" compares with the app as it is, and says what the owner is told |
| Coulds 6 to 10 | **Taken** | Could 6 in the author's own words, which are better than mine: a connect that began before the close does not count from the close. Could 7: read again here, `Store:318-334` |
| Observations | **Answered** | Item 7 of each changelog now ends "before bug record BUG-049 was built" and reads right before and after CR-023's close-out (read on copies in both states). The paragraph on the row of search 2 in CR-023's addition names the sentence meant |
| "To be ruled", 1 to 5 | **Ruled** (ruling 215) | 3: stated now, and the depth check is asked to run it. 6 is open by design, at the planner (below). 7 is done |

**New with the second round**

| # | Grade | Edit | Finding | Proposed |
|---|-------|------|---------|----------|
| 11 | Could | G-6; H-11; the hand-over to U-089, 3 | "… and the close then falls between the last byte of the upload and its confirmation" leaves out the window behind the confirmation that "Rule 6 stands" names three sentences earlier: with a server that names no id, the search for the new message's id follows the `OK` inside the same call (`Folder:1231`), and a close that falls there also leaves a stored message unrecorded | "… between the last byte of the upload and the return of its call: before the confirmation is read or, where the server names no id for the new message, in the search that follows it" |
| 12 | Could | G-6 | "A second copy arises when …": two sentences earlier the rule says rightly that the server "may" have stored the message, and whether a server keeps two copies of one Message-ID is not known ("Is this a change of meaning") | "A second copy can arise when …" |
| 13 | Could | H-11 | "A cancel during an upload is no rare event" beside Rule 9's "an ordinary event, though not a frequent one": the two contracts should use one phrase. "No rare event" was my wording in the first pass; Rule 9's is ruling 215 (1)'s and is the better one | "is an ordinary event, though not a frequent one" |
| 14 | Could | H-16 | "What a later call on the same folder does after such an end" follows the sentences on a restore, whose "end" is a success with a smaller count; the next clause speaks of an upload | "What a later call on the same folder does after a call that a limit has ended, as after any other I/O error, …" |
| 15 | Could | H-17 | **"The two known exceptions": by my reading there is no third that a caller can reach today, but the count claims more than was looked for.** The adapter translates the library's checked exceptions and nothing else, so whatever unchecked exception the library or the adapter throws crosses the port. One more stands in plain sight in the adapter itself, `openFolder`'s `IllegalStateException` when no folder name is set for the kind (`Adapter:435-436`); the preferences always give a default name, so it is not reached. `RestoreWorker` has had its own catch for an `IllegalStateException` of the library since before this contract (`RW:265`, `:342`). No search for every unchecked throw of the vendored library was made, by the author or by me | "… the known exceptions are two: a malformed reply (Rule 6) and a further call on a folder whose cut connection could not be replaced (Rule 7 …). The adapter translates the library's checked exceptions only; no search for every unchecked one was made." |

**Observations**

- **The hand-over to the device check, 2,** names four log lines to read the length of a pass from. Two of them are written at the verbose level (`BW:384`, `:390-392`) and the two on the watermark at the debug level (`BW:486-488`); whether the device's log holds them depends on how it is read. For the orchestrator's step.
- **Error Handling of CNTR-MODERNIZATION-007 after H-17** has three lines of 101, 106 and 121 characters. The section was not wrapped evenly before (one line of 160 stands there since CR-021), and none of the plan's phrases is searched there. Rule 7 itself stays within 96.
- **DES-MODERNIZATION-005's risk row** (J-5) does not name the new part of limit (6); its words "a write that the server does not take … [is] not bounded" cover it as the contract now defines that limit. No edit needed.

**The four new edits and the consistency of the whole**

| Text | Against |
|------|---------|
| G-14, H-15 | The code at `05c80659` (above). The limits are still ten and the known gaps eight, once each and in order; the titles of limit (10) and of known gap 8 stand where the plan's start condition looks for them |
| H-16 | The plan, Amendment A3, the third library probe: with the server gone after the cut, the second upload failed with the checked exception and the third threw the unchecked one. "The engine makes no such call": the worker ends its loop at the first `MailException` (`BW:321-324`) |
| H-17 | Could 15 |
| Rulings named | "208 to 211 and 213 to 215" at the head of Rule 9's part and of Rule 7; "208 to 211, 213 and 215" for the limits and the gaps; 213 to 215 in both items 7 and in the bug record's AC-5. Ruling 214 decides no limit, so its absence from the limits' brackets is right |
| The two contracts, the two designs, story U-086 | Case (b) and its two outcomes, the state without a cancel, the second copy and where cancels come from are said alike wherever they are said; J-3 names "a cancel that falls early in a pass of the loop" among what no test shows; L-2 carries the second copy and "at the earliest" |
| CR-023 as changed this round | `git diff` against `05c80659`: five hunks, four in the close-out table (rows of search 1, of searches 6 and 7, the new rows with the tests and the rulings, the last row) and one that adds the section "Addition of 2026-12-25". Nothing else differs; no Z edit, not the script, not the table of blobs, not the review. The row on the rulings asks for 208 to 215 with eight `-e`, each in the singular, and names the two sentences of Amendment A3 that QA does not copy; both are named rightly |

**For the planner** (the orchestrator sends them on). The author's five points under SC-4 stand. Four more:

6. **A comment of the planned code says what the contracts now deny.** The helper's comment in E-17 reads: "or while its send buffer is full, when a read of the work ends by its own limit of 120 s, the turn is then given back, and the closing thread and its socket stay". Rule 9 and Rule 7 now say that this follows with the engine kind of socket as far as it was run, and that with the other outcome that was seen the turn stays taken. By ruling 212 (2) new code does not go in with a comment that the approved contract contradicts, so the comment gets the condition; the blob of `WorkerCancellation.kt` and the injected states made from it move. The javadocs of `abort()`, `abortConnections()` and the port's `close()` speak of the read only and can stand. The plan's 3.4 (the row of the full send buffer), R1 and section 11, row 5, have "the run then ends as a cancellation and the turn is free" in the same flat form.
7. **The reason that ruling 215 (1) corrects** stands in the plan's 3.7 ("an SMS that arrives while an `INCOMING` backup uploads cancels that backup").
8. **The plan names rulings "208 to 213"** in its section 8 and in its verdict; start condition C3 and those places name them up to 215.
9. **What nothing shows, and what the device step reads:** the list "only read" of section 8 gets a cancel that falls early in a pass of the loop and the state without a cancel (limit (6)); step 5 of section 10 records how long a pass lasts, for the first message of a run and for a later one (the hand-over to the device check, 2).

**Script**

Run again by a helper agent in a new folder outside every repository, both scripts freshly taken from their records. This record's script differs from the first pass's in one line (the number of edits, 39 became 43); CR-023's is unchanged. In the repository only this record's `check` was run; `git status --short` was the same before and after, and nothing is staged.

| Run | Result |
|-----|--------|
| This record's `check` on the repository | `mode check texts 43 bad 0`, exit 0; 97 lines `ok`, none `BAD`; the output is the record's block, line for line |
| The blobs; the four arguments | All 30 of the table equal those computed; the five "Start, LF" equal the blobs of `05c80659`. The four arguments of "The blobs CR-023's close-out is to be given" are those the script prints: `CNTR-004=0fbc5d5c…`, `CNTR-007=a03cfb2b…`, `DES-005=75b4b925…`, `DES-009=6f81ab6b…`. The bug record: `f7d8f3e9…` before, `7ebfa5dd…` after |
| On copies: CR-023's `closeout` before this record is applied | `bad 0` |
| `apply`; `applied` | `written: 6 documents`, `bad 0`; `bad 0` |
| `check` and `apply` once more | `bad 98`; nothing written |
| CR-023's `closeout` and `close` without the four arguments | `bad 4` each; nothing written |
| CR-023's `closeout` with them | `mode closeout texts 42 close-out 6 bad 0`; the output is the record's block, line for line |
| CR-023's `close` with them; once more | `written: 4 documents`, `bad 0`, and the four "After CR-023's close-out" blobs in both forms; then `bad 16`, nothing written |
| This record's `applied` after that | `bad 24`, as the record says |
| The phrases of the plan's start condition | "a grace of 2 s" and "send buffer is full" unbroken on a line in both contracts; "(10) A stop by the system does not reach", "on which the run has called an operation" and "Current version:** v7" in CNTR-MODERNIZATION-004; "Known gap 8:", "MUST close each transport it has used for a backup", "Current version:** v4" and "- close(): void" in CNTR-MODERNIZATION-007: each once |
| Line endings; front matter | As in the first pass: the three CRLF documents stay CRLF, DES-MODERNIZATION-009 keeps LF in lines 12 to 14, story U-086 has LF in lines 1 to 49 and the bug record in lines 1 to 30. All six, and both records, load as YAML after `apply` and after CR-023's `close` |

**Not verified in the second pass.** As in the first pass: nothing of the app was built or run, nothing on Android, no run of the three reports or of the planner repeated, the planned code read from the plan's text. The second copy, the state without a cancel and Could 15 are reading and reasoning. How WorkManager times a periodic request that carries a content trigger was not read in the library. The planner's next amendment does not exist yet and was not read; nor was a Record of the decision appendix for rulings 213 to 215. The scripts' runs and the texts on the copies are the helper agent's.

---

## Execution

Applied by the orchestrator on 2026-12-25, after three rounds of the author, two review passes (FAIL on one Blocker in words, then PASS), rulings 213 to 215, and the record's approval (draft, in-review, approved through the Artifact Librarian). Applied before the second round of BUG-049's plan gates.

### Changes Made

| File | Change | Layer |
|------|--------|-------|
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` | G-1 to G-14: corrected in place at version 7: the grace of 2 s in Rule 7 and Rule 9, when a second copy can arise, limits (1), (5), (6) and (8), Error Handling, the changelog | Contract |
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-007-mail-transport.md` | H-1 to H-17: corrected in place at version 4: Rule 7 ("Who closes", the known gaps 1, 5, 6 and 8, "A call that a limit ends", "Rule 6 stands", "What was shown"), Error Handling, the changelog | Contract |
| `sdlc/artifacts/design/modernization/DES-MODERNIZATION-005-workmanager-scheduler-design.md`, `DES-MODERNIZATION-009-mail-acl-k9-unpin-design.md` | J-1 to J-7; N-1, N-2 | Design |
| `sdlc/artifacts/build/sprints/sprint-025/U-086-backups-wait-for-one-another.md` | L-1, L-2: a dated correction of CR-023's addition | Story text |
| `sdlc/artifacts/build/sprints/sprint-025/BUG-049-one-hung-network-call-stops-all-later-backups-until-the-process-ends.md` | Y-1: AC-5 names this record | Bug record |
| `sdlc/artifacts/build/change-records/CR-023-a-backup-run-closes-its-mail-connections-before-bug-049.md` | Its close-out table and a dated addition (by the author of this record, reviewed with it) | Change record |

No code and no test is changed by this record.

### Verification Evidence

The script of this record, taken out after its approval and run from a folder outside the repository:

- `check`: `mode check texts 43 bad 0`; `apply`: `written: 6 documents`, `mode apply texts 43 bad 0`; `applied`: `mode applied texts 43 bad 0`.
- CR-023's script, taken out of CR-023 again, mode `closeout` with CR-023's path and the four arguments this record states (`CNTR-004=0e685345…`, `CNTR-007=838ed821…`, `DES-005=75b4b925…`, `DES-009=6f81ab6b…`): `mode closeout texts 42 close-out 6 bad 0`.
- "Code not yet at v7" stands once in CNTR-MODERNIZATION-004 and "Code not yet at v4" once in CNTR-MODERNIZATION-007; both contracts are still `approved`.
- Rulings 213, 214 and 215 are in the decision appendix, Record 98, each named once in the singular.

### Commit Traceability

| Commit | Date | Branch | Scope | Author |
|--------|------|--------|-------|--------|
| the commit that adds this record (its message names CR-024) | 2026-12-25 | `sdlc/modernization-plan` | this record, the six documents, CR-023's addition, the decision appendix (Record 98) | Orchestrator |

**Open after this commit:** the plan's amendment in the points of Scope Concern SC-4 and of the review's second pass (Fix Checklist, 9), before the gates' second round; CR-023's close-out edits, at BUG-049's close.

---

## Closure

- **Root Cause Category:** Target texts of two contracts written before the plan gates had read the planned code against them; the gates then changed the code in three places and refuted one sentence by a run
- **Prevention Recommendation:** Where a contract is corrected before a build, its sentences on behaviour are taken from the planned code as the gates have passed it, or the record is expected to be corrected once more after the gates; a reason taken from a report is read in the code before it goes into a ruling.
- **Closed By:** Orchestrator
- **Date Closed:** 2026-12-25
