---
artifact_type: plan-review
story_id: "BUG-051"
gate_id: "plan-review"
checkpoint: "plan-gate"
verdict: "PASS"
agent: "Solution Architect (separate reviewer instance)"
timestamp: "2026-12-24T21:45:56Z"
iteration: 1
reviewed_artifact: "sdlc/artifacts/build/sprints/sprint-025/BUG-051/plan.md (blob 30075691b168c161672455830ebfdf0716f72897, iteration 1 with Amendment A1, working tree)"
base_commit: "40b1b8ed"
blockers: 0
observations: 5
---

# Plan Review: BUG-051 (plan iteration 1, Amendment A1)

## Verdict: PASS

No Blocker. Three Should (F-1 to F-3), three Could (F-4 to F-6), five Observations.
The fix is right: the test stands in the right place, makes the same decision as the library's ordinary commands, and its exception reaches the worker's mail-error path with nothing recorded.
The three Should are a privacy scan that never reads the implementation log, an untrue sentence in the shipped `NOTICE`, and the missing status of AC-5.
Ruling 191 is not wrong on the facts in any of its four points.

**How it was checked**
- Read: the plan, the bug record, Rule 6 and the parts of CNTR-MODERNIZATION-007 around it, CR-021's close-out section, the library's folder, connection, parser and store code, the adapter, the port, `BackupWorker.kt`, the retry cap, the screen mapping and the test fixtures.
- Replayed in a scratch clone at `40b1b8ed`: file extraction, start state, fix, all seven injections and restores.
- Run without a socket: the library's real parser on 16 reply texts from memory, and six of the expected failure texts in Truth 1.4.5.
- Compiled with the JDK's compiler: `ImapFolder.java` fixed and under M-2, M-3, M-6 and M-7. No error.
- **Not done:** no Gradle, test, device or network. The two Kotlin files were not compiled and the scripted server was not run; that rests on section 12 of the plan. The 15 tests stay unproven until the red run.

## Findings

| # | Grade | Where | Finding | Correction |
|---|-------|-------|---------|------------|
| F-1 | **Should** | Section 7, I4, line 1065; row D10 | **The privacy scan does not read the implementation log.** `--include='*.txt'` also applies to files named on the command line, so `implementation-log.md` is skipped. Tried with the shell's grep 3.12: a log with an address in it gives no line and `scan-exit=1`, the "clean" result. The log is hand-written and does not go through `sanitize.py`, so nothing else would catch it | Drop `--include='*.txt'`, as in the plans of U-074 and U-077 to U-079. If `bug051.py` is not to be scanned, use `--exclude-dir=tools`. BUG-045's plan has the same command (its line 831); I searched that log with the same pattern: no hit |
| F-2 | **Should** | E-2 in the tool, line 693 (`NOTICE`); section 1, line 75 | **`NOTICE` would say something untrue:** "throws NegativeImapResponseException, as every other command does". `fetch` (`ImapFolder.java:734`) and `fetchPart` (`:821`) do not, as the plan's own section 6 and SC-4 say. Line 75, "Every other command reads up to its own tag", is wrong for the same two. Its conclusion holds, because the backup never calls them | `NOTICE`: "as the commands read through readStatusResponse do". Line 75: "every other command of a backup". New blobs for `NOTICE` and the tool, in every place that states them; `ImapFolder.java` and the tests are untouched |
| F-3 | **Should** | Section 7, line 1062; section 13, line 1169; Verdict, line 1234 | **The plan does not say whether AC-5 is met.** It has two halves. What the owner sees and which result comes back is stated: **met**, by reading. That a permanent refusal does not make every later backup fail for good without the owner being told is **not met by option (i)**: automatic backups fail unseen, and a manual one says "Error" without the reason. The criterion's own way out, a scope concern, was used, so the half is **deferred to the product owner** by ruling 191 | Say so in the three places. The QA record: "AC-5: first half met (read); second half not met by the build, deferred to the product owner (SC-1, ruling 191)". The box stays unticked until the owner's answer is recorded. Not a plain PASS |
| F-4 | Could | Section 5, guard `okWithAppendUid_…` (line 926) and the injections | A likely real fault is not covered: the status compared with regard to case. IMAP words may come in any case (general knowledge), and the parser hands over `ok` as sent. With a case-sensitive test all 15 tests stay green, and a server that answers `ok` would have every upload repeated without end | Let the script of `okWithAppendUid_…` answer `$TAG ok [APPENDUID 1 7] stored` (the test does not read `stored`) and add M-8: `!Responses.OK.equals(response.get(0))`. That guard then has an injection too. 12 runs. Or one sentence why not |
| F-5 | Could | Section 9, step 1 (line 1095) | `"$ADB" -s $SER shell df /data` fails as written: the shell block of U-083 unsets `MSYS_NO_PATHCONV`, so Git Bash turns `/data` into a Windows path. BUG-045's step names the variable | `MSYS_NO_PATHCONV=1 "$ADB" -s $SER shell df /data` |
| F-6 | Could | Section 8, D8 and D13 | Endpoint security on this machine has no row of its own. A blocked loopback connection shows as "Cannot connect to host 127.0.0.1:…" (`ImapConnection.java:225`), which D13 does not name; D3 would still stop the session. A killed shell or a tool that vanishes is only partly D8 | Add the text to D13. Add to D8: "or the shell or a tool ends without a visible reason: stop, no second try, report" |

**Observations (no change required)**

| # | Where | Observation |
|---|-------|-------------|
| O-1 | Section 1, table | A ninth case: a tagged `OK` **instead of** the go-ahead ends the loop, and the message counts as stored although its text was never sent. Only a server that breaks the protocol does this. It is of the same kind as SC-3 and could be named with it |
| O-2 | Section 1, line 75 | "No late reply can wait on an open" connection leaves out case (h): the unchecked exception leaves the connection open with the `APPEND`'s own reply unread. Harmless: the run ends there, each run has a new transport, and the `NOOP` before each call drops a foreign reply |
| O-3 | Section 3, line 182 | The list of "confirmed" comments misses `BackupWorker.kt:396` and `:674`. Both are true after the fix as they stand |
| O-4 | Section 6, line 965 | Two more callers swallow a refusal: `enableCompression` (`ImapConnection.java:524`) and `retrievePathDelimiter` (`:591`). Both are harmless: the first goes on without compression, the second without a delimiter |
| O-5 | F-1, F-2 | The scripted server answers any command it does not know with `OK`, so an unexpected command would not be a clear failure. And if `newTransport()` failed in `setUp`, `tearDown` would fail before `server.close()`. The threads are daemons, so nothing hangs |

## 1. The Fix Against the Library's Code

**Place.** Six lines after `} while (response.getTag() == null);` and before `if (response.size() > 1)`, the `APPENDUID` part. The `git grep` of CR-021 prints one line, `:1197`.

**The test.** The parser reads the tag separately (`ImapResponseParser.java:74-79`), so `get(0)` of a tagged reply is the status word. A go-ahead has no tag and never reaches the test. An empty tagged reply cannot reach it either: `checkTokenIsString(null)` throws an `IOException` first. `size() < 1` protects `get(0)` in any case, so no `IndexOutOfBoundsException` is possible.

**The exception.** Same constructor, same message form and same alert text as `readStatusResponse:119-123`. It is a `MessagingException`, so `catch (IOException)` at `:1242` and `ioExceptionHandler` do not touch it. The connection stays open and in step. The messages of the call behind the refused one are not sent.

| Case | My reading | Plan |
|------|------------|------|
| (a) `OK` with `APPENDUID` | the id is taken, no search | agrees |
| (b) `OK` without it | the search follows; refused or broken off, it throws although the message is stored | agrees |
| (c) `NO`, (d) `BAD` after the text | today a normal return after a search; then a throw | agrees |
| (e) `NO` instead of the go-ahead | tagged, so the loop ends; `writeTo` runs only on a go-ahead, so the text is never sent; then a throw | agrees |
| (f) `BYE` or a closed connection | `BYE` is untagged; the next read throws `IOException`, both ends are closed, "IO Error" | agrees |
| (g) another command's tag | any tag ends the loop; `NO`/`BAD` throws, `OK` counts | agrees (SC-3) |
| (h) `* 99999999999 EXISTS` | the parser accepts it; `getNumber` throws `NumberFormatException` in `handleUntaggedResponse`; unchecked | agrees; see O-2 |

## 2. After the Throw

- **Exception:** a plain `MailException`, whatever the refusal says (`K9MailTransport.java:208-217`).
- **Nothing after the call runs:** the throw is at `BackupWorker.kt:475`; the watermark and record (`:483`), calendar (`:401`), count (`:405`) and progress (`:418`) are behind it.
- **Result:** retry at attempts 0 to 3 after 30, 60, 120 and 240 s, then `backoff_cap_exceeded`. This fits `WorkerRetry.kt` and the scheduler's exponential backoff from 30 s. Five uploads in about 7.5 minutes is right. So is the exception after a renewed login (`:534-537`).
- **Malformed reply:** `Result.failure` at once from the broad `catch` (`:160-163`).
- **Manual run:** "Error" / "Error during backup/restore: Error", without the reason. A waiting retry maps to no state (`MainViewModel.kt:269`), so the row keeps its last text.
- **What is held back: confirmed.** `BulkFetcher` walks an `EnumSet`, so the order is SMS, MMS, call log. The plan's table is right in every row.
- **AC-4, one message for each call: confirmed.** `convertMessages` adds at most one message for the cursor's row, and the loop makes one call for it.

## 3. Criteria and Rule 6

| Criterion | Judgment |
|-----------|----------|
| AC-1, AC-2 | Covered. The throw through the real library, the rest through the real worker |
| AC-3 | Covered by guards; see F-4 |
| AC-4 | Covered, below the app and with the worker |
| AC-5 | First half met, second half deferred: F-3 |
| AC-6 | My own search of `app/src/main` and the module agrees; O-3. "epoch ms" is corrected, and it was wrong for MMS |
| AC-7 | My own search finds the same places. `fetch` does not test its reply and the restore uses it: right |
| IC-1 | Smallest change. The list in `NOTICE` matches the module's seven commits; F-2 |
| IC-2 | Javadoc and contract agree |

**Rule 6:** each sentence has a test or a reading in section 13, and the kinds ("seen failing", "guard", "read") are honest. The new javadoc contradicts none of them.

## 4. The Scripted Server and the Tests

- **Socket:** port 0, bound to `127.0.0.1`. `close()` ends the listener and every connection; all threads are daemons.
- **No endless wait:** after 30 s of silence the server closes, and the client gets an I/O error. A server thread that dies closes its socket as well. Behind that stand the library's 30 s for connecting and 120 s for each read.
- **Plain text:** `imap://PLAIN:…` is the form the GreenMail test uses. The TLS floor applies only to TLS sockets. GreenMail is also the precedent for real sockets under Robolectric.
- **Exchange:** complete for this library: greeting with capabilities, `LOGIN` (no `AUTH=PLAIN` is offered), `LIST` for the delimiter, `STATUS`, `SELECT` with `EXISTS`, `NOOP`, `APPEND`, `UID SEARCH`. The first connection opened is the one the folder uses, so "1" in two tests is right.
- **The nine that fail first:** each fails today for the stated reason. A set-up error could not pass for it: `openFolder()` is evaluated outside `failureOf`'s `try`, and `judge` compares the text.
- **The six guards:** each documents what it says. The search guard shows Rule 6's accepted limit exactly: retry, nothing recorded, then the message twice.
- **U-086 and other classes:** backups run one after the other, never one inside another, and `TurnBench` is not used. `LateSmsHarness` sets up WorkManager, preferences and the SMS double as for the existing classes.

## 5. Injections

All seven apply, give the stated blob and restore. I derived the failing sets of all seven from the code; they agree with the tool.

- **M-3 (inside the loop):** `* 1 EXISTS` and `* BYE` now throw, so `untaggedLines…` and `connectionClosed…` fail. A refusal throws the same exception one step earlier, so the nine stay green. The malformed line throws before the injected test.
- **M-7 (`OK` without `APPENDUID` refused):** `okWithoutAppendUid_…` fails. `searchRefused…` passes its first assertion and fails at "searches … but was : 0".
- **M-5 (watermark first):** all four worker tests fail with the stated texts.

A loop that goes on after a refusal would be caught by `severalMessagesInOneCall_…` (its `received` list). Missing: F-4.

## 6. Steps and Decision Table

- **Counts agree everywhere:** 1058 `@Test` at `HEAD`, 15 in the new class (9 and 6), 1073; 107 and 108 files; 7 injections; 11 runs.
- **Order:** red run, fix, whole suite, then the injections. Pristine copies are checked by blob, and the output goes into the evidence.
- **Coverage:** `activity` is judged by the named 30 lines and the range 390 to 420, never by one figure. `mail`, `mail.transport` and `service` had the same figures in all three of BUG-045's reports.
- **The module:** `:app` depends on it, so the gate rebuilds it. Its classes are not in the coverage rules. No lint task runs, no dependency changes, and I found no check of `NOTICE`.
- **Conventions:** kept. No row is a repair; D5's single repeat is for infrastructure only. See F-1 and F-6.

## 7. Close-Out Conditions of CR-021

I4 gives what Z-1 and Z-2 need: the `git grep` line with its surroundings, and the verdict naming every test of AC-1 to AC-4. The repeat on `<end>` and the owner's answer are rightly left to the orchestrator.

## 8. Device Section

Possible, and honest: it says that the defect cannot be shown there and that the check is for regression only. `df` comes first; see F-5.

## 9. Replay

| Item | Result |
|------|--------|
| `ScriptedImapServer.kt`, `RefusedAppendTest.kt`, `bug051.py` from the plan's text | the three stated blobs |
| Start state | seven `ok` |
| Fix | four end blobs as stated; numstat `6 0`, `14 1`, `3 2`, `11 11`; `BackupWorker.kt` unchanged |
| M-1 to M-7 | seven stated blobs, seven clean restores |
| **Mismatches** | **none** |

## Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| BUG-051 plan and record | `sdlc/artifacts/build/sprints/sprint-025/` | Reviewed; specification |
| CNTR-MODERNIZATION-007 v3 (parts, Rule 6 in full) | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-007-mail-transport.md` | Binding rule |
| CR-021 (close-out, applier's check, part of the cascade) | `sdlc/artifacts/build/change-records/` | Close-out conditions |
| Decision appendix, ruling 191 | `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md` | Scope concerns |
| REQ-MODERNIZATION-020 (searched, not read in full) | `sdlc/artifacts/requirements/modernization/` | Interrupted uploads |
| BUG-045 plan (device section), plan review (part), evidence, tool (part) | `sdlc/artifacts/build/sprints/sprint-025/BUG-045/` | Precedent, coverage |
| `ImapFolder.java`, `ImapConnection.java`, `ImapStore.java`, `ImapList.java` (parts); `ImapResponseParser.java`, `ImapResponse.java`, `AlertResponse.java`, `NegativeImapResponseException.java` | `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/` | The defect and the pattern |
| `NOTICE`, `build.gradle`, Git history | `k9mail-vendored/` | IC-1 |
| `K9MailTransport.java`, `MailTransport.java`, `MessageConverter.java` (parts); `ConversionResult.java` | `app/src/main/java/com/zegoggles/smssync/mail/` | Adapter, port, one message for each row |
| `BackupWorker.kt`, `RestoreWorker.kt` (parts); `WorkerRetry.kt`, `BackupTurn.kt`, `BulkFetcher.java`, `BackupCursors.java` | `app/src/main/java/com/zegoggles/smssync/service/` | After the throw |
| `MainViewModel.kt`, `StatusPreference.java`, `DataTypePreferences.java`, `DataType.java` (parts); `WorkManagerScheduler.kt` (searched) | `app/src/main/java/com/zegoggles/smssync/` | Screen, watermark, backoff |
| `LateVisibleSmsFixtures.kt`, `BackupTurnFixtures.kt`; `RetryCapFixtures.kt`, `BackupImapStoreDelegateIntegrationTest.java` (parts) | `app/src/test/java/com/zegoggles/smssync/` | Harness, precedent |
| `app/build.gradle` (coverage) | `app/build.gradle` | What the gate covers |
