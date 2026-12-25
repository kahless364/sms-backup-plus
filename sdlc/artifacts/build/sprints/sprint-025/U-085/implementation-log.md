---
artifact_type: implementation-log
story_id: "U-085"
verdict: "PASS"
agent: "Developer"
timestamp: "2026-12-25T06:03:04Z"  # the last restore (M-G19); the end gate and the end checks followed it
files_changed: 9
files_created: 5
tests_added: 33
tests_passing: 1104   # whole suite at I6: 1106 tests, 0 failures, 0 errors, 2 skipped (the 2 of the start)
---

# Implementation Log: U-085

## Summary

A read of the phone's SMS that ends early is no longer taken for a complete one; a first backup with a limit per backup gets past SMS it has rejected; the first-run marker no longer replaces a restore's watermark; and the first stored SMS watermark makes the record forget the entries dated at or above it (AC-14). Every source and test file was written by the plan's tool from the plan's text; nothing was typed by hand and nothing was adjusted.

**The build is finished and ended as planned,** in three sessions. One row of the plan's decision table fired: D4, at the first run of M-H27, because of a wrong expected text in the tool (its own section below). The run was repeated after ruling 204 and is `detected`.

| Item | Value | Evidence (`evidence/`) |
|------|-------|------------------------|
| `START` | `f03483b22ffb9e25e8122a0f83fb9992b605995e`, documents only since `4b0d298e`; still HEAD at the start of session 3 | `I0-start.txt`, `I5-check-a4.txt` |
| Plan | blob `6ffd1a2bcee62d8f41a070e3ae5fa9cae6e6e250` (Amendment A4); sessions 1 and 2 worked from A3, `e99f2e1d82045ee9e15c326042458573caf87b5c` | `I5-check-a4.txt` for A4; A3's is carried over from session 2's log |
| Tool | `1289541284fcbc4ba28319c60c1a3f8e38c9c880`; sessions 1 and 2 used `11b7a63ec052668a24423dce7d731a5283a3a831` | `I5-check-a4.txt`, `I5-check.txt` |
| End gate | `exit=0`; 1106 tests, 0 failures, 0 errors, 2 skipped | `I6-gate.txt` |
| State of the tree | The complete change, **no injection applied**; nothing staged or committed | `I6-final.txt`, `mutation-log.md` |
| Injection log | 40 `APPLYING`, 40 `restored`, 39 `detected`, 1 `NOT AS PLANNED` | `I6-final.txt` |
| Saved debug APK of the end state | sha256 `ba7fd7d2c41fbf94c2dd50c459a9898d6819305abecb30299f5bcc89ce392114`; kept in the work folder the brief names | `I6-final.txt` |
| Gradle | 45 runs (16, 15, 14); none was repeated for the infrastructure (row D5), M-H27 was run twice by ruling 204; `refusal=none` after each | the file of each run |
| Rows of section 8 that fired | D4, at the first run of M-H27 | `M-H27.txt`, `I5-stop.txt` |

## The stop at M-H27, and ruling 204

**What was seen.** Session 2 ran M-H27 (the record forgets at every upload). Exactly the three planned tests failed, but the tool's verdict was `DOES NOT MATCH`. For `groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded` it looked for `but was: [checkSettings`; the failure said (`evidence/M-H27.txt`, `evidence/M-H27-texts.txt`):

```
value of: getCalls()
expected to be empty
but was : [checkSettings, openFolder, appendMessages, closeFolders]
```

Row D4 says stop, no repeat, no repair. The fault was already restored; the session ended there.

**The cause: an expected text of the tool, not the code and not a test.** The assertion at `SmsFirstRunTest.kt:150` has no message of its own. The Truth library then prints a line `value of: …` and pads the shorter key `but was` to its width, so there is a space before the colon. The planner's model lacked the library Truth reads the test's bytecode with, and so never showed that line (plan, section 12).

**What was corrected (ruling 204; plan, Amendment A4).** In the plan and its tool, two expected texts: for this test under M-H27 and for `firstRun_rejectedRowIsTriedAgain` under M-H29 the tool now asks for the two fragments `expected to be empty` and `[checkSettings`. The tool can also mark an entry in the injection log. No test file and no production file changed.

**The run repeated.** Session 3 took the corrected tool out of the plan, checked its blob, and ran M-H27 again: the same three tests failed, with the same texts, and the verdict is `detected` (`evidence/M-H27-a4.txt`). The first entry stays in `evidence/mutation-log.md` as it happened; the second is marked `(a4)`.

## Files Modified

Blobs and numstat: `evidence/I6-final.txt`. All are the plan's.

| File | Blob at the end | numstat | Why |
|------|----------|---------|-----|
| `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java` | `e8e8585eb355dd40b767cd14ccbc59b6f63173c5` | `119 35` | AC-1 to AC-6: rows read are counted against rows announced; the first run with a limit; comments |
| `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java` | `4547002f2df19af6a8ab1ee5d69872e46feeb99e` | `31 4` | AC-7 `markFirstRunDone`; AC-14 the cure; comments |
| `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` | `2d479c4dfea36440e6fa84eff57e4faa7d973400` | `3 5` | AC-7, IC-2: calls `markFirstRunDone` |
| `app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt` | `b5b89f3789c4f2fb08d4bf072045d66cb4dc213e` | `1 1` | AC-9, comment |
| `app/src/main/java/com/zegoggles/smssync/service/LateVisibleSmsCursor.java` | `5b4af203828db7b59e7cddb5a92a10298395525d` | `2 1` | AC-9, comment |
| `app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsFixtures.kt` | `6b0d64cd7e4ff4b670fad8a9edec6ca8337c4202` | `9 1` | The 60 s limit of the harness |
| `app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsOverlapAndGuardsTest.kt` | `9874c71d98f17acc61870620c0e4c182b20716c8` | `13 15` | Two tests renamed, one asks for "uploaded once", one starts from a watermark |
| `app/src/test/java/com/zegoggles/smssync/service/BackupWorkerIntegrationTest.kt` | `1775252fb3752309533e94a7eb52b8dca22ae602` | `1 1` | AC-9, comment |
| `app/src/test/java/com/zegoggles/smssync/service/RestoreWorkerIntegrationTest.kt` | `5309c92cd8e615ac9b88f4f383e69ee1abc1aabb` | `3 3` | AC-9, comments |

## Files Created

| File | Blob | Why |
|------|------|-----|
| `app/src/test/java/com/zegoggles/smssync/service/ShortReadTestFixtures.kt` | `51661f0736541122e2079044fbf4e5e083580d75` | The cursor that ends early, its provider, the second thread |
| `app/src/test/java/com/zegoggles/smssync/service/SmsShortReadTest.kt` | `5f9f08d437fa86edf8469f288d330b26ba82d9e6` | 14 tests |
| `app/src/test/java/com/zegoggles/smssync/service/SmsFirstRunTest.kt` | `cff0ae157adc9a595aeeee232fed4aa67166c2f7` | 13 tests |
| `app/src/test/java/com/zegoggles/smssync/service/SmsSelectionGapsTest.kt` | `df9e371843db2b82bb60b090c77cd11587628bdb` | 4 tests |
| `app/src/test/java/com/zegoggles/smssync/service/SmsBinaryConverterTest.kt` | `32be322a5859d712073e86a1e61dae57e06b41b0` | 2 tests |
| `sdlc/artifacts/build/sprints/sprint-025/U-085/evidence/` | | The tool (blob `1289541284fcbc4ba28319c60c1a3f8e38c9c880`) and the results named here |

**Integration path.** `BackupItemsFetcher.getItemsForDataType` (called by `BulkFetcher`) calls `getFirstRunSmsItems` (`BackupItemsFetcher.java:69`) and, through the look-back, `failIfEndedEarly` (`:172`, `:267`, `:357`); `skipSms` reaches it at `:334` and `:357`. `BackupWorker.kt:310` calls `DataTypePreferences.markFirstRunDone` (`:330`). The cure stands in `setMaxSyncedDateAfterAppend` (`:196-197`), the existing write after an upload. No existing signature that another file uses has changed.

**The five searches of change record CR-022's close-out, on the end state** (`evidence/I6-cr022.txt`): 1, 1, 5, 1 and 2 lines, as expected. The `removeIf` line stands below `if (stored <= 0 && watermark > 0) {`. The requirement is `9ce4c75c49ff1dde586e74cb7a6b5399ba57b5bd` and the design `1e6068184aa10823f23c2944c66876104bd8acb0`, both unchanged since I0.

## Test Results

| Step | Result | Gradle's time | Evidence (`evidence/`) |
|------|--------|---------------|------------------------|
| I0, baseline gate | `exit=0`; 108 files, 1073 tests, 0 failures, 0 errors, 2 skipped | 2 min 41 s | `I0-start.txt`, `I0-gate.txt`, `I0-coverage.txt`, `I0-lines.txt` |
| I1, red run on the unchanged production code | `exit=1`; 79 cases, 17 failed with the planned texts; `matches` | 59 s | `I1-red.txt` |
| I2, after part 1 (the reads) | `exit=1`; 79 cases, the 7 of part 2 still fail; `matches` | 1 min | `I2-part1.txt` |
| I3, whole suite after part 2, before any injection | `exit=0`; 112 files, 1106 tests, 0 failures, 0 errors, 2 skipped; `matches` | 2 min 9 s | `I3-suite.txt`, `I3-coverage.txt`, `I3-lines.txt`, `I3-copies.txt` |
| I4, M-H1 to M-H12 | all twelve `detected` | below | `M-H1.txt` to `M-H12.txt`, `mutation-log.md` |
| I5, session 2: check, M-H13 to M-H26 | all fourteen `detected` | below | `I5-check.txt`, `M-H13.txt` to `M-H26.txt` |
| I5, M-H27, first run | row D4, stop | 47 s | `M-H27.txt`, `M-H27-texts.txt`, `I5-stop.txt` |
| I5, session 3: check, M-H27 again, M-H28, M-H29, ten re-runs | all thirteen `detected` | below | `I5-check-a4.txt`, `M-H27-a4.txt`, `M-H28.txt`, `M-H29.txt`, `M-F….txt`, `M-G….txt` |
| **I6, end gate** | `exit=0`; 112 files, **1106 tests, 0 failures, 0 errors, 2 skipped**; `matches` | 2 min 13 s | `I6-gate.txt`, `I6-coverage.txt`, `I6-lines.txt`, `I6-final.txt`, `I6-cr022.txt` |

`@Test` by the project's count: 1073 at `START` (`I0-start.txt`), 1106 in the end state (`I6-final.txt`). The difference is the 33 tests listed below. The end count was taken from the working tree; the orchestrator repeats it after the commit.

**Coverage (covered of total lines).** I6 equals I3 in every figure. No floor and no build file changed.

| Package | I0 | I3 | I6 | The plan for the end state |
|---------|----|----|----|------|
| `activity` | 419 of 1023, `cover end OK` | 419 of 1023, `cover end OK` | 419 of 1023, `cover end OK` | 390 to 420 of 1023 |
| `mail` | 600 of 746 | 600 of 746 | 600 of 746 | 600 of 746 |
| `mail.transport` | 314 of 357 | 314 of 357 | 314 of 357 | 314 of 357 |
| `preferences` | 481 of 574 | 490 of 583 | 490 of 583 | 490 or 485 of 583 |
| `service` | 1474 of 1645 | 1514 of 1679 | 1514 of 1679 | about 1511, not below 1505, of 1679 |

### The 33 new tests

"Red" failed at I1 and "guard" passed at I1. All 33 pass at I3 and at I6, and each was seen failing under at least one injection (`I1-red.txt`, `I2-part1.txt`, `I3-suite.txt`, `I6-gate.txt`, `mutation-log.md`).

| Test | Criterion | Label | Green since | Seen failing under |
|------|-----------|-------|-------------|--------------------------------|
| `shortSeed_upgrade` | AC-1 | red | I2 | M-H1, M-H24, M-F1, M-F12 |
| `seedRowWithoutKey_isNotAShortRead` | AC-1 | guard | I1 | M-H2 |
| `shortSeed_skip` | AC-2 (a) | red | I2 | M-H1 |
| `shortNewest_skip` | AC-2 (b) | red | I2 | M-H3, M-F4 |
| `shortWindow_firstPass` | AC-3 | red | I2 | M-H4, M-F8, M-G19 |
| `shortWindow_secondPass` | AC-3 | red | I2 | M-H5, M-F8, M-F9 |
| `seedReadError_upgrade_move` | AC-4 | red | I2 | M-H6, M-H24, M-F1, M-F12 |
| `seedReadError_skip_move` | AC-4 | red | I2 | M-H6 |
| `seedReadError_upgrade_cell` | AC-4 | red | I2 | M-H7, M-H24, M-F1, M-F12 |
| `seedReadError_skip_cell` | AC-4 | red | I2 | M-H7 |
| `failedSeed_markerWrittenMeanwhile_looksBack` | AC-5 | red | I2 | M-H8, M-F12 |
| `failedSeed_skipMeanwhileSetsALaterDate_olderSmsNotUploaded` | AC-5 | guard | I1 | M-H16, M-F1 |
| `windowReadError_firstPass_failsTheFetch_cursorClosed` | gap of U-084 | guard | I1 | M-F8, M-G19 |
| `missingPermission_isNotAFailedRead` | gap of U-082 | guard | I1 | M-H13, M-H14 |
| `firstRun_limitOne_rejectedRowFirst_laterSmsUploaded` | AC-6 | red | I3 | M-H9, M-H28, M-H29 |
| `firstRun_limitOne_twoRejectedRows_laterSmsUploaded` | AC-6 | red | I3 | M-H9, M-H15, M-H28, M-H29 |
| `firstRun_limitTwo_recordedRowsDoNotCount_theOthersDo` | AC-6 | red | I3 | M-H9, M-H15, M-H28, M-H29 |
| `firstRun_rejectedRowIsTriedAgain` | AC-6 | guard | I1 | M-H10, M-H29 |
| `firstRun_rowNotReadable_cursorClosed` | the new loop | red | I3 | M-H15, M-H23 |
| `groupWidened_recordedSmsBehindTheStop_uploaded` | AC-14 | red | I3 | M-H10, M-H25, M-H29 |
| `groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded` | AC-14 | red | I3 | M-H25, M-H26, M-H27, M-H29 |
| `firstRun_withoutALimit_everySmsOnce_rejectedOnesStayRecorded` | AC-14 | guard | I1 | M-H28, M-H29 |
| `laterUpload_recordedSmsAboveIt_notLookedAtAgain` | AC-14 | guard | I1 | M-H27, M-H29 |
| `cutOffRestore_restoredSmsUploadedOnceMoreAtMost` | AC-14 | guard | I1 | M-H29 |
| `restoreBesideTheFirstUpload_onlyTheSmsInFlightUploadedOnceMore` | AC-14 | guard | I1 | M-H27, M-H29 |
| `firstRunMarker_overlappingRestore` | AC-7 | red | I3 | M-H11, M-H17 |
| `firstRunMarker_notBesideAnotherWatermark` | AC-7 | guard | I1 | M-H17 |
| `raise_nothingDropped_smsAboveItStillFirst` | gap of U-084 | guard | I1 | M-H20 |
| `raise_rowRecordedBefore_keepsItsPlaceInTheCount` | gap of U-084 | guard | I1 | M-H21 |
| `skipsWrite_waitsForAWriteInProgress` | gap of U-084 | guard | I1 | M-H18 |
| `endOfAChoice_waitsForAWriteInProgress` | gap of U-084 | guard | I1 | M-H19 |
| `converter_realBinaryBody` | AC-8 | guard | I1 | M-H12 |
| `converter_realBinaryAddress` | AC-8 | guard | I1 | M-H12 |

### The 40 injection runs

29 injections of this story (M-H27 twice) and ten re-runs of injections of U-082 (M-F…) and U-084 (M-G…). Each ran the eight classes (79 cases), but M-H22 (one test) and M-H27 and M-H29 (`SmsFirstRunTest`, 13 cases: their sets say nothing about the other classes). In every run the observed set is the expected one. Each was restored before it was judged; the blob check of the restore stands in the run's file, the write-ahead entry in `mutation-log.md`.

| Id | The fault | Expected to fail | Failed | Verdict | Gradle's time |
|----|-----------|------------------|--------|---------|---------------|
| M-H1 | no count check of the seed rows | 2 | the same 2: `shortSeed_skip`, `shortSeed_upgrade` | detected | 53s |
| M-H2 | entries counted instead of rows | 1 | the same 1: `seedRowWithoutKey_isNotAShortRead` | detected | 55s |
| M-H3 | "no SMS" whatever the count (Skip) | 1 | the same 1: `shortNewest_skip` | detected | 50s |
| M-H4 | no count check, first window pass | 1 | the same 1: `shortWindow_firstPass` | detected | 50s |
| M-H5 | no count check, second window pass | 1 | the same 1: `shortWindow_secondPass` | detected | 50s |
| M-H6 | `SQLiteException` of a seed row let through | 2 | the same 2: `seedReadError_skip_move`, `seedReadError_upgrade_move` | detected | 50s |
| M-H7 | `IllegalStateException` of a seed row let through | 2 | the same 2: `seedReadError_skip_cell`, `seedReadError_upgrade_cell` | detected | 57s |
| M-H8 | the look-back stays off after a failed seeding | 1 | the same 1: `failedSeed_markerWrittenMeanwhile_looksBack` | detected | 52s |
| M-H9 | the first-run query keeps its `LIMIT` | 3 | the same 3: `firstRun_limitOne_rejectedRowFirst_laterSmsUploaded`, `firstRun_limitOne_twoRejectedRows_laterSmsUploaded`, `firstRun_limitTwo_recordedRowsDoNotCount_theOthersDo` | detected | 51s |
| M-H10 | recorded rows dropped in a first run | 2 | the same 2: `firstRun_rejectedRowIsTriedAgain`, `groupWidened_recordedSmsBehindTheStop_uploaded` | detected | 53s |
| M-H11 | the marker's check outside the lock | 1 | the same 1: `firstRunMarker_overlappingRestore` | detected | 55s |
| M-H12 | another text for a binary value | 2 | the same 2: `converter_realBinaryAddress`, `converter_realBinaryBody` | detected | 53s |
| M-H13 | the strict query catches every `RuntimeException` | 3 | the same 3: `forwardQueryThrows_windowCursorClosed`, `missingPermission_isNotAFailedRead`, `selectionEndsWithTheFetch_alsoWhenItFails` | detected | 54s |
| M-H14 | the seed rows catch every `RuntimeException` | 1 | the same 1: `missingPermission_isNotAFailedRead` | detected | 53s |
| M-H15 | the first run's limit not applied | 3 | the same 3: `firstRun_limitOne_twoRejectedRows_laterSmsUploaded`, `firstRun_limitTwo_recordedRowsDoNotCount_theOthersDo`, `firstRun_rowNotReadable_cursorClosed` | detected | 51s |
| M-H16 | the marker alone switches the look-back on | 1 | the same 1: `failedSeed_skipMeanwhileSetsALaterDate_olderSmsNotUploaded` | detected | 51s |
| M-H17 | the marker's check asks for the SMS watermark only | 2 | the same 2: `firstRunMarker_notBesideAnotherWatermark`, `firstRunMarker_overlappingRestore` | detected | 54s |
| M-H18 | no lock in Skip's write | 1 | the same 1: `skipsWrite_waitsForAWriteInProgress` | detected | 56s |
| M-H19 | no lock at the end of a selection | 1 | the same 1: `endOfAChoice_waitsForAWriteInProgress` | detected | 54s |
| M-H20 | the condition `raised == watermark` removed | 1 | the same 1: `raise_nothingDropped_smsAboveItStillFirst` | detected | 1m 3s |
| M-H21 | the count of recorded rows above the watermark removed | 1 | the same 1: `raise_rowRecordedBefore_keepsItsPlaceInTheCount` | detected | 1m 2s |
| M-H22 | a backup that did not wait keeps its turn | 1 | the same 1: `equalDatesSplitByTheLimit_bothUploadedAcrossTwoRuns_neitherTwice` | detected | 1m 39s |
| M-H23 | the first run's cursor not closed on an exception | 1 | the same 1: `firstRun_rowNotReadable_cursorClosed` | detected | 50s |
| M-H24 | the marker half of the AC-5 condition removed | 5 | the same 5: `failedSeed_upgrade_exception`, `failedSeed_upgrade_noCursor`, `seedReadError_upgrade_cell`, `seedReadError_upgrade_move`, `shortSeed_upgrade` | detected | 51s |
| M-H25 | the record forgets nothing | 2 | the same 2: `groupWidened_recordedSmsBehindTheStop_uploaded`, `groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded` | detected | 1m 18s |
| M-H26 | only entries above the first watermark go | 1 | the same 1: `groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded` | detected | 1m 17s |
| M-H27 (first run) | the record forgets at every upload | 3 | the same 3: `groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded`, `laterUpload_recordedSmsAboveIt_notLookedAtAgain`, `restoreBesideTheFirstUpload_onlyTheSmsInFlightUploadedOnceMore` | **not as planned (D4):** the planned three failed; the tool's text was wrong, ruling 204 | 47s |
| M-H27 again (`a4`) | the record forgets at every upload | 3 | the same 3: `groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded`, `laterUpload_recordedSmsAboveIt_notLookedAtAgain`, `restoreBesideTheFirstUpload_onlyTheSmsInFlightUploadedOnceMore` | **detected** | 25s |
| M-H28 | the whole record goes at the first watermark | 4 | the same 4: `firstRun_limitOne_rejectedRowFirst_laterSmsUploaded`, `firstRun_limitOne_twoRejectedRows_laterSmsUploaded`, `firstRun_limitTwo_recordedRowsDoNotCount_theOthersDo`, `firstRun_withoutALimit_everySmsOnce_rejectedOnesStayRecorded` | detected | 1m 24s |
| M-H29 | the record forgets after the uploaded SMS was added | 10 | the same 10: `cutOffRestore_restoredSmsUploadedOnceMoreAtMost`, `firstRun_limitOne_rejectedRowFirst_laterSmsUploaded`, `firstRun_limitOne_twoRejectedRows_laterSmsUploaded`, `firstRun_limitTwo_recordedRowsDoNotCount_theOthersDo`, `firstRun_rejectedRowIsTriedAgain`, `firstRun_withoutALimit_everySmsOnce_rejectedOnesStayRecorded`, `groupWidened_recordedSmsBehindTheStop_uploaded`, `groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded`, `laterUpload_recordedSmsAboveIt_notLookedAtAgain`, `restoreBesideTheFirstUpload_onlyTheSmsInFlightUploadedOnceMore` | detected | 1m 3s |
| M-F1 | a failed seeding writes an empty record with the marker | 6 | the same 6: `failedSeed_skipMeanwhileSetsALaterDate_olderSmsNotUploaded`, `failedSeed_upgrade_exception`, `failedSeed_upgrade_noCursor`, `seedReadError_upgrade_cell`, `seedReadError_upgrade_move`, `shortSeed_upgrade` | detected | 56s |
| M-F2 | Skip's seed query tolerant again | 2 | the same 2: `failedSeed_skip_exception`, `failedSeed_skip_noCursor` | detected | 54s |
| M-F4 | an empty phone counts as a failed query | 2 | the same 2: `emptyPhone_skip`, `shortNewest_skip` | detected | 52s |
| M-F5 | a failed window query falls back to the ordinary query | 2 | the same 2: `failedWindow_nothingPassedOver_exception`, `failedWindow_nothingPassedOver_noCursor` | detected | 1m 1s |
| M-F8 | the window cursor not closed | 6 | the same 6: `forwardQueryThrows_windowCursorClosed`, `lateException_forward`, `lateException_window`, `shortWindow_firstPass`, `shortWindow_secondPass`, `windowReadError_firstPass_failsTheFetch_cursorClosed` | detected | 1m 9s |
| M-F9 | the forward cursor not closed | 3 | the same 3: `lateException_forward`, `lateException_window`, `shortWindow_secondPass` | detected | 51s |
| M-F12 | after a failed seeding the ordinary query, without the record | 5 | the same 5: `failedSeed_markerWrittenMeanwhile_looksBack`, `failedSeed_upgrade_restoredSmsAboveTheWatermark_notUploaded`, `seedReadError_upgrade_cell`, `seedReadError_upgrade_move`, `shortSeed_upgrade` | detected | 54s |
| M-G3 | the record as stored instead of what the run has heard | 12 | the same 12: `everyWayIntoTheRecord_isHeard`, `otherBackupsUploadAndPrune_newSmsUploaded`, `overlap_restoreRaisesTheWatermarkAndPrunesInsideABackup_everyRowUploadedOnce`, `resetBetweenTheQueries`, `resetBetweenWatermarkAndRecord`, `resetDuringTheForwardQuery`, `restorePrunes_betweenWatermarkAndRecord_lateSmsUploaded`, `restorePrunes_duringForwardQuery_lateSmsUploaded`, `restorePrunes_duringWindowQuery_lateSmsUploaded`, `restoredRowPrunedAtOnce_newSmsUploaded`, `twoBackupsChooseAtOnce_bothHear`, `upgradeSeeding_restorePrunesDuringTheSeedQuery_nothingUploaded` | detected | 54s |
| M-G17 | late rows counted against the run's record, not the stored one | 1 | the same 1: `raiseDuringTheSeedQuery_olderSmsIsNotPassedOver` | detected | 1m 1s |
| M-G19 | the window cursor closed only beside a forward one | 3 | the same 3: `forwardQueryThrows_windowCursorClosed`, `shortWindow_firstPass`, `windowReadError_firstPass_failsTheFetch_cursorClosed` | detected | 53s |

## Regression Results

- No existing test failed in any run without a fault, and under each injection only the planned tests failed.
- The tests AC-1 to AC-8 and AC-14 name passed at the end gate, `emptyPhone_skip` and `lateException_window` among them (`I6-gate.txt`). The two `ac15_…` guards of AC-6 are in `LateVisibleSmsBackupTest`, of which the file shows the class total only: 26 tests, 0 failures.
- `overlap_secondBackupWaitsForTheFirst_…`, `overlap_restoreRaises…_everyRowUploadedOnce` and `recordLock_twoThreadsWithSeparatePreferences_everyEntryIsKept` passed at I1 on the old production code, at I3 and at I6; M-G3 makes the stricter "uploaded once" fail.
- No bounded wait and no 60 s limit of the harness ran out, except the one M-H22 provokes on purpose. No run was inconclusive.
- **AC-12.** The nine changed files with their numstat pairs, and the five new ones, are those of the plan's section 3 and no other. The frozen selection rule has 14 lines and sha256 `7716edd860e7a2f3728b47e786109f67360220c7b92382eddfdc2eb76fbd5d7a`, at I0 and at the end; no assignment to one of its seven variables changed. In `RestoreWorker.kt`, `LateVisibleSmsCursor.java` and the two integration tests only comment lines changed (`I0-start.txt`, `I6-final.txt`).
- **AC-13, device:** "not run: not reachable. Neither a provider that dies between two pages nor the overlap of AC-7 can be produced on purpose."

## What the Evidence Is Worth

**Shown by a probe that was seen failing**

- AC-1, AC-2, AC-3 (both passes, cursors included: M-F8, M-F9), AC-4.
- AC-5: the first half at I1, the second half (a Skip with a later date) through M-H16.
- AC-6: the standstill at I1; that a rejected SMS is tried again after the group is widened, through M-H10.
- AC-7; AC-8 (through M-H12).
- **AC-14.** Its two red tests, `groupWidened_recordedSmsBehindTheStop_uploaded` and `groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded`, failed at I1 with the loss itself, and again with the cure taken away (M-H25) and, for the second, with ">" instead of ">=" (M-H26). Its four guards were seen failing: `laterUpload_…` (only the first watermark does it: M-H27, M-H29), `restoreBesideTheFirstUpload_…` (M-H27, M-H29), `firstRun_withoutALimit_…` (the ordinary first backup: M-H28, M-H29), `cutOffRestore_…` (M-H29).
- The six gaps of U-082 and U-084 (plan, 2.6): M-H13, M-H14, M-H18 to M-H21, M-F8, M-G19.
- The harness's time limit (M-H22), and "uploaded once" in `LateVisibleSmsOverlapAndGuardsTest` (M-G3).

**Rests on a guard that no injection makes fail**

- One half of `cutOffRestore_…`: that the *restored* SMS goes up at most once more. M-H29 makes that test fail at its other half; the bound itself is read (plan, 2.9).
- The same half of `restoreBesideTheFirstUpload_…`: that the SMS in flight goes up at most once more (`SmsFirstRunTest.kt:219`). M-H27 and M-H29 make that test fail one line earlier, at the other restored SMS. The plan's list does not name this; found while this log was written.

**Only read**

- That a real provider that dies behaves as the plan's section 1 says, and how rarely it can.
- That a row deleted between two pages is not seen by the count check; the fixture does not model it, because there the move answers true (BUG-047).
- That `BackupCursors.close()` closes the MMS and call-log cursors of AC-3: the test asks the SMS cursors only.
- AC-4 for exceptions other than `SQLiteException` and `IllegalStateException`: they still end the backup or the Skip, without the warning and with the provider's text (plan, section 11, R2).
- The state of AC-5 on a phone (an automatic backup, a Reset, a Skip during its seed query).
- The forward rows without a check, and that beside a restore's raise such a row is taken later only under the conditions of the table below.
- What the shared limit leaves to MMS and calls in a first run (plan, 2.4).
- The comments (AC-9, below).
- That one hold of the lock covers the check and the write in `markFirstRunDone`.
- **That the record is kept when the first uploaded SMS has no date above 0: the half `watermark > 0` of the cure's condition (`DataTypePreferences.java:196`) has no test and no injection.** Without it rejected SMS would only be looked at again.

**Models, not tests of the app.** Two models of first-backup histories support the cure; neither ran this app on Robolectric or a phone, and neither is evidence for a criterion.

- The planner's (plan, section 12): 30,000 random histories with the cure, no own SMS lost or uploaded twice, no restored SMS uploaded more than once.
- The depth check's (`expert-depth-check.md`, pass 2, section 1), for what the planner's leaves out (a restore or a Reset beside the first upload, a change between two groups): about 16,100 histories in each of four settings, no SMS lost or doubled *because of the cure*. With a restore at work beside the first upload SMS are still lost there: the accepted cases of rulings 162, 200 and 201.

## Every Loop over SMS Rows (IC-3)

The nine places are those of `I6-final.txt`; the lines are of `BackupItemsFetcher.java` in the end state.

| Loop, move | An early end there |
|---|---|
| Seed rows, `entriesOf` (`:353`) | Reported. Upgrade: no marker, no look-back. Skip: warning, failure, nothing written |
| Newest date, `newestSmsDate` (`:333`) | Reported: Skip fails |
| Window, first pass (`:167`) and second pass (`:260`) | Reported: no SMS in this run |
| Forward rows, `selectRows` (`:281`) and `chooseBesideARaise` (`:237`) | No check: a row not read is dated no earlier than those read, so it waits above the watermark for the next backup. Beside a restore's raise only if it lies less than six hours below the raised date **and the record has its marker**, that is, not after a seeding that failed (ruling 203). With the same date as the last uploaded one it lies in the next run's window and is not in the record |
| First-run rows, `getFirstRunSmsItems` (`:88`) | No check, for the same reason; if the record holds the row, the first upload makes it forget it. Beside a restore's raise the next backup takes it only if the first upload was stored before that raise and the row lies less than six hours below it (ruling 201) |
| `forward.moveToPosition(-1)` (`:290`) | Only sets the cursor back |
| `getMostRecentTimestampForQuery` (`:383`) | MMS and calls in Skip: still -1. Not of this story (BUG-047, AC-7) |

## The Comments (AC-9)

Read in the diff of the end state, row by row.

| Place in the story's table | New text says | |
|---|---|---|
| `LateVisibleSmsCursor.java`, class comment | each group in the order the fetch has chosen, normally the provider's; beside a raise the forward group has two parts | done |
| `RestoreWorker.kt`, before the insert | the watermark is raised below, after the insert | done |
| `BackupWorkerIntegrationTest.kt`, INV-3 | applied where a run asks for a retry (U-081) | done |
| `RestoreWorkerIntegrationTest.kt`, INV-3 heading | the same | done |
| `RestoreWorkerIntegrationTest.kt`, test comment | the failure comes instead of the retry; nothing about transport calls | done |
| `BackupItemsFetcher.java`, the seeding branch | the state also arises after a restore's raise; the phone's own SMS of those six hours then count as backed up (PO-Z) | done |
| `BackupItemsFetcher.java`, the first-run query | true after rulings 89 and 197 and PO-AB | done |

Further comments that named "another backup" beside a backup are corrected in `BackupItemsFetcher.java`, `DataTypePreferences.java` and `LateVisibleSmsOverlapAndGuardsTest.kt` (plan, 2.5). One is left on purpose, for a later change: the comment in `setMaxSyncedDateAfterAppend` names a restore that "was cut off", but not one at work at that moment (ruling 202; plan, section 10).

## Capabilities Inventory

The methods whose inside changed; every other method of the two classes has its text of `START`. Read in the diff; line numbers of the end state.

| Capability before | Now |
|---|---|
| **`BackupItemsFetcher.java`** | |
| `getItemsForDataType`: look-back with a watermark, today's query without one, no look-back with a mocked builder | RETAINED (`:46-74`); with a limit and a record that is not empty a first run goes through `getFirstRunSmsItems` (`:69`) |
| Look-back: seeding after an upgrade, its log line, the run's own reading of the record | RETAINED (`:117` on); the seeding also needs complete rows |
| After a failed seeding: warning, no marker, no look-back | RETAINED, unless a Skip has written the marker with a date not above the run's (`:142-144`, AC-5) |
| After a failed window query: warning, no SMS in this run | RETAINED (`leftToTheNextBackup`, `:211`), also for rows that end early |
| Both cursors closed when the choice throws, and the exception passed on | RETAINED (`closeBoth`, `:202`) |
| Late rows first, the limit, the places beside a raise, the log line of the look-back | RETAINED (`:232`, `:253` on); the frozen rule's hash is unchanged |
| `skipSms`: failure with the warning and without the provider's text, nothing written; an empty phone gives -1 | RETAINED (`:310`, `:330`), also for rows that end early or cannot be read |
| `entriesOf`: entries of the rows, rows without a key passed over, cursor always closed | RETAINED (`:349`); the exception of an unreadable row no longer leaves it as it is (INTENTIONALLY CHANGED: AC-4) |
| `QueryFailedException`: names query and class, never the provider's text | RETAINED; one more reason, "ended early" |
| **`DataTypePreferences.java`** | |
| `setMaxSyncedDateAfterAppend`: never lowers the watermark, adds the uploaded entries, tells running selections, prunes, writes the marker under its condition, one commit under the lock; MMS and calls as before | RETAINED (`:187` on); the first watermark removes entries dated at or above it (`:196-198`, AC-14) |
| **`BackupWorker.kt`** | |
| Nothing to back up on a phone without any watermark: -1 for SMS and MMS | RETAINED (`:310`, `markFirstRunDone`, `DataTypePreferences.java:330`), now one step under the lock |
| The log line "nothing to backup" and the result | RETAINED |

No regression was found.

## Runtime Claims

All probes ran on this machine, on Robolectric. No phone is involved.

- **Claim:** A date that a restore stores while a backup writes the first-run marker is not replaced by -1.
  - **Class:** concurrency/races
  - **Probe design:** `firstRunMarker_overlappingRestore` starts a real `RestoreWorker` insert loop on a second thread at the last of the three checks, before the backup has its answer. Without the lock the restore ends first and -1 replaces its date; with it the restore is seen waiting for the lock.
  - **Probe command + raw output:** the runs I1 and M-H11 (`:app:testDebugUnitTest` with the classes the tool prints): `watermark after both`, `expected: 1700000000000`, `but was : -1`; passed at I3 and I6.
- **Claim:** Skip's write and the end of a selection wait while another thread writes the record.
  - **Class:** concurrency/races
  - **Probe design:** each test holds a write of the record on one thread and watches the second one until it waits for the lock or has ended; the injection takes that lock away.
  - **Probe command + raw output:** M-H18 and M-H19: `expected: waits for the lock`, `but was : has ended` in both; passed at I3 and I6.
- **Claim:** A restore at work beside the first upload costs at most one more upload of the SMS it is inserting.
  - **Class:** concurrency/races
  - **Probe design:** `restoreBesideTheFirstUpload_onlyTheSmsInFlightUploadedOnceMore` takes the steps of a restore in one fixed order: the entry of an SMS is written during the first upload, on the backup's own thread; its insert and its raise follow after the backup, then two more restored SMS. It is not a race of two threads and explores no other order. The half that states the bound was not seen failing (above); the general bound is read (plan, 2.9).
  - **Probe command + raw output:** M-H27 again: `uploads of restored SMS`, `expected to be empty`, `but was: [3]`; M-H29: `but was: [1]`; passed at I3 and I6.
- **Claim:** A backup that waits for a turn nobody gives back ends its test after 60 s with a named failure.
  - **Class:** timing/expiry
  - **Probe design:** the injection lets a backup that did not wait keep its turn; the next backup of the same test then waits for it.
  - **Probe command + raw output:** M-H22: `the backup has not ended within 60000 ms: does an earlier one still have the turn?`, after 64.7 s.

## When BUG-031 Can Close (IC-4)

| # | Point | Evidence |
|---|-------|----------|
| 1 | U-079, U-082, U-084 and this story are done | U-082 and U-084: `status: done` in `I0-start.txt`. U-079: `status: done` in its front matter (read on the console in session 3). **This story: open until the orchestrator closes it** |
| 2 | Items 1 to 12 each have a story and a criterion, or a ruling | 1: U-079. 2, 3, 9 and row I-6 of 7: U-082. 4, 6, 8, 10 and the rest of 7: U-084. 5: ruling 89, and ruling 197 keeps it. 11: AC-1 to AC-3 here. 12: AC-6 here |
| 3 | The three hand-overs of ruling 139 are met | AC-4: the four `seedReadError_…`, red in `I1-red.txt`, green in `I3-suite.txt` and `I6-gate.txt`, failing in `M-H6.txt` and `M-H7.txt`. AC-8: `M-H12.txt`. AC-5: `I1-red.txt`, `M-H8.txt`, `M-H16.txt` |
| 4 | What is left out has a home | SC-6: BUG-047. SC-2: ruling 197. SC-4 and SC-5: PO-Z and PO-AA. SC-8: the first two leftovers stand in BUG-047, AC-7; the third (the comment, a test's name and its assertion) is done here, to be noted there at the close |

Points 2 to 4 are met. Point 1 is met when this story is closed.

## Contract Adherence

The story lists no integration contract (`integration_contracts: []`). The plan checked CNTR-MODERNIZATION-004 (Rule 9) and CNTR-MODERNIZATION-007 (Rule 6); this story changes neither, and the calls they speak of are unchanged.

## Notes

**Integration criteria.** IC-1: no signature that another file uses changed; the gate compiles every caller. IC-2: the search for `setMaxSyncedDate(DataType.` in `app/src/main` finds nothing, and `BackupWorker.kt:310` calls the new method (`I6-final.txt`).

**Deviations**

1. All sessions loaded the plan's shell block 6.0 from a file in the work folder instead of pasting it. Sessions 2 and 3 compared it with the plan's text: only the line that names the work folder differs (console).
2. Session 3 also kept the call of I4 for one injection in a file in the work folder and ran it once in each call, with the id set before it. M-H27 again was run with the plan's own lines.
3. Sessions 2 and 3 showed the runs' output without the lines of passed tests and good blobs; the evidence files are complete.
4. I6 was done in two calls, after the line of the gate; the order is the plan's.
5. `I5-stop.txt` and `M-H27-texts.txt` were not named by the plan when session 2 wrote them; Amendment A4 names them.
6. Three warnings about line ends (LF will be replaced by CRLF) stand in `I6-final.txt`. The plan calls such notes no finding.
7. The hand-over sections of sessions 1 and 2 are replaced by this finished log. What they held stands in the evidence files and in the section on the stop.

**For the orchestrator**

- The checks of I6 read the working tree. After the commit AC-12's and AC-13's commands are to be repeated with `<start>` and `<end>`.
- The close-out of CR-022, the bug record for rulings 200, 201 and 203, and the other hand-overs: plan, sections 10 and 11.
- The scan for addresses and user paths reads this log and every evidence file outside `tools/`. It was the last command of the session, after this text was written; its result is in the session's report (console).

## Orchestrator Addendum (2026-12-25, after the reviews; before QA)

Written by the orchestrator, not by the developer. Nothing above is changed.

**The reviews.** Code review: PASS, no blocker, four warnings (`review-code.md`). Security review: PASS, no blocker, four warnings: one medium, three low (`review-security.md`). Neither asks for a change before the commit; the fourteen blobs stand.

**Additions to the list "Only read"** (code review, W-3; the reviewer searched the tests for `isClosed` and read the 33 new tests):

1. That the seed cursor is closed on the new ways out (a read that ended early, a row that cannot be read), and the newest-date cursor when its read ends early. The `finally` blocks do it (`BackupItemsFetcher.java:360`, `:340`); no test asks.
2. What a first run with a limit does when its rows end early (`BackupItemsFetcher.java:88-91`): it keeps the rows it could read and can end in success without a line in the log (code review, W-2). The table of IC-3 explains the loop; no test covers this case.
3. An `IllegalStateException` from the newest-date row in Skip (`BackupItemsFetcher.java:330-343`): `newestSmsDate` catches `SQLiteException` only, so Skip then fails without its warning and with the exception's text (code review, W-1). AC-4 speaks of the seed's rows; no criterion is missed, and no test covers the case.

**Two tests that do not check their own set-up** (code review, N-1): `firstRunMarker_overlappingRestore` does not assert that the restore was seen waiting, and `cutOffRestore_restoredSmsUploadedOnceMoreAtMost` does not assert that the first upload stopped. The recorded runs show the first one working (it failed in the red run and under M-H11). Both go to the hand-overs of the close.

**The device check** (plan section 9; `evidence/device-check.txt`): observed. With the end gate's build and "Items per backup" at 100, two SMS were uploaded ("Successfully backed up 2 items.", one line `backedUp=2`), none of this story's four warnings appeared, and a further backup uploaded nothing. The setting was put back to "All" and read back. What the device cannot show is listed in the record.

**Where the warnings go** is decided at the close (the story's Review Findings and the bug records).

## Phase Completion Report
---
story_id: "U-085"
phase: "implementation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-085/implementation-log.md"
story_status: "in-progress"
current_build_phase: "code-review"
files_changed:
  - app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java
  - app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java
  - app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt
  - app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt
  - app/src/main/java/com/zegoggles/smssync/service/LateVisibleSmsCursor.java
  - app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsFixtures.kt
  - app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsOverlapAndGuardsTest.kt
  - app/src/test/java/com/zegoggles/smssync/service/BackupWorkerIntegrationTest.kt
  - app/src/test/java/com/zegoggles/smssync/service/RestoreWorkerIntegrationTest.kt
  - app/src/test/java/com/zegoggles/smssync/service/ShortReadTestFixtures.kt
  - app/src/test/java/com/zegoggles/smssync/service/SmsShortReadTest.kt
  - app/src/test/java/com/zegoggles/smssync/service/SmsFirstRunTest.kt
  - app/src/test/java/com/zegoggles/smssync/service/SmsSelectionGapsTest.kt
  - app/src/test/java/com/zegoggles/smssync/service/SmsBinaryConverterTest.kt
tests_run: 1106
tests_passed: 1104
errors: []
notes: "2 skipped, as at the start. 40 injection runs: 39 detected; the first run of M-H27 stopped at row D4 (a wrong expected text of the tool, ruling 204) and was repeated. No injection applied; nothing committed."
---
