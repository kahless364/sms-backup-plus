---
artifact_type: review-code
story_id: "U-088"
verdict: "PASS"
agent: "Code Reviewer"
timestamp: "2026-12-26T12:40:09Z"
blockers: 0
warnings: 4
---

# Code Review: U-088

## Verdict: PASS

No blocker. The loop as built does what CNTR-MODERNIZATION-004 v8 (Error Handling, "A message the mail server refuses"; Rule 9 with BUG-057's part), CNTR-MODERNIZATION-007 v5 (the subtype, Rule 6, "The server's reason") and CNTR-MODERNIZATION-006 ("The error state of a refused backup") say. I found no path on which a message is lost, uploaded twice by this change, or counted without a normal return of the upload; none on which a watermark or the look-back record moves for a refused kind; none on which a pass with a refused kind ends in success; none on which a transport is used outside `closingTransport`; and none on which a cancelled run ends with a `Result` that the contract does not allow. Four warnings are for the close, the next edit of the worker and a test-debt record; the notes are below them.

**Basis.** Working tree on `73bce2b8`, uncommitted. I read every changed and new file under `app` and `k9mail-vendored` as it stands (17 changed, 7 new), the files they call and are called by where a finding rests on them, the story, the implementation log (its head, the end gate, the table of runs, the three lists, the Runtime Claims, the inventory, the contract table, "Not Run, Not Checked"), the plan's Amendment A2 with its section on M-14 and on the runs not yet run, its section 2, the traces of section 3.1 and "Coverage", and the changed sentences of the three contracts. I traced by hand. **I ran no build, no test and no probe.** Computed myself: the 24 blobs of the working tree, each equal to the tool's blob for the state `final` (the `ok` lines of `evidence/M-14.txt`), so the tree I read is the tree of the end gate; the blobs of the three contracts (equal to `evidence/I0-start.txt`), of the plan (`f52a9a5e…`) and of the tool (`4b7d489b…`); the `@Test` count (1116 at HEAD, 1164 in the tree: 10, 12, 20, 5 and 1 in the five new files, none added or removed in an existing file); the `RESULT` line of each of the 45 injection files. I also parsed the coverage report that run 51 left in the build folder (`app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml`; its package line is that of `evidence/I6-gate-missed.txt`: 1603 covered, 158 missed).

Short names below: "worker" is `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt`; "adapter" is `app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java`; "filter" is `MessageRefusedException.textToShow` in `app/src/main/java/com/zegoggles/smssync/mail/transport/MessageRefusedException.java`; "marks" is `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java`; "folder class" is `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java`; "server" is `app/src/test/java/com/zegoggles/smssync/mail/transport/ScriptedImapServer.kt`; "log" is `sdlc/artifacts/build/sprints/sprint-025/U-088/implementation-log.md`; "evidence" is the folder `evidence` beside it. The tests' short names (K1, W13, X5, S4, C1) are the log's.

| Aspect | Status |
|--------|--------|
| Contract compliance | Conforms. I found no changed sentence of the three contracts that the code breaks. Two wordings are true only in one reading (W-1, W-2) |
| Test coverage | 48 new tests; 31 failed first for the reasons their names give (`evidence/I1-red.txt`), C1 likewise (`evidence/I3-b57red.txt`), and each of the 16 guards was seen failing under an injection. Every wait is bounded. No new helper class is counted by the coverage gate |
| Code quality | Good. The loop gained one `try` and two early `continue`s; the decisions sit in four small functions; one record class holds what the attempt knows. Three members of that record are read by tests only, by IC-5 |

## Findings

### Blockers

None.

### Warnings

- **W-1. One sentence of the loop's KDoc that IC-6 names is untrue when read alone.** `BackupWorker.kt:361-364`: "If [openFolder] or [appendMessages] throws (folder error, login error, append error, cancellation), the exception propagates out of the loop before [setMaxSyncedDateAfterAppend] can be called". Since this change a refusal, which is an append error, leaves the seam and is caught inside the loop (`:438`). The next paragraph begins "U-088: one failure does not leave the loop" (`:368`) and says what a refusal does, so the block as a whole says it, and the part of the old sentence that carries Rule 6 (no watermark for the failed batch) holds for a refusal too. **Why no blocker:** IC-6 asks that the named comments say what a refusal does now, and this one does, one paragraph down; I read the pair as a rule and its stated exception. If IC-6 is held to each sentence alone, this is the sentence that fails, and it is the only one I found. **Evidence:** read. **What I would do:** at the next edit of the worker (story U-089 edits it), reword inside the line, for example "the exception leaves the seam before [setMaxSyncedDateAfterAppend] can be called (and, but for a refusal by the server, the loop: U-088 below)". Not now: the 51 runs are tied to the file's blob. — Classification: defer-justified — the sentence names no symbol that is gone; judging and rewording it is a comparison of meaning, and an edit now would part the file from the blob the build's evidence names.

- **W-2. "Its folder is not used again" is true of the folder object, not of the mailbox on the server.** `BackupWorker.kt:414` ("Its folder is neither opened nor uploaded to again in this pass") and CNTR-MODERNIZATION-004, "What the run does" ("the folder of the refused kind is not used again in that pass"). The adapter keeps one folder object, with a connection of its own, for each kind (`K9MailTransport.java:434`, `:448-458`), and the worker does not call `openFolder` or `appendMessages` for a refused kind again (`BackupWorker.kt:415`): in that reading both sentences are exact. But SMS and MMS have the same label by default (`mail/DataType.java:16-17`), so after a refused SMS the pass selects and uploads to the same mailbox for the MMS, over the MMS's own object. That is what AC-1 (a) and (d) ask, and K1 shows it. Nothing is wrong in the code. Two things follow. (a) The reason AC-3 gives ("so the unusable folder … stays out of reach") rests on one object for each kind, which is a property of this adapter and is written down nowhere as a rule of the port; a mail library that hands out one folder for each name would void it without a failing line of the worker. (b) `closeFolders()` in the `finally` (`:481`) does close the refused kind's folder at the pass's end; by reading it sends nothing (`ImapFolder.java:213-231`). **Evidence:** read. **What I would do:** in CR-025's close-out say "the folder object of the refused kind and its connection"; add one line to hand-over 3 (story U-073): "one folder object and connection for each kind is what keeps a refused kind's connection out of the rest of the pass". — Classification: defer-justified — a wording for the contract's close-out and a hand-over line; no symbol of the comment is gone.

- **W-3. The scripted server ends a connection's thread with an unchecked exception at any line without a blank, and answers `OK` to any line with one.** `ScriptedImapServer.kt:101` (`val (tag, command) = readLine().split(" ", limit = 2)`), `:120`, and `serve` at `:83-92`, which catches I/O errors only. This is what made M-14's first expected set wrong (section 5 below). It does not touch the product. By reading, no test on the complete change sends such a line: without a fault the library writes a text only after a go-ahead, and the server reads that text by its length; nobody looked at the error streams of the passing runs. But any later fault that makes the library write something the server does not expect meets the same end, and the client's next write then races the server's close. **Evidence:** read, and `evidence/M-14.txt`, `evidence/M-14-a2.txt`. **What I would do** (a test-debt record, low; not tried, I ran nothing): let `run()` record a line without a blank as such and read on, without an answer, instead of ending the thread, and let `serve` catch and record what is left. By my reading the library's writes then cannot fail, each refusal stays a refusal, the `NOOP` at the head of the next upload passes over the stale tagged answers (`ImapResponseParser.java:94-110`), and M-14 would have one required failure and 61 required passes. AC-8's assertion reads `commands` and keeps working. — Classification: defer-justified — a change of a test fixture whose effect on 62 tests under a fault can only be shown by running them.

- **W-4. AC-9 and Verification step 5 name a file `mutation-log.md`; the build wrote none.** The story: "recorded in `mutation-log.md`", "Read `mutation-log.md`". The record exists under other names: the log's table "The Gradle Runs" (runs 6 to 50), its "Three Lists", and 45 files `evidence/M-1.txt` to `M-36.txt`, `M-14-a2.txt`, `MB-1.txt` and the seven `R-….txt`, each with `APPLIED`, `RESTORED`, `restore-exit=0`, the failing tests' first lines and a `RESULT` line. The substance of AC-9 is met: each fault alone, each restored and checked by blobs, each set matching (M-14 by the amended set), every new test seen failing under at least one, and no fault in the tree now (the 24 blobs). The stories of this sprint up to U-086 have `evidence/mutation-log.md`; BUG-051 and BUG-049 do not, and their records did not name one. **Evidence:** the story's text, the folders' listings. **What I would do:** one sentence in the story's closing note and in the QA record saying where the record of AC-9 is. — Classification: defer-justified — a name in the story's text against the names of the build's files; nothing in a source file.

### Observations (the brief's "Notes")

- **O-1. The two lines of package `service` that are covered beyond the prediction: the evidence cannot name them.** Section 6 below has the reckoning and what would settle it. — Classification: defer-justified — fewer missed lines is no stop by the plan's row D9, and naming them needs a report of the start state, which is gone.

- **O-2. Four edges of the attempt's record (IC-5), for the hand-over to story U-089.** `BackupWorker.kt:840-887`, `:123-124`, `:205`. (a) `passEnded` (`:470`) runs before the last check for a cancellation (`:519`): in a run that then ends as a cancellation the record says `failedOtherwise = false`, and the marks of the kinds gone through are already removed. The KDoc says that a cancelled attempt "is not described here", and the removed marks are of kinds that were gone through, so nothing is untrue; a reader of the record must ask first whether a result was returned. (b) An attempt that fails before `attempt.begin` (`:205`), for example a `MANUAL` run whose `setProgress` at `:201` throws, returns a failure while the record says `didBackup = false` and `failedOtherwise = false`. (c) The KDoc of `attempt` says "Read it when doWork has returned a result (story U-089 does)"; no production code reads it today (the log says so), and the member is marked `VisibleForTesting(otherwise = PRIVATE)`. (d) After a failed token refresh the record still holds the first pass's refused kinds, with `failedOtherwise = true`; "refused in the last pass" covers it. — Classification: defer-justified — lines for a hand-over and a forward reference to a story that is not built; none is a reference to a symbol that is gone.

- **O-3. The comment on the marks says "from the moment the mail server refuses one of its messages".** `DataTypePreferences.java:317`. A refusal that arrives in a cancelled run writes no mark (`BackupWorker.kt:439`; W14). The contract says it exactly ("at every refusal that the worker notes"). — Classification: defer-justified — a narrowing of a sentence that is true in the main, to be judged against the worker's behaviour and not against a symbol.

- **O-4. Passing over the rows of a refused kind still fetches them.** `BackupWorker.kt:411-415` with `BackupCursors.java:85-86`: each remaining row is a `moveToNext()`. Nothing is converted, but a cursor over a provider fills its windows as it is moved, so a first backup of a large SMS store with an early refusal reads every remaining SMS row from the provider in every attempt, up to five times in eight minutes for a quiet backup with a new refusal. Each step stands behind `ensureActive()`, and the contract fixes the form ("passes over the rows … each behind the loop's check"). **Evidence:** read; the cost was measured by nobody. — Classification: defer-justified — whether the cost matters needs a measurement on a phone, and another form needs a contract sentence.

- **O-5. BUG-057's part adds one call of the port for each message.** `BackupWorker.kt:435`, then the seam's own at `:585`. The port's javadoc allows it ("Opens (or returns a cached) backup folder", `MailTransport.java:53`), and the adapter's second call returns the cached object and sends nothing (`K9MailTransport.java:448-458`; read, and in the log's list 3 as "read by three gates"). "The same transport calls" of the story's "Existing Behavior to Preserve" is therefore true on the wire and no longer at the port; the four edited test places say so, by ruling 221. A double that counts or gates `openFolder` sees two for each message. — Classification: defer-justified — stated for the record; that the second call sends nothing on a real connection is shown by no run.

- **O-6. Three small things in the filter.** `MessageRefusedException.java:70-96`. (a) A cut can leave a blank before the ellipsis (the text X5 expects ends in an ellipsis, a blank and an ellipsis). (b) The user name is searched in the text after its blanks were folded, so a name with two blanks in a row, or with a control character, is not found; the two stated limits of ruling 223 (4) do not name this third one. Whether that matters is the security review's ground. (c) The pattern is compiled at each refusal, which costs nothing that counts. — Classification: defer-justified — cosmetic or for the other review; none is settled by the diff alone.

- **O-7. Test comments and fixtures.** (a) `RefusedKindsTest.kt:135`: "the message's text is then never sent" is asserted in `RefusedAppendTest.afterARefusal_theNextUploadUsesTheSameConnection`, not in K6, which could not see it (`receivedAs` records only a text that follows a go-ahead). (b) `RefusedBackupResultTest.kt:474`: "The first transport, when it is a refusing one"; the code takes the first refusing transport among all (in W20 that is the second transport), or a new unused one. (c) `RefusingTestTransport`, `RefusedTestAttempt` and `withAnEasyTokenRefresh` live in the file of one test class and are used by two others; that keeps "Test" in their class names, so the gate does not count them (checked in the report: no class of the five new files is in it; `ScriptedImapServer.kt` is, with 88 lines and none missed, as the log names it). `HungConnectionTest` has its own copy of the token-refresh helper. (d) `RefusedBackupScreenTest.kt:216` makes a single-thread executor for each view model and never shuts it down, as its model `FinishedRunScreenTest` does; S4 makes five. — Classification: defer-justified — wordings and tidiness of test code; (a) and (b) are not references to symbols that are gone.

- **O-8. `R-49-14` matched in its one run, on a race.** `evidence/R-49-14.txt`: the one required test failed after 0.162 s with the planned text. The fault is caught only while the close comes before the server's reply 500 ms later. The direction of the risk is safe: on a stalled machine the run would not match and the build would stop; it cannot hide a fault of the product. On the complete change the same test needs the reply inside the grace of 2 s and has about 1.5 s of room. — Classification: defer-justified — a matter of machine timing, already named in the plan and the log.

- **O-9. `retryCursors` is still closed by nobody, and this change does not make it worse.** `BackupWorker.kt:637-640`. One cursor set for each second pass, as before (BUG-035, item 2). The change reads it once more (`queried()`, `:647`) and, after a refusal in a second pass, walks it to its end where the old code left at the refused row. No further cursor is opened, and a second pass is no more frequent. — Classification: defer-justified — a leak of earlier code whose cure is outside this item.

## What I Checked, by the Brief's Seven Points

### 1. The loop

**Every way out of a pass** (`BackupWorker.kt:383-483`, with `fetchAndBackupItems` `:291-348` and `handleAuthError` `:611-666`):

| What happens | Where it goes | What is recorded | Result |
|--------------|---------------|------------------|--------|
| No refusal, the loop ends | `passEnded` (`:470`), success (`:474`) | as before; the marks of the queried kinds go | success with the counts |
| Nothing to back up | `:324-327`; in a second pass `:647-648` | first-run marker as before; the marks of the queried kinds go | success, 0 of 0 |
| A refusal, the job active | the catch at `:438`; `holdBack` (`:492`): the attempt's note, the mark, one warning; `continue`. Each later row of the kind: `ensureActive()` (`:409`), `next()`, `continue` (`:415`) | nothing for the refused message or for a row behind it: no conversion, no upload, no watermark, no record entry, no calendar entry, no count | at the loop's end `endRefused` (`:471`, `:518`) |
| A refusal, the job cancelled | `rethrowIfCancelled` at `:439` throws the job's cancellation | no note, no mark | none: a cancellation |
| Any other exception of `openFolder` or of the upload | not caught at `:438`; `finally` closes the folders (`:481`); the catches of `fetchAndBackupItems` as before | the mark of an earlier refusal stays | as before: retry or the cap, `auth_failed`, the second pass, `missing_permission`, or the general failure in `doWork`; in a cancelled run a cancellation (`:339`) |
| A cancel seen at `:409`, at `:436` or in `endRefused` (`:519`) | the cancellation passes the catch at `:438` (another type), the `finally`, `closingTransport`, and `doWork`'s catch rethrows it (`:170`) | what was confirmed before | none |
| The loop ends with a refusal noted | `endRefused`: the check, then `MANUAL` → failure with the data; else new → `retryOrGiveUp(…, data)`; else failure with the data | marks as written | AC-4 (a), (b), (b2), (c) |

- **Lost, twice, or counted without confirmation.** The seam is unchanged (`:572-603`): the write of watermark and record is still the first statement after a normal return of `appendMessages` (`:586`, `:594`), and `backedUpItems` grows only behind it (`:449`). After a refusal nothing of the kind is written, so every held-back row is still above its kind's watermark, or, for a late SMS, inside the look-back and not in the record: the next fetch returns it. Rows are taken oldest first within a kind, so a stored row never lies behind a held-back one. The run does not upload a stored message of another kind again (their watermarks moved; K7). The ways to a second copy that Rule 6 already accepts are as before.
- **A success with a kind held back.** `:471` returns `endRefused` whenever the pass noted a refusal, and `endRefused` has no success. The one case the contract names is the second pass after a renewed login: `beginPass()` (`:631`) clears the notes, and that pass decides alone. I found no other.
- **The count.** `holdBack` returns `count - position` of the kind's cursor (`:496`): the refused row and those behind it. The published counts follow (K1 and K2: `1 of 5 SMS, 2 of 3 MMS, 3 of 3 CALLLOG`; seen failing under M-36). After a refusal no progress is published until the next row of another kind.
- **`closingTransport`.** The first transport's whole work is inside it (`:229`), the second pass's loop too (`:643`). The new call at `:435` is inside both. In the branch "nothing to back up" of a second pass the new transport is made and never used or closed, as before.
- **The folder of a refused kind, and calls after another error.** No `openFolder` or `appendMessages` for a refused kind after `:415`. After any other error the only calls on the transport are `closeFolders()` in the `finally` and the close, as before. See W-2 for what "folder" means here.
- **Could the new catch take something else?** `MessageRefusedException` is constructed at one place in production (`K9MailTransport.java:218`), from the library's `RefusedAppend`, which is thrown at one place (`ImapFolder.java:1199`). The `SELECT` or `NOOP` at the head of the library's upload and the search for the new id after an `OK` throw the plain base class (`ImapResponseParser.java:119-123`), which the adapter turns into a plain `MailException` (`:220-225`). X8, K8b and K8d show it; M-5 was caught.

### 2. The marks, the retry rule, the data, the adapter, the screen, BUG-057's part

- **The marks** (`DataTypePreferences.java:316-358`, `:391`). Three keys, `backup_refused_` and the kind's name; written with `commit()` under the record's lock on the worker's thread; removed for the kinds a pass has gone through, and only if one is there (no write in an ordinary run); removed by `clearLastSyncData()`, which Reset and the account's removal call (`activity/fragments/MainSettings.java:82`, `:94`). Read once, after the wait for a turn (`BackupWorker.kt:205`), and used for the one decision at `:526`. A Skip and a run that ends because auto backup is off pass neither `:205` nor a write. The lock is not needed for a write of one key, and harmless.
- **The retry rule** (`WorkerRetry.kt:29-37`, `BackupWorker.kt:518-533`). The default of the new parameter keeps the four other callers as they were; a restore passes none. `isNew` is "not the first attempt, or a refused kind that was not marked at the start": AC-4 (b) word for word. At the cap the failure carries the refusal's data in place of `backoff_cap_exceeded`, and the cap's own warning is written as before.
- **The data** (`:540-546`, constants `:742-746`). The kinds come from an `EnumMap`, so their order is the enum's, which is the worker's order; the text is that of the first refused kind, and the key is absent when that kind had none, also when a later one had (W17, with the double's map filled in the other order on purpose). Nothing else is put in.
- **The adapter and the library.** One catch before the general one (`K9MailTransport.java:216-219`). `userName()` (`:501-503`) decodes the same URI the store's constructor has decoded (`ImapStore.java:89-112`), which also refuses a missing name, so it cannot throw here; its javadoc is true. `RefusedAppend.freeText` (`NegativeImapResponseException.java:46-60`) gives the one string behind the status word `NO` or `BAD` and an optional list, and null otherwise; I held it against the parser's reading of a status response for the eight rows of AC-5. The exception's message and the alert text are those of before. `NOTICE` says what was done, sentence by sentence.
- **The filter.** The order is that of the contract: fold, trim, replace the name, cut. The cut cannot split a pair: after the fold no single surrogate is left, so a high surrogate at index 198 has its partner at 199, and both go. X10 shows both parities; M-35 was caught.
- **The screen.** `failureOf` (`MainViewModel.kt:280-287`) reads the three named keys and nothing of the general reason. The row's branch stands before the general one (`StatusPreference.java:425-428`); the server's text is an argument of `getString(id, args)` and is set with `setText(String)` on a view without auto-link. A result with the reason and no kind would show empty brackets; ruling 224 (7) leaves that unbuilt, and the worker writes no such data. Every other reader of the state gets "Error" (`RefusedBackupException.java:29-31`).
- **BUG-057's part** (`BackupWorker.kt:431-437`). The folder is opened, the job is asked, then the seam runs unchanged. C1 holds the double in its first `openFolder`, cancels, lets go, and finds no upload; without the two lines it found one (`evidence/I3-b57red.txt`, `evidence/MB-1.txt`). The comment's "two logins and a SELECT" is the contract's figure from BUG-049; I did not count the logins.

### 3. IC-6 and the comments

I held every comment and javadoc the change adds, and those it leaves beside changed code, against the code: the worker's KDocs and line comments, `BackupAttempt`, the port's javadoc of `appendMessages`, the adapter's three, the marks' block, `queried()`, `retryOrGiveUp`, the two exception classes, `failureOf`, `refusedDetails`, the three vendored comments and `NOTICE`. "Pass" and "run" stand where the contract has them; "gone through" has "in a pass that ended without another failure" where it is defined (`BackupWorker.kt:834`) and at the marks (`DataTypePreferences.java:318`); the filter's javadoc says "at most" and "no surrogate pair is split", which is what the code does. What I found is W-1, W-2, O-2 (c) and O-3. I found no comment that is plainly untrue.

### 4. The tests

- **Does each assert what its name says?** Yes, with O-7 (a). The guards assert less than the red tests on purpose (K4 does not ask for the end or the marks, because it must pass at the start).
- **Could one pass for a wrong reason?** I looked for it in each class. W17 fills the double's map against the worker's order. W4 runs attempt 1 after attempt 0, so the attempt count is shown to matter. W8 and W19 set a limit so that a kind is not queried. S4 gives three other reasons the refusal's two keys. S5 reads the kinds the double was offered, so a second attempt would show. I found none.
- **Sockets, threads, waits.** X and K use real sockets to the server on the loopback address; a silent connection is closed by the server after 30 s, and every server socket in `@After`. Each attempt of W and K runs on the test's thread under a limit of 60 s; a blocked read would not be ended by that limit alone, but by the server's 30 s and, since BUG-049, by the close after the grace. S waits 30 s at most (seen running out at I1, M-1 and M-15). C1's order is fixed by a gate, not by time.
- **Fixtures.** `RefusingTestTransport` delegates with `by` and passes `close()` on by hand (`RefusedBackupResultTest.kt:449-452`), as BUG-049's review asked. The server's change for `SELECT` sends the same bytes as before when `selectReply` has its default (`ScriptedImapServer.kt:105-109`).
- **Existing tests.** The diff of existing test files holds the six places of the story and ruling 222 (1), the class comment and the constant, and the four of BUG-057's part; no `@Test` line and no `@Ignore` is added or removed. `FinishedRunScreenTest` is not in the diff.

### 5. The injection record

45 files, 44 with `matches` and `judge-exit=0`; `M-14.txt` with `DOES NOT MATCH`. Each has `RESTORED` and `restore-exit=0`. `R-49-14`: O-8.

**M-14.** The fault (read in the tool, line 913): the library writes the message's text also after a tagged reply that is not `OK`.

- **Is the amended set sound?** Yes. The required failure is determined: the test's two refused uploads take any `MailException` (`RefusedAppendTest.kt:106-107`), the server records the header words of the first text before it can close (`ScriptedImapServer.kt:102` stands before the answer), the third upload goes over a new connection because the `NOOP` at its head meets an I/O error that the folder class answers with a new connection (`ImapFolder.java:130-139`, as the plan reads it; I read the parser's part, `ImapResponseParser.java:94-110`), and line 109 then finds words that are no commands. Both runs show exactly that text. The 23 are the tests in which the fault's branch runs at least once; I checked the count against the three classes (15 + 10 + 12 = 37, less the one required and the 13 in which no `APPEND` gets a tagged reply other than `OK`). That a different one failed in each run (X5, with two uploads; X4, with one) fits a race inside one upload, as Amendment A2 says. A may-fail set shows nothing for its 23; each of them was seen failing elsewhere (the log's list 1), so nothing is left unshown by it.
- **Is the product implicated?** No. Without the fault the library writes a text only after a go-ahead, and the server reads that text by its length. The step that turns a refusal into an I/O error is a write that only the fault makes.
- **Does the fixture deserve a follow-up?** Yes, a small one: W-3.

### 6. Coverage

Package `service`, from `evidence/I0-missed.txt` and `evidence/I6-gate-missed.txt`:

| | Lines | Missed | Of them in `BackupWorker.kt`, `WorkerRetry.kt`, `BackupCursors.java` | In all other files of the package |
|---|-------|--------|------|------|
| Start (I0) | 1697 | 162 | 7 + 0 + 2 = 9 | 153 |
| End (I6) | 1761 | 158 | 5 + 0 + 2 = 7 | 151 |

The 64 new lines are all in the three changed files (62, 1 and 1). The two lines the plan predicted are the two that left `BackupWorker.kt`'s list: `calendarSyncer.syncCalendar(result)` and the success of a second pass that finds nothing. **The two further lines are therefore in files of the package that this change does not touch, and the evidence files list missed lines for the changed files only: the evidence cannot name them.** They were there from run 3 on (158 missed at I2, before C1 existed), so they come from the 47 tests of the story, and the same figure in three runs says they do not depend on timing.

What I could add by reading, without naming them: `WorkerCancellation.kt` is not it (2 missed at BUG-049's end and 2 now, lines 58 and 59). In the five fixture files of the package that the gate counts, no function or property is referenced only by the new tests (searched by name at HEAD and in the tree; that search does not see a branch inside a function). What is left are the other production files of the package and the helper classes of the test tree whose names lack "Test"; the report of run 51 gives their missed lines at the end (for example `LateVisibleSmsFixtures.kt` 19, `RestoreWorker.kt` 42, `BackupType.java` 4, `SmsBinaryColumnFixtures.kt` 9), but no report of the start state exists any more to compare with. **What would settle it:** the same listing for the whole package from one gate run on a clean checkout of HEAD. Fewer missed lines is no stop, so I would not spend a run on it alone.

### 7. Anything else

- **Java and Kotlin.** `e.serverText` is nullable on both sides; the `EnumMap` takes a null text and still holds the key, which `in` and `keys` rely on; `queried()` never returns null; `output.getString` is handled with `orEmpty()`; an unknown kind name in the result is dropped.
- **Threads.** The marks are written on the worker's thread with `commit()`, like the watermarks. Reset writes on its caller's thread under the same lock, with three keys more in the same commit. The attempt's record is touched by the run's coroutine only.
- **Dead code.** `didBackup`, `successful` and `failedOtherwise` are read by tests only; IC-5 asks for them for story U-089. `markRefused` returns a boolean nobody reads.
- **Scope.** The changed paths under `app/src/main` and `k9mail-vendored` are those of "Affected Code"; `RestoreWorker.kt`, `BackupItemsFetcher.java`, `BackupQueryBuilder.java`, `BackupTurn.kt`, `State.java`, the `scheduler` folder and every build file are unchanged in the tree.
- **Line ends.** Git warns for six changed files that it will write CRLF at the next checkout; the blobs are the planned ones. Nothing to do.

## Review Checklists

### Patterns Verified
- [x] Follows existing code patterns (`rethrowIfCancelled` at the head of a catch; one commit for each write of the settings; an exception class of the app's own for the state, as `EncryptionDegradedException`)
- [x] Error handling is appropriate
- [x] Tests cover new functionality
- [x] No hardcoded values that should be configurable (the 200 is a named constant fixed by the contract)
- [x] No unnecessary complexity

### Integration Verified
- [x] New code is reachable from production entry points: `doWork` → `backUpAtItsTurn` (`:205`) → `backUp` → `fetchAndBackupItems` → `backupCursors` → the catch (`:438`) → `holdBack` → `markRefused`; the loop's end → `passEnded` → `endRefused` → `retryOrGiveUp`. Below the port: `ImapFolder.java:1199` → `K9MailTransport.java:216` → the filter. To the screen: `MainViewModel.kt:255` → `failureOf` → `StatusPreference.java:425` → `refusedDetails` → the two strings
- [x] Registries/dispatch maps updated: none involved
- [x] Function signatures match at all call sites: `retryOrGiveUp` gained a parameter with a default; five callers, one passes it
- [x] No dead code introduced, with the three members of IC-5 named above
- [x] Integration path documented in the log

### Regression Check
- [x] Capabilities Inventory present (modified code, not a replacement)
- [x] Every RETAINED item verified present: the loop's check, conversion, seam call, calendar entry, record of an empty SMS, progress, success and `finally` (`BackupWorker.kt:408-482`); the seam (`:572-603`); the catches (`:329-344`, `:165-173`, `:650-657`); `retryOrGiveUp` without data (`WorkerRetry.kt:29-37`); the iterator (`BackupCursors.java:78-95`); `clearLastSyncData()` (`DataTypePreferences.java:386-399`); the adapter's other translations (`K9MailTransport.java:212-225`); the general error branch (`StatusPreference.java:429-434`); the `FAILED` mapping for other reasons (`MainViewModel.kt:281-283`)
- [x] The intentionally changed items (a refusal no longer ends the pass; a refused `MANUAL` run fails at once; a refusal in a second pass ends as in a first; the subtype) each cite a criterion and the contract
- [x] Nothing deleted

### Contract Verification
- [x] Consumers identified: of the port's new subtype, the worker's loop alone (by type); of the result's three keys, `MainViewModel` alone; of the state's exception, the status row, and every other reader through `errorResourceId()`
- [x] Names and shapes agree: `failure_reason` = `message_refused`, `refused_kinds`, `refused_text`; `backup_refused_SMS`, `_MMS`, `_CALLLOG`; `getServerText()`; `RefusedBackupException(kinds, serverText)`
- [x] No mismatch found

### Runtime Claims Verified
- [x] Inventory read: six claims, none by escape hatch
- [x] Every claim has an embedded probe with its design and with raw output named in the evidence folder; I opened `evidence/I1-red.txt`, `evidence/M-14.txt`, `evidence/M-14-a2.txt`, `evidence/R-49-14.txt` and the result lines of the rest
- [x] Probe design adequate for the claims as the section scopes them (unencrypted loopback, the test library's WorkManager; a double for claims 2, 3 and 4, each named so). Each probe is falsifiable and was seen failing. Claim 3's limit is stated: under the real WorkManager the publication of the progress would end such a run one step earlier, so the check in `endRefused` is reached only in a narrow window
- [x] No escape-hatch entry
- [x] Completeness: AC-1 and AC-2 (claim 1), AC-3 row 7 and ruling 221 (2) (claims 3 and 4), AC-4 (a) with AC-7 (a) (claim 5), BUG-057's AC-1 (claim 2), BUG-049's behaviour (claim 6). AC-4 (d), "It outlives the process", has no entry; I judge it settled by reading (one `commit()` to the app's settings file, `DataTypePreferences.java:343`); no test of the app ends a process. Read-only; I started no probe
- [x] No probe wrote outside this repository's working tree, by the log's statement and the tool's design
- [x] UNVERIFIED, disclosed (not by escape hatch; the log's list 3): a refusal by a real mail server; anything on TLS, under the real WorkManager or on a device; a second pass that succeeds after a first that noted a refusal; BUG-057's part with real sockets

## What I Did Not Examine

- I ran nothing: no build, test, probe, device or network. Every statement about behaviour at run time is from reading, or from the evidence file I name.
- The plan beyond the parts named under "Basis": not its section 4 (the edits; the blobs settle them), section 5 (the tool, but for its coverage functions and M-14's line), the test tables of section 6, sections 9 to 12. Not the plan review, the contract verification or the depth check.
- The log's steps I1 to I5 and its sessions' parts beyond their result lines; the evidence files of the injections beyond their `RESULT` lines, but for the four named above.
- CNTR-MODERNIZATION-004 beyond the bullet on a refused message, the bullet on a cancelled job, BUG-057's sentences of Rule 9 and the changelog of v8; CNTR-MODERNIZATION-007 beyond the hierarchy, the translation table and Rule 6; CNTR-MODERNIZATION-006 beyond the one clause. DES-MODERNIZATION-005 and DES-MODERNIZATION-009 only in the rows that name this story. REQ-MODERNIZATION-020 not beyond locating its AC-9 and AC-11.
- `review-security.md` of this story, and security questions as such: the server's text as hostile input, what is stored and what is logged.
- The sources of WorkManager, kotlinx-coroutines and Android's cursors: what I say of them (a cursor's windows, the test library's progress updater, Kotlin's delegation) is from memory and carries no blocker.
- The library beyond the upload, the folder's `close()`, the parser's status reading, the store's constructor and `checkSettings`. I did not read the folder's `open()` and did not count the logins of a first `openFolder`.
- `BackupItemsFetcher.java` and the converter: that the rows of a kind come oldest first, and one message for each row, is taken from the story and the earlier items, and agrees with K1 and K7.
- The existing fixtures `TurnBench`, `TurnBackup`, `LateSmsHarness` and `RecordingTransport` beyond the members the new tests use.
- The story's record, `sprint-plan.md` and CR-025.

## Phase Completion Report
---
story_id: "U-088"
phase: "code-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-088/review-code.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 4
errors: []
notes: "No blocker. W-1: one sentence of the loop's KDoc that IC-6 names (BackupWorker.kt:361-364) is untrue alone and is corrected by the next paragraph; reword at the next edit of the worker. W-2: 'its folder is not used again' is true of the folder object, not of the mailbox (SMS and MMS share a label by default); a wording for CR-025's close-out and a hand-over line to U-073. W-3: the scripted server ends a thread at a line without a blank and answers OK to any other; a test-debt record. W-4: AC-9 names mutation-log.md, the record is in the log and 45 evidence files; one sentence at the close. Coverage: the two further covered lines of package service are in files the change does not touch, and the evidence cannot name them. M-14: the amended set is sound, the product is not implicated. Nothing was run by this review."
---
