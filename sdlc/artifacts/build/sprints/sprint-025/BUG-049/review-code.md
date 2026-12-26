---
artifact_type: review-code
story_id: "BUG-049"
verdict: "PASS"
agent: "Code Reviewer"
timestamp: "2026-12-26T03:26:38Z"
blockers: 0
warnings: 5
---

# Code Review: BUG-049

## Verdict: PASS

No blocker. The code in the tree does what the two contracts' rules say as they now read (CNTR-MODERNIZATION-004 v7, Rule 9 and Error Handling; CNTR-MODERNIZATION-007 v4, `close()`, Rule 6, Rule 7), and no more than rulings 208 to 218 accept. I found no path through the helper on which a transport stays open after the work has returned, on which something is recorded without a normal return of the upload, or on which the helper changes the run's result. Five warnings are for the log, the close and later items; the notes are below them.

**Basis.** Working tree on `4d612040`, uncommitted. I read the eight changed files and the new test class as they stand, their callers and callees, the fixtures the tests use, the implementation log, the findings of the depth check, Rule 7 in full and Rule 9 and the design documents in the places that name this item. I traced by hand. **I ran no build, no test and no probe.** Computed myself: the nine blobs and the eight numstat pairs (equal to the log's), the plan's blob (`eb67d59e…`), the `@Test` count (1106 at HEAD, 10 in the new file, 1116).

Short names below: "helper" is `closingTransport` in `app/src/main/java/com/zegoggles/smssync/service/WorkerCancellation.kt`; "worker" is `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt`; "connection" and "store" are `ImapConnection.java` and `ImapStore.java` under `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/`; "adapter" is `app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java`; "test class" is `app/src/test/java/com/zegoggles/smssync/mail/transport/HungConnectionTest.kt`; "log" is `sdlc/artifacts/build/sprints/sprint-025/BUG-049/implementation-log.md`.

| Aspect | Status |
|--------|--------|
| Contract compliance | Conforms. The port's `close()` is a default that does nothing (`MailTransport.java:151`), the adapter overrides it (`K9MailTransport.java:285`), the helper is the one caller. Rule 6's lines are not in the diff. DES-MODERNIZATION-005 and DES-MODERNIZATION-009 say the same as the code where they name this item |
| Test coverage | Eight tests fail on the old code for the reasons their names give (`evidence/I1-red.txt`: 8 of 10), two are guards, and both guards were seen failing under an injection. No test passes vacuously on the fixed code. Every wait is bounded |
| Code quality | Good. 61 lines in the helper's file, no scope opened around the work, no new lock. One test-only public method in the vendored library and one method no input reaches, both by ruling |

## Findings

### Blockers

None.

### Warnings

- **W-1. A Kotlin class that delegates the port with `by` does not forward `close()`.** `MailTransport.java:151`. `close()` is a Java default method. Kotlin's class delegation generates forwarding members for the abstract members of a Java interface only, so a class `X(inner) : MailTransport by inner` answers `close()` with the interface's default, which does nothing: the inner transport stays open at the end of a run and, worse, a cancelled run is not ended. The three doubles of the test class override `close()` by hand (`HungConnectionTest.kt:416`, `:440`, `:473`), which is why they work. No production class delegates the port today (searched `app/src/main` for `MailTransport by`: none). The javadoc says "One that makes connections must override it" and does not name this case, which makes no connection of its own. **Evidence:** read; the compiler's behaviour is from my knowledge of Kotlin, not from a compile here: **not confirmed by a run.** **What I would do:** one sentence in the port's javadoc ("a class that wraps another transport must override this and pass it on; Kotlin's `by` does not") and a hand-over to story U-088 and story U-089, which are the next to touch the worker's use of the port. — Classification: defer-justified — a new javadoc sentence and a hand-over, not a correction of a provably dangling reference, and nothing in production delegates the port today.

- **W-2. The claim lines of the log's Runtime Claims are wider than their probes, and "met" in the AC-1 sentence covers cases no run of the app has.** Log, "Runtime Claims", claims 1 to 4, and "Acceptance Criteria", the AC-1 sentence. The section's lead says "Not reproduced by any probe: TLS, Android's sockets, the real WorkManager", and list 1 says "all on an unencrypted loopback connection"; the claim lines themselves do not ("a backup cancelled while its thread waits in a socket read gives its turn back within 5 s"). The AC-1 sentence begins "met for a run whose thread waits in a read or in a TLS handshake, or in a write on an unencrypted connection" and is shown by a test of the app for the first of the three, on an unencrypted connection; the rest is "seen in the planner's probe, outside the app". The app's only real configuration, a TLS connection on Android cancelled by the real WorkManager, is shown by nothing yet. The probes are adequate for the claims as the section scopes them (real worker, adapter, library, threads and sockets; each seen failing), so this is no blocker, and the gap is ruled (rulings 209, 210, 213 (5), 217 (3)). **What I would do:** at the close, add "on an unencrypted connection" to claim lines 1 to 4, and write the outcome of device step 5b into the AC-1 statement: until that step shows a cut, "a close ends a read on Android's TLS socket" is **UNVERIFIED, disclosed**. — Classification: defer-justified — the scope is stated in the same section and ruled; the missing evidence is the orchestrator's device step, which comes after the reviews.

- **W-3. The existing test that failed once: ruling 218's reading is right; the cure is in the test.** `app/src/test/java/com/zegoggles/smssync/preferences/AuthPreferencesTest.java:892-936`, with `:33-48`; `app/src/main/java/com/zegoggles/smssync/App.java:200-216`; `app/src/main/java/com/zegoggles/smssync/preferences/CredentialMigrationGate.java:123-130` and `:179-182`. Judgement and cure in the section "The one failed existing test" below. To the new test-debt record of ruling 218 (5). — Classification: defer-justified — a timing fault of an existing test outside the changed files, with a record already ruled for it.

- **W-4. Two ways in which the helper can end the app's process, both outside `closeQuietly`.** `WorkerCancellation.kt:95-97` and `:108-110`. (a) The completion handler starts a thread. If the thread cannot be started (`OutOfMemoryError` from `Thread.start()` when the process is out of threads), the handler throws. A handler of `invokeOnCompletion` must not throw; kotlinx-coroutines wraps what it throws and hands it to the parent coroutine's handling of uncaught exceptions, which ends an Android app. On that path the call in flight is also not ended, so the turn stays as before the fix until the process ends. (b) `workEnded.await` on the closing thread stands outside the `runCatching`; an interrupt of that thread ends the app (the depth check's C-1; nobody interrupts it today). The comment at `:112` says "must not end the app" for the close only. **Evidence:** read; (a) is reasoned from the library's contract for completion handlers, **not run.** **What I would do:** when the helper is next touched, start the thread inside a `runCatching` that logs, and put the wait inside the one that holds the close. To the bug record of the close for the watchdog (rulings 208, SC-2, and 210), which rewrites this helper's neighbourhood. — Classification: defer-justified — both need a state (thread exhaustion, an interrupt nobody sends) whose handling cannot be judged without running it.

- **W-5. One kind of answer that can rightly take more than 300 s is not in the contract's reckoning: an answer the server is still working on while it sends progress lines.** `ImapConnection.java:842-846` (`failIfLate`); CNTR-MODERNIZATION-007, Rule 7, "The time limits of a call" ("the largest answer is the list of a very large folder in a restore"). The reckoning is by size. Before this change a server that sent an untagged line before each 120 s was up could take as long as it liked; some servers send such lines during a long search on purpose. Two commands of the app are searches: the restore's list (`K9MailTransport.java:760-769`), and, in a backup, the search for the new message's id after the final `OK` when the server names no id (`ImapFolder.java:1231`, `:1274`). In the second case the server has stored the message, the call throws at the limit, nothing is recorded, and the next backup uploads the message again and meets the same search: one more copy at each run. A server that answers the upload with `APPENDUID` never runs that search. **Evidence:** read; **run by nobody**; whether the owner's server searches after an upload I do not know. **What I would do:** a clause in Rule 7 with the close-out's dated addition (ruling 216), and a line in the restore's bug record (ruling 208, SC-6) and in the second-copy record (ruling 217 (2)). — Classification: defer-justified — a contract clause and two record lines about a server behaviour that only a run against such a server could show.

### Observations

- **O-1. The 300 s and the 420 s are of running time.** `ImapConnection.java:803` and `:843` use `System.nanoTime()`, which on Android does not advance while the phone is in deep sleep; the socket's 120 s behave the same. While a run holds a wake lock that is wall time. For a thread that stays behind after a stop by the system it is not. The depth check's C-2 says this for the 2 s and the 5 s; the same clause covers the answer limit. — Classification: defer-justified — a clause for the contracts if they are opened again, as C-2 already asks.

- **O-2. The second guard's name and comment say "in time" where the final reply comes 6 s after the app's last byte under a limit of 4.5 s.** `HungConnectionTest.kt:271-283`. The text is sent at about 3 s, the untagged line comes at 6 s, the final reply at 9 s. The reply is not cut because its read began at 6 s, before 7.5 s: the test shows "a read that has begun is not cut off" as much as "a write restarts the clock". By Rule 7's own definition every read began in time, so nothing is untrue; "each inside the limit of 4.5 s" is true of each wait, not of the answer. The contract's "does not cut off an answer that comes in time (with the limit set to 4.5 s)" reads the same way. — Classification: defer-justified — a rewording of a true but favourable sentence, not a dangling reference.

- **O-3. In `closedTransport_makesNoNewConnection_andItsCallsFailAtOnce` the wait of 500 ms is the only thing that catches a connection made in spite of the close.** `HungConnectionTest.kt:235-236`. Under injection M-15 the call still fails with the expected text, and only "1 new" tells. The server counts a connection when its accept thread has run; on a stalled machine that can be later than 500 ms, and the test would then pass with the fault in. It cannot fail falsely. — Classification: defer-justified — whether the wait is too short is a question of machine timing.

- **O-4. List 1 of the log is headed "all on an unencrypted loopback connection", and two of its items use doubles and no connection.** Log, "The Three Lists", list 1: "The second transport after a refused login" and "That the close at the end comes at all for a second transport". CNTR-MODERNIZATION-007 says it rightly ("Shown with transport doubles, not with the library"). Also: claim 2's design says the server confirms "500 ms after the cancel"; it is 500 ms after the server has the text, so at most that after the cancel. And "that the upload's time does not count against the limit (M-12)" is shown for a wait before the go-ahead, with an upload that takes no time. — Classification: defer-justified — three wordings of the log that say slightly more than the tests, none of them a reference to a symbol that is gone.

- **O-5. Missing from list 3 of the log** ("only read"): a thread that cannot be started (W-4); the clock of the answer limit (O-1); a run that enters the helper already cancelled (the depth check ran it in its model; no test of the app does: every test cancels after the upload has begun); that Kotlin's `by` does not forward `close()` (W-1). — Classification: defer-justified — additions to a list of the log, for the close.

- **O-6. A transport cannot be used again after a run.** The store's flag is never set back (`ImapStore.java:69`, `:407`), by design. Production makes a new transport for each run and for the second pass (`BackupWorker.kt:202`, `:522`). The KDoc of `TestableBackupWorkerFactoryWithTransport` (`BackupWorker.kt:683`) says "each doWork call receives the same transport instance": true for a mock or a double, but a real adapter handed to two runs fails its second with "The connection was closed by the app". — Classification: defer-justified — the comment is not false for the doubles it is used with.

- **O-7. `retryCursors` is never closed.** `BackupWorker.kt:527-535`. The cursors of the second pass after a refused login are closed by nobody; the `finally` at `:332-334` closes the first pass's only. As at HEAD, not from this change, on lines this change touches. To story U-088, which changes the same loop. — Classification: defer-justified — a resource leak of earlier code whose cure is a change of behaviour outside this item.

- **O-8. Two members of the vendored library that production never reaches.** `ImapStore.setAnswerTimeout` (`ImapStore.java:422`) is public and called by the tests only, by name; with it goes the branch "0 or below: no limit". `AnswerInput.skip` (`ImapConnection.java:828-840`) is reached by no input the log could find (ruling 213 (6) asked for it). Both are listed in `NOTICE`. For IC-1: without them the change would be about 25 lines smaller and the tests could not set the limit. I accept both. — Classification: defer-justified — kept by ruling; whether code is dead needs the call graph, not the diff.

- **O-9. `closeQuietly` also swallows an `Error`.** `WorkerCancellation.kt:113-115`. `runCatching` catches every `Throwable`; an `OutOfMemoryError` inside a close would be logged as a warning and the run would go on. — Classification: defer-justified — a matter of taste about `Error`s that no reading of the diff settles.

- **O-10. For story U-073.** I found nothing in the helper that relies on behaviour I know to change: `Job(parent)`, `CoroutineContext.job` and `invokeOnCompletion` with its default are stable API. The helper does rely on three properties that the depth check modelled with kotlinx-coroutines 1.7.3 and that U-073 should run again on the new versions: a child `Job` is cancelled in the call that cancels its parent; a `Job` without a body completes at once when cancelled, so the handler runs there; the thread that cancels is one that may not wait. Tests 1 to 3 of the test class cancel through `Job.cancel()` and so prove the first two again after the upgrade; they do not go through WorkManager's stop, whose thread changes with WorkManager 2.10 and later (**from memory, not read here**). — Classification: defer-justified — a check list for a later story about library versions that are not in the tree.

## What I Checked, by the Brief's Eight Points

### 1. Correctness against the criteria and the contracts

**The helper, path by path** (`WorkerCancellation.kt:92-105`):

| Path | What closes, and where | What the worker returns |
|------|------------------------|-------------------------|
| Normal end | The `finally`: latch, `complete()` (the handler sees no cause and starts nothing), close on the run's thread, inside the turn | The work's `Result`, unchanged |
| The work throws, job active | The same `finally`; `closeQuietly` cannot replace the exception | `MailException`: retry or the cap (`BackupWorker.kt:323-328`); in the second pass `failure(auth_error_after_refresh)` (`:539-543`); anything else as `doWork` maps it |
| Cancelled before entry | The child job is born cancelled; the handler runs inside `invokeOnCompletion`, on the run's own thread, and starts the closing thread; the work starts all the same (the helper asks nothing itself) and ends at its first check; the closing thread then closes nothing | A cancellation, by `doWork`'s catch (`:160-161`) |
| Cancelled, the work ends inside the grace | Nothing is cut; the closing thread wakes at the latch and closes nothing; the `finally` closes once | A cancellation at the loop's next check, or the work's own `Result` if no check was left (WorkManager does not apply it) |
| Cancelled, the work has not ended after 2 s | The closing thread closes; the call in flight throws; the `finally` closes again, which does nothing | `MailException` at `:326` or `:541`, `rethrowIfCancelled` throws the job's cancellation, `doWork` writes "run cancelled" |
| The close throws | The adapter's does not (`ImapStore.java:412-418` catches per connection; `IOUtils.closeQuietly` takes the I/O errors). Another implementation's is caught and logged at both places | Unchanged |
| The thread cannot be started | W-4 | W-4 |

- **The child job** is completed on every path that returns from the work (`:102`), is cancelled with its parent otherwise, never fails, and so cannot hold the worker's coroutine open, cancel it, or change what it throws. It is left behind only where the work never returns, and there the coroutine does not end either.
- **A `MailException` that no close caused, in a cancelled job,** ends the run as a cancellation and is written once at warning level with its stack (`:54`): ruling 208, SC-5. The typed catches before it keep their mapping in a cancelled run, as the contract says: `XOAuth2FailedException` (`BackupWorker.kt:316`) still starts a token refresh, `RequiresLoginException` (`:319`) still returns `auth_failed`. I checked that a close cannot itself cause either: the I/O error of an aborted connection passes `handleXOAuth`'s catch, which takes a `MessagingException` only (`ImapConnection.java:410`), and no login path turns an I/O error into an authentication failure.
- **`doWork`'s own `catch (MailException)`** (`:156-159`) has no `rethrowIfCancelled`. Only two things reach it: a failed `mailTransportFactory.create()` and "No backup types enabled" (`:565`), both before a transport is used. That is the contract's "two of three catch sites".
- **Rule 6 is untouched.** `appendBatchAndUpdateWatermark` (`:463-494`) is not in the diff; `setMaxSyncedDateAfterAppend` (`:485`) is still the first statement after `appendMessages` (`:477`), and nothing between them suspends or uses the transport.
- **`abortConnections()` and `abort()`.** The store's flag and the connection's flag and socket are volatile. The store sets its flag before it copies the set, and `createImapConnection()` adds before it reads the flag, so a connection made at that moment is in the copy or aborts itself (`ImapStore.java:385-396`, `:406-411`). `abort()` sets the flag before it reads the socket, and `open()` writes the socket before it reads the flag (`ImapConnection.java:124-125`, `:783-786`), so one of the two sees the other; the `finally` of `open()` then closes what `connect()` returned. The set is read and written under its own monitor only, which no other lock of the store is nested with. A connection handed back after an abort is not pooled (`isConnected()` is false once the socket is closed); if the abort falls just after that check, the pooled one fails at its `NOOP` and is dropped. After STARTTLS the field is replaced (`:326`): an abort that read the old socket closes it under the TLS layer, which fails too.
- **`failIfAborted()`** throws a plain `IOException` with a fixed text. Through `sendCommand` (`:694-716`) the library closes the connection and turns it into its checked exception; the adapter turns that into `MailException` (`K9MailTransport.java:163-168` and the like); `checkSettings` wraps it as "Unable to connect" with the cause kept, which is what the tests read.
- **The stream wrappers** (`ImapConnection.java:810-866`). The clock starts anew when the streams are set up (connect, STARTTLS, compression) and after each write that has returned from the socket's stream; a write that throws starts nothing. `read()` returning -1 passes through. `available`, `mark`, `reset` and `close` are the filter's own and ask nothing, which is right for `close`. `skip` loops over the watched read and returns what it skipped, 0 for a count of 0 or below. A limit of 0 or below is no limit. The arithmetic is safe: an `int` times a `long`, and the comparison is by difference. The exception is the class the read limit already throws. The clock: O-1.

### 2. Code paths the change does not mean to touch

- **A restore** (`RestoreWorker.kt`): it gets the answer limit and never a close. Nothing else differs: the store's flag is never set, the weak set holds only live connections, and each read and write costs one clock reading more. It restores SMS and call log only (`:160-161`), so no message body is large. What can exceed the limit: point 4.
- **`checkSettings` from the settings screen:** there is no such call. The port's `checkSettings` has two callers, `BackupWorker.kt:374` and `RestoreWorker.kt:227`; `BackupImapStore` is used for its two static validators only.
- **The token refresh and the second pass:** the second helper stands inside the first; a cancel starts one closing thread for each. Nothing uses the second transport after its helper has returned, and the first transport's failed connection was closed by the library.
- **Skip:** `backUp` now runs `executeSkip` inside the helper; the close finds no connection and does nothing.
- **No enabled type:** the exception comes before the helper (`:203`); the transport made no connection and is not closed. As before.
- **A normal end:** nothing is closed early. The calendar sync (`:403-405`) and `closeFolders()` (`:436`) are inside the work; `closeFolders()` sends nothing (`ImapFolder.java:213-231`). New at the end: the pooled connections are closed without a `LOGOUT`, after the last `OK`. I see nothing that waits there on an idle connection; on TLS that rests on the probes, not on a run of the app.

### 3. Threads and resources

One daemon thread for each helper a cancelled run is in, two at most. It holds the transport and the latch. It ends at the latch, or after the close, or stays in a close that waits (known gap 1: one thread and one socket for each such cancel, stated). The latch lives in the helper's frame. On the paths the change touches every socket is closed; the streams of an aborted connection that the library drops without its own `close()` are not closed, but they hold nothing beyond the socket.

### 4. The vendored library (IC-1)

The change is close to the smallest that does both parts; O-8 names the two members one could argue about. `NOTICE` lists it truly: I compared each of its sentences with the code. For a caller that never aborts and sets no limit, the one change is the limit of 300 s on every connection. What can rightly exceed it:

| Operation | When | What happens |
|-----------|------|--------------|
| The restore's list of ids (`UID SEARCH`) | Its transfer takes more than 300 s (a very large folder over a very slow link), or the server works on it for longer and sends progress lines meanwhile (W-5) | `MailException`; the restore is tried again and fails at each attempt |
| A backup's search for the new message's id, on a server that names no id in its `OK` | The server works on it for more than 300 s and sends progress lines (W-5) | The upload's call throws after the message is stored; nothing is recorded; one more copy at each run |
| The IDLE of `ImapFolderPusher` | Always | Cut off; the app does not use it (no caller of `getPusher`), and `NOTICE` says so |
| Everything else the app asks | No answer is more than a few lines: the go-ahead, the final reply, `STATUS`, `SELECT`, `NOOP`, the special-folder list, the dates of 100 messages, one SMS or call-log body | Not exceeded |

An upload is not an answer: each buffer the app sends starts the 300 s anew. An idle pooled connection is not cut either: every use begins with a write.

### 5. The tests

- **Do the eight prove their names?** Yes, with O-2 to O-4. Each failed on the old code with the text that names its subject, and each line of the fix has an injection that one of them catches (the log's table of I3).
- **Would any pass with the production change removed?** The two guards, by design; both were seen failing (M-12; M-14 and M-16). No other.
- **Can any hang?** No. A run beside the test is joined for 10 s; the double lets go after 6 s; the trickle ends after 8 s; the server closes a silent connection after 30 s; `@After` closes the server before the rule closes the bench, which releases a run that still waits.
- **Released on every way out?** The server and its sockets in `@After`, also when set-up fails after the server was made; the bench in the rule, also after a failure. The closing threads end by themselves. A transport that a failed assertion leaves unclosed loses its server side in `@After`.
- **Flakiness.** A false failure needs a stall of about 1.5 s (the grace test; the guard, between 6 s and 7.5 s) or 2.5 s (the bound of 5 s against 2.3 to 2.5 s seen). A false pass is possible only at O-3.
- **The existing test that failed once:** below.

### 6. The log's three lists

Nothing is in a wrong list. The additions are O-4 and O-5. On AC-1: W-2. On AC-2 and AC-3 the log claims no more than the evidence gives: both sentences say what is read and what nobody ran.

### 7. Comments, javadocs and names

I compared every new comment with the code and with Rule 7 and Rule 9. I found none that is untrue. Too favourable or incomplete: the port's javadoc (W-1), the comment at `WorkerCancellation.kt:112` (W-4), the guard's comment (O-2). The message of the limit's exception, "No end of the server's answer within N ms", is thrown when a read would begin later than that, which is close enough.

### 8. Anything else

No signature of an existing function changed; the port gained a default method, the store two public methods and a constant. No new log line carries message content, an address or a server's text: the three new lines are fixed texts with an exception attached. O-7 to O-10 are the rest.

## The One Failed Existing Test

**Ruling 218's reading is right.** I read the test, `App.onCreate()` and the gate.

- `App.onCreate()` prepares the process-wide gate and hands the migration to a thread of its own, which calls `signalComplete()` in a `finally` (`App.java:200-216`). Robolectric runs this before each test method.
- The test class resets the gate in `@Before` (`AuthPreferencesTest.java:42`). Nothing waits for the app's thread first.
- `signalComplete()` sets the flag `migrationComplete` and counts down whatever latch is there at that moment (`CredentialMigrationGate.java:123-130`). If the app's thread gets there after the test's reset, the flag is true again; the test's reader thread then passes `awaitIfNeeded()` at its first line (`:145-147`) and reads the store before the test's own migration has run: "expected the migrated token, read nothing".
- Without that late signal the test is deterministic: the reader waits on the latch, and the count-down comes after the migration. So the late signal is the only way to this failure that I can find.

**Can this change widen the window?** Not through code: none of the eight changed files is on the path of the app's start-up migration or of the gate. Indirectly, yes: the suite runs in four processes at once (`build.gradle:27-28`); one more test class moves which classes share a process and when, and the new class keeps real threads busy for about 18 s beside the others. Either can delay the app's thread. One failure in four suite runs cannot tell whether it did.

**The smallest cure, in the test only** (not tried: I ran nothing):

1. One line on the class, and on `CredentialMigrationGateTest`: `@Config(application = android.app.Application.class)`. No `App.onCreate()` then runs for these tests, so no start-up signal exists. The tests use the application as a `Context` only, as far as I read. What stays is the signal of the last test of the class before, in the same process, which can only reach the first test.
2. Or, in `@Before`, before the reset: wait for the start-up signal on a helper thread (`awaitIfNeeded()` does not wait on the main thread, and the test's thread is the main thread), three lines. The same remainder.
3. The whole cure is in production and is not the test's: `signalComplete()` should change the flag only for the latch it was prepared with, so that a signal for a gate that has been reset changes nothing.

The test at `:797` has the same pattern and the same window.

## Review Checklists

### Patterns Verified
- [x] Follows existing code patterns (`rethrowIfCancelled` at the head of a catch, as U-074; fixtures of U-086 and BUG-051 reused)
- [x] Error handling is appropriate (W-4 for the two unguarded places)
- [x] Tests cover new functionality
- [x] No hardcoded values that should be configurable (the grace and the limit are named constants, by rulings 208 and 214)
- [x] No unnecessary complexity

### Integration Verified
- [x] New code is reachable from production entry points: `doWork` → `BackupTurn.take` → `backUpAtItsTurn` → `backUp` (`BackupWorker.kt:217`), and `handleAuthError` (`:533`) → helper → `MailTransport.close()` → `K9MailTransport.close()` (`:285`) → `ImapStore.abortConnections()` (`:406`) → `ImapConnection.abort()` (`:783`). The limit: `createImapConnection()` (`ImapStore.java:388`) → `setAnswerTimeout`; the wrappers from `setUpStreamsAndParser` (`ImapConnection.java:246-251`), called at connect, after STARTTLS and after compression
- [x] Registries/dispatch maps updated: none involved
- [x] Function signatures match at all call sites: none changed
- [x] No dead code introduced, with O-8
- [x] Integration path documented in the log

### Regression Check
- [x] Capabilities Inventory present (modified code, not a replacement)
- [x] Every RETAINED item verified present: `open()` and its `finally` (`ImapConnection.java:106-154`), the read limit (`:238-240`), `close()` (`:646-657`), the pool (`ImapStore.java:350-383`), `rethrowIfCancelled` (`WorkerCancellation.kt:50-59`, not in the diff), the two mappings (`BackupWorker.kt:323-328`, `:539-543`)
- [x] The one INTENTIONALLY changed item (the mapping in a cancelled run) cites ruling 208, SC-5, and the contract
- [x] Nothing deleted

### Contract Verification
- [x] Consumers of the port identified: the backup worker (closes, through the helper), the restore worker (does not, by ruling 208, SC-6), the test doubles (compile with the default)
- [x] Names and shapes agree: `close(): void`, no exception, default does nothing
- [x] No mismatch found

### Runtime Claims Verified
- [x] Inventory read: five claims, none by escape hatch
- [x] Every claim has an embedded probe with raw output named in the evidence folder
- [x] Probe design adequate for the claims as the section scopes them (W-2 for the scope in the claim lines); each probe is falsifiable and was seen failing
- [x] No escape-hatch entry
- [x] Completeness: AC-1 (claims 1, 2, 4), AC-2 (claim 3), AC-3 (claims 2, 5), AC-4 (claim 1) each have an entry; AC-5 and IC-1 are no runtime claims. Read-only; I started no probe
- [x] No probe wrote outside this repository's working tree, by the log's statement and the tool's design
- [x] UNVERIFIED, disclosed (not by escape hatch, by ruling): that a close ends a read or a handshake on Android's TLS sockets; the cancel of the real WorkManager; everything on a device (W-2)

## What I Did Not Examine

- I ran nothing: no build, test, probe, device or network. Every statement about behaviour at run time is from reading, or from the log's evidence where I name it.
- The plan beyond the places I searched in it; the plan review and the contract verification; the depth check beyond its sections 4 to 8. I did not derive the nineteen expected sets again and read the evidence files only at `I1-red.txt` and `I2-suite-first.txt`.
- The tool `evidence/tools/bug049.py`.
- CNTR-MODERNIZATION-004 beyond Rule 9's part on giving the turn back, its changelog and its Error Handling sentences on this item; the two design documents beyond the lines that name this item.
- Android's and Conscrypt's socket code, the sources of kotlinx-coroutines and of WorkManager: what I say of them is from memory and is labelled where it carries a finding.
- The races of the library under a close: the gates ran them, and I only traced the orderings by hand.
- `RestoreWorker.kt` beyond its use of the transport; `ImapFolder.java` beyond `close()`, the upload loop and the id search.
- Security questions as such; the security review has them.
- The changes to the item's record and to `sprint-plan.md`.

## Phase Completion Report
---
story_id: "BUG-049"
phase: "code-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/BUG-049/review-code.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 5
errors: []
notes: "No blocker. W-1: Kotlin's by-delegation does not forward the port's default close() (javadoc sentence; U-088, U-089; not confirmed by a compile). W-2: the Runtime Claims lines and the AC-1 sentence are wider than the probes; TLS on Android is UNVERIFIED, disclosed, until device step 5b. W-3: the failed existing test is a timing fault of that test, ruling 218's reading confirmed by reading; cure in the test. W-4: a failed thread start in the completion handler, or an interrupt of the closing thread, can end the process (watchdog record). W-5: a server that works on a search for more than 300 s while sending progress lines is now cut; after an upload without APPENDUID that leaves a second copy at each run (contract clause; restore and second-copy records; run by nobody). Nothing was run by this review."
---
