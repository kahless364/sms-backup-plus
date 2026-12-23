---
artifact_type: qa-results
story_id: "U-080"
verdict: "PASS"
agent: "QA Analyst"
timestamp: "2026-12-23T00:03:00Z"
ac_total: 9
ac_passed: 9
ac_failed: 0
tests_run: 845
tests_passed: 843
---

# QA Validation: U-080

Verdict: PASS

Subject: commit `818ebb06`, start commit `aaefb4e8`. All nine criteria are met. One clerical item is open for the orchestrator before the story closes: the figures that AC-6 and AC-7 want in the story's Implementation Notes are so far only in the implementation log (finding F-1).

Short names: `SZ` = `app/src/test/java/com/zegoggles/smssync/service/SmsBackupRecordSizeTest.kt`, `OV` = `LateVisibleSmsOverlapAndGuardsTest.kt` and `FX` = `LateVisibleSmsFixtures.kt` in the same folder; `DTP` and `SBW` = `DataTypePreferences.java` and `SmsBackupWindow.java` in `app/src/main/java/com/zegoggles/smssync/preferences/`. Line numbers are at `818ebb06`. `E/` = this story's `evidence/` folder.

## Gate Run of Record

`git status --short -- app gradle README.md` was empty before and after the run. `app/build/test-results` was deleted first. One Gradle command was run, in the foreground, with the five gate tasks.

| Item | Result |
|------|--------|
| Start and end (UTC) | 2026-12-23T00:00:30Z to 00:01:55Z |
| Build line | `BUILD SUCCESSFUL in 1m 24s`, `exit=0` |
| Tasks | `testDebugUnitTest`, `assembleRelease`, `jacocoTestReport` and `jacocoTestCoverageVerification` executed; `assembleDebug` UP-TO-DATE |
| JUnit totals | 91 files, 845 tests, 0 failures, 0 errors, 2 skipped (as expected) |
| Skipped | `AppTest#shouldGetVersionName`, `AuthPreferencesTest#u012_robolectricSmoke_encryptedPrefsSecretStore_migrateFromPlaintext` |
| **Size test, own case time** | **4.581 s** (limit 60 s). `case_time.py` printed `time=4.581 pass`, `result=ok`, exit 0; the XML attribute, read separately, is `time="4.581"` |

JaCoCo printed that the class files of `MainActivity` do not match the execution data. The same kind of warning is in earlier stories' records (for example U-075's `qa-results.md:40`). It is not caused by this story.

## Counts

| Check | `aaefb4e8` | `818ebb06` |
|-------|-----------|-----------|
| `@Test` by the count rule | 845 | 845 |

## Acceptance Criteria Results

| AC | Status | Evidence |
|----|--------|----------|
| AC-1 in-memory preferences | PASS | (a) `OV:302` is `internal class`, still in that file; the comment `OV:298-300` names the record-size test; the diff of `OV` is `+4 -4`, declaration and comment only. (b) One object at `SZ:34`, passed to every backup at `SZ:45`. Count through `Preferences(h.context, memory).dataTypePreferences` (`SZ:35`, `:46`), length through `memory.getString` (`SZ:47`). Neither `h.dataTypePreferences` nor the default file is read; the first appears only in a comment (`SZ:19`) |
| AC-2 same scale, real worker | PASS | `SZ:40` 200 runs; `SZ:42-44` 50 SMS each, 1 s apart; `SZ:41` groups `W_MS + HOUR` apart (7 h, with W = 6 h, `FX:45-47`), so in date order. `SZ:45` reaches `BackupWorker.doWork` through `FX:436-447`. `SZ:55-56` assert 10,000 appends and no duplicate `smsId`. Passed in my gate |
| AC-3 stricter assertions | PASS | `SZ:48` asserts exactly 50 inside the loop, so after each of the 200 backups. `SZ:50-53` compare count and length with backup 2 for backups 3 to 200. All three messages contain `$run` |
| AC-4 fails without pruning | PASS | Judged by reading, not re-run. `E/M-L13a-cases.txt`: 33 cases, 4 failures: size test, B22, W3, W6, the plan's expected set and U-070's recorded set. `E/M-L13a-messages.txt`: "record entries after backup 2 / expected: 50 / but was : 100". This agrees with the code: with `SBW:167` always returning, nothing leaves the record |
| AC-5 fails without the upload write's prune | PASS | Judged by reading, not re-run. `E/M-U80-cases.txt`: 33 cases, 2 failures: size test and B22, the expected set; same message at backup 2 with 100 entries. This agrees with the code: `DTP:121` is the only prune on the upload path of this test. W3 and W6 pass because they do not use that line |
| AC-6 cause measured first | PASS, recording clause open (F-1) | `E/I1-measure.txt`, after a warm-up, 20 backups a side: real file 9036 ms in total, 8533 ms (94 %) inside 1000 commits; in memory 190 ms in total, 0 ms in 1000 commits. The file writes are the cause. Two clocks agree (9228 ms each). Order: the measurement XML is stamped 23:51:47Z, the first run of the changed test 23:52:54Z. The temporary class is in no commit: `git log --name-only` lists only `OV` and `SZ`, `git grep` at the commit finds nothing, and `git log --all` knows no such file. The test it preceded is `SZ:31` |
| AC-7 time | PASS, recording clause open (F-1) | 4.581 s in my gate for `SZ:31`; developer 5.158 s in the full gate and 14.296 s beside one other class. All are under 60 s. Before: 98.06 s (`E/I0-time.txt`). Gate duration 2 min 39 s before, 1 min 41 s after; the test task ran in both |
| AC-8 nothing else changes | PASS | `git diff --name-only aaefb4e8..818ebb06 -- . ':!sdlc'` lists exactly `OV` and `SZ`. Same blob at both commits for `FX` (`e00ce4bb`), `app/build.gradle` (`49946fa0`), root `build.gradle`, `SBW` and `DTP`. Floors (from `app/build.gradle:359`) therefore did not move, and the verification task passed |
| AC-9 count and gate | PASS | 845 and 845. Gate exit 0 at the end commit (my run) and at the start commit (developer's `E/I0-gate.txt`, `E/I0-totals.txt`; I did not repeat it). Skipped 2 and 2. Real-file cover remains: `LateVisibleSmsBackupTest` and `LateVisibleSmsRegressionTest` are unchanged, both named tests pass, and `FX:436` still uses the default file when no object is passed |

**Integration criteria: NOT APPLICABLE.** The story creates no component and changes no production call site or signature; the diff confirms it. There is no device criterion.

## The Before Time: 98 s, Not 281 to 328 s

What the evidence shows:

- **It is the same test and the same record code.** `SZ` had one blob (`41b8141b`) from U-070 to the start commit. `SBW` and `DTP` have the blobs named in U-070's mutation log.
- **The drop came before this story, and before U-075's code change.** U-075's baseline gate at `806b0f99`, started after 22:11Z on 2026-12-22, took 4 min 6 s (246 s) in all with the test task executed. That is less than the 281.3 s of the size test alone in U-070's QA run.
- **The 98 s fits this story's own measurement.** 8533 ms for 1000 commits is about 8.5 ms each, or about 85 s for 10,000.
- **Start-up does not explain it.** The measurement bounds start-up and warm-up together at 9.5 s; the gap is over 180 s.

So the difference came from the conditions of the runs, not from the test or the record code. **Which condition cannot be established:** no record of machine load, disk state or antivirus activity exists for either run.

It matters for no criterion. AC-7 judges only the time after the change, AC-6 judges shares measured side by side in one run, and AC-7's before figure is a record. It does affect one statement: the saving is about 93 s on this machine as it was that day, not the "about five minutes" of the story's introduction (F-2).

## Requirement Traceability

| Referenced doc | Scope in doc | Scope implemented | Gap |
|----------------|--------------|-------------------|-----|
| REQ-MODERNIZATION-020 AC-23 (`:306-311`), test evidence | 200 backups of 50 SMS, date order, groups more than W apart, size after the 200th no larger than after the 2nd | `SZ:40-54`, and the bound now holds after every backup from the 3rd | None |
| Design documents | None referenced | Not applicable | None |

## Capabilities Inventory Verification

| Capability | Status in log | Verified at | Result |
|------------|---------------|-------------|--------|
| Robolectric, SDK 29, test name | RETAINED | `SZ:22-23`, `:31` | PASS |
| 200 x 50, date order, spacing, addresses, bodies | RETAINED | `SZ:37-44` | PASS |
| Real worker | RETAINED | `SZ:45`, `FX:447` | PASS |
| Count and length read after each backup | RETAINED | `SZ:46-47` | PASS |
| 200th no larger than 2nd | RETAINED, widened | `SZ:49-53` | PASS |
| 50 entries after backup 2 | RETAINED, widened | `SZ:48` | PASS |
| 10,000 appends, no duplicate | RETAINED | `SZ:55-56` | PASS |
| Record written to the real file in this test | INTENTIONALLY REMOVED | Story AC-1 (b); cover kept by the tests AC-9 names | Valid |

## Integration Path Verification

| Component | Entry point | Path | Result |
|-----------|-------------|------|--------|
| Changed test | `:app:testDebugUnitTest` | `SZ:45` to `FX:430`, `FX:436` (injected `Preferences`), `FX:447` `doWork`, `DTP:106-129` (one commit per write), `OV:333` | PASS |
| `InMemorySharedPreferences` | Two test users | `OV:188` (lock test) and `SZ:34` | PASS |

No production component is new or changed.

## Behavioral Contract Verification

| Contract | Expected | Actual | Result |
|----------|----------|--------|--------|
| The double behaves as before | Body unchanged | The diff touches no line of the body; `recordLock_twoThreadsWithSeparatePreferences_everyEntryIsKept` passes | PASS |
| Reader and worker share one store | Same object | `SZ:34`, `:35`, `:45`, `:47` | PASS |
| An empty record cannot pass | Fails | `SZ:48` requires exactly 50 | PASS |

## Edge Cases

- **Reading the wrong store:** count would be 0, and `SZ:48` fails at backup 1.
- **Comparison values never set:** they start at -1 (`SZ:38-39`) and are set at run 2, before their first use at run 3.
- **Pruning 1 ms too wide (M-L13 (b)):** not detected by this test, as the story says; U-070's log records B22, W3 and W6 catching it.

## Runtime Claims

The log lists none. The one claim that needed execution, the cause of the cost, has its design (plan 3.3) and raw output (`E/I1-measure.txt`).

## Regression Look

| Class | Tests | Result in my gate |
|-------|-------|-------------------|
| `LateVisibleSmsOverlapAndGuardsTest` (U-070, the six follow-up tests) | 6 | all pass |
| `LateVisibleSmsBackupTest` | 26 | all pass |
| `LateVisibleSmsSkipResetRestoreTest` | 11 | all pass |
| `LateVisibleSmsRegressionTest` | 3 | all pass |
| `BackupQueryBuilderWindowTest` | 3 | all pass |
| `SmsBackupWindowTest` | 6 | all pass |
| `BackupWorkerForegroundTest` (U-075) | 12 | all pass |
| `RestoreWorkerForegroundTest` (U-075) | 5 | all pass |

Line coverage per package equals U-075's final record (`U-075/evidence/I6-jacoco-packages.txt`) except `service`, 1080 of 1239 lines against 1079. Every floor is met: `service` 87.2 %, `mail` 72.5 %, `auth` 78.7 %, `preferences` 81.8 %.

## Findings

| # | Severity | Finding | Action |
|---|----------|---------|--------|
| F-1 | Low | AC-6 and AC-7 want the figures in the story's Implementation Notes; the notes do not have them yet. They are complete in `implementation-log.md` ("Block for the story's Implementation Notes"). Plan section 9 item 2 gives the copying to the orchestrator; U-075's QA handled the same case as Low | Orchestrator: copy the block before the story is set to done |
| F-2 | Info | The story's "about five minutes" does not describe the machine at the start commit (98 s). The commit title already uses 98 s | When copying the notes, keep the 98 s and the sentence that the reason is unknown |

No finding is medium or higher.

**Not verified by me:** the two injections and the start-commit gate were not repeated; they are judged from the developer's evidence.

Verdict: PASS

## Phase Completion Report
---
story_id: "U-080"
phase: "validation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-024/U-080/qa-results.md"
story_status: "review"
current_build_phase: "null"
ac_passed: 9
ac_total: 9
tests_run: 845
tests_passed: 843
errors: []
notes: "Before the story is set to done, copy the figures block from implementation-log.md into the story's Implementation Notes (F-1, Low)."
---
