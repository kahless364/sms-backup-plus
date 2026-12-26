---
artifact_type: implementation-log
story_id: "U-089"
verdict: "PASS"                        # the build is complete: 46 runs in three sessions, each as planned
agent: "Developer"
timestamp: "2026-12-26T20:17:36Z"
files_changed: 4
files_created: 5
tests_added: 56
tests_passing: 1218
---

# Implementation Log: U-089

## Hand-Over (kept current; read this first)

<!-- HANDOVER -->
- **The build is complete:** 46 Gradle runs in three sessions, I0 to I3, the injections M-1 to M-41 and the end gate I6,
  each with the verdict the plan expects. No repeat; no row of the decision table fired. One figure differs from the
  plan's and is no stop by row D8: `service` misses 157 lines at I3 and I6, not 158.
- **The tree is at the state `final`,** the complete change (`evidence/I6-final.txt`). Nothing is committed or staged; HEAD
  is `START`.
- **Next, the orchestrator's:** one run of `:app:lintDebug` (ruling 231 (8)), the reviews, the device step, the commit, and
  CR-026's close-out. What was not run stands at the end of this log.
<!-- /HANDOVER -->
- **The plan** is `sdlc/artifacts/build/sprints/sprint-025/U-089/plan.md`, blob
  `3ac30960ba5c8e5cc4bab5d8792af00ecd52932a` (Amendments A1 and A2).
- **`START` = `b0105ea6dc05be80f658d7e403f6844f26378774`** (`evidence/I0-start.txt`).
- **The tool** `evidence/tools/u089.py`, blob `ef85fc3dedbd639e7f1112ac4ba5ce7e90a4d7d0`
  (`evidence/I0-start.txt`), taken out of the plan's text by the command of I0. It alone writes the code and the tests.
- **Baseline for new missed lines:** `BASE=I0` (I0 was not repeated).
- Raw logs, the pristine copies and block 7.0 with the work folder's path lie in the folder that the brief names,
  outside the repository; it is not named here.

## I0 — Start (run 1)

`evidence/I0-start.txt`, every line as expected: `START`; nothing before `porcelain-end`; `ancestor-exit=0` twice;
nothing before `changed-since-code`; CR-026 `status: implemented`; the four documents' blobs of start condition C3
(`3ebbbe87…`, `dc4d4fa2…`, `dfd37397…`, `a89a49cf…`); `1` (the version line says v9); nothing before
`documents-end`; the tool's blob; nine lines `ok`, five of them `absent`, `state-exit=0`; the five stories
`status: done`; WorkManager `2.9.1`; `1164` tests; "No Gradle daemons are running."

`evidence/I0-gate.txt`: `BUILD SUCCESSFUL in 1m 33s`, `exit=0`, `refusal=none`, `lock=none`,
`files=118 tests=1164 failures=0 errors=0 skipped=2`. The tool's `known` printed `failed tests: 0` (on the screen).

Coverage (`evidence/I0-missed.txt`; all packages in `evidence/I0-coverage.txt`):

```
PACKAGE com.zegoggles.smssync covered=22 of 29
PACKAGE com.zegoggles.smssync.preferences covered=508 of 601
PACKAGE com.zegoggles.smssync.service covered=1603 of 1761
FILE BackupWorker.kt lines=262 missed=5
FILE BackupFailureNotice.kt not in the report
FILE DataTypePreferences.java lines=163 missed=9
FILE App.java lines=20 missed=6
```

## I1 — Red (run 2)

The tool wrote the four test files (`tests-exit=0`) and the version that does nothing (`stub-exit=0`), only `ok`; the
numstat pairs `86 0` (`DataTypePreferences.java`), `7 0` (`BackupWorker.kt`), `4 0` (`strings.xml`).
`evidence/I1-red.txt`: `BUILD FAILED in 1m 14s`, `exit=1`, `refusal=none`, `lock=none`,
`files=3 tests=56 failures=45 errors=0 skipped=0`; **`RESULT run=RED cases=56 expected-failures=45 matches`**,
`judge-exit=0`. The 45 red tests failed at the line and with the value the tool holds; the 11 guards (C1, C9, C10,
C22, C23, C25 to C29, A2) passed.

## I2 — The first part: the rule and its store (run 3)

`rule-exit=0`, only `ok`; the numstat pairs `4 0` (`App.java`), `90 0` (`DataTypePreferences.java`), `31 7`
(`BackupWorker.kt`), `4 0` (`strings.xml`). `evidence/I2-rule.txt`: `BUILD FAILED in 1m 13s`, `exit=1`,
`refusal=none`, `lock=none`, `files=3 tests=56 failures=17 errors=0 skipped=0`;
**`RESULT run=RULE cases=56 expected-failures=17 matches`**, `judge-exit=0`. All 36 tests of C, both of A, and N9
passed; the other 17 of N failed as the tool holds, N16 and N17 with the mock's exceptions
(`java.lang.SecurityException: posting is refused in this test`,
`java.lang.IllegalStateException: posting fails in this test`).

## I3 — The second part, and the whole suite on the complete change, before any injection (run 4)

`notification-exit=0`, only `ok`; the numstat pairs "after T" (`4 0`, `90 0`, `31 7`, `4 0`).
`evidence/I3-suite.txt`: `BUILD SUCCESSFUL in 1m 53s`, `exit=0`, `refusal=none`, `lock=none`,
**`files=121 tests=1220 failures=0 errors=0 skipped=2`**; **`RESULT run=FINAL cases=56 expected-failures=0 matches`**,
`judge-exit=0`. No existing test was edited and none failed (AC-9, for this run).

Coverage (`evidence/I3-suite-missed.txt`; all packages in `evidence/I3-suite-coverage.txt`):

```
PACKAGE com.zegoggles.smssync covered=22 of 29
PACKAGE com.zegoggles.smssync.preferences covered=533 of 626
PACKAGE com.zegoggles.smssync.service covered=1688 of 1845
FILE BackupWorker.kt lines=268 missed=5
FILE BackupFailureNotice.kt lines=78 missed=0
FILE DataTypePreferences.java lines=188 missed=9
FILE App.java lines=20 missed=6
```

**One difference from the plan's figures, no stop by row D8 ("fewer missed lines"):** `service` has 1688 of 1845, 157
missed; the plan states 1687 and 158. The total is the plan's. The four files of this story miss what they missed at I0
(`evidence/I0-missed.txt`), so the one line more stands in another file of the package. Which one was not looked for:
the report of I0 is replaced by each later run, and the evidence keeps the package's figure only.

`evidence/I3-suite-newmissed.txt`: `RESULT newmissed none beyond the expected`, `newmissed-exit=0`.
`evidence/pristine.txt`: nine lines `ok` for the tree, four for the copies, `pristine-exit=0`.

## I4 — Injections M-1 to M-13 (runs 5 to 17)

One at a time on the complete change: injected, run against the three new classes, restored, in one call each. In each
file: only `ok`, `APPLIED M-n`, `RESTORED`, `restore-exit=0`, `exit=1`, `refusal=none`, `lock=none`, `judge-exit=0`.

- `evidence/M-1.txt`: `RESULT run=M-1 cases=56 expected-failures=10 matches`
- `evidence/M-2.txt`: `RESULT run=M-2 cases=56 expected-failures=1 matches`
- `evidence/M-3.txt`: `RESULT run=M-3 cases=56 expected-failures=31 matches`
- `evidence/M-4.txt`: `RESULT run=M-4 cases=56 expected-failures=2 matches`
- `evidence/M-5.txt`: `RESULT run=M-5 cases=56 expected-failures=2 matches`
- `evidence/M-6.txt`: `RESULT run=M-6 cases=56 expected-failures=6 matches`
- `evidence/M-7.txt`: `RESULT run=M-7 cases=56 expected-failures=5 matches`
- `evidence/M-8.txt`: `RESULT run=M-8 cases=56 expected-failures=1 matches`
- `evidence/M-9.txt`: `RESULT run=M-9 cases=56 expected-failures=1 matches`
- `evidence/M-10.txt`: `RESULT run=M-10 cases=56 expected-failures=2 matches`
- `evidence/M-11.txt`: `RESULT run=M-11 cases=56 expected-failures=5 matches`
- `evidence/M-12.txt`: `RESULT run=M-12 cases=56 expected-failures=1 matches`
- `evidence/M-13.txt`: `RESULT run=M-13 cases=56 expected-failures=2 matches`

M-12 is in the form the design allows (ruling 231 (4)): the broad catch's failure is carried past the place, and
`doWork` returns the same result.

## S2-check — The start of session 2 (no Gradle build)

`evidence/S2-check.txt`, every line as expected: HEAD is `START`; the 9 paths of the plan's section 8 under `app` and
nothing else; the tool's blob; nine lines `ok`, `state-exit=0`; thirteen `matches` (M-1 to M-13); "No Gradle daemons are
running."

## I4 — Injections M-14 to M-30 (runs 18 to 34)

As in session 1: one at a time on the complete change, each injected, run against the three new classes and restored in
one call; in each file only `ok`, `APPLIED M-n`, `RESTORED`, `restore-exit=0`, `exit=1`, `refusal=none`, `lock=none`,
`judge-exit=0`. In brackets the tests that failed.

- `evidence/M-14.txt`: `RESULT run=M-14 cases=56 expected-failures=2 matches` (C23, C24)
- `evidence/M-15.txt`: `RESULT run=M-15 cases=56 expected-failures=4 matches` (C30, C31, C32, C33)
- `evidence/M-16.txt`: `RESULT run=M-16 cases=56 expected-failures=2 matches` (C34, C35)
- `evidence/M-17.txt`: `RESULT run=M-17 cases=56 expected-failures=1 matches` (A1)
- `evidence/M-18.txt`: `RESULT run=M-18 cases=56 expected-failures=4 matches` (N1, N2, N3, N5)
- `evidence/M-19.txt`: `RESULT run=M-19 cases=56 expected-failures=1 matches` (N10)
- `evidence/M-20.txt`: `RESULT run=M-20 cases=56 expected-failures=4 matches` (N13, N14, N15, N18)
- `evidence/M-21.txt`: `RESULT run=M-21 cases=56 expected-failures=1 matches` (N17)
- `evidence/M-22.txt`: `RESULT run=M-22 cases=56 expected-failures=1 matches` (C28)
- `evidence/M-23.txt`: `RESULT run=M-23 cases=56 expected-failures=2 matches` (C14, C16)
- `evidence/M-24.txt`: `RESULT run=M-24 cases=56 expected-failures=2 matches` (C36, N8)
- `evidence/M-25.txt`: `RESULT run=M-25 cases=56 expected-failures=3 matches` (N2, N3, N4)
- `evidence/M-26.txt`: `RESULT run=M-26 cases=56 expected-failures=1 matches` (N12)
- `evidence/M-27.txt`: `RESULT run=M-27 cases=56 expected-failures=1 matches` (N11)
- `evidence/M-28.txt`: `RESULT run=M-28 cases=56 expected-failures=2 matches` (C15, C25)
- `evidence/M-29.txt`: `RESULT run=M-29 cases=56 expected-failures=5 matches` (C6, C30, C31, C32, C33)
- `evidence/M-30.txt`: `RESULT run=M-30 cases=56 expected-failures=1 matches` (C29)

M-26 matched with the tests compiled again after the injection, on which its set rests (the plan's section 6): in the raw
log of that run the task `:app:compileDebugUnitTestKotlin` was executed, not `UP-TO-DATE`. The raw log is outside the
repository; no evidence file holds that line. That A1 passed in `evidence/M-26.txt` agrees with it.

## S3-check — The start of session 3 (no Gradle build)

`evidence/S3-check.txt`, every line as expected: HEAD is `START`; the 9 paths of the plan's section 8 under `app` and
nothing else; the tool's blob; nine lines `ok`, `state-exit=0`; thirty `matches` (M-1 to M-30); "No Gradle daemons are
running."

## I4 — Injections M-31 to M-41 (runs 35 to 45)

As in sessions 1 and 2: one at a time on the complete change, each injected, run against the three new classes and
restored in one call; in each file only `ok`, `APPLIED M-n`, `RESTORED`, `restore-exit=0`, `exit=1`, `refusal=none`,
`lock=none`, `judge-exit=0`. In brackets the tests that failed.

- `evidence/M-31.txt`: `RESULT run=M-31 cases=56 expected-failures=5 matches` (N1, N2, N3, N5, N6)
- `evidence/M-32.txt`: `RESULT run=M-32 cases=56 expected-failures=1 matches` (N4)
- `evidence/M-33.txt`: `RESULT run=M-33 cases=56 expected-failures=1 matches` (N15)
- `evidence/M-34.txt`: `RESULT run=M-34 cases=56 expected-failures=1 matches` (C22)
- `evidence/M-35.txt`: `RESULT run=M-35 cases=56 expected-failures=2 matches` (C30, C33)
- `evidence/M-36.txt`: `RESULT run=M-36 cases=56 expected-failures=1 matches` (A2)
- `evidence/M-37.txt`: `RESULT run=M-37 cases=56 expected-failures=1 matches` (N7)
- `evidence/M-38.txt`: `RESULT run=M-38 cases=56 expected-failures=4 matches` (N1, N2, N3, N9)
- `evidence/M-39.txt`: `RESULT run=M-39 cases=56 expected-failures=1 matches` (N11)
- `evidence/M-40.txt`: `RESULT run=M-40 cases=56 expected-failures=1 matches` (N16)
- `evidence/M-41.txt`: `RESULT run=M-41 cases=56 expected-failures=1 matches` (N12)

M-41 is the injection of Amendment A1 for "alert once": N12 alone failed, with `alertsOnce=false` in the value found.

## I6 — The end gate and what it writes (run 46)

`evidence/I6-gate.txt`: `BUILD SUCCESSFUL in 2m 29s`, `exit=0`, `refusal=none`, `lock=none`,
**`files=121 tests=1220 failures=0 errors=0 skipped=2`**, **`RESULT run=FINAL cases=56 expected-failures=0 matches`**,
`judge-exit=0`. No repeat. The gate's command has the debug and the release build and the coverage floors
(`:app:jacocoTestCoverageVerification`) beside the suite.

Coverage (`evidence/I6-gate-missed.txt`; all packages in `evidence/I6-gate-coverage.txt`), each line as at I3:

```
PACKAGE com.zegoggles.smssync covered=22 of 29
PACKAGE com.zegoggles.smssync.preferences covered=533 of 626
PACKAGE com.zegoggles.smssync.service covered=1688 of 1845
FILE BackupWorker.kt lines=268 missed=5
FILE BackupFailureNotice.kt lines=78 missed=0
FILE DataTypePreferences.java lines=188 missed=9
FILE App.java lines=20 missed=6
```

`service` misses 157 lines, where the plan states 158: the same difference as at I3, and no stop by row D8.
`evidence/I6-gate-newmissed.txt`: `RESULT newmissed none beyond the expected`, `newmissed-exit=0`.

`evidence/I6-cr.txt`, the eighteen searches of CR-026's close-out table, each with its expected `lines=`:

| # | Text | Expected | Found |
|---|------|----------|-------|
| 1 | `BackupFailureNotice(` | 3 | 3 |
| 2 | `.attemptEnded(` | 1 | 1 |
| 3 | `autoBackupSwitchedOff(` | 2 | 2 |
| 4 | `resultOf(` | 2 | 2 |
| 5 | `result == Result.retry()` | 1 | 1 |
| 6 | `currentCoroutineContext().isActive` | 1 | 1 |
| 7 | `.notify(` | 1 | 1 |
| 8 | `NOTIFICATION_ID = 3` | 1 | 1 |
| 9 to 11 | the three texts of the stored keys | 1 each | 1 each |
| 12 | `notification_auto_backup_failing_` in `res` | 4 | 4 |
| 13 | `R.string.notification_auto_backup_failing_` | 4 | 4 |
| 14 | `currentTimeMillis` | 4 | 4 |
| 15 | `isBackground()` | 1 | 1 |
| 16 | `isNotificationEnabled` | 1 | 1 |
| 17 | `fun broadcastFailure_isNotCounted`; `fun completeBroadcastBackup_…` | 1 each | 1 each |
| 18 | `.setOnlyAlertOnce(true)` | 1 | 1 |

Nothing under `--- other languages` and nothing under `--- not touched`; `--- count`: 36, 18, 2 and 0; `--- changed`: the
9 paths of the plan's section 8.

`evidence/mutation-log.md`: 41 lines with `matches`, one for each injection, each with `APPLIED`, `RESTORED` and
`restore-exit=0`.

`evidence/I6-final.txt`: the SHA-256 of the saved debug APK,
`33e63189d47e0fbdba5c7ed8bdc8e09d111fb2fe61b523997519f19b4a9163bd`; nine lines `ok`; the same 9 paths; the numstat pairs
"after T" (`4 0`, `90 0`, `31 7`, `4 0`); `1220` tests by their annotations (1164 at `START`, `evidence/I0-start.txt`).

## The Gradle Runs

| Run | Name | Gradle's end | Verdict | Evidence |
|-----|------|--------------|---------|----------|
| 1 | I0 | `BUILD SUCCESSFUL in 1m 33s`, `exit=0` | `failed tests: 0`; 1164 tests, 2 skipped | `evidence/I0-gate.txt` |
| 2 | I1-red | `BUILD FAILED in 1m 14s`, `exit=1` | `RESULT run=RED cases=56 expected-failures=45 matches` | `evidence/I1-red.txt` |
| 3 | I2-rule | `BUILD FAILED in 1m 13s`, `exit=1` | `RESULT run=RULE cases=56 expected-failures=17 matches` | `evidence/I2-rule.txt` |
| 4 | I3-suite | `BUILD SUCCESSFUL in 1m 53s`, `exit=0` | `RESULT run=FINAL cases=56 expected-failures=0 matches`; 1220 tests, 2 skipped | `evidence/I3-suite.txt` |
| 5 | M-1 | `BUILD FAILED in 42s`, `exit=1` | `RESULT run=M-1 cases=56 expected-failures=10 matches` | `evidence/M-1.txt` |
| 6 | M-2 | `BUILD FAILED in 41s`, `exit=1` | `RESULT run=M-2 cases=56 expected-failures=1 matches` | `evidence/M-2.txt` |
| 7 | M-3 | `BUILD FAILED in 42s`, `exit=1` | `RESULT run=M-3 cases=56 expected-failures=31 matches` | `evidence/M-3.txt` |
| 8 | M-4 | `BUILD FAILED in 42s`, `exit=1` | `RESULT run=M-4 cases=56 expected-failures=2 matches` | `evidence/M-4.txt` |
| 9 | M-5 | `BUILD FAILED in 55s`, `exit=1` | `RESULT run=M-5 cases=56 expected-failures=2 matches` | `evidence/M-5.txt` |
| 10 | M-6 | `BUILD FAILED in 53s`, `exit=1` | `RESULT run=M-6 cases=56 expected-failures=6 matches` | `evidence/M-6.txt` |
| 11 | M-7 | `BUILD FAILED in 1m 4s`, `exit=1` | `RESULT run=M-7 cases=56 expected-failures=5 matches` | `evidence/M-7.txt` |
| 12 | M-8 | `BUILD FAILED in 56s`, `exit=1` | `RESULT run=M-8 cases=56 expected-failures=1 matches` | `evidence/M-8.txt` |
| 13 | M-9 | `BUILD FAILED in 55s`, `exit=1` | `RESULT run=M-9 cases=56 expected-failures=1 matches` | `evidence/M-9.txt` |
| 14 | M-10 | `BUILD FAILED in 58s`, `exit=1` | `RESULT run=M-10 cases=56 expected-failures=2 matches` | `evidence/M-10.txt` |
| 15 | M-11 | `BUILD FAILED in 44s`, `exit=1` | `RESULT run=M-11 cases=56 expected-failures=5 matches` | `evidence/M-11.txt` |
| 16 | M-12 | `BUILD FAILED in 58s`, `exit=1` | `RESULT run=M-12 cases=56 expected-failures=1 matches` | `evidence/M-12.txt` |
| 17 | M-13 | `BUILD FAILED in 56s`, `exit=1` | `RESULT run=M-13 cases=56 expected-failures=2 matches` | `evidence/M-13.txt` |
| 18 | M-14 | `BUILD FAILED in 56s`, `exit=1` | `RESULT run=M-14 cases=56 expected-failures=2 matches` | `evidence/M-14.txt` |
| 19 | M-15 | `BUILD FAILED in 1m 24s`, `exit=1` | `RESULT run=M-15 cases=56 expected-failures=4 matches` | `evidence/M-15.txt` |
| 20 | M-16 | `BUILD FAILED in 1m 4s`, `exit=1` | `RESULT run=M-16 cases=56 expected-failures=2 matches` | `evidence/M-16.txt` |
| 21 | M-17 | `BUILD FAILED in 1m 7s`, `exit=1` | `RESULT run=M-17 cases=56 expected-failures=1 matches` | `evidence/M-17.txt` |
| 22 | M-18 | `BUILD FAILED in 1m 7s`, `exit=1` | `RESULT run=M-18 cases=56 expected-failures=4 matches` | `evidence/M-18.txt` |
| 23 | M-19 | `BUILD FAILED in 57s`, `exit=1` | `RESULT run=M-19 cases=56 expected-failures=1 matches` | `evidence/M-19.txt` |
| 24 | M-20 | `BUILD FAILED in 45s`, `exit=1` | `RESULT run=M-20 cases=56 expected-failures=4 matches` | `evidence/M-20.txt` |
| 25 | M-21 | `BUILD FAILED in 48s`, `exit=1` | `RESULT run=M-21 cases=56 expected-failures=1 matches` | `evidence/M-21.txt` |
| 26 | M-22 | `BUILD FAILED in 45s`, `exit=1` | `RESULT run=M-22 cases=56 expected-failures=1 matches` | `evidence/M-22.txt` |
| 27 | M-23 | `BUILD FAILED in 51s`, `exit=1` | `RESULT run=M-23 cases=56 expected-failures=2 matches` | `evidence/M-23.txt` |
| 28 | M-24 | `BUILD FAILED in 1m 3s`, `exit=1` | `RESULT run=M-24 cases=56 expected-failures=2 matches` | `evidence/M-24.txt` |
| 29 | M-25 | `BUILD FAILED in 58s`, `exit=1` | `RESULT run=M-25 cases=56 expected-failures=3 matches` | `evidence/M-25.txt` |
| 30 | M-26 | `BUILD FAILED in 54s`, `exit=1` | `RESULT run=M-26 cases=56 expected-failures=1 matches` | `evidence/M-26.txt` |
| 31 | M-27 | `BUILD FAILED in 49s`, `exit=1` | `RESULT run=M-27 cases=56 expected-failures=1 matches` | `evidence/M-27.txt` |
| 32 | M-28 | `BUILD FAILED in 47s`, `exit=1` | `RESULT run=M-28 cases=56 expected-failures=2 matches` | `evidence/M-28.txt` |
| 33 | M-29 | `BUILD FAILED in 52s`, `exit=1` | `RESULT run=M-29 cases=56 expected-failures=5 matches` | `evidence/M-29.txt` |
| 34 | M-30 | `BUILD FAILED in 54s`, `exit=1` | `RESULT run=M-30 cases=56 expected-failures=1 matches` | `evidence/M-30.txt` |
| 35 | M-31 | `BUILD FAILED in 45s`, `exit=1` | `RESULT run=M-31 cases=56 expected-failures=5 matches` | `evidence/M-31.txt` |
| 36 | M-32 | `BUILD FAILED in 50s`, `exit=1` | `RESULT run=M-32 cases=56 expected-failures=1 matches` | `evidence/M-32.txt` |
| 37 | M-33 | `BUILD FAILED in 47s`, `exit=1` | `RESULT run=M-33 cases=56 expected-failures=1 matches` | `evidence/M-33.txt` |
| 38 | M-34 | `BUILD FAILED in 56s`, `exit=1` | `RESULT run=M-34 cases=56 expected-failures=1 matches` | `evidence/M-34.txt` |
| 39 | M-35 | `BUILD FAILED in 55s`, `exit=1` | `RESULT run=M-35 cases=56 expected-failures=2 matches` | `evidence/M-35.txt` |
| 40 | M-36 | `BUILD FAILED in 54s`, `exit=1` | `RESULT run=M-36 cases=56 expected-failures=1 matches` | `evidence/M-36.txt` |
| 41 | M-37 | `BUILD FAILED in 52s`, `exit=1` | `RESULT run=M-37 cases=56 expected-failures=1 matches` | `evidence/M-37.txt` |
| 42 | M-38 | `BUILD FAILED in 43s`, `exit=1` | `RESULT run=M-38 cases=56 expected-failures=4 matches` | `evidence/M-38.txt` |
| 43 | M-39 | `BUILD FAILED in 45s`, `exit=1` | `RESULT run=M-39 cases=56 expected-failures=1 matches` | `evidence/M-39.txt` |
| 44 | M-40 | `BUILD FAILED in 45s`, `exit=1` | `RESULT run=M-40 cases=56 expected-failures=1 matches` | `evidence/M-40.txt` |
| 45 | M-41 | `BUILD FAILED in 49s`, `exit=1` | `RESULT run=M-41 cases=56 expected-failures=1 matches` | `evidence/M-41.txt` |
| 46 | I6-gate | `BUILD SUCCESSFUL in 2m 29s`, `exit=0` | `RESULT run=FINAL cases=56 expected-failures=0 matches`; 1220 tests, 2 skipped | `evidence/I6-gate.txt` |

## Rows of the Decision Table That Fired

None in the 46 runs and the two checks. **Repeats:** none (no file with `-r2` exists).

## Summary

`BackupWorker.doWork` keeps its old body in the private `resultOf` and hands each attempt that has a result, while the
run's job is active, to the new class `BackupFailureNotice`. That class counts the failures of `INCOMING` and `REGULAR`
backups, posts one notification when an attempt gives up a day or more after the first failure, and removes it when a
backup is complete. The store is five keys in `DataTypePreferences`; the settings event with auto backup off, and
`clearLastSyncData()`, forget the stretch. Every edit was made by the plan's tool.

## Files Modified

Blobs in Git's form with LF, checked by the tool (`evidence/pristine.txt`); the numstat pairs are those of the plan's
section 4 ("after T"), and stand in `evidence/I6-final.txt`.

| File | Numstat | Blob | Why |
|------|---------|------|-----|
| `app/src/main/java/com/zegoggles/smssync/App.java` | `4 0` | `b63726d1a278ece57c3c438da2991af6710f1b25` | AC-3 (c): the settings event with auto backup off forgets the stretch |
| `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java` | `90 0` | `7fbc64748e374eef80eb2890d52c4824c7fe030c` | The five keys and their functions; `clearLastSyncData()` removes them (AC-3 (d)) |
| `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` | `31 7` | `1e210b04a27696862efbe773d723b06958df57c2` | The one place (IC-1), the clock (IC-4), three older comments |
| `app/src/main/res/values/strings.xml` | `4 0` | `47267121b79bb3bde3b5d9358e25ae0b2e77ae01` | The four English texts (AC-4) |

## Files Created

| File | Blob | What |
|------|------|------|
| `app/src/main/java/com/zegoggles/smssync/service/BackupFailureNotice.kt` | `47588ad7044ac4837a16a66f07b43149abc208cc` | The rule and the notification |
| `app/src/test/java/com/zegoggles/smssync/service/BackupFailureTestBench.kt` | `ee1db3dde2885373d3139e5be732c7122dd63132` | The bench (no test) |
| `app/src/test/java/com/zegoggles/smssync/service/BackupFailureCountTest.kt` | `1e3382c8aa08c1ef656080b822d4fdfcd1434c4f` | C1 to C36 |
| `app/src/test/java/com/zegoggles/smssync/service/BackupFailureNotificationTest.kt` | `7b6a3c6d57eb992be1f7b2b78080c5ee4219c2f4` | N1 to N18 |
| `app/src/test/java/com/zegoggles/smssync/FailureNoticeSwitchOffTest.kt` | `d894fce764a4b78f09c42f63088031d609adc888` | A1, A2 |
| `sdlc/artifacts/build/sprints/sprint-025/U-089/evidence/tools/u089.py` | `ef85fc3dedbd639e7f1112ac4ba5ce7e90a4d7d0` | The plan's tool |

**Test-side classes, each with "Test" in its name** (so the gate's coverage filter leaves them out):
`BackupFailureCountTest`, `BackupFailureNotificationTest`, `FailureNoticeSwitchOffTest`, `FailureTestBench`,
`FailureTestAttempt`, `PostingFailsTestContext`.

## The New Preference Keys (AC-10)

`auto_backup_failing_since`, `auto_backup_failure_notified`, `backup_gone_through_at_SMS`,
`backup_gone_through_at_MMS`, `backup_gone_through_at_CALLLOG`, all in the app's default settings file. No new
permission, unique work name, dependency, setting or debug switch.

## Test Results

56 tests added (1164 at `START`, `evidence/I0-start.txt`; 1220 at the end, `evidence/I6-final.txt`), none removed, no
existing test edited (`evidence/I6-cr.txt`, "not touched"). 45 red, 11 guards; each label came out at I1 as the plan has
it. **Each of the 56 was seen failing in at least one run,** and each passed in both runs of the whole suite. "I1" is
`evidence/I1-red.txt`, "I2" `evidence/I2-rule.txt`, "I3" `evidence/I3-suite.txt`, "I6" `evidence/I6-gate.txt`; the table is
made from these files and `evidence/M-1.txt` to `evidence/M-41.txt`.

| Id | Test | Criterion | Label | Failed in (runs 2 to 45) | In I3 | In I6 |
|---|---|---|---|---|---|---|
| C1 | `underADay_nothingIsShown` | AC-1 (a) | guard | M-1 | passed | passed |
| C2 | `atExactlyADay_theNotificationIsShown` | AC-1 (b) | red | I1, M-2, M-3 | passed | passed |
| C3 | `afterMoreThanADay_theNotificationIsShown` | AC-1 (b) | red | I1, M-3 | passed | passed |
| C4 | `furtherFailures_doNotPostAgain` | AC-1 (c) | red | I1, M-3, M-6 | passed | passed |
| C5 | `afterASwipe_itDoesNotComeBack` | AC-1 (c) | red | I1, M-3, M-6 | passed | passed |
| C6 | `completeBackupInBetween_startsTheDayAnew` | AC-1 (d) | red | I1, M-1, M-5, M-29 | passed | passed |
| C7 | `afterACompleteBackup_aSecondDayOfFailuresIsShownAgain` | AC-1 (e) | red | I1, M-3, M-7 | passed | passed |
| C8 | `partlySuccessfulAttempt_doesNotStartTheDayAnew` | AC-1 (f) | red | I1, M-3, M-4 | passed | passed |
| C9 | `firstFailureDaysAfterTheLastCompleteBackup_showsNothing` | AC-1 (g) | guard | M-1, M-5 | passed | passed |
| C10 | `retryAfterADay_showsNothing` | AC-1 (h) | guard | M-8 | passed | passed |
| C11 | `firstFailureIsWrittenAtOnce_andASecondWorkerPostsFromIt` | AC-1 (i) | red | I1, M-1, M-3, M-9 | passed | passed |
| C12 | `timeInTheFuture_becomesTheCurrentTime` | AC-1 (j) | red | I1, M-1, M-10 | passed | passed |
| C13 | `timeInTheFuture_keepsTheNoteOfThePostedNotification` | AC-1 (j) | red | I1, M-3, M-6, M-10 | passed | passed |
| C14 | `incomingAndRegular_shareOneStretch` | AC-1 (k) | red | I1, M-3, M-23 | passed | passed |
| C15 | `failureAfterTheSwitchOff_isNotCounted_andTheCountStartsAtTheNextFailure` | AC-1 (l) | red | I1, M-1, M-28 | passed | passed |
| C16 | `newRefusal_counts` | AC-2 (a) | red | I1, M-23 | passed | passed |
| C17 | `knownRefusal_counts` | AC-2 (a) | red | I1, M-1 | passed | passed |
| C18 | `connectionError_counts` | AC-2 (a) | red | I1, M-11 | passed | passed |
| C19 | `refusedLogin_counts` | AC-2 (a) | red | I1, M-1, M-11 | passed | passed |
| C20 | `missingPermission_counts` | AC-2 (a) | red | I1, M-1, M-11 | passed | passed |
| C21 | `unexpectedException_counts` | AC-2 (a), IC-1 | red | I1, M-1, M-11, M-12 | passed | passed |
| C22 | `cancelledAttempt_isNotCounted` | AC-2 (b), IC-1 | guard | M-34 | passed | passed |
| C23 | `failureReturnedByACancelledAttempt_isNotCounted` | AC-2 (b) | guard | M-14 | passed | passed |
| C24 | `successReturnedByACancelledAttempt_endsNoStretch` | AC-3 (a) by ruling 231 (2) | red | I1, M-3, M-6, M-14 | passed | passed |
| C25 | `failureWhileAutoBackupIsOff_isNotCounted` | AC-2 (b) | guard | M-28 | passed | passed |
| C26 | `manualFailure_isNotCounted` | AC-2 (b) | guard | M-13 | passed | passed |
| C27 | `refusedManualBackup_isNotCounted` | AC-2 (b) | guard | M-13 | passed | passed |
| C28 | `broadcastFailure_isNotCounted` | AC-2 (b), WA-4 | guard | M-22 | passed | passed |
| C29 | `failedSkip_isNotCounted` | AC-2 (b) | guard | M-30 | passed | passed |
| C30 | `completeManualBackup_endsTheStretch_andRemovesTheNotification` | AC-3 (a), WA-5 | red | I1, M-3, M-7, M-15, M-29, M-35 | passed | passed |
| C31 | `completeRegularBackup_endsTheStretch_andRemovesTheNotification` | AC-3 (a) | red | I1, M-3, M-7, M-15, M-29 | passed | passed |
| C32 | `completeIncomingBackup_endsTheStretch_andRemovesTheNotification` | AC-3 (a) | red | I1, M-3, M-7, M-15, M-29 | passed | passed |
| C33 | `completeBroadcastBackup_endsTheStretch_andRemovesTheNotification` | AC-3 (a), WA-4 | red | I1, M-3, M-7, M-15, M-29, M-35 | passed | passed |
| C34 | `skip_doesNotEndTheStretch` | AC-3 (b) | red | I1, M-3, M-6, M-16 | passed | passed |
| C35 | `runThatEndsBecauseAutoBackupIsOff_doesNotEndTheStretch` | AC-3 (b), AC-2 (b) | red | I1, M-3, M-6, M-16 | passed | passed |
| C36 | `reset_forgetsTheStretch_andLeavesTheNotification` | AC-3 (d) | red | I1, M-3, M-24 | passed | passed |
| N1 | `text_namesEachKindThatIsSwitchedOn_withItsTime` | AC-4 (a), (b) | red | I1, I2, M-3, M-4, M-18, M-31, M-38 | passed | passed |
| N2 | `text_saysNotKnown_forAKindWithoutATime` | AC-4 (a) | red | I1, I2, M-3, M-18, M-25, M-31, M-38 | passed | passed |
| N3 | `text_leavesOutAKindThatIsSwitchedOff` | AC-4 (a) | red | I1, I2, M-3, M-18, M-25, M-31, M-38 | passed | passed |
| N4 | `text_withNoKindSwitchedOn_saysOnlyWhatToDo` | AC-4 (a) | red | I1, I2, M-3, M-11, M-25, M-32 | passed | passed |
| N5 | `refusedKind_keepsItsOlderTime` | AC-4 (b) | red | I1, I2, M-18, M-31 | passed | passed |
| N6 | `kindTheLimitLeftOut_keepsItsOlderTime` | AC-4 (b) | red | I1, I2, M-31 | passed | passed |
| N7 | `attemptThatWillBeRetried_datesNoKind` | AC-4 (b) | red | I1, I2, M-37 | passed | passed |
| N8 | `completeBackup_datesEachKindItWentThrough_andResetForgetsTheTimes` | AC-4 (b), AC-3 (d) | red | I1, I2, M-24 | passed | passed |
| N9 | `notification_holdsNothingOfTheServer_theMessages_orTheAccount` | AC-4 (c) | red | I1, M-3, M-38 | passed | passed |
| N10 | `lockedScreen_getsTheTitleAlone` | AC-5 (a) | red | I1, I2, M-3, M-19 | passed | passed |
| N11 | `tap_opensTheMainScreen_andRemovesTheNotification` | AC-5 (b) | red | I1, I2, M-3, M-27, M-39 | passed | passed |
| N12 | `notification_hasAnIdOfItsOwn_theAppsChannel_andIsNotOngoing` | AC-5 (c) | red | I1, I2, M-3, M-26, M-41 | passed | passed |
| N13 | `notificationsSwitchedOff_nothingIsPosted_andTheStretchStaysOpen` | AC-6 | red | I1, I2, M-3, M-20 | passed | passed |
| N14 | `onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts` | AC-6 | red | I1, I2, M-3, M-20 | passed | passed |
| N15 | `blockedChannel_countsAsNotAllowed` | AC-6 | red | I1, I2, M-3, M-20, M-33 | passed | passed |
| N16 | `postThatThePlatformRefuses_staysInTheWorker_andTheStretchStaysOpen` | AC-6 | red | I1, I2, M-3, M-40 | passed | passed |
| N17 | `otherErrorWhilePosting_staysInTheWorker_andTheStretchStaysOpen` | AC-6 | red | I1, I2, M-3, M-21 | passed | passed |
| N18 | `atApi35_onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts` | AC-6, P-3 | red | I1, I2, M-3, M-20 | passed | passed |
| A1 | `settingsEvent_autoBackupOff_forgetsTheStretch_andRemovesTheNotification` | AC-3 (c) | red | I1, M-17 | passed | passed |
| A2 | `settingsEvent_autoBackupOn_keepsTheStretch` | AC-3 (c) | guard | M-36 | passed | passed |

**The line that failed first in each run,** as the runs came out:

| Test | The line that failed first (its message) | In |
|---|---|---|
| C1 | what is shown after failures of less than a day | M-1 |
| C2 | what is shown when a backup gives up exactly a day after the first failure | I1, M-2, M-3 |
| C3 | what is shown when a backup gives up 26 hours after the first failure | I1, M-3 |
| C4 | what is shown after further failures on the following days | M-6 |
| C5 | what is shown after the owner swiped it away and a backup gave up again | M-6 |
| C6 | the stretch at T+25h, after a complete backup at T+20h | I1, M-5 |
| C6 | what is shown at T+25h, after a complete backup at T+20h | M-1, M-29 |
| C7 | what is shown after a second day of failures | M-7 |
| C8 | what is shown at T+25h, after a partly successful attempt at T+20h | I1, M-3, M-4 |
| C9 | what is shown at the first failure, five days after the last complete backup | M-1, M-5 |
| C10 | what is shown after an attempt that will be retried, 25 hours after the first failure | M-8 |
| C11 | writes of the first failure's time when the attempt has ended | I1, M-9 |
| C11 | what is shown when a second worker gives up 25 hours later | M-1, M-3 |
| C12 | what is shown and stored when the clock was set back behind the first failure | I1, M-1, M-10 |
| C13 | what is shown and stored a day after the clock was set back in a stretch that had its notification | M-6, M-10 |
| C14 | what is shown when REGULAR gives up 25 hours after INCOMING failed | I1, M-3, M-23 |
| C15 | what is shown and stored at the first failure after auto backup was switched on again | I1, M-1, M-28 |
| C16 | end and stretch of an INCOMING attempt with a new refusal | I1, M-23 |
| C17 | end and stretch of an attempt with a known refusal | I1, M-1 |
| C18 | end and stretch of an attempt with a connection error | I1, M-11 |
| C19 | end and stretch of an attempt with a refused login | I1, M-1, M-11 |
| C20 | end and stretch of an attempt with a missing permission | I1, M-1, M-11 |
| C21 | end and stretch of an attempt with an unexpected exception | I1, M-1, M-11, M-12 |
| C22 | end and stretch of an attempt that was cancelled | M-34 |
| C23 | end and stretch of a cancelled attempt that still returned a failure | M-14 |
| C24 | what is shown and stored after a cancelled attempt that still returned a success | M-6, M-14 |
| C25 | end and stretch of an automatic attempt that failed while auto backup was off | M-28 |
| C26 | end and stretch of a MANUAL attempt that gave up on a connection error | M-13 |
| C27 | end and stretch of a refused MANUAL attempt | M-13 |
| C28 | end and stretch of a BROADCAST_INTENT attempt that gave up | M-22 |
| C29 | end and stretch of a Skip that failed | M-30 |
| C30 | what is shown and stored after a complete MANUAL backup | M-7, M-15, M-29, M-35 |
| C31 | what is shown and stored after a complete REGULAR backup | M-7, M-15, M-29 |
| C32 | what is shown and stored after a complete INCOMING backup | M-7, M-15, M-29 |
| C33 | what is shown and stored after a complete BROADCAST_INTENT backup | M-7, M-15, M-29, M-35 |
| C34 | what is shown and stored after a Skip | M-6, M-16 |
| C35 | what is shown and stored after an automatic run that ended because auto backup is off | M-6, M-16 |
| C36 | what is shown and stored after clearLastSyncData() | M-24 |
| N1 | title and text after a day of failures, with three kinds switched on | I1, I2, M-3, M-4, M-18, M-31, M-38 |
| N2 | title and text after a day of failures on a phone that never had a complete backup | I1, I2, M-3, M-18, M-25, M-31, M-38 |
| N3 | title and text after a day of failures, the MMS switched off after their last backup | I1, I2, M-3, M-18, M-25, M-31, M-38 |
| N4 | title and text after a day of failures with no kind switched on | I1, I2, M-3, M-11, M-25, M-32 |
| N5 | times of the kinds after a backup at T+2h whose SMS was refused | I1, I2, M-18, M-31 |
| N6 | times of the kinds after a complete backup at T+2h that queried the SMS only | I1, I2, M-31 |
| N7 | times of the kinds after an attempt at T+2h that will be retried | I1, I2, M-37 |
| N8 | times of the kinds after a complete backup at T | I1, I2 |
| N8 | times of the kinds after clearLastSyncData() | M-24 |
| N9 | pieces of the server, the folder, the account or a message in the notification | M-38 |
| N10 | what a lock screen that hides private content is given | I2, M-19 |
| N11 | what a tap on the notification opens | I2, M-39 |
| N11 | whether a tap removes the notification | M-27 |
| N12 | id, channel and kind of the notification | I2, M-26, M-41 |
| N13 | end, notification, stretch and warnings while the app's notifications are switched off | I1, I2, M-3, M-20 |
| N14 | what is shown at T+27h, after the owner allowed notifications | I1, I2, M-3, M-20 |
| N15 | end, notification, stretch and warnings while the app's channel is blocked | I1, I2, M-3, M-20, M-33 |
| N16 | end, stretch and warnings of an attempt whose notification the platform refused | I1, M-3, M-40 |
| N16 | java.lang.SecurityException: posting is refused in this test | I2 |
| N17 | end, stretch and warnings of an attempt whose notification could not be posted | I1, M-3 |
| N17 | java.lang.IllegalStateException: posting fails in this test | I2, M-21 |
| N18 | what is shown at T+27h at API 35, after the owner allowed notifications | I1, I2, M-3, M-20 |
| A1 | notifications and stretch after the settings event with auto backup off | I1, M-17 |
| A2 | notifications and stretch after the settings event with auto backup on | M-36 |
| C4, C5, C7, C13, C24, C30, C31, C32, C33, C34, C35, C36, N9, N10, N11, N12 (the bench) | what is shown after a day of failures | I1, M-3 |

## Regression Results

The whole suite ran twice on the complete change, before any injection (I3) and after the last one (I6): each time 1220
tests, 0 failures, 0 errors, 2 skipped, as many skipped as at I0 (`evidence/I3-suite.txt`, `evidence/I6-gate.txt`,
`evidence/I0-gate.txt`). No existing test was edited and none failed (AC-9). The debug build, the release build and the
coverage floors passed at I6.

## The Three Lists

**Shown by a test that was seen failing.** The 45 red tests. "I1" is the version that does nothing, "I2" the state after
the rule alone, M-n the faults on the complete change. Which asserting line was the first to fail in which run: the
second table above. It is the table of the plan's section 6, run by run, with two rows more: N16 and N17 ended with the
mock's exception in I2 (N17 in M-21 too), before their asserting line, as the plan's I2 and M-21 say.

| Criterion | Tests | Runs in which one of them failed |
|---|---|---|
| AC-1 (b), a day and more | C2, C3 | I1, M-2, M-3 |
| AC-1 (c), once | C4, C5 | I1, M-3, M-6 |
| AC-1 (d) | C6 | I1, M-1, M-5, M-29 |
| AC-1 (e) | C7 | I1, M-3, M-7 |
| AC-1 (f) | C8 | I1, M-3, M-4 |
| AC-1 (i) | C11 | I1, M-1, M-3, M-9 |
| AC-1 (j) | C12, C13 | I1, M-1, M-3, M-6, M-10 |
| AC-1 (k) | C14 | I1, M-3, M-23 |
| AC-1 (l) | C15 | I1, M-1, M-28 |
| AC-2 (a), a new refusal | C16 | I1, M-23 |
| AC-2 (a), a known refusal | C17 | I1, M-1 |
| AC-2 (a), a connection error | C18 | I1, M-11 |
| AC-2 (a), a refused login | C19 | I1, M-1, M-11 |
| AC-2 (a), a missing permission | C20 | I1, M-1, M-11 |
| AC-2 (a), an unexpected exception; IC-1 | C21 | I1, M-1, M-11, M-12 |
| AC-2 (b), a run that ends because auto backup is off | C35 | I1, M-3, M-6, M-16 |
| AC-3 (a), a complete backup of each type; WA-4, WA-5 | C30, C31, C32, C33 | I1, M-3, M-7, M-15, M-29, M-35 |
| AC-3 (a) by ruling 231 (2), a success of a cancelled run | C24 | I1, M-3, M-6, M-14 |
| AC-3 (b) | C34, C35 | I1, M-3, M-6, M-16 |
| AC-3 (c), the switch-off | A1 | I1, M-17 |
| AC-3 (d) | C36, N8 | I1, I2, M-3, M-24 |
| AC-4 (a) | N1, N2, N3, N4 | I1, I2, M-3, M-4, M-11, M-18, M-25, M-31, M-32, M-38 |
| AC-4 (b) | N1, N5, N6, N7, N8 | I1, I2, M-3, M-4, M-18, M-24, M-31, M-37, M-38 |
| AC-4 (c) | N9 | I1, M-3, M-38 |
| AC-5 (a) | N10 | I1, I2, M-3, M-19 |
| AC-5 (b) | N11 | I1, I2, M-3, M-27, M-39 |
| AC-5 (c), and "alert once" | N12 | I1, I2, M-3, M-26, M-41 |
| AC-6, notifications switched off | N13, N14, N18 | I1, I2, M-3, M-20 |
| AC-6, the channel blocked | N15 | I1, I2, M-3, M-20, M-33 |
| AC-6, the post throws | N16, N17 | I1, I2, M-3, M-21, M-40 |

**Proven only as a whole,** because one text holds several things and no fault was put into one of them alone (the
plan's section 6): in C13 that the note stays; in C36 that the notification stays; in N11 "no action" and "no extras"; in
N12 the channel and "not ongoing" (the id has M-26 and "alert once" M-41); in N1 to N4 that the opened notification has
the same text; in N13 and N15 the unchanged result.

**Rests on a guard.** The 11 tests that passed at I1. Each was seen failing under its injection; no planned failure
stayed away: C1, AC-1 (a) (M-1); C9, AC-1 (g) (M-1, M-5); C10, AC-1 (h) (M-8); of AC-2 (b): C22, a thrown cancellation
(M-34), C23, a failure returned by a cancelled run (M-14), C25, auto backup off (M-28), C26 and C27, `MANUAL` (M-13),
C28, a broadcast (M-22), C29, a Skip (M-30); A2, AC-3 (c), the settings event with auto backup on (M-36).

**Only read, derived, compiled or counted, and shown by no test of this story:**

- a restore stores nothing and posts nothing; a refused permission on Android 13 and later; a process that really ends
  between two writes, or before the switch-off's write (the contract's limit (11)); two attempts that end at the same
  moment, and an attempt that ends during the settings event or during Reset; a cancel that arrives after the place has
  asked the job; a failure before the attempt has begun its work;
- that an attempt which ended on another failure dates no kind; a kind that is switched on or off during a run;
- the notification at API 24 and 25; a channel that does not exist;
- what Android shows on a locked screen, after a restart, for a blocked channel or at a tap, and what it does with
  "alert once" at a second post under the same id (general knowledge of the platform, or read by the plan's depth check
  in Android 15's class files; seen on no device; the two flags themselves are read by N11 and N12);
- a start that the system stopped, a replaced `INCOMING` backup, a run that waited; the limits A to E of the plan's 3.8;
- which existing tests the change reaches: shown only by the whole suite;
- anything of the notification on a device.

The plan's depth check ran some of these in probes of its own, outside Gradle (the plan's section 13). That is no result
of this build.

## In the Plan's Words (for this log and for the QA record)

- AC-1 to AC-3: shown by tests in which every attempt is the real worker with its type and attempt number, over a
  transport double, and every time comes from a clock the test sets. No test waited, and no backup ran for a day.
- AC-1 (i): the test shows that the first failure's time is written by one commit() before the attempt returns, and
  that a second worker posts from it. No process was ended.
- AC-4: the times in the text are the phone's medium date and short time; the tests tell them by the attempts' times,
  not by a fixed text. The attempt that posts has just dated the kinds it went through.
- AC-5: the id, the channel, 'not ongoing' and 'alert once' are read from the posted notification, the last one as a
  flag. Whether a second post under the same id is silent was seen by nobody.
- AC-6: shown for notifications that are switched off, for a blocked channel and for a notification manager that throws
  (a SecurityException, and another exception). A refused permission is the platform's answer to the same question and
  was not tested; Robolectric's answer does not follow the permission.
- AC-7: no new test; the files are unchanged, and the existing foreground tests passed.
- AC-11: see the device record. The notification was not seen on a device: it needs a day.
- Built on WA-1 to WA-5 as the story has them, and on story U-088's WA-3 and WA-4 as built; none was answered by the
  product owner before the build.

## Runtime Claims

Each probe is a test of the app's suite, run by Gradle in this repository's working tree; nothing was written into
another repository. None ends a process, uses a second thread, a real mail server, a device or the real WorkManager.

- **Claim:** the first failure's time is written by one `commit()` before the attempt returns, and a second worker posts
  from it.
  **Class:** crash/interrupt resilience
  **Probe design:** C11 (`firstFailureIsWrittenAtOnce_andASecondWorkerPostsFromIt`): the real worker over the
  test's real settings behind a counter of commits and applies; then a second worker 25 hours later on the worker's clock. It reproduces
  "written before the return" and "read by another worker object"; it does not reproduce a process that ends.
  Falsifiable: it failed on the version that does nothing and with `apply()` in place of `commit()` (M-9).
  **Probe command + raw output:** `./gradlew --console=plain :app:testDebugUnitTest --rerun` with the three new classes.
  `evidence/M-9.txt`, lines 82 to 85: `failed 0.181 s`, `expected: commits=[[auto_backup_failing_since]] applies=0`,
  `but was : commits=[] applies=1`. On the complete change `passed 0.145 s` (`evidence/I3-suite.txt`, line 185).
- **Claim:** the 24 hours are counted from the first failure on the worker's clock: exactly 24 hours post, less does not,
  and a stored time in the future becomes the current time.
  **Class:** timing/expiry
  **Probe design:** C1, C2 and C12: the real worker with a clock that the test sets. It reproduces the comparison of the
  two times; it does not reproduce a phone's clock or a real day. Falsifiable: C2 failed with a limit of 25 hours (M-2),
  C1 without the question for the age (M-1), C12 with the future time kept (M-10).
  **Probe command + raw output:** the same command. `evidence/M-10.txt`, lines 78 to 81: `failed 0.176 s`,
  `expected: shown=none since=T+0h told=false`, `but was : shown=none since=T+48h told=false`;
  `evidence/M-2.txt`: `failed 0.397 s atExactlyADay_theNotificationIsShown`. All three passed in
  `evidence/I3-suite.txt`.
- **Claim:** a cancelled attempt counts for nothing, whether it throws or still returns a result.
  **Class:** crash/interrupt resilience
  **Probe design:** C22, C23 and C24: the transport's callback cancels the attempt's own job. It reproduces a cancel on
  the attempt's own thread, not one from WorkManager. Falsifiable: C23 and C24 (a returned
  result) failed when the place did not ask the job (M-14), C22 (a thrown cancellation) when a cancellation thrown out of
  the old body was counted (M-34).
  **Probe command + raw output:** the same command. `evidence/M-14.txt`, lines 50 to 53 and 57 to 60:
  `failed 0.44 s successReturnedByACancelledAttempt_endsNoStretch`, `but was : shown=none since=none told=false`;
  `failed 0.197 s failureReturnedByACancelledAttempt_isNotCounted`,
  `but was : failure(auth_failed) since=T+0h told=false`. On the complete change `evidence/I3-suite.txt`, lines 153, 154
  and 163: `passed 0.224 s`, `passed 0.107 s`, `passed 0.169 s`. `evidence/M-34.txt`, lines 60
  to 63: `failed 0.23 s cancelledAttempt_isNotCounted`, `expected: cancelled since=none told=false`,
  `but was : cancelled since=T+0h told=false`.
- **Claim:** two attempts that end at the same moment post once, and no write of the count is lost.
  **Class:** concurrency/races
  **Escape-hatch justification:** UNVERIFIED by the build. The approved plan has no test with two threads, and the
  developer may add none; the bench runs one attempt at a time on the test's thread, so no narrower probe exists in it.
  The claim rests on the lock (`BackupFailureNotice.kt:65`, `:78`, `:211`), read. The plan's depth check ran it outside
  Gradle (its section 13); that is no result of the build.
- **Claim:** a process that ends between the post and the note brings one more post and loses none; one that ends before
  the switch-off's write keeps the old stretch.
  **Class:** crash/interrupt resilience
  **Escape-hatch justification:** UNVERIFIED by the build. Robolectric runs the app inside the test's own process, which
  a test cannot end and go on; on a device the state needs a stretch that is a day old, which nobody may write from
  outside (ruling 196). The order of the statements was read (`BackupFailureNotice.kt:130`, `:137`, `:77` to `:81`).

## Capabilities Inventory (modified code)

The story adds; it replaces nothing. What stood in the changed functions:

| File | Capability before | Now |
|------|-------------------|-----|
| `BackupWorker.kt` | `doWork`: the type inferred first; the foreground for `MANUAL` and `SKIP`; the end while auto backup is off; the turn; the retry; the broad catch and its rethrow in a cancelled run; every result | RETAINED, in `resultOf` (`:151` on); the type is inferred at `:136` and handed in; the result is returned as it was (`:147`) |
| `BackupWorker.kt` | The seven constructor arguments; `attempt` | RETAINED; `now` is a property beside it (`:133`) |
| `DataTypePreferences.java` | `clearLastSyncData()` forgets the watermarks, the marks and the SMS record in one commit | RETAINED; five more keys in the same commit (`:478`, `:481`, `:482`) |
| `App.java` | `rescheduleJobs()`: the schedules while auto backup is on; `cancelWaitingAutomatic()` while it is off | RETAINED; one call more in the second branch (`:388`) |

No REGRESSION. The old body of `doWork` differs by its head, one statement that moved and one comment line (numstat
`31 7`).

## Contract Adherence

Line numbers are those of the working tree at `final`. The contracts' blobs are in `evidence/I0-start.txt`. The bullet
"One notification after a day of failed automatic backups" of CNTR-MODERNIZATION-004 v9 is "the bullet".

| Contract | Requirement | Code |
|----------|-------------|------|
| CNTR-MODERNIZATION-004 v9, the bullet, "What counts" | One look at each attempt, before `doWork` returns, outside the turn, while the job is active; of the result only "a retry" | `BackupWorker.kt:137`, `:144` to `:147` |
| the same, (1) | A complete backup of any type ends the stretch in one write and removes the notification | `BackupFailureNotice.kt:90`, `:101` to `:107`; `DataTypePreferences.java:415` |
| the same, (2) | A failure of `INCOMING` or `REGULAR` that began its work, while auto backup is on; the time in one finished write | `BackupFailureNotice.kt:92`, `:113` to `:122`; `DataTypePreferences.java:387` |
| the same, (3) | Gives up, 24 hours or more, not noted: post, then note | `BackupFailureNotice.kt:123`, `:130`, `:137` |
| the same, "The clock" | The phone's clock, read once; the 24 hours a constant; a future time becomes the current one | `BackupWorker.kt:133`, `:145`; `BackupFailureNotice.kt:208`, `:115` to `:122` |
| the same, "Switching off, and Reset"; Rule 4b | The settings event while auto backup is off; `clearLastSyncData()` | `App.java:388`; `BackupFailureNotice.kt:77` to `:81`; `DataTypePreferences.java:425`, `:478`, `:481`, `:482` |
| the same, "The notification" | Id 3, the app's channel, alert once, the time, private with a public version, the intent, the texts | `BackupFailureNotice.kt:155` to `:178`, `:186`, `:206`; `strings.xml:53` to `:56` |
| the same, "While the app may not post" | Two questions; one warning; nothing noted | `BackupFailureNotice.kt:124` to `:135`, `:146` to `:148` |
| the same, "The attempt's result" | A `RuntimeException` ends as one warning; the result is unchanged | `BackupFailureNotice.kt:64` to `:68`; `BackupWorker.kt:147` |
| the same, "What is stored" | The five keys by name | `DataTypePreferences.java:373` to `:378` |
| CNTR-MODERNIZATION-005 v1, Error Handling, the bracket | A failed backup that a broadcast started counts for nothing; a complete one ends a stretch | `BackupFailureNotice.kt:89` to `:92` |

No deviation was made and none was needed (the end state: `evidence/I6-cr.txt`). Limit (3) of the bullet is known to be untrue as worded and is corrected at
the story's close (ruling 235); no code rests on it.

## Integration Path

- `BackupWorker.doWork` (run by WorkManager) → `BackupFailureNotice.attemptEnded` → `count` → `completed` or `failed`
  → the store in `DataTypePreferences` and `NotificationManagerCompat` (`BackupWorker.kt:145`).
- The settings event → `App.rescheduleJobs()` with auto backup off → `BackupFailureNotice.autoBackupSwitchedOff`
  (`App.java:388`).
- Reset and the removal of the account → `DataTypePreferences.clearLastSyncData()`.

No signature of an existing function changed. The searches of `evidence/I6-cr.txt` show the one place
(IC-1: one call of `.attemptEnded(`), the one comparison with the result (IC-2), the untouched files (IC-3) and the one clock
of the worker (IC-4).

## Not Run, Not Checked

- **Nothing ran on a device or an emulator,** and the saved APK was installed nowhere (AC-11 is the orchestrator's). The
  notification was seen by nobody.
- **No full lint:** `:app:lintDebug` is the orchestrator's one run after this gate (ruling 231 (8)). Whether lint's rule on
  the permission is content with the post is open until then. The release build of I6 runs Android's short check
  `lintVital` by itself, and the gate passed with it; it is no substitute, and no evidence file holds its output.
- **Nothing ran against a real mail server:** every attempt of the tests goes over a transport double. The release build was
  made and not started.
- **Test cases that have only ever passed: none of the 56 new ones.** The 1164 existing ones ran three times whole (I0, I3,
  I6), and none failed; two of them are skipped in each. None ran under an injection, because those runs execute the three new
  classes only, so the build does not show that an existing test would notice a fault of this story.
- What the list "Only read, derived, compiled or counted" names, and the two claims marked UNVERIFIED.
- Which file of the package `service` has the one line that I0 missed and I3 and I6 ran.
- AC-10's comparison of the two commits: there is no commit yet. The working tree's paths are in `evidence/I6-final.txt`.

## Notes

- At 19:17:16 UTC, the minute in which this log was first written, the framework's hook (as it seems) set the story's `current_build_phase` from `implementation` to
  `review` (and `updated_at`), although the build is in its first session. It was not edited back.

## Phase Completion Report
---
story_id: "U-089"
phase: "implementation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-089/implementation-log.md"
story_status: "in-progress"
current_build_phase: "code-review"
files_changed:
  - "app/src/main/java/com/zegoggles/smssync/App.java"
  - "app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java"
  - "app/src/main/java/com/zegoggles/smssync/service/BackupFailureNotice.kt"
  - "app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt"
  - "app/src/main/res/values/strings.xml"
  - "app/src/test/java/com/zegoggles/smssync/FailureNoticeSwitchOffTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/BackupFailureCountTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/BackupFailureNotificationTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/BackupFailureTestBench.kt"
  - "sdlc/artifacts/build/sprints/sprint-025/U-089/evidence/"
  - "sdlc/artifacts/build/sprints/sprint-025/U-089/implementation-log.md"
tests_run: 1220
tests_passed: 1218
errors: []
notes: "Session 3 of 3; the build is complete. Session 3: the check, M-31 to M-41 (runs 35 to 45) and the end gate (run 46) as planned, after runs 1 to 34 in sessions 1 and 2. 41 injections match; each of the 56 new tests was seen failing at least once. No repeat, no row of the decision table fired. Package service misses 157 lines, the plan states 158 (no stop by row D8). Not run: lintDebug, a device, a real mail server."
---

## Orchestrator's Addendum (2026-12-26, after the reviews; ruling 237)

- **Runtime claim "two attempts that end at the same moment post once, and no write of the count is lost":** the reason given above (the plan has no test with two threads) is one of process, not of feasibility (code review, W-3; security review, S-3). A probe was feasible and was made before the build: the plan's depth check ran two attempts ending at once on the same code (the tool's blob is the same) outside Gradle in a scratch clone, 1,750 rounds, one noted post in each and no deadlock (`expert-depth-check.md`). It had no run without the lock, so nobody has seen it fail. **The claim stays not verified by the build.**
- **Not named above as unproven** (code review, W-2): that a complete backup removes a notification that has no stretch, for instance after a Reset (no test of this story would fail without it); and five of the six pieces that test N9 forbids in the text (the phone number, the message, the server's words, the account, the refusal's reason), whose assertion has only ever passed.
- **After the end gate:** lint (`evidence/lint.txt`) and the check on a device (`evidence/device-check.txt`), both by the orchestrator.
