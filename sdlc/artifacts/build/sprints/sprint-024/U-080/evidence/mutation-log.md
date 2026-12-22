# U-080 mutation log

Protocol: U-080 plan I3. Repository-relative paths. Production files are unchanged by this story, so the clean state is `git status --porcelain -- app/src/main` empty and the blobs of `START`. If a session is lost while an entry says APPLYING without a `restored` line, restore that file first: from the pristine copy, or with `git cat-file --filters --path=<path> <blob> > <path>`; then check `git hash-object`. Never `git checkout` or `git restore`.

START = aaefb4e8db9015ff8b71a06cf888ea32e306c3c7

Pristine copies (in the work folder), taken 2026-12-22T23:53:22Z after an empty `git status --porcelain -- app/src/main`:

| File | START blob | sha256 |
|------|------------|--------|
| app/src/main/java/com/zegoggles/smssync/preferences/SmsBackupWindow.java | c48dcc5b0d386c5d803e3a7a2f1bb30077032f6a | f1e949724d112bb21bfc215c4567cf57201ef42febb6399a41bda3a90cfd2977 |
| app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java | 38de99619791a23222c6db1b26f6e49a6a8ae2bb | 4756c139470b98e45122158a8ab97553fc0b701d5dcb89ed8678d5e30cd9c15a |

Classes of both runs (33 cases): com.zegoggles.smssync.service.SmsBackupRecordSizeTest (1), com.zegoggles.smssync.service.LateVisibleSmsBackupTest (26), com.zegoggles.smssync.preferences.SmsBackupWindowTest (6).

Z1 = the record-size test of this story; B22, W3, W6 as named in the plan's I3.

### M-L13a APPLYING 2026-12-22T23:53:22Z

- File: app/src/main/java/com/zegoggles/smssync/preferences/SmsBackupWindow.java (blob c48dcc5b0d386c5d803e3a7a2f1bb30077032f6a)
- Edit: in `prune`, `if (watermark <= 0) return;` becomes `if (true) return;`
- Classes: the three above
- Expected failing set (4): Z1, B22, W3, W6

Result: 33 cases, 29 pass, 4 fail, 0 error, 0 skip (M-L13a-cases.txt). Failing set:
- Z1: com.zegoggles.smssync.service.SmsBackupRecordSizeTest#ac20_twoHundredBackupsOfFifty_recordAfterThe200thNoLargerThanAfterThe2nd (at backup 2: expected 50, was 100)
- B22: com.zegoggles.smssync.service.LateVisibleSmsBackupTest#ac20_pruning_entryWMinus1msBelowKeptAndSuppresses_entryExactlyWBelowRemoved
- W3: com.zegoggles.smssync.preferences.SmsBackupWindowTest#record_roundTrips_prunesAtOrBelowWatermarkMinusW_countsEntriesAbove
- W6: com.zegoggles.smssync.preferences.SmsBackupWindowTest#recordRestoredSms_recordsOnlyRowsTheWindowCanReach

expected: matches

restored: 2026-12-22T23:54:29Z hash-ok porcelain-ok

### M-U80 APPLYING 2026-12-22T23:54:29Z

- File: app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java (blob 38de99619791a23222c6db1b26f6e49a6a8ae2bb)
- Edit: in `setMaxSyncedDateAfterAppend`, the line `SmsBackupWindow.prune(record, watermark);` is deleted (the identical line in `setSmsWatermarkAndSeed` stays)
- Classes: the three above
- Expected failing set (2): Z1, B22

Result: 33 cases, 31 pass, 2 fail, 0 error, 0 skip (M-U80-cases.txt). Failing set:
- Z1: com.zegoggles.smssync.service.SmsBackupRecordSizeTest#ac20_twoHundredBackupsOfFifty_recordAfterThe200thNoLargerThanAfterThe2nd (at backup 2: expected 50, was 100)
- B22: com.zegoggles.smssync.service.LateVisibleSmsBackupTest#ac20_pruning_entryWMinus1msBelowKeptAndSuppresses_entryExactlyWBelowRemoved

expected: matches

restored: 2026-12-22T23:55:43Z hash-ok porcelain-ok
