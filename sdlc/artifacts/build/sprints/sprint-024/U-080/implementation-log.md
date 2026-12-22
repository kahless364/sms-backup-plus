---
artifact_type: implementation-log
story_id: "U-080"
verdict: "PASS"
agent: "Developer"
timestamp: "2026-12-22T23:58:47Z"
files_changed: 2
files_created: 20
tests_added: 0
tests_passing: 843
---

# Implementation Log: U-080

## Summary

The 200-backup record-size test now gives its backups preferences held in memory. Its own case time in the full gate went from 98.06 s to 5.158 s (14.296 s when run with one other class), against a limit of 60 s. The test is stricter (exactly 50 entries after every backup), still fails at backup 2 under both injections, and no production file changed. The plan's steps I0 to I4 were run as written, with six Gradle runs. No stop row (D1 to D9) fired. Nothing was committed, staged, stashed or pushed.

## Block for the story's Implementation Notes

- `START` = `aaefb4e8db9015ff8b71a06cf888ea32e306c3c7` (closes U-075).
- `C0` = 845 `@Test` at `START` and in the final working tree. `T0` = 845 tests, `S0` = 2 skipped, 0 failures, 0 errors; the final gate shows the same figures.
- Measurement (I1, `evidence/I1-measure.txt`), 20 backups of 50 SMS a side:
  - `side=real backups=20 appended=1000 commits=1000 applies=0 total_ms=9036 commit_ms=8533 commit_percent=94`
  - `side=memory backups=20 appended=1000 commits=1000 applies=0 total_ms=190 commit_ms=0 commit_percent=0`
  - `clocks nano_ms=9228 wall_ms=9228`
  - `cause=confirmed memory_200_backups_ms=1908`
- Start-up bound (start-up and warm-up together): case time 18.748 s minus `nano_ms` 9.228 s = 9.52 s.

| Figure | Before (I0) | After |
|--------|-------------|-------|
| Size test case time, full gate | 98.06 s | 5.158 s (I4) |
| Size test case time, run with the lock-test class only | not run | 14.296 s (I2) |
| Gate duration | 2 min 39 s | 1 min 41 s (I4) |

The two gate durations are not like for like: `:app:assembleRelease` ran in I0 and was UP-TO-DATE in I4. The test task ran in both. Only the case time is judged.

The before figure (98 s) is much lower than the 281.3 s and 327.7 s recorded for U-070. The reason was not investigated. It agrees roughly with the measurement: 8533 ms in 1000 commits is about 8.5 ms a commit, or about 85 s for 10,000.

- Failing sets (I3, `evidence/mutation-log.md`, 33 cases each run):
  - M-L13a: 4 failures, as expected: Z1 (the size test, at backup 2 with 100 entries), B22, W3, W6.
  - M-U80: 2 failures, as expected: Z1 (at backup 2 with 100 entries), B22.

## Files Modified

| File | Change | Final blob |
|------|--------|------------|
| `app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsOverlapAndGuardsTest.kt` | `InMemorySharedPreferences` is `internal`; its comment names the second user. Body unchanged | `f8daee05a6c810675079bd6b21ce031eea6d758d` |
| `app/src/test/java/com/zegoggles/smssync/service/SmsBackupRecordSizeTest.kt` | Whole file as plan 3.2: in-memory preferences, stricter assertions, messages that name the backup | `29fc6f0b0e293f9aad90c71d98f6dd15f84b260c` |

## Files Created

All under `sdlc/artifacts/build/sprints/sprint-024/U-080/`: this log, and in `evidence/`: `tools/anchor_check.py`, `tools/case_time.py`, `I0-start.txt`, `I0-gate.txt`, `I0-totals.txt`, `I0-time.txt`, `I1-measure.txt`, `I1-time.txt`, `I2-cases.txt`, `I2-time.txt`, `mutation-log.md`, `M-L13a-cases.txt`, `M-L13a-messages.txt`, `M-U80-cases.txt`, `M-U80-messages.txt`, `I4-gate.txt`, `I4-totals.txt`, `I4-time.txt`, `I4-final.txt`.

The temporary class `TemporaryRecordWriteCostTest.kt` was deleted at I1 step 5; it was never staged.

## Capabilities Inventory

Original `SmsBackupRecordSizeTest.kt` (blob `41b8141b9dc7ea3915652e3d45223171d0392e3c`). Line numbers are in the new file.

| Capability of the original | Status |
|----------------------------|--------|
| Robolectric, SDK 29; test name | RETAINED, lines 22-23 and 31 |
| 200 backups of 50 SMS, date order, groups `W_MS + HOUR` apart, same addresses and bodies | RETAINED, lines 37-44 |
| Each backup through `BackupWorker.doWork` | RETAINED, line 45 |
| Entry count and serialised length read after each backup | RETAINED, lines 46-47, from the in-memory object |
| Count and length after backup 200 no larger than after backup 2 | RETAINED and widened to every backup from the 3rd, lines 49-53 |
| 50 entries after backup 2 | RETAINED and widened to every backup, line 48 |
| 10,000 appends, no duplicate `smsId` | RETAINED, lines 55-56 |
| The record written to the real preferences file | INTENTIONALLY REMOVED from this test (story AC-1 (b)); other U-070 worker tests keep that cover (AC-9) |

`InMemorySharedPreferences`: only its visibility and comment changed. Its other user, the record-lock test (`LateVisibleSmsOverlapAndGuardsTest.kt:188`), passed in I2 and in the I4 gate.

## Test Results

| Run | Step | What | Result |
|-----|------|------|--------|
| 1 | I0 | Gate at `START` | exit 0; 91 result files, 845 tests, 0 failures, 0 errors, 2 skipped |
| 2 | I1 | Temporary measurement class | exit 0; 1 case passed |
| 3 | I2 | Size test and `LateVisibleSmsOverlapAndGuardsTest` | exit 0; 7 cases, 7 passed |
| 4 | I3 | M-L13a, 33 cases | exit 1 as intended; 29 pass, 4 fail |
| 5 | I3 | M-U80, 33 cases | exit 1 as intended; 31 pass, 2 fail |
| 6 | I4 | Final gate | exit 0; 91 result files, 845 tests, 0 failures, 0 errors, 2 skipped |

## Regression Results

- The final gate ran `assembleDebug` (UP-TO-DATE), `testDebugUnitTest`, `jacocoTestCoverageVerification`, `assembleRelease` (UP-TO-DATE) and `jacocoTestReport`, exit 0.
- Under `app/` and the build files, `git status` shows only the two test files as modified (`evidence/I4-final.txt`).
- `LateVisibleSmsFixtures.kt`, `SmsBackupWindow.java` and `DataTypePreferences.java` have their `START` blobs.

## Integration Path

No production code is new. The changed test is run by `:app:testDebugUnitTest`; it reaches `BackupWorker.doWork` through `LateSmsHarness.backup(transport, sharedPreferences = memory)`.

## Runtime Claims

None. The story makes no claim in the five classes of the live-verification checklist. The run time and the cause of the cost are recorded as measured figures above.

## Notes

### Substitutions and deviations

- The work folder `u080-work` is in the session's scratch folder, outside the repository.
- The result and `restored:` paragraphs of `mutation-log.md`, and the M-U80 entry, were appended with a short inline Python script (UTF-8, LF), not with the Edit tool as plan section 10 item 3 asks for file changes. No code file was changed that way.
- In each injection, the Gradle run, the restore by `cp` and the hash and porcelain checks were one shell call, so the restore followed the run at once. The time in a `restored:` line is when the line was written, shortly after the restore.
- In the final checks Git printed "LF will be replaced by CRLF" for the two test files. Both had no CRLF line at `START` (pristine copies) and have none now.

### Seen, not touched

At the end of the session `git status` also showed as modified `U-077-sms-received-receiver-removed.md`, `U-078-incoming-backup-delay-text-corrected.md` and `sprint-plan.md` under `sdlc/artifacts/build/sprints/sprint-025/`. They were not in the status at session start, and this story did not edit them. The orchestrator should keep them out of this story's commit.

### Not verified

- AC-6's history check and AC-8 and AC-9 at a commit `<end>`: nothing is committed yet. They were checked on the working tree (plan section 9, item 1).
- How much of the 14.296 s in I2 is start-up, and whether the size test was the first case of its JVM in either run.
- Why the before figure is lower than U-070's recorded times.
- M-L13 (b) was not run, as the plan says.

## Phase Completion Report
---
story_id: "U-080"
phase: "implementation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-024/U-080/implementation-log.md"
story_status: "in-progress"
current_build_phase: "code-review"
files_changed:
  - "app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsOverlapAndGuardsTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/SmsBackupRecordSizeTest.kt"
tests_run: 845
tests_passed: 843
errors: []
---
