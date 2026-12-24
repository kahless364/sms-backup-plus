---
artifact_type: implementation-log
story_id: "U-084"
verdict: "PASS"
agent: "Developer"
timestamp: "2026-12-24T03:51:54Z"
files_changed: 7
files_created: 1
tests_added: 22
tests_passing: 1015   # end gate: 1017 tests, 0 failures, 0 errors, 2 skipped
---

# Implementation Log: U-084

Plan: `sdlc/artifacts/build/sprints/sprint-025/U-084/plan.md` (iteration 1 with Amendments A1 to A8). Session 1: I0 to I4. Session 2: I5 and I6.

## Hand-over

| Item | Value |
|------|-------|
| Last finished step; next step | **I6 (session 2). The build is complete.** Nothing is left for the developer; the orchestrator commits (plan, section 11), then the reviews |
| The plan's blob both sessions worked from | `dfe09b30008c2f65a67d4c9c200a91a0c5425434` |
| `START` | `7f1dbd1d59e8227e9bdc50cf7f9bc047099ff35a` |
| `C0`, `T0`, `S0` | 995, 995, 2 |
| Missed lines, start and end | `BackupItemsFetcher` 0 and 0, `BackupQueryBuilder` 2 and 2, `BackupWorker` 16 and 16, `RestoreWorker` 42 and 42, `DataTypePreferences` 13 and 13 |
| State of the tree | `u84 text fixed`: `RESULT mode=fixed mismatches=0`; seven ` M` and one `??` under `app`, uncommitted; no injection applied: 28 applied, 28 restored |
| Repeats (`r2`) and rows of section 7 that fired | no repeat, no stop row. D15 (information): the framework's hook changed the story's front matter when this log was first written (`updated_at`, and `current_build_phase` from `implementation` to `review`); left as it is |
| Gradle runs; `refusal=none` after each | **33**: session 1 four, session 2 twenty-nine (28 injections, the end gate); yes |

## I0: Start State and Baseline

| Item | Read | Plan |
|------|------|------|
| `START` | `7f1dbd1d`, a descendant of `1c35323b` | a descendant of `1c35323b` |
| The two tools | written from the plan's text; blobs `47c9c9ec…` and `12173e4a…`; `syntax-exit=0` | the same |
| Ten earlier stories, read from the commit | all `done` | `done` |
| `git status` on the checked paths | empty | empty |
| `u84 text start` | `mismatches=0` (seven start blobs, 32 old texts once each, four fixture files, new test file absent) | the same |
| Lines of AC-9 | 1, 1, 1, 1, 1 | five times 1 |
| Count at `START` (`C0`) | 995 | 995 |
| Daemon | none running | none `BUSY` |
| Baseline gate | `exit=0`, `refusal=none`, BUILD SUCCESSFUL in 1 min 39 s | `exit=0` |
| `T0`, `S0` | 995 tests, 0 failures, 0 errors, 2 skipped | 995 and 2 |
| Missed lines | 0 of 110, 2 of 50, 16 of 185, 42 of 259, 13 of 111 (order as in "Hand-over") | 0, 2, 16, 42, 13 |
| Packages | `service` 1290/1459, `preferences` 451/549, `activity` 198/1008 | `preferences` 451 or 446 (BUG-039, item 3); `activity` 188, 197 or 198 (item 4) |

Evidence: `evidence/I0-start.txt`, `I0-gate.txt`, `I0-junit-totals.txt`, `I0-jacoco-packages.txt`, `I0-classes.txt`.

## I1: Failing First (AC-6)

No production edit. The tool wrote `SmsRecordOverlapTest.kt` with the plan's blob `9e40da70…`; `u84 text red`: `mismatches=0`; `git status` under `app` lists only that file, as `??`. Run on the unchanged code, the first of these 22 tests on Robolectric: `exit=1`, `refusal=none`,
`RESULT run=RED cases=22 failed=17 expected=17 matches`, `judged: OK (Gradle exit=1)`. The tool also checked that each red test fails at its own assertion. Evidence: `evidence/I1-red.txt`.

| Test | Criterion | Label | Failed at the start with |
|------|-----------|-------|--------------------------|
| `restoreRaise_overlappingBackup` | AC-1 | red | "watermark after both": expected D + 2 h, was D + 1 h |
| `resetBetweenTheQueries` | AC-2 | red | `unexpected (5): 1 [2 copies], 2 [2 copies], 3`: every SMS, the window's twice |
| `resetDuringTheForwardQuery` | added (plan 2.1, row 5) | red | `unexpected (2): 1, 2`: the recorded SMS |
| `resetBetweenWatermarkAndRecord` | added (row 3) | red | `unexpected (2): 1, 2` |
| `restorePrunes_duringForwardQuery_lateSmsUploaded` | AC-3 | red | `missing (1): 4` (the late SMS), `unexpected (2): 1, 2` |
| `restorePrunes_duringWindowQuery_lateSmsUploaded` | AC-3 | red | the same |
| `restorePrunes_betweenWatermarkAndRecord_lateSmsUploaded` | P-4 | red | the same |
| `upgradeSeeding_restorePrunesDuringTheSeedQuery_nothingUploaded` | added (row 8) | red | expected to be empty, was `[1, 2]` |
| `limitOne_twoRowsShareARecordedKey_laterSmsUploaded` | item 10, ruling 124 | red | four backups upload nothing: `[[], [], [], []]` |
| `logLine_lateSms` | AC-4 | red | "watermark advanced for SMS" for the late SMS |
| `restoredRowPrunedAtOnce_newSmsUploaded` | added (A2, row 12) | red | `unexpected (1): 1`: the recorded SMS at D again |
| `otherBackupsUploadAndPrune_newSmsUploaded` | added (A2, row 13) | red | the same |
| `raiseDuringWindowQuery_smsAboveItFirst_thenTheOldest` | added (A2, row 17) | red | first backup `[4]`, expected `[4, 2]`: a place left free |
| `everyWayIntoTheRecord_isHeard` | added (A2) | red | expected to be empty, was `[1]` |
| `twoBackupsChooseAtOnce_bothHear` | added (A2) | red | expected to be empty, was `[1, 1]` |
| `selectionEndsWithTheFetch_alsoWhenItFails` | added (A2) | red | `NoSuchFieldException: SMS_SELECTIONS` |
| `lookDuringAWrite_waitsForItsEntry` | added (A7) | red | `NoSuchMethodException: …beginSmsSelection()` |
| `restoredRowsAboveTheWatermark_duringWindowQuery_newSmsUploaded` | added (A1, row 16) | guard | passed |
| `recordedRowAboveARaise_olderSmsIsNotPassedOver` | added (A2, row 17) | guard | passed |
| `raiseDuringTheSeedQuery_olderSmsIsNotPassedOver` | added (A3) | guard | passed |
| `uploadStops_smsAboveTheRaiseWentFirst` | added (A3) | guard | passed |
| `forwardQueryThrows_windowCursorClosed` | added (A7; U-082's QA, F-1) | guard | passed |

## I2: Part 1, Overlaps and the Limit, with the Regression Set

The edits of part 1 by the tool: four `ok` lines (`DataTypePreferences.java` `4c62b6bc…`, `BackupQueryBuilder.java` `682c78fa…`, `BackupItemsFetcher.java` `a48a5138…`, `RestoreWorker.kt` `f5b9c5e5…`); `u84 text part1`: `mismatches=0`.
Run: `exit=1` as expected, `refusal=none`; `ok  other classes=54 tests=578 failed=0 skipped=0`, `RESULT run=PART1 cases=22 failed=1 expected=1 matches`, `judged: OK (Gradle exit=1)`.
Only `logLine_lateSms` still fails (its change is in part 2). `lookDuringAWrite_waitsForItsEntry` ran its steps for the first time here and passed. No existing test of the regression set fails, `UpgradeSeedLockTest` and `SmsProviderFaultsTest` included. Evidence: `evidence/I2-part1.txt`.

## I3: Part 2, Log and Comments, and the Whole Suite

| Step | Result |
|------|--------|
| The edits of part 2 by the tool | three `ok` lines: `BackupWorker.kt` `30479589…`, `K9MailTransport.java` `1c13c351…`, `MessageConverter.java` `0458602b…` |
| `u84 text fixed` | `mismatches=0` |
| numstat | the plan's: `DataTypePreferences.java` 81/5, `BackupQueryBuilder.java` 8/3, `BackupItemsFetcher.java` 82/22, `RestoreWorker.kt` 3/3, `BackupWorker.kt` 17/9, `K9MailTransport.java` 4/3, `MessageConverter.java` 3/0 |
| `git status` under `app` | seven ` M`, one `??` |
| The two files under `mail` | comment lines only |
| The whole unit-test suite, first attempt | `exit=0`, `refusal=none`, BUILD SUCCESSFUL in 1 min 37 s |

```
ok  other classes=103 tests=995 failed=0 skipped=2
RESULT run=SUITE cases=22 failed=0 expected=0 matches
judged: OK (Gradle exit=0)
files=104 tests=1017 failures=0 errors=0 skipped=2
```

All 22 new tests pass and **no existing test fails**: the plan's reading (5.2) holds. The four tests with a second thread ended with their expected values; none ended with "neither finished nor waited for the lock".
Evidence: `evidence/I3-checks.txt`, `evidence/I3-suite.txt`.

## I4: Pristine Copies and Mutation Log

Copies of the seven fixed files taken; blobs as in I2 and I3, all `i/lf w/crlf`; `evidence/mutation-log.md` begun with the protocol, the recovery note, `START` and the seven sha256 lines (count 8). `u84 next`: `applied=0 restored=0 …`, `next=M-G1`. No Gradle run.

## I5: Twenty Injections and Eight of Story U-070's Again (AC-7)

**Start of session 2.** Both tools had the plan's blobs; `resume`: `resume-ok applied=0 restored=0`; `RESULT mode=fixed mismatches=0`; `next=M-G1`; nothing before `commits-end`; the seven files and the new test file had the end blobs.

**Every one of the 28 runs:** the blob the plan names while applied, Gradle `exit=1`, `refusal=none`, restore proven (sha256 of all seven files, porcelain lines), `RESULT … matches`, `verdict: detected`. No repeat; nothing survived; nothing "not conclusive". Every restore was made by the script within its own call. Entries: `evidence/mutation-log.md`; full output: `evidence/mutations/<id>.txt`.

| Id | The one change | Cases | Failed, of expected | Failed with (shortened) |
|----|----------------|-------|---------------------|-------------------------|
| M-G1 | the restore's raise out of the lock | 22 | 1 of 1 | `restoreRaise_overlappingBackup`: `watermark after both / expected: 1700007200000 / but was : 1700003600000` |
| M-G2 | the forward query reads the watermark again | 22 | 5 of 5 | `resetBetweenWatermarkAndRecord`: `uploads of the backup with the Reset / unexpected (3): 3, 1, 2`<br>`resetBetweenTheQueries`: `uploads of the backup with the Reset / unexpected (3): 3, 1, 2`<br>`raiseDuringWindowQuery_smsAboveItFirst_thenTheOldest`: `uploads of three backups / missing (2) / #1      : [4, 2] / #2      : [3] /  / unexpected (2) / #1      : [4] / #2      : [2, 3]`<br>`raiseDuringTheSeedQuery_olderSmsIsNotPassedOver`: `uploads of four backups / missing (1)                 : 2`<br>`recordedRowAboveARaise_olderSmsIsNotPassedOver`: `uploads of four backups / missing (1): 2` |
| M-G3 | the record of the end only | 22 | 11 of 11 | `resetDuringTheForwardQuery`: `uploads of the backup with the Reset / unexpected (2): 1, 2`<br>`resetBetweenWatermarkAndRecord`: `uploads of the backup with the Reset / unexpected (2): 1, 2`<br>`resetBetweenTheQueries`: `uploads of the backup with the Reset / unexpected (2): 1, 2`<br>`restorePrunes_duringWindowQuery_lateSmsUploaded`: `uploads of this backup and the next / missing (1)   : 4 / unexpected (2): 1, 2`<br>`otherBackupsUploadAndPrune_newSmsUploaded`: `uploads after the other backups / unexpected (1): 1`<br>`twoBackupsChooseAtOnce_bothHear`: `uploads of restored SMS / expected to be empty / but was: [1, 3, 1, 3, 4]`<br>`upgradeSeeding_restorePrunesDuringTheSeedQuery_nothingUploaded`: `uploads after the upgrade / expected to be empty / but was: [1, 2]`<br>`restorePrunes_betweenWatermarkAndRecord_lateSmsUploaded`: `uploads of this backup and the next / missing (1)   : 4 / unexpected (2): 1, 2`<br>`restoredRowPrunedAtOnce_newSmsUploaded`: `uploads of the new SMS / unexpected (1): 1`<br>`restorePrunes_duringForwardQuery_lateSmsUploaded`: `uploads of this backup and the next / missing (1)   : 4 / unexpected (2): 1, 2`<br>`everyWayIntoTheRecord_isHeard`: `uploads of SMS that were recorded meanwhile / value of: ids(...) / expected to be empty / but was : [1, 2, 3, 4, 5, 6]` |
| M-G4 | the record of the start only (U-070's M-L26) | 71 | 8 of 8 | `race_restoreRecordsAndInsertsWhileTheQueriesRun_restoredRowsNotUploaded`: `SMS queries: [content://sms [date > -1 AND type <> 3] sort=date returned=[1], content://sms [date > 1699978400000 AND date <= 1700000000000 AND type <…`<br>`restorePrunes_duringWindowQuery_lateSmsUploaded`: `uploads of this backup and the next / unexpected (1): 6`<br>`twoBackupsChooseAtOnce_bothHear`: `uploads of restored SMS / expected to be empty / but was: [3, 2, 3, 4, 2]`<br>`restorePrunes_betweenWatermarkAndRecord_lateSmsUploaded`: `uploads of this backup and the next / unexpected (1): 6`<br>`restorePrunes_duringForwardQuery_lateSmsUploaded`: `uploads of this backup and the next / unexpected (1): 6`<br>`everyWayIntoTheRecord_isHeard`: `uploads of SMS that were recorded meanwhile / value of: ids(...) / expected to be empty / but was : [2, 3, 4, 5, 6]`<br>`recordedRowAboveARaise_olderSmsIsNotPassedOver`: `uploads of four backups / unexpected (1): 5`<br>`restoredRowsAboveTheWatermark_duringWindowQuery_newSmsUploaded`: `uploads of the new SMS / unexpected (1): 3` |
| M-G5 | the old log line always | 22 | 1 of 1 | `logLine_lateSms`: `lines about the watermark / missing (1)   : BackupWorker: append confirmed for SMS dated 1699996400000, watermark stays at 1700000000000 / unexpected …` |
| M-G6 | the new log line for every SMS | 22 | 1 of 1 | `logLine_lateSms`: `lines about the watermark / missing (1)   : BackupWorker: watermark advanced for SMS to 1700000060000 / unexpected (1): BackupWorker: append confirmed…` |
| M-G7 | the widened `LIMIT` again | 22 | 5 of 5 | `otherBackupsUploadAndPrune_newSmsUploaded`: `uploads after the other backups / missing (1): 4`<br>`raiseDuringWindowQuery_smsAboveItFirst_thenTheOldest`: `uploads of three backups / missing (2) / #1      : [4, 2] / #2      : [3] /  / unexpected (2) / #1      : [2, 3] / #2      : [4]`<br>`restoredRowPrunedAtOnce_newSmsUploaded`: `uploads of the new SMS / missing (1): 2`<br>`limitOne_twoRowsShareARecordedKey_laterSmsUploaded`: `uploads of four backups / missing (2)   : [4], [5] / unexpected (2): [] [2 copies]`<br>`restoredRowsAboveTheWatermark_duringWindowQuery_newSmsUploaded`: `uploads of the new SMS / missing (1): 2` |
| M-G8 | no stop at the limit | 22 | 1 of 1 | `limitOne_twoRowsShareARecordedKey_laterSmsUploaded`: `uploads of four backups / missing (2) / #1      : [4] / #2      : [5] /  / unexpected (2) / #1      : [4, 5] / #2      : []` |
| M-G9 | the start without the lock | 22 | 2 of 2 | `resetBetweenWatermarkAndRecord`: `uploads of the backup with the Reset / missing (1): 3`<br>`restorePrunes_betweenWatermarkAndRecord_lateSmsUploaded`: `uploads of this backup and the next / missing (1)   : 4 / unexpected (2): 1, 2` |
| M-G10 | the seeding does not tell | 22 | 2 of 2 | `upgradeSeeding_restorePrunesDuringTheSeedQuery_nothingUploaded`: `uploads after the upgrade / expected to be empty / but was: [1, 2]`<br>`everyWayIntoTheRecord_isHeard`: `uploads of SMS that were recorded meanwhile / value of: ids(...) / expected to be empty / but was : [4]` |
| M-G11 | no look before the forward query | 22 | 4 of 4 | `otherBackupsUploadAndPrune_newSmsUploaded`: `uploads after the other backups / missing (1): 4`<br>`raiseDuringWindowQuery_smsAboveItFirst_thenTheOldest`: `uploads of three backups / missing (2) / #1      : [4, 2] / #2      : [3] /  / unexpected (2) / #1      : [2, 3] / #2      : [4]`<br>`restoredRowPrunedAtOnce_newSmsUploaded`: `uploads of the new SMS / missing (1): 2`<br>`restoredRowsAboveTheWatermark_duringWindowQuery_newSmsUploaded`: `uploads of the new SMS / missing (1): 2` |
| M-G12 | told after pruning | 22 | 3 of 3 | `twoBackupsChooseAtOnce_bothHear`: `uploads of restored SMS / expected to be empty / but was: [3, 3, 4]`<br>`upgradeSeeding_restorePrunesDuringTheSeedQuery_nothingUploaded`: `uploads after the upgrade / expected to be empty / but was: [1, 2]`<br>`everyWayIntoTheRecord_isHeard`: `uploads of SMS that were recorded meanwhile / value of: ids(...) / expected to be empty / but was : [2, 3, 4, 5, 6]` |
| M-G13 | a selection stays on the list | 22 | 1 of 1 | `selectionEndsWithTheFetch_alsoWhenItFails`: `selections after a first run / expected to be empty / but was: [DataTypePreferences$SmsSelection@6c3a4248, DataTypePreferences$SmsSelection@796e4108, …` |
| M-G14 | the end of one ends all | 22 | 2 of 2 | `otherBackupsUploadAndPrune_newSmsUploaded`: `uploads after the other backups / value of: iterable.onlyElement() / expected: 4 / but was : 2`<br>`twoBackupsChooseAtOnce_bothHear`: `uploads of restored SMS / expected to be empty / but was: [4]` |
| M-G15 | no order beside a raise | 22 | 2 of 2 | `uploadStops_smsAboveTheRaiseWentFirst`: `uploads before the stop / value of: iterable.onlyElement() / expected: 3 / but was : 2`<br>`raiseDuringWindowQuery_smsAboveItFirst_thenTheOldest`: `uploads of three backups / missing (2) / #1      : [4, 2] / #2      : [3] /  / unexpected (2) / #1      : [2, 3] / #2      : [4]` |
| M-G16 | the `LIMIT` of the old query ignored | 22 | 1 of 1 | `recordedRowAboveARaise_olderSmsIsNotPassedOver`: `uploads of four backups / missing (1): 2` |
| M-G17 | places counted from the heard entries | 22 | 1 of 1 | `raiseDuringTheSeedQuery_olderSmsIsNotPassedOver`: `uploads of four backups / missing (1)                 : 2` |
| M-G18 | upload in date order | 22 | 2 of 2 | `uploadStops_smsAboveTheRaiseWentFirst`: `uploads before the stop / value of: iterable.onlyElement() / expected: 3 / but was : 2`<br>`raiseDuringWindowQuery_smsAboveItFirst_thenTheOldest`: `uploads of three backups / missing (1)   : [4, 2] / unexpected (1): [2, 4]` |
| M-G19 | window cursor closed only with a forward cursor | 22 | 1 of 1 | `forwardQueryThrows_windowCursorClosed`: `window cursor closed / expected to be true` |
| M-G20 | a look without the lock | 22 | 1 of 1 | `lookDuringAWrite_waitsForItsEntry`: `entries seen by a look during the write / value of    : iterable.size() / expected    : 1 / but was     : 0` |

Each of the 22 tests failed under at least one of the twenty. No test with a second thread reported "neither finished nor waited for the lock" or a thread that had not begun.

**U-070's mutations on this story's end text,** M-L8a first, 49 cases each. The failing sets are the recorded ones, with the leading words U-070 recorded:

| Id | The one change | Failed, of recorded |
|----|----------------|---------------------|
| M-L8a | look-back for MMS | 6 of 6 |
| M-L17 | forward rows not filtered | 2 of 2 |
| M-L18a | no upgrade seeding | 3 of 3 |
| M-L18b | the marker is never seen | 25 of 25 |
| M-L19i | late rows not counted against the limit | 1 of 1 |
| M-L19ii | recorded rows counted as late | 3 of 3 |
| M-L21 | look-back at -1 | 1 of 1 |
| M-L25 | the restore does not prune | 1 of 1 |

M-L8a, which the planner's simulation could not confirm (it gave 19), fails with U-070's recorded six. M-L8a, M-L21 and M-L25 had not run since U-070; their words are the recorded ones. The ninth, M-L26, is M-G4.

At the end: `applied=28 restored=28 detected=28 survived=0 not-conclusive=0 no-verdict=0`, `next=none: go to I6`.

## I6: End Gate and Final Checks

| Check | Result |
|-------|--------|
| Gate (AC-12) | `exit=0`, `refusal=none`, BUILD SUCCESSFUL in 2 min 11 s; every coverage floor held |
| Tests (AC-8, AC-11) | `files=104 tests=1017 failures=0 errors=0 skipped=2`; 995 + 22 |
| `u84 text fixed` | `mismatches=0`; `sha-exit=0` |
| `git status` under `app` (AC-10) | seven ` M`, one `??`; `git diff --name-only` on `app/src/main`: the seven files |
| Existing tests | `tests-unchanged-exit=0`: no existing test file is changed |
| Build files, `k9mail-vendored`, `gradle`, `sdlc/artifacts/design`, `sdlc/artifacts/requirements` | nothing before `build-end`; no commit under the checked paths since `START` |
| Number of `@Test` | 1017 = `C0` + 22. Working-tree form; the same command on the commit follows after it (plan, section 11) |
| IC-2 | `setMaxSyncedDate(DataType.SMS`: one line, the first-run marker, `BackupWorker.kt:267`. `raiseSmsWatermark(`: `DataTypePreferences.java:167`, `RestoreWorker.kt:467` |
| Lines of AC-9 | 1, 1, 1 in `BackupWorker.kt`; `RestoreWorker.kt:460` (record) directly before `:461` (insert) |

| Coverage, missed of all lines | Start (I0) | End (I6) | Expected at the end |
|----------|-------|-----|----------|
| `BackupItemsFetcher` | 0 of 110 | 0 of 132 | 0 of 132 |
| `BackupQueryBuilder` | 2 of 50 | 2 of 50 | 2 of 50 |
| `DataTypePreferences` | 13 of 111 | 13 of 125 | 13 of 125 |
| `DataTypePreferences$SmsSelection` | - | 0 of 11 | 0 of 11 |
| `BackupWorker` | 16 of 185 | 16 of 188 | 16 of 188 |
| `RestoreWorker` | 42 of 259 | 42 of 258 | 42 of 258 |
| package `preferences`, covered | 451 of 549 | 476 of 574 | 476 or 471 of 574 |
| package `service`, covered | 1290 of 1459 | 1336 of 1505 | reported only |

`CredentialMigrationGate` stood at 24 covered in both gates, so the pattern of BUG-039, item 3, did not show. `preferences` and `service` are the only packages whose figures differ from I0; package `activity` is at 198 of 1008 as before.
Evidence: `evidence/I6-gate.txt`, `I6-junit-totals.txt`, `I6-jacoco-packages.txt`, `I6-classes.txt`, `I6-final-checks.txt`.

### AC-5, Read against the Production Diff

| Place in the story's table | What stands there now | |
|---|---|---|
| `BW`, five mentions of the step after the upload | `setMaxSyncedDateAfterAppend`: `BackupWorker.kt:70`, `:300`, `:305`, `:401`, `:430` | met |
| `BW`, what the watermark becomes | `:426-428`: "for SMS the higher of the stored date and this value"; `:434`: written only from the confirmed date; `:438`: `max(stored, confirmedMaxDate)` | met |
| `Fetcher`, what protects a row restored at the same time | `BackupItemsFetcher.java:78-82`: compared with the record of the start and every entry written since; the word "never" is gone | met |
| `Fetcher`, item 5 | `:59-64`: the record is not consulted, one duplicate is possible, the two reasons | met |
| `K9MailTransport.java`, I-7 | `:202-206`: for SMS the date is the lower bound of the new watermark; comment lines only | met |
| `MessageConverter.java`, `[BLOB]` | `:233-235`: the same text as `SmsBackupWindow.entryOf`, and why; comment lines only | met |

### IC-3: Where Each Item of BUG-031 Is Carried

| Item | Story | Criterion |
|------|-------|-----------|
| 1 | U-079 | AC-1 to AC-7 |
| 2, 3, 9 and row I-6 of 7 | U-082 | AC-1 to AC-8 |
| 4 | U-084 | AC-1, AC-2 |
| 5 | U-084 | AC-5 (comment; stays a documented limitation) |
| 6 | U-084 | AC-4, AC-5 |
| 7, the other rows | U-084 | AC-5 (I-7); for the rest the bug's own table is the record |
| 8 | U-084 | AC-3 |
| 10 | U-084 | `limitOne_twoRowsShareARecordedKey_laterSmsUploaded` (ruling 124) |
| 11, 12 | U-085 | BUG-031 closes with that story (ruling 139) |

### Remarks

- **AC-13: not run: not reachable.** An overlap needs a write of a restore or a Reset within milliseconds between two reads of a backup, and nothing on the emulator can hold a backup there. A late SMS and a rejected row cannot be made with the app's own state. No device step replaces it.
- **P-1:** `LateVisibleSmsOverlapAndGuardsTest` passes unedited. The comment of its restore test ("the one whose entry was pruned may be: accepted limitation") now describes a case that no longer occurs. Recorded, not edited.
- **Read, not tested:** the "Not claimed" list below. The code review must read `beginSmsSelection` (`DataTypePreferences.java:140`) and `raiseSmsWatermark` (`:167`) for one hold of the lock each, and `tellSelectionsAndPrune` (`:153`) with its five callers (`:197`, `:218`, `:234`, `:265`, `:288`) and `close()`.

## Integration Path

- `BackupWorker` → `BulkFetcher` → `BackupItemsFetcher.getItemsForDataType` → `DataTypePreferences.beginSmsSelection` and, in the look-back, `BackupQueryBuilder.getQueryForSMS` with the run's watermark and `chooseBesideARaise`.
- `RestoreWorker`'s insert loop → `DataTypePreferences.raiseSmsWatermark`.
- The five methods of `DataTypePreferences` that add to the record → `tellSelectionsAndPrune`.

## Files Changed

| File | Change | Why |
|------|--------|-----|
| `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java` | modified, 81/5, `4c62b6bc…` | Items 4 and 8: the selection of a run, the locked raise, every write tells the running selections |
| `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java` | modified, 82/22, `a48a5138…` | Items 4, 5, 8 and 10: one reading, three looks, no `LIMIT` beside a recorded row above the watermark, the order beside a raise |
| `app/src/main/java/com/zegoggles/smssync/service/BackupQueryBuilder.java` | modified, 8/3, `682c78fa…` | Item 4: the watermark is a parameter of the forward query |
| `app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt` | modified, 3/3, `f5b9c5e5…` | Item 4: the raise under the lock |
| `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` | modified, 17/9, `30479589…` | Item 6: the log line; comments |
| `app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java` | modified, 4/3, `1c13c351…` | Item 7 (I-7): comment |
| `app/src/main/java/com/zegoggles/smssync/mail/MessageConverter.java` | modified, 3/0, `0458602b…` | Item 7: comment (ruling 103) |
| `app/src/test/java/com/zegoggles/smssync/service/SmsRecordOverlapTest.kt` | new, `9e40da70…` | The 22 tests |

## Contract Adherence

`integration_contracts` of the story is empty; the plan (section 12) finds no contract boundary crossed.

## Capabilities Inventory (existing behaviour of the changed files)

| Capability | State |
|------------|-------|
| First run without a watermark, MMS and call log: the plain query | RETAINED, `BackupItemsFetcher.java:67`; M-L8a, M-L21 |
| Upgrade seeding with its log line; a failed seed query: this run does not look back | RETAINED, `:90-107`; M-L18a, M-L18b |
| A failed window query: no SMS in this run | RETAINED, `:115-122` |
| Late SMS first, in date order, within the limit; recorded rows are not counted | RETAINED, `:130-136`, `:191-199`; M-L19i, M-L19ii |
| Recorded rows above the watermark are dropped | RETAINED, `:180`, `:214`; M-L17 |
| `LIMIT` widened by the number of entries above the watermark | INTENTIONALLY REMOVED (item 10, ruling 124; SC-3, ruling 139): no `LIMIT` in that state, the limit applies to the rows left, `:142-143`, `:215`; M-G7, M-G8 |
| The forward query reads the stored watermark itself | INTENTIONALLY REMOVED for a run that looks back (AC-2), `:143`; `buildQueryForDataType` still does, `BackupQueryBuilder.java:69`; the query text is unchanged |
| Second read of the record after both queries | Replaced (AC-3) by the last look, `:150`, which also holds the record of the start; M-G3, M-G4 |
| Forward cursor handed over as it is when nothing is late or dropped | RETAINED, `:220-224`; not beside a raise (order of upload) |
| Forward rows are not read when no entry lies above the watermark; both cursors are closed on an exception | RETAINED, `:213`, `:154-159`; `SmsProviderFaultsTest`, M-G19 |
| Skip | RETAINED, `:241-258`, not edited |
| The five methods that add to the record: values, commits and pruning | RETAINED, `DataTypePreferences.java:197`, `:218`, `:234`, `:265`, `:288`: only the pruning call has another name; M-L25 |
| The restore records a row before its insert and raises the watermark after it, only to a higher date | RETAINED, `RestoreWorker.kt:460-467`; the raise is now under the lock (AC-1) |
| Upload first, then save; the log line of an advanced watermark | RETAINED, `BackupWorker.kt:440-445`; a late SMS has its own line, `:447` (AC-4) |

No regression.

## Deviations

- **None from the plan's edits, tests, tools or steps.** No test, fixture, floor or build file was adjusted.
- **Claims:** where an injection shows less than the whole sentence of a claim, its "Limits" line says so. Four such lines of the plan's skeleton were extended (claims 2, 3, 5 and 8) and two were added (claims 7 and 10). No claim, class or probe design was changed.

## Runtime Claims

Eleven claims, each with a probe that was seen failing; no escape-hatch entry. Raw output stands in `evidence/` under the name of the run.

"Seen failing" means: at least one test of each claim failed at an assertion that states the claim, with the fault put in on purpose or on the code before the change. Where a part of a claim was seen only in the green run, its "Limits" line says so.

The commands behind the short names (functions of the plan's block 4.0): `tests I1-red $NEW` = `./gradlew --console=plain :app:testDebugUnitTest --tests com.zegoggles.smssync.service.SmsRecordOverlapTest` on the start commit; `tests I3-suite` = `./gradlew --console=plain :app:testDebugUnitTest` on the complete change; `u084_inject.sh <id>` = `WORK=… bash sdlc/artifacts/build/sprints/sprint-025/U-084/evidence/tools/u084_inject.sh <id>`. A `FAIL` line without a command is from `tests I1-red $NEW`; the line `RESULT run=SUITE …` is from `tests I3-suite`. The end gate (I6) ran the same 22 tests green once more.

- **Claim:** If another thread commits a higher SMS watermark after a restore has read the watermark for its raise, the higher value stays.
  **Class:** concurrency/races
  **Probe design:** `RestoreWorker`'s insert loop over preferences that, when the raise has read the watermark, start a backup's commit on a second thread and go on only when that thread has ended or is `BLOCKED` at 50 looks in a row. It can fail: at the start commit and under M-G1 the watermark ends at the lower date.
  **Probe command + raw output:** `tests I1-red $NEW`: `FAIL com.google.common.truth.Platform$ComparisonFailureWithFacts: watermark after both / expected: 1700007200000 / but was : 1700003600000`; `tests I3-suite`: `RESULT run=SUITE cases=22 failed=0 expected=0 matches`; `u084_inject.sh M-G1`: `FAIL com.google.common.truth.Platform$ComparisonFailureWithFacts: watermark after both / expected: 1700007200000 / but was : 1700003600000`; `RESULT run=M-G1 cases=22 failed=1 expected=1 matches`
  **Limits:** this one order. That comparison and write are one hold of the lock is read.
- **Claim:** A Reset or a restore that another thread begins after a backup has read the SMS watermark waits until the backup has read the marker and the record as well; the late SMS is uploaded, and no recorded one again.
  **Class:** concurrency/races
  **Probe design:** The whole worker over the same kind of preferences; the second thread runs a Reset, or a restore that raises the watermark by three hours and prunes. It can fail: at the start commit and under M-G9 (the lock taken away).
  **Probe command + raw output:** `tests I1-red $NEW`: `FAIL com.google.common.truth.AssertionErrorWithFacts: uploads of the backup with the Reset / unexpected (2): 1, 2 / --- / expected      : [3, 4] / but was       : [3, 1, 2, 4]`; `FAIL com.google.common.truth.AssertionErrorWithFacts: uploads of this backup and the next / missing (1)   : 4 / unexpected (2): 1, 2 / --- / expected      : [4] / but was       : [1, 2]`; `RESULT run=SUITE cases=22 failed=0 expected=0 matches`; `u084_inject.sh M-G9`: `RESULT run=M-G9 cases=22 failed=2 expected=2 matches`
  **Limits:** that the three readings and the entry on the list are one hold of the lock is read. Under M-G9 the Reset test loses the late SMS and the restore test loses it and uploads the two recorded ones again.
- **Claim:** After a Reset at the start of a backup's window query, or of its forward query, this backup uploads the late and the new SMS once each and nothing else; the next one uploads the two recorded SMS.
  **Class:** concurrency/races
  **Probe design:** The whole worker; the Reset runs from the provider's hook, where the backup holds no lock. It can fail: at the start commit, and under M-G2 and M-G3.
  **Probe command + raw output:** `FAIL com.google.common.truth.AssertionErrorWithFacts: uploads of the backup with the Reset / unexpected (5): 1 [2 copies], 2 [2 copies], 3 / --- / expected      : [3, 4] / but was       : [3, 1, 2, 3, 1, 2, 4]`; `FAIL com.google.common.truth.AssertionErrorWithFacts: uploads of the backup with the Reset / unexpected (2): 1, 2 / --- / expected      : [3, 4] / but was       : [3, 1, 2, 4]`; `RESULT run=SUITE cases=22 failed=0 expected=0 matches`; `u084_inject.sh M-G2`: `RESULT run=M-G2 cases=22 failed=5 expected=5 matches`; `u084_inject.sh M-G3`: `RESULT run=M-G3 cases=22 failed=11 expected=11 matches`
  **Limits:** these two points. That the next backup uploads the two recorded SMS was seen in the green runs only: every failing run ends at the assertion before it. M-G2 fails the test at the window query, M-G3 both. What else a Reset beside a backup changes is accepted by rulings 119 and 149.
- **Claim:** A restore at the window or the forward query of a backup with a per-run limit of 2, which raises the watermark by three hours and prunes the record, causes no second upload: over this and the next backup the late SMS is uploaded once, no old and no restored SMS. At the seed query of the first backup after an upgrade: nothing is uploaded.
  **Class:** concurrency/races
  **Probe design:** `BackupWorker` with `RestoreWorker`'s insert loop inside it, at the provider's hook. It can fail: at the start commit the late SMS is missing and two old ones are uploaded; under M-G3, M-G4 (a restored one is uploaded) and M-G10 (upgrade).
  **Probe command + raw output:** `FAIL com.google.common.truth.AssertionErrorWithFacts: uploads of this backup and the next / missing (1)   : 4 / unexpected (2): 1, 2 / --- / expected      : [4] / but was       : [1, 2]`; `FAIL com.google.common.truth.AssertionErrorWithFacts: uploads of this backup and the next / missing (1)   : 4 / unexpected (2): 1, 2 / --- / expected      : [4] / but was       : [1, 2]`; `FAIL com.google.common.truth.AssertionErrorWithFacts: uploads after the upgrade / expected to be empty / but was: [1, 2]`; `RESULT run=SUITE cases=22 failed=0 expected=0 matches`; `u084_inject.sh M-G3`: `RESULT run=M-G3 cases=22 failed=11 expected=11 matches`; `u084_inject.sh M-G4`: `RESULT run=M-G4 cases=71 failed=8 expected=8 matches`; `u084_inject.sh M-G10`: `RESULT run=M-G10 cases=22 failed=2 expected=2 matches`
  **Limits:** these points in time.
- **Claim:** A backup that is choosing its SMS knows every entry written to the record meanwhile, by each of the five methods that write one, also an entry that is pruned at once; two backups that choose at the same time both do, and the end of one does not end the other's.
  **Class:** concurrency/races
  **Probe design:** At the window query the five methods write entries that do not stay, or a restore or other backups run; the backup must upload none of these SMS. It can fail: at the start commit, and under M-G10, M-G11, M-G12 (told after pruning) and M-G14.
  **Probe command + raw output:** `FAIL com.google.common.truth.AssertionErrorWithFacts: uploads of SMS that were recorded meanwhile / value of: ids(...) / expected to be empty / but was : [1]`; `FAIL com.google.common.truth.AssertionErrorWithFacts: uploads of the new SMS / unexpected (1): 1 / --- / expected      : [2] / but was       : [1, 2]`; `FAIL com.google.common.truth.AssertionErrorWithFacts: uploads after the other backups / unexpected (1): 1 / --- / expected      : [4] / but was       : [1, 4]`; `FAIL com.google.common.truth.AssertionErrorWithFacts: uploads of restored SMS / expected to be empty / but was: [1, 1]`; `RESULT run=SUITE cases=22 failed=0 expected=0 matches`; `u084_inject.sh M-G10`: `RESULT run=M-G10 cases=22 failed=2 expected=2 matches`; `u084_inject.sh M-G11`: `RESULT run=M-G11 cases=22 failed=4 expected=4 matches`; `u084_inject.sh M-G12`: `RESULT run=M-G12 cases=22 failed=3 expected=3 matches`; `u084_inject.sh M-G14`: `RESULT run=M-G14 cases=22 failed=2 expected=2 matches`
  **Limits:** the writes run between two queries, on the same thread. A write during a look is the next claim. Each of the five methods has an SMS of its own in `everyWayIntoTheRecord_isHeard`; under M-G4 and M-G12 all five are uploaded (`[2, 3, 4, 5, 6]`), under M-G10 the one of the seeding (`[4]`). The other four were not switched off one at a time.
- **Claim:** A look at the known entries that begins while another write holds the record's lock waits for it and then has its entry.
  **Class:** concurrency/races
  **Probe design:** `lookDuringAWrite_waitsForItsEntry`: a restore's write-ahead entry is held at its reading of the watermark, inside the lock; a second thread looks, must be `BLOCKED` at 50 looks in a row or end, and must have seen one entry. It can fail: without the lock around the copy (M-G20) it has seen none.
  **Probe command + raw output:** `RESULT run=SUITE cases=22 failed=0 expected=0 matches`; `u084_inject.sh M-G20`: `FAIL com.google.common.truth.Platform$ComparisonFailureWithFacts: entries seen by a look during the write / value of    : iterable.size() / expected    : 1 / but was     : 0 / iterable was: []`; `RESULT run=M-G20 cases=22 failed=1 expected=1 matches`. At the start commit it fails for another reason, the methods do not exist: `FAIL java.lang.NoSuchMethodException: com.zegoggles.smssync.preferences.DataTypePreferences.beginSmsSelection()`
  **Limits:** this one order; that writers and the end of a selection hold the lock is read.
- **Claim:** A backup is told only while it chooses: afterwards it is off the list, also after an exception from the window or the forward query and after a failed window query.
  **Class:** other: resource
  **Probe design:** The fetch itself, with the list read by reflection during and after it. It can fail: under M-G13 the list is not empty after the first run.
  **Probe command + raw output:** `RESULT run=SUITE cases=22 failed=0 expected=0 matches`; `u084_inject.sh M-G13`: `FAIL com.google.common.truth.AssertionErrorWithFacts: selections after a first run / expected to be empty / but was: [com.zegoggles.smssync.preferences.DataTypePreferences$SmsSelection@6c3a4248, com.zegoggles.smssync.preferences.DataTypePreferences$SmsSelection@796e4108, com.zegoggles.smssync.preferences.DataTypePreferences$SmsSelect…`; `RESULT run=M-G13 cases=22 failed=1 expected=1 matches`. At the start commit there is no list: `FAIL java.lang.NoSuchFieldException: SMS_SELECTIONS`
  **Limits:** M-G13 fails at the first of the five checks, after a first run. The other four (a look-back, an exception from the window query and from the forward query, a failed window query) were seen in the green runs only; all five leave through the same `close()`: read.
- **Claim:** If a restore raises the watermark while a backup chooses, then with a limit of 2 the SMS above the raise is uploaded first and then the oldest of the others; without a limit the SMS above the raise is uploaded first, and when the upload stops after it, the next backup uploads the other one; and in two orders with a limit of 1 (a recorded row above the raise; the first backup after an upgrade) the older SMS is not passed over.
  **Class:** concurrency/races
  **Probe design:** Whole backups with a restore at the window or seed query, one with an upload that stops after one SMS. The first can fail at the start commit; the three guards fail under M-G16, M-G17 and M-G18, two of the four under M-G15.
  **Probe command + raw output:** `FAIL com.google.common.truth.AssertionErrorWithFacts: uploads of three backups / missing (2) / #1      : [4, 2] / #2      : [3] /  / unexpected (2) / #1      : [4] / #2      : [2, 3] / --- / expected: [[4, 2], [3], []] / but was : [[4], [2, 3], []]`; `RESULT run=SUITE cases=22 failed=0 expected=0 matches`; `u084_inject.sh M-G15`: `RESULT run=M-G15 cases=22 failed=2 expected=2 matches`; `u084_inject.sh M-G16`: `RESULT run=M-G16 cases=22 failed=1 expected=1 matches`; `u084_inject.sh M-G17`: `RESULT run=M-G17 cases=22 failed=1 expected=1 matches`; `u084_inject.sh M-G18`: `RESULT run=M-G18 cases=22 failed=2 expected=2 matches`
  **Limits:** four orders. That the next backup uploads the other SMS after the stop was seen in the green runs only. Without a limit there is one other SMS, so no order among several others is shown. Which SMS are lost or saved over all orders is not claimed (plan 2.5: a model outside the build).
- **Claim:** Recorded rows above the watermark take no place of the per-run limit, also when two rows share one entry or a restore adds them during the window query; with a limit of 1 a backup uploads one SMS.
  **Class:** other: selection against the provider's rows
  **Probe design:** Four backups with a limit of 1 over two rejected rows with one key and two later SMS; and a backup with a limit of 2 beside a restore of two rows. It can fail: at the start commit the four backups upload nothing; under M-G7, M-G8 (no stop at the limit) and M-G11.
  **Probe command + raw output:** `FAIL com.google.common.truth.AssertionErrorWithFacts: uploads of four backups / missing (2)   : [4], [5] / unexpected (2): [] [2 copies] / --- / expected      : [[], [4], [5], []] / but was       : [[], [], [], []]`; `RESULT run=SUITE cases=22 failed=0 expected=0 matches`; `u084_inject.sh M-G7`: `RESULT run=M-G7 cases=22 failed=5 expected=5 matches`; `u084_inject.sh M-G8`: `RESULT run=M-G8 cases=22 failed=1 expected=1 matches`; `u084_inject.sh M-G11`: `RESULT run=M-G11 cases=22 failed=4 expected=4 matches`
- **Claim:** After the upload of a late SMS the log says "append confirmed for SMS dated <t>, watermark stays at <w>"; after an SMS that advances the watermark, an MMS and a call it says "watermark advanced for …", as before.
  **Class:** other: log output
  **Probe design:** One backup with one of each; all lines about the watermark, in order. It can fail: at the start commit, and under M-G5 and M-G6.
  **Probe command + raw output:** `FAIL com.google.common.truth.AssertionErrorWithFacts: lines about the watermark / missing (1)   : BackupWorker: append confirmed for SMS dated 1699996400000, watermark stays at 1700000000000 / unexpected (1): BackupWorker: watermark advanced for SMS to 1699996400000 / --- / expected      : [BackupWorker: append confirmed for SMS dated 1699996400000, watermark stays at 1700000000000, BackupWorker: water…`; `RESULT run=SUITE cases=22 failed=0 expected=0 matches`; `u084_inject.sh M-G5`: `RESULT run=M-G5 cases=22 failed=1 expected=1 matches`; `u084_inject.sh M-G6`: `RESULT run=M-G6 cases=22 failed=1 expected=1 matches`
  **Limits:** the lines of the MMS and the call were seen in the green runs; no injection changes them. That they are "as before" is read: the text of that line is not edited.
- **Claim:** When the forward query fails with an exception the fetch does not tolerate, so that there is no forward cursor yet, the window cursor is closed.
  **Class:** other: resource
  **Probe design:** The fetch over a provider that answers the window query and throws at the forward query. A guard: it passes at the start commit. It can fail: under M-G19.
  **Probe command + raw output:** `RESULT run=SUITE cases=22 failed=0 expected=0 matches`; `u084_inject.sh M-G19`: `FAIL com.google.common.truth.AssertionErrorWithFacts: window cursor closed / expected to be true`; `RESULT run=M-G19 cases=22 failed=1 expected=1 matches`

**Not claimed** (the ten lines of plan 11a; section numbers are the plan's):

- *One hold of the lock, not two,* in `beginSmsSelection` (three readings and the entry on the list) and in `raiseSmsWatermark` (comparison and write): read, not observed. With two holds one after the other the tests can pass, because the other thread gets the lock only by chance in between, and no test can force that moment without a hook in the production code. **The code review has to read these two methods for this, and so does whoever edits them later.**
- *That the five writing methods and the end of a selection hold the lock when they touch the list and the sets:* read (L12; one `synchronized` block each). For four of the five methods (all but Skip) U-070's `recordLock_twoThreadsWithSeparatePreferences_everyEntryIsKept` shows with two threads that no entry of the **stored** record is lost; it passes unedited in I2 and I3. For Skip, the list and the sets it is reading alone. The code review reads `tellSelectionsAndPrune`, its five callers and `close()`.
- *That no deadlock is possible* (2.2): read. There is one lock of the app; inside it stand no query, upload or suspension and no other lock of the app, and the preferences' own locks are always taken inside it.
- *Which SMS are lost or saved over all possible orders* (section 2.5: 2,280,000 orders, among them 1,139,417 without a limit; Amendment A6's 1,160,000 with equal dates). These figures come from **a model the planner ran outside the build,** with the production classes for the fetch, the preferences, the queries, the record and the cursors, and stand-ins for the worker's loop, the converter, the provider and the storage. They were not run again for Amendment A7, because no production text has changed, and the build does not repeat them. The log may cite them as that and as nothing else. They are no frequencies.
- *Two workers at once on WorkManager's own threads,* on a phone or in the test library: the tests force single orders. That WorkManager runs all workers in the app's process is recalled (L4).
- *An SMS that two backups have both chosen* is uploaded by each: stated in 2.5, not cured, not probed here (`overlap_secondBackupInsideTheFirst_…` of U-070 shows it).
- *How long an operation waits for the lock,* and what a query without `LIMIT` costs on a phone.
- *Process death and cancellation while a backup chooses:* the list is a static field, the fetch does not suspend: read.
- *The second way to C11's state,* a read error in the first pass over the window rows: it goes through the same `catch` with no forward cursor; read. Story U-085 edits that pass.
- *Anything on a device:* AC-13.

## Phase Completion Report
---
story_id: "U-084"
phase: "implementation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-084/implementation-log.md"
story_status: "in-progress"
current_build_phase: "code-review"
files_changed:
  - "app/src/main/java/com/zegoggles/smssync/mail/MessageConverter.java"
  - "app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java"
  - "app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java"
  - "app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java"
  - "app/src/main/java/com/zegoggles/smssync/service/BackupQueryBuilder.java"
  - "app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt"
  - "app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/SmsRecordOverlapTest.kt"
tests_run: 1017
tests_passed: 1015
errors: []
notes: "2 tests skipped, as at the start. 28 injections detected, no repeat. AC-13 not run: not reachable."
---
