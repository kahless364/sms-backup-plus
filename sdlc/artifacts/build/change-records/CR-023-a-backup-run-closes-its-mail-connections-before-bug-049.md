---
status: implemented
severity: medium
artifact_type: change-request
requirements: []
design_docs:
  - DES-MODERNIZATION-005
  - DES-MODERNIZATION-009
  - DES-MODERNIZATION-014
related_stories:
  - BUG-049
  - U-086
  - U-088
  - U-089
  - U-073
  - U-074
  - U-081
  - BUG-051
tags:
  - change-record
  - modernization
  - cntr-004
  - cntr-007
  - backup-scheduler
  - mail-transport
  - one-backup-at-a-time
  - cancellation
  - time-limit
id: CR-023
title: 'CNTR-MODERNIZATION-004 v7 and CNTR-MODERNIZATION-007 v4: a cancelled backup closes its mail transport, and gives its turn back when its thread waits for the reply of the mail server; the port operation close(); a time limit of 300 s for the answer of the mail server; the accepted limits that remain; the texts of DES-MODERNIZATION-005, DES-MODERNIZATION-009 and story U-086 that go with it'
type: DCR
domain: change-records
summary: 'CNTR-MODERNIZATION-004 (Rule 9, accepted limit; Error Handling) and CNTR-MODERNIZATION-007 (a seventh port operation close() and a new rule on closing and on the limit for a server answer), with DES-MODERNIZATION-005, DES-MODERNIZATION-009 and the text of story U-086, are changed before BUG-049 is built: a backup run closes its mail connections at the end of its work and at once when it is cancelled, so that a run whose thread waits for the server in a read or a TLS handshake no longer keeps the one-backup turn until the process ends (a write blocked on an encrypted connection still does: a stated limit); the answer of the server to one command has a limit of 300 s from the last byte the app sent; a MailException in a cancelled backup ends the run as a cancellation.'
updated_at: '2026-12-25T21:31:07.361Z'
---

# CR-023: A cancelled backup closes its mail transport; a backup that waits for the mail server's reply gives its turn back; the server's answer has a time limit

## Metadata

| Field | Value |
|-------|-------|
| **CR Number** | CR-023 |
| **Type** | DCR (Design Correction): two contracts state as a limit what bug record BUG-049 cures, and lack the operation and the rule its fix needs |
| **Severity** | Medium |
| **Status** | Draft, fourth round of 2026-12-25 (the second review pass: PASS; ruling 212; the plan's Amendment A2); before it three rounds; frontmatter `status` is the record of state |
| **Reported By** | Requirements Analyst, on the orchestrator's instruction |
| **Date Reported** | 2026-12-25 |
| **Source** | Sprint work: bug record BUG-049, its AC-5; its plan, section 11, with Amendments A1 and A2 (blob `016bfb58…`); the product owner's decision PO-S (decision appendix, Record 84); the orchestrator's rulings 208 to 212 (five notes of 2026-12-25 in the bug record); the two review passes of this record |

**Part 1** is applied before BUG-049's plan gates and before its start commit: the two contracts state the target, and a note in each says that the code is not there yet. **The close-out edits** are applied when BUG-049 closes: the notes go. **The record changes no code and no test.**

Line numbers are at `51537844` (`HEAD` when this was written). "The bug record" = BUG-049; "the plan" = `sdlc/artifacts/build/sprints/sprint-025/BUG-049/plan.md`, with its Amendments A1 and A2 (blob `016bfb58215b88cab9884960e49facb07a531eec`; the first round of this record was written against its first text, then blob `8ae594d5…`, the second and the third against Amendment A1, then blob `34fe27a2…`). `BW`, `RW`, `WC`, `Turn` = `BackupWorker.kt`, `RestoreWorker.kt`, `WorkerCancellation.kt`, `BackupTurn.kt` in `app/src/main/java/com/zegoggles/smssync/service/`; `Port`, `Adapter` = `MailTransport.java`, `K9MailTransport.java` in `app/src/main/java/com/zegoggles/smssync/mail/transport/`; `Conn`, `Store`, `Folder` = `ImapConnection.java`, `ImapStore.java`, `ImapFolder.java` in `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/`. Rulings and Records are those of the decision appendix, `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md`.

**Two rules are called "Rule 7".** CNTR-MODERNIZATION-004 has a Rule 7 (`cancel` is structured), and this record gives CNTR-MODERNIZATION-007 a new Rule 7 (closing a transport, and the time limits of a call). Every text here that crosses from one contract to the other names the contract.

---

## Second round (2026-12-25)

The first round was written against the plan's first text. Its three doubts were run by the planner and confirmed (the plan's Amendment A1), and its scope concerns are ruled (rulings 209 and 210). **One fact goes against texts of the first round, which had taken it over from the plan: a close does not end a write that is blocked on an encrypted connection** (ruling 210; run in the planner's probe on two desktop TLS implementations, not on Android). The close itself waits for the writer. So a cancel frees the turn for a thread that waits in a read or a TLS handshake, and not for a blocked write on an encrypted connection, which is the app's default.

**The numbers of the edits did not change:** 42 in Part 1, six at the close-out, the same ids and the same old texts. Seventeen new texts changed, and with A-5 the old text of Z-1. This section keeps the numbers that the limits and the known gaps had in the second round; the third round has renumbered them.

| Edit | What changed in its new text |
|------|------------------------------|
| A-7 (Rule 9) | "A read, a write or a TLS handshake" became "a read or a TLS handshake … or a write on an unencrypted connection". The sentence on what the 5 s rest on tells a test of the app from a probe outside it and from Android, where nothing was run. The accepted limits are nine, numbered: (1), new, a write that is blocked on an encrypted connection; the three ways past a time limit are numbers (5) to (7) instead of one sentence inside the old limit (4), whose "until it is cancelled" was untrue for (1) |
| C-10 (Rule 7) | `close()`: it does not return while another thread's write on an encrypted connection is blocked. "A call in flight": the write is taken out, except on an unencrypted connection. "Who closes": the thread of the close at a cancel stays blocked in that case; "After the close no connection … is left open" became "When a close has returned". "A call that a limit ends": what a restore does, as ruling 209 (3) traces it. The known gaps are seven sub-items with the numbers of Rule 9; "Known gap: a write … ends when the transport is closed" is gone. "What was shown" has three kinds of evidence; the two gaps that were "not run" are run |
| A-5, and Z-1 with it | Changelog of v7, item 1: "a read or a TLS handshake"; the nine limits. Item K-6 of the list of open code: the numbers of the limits it names. Both changelogs (A-5, C-7) cite rulings 208 to 210 |
| A-6 (Rule 7 of CNTR-004) | A call that waits in a read or a TLS handshake ends; a write that is blocked on an encrypted connection and a call outside the mail transport do not |
| A-2, A-12 | "A run which waits for the mail server" became "a run whose thread waits for the mail server in a read or a TLS handshake"; A-12 names the write among the limits |
| A-9 | Cites rulings 208 and 209 |
| C-4 | The operation's comment: "it can wait" |
| C-7 | Changelog of v4, item 2: what a restore does at a limit; seven known gaps, the same list as Rule 9's |
| D-2 | The row's title: "A cancelled backup that waits in a read gives its turn back". Its last sentences tell a test of the app from the probes |
| D-3, D-4, D-5 | The design's sentence on cancellation, its risk row and its amendment paragraph: a read or a TLS handshake; the blocked write on an encrypted connection as what stays |
| E-2 | The row of `close()`: it can wait |
| F-2 | The note no longer says that a cancelled backup "gives its turn back" without a condition |
| T-2, T-3 | Story U-086, limit 1 and the pointer at SC-6: a cancel does not end a blocked write on an encrypted connection; for that case the limit holds as the story wrote it |

**Elsewhere in this record:** the title and the heading; "Is this a change of meaning for the user?" (the write; the restore as traced; that the advice to force-stop stays for one case); the rulings under "Source of Truth" (ruling 208's sentences on SC-2 and SC-3 are corrected by rulings 210 and 209 (3)); three rows of evidence; "Against the plan's proposed texts"; the table of conditions for the close-out, which now follows the plan's end step line for line; the hand-overs and the bug records of the close; "Scope Concerns" (ruled; four remarks of the second round); "Not verified"; "The blobs" and "The output".

**The conditions of the close-out against the plan's end step.** The plan's step I4 saves eight searches, then a block "not touched" and a block "the adapter" (`I4-cr.txt`). The first round had the condition on `RemoteStore.java` and the adapter's pair `9 0` in a row of its own making; Amendment A1 took both into the end step. The table now has `RemoteStore.java` in the row of the files that are not touched, and the adapter's pair in a row of its own, as the plan's file shows them. The stop that waited for a ruling on `ImapFolder.java` is a plain stop now (ruling 209 (2)). Nothing else differs between the two: the eight searches, their counts and the three stop cases are the same.

---

## Third round (2026-12-25)

The first review pass ("Review (2026-12-25)", below) failed the record on three Blockers, each one sentence that was untrue in a case it covers. Ruling 211 took the Blockers and the nine Shoulds as the reviewer wrote them, with one correction of its own: "at once" in ruling 209 (3).

**The numbers and the ids of the edits did not change: 42 in Part 1, six at the close-out.** Sixteen new texts changed. With A-5 the old text of Z-1 changed, as in the second round. **One old text changed: that of C-9 is two lines longer,** so that its bracket can stand behind the second cause and the sentence keeps its line breaks. **The accepted limits of Rule 9 are ten now, and the known gaps of Rule 7 eight:** the close at the end of a run is number (5), and what were (5) to (9) are (6) to (10). Every cross-reference in the edits and in the other sections of this record follows; the section "Second round" keeps the numbers of its time.

| Edit | What changed in its new text | Answers |
|------|------------------------------|---------|
| C-10 (Rule 7), "Rule 6 stands" | The reason is no longer "has read no final `OK`". The cut can fall before the `OK` of a message is read, or after it: in the search for the new message's id, or at a later message of the same call. In the first case the server may have stored the message, in the others it has. The duty and the outcome stand | B-1 |
| C-9 (Rule 6, "a message can be uploaded twice") | The bracket stands behind the second cause and names both: "a close by the app and the time limit for the server's answer are two more ways to these two". Its old text takes in the next two lines of the contract | B-1 |
| C-10, "A call that a limit ends" | "Every later message of the same folder fails at once" became: no later message of that folder is fetched, each fails; before it fails the library asks the server once more on another connection (a `NOOP`, or a new connection); at once with a server that answers (seen in a probe), and with one that does not, each later message waits for it again (read, not run). Cites rulings 209 and 211 | B-2 |
| T-2 (story U-086, limit 1) | The bracket "(while a connection is being opened: within the 30 s for connecting)" is gone. In its place: "Not within the 5 s: a TCP connect in flight ends within its 30 s, a host-name lookup before it has the resolver's own time on top, and the adapter's pause after it has created a folder lasts up to 8 s." And "The server's answer then has a limit" | B-3; Could 14 |
| A-7 (Rule 9); C-10, "Who closes" | "Every mail transport the run has created" became "every mail transport on which the run has called an operation"; "each transport it has created … when its work with it has ended" became "each transport it has used … when the run's work has ended" | Should 1 |
| C-10, "Who closes" | "No connection of that backup run is left open" became "no connection of that transport is left open, except one whose TCP connect was in flight: it is closed as soon as it is connected (known gap 2)" | Should 2 |
| A-9 | The types that keep their mapping also name a refused XOAUTH2 login (`XOAuth2FailedException`, although a `MailException` by type) and a failed token refresh. The exception is for "a `MailException` that reaches the catch of `MailException` in the run's work with its mail transport" | Should 3 |
| A-7; C-10 (known gap 5, "`close()`", "Who closes", "What was shown"); A-5, A-12, C-7, D-4 | A tenth accepted limit, number (5), and an eighth known gap with the same number: the close at the end of a run, on the run's own thread and inside the turn, which nothing ends if it waits; and that a transport closes its connections one after the other, so that a close that waits holds back the closes behind it. With its thin evidence. A-5 and A-12 say "ten", C-7 "eight"; item K-6 of the list of open code (A-5, Z-1) has the new numbers | Should 4 |
| A-7; A-12; T-4; D-4 | Rule 9 ends its limits with "The owner's remedy": to end the app (force stop) and to back up again; nothing in the app does it, and an automatic backup that waits tells nobody. T-4 adds to story U-086's closing note that the remedy named there stays after BUG-049 wherever a limit ends only with the process | Should 5 |
| C-10, "The time limits of a call" and known gap 7; A-7, limit (7); A-5; D-4 | "30 s for the TCP connect"; the TLS handshake has no limit of its own and runs inside the first read; the 420 s hold "on a connection that is neither encrypted nor compressed"; the gap names the handshake and the compressed connection, and how the library comes to compress | Should 6 |
| A-7, "What this rests on"; C-10, "What was shown"; D-2 | Encrypted from the start, not after STARTTLS; one of the two kinds of socket of Conscrypt's desktop build; the second pass is shown with transport doubles; the limit is set to half a second and to 3 s in the tests, and the figure of 300 s is read | Should 7 |
| A-8 | "A restore's import of a message body does not throw at a limit, and the restore is then not tried again" | Should 8 |
| C-10, "`close()`" and "A call in flight" | The import of a message body reports a failure instead of throwing | Could 10 |
| C-10, known gap 8 | "On an unencrypted connection also somebody on the network path" | Could 11 |
| A-7; C-7; C-10 | "The limits (1) to (8) stand, with the same numbers, as the known gaps"; "eight known gaps, which are the accepted limits (1) to (8)" | Could 12 |
| A-2 | "Gated by its tests, which show the first for a read" | Could 13 |
| V-1, V-2 | The forecast on story U-088's record is dropped | Could 15 |
| C-10, "The time limits of a call" | An answer that needs more than 300 s to arrive is cut off, however steadily it comes | Could 18 |
| F-2 | "Are expected to change" | Could 19 |
| C-10, "What was shown", (c) | Also by reading only: the adapter's pause, the default of 300 s, the thread of its own, the retry after a limit | Could 20 |
| C-10, "A call that a limit ends" | "The operations that can throw do so with a `MailException`" | Could 21 |

**Elsewhere in this record:** "Is this a change of meaning", 2 (B-2; observation 5); five rows of evidence, for what the review cites and was read again here; the close-out table (row 1 says "uses", Should 1; a row for the thread's name, Could 16; the rulings up to 211; the paragraph after it, Could 17); the hand-overs to U-088, 5 (Should 1) and to U-073, 2 (Should 9); three rows of the cascade (Should 5; observations 3 and 6); "Scope Concerns" (the paragraph on the `summary` is gone, observation 1); the output block names the line that was added (observation 2); "Not verified"; "The blobs" and "The output".

**Every Could and every Observation:**

| # | Taken or declined | Where, or why not |
|---|-------------------|-------------------|
| Could 10 | Taken | C-10, in both bullets |
| Could 11 | Taken | C-10, known gap 8 |
| Could 12 | Taken | A-7, C-7 and the head of the known gaps in C-10 |
| Could 13 | Taken | A-2 |
| Could 14 | Taken | T-2 |
| Could 15 | Taken in its first form: the forecast is dropped. **Its second form, a second dated note under the first, is declined:** the reviewer left the choice to the author, and one note that carries both dates sends the applier of CR-005 or CR-006 to one place | V-1, V-2 |
| Could 16 | Taken | The close-out table, a row of its own. The plan's end step does not save this search; the orchestrator runs it on `<end>` |
| Could 17 | Taken | The paragraph after the close-out table |
| Could 18 | Taken, with "by the reckoning of BUG-049's plan": that only such a list gets there is the plan's estimate and was measured by nobody | C-10 |
| Could 19 | Taken | F-2 |
| Could 20 | Taken | C-10, "What was shown", (c) |
| Could 21 | Taken | C-10 |
| Observation 1 | Taken | The paragraph on the scaffold's `summary` is taken out of "Scope Concerns"; the orchestrator has reworded the field |
| Observation 2 | Taken | The output block gives the line that was added: `- one line more`, with a CRLF |
| Observation 3 | Taken as a line for the sprint plan's next revision | The table "Stories and work items" |
| Observation 4 | Not this record's: the plan's references to ruling 209 and its three places with the faults of B-1 and B-2 go to the planner (ruling 211 (3)) | "Scope Concerns", the remarks |
| Observation 5 | Taken | "Is this a change of meaning", 2: the limit for a restore is ruling 208's; what the restore does at the limit is rulings 209 (3) and 211 (1) |
| Observation 6 | Taken | The table of searches, a row for DES-MODERNIZATION-005 `:384` |

---

## Fourth round (2026-12-25)

The second review pass ("Second pass", below) is a PASS without a Blocker, with five Shoulds (22 to 26), five Coulds (27 to 31) and three Observations. Ruling 212 takes Shoulds 22 to 25 and the Coulds into this last round of words, and rules Should 26: the plan's Amendment A2 (blob `016bfb58…`) has corrected the javadoc of the port's `close()`, the helper's comment and thirteen other comments of the planned code.

**No edit's count, id or old text changed: 42 in Part 1, six at the close-out, every old text as in the third round.** Six new texts changed. The script has one test more (below); its counts of edits are the same.

| Edit | What changed in its new text | Answers |
|------|------------------------------|---------|
| C-7, changelog of v4, item 3 | "… names the two new ways in which a call can be cut: before the `OK` is read, or in the search for the new message's id after it." Before: "in which a connection can end before the `OK` is read" | Should 22 |
| C-10, "A call that a limit ends" | "… each later message waits for it again: for the reply to the `NOOP`, or for a new connection, with the time limits above and their known gaps 3 and 7 (read, not run)." Before: "up to the limits above", which promised a bound that a host-name lookup and a handshake do not have | Should 23 |
| D-4 | "What stays, accepted by rulings 208 to 211" | Should 24 |
| C-12 | The example's comment: "when the run's work has ended". Before: "when its work with it has ended" | Could 27 |
| T-2 | At the end of "Not within the 5 s": "and a close that waits would hold the lock too (CNTR-MODERNIZATION-004, Rule 9, limit (5); none was seen)" | Could 28 |
| A-7, limit (7) | "… until a whole TLS record has arrived (for the first read: until the handshake has ended) or, on a compressed connection, until the stream can give out data, however slowly" | Could 29 |
| C-10, "The time limits of a call" | "By the reckoning of BUG-049's plan the largest answer is the list of a very large folder in a restore; over a link slow enough for it to take more than 300 s, that restore fails at each attempt." Before: "only the list … gets there" | Could 31 |

**Elsewhere in this record:**

- **Should 25:** the hand-over to U-088, 4, says "four sentences".
- **Should 24, further:** the head of "New bug records at BUG-049's close" says rulings 208 to 211; row 9 of "Scope Concerns" says rulings 208 to 212.
- **Should 26 (ruling 212 (2)):** "Against the plan's proposed texts" no longer says of the plan's javadocs that they "need no change". It says what Amendment A2 did: E-13, E-17 and thirteen other comments corrected, E-12 unchanged, no statement of code changed, new blobs for the files, the tool and the injected states.
- **The plan's blob:** every place that names the plan as it stands names Amendment A2 and `016bfb58…` (the head of this record, twice; "Affected In-Progress Work"; the Fix Checklist, step 7; "Artifacts Consulted"). The sections "Second round" and "Third round" keep what they said of Amendment A1; where the old blob still stands, it stands with "then".
- **The figure for the vendored library:** this record gave none (searched for "123"; the only hits are parts of line numbers). Where it now speaks of Amendment A2 it says 136 added lines, thirteen more lines of comment than the 123 of ruling 208.
- **The close-out table,** compared once more with the amended plan's end step and its list of expected counts: the search for `"transport-close"` is the plan's ninth now, saved in `I4-cr.txt` under "the thread of the close" with `lines=1`, in `WorkerCancellation.kt`; the row no longer says that the plan's file lacks it. The other rows agree as they stood: 3, 3, 1, 1, 1, 2, 2, 1; nothing for the four files that are not touched; `9 0` for the adapter. The row on the rulings asks for a line for each of the five, 208 to 212.
- **The script** also tests the six further searches of the plan's start condition C2 (Amendment A2), at the end of Part 1 and after the close-out. All six answer `yes`. None of the six texts is touched by this round.
- **Could 30:** remark 1 of "Scope Concerns" says "Known gap 7".
- "Source of Truth" (ruling 212; Record 97 for all five), the Fix Checklist (steps 1, 2 and 7), "Not verified", "Artifacts Consulted", "The blobs" and "The output".

| # | Taken or declined | Where, or why not |
|---|-------------------|-------------------|
| Could 27 | Taken | C-12 |
| Could 28 | Taken | T-2 |
| Could 29 | Taken | A-7, limit (7) |
| Could 30 | Taken | "Scope Concerns", remark 1 |
| Could 31 | Taken | C-10 |
| Observation 1 (the plan's blob in the checklist and in two other places) | Taken | The five places named above |
| Observation 2 (Record 97 "for the first three") | Taken | "Source of Truth", 3; the Fix Checklist, 2; row 9 of "Scope Concerns": Record 97 holds rulings 208 to 212 |
| Observation 3 (the search matches "Ruling 208", not "Rulings 208 to 211") | Taken | The close-out condition asks for a line for each of the five and says that each has to stand once in the singular; the Fix Checklist, 2, says the same of Record 97 |

**The contracts' own texts still cite rulings 208 to 211,** not 212: ruling 212 rules nothing that a contract says; it takes the reviewer's words and sends Should 26 to the plan.

---

## Finding

### Description

Since story U-086 one backup runs at a time, and a run keeps its turn until it returns. A run whose thread is blocked in a call of the mail library does not return when it is cancelled, so every later backup waits until the app's process ends (the bug record). The fix closes the run's mail connections when the run is cancelled, and gives the server's answer a time limit. Approved texts say otherwise, or lack what the fix needs:

| # | Place | Sentence at `51537844` | What is wrong or missing |
|---|-------|------------------------|--------------------------|
| 1 | CNTR-MODERNIZATION-004, Rule 9, `:346` | "Accepted limit: while a call of such a run is blocked, later backups wait (ruling 182)." | It names no bound and no cause. The fix ends such a wait where the thread waits in a read or a TLS handshake; what remains has to be stated one by one |
| 2 | CNTR-MODERNIZATION-004, Error Handling, `:354` | "An exception that is caught by its own type before that (`MailException`, `RequiresLoginException`, in a backup also `SecurityException`) keeps its mapping" | After the fix every cancel of a backup that waits for the server produces a `MailException`. With its mapping kept, the worker would report a retry or a failure for a cancelled run |
| 3 | CNTR-MODERNIZATION-004, Rule 7, `:344` | "It MUST cooperatively cancel the running coroutine (unwinding at the next suspension point)" | True, and silent on a thread that is blocked in a call and reaches no suspension point |
| 4 | CNTR-MODERNIZATION-007, the interface, `:97-137` | Six operations, the last `closeFolders(): void` | No operation ends a transport's connections. The fix needs one that another thread can call |
| 5 | CNTR-MODERNIZATION-007, Validation Rules, `:355-411` | Nothing on how long a call can last | The only limits are in the vendored library: 30 s for connecting, 120 s for each single read. The answer to a command has none, a write has none |
| 6 | CNTR-MODERNIZATION-007, boundary diagram, `:49-50` | "`appendMessages → close`", "`fetch → close`" | "close" stands for `closeFolders()` there. With an operation `close()` the diagram would say that a restore closes its transport, which it does not |
| 7 | DES-MODERNIZATION-009, `:151` | "`closeFolders()` / `close()`" in one row, as one operation | They are two operations with different meanings |
| 8 | DES-MODERNIZATION-005, risk row, `:523` | "A backup that is blocked in an upload keeps every later backup waiting until its call returns, also after a cancel (Rule 9) … Accepted (ruling 182)" | "Also after a cancel" is what the fix removes |
| 9 | Story U-086 (done), "Stated limits", 1, `:258` | "Connecting and reading are bounded for each call (F-12)" | The 120 s hold for each single read, not for a call (its own fact F-12 says "for each read"). The bug record calls the limit "worded too favourably" |

### Is this a change of meaning for the user?

**Yes, in two ways. No screen, text or setting changes, and nothing is lost in either.**

1. **After a cancel, the next backup runs, if the cancelled backup was waiting for the mail server's reply.** A backup whose thread waits in a read, or in the handshake of an encrypted connection, and is cancelled ("Stop", a new start of the same kind, a stop by Android) ends, and the backups behind it run. Until now they waited until the app's process ended. **Not so if its thread is blocked in a write on an encrypted connection, which is the app's default (ruling 210).** There a cancel changes nothing: the screen says "Canceled", and the later backups still wait until the operating system gives the connection up, or the process ends. For that case the owner's remedy stays what the bug record says: force-stop the app. A write blocks only when more is waiting to be sent than the system's buffers take: 320 KiB and more in the planner's probe, on the loopback address of a desktop. The text of an SMS or of a call-log entry stays far below that; a message with an attachment can reach it. No figure for a phone was measured.
2. **An answer of the mail server that has not ended five minutes after the app's last byte ends the call,** when the app next begins to read. Until now the app waited as long as the server went on sending. Now a backup ends as a failed attempt: it is tried again after 30, 60, 120 and 240 s and then fails; a manual backup then shows "Error". A restore gets the same limit (ruling 208, SC-3). What it does at the limit is ruling 209 (3)'s, corrected in one point by ruling 211 (1). If the limit ends the check of the settings, the opening of a folder or the list of messages, the restore is tried again and then fails. **If it ends the body of one message, that message is not restored, and no later message of the same folder is: each fails. While the server still answers, each fails at once; if the server has stopped answering, which is the usual reason for a limit, each waits again for its own time limit before it fails. Messages of the other kind go on, and the restore ends as a success with a smaller count** (`Adapter:309-311`; `RW:516-525`, `:329-341`; `Folder:668`, `:1377-1393`, `:86-110`; the wait is read, not run). Any mail error in a body does that today; the limit adds one cause. By the plan's reading a later restore brings what is missing. **The limit does not reach every wait:** Rule 7 of CNTR-MODERNIZATION-007 names a write that the server does not take, a read under way on an encrypted connection and a go-ahead that the server repeats.

**Not changed:** a message whose upload was interrupted is not counted as backed up; it may already be on the server, and the next backup may then store a second copy, as CNTR-MODERNIZATION-007, Rule 6, has said since version 3.

### Source of Truth

1. **The bug record BUG-049:** AC-1 to AC-5 and IC-1. AC-5 asks for this record.
2. **The product owner, PO-S** (2026-12-24, decision appendix, Record 84): "This sprint, before U-073". It decides when the defect is fixed, and nothing else in this record.
3. **Rulings 208 to 212** (orchestrator, 2026-12-25; in the bug record's Implementation Notes; they go into the decision appendix as Record 97 with the commit of Part 1, each named once in the singular).
   - **208:** the plan's scope concerns SC-1 to SC-9, each as the plan recommends. A write that the server does not take keeps no limit of its own (SC-2). 300 s, for a backup and a restore alike (SC-3). `close()` is a port operation with a default that does nothing (SC-4). A `MailException` in a cancelled backup ends the run as a cancellation (SC-5). A restore gets the answer limit, and no close at a cancel or at its end (SC-6). A cancel during a TCP connect waits out the connect's 30 s (SC-8). Calls outside the mail library keep the turn while they block (SC-9). **Two of its sentences are corrected by the later rulings and are not cited here as it wrote them:** on SC-2, that such a write "ends when the run is cancelled" (ruling 210); on SC-3, that a restore at the limit "ends, is tried again … and shows Error" (ruling 209 (3)).
   - **209,** on the first round of this record: (1) the limit of 300 s does not bound a read that is under way on an encrypted connection; a stated known gap; "420 s" holds for an unencrypted connection only; AC-2 is not reported as met "whatever the server sends". (2) A server that repeats its go-ahead: a stated known gap; `ImapFolder.java` stays untouched. (3) What a restore does at the limit, as traced. (4) The bound of 5 s, the two of three catch sites, the host-name lookup and the adapter's pause: as this record words them.
   - **210,** on the plan's new scope concern SC-10: a cancel does not end a write that is blocked on an encrypted connection. AC-1 is met for a thread that waits in a read or a TLS handshake, and not for such a write. A stated limit of Rule 9 and of Rule 7. The cure (a plain socket under the TLS layer, closed at a cancel) is not built here.
   - **211,** on the first review pass of this record: (1) after a limit in one message's body, the later messages of that folder fail "at once" only while the server still answers; this corrects ruling 209 (3). (2) The Blockers B-1 and B-3 and the nine Shoulds are taken as the reviewer wrote them. (3) The four remarks of the second round, with the reviewer's additions, go to the planner.
   - **212,** on the second review pass: (1) its Shoulds 22 to 25 and Coulds 27 to 31 are taken in a last round of words. (2) Its Should 26: the javadoc that the plan writes for the port's `close()` and the helper's comment are corrected before the plan gates, by a second amendment of the plan; new code does not go in with a comment that the approved contract contradicts. (3) The four remarks of the second round, with the reviewer's additions, go into the same amendment.
4. **The plan,** with its Amendments A1 and A2: sections 3, 7, 8, 11, 12 and 13, for what is built, for what its probes saw, and for the proposed texts. Its texts are proposals; the words here were checked against the documents and against the code. Where the plan's section 11 and this record differ, the plan says that this record governs.
5. **For today:** the code at `51537844`.

### Evidence

Read in the code at `51537844`, unless the row names the plan.

| Fact | Where |
|------|-------|
| The turn is given back in a `finally` around the work, so only when the work's call returns | `Turn:50-54`; `BW:154` |
| A transport is created for each run, and a second one after a refused login | `BW:202`, `:518` |
| **Three places catch a `MailException` in a backup:** `doWork` (the transport cannot be created, or no backup type is enabled), `fetchAndBackupItems`, and `handleAuthError`. The plan adds the cancellation check to the last two only | `BW:156-159`, `:321-324`, `:532-535`, `:557`; the plan's edits E-19 and E-21 and its code search 2 ("3 lines: `doWork`, `fetchAndBackupItems`, `handleAuthError`", the first of which is the broad catch that has it today, `BW:161`) |
| A retry at attempts 0 to 3 (after 30, 60, 120, 240 s), a failure from attempt 4 on | `WorkerRetry.kt:24-32` |
| A restore maps a `MailException` to a retry in two places and is not changed by the plan | `RW:186-189`, `:260-264`; the plan, 3.8 |
| **The restore's import of a message body does not throw:** a mail error there is returned as a failed import | `Adapter:294-319`; `Port:149` |
| 30 s for connecting, all addresses and tries together; 120 s for each read; the host name is resolved before that loop | `RemoteStore.java:20-21`; `Conn:186`, `:204`, `:229` |
| The read time-out is set on the socket. The streams that the plan wraps are those the socket hands out; for an encrypted connection that is the decrypted stream of the TLS socket, at the start or after STARTTLS | `Conn:208-209`, `:229`, `:232-240`, `:315-317`; the plan's edit E-5 |
| The app's default connection is TLS from the start (`+ssl+`); STARTTLS and an unencrypted connection can be chosen for a server of one's own | `preferences/AuthPreferences.java:81`; `app/src/main/res/values/arrays.xml:108-122` |
| After it has created a folder the adapter pauses 1, 2, 4, 8 and 8 s between six tries to open it; an error that is not "not ready yet" ends the tries at once | `Adapter:512`, `:536-542`, `:654-680` |
| **The append loop writes the message's text at every continuation request,** and goes on until a tagged reply comes | `Folder:1181-1194` |
| `closeFolders()` closes the folders and swallows errors; nothing closes the pool | `Adapter:275-278`, `:447-457`; `Store:342-369` |
| The port has seven operations in the code; the contract lists six (`importMessageBody` is missing, as CR-021 noted) | `Port:50-151` |
| The fix: the helper `closingTransport`, the port's `close()`, `ImapStore.abortConnections()`, `ImapConnection.abort()`, the two stream wrappers and `ANSWER_TIMEOUT = 300000` | the plan, 3.1, 3.5 and section 4 (E-1 to E-21); read there, applied nowhere by this record |
| The plan's first models: a blocked read on an unencrypted connection ended 3 to 15 ms after the close; 0 of 3 connections open after a run; a trickle of whole lines cut off at the limit | the plan, section 13; not repeated here |
| **The plan's TLS probe** (Amendment A1; the JDK's TLS and the desktop build of Conscrypt 2.8.0, on the loopback address): a close ended a blocked read in 2 to 4 ms, a read in the middle of a record in 3 to 5 ms and a handshake in flight in 1 to 2 ms. **A blocked write on an encrypted connection was not ended, and the close had not returned after 5 s.** A blocked write on an unencrypted connection ended in 0 to 1 ms. One read under a read time-out of 1 s stayed blocked for 20.7 s and 18.3 s while a record arrived a byte every 150 ms | the plan, the table of Amendment A1 and section 13 (cases A to H); not repeated here; nothing on Android |
| **The plan's second library probe:** twenty go-aheads made the library send a text twenty times and return normally; after a limit in one message body the next two bodies of that folder failed at once with "Folder SMS is not open." | the plan, section 13; not repeated here |
| A failed import of a body is skipped, and the restore's loop ends in a success with its count. An I/O error in a fetch closes the connection and the folder; a folder that is not open throws | `RW:309`, `:329-341`, `:516-525`; `Folder:790-791`, `:1377-1393`; read here |
| **Before a later body of a closed folder fails, the library asks the server once more:** `fetch` begins by asking whether the folder is open, and the text of that exception is built with the folder's prefixed name, which takes a connection from the store and opens it: a `NOOP` on a pooled one, or a new connection | `Folder:668`, `:1377-1380`, `:86-110`; `Store:318-334`; the review's finding B-2, read again here |
| **After an `OK` without `APPENDUID` the library searches for the new message's id;** an I/O error in that search throws out of `appendMessages`, although the `OK` was read | `Folder:1196-1200`, `:1231`, `:1273-1287`; the review's finding B-1, read again here |
| `XOAuth2FailedException` is a `MailException` by type and is caught before it. Its handler returns a failure for a status other than 400, for a second refusal and for a failed token refresh, without asking whether the job is cancelled | `mail/transport/XOAuth2FailedException.java:28`; `BW:314-316`, `:508-511`, `:536-546` |
| The app asks for no compression. The library compresses all the same when no active network is reported and the server offers it | `mail/BackupStoreConfig.java:21-23`; `Conn:496-518` |
| The transport is created before the place where the plan's helper begins, and the second one before the second pass's helper: a transport that is made and never used is not closed by the planned code | `BW:202-203`, `:518-531`; the plan's edits E-18 and E-20 |

---

## Triage

- **Type:** DCR. Two contracts are corrected and extended before the fix of a defect; no requirement changes.
- **Root:** Contract. CNTR-MODERNIZATION-004 accepted as a limit, without a bound, what turned out to be a defect; CNTR-MODERNIZATION-007 has no way to end a transport's connections and no limit for an answer.
- **Layers affected:** contracts (2 files), designs (3 files), story text (1 file, done), the work item (1 file), two open change records (one note each).
- **Severity justification:** Medium, as the bug record: nothing is lost, backups are late. Without this record the plan's contract gate cannot pass (its start condition C2).

---

## Impact Analysis

### Layer Impact Matrix

| # | Layer | Affected? | Files | Edits | Action |
|---|-------|-----------|-------|-------|--------|
| 1 | Decisions, rulings, code | Read only | see Source of Truth | — | None |
| 2 | Contracts | Yes | CNTR-MODERNIZATION-004, CNTR-MODERNIZATION-007 | 25 now, 4 at the close | A-1 to A-12, C-1 to C-13; Z-1 to Z-4 |
| 3 | Designs | Yes | DES-MODERNIZATION-005, DES-MODERNIZATION-009, DES-MODERNIZATION-014 | 9 now, 2 at the close | D-1 to D-5, E-1, E-2, F-1, F-2; Z-5, Z-6 |
| 4 | Stories | Yes, one done story | U-086 | 4 | T-1 to T-4 |
| 5 | Work item | Yes | BUG-049 | 2 | W-1, W-2 |
| 6 | Open change records | One note each | CR-005, CR-006 | 2 | V-1, V-2 |
| 7 | Requirements | No | — | — | None states the behaviour (Cascade Analysis) |
| 8 | Code and tests | **No** | — | — | BUG-049 |

42 edits now, six at BUG-049's close.

### The version steps

**CNTR-MODERNIZATION-004, version 7, in place; `status: approved` stays.** Non-breaking for consumers by the contract's own policy: no operation, signature, `BackupType` value, `SchedulerState` variant or invariant changes. The behaviour that changes (a cancelled backup that waits in a read gives its turn back; what a `MailException` in a cancelled backup is) is gated by BUG-049's tests. The sprint plan (Revision 8) expected version 7 for story U-088's record; that record now takes version 8 (hand-over).

**CNTR-MODERNIZATION-007, version 4, in place; `status: approved` stays.** The contract's policy calls a new port operation breaking for the engine. **In practice nothing breaks:** `close()` has a default that does nothing, so every implementation of the port still compiles, and the one caller is `BackupWorker`, with BUG-049. Rule 7 is a new duty for the producer and for the engine. The limit of 300 s is new for every caller, a restore included. CR-005 and CR-006 (approved, not applied) call their coming revision "v3"; ruling 192 made that the next free version, "4 today". Version 4 is now taken: V-1 and V-2 correct the two notes.

### Who reads the contracts

| Reader | Effect |
|--------|--------|
| `K9MailTransport` (producer) | Must override `close()` and meet Rule 7; does so with BUG-049 |
| `BackupWorker` | Must close each transport it creates, at the end of its work and at a cancel; a `MailException` in a cancelled run ends it as a cancellation. With BUG-049 |
| `RestoreWorker` | Not changed. It gets the limit for the answer through the library; it does not close its transport (ruling 208). What it does when a limit ends a call: Rule 7 (ruling 209 (3)) |
| Test doubles of the port | None: the default of `close()` |
| BUG-049's plan gates | Rule 9 and Error Handling of CNTR-MODERNIZATION-004; the operation and Rule 7 of CNTR-MODERNIZATION-007; the notes of open code. The plan's start condition C2 reads four things, which the script tests (below) |
| Stories U-088 and U-089 (planned) | Their change records are written against versions 7 and 4; hand-over lines below |
| Story U-073 (planned) | The versions it names; what it reads again in the raised libraries; hand-over below |
| REQ-MODERNIZATION-019 Part B (replacement of the mail library) | A replacement must meet Rule 7 (C-8): close every connection from another thread, refuse new ones, bound the server's answer |

---

## Proposed Change

### How the edits are written

- Each edit has an id (a letter for the document and a number), the document's key in brackets, its line at `51537844` as a help, the old text and the new text. **Apply by the text, not by the line.**
- The last line end of a block, before the closing fence, is not part of the text. Many texts begin or end inside a line.
- An insertion spans its place, so that the old text is gone afterwards. **Exceptions: A-12 and D-5** add the last line or paragraph of a file; their old text stays.
- The edits of one part do not overlap, and their order does not matter. `id`, `status` and `artifact_type` of every document stay.
- A document keeps its own line endings; an inserted line gets the ending of its place. In this working copy: CNTR-MODERNIZATION-004, CNTR-MODERNIZATION-007 and DES-MODERNIZATION-005 have CRLF throughout; DES-MODERNIZATION-014, CR-005 and CR-006 have LF throughout; DES-MODERNIZATION-009 has LF in its lines 12 to 14 and CRLF elsewhere; story U-086 has LF in its lines 1 to 47 and CRLF after them; the bug record has LF in its lines 1 to 26 and CRLF after them. Git stores the LF form of all of them.

| File key | Path |
|----------|------|
| `CNTR-004` | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` |
| `CNTR-007` | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-007-mail-transport.md` |
| `DES-005` | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-005-workmanager-scheduler-design.md` |
| `DES-009` | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-009-mail-acl-k9-unpin-design.md` |
| `DES-014` | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-014-toolchain-runtime-libraries-platform-level-design.md` |
| `U-086` | `sdlc/artifacts/build/sprints/sprint-025/U-086-backups-wait-for-one-another.md` |
| `BUG-049` | `sdlc/artifacts/build/sprints/sprint-025/BUG-049-one-hung-network-call-stops-all-later-backups-until-the-process-ends.md` |
| `CR-005` | `sdlc/artifacts/build/change-records/CR-005-cntr-007-package-names-after-mail-migration.md` |
| `CR-006` | `sdlc/artifacts/build/change-records/CR-006-cntr-007-xoauth2-status-retry-removed.md` |

### Against the plan's proposed texts

The plan's section 11 has fourteen rows of proposed texts. This table compares with them as they stood in the plan's first text; Amendment A1 has since corrected its rows 1, 2 and 6 and Amendment A2 its rows 7, 10 and 12, and the plan says that where the two differ this record governs. **The rule keeps its number 7. The figures 300 s (the answer), 5 s (the turn), 30 s (connecting) and 120 s (a read) stand as the plan cites them. The figure 420 s stands for an unencrypted connection only.** The plan's javadocs and its `NOTICE` entry cite Rule 7 and the 300 s. **Since the plan's Amendment A2 (ruling 212 (2); the review's Should 26) they also say what Rule 7 and Rule 9 say:** the javadoc of the port's `close()` (its edit E-13), the helper's comment (E-17) and thirteen other comments, in the planned code, in `NOTICE` and in the test class, were corrected: which calls a close ends, "has used", and what the 300 s are a limit of. The adapter's javadoc (E-12) said nothing that the rule contradicts and is unchanged. No statement of code changed; the changed files, the tool and the injected states have new blobs, and the vendored library gets 136 added lines, thirteen lines of comment more than the 123 that ruling 208 names. The first three rounds of this record said of E-12 and E-13 that they "need no change"; of E-13 that was untrue from the second round on. The plan's tests and its start checks stand, and its start condition C2 reads six things more ("Applier's check"). **Three statements of the plan's first text said more than was shown:** the 420 s as a total, "whatever the server sends meanwhile", and "the run then retries and fails" for a restore. The planner ran them, confirmed all three and corrected them in Amendment A1; ruling 209 rules them. **A fourth went the other way: the first round of this record took over from the plan that a close ends a blocked write.** On an encrypted connection it does not (ruling 210). The rows marked "second round" say where that stood.

| Plan, row | Here | Difference, and why |
|-----------|------|---------------------|
| 1, Rule 9 | A-7 | Taken and made exact. **"The turn is free within 5 s" is not true of every blocked call,** and the plan's own table 3.4 says so: the proposed sentence left out the host-name lookup and the adapter's pause of up to 8 s after it created a folder. Added: who cancels; what the 5 s rest on, by kind of evidence; that the limit of version 6 named no bound. The limits are numbered, as Rule 4b numbers its known limits, and are the same list as the known gaps of CNTR-MODERNIZATION-007's Rule 7. **Second round:** the plan's first text, and the first round with it, said that a thread blocked in a write gets an error at a cancel. On an encrypted connection it does not: accepted limit (1) |
| 2, Error Handling | A-9 | **Narrowed: the proposed sentence says more than the plan builds.** "A `MailException` that reaches the worker while its job is cancelled ends the run as a cancellation" is untrue of the third place that catches one, `doWork` (`BW:156`), which the plan does not change. The text names the work with the transport, and says which `MailException` keeps its mapping. In a restore all do |
| 3, Rule 7 of CNTR-MODERNIZATION-004 | A-6 | Taken. Added: why a blocked thread does not unwind; that a restore's transport is not closed |
| 4, version | A-2 to A-5, A-10 to A-12 | Taken. The third bullet of the versions becomes "Earlier versions", because the labels "Previous" and "Version before that" are needed for versions 6 and 5 |
| 5, the operation | C-4 | Taken. The remark on `importMessageBody` stands in the changelog (C-7) |
| 6 (a), `close()` | C-10 | Taken. "A call of another thread that waits for the server ends" is limited to a read and a TLS handshake, and to a write on an unencrypted connection; the connect, the lookup and the pause are known gaps 2 to 4 (the numbers are those of the third round). **Second round:** the first round listed "a write" without a condition. A write that is blocked on an encrypted connection is not ended, and `close()` itself waits for it: known gap 1 |
| 6 (b), who closes | C-10 | Taken, as a MUST for the engine, for each transport it has used (third round: the plan's helper does not take in a transport that is made and never used); the restore with what it means. Added: on which thread each close runs, and (second round; the plan, 3.1 and 3.4) that the thread of the close at a cancel stays blocked in the case of known gap 1 |
| 6 (c), the limit: 420 s | C-10 | **The 300 s are taken; the 420 s are limited to an unencrypted connection, and a known gap is added.** The plan reasons that "a read that began in time may still take its own 120 s". That holds where one read of the connection's stream is one read from the socket, as on the unencrypted loopback connections of its tests and its probe. On an encrypted connection one read of the stream takes as many reads from the socket as a TLS record needs, each with its own 120 s; a record that arrives a byte at a time keeps that read far longer, and the limit does not cut a read that has begun. The app's default connection is encrypted (`+ssl+`; STARTTLS and an unencrypted connection can be chosen). A general rule of socket time-outs when the first round was written; since run in the plan's TLS probe (ruling 209 (1)). Known gap 7, which since the third round also names the handshake and a compressed connection |
| 6 (c), the limit: what a call ends as | C-10 | **"After it the operation throws a `MailException`" is untrue of a restore's import of a message body,** which reports the message as failed and does not throw (`Adapter:309-311`). The text says so. **Second round:** what follows for the later messages, which the first round had not read, is added as the plan traced it (ruling 209 (3)): no later message of the same folder is restored, and the restore ends as a success with a smaller count. **Third round:** "fails at once" holds only while the server answers (ruling 211 (1)) |
| 6 (d), a write | C-10 | Taken as known gap 6. **Second round:** the first round added "It ends when the transport is closed", which is untrue for an encrypted connection. A close ends such a write on an unencrypted connection only |
| 6, new | C-10 | **Added: a known gap the plan does not state.** The vendored append loop writes the message's text at every continuation request (`Folder:1181-1194`), and everything the transport sends starts the 300 s anew. A server that answers each text with another go-ahead keeps one upload going without end. The plan's 3.5 says the limit is "a total for the server's answer to one command, whatever the server sends meanwhile"; that is untrue for this case. Read when the first round was written; since run in the plan's second library probe (ruling 209 (2)). Known gap 8 |
| 6 (e), no connections | C-10 | Taken; added that an implementation with connections MUST override the default, which would otherwise pass unnoticed |
| 7, Rule 6 | C-9 | Taken. **Rule 6 already says that a second copy is possible** ("a message can be uploaded twice … the connection fails before the `OK` is read"); the bracket only names the two new ways |
| 8, policy | C-5, C-8 | Taken |
| 9, DES-MODERNIZATION-009 | E-2 | Taken, with the mark of open code in the row |
| 10, risk row | D-4 | Rewritten. "After a cancel … the call returns at once" has the fault of row 1 and, since ruling 210, that of the blocked write. The plan's rows 10 and 12 still stand as first written; the record governs |
| 11, validation row | D-2 | A row of its own instead of an addition to the row on Rule 9; it says what each of the seven planned tests shows and what no test shows. No test class is named, so the row is true before and after the build, as CR-020 did it |
| 12, 13, story U-086 | T-2 to T-4 | Taken as exact edits that carry their date; worded so that they are true before and after BUG-049 closes |
| 14, the bug record | W-1, W-2 | Taken; its AC-5 names this record |
| "Edits that wait for the close" | Z-1 to Z-4 | Taken; Z-5 and Z-6 for the two designs |
| — | A-8 | Added: a call that a time limit ends is a failed attempt under INV-3. And one sentence against a confusion: the 300 s for an answer are not the 300 s cap of INV-3 |
| — | C-2, C-3, C-11, C-12, C-13 | Added: the boundary diagram (finding 6), the list of call sites ("derived from the verified engine call sites, not invented" is untrue of `close()`), Error Handling, the example, the one-line note |
| — | D-3; F-1, F-2; V-1, V-2 | Added: the design's sentence on cancellation; the version note of DES-MODERNIZATION-014; the notes on the next free version in CR-005 and CR-006 |

### CNTR-MODERNIZATION-004, edits A-1 to A-12

**A-1. [CNTR-004] `:17-18` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-020
id: CNTR-MODERNIZATION-004
~~~
New:
~~~text
  - CR-020
  - CR-023
id: CNTR-MODERNIZATION-004
~~~

**A-2. [CNTR-004] `:309` — Versioning, Current version**
Old:
~~~text
- **Current version:** v6 (amended in place by CR-020, 2026-12-24).
~~~
New:
~~~text
- **Current version:** v7 (amended in place by CR-023, 2026-12-25). v7 is non-breaking for consumers: it changes no operation, no signature, no `BackupType` value, no `SchedulerState` variant and no invariant, so no consumer migration is required. That the worker closes the mail transport of a cancelled backup, so that a run whose thread waits for the mail server in a read or a TLS handshake gives its turn back (Rule 9), and that a `MailException` in a cancelled backup is part of the cancellation (Error Handling), is new behaviour, gated by its tests, which show the first for a read (Changelog, v7, items 1 and 2). `status` remains `approved`.
- **Previous version:** v6 (amended in place by CR-020, 2026-12-24).
~~~

**A-3. [CNTR-004] `:310` — Versioning, the bullet of v5**
Old:
~~~text
- **Previous version:** v5 (amended in place by CR-018, 2026-12-22).
~~~
New:
~~~text
- **Version before that:** v5 (amended in place by CR-018, 2026-12-22).
~~~

**A-4. [CNTR-004] `:311` — Versioning, the bullet of v4**
Old:
~~~text
- **Version before that:** v4 (amended in place by CR-017, 2026-11-21;
~~~
New:
~~~text
- **Earlier versions:** v4 (amended in place by CR-017, 2026-11-21;
~~~

**A-5. [CNTR-004] `:311-315` — The list of open code, and the changelog entry of v7**
Old:
~~~text
(Changelog, v4, item 2); no invariant's clause changes. `status` remains `approved`.

### Changelog

- **v6 — 2026-12-24 (CR-020;
~~~
New:
~~~text
(Changelog, v4, item 2); no invariant's clause changes. `status` remains `approved`.

> **Code not yet at v7 (CR-023).** v7 states the target. Until the work item named in an item is done, the code differs as the item says; the orchestrator deletes the item when that work item closes. The items K-1 to K-5 of the lists for v4 to v6 are done (stories U-076, U-077, U-081, U-083 and U-086).
> - **K-6, until bug record BUG-049 is done:** nothing closes a mail transport, neither when a run's job is cancelled nor at the end of a run. A backup whose thread is blocked in a call of the mail transport keeps its turn until that call returns by itself or the process ends, whatever cancelled the run, and every later backup waits meanwhile. The mail transport sets no limit for the server's answer to a command (CNTR-MODERNIZATION-007, its note of open code). A `MailException` in a cancelled backup keeps its mapping: the run returns a retry, or a failure from attempt 4 on and in the second pass after a refused login. Affected here: in Rule 9 the part "Giving the turn back", its accepted limits (2) to (5) and the 300 s named before limit (6); the sentences on a blocked thread in Rule 7; in Error Handling the exception for a `MailException` in a cancelled backup and the sentences on the mail transport's time limits. The accepted limits (1), (6), (9) and (10) of Rule 9 describe the code as it is; (7) and (8) are ways past a limit that the code does not have yet.

### Changelog

- **v7 — 2026-12-25 (CR-023; bug record BUG-049; the product owner's decision PO-S of 2026-12-24, decision appendix Record 84, that BUG-049 is fixed in this sprint before story U-073; the orchestrator's rulings 208 to 211 on the scope concerns of BUG-049's plan and of CR-023 and on its review).** Non-breaking for consumers: no operation, signature, `BackupType` value, `SchedulerState` variant or invariant changes. 1. **A cancelled backup closes its mail transports (Rule 9).** When a run's job is cancelled, the worker closes the run's mail transports (CNTR-MODERNIZATION-007 v4, its Rule 7); a thread that waits for the mail server in a read or a TLS handshake ends, and the turn is free within 5 s. The accepted limit of v6, which named no bound, gives way to ten accepted limits, each stated. At a cancel: a write that is blocked on an encrypted connection (not ended, as before v7), a connect in flight (30 s), a host-name lookup, the adapter's pause after it has created a folder (8 s). At the end of a run: a close that waits. Without a cancel, three ways past the mail transport's time limits: a write that the server does not take, a read under way on an encrypted or a compressed connection, a go-ahead that the server repeats. And: a call outside the mail transport (no bound), and a stop by the system that does not reach a `MANUAL` run in the foreground. Where a limit ends only with the process, the rule names the owner's remedy. The changed behaviour is intended and is gated by the tests of the row "A cancelled backup that waits in a read gives its turn back" in DES-MODERNIZATION-005 §Design Validation. 2. **A `MailException` in a cancelled backup (Error Handling).** Caught in the run's work with its mail transport while the job is cancelled, it ends the run as a cancellation and not as a retry or a failure. Not a break: WorkManager does not apply the `Result` of a stopped run; the worker's own report and its log now agree with "Cancellation is terminal, not failure". A restore keeps the mapping. 3. **A call that the mail transport's time limits end is a failed attempt** (Error Handling, first bullet): a retry under INV-3, whose rule and values are unchanged. 4. **Rule 7** says what a cancel does to a thread that is blocked in a call. 5. Frontmatter: `CR-023` in `change_records`. 6. The code reaches items 1 to 4 with bug record BUG-049; until then the list of open code above says how it differs.
- **v6 — 2026-12-24 (CR-020;
~~~

**A-6. [CNTR-004] `:344` — Rule 7: a thread that is blocked in a call**
Old:
~~~text
The same holds for `cancelRegular()` and `cancelAll()`. `cancelWaitingAutomatic()` is the exception on purpose:
~~~
New:
~~~text
The same holds for `cancelRegular()` and `cancelAll()`. A thread that is blocked in a call reaches no suspension point. The worker therefore closes a backup's mail transports when the run's job is cancelled, whatever cancelled it: a call that waits for the mail server in a read or a TLS handshake then ends, and the run unwinds. A write that is blocked on an encrypted connection does not end, nor does a call outside the mail transport: such a run unwinds only when its call returns (Rule 9, "Giving the turn back" and its accepted limits; v7, CR-023). A restore's transport is not closed at a cancel (CNTR-MODERNIZATION-007, its Rule 7): a cancelled restore unwinds when its call returns. `cancelWaitingAutomatic()` is the exception on purpose:
~~~

**A-7. [CNTR-004] `:346` — Rule 9: giving the turn back, and the accepted limits that remain**
Old:
~~~text
A run that is cancelled or stopped after its turn has come counts as busy until it has returned. Accepted limit: while a call of such a run is blocked, later backups wait (ruling 182). A restore neither waits nor is waited for; `SKIP` likewise.
~~~
New:
~~~text
A run that is cancelled or stopped after its turn has come counts as busy until it has returned. **Giving the turn back (v7, CR-023; bug record BUG-049; rulings 208 to 211).** When the job of such a run is cancelled (by "Stop" on the screen, by a `REPLACE`, by `cancel(jobKind)`, `cancelRegular()` or `cancelAll()`, or by a stop of the system that reaches the run), the worker MUST close every mail transport on which the run has called an operation, at once (CNTR-MODERNIZATION-007 v4, its Rule 7; from a thread of its own, because the close can wait and the thread that cancels must not). A thread of the run that waits in a read or in a TLS handshake on a mail connection, or in a write on an unencrypted one, then gets an error; the run ends as a cancellation (Error Handling), and its turn is free within 5 s of the cancel. What this rests on: a test of the app shows it for a read on an unencrypted connection to the loopback address. A probe outside the app saw a read and a handshake end within milliseconds of the close on a connection that was encrypted from the start (not on one encrypted after STARTTLS), with the desktop Java runtime's TLS and with one of the two kinds of socket of Conscrypt's desktop build, and a write on an unencrypted connection likewise. Nothing was run on Android. **Accepted limits (rulings 208 to 211; they take the place of the limit of v6, which said only that later backups wait while a call is blocked and named no bound; the limits (1) to (8) stand, with the same numbers, as the known gaps of CNTR-MODERNIZATION-007's Rule 7).** In these cases the turn stays taken for longer, and later backups wait meanwhile; they are delayed, not lost. At a cancel: (1) A write that is blocked on an encrypted connection, which is the app's default. The close does not end it, and the thread that closes stays blocked in the close as well. The turn stays taken until the write ends by itself: after a plain network fault when the operating system gives the connection up; with a peer that keeps the connection alive without reading, not before the process ends. For this case a cancel frees nothing, as before v7 (seen in the probe on desktop TLS; not run on Android). (2) A TCP connect in flight is not interrupted. It ends within the 30 s that the mail transport allows for connecting, and the turn is free then. (3) A host-name lookup before the connect is not interrupted either and has no limit of the app's: the resolver's own time, and then up to the 30 s. (4) A thread in the adapter's pause between two tries to open a folder it has just created: up to 8 s. At the end of a run: (5) The worker also closes the run's transports when its work has ended, on the run's own thread and before the turn is given back. A close that waits there keeps the turn, and no cancel ends it. A transport closes its connections one after the other, so at a cancel too a close that waits holds back the closes behind it. (In the probe an idle encrypted connection closed within a millisecond; a close whose closing alert cannot be written was not run; nothing on Android.) Without a cancel a run keeps its turn while it works. If it waits for the mail server, only the mail transport's time limits end its call (CNTR-MODERNIZATION-007, its Rule 7): 30 s for the TCP connect, 120 s of silence in a read from the socket, and 300 s after which no read of the server's answer begins. They do not end: (6) a write that the server does not take, which has no time limit; (7) a read under way on an encrypted or a compressed connection, which lasts until a whole TLS record has arrived (for the first read: until the handshake has ended) or, on a compressed connection, until the stream can give out data, however slowly; (8) an upload whose go-ahead the server repeats. A cancel ends (7) and (8), and (6) on an unencrypted connection only; otherwise such a run keeps the turn until the operating system gives the connection up or the process ends. Outside the mail transport: (9) A call of the token refresh, the calendar, the contacts or the phone's message providers. A cancel closes nothing there and the app sets no limit: the turn stays taken until the call returns or the process ends. (10) A stop by the system does not reach a `MANUAL` run in the foreground: WorkManager ignores it (read in 2.9.1). Such a run is cancelled only by "Stop" on the screen or by a `REPLACE`. Every other run is an ordinary job; a stop by the system, when it comes, cancels it and so closes its transports. **The owner's remedy:** where a limit ends only with the process, it is to end the app (force stop) and to back up again. Nothing in the app does it, and an automatic backup that waits tells nobody. A restore neither waits nor is waited for; `SKIP` likewise.
~~~

**A-8. [CNTR-004] `:350` — Error Handling, "Worker failure": a call that a time limit ends**
Old:
~~~text
For periodic work WorkManager does not record `FAILED`; the work waits for its next period.
- **No silent swallowing across the port
~~~
New:
~~~text
For periodic work WorkManager does not record `FAILED`; the work waits for its next period. A `MailException` that the mail transport throws because one of its time limits has ended a call (CNTR-MODERNIZATION-007 v4, its Rule 7) is a mail failure like any other, in a backup and in a restore: the run asks for a retry at attempts 0 to 3 and returns `Result.failure()` from attempt 4 on (INV-3); in a backup's second pass after a refused login it fails at once, as every mail failure there does. A restore's import of a message body does not throw at a limit, and the restore is then not tried again (CNTR-MODERNIZATION-007, its Rule 7). Between two attempts the turn of Rule 9 is free. The 300 s that the transport allows for the server's answer are not the 300s cap of INV-3; the two figures only happen to be equal (v7, CR-023).
- **No silent swallowing across the port
~~~

**A-9. [CNTR-004] `:354` — Error Handling, "What the worker does when its job is cancelled": a `MailException` in a cancelled backup**
Old:
~~~text
An exception that is caught by its own type before that (`MailException`, `RequiresLoginException`, in a backup also `SecurityException`) keeps its mapping, and a run that meets no further cancellation check may finish normally; WorkManager does not apply the `Result` of a stopped run.
~~~
New:
~~~text
An exception that is caught by its own type before that keeps its mapping (`RequiresLoginException`; a refused XOAUTH2 login, `XOAuth2FailedException`, although it is a `MailException` by type, and a failed token refresh; in a backup also `SecurityException`; in a restore every `MailException`), with one exception in a backup (v7, CR-023; bug record BUG-049; rulings 208, 209 and 211): a `MailException` that reaches the catch of `MailException` in the run's work with its mail transport (the fetch, the conversion and the upload; the second pass after a refused login included) while the run's job is cancelled ends the run as a cancellation too, after one warning that names it. Closing the transport at the cancel (Rule 9) produces such an exception; the run is then neither a mail failure nor a retry, and it does not meet the cap of INV-3. A `MailException` that is thrown in a backup before that work (no backup type is enabled, or the transport cannot be created) keeps its mapping. A run that meets no further cancellation check may finish normally; WorkManager does not apply the `Result` of a stopped run.
~~~

**A-10. [CNTR-004] `:483` — Notes, Status bullet**
Old:
~~~text
- **Status:** approved (v6 amended in place by CR-020;
~~~
New:
~~~text
- **Status:** approved (v7 amended in place by CR-023; v6 amended in place by CR-020;
~~~

**A-11. [CNTR-004] `:484` — Notes, Port javadoc**
Old:
~~~text
so the javadoc keeps version 5 until the port is next edited.
- **Amended 2026-11-21 by CR-015 (v3):**
~~~
New:
~~~text
so the javadoc keeps version 5 until the port is next edited. v7 changes no operation either, and bug record BUG-049 does not edit that file.
- **Amended 2026-11-21 by CR-015 (v3):**
~~~

**A-12. [CNTR-004] `:488` — Notes, a new last bullet (the old text stays)**
Old:
~~~text
what "immediate" means (Rules 3 and 8). See the Changelog, v6.
~~~
New:
~~~text
what "immediate" means (Rules 3 and 8). See the Changelog, v6.
- **Amended 2026-12-25 by CR-023 (v7):** when a backup's job is cancelled, the worker closes the run's mail transports, so that a run whose thread waits for the mail server in a read or a TLS handshake gives its turn back within 5 s; ten accepted limits are stated one by one, among them that a cancel does not end a write that is blocked on an encrypted connection, and with them the owner's remedy (Rule 9); a `MailException` in a cancelled backup is part of the cancellation, and a call that the mail transport's time limits end is a failed attempt under INV-3 (Error Handling); what a cancel does to a thread that is blocked in a call (Rule 7). See the Changelog, v7.
~~~

### CNTR-MODERNIZATION-007, edits C-1 to C-13

**C-1. [CNTR-007] `:13-14` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-021
id: CNTR-MODERNIZATION-007
~~~
New:
~~~text
  - CR-021
  - CR-023
id: CNTR-MODERNIZATION-007
~~~

**C-2. [CNTR-007] `:49-50` — Boundary diagram: which worker ends with which operation**
Old:
~~~text
  │ BackupTask   : openFolder → appendMessages → close                  │
  │ RestoreTask  : openFolder → getMessages → fetch → close             │
~~~
New:
~~~text
  │ BackupTask   : openFolder → appendMessages → closeFolders → close   │
  │ RestoreTask  : openFolder → getMessages → fetch → closeFolders      │
~~~

**C-3. [CNTR-007] `:94` — The list of call sites: `close()` has none**
Old:
~~~text
`RestoreTask.java:153`).

```
Interface: MailTransport
~~~
New:
~~~text
`RestoreTask.java:153`). `close()` (v4, CR-023) has no legacy call site: it is new with bug record BUG-049 (Rule 7).

```
Interface: MailTransport
~~~

**C-4. [CNTR-007] `:134-136` — The interface: the operation `close()`**
Old:
~~~text
  - closeFolders(): void
        // replaces store.closeFolders() (BackupImapStore.java:77). No throw — current impl
        // swallows per-folder close errors (BackupImapStore.java:80-84); preserved.
```
~~~
New:
~~~text
  - closeFolders(): void
        // replaces store.closeFolders() (BackupImapStore.java:77). No throw — current impl
        // swallows per-folder close errors (BackupImapStore.java:80-84); preserved.

  - close(): void
        // NEW in v4 (CR-023; bug record BUG-049); replaces no legacy call. Ends this transport's
        // use of the network: every connection it has made is closed, and none is opened
        // afterwards. No throw; from any thread; more than once; it can wait. Has a default that
        // does nothing; an implementation that makes connections overrides it (Validation Rule 7).
```
~~~

**C-5. [CNTR-007] `:324` — Versioning, Current version**
Old:
~~~text
- **Current version:** v3 (amended in place by CR-021, 2026-12-24).
~~~
New:
~~~text
- **Current version:** v4 (amended in place by CR-023, 2026-12-25). v4 adds one operation, `close()`, and one rule on closing a transport and on the time limits of a call (Rule 7). The policy below calls a new port operation breaking for the engine. No implementation and no caller has to change: the operation has a default that does nothing, so every implementation of the port, the test doubles included, compiles as it is, and its one caller is `BackupWorker`, with bug record BUG-049. New for the producer and for the engine are the duties of Rule 7; new for every caller is the limit of 300 s for the server's answer. `status` remains `approved`.
- **Previous version:** v3 (amended in place by CR-021, 2026-12-24).
~~~

**C-6. [CNTR-007] `:325` — Versioning, the bullet of v2**
Old:
~~~text
- **Previous version:** v2 (amended in place by DES-MODERNIZATION-012 / REQ-MODERNIZATION-012; v1 introduced
~~~
New:
~~~text
- **Version before that:** v2 (amended in place by DES-MODERNIZATION-012 / REQ-MODERNIZATION-012; v1 introduced
~~~

**C-7. [CNTR-007] `:327-329` — The note of open code, and the changelog entry of v4**
Old:
~~~text
### Changelog

- **v3 — 2026-12-24 (CR-021;
~~~
New:
~~~text
> **Code not yet at v4 (CR-023), until bug record BUG-049 is done.** v4 states the target. The code differs in two points. (1) The port has no operation `close()`, and nothing closes a transport's connections: `closeFolders()` hands each folder's connection back to the pool, and the pooled connections stay logged in until the server drops them (two of the three connections of an ordinary backup run, by the probe in BUG-049's plan). A cancel does not end a call that waits for the server. (2) The server's answer has no time limit: each single read has its 120 s, and a server that sends a byte before each 120 s is up keeps a call without end. Affected here: the operation `close()` and the places that name it (the boundary diagram, the list of call sites, Error Handling, the comment in the backup example), Rule 7, and the bracket in Rule 6's accepted limit "a message can be uploaded twice". The orchestrator deletes this note when BUG-049 closes.

### Changelog

- **v4 — 2026-12-25 (CR-023; bug record BUG-049; the product owner's decision PO-S of 2026-12-24, decision appendix Record 84, that BUG-049 is fixed in this sprint before story U-073; the orchestrator's rulings 208 to 211 on the scope concerns of BUG-049's plan and of CR-023 and on its review).**
  1. **New operation `close()`,** with a default that does nothing. It ends a transport's use of the network. The port in the code has one more operation, `importMessageBody`, which this contract still does not list (CR-021).
  2. **New Rule 7:** what `close()` does, also to a call in flight; who closes, and that a restore does not; the time limits of a call, among them a new limit of 300 s for the server's answer, counted from the last byte the transport has sent; what a restore does when a limit ends a call; eight known gaps, which are the accepted limits (1) to (8) of CNTR-MODERNIZATION-004's Rule 9, among them that a close does not end a write that is blocked on an encrypted connection. A change of the mail library must preserve the rule (Backward compatibility).
  3. **Rule 6 is unchanged.** Its accepted limit "a message can be uploaded twice" names the two new ways in which a call can be cut: before the `OK` is read, or in the search for the new message's id after it.
  4. Consequences in the boundary diagram, in the list of call sites, in Error Handling and in the backup example.
  5. **Frontmatter:** `CR-023` in `change_records`.
  6. The code reaches items 1 and 2 with bug record BUG-049; until then the note above says how it differs.
- **v3 — 2026-12-24 (CR-021;
~~~

**C-8. [CNTR-007] `:353` — Backward compatibility: what a change of the mechanism must preserve**
Old:
~~~text
exception mapping and the confirmed append (Rule 6) are preserved.
~~~
New:
~~~text
exception mapping, the confirmed append (Rule 6) and the closing of a transport with the time limits of a call (Rule 7) are preserved.
~~~

**C-9. [CNTR-007] `:395-397` — Rule 6, "a message can be uploaded twice": the two new ways**
Old:
~~~text
has stored some or all of its messages: the connection fails before the `OK` is read; the
     search for the new message's id fails after the `OK`; a later message of the same call is
     refused. A later backup can then upload them again.
~~~
New:
~~~text
has stored some or all of its messages: the connection fails before the `OK` is read; the
     search for the new message's id fails after the `OK` (a close by the app and the time limit
     for the server's answer are two more ways to these two: Rule 7); a later message of the
     same call is refused. A later backup can then upload them again.
~~~

**C-10. [CNTR-007] `:411-413` — New Rule 7 after Rule 6**
Old:
~~~text
     same in date, address and text (BUG-051, plan, SC-2).

## Error Handling
~~~
New:
~~~text
     same in date, address and text (BUG-051, plan, SC-2).
7. **Closing a transport, and the time limits of a call (v4, CR-023; bug record BUG-049; rulings
   208 to 211).** The rule holds for a backup and a restore alike, except where it names one of
   them.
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
   - **The time limits of a call.** 30 s for the TCP connect, for all addresses and tries of
     one connection together. The TLS handshake has no limit of its own: it runs inside the
     first read of the connection's stream, and known gap 7 holds for it. 120 s of silence for
     each single read from the socket. New in v4, 300 s for the server's answer: no read of the
     connection's stream begins later than 300 s after the last byte the transport has sent on
     that connection (for the server's greeting: after the connection's streams were set up). A
     read that began in time is not cut off. On a connection that is neither encrypted nor
     compressed it is one read from the socket and can last its 120 s more, so a call never
     waits for the server longer than 420 s after the transport's last byte, whatever the
     server sends meanwhile. On an encrypted or a compressed connection the 420 s do not hold
     (known gap 7). The limit counts from the transport's last byte and is no total for a
     command or an operation, because everything the transport sends starts the 300 s anew. The
     upload of a message's text is therefore no answer, and the limit bounds neither the size
     of a message nor the time its upload takes; an upload has two answers, the go-ahead and
     the final reply. An answer that needs more than 300 s to arrive is cut off, however
     steadily it comes. By the reckoning of BUG-049's plan the largest answer is the list of a
     very large folder in a restore; over a link slow enough for it to take more than 300 s,
     that restore fails at each attempt.
   - **A call that a limit ends** fails as after any other I/O error. The operations that can
     throw do so with a `MailException`; a backup, and a restore whose check of the settings,
     opening of a folder or list of messages is ended, is then tried again and at last fails
     (CNTR-MODERNIZATION-004, Error Handling). The restore's import of one message body
     (`importMessageBody` in the code, which this contract does not list yet: CR-021) does not
     throw: it reports that message as failed. The library has then closed that folder and
     nothing opens it again, so no later message of the same folder is fetched: each fails.
     Before it fails, the library asks the server once more on another connection of the
     transport (a `NOOP` on a pooled one, or a new connection). With a server that answers,
     this is at once (seen in a probe); with one that does not, each later message waits for
     it again: for the reply to the `NOOP`, or for a new connection, with the time limits above
     and their known gaps 3 and 7 (read, not run). Messages of the other kind go on, and the
     restore ends as a success with a smaller count (rulings 209 and 211).
   - **Known gaps (rulings 208 to 211).** They are the accepted limits (1) to (8) of
     CNTR-MODERNIZATION-004's Rule 9, with the same numbers. That rule's limits (9) and (10) (a
     call outside the mail transport; who can cancel a run) are not this contract's. A close
     does not end, or not at once, the calls of 1 to 4, and 5 is the close itself; no time
     limit ends those of 6 to 8.
   - **Known gap 1: a write that is blocked on an encrypted connection** (TLS from the start,
     or after STARTTLS; the app's default). The transport holds only the TLS socket, and the
     close of a TLS socket waits for a thread that is blocked in a write on it. So a close does
     not end such a write, and `close()` itself does not return, until the write ends by
     itself: when the operating system gives the connection up; while the peer acknowledges
     without reading, not at all.
   - **Known gap 2: a TCP connect in flight** is not interrupted. It ends by itself within the
     30 s for connecting, and the call throws then.
   - **Known gap 3: a host-name lookup** is not interrupted either and has no limit of the
     transport's; the connect follows it.
   - **Known gap 4: the adapter's pause** between two tries to open a folder it has just
     created (the pauses are 1, 2, 4, 8 and 8 s): the call throws at its next try.
   - **Known gap 5: a close that waits.** A transport closes its connections one after the
     other, on the thread that called `close()`. A close that waits holds back the closes
     behind it; at a cancel the connection on which another thread waits in a read can be among
     them. At the end of a backup the engine closes on the run's own thread, and nothing ends a
     close that waits there. Seen in a probe: an idle encrypted connection closed within a
     millisecond although its peer never answered the closing alert. A close whose closing
     alert cannot be written was not run.
   - **Known gap 6: a write that the server does not take** has no time limit. A close ends it
     on an unencrypted connection only (known gap 1).
   - **Known gap 7: a read under way on an encrypted or a compressed connection.** There one
     read of the connection's stream can take many reads from the socket, each with its own
     120 s: until a whole TLS record has arrived, and for the first read until the handshake
     has ended; on a compressed connection until the stream can give out data. A server, or
     somebody on the network path who only delays the genuine bytes, can let them arrive a byte
     at a time and so keep that one read, and the call, far beyond the 420 s. No time limit
     ends it; a close does. The app asks for no compression; the library compresses all the
     same when the system reports no active network and the server offers it (read, not run).
   - **Known gap 8: a go-ahead that is repeated.** During an upload the vendored library sends
     the message's text each time the server asks for it with a continuation request, and what
     it sends starts the 300 s anew. A server that answers each text with another go-ahead
     instead of the final reply keeps one `appendMessages` call going without end. Only the
     server can do it; on an unencrypted connection also somebody on the network path. No time
     limit ends it; a close does.
   - **Rule 6 stands.** An `appendMessages` call that a close or a time limit ends throws and
     returns no date, and the caller records nothing for that call. The cut can fall before the
     final `OK` of a message is read, or after it: in the search for the new message's id, or
     at a later message of the same call. In the first case the server may have stored the
     message, in the others it has. A later backup then uploads it again (Rule 6, "a message
     can be uploaded twice").
   - **Implementations.** An implementation that makes no connection may keep the default
     `close()`, which does nothing. One that makes connections MUST override it: the default
     does not meet this rule for it. A change of the mail library must preserve this rule
     (Backward compatibility): its adapter must close every connection from another thread,
     refuse new ones, and bound the server's answer.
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

## Error Handling
~~~

**C-11. [CNTR-007] `:425` — Error Handling: `close()` does not throw**
Old:
~~~text
(`BackupTask.java:299-301`, `RestoreTask.java:152-154`) keep their current semantics.

## Example Payloads
~~~
New:
~~~text
(`BackupTask.java:299-301`, `RestoreTask.java:152-154`) keep their current semantics.
`close()` does not throw either. A call that `close()` or a time limit of Rule 7 ends throws a
`MailException`, as after any other I/O error (v4, CR-023; the one operation that does not
throw is named there).

## Example Payloads
~~~

**C-12. [CNTR-007] `:451-453` — Example, backup write path: who calls `close()`**
Old:
~~~text
} finally {
    transport.closeFolders();
}
```
~~~
New:
~~~text
} finally {
    transport.closeFolders();
}
// The worker that created the transport also calls transport.close(): when the run's work has
// ended, and at once, from a thread of its own, when the run is cancelled (Rule 7; v4, CR-023).
```
~~~

**C-13. [CNTR-007] `:522` — Notes, the one-line note**
Old:
~~~text
value and Rule 6). Status: approved.
~~~
New:
~~~text
value and Rule 6); v4 amended in place per CR-023 (the operation `close()` and Rule 7). Status: approved.
~~~

### DES-MODERNIZATION-005, edits D-1 to D-5

They belong in this record, now, for the reasons CR-020 gave for its edits of this design: the contract's changelog says that the new behaviour is gated by tests listed here (A-5), so the row has to exist when the contract says so; and "Added by bug record BUG-049" is true before and after the build.

**D-1. [DES-005] `:19-20` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-020
type: ''
~~~
New:
~~~text
  - CR-020
  - CR-023
type: ''
~~~

**D-2. [DES-005] `:389` — Design Validation, a new row after the row on Rule 9**
Old:
~~~text
A run that had to wait returns its own result, also at attempt 4 and later. Added by story U-086 (its AC-1 to AC-9), which records which of them fail before the change. |

### Public broadcast contract
~~~
New:
~~~text
A run that had to wait returns its own result, also at attempt 4 and later. Added by story U-086 (its AC-1 to AC-9), which records which of them fail before the change. |
| **A cancelled backup that waits in a read gives its turn back; the server's answer has a time limit (CNTR-MODERNIZATION-004 v7, Rule 9 and Error Handling; CNTR-MODERNIZATION-007 v4, its Rule 7; CR-023)** | Through the real adapter and mail library, against a scripted server on the loopback address: a backup that is cancelled while its thread waits in a read for the server's reply to an upload ends as a cancellation within 5 s, with one warning that names the I/O error and no line "MailException — retrying"; the watermark and the look-back record are as before, and the next backup in line, which had waited, uploads the message. A backup that is cancelled in its second pass after a refused login ends as a cancellation too, and its second transport is closed (shown with transport doubles). After a backup, also one whose upload the server refused, no connection of the run is open. A transport that was closed opens no connection, and its calls fail at once. A server that goes on sending whole lines and never ends its answer makes the upload fail at the limit for the answer, as a retry, and the next backup uploads the message (with the limit set to half a second; the figure of 300 s is read in the code). An answer that comes in time is not cut off, although the upload as a whole takes longer than the limit. Added by bug record BUG-049 (its AC-1 to AC-4), which records which of them fail before the change. Not shown by a test of the app: anything on an encrypted connection, a blocked write, a connect in flight, anything on a device. Seen only in probes outside the app, on desktop TLS: a close ends a read and a handshake on a connection that was encrypted from the start, and does not end a blocked write there (CNTR-MODERNIZATION-007, its Rule 7, "What was shown" and known gap 1). |

### Public broadcast contract
~~~

**D-3. [DES-005] `:480` — Binding invariants, cancellation: the transport is closed**
Old:
~~~text
if auto backup is off then (v6, Rule 4b; CR-020). A cancelled run reports a cancellation, not a failure. A stop
~~~
New:
~~~text
if auto backup is off then (v6, Rule 4b; CR-020). A cancelled run reports a cancellation, not a failure. When a backup's job is cancelled, the worker closes its mail transport, so that a thread which waits for the mail server in a read or a TLS handshake ends and the turn is given back; a write that is blocked on an encrypted connection does not end (an accepted limit); a mail error that the close produces is part of the cancellation (CNTR-MODERNIZATION-004 v7, Rule 9 and Error Handling; CR-023). A stop
~~~

**D-4. [DES-005] `:523` — Risks table, the row on a blocked call**
Old:
~~~text
| A backup that is blocked in an upload keeps every later backup waiting until its call returns, also after a cancel (Rule 9) | Low | Accepted (ruling 182): the later backups are delayed, not lost. A time limit on writes in the mail transport would be a story of its own (CR-020) |
~~~
New:
~~~text
| A backup whose thread is blocked in a call keeps every later backup waiting until that call returns (Rule 9) | Low | From bug record BUG-049 on (CNTR-MODERNIZATION-004 v7; CNTR-MODERNIZATION-007 v4, its Rule 7; CR-023), which takes the place of the limit that ruling 182 accepted: a cancel closes the run's mail transport; a thread that waits for the mail server in a read or a TLS handshake returns, and the turn is free within 5 s. What stays, accepted by rulings 208 to 211 and numbered in Rule 9: a cancel does not end a write that is blocked on an encrypted connection, which is the app's default (the turn then stays taken until the operating system gives the connection up or the process ends, as before); a connection that is being opened (the 30 s for connecting, and a host-name lookup before them); the adapter's pause after it has created a folder (8 s); a close that waits at the end of a run, which nothing ends (not seen: in the probe an idle encrypted connection closed within a millisecond); a call outside the mail transport (no bound). Where a limit ends only with the process, the owner's remedy is to force-stop the app and to back up again. Without a cancel only the mail transport's time limits end the call, among them, new, 300 s for the server's answer; a write that the server does not take, a read under way on an encrypted or a compressed connection and a go-ahead that the server repeats are not bounded. The later backups are delayed, not lost |
~~~

**D-5. [DES-005] `:544` — Notes, a new last paragraph (the old text stays)**
Old:
~~~text
Story U-086 brings the code there. No operation, constraint or policy of this design changes.
~~~
New:
~~~text
Story U-086 brings the code there. No operation, constraint or policy of this design changes.

Amended 2026-12-25 by CR-023 (CNTR-MODERNIZATION-004 v7, CNTR-MODERNIZATION-007 v4): a cancelled backup closes its mail transport and, if its thread waits in a read or a TLS handshake, gives its turn back; a mail error in a cancelled backup is part of the cancellation; the mail server's answer has a time limit; what stays is stated as accepted limits (a validation row, cancellation in the binding invariants, the risk row on a blocked call). Bug record BUG-049 brings the code there; until it is done the notes of open code in the two contracts say how the code differs. No operation of the scheduler port and no constraint or policy of this design changes.
~~~

### DES-MODERNIZATION-009, edits E-1 and E-2

**E-1. [DES-009] `:16-17` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-021
type: ''
~~~
New:
~~~text
  - CR-021
  - CR-023
type: ''
~~~

**E-2. [DES-009] `:151` — The table of port operations: `closeFolders()` and `close()` are two**
Old:
~~~text
| `closeFolders()` / `close()` | `store.closeFolders()` (`BackupTask.java:99`) | none |
~~~
New:
~~~text
| `closeFolders()` | `store.closeFolders()` (`BackupTask.java:99`) | none |
| `close()` | no legacy call: new with bug record BUG-049. Ends the transport's use of the network: every connection it has made is closed, also one that another thread uses, and none is opened afterwards. It can wait: the close of an encrypted connection does not return while another thread's write on it is blocked | none; does not throw; has a default that does nothing, which the k-9 adapter overrides (CNTR-MODERNIZATION-007 v4, Rule 7; CR-023). Not in the code until BUG-049 is done |
~~~

### DES-MODERNIZATION-014, edits F-1 and F-2

The note of CR-020 at the head of this design says that story S4 (U-073) relies on v6 of CNTR-MODERNIZATION-004. Without F-2 the design would send U-073 to a version that is no longer the current one. The new note names no fixed version, because the change records of stories U-088 and U-089 change the contract again before S4 starts.

**F-1. [DES-014] `:39-40` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-022
type: ''
~~~
New:
~~~text
  - CR-022
  - CR-023
type: ''
~~~

**F-2. [DES-014] `:78-80` — A dated note after the CR-022 note**
Old:
~~~text
> read. The condition itself, the outcomes and the beginnings of the three log lines are the same.

## Overview
~~~
New:
~~~text
> read. The condition itself, the outcomes and the beginnings of the three log lines are the same.

> Note added 2026-12-25 by CR-023 (no decision of this design changes). CNTR-MODERNIZATION-004 is at v7 (a
> cancelled backup closes its mail transport, Rule 9, with the accepted limits stated there) and
> CNTR-MODERNIZATION-007 at v4 (the operation `close()` and its Rule 7). Where story S4 relies on
> CNTR-MODERNIZATION-004, the version that is current when S4 starts is meant: the work items before it in
> the sprint are expected to change that contract again.

## Overview
~~~

### Story U-086 (done), edits T-1 to T-4

The story is `done`. Its criteria, facts and scope concerns are records of their time and stay. Three sentences are corrected by exact edits that carry their date, because the bug record's AC-5 asks for limit 1 by name and the story's own closing note promises it. Each is worded so that it is true before and after BUG-049 closes. Fact F-12 ("120 s for each read") is right and stays; the row SC-6 of the story's table is the question as it was put, and stays.

**T-1. [U-086] `:19-21` — Frontmatter, `change_records`**
Old:
~~~text
change_records:
  - CR-020
related_items:
~~~
New:
~~~text
change_records:
  - CR-020
  - CR-023
related_items:
~~~

**T-2. [U-086] `:258` — Stated limits, 1: the correction**
Old:
~~~text
The lock lives in memory only, so it goes with the process. SC-6.
2. **Waiting is running, for Android.**
~~~
New:
~~~text
The lock lives in memory only, so it goes with the process. SC-6. **Corrected on 2026-12-25 by change record CR-023 (bug record BUG-049, its AC-5).** As this story was built, the second sentence was too favourable. The 120 s of F-12 hold for each single read from a connection, not for a call: a server that sent a byte before each 120 s was up kept a call, and with it the lock, without end. And a cancel did not end a blocked call, so the lock stayed taken until the call returned by itself or the process ended, and a backup started later no longer ran beside the blocked one, as it had before this story. From the close of bug record BUG-049 on, the worker closes a run's mail transport when the run is cancelled: a thread that waits for the mail server in a read or a TLS handshake returns, and the lock is free within 5 s. Not within the 5 s: a TCP connect in flight ends within its 30 s, a host-name lookup before it has the resolver's own time on top, and the adapter's pause after it has created a folder lasts up to 8 s; and a close that waits would hold the lock too (CNTR-MODERNIZATION-004, Rule 9, limit (5); none was seen). A write still has no limit, and on an encrypted connection, which is the app's default, a cancel does not end a blocked write either: for that case the first sentence of this limit holds as it stands. The server's answer then has a limit of 300 s, with the known gaps that Rule 7 of CNTR-MODERNIZATION-007 names; the token refresh, the calendar, the contacts and the provider are as stated above. The rule and its accepted limits stand in CNTR-MODERNIZATION-004 (version 7, Rule 9) and CNTR-MODERNIZATION-007 (version 4, Rule 7). Where they and this limit differ, they govern.
2. **Waiting is running, for Android.**
~~~

**T-3. [U-086] `:367` — The note on SC-6's ruling: a pointer**
Old:
~~~text
a known limit of this story. A time limit on writes in the mail transport would be a story of its own.
- **The restore (the product owner, 2026-12-24, PO-P):
~~~
New:
~~~text
a known limit of this story. A time limit on writes in the mail transport would be a story of its own. (Added on 2026-12-25 by CR-023: bug record BUG-049 cures the cancel for a thread that waits in a read or a TLS handshake, and gives the server's answer a limit (rulings 208 to 210). A write keeps no limit, and on an encrypted connection a cancel does not end it. The limit as corrected: "Stated limits", 1.)
- **The restore (the product owner, 2026-12-24, PO-P):
~~~

**T-4. [U-086] `:389` — The closing note: which change record**
Old:
~~~text
The corrected wording of this limit and of the contract's "Accepted limit" comes with BUG-049's change record (its AC-5).
~~~
New:
~~~text
The corrected wording of this limit and of the contract's "Accepted limit" comes with BUG-049's change record (its AC-5): CR-023, of 2026-12-25 ("Stated limits", 1, above; CNTR-MODERNIZATION-004 version 7, Rule 9). The remedy named in this note stays after BUG-049 wherever a limit of that Rule 9 ends only with the process, above all for a backup whose upload is blocked in a write on an encrypted connection (ruling 210).
~~~

### The bug record BUG-049, edits W-1 and W-2

CR-021 filled the frontmatter of BUG-051 by script (its W-1); so does this record. DES-MODERNIZATION-005 designs the worker and its turn, DES-MODERNIZATION-009 the mail port; CNTR-MODERNIZATION-007 is the port's contract. No requirement states the behaviour, so `requirements` stays empty. The plan's start condition C2 reads the frontmatter for CNTR-MODERNIZATION-007.

**W-1. [BUG-049] `:11-15` — Frontmatter: designs and the second contract**
Old:
~~~text
requirements: []
design_docs: []
integration_contracts:
  - CNTR-MODERNIZATION-004
dependencies: []
~~~
New:
~~~text
requirements: []
design_docs:
  - DES-MODERNIZATION-005
  - DES-MODERNIZATION-009
integration_contracts:
  - CNTR-MODERNIZATION-004
  - CNTR-MODERNIZATION-007
dependencies: []
~~~

**W-2. [BUG-049] `:78` — AC-5 names the change record**
Old:
~~~text
- **AC-5:** The wording of limit 1 in story U-086's text and of the contract's accepted limit (CNTR-MODERNIZATION-004, Rule 9) is corrected by a change record to what the fix makes true.

### Integration Criteria
~~~
New:
~~~text
- **AC-5:** The wording of limit 1 in story U-086's text and of the contract's accepted limit (CNTR-MODERNIZATION-004, Rule 9) is corrected by a change record to what the fix makes true. The record is CR-023. Its first part is applied before the plan gates: it also adds the operation `close()` and a Rule 7 to CNTR-MODERNIZATION-007 (version 4) and corrects DES-MODERNIZATION-005 and DES-MODERNIZATION-009. Its close-out edits are applied when this record closes, under the conditions stated there.

### Integration Criteria
~~~

### CR-005 and CR-006, edits V-1 and V-2

Both records are approved and not applied. Each carries the orchestrator's note of 2026-12-24 (ruling 192): read "v3" as the next free version, "4 today". This record takes version 4. The new words name no number that the next record would make untrue. One letter serves both records, because the edit is the same.

**V-1. [CR-005] `:30` — The note on the next free version**
Old:
~~~text
as the next free version (4 today).
~~~
New:
~~~text
as the next free version (4 on 2026-12-24; CR-023 took version 4 on 2026-12-25: read the contract's own "Current version" line when this record is applied).
~~~

**V-2. [CR-006] `:32` — The note on the next free version**
Old:
~~~text
as the next free version (4 today).
~~~
New:
~~~text
as the next free version (4 on 2026-12-24; CR-023 took version 4 on 2026-12-25: read the contract's own "Current version" line when this record is applied).
~~~

---

## Close-out edits for the close of BUG-049

Applied by the orchestrator after BUG-049's last code commit (`<end>`), all together. `<start>` is the commit BUG-049's build starts from. They need no version step.

**The conditions are those the plan's end step saves** (its step I4, in `BUG-049/evidence/I4-cr.txt`, on the working tree): eight searches, each with its hits and a line `lines=`, in this order: 3, 3, 1, 1, 1, 2, 2, 1; then, between `--- not touched` and `not-touched-end`, the numstat of four files, which prints nothing; then, under `--- the adapter`, the adapter's numstat pair, `9 0`; then, since the plan's Amendment A2, under `--- the thread of the close`, a ninth search with `lines=1`. The orchestrator repeats them on the committed state: the searches with `<end>`, the two numstat calls with `<start> <end>`. At `51537844` the first search prints nothing, the second prints one line (the broad catch of `doWork`), and the third to the ninth print nothing. The counts after the fix were counted in the plan's edit texts by reading; the plan's tool was not applied anywhere for this record. The planner's replay of Amendment A2 in a fresh clone gave the same nine counts, nothing for the four files and `9 0`.

| Edit | What must be true | What shows it |
|------|-------------------|---------------|
| Z-1, Z-2 | The worker closes each transport it uses, at the end of the run's work and, after the grace of 2 s, at a cancel | Search 1: `git grep -nF 'closingTransport(' <end> -- app/src/main` prints 3 lines: the helper in `WC`, and `backUp` and `handleAuthError` in `BW`. The tests `cancelledWhileItWaitsForTheServer_endsCancelled_andTheNextBackupIsServed`, `cancelledInTheSecondAttemptAfterARefusedLogin_theSecondTransportIsClosedToo`, `secondAttemptFailsWhileTheRunIsNotCancelled_keepsItsMapping_andItsTransportIsClosedOnTheRunsThread`, `afterABackup_noConnectionOfTheRunIsLeftOpen` and `afterARefusedBackup_noConnectionOfTheRunIsLeftOpen` pass in the end gate |
| Z-1, Z-2 | A `MailException` in a cancelled backup ends the run as a cancellation, in the two places A-9 names and not in `doWork`'s typed catch | Search 2: `git grep -nF 'rethrowIfCancelled(' <end> -- app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` prints 3 lines: the broad catch of `doWork`, `fetchAndBackupItems`, `handleAuthError`. **With a fourth line, in the typed catch of `doWork`, the last sentence but one of A-9's new text is untrue: the close-out stops** |
| Z-1, Z-2 | For a run that waits in a read, the turn is free within the bound and the next backup is served | The first test above asserts the 5 s and the next backup's upload |
| Z-3, Z-4, Z-6 | The adapter overrides `close()`, and the port has it with a default that does nothing | Search 3: `git grep -nF 'store.abortConnections()' <end> -- app/src/main` prints 1 line, in `Adapter`. Search 4: `git grep -nF 'default void close()' <end> -- app/src/main` prints 1 line, in `Port` |
| Z-3, Z-4 | The limit for the answer is 300 s, counted from the last byte sent | Search 5: `git grep -nF 'ANSWER_TIMEOUT = 300000' <end> -- k9mail-vendored` prints 1 line, in `Store`. The tests `serverThatNeverEndsItsAnswer_theUploadFailsAtTheLimit_andTheNextBackupTakesTheSms` and `answerThatComesInTime_isNotCutOff_thoughTheUploadTakesLongerThanTheLimit` pass. **With another figure, Rule 7, A-7, A-8, D-4 and T-2 are untrue: the close-out stops** |
| Z-3, Z-4 | A closed transport's connections end, also one that is being opened, none is opened afterwards, and every later operation fails with a `MailException` | Search 6: `git grep -nF 'failIfAborted();' <end> -- k9mail-vendored` prints 2 lines, at the head of `open()` and after `connect()`. Search 7: `git grep -nF 'connection.abort();' <end> -- k9mail-vendored` prints 2 lines. The tests `closedTransport_makesNoNewConnection_andItsCallsFailAtOnce` and `afterClose_everyLaterOperationFailsWithAMailException_alsoOnAFolderThatWasOpen` pass |
| Z-3, Z-4 | The vendored change is listed (the bug record's IC-1) | Search 8: `git grep -nF 'BUG-049' <end> -- k9mail-vendored/NOTICE` prints 1 line |
| Z-1 to Z-6 | A restore, the append loop, the turn, and the library's two older limits are as this record read them | "Not touched": `git diff --numstat <start> <end> -- app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java app/src/main/java/com/zegoggles/smssync/service/BackupTurn.kt k9mail-vendored/src/main/java/com/fsck/k9/mail/store/RemoteStore.java` prints nothing. **A line for `ImapFolder.java` stops the close-out** (ruling 209 (2): known gap 8 of Rule 7 describes its append loop as it is, and "Rule 6 stands" its search for a message's id); **so does one for `RemoteStore.java`** (the 30 s and the 120 s of Rule 7) **or for `RestoreWorker.kt`** (what Rule 7 says of a restore) |
| Z-3, Z-4 | The adapter gained `close()` and lost nothing, so its pauses of known gap 4 stand | "The adapter": `git diff --numstat <start> <end> -- app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java` prints the pair `9 0` |
| Z-1, Z-3 | The close at a cancel runs on a thread of its own (A-7; "Who closes" in Rule 7; C-12). No test fails without it | Search 9, "the thread of the close": `git grep -nF '"transport-close"' <end> -- app/src/main` prints 1 line, in `WC` |
| Z-1 to Z-4 | The close at a cancel comes after a grace of 2 s in which the run's work may end by itself (CR-024: Rule 9 of CNTR-MODERNIZATION-004; "Who closes" in Rule 7 of CNTR-MODERNIZATION-007) | Search 10, the first under `--- amendment A3`: `git grep -nF 'CANCEL_GRACE_MS = 2_000L' <end> -- app/src/main` prints 1 line, in `WC`. The test `cancelledDuringAnUploadTheServerConfirmsInTime_theMessageCounts_andIsNotUploadedAgain` passes |
| Z-1 to Z-4 | The thread of the close waits that long for the work's end, and closes only if the work has not ended | Search 11: `git grep -nF 'workEnded.await(CANCEL_GRACE_MS' <end> -- app/src/main` prints 1 line, in `WC` |
| Z-3, Z-4 | No read begins after the limit for the answer, also where the library skips on a connection's stream (Rule 7, "The time limits of a call") | Search 12: `git grep -nF 'public long skip(long count)' <end> -- k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapConnection.java` prints 1 line |
| Z-3, Z-4 | A close closes every connection, also if the close of one throws (Rule 7, "`close()`") | Search 13: `git grep -nF 'catch (RuntimeException e)' <end> -- k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapStore.java` prints 1 line, in `abortConnections()` |
| Z-1 to Z-6 | The ten tests of `HungConnectionTest` passed in the end gate, with 0 failed tests | The end gate; QA's own run |
| Z-1 to Z-33 | Rulings 208 to 220 stand in the decision appendix, each named in the singular ("Ruling 208 (orchestrator)", and so on; "Rulings 208 to 215" alone is not found by the search; 216 to 220 are asked for since the addition at the close of BUG-049, whose edits cite 216, 217, 219 and 220). QA reports AC-1, AC-2 and AC-3 in the words of the plan's section 8 as the amendment that is current at the build has them (when this was written: Amendment A3, blob `a2173d5f5599a3b625f3828f2295706727507bc6`; at the build: Amendment A4, blob `eb67d59ea38de0f9252edc54ab9aad3fc591e7ca`, which has both corrections named below), and neither AC-1 nor AC-2 as fully met: AC-1 not for a write on an encrypted connection, and not within the 5 s for a read behind a full send buffer; AC-2 not "whatever the server sends". Two of Amendment A3's sentences do not agree with the contracts as CR-024 leaves them, and QA does not copy them: the tests set the limit to 1.5 s and 4.5 s, not "0.5 s and 3 s"; and a second copy after a cancel needs no slow server, but a pass of the run's loop whose rest lasts longer than the grace (ruling 215 (2); Rule 9), not "only if the server took longer than the grace of 2 s to confirm" | `git grep -n -e "Ruling 208" -e "Ruling 209" -e "Ruling 210" -e "Ruling 211" -e "Ruling 212" -e "Ruling 213" -e "Ruling 214" -e "Ruling 215" -e "Ruling 216" -e "Ruling 217" -e "Ruling 218" -e "Ruling 219" -e "Ruling 220" -- sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md`, run on the commit that the close-out is applied to, prints at least a line for each; the QA record |
| Z-7 to Z-33 | What they say of the code holds at `<end>`, and nothing of the app has changed since; the bug records they cite exist and hold what the edits say they hold (BUG-056, BUG-057, BUG-058, BUG-059; BUG-052); the device check they cite is in the item's evidence | `git diff --numstat <end> HEAD -- app k9mail-vendored` prints nothing. The four records of ruling 219 (1) have their bodies and are committed with the close; **the body of BUG-056 names each of the limits (1) to (8) of Rule 9 and says for each what would end it** (ruling 220), and that of BUG-059 the upload announced with 0 bytes. `sdlc/artifacts/build/sprints/sprint-025/BUG-049/evidence/device-check.txt` is in `<end>`. What each edit rests on: the addition at the close of BUG-049, "What each edit rests on" |
| Z-5 | Z-1 to Z-4 are applied | The script applies them together |
| All | The five documents of the close-out (the four, and story U-086, which Z-31 edits) are as this record and CR-024 left them | The script compares their LF blobs with "End, LF" and writes nothing if one differs. **Since CR-024 all five differ, on purpose:** the orchestrator gives the record's path and then five arguments `KEY=<blob>`: the four that CR-024 lists ("The blobs CR-023's close-out is to be given") and `U-086=<blob>`, all five the "End, LF" blobs of CR-024's table. The addition at the close of BUG-049 has the command line. If `git log` explains a further difference, the argument for that document is its present blob |

If a line is written in another form, the search is adapted; the criteria decide. **If BUG-049 is built otherwise than Rule 9 and Error Handling of CNTR-MODERNIZATION-004 or Rule 7 of CNTR-MODERNIZATION-007 say, none of the six is applied by this script:** it writes all four documents or nothing. The difference goes to a new change record, which corrects the texts of Part 1 as well. BUG-049 is not set to done before that record is applied: the notes of open code say "until bug record BUG-049 is done", and they keep the two contracts true only as long as that holds. If the plan gates should reject the plan after Part 1 is applied, Part 1 **and the close-out edits** are corrected by a change record before the build.

**Z-1. [CNTR-004] The list of open code**
Old:
~~~text
(Changelog, v4, item 2); no invariant's clause changes. `status` remains `approved`.

> **Code not yet at v7 (CR-023).** v7 states the target. Until the work item named in an item is done, the code differs as the item says; the orchestrator deletes the item when that work item closes. The items K-1 to K-5 of the lists for v4 to v6 are done (stories U-076, U-077, U-081, U-083 and U-086).
> - **K-6, until bug record BUG-049 is done:** nothing closes a mail transport, neither when a run's job is cancelled nor at the end of a run. A backup whose thread is blocked in a call of the mail transport keeps its turn until that call returns by itself or the process ends, whatever cancelled the run, and every later backup waits meanwhile. The mail transport sets no limit for the server's answer to a command (CNTR-MODERNIZATION-007, its note of open code). A `MailException` in a cancelled backup keeps its mapping: the run returns a retry, or a failure from attempt 4 on and in the second pass after a refused login. Affected here: in Rule 9 the part "Giving the turn back", its accepted limits (2) to (5) and the 300 s named before limit (6); the sentences on a blocked thread in Rule 7; in Error Handling the exception for a `MailException` in a cancelled backup and the sentences on the mail transport's time limits. The accepted limits (1), (6), (9) and (10) of Rule 9 describe the code as it is; (7) and (8) are ways past a limit that the code does not have yet.

### Changelog
~~~
New:
~~~text
(Changelog, v4, item 2); no invariant's clause changes. `status` remains `approved`.

### Changelog
~~~

**Z-2. [CNTR-004] Changelog of v7, item 6**
Old:
~~~text
6. The code reaches items 1 to 4 with bug record BUG-049; until then the list of open code above says how it differs.
~~~
New:
~~~text
6. Bug record BUG-049 brought the code to items 1 to 4; it is done.
~~~

**Z-3. [CNTR-007] The note of open code**
Old:
~~~text
> **Code not yet at v4 (CR-023), until bug record BUG-049 is done.** v4 states the target. The code differs in two points. (1) The port has no operation `close()`, and nothing closes a transport's connections: `closeFolders()` hands each folder's connection back to the pool, and the pooled connections stay logged in until the server drops them (two of the three connections of an ordinary backup run, by the probe in BUG-049's plan). A cancel does not end a call that waits for the server. (2) The server's answer has no time limit: each single read has its 120 s, and a server that sends a byte before each 120 s is up keeps a call without end. Affected here: the operation `close()` and the places that name it (the boundary diagram, the list of call sites, Error Handling, the comment in the backup example), Rule 7, and the bracket in Rule 6's accepted limit "a message can be uploaded twice". The orchestrator deletes this note when BUG-049 closes.

### Changelog
~~~
New:
~~~text
### Changelog
~~~

**Z-4. [CNTR-007] Changelog of v4, item 6**
Old:
~~~text
  6. The code reaches items 1 and 2 with bug record BUG-049; until then the note above says how it differs.
~~~
New:
~~~text
  6. Bug record BUG-049 brought the code to items 1 and 2; it is done.
~~~

**Z-5. [DES-005] The amendment paragraph of this record**
Old:
~~~text
Bug record BUG-049 brings the code there; until it is done the notes of open code in the two contracts say how the code differs.
~~~
New:
~~~text
Bug record BUG-049 brought the code there; it is done.
~~~

**Z-6. [DES-009] The row of `close()`: the mark of open code**
Old:
~~~text
(CNTR-MODERNIZATION-007 v4, Rule 7; CR-023). Not in the code until BUG-049 is done |
~~~
New:
~~~text
(CNTR-MODERNIZATION-007 v4, Rule 7; CR-023) |
~~~

### CR-018's open close-out edit X-6

X-6 of CR-018 (story U-073) replaces the sentence "These states are read in the library, not observed on a device; story U-073 observes them." in CNTR-MODERNIZATION-004. No edit of this record contains or touches it. The script counts it: once at the start, after Part 1 and after the close-out.

---

## Addition of 2026-12-25, after the plan gates' first round (rulings 213 and 214)

Written by this record's author on the orchestrator's instruction, after Part 1 was applied (`05c80659`) and before the second round of BUG-049's plan gates; brought up to ruling 215 on the same day, after the review of CR-024. The three plan gates ended FAIL at their first round, none on the design. Ruling 213 changed the planned code in four places: the plan's Amendment A3 (blob `a2173d5f5599a3b625f3828f2295706727507bc6`). **The texts that Part 1 wrote are corrected by a record of their own, CR-024,** which is applied before the gates' second round and takes no version step (ruling 214 (2)). Ruling 214 (3) has the table of the close-out conditions corrected here. This addition changes that table, in place, and nothing else of this record.

**No Z edit changes.** CR-024 changes texts in the four documents of the close-out and touches no old text of Z-1 to Z-6; its script reads the six from this record and tests that each old text still stands once, before and after its own edits.

| Row of the table | Before | Now | Why |
|------------------|--------|-----|-----|
| Search 1, what must be true | "at the end of the run's work and at a cancel" | "at the end of the run's work and, after the grace of 2 s, at a cancel" | Ruling 213 (4): the close at a cancel first gives the work 2 s to end by itself (ruling 214 (1)) |
| Search 1, the tests named | four | five: also `secondAttemptFailsWhileTheRunIsNotCancelled_keepsItsMapping_andItsTransportIsClosedOnTheRunsThread` | The eighth test of ruling 213 (2); it asserts the close at the end for a second transport |
| Searches 6 and 7, what must be true | "…, and none is opened afterwards" | "…, none is opened afterwards, and every later operation fails with a `MailException`" | Ruling 213 (1): the sentence of Rule 7 becomes true by code |
| Search 6, where its two lines stand | "before and after `connect()`" | "at the head of `open()` and after `connect()`" | The check before `connect()` moved to the head of `open()`; the count stays 2 |
| Searches 6 and 7, the tests named | one | two: also `afterClose_everyLaterOperationFailsWithAMailException_alsoOnAFolderThatWasOpen` | Ruling 213 (1) |
| **Search 10,** new | - | `CANCEL_GRACE_MS = 2_000L` in `app/src/main`: 1 line, in `WC`; and the test `cancelledDuringAnUploadTheServerConfirmsInTime_theMessageCounts_andIsNotUploadedAgain` | The figure of the grace, which Rule 9 and Rule 7 name since CR-024 |
| **Search 11,** new | - | `workEnded.await(CANCEL_GRACE_MS` in `app/src/main`: 1 line, in `WC` | The wait itself: without it the figure would be declared and not used |
| **Search 12,** new | - | `public long skip(long count)` in `Conn`: 1 line | Ruling 213 (6): the limit for the answer also watches a skip |
| **Search 13,** new | - | `catch (RuntimeException e)` in `Store`: 1 line, in `abortConnections()` | Ruling 213 (6): a close closes every connection also if the close of one throws |
| The tests of `HungConnectionTest` | seven | ten | Rulings 213 (1), (2) and (4): three tests more |
| The rulings that must stand in the decision appendix | 208 to 212 | 208 to 215; the search has three more `-e` | Rulings 213, 214 and 215 |
| The amendment whose words QA uses | A2; AC-1 and AC-2 | the amendment current at the build (A3 today, with its blob); AC-1, AC-2 and AC-3; the second case in which AC-1 is not met within the 5 s; and two sentences of Amendment A3 that QA does not copy: the tests' limits, which it still gives as 0.5 s and 3 s, and what a second copy after a cancel needs, which it still gives as a server that is slow to confirm | Ruling 213 (3) and (4); ruling 215 (2); the plan's sections 6 and 8 |
| The last row, "All" | the four documents are as this record left them | as this record and CR-024 left them; the four arguments | CR-024 changes all four documents |

**What stands.** The nine searches of the table print what they printed: 3, 3, 1, 1, 1, 2, 2 and 1 lines, and 1 line for the ninth; the four files of "not touched" print nothing; the adapter's pair is `9 0`. No count moves (ruling 214 (3)). The stop cases are the three the table had: a fourth line of search 2, another figure than 300000 in search 5, a line for `ImapFolder.java`, `RemoteStore.java` or `RestoreWorker.kt`. The four new searches have no stop case of their own; a row that does not hold falls under the paragraph below the table, as every row does. The introduction above the table stands, with one addition: after the ninth search the plan's end step saves, under `--- amendment A3`, the four new searches, each with `lines=1`, and the orchestrator repeats them with `<end>`.

**The four new searches, checked against the plan's end step** (its step I4 as Amendment A3 has it, and its section 11). The end step runs them in this order and with these paths, and expects `lines=1` four times: the first two in `app/src/main`, where the one line of each is expected in `WorkerCancellation.kt`; the third in `ImapConnection.java`; the fourth in `ImapStore.java`. Counted in the plan's edit texts by reading: each string stands once in the planned text of its file, and `failIfAborted();` twice in that of `ImapConnection.java`. At `05c80659` none of the four strings stands in those three files: each search prints nothing there. The plan's tool was not applied anywhere for this addition; the planner's replay of Amendment A3 in a fresh clone is the plan's statement.

**The row of search 2 is not changed, and reads on.** It calls the sentence on `doWork`'s typed catch "the last sentence but one of A-9's new text". Since CR-024's edit G-11 two more sentences follow it in the contract. The sentence meant is the one that begins "A `MailException` that is thrown in a backup before that work" and ends "keeps its mapping"; G-11 narrows its bracket to the run's first transport.

**How the close-out is run after CR-024:** `python -I -X utf8 cr023.py <repository> closeout <this record's path> CNTR-004=<blob> CNTR-007=<blob> DES-005=<blob> DES-009=<blob>`, then `close` with the same arguments. The four blobs stand in CR-024 ("The blobs CR-023's close-out is to be given"). CR-024 shows the output of `closeout` on copies of the documents with its edits applied: `bad 0`.

**Superseded in this record, and left as it happened:** in the table of blobs the columns "End" and "After close-out" of the four documents and of story U-086 (CR-024's table has the values that hold now); item 9 of the Fix Checklist where it names the "After close-out" blobs; "seven tests" in the hand-over to story U-073 (ten; CR-024's hand-over says so); the section "The output", which shows the runs of the fourth round.

---

## Addition of 2026-12-25, at the close of BUG-049 (rulings 216, 217 and 219)

Written by this record's author on the orchestrator's instruction, after BUG-049's end commit `0846512f` and before `closeout` and `close` were run. The build, its three reviews, the second round of the plan gates and the check on a device have corrected or completed sentences that the two contracts would otherwise keep after the close. Ruling 216 asked for one further close-out edit, ruling 217 (4) for a second, ruling 219 (3) for the rest. **This addition holds twenty-seven further close-out edits, Z-7 to Z-33** (twenty-five in its first round; Z-32 and Z-33 came with the last round, below). They are applied by the same script, in the same run as Z-1 to Z-6. They take no version step: each changelog gets an item 8.

**What is prominent.**

- **The old texts of Z-1 to Z-6 are untouched,** and so are their new texts. None of the twenty-seven overlaps one of the six; the script applies all thirty-three in both orders.
- **The script changed in four places,** all in the block "The script" below: its description of `closeout` and `close` (thirty-three edits, five documents); the numbers of its first test (`len(close) == 33`, 75 ids, `len(part2) == 5`); and one new line that prints the blobs after the close-out. No test of it was weakened or removed.
- **The close-out now writes five documents, not four.** Z-31 edits story U-086, which Z-1 to Z-6 do not touch. **So `closeout` and `close` need five arguments:** the four that CR-024 lists, and `U-086=<blob>`.
- **The close-out table has one new row** (for Z-7 to Z-33) **and two changed rows** (the rulings, now 208 to 220; the last row, now five documents and five arguments).
- **The columns "After close-out" of the table of blobs** are computed again for the five documents.
- **Three rulings are missing in the decision appendix** for the close: 218, 219 and 220 (below, "The conditions").

Short names as in this record. "The device check" = `sdlc/artifacts/build/sprints/sprint-025/BUG-049/evidence/device-check.txt`. "The reports" are in the same folder as the plan: `review-code.md`, `review-security.md`, `qa-results.md`, and the second rounds of `expert-depth-check.md` and `contract-verification.md`. The plan is at Amendment A4 (blob `eb67d59ea38de0f9252edc54ab9aad3fc591e7ca`). Line numbers of code are at `0846512f`.

### What each edit rests on

Each new text says what kind of evidence it has. The kinds: **test** (a test of the app, in the item's evidence); **probe** (a run outside the app, on a desktop Java runtime); **device** (the device check); **read** (in the code at `0846512f`, by the report named and again for this addition where marked); **reasoned** (an inference that nobody ran); **general** (general knowledge of the platform, not checked).

| # | What the close adds | Edits | Evidence, and where it was read |
|---|---------------------|-------|---------------------------------|
| 1 | **The state without a cancel is run** (ruling 216). A read that times out behind a full send buffer is followed by the library's own close on the same thread; that close waited; a later close by the app ended nothing and, with the desktop Java runtime's TLS, did not return either; the thread returned when the server dropped the connection; the same on the code before the fix. Not on Android | Z-15, Z-24, Z-27 (b) | probe, twice: the plan, Amendment A4, section 3.6 and "the sixth probe" (read time-out 4 s); `expert-depth-check.md`, second round, 3.4 (5 s). This addition repeated neither |
| 2 | **A third known unchecked exception across the port,** in a restore (ruling 217 (4)): a failure inside the reading of a body that is no I/O error is thrown on by the parser as a `RuntimeException`. Two inputs: a body the MIME parser refuses; a `FETCH` reply that names the body before the `UID`. As before the fix | Z-28, Z-27 (c) | read: `contract-verification.md`, second round, S-5. **Read again for this addition:** `ImapResponseParser.java:47-49` and `:358-366`; `FetchBodyCallback.java:24-28` (a message that is not found is used without a check); `MimeMessage.java:108-112`. Run by nobody |
| 3 | **The same date** (ruling 219 (2)). "A later backup uploads it again" is too favourable for an MMS or a call-log entry that has the date of the one stored before it: the queries ask for a later date. A close after the grace, and the limit, are new ways into that older gap | Z-9, Z-12, Z-18, Z-25, Z-27 (c), Z-30 | read: `review-security.md`, S-3; `qa-results.md`, Q-1. **Read again for this addition:** `BackupQueryBuilder.java:124-152` (`date > ?` for both kinds; the MMS date in seconds) and Rule 6's own known gap "the same date" |
| 4 | **A search that the server works on for more than 300 s** while it sends lines of progress is cut. In a restore: the list. After an upload on a server that names no id: the message is stored, nothing is recorded, one more copy at each run | Z-20, Z-27 (c) | read: `review-code.md`, W-5. **Read again for this addition:** `ImapFolder.java:1196-1231` (with `APPENDUID` in the confirmation the id is taken from it and the search is not run) and `:1274-1287`. Run by nobody; whether the owner's server names the id is not known |
| 5 | **What the device check saw, and what it did not.** In place of "nothing had been run on Android when this was written" | Z-11, Z-27 (d), Z-29, Z-33 | device: the device check, with QA's reading of it (`qa-results.md`, "The Device Check"). The three places where QA finds the record saying slightly more than was seen are worded as QA has them: the close "did no harm", and that connections were closed "was not looked at"; the grace was seen "for a run that ends in time", and the close under a call in flight "not run"; the counts are "the app's own, which cannot show a second copy" |
| 6 | **The pass of a first message, measured:** 2.1 to 3.0 s in ten backups, longer than the grace; later messages 0.4 to 1.0 s. Measured for the length of a pass; a cut or a second copy is still seen by no run | Z-10, Z-25, Z-27 (d), Z-31 | device |
| 7 | **Who on the network path can do what,** in limits (1) and (6): one who can only delay or drop genuine segments is a network fault; one who can forge acknowledgements is a peer that keeps the connection alive | Z-13, Z-16 | reasoned: `review-security.md`, "Who Can Still Keep the Turn". One sentence and one bracket; the list of limits is not rewritten, as the review found every limit's words accurate otherwise |
| 8 | **The bug records, by id,** where a text points to what stays open | Z-10, Z-12, Z-18 to Z-22, Z-25, Z-28, Z-30, Z-31, Z-32 | ruling 219 (1): BUG-056 (no watchdog), BUG-057 (the second copy), BUG-058 (a restore); BUG-052 (the same date). BUG-059 is named by the new known gap of row 10 |
| 9 | **Found by this addition's own search of the reports,** each a sentence that was too favourable or said less than is known at `0846512f`: | | |
| 9a | "Within 5 s of the cancel" and the 2 s are of running time; the 300 s too, and a frozen process can be cut although its answer has arrived | Z-8, Z-20 | general and read: `review-code.md`, O-1; `expert-depth-check.md`, second round, C-2; `review-security.md`, N-3. Run by nobody |
| 9b | "Case (b) is narrow" holds for chance only: a server can aim for it; nothing counts the threads that stay | Z-14, Z-23 | reasoned: `review-security.md`, S-6 |
| 9c | "So it is in the code that has not reached v7" (limit (1), case (b)) is put into the past tense: after Z-1 no note of open code stands beside it | Z-14 | - |
| 9d | An upload longer than the time the system gives an automatic run is cut at each stop and begun again | Z-10 | reasoned: `review-security.md`, S-5 |
| 9e | The grace of a transport that is first used after the cancel counts from that first use | Z-9, Z-25 | read: `contract-verification.md`, second round, C-6 (`WorkerCancellation.kt:94-97`) |
| 9f | "An implementation that makes no connection may keep the default `close()`" is untrue of one that wraps another transport | Z-26, Z-27 (c) | `review-code.md`, W-1: the reviewer's knowledge of Kotlin, **not confirmed by a compile**; no class of the app delegates the port today |
| 9g | "What was shown", (a): the 5 s are asserted, and no injected fault makes that assertion the failing one; "an answer that comes in time" is an answer whose reads each begin in time; every test uploads SMS | Z-27 (a) | `qa-results.md`, Q-5 and AC-3; `review-code.md`, O-2 |
| 9h | "What was shown", (b): the plan gates' second round ran the races again on the library code as it was built, ran the helper around the library near the 2 s, and ran a model of second copies | Z-27 (b) | probe: the bug record's tenth note of 2026-12-25; `expert-depth-check.md`, second round, sections 3.1 to 3.3. The sentence of the first round ("as it stood before ruling 213 changed it") stays, and is true of the first round |
| 9i | "What was shown", (c): after a close, the calls that no test makes | Z-27 (c) | `contract-verification.md`, second round, C-5 |
| 10 | **A message whose size cannot be computed** (the last round; ruling 220): Rule 6 says that only an `OK` counts and that a return means every message is stored; after a failure of the size calculation the library announces an upload of 0 bytes, and an `OK` to it would count. Older than BUG-049 | Z-32 | read: the third review pass, Should 34. **Read again for this addition:** `Message.java:198-212` (both failures of the calculation are logged and 0 is returned) and `ImapFolder.java:1166-1193` (the `APPEND` carries that size; the text is written at the continuation request). Run by nobody; what a server answers to it is not known |

**Found and not edited, each with its reason.**

- **The sentence of limit (10)** ("such a run is cancelled only by "Stop" on the screen or by a `REPLACE`"): the depth check and the security review name, from general knowledge, that Android 15 and later end a foreground service of this kind after about six hours. Nobody read or ran it; it is handed to story U-073. A sentence in the contract would be no better founded than the gap.
- **Known gap 7's "a byte at a time"** says more than somebody can do who only delays whole segments (`review-security.md`, N-4). The words are less favourable than the code; the review asks for no correction.
- **DES-MODERNIZATION-005's validation row,** "An answer that comes in time is not cut off, although the upload as a whole takes longer than the limit": true as it stands (`review-code.md`, O-2); the contract has the exact words since Z-27.
- **A stop by the system at every attempt** now ends as a cancellation each time and is counted by nothing (`review-security.md`, S-2). No sentence of the six documents says otherwise; it is the hand-over to story U-089 (ruling 219 (4)).
- **A loop of replacing starts by another app** (`review-security.md`, S-4): Rule 9 names "a new start of the same kind" among the cancels, and BUG-057 holds the loop. No sentence is untrue.
- **The two unguarded places of the helper** (`review-code.md`, W-4): code, held by BUG-056; no contract sentence speaks of them.
- **DES-MODERNIZATION-009 and DES-MODERNIZATION-014:** searched for every phrase above; no sentence is touched. DES-MODERNIZATION-009 is changed by Z-6 only.
- **The words "from the planned code"** stay nowhere: Z-10 and Z-25 say "from the code". "By the reckoning of BUG-049's plan" (the largest answer) is a reference to the plan and stays.

**What could not be worded without a reserve,** and carries the reserve in its text: everything of row 9a ("general knowledge … run by nobody"); row 9f ("not confirmed by a compile"); row 7 ("reasoned … run by nobody"); in row 5, the times of the four stops, which the device check counts from a mark set just before the tap (0.67, 1.73, 1.87 and 1.06 s after the mark), so the texts say "within two seconds of the tap" and give no smaller figure.

### The further close-out edits, Z-7 to Z-33

Layout and rules as for Z-1 to Z-6. Each old text stands exactly once in its document as it is at `HEAD`; no edit leaves its old text standing; the wrapped bullets of CNTR-MODERNIZATION-007's Rule 7 stay within 96 columns, and the phrases that the plan's start condition and this record's script search stand unbroken on a line.

**Z-7. [CNTR-004] Changelog of v7: a new item 8, what the close of BUG-049 added**
Old:
~~~text
`CR-024` in `change_records`.
- **v6
~~~
New:
~~~text
`CR-024` in `change_records`. 8. **Completed at the close of bug record BUG-049 (2026-12-25; CR-023, its addition at the close; the orchestrator's rulings 216, 217, 219 and 220); no version step.** Rule 9 says what the build, its reviews and its check on a device added: the state of limit (6) without a cancel was run in two probes outside the app and is no longer only reasoned; what the check on a device saw, and what it did not, stands where the rule said that nothing had been run on Android; the pass of a backup's first message was measured there and is longer than the grace; an MMS or a call-log entry with the date of the one stored before it is not uploaded again after a cut; the 2 s and the 5 s are of running time; who on the network path can do what in limits (1) and (6); and the bug records that hold what stays open (BUG-056, BUG-057, and BUG-052 for the same date). No operation, signature, `BackupType` value, `SchedulerState` variant, invariant or figure changes.
- **v6
~~~

**Z-8. [CNTR-004] Rule 9: the 2 s and the 5 s are of running time (general knowledge and reading; run by nobody)**
Old:
~~~text
and room for a loaded phone. A connect, a lookup or a pause
~~~
New:
~~~text
and room for a loaded phone. The 2 s and the 5 s are counted on a clock that does not advance while the phone sleeps, and a process that the system has frozen does nothing until it runs again: after a stop by the system, which leaves no wake lock, the close can come later than 2 s and the turn be free later than 5 s by the clock on the wall (general knowledge of the platform and a reading of the clocks used; run by nobody). A connect, a lookup or a pause
~~~

**Z-9. [CNTR-004] Rule 9: the entry that is not uploaded again (the same date; by reading); from when the 2 s count for a second pass**
Old:
~~~text
while nothing is recorded for it and a later backup uploads it again (CNTR-MODERNIZATION-007, its Rule 6). When a cancel still leaves a second copy: the 2 s count from the cancel, and what must end in them
~~~
New:
~~~text
while nothing is recorded for it and a later backup uploads it again (CNTR-MODERNIZATION-007, its Rule 6). One kind of entry is not uploaded again: an MMS or a call-log entry whose upload is cut and which has the date of the entry of its kind that was stored just before it, because the queries for these two kinds ask for a later date than the stored one. If the cut fell before the server had the whole entry, it is in neither place and stays so. In practice these are two MMS of the same second; the date of a call-log entry is in milliseconds. This is the known gap "the same date" of that Rule 6 (read in the query builder; BUG-052); a close after the grace is a new way into it, since before v7 a cancel never made an upload in flight fail. An SMS is taken again by the look-back record, with the exception that Rule 6 names (two that are the same in date, address and text). When a cancel still leaves a second copy: the 2 s count from the cancel (for the transport of a second pass that begins after the cancel: from the beginning of that pass), and what must end in them
~~~

**Z-10. [CNTR-004] Rule 9: the pass of a first message as measured in the check on a device; an upload longer than a job's time; BUG-057**
Old:
~~~text
a server that is slow to confirm does it too. Reasoned from the planned code; run by nobody. How long a pass lasts on a phone was not measured for this rule.
~~~
New:
~~~text
a server that is slow to confirm does it too. Reasoned from the code, and seen in a probe outside the app: the worker's helper, run around the mail library, cut at 2.0 s an upload that the server confirmed 2.1 s after the cancel, and the server had the text (CNTR-MODERNIZATION-007, its Rule 7, "What was shown", (b)). No test of the app and no run on a device has produced such a cut, and nobody has seen a second copy in a mail account. Measured in the check on a device of bug record BUG-049 (a virtual device at API level 36 on the desktop's network, the owner's mail server): the pass of a backup's first message lasted 2.1 to 3.0 s in ten backups, longer than the grace, so that a cancel early in that pass outlasts the grace there; the passes of later messages lasted 0.4 to 1.0 s. A phone on a mobile network was not measured. The same close cuts an upload that is still under way when the grace runs out: an automatic run whose upload needs longer than the time the system gives it is cut at each stop and begins the same message again at each start (reasoned; run by nobody). A check for a cancellation right before the upload would spare the first message; it is not built (BUG-057).
~~~

**Z-11. [CNTR-004] Rule 9, "What this rests on": what the check on a device saw, and what it did not**
Old:
~~~text
Nothing had been run on Android when this was written (2026-12-25); what bug record BUG-049's check on a device saw afterwards is recorded there.
~~~
New:
~~~text
On Android one check was run, at the close of bug record BUG-049, on a virtual device at API level 36 over the owner's encrypted connection (in full: CNTR-MODERNIZATION-007, its Rule 7, "What was shown", (d)). Backups with the fixed build ended in "Done". A manual backup that was stopped once after its third message had been recorded, and three times in or before its first message, ended as a cancellation within two seconds of the tap, and the next backup was served; no call was cut in any of them, because what was in flight ended inside the grace. So the grace was seen there for a run that ends in time. That a close ends a read on Android's TLS has still not been run on Android, and nothing of the accepted limits has.
~~~

**Z-12. [CNTR-004] Rule 9, the accepted limits: what a cut upload can lose; the bug record that holds the limits**
Old:
~~~text
they are delayed, not lost. At a cancel: (1) An encrypted connection
~~~
New:
~~~text
they are delayed, not lost (what a cut upload can lose is said above: an MMS or a call-log entry of the same date). Bug record BUG-056 gathers the limits (1) to (8) and says for each what would end it. At a cancel: (1) An encrypted connection
~~~

**Z-13. [CNTR-004] Rule 9, limit (1), case (a): who on the network path can do what (reasoned)**
Old:
~~~text
with a peer that keeps the connection alive without reading, not before the process ends. For this case a cancel frees nothing, as before v7.
~~~
New:
~~~text
with a peer that keeps the connection alive without reading, not before the process ends. Somebody on the network path who can only delay or drop genuine segments is a network fault in this sense; one who can also forge acknowledgements is such a peer, as the mail server is (reasoned in the security review of bug record BUG-049 from general knowledge of TCP; run by nobody). For this case a cancel frees nothing, as before v7.
~~~

**Z-14. [CNTR-004] Rule 9, limit (1), case (b): narrow by chance, not for a server that aims for it (reasoned); the state before v7 in the past tense**
Old:
~~~text
Case (b) is narrow: it needs a message whose end fills the send buffer just when the network stops taking data. Without a cancel the same state is that of limit (6); so it is in the code that has not reached v7, where nothing closes at a cancel.
~~~
New:
~~~text
Case (b) is narrow by chance: it needs a message whose end fills the send buffer just when the network stops taking data. A mail server can aim for it, because it decides how many bytes it takes; and nothing counts or logs the threads that stay (reasoned in the security review of bug record BUG-049; run by nobody). Without a cancel the same state is that of limit (6), as it was before v7, when nothing closed at a cancel.
~~~

**Z-15. [CNTR-004] Rule 9, limit (6): the state without a cancel as two probes outside the app ran it (ruling 216)**
Old:
~~~text
(6) a write that the server does not take, which has no time limit (the library's own close of an encrypted connection after an I/O error is such a write too, because it writes the closing alert first: when a read has ended by its 120 s behind a full send buffer and no close by the worker came first, that close waits on the run's own thread, and the run keeps its turn until the operating system gives the connection up, whatever is cancelled later; reasoned from the probes of limit (1), run by nobody; as before v7);
~~~
New:
~~~text
(6) a write that the server does not take, which has no time limit (the library's own close of an encrypted connection after an I/O error is such a write too, because it writes the closing alert first: when a read has ended by its time limit behind a full send buffer and no close by the worker came first, that close waits on the run's own thread, and the run keeps its turn until the peer drops the connection or the operating system gives it up, whatever is cancelled later. Seen in two probes outside the app, the planner's and the plan gates', through the mail library on the loopback address, with both desktop TLS implementations and a read time-out of 4 s or 5 s in place of the 120 s: after the time-out the run's thread stood in the library's own close of the connection; a later close by the app ended nothing, and with the desktop Java runtime's TLS it did not return either; the thread returned when the server dropped the connection. The same on the code as it was before v7. Not run on Android);
~~~

**Z-16. [CNTR-004] Rule 9, after limit (8): which of the two ends holds**
Old:
~~~text
and (6) on an unencrypted connection only; otherwise such a run keeps the turn until the operating system gives the connection up or the process ends.
~~~
New:
~~~text
and (6) on an unencrypted connection only; otherwise such a run keeps the turn until the operating system gives the connection up or the process ends (which of the two: as in limit (1), case (a)).
~~~

**Z-17. [CNTR-007] Changelog of v4: a new item 8, what the close of BUG-049 added**
Old:
~~~text
`CR-024` in `change_records`.
- **v3
~~~
New:
~~~text
`CR-024` in `change_records`.
  8. **Completed at the close of bug record BUG-049 (2026-12-25; CR-023, its addition at the close; the orchestrator's rulings 216, 217, 219 and 220); no version step.** Rule 6 has a new known gap, a message whose size cannot be computed (BUG-059). Rule 6 and "Rule 6 stands": an MMS or a call-log entry with the date of the one stored before it is not uploaded again after a cut, and a close and the limit are new ways into that gap. Rule 7: a server that works on a search for more than 300 s is cut off, with what follows after an upload on a server that names no id; the limits are of running time; known gap 1 is narrow by chance only; known gap 6 without a close by the engine was run in two probes outside the app; an implementation that wraps another transport must pass `close()` on; "What was shown" has a fourth kind, the check on a device, and says what that check did not run. Error Handling names a third known unchecked exception, in a restore. The bug records that hold what stays open are named (BUG-056, BUG-057, BUG-058, BUG-059, and BUG-052 for the same date). No operation, signature or exception mapping changes.
- **v3
~~~

**Z-18. [CNTR-007] Rule 6, known gap "the same date": two more ways in; the record that holds it**
Old:
~~~text
     asks only for later dates. SMS are safe through the look-back record, unless two are the
     same in date, address and text (BUG-051, plan, SC-2).
~~~
New:
~~~text
     asks only for later dates. SMS are safe through the look-back record, unless two are the
     same in date, address and text (BUG-051, plan, SC-2; held by BUG-052). A close by the
     engine after the grace of Rule 7, and the limit for the server's answer, are two more ways
     in which such a call throws. In practice the entries that share a date are two MMS of
     the same second; the date of a call-log entry is in milliseconds (added at the close of
     bug record BUG-049).
~~~

**Z-19. [CNTR-007] Rule 7, "Who closes", a restore: the record that holds it**
Old:
~~~text
     nor at its end (ruling 208): the thread of a cancelled restore goes on until its call
     returns, and a restore leaves its pooled connections open until the server drops them. No
     backup waits for a restore.
~~~
New:
~~~text
     nor at its end (ruling 208; BUG-058): the thread of a cancelled restore goes on until its
     call returns, and a restore leaves its pooled connections open until the server drops
     them. No backup waits for a restore.
~~~

**Z-20. [CNTR-007] Rule 7, "The time limits of a call": a server that works on a search for more than 300 s (by reading; run by nobody); the limits are of running time**
Old:
~~~text
     steadily it comes. By the reckoning of BUG-049's plan the largest answer is the list of a
     very large folder in a restore; over a link slow enough for it to take more than 300 s,
     that restore fails at each attempt.
~~~
New:
~~~text
     steadily it comes. By the reckoning of BUG-049's plan the largest answer is the list of a
     very large folder in a restore; over a link slow enough for it to take more than 300 s,
     that restore fails at each attempt (BUG-058). That reckoning is by size alone. A server
     that works on a command for more than 300 s and sends lines of progress meanwhile is cut
     off too; before v4 such a server could take as long as it liked. Two commands of the
     transport are searches: the restore's list of a folder's messages, and, in an upload, the
     search for the new message's id on a server that does not name it in its confirmation
     (where the server names it, with `APPENDUID`, the library takes it from the confirmation
     and does not search). If that second search is cut, the message is stored, the call throws
     and nothing is recorded. The backup is then tried again, and later backups begin with the
     same message: one more copy at each attempt, each meeting the same search, and what comes
     after that message is held back as behind a message that the server refuses every time
     (Rule 6). By reading; run by nobody; whether a given server names the id is that server's
     to say (BUG-057). The 300 s, like the 120 s, are counted on a clock that does not advance
     while the phone sleeps; it does advance while the system has frozen the process, so a
     process that is frozen between its last byte and its next read for more than 300 s is cut
     when it runs again, although the answer may have arrived (general knowledge of the platform
     and a reading of the clock used; run by nobody).
~~~

**Z-21. [CNTR-007] Rule 7, "A call that a limit ends", a restore: the record that holds it**
Old:
~~~text
     the restore ends as a success with a smaller count (rulings 209 and 211). What a later
     call on the same folder does after a call that a limit has ended, as after any other I/O
     error, is not promised: if the connection that should replace the cut one cannot be made,
     the next upload to that folder fails with a `MailException`, and a further one can throw
     an unchecked exception across the port (seen in a probe, with the server gone after the
     cut; as before v4; the engine makes no such call).
~~~
New:
~~~text
     the restore ends as a success with a smaller count (rulings 209 and 211; BUG-058). What a
     later call on the same folder does after a call that a limit has ended, as after any other
     I/O error, is not promised: if the connection that should replace the cut one cannot be
     made, the next upload to that folder fails with a `MailException`, and a further one can
     throw an unchecked exception across the port (seen in a probe, with the server gone after
     the cut; as before v4; the engine makes no such call).
~~~

**Z-22. [CNTR-007] Rule 7, "Known gaps": the ruling of the close; the record that holds them**
Old:
~~~text
   - **Known gaps (rulings 208 to 211, 213, 215).** They are the accepted limits (1) to (8) of
     CNTR-MODERNIZATION-004's Rule 9, with the same numbers. That rule's limits (9) and (10) (a
     call outside the mail transport; who can cancel a run) are not this contract's. A close
     does not end, or not at once, the calls of 1 to 4, and 5 is the close itself; no time
     limit ends those of 6 to 8.
~~~
New:
~~~text
   - **Known gaps (rulings 208 to 211, 213, 215, 216).** They are the accepted limits (1) to (8)
     of CNTR-MODERNIZATION-004's Rule 9, with the same numbers. That rule's limits (9) and (10)
     (a call outside the mail transport; who can cancel a run) are not this contract's. A close
     does not end, or not at once, the calls of 1 to 4, and 5 is the close itself; no time limit
     ends those of 6 to 8. Bug record BUG-056 gathers the eight and says for each what would end
     it.
~~~

**Z-23. [CNTR-007] Rule 7, known gap 1, case (b): narrow by chance, not for a server that aims for it (reasoned)**
Old:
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
     narrow by chance: it needs a message whose end fills the send buffer just when the network
     stops taking data. A mail server can aim for it, because it decides how many bytes it takes
     (reasoned in the security review of bug record BUG-049; run by nobody). Without a `close()`
     the same state is that of known gap 6. Both cases were seen in probes outside the app, on
     desktop TLS ("What was shown", (b)). In case (b) the read ended by its time-out with both
     implementations; with Conscrypt's engine socket the reading thread ended 117.5 s after the
     close began, and its own close of the connection returned within a millisecond; with the
     desktop Java runtime's TLS the thread then waited in its own close of the connection,
     behind the first close, and had not ended 131 s after the close began; with 8 KiB less in
     the send buffer the close took about 2 ms and released the reader. The file-descriptor kind
     was run nowhere.
~~~

**Z-24. [CNTR-007] Rule 7, known gap 6: the state without a close by the engine as two probes outside the app ran it (ruling 216)**
Old:
~~~text
   - **Known gap 6: a write that the server does not take** has no time limit, and a close ends
     it on an unencrypted connection only (known gap 1). On an encrypted connection the
     library's own close of the connection after an I/O error is such a write too: it runs on
     the caller's thread before the call throws, and it writes the closing alert first. When a
     read has ended by its 120 s behind a full send buffer and no close by the engine came
     first, that close waits, the call does not return, and a later `close()` by the engine does
     not end it (reasoned from the probes of known gap 1; run by nobody; as before v4).
~~~
New:
~~~text
   - **Known gap 6: a write that the server does not take** has no time limit, and a close ends
     it on an unencrypted connection only (known gap 1). On an encrypted connection the
     library's own close of the connection after an I/O error is such a write too: it runs on
     the caller's thread before the call throws, and it writes the closing alert first. When a
     read has ended by its time limit behind a full send buffer and no close by the engine came
     first, that close waits, the call does not return, and a later `close()` by the engine does
     not end it. Seen in two probes outside the app, the planner's and the plan gates', through
     the vendored library on the loopback address, with both desktop TLS implementations and a
     read time-out of 4 s or 5 s in place of the 120 s: after the time-out the calling thread
     stood in the library's own close of the connection; a later close by the app ended nothing,
     and with the desktop Java runtime's TLS it did not return either; the thread returned when
     the server dropped the connection. The same on the code as it was before v4. Not run on
     Android.
~~~

**Z-25. [CNTR-007] Rule 7, "Rule 6 stands": the entry that is not uploaded again (the same date); from when the grace counts; what was measured**
Old:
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
New:
~~~text
   - **Rule 6 stands.** An `appendMessages` call that a close or a time limit ends throws and
     returns no date, and the caller records nothing for that call. The cut can fall before the
     final `OK` of a message is read, or after it: in the search for the new message's id, or at
     a later message of the same call. In the first case the server may have stored the message,
     in the others it has. A later backup then uploads it again (Rule 6, "a message can be
     uploaded twice"). The exception is Rule 6's known gap of the same date: an MMS or a
     call-log entry that has the date of the entry of its kind stored just before it is not
     taken again after such a throw, so that a cut can leave it out of the backup for good; an
     SMS is taken again by the look-back record, with the exception named there (BUG-052). At a
     cancel a second copy needs that what the caller has in flight ("Who closes") does not end
     within the grace, counted from the cancel (for a transport that the engine first uses after
     the cancel: from that first use), and that the close then falls between the last byte of an
     upload and the return of the call: before the confirmation is read or, where the server
     names no id for the new message, in the search that follows it. That needs no slow server:
     an upload that is itself slow does it, and so does one that begins late in the grace
     because the calls before it, the opening of a folder with its logins, took their time; a
     server that is slow to confirm does it too. If the call returns within the grace, the
     message is stored and recorded once. A cancel during an upload is an ordinary event, though
     not a frequent one (CNTR-MODERNIZATION-004, Rule 9, which names where such cancels come
     from). Reasoned from the code and seen in a probe outside the app ("What was shown", (b));
     no test of the app and no run on a device has produced such a cut, and nobody has seen a
     second copy in a mail account. What the check on a device measured, and what is not built:
     CNTR-MODERNIZATION-004, Rule 9; BUG-057.
~~~

**Z-26. [CNTR-007] Rule 7, "Implementations": one that wraps another transport passes `close()` on (the code review's reading; not confirmed by a compile)**
Old:
~~~text
   - **Implementations.** An implementation that makes no connection may keep the default
     `close()`, which does nothing. One that makes connections MUST override it: the default
     does not meet this rule for it. A change of the mail library must preserve this rule
     (Backward compatibility): its adapter must close every connection from another thread,
     refuse new ones, and bound the server's answer.
~~~
New:
~~~text
   - **Implementations.** An implementation that makes no connection and wraps no other
     transport may keep the default `close()`, which does nothing. One that makes connections
     MUST override it: the default does not meet this rule for it. One that wraps another
     transport MUST override it too and pass the call on. A Kotlin class that delegates the port
     with `by` does not pass it on by itself, because the default is a method of a Java
     interface (the code review's reading at bug record BUG-049, not confirmed by a compile; no
     class of the app delegates the port today). A change of the mail library must preserve this
     rule (Backward compatibility): its adapter must close every connection from another thread,
     refuse new ones, and bound the server's answer.
~~~

**Z-27. [CNTR-007] Rule 7, "What was shown": a fourth kind, the check on a device, with what it did not run; the probes of the plan gates' second round; what stays read only**
Old:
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
New:
~~~text
   - **What was shown,** in four kinds that are not to be mixed. (a) By tests of the app (bug
     record BUG-049; ten tests), through the port, with the real adapter and library and real
     sockets on the loopback address, all unencrypted. A close ends a blocked read: a backup
     that is cancelled while it waits for a reply that never comes ends as a cancellation and
     gives its turn back within 5 s, the grace included. The 5 s are asserted and were kept (the
     whole test took 2.3 to 2.5 s in four runs); no fault that was put into the code makes that
     assertion the one that fails. A cancel during an upload that the server confirms half a
     second later cuts nothing: the message is recorded once, the next backup does not upload it
     again, and the thread of the close at a cancel closes nothing. No connection is left open
     after a backup, also after one whose upload the server refused. No connection is opened
     after a close, and every later operation fails with a `MailException`: the check of the
     settings, and a first and a second upload to a folder that was open. The limit for the
     answer cuts off a server that goes on sending whole lines and never ends its answer (with
     the limit set to 1.5 s), and does not cut off an answer whose reads each begin in time
     (with the limit set to 4.5 s: the final reply came 6 s after the transport's last byte and
     was not cut, because its read had begun before the limit ran out). Shown with transport
     doubles, not with the library: a backup cancelled in its second pass closes its second
     transport; a second pass that fails while the run is not cancelled keeps its mapping, and
     its transport is closed once, at the end. That this close runs on the run's own thread and
     inside the turn is asserted by that test, but none of the faults that were put into the
     code to prove the tests moves the close to another thread or behind the turn, so those
     words of the assertion are not proven. Nothing is tried near the 2 s of the grace: the
     server of the tests answers after half a second or never. Every test uploads SMS; that an
     MMS or a call-log entry is recorded only after its upload has returned rests on a reading
     of the same lines. (b) By probes outside the app, on a desktop Java runtime and the
     loopback address; none of them is a test of the app. The planner's (the plan of BUG-049;
     the library's classes, the desktop Java runtime's TLS and the engine kind of socket of
     Conscrypt's desktop build): on a connection that was encrypted from the start (not on one
     encrypted after STARTTLS) a close ended a read, a read in the middle of a record and a
     handshake within milliseconds; it did not end a blocked write, nor did the close return;
     and an idle one closed within a millisecond although its peer never answered the closing
     alert. On an unencrypted connection a close ended a blocked write. One read of an encrypted
     stream stayed blocked for about 20 s under a read time-out of 1 s while a record arrived a
     byte at a time. Twenty go-aheads made the library send a text twenty times. After a limit
     in one message body the later bodies of that folder failed at once, the server answering.
     After a close, three uploads to a folder that was open each failed with the library's
     checked exception; after a cut by the limit for the answer the same folder went on with the
     transport's other connection; with the server gone after that cut, the second upload failed
     with the checked exception and the third threw an unchecked one across the port ("A call
     that a limit ends"). A skip on the watched stream was refused after the limit. A close in
     which the close of one connection throws left none of the other connections open. In a
     model of the worker's helper a reply that came half a second after the cancel was recorded
     and nothing was closed under the work, and a reply that would have come after two and a
     half seconds was cut at 2 s. Without any close by the engine, a read that timed out behind
     a full send buffer was followed by the library's own close on the same thread, which waited
     (known gap 6). The plan gates' (the reports `expert-depth-check.md` and `plan-review.md`
     beside the plan; they ran the planned library code as it stood before ruling 213 changed it
     in three places: the check at the head of the opening of a connection, the skip, and the
     close of every connection although one throws): 30,000 runs of a backup's sequence of calls
     with a close at a random moment (12,500 unencrypted, 6,000 with the desktop Java runtime's
     TLS, 11,500 with Conscrypt's engine socket) left no connection open and never hung, and
     every run that the close cut ended with the library's checked exception and no other; a
     second race run of 6,400 rounds found no operation that succeeded after the close had
     returned. Through the library, with both TLS implementations, a close released a thread
     that waited for a reply within 0.3 to 3.5 ms and one that was opening a connection within
     36.2 ms (unencrypted: 73.5 ms at worst). A blocked write on an encrypted connection was not
     ended, and neither was a read behind a full send buffer: known gap 1, with its figures. At
     the plan gates' second round, on the library code as it was then planned, which is the code
     that was built: the races were forced again (9,500 rounds in the plan review, 23,000 runs
     in the depth check) without a connection left open, a hang or another class of exception;
     the worker's helper, run around the library, recorded an upload that was confirmed 0.3, 1
     and 1.9 s after the cancel and cut, at 2.0 s, one that was confirmed after 2.1 s or never;
     the state of known gap 6 was seen as the planner had seen it, and the same on the code
     before the fix; and in a model of a whole run with assumed delays, cancels at random
     moments left a message on the server unrecorded in none of 400 runs on a fast link and in
     32 of 400 on a mobile-like one, each of them after a cancel in the pass of a run's first
     message. (c) By reading or general knowledge only: a connect and a lookup in flight; the
     adapter's pause; the figure of 300 s, which is the default in the code; the grace near its
     2 s through the worker (the model in (b) is of the helper alone); when a cancel still
     leaves a second copy ("Rule 6 stands": nobody ran a cancel early in a pass of the loop, or
     a large message on a slow link); that the close at a cancel has a thread of its own; that
     `close()` does not throw; the retry after a limit; the login by XOAUTH2 in known gap 8; the
     one place where the library skips on a connection's stream, which no input was found to
     reach; a connection that the library drops without closing it (two paths were read); after
     a close, the calls other than the three of (a): on a folder that was never opened, the list
     and the fetch of messages, and the import's report; a server that works on a search for
     more than 300 s; the third unchecked exception of Error Handling; the same date of an MMS
     or a call-log entry after a cut; a wrapper that does not pass `close()` on; what the limits
     and the grace do on a sleeping phone or in a frozen process; a connection encrypted after
     STARTTLS; a compressed connection; a restore beyond the library's part, and one whose
     server has stopped answering. Which kind of TLS socket Android makes was read in the
     platform's class files and sources (API 24, 26, 28, 29 and 33 to 37; not API 25, 27 and 30
     to 32): the engine kind, which is the one that ran in (b), by default from API 33 (Android
     13) on; at API 24 (Android 7) only the other kind, over the file descriptor, which is also
     the default at API 26, 28 and 29 (Android 8, 9 and 10). That other kind closes in another
     order (it interrupts the pending read and write first) and was run nowhere; and a phone's
     copy of the TLS library can be newer than the files that were read. And everything on
     Android but what (d) names: each of the cases of (b) could differ there. (d) On a device
     (the check of bug record BUG-049, `evidence/device-check.txt` beside its plan: a virtual
     device at API level 36, whose TLS socket is the engine kind by the reading named under (c);
     the owner's mail server over an encrypted connection; the build of the end gate). Ordinary
     backups ended in "Done", no line of a failed close was written, and the login of the next
     backup worked: the two streams and the close at a run's end did no harm there. That the
     connections were closed was not looked at. A manual backup was stopped once after its third
     message had been recorded, and three times in or before its first message. Each time the
     run ended as a cancellation within two seconds of the tap, the next backup was served, and
     no call was cut, because what was in flight ended inside the grace. So the grace was seen
     under the real WorkManager for a run that ends in time, and "Stop" was seen to reach the
     run's job. Not run there: a close under a call in flight, so that a close ends a read on
     Android's TLS is still shown by no run on Android; a replacing start and a stop by the
     system; anything of the known gaps. Measured there: the pass of a backup's first message
     lasted 2.1 to 3.0 s (ten backups), longer than the grace; the passes of later messages
     lasted 0.4 to 1.0 s (142 passes). Whether a message arrived twice in the mail account was
     not looked at: the counts are the app's own, which cannot show a second copy; with no call
     cut, none is expected.
~~~

**Z-28. [CNTR-007] Error Handling: a third known unchecked exception, in a restore (ruling 217 (4); by reading; run by nobody)**
Old:
~~~text
the known
exceptions are two: a malformed reply (Rule 6) and a further call on a folder whose cut connection
could not be replaced (Rule 7, "A call that a limit ends"; v4, CR-024). The adapter translates only the
~~~
New:
~~~text
the known
exceptions are three: a malformed reply (Rule 6); a further call on a folder whose cut
connection could not be replaced (Rule 7, "A call that a limit ends"; v4, CR-024); and, in a
restore, a failure inside the reading of a message's body that is no I/O error, which the
library's parser throws on as an unchecked exception: a body that the MIME parser refuses, and a
`FETCH` reply that names the body before the message's `UID`, which is valid IMAP (by reading,
run by nobody; as before v4; BUG-058).
The adapter translates only the
~~~

**Z-29. [DES-005] Design Validation, the row of BUG-049: what the check on a device saw, and what it did not**
Old:
~~~text
and ends neither a blocked write there nor a read behind a full send buffer (CNTR-MODERNIZATION-007, its Rule 7, "What was shown" and known gap 1). |
~~~
New:
~~~text
and ends neither a blocked write there nor a read behind a full send buffer (CNTR-MODERNIZATION-007, its Rule 7, "What was shown" and known gap 1). On a device, in the check of bug record BUG-049 (a virtual device at API level 36, the owner's encrypted connection): backups with the fixed build ended in "Done", and a manual backup that was stopped four times ended as a cancellation within two seconds of the tap, each time without a cut call; that a close ends a read on Android's TLS was not run there (the same place, (d)). |
~~~

**Z-30. [DES-005] Risks table, the row on a blocked call: the bug records that hold what stays**
Old:
~~~text
are not bounded. The later backups are delayed, not lost |
~~~
New:
~~~text
are not bounded. The later backups are delayed, not lost. What stays open is held by bug records: BUG-056 (no watchdog for the calls that a close or a time limit does not end), BUG-057 (a cancel during the first message of a backup can leave a second copy) and BUG-052 (an MMS or a call-log entry of the same date that a cut upload leaves out) |
~~~

**Z-31. [U-086] Stated limits, 1, the additions of CR-023 and CR-024: the bug records that hold what stays; the measured pass**
Old:
~~~text
when what the run has in flight lasts longer than the 2 s (Rule 9).)
~~~
New:
~~~text
when what the run has in flight lasts longer than the 2 s (Rule 9). Added at the close of bug record BUG-049: what stays open is held by bug records BUG-056 (no watchdog for a blocked write, a full send buffer and the other calls that a close or a time limit does not end) and BUG-057 (a cancel during the first message of a backup can leave a second copy); in the check on a device of BUG-049 the pass of a backup's first message lasted 2.1 to 3.0 s, longer than the 2 s.)
~~~

**Z-32. [CNTR-007] Rule 6: a new known gap, a message whose size cannot be computed (by reading; run by nobody; older than BUG-049; BUG-059)**
Old:
~~~text
     instead of asking for a retry.
   - **Known gap: a message the server refuses every time.** Each backup tries it again
~~~
New:
~~~text
     instead of asking for a retry.
   - **Known gap: a size that cannot be computed.** When the calculation of a message's size
     fails (a read error, or a checked error of the library), the vendored library logs it,
     takes the size for 0 and announces an upload of 0 bytes. What the server then gets and
     answers was not run: if the text cannot be written either, the call throws; an `OK` to the
     empty upload would count as stored, although the message's text is not there. By reading
     (the library's size calculation and its `APPEND`); run by nobody; as before v3 and not
     changed by bug record BUG-049; held by BUG-059.
   - **Known gap: a message the server refuses every time.** Each backup tries it again
~~~

**Z-33. [CNTR-004] Rule 9, "What this rests on": four kinds, with the check on a device**
Old:
~~~text
What this rests on, in three kinds (in full:
~~~
New:
~~~text
What this rests on, in four kinds (in full:
~~~

### Last round (2026-12-25, after the third review pass; ruling 220)

The review of this addition (below, "Third pass: the addition at the close") ended FAIL on one Blocker in words, written twice; the mechanics and the other edits held. Ruling 220 took every point. **Two edits are new, Z-32 and Z-33; no id changed; no old text of Z-1 to Z-31 changed.** Ten new texts differ from the first round's: Z-7, Z-9, Z-10, Z-12, Z-17, Z-18, Z-20, Z-22, Z-25 and Z-28, and with them the blobs after the close-out of the two contracts. The five arguments are the same. The script's first test asks for 33 close-out edits and 75 ids. The reviewer's sections are not edited.

| Point | What changed | Edit |
|-------|--------------|------|
| B-4 ("no run has produced such a cut" is untrue: the depth check's probe of the helper around the library cut such an upload) | The reviewer's words: seen in a probe outside the app, with the server holding the text; no test of the app and no run on a device has produced such a cut; nobody has seen a second copy in a mail account | Z-10, Z-25 |
| Should 32 (the look-back record's exception) | "with the exception that Rule 6 names (two that are the same in date, address and text)"; "with the exception named there" | Z-9, Z-25 |
| Should 33 (what BUG-056 holds) | "gathers the limits (1) to (8) and says for each what would end it"; the table's row asks that the record exists with that content before `close` (ruling 220: the orchestrator writes it so) | Z-12, Z-22; the table |
| Should 34 (a sentence that should point to BUG-059) | A new known gap in Rule 6, "a size that cannot be computed", with its reserve; read again in the code (row 10 above). Put between the gaps "a malformed reply" and "a message the server refuses every time", so that the second one's words "the next gap" still point to "the same date" | Z-32; Z-17 |
| Could 35 ("in three kinds" in Rule 9) | Taken, as an edit of its own: "in four kinds" | Z-33 |
| Could 36 (what shares a date in practice) | Taken, in both contracts: two MMS of the same second; the date of a call-log entry is in milliseconds | Z-9, Z-18 |
| Could 37 ("one more copy at each run") | Taken: one more copy at each attempt, and what comes after that message is held back | Z-20 |
| Could 38 (long lines in Error Handling) | Taken: the new lines are 96 characters at most | Z-28 |
| Observations | Rulings 218 and 219 and the bodies of the bug records: the two open conditions, now with ruling 220. "Before any code had reached it": no edit, as the reviewer says. The two lines of the second output block: run again for this round, with the same results but the counts of the edits |
| Both items 8 | They name ruling 220; that of CNTR-MODERNIZATION-007 names the new known gap and BUG-059 | Z-7, Z-17 |

### The conditions of the close-out table, at `0846512f`

`<end>` is `0846512f`. `<start>` is `4d612040`, the commit the build started from; its code is that of `8e441332`. Run for this addition on 2026-12-25, read-only, in the repository.

| Condition of the table | At `0846512f` |
|------------------------|---------------|
| Searches 1 to 9: 3, 3, 1, 1, 1, 2, 2, 1 and 1 lines | **Met.** 3 (`BW:217`, `:533`, `WC:92`); 3 (`BW:161`, `:326`, `:541`); 1 (`Adapter:286`); 1 (`Port:151`); 1 (`Store:64`); 2 (`Conn:109`, `:125`); 2 (`Store:393`, `:414`); 1 (`NOTICE:27`); 1 (`WC:96`) |
| Searches 10 to 13: 1 line each | **Met.** `WC:62`; `WC:109`; `Conn:829`; `Store:415` |
| "Not touched": `RestoreWorker.kt`, `ImapFolder.java`, `BackupTurn.kt`, `RemoteStore.java` | **Met.** `git diff --numstat 4d612040 0846512f` for the four prints nothing |
| The adapter's pair | **Met.** `9 0` |
| The three stop cases | **None arose** |
| The tests that the rows name, and the ten tests of `HungConnectionTest`, passed in the end gate with 0 failed tests; QA's own run | **Met.** `evidence/I4-gate.txt`: `HungConnectionTest tests=10 failures=0`; `tests=1116 failures=0 errors=0 skipped=2`. `qa-results.md` reports its own run with the same figures. This addition ran no test |
| QA reports AC-1, AC-2 and AC-3 in the words of the plan's section 8 as the amendment current at the build has them, neither AC-1 nor AC-2 as fully met | **Met.** `qa-results.md` has the three sentences of Amendment A4, with "1.5 s and 4.5 s" and "needs no slow server", and reports AC-1 and AC-2 as met in part |
| Rulings 208 to 215 stand in the decision appendix, each in the singular | **Met.** One line each at `0846512f`; ruling 213 is named on two lines of Record 98 |
| **Rulings 216 to 220** (asked for by the table since this addition: Z-15, Z-22, Z-24, Z-28 and both items 8 cite 216, 217, 219 or 220) | **216 and 217: met** (Record 99). **218, 219 and 220: missing.** The orchestrator writes them into the appendix (Record 100), each named once in the singular, before `close` |
| The documents of the close-out are as this record and CR-024 left them | **Met.** At `HEAD` the five have the blobs of CR-024's table, "End, LF" |
| **New:** nothing of the app changed since `<end>`; BUG-056 to BUG-059 exist and hold what the edits say they hold; the device check is in the evidence | **The first and the third: met** (`HEAD` is `0846512f`; the device check has the blob `cbfc96ed…`). **The second: open.** The four records are scaffolds that are not committed yet. Before `close` their bodies are written, and that of BUG-056 names each of the limits (1) to (8) and says for each what would end it (ruling 220; Z-12 and Z-22 say that it does) |

### The script: what changed

| Place | Before | Now |
|-------|--------|-----|
| The description at its head, `closeout` | "applies Z-1 to Z-6 … Each of the four documents" | "applies the close-out edits, Z-1 to Z-33 … Each of the five documents" |
| The description, `close` | "writes the four documents" | "writes the five documents" |
| The first test | `len(close) == 6`, `== 48`, `len(part2) == 4` | `len(close) == 33`, `== 75`, `len(part2) == 5` |
| After the simulation, in `closeout` and `close` | - | one line is printed: "after the close-out, LF form:" and the five blobs |

Nothing else of the script changed. **The modes `check`, `apply` and `applied` can no longer end in `bad 0`:** they start from the documents as they were before Part 1, and Part 1 is applied and was corrected by CR-024. They are left as they are. `closeout` and `close` are the two modes that are run.

### How the close-out is run

From a folder outside every repository, with the script taken from this record as it now stands:

```text
python -I -X utf8 cr023.py <repository> closeout <record> CNTR-004=0e6853457dc92878ee8f56f133aa76cd6b17c6e8 CNTR-007=838ed82118dda0fd40951e3977f06d67b6d3c080 DES-005=75b4b925dda1a6c4c45af15a0f797bcdd3ad449d DES-009=6f81ab6b5c63dd640edb701dde2927ca4946f314 U-086=45a0d5761a3f8e9248f0325677cade52e16ca2d2
python -I -X utf8 cr023.py <repository> close <record> CNTR-004=0e6853457dc92878ee8f56f133aa76cd6b17c6e8 CNTR-007=838ed82118dda0fd40951e3977f06d67b6d3c080 DES-005=75b4b925dda1a6c4c45af15a0f797bcdd3ad449d DES-009=6f81ab6b5c63dd640edb701dde2927ca4946f314 U-086=45a0d5761a3f8e9248f0325677cade52e16ca2d2
```

`<record>` is the path of this record. The five arguments are the blobs of the documents at `HEAD` (LF form): the four that CR-024 lists, and that of story U-086 as CR-024 left it, which the close-out touches for the first time. **This takes the place of the command line of the earlier addition, which has four arguments.** `closeout` writes nothing; `close` writes the five documents only if nothing is `BAD`. After `close`, `git hash-object` of the five gives the blobs "After close-out" below.

**Before `close`:** rulings 218, 219 and 220 in the decision appendix, and the bodies of the four bug records (the two open conditions above). The review that ruling 219 (3) asks for is done (below, "Third pass"); this text is the one after its last round.

### The output on copies

Run on 2026-12-25 on copies of the documents as they stand at `HEAD`, in a scratch folder outside the repository, with the script taken from this record. `closeout` with the five arguments, in full; the last line, in brackets, is the author's note:

```text
ok  paths, edits, close-out edits and blobs read from the record
ok  CNTR-004 is as expected before the close-out; blob, LF form 0e6853457dc92878ee8f56f133aa76cd6b17c6e8
ok  CNTR-007 is as expected before the close-out; blob, LF form 838ed82118dda0fd40951e3977f06d67b6d3c080
ok  DES-005 is as expected before the close-out; blob, LF form 75b4b925dda1a6c4c45af15a0f797bcdd3ad449d
ok  DES-009 is as expected before the close-out; blob, LF form 6f81ab6b5c63dd640edb701dde2927ca4946f314
ok  U-086 is as expected before the close-out; blob, LF form 45a0d5761a3f8e9248f0325677cade52e16ca2d2
ok  Z-1 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-2 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-3 CNTR-007 old at start 1, old before 1, new before 1; old after 0, new after 1
ok  Z-4 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-5 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-6 DES-009 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-7 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-8 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-9 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-10 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-11 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-12 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-13 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-14 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-15 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-16 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-17 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-18 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-19 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-20 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-21 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-22 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-23 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-24 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-25 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-26 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-27 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-28 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-29 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-30 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-31 U-086 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-32 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-33 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  close-out: reverse order gives the same texts
ok  close: CR-018 X-6 finds its old text once
ok  close: the current versions are v7 and v4
ok  close: close() in the port, Rule 7, the old limit, the bug record's front matter: 1 1 0 1
ok  close: the six further searches of the plan's start condition C2: yes yes yes yes yes yes
ok  close: notes of open code: 0 0 0 0 0
after the close-out, LF form: CNTR-004=4aaa74f29ed88d9394dbfc4221150287a9af5e25 CNTR-007=b5bedcb93ca1e4968dcbbb3e8a595b3578c72cc2 DES-005=b55e1f086820b858b72301ee73d861a7d4a01087 DES-009=a149b3e01aac7a764ec9acabaa1969d10db484d3 U-086=07bdefd20be628dd97a3d5022e45bc6fe6765f2a
mode closeout texts 42 close-out 33 bad 0
(exit code 0)
```

Then, on the same copies (the last lines of each; the lines that begin with `$` and the lines in brackets are the author's notes):

```text
$ cr023.py <copies> closeout <record>          (without the arguments)
mode closeout texts 42 close-out 33 bad 5
(exit code 1)
$ cr023.py <copies> closeout <record> <the four arguments of CR-024>          (without the fifth)
mode closeout texts 42 close-out 33 bad 1
(exit code 1)
$ cr023.py <copies> close <record> <the five arguments>
after the close-out, LF form: CNTR-004=4aaa74f29ed88d9394dbfc4221150287a9af5e25 CNTR-007=b5bedcb93ca1e4968dcbbb3e8a595b3578c72cc2 DES-005=b55e1f086820b858b72301ee73d861a7d4a01087 DES-009=a149b3e01aac7a764ec9acabaa1969d10db484d3 U-086=07bdefd20be628dd97a3d5022e45bc6fe6765f2a
written: 5 documents
mode close texts 42 close-out 33 bad 0
(exit code 0)
$ cr023.py <copies> close <record> <the five arguments>          (a second time)
mode close texts 42 close-out 33 bad 71
(exit code 1)
$ cr023.py <copies> check          (Part 1 is applied: this mode can no longer pass)
mode check texts 42 close-out 33 bad 177
(exit code 1)
```

Nothing was written to the repository; only `closeout` was run there, read-only, and gave the same lines.

### The blobs after the close-out

| Document | LF form | Working copy |
|----------|---------|--------------|
| CNTR-MODERNIZATION-004 | `4aaa74f29ed88d9394dbfc4221150287a9af5e25` | `ffbb4f1d27c786c7938aba05748ae7e01e214201` |
| CNTR-MODERNIZATION-007 | `b5bedcb93ca1e4968dcbbb3e8a595b3578c72cc2` | `0d7203dac763abeae15eeb9d15e3bcb1f350675e` |
| DES-MODERNIZATION-005 | `b55e1f086820b858b72301ee73d861a7d4a01087` | `70a9fcdc909ffbf3f68eb6a0cd5946fece72b497` |
| DES-MODERNIZATION-009 | `a149b3e01aac7a764ec9acabaa1969d10db484d3` | `e2edf6cb1cc82108ebae28e0618e147a3fd7d3ab` |
| Story U-086 | `07bdefd20be628dd97a3d5022e45bc6fe6765f2a` | `e3830cf0612adada4ce66da5fc3f358fd1f32077` |

They are the columns "After close-out" of the table of blobs below, which were computed again. The other columns of that table are as the fourth round and the earlier addition left them. Line endings are kept: the three CRLF documents stay CRLF, DES-MODERNIZATION-009 keeps LF in three lines and story U-086 in forty-nine.

### Not verified

- **Nothing of the app was built or run** for this addition: no Gradle, test, device or network. The thirteen searches and the two numstat calls were run in the repository, read-only.
- **No probe was repeated.** The state without a cancel, the races, the helper near the 2 s and the model of second copies are the planner's and the plan gates' runs; their figures are taken from the plan, from the depth check's second round and from the bug record's tenth note.
- **The device check is the orchestrator's record,** read with QA's reading of it. Nothing on the device was seen by this addition. The mail account's label was read by nobody.
- **Read again for this addition** are the code lines that rows 2, 3 and 4 name, and `WorkerCancellation.kt:56-116`. Everything else of rows 7 and 9 is the reports' reading or reasoning, taken with its reserve.
- **That a Kotlin class which delegates with `by` does not pass a Java default method on** is the code review's statement; nobody compiled it.
- **Rulings 218, 219 and 220 are not in the decision appendix.** 218 and 219 were read in the bug record's eleventh and twelfth note; ruling 220 was given to this addition's author by the orchestrator and is not written anywhere in the repository yet.
- **BUG-056 to BUG-059 are cited by id.** Their bodies were not read (they are not written yet); what each holds is taken from ruling 219 (1).

---

## Order of application

A, C, D, E, F, T, W, V in any order; the script tries both directions. **Before** BUG-049's plan gates and before its start commit: the plan's start condition C1 wants a start commit that holds the implemented change record and no later change of the documents it reads. Z-1 to Z-6, in any order, **after** its `<end>`.

- A-2, A-3 and A-4 change the labels of three neighbouring bullets. Each old text names its own version and date, so each finds its text after the others.
- A-4 and A-5 change the two ends of one line and share no word.
- A-5 puts the list of open code before the heading "### Changelog" and the entry of v7 after it, in one edit, as CR-021 did for its note (its C-5). Z-1 takes the list out again and keeps the heading.
- C-5 and C-6 are as A-2 and A-3; C-7 is as A-5.
- Where an edit only adds words at the end of a line or a block, its old text takes in the beginning of what follows, so that the old text is gone afterwards.

---

## Applier's check

### The script

Save it as `cr023.py` in a folder outside every repository and run it from there. It reads edits, paths and blobs from this record. A document keeps its own line endings, mixed ones too; an inserted line gets the ending of its place.

```python
"""CR-023 applier. Usage, from a folder outside every repository:
   python -I -X utf8 cr023.py <root> check|apply|applied|closeout|close [record [KEY=blob ...]]
<root>:   the repository, or a folder with copies of the documents under the same relative paths.
check:    applies Part 1 in memory, both ways round, compares the blobs, simulates the close-out.
apply:    the same check; writes the nine documents only if nothing is bad.
applied:  reads the documents as they are: old texts gone, new texts once, end blobs.
closeout: at BUG-049's close, applies the close-out edits, Z-1 to Z-33, in memory, both ways round. Writes
          nothing. Each of the five documents must have its recorded end blob (LF form), or the one given
          as KEY=blob.
close:    the same; writes the five documents only if nothing is bad."""
import hashlib, os, re, sys
here = os.path.abspath(os.getcwd())
while True:
    if os.path.exists(os.path.join(here, '.git')): sys.exit('stop: the current directory is inside a repository')
    if os.path.dirname(here) == here: break
    here = os.path.dirname(here)
if len(sys.argv) < 3 or sys.argv[2] not in ('check', 'apply', 'applied', 'closeout', 'close'): sys.exit(__doc__)
root, mode = sys.argv[1], sys.argv[2]
REC = 'sdlc/artifacts/build/change-records/CR-023-a-backup-run-closes-its-mail-connections-before-bug-049.md'
X6 = 'These states are read in the library, not observed on a device; story U-073 observes them.'
OLD_LIMIT = 'Accepted limit: while a call of such a run is blocked, later backups wait'
def raw(p):
    with open(p, 'rb') as f: return f.read().decode('utf8')
def lf(t): return t.replace('\r\n', '\n')
def blob(t): return hashlib.sha1(b'blob %d\0' % len(t.encode('utf8')) + t.encode('utf8')).hexdigest()
def style(t):
    n, c = t.count('\n'), t.count('\r\n')
    return 'lf' if c == 0 else 'crlf' if c == n else 'mixed'
rec = lf(raw(sys.argv[3] if len(sys.argv) > 3 else os.path.join(root, REC)))
given = dict(a.split('=', 1) for a in sys.argv[4:])
paths = dict(re.findall(r'^\| `([A-Z]+-\d+)` \| `(sdlc/[^`]+)` \|', rec, re.M))
# key -> line endings of the working copy; start LF, start working copy, end LF, end working copy, close LF, close working copy
want = {k: (s, re.findall(r'`(\w{40})`', r)) for k, s, r in re.findall(r'^\| `([A-Z]+-\d+)` blobs \| (\w+) (\|.*)$', rec, re.M)}
rows = re.findall(r'^\*\*([A-Z]-\d+)\. \[([A-Z]+-\d+)\][^\n]*\*\*\nOld:\n~~~text\n(.*?)\n~~~\n'
                  r'New:\n~~~text\n(.*?)\n~~~$', rec, re.M | re.S)
edits, close = [r for r in rows if r[0][0] != 'Z'], [r for r in rows if r[0][0] == 'Z']
part1, part2 = sorted({r[1] for r in edits}), sorted({r[1] for r in close})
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
        # Z-3 only deletes: its new text is the end of its old one. A-12 and D-5 only add: their old text stays.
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
def marks(text, stage):
    c4, c7 = lf(text['CNTR-004']), lf(text['CNTR-007'])
    test(c4.count(X6) == 1, stage + ': CR-018 X-6 finds its old text once')
    if stage == 'start': return
    v = (len(re.findall(r'^- \*\*Current version:\*\* v7 ', c4, re.M)), len(re.findall(r'^- \*\*Current version:\*\* v4 ', c7, re.M)))
    test(v == (1, 1), stage + ': the current versions are v7 and v4')
    # what start condition C2 of BUG-049's plan reads
    front = lf(text['BUG-049']).split('\n---\n')[0]
    c2 = (c7.count('- close(): void'), len(re.findall(r'^7\. \*\*', c7, re.M)), c4.count(OLD_LIMIT), front.count('CNTR-MODERNIZATION-007'))
    test(c2 == (1, 1, 0, 1), stage + ': close() in the port, Rule 7, the old limit, the bug record\'s front matter: %d %d %d %d' % c2)
    six = [('Current version:** v7', c4), ('(10) A stop by the system does not reach', c4), ('on which the run has called an operation', c4),
           ('Current version:** v4', c7), ('Known gap 8: a go-ahead that is repeated', c7), ('MUST close each transport it has used for a backup', c7)]
    yes = [any(s in l for l in d.split('\n')) for s, d in six]
    test(all(yes), stage + ': the six further searches of the plan\'s start condition C2: ' + ' '.join('yes' if y else 'no' for y in yes))
    notes = (c4.count('Code not yet at v'), c4.count('> - **K-'), c7.count('Code not yet at v'),
             lf(text['DES-009']).count('Not in the code until'), lf(text['DES-005']).count('until it is done the notes of open code'))
    test(notes == ((1, 1, 1, 1, 1) if stage == 'end' else (0, 0, 0, 0, 0)), stage + ': notes of open code: %d %d %d %d %d' % notes)
def closing(text):
    out = run(text, close, True)
    test(run(text, close[::-1], False) == out, 'close-out: reverse order gives the same texts')
    marks(out, 'close')
    return out
def store(text, keys):
    for k in keys:
        with open(os.path.join(root, paths[k]), 'wb') as f: f.write(text[k].encode('utf8'))
    print('written: %d documents' % len(keys))
test(len(paths) == 9 and len(edits) == 42 and len(close) == 33 and len({r[0] for r in rows}) == 75
     and all(r[1] in paths for r in rows) and all('..' not in p for p in paths.values())
     and len(want) == 8 and all(len(w) == 6 for kind, w in want.values()) and len(part1) == 9 and len(part2) == 5,
     'paths, edits, close-out edits and blobs read from the record')
start = {k: raw(os.path.join(root, p)) for k, p in paths.items()}
if mode in ('closeout', 'close'):
    for k in part2:
        now, base = blob(lf(start[k])), given.get(k, want[k][1][2])
        test(now == base, k, 'is as expected before the close-out; blob, LF form', now)
    out = closing(start)
    print('after the close-out, LF form:', ' '.join('%s=%s' % (k, blob(lf(out[k]))) for k in part2))
    if mode == 'close' and not bad: store(out, part2)
elif mode == 'applied':
    for i, k, o, n in edits: test((lf(start[k]).count(o), lf(start[k]).count(n)) == (n.count(o), 1), i, k, 'old text gone (A-12, D-5: stays), new text once')
    compare(start, 2, 'end')
    marks(start, 'end')
else:
    compare(start, 0, 'start')
    marks(start, 'start')
    end = run(start, edits, True)
    test(run(start, edits[::-1], False) == end, 'reverse order gives the same texts')
    compare(end, 2, 'end')
    marks(end, 'end')
    compare(closing(end), 4, 'close')
    if mode == 'apply' and not bad: store(end, part1)
print('mode', mode, 'texts', len(edits), 'close-out', len(close), 'bad', bad)
sys.exit(1 if bad else 0)
```

- **Before applying:** `python -I -X utf8 cr023.py <repository> check` ends in `bad 0`, exit code 0.
- **Applying:** `… apply` ends in `written: 9 documents` and `bad 0`; then `… applied` ends in `bad 0`. A further `check` reports `BAD`, as it must.
- **At BUG-049's close:** `… closeout`, then `… close` (`written: 4 documents`; since the addition at the close of BUG-049: `written: 5 documents`, with five arguments). Both refuse a document that has changed since `apply`, unless its present blob is given as `KEY=<blob>` after the record's path.

**What the script also tests, at the end of Part 1,** because the plan's start condition C2 reads it with four searches: `- close(): void` stands once in CNTR-MODERNIZATION-007; one line there begins `7. **`; the old limit of Rule 9 ("Accepted limit: while a call of such a run is blocked, later backups wait") is gone from CNTR-MODERNIZATION-004; the bug record's front matter names CNTR-MODERNIZATION-007 once. The output line gives the four counts: `1 1 0 1`. Since the plan's Amendment A2 that start condition reads six more things, each a text that must stand on one line: "Current version:** v7", "(10) A stop by the system does not reach" and "on which the run has called an operation" in CNTR-MODERNIZATION-004; "Current version:** v4", "Known gap 8: a go-ahead that is repeated" and "MUST close each transport it has used for a backup" in CNTR-MODERNIZATION-007. The script tests them too, and its line says `yes` six times.

### The blobs

| Document | Line endings | Start, LF | Start, working copy | End, LF | End, working copy | After close-out, LF | After close-out, working copy |
|----------|--------------|-----------|---------------------|---------|-------------------|---------------------|-------------------------------|
| `CNTR-004` blobs | crlf | `dfdcd6cebd814ff8ab3f72c9902b364f2126e2af` | `64e13bf953b9834c02abd16cfb44627136b1cacf` | `62ba00722c11cca5d40cd2d467d634d7720db2a0` | `321404d5f5b7b0ef080eb1ba53c1e19d534a191c` | `4aaa74f29ed88d9394dbfc4221150287a9af5e25` | `ffbb4f1d27c786c7938aba05748ae7e01e214201` |
| `CNTR-007` blobs | crlf | `75d92c8898107aa1d53bf1e475b7bef611c68bef` | `3838e8169f62198258930fbc3b55b1fc88c8b7cf` | `4711147bb520be4223ae17f8f3e302dbe102c3cf` | `b96eec476c4805098f8499e7f8d21ed749bd7ae7` | `b5bedcb93ca1e4968dcbbb3e8a595b3578c72cc2` | `0d7203dac763abeae15eeb9d15e3bcb1f350675e` |
| `DES-005` blobs | crlf | `042a1408bf15d734b8c658a70d4cfcf31ea47e10` | `60e53f77769e3650cb17d096f1f0056729c25205` | `943692ca8ce71423a2ae1db60a51a6e77e7e68c1` | `05122699fcac302590d7f8fefc8c852acf193415` | `b55e1f086820b858b72301ee73d861a7d4a01087` | `70a9fcdc909ffbf3f68eb6a0cd5946fece72b497` |
| `DES-009` blobs | mixed | `1c55b84bcbd195c175027080f35618adba4966bc` | `1e4437fa968a4aa3eb73b46cd25d708edfaeeb0f` | `fc94aec9e82125e7f558553dd4153560d0b213f9` | `74dda7bbc1636ea730edea6c3345170efe63c03d` | `a149b3e01aac7a764ec9acabaa1969d10db484d3` | `e2edf6cb1cc82108ebae28e0618e147a3fd7d3ab` |
| `DES-014` blobs | lf | `8c8e91645854ff1e697f4357319972602b91689f` | `8c8e91645854ff1e697f4357319972602b91689f` | `fed55ddae217f9977a76087c46c80fb65584169d` | `fed55ddae217f9977a76087c46c80fb65584169d` | `fed55ddae217f9977a76087c46c80fb65584169d` | `fed55ddae217f9977a76087c46c80fb65584169d` |
| `U-086` blobs | mixed | `83e7feb7a882febd9cc3ea6211f74c68db7ce389` | `aa9b6eaf4c8ed748db5f124bedaab03ef6c08f2b` | `e48497bc7db70f237b4d4a6368df2ca8f38cd0f3` | `c39b03227e8a6a5a700ac6137a706783b85b706a` | `07bdefd20be628dd97a3d5022e45bc6fe6765f2a` | `e3830cf0612adada4ce66da5fc3f358fd1f32077` |
| `CR-005` blobs | lf | `6852580d9dd677d43f78f0f84cc4f3c3e3b2cc29` | `6852580d9dd677d43f78f0f84cc4f3c3e3b2cc29` | `5c5a93227a37d71eec9ac75f53733e4da2a10e7e` | `5c5a93227a37d71eec9ac75f53733e4da2a10e7e` | `5c5a93227a37d71eec9ac75f53733e4da2a10e7e` | `5c5a93227a37d71eec9ac75f53733e4da2a10e7e` |
| `CR-006` blobs | lf | `b672b093be778d23d91501d8e94a7e8a16cd5a5b` | `b672b093be778d23d91501d8e94a7e8a16cd5a5b` | `9e180694fac28f2c44b5328d76003567692b36bd` | `9e180694fac28f2c44b5328d76003567692b36bd` | `9e180694fac28f2c44b5328d76003567692b36bd` | `9e180694fac28f2c44b5328d76003567692b36bd` |

**How they were computed:** the nine documents were copied from the working copy to a scratch folder outside the repository, and the script was run on the copies (`apply`, then `close`). "Working copy" is `git hash-object --no-filters` of the copy; "LF" is the same on the text with every CRLF turned into LF. For all eight documents the start values, LF, equal the blobs of `HEAD` (`git ls-files -s`). Four documents are not changed by the close-out; their last two columns repeat the end values. The script compares the working-copy form only when a document's line endings are of the recorded kind; in a checkout with other line endings only the LF columns are compared.

**The bug record's file is not compared by blob:** it has uncommitted changes that belong to the orchestrator and to the framework's hooks. Its two old texts must be there once, which the script tests. As it is today (LF: `a5b0cdef4c392a1548b6e7bf357343885e295053`), W-1 and W-2 give `49592345ebe3239c4bf4b1c0d8705ddae1d818b8`.

If a hook of the framework changes `updated_at` when a document is written, `applied` reports a wrong blob; `git diff` must then show that line as the only surplus.

### The output

Run on 2026-12-25, in the fourth round, on fresh scratch copies, with the script taken out of this record.

```text
$ cr023.py <copies> check
ok  paths, edits, close-out edits and blobs read from the record
ok  CNTR-004 start blob, LF form dfdcd6cebd814ff8ab3f72c9902b364f2126e2af
ok  CNTR-004 start blob, working copy (crlf) 64e13bf953b9834c02abd16cfb44627136b1cacf
ok  CNTR-007 start blob, LF form 75d92c8898107aa1d53bf1e475b7bef611c68bef
ok  CNTR-007 start blob, working copy (crlf) 3838e8169f62198258930fbc3b55b1fc88c8b7cf
ok  DES-005 start blob, LF form 042a1408bf15d734b8c658a70d4cfcf31ea47e10
ok  DES-005 start blob, working copy (crlf) 60e53f77769e3650cb17d096f1f0056729c25205
ok  DES-009 start blob, LF form 1c55b84bcbd195c175027080f35618adba4966bc
ok  DES-009 start blob, working copy (mixed) 1e4437fa968a4aa3eb73b46cd25d708edfaeeb0f
ok  DES-014 start blob, LF form 8c8e91645854ff1e697f4357319972602b91689f
ok  DES-014 start blob, working copy (lf) 8c8e91645854ff1e697f4357319972602b91689f
ok  U-086 start blob, LF form 83e7feb7a882febd9cc3ea6211f74c68db7ce389
ok  U-086 start blob, working copy (mixed) aa9b6eaf4c8ed748db5f124bedaab03ef6c08f2b
ok  CR-005 start blob, LF form 6852580d9dd677d43f78f0f84cc4f3c3e3b2cc29
ok  CR-005 start blob, working copy (lf) 6852580d9dd677d43f78f0f84cc4f3c3e3b2cc29
ok  CR-006 start blob, LF form b672b093be778d23d91501d8e94a7e8a16cd5a5b
ok  CR-006 start blob, working copy (lf) b672b093be778d23d91501d8e94a7e8a16cd5a5b
ok  start: CR-018 X-6 finds its old text once
ok  A-1 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  A-2 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  A-3 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  A-4 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  A-5 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  A-6 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  A-7 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  A-8 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  A-9 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  A-10 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  A-11 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  A-12 CNTR-004 old at start 1, old before 1, new before 0; old after 1, new after 1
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
ok  C-13 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  D-1 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  D-2 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  D-3 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  D-4 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  D-5 DES-005 old at start 1, old before 1, new before 0; old after 1, new after 1
ok  E-1 DES-009 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  E-2 DES-009 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  F-1 DES-014 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  F-2 DES-014 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  T-1 U-086 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  T-2 U-086 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  T-3 U-086 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  T-4 U-086 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  W-1 BUG-049 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  W-2 BUG-049 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  V-1 CR-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  V-2 CR-006 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  reverse order gives the same texts
ok  CNTR-004 end blob, LF form 62ba00722c11cca5d40cd2d467d634d7720db2a0
ok  CNTR-004 end blob, working copy (crlf) 321404d5f5b7b0ef080eb1ba53c1e19d534a191c
ok  CNTR-007 end blob, LF form 4711147bb520be4223ae17f8f3e302dbe102c3cf
ok  CNTR-007 end blob, working copy (crlf) b96eec476c4805098f8499e7f8d21ed749bd7ae7
ok  DES-005 end blob, LF form 943692ca8ce71423a2ae1db60a51a6e77e7e68c1
ok  DES-005 end blob, working copy (crlf) 05122699fcac302590d7f8fefc8c852acf193415
ok  DES-009 end blob, LF form fc94aec9e82125e7f558553dd4153560d0b213f9
ok  DES-009 end blob, working copy (mixed) 74dda7bbc1636ea730edea6c3345170efe63c03d
ok  DES-014 end blob, LF form fed55ddae217f9977a76087c46c80fb65584169d
ok  DES-014 end blob, working copy (lf) fed55ddae217f9977a76087c46c80fb65584169d
ok  U-086 end blob, LF form e48497bc7db70f237b4d4a6368df2ca8f38cd0f3
ok  U-086 end blob, working copy (mixed) c39b03227e8a6a5a700ac6137a706783b85b706a
ok  CR-005 end blob, LF form 5c5a93227a37d71eec9ac75f53733e4da2a10e7e
ok  CR-005 end blob, working copy (lf) 5c5a93227a37d71eec9ac75f53733e4da2a10e7e
ok  CR-006 end blob, LF form 9e180694fac28f2c44b5328d76003567692b36bd
ok  CR-006 end blob, working copy (lf) 9e180694fac28f2c44b5328d76003567692b36bd
ok  end: CR-018 X-6 finds its old text once
ok  end: the current versions are v7 and v4
ok  end: close() in the port, Rule 7, the old limit, the bug record's front matter: 1 1 0 1
ok  end: the six further searches of the plan's start condition C2: yes yes yes yes yes yes
ok  end: notes of open code: 1 1 1 1 1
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
ok  CNTR-004 close blob, LF form 07ec95bbda0d0c9352b03f981492e039365a758f
ok  CNTR-004 close blob, working copy (crlf) a55df996bcff7923f5d5e4ff215fb57d8abec66b
ok  CNTR-007 close blob, LF form ba22996b7421ffee7a424d3ec41a6180cd9df11b
ok  CNTR-007 close blob, working copy (crlf) 468deb73ebcec1d768b6d3959ca4f75ecdadd955
ok  DES-005 close blob, LF form 3bfbc39ce62933cec827168e0bf7a730ea055008
ok  DES-005 close blob, working copy (crlf) 55f6375ff5259f5e2d13a5c62a80e8fb6020fdbb
ok  DES-009 close blob, LF form b28d7a80c8e15264ba1cad9182648d06a59402b0
ok  DES-009 close blob, working copy (mixed) 9f7f766380af512ece63c704e658f8d48a983ce7
ok  DES-014 close blob, LF form fed55ddae217f9977a76087c46c80fb65584169d
ok  DES-014 close blob, working copy (lf) fed55ddae217f9977a76087c46c80fb65584169d
ok  U-086 close blob, LF form e48497bc7db70f237b4d4a6368df2ca8f38cd0f3
ok  U-086 close blob, working copy (mixed) c39b03227e8a6a5a700ac6137a706783b85b706a
ok  CR-005 close blob, LF form 5c5a93227a37d71eec9ac75f53733e4da2a10e7e
ok  CR-005 close blob, working copy (lf) 5c5a93227a37d71eec9ac75f53733e4da2a10e7e
ok  CR-006 close blob, LF form 9e180694fac28f2c44b5328d76003567692b36bd
ok  CR-006 close blob, working copy (lf) 9e180694fac28f2c44b5328d76003567692b36bd
mode check texts 42 close-out 6 bad 0
exit 0

$ cr023.py <copies> closeout        (before apply)
BAD CNTR-004 is as expected before the close-out; blob, LF form dfdcd6cebd814ff8ab3f72c9902b364f2126e2af
BAD CNTR-007 is as expected before the close-out; blob, LF form 75d92c8898107aa1d53bf1e475b7bef611c68bef
BAD DES-005 is as expected before the close-out; blob, LF form 042a1408bf15d734b8c658a70d4cfcf31ea47e10
BAD DES-009 is as expected before the close-out; blob, LF form 1c55b84bcbd195c175027080f35618adba4966bc
(12 lines BAD for Z-1 to Z-6, forwards and backwards)
BAD close: the current versions are v7 and v4
BAD close: close() in the port, Rule 7, the old limit, the bug record's front matter: 0 0 1 0
BAD close: the six further searches of the plan's start condition C2: no no no no no no
mode closeout texts 42 close-out 6 bad 19
exit 1

$ cr023.py <copies> close        (before apply)
mode close texts 42 close-out 6 bad 19
exit 1
(nothing written)

$ cr023.py <copies> apply
written: 9 documents
mode apply texts 42 close-out 6 bad 0
exit 0

$ cr023.py <copies> applied
mode applied texts 42 close-out 6 bad 0
exit 0

$ cr023.py <copies> check        (again, on the changed copies)
mode check texts 42 close-out 6 bad 112
exit 1

$ cr023.py <copies> apply        (again)
mode apply texts 42 close-out 6 bad 112
exit 1
(nothing written)

$ cr023.py <copies> closeout
mode closeout texts 42 close-out 6 bad 0
exit 0

$ cr023.py <second copies; the line "- one line more" added at the end of CNTR-004, with a CRLF> close
BAD CNTR-004 is as expected before the close-out; blob, LF form bfdc1ba8388d55bb5f9a5a9b184a05f302d173f2
mode close texts 42 close-out 6 bad 1
exit 1
(nothing written)

$ cr023.py <second copies> close <record> CNTR-004=bfdc1ba8388d55bb5f9a5a9b184a05f302d173f2
written: 4 documents
mode close texts 42 close-out 6 bad 0
exit 0
(the added line is kept, with its CRLF)

$ cr023.py <copies> close
written: 4 documents
mode close texts 42 close-out 6 bad 0
exit 0

$ cr023.py <copies> close        (again)
mode close texts 42 close-out 6 bad 16
exit 1
(nothing written)
```

`check` was also run read-only against the repository from the scratch folder: `mode check texts 42 close-out 6 bad 0`, exit code 0; `git status --short` showed the same entries before and after. Started from inside the repository, the script stops at once.

After `apply` and after `close` the copies kept their line endings: CRLF throughout in the three documents that have it; in DES-MODERNIZATION-009 the same three LF lines; in story U-086 48 LF lines (its 47 and the inserted line of T-1); in the bug record 29 (its 26 and the three inserted lines of W-1). After `apply` the front matter of all nine copies, and of this record, loads as YAML. The current texts that CR-005 and CR-006 quote from CNTR-MODERNIZATION-007 (six passages) each stand once in the amended copy.

---

## A reading of the two contracts as amended

Both contracts were read in full at `51537844`. The changed passages were read again on the scratch copies after `apply`, in each of the three rounds.

| Clause | Against the new texts |
|--------|-----------------------|
| CNTR-004, INV-1 to INV-4; Rules 1 to 6 and 8 | Stand. None speaks of a blocked call or of the mail transport. INV-3: a call that a time limit ends is a retry under it (A-8); a cancelled run does not meet its cap, which stays true for the new case (A-9) |
| CNTR-004, Rule 4b | Stands. The switch-off cancels no running job, so it closes no transport. A run that still waits for its turn has created no transport: the transport is created inside the turn (`BW:154`, `:202`) |
| CNTR-004, Rule 9, "counts as busy until it has returned" | Stands. The turn is still given back only when the run returns; the close makes that return come |
| CNTR-004, Error Handling: "Cancellation is terminal, not failure"; "A cancel and a system stop end differently"; "Process death is not an error" | Stand. A run that a stop of the system cancels while it waits for the server ends as a cancellation and returns no `Result`; the work goes back to `ENQUEUED`, as the bullet says |
| CNTR-004, the figures | 5 s stands in this contract only (and in the designs). 30 s, 120 s, 300 s and 8 s repeat CNTR-007's Rule 7 and agree with it. The 300 s for an answer and the 300 s cap of INV-3 are told apart (A-8) |
| The accepted limits of CNTR-004's Rule 9 and the known gaps of CNTR-007's Rule 7 | One list. Numbers 1 to 8 name the same eight cases in both, in the same order: a write that is blocked on an encrypted connection; a connect in flight; a host-name lookup; the adapter's pause; a close that waits, above all the one at the end of a run; a write that the server does not take; a read under way on an encrypted or a compressed connection; a go-ahead that is repeated. Numbers 9 and 10 (a call outside the mail transport; a stop by the system that does not reach a `MANUAL` run in the foreground) stand in CNTR-004 only, and CNTR-007 says so. The owner's remedy stands in CNTR-004 only, behind the limits. A restore's transport, which nobody closes, stands in CNTR-007 only ("Who closes"), because no turn depends on it |
| "A thread that waits in a read or in a TLS handshake … or in a write on an unencrypted one" | The same words in Rule 9 (A-7) and in Rule 7 ("A call in flight"). No sentence of the amended passages, of the designs or of story U-086 says any longer that a blocked write ends at a close or a cancel without the condition; searched for "write" in all nine copies after `apply` |
| CNTR-007, Rules 1 to 5; the exception hierarchy; the translation table | Stand. `close()` names no k-9 type. A close and a time limit surface as an I/O error, which the generic row maps to `MailException`; no new exception type, so `State` needs no new branch |
| CNTR-007, Rule 6 | Stands; C-9 names the two new ways in its accepted limit. Its known gap "a malformed reply" (an unchecked exception) meets the broad catch in a cancelled backup and ends as a cancellation, as before |
| CNTR-007, clauses C-1 and C-2 of v2; "every port method signature … is byte-unchanged"; "The `MailTransport` interface … is not edited" | Stand: they say what version 2 did |
| CNTR-007, Breaking change policy | Stands; C-5 applies it, C-8 extends the paragraph on compatibility |
| CNTR-007, the restore example | Stands: it shows no `close()`, and a restore calls none |
| The two together | Each names the other's rule with the contract's name. CNTR-004 says who cancels and when the turn is free; CNTR-007 says what a close and a limit do to a call. I found no sentence in the amended passages that contradicts another |

---

## Cascade Analysis

**Root Layer:** Contracts. **Root Defect:** CNTR-MODERNIZATION-004 accepted a blocked call as a limit without a bound; CNTR-MODERNIZATION-007 has no operation that ends a transport's connections and no limit for an answer. **Cascade Direction:** the contracts, the designs and the texts of the story and the work item (Part 1), then the code (BUG-049), then the close-out edits.

### Searches

At `51537844`, ignoring case, over `sdlc/artifacts/requirements`, `sdlc/artifacts/design` (the contracts included) and `README.md`: "blocked"; "until its call returns", "until it has returned", "counts as busy"; "keeps its mapping"; "time limit", "time-out", "timeout"; "pooled", "pool"; "120 s", "120000"; `closeFolders`; `close()`; "hung", "hangs", "hanging", "stuck", "stalled" as whole words; "accepted limit"; "cooperative", "suspension point"; "connection", "connections"; "ruling 182"; "cancelled run", "job is cancelled"; the two contracts' names with a version; "port operation", "operation set". Over the stories of sprint 025 and `sdlc/artifacts/stories`: `closePooledConnections`, "pooled connection", "keeps its mapping", "blocked upload", "blocked in", "120 s for each read", "time limit on writes", and every file that names BUG-049. In `app/src/main`: "keeps the turn", "blocked", the two contracts' names.

| Place | What it says | Disposition |
|-------|--------------|-------------|
| CNTR-004 `:344`, `:346`, `:350`, `:354`; the versions, the changelog, the Notes | see the edits | Edited here (A-1 to A-12) |
| CNTR-004 `:341` (Rule 4b), "`ENQUEUED` or `BLOCKED`" | WorkManager's state of waiting work | Another meaning |
| CNTR-004 `:353`, "Cancellation is terminal, not failure" | A cancelled job is `Cancelled`, not `Failed` | Left: stays true, and A-9 brings the worker's own report nearer to it |
| CNTR-004 `:355`, "A cancel and a system stop end differently" | "(constraints lost, quota, time limit)"; a stopped run counts as an attempt; the limit of four stops | Left: true. A run that a stop of the system cancels while it waits for the server now ends as a cancellation and returns to `ENQUEUED`, as the bullet says. Its last sentence is CR-018's X-6 and is not touched |
| CNTR-004 `:356`, known gap | How runs are observed | Left: nothing on a blocked call |
| CNTR-004 `:300` (INV-3), `:252` | 300 s as the cap of a retry's delay | Left. A-8 says that the 300 s for an answer are another figure |
| CNTR-004 `:35` (Overview) | "Where a later version adds a rule the legacy code did not have (v5, Rule 4b; v6, Rule 9)" | Left: v7 adds no rule |
| CNTR-007 `:13`, `:49-50`, `:94`, `:134-136`, `:324-329`, `:353`, `:395`, `:411-413`, `:425`, `:451-453`, `:522` | see the edits | Edited here (C-1 to C-13) |
| CNTR-007 `:101` | `checkSettings` "verifies the connection" | Left: true |
| CNTR-007 `:379-384` (Rule 6, "Throw") | "if the connection fails, or if the reply cannot be read, the operation MUST throw … and so is an I/O error" | Left: it covers a close and a time limit, which end the call with an I/O error |
| CNTR-007 `:390-393` (Rule 6, the tag) | "an I/O error closes the connection, so no late reply is left over on an open one" | Left: true of a connection that the app closes, too |
| CNTR-007 `:423-425` | "`closeFolders()` does not throw" | Left; C-11 adds `close()` |
| CNTR-007 `:236-321`, the clauses of v2 ("every port method signature … is byte-unchanged"; "The `MailTransport` interface … is not edited") | What version 2 did | Left: history, as CR-021 found |
| CNTR-007 `:344-349` (Breaking change policy) | "Adding a new port operation … is breaking for the engine" | Left; C-5 applies it and says why nothing breaks |
| CNTR-005 `:227`, CNTR-006 `:176` | "(CNTR-MODERNIZATION-004 v6, Rule 9)" | Left: they mark the version in which the sentence came in |
| CNTR-001, -002, -003, -008 | Nothing on a blocked call, a time limit or closing a connection | Left |
| DES-005 `:389` (the row on Rule 9) | "The replacement of a run that is blocked in an upload waits until that run has returned." | Left: stays true, and its test is unchanged (the test's transport is a double that no close ends). D-2 adds the new row after it |
| DES-005 `:384` (the row of INV-3) | "a run that ends in a `MailException` retries at attempts 0 to 3" | Left (the review's observation 6): its tests run with an active job, and a cancelled backup no longer ends in a `MailException` |
| DES-005 `:388` (report of a cancelled run) | "an exception that reaches a broad catch ends the run with a `CancellationException`" | Left: true; the new row has the typed case |
| DES-005 `:480`, `:523`, `:544`; frontmatter | see the edits | Edited here (D-1 to D-5) |
| DES-005 `:220-223` (ADR-005-B) | "cancellation cooperatively cancels the coroutine, which unwinds the suspending loop at the next suspension point" | Left: true as far as it goes; the blocked thread is in D-3 and in the contract |
| DES-005 `:476` | "One backup at a time: a backup waits while another one is busy" | Left: true |
| DES-009 `:151`; frontmatter | see the edits | Edited here (E-1, E-2) |
| DES-009 `:396` | "`MailTransport` port: connect, openFolder, append, getMessages, fetch, close" in the table of contracts still "needed" | Left: history of the time before the contract existed, with general names |
| DES-012 `:430-443`, `:947` | "Cancellation in the worker model is cooperative (`ensureActive()`)" | Left: true |
| DES-014 `:118`, `:280`, `:1144` | A cancelled worker stops at `setProgress`, at most one more message later | Left: true of a run that is not blocked |
| DES-014 `:73-74` | "Where story S4 relies on that contract, v6 is meant" | F-2 adds a note |
| DES-014 `:1590-1591` | A connection error is mapped to "retry or fail" | Left: true; a time limit is such an error |
| REQ-005 `:89-93` | The dated notes of CR-015, CR-017 and CR-018; "Preserving all current scheduling behavior" | Left. The legacy service had no turn that a blocked run could keep; no criterion speaks of a cancel during a call |
| REQ-019 (`:37`, `:59`, `:72`, `:112`, `:116`) | The vendored copy's local changes and its `NOTICE`; what Part B must preserve | Left. The contract binds the replacement through C-8; the plan lists the vendored change in `NOTICE` (IC-1) |
| REQ-020 | Nothing on a blocked call or a time limit; AC-9 and AC-11 (an upload that is not confirmed) | Left: they hold, by Rule 6 |
| `README.md` | Nothing on the behaviour | Left |
| `Turn:32` (KDoc) | "a run that is cancelled during its work keeps the turn until it has really ended" | Not this record's; stays true after the fix |
| `Port:71`, `Adapter:195` | "CNTR-MODERNIZATION-007 v3, Rule 6" | Not this record's: marks of the version that brought Rule 6 |

### Stories and work items

| Item | What it says | Disposition |
|------|--------------|-------------|
| U-086 (done) `:258`, `:367`, `:389` | Limit 1; the ruling on SC-6; the closing note | Edited here (T-2 to T-4) |
| U-086 `:228` (F-4), `:236` (F-12), `:291` (SC-6 as put), `:401` (the review's S-1) | Facts and records of their time | Left: F-12 is right; the others say what was found then |
| U-074 (done) `:88` (AC-9), `:143`, `:226` | "The typed mappings are unchanged"; "The typed catches of both workers are left on purpose" | Left: a record of what U-074 built. A-9 changes the rule for one type in a backup, by ruling 208 |
| U-081 (done) `:189`, `:191`, `:242` | "a stopped or cancelled run is never ended by the cap"; "a run that meets a stop as a `MailException` … writes the `backoff cap exceeded` line" | Left: records of their time. After BUG-049 the first stays true, and the second no longer happens in a backup's work with its transport; it can in a restore |
| BUG-049 (in progress) | Its frontmatter; AC-5 | Edited here (W-1, W-2). **Its interim advice to force-stop the app stays needed after the fix for one case:** a backup whose thread is blocked in a write on an encrypted connection (ruling 210). Rule 9 now names the remedy (A-7); the orchestrator words the advice in the bug record at the close |
| U-088, U-089, U-073 (planned) | See the hand-overs below | Not edited here |
| BUG-051 (done) `:128`; BUG-053 `:95` | BUG-049 named as a neighbour; a size of 0 "handed to BUG-049" | Left. Ruling 208 (SC-7) gives the size of 0 a low bug record of its own at the close |
| The rows of DES-005, U-086 and the rules as the plan's section 11 still proposes them in its rows 10 and 12 | "After a cancel the transport is closed and the call returns at once"; "a cancel closes the transport and the turn is free within the bound" | Not this record's. Amendment A1 corrected the plan's rows 1, 2 and 6; Amendment A2 has since corrected rows 7, 10 and 12 (remark 3 below) |
| Sprint plan, Revision 8 | "U-088: … CNTR-MODERNIZATION-004 … to version 7"; its goal, `:29`: "… so that later backups run without the app having to be ended" | Not edited here: the plan's next revision. U-088's record takes version 8. The goal is met for a backup that waits in a read or a TLS handshake, not for one whose upload is blocked in a write on an encrypted connection (the review's observation 3) |

### Hand-overs (the orchestrator writes them into the three stories; none is edited by this record)

**To story U-088:**
1. Its start condition 5 is answered yes: BUG-049 closes the pooled connections at the end of a run (ruling 208, SC-7 (b)). Its fact F-6 ("the pooled connections are not") is untrue once BUG-049 is done.
2. Its "Integration Contract References" name CNTR-MODERNIZATION-007 v3 and CNTR-MODERNIZATION-004 v6. They are v4 and v7 since this record. Its row C-9 ("CNTR-004 goes to version 7") becomes version 8; for CNTR-MODERNIZATION-007 the next free version is 5.
3. Its row C-5b quotes the sentence of CNTR-MODERNIZATION-004's Error Handling that A-9 rewrites; its record is written against the new sentence. A `MailException` that the worker catches in its work with the transport while the job is cancelled ends the run as a cancellation: U-088's outcome of an attempt must not count it as a refusal (the plan's hand-over). What a real refusal, which gets a type of its own in U-088, does in a cancelled run stays that story's to say.
4. Its row C-5 adds to the first bullet of Error Handling, to which A-8 has added four sentences. Its row C-4c changes the backup example of CNTR-MODERNIZATION-007, after which C-12 has added two comment lines. Its row C-8 names the validation rows of DES-MODERNIZATION-005 as `:384-389`; there is one more row now.
5. Every transport on which the worker calls an operation must be used inside the plan's helper `closingTransport`, also one made for a further kind, and the story must not call `closePooledConnections()` itself (the plan, 3.9 (b)). Rule 9 and Rule 7 say "has used": a transport that is made and never used is not closed by the planned code (`BW:202-203`, `:518-531`).
6. A connection that is lost during the search for a new message's id leaves the folder with a closed connection (the bug record's note; ruling 208, SC-7 (c)): U-088, which goes on with other kinds after a failure, uses a new transport or opens the folder again.

**To story U-089:**
1. It names CNTR-MODERNIZATION-004 v6 "(U-088's change record raises it first)": it is v7 since this record.
2. A run that is cancelled while it waits for the server returns no result: it is a cancelled attempt in the sense of its AC-2 (b). A run that the limit for the answer ends returns a retry or, from attempt 4 on, a failure; its log line names the limit ("No end of the server's answer within 300000 ms", by the plan).
3. A cancelled backup whose `MailException` comes from before its work with the transport (`BW:156`) still returns a retry or a failure (A-9, last sentence but one). The story must not count that as a failed attempt either; its criterion already tells by the state of the job.
4. A backup that is cancelled while its thread is blocked in a write on an encrypted connection does not end at the cancel (ruling 210). When the write ends later, its `MailException` meets a cancelled job, and the run ends as a cancellation then.

**To story U-073:**
1. Its start condition SC-5a, AC-23, "Existing Behavior to Preserve" and its contract references name CNTR-MODERNIZATION-004 v6. The correction that the sprint plan asks for before U-073 is planned names the version then current, and adds the seven tests of BUG-049 to the tests that carry the contract across the raise of the libraries.
2. Limit (10) of Rule 9 says "read in 2.9.1": that WorkManager ignores a stop by the system for a run in the foreground. The plan (2.3) also read that a worker's job is cancelled on WorkManager's serial task executor. Both are read again in the raised version. The helper uses `Job(parent)`, `CompletableJob.complete()` and `Job.invokeOnCompletion(handler)`.
3. CR-018's close-out edit X-6 still finds its old text.

**To the move to the current mail libraries (REQ-MODERNIZATION-019, Part B):** Rule 7 binds the replacement (C-8, and "Implementations" in the rule). A new adapter that does not override `close()` compiles and fails the rule silently. Whether its close ends a blocked write on an encrypted connection (known gap 1) has to be found out anew for the new library.

**New bug records at BUG-049's close (the orchestrator's; rulings 208 to 211; the plan, section 12, hand-overs):**
1. **The watchdog record (low):** a write that the server does not take, which on an encrypted connection a cancel does not end either, with the cure the plan's probe saw working (the encrypted connection laid over a plain socket that was connected first; the plain socket is what a cancel and a watchdog close); a connect in flight at a cancel; a read under way on an encrypted connection; a go-ahead that is repeated; a close that waits at the end of a run (accepted limit (5)); and what is to be seen on Android, with the kinds of socket named: that a close ends a blocked read and a handshake there, also on a connection encrypted after STARTTLS, and what it does to a blocked write.
2. **The restore record (low):** a restore closes its transport neither at a cancel nor at its end; and what a time limit, or any I/O error, in a message's body does to the later messages of that folder (each fails; with a server that has stopped answering, each after a wait of its own: ruling 211 (1)) and to the restore's result.
3. **The size-0 record (low):** a failed size calculation announces a message of 0 bytes.

### Affected In-Progress Work

| Story | Sprint | Phase | Action |
|-------|--------|-------|--------|
| BUG-049 | 025 | Planned; the plan stands at Amendment A2 (blob `016bfb58…`), its gates are to come | The gates read versions 7 and 4. The plan's start condition C2 is met by Part 1 (four counts and six searches, which this record's script tests), its C3 by rulings 208 to 212. Amendment A1 corrected the plan after this record's first round, and the second round corrected the record after A1; Amendment A2 corrected the plan's comments and words after the review (ruling 212), and the fourth round takes what A2 still found against the record: the row for `"transport-close"`, the sentence on the javadocs, the plan's blob |
| U-088 | 025 | Planned, not built | Hand-over above |
| U-089 | 025 | Planned, not built | Hand-over above |
| U-073 | 025 | Planned, not built | Hand-over above |

---

## Plan

- **Execution Window:** Part 1 inline, after approval, before BUG-049's plan gates and its start commit; the close-out edits after its end commit
- **Assigned To:** Orchestrator
- **Sprint:** 025

### Fix Checklist

1. [x] The orchestrator's rulings on the scope concerns of the first round (rulings 209 and 210); the second round. [x] Independent review, first pass (FAIL, three Blockers; ruling 211); the third round. [x] Second pass (PASS; ruling 212); the fourth round. [x] Approval of this record (2026-12-25)
2. [x] **Rulings 208 to 212 are recorded in the decision appendix as Record 97,** each named once in the singular, with the commit that applies Part 1: A-5, A-7, A-9, C-7, C-10, D-4, T-3 and a close-out condition cite them by number
3. [x] The eight documents of the table of blobs have no uncommitted change. The bug record's file holds the orchestrator's and the hooks' uncommitted changes; W-1 and W-2 leave them alone, and the commit carries them too
4. [x] Script, mode `check`: `bad 0`
5. [x] Script, mode `apply`: `written: 9 documents`, `bad 0`; mode `applied`: `bad 0`
6. [x] `git hash-object` of each of the eight documents gives its "End, LF" blob; the front matter of all nine loads as YAML; "Code not yet at v7" stands in CNTR-MODERNIZATION-004 once and "Code not yet at v4" in CNTR-MODERNIZATION-007 once; the four searches of the plan's start condition C2 print 1, 1, 0 and 1
7. [x] The plan stands at Amendment A2 (blob `016bfb58…`; its tool `35939554…`). Its start condition C2 reads ten things in the documents as Part 1 leaves them, four counts and six searches; the script tests all ten. If the approval changes a text of this record that one of them reads, the plan is amended again before its gates
8. [x] "Execution" filled in; this record set to implemented; commit, before BUG-049's plan gates
9. [x] **Done on 2026-12-25 (as thirty-three edits, Z-1 to Z-33, in five documents; see the two additions and "Close-out" under Execution). Was: stays open: Z-1 to Z-6,** by the orchestrator, when BUG-049 closes, under the conditions of the table. After `close`, `git hash-object` of the four documents gives the "After close-out" blobs, or the difference is the one `git log` explains. At the same time: the three bug records of rulings 208 to 212, the owner's advice in the bug record worded anew, and the hand-over lines written into stories U-088, U-089 and U-073

If a text is changed in the review, the end blobs change too: `check` then reports `BAD` and prints the new ones.

---

## Scope Concerns

The first round raised nine. The orchestrator ruled on them on 2026-12-25 (**rulings 209 and 210**, and the coordinator's message that opened the second round). **None is open.**

| # | Question of the first round | Ruling | Place |
|---|-----------------------------|--------|-------|
| 1 | The total of 420 s for an answer is not established for an encrypted connection, the app's default: a read that has begun is not cut, and there one read lasts until a whole TLS record has arrived | **Ruling 209 (1):** a stated known gap; "420 s" for an unencrypted connection only; AC-2 is not reported as met "whatever the server sends". Run since, in the plan's TLS probe: confirmed | C-10 (the limits; known gap 7), A-7 limit (7), D-2, D-4, T-2 |
| 2 | A server that repeats its go-ahead keeps an upload going without end | **Ruling 209 (2):** a stated known gap; `ImapFolder.java` stays untouched. Run since, in the plan's second library probe: confirmed | C-10 (known gap 8), A-7 limit (8), C-7, D-4; a stop in the close-out table |
| 3 | Ruling 208 told the owner that a restore at the limit "ends, is tried again … and shows Error"; for a message's body that is not so | **Ruling 209 (3):** the behaviour as traced, further than the first round had read: no later message of that folder is restored, and the restore ends as a success with a smaller count. It corrects ruling 208's words. **Ruling 211 (1)** corrects its "at once": only while the server still answers | "Is this a change of meaning"; C-10 ("A call that a limit ends") |
| 4 | The bound of 5 s was shown only for an unencrypted connection on a desktop runtime | **(a), ruling 209 (4):** the bound stands as worded. Measured since for a read and a handshake on desktop TLS; **and found untrue for a blocked write on an encrypted connection (ruling 210)** | A-7; C-10 ("What was shown"; known gap 1) |
| 5 | Ruling 208's sentence on a `MailException` in a cancelled backup is wider than the two catch sites that are built | **(a), ruling 209 (4):** the contract says exactly what is built | A-9; a stop in the close-out table |
| 6 | The close at the end of a run runs on the run's own thread, before the turn is given back | **(a):** stated. The plan's probe closed an idle encrypted connection in 0 to 1 ms; a close whose closing alert cannot be written was run by nobody. **Ruling 211 (2), with the review's Should 4:** an accepted limit of Rule 9, number (5), and known gap 5 of Rule 7 | A-7 limit (5); C-10 ("Who closes"; known gap 5); the watchdog record |
| 7 | Three documents are edited that the assignment did not name | **(a):** F-1, F-2, V-1 and V-2 stay | — |
| 8 | Front matter of this record | As filled. The title is reworded in the second round, because it said "gives its turn back" without a condition | — |
| 9 | Ruling 208 was not in the decision appendix | Rulings 208 to 212 go in as Record 97 with Part 1's commit | Fix Checklist, step 2 |

**Remarks of the second round, for the orchestrator.** Four places where a ruling or the amended plan says a little more, or less, than what was run. None changes an edit of this record; each is worded here as this record states it. **The reviewer agreed with all four and added to them** ("The author's four remarks" and observation 4 of the review: the plan's section 14 for remark 2; a connection encrypted after STARTTLS for remark 4; the plan's 3.7, 3.8, R2 and its two references to ruling 209). **Ruling 211 (3) sends them to the planner** as a second amendment of words, **and the plan's Amendment A2 has taken all four** (its top table, point 2; ruling 212 (3)); the kinds of socket of remark 4 now stand in the contracts' own sentences (A-7; C-10, "What was shown").

1. **"AC-2 is met for a server that sends whole responses, on a connection of any kind"** (ruling 209 (1); the plan's 3.5 and its sentence for the log and the QA record in section 8). On an encrypted connection the server is not the only one who decides whether a response arrives whole. Somebody on the network path who only delays genuine bytes makes a record arrive in pieces although the server sent it whole; the plan's own 3.5 and its risk R10 say so, and that is the attacker the bug record names. Exact is: met wherever each read of the answer returns, which on an unencrypted connection is always, and on an encrypted one as long as the server's records arrive whole. Known gap 7 says "a server, or somebody on the network path". The sentence for QA should name the path too.
2. **The plan's hand-over on the owner's advice** was not touched by Amendment A1: "force-stop the app … is no longer needed after this fix for a backup that waits for the server; 'Stop' and a new backup are enough". That is true of a backup that waits for a reply. For one whose upload is blocked in a write on an encrypted connection, "Stop" frees nothing (ruling 210), and force-stopping stays the remedy until the operating system gives the connection up. Such a write does not need a server that misbehaves: a plain network fault in the middle of a large upload is enough (the bug record itself says so of today's code). The owner is told of ruling 210; the advice belongs with it.
3. **The plan's section 11 keeps two proposed texts that ruling 210 makes untrue:** row 10 ("After a cancel the transport is closed and the call returns at once") and row 12 ("since BUG-049 a cancel closes the transport and the turn is free within the bound … and a write has none"). A1 corrected rows 1, 2 and 6 and says that the record governs, so nothing follows for the build. A reader of the plan alone is misled.
4. **"AC-1 is met for a thread that waits in a read or a TLS handshake"** (ruling 210) rests, for an encrypted connection, on two desktop TLS implementations, and for Conscrypt on one of its two kinds of socket: the plan says that the other kind was asked for and not given on its machine, and which kind each supported Android level uses was read from two code comments only. This record words the 5 s with that evidence beside it (A-7; C-10, "What was shown"). The item "to be seen on Android" of the watchdog record should name the kinds of socket.

**Untrue or missing in the two contracts, found and not corrected (for a later record):**

- CNTR-MODERNIZATION-007 still does not list the port's operation `importMessageBody`, nor that it reports a failure as a value (CR-021 found it; C-7 and C-10 now name it twice because Rule 7 has to).
- The sentence of CNTR-MODERNIZATION-004 on typed exceptions named three types; the code has two more typed catches. Since the third round A-9 names them too (a refused XOAUTH2 login, a failed token refresh).
- The consumers named throughout CNTR-MODERNIZATION-007 (`BackupTask`, `RestoreTask`, `ServiceBase`) are deleted classes, as CR-021 found; the diagram that C-2 edits still names them.

---

## Not verified

- **Nothing of the app was built or run:** no Gradle, test, device or network. The code was read at `51537844`, in the places the Evidence table names.
- **The fix is read from the plan, not from code:** `closingTransport`, `close()`, `abortConnections()`, `abort()` and the two stream wrappers do not exist at `51537844`. The plan's tool was not applied in a clone for this record; the counts of the close-out searches were counted in the plan's edit texts by reading.
- **The plan's models and probes were not repeated,** neither those of its first text nor the two of Amendment A1 (the TLS probe, cases A to H; the second library probe). Their results are taken from the plan's section 13. So every sentence of the two contracts that says "a probe saw" rests on the planner's run, not on one of this record's.
- **Nothing was run on Android,** by anybody: that a close ends a blocked read or a handshake there, what it does to a blocked write, how long one read of an encrypted stream can last, what the close of an idle encrypted connection waits for. The plan says that each of its cases could differ there, and that only one of Conscrypt's two kinds of socket ran.
- **The rules are targets.** That a blocked read ends at a close, that the next backup is served and that the limit holds for a server that never ends its answer are BUG-049's tests, which have not run yet. No test of the app uses an encrypted connection.
- **That each later message of a closed folder waits again when the server has stopped answering** (ruling 211 (1)) is by reading: the review's, read again here (`Folder:668`, `:1377-1380`, `:86-110`; `Store:318-334`). Nobody ran a restore against a server that stops answering.
- **A compressed connection, and one encrypted after STARTTLS,** are read only. Whether Android reports no active network while a connection can be made was looked at by nobody.
- **A cancelled backup whose XOAUTH2 login is refused** (A-9) is by reading the order of the catches (`BW:314`, `:508-546`); no test has that case, and none is planned.
- **How much has to be waiting before a write blocks on a phone** was not measured; 320 KiB is the plan's figure for the loopback address of a desktop.
- **What a restore does at the limit** was traced by the planner; here the adapter's and the worker's lines and the library's `checkOpen` and its handler of an I/O error were read (`Adapter:309-311`; `RW:516-525`, `:329-341`; `Folder:1377-1393`). That messages of the other kind go on, and that a later restore brings what is missing, are the plan's reading and were not followed here; what the screen shows at the end of such a restore was read by nobody.
- **WorkManager's behaviour** (the job is cancelled on its serial executor; a stop by the system is ignored for a run in the foreground) is the plan's reading of the class files of 2.9.1; not read again.
- **Android's time limit for jobs,** and how long the operating system keeps a dead connection: general knowledge in the plan and the bug record; no figure of either stands in a contract text here.
- **Rulings 208 to 212** are taken from the bug record's five notes of 2026-12-25; they were not in the decision appendix when this was written.
- **The plan's Amendment A2** was read in its top table, its blobs, the javadoc of E-13, the start step and the end step of section 7, the sentences for QA in section 8 and the last part of section 11. Its replay in a fresh clone and its recomputed blobs are the planner's; nothing of it was repeated here.
- **The documents' older line references** into code and into deleted classes were left as they are.
- **Whether a framework hook** changes `updated_at` when the documents are written.
- **The script's modes `apply`, `applied`, `closeout` and `close`** were run on scratch copies only; in the repository only `check` was run.

---

## Artifacts Consulted

| Artifact | Read |
|----------|------|
| Bug record BUG-049, with the orchestrator's notes and rulings 208 to 211 | Full; in the second round its second note of 2026-12-25, in the third its third, in the fourth its fourth and fifth |
| The review of 2026-12-25 in this record, both passes | Full; its sections are not edited |
| Plan of BUG-049 | Its first text (blob `8ae594d5…`): full. With Amendment A1 (then blob `34fe27a2…`): the amendment's tables; 2.2; 3.1 to 3.8; the end step of section 7; section 8; sections 11, 12 and 13. With Amendment A2 (blob `016bfb58…`): its top table and blobs; the javadoc of E-13; the start step and the end step of section 7; the sentences for QA in section 8; "What Amendment A2 still finds against CR-023" |
| CNTR-MODERNIZATION-004, CNTR-MODERNIZATION-007 | Full; the changed passages again on the scratch copies after `apply` |
| DES-MODERNIZATION-005, DES-MODERNIZATION-009 | Full |
| DES-MODERNIZATION-014 | Front matter, the notes at its head; search hits |
| DES-MODERNIZATION-012; REQ-MODERNIZATION-005, -019, -020; CNTR-MODERNIZATION-001, -005, -006; the other requirements, designs and contracts | Search hits |
| Story U-086 | Full |
| Stories U-088, U-089, U-073, U-074, U-081; BUG-051, BUG-053; the sprint plan | Search hits; of U-088 also "For the change record" |
| CR-022, CR-021 | Full (CR-021 without its review sections) |
| CR-020 | How the edits are written, the edits of CNTR-MODERNIZATION-004, DES-MODERNIZATION-005 and story U-073, the close-out edits, the script, the cascade, the plan and the scope concerns |
| CR-018, CR-019 | Search hits on done stories and dated notes |
| CR-005, CR-006 | The orchestrator's notes; the current texts they quote from CNTR-MODERNIZATION-007 |
| Decision appendix | Records 84 and 86; the headings of Records 80 and 90 to 96 |
| Code at `51537844` | `BackupWorker.kt` (the run from `doWork` to `handleAuthError`), `WorkerCancellation.kt`, `WorkerRetry.kt` (full); `BackupTurn.kt`, `RestoreWorker.kt` (the catches and the transport's calls); `MailTransport.java` (the operations), `K9MailTransport.java` (`closeFolders`, `importMessageBody`, the tries after a folder is created); in the second round `RestoreWorker.kt` (the restore's loop and the import of a message) and `ImapFolder.java` (`fetch`, `checkOpen`, the handler of an I/O error); in the third round `ImapFolder.java` (`getPrefixedName`, the search for a message's id), `ImapConnection.java` (compression), `BackupStoreConfig.java`, `XOAuth2FailedException.java` and the handler of a refused XOAUTH2 login in `BackupWorker.kt`; `ImapConnection.java` (`open`, the connect, the streams), `ImapFolder.java` (`appendMessages`), `ImapResponseParser.java` (the status loop), `RemoteStore.java` (the two limits); `AuthPreferences.java` and `arrays.xml` (the connection securities on offer) |

---

## Review (2026-12-25)

**Verdict: FAIL.** Three Blockers, nine Shoulds, twelve Coulds, six Observations. Each Blocker is one sentence that is untrue in a case it covers; each is cured by words, without a new edit and without a change of the plan's code. Two of them are "too favourable" in the sense of the bug record. The mechanics hold: all 42 texts and the six close-out texts apply by text and in both orders, every blob of the table is the one computed, and the direction of the second round (a read or a TLS handshake, not a write on an encrypted connection) agrees with the plan and with the code.

Short names as in this record. Line numbers are of the code or the document named, at `51537844`. "The planned code" is the plan's section 4 with the edit texts of its tool; none of it exists yet.

### Blockers

| # | Edit | Finding | Expected words |
|---|------|---------|----------------|
| B-1 | C-10, "Rule 6 stands"; C-9 with it | **"An `appendMessages` call that a close or a time limit ends has read no final `OK`" is untrue in a case that Rule 6 itself lists.** When the server's `OK` carries no `APPENDUID`, the library searches for the new message's id after it has read the `OK` (`Folder:1196-1200`, `:1231`, `:1275`), and an I/O error in that search throws out of `appendMessages` (`Folder:1285-1287`). A close or the limit can fall there; the plan says so itself (3.9 (c): "after a close or a timeout in that search the call throws"). Then the `OK` was read, the message is stored for certain, and the call throws all the same. With several messages in one call the earlier ones have their `OK` too. The duty and the outcome are right as written (it throws, nothing is recorded, a second copy can follow); the reason given is not, and "may have stored" understates two of the three cases. C-9's bracket hangs on the first cause only | "**Rule 6 stands.** An `appendMessages` call that a close or a time limit ends throws and returns no date, and the caller records nothing for that call. The cut can fall before the final `OK` of a message is read, or after it: in the search for the new message's id, or at a later message of the same call. In the first case the server may have stored the message, in the others it has. A later backup then uploads it again (Rule 6, "a message can be uploaded twice")." In C-9 the bracket goes behind the second cause, or reads "(a close by the app and the time limit for the server's answer are two more ways to these two: Rule 7)" |
| B-2 | C-10, "A call that a limit ends"; "Is this a change of meaning", 2 | **"Every later message of the same folder fails at once" holds only while the server still answers.** `fetch` begins with `checkOpen()` (`Folder:668`), and the text of its exception is built with `getPrefixedName()` (`Folder:1377-1380`), which takes a connection from the store and opens it (`Folder:86-110`): a `NOOP` on a pooled one, or a new connection with its login when the pool is empty (`Store:318-334`). The probe's server answered that `NOOP` ("0 ms each; one `NOOP` on the other pooled connection"). A server or a path that has stopped answering, which is the usual reason for a limit, makes each later message wait again: first for the reply to the `NOOP` (120 s of silence, or the 300 s), and then, the pool being empty, each further message for a new connection (the 30 s for connecting, its greeting). With many messages left, the restore ends after that wait for each of them, not at once. Read here, not run. It is what any I/O error in a body does today; new is only that the contract would say "at once" | "… and nothing opens it again, so no later message of the same folder is fetched: each fails. Before it fails, the library asks the server once more on another connection of the transport (a `NOOP` on a pooled one, or a new connection). With a server that answers this is at once (seen in the probe); with one that does not, each later message waits for it again. Messages of the other kind go on, and the restore ends as a success with a smaller count (ruling 209)." The same in "Is this a change of meaning". The words "fails at once" are ruling 209 (3)'s: to be ruled, 1 |
| B-3 | T-2 | **"(while a connection is being opened: within the 30 s for connecting)" is too favourable, in the sentence that AC-5 exists for.** Opening a connection begins with the host-name lookup (`Conn:185-187`), which a cancel does not interrupt and which has no limit of the app's. A-7 (limit 3), C-10 (known gap 3) and D-4 say so; T-2 does not, and it leaves out the adapter's pause of up to 8 s as well. "Where they and this limit differ, they govern" does not make the bracket true | "… returns, and the lock is free within 5 s. Not within the 5 s: a TCP connect in flight ends within its 30 s, a host-name lookup before it has the resolver's own time on top, and the adapter's pause after it has created a folder lasts up to 8 s." |

### Shoulds

| # | Edit | Finding | Expected words |
|---|------|---------|----------------|
| 1 | A-7; C-10, "Who closes"; the close-out table, row 1; hand-over to U-088, 5 | **"MUST close every mail transport the run has created" is wider than the planned code.** The plan's E-18 puts only `executeBackup` into the helper (`BW:215`); the transport is created at `BW:202`, and `getEnabledBackupTypes` (`BW:203`) can throw before the helper is reached: that transport is never closed. E-20 puts only the second `backupCursors` call into it (`BW:528`): a second transport made at `BW:518` is never closed when the second pass finds nothing to back up (`BW:529-531`) or fails before its upload (`BW:520-526`). No connection exists in these cases, so nothing can be observed; but the sentence is a MUST, the contract gate reads it, and the close-out table repeats it as a condition. Also: after a refused login the first transport is closed when the run's work ends, not "when its work with it has ended" | A-7: "… the worker MUST close every mail transport on which the run has called an operation, at once …". C-10: "The engine MUST close each transport it has used for a backup: when the run's work has ended, however it ended, and at once when the run's job is cancelled". Close-out table: "The worker closes each transport it uses". Or the helper is widened, which is a change of the plan's code: to be ruled, 3 |
| 2 | C-10, "Who closes" | **"When a close has returned, no connection of that backup run is left open" contradicts known gap 2 of the same rule.** A connect in flight is not known to the close: the socket is entered into the connection's field only when `connect()` has returned (`Conn:115`), and the flag is asked after that (the plan, 3.2). So after a close at a cancel has returned, a TCP connection can still come into being and is closed a moment later by `open()` itself. "Of that backup run" is also one too many: in a second pass there are two transports and two closes | "When a close has returned, no connection of that transport is left open, except one whose TCP connect was in flight: it is closed as soon as it is connected (known gap 2)." |
| 3 | A-9 | **The sentence is untrue of one `MailException` by type.** `XOAuth2FailedException` extends `MailException` (`XOAuth2FailedException.java:28`). It is caught by its own type first (`BW:314`), and `handleAuthError` has no cancellation check on the way of its status (`BW:508`, `:541-546`) nor for a failed token refresh (`BW:536-538`). So a cancelled backup whose XOAUTH2 login the server refuses returns `failure("auth_error")`, or `failure("token_refresh_failed")`, although "a `MailException` … caught in the run's work with its mail transport … while the run's job is cancelled ends the run as a cancellation too". A close cannot cause it; a refusal that meets a cancel can. The readers are the planners of U-088 (a refusal gets a type of its own there) and U-089 (it counts results). The record's own list of what it left uncorrected names the two typed catches, but not that one of them is a `MailException` | In the bracket of the types that keep their mapping: "`RequiresLoginException`; a refused XOAUTH2 login (`XOAuth2FailedException`, although it is a `MailException` by type) and a failed token refresh; in a backup also `SecurityException`; in a restore every `MailException`". And: "a `MailException` that reaches the catch of `MailException` in the run's work with its mail transport …" |
| 4 | A-7 (Rule 9); C-10, "Who closes" and "What was shown" | **The close at the end of a run is a limit that neither list has.** C-10 states the fact ("on the run's own thread, before the turn is given back"); Rule 9, which lists the cases in which the turn stays taken, does not mention this close at all. The plan has it as risk R5: such a close "waits for the network … and no cancel would end it". What is known is thin and stands only in this record's scope concern 6: an idle encrypted connection closed in 0 to 1 ms on desktop TLS; a close whose closing alert cannot be written was run by nobody; nothing on Android. The same matters at a cancel: `abortConnections` closes the connections one after the other (the plan, E-10), so a close that waits also holds back the connections behind it, the blocked read among them | Rule 9, as a tenth limit or as a sentence before (8): "The worker also closes the run's transports when its work has ended, on the run's own thread and before the turn is given back. A close that waits there keeps the turn, and no cancel ends it. (In the probe an idle encrypted connection closed within a millisecond; a close whose closing alert cannot be written was not run; nothing on Android.)" The same evidence in C-10, "What was shown". If it gets a number, "nine" changes in A-5, A-12 and C-10's sentence on the numbers 8 and 9 |
| 5 | A-7; T-4; the cascade row of BUG-049 | **No contract text says what the owner can do, and the done story will say that nothing is needed.** Limits (1), (5) and (8) end with "until … the process ends". That means: the owner force-stops the app, and for an automatic backup nothing tells the owner (story U-089). The advice stands only in the bug record, whose rewording is left to the close. Story U-086, `:389`, keeps "The owner's remedy until BUG-049 is fixed: force-stop the app"; T-4 edits the next sentence of the same bullet and leaves this one, which after the close reads as "no longer needed" | Rule 9, after the limits: "Where a limit ends with the process, the owner's remedy is to end the app (force stop) and to back up again; nothing in the app does it, and an automatic backup that waits tells nobody." T-4, at its end: "The remedy stays for a backup whose upload is blocked in a write on an encrypted connection (ruling 210)." |
| 6 | C-10, "The time limits of a call"; known gap 6; A-7, limit (6) | **Two cases in which one read of the stream is more than one read from the socket are not named.** (a) "30 s for connecting" is the TCP connect. The TLS handshake has no limit of its own: it runs inside the first read of the connection's stream, after the read limit is set (the plan, 2.2; `Conn:229-233`), so each of its reads from the socket has its 120 s, and the 300 s do not cut it, because that read began in time. Gap 6's "until a whole TLS record has arrived" is too narrow for that first read. (b) "On an unencrypted connection it is one read from the socket … a call never waits … longer than 420 s …, whatever the server sends" is untrue if the connection is compressed. The app asks for no compression (`BackupStoreConfig.java:21-23`), but the library compresses all the same when Android reports no active network and the server offers it (`Conn:500-518`: the default is `true` and the setting is asked only when a network is reported); one read of the inflating stream can then take many reads from the socket. Read, not run; whether Android reports no active network while a connection can be made was not looked at | (a) "30 s for the TCP connect, for all addresses and tries of one connection together. The TLS handshake has no limit of its own: it runs inside the first read of the connection's stream, and known gap 6 holds for it." Gap 6 and limit (6): "… until a whole TLS record has arrived, and for the first read until the handshake has ended". (b) "On a connection that is neither encrypted nor compressed it is one read from the socket …"; gap 6 names the compressed connection beside the encrypted one |
| 7 | A-7, "What this rests on"; C-10, "What was shown"; D-2 | **The evidence is named a little wider than it is, in three places.** (a) "On an encrypted connection" in the probe means a connection encrypted from the start, made as the library makes it (unconnected, then connected). A connection encrypted after STARTTLS is a TLS socket laid over the connected plain one (`Conn:315`); that kind ran in case G only (a write, ended by closing the plain socket), not for a close of the TLS socket while a read or a handshake waits. And of Conscrypt one of its two kinds of socket ran (the author's remark 4); the contract's own sentences should carry that, not only the watchdog record. (b) D-2 begins "Through the real adapter and mail library, against a scripted server": the test of the second pass uses two transport doubles (the plan, section 6: "One test uses a double"). (c) "The limit for the answer cuts off a server that never ends it": the tests set the limit to 0.5 s and 3 s, and the server sends whole lines; that the default is 300 s is read (the plan, section 8, "only read") | (a) "… saw a read and a handshake end on a connection that was encrypted from the start (not on one encrypted after STARTTLS), with the desktop Java runtime's TLS and with one of the two kinds of socket of Conscrypt's desktop build …". (b) "A backup that is cancelled in its second pass after a refused login ends as a cancellation too, and its second transport is closed (shown with transport doubles)." (c) "… cuts off a server that goes on sending whole lines and never ends its answer (with the limit set to half a second; the figure of 300 s is read in the code)" |
| 8 | A-8 | **Read alone, the sentence says of a restore what ruling 209 (3) corrected in ruling 208.** "… is a mail failure like any other, in a backup and in a restore: the run asks for a retry …" is true only of a call that throws; the restore's import of a message body does not | After "(INV-3)": "A restore's import of a message body does not throw at a limit, and the restore is then not tried again (CNTR-MODERNIZATION-007, its Rule 7)." |
| 9 | Hand-over to U-073, 2 | **"Limit (5) of Rule 9 says "read in 2.9.1"" is the first round's number.** In the second round that limit is (9); (5) is the write that the server does not take. The line is to be written into the story | "Limit (9) of Rule 9 …" |

### Coulds

| # | Edit | Finding | Proposed |
|---|------|---------|----------|
| 10 | C-10, "`close()`" and "A call in flight" | "Every later operation that needs the server throws a `MailException`" and "ends with a `MailException`" leave out the import of a message body, which reports a failure instead. C-11 has the reservation; these two do not | "… (the import of a message body reports a failure instead: below)" |
| 11 | C-10, known gap 7 | "Only the server can do it" holds on an encrypted connection | "Only the server can do it; on an unencrypted connection also somebody on the network path" |
| 12 | A-7; C-7, item 2 | "The same list, with the same numbers" and "seven known gaps, the same list as the accepted limits": nine against seven | "its limits (1) to (7)" in both |
| 13 | A-2 | "… in a read or a TLS handshake gives its turn back (Rule 9) … is new behaviour, gated by its tests": the tests gate the read | "gated by its tests for a read" |
| 14 | T-2 | "The server's answer has a limit of 300 s" stands without the "From the close of bug record BUG-049 on" of the sentence before, and is untrue until then | "The server's answer then has a limit of 300 s" |
| 15 | V-1, V-2 | Editing the two records is right: they are approved and not applied, the note is a reading instruction and not one of their edits, and "4 today" would send their applier to a taken version. But "the change record of story U-088 is to take the one after it" is a forecast of the kind the paragraph above says the words avoid, and the new words stand inside a note headed "2026-12-24 (ruling 192)" | Drop the forecast: "(4 on 2026-12-24; CR-023 took version 4 on 2026-12-25: read the contract's own "Current version" line when this record is applied)". A second dated note under the first would keep the note of ruling 192 as it was written; the author's choice |
| 16 | Close-out table | No condition shows "from a thread of its own" (A-7, C-10, C-12); the plan lists it under "Not detected" (section 6), and no test fails without it | One more search, which the orchestrator can run on `<end>` without the plan's file: `git grep -nF '"transport-close"' <end> -- app/src/main` prints 1 line |
| 17 | Close-out, the paragraph after the table | "Until then the notes of open code stay and keep the two contracts true": once BUG-049 is done, the notes' own "until bug record BUG-049 is done" is out of date | "BUG-049 is not set to done before the new change record is applied" |
| 18 | C-10, "The time limits of a call" | The limit also ends an honest answer that needs more than 300 s to arrive (the plan's risk R2). The rule implies it and does not say who meets it | "An answer that needs more than 300 s to arrive is cut off, however steadily it comes: in practice the list of a very large folder in a restore over a slow link, which then fails at each attempt." |
| 19 | F-2 | "The work items before it in the sprint change that contract again" is a forecast | "are expected to change" |
| 20 | C-10, "What was shown", (c) | Also by reading only: the adapter's pause, the default of 300 s, the thread of its own, the retry after a limit at attempts 1 to 4 | Add them, with Shoulds 4 and 7 |
| 21 | C-10, "A call that a limit ends" | "The operations listed above throw a `MailException`": the list above ends with `closeFolders()` and `close()`, which throw nothing | "The operations that can throw do so with a `MailException`" |

### Observations

- **The paragraph on the scaffold's `summary`** (below the four remarks) is out of date: the front matter's `summary` already carries the condition ("a run whose thread waits for the server in a read or a TLS handshake … (a write blocked on an encrypted connection still does: a stated limit)"). The paragraph can go.
- **The output block's blob `4487d6ac…`** for "one line more at the end of CNTR-004" cannot be repeated, because the block does not give the line. With a line `x` the script prints `826fd168e176683d230603a085bd6c6a86c88d20`, refuses, and accepts that blob when it is given.
- **The sprint plan's goal** (`sprint-plan.md:29`: "… so that later backups run without the app having to be ended") is met for a read and a handshake only. For its next revision, with the version of U-088's record.
- **For the planner:** the plan cites "ruling 209 (5)" for the catch sites and "ruling 209 (1) on the watchdog record"; ruling 209 in the bug record has four points, the catch sites are in its point 4, and the sentence on the watchdog is not in it. The plan's 3.7, third bullet ("If the close comes after the `OK` was read, the call returns normally") has the fault of B-1; its 3.8, R2 and point 3 of Amendment A1's table have "fails at once" (B-2).
- **"Is this a change of meaning", 2,** cites ruling 209 (3) for "A restore gets the same limit". That part is ruling 208's (SC-3) and stands; ruling 209 (3) is what the restore does at the limit.
- **A hit for the cascade table:** DES-MODERNIZATION-005 `:384` (the row of INV-3), "a run that ends in a `MailException` retries at attempts 0 to 3". Left rightly: its tests run with an active job, and a cancelled backup no longer ends in a `MailException`.

### The lists of limits, judged

Against the plan's 3.4 to 3.8, its risks R1 to R10 and SC-1 to SC-10: the seven shared numbers name the same cases in the same order in both contracts, and (8) and (9) are rightly CNTR-MODERNIZATION-004's alone. Each says who causes it and what ends it, except that none says what the owner can do (Should 5). Stated and not numbered, rightly: that a restore's transport is closed by nobody ("Who closes"), that the thread of the close at a cancel stays blocked (limit (1); "Who closes"), and what a restore does at the limit ("A call that a limit ends", with B-2). Missing as limits: the close at the end of a run (Should 4), the handshake and the compressed connection (Should 6), an honest answer of more than 300 s (Could 18).

**What a run ends as** is stated rightly, with Shoulds 3 and 8: a cancelled backup that waits in a read ends as a cancellation after one warning (`WC:45-54`; the plan's E-19 and E-21; `BW:160-161`); a backup that meets a limit without a cancel asks for a retry at attempts 0 to 3 and fails from attempt 4 on (`WorkerRetry.kt:24-32`, against INV-3's own words), and at once in the second pass (`BW:532-535`); the two figures of 300 s are told apart (A-8). **Rule 6 is kept** in substance; its reason is B-1.

### The author's four remarks

1. **Agreed.** Whether a response arrives whole is not the server's alone to decide on an encrypted connection; the plan's 3.5 and R10 name the path themselves. The sentence for the log and for QA should say "met wherever each read of the answer returns: on an unencrypted connection always, on an encrypted one as long as the records arrive whole, whoever delays them", and should take in Should 6.
2. **Agreed.** The same fault stands in the plan's section 14, rows "Functional Suitability" ("A cancelled backup really ends") and "Usability" ("The owner no longer has to force-stop the app after a hang"). With Should 5.
3. **Agreed.** Rows 10 and 12 of the plan's section 11 mislead a reader of the plan alone. Rows 11 and 13 can stand.
4. **Agreed, and one kind more:** a connection encrypted after STARTTLS (Should 7 (a)). The kinds belong into the contract's own evidence sentences, not only into the watchdog record.

### Read and found right

| Text | Against |
|------|---------|
| The nine sentences of the finding; every old text | The documents at `51537844`; the script finds each old text once |
| A-6; A-7 up to the limits; limits (1) to (4), (8), (9) | The plan, 3.1 to 3.4 and the table of the TLS probe; `Conn:185-187`, `:203-225`, `:775-785`; `Adapter:642-689`. Limit (4): the next try after the pause fails with "Unable to get IMAP prefix" (`Folder:99-102`), which is not "not ready yet" (`Adapter:654-660`), so it is not repeated. Limit (9): `cancelAll()` cancels only `REGULAR` and the content trigger (`WorkManagerScheduler.kt:494-504`), so "only by "Stop" on the screen or by a `REPLACE`" is right |
| A-8 | `WorkerRetry.kt:24-32`; `BW:321-324`, `:532-535`; `RW:260-264`; INV-3's clause |
| A-9, the two catch sites and the third | `BW:156-159` receives only what is thrown before the helper (`BW:202-203`); every `MailException` of the work is caught at `BW:321` or `:532`, a `TemporaryImapException` included. With Should 3 |
| The list of open code K-6; the note in CNTR-MODERNIZATION-007 | The code at `51537844`: nothing closes a pool (`Store:342-369`, `Adapter:447-457`), no limit for an answer, the mapping kept. Which limits "describe the code as it is" is right |
| C-2 | The two lines of the diagram keep their width |
| C-4, C-5, C-8, C-11, C-12, C-13; E-2; D-1 to D-5; F-1; W-1, W-2 | The plan's E-12, E-13 and E-17; the tables they stand in. No contract has a `version` field in its front matter; `change_records` is the only field to change |
| C-10: the limits of a call on an unencrypted, uncompressed connection; known gaps 2 to 5 and 7; the restore up to "at once" | The plan's E-5 and E-6 (the clock starts anew after each write the socket has taken; no read begins late); `RemoteStore.java:20-21`; `Folder:1181-1194`; `Adapter:309-311`; `RW:522-525`, `:330-341`; `Folder:790-791`, `:1383-1393` |
| A-2 to A-4, A-10 to A-12; C-5 to C-7: the version bullets, the labels, the changelogs | Each old bullet keeps its own text behind its new label; the entries cite PO-S for the date only and rulings 208 to 210 as the orchestrator's |
| T-1 to T-4 | Nothing of the story's own record is rewritten: each addition stands behind the old sentence and carries its date or its record. With B-3, Could 14 and Should 5 |
| Z-1 to Z-6 | They take out exactly the two notes, the two changelog items, the sentence of D-5 and the mark of E-2; no other text of Part 1 marks the code as open (T-2 says "From the close of bug record BUG-049 on", which stays true) |
| The conditions of the close-out | The plan's step I4 and section 11: the same eight searches in the same order, the same four files, the adapter's pair. Counted in the plan's edit texts by reading: 3, 3, 1, 1, 1, 2, 2, 1. Run at `51537844`: 0, 1 (`BW:161`), 0, 0, 0, 0, 0, 0, as the record says. The search for the rulings is rightly limited to the decision appendix; it prints nothing yet |
| Attribution | PO-S is Record 84 and decides the time only. No edit cites ruling 208's sentences on SC-2 or SC-3 as standing; where ruling 208 is cited alone (a restore is not closed) the part stands |
| The cascade | Own searches over the designs, the contracts, the requirements, `README.md` and the planned stories U-088, U-089 and U-073 for a blocked or hung call, time limits, `closeFolders`, `close()`, pooled connections, the accepted limit, the turn, what a cancelled run ends as, and the force stop. No sentence found that becomes untrue and is neither edited nor handed over, except story U-086 `:389` (Should 5) |

### Script

Taken out of this record and run in a new folder outside every repository, by a helper agent on the reviewer's instruction, because the reviewer had no shell. The reviewer read the script and the results. In the repository only `check` was run; `git status --short` was the same before and after.

| Run | Result |
|-----|--------|
| `check` on the repository | `mode check texts 42 close-out 6 bad 0`, exit 0; 108 lines `ok`, none `BAD`, none "not compared"; the output is the record's block, line for line |
| The blobs | All 48 of the table equal those printed. The eight "Start, LF" equal `git ls-files -s` at `51537844`. The bug record: `deb197b0…` before, `602cc393…` after. The plan is `34fe27a2…` |
| On copies: `check`; `closeout` and `close` before `apply` | `bad 0`; `bad 18` twice, nothing written |
| `apply`, `applied`, `closeout` | `written: 9 documents`; each `bad 0`, exit 0 |
| `check` and `apply` once more | `bad 112`, exit 1; nothing written |
| `close`; `close` once more | `written: 4 documents`, `bad 0`; then `bad 16`, nothing written |
| One line more at the end of CNTR-MODERNIZATION-004: `close`; `close` with its blob given | `bad 1`, nothing written; `bad 0`, and the line is kept with its CRLF |
| An old text twice (V-1); an old text gone (V-2); `apply` after that | `BAD … old at start 2, old before 2 …` and `BAD … old at start 0, old before 0 …`, each run `bad 8`, no traceback; nothing written |
| Started from inside the repository | Stops at once, exit 1 |
| Line endings after `apply` and after `close` | The three CRLF documents stay CRLF; DES-MODERNIZATION-009 keeps its lines 12 to 14 as LF; story U-086 has LF in lines 1 to 48 and the bug record in lines 1 to 29; the three LF documents stay LF |
| Lines added and removed, each copy against its original | 16 and 9; 127 and 8; 6 and 2; 3 and 1; 7 and 0; 4 and 3; 5 and 2; 1 and 1; 1 and 1 (in the order of the table of paths) |
| Front matter | All nine load as YAML after `apply` and after `close` |

By reading: an edit is applied by its text, with either line end; counts are taken on the LF form; an old text that stands twice or not at all, or a new text that is there already, is reported and nothing is written; both orders are compared; `closeout` and `close` compare each of the four documents with "End, LF" first. The script cannot know the conditions of the close-out table; those are the orchestrator's.

### To be ruled by the orchestrator

1. **Ruling 209 (3), "every later message of the same folder fails at once":** corrected as B-2 says, in the contract and in what the owner is told.
2. **The close at the end of a run (Should 4):** a tenth accepted limit, or a sentence of Rule 9 without a number.
3. **Should 1:** the words are narrowed (recommended), or the plan's helper takes in the two places, which is a change of code and a second amendment.
4. **The owner's remedy (Should 5):** whether Rule 9 names it, and that the owner is told with ruling 210 that the force stop stays for one case.
5. **For the planner's amendment of words:** the four remarks; the plan's 3.7, third bullet (B-1); its 3.8, R2 and the table of A1, point 3 (B-2); the two references to ruling 209.
6. Texts that are taken change the end blobs: `check` and the table of blobs are done again, and the changed texts are read once more.

### Not verified in the review

- **Nothing of the app was built or run.** The fix is read from the plan's section 4 and the edit texts of its tool, not from code. The planner's probes and models were not repeated.
- **Nothing on Android,** by anybody. Whether Android reports no active network while a connection can be made (Should 6 (b)), and what the close of a TLS socket laid over a plain one does to a waiting read (Should 7 (a)), were not run or read in the platform; how a stream that inflates reads from its socket is general knowledge of the Java library.
- **B-2 is by reading:** nobody ran a restore against a server that stops answering.
- **WorkManager's behaviour** is the plan's reading of the class files of 2.9.1; not read again.
- **Read by search hits only:** stories U-073, U-088 and U-089; the decision appendix (Records 84 to 96 by their headings); DES-MODERNIZATION-012 and -014 beyond the notes at the head; the requirements.
- **The six passages that CR-005 and CR-006 quote** from CNTR-MODERNIZATION-007 were not counted again on the amended copy.
- **The script's runs** are the helper agent's; the reviewer did not see the copies.
- **Rulings 208 to 210** were read in the bug record's two notes of 2026-12-25; they are not in the decision appendix yet.

### Second pass

**Verdict: PASS.** No Blocker stands. The three Blockers and the nine Shoulds are cured in the edits' texts as they now stand, two of the Blockers with a remainder in words. New with the third round: five Shoulds (22 to 26), five Coulds (27 to 31) and three Observations, numbered on from the first pass; none is an untrue sentence of the kind the first pass failed. Part 1 can be approved and applied once each Should is taken or declined with a reason, and Should 26 is ruled. If the words below are taken as they stand and `check` ends in `bad 0` with new blobs, no third pass is needed.

Read for this pass: the section "Third round", every edit of Part 1 and of the close-out as it stands, "Is this a change of meaning", the evidence table, the close-out table, the hand-overs, the checklist and the scope concerns; ruling 211 in the bug record's third note of 2026-12-25; the plan's section 4 and its edits E-13, E-17, E-18 and E-20 again. Numbers of limits and gaps are those of the third round.

**The first pass, point by point**

| Point | Judged | Where, and what is left |
|-------|--------|-------------------------|
| B-1 | **Cured, with a remainder (Should 22)** | C-10, "Rule 6 stands", and C-9. Followed through every way out of `appendMessages` (`Folder:1160-1250`): a cut before a message's command, in its text, or while its final reply is awaited leaves "may have stored"; a cut in the search after the `OK` (`Folder:1231`, `:1285-1287`) and a cut at a later message leave an earlier message stored. No branch is left in which the new reason is untrue. The remainder is the changelog's sentence |
| B-2 | **Cured, with a remainder (Should 23)** | C-10, "A call that a limit ends"; "Is this a change of meaning", 2; the restore record. "No later message … is fetched: each fails", the `NOOP` or the new connection, "at once" with a server that answers and "(seen in a probe)", "(read, not run)": all as read. Four words go beyond it: "up to the limits above" |
| B-3 | **Cured** | T-2: the connect, the lookup and the pause are named. Could 28 for the one case it still leaves out |
| Should 1 | **Cured** | A-7, C-10, the close-out's first row, the hand-over to U-088, 5. Against the planned code: an operation is called on the first transport only inside `backupCursors`, which is inside the helper of E-18; on the second only inside the helper of E-20. A transport on which nothing was called is the one the plan does not close (`BW:202-203`, `:518-531`), and the rule no longer asks for it. Could 27 for the example's comment; Should 26 for the planned javadoc |
| Should 2 | **Cured** | C-10, "Who closes" |
| Should 3 | **Cured** | A-9. A second refusal in the second pass reaches the catch of `MailException` (`BW:532`) and so falls under the exception, rightly |
| Should 4 | **Cured** | Limit (5) and known gap 5, with their evidence; the counts and the cross-references follow (below) |
| Should 5 | **Cured** | A-7 ("The owner's remedy"), A-12, D-4, T-4. It stands in CNTR-MODERNIZATION-004 only, which is the right place |
| Should 6 | **Cured** | C-10 (the limits; known gap 7); A-7, limit (7), with Could 29 |
| Should 7 | **Cured** | A-7, C-10 ("What was shown"), D-2 |
| Should 8 | **Cured** | A-8 |
| Should 9 | **Cured** | Hand-over to U-073, 2: "Limit (10)" |
| Coulds 10 to 21 | **Taken,** as the round's table says | Each read in its edit. Could 15's second form is declined with a sound reason: one note that carries both dates is enough. Could 16 is a close-out row of its own; Could 18 with Could 31 below |
| Observations 1 to 6 | **Answered** | 1: the paragraph is gone. 2: the added line is given and the blob repeats (Script). 3, 5, 6: taken. 4: the planner's (ruling 211 (3)) |

**New with the third round**

| # | Grade | Edit | Finding | Expected words |
|---|-------|------|---------|----------------|
| 22 | Should | C-7, changelog of v4, item 3 | **The changelog still gives B-1's reason.** "… names the two new ways in which a connection can end before the `OK` is read", while C-9's bracket now says, rightly, that they are ways to the search after the `OK` as well | "Its accepted limit "a message can be uploaded twice" names the two new ways in which a call can be cut: before the `OK` is read, or in the search for the new message's id after it." |
| 23 | Should | C-10, "A call that a limit ends" | **"Up to the limits above" promises a bound that the same rule denies.** A new connection begins with a host-name lookup, which has no limit of the transport's (known gap 3), and its handshake has none of its own (known gap 7). It is the one sentence of the round that is still a little too favourable. Not graded a Blocker: it is no longer untrue of the usual case (a silent server), it says "read, not run", and no turn hangs on a restore | "… with one that does not, each later message waits for it again: for the reply to the `NOOP`, or for a new connection, with the time limits above and their known gaps 3 and 7 (read, not run)." |
| 24 | Should | D-4 | **"What stays, accepted by rulings 208 to 210"** now heads a list that holds the close at the end of a run and is followed by the owner's remedy; both are ruling 211's. A-7 and C-10 say "208 to 211" | "accepted by rulings 208 to 211". The same in this record's head of "New bug records at BUG-049's close", whose first record now holds limit (5), and in row 9 of "Scope Concerns" |
| 25 | Should | Hand-over to U-088, 4 | **"A-8 has added three sentences":** since the third round there are four. The line is to be written into the story | "four sentences" |
| 26 | Should | "Against the plan's proposed texts" (its sentence on E-12 and E-13); to be ruled | **"They need no change" is no longer so.** The plan's E-13 puts into the port's javadoc, which cites Rule 7: "a call of another thread that waits for the server then ends with a `MailException`", without the condition of ruling 210, and "The worker closes each transport it has created when its work with it has ended", against "has used" and "when the run's work has ended". The helper's comment in E-17 has the first fault too ("A thread that waits for the mail server inside [work] is released by that"). The javadoc is code: `Port`, `WC` and the tool get other blobs if it is corrected, which is more than "words only" | Either the planner's second amendment corrects the two comments before the gates (recommended: the gates have not run, and a javadoc that says more than its contract is the fault this item began with), or they are left by ruling and the record says so in place of "they need no change", with the work item that takes them |
| 27 | Could | C-12 | "… when its work with it has ended" kept the words that Should 1 changed in the rule | "when the run's work has ended" |
| 28 | Could | T-2 | "Not within the 5 s:" reads as a full list and leaves out limit (5) | At its end: "and a close that waits would hold the lock too (Rule 9, limit (5); none was seen)" |
| 29 | Could | A-7, limit (7) | "… on an encrypted or a compressed connection, which lasts until a whole TLS record has arrived" does not fit the compressed one; known gap 7 has it right | "… which lasts until a whole TLS record has arrived (for the first read: until the handshake has ended) or, on a compressed connection, until the stream can give out data, however slowly" |
| 30 | Could | Scope Concerns, remark 1 | "Known gap 6 says "a server, or somebody on the network path"": it is known gap 7 now, and the remark goes to the planner | "Known gap 7" |
| 31 | Could | C-10, "The time limits of a call" | "By the reckoning of BUG-049's plan only the list of a very large folder … gets there": the plan names that list as the largest answer and says that none comes near the limit on a usable link (its 3.5 and R2); "gets there" is not its reckoning | "By the reckoning of BUG-049's plan the largest answer is the list of a very large folder in a restore; over a link slow enough for it to take more than 300 s, that restore fails at each attempt." |

**Observations**

- **Fix Checklist, 7,** names the plan's blob of Amendment A1 and asks for the second amendment in the same step. Once that is in, the plan has another blob; the head of this record and "Affected In-Progress Work" still name `34fe27a2…`. For "Execution".
- **Record 97** is "for the first three" in "Source of Truth" and in the checklist, and for all four by the coordinator's word for this pass. The close-out's search does not depend on the Record's number.
- **The search for the rulings** matches "Ruling 208" and not "Rulings 208 to 211": each of the four has to stand once in the singular, as the appendix writes its rulings today.

**The renumbering** is consistent where it goes into a document. Read on copies after `apply`: the ten limits stand once each and in order in Rule 9; the eight known gaps once each and in order in Rule 7; "nine" and "seven known" occur nowhere in the four documents except in two older sentences on the port's operations; every "known gap n", "limits (n) to (m)" and "limits (9) and (10)" points where it should; K-6's numbers are right against the code at `51537844`; Z-1's old text is A-5's new one (the script finds it once). In this record's own prose the old numbers stand only in "Second round", which says so, in the first pass above, and in the two places of Should 24 and Could 30.

**The close-out conditions as they stand.** The eight searches, their counts, the four untouched files and the adapter's pair are the plan's (its step I4 and section 11), unchanged since the first pass. The new row can be checked as written: `"transport-close"` stands in the plan's E-17 once and in its tool once, which gives one line in `WC`; at `51537844` it prints nothing. The row on the rulings prints nothing today, as expected before Part 1's commit. The row on QA's words waits for the planner's second amendment and can be checked only against the plan as it then stands. Nothing else is uncheckable at the close.

**"To be ruled" of the first pass.** 1, 2 and 3 are ruled (ruling 211 (1) and (2)). 4: Rule 9 names the remedy; that the owner is told of it is the orchestrator's act and is not visible here. 5: open by design, at the planner (ruling 211 (3)), now with Should 26. 6: done; the blobs are new and were computed again.

**Script**

Run again by a helper agent in a new folder outside every repository, with the script freshly taken out of this record; it is byte for byte the script of the first pass. In the repository only `check` was run; `git status --short` was the same before and after, and nothing is staged.

| Run | Result |
|-----|--------|
| `check` on the repository | `mode check texts 42 close-out 6 bad 0`, exit 0; 108 lines `ok`, none `BAD`; the output is the record's block, line for line |
| The blobs | All 48 of the table equal those computed; the eight "Start, LF" equal the blobs of `51537844`. The bug record: `fbe0b83f…` before, `ea837d36…` after, as the record says |
| On copies: `closeout` and `close` before `apply` | `bad 18` twice; nothing written |
| `apply`, `applied`, `closeout` | `written: 9 documents`; each `bad 0` |
| `check` and `apply` once more | `bad 112`; nothing written |
| `- one line more` with a CRLF at the end of CNTR-MODERNIZATION-004: `close`; `close` with the blob given | `bad 1` with `55559c94f0b73eba3fccced0053d3742e9703992`, the record's value, nothing written; then `bad 0`, and the line is kept with its CRLF |
| `close`; `close` once more | `written: 4 documents`, `bad 0`, the four "After close-out" blobs; then `bad 16`, nothing written |
| Line endings | As recorded, after `apply` and after `close`: the three CRLF documents; DES-MODERNIZATION-009 with LF in lines 12 to 14; story U-086 with LF in lines 1 to 48; the bug record in lines 1 to 29; the three LF documents |
| Front matter | All nine, and this record, load as YAML after `apply` and after `close` |
| After `close` | No "Code not yet at v7", "Code not yet at v4", "K-6", "Not in the code until" or "until it is done the notes of open code" is left |

**Not verified in the second pass.** As in the first pass: nothing of the app was built or run, nothing on Android, the planner's probes not repeated, the fix read from the plan's text. Should 23 is by reading. The planner's second amendment does not exist yet and was not read; nor was the decision appendix's Record for rulings 208 to 211. The six passages that CR-005 and CR-006 quote were not counted again. The script's runs and the counts on the copies are the helper agent's.

### Third pass: the addition at the close (2026-12-25)

**Verdict: FAIL.** One Blocker, three Shoulds, four Coulds, four Observations. The Blocker is one clause, written twice, that the addition's own evidence contradicts; it is cured by words. Everything else of the twenty-five edits holds against the code at `0846512f` and against the evidence named, the device check above all; and the mechanics hold: all thirty-one close-out edits apply by text and in both orders, Z-1 to Z-6 are byte for byte those of `HEAD`, and the five blobs after the close-out are the record's. Findings are numbered on from the second pass (B-4; 32 to 38).

Read for this pass: the addition's prose before Z-7; each of Z-7 to Z-31 as a word-by-word comparison of its old and its new text; Rule 6's bullets, Error Handling and both changelogs as they stand on a copy after `close`; rulings 216, 217 and 219; the device check in full; the code named below.

**Blocker**

| # | Edit | Finding | Expected words |
|---|------|---------|----------------|
| B-4 | Z-10; Z-25 | **"No run has produced such a cut" is untrue, and Z-27 says so in the same rule.** Z-10 (Rule 9): "Reasoned from the code; no run has produced such a cut, and none has shown a second copy". Z-25 ("Rule 6 stands"): "no run has produced such a cut or shown a second copy". Z-27 (b), a few bullets on: "the worker's helper, run around the library, recorded an upload that was confirmed 0.3, 1 and 1.9 s after the cancel and cut, at 2.0 s, one that was confirmed after 2.1 s or never". The depth check's second round has that run with its outcome (its table, the row "after 2.1 s": "nothing recorded; the server has the text and confirms it"): a close that fell between an upload's last byte and its confirmation, which is the cut these sentences speak of. What no run has shown is narrower: such a cut in a test of the app or on a device, and a second copy in a mail account | Z-10: "Reasoned from the code, and seen in a probe outside the app: the worker's helper, run around the mail library, cut at 2.0 s an upload that the server confirmed 2.1 s after the cancel, and the server had the text (CNTR-MODERNIZATION-007, its Rule 7, "What was shown", (b)). No test of the app and no run on a device has produced such a cut, and nobody has seen a second copy in a mail account." Z-25: "Reasoned from the code and seen in a probe outside the app ("What was shown", (b)); no test of the app and no run on a device has produced such a cut, and nobody has seen a second copy in a mail account." |

**Shoulds**

| # | Edit | Finding | Expected words |
|---|------|---------|----------------|
| 32 | Z-9; Z-25 | **"An SMS is taken again by the look-back record" leaves out the exception that Rule 6 states for the same gap.** Rule 6, "the same date", which Z-18 keeps: "SMS are safe through the look-back record, unless two are the same in date, address and text". The record holds date, address and text of each SMS it knows, so the twin of a stored SMS is taken for stored. With Z-9 and Z-25 the two contracts and Rule 6 say three things of one case. The case is rare (dates of SMS are in milliseconds); the sentence is flat | Z-9: "An SMS is taken again by the look-back record, with the exception that Rule 6 names (two that are the same in date, address and text)." Z-25: "an SMS is taken again by the look-back record, with the exception named there (BUG-052)" |
| 33 | Z-12; Z-22; the new row of the close-out table | **"Bug record BUG-056 holds the limits (1) to (8) for a cure" and "holds the eight" say more than ruling 219 (1) gives that record.** Its list: a write blocked on an encrypted connection, a read behind a full send buffer with and without a cancel, a connect, a TLS record that trickles, a repeated go-ahead, the closing threads, the helper's two unguarded places. It names neither the host-name lookup (3) nor the adapter's pause (4) nor a close that waits at the end of a run (5), and the record is a scaffold whose body is still to be written. The table's new row asks only that the records "exist" | Either BUG-056's body names all eight before `close`, and the row says so ("the bug records they cite exist and hold what the edits say they hold"); or Z-12: "Bug record BUG-056 holds, for a cure, what of the limits (1) to (8) a watchdog or a plain socket under the TLS layer would end", and Z-22 likewise |
| 34 | Rule 6 of CNTR-MODERNIZATION-007 (no edit); to be ruled | **There is a sentence that should point to BUG-059.** Rule 6: "`appendMessages` returns only after the server has stored **every** message of the call … only `OK` counts". The case BUG-059 holds goes against it: after a read error the library's size calculation returns 0, the upload is announced with 0 bytes, and an `OK` to that empty message would count as stored (the bug record's note of 2026-12-24, from BUG-051's reviews; by reading, run by nobody; older than this item). None of Rule 6's known gaps names it, and the addition says rightly that no text points to what BUG-059 holds. It is not made untrue by BUG-049, so it is no Blocker here | One more close-out edit, in Rule 6's list: "**Known gap: a size that cannot be computed.** After a read error in the calculation of a message's size the library announces 0 bytes; an `OK` to that empty upload would count as stored (by reading, run by nobody; as before v3; BUG-059)." Or the orchestrator rules that BUG-059's own change record brings it |

**Coulds**

| # | Edit | Finding | Proposed |
|---|------|---------|----------|
| 35 | Z-11 | Rule 9 keeps "What this rests on, in three kinds (in full: … "What was shown")" from CR-024, while Z-11 adds the check on a device to it and Z-27 makes "What was shown" "four kinds" | One edit more, or Z-11 widened to take the words in: "in four kinds" |
| 36 | Z-9 or Z-18 | Which entries share a date in practice is said nowhere. The date of an MMS is in whole seconds (`BackupQueryBuilder.java:126-129`), that of a call-log entry in milliseconds (`:148-150`) | "In practice these are two MMS of the same second; the date of a call-log entry is in milliseconds" |
| 37 | Z-20 | "One more copy at each run": the cut is a mail failure, so the same backup is tried again at attempts 0 to 3, and each attempt uploads the message once more; and what comes after that message in the run waits behind it, as Rule 6 says of a message the server refuses every time | "one more copy at each attempt, and what comes after that message is held back" |
| 38 | Z-28 | Lines of Error Handling at 107, 106 and 98 characters. The section has had longer lines since CR-021 and nothing is searched there | Wrap, or leave |

**Observations**

- **Rulings 218 and 219 are not in the decision appendix** (no line at `0846512f` or in the working tree; 208 to 217 each have one). The row of the rulings fails until the orchestrator has written them; the addition says so itself.
- **The four bug records of ruling 219 (1) are scaffolds outside Git.** Both contracts, the design and the story will name BUG-056, BUG-057 and BUG-058 (and BUG-052) on the day of the close; Should 33.
- **"Before any code had reached it"** stays in both "Current version" bullets, in the Notes of CNTR-MODERNIZATION-004 and in DES-MODERNIZATION-005's paragraph, beside "it is done" in items 6. It is true as history and needs no edit.
- **Two lines of the record's second output block** (`bad 1` with only CR-024's four arguments; `check` with `bad 173`) were not run again.

**Found right, edit by edit**

| Edits | Against |
|-------|---------|
| Z-11, Z-27 (d), Z-29: the check on a device | `device-check.txt`, line by line. "After its third message had been recorded": the tap came at the third "watermark advanced" line, and the fourth message was recorded 0.64 s after the mark. "Three times in or before its first message": tries 1 and 2 in the pass, try 3 before it. "Within two seconds of the tap": 0.67, 1.73, 1.87 and 1.06 s after a mark that was set before the tap, so no smaller figure can be given, and none is. "The next backup was served", "no call was cut": so in all four. "Did no harm", "was not looked at", "for a run that ends in time", "the counts are the app's own": QA's three reserves are in the words. "That a close ends a read on Android's TLS": not run, and said so in all three places. 2.1 to 3.0 s in ten backups and 0.4 to 1.0 s in 142 passes: the record's 2115 to 2990 ms and 397 to 1044 ms |
| Z-9, Z-12, Z-18, Z-25, Z-30: the same date | `BackupQueryBuilder.java:124-152`: both queries ask for `date > ?` with the stored date, and the stored date is the returned date of the last call that returned (`BackupWorker.kt`, the write after the append). So an entry is left out exactly when its upload throws and the entry of its kind stored just before it in the same run has its date. "It is in neither place and stays so" is the plain consequence and is said. "A new way into it, since before v7 a cancel never made an upload in flight fail": right. Z-12 corrects "delayed, not lost" where it stood flat. With Should 32 and Could 36 |
| Z-15, Z-24, Z-27 (b): the state without a cancel as run | The plan's Amendment A4 ("the sixth probe": through the library, both desktop TLS implementations, with and without a close by the app) and the depth check's second round (the same, and on the class files of the code before the fix), as far as their summaries say it; ruling 216. The words give two probes, desktop, loopback, a time-out of 4 s or 5 s in place of the 120 s, and "not run on Android": not more |
| Z-20: a search of more than 300 s; `APPENDUID` | `ImapFolder.java:1196-1240` and `:1254-1288`: with an `APPENDUID` in the confirmation the id is taken from it and the loop goes on to the next message; without one the search by Message-ID runs inside the same call, and an I/O error in it throws although the `OK` was read. "Each later backup uploads the message again and meets the same search" follows; Could 37. The clock: `System.nanoTime()`, as the depth check read it; marked as general knowledge |
| Z-28: a third unchecked exception | `ImapResponseParser.java:354-366` (a failure in the callback that is no I/O error is kept) and `:47-49` (thrown on as a `RuntimeException`); the adapter's `importMessageBody` catches the library's checked exception, an I/O error and an `IllegalArgumentException` only (`K9MailTransport.java`, its three catches). "Three", with the sentence from CR-024 that the count is not complete, reads right |
| Z-26: a wrapper passes `close()` on | The MUST is right in itself: a transport that wraps one with connections and keeps the default leaves those connections open at every close, whatever the language. The sentence on Kotlin's `by` carries its reserve ("not confirmed by a compile"); it agrees with what I know of Kotlin's delegation and Java default methods, which is general knowledge too |
| Z-8, Z-13, Z-14, Z-16, Z-23 | Each marked as general knowledge or as reasoned, with "run by nobody". None contradicts another sentence: Z-8 and Z-20 say of two different clocks what each does in a sleeping phone and in a frozen process. Z-14 puts the sentence on the code before v7 into the past tense, which it needs once Z-1 has taken the note of open code away |
| Z-10: the measured pass; an upload longer than a job's time | The device check's figures; the second half is marked "reasoned; run by nobody". With B-4 |
| Z-7, Z-17: item 8 of each changelog | They name what the edits bring and no more; items 6, 7 and 8 read in order after `close` |
| Z-19, Z-21, Z-22, Z-30, Z-31: the bug records by id | Ruling 219 (1), for BUG-057 and BUG-058; Should 33 for BUG-056 |
| "Found and not edited" | Agreed in each point. A stop by the system at every attempt (the security review's S-2): no sentence of the six documents is wrong about it; Error Handling's "a stopped run counts as a run attempt" and "the work returns to `ENQUEUED`" stand, and that nothing counts such a backup is the hand-over to story U-089 |

**After all thirty-one, on a copy:** ten limits in Rule 9 and eight known gaps in Rule 7 with the same numbers (Z-7 to Z-31 add none and renumber none); no "Code not yet at", no item K-6 and no "Not in the code until" is left in the five documents, and "nothing had been run on Android" stands only in item 8 of CNTR-MODERNIZATION-004's changelog, which says that it is gone; BUG-052 and BUG-056 to BUG-058 are named where the texts speak of what is not built, BUG-059 nowhere (Should 34).

**Script and mechanics**

Run by a helper agent in a new folder outside every repository, with the script freshly taken from this record. Against the repository only `closeout` was run, which writes nothing; `git status --short` was the same before and after, and nothing is staged.

| Run | Result |
|-----|--------|
| The script against that of `HEAD` | Three hunks: the description of `closeout` and `close`; the first test's numbers (31 close-out edits, 73 ids, five documents); one new line that prints the blobs after the close-out. Nothing else |
| Z-1 to Z-6 against `git show HEAD:` of this record | Key, old text and new text byte for byte the same, all six. The 42 edits of Part 1 likewise |
| `closeout` on the repository with the five arguments | `mode closeout texts 42 close-out 31 bad 0`, exit 0; 31 lines `ok` for Z-1 to Z-31; "reverse order gives the same texts"; the output is the record's block, line for line |
| `closeout` without them | `bad 5`: the five documents, each with its present blob |
| On copies: `close` with the five arguments | `written: 5 documents`, `bad 0`. After it: `CNTR-004=80bc963f…`, `CNTR-007=88e2ca92…`, `DES-005=b55e1f08…`, `DES-009=a149b3e0…`, `U-086=07bdefd2…` in the LF form, and the working-copy forms: all ten are the record's "After close-out" values. The other five files unchanged |
| `close` once more | `bad 67`; nothing written |
| Line endings; front matter | The three CRLF documents stay CRLF; DES-MODERNIZATION-009 keeps LF in lines 12 to 14 and story U-086 in lines 1 to 49. All nine front matters load as YAML after `close` |
| The conditions of the table at `0846512f` | The thirteen searches print 3, 3, 1, 1, 1, 2, 2, 1, 1 and four times 1; the four files of "not touched" print nothing against `05c80659`, whose code is that of the start; the adapter's pair is `9 0`; `HungConnectionTest` has ten tests, the suite 1116. Each is checkable as written. Open: rulings 218 and 219 in the appendix; the bodies of the four bug records |

**To be ruled by the orchestrator:** Should 34 (a known gap in Rule 6 for BUG-059 now, or with that record); Should 33 (the body of BUG-056, or narrower words).

**Not verified in the third pass.** Nothing of the app was built or run. `review-code.md`, `review-security.md` and `qa-results.md` were not read by me: what the addition takes from them (S-2, S-3, S-5, S-6, W-1, W-5, Q-1, Q-5, QA's reading of the device check) is judged against the code, the device check and rulings 216 to 219, not against the reports' own words. The plan's Amendment A4 and the second-round reports were read only in the lines named above. `FetchBodyCallback.java` and `MimeMessage.java` (Z-28's two inputs) were not read; nor were the four new bug records. The old texts of Z-7 to Z-31 were read as word-by-word comparisons, and Rule 9 and Rule 7 after `close` through them, not once more in full. The script's runs and the texts on the copies are the helper agent's.

---

## Execution

Part 1 was applied by the orchestrator on 2026-12-25, after four rounds of the author, two review passes (FAIL on three Blockers in words, then PASS), rulings 208 to 212, the plan's Amendments A1 and A2, and the record's approval (draft, in-review, approved through the Artifact Librarian). Applied before BUG-049's plan gates, as for CR-021 and CR-022.

### Changes Made

| File | Change | Layer |
|------|--------|-------|
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` | A-1 to A-12: version 7; Rule 7 and Rule 9 (giving the turn back; ten accepted limits; the owner's remedy); Error Handling (a call ended by a time limit; a `MailException` in a cancelled backup); the list of open code | Contract |
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-007-mail-transport.md` | C-1 to C-13: version 4; the operation `close()`; Rule 6's bracket; the new Rule 7 with eight known gaps; the note of open code | Contract |
| `sdlc/artifacts/design/modernization/DES-MODERNIZATION-005-workmanager-scheduler-design.md`, `DES-MODERNIZATION-009-mail-acl-k9-unpin-design.md`, `DES-MODERNIZATION-014-toolchain-runtime-libraries-platform-level-design.md` | D-1 to D-5, E-1 and E-2, F-1 and F-2 | Design |
| `sdlc/artifacts/build/sprints/sprint-025/U-086-backups-wait-for-one-another.md` | T-1 to T-4: dated additions to a done story's text | Story text |
| `sdlc/artifacts/build/sprints/sprint-025/BUG-049-one-hung-network-call-stops-all-later-backups-until-the-process-ends.md` | W-1, W-2: front matter and AC-5 | Bug record |
| `sdlc/artifacts/build/change-records/CR-005-cntr-007-package-names-after-mail-migration.md`, `CR-006-cntr-007-xoauth2-status-retry-removed.md` | V-1, V-2: the notes on the next free version | Change records (draft) |

No code and no test is changed by this record; the code follows in BUG-049.

### Verification Evidence

The script of the section "Applier's check", taken out of this record after its approval and run from a folder outside the repository:

- `check` before applying: `mode check texts 42 close-out 6 bad 0`.
- `apply`: `written: 9 documents`, `mode apply texts 42 close-out 6 bad 0`.
- `applied`: `mode applied texts 42 close-out 6 bad 0` (it compares the end blobs of the eight documents of the table).
- A further `check`: `bad 112`, as intended.
- `closeout` (the close-out edits simulated on the applied state): `mode closeout texts 42 close-out 6 bad 0`.
- "Code not yet at v7" stands once in CNTR-MODERNIZATION-004 and "Code not yet at v4" once in CNTR-MODERNIZATION-007; both contracts are still `approved`.
- Rulings 208 to 212 are in the decision appendix, Record 97, each named once in the singular.

### Commit Traceability

| Commit | Date | Branch | Scope | Author |
|--------|------|--------|-------|--------|
| the commit that adds this record (its message names CR-023) | 2026-12-25 | `sdlc/modernization-plan` | this record, the nine documents, the decision appendix (Record 97) | Orchestrator |

### Close-out (2026-12-25, at the close of BUG-049)

BUG-049 was built as Part 1, CR-024 and the plan's Amendments A3 and A4 say (end commit `0846512f`; code review, security review and QA: PASS). The orchestrator then:

1. Checked the conditions of the close-out table on `0846512f`: the thirteen searches print 3, 3, 1, 1, 1, 2, 2, 1, 1, 1, 1, 1 and 1 lines; `RestoreWorker.kt`, `ImapFolder.java`, `BackupTurn.kt` and `RemoteStore.java` are untouched; the adapter's pair is `9 0`; ten tests of `HungConnectionTest` and 1116 in all, 0 failures, in the end gate and in QA's own executed run; QA reports AC-1 to AC-3 in the words of the plan's section 8 and neither AC-1 nor AC-2 as fully met.
2. Had the addition "at the close of BUG-049" written by this record's author (Z-7 to Z-33) and reviewed once (FAIL on one clause, corrected in a last round; ruling 220).
3. Wrote the bodies of BUG-056 to BUG-059 (BUG-056 names each of the limits (1) to (8) and what would end it; BUG-059 the upload announced with 0 bytes) and Record 100 with rulings 218 to 220; rulings 208 to 220 stand in the decision appendix, each once in the singular.
4. Took the script out of this record again and ran it from a folder outside the repository with the record's path and the five arguments (`CNTR-004=0e685345…`, `CNTR-007=838ed821…`, `DES-005=75b4b925…`, `DES-009=6f81ab6b…`, `U-086=45a0d576…`): `closeout`: `mode closeout texts 42 close-out 33 bad 0`; `close`: `written: 5 documents`, `mode close texts 42 close-out 33 bad 0`.
5. Compared: `git hash-object` gives `4aaa74f29ed88d9394dbfc4221150287a9af5e25` for CNTR-MODERNIZATION-004, `b5bedcb93ca1e4968dcbbb3e8a595b3578c72cc2` for CNTR-MODERNIZATION-007, `b55e1f086820b858b72301ee73d861a7d4a01087` for DES-MODERNIZATION-005, `a149b3e01aac7a764ec9acabaa1969d10db484d3` for DES-MODERNIZATION-009 and `07bdefd20be628dd97a3d5022e45bc6fe6765f2a` for story U-086: the table's "After close-out" values. Both contracts are still `approved`; "Code not yet at v7" and "Code not yet at v4" are gone.

| File | Change | Layer |
|------|--------|-------|
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` | Z-1, Z-2 and the edits of the addition at the close for this contract: the list of open code is gone; what the device check saw; the same-date clause; the measured pass; limits (1) and (6) as run; the clocks; the bug records by id; four kinds of evidence | Contract |
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-007-mail-transport.md` | Z-3, Z-4 and the edits of the addition for this contract: the note of open code is gone; Rule 6's known gaps (the same date; a size that cannot be computed); Rule 7 (a wrapper passes `close()` on; a search of more than 300 s; known gaps 1 and 6 as run; "What was shown" in four kinds); Error Handling (a third known unchecked exception) | Contract |
| `sdlc/artifacts/design/modernization/DES-MODERNIZATION-005-workmanager-scheduler-design.md`, `DES-MODERNIZATION-009-mail-acl-k9-unpin-design.md` | Z-5, Z-6, Z-29, Z-30 | Design |
| `sdlc/artifacts/build/sprints/sprint-025/U-086-backups-wait-for-one-another.md` | Z-31: the bug records by id and the measured pass, in a done story's dated addition | Story text |

**What stays outside this record:** BUG-056 (no watchdog), BUG-057 (a second copy after a cancel in a first message), BUG-058 (a restore), BUG-059 (a size of 0), BUG-052 (the same date), BUG-039 item 11 (the test that failed once); the hand-overs written into stories U-088, U-089 and U-073.

**Was open after the commit of Part 1, and is done by the close-out above:** the close-out edits, applied by the orchestrator when BUG-049 closed, under the conditions of their table.

---

## Closure

- **Root Cause Category:** An accepted limit in an approved contract that was worded more favourably than the code (a time limit per read was taken for a limit per command), found by a security review after the lock of story U-086 made every later backup depend on it
- **Prevention Recommendation:** A sentence in a contract that states a bound names what the bound rests on (a test of the app, a probe outside it, or general knowledge) and the cases it does not cover; a planner's or a ruling's words on a bound are checked by a run before they go into an approved text.
- **Closed By:** Orchestrator (Part 1 implemented on 2026-12-25 before the plan gates; the thirty-three close-out edits applied on 2026-12-25 when BUG-049 closed)
- **Date Closed:** 2026-12-25
