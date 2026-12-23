---
artifact_type: implementation-log
story_id: "U-079"
verdict: "PASS"
agent: "Developer"
timestamp: "2026-12-23T01:22:34Z"
files_changed: 1
files_created: 2
tests_added: 17
tests_passing: 879
---

# Implementation Log: U-079

## Summary

An SMS row whose address or body holds a binary value no longer stops every backup. The reader inside
`SmsBackupWindow.entryOf(Cursor)` catches `SQLiteException` and returns `[BLOB]`, the text the converter uses, so the row is
uploaded once and recognised afterwards. One production file changed, 17 tests added.

Plan: `sdlc/artifacts/build/sprints/sprint-025/U-079/plan.md` (iteration 1 with Amendment A1). Evidence: `evidence/` in this workspace.
"The work folder" is outside the repository; it holds the raw logs and the JUnit XML.

- `START` = `50480439d9100969c765666f1f1e279cf7b4766c` (branch `sdlc/modernization-plan`)
- `C0` = 864 (`@Test` count at `START`); 881 at the end = `C0` + 17
- `T0` = 864, `S0` = 2, failures 0, errors 0; at the end 881 tests, 2 skipped, 0 failures, 0 errors
- `com.zegoggles.smssync.preferences` 446/545 (81.8 %) at the start, 448/547 (81.9 %) at the end

## Step Results

| Step | Result |
|------|--------|
| I0 | Check script blob `e204e6f2…`. `text start` 0 mismatches; start blobs `c48dcc5b…`, `b5c6a75b…`, `523c77a1…` (`BackupWorker.kt`, recorded); seven `entryOf` lines as planned; AC-12 counts 1, 1, 1; porcelain empty; no daemon. Gate 01:08:32Z to 01:10:01Z: `exit=0`, 864 tests |
| I1 | F1 `a9c0c628…`, F2 `df8de294…`. Red run 01:11:13Z to 01:11:45Z: `exit=1`, 13 of 17 failed, `matches` |
| I2 | Fix blob `5b2679bf…`, numstat `9 1`, the two planned hunks, `text fixed` 0 mismatches. Green run 01:11:59Z to 01:12:40Z: `exit=0`, 17 of 17; with the regression classes 73 tests, 0 failures |
| I3 | Two hashes and `HW` in `evidence/mutation-log.md`; restore path of the helper script tested on a scratch repository |
| I4 | Seven injections, all detected, each failing set equal to the plan's; every restore proven by hash directly after its run |
| I5 | 7 `APPLYING`, 7 `restored`. Gate 01:19:29Z to 01:21:26Z: `exit=0`, 881 tests. All final checks as the plan expects |

Gradle runs: planned 11, run 11 (2 gates, 9 targeted), plus `./gradlew --status`. The lock-file rule (ruling 118) was not needed.
No run's log has a line about a download.

## Tests (17)

| Test | Criterion | Label, observed at `START` |
|------|-----------|----------------------------|
| `ac1_binaryBody_laterBackupsSucceed_rowUploadedOnce` | AC-1 | red |
| `ac1_binaryAddress_laterBackupsSucceed_rowUploadedOnce` | AC-1 | red |
| `ac2_binaryBody_rejectedRow_firstRun_recordedAndTheRestUploaded` | AC-2 | red |
| `ac2_binaryBody_rejectedRow_laterRun_recordedAndTheRestUploaded` | AC-2 | red |
| `ac2_binaryAddress_rejectedRow_firstRun_recordedAndTheRestUploaded` | AC-2 | red |
| `ac2_binaryAddress_rejectedRow_laterRun_recordedAndTheRestUploaded` | AC-2 | red |
| `ac3a_upgradeSeeding_binaryRowsNotUploaded_newSmsUploaded` | AC-3 (a) | red |
| `ac3b_skip_binaryRowsNotUploaded_laterSmsUploaded` | AC-3 (b) | red |
| `ac3c_entryAboveTheWatermark_binaryRowsUploadedOnce` | AC-3 (c) | red |
| `ac3d_binaryRowsVisibleLate_uploadedOnce` | AC-3 (d) | red |
| `ac4_firstRun_binaryBody_uploadedWithTheBlobText` | AC-4 | guard |
| `ac4_firstRun_binaryAddress_uploadedWithTheBlobText` | AC-4 | guard |
| `ac5a_normalRows_keysUnchanged` | AC-5 (a) | guard |
| `ac5b_binaryCells_sameKeyAsTheConvertedRow` | AC-5 (b) | red |
| `ac6_binaryDate_noKey` | AC-6 | red |
| `ac7_anotherException_isNotAbsorbed` | AC-7 | guard |
| `p1_realBlobInADatabase_throwsTheCaughtType_andGivesTheBlobKey` | P-1 | red |

**Red output (for the story's notes, `evidence/I1-red.txt`).** The ten tests through `doWork` fail with `failure reason / expected:
null / but was : fixture: BLOB read as text`. `ac5b` and `ac6` fail with `android.database.sqlite.SQLiteException: fixture: BLOB
read as text`. `p1` fails with `android.database.sqlite.SQLiteException: unknown error (code 0 SQLITE_OK): Unable to convert BLOB
to string`.

**The `p1` check (observation A1-O-2).** The message is the database's own about converting a binary value. The stack trace of that run
goes from the native `CursorWindow` read through `AbstractWindowedCursor.getString` and `SmsBackupWindow.java:112` to the test's
last assertion (`SmsBinaryColumnTest.kt:292`); the assertions before it had passed. Row D14 did not apply.

## Injections

| Id | Expected | Observed | Set equal |
|----|----------|----------|-----------|
| M-B1 | 13 | 13 | yes |
| M-B2 | 10 | 10 | yes |
| M-B3 | 9 | 9 | yes |
| M-B4 | 10 | 10 | yes |
| M-B5 | 1 (`ac7`) | 1 | yes |
| M-B6 | 1 (`ac5a`) | 1 | yes |
| M-B7 | 6 | 6 | yes |

Every one of the 17 tests fails under at least one injection (AC-10).

## Plan Obligations and Risks

- **P-1:** `getString` on a binary value throws `SQLiteException`: from the SDK sources (plan section 1) and observed with Robolectric's
  native SQLite at API level 29. Not observed on a phone, across a process boundary, or with a vendor's SMS provider.
- **P-2:** the `catch` is used, not `getType()`, so that this reader and the converter decide alike for every cursor (plan section 1).
- **P-3:** a row with a binary address is uploaded at `START`: `ac4_firstRun_binaryAddress_…` passed there.
- **P-4:** `text start` reported 0 mismatches.
- **R2** (first conversion of a whole MMS in a unit test) is settled by the green run: `ac1` and `ac2` assert the MMS upload and
  pass. The red run says nothing about it, because those tests fail before that point.
- **R6** (the shared key) is accepted by the story and stays as it is.
- **AC-16, device:** not run: not reachable without another app.

## Capabilities Inventory (`SmsBackupWindow.java`)

Only the reader inside `entryOf(Cursor)` changed; all other members are untouched (numstat `9 1`).

| Capability of the reader | Status |
|--------------------------|--------|
| A missing column gives null | RETAINED, `SmsBackupWindow.java:114` |
| A null value gives null, counted as empty | RETAINED, `:114` (`ac5a`, M-B6) |
| Any other value is read as text; keys of normal rows unchanged | RETAINED, `:114` (`ac5a`, `SmsBackupWindowTest`) |
| A read failure other than `SQLiteException` leaves the method | RETAINED, `:115` (`ac7`, M-B5) |

## Integration Path

No new production component. The changed reader is called from `BackupItemsFetcher.java:91`, `:110`, `:126`, `:166` and
`DataTypePreferences.java:137`, all reached from `BackupWorker.doWork`; the calls at the end are the seven of the start (IC-1). No
signature changed (IC-2).

## Contract Adherence

`integration_contracts` is empty; the plan's section 8 finds no contract that applies. For the wider requirement and design documents this
log relies on that section; they were not read again.

## Runtime Claims

Empty: the story makes no claim about interruption, concurrency, timing, file mechanics or hooks. Its one claim about the platform
(P-1) is tested by `p1`, within the limits stated above.

## Coverage

| Package (LINE) | Start | End | Of the end figure, in test files of the same package |
|----------------|-------|-----|-------------------------------------------------------|
| `preferences` | 446/545 (81.8 %) | 448/547 (81.9 %) | 24 of 24 (`InMemorySecretStore.java`) |
| `service` | 1101/1257 (87.6 %) | 1152/1316 (87.5 %) | 402 of 477 (nine files) |

The JaCoCo report also counts test classes that lie in the same package. The 59 lines `service` gained are exactly those of the new
fixture file `SmsBinaryColumnFixtures.kt` (50 of 59 covered), which is why its ratio is slightly lower: no production line of that
package changed. Without test files the end figures are `preferences` 424/523 (81.1 %) and `service` 750/839 (89.4 %).
The new `catch` is covered: `SmsBackupWindow$3` has 5 covered and 0 missed lines.

## Decision Rows and Substitutions

No row of the plan's section 7 fired. Substitutions, none of which changes a meaning:

- The runs, restores and clean checks of I4 were made by a helper script in the work folder. It restores directly after the Gradle run
  and reads the results afterwards; plan 4.8 lists the results check (4) before the restore (5). The task's rule asks for this order.
- The time in an `APPLYING` line is that of the clean check directly before the entry; that check is the one that closed the
  previous entry.
- `evidence/I5-final-checks.txt` has three added marker lines (`build-design-files-begin`, `-end`, `code-commits-end`) that show the empty outputs.

## Files Modified

- `app/src/main/java/com/zegoggles/smssync/preferences/SmsBackupWindow.java`: the guard (blob `5b2679bfc4ee671d630a796b3e8ee6bbc5e0d6ea`)

## Files Created

- `app/src/test/java/com/zegoggles/smssync/service/SmsBinaryColumnFixtures.kt`: the fixture, AC-8 (blob `a9c0c6285883d30a8ae4c8f24753bf7dea496225`)
- `app/src/test/java/com/zegoggles/smssync/service/SmsBinaryColumnTest.kt`: the 17 tests (blob `df8de29494084c704277d3b04e1dc00729a604c4`)
- Workspace: this log; `evidence/tools/u079_check.py`; `evidence/I0-{start,gate,junit-totals,jacoco-packages}.txt`; `evidence/I1-red.txt`;
  `evidence/I2-{checks,green}.txt`; `evidence/mutation-log.md`; `evidence/mutations/M-B1.txt` to `M-B7.txt`;
  `evidence/I5-{gate,junit-totals,jacoco-packages,window-classes,final-checks}.txt`

## Test Results

Final gate: 94 files, 881 tests, 0 failures, 0 errors, 2 skipped (the two of the start), every coverage floor passes.

## Regression Results

Story U-070's 50 tests and the six follow-up tests pass unedited (I2, 73 tests with the 17 new ones). No existing test file changed
(`tests-unchanged-exit=0`).

## Notes

- The counts and file lists are the working-tree forms; plan section 9 gives the commands to repeat on the commit.
- Debug APK of the final gate: `app/build/outputs/apk/debug/app-debug.apk`, 6,491,211 bytes, written 2026-12-23T01:20:11Z, sha256
  `0daa6e2cc1c6ea911bdea8c251cb53062d136b6ece3cb89ebfa2ba8c41e192d5`. It was not installed.

## Phase Completion Report
---
story_id: "U-079"
phase: "implementation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-079/implementation-log.md"
story_status: "in-progress"
current_build_phase: "code-review"
files_changed:
  - "app/src/main/java/com/zegoggles/smssync/preferences/SmsBackupWindow.java"
  - "app/src/test/java/com/zegoggles/smssync/service/SmsBinaryColumnFixtures.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/SmsBinaryColumnTest.kt"
tests_run: 881
tests_passed: 879
errors: []
notes: "2 tests skipped, as at the start. Nothing committed."
---
