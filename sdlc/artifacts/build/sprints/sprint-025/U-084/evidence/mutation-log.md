# Mutation Log: U-084 (AC-7)

Protocol: one call of `u084_inject.sh` per id does a clean check, writes the entry with the expected failing set before the edit, makes one edit and one Gradle run, restores the seven files by copy at once, proves it (sha256 of all seven files and the exact porcelain lines), writes the restored line, searches the run for a repository's refusal, compares the failing set and the reason of each failure, and writes the verdict.

The seven fixed files, with blob and line endings (index, working tree):

    0458602b33f1ff87195db24a2852bd9a969fb110 i/lf w/crlf app/src/main/java/com/zegoggles/smssync/mail/MessageConverter.java
    1c13c3513bc76f15a6b4cbc653004565a5eb219b i/lf w/crlf app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java
    4c62b6bca1bfde464480518b0ce38ad82790df3c i/lf w/crlf app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java
    a48a5138f3e26e44398e86c53e6480af7fbf8372 i/lf w/crlf app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java
    682c78fa651ff79f48e03acdfc6366d11a08dc58 i/lf w/crlf app/src/main/java/com/zegoggles/smssync/service/BackupQueryBuilder.java
    30479589add1695a439adfcf3de5407beefe9b6f i/lf w/crlf app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt
    f5b9c5e5c2a7f12dc30c51dba15560a86c653d09 i/lf w/crlf app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt

**Recovery note.** An entry with `APPLYING` and without `- restored:` means nothing else runs until `WORK=… bash sdlc/artifacts/build/sprints/sprint-025/U-084/evidence/tools/u084_inject.sh restore` prints `restored`. If the copies are lost: `git cat-file --filters --path=<file> <blob> > <file>` (for a file shown as `w/lf`: `git cat-file blob <blob> > <file>`), then `sha256sum -c`. Never `git checkout` or `git restore`: they would remove the fix.

START=7f1dbd1d59e8227e9bdc50cf7f9bc047099ff35a
bf82a05fb1143ea5b05141b61ea8e99eb2f31a755703f3cc5784e64ac2c08749 *app/src/main/java/com/zegoggles/smssync/mail/MessageConverter.java
bde8e752a4f106f952fdd88804c9832a14489a3be94b838d9069802b0ad0ce50 *app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java
0cba22a9b871d08de5dd900350009f48dce4888d0cbf5fb1e8ede8d3171ad450 *app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java
ed269a72e384b4908a7d8f96e6bfafe7200a38e8d09de74681b07b287b94bde2 *app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java
d7c8fe0ff21c2da60b6fa691f3c03986a0a909aede3e75b8ba5141705a22eb94 *app/src/main/java/com/zegoggles/smssync/service/BackupQueryBuilder.java
844192f0262b1712257185e591975139f69a557d1eb454dc53f201880fc94c69 *app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt
14313a10e67938ba07440d53a0c16fccadd801d1a468957257ad405bddf95ad2 *app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt

### M-G1 APPLYING 2026-12-24T03:20:31Z
- expected failing set (1): SmsRecordOverlapTest#restoreRaise_overlappingBackup
- restored: 2026-12-24T03:21:26Z sha-exit=0, porcelain as before
- edit: ok  bc504c0fe91ccb5052111eeda9fae8ede597640a app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java; Gradle exit=1
- RESULT run=M-G1 cases=22 failed=1 expected=1 matches
- verdict: detected

### M-G2 APPLYING 2026-12-24T03:21:35Z
- expected failing set (5): SmsRecordOverlapTest#raiseDuringTheSeedQuery_olderSmsIsNotPassedOver, SmsRecordOverlapTest#raiseDuringWindowQuery_smsAboveItFirst_thenTheOldest, SmsRecordOverlapTest#recordedRowAboveARaise_olderSmsIsNotPassedOver, SmsRecordOverlapTest#resetBetweenTheQueries, SmsRecordOverlapTest#resetBetweenWatermarkAndRecord
- restored: 2026-12-24T03:22:22Z sha-exit=0, porcelain as before
- edit: ok  374227704b0b536d3386906bcaf72bc45f60535a app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-G2 cases=22 failed=5 expected=5 matches
- verdict: detected

### M-G3 APPLYING 2026-12-24T03:22:30Z
- expected failing set (11): SmsRecordOverlapTest#everyWayIntoTheRecord_isHeard, SmsRecordOverlapTest#otherBackupsUploadAndPrune_newSmsUploaded, SmsRecordOverlapTest#resetBetweenTheQueries, SmsRecordOverlapTest#resetBetweenWatermarkAndRecord, SmsRecordOverlapTest#resetDuringTheForwardQuery, SmsRecordOverlapTest#restorePrunes_betweenWatermarkAndRecord_lateSmsUploaded, SmsRecordOverlapTest#restorePrunes_duringForwardQuery_lateSmsUploaded, SmsRecordOverlapTest#restorePrunes_duringWindowQuery_lateSmsUploaded, SmsRecordOverlapTest#restoredRowPrunedAtOnce_newSmsUploaded, SmsRecordOverlapTest#twoBackupsChooseAtOnce_bothHear, SmsRecordOverlapTest#upgradeSeeding_restorePrunesDuringTheSeedQuery_nothingUploaded
- restored: 2026-12-24T03:23:17Z sha-exit=0, porcelain as before
- edit: ok  3643b97a79dd8b8b9e03c30035ce0da6e442d5ab app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-G3 cases=22 failed=11 expected=11 matches
- verdict: detected

### M-G4 APPLYING 2026-12-24T03:23:25Z
- expected failing set (8): LateVisibleSmsBackupTest#race_restoreRecordsAndInsertsWhileTheQueriesRun_restoredRowsNotUploaded, SmsRecordOverlapTest#everyWayIntoTheRecord_isHeard, SmsRecordOverlapTest#recordedRowAboveARaise_olderSmsIsNotPassedOver, SmsRecordOverlapTest#restorePrunes_betweenWatermarkAndRecord_lateSmsUploaded, SmsRecordOverlapTest#restorePrunes_duringForwardQuery_lateSmsUploaded, SmsRecordOverlapTest#restorePrunes_duringWindowQuery_lateSmsUploaded, SmsRecordOverlapTest#restoredRowsAboveTheWatermark_duringWindowQuery_newSmsUploaded, SmsRecordOverlapTest#twoBackupsChooseAtOnce_bothHear
- restored: 2026-12-24T03:24:19Z sha-exit=0, porcelain as before
- edit: ok  876611a88cf9951ad113cb373ba034350dd26c1b app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-G4 cases=71 failed=8 expected=8 matches
- verdict: detected

### M-G5 APPLYING 2026-12-24T03:24:26Z
- expected failing set (1): SmsRecordOverlapTest#logLine_lateSms
- restored: 2026-12-24T03:25:13Z sha-exit=0, porcelain as before
- edit: ok  bf8854c2cfc93f692e24cb0d14c8a62efe29d80c app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt; Gradle exit=1
- RESULT run=M-G5 cases=22 failed=1 expected=1 matches
- verdict: detected

### M-G6 APPLYING 2026-12-24T03:25:22Z
- expected failing set (1): SmsRecordOverlapTest#logLine_lateSms
- restored: 2026-12-24T03:26:11Z sha-exit=0, porcelain as before
- edit: ok  52008fb6b332574af8818752d934067e05c392b0 app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt; Gradle exit=1
- RESULT run=M-G6 cases=22 failed=1 expected=1 matches
- verdict: detected

### M-G7 APPLYING 2026-12-24T03:26:20Z
- expected failing set (5): SmsRecordOverlapTest#limitOne_twoRowsShareARecordedKey_laterSmsUploaded, SmsRecordOverlapTest#otherBackupsUploadAndPrune_newSmsUploaded, SmsRecordOverlapTest#raiseDuringWindowQuery_smsAboveItFirst_thenTheOldest, SmsRecordOverlapTest#restoredRowPrunedAtOnce_newSmsUploaded, SmsRecordOverlapTest#restoredRowsAboveTheWatermark_duringWindowQuery_newSmsUploaded
- restored: 2026-12-24T03:27:11Z sha-exit=0, porcelain as before
- edit: ok  0523b050bbf140c24526b37f00af7d290d4571c5 app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-G7 cases=22 failed=5 expected=5 matches
- verdict: detected

### M-G8 APPLYING 2026-12-24T03:27:18Z
- expected failing set (1): SmsRecordOverlapTest#limitOne_twoRowsShareARecordedKey_laterSmsUploaded
- restored: 2026-12-24T03:28:04Z sha-exit=0, porcelain as before
- edit: ok  7da737c4ce58424cfcf5d56513fdbe9e568d710c app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-G8 cases=22 failed=1 expected=1 matches
- verdict: detected

### M-G9 APPLYING 2026-12-24T03:28:11Z
- expected failing set (2): SmsRecordOverlapTest#resetBetweenWatermarkAndRecord, SmsRecordOverlapTest#restorePrunes_betweenWatermarkAndRecord_lateSmsUploaded
- restored: 2026-12-24T03:29:00Z sha-exit=0, porcelain as before
- edit: ok  8f6c2d712701fa62f8a78f391e274df75d99a038 app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java; Gradle exit=1
- RESULT run=M-G9 cases=22 failed=2 expected=2 matches
- verdict: detected

### M-G10 APPLYING 2026-12-24T03:29:08Z
- expected failing set (2): SmsRecordOverlapTest#everyWayIntoTheRecord_isHeard, SmsRecordOverlapTest#upgradeSeeding_restorePrunesDuringTheSeedQuery_nothingUploaded
- restored: 2026-12-24T03:29:54Z sha-exit=0, porcelain as before
- edit: ok  99663c76530f4e7842513fcee94a91ed3767a0b7 app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java; Gradle exit=1
- RESULT run=M-G10 cases=22 failed=2 expected=2 matches
- verdict: detected

### M-G11 APPLYING 2026-12-24T03:30:03Z
- expected failing set (4): SmsRecordOverlapTest#otherBackupsUploadAndPrune_newSmsUploaded, SmsRecordOverlapTest#raiseDuringWindowQuery_smsAboveItFirst_thenTheOldest, SmsRecordOverlapTest#restoredRowPrunedAtOnce_newSmsUploaded, SmsRecordOverlapTest#restoredRowsAboveTheWatermark_duringWindowQuery_newSmsUploaded
- restored: 2026-12-24T03:30:50Z sha-exit=0, porcelain as before
- edit: ok  f627baacc3e186e10db8abde7d0b6e93d69c8a51 app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-G11 cases=22 failed=4 expected=4 matches
- verdict: detected

### M-G12 APPLYING 2026-12-24T03:30:58Z
- expected failing set (3): SmsRecordOverlapTest#everyWayIntoTheRecord_isHeard, SmsRecordOverlapTest#twoBackupsChooseAtOnce_bothHear, SmsRecordOverlapTest#upgradeSeeding_restorePrunesDuringTheSeedQuery_nothingUploaded
- restored: 2026-12-24T03:31:45Z sha-exit=0, porcelain as before
- edit: ok  a018bcf5cf271db1c01ba42d94ce6d6abb789f13 app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java; Gradle exit=1
- RESULT run=M-G12 cases=22 failed=3 expected=3 matches
- verdict: detected

### M-G13 APPLYING 2026-12-24T03:31:52Z
- expected failing set (1): SmsRecordOverlapTest#selectionEndsWithTheFetch_alsoWhenItFails
- restored: 2026-12-24T03:32:43Z sha-exit=0, porcelain as before
- edit: ok  c63a294eb895c2d27a10a2009318c8e082d2a33f app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java; Gradle exit=1
- RESULT run=M-G13 cases=22 failed=1 expected=1 matches
- verdict: detected

### M-G14 APPLYING 2026-12-24T03:32:51Z
- expected failing set (2): SmsRecordOverlapTest#otherBackupsUploadAndPrune_newSmsUploaded, SmsRecordOverlapTest#twoBackupsChooseAtOnce_bothHear
- restored: 2026-12-24T03:33:36Z sha-exit=0, porcelain as before
- edit: ok  6459f013cdd007b9f88027ee1f6dbfc31a15e4ce app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java; Gradle exit=1
- RESULT run=M-G14 cases=22 failed=2 expected=2 matches
- verdict: detected

### M-G15 APPLYING 2026-12-24T03:33:44Z
- expected failing set (2): SmsRecordOverlapTest#raiseDuringWindowQuery_smsAboveItFirst_thenTheOldest, SmsRecordOverlapTest#uploadStops_smsAboveTheRaiseWentFirst
- restored: 2026-12-24T03:34:31Z sha-exit=0, porcelain as before
- edit: ok  82c480406f50a05986e30e91360f0b807686733c app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-G15 cases=22 failed=2 expected=2 matches
- verdict: detected

### M-G16 APPLYING 2026-12-24T03:34:39Z
- expected failing set (1): SmsRecordOverlapTest#recordedRowAboveARaise_olderSmsIsNotPassedOver
- restored: 2026-12-24T03:35:25Z sha-exit=0, porcelain as before
- edit: ok  d8b8091ac929fc3f49d516a33fd7cc51a5107e69 app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-G16 cases=22 failed=1 expected=1 matches
- verdict: detected

### M-G17 APPLYING 2026-12-24T03:35:32Z
- expected failing set (1): SmsRecordOverlapTest#raiseDuringTheSeedQuery_olderSmsIsNotPassedOver
- restored: 2026-12-24T03:36:15Z sha-exit=0, porcelain as before
- edit: ok  4a64c9a1e1cb3e373f391acf8cfe45b62b196e26 app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-G17 cases=22 failed=1 expected=1 matches
- verdict: detected

### M-G18 APPLYING 2026-12-24T03:36:23Z
- expected failing set (2): SmsRecordOverlapTest#raiseDuringWindowQuery_smsAboveItFirst_thenTheOldest, SmsRecordOverlapTest#uploadStops_smsAboveTheRaiseWentFirst
- restored: 2026-12-24T03:37:05Z sha-exit=0, porcelain as before
- edit: ok  02ef22f14f83780160cfebba2484a3cefb438347 app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-G18 cases=22 failed=2 expected=2 matches
- verdict: detected

### M-G19 APPLYING 2026-12-24T03:37:12Z
- expected failing set (1): SmsRecordOverlapTest#forwardQueryThrows_windowCursorClosed
- restored: 2026-12-24T03:38:02Z sha-exit=0, porcelain as before
- edit: ok  95080bae8c9dd544c6d05973c3b0f6e64f5cffaa app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-G19 cases=22 failed=1 expected=1 matches
- verdict: detected

### M-G20 APPLYING 2026-12-24T03:38:14Z
- expected failing set (1): SmsRecordOverlapTest#lookDuringAWrite_waitsForItsEntry
- restored: 2026-12-24T03:39:08Z sha-exit=0, porcelain as before
- edit: ok  acfcbe644372c28872c41b9b17eaa5c55dbdc374 app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java; Gradle exit=1
- RESULT run=M-G20 cases=22 failed=1 expected=1 matches
- verdict: detected

### M-L8a APPLYING 2026-12-24T03:39:16Z
- expected failing set (6): LateVisibleSmsBackupTest#ac18_mmsAndCallLog_keepTodaysQueries_noWindowQuery_lateRowsNotSelected, LateVisibleSmsBackupTest#ac19_onlyRowsWithinWAreReturned_oneExtraQuery_noExtraServerCall, LateVisibleSmsBackupTest#ac2b_lateRowsCountAgainstTheLimit_mmsBudgetReducedByExactlyThatNumber, LateVisibleSmsBackupTest#ac3_lateDraftAndOutOfGroupNotUploaded_inGroupUploaded_windowCarriesTheSameClauses, LateVisibleSmsBackupTest#ic2_xoauthRetryPath_alsoRunsTheLookBack, LateVisibleSmsBackupTest#race_restoreRecordsAndInsertsWhileTheQueriesRun_restoredRowsNotUploaded
- restored: 2026-12-24T03:40:10Z sha-exit=0, porcelain as before
- edit: ok  9affcd4dee4d981d8c5b47703882247a31132400 app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-L8a cases=49 failed=6 expected=6 matches
- verdict: detected

### M-L17 APPLYING 2026-12-24T03:40:19Z
- expected failing set (2): LateVisibleSmsBackupTest#race_restoreRecordsAndInsertsWhileTheQueriesRun_restoredRowsNotUploaded, LateVisibleSmsSkipResetRestoreTest#ac14b_deathAfterTheInsertBeforeTheWatermarkIsRaised_rowNotUploaded
- restored: 2026-12-24T03:41:17Z sha-exit=0, porcelain as before
- edit: ok  774cf2490bd5f9da9a6640689df6867b89f13329 app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-L17 cases=49 failed=2 expected=2 matches
- verdict: detected

### M-L18a APPLYING 2026-12-24T03:41:25Z
- expected failing set (3): LateVisibleSmsBackupTest#ac16_upgrade_firstBackupUploadsExactlyTheForwardRows_laterLateRowUploaded, LateVisibleSmsBackupTest#ac19_onlyRowsWithinWAreReturned_oneExtraQuery_noExtraServerCall, LateVisibleSmsBackupTest#ac22_logLinesCarryCountsOnly_noAddressOrBodyAnywhere
- restored: 2026-12-24T03:42:22Z sha-exit=0, porcelain as before
- edit: ok  bff9b0d3e0fc5bd9bdf4dcb74b853b1ba0f63a02 app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-L18a cases=49 failed=3 expected=3 matches
- verdict: detected

### M-L18b APPLYING 2026-12-24T03:42:29Z
- expected failing set (25): LateVisibleSmsBackupTest#ac10_deathAfterTheServerConfirmed_onlyThatMessageTwice_oneCommitPerRowCarriesBoth, LateVisibleSmsBackupTest#ac11_backupOfOnlyAnOlderLateRow_neverLowersTheWatermark, LateVisibleSmsBackupTest#ac16_upgrade_firstBackupUploadsExactlyTheForwardRows_laterLateRowUploaded, LateVisibleSmsBackupTest#ac19_onlyRowsWithinWAreReturned_oneExtraQuery_noExtraServerCall, LateVisibleSmsBackupTest#ac21_rowsTheConverterRejects_recordedAsExamined_lateSmsNotStarved_noLogin, LateVisibleSmsBackupTest#ac22_logLinesCarryCountsOnly_noAddressOrBodyAnywhere, LateVisibleSmsBackupTest#ac2a_limitN_nPlusOneLate_firstRunUploadsN_nextRunUploadsTheLast, LateVisibleSmsBackupTest#ac2b_lateRowsCountAgainstTheLimit_mmsBudgetReducedByExactlyThatNumber, LateVisibleSmsBackupTest#ac2c_alreadyBackedUpWindowRows_areNotCountedAgainstTheLimit, LateVisibleSmsBackupTest#ac3_lateDraftAndOutOfGroupNotUploaded_inGroupUploaded_windowCarriesTheSameClauses, LateVisibleSmsBackupTest#ac5_lateRowAtWMinus1msBelowTheWatermark_isUploaded, LateVisibleSmsBackupTest#ac7_runsWithALateRow_noRowIdentityOrTripleTwice, LateVisibleSmsBackupTest#ac9_appendFails_nothingSaved_rowsUploadedByTheNextBackup, LateVisibleSmsBackupTest#ac9_cancelledDuringTheAppend_nothingSaved_rowsUploadedByTheNextBackup, LateVisibleSmsBackupTest#ac9_loginFails_nothingSaved_rowsUploadedByTheNextBackup, LateVisibleSmsBackupTest#ac9_openFolderFails_nothingSaved_rowsUploadedByTheNextBackup, LateVisibleSmsBackupTest#ic2_xoauthRetryPath_alsoRunsTheLookBack, LateVisibleSmsBackupTest#race_restoreRecordsAndInsertsWhileTheQueriesRun_restoredRowsNotUploaded, LateVisibleSmsRegressionTest#ac1_lateVisibleSms_afterBackupsInBetween_isUploadedOnce, LateVisibleSmsRegressionTest#ac1_lateVisibleSms_isUploadedOnceByTheNextBackup, LateVisibleSmsSkipResetRestoreTest#ac12b_skip_smsHiddenAtSkipAndReleasedWithinW_isUploadedOnce, LateVisibleSmsSkipResetRestoreTest#ac14c_lateRowBeforeARestoreThatRaisesTheWatermark_isUploaded, LateVisibleSmsSkipResetRestoreTest#ac17_androidBackupToAnotherPhone_smsTheOldPhoneNeverUploaded_isUploaded, SmsBackupWindowTest#afterAppend_sms_maxOfStoredAndConfirmed_oneCommit_markerOnlyWhenSafe, SmsBackupWindowTest#clearLastSyncData_removesTheRecordAndTheMarker
- restored: 2026-12-24T03:43:19Z sha-exit=0, porcelain as before
- edit: ok  20f120867c75a90cf2052ca2521aea510fcf9e38 app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java; Gradle exit=1
- RESULT run=M-L18b cases=49 failed=25 expected=25 matches
- verdict: detected

### M-L19i APPLYING 2026-12-24T03:43:26Z
- expected failing set (1): LateVisibleSmsBackupTest#ac2c_alreadyBackedUpWindowRows_areNotCountedAgainstTheLimit
- restored: 2026-12-24T03:44:20Z sha-exit=0, porcelain as before
- edit: ok  846c969ad1f3cea61fe5bc6c597058bd27878f53 app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-L19i cases=49 failed=1 expected=1 matches
- verdict: detected

### M-L19ii APPLYING 2026-12-24T03:44:26Z
- expected failing set (3): LateVisibleSmsBackupTest#ac15_firstRun_sendsOnlyTodaysQuery_andUploadsEverySmsOnce, LateVisibleSmsBackupTest#ac2c_alreadyBackedUpWindowRows_areNotCountedAgainstTheLimit, LateVisibleSmsSkipResetRestoreTest#ac13_reset_backupThenUploadsEveryVisibleSmsOnce_withTheLimit
- restored: 2026-12-24T03:45:14Z sha-exit=0, porcelain as before
- edit: ok  56f8db513d4732b15c99acf9d8862431d0b0657e app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-L19ii cases=49 failed=3 expected=3 matches
- verdict: detected

### M-L21 APPLYING 2026-12-24T03:45:23Z
- expected failing set (1): LateVisibleSmsBackupTest#ac15_firstRun_sendsOnlyTodaysQuery_andUploadsEverySmsOnce
- restored: 2026-12-24T03:46:17Z sha-exit=0, porcelain as before
- edit: ok  e42eb8dffb6246c84fea745a4113627fc19ae6f6 app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-L21 cases=49 failed=1 expected=1 matches
- verdict: detected

### M-L25 APPLYING 2026-12-24T03:46:25Z
- expected failing set (1): SmsBackupWindowTest#recordRestoredSms_recordsOnlyRowsTheWindowCanReach
- restored: 2026-12-24T03:47:21Z sha-exit=0, porcelain as before
- edit: ok  8af040728329c85a960168bbe35cb019f4f1ef28 app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java; Gradle exit=1
- RESULT run=M-L25 cases=49 failed=1 expected=1 matches
- verdict: detected
