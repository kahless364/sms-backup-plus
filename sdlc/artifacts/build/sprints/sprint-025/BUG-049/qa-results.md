---
artifact_type: qa-results
story_id: "BUG-049"
verdict: "PASS"
agent: "QA Analyst"
timestamp: "2026-12-26T03:52:40Z"
ac_total: 6       # AC-1 to AC-5, IC-1
ac_passed: 6      # AC-1 and AC-2 met in part, the rest by rulings 208 to 215; AC-5 in its first part, the close-out waits by its own words; see "How I counted"
ac_failed: 0
tests_run: 1116   # QA's own gate run; the test task was executed (not up to date); result files written by that run
tests_passed: 1114   # 0 failures, 0 errors, 2 skipped, as at the start
---

# QA Validation: BUG-049

## Verdict: PASS

**Neither AC-1 nor AC-2 is met in full, and this record does not report either as fully met.** Each is met in the part that rulings 208 to 215 name, and the rest is a recorded ruling and a stated limit of the two contracts. AC-3, AC-4 and IC-1 are met. AC-5 is met in the part that is due before the close; its six close-out edits wait for the close, as the criterion itself says. My own gate run executed all 1116 tests: 0 failures, 0 errors, 2 skipped. No figure I checked in the evidence is untrue.

**What is not verified, stated here once and again under "Issues Found":** every test of the app runs on unencrypted loopback connections in a unit-test process on a desktop Java runtime. That a close ends a read or a handshake on an encrypted connection is known from probes outside the app only, which I did not repeat. **On Android it has not been seen: the device check produced no cut in five tries (four taps of "Stop").** AC-1 was not seen on Android.

**One case that no ruling of 208 to 218 names** (the security review's S-3; I confirmed it by reading): a run that a close or the answer limit ends can leave an MMS or a call-log entry that is never backed up, through the same-date gap that Rule 6 of CNTR-MODERNIZATION-007 already states and BUG-052 already tracks. It is no failure of AC-3 as worded ("as today's rules say"), but two contract sentences say "a later backup uploads it again" without that clause. It needs a ruling and a clause at the close (Q-1).

**State validated:** the working tree on `4d612040`, uncommitted. The ten blobs equal the plan's table before my run (`git hash-object`), and `git status --short` was the same after it. `plan.md` is `eb67d59e…`, `evidence/tools/bug049.py` is `0c75d813…`. I wrote this file and no other; I staged and committed nothing, ran no injection and no device.

### How I counted

Six criteria. A criterion counts as passed when it is met, or when the part that is not met is a recorded ruling that the item's notes and the decision appendix hold. So AC-1 and AC-2 count as passed **with their exceptions**, which the table names; a reader who counts only criteria met in full gets four of six (AC-3, AC-4, IC-1, and AC-5 as far as it is due). AC-5 counts as passed because the criterion puts its close-out edits at the close; it is not complete until they are applied.

## The Gate Run

One run, from the repository root, in a shell without `MSYS_NO_PATHCONV`, in the foreground (it was not moved to the background):

`./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest --rerun :app:jacocoTestCoverageVerification`

| What | Result |
|------|--------|
| Gradle | `BUILD SUCCESSFUL in 2m 16s`, `exit=0`; 2 minutes 19 seconds by the clock. `74 actionable tasks: 2 executed, 72 up-to-date` |
| Were the tests executed? | **Yes.** `> Task :app:testDebugUnitTest` stands without `UP-TO-DATE`; `> Task :app:jacocoTestCoverageVerification` likewise. Compile and assemble tasks were up to date |
| The XML results, counted with a script of my own | `files=113 tests=1116 failures=0 errors=0 skipped=2`; 1116 test cases |
| Written by this run? | All 113 files have a modification time inside the run's window (the run ended 5 s after they were written) |
| `HungConnectionTest` | 10 cases, each passed; 18.7 s together |
| `AuthPreferencesTest` (ruling 218) | passed; no repeat was needed |
| `@Test` in `app/src/test` | 1116 (1106 at HEAD by `git grep`, 10 in the new class) |
| A repository's refusal | none: no line with 403, 429 or "Could not GET" in the log |
| `git status --short` after the run | unchanged (compared with the copy taken before) |

The ten tests in my run: `cancelledWhileItWaits…` 2.338 s, `cancelledDuringAnUpload…` 0.81 s, `cancelledInTheSecondAttempt…` 2.364 s, `secondAttemptFails…` 0.272 s, `afterABackup_…` 0.454 s, `afterARefusedBackup_…` 0.311 s, `closedTransport…` 0.7 s, `afterClose_…` 0.215 s, `serverThatNeverEnds…` 1.919 s, `answerThatComesInTime…` 9.274 s.

The run printed JaCoCo's note that the execution data of `MainActivity` does not match its class file. That note stands in logs of this project since sprint 001; I did not look into it. The coverage verification passed.

**Blobs before the run** (`git hash-object`, with Git's line-end filter): `ImapConnection.java` `30f38e37…`, `ImapStore.java` `d2b326c4…`, `NOTICE` `84940f38…`, `K9MailTransport.java` `b13fe7a7…`, `MailTransport.java` `6234feb2…`, `BackupWorker.kt` `e0f4b4fa…`, `WorkerCancellation.kt` `0c10fc21…`, `ScriptedImapServer.kt` `ba850354…`, `HungConnectionTest.kt` `f91e8969…`, `BackupTurn.kt` `0e892529…` (not changed): all ten as the plan's section 4. The eight numstat pairs are the plan's: `9 0`, `24 0`, `10 2`, `61 0`, `15 2`, `19 0`, `108 3`, `52 1`. Seven of the files have CRLF line ends in the working copy, so `git hash-object --no-filters` gives other values; the blobs Git will store are the plan's.

## Acceptance Criteria Results

| AC | Status | Evidence |
|----|--------|----------|
| AC-1 | **Met in the part named, not met in the part named, by rulings 208 (SC-8), 209 (4), 210, 213 (3) and 215 (3).** Met and shown by a probe that was seen failing: a run whose thread waits in a read, on an unencrypted loopback connection. Not met: a write blocked on an encrypted connection. Not within the bound: a connect in flight, a host-name lookup, the adapter's pause, a close that waits, a read behind a full send buffer. **Not seen on Android** | Code: `WorkerCancellation.kt:62` (the grace), `:92-105` (the helper), `:96` (the closing thread), `:108-110`; `BackupWorker.kt:217`, `:533` (its two uses), `:326`, `:541` (the cancelled end); `K9MailTransport.java:285-287`; `ImapStore.java:406-419`; `ImapConnection.java:783-786`, `:109`, `:125`. Test: `HungConnectionTest.kt:110-135`: the next backup "waits" (`:120`), the cancelled one ends "cancelled" (`:123`) within 5000 ms (`:124-125`). `evidence/I1-red.txt`: failed after 10.255 s, "still runs". Fails again under M-1, M-6, M-7, M-10 ("still runs") and M-3 ("retry"). Passed in I2 (twice), I4 and my run (2.3 to 2.5 s for the whole test). With a transport double that blocks until it is closed: `HungConnectionTest.kt:172-183`, `:416-434`; M-1, M-4, M-5 |
| AC-2 | **Met in the part named, not met in the part named, by rulings 208 (SC-2), 209 (1) and (2), 211 and 213 (6).** Met and shown by a probe that was seen failing: a server that trickles whole untagged lines, on an unencrypted connection, with the limit set to 1.5 s. Not met "whatever the server sends": a write that is not taken, a read under way on an encrypted or compressed connection, a go-ahead that is repeated. The default of 300 s is read | Code: `ImapStore.java:64` (`ANSWER_TIMEOUT = 300000`), `:70`, `:388`; `ImapConnection.java:247-250` (the two streams), `:810-847` (no read begins after the limit), `:850-866` (each write starts the clock anew). Test: `HungConnectionTest.kt:258-269`: "retry; watermark none; 0 recorded" (`:263-264`), the reason "No end of the server's answer within 1500 ms" (`:265-266`). `evidence/I1-red.txt`: failed after 8.249 s, "the connection ended first". Fails again under M-11 and M-13. The guard `:276-283` fails under M-12 after 6.237 s |
| AC-3 | **Met; shown by probes that were seen failing, for SMS.** For MMS and call log it rests on reading (the same lines record all three kinds; every new test uses SMS). A new limit by rulings 213 (4), 215 (2) and 217 (2): a cancel can now leave a second copy. One recorded gap that the new paths also enter: Q-1 | Code: `BackupWorker.kt:476-485` (untouched: the watermark is written only after the upload has returned), `:326` and `:541` (cancelled end), `:327-328` (retry or the cap for a call the limit ended). Tests: `HungConnectionTest.kt:123` and `:127` ("cancelled"; "watermark none; 0 recorded; on the server []"), `:153-155` and `:163` (an upload confirmed inside the grace is recorded once and not uploaded again), `:263-264`, `:199-200` (the mapping in a run nobody cancelled). `evidence/R-51-5.txt`: with the watermark written before the upload, the three new tests fail with "watermark D+0; 1 recorded". M-3 ("retry"), M-4 ("failure(auth_error_after_refresh)"), M-14 ("watermark none; 0 recorded") |
| AC-4 | **Met; shown by a probe that was seen failing**, for a backup that waits in line behind a cancelled one. For the answer limit the next backup is started after the first has returned, not beside it | `HungConnectionTest.kt:117-120` (the next backup waits), `:128` (it ends "success"), `:130` (it uploads the SMS); `:267-268` (the next backup after the limit takes the SMS). `evidence/R-86-6.txt`: with the turn not given back, "end of the next backup … no result". `BackupTurn.kt:44-55` (not changed) |
| AC-5 | **Met in the part that is due; the close-out waits, by the criterion's own words** | CR-023 and CR-024: `status: implemented`. `CNTR-MODERNIZATION-004-backup-scheduler.md:311` (v7) and `:353` (Rule 9, "Giving the turn back", the accepted limits (1) to (10)); `CNTR-MODERNIZATION-007-mail-transport.md:332` (v4), `:432-673` (Rule 7); story U-086's limit 1, `U-086-backups-wait-for-one-another.md:260`. The six old texts of Z-1 to Z-6 each stand once: the close-out is not applied yet. Details under "CR-023's Close-Out Conditions" |
| IC-1 | **Met; rests on reading and on the diff**, with two members kept by ruling (213 (6); the tests' setter) | `git diff --numstat`: `ImapConnection.java` `108 3`, `ImapStore.java` `52 1`, `NOTICE` `19 0`; nothing else under `k9mail-vendored`; `ImapFolder.java` and `RemoteStore.java` untouched. `k9mail-vendored/NOTICE:27-45` lists both parts under "Changes made since then". For the later move: `CNTR-MODERNIZATION-007-mail-transport.md:598-602` ("A change of the mail library must preserve this rule") and the plan's hand-over (section 12) |

### AC-1, in the words of the plan's section 8 (Amendment A4, blob `eb67d59e…`)

"AC-1: met for a run whose thread waits in a read or in a TLS handshake, or in a write on an unencrypted connection: the turn is free within 5 s of the cancel. The close comes after a grace of 2 s in which the run's work may end by itself, so a cancel does not cut an upload that the server confirms in that time. Shown by tests for a read on an unencrypted loopback connection. Seen in the planner's probe, outside the app: a read and a handshake ended within milliseconds on a connection encrypted from the start (not on one encrypted after STARTTLS), with the desktop Java runtime's TLS and one of the two kinds of socket of Conscrypt's desktop build (the engine kind, which Android 13 to 17 make by default; the kind of Android 7 to 10 was not run). Nothing was run on Android. Not within the 5 s: a connect in flight (its 30 s), a host-name lookup (the resolver's time, then the connect), the adapter's pause after it created a folder (8 s), a close that waits. Not met for a write that is blocked on an encrypted connection: the close does not end it, and the turn stays taken until the write ends by itself or the process ends. Not met within the 5 s for a read on an encrypted connection whose send buffer is full: the close does not end it, and it ends by its own limit of 120 s. What follows depends on the kind of TLS socket: with the engine kind, as far as it was run, the run then ends as a cancellation and the turn is free, and the thread that closes stays with its socket until the operating system gives the connection up; with a TLS whose second close waits behind the first, the run stays in its own close and the turn stays taken; for the kind over the file descriptor (Android 7 to 10) it is not known (seen in probes on desktop TLS, the depth check's and the planner's; not on Android) (Rule 9, limits (1) to (5); rulings 210, 213 and 215)."

**Are these words true of what the tests show?** Yes, where they say "shown by tests": a read on an unencrypted loopback connection, and nothing else. They claim more in their first clause, and I agree with the code review's W-2:

- "Met for … a TLS handshake, or a write on an unencrypted connection" is shown by no test of the app. Both come from the planner's TLS probe outside the app (its cases C and F), which the sentence names for the handshake and does not name for the unencrypted write. I did not repeat any probe.
- "Within 5 s" is asserted by one test for one case. Under no injection is that assertion the one that fails (Q-5): what the evidence holds is that the whole test took 2.3 to 2.5 s in four passing runs and that the run does not end at all when a line of the cure is taken out.
- **"Nothing was run on Android" needs an addition since the device check:** a regression check ran there; two backups ended in "Done" over the owner's encrypted connection; "Stop" was tapped four times in five tries and no call was cut, so **that a close ends a read on Android's TLS is still not run.**
- "By 'Stop', by a replacing request or by the system" (the criterion's words): every test cancels the run's job directly. That each of the three reaches that job through WorkManager is read in its class files (the plan's 2.3); the device check observed it for "Stop" only. A stop by the system does not reach a manual run in the foreground at all (Rule 9, limit (10)).

### AC-2, in the words of the plan's section 8

"AC-2: met where each read of the answer returns: no read begins later than 300 s after the app's last byte. That is so always on a connection that is neither encrypted nor compressed, where a call waits for the server 420 s at most; on an encrypted or a compressed connection as long as the records arrive whole, whoever delays them. Not met whatever the server sends, nor whatever somebody on the network path does who only delays genuine bytes: a write the server does not take, a read under way on an encrypted or a compressed connection (the TLS handshake included) and a go-ahead that the server repeats have no limit (CNTR-MODERNIZATION-007, Rule 7, known gaps 6 to 8). The tests set the limit to 1.5 s and 4.5 s on unencrypted connections; the default of 300 s is read."

**Are these words true of what the tests show?** Yes. The tests show a limit of 1.5 s against a trickle of whole lines and a limit of 4.5 s that does not cut three waits of 3 s, both unencrypted. They claim no more than that. Read by me and not run: that the default is 300 s and reaches every connection (`ImapStore.java:64`, `:70`, `:388`; the one place connections are made, `:385-396`), and the 420 s (the 300 s and the 120 s of one read, `RemoteStore.java:21`). The guard itself shows that the limit is no total for a command: its last reply comes 6 s after the app's last byte under a limit of 4.5 s and is not cut, because its read began in time (code review O-2).

### AC-3, in the words of the plan's section 8

"Nothing counts as backed up that the server has not confirmed. A message can be uploaded a second time, as Rule 6 accepts: after a time limit, and after a cancel. At a cancel the worker closes after a grace of 2 s, counted from the cancel; a second copy can arise when the rest of the loop's pass in flight (the conversion of the message, the opening of its folder, the upload and its confirmation) lasts longer than that and the close then falls between the upload's last byte and the return of its call. That needs no slow server: the first message of a run, or a large message on a slow uplink, can do it. Before this fix a cancel could not leave a second copy. Shown by a test: a cancel during an upload that the server confirms half a second later records the message once, and the next backup does not upload it again. Not shown by any run: a cancel early in a pass, or near the 2 s."

**True of what the tests show**, with two additions. (1) The device check measured the pass of a backup's first message at 2.1 to 3.0 s, so "the first message of a run can do it" is the usual state on that device and not an exception (see "The Device Check"). (2) The sentence is silent on Q-1: for an MMS or a call-log entry with the date of the one stored just before it, a cut is not followed by a second upload but by none.

**The retry cap of story U-081** for a run that the limit ends is shown at attempt 0 only (the result "retry"). That such a run fails from attempt 4 on rests on reading: the limit's exception arrives at the same catch as every mail failure (`BackupWorker.kt:323-328`; the test reads its line "MailException — retrying").

## Requirement Scope Coverage (Requirement Traceability)

The item names no requirement (`requirements: []`). It names two design documents and two contracts.

| Referenced document | Scope in the document | Implemented | Gap |
|---------------------|-----------------------|-------------|-----|
| CNTR-MODERNIZATION-004 v7, Rule 9, "Giving the turn back" (`:353`) | At a cancel the worker closes every transport on which the run has called an operation, after a grace of 2 s, on a thread of its own; the turn is free within 5 s for a read, a handshake or an unencrypted write; at the end the close runs on the run's own thread before the turn is given back | `WorkerCancellation.kt:62`, `:92-105`, `:108-110`; `BackupWorker.kt:217`, `:533`; the helper stands inside `BackupTurn.take` (`BackupWorker.kt:154` → `:186` → `:198` → `:217`) | None in the code. The limits (1) to (10) are stated limits, not gaps of the build |
| CNTR-MODERNIZATION-004 v7, Error Handling (`:355-364`) | A `MailException` in the run's work with its transport, in a cancelled job, ends the run as a cancellation after one warning; in `doWork`'s own catch it keeps its mapping | `BackupWorker.kt:326`, `:541`; `WorkerCancellation.kt:50-59`; three lines of `rethrowIfCancelled(` in `BackupWorker.kt` (`:161`, `:326`, `:541`), no fourth | None |
| CNTR-MODERNIZATION-007 v4, `close()` and Rule 7 (`:432-673`) | `close()` does not throw, may be called from any thread and more than once, closes every connection, and none is opened afterwards; every later operation fails with a `MailException`; no read begins later than 300 s after the last byte sent | `MailTransport.java:151` (a default that does nothing), `K9MailTransport.java:285-287`, `ImapStore.java:385-396`, `:406-419`, `ImapConnection.java:109`, `:125`, `:783-792`, `:810-866` | None in the code. Known gaps 1 to 8 are stated |
| CNTR-MODERNIZATION-007 v4, Rule 6 (`:388-431`) | The caller records only after a normal return | `BackupWorker.kt:476-485`, not in the diff | None. Its known gap "the same date" (`:428-431`) has a new way in: Q-1 |
| DES-MODERNIZATION-005, DES-MODERNIZATION-009 | The paragraphs CR-023 and CR-024 wrote; each still carries its mark of open code | The code is there; the marks go at the close (Z-5, Z-6) | The marks wait for the close |
| CR-023 (first part) and CR-024 | Applied before the plan gates and before their second round | Both `status: implemented`; the four documents have the blobs CR-024 lists for the close-out (`0e685345…`, `838ed821…`, `75b4b925…`, `6f81ab6b…`), computed by me | Six close-out edits and the dated additions wait |

**Scope the item's text names and the build does not cover, each by a recorded ruling:** a write that is not taken (208, SC-2; 210); a restore's close (208, SC-6); a connect in flight (208, SC-8); calls outside the mail transport (208, SC-9); a read under way in a TLS record and a repeated go-ahead (209); a read behind a full send buffer (213 (3)); the check for a cancel right before the upload (217 (2)). Each has a bug record named for the close; none of those records exists yet (see "Findings of the Two Reviews").

## Capabilities Inventory Verification

The log's inventory is for modified code, not for a replacement.

| Capability | Status in the log | Verified in the code | File:line | Result |
|------------|-------------------|----------------------|-----------|--------|
| `ImapConnection.open()`, its `finally`, the read limit of 120 s | RETAINED | Yes | `ImapConnection.java:106-154`, `:239` | PASS |
| The store's pool and `createImapConnection()` with its two call sites | RETAINED | Yes | `ImapStore.java:322`, `:344`, `:350-362`, `:385-396` | PASS |
| Every operation of the port; `closeFolders()` | RETAINED | Yes: the diff of `MailTransport.java` and `K9MailTransport.java` only adds | `MailTransport.java:151`, `K9MailTransport.java:285` | PASS |
| `rethrowIfCancelled` | RETAINED, unchanged | Yes: not in the diff | `WorkerCancellation.kt:50-59` | PASS |
| The mapping of a `MailException` in a run that is not cancelled | RETAINED | Yes; asserted by `HungConnectionTest.kt:199-200` | `BackupWorker.kt:323-328`, `:539-543` | PASS |
| The mapping in a cancelled run | INTENTIONALLY changed | - | - | Valid: ruling 208, SC-5; CNTR-MODERNIZATION-004, Error Handling |
| `ScriptedImapServer`: scripts, `CLOSE`, `commands`, `received`, `stored` | RETAINED | By the suite: `RefusedAppendTest` passed in my run | - | PASS |

Nothing was deleted: the eight numstat pairs remove eight lines in all (2, 2, 3 and 1), each replaced in the same hunk.

## Integration Path Verification

| New component | Entry point | Path, walked by me | Result |
|---------------|-------------|--------------------|--------|
| `closingTransport` (`WorkerCancellation.kt:92`) | `BackupWorker.doWork` | `doWork` → `BackupTurn.take` (`BackupWorker.kt:154`) → `backUpAtItsTurn` (`:186`) → `backUp` (`:198`) → `closingTransport(transport)` (`:217`); and `handleAuthError` → `closingTransport(newTransport)` (`:533`) | PASS |
| `MailTransport.close()` | the helper | `WorkerCancellation.kt:103` and `:109` → `closeQuietly` (`:113-115`) → `transport.close()` | PASS |
| `K9MailTransport.close()` | the port | `K9MailTransport.java:285-287` → `store.abortConnections()` | PASS |
| `ImapStore.abortConnections()`, `ImapConnection.abort()` | the adapter | `ImapStore.java:406-419` → `ImapConnection.java:783-786`; a connection made later: `ImapStore.java:392-394` | PASS |
| The answer limit | every connection | `ImapStore.java:388` hands the limit over; `ImapConnection.java:247-250` wraps both streams at connect, after STARTTLS and after compression | PASS |
| `ImapStore.setAnswerTimeout(int)` (`ImapStore.java:422`) | none in production | Called by the tests only, by name (`HungConnectionTest.kt:386-389`). A seam for the tests, listed in `NOTICE` | Noted, no failure: it delivers no criterion |
| `AnswerInput.skip` (`ImapConnection.java:829-840`) | none found | No input reaches it (the log's list 3); kept by ruling 213 (6); listed in `NOTICE` | Noted, no failure: by ruling |

No production class delegates the port with Kotlin's `by` (searched `app/src/main`: none), so the code review's W-1 has no case today.

## Behavioral Contract Verification

| Contract | Clause | Implementation | Match |
|----------|--------|----------------|-------|
| CNTR-007, `close()` | does not throw; any thread; more than once | `ImapStore.java:406-419` (each close in a `try`), `IOUtils.closeQuietly` at `ImapConnection.java:785`; a second close asserted at `HungConnectionTest.kt:231-232` | yes |
| CNTR-007, Rule 7 | every later operation fails with a `MailException`, also a second upload to a folder that was open | `ImapConnection.java:109`; `HungConnectionTest.kt:249-251`; M-15 gives "IllegalStateException" at the second upload | yes |
| CNTR-007, Rule 7 | no connection is opened after a close | `ImapStore.java:392-394`; `HungConnectionTest.kt:233-236` ("0 new"); M-15 gives "1 new" | yes |
| CNTR-007, Rule 7 | no connection of the run is left open | `HungConnectionTest.kt:213`, `:222` ("0 of 3 still open"); red run "2 of 3 still open" | yes |
| CNTR-004, Rule 9 | the close at a cancel comes after the grace and not if the work has ended | `WorkerCancellation.kt:108-110`; `HungConnectionTest.kt:164-165` ("0 by the closing thread"); M-14, M-16 | yes |
| CNTR-004, Rule 9 | the close at the end runs on the run's own thread, inside the turn | `WorkerCancellation.kt:100-104` inside `BackupTurn.kt:50-54`; asserted at `HungConnectionTest.kt:202-203`. **The count is proven (M-2, M-5); the thread and the turn are asserted and not proven by an injection** | yes, by reading |
| CNTR-004, Error Handling | a cut call in a cancelled run ends as a cancellation with one warning | `BackupWorker.kt:326`; `HungConnectionTest.kt:131-134`; M-3 | yes |
| CNTR-004, Rule 9 and CNTR-007, "Rule 6 stands" | "a later backup uploads it again" | True for SMS. **Not true for an MMS or a call-log entry with the date of the one stored before it** (`BackupQueryBuilder.java:124-152`: both queries ask for later dates only) | Too wide by one clause: Q-1 |

## Runtime Claims

The log's inventory has five claims, each with class, design, command and output; none by escape hatch. I read the raw output of each in the evidence myself: `I1-red.txt` (eight failures with the planned texts, two guards passed), the nineteen injection files, `I2-suite.txt`, `I4-gate.txt`. Each probe is falsifiable and was seen failing. The topology is the real worker, adapter, library, threads and sockets; only the server is scripted.

**The claim lines are wider than their probes** (code review W-2; the orchestrator's addendum scopes them): each holds for an unencrypted loopback connection in a unit-test process. Claims that are disclosed as not verified: under "Issues Found".

## Edge Cases Tested

Shown by a test: a cancel while the reply never comes; a cancel during an upload that is confirmed half a second later; a cancel in the second pass after a refused login; a second pass that fails with nobody cancelling; a second `close()`; calls after a close on a folder that was open and on a transport that never opened one; a refused upload followed by the close at the end; a trickle that never ends; an answer slower than the limit in total.

By reading only (mine): a run that enters the helper already cancelled (the child job is born cancelled, the handler starts the closing thread at once, and the work ends at its first check: `WorkerCancellation.kt:93-97`); a cancel that comes when the work has ended (`cancelWatch.complete()` at `:102` comes first, so the handler sees no cause); a close by both threads at once (the store's flag and copy, `ImapStore.java:406-411`); a connect in flight (`ImapConnection.java:124-125`: the socket field is written only when the connect has returned, so `abort()` finds nothing to close and the check after it throws).

Not covered by any test, and not by my reading beyond what the reviews say: a cancel early in a pass; the grace near its 2 s; an MMS or a call-log entry on any of the new paths; a thread that cannot be started (code review W-4).

## The Injection Protocol

Compared by a script of my own: the nineteen result files against the expected sets, which I transcribed from the tables of the plan's section 6 (not from the tool), and against the log's lines.

| Check | Result |
|-------|--------|
| The failed tests of each run equal the plan's set | 19 of 19 |
| Each planned text fragment stands in the failure of its test | all found |
| Cases per run | 10 for M-1 to M-16; 40, 40 and 25 for the three runs again |
| `APPLIED <id>` once, `RESTORED` once, `restore-exit=0`, `exit=1`, `refusal=none`, `judge-exit=0`, no `BAD` | in all 19 files |
| The injected blob of the plan's tool table stands once in its file | 19 of 19 |
| `RESULT … matches` | 19; `DOES NOT MATCH` 0 |
| Counts | **applied 19, restored 19, `matches` 19** (`evidence/I3-end-session2.txt` says the same) |
| A write-ahead `APPLYING` line in the log for each, with the expected number of failures, before its verdict line | 19 lines, in order of time; each number equals the plan's |
| Gradle's time and the classes' times in the log's lines | each found in its evidence file |
| The restore checked | By the tool in every file: after `RESTORED` the ten fixed blobs are `ok`. In session 2 each file also holds "the tree after the restore:", ten `ok`, `state-exit=0` and the status; session 1's thirteen files do not have that second block |

That an `APPLYING` line was written before its run cannot be proven from files afterwards. What can be checked agrees: the nineteen times are in order, and each gap to the next is longer than the Gradle run between them.

## The Stop at I2 and Ruling 218

**I agree that the failure is a timing fault of that existing test and not an effect of the change. It is a reading, mine as well; no run has shown it.**

- **What was seen** (`evidence/I2-suite-first.txt`, `I2-stop.txt`): `files=113 tests=1116 failures=1 errors=0 skipped=2`; all ten new tests passed; `AuthPreferencesTest` `tests=46 failures=1`; the case took 0.251 s: `expected: oauth2-access`, `but was : null`, at `AuthPreferencesTest.java:931`.
- **What I read.** The gate is a static of the process (`CredentialMigrationGate.java:90`, `:98`). `App.onCreate()` prepares it and hands a migration to a thread of its own, which calls `signalComplete()` in a `finally` (`App.java:200-212`); Robolectric runs that for each test. The test class resets the gate in `@Before` (`AuthPreferencesTest.java:42`) and waits for nothing first. `signalComplete()` sets `migrationComplete` to true whatever latch is there (`CredentialMigrationGate.java:123-130`). If the app's own thread arrives after the reset, the test's reader passes `awaitIfNeeded()` at its first line (`:145-147`) and reads before the test's migration has run: nothing. The 0.251 s fit: the reader did not wait for the 5 s of its join or the gate's 10 s.
- **No path from the change.** None of the eight changed files is under `preferences`, `auth` or in `App.java` (`git diff --name-only`: no line), and the test's class imports nothing of the transport or the worker. The new class ran in another test process (`build.gradle:27`: four at once; the plan says `app/build.gradle`), and a static is one per process. What the new class can do is load the machine and so move the timing; one failure cannot tell.
- **The evidence:** one failure in four runs of the whole suite in the build (`evidence/I4-end.txt`: runs 1, 3, 4 and 24), and it passed in my run: one in five. A reading by the orchestrator, the code review and me. **No proof:** the failing run's output holds no line of the gate, and nobody forced the race.
- **The build's handling was right.** The developer stopped at row D2 and repeated nothing; the tree's state after the stop is saved (`I2-stop.txt`); ruling 218 allowed one repeat on the unchanged tree; the repeat was green (`I2-suite.txt`); the first run stayed in the evidence under its own name; no test, wait or line was edited (the blobs are the plan's). The void coverage files of the stopped run were moved out of the repository instead of being kept as a false "none": also right.
- **For the close:** the test-debt record of ruling 218 (5) with the count (1 of 5), the code review's cure, and its remark that the test at `AuthPreferencesTest.java:797` has the same pattern (I did not read that test).

## The Evidence's Honesty

Figures of the log that I looked up in a saved evidence file:

| # | The log says | Found in |
|---|--------------|----------|
| 1 | I0: `files=112 tests=1106 failures=0 errors=0 skipped=2`, `BUILD SUCCESSFUL in 1m 31s` | `I0-gate.txt` |
| 2 | Red run: `tests=10 failures=8`, the class 47.289 s, `BUILD FAILED in 1m 21s`; the eight texts and times | `I1-red.txt` |
| 3 | I2 first: `tests=1116 failures=1`, `BUILD FAILED in 2m 54s`, the class 18.496 s, `DOES NOT MATCH` | `I2-suite-first.txt` |
| 4 | I2 repeat and I4: `tests=1116 failures=0 … skipped=2`, 1m 30s and 3m 1s; ten times for each run (2.282 s, 9.22 s, 0.15 s; 2.459 s, 0.824 s, 2.493 s, 0.184 s, 0.442 s, 0.192 s, 0.665 s, 0.203 s, 1.811 s, 9.244 s) | `I2-suite.txt`, `I4-gate.txt` |
| 5 | Coverage: `service` 1514/1679 → 1535/1697; `mail.transport` 314/357 → 325/367; `preferences` 490, 485, 490 of 583; `activity` 419/1023 with `RESULT cover end OK` | `I0-coverage.txt`, `I2-coverage.txt`, `I4-coverage.txt`, the three `…-lines.txt` |
| 6 | The `FILE` lines: 197/10, 9/2, 245/43, 0/0, 70/0 at I0; 200/7, 24/2, 247/42, 1/0, 77/0 at I2 and I4 | the three `…-missed.txt`; I counted 55, 51 and 51 `MISSED` lines, and `git diff --no-index` finds I2's and I4's file equal |
| 7 | `RESULT newmissed none`, twice | `I2-newmissed.txt`, `I4-newmissed.txt` |
| 8 | Injection details: M-12 failed after 6.237 s; M-14 after 0.33 s, with `cancelledWhileItWaits…` passing in 0.239 s; M-16 after 2.182 s; R-86-13's 22.274 s, 33.597 s, 10.117 s, 10.151 s; `RefusedAppendTest` 5.871 s | `M-12.txt`, `M-14.txt`, `M-16.txt`, `R-86-13.txt`, `R-51-5.txt` |
| 9 | applied 19, restored 19, `matches` 19; the six injected blobs of session 2 | `I3-end-session2.txt`, and my own count |
| 10 | The thirteen search counts 3, 3, 1, 1, 1, 2, 2, 1, 1, 1, 1, 1, 1 with their places; nothing under "not touched"; `9 0` | `I4-cr.txt`, and my own run |
| 11 | The APK's SHA-256 `ca8d8332…c232`, 7154567 bytes, the saved copy equal to the build's output | `I4-final.txt`, `I4-end.txt`; the device check names the same hash |
| 12 | 24 Gradle runs, one `exit=` line each, `refusal=none` each; the test of ruling 218 failed in 1 of 4 suite runs | `I4-end.txt` |
| 13 | The privacy scan's `scan-exit=1` and its controls 15 and 28 | repeated by me: the same three values |

**Not found in a saved file, and labelled "console only" by the log itself:** the two classes' run windows at the stop (only the start of `AuthPreferencesTest`, 02:09:57.626Z, stands in `I2-stop.txt`); the count of Java processes; the comparison of the shell block with the plan's text; that the two compile tasks ran before I4's tests. The plan's rule says a figure without an evidence file is left out of the log; these are few, are labelled, and carry no criterion. No figure I looked for was wrong.

**The three lists.**

- **List 1 (shown by a probe that was seen failing):** nothing is in it that was not seen failing. Its heading says "all on an unencrypted loopback connection", and two of its items use transport doubles and no connection (code review O-4).
- **List 2 (asserted, not proven):** it names the thread and the turn of the close at the end. **Missing: the figure of 5 s** (Q-5), and the three log lines of `HungConnectionTest.kt:131-134`: under every injection that test fails at an earlier assertion, so these three were never the failing ones.
- **List 3 (only read, or run outside the app), with the addendum's additions:** nothing is in the wrong list. **Missing after the addendum:** the clock of the grace and of the answer limit on a sleeping phone or in a frozen process (code review O-1, security review N-3, depth check C-2); a run that enters the helper already cancelled (run in the depth check's model only); that the closing threads that stay can be aimed for by a server (security review S-6); an MMS or a call-log entry on any new path (every test uses SMS). **To be moved out of it:** "the real WorkManager's cancel" was observed on the device for "Stop"; and the log's "nothing was run on a device" is true of the build and is overtaken by the device check.

## The Device Check

`evidence/device-check.txt` against the plan's section 10 and rulings 213 (5) and 217 (3).

**Is it what was asked?** Yes in its steps: storage, install of the saved APK (the hash is the log's), two regression backups, a stop at a count of 3 (at the second try), and step 5b three times. Its sums hold: 152 SMS sent (2 and five times thirty) and 152 recorded uploads (1, 1, 28, 4, 28, 1, 29, 1, 29, 0, 30); ten first passes; 142 later passes (27, 3, 27, 28, 28, 29).

**Where it differs from what was asked, each disclosed in the record or visible in it:**

1. **The label's count was not read** (the plan's step 5.7; the orchestrator has no access to the account). The count is the app's own log. **An app-side count cannot show a second copy at all:** a second copy is a message the server has and the app did not record, which the next backup uploads and then records once. "None twice" is therefore a statement about the log. That no second copy arose rests on "no call was cut", which the log lines do show; the record words it as "expected", which is right. The owner can look at the label.
2. **One figure of step 5.6 is missing:** the time from the second line to the third (the folder, the upload and the confirmation). Only the whole pass is recorded. That figure would say where in the first message's pass the upload lies, which decides how often a cut there leaves a second copy.
3. At the second try the tap was placed by the log's third "watermark advanced" line, not by the screen's count; the same moment by another means.

**Does it claim anything it does not show?** Two sentences say slightly more than the lines under them:

- "A run's close of its connections at its end … work over TLS on this device": what was seen is that a backup with the close ended in "Done", that no line "closing the mail transport failed" came, and that the next login worked. That the connections were closed there is not observed; a failed close of a socket is swallowed without a line (`ImapConnection.java:785`). Shown: the close does no harm on TLS on Android 16.
- "The helper works under the real WorkManager": in every try the pass in flight ended inside the grace, so the closing thread closed nothing. A run that is cancelled between two calls ended as a cancellation before this fix as well. Shown: with the helper in place, "Stop" still ends a run that is not blocked, within a second, and the next backup is served. The cure's own path, the close under a call in flight, did not run.

Its own summary says the main point plainly: "That a close ends a read on Android's TLS: NOT RUN."

**It proves no criterion. I agree.** AC-1 to AC-4 need a call that is blocked or a server that trickles; none arose. It is a regression check, it shows the grace on Android for a pass that ends in time, and it measured the passes.

**The pass times, and what follows for the hand-overs.** The pass of a backup's first message lasted 2.1 to 3.0 s in ten of ten backups, longer than the grace of 2 s; later messages 0.4 to 1.0 s. In step 5b the two passes in flight ended 0.28 s and 0.14 s inside the grace.

- **The second-copy record (ruling 217 (2)) has its first measured base:** on this device and the owner's server a cancel in about the first 0.1 to 1.0 s of a first message's pass outlasts the grace and is cut. The upload stands at the end of the pass, so that is where the cut falls. A phone on a mobile network is slower. This agrees with the depth check's model, in which every second copy came from a first message's pass.
- **A longer grace is no cure:** it would have to be above 3 s on a fast link and more on a slow one, and the 5 s of the bound hold the grace. The figures point to the check for a cancel right before the upload, which story U-088 can carry (it changes the same loop). The product owner's question of ruling 217 (2) should be put with these figures.
- **The plan's table calls a later message's pass of more than 2 s a finding** and has no row for the first message. By the same reason ("the grace would then cut uploads as a rule") the first message's figure belongs in the second-copy record now, not later.
- **The owner is told** that "Stop" in the first seconds of a backup can leave its first message twice (ruling 217 (2); the depth check's section 7).
- **Rule 9 says** "How long a pass lasts on a phone was not measured for this rule", and both contracts say that what the device check saw "is recorded there", in the bug record. The item's "Review Findings" are still empty: the figures go in at the close, and into the dated addition of CR-023.
- **AC-1 on Android** goes to the watchdog record's point (v) ("to be seen on Android when a server that misbehaves is at hand"), and the item's closing note says that it was not seen (security review S-1).

## CR-023's Close-Out Conditions

The table as amended on 2026-12-25. Run by me on the working tree:

| Condition | Now |
|-----------|-----|
| Searches 1 to 9: 3, 3, 1, 1, 1, 2, 2, 1 and 1 | **Met.** My counts: 3 (`BackupWorker.kt:217`, `:533`, `WorkerCancellation.kt:92`), 3 (`BackupWorker.kt:161`, `:326`, `:541`), 1 (`K9MailTransport.java:286`), 1 (`MailTransport.java:151`), 1 (`ImapStore.java:64`), 2 (`ImapConnection.java:109`, `:125`), 2 (`ImapStore.java:393`, `:414`), 1 (`NOTICE:27`), 1 (`WorkerCancellation.kt:96`) |
| Searches 10 to 13: 1 each | **Met:** `WorkerCancellation.kt:62`, `:109`; `ImapConnection.java:829`; `ImapStore.java:415` |
| "Not touched": `RestoreWorker.kt`, `ImapFolder.java`, `BackupTurn.kt`, `RemoteStore.java` | **Met:** the numstat prints nothing |
| The adapter's pair | **Met:** `9 0` |
| The three stop cases (a fourth `rethrowIfCancelled(`; another figure than 300000; a changed `ImapFolder.java`, `RemoteStore.java` or `RestoreWorker.kt`) | None arose |
| The tests the rows name pass; the ten tests of `HungConnectionTest` passed in the end gate with 0 failed tests; QA's own run | **Met:** `evidence/I4-gate.txt`; my run |
| Rulings 208 to 215 stand in the decision appendix, each named in the singular | **Met at HEAD:** one line each, 213 on two; 216 and 217 also. **Ruling 218 is not there yet** |
| QA reports AC-1, AC-2 and AC-3 in the words of the plan's section 8 as the amendment current at the build has them, neither AC-1 nor AC-2 as fully met; QA does not copy the two sentences of Amendment A3 that CR-024 overtook | **Met by this record.** The words above are Amendment A4's, which has "1.5 s and 4.5 s" and "needs no slow server" |
| The four documents are as CR-023 and CR-024 left them | **Met now:** their blobs are the four that CR-024 lists as the close-out's arguments; nothing under the design, the requirements or the change records differs from HEAD |

**Still the orchestrator's, at the close:**

1. The commit; then the thirteen searches with `<end>` and the two numstat calls with `<start> <end>`.
2. Z-1 to Z-6 by CR-023's script with the four `KEY=<blob>` arguments (`closeout`, then `close`). Each of the six old texts stands once today.
3. The dated addition to CR-023: ruling 216 (limit (6) and known gap 6: what the planner's sixth probe ran, in place of "run by nobody"); ruling 217 (4) (the third unchecked exception across the port, in a restore).
4. Proposed by the reviews for the same addition: the clause of Q-1; the code review's W-5 (a search the server works on for more than 300 s); the pass times and "what the device check saw"; and, if the contracts are opened anyway, the clock of the limits (O-1, C-2) and the contract verification's C-5 and C-6.
5. Ruling 218, the device check and the closing Record in the decision appendix. Record 97 gives the vendored change as 136 added lines; the end state is 160 added and 4 removed in the two source files, and 19 in `NOTICE`.
6. The item's "Review Findings", and its closing note that AC-1 and AC-2 are not met in full (their texts in the item are unchanged).

## Findings of the Two Reviews

Both PASS; neither asks for a change before the commit. **Does either miss a criterion?** No criterion fails by them. Two touch a criterion and must be answered at the close: the code review's W-2 with the security review's S-1 (AC-1: how it is reported; answered in this record), and the security review's S-3 (AC-3: Q-1).

| Finding | Where it should go |
|---------|--------------------|
| Code W-1: Kotlin's `by` does not pass on the port's default `close()` (not confirmed by a compile) | A javadoc sentence when `MailTransport.java` is next touched; a hand-over to U-088 and U-089 |
| Code W-2, Security S-1: the claims are wider than the probes; nothing ran on Android's TLS | The item's closing note and this record; the watchdog record's point (v) |
| Code W-3: the test of ruling 218; the cure is in the test (and `:797` has the same pattern) | The test-debt record of ruling 218 (5): BUG-039, a new item |
| Code W-4, Security N-1, N-2, depth check C-1: a thread that cannot be started; an interrupt of the closing thread | The watchdog record |
| Code W-5: a search the server works on for more than 300 s; after an upload without `APPENDUID` one more copy at each run | The contract's dated addition; the restore record; the second-copy record |
| Code O-1, Security N-3: the limits count running time | The contract's dated addition, if the contracts are opened |
| Code O-2 to O-6: wordings of a test comment, of the log's lists and of a KDoc | The log's lists are answered here; the comments when the files are next touched |
| Code O-7: `retryCursors` is never closed (as at HEAD) | Story U-088 |
| Code O-8: `setAnswerTimeout` and `skip` are reached by no production input | Accepted (ruling 213 (6)); the hand-over for the library move |
| Code O-10: three properties of the coroutine library the helper relies on | Story U-073 |
| Security S-2: a backup that Android stops at every attempt ends as a cancellation each time, and U-089 as written counts none | **Story U-089's plan** (a rule, or three named limits); the product owner's; the watchdog record |
| Security S-3: the same-date gap has a new way in | **BUG-052**; the contract's dated addition; a ruling (Q-1) |
| Security S-4: another app can make copies by replacing starts in a loop | The second-copy record; BUG-035, item 1 |
| Security S-5: an upload longer than a job's time is cut at each attempt | The second-copy record; story U-089 |
| Security S-6: the closing threads that stay can be aimed for and are not counted | The watchdog record |
| Security N-5: the plan's risk R5 says more than limit (5) | No text to correct; the watchdog record's point on the close at the end |
| Security N-6: `bug049.py restore` checks the saved copies only | A note beside the tool; no action |
| Security N-7: `sdlc/.skill-context.json` | Left out of the commit |

**The bug records the rulings name for the close, none of which exists yet:** the watchdog (208, SC-2 and SC-8; 209; 210), a restore (208, SC-6; 211 (1); 217 (4)), a size of 0 (208, SC-7 (a)), the second copy (215 (2); 217 (2)), the test debt (218 (5)). Until they are raised, the deferred scope is tracked by the item's notes and the contracts' limits only.

## Privacy

Searched the item's folder (53 files before this record: plan, three gate reports, log, two reviews, the evidence with the device check, the tool) and the item's record: for e-mail-like tokens, profile and drive paths, this machine's name, the user's and the committer's names, mail providers' names, numeric addresses and device serials. The account's own name is not known to me and was searched only through those patterns. **Nothing found.** The one hit is the scan's own search pattern in `plan.md:2202`. The phone numbers are of the fictional 555 form. This record holds none of these either; my gate log, which holds machine paths, is outside the repository.

## Issues Found

**Not verified, and disclosed (none by an escape hatch; each by ruling):**

- **U-1. That a close ends a read or a handshake on an encrypted connection, through the app:** no test of the app has one. Known from probes outside the app on two desktop TLS implementations, which I did not repeat.
- **U-2. Everything on Android:** that a close ends a read on its TLS socket (not run: no cut in five tries, four taps); the kind of socket of Android 7 to 10 (run nowhere); a blocked write, a trickle, a full send buffer.
- **U-3. The default of 300 s, the grace near its 2 s, a cancel early in a pass:** read or modelled, run by no test.
- **U-4. That a replacing request and a stop by the system reach the run's job:** read in WorkManager's class files by the planner; observed on the device for "Stop" only.

**Findings for the close (none is a failure):**

- **Q-1. The same-date gap has a new way in, and no ruling names it.** `BackupQueryBuilder.java:124-152`: MMS and call log are asked for with a date above the watermark, and they have no look-back. If entry A is stored and the upload of entry B with the same date is cut by a close or by the limit, no later backup takes B. Rule 6 states this as its known gap for an entry "whose call throws" (`CNTR-MODERNIZATION-007-mail-transport.md:428-431`), BUG-051's ruling on its SC-2 accepted it, and BUG-052 tracks it; before this item a cancel never made a call throw. "Rule 6 stands" (`:587`) and Rule 9 of CNTR-MODERNIZATION-004 (`:353`) say "a later backup uploads it again" without the clause. To do: the clause in CR-023's dated addition, a line in BUG-052, and a ruling that says so. Narrow: two MMS of one second, the cancel in the second one's pass, and that pass longer than the grace.
- **Q-2. AC-1 was not seen on Android** (U-2). The item's closing note says so.
- **Q-3. The first message's pass is longer than the grace on the device** (2.1 to 3.0 s against 2 s): the second-copy record, story U-088, the product owner's question, the owner's advice.
- **Q-4. The device record:** the label's count was not read; one figure of step 5.6 is missing; two sentences say slightly more than was seen ("The Device Check").
- **Q-5. No injection makes the assertion of the 5 s the failing one.** Without the cure the run does not end within the bench's 10 s; with it the test takes 2.3 to 2.5 s. An injected grace of, say, 6 s would be the proof; none was planned. The bound is asserted and observed, not proven by a fault.
- **Q-6. The log's lists:** the additions and the two corrections named under "The Evidence's Honesty".
- **Q-7. A few figures of the log are "console only",** against the plan's own rule; all are labelled.
- **Q-8. Ruling 218 is not in the decision appendix yet; Record 97's figure of the vendored lines is out of date; the item's "Review Findings" are empty; the texts of AC-1 and AC-2 in the item are unchanged** while rulings narrow them.
- **Q-9. The plan names `app/build.gradle` for `maxParallelForks = 4`;** it stands in `build.gradle:27`. No effect.
- **Q-10. None of the five bug records of the close exists yet.**

## Not Examined

- **I repeated no probe and ran no injection.** Everything about TLS and about the races is the plan's and the gates' statement. I ran one gate, the searches, the hashes, the scans and my own comparisons.
- **No device.** The device record is judged by its text and its arithmetic.
- **The plan** was read in its sections 6 to 10 and 12 to 14 and in the tables of its amendments; not its sections 1 to 5 and 11 line by line. The edits were checked through the diff and the blobs. **The three gate reports** by their front matter and headings; of the depth check also its sections 5 to 7, of the contract verification its section 2.
- **The tool `bug049.py`** was not read; I neither ran it nor compared its tables with the plan's prose. My expected sets come from the plan's section 6.
- **CR-023 and CR-024** in their close-out table, its dated addition, the six Z edits and the blobs for the close-out; not their edit texts A to Y, which the gates and the reviews of those records checked.
- **CNTR-MODERNIZATION-004** in Rule 9 and Error Handling; **CNTR-MODERNIZATION-007** in Rules 6 and 7 and Error Handling; the two design documents only for the two old texts of Z-5 and Z-6.
- **WorkManager's, Android's and Conscrypt's code.**
- **Whether the owner was told** what rulings 208, 210 and 217 (2) say the owner is told. Record 97 says so for ruling 210; I did not look further.
- **The test at `AuthPreferencesTest.java:797`** and the code review's proposed cures.
- **The framework's changes** to the item's front matter, its row in `sprint-plan.md` and `sdlc/.skill-context.json`: not mine, not judged, not touched.

## Test Results

QA's gate run: 1116 tests in 113 result files; 0 failures, 0 errors, 2 skipped; 1114 passed. `BUILD SUCCESSFUL in 2m 16s`, `exit=0`. The test task and the coverage verification were executed.

The build's runs, from the evidence: I0 1106 tests, green; the red run 8 of 10 failed as planned; I2 first 1116 tests, 1 failure (the test of ruling 218); I2 again 1116, green; nineteen injection runs, each `matches`; I4 1116, green.

## Regression Results

- No existing test failed in my run. The test of ruling 218 passed.
- The existing classes that the three runs again use (`BackupsWaitTest`, `RefusedAppendTest`) failed exactly as planned on the injected files and passed in I4 and in my run.
- `skipped=2` at I0, at I4 and in my run.
- No existing test file is in the diff except `ScriptedImapServer.kt` (`15 2`: a pause step and two counters).
- On a device: two ordinary backups over the owner's encrypted connection ended in "Done" (the device record, steps 3 and 4).

## Phase Completion Report
---
story_id: "BUG-049"
phase: "validation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/BUG-049/qa-results.md"
story_status: "in-progress"
current_build_phase: "validation"
ac_passed: 6
ac_total: 6
tests_run: 1116
tests_passed: 1114
errors: []
notes: "PASS. Neither AC-1 nor AC-2 is met in full: each is met in the part rulings 208 to 215 name and counted as passed with that exception (four of six are met without one). AC-5's six close-out edits wait for the close. QA's gate run executed the tests: 1116, 0 failures, 0 errors, 2 skipped, 2m 16s. All 19 injection files agree with the plan's sets and the log. Agreed with ruling 218 by reading, not proven; the test passed in QA's run (1 failure in 5 suite runs). Not verified and disclosed: everything on TLS through the app and on Android; the device check proves no criterion and produced no cut. For the close: the same-date gap for MMS and call log has a new way in and no ruling names it (security S-3; BUG-052; a contract clause); the first message's pass on the device is longer than the grace; five bug records, ruling 218 in the decision appendix, the item's Review Findings and closing note."
---
