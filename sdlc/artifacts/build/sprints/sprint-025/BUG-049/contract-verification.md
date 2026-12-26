---
artifact_type: gate-result
gate: contract-verification
gate_id: "contract-verification"
checkpoint: plan-gate
story_id: "BUG-049"
verdict: PASS
severity: blocking
iteration: 2
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-26T01:30:00Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/BUG-049/plan.md (Amendments A3 and A4, uncommitted, blob eb67d59ea38de0f9252edc54ab9aad3fc591e7ca; tool 0c75d813132f131f8504f5d7687524193af5ea0c)"
base_commit: "1286951b"
contracts_checked:
  - CNTR-MODERNIZATION-004 (scheduler, version 7 as CR-024 corrected it: Rules 7 and 9, Error Handling, the list of open code)
  - CNTR-MODERNIZATION-007 (mail transport, version 4 as CR-024 corrected it: Rules 6 and 7, Error Handling, Versioning)
  - the six other contracts (as at the first round; none changed since)
designs_checked:
  - DES-MODERNIZATION-005 and DES-MODERNIZATION-009 (the words CR-024 changed)
change_records_checked:
  - CR-023 (the close-out table as amended: thirteen searches)
  - CR-024 (implemented; read through the contracts as it left them, not edit by edit)
blockers: 0
recommendations: 4
---

# Gate Report: contract-verification (BUG-049), iteration 2

## Verdict: PASS

No sentence of the two contracts as they now read is contradicted by the code as the plan now writes it. The Blocker of the first round is cured in the code, and every Should of the first round is answered. One Should and three Coulds are new; none needs a change of the plan before the build.

**How checked.** A fresh clone of `1286951b` outside the repository (no file under `app`, `k9mail-vendored` or the build files differs from `8e441332`). The plan's tool was taken from the plan's text (blob `0c75d813…`, as stated) and run: `state start` (ten `ok`), `tests`, `fix` (all `ok`, exit 0). The eight numstat pairs are those of the plan: `9 0`, `24 0`, `10 2`, `61 0`, `15 2`, `19 0`, `108 3`, `52 1`; the test class has ten tests. The resulting code was read. The thirteen close-out searches and the plan's start condition C2 were run. **Nothing was compiled, built or run; no injection was applied; no test, probe or model was repeated.** Every statement about behaviour is by reading.

Line numbers of code are those of the clone with the plan applied. Short names as at the first round: `Conn`, `Store`, `Folder`, `Parser` in `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/`; `Adapter`, `Port` in `app/src/main/java/com/zegoggles/smssync/mail/transport/`; `BW`, `WC` in `app/src/main/java/com/zegoggles/smssync/service/`; `C4`, `C7` = the two contracts.

## 1. The first round, finding by finding

| Finding | Answer | Checked now |
|---------|--------|-------------|
| **B-1.** After `close()` a second upload to an open folder threw an unchecked exception across the port | Cured in the code (ruling 213 (1)): `Conn.open()` asks the abort flag first (`Conn:107-109`) | **Cured.** Traced again: the first upload leaves the folder with an aborted connection that was never opened; the second finds the flag at `Conn:109`, the library closes and replaces the connection (`Folder:136-144`), and the replacement fails the same way. Every further upload repeats this. The test `afterClose_…` asserts the first and the second upload and `checkSettings()`; injection M-15 |
| **S-1.** The answer limit did not watch `skip` | `AnswerInput.skip(long)` skips by way of the watched reads (`Conn:827-840`) | **Cured.** The library's one skip (`Parser:368-375`) now reaches `Conn:833`, which asks the limit at each read |
| **S-2.** Known gap 8 was narrower than the code (the XOAUTH2 login) | Contract: `C7:577-582`; `C4:353`, limit (8) | **Cured.** The words are what `Conn` does in that login |
| **S-3.** Three duties that nothing showed | "Every later operation fails": a test and M-15. The close at the end on the run's own thread, inside the turn: asserted by the eighth test, and the contract says that no injected fault proves it (`C7:618-620`). "`close()` MUST NOT throw": read only, and named so (`C7:658`) | **Answered.** See section 4 |
| **S-4.** A hand-over for U-089 | The plan's section 12 | **Present** |
| **C-1.** The weak set and a dropped connection | Contract: `C7:465-473`, two paths named | **Agrees with the code** (`Store:320-330`; `Store:332-348`: a refused `NOOP` is no I/O error, so the connection is neither closed nor pooled) |
| **C-2.** The second pass and the bracket in Error Handling | Contract: `C4:361` ("the run's first transport"; "In the second pass every `MailException` reaches that catch") | **Agrees with the code** (`BW:515-543`) |
| **C-3.** The adapter's javadoc | Declined; the pair `9 0` stands | As left |
| **O-1.** "The one caller" | Contract: `C7:332` | **Agrees:** the one call is `WC:114` |
| **O-2.** A thread that cannot be started | Accepted and stated (the plan's R8) | Not a contract matter |

## 2. New findings

**No Blocker.**

### Should

**S-5. A third unchecked exception can cross the port, as at HEAD: a failure of a literal's callback that is no I/O error.** `Parser:359-366` keeps such an exception, and `Parser:47-49` throws it as `RuntimeException("readResponse(): Exception in callback method")`. `Conn:733-746` and `Folder`'s `fetch` catch only `IOException`; the adapter's `fetch`, `getMessages` and `importMessageBody` catch only the library's checked types, `IOException` and `IllegalArgumentException` (`Adapter:263-272`, `:318-326`). Two inputs lead there, both in a restore: a body the MIME parser refuses (`MimeMessage.java:109-112`), and a `FETCH` reply that names its literal before its `UID`, which is valid IMAP (`FetchBodyCallback.java:24-28`: the message is not found, and `parse` is called on null). The planned code neither makes nor changes this. `C7:677-683` says "the known exceptions are two" and that nobody has searched the library for every one, so no sentence is untrue; but this one is now known, and Rule 7's "does not throw: it reports that message as failed" (`C7:498-500`) is said of a limit only. **Cure:** one clause in Error Handling, with the dated addition that ruling 216 already plans for the close. No change of the plan.

### Coulds

- **C-4. The helper's comment names a range where the contract names the levels that were read.** `WC:83-84`: "What the socket over the file descriptor does (Android 7 to 10) is not known." `C7:665-668` and `C4:353`: that kind is the only one at API 24 and the default at API 26, 28 and 29; API 25 and 27 were not read. The comment contradicts nothing; it takes two unread levels with it. Left unless the file is amended for another reason.
- **C-5. After a close, the operations that no test calls are named in neither list of "What was shown".** `C7:610-612` says exactly which were shown (the check of the settings; a first and a second upload to a folder that was open). A folder never opened, `getMessages`, `fetch` and the import's report are by reading only (section 3.2), and (c) does not name them. One clause at the same addition.
- **C-6. A transport that is first used after the cancel has its grace from the helper's entry, not from the cancel.** A run cancelled during the token refresh enters the second helper with a cancelled job; `WC:94-96` starts the closing thread at once, and it waits 2 s from then. `C7:588-589` says "counted from the cancel". The bound of 5 s is not touched: it is stated for a thread that waits in a read at the cancel, and the token refresh is limit (9). One clause, or left.

### Observations

- **O-3.** `C4:353`: "the run stops at its next check for a cancellation and ends as one". After an upload the next check is the progress call (`BW:420`), which throws only if it suspends, and then the head of the loop (`BW:385`). For a run's last message the sentence rests on that suspension; otherwise the run returns normally, which Error Handling allows ("may finish normally"). The grace test has a second SMS, so it shows the loop's head.
- **O-4.** `C4:353`, limit (6), and `C7:559-565` still say "run by nobody" of the state without a cancel; the planner's sixth probe has run it. Ruling 216 corrects it at the close. The sentence says less than is known.
- **O-5.** Rulings 208 to 215 are each named in the decision appendix (213 on two lines). Ruling 216 is not there yet; the close-out table does not ask for it.

## 3. The rules against the code as planned

### 3.1 The grace (Rule 9 of `C4`; "Who closes" in Rule 7 of `C7`)

| Words | Planned code | Result |
|-------|--------------|--------|
| "MUST close every mail transport on which the run has called an operation, after a grace of 2 s in which the run's work may end by itself" (`C4:353`); "and not before" (`C7:452-453`) | `WC:95-97`: at a cancel the handler starts a thread. `WC:108-110`: it waits for the work's end, `CANCEL_GRACE_MS = 2_000L` at most (`WC:62`), and closes only if the work has not ended. Both uses of the port stand inside the helper (`BW:217`, `:533-535`) | holds |
| "the grace and the close run on a thread of their own … the thread that cancels must not [wait]" | the handler only starts the thread (`WC:96`) | holds |
| "If the work ends within the grace, nothing is cut … its transports are closed once, at the end" | `WC:100-103`: the `finally` counts the latch down first, so the closing thread's wait returns true and it closes nothing; the run's thread closes once | holds |
| The close at the end is unchanged: on the run's own thread, before the turn is given back | `WC:103`, inside the work of `BackupTurn.take` (`BW:154`) | holds |
| A cancel that comes when the work has ended | after `WC:101` a closing thread closes nothing; after `WC:102` no thread is started. A cancel after the grace has run out gives two closes of the same transport, by two threads: `Store:406-419` copies the set under its lock and closes sockets, so the second finds them closed. With the desktop Java runtime's TLS a second close can wait behind the first (`C7:555-558` says so) | holds |
| "its turn is free within 5 s of the cancel. The 5 s hold the grace" | 2 s, then the close and the unwinding; the test asserts 5 s | holds, for a read on an unencrypted connection, as stated |

### 3.2 A cancel during an upload, both outcomes, and Rule 6

**The reply comes within the grace.** The run's thread sits in `Folder:1183`. Nothing is closed. `appendMessages` returns normally (`Folder:1196-1222`, `Adapter:202-208`). The next statement of the worker writes the watermark and the record (`BW:477`, then `:485`): no check and no suspension lies between them. The loop then meets the progress call (`BW:420`) or its head (`BW:385`) and throws the job's `CancellationException`. No typed catch takes it (`BW:316-331`). The helper's `finally` tells the closing thread and closes the transport; the turn is given back; `BW:160-161` ends the run as a cancellation. **The message is stored and recorded once.** No second upload begins: the head of the loop stands before every conversion.

**The reply does not come within the grace.** The closing thread closes the transport; the read throws; `Folder:1248-1250` and `Adapter:213-217` make it a `MailException`; `BW:477` does not return, so `BW:485` is not reached; `BW:326` ends the run as a cancellation after one warning. **Nothing is recorded.** If the close falls after an `OK` without an id, the search for the id fails and the call throws all the same (`Folder:1231`, `:1285-1287`): the server has the message, and a later backup uploads it again. `C7:583-597` and `C4:353` state exactly this, and when it can happen: "Between the check for a cancellation at the head of the loop and the upload there is no further check" is true of `BW:385-400`, and `appendBatchAndUpdateWatermark` is no suspend function.

**After `close()`, every later operation that needs the server** (`C7:435-438`):

| Operation | Path | Ends as |
|-----------|------|---------|
| `checkSettings()` | `Store:322-324`: a new connection is aborted at once; `Conn:109` | `MailException` |
| `openFolder` for a folder never opened | `Folder:253-289`: a pooled connection fails its `NOOP` at `Conn:109` and is dropped; `Folder:86-107` opens a second new connection, which fails | `MailException` ("Unable to get IMAP prefix") |
| The first, second and every further upload to a folder that was open | section 1, B-1 | `MailException` |
| An upload to a folder after `closeFolders()` | `Folder:141-151`: a new connection, which fails | `MailException` |
| `getMessages`, `fetch` | the command fails at `Conn:109`; the handler sets the folder's connection to null (`Folder:1383-1393`); afterwards "is not open" | `MailException` |
| `importMessageBody` | the same, caught at `Adapter:318-320` | its report of a failure |
| The adapter's next try after its pause | as the folder never opened; the text is not one that is retried (`Adapter:663-669`) | `MailException` |
| `closeFolders()`, and `openFolder` for a folder that is open | no network | returns |

A close cannot produce a refused login: `Conn:109` and a closed socket give an `IOException`, which the catches of the logins do not take (`Conn:410`, `:434`, `:463`, `:484`).

**The two known unchecked exceptions of `C7:677-683`,** and a third: see S-5. After a `close()` I found none.

**Limit (6), the state without a cancel.** `ImapConnection.close()` (`Conn:646-657`) has no changed line; the diff of `Conn` has eight hunks: the imports, the socket field, the new fields, the head of `open()`, the line after `connect()`, the two streams, and the new block. The library's own close after an I/O error is the code of HEAD (`Conn:683-686`, `:712-715`, `:742-745`). **Confirmed: as at HEAD.**

### 3.3 The rest of the two contracts

- **Rule 7 of `C7`, the other parts:** as at the first round, and unchanged in the code but for the four changes of Amendment A3. `Store:411-417` closes every connection although one close throws a `RuntimeException`. The 300 s, the 30 s and the 120 s, the eight known gaps and "a restore does not close its transport" hold as before; gap 8 now has both of its places.
- **Error Handling of `C4`:** `BW:326` and `:541`; `doWork`'s typed catch untouched (`BW:156-159`); a limit gives a retry at attempts 0 to 3 and a failure from 4 (`WorkerRetry.kt:24-32`); the second pass fails at once (`BW:543`), which the eighth test now shows for a run that is not cancelled.
- **Rules 4b, 7, 8 and 9 of `C4`, the invariants, the result keys, the foreground:** untouched.

### 3.4 The planned comments and javadocs

Read against the contracts as they now stand: the helper's (`WC:61-91`, `:107`, `:112`), the port's (`Port:130-150`), the adapter's (`Adapter:280-283`), the three in `BW`, those of `Conn` (`:73`, `:82`, `:107-108`, `:774-782`, `:794-797`, `:806-809`, `:827`, `:849`) and of `Store` (`:60-63`, `:66`, `:398-405`, `:421`), the entry in `NOTICE` (`:27-45`), and the test class's. None says that a close ends every call, none says "at once" of the close at a cancel, none speaks of a total for a command or of every transport created. The helper's third paragraph has the two cases of known gap 1 as the contract has them. **One says a little more: C-4.**

### 3.5 Boundaries and wiring

- `close()`: declared at `Port:151`, implemented at `Adapter:284-287`, called at `WC:114` only, from the helper's `finally` and from the closing thread.
- The library's new members: `abortConnections()` (the adapter), `setAnswerTimeout(int)` of the store (the test, by name), `ANSWER_TIMEOUT` (the store), `abort()` and `setAnswerTimeout(int)` of the connection (the store). No other user.
- `WC` imports the app's own port and two classes of `java.util.concurrent`; no `com.fsck.k9` name in `service/` (0).
- Eight files changed and one added; no build file, manifest or dependency. `RestoreWorker.kt`, `ImapFolder.java`, `BackupTurn.kt` and `RemoteStore.java` untouched.

## 4. What shows each MUST

Ten tests and sixteen injections (M-1 to M-16), three run again. Read in the plan's text, not run.

| MUST or stated duty | Shown by | Named as read only in `C7:653-673`? |
|---------------------|----------|-------------------------------------|
| Closed at a cancel, after the grace | fails first: `cancelledWhileItWaits…`, `cancelledInTheSecondAttempt…`; M-1, M-5, M-6, M-7, M-10 | - |
| Within the grace nothing is cut; the upload is recorded once; the closing thread closes nothing | a guard: `cancelledDuringAnUpload…`; M-14 (no grace), M-16 (the latch) | - |
| The figure of 2 s; anything near it | search 10; no test | yes ("the grace near its 2 s") |
| When a second copy can still arise | nothing | yes |
| The grace and the close on a thread of their own | search 9; no test | yes |
| Closed once at the end, on the run's own thread, inside the turn | asserted by `secondAttemptFails…`; M-2 and M-5 prove the count, none the thread or the turn | yes (`C7:618-620`) |
| No connection left open after a run | fails first: the two `after…_noConnection…`; M-2, M-6, M-7, M-10 | - |
| `close()` does not throw | read; a side effect of two tests that call it by reflection | yes |
| `close()` closes every connection although one close throws | the planner's probe | named under (b) |
| No connection opened after a close | fails first: `closedTransport…`; M-8, M-9, M-15 | - |
| Every later operation fails with a `MailException` | fails first: `afterClose_…` (three calls); M-6 to M-9, M-15. **The other operations: reading (C-5)** | **no** |
| A call in flight ends with a `MailException`; the run is a cancellation | fails first; M-3, M-4 | - |
| The second pass keeps its mapping when the run is not cancelled | `secondAttemptFails…` | - |
| No read begins after the limit; every write starts the time anew | fails first with 1.5 s (M-11, M-13); a guard with 4.5 s (M-12) | the figure of 300 s: yes |
| `skip` is watched | the planner's probe | yes (the place no input reaches) |
| Rule 6 stands | R-51-5; the "left" texts | - |
| A connect or a lookup in flight; the adapter's pause; the retry after a limit; the XOAUTH2 login | nothing | yes |

**A MUST that nothing shows and that the contract does not name as read only: none.** One stated fact is shown in part only and not named for the rest: C-5.

## 5. The close-out conditions and the start condition

**CR-023's close-out searches as amended, run in the clone with the plan applied:**

| # | Search | Expected | Counted | Saved by the plan's end step (I4) |
|---|--------|----------|---------|-----------------------------------|
| 1 | `closingTransport(` in `app/src/main` | 3 | **3** (`WC:92`, `BW:217`, `BW:533`) | yes |
| 2 | `rethrowIfCancelled(` in `BackupWorker.kt` | 3 | **3** (`BW:161`, `:326`, `:541`) | yes |
| 3 | `store.abortConnections()` in `app/src/main` | 1 | **1** (`Adapter:286`) | yes |
| 4 | `default void close()` in `app/src/main` | 1 | **1** (`Port:151`) | yes |
| 5 | `ANSWER_TIMEOUT = 300000` in `k9mail-vendored` | 1 | **1** (`Store:64`) | yes |
| 6 | `failIfAborted();` in `k9mail-vendored` | 2 | **2** (`Conn:109`, the head of `open()`; `Conn:125`, after `connect()`) | yes |
| 7 | `connection.abort();` in `k9mail-vendored` | 2 | **2** (`Store:393`, `:414`) | yes |
| 8 | `BUG-049` in `k9mail-vendored/NOTICE` | 1 | **1** (`:27`) | yes |
| - | numstat of `RestoreWorker.kt`, `ImapFolder.java`, `BackupTurn.kt`, `RemoteStore.java` | nothing | **nothing** | yes |
| - | numstat of `K9MailTransport.java` | `9 0` | **`9 0`** | yes |
| 9 | `"transport-close"` in `app/src/main` | 1 | **1** (`WC:96`) | yes |
| 10 | `CANCEL_GRACE_MS = 2_000L` in `app/src/main` | 1 | **1** (`WC:62`) | yes |
| 11 | `workEnded.await(CANCEL_GRACE_MS` in `app/src/main` | 1 | **1** (`WC:109`) | yes |
| 12 | `public long skip(long count)` in `ImapConnection.java` | 1 | **1** (`Conn:829`) | yes |
| 13 | `catch (RuntimeException e)` in `ImapStore.java` | 1 | **1** (`Store:415`) | yes |

**The plan's start condition C2, run on the documents at `1286951b`:**

```
status: implemented
CR-024: status: implemented
close() in the port's contract: 1
Rule 7 there: 1
the old limit of Rule 9: 0
CNTR-007 in the record's front matter: 1
CNTR-004 at v7: yes
the tenth limit of Rule 9: yes
Rule 9, a transport that was used: yes
CNTR-007 at v4: yes
the eighth known gap of Rule 7: yes
Rule 7, has used: yes
Rule 7, the grace: yes
Rule 9, the grace: yes
known gap 1, the full send buffer: yes
limit (1), the full send buffer: yes
```

Also: the three stories of C4 are `done`; 1106 tests at HEAD; "Code not yet at v7" and "Code not yet at v4" stand once each, and DES-MODERNIZATION-009's mark of open code once.

## 6. The stories that follow

- **U-088.** Nothing in its criteria or bound decisions is contradicted. Start condition 5 stays answered yes. **A hand-over the plan does not state:** its AC-3 row "an SMS is refused; then the run is cancelled during the first MMS" still ends as a cancellation, but the grace decides what the server and the record hold then. If the server confirms the MMS within 2 s, it is stored and recorded; if not, the test waits the 2 s before the close. The story's test names which of the two it sets up.
- **U-089.** B-5 is untouched; AC-2 (b) agrees. The plan's hand-over has both points: a run that hangs returns no result, and a second copy after a cancel is not a second message.
- **U-073.** The helper now also uses a latch of the Java library. It still does not depend on which thread cancels. The plan's hand-over names the three calls of the coroutine library and the readings to repeat.

## 7. Not verified

- **Nothing was compiled or run.** That the planned code and the ten tests compile, that eight fail first and two are guards, and that the sixteen injections fail as stated are the plan's statements.
- **Every trace of sections 2 and 3 is by reading,** S-5 included: nobody has run a `FETCH` reply with its literal before its `UID`.
- **The probes and models** of the planner and of the other two gates were not repeated. Every sentence on TLS, on a full send buffer, on a blocked write and on Android rests on them, as the contracts say.
- **CR-024** was read through the two contracts and the two designs as it left them, not edit by edit; its script and its blobs were not checked.
- **The scheduler's side of Rule 9's reason for the grace** (the content trigger of 15 minutes that replaces a running `INCOMING` backup) was not read in the code for this round.
- **The restore** as at the first round: its catch sites and its calls of the port.
- **The injected states, the coverage figures and the shell blocks of the plan's section 7** beyond the start and end steps' searches.

## Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| The plan (Amendments A4 and A3 in full; the tests, the injections, the start and end steps, the hand-overs) | `sdlc/artifacts/build/sprints/sprint-025/BUG-049/plan.md` | The planned code and what shows it |
| BUG-049 (rulings 213 to 216) | `sdlc/artifacts/build/sprints/sprint-025/BUG-049-one-hung-network-call-stops-all-later-backups-until-the-process-ends.md` | The rulings |
| CNTR-MODERNIZATION-004 (Versioning, the list of open code, Rules 7 and 9, Error Handling, as they now read) | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` | The rules |
| CNTR-MODERNIZATION-007 (Versioning, Rules 6 and 7, Error Handling, the backup example, as they now read) | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-007-mail-transport.md` | The rules |
| CR-023 (the close-out table as amended) | `sdlc/artifacts/build/change-records/CR-023-a-backup-run-closes-its-mail-connections-before-bug-049.md` | The conditions of the close |
| DES-MODERNIZATION-005, DES-MODERNIZATION-009 (the words CR-024 changed) | `sdlc/artifacts/design/modernization/` | The validation row; the port's table |
| U-088, U-089, U-073 (as read at the first round) | `sdlc/artifacts/build/sprints/sprint-025/` | What follows |
| `WorkerCancellation.kt` (full, as planned); `BackupWorker.kt` (the diff, and the loop and the catches again) | `app/src/main/java/com/zegoggles/smssync/service/` | The helper, the worker |
| `MailTransport.java`, `K9MailTransport.java` (the diffs; the adapter's catches and its folder class) | `app/src/main/java/com/zegoggles/smssync/mail/transport/` | The port, the adapter |
| `ImapConnection.java` (the diff; `open()`, `close()`, the logins, the wrappers); `ImapStore.java` (the diff); `ImapFolder.java` (name, open, exists, search, fetch, append, the error handler); `ImapResponseParser.java` (the literal and its callback); `NOTICE` | `k9mail-vendored/` | The library |
| `HungConnectionTest.kt` (as the tool writes it: the ten tests, the doubles, the limits) | `app/src/test/java/com/zegoggles/smssync/mail/transport/` | What the tests show |

## Phase Completion Report
---
story_id: "BUG-049"
phase: "plan-gate/contract-verification"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/BUG-049/contract-verification.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "Iteration 2 on plan blob eb67d59e (Amendments A3 and A4) and the contracts as CR-024 left them. B-1 of the first round is cured in the code (the abort flag is asked at the head of open()); S-1 to S-4 are answered. No Blocker. One Should (S-5: a third unchecked exception across the port, as at HEAD, to be named in Error Handling at the close) and three Coulds; none needs a change of the plan. All thirteen close-out searches and both numstat conditions counted as expected in a fresh clone with the plan's tool applied; start condition C2 gives 1, 1, 0, 1 and ten times yes. Nothing compiled or run."
---
