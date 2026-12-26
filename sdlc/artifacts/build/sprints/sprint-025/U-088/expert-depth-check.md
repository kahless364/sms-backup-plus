---
artifact_type: gate-result
gate: expert-depth-check
gate_id: "expert-depth-check"
checkpoint: plan-gate
story_id: "U-088"
verdict: PASS
verdict_detail: "PASS with recommendations (0 Blocker, 2 Should, 7 Could, 9 Observation); no order of events in a model of the planned loop lost or repeated a message, ended as a success with a kind held back outside the one case the contract names, or retried beyond the cap; the server's text cannot pass the filter in a harmful form; the scheduler and the second tap, which the plan's author had not read, are as the plan reasons"
severity: warning
iteration: 1
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-26T08:37:00Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-088/plan.md (iteration 1, working tree, blob f29fe1f89dfdcc28f034ec46ffe9400a7aa6545d)"
base_commit: "44c94c51"
blockers: 0
---

# Gate Report: expert-depth-check — U-088

## Verdict: PASS with recommendations

**I looked for a fault of the design and found none that loses or repeats a message, shows hostile text unsafely, ends a backup as a success with a kind held back, or retries without bound.**

- **The loop.** A model of the planned loop, written from the plan's Kotlin, went through 218,664 attempts with up to three events each in every order. No invariant broke.
- **The retry rule.** I read the scheduler, the trigger worker and WorkManager 2.9.1's class files. The plan's table of section 3.2 and its scope concern SC-5 are right in every row.
- **The second tap** (the plan's "Not verified", item 10). By reading, the first work the screen can see is the new one. The old sentence stays on the row until the new run publishes its first state.
- **The server's text.** I ran the planned filter on every code point and on hostile texts. Nothing that passes it can break the sentence, act as a format string or exceed the data limit (698 bytes at most, against 10,240).
- **The library.** I ran the planned library files against a scripted server with 22 replies. Only a tagged reply that is not `OK` gives the new type.

**The two "should" items are a wait in the new screen tests and one sentence for the QA record.** Neither changes production code.

**Not done:** no Gradle, no test of the app, no device, no network beyond the loopback address. Every result of the app's tests in the plan is still derived.

Three kinds of evidence are kept apart: **run** (mine, desktop Windows, JDK 25, outside the app), **read** (the app's code, the plan, or class files of the Gradle cache), **reasoned** (from what was read; general knowledge of Android or of a mail server is named as such).

## 1. What I did

| | What | Kind |
|---|------|------|
| Plan | Read in full (4,266 lines), with the story, the contracts' new texts as far as the areas needed them, and CR-025's tables "Against the plan's proposed texts" and "The accepted limits" | read |
| Tool | Taken out of the plan (blob `939b90be…`) and applied in a clone of `44c94c51`: `tests`, `stub`, `fix`, `b57tests`, `b57fix`. Every blob of every state is the one the tool states | run |
| Loop model | The planned `backupCursors`, `holdBack`, `passEnded`, `endRefused`, `BackupAttempt` and the two passes of `handleAuthError`, as a Python model of the state `final`. Events for each upload: stored, refused, connection error, refused XOAUTH2 login, refused login, unchecked exception, a cancel during the upload, a refusal in a cancelled run, a cancel while the folder opens. All shapes of 0 to 2 rows for each kind, `MANUAL` and `REGULAR`, attempts 0, 1 and 4, no mark, one mark, three marks, with and without a limit per backup | run (a model, not the app) |
| Filter | The plan's `MessageRefusedException.java` compiled as it stands (blob `057f8e20…`) and run on each of the 1,114,112 code points, on about 40 hostile texts and on 200,000 random texts | run |
| Library | The plan's `NegativeImapResponseException.java` and `ImapFolder.java` compiled against the vendored class files of the last build and run against a scripted server of my own: 22 replies to `APPEND`, a second upload on the same folder after each, and one run with three folders. The same replies again on the class files of the last build, which are the code of HEAD | run |
| WorkManager | `WorkerWrapper`, `WorkSpec`, `EnqueueRunnable`, `WorkerUpdater`, `WorkDatabase`, `CleanupCallback`, `Data`, `WorkManagerImpl`, the task executor, and the test library's `TestScheduler`, all of 2.9.1, with `javap` | read |
| App code | `BackupWorker.kt`, `WorkerCancellation.kt`, `WorkerRetry.kt`, `BackupCursors.java`, `BulkFetcher.java`, `WorkManagerScheduler.kt`, `BackupTriggerWorker.kt`, `MainViewModel.kt`, `StatusPreference.java`, `StatusPreferenceFlowHelper.kt`, `State.java`, `BackupState.java`, the adapter's port methods and folder cache, `ImapFolder.appendMessages`, `open`, `close`, the parser's status reply, `DataTypePreferences.java` (the lock, Reset, the first-run marker), `BackupItemsFetcher.java` (the SMS selection), `status.xml`, `preferences.xml`, `backup_descriptor.xml`, the manifest's backup attributes | read |
| Tests | The fixtures the new tests stand on (`LateVisibleSmsFixtures.kt`, `BackupTurnFixtures.kt`, `RetryCapFixtures.kt`, `ScriptedImapServer.kt`, `FinishedRunScreenTest.kt`, the MMS double) and the new tests named in section 9 below, line by line | read |

## 2. Orders of events in the loop (area 1)

**Run, in the model.** After every attempt the model checked:

| Invariant | Broken in |
|-----------|-----------|
| The watermark of a kind never passes a row the server does not hold | 0 of 218,664 |
| A row that was recorded is never offered again; no row is stored twice | 0 |
| No call on the folder of a refused kind after its refusal in that pass | 0 |
| No transport call after any other error in that pass | 0 |
| A success never follows a refusal in the same pass | 0 |
| A cancelled run never ends with a refusal's result | 0 |
| A mark is removed only for a kind that the pass queried and did not find refused | 0 |

- **A success in an attempt that wrote a mark** arose only by a second pass after a renewed login (378 of 12,148 attempts at attempt 0; none without that login). That is the one case CNTR-MODERNIZATION-004 names since CR-025 (ruling 223 (1)).
- **A success with a mark left** arose only with a limit per backup, for kinds the limit left unqueried. That is the planned rule.
- **A persistent refusal** in the model: `MANUAL` one upload and a failure at any attempt; a quiet backup with a new refusal five uploads (attempts 0 to 4), with a known one a single upload; after one stopped start a known refusal gets four uploads, after four stopped starts one. These are the figures of the plan's section 3.2.

**Read, each position asked for.**

| Case | Finding |
|------|---------|
| A refusal in the first, a middle, the last kind; two or three kinds refused | As the plan's traces. `EnumMap` keeps the worker's order, so the text is that of the first refused kind |
| A refusal, then a cancel | The next check is the loop's head (also for each row that is stepped over), then `endRefused`'s first line. Under the real WorkManager `setProgress` suspends and ends a cancelled run one step earlier; the result is the same |
| A refusal that arrives in a cancelled run | `rethrowIfCancelled` is the catch's first line: no note, no mark, a cancellation |
| A refusal, then an unchecked exception | Leaves the loop, `finally` closes the folders, the broad catch of `doWork` returns the general failure. The mark stays, `failedOtherwise` stays true |
| A second pass | `beginPass()` forgets what the first pass noted; its marks stay. The refused message is the first row of its kind again, so it is offered a second time in the same attempt and nothing is stepped over |
| A kind without rows; a kind the limit left unqueried | `queried()` holds the first and not the second (`BulkFetcher.java:19-36`, `BackupCursors.java:51-54`) |
| The `finally` after a refusal | `closeFolders()` calls `ImapFolder.close()`, which sends nothing and hands the connection back (`ImapFolder.java:213-231`); the transport's `close()` then ends every connection. A connection the server closed after its `NO` meets no command |
| The watermark of another kind | Each query reads its own kind's date only (`BackupQueryBuilder.java:69`, `:125`, `:150`). Nothing a held-back row needs is written at the fetch |

**Does a held-back row cost a read of the phone's provider?** No column is read, but the cursor moves row by row, and a cursor over another process fetches a new window of rows whenever the move leaves the one it has (general knowledge of Android; a `MatrixCursor` in the tests shows nothing of it). With 30,000 held-back SMS that is 30,000 passes of the loop and a few window fetches: of no weight, but not "without a read" (C-2).

**Can stepping over rows run for ever?** `BackupCursors.next()` ignores what `moveToNext()` returns (`BackupCursors.java:76-80`). At HEAD a move that fails is followed by a read that throws. In the planned skip nothing reads, so a move that failed without an exception would bring the cursor back to its first row. Reasoned: on Android such a move means the provider's process has died, and that ends the app's process too (general knowledge). No finding; O-4.

## 3. The retry rule and the scheduler (area 2; ruling 222 (7))

**What the scheduler does (read).**

| Type | Work | Policy | Constraint | Backoff |
|------|------|--------|------------|---------|
| `MANUAL`, `SKIP` | one-time, unique name = the type | `REPLACE` | none | exponential, 30 s |
| `INCOMING` | one-time, delayed by the incoming timeout; enqueued only by `BackupTriggerWorker` | `REPLACE` | network (Wi-Fi only or any) | the same |
| `REGULAR` | periodic | `UPDATE` (`CANCEL_AND_REENQUEUE` only when `UPDATE` fails) | network | the same |
| `BROADCAST_INTENT` | one-time | `REPLACE` | none | the same |
| the content trigger | periodic, 15 minutes, content-URI triggers | `UPDATE` | — | — |

**What WorkManager 2.9.1 does (read in the class files).**

| Question | Answer | Where |
|----------|--------|-------|
| A periodic work whose worker returns `Result.failure()` | The period goes on: state enqueued, attempt count set to 0, the next period counted from that moment. No output is stored | `WorkerWrapper.handleResult`, `resetPeriodicAndResolve` |
| `Result.retry()`, one-time or periodic | State enqueued; the next start is the time of this end plus 30 s × 2^(attempts − 1), at most five hours | `rescheduleAndResolve`; `WorkSpec.calculateNextRunTime` |
| Does the attempt count reset? | Only at the end of a period of periodic work. It rises at every start (`trySetRunning`) and is not taken back when a start is stopped (`resolve`) | the same class |
| `REPLACE` | Cancels every entry of the name, a running one too, deletes them and inserts the new work: attempt count 0 | `EnqueueRunnable` |
| `UPDATE` of the periodic work | Keeps the attempt count and the last enqueue time | `WorkerUpdater` |
| A failed one-time work | Its output is stored and stays until the name is replaced or the entry is pruned | `setFailedAndResolve`; `CleanupCallback` |

**The plan's table of section 3.2, row by row.**

| Row | Judged |
|-----|--------|
| `MANUAL`: a failure at once at any attempt; then the owner's tap or the next automatic backup | Right |
| `INCOMING`: retries after 30, 60, 120 and 240 s for a new refusal, a failure with the data at attempt 4; a known refusal at attempt 0 fails at once; the next trigger enqueues a new work at attempt 0 | Right. The delays are the earliest: the network constraint and the phone's idle mode can stretch them (general) |
| `REGULAR`: the same; after a failure no output, the next period, attempt count 0 | Right, and read now. The period is counted from the failure, so a backup with five attempts takes its period and 450 s |
| `BROADCAST_INTENT`: as a quiet backup (WA-3) | Right as built; the type has no constraint, so it also starts without a network and then meets a connection error, which is no refusal |
| A start that the system stopped counts as an attempt | Right (read: the count is never taken back) |
| A `REPLACE` during the wait for a retry starts at attempt 0 and meets the mark | Right. For `INCOMING` it needs a trigger while a retry still waits: triggers are at least 15 minutes apart and the four waits sum to 450 s, so it arises only when the waits were stretched. For `MANUAL` and `BROADCAST_INTENT` it is a second tap or broadcast |

**SC-5, option (a): I agree.** Both consequences follow from the rule, neither can retry beyond the cap, and neither loses anything.

**What a server that refuses for ever costs** (reasoned from the values read; one refused kind, nothing new in the other kinds, every start on time; "logins" by my library run, which counted three for an attempt that reaches one folder and one more for each further folder):

| Schedule | Today: uploads, logins a day | Planned: uploads, logins a day | Planned, first day |
|----------|------------------------------|--------------------------------|--------------------|
| 30 minutes | 192, 576 | 48, 144 | 52 uploads |
| 1 hour | 107, 320 | 24, 72 | 28 |
| 2 hours (default) | 56, 169 | 12, 36 | 16 |
| 6 hours | 20, 59 | 4, 12 | 8 |
| 24 hours | 5, 15 | 1, 3 | 5 |
| each incoming trigger (96 a day at most) | 5, 15 | 1, 3 | — |

- With all three kinds refused and rows waiting in each, an attempt makes three uploads and five logins, where today's makes one and three (it ends at the first refusal).
- A tap costs one upload for each refused kind.
- The upload is the whole message each time. An MMS is a few megabytes at most (general), so a refused MMS on the 30-minute schedule is some hundred megabytes a day, on mobile data unless "Wi-Fi only" is set. Today it is four times that (O-8).

## 4. A second tap on "Backup" (area 3; the plan's "Not verified", item 10)

**Read.** `MainViewModel.startBackup` cancels its old observer, calls `scheduleManual` and then begins to observe the unique name (`MainViewModel.kt:139-147`).

- **Which work it can see first: the new one.** `enqueueUniqueWork` hands its task to WorkManager's serial task executor before it returns. The database's queries run on the same executor (`WorkDatabase.create` gets it as its query executor), and so does the flow of `getWorkInfosForUniqueWorkFlow` (its dispatcher is built from that executor, a first-in-first-out queue). So the first query stands behind the task that, in one transaction, cancels and deletes the old failed work and inserts the new one. The old result is gone before anything is read.
- **Can the observation end early?** Not on the old work: it is never seen. It ends on the new work's own finished state.
- **What the owner sees between the tap and the new run's first state.** The new work is enqueued, then running without a progress state; both map to no state (`MainViewModel.kt:257-269`). The row keeps its text, which is the old sentence with the server's old words, and the button still says "Backup". That is as today after any finished run, with "Error" or "Done" in its place. It ends with the first state the run publishes. This is S-2.
- **A process death.** The repository starts at `INITIAL`, and the row is idle: the reason is not shown again, as the plan and CNTR-MODERNIZATION-006 say. The work's result is still in WorkManager's database, and nobody reads it.
- **A rotation.** The row shows the reason again, but not for the reason the plan gives (C-1).
- **A refused manual backup followed by an automatic one.** The automatic run is not observed. The row keeps the refusal, also after that run has stored the held-back messages, until the next tap or the end of the process (O-5).

This reading was run by nobody; the new screen tests give each backup a WorkManager of its own (C-4).

## 5. The server's text (areas 4 and 5)

**Run: the planned filter, as the plan's file has it.**

| Input | Result |
|-------|--------|
| Every code point alone between two letters | Turned into one space: all of Cc (65), Cf (170), Zl, Zp, Zs (16 beside the space itself) and every lone surrogate (2,048). Everything else is kept, also unassigned and private-use code points, combining marks and variation selectors |
| The 256 values a reply can hold today (one character for each byte) | Turned into a space: 00 to 1F, 7F to 9F, A0, AD. No other |
| Directional overrides and isolates, marks, tag characters | Gone (all are Cf) |
| A lone high or low surrogate, a reversed pair | A space each; 200,000 random texts gave no output with a lone surrogate, a leading, trailing or double space |
| 10,000 letters | 199 and "…" |
| 10,000 spaces, 10,000 NUL | no text |
| A text that is only the user name | "…" alone, so the row reads `The server says: “…”.` (C-7) |
| A user name of regex characters (`a.c`, `(a\|b)*`, `\E$1`, `\Qab\E`) | Taken word for word: it is quoted, and so is the replacement |
| A user name of one letter | Every such letter in the text becomes "…" |
| An empty or missing user name | The text unchanged |
| The user name with a control character or a soft hyphen inside it, in the text | Not found (the character becomes a space first). Within ruling 223 (4) |
| `100%s %1$d %n %% %2$s %<s {0}` | The same characters; formatted into the row's sentence as an argument they stay so |
| HTML and link-like text | The same characters |
| The cut | 199 units and "…", or 198 where 199 would split a pair; a text of exactly 200 is not cut; a space can stand before the "…" |

**Read: how the row builds the sentence.** `refusedDetails` calls the preference's own `getString(id, args…)`, which is `Resources.getString(id, args)`: the resource is the format string, the kinds and the server's text are arguments. `setText(String)` on a `TextView` without `autoLink`, without markup, with no limit of lines (`status.xml:57-61`). The text is never a format string and never a link.

**What the filter does not do.** The app's quotation marks do not hold the text in: a reply can carry a closing quotation mark of its own and go on with words that read like the app's (run: such a text of 108 units passes unchanged). Today the server can only send the ASCII mark, since each byte is one character; after a change of the mail library it can send the curly one. It is plain text of 200 units at most, shown to the owner alone after the owner's own tap, and nothing in it can be tapped (C-3).

**The data's size (run).** The values serialised as WorkManager's `Data` does (read: `writeUTF` for the key, `writeObject` for the value, so at most three bytes for each UTF-16 unit): 79 bytes with three kinds and no text, 298 with 200 ASCII letters, **698** with 199 three-byte characters and the ellipsis, 695 with surrogate pairs; 614 at most over 200,000 random texts. No input passes the filter with more than 200 units, so none can exceed 698. The plan's bound holds.

**If `Data` were too large** (read): `Data.Builder.build()` throws `IllegalStateException`. In the worker that would leave the loop and reach the broad catch of `doWork`: the general failure. It cannot arise.

**Where the text is, and for how long.**

| Place | What | How long |
|-------|------|----------|
| WorkManager's database, in the app's no-backup folder (read: `WorkDatabasePathHelper`) | The filtered text, in the output of a failed one-time work: `MANUAL`, and also `INCOMING` and `BROADCAST_INTENT`, where nobody shows it | Until the next work of that name replaces it, or until it is pruned when the database is opened a day or more later (the threshold's value is general knowledge). Not for `REGULAR`: a periodic failure stores no output |
| The process's memory | The error state with `RefusedBackupException`; the row's text | Until the next state, or the end of the process |
| The device log | The whole reply, unfiltered, in the cause of the warning at each refusal, with the `APPEND` command and the folder's name. As today's line has it | As the log lives |
| The settings file | Three booleans. No text | — |
| Android's backup | The settings file with the marks; not WorkManager's database (`backup_descriptor.xml` leaves out two other files only, and the no-backup folder is never copied) | — |
| A notification | None | — |

The parser reads a whole line into memory whatever its length: a reply of 200,000 letters came back as a text of 200,000 units in the library's exception and in its message (run). That is as at HEAD for every status reply (O-3).

## 6. The vendored change (area 6)

**Run: which replies give `RefusedAppend`.**

| The server's answer to `APPEND` | First upload | The text | The same folder afterwards |
|--------------------------------|--------------|----------|----------------------------|
| go-ahead, then `NO [OVERQUOTA] Mailbox is full` | `RefusedAppend` | `Mailbox is full` | the next upload returned on the same connection |
| `NO [TOOBIG] …` instead of the go-ahead | `RefusedAppend` | the text; **the message's text was not sent** | the same |
| go-ahead, then `BAD …` | `RefusedAppend` | the text | the same |
| go-ahead, then a tagged `FOO bar baz`; a tagged `BYE …` | `RefusedAppend` | none | the same |
| go-ahead, then a `NO` under another tag | `RefusedAppend` | the text | the same |
| go-ahead, then a line that is no IMAP (`Hello there`) | `RefusedAppend` (the parser takes the first word for a tag) | none | the same |
| a bare `NO`; `NO [ALERT] …`; `NO [A] [B] text {5} "q" (p)` | `RefusedAppend` | none; the text (and the same as the alert text); `[B] text {5} "q" (p)` | the same |
| an untagged `BYE` and a close; a close after the text; a close instead of the go-ahead | `MessagingException("IO Error")` | — | reopened |
| a bare word without a line's rest; a `NO` with an unfinished bracket | `MessagingException("IO Error")` when the server gave up | — | reopened on a new connection |
| an untagged `NO`, then `OK` | returned normally | — | — |

- **Only a tagged line that is not `OK` reaches the throw.** A closed connection and an untagged `BYE` do not. A close by the app therefore cannot make a refusal, as the plan says of its check in the catch.
- **The refused go-ahead** (BUG-051's path) keeps the connection in step: the next upload on the same folder was stored.
- **The same 22 replies on the class files of the last build** gave the plain `NegativeImapResponseException` wherever the planned files gave the subtype, and the same outcome, the same count of texts received and the same count of connections in every case.

**Read: who else sees the type.** The base class is caught in ten places of the library (`ImapConnection.java`, six; `ImapFolder.java`, four), none of them around `appendMessages`. The app has one caller of the library's `appendMessages` (`K9MailTransport.java:202`) and, as planned, one catch, before the catch of `MessagingException`. The restore never appends. The message, the alert text and the "permanent failure" flag are as before; the nested class has a serial id of its own and one more `String`. Nothing serialises these exceptions.

**Two things the run showed that are not this story's** (the plan's edit of `ImapFolder.java` is the throw statement alone; both are the same on the class files of the last build): a tagged `OK` that comes **instead of the go-ahead** is taken for the confirmation although the text was never sent, and a second go-ahead makes the library send the text twice (O-2).

## 7. The marks (area 7)

Read.

- **Written** with `commit()` on the worker's thread, inside the record's lock, after the upload has thrown. **Read** once, in `backUpAtItsTurn`, after the wait for the turn. No second process: the manifest names none.
- **Reset or an account removal during a refused run** removes the mark that the run has written. The run's own result is unchanged. The next quiet backup then takes the refusal for new and makes its four quick retries. Harmless.
- **Android's restore** happens before the app's first start; nothing races it.
- **A stale mark** costs the quick retries of one first refusal and nothing else (the plan's R6). A kind that is switched off keeps its mark; so does a kind the limit never reaches.
- **Other readers of the keys.** The preference code has no `getAll()` and no prefix search (searched: `getAll()`, no hit; `startsWith(` under `app/src/main/java`, five hits in three files: a certificate dialog, an MMS part and a restore's temporary files). The settings screens look keys up by their exact names; `backup_refused_SMS` meets none (`backup_sms`, `backup_mms`, `backup_calllog` and five keys beginning `backup_calllog_` or `backup_contact_` exist).

## 8. BUG-057's part (area 8)

Read.

- **The second `openFolder` sends nothing.** The adapter returns the folder it has for the kind (`K9MailTransport.java:440-450`), in a new handle object. It can throw only where the first call would. The library's `appendMessages` then sends its `NOOP` as before.
- **The first `openFolder` can last long.** After a `CREATE` the adapter tries the `SELECT` up to six times with waits of 23 s in sum (`K9MailTransport.java:589-680`). Reasoned: a cancel in there is answered by the close after the grace; the next try then fails at once, its failure is not one of the two "not ready yet" answers, and the run ends as a cancellation at the catch that receives it. A wait that has begun is slept out first (8 s at most). That is BUG-049's matter and not changed by the new check.
- **The grace reasoning.** A cancel before the check begins no upload; a cancel after it has the 2 s for the upload and its confirmation, as before. The check adds no call outside `closingTransport`.
- **C1 fails for the right reason only.** The gate stands in the first `openFolder` of the run. Without the check (the state `fixed`, and injection MB-1) the seam uploads after the gate opens, and the count of uploads is 1. With it nothing stands between the gate and the check. `gate.awaitReached()` shows that the run was inside `openFolder` when it was cancelled.
- **The tests of `HungConnectionTest`** cancel when the server has the text of an upload, which is after the check (`HungConnectionTest.kt:116-122`, `:151-152`, `:179-180`). They are not touched by it.

## 9. Tests that could pass for the wrong reason or flake (area 9)

The five I trust least, read line by line with their fixtures.

| Test | Read | Judged |
|------|------|--------|
| S2 `refusedBackupWithoutWords…` (the first test of the class in a new process, by JUnit's order) and S5 `realRefusedManualBackup…` (the third; the first with the real worker) | `waitForTheEnd` waits `TURN_LIMIT_MS`, 10 s. The class it is modelled on waits three times that since its code review | **S-1** |
| S5, "after one attempt" | The test library does not start a work whose backoff has not run out (`TestScheduler.schedule`, read), so a worker that asked for a retry never ends in the test, and `transport.offered` would hold more than `[SMS, MMS]` if it ran again | Right reason. Its 10 s of waiting at `stub`, M-1 and M-15 are as planned |
| W13 `refusalThenACancelDuringTheNextKind…` | The double cancels inside its upload and returns. The test library's progress updater returns a finished future, so `setProgress` does not end the run there; the run ends at `endRefused`'s check. Under the real WorkManager it would end at `setProgress` | Right result either way. Injection M-28's expected failure rests on the finished future; read, not run |
| K8c `replyThatCannotBeRead…` | `* 99999999999 EXISTS` after the text throws `NumberFormatException` out of the library, past the adapter; the connection is left out of step and is closed with the transport | A guard that does what the existing test of the same reply does |
| C1 | Section 8 | Sound |

Further:

- **W19** asserts nine states in one test. The first difference stops the build with the others unseen (C-6).
- **K and X** talk to the scripted server on the loopback address. Its scripts are one queue for all connections; the worker uploads one message at a time, so the order is the worker's. A silent connection ends after 30 s. Row D14 answers a blocked loopback.
- **The turn.** K and W run every attempt on the test's thread; S's worker runs on WorkManager's one thread and gives the turn back with its result, a retry included. None can leave it taken.
- **S3 under M-12** throws inside the row's collector. The plan says that it does not predict the text; any failure is taken. Read: the exception ends that collector, so the row keeps its old lines and the test fails at its first line at the latest.

## 10. What the stated limits do not name (area 10)

For an owner with Gmail over IMAP, an app password and no limit per backup:

1. **After a second tap the row still shows the old refusal** until the new backup publishes its first state (S-2).
2. **The row keeps a refusal that an automatic backup has since cured** (O-5).
3. **A line that is no IMAP at all counts as a refusal** of the message, and so does a `NO` under another tag (O-1).
4. **A refused first backup in which every kind was refused leaves no watermark**, so the next tap shows the first-backup dialog again, with "Skip" in it. As today after any failed first backup (O-9).
5. **The whole message is uploaded at every try** (O-8).
6. **The filtered text is also kept for a failed `INCOMING` or `BROADCAST_INTENT` backup**, in WorkManager's database, where nothing shows it (O-7).

## 11. Findings

**Blocker:** none.

### Should

**S-1. The new screen tests wait 10 s; the class they copy waits 30 s, and for a reason that holds here.**

- **The plan's place.** F-7, `waitForTheEnd`: `val end = System.nanoTime() + TURN_LIMIT_MS * 1_000_000`. Section 6, "No test may hang": "The screen (S) | `waitForTheEnd`: `TURN_LIMIT_MS`, 10 s". The tool's `NEVER_ENDS = ('the refused backup has ended within 10000 ms',)`.
- **Why.** `FinishedRunScreenTest.waitUntil` waits `3 * TURN_LIMIT_MS` "because the first test of a process also loads the worker's classes in here" (`FinishedRunScreenTest.kt:220-226`); BUG-045's code review asked for it (its S-1: "the 10 s limit is tight on a slow machine"). From the result files of BUG-049's four whole-suite runs, the class took 14.3, 16.2, 21.7 and 25.1 s; in the same runs a class whose first test only starts Robolectric and the mocking library took 8.5, 9.3, 13.5 and 15.1 s (the comparison BUG-045's code review made); the model class's eight later tests take about 1.3 s together (BUG-045's class run). **That leaves about 4.4, 5.6, 6.9 and 8.7 s inside the first test's wait** (read and reckoned, not run).
- **How near that comes here.** JUnit's order puts S2 first and S5 third (reckoned by the rule JUnit 4 uses; the same rule gives the order BUG-045's class run shows for the model class). So the first wait of the process is S2's, with a stand-in worker, and the real worker's classes load in S5's. Each is a part of the model class's first wait, not all of it. A wait that runs out is a stop by rows D2 or D4, with no repeat; its text ("… has ended within 10000 ms") is not among those row D11 lists.
- **The amendment.** `waitForTheEnd` waits `3 * TURN_LIMIT_MS`, with that figure in its message and its comment; `NEVER_ENDS` asks for `30000 ms`; section 6's table and its note on S5 say 30 s (at `stub`, M-1 and M-15); row D11 names "has ended within"; the blob of F-7 and the states built on it are taken again from a clone.

**S-2. Say in the QA words for AC-7 what the row shows after a second tap.**

- **The plan's place.** Section 13, item 10: "Whether its first look can show the old result and end the observation … was not examined." Section 8, the words for AC-7. Section 3.6 has no row for it.
- **Why.** The story tells the owner "You can tap 'Backup' again." Section 4 above: the old result cannot be taken for the new run's, but the old sentence, with the server's old words, stays on the row until the new run publishes its first state, and the button says "Backup" meanwhile.
- **The amendment.** One row in 3.6 and one sentence in section 8's words for AC-7: "After a second tap the row keeps the earlier refusal's sentence until the new backup publishes its first state; the first work the screen can see is the new one (read in WorkManager 2.9.1's class files by the depth check, not run)." Item 10 of section 13 then says what was read and that nobody ran it. Section 13, items 6 and 9, and the list "Only read, compiled or run outside the app" in section 8 can cite section 3 above in the same way.

### Could

**C-1. A rotation: the reason given does not run in the app.** Section 3.6: "the row saves and restores its two texts (`Row:186-192`, read; not run)". The status row has no key in `preferences.xml` (`:4-14`), and a preference without a key is neither asked for its state nor given it back (read: `Preference.dispatchSaveInstanceState` begins with `hasKey()`). What holds is the first half of the sentence: the repository keeps the error state, and the new row draws it when it binds, because an error state is not filtered out. The outcome the plan states is right. The amendment: drop the second half, or say "the row is drawn again from the repository's state".

**C-2. "Without a read".** Section 14, Performance: "The rows of a held-back kind are stepped over without a read"; section 3.1: "passed over unread". Section 2 above: no column is read, but the cursor fetches its windows. Say "no row is converted; the cursor is moved through them".

**C-3. The quotation marks.** Section 3.4 and R8: a reply made to look like the app's words "stands inside the quotation marks of the app's sentence". It can close them itself (section 5). Say so in R8; nothing to build.

**C-4. A test of the second tap.** If the plan is amended for S-1: one more test in S that starts a second backup on the same WorkManager and the same view model after a refused one and asserts the row at its end. It would turn S-2's reading into a run. It adds a test to every count of the plan, so it is the planner's to weigh; the later story on the screen (PO-P) can take it instead.

**C-5. The cost for each schedule.** The story computes the 2-hour schedule. The table of section 3 has the other four and the logins; the log may cite it as reckoned.

**C-6. W19 is nine checks in one test.** A difference in the first leaves eight unseen at a stop. Nothing to change before the build; if it stops there, the report should name the line.

**C-7. Two small things of the text.** A reply that is only the account's name is shown as `“…”`; a cut after a space leaves a space before the "…". Both are within AC-5 as written.

### Observations

- **O-1.** Every tagged line that is not `OK` is a refusal: also a line that is no IMAP, a `NO` under another tag and a tagged `BYE` (run). The story's Term says so by pointing at the code; the kind's folder is not used again, so a connection out of step does no harm.
- **O-2 (outside this story; for BUG-051's accepted limit "the tag is not compared").** A tagged `OK` instead of the go-ahead counts as stored although the text was never sent; a second go-ahead sends the text twice (run, on the planned files and on the last build's). A server that keeps to the protocol does neither.
- **O-3.** A reply's line is read whole, whatever its length, and its text stands twice in the library's exception (run: 200,000 units). As at HEAD.
- **O-4.** The skip relies on `moveToNext()` moving; section 2. Reasoned, no finding.
- **O-5.** The row is not told of automatic backups, so a refusal stays on it after it is cured. As today's "Error".
- **O-6.** After a second pass has begun, `BackupAttempt.refused` holds only what that pass noted; the first pass's mark stays. The plan's trace says so; story U-089 should read it with that in mind.
- **O-7.** The filtered text is stored for failed quiet one-time backups too (section 5).
- **O-8.** The cost in bytes (section 3).
- **O-9.** The first-backup dialog after a first backup that stored nothing (section 10).

## 12. What rests on what

| Statement | Basis |
|-----------|-------|
| The tool applies at `44c94c51`; the blobs | run: the plan's tool in a clone |
| No order of events breaks an invariant; the uploads of a persistent refusal | run: a model written from the plan's code. It is my reading of that code in another language; it shows the logic, not the app |
| The filter; the data's size | run: the plan's own Java file; the serialisation reckoned as `Data` does it (read), not with `Data` itself. The plan's probe 2 ran `Data` and has the same figures |
| Which replies give the new type; the connection after a refusal; the logins of a run | run: the planned library files, unencrypted, against my own scripted server |
| WorkManager's handling of results, attempts, policies and the first query after an enqueue | read: class files of 2.9.1 |
| The second tap; a rotation; a process death | read: the app's code and those class files. Run by nobody |
| The times of the screen tests | read: evidence files of BUG-045 and BUG-049, reckoned |
| What a cursor over another process costs; that a dead provider ends the app; the size of an MMS; the pruning threshold of one day | general knowledge |

## Not verified

- No test of the app has run. The red labels, the 41 expected failing sets and the coverage figures of the plan are derived by its author; I checked the failing sets only where an area led me to them (W13 under M-28, S5 at `stub`, S3 under M-12, X8 and K8d against the folder's opening).
- Nothing on Android and nothing under the real WorkManager: the second tap, the rotation, the row's layout with a text of 200 units.
- The model has no conversion, no progress updater and no preferences file; the limit per backup in it is the plain rule of `BulkFetcher`, without the SMS look-back.
- The library run was unencrypted and with `LOGIN`; no XOAUTH2 login, no real mail server. What Gmail answers when it refuses an `APPEND`, and in which words, is unknown to me.
- `MainSettings.java` (who calls `clearLastSyncData()`), `ImapStore.decodeUri` and the restore worker were not read; what the plan says of them is the plan's.
- The contracts as CR-025 amended them were read in the parts the areas needed (CNTR-MODERNIZATION-006's error state, CNTR-MODERNIZATION-007's accepted limits), not in full; that is the other two gates' work.
- The injections were not applied by me.
- Whether a sixth screen test (C-4) fits the test library's first query as it fits the real one's: the test library's database allows queries on the calling thread, which I did not follow.

## Phase Completion Report
---
story_id: "U-088"
phase: "plan-gate/expert-depth-check"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-088/expert-depth-check.md"
errors: []
notes: "PASS with recommendations: 0 Blocker, 2 Should, 7 Could, 9 Observation. Run outside the app: the plan's tool in a clone of 44c94c51 (all blobs as stated); a model of the planned loop over 218,664 attempts in every order of events, no invariant broken, a success after a written mark only by the second pass the contract names; the planned filter on every code point and on hostile texts, 698 bytes of data at most; the planned library files against a scripted server, 22 replies, only a tagged reply that is not OK gives the new type, three logins for a run's first folder and one for each further folder. Read: the scheduler, the trigger worker and WorkManager 2.9.1's class files; the plan's table of 3.2 and SC-5 are right; a second tap cannot show the old result as the new one, but the old sentence stays until the new run's first state. S-1: the new screen tests wait 10 s where their model waits 30 s since BUG-045's code review (estimated 4.4 to 8.7 s inside the model's first wait). S-2: one sentence for AC-7's QA words on the second tap. No test of the app was run by this gate."
---
