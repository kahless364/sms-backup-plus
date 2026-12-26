---
artifact_type: implementation-log
story_id: "U-088"
verdict: "PASS"                        # session 3 of 3 ran as planned, to run 51: the check, M-30 to M-36, MB-1 and the seven runs again (runs 36 to 50), fifteen times `matches`, and the end gate I6 as expected (1164 tests, 0 failures, 2 skipped). No repeat, no row fired in this session. The build is complete. Earlier: session 2's first part had stopped at run 19 (M-14 judged by the set of A1, which was wrong: ruling 226)
agent: "Developer"
timestamp: "2026-12-26T12:09:26Z"
files_changed: 17
files_created: 7
tests_added: 48
tests_passing: 1162
---

# Implementation Log: U-088

## Hand-Over (kept current; read this first)

- **The build is complete: session 3 of 3 has ended as planned, at run 51.** It ran: the check `S3-check` (as
  expected); the runs 36 to 42, M-30 to M-36, and run 43, MB-1 (BUG-057's part): eight times `matches`; the runs
  44 to 50, the seven runs again of earlier items (`R-51-5`, `R-49-3`, `R-49-4`, `R-49-5`, `R-86-13`, `R-49-14`,
  `R-49-16`): seven times `matches`; run 51, the end gate I6: `BUILD SUCCESSFUL`, `exit=0`,
  `files=118 tests=1164 failures=0 errors=0 skipped=2`, `RESULT run=FINAL cases=102 expected-failures=0 matches`,
  the coverage of I4, `RESULT newmissed none beyond the expected`; then the change record's code searches
  (`evidence/I6-cr.txt`: every count as stated), the saved APK's hash and the last state check
  (`evidence/I6-final.txt`). No repeat; no row of the decision table fired in this session. See "Session 3".
- **Nothing is left to run of the plan's section 7.** What follows is the orchestrator's: the reviews, the commit,
  the device step of the plan's section 10 (a regression check only), CR-025's close-out.
- **Session 2 of 3 had ended as planned, at its end (run 35).** Its second part, after Amendment A2 of the plan,
  ran: the tool's replacement and the check `S2b-check` (as expected); run 20, M-14's second run under the name
  `M-14-a2` (`RESULT run=M-14 cases=62 expected-failures=1 may-fail=23 of-them-failed=1 matches`); the runs 21 to
  35, M-15 to M-29, fifteen times `matches`. No repeat; no row of the decision table fired in that part. See
  "Session 2, Second Part".
- **Its first part had stopped at M-14 (run 19) by row D4:** `RESULT run=M-14 cases=62 expected-failures=1 DOES NOT
  MATCH`, `judge-exit=1` (`evidence/M-14.txt`): the planned test failed with the planned text, and X5
  (`RefusalTextTest.userName_isReplacedInAnyCase_beforeTheTextIsCut`) failed beside the set of A1. Nothing was
  repeated or adjusted. The orchestrator ruled that the plan's expected set was wrong, not the code or a test
  (rulings 226 and 227 in the story's notes), and the plan's author amended the plan (Amendment A2). See "I5,
  Session 2, First Part".
- **The plan** is `sdlc/artifacts/build/sprints/sprint-025/U-088/plan.md`, blob
  `f52a9a5ed05a477d97194081c46c3e6f8b295116` (Amendment A2); session 1 and session 2's first part ran with blob
  `817d5090a69eff3c9022385089df5bea172a7dff` (Amendment A1). BUG-057's part is built (`END=FINAL; ENDSTATE=final`).
- **`START` = `9129eeda162331602aa3228dc0017c2601623ccd`** (`evidence/I0-start.txt`). **HEAD is
  `73bce2b81ae77e62951a1f3ad5dc884fb8e0b884`** (`evidence/S2b-check.txt`, `evidence/S3-check.txt`), a commit after
  `START` that holds the amended plan and the story's notes and no file of the code folders. Nothing of the build
  is committed or staged.
- **The tool** `evidence/tools/u088.py`, blob `4b7d489be9cc7253c5c8af7facc7c0f2c3388517`
  (`evidence/S2b-check.txt`, `evidence/S3-check.txt`), written again from the plan's text in session 2's second
  part; until then `36f0258c0b27e45da08403633f5e752358f13ea2` (`evidence/I0-start.txt`). Session 3 did not write
  it again; its check found the blob.
- **Baseline for new missed lines:** `BASE=I0` (I0 was not repeated).
- **The tree is at the state `final`**, the complete change: after each of the 45 injection and run-again runs
  the tool restored the files and checked every blob (`RESTORED`, `restore-exit=0` in `evidence/M-1.txt` to
  `evidence/M-36.txt`, `evidence/M-14-a2.txt`, `evidence/MB-1.txt` and the seven `evidence/R-….txt`), and
  `u state final`, called after the end gate, printed 24 lines `ok` and none `BAD` (`evidence/I6-final.txt`).
  "No Gradle daemons are running." (after the last call; on the screen).
- **The pristine copies** (`end-…` files; `evidence/pristine.txt`, `pristine-exit=0`) lie in the work folder that
  the briefs named, the same in every session, with the saved APK. The folder is outside the repository and is not
  named here.
- **Repeats:** none, in all three sessions (M-14's second run is the amendment's, not a repeat; no file with `-r2`
  exists). **Rows of the decision table that fired:** in session 1 none; in session 2's first part row D4, at M-14
  (run 19); in its second part none; in session 3 none.
- **Seen and reported as no row.** Session 1: Git's warnings about line ends in three blobs parts (I1, I2, I4);
  package `service` with 158 missed lines where the plan states 160 (I2, I4); the text of S3 under M-12 (I5).
  Session 2, second part: nothing that differs from an "Expected" paragraph; of M-14's may-fail set another test
  failed in run 20 (X4) than in run 19 (X5), which the plan names as no finding. Session 3: package `service` with
  158 missed lines again (I6); Git's warnings about line ends in `evidence/I6-final.txt` (six files); the order of
  the four pairs in `evidence/I6-cr.txt`. See "Rows of the Decision Table That Fired".
- Every figure below stands in the evidence file named beside it. What is in no evidence file is not stated as a
  figure.

## Summary

Story U-088 lets a message that the mail server refuses hold back only its own kind, and gives the screen the
server's reason; BUG-057's first criterion (a check for a cancellation right before the upload) is built with it as
a part of its own. The whole change was applied by the plan's tool in four steps, each checked by the blobs the plan
states.

Session 1, in 17 Gradle runs:

- **I0:** the start conditions hold; the gate on `START` is green with 1116 tests.
- **I1:** the 47 new tests and the version of the production code that does nothing: 39 tests fail, each with the
  planned message and value (`RESULT run=RED cases=72 expected-failures=39 matches`).
- **I2:** the story's fix: the whole suite is green with 1163 tests; no new missed line.
- **I3:** the test of BUG-057's part and the two edited tests fail as planned
  (`RESULT run=B57-RED cases=30 expected-failures=3 matches`).
- **I4:** the part's two lines: the whole suite is green with **1164 tests** on the complete change; no new missed
  line; the pristine copies are taken.
- **I5:** the injections M-1 to M-12: twelve times `matches`, each restored.

Session 2, in 18 Gradle runs (18 to 35), in two parts:

- **First part, with the plan and the tool of Amendment A1.** The check `S2-check`: as expected. **M-13** (run 18):
  `matches`, restored. **M-14** (run 19): the planned test failed with the planned text, and one test more failed,
  X5 (`RESULT run=M-14 cases=62 expected-failures=1 DOES NOT MATCH`); restored. **The part stopped there (row
  D4).** Ruling 226: the plan's expected set was wrong, not the code or a test; Amendment A2 of the plan.
- **Second part, with the plan and the tool of Amendment A2.** The tool written again from the plan and the check
  `S2b-check`: as expected. **M-14 again, as `M-14-a2`** (run 20): the required test failed with the planned text;
  of the 23 tests that may fail or pass one failed (X4) and 22 passed; the 38 others passed
  (`RESULT run=M-14 cases=62 expected-failures=1 may-fail=23 of-them-failed=1 matches`); restored. **M-15 to M-29**
  (runs 21 to 35): fifteen times `matches`, each restored.

Session 3, in 16 Gradle runs (36 to 51):

- **The check `S3-check`:** as expected (the HEAD the brief names, the tool's blob, the tree at `final`, 29 lines
  with `matches`).
- **M-30 to M-36** (runs 36 to 42): seven times `matches`, each restored. The four guards that had not been seen
  failing failed here: X9 under M-30, S4 under M-31, W14 under M-34, X10 under M-35.
- **MB-1** (run 43, BUG-057's part): C1 failed with its message (`expected: 0`, `but was : 1`); `matches`; restored.
- **The seven runs again** (runs 44 to 50), the injections of BUG-051, BUG-049 and U-086 whose methods this story
  changes: seven times `matches`, each restored. `R-49-14`, which rests on a race, failed as required.
- **I6, the end gate** (run 51): `:app:assembleDebug`, the whole suite, `:app:jacocoTestCoverageVerification`,
  `:app:assembleRelease` and the report: `BUILD SUCCESSFUL`, **1164 tests, 0 failures, 0 errors, 2 skipped**; the
  coverage of I4; no new missed line; the change record's code searches with the stated counts; the APK saved and
  hashed; the test count 1164 where `START` has 1116.

The build is complete. 51 Gradle runs in three sessions, no repeat; one stop (run 19, row D4), answered by
ruling 226 and Amendment A2 of the plan.

## I0 — Start (run 1)

`evidence/I0-start.txt`:

- HEAD `9129eeda162331602aa3228dc0017c2601623ccd`, noted as `START`; nothing before `porcelain-end`.
- `ancestor-exit=0`; nothing before `changed-since-code`.
- CR-025: `status: implemented`. The five documents of start condition C2, each with the blob the plan names:
  `1a33cb263074de07dfcbd5f75f8cfc6dac4d30e4` CNTR-MODERNIZATION-004, `df4d7352f9240dcee1234b6c1291a7b7a514349c`
  CNTR-MODERNIZATION-006, `8ed4298bb6d1d2010e1af2da35e5b07dd3ba0507` CNTR-MODERNIZATION-007,
  `75da3b2b23ca7e00271a3b4b7dec484bad055b1f` DES-MODERNIZATION-005, `53eb0c223b424792e05b6d4c9af16f56abb1738a`
  DES-MODERNIZATION-009; nothing between them and `documents-end`.
- The tool's blob `36f0258c0b27e45da08403633f5e752358f13ea2`; `u state start`: 24 lines `ok`, 7 of them `absent`;
  `state-exit=0`.
- U-085, U-086, BUG-051, BUG-049: four times `status: done`. `androidx.work:work-runtime-ktx:2.9.1`. `1116` test
  annotations at HEAD. "No Gradle daemons are running."

The gate (`:app:assembleDebug :app:testDebugUnitTest --rerun :app:jacocoTestCoverageVerification :app:assembleRelease
:app:jacocoTestReport`), `evidence/I0-gate.txt`:

- `BUILD SUCCESSFUL in 1m 19s`, `exit=0`, `refusal=none`.
- **`files=113 tests=1116 failures=0 errors=0 skipped=2`**.
- The helper `known` reported no failed test (its line goes to the screen, not to a file; the totals line above
  says the same).

Coverage, `evidence/I0-missed.txt` (the tool's `cover`) and `evidence/I0-coverage.txt` (all packages):

| Line | Value |
|------|-------|
| `PACKAGE com.zegoggles.smssync.activity` | `covered=419 of 1023` |
| `PACKAGE com.zegoggles.smssync.mail.transport` | `covered=325 of 367` |
| `PACKAGE com.zegoggles.smssync.preferences` | `covered=485 of 583` |
| `PACKAGE com.zegoggles.smssync.service` | `covered=1535 of 1697` |
| `PACKAGE com.zegoggles.smssync.service.exception` | `covered=15 of 19` |
| `FILE BackupWorker.kt` | `lines=200 missed=7` |
| `FILE WorkerRetry.kt` | `lines=4 missed=0` |
| `FILE BackupCursors.java` | `lines=44 missed=2` |
| `FILE K9MailTransport.java` | `lines=247 missed=42` |
| `FILE MessageRefusedException.java` | not in the report |
| `FILE ScriptedImapServer.kt` | `lines=77 missed=0` |
| `FILE RefusedBackupException.java` | not in the report |
| `FILE DataTypePreferences.java` | `lines=145 missed=9` |
| `FILE MainViewModel.kt` | `lines=144 missed=18` |
| `FILE StatusPreference.java` | `lines=297 missed=72` |

Against the plan's "Expected" of I0: every item as stated (`activity` inside its range of 390 to 420; `preferences`
is the 485 of "490 (or 485)"). No row of the decision table fired.

## I1 — Red (run 2)

`u tests`, `u stub`, then `:app:testDebugUnitTest --rerun` with the six classes of `u classes RED`.
`evidence/I1-red.txt`:

- The tool printed only `ok` (168 lines `ok` in the file, the verdict's lines included; no line `BAD`);
  `tests-exit=0`, `stub-exit=0`.
- `git diff --numstat -- app/src/main k9mail-vendored`, the pairs of the plan's section 4, "after N": `8 0`
  K9MailTransport.java, `44 0` DataTypePreferences.java, `9 0` BackupCursors.java, `75 0` BackupWorker.kt, `7 2`
  WorkerRetry.kt, `2 0` strings.xml, `43 1` NegativeImapResponseException.java.
- `BUILD FAILED in 1m 30s`, `exit=1`, `refusal=none`; `files=6 tests=72 failures=39 errors=0 skipped=0`.
- **`RESULT run=RED cases=72 expected-failures=39 matches`**, `judge-exit=0`. 39 tests failed, each with the message
  and the value the tool asks for; 33 passed.
- `realRefusedManualBackup_endsAfterOneAttempt_withTheReason` (S5) failed after `30.206 s`, as the plan says it
  waits. The classes' times: `RefusedAppendTest` 8.159 s, `RefusalTextTest` 7.216 s, `RefusedKindsTest` 1.518 s,
  `RefusedBackupResultTest` 2.007 s, `RefusedBackupScreenTest` 40.373 s, `HungConnectionTest` 26.198 s.

**Seen, and named in no "Expected" paragraph** (line 99 of `evidence/I1-red.txt`, between `stub-exit=0` and the
numstat pairs): Git's warning "in the working copy of 'app/src/main/java/com/zegoggles/smssync/service/WorkerRetry.kt',
LF will be replaced by CRLF the next time Git touches it", written by `git diff --numstat`. It is no line of the tool
and no `BAD`; the file's pair is the planned `7 2`, and the tool's blob check of the file is `ok` (the tool compares
with LF and leaves a file the line ends it has). No value of the "Expected" paragraph differs, so no row was taken
to fire; it is reported as seen. Nothing was changed for it.

## I2 — The story's fix, and the whole suite (run 3)

`u fix`, then `:app:testDebugUnitTest --rerun :app:jacocoTestReport`. `evidence/I2-suite.txt`:

- The tool printed only `ok`; `fix-exit=0`.
- `git diff --numstat` for the code folders, the pairs of the plan's section 4, "after U": `18 2` MainViewModel.kt,
  `21 0` StatusPreference.java, `19 3` K9MailTransport.java, `8 5` MailTransport.java, `45 0`
  DataTypePreferences.java, `9 0` BackupCursors.java, `174 2` BackupWorker.kt, `7 2` WorkerRetry.kt, `2 0`
  strings.xml, `1 1` HungConnectionTest.kt, `21 12` RefusedAppendTest.kt, `22 2` ScriptedImapServer.kt, `7 0` NOTICE,
  `3 2` ImapFolder.java, `43 1` NegativeImapResponseException.java.
- `BUILD SUCCESSFUL in 1m 56s`, `exit=0`, `refusal=none`.
- **`files=117 tests=1163 failures=0 errors=0 skipped=2`**.
- **`RESULT run=FIXED cases=72 expected-failures=0 matches`**, `judge-exit=0`.
- The helper `known` reported no failed test (the totals line says the same).

Coverage, `evidence/I2-suite-missed.txt` and `evidence/I2-suite-coverage.txt`:

| Line | Value | The plan, column "fixed" |
|------|-------|--------------------------|
| `PACKAGE com.zegoggles.smssync.activity` | `covered=436 of 1037` | 404 to 436 of 1037, by timing |
| `PACKAGE com.zegoggles.smssync.mail.transport` | `covered=368 of 410` | 368 of 410, 42 missed |
| `PACKAGE com.zegoggles.smssync.preferences` | `covered=508 of 601` | 508 (or 503) of 601 |
| `PACKAGE com.zegoggles.smssync.service` | **`covered=1601 of 1759`** | **1599 of 1759, 160 missed** |
| `PACKAGE com.zegoggles.smssync.service.exception` | `covered=20 of 24` | 20 of 24 |
| `FILE BackupWorker.kt` | `lines=260 missed=5` | 260 |
| `FILE WorkerRetry.kt` | `lines=5 missed=0` | 5 |
| `FILE BackupCursors.java` | `lines=45 missed=2` | 45 |
| `FILE K9MailTransport.java` | `lines=251 missed=42` | 251 |
| `FILE MessageRefusedException.java` | `lines=28 missed=0` | 28 |
| `FILE ScriptedImapServer.kt` | `lines=88 missed=0` | 88 |
| `FILE RefusedBackupException.java` | `lines=5 missed=0` | 5 |
| `FILE DataTypePreferences.java` | `lines=163 missed=9` | 163 |
| `FILE MainViewModel.kt` | `lines=148 missed=16` | 148 |
| `FILE StatusPreference.java` | `lines=307 missed=71` | 307 |

`evidence/I2-suite-coverage.txt` has package `mail` at `600/746`, as the plan says (no change).

**New missed lines** (`evidence/I2-suite-newmissed.txt`, baseline `I0`): **`RESULT newmissed none beyond the
expected`**, `newmissed-exit=0`. The file names no line `NEW` at all.

**Other than the plan's table, and no stop.** Package `service`: the total is the stated 1759; the covered count is
1601, so 158 lines are missed where the plan states 160. Row D9 stops for another total and for a missed count above
the stated one, and says "fewer is no stop": no row fired. Of the missed lines of `BackupWorker.kt`, the two the plan
names are gone from the list (`calendarSyncer.syncCalendar(result)` and the `Result.success(...)` of a second pass
that finds nothing: in `evidence/I0-missed.txt`, not in `evidence/I2-suite-missed.txt`), and its missed count went
from 7 to 5. Where the two further covered lines of the package are is not in an evidence file: the tool lists the
missed lines of the ten changed files only, and `WorkerRetry.kt` and `BackupCursors.java` have the missed counts
they had at I0. Package `preferences` has 508 of 601 (93 missed) after 485 of 583 at I0; both are values the plan
allows.

**Seen, and named in no "Expected" paragraph** (lines 50 to 53 of `evidence/I2-suite.txt`): the warning of Git that
I1 has, now for four files: `WorkerRetry.kt`, `HungConnectionTest.kt`, `RefusedAppendTest.kt` and
`ScriptedImapServer.kt`. Each file's pair is the planned one and each blob is `ok`. Reported as seen; nothing was
changed for it.

## I3 — B57: red for BUG-057's part (run 4)

`u b57tests`, then `:app:testDebugUnitTest --rerun` with the three classes of `u classes B57-RED`.
`evidence/I3-b57red.txt`:

- The tool printed only `ok`; `b57tests-exit=0`.
- `BUILD FAILED in 37s`, `exit=1`, `refusal=none`; `files=3 tests=30 failures=3 errors=0 skipped=0`.
- **`RESULT run=B57-RED cases=30 expected-failures=3 matches`**, `judge-exit=0`.
- The three: `CancelBeforeUploadTest.cancelledWhileTheFolderIsBeingOpened_neverUploads_andTheNextBackupTakesTheSms`
  (C1) with "uploads of a backup that was cancelled while its folder was being opened", `expected: 0`,
  `but was : 1`; `LateVisibleSmsBackupTest.ac19_onlyRowsWithinWAreReturned_oneExtraQuery_noExtraServerCall` with
  `missing (1): openFolder`; `LateVisibleSmsRegressionTest.ac6_inOrderSequence_isTheStartCommitSequence`, whose
  expected lists now name the second `openFolder`. The 27 other tests of the three classes passed.

Against the plan's "Expected" of I3: as stated. No row fired.

## I4 — B57: the part's fix, and the whole suite on the complete change, before any injection (run 5)

`u b57fix`, then `:app:testDebugUnitTest --rerun :app:jacocoTestReport`. `evidence/I4-suite.txt`:

- The tool printed only `ok`; `b57fix-exit=0`.
- `git diff --numstat` for the code folders, the pairs of the plan's section 4, "at the end": `18 2`
  MainViewModel.kt, `21 0` StatusPreference.java, `19 3` K9MailTransport.java, `8 5` MailTransport.java, `45 0`
  DataTypePreferences.java, `9 0` BackupCursors.java, `180 2` BackupWorker.kt, `7 2` WorkerRetry.kt, `2 0`
  strings.xml, `1 1` HungConnectionTest.kt, `21 12` RefusedAppendTest.kt, `22 2` ScriptedImapServer.kt, `1 1`
  LateVisibleSmsBackupTest.kt, `3 3` LateVisibleSmsRegressionTest.kt, `7 0` NOTICE, `3 2` ImapFolder.java, `43 1`
  NegativeImapResponseException.java.
- `BUILD SUCCESSFUL in 1m 36s`, `exit=0`, `refusal=none`.
- **`files=118 tests=1164 failures=0 errors=0 skipped=2`**.
- **`RESULT run=FINAL cases=102 expected-failures=0 matches`**, `judge-exit=0`.
- The helper `known` reported no failed test (the totals line says the same).

Coverage, `evidence/I4-suite-missed.txt` and `evidence/I4-suite-coverage.txt`:

| Line | Value | The plan, column "end" |
|------|-------|------------------------|
| `PACKAGE com.zegoggles.smssync.activity` | `covered=436 of 1037` | 404 to 436 of 1037, by timing |
| `PACKAGE com.zegoggles.smssync.mail.transport` | `covered=368 of 410` | 368 of 410, 42 missed |
| `PACKAGE com.zegoggles.smssync.preferences` | `covered=508 of 601` | 508 (or 503) of 601 |
| `PACKAGE com.zegoggles.smssync.service` | **`covered=1603 of 1761`** | **1601 of 1761, 160 missed** |
| `PACKAGE com.zegoggles.smssync.service.exception` | `covered=20 of 24` | 20 of 24 |
| `FILE BackupWorker.kt` | `lines=262 missed=5` | 262 |
| `FILE WorkerRetry.kt` | `lines=5 missed=0` | 5 |
| `FILE BackupCursors.java` | `lines=45 missed=2` | 45 |
| `FILE K9MailTransport.java` | `lines=251 missed=42` | 251 |
| `FILE MessageRefusedException.java` | `lines=28 missed=0` | 28 |
| `FILE ScriptedImapServer.kt` | `lines=88 missed=0` | 88 |
| `FILE RefusedBackupException.java` | `lines=5 missed=0` | 5 |
| `FILE DataTypePreferences.java` | `lines=163 missed=9` | 163 |
| `FILE MainViewModel.kt` | `lines=148 missed=16` | 148 |
| `FILE StatusPreference.java` | `lines=307 missed=71` | 307 |

`evidence/I4-suite-coverage.txt` has package `mail` at `600/746`.

**New missed lines** (`evidence/I4-suite-newmissed.txt`, baseline `I0`): **`RESULT newmissed none beyond the
expected`**, `newmissed-exit=0`; no line `NEW`.

**Pristine copies** (`evidence/pristine.txt`): only `ok`, `pristine-exit=0`.

**Other than the plan's table, and no stop.** Package `service` as at I2: the stated total, 1761, and 158 missed
lines where the plan states 160 ("fewer is no stop", row D9). No row fired.

**Seen, and named in no "Expected" paragraph** (the blobs part of `evidence/I4-suite.txt`): the warning of Git that
I1 and I2 have, now for six files: the four of I2 and `LateVisibleSmsBackupTest.kt`,
`LateVisibleSmsRegressionTest.kt`. Each file's pair is the planned one and each blob is `ok`.

## I5 — Injections M-1 to M-12 (runs 6 to 17)

Each in one call of `inj M-n`: `u inject`, `:app:testDebugUnitTest --rerun` with the five classes of
`u classes M-n` (`RefusedAppendTest`, `RefusalTextTest`, `RefusedKindsTest`, `RefusedBackupResultTest`,
`RefusedBackupScreenTest`), `u restore`, and the verdict. Each of the twelve evidence files has: only `ok` from the
tool, `APPLIED M-n`, `RESTORED`, `restore-exit=0`, `exit=1`, `refusal=none`, `RESULT run=M-n … matches` with the
numbers of the plan's section 6, and `judge-exit=0`. The Gradle lines are in "The Gradle Runs".

| Id | Totals | The tool | Failed (the plan's names; A_… are tests of `RefusedAppendTest`) |
|----|--------|----------|------|
| M-1 | `files=5 tests=62 failures=20 errors=0 skipped=0` | `RESULT run=M-1 cases=62 expected-failures=20 matches` | A_SMS, A_THREE, K6, K5, K7, K2, K8e, K3, K1, W6, W16, W1, W13, W11, W17, W3, W4, W12, W19, S5 |
| M-2 | `files=5 tests=62 failures=7 errors=0 skipped=0` | `RESULT run=M-2 cases=62 expected-failures=7 matches` | A_THREE, K4, K6, K7, K2, K3, K1 |
| M-3 | `files=5 tests=62 failures=16 errors=0 skipped=0` | `RESULT run=M-3 cases=62 expected-failures=16 matches` | A_SMS, A_THREE, K6, K5, K2, K3, K1, W2, W5, W1, W13, W11, W17, W3, W4, S5 |
| M-4 | `files=5 tests=62 failures=8 errors=0 skipped=0` | `RESULT run=M-4 cases=62 expected-failures=8 matches` | A_SEARCH, K8a, K8b, K8d, K8e, W15, W16, W19 |
| M-5 | `files=5 tests=62 failures=4 errors=0 skipped=0` | `RESULT run=M-5 cases=62 expected-failures=4 matches` | A_SEARCH, X8, K8b, K8d |
| M-6 | `files=5 tests=62 failures=5 errors=0 skipped=0` | `RESULT run=M-6 cases=62 expected-failures=5 matches` | A_THREE, K6, K7, K2, K1 |
| M-7 | `files=5 tests=62 failures=1 errors=0 skipped=0` | `RESULT run=M-7 cases=62 expected-failures=1 matches` | W4 |
| M-8 | `files=5 tests=62 failures=1 errors=0 skipped=0` | `RESULT run=M-8 cases=62 expected-failures=1 matches` | W5 |
| M-9 | `files=5 tests=62 failures=12 errors=0 skipped=0` | `RESULT run=M-9 cases=62 expected-failures=12 matches` | A_SMS, A_THREE, K7, W18, W6, W16, W20, W1, W10, W4, W7, W19 |
| M-10 | `files=5 tests=62 failures=4 errors=0 skipped=0` | `RESULT run=M-10 cases=62 expected-failures=4 matches` | X4, X3, X2, X5 |
| M-11 | `files=5 tests=62 failures=1 errors=0 skipped=0` | `RESULT run=M-11 cases=62 expected-failures=1 matches` | X5 |
| M-12 | `files=5 tests=62 failures=3 errors=0 skipped=0` | `RESULT run=M-12 cases=62 expected-failures=3 matches` | S5, S3, S1 |

- **S3 under M-12** (`serversWords_areShownCharacterForCharacter`; the one text the plan does not predict): the
  test reported its own asserting line, "the row after a refusal whose words hold format characters, markup and a
  link", with `but was : ERROR: Error, Last item backed up: never` (`evidence/M-12.txt`). The tool takes any failure
  of S3 in this run.
- **S5 under M-1** waited its 30 s, as the plan says (`failed 30.271 s`, `evidence/M-1.txt`); under M-3 and M-12 it
  failed on a comparison in under a second.
- No injection's run was repeated, and none failed to match. After M-12 the tree is at the state `final`
  (`RESTORED`, `restore-exit=0`, and only `ok` in the restore's check, `evidence/M-12.txt`).

Against the plan's "Expected" of I5: as stated, twelve times. No row fired.

## Session 2 — the Check (`S2-check`)

The plan's check of "Session 2", before the first run. `evidence/S2-check.txt`:

- HEAD `9129eeda162331602aa3228dc0017c2601623ccd`, which is `START`.
- Under the code folders, 24 lines and nothing else: the 14 paths of the plan's section 8, "Files", under
  `app/src/main` and `k9mail-vendored` (12 with ` M`, 2 with `??`) and the 10 under `app/src/test` (5 with ` M`,
  5 with `??`).
- The tool's blob `36f0258c0b27e45da08403633f5e752358f13ea2`.
- `u state final`: 24 lines `ok`, no line `BAD`; `state-exit=0`.
- Twelve lines `M-1` to `M-12`, each with its `RESULT … matches` (the numbers of the table of I5 above).
- "No Gradle daemons are running."

Against the plan's "Expected" of the check: as stated. No row fired.

## I5, Session 2, First Part — M-13 and M-14 (runs 18 and 19), with the Plan and the Tool of Amendment A1

Each in one call of `inj M-n`, as in session 1, with the same five classes. **This part stopped at M-14 (row D4);
it did not run M-15 to M-29.** What follows in this section is the record of that stop, as it was written then;
the second part is in the next section.

| Id | Totals | The tool | Failed (the plan's names; A_… are tests of `RefusedAppendTest`) |
|----|--------|----------|------|
| M-13 | `files=5 tests=62 failures=4 errors=0 skipped=0` | `RESULT run=M-13 cases=62 expected-failures=4 matches` | S2, S5, S3, S1 |
| M-14 | `files=5 tests=62 failures=2 errors=0 skipped=0` | **`RESULT run=M-14 cases=62 expected-failures=1 DOES NOT MATCH`** | A_SAME (planned), **X5 (not in the plan's set)** |

**M-13** (`evidence/M-13.txt`): only `ok` from the tool (172 lines `ok`, none `BAD`), `APPLIED M-13`, `RESTORED`,
`restore-exit=0`, `BUILD FAILED in 42s`, `exit=1`, `refusal=none`, `judge-exit=0`. S1, S3 and S5 failed with
`ERROR: Error, Error during backup/restore:` and `Error` where the refusal's sentence is expected; S2 failed on its
comparison after `7.536 s`, S5 after `0.555 s`. Against the plan's "Expected": as stated. No row fired.

**M-14** (`evidence/M-14.txt`; the fault: the library writes the message's text after a final reply that is not
`OK`, in `ImapFolder.java`). The plan's set: A_SAME, and only it.

- The tool's lines before the run and at the restore are all `ok`: `APPLIED M-14`, `RESTORED`, `restore-exit=0`.
  `BUILD FAILED in 39s`, `exit=1`, `refusal=none`. In the whole file 171 lines `ok` and one line `BAD`.
- **As planned** (line 129): `ok  failed 0.098 s afterARefusal_theNextUploadUsesTheSameConnection`, with "words the
  server has read as commands and that are none of IMAP's", `expected: []`,
  `but was : [<1700000000000@test>, 1700000000000, 1.0, text/plain;, charset=utf-8, quoted-printable, <1700000001000@test>, 1700000001000]`.
- **Not planned** (lines 153 to 159): `BAD failed 0.161 s userName_isReplacedInAnyCase_beforeTheTextIsCut` (X5), with
  "what the port gives for a text with the user name across the limit", `value of: refusal(...)`,
  `expected: MessageRefusedException: ` followed by 197 times `x` and `… …`, `but was : MailException: <none>`. The
  message is that of the test's second asserting line; its first asserting line did not fail.
- The 60 other tests passed, the nine other tests of `RefusalTextTest` among them (lines 145 to 160).
- `RESULT run=M-14 cases=62 expected-failures=1 DOES NOT MATCH`, `judge-exit=1` (lines 202, 203).
- **Row D5 does not apply:** the extra failure is a test case that ran and failed on a comparison, no class-level
  failure; the text `.robolectric-download-lock` is not in the file. **Row D4 applies: stop and report; no
  repeat.** The run was not repeated. Whether X5 fails under M-14 every time is therefore not known: it was run
  once.

**Read after the stop, in the run's raw result files** (the test task's XML files in the build folder; they are no
evidence files, and the next Gradle run removes them; a copy lies in the work folder). Nothing was changed for it,
and it is a reading, no finding of a gate:

- The error stream of `RefusalTextTest` in that run holds 11 times
  `Exception in thread "bug051-imap-…" java.lang.IndexOutOfBoundsException: Index: 1, Size: 1`, each at
  `ScriptedImapServer$Conversation.run(ScriptedImapServer.kt:101)`; that of `RefusedAppendTest` 6 times, that of
  `RefusedKindsTest` 10 times; those of `RefusedBackupResultTest` and `RefusedBackupScreenTest` none.
- Line 101 of `ScriptedImapServer.kt` is `val (tag, command) = readLine().split(" ", limit = 2)`: a line without a
  space ends the server's thread for that connection with this exception.
- X5 uploads twice in one test (`refusal(…)` in each of its two asserting lines); the second upload gave a
  `MailException` that is not the subtype.
- **Not established:** that the one follows from the other (that the text which the injected library writes after
  the refusal is what ends the server's thread, and that X5's second upload then meets the ended connection); why
  `replyWithoutWords_hasNoText`, which uploads four times in one test, passed in the same run; whether the result
  depends on timing.
- **Since then:** Amendment A2 of the plan gives its author's reading of the mechanism (the plan's section 6, "M-14
  under Amendment A2", and its probe 3 with plain sockets outside the app). This build did not establish it and ran
  no probe for it. What the build adds is run 20: under the same fault another test of the may-fail set failed
  (X4) and X5 passed.

## Session 2, Second Part — after Amendment A2 (runs 20 to 35)

### What Amendment A2 changed for the build

- **The plan** is now blob `f52a9a5ed05a477d97194081c46c3e6f8b295116` (Amendment A2, after ruling 226 and ruling
  227 of the story's notes). **HEAD is `73bce2b81ae77e62951a1f3ad5dc884fb8e0b884`** (`evidence/S2b-check.txt`), the
  commit the brief of this part names: it holds the amended plan and the story's notes. `START` stays `9129eeda`;
  no file of the code folders was committed since (`ancestor-exit=0`, nothing before `changed-since-start`). The
  build's code and tests are uncommitted in the working tree as before.
- **Nothing of the build changed:** no test, no wait, no limit, no line of code, no pristine copy, no blob of a
  state (the amendment's words); the check found the 24 files with the blobs they had (24 lines `ok`).
- **The tool was written again from the plan's text, in place of the file of A1:** its blob is now
  `4b7d489be9cc7253c5c8af7facc7c0f2c3388517` (`evidence/S2b-check.txt`), before
  `36f0258c0b27e45da08403633f5e752358f13ea2` (`evidence/I0-start.txt`, `evidence/S2-check.txt`). By the amendment
  it differs in the judge: a run can have a may-fail set, whose tests are printed as `may passed` or `may failed`
  and are never a difference, and for such a run the judge counts the scripted server's exception in each class's
  error stream.
- **M-14's expected set:** one test must fail with the planned text (A_SAME), 23 tests may fail or pass (their
  result under this fault is not determined), 38 must pass. The set of A1 (A_SAME and only it) was wrong (ruling
  226 (1)); the code and the tests were not.
- **M-14 was run a second time under a name of its own, `M-14-a2` (run 20).** It is the amendment's run, not a
  repeat by row D5. The files of the first run (run 19, `M-14`) stay as they are.
- **The numbers of the runs moved by one:** session 2 now has the runs 18 to 35 (M-14 twice), session 3 the runs
  36 to 51. Where an entry of session 2's first part named M-15 to M-29 as "runs 20 to 34", it meant the numbers of
  A1; they are the runs 21 to 35 now.
- Rows D1, D4 and D12 of the decision table are those of A2: a test of M-14's may-fail set that fails or passes is
  no difference and no row, also between the two runs of M-14.

### The check (`S2b-check`)

First the tool's replacement (`written`, on the screen), then the plan's check. `evidence/S2b-check.txt`:

- HEAD `73bce2b81ae77e62951a1f3ad5dc884fb8e0b884`, the HEAD the brief names.
- `ancestor-exit=0`; nothing before `changed-since-start`.
- Under the code folders the 24 lines of the plan's section 8, "Files", and nothing else (12 ` M` and 2 `??` under
  `app/src/main` and `k9mail-vendored`; 5 ` M` and 5 `??` under `app/src/test`).
- **The tool's blob `4b7d489be9cc7253c5c8af7facc7c0f2c3388517`.**
- `u state final`: 24 lines `ok`, no line `BAD`; `state-exit=0`.
- Thirteen lines `M-1` to `M-13`, each with its `RESULT … matches`; for M-14 the line of its first run,
  `RESULT run=M-14 cases=62 expected-failures=1 DOES NOT MATCH`.
- "No Gradle daemons are running."

Against the plan's "Expected" of the check: as stated. Row D1 did not fire.

### M-14's second run, `M-14-a2` (run 20)

`inj M-14 M-14-a2`. `evidence/M-14-a2.txt`:

- Only `ok` from the tool before the run and at the restore (110 blob lines `ok`, no line `BAD` in the whole
  file); `APPLIED M-14`, `RESTORED`, `restore-exit=0`. `BUILD FAILED in 27s`, `exit=1`, `refusal=none`;
  `files=5 tests=62 failures=2 errors=0 skipped=0`.
- **The required failure** (line 129): `ok  failed 0.096 s afterARefusal_theNextUploadUsesTheSameConnection`, with
  "words the server has read as commands and that are none of IMAP's", `expected: []`,
  `but was : [<1700000000000@test>, 1700000000000, 1.0, text/plain;, charset=utf-8, quoted-printable, <1700000001000@test>, 1700000001000]`:
  the text of run 19, word for word.
- **Of the 23 tests of the may-fail set, one failed and 22 passed.** The one (line 148):
  `may failed 0.17 s longText_isCutTo200_andEndsInAnEllipsis` (**X4**; the tool's reason: "one refused upload"),
  with "what the port gives for a text of 300 characters", `value of: refusal(...)`,
  `expected: MessageRefusedException: ` followed by the alphabet's letters and `…`, `but was : MailException: <none>`.
  **In run 19 it was another test of the set, X5**, which passed in run 20 (`may passed 0.078 s`). By the plan
  no test of the 23 is a finding, whichever of them fail, and no number of them is a stop (rows D4 and D12 as A2
  has them).
- 38 lines `ok  passed`; no line `BAD`.
- **The judge's lines on the server's exception:**
  `class RefusedAppendTest error stream: 7 times IndexOutOfBoundsException`,
  `class RefusalTextTest error stream: 9 times IndexOutOfBoundsException`,
  `class RefusedKindsTest error stream: 10 times IndexOutOfBoundsException`,
  `class RefusedBackupResultTest error stream: 0 times IndexOutOfBoundsException`,
  `class RefusedBackupScreenTest error stream: 0 times IndexOutOfBoundsException`. (The plan gives 6, 11, 10, 0 and
  0 for run 19, read in that run's result files; run 19's evidence file has no such lines, its judge was A1's.)
- **`RESULT run=M-14 cases=62 expected-failures=1 may-fail=23 of-them-failed=1 matches`**, `judge-exit=0`
  (lines 207, 208).
- The call wrote `evidence/M-14-a2.txt` and, in the work folder, files whose names begin `M-14-a2`. **The files of
  the first run were not touched:** `evidence/M-14.txt` and the four of the work folder had the same Git blobs
  before the check and after run 20 (compared on the screen; in no evidence file).

Against the plan's "Expected" of the run: as stated. No row fired.

**Both runs of M-14, side by side:**

| Run | Name | Judged by | Result | Failed |
|-----|------|-----------|--------|--------|
| 19 | `M-14` | the set of A1 (A_SAME and only it), which was wrong | `RESULT run=M-14 cases=62 expected-failures=1 DOES NOT MATCH`, `judge-exit=1`; row D4, the stop, Amendment A2 (`evidence/M-14.txt`) | A_SAME with the planned text; X5 |
| 20 | `M-14-a2` | the set of A2 (A_SAME must fail, 23 may fail or pass, 38 must pass) | `RESULT run=M-14 cases=62 expected-failures=1 may-fail=23 of-them-failed=1 matches`, `judge-exit=0` (`evidence/M-14-a2.txt`) | A_SAME with the planned text; of the 23: X4 |

### M-15 to M-29 (runs 21 to 35)

Each in one call of `inj M-n`, with the same five classes. One row for each injection that has run.

| Id | Totals | The tool | Failed (the plan's names; A_… are tests of `RefusedAppendTest`) |
|----|--------|----------|------|
| M-15 | `files=5 tests=62 failures=10 errors=0 skipped=0` | `RESULT run=M-15 cases=62 expected-failures=10 matches` | A_SMS, A_THREE, K6, K5, K3, K1, W1, W11, W17, S5 |
| M-16 | `files=5 tests=62 failures=12 errors=0 skipped=0` | `RESULT run=M-16 cases=62 expected-failures=12 matches` | K6, K5, K7, K8e, K3, K1, W16, W13, W17, W12, W19, S5 |
| M-17 | `files=5 tests=62 failures=5 errors=0 skipped=0` | `RESULT run=M-17 cases=62 expected-failures=5 matches` | K2, W2, W5, W11, W4 |
| M-18 | `files=5 tests=62 failures=7 errors=0 skipped=0` | `RESULT run=M-18 cases=62 expected-failures=7 matches` | A_SEARCH, K8a, K8b, K8d, K8e, W15, W16 |
| M-19 | `files=5 tests=62 failures=7 errors=0 skipped=0` | `RESULT run=M-19 cases=62 expected-failures=7 matches` | K6, K5, K8e, K3, K1, W6, W13 |
| M-20 | `files=5 tests=62 failures=4 errors=0 skipped=0` | `RESULT run=M-20 cases=62 expected-failures=4 matches` | K7, W6, W20, W7 |
| M-21 | `files=5 tests=62 failures=3 errors=0 skipped=0` | `RESULT run=M-21 cases=62 expected-failures=3 matches` | K8e, W16, W12 |
| M-22 | `files=5 tests=62 failures=2 errors=0 skipped=0` | `RESULT run=M-22 cases=62 expected-failures=2 matches` | K8e, W16 |
| M-23 | `files=5 tests=62 failures=1 errors=0 skipped=0` | `RESULT run=M-23 cases=62 expected-failures=1 matches` | W11 |
| M-24 | `files=5 tests=62 failures=1 errors=0 skipped=0` | `RESULT run=M-24 cases=62 expected-failures=1 matches` | W17 |
| M-25 | `files=5 tests=62 failures=1 errors=0 skipped=0` | `RESULT run=M-25 cases=62 expected-failures=1 matches` | W9 |
| M-26 | `files=5 tests=62 failures=2 errors=0 skipped=0` | `RESULT run=M-26 cases=62 expected-failures=2 matches` | W8, W19 |
| M-27 | `files=5 tests=62 failures=3 errors=0 skipped=0` | `RESULT run=M-27 cases=62 expected-failures=3 matches` | A_MALFORMED, K8c, W19 |
| M-28 | `files=5 tests=62 failures=1 errors=0 skipped=0` | `RESULT run=M-28 cases=62 expected-failures=1 matches` | W13 |
| M-29 | `files=5 tests=62 failures=1 errors=0 skipped=0` | `RESULT run=M-29 cases=62 expected-failures=1 matches` | W18 |

Each of the fifteen evidence files (`evidence/M-15.txt` to `evidence/M-29.txt`) has: only `ok` from the tool (110
blob lines `ok`, no line `BAD`), `APPLIED M-n`, `RESTORED`, `restore-exit=0`, `exit=1`, `refusal=none`,
`RESULT run=M-n cases=62 expected-failures=… matches` with the numbers of the plan's section 6 (10, 12, 5, 7, 7, 4,
3, 2, 1, 1, 1, 2, 3, 1, 1), and `judge-exit=0`. The text `.robolectric-download-lock` is in none of them. The
Gradle lines are in "The Gradle Runs".

- **S5 under M-15** waited its 30 s, as the plan says (`failed 30.248 s`, "the refused backup has ended within
  30000 ms; state CALC", `evidence/M-15.txt`); under M-16 it failed on a comparison (`…fused a message (SMS). The
  server says…` where `(SMS, MMS)` is expected).
- **M-27**, the one sequence on the wire that the plan names as read and never run (K8c: the run goes on with the
  MMS after the reply that cannot be read): `replyThatCannotBeRead_failsAtOnce_andNoOtherKindIsOffered` failed with
  the planned piece, `but was : success [SMS+0, MMS+120] SMS none; MMS D+120; CALLLOG none; 0 recorded; marked []`
  (line 159 of `evidence/M-27.txt`); A_MALFORMED (line 128) and W19 failed beside it, as planned, and the 59
  others passed.
- **M-22** (K8e goes on after the MMS folder's connection has ended): K8e failed with the planned piece,
  `failure(message_refused) [SMS+0, MMS+120, CALLLOG+300]` (`evidence/M-22.txt`).
- **Guards seen failing for the first time in this part:** K8c under M-27, W8 under M-26
  (`kindTheLimitLeftOut_keepsItsMark`: "marks after a backup that did not query the MMS", `expected: [MMS]`,
  `but was : []`, `evidence/M-26.txt`). **A red test seen failing under an injection for the first time:** W9 under
  M-25 ("marks after clearLastSyncData()", `expected: []`, `but was : [SMS, MMS, CALLLOG]`, `evidence/M-25.txt`).
- **W13 under M-28** (`refusalThenACancelDuringTheNextKind_endsAsACancellation`): "end of a backup that was
  cancelled during its MMS, after a refused SMS", `expected: cancelled`, `but was : failure(message_refused)` (line
  172 of `evidence/M-28.txt`).
- No injection's run was repeated, and none failed to match. After M-29 the tree is at the state `final`
  (`RESTORED`, `restore-exit=0`, and only `ok` in the restore's check, `evidence/M-29.txt`).

Against the plan's "Expected each time" of I5: as stated, fifteen times. No row fired.

## Session 3 (runs 36 to 51)

With the plan of Amendment A2 (blob `f52a9a5ed05a477d97194081c46c3e6f8b295116`) and its tool, as session 2's
second part. HEAD, `START`, the work folder and the tree's state are those of that part's end. The session ran as
the plan's "Session 3" has it: the check, fifteen calls of `inj`, the end gate I6 and what follows it. One call
each; no call was interrupted.

### The check (`S3-check`)

The check of session 2's second part without its first command (the tool's file stays; its blob is checked), with
`seq 1 29`. `evidence/S3-check.txt`:

- HEAD `73bce2b81ae77e62951a1f3ad5dc884fb8e0b884`, the HEAD the brief names.
- `ancestor-exit=0`; nothing before `changed-since-start`.
- Under the code folders the 24 lines of the plan's section 8, "Files", and nothing else (12 ` M` and 2 `??` under
  `app/src/main` and `k9mail-vendored`; 5 ` M` and 5 `??` under `app/src/test`).
- The tool's blob `4b7d489be9cc7253c5c8af7facc7c0f2c3388517`.
- `u state final`: 24 lines `ok`, no line `BAD`; `state-exit=0`.
- 29 lines `M-1` to `M-29`, each with its `RESULT … matches`; the line of M-14 is that of its second run,
  `RESULT run=M-14 cases=62 expected-failures=1 may-fail=23 of-them-failed=1 matches`.
- "No Gradle daemons are running."

Against the plan's "Expected" of the check: as stated. Row D1 did not fire.

### M-30 to M-36 and MB-1 (runs 36 to 43)

Each in one call of `inj`. M-30 and M-32 to M-36 execute the five classes of the earlier injections (62 tests);
M-31 also `FinishedRunScreenTest` (71 tests); MB-1 executes `CancelBeforeUploadTest`, `LateVisibleSmsBackupTest`
and `LateVisibleSmsRegressionTest` (30 tests).

| Id | Totals | The tool | Failed (the plan's names; A_… are tests of `RefusedAppendTest`) |
|----|--------|----------|------|
| M-30 | `files=5 tests=62 failures=1 errors=0 skipped=0` | `RESULT run=M-30 cases=62 expected-failures=1 matches` | X9 |
| M-31 | `files=6 tests=71 failures=2 errors=0 skipped=0` | `RESULT run=M-31 cases=71 expected-failures=2 matches` | S4, `FinishedRunScreenTest.failedBackup_isStillAnError` |
| M-32 | `files=5 tests=62 failures=2 errors=0 skipped=0` | `RESULT run=M-32 cases=62 expected-failures=2 matches` | W17, S5 |
| M-33 | `files=5 tests=62 failures=21 errors=0 skipped=0` | `RESULT run=M-33 cases=62 expected-failures=21 matches` | A_NOGO, A_SMS, A_THREE, A_LOGIN, A_NO, A_TAG, A_BAD, X7, X1, X4, X6, X3, X2, X5, K6, K5, K7, K2, K8e, K3, K1 |
| M-34 | `files=5 tests=62 failures=1 errors=0 skipped=0` | `RESULT run=M-34 cases=62 expected-failures=1 matches` | W14 |
| M-35 | `files=5 tests=62 failures=1 errors=0 skipped=0` | `RESULT run=M-35 cases=62 expected-failures=1 matches` | X10 |
| M-36 | `files=5 tests=62 failures=2 errors=0 skipped=0` | `RESULT run=M-36 cases=62 expected-failures=2 matches` | K2, K1 |
| MB-1 | `files=3 tests=30 failures=1 errors=0 skipped=0` | `RESULT run=MB-1 cases=30 expected-failures=1 matches` | C1 |

Each of the eight evidence files (`evidence/M-30.txt` to `evidence/M-36.txt`, `evidence/MB-1.txt`) has: only `ok`
from the tool (110 blob lines `ok`, no line `BAD`), `APPLIED` with its id, `RESTORED`, `restore-exit=0`, `exit=1`,
`refusal=none`, the `RESULT` line with the numbers of the plan's section 6 (62 and 1; 71 and 2; 62 and 2; 62 and
21; 62 and 1; 62 and 1; 62 and 2; 30 and 1), and `judge-exit=0`. The text `.robolectric-download-lock` is in none
of them. The Gradle lines are in "The Gradle Runs".

- **X9 under M-30** (`emptyOrMissingUserName_replacesNothing`; the guard's first failure): "the text with an empty
  user name", `expected: Mailbox is full`, `but was : …M…a…i…l…b…o…x… …i…s… …f…u…l…l…` (line 148 of
  `evidence/M-30.txt`).
- **S4 under M-31** (`otherFailures_areShownAsBefore`; the guard's first failure): "the row after a failed backup
  with the reason of 20 characters"; where `ERROR: Error, Error during backup/restore:` and `Error` are expected,
  the row was `ERROR: Error, The mail server refused a message (SMS). The server says: “Mailbox is full”. The next
  backup tries it again.` (line 186 of `evidence/M-31.txt`). Beside it the existing test
  `FinishedRunScreenTest.failedBackup_isStillAnError` failed, as planned (line 202): its row was `ERROR 0 of 0:
  Error, The mail server refused a message () and gave no reason. The next backup tries it again.`
- **M-32:** W17 with `refused_kinds=SMS` where `refused_kinds=SMS,CALLLOG` is expected (line 175 of
  `evidence/M-32.txt`); S5 with `…fused a message (SMS). The server says…` where `(SMS, MMS)` is expected (line
  192).
- **M-33** (the adapter's catch of a refusal is gone): the 21 of the plan. The five tests of `RefusedAppendTest`
  that ask for the type: "type of the failure", `expected: MessageRefusedException`, `but was : MailException`.
  X1 to X7: `but was : MailException: <none>`. A_SMS and A_THREE: `retry` where `failure` is expected. K1, K2, K3,
  K5, K6: only what was offered before the refusal is on the server (`[SMS+0]`, or `[]` for K3); K7:
  `[SMS+1, SMS+2, MMS+120, CALLLOG+300]`; K8e: `retry [SMS+0] SMS none; … marked []`. **X1, X6 and X7, and the
  five type tests of `RefusedAppendTest`, had failed at I1 only; this is their first failure under an injection**
  (`evidence/M-33.txt`).
- **W14 under M-34** (`refusalThatArrivesInACancelledRun_isNotNoted`; the guard's first failure): "marks after a
  refusal in a cancelled run", `expected: []`, `but was : [SMS]` (line 178 of `evidence/M-34.txt`).
- **X10 under M-35** (`noCharacterIsCutInHalf`; the guard's first failure): "length, last character and the one
  before it, of 300 units cut after an even number", `expected: 199 true true`, `but was : 200 true false` (line
  144 of `evidence/M-35.txt`).
- **M-36:** K1 and K2 with "counts the MANUAL backup published" and "counts the REGULAR backup published",
  `expected: [1 of 5 SMS, 2 of 3 MMS, 3 of 3 CALLLOG]`, `but was : [1 of 5 SMS, 2 of 5 MMS, 3 of 5 CALLLOG]`
  (lines 167 and 157 of `evidence/M-36.txt`).
- **C1 under MB-1** (BUG-057's part: the check after the folder is opened is gone): `failed 8.045 s`, "uploads of a
  backup that was cancelled while its folder was being opened", `expected: 0`, `but was : 1` (line 121 of
  `evidence/MB-1.txt`): the text of I3. The 29 other tests of the three classes passed.
- No run was repeated, and none failed to match.

Against the plan's "Expected each time" of I5: as stated, eight times. No row fired.

### The seven runs again (runs 44 to 50)

The injections of earlier items whose methods this story changes (the plan's section 6, "Run again"), each in one
call of `inj`, on the complete change. `R-51-5` executes `RefusedAppendTest` and `HungConnectionTest` (25 tests);
`R-86-13` executes `BackupsWaitTest` and `HungConnectionTest` (40 tests); the five others `HungConnectionTest`
alone (10 tests).

| Run | Totals | The tool | Failed |
|-----|--------|----------|--------|
| `R-51-5` | `files=2 tests=25 failures=7 errors=0 skipped=0` | `RESULT run=R-51-5 cases=25 expected-failures=7 matches` | A_SMS, A_THREE, A_MALFORMED, A_SEARCH; `HungConnectionTest`: `cancelledWhileItWaitsForTheServer_…`, `afterARefusedBackup_…`, `serverThatNeverEndsItsAnswer_…` |
| `R-49-3` | `files=1 tests=10 failures=1 errors=0 skipped=0` | `RESULT run=R-49-3 cases=10 expected-failures=1 matches` | `cancelledWhileItWaitsForTheServer_…` |
| `R-49-4` | `files=1 tests=10 failures=1 errors=0 skipped=0` | `RESULT run=R-49-4 cases=10 expected-failures=1 matches` | `cancelledInTheSecondAttemptAfterARefusedLogin_…` |
| `R-49-5` | `files=1 tests=10 failures=2 errors=0 skipped=0` | `RESULT run=R-49-5 cases=10 expected-failures=2 matches` | `cancelledInTheSecondAttemptAfterARefusedLogin_…`, `secondAttemptFailsWhileTheRunIsNotCancelled_…` |
| `R-86-13` | `files=2 tests=40 failures=4 errors=0 skipped=0` | `RESULT run=R-86-13 cases=40 expected-failures=4 matches` | `BackupsWaitTest`: `refusedLogin_theSecondAttemptIsInsideTheTurn`, `refusedLogin_theRunDoesNotWaitForItself_andGivesTheTurnBack`; `HungConnectionTest`: `cancelledInTheSecondAttemptAfterARefusedLogin_…`, `secondAttemptFailsWhileTheRunIsNotCancelled_…` |
| `R-49-14` | `files=1 tests=10 failures=1 errors=0 skipped=0` | `RESULT run=R-49-14 cases=10 expected-failures=1 matches` | `cancelledDuringAnUploadTheServerConfirmsInTime_…` |
| `R-49-16` | `files=1 tests=10 failures=1 errors=0 skipped=0` | `RESULT run=R-49-16 cases=10 expected-failures=1 matches` | `cancelledDuringAnUploadTheServerConfirmsInTime_…` |

Each of the seven evidence files (`evidence/R-51-5.txt`, `evidence/R-49-3.txt`, `evidence/R-49-4.txt`,
`evidence/R-49-5.txt`, `evidence/R-86-13.txt`, `evidence/R-49-14.txt`, `evidence/R-49-16.txt`) has: only `ok` from
the tool (110 blob lines `ok`, no line `BAD`), `APPLIED` with its id, `RESTORED`, `restore-exit=0`, `exit=1`,
`refusal=none`, the `RESULT` line with the numbers of the plan's section 6 (25 and 7; 10 and 1; 10 and 1; 10 and
2; 40 and 4; 10 and 1; 10 and 1), and `judge-exit=0`. The text `.robolectric-download-lock` is in none of them.

- **`R-51-5`** (the watermark and the record are written before the upload): the seven of the plan, each with a
  watermark and a record where none is expected, for instance A_SMS `but was : failure; watermark D+0; 1 recorded;
  on the server []` and `HungConnectionTest.afterARefusedBackup_noConnectionOfTheRunIsLeftOpen` "the refused
  backup", `but was : failure; watermark D+0; 1 recorded; on the server []`, the plan's piece (lines 121 and 165
  of `evidence/R-51-5.txt`). The 18 other tests passed.
- **`R-49-3`:** "end of the cancelled backup", `expected: cancelled`, `but was : retry` (line 121 of
  `evidence/R-49-3.txt`).
- **`R-49-4`:** "end of the backup that was cancelled in its second attempt", `expected: cancelled`,
  `but was : failure(auth_error_after_refresh)` (line 119 of `evidence/R-49-4.txt`).
- **`R-49-5`:** "what ended the upload of the second transport", `expected: close()`, `but was : the fixture's own
  limit`, after `10.417 s`; and "closes of the second transport", `but was : closed 0 time(s)` (lines 119 and 131
  of `evidence/R-49-5.txt`).
- **`R-86-13`** (the second pass takes the turn again; the bench waits for its limits): `BUILD FAILED in 1m 42s`;
  the classes' times are `42.345 s` (`BackupsWaitTest`) and `58.9 s` (`HungConnectionTest`). The two tests of
  `BackupsWaitTest` failed with "fixture: the run has not reached the gate" (`22.267 s`) and `but was : no result`
  (`10.123 s`); the two of `HungConnectionTest` with "fixture: the upload of the second transport was not reached"
  (`33.165 s`) and `but was : no result` (`10.152 s`) (`evidence/R-86-13.txt`). The 36 other tests passed. (Row
  D11 names such texts for a run that must pass; this run must fail in these four.)
- **`R-49-14`** (no grace; **the run that rests on a race with about half a second of room**, ruling 227 (2)):
  its one test failed, as required, after `0.162 s`: "what the backup left that was cancelled during its upload",
  `expected: watermark D+0; 1 recorded; on the server [0]`, `but was : watermark none; 0 recorded; on the server
  []` (line 123 of `evidence/R-49-14.txt`). It was run once and was not repeated.
- **`R-49-16`** (the closing thread closes although the work has ended): "closes after a work that ended inside
  the grace", `expected: 0 by the closing thread`, `but was : 1 by the closing thread`, after `2.171 s` (line 123
  of `evidence/R-49-16.txt`).
- No run was repeated, and none failed to match. After `R-49-16` the tree is at the state `final` (`RESTORED`,
  `restore-exit=0`, and only `ok` in the restore's check, `evidence/R-49-16.txt`; the same again in the first
  lines of `evidence/I6-gate.txt`).

Against the plan's "Expected each time" of I5: as stated, seven times. No row fired; row D4 did not fire at
`R-49-14`.

### I6 — End (run 51)

`u state final`, then the gate (`:app:assembleDebug :app:testDebugUnitTest --rerun
:app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport`). `evidence/I6-gate.txt`:

- `u state final`: 24 lines `ok`, no line `BAD`.
- `BUILD SUCCESSFUL in 2m 6s`, `exit=0`, `refusal=none`.
- **`files=118 tests=1164 failures=0 errors=0 skipped=2`**.
- **`RESULT run=FINAL cases=102 expected-failures=0 matches`**, `judge-exit=0`; 102 lines `ok  passed`.
- The helper `known` printed `failed tests: 0` (on the screen; the totals line says the same). The known timing
  fault of `AuthPreferencesTest` did not occur: `AuthPreferencesTest tests=46 failures=0 errors=0 skipped=1`.
- The gate's command names `:app:jacocoTestCoverageVerification`, which enforces the packages' floors, and both
  builds; it ended `BUILD SUCCESSFUL`.

Coverage, `evidence/I6-gate-missed.txt` and `evidence/I6-gate-coverage.txt`:

| Line | Value | The plan, column "end" |
|------|-------|------------------------|
| `PACKAGE com.zegoggles.smssync.activity` | `covered=436 of 1037` | 404 to 436 of 1037, by timing |
| `PACKAGE com.zegoggles.smssync.mail.transport` | `covered=368 of 410` | 368 of 410, 42 missed |
| `PACKAGE com.zegoggles.smssync.preferences` | `covered=508 of 601` | 508 (or 503) of 601 |
| `PACKAGE com.zegoggles.smssync.service` | **`covered=1603 of 1761`** | **1601 of 1761, 160 missed** |
| `PACKAGE com.zegoggles.smssync.service.exception` | `covered=20 of 24` | 20 of 24 |
| `FILE BackupWorker.kt` | `lines=262 missed=5` | 262 |
| `FILE WorkerRetry.kt` | `lines=5 missed=0` | 5 |
| `FILE BackupCursors.java` | `lines=45 missed=2` | 45 |
| `FILE K9MailTransport.java` | `lines=251 missed=42` | 251 |
| `FILE MessageRefusedException.java` | `lines=28 missed=0` | 28 |
| `FILE ScriptedImapServer.kt` | `lines=88 missed=0` | 88 |
| `FILE RefusedBackupException.java` | `lines=5 missed=0` | 5 |
| `FILE DataTypePreferences.java` | `lines=163 missed=9` | 163 |
| `FILE MainViewModel.kt` | `lines=148 missed=16` | 148 |
| `FILE StatusPreference.java` | `lines=307 missed=71` | 307 |

`evidence/I6-gate-coverage.txt` has package `mail` at `600/746`. **Both files are, line for line, those of I4**
(`evidence/I4-suite-missed.txt`, `evidence/I4-suite-coverage.txt`; compared with `git diff --no-index`, which
printed nothing).

**New missed lines** (`evidence/I6-gate-newmissed.txt`, baseline `I0`): **`RESULT newmissed none beyond the
expected`**, `newmissed-exit=0`; no line `NEW`.

**Other than the plan's table, and no stop.** Package `service` as at I2 and I4: the stated total, 1761, and 158
missed lines where the plan states 160 ("fewer is no stop", row D9). No other package differs from the plan's
figures: `mail.transport` misses 42, `preferences` 93, `service.exception` 4.

**The change record's code searches, on the end state** (`evidence/I6-cr.txt`; `git grep --untracked -F`, each
with its lines and their count):

| Search | In | Expected | Found |
|--------|----|----------|-------|
| `NegativeImapResponseException.RefusedAppend` | `app/src/main`, `k9mail-vendored/src` | `lines=2` | `lines=2` (`K9MailTransport.java:216`, `ImapFolder.java:1199`) |
| `catch (e: MessageRefusedException)` | `app/src/main` | `lines=1` | `lines=1` (`BackupWorker.kt:438`) |
| `new MessageRefusedException(` | `app/src/main` | `lines=1` | `lines=1` (`K9MailTransport.java:218`) |
| `REASON_MESSAGE_REFUSED` | `app/src/main` | `lines=3` | `lines=3` (`MainViewModel.kt:281`, `BackupWorker.kt:542`, `:742`) |
| `KEY_REFUSED_KINDS` | `app/src/main` | `lines=3` | `lines=3` (`MainViewModel.kt:284`, `BackupWorker.kt:543`, `:744`) |
| `KEY_REFUSED_TEXT` | `app/src/main` | `lines=3` | `lines=3` (`MainViewModel.kt:286`, `BackupWorker.kt:544`, `:746`) |
| `"backup_refused_"` | `app/src/main` | `lines=1` | `lines=1` (`DataTypePreferences.java:325`) |
| `status_refused_details` | `app/src/main/res` | `lines=2` | `lines=2` (`values/strings.xml:73`, `:74`) |
| `RefusedBackupException(` | `app/src/main` | `lines=2` | `lines=2` (`MainViewModel.kt:286`, `RefusedBackupException.java:23`) |
| `retryOrGiveUp(` | `app/src/main` | `lines=6` | `lines=6` (`BackupWorker.kt:168`, `:341`, `:532`; `RestoreWorker.kt:189`, `:264`; `WorkerRetry.kt:29`) |
| `attempt.endPass(` | `app/src/main` | `lines=1` | `lines=1` (`BackupWorker.kt:505`) |
| `attempt.begin` | `app/src/main` | `lines=2` | `lines=2` (`BackupWorker.kt:205`, `:631`) |
| `U-088` | `k9mail-vendored/NOTICE` | `lines=1` | `lines=1` (`NOTICE:27`) |
| `BUG-057` (BUG-057's part) | `app/src/main` | `lines=1` | `lines=1` (`BackupWorker.kt:431`) |
| `transport.openFolder(` (BUG-057's part) | `BackupWorker.kt` | `lines=2` | `lines=2` (`:435`, `:585`) |

- Between `--- other languages` and `other-languages-end`: nothing (no `values-*` folder has the new string).
- Between `--- not touched` and `not-touched-end`: nothing (`sdlc/artifacts/design`, `sdlc/artifacts/requirements`,
  `gradle`, `settings.gradle`, `build.gradle`, `app/build.gradle`, `AndroidManifest.xml`, `RestoreWorker.kt`,
  `BackupItemsFetcher.java`, `BackupQueryBuilder.java`, `BulkFetcher.java`, `BackupTurn.kt`,
  `WorkerCancellation.kt`, the `scheduler` folder and `State.java` have no change in the working tree).
- **The four pairs** (CR-025, Z-4): `3 2` `ImapFolder.java`, `43 1` `NegativeImapResponseException.java`, `19 3`
  `K9MailTransport.java`, `8 5` `MailTransport.java`. Git prints them in the order of their paths (`19 3`, `8 5`,
  `3 2`, `43 1`); each file has the pair the plan states for it.
- **Count A:** `10` `RefusalTextTest.kt`, `12` `RefusedKindsTest.kt`, `20` `RefusedBackupResultTest.kt`, `5`
  `RefusedBackupScreenTest.kt`, `1` `CancelBeforeUploadTest.kt`.
- Under `--- changed`: the 14 lines of the plan's section 8, "Files", for `app/src/main` and `k9mail-vendored`
  (12 ` M`, 2 `??`) and nothing else.

**The APK and the last state** (`evidence/I6-final.txt`):

- The debug APK that the gate assembled, copied to the work folder: **SHA-256
  `61527c9a1223d9c807a5b443693c94c811ac11a08678d18b9aed7277b9f4cd8c`** (line 1).
- `u state final`: 24 lines `ok`, no line `BAD`.
- `git status --porcelain --untracked-files=all` for the code folders: the 24 lines of the plan's section 8,
  "Files", and nothing else.
- `git diff --numstat` for the code folders, the pairs of the plan's section 4, "at the end": `18 2`
  MainViewModel.kt, `21 0` StatusPreference.java, `19 3` K9MailTransport.java, `8 5` MailTransport.java, `45 0`
  DataTypePreferences.java, `9 0` BackupCursors.java, `180 2` BackupWorker.kt, `7 2` WorkerRetry.kt, `2 0`
  strings.xml, `1 1` HungConnectionTest.kt, `21 12` RefusedAppendTest.kt, `22 2` ScriptedImapServer.kt, `1 1`
  LateVisibleSmsBackupTest.kt, `3 3` LateVisibleSmsRegressionTest.kt, `7 0` NOTICE, `3 2` ImapFolder.java, `43 1`
  NegativeImapResponseException.java: the pairs of I4.
- **`1164`** test annotations in the working tree (`git grep --untracked`), where `START` has `1116`
  (`evidence/I0-start.txt`): 48 more, the 47 tests of the story and C1; none removed (AC-11).

**Seen, and named in no "Expected" paragraph** (`evidence/I6-final.txt`, between the status lines and the numstat
pairs): the warning of Git that I1, I2 and I4 have ("LF will be replaced by CRLF the next time Git touches it"),
for the six files of I4: `WorkerRetry.kt`, `HungConnectionTest.kt`, `RefusedAppendTest.kt`,
`ScriptedImapServer.kt`, `LateVisibleSmsBackupTest.kt`, `LateVisibleSmsRegressionTest.kt`. It is written by the
step's `git diff --numstat`; it is no line of the tool and no `BAD`. Each file's pair is the planned one and each
blob is `ok`. No value of the "Expected" paragraph differs; reported as seen, as at I1, I2 and I4. Nothing was
changed for it. `evidence/I6-cr.txt` has no such line.

Against the plan's "Expected" of I6: every value as stated. No row fired: no repeat by row D16 or D5 (ruling 225
(1) gave none: no test failed), row D9 not (the totals and every `lines=` as stated, no missed count above the
stated one, no new missed line, the floors' task in a successful build), row D11 not (none of its texts is in
`evidence/I6-gate.txt`; the longest of the five new classes is `RefusedBackupResultTest` with `5.732 s`), row D15
not (every numstat pair, every count of `evidence/I6-cr.txt` and `cases=102` as stated).

## The Gradle Runs

| Run | Step | Name | Gradle | Totals or verdict | Evidence |
|-----|------|------|--------|-------------------|----------|
| 1 | I0 | `I0` | `BUILD SUCCESSFUL in 1m 19s`, `exit=0` | `files=113 tests=1116 failures=0 errors=0 skipped=2` | `evidence/I0-gate.txt` |
| 2 | I1 | `I1-red` | `BUILD FAILED in 1m 30s`, `exit=1` | `RESULT run=RED cases=72 expected-failures=39 matches` | `evidence/I1-red.txt` |
| 3 | I2 | `I2-suite` | `BUILD SUCCESSFUL in 1m 56s`, `exit=0` | `files=117 tests=1163 failures=0 errors=0 skipped=2`; `RESULT run=FIXED cases=72 expected-failures=0 matches`; `RESULT newmissed none beyond the expected` | `evidence/I2-suite.txt`, `evidence/I2-suite-newmissed.txt` |
| 4 | I3 | `I3-b57red` | `BUILD FAILED in 37s`, `exit=1` | `RESULT run=B57-RED cases=30 expected-failures=3 matches` | `evidence/I3-b57red.txt` |
| 5 | I4 | `I4-suite` | `BUILD SUCCESSFUL in 1m 36s`, `exit=0` | `files=118 tests=1164 failures=0 errors=0 skipped=2`; `RESULT run=FINAL cases=102 expected-failures=0 matches`; `RESULT newmissed none beyond the expected`; `pristine-exit=0` | `evidence/I4-suite.txt`, `evidence/I4-suite-newmissed.txt`, `evidence/pristine.txt` |
| 6 | I5 | `M-1` | `BUILD FAILED in 1m 13s`, `exit=1`; `APPLIED M-1`, `RESTORED`, `restore-exit=0` | `RESULT run=M-1 cases=62 expected-failures=20 matches`; `judge-exit=0` | `evidence/M-1.txt` |
| 7 | I5 | `M-2` | `BUILD FAILED in 45s`, `exit=1`; `APPLIED M-2`, `RESTORED`, `restore-exit=0` | `RESULT run=M-2 cases=62 expected-failures=7 matches`; `judge-exit=0` | `evidence/M-2.txt` |
| 8 | I5 | `M-3` | `BUILD FAILED in 45s`, `exit=1`; `APPLIED M-3`, `RESTORED`, `restore-exit=0` | `RESULT run=M-3 cases=62 expected-failures=16 matches`; `judge-exit=0` | `evidence/M-3.txt` |
| 9 | I5 | `M-4` | `BUILD FAILED in 47s`, `exit=1`; `APPLIED M-4`, `RESTORED`, `restore-exit=0` | `RESULT run=M-4 cases=62 expected-failures=8 matches`; `judge-exit=0` | `evidence/M-4.txt` |
| 10 | I5 | `M-5` | `BUILD FAILED in 48s`, `exit=1`; `APPLIED M-5`, `RESTORED`, `restore-exit=0` | `RESULT run=M-5 cases=62 expected-failures=4 matches`; `judge-exit=0` | `evidence/M-5.txt` |
| 11 | I5 | `M-6` | `BUILD FAILED in 49s`, `exit=1`; `APPLIED M-6`, `RESTORED`, `restore-exit=0` | `RESULT run=M-6 cases=62 expected-failures=5 matches`; `judge-exit=0` | `evidence/M-6.txt` |
| 12 | I5 | `M-7` | `BUILD FAILED in 47s`, `exit=1`; `APPLIED M-7`, `RESTORED`, `restore-exit=0` | `RESULT run=M-7 cases=62 expected-failures=1 matches`; `judge-exit=0` | `evidence/M-7.txt` |
| 13 | I5 | `M-8` | `BUILD FAILED in 45s`, `exit=1`; `APPLIED M-8`, `RESTORED`, `restore-exit=0` | `RESULT run=M-8 cases=62 expected-failures=1 matches`; `judge-exit=0` | `evidence/M-8.txt` |
| 14 | I5 | `M-9` | `BUILD FAILED in 44s`, `exit=1`; `APPLIED M-9`, `RESTORED`, `restore-exit=0` | `RESULT run=M-9 cases=62 expected-failures=12 matches`; `judge-exit=0` | `evidence/M-9.txt` |
| 15 | I5 | `M-10` | `BUILD FAILED in 46s`, `exit=1`; `APPLIED M-10`, `RESTORED`, `restore-exit=0` | `RESULT run=M-10 cases=62 expected-failures=4 matches`; `judge-exit=0` | `evidence/M-10.txt` |
| 16 | I5 | `M-11` | `BUILD FAILED in 42s`, `exit=1`; `APPLIED M-11`, `RESTORED`, `restore-exit=0` | `RESULT run=M-11 cases=62 expected-failures=1 matches`; `judge-exit=0` | `evidence/M-11.txt` |
| 17 | I5 | `M-12` | `BUILD FAILED in 43s`, `exit=1`; `APPLIED M-12`, `RESTORED`, `restore-exit=0` | `RESULT run=M-12 cases=62 expected-failures=3 matches`; `judge-exit=0` | `evidence/M-12.txt` |
| 18 | I5 | `M-13` | `BUILD FAILED in 42s`, `exit=1`; `APPLIED M-13`, `RESTORED`, `restore-exit=0` | `RESULT run=M-13 cases=62 expected-failures=4 matches`; `judge-exit=0` | `evidence/M-13.txt` |
| 19 | I5 | `M-14` | `BUILD FAILED in 39s`, `exit=1`; `APPLIED M-14`, `RESTORED`, `restore-exit=0` | **`RESULT run=M-14 cases=62 expected-failures=1 DOES NOT MATCH`; `judge-exit=1`** | `evidence/M-14.txt` |
| 20 | I5 | `M-14-a2` | `BUILD FAILED in 27s`, `exit=1`; `APPLIED M-14`, `RESTORED`, `restore-exit=0` | `RESULT run=M-14 cases=62 expected-failures=1 may-fail=23 of-them-failed=1 matches`; `judge-exit=0` | `evidence/M-14-a2.txt` |
| 21 | I5 | `M-15` | `BUILD FAILED in 1m 17s`, `exit=1`; `APPLIED M-15`, `RESTORED`, `restore-exit=0` | `RESULT run=M-15 cases=62 expected-failures=10 matches`; `judge-exit=0` | `evidence/M-15.txt` |
| 22 | I5 | `M-16` | `BUILD FAILED in 46s`, `exit=1`; `APPLIED M-16`, `RESTORED`, `restore-exit=0` | `RESULT run=M-16 cases=62 expected-failures=12 matches`; `judge-exit=0` | `evidence/M-16.txt` |
| 23 | I5 | `M-17` | `BUILD FAILED in 46s`, `exit=1`; `APPLIED M-17`, `RESTORED`, `restore-exit=0` | `RESULT run=M-17 cases=62 expected-failures=5 matches`; `judge-exit=0` | `evidence/M-17.txt` |
| 24 | I5 | `M-18` | `BUILD FAILED in 46s`, `exit=1`; `APPLIED M-18`, `RESTORED`, `restore-exit=0` | `RESULT run=M-18 cases=62 expected-failures=7 matches`; `judge-exit=0` | `evidence/M-18.txt` |
| 25 | I5 | `M-19` | `BUILD FAILED in 47s`, `exit=1`; `APPLIED M-19`, `RESTORED`, `restore-exit=0` | `RESULT run=M-19 cases=62 expected-failures=7 matches`; `judge-exit=0` | `evidence/M-19.txt` |
| 26 | I5 | `M-20` | `BUILD FAILED in 45s`, `exit=1`; `APPLIED M-20`, `RESTORED`, `restore-exit=0` | `RESULT run=M-20 cases=62 expected-failures=4 matches`; `judge-exit=0` | `evidence/M-20.txt` |
| 27 | I5 | `M-21` | `BUILD FAILED in 46s`, `exit=1`; `APPLIED M-21`, `RESTORED`, `restore-exit=0` | `RESULT run=M-21 cases=62 expected-failures=3 matches`; `judge-exit=0` | `evidence/M-21.txt` |
| 28 | I5 | `M-22` | `BUILD FAILED in 47s`, `exit=1`; `APPLIED M-22`, `RESTORED`, `restore-exit=0` | `RESULT run=M-22 cases=62 expected-failures=2 matches`; `judge-exit=0` | `evidence/M-22.txt` |
| 29 | I5 | `M-23` | `BUILD FAILED in 48s`, `exit=1`; `APPLIED M-23`, `RESTORED`, `restore-exit=0` | `RESULT run=M-23 cases=62 expected-failures=1 matches`; `judge-exit=0` | `evidence/M-23.txt` |
| 30 | I5 | `M-24` | `BUILD FAILED in 50s`, `exit=1`; `APPLIED M-24`, `RESTORED`, `restore-exit=0` | `RESULT run=M-24 cases=62 expected-failures=1 matches`; `judge-exit=0` | `evidence/M-24.txt` |
| 31 | I5 | `M-25` | `BUILD FAILED in 51s`, `exit=1`; `APPLIED M-25`, `RESTORED`, `restore-exit=0` | `RESULT run=M-25 cases=62 expected-failures=1 matches`; `judge-exit=0` | `evidence/M-25.txt` |
| 32 | I5 | `M-26` | `BUILD FAILED in 49s`, `exit=1`; `APPLIED M-26`, `RESTORED`, `restore-exit=0` | `RESULT run=M-26 cases=62 expected-failures=2 matches`; `judge-exit=0` | `evidence/M-26.txt` |
| 33 | I5 | `M-27` | `BUILD FAILED in 48s`, `exit=1`; `APPLIED M-27`, `RESTORED`, `restore-exit=0` | `RESULT run=M-27 cases=62 expected-failures=3 matches`; `judge-exit=0` | `evidence/M-27.txt` |
| 34 | I5 | `M-28` | `BUILD FAILED in 49s`, `exit=1`; `APPLIED M-28`, `RESTORED`, `restore-exit=0` | `RESULT run=M-28 cases=62 expected-failures=1 matches`; `judge-exit=0` | `evidence/M-28.txt` |
| 35 | I5 | `M-29` | `BUILD FAILED in 50s`, `exit=1`; `APPLIED M-29`, `RESTORED`, `restore-exit=0` | `RESULT run=M-29 cases=62 expected-failures=1 matches`; `judge-exit=0` | `evidence/M-29.txt` |
| 36 | I5 | `M-30` | `BUILD FAILED in 46s`, `exit=1`; `APPLIED M-30`, `RESTORED`, `restore-exit=0` | `RESULT run=M-30 cases=62 expected-failures=1 matches`; `judge-exit=0` | `evidence/M-30.txt` |
| 37 | I5 | `M-31` | `BUILD FAILED in 44s`, `exit=1`; `APPLIED M-31`, `RESTORED`, `restore-exit=0` | `RESULT run=M-31 cases=71 expected-failures=2 matches`; `judge-exit=0` | `evidence/M-31.txt` |
| 38 | I5 | `M-32` | `BUILD FAILED in 41s`, `exit=1`; `APPLIED M-32`, `RESTORED`, `restore-exit=0` | `RESULT run=M-32 cases=62 expected-failures=2 matches`; `judge-exit=0` | `evidence/M-32.txt` |
| 39 | I5 | `M-33` | `BUILD FAILED in 47s`, `exit=1`; `APPLIED M-33`, `RESTORED`, `restore-exit=0` | `RESULT run=M-33 cases=62 expected-failures=21 matches`; `judge-exit=0` | `evidence/M-33.txt` |
| 40 | I5 | `M-34` | `BUILD FAILED in 50s`, `exit=1`; `APPLIED M-34`, `RESTORED`, `restore-exit=0` | `RESULT run=M-34 cases=62 expected-failures=1 matches`; `judge-exit=0` | `evidence/M-34.txt` |
| 41 | I5 | `M-35` | `BUILD FAILED in 47s`, `exit=1`; `APPLIED M-35`, `RESTORED`, `restore-exit=0` | `RESULT run=M-35 cases=62 expected-failures=1 matches`; `judge-exit=0` | `evidence/M-35.txt` |
| 42 | I5 | `M-36` | `BUILD FAILED in 43s`, `exit=1`; `APPLIED M-36`, `RESTORED`, `restore-exit=0` | `RESULT run=M-36 cases=62 expected-failures=2 matches`; `judge-exit=0` | `evidence/M-36.txt` |
| 43 | I5 (B57) | `MB-1` | `BUILD FAILED in 47s`, `exit=1`; `APPLIED MB-1`, `RESTORED`, `restore-exit=0` | `RESULT run=MB-1 cases=30 expected-failures=1 matches`; `judge-exit=0` | `evidence/MB-1.txt` |
| 44 | run again | `R-51-5` | `BUILD FAILED in 55s`, `exit=1`; `APPLIED R-51-5`, `RESTORED`, `restore-exit=0` | `RESULT run=R-51-5 cases=25 expected-failures=7 matches`; `judge-exit=0` | `evidence/R-51-5.txt` |
| 45 | run again | `R-49-3` | `BUILD FAILED in 53s`, `exit=1`; `APPLIED R-49-3`, `RESTORED`, `restore-exit=0` | `RESULT run=R-49-3 cases=10 expected-failures=1 matches`; `judge-exit=0` | `evidence/R-49-3.txt` |
| 46 | run again | `R-49-4` | `BUILD FAILED in 54s`, `exit=1`; `APPLIED R-49-4`, `RESTORED`, `restore-exit=0` | `RESULT run=R-49-4 cases=10 expected-failures=1 matches`; `judge-exit=0` | `evidence/R-49-4.txt` |
| 47 | run again | `R-49-5` | `BUILD FAILED in 1m 10s`, `exit=1`; `APPLIED R-49-5`, `RESTORED`, `restore-exit=0` | `RESULT run=R-49-5 cases=10 expected-failures=2 matches`; `judge-exit=0` | `evidence/R-49-5.txt` |
| 48 | run again | `R-86-13` | `BUILD FAILED in 1m 42s`, `exit=1`; `APPLIED R-86-13`, `RESTORED`, `restore-exit=0` | `RESULT run=R-86-13 cases=40 expected-failures=4 matches`; `judge-exit=0` | `evidence/R-86-13.txt` |
| 49 | run again (B57) | `R-49-14` | `BUILD FAILED in 43s`, `exit=1`; `APPLIED R-49-14`, `RESTORED`, `restore-exit=0` | `RESULT run=R-49-14 cases=10 expected-failures=1 matches`; `judge-exit=0` | `evidence/R-49-14.txt` |
| 50 | run again (B57) | `R-49-16` | `BUILD FAILED in 45s`, `exit=1`; `APPLIED R-49-16`, `RESTORED`, `restore-exit=0` | `RESULT run=R-49-16 cases=10 expected-failures=1 matches`; `judge-exit=0` | `evidence/R-49-16.txt` |
| 51 | I6 | `I6-gate` | `BUILD SUCCESSFUL in 2m 6s`, `exit=0` | `files=118 tests=1164 failures=0 errors=0 skipped=2`; `RESULT run=FINAL cases=102 expected-failures=0 matches`; `judge-exit=0`; `RESULT newmissed none beyond the expected` | `evidence/I6-gate.txt`, `evidence/I6-gate-newmissed.txt`, `evidence/I6-cr.txt`, `evidence/I6-final.txt` |

Session 2's first part stopped after run 19 (row D4). Its second part, after Amendment A2, ran the runs 20 to 35.
Session 3 ran the runs 36 to 51. All 51 runs of the plan have run, each once; M-14 has two (19 and 20). `refusal=none`
in every one of them.

## Rows of the Decision Table That Fired

**In the whole build: row D4, once (run 19). No repeat was ever run.**

**Session 3 (runs 36 to 51): none.** The check `S3-check` was as expected (row D1 not). Each of the fifteen
injection and run-again runs matched (row D4 not; also not at `R-49-14`, whose one test failed as required). The
end gate passed with no failed test (rows D2, D16 and D5 not; ruling 225 (1) gave no repeat). No `BAD` line and no
failed command of the tool (row D6 not), `refusal=none` sixteen times (row D7 not), every log with one line
`exit=` and no interrupted call, no run near the limit of 600000 ms (row D8 not), the coverage as stated or with
fewer missed lines, no new missed line, the floors' task in a successful build (row D9 not), `sanitize.py`
refused no file (row D10 not), no text of row D11 in the gate's evidence, no socket error at a first command (row
D14 not), every numstat pair, every count of the code searches and every `cases=` as stated (row D15 not). No
answer of the product owner came during the session (row D17 not).

**Session 2, first part: row D4, once, at M-14 (run 19).** "An injection or a run-again does not match": it was
restored already (`RESTORED`, `restore-exit=0`; `u state final` afterwards: 24 lines `ok`, exit 0), the part
stopped and reported; no repeat. The case and its text are in "I5, Session 2, First Part". No other row fired in
that part: its check was as expected (row D1 not), no `refusal=YES` (row D7 not), no interrupted call (row D8 not),
no failure of row D5's kind.

**Session 2, second part (runs 20 to 35): none.** The check `S2b-check` was as expected (row D1 not). Each of the
sixteen runs matched (row D4 not); a test of M-14's may-fail set that fails is no difference and no row (rows D4
and D12 as Amendment A2 has them). No failure of row D5's kind, so ruling 225 (1) gave no repeat. No `BAD` line and
no failed command of the tool (row D6 not), `refusal=none` sixteen times (row D7 not), every log with one line
`exit=` and no interrupted call (row D8 not), no socket error at a first command (row D14 not), no `cases=` other
than 62 (row D15 not). Rows D9, D11 and D16 belong to runs that must pass; this part has none.

**None in session 1.** No repeat was run in either session: no file with `-r2` exists. M-14 has two runs, `M-14`
(run 19) and `M-14-a2` (run 20); the second is Amendment A2's run, not a repeat.

**Seen, reported, and judged to be no row** (each is named at its step above):

1. **Git's warning about line ends** in the blobs parts of `evidence/I1-red.txt` (one file), `evidence/I2-suite.txt`
   (four files) and `evidence/I4-suite.txt` (six files), written by the step's `git diff --numstat`. No "Expected"
   paragraph names it. No value of an "Expected" paragraph differs: the tool's lines are all `ok`, and every numstat
   pair is the planned one. Nothing was changed for it.
2. **Package `service` misses 158 lines where the plan states 160** (I2: 1601 of 1759; I4: 1603 of 1761). The totals
   are the stated ones; row D9 says "fewer is no stop".
3. **S3 under M-12** reported its own asserting line (see I5). The plan says that this one text is not predicted, and
   the tool takes any failure of S3 in that run.
4. **Session 2, second part: of M-14's may-fail set, X4 failed in run 20 where X5 had failed in run 19**, each with
   `but was : MailException: <none>` where the refusal's type is expected (`evidence/M-14.txt`,
   `evidence/M-14-a2.txt`). The plan says that no test of the 23 is a finding, whichever of them fail, and row D12
   excepts them between the two runs of M-14. X4 is a test with one refused upload, so its failure needed no second
   upload on the same folder. Why it failed was not looked into: the raw result files of run 20 were not read.
5. **Session 3: package `service` misses 158 lines at I6 too** (1603 of 1761, `evidence/I6-gate-missed.txt`),
   where the plan states 160. The total is the stated one; row D9 says "fewer is no stop". The file is, line for
   line, that of I4.
6. **Session 3: Git's warning about line ends in `evidence/I6-final.txt`**, for the six files of I4, written by
   the step's `git diff --numstat`. No "Expected" paragraph names it; no value of the paragraph differs (the hash,
   only `ok` from the tool, the planned pairs, `1164`). As items 1; nothing was changed for it.
7. **Session 3: the four pairs of `evidence/I6-cr.txt` stand in the order of their paths** (`19 3`, `8 5`, `3 2`,
   `43 1`), where the plan's sentence names them as `3 2`, `43 1`, `19 3` and `8 5`. Each file has the pair that
   the plan's section 4 and CR-025's Z-4 state for it; the order is Git's.

## Files Modified

All by the tool `evidence/tools/u088.py` (`tests` and `stub` at I1, `fix` at I2, `b57tests` at I3, `b57fix` at I4),
never by hand. The blobs are those of `evidence/pristine.txt` (the tool's check of the complete change, all `ok`)
and, for the test files, of the restore part of `evidence/M-12.txt`; the pairs are those of `git diff --numstat` in
`evidence/I4-suite.txt`. Every blob is the one the plan's tool states for the state `final`.

| File | Edits | Blob | numstat |
|------|-------|------|---------|
| `app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt` | U-21 to U-24: `failureOf` | `053c8d6558a5e94a05907182e13c581749e710b8` | `18 2` |
| `app/src/main/java/com/zegoggles/smssync/activity/StatusPreference.java` | U-25 to U-28: the branch and `refusedDetails` | `c1bc8491b2940106de7fbdb937f6c1ca9b96236e` | `21 0` |
| `app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java` | N-11, U-3 to U-6: the user name; the one catch in `appendMessages`; comments | `46e84e0ca5d744513ebd98428620d3032881b746` | `19 3` |
| `app/src/main/java/com/zegoggles/smssync/mail/transport/MailTransport.java` | U-7, U-8: the port's javadoc of `appendMessages` | `b1a585d00dd0a401a4a9129ae267fd00f02c6fce` | `8 5` |
| `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java` | N-10, U-9: the marks; `clearLastSyncData()` forgets them | `db5f8ed66aee8e486521a228c34d13d9b94930ad` | `45 0` |
| `app/src/main/java/com/zegoggles/smssync/service/BackupCursors.java` | N-8, N-9: the accessor `queried()` (ruling 222 (2)) | `02de8df82f8330997335044c11904bcef855c122` | `9 0` |
| `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` | N-1 to N-4, U-10 to U-20, B-1: `attempt`, the constants, `BackupAttempt`; the loop's catch, `holdBack`, `passEnded`, `endRefused`, `refusalData`; BUG-057's two lines | `7837821def851295e4c10972c40d89da44d0256f` | `180 2` |
| `app/src/main/java/com/zegoggles/smssync/service/WorkerRetry.kt` | N-5 to N-7: `retryOrGiveUp` with `giveUpData` | `6984435a46648163a3248a05f24f31f479fe6246` | `7 2` |
| `app/src/main/res/values/strings.xml` | N-12: the two English strings | `958f55f33199976a8fd80dec4aee18af0599c516` | `2 0` |
| `app/src/test/java/com/zegoggles/smssync/mail/transport/HungConnectionTest.kt` | H-1 (ruling 222 (1)) | `1acca0123fea1e40dd921411aef2bfde223e68a2` | `1 1` |
| `app/src/test/java/com/zegoggles/smssync/mail/transport/RefusedAppendTest.kt` | R-1 to R-9 (AC-8, AC-10) | `d7fbbd280a187bf48c1c9051afb6f5599ed2b718` | `21 12` |
| `app/src/test/java/com/zegoggles/smssync/mail/transport/ScriptedImapServer.kt` | S-1 to S-8: a reply for `SELECT`; the kinds of the received and stored messages | `2750a36bdb34bb22dc52a081a981ba7c9964ae36` | `22 2` |
| `app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsBackupTest.kt` | BT-1 (BUG-057's part) | `8378697098ff31174755207de3f2af56561bbab7` | `1 1` |
| `app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsRegressionTest.kt` | BT-2 to BT-4 (BUG-057's part) | `67949dbbf04ce324c952ae5bf99aac7a15d6e209` | `3 3` |
| `k9mail-vendored/NOTICE` | U-2: the entry U-088 (IC-2) | `d6d7b9d5d3e8934299106092f2da0054164f13c8` | `7 0` |
| `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java` | U-1: the one throw of `RefusedAppend` | `9f691db61ab521eb0e234b2557b4893131efbb2e` | `3 2` |
| `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/NegativeImapResponseException.java` | F-3: public, with the nested type `RefusedAppend` and the reply's free text | `bbc6ee7db6d280427aef24cdba2cdf3ffc7e77e3` | `43 1` |

## Files Created

| File | What | Blob |
|------|------|------|
| `app/src/main/java/com/zegoggles/smssync/mail/transport/MessageRefusedException.java` | F-1: the port's type for a refused message, and the one filter | `cdf287442bea1daeabc1a13c9cf774195fd2d8d9` |
| `app/src/main/java/com/zegoggles/smssync/service/exception/RefusedBackupException.java` | F-2: the screen's exception for a refused backup | `8935e5206297ea3f08dff67832a305c3243bb168` |
| `app/src/test/java/com/zegoggles/smssync/activity/RefusedBackupScreenTest.kt` | F-7: S1 to S5 | `47d8932cc3bf07cab1a0093236837d3f978bba4b` |
| `app/src/test/java/com/zegoggles/smssync/mail/transport/RefusalTextTest.kt` | F-4: X1 to X10 | `2b79ad35046f292815c179e4a2c21bbe30a63c9b` |
| `app/src/test/java/com/zegoggles/smssync/mail/transport/RefusedKindsTest.kt` | F-5: K1 to K8e | `c52ddfa73d610223ffd213d8df791c5c7c07126f` |
| `app/src/test/java/com/zegoggles/smssync/service/CancelBeforeUploadTest.kt` | F-8: C1 (BUG-057's part) | `7df474f157b992d24d6fa40351bce18d58c0be67` |
| `app/src/test/java/com/zegoggles/smssync/service/RefusedBackupResultTest.kt` | F-6: W1 to W20, `RefusingTestTransport`, `RefusedTestAttempt` | `2ee9f6b058c6f532036416cfd9695eb4341bb766` |

Also created: `sdlc/artifacts/build/sprints/sprint-025/U-088/evidence/tools/u088.py` (the plan's T-1, written from
the plan's text at I0, blob `36f0258c0b27e45da08403633f5e752358f13ea2` in `evidence/I0-start.txt`; **written again
from the text of the plan with Amendment A2 in session 2's second part, in place of that file,** blob
`4b7d489be9cc7253c5c8af7facc7c0f2c3388517` in `evidence/S2b-check.txt`), this log, and the evidence files that the
steps name. Session 1: `I0-{start,gate,coverage,missed}.txt`, `I1-red.txt`, `I2-suite.txt`,
`I2-suite-{coverage,missed,newmissed}.txt`, `I3-b57red.txt`, `I4-suite.txt`,
`I4-suite-{coverage,missed,newmissed}.txt`, `pristine.txt`, `M-1.txt` to `M-12.txt`. Session 2, first part:
`S2-check.txt`, `M-13.txt`, `M-14.txt`. Session 2, second part: `S2b-check.txt`, `M-14-a2.txt`, `M-15.txt` to
`M-29.txt`. Session 3: `S3-check.txt`, `M-30.txt` to `M-36.txt`, `MB-1.txt`, `R-51-5.txt`, `R-49-3.txt`,
`R-49-4.txt`, `R-49-5.txt`, `R-86-13.txt`, `R-49-14.txt`, `R-49-16.txt`, `I6-gate.txt`,
`I6-gate-{coverage,missed,newmissed}.txt`, `I6-cr.txt`, `I6-final.txt`. No other evidence file was written: the
evidence folder holds these 69 files and the folder `tools`. Outside the repository, in the work folder: the raw
logs, the pristine copies and the saved debug APK.

## The New Preference Keys (AC-11)

Three, by name: **`backup_refused_SMS`**, **`backup_refused_MMS`**, **`backup_refused_CALLLOG`**
(`DataTypePreferences.java`: the prefix `"backup_refused_"` and the `DataType`'s name). A boolean `true`, or absent.
No other preference key is added.

## Test Results

**Counts.** `1116` test annotations at `START` (`evidence/I0-start.txt`) and `tests=1116` in the gate
(`evidence/I0-gate.txt`); `tests=1163` after the story's fix (`evidence/I2-suite.txt`); **`tests=1164
failures=0 errors=0 skipped=2`** on the complete change (`evidence/I4-suite.txt`) **and again in the end gate
(`evidence/I6-gate.txt`)**; `1164` test annotations in the working tree at the end (`evidence/I6-final.txt`): 48
more than at `START`, the 47 added tests of the story and C1, none removed. The two skipped tests are one of
`AppTest` and one of `AuthPreferencesTest` (`evidence/I6-gate.txt`). The five new classes in
`evidence/I4-suite.txt` and, with the same counts, in `evidence/I6-gate.txt`: `RefusalTextTest` `tests=10 failures=0 errors=0 skipped=0`, `RefusedKindsTest` `tests=12 failures=0 errors=0 skipped=0`, `RefusedBackupResultTest` `tests=20 failures=0 errors=0 skipped=0`, `RefusedBackupScreenTest` `tests=5 failures=0 errors=0 skipped=0`, `CancelBeforeUploadTest` `tests=1 failures=0 errors=0 skipped=0`.

**Added: 47 tests for the story, and C1 for BUG-057's part.** 31 failed first (label "red") and 16 are guards, as
the plan labels them; each behaved at I1 as its label says (`RESULT run=RED … matches`). The columns give the result
and the test's time in `evidence/I1-red.txt`, `evidence/I2-suite.txt` and `evidence/I4-suite.txt`, and the
injections of session 1 under which the test failed (`evidence/M-1.txt` to `evidence/M-12.txt`). **What session 2 adds to the
last column of this table and of the next stands in a table of its own, "Failed under, of M-13 to M-29", below
them, and what session 3 adds (M-30 to M-36, MB-1, the seven runs again, and each test's result in the end gate
I6) in a third table, "At I6, and failed under, of session 3's runs".**

| | Test | Label | I1 (`stub`) | I2 (`fixed`) | I4 (`final`) | Failed under, of M-1 to M-12 |
|---|------|-------|-------------|--------------|--------------|------------------------------|
| X1 | `RefusalTextTest.refusedAppend_isAMessageRefusedException_withTheServersWords` | red | failed 0.16 s | passed 0.042 s | passed 0.051 s | none of M-1 to M-12 |
| X2 | `RefusalTextTest.replyWithoutWords_hasNoText` | red | failed 0.079 s | passed 0.036 s | passed 0.048 s | M-10 |
| X3 | `RefusalTextTest.controlCharactersAndLineBreaks_becomeOneSpace` | red | failed 0.082 s | passed 0.042 s | passed 0.072 s | M-10 |
| X4 | `RefusalTextTest.longText_isCutTo200_andEndsInAnEllipsis` | red | failed 0.12 s | passed 0.04 s | passed 0.05 s | M-10 |
| X5 | `RefusalTextTest.userName_isReplacedInAnyCase_beforeTheTextIsCut` | red | failed 0.084 s | passed 0.035 s | passed 0.085 s | M-10, M-11 |
| X6 | `RefusalTextTest.otherStatusWord_isARefusalWithoutText` | red | failed 0.102 s | passed 0.038 s | passed 0.059 s | none of M-1 to M-12 |
| X7 | `RefusalTextTest.formatCharactersAndMarkup_arePassedOnAsTheyAre` | red | failed 5.272 s | passed 0.043 s | passed 0.061 s | none of M-1 to M-12 |
| X8 | `RefusalTextTest.searchRefusedAfterTheOk_isNotARefusal_norIsARefusedSelect` | guard | passed 0.102 s | passed 0.047 s | passed 0.043 s | M-5 |
| X9 | `RefusalTextTest.emptyOrMissingUserName_replacesNothing` | guard | passed 0.077 s | passed 0.03 s | passed 0.042 s | none of M-1 to M-12 |
| X10 | `RefusalTextTest.noCharacterIsCutInHalf` | guard | passed 0.089 s | passed 0.036 s | passed 0.048 s | none of M-1 to M-12 |
| K1 | `RefusedKindsTest.secondSmsRefused_theOtherKindsAreBackedUp_manual` | red | failed 0.092 s | passed 0.242 s | passed 0.192 s | M-1, M-2, M-3, M-6 |
| K2 | `RefusedKindsTest.secondSmsRefused_theOtherKindsAreBackedUp_regular` | red | failed 0.096 s | passed 0.227 s | passed 0.266 s | M-1, M-2, M-3, M-6 |
| K3 | `RefusedKindsTest.firstMmsRefused_theCallIsBackedUp_andTheSecondMmsIsNotOffered` | red | failed 0.084 s | passed 0.193 s | passed 0.232 s | M-1, M-2, M-3 |
| K4 | `RefusedKindsTest.firstCallRefused_theSmsIsStored_andTheSecondCallIsNotOffered` | guard | passed 0.424 s | passed 0.672 s | passed 0.72 s | M-2 |
| K5 | `RefusedKindsTest.everyKindRefused_threeAppends_nothingStored` | red | failed 0.087 s | passed 0.27 s | passed 0.282 s | M-1, M-3 |
| K6 | `RefusedKindsTest.refusalWithoutTheGoAhead_doesTheSame` | red | failed 0.111 s | passed 0.314 s | passed 0.301 s | M-1, M-2, M-3, M-6 |
| K7 | `RefusedKindsTest.nextBackup_takesTheHeldBackSms_andNothingTwice` | red | failed 0.168 s | passed 0.3 s | passed 0.271 s | M-1, M-2, M-6, M-9 |
| K8a | `RefusedKindsTest.connectionEndsDuringTheFirstSms_isARetry_andNoOtherKindIsOffered` | guard | passed 0.097 s | passed 0.216 s | passed 0.347 s | M-4 |
| K8b | `RefusedKindsTest.searchRefusedAfterTheOk_isARetry_andNoOtherKindIsOffered` | guard | passed 0.081 s | passed 0.145 s | passed 0.177 s | M-4, M-5 |
| K8c | `RefusedKindsTest.replyThatCannotBeRead_failsAtOnce_andNoOtherKindIsOffered` | guard | passed 0.093 s | passed 0.117 s | passed 0.119 s | none of M-1 to M-12 |
| K8d | `RefusedKindsTest.folderThatCannotBeOpened_isARetry_andNothingIsOffered` | guard | passed 0.084 s | passed 0.141 s | passed 0.146 s | M-4, M-5 |
| K8e | `RefusedKindsTest.smsRefused_thenTheConnectionEndsDuringTheFirstMms_isARetry_andNoCallIsOffered` | red | failed 0.084 s | passed 0.175 s | passed 0.193 s | M-1, M-4 |
| W1 | `RefusedBackupResultTest.manualRefusal_failsAtOnce_whateverTheAttempt_newOrKnown` | red | failed 0.099 s | passed 0.258 s | passed 0.286 s | M-1, M-3, M-9 |
| W2 | `RefusedBackupResultTest.quietNewRefusal_retriesAtAttempts0To3` | guard | passed 0.115 s | passed 0.605 s | passed 0.701 s | M-3 |
| W3 | `RefusedBackupResultTest.quietNewRefusal_givesUpAtTheCap_withTheRefusalsData` | red | failed 0.075 s | passed 0.199 s | passed 0.179 s | M-1, M-3 |
| W4 | `RefusedBackupResultTest.quietKnownRefusal_firstAttempt_failsWithoutRetries` | red | failed 0.085 s | passed 0.192 s | passed 0.229 s | M-1, M-3, M-7, M-9 |
| W5 | `RefusedBackupResultTest.knownRefusalOfOneKind_doesNotStopTheRetriesOfANewOne` | guard | passed 0.09 s | passed 0.175 s | passed 0.2 s | M-3, M-8 |
| W6 | `RefusedBackupResultTest.refusal_writesAMark_alsoInAManualBackup_andAKindGoneThroughLosesIt` | red | failed 0.089 s | passed 0.181 s | passed 0.258 s | M-1, M-9 |
| W7 | `RefusedBackupResultTest.kindWithoutRows_isGoneThrough_andLosesItsMark_alsoWhenNothingIsBackedUp` | red | failed 0.114 s | passed 0.229 s | passed 0.284 s | M-9 |
| W20 | `RefusedBackupResultTest.secondPassThatFindsNothing_goesThroughItsKinds_andRemovesTheirMarks` | red | failed 0.097 s | passed 0.18 s | passed 0.225 s | M-9 |
| W8 | `RefusedBackupResultTest.kindTheLimitLeftOut_keepsItsMark` | guard | passed 0.118 s | passed 0.397 s | passed 0.2 s | none of M-1 to M-12 |
| W9 | `RefusedBackupResultTest.resetAndAccountRemoval_forgetTheMarks` | red | failed 0.103 s | passed 0.184 s | passed 0.234 s | none of M-1 to M-12 |
| W10 | `RefusedBackupResultTest.noMarkKeepsAKindOutOfARun` | guard | passed 0.126 s | passed 0.332 s | passed 0.303 s | M-9 |
| W11 | `RefusedBackupResultTest.refusalInTheSecondPass_endsAsInTheFirst` | red | failed 0.08 s | passed 0.315 s | passed 0.178 s | M-1, M-3 |
| W12 | `RefusedBackupResultTest.refusalThenALoginError_isAuthFailed` | red | failed 0.11 s | passed 0.104 s | passed 0.172 s | M-1 |
| W13 | `RefusedBackupResultTest.refusalThenACancelDuringTheNextKind_endsAsACancellation` | red | failed 0.074 s | passed 0.255 s | passed 0.223 s | M-1, M-3 |
| W14 | `RefusedBackupResultTest.refusalThatArrivesInACancelledRun_isNotNoted` | guard | passed 0.074 s | passed 0.096 s | passed 0.118 s | none of M-1 to M-12 |
| W15 | `RefusedBackupResultTest.manualConnectionError_retriesAsBefore` | guard | passed 0.092 s | passed 0.118 s | passed 0.269 s | M-4 |
| W16 | `RefusedBackupResultTest.manualConnectionErrorAfterARefusal_retriesAsBefore` | red | failed 0.083 s | passed 0.169 s | passed 0.213 s | M-1, M-4, M-9 |
| W17 | `RefusedBackupResultTest.failureData_holdsTheReason_theKindsInOrder_andTheFirstText` | red | failed 0.077 s | passed 0.566 s | passed 0.53 s | M-1, M-3 |
| W18 | `RefusedBackupResultTest.refusedCall_hasNoCalendarEntry_andAStoredOneHas` | guard | passed 0.131 s | passed 0.256 s | passed 0.316 s | M-9 |
| W19 | `RefusedBackupResultTest.attemptOutcome_isKnownAfterASuccess_ARetry_AndAFailure` | red | failed 0.165 s | passed 0.241 s | passed 0.357 s | M-1, M-4, M-9 |
| S1 | `RefusedBackupScreenTest.refusedBackup_showsTheKindAndTheServersWords` | red | failed 0.158 s | passed 0.244 s | passed 0.197 s | M-12 |
| S2 | `RefusedBackupScreenTest.refusedBackupWithoutWords_saysThatTheServerGaveNoReason` | red | failed 8.413 s | passed 0.534 s | passed 0.587 s | none of M-1 to M-12 |
| S3 | `RefusedBackupScreenTest.serversWords_areShownCharacterForCharacter` | red | failed 0.192 s | passed 0.181 s | passed 0.217 s | M-12 |
| S4 | `RefusedBackupScreenTest.otherFailures_areShownAsBefore` | guard | passed 0.223 s | passed 0.708 s | passed 0.753 s | none of M-1 to M-12 |
| S5 | `RefusedBackupScreenTest.realRefusedManualBackup_endsAfterOneAttempt_withTheReason` | red | failed 30.206 s | passed 0.478 s | passed 0.404 s | M-1, M-3, M-12 |
| C1 | `CancelBeforeUploadTest.cancelledWhileTheFolderIsBeingOpened_neverUploads_andTheNextBackupTakesTheSms` | red (at I3, the state `b57tests`) | not in the tree yet | not in the tree yet; at I3: failed 6.976 s (`evidence/I3-b57red.txt`) | passed 0.126 s | its class is in no run of M-1 to M-12; MB-1 is its injection |

**Removed: none. Renamed: one.** `RefusedAppendTest.noInsteadOfTheGoAhead_isAFailedUpload_andTheTextIsNotSent` is
now `noInsteadOfTheGoAhead_isAFailedUpload` (the plan's edit R-2, AC-8); its assertion that could not fail is gone.

**The test-side classes, and whether their names hold "Test"** (the gate's coverage filter leaves out a class whose
file name holds "Test"). All new ones do: `RefusalTextTest`, `RefusedKindsTest`, `RefusedBackupResultTest`,
`RefusedBackupResultTestKt` (the top-level function of that file), `RefusingTestTransport`, `RefusedTestAttempt`,
`RefusedBackupScreenTest`, `CancelBeforeUploadTest`. The scripted server (`ScriptedImapServer.kt`) does not and is
counted, with 11 new lines (`lines=77` in `evidence/I0-missed.txt`, `lines=88` in `evidence/I2-suite-missed.txt`
and `evidence/I4-suite-missed.txt`, `missed=0` in all three).

**Existing tests that changed on purpose** (AC-10; rulings 222 and 224): six places in `RefusedAppendTest.kt` and
`HungConnectionTest.kt` (the plan's edits R-1 to R-9 and H-1), four in `LateVisibleSmsBackupTest.kt` and
`LateVisibleSmsRegressionTest.kt` for BUG-057's part (BT-1 to BT-4), and the scripted server (S-1 to S-8). Only by
the tool. The tests of the two classes of the story's part, at I1, I2 and I4, and under M-1 to M-12:

| Test | I1 (`stub`) | I2 (`fixed`) | I4 (`final`) | Failed under, of M-1 to M-12 |
|------|-------------|--------------|--------------|------------------------------|
| `RefusedAppendTest.afterARefusal_theNextUploadUsesTheSameConnection` | passed 0.053 s | passed 0.043 s | passed 0.073 s | none of M-1 to M-12 |
| `RefusedAppendTest.badAfterTheText_isAFailedUpload` | failed 0.058 s | passed 0.051 s | passed 0.055 s | none of M-1 to M-12 |
| `RefusedAppendTest.connectionClosedBeforeTheReply_isAnIoError` | passed 0.053 s | passed 0.047 s | passed 0.051 s | none of M-1 to M-12 |
| `RefusedAppendTest.malformedReply_failsTheBackupAtOnce_andLeavesNoTrace` | passed 0.19 s | passed 0.128 s | passed 0.146 s | none of M-1 to M-12 |
| `RefusedAppendTest.noAfterTheText_isAFailedUpload` | failed 0.069 s | passed 0.049 s | passed 0.054 s | none of M-1 to M-12 |
| `RefusedAppendTest.noInsteadOfTheGoAhead_isAFailedUpload` | failed 5.088 s | passed 0.072 s | passed 0.078 s | none of M-1 to M-12 |
| `RefusedAppendTest.okWithAppendUid_isStored_withoutASearch` | passed 0.099 s | passed 0.038 s | passed 0.048 s | none of M-1 to M-12 |
| `RefusedAppendTest.okWithoutAppendUid_isStored_andTheMessageIsLookedUp` | passed 0.056 s | passed 0.049 s | passed 0.09 s | none of M-1 to M-12 |
| `RefusedAppendTest.refusalThatNamesALogin_isStillAMailException` | failed 0.058 s | passed 0.049 s | passed 0.052 s | none of M-1 to M-12 |
| `RefusedAppendTest.refusalUnderAnotherTag_isAFailedUpload` | failed 0.051 s | passed 0.055 s | passed 0.038 s | none of M-1 to M-12 |
| `RefusedAppendTest.refusedSms_leavesNoTrace_andTheNextBackupTakesIt` | failed 0.734 s | passed 0.217 s | passed 0.212 s | M-1, M-3, M-9 |
| `RefusedAppendTest.searchRefusedAfterTheOk_theUploadFails_andIsRepeated` | passed 0.131 s | passed 0.107 s | passed 0.125 s | M-4, M-5 |
| `RefusedAppendTest.secondOfThreeSmsRefused_theFirstCounts_theOthersWaitForTheNextBackup` | failed 0.238 s | passed 0.218 s | passed 0.223 s | M-1, M-2, M-3, M-6, M-9 |
| `RefusedAppendTest.severalMessagesInOneCall_theSecondRefused_theCallFails` | passed 0.148 s | passed 0.038 s | passed 0.074 s | none of M-1 to M-12 |
| `RefusedAppendTest.untaggedLinesBeforeTheOk_decideNothing` | passed 0.048 s | passed 0.051 s | passed 0.046 s | none of M-1 to M-12 |
| `HungConnectionTest.afterABackup_noConnectionOfTheRunIsLeftOpen` | passed 0.343 s | passed 0.282 s | passed 0.392 s | (the class is in no run of M-1 to M-12) |
| `HungConnectionTest.afterARefusedBackup_noConnectionOfTheRunIsLeftOpen` | failed 0.138 s | passed 0.202 s | passed 0.252 s | (the class is in no run of M-1 to M-12) |
| `HungConnectionTest.afterClose_everyLaterOperationFailsWithAMailException_alsoOnAFolderThatWasOpen` | passed 0.083 s | passed 0.1 s | passed 0.093 s | (the class is in no run of M-1 to M-12) |
| `HungConnectionTest.answerThatComesInTime_isNotCutOff_thoughTheUploadTakesLongerThanTheLimit` | passed 9.114 s | passed 9.173 s | passed 9.164 s | (the class is in no run of M-1 to M-12) |
| `HungConnectionTest.cancelledDuringAnUploadTheServerConfirmsInTime_theMessageCounts_andIsNotUploadedAgain` | passed 0.633 s | passed 0.668 s | passed 0.689 s | (the class is in no run of M-1 to M-12) |
| `HungConnectionTest.cancelledInTheSecondAttemptAfterARefusedLogin_theSecondTransportIsClosedToo` | passed 10.131 s | passed 2.3 s | passed 2.321 s | (the class is in no run of M-1 to M-12) |
| `HungConnectionTest.cancelledWhileItWaitsForTheServer_endsCancelled_andTheNextBackupIsServed` | passed 2.185 s | passed 2.212 s | passed 2.201 s | (the class is in no run of M-1 to M-12) |
| `HungConnectionTest.closedTransport_makesNoNewConnection_andItsCallsFailAtOnce` | passed 0.564 s | passed 1.031 s | passed 0.627 s | (the class is in no run of M-1 to M-12) |
| `HungConnectionTest.secondAttemptFailsWhileTheRunIsNotCancelled_keepsItsMapping_andItsTransportIsClosedOnTheRunsThread` | passed 0.262 s | passed 0.203 s | passed 0.193 s | (the class is in no run of M-1 to M-12) |
| `HungConnectionTest.serverThatNeverEndsItsAnswer_theUploadFailsAtTheLimit_andTheNextBackupTakesTheSms` | passed 1.634 s | passed 1.726 s | passed 1.769 s | (the class is in no run of M-1 to M-12) |

The two existing tests of BUG-057's part: `LateVisibleSmsBackupTest.ac19_onlyRowsWithinWAreReturned_oneExtraQuery_noExtraServerCall` failed at I3 (`0.144 s`) and passed at I4 (`0.106 s`); `LateVisibleSmsRegressionTest.ac6_inOrderSequence_isTheStartCommitSequence` failed at I3 (`7.393 s`) and passed at I4 (`0.209 s`) (`evidence/I3-b57red.txt`, `evidence/I4-suite.txt`).

`HungConnectionTest.cancelledInTheSecondAttemptAfterARefusedLogin_theSecondTransportIsClosedToo` passed in all three
runs; its time is 10.131 s in `evidence/I1-red.txt` and 2.3 s and 2.321 s in the two suite runs. It is reported as
seen; the plan states no time for it, and the test passed.

**Failed under, of M-13 to M-29 (session 2).** The tests of the five classes that failed as a required failure
under at least one of these injections (`ok  failed` in `evidence/M-13.txt` to `evidence/M-29.txt` and
`evidence/M-14-a2.txt`). The names of K, W, S and X stand without their class, which the first table gives. Every
test of the five classes that the table does not name passed in each of the eighteen runs of these seventeen
injections, but for the two tests of M-14's may-fail set that the last rows name.

| | Test | Failed under, of M-13 to M-29 |
|---|------|-------------------------------|
| A_SAME | `RefusedAppendTest.afterARefusal_theNextUploadUsesTheSameConnection` | M-14 (both runs: 19 and 20) |
| A_SMS | `RefusedAppendTest.refusedSms_leavesNoTrace_andTheNextBackupTakesIt` | M-15 |
| A_THREE | `RefusedAppendTest.secondOfThreeSmsRefused_theFirstCounts_theOthersWaitForTheNextBackup` | M-15 |
| A_SEARCH | `RefusedAppendTest.searchRefusedAfterTheOk_theUploadFails_andIsRepeated` | M-18 |
| A_MALFORMED | `RefusedAppendTest.malformedReply_failsTheBackupAtOnce_andLeavesNoTrace` | M-27 |
| K1 | `secondSmsRefused_theOtherKindsAreBackedUp_manual` | M-15, M-16, M-19 |
| K2 | `secondSmsRefused_theOtherKindsAreBackedUp_regular` | M-17 |
| K3 | `firstMmsRefused_theCallIsBackedUp_andTheSecondMmsIsNotOffered` | M-15, M-16, M-19 |
| K5 | `everyKindRefused_threeAppends_nothingStored` | M-15, M-16, M-19 |
| K6 | `refusalWithoutTheGoAhead_doesTheSame` | M-15, M-16, M-19 |
| K7 | `nextBackup_takesTheHeldBackSms_andNothingTwice` | M-16, M-20 |
| K8a | `connectionEndsDuringTheFirstSms_isARetry_andNoOtherKindIsOffered` | M-18 |
| K8b | `searchRefusedAfterTheOk_isARetry_andNoOtherKindIsOffered` | M-18 |
| K8c | `replyThatCannotBeRead_failsAtOnce_andNoOtherKindIsOffered` | M-27 |
| K8d | `folderThatCannotBeOpened_isARetry_andNothingIsOffered` | M-18 |
| K8e | `smsRefused_thenTheConnectionEndsDuringTheFirstMms_isARetry_andNoCallIsOffered` | M-16, M-18, M-19, M-21, M-22 |
| W1 | `manualRefusal_failsAtOnce_whateverTheAttempt_newOrKnown` | M-15 |
| W2 | `quietNewRefusal_retriesAtAttempts0To3` | M-17 |
| W4 | `quietKnownRefusal_firstAttempt_failsWithoutRetries` | M-17 |
| W5 | `knownRefusalOfOneKind_doesNotStopTheRetriesOfANewOne` | M-17 |
| W6 | `refusal_writesAMark_alsoInAManualBackup_andAKindGoneThroughLosesIt` | M-19, M-20 |
| W7 | `kindWithoutRows_isGoneThrough_andLosesItsMark_alsoWhenNothingIsBackedUp` | M-20 |
| W20 | `secondPassThatFindsNothing_goesThroughItsKinds_andRemovesTheirMarks` | M-20 |
| W8 | `kindTheLimitLeftOut_keepsItsMark` | M-26 |
| W9 | `resetAndAccountRemoval_forgetTheMarks` | M-25 |
| W11 | `refusalInTheSecondPass_endsAsInTheFirst` | M-15, M-17, M-23 |
| W12 | `refusalThenALoginError_isAuthFailed` | M-16, M-21 |
| W13 | `refusalThenACancelDuringTheNextKind_endsAsACancellation` | M-16, M-19, M-28 |
| W15 | `manualConnectionError_retriesAsBefore` | M-18 |
| W16 | `manualConnectionErrorAfterARefusal_retriesAsBefore` | M-16, M-18, M-21, M-22 |
| W17 | `failureData_holdsTheReason_theKindsInOrder_andTheFirstText` | M-15, M-16, M-24 |
| W18 | `refusedCall_hasNoCalendarEntry_andAStoredOneHas` | M-29 |
| W19 | `attemptOutcome_isKnownAfterASuccess_ARetry_AndAFailure` | M-16, M-26, M-27 |
| S1 | `refusedBackup_showsTheKindAndTheServersWords` | M-13 |
| S2 | `refusedBackupWithoutWords_saysThatTheServerGaveNoReason` | M-13 |
| S3 | `serversWords_areShownCharacterForCharacter` | M-13 |
| S5 | `realRefusedManualBackup_endsAfterOneAttempt_withTheReason` | M-13, M-15, M-16 |
| X5 | `userName_isReplacedInAnyCase_beforeTheTextIsCut` | **no required failure.** Failed in run 19 under M-14 (then beside the set of A1; a test of the may-fail set by A2); passed in run 20 |
| X4 | `longText_isCutTo200_andEndsInAnEllipsis` | **no required failure.** Passed in run 19; failed in run 20 under M-14, as a test of the may-fail set |

Not in this table, because no injection of M-13 to M-29 asks for their failure and they passed in each: X1, X2, X3,
X6 to X10, K4, W3, W10, W14, S4, and the tests of `RefusedAppendTest` that the table does not name.

**At I6, and failed under, of session 3's runs.** Each of the 48 added tests with its result in the end gate
(`evidence/I6-gate.txt`: all 48 `ok  passed`) and the runs of session 3 in which it failed as a required failure
(`evidence/M-30.txt` to `evidence/M-36.txt`, `evidence/MB-1.txt`, the seven `evidence/R-….txt`). The class of C1
is in the run of MB-1 only; the classes of X, K, W and S are in the runs of M-30 to M-36 and in no run again.

| | Test | I6 (`final`) | Failed under, of M-30 to M-36, MB-1 and the runs again |
|---|------|--------------|--------------------------------------------------------|
| X1 | `refusedAppend_isAMessageRefusedException_withTheServersWords` | passed 0.053 s | M-33 |
| X2 | `replyWithoutWords_hasNoText` | passed 0.064 s | M-33 |
| X3 | `controlCharactersAndLineBreaks_becomeOneSpace` | passed 0.061 s | M-33 |
| X4 | `longText_isCutTo200_andEndsInAnEllipsis` | passed 0.061 s | M-33 |
| X5 | `userName_isReplacedInAnyCase_beforeTheTextIsCut` | passed 0.045 s | M-33 |
| X6 | `otherStatusWord_isARefusalWithoutText` | passed 0.052 s | M-33 |
| X7 | `formatCharactersAndMarkup_arePassedOnAsTheyAre` | passed 0.096 s | M-33 |
| X8 | `searchRefusedAfterTheOk_isNotARefusal_norIsARefusedSelect` | passed 0.062 s | none |
| X9 | `emptyOrMissingUserName_replacesNothing` | passed 0.037 s | **M-30** |
| X10 | `noCharacterIsCutInHalf` | passed 0.053 s | **M-35** |
| K1 | `secondSmsRefused_theOtherKindsAreBackedUp_manual` | passed 0.322 s | M-33, M-36 |
| K2 | `secondSmsRefused_theOtherKindsAreBackedUp_regular` | passed 0.233 s | M-33, M-36 |
| K3 | `firstMmsRefused_theCallIsBackedUp_andTheSecondMmsIsNotOffered` | passed 0.182 s | M-33 |
| K4 | `firstCallRefused_theSmsIsStored_andTheSecondCallIsNotOffered` | passed 1.044 s | none |
| K5 | `everyKindRefused_threeAppends_nothingStored` | passed 0.203 s | M-33 |
| K6 | `refusalWithoutTheGoAhead_doesTheSame` | passed 0.44 s | M-33 |
| K7 | `nextBackup_takesTheHeldBackSms_andNothingTwice` | passed 0.257 s | M-33 |
| K8a | `connectionEndsDuringTheFirstSms_isARetry_andNoOtherKindIsOffered` | passed 0.279 s | none |
| K8b | `searchRefusedAfterTheOk_isARetry_andNoOtherKindIsOffered` | passed 0.135 s | none |
| K8c | `replyThatCannotBeRead_failsAtOnce_andNoOtherKindIsOffered` | passed 0.116 s | none |
| K8d | `folderThatCannotBeOpened_isARetry_andNothingIsOffered` | passed 0.162 s | none |
| K8e | `smsRefused_thenTheConnectionEndsDuringTheFirstMms_isARetry_andNoCallIsOffered` | passed 0.163 s | M-33 |
| W1 | `manualRefusal_failsAtOnce_whateverTheAttempt_newOrKnown` | passed 0.291 s | none |
| W2 | `quietNewRefusal_retriesAtAttempts0To3` | passed 0.903 s | none |
| W3 | `quietNewRefusal_givesUpAtTheCap_withTheRefusalsData` | passed 0.217 s | none |
| W4 | `quietKnownRefusal_firstAttempt_failsWithoutRetries` | passed 0.253 s | none |
| W5 | `knownRefusalOfOneKind_doesNotStopTheRetriesOfANewOne` | passed 0.257 s | none |
| W6 | `refusal_writesAMark_alsoInAManualBackup_andAKindGoneThroughLosesIt` | passed 0.301 s | none |
| W7 | `kindWithoutRows_isGoneThrough_andLosesItsMark_alsoWhenNothingIsBackedUp` | passed 0.284 s | none |
| W20 | `secondPassThatFindsNothing_goesThroughItsKinds_andRemovesTheirMarks` | passed 0.184 s | none |
| W8 | `kindTheLimitLeftOut_keepsItsMark` | passed 0.203 s | none |
| W9 | `resetAndAccountRemoval_forgetTheMarks` | passed 0.224 s | none |
| W10 | `noMarkKeepsAKindOutOfARun` | passed 0.303 s | none |
| W11 | `refusalInTheSecondPass_endsAsInTheFirst` | passed 0.185 s | none |
| W12 | `refusalThenALoginError_isAuthFailed` | passed 0.147 s | none |
| W13 | `refusalThenACancelDuringTheNextKind_endsAsACancellation` | passed 0.207 s | none |
| W14 | `refusalThatArrivesInACancelledRun_isNotNoted` | passed 0.153 s | **M-34** |
| W15 | `manualConnectionError_retriesAsBefore` | passed 0.243 s | none |
| W16 | `manualConnectionErrorAfterARefusal_retriesAsBefore` | passed 0.176 s | none |
| W17 | `failureData_holdsTheReason_theKindsInOrder_andTheFirstText` | passed 0.463 s | M-32 |
| W18 | `refusedCall_hasNoCalendarEntry_andAStoredOneHas` | passed 0.307 s | none |
| W19 | `attemptOutcome_isKnownAfterASuccess_ARetry_AndAFailure` | passed 0.42 s | none |
| S1 | `refusedBackup_showsTheKindAndTheServersWords` | passed 0.286 s | none |
| S2 | `refusedBackupWithoutWords_saysThatTheServerGaveNoReason` | passed 0.501 s | none |
| S3 | `serversWords_areShownCharacterForCharacter` | passed 0.348 s | none |
| S4 | `otherFailures_areShownAsBefore` | passed 0.923 s | **M-31** |
| S5 | `realRefusedManualBackup_endsAfterOneAttempt_withTheReason` | passed 0.481 s | M-32 |
| C1 | `cancelledWhileTheFolderIsBeingOpened_neverUploads_andTheNextBackupTakesTheSms` | passed 0.14 s | MB-1 |

In bold: the four guards whose first failure is session 3's. **Every one of the 48 added tests has now failed at
least once**: the 31 red tests of the story and C1 at their red run (I1, I3) and under at least one injection, the
16 guards under at least one injection each.

**Existing tests that failed under session 3's runs, as required** (each passed in the end gate, among the 102
lines `ok  passed` of `evidence/I6-gate.txt`):

| Test | Failed under, of M-30 to M-36, MB-1 and the runs again |
|------|--------------------------------------------------------|
| `RefusedAppendTest.noInsteadOfTheGoAhead_isAFailedUpload` (A_NOGO) | M-33 |
| `RefusedAppendTest.noAfterTheText_isAFailedUpload` (A_NO) | M-33 |
| `RefusedAppendTest.badAfterTheText_isAFailedUpload` (A_BAD) | M-33 |
| `RefusedAppendTest.refusalThatNamesALogin_isStillAMailException` (A_LOGIN) | M-33 |
| `RefusedAppendTest.refusalUnderAnotherTag_isAFailedUpload` (A_TAG) | M-33 |
| `RefusedAppendTest.refusedSms_leavesNoTrace_andTheNextBackupTakesIt` (A_SMS) | M-33, `R-51-5` |
| `RefusedAppendTest.secondOfThreeSmsRefused_theFirstCounts_theOthersWaitForTheNextBackup` (A_THREE) | M-33, `R-51-5` |
| `RefusedAppendTest.malformedReply_failsTheBackupAtOnce_andLeavesNoTrace` (A_MALFORMED) | `R-51-5` |
| `RefusedAppendTest.searchRefusedAfterTheOk_theUploadFails_andIsRepeated` (A_SEARCH) | `R-51-5` |
| `FinishedRunScreenTest.failedBackup_isStillAnError` | M-31 |
| `HungConnectionTest.cancelledWhileItWaitsForTheServer_endsCancelled_andTheNextBackupIsServed` | `R-51-5`, `R-49-3` |
| `HungConnectionTest.afterARefusedBackup_noConnectionOfTheRunIsLeftOpen` | `R-51-5` |
| `HungConnectionTest.serverThatNeverEndsItsAnswer_theUploadFailsAtTheLimit_andTheNextBackupTakesTheSms` | `R-51-5` |
| `HungConnectionTest.cancelledInTheSecondAttemptAfterARefusedLogin_theSecondTransportIsClosedToo` | `R-49-4`, `R-49-5`, `R-86-13` |
| `HungConnectionTest.secondAttemptFailsWhileTheRunIsNotCancelled_keepsItsMapping_andItsTransportIsClosedOnTheRunsThread` | `R-49-5`, `R-86-13` |
| `HungConnectionTest.cancelledDuringAnUploadTheServerConfirmsInTime_theMessageCounts_andIsNotUploadedAgain` | `R-49-14`, `R-49-16` |
| `BackupsWaitTest.refusedLogin_theSecondAttemptIsInsideTheTurn` | `R-86-13` |
| `BackupsWaitTest.refusedLogin_theRunDoesNotWaitForItself_andGivesTheTurnBack` | `R-86-13` |

Of these, `FinishedRunScreenTest` and `BackupsWaitTest` are classes the judge of the end gate does not name (its
102 cases are those of the nine classes it lists); they passed there as classes: `FinishedRunScreenTest tests=9
failures=0 errors=0 skipped=0` and `BackupsWaitTest tests=30 failures=0 errors=0 skipped=0`
(`evidence/I6-gate.txt`).

## Regression Results

- **The whole suite ran four times:** run 1 at `START` (`files=113 tests=1116 failures=0 errors=0 skipped=2`),
  run 3 on the story's fix (`files=117 tests=1163 failures=0 errors=0 skipped=2`), run 5 on the complete change
  (`files=118 tests=1164 failures=0 errors=0 skipped=2`), and **run 51, the end gate, on the complete change after
  all 45 injection and run-again runs** (`files=118 tests=1164 failures=0 errors=0 skipped=2`,
  `evidence/I6-gate.txt`). The runs 1 and 51 are the full gate (both builds, the suite, the coverage floors, the
  report).
- **The known timing fault of `AuthPreferencesTest`** (row D16) did not occur in any of the four:
  `failures=0 errors=0` each time.
- **The seven injections of earlier items whose methods this story changes were run again** on the complete
  change (runs 44 to 50) and were each caught by the tests that caught them before: BUG-051's M-5, BUG-049's M-3,
  M-4, M-5, M-14 and M-16, U-086's M-13 (seven times `matches`; "The seven runs again").
- **No existing test failed** in a run that must pass. In the red runs and under the injections only the tests of
  the plan's sets failed (`matches` each time).
- No existing test was edited but those of "Existing tests that changed on purpose", and only by the tool.
- No new class took more than 60 s in a run that must pass: the longest of the five is `RefusedBackupResultTest`
  with 5.058 s (`evidence/I2-suite.txt`), 5.481 s (`evidence/I4-suite.txt`) and 5.732 s (`evidence/I6-gate.txt`).
  No text of row D11 occurs in those three files.

## The Three Lists (complete: the build's end)

**1. Shown by a probe that was seen failing** (the red run, I1 or I3, and the injections M-1 to M-36 and MB-1; what
session 2 added is marked "session 2", with its evidence in `evidence/M-13.txt` to `evidence/M-29.txt`; what
session 3 added is marked "session 3", with its evidence in `evidence/M-30.txt` to `evidence/M-36.txt`,
`evidence/MB-1.txt` and the seven `evidence/R-….txt`):

- **AC-1, AC-2** (a refused message holds back only its own kind; nothing is recorded for it; the counts): K1, K2,
  K3, K5, K6, K7 failed at I1; again under M-1 (all six), M-2 (K1, K2, K3, K6, K7), M-3 (K1, K2, K3, K5, K6) and M-6
  (K1, K2, K6, K7). **Session 2:** under M-15 (K1, K3, K5, K6: the end `retry` where the failure is expected), M-16
  (K1, K3, K5, K6, K7: a `MANUAL` run that ends at its first refusal), M-19 (K1, K3, K5, K6: no mark) and M-29
  (W18: a calendar entry of a refused call). **Session 3:** under M-33 (K1, K2, K3, K5, K6, K7: without the
  adapter's type the run ends at the refusal) and **M-36 (K1, K2: the published counts,** `2 of 5 MMS` where
  `2 of 3 MMS` is expected: AC-2's one assertion on the counts, seen failing).
- **AC-3** (every other failure ends the pass): K8e, W12, W13 failed at I1; under M-1 (K8e, W12, W13), M-3 (W13) and
  M-4 (K8e). **Session 2:** under M-16 (K8e, W12, W13), M-18 (K8e), M-19 (K8e, W13), M-21 (K8e, W12), M-22 (K8e),
  M-27 (the guard K8c) and M-28 (W13). **Session 3:** under M-33 (K8e) and M-34 (the guard W14: the mark `[SMS]`
  after a refusal in a cancelled run).
- **AC-4** (the end of a refused attempt; the marks): W1, W3, W4, W6, W7, W9, W11, W16, W20 and K7 failed at I1;
  under M-1 (W1, W3, W4, W6, W11, W16), M-3 (W1, W3, W4, W11), M-4 (W16), M-7 (W4), M-9 (W1, W4, W6, W7, W16, W20,
  K7). **Session 2:** under M-15 (W1, W11), M-16 (W16), M-17 (W4, W11, K2, and the guards W2 and W5), M-18 (W16,
  and the guard W15), M-19 (W6), M-20 (W6, W7, W20, K7), M-21 (W16), M-22 (W16), M-23 (W11), M-25 (W9) and M-26
  (the guard W8). Nothing of AC-4 is still to come.
- **AC-5** (the type and the text): X1 to X7 failed at I1; X2, X3, X4, X5 under M-10, X5 under M-11. **Session
  3:** all seven under M-33 (`MailException: <none>` where the refusal's type is expected), **X1, X6 and X7 there
  for the first time under an injection;** the guard X9 under M-30 (an empty user name is replaced) and the guard
  X10 under M-35 (the cut without its look for a high surrogate: `200 true false`). (Under M-14, X5 failed in run
  19 and X4 in run 20, as tests of the may-fail set: by the plan that shows nothing.)
- **AC-6** (the failure's data): W17 failed at I1 and under M-1 and M-3. **Session 2:** under M-15, M-16 and M-24
  (`refused_text=Calls are closed` where the first text is expected). **Session 3:** under M-32
  (`refused_kinds=SMS` where `SMS,CALLLOG` is expected).
- **AC-7** (the screen): S1, S2, S3, S5 failed at I1; S1, S3, S5 under M-12; S5 also under M-1 and M-3. **Session
  2:** all four under M-13; S5 also under M-15 and M-16. **Session 3:** the guard S4 under M-31 (every failed
  backup read as a refusal; the existing `FinishedRunScreenTest.failedBackup_isStillAnError` failed beside it) and
  S5 under M-32 (`(SMS)` where `(SMS, MMS)` is expected).
- **AC-8:** the new assertion of `afterARefusal_theNextUploadUsesTheSameConnection` passed at I1, I2 and I4 and
  **failed under M-14 with its own message in both runs of that injection** (run 19, `evidence/M-14.txt`, line
  129; run 20, `evidence/M-14-a2.txt`, line 129). Run 19 did not match the set of A1, which was wrong (ruling 226);
  **run 20 matches the set of A2**, so the injection is shown, and the plan's sentence for AC-8 is said below.
- **IC-5** (what the attempt knows of itself): W19 failed at I1 and under M-1, M-4 and M-9. **Session 2:** under
  M-16, M-26 and M-27.
- **The tests of `RefusedAppendTest` that the type changes** (`noAfterTheText…`, `badAfterTheText…`,
  `noInsteadOfTheGoAhead…`, `refusalThatNamesALogin…`, `refusalUnderAnotherTag…`): failed at I1, **and in session
  3 under M-33** (`but was : MailException`). `refusedSms_…` and `secondOfThreeSmsRefused_…`: failed at I1 and
  under M-1, M-3 and M-9 (the second also under M-2 and M-6), **in session 2 under M-15, in session 3 under M-33
  and `R-51-5`.** `searchRefusedAfterTheOk_theUploadFails_andIsRepeated` under M-4 and M-5, in session 2 under
  M-18, in session 3 under `R-51-5`; `malformedReply_…` in session 2 under M-27, in session 3 under `R-51-5`.
  `HungConnectionTest.afterARefusedBackup_…`: failed at I1, and in session 3 under `R-51-5`.
- **BUG-057, AC-1:** C1 failed at I3 ("uploads of a backup that was cancelled while its folder was being opened",
  `expected: 0`, `but was : 1`) and passed at I4 and I6. **Session 3:** it failed with the same text under MB-1,
  which takes the check out again (`evidence/MB-1.txt`).
- **What the story leaves as it was, shown by the runs again (session 3):** Rule 6's "only after a normal return"
  (`R-51-5`: seven tests); a cancelled run ends as a cancellation at the catch of `fetchAndBackupItems` and in
  `handleAuthError` (`R-49-3`, `R-49-4`); the second pass closes its transport (`R-49-5`) and does not take the
  turn again (`R-86-13`); the grace of 2 s at a cancel, and no close by the closing thread after the work has ended
  (`R-49-14`, `R-49-16`).

**2. Rests on a guard** (a test that passes on the version that does nothing), each with the injection under which
it was seen failing:

| Guard | Seen failing in session 1 under | Seen failing in session 2 under | Seen failing in session 3 under |
|-------|--------------------------------|--------------------------------|--------------------------------|
| K4 | M-2 | none | none |
| K8a | M-4 | M-18 | none |
| K8b | M-4, M-5 | M-18 | none |
| K8c | not yet | **M-27** | none |
| K8d | M-4, M-5 | M-18 | none |
| W2 | M-3 | M-17 | none |
| W5 | M-3, M-8 | M-17 | none |
| W8 | not yet | **M-26** | none |
| W10 | M-9 | none | none |
| W14 | not yet | not yet | **M-34** (`evidence/M-34.txt`, line 178) |
| W15 | M-4 | M-18 | none |
| W18 | M-9 | M-29 | none |
| X8 | M-5 | none | none |
| X9 | not yet | not yet | **M-30** (`evidence/M-30.txt`, line 148) |
| X10 | not yet | not yet | **M-35** (`evidence/M-35.txt`, line 144) |
| S4 | not yet | not yet | **M-31** (`evidence/M-31.txt`, line 186) |

In bold: a guard's first failure. **None of the sixteen guards is left without a failure that was seen.**

**Guards that were seen failing only now, in session 3, at the build's end:** W14 (a refusal that arrives in a
cancelled run is not noted), X9 (an empty or missing user name replaces nothing), X10 (no character is cut in
half) and S4 (other failures are shown as before). Until the runs 36, 37, 40 and 41 each of them had only passed,
in every run of sessions 1 and 2. Each failed once, under the one injection the plan has for it, and in no other
run. Two more guards were first seen failing in session 2 (K8c under M-27, W8 under M-26). The ten others were
seen failing in session 1.

No planned failure stayed away in session 1: every set of M-1 to M-12 matched. In session 2 no planned failure
stayed away either (M-13 to M-29). Under M-14 a failure came beside the required one in each of its two runs (X5 in
run 19, X4 in run 20; red tests, no guards): in run 19 that was row D4 against the set of A1; by the set of A2 both
are tests that may fail or pass. In session 3 no planned failure stayed away (M-30 to M-36, MB-1, the seven runs
again), and no failure came beside a set.

**3. Only read, derived, compiled or run outside the app, and run by nobody as a test** (the plan's list, in its
words; this build has run none of it):

- that the waiting entries of a refused kind use a limit per backup up (limit (1) of CNTR-MODERNIZATION-004's
  bullet);
- of limit (2), that a stop by the system raises the attempt count; the limits (3) to (7);
- that a kind which is switched off keeps its mark;
- a second pass that ends in success after a first pass that had noted a refusal;
- **that a mark stays when its kind was gone through and the pass then ended on another failure; that the marks are
  read after the wait for a turn** (the two clauses of "The marks" that CR-025's close-out text Z-3 does not yet
  name);
- what the screen shows between the attempts of a `MANUAL` backup that met a connection error; after a second tap;
  after a rotation; on a reopened screen (the depth check's readings);
- what WorkManager does with the failure and the attempt count of periodic work, and that a replacement starts at
  attempt 0 (read by the depth check in 2.9.1's class files; the story's F-8, F-9);
- a refusal by a real mail server: what it writes, and in which character set; a text beyond Latin-1, or one sent
  as UTF-8, as a server sends it; a user name outside ASCII;
- every way into the known gap "the same date"; the restore of the known gap "a message the server refuses every
  time";
- that the adapter hands out the folder it has, so that the second `openFolder` of BUG-057's part sends nothing
  (read by three gates); BUG-057's part with real sockets;
- the cost of a server that refuses for ever, for each schedule (the depth check's reckoning, its section 3);
- anything of a refusal on a device.

## In the Plan's Words (for this log and for the QA record)

- "AC-1 to AC-3: shown by tests against a scripted server on the loopback address, unencrypted, with a login by
  `LOGIN`. Rows 6 and 7 of AC-3 with a transport double. No refusal by a real mail server was seen."
- "AC-2: watermark, record, marks and the published counts of a refused run are shown by tests (the counts in two
  tests, for a refused SMS with one row behind it)."
- "AC-5: the type and the filter are shown by tests; the table of AC-5 was also run on the library's parser outside
  the app. Text that is not ASCII comes out as the library reads it, one character for each byte (the story's limit
  5). A space of Unicode's class Zs is treated as a space, which the story's list does not name. No surrogate pair
  is split; a letter and a combining mark behind it can be. A user name with characters outside ASCII is not found
  in a text sent as UTF-8, and a name written in another form is not found (ruling 223 (4))."
- "AC-7: shown by tests of the real status row under Robolectric. A rotation, a reopened screen and a process that
  has died are read, not run. After a process death the reason is not shown again (the story's limit 6). After a
  second tap the row keeps the earlier refusal's sentence until the new backup publishes its first state; the first
  work the screen can see is the new one (read in WorkManager 2.9.1's class files by the depth check, not run)."
- "AC-8: the new assertion allows the commands of IMAP and of its common extensions, not the exact set the library
  sends; it was seen failing under M-14, in both runs of that injection (runs 19 and 20). Under that fault the
  scripted server ends a connection at the text's empty line, and an upload the server refuses can then end as an
  I/O error: 23 tests may fail or pass in that run, and 1 of them failed in run 20 (one, X5, in run 19)." (The
  sentence of Amendment A2, with the n of `evidence/M-14-a2.txt`; its run matched. The one of run 20 is X4. What
  the sentence says of the server's thread and of the I/O error is the plan's reading; the build saw the failing
  line, the two tests' text `MailException: <none>` and the judge's counts of the server's exception.)
- "AC-12: a regression check only. The refusal itself cannot be shown: it needs a mail server that refuses on
  purpose."
- **B57:** "BUG-057, AC-1: built with this story. Shown with a transport double: a run that is cancelled while its
  folder is being opened uploads nothing. Not shown with real sockets or on a device. BUG-057's criteria 2 to 4 are
  not built; an upload that itself lasts longer than the grace of 2 s is still cut."
- "Built on WA-1 to WA-5 as the story has them; none was answered by the product owner before the build." (The brief
  of session 1 names no answer.)

The probes outside the app that these sentences cite (the parser on the table of AC-5; the size of the failure's
data) are the planner's, in the plan's section 13. This build ran neither.

## Runtime Claims

Each probe is a test of the app's suite, run by Gradle in this repository's working tree on the files the tool
writes; raw logs went to the work folder outside the repository, and nothing was written into another repository.
The verbatim output is in the evidence files named. Not reproduced by any probe: TLS, a real mail server, Android's
sockets, a device, and, for the cancellations, the real WorkManager (list 3 above).

- **Claim:** after the mail server refuses a message, nothing is recorded for it and the other kinds are backed up;
  the next backup offers the held-back messages again and nothing twice.
  **Class:** crash/interrupt resilience (what is left when an upload is cut by a throw).
  **Probe design:** `RefusedKindsTest` K1 and K7: the real `BackupWorker`, the real adapter and vendored library, and
  real sockets on the loopback address to the scripted server, which refuses the second of three SMS; then a second
  backup against a server that takes everything. It reproduces the app's whole path from the worker's loop to the
  socket (unencrypted, a login by `LOGIN`; rows from the harness's provider doubles). It is falsifiable: both failed
  on the version that does nothing and under M-1, M-2 and M-6 (K7 also under M-9).
  **Probe command + raw output:** `./gradlew --console=plain :app:testDebugUnitTest --rerun` with the classes of
  `u classes RED` (`evidence/I1-red.txt`): K1 "on the server after the MANUAL backup", `expected: [SMS+0, MMS+120,
  CALLLOG+300]`, `but was : [SMS+0]`; K7 "offered to the server by the next backup", `expected: [SMS+1, SMS+2]`,
  `but was : [SMS+1, SMS+2, MMS+120, CALLLOG+300]`. On the fix: K1 `passed 0.242 s` and K7 `passed 0.3 s`
  (`evidence/I2-suite.txt`), `passed 0.192 s` and `passed 0.271 s` (`evidence/I4-suite.txt`).
- **Claim:** a run that is cancelled while the folder of a message is being opened begins no upload (BUG-057, AC-1).
  **Class:** concurrency/races.
  **Probe design:** `CancelBeforeUploadTest` C1 on U-086's bench: a run beside the test's thread, a transport double
  whose `openFolder` holds at a gate, the cancel while the run stands there, then the next backup. It reproduces the
  order "cancel during the opening, then the check, then the upload" with a double; it does not reproduce real
  sockets, the grace of 2 s against a real close, or the real WorkManager. It is falsifiable: it failed on the state
  without the two lines (I3) and, in session 3, under MB-1, which takes the check out of the complete change again.
  **Probe command + raw output:** the classes of `u classes B57-RED` (`evidence/I3-b57red.txt`): `failed 6.976 s`,
  "uploads of a backup that was cancelled while its folder was being opened", `expected: 0`, `but was : 1`; on the
  complete change `passed 0.126 s` (`evidence/I4-suite.txt`) and `passed 0.14 s` (`evidence/I6-gate.txt`); under
  MB-1 `failed 8.045 s` with the same text (`evidence/MB-1.txt`, line 121).
- **Claim:** a cancel that comes during the kind after a refused one ends the run as a cancellation, not with the
  refusal's result.
  **Class:** concurrency/races.
  **Probe design:** `RefusedBackupResultTest` W13: the real worker over a transport double whose MMS upload cancels
  the run's job and then returns. The plan names the limit of this probe: under WorkManager's test library the
  progress updater answers at once, so the run comes as far as `endRefused`; under the real WorkManager the
  publication of the progress would end the run one step earlier, as a cancellation too (read, not run).
  Falsifiable: it failed at I1 and under M-1 and M-3, and, in session 2, under M-28, which takes the check of
  `endRefused` out, and under M-16 and M-19.
  **Probe command + raw output:** `evidence/I1-red.txt`: "end of a backup that was cancelled during its MMS, after a
  refused SMS", `expected: cancelled`, `but was : retry`; `passed 0.255 s` (`evidence/I2-suite.txt`) and
  `passed 0.223 s` (`evidence/I4-suite.txt`); under M-28 `failed 0.167 s`, `expected: cancelled`,
  `but was : failure(message_refused)` (`evidence/M-28.txt`).
- **Claim:** a refusal that arrives in a run that is already cancelled ends the run as a cancellation and writes no
  mark.
  **Class:** concurrency/races.
  **Probe design:** `RefusedBackupResultTest` W14, with a double that cancels the job and then throws the refusal:
  the cancel and the refusal come on the attempt's own thread, in a fixed order, with no second thread and no
  wait. It reproduces the order "cancelled, then the refusal arrives" at the loop's catch; it does not reproduce a
  cancel by the real WorkManager or a refusal read from a socket. **It is a guard, and it was seen failing only in
  session 3:** it passed at I1 (`0.074 s`), I2 (`0.096 s`) and I4 (`0.118 s`) and in every injection's run of
  sessions 1 and 2; under M-34, the fault it is to catch (the loop's catch does not ask whether the run is
  cancelled), it failed. Falsifiable since then.
  **Probe command + raw output:** `inj M-34` (`evidence/M-34.txt`, line 178): `failed 0.134 s`, "marks after a
  refusal in a cancelled run", `expected: []`, `but was : [SMS]`; on the complete change `passed 0.153 s`
  (`evidence/I6-gate.txt`), and the three lines `ok  passed … refusalThatArrivesInACancelledRun_isNotNoted` in
  `evidence/I1-red.txt`, `evidence/I2-suite.txt` and `evidence/I4-suite.txt`.
- **Claim:** a refused `MANUAL` backup ends after one attempt, and the screen leaves its running state within the
  test's wait and shows the reason.
  **Class:** timing/expiry.
  **Probe design:** `RefusedBackupScreenTest` S5: from the view model through WorkManager's test library to the real
  worker over a refusing transport double and the real status row under Robolectric; the wait is 30000 ms. It is
  falsifiable: where the worker asks for a retry, the test library does not start the work again and the test waits
  its 30 s (I1, M-1 and, in session 2, M-15: `failed 30.248 s`, `evidence/M-15.txt`).
  **Probe command + raw output:** `evidence/I1-red.txt`: `failed 30.206 s`, "the refused backup has ended within
  30000 ms; state CALC"; `passed 0.478 s` (`evidence/I2-suite.txt`), `passed 0.404 s` (`evidence/I4-suite.txt`);
  `failed 30.271 s` under M-1 (`evidence/M-1.txt`), and failed under M-3 and M-12 on a comparison; on the
  complete change at the end `passed 0.481 s` (`evidence/I6-gate.txt`).
- **Claim:** with the loop rewritten and BUG-057's check in it, a backup that is cancelled during an upload the
  server confirms inside the grace still counts that message, and the closing thread does not close after the work
  has ended (BUG-049's behaviour, which this story must leave as it is).
  **Class:** timing/expiry (and a race, which the plan names).
  **Probe design:** the existing `HungConnectionTest.cancelledDuringAnUploadTheServerConfirmsInTime_theMessageCounts_andIsNotUploadedAgain`:
  the real worker, adapter and library over real sockets on the loopback address; by the plan's reading the
  scripted server sends its reply 500 ms after it has the text, and the test cancels while the upload waits. Two
  faults of BUG-049's build were applied to the complete change: no grace (`R-49-14`), and a closing thread that
  closes although the work has ended (`R-49-16`). **The plan names the limit of `R-49-14`:** the fault is caught
  only while the close comes before the server's reply, about half a second of room; on a machine that stalls
  there the test would pass under the fault. It was run once here and failed; one run does not say how often it
  would. `R-49-16` rests on no race (the test waits for the closing thread's end before it counts). Not
  reproduced: TLS, a real mail server, the real WorkManager, a device.
  **Probe command + raw output:** `inj R-49-14` (`evidence/R-49-14.txt`, line 123): `failed 0.162 s`, "what the
  backup left that was cancelled during its upload", `expected: watermark D+0; 1 recorded; on the server [0]`,
  `but was : watermark none; 0 recorded; on the server []`. `inj R-49-16` (`evidence/R-49-16.txt`, line 123):
  `failed 2.171 s`, "closes after a work that ended inside the grace", `expected: 0 by the closing thread`,
  `but was : 1 by the closing thread`. On the complete change: `passed 0.689 s` (`evidence/I4-suite.txt`) and
  `passed 0.703 s` (`evidence/I6-gate.txt`).

## Capabilities Inventory (modified code)

The story modifies existing code; it replaces none. Read for this inventory: the working tree's `git diff` of the
main files at the state `final` (every removed line is named below), and the plan's sections 2 to 4. Checked by the
blobs, which are the plan's, and by the suite on the complete change (`evidence/I4-suite.txt`).

| File | Capability of the code before | Status |
|------|-------------------------------|--------|
| `BackupWorker.kt`, the loop of `backupCursors` | the check for a cancellation at each row; the conversion; the upload through the seam `appendBatchAndUpdateWatermark`; the calendar entry of a stored call; `recordExaminedSms` for an SMS that converts to nothing; the progress after each row; the success with its counts; the `finally` that closes the folders | RETAINED (`BackupWorker.kt:408` to `:482`; the one removed line, the call of the seam, stands again inside the `try` at `:437`) |
| `BackupWorker.kt`, the seam `appendBatchAndUpdateWatermark` | its signature and its body (the folder, the upload, the write of watermark and record only after a normal return) | RETAINED, unchanged but for one line of its comment (`:567`); `BackupWorkerWatermarkTest`: `tests=6 failures=0 errors=0` in `evidence/I4-suite.txt` |
| `BackupWorker.kt`, the catches of `fetchAndBackupItems` and `doWork`, `handleAuthError` | a refused XOAUTH2 login leads to a second pass; a refused login is `auth_failed`; any other `MailException` asks for a retry, and in a cancelled run ends as a cancellation; every `MailException` of a second pass is `auth_error_after_refresh` | RETAINED for every failure but a refusal. **INTENTIONALLY changed for a refused message:** it no longer ends the pass (AC-1), a `MANUAL` run fails at once (AC-4 (a)), and in a second pass it ends as in a first (AC-4 (f); CNTR-MODERNIZATION-004 v8: "before v8 a refusal in a second pass was the failure `auth_error_after_refresh`") |
| `WorkerRetry.kt`, `retryOrGiveUp` | a retry below the cap, the failure `backoff_cap_exceeded` at the cap | RETAINED (`WorkerRetry.kt:29`, `:36`): without the third argument it returns what it returned; the two callers in `RestoreWorker.kt` and two of the three in `BackupWorker.kt` pass none. `BackupWorkerRetryCapTest` `tests=11` and `RestoreWorkerRetryCapTest` `tests=8`, each `failures=0 errors=0` in `evidence/I4-suite.txt` |
| `BackupCursors.java` | the iterator, the counts, the close | RETAINED; one accessor added (`:74`) |
| `DataTypePreferences.java` | the watermarks, the SMS record, `clearLastSyncData()` | RETAINED; `clearLastSyncData()` removes one key more for each kind (`:391`); 45 lines added, none removed |
| `K9MailTransport.java`, `appendMessages` | the translation of a refused login and of every other `MessagingException` to the port's types | RETAINED; one catch added before the general one (`:216`). **INTENTIONALLY changed:** a refused `APPEND` is now the subtype `MessageRefusedException` (AC-5), still a `MailException` |
| `MailTransport.java` | the port's operations | RETAINED: comment lines only (`8 5`) |
| `ImapFolder.java`, `appendMessages` | a final reply that is not `OK` throws, with the command and the reply in the message and the alert text | RETAINED (`:1199`): the same message; the alert text is now taken in the subtype's constructor (`NegativeImapResponseException.java:33`) |
| `NegativeImapResponseException.java` | the message, the alert text | RETAINED; the class is public and has the nested type (ruling 222 (3)) |
| `MainViewModel.kt`, the `FAILED` branch | the error state with `MailException("BackupWorker failed")` | RETAINED for every failure whose reason is not `message_refused` (`MainViewModel.kt:281` to `:283`); `FinishedRunScreenTest` `tests=9 failures=0 errors=0` in `evidence/I4-suite.txt`, and S4 |
| `StatusPreference.java`, the error branches | the login text, the permission text, the encryption warning, the general error | RETAINED; one branch added before the general one (`:425`) |
| `strings.xml` | every existing string | RETAINED: `2 0` |
| `ScriptedImapServer.kt` (test helper) | scripts, `[CLOSE]`, the recorded commands, the received and stored messages, the pause and the counters | RETAINED: the ten tests of `HungConnectionTest` and the fifteen of `RefusedAppendTest` passed at I2 and I4 |

No item is a REGRESSION by this reading.

**At the build's end (session 3).** The tree is the one this inventory was read on: every blob is that of the
state `final` (`evidence/I6-final.txt`, 24 lines `ok`), so the lines cited above stand. The end gate ran the whole
suite on it: `BackupWorkerWatermarkTest tests=6`, `BackupWorkerRetryCapTest tests=11`, `RestoreWorkerRetryCapTest
tests=8`, `FinishedRunScreenTest tests=9`, `HungConnectionTest tests=10`, `RefusedAppendTest tests=15`, each
`failures=0 errors=0 skipped=0` in `evidence/I6-gate.txt`. For the retained behaviours of the loop's surroundings
the injections of the earlier items were applied again and caught (runs 44 to 50): the write of watermark and
record only after a normal return (`R-51-5`), the cancellation at the two catches (`R-49-3`, `R-49-4`), the second
pass's transport and turn (`R-49-5`, `R-86-13`), the grace and the closing thread (`R-49-14`, `R-49-16`). The
inventory itself was not read a second time against the code in session 3.

## Contract Adherence

The story lists CNTR-MODERNIZATION-007 (v5), CNTR-MODERNIZATION-004 (v8) and CNTR-MODERNIZATION-006 (v1, amended
in place), as CR-025 left them (the blobs of start condition C2 in `evidence/I0-start.txt`). Line numbers are those
of the working tree at the state `final`. The contract verification gate held the contracts' sentences against the
planned code; this table cites where the names and shapes the contracts fix stand in the built code.

| Contract | Requirement | Code |
|----------|-------------|------|
| CNTR-MODERNIZATION-007 v5, the hierarchy | `mail.transport.MessageRefusedException`, a `MailException` | `MessageRefusedException.java:32` |
| CNTR-MODERNIZATION-007 v5, the translation table | `NegativeImapResponseException.RefusedAppend` is translated at one place, the adapter's `appendMessages` | `K9MailTransport.java:216` to `:219`; thrown at one place, `ImapFolder.java:1199`; the type, `NegativeImapResponseException.java:27` |
| CNTR-MODERNIZATION-007 v5, Rule 6, "The server's reason" | `getServerText()`; one filter; at most 200 UTF-16 units; the user name as decoded from the store's URI | `MessageRefusedException.java:52` (`getServerText`), `:70` (`textToShow`), `:35` and `:90` (`MAX_SHOWN = 200`); `K9MailTransport.java:501` (`userName()`), `:219` |
| CNTR-MODERNIZATION-004 v8, "What the run does" | only a refusal is caught at the upload; nothing in a cancelled run; the kind is noted and marked; its rows are passed over | `BackupWorker.kt:438` (the catch), `:439` (`rethrowIfCancelled`), `:492` to `:497` (`holdBack`; `markRefused` at `:494`), `:415` (the rows passed over) |
| CNTR-MODERNIZATION-004 v8, "The result" | the check for a cancellation; `MANUAL`: a failure, no retry; the others: a retry under INV-3, but a known refusal at attempt 0 fails at once | `BackupWorker.kt:471`, `:518` to `:533` (`endRefused`; the check at `:519`, `isNew` at `:526`, `retryOrGiveUp(…, data)` at `:532`); `WorkerRetry.kt:29`, `:36` |
| CNTR-MODERNIZATION-004 v8, the failure's data | `failure_reason` = `message_refused`; `refused_kinds`, the `DataType` names joined by commas; `refused_text`, absent without a text | `BackupWorker.kt:742`, `:744`, `:746` (the constants), `:540` to `:546` (`refusalData`) |
| CNTR-MODERNIZATION-004 v8, "The marks" | `backup_refused_SMS`, `backup_refused_MMS`, `backup_refused_CALLLOG`; written at a refusal; removed for the kinds a pass has gone through, and by Reset and the removal of the account; read once when the run begins its work | `DataTypePreferences.java:325` (the prefix), `:332` (`getRefused`), `:341` (`markRefused`), `:348` (`clearRefused`), `:391` (`clearLastSyncData`); `BackupWorker.kt:205` (the read), `:504` to `:507` (`passEnded`, called at `:326`, `:470`, `:647`), `:631` (`beginPass`) |
| CNTR-MODERNIZATION-004 v8, Rule 9 (BUG-057, AC-1) | the further check right before the upload | `BackupWorker.kt:435` (`transport.openFolder`), `:436` (the check) |
| CNTR-MODERNIZATION-006, "The error state of a refused backup" | `MainViewModel` emits `ERROR` with `service.exception.RefusedBackupException`, which carries the kinds and the text or null; fixed words; the general error text as its `errorResourceId()`; the status row makes the sentence | `MainViewModel.kt:255`, `:280` to `:287` (`failureOf`); `RefusedBackupException.java:19` to `:27`, `:30`; `StatusPreference.java:425` to `:428`, `:443`; `strings.xml:73`, `:74` |

No deviation from a contract was made, and none was needed. **The change record's code searches ran at I6**
(`evidence/I6-cr.txt`; the table in "I6 — End"): each of the fifteen searches has the count CR-025's close-out
asks for, the four numstat pairs are those of its Z-4, no file of another language has the new string, and no
file under "not touched" has a change. The lines the searches print are among the lines this table cites
(`K9MailTransport.java:216` and `:218`, `ImapFolder.java:1199`, `BackupWorker.kt:205`, `:435`, `:438`, `:505`,
`:532`, `:542` to `:544`, `:631`, `:742`, `:744`, `:746`, `DataTypePreferences.java:325`, `MainViewModel.kt:281`
to `:286`, `strings.xml:73` and `:74`). After the commit the orchestrator repeats the searches on the end commit
(the plan's I6); the developer ran them on the working tree only.

## Integration Path

- `ImapFolder.appendMessages` throws `NegativeImapResponseException.RefusedAppend`; `K9MailTransport.appendMessages`
  catches it and throws `MessageRefusedException` (the filter `MessageRefusedException.textToShow`, the user name
  from `BackupImapStoreDelegate.userName()`, the adapter's store).
- `BackupWorker.doWork` → `backUpAtItsTurn` (`attempt.begin`, `DataTypePreferences.getRefused`) → `backUp` →
  `fetchAndBackupItems` → `backupCursors`, whose catch calls `holdBack` (`BackupAttempt.refuse`,
  `DataTypePreferences.markRefused`) and whose end calls `passEnded` (`BackupAttempt.endPass`,
  `BackupCursors.queried`, `DataTypePreferences.clearRefused`) and `endRefused` (`refusalData`,
  `retryOrGiveUp` with the data). `handleAuthError` calls `attempt.beginPass` and, in its "nothing to back up"
  branch, `passEnded`.
- `DataTypePreferences.clearLastSyncData()`, which Reset and the removal of the account call, removes the marks.
- `MainViewModel.mapWorkInfoToBackupState` calls `failureOf` for a `FAILED` work, which makes the
  `RefusedBackupException`; `StatusPreference.stateChanged` shows it through `refusedDetails` and the two strings.
- `BackupWorker.attempt` is read by no production code yet: it is the record for story U-089 (IC-5), read by the
  tests W19 and `RefusedTestAttempt`.
- One signature changed: `retryOrGiveUp(tag, site, giveUpData: Data? = null)`. Its call sites: `BackupWorker.kt:168`,
  `:341`, `:532`, `RestoreWorker.kt:189`, `:264`; four pass two arguments and compile against the default.
- The main and the test sources compiled and the whole suite ran on this tree in the runs 3 and 5
  (`BUILD SUCCESSFUL`, `exit=0`). **The debug and the release build were assembled on the changed tree by the gate
  of I6** (run 51: its command names `:app:assembleDebug` and `:app:assembleRelease` and ended
  `BUILD SUCCESSFUL`, `exit=0`, `evidence/I6-gate.txt`); the debug APK it left was saved and hashed
  (`evidence/I6-final.txt`). The app was not started: no device, no emulator.

## Files for the Orchestrator's Commit

Nothing is staged or committed. The 24 files of "Files Modified" and "Files Created" (the list of the plan's
section 8, "Files": `evidence/I6-final.txt` has these 24 status lines and no other under the code folders);
`sdlc/artifacts/build/sprints/sprint-025/U-088/implementation-log.md`;
`sdlc/artifacts/build/sprints/sprint-025/U-088/evidence/tools/u088.py`; and, under
`sdlc/artifacts/build/sprints/sprint-025/U-088/evidence/`, the 69 files: `I0-{start,gate,coverage,missed}.txt`,
`I1-red.txt`, `I2-suite.txt`, `I2-suite-{coverage,missed,newmissed}.txt`, `I3-b57red.txt`, `I4-suite.txt`,
`I4-suite-{coverage,missed,newmissed}.txt`, `pristine.txt`, `M-1.txt` to `M-36.txt` (`M-14.txt` is the run that
does not match; it is evidence of the stop and of run 19's failure of A_SAME), `M-14-a2.txt`, `MB-1.txt`,
`S2-check.txt`, `S2b-check.txt`, `S3-check.txt`, the seven `R-….txt` (`R-51-5`, `R-49-3`, `R-49-4`, `R-49-5`,
`R-86-13`, `R-49-14`, `R-49-16`), `I6-gate.txt`, `I6-gate-{coverage,missed,newmissed}.txt`, `I6-cr.txt`,
`I6-final.txt`. That is the plan's list. No step was repeated: no file with `-r2` exists. `u088.py` is the file of
Amendment A2 (blob `4b7d489be9cc7253c5c8af7facc7c0f2c3388517`). Not the developer's, and not touched: the story's
record and its row in `sprint-plan.md`, `sdlc/.skill-context.json`.

**For AC-11, after the commit (the orchestrator's; the plan's I6):** `git diff --name-only <start> <end>` for
`app/src/main` and `k9mail-vendored`, and for the folders and files that must print nothing; the code searches of
`evidence/I6-cr.txt` again with `<end>`; the test count at `<end>`. The developer's figures are those of the
working tree: 14 changed or new paths under `app/src/main` and `k9mail-vendored` (`evidence/I6-cr.txt`, under
`--- changed`), nothing under "not touched", `1116` at `START` and `1164` at the end.

## Not Run, Not Checked (session 3, and the build as a whole)

**Not run by this build, in any session:**

- **Nothing on a device or an emulator.** The app was not installed and not started. The debug APK was assembled,
  copied and hashed, and nothing else: it was not opened and not inspected. The release APK was assembled by the
  gate and neither saved nor hashed. The device step of the plan's section 10 (a regression check only) is the
  orchestrator's, after the reviews.
- **Nothing on TLS.** Every test with sockets speaks to the scripted server on the loopback address, unencrypted,
  with a login by `LOGIN`.
- **Nothing against a real mail server.** No refusal by a real server was seen: not what it writes, not in which
  character set. The refusal itself cannot be shown on a device either (AC-12).
- **Nothing under the real WorkManager:** the worker tests use WorkManager's test library or call the worker
  directly; the screen tests run under Robolectric.
- Everything in list 3 of "The Three Lists".
- No lint task was called by name. (The raw log of the end gate, in the work folder and in no evidence file, shows
  the release build's own `lintVital` tasks; a full lint was not run.)

**Guards that were seen failing only now** (session 3, the last session; "The Three Lists", list 2): **W14** under
M-34 (run 40), **X9** under M-30 (run 36), **X10** under M-35 (run 41), **S4** under M-31 (run 37). From I1 to run
35 these four had only passed. Each was seen failing once, in one run. Beside them, first seen failing under an
injection in session 3 (red at I1 before): X1, X6, X7 and the five type tests of `RefusedAppendTest`, all under
M-33; and C1 under MB-1 (red at I3 before).

**Not checked in session 3:**

- **Every injection and run-again ran once.** That a set matches a second time is not known; no run was repeated.
  **`R-49-14` rests on a race** (about half a second of room, by the plan): it failed as required in its one run,
  after `0.162 s`; how often it would fail on this machine was not measured.
- **The expected sets of M-30 to M-36, MB-1 and the seven runs again were not derived again** by the developer:
  they are the plan's, and each run matched. That a set which matches is also the right set for its fault is the
  plan's and the plan review's derivation.
- **The tests that passed** were judged by the tool (`ok  passed`); their output was not read. Of the failing
  tests the first lines of the text were read as the tool prints them (six at the most). The raw result files and
  the error streams of the sixteen runs were not read.
- **The code searches of I6 and the test count ran on the working tree,** not on a commit: there is no end commit.
  AC-11's `git diff --name-only <start> <end>` was not run.
- **The coverage floors** were verified by Gradle's task inside the successful gate; the task's own output was not
  read. Where the two further covered lines of package `service` are (158 missed, the plan states 160) is still
  in no evidence file.
- **Compiler and build warnings:** the raw log of the end gate was searched on the screen for a warning that names
  a changed or new file; none was found. The other warnings of that log were not judged, and none is in an
  evidence file.
- **Git's warning about line ends** (six files, `evidence/I6-final.txt`) was not looked into; no file's line ends
  were looked at.
- The domain's approved corpus, the contracts, the main files and the test files were not read again in this
  session, and the capabilities inventory and the contract table were not held against the code a second time
  (the tree has the blobs it had). Read were: the plan's head with Amendments A1 and A2; of section 6 the
  injections' table, "Run again", "M-14 under Amendment A2", "The runs not yet run" and "What each run must
  print"; sections 7, 8 and 9; the tool's functions and `main` (not its tables); rulings 224 to 227 in the story's
  notes and its AC-11; this log in full; the log's template and the completion report's standard. The framework's
  live-verification checklist was not read again.
- No probe outside the app was run (the plan's probes 1 to 3 are its author's).

## Not Run, Not Checked (session 2, second part)

- **Session 3's runs** (36 to 51): the check `S3-check`, M-30 to M-36, MB-1, the seven runs again, the end gate I6
  with its coverage, the change record's code searches and the APK. Not this part's.
- **No whole-suite run, no coverage, no gate, no `:app:assembleDebug` or release build:** none is planned for
  session 2. The whole suite last ran on the complete change in run 5 (session 1). Each run of this part executed
  the five classes of its injection only (62 tests).
- **Why X4 failed under M-14 in run 20, and X5 in run 19:** not looked into. The raw result files of run 20 were
  not read and not copied; the next Gradle run removed them. The mechanism that Amendment A2 describes (four
  writes, the server's thread that ends at the empty line, the I/O error) is the plan's reading and its probe; this
  build ran no probe for it. The judge's counts of the server's exception (7, 9, 10, 0, 0) are stated as the tool
  printed them; the error streams themselves were not read.
- **The tests that passed** in the sixteen runs were judged by the tool (`ok  passed`, `may passed`); their output
  was not read. Of the failing tests the first lines of the text were read as the tool prints them (six at the
  most); the tool compares them with the plan's pieces.
- **The expected sets of M-15 to M-29 were not derived again** by the developer: they are the plan's, and each run
  matched. That a set which matches is also the right set for its fault is the plan's and the plan review's
  derivation.
- **The tool's new text was not read line by line** but for its judge, the table `MAY`, `SIGN` and `main`; it is
  the plan's text, checked by its blob.
- The domain's approved corpus, the contracts, the main files and the new test files were not read again in this
  part. Read were: the plan's head with Amendments A1 and A2, of section 6 the injections' table, "M-14 under
  Amendment A2", "The runs not yet run" and "What each run must print", sections 7, 8 and 9; the tool's section
  from `MAY` to its end; rulings 225 to 227 in the story's notes; this log in full.
- Nothing on a device or an emulator; no lint.

## Not Run, Not Checked (session 2, first part; as written at its stop)

- **The injections M-15 to M-29:** the part stopped at M-14. (They ran in the second part.)
- **A second run of M-14:** row D4 has no repeat. Whether X5 fails under M-14 every time was not known. (Run 20
  has since shown that it does not: X5 passed there.)
- **Why X5 failed under M-14:** read as far as "I5, Session 2, First Part" says, and not established. No test, no
  code and no line of the tool was changed or run to find out.
- The 60 tests that passed under M-14 were judged by the tool (`ok  passed`); their texts were not read.
- The domain's approved corpus, the contracts and the new files were not read again in that part. Read were:
  the plan (its head, Amendment A1, of section 6 the injections' tables, sections 7, 8 and 9), this log, the tool's
  functions and its entries for M-14, and, after the stop, X5 in `RefusalTextTest.kt`, the loop of `appendMessages`
  in `ImapFolder.java` and line 101 of `ScriptedImapServer.kt`.
- No whole-suite run, no coverage, no gate: none is planned for session 2.

## Not Run, Not Checked (session 1)

- The injections M-13 to M-36, MB-1 and the seven runs again (sessions 2 and 3); the end gate I6 with
  `:app:jacocoTestCoverageVerification`, the release build, the change record's code searches and the APK's hash.
  The coverage floors were verified by Gradle at I0 only (the gate); the runs 3 and 5 wrote the report and did not
  run the verification task.
- Lint.
- Nothing on a device or an emulator, on TLS or against a real mail server.
- The approved corpus of the domain was not read in full in this session: read were the plan (the head, sections 1
  to 4, 6 to 9, 11 to 14, and of section 5 the tool's tables and functions), the story's rulings 221 to 225, and of
  the three contracts the passages on the refusal (CNTR-MODERNIZATION-004, Error Handling, "A message the mail
  server refuses"; CNTR-MODERNIZATION-006, "The error state of a refused backup"; CNTR-MODERNIZATION-007, Rule 6
  with "The server's reason"). The new files F-1 to F-8 were not read line by line in the plan's section 5; they
  were written by the tool and checked by their blobs. Of the changed main files the working tree's diff was read.
- Where the two further covered lines of package `service` are (see I2).
- Why Git warns about the line ends of six files; no file's line ends were looked at.

## Notes

- The build was done by the plan's tool only. No file under `app` or `k9mail-vendored` was edited by hand, no
  expected value, wait or limit was changed, and no test was adjusted.
- Block 7.0 of the plan opened every shell call that ran a step. Step I0 was run in two calls (the start checks,
  then the gate), so that the start conditions were seen before the first Gradle run. From I2 on, what the steps'
  helpers print was also written to a file in the work folder and shown without the lines `ok  passed` and the blob
  lines; the commands of the steps are the plan's, word for word.
- The rows of the runs 6 to 17 in "The Gradle Runs" were written by a small helper of this session that copies the
  lines `BUILD`, `exit=`, `APPLIED`, `RESTORED`, `restore-exit=`, `RESULT` and `judge-exit=` from the run's evidence
  file. It writes this log only.
- No Gradle run was moved to the background, none reached the tool's limit of 600000 ms, and each ran alone.
- No commit, no `git add`, no `git stash`, `reset`, `checkout` or `restore`. No process was stopped.
- **Session 2:** block 7.0 of the plan opened each of the three calls that ran a step (the check, `inj M-13`,
  `inj M-14`); the commands are the plan's, word for word. What `inj` prints was also written to a file in the work
  folder and shown without the lines `ok  passed` and the blob lines, as in session 1. The code changed only inside
  `inj`. Both Gradle runs ran in the foreground, alone, and far below the tool's limit. The rows of the runs 18 and
  19 were written by hand from the evidence files' lines. After the stop the raw result files of the run of M-14
  were copied to the work folder, outside the repository. Git's warning about line ends was not seen in session 2
  (its steps call no `git diff`).
- **Session 2, second part:** block 7.0 of the plan, taken from the plan's text by a script and kept in a file
  outside the repository with the work folder's name filled in, opened each of the seventeen calls that ran a step
  (the tool's replacement with the check, then sixteen calls of `inj`); the commands are the plan's, word for word.
  For the runs 21 to 35 a wrapper outside the repository opened with that block, refused to start if files of the
  run's name existed already or a daemon was `BUSY` (neither happened), and called `inj M-n` once. What `inj`
  prints was also written to a file in the work folder and shown without the lines `ok  passed` and the blob
  lines, and from run 23 on with three lines of each failure's text in place of six; the evidence files hold all of
  it. The code changed only inside `inj`. The sixteen Gradle runs ran in the foreground, one at a time, none in the
  background, the longest `1m 17s`. `MSYS_NO_PATHCONV` was not set. The rows of the runs 20 to 35 in "The Gradle
  Runs" and in the tables of the second part were printed from the evidence files' lines by a small helper outside
  the repository and written into this log by hand. Before the check and after run 35 the Git blobs of the first
  run's five files (`evidence/M-14.txt` and four in the work folder) were the same. No commit, no `git add`, no
  `git stash`, `reset`, `checkout` or `restore`; no process was stopped; no Gradle daemon was left running.
- **Session 3:** block 7.0 of the plan, in the file outside the repository that session 2 kept (compared again
  with the plan's text before the first call: it differs in the one line that names the work folder), opened each
  of the eighteen calls that ran a step: the check, fifteen calls of `inj` through session 2's wrapper (which
  refuses to start if files of the run's name exist or a daemon is `BUSY`; neither happened), the end gate, and the
  block that follows it, which a script took from the plan's text. The commands are the plan's, word for word.
  What the helpers print was also written to a file in the work folder and shown without the lines `ok  passed`
  and the blob lines; the evidence files hold all of it. The code changed only inside `inj`; after each call the
  tool's restore check was `ok`. The sixteen Gradle runs ran in the foreground, one at a time, none in the
  background; the longest is the end gate. `MSYS_NO_PATHCONV` was not set; no `--refresh-dependencies`, no
  `--write-verification-metadata`. The programs `diff` and `cmp` were not used (two comparisons by
  `git diff --no-index`). The rows of the runs 36 to 51 and the tables of session 3 were printed from the evidence
  files' lines by a small helper outside the repository and written into this log by hand. No commit, no
  `git add`, no `git stash`, `reset`, `checkout` or `restore`; no process was stopped; no Gradle daemon was left
  running. No file under `app` or `k9mail-vendored` was edited by hand, and no test, wait, limit, expected set or
  line of the tool was changed.

## Privacy Scan

The scan of the plan's section 8 was run on this log and on the evidence folder (without its tools folder) at the end of session 1, after this log was written. Its first search (an e-mail address, a user-profile path, the application-data folder's name) found no line: `scan-exit=1`. The two counts that show that the scan's form reads the log and the evidence were above 0, and the tools folder holds `u088.py` only. The scan prints to the screen; its output is in no evidence file. The evidence files `I0-start.txt`, `I0-gate.txt`, `I1-red.txt`, `I2-suite.txt`, `I3-b57red.txt`, `I4-suite.txt`, `pristine.txt` and `M-1.txt` to `M-12.txt` were written through `sanitize.py`, which refused none of them. The work folder is named in no file of the repository.

**Session 2:** the same scan was run again on this log and on the evidence folder (without its tools folder) at the end of session 2, after the log's entries of that session were written. Its first search found no line: `scan-exit=1`. The two counts were above 0, and the tools folder holds `u088.py` only. The scan prints to the screen; its output is in no evidence file. The three evidence files of session 2 (`S2-check.txt`, `M-13.txt`, `M-14.txt`) were written through `sanitize.py`, which refused none of them (`san-exit=0` each time, on the screen). `evidence/M-14.txt` and this log hold message ids of the tests' form `<…@test>`, which the scan's first search does not take for an address.

**Session 2, second part:** the same scan was run again on this log and on the evidence folder (without its tools folder) at the end of the part, after the log's entries of the part were written. Its first search found no line: `scan-exit=1`. The two counts were above 0, and the tools folder holds `u088.py` only. A further search of the same files for the user's name, the host's name and the work folder's name found no file. The scan prints to the screen; its output is in no evidence file. The seventeen evidence files of the part (`S2b-check.txt`, `M-14-a2.txt`, `M-15.txt` to `M-29.txt`) were written through `sanitize.py`, which refused none of them (`san-exit=0` each time, on the screen). `evidence/M-14-a2.txt` holds message ids of the tests' form `<…@test>`, as `evidence/M-14.txt` does. The work folder, the file with block 7.0 and the session's helpers are outside the repository and are named in no file of it.

**Session 3 (the build's end):** the scan of the plan's section 8 was run on this log and on the evidence folder (without its tools folder) at the end of the session, after the log's entries of the session were written. Its first search (an e-mail address, a user-profile path, the application-data folder's name) found no line: `scan-exit=1`. The two counts that show that the scan's form reads the log and the evidence were above 0, and the tools folder holds `u088.py` only. A further search of the same files for the user's name, the host's name, the work folder's name and the names of the folders above it found no file. The scan prints to the screen; its output is in no evidence file. The 19 evidence files of the session that pass through `sanitize.py` (`S3-check.txt`, `M-30.txt` to `M-36.txt`, `MB-1.txt`, the seven `R-….txt`, `I6-gate.txt`, `I6-cr.txt`, `I6-final.txt`) were written through it, and it refused none of them (`san-exit=0` each time, on the screen); the three coverage files of I6 are written by the coverage helpers, as at I0, I2 and I4. The work folder, the file with block 7.0, the saved APK and the session's helpers are outside the repository and are named in no file of it. No row D10.

## Phase Completion Report
---
story_id: "U-088"
phase: "implementation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-088/implementation-log.md"
story_status: "in-progress"
current_build_phase: "code-review"
files_changed:
  - "app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt"
  - "app/src/main/java/com/zegoggles/smssync/activity/StatusPreference.java"
  - "app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java"
  - "app/src/main/java/com/zegoggles/smssync/mail/transport/MailTransport.java"
  - "app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java"
  - "app/src/main/java/com/zegoggles/smssync/service/BackupCursors.java"
  - "app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt"
  - "app/src/main/java/com/zegoggles/smssync/service/WorkerRetry.kt"
  - "app/src/main/res/values/strings.xml"
  - "app/src/test/java/com/zegoggles/smssync/mail/transport/HungConnectionTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/mail/transport/RefusedAppendTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/mail/transport/ScriptedImapServer.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsBackupTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsRegressionTest.kt"
  - "k9mail-vendored/NOTICE"
  - "k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java"
  - "k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/NegativeImapResponseException.java"
  - "app/src/main/java/com/zegoggles/smssync/mail/transport/MessageRefusedException.java"
  - "app/src/main/java/com/zegoggles/smssync/service/exception/RefusedBackupException.java"
  - "app/src/test/java/com/zegoggles/smssync/activity/RefusedBackupScreenTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/mail/transport/RefusalTextTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/mail/transport/RefusedKindsTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/CancelBeforeUploadTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/RefusedBackupResultTest.kt"
tests_run: 1164
tests_passed: 1162
errors: []
notes: "Session 3 of 3, the last (plan blob f52a9a5e with Amendments A1 and A2, tool blob 4b7d489b, HEAD 73bce2b8, START 9129eeda). It ran as planned, to run 51, and the build is complete. The check S3-check: as expected. Runs 36 to 43, M-30 to M-36 and MB-1: eight times matches. Runs 44 to 50, the seven runs again (R-51-5, R-49-3, R-49-4, R-49-5, R-86-13, R-49-14, R-49-16): seven times matches; R-49-14, which rests on a race, failed as required in its one run. Run 51, the end gate I6: BUILD SUCCESSFUL, exit=0, files=118 tests=1164 failures=0 errors=0 skipped=2; RESULT run=FINAL cases=102 expected-failures=0 matches; the known timing fault did not occur; coverage as at I4 (service 1603 of 1761: 158 missed where the plan states 160, fewer is no stop); RESULT newmissed none beyond the expected; the fifteen code searches of CR-025's close-out with the stated counts; the four pairs 3 2, 43 1, 19 3, 8 5; 1116 test annotations at START and 1164 at the end (48 added, none removed); the debug APK's SHA-256 begins 61527c9a1223. No repeat in any session, no row of the decision table fired in session 3, nothing was adjusted. In the whole build one row fired: D4 at run 19 (M-14 judged by the set of A1; ruling 226: the expected set was wrong; Amendment A2). Seen and judged no row in session 3: Git's line-end warnings in I6-final.txt (six files, as at I1, I2, I4); the order of the four pairs is Git's. Four guards were seen failing only in this last session: W14 (M-34), X9 (M-30), X10 (M-35), S4 (M-31). The tree is at the state final; nothing is staged or committed; no Gradle daemon runs. tests_run and tests_passed are those of the end gate (1164 tests, 2 skipped). Not run: anything on a device or an emulator, on TLS or against a real mail server; the code searches and the count ran on the working tree, not on a commit."
---
