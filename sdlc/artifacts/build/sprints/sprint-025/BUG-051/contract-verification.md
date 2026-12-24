---
artifact_type: gate-result
gate: contract-verification
gate_id: "contract-verification"
checkpoint: plan-gate
story_id: "BUG-051"
verdict: PASS
severity: blocking
iteration: 1
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-24T21:43:30Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/BUG-051/plan.md (iteration 1 with Amendment A1, uncommitted, blob 30075691b168c161672455830ebfdf0716f72897)"
base_commit: "40b1b8ed"
contracts_checked:
  - CNTR-MODERNIZATION-007 (mail transport, version 3, approved, blob be5fc5dc7218de4476edbc26a23cd3d8fdba2ae9)
  - CNTR-MODERNIZATION-004 (scheduler, version 6: INV-3, Rule 9, Error Handling)
  - CNTR-MODERNIZATION-006 (state repository: Error Handling)
designs_checked:
  - DES-MODERNIZATION-009 (port surface and exception mapping; the rest searched)
  - DES-MODERNIZATION-005 and -014 (searched only)
requirements_checked:
  - REQ-MODERNIZATION-020 (AC-9, AC-10, AC-11)
  - other requirements (searched only)
blockers: 0
recommendations: 6
---

# Gate Report: contract-verification (BUG-051)

## Verdict: PASS

- **Blockers:** none. No binding sentence of CNTR-MODERNIZATION-007 v3 is contradicted by the plan or left unrealised without the plan saying so.
- **After the build** the one difference the contract's note states is closed. Older differences between the contract's text and the code remain (section 3.2). None comes from v3 or from this plan.
- **AC-5** is not fully met by the build. The plan says so and raises it (section 6).
- **Recommendations:** R-1 to R-6 (section 8). None blocks.

## How this was checked

- CNTR-007 was read in full. The plan was read; the long code listings and tool blocks of its section 7 were read in part.
- The adapter, the port, the worker's backup path, `WorkerRetry.kt`, the library's append loop, reply parser and connection reads were read at `40b1b8ed`.
- The plan's own tool was run with `fix` in a scratch clone outside the repository, with the two new test files taken from the plan's text. Every start, end and new-file blob matched. The numstat pairs are `3 2`, `11 11`, `14 1`, `6 0`. `@Test` counts 1073 there, 15 of them in `RefusedAppendTest`.
- No Gradle, build, test, device or network. That the tests pass or fail as the plan says is **not** verified here.

## 1. Rule 6, sentence by sentence

"Fix" is edit E-1 (section 3 of the plan), which lands at `ImapFolder.java:1196-1201`, after the read loop and before the `APPENDUID` code. Test names are shortened.

| # | The contract's sentence | Plan's place | Shown by | Result |
|---|--------------------------|--------------|----------|--------|
| 1 | "`appendMessages` returns only after the server has stored **every** message of the call." | E-1 is inside the loop over the messages; section 1 cases (a) to (e) | the refusal tests; `severalMessagesInOneCall` | Realised, test |
| 2 | "'Stored' rests on the server's final, tagged reply to each message's `APPEND`: only `OK` counts." | E-1: anything but `OK` throws `NegativeImapResponseException` | `noAfterTheText`, `badAfterTheText`, `noInsteadOfTheGoAhead`, `untaggedLines` | Realised, test. The tag limit is row 12 |
| 3 | Return value: "The highest message date among the messages of the call (`ConversionResult.getMaxDate()`)" | adapter unchanged, returns `result.getMaxDate()` | `okWith...` (one message); `K9MailTransportTest.appendMessages_success_returnsConfirmedMaxDate` | Realised, existing test and guard |
| 4 | "in the unit of the phone's own record (SMS and call log: milliseconds; MMS: seconds). Never a wall-clock time." | E-3, E-4 | SMS date in the new tests; the MMS unit and the "never" **by reading** | Realised; partly read only |
| 5 | "A call without a message uploads nothing and returns -1; the caller makes none" | unchanged; `BackupWorker.kt` empty-result branch | `appendMessages_emptyResult_returnsDefaultMaxDate` (mocked folder); "the caller makes none" **by reading** | Realised |
| 6 | Throw: "a tagged `NO` or `BAD`" | E-1 | `noAfterTheText`, `badAfterTheText` | Realised, test |
| 7 | "also one that comes instead of the continuation request" | section 1 case (e); the loop ends at once and reaches E-1 | `noInsteadOfTheGoAhead` covers `NO`. **`BAD` instead of the continuation has no test**; same statement, by reading | Realised (R-1) |
| 8 | "if the connection fails, or if the reply cannot be read, the operation MUST throw and returns no date." | cases (f), (h); unchanged code | `connectionClosedBeforeTheReply`, `malformedReply`; a failure while the text is **sent** by reading | Realised, guards |
| 9 | "A refused `APPEND` is a `MailException`, whatever its text says, and so is an I/O error." | section 2 point 1; the adapter's last catch block | `refusalThatNamesALogin`; `assertRefusal` in each refusal test; `connectionClosed` | Realised, test |
| 10 | "A login refused as the connection is opened is translated as in the translation table (`RequiresLoginException`; XOAUTH2: `XOAuth2FailedException`)" | unchanged | `K9MailTransportTest` `appendMessages_authFailedException_...`, `..._xOAuth2Exception_...` (mocked folder). That the library raises these when it opens is **read**; the scripted server accepts every login | Realised |
| 11 | "a login the server breaks off before it has asked for the credentials (`AUTHENTICATE PLAIN` or CRAM-MD5) is a plain `MailException`." | section 2 point 1, "read" | **No test. By reading** (`ImapConnection.readContinuationResponse` throws a plain `MessagingException`) | Realised, read |
| 12 | Limit: "the tag is not compared. The first tagged reply after an `APPEND` is taken for its answer, so an `OK` under any tag counts as stored." | E-1 reads the status word only; section 1 case (g); SC-3 | `refusalUnderAnotherTag` covers the `NO` half. **The `OK` half has no test** (the plan says so: probe and reading) | True of the planned code |
| 12a | "this cannot arise with a server that keeps to the protocol: an I/O error closes the connection" | section 1 | **Reading only.** Also read here: the worker makes a new transport for each run and each token-refresh pass, and a run's first throw ends its uploads | True by reading |
| 13 | Limit: "A call can throw although the server has stored some or all of its messages: ... A later backup can then upload them again." | sections 1 (b), 2, AC-4 | `searchRefusedAfterTheOk` (guard, stored twice); `severalMessagesInOneCall` (later message refused); the lost connection **by reading** | True; three causes, two with a test |
| 14 | "Not promised here: what the owner is shown about the server's reason." | section 2: "Error", not the server's reason | read | Consistent |
| 15 | Gap: a malformed reply "can surface as an unchecked exception ... No date is returned and nothing is recorded or counted, but the backup ends as failed at once" | section 2 point 4 | `malformedReply` | True, guard. See section 2 below |
| 16 | Gap: "Each backup tries it again ... and until the cause is removed it holds back what comes after it" | section 2, AC-5 table | `secondOfThreeSmsRefused` (third SMS held back). **No test refuses the same message in two backups**; MMS and call log held back **by reading** | True, partly read |
| 17 | Gap: "An MMS or call-log entry whose call throws is **not** tried again if an entry of its type with the same date was stored just before it" | SC-2; not changed | **No test, no guard. By reading** (`BackupQueryBuilder`, `date > ?`) | True of the planned code |
| 18 | "SMS are safe through the look-back record, unless two are the same in date, address and text." | SC-2 | **By reading**; the look-back has its own tests, none for this case here | Unchanged |
| 19 | Caller: "Only after a normal return may the caller ... advance the watermark (from the returned date and no other), enter them into the look-back record or count them as backed up." | section 2 point 2; worker unchanged | the four worker tests; injection M-5 for the order. **"and no other" is by reading**: the three `ac3b`/`ac3c` cases of `BackupWorkerWatermarkTest` return the same date as the result holds | Realised; "no other" read only |
| 20 | "After a throw, of whatever type, it MUST NOT." | as above | `MailException`: `refusedSms`, `secondOfThree`, `searchRefused`, `ac3a_appendMessagesFails`, `ac9_...`. Unchecked: `malformedReply`. `RequiresLoginException` from `appendMessages`: **by reading** (`ac3a_loginFails` throws at `openFolder`) | Realised |
| 21 | "Messages of earlier calls that returned stay stored, and the watermark and the look-back record written for them stand; the count of a run that throws is not carried into the next attempt." | section 2 point 3 | `secondOfThreeSmsRefused` ("1 recorded", then "success, 2 backed up"); `ac3c_partialSuccess` | Realised, test |

### Binding sentences, or parts, without a test

The MMS unit and "never a wall-clock time" (4); "the caller makes none" (5); `BAD` instead of the continuation (7); a failure while the text is sent (8); the library raising a refused login (10); the login broken off early (11); the foreign-`OK` half and "cannot arise" (12, 12a); the lost connection after the server stored (13); "again in each backup" and MMS/call log held back (16); the same date (17, 18); "from the returned date and no other" (19); `RequiresLoginException` from the upload leaving no trace (20).

None is changed by the plan except that row 7 newly works. Each is true of the planned code by reading.

### Tests that assert something the contract does not say

None asserts something the contract denies. These pin more than it promises:

| Test | Extra assertion |
|------|-----------------|
| `severalMessagesInOneCall` | nothing after the refused message is sent |
| `noInsteadOfTheGoAhead` | the text is not sent |
| `afterARefusal` | the next upload goes over the same connection |
| `okWithAppendUid` / `okWithoutAppendUid` | whether `UID SEARCH` is sent, and its exact text |
| `assertRefusal` (all refusal tests) | the cause's class name and the server's words in it. The contract promises a preserved cause, not its class |
| `connectionClosed` | the cause's text "IO Error" |
| `refusedSms` | the worker's log line and the server's words in it |
| `refusedSms`, `searchRefused`, `secondOfThree` | "retry" (from CNTR-004, not this contract) |
| `malformedReply` | the known gap itself ("failure"); closing the gap changes the test, as the plan says |

A later mail library would have to touch the library-specific ones. The plan's R6 and hand-over name only `assertRefusal`'s class.

## 2. The two places the planner calls "narrower than the code"

| Point | Within the contract's words? |
|-------|------------------------------|
| An I/O error while the folder prefix is fetched is `TemporaryImapException` | **Yes.** It extends `MailException`, so "and so is an I/O error" holds, and the translation table's first row asks for it. No note |
| A message count above 2,147,483,647 fails like a malformed number (`Integer.parseInt`, `ImapList.java:48`) | **Not quite.** IMAP numbers are unsigned 32-bit (general knowledge), so a count up to 4,294,967,295 is valid IMAP, while the gap speaks of "a reply that is not valid IMAP" and Error Handling of "a malformed reply". No date is returned and nothing is recorded, so no MUST NOT is broken. A folder of that size is not realistic. No note is needed for the close-out; a later text revision can add "or a number the library cannot hold" (R-5) |

## 3. The rest of the contract

### 3.1 Signature, javadoc, table, example, rules

| Item | Finding |
|------|---------|
| `long appendMessages(...) throws MailException, RequiresLoginException` | The port has exactly this; E-4 does not touch it |
| Javadoc E-4 (port) | Units as in Rule 6; "epoch ms" and "never a loss" are gone; "can throw although the server has stored a message" agrees with the second limit; it points to Rule 6. It names the caller's duty for the watermark only; the look-back record and count stand in Rule 6. "`MailException` on any IMAP failure" does not name the unchecked case; the pointer to the known gaps covers it. No contradiction |
| Javadoc E-3 (adapter) | No contradiction |
| Translation table, against `K9MailTransport.java:197-218` | Rows 1 to 3 match the three catch blocks. Row 4: `NegativeImapResponseException extends MessagingException`, so a refused `APPEND` is a `MailException`, **true after E-1**. Row 5: the upload method catches no unchecked k-9 throwable; none was found on this path; unchanged |
| Error Handling | True after the plan: no k-9 exception reaches a consumer; the refusal's cause is preserved; `RequiresLoginException` has none; `closeFolders()` does not throw and runs in `finally` |
| Backup example | Matches the worker in order: check, open, append, then watermark, record and count from the returned date; `finally` closes. It shows `MailException` leading to `ERROR` where the worker first retries (CNTR-004), and it names the deleted `BackupTask`. Both older than this plan |
| Rule 1 (ACL) | The plan adds no import or signature under `service/`; `grep com.fsck.k9` there gives 0. The new test lives in `mail.transport` |
| Rules 2 to 5 | Untouched. See 3.2 for Rule 2 |
| Vendored module's local changes | No rule of CNTR-007 governs them. The boundary drawing says "k-9 ImapStore API (UNCHANGED, not rewritten)": the API is unchanged, one behaviour changes. IC-1 is met by E-1 (six lines) and E-2 (`NOTICE` entry and list) |

### 3.2 Older differences that remain after the build

The note says "The code differs in one point", meaning from what v3 changed. These are older, and do not keep the note alive:

- **Rule 2:** "The string `"Unable to get IMAP prefix"` must not appear in `app/src/main` (AC-3)." `git grep` finds 8 lines there, the adapter's catch blocks among them, and the contract's own example compares the same string. CR-021 does not list this one.
- **Rule 1, last sentence:** "k-9 transport imports are confined to `mail.transport.K9MailTransport`." Other files under `mail/` import k-9 types too.
- Already listed by CR-021 as found and not corrected: `importMessageBody` is not in the operation list; the deleted consumers' names; `err_communication_error` where the code uses `status_unknown_error`; four operation clauses name only `MailException`.

## 4. The note of open code and the close-out

**The note's one point** ("when the server refuses a message ... `appendMessages` returns normally") is exactly what E-1 closes. In Rule 6 nothing else stays untrue: what the code still does not do stands there as limits and gaps (the oversized count aside, section 2). Z-1 can then remove the note.

| Condition of CR-021 | Can it be checked from what the end step saves? |
|---------------------|--------------------------------------------------|
| AC-1 to AC-4 pass; the `git grep` prints one line between the loop's end and the `APPENDUID` comment | **Yes.** E-1 holds the searched words exactly; in the scratch clone the command prints one line, `ImapFolder.java:1197`. `I4-final.txt` saves it with 4 lines before and 14 after the `BUG-051` comment, which spans both landmarks, and names each case of the new class; `I4-gate.txt` has the totals that cover the existing worker tests. The `<end>` form of the command is left to the orchestrator, as the plan says |
| SC-1 still open, or option (i) or (iii) | **Partly.** The build is (i): the worker's blob is unchanged and no pass-over code exists. The owner's answer is not something a build step saves; it must be taken from the decision record at the close (R-4) |
| The contract is the one CR-021 left | **By CR-021's script**, not by the end step. Today the blob is `be5fc5dc...`, as the plan states |

"The product owner has not decided otherwise" stays in the known gap after Z-1. If the owner answers (i) or (iii) before the close, the sentence is dated but not false.

## 5. Other approved artifacts

| Artifact | Text | Result |
|----------|------|--------|
| REQ-020 AC-9 | "When a backup is interrupted, or the append fails, before the server confirms the append, neither the watermark nor the bookkeeping has changed for that batch, and the next backup appends the batch." | **Met for a refused SMS** (`refusedSms`, `secondOfThree`): not entered into the look-back record, the watermark does not pass it, the next backup appends it. A lasting refusal is tried again each time |
| REQ-020 AC-11 | "No sequence of interruptions leaves a message treated as backed up when the server has not confirmed it." | **Met in its purpose** for refusals (a refusal is not an interruption, as CR-021 says). The one remaining path is the accepted tag limit |
| REQ-020 AC-10 | the duplicate is "limited to the messages of the one append call that was in flight" | Unchanged. The refused-search repeat is not an interruption and is older; Rule 6 accepts it |
| DES-009, port table | "returns the confirmed highest message date (`long`); throws `MailException`, also when the server refuses a message, or `RequiresLoginException`" | Met |
| DES-009, exception mapping | generic `MessagingException` to `MailException`; the adapter translates before anything reaches `service.*` | Respected; the adapter's code is unchanged |
| CNTR-004 | "A failed `doWork()` returns `Result.retry()` ... a run whose retry would be delayed by more than 300s returns `Result.failure()` instead (INV-3)." | **Agrees.** `retryOrGiveUp` retries attempts 0 to 3 (30, 60, 120, 240 s, 450 s in all) and fails at attempt 4, whose delay would be 480 s (U-081). Stops by the system also count as attempts, so there can be fewer uploads. For periodic work the next period follows |
| CNTR-004 Rule 9 | one backup at a time | Untouched; the throw ends the run and frees the turn |
| CNTR-006 | "Errors are state, not exceptions across the boundary ... a `State` with `state == ERROR` and a non-null `exception`" | **Consistent.** A failed manual run is mapped to `ERROR` with a `MailException`; the screen shows "Error" |
| Search of `design/` and `requirements/` | upload, append, refusal, failure, watermark | Nothing found that the plan contradicts. DES-005 and CNTR-004 say that nothing confirmed is lost, which the fix makes truer |

**Plan's sections 13 and 10.**

- Section 13's map covers each bullet of Rule 6 and is true where checked. Its "Kind" column does not mention `BAD` instead of the continuation, `RequiresLoginException` thrown by the upload, or that no test repeats a lasting refusal (R-1).
- Section 13, "The translation table, Error Handling and the example fit the code after the fix": right for this change; the example's simplification is older.
- Section 10 is true against CR-021. It leaves out two small things CR-021 also did to the contract (REQ-020 in `related_requirements`; the sentence that `RequiresLoginException` carries no cause) and CR-021's list of untrue text left for a later record (R-3). Its Z-1 and Z-2 rows match the record.

## 6. AC-5

**The criterion:** what the owner sees is stated, "and a refusal that will never succeed by retrying (a message too large) does not make every later backup fail for good without the owner being told: the planner proposes, and a scope concern goes to the product owner if a choice is needed."

- **Plan:** option (i), fail and lose nothing (same-date gap aside); SC-1 goes to the owner at the close (ruling 191).
- **Contract:** states the same result as a known gap and that the owner "has not decided otherwise". Consistent with the plan.
- **Against the criterion:** the first part is met. The second is **not met by the build as built**: every later backup does fail while the cause lasts; an automatic one tells the owner nothing, and a manual one says "Error" without the reason. What is met is the procedure: a proposal and a scope concern.

**What the QA record should say:** "AC-5: the states, texts and results are stated and confirmed (running texts by reading). The clause on a refusal that never ends is **open**: option (i) is built under ruling 191, it does not by itself tell the owner of an automatic backup, and SC-1 waits for the product owner." It should not be ticked as met without that sentence; after the owner's answer the record names it.

## 7. Observations

- **O-1:** The work item says the vendored module's tests have a scripted server; the module has no tests. The plan says so and brings its own.
- **O-2:** With option (ii) or (iv) chosen, Rule 6 ("after a throw ... MUST NOT") would have to change before any pass-over is built. The plan and CR-021 both say so.
- **O-3:** The same-date record that CR-021 asks to be raised at the close stands in the plan as SC-2.

## 8. Recommendations (none blocks)

| # | Recommendation | Place in the plan |
|---|----------------|-------------------|
| R-1 | In the implementation log, add to the "only read" list the items of "Binding sentences without a test", above all `BAD` instead of the continuation, the login broken off early, "no other date", and `RequiresLoginException` from the upload. No new test is needed for this gate | section 7, "The implementation log"; section 13 table |
| R-2 | Record AC-5 as section 6 words it, not as met | section 13, row AC-5; the implementation log line on AC-5 |
| R-3 | Complete section 10 with the two further contract edits and a pointer to CR-021's list of untrue text | section 10 |
| R-4 | At the close, write down the owner's answer to SC-1, or that it is open, before Z-1 and Z-2 are applied | section 10, table of conditions, row 3 |
| R-5 | A later text revision of CNTR-007 (not this work item): Rule 2's wording, Rule 1's last sentence, "or a number the library cannot hold" in the malformed-reply gap | section 11, hand-overs |
| R-6 | Say in the hand-over that several tests pin library behaviour beyond Rule 6 (commands sent, connection reuse, cause texts), not only `assertRefusal`'s class | section 11, R6 and "U-073 and the move" |
