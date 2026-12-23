---
artifact_type: qa-results
story_id: "U-079"
verdict: "PASS"                        # PASS | FAIL
agent: "QA Analyst"
timestamp: "2026-12-23T01:28:42Z"
ac_total: 18
ac_passed: 17
ac_failed: 0
ac_not_applicable: 1
tests_run: 881
tests_passed: 879
---

# QA Validation: U-079

Subject: commit `9d4e48bf`, start `50480439`. `HEAD` was `9d4e48bf`, and `git status --short -- app gradle README.md` was empty before the first run and after the last.

Short names: `Window` = `app/src/main/java/com/zegoggles/smssync/preferences/SmsBackupWindow.java`; `Prefs` = `.../preferences/DataTypePreferences.java`; `Fetcher` = `.../service/BackupItemsFetcher.java`; `BW` = `.../service/BackupWorker.kt`; `Converter` = `.../mail/MessageConverter.java`; `Test` = `app/src/test/java/com/zegoggles/smssync/service/SmsBinaryColumnTest.kt`; `Fix` = `.../service/SmsBinaryColumnFixtures.kt` beside it. Line numbers are at `9d4e48bf`.

## Verdict: PASS

Verdict: PASS

17 of 18 criteria pass (16 acceptance, 2 integration). AC-16 is not applicable: "not run: not reachable without another app". No criterion fails. Four findings, all Low or Info.

## Gate Run of Record

`app/build/test-results` was deleted first; `MSYS_NO_PATHCONV` was not set; no daemon was running.

`./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport`

| Item | Result |
|------|--------|
| Start, end | 2026-12-23T01:24:47Z, 2026-12-23T01:26:20Z |
| Build line | `BUILD SUCCESSFUL in 1m 31s`, `154 actionable tasks: 6 executed, 148 up-to-date`, `exit=0` |
| JUnit, summed from the XML | 94 files, **881 tests, 0 failures, 0 errors, 2 skipped** |
| Skipped | `AppTest.shouldGetVersionName`; `AuthPreferencesTest.u012_robolectricSmoke_encryptedPrefsSecretStore_migrateFromPlaintext` |
| Lock-file error (ruling 118) | did not occur; the gate was not repeated |
| Downloads, verification failures | no such line in the log |

`testDebugUnitTest`, `jacocoTestReport` and `jacocoTestCoverageVerification` executed. The compile tasks were up to date: Gradle found the developer's last build made from the same inputs.

## Counts

| Check | `50480439` | `9d4e48bf` |
|-------|-----------|------------|
| `@Test` by the count rule | 864 | 881 |
| `@Ignore` lines under `app/src/test` | 6 | 6 |
| The three AC-12 lines in `BW` | 1, 1, 1 | 1, 1, 1 |

- `git diff 50480439 9d4e48bf -- app/src/test | grep -c '^-[^-]'` prints `0`: no test line was deleted.
- The 17 new cases, each present and passing in my XML:
  - `ac1_binaryBody_laterBackupsSucceed_rowUploadedOnce`, `ac1_binaryAddress_laterBackupsSucceed_rowUploadedOnce`
  - `ac2_binaryBody_rejectedRow_firstRun_recordedAndTheRestUploaded`, `ac2_binaryBody_rejectedRow_laterRun_recordedAndTheRestUploaded`
  - `ac2_binaryAddress_rejectedRow_firstRun_recordedAndTheRestUploaded`, `ac2_binaryAddress_rejectedRow_laterRun_recordedAndTheRestUploaded`
  - `ac3a_upgradeSeeding_binaryRowsNotUploaded_newSmsUploaded`, `ac3b_skip_binaryRowsNotUploaded_laterSmsUploaded`
  - `ac3c_entryAboveTheWatermark_binaryRowsUploadedOnce`, `ac3d_binaryRowsVisibleLate_uploadedOnce`
  - `ac4_firstRun_binaryBody_uploadedWithTheBlobText`, `ac4_firstRun_binaryAddress_uploadedWithTheBlobText`
  - `ac5a_normalRows_keysUnchanged`, `ac5b_binaryCells_sameKeyAsTheConvertedRow`, `ac6_binaryDate_noKey`, `ac7_anotherException_isNotAbsorbed`
  - `p1_realBlobInADatabase_throwsTheCaughtType_andGivesTheBlobKey`

## Injections Re-applied by QA

Each run: `./gradlew --console=plain :app:testDebugUnitTest --tests com.zegoggles.smssync.service.SmsBinaryColumnTest`, after deleting `app/build/test-results`. File: `Window`.

| | M-B1 | M-B5 |
|--|------|------|
| Blob before | `5b2679bfc4ee671d630a796b3e8ee6bbc5e0d6ea` | the same |
| Edit | `return "[BLOB]";` to `throw e;` | `catch (SQLiteException e)` to `catch (RuntimeException e)` |
| Blob while applied | `1d60f3197fbb9a14e588af778f65d1155f4173ff` (plan: `1d60f319…`) | `1df3536d85011b6edeb10dc5ae34e22a083315a3` (plan: `1df3536d…`) |
| Expected to fail | 13: the red tests | 1: `ac7` |
| Observed | 17 run, **13 failed**: `ac1` ×2, `ac2` ×4, `ac3a` to `ac3d`, `ac5b`, `ac6`, `p1` | 17 run, **1 failed**: `ac7` |
| Reason | ten through `doWork`: failure reason `fixture: BLOB read as text`; `ac5b`, `ac6`: that `SQLiteException`; `p1`: the database's `Unable to convert BLOB to string` | `expected java.lang.IllegalStateException to be thrown, but nothing was thrown` |
| Restored | 01:27:52Z, blob `5b2679bf…`, status of `app` empty | 01:28:25Z, blob `5b2679bf…`, status of `app` empty |

Final proof: `git hash-object` gives `5b2679bfc4ee671d630a796b3e8ee6bbc5e0d6ea`; `git status --short -- app gradle README.md` is empty; nothing is staged. The restore wrote `Window` with CRLF (it was LF), so its sha256 no longer equals the one in the developer's log. The git blob is equal.

**The other five, judged by reading the edit against the tests and the recorded output in `evidence/mutations/`:**

| Id | Recorded | Judgement |
|----|----------|-----------|
| M-B2 (`null`) | 10 | Right. The key then holds an empty text. Uploaded rows are selected again (`ac1`, `ac3c`, `ac3d`: `SMS 2`, `SMS 3, SMS 4` and so on), and the pinned entries differ (`ac2`, `ac5b`, `p1`). `ac3a` and `ac3b` pass because seeding and look-up make the same wrong key; `ac6` because a null date also gives no key |
| M-B3 (body only) | 9 | Right. Address cases, the tests with both rows, `ac5b`, and `ac6` (the date is not the body). `p1` has a binary body and passes |
| M-B4 (address only) | 10 | Right. The mirror of M-B3, plus `p1` |
| M-B6 (null column gives `[BLOB]`) | 1 | Right. Only `ac5a` asserts the key of a row with null cells |
| M-B7 (converter's text changed) | 6 | Right. Every test that uploads a binary row fails (`ac1`, `ac3c`, `ac3d`, `ac4`). `ac2`, `ac3a` and `ac3b` upload none |

## Acceptance Criteria Results

| AC | Status | Evidence |
|----|--------|----------|
| AC-1 (later runs) | PASS | `Test:93-111`, cases `:115`, `:119`. The second run uploads exactly the new SMS, MMS and call; the third makes no transport call (`Test:106`). **Text:** `Test:108` compares date, address and body of every uploaded SMS over the runs, with `[BLOB]` once. The text comes from the message handed to the transport (`AppendedMessage.triple`). Fails under M-B1. Code: `Window:113-120`, reached from `Fetcher:91` |
| AC-2 (rejected row, four cases) | PASS | `Test:127-150`, cases `:154`, `:158`, `:162`, `:166`. The other three items are uploaded, the row's exact entry is in the record (`Test:146`), the next run makes no call (`:149`). The address cases set a contact group and type SENT. Code: `BW:372` to `Prefs:137` |
| AC-3 (a) upgrade | PASS | `Test:172-179`; code `Fetcher:166` from the seeding branch |
| AC-3 (b) Skip | PASS | `Test:183-191`; code `Fetcher:166` from `skipSms`, called at `BW:216` |
| AC-3 (c) entry above the watermark | PASS | `Test:195-203`; code `Fetcher:126` |
| AC-3 (d) visible late | PASS | `Test:207-216`, with the uploaded texts at `:214`; code `Fetcher:91`, `:110`, read through the merged cursor |
| AC-4 (first run, guard) | PASS | `Test:220-226`, cases `:230`, `:234`; exactly three uploads, `[BLOB]` in the right column. Not in the failing set of `evidence/I1-red.txt`, so it passed at the start. Also passes under my M-B1 |
| AC-5 (key) | PASS | `Test:240`, `:247`. I computed all four digests with my own script (first 16 hex digits of SHA-256 over UTF-16BE): `d6a72b9c218f03eb`, `3706ccdcb316cbe4`, `34fff912efb1ceac`, `405f39e6f69b5545`, equal to the story's. (a) passes under M-B1 (guard); (b) fails there (red) and also compares with the map form |
| AC-6 (binary date) | PASS | `Test:261`; `[BLOB]` is not a number, so the text form of `entryOf` returns null. Fails under M-B1 |
| AC-7 (only this exception) | PASS | `Test:267`; `Window:115` catches `SQLiteException` only. My M-B5 makes exactly this test fail |
| AC-8 (fixture) | PASS | Wraps the provider double: `Fix:59`, registered at `Test:40-46`. Marked cell: `getString` throws `Fix:26`, `isNull` false `:31`, `getType` BLOB `:33`. Extends `MatrixCursor`, not `CursorWrapper` (`:19`). MMS address and part queries `:117`, `:121`. Limits stated `:16`, `:56`. `LateVisibleSmsFixtures.kt` unedited; the reserved file name is not used |
| AC-9 (failing first) | PASS | `evidence/I1-red.txt`: 17 cases, 13 failed, each for the defined reason; the four guards passed. `p1` failed with `unknown error (code 0 SQLITE_OK): Unable to convert BLOB to string`. My M-B1 run reproduces the same set and message. Its trace runs from `CursorWindow.nativeGetString` through `AbstractWindowedCursor.getString` to `Window:114`, so the exception leaves the reader, not an earlier line of the test (observation A1-O-2). Labels are listed in `implementation-log.md` |
| AC-10 (each test detects) | PASS | `evidence/mutation-log.md`: 7 `APPLYING`, 7 `restored`, sets 13, 10, 9, 10, 1, 1, 6, equal to the plan. Two repeated by me, five read (above). Every new test fails under at least one (for example `Test:240` under M-B6, `Test:230` and `:234` under M-B7) |
| AC-11 (nothing else breaks) | PASS | `git diff --name-status 50480439 9d4e48bf -- app/src/test`: two lines, both `A`. U-070's 50 tests and the six follow-up tests pass in my run (see Regression Results), for example `SmsBackupWindowTest.kt:47-48` |
| AC-12 (`BW` lines) | PASS | 1, 1, 1 at both commits; `BW` is not in the diff (third line now guards `BW:372`) |
| AC-13 (smallest change) | PASS | Only `Window`, numstat `9 1`: the import (`Window:5`) and the reader (`Window:113-120`). No build, design or requirement file in the commit range. No added log line or preference key |
| AC-14 (counts) | PASS | 864 at `50480439`, 881 at `9d4e48bf`; difference 17, all in `Test:115-281`, named above; no other test change |
| AC-15 (gate) | PASS | End: my gate, `exit=0`, 0 failed, 2 skipped. Start: `evidence/I0-gate.txt` (`exit=0`) and `I0-junit-totals.txt` (864 tests, 2 skipped); I did not re-run the start. `app/build.gradle:357-365` and `:513-517` (floors) unchanged; no `@Ignore` added |
| AC-16 (device) | NOT APPLICABLE | **not run: not reachable without another app.** As the story words it; not reported as passed |
| IC-1 (one reader) | PASS | The same seven calls at both commits: `Fetcher:91`, `:110`, `:126`, `:166`, `Prefs:137` (cursor), `Prefs:117` (map), `Prefs:192` (restore values). No further call |
| IC-2 (no signature change) | PASS | The diff touches no signature (`Window:109` unchanged); `:app:assembleDebug` succeeds and no caller changed |

**Backed up once, with the text `[BLOB]`:** the uploaded text is shown by `ac1` (`Test:108`), `ac3d` (`Test:214`) and `ac4` (`Test:224`). That the next run does not upload the row again is shown by `ac1` (second run exact, third run no call), `ac3c` and `ac3d` (last assertion of each). M-B2 and M-B7 show that these fail when the two texts differ.

**Accepted limitation:** this is a section of the story, not a criterion, and no test covers it. The code agrees with its wording and the orchestrator's extension. The key is made only from date, address and body, and every binary value reads as `[BLOB]` (`Window:119`). Two rows that differ only in binary content therefore share a key, and the second is skipped once the first is recorded (`Fetcher:110`). See also F-1.

## Integration Path Verification

No new production component. The changed reader:

| Component | Entry Point | Call Path | Verified |
|-----------|-------------|-----------|----------|
| `Window:109` reader, fetch | `BW:118` `doWork` | `BW:263` `BulkFetcher.fetch`, `BulkFetcher.java:26`, look-back in `Fetcher:91`, `:110`, `:126`, `:166` | yes |
| the same, rejected row | `BW:118` | conversion loop, `BW:372` `recordExaminedSms`, `Prefs:137` | yes |
| the same, Skip | `BW:118` | `BW:203` `executeSkip`, `BW:216` `skipSms`, `Fetcher:166` | yes |

The ten red tests through `doWork` cover all three paths.

## Behavioral Contract Verification

`integration_contracts` is empty; no CNTR document applies. Contracts of the changed method:

| Contract | Clause | Implementation | Match |
|----------|--------|----------------|-------|
| `entryOf(Cursor)` | Normal, null and missing cells as before | `Window:114`, the old expression; pinned by `Test:240` | yes |
| `entryOf(Cursor)` | Binary cell gives the converter's text | `Window:119`; `Converter:233` | yes |
| `entryOf(Cursor)` | Other read failures leave the method | `Window:115`; `Test:267` | yes |
| Record | Key before the upload equals key stored after it | `Fetcher:91`, `:110` and `Prefs:117`; `Test:247` | yes |
| `doWork` | Another unhandled exception is still a failure with its reason | `BW:172-175`, unchanged | yes |

Capabilities Inventory of the log: all four RETAINED items are present at `Window:114-115` and tested. Nothing was removed.

## Requirement Scope Coverage

The story's `requirements` and `design_docs` lists are empty (its source is BUG-031, item 1). It changes no requirement; these are the related criteria.

| Requirement | Scope Item | Covered | Evidence |
|-------------|------------|---------|----------|
| BUG-031 item 1 | Binary address or body no longer stops the backup; uploaded once | yes | `Window:113-120`, AC-1 to AC-4 |
| BUG-031, other items | Outside this story | tracked | Story, "Out of scope"; stories U-082 and U-084 |
| REQ-MODERNIZATION-020 AC-7 | No row uploaded twice | yes | `Test:93-111`, `:195-216`; U-070's tests pass |
| REQ-MODERNIZATION-020 AC-13 | Skip uploads nothing and records what is visible | yes, for address and body | `Test:183-191`; a binary date is BUG-031 item 9 |
| REQ-MODERNIZATION-020 AC-18 | Upgrade | yes | `Test:172-179` |
| REQ-MODERNIZATION-015 AC-13 (CR-016) | Count rule, 0 failures, at most 2 skipped | yes | Counts; gate |

## Coverage (LINE, from my run)

| Package | All | Test classes of the package | Production only | Floor |
|---------|-----|-----------------------------|-----------------|-------|
| `preferences` | 448/547, 81.9 % | 24/24 | 424/523, 81.1 % | 0.65 (`app/build.gradle:513-517`) |
| `service` | 1152/1316, 87.5 % | 402/477 | 750/839, 89.4 % | 0.70 (`app/build.gradle:359-363`) |

All figures equal the developer's. The reader class `SmsBackupWindow$3` has 5 covered and 0 missed lines. `Window:115` (the `catch`) and `:119` (its `return`) have no missed instruction. `Window:114` has 1 of 4 branches uncovered: a cursor without the column, as before this story.

## Edge Cases

- Binary value with a null or empty neighbour: the empty address with a binary body is tested (`Test:127-150`).
- Address and body both binary: no test. By reading, the reader is called once per column and keeps no state.
- An oversized row, or an error while the cursor moves: outside the `try` by reading, so it still ends the run as before.

## Test Results

881 run, 879 passed, 2 skipped (the same two as at the start), 0 failed.

## Regression Results

- `app/build.gradle`, `gradle/`, the manifest and the proguard rules are not in `git diff --name-only 50480439 9d4e48bf`.

| Story | Test classes in my run (tests) | Result |
|-------|-------------------------------|--------|
| U-070 | `SmsBackupWindowTest` (6), `BackupQueryBuilderWindowTest` (3), `LateVisibleSmsBackupTest` (26), `LateVisibleSmsRegressionTest` (3), `LateVisibleSmsSkipResetRestoreTest` (11), `SmsBackupRecordSizeTest` (1): 50; follow-up `LateVisibleSmsOverlapAndGuardsTest` (6) | pass |
| U-074 | `BackupWorkerCancelledRunTest` (7), `WorkManagerCancelCollectorTest` (2), `RestoreWorkerCheckpointTest` (20), `RestoreWorkerIntegrationTest` (19) | pass |
| U-075 | `BackupWorkerForegroundTest` (12), `RestoreWorkerForegroundTest` (5) | pass |
| U-080 | `SmsBackupRecordSizeTest` (1), `LateVisibleSmsOverlapAndGuardsTest` (6) | pass |

## Runtime Claims

The log's inventory is declared empty, with a reason. I agree: no criterion concerns interruption, concurrency, timing, file mechanics or hooks. The one platform assumption (P-1) has a probe with raw output (`evidence/I1-red.txt`), which my M-B1 run reproduced.

## Findings

| # | Severity | Finding |
|---|----------|---------|
| F-1 | Low | I confirm code review W-2 by reading `Fetcher:94-97` and `:124-129`; it was not run. With a per-run limit, enough rejected rows sharing one key above the watermark can fill the widened LIMIT and be dropped, so later SMS are never returned. This is more than "the second is not uploaded". The mechanism is U-070's, it needs millisecond-identical rejected rows and a small limit, and before the fix such a phone failed on every run. It does not fail a criterion. Recommend adding it to the second BUG-031 story or to the accepted limitation |
| F-2 | Low | No test runs the converter on a real binary cell; `p1` (`Test:281`) checks only the new reader (code review W-1). Both call the same `getString` and catch the same type (`Window:114-115`, `Converter:230`) |
| F-3 | Info | `[BLOB]` is a literal in two classes, and only `Window:116-118` names the dependency. M-B7 shows the tests catch a drift. Accepted as SC-3 |
| F-4 | Info | My last Gradle run compiled injection M-B5, so the class files under `app/build` are not of the commit. The source is restored, and Gradle recompiles on the next build. Do not use class files from `app/build` before that. The test task built no APK |

## Unverified

- A binary value on a phone, across the provider's process boundary, with a vendor's SMS provider, or at an API level other than 29.
- The recovery of a phone that is already stuck is derived. No test starts from a record written by the old version; the code that writes that entry (`Prefs:117`) is unchanged.
- The accepted limitation and F-1 are read from the code, not run.
- The start gate, the original red run and five of the seven injections: the developer's evidence, read but not repeated.

## Phase Completion Report
---
story_id: "U-079"
phase: "validation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-079/qa-results.md"
story_status: "in-progress"
current_build_phase: "null"
ac_passed: 17
ac_total: 18
tests_run: 881
tests_passed: 879
errors: []
notes: "AC-16 not applicable (not run: not reachable without another app). Two injections re-applied, restored and proven. Findings: 2 Low, 2 Info."
---
