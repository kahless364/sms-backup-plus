# U-070 Mutation Log (AC-24)

Protocol: U-070 plan section I8 (U-066 AC-9 form: production change uncommitted; `git hash-object` of every changed production file recorded first; one Edit, one targeted run, one restore by copying the pristine file, hash, diff-hash and porcelain checks, then a `restored` line; never present when a gate, a review or a commit runs). Repository-relative paths.

- `START` = `fd70325ac851febe8447e428ed0192a10710a89d`
- Blobs: SBW_NEW `c48dcc5b0d386c5d803e3a7a2f1bb30077032f6a`, LVC_NEW `f8e920a6f76251ee70e5b35f19e018646b667ecb`, DTP_NEW `38de99619791a23222c6db1b26f6e49a6a8ae2bb`, BQB_NEW `43a23c4b0f2360451f73958bfd3fea4f015976a7`, BIF_NEW `6af6f4551e551b23bc056a08afef53e694a4900d`, BW_NEW `ba667c4365993121fa91520a813ba84cdc5ae8d5`, RW_NEW `dc84c4f50f9c49740ddf49cad2f4ac4a39f5f281`
- `PROD_DIFF` = `63a0f8fc078aa754f8d0d68b384a6f7c2011a2f3`
- **Recovery note.** If a session is lost while an entry says `APPLYING` and has no `restored` line, nothing else runs until the file's hash has been compared with its `<NAME>_NEW` and, if it differs, the file has been restored from its pristine copy. If that copy is lost, restore by blob:
  - tracked CRLF files: `git cat-file --filters --path=<path> <blob> > <path>`;
  - new files: `git cat-file blob <blob> > <path>` (I7 recorded LF for both new files).

  Then check that `git hash-object` equals the blob. `git checkout` is never used: it would discard the change.
- Comparison tool: no `diff` or `cmp` is called (Record 18); equality of files is shown by `git diff --no-index --quiet` or `sha256sum`.
- Corrected expected sets (story, plan gates iteration 2, binding): M-L8 (a) = B2, B4, B19, B21, B25, B26; M-L4 (a) = the plan's set plus B26.
- Runs use the class set NEW5 (49 cases), plus SIZE (Z1) for M-L13 (a) and (b). The run script restores the pristine file immediately after the Gradle call, whatever its outcome.

Entries follow. A line `restored` closes each one.

### M-L1 APPLYING 2026-11-21T17:21Z
- File `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java`, hash before `6af6f4551e551b23bc056a08afef53e694a4900d` (BIF_NEW).
- Edit: `        final Cursor window = performQuery(queryBuilder.buildSmsWindowQuery(group, watermark));` -> `        final Cursor window = emptyCursor();`
- Class set NEW5. Expected failing set (23): R1, R2, B1, B2, B3, B4, B5, B7, B9, B10, B11, B12, B13, B14, B18, B21, B23, B24, B25, B26, S2, S9, S11.

- run_exit=1 (test failures), cases 49, failed 23: B1, B2, B3, B4, B5, B7, B9, B10, B11, B12, B13, B14, B18, B21, B23, B24, B25, B26, R1, R2, S2, S9, S11; passed 26. Evidence `mutations/M-L1*.txt`.
- expected: matches
- verdict: detected (23 tests)
- restored: 2026-11-21T17:21Z hash-ok diff-hash-ok porcelain-ok (hash `6af6f4551e551b23bc056a08afef53e694a4900d` = BIF_NEW; `git diff HEAD -- app/src/main` hash `63a0f8fc...`; porcelain as listed)

### M-L2 (i) APPLYING 2026-11-21T17:23Z
- File `app/src/main/java/com/zegoggles/smssync/service/BackupQueryBuilder.java`, hash before `43a23c4b0f2360451f73958bfd3fea4f015976a7` (BQB_NEW).
- Edit: `            String.valueOf(watermark - SmsBackupWindow.LOOK_BACK_MS),` -> `            String.valueOf(Long.MIN_VALUE),`
- Class set NEW5. Expected failing set (8): B4, B6, B18, B21, B22, S1, Q1, Q3.

- run_exit=1 (test failures), cases 49, failed 8: B4, B6, B18, B21, B22, Q1, Q3, S1; passed 41. Evidence `mutations/M-L2i*.txt`.
- expected: matches
- verdict: detected (8 tests)
- restored: 2026-11-21T17:25Z hash-ok diff-hash-ok porcelain-ok (BQB hash = BQB_NEW)

### M-L2 (ii) APPLYING 2026-11-21T17:25Z
- File `app/src/main/java/com/zegoggles/smssync/service/BackupQueryBuilder.java`, hash before `43a23c4b0f2360451f73958bfd3fea4f015976a7` (BQB_NEW).
- Edit: `            String.valueOf(watermark - SmsBackupWindow.LOOK_BACK_MS),` -> `            String.valueOf(watermark - 10 * SmsBackupWindow.LOOK_BACK_MS),`
- Class set NEW5. Expected failing set (8): B4, B6, B18, B21, B22, S1, Q1, Q3.

- run_exit=1 (test failures), cases 49, failed 8: B4, B6, B18, B21, B22, Q1, Q3, S1; passed 41. Evidence `mutations/M-L2ii*.txt`.
- expected: matches
- verdict: detected (8 tests)
- restored: 2026-11-21T17:28Z hash-ok diff-hash-ok porcelain-ok (BQB hash = BQB_NEW)

### M-L3 (3 h) APPLYING 2026-11-21T17:28Z
- File `app/src/main/java/com/zegoggles/smssync/preferences/SmsBackupWindow.java`, hash before `c48dcc5b0d386c5d803e3a7a2f1bb30077032f6a` (SBW_NEW).
- Edit: `    public static final long LOOK_BACK_MS = 21_600_000L;` -> `    public static final long LOOK_BACK_MS = 10_800_000L;`
- Class set NEW5. Expected failing set (9): B1, B4, B5, B14, B22, B26, W1, Q1, Q3.

- run_exit=1 (test failures), cases 49, failed 9: B1, B4, B5, B14, B22, B26, Q1, Q3, W1; passed 40. Evidence `mutations/M-L3-3h*.txt`.
- expected: matches
- verdict: detected (9 tests)
- restored: 2026-11-21T17:31Z hash-ok diff-hash-ok porcelain-ok (SBW hash = SBW_NEW)

### M-L3 (7 h) APPLYING 2026-11-21T17:32Z
- File `app/src/main/java/com/zegoggles/smssync/preferences/SmsBackupWindow.java`, hash before `c48dcc5b0d386c5d803e3a7a2f1bb30077032f6a` (SBW_NEW).
- Edit: `    public static final long LOOK_BACK_MS = 21_600_000L;` -> `    public static final long LOOK_BACK_MS = 25_200_000L;`
- Class set NEW5. Expected failing set (7): B4, B6, B21, B22, W1, Q1, Q3.

- run_exit=1 (test failures), cases 49, failed 7: B4, B6, B21, B22, Q1, Q3, W1; passed 42. Evidence `mutations/M-L3-7h*.txt`.
- expected: matches
- verdict: detected (7 tests)
- restored: 2026-11-21T17:35Z hash-ok diff-hash-ok porcelain-ok (SBW hash = SBW_NEW)

### M-L4 (a) APPLYING 2026-11-21T17:35Z
- File `app/src/main/java/com/zegoggles/smssync/service/BackupQueryBuilder.java`, hash before `43a23c4b0f2360451f73958bfd3fea4f015976a7` (BQB_NEW).
- Edit: `                "%s > ? AND %s <= ? AND %s <> ? %s",` -> `                "%s >= ? AND %s <= ? AND %s <> ? %s",`
- Class set NEW5. Expected failing set (corrected by the story's iteration-2 block: the plan's 8 plus B26) (9): B4, B6, B21, B22, B25, B26, S1, Q1, Q2.

- run_exit=1 (test failures), cases 49, failed 9: B4, B6, B21, B22, B25, B26, Q1, Q2, S1; passed 40. Evidence `mutations/M-L4a*.txt`.
- expected: matches (against the corrected set, B26 included)
- verdict: detected (9 tests)
- restored: 2026-11-21T17:38Z hash-ok diff-hash-ok porcelain-ok (BQB hash = BQB_NEW)

### M-L4 (b) APPLYING 2026-11-21T17:38Z
- File `app/src/main/java/com/zegoggles/smssync/service/BackupQueryBuilder.java`, hash before `43a23c4b0f2360451f73958bfd3fea4f015976a7` (BQB_NEW).
- Edit: `            String.valueOf(watermark - SmsBackupWindow.LOOK_BACK_MS),` -> `            String.valueOf(watermark - SmsBackupWindow.LOOK_BACK_MS + 1),`
- Class set NEW5. Expected failing set (4): B4, B5, Q1, Q3.

- run_exit=1 (test failures), cases 49, failed 4: B4, B5, Q1, Q3; passed 45. Evidence `mutations/M-L4b*.txt`.
- expected: matches
- verdict: detected (4 tests)
- restored: 2026-11-21T17:41Z hash-ok diff-hash-ok porcelain-ok (BQB hash = BQB_NEW)

### M-L5 APPLYING 2026-11-21T17:41Z
- File `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java`, hash before `6af6f4551e551b23bc056a08afef53e694a4900d` (BIF_NEW).
- Edit: `            if (isRecorded(record, SmsBackupWindow.entryOf(window))) {` -> `            if (false) {`
- Class set NEW5. Expected failing set (33): R1, R2, R3, B1, B2, B3, B4, B5, B7, B8, B9, B10, B11, B12, B13, B14, B16, B18, B21, B22, B23, B24, B25, B26, S1, S2, S5, S6, S7, S8, S9, S10, S11.

- run_exit=1 (test failures), cases 49, failed 33: B1, B2, B3, B4, B5, B7, B8, B9, B10, B11, B12, B13, B14, B16, B18, B21, B22, B23, B24, B25, B26, R1, R2, R3, S1, S2, S5, S6, S7, S8, S9, S10, S11; passed 16. Evidence `mutations/M-L5*.txt`.
- expected: matches
- verdict: detected (33 tests)
- restored: 2026-11-21T17:44Z hash-ok diff-hash-ok porcelain-ok (BIF hash = BIF_NEW)

### M-L6 APPLYING 2026-11-21T17:45Z
- File `app/src/main/java/com/zegoggles/smssync/preferences/SmsBackupWindow.java`, hash before `c48dcc5b0d386c5d803e3a7a2f1bb30077032f6a` (SBW_NEW).
- Edit: `                row.get(Telephony.TextBasedSmsColumns.BODY));` -> `                row.get(Telephony.TextBasedSmsColumns.BODY) + row.get(Telephony.TextBasedSmsColumns.TYPE));`
- Class set NEW5. Expected failing set (7): B8, B18, B21, S1, S2, S6, W4.

- run_exit=1 (test failures), cases 49, failed 7: B8, B18, B21, S1, S2, S6, W4; passed 42. Evidence `mutations/M-L6*.txt`.
- expected: matches
- verdict: detected (7 tests)
- restored: 2026-11-21T17:47Z hash-ok diff-hash-ok porcelain-ok (SBW hash = SBW_NEW)

### M-L7 APPLYING 2026-11-21T17:47Z
- File `app/src/main/java/com/zegoggles/smssync/preferences/SmsBackupWindow.java`, hash before `c48dcc5b0d386c5d803e3a7a2f1bb30077032f6a` (SBW_NEW).
- Edit: `                row.get(Telephony.TextBasedSmsColumns.BODY));` -> `                row.get(Telephony.TextBasedSmsColumns.BODY) + row.get("_id"));`
- Class set NEW5. Expected failing set (12): B18, B21, B26, S1, S2, S6, S7, S8, S9, S10, S11, W4.

- run_exit=1 (test failures), cases 49, failed 12: B18, B21, B26, S1, S2, S6, S7, S8, S9, S10, S11, W4; passed 37. Evidence `mutations/M-L7*.txt`.
- expected: matches
- verdict: detected (12 tests)
- restored: 2026-11-21T17:49Z hash-ok diff-hash-ok porcelain-ok (SBW hash = SBW_NEW)

### M-L8 (a) APPLYING 2026-11-21T17:50Z
- File `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java`, hash before `6af6f4551e551b23bc056a08afef53e694a4900d` (BIF_NEW).
- Edit: `        if (dataType == DataType.SMS) {` -> `        if (dataType == DataType.SMS || dataType == DataType.MMS) {`
- Class set NEW5. Expected failing set (corrected by the story's iteration-2 block, not the plan's row) (6): B2, B4, B19, B21, B25, B26.

- run_exit=1 (test failures), cases 49, failed 6: B2, B4, B19, B21, B25, B26; passed 43. Evidence `mutations/M-L8a*.txt`.
- expected: matches (against the corrected set)
- verdict: detected (6 tests)
- restored: 2026-11-21T17:53Z hash-ok diff-hash-ok porcelain-ok (BIF hash = BIF_NEW)

### M-L8 (b) APPLYING 2026-11-21T17:53Z
- File `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java`, hash before `38de99619791a23222c6db1b26f6e49a6a8ae2bb` (DTP_NEW).
- Edit: `        if (dataType != DataType.SMS) {` -> `        if (dataType == DataType.CALLLOG) {`
- Class set NEW5. Expected failing set (1): B20.

- run_exit=1 (test failures), cases 49, failed 1: B20; passed 48. Evidence `mutations/M-L8b*.txt`.
- expected: matches
- verdict: detected (1 test)
- restored: 2026-11-21T17:56Z hash-ok diff-hash-ok porcelain-ok (DTP hash = DTP_NEW)

### M-L9 (a) APPLYING 2026-11-21T17:56Z
- File `app/src/main/java/com/zegoggles/smssync/service/BackupQueryBuilder.java`, hash before `43a23c4b0f2360451f73958bfd3fea4f015976a7` (BQB_NEW).
- Edit (the plan's two-line old text; only its first line changes, and that line is unique in the file, so it is applied as a one-line replacement with the same effect): `            String.valueOf(Telephony.TextBasedSmsColumns.MESSAGE_TYPE_DRAFT)` -> `            String.valueOf(-1)`
- Class set NEW5. Expected failing set (3): B4, Q1, Q3.

- Edit as applied (correction of the line above: the one-line text occurs twice in the file, so the first attempt was refused and changed nothing; the plan's two-line form was applied): `            String.valueOf(Telephony.TextBasedSmsColumns.MESSAGE_TYPE_DRAFT)` + newline + `        };` -> `            String.valueOf(-1)` + newline + `        };`. `git diff --no-index --numstat` of the pristine copy against the mutated file showed `1 1` (one line changed).
- run_exit=1 (test failures), cases 49, failed 3: B4, Q1, Q3; passed 46. Evidence `mutations/M-L9a*.txt`.
- expected: matches
- verdict: detected (3 tests)
- restored: 2026-11-21T17:59Z hash-ok diff-hash-ok porcelain-ok (BQB hash = BQB_NEW)

### M-L9 (b) APPLYING 2026-11-21T17:59Z
- File `app/src/main/java/com/zegoggles/smssync/service/BackupQueryBuilder.java`, hash before `43a23c4b0f2360451f73958bfd3fea4f015976a7` (BQB_NEW).
- Edit: `                    groupSelection(SMS, groupIds)).trim(),` + newline + `            windowArgs(watermark),` -> `                    "").trim(),` + newline + `            windowArgs(watermark),`
- Class set NEW5. Expected failing set (2): B4, Q2.

- run_exit=1 (test failures), cases 49, failed 2: B4, Q2; passed 47. Evidence `mutations/M-L9b*.txt`.
- expected: matches
- verdict: detected (2 tests)
- restored: 2026-11-21T18:02Z hash-ok diff-hash-ok porcelain-ok (BQB hash = BQB_NEW)

### M-L10 APPLYING 2026-11-21T18:02Z
- File `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java`, hash before `38de99619791a23222c6db1b26f6e49a6a8ae2bb` (DTP_NEW).
- Edit: `            final long watermark = Math.max(stored, confirmedMaxDate);` -> `            final long watermark = confirmedMaxDate;`
- Class set NEW5. Expected failing set (7): R1, R2, B1, B14, B15, B21, W4.

- run_exit=1 (test failures), cases 49, failed 7: B1, B14, B15, B21, R1, R2, W4; passed 42. Evidence `mutations/M-L10*.txt`.
- expected: matches
- verdict: detected (7 tests)
- restored: 2026-11-21T18:05Z hash-ok diff-hash-ok porcelain-ok (DTP hash = DTP_NEW)

### M-L11 APPLYING 2026-11-21T18:06Z
- File `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt`, hash before `ba667c4365993121fa91520a813ba84cdc5ae8d5` (BW_NEW).
- Edit: `        val confirmedMaxDate: Long = transport.appendMessages(folder, result)` -> `        dataTypePreferences.setMaxSyncedDateAfterAppend(type, DataType.Defaults.MAX_SYNCED_DATE, result.mapList)` + newline + the same `val confirmedMaxDate` line.
- Class set NEW5. Expected failing set (3): B10, B12, B13.

- run_exit=1 (test failures), cases 49, failed 3: B10, B12, B13; passed 46. Evidence `mutations/M-L11*.txt`.
- expected: matches
- verdict: detected (3 tests)
- restored: 2026-11-21T18:09Z hash-ok diff-hash-ok porcelain-ok (BW hash = BW_NEW)

### M-L12 (a) APPLYING 2026-11-21T18:09Z
- File `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java`, hash before `38de99619791a23222c6db1b26f6e49a6a8ae2bb` (DTP_NEW).
- Edit: `            final SharedPreferences.Editor editor = sharedPreferences.edit()` + newline + `                .putLong(dataType.maxSyncedPreference, watermark);` -> `            sharedPreferences.edit().putLong(dataType.maxSyncedPreference, watermark).commit();` + newline + `            final SharedPreferences.Editor editor = sharedPreferences.edit();`
- Class set NEW5. Expected failing set (2): B13, W4.

- run_exit=1 (test failures), cases 49, failed 2: B13, W4; passed 47. Evidence `mutations/M-L12a*.txt`.
- expected: matches
- verdict: detected (2 tests)
- restored: 2026-11-21T18:12Z hash-ok diff-hash-ok porcelain-ok (DTP hash = DTP_NEW)

### M-L12 (b) APPLYING 2026-11-21T18:13Z
- File `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java`, hash before `38de99619791a23222c6db1b26f6e49a6a8ae2bb` (DTP_NEW).
- Edit: the three lines `                editor.putInt(SmsBackupWindow.MARKER_KEY, SmsBackupWindow.RECORD_VERSION);` / `            }` / `            return editor.commit();` -> the first two unchanged, then `            editor.apply();` / `            return true;`
- Class set NEW5. Expected failing set (2): B13, W4.

- run_exit=1 (test failures), cases 49, failed 2: B13, W4; passed 47. Evidence `mutations/M-L12b*.txt`.
- expected: matches
- verdict: detected (2 tests)
- restored: 2026-11-21T18:16Z hash-ok diff-hash-ok porcelain-ok (DTP hash = DTP_NEW)

### M-L13 (a) APPLYING 2026-11-21T18:16Z
- File `app/src/main/java/com/zegoggles/smssync/preferences/SmsBackupWindow.java`, hash before `c48dcc5b0d386c5d803e3a7a2f1bb30077032f6a` (SBW_NEW).
- Edit: `        if (watermark <= 0) return;` -> `        if (true) return;`
- Class set NEW5 + SIZE (Z1). Expected failing set (4): B22, W3, W6, Z1.

- run_exit=1 (test failures), cases 50 (NEW5 + SIZE), failed 4: B22, W3, W6, Z1; passed 46. Evidence `mutations/M-L13a*.txt`.
- expected: matches
- verdict: detected (4 tests)
- restored: 2026-11-21T18:33Z hash-ok diff-hash-ok porcelain-ok (SBW hash = SBW_NEW)

### M-L13 (b) APPLYING 2026-11-21T18:34Z
- File `app/src/main/java/com/zegoggles/smssync/preferences/SmsBackupWindow.java`, hash before `c48dcc5b0d386c5d803e3a7a2f1bb30077032f6a` (SBW_NEW).
- Edit: `        final long bound = watermark - LOOK_BACK_MS;` -> `        final long bound = watermark - LOOK_BACK_MS + 1;`
- Class set NEW5 + SIZE (Z1). Expected failing set (3): B22, W3, W6 (Z1 passes).

- run_exit=1 (test failures), cases 50 (NEW5 + SIZE), failed 3: B22, W3, W6; passed 47 (Z1 passes, as listed). Evidence `mutations/M-L13b*.txt`.
- expected: matches
- verdict: detected (3 tests)
- restored: 2026-11-21T18:41Z hash-ok diff-hash-ok porcelain-ok (SBW hash = SBW_NEW)

### M-L14 (a) APPLYING 2026-11-21T18:41Z
- File `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java`, hash before `38de99619791a23222c6db1b26f6e49a6a8ae2bb` (DTP_NEW).
- Edit: `            editor.remove(SmsBackupWindow.RECORD_KEY);` + newline + `            editor.remove(SmsBackupWindow.MARKER_KEY);` -> `            editor.remove(SmsBackupWindow.MARKER_KEY);`
- Class set NEW5. Expected failing set (2): S5, W5.

- run_exit=1 (test failures), cases 49, failed 2: S5, W5; passed 47. Evidence `mutations/M-L14a*.txt`.
- expected: matches
- verdict: detected (2 tests)
- restored: 2026-11-21T18:45Z hash-ok diff-hash-ok porcelain-ok (DTP hash = DTP_NEW)

### M-L14 (b) APPLYING 2026-11-21T18:45Z
- File `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java`, hash before `38de99619791a23222c6db1b26f6e49a6a8ae2bb` (DTP_NEW).
- Edit: `            editor.remove(SmsBackupWindow.RECORD_KEY);` + newline + `            editor.remove(SmsBackupWindow.MARKER_KEY);` -> `            editor.remove(SmsBackupWindow.RECORD_KEY);`
- Class set NEW5. Expected failing set (2): S5, W5.

- run_exit=1 (test failures), cases 49, failed 2: S5, W5; passed 47. Evidence `mutations/M-L14b*.txt`.
- expected: matches
- verdict: detected (2 tests)
- restored: 2026-11-21T18:50Z hash-ok diff-hash-ok porcelain-ok (DTP hash = DTP_NEW)

### M-L15 APPLYING 2026-11-21T18:50Z
- File `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java`, hash before `6af6f4551e551b23bc056a08afef53e694a4900d` (BIF_NEW).
- Edit: `                ? queryEntries(queryBuilder.buildSmsSeedQuery(newest))` -> `                ? new HashSet<String>()`
- Class set NEW5. Expected failing set (3): S1, S2, S6.

- run_exit=1 (test failures), cases 49, failed 3: S1, S2, S6; passed 46. Evidence `mutations/M-L15*.txt`.
- expected: matches
- verdict: detected (3 tests)
- restored: 2026-11-21T18:53Z hash-ok diff-hash-ok porcelain-ok (BIF hash = BIF_NEW)

### M-L16 (a) APPLYING 2026-11-21T18:54Z
- File `app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt`, hash before `dc84c4f50f9c49740ddf49cad2f4ac4a39f5f281` (RW_NEW).
- Edit: `            preferences.dataTypePreferences.recordRestoredSms(values)` + newline + `            val uri = ctx.contentResolver.insert(Consts.SMS_PROVIDER, values)` -> the `val uri` line alone (the record line deleted; its comment stays).
- Class set NEW5. Expected failing set (3): S7, S8, S9.

- run_exit=1 (test failures), cases 49, failed 3: S7, S8, S9; passed 46. Evidence `mutations/M-L16a*.txt`.
- expected: matches
- verdict: detected (3 tests)
- restored: 2026-11-21T18:57Z hash-ok diff-hash-ok porcelain-ok (RW hash = RW_NEW)

### M-L16 (b) APPLYING 2026-11-21T18:57Z
- File `app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt`, hash before `dc84c4f50f9c49740ddf49cad2f4ac4a39f5f281` (RW_NEW).
- Edit: the two lines `            preferences.dataTypePreferences.recordRestoredSms(values)` / `            val uri = ctx.contentResolver.insert(Consts.SMS_PROVIDER, values)` -> the same two lines in the other order.
- Class set NEW5. Expected failing set (1): S8.

- run_exit=1 (test failures), cases 49, failed 1: S8; passed 48. Evidence `mutations/M-L16b*.txt`.
- expected: matches
- verdict: detected (1 test)
- restored: 2026-11-21T19:00Z hash-ok diff-hash-ok porcelain-ok (RW hash = RW_NEW)

### M-L17 APPLYING 2026-11-21T19:00Z
- File `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java`, hash before `6af6f4551e551b23bc056a08afef53e694a4900d` (BIF_NEW).
- Edit: `                if (entriesAbove > 0 && isRecorded(record, SmsBackupWindow.entryOf(forward))) continue;` -> `                if (false) continue;`
- Class set NEW5. Expected failing set (2): S8, B26.

- run_exit=1 (test failures), cases 49, failed 2: B26, S8; passed 47. Evidence `mutations/M-L17*.txt`.
- expected: matches
- verdict: detected (2 tests)
- restored: 2026-11-21T19:03Z hash-ok diff-hash-ok porcelain-ok (BIF hash = BIF_NEW)

### M-L18 (a) APPLYING 2026-11-21T19:04Z
- File `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java`, hash before `6af6f4551e551b23bc056a08afef53e694a4900d` (BIF_NEW).
- Edit: `        if (!preferences.hasSmsBackupRecordMarker()) {` -> `        if (false) {`
- Class set NEW5. Expected failing set (3): B18, B21, B24.

- run_exit=1 (test failures), cases 49, failed 3: B18, B21, B24; passed 46. Evidence `mutations/M-L18a*.txt`.
- expected: matches
- verdict: detected (3 tests)
- restored: 2026-11-21T19:07Z hash-ok diff-hash-ok porcelain-ok (BIF hash = BIF_NEW)

### M-L18 (b) APPLYING 2026-11-21T19:07Z
- File `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java`, hash before `38de99619791a23222c6db1b26f6e49a6a8ae2bb` (DTP_NEW).
- Edit: `        return sharedPreferences.contains(SmsBackupWindow.MARKER_KEY);` -> `        return false;`
- Class set NEW5. Expected failing set (25): R1, R2, B1, B2, B3, B4, B5, B7, B9, B10, B11, B12, B13, B14, B18, B21, B23, B24, B25, B26, S2, S9, S11, W4, W5.

- run_exit=1 (test failures), cases 49, failed 25: B1, B2, B3, B4, B5, B7, B9, B10, B11, B12, B13, B14, B18, B21, B23, B24, B25, B26, R1, R2, S2, S9, S11, W4, W5; passed 24. Evidence `mutations/M-L18b*.txt`.
- expected: matches
- verdict: detected (25 tests)
- restored: 2026-11-21T19:10Z hash-ok diff-hash-ok porcelain-ok (DTP hash = DTP_NEW)

### M-L19 (i) APPLYING 2026-11-21T19:11Z
- File `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java`, hash before `6af6f4551e551b23bc056a08afef53e694a4900d` (BIF_NEW).
- Edit: `            remaining = max > 0 ? max - Math.min(lateBefore, max) : max;` -> `            remaining = max;`
- Class set NEW5. Expected failing set (1): B3.

- run_exit=1 (test failures), cases 49, failed 1: B3; passed 48. Evidence `mutations/M-L19i*.txt`.
- expected: matches
- verdict: detected (1 test)
- restored: 2026-11-21T19:14Z hash-ok diff-hash-ok porcelain-ok (BIF hash = BIF_NEW)

### M-L19 (ii) APPLYING 2026-11-21T19:14Z
- File `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java`, hash before `6af6f4551e551b23bc056a08afef53e694a4900d` (BIF_NEW).
- Edit: `                if (!isRecorded(before, SmsBackupWindow.entryOf(window))) lateBefore++;` -> `                lateBefore++;`
- Class set NEW5. Expected failing set (3): B3, B16, S5.

- run_exit=1 (test failures), cases 49, failed 3: B3, B16, S5; passed 46. Evidence `mutations/M-L19ii*.txt`.
- expected: matches
- verdict: detected (3 tests)
- restored: 2026-11-21T19:17Z hash-ok diff-hash-ok porcelain-ok (BIF hash = BIF_NEW)

### M-L20 APPLYING 2026-11-21T19:17Z
- File `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt`, hash before `ba667c4365993121fa91520a813ba84cdc5ae8d5` (BW_NEW).
- Edit: `                    if (cursor.type == DataType.SMS) {` -> `                    if (false) {`
- Class set NEW5. Expected failing set (2): B17, B23.

- run_exit=1 (test failures), cases 49, failed 2: B17, B23; passed 47. Evidence `mutations/M-L20*.txt`.
- expected: matches
- verdict: detected (2 tests)
- restored: 2026-11-21T19:20Z hash-ok diff-hash-ok porcelain-ok (BW hash = BW_NEW)

### M-L21 APPLYING 2026-11-21T19:20Z
- File `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java`, hash before `6af6f4551e551b23bc056a08afef53e694a4900d` (BIF_NEW).
- Edit: `                if (watermark > 0) {` -> `                if (watermark != 0) {`
- Class set NEW5. Expected failing set (1): B16.

- run_exit=1 (test failures), cases 49, failed 1: B16; passed 48. Evidence `mutations/M-L21*.txt`.
- expected: matches
- verdict: detected (1 test)
- restored: 2026-11-21T19:23Z hash-ok diff-hash-ok porcelain-ok (BIF hash = BIF_NEW)

### M-L22 APPLYING 2026-11-21T19:23Z
- File `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt`, hash before `ba667c4365993121fa91520a813ba84cdc5ae8d5` (BW_NEW).
- Edit: `                if (type == DataType.SMS) {` -> `                if (type == DataType.SMS || type == DataType.MMS) {`
- Class set NEW5. Expected failing set (1): S3.

- run_exit=1 (test failures), cases 49, failed 1: S3; passed 48. Evidence `mutations/M-L22*.txt`.
- expected: matches
- verdict: detected (1 test)
- restored: 2026-11-21T19:26Z hash-ok diff-hash-ok porcelain-ok (BW hash = BW_NEW)

### M-L23 APPLYING 2026-11-21T19:26Z
- File `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java`, hash before `38de99619791a23222c6db1b26f6e49a6a8ae2bb` (DTP_NEW).
- Edit: `                .putLong(DataType.SMS.maxSyncedPreference, watermark)` -> `                .putLong(DataType.SMS.maxSyncedPreference, Math.max(watermark, storedSmsWatermark()))`
- Class set NEW5. Expected failing set (1): S4.

- run_exit=1 (test failures), cases 47 (not 49), failed 1 assertion failure: S4; passed 45. **Anomaly (environmental, not a detection):** `BackupQueryBuilderWindowTest` (Q1, Q2, Q3) did not run: the class failed in `classMethod` with `IllegalStateException: Couldn't create lock file <home>\.robolectric-download-lock` (Robolectric's artifact-resolver lock file in the user's Gradle/home area; `MavenDependencyResolver.java:111`), which is why the case count is 47 (49 - 3 + 1 class-level entry). The mutation edits only `setSmsWatermarkAndSeed`, a method none of Q1 to Q3 calls, so none of them could fail for this mutation's sake. Per D16 the entry is not re-run to obtain a different set. Evidence `mutations/M-L23*.txt` (message file shows the lock-file text).
- expected: matches for the assertion failures (S4 only; no listed test passed, no unlisted test failed on its assertions); Q1 to Q3 not exercised in this run (environment).
- verdict: detected (S4). The id is detected by a test; AC-24's two halves are unaffected (Q1 to Q3 are bitten by M-L2, M-L3, M-L4, M-L9).
- restored: 2026-11-21T19:29Z hash-ok diff-hash-ok porcelain-ok (DTP hash = DTP_NEW)

### M-L24 APPLYING 2026-11-21T19:29Z
- File `app/src/main/java/com/zegoggles/smssync/preferences/SmsBackupWindow.java`, hash before `c48dcc5b0d386c5d803e3a7a2f1bb30077032f6a` (SBW_NEW).
- Edit: `            final byte[] hash = sha256.digest(units);` -> `            final byte[] hash = sha256.digest(canonical.getBytes(java.nio.charset.StandardCharsets.UTF_8));`
- Class set NEW5. Expected failing set (1): W2.

- run_exit=1 (test failures), cases 49, failed 1: W2; passed 48. Evidence `mutations/M-L24*.txt`.
- expected: matches
- verdict: detected (1 test)
- restored: 2026-11-21T19:32Z hash-ok diff-hash-ok porcelain-ok (SBW hash = SBW_NEW)

### M-L25 APPLYING 2026-11-21T19:33Z
- File `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java`, hash before `38de99619791a23222c6db1b26f6e49a6a8ae2bb` (DTP_NEW).
- Edit: the line `            SmsBackupWindow.prune(record, stored);` (with its line break) deleted.
- Class set NEW5. Expected failing set (1): W6.

- run_exit=1 (test failures), cases 49, failed 1: W6; passed 48. Evidence `mutations/M-L25*.txt`.
- expected: matches
- verdict: detected (1 test)
- restored: 2026-11-21T19:36Z hash-ok diff-hash-ok porcelain-ok (DTP hash = DTP_NEW)

### M-L26 APPLYING 2026-11-21T19:36Z
- File `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java`, hash before `6af6f4551e551b23bc056a08afef53e694a4900d` (BIF_NEW).
- Edit: `        final Set<String> record = preferences.getSmsBackupRecord();` -> `        final Set<String> record = before;`
- Class set NEW5. Expected failing set (1): B26.

- run_exit=1 (test failures), cases 49, failed 1: B26; passed 48. Evidence `mutations/M-L26*.txt`.
- expected: matches
- verdict: detected (1 test)
- restored: 2026-11-21T19:38Z hash-ok diff-hash-ok porcelain-ok (BIF hash = BIF_NEW)

## Summary (all 26 ids, 37 runs; closed 2026-11-21T19:39Z)

Every run's observed failing set equals the expected set as sets (M-L8 (a) and M-L4 (a) against the story's corrected sets). One environmental anomaly (M-L23, below). Decision row D16 did not fire; D15 (a mutation not compiling) did not fire; D23 did not fire (B26 failed under M-L26).

| Id | File | Failing set observed | expected | Verdict |
|----|------|----------------------|----------|---------|
| M-L1 | BIF | 23: R1, R2, B1, B2, B3, B4, B5, B7, B9, B10, B11, B12, B13, B14, B18, B21, B23, B24, B25, B26, S2, S9, S11 | matches | detected |
| M-L2 (i) | BQB | 8: B4, B6, B18, B21, B22, S1, Q1, Q3 | matches | detected |
| M-L2 (ii) | BQB | 8: same | matches | detected |
| M-L3 (3 h) | SBW | 9: B1, B4, B5, B14, B22, B26, W1, Q1, Q3 | matches | detected |
| M-L3 (7 h) | SBW | 7: B4, B6, B21, B22, W1, Q1, Q3 | matches | detected |
| M-L4 (a) | BQB | 9: B4, B6, B21, B22, B25, B26, S1, Q1, Q2 (corrected set) | matches | detected |
| M-L4 (b) | BQB | 4: B4, B5, Q1, Q3 | matches | detected |
| M-L5 | BIF | 33 (the plan's list) | matches | detected |
| M-L6 | SBW | 7: B8, B18, B21, S1, S2, S6, W4 | matches | detected |
| M-L7 | SBW | 12: B18, B21, B26, S1, S2, S6, S7, S8, S9, S10, S11, W4 | matches | detected |
| M-L8 (a) | BIF | 6: B2, B4, B19, B21, B25, B26 (corrected set) | matches | detected |
| M-L8 (b) | DTP | 1: B20 | matches | detected |
| M-L9 (a) | BQB | 3: B4, Q1, Q3 | matches | detected |
| M-L9 (b) | BQB | 2: B4, Q2 | matches | detected |
| M-L10 | DTP | 7: R1, R2, B1, B14, B15, B21, W4 | matches | detected |
| M-L11 | BW | 3: B10, B12, B13 | matches | detected |
| M-L12 (a) | DTP | 2: B13, W4 | matches | detected |
| M-L12 (b) | DTP | 2: B13, W4 | matches | detected |
| M-L13 (a) | SBW (+SIZE) | 4: B22, W3, W6, Z1 | matches | detected |
| M-L13 (b) | SBW (+SIZE) | 3: B22, W3, W6 (Z1 passes) | matches | detected |
| M-L14 (a) | DTP | 2: S5, W5 | matches | detected |
| M-L14 (b) | DTP | 2: S5, W5 | matches | detected |
| M-L15 | BIF | 3: S1, S2, S6 | matches | detected |
| M-L16 (a) | RW | 3: S7, S8, S9 | matches | detected |
| M-L16 (b) | RW | 1: S8 | matches | detected |
| M-L17 | BIF | 2: S8, B26 | matches | detected |
| M-L18 (a) | BIF | 3: B18, B21, B24 | matches | detected |
| M-L18 (b) | DTP | 25 (the plan's list) | matches | detected |
| M-L19 (i) | BIF | 1: B3 | matches | detected |
| M-L19 (ii) | BIF | 3: B3, B16, S5 | matches | detected |
| M-L20 | BW | 2: B17, B23 | matches | detected |
| M-L21 | BIF | 1: B16 | matches | detected |
| M-L22 | BW | 1: S3 | matches | detected |
| M-L23 | DTP | 1 assertion failure: S4 (Q1 to Q3 did not run: Robolectric lock-file error, see its entry) | matches for S4 | detected |
| M-L24 | SBW | 1: W2 | matches | detected |
| M-L25 | DTP | 1: W6 | matches | detected |
| M-L26 | BIF | 1: B26 | matches | detected |

Record 18 check over the whole log (computed from the 37 `*-cases.txt` files): every mutation id has a non-empty failing set (37 of 37 runs), and every one of the 50 new tests fails under at least one mutation, apart from R1, R2 and R3, which are covered as well (R1 and R2 under M-L1, M-L5, M-L10, M-L18 (b); R3 under M-L5). No test is unbitten. AC-24 is met.

Substitutions for `diff` and `cmp`: none was needed in the mutations; restore proof is by blob hash, diff hash and porcelain.

<!-- ENTRIES-END -->
