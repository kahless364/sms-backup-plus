---
artifact_type: implementation-log
story_id: "BUG-051"
verdict: "PASS"
agent: "Developer"
timestamp: "2026-12-25T00:37:38Z"
files_changed: 4
files_created: 2
tests_added: 15
tests_passing: 1071   # end gate: 1073 tests, 0 failures, 0 errors, 2 skipped
---

# Implementation Log: BUG-051

## Summary

A message the mail server refuses is now a failed upload: the vendored `ImapFolder.appendMessages` throws when the final reply to `APPEND` is not `OK`. Plan: `sdlc/artifacts/build/sprints/sprint-025/BUG-051/plan.md`, blob `0a638e00a24d9083beb64f3eff89c5f29ff6932b` (Amendment A2).

**Verdict: PASS for the build as ruled.** I0 to I3 ended as planned. In I4 the end gate passed, but one coverage total differed from the plan, so the session **stopped at row D9**; ruling 193 accepted the total, and I4 was then finished without a further Gradle run (section "Stop at D9 and the orchestrator's ruling 193"). No other row of section 8 fired. **The second half of AC-5 is not met by this build.** No device was used.

| Item | Value |
|------|-------|
| `START` | `5729b5f0e120e956d7cd6921cbd3066698bddf92` |
| Saved debug APK of the end gate (in the work folder, `apk/end-app-debug.apk`), sha256 | `91361f2712492174f4f3da0ad031394408f59ccd553e76d0d89b6c13dc3579fa` |
| Gradle runs; repeats; refusals | 13; none; `refusal=none` after each |
| State of the tree | the fixed state; no injection applied; nothing staged or committed |

## Files Modified

Start and end blobs are the plan's (`evidence/I2-suite.txt`, `evidence/I4-final.txt`).

| File | End blob | numstat | Why |
|------|----------|---------|-----|
| `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java` | `3424c53b3cf9dfe4beb60ca108103e7b4fb044b0` | `6 0` | The fix (`:1196-1201`) |
| `k9mail-vendored/NOTICE` | `c2cf4a7271ebcc6516c562b2417eee3029900b1b` | `15 1` | IC-1: the module's list of local changes |
| `app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java` | `761edcd89de154d5de34f9e77a87ffe05643244c` | `3 2` | Javadoc only (AC-6) |
| `app/src/main/java/com/zegoggles/smssync/mail/transport/MailTransport.java` | `5f439147e0ccdd7598a088c75baa41a9dd57b26f` | `11 11` | Javadoc only (AC-6, IC-2) |

`BackupWorker.kt` is unchanged (`d01ac664b88b0eee86022141b7987d602d714a28`). No existing test, build file or coverage floor was changed.

## Files Created

| File | Blob | Why |
|------|------|-----|
| `app/src/test/java/com/zegoggles/smssync/mail/transport/ScriptedImapServer.kt` | `e2593edac2d216b06472bd68dd78cc8e06c8df7b` | The scripted IMAP server on the loopback address |
| `app/src/test/java/com/zegoggles/smssync/mail/transport/RefusedAppendTest.kt` | `9e5b38d0fd08c300d1580236f1a58b9a14618111` | The 15 tests |
| `sdlc/artifacts/build/sprints/sprint-025/BUG-051/evidence/` | `tools/bug051.py`: `5c9da90b79999e71aa847c9c72f4dfdf674bae36` | The plan's tool and the results named below |

**Integration path (no new production unit, no changed signature):** `BackupWorker.backupCursors` (`:398`) calls `appendBatchAndUpdateWatermark`, which calls `K9MailTransport.appendMessages` (`:475`), which calls `ImapFolder.appendMessages` (`K9MailTransport.java:202`). Every upload passes the new test.

## Test Results

| Step | Result | Gradle's time | Evidence (`evidence/`) |
|------|--------|---------------|------------------------|
| I0, baseline gate | `exit=0`; 107 files, 1058 tests, 0 failures, 0 errors, 2 skipped | 1 min 22 s | `I0-start.txt`, `I0-gate.txt`, `I0-coverage.txt`, `I0-lines.txt` |
| I1, red run on the unchanged production code | `exit=1`; 15 cases, nine failed with the planned texts, six guards passed; `matches` | 32 s | `I1-red.txt` |
| I2, the whole suite after the fix, before any injection | `exit=0`; 108 files, **1073 tests, 0 failures, 0 errors, 2 skipped**; the 15 pass | 1 min 41 s | `I2-suite.txt` |
| I3, nine injections | all nine as planned, see below | 21 to 47 s each | `M-1.txt` to `M-9.txt` |
| I4, end gate | `exit=0`; 108 files, **1073 tests, 0 failures, 0 errors, 2 skipped**; `cover end OK` | 1 min 30 s | `I4-gate.txt`, `I4-coverage.txt`, `I4-lines.txt`, `I4-final.txt` |

### The red run (I1) and the times of the new class

The loopback sockets worked in every run. No test came near a bound (30 s in the server, 120 s in the library). Times in seconds.

| Test | Red run | Seen in the red run | I1 | I2 | I4 |
|------|---------|---------------------|----|----|----|
| `noAfterTheText_isAFailedUpload` | failed | no exception was thrown; returned D+0 | 0.046 | 0.129 | 0.104 |
| `badAfterTheText_isAFailedUpload` | failed | the same | 0.033 | 0.108 | 0.086 |
| `noInsteadOfTheGoAhead_isAFailedUpload_andTheTextIsNotSent` | failed | the same | 0.039 | 0.093 | 0.075 |
| `refusalThatNamesALogin_isStillAMailException` | failed | the same | 0.035 | 0.105 | 0.087 |
| `refusalUnderAnotherTag_isAFailedUpload` | failed | the same | 0.035 | 0.130 | 0.079 |
| `afterARefusal_theNextUploadUsesTheSameConnection` | failed | the same | 0.034 | 0.070 | 0.086 |
| `severalMessagesInOneCall_theSecondRefused_theCallFails` | failed | no exception was thrown; returned D+2 | 0.044 | 0.085 | 0.062 |
| `refusedSms_leavesNoTrace_andTheNextBackupTakesIt` | failed | success, 1 backed up; watermark D+0; 1 recorded; on the server [] | 2.890 | 0.382 | 0.378 |
| `secondOfThreeSmsRefused_theFirstCounts_theOthersWaitForTheNextBackup` | failed | success, 3 backed up; watermark D+2; 3 recorded; on the server [0, 2] | 0.128 | 0.242 | 0.224 |
| `okWithAppendUid_isStored_withoutASearch` | passed (guard) | - | 0.053 | 0.105 | 0.064 |
| `okWithoutAppendUid_isStored_andTheMessageIsLookedUp` | passed (guard) | - | 0.033 | 0.082 | 0.085 |
| `untaggedLinesBeforeTheOk_decideNothing` | passed (guard) | - | 0.034 | 0.103 | 0.074 |
| `connectionClosedBeforeTheReply_isAnIoError` | passed (guard) | - | 0.038 | 0.086 | 0.089 |
| `searchRefusedAfterTheOk_theUploadFails_andIsRepeated` | passed (guard) | - | 0.090 | 0.171 | 0.184 |
| `malformedReply_failsTheBackupAtOnce_andLeavesNoTrace` | passed (guard) | - | 0.089 | 0.181 | 0.167 |
| The class | | | 4.223 | 2.081 | 1.853 |

### The injections (I3)

Each was applied to the fixed files, its blob checked, run (the new class only), restored from the pristine copy, and the restored blobs checked; both checks are in the injection's evidence file. The observed set was the expected set each time; every other test passed.

| Id | Fault | Failed, as planned | Seen | Verdict | Gradle's time |
|----|-------|--------------------|------|---------|---------------|
| M-1 | The status test removed (the defect) | the nine of the red run | the texts of the red run | detected | 22 s |
| M-2 | The test made for `NO` only | `badAfterTheText_…` | returned D+0 | detected | 22 s |
| M-3 | The same test also inside the loop | `untaggedLines…`, `connectionClosed…` | thrown at `[1, EXISTS]`; "BYE, Shutting down" instead of "IO Error" | detected | 21 s |
| M-4 | The adapter catches the refusal and returns the date | the nine, and `searchRefused…` | the texts of the red run; success, 1 backed up | detected | 32 s |
| M-5 | Watermark and record written before the upload | the four with the worker | watermark D+0 (the held-back test: D+1) with nothing stored for it | detected | 43 s |
| M-6 | The connection closed at a refusal | `afterARefusal_…` | "open() called after close()" | detected | 47 s |
| M-7 | An `OK` without `APPENDUID` taken for a refusal | `okWithoutAppendUid_…`, `searchRefused…` | thrown at `[OK, stored]`; no search made | detected | 23 s |
| M-8 | The status word compared with regard to case | `okWithAppendUid_…` | thrown at `[ok, …]` | detected | 22 s |
| M-9 | The test made only for a reply with a text | `afterARefusal_…` | returned D+0 | detected | 22 s |

Not detected by any test, as the plan states: a foreign `OK`, or one instead of the go-ahead, taken for this message's (SC-3).

## Regression Results

The whole suite passes with no existing test edited: 1058 tests at the start, 1073 at the end, 2 skipped both times.

| Package | I0 | I4 |
|---------|----|----|
| `activity` | 418 of 1023 | 419 of 1023 (range: 390 to 420; `cover end OK`) |
| `mail` | 600 of 746 | 600 of 746 |
| `mail.transport` | 241 of 287 | **314 of 357**; production code alone 244 of 287 |
| `preferences` | 481 of 574 | 481 of 574 |
| `service` | 1474 of 1645 | 1474 of 1645 |

Of the timing-dependent lines of `MainViewModel.kt`, `:269` and `:312` were missed at I0, `:312` at I4 (`I0-lines.txt`, `I4-lines.txt`).

## Stop at D9 and the orchestrator's ruling 193

- **What was seen:** at I4 the line total of package `mail.transport` was 357 instead of 287. Row D9 ("another total") is a stop. The session ended there and reported; the log held only its I0 entry.
- **Cause:** the 70 further lines are the test helper `ScriptedImapServer.kt` (70 of 70 covered). One of the class folders the coverage tasks read (`app/build.gradle`, `jacocoClassRootPaths`, entry `asm`) also holds the compiled test classes, and the only pattern that leaves them out is `**/*Test*.*` (`jacocoFileFilter`). `RefusedAppendTest` matches it, `ScriptedImapServer` does not.
- **Figures** (`evidence/I4-coverage-note.txt`, extracted from the report the end gate left):

| `mail.transport` | Lines | Share |
|------------------|-------|-------|
| As the gate reads it, with the helper | 314 of 357 | 88.0 % |
| Production code alone | 244 of 287 | 85.0 % |
| At I0 | 241 of 287 | 84.0 % |

- **Older than this work item:** 18 source files that exist only under `app/src/test` are in the coverage report, 837 lines together, this helper included.
- **Ruling 193 (orchestrator, 2026-12-24):** the total is accepted as explained; nothing is renamed and no filter is changed; the condition goes to BUG-039 as a new item. I4 is finished without a Gradle run.
- **The plan is wrong in this one point:** its section 3 says the class folders are "the app's three only", and I4 expects "every total as at I0". The plan was not edited.

## What Is Shown, and by What

**Shown by a test that was seen failing:**

| What | By |
|------|----|
| AC-1: a tagged `NO` makes the upload throw; no success; watermark, record and count do not move; the next backup takes the SMS | `noAfterTheText_…`, `refusedSms_…` (I1, M-1, M-4; the caller's order: M-5) |
| AC-2: `BAD`, and `NO` instead of the go-ahead | `badAfterTheText_…` (I1, M-2), `noInsteadOfTheGoAhead_…` (I1, M-1) |
| AC-4: of three SMS the second refused: watermark and record hold the first, the next backup takes the other two; several messages in one call: the call fails | `secondOfThreeSmsRefused_…` (I1, M-1, M-5), `severalMessagesInOneCall_…` (I1, M-1) |
| The connection stays usable after a refusal; a refusal without a text | `afterARefusal_…` (I1, M-6, M-9) |
| A refusal whose text names a login is a `MailException`; a refusal under another tag counts | `refusalThatNamesALogin_…`, `refusalUnderAnotherTag_…` (I1, M-1) |
| AC-3, and the place of the test: an `OK` without `APPENDUID`, an `ok` in small letters, untagged lines, a closed connection | the guards, seen failing under M-7, M-8 and M-3 |

**Rests on a guard** (passes before and after the fix; behavior that is older and accepted, not cured):

- The second upload after a refused search: `searchRefusedAfterTheOk_…` (seen failing under M-4, M-5, M-7).
- The malformed reply, which fails the backup at once without a retry: `malformedReply_…` (seen failing under M-5).

**Only read, not tested here:**

- The table of the plan's section 6 (AC-7).
- The order of the types, and so that a refused SMS holds back all MMS and calls; that a refusal repeats in every backup.
- What the screen shows during the retries and at the end.
- The retry after a renewed login ("auth_error_after_refresh").
- SC-3: an `OK` under another command's tag, or instead of the go-ahead, counts as stored.
- `BAD` in place of the go-ahead (the same statement as `NO`).
- A login broken off before the credentials are asked for.
- "From the returned date and no other": the existing watermark tests use the same date for both.
- `RequiresLoginException` thrown by the upload itself.
- The unit of the MMS date (seconds).
- The same-date gap for MMS and calls, SC-2.

## Acceptance Criteria

| Criterion | State |
|-----------|-------|
| AC-1, AC-2, AC-4 | Met, by tests seen failing |
| AC-3 | Met, by guards seen failing under M-3, M-7 and M-8 |
| AC-5 | **Not reported as met**, see below |
| AC-6 | Met: javadoc of the port and the adapter corrected; the other comments are true after the fix (plan, section 3, read) |
| AC-7 | Met by reading: plan, section 6 |
| IC-1 | Met: six lines, listed in `k9mail-vendored/NOTICE` |
| IC-2 | Met: javadoc here; contract v3 by CR-021 |

AC-5: first half met (read: what the owner sees and which result comes back); second half not met by the build: a message refused every time makes every later backup of what is behind it fail, an automatic backup tells the owner nothing and a manual one gives no reason; deferred to the product owner (SC-1, ruling 191).

## Contract Adherence

**CNTR-MODERNIZATION-007 v3, Rule 6 "Confirmed append".** No deviation from the contract. Test lines are in `app/src/test/java/com/zegoggles/smssync/mail/transport/RefusedAppendTest.kt`.

| Clause | Code | Shown by |
|--------|------|----------|
| Returns only after every message is stored; only a tagged `OK` counts | `ImapFolder.java:1196-1201`, behind the loop that ends at `:1194` | `:60`, `:68`, `:75`, `:90`, `:100`, `:116`, `:144` |
| Return value: the highest date, no clock time | `K9MailTransport.java:198-208`; signature `MailTransport.java:87` | `:128`, `:136`; the MMS unit by reading |
| Throws on a refusal, a failed connection or an unreadable reply | `ImapFolder.java:1198`; its `catch (IOException)` | `:60`, `:68`, `:75`, `:152`, `:209` |
| A refused `APPEND` is a `MailException`, whatever its text | `K9MailTransport.java`, last `catch` of `appendMessages` | `:83` |
| Caller: only after a normal return, from the returned date | `BackupWorker.kt:475`, `:483`; the count `:405` | `:163`, `:179`, `:194`, `:209` (M-5); "no other date" by reading |
| Earlier calls stand | `BackupWorker.kt:483`, for each message | `:179` |
| Accepted limits and known gaps | unchanged by this build | `:90`, `:194`, `:209`, `:179`; the rest by reading |

**For CR-021's close-out (Z-1, Z-2)**, as saved in `evidence/I4-final.txt`; one line, `grep-exit=0`, between the end of the loop and the `APPENDUID` comment, read from the working tree:

```text
k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java:1197:                if (response.size() < 1 || !ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.OK)) {
```

## Runtime Claims

- **Claim:** When the server closes the connection before the final reply to `APPEND`, the upload fails with an I/O error and is not taken for stored.
  - **Class:** crash/interrupt resilience
  - **Probe design:** The real adapter, `ImapFolder`, `ImapConnection` and parser talk over a real loopback socket to a server that takes the message's text and then closes, once after a `BYE` and once without. This is the real path; only the server is a double. Falsifiable: under M-3 the test fails. Limits: a closed connection, not one that hangs (BUG-049); Robolectric, not a device; no TLS.
  - **Probe command + raw output:** `./gradlew --console=plain :app:testDebugUnitTest --tests com.zegoggles.smssync.mail.transport.RefusedAppendTest`; from `evidence/M-3.txt` (that command, with the fault) and `evidence/I2-suite.txt` (the whole suite, fixed):
    ```text
    ok  failed 0.08 s connectionClosedBeforeTheReply_isAnIoError
          … expected: IO Error
    ok  passed 0.086 s connectionClosedBeforeTheReply_isAnIoError
    ```
- **Claim:** After a refusal, early or late, the connection is in step: the next message goes out on the same connection and is stored.
  - **Class:** concurrency/races
  - **Probe design:** Client and server run on threads of their own over a real socket. One upload is refused before its text, one after it, the third is accepted; the server records the connection's number for each `APPEND`. A reply or a text left over would put the third upload out of step. Falsifiable: it fails in the red run and under M-1, M-4, M-6 and M-9. Limit: one scripted server; what a real mail server sends is not known.
  - **Probe command + raw output:** the same command; from `evidence/M-6.txt` and `evidence/I2-suite.txt`:
    ```text
    ok  failed 0.104 s afterARefusal_theNextUploadUsesTheSameConnection
          java.lang.IllegalStateException: open() called after close(). …
    ok  passed 0.07 s afterARefusal_theNextUploadUsesTheSameConnection
    ```

The retry delays (30, 60, 120, 240 s) are not claimed as observed: the tests see that a retry is asked for, not the waiting.

## Notes

**Deviations and remarks:**

- The plan's opening block (section 7.0) and the two command lines of I3 were kept in script files in the work folder and sourced by the calls, not pasted each time. The text is the plan's.
- I0 was made in two calls: the start record, then the gate.
- From M-2 on the console showed a filtered view (the evidence files are complete), and each call ended with one more `bug state fixed`: no line but `ok` each time (console only, not saved).
- After the stop, the existing coverage report, `app/build.gradle` and the state of the tree were read to find the cause. Nothing was run or edited before the ruling. `I4-coverage-note.txt` was made after it, by a short script that is not kept; it only reads the report.
- **Gradle's daemon:** the stop report said that it might still be idling. That was wrong: the project sets `org.gradle.daemon=false`, and each run's log says that a single-use daemon is stopped at the end of the build. After the ruling `gradlew --status` and `gradlew --stop` found none (`evidence/I4-daemon.txt`).
- Of the production files, the parts the change touches or passes through were read before the build, not each file in full; the plan's blobs fix their content.
- The four coverage and lines files (`I0-` and `I4-`) are written by the plan's commands directly, not through `sanitize.py`; the final scan covers them.

**Not verified:** what any real mail server sends; the screen's texts during the retries; anything on a device (the regression check of an ordinary backup is the orchestrator's: plan, section 9).

**For the orchestrator's commit, beyond the plan's list:** `evidence/I4-coverage-note.txt`, `evidence/I4-daemon.txt`, `evidence/I4-scan.txt`.

## Phase Completion Report
---
story_id: "BUG-051"
phase: "implementation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/BUG-051/implementation-log.md"
story_status: "in-progress"
current_build_phase: "implementation"
files_changed:
  - "k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java"
  - "k9mail-vendored/NOTICE"
  - "app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java"
  - "app/src/main/java/com/zegoggles/smssync/mail/transport/MailTransport.java"
  - "app/src/test/java/com/zegoggles/smssync/mail/transport/ScriptedImapServer.kt"
  - "app/src/test/java/com/zegoggles/smssync/mail/transport/RefusedAppendTest.kt"
tests_run: 1073
tests_passed: 1071
errors: []
notes: "2 skipped, 0 failures. Stopped at row D9 in I4 (mail.transport counts 357 lines, 70 of them a test helper); accepted by ruling 193. AC-5: first half met by reading, second half not met by the build, deferred to the product owner (SC-1, ruling 191)."
---

## Addendum by the Orchestrator After the Reviews and QA (2026-12-24)

Asked for by the code review (C-1, C-2) and by QA (corrections 1 to 3); nothing else in the log is changed.

- **Four more entries for the "Only read" list:** that the message's text is not sent after a refusal that comes instead of the go-ahead (the check at `RefusedAppendTest.kt:78` cannot fail, because the scripted server records received text only after a "+" step; code review S-1, handed to the follow-up work item); the count of backed-up items during the refused run itself; that a message refused with `NO [TRYCREATE]` is uploaded by the retry, which creates the folder; and that no test sends a `BAD` through the worker (the `BAD` cases are tested at the adapter).
- **AC-5: "deferred to the product owner" is overtaken.** While this build ran, the product owner decided (decision appendix, Record 88: PO-U, PO-V, PO-W): the rule "stop and retry, skip nothing" stays; a follow-up work item of this sprint makes a refused message hold back only its own kind, shows the server's reason after a manual backup, and notifies the owner when automatic backups have failed for about a day. AC-5's second half is still not met by this build; it is built by that follow-up.
- **Device:** the orchestrator's regression check is in `evidence/device-check.txt` (an ordinary upload still ends in "Successfully backed up 1 item." with this build; no refusal was seen).
