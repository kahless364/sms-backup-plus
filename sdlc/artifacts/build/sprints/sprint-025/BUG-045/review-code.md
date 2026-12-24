---
artifact_type: review-code
story_id: "BUG-045"
verdict: "PASS"
agent: "Code Reviewer"
timestamp: "2026-12-24T20:45:00Z"
blockers: 0
warnings: 1
---

# Code Review: BUG-045 (Pass 2, Amendment A2)

## Verdict: PASS

S-1, S-2, C-1 and C-2 are closed. The delta brings no new finding, and nothing has to change before the commit. One Should stays open (S-3): it is a sentence for the bug records, not code.

| Aspect | Status |
|--------|--------|
| AC-1 to AC-5, AC-7, IC-1 | Met |
| AC-6 (device) | Open, the orchestrator's; not run by the developer |
| Production code | The blob reviewed in pass 1 |
| Runtime claims | Two, each with an adequate probe; unchanged since pass 1 |

**Reviewed state.** HEAD `a569a1e4`, nothing staged.

| File | Blob |
|------|------|
| `MainViewModel.kt` | `b70e0d004e177af6b3167c934e5537b9e0150324`, numstat `12 4` (unchanged) |
| `FinishedRunScreenTest.kt` | `058d5e90d46e5d6e30f244afd651e673aeead9fd` |
| `plan.md` | `4e615011f9988e021aafc0c3836682d823331960` |
| `evidence/tools/bug045.py` | `3c1a164d44c56b0418b73e2db296d0e1f74a893d` |

## Findings

### Blockers

None.

### Warnings

- **S-3 (Should, open, the orchestrator's at the close). A backup's count is that of its last attempt.** `BackupWorker.kt:377` starts it at 0 on each pass, so items uploaded before a retry (`:323-326`) or before a renewed login (`:520-532`) are missing. **Do:** add this to ruling 188's note in the bug record, which names only the restore, and to the low bug record that the ruling asks for. The plan (sections 2 and 10) and the log now say it. — Classification: defer-justified — the cure is in the worker, which IC-1 leaves unchanged

### Observations

- **O-1 (open, the orchestrator's).** If the app loses the default-SMS role during a restore, a rejected insert could be counted as one restored item (`RestoreWorker.kt:461-463`). General knowledge of Android, not verified. **Do:** one line in BUG-036 or BUG-040. — Classification: defer-justified — worker behaviour, unverified, outside this work item
- **O-2 (open, the orchestrator's).** The limit is read when the text is made (`StatusPreference.java:347`), so a limit set later to exactly the last count turns "Successfully backed up N items." into the limit text. **Do:** one line in the low bug record. — Classification: defer-justified — existing rule of the text, for the later screen story
- **O-3 (recorded, no action).** Each test leaves two worker threads and two in-memory databases open, as the older tests do. — Classification: defer-justified — existing fixture pattern
- **O-4 (recorded, no action).** These have no test that would see a fault: the restore's running, failed and cancelled branches, the cancelled backup's counts, the number of duplicates. — Classification: defer-justified — unchanged code, kept so by AC-5

## 1. S-1 and C-1: the Wait

**S-1 is closed.** `waitUntil` waits `3 * TURN_LIMIT_MS`, 30 s, and its comment says why. `TURN_LIMIT_MS` itself is unchanged.

How much of the first test can lie inside the wait, from the result files of the last end gate (classes that started in fresh processes at the same moment):

| Class, first Robolectric test | Pass 1's gate | Last gate |
|-------------------------------|---------------|-----------|
| `PreferenceTitlesTest` (Robolectric's start) | 4.8 s | 6.2 s |
| `AppSettingsEventTest` (the same, and the mocking library) | 7.2 s | 8.9 s |
| `FinishedRunScreenTest` (the same, set-up **and the wait**) | 10.4 s | 12.2 s |
| Left for set-up and wait together | 3.2 s | 3.4 s |

The slower gate slowed the start-up; the remainder hardly moved. So at most about 3.4 s of the 12.22 s lie inside the wait, and 30 s leave a factor of about nine. That is enough. It is an inference, as before: it assumes that the start costs the same in each process.

**A hung run still ends.** Ten waits in the class (the held test has two), 30 s each: five minutes at worst, and the start. The held test opens its gate after its first wait in every case, and the gate itself waits 120 s.

**C-1 is closed.** `waitForTheEnd` asserts after the wait that the state is a finished one, and names the state.

- **Can it fail a correct test?** Only if the run needs more than 30 s. A finished state does not become unfinished again: the observer cancels itself at the end.
- **Can it stay silent for a run that did not end?** No. All nine tests pass through it, and it comes before the cast to `RestoreState`, so the misleading `ClassCastException` is gone. The held test's first wait still returns silently, which is right: its text is asserted afterwards.

## 2. The Evidence of Session 1 Stands

`State.isFinished()` (`State.java:87`) is true for every state that is neither `INITIAL` nor one of the six running ones. `ERROR`, `FINISHED_BACKUP` and `FINISHED_RESTORE` are therefore finished.

| Run | State the failing test had read | New assertion |
|-----|--------------------------------|---------------|
| Red run, M-1, M-2, M-3, M-5, M-6 | `FINISHED_BACKUP` or `FINISHED_RESTORE` | passes |
| M-4 (default -1) | `FINISHED_BACKUP -1 of 0` | passes; it looks at the state, not at the count |
| M-7 (default -2) | `FINISHED_RESTORE -2 of 0` | passes, for the same reason |
| M-8 and the failed-backup test | `ERROR 3 of 0`, `ERROR 0 of 0` | passes |

The tests that passed had read a finished state as well, because their expected texts begin with one. So no failing set and no failure text can have changed, and **M-1 alone is a fair spot check**: it is the defect itself, and it shows that a wrong count still reaches the comparison. The restore side was not repeated; its tests go through the same function. The new assertion has never been seen failing; the log says so.

## 3. S-2: the Range

Closed. The plan (step I4, row D9, the hand-overs to U-085, QA and BUG-039), the tool and the log all give **390 to 420 of 1023**, the 30 named lines, and `StatusPreferenceFlowHelper.kt:34` as certain. 389 and 419 remain only where the old figure is quoted as old.

The last gate read 419. The coverage report agrees: one of the 30 lines missed, `MainViewModel.kt:312`, and 420 - 1 = 419. `StatusPreferenceFlowHelper.kt:34` is covered again; only its line 45 is missed.

## 4. C-2: the Figures

Closed. The log says which figures of session 1 were read from the console or the result files and not saved. Checked in "Session 2":

| Figure in the log | Evidence |
|-------------------|----------|
| First test 6.957 s, 7.118 s, 12.22 s; class 9.008 s, 9.657 s, 17.645 s | The same in `I5-class.txt`, `M-1-a2.txt`, `I5-gate.txt`; the last also in the result file |
| End gate: 107 files, 1058 tests, 0 failures, 0 errors, 2 skipped; 1 min 54 s | `I5-gate-totals.txt`, `I5-gate.txt`; file and test counts also from the result files |
| `activity` 419 of 1023, `:312` missed; `preferences` 481 of 574, `service` 1474 of 1645 | `I5-gate-lines.txt`, `I5-gate-coverage.txt`; `activity` also from the coverage report |
| M-1 again: 58 s, `exit=1`, four planned tests, "0 of 0 … no items" | `M-1-a2.txt` |

The debug APK has the same hash as in session 1, which fits an unchanged production source.

## 5. Nothing Else Moved

- `git status` shows under `app/` only the changed `MainViewModel.kt` and the new test. No older test, build file or worker differs.
- **The tool.** New are `retest`, `times`, the range in the printed line of `cover end`, and the new test blob. The injections with their blobs, the expected failures, the expected texts, the line sets and `judge` read as the evidence requires; the plan states that the injections are unchanged. Nothing in it could judge a run wrongly:
  - `retest` checks both blobs before the edit and the test's blob after it.
  - A run that did not end is reported as `BAD` in every mode, because the planned text is then missing.
  - The range is printed and not judged; `times` only prints.

## 6. Pass-1 Findings

| Finding | State |
|---------|-------|
| S-1, S-2, C-1, C-2 | Closed |
| S-3, O-1, O-2 | Open, the orchestrator's, for the bug records at the close |
| O-3, O-4 | Recorded, no action |

## Checklists

- [x] Production change follows existing patterns; no signature changed, no dead code (pass 1; same blob)
- [x] Tests cover the change, and each criterion's test can fail
- [x] Capabilities inventory complete; key names agree between workers and view model
- [x] Runtime claims: two, both with probe, output and stated limits; UNVERIFIED (escape-hatch) claims: None
- [x] No statement in the log reads better than its evidence

## What I Did Not Check

- Nothing was run: no build, no test, no device.
- The split between set-up and wait is inferred, not measured.
- No wait has been seen running out, by anyone.

## Pass 1

Verdict PASS, 2026-12-24, on test blob `aaccd8d4…`. Blocker 0; Should 3 (S-1 to S-3); Could 2 (C-1, C-2); Observation 4 (O-1 to O-4). Its results on the production code still hold, because the blob is the same:

- Every count goes into the right field, and the screen prints only true numbers, with the exceptions already named: the duplicates (ruling 188), S-3 and O-1, and a resumed restore, whose number is that of its last attempt (accepted in the record).
- A success without data gives 0 and "no items"; `Data.getInt` of WorkManager 2.9.1 returns the default for a missing key or another type.
- No other reader of the counts changes its behaviour.
- The other branches, the waiting state and both workers are unchanged.

## Phase Completion Report
---
story_id: "BUG-045"
phase: "code-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/BUG-045/review-code.md"
story_status: "in-progress"
current_build_phase: "security-review"
blockers: 0
warnings: 1
errors: []
notes: "Pass 2. S-1, S-2, C-1, C-2 closed; no new finding. Open: Should 1 (S-3), Observation 4 (O-1, O-2 to carry into bug records; O-3, O-4 recorded). AC-6 (device) open."
---
