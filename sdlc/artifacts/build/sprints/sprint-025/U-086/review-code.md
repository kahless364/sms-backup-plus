---
artifact_type: review-code
story_id: "U-086"
verdict: "PASS"
agent: "Code Reviewer"
timestamp: "2026-12-24T18:55:00Z"
blockers: 0
warnings: 0
---

# Code Review: U-086 (pass 2, on Amendment A2)

## Verdict: PASS WITH FINDINGS

**S-1 and C-1 are closed.** A turn lost on the switch-off path now fails two tests by name, and a turn still taken at the end of any test that uses the bench fails that test. No production file changed since pass 1, so pass 1's reading of the production code stands (its result is at the end).

**One thing to do before the commit (C-3):** delete the folder `__pycache__` in `evidence/tools`. It is untracked and not ignored, so it would be committed with the evidence.

**Reviewed state.** HEAD `e4200ee4`. The eight production files and the three other changed test files are at the blobs of pass 1. `plan.md` (`0cf8a3bf…`), `BackupTurnFixtures.kt` (`b46ffae4…`), `BackupsWaitTest.kt` (`f1c0d1a6…`), `WaitingBackupScreenTest.kt` (`9e1f9900…`) and the tools `u086.py` (`68df69fc…`), `u086_inject.sh` (`ea8b9739…`) and `u086_limit.init.gradle` (`d4f56984…`) are at the blobs A2 names. I compared the A1 and A2 texts of all changed files. Nothing was built or run for this review.

## Findings

Short names: `Turn` = `app/src/main/java/com/zegoggles/smssync/service/BackupTurn.kt`; `BW` = `BackupWorker.kt` in the same folder; `Fix` = `app/src/test/java/com/zegoggles/smssync/service/BackupTurnFixtures.kt`; `Wait` = `BackupsWaitTest.kt` in the same folder; `Screen` = `app/src/test/java/com/zegoggles/smssync/activity/WaitingBackupScreenTest.kt`.

### Blocker, Should

None.

### Could

| Id | Place | Finding | Fix, owner |
|----|-------|---------|------------|
| C-3 (new) | `sdlc/artifacts/build/sprints/sprint-025/U-086/evidence/tools/__pycache__/u086.cpython-313.pyc` | A compiled copy of the tool, written at 18:21Z, before session 3 wrote the A2 tool. So it holds the old form, and no log mentions it. I found no user-profile path in it | Delete the folder before staging. Orchestrator |
| C-2 (open) | older tests that run `doWork()` in a bare `runBlocking`, for example through `LateSmsHarness.backup` | They have no time limit of their own. If production lost the turn, the normal gate would hang there without naming a test | A task time limit in the build, or `withTimeout` in the harness. Story U-085 |

### Observations

| Id | Place | Finding | Fix, owner |
|----|-------|---------|------------|
| O-7 (new) | implementation log, "Session 3", the table of messages and "Bounds" | Two statements have no kept evidence: that the bench's complaint stands below the overlap test's own failure as `Suppressed`, and the times of the single tests. The evidence files hold only each test's first message. Both agree with the code: Kotlin's `use` adds the second exception that way, and the times are the sums of the limits | None needed; or keep one excerpt of the M-25 result file, if the work folder still has it |
| O-1 (open) | `LateVisibleSmsOverlapAndGuardsTest.kt:27-32`, `:96` | The class comment and the test's name still say "at most twice", "inside the first" and "on one thread" | Story U-085 |
| O-2 (open) | `BackupItemsFetcher.java:78`, `:96`, `:147`; `DataTypePreferences.java:244` | Comments that name an overlapping backup as a cause; only a restore, a Reset or a Skip can overlap now | Story U-085 |
| O-5 (open) | story note on rulings 184 and 185 | "Every start of a manual run publishes its first ordinary state before anything else" holds only after a wait or at attempt 1 or later (`BW:191`) | Orchestrator, at the close |

### Classification of the non-blocking findings

None is of a type on the framework's allowlist.

- C-3 — Classification: defer-justified — a file to delete before the commit, not a code edit.
- C-2 — Classification: defer-justified — it changes the build or a shared fixture.
- O-1, O-2 — Classification: defer-justified — comments and a test name in files story U-085 receives.
- O-5 — Classification: defer-justified — the orchestrator's own text.
- O-7 — Classification: defer-justified — information only.

## Pass-1 findings

| Id | State |
|----|-------|
| S-1 | **Closed** (section 1) |
| C-1 | **Closed** (section 4). The colour stays unasserted, for a reason that is true |
| C-2, O-1, O-2 | Open, handed to story U-085 |
| O-3 | **Changed: I accept the planner's correction.** A run beside the test has 10 s for its thread and then 2 s for the lock, not 2 s. The rest stands: it needs a failed test and a very slow run |
| O-4 | Closed; no action was asked. In the new end gate the slowest test of `Screen` took 1.9 s, of `Wait` 0.4 s |
| O-5 | Open, the orchestrator's sentence |
| O-6 | Closed: the sentence now says only that the JVM's start-up is in that test's time |

## 1. S-1: a lost turn

**On the switch-off path.** Both tests now start a manual backup after the skipped run (`Wait:363-365`). It must end with "success" and upload the SMS that the skipped run left. M-23 makes exactly the fault I named, a `return` between `lock()` and the `try`. Both tests failed at "end of a backup after one that ended at its turn", with "no result".

**Every way out inside the turn:**

| Way out of the turn in `BW` | Test with a bench that takes it |
|-----------------------------|---------------------------------|
| Auto backup is off at the turn (`:188`) | the two `…EndsAtItsTurn` |
| Success after an upload (`:427`) | most of `Wait` |
| Nothing to back up (`:314`) | the three of AC-1; `turnIsGivenBack_afterSuccess_…` |
| `MailException` at the login: retry, or give up at the cap (`:323-326`) | `turnIsGivenBack_afterSuccess_…`; `waitAtAttemptsFourAndTen_…` |
| An unexpected exception | `turnIsGivenBack_afterSuccess_…` |
| A cancel during an upload | `turnIsGivenBack_afterACancel…`; `cancelledInsideAnUpload_…` |
| A refused login, then a second attempt that uploads (`:530`) | the two `refusedLogin_…` |
| The transport cannot be created, or no type is enabled (`:202-203`) | **none** (other tests reach it) |
| `RequiresLoginException` (`:319-322`) | **none** (`ac9_loginFails_…` reaches it and then runs another backup, without a limit: C-2) |
| `SecurityException` (`:327-329`) | **none**, and no other test |
| After a refused login: nothing left to upload, a mail error, a failed token refresh, another status, no new token (`:532-548`) | **none**, and no other test |
| A cancel while the state `CALC` is being stored (`:192`) | **none** |

**The five without a bench test need no work.** They leave through the same `finally` as the others (`Turn:50-54`). `take` is not an inline function, so a `return` in the work cannot jump past it. Such a way out could keep the turn only through an edit of `take` itself, and that is covered: a kept turn after a normal end, after a wait, after an exception or on a new early return fails under the tests that M-25, M-6 and M-23 broke.

## 2. Is the bench's check sound?

| Question | Answer |
|----------|--------|
| Can it fail a correct test? | Not by slowness. Each run beside a test is joined, and its end asserted, in the test's own body, and every waiting run is awaited there. So the turn is free before `close()` looks. `close()` itself still waits up to 10 s for each thread and 2 s for the lock before it decides |
| Does the rule drop the complaint only after a failure? | Yes (`Wait:66-73`). I read `TestWatcher` in JUnit 4.13.2: an exception from `succeeded()` fails the test; `failed()` runs only when the test threw, and the original failure is kept |
| A test skipped by an assumption | Neither method runs, so the bench would stay open and silent. No test in the class uses an assumption |
| The `use` form | With a passed body the bench's exception comes alone; with a failed body it is added to the test's own. The overlap test and the whole-way screen test use it |
| Does it work under Robolectric? | Yes, seen: M-25 failed eleven tests of `Wait` through the rule alone. The rule wraps `setUp`, and `failed()` allows for a bench that was never made. `close()` needs no main looper |
| Is the turn free for the next test? | Yes. `close()` frees it before it throws. Under M-25 the 12 tests of `Wait` that were not in the planned set passed in the same JVM |

The end gate's coverage report shows `Fix:227-228`, the two lines that take the turn away, as never executed. No test of the green suite needed the bench's help.

## 3. The injections

**M-25's two kinds.** The edit is `if (!waited) mutex.unlock()`.

- *By the bench alone (11):* `regularBusy_incomingWaits`, `smsDuringTheWait_…`, `waitingBackup_cancelled_…`. In each, the last run is one that waited, and nothing starts after it. The test's own assertions pass, and the turn stays taken.
- *By a later run (8):* `waitingBackups_workInOrderOfArrival` stops at the `REGULAR` run, because the `INCOMING` one before it had waited; `limitOne_…` and the overlap test stop at their third backup.

The reasons are what the fixture and the tests say. **It is a fault a real edit could make:** someone who tidies `take` and gives back only what `tryLock()` took.

**M-24** removes the case I named: expected `[SYNCING, true]`, was `[IDLE, true]`, in both screen tests.

**M-6 and M-13 again.** Their evidence files have the same blobs as in session 2, so every failed test kept its own message.

**The tools.** The changes are small: a command that writes the three test files only over their A1 forms, a mode that checks the A1 state, the three new injections and the second argument `a2`. The judgement of a run is unchanged. "Detected" still needs the exact failing set, the planned text in each message, the expected number of tests, no failure elsewhere and Gradle's exit code 1. I found nothing unsafe and no way to a wrong "detected".

## 4. C-1: icon and bar

- **The icon** is read from `row.currentIconKind`, a package-private field that existed before and says it is there for tests of the same package.
- **The bar** is the `ProgressBar` of the bound row. The layout starts it as not moving (`app/src/main/res/layout/status.xml:51`), so the assertion can fail. No injection has shown that, and the log says so.
- **The colour.** The planner's reason is true. The four colours come from the row's own XML attributes in `app/src/main/res/xml/preferences.xml:9-11`, no theme sets them, and the test makes the row without them. All four are 0. The colour is set beside the icon in the same `case`, so M-24's fault would take both.

## 5. The implementation log

The new paragraph is true by the evidence. The six ends M-25 showed failing are in `M-25.txt`, each as "no result". The overlap test's second place is reached by no failing run: I1, M-1 and M-25 all stop at the first. "Session 3" agrees with its evidence files, but for the two statements of O-7, which the files cannot show. The start, the suite, the five runs, the restores, the end gate (1049 tests, 0 failures, 2 skipped) and the coverage figures are all there.

## Checklists

**Patterns, integration, regression, contracts:** as in pass 1; no production line changed.

**Runtime claims:** twelve, as before, each with an adequate probe; M-23 to M-25 strengthen C4, C8 and C11. None writes outside this repository. UNVERIFIED (escape hatch): none.

## Pass 1

**Verdict: PASS WITH FINDINGS** (2026-12-24T18:15Z, on the A1 forms): Blocker 0, Should 1 (S-1), Could 2 (C-1, C-2), Observation 6 (O-1 to O-6).

What it established, and what still holds:

- The lock is one for the process, is given back exactly once on every way out and never when it was not taken. Nothing stands between `lock()` and the `try`. Nothing of a run's work is read before the turn. `SKIP` and the restore stay outside.
- The code meets AC-1 to AC-9, IC-1, IC-2 and IC-4 and does what the new contract sentences say. The rules of stories U-074, U-075, U-081, U-082, U-083 and U-084 hold.
- The waiting state and the later `CALC` are stored in order, through WorkManager's serial executor. The button in the waiting state cancels and cannot start a second backup.
- The assertions never seen failing are guards that are right by reading; none is a gap.
- The points the build could only read hold. That WorkManager runs its workers in the app's process is general knowledge; what it records on a stop or a replace was not observed.
- Package `preferences`: 481 covered lines, or 476 when the five timing lines are missed. The fifth new line is `Preferences.java:205`, reached by `autoBackupOn_regularScheduleNever_backsUp`.

## Phase Completion Report
---
story_id: "U-086"
phase: "code-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-086/review-code.md"
story_status: "review"
current_build_phase: "validation"
blockers: 0
warnings: 0
errors: []
notes: "Pass 2. Blocker 0, Should 0, Could 2 (C-3 new; C-2 handed to U-085), Observation 4 (O-7 new; O-1, O-2 handed to U-085; O-5 orchestrator). S-1 and C-1 closed. Before the commit: delete evidence/tools/__pycache__."
---
