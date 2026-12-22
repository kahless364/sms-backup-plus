# U-070 Follow-up Tests: Mutation Log (review findings M-2 and L-3)

Test class: `app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsOverlapAndGuardsTest.kt` (six tests). Production code: as committed in `20035bfb`; no production change is part of this follow-up.

Protocol: the entry is written before the edit; the old text must occur exactly once; one mutation in the tree at a time; the whole test class runs; the file is restored from a pristine copy whatever the outcome. If an entry has no `restored` line, compare the file's `git hash-object` with `git rev-parse HEAD:<file>` and restore it first. Line breaks of the working tree (CRLF) are kept by every edit.

Before the mutations, on the unmodified code: 6 tests, 0 failures, 0 errors.

### M-F1 APPLYING 2026-12-22T21:42Z

- File: `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java` (old text occurs exactly once; blob before `38de99619791a23222c6db1b26f6e49a6a8ae2bb`)
- Old text:

```
            final long watermark = Math.max(stored, confirmedMaxDate);
```

- New text:

```
            final long watermark = confirmedMaxDate;
```

- Meant for `overlap_secondBackupInsideTheFirst...`. Why: the first run confirms late rows after the second stored a newer watermark; only the max keeps it at the newest row's date.
- Result: 6 tests, 2 failures, 0 errors.
  - Failed: `overlap_restoreRaisesTheWatermarkAndPrunesInsideABackup_noRowLost_atMostOneDuplicate`
    - Message: `com.google.common.truth.ComparisonFailureWithFacts: expected: 1700010800000 / but was : 1700000001000`
    - At: `tMostOneDuplicate(LateVisibleSmsOverlapAndGuardsTest.kt:169)`
  - Failed: `overlap_secondBackupInsideTheFirst_noRowLost_atMostTwice_thirdRunUploadsNothing`
    - Message: `com.google.common.truth.ComparisonFailureWithFacts: watermark after the overlapping runs / expected: 1700000004000 / but was : 1699998200000`
    - At: `RunUploadsNothing(LateVisibleSmsOverlapAndGuardsTest.kt:128)`
- Note: this result was copied from the saved test report after the restore; the report script had failed at the time.
- restored 2026-12-22T21:44Z: `git hash-object` `38de99619791a23222c6db1b26f6e49a6a8ae2bb`, `git rev-parse HEAD:<file>` `38de99619791a23222c6db1b26f6e49a6a8ae2bb`; `git status --short -- app/src/main` empty

### M-F2 APPLYING 2026-12-22T21:44Z

- File: `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java` (old text occurs exactly once; blob before `6af6f4551e551b23bc056a08afef53e694a4900d`)
- Old text:

```
            if (isRecorded(record, SmsBackupWindow.entryOf(window))) {
```

- New text:

```
            if (isRecorded(record, SmsBackupWindow.entryOf(window)) || window.getLong(window.getColumnIndex("date")) <= preferences.getMaxSyncedDate(DataType.SMS) - SmsBackupWindow.LOOK_BACK_MS) {
```

- Meant for `overlap_restoreRaisesTheWatermark...`. Why: judging the selected window rows against the raised watermark looks like a way to avoid the accepted duplicate, but it loses the late row the raise left more than W below.
- Result: 6 tests, 1 failures, 0 errors.
  - Failed: `overlap_restoreRaisesTheWatermarkAndPrunesInsideABackup_noRowLost_atMostOneDuplicate`
    - Message: `com.google.common.truth.AssertionErrorWithFacts: uploads of row 3 (all uploads: [1, 2, 4, 5]) / expected any of: 1..2 / but was        : 0`
    - At: `tMostOneDuplicate(LateVisibleSmsOverlapAndGuardsTest.kt:167)`
- restored 2026-12-22T21:45Z: `git hash-object` `6af6f4551e551b23bc056a08afef53e694a4900d`, `git rev-parse HEAD:<file>` `6af6f4551e551b23bc056a08afef53e694a4900d`; `git status --short -- app/src/main` empty

### M-F3a APPLYING 2026-12-22T21:45Z

- File: `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java` (old text occurs exactly once; blob before `38de99619791a23222c6db1b26f6e49a6a8ae2bb`)
- Old text:

```
        synchronized (SMS_RECORD_LOCK) {
            final long stored = storedSmsWatermark();
```

- New text:

```
        {
            final long stored = storedSmsWatermark();
```

- Meant for `recordLock_twoThreads...`. Why: the restore write no longer takes the lock, so its read-modify-write can overwrite entries of the other thread.
- Result: 6 tests, 1 failures, 0 errors.
  - Failed: `recordLock_twoThreadsWithSeparatePreferences_everyEntryIsKept`
    - Message: `com.google.common.truth.ComparisonFailureWithFacts: entries lost, of 600 / expected: 0 / but was : 146`
    - At: `_everyEntryIsKept(LateVisibleSmsOverlapAndGuardsTest.kt:221)`
- restored 2026-12-22T21:48Z: `git hash-object` `38de99619791a23222c6db1b26f6e49a6a8ae2bb`, `git rev-parse HEAD:<file>` `38de99619791a23222c6db1b26f6e49a6a8ae2bb`; `git status --short -- app/src/main` empty

### M-F3b APPLYING 2026-12-22T21:48Z

- File: `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java` (old text occurs exactly once; blob before `38de99619791a23222c6db1b26f6e49a6a8ae2bb`)
- Old text:

```
    private static final Object SMS_RECORD_LOCK = new Object();
```

- New text:

```
    private final Object SMS_RECORD_LOCK = new Object();
```

- Meant for `recordLock_twoThreads...`. Why: the lock is still there but is one per instance, so it excludes nothing between two DataTypePreferences objects.
- Result: 6 tests, 0 failures, 0 errors.
- restored 2026-12-22T21:50Z: `git hash-object` `38de99619791a23222c6db1b26f6e49a6a8ae2bb`, `git rev-parse HEAD:<file>` `38de99619791a23222c6db1b26f6e49a6a8ae2bb`; `git status --short -- app/src/main` empty

### M-F4 APPLYING 2026-12-22T21:50Z

- File: `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java` (old text occurs exactly once; blob before `6af6f4551e551b23bc056a08afef53e694a4900d`)
- Old text:

```
                        max > 0 ? remaining + SmsBackupWindow.countAbove(before, watermark) : max));
```

- New text:

```
                        max > 0 ? remaining : max));
```

- Meant for `widenedLimit...`. Why: this is the term the test exists for.
- Result: 6 tests, 1 failures, 0 errors.
  - Failed: `widenedLimit_recordedRowsAboveTheWatermark_doNotStarveALaterRow`
    - Message: `com.google.common.truth.AssertionErrorWithFacts: uploads of the first two runs / missing (1): 4 / --- / expected   : [4] / but was    : []`
    - At: `otStarveALaterRow(LateVisibleSmsOverlapAndGuardsTest.kt:240)`
- restored 2026-12-22T21:51Z: `git hash-object` `6af6f4551e551b23bc056a08afef53e694a4900d`, `git rev-parse HEAD:<file>` `6af6f4551e551b23bc056a08afef53e694a4900d`; `git status --short -- app/src/main` empty

### M-F5 APPLYING 2026-12-22T21:51Z

- File: `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` (old text occurs exactly once; blob before `ba667c4365993121fa91520a813ba84cdc5ae8d5`)
- Old text:

```
                        preferences.dataTypePreferences.recordExaminedSms(cursor.cursor)
```

- New text:

```
                        Log.d(TAG, "BackupWorker: examined row not recorded")
```

- Meant for `rejectedRowAboveTheWatermark...`. Why: a rejected row that is not recorded is selected again on every run.
- Result: 6 tests, 2 failures, 0 errors.
  - Failed: `rejectedRowAboveTheWatermark_recorded_notTriedAgain_laterRowUploaded`
    - Message: `com.google.common.truth.AssertionErrorWithFacts: transport calls of the run after the row was examined / expected to be empty / but was: [checkSettings, closeFolders]`
    - At: `_laterRowUploaded(LateVisibleSmsOverlapAndGuardsTest.kt:257)`
  - Failed: `widenedLimit_recordedRowsAboveTheWatermark_doNotStarveALaterRow`
    - Message: `com.google.common.truth.AssertionErrorWithFacts: uploads of the first two runs / missing (1): 4 / --- / expected   : [4] / but was    : []`
    - At: `otStarveALaterRow(LateVisibleSmsOverlapAndGuardsTest.kt:240)`
- restored 2026-12-22T21:52Z: `git hash-object` `ba667c4365993121fa91520a813ba84cdc5ae8d5`, `git rev-parse HEAD:<file>` `ba667c4365993121fa91520a813ba84cdc5ae8d5`; `git status --short -- app/src/main` empty

### M-F6 APPLYING 2026-12-22T21:52Z

- File: `app/src/main/java/com/zegoggles/smssync/service/BackupQueryBuilder.java` (old text occurs exactly once; blob before `43a23c4b0f2360451f73958bfd3fea4f015976a7`)
- Old text:

```
            String.valueOf(watermark),
```

- New text:

```
            String.valueOf(watermark - 1),
```

- Meant for `equalDatesSplitByTheLimit...`. Why: makes the window's upper bound exclusive (changed in the argument: the provider double refuses an unknown query text), so the second row of the date is out of reach.
- Result: 6 tests, 1 failures, 0 errors.
  - Failed: `equalDatesSplitByTheLimit_bothUploadedAcrossTwoRuns_neitherTwice`
    - Message: `com.google.common.truth.AssertionErrorWithFacts: uploads of the first two runs / missing (1): 3 / --- / expected   : [2, 3] / but was    : [2]`
    - At: `Runs_neitherTwice(LateVisibleSmsOverlapAndGuardsTest.kt:281)`
- restored 2026-12-22T21:53Z: `git hash-object` `43a23c4b0f2360451f73958bfd3fea4f015976a7`, `git rev-parse HEAD:<file>` `43a23c4b0f2360451f73958bfd3fea4f015976a7`; `git status --short -- app/src/main` empty

### Note after M-F1 to M-F6: M-F3b was not detected; the lock test was changed

M-F3b passed all six tests, so the first form of the lock test found a missing lock only by chance (M-F3a was caught). Reading of the cause: with the real preferences file, the disk write of each `commit()` takes far longer than the read-modify-write, so the two threads can miss each other for a whole run. The test now uses preferences held in memory, which removes the disk write. No other test in the class changed. Both lock mutations are repeated below as M-F3a2 and M-F3b2, three runs each, against the changed test.

### M-F3a2 APPLYING 2026-12-22T21:56Z

- File: `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java` (old text occurs exactly once; blob before `38de99619791a23222c6db1b26f6e49a6a8ae2bb`)
- Old text:

```
        synchronized (SMS_RECORD_LOCK) {
            final long stored = storedSmsWatermark();
```

- New text:

```
        {
            final long stored = storedSmsWatermark();
```

- Meant for `recordLock_twoThreads...`. Why: the restore write no longer takes the lock, so its read-modify-write can overwrite entries of the other thread.
- Result: 6 tests, 1 failures, 0 errors.
  - Failed: `recordLock_twoThreadsWithSeparatePreferences_everyEntryIsKept`
    - Message: `com.google.common.truth.ComparisonFailureWithFacts: entries lost, of 600 / expected: 0 / but was : 134`
    - At: `_everyEntryIsKept(LateVisibleSmsOverlapAndGuardsTest.kt:227)`
- Result: 6 tests, 1 failures, 0 errors.
  - Failed: `recordLock_twoThreadsWithSeparatePreferences_everyEntryIsKept`
    - Message: `com.google.common.truth.ComparisonFailureWithFacts: entries lost, of 600 / expected: 0 / but was : 119`
    - At: `_everyEntryIsKept(LateVisibleSmsOverlapAndGuardsTest.kt:227)`
- Result: 6 tests, 1 failures, 0 errors.
  - Failed: `recordLock_twoThreadsWithSeparatePreferences_everyEntryIsKept`
    - Message: `com.google.common.truth.ComparisonFailureWithFacts: entries lost, of 600 / expected: 0 / but was : 152`
    - At: `_everyEntryIsKept(LateVisibleSmsOverlapAndGuardsTest.kt:227)`
- restored 2026-12-22T21:57Z: `git hash-object` `38de99619791a23222c6db1b26f6e49a6a8ae2bb`, `git rev-parse HEAD:<file>` `38de99619791a23222c6db1b26f6e49a6a8ae2bb`; `git status --short -- app/src/main` empty

### M-F3b2 APPLYING 2026-12-22T21:57Z

- File: `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java` (old text occurs exactly once; blob before `38de99619791a23222c6db1b26f6e49a6a8ae2bb`)
- Old text:

```
    private static final Object SMS_RECORD_LOCK = new Object();
```

- New text:

```
    private final Object SMS_RECORD_LOCK = new Object();
```

- Meant for `recordLock_twoThreads...`. Why: the lock is still there but is one per instance, so it excludes nothing between two DataTypePreferences objects.
- Result: 6 tests, 1 failures, 0 errors.
  - Failed: `recordLock_twoThreadsWithSeparatePreferences_everyEntryIsKept`
    - Message: `com.google.common.truth.ComparisonFailureWithFacts: entries lost, of 600 / expected: 0 / but was : 230`
    - At: `_everyEntryIsKept(LateVisibleSmsOverlapAndGuardsTest.kt:227)`
- Result: 6 tests, 1 failures, 0 errors.
  - Failed: `recordLock_twoThreadsWithSeparatePreferences_everyEntryIsKept`
    - Message: `com.google.common.truth.ComparisonFailureWithFacts: entries lost, of 600 / expected: 0 / but was : 280`
    - At: `_everyEntryIsKept(LateVisibleSmsOverlapAndGuardsTest.kt:227)`
- Result: 6 tests, 1 failures, 0 errors.
  - Failed: `recordLock_twoThreadsWithSeparatePreferences_everyEntryIsKept`
    - Message: `com.google.common.truth.ComparisonFailureWithFacts: entries lost, of 600 / expected: 0 / but was : 206`
    - At: `_everyEntryIsKept(LateVisibleSmsOverlapAndGuardsTest.kt:227)`
- restored 2026-12-22T21:59Z: `git hash-object` `38de99619791a23222c6db1b26f6e49a6a8ae2bb`, `git rev-parse HEAD:<file>` `38de99619791a23222c6db1b26f6e49a6a8ae2bb`; `git status --short -- app/src/main` empty

### After the mutations

On the unmodified code, final form of the test class: three runs in a row, 6 tests, 0 failures, 0 errors each. The full gate ran once afterwards.
