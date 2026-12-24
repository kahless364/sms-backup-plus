# U-082: Mutation Log

**Protocol.** One injection per call of `evidence/tools/u082_inject.sh <id>`: clean check, write-ahead entry with the expected set, one edit, one Gradle run, restore by copy at once, proof (sha256 of both files and the exact porcelain lines), the restored line, search for a repository's refusal, comparison, verdict.

**The fixed files.**

| File | Blob | Line endings |
|------|------|--------------|
| `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java` | `10f5afbab75dddf79ad682bba122b7d337624ba4` | `i/lf w/crlf` |
| `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java` | `59575cd3494a4d7ad258f5808a8bdb47a1132068` | `i/lf w/crlf` |

**Recovery note.** An entry with `APPLYING` and without `- restored:` means nothing else runs until `WORK=… bash sdlc/artifacts/build/sprints/sprint-025/U-082/evidence/tools/u082_inject.sh restore` prints `restored`. If the copies are lost: `git cat-file --filters --path=<file> <blob> > <file>` (for a file shown as `w/lf`: `git cat-file blob <blob> > <file>`), then `sha256sum -c`. Never `git checkout` or `git restore`: they would remove the fix.

START=91faada18948939ee7ffa325c22b8d2592512861
9b8192a57755c7aa4e9ab41aeb86af5f030aa8a536988dae025543d6fcbea12c *app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java
dbce8f9a75f77e239a84ad9bb486b6696d4f4e427649dbe6f1b421a2007e1995 *app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java

### M-F1 APPLYING 2026-12-24T01:33:22Z
- expected failing set (2): failedSeed_upgrade_exception, failedSeed_upgrade_noCursor
- restored: 2026-12-24T01:33:58Z sha-exit=0, porcelain as before
- edit: ok  9097a17b61102bfde630e6b7a6629775a8aca070 app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-F1 cases=18 failed=2 expected=2 matches
- verdict: detected

### M-F2 APPLYING 2026-12-24T01:34:07Z
- expected failing set (2): failedSeed_skip_exception, failedSeed_skip_noCursor
- restored: 2026-12-24T01:34:44Z sha-exit=0, porcelain as before
- edit: ok  5ccdd664074ef3c5b62bce886b98d5e4db829a9c app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-F2 cases=18 failed=2 expected=2 matches
- verdict: detected

### M-F3 APPLYING 2026-12-24T01:34:49Z
- expected failing set (2): failedNewest_skip_exception, failedNewest_skip_noCursor
- restored: 2026-12-24T01:35:26Z sha-exit=0, porcelain as before
- edit: ok  f855e34fc259b7799ac1e7d5a543b11b3813ea58 app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-F3 cases=18 failed=2 expected=2 matches
- verdict: detected

### M-F4 APPLYING 2026-12-24T01:35:32Z
- expected failing set (1): emptyPhone_skip
- restored: 2026-12-24T01:36:09Z sha-exit=0, porcelain as before
- edit: ok  9aa3c27be048d680cb7e5443ca193b1ab04263ff app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-F4 cases=18 failed=1 expected=1 matches
- verdict: detected

### M-F5 APPLYING 2026-12-24T01:36:14Z
- expected failing set (2): failedWindow_nothingPassedOver_exception, failedWindow_nothingPassedOver_noCursor
- restored: 2026-12-24T01:36:51Z sha-exit=0, porcelain as before
- edit: ok  f72ef5fb80f45738107f961608a7ea3c737f73b8 app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-F5 cases=18 failed=2 expected=2 matches
- verdict: detected

### M-F6 APPLYING 2026-12-24T01:36:57Z
- expected failing set (2): markerLookedForAgain_anotherBackupsWriteWaitsForTheSeeding, overlappingUpgradeSeeding_lateSmsUploaded
- restored: 2026-12-24T01:37:38Z sha-exit=0, porcelain as before
- edit: ok  c1d61e835850d059a1d1a8163b8a164ea01f197c app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java; Gradle exit=1
- RESULT run=M-F6 cases=18 failed=2 expected=2 matches
- verdict: detected

### M-F7 APPLYING 2026-12-24T01:37:44Z
- expected failing set (2): binaryNewestDate_skip, realBinaryNewestDate_skip
- restored: 2026-12-24T01:38:26Z sha-exit=0, porcelain as before
- edit: ok  a55034ed241f8261b3b6bae377f204a91c41b6dc app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-F7 cases=18 failed=2 expected=2 matches
- verdict: detected

### M-F8 APPLYING 2026-12-24T01:38:32Z
- expected failing set (2): lateException_forward, lateException_window
- restored: 2026-12-24T01:39:14Z sha-exit=0, porcelain as before
- edit: ok  e2e026ac1874c8ebbbdf73b9f73a3323cfae75f2 app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-F8 cases=18 failed=2 expected=2 matches
- verdict: detected

### M-F9 APPLYING 2026-12-24T01:39:20Z
- expected failing set (2): lateException_forward, lateException_window
- restored: 2026-12-24T01:40:06Z sha-exit=0, porcelain as before
- edit: ok  219c6f81492e22ef1aaa2e73bb130a3ff7268440 app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-F9 cases=18 failed=2 expected=2 matches
- verdict: detected

### M-F10 APPLYING 2026-12-24T01:40:12Z
- expected failing set (2): forwardRowsNotRead_nothingLate, forwardRowsNotRead_oneLateSms
- restored: 2026-12-24T01:40:51Z sha-exit=0, porcelain as before
- edit: ok  2f8908a31b7731fb55865ce91defedff949762ae app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-F10 cases=18 failed=2 expected=2 matches
- verdict: detected

### M-F11 APPLYING 2026-12-24T01:40:57Z
- expected failing set (6): binaryNewestDate_skip, failedNewest_skip_exception, failedNewest_skip_noCursor, failedSeed_skip_exception, failedSeed_skip_noCursor, realBinaryNewestDate_skip
- restored: 2026-12-24T01:41:39Z sha-exit=0, porcelain as before
- edit: ok  c55a55485b95a204708439228fabe1236315fcc5 app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-F11 cases=18 failed=6 expected=6 matches
- verdict: detected

### M-F12 APPLYING 2026-12-24T01:41:45Z
- expected failing set (1): failedSeed_upgrade_restoredSmsAboveTheWatermark_notUploaded
- restored: 2026-12-24T01:42:28Z sha-exit=0, porcelain as before
- edit: ok  a8e7f4f93beca3e3963868b6128c8ca8ce8345b7 app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-F12 cases=18 failed=1 expected=1 matches
- verdict: detected

### M-F13 APPLYING 2026-12-24T01:42:35Z
- expected failing set (1): markerLookedForAgain_anotherBackupsWriteWaitsForTheSeeding
- restored: 2026-12-24T01:43:22Z sha-exit=0, porcelain as before
- edit: ok  4f237aeff1dc1e536cafaa9be2bf4c76c5aa5538 app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java; Gradle exit=1
- RESULT run=M-F13 cases=18 failed=1 expected=1 matches
- verdict: detected

### M-L1 APPLYING 2026-12-24T01:43:38Z
- expected failing set (23): LateVisibleSmsBackupTest#ac10_deathAfterTheServerConfirmed_onlyThatMessageTwice_oneCommitPerRowCarriesBoth, LateVisibleSmsBackupTest#ac11_backupOfOnlyAnOlderLateRow_neverLowersTheWatermark, LateVisibleSmsBackupTest#ac16_upgrade_firstBackupUploadsExactlyTheForwardRows_laterLateRowUploaded, LateVisibleSmsBackupTest#ac19_onlyRowsWithinWAreReturned_oneExtraQuery_noExtraServerCall, LateVisibleSmsBackupTest#ac21_rowsTheConverterRejects_recordedAsExamined_lateSmsNotStarved_noLogin, LateVisibleSmsBackupTest#ac22_logLinesCarryCountsOnly_noAddressOrBodyAnywhere, LateVisibleSmsBackupTest#ac2a_limitN_nPlusOneLate_firstRunUploadsN_nextRunUploadsTheLast, LateVisibleSmsBackupTest#ac2b_lateRowsCountAgainstTheLimit_mmsBudgetReducedByExactlyThatNumber, LateVisibleSmsBackupTest#ac2c_alreadyBackedUpWindowRows_areNotCountedAgainstTheLimit, LateVisibleSmsBackupTest#ac3_lateDraftAndOutOfGroupNotUploaded_inGroupUploaded_windowCarriesTheSameClauses, LateVisibleSmsBackupTest#ac5_lateRowAtWMinus1msBelowTheWatermark_isUploaded, LateVisibleSmsBackupTest#ac7_runsWithALateRow_noRowIdentityOrTripleTwice, LateVisibleSmsBackupTest#ac9_appendFails_nothingSaved_rowsUploadedByTheNextBackup, LateVisibleSmsBackupTest#ac9_cancelledDuringTheAppend_nothingSaved_rowsUploadedByTheNextBackup, LateVisibleSmsBackupTest#ac9_loginFails_nothingSaved_rowsUploadedByTheNextBackup, LateVisibleSmsBackupTest#ac9_openFolderFails_nothingSaved_rowsUploadedByTheNextBackup, LateVisibleSmsBackupTest#ic2_xoauthRetryPath_alsoRunsTheLookBack, LateVisibleSmsBackupTest#race_restoreRecordsAndInsertsWhileTheQueriesRun_restoredRowsNotUploaded, LateVisibleSmsRegressionTest#ac1_lateVisibleSms_afterBackupsInBetween_isUploadedOnce, LateVisibleSmsRegressionTest#ac1_lateVisibleSms_isUploadedOnceByTheNextBackup, LateVisibleSmsSkipResetRestoreTest#ac12b_skip_smsHiddenAtSkipAndReleasedWithinW_isUploadedOnce, LateVisibleSmsSkipResetRestoreTest#ac14c_lateRowBeforeARestoreThatRaisesTheWatermark_isUploaded, LateVisibleSmsSkipResetRestoreTest#ac17_androidBackupToAnotherPhone_smsTheOldPhoneNeverUploaded_isUploaded
- restored: 2026-12-24T01:44:32Z sha-exit=0, porcelain as before
- edit: ok  1485e50fc642e5e07ca9c9359e42c16f56e21e5b app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-L1 cases=49 failed=23 expected=23 matches
- verdict: detected

### M-L5 APPLYING 2026-12-24T01:44:39Z
- expected failing set (33): LateVisibleSmsBackupTest#ac10_deathAfterTheServerConfirmed_onlyThatMessageTwice_oneCommitPerRowCarriesBoth, LateVisibleSmsBackupTest#ac11_backupOfOnlyAnOlderLateRow_neverLowersTheWatermark, LateVisibleSmsBackupTest#ac15_firstRun_sendsOnlyTodaysQuery_andUploadsEverySmsOnce, LateVisibleSmsBackupTest#ac16_upgrade_firstBackupUploadsExactlyTheForwardRows_laterLateRowUploaded, LateVisibleSmsBackupTest#ac19_onlyRowsWithinWAreReturned_oneExtraQuery_noExtraServerCall, LateVisibleSmsBackupTest#ac20_pruning_entryWMinus1msBelowKeptAndSuppresses_entryExactlyWBelowRemoved, LateVisibleSmsBackupTest#ac21_rowsTheConverterRejects_recordedAsExamined_lateSmsNotStarved_noLogin, LateVisibleSmsBackupTest#ac22_logLinesCarryCountsOnly_noAddressOrBodyAnywhere, LateVisibleSmsBackupTest#ac2a_limitN_nPlusOneLate_firstRunUploadsN_nextRunUploadsTheLast, LateVisibleSmsBackupTest#ac2b_lateRowsCountAgainstTheLimit_mmsBudgetReducedByExactlyThatNumber, LateVisibleSmsBackupTest#ac2c_alreadyBackedUpWindowRows_areNotCountedAgainstTheLimit, LateVisibleSmsBackupTest#ac3_lateDraftAndOutOfGroupNotUploaded_inGroupUploaded_windowCarriesTheSameClauses, LateVisibleSmsBackupTest#ac5_lateRowAtWMinus1msBelowTheWatermark_isUploaded, LateVisibleSmsBackupTest#ac7_runsWithALateRow_noRowIdentityOrTripleTwice, LateVisibleSmsBackupTest#ac8_rowWhoseTypeChangesFromOutboxToSent_isNotAppendedAgain, LateVisibleSmsBackupTest#ac9_appendFails_nothingSaved_rowsUploadedByTheNextBackup, LateVisibleSmsBackupTest#ac9_cancelledDuringTheAppend_nothingSaved_rowsUploadedByTheNextBackup, LateVisibleSmsBackupTest#ac9_loginFails_nothingSaved_rowsUploadedByTheNextBackup, LateVisibleSmsBackupTest#ac9_openFolderFails_nothingSaved_rowsUploadedByTheNextBackup, LateVisibleSmsBackupTest#ic2_xoauthRetryPath_alsoRunsTheLookBack, LateVisibleSmsBackupTest#race_restoreRecordsAndInsertsWhileTheQueriesRun_restoredRowsNotUploaded, LateVisibleSmsRegressionTest#ac1_lateVisibleSms_afterBackupsInBetween_isUploadedOnce, LateVisibleSmsRegressionTest#ac1_lateVisibleSms_isUploadedOnceByTheNextBackup, LateVisibleSmsRegressionTest#ac6_inOrderSequence_isTheStartCommitSequence, LateVisibleSmsSkipResetRestoreTest#ac12a_skip_everySmsVisibleAtSkip_isNeverUploaded, LateVisibleSmsSkipResetRestoreTest#ac12b_skip_smsHiddenAtSkipAndReleasedWithinW_isUploadedOnce, LateVisibleSmsSkipResetRestoreTest#ac13_reset_backupThenUploadsEveryVisibleSmsOnce_withTheLimit, LateVisibleSmsSkipResetRestoreTest#ac13_reset_thenSkip_nothingVisibleIsUploaded, LateVisibleSmsSkipResetRestoreTest#ac14a_restoreFromTheServer_laterBackupUploadsNoneOfTheRestoredSms, LateVisibleSmsSkipResetRestoreTest#ac14b_deathAfterTheInsertBeforeTheWatermarkIsRaised_rowNotUploaded, LateVisibleSmsSkipResetRestoreTest#ac14c_lateRowBeforeARestoreThatRaisesTheWatermark_isUploaded, LateVisibleSmsSkipResetRestoreTest#ac17_androidBackupToAnotherPhone_firstBackupThereUploadsNothingAlreadyBackedUp, LateVisibleSmsSkipResetRestoreTest#ac17_androidBackupToAnotherPhone_smsTheOldPhoneNeverUploaded_isUploaded
- restored: 2026-12-24T01:45:31Z sha-exit=0, porcelain as before
- edit: ok  6fbfdfdd68f09e4d48598ef1f2be02e08661de5f app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-L5 cases=49 failed=33 expected=33 matches
- verdict: detected

### M-L15 APPLYING 2026-12-24T01:45:37Z
- expected failing set (3): LateVisibleSmsSkipResetRestoreTest#ac12a_skip_everySmsVisibleAtSkip_isNeverUploaded, LateVisibleSmsSkipResetRestoreTest#ac12b_skip_smsHiddenAtSkipAndReleasedWithinW_isUploadedOnce, LateVisibleSmsSkipResetRestoreTest#ac13_reset_thenSkip_nothingVisibleIsUploaded
- restored: 2026-12-24T01:46:28Z sha-exit=0, porcelain as before
- edit: ok  2a759d136c62a1805b382cefbe7d5df239ef6438 app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-L15 cases=49 failed=3 expected=3 matches
- verdict: detected

### M-L17 APPLYING 2026-12-24T01:46:35Z
- expected failing set (2): LateVisibleSmsBackupTest#race_restoreRecordsAndInsertsWhileTheQueriesRun_restoredRowsNotUploaded, LateVisibleSmsSkipResetRestoreTest#ac14b_deathAfterTheInsertBeforeTheWatermarkIsRaised_rowNotUploaded
- restored: 2026-12-24T01:47:29Z sha-exit=0, porcelain as before
- edit: ok  1c26c7934c9b5c023a1c4d7896e276c5daac1d08 app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-L17 cases=49 failed=2 expected=2 matches
- verdict: detected

### M-L18a APPLYING 2026-12-24T01:47:36Z
- expected failing set (3): LateVisibleSmsBackupTest#ac16_upgrade_firstBackupUploadsExactlyTheForwardRows_laterLateRowUploaded, LateVisibleSmsBackupTest#ac19_onlyRowsWithinWAreReturned_oneExtraQuery_noExtraServerCall, LateVisibleSmsBackupTest#ac22_logLinesCarryCountsOnly_noAddressOrBodyAnywhere
- restored: 2026-12-24T01:48:28Z sha-exit=0, porcelain as before
- edit: ok  1dfa4d0ffa52d8adce6b563fa48449b36cea5cfe app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-L18a cases=49 failed=3 expected=3 matches
- verdict: detected

### M-L18b APPLYING 2026-12-24T01:48:34Z
- expected failing set (25): LateVisibleSmsBackupTest#ac10_deathAfterTheServerConfirmed_onlyThatMessageTwice_oneCommitPerRowCarriesBoth, LateVisibleSmsBackupTest#ac11_backupOfOnlyAnOlderLateRow_neverLowersTheWatermark, LateVisibleSmsBackupTest#ac16_upgrade_firstBackupUploadsExactlyTheForwardRows_laterLateRowUploaded, LateVisibleSmsBackupTest#ac19_onlyRowsWithinWAreReturned_oneExtraQuery_noExtraServerCall, LateVisibleSmsBackupTest#ac21_rowsTheConverterRejects_recordedAsExamined_lateSmsNotStarved_noLogin, LateVisibleSmsBackupTest#ac22_logLinesCarryCountsOnly_noAddressOrBodyAnywhere, LateVisibleSmsBackupTest#ac2a_limitN_nPlusOneLate_firstRunUploadsN_nextRunUploadsTheLast, LateVisibleSmsBackupTest#ac2b_lateRowsCountAgainstTheLimit_mmsBudgetReducedByExactlyThatNumber, LateVisibleSmsBackupTest#ac2c_alreadyBackedUpWindowRows_areNotCountedAgainstTheLimit, LateVisibleSmsBackupTest#ac3_lateDraftAndOutOfGroupNotUploaded_inGroupUploaded_windowCarriesTheSameClauses, LateVisibleSmsBackupTest#ac5_lateRowAtWMinus1msBelowTheWatermark_isUploaded, LateVisibleSmsBackupTest#ac7_runsWithALateRow_noRowIdentityOrTripleTwice, LateVisibleSmsBackupTest#ac9_appendFails_nothingSaved_rowsUploadedByTheNextBackup, LateVisibleSmsBackupTest#ac9_cancelledDuringTheAppend_nothingSaved_rowsUploadedByTheNextBackup, LateVisibleSmsBackupTest#ac9_loginFails_nothingSaved_rowsUploadedByTheNextBackup, LateVisibleSmsBackupTest#ac9_openFolderFails_nothingSaved_rowsUploadedByTheNextBackup, LateVisibleSmsBackupTest#ic2_xoauthRetryPath_alsoRunsTheLookBack, LateVisibleSmsBackupTest#race_restoreRecordsAndInsertsWhileTheQueriesRun_restoredRowsNotUploaded, LateVisibleSmsRegressionTest#ac1_lateVisibleSms_afterBackupsInBetween_isUploadedOnce, LateVisibleSmsRegressionTest#ac1_lateVisibleSms_isUploadedOnceByTheNextBackup, LateVisibleSmsSkipResetRestoreTest#ac12b_skip_smsHiddenAtSkipAndReleasedWithinW_isUploadedOnce, LateVisibleSmsSkipResetRestoreTest#ac14c_lateRowBeforeARestoreThatRaisesTheWatermark_isUploaded, LateVisibleSmsSkipResetRestoreTest#ac17_androidBackupToAnotherPhone_smsTheOldPhoneNeverUploaded_isUploaded, SmsBackupWindowTest#afterAppend_sms_maxOfStoredAndConfirmed_oneCommit_markerOnlyWhenSafe, SmsBackupWindowTest#clearLastSyncData_removesTheRecordAndTheMarker
- restored: 2026-12-24T01:49:28Z sha-exit=0, porcelain as before
- edit: ok  e8a1d117ab85294bcc61405d8e0987e2a6aeded4 app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java; Gradle exit=1
- RESULT run=M-L18b cases=49 failed=25 expected=25 matches
- verdict: detected

### M-L19i APPLYING 2026-12-24T01:49:35Z
- expected failing set (1): LateVisibleSmsBackupTest#ac2c_alreadyBackedUpWindowRows_areNotCountedAgainstTheLimit
- restored: 2026-12-24T01:50:37Z sha-exit=0, porcelain as before
- edit: ok  6bcd87fe98fc0bbde0e9c81cc68cbc2ea1512a61 app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-L19i cases=49 failed=1 expected=1 matches
- verdict: detected

### M-L19ii APPLYING 2026-12-24T01:50:47Z
- expected failing set (3): LateVisibleSmsBackupTest#ac15_firstRun_sendsOnlyTodaysQuery_andUploadsEverySmsOnce, LateVisibleSmsBackupTest#ac2c_alreadyBackedUpWindowRows_areNotCountedAgainstTheLimit, LateVisibleSmsSkipResetRestoreTest#ac13_reset_backupThenUploadsEveryVisibleSmsOnce_withTheLimit
- restored: 2026-12-24T01:51:51Z sha-exit=0, porcelain as before
- edit: ok  53e4c15d43a637d02e70cdf8624c7bef4e61ac87 app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-L19ii cases=49 failed=3 expected=3 matches
- verdict: detected

### M-L26 APPLYING 2026-12-24T01:52:01Z
- expected failing set (1): LateVisibleSmsBackupTest#race_restoreRecordsAndInsertsWhileTheQueriesRun_restoredRowsNotUploaded
- restored: 2026-12-24T01:53:01Z sha-exit=0, porcelain as before
- edit: ok  6613778d3ecbc943f22a18d38b1d4dc419b4ee19 app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-L26 cases=49 failed=1 expected=1 matches
- verdict: detected
