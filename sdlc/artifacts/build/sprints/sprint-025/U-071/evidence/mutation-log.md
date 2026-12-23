# U-071 mutation log (AC-10 (d); I5 step 5, Kotlin 2.4.21)

Protocol: U-071 plan 4.M, the U-067 plan I6 form (write-ahead entry with clock time, one Edit, one targeted run, restore by copying the pristine file, hash, diff-hash and porcelain check, `restored` line). Repository-relative paths.

- START: `2893e6a097f705142a9fff664a53065e0b705970`; the runs were made on the uncommitted I5 tree (HEAD `f4af1f12`)
- BW_BLOB (`BackupWorker.kt`): `523c77a11577ca976ac4c7f2f0896372c883092d` (equal to HEAD's)
- RW_BLOB (`RestoreWorker.kt`): `1a6a6209d81609f4c470fa9055cf8f351da2415d` (equal to HEAD's)
- PROD_DIFF (`git diff HEAD -- app/src/main k9mail-vendored | git hash-object --stdin`): `e69de29bb2d1d6434b8b29ae775ad8c2e48c5391` (empty: no forced edit)

Recovery note: If a session is lost while an entry says `APPLYING` and has no `restored` line, nothing else runs until the file's `git hash-object` has been compared with `BW_BLOB` or `RW_BLOB` and, if it differs, the file has been restored from the work folder's `pristine/`; if that copy is lost, `git cat-file --filters --path=<path> <BW_BLOB|RW_BLOB> > <path>` (writes the working-tree CRLF form). `git checkout` is never used.

Class set per entry: NEW3 = `BackupWorkerLoopCancellationTest` (2), `RestoreWorkerIntegrationTest` (19), `RestoreWorkerCheckpointTest` (20): 41 cases, all `PASS` in `I5-cases.txt`.

**U-067's 31 originals**
- `BackupWorkerLoopCancellationTest`: `backupCursors_cancelledAfterSecondAppend_stopsAtNextPass`, `backupCursors_notCancelled_appendsEveryRow`
- `RestoreWorkerCheckpointTest`: `ac1_resumeAfterCrash_10messages_crash5_finalCount10`, `ac2_checkpointWrittenAfterInsert_beforeLoopAdvance`, `ac3_zeroDuplicates_crashWindowAfterInsertBeforeCheckpoint`, `ac4_faultInjection_N20_K7_countEqualsN_noDuplicates`, `ac5_resumesFromCheckpoint_notFromZero`, `ac6_checkpointClearedOnSucceeded`, `ac7_checkpointRetainedOnInterruption_notClearedOnCrash`, `crashAfterK_doesNotThrowBefore_K`, `crashAfterK_throwsOnKthCall`, `executeRestoreWithValues_cancelledAfterThirdInsert_stopsAtNextPass`, `executeRestoreWithValues_cancelledBeforeFirstPass_insertsNothing`, `executeRestoreWithValues_notCancelled_insertsEveryItem`, `idempotency_secondRunNoDuplicates`, `inMemoryStore_clear_resetsToNoCheckpoint`, `inMemoryStore_read_returnsNoCheckpointWhenEmpty`, `inMemoryStore_write_thenRead_returnsValue`, `sharedPrefsStore_clear_resetsToNoCheckpoint`, `sharedPrefsStore_write_thenRead_roundTrip`
- `RestoreWorkerIntegrationTest`: `doWork_backoffCapExceeded_returnsFailureWithReason`, `doWork_imapRestore_cancelledDuringSecondImport_stopsAtNextPass`, `doWork_imapRestore_notCancelled_restoresEveryItem`, `doWork_mailExceptionFromTransport_returnsRetry`, `doWork_requiresLoginException_returnsFailure`, `doWork_restoreDisabled_returnsSuccessImmediately`, `doWork_withImapCallLogMessage_coversCallLogImport`, `doWork_withImapMessagesFailedImport_coversRestoreLoop`, `executeRestoreWithValues_emptyItems_returnsSuccessWithoutCheckpoint`, `executeRestoreWithValues_startIndexOne_skipsFirstItem`, `executeRestoreWithValues_threeItems_checkpointClearedOnSuccess`

**Later cases** (ten, all from U-074; I0 step 13's table)

| Case | Class | Loop it drives | Fails under U-067 mutation |
|------|-------|----------------|----------------------------|
| R1 `doWork_imapRestore_cancelledDuringSecondImport_endsCancelledWithoutErrorLine` | `RestoreWorkerIntegrationTest` | `runImapRestoreLoop` via `doWork` (site 2) | M-2a, M-2b |
| R2 `doWork_imapRestore_cancellationFromCheckSettings_endsCancelled` | same | none (before the loop) | none |
| R3 `doWork_imapRestore_cancellationFromImport_endsCancelled` | same | site 2; the callback throws | none |
| R4 `doWork_imapRestore_cancellationFromTransportFactory_endsCancelled` | same | none (before the loop) | none |
| R5 `doWork_imapRestore_illegalStateFromImport_notCancelled_illegalState` | same | site 2; the callback throws | none |
| R6 `doWork_exceptionFromTransportFactory_notCancelled_unrecoverableFailure` | same | none (before the loop) | none |
| R7 `doWork_imapRestore_cancellationExceptionWhileActive_isIllegalStateAsToday` | same | site 2; the callback throws | none |
| R8 `doWork_imapRestore_realExceptionWhileCancelled_endsCancelledWithOneWarning` | same | site 2; the callback throws | none |
| C1 `executeRestoreWithValues_cancelledAfterThirdInsert_endsCancelledWithoutErrorLine` | `RestoreWorkerCheckpointTest` | `executeRestoreWithValues` (site 3) | M-3a, M-3b |
| C2 `executeRestoreWithValues_illegalStateFromInterceptor_notCancelled_illegalState` | same | site 3; the interceptor throws | none |

Entries:

### M-1a APPLYING 2026-12-23T04:12:52Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt; hash before: 523c77a11577ca976ac4c7f2f0896372c883092d
- edit: site 1 (line 344) `currentCoroutineContext().ensureActive()` -> `coroutineContext.ensureActive()` (old binding)
- class set: NEW3 (41 cases); expected: of the originals only `backupCursors_cancelledAfterSecondAppend_stopsAtNextPass` fails (expected 2 but was 4); no later case fails

- run_exit: 1 (started 04:13:26Z, 69 s, `net=ok`; mutated line confirmed before the run; mutations/M-1a-run.txt, -cases.txt, -message.txt)
- cases: 41 (31 originals, 10 later)
- failed: 1 original, `backupCursors_cancelledAfterSecondAppend_stopsAtNextPass` (assertion: expected 2 but was 4); 0 later
- passed: 40
- expected: matches
- verdict: DETECTED
- restored: 2026-12-23T04:14:36Z hash-ok diff-hash-ok porcelain-ok

### M-1b APPLYING 2026-12-23T04:14:38Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt; hash before: 523c77a11577ca976ac4c7f2f0896372c883092d
- edit: site 1 (line 344) -> `if (false) currentCoroutineContext().ensureActive()` (check deleted)
- class set: NEW3 (41 cases); expected: the same one original fails; no later case fails

- run_exit: 1 (started 04:14:59Z, 55 s, `net=ok`; mutated line confirmed before the run; raw log and evidence of this run stay in the work folder)
- cases: 21 real cases in two classes; `RestoreWorkerCheckpointTest` did not run: one class-level failure (`classMethod`, tests=1) "Couldn't create lock file <home>/.robolectric-download-lock", caused by `FileNotFoundException … (Access is denied)`
- failed: `backupCursors_cancelledAfterSecondAppend_stopsAtNextPass` (expected 2 but was 4), and the class-level failure
- passed: 20
- expected: does not match (one class did not run)
- verdict: not conclusive: infrastructure (ruling 118); repeated once below, judged alone (`again=yes`)
- restored: 2026-12-23T04:15:55Z hash-ok diff-hash-ok porcelain-ok

### M-1b (repeat under ruling 118) APPLYING 2026-12-23T04:16:09Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt; hash before: 523c77a11577ca976ac4c7f2f0896372c883092d
- edit: site 1 (line 344) -> `if (false) currentCoroutineContext().ensureActive()` (check deleted), as above
- class set: NEW3 (41 cases); expected: the same one original fails; no later case fails; every class runs

- run_exit: 1 (started 04:16:27Z, 40 s, `net=ok`; mutated line confirmed before the run; mutations/M-1b-run.txt, -cases.txt, -message.txt are this run's)
- cases: 41 (31 originals, 10 later); every class ran
- failed: 1 original, `backupCursors_cancelledAfterSecondAppend_stopsAtNextPass` (assertion: expected 2 but was 4); 0 later
- passed: 40
- expected: matches
- verdict: DETECTED
- restored: 2026-12-23T04:17:08Z hash-ok diff-hash-ok porcelain-ok

### M-2a APPLYING 2026-12-23T04:17:10Z
- file: app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt; hash before: 1a6a6209d81609f4c470fa9055cf8f351da2415d
- edit: site 2 (three lines from line 313) call line -> `coroutineContext.ensureActive()` (old binding)
- class set: NEW3 (41 cases); expected: of the originals only `doWork_imapRestore_cancelledDuringSecondImport_stopsAtNextPass` fails (expected 2 but was 4); of the later cases R1 fails

- run_exit: 1 (started 04:17:26Z, 79 s, `net=ok`; mutated line confirmed before the run; mutations/M-2a-run.txt, -cases.txt, -message.txt)
- cases: 41 (31 originals, 10 later)
- failed: 1 original, `doWork_imapRestore_cancelledDuringSecondImport_stopsAtNextPass` (assertion: expected 2 but was 4); 1 later, R1 ("doWork() ends by throwing a CancellationException")
- passed: 39
- expected: matches
- verdict: DETECTED
- restored: 2026-12-23T04:18:47Z hash-ok diff-hash-ok porcelain-ok

### M-2b APPLYING 2026-12-23T04:18:50Z
- file: app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt; hash before: 1a6a6209d81609f4c470fa9055cf8f351da2415d
- edit: site 2 (three lines from line 313) call line -> `if (false) currentCoroutineContext().ensureActive()` (check deleted)
- class set: NEW3 (41 cases); expected: the same original and R1 fail

- run_exit: 1 (started 04:19:13Z, 65 s, `net=ok`; mutated line confirmed before the run; mutations/M-2b-run.txt, -cases.txt, -message.txt)
- cases: 41 (31 originals, 10 later)
- failed: 1 original, `doWork_imapRestore_cancelledDuringSecondImport_stopsAtNextPass` (assertion: expected 2 but was 4); 1 later, R1 ("doWork() ends by throwing a CancellationException")
- passed: 39
- expected: matches
- verdict: DETECTED
- restored: 2026-12-23T04:20:20Z hash-ok diff-hash-ok porcelain-ok

### M-3a APPLYING 2026-12-23T04:20:24Z
- file: app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt; hash before: 1a6a6209d81609f4c470fa9055cf8f351da2415d
- edit: site 3 (three lines from line 402) call line -> `coroutineContext.ensureActive()` (old binding)
- class set: NEW3 (41 cases); expected: of the originals `executeRestoreWithValues_cancelledAfterThirdInsert_stopsAtNextPass` (expected 3 but was 5) and `executeRestoreWithValues_cancelledBeforeFirstPass_insertsNothing` (expected 0 but was 5) fail; of the later cases C1 fails

- run_exit: 1 (started 04:20:48Z, 75 s, `net=ok`; mutated line confirmed before the run; mutations/M-3a-run.txt, -cases.txt, -message.txt)
- cases: 41 (31 originals, 10 later)
- failed: 2 originals, `executeRestoreWithValues_cancelledAfterThirdInsert_stopsAtNextPass` (assertion: expected 3 but was 5) and `executeRestoreWithValues_cancelledBeforeFirstPass_insertsNothing` (assertion: expected 0 but was 5); 1 later, C1 ("executeRestoreWithValues ends by throwing a CancellationException")
- passed: 38
- expected: matches
- verdict: DETECTED
- restored: 2026-12-23T04:22:05Z hash-ok diff-hash-ok porcelain-ok

### M-3b APPLYING 2026-12-23T04:22:08Z
- file: app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt; hash before: 1a6a6209d81609f4c470fa9055cf8f351da2415d
- edit: site 3 (three lines from line 402) call line -> `if (false) currentCoroutineContext().ensureActive()` (check deleted)
- class set: NEW3 (41 cases); expected: the same two originals and C1 fail

- run_exit: 1 (started 04:22:30Z, 85 s, `net=ok`; mutated line confirmed before the run; mutations/M-3b-run.txt, -cases.txt, -message.txt)
- cases: 41 (31 originals, 10 later)
- failed: 2 originals, `executeRestoreWithValues_cancelledAfterThirdInsert_stopsAtNextPass` (assertion: expected 3 but was 5) and `executeRestoreWithValues_cancelledBeforeFirstPass_insertsNothing` (assertion: expected 0 but was 5); 1 later, C1 ("executeRestoreWithValues ends by throwing a CancellationException")
- passed: 38
- expected: matches
- verdict: DETECTED
- restored: 2026-12-23T04:23:55Z hash-ok diff-hash-ok porcelain-ok

## Summary

| Id | Site | Failing of the 31 originals | Later cases failing | Expected | Verdict |
|----|------|-----------------------------|---------------------|----------|---------|
| M-1a | 1 (backup loop, old binding) | `backupCursors_cancelledAfterSecondAppend_stopsAtNextPass` | none | matches | DETECTED |
| M-1b | 1 (check deleted) | the same | none | matches (repeat; the first run was not conclusive: infrastructure, ruling 118) | DETECTED |
| M-2a | 2 (IMAP restore loop, old binding) | `doWork_imapRestore_cancelledDuringSecondImport_stopsAtNextPass` | R1 | matches | DETECTED |
| M-2b | 2 (check deleted) | the same | R1 | matches | DETECTED |
| M-3a | 3 (`executeRestoreWithValues`, old binding) | `executeRestoreWithValues_cancelledAfterThirdInsert_stopsAtNextPass`, `executeRestoreWithValues_cancelledBeforeFirstPass_insertsNothing` | C1 | matches | DETECTED |
| M-3b | 3 (check deleted) | the same two | C1 | matches | DETECTED |

The failing originals are those of U-067's `mutation-log.md`, with the same values. All six mutants compiled on Kotlin 2.4.21. Seven entries, seven `restored` lines.
