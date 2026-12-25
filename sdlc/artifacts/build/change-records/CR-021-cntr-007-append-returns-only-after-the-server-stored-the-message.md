---
status: implemented
severity: medium
artifact_type: change-request
requirements:
  - REQ-MODERNIZATION-020
design_docs:
  - DES-MODERNIZATION-009
related_stories:
  - BUG-051
  - BUG-010
  - BUG-036
  - U-042
tags:
  - change-record
  - modernization
  - cntr-007
  - mail-transport
  - confirmed-append
id: CR-021
title: 'CNTR-MODERNIZATION-007 v3: appendMessages returns the confirmed date, and only after the server has stored every message of the call; the signature in DES-MODERNIZATION-009 that goes with it'
type: DCR
domain: change-records
summary: 'CNTR-MODERNIZATION-007 (mail transport) is corrected and moves to a new version, and DES-MODERNIZATION-009 gets its signature corrected, as bug record BUG-051 needs before its plan gates (its IC-2; the product owner''s decision PO-R of 2026-12-24): the operation appendMessages returns the confirmed date as a long (the contract says void; the code has returned the date since the fix of BUG-010), its throws clause also names RequiresLoginException, and a new rule states what ''returns'' and ''throws'' mean: it returns only after the server has stored every message of the call, which rests on the tagged OK of each APPEND; on any refusal it throws, and the caller must not advance the watermark. The code reaches that rule with BUG-051; until then the contract says how the code differs.'
updated_at: '2026-12-24T21:32:37.642Z'
---

# CR-021: Mail transport contract v3: `appendMessages` returns only after the server has stored the messages

## Metadata

| Field | Value |
|-------|-------|
| **CR Number** | CR-021 |
| **Type** | DCR (Design Correction) |
| **Severity** | Medium |
| **Status** | Draft, reworked after both review passes (2026-12-24; ruling 192); frontmatter `status` is the record of state |
| **Reported By** | Requirements Analyst, on the orchestrator's instruction |
| **Date Reported** | 2026-12-24 |
| **Source** | Sprint work: BUG-051, IC-2; its plan, section 10; the product owner's decision PO-R (decision appendix, Record 84) |

This record takes CNTR-MODERNIZATION-007 from version 2 to version 3. **Version 3 states the target.** The code differs from it in one point, which BUG-051 fixes; until then a note in the contract says so. What the code will not do even then stands in Rule 6 as an accepted limit or a known gap. The record changes no code and no test. It is applied before BUG-051's plan gates.

Line numbers are at `1510c1e6` (`HEAD` when this was written). `Port`, `Adapter` = `MailTransport.java`, `K9MailTransport.java` in `app/src/main/java/com/zegoggles/smssync/mail/transport/`; `Folder` = `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java`; `Worker` = `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt`.

---

## Finding

### Description

| # | What version 2 says | What is wrong or missing |
|---|---------------------|--------------------------|
| 1 | `appendMessages(…): void`, `throws MailException` (`:109-110`) | The code returns a `long` and also throws `RequiresLoginException`, which is not a subtype of `MailException` |
| 2 | Nothing on what a normal return means | The backup treats a return as proof that the messages are stored. The contract never promised it, and a refused upload returns normally (BUG-051) |
| 3 | The producer may change the mechanism "as long as the port signatures and the exception mapping are preserved" (`:338-341`) | A mail library that passes over a refusal would satisfy that sentence |
| 4 | "All cross-boundary failures are communicated as app-owned `MailException` (or a subtype)" (`:360`) | Contradicts the contract's own table (`:221`) and, with row 1 corrected, the operation |
| 5 | "not yet implemented against the v2 surface" (`:319`) | Untrue: the adapter's constructor and `convertMessages` throw only `MailException` (story U-030, done) |

DES-MODERNIZATION-009 `:147` gives the operation a `List<ConversionResult>` and no return value; the code takes one `ConversionResult` and returns the date.

### Source of Truth

- **For the target:** BUG-051 (IC-2, AC-1 to AC-4), PO-R; REQ-MODERNIZATION-020, AC-9 to AC-11, and its term "Backed up: appended to the mail server's SMS folder and confirmed by the server".
- **For today:** the code at `1510c1e6`.

### Evidence: the code at `1510c1e6`

| Fact | Where |
|------|-------|
| `long appendMessages(…) throws MailException, RequiresLoginException`, with the "Confirmed-append contract" in its javadoc | `Port:66-88` |
| A reply with a malformed number throws `NumberFormatException`, which is unchecked. The adapter does not catch it; the worker's broad `catch` ends the run as failed, without a retry | `ImapResponseParser.java:346`; `Folder:980` through `ImapList.java:48`; `Adapter:208-217`; `Worker:160-163` |
| After an `OK` without `APPENDUID` the library searches for the message's id; a failed search throws although the message is stored | `Folder:1225`, `:1269` |
| A call without a message returns -1 | `K9MailTransportTest.java`, `appendMessages_emptyResult_returnsDefaultMaxDate` (`:453-472`) |
| A refusal of `AUTHENTICATE PLAIN` or CRAM-MD5 before the server has asked for the credentials is a plain `MessagingException` | `ImapConnection.java:408`, `:440`, `:752`, beside `Folder` |
| The look-back record's key is made from date, address and text | `preferences/SmsBackupWindow.java:83-94` |
| The types are uploaded in the order SMS, MMS, call log; the first throw ends the loop. The queries for MMS and calls ask for `date >` the watermark | `BulkFetcher.java:25`, `Worker:382-398`; `BackupQueryBuilder.java:133`, `:148` |
| `long` since story U-042 (commit `0bc34094`, 2026-06-05); `RequiresLoginException` in the clause since story U-025 (`b4f31960`) | `git log -S` on `Port` |
| `RequiresLoginException extends Exception` | `service/exception/RequiresLoginException.java:5` |
| The adapter returns `result.getMaxDate()` when the library returns; it translates only what is thrown | `Adapter:197-218` |
| **The library's append loop ends at the first tagged reply and tests no status**; what follows only looks for the new message's id | `Folder:1181-1194`, `:1196-1233` |
| The library's ordinary commands make that test and throw | `ImapResponseParser.java:119-123`, beside `Folder` |
| The date is the highest `X-smssync-date` header of the messages: the provider's own value, so milliseconds for SMS and calls and **seconds for MMS** | `ConversionResult.java:19-34`; `HeaderGenerator.java:67`, `:78`, `:86`; `BackupQueryBuilder.java:128` |
| The one production caller: watermark and look-back record are written after the call returns, from its value; the count follows | `Worker:474-483`, `:398-405` |
| One message in each call; no call without a message | `Worker:382-398` |

---

## Triage

- **Type:** DCR. The contract is behind the code in its signature and silent on the meaning of a return.
- **Root:** Contract. The remaining defect in the code is BUG-051's.
- **Layers affected:** contract (1 file), design (1 file), the work item's frontmatter (1 file).
- **Severity justification:** Medium. The defect itself is rated high in BUG-051; this record states the rule its plan gates check.

---

## Impact Analysis

### Layer Impact Matrix

| # | Layer | Affected? | Files | Edits | Action |
|---|-------|-----------|-------|-------|--------|
| 1 | Decisions and code | Read only | see Source of Truth | — | None |
| 2 | Contracts | Yes | CNTR-MODERNIZATION-007 | 12 | C-1 to C-12 |
| 3 | Designs | Yes | DES-MODERNIZATION-009 | 2 | D-1, D-2 |
| 4 | Work item | Frontmatter only | BUG-051 | 1 | W-1 |
| 5 | Requirements | No | REQ-MODERNIZATION-020 is right as it stands | — | None |
| 6 | Code and tests | **No** | — | — | BUG-051 |

15 edits now, two at BUG-051's close.

### The version step

**Version 3, in place; `status: approved` stays.** By the contract's own policy a changed signature is breaking for the engine, and the contract's text changes from `void` to `long`. **In practice nothing breaks:** the code has had this signature since story U-042, and its only caller uses the returned date. The contract catches up. The `throws` clause gains `RequiresLoginException`, which the code has declared since story U-025. Rule 6 is a new obligation for the producer; BUG-051 makes the adapter meet it.

### Who reads the contract

| Reader | Effect of version 3 |
|--------|---------------------|
| `K9MailTransport` (producer) | Must meet Rule 6; does so with BUG-051 |
| `BackupWorker` (the one caller of `appendMessages`) | None: it moves nothing before the return and nothing after a throw |
| `RestoreWorker` | None: it does not upload. Rule 6 says nothing about `getMessages`, `fetch` or the import |
| `State` | None: no new exception type |
| Test doubles of the port | None: they already return a `long` or throw |
| BUG-051's plan gates | Rule 6 and the note of open code |
| REQ-MODERNIZATION-019 Part B (replacement of the mail library) | A replacement must meet Rule 6 (C-6) |

---

## Proposed Change

### How the edits are written

- Each edit has an id, the document, its line at `1510c1e6` as a help, the old text and the new text. **Apply by the text, not by the line.**
- The last line end of a block, before the closing fence, is not part of the text. Some texts begin or end inside a line.
- An insertion spans its place, so that the old text is gone afterwards. The edits do not overlap, and their order does not matter.
- `id`, `status` and `artifact_type` of every document stay.

| File key | Path |
|----------|------|
| `CNTR-007` | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-007-mail-transport.md` |
| `DES-009` | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-009-mail-acl-k9-unpin-design.md` |
| `BUG-051` | `sdlc/artifacts/build/sprints/sprint-025/BUG-051-a-message-the-mail-server-refuses-is-counted-as-backed-up.md` |

### Against the plan's section 10

| Plan | Here | Difference, and why |
|------|------|---------------------|
| C-1 to C-3 (operation) | C-2 | Taken. The comment block is shorter and points to Rule 6, so that the rule stands once |
| C-4 (table row) | C-3 | Taken |
| C-5, C-6 (example) | C-9 | Taken, with the code's name for the date |
| C-7 (Rule 6) | C-7 | Taken and widened: what counts as stored, when it throws and with what, the unit of the date, the limits and gaps |
| C-8 (version line) | C-4 | Taken; also says why no consumer has to move |
| C-9 (changelog, last note) | C-5, C-11 | Taken; the note of open code is added |
| "a duplicate, never a loss" | not taken | Too strong for a contract: a message refused every time stays without a backup, and the plan's SC-2 names a loss for two MMS of the same date. The plan writes the same words into the port's javadoc (E-4): see "Hand-over" |
| — | C-6, C-8, C-10, C-12 | Added: findings 3 and 4; the example's `catch`, which misses the exception the operation now names; the requirement Rule 6 cites |
| DES-MODERNIZATION-009 `:147` | D-2 | Taken; "confirmed" is explained by a pointer to Rule 6 |
| The work item's frontmatter | W-1 | Taken |

### CNTR-MODERNIZATION-007, edits C-1 to C-12

**C-1. [CNTR-007] `:11-12` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-002
id: CNTR-MODERNIZATION-007
~~~
New:
~~~text
  - CR-002
  - CR-021
id: CNTR-MODERNIZATION-007
~~~

**C-2. [CNTR-007] `:109-113` — The operation**
Old:
~~~text
  - appendMessages(folder: BackupFolderHandle, result: ConversionResult): void
        throws MailException
        // replaces folder.appendMessages(result.getMessages()) (BackupTask.java:280).
        // ConversionResult is Preserved-Core and app-owned; the adapter unwraps the k-9
        // Message list from it INSIDE mail.* — the k-9 List<Message> never crosses the port.
~~~
New:
~~~text
  - appendMessages(folder: BackupFolderHandle, result: ConversionResult): long
        throws MailException, RequiresLoginException
        // replaces folder.appendMessages(result.getMessages()) (BackupTask.java:280).
        // ConversionResult is Preserved-Core and app-owned; the adapter unwraps the k-9
        // Message list from it INSIDE mail.* — the k-9 List<Message> never crosses the port.
        // Returns only after the server has stored every message of the call, and then the
        // highest message date among them. Throws otherwise, also when the server refuses
        // a message (Validation Rule 6; v3, CR-021).
~~~

**C-3. [CNTR-007] `:223` — Translation table, the generic row**
Old:
~~~text
(connect/folder/append/getMessages/fetch failure)
~~~
New:
~~~text
(connect/folder/append/getMessages/fetch failure; an `APPEND` the server refuses is an append failure, Rule 6)
~~~

**C-4. [CNTR-007] `:319` — Versioning, Current version**
Old:
~~~text
- **Current version:** v2 (amended in place by DES-MODERNIZATION-012 / REQ-MODERNIZATION-012; v1 introduced by MU-008 / DES-MODERNIZATION-009). Amended in place — not yet implemented against the v2 surface; `status` remains `approved`. The amendment is below-the-port
~~~
New:
~~~text
- **Current version:** v3 (amended in place by CR-021, 2026-12-24). The signature of `appendMessages` changes in this text from `void` to `long`, and its `throws` clause gains `RequiresLoginException`; the policy below calls a changed signature breaking for the engine. No consumer has to change: the code has had this signature since stories U-025 and U-042 (BUG-010), and its one caller, `BackupWorker`, uses the returned date. New is what a return and a throw mean (Rule 6). `status` remains `approved`.
- **Previous version:** v2 (amended in place by DES-MODERNIZATION-012 / REQ-MODERNIZATION-012; v1 introduced by MU-008 / DES-MODERNIZATION-009), implemented by story U-030. That amendment is below-the-port
~~~

**C-5. [CNTR-007] `:321-323` — The note of open code, and the changelog entry of v3**
Old:
~~~text
### Changelog

- **v2 — 2026-06-04
~~~
New:
~~~text
> **Code not yet at v3 (CR-021), until bug record BUG-051 is done.** v3 states the target. The code differs in one point: when the server refuses a message (a tagged `NO` or `BAD`, also instead of the continuation request), `appendMessages` returns normally, with the date, because the vendored `ImapFolder.appendMessages` does not test the final reply. The caller then counts the message as backed up and passes over it. Affected here: Rule 6, its known gap on a message refused every time included, and the places that point to it. The orchestrator deletes this note when BUG-051 closes.

### Changelog

- **v3 — 2026-12-24 (CR-021; BUG-010, BUG-051; the product owner's decision PO-R, decision appendix Record 84).**
  1. **`appendMessages` returns `long`,** the highest message date of the call, and its `throws` clause also names `RequiresLoginException`. The contract catches up with the code (stories U-025 and U-042).
  2. **Confirmed append (new Rule 6):** what a return and a throw mean, what the caller may do only after a return, and the accepted limits and known gaps. A change of the mail library must preserve it (Backward compatibility).
  3. Consequences in the translation table, in Error Handling (a refused login is not a `MailException`) and in the backup example.
  4. **Frontmatter:** `CR-021` in `change_records`; `REQ-MODERNIZATION-020` in `related_requirements`.
  5. The code reaches Rule 6 with BUG-051; until then the note above says how it differs.
- **v2 — 2026-06-04
~~~

**C-6. [CNTR-007] `:340-341` — Backward compatibility: what a change of the mechanism must preserve**
Old:
~~~text
as long as the port signatures and the
  exception mapping are preserved.
~~~
New:
~~~text
as long as the port signatures, the
  exception mapping and the confirmed append (Rule 6) are preserved.
~~~

**C-7. [CNTR-007] `:356-358` — New Rule 6 after Rule 5**
Old:
~~~text
5. **MIME residual stays behind the adapter** (see Notes — `BinaryTempFileBody`).

## Error Handling
~~~
New:
~~~text
5. **MIME residual stays behind the adapter** (see Notes — `BinaryTempFileBody`).
6. **Confirmed append (v3, CR-021; BUG-010, BUG-051; for SMS REQ-MODERNIZATION-020 AC-9 and
   AC-11).** `appendMessages` returns only after the server has stored **every** message of the
   call. "Stored" rests on the server's final, tagged reply to each message's `APPEND`: only
   `OK` counts.
   - **Return value.** The highest message date among the messages of the call
     (`ConversionResult.getMaxDate()`), in the unit of the phone's own record (SMS and call log:
     milliseconds; MMS: seconds). Never a wall-clock time. A call without a message uploads
     nothing and returns -1; the caller makes none
     (`K9MailTransportTest.appendMessages_emptyResult_returnsDefaultMaxDate`).
   - **Throw.** If the server refuses a message (a tagged `NO` or `BAD`, also one that comes
     instead of the continuation request), if the connection fails, or if the reply cannot be
     read, the operation MUST throw and returns no date. A refused `APPEND` is a `MailException`,
     whatever its text says, and so is an I/O error. A login refused as the connection is opened
     is translated as in the translation table (`RequiresLoginException`; XOAUTH2:
     `XOAuth2FailedException`); a login the server breaks off before it has asked for the
     credentials (`AUTHENTICATE PLAIN` or CRAM-MD5) is a plain `MailException`.
   - **Caller.** Only after a normal return may the caller, for the messages of that call,
     advance the watermark (from the returned date and no other), enter them into the look-back
     record or count them as backed up. After a throw, of whatever type, it MUST NOT. Messages of
     earlier calls that returned stay stored, and the watermark and the look-back record written
     for them stand; the count of a run that throws is not carried into the next attempt.
   - **Accepted limit: the tag is not compared.** The first tagged reply after an `APPEND` is
     taken for its answer, so an `OK` under any tag counts as stored. By reading, this cannot
     arise with a server that keeps to the protocol: an I/O error closes the connection, so no
     late reply is left over on an open one (BUG-051, plan, SC-3).
   - **Accepted limit: a message can be uploaded twice.** A call can throw although the server
     has stored some or all of its messages: the connection fails before the `OK` is read; the
     search for the new message's id fails after the `OK`; a later message of the same call is
     refused. A later backup can then upload them again.
   - **Not promised here:** what the owner is shown about the server's reason.
   - **Known gap: a malformed reply.** A reply that is not valid IMAP (for example a malformed
     number) can surface as an unchecked exception, which the adapter does not translate. No date
     is returned and nothing is recorded or counted, but the backup ends as failed at once
     instead of asking for a retry.
   - **Known gap: a message the server refuses every time.** Each backup tries it again
     (exception: the next gap), and until the cause is removed it holds back what comes after
     it: a refused SMS the SMS after it in the run and all MMS and call-log entries; a refused
     MMS the later MMS and all call-log entries; a refused call-log entry the later ones. The
     product owner has not decided otherwise (BUG-051, plan, SC-1).
   - **Known gap: the same date.** An MMS or call-log entry whose call throws is **not** tried
     again if an entry of its type with the same date was stored just before it: the next query
     asks only for later dates. SMS are safe through the look-back record, unless two are the
     same in date, address and text (BUG-051, plan, SC-2).

## Error Handling
~~~

**C-8. [CNTR-007] `:360-361` — Error Handling: a refused login is not a `MailException`**
Old:
~~~text
All cross-boundary failures are communicated as app-owned `MailException` (or a subtype). The
adapter never lets
~~~
New:
~~~text
All cross-boundary failures are communicated as app-owned `MailException` (or a subtype), or as
`RequiresLoginException`, which is not a subtype of it (translation table; v3, CR-021); the one known
exception is a malformed reply (Rule 6). `checkSettings`, `openFolder`, `getMessages` and `fetch` throw
`RequiresLoginException` too, although their clauses above name only `MailException`. It carries no
cause: what is said of `getCause()` below holds for `MailException`. The adapter never lets
~~~

**C-9. [CNTR-007] `:384-385` — Example, backup write path: the call**
Old:
~~~text
            transport.appendMessages(folder, result);   // adapter unwraps k-9 Message list INSIDE mail.*
            // ... maxSyncedDate bookkeeping unchanged ...
~~~
New:
~~~text
            long confirmedMaxDate =
                transport.appendMessages(folder, result);   // throws unless the server has stored it (Rule 6)
            // ... only now: watermark (from confirmedMaxDate), look-back record, count ...
~~~

**C-10. [CNTR-007] `:390` — The same example: the `catch`**
Old:
~~~text
} catch (MailException e) {                              // app-owned (was MessagingException)
~~~
New:
~~~text
} catch (RequiresLoginException | MailException e) {     // app-owned (was AuthenticationFailedException, MessagingException)
~~~

**C-11. [CNTR-007] `:460-462` — Notes, the one-line note**
Old:
~~~text
  DES-MODERNIZATION-012 / REQ-MODERNIZATION-012 (adapter-construction + converter-boundary clauses;
  `MailTransport` interface unchanged). Status: approved.
~~~
New:
~~~text
  DES-MODERNIZATION-012 / REQ-MODERNIZATION-012 (adapter-construction + converter-boundary clauses;
  `MailTransport` interface unchanged); v3 amended in place per CR-021 (`appendMessages`: return
  value and Rule 6). Status: approved.
~~~

**C-12. [CNTR-007] `:6-7` — Frontmatter, `related_requirements`**
Old:
~~~text
  - REQ-MODERNIZATION-012
related_design_docs:
~~~
New:
~~~text
  - REQ-MODERNIZATION-012
  - REQ-MODERNIZATION-020
related_design_docs:
~~~

### DES-MODERNIZATION-009, edits D-1 and D-2

**D-1. [DES-009] `:15` — Frontmatter, `change_records`**
Old:
~~~text
change_records: []
~~~
New:
~~~text
change_records:
  - CR-021
~~~

**D-2. [DES-009] `:147` — The table of port operations, `appendMessages`**
Old:
~~~text
| `appendMessages(BackupFolderHandle, List<ConversionResult>)` | `folder.appendMessages(...)` (backup write path) | app-owned `ConversionResult` (already Preserved-Core), throws `MailException` |
~~~
New:
~~~text
| `appendMessages(BackupFolderHandle, ConversionResult)` | `folder.appendMessages(...)` (backup write path) | app-owned `ConversionResult` (already Preserved-Core); returns the confirmed highest message date (`long`); throws `MailException`, also when the server refuses a message, or `RequiresLoginException` (CNTR-MODERNIZATION-007 v3, Rule 6; CR-021) |
~~~

### BUG-051, edit W-1

CR-020 changed the frontmatter of stories U-073 and U-086 by script, lists beside `change_records` included (its S-1 to S-5, T-1, T-9), so this edit is here and not a manual step. The three entries are right by this record's reading:

- **REQ-MODERNIZATION-020.** A refused upload breaks **AC-9 by its letter** ("or the append fails, before the server confirms the append": neither watermark nor bookkeeping has changed, and the next backup appends the batch) and **AC-11 by its purpose**: its words are "No sequence of interruptions leaves a message treated as backed up when the server has not confirmed it", and a refusal is no interruption. The requirement covers **SMS only** (SC-3).
- **DES-MODERNIZATION-009** designs the port, **CNTR-MODERNIZATION-007** is its contract.

**W-1. [BUG-051] `:11-13` — Frontmatter: requirement, design, contract**
Old:
~~~text
requirements: []
design_docs: []
integration_contracts: []
~~~
New:
~~~text
requirements:
  - REQ-MODERNIZATION-020
design_docs:
  - DES-MODERNIZATION-009
integration_contracts:
  - CNTR-MODERNIZATION-007
~~~

---

## Close-out edits for the close of BUG-051

Applied by the orchestrator after BUG-051's last code commit (`<end>`). They need no version step.

| Edit | What must be true | What shows it |
|------|-------------------|---------------|
| Z-1, Z-2 | The final reply to `APPEND` is tested, and a reply that is not `OK` throws through the port; the caller moves nothing for that call | BUG-051's AC-1 to AC-4 pass in its end gate. `git grep -nF "ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.OK)" <end> -- k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java` prints one line, between the end of the append loop and the `APPENDUID` comment (at `1510c1e6` it prints none) |
| Z-1, Z-2 | The known gap on a message refused every time is still right | The product owner's answer to BUG-051's scope concern SC-1 is still open, or it is option (i) or (iii); (iii) is (i) with the reason on the screen, and passes over nothing. **If the owner decides that such a message is passed over (option (ii) or (iv)), the close-out stops** and a change record corrects Rule 6 first |
| Z-1, Z-2 | The contract is the one this record left | The script compares its LF blob with "End, LF" and writes nothing if it differs. If `git log` explains the difference, the orchestrator gives the record's path and then the present blob as the last two arguments |

If the test is written in another form, the grep is adapted to it; the criteria decide. If BUG-051 is built otherwise than Rule 6 says, neither edit is applied and the difference goes to a change record.

**Z-1. [CNTR-007] The note of open code**
Old:
~~~text
> **Code not yet at v3 (CR-021), until bug record BUG-051 is done.** v3 states the target. The code differs in one point: when the server refuses a message (a tagged `NO` or `BAD`, also instead of the continuation request), `appendMessages` returns normally, with the date, because the vendored `ImapFolder.appendMessages` does not test the final reply. The caller then counts the message as backed up and passes over it. Affected here: Rule 6, its known gap on a message refused every time included, and the places that point to it. The orchestrator deletes this note when BUG-051 closes.

### Changelog
~~~
New:
~~~text
### Changelog
~~~

**Z-2. [CNTR-007] Changelog of v3, item 5**
Old:
~~~text
  5. The code reaches Rule 6 with BUG-051; until then the note above says how it differs.
~~~
New:
~~~text
  5. BUG-051 brought the code to Rule 6; it is done.
~~~

---

## Order of application

C, D, W, each by number; any order gives the same result, and the script tries both directions. **Before** BUG-051's plan gates; Z-1 and Z-2 **after** its `<end>`, in either order.

---

## Applier's check

### The script

Save it as `cr021.py` in a folder outside every repository and run it from there. It reads edits, paths and blobs from this record. A document keeps its own line endings, mixed ones too; an inserted line gets the ending of its place.

```python
"""CR-021 applier. Usage, from a folder outside every repository:
   python -I -X utf8 cr021.py <root> check|apply|applied|closeout|close [record [blob]]
check:    applies the edits in memory, both ways round, compares the blobs, simulates the close-out.
apply:    the same check; writes the three documents only if nothing is bad.
applied:  reads the documents as they are: old texts gone, new texts once, end blobs.
closeout: at BUG-051's close, applies Z-1 and Z-2 in memory. Writes nothing. The contract must have
          its recorded end blob (LF form), or the one given as the last argument.
close:    the same; writes the contract only if nothing is bad."""
import hashlib, os, re, sys
here = os.path.abspath(os.getcwd())
while True:
    if os.path.exists(os.path.join(here, '.git')): sys.exit('stop: the current directory is inside a repository')
    if os.path.dirname(here) == here: break
    here = os.path.dirname(here)
if len(sys.argv) < 3 or sys.argv[2] not in ('check', 'apply', 'applied', 'closeout', 'close'): sys.exit(__doc__)
root, mode = sys.argv[1], sys.argv[2]
REC = 'sdlc/artifacts/build/change-records/CR-021-cntr-007-append-returns-only-after-the-server-stored-the-message.md'
def raw(p):
    with open(p, 'rb') as f: return f.read().decode('utf8')
def lf(t): return t.replace('\r\n', '\n')
def blob(t): return hashlib.sha1(b'blob %d\0' % len(t.encode('utf8')) + t.encode('utf8')).hexdigest()
def style(t):
    n, c = t.count('\n'), t.count('\r\n')
    return 'lf' if c == 0 else 'crlf' if c == n else 'mixed'
rec = lf(raw(sys.argv[3] if len(sys.argv) > 3 else os.path.join(root, REC)))
paths = dict(re.findall(r'^\| `([A-Z]+-\d+)` \| `(sdlc/[^`]+)` \|', rec, re.M))
# key -> start LF, start working copy, end LF, end working copy, close LF, close working copy
want = {k: re.findall(r'`(\w{40})`', r) for k, r in re.findall(r'^\| `([A-Z]+-\d+)` blobs (\|.*)$', rec, re.M)}
rows = re.findall(r'^\*\*([CDWZ]-\d+)\. \[([A-Z]+-\d+)\][^\n]*\*\*\nOld:\n~~~text\n(.*?)\n~~~\n'
                  r'New:\n~~~text\n(.*?)\n~~~$', rec, re.M | re.S)
edits, close = [r for r in rows if r[0][0] != 'Z'], [r for r in rows if r[0][0] == 'Z']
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
        # Z-1 only deletes: its new text is the end of its old one, so it is there once before, too
        s, b, was = lf(first[k]).count(o), lf(text[k]).count(o), lf(text[k]).count(n)
        good = s == b == 1 and was == (i == 'Z-1')
        if b == 1: text[k] = do(text[k], o, n)
        a = lf(text[k]).count(o), lf(text[k]).count(n)
        good = good and a == (0, 1)
        if show or not good:
            test(good, i, k, 'old at start %d, old before %d, new before %d; old after %d, new after %d' % ((s, b, was) + a))
    return text
def compare(text, at, name):
    for k, w in want.items():
        test(blob(lf(text[k])) == w[at], k, name, 'blob, LF form', blob(lf(text[k])))
        if style(text[k]) == kinds[k]: test(blob(text[k]) == w[at + 1], k, name, 'blob, working copy', blob(text[k]))
        else: print('    ', k, name, 'working copy has other line endings than recorded; not compared')
def closing(text):
    out = run(text, close, True)
    test('Code not yet at v3' not in out['CNTR-007'], 'after the close-out: no note of open code')
    return out
start = {k: raw(os.path.join(root, p)) for k, p in paths.items()}
kinds = {'CNTR-007': 'crlf', 'DES-009': 'mixed'}
test(len(edits) == 15 and len(close) == 2 and len(want) == 2 and all(len(w) == 6 for w in want.values()), 'edits, close-out edits and blobs read from the record')
if mode in ('closeout', 'close'):
    now, base = blob(lf(start['CNTR-007'])), sys.argv[4] if len(sys.argv) > 4 else want['CNTR-007'][2]
    test(now == base, 'CNTR-007 is as expected before the close-out; blob, LF form', now)
    out = closing(start)
    if mode == 'close' and not bad:
        with open(os.path.join(root, paths['CNTR-007']), 'wb') as f: f.write(out['CNTR-007'].encode('utf8'))
        print('written: 1 document')
elif mode == 'applied':
    for i, k, o, n in edits: test((lf(start[k]).count(o), lf(start[k]).count(n)) == (0, 1), i, k, 'old text gone, new text once')
    compare(start, 2, 'end')
else:
    compare(start, 0, 'start')
    end = run(start, edits, True)
    test(run(start, edits[::-1], False) == end, 'reverse order gives the same texts')
    compare(end, 2, 'end')
    compare(closing(end), 4, 'close')
    if mode == 'apply' and not bad:
        for k, p in paths.items():
            with open(os.path.join(root, p), 'wb') as f: f.write(end[k].encode('utf8'))
        print('written: 3 documents')
print('mode', mode, 'texts', len(edits), 'close-out', len(close), 'bad', bad)
sys.exit(1 if bad else 0)
```

- **Before applying:** `python -I -X utf8 cr021.py <repository> check` ends in `bad 0`, exit code 0.
- **Applying:** `… apply` ends in `written: 3 documents` and `bad 0`; then `… applied` ends in `bad 0`. A further `check` reports `BAD`, as it must.
- **At BUG-051's close:** `… closeout`, then `… close`. Both refuse a contract that has changed since `apply`, unless its blob is given.

### The blobs

| Document | Start, LF | Start, working copy | End, LF | End, working copy | After close-out, LF | After close-out, working copy |
|----------|-----------|---------------------|---------|-------------------|---------------------|-------------------------------|
| `CNTR-007` blobs | `bde5c3117e0026a5da6dc53d0d0553e7569e3220` | `e9ce3448f020b0b6d44e2a7c524334a3e24cd769` | `be5fc5dc7218de4476edbc26a23cd3d8fdba2ae9` | `45054f23abe787cce413587e576bb7ddb5510e31` | `75d92c8898107aa1d53bf1e475b7bef611c68bef` | `3838e8169f62198258930fbc3b55b1fc88c8b7cf` |
| `DES-009` blobs | `40411a9cd083691e8bba2ca24c1db517f7f36071` | `18fcef519784fb633ce0cba85437973d77fd7ab7` | `1c55b84bcbd195c175027080f35618adba4966bc` | `1e4437fa968a4aa3eb73b46cd25d708edfaeeb0f` | `1c55b84bcbd195c175027080f35618adba4966bc` | `1e4437fa968a4aa3eb73b46cd25d708edfaeeb0f` |

**How they were computed:** the three documents were copied from the working copy to a scratch folder outside the repository and the script was run on the copies (`apply`, then `close`). "Working copy" is `git hash-object --no-filters` of the copy; "LF" is the same command on a second copy with every CRLF turned into LF. The start values, LF, equal the blobs of `HEAD`. The contract has CRLF throughout; the design has LF in its lines 12 to 14 and CRLF elsewhere, in this working copy only. The script compares the working-copy form only when the line endings are of that kind.

**BUG-051's file is not compared by blob:** it has uncommitted changes that belong to the orchestrator. Its old text must be there once, which the script tests. As it is today (LF: `fc80e53f74ea23cc1040c62104528a463bb9bc0d`), W-1 gives `8ef4bd2ffa7b540139882e0d3d74c88579278620`.

If a hook of the framework changes `updated_at` when a document is written, `applied` reports a wrong blob; `git diff` must then show that line as the only surplus.

### The output

Run on 2026-12-24, after the rework, on the scratch copies, with the script taken out of this record.

```text
$ cr021.py <copies> check
ok  edits, close-out edits and blobs read from the record
ok  CNTR-007 start blob, LF form bde5c3117e0026a5da6dc53d0d0553e7569e3220
ok  CNTR-007 start blob, working copy e9ce3448f020b0b6d44e2a7c524334a3e24cd769
ok  DES-009 start blob, LF form 40411a9cd083691e8bba2ca24c1db517f7f36071
ok  DES-009 start blob, working copy 18fcef519784fb633ce0cba85437973d77fd7ab7
ok  C-1 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-2 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-3 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-4 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-5 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-6 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-7 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-8 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-9 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-10 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-11 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-12 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  D-1 DES-009 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  D-2 DES-009 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  W-1 BUG-051 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  reverse order gives the same texts
ok  CNTR-007 end blob, LF form be5fc5dc7218de4476edbc26a23cd3d8fdba2ae9
ok  CNTR-007 end blob, working copy 45054f23abe787cce413587e576bb7ddb5510e31
ok  DES-009 end blob, LF form 1c55b84bcbd195c175027080f35618adba4966bc
ok  DES-009 end blob, working copy 1e4437fa968a4aa3eb73b46cd25d708edfaeeb0f
ok  Z-1 CNTR-007 old at start 1, old before 1, new before 1; old after 0, new after 1
ok  Z-2 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  after the close-out: no note of open code
ok  CNTR-007 close blob, LF form 75d92c8898107aa1d53bf1e475b7bef611c68bef
ok  CNTR-007 close blob, working copy 3838e8169f62198258930fbc3b55b1fc88c8b7cf
ok  DES-009 close blob, LF form 1c55b84bcbd195c175027080f35618adba4966bc
ok  DES-009 close blob, working copy 1e4437fa968a4aa3eb73b46cd25d708edfaeeb0f
mode check texts 15 close-out 2 bad 0

$ cr021.py <copies> apply
written: 3 documents
mode apply texts 15 close-out 2 bad 0

$ cr021.py <copies> applied
mode applied texts 15 close-out 2 bad 0

$ cr021.py <copies> check        (again, on the changed copies)
mode check texts 15 close-out 2 bad 34

$ cr021.py <copies> closeout
mode closeout texts 15 close-out 2 bad 0

$ cr021.py <copies> close
written: 1 document
mode close texts 15 close-out 2 bad 0
```

---

## A reading of the contract as amended

Version 2 was read in full; the amended text was then read as a whole on the scratch copy.

| Clause | Against Rule 6 |
|--------|----------------|
| `closeFolders` "swallows per-folder close errors" (`:129-131`, `:365-367`) | Stands. It runs after the upload and confirms nothing; the exception of a refused upload passes through the `finally` |
| Rule 3, the table and the backstop | Stand for the library's own exceptions. An unchecked exception of the Java runtime is none of them; Rule 6 and C-8 name that gap. A refusal is a k-9 throwable of the generic kind; no new type. **They could not catch this defect:** they speak of what is thrown, and here nothing was |
| `getMessages`, `fetch`, restore example | Stand. Rule 6 is limited to `appendMessages`; the contract does not say what a normal return of `fetch` means (SC-4) |
| Clauses C-1 and C-2 (v2) and "every port method signature … is byte-unchanged" (`:236-237`, `:315-316`) | Stand: they say what version 2 did |
| Changelog of v2, "interface is byte-unchanged" | Stands, history |
| Breaking change policy | Stands; C-4 applies it. Its paragraph on compatibility needed C-6 |
| Error Handling, first sentence | Needed C-8 |
| Error Handling, "preserved as `getCause()`" | Untrue for `RequiresLoginException`, which C-8 brings into the paragraph; C-8 says so |
| Backup example | Needed C-9 and C-10 |

The amended text was read again after the rework. I found no sentence that contradicts Rule 6. Limits and gaps are kept apart as the contracts do it: a limit is accepted, a gap is open.

---

## Cascade Analysis

**Root Layer:** Contract. **Root Defect:** the signature was not followed up when BUG-010 was fixed, and the meaning of a return was never written down. **Cascade Direction:** contract and design (this record), then the code (BUG-051), then Z-1 and Z-2.

### Searches

At `1510c1e6`, ignoring case, over all of `sdlc/artifacts/design` and `sdlc/artifacts/requirements`: `appendMessages`; `confirmed append`, `confirmed-append`; `watermark only advances`; `watermark`; `append`; `CNTR-MODERNIZATION-007`. In the contract also `void`, `confirm`, `version`, `v2`.

| Place | What it says | Disposition |
|-------|--------------|-------------|
| CNTR-007 `:109`, `:223`, `:384` | The operation, the row, the example | Changed (C-2, C-3, C-9) |
| CNTR-007 `:47`, `:88`, `:214` | The operation's name in the diagram, the call sites and the list of operations | Right as they stand |
| CNTR-007, `void` at `:97`, `:123`, `:129` | `checkSettings`, `fetch`, `closeFolders` | Right: the code returns nothing there |
| DES-009 `:147` | The signature | Changed (D-2) |
| DES-009 `:68-69`, `:182`, `:251`, `:286`, `:395`, `:507` | "append" in lists; append failures become `MailException` | Right as they stand |
| REQ-020 `:54`, `:212`; AC-9 to AC-11; the term "Backed up" | "confirmed append", "the confirmed-append rule of BUG-010" | Right: the target. The code meets it for refusals with BUG-051 |
| REQ-020 `:406` | No change to the port contract "unless a change record says so first" | Met by this record |
| DES-014 `:1343` | "After every confirmed IMAP append, the watermark is set …" | Right: Rule 6 now says what confirmed means |
| DES-014 `:1483`, `:1506`; its other hits on append and watermark | A log line, device runs, the selection rule | Right as they stand |
| DES-014 `:1842` | Names the contract, "approved", without a version | Right |
| DES-012 `:109`, `:350-355`, `:632`, `:811-840`; REQ-012 (requirement 8) | The interface must not be changed | Right: a limit on that requirement's own work, met by version 2 |
| REQ-019 `:60`, `:74`, `:97`, `:109`; REQ-017 `:131` | `APPEND` among the operations; "a completed append" | Right as they stand. Part B must meet Rule 6 (C-6) |
| CNTR-001 `:75`; DES-002 `:182` | "append" in a list | Right |
| DES-005 `:384`, `:387` | Tests: a backup goes on above the watermark; a run with auto backup off leaves it unchanged | Right: stands beside Rule 6, no edit |
| DES-005 `:521`; CNTR-004 `:355` | After stops by the system "nothing confirmed is lost", the next trigger continues above the watermark | Right: stands beside Rule 6, no edit |
| CNTR-005, CNTR-006; the rest of CNTR-004 | Nothing on what an upload confirms | Right |
| "watermark only advances …" | No hit in designs and requirements; it stands in `Port`'s javadoc | BUG-051, AC-6 |

**Open change records on this contract:** CR-005 and CR-006 (`approved`, not applied; for REQ-MODERNIZATION-019 Part B) change other lines. The current texts they quote were compared with C-1 to C-12: none is touched. They call their result version 3; ruling 192 makes it the next free one (SC-1).

### Affected In-Progress Work

| Story | Sprint | Phase | Action |
|-------|--------|-------|--------|
| BUG-051 | 025 | Planned; plan gates to come | The gates read version 3. The plan's `contracts_verified` names no version |

---

## Plan

- **Execution Window:** Inline, after approval, before BUG-051's plan gates
- **Assigned To:** Orchestrator
- **Sprint:** 025

### Fix Checklist

1. [x] Independent review, first pass; rulings on the scope concerns (ruling 192). [x] Second pass (PASS), its five points taken. [ ] Approval of this record
2. [ ] The contract and the design have no uncommitted change
3. [ ] Script, mode `check`: `bad 0`
4. [ ] Script, mode `apply`: `written: 3 documents`, `bad 0`; mode `applied`: `bad 0`
5. [ ] `git hash-object` of the contract and the design gives the "End, LF" blobs; the frontmatter of all three files loads as YAML
6. [ ] "Code not yet at v3" stands in the contract once; `): void` stands there three times
7. [ ] CR-005 and CR-006 each carry this note, added by the orchestrator: "CR-021 has taken version 3 of CNTR-MODERNIZATION-007. Read every 'v3' of this record, in inserted text too, as the next free version (4 today). Apply by the quoted text; the line numbers have moved."
8. [ ] "Execution" filled in; this record set to implemented; commit
9. [ ] **Stays open: Z-1 and Z-2,** by the orchestrator, when BUG-051 closes. At the same time the orchestrator raises the bug record on entries of the same date (Rule 6, last known gap)

If a text is changed in the review, the end blobs change too: `check` then reports `BAD` and prints the new ones.

---

## Scope Concerns

The first draft raised five. The orchestrator ruled on them on 2026-12-24 (**ruling 192**). **None is open.**

| # | Question | Ruling | Place |
|---|----------|--------|-------|
| SC-1 | CR-005 and CR-006 (approved, not applied) call their coming revision "v3", CR-006 also in texts it will insert | This record takes version 3. Neither record is superseded; both get a note that "v3" means the next free version | Fix Checklist, step 7 |
| SC-2 | An `OK` under another command's tag counts as this message's `OK`, also after BUG-051 | Accepted, and stated in the contract for good | C-7, first accepted limit |
| SC-3 | No requirement says for MMS and calls that only a confirmed upload counts | Accepted as it is; Rule 6 covers all three types | C-7 |
| SC-4 | The vendored `fetch` (`Folder:734`) does not test its final reply either, and the contract is silent on it | Accepted: it belongs to BUG-036, with its own contract text | — |
| SC-5 | The port's javadoc gives a wrong unit | Handed to BUG-051's plan gates as a must | Hand-over |

**Hand-over to BUG-051's plan gates (a must; the orchestrator's).** BUG-051's AC-6 asks that the javadoc of the returned date is true. Two texts are not:

1. `Port:81` says "epoch ms". For MMS the date is in seconds. The line joins the plan's edit E-4, with the units of Rule 6.
2. The plan's edit E-4 writes "(a duplicate, never a loss)" into the port's javadoc. The words "never a loss" go: Rule 6 names two cases in which a message stays without a backup.

The plan's end blob of `MailTransport.java` and its tool change with that.

**Untrue or missing in the contract, found and not corrected (for a later record):**

- The port's operation `importMessageBody` (`Port:130-151`) is not listed, nor that it reports a failure as a value instead of throwing.
- `BackupTask`, `RestoreTask`, `ServiceBase` and `BackupImapStore` are named as consumers, producer and evidence throughout; they are deleted. The consumers are `BackupWorker` and `RestoreWorker`.
- The clauses of `checkSettings`, `openFolder`, `getMessages` and `fetch` name only `MailException`. C-8 says so in the text; the clauses stay.
- `MailException` is said to use `R.string.err_communication_error` (`:182`); the code uses `status_unknown_error`.
- Frontmatter: `related_design_docs` lacks DES-MODERNIZATION-009, `title`, `producer` and `consumers` are empty.

---

## Not verified

- **Nothing of the app was run:** no Gradle, test, device or network. The code was read at `1510c1e6`. That the library returns normally on a refusal is by reading here; BUG-051's plan reports a probe that showed it.
- **Rule 6 is a target for refusals.** BUG-051's tests prove it.
- **A malformed reply:** that `NumberFormatException` reaches the worker is by reading. Whether other unchecked exceptions can arise in the parser was not traced; Rule 6 names the number as an example.
- **The unit of the MMS date** is read from the code, not observed.
- **What a real mail server answers,** and the IMAP facts beyond the code (what a tagged reply means): general knowledge.
- **The other line references** of the two documents into code were not checked.
- **Whether a framework hook** changes `updated_at` or the work item's frontmatter when the files are written.

---

## Artifacts Consulted

| Artifact | Read |
|----------|------|
| CNTR-MODERNIZATION-007; DES-MODERNIZATION-009; BUG-051 | Full |
| Plan of BUG-051 | Sections 1 to 3, 6, 10 to 14; the edits in its tool |
| REQ-MODERNIZATION-020 | Description, context, AC-1 to AC-12, constraints; search hits |
| CR-020 | Form, edits (part), script, close-out, cascade, scope concerns |
| CR-005, CR-006 | Proposed changes, timing |
| CR-002 | Head |
| Decision appendix | Record 84 (PO-R) |
| BUG-036; DES-MODERNIZATION-012, -014; REQ-MODERNIZATION-012, -019; the other contracts and designs | Search hits |
| Code | `MailTransport.java`, `MailException.java`, `ConversionResult.java` (full); `K9MailTransport.java` (port methods); `ImapFolder.java` (append, `fetch`, search by id); `ImapResponseParser.java`, `ImapConnection.java` (reading replies); `BackupWorker.kt` (loop, append, login retry, broad `catch`); `BulkFetcher.java`, `BackupQueryBuilder.java`, `ImapList.java`, `K9MailTransportTest.java` (the places named); `DataTypePreferences.java`, `HeaderGenerator.java` (dates); search hits elsewhere |

---

## Review (2026-12-24)

**Verdict: PASS.** No Blocker, eight Shoulds, eight Coulds, five Observations. The author takes each Should or declines it with a reason. Texts taken change the end blobs, so the script's `check` and the blob table have to be redone, and the changed texts read once more, before the record is approved.

The direction is right: the signature, the throws clause, the translation row and the rule that a refusal throws agree with the code, or with the code after BUG-051's planned fix. The Shoulds are places where the contract would still say more than the code does after the close-out, or less than a caller needs.

Line numbers "at" are lines of this record, unless a file is named.

### Shoulds

| # | Edit, at | Finding | Proposed |
|---|----------|---------|----------|
| 1 | C-7 `:257-258`; C-5 `:220`; Z-1; SC-2 | **After the close-out Rule 6 would be stricter than the code, and nothing would say so.** The rule asks for the reply to each message's own `APPEND`. The loop ends at any tag (`ImapFolder.java:1194`) and the planned test reads the status word, not the tag, so an `OK` under another tag still counts as stored. By reading it cannot arise with a sound server: every I/O error closes the connection, and any exception ends the run's use of the transport. The note's "differs in one point" is not true today for the same reason | One more bullet in Rule 6, which stays after the close-out: "**Accepted limit: the tag is not compared.** The first tagged reply after an `APPEND` is taken for its answer. A sound server sends no other there, and an I/O error closes the connection, so none is left over (BUG-051, plan, SC-3)." With it, the note is right about its one point |
| 2 | C-7 `:262-265`; "Not verified" `:692` | **"If the reply cannot be read … `MailException` or a subtype" is not so for every reply.** A malformed number throws the unchecked `NumberFormatException` (`ImapResponseParser.java:346`; `ImapFolder.java:980` through `ImapList.java:48`). `appendMessages` in the adapter catches only `MessagingException` types, so it passes the port as it is. The date is not returned and nothing is counted, but the worker ends in failure at once (`BackupWorker.kt:160-163`) instead of a retry. BUG-051 does not change that | After "(translation table)": "A reply that is not valid IMAP can also surface as an unchecked exception; no date is returned then either." The open point in "Not verified" is answered by this |
| 3 | C-7 `:266-268` | **The caller's duty covers only the time after a throw.** A caller that writes the watermark before the call and then meets the throw does not break the text, yet that is the order BUG-010 was about, and the fault of the plan's injection M-5. The plan's own Rule 6 had "only after a normal return". Nor does the rule say which date to use; the port's javadoc does (`MailTransport.java:74-75`) | "**Caller.** Only after a normal return may the caller, for the messages of that call, advance the watermark (from the returned date and no other), enter them into the look-back record or count them as backed up. After a throw it MUST NOT." |
| 4 | C-7 `:273-275` | **"What comes after it" is not exact enough.** A reader takes it for later messages of the same type. The types are uploaded in the order SMS, MMS, call log, and the first throw ends the run (`BulkFetcher.java:25`, `BackupWorker.kt:382-398`) | "A refused SMS holds back the SMS that come after it in the run and all MMS and call-log entries; a refused MMS the later MMS and all call-log entries; a refused call-log entry the later ones." |
| 5 | C-7 `:271`, `:273`; Against the plan's section 10 `:149` | **"Each backup tries it again" and "The next backup uploads them again" are untrue in one case, which the record knows and the contract does not say.** Two MMS, or two call-log entries, of the same date, the first stored and the second refused: the watermark stands at that date and the query asks for `date >` it (`BackupQueryBuilder.java:133`, `:148`), so the second is never taken. SMS are safe through the look-back record | Add to the known gap: "Exception: an MMS or call-log entry with the same date as one stored before it is not tried again, because the next query asks only for later dates (BUG-051, plan, SC-2)." |
| 6 | SC-1 `:671`; Fix Checklist | **The note is not a step, so it can be forgotten, and an applier of CR-005 or CR-006 does not read this record.** Both are approved. CR-005 says "one CNTR-MODERNIZATION-007 v3 revision together with CR-006" and "the current version is v2, contract line 319". CR-006 puts "v3" into the contract itself ("removed in v3", the section title and its reference, the changelog entry). Applied as written they give a second v3 | A checklist item before "implemented", with this text for both records: "CR-021 has taken version 3 of CNTR-MODERNIZATION-007. Read every 'v3' of this record, in inserted text too, as the next free version (4 today). Apply by the quoted text; the line numbers have moved." The records are not superseded; only their number and line references are |
| 7 | C-8 `:288-291` | **The edit makes the paragraph contradict itself.** It brings in `RequiresLoginException`, and the paragraph goes on "The original k-9 throwable is preserved as `getCause()`". The adapter throws `new RequiresLoginException()` and the class takes no cause (`K9MailTransport.java:211`). The record lists this as older and uncorrected (`:683`), but version 2's paragraph named only `MailException` | In C-8, before "The adapter never lets": "It carries no cause; what is said of `getCause()` below holds for `MailException`." |
| 8 | SC-5 `:675` | **The javadoc is not a choice for the plan gates but a condition.** BUG-051's AC-6 asks that the javadoc of the returned date is true or corrected; "epoch ms" (`MailTransport.java:81`) is untrue for MMS, and Rule 6 will say seconds. **A second point is not in the record:** the plan's edit E-4 writes "(a duplicate, never a loss)" into the same javadoc, which this record rejects as too strong (`:149`) | Hand both to the plan gates as a must: line 81 joins E-4 with Rule 6's units, and "never a loss" goes. The plan's end blob of `MailTransport.java` and its tool change with it |

### Coulds

| # | Edit, at | Finding | Proposed |
|---|----------|---------|----------|
| 9 | C-7 `:264-265`; C-3 | A refusal whose text names a login (`NO [AUTHENTICATIONFAILED]`) becomes a plain `MailException`, not `RequiresLoginException` (BUG-051, plan, section 2, point 1). "When the login is refused" can be read otherwise, and the results differ: retry against failure | "… when the login is refused as the connection is opened. A refused `APPEND` is a `MailException`, whatever its text says" |
| 10 | C-7 `:269-271` | The bracket names two causes of a double upload; there is a third. Without `APPENDUID` the library searches for the message's id after the `OK`, and a refused or broken search throws although the message is stored (`ImapFolder.java:1225`, `:1269`) | Add "the search for the new message's id fails after the `OK`" |
| 11 | C-7 `:259-261` | A call without a message returns -1 and uploads nothing, and a test fixes that (`K9MailTransportTest.java:453-472`). The rule speaks of a highest date that does not exist then | "A call without a message returns -1; the caller makes none" |
| 12 | C-7 `:267-268` | "Stay stored and counted": the watermark and the look-back entries stay, but the count of a run that throws is lost, and the next attempt counts only its own | "Messages of earlier calls that returned stay stored, and what was recorded for them stands" |
| 13 | C-1; C-4 `:207` | The frontmatter's `related_requirements` lacks REQ-MODERNIZATION-020, which Rule 6 cites; version 2 added its requirement there. C-4 names only the change from `void` to `long`; the throws clause changes too | Add the requirement in an edit of its own; in C-4 "and its `throws` clause gains `RequiresLoginException`" |
| 14 | W-1 `:357` | AC-11 is reported too widely. It says "No sequence of **interruptions** leaves a message treated as backed up when the server has not confirmed it". A refusal breaks AC-9 by its letter ("or the append fails") and AC-11 by its purpose. The three entries of W-1 are right | Quote AC-11 and say so |
| 15 | Close-out `:383-387`; C-7 `:274-275` | `closeout` and `close` compare no blob: a contract with an unrelated extra line passes as `bad 0`. And "The product owner has not decided otherwise" stays in the contract after the close-out, with no condition that it is still so | Two conditions: the contract's LF blob before `close` is the table's "End, LF", or `git log` explains the difference; the owner's answer to the plan's SC-1 is still open or is option (i) |
| 16 | Cascade `:616-632` | Missing hits: DES-MODERNIZATION-005 `:384`, `:387`, `:521` (watermark), and CNTR-MODERNIZATION-004 `:355` "nothing confirmed is lost", against "Nothing on what an upload confirms" in the record's row. All stand beside Rule 6 | Add them as "Right as they stand" |

### Observations

- **D-2** is exact and sufficient; no other sentence of DES-MODERNIZATION-009 speaks of the upload's result. Until BUG-051 closes it states a target without saying so; its pointer to Rule 6 is enough. Its line 395 calls the contract by an id that does not exist (older).
- **C-5:** "returns normally" holds unless the id search that follows the refusal fails as well; then the call throws today. No change needed.
- **C-10** also makes CR-006's Change 3 true, which relies on an "existing catch" of `RequiresLoginException` that the example did not have.
- **SC-3:** Rule 6 has a source for MMS and calls in BUG-051, whose criteria are not limited to SMS. The missing requirement is a gap in traceability and does not hold up this record.
- **Script:** it writes every path in the file-key table, today the three documents; there is no fixed list. `applied` does not notice a surplus line in BUG-051's file, as the record says. W-1 is safe beside the uncommitted changes, because it replaces its own three lines and keeps the rest; the commit then carries those changes too.

### Read and found right

| Text | Against |
|------|---------|
| C-2, C-9, C-10 | `MailTransport.java:87-88`, `K9MailTransport.java:197-218`; the two exception types are unrelated, so the multi-catch is legal |
| C-3 | `NegativeImapResponseException extends MessagingException`, so the adapter's last branch gives `MailException` |
| C-8, first two sentences | `RequiresLoginException extends Exception`; the clauses of the four operations in the port |
| The date's unit in Rule 6 | `HeaderGenerator.java:67`, `:78`, `:86`; `ConversionResult.java:19-45`; `DataTypePreferences.java:67-74`; `BackupQueryBuilder.java:127` |
| A message can be uploaded twice | The app looks for no message id before an upload; whether the server drops the copy is not known (REQ-MODERNIZATION-020, fact 13) |
| C-4, the version step | The policy calls a changed signature breaking; the record says so, and that nobody has to move. U-030 is done |
| Z-1 and Z-2, the `git grep` | Its text is in the first line of the plan's fix, and it has no hit at `1510c1e6` |
| The rest of the contract | Diagram, call sites, translation table, Rules 1 to 5: nothing contradicts Rule 6 |

### Script

Taken out of this record and run in a new folder outside the repository, by a helper agent on the reviewer's instruction, because the reviewer had no shell. The reviewer read the script and its results. In the repository only `check` was run.

| Run | Result |
|-----|--------|
| `check`, on the repository and on copies | `mode check texts 14 close-out 2 bad 0`, exit 0 |
| Started from inside the repository | Stops at once, exit 1 |
| On copies: `apply`, `applied`, `closeout`, `close` | Each `bad 0`, exit 0 |
| `check` after `apply`; a second `apply` | `bad 32`, exit 1; nothing written |
| `closeout` on a fresh copy | `bad 2`, exit 1 |

All blobs of the table, start, end and after the close-out, in both forms, and the two of BUG-051's file are the same as computed with `git hash-object`. The three front matters load as YAML; inserted lines have the endings of their place. Read by hand, found once each: the old texts of C-2, C-7 and C-10.

### Not verified in the review

Nothing of the app was built or run. That a malformed number reaches the worker unchecked, and that no late reply can wait on an open connection, is by reading. What a real server sends was not checked. Of CR-005 and CR-006 the proposed changes, timing and plan were read. The plan's probe was not repeated.

### Second pass

**Verdict: PASS. Ready to approve and apply.** No Blocker, no Should; five new Coulds. **All sixteen findings are closed**, by the changed texts and not by the summary. Finding 6 is closed as a step (Fix Checklist, 7) that the orchestrator still has to do, and finding 8 as a hand-over that BUG-051's plan gates still have to check.

Lines "at" are lines of this record after the rework.

| # | Severity | Edit, at | Point | Proposed |
|---|----------|----------|-------|----------|
| 1 | Could | C-7 `:271-273` | "A login refused as the connection is opened" does not always give `RequiresLoginException`. If the server answers `AUTHENTICATE PLAIN` or CRAM-MD5 with a refusal before it has asked for the credentials, the library throws a plain `MessagingException` (`ImapConnection.java:408`, `:440`, `:752`), so it is a `MailException` and a retry (BUG-051, plan, section 6). Older than this record | Add: "a login the server breaks off before it has asked for the credentials is a plain `MailException`" |
| 2 | Could | C-7 `:299` | "SMS are safe through the look-back record" has one exception. The record's key is made from date, address and text (`SmsBackupWindow.java:83-94`), so two SMS alike in all three share one entry. If the first is stored and the second refused, the second counts as recorded | "SMS are safe through the look-back record, unless two are the same in date, address and text" |
| 3 | Could | C-7 `:295-296`, `:300`; Z-1, Z-2 | Two statements in the contract are about the moment and no close-out edit renews them: "The product owner has not decided otherwise", and "a bug record of its own is raised when BUG-051 closes". The second is out of date on the day of the close | Drop the second from the contract; Fix Checklist, 9, has it already. The first is covered by the close-out's second condition |
| 4 | Could | Close-out `:425` | The condition names option (i) and the passing over of a message. It leaves out option (iii), which the plan recommends as the later step: as (i), and the screen gives the reason. The gap stays right under it | "… is still open, or it is option (i) or (iii)" |
| 5 | Could | Close-out `:426` | "Gives the present blob as the script's last argument" fails if the blob is the only extra argument: the script then takes it for the record's path and stops with an error. Nothing is written | "… gives the record's path and then the present blob as the last two arguments" |

Points 4 and 5 change no blob. Points 1 to 3 change the contract's end blobs: if they are taken, the table and `check` are redone, and a third review is not needed for these words.

**Rule 6, the new sentences against the code**

| Sentence | Result |
|----------|--------|
| A call without a message returns -1; the caller makes none | True: `ConversionResult.java:13`; the loop over the messages does not run; the worker's guard at `BackupWorker.kt:389`. The named test shows the value, with a mocked folder |
| A refused `APPEND` is a `MailException`, whatever its text says; so is an I/O error | True after BUG-051's fix. The library's IMAP code creates its login exceptions only while it logs in (`ImapConnection.java:400`, `:424`, `:453`, `:474`). An I/O error becomes a `MessagingException` (`ImapFolder.java:1377-1387`, `:1279-1281`) |
| Only after a normal return; the count is not carried into the next attempt | True: `BackupWorker.kt:474-483`, `:405`; the count is a local variable of each pass (`:377`) |
| The tag is not compared, and why it cannot matter with a sound server | True by reading: `ImapFolder.java:1194`; every I/O error while sending or reading closes the connection (`ImapConnection.java:672-675`, `:701-704`, `:731-734`) |
| The three causes of a double upload; "can then" | True. "Can" is right, because the same-date gap applies here too |
| A malformed reply | True: `BackupWorker.kt:160-163` |
| What a refused message holds back, by type | True: `BulkFetcher.java:25`, `BackupWorker.kt:382-398` |
| The same date | True for MMS and calls: `BackupQueryBuilder.java:133`, `:148`. For SMS see point 2 |

**The rest of the contract.** The versioning, the validation rules, the error handling and the backup example were read in the contract as it stands after `close`. Nothing there contradicts Rule 6, and C-8 no longer contradicts itself. Rule 3 speaks of the library's own exceptions and so stands beside the malformed reply.

**Script.** Taken out of this record again and run in a new folder outside the repository, by a helper agent as in the first pass. In the repository only `check` was run; its documents are unchanged.

| Run | Result |
|-----|--------|
| `check`, on the repository and on copies | `mode check texts 15 close-out 2 bad 0`, exit 0 |
| Started from inside the repository | Stops at once, exit 1 |
| On copies: `apply`, `applied`, `closeout`, `close` | Each `bad 0`, exit 0 |
| `check` after `apply`; a second `apply` | `bad 34`, exit 1; nothing written |
| `closeout` and `close` before `apply` | `bad 3`, exit 1; nothing written |
| The same on a contract with one line more, and with one word changed | `bad 1`, exit 1; nothing written |
| A second `close` | `bad 3`, exit 1; nothing written |

Every blob of the table and both of BUG-051's file match, computed with `git hash-object`. The front matters load as YAML; `related_requirements` holds both requirements; "Code not yet at v3" stands once after `apply` and not at all after `close`; `): void` stands three times.

What the new check does not see: line endings, because it compares the LF form (a contract turned to LF throughout is closed and stays LF), and the other two documents. Neither matters for the close-out, which writes only the contract.

**Not verified:** as in the first pass. Ruling 192 was read only as this record quotes it.

---

## Execution

Applied by the orchestrator on 2026-12-24, after both review passes (PASS, PASS), their points taken, and the record's approval (draft, in-review, approved through the Artifact Librarian). Applied before BUG-051's plan gates, as that work item's criterion IC-2 and its plan's section 10 require.

### Changes Made

| File | Change | Layer |
|------|--------|-------|
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-007-mail-transport.md` | Edits C-1 to C-12: version 3; `appendMessages` returns `long` and names both exceptions; Rule 6 "Confirmed append" with its accepted limits and known gaps; the exception table, Error Handling, the example, backward compatibility; the note of open code | Contract |
| `sdlc/artifacts/design/modernization/DES-MODERNIZATION-009-mail-acl-k9-unpin-design.md` | Edits D-1 and D-2: `change_records`; the signature | Design |
| `sdlc/artifacts/build/sprints/sprint-025/BUG-051-a-message-the-mail-server-refuses-is-counted-as-backed-up.md` | Edit W-1: `requirements`, `design_docs`, `integration_contracts` | Work item (front matter) |
| `sdlc/artifacts/build/change-records/CR-005-cntr-007-package-names-after-mail-migration.md`, `CR-006-cntr-007-xoauth2-status-retry-removed.md` | The version note of ruling 192, added by hand below each title (Fix Checklist, step 7) | Change records |

No code and no test is changed by this record; the code follows in BUG-051.

### Verification Evidence

The script of the section "Applier's check", taken out of this record after its approval and run from a folder outside the repository:

- `check` before applying: `mode check texts 15 close-out 2 bad 0`, exit code 0. The contract and the design had no uncommitted change; the work item's file had the orchestrator's and the hooks' (it is checked by text).
- `apply`: `written: 3 documents`, `mode apply texts 15 close-out 2 bad 0`.
- `applied`: `mode applied texts 15 close-out 2 bad 0`.
- A further `check`: `bad 34`, exit code 1, as intended.
- `closeout` (the close-out edits simulated on the applied state): `bad 0`.
- `git hash-object` gives the blobs of the table: CNTR-007 `be5fc5dc7218de4476edbc26a23cd3d8fdba2ae9` (with `--no-filters` `45054f23…`), DES-009 `1c55b84bcbd195c175027080f35618adba4966bc` (`1e4437fa…`); no hook changed either file.
- The contract is still `approved`; "Code not yet at v3" is in it once; the work item's front matter lists REQ-MODERNIZATION-020, DES-MODERNIZATION-009 and CNTR-MODERNIZATION-007.

### Commit Traceability

| Commit | Date | Branch | Scope | Author |
|--------|------|--------|-------|--------|
| the commit that adds this record (its message names CR-021) | 2026-12-24 | `sdlc/modernization-plan` | this record, the contract, the design, the work item's front matter, the notes in CR-005 and CR-006, the decision appendix (Record 86) | Orchestrator |

**The close-out edits Z-1 and Z-2 are applied (2026-12-24, after BUG-051's end commit `2098f2e0`).** Condition 1: `git grep -nF "ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.OK)" 2098f2e0` on `ImapFolder.java` prints one line, `:1197`, between the end of the append loop and the `APPENDUID` comment; BUG-051's AC-1 to AC-4 pass in its end gate and in QA's own gate run. Condition 2: the product owner answered BUG-051's scope concern SC-1 on 2026-12-24 (PO-U: the rule "stop and retry, skip nothing" stays; a follow-up makes a refused message hold back only its own kind and shows the server's reason): nothing is passed over, which is options (i) and (iii) with the plan's option (v) added; the code review and QA read the condition's purpose as met. Condition 3: the contract's LF blob was `be5fc5dc7218de4476edbc26a23cd3d8fdba2ae9` before the close. The script: `closeout` printed `mode closeout texts 15 close-out 2 bad 0`; `close` printed `written: 1 document` and `mode close texts 15 close-out 2 bad 0`; the contract is now `75d92c8898107aa1d53bf1e475b7bef611c68bef` (with `--no-filters` `3838e816…`), as the table states, and holds "Code not yet at v3" no more. The two javadoc points were taken by BUG-051's plan (its Amendment A1). **Nothing of this record is open.** Left for the follow-up's own change record: Rule 6's known gap on a message refused every time ("The product owner has not decided otherwise" is dated since PO-U; a refused kind will no longer hold back the others), and its gap "the same date", which is wider than stated (bug record BUG-052).

---

## Closure

- **Root Cause Category:** An approved contract that fell behind the code (the signature since story U-042) and never stated what the operation's return means; found when a defect showed that the meaning was not kept
- **Prevention Recommendation:** When a fix changes what an operation returns or promises, the contract that describes the operation is corrected in the same change, and it says what the promise rests on.
- **Closed By:** Orchestrator (the record is implemented; its close-out edits were applied on 2026-12-24 when BUG-051 closed)
- **Date Closed:** 2026-12-24
