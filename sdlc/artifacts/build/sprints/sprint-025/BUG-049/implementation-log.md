---
artifact_type: implementation-log
story_id: "BUG-049"
verdict: "PASS"                        # both sessions ended as planned; the stop at I2 (row D2) was answered by ruling 218
agent: "Developer"
timestamp: "2026-12-26T03:08:01Z"
files_changed: 8
files_created: 2
tests_added: 10
tests_passing: 1114
---

# Implementation Log: BUG-049

## Hand-Over (kept current; read this first)

| Item | State |
|------|-------|
| Session | **2 of 2, ended as planned: after I4.** The implementation phase is complete; nothing of the plan's steps is open |
| Last finished step | **I4, the end gate** (run 24 of the build, the plan's run 23): `BUILD SUCCESSFUL in 3m 1s`, `exit=0`, `refusal=none`, `files=113 tests=1116 failures=0 errors=0 skipped=2`, `RESULT run=FIXED cases=10 expected-failures=0 matches` (`I4-gate.txt`); the coverage record, `RESULT newmissed none`, the thirteen close-out searches, the saved APK, the end checks and the privacy scan |
| Next step | The orchestrator's: the commit of the files named under "Files for the Orchestrator's Commit", the reviews, the device check of the plan's section 10, the close-out edits of CR-023 |
| What happened on the way | **Session 1:** I2's first suite run (run 3) had one failure in an existing test and the session stopped on row D2; ruling 218 allowed one repeat on the unchanged tree; the repeat (run 4) was green. **The plan's run numbers are shifted by one from there:** session 1 made 17 Gradle runs, session 2 made 7 (runs 18 to 24). **Session 2:** no row of the decision table fired; no run was repeated |
| `START` | `4d61204031656062931fe2bd1529b7cf6cd1f33a` (HEAD is unchanged; nothing is staged or committed: `I4-end.txt`) |
| Plan | `sdlc/artifacts/build/sprints/sprint-025/BUG-049/plan.md`, blob `eb67d59ea38de0f9252edc54ab9aad3fc591e7ca` (Amendment A4) |
| Tool | `sdlc/artifacts/build/sprints/sprint-025/BUG-049/evidence/tools/bug049.py`, blob `0c75d813132f131f8504f5d7687524193af5ea0c` |
| State of the tree | **the fixed state** (`I4-final.txt`: `bug state fixed`, ten lines `ok`; eight ` M` and one `??` under `app` and `k9mail-vendored`, nothing else; the eight numstat pairs; `1116`). The blobs are in "Files Modified" and "Files Created" |
| Pristine copies | nine files `fixed-…` in the work folder the brief names, written by `bug fix`; each `inject` and each `restore` checked their blobs (`M-1.txt` to `M-16.txt`, `R-86-6.txt`, `R-86-13.txt`, `R-51-5.txt`) |
| Injection applied | **none.** Every one of the nineteen was restored in the call that applied it |
| The tool's count of injections | **applied 19, restored 19, judged `matches` 19, `DOES NOT MATCH` 0** (`I3-end-session2.txt`, counted from the `APPLIED`, `RESTORED` and `RESULT` lines of the nineteen evidence files) |
| Gradle runs | **24 in all:** session 1: I0, I1, I2 (stopped), I2 again (the one repeat, by ruling 218), M-1 to M-13; session 2: M-14, M-15, M-16, R-86-6, R-86-13, R-51-5, I4. **One repeat in all** (run 4); none in session 2 (`I4-end.txt`) |
| The known timing fault (ruling 218 (5)) | `AuthPreferencesTest.u035_oauth2User_notLoggedOut_tokensAvailableAfterMigration` **failed in 1 run** (run 3) **of the 4 runs of the whole suite** (runs 1, 3, 4 and 24). It passed at I4. The injection runs do not execute its class |
| Processes | `./gradlew --status` at the end: "No Gradle daemons are running" (`I4-end.txt`). The count of the machine's Java processes was 0 (read from the console only) |
| The saved debug APK | in the work folder the brief names, as `apk/end-app-debug.apk`; SHA-256 `ca8d833294c574e4af7d30c13d84e88945acf651a801804e5faa373231f7c232` (`I4-final.txt`; the build's output file has the same hash: `I4-end.txt`) |

## Summary

**Both parts of the cure are in the working tree, uncommitted, with every blob as the plan has it,** and all nineteen
planned failure injections were detected with exactly their planned sets and texts.

Session 1 ran I0 to I3 as far as M-13. I0 and I1 ended exactly as the plan expects. At I2 the tool applied the fix
(edits E-1 to E-21); every blob and numstat pair is the plan's. The first run of the whole suite on the complete
change had **1116 tests, 1 failure, 0 errors, 2 skipped:** all ten tests of the new class passed, and the existing
test `AuthPreferencesTest.u035_oauth2User_notLoggedOut_tokensAvailableAfterMigration` failed. The session stopped on
row D2. **Ruling 218** judged that failure a timing fault of the existing test (by reading, not proven) and allowed
one repeat on the unchanged tree. **The repeat: 1116 tests, 0 failures, 0 errors, 2 skipped;**
`RESULT run=FIXED cases=10 expected-failures=0 matches`; the coverage totals of `service` (1697) and
`mail.transport` (367) and all five `FILE` lines' `lines=` are the plan's; `RESULT newmissed none` against a real
report. Then the thirteen injections M-1 to M-13, one at a time: each made exactly the planned tests fail with the
planned texts, and each was restored.

Session 2 found the tree as session 1's hand-over says (`I3-check.txt`) and ran the rest: **M-14, M-15, M-16** and the
three injections of earlier work items, **R-86-6, R-86-13, R-51-5:** six times `matches`, each restored, the tree
checked after each restore. Then **I4, the end gate: `BUILD SUCCESSFUL`, 1116 tests, 0 failures, 0 errors,
2 skipped,** with the test task executed (`--rerun`); `RESULT run=FIXED cases=10 expected-failures=0 matches`;
coverage `service` 1535 of 1697 and `mail.transport` 325 of 367; `RESULT newmissed none` against a real report; the
thirteen searches of the change record's close-out with the planned counts; nothing changed under the design, the
requirements or the change records. **No test, wait, limit, injection, tool or production line was adjusted at any
point of either session.**

**Neither AC-1 nor AC-2 is met in full, by decision (rulings 208 to 215), and this log does not report either as
fully met:** the section "Acceptance Criteria" has the plan's sentences word for word. Nothing was run on a device,
on Android or over TLS in this build.

## I0 — Start (run 1)

Evidence: `evidence/I0-start.txt`, `evidence/I0-gate.txt`, `evidence/I0-coverage.txt`, `evidence/I0-lines.txt`, `evidence/I0-missed.txt`.

| Start condition | Result |
|-----------------|--------|
| C1 | HEAD is `START`; nothing before `porcelain-end`; `ancestor-exit=0`; nothing before `changed-since-end` |
| C2 | `status: implemented` (CR-023); `CR-024: status: implemented`; the four searches `1`, `1`, `0`, `1`; ten times `yes` |
| C3 | Rulings 208 to 215 as the brief and the item's notes state them (216 and 217 are no start conditions) |
| C4 | U-085, U-086, BUG-051: `status: done`; `1106` tests; "No Gradle daemons are running" |
| C5 | The brief names a work folder outside the repository (not named here) |
| The tool | blob `0c75d813132f131f8504f5d7687524193af5ea0c`; `bug state start`: ten lines `ok`, `state-exit=0` |

Baseline gate (`I0-gate.txt`): `BUILD SUCCESSFUL in 1m 31s`, `exit=0`, `refusal=none`, `files=112 tests=1106 failures=0 errors=0 skipped=2`.

Coverage at I0 (`I0-coverage.txt`, `I0-lines.txt`, `I0-missed.txt`):

| Package | Observed | The plan's expectation |
|---------|----------|------------------------|
| `activity` | 419/1023, `RESULT cover end OK`, `cover-exit=0` | 390 to 420 of 1023 |
| `mail` | 600/746 | 600 of 746 |
| `mail.transport` | 314/357 | 314 of 357 |
| `preferences` | 490/583 | 490 (or 485) of 583 |
| `service` | 1514/1679 | 1514 of 1679 |

| `FILE` line at I0 | The plan's |
|-------------------|------------|
| `BackupWorker.kt lines=197 missed=10` | the same |
| `WorkerCancellation.kt lines=9 missed=2` | the same |
| `K9MailTransport.java lines=245 missed=43` | the same |
| `MailTransport.java lines=0 missed=0` | the same |
| `ScriptedImapServer.kt lines=70 missed=0` | the same |

No row of the decision table fired.

## I1 — Red (run 2)

Evidence: `evidence/I1-red.txt`. The tool wrote `HungConnectionTest.kt` from the plan's text and applied S-1 to S-6:
twenty lines `ok`, `tests-exit=0`. The production code was untouched. `BUILD FAILED in 1m 21s`, `exit=1`,
`refusal=none`, `files=1 tests=10 failures=8 errors=0 skipped=0`; **`RESULT run=RED cases=10 expected-failures=8 matches`**,
`judge-exit=0`. The class took 47.289 s.

| Test | Label | Before the fix (I1) | What the failure said |
|------|-------|---------------------|-----------------------|
| `cancelledWhileItWaitsForTheServer_endsCancelled_andTheNextBackupIsServed` | fails first | failed, 10.255 s | "end of the cancelled backup": expected `cancelled`, was `still runs` |
| `cancelledDuringAnUploadTheServerConfirmsInTime_theMessageCounts_andIsNotUploadedAgain` | guard | passed, 0.735 s | - |
| `cancelledInTheSecondAttemptAfterARefusedLogin_theSecondTransportIsClosedToo` | fails first | failed, 11.079 s | "end of the backup that was cancelled in its second attempt": was `failure(auth_error_after_refresh)` |
| `secondAttemptFailsWhileTheRunIsNotCancelled_keepsItsMapping_andItsTransportIsClosedOnTheRunsThread` | fails first | failed, 0.164 s | "closes of the second transport": was `closed 0 time(s)` |
| `afterABackup_noConnectionOfTheRunIsLeftOpen` | fails first | failed, 3.505 s | "connections of the run after its end": was `2 of 3 still open` |
| `afterARefusedBackup_noConnectionOfTheRunIsLeftOpen` | fails first | failed, 3.162 s | the same text |
| `closedTransport_makesNoNewConnection_andItsCallsFailAtOnce` | fails first | failed, 0.151 s | "checkSettings() after close()": was `returned normally` |
| `afterClose_everyLaterOperationFailsWithAMailException_alsoOnAFolderThatWasOpen` | fails first | failed, 0.149 s | "the first upload after close()": was `returned normally` |
| `serverThatNeverEndsItsAnswer_theUploadFailsAtTheLimit_andTheNextBackupTakesTheSms` | fails first | failed, 8.249 s | "why the upload ended": was `[the connection ended first: readStringUntil(): end of stream reached]` |
| `answerThatComesInTime_isNotCutOff_thoughTheUploadTakesLongerThanTheLimit` | guard | passed, 9.173 s | - |

The waits that fired in the red run are the planned ones and each named itself: `TurnRun.finish()` after 10 s
("still runs"), the double's own limit of 6 s behind the second attempt, the trickle's end after 8 s. No row fired.

## I2 — The fix, and the whole suite before any injection (run 3): STOPPED, row D2

Evidence: `evidence/I2-suite-first.txt` (the stopped run; renamed from `I2-suite.txt` before the repeat: the blobs of `fix`, the numstat pairs, Gradle's time and exit, the refusal check,
the totals for each class, the tool's verdict), `evidence/I2-stop.txt` (the failing test, the state of the tree
after the stop, the daemon check).

**The fix as applied** (`I2-suite-first.txt`): `bug fix`: the ten `tests` blobs `ok`, the ten `fixed` blobs `ok`, the nine
pristine copies `ok`, `fix-exit=0`. `git diff --numstat`: `9 0` (`K9MailTransport.java`), `24 0` (`MailTransport.java`),
`10 2` (`BackupWorker.kt`), `61 0` (`WorkerCancellation.kt`), `15 2` (`ScriptedImapServer.kt`), `19 0` (`NOTICE`),
`108 3` (`ImapConnection.java`), `52 1` (`ImapStore.java`); no other line except Git's note about line ends.

**The suite:** `BUILD FAILED in 2m 54s`, `exit=1`, `refusal=none`,
**`files=113 tests=1116 failures=1 errors=0 skipped=2`** (the plan expects `failures=0`).

**The new class in the suite:** `tests=10 failures=0 errors=0 skipped=0`, 18.496 s.

| Test of `HungConnectionTest` | In the suite (I2) |
|------------------------------|-------------------|
| `cancelledWhileItWaitsForTheServer_…` | passed, 2.358 s |
| `cancelledDuringAnUploadTheServerConfirmsInTime_…` | passed, 0.817 s |
| `cancelledInTheSecondAttemptAfterARefusedLogin_…` | passed, 2.407 s |
| `secondAttemptFailsWhileTheRunIsNotCancelled_…` | passed, 0.214 s |
| `afterABackup_noConnectionOfTheRunIsLeftOpen` | passed, 0.5 s |
| `afterARefusedBackup_noConnectionOfTheRunIsLeftOpen` | passed, 0.242 s |
| `closedTransport_makesNoNewConnection_andItsCallsFailAtOnce` | passed, 0.639 s |
| `afterClose_everyLaterOperationFailsWithAMailException_…` | passed, 0.236 s |
| `serverThatNeverEndsItsAnswer_…` | passed, 1.826 s |
| `answerThatComesInTime_isNotCutOff_…` | passed, 9.23 s |

**The tool's verdict:** ten lines `ok … passed`, then `BAD Gradle ended with ['exit=1']`,
`RESULT run=FIXED cases=10 expected-failures=0 DOES NOT MATCH`, `judge-exit=1`.

### The stop at I2

**The failing test** (`I2-stop.txt`; `I2-suite-first.txt`: `com.zegoggles.smssync.preferences.AuthPreferencesTest tests=46 failures=1 errors=0 skipped=1 6.44 s`):

```
AuthPreferencesTest > u035_oauth2User_notLoggedOut_tokensAvailableAfterMigration FAILED   (0.251 s)
com.google.common.truth.AssertionErrorWithFacts: expected: oauth2-access
but was : null
	at …AuthPreferencesTest.u035_oauth2User_notLoggedOut_tokensAvailableAfterMigration(AuthPreferencesTest.java:931)
```

At I0 the same class had `tests=46 failures=0 errors=0 skipped=1` (`I0-gate.txt`).

**What the test does** (read in `app/src/test/java/com/zegoggles/smssync/preferences/AuthPreferencesTest.java:883-936`;
story U-035, AC-6). It puts two OAuth2 tokens into the legacy part of an in-memory secret store, calls
`CredentialMigrationGate.prepare()`, hands `secretStore.migrateFromPlaintext()` followed by
`CredentialMigrationGate.signalComplete()` to a thread of an executor, and on a second thread reads
`authPreferences.getOauth2Token()`, which waits for the gate. It then asserts that the token read is the migrated
one. It uses no mail transport, no worker and no socket.

**What was read, and is not established by any run:**

- None of the eight changed files is in the packages `preferences` or `auth`, and the test's class imports nothing of
  the mail transport or the worker.
- The gate is a static of the process (`app/src/main/java/com/zegoggles/smssync/preferences/CredentialMigrationGate.java:90-98`).
  `awaitIfNeeded()` returns at once when `migrationComplete` is true (`:145`). `App.onCreate()` also prepares the gate
  and hands a migration to a background thread that calls `signalComplete()` when it is done
  (`app/src/main/java/com/zegoggles/smssync/App.java:200-212`), and the test's `@Before` resets the gate after the
  application object exists (`AuthPreferencesTest.java:33-43`). **A possible cause by reading:** a `signalComplete()` of
  the application's own background task that arrives after the test's reset and before the test's reader asks sets
  `migrationComplete`, the reader does not wait, and it reads before the test's own migration has run: `null`. The
  failing test took 0.251 s, so its reader did not run into the 5 s of its join or the gate's 10 s. That race
  would exist at `START` as well. **It is a reading, not a finding:** the class's captured output holds no line of
  the gate, and the test was not run again.
- The test was the second of 46 in its class's result file. Its class ran from 02:09:57.6 to 02:10:04.1 (UTC), while
  `HungConnectionTest` ran in another test process from 02:09:52.0 to 02:10:10.5 (read from the result files of the
  run, which the next run removes; console only). Whether the load of the new class moved the timing was not tried.

**What was not done, by the row:** no second run of the suite or of the class, no edit of the test, no change of a
wait, a limit, the tool or the production code, no injection.

### The coverage step of I2 is void

`:app:jacocoTestReport` did not run, because the test task before it failed (no line of that task in Gradle's log:
`I2-stop.txt`). The plan's `cov` and `newmissed` lines stood behind the run without a condition and ran all the same:

- `I2-coverage.txt` was empty; `I2-lines.txt` and `I2-missed.txt` each held a Python traceback
  ("No such file or directory" for the coverage report) with `cover-exit=1`, and no `FILE` or `MISSED` line.
- **`newmissed` then printed `RESULT newmissed none`, `newmissed-exit=0`. That is no result:** it compared I0's
  missed lines with a file that holds no `MISSED` line at all.
- The two tracebacks held a path of the user profile (lines 8 and 11 of `I2-lines.txt`, lines 11 and 14 of
  `I2-missed.txt`; row D10). **All four files were moved out of the repository** into the work folder and are no
  evidence. No coverage total, no `FILE` line and no `newmissed` verdict exists for I2.

### Ruling 218, and the repeat of I2 (run 4 of the session)

Ruling 218 (the eleventh orchestrator note of 2026-12-25 in the item's Implementation Notes) answers the stop:
the failure is judged a timing fault of that existing test, by reading, not proven; **the suite of step I2 is run
once more on the unchanged tree, with the plan's command;** from here on a failure of exactly this test with exactly
this message in a run of the whole suite is "not conclusive: known timing fault of an existing test" with one repeat
of that step; after a Gradle run whose test task failed the coverage and `newmissed` lines are not run; the move of
the four void files stands; every run in which this test failed is counted in this log.

**The plan's run numbers shift by one from here:** the repeat is run 4 of the session, M-1 is run 5 and M-13 is
run 17. The steps keep the plan's names.

**The state before the repeat** (`evidence/I2-check.txt`): HEAD is `START`; the plan's blob and the tool's blob as
above; `bug state fixed`: ten lines `ok`, `state-exit=0`; nothing staged; no injection applied; "No Gradle daemons
are running".

**The files' names:** the stopped run's evidence is `evidence/I2-suite-first.txt` (renamed from `I2-suite.txt`,
content unchanged); the repeat's result has the plan's names (`I2-suite.txt`, `I2-coverage.txt`, `I2-lines.txt`,
`I2-missed.txt`, `I2-newmissed.txt`). The repeat cannot call `bug fix` a second time (the fix is applied), so the
blob lines at the head of the repeat's `I2-suite.txt` are those of `bug state fixed` and the numstat pairs.

### The repeat's result (run 4): green

Evidence: `evidence/I2-suite.txt`, `evidence/I2-coverage.txt`, `evidence/I2-lines.txt`, `evidence/I2-missed.txt`,
`evidence/I2-newmissed.txt`.

- **The tree:** `bug state fixed`: ten lines `ok`, `state-exit=0`; the eight numstat pairs of section 4.
- **The suite:** `BUILD SUCCESSFUL in 1m 30s`, `exit=0`, `refusal=none`,
  **`files=113 tests=1116 failures=0 errors=0 skipped=2`**.
- **The tool:** ten lines `ok … passed`; **`RESULT run=FIXED cases=10 expected-failures=0 matches`**, `judge-exit=0`.
- **The new class:** `tests=10 failures=0 errors=0 skipped=0`, 17.987 s. Its tests: `cancelledWhileItWaits…` 2.282 s,
  `cancelledDuringAnUpload…` 0.767 s, `cancelledInTheSecondAttempt…` 2.339 s, `secondAttemptFails…` 0.15 s,
  `afterABackup_…` 0.388 s, `afterARefusedBackup_…` 0.164 s, `closedTransport_…` 0.7 s, `afterClose_…` 0.168 s,
  `serverThatNeverEnds…` 1.799 s, `answerThatComesInTime…` 9.22 s. No failure text of row D11 in any class.
- **`AuthPreferencesTest`:** `tests=46 failures=0 errors=0 skipped=1`, 4.59 s. It passed.

| Package | I0 | I2 (the repeat) | The plan's expectation for I2 | Judged |
|---------|----|-----------------|-------------------------------|--------|
| `service` | 1514/1679 | **1535/1697** | 1535 of 1697 | as planned; 162 missed (165 at I0) |
| `mail.transport` | 314/357 | **325/367** | 324 of 367 | the total is the plan's; one line more is covered than predicted, which is no stop (row D9); 42 missed (43 at I0) |
| `mail` | 600/746 | 600/746 | the same | as planned |
| `preferences` | 490/583 | **485/583** | "490 (or 485) of 583", "as at I0" | the total is unchanged; the covered count is the second of the two figures the plan names, and not the one seen at I0. No row of D9 names it. Which five lines differ was not looked at |
| `activity` | 419/1023 | 419/1023, `RESULT cover end OK`, `cover-exit=0` | 390 to 420, `cover end OK` | as planned |

| `FILE` line at I2 | The plan's | Judged |
|-------------------|------------|--------|
| `BackupWorker.kt lines=200 missed=7` | `lines=200`, 7 missed | as planned |
| `WorkerCancellation.kt lines=24 missed=2` | `lines=24`, 2 missed | as planned |
| `K9MailTransport.java lines=247 missed=42` | `lines=247`, 43 missed | `lines=` as planned; one line less is missed: `return store;` (in `I0-missed.txt`, not in `I2-missed.txt`). The new class reaches the adapter's store by that getter (`limitAnswers`) |
| `MailTransport.java lines=1 missed=0` | `lines=1`, 0 missed | as planned |
| `ScriptedImapServer.kt lines=77 missed=0` | `lines=77`, 0 missed | as planned |

**`newmissed`:** `I2-missed.txt` is of a real report (5 `FILE` lines and 51 `MISSED` lines);
**`RESULT newmissed none`, `newmissed-exit=0`** (`I2-newmissed.txt`). The three lines of `handleAuthError`'s catch that
were missed at I0 are run now, as the plan predicts.

No row of the decision table fired in the repeat.

## I3 — Injections

Each line below is written by the call that makes the injection: the `APPLYING` line before the fault is applied,
with the tests that must fail; the verdict line after the restore, from the evidence file `evidence/M-n.txt` or
`evidence/R-….txt`. Runs 5 to 17 are session 1's, runs 18 to 23 session 2's; the table below has all nineteen.

- `APPLYING M-1` (02:21:38Z, run 5 of the session): WorkerCancellation.kt: the handler acts when there is no cause. Must fail: cancelledWhileItWaitsForTheServer_… ("still runs"); cancelledInTheSecondAttempt… ("the fixture's own limit"); expected-failures=2
- `M-1` verdict: `RESULT run=M-1 cases=10 expected-failures=2 matches`; BUILD FAILED in 1m 4s, exit=1 refusal=none; RESTORED, restore-exit=0, judge-exit=0; class HungConnectionTest time 36.004 s. Evidence: `evidence/M-1.txt`
- `APPLYING M-2` (02:23:01Z, run 6 of the session): WorkerCancellation.kt: no close at the end of the work. Must fail: afterABackup_… and afterARefusedBackup_… ("2 of 3 still open"); secondAttemptFails… ("closed 0 time(s)"); expected-failures=3
- `M-2` verdict: `RESULT run=M-2 cases=10 expected-failures=3 matches`; BUILD FAILED in 53s, exit=1 refusal=none; RESTORED, restore-exit=0, judge-exit=0; class HungConnectionTest time 27.466 s. Evidence: `evidence/M-2.txt`
- `APPLYING M-3` (02:24:11Z, run 7 of the session): BackupWorker.kt: no rethrowIfCancelled in fetchAndBackupItems. Must fail: cancelledWhileItWaitsForTheServer_… ("end of the cancelled backup", "retry"); expected-failures=1
- `M-3` verdict: `RESULT run=M-3 cases=10 expected-failures=1 matches`; BUILD FAILED in 54s, exit=1 refusal=none; RESTORED, restore-exit=0, judge-exit=0; class HungConnectionTest time 21.942 s. Evidence: `evidence/M-3.txt`
- `APPLYING M-4` (02:25:24Z, run 8 of the session): BackupWorker.kt: no rethrowIfCancelled in handleAuthError. Must fail: cancelledInTheSecondAttempt… ("failure(auth_error_after_refresh)"); expected-failures=1
- `M-4` verdict: `RESULT run=M-4 cases=10 expected-failures=1 matches`; BUILD FAILED in 59s, exit=1 refusal=none; RESTORED, restore-exit=0, judge-exit=0; class HungConnectionTest time 23.642 s. Evidence: `evidence/M-4.txt`
- `APPLYING M-5` (02:26:40Z, run 9 of the session): BackupWorker.kt: the second transport is not registered. Must fail: cancelledInTheSecondAttempt… ("the fixture's own limit"); secondAttemptFails… ("closed 0 time(s)"); expected-failures=2
- `M-5` verdict: `RESULT run=M-5 cases=10 expected-failures=2 matches`; BUILD FAILED in 1m 16s, exit=1 refusal=none; RESTORED, restore-exit=0, judge-exit=0; class HungConnectionTest time 26.81 s. Evidence: `evidence/M-5.txt`
- `APPLYING M-6` (02:28:13Z, run 10 of the session): K9MailTransport.java: close() does nothing. Must fail: cancelledWhileItWaitsForTheServer_… ("still runs"); afterABackup_… and afterARefusedBackup_… ("2 of 3 still open"); closedTransport_… ("returned normally"); afterClose_… ("the first upload after close()", "returned normally"); expected-failures=5
- `M-6` verdict: `RESULT run=M-6 cases=10 expected-failures=5 matches`; BUILD FAILED in 1m 27s, exit=1 refusal=none; RESTORED, restore-exit=0, judge-exit=0; class HungConnectionTest time 36.326 s. Evidence: `evidence/M-6.txt`
- `APPLYING M-7` (02:29:58Z, run 11 of the session): ImapStore.java: the connections made so far are not aborted. Must fail: cancelledWhileItWaitsForTheServer_… ("still runs"); afterABackup_… and afterARefusedBackup_… ("2 of 3 still open"); afterClose_… ("the first upload after close()", "returned normally"); expected-failures=4
- `M-7` verdict: `RESULT run=M-7 cases=10 expected-failures=4 matches`; BUILD FAILED in 1m 6s, exit=1 refusal=none; RESTORED, restore-exit=0, judge-exit=0; class HungConnectionTest time 36.519 s. Evidence: `evidence/M-7.txt`
- `APPLYING M-8` (02:31:21Z, run 12 of the session): ImapStore.java: the flag is not handed to a new connection. Must fail: closedTransport_… ("checkSettings() after close()", "returned normally"); afterClose_… ("the first upload after close()", "returned normally"); expected-failures=2
- `M-8` verdict: `RESULT run=M-8 cases=10 expected-failures=2 matches`; BUILD FAILED in 39s, exit=1 refusal=none; RESTORED, restore-exit=0, judge-exit=0; class HungConnectionTest time 22.174 s. Evidence: `evidence/M-8.txt`
- `APPLYING M-9` (02:32:18Z, run 13 of the session): ImapConnection.java: open() does not ask the flag, neither at its head nor after connect(). Must fail: closedTransport_… and afterClose_… (both "returned normally"); expected-failures=2
- `M-9` verdict: `RESULT run=M-9 cases=10 expected-failures=2 matches`; BUILD FAILED in 40s, exit=1 refusal=none; RESTORED, restore-exit=0, judge-exit=0; class HungConnectionTest time 21.502 s. Evidence: `evidence/M-9.txt`
- `APPLYING M-10` (02:33:17Z, run 14 of the session): ImapConnection.java: abort() sets the flag and closes nothing. Must fail: cancelledWhileItWaitsForTheServer_… ("still runs"); afterABackup_… and afterARefusedBackup_… ("2 of 3 still open"); afterClose_… passes; expected-failures=3
- `M-10` verdict: `RESULT run=M-10 cases=10 expected-failures=3 matches`; BUILD FAILED in 1m 7s, exit=1 refusal=none; RESTORED, restore-exit=0, judge-exit=0; class HungConnectionTest time 39.948 s. Evidence: `evidence/M-10.txt`
- `APPLYING M-11` (02:34:46Z, run 15 of the session): ImapConnection.java: no read is refused. Must fail: serverThatNeverEndsItsAnswer_… ("why the upload ended", "the connection ended first"); expected-failures=1
- `M-11` verdict: `RESULT run=M-11 cases=10 expected-failures=1 matches`; BUILD FAILED in 1m, exit=1 refusal=none; RESTORED, restore-exit=0, judge-exit=0; class HungConnectionTest time 32.533 s. Evidence: `evidence/M-11.txt`
- `APPLYING M-12` (02:36:10Z, run 16 of the session): ImapConnection.java: a write does not restart the clock. Must fail: answerThatComesInTime_… ("the backup against the slow server", "retry; watermark none; 0 recorded"); expected-failures=1
- `M-12` verdict: `RESULT run=M-12 cases=10 expected-failures=1 matches`; BUILD FAILED in 1m 11s, exit=1 refusal=none; RESTORED, restore-exit=0, judge-exit=0; class HungConnectionTest time 23.449 s. Evidence: `evidence/M-12.txt`
- `APPLYING M-13` (02:37:44Z, run 17 of the session): ImapStore.java: the limit is not handed to the connections. Must fail: serverThatNeverEndsItsAnswer_… ("why the upload ended", "the connection ended first"); expected-failures=1
- `M-13` verdict: `RESULT run=M-13 cases=10 expected-failures=1 matches`; BUILD FAILED in 1m 22s, exit=1 refusal=none; RESTORED, restore-exit=0, judge-exit=0; class HungConnectionTest time 33.699 s. Evidence: `evidence/M-13.txt`
- `APPLYING M-14` (02:48:02Z, run 18 of the build, the plan's run 17): WorkerCancellation.kt: no grace: the closing thread closes at once. Must fail: cancelledDuringAnUploadTheServerConfirmsInTime_… ("what the backup left that was cancelled during its upload", "watermark none; 0 recorded"); every other test of the class passes; expected-failures=1
- `M-14` verdict: `RESULT run=M-14 cases=10 expected-failures=1 matches`; BUILD FAILED in 1m 3s, exit=1 refusal=none; RESTORED, restore-exit=0, state-exit=0, judge-exit=0; class HungConnectionTest time 22.009 s. Evidence: `evidence/M-14.txt`
- `APPLYING M-15` (02:49:24Z, run 19 of the build, the plan's run 18): ImapConnection.java: open() does not ask the flag at its head (the check after connect() stays). Must fail: afterClose_… ("the second upload after close()", "IllegalStateException"); closedTransport_… ("connections the server has accepted since the close", "1 new"); every other test of the class passes; expected-failures=2
- `M-15` verdict: `RESULT run=M-15 cases=10 expected-failures=2 matches`; BUILD FAILED in 47s, exit=1 refusal=none; RESTORED, restore-exit=0, state-exit=0, judge-exit=0; class HungConnectionTest time 21.973 s. Evidence: `evidence/M-15.txt`
- `APPLYING M-16` (02:50:28Z, run 20 of the build, the plan's run 19): WorkerCancellation.kt: the end of the work is not told to the closing thread (the latch is not counted down). Must fail: cancelledDuringAnUploadTheServerConfirmsInTime_… ("closes after a work that ended inside the grace", "1 by the closing thread"); every other test of the class passes; expected-failures=1
- `M-16` verdict: `RESULT run=M-16 cases=10 expected-failures=1 matches`; BUILD FAILED in 54s, exit=1 refusal=none; RESTORED, restore-exit=0, state-exit=0, judge-exit=0; class HungConnectionTest time 23.859 s. Evidence: `evidence/M-16.txt`
- `APPLYING R-86-6` (02:51:39Z, run 21 of the build, the plan's run 20): BackupTurn.kt (the injection M-6 of U-086, word for word): the turn is not given back after an exception. Must fail: BackupsWaitTest: turnIsGivenBack_afterSuccess_nothing_retry_failure, turnIsGivenBack_afterACancelDuringAnUpload, cancelledInsideAnUpload_theReplacementWaitsUntilItHasReturned (by name); HungConnectionTest: cancelledWhileItWaitsForTheServer_… ("end of the next backup", "no result"), cancelledDuringAnUploadTheServerConfirmsInTime_… ("end of the backup after the cancelled upload", "no result"), cancelledInTheSecondAttempt… ("the turn was still taken after the test"); every other test of the two classes passes; cases=40, expected-failures=6
- `R-86-6` verdict: `RESULT run=R-86-6 cases=40 expected-failures=6 matches`; BUILD FAILED in 1m 16s, exit=1 refusal=none; RESTORED, restore-exit=0, state-exit=0, judge-exit=0; class BackupsWaitTest time 47.149 s; class HungConnectionTest time 50.38 s. Evidence: `evidence/R-86-6.txt`
- `APPLYING R-86-13` (02:53:10Z, run 22 of the build, the plan's run 21): BackupWorker.kt, handleAuthError, where E-20 stands (the injection M-13 of U-086, word for word): the turn is taken a second time. Must fail: BackupsWaitTest: refusedLogin_theRunDoesNotWaitForItself_andGivesTheTurnBack, refusedLogin_theSecondAttemptIsInsideTheTurn (by name); HungConnectionTest: cancelledInTheSecondAttempt… ("fixture: the upload of the second transport was not reached"), secondAttemptFails… ("end of the backup whose second attempt failed", "no result"); every other test of the two classes passes; cases=40, expected-failures=4
- `R-86-13` verdict: `RESULT run=R-86-13 cases=40 expected-failures=4 matches`; BUILD FAILED in 1m 29s, exit=1 refusal=none; RESTORED, restore-exit=0, state-exit=0, judge-exit=0; class BackupsWaitTest time 42.788 s; class HungConnectionTest time 59.37 s. Evidence: `evidence/R-86-13.txt`
- `APPLYING R-51-5` (02:54:55Z, run 23 of the build, the plan's run 22): BackupWorker.kt (the injection M-5 of BUG-051, word for word): watermark and record are written before the upload, against the duty of the caller in Rule 6. Must fail: RefusedAppendTest: refusedSms_leavesNoTrace_andTheNextBackupTakesIt, secondOfThreeSmsRefused_theFirstCounts_theOthersWaitForTheNextBackup, searchRefusedAfterTheOk_theUploadFails_andIsRepeated, malformedReply_failsTheBackupAtOnce_andLeavesNoTrace (by name); HungConnectionTest: cancelledWhileItWaitsForTheServer_… ("what the cancelled backup left", "watermark D+0; 1 recorded"), afterARefusedBackup_… ("the refused backup", "retry; watermark D+0; 1 recorded"), serverThatNeverEndsItsAnswer_… ("the backup against the server that never ends its answer", "retry; watermark D+0; 1 recorded"); every other test of the two classes passes; cases=25, expected-failures=7
- `R-51-5` verdict: `RESULT run=R-51-5 cases=25 expected-failures=7 matches`; BUILD FAILED in 55s, exit=1 refusal=none; RESTORED, restore-exit=0, state-exit=0, judge-exit=0; class RefusedAppendTest time 5.871 s; class HungConnectionTest time 23.669 s. Evidence: `evidence/R-51-5.txt`
<!-- injection-log: lines are added above this one -->

| Id | Run | What the fault changes | Must fail (the plan) | Observed | Verdict | Gradle | The class |
|----|-----|------------------------|----------------------|----------|---------|--------|-----------|
| M-1 | 5 | `WorkerCancellation.kt`: the handler acts when there is no cause | `cancelledWhileItWaits…` ("still runs"); `cancelledInTheSecondAttempt…` ("the fixture's own limit") | those 2, those texts; 8 passed | `matches` | 1m 4s | 36.004 s |
| M-2 | 6 | `WorkerCancellation.kt`: no close at the end of the work | both `after…_noConnection…` ("2 of 3 still open"); `secondAttemptFails…` ("closed 0 time(s)") | those 3, those texts; 7 passed | `matches` | 53s | 27.466 s |
| M-3 | 7 | `BackupWorker.kt`: no `rethrowIfCancelled` in `fetchAndBackupItems` | `cancelledWhileItWaits…` (end "retry") | that 1, "but was : retry"; 9 passed | `matches` | 54s | 21.942 s |
| M-4 | 8 | `BackupWorker.kt`: none in `handleAuthError` | `cancelledInTheSecondAttempt…` ("failure(auth_error_after_refresh)") | that 1, that text; 9 passed | `matches` | 59s | 23.642 s |
| M-5 | 9 | `BackupWorker.kt`: the second transport is not registered | `cancelledInTheSecondAttempt…` ("the fixture's own limit"); `secondAttemptFails…` ("closed 0 time(s)") | those 2, those texts; 8 passed | `matches` | 1m 16s | 26.81 s |
| M-6 | 10 | `K9MailTransport.java`: `close()` does nothing | `cancelledWhileItWaits…`; both `after…_noConnection…`; `closedTransport…`; `afterClose_…` ("returned normally") | those 5: "still runs", twice "2 of 3 still open", twice "returned normally"; 5 passed | `matches` | 1m 27s | 36.326 s |
| M-7 | 11 | `ImapStore.java`: the connections made so far are not aborted | `cancelledWhileItWaits…`; both `after…_noConnection…`; `afterClose_…` ("returned normally") | those 4: "still runs", twice "2 of 3 still open", "returned normally"; 6 passed | `matches` | 1m 6s | 36.519 s |
| M-8 | 12 | `ImapStore.java`: the flag is not handed to a new connection | `closedTransport…`; `afterClose_…` (both "returned normally") | those 2, that text; 8 passed | `matches` | 39s | 22.174 s |
| M-9 | 13 | `ImapConnection.java`: `open()` does not ask the flag, neither at its head nor after `connect()` | `closedTransport…`; `afterClose_…` (both "returned normally") | those 2, that text; 8 passed | `matches` | 40s | 21.502 s |
| M-10 | 14 | `ImapConnection.java`: `abort()` sets the flag and closes nothing | `cancelledWhileItWaits…`; both `after…_noConnection…` (`afterClose_…` passes) | those 3: "still runs", twice "2 of 3 still open"; 7 passed, `afterClose_…` among them | `matches` | 1m 7s | 39.948 s |
| M-11 | 15 | `ImapConnection.java`: no read is refused | `serverThatNeverEnds…` ("the connection ended first") | that 1, "[the connection ended first: readStringUntil(): end of stream reached]"; 9 passed | `matches` | 1m | 32.533 s |
| M-12 | 16 | `ImapConnection.java`: a write does not restart the clock | `answerThatComesInTime…` ("retry; watermark none; 0 recorded") | that 1, "retry; watermark none; 0 recorded; on the server []", after 6.237 s; 9 passed, `serverThatNeverEnds…` among them | `matches` | 1m 11s | 23.449 s |
| M-13 | 17 | `ImapStore.java`: the limit is not handed to the connections | `serverThatNeverEnds…` ("the connection ended first") | that 1, that text; 9 passed | `matches` | 1m 22s | 33.699 s |
| M-14 | 18 | `WorkerCancellation.kt`: no grace: the closing thread closes at once | `cancelledDuringAnUpload…` ("what the backup left that was cancelled during its upload", "watermark none; 0 recorded") | that 1, after 0.33 s: expected "watermark D+0; 1 recorded; on the server [0]", was "watermark none; 0 recorded; on the server []"; 9 passed (`cancelledWhileItWaits…` in 0.239 s: the close comes at once) | `matches` | 1m 3s | 22.009 s |
| M-15 | 19 | `ImapConnection.java`: `open()` does not ask the flag at its head (the check after `connect()` stays) | `afterClose_…` ("the second upload after close()", "IllegalStateException"); `closedTransport…` ("connections the server has accepted since the close", "1 new") | those 2: "the second upload after close()" was "IllegalStateException: open() called after close(). …"; "connections the server has accepted since the close" expected "0 new", was "1 new"; 8 passed | `matches` | 47s | 21.973 s |
| M-16 | 20 | `WorkerCancellation.kt`: the work's end is not told to the closing thread (the latch is not counted down) | `cancelledDuringAnUpload…` ("closes after a work that ended inside the grace", "1 by the closing thread") | that 1, after 2.182 s: expected "0 by the closing thread", was "1 by the closing thread"; 9 passed | `matches` | 54s | 23.859 s |
| R-86-6 | 21 | `BackupTurn.kt` (U-086's M-6, word for word; blob `ab5bc6de…`): the turn is not given back after an exception | `BackupsWaitTest`: `turnIsGivenBack_afterSuccess_nothing_retry_failure`, `turnIsGivenBack_afterACancelDuringAnUpload`, `cancelledInsideAnUpload_theReplacementWaitsUntilItHasReturned` (by name); new class: `cancelledWhileItWaits…` ("end of the next backup", "no result"), `cancelledDuringAnUpload…` ("end of the backup after the cancelled upload", "no result"), `cancelledInTheSecondAttempt…` ("the turn was still taken after the test") | `BackupsWaitTest`: those 3, each "… expected: success, but was : no result"; 27 passed. New class: those 3 with those texts; 7 passed. 40 cases, 6 failed | `matches` | 1m 16s | `BackupsWaitTest` 47.149 s; new class 50.38 s |
| R-86-13 | 22 | `BackupWorker.kt`, `handleAuthError`, where E-20 stands (U-086's M-13, word for word): the turn is taken a second time | `BackupsWaitTest`: `refusedLogin_theRunDoesNotWaitForItself_andGivesTheTurnBack`, `refusedLogin_theSecondAttemptIsInsideTheTurn` (by name); new class: `cancelledInTheSecondAttempt…` ("fixture: the upload of the second transport was not reached"), `secondAttemptFails…` ("end of the backup whose second attempt failed", "no result") | `BackupsWaitTest`: those 2 ("fixture: the run has not reached the gate"; "end of a backup with a refused login … no result"); 28 passed. New class: those 2 with those texts; 8 passed. 40 cases, 4 failed | `matches` | 1m 29s | `BackupsWaitTest` 42.788 s; new class 59.37 s |
| R-51-5 | 23 | `BackupWorker.kt` (BUG-051's M-5, word for word): watermark and record are written before the upload | `RefusedAppendTest`: `refusedSms_leavesNoTrace_andTheNextBackupTakesIt`, `secondOfThreeSmsRefused_theFirstCounts_theOthersWaitForTheNextBackup`, `searchRefusedAfterTheOk_theUploadFails_andIsRepeated`, `malformedReply_failsTheBackupAtOnce_andLeavesNoTrace` (by name); new class: `cancelledWhileItWaits…` ("what the cancelled backup left", "watermark D+0; 1 recorded"), `afterARefusedBackup_…` ("the refused backup", "retry; watermark D+0; 1 recorded"), `serverThatNeverEnds…` ("the backup against the server that never ends its answer", "retry; watermark D+0; 1 recorded") | `RefusedAppendTest`: those 4, each with a watermark and a record that should not be there; 11 passed. New class: those 3 with those texts; 7 passed. 25 cases, 7 failed | `matches` | 55s | `RefusedAppendTest` 5.871 s; new class 23.669 s |

**All nineteen: `matches`.** Each run: `exit=1`, `refusal=none`, `APPLIED <id>` with the plan's injected blob,
`RESTORED`, `restore-exit=0`, `judge-exit=0` (`M-1.txt` to `M-16.txt`, `R-86-6.txt`, `R-86-13.txt`, `R-51-5.txt`).
`I3-end-session1.txt` has the thirteen lines of session 1 together; **`I3-end-session2.txt` has all nineteen and the
count: applied 19, restored 19, judged `matches` 19, not matching 0,** and the six injected blobs of session 2, each
found once in its evidence file: M-14 `005150228f59b3255bb7338392a7030944e070bf`, M-15
`4b07c75d5e7b9ba6843b7e5a17053cff8a6fed62`, M-16 `382802c26dbacf3d6ba9adef34f5b9197e8611fa`, R-86-6
`ab5bc6de20824dd15f08524a46e7dad5991c664b`, R-86-13 `b0bf5d9e5952312ba8db28c0488a2d7cc11470cf`, R-51-5
`c09049c07ca5cd3b047c40f5c07987fc59394408`. No injection run was repeated. `survived`: none. `not conclusive`: none.
A set other than planned: none.

**The tree around each injection.** `inject` checks the ten fixed blobs and the nine pristine copies before it writes;
`restore` checks the pristine copies, writes them back and checks the ten fixed blobs. **In session 2 each evidence
file also holds, after `restore-exit=0`, the lines "the tree after the restore:", ten times `ok`, `state-exit=0`
(`bug state fixed`) and the status of the code folders: eight ` M` and one `??`.** Six times `state-exit=0`
(`I3-end-session2.txt`).

**The narrow margin of M-14** (the plan review's Could; ruling 217 (5)): the close must come before the scripted
server's reply, which comes half a second after the server has the text. It did: the grace test failed after 0.33 s
with "watermark none; 0 recorded; on the server []". The row for a lost race did not fire.

**The session-2 check** (`I3-check.txt`, before M-14): HEAD is `START`; eight ` M` and one `??` under `app` and
`k9mail-vendored`, nothing else; the tool's blob `0c75d813132f131f8504f5d7687524193af5ea0c`; ten lines `ok`,
`state-exit=0`; thirteen `matches`; "No Gradle daemons are running". The plan's blob and "nothing staged" were read
from the console at that moment and stand in `I3-end-session2.txt` and `I4-end.txt` for the end.

## I4 — End (run 24 of the build; the plan's run 23)

Evidence: `evidence/I4-gate.txt`, `evidence/I4-coverage.txt`, `evidence/I4-lines.txt`, `evidence/I4-missed.txt`,
`evidence/I4-newmissed.txt`, `evidence/I4-cr.txt`, `evidence/I4-final.txt`, `evidence/I4-end.txt`.

**The gate** (`:app:assembleDebug :app:testDebugUnitTest --rerun :app:jacocoTestCoverageVerification
:app:assembleRelease :app:jacocoTestReport`, on the fixed tree: ten lines `ok` at the head of `I4-gate.txt`):
`BUILD SUCCESSFUL in 3m 1s`, `exit=0`, `refusal=none`,
**`files=113 tests=1116 failures=0 errors=0 skipped=2`**; ten lines `ok … passed`;
**`RESULT run=FIXED cases=10 expected-failures=0 matches`**, `judge-exit=0`. The test task was executed, not taken
as up to date, and the two compile tasks ran after the last injection's restore (Gradle's task lines, read from the
raw log: console only). The coverage verification with its floors is part of the gate and passed with it.

| Test of `HungConnectionTest` | Label | I1 (before the fix) | I2 (the repeat) | I4 | Made to fail again by |
|------------------------------|-------|---------------------|-----------------|----|-----------------------|
| `cancelledWhileItWaitsForTheServer_endsCancelled_andTheNextBackupIsServed` | fails first | failed | passed, 2.282 s | passed, 2.459 s | M-1, M-3, M-6, M-7, M-10; R-86-6, R-51-5 |
| `cancelledDuringAnUploadTheServerConfirmsInTime_theMessageCounts_andIsNotUploadedAgain` | guard | passed | passed, 0.767 s | passed, 0.824 s | M-14, M-16; R-86-6 |
| `cancelledInTheSecondAttemptAfterARefusedLogin_theSecondTransportIsClosedToo` | fails first | failed | passed, 2.339 s | passed, 2.493 s | M-1, M-4, M-5; R-86-6, R-86-13 |
| `secondAttemptFailsWhileTheRunIsNotCancelled_keepsItsMapping_andItsTransportIsClosedOnTheRunsThread` | fails first | failed | passed, 0.15 s | passed, 0.184 s | M-2, M-5; R-86-13 |
| `afterABackup_noConnectionOfTheRunIsLeftOpen` | fails first | failed | passed, 0.388 s | passed, 0.442 s | M-2, M-6, M-7, M-10 |
| `afterARefusedBackup_noConnectionOfTheRunIsLeftOpen` | fails first | failed | passed, 0.164 s | passed, 0.192 s | M-2, M-6, M-7, M-10; R-51-5 |
| `closedTransport_makesNoNewConnection_andItsCallsFailAtOnce` | fails first | failed | passed, 0.7 s | passed, 0.665 s | M-6, M-8, M-9, M-15 |
| `afterClose_everyLaterOperationFailsWithAMailException_alsoOnAFolderThatWasOpen` | fails first | failed | passed, 0.168 s | passed, 0.203 s | M-6, M-7, M-8, M-9, M-15 |
| `serverThatNeverEndsItsAnswer_theUploadFailsAtTheLimit_andTheNextBackupTakesTheSms` | fails first | failed | passed, 1.799 s | passed, 1.811 s | M-11, M-13; R-51-5 |
| `answerThatComesInTime_isNotCutOff_thoughTheUploadTakesLongerThanTheLimit` | guard | passed | passed, 9.22 s | passed, 9.244 s | M-12 |

The new class took 18.535 s at I4 (`I4-gate.txt`); no failure text of row D11 stands in the file (every class has
`failures=0 errors=0`). **`AuthPreferencesTest`: `tests=46 failures=0 errors=0 skipped=1`, 5.25 s: it passed.**

**Coverage at the end** (`I4-coverage.txt`, `I4-lines.txt`, `I4-missed.txt`; run only after `exit=0` was seen and the
report was present, by ruling 218 (4)):

| Package | I0 | I2 (the repeat) | I4 | The plan | Judged |
|---------|----|-----------------|----|----------|--------|
| `service` | 1514/1679 | 1535/1697 | **1535/1697** | 1535 of 1697 | as planned; 162 missed (165 at I0) |
| `mail.transport` | 314/357 | 325/367 | **325/367** | 324 of 367 | the total is the plan's; **one line more is covered than predicted, as at I2: known, recorded, no stop** (row D9: "a covered count above the prediction"); 42 missed (43 at I0) |
| `mail` | 600/746 | 600/746 | **600/746** | 600 of 746 | as planned |
| `preferences` | 490/583 | 485/583 | **490/583** | 490 (or 485) of 583 | both figures are the plan's; I4 has the figure of I0, I2 had the other. The total is unchanged. Which five lines differ was not looked at |
| `activity` | 419/1023 | 419/1023 | **419/1023**, `RESULT cover end OK`, `cover-exit=0` | 390 to 420 of 1023, `cover end OK` | as planned |

| `FILE` line at I4 | The plan's | At I2 | Judged |
|-------------------|------------|-------|--------|
| `BackupWorker.kt lines=200 missed=7` | `lines=200`, 7 missed | the same | as planned |
| `WorkerCancellation.kt lines=24 missed=2` | `lines=24`, 2 missed | the same | as planned |
| `K9MailTransport.java lines=247 missed=42` | `lines=247`, 43 missed | the same as at I2 | `lines=` as planned; **`missed=42` where the plan says 43:** `return store;` is run by the new class (found at I2). Known and recorded, not a stop: `missed=` is judged by `newmissed` and row D9, not by itself |
| `MailTransport.java lines=1 missed=0` | `lines=1`, 0 missed | the same | as planned |
| `ScriptedImapServer.kt lines=77 missed=0` | `lines=77`, 0 missed | the same | as planned |

**`newmissed`:** `I4-missed.txt` is of a real report (5 `FILE` lines and 51 `MISSED` lines; `I0-missed.txt` has 5
and 55; counted on the console) and is, line for line, the file of I2 (compared with `git diff --no-index`: no
difference; console only). **`RESULT newmissed none`, `newmissed-exit=0`** (`I4-newmissed.txt`).

**The change record's close-out searches on the end state** (`I4-cr.txt`): thirteen searches.

| # | Search | `lines=` | Expected | Where |
|---|--------|----------|----------|-------|
| 1 | `closingTransport(` in `app/src/main` | 3 | 3 | `BackupWorker.kt:217`, `:533`; `WorkerCancellation.kt:92` |
| 2 | `rethrowIfCancelled(` in `BackupWorker.kt` | 3 | 3 | `:161` (`doWork`), `:326` (`fetchAndBackupItems`), `:541` (`handleAuthError`) |
| 3 | `store.abortConnections()` in `app/src/main` | 1 | 1 | `K9MailTransport.java:286` |
| 4 | `default void close()` in `app/src/main` | 1 | 1 | `MailTransport.java:151` |
| 5 | `ANSWER_TIMEOUT = 300000` in `k9mail-vendored` | 1 | 1 | `ImapStore.java:64` |
| 6 | `failIfAborted();` in `k9mail-vendored` | 2 | 2 | `ImapConnection.java:109` (the head of `open()`), `:125` (after `connect()`) |
| 7 | `connection.abort();` in `k9mail-vendored` | 2 | 2 | `ImapStore.java:393`, `:414` |
| 8 | `BUG-049` in `k9mail-vendored/NOTICE` | 1 | 1 | `NOTICE:27` |
| 9 | `"transport-close"` in `app/src/main` | 1 | 1 | `WorkerCancellation.kt:96` |
| 10 | `CANCEL_GRACE_MS = 2_000L` in `app/src/main` | 1 | 1 | `WorkerCancellation.kt:62` |
| 11 | `workEnded.await(CANCEL_GRACE_MS` in `app/src/main` | 1 | 1 | `WorkerCancellation.kt:109` |
| 12 | `public long skip(long count)` in `ImapConnection.java` | 1 | 1 | `:829` |
| 13 | `catch (RuntimeException e)` in `ImapStore.java` | 1 | 1 | `:415` |

Between `--- not touched` and `not-touched-end` there is no line: `RestoreWorker.kt`, `ImapFolder.java`,
`BackupTurn.kt` and `RemoteStore.java` are unchanged. Under `--- the adapter`: **`9 0`** for `K9MailTransport.java`.
The record's three stop cases did not arise (a fourth `rethrowIfCancelled(` line; another figure than 300000; a
changed `ImapFolder.java`). The searches read the working tree; after the commit the orchestrator repeats them.

**The end checks** (`I4-final.txt`, `I4-end.txt`):

- `bug state fixed`: ten lines `ok`. Eight ` M` and one `??` under `app` and `k9mail-vendored`, nothing else.
- **The numstat pairs:** `9 0` (`K9MailTransport.java`), `24 0` (`MailTransport.java`), `10 2` (`BackupWorker.kt`),
  `61 0` (`WorkerCancellation.kt`), `15 2` (`ScriptedImapServer.kt`), `19 0` (`NOTICE`), `108 3`
  (`ImapConnection.java`), `52 1` (`ImapStore.java`): the eight of the plan's section 4, and no other line except
  Git's note about the line ends of `ScriptedImapServer.kt`, which the plan calls no finding. The vendored library
  has 160 added lines in its two source files (108 and 52).
- **The `@Test` count: `1116`** (1106 at `START`, ten more).
- **Nothing changed under `sdlc/artifacts/design`, `sdlc/artifacts/requirements` or
  `sdlc/artifacts/build/change-records`:** no line before `documents-end` (`I4-end.txt`).
- **The saved debug APK:** SHA-256 `ca8d833294c574e4af7d30c13d84e88945acf651a801804e5faa373231f7c232`, 7154567 bytes;
  the saved copy and the build's output have the same hash (`I4-final.txt`, `I4-end.txt`).
- Nothing is staged; HEAD is `START`; "No Gradle daemons are running"; the tools folder holds `bug049.py` only and
  there is no `__pycache__` folder under the evidence (`I4-end.txt`).

No row of the decision table fired at I4.

## The Stop at I2 and Ruling 218 (both sessions)

- **What was seen** (session 1, run 3; `I2-suite-first.txt`, `I2-stop.txt`): the whole suite on the complete fix had
  `tests=1116 failures=1 errors=0 skipped=2`. All ten new tests passed. The failure was in an existing test,
  `AuthPreferencesTest.u035_oauth2User_notLoggedOut_tokensAvailableAfterMigration`: `expected: oauth2-access`,
  `but was : null`, at `AuthPreferencesTest.java:931`. The session stopped on row D2 and repeated nothing. The plan's
  coverage and `newmissed` lines had run behind the failed test task and produced four void files, two of them with
  a profile path; they were moved out of the repository and are no evidence (details under I2 above).
- **The judgement, and that it is not proven** (ruling 218 (1)): a timing fault of that existing test. The test
  resets the process-wide `CredentialMigrationGate` and starts its own migration; the app's own start-up, which runs
  for each test, migrates on a background thread and signals the same gate; a signal that comes after the test's
  reset opens the gate before the test's migration has ended, and the reader finds nothing. None of the changed
  files is in that path. **This is a reading. No run has shown it:** the failing run's output holds no line of the
  gate, the race was not forced, and whether the new test class, which ran in another test process at the same time,
  widened the window on this machine is not known.
- **The repeat** (ruling 218 (2); session 1, run 4; `I2-suite.txt`): the same step on the unchanged tree:
  `tests=1116 failures=0 errors=0 skipped=2`, `RESULT run=FIXED … matches`. The build went on from there. The first
  run stays in the log and in the evidence as it happened.
- **The rule for the rest of the build** (ruling 218 (3) and (4)): a failure of exactly this test with exactly this
  message in a run of the whole suite is "not conclusive: known timing fault of an existing test" with one repeat
  of that step; it is never part of an injection's verdict; after a Gradle run whose test task failed the coverage
  and `newmissed` lines are not run. **Session 2 did not need the rule:** its one suite-wide run (I4) was green, and
  `cov` and `newmissed` ran only after `exit=0` was seen.
- **How often the test failed** (ruling 218 (5); `I4-end.txt`): **in 1 of the 4 runs of the whole suite in both
  sessions.** Run 1 (I0, at `START`): passed. Run 3 (I2, first): **failed.** Run 4 (I2, the repeat): passed. Run 24
  (I4): passed. In the nineteen injection runs and in the red run its class was not executed. Its race gets a record
  at the close, by the ruling; it is not this item's to cure, and the test was not edited.

## Files Modified

All by the tool `bug049.py` (`tests` at I1, `fix` at I2), never by hand. Blobs as `git hash-object` gives them
(`I2-stop.txt`), against the plan's section 4. **At the end of session 2 the same ten blobs and the same eight
numstat pairs** (`I4-final.txt`: `bug state fixed`, ten lines `ok`).

| File | Why | Blob now | The plan's end blob | numstat |
|------|-----|----------|---------------------|---------|
| `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapConnection.java` | E-1 to E-6: `abort()`, the flag asked in `open()`, the answer limit's two streams | `30f38e37f1327385835f1805537cd2b50414e865` | the same | `108 3` |
| `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapStore.java` | E-7 to E-10: `abortConnections()`, `ANSWER_TIMEOUT`, `setAnswerTimeout`, the set of made connections | `d2b326c4a42e373ce93edfd77e2a0186044d07d8` | the same | `52 1` |
| `k9mail-vendored/NOTICE` | E-11: the entry BUG-049 (IC-1) | `84940f3873423457dea2b5a03baf210424ceae41` | the same | `19 0` |
| `app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java` | E-12: `close()` | `b13fe7a7b1ef45779f4906d170fd5152ae03a941` | the same | `9 0` |
| `app/src/main/java/com/zegoggles/smssync/mail/transport/MailTransport.java` | E-13: the port's `default void close()` | `6234feb262155bf7e2da61605609058e5457bcae` | the same | `24 0` |
| `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` | E-18 to E-21: both uses of `closingTransport`, both `rethrowIfCancelled` | `e0f4b4fafd5f44c11405839e43571ca33f04bad2` | the same | `10 2` |
| `app/src/main/java/com/zegoggles/smssync/service/WorkerCancellation.kt` | E-14 to E-17: `CANCEL_GRACE_MS`, `closingTransport`, `closeUnlessTheWorkEnds`, `closeQuietly` | `0c10fc2105e1b3b431ba0b158c16c1d7ac9bf727` | the same | `61 0` |
| `app/src/test/java/com/zegoggles/smssync/mail/transport/ScriptedImapServer.kt` | S-1 to S-6: the pause step, `accepted`, `ended` | `ba850354f2deb38f308c9c8d7528fef418175005` | the same | `15 2` |
| `app/src/main/java/com/zegoggles/smssync/service/BackupTurn.kt` | not changed (an injection would edit it) | `0e892529f97c43bb685e2ce7cbae4dd2377151d4` | the same | - |

## Files Created

| File | Why | Blob | The plan's |
|------|-----|------|------------|
| `app/src/test/java/com/zegoggles/smssync/mail/transport/HungConnectionTest.kt` | F-1: the ten tests and three transport doubles | `f91e8969d51fa4d1fa02a4610c33a0e367aff8f9` | the same |
| `sdlc/artifacts/build/sprints/sprint-025/BUG-049/evidence/tools/bug049.py` | T-1, extracted from the plan's text | `0c75d813132f131f8504f5d7687524193af5ea0c` | the same |
| `sdlc/artifacts/build/sprints/sprint-025/BUG-049/implementation-log.md` | this log | - | - |
| `sdlc/artifacts/build/sprints/sprint-025/BUG-049/evidence/I0-{start,gate,coverage,lines,missed}.txt`, `I1-red.txt`, `I2-suite-first.txt`, `I2-stop.txt`, `I2-check.txt`, `I2-{suite,coverage,lines,missed,newmissed}.txt`, `M-1.txt` to `M-13.txt`, `I3-end-session1.txt` | session 1's evidence, each through `sanitize.py` or written by the plan's `cov` and `newmissed` lines | - | - |
| `sdlc/artifacts/build/sprints/sprint-025/BUG-049/evidence/I3-check.txt`, `M-14.txt`, `M-15.txt`, `M-16.txt`, `R-86-6.txt`, `R-86-13.txt`, `R-51-5.txt`, `I3-end-session2.txt`, `I4-{gate,coverage,lines,missed,newmissed,cr,final,end}.txt` | session 2's evidence, the same way | - | - |

## Test Results

"Run" counts the build's Gradle runs; the plan's number is one lower from run 5 on.

| Run | Session | Step | Command | Gradle | Totals | The tool |
|-----|---------|------|---------|--------|--------|----------|
| 1 | 1 | I0 | the gate | `BUILD SUCCESSFUL in 1m 31s`, `exit=0` | `files=112 tests=1106 failures=0 errors=0 skipped=2` | - |
| 2 | 1 | I1 | the new class, `--rerun` | `BUILD FAILED in 1m 21s`, `exit=1` | `files=1 tests=10 failures=8 errors=0 skipped=0` | `RESULT run=RED cases=10 expected-failures=8 matches` |
| 3 | 1 | I2 (stopped, row D2) | the suite and the coverage report, `--rerun` | `BUILD FAILED in 2m 54s`, `exit=1` | `files=113 tests=1116 failures=1 errors=0 skipped=2` | `RESULT run=FIXED cases=10 expected-failures=0 DOES NOT MATCH` |
| 4 | 1 | I2 again (ruling 218) | the same | `BUILD SUCCESSFUL in 1m 30s`, `exit=0` | `files=113 tests=1116 failures=0 errors=0 skipped=2` | `RESULT run=FIXED cases=10 expected-failures=0 matches` |
| 5 to 17 | 1 | I3, M-1 to M-13 | the new class, `--rerun`, on the injected file | `BUILD FAILED`, `exit=1` each (times in the table of I3) | `files=1 tests=10` each; failures 2, 3, 1, 1, 2, 5, 4, 2, 2, 3, 1, 1, 1 | thirteen times `matches` |
| 18 | 2 | I3, M-14 | the new class, `--rerun`, on the injected file | `BUILD FAILED in 1m 3s`, `exit=1` | `files=1 tests=10 failures=1 errors=0 skipped=0` | `RESULT run=M-14 cases=10 expected-failures=1 matches` |
| 19 | 2 | I3, M-15 | the same | `BUILD FAILED in 47s`, `exit=1` | `files=1 tests=10 failures=2 errors=0 skipped=0` | `RESULT run=M-15 cases=10 expected-failures=2 matches` |
| 20 | 2 | I3, M-16 | the same | `BUILD FAILED in 54s`, `exit=1` | `files=1 tests=10 failures=1 errors=0 skipped=0` | `RESULT run=M-16 cases=10 expected-failures=1 matches` |
| 21 | 2 | I3, R-86-6 | `BackupsWaitTest` and the new class, `--rerun` | `BUILD FAILED in 1m 16s`, `exit=1` | `files=2 tests=40 failures=6 errors=0 skipped=0` | `RESULT run=R-86-6 cases=40 expected-failures=6 matches` |
| 22 | 2 | I3, R-86-13 | the same two classes | `BUILD FAILED in 1m 29s`, `exit=1` | `files=2 tests=40 failures=4 errors=0 skipped=0` | `RESULT run=R-86-13 cases=40 expected-failures=4 matches` |
| 23 | 2 | I3, R-51-5 | `RefusedAppendTest` and the new class, `--rerun` | `BUILD FAILED in 55s`, `exit=1` | `files=2 tests=25 failures=7 errors=0 skipped=0` | `RESULT run=R-51-5 cases=25 expected-failures=7 matches` |
| 24 | 2 | I4 | the gate (the test task with `--rerun`) | `BUILD SUCCESSFUL in 3m 1s`, `exit=0` | **`files=113 tests=1116 failures=0 errors=0 skipped=2`** | `RESULT run=FIXED cases=10 expected-failures=0 matches` |

`refusal=none` at each of the 24 runs, and each raw log has exactly one `exit=` line (`I4-end.txt`). **24 Gradle runs
in all: 17 in session 1 and 7 in session 2. One repeat in all (run 4, by ruling 218); none in session 2.** The
harness moved run 3 and run 24 to the background; each time its completion was waited for and nothing ran beside
it. `./gradlew --status`, which builds nothing, was called at the session-2 check and at the two end checks and is
not counted as a run.

**How long:** the suite with the coverage report took 2m 54s at run 3 (with the compile of the fix) and 1m 30s at
run 4; the end gate took 3m 1s at run 24 (it also assembled the debug and the release build after the last
restore). The new class took 47.289 s in the red run; 18.496 s, 17.987 s and 18.535 s in the three suite runs on the
fix; 21.5 s to 39.9 s in the injection runs M-1 to M-16; 50.38 s, 59.37 s and 23.669 s in the three runs again.

**Waits, benches and limits that fired:** only in runs that must fail, and each by its name.

- Session 1: `TurnRun.finish()` after 10 s ("still runs": the red run, M-1, M-6, M-7, M-10), the double's own limit
  of 6 s ("the fixture's own limit": M-1, M-5; and behind the red run's "failure(auth_error_after_refresh)"), the
  trickle's end after 8 s (the red run, M-11, M-13).
- Session 2: **M-16:** the grace of 2 s ran out on the closing thread, which then closed ("1 by the closing
  thread"; the test took 2.182 s). **R-86-6:** the bench's waits for a result ("no result": three tests of
  `BackupsWaitTest`, 12.2 s to 18.6 s; two of the new class, 12.7 s and 14.4 s) and the bench's rule "the turn was
  still taken after the test" (10.46 s). **R-86-13:** "fixture: the run has not reached the gate" (22.274 s) and
  "no result" (10.117 s) in `BackupsWaitTest`; "fixture: the upload of the second transport was not reached"
  (33.597 s) and "no result" (10.151 s) in the new class. **M-14, M-15, R-51-5:** no wait fired; their tests
  failed on a comparison.
- In the three suite runs on the fix that passed their new class (runs 3, 4 and 24) no test of the new class met a
  limit. Nothing hung, no run reached the tool's limit of 600000 ms, and no test worker, loopback server thread or
  daemon was left behind as far as it can be seen: "No Gradle daemons are running" (`I2-stop.txt`, `I2-check.txt`,
  `I3-end-session1.txt`, `I3-check.txt`, `I3-end-session2.txt`, `I4-end.txt`), and no Java process at the end of
  session 2 (console only). No process was stopped by either session.

## Regression Results

- **The whole suite ran four times** (`I4-end.txt`): run 1 at `START` (1106 tests, green), run 3 on the fix (1116
  tests, 1 failure: the existing test of ruling 218), run 4 on the same tree (1116 tests, green), run 24 on the same
  tree after all nineteen injections were restored (1116 tests, green).
- **The count for ruling 218 (5):** `AuthPreferencesTest.u035_oauth2User_notLoggedOut_tokensAvailableAfterMigration`
  failed in **1 run** (run 3) **of the 4 runs of the whole suite** (runs 1, 3, 4, 24).
- **No other existing test failed or hung in any run of either session,** outside the sets the plan names for the
  three runs again: there `BackupsWaitTest` (3 and 2 tests) and `RefusedAppendTest` (4 tests) failed exactly as
  planned, on the injected file, and passed again at I4 (`BackupsWaitTest` and `RefusedAppendTest`:
  `failures=0 errors=0` in `I4-gate.txt`).
- No existing test was edited. `skipped=2` at I0 and at I4.

## The Three Lists

**1. Shown by a probe that was seen failing** (the test failed on the code before the fix, or it fails when the named
line of the fix is taken out; all on an unencrypted loopback connection):

- AC-1 and AC-4 for a run that waits in a read: the turn is free within the test's 5 s and the next backup is served
  (the red run; M-1, M-6, M-7, M-10).
- That such a run ends as a cancellation and writes the three lines of the plan's 3.3 (M-3).
- The second transport after a refused login: closed at a cancel, and the run ends cancelled (M-4, M-5).
- That a closed transport opens nothing (M-8, M-9, M-15).
- That every later operation after a close fails with a `MailException`, also a second upload to a folder that was
  open (the red run; M-6 to M-9, M-15).
- The end of a run, also a refused one: no connection of the run is left open (the red run; M-2, M-6, M-7, M-10).
- That the close at the end comes at all for a second transport (the red run; M-2, M-5).
- **The grace:** a cancel does not cut an upload the server confirms in time (M-14), and the closing thread then
  closes nothing (M-16).
- AC-2 for a server that never ends its answer (the red run; M-11, M-13).
- That the upload's time does not count against the limit (M-12).
- AC-3's "nothing counted" for both ways an upload is interrupted, the cancel and the limit, and for a refusal
  (R-51-5).
- That the turn's `finally` carries the new way out, the cancellation that follows a close (R-86-6).
- That a second take of the turn in the second attempt after a refused login, at the place where the helper now
  stands, is still noticed, by the earlier class and by the new one (R-86-13).

**2. Rests on a guard that no injection makes fail:** **none.** Both guards were made to fail:
`answerThatComesInTime_…` by M-12, `cancelledDuringAnUploadTheServerConfirmsInTime_…` by M-14 and M-16. No planned
failure stayed away. **Asserted, with no injection that proves the words:** that the close at the end runs on the
run's own thread and inside the turn (`secondAttemptFails…` asserts "closed 1 time(s), on the run's own thread,
inside its turn"; M-2 and M-5 prove the count only; no injection moves the close to another thread or behind the
turn).

**3. Only read, or run only in the planner's models or in the gates' probes** (none of it was run by a test of the
app or in this build):

- A run that waits in a write, in a TLS handshake or in the middle of a TLS record (the planner's TLS probe; the
  depth check's runs through the library; desktop TLS only); in a connect or in a host-name lookup (read).
- A read behind a full send buffer at a cancel (the depth check's probe and the planner's sixth probe, on desktop
  TLS: the read ends by its time-out; with the engine kind of socket the run then ends, with the JDK's TLS it stays
  in its own close).
- **The same full send buffer without a cancel** (the planner's sixth probe on both desktop TLS implementations: the
  run's thread stays in the library's own close and a later close by the app does not end it; not on Android, and
  by no test).
- The known gaps of the limit (the planner's probes): a write the server does not take, a read under way on an
  encrypted or a compressed connection, a go-ahead that is repeated; the XOAUTH2 login's repeated continuation
  among them (read).
- A compressed connection, and a connection encrypted after STARTTLS (read).
- What a restore does at the limit, and all of it with a server that has stopped answering (read); the answer
  limit in a restore.
- **Everything on TLS and on Android:** every connection of the tests is unencrypted; Android's sockets and its
  TLS; which kind of socket each Android version makes (the depth check, from the platform's class files and
  sources; the kind of Android 7 to 10 ran nowhere); the real WorkManager's cancel.
- That WorkManager cancels the job on its serial executor and ignores the system's stop in the foreground (class
  files).
- That the close after a cancel runs on a thread of its own.
- **The thread and the turn of the close at the end, beyond what the eighth test asserts** (list 2).
- The two races of the plan's 3.2 (argued; forced by the depth check in runs through the library, outside the app).
- That the record's lock is not held during a mail call (read).
- The close after the `OK` (read).
- The limit's default of 300 s (read, and found by the end step's search; the tests use 1.5 s and 4.5 s).
- The retry after a timeout at attempts 1 to 4.
- The check after `connect()` by itself (M-9 removes it together with the head's check; M-15 removes the head's
  only).
- **`skip`** (`AnswerInput.skip`): no input reaches it; run in the planner's probe on the class alone; found by the
  end step's search.
- **The `catch (RuntimeException)` in `abortConnections()`**, the `try` around each close: run in the planner's
  probe with connections whose close throws; found by the end step's search.
- **That `close()` does not throw** (read).
- **The grace near its 2 s** (the model: a server that would answer after 2.5 s is cut at 2.0 s; the tests have a
  reply after half a second and one that never comes).
- A login by `AUTHENTICATE PLAIN`, which the owner's server offers (the tests' server and the probes log in with
  `LOGIN`).
- **A cancel that falls early in a pass of the loop,** during the conversion or the opening of the folder, and a
  large message on a slow link: when a cancel still leaves a second copy (reasoned from the code, run by nobody;
  ruling 215 (2)).
- **How long a pass lasts** on a phone and on the owner's server (the device step records it; not known).
- Skip, the run that makes no network call (read).

## Acceptance Criteria

Judged in the plan's words (section 8; rulings 208 to 215, and 216 to 218 for what came after the plan).
**Neither AC-1 nor AC-2 is reported as fully met.**

| Criterion | Judged | By what |
|-----------|--------|---------|
| AC-1 | **met in part; not fully met** | the sentence below; `cancelledWhileItWaits…`, `cancelledDuringAnUpload…`, `cancelledInTheSecondAttempt…`, `secondAttemptFails…`, `closedTransport…`, `afterClose_…`; M-1, M-3 to M-10, M-14 to M-16 |
| AC-2 | **met in part; not fully met** | the sentence below; `serverThatNeverEnds…`, `answerThatComesInTime…`; M-11 to M-13 |
| AC-3 | met as the sentence below says | the "left" and result texts of the tests; M-3, M-4, M-14; R-51-5; the close after the `OK` is read |
| AC-4 | met for the cases the tests have | `cancelledWhileItWaits…` (the next backup, its upload), `serverThatNeverEnds…` (the next backup); R-86-6 |
| AC-5 | by the change record | "by the change record named in the brief; its close-out edits are the orchestrator's; `I4-cr.txt` holds the searches". No file under the design, the requirements or the change records was changed by this build (`I4-end.txt`) |
| IC-1 | met by reading | two files of the vendored library, 108 and 52 added lines, listed in `k9mail-vendored/NOTICE` (the entry BUG-049: `I4-cr.txt`, search 8); `ImapFolder.java` and `RemoteStore.java` untouched |

**AC-1, in the plan's words:** "AC-1: met for a run whose thread waits in a read or in a TLS handshake, or in a write on an unencrypted connection: the turn is free within 5 s of the cancel. The close comes after a grace of 2 s in which the run's work may end by itself, so a cancel does not cut an upload that the server confirms in that time. Shown by tests for a read on an unencrypted loopback connection. Seen in the planner's probe, outside the app: a read and a handshake ended within milliseconds on a connection encrypted from the start (not on one encrypted after STARTTLS), with the desktop Java runtime's TLS and one of the two kinds of socket of Conscrypt's desktop build (the engine kind, which Android 13 to 17 make by default; the kind of Android 7 to 10 was not run). Nothing was run on Android. Not within the 5 s: a connect in flight (its 30 s), a host-name lookup (the resolver's time, then the connect), the adapter's pause after it created a folder (8 s), a close that waits. Not met for a write that is blocked on an encrypted connection: the close does not end it, and the turn stays taken until the write ends by itself or the process ends. Not met within the 5 s for a read on an encrypted connection whose send buffer is full: the close does not end it, and it ends by its own limit of 120 s. What follows depends on the kind of TLS socket: with the engine kind, as far as it was run, the run then ends as a cancellation and the turn is free, and the thread that closes stays with its socket until the operating system gives the connection up; with a TLS whose second close waits behind the first, the run stays in its own close and the turn stays taken; for the kind over the file descriptor (Android 7 to 10) it is not known (seen in probes on desktop TLS, the depth check's and the planner's; not on Android) (Rule 9, limits (1) to (5); rulings 210, 213 and 215)."

**AC-2, in the plan's words:** "AC-2: met where each read of the answer returns: no read begins later than 300 s after the app's last byte. That is so always on a connection that is neither encrypted nor compressed, where a call waits for the server 420 s at most; on an encrypted or a compressed connection as long as the records arrive whole, whoever delays them. Not met whatever the server sends, nor whatever somebody on the network path does who only delays genuine bytes: a write the server does not take, a read under way on an encrypted or a compressed connection (the TLS handshake included) and a go-ahead that the server repeats have no limit (CNTR-MODERNIZATION-007, Rule 7, known gaps 6 to 8). The tests set the limit to 1.5 s and 4.5 s on unencrypted connections; the default of 300 s is read."

**The device, in the plan's words:** "Device: not run for the defect: it needs a server that misbehaves on purpose. A regression check only." The device check is the orchestrator's, after the reviews; this
build ran nothing on a device or an emulator.

**AC-3, in the plan's words:** "Nothing counts as backed up that the server has not confirmed. A message can be uploaded a second time, as Rule 6 accepts: after a time limit, and after a cancel. At a cancel the worker closes after a grace of 2 s, counted from the cancel; a second copy can arise when the rest of the loop's pass in flight (the conversion of the message, the opening of its folder, the upload and its confirmation) lasts longer than that and the close then falls between the upload's last byte and the return of its call. That needs no slow server: the first message of a run, or a large message on a slow uplink, can do it. Before this fix a cancel could not leave a second copy. Shown by a test: a cancel during an upload that the server confirms half a second later records the message once, and the next backup does not upload it again. Not shown by any run: a cancel early in a pass, or near the 2 s."

## Runs Outside the App (cited; they are not tests of the app and not runs of this build)

Everything in this section is quoted from the plan (its amendments and section 13), from the gates' reports and from
the item's notes. No figure of it was measured in this build, and none of it stands in this build's evidence.

- **The planner's probes and models** (on a clone, in a scratch folder; no Gradle, no test of the app, no device, no
  network beyond the loopback address): the library probe (the mail library's class files against a scripted
  server, as at HEAD and with the planned changes: the read side of the defect reproduced at the library's level;
  the abort released the blocked thread); the TLS probe on two desktop TLS implementations (a read and a handshake
  ended by a close; a blocked write on an encrypted connection not ended); the second library probe (a restore at
  the limit; a go-ahead that is repeated); the third library probe (uploads after a close; the limit and the folder;
  `skip`; a close that throws); the coroutine model of the helper and the model of the grace; the run of the widened
  guard and trickle; the sixth probe (a read behind a full send buffer, with and without a close by the app); the
  count of the logins of a pass; the replays of the steps with a stand-in for Gradle.
- **The gates' runs** (probes on desktop, as `plan-review.md`, `contract-verification.md` and
  `expert-depth-check.md` in this folder record them): the depth check's read and connection being opened, ended
  through the library on both TLS implementations; the trickle cut on TLS; the races forced in 30,000 runs at the
  first round and in further runs at the second; the closing alert that cannot be written; its run of the planned
  helper around the mail library near the 2 s; its model of second copies, which is a model with assumed delays and
  not the worker. The plan review's race runs on the amended code. The contract verification's count of the
  thirteen close-out searches in a clone.
- **What this build adds to them:** the ten tests of `HungConnectionTest` on the app's own code (the real worker,
  adapter and library over unencrypted loopback sockets), the red run, and the nineteen injections. It adds nothing
  on TLS, on Android or on a device.

## Runtime Claims

Each claim's probe is a test of `HungConnectionTest` (real threads, the real adapter and library, real sockets on
the loopback address, the real `BackupWorker` behind U-086's bench). Raw output: `evidence/I1-red.txt` (the probe
failing on the code before the fix), `evidence/I2-suite-first.txt`, `evidence/I2-suite.txt` and
`evidence/I4-gate.txt` (passing on the fixed code, three times), `evidence/M-1.txt` to `evidence/M-16.txt`,
`evidence/R-86-6.txt`, `evidence/R-86-13.txt`, `evidence/R-51-5.txt` (failing again when the fix is taken out line by
line, or an earlier item's duty is broken). Every probe ran in the repository's own working tree, on the files the
tool changes and restores, and nowhere else. Not reproduced by any probe: TLS, Android's sockets, the real
WorkManager (list 3 above).

- **Claim:** a backup cancelled while its thread waits in a socket read gives its turn back within 5 s, and the next backup is served.
  **Class:** concurrency/races. **Probe design:** the scripted server takes the upload's text and says nothing; a second backup waits for the turn; the job is cancelled from the test's thread. It reproduces the blocked read of the defect on an unencrypted connection and is falsifiable: it fails on the old code and under M-1, M-3, M-6, M-7 and M-10, and under R-86-6 when the turn is not given back.
  **Probe command + raw output:** `cancelledWhileItWaitsForTheServer_…`: failed 10.255 s (I1, "still runs"); passed 2.358 s, 2.282 s and 2.459 s (I2 twice, I4); failed under M-1, M-6, M-7, M-10 ("still runs"), M-3 ("retry"), R-86-6 ("end of the next backup … no result") and R-51-5 ("watermark D+0; 1 recorded").
- **Claim:** a cancel does not cut an upload that the server confirms within the grace of 2 s, and the closing thread then closes nothing.
  **Class:** timing/expiry. **Probe design:** the server confirms 500 ms after the cancel. A guard: it passes before the fix, which closes nothing. **Falsified in session 2:** without the grace the close comes first and nothing is recorded (M-14); with the latch not counted down the closing thread closes after 2 s (M-16). The margin is half a second between the close and the server's reply (M-14) and 1.5 s between the reply and the end of the grace (the passing runs); nothing was tried near the 2 s.
  **Probe command + raw output:** `cancelledDuringAnUploadTheServerConfirmsInTime_…`: passed 0.735 s (I1), 0.817 s, 0.767 s and 0.824 s (I2 twice, I4); failed after 0.33 s under M-14 ("watermark none; 0 recorded; on the server []"), after 2.182 s under M-16 ("1 by the closing thread") and under R-86-6 ("end of the backup after the cancelled upload … no result").
- **Claim:** no read of the server's answer begins after the limit, counted from the app's last byte.
  **Class:** timing/expiry. **Probe design:** a trickle of untagged lines for 8 s under a limit of 1.5 s; a guard with three waits of 3 s under 4.5 s. The default of 300 s is read, not run.
  **Probe command + raw output:** `serverThatNeverEndsItsAnswer_…`: failed 8.249 s (I1), passed 1.826 s, 1.799 s and 1.811 s (I2 twice, I4), failed under M-11 and M-13; `answerThatComesInTime_…`: passed 9.173 s (I1), 9.23 s, 9.22 s and 9.244 s (I2 twice, I4), failed after 6.237 s under M-12.
- **Claim:** after `close()` a transport makes no connection and every later operation fails with a `MailException`; a run leaves no connection open.
  **Class:** concurrency/races. **Probe design:** the server counts accepted and ended connections; calls after a close on a folder that was open.
  **Probe command + raw output:** `closedTransport_…`, `afterClose_…`, `afterABackup_…`, `afterARefusedBackup_…`: failed at I1, passed at I2 (twice) and at I4, failed under M-2, M-6, M-7, M-8, M-9, M-10 and M-15 as the table of I3 says (M-15: "IllegalStateException" at the second upload; "1 new" connection).
- **Claim:** an upload that a cancel or the limit interrupts records nothing (Rule 6's duty of the caller).
  **Class:** crash/interrupt resilience (what is left when a call is cut). **Probe design:** BUG-051's injection M-5, word for word, writes watermark and record before the upload; the new tests then find "watermark D+0; 1 recorded" after a cancelled, a refused and a timed-out upload.
  **Probe command + raw output:** `evidence/R-51-5.txt`: `RESULT run=R-51-5 cases=25 expected-failures=7 matches`.

## Capabilities Inventory (modified code)

Checked by the blobs, which are the plan's, and by the suite as far as it passed; the plan's sections 3 and 4 hold
the reading.

| File | Capability | Status |
|------|-----------|--------|
| `ImapConnection.java` | `open()`, its `finally` on failure, the read limit of 120 s, the streams and the parser, `close()` | RETAINED (`open()` gains two flag checks; the streams are wrapped at `setUpStreamsAndParser`) |
| `ImapStore.java` | `createImapConnection()`, the pool, `closeFolders()`, `closePooledConnections()` | RETAINED (`createImapConnection()` keeps its one call site's contract and returns a connection) |
| `K9MailTransport.java`, `MailTransport.java` | every operation of the port; `closeFolders()` | RETAINED (`close()` is added with a default) |
| `WorkerCancellation.kt` | `rethrowIfCancelled` | RETAINED, unchanged |
| `BackupWorker.kt` | `backUp`, `fetchAndBackupItems` (the retry mapping of a `MailException` in a run that is not cancelled), `handleAuthError` (`auth_error_after_refresh`) | RETAINED; the mapping in a cancelled run is INTENTIONALLY changed (ruling 208, SC-5; CNTR-MODERNIZATION-004, Error Handling) |
| `ScriptedImapServer.kt` | scripts, `CLOSE`, `commands`, `received`, `stored` | RETAINED (`RefusedAppendTest`: `failures=0 errors=0` in `I2-suite.txt`) |

No item is a REGRESSION by this reading, and the suite passed on these files at run 4 and again at the end gate (run 24: `I4-gate.txt`). The one test that failed at run 3 is not of these files (ruling 218).

## Contract Adherence

By the text the tool applied (the plan's section 4; the file blobs are the plan's). Line numbers are those of the
fixed files.

| Contract | Requirement | Code |
|----------|-------------|------|
| CNTR-MODERNIZATION-007 v4, the port's `close(): void` | a default that does nothing | `MailTransport.java:151` (`default void close()`) |
| CNTR-MODERNIZATION-007, Rule 7 | the adapter closes every connection and opens none afterwards | `K9MailTransport.java:286` (`store.abortConnections()`); `ImapStore.java:406` (`abortConnections()`), `:385` (`createImapConnection()`); `ImapConnection.java:783` (`abort()`), `:109` and `:125` (`failIfAborted()` at the head of `open()` and after `connect()`) |
| CNTR-MODERNIZATION-007, Rule 7 | the answer limit of 300 s | `ImapStore.java:64` (`ANSWER_TIMEOUT = 300000`); `ImapConnection.java:810` (`AnswerInput`), `:850` (`AnswerClock`) |
| CNTR-MODERNIZATION-004 v7, Rule 9 | the worker closes each transport it has used, at the end and, after a grace of 2 s, at a cancel | `WorkerCancellation.kt:62` (`CANCEL_GRACE_MS = 2_000L`), `:92` (`closingTransport`); `BackupWorker.kt:217` and `:533` (its two uses) |
| CNTR-MODERNIZATION-004, Error Handling | a `MailException` in a cancelled backup ends the run as a cancellation | `BackupWorker.kt:326` (`fetchAndBackupItems`) and `:541` (`handleAuthError`); `:161` (`doWork`) is as before |

No deviation from a contract was made. **The close-out searches of the change record ran at I4 on the end state** (`I4-cr.txt`): they find each line of this table where it is named (`MailTransport.java:151`, `K9MailTransport.java:286`, `ImapStore.java:64`, `ImapConnection.java:109` and `:125`, `WorkerCancellation.kt:62` and `:92`, `BackupWorker.kt:217`, `:533`, `:161`, `:326`, `:541`). The lines `ImapStore.java:385` and `:406` and `ImapConnection.java:783`, `:810` and `:850` are session 1's reading and are in no search.

## Integration Path

`BackupWorker.backUp` and `BackupWorker.handleAuthError` call `closingTransport` (`WorkerCancellation.kt`), which
calls `MailTransport.close()`; `K9MailTransport.close()` calls `ImapStore.abortConnections()`, which calls
`ImapConnection.abort()`. `ImapStore.createImapConnection()` hands the limit to each `ImapConnection`, whose
`setUpStreamsAndParser` wraps the streams. `:app:compileDebugKotlin` and `:app:compileDebugJavaWithJavac` passed in
run 3 (the tests ran) and again in run 24, where the debug and the release build were assembled (`I4-gate.txt`: `BUILD SUCCESSFUL`). No signature of an existing function changed.

## Files for the Orchestrator's Commit

Nothing is staged or committed by either session. The plan's list, and what the two sessions added to it:

- The eight changed files of "Files Modified" and `app/src/test/java/com/zegoggles/smssync/mail/transport/HungConnectionTest.kt`.
- `sdlc/artifacts/build/sprints/sprint-025/BUG-049/implementation-log.md` and
  `sdlc/artifacts/build/sprints/sprint-025/BUG-049/evidence/tools/bug049.py`.
- **The plan's evidence files**, under `sdlc/artifacts/build/sprints/sprint-025/BUG-049/evidence/`:
  `I0-{start,gate,coverage,lines,missed}.txt`, `I1-red.txt`, `I2-{suite,coverage,lines,missed,newmissed}.txt`,
  `M-1.txt` to `M-16.txt`, `I3-check.txt`, `R-86-6.txt`, `R-86-13.txt`, `R-51-5.txt`,
  `I4-{gate,coverage,lines,missed,newmissed,cr,final}.txt`.
- **Six evidence files the plan does not name:** `I2-suite-first.txt`, `I2-stop.txt`, `I2-check.txt` (the stop at I2
  and the state before its repeat), `I3-end-session1.txt` (the end of session 1), `I3-end-session2.txt` (all
  nineteen injections and the tree after them), `I4-end.txt` (the end checks the plan's block does not hold: the
  three document folders, the status, the four suite runs, the 24 runs, the APK's two hashes, the daemon check).
- Not the developer's, and not touched: the item's record and its row in `sprint-plan.md` (the framework's hooks
  change them), `sdlc/.skill-context.json`.

## Notes

**Rows of the decision table that fired:** D2 at run 3 (the stop; answered by ruling 218). D10 for the two files
the void coverage step wrote at run 3 (moved out of the repository, line numbers under I2). **None in runs 4 to 24;
none in session 2.**

**Every deviation from the plan's text, however small:**

1. **The run numbers are shifted by one** from run 5 on: the repeat of I2 by ruling 218 is run 4. The build has 24
   Gradle runs where the plan has 23; session 2's seven runs are runs 18 to 24 (the plan's 17 to 23). The steps keep
   the plan's names.
2. **The shell block 7.0 was read from a file** in the work folder instead of being typed into each call (session 1
   from run 4 on; session 2 throughout). Session 2 compared that file with the plan's text before it relied on it:
   27 lines, of which one differs, the line that names the work folder (console only). Behind the plan's text the
   file has one helper that writes a line into this log's injection log.
3. **The injection call of session 2** has the plan's two lines of I3 and three additions around them: the
   `APPLYING` line is written into this log first; between `restore` and `save` the lines "the tree after the
   restore:", `bug state fixed`, `state-exit=` and the status of the code folders are appended to the blobs file,
   so that each evidence file of session 2 holds the tree's state after the restore; the verdict line is written
   into this log from the evidence file. No command of the plan was changed, and the tool was not edited (its blob
   at the end is the plan's).
4. **I4's block ran in three calls** instead of one: the gate with its verdict; then `cov` and `newmissed`, only
   after `exit=0` was seen and the coverage report was present (ruling 218 (4)); then the searches, the APK and the
   final checks. The commands are the plan's.
5. **Six evidence files more than the plan names** (listed above).
6. **`mail.transport` is 325 of 367 where the plan predicts 324, and `K9MailTransport.java` reads `missed=42` where
   the plan says 43,** at I2 and at I4 alike: the new class runs the adapter's `return store;`. A covered count above
   the prediction is no stop by the plan's own rule.
7. **`preferences` was 490 of 583 at I0, 485 at I2 and 490 at I4.** The plan names both figures; the total never
   moved; the coverage verification of the gate passed at I0 and at I4.
8. **The session-2 check** also read the plan's blob and "nothing staged", which the plan's check does not hold
   (console only at that moment; in `I3-end-session2.txt` and `I4-end.txt` for the end).
9. The harness moved run 24 to the background after three minutes; its completion notice was waited for, and
   nothing was started meanwhile. (Run 3 in session 1 the same.)
10. In `I4-final.txt` the hash line reads `<hash> *-` (the plan's command hashes the file through standard input),
    and one line is Git's note about the line ends of `ScriptedImapServer.kt`; the plan calls such a note no finding.

**Found in the plan** (points 1 to 5 by session 1, 6 to 9 by session 2):

1. **I2's shell lines run `cov` and `newmissed` whatever the run's result.** After a failed test task there is no
   coverage report: `cov` then writes tracebacks, with a profile path, straight into the evidence folder (it does
   not pass through `sanitize.py`), and `newmissed` prints `RESULT newmissed none` over a file without a `MISSED`
   line. I4 has the same lines. Ruling 218 (4) answers it for this build: after a failed test task they are not run.
2. **I2's prediction for `K9MailTransport.java` is one line off:** 42 missed, not 43, and `mail.transport` 325 of
   367, not 324. The new class calls the adapter's getter for its store (`limitAnswers`), whose `return store;` was
   missed at I0. The plan's rows call a covered count above the prediction no stop.
3. **`preferences` was 490/583 at I0 and 485/583 at I2** (and 490/583 again at I4). The plan names both figures and
   says "as at I0"; the total is unchanged and no row stops on it.
4. **The existing-test search of section 6** ("none expected") looked at transports and cancelled runs. The test
   that failed at run 3 is in neither group; ruling 218 judges it a timing fault of that test.
5. **The plan's times:** the suite 2 min 10 s and the new class about 25 s; observed 1m 30s for the suite with the
   coverage report (run 4) and 18 s for the new class in the suite. In a run of the class alone the test that runs
   first (`cancelledInTheSecondAttempt…`) carries the start of the test process: 6.2 s to 10.3 s while it passed.
   No finding.
6. **Section 8 asks for "the table of the 23 Gradle runs";** with the repeat of ruling 218 there are 24.
7. **Row D11's limit of 60 s for the new class** is worded for a run that must pass. Under R-86-13, a run that must
   fail, the class took 59.37 s (the fixture's waits). No row names that case; it is recorded here and was no stop.
   The plan's "an injection up to 35 s" for the class was passed by M-1, M-6, M-7 and M-10 (36 s to 40 s) and by the
   two runs again of U-086 (50.38 s and 59.37 s), for which the plan says only that they take longer.
8. **The check of session 2** does not hold the plan's own blob, although row D1 names "another blob (the tool's
   included)"; the brief asked for it, and it was read.
9. **The end step** has no command for "nothing changed under the design, the requirements or the change records";
   the brief asked for it, and `I4-end.txt` holds it.

Nothing in the plan was found wrong in an expected set, a text fragment, a blob, a numstat pair or a search count:
all nineteen sets, every text, every blob and every count came as the plan says.

**Not done, and by whom it is to be done:** the device check of the plan's section 10 (the orchestrator's, after
the reviews, with the saved APK); the close-out edits of CR-023 and the records at the close (rulings 216 to 218);
the commit.

## Privacy Scan

The plan's four last lines, run on this log as it stands and on the evidence folder without its tools (their output
is read from the console; it cannot stand in a file the scan itself reads):

- the search for an e-mail-like token, a profile path or the application-data folder's name: **no line found,
  `scan-exit=1`** (1 = nothing found);
- the control that the scan's form reads this log: **15** lines of this log hold one of the control's two words
  (above 0);
- the control that it reads the evidence: **28** evidence files hold a `RESULT` line at the start of a line
  (above 0);
- the tools folder: `bug049.py` only.

Every evidence file passed through `sanitize.py` (`san-exit=0` each time) or was written by the plan's `cov` and
`newmissed` lines on a real report. The work folder, a user name, a host name or an e-mail address stand in no file
of the repository that this build wrote.

## Orchestrator Addendum (2026-12-25, after the reviews and the device check; before QA)

Written by the orchestrator, not by the developer. Nothing above is changed.

**The reviews.** Code review: PASS, no blocker, five warnings (`review-code.md`). Security review: PASS, no blocker, six warnings: two medium, four low (`review-security.md`). Neither asks for a change before the commit; the blobs stand.

**The scope of the claims above, stated once more because the code review found the single lines wider than their probes (W-2).** Every runtime claim of this log and every "met" in its sentence on AC-1 holds for what the ten tests of the app run: **unencrypted connections on loopback, in a unit-test process on a desktop Java runtime.** No test of the app has a TLS handshake, an encrypted connection or a blocked write. What is known of TLS comes from probes outside the app (the planner's and the depth check's, on two desktop TLS implementations) and is named so wherever it is cited. On Android see the device check below.

**The device check** (`evidence/device-check.txt`; plan section 10; rulings 213 (5) and 217 (3)). Regression (steps 1 to 4): observed: two backups of one SMS each ended in "Done" over the owner's encrypted connection, so the two new streams and the close at a run's end work over TLS on Android 16, and the next login is not disturbed. Step 5 ("Stop" at a count of 3): observed, without a cut, at the second try (the first was not conclusive: the view could not be read while a backup worked): "run cancelled" 0.67 s after the tap, the pass in flight ended by itself, the next backup ended in "Done", each message recorded once. Step 5b ("Stop" in the first message's pass): observed, without a cut, three tries: two passes in flight ended 0.28 s and 0.14 s inside the grace; the third tap came before the pass began. **That a close ends a read on Android's TLS was therefore not run: no try produced a cut.** It stays "only read" for Android (security review, S-1). **Measured:** the pass of a backup's first message lasted 2.1 to 3.0 s (ten backups), longer than the grace of 2 s; later messages 0.4 to 1.0 s (142 passes).

**Additions to the list "only read"** (from the reviews): a server that works on a search for more than 300 s while it sends progress lines (code review, W-5); that an MMS or a call with the date of the one stored before it is not taken again after a cut (security review, S-3: Rule 6's known gap, with a cancel as a new way into it); a loop of replacing starts by another app (S-4); an upload longer than the time Android gives a job (S-5); a handler that cannot start its thread, and an interrupt of the closing thread (code review, W-4); what Kotlin's delegation does with the port's default `close()` (W-1).

**The existing test that failed once** (ruling 218): the code review confirms the reading (the app's start-up signals the shared gate from a background thread after the test's reset) and finds no other way to that failure. It failed in 1 of 4 runs of the whole suite in this build.

**Where the warnings go** is decided at the close (the item's Review Findings and the bug records).

## Phase Completion Report
---
story_id: "BUG-049"
phase: "implementation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/BUG-049/implementation-log.md"
story_status: "in-progress"
current_build_phase: "implementation"
files_changed:
  - "k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapConnection.java"
  - "k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapStore.java"
  - "k9mail-vendored/NOTICE"
  - "app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java"
  - "app/src/main/java/com/zegoggles/smssync/mail/transport/MailTransport.java"
  - "app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt"
  - "app/src/main/java/com/zegoggles/smssync/service/WorkerCancellation.kt"
  - "app/src/test/java/com/zegoggles/smssync/mail/transport/ScriptedImapServer.kt"
  - "app/src/test/java/com/zegoggles/smssync/mail/transport/HungConnectionTest.kt"
tests_run: 1116
tests_passed: 1114
errors: []
notes: "Both sessions ended as planned. Session 2: the check as the hand-over says; M-14, M-15, M-16, R-86-6, R-86-13, R-51-5: six times matches, each restored and the tree checked; all nineteen injections detected with their planned sets and texts. End gate (run 24): BUILD SUCCESSFUL, 1116 tests, 0 failures, 0 errors, 2 skipped, the test task executed; service 1535 of 1697, mail.transport 325 of 367 (the plan predicts 324; known from I2), newmissed none against a real report; the thirteen close-out searches 3, 3, 1, 1, 1, 2, 2, 1, 1 and 1, 1, 1, 1; nothing under not touched; the adapter 9 0; 1116 test annotations; nothing changed under design, requirements or change records. 24 Gradle runs in all, one repeat (run 4, ruling 218); the existing test of ruling 218 failed in 1 of 4 suite-wide runs and passed at the end gate. The tree is at the fixed state, every blob the plan's; no injection applied; nothing staged or committed. Neither AC-1 nor AC-2 is met in full, by decision (rulings 208 to 215): the log has the plan's sentences. Nothing was run on TLS, on Android or on a device."
---
