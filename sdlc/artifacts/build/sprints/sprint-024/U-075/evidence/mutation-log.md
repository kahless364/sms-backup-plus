# U-075 mutation log

Protocol: U-075 plan 4.8 (U-074 AC-15 form: production change uncommitted; each changed production file saved and its
`sha256sum` recorded first (I4 step 2); a write-ahead entry; one Edit; one targeted run; restore by copying the saved
file; the hash shown equal to the saved one; `git status --porcelain -- app/src/main` listing only this story's files;
never present at a gate, a review or a commit). Repository-relative paths.

- `START` = `806b0f99daf4d9f0eb697904f5b77053ac04e8b5`
- `SB` = `af36208fae64dc0160deb61908a1898615594546231d9098308859e62bc6fe6f` (`app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt`)
- `SR` = `e79f58ab69999a12b5d0bf0c784c4b672da05a3fa32e198d9ecc29bc4b509ad4` (`app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt`)
- `SF` = `6b652403d7f00c8c5d41433bafaae3eceaff6672480c68369dbae3b911ba2350` (`app/src/main/java/com/zegoggles/smssync/service/WorkerForeground.kt`)
- `HB` = `3f2f0c7678fab5a7ddf5d36581f2df32cd19a643`, `HR` = `9be01b15210508393e750136ff127cc7eed3a968`, `HF` = `0782f85f1b3815790ac21c87b454fe1f972a34c1`
- `PROD_DIFF` = `8a4668563bd8643ebbcd12bb0f53c3bf6b8f6d24`

**Recovery note.** If a session is lost while an entry says `APPLYING` without a `restored` line, nothing else runs until
the file of that entry is restored only by `cp` from its pristine copy, or, if that copy is lost: `BackupWorker.kt`,
`RestoreWorker.kt` by `git cat-file --filters --path=<path> <HB|HR> > <path>`; `WorkerForeground.kt` by
`git cat-file blob <HF>` redirected to the file (LF; I3 recorded a CR count of 0); then `sha256sum` equals `SB`, `SR` or
`SF`. Never `git checkout` or `git restore` (they would remove the fix).

`FG3` = `BackupWorkerForegroundTest`, `BackupWorkerForegroundApi24Test`, `RestoreWorkerForegroundTest` (18 cases).

### M-F1a APPLYING 2026-12-22T22:39:29Z
- File `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt`, `sha256sum` before `af36208fae64dc0160deb61908a1898615594546231d9098308859e62bc6fe6f`.
- Edit: `setForegroundOrContinue(createBackupForegroundInfo(), TAG, "BackupWorker")` -> `setForeground(createBackupForegroundInfo())`
- Classes: FG3. Expected failing set: F1 `manual_foregroundRefused_continuesAndBacksUp`, F3 `skip_foregroundRefused_sameOutcomeAsAllowed`, F4 `manual_foregroundRefusedThroughFailedFuture_continuesAndBacksUp`, F5 `manual_foregroundRefusedThroughPendingFuture_continuesAndBacksUp`; every other case passes.

- run_exit=1, cases 18, failed 4: F4 (ForegroundServiceStartNotAllowedException), F5 (ForegroundServiceStartNotAllowedException), F1 (ForegroundServiceStartNotAllowedException), F3 (ForegroundServiceStartNotAllowedException); passed 14. Evidence `mutations/M-F1a-{cases,message}.txt`.
- expected: matches
- verdict: detected (4)
- restored: 2026-12-22T22:40:34Z sha256-ok diff-hash-ok porcelain-ok

### M-F1b APPLYING 2026-12-22T22:40:38Z
- File `app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt`, `sha256sum` before `e79f58ab69999a12b5d0bf0c784c4b672da05a3fa32e198d9ecc29bc4b509ad4`.
- Edit: `setForegroundOrContinue(createRestoreForegroundInfo(), TAG, "RestoreWorker")` -> `setForeground(createRestoreForegroundInfo())`
- Classes: FG3. Expected failing set: R2 `restore_foregroundRefused_continues`; every other case passes.

- run_exit=1, cases 18, failed 1: R2 (ForegroundServiceStartNotAllowedException); passed 17. Evidence `mutations/M-F1b-{cases,message}.txt`.
- expected: matches
- verdict: detected (1)
- restored: 2026-12-22T22:41:41Z sha256-ok diff-hash-ok porcelain-ok

### M-F2 APPLYING 2026-12-22T22:41:42Z
- File `app/src/main/java/com/zegoggles/smssync/service/WorkerForeground.kt`, `sha256sum` before `6b652403d7f00c8c5d41433bafaae3eceaff6672480c68369dbae3b911ba2350`.
- Edit: the six lines from `if (e is CancellationException) throw e` through `throw e` -> the `Log.w` line and `return false`
- Classes: FG3. Expected failing set: F9 `foreground_otherIllegalState_propagates`, F10 `foreground_typeException_propagates`, F12 `foreground_cancelled_endsCancelled`, F13 `manual_atApi24_otherIllegalState_propagatesWithoutLinkageError`, R3 `restore_foreground_otherIllegalState_propagates`, R4 `restore_foreground_typeException_propagates`, R5 `restore_foreground_cancelled_endsCancelled`; every other case passes.

- run_exit=1, cases 18, failed 7: F13 (AssertionErrorWithFacts), F12 (AssertionErrorWithFacts), F9 (AssertionErrorWithFacts), F10 (AssertionErrorWithFacts), R5 (AssertionErrorWithFacts), R3 (AssertionErrorWithFacts), R4 (AssertionErrorWithFacts); passed 11. Evidence `mutations/M-F2-{cases,message}.txt`.
- expected: matches
- verdict: detected (7)
- restored: 2026-12-22T22:42:47Z sha256-ok diff-hash-ok porcelain-ok

### M-F3 APPLYING 2026-12-22T22:42:48Z
- File `app/src/main/java/com/zegoggles/smssync/service/WorkerForeground.kt`, `sha256sum` before `6b652403d7f00c8c5d41433bafaae3eceaff6672480c68369dbae3b911ba2350`.
- Edit: `isRefusal` tests `android.app.ServiceStartNotAllowedException` in place of the refusal
- Classes: FG3. Expected failing set: F10 `foreground_typeException_propagates`, R4 `restore_foreground_typeException_propagates`; every other case passes.

- run_exit=1, cases 18, failed 2: F10 (AssertionErrorWithFacts), R4 (AssertionErrorWithFacts); passed 16. Evidence `mutations/M-F3-{cases,message}.txt`.
- expected: matches
- verdict: detected (2)
- restored: 2026-12-22T22:43:52Z sha256-ok diff-hash-ok porcelain-ok

### M-F4 APPLYING 2026-12-22T22:43:53Z
- File `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt`, `sha256sum` before `af36208fae64dc0160deb61908a1898615594546231d9098308859e62bc6fe6f`.
- Edit: the three lines of the `if (!backupType.isBackground())` block -> the call alone
- Classes: FG3. Expected failing set: F6 `automaticTypes_doNotRequestForeground`, F7 `automaticTypes_foregroundRefused_runAsToday`; every other case passes.

- run_exit=1, cases 18, failed 2: F6 (ComparisonFailureWithFacts), F7 (AssertionErrorWithFacts); passed 16. Evidence `mutations/M-F4-{cases,message}.txt`.
- expected: matches
- verdict: detected (2)
- restored: 2026-12-22T22:45:12Z sha256-ok diff-hash-ok porcelain-ok

### M-F5 APPLYING 2026-12-22T22:45:13Z
- File `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt`, `sha256sum` before `af36208fae64dc0160deb61908a1898615594546231d9098308859e62bc6fe6f`.
- Edit: `setForegroundOrContinue(createBackupForegroundInfo(), TAG, "BackupWorker")` -> `// M-F5: no foreground request`
- Classes: FG3. Expected failing set: F1 `manual_foregroundRefused_continuesAndBacksUp`, F3 `skip_foregroundRefused_sameOutcomeAsAllowed`, F4 `manual_foregroundRefusedThroughFailedFuture_continuesAndBacksUp`, F5 `manual_foregroundRefusedThroughPendingFuture_continuesAndBacksUp`, F8 `userStartedTypes_requestForegroundOnce`, F9 `foreground_otherIllegalState_propagates`, F10 `foreground_typeException_propagates`, F11 `foreground_securityException_propagates`, F12 `foreground_cancelled_endsCancelled`, F13 `manual_atApi24_otherIllegalState_propagatesWithoutLinkageError`; every other case passes.

- run_exit=1, cases 18, failed 10: F13 (AssertionErrorWithFacts), F12 (AssertionErrorWithFacts), F9 (AssertionErrorWithFacts), F11 (AssertionErrorWithFacts), F10 (AssertionErrorWithFacts), F4 (ComparisonFailureWithFacts), F5 (AssertionErrorWithFacts), F1 (ComparisonFailureWithFacts), F3 (ComparisonFailureWithFacts), F8 (ComparisonFailureWithFacts); passed 8. Evidence `mutations/M-F5-{cases,message}.txt`.
- expected: matches
- verdict: detected (10)
- restored: 2026-12-22T22:46:24Z sha256-ok diff-hash-ok porcelain-ok

### M-F6 APPLYING 2026-12-22T22:46:25Z
- File `app/src/main/java/com/zegoggles/smssync/service/WorkerForeground.kt`, `sha256sum` before `6b652403d7f00c8c5d41433bafaae3eceaff6672480c68369dbae3b911ba2350`.
- Edit: the `Log.w` line and `return false` -> `return false`
- Classes: FG3. Expected failing set: F1 `manual_foregroundRefused_continuesAndBacksUp`, F3 `skip_foregroundRefused_sameOutcomeAsAllowed`, F4 `manual_foregroundRefusedThroughFailedFuture_continuesAndBacksUp`, F5 `manual_foregroundRefusedThroughPendingFuture_continuesAndBacksUp`, R2 `restore_foregroundRefused_continues`; every other case passes.

- run_exit=1, cases 18, failed 5: F4 (ComparisonFailureWithFacts), F5 (ComparisonFailureWithFacts), F1 (ComparisonFailureWithFacts), F3 (ComparisonFailureWithFacts), R2 (ComparisonFailureWithFacts); passed 13. Evidence `mutations/M-F6-{cases,message}.txt`.
- expected: matches
- verdict: detected (5)
- restored: 2026-12-22T22:47:23Z sha256-ok diff-hash-ok porcelain-ok

### M-F7 APPLYING 2026-12-22T22:47:24Z
- File `app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt`, `sha256sum` before `e79f58ab69999a12b5d0bf0c784c4b672da05a3fa32e198d9ecc29bc4b509ad4`.
- Edit: `setForegroundOrContinue(createRestoreForegroundInfo(), TAG, "RestoreWorker")` -> `// M-F7: no foreground request`
- Classes: FG3. Expected failing set: R1 `restore_requestsForegroundOnce`, R2 `restore_foregroundRefused_continues`, R3 `restore_foreground_otherIllegalState_propagates`, R4 `restore_foreground_typeException_propagates`, R5 `restore_foreground_cancelled_endsCancelled`; every other case passes.

- run_exit=1, cases 18, failed 5: R2 (AssertionErrorWithFacts), R5 (AssertionErrorWithFacts), R3 (AssertionErrorWithFacts), R4 (AssertionErrorWithFacts), R1 (AssertionErrorWithFacts); passed 13. Evidence `mutations/M-F7-{cases,message}.txt`.
- expected: matches
- verdict: detected (5)
- restored: 2026-12-22T22:48:16Z sha256-ok diff-hash-ok porcelain-ok

### M-X1 APPLYING 2026-12-22T22:48:16Z
- File `app/src/main/java/com/zegoggles/smssync/service/WorkerForeground.kt`, `sha256sum` before `6b652403d7f00c8c5d41433bafaae3eceaff6672480c68369dbae3b911ba2350`.
- Edit: the `SDK_INT >= S &&` test removed (informational, not counted)
- Classes: FG3. Expected failing set: F13 alone, or none; every other case passes.

- run_exit=0, cases 18, failed 0: none; passed 18. Evidence `mutations/M-X1-{cases,message}.txt`.
- expected: matches
- verdict: informational
- restored: 2026-12-22T22:49:21Z sha256-ok diff-hash-ok porcelain-ok

### M-L11 APPLYING 2026-12-22T22:49:22Z
- File `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt`, `sha256sum` before `af36208fae64dc0160deb61908a1898615594546231d9098308859e62bc6fe6f`.
- Edit: a `setMaxSyncedDateAfterAppend(...)` line inserted before `val confirmedMaxDate ... appendMessages` (U-070's row)
- Classes: FG3 + NEW5. Expected failing set: B10 `ac9_appendFails`, B12 `ac9_cancelledDuringTheAppend`, B13 `ac10_deathAfterTheServerConfirmed`; every other case passes.

- run_exit=1, cases 67, failed 3: B13 (ComparisonFailureWithFacts), B10 (AssertionErrorWithFacts), B12 (AssertionErrorWithFacts); passed 64. Evidence `mutations/M-L11-{cases,message}.txt`.
- expected: matches
- verdict: detected (3)
- restored: 2026-12-22T22:50:37Z sha256-ok diff-hash-ok porcelain-ok

### M-L20 APPLYING 2026-12-22T22:50:41Z
- File `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt`, `sha256sum` before `af36208fae64dc0160deb61908a1898615594546231d9098308859e62bc6fe6f`.
- Edit: `if (cursor.type == DataType.SMS) {` -> `if (false) {` (U-070's row)
- Classes: FG3 + NEW5. Expected failing set: B17 `ac15_recordOnlyWritesKeepTheFirstRun`, B23 `ac21_rowsTheConverterRejects`; every other case passes.

- run_exit=1, cases 67, failed 2: B17 (ComparisonFailureWithFacts), B23 (AssertionErrorWithFacts); passed 65. Evidence `mutations/M-L20-{cases,message}.txt`.
- expected: matches
- verdict: detected (2)
- restored: 2026-12-22T22:51:47Z sha256-ok diff-hash-ok porcelain-ok

### M-L22 APPLYING 2026-12-22T22:51:48Z
- File `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt`, `sha256sum` before `af36208fae64dc0160deb61908a1898615594546231d9098308859e62bc6fe6f`.
- Edit: `if (type == DataType.SMS) {` -> `if (type == DataType.SMS || type == DataType.MMS) {` (U-070's row)
- Classes: FG3 + NEW5. Expected failing set: S3 `ac12_skipWithoutSms`; every other case passes.

- run_exit=1, cases 67, failed 1: S3 (ComparisonFailureWithFacts); passed 66. Evidence `mutations/M-L22-{cases,message}.txt`.
- expected: matches
- verdict: detected (1)
- restored: 2026-12-22T22:52:55Z sha256-ok diff-hash-ok porcelain-ok
