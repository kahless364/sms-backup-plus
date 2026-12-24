# Mutation Log: U-086 (AC-11)

Protocol: one call of `u086_inject.sh` per id does a clean check, writes the entry with the expected failing set before the edit, makes one edit and one Gradle run, restores the fixed files by copy at once, proves it (sha256 of ten files and the exact porcelain lines), writes the restored line, searches the run for a repository's refusal, compares the failing set and the reason of each failure, and writes the verdict.

The ten fixed files, with blob and line endings (index, working tree; `BackupTurn.kt` is not tracked yet and has LF in the working tree):

    73d7ecba4fe976b250bdef001080525dc40fabd9 i/lf w/crlf app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt
    c3e0693c7f9bd8bc6450eb89ca8763f6efe91850 i/lf w/crlf app/src/main/java/com/zegoggles/smssync/activity/StatusPreference.java
    4c62b6bca1bfde464480518b0ce38ad82790df3c i/lf w/crlf app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java
    a48a5138f3e26e44398e86c53e6480af7fbf8372 i/lf w/crlf app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java
    0e892529f97c43bb685e2ce7cbae4dd2377151d4 untracked w/lf app/src/main/java/com/zegoggles/smssync/service/BackupTurn.kt
    d01ac664b88b0eee86022141b7987d602d714a28 i/lf w/crlf app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt
    f5b9c5e5c2a7f12dc30c51dba15560a86c653d09 i/lf w/crlf app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt
    cdcfc087b4eb1311e1e58633e50da096ff63ea08 i/lf w/crlf app/src/main/java/com/zegoggles/smssync/service/state/SmsSyncState.java
    cd0668da3d335d32b9b221999165bf310540f836 i/lf w/crlf app/src/main/java/com/zegoggles/smssync/service/state/State.java
    a480bb22d8613ac328d5b4e75b36e02ae243d752 i/lf w/crlf app/src/main/res/values/strings.xml

**Recovery note.** An entry with `APPLYING` and without `- restored:` means nothing else runs until `WORK=… bash sdlc/artifacts/build/sprints/sprint-025/U-086/evidence/tools/u086_inject.sh restore` prints `restored`. If the copies are lost: `git cat-file --filters --path=<file> <blob> > <file>` (for a file shown as `w/lf`, and for `BackupTurn.kt`: `git cat-file blob <blob> > <file>`), then `sha256sum -c`. Never `git checkout` or `git restore`: they would remove the change.

START=e4200ee44030380658a6735b1c1b75a98c1581a1
a6b22284791cf29512275e6672e973c5e86490c71edcc7e7a03595ff76be9772 *app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt
ca4404207c97b9aea1a3ebe1beda53e30522ab3b7b2bfade12aa83ff4a286ed6 *app/src/main/java/com/zegoggles/smssync/activity/StatusPreference.java
0cba22a9b871d08de5dd900350009f48dce4888d0cbf5fb1e8ede8d3171ad450 *app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java
ed269a72e384b4908a7d8f96e6bfafe7200a38e8d09de74681b07b287b94bde2 *app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java
eeae404466bf09cffda1cf4d2b1b0e13c808596fa425968f2076a43fc1ae2019 *app/src/main/java/com/zegoggles/smssync/service/BackupTurn.kt
91581da1be54170ec27af0f5186ede6f5776d1b40e8ff703fc2e129b3ed0e277 *app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt
14313a10e67938ba07440d53a0c16fccadd801d1a468957257ad405bddf95ad2 *app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt
d1bbd06203d7c84d5e2b1a8a6a3843b1fa7a28d1a0e193482de4f915043b3c84 *app/src/main/java/com/zegoggles/smssync/service/state/SmsSyncState.java
584923dfc59071d04c9fbda7f81c23f14f63ecc9fc6dea100d033774a40fedf2 *app/src/main/java/com/zegoggles/smssync/service/state/State.java
52bacf36c992f6a89e4873de5e02c19db555f53bcd50dd59f63c4b268ad4f62f *app/src/main/res/values/strings.xml

### M-1 APPLYING 2026-12-24T17:23:04Z
- expected failing set (20): BackupsWaitTest#cancelledInsideAnUpload_theReplacementWaitsUntilItHasReturned, BackupsWaitTest#incomingBusy_broadcastWaits, BackupsWaitTest#limitOne_secondBeginsBeforeTheFirstHasStored_nothingPassedOver, BackupsWaitTest#manualStartedAgain_replacesAnOldWaitingState, BackupsWaitTest#manualThatWaits_foregroundOnce_waitPublished_replacedBeforeTheLogin, BackupsWaitTest#manualWhoseWaitIsNotStoredYet_keepsItsPlace, BackupsWaitTest#refusedLogin_theSecondAttemptIsInsideTheTurn, BackupsWaitTest#regularBusy_incomingWaits, BackupsWaitTest#regularBusy_manualWaits, BackupsWaitTest#smsDuringTheWait_uploadedByTheWaitingBackup, BackupsWaitTest#switchedOffAndOnAgainDuringTheWait_theRunWorks, BackupsWaitTest#switchedOffDuringTheWait_broadcastAndManualBackUp, BackupsWaitTest#switchedOffDuringTheWait_incomingEndsAtItsTurn, BackupsWaitTest#switchedOffDuringTheWait_regularEndsAtItsTurn, BackupsWaitTest#waitAtAttemptsFourAndTen_eachRunReturnsItsOwnResult, BackupsWaitTest#waitingBackup_cancelledAsItsTurnComes_theNextOneIsServed, BackupsWaitTest#waitingBackup_cancelled_endsAtOnce_theNextOneIsServed, BackupsWaitTest#waitingBackups_workInOrderOfArrival, LateVisibleSmsOverlapAndGuardsTest#overlap_secondBackupInsideTheFirst_noRowLost_atMostTwice_thirdRunUploadsNothing, WaitingBackupScreenTest#manualBackupThatWaits_isShown_andStoppedFromTheScreen
- restored: 2026-12-24T17:24:19Z sha-exit=0, porcelain as before
- edit: ok  54fcf6def5fffbb61b118762ec2ad63919328d93 app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt; Gradle exit=1
- RESULT run=M-1 cases=38 failed=20 expected=20 matches
- verdict: detected

### M-3 APPLYING 2026-12-24T17:24:33Z
- expected failing set (18): BackupsWaitTest#cancelledInsideAnUpload_theReplacementWaitsUntilItHasReturned, BackupsWaitTest#incomingBusy_broadcastWaits, BackupsWaitTest#limitOne_secondBeginsBeforeTheFirstHasStored_nothingPassedOver, BackupsWaitTest#manualThatWaits_foregroundOnce_waitPublished_replacedBeforeTheLogin, BackupsWaitTest#manualWhoseWaitIsNotStoredYet_keepsItsPlace, BackupsWaitTest#refusedLogin_theSecondAttemptIsInsideTheTurn, BackupsWaitTest#regularBusy_incomingWaits, BackupsWaitTest#regularBusy_manualWaits, BackupsWaitTest#smsDuringTheWait_uploadedByTheWaitingBackup, BackupsWaitTest#switchedOffAndOnAgainDuringTheWait_theRunWorks, BackupsWaitTest#switchedOffDuringTheWait_broadcastAndManualBackUp, BackupsWaitTest#switchedOffDuringTheWait_incomingEndsAtItsTurn, BackupsWaitTest#switchedOffDuringTheWait_regularEndsAtItsTurn, BackupsWaitTest#waitAtAttemptsFourAndTen_eachRunReturnsItsOwnResult, BackupsWaitTest#waitingBackup_cancelledAsItsTurnComes_theNextOneIsServed, BackupsWaitTest#waitingBackup_cancelled_endsAtOnce_theNextOneIsServed, BackupsWaitTest#waitingBackups_workInOrderOfArrival, WaitingBackupScreenTest#manualBackupThatWaits_isShown_andStoppedFromTheScreen
- restored: 2026-12-24T17:25:54Z sha-exit=0, porcelain as before
- edit: ok  d2188cc2a7f1229935030cda01054970be26d7a2 app/src/main/java/com/zegoggles/smssync/service/BackupTurn.kt; Gradle exit=1
- RESULT run=M-3 cases=32 failed=18 expected=18 matches
- verdict: detected

### M-2 APPLYING 2026-12-24T17:26:04Z
- expected failing set (19): BackupsWaitTest#cancelledInsideAnUpload_theReplacementWaitsUntilItHasReturned, BackupsWaitTest#incomingBusy_broadcastWaits, BackupsWaitTest#limitOne_secondBeginsBeforeTheFirstHasStored_nothingPassedOver, BackupsWaitTest#manualStartedAgain_replacesAnOldWaitingState, BackupsWaitTest#manualThatWaits_foregroundOnce_waitPublished_replacedBeforeTheLogin, BackupsWaitTest#manualWhoseWaitIsNotStoredYet_keepsItsPlace, BackupsWaitTest#refusedLogin_theSecondAttemptIsInsideTheTurn, BackupsWaitTest#regularBusy_incomingWaits, BackupsWaitTest#regularBusy_manualWaits, BackupsWaitTest#smsDuringTheWait_uploadedByTheWaitingBackup, BackupsWaitTest#switchedOffAndOnAgainDuringTheWait_theRunWorks, BackupsWaitTest#switchedOffDuringTheWait_broadcastAndManualBackUp, BackupsWaitTest#switchedOffDuringTheWait_incomingEndsAtItsTurn, BackupsWaitTest#switchedOffDuringTheWait_regularEndsAtItsTurn, BackupsWaitTest#waitAtAttemptsFourAndTen_eachRunReturnsItsOwnResult, BackupsWaitTest#waitingBackup_cancelledAsItsTurnComes_theNextOneIsServed, BackupsWaitTest#waitingBackup_cancelled_endsAtOnce_theNextOneIsServed, BackupsWaitTest#waitingBackups_workInOrderOfArrival, WaitingBackupScreenTest#manualBackupThatWaits_isShown_andStoppedFromTheScreen
- restored: 2026-12-24T17:27:11Z sha-exit=0, porcelain as before
- edit: ok  b8d26e463ea547b62b4afbd5fb80c33f6216c25c app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt; Gradle exit=1
- RESULT run=M-2 cases=32 failed=19 expected=19 matches
- verdict: detected

### M-6 APPLYING 2026-12-24T17:27:21Z
- expected failing set (3): BackupsWaitTest#cancelledInsideAnUpload_theReplacementWaitsUntilItHasReturned, BackupsWaitTest#turnIsGivenBack_afterACancelDuringAnUpload, BackupsWaitTest#turnIsGivenBack_afterSuccess_nothing_retry_failure
- restored: 2026-12-24T17:29:05Z sha-exit=0, porcelain as before
- edit: ok  ab5bc6de20824dd15f08524a46e7dad5991c664b app/src/main/java/com/zegoggles/smssync/service/BackupTurn.kt; Gradle exit=1
- RESULT run=M-6 cases=32 failed=3 expected=3 matches
- verdict: detected

### M-13 APPLYING 2026-12-24T17:29:15Z
- expected failing set (2): BackupsWaitTest#refusedLogin_theRunDoesNotWaitForItself_andGivesTheTurnBack, BackupsWaitTest#refusedLogin_theSecondAttemptIsInsideTheTurn
- restored: 2026-12-24T17:31:05Z sha-exit=0, porcelain as before
- edit: ok  a68f44bad0a7ca601e4c0f52ac972ff5d78fe081 app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt; Gradle exit=1
- RESULT run=M-13 cases=32 failed=2 expected=2 matches
- verdict: detected

### M-7 APPLYING 2026-12-24T17:31:17Z
- expected failing set (3): BackupsWaitTest#waitingBackup_cancelledAsItsTurnComes_theNextOneIsServed, BackupsWaitTest#waitingBackup_cancelled_endsAtOnce_theNextOneIsServed, WaitingBackupScreenTest#manualBackupThatWaits_isShown_andStoppedFromTheScreen
- restored: 2026-12-24T17:32:50Z sha-exit=0, porcelain as before
- edit: ok  fdda9065067ab13faa6205d7a3ccb47321267c1b app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt; Gradle exit=1
- RESULT run=M-7 cases=32 failed=3 expected=3 matches
- verdict: detected

### M-8 APPLYING 2026-12-24T17:33:03Z
- expected failing set (2): BackupsWaitTest#switchedOffDuringTheWait_incomingEndsAtItsTurn, BackupsWaitTest#switchedOffDuringTheWait_regularEndsAtItsTurn
- restored: 2026-12-24T17:34:15Z sha-exit=0, porcelain as before
- edit: ok  a02f0bbc63966beba0e88c5092555977103f76e5 app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt; Gradle exit=1
- RESULT run=M-8 cases=32 failed=2 expected=2 matches
- verdict: detected

### M-9 APPLYING 2026-12-24T17:34:26Z
- expected failing set (1): BackupsWaitTest#switchedOffDuringTheWait_broadcastAndManualBackUp
- restored: 2026-12-24T17:35:18Z sha-exit=0, porcelain as before
- edit: ok  7af1ba986948f9f179c47cb5537d8e15e0a37975 app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt; Gradle exit=1
- RESULT run=M-9 cases=32 failed=1 expected=1 matches
- verdict: detected

### M-10 APPLYING 2026-12-24T17:35:27Z
- expected failing set (3): BackupsWaitTest#manualThatWaits_foregroundOnce_waitPublished_replacedBeforeTheLogin, BackupsWaitTest#regularBusy_manualWaits, WaitingBackupScreenTest#manualBackupThatWaits_isShown_andStoppedFromTheScreen
- restored: 2026-12-24T17:36:25Z sha-exit=0, porcelain as before
- edit: ok  bbc35207a42612ab2add9680f9e02c3c2acbaf9a app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt; Gradle exit=1
- RESULT run=M-10 cases=32 failed=3 expected=3 matches
- verdict: detected

### M-11 APPLYING 2026-12-24T17:36:34Z
- expected failing set (6): BackupsWaitTest#incomingBusy_broadcastWaits, BackupsWaitTest#manualStartedAgain_replacesAnOldWaitingState, BackupsWaitTest#manualThatDoesNotWait_neverPublishesTheWait, BackupsWaitTest#manualThatWaits_foregroundOnce_waitPublished_replacedBeforeTheLogin, BackupsWaitTest#regularBusy_incomingWaits, BackupsWaitTest#regularBusy_manualWaits
- restored: 2026-12-24T17:37:23Z sha-exit=0, porcelain as before
- edit: ok  a4367aacc5ca42e79b709669bd5477ceef521ca7 app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt; Gradle exit=1
- RESULT run=M-11 cases=32 failed=6 expected=6 matches
- verdict: detected

### M-12 APPLYING 2026-12-24T17:37:32Z
- expected failing set (2): BackupsWaitTest#backupBesideAHeldRestore_ends, BackupsWaitTest#restoreBesideABusyBackup_ends
- restored: 2026-12-24T17:38:51Z sha-exit=0, porcelain as before
- edit: ok  2a840ade65deb11bdc128b1cd33ddf5abc3e8708 app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt; Gradle exit=1
- RESULT run=M-12 cases=32 failed=2 expected=2 matches
- verdict: detected

### M-15 APPLYING 2026-12-24T17:39:00Z
- expected failing set (2): BackupsWaitTest#backupBesideAHeldSkip_ends, BackupsWaitTest#skipBesideABusyBackup_ends
- restored: 2026-12-24T17:40:16Z sha-exit=0, porcelain as before
- edit: ok  03f34ee58b5203dfc99d06dafe33f4409629298f app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt; Gradle exit=1
- RESULT run=M-15 cases=32 failed=2 expected=2 matches
- verdict: detected

### M-14 APPLYING 2026-12-24T17:40:25Z
- expected failing set (2): BackupsWaitTest#switchedOffDuringTheWait_broadcastAndManualBackUp, BackupsWaitTest#waitingBackups_workInOrderOfArrival
- restored: 2026-12-24T17:41:22Z sha-exit=0, porcelain as before
- edit: ok  d806618a521929c0377482595f3c804374916b20 app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt; Gradle exit=1
- RESULT run=M-14 cases=32 failed=2 expected=2 matches
- verdict: detected

### M-4 APPLYING 2026-12-24T17:41:31Z
- expected failing set (19): BackupsWaitTest#cancelledInsideAnUpload_theReplacementWaitsUntilItHasReturned, BackupsWaitTest#incomingBusy_broadcastWaits, BackupsWaitTest#limitOne_secondBeginsBeforeTheFirstHasStored_nothingPassedOver, BackupsWaitTest#manualThatWaits_foregroundOnce_waitPublished_replacedBeforeTheLogin, BackupsWaitTest#manualWhoseWaitIsNotStoredYet_keepsItsPlace, BackupsWaitTest#refusedLogin_theSecondAttemptIsInsideTheTurn, BackupsWaitTest#regularBusy_incomingWaits, BackupsWaitTest#regularBusy_manualWaits, BackupsWaitTest#smsBeforeTheWait_uploadedByTheSecondBackup, BackupsWaitTest#smsDuringTheWait_uploadedByTheWaitingBackup, BackupsWaitTest#switchedOffAndOnAgainDuringTheWait_theRunWorks, BackupsWaitTest#switchedOffDuringTheWait_broadcastAndManualBackUp, BackupsWaitTest#switchedOffDuringTheWait_incomingEndsAtItsTurn, BackupsWaitTest#switchedOffDuringTheWait_regularEndsAtItsTurn, BackupsWaitTest#waitAtAttemptsFourAndTen_eachRunReturnsItsOwnResult, BackupsWaitTest#waitingBackup_cancelledAsItsTurnComes_theNextOneIsServed, BackupsWaitTest#waitingBackup_cancelled_endsAtOnce_theNextOneIsServed, BackupsWaitTest#waitingBackups_workInOrderOfArrival, WaitingBackupScreenTest#manualBackupThatWaits_isShown_andStoppedFromTheScreen
- restored: 2026-12-24T17:42:31Z sha-exit=0, porcelain as before
- edit: ok  17fa63dda4f4f98a886961e1f59447e3ab0bfb1d app/src/main/java/com/zegoggles/smssync/service/BackupTurn.kt; Gradle exit=1
- RESULT run=M-4 cases=32 failed=19 expected=19 matches
- verdict: detected

### M-5 APPLYING 2026-12-24T17:42:41Z
- expected failing set (19): BackupsWaitTest#cancelledInsideAnUpload_theReplacementWaitsUntilItHasReturned, BackupsWaitTest#incomingBusy_broadcastWaits, BackupsWaitTest#limitOne_secondBeginsBeforeTheFirstHasStored_nothingPassedOver, BackupsWaitTest#manualThatWaits_foregroundOnce_waitPublished_replacedBeforeTheLogin, BackupsWaitTest#manualWhoseWaitIsNotStoredYet_keepsItsPlace, BackupsWaitTest#refusedLogin_theSecondAttemptIsInsideTheTurn, BackupsWaitTest#regularBusy_incomingWaits, BackupsWaitTest#regularBusy_manualWaits, BackupsWaitTest#smsBeforeTheWait_uploadedByTheSecondBackup, BackupsWaitTest#smsDuringTheWait_uploadedByTheWaitingBackup, BackupsWaitTest#switchedOffAndOnAgainDuringTheWait_theRunWorks, BackupsWaitTest#switchedOffDuringTheWait_broadcastAndManualBackUp, BackupsWaitTest#switchedOffDuringTheWait_incomingEndsAtItsTurn, BackupsWaitTest#switchedOffDuringTheWait_regularEndsAtItsTurn, BackupsWaitTest#waitAtAttemptsFourAndTen_eachRunReturnsItsOwnResult, BackupsWaitTest#waitingBackup_cancelledAsItsTurnComes_theNextOneIsServed, BackupsWaitTest#waitingBackup_cancelled_endsAtOnce_theNextOneIsServed, BackupsWaitTest#waitingBackups_workInOrderOfArrival, WaitingBackupScreenTest#manualBackupThatWaits_isShown_andStoppedFromTheScreen
- restored: 2026-12-24T17:43:30Z sha-exit=0, porcelain as before
- edit: ok  6b382eacbfff17306a4b090a0eefe8653bdc9f76 app/src/main/java/com/zegoggles/smssync/service/BackupTurn.kt; Gradle exit=1
- RESULT run=M-5 cases=32 failed=19 expected=19 matches
- verdict: detected

### M-16 APPLYING 2026-12-24T17:43:39Z
- expected failing set (1): BackupsWaitTest#manualStartedAgain_replacesAnOldWaitingState
- restored: 2026-12-24T17:44:30Z sha-exit=0, porcelain as before
- edit: ok  ebf7941a8011848ebccdbbfc49ffba463ea73260 app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt; Gradle exit=1
- RESULT run=M-16 cases=32 failed=1 expected=1 matches
- verdict: detected

### M-17 APPLYING 2026-12-24T17:44:39Z
- expected failing set (1): BackupsWaitTest#manualWhoseWaitIsNotStoredYet_keepsItsPlace
- restored: 2026-12-24T17:45:49Z sha-exit=0, porcelain as before
- edit: ok  5c66476e1ebf137fa4cc78527df5dcd6d31d2f01 app/src/main/java/com/zegoggles/smssync/service/BackupTurn.kt; ok  14e8a11804b8a2966676e7019c7a6f947d8cd25d app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt; Gradle exit=1
- RESULT run=M-17 cases=32 failed=1 expected=1 matches
- verdict: detected

### M-18 APPLYING 2026-12-24T17:45:59Z
- expected failing set (1): BackupsWaitTest#autoBackupOff_startBesideABusyBackup_endsWithoutWaiting
- restored: 2026-12-24T17:47:00Z sha-exit=0, porcelain as before
- edit: ok  25da8cbb05d6d9fa9872455879a948adcc8e0fa3 app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt; Gradle exit=1
- RESULT run=M-18 cases=32 failed=1 expected=1 matches
- verdict: detected

### M-19 APPLYING 2026-12-24T17:47:09Z
- expected failing set (2): BackupsWaitTest#autoBackupOn_incomingScheduleNever_backsUp, BackupsWaitTest#autoBackupOn_regularScheduleNever_backsUp
- restored: 2026-12-24T17:47:59Z sha-exit=0, porcelain as before
- edit: ok  e36a11bde85dc3cbbbbbe18eae56002b0ef5994b app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt; Gradle exit=1
- RESULT run=M-19 cases=32 failed=2 expected=2 matches
- verdict: detected

### M-20 APPLYING 2026-12-24T17:48:09Z
- expected failing set (2): WaitingBackupScreenTest#manualBackupThatWaits_isShown_andStoppedFromTheScreen, WaitingBackupScreenTest#row_whileABackupWaits_thenAtItsLogin_thenStopped
- restored: 2026-12-24T17:48:56Z sha-exit=0, porcelain as before
- edit: ok  5d6cc5db3d52c2d37a84085b9ba4205ec922b253 app/src/main/java/com/zegoggles/smssync/activity/StatusPreference.java; Gradle exit=1
- RESULT run=M-20 cases=32 failed=2 expected=2 matches
- verdict: detected

### M-21 APPLYING 2026-12-24T17:49:05Z
- expected failing set (2): WaitingBackupScreenTest#manualBackupThatWaits_isShown_andStoppedFromTheScreen, WaitingBackupScreenTest#row_whileABackupWaits_thenAtItsLogin_thenStopped
- restored: 2026-12-24T17:49:49Z sha-exit=0, porcelain as before
- edit: ok  8b6c57c1990996d0204f88c035e41457f4604df9 app/src/main/java/com/zegoggles/smssync/service/state/State.java; Gradle exit=1
- RESULT run=M-21 cases=32 failed=2 expected=2 matches
- verdict: detected

### M-22 APPLYING 2026-12-24T17:49:58Z
- expected failing set (1): BackupsWaitTest#switchedOffAndOnAgainDuringTheWait_theRunWorks
- restored: 2026-12-24T17:51:07Z sha-exit=0, porcelain as before
- edit: ok  4b2b7f8939289a955504cc3495eea7b1f0bdaa65 app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt; Gradle exit=1
- RESULT run=M-22 cases=32 failed=1 expected=1 matches
- verdict: detected

### M-F6 APPLYING 2026-12-24T17:51:16Z
- expected failing set (1): SmsProviderFaultsTest#overlappingUpgradeSeeding_lateSmsUploaded
- restored: 2026-12-24T17:52:26Z sha-exit=0, porcelain as before
- edit: ok  7b179897963ce5395c3cc1e5f83724a96f4a5061 app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java; Gradle exit=1
- RESULT run=M-F6 cases=17 failed=1 expected=1 matches
- verdict: detected

### M-G11 APPLYING 2026-12-24T17:52:35Z
- expected failing set (4): SmsRecordOverlapTest#otherBackupsUploadAndPrune_newSmsUploaded, SmsRecordOverlapTest#raiseDuringWindowQuery_smsAboveItFirst_thenTheOldest, SmsRecordOverlapTest#restoredRowPrunedAtOnce_newSmsUploaded, SmsRecordOverlapTest#restoredRowsAboveTheWatermark_duringWindowQuery_newSmsUploaded
- restored: 2026-12-24T17:53:24Z sha-exit=0, porcelain as before
- edit: ok  f627baacc3e186e10db8abde7d0b6e93d69c8a51 app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-G11 cases=22 failed=4 expected=4 matches
- verdict: detected

### M-G12 APPLYING 2026-12-24T17:53:33Z
- expected failing set (3): SmsRecordOverlapTest#everyWayIntoTheRecord_isHeard, SmsRecordOverlapTest#twoBackupsChooseAtOnce_bothHear, SmsRecordOverlapTest#upgradeSeeding_restorePrunesDuringTheSeedQuery_nothingUploaded
- restored: 2026-12-24T17:54:24Z sha-exit=0, porcelain as before
- edit: ok  a018bcf5cf271db1c01ba42d94ce6d6abb789f13 app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java; Gradle exit=1
- RESULT run=M-G12 cases=22 failed=3 expected=3 matches
- verdict: detected

### M-G14 APPLYING 2026-12-24T17:54:34Z
- expected failing set (2): SmsRecordOverlapTest#otherBackupsUploadAndPrune_newSmsUploaded, SmsRecordOverlapTest#twoBackupsChooseAtOnce_bothHear
- restored: 2026-12-24T17:55:23Z sha-exit=0, porcelain as before
- edit: ok  6459f013cdd007b9f88027ee1f6dbfc31a15e4ce app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java; Gradle exit=1
- RESULT run=M-G14 cases=22 failed=2 expected=2 matches
- verdict: detected

### M-G3 APPLYING 2026-12-24T17:55:32Z
- expected failing set (11): SmsRecordOverlapTest#everyWayIntoTheRecord_isHeard, SmsRecordOverlapTest#otherBackupsUploadAndPrune_newSmsUploaded, SmsRecordOverlapTest#resetBetweenTheQueries, SmsRecordOverlapTest#resetBetweenWatermarkAndRecord, SmsRecordOverlapTest#resetDuringTheForwardQuery, SmsRecordOverlapTest#restorePrunes_betweenWatermarkAndRecord_lateSmsUploaded, SmsRecordOverlapTest#restorePrunes_duringForwardQuery_lateSmsUploaded, SmsRecordOverlapTest#restorePrunes_duringWindowQuery_lateSmsUploaded, SmsRecordOverlapTest#restoredRowPrunedAtOnce_newSmsUploaded, SmsRecordOverlapTest#twoBackupsChooseAtOnce_bothHear, SmsRecordOverlapTest#upgradeSeeding_restorePrunesDuringTheSeedQuery_nothingUploaded
- restored: 2026-12-24T17:56:17Z sha-exit=0, porcelain as before
- edit: ok  3643b97a79dd8b8b9e03c30035ce0da6e442d5ab app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-G3 cases=22 failed=11 expected=11 matches
- verdict: detected

### M-G4 APPLYING 2026-12-24T17:56:26Z
- expected failing set (7): SmsRecordOverlapTest#everyWayIntoTheRecord_isHeard, SmsRecordOverlapTest#recordedRowAboveARaise_olderSmsIsNotPassedOver, SmsRecordOverlapTest#restorePrunes_betweenWatermarkAndRecord_lateSmsUploaded, SmsRecordOverlapTest#restorePrunes_duringForwardQuery_lateSmsUploaded, SmsRecordOverlapTest#restorePrunes_duringWindowQuery_lateSmsUploaded, SmsRecordOverlapTest#restoredRowsAboveTheWatermark_duringWindowQuery_newSmsUploaded, SmsRecordOverlapTest#twoBackupsChooseAtOnce_bothHear
- restored: 2026-12-24T17:57:06Z sha-exit=0, porcelain as before
- edit: ok  876611a88cf9951ad113cb373ba034350dd26c1b app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-G4 cases=22 failed=7 expected=7 matches
- verdict: detected

### M-G7 APPLYING 2026-12-24T17:57:15Z
- expected failing set (5): SmsRecordOverlapTest#limitOne_twoRowsShareARecordedKey_laterSmsUploaded, SmsRecordOverlapTest#otherBackupsUploadAndPrune_newSmsUploaded, SmsRecordOverlapTest#raiseDuringWindowQuery_smsAboveItFirst_thenTheOldest, SmsRecordOverlapTest#restoredRowPrunedAtOnce_newSmsUploaded, SmsRecordOverlapTest#restoredRowsAboveTheWatermark_duringWindowQuery_newSmsUploaded
- restored: 2026-12-24T17:57:57Z sha-exit=0, porcelain as before
- edit: ok  0523b050bbf140c24526b37f00af7d290d4571c5 app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java; Gradle exit=1
- RESULT run=M-G7 cases=22 failed=5 expected=5 matches
- verdict: detected

### M-23 APPLYING 2026-12-24T18:31:23Z
- expected failing set (2): BackupsWaitTest#switchedOffDuringTheWait_incomingEndsAtItsTurn, BackupsWaitTest#switchedOffDuringTheWait_regularEndsAtItsTurn
- restored: 2026-12-24T18:32:53Z sha-exit=0, porcelain as before
- edit: ok  7ef11c723c93da4bb277079125c25b4352af221b app/src/main/java/com/zegoggles/smssync/service/BackupTurn.kt; ok  c2e78f8bbeed3cad654f3828d792b8d5d7cf1c3b app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt; Gradle exit=1
- RESULT run=M-23 cases=32 failed=2 expected=2 matches
- verdict: detected

### M-24 APPLYING 2026-12-24T18:33:03Z
- expected failing set (2): WaitingBackupScreenTest#manualBackupThatWaits_isShown_andStoppedFromTheScreen, WaitingBackupScreenTest#row_whileABackupWaits_thenAtItsLogin_thenStopped
- restored: 2026-12-24T18:34:05Z sha-exit=0, porcelain as before
- edit: ok  0d701f1f453315a95d4be296bab64b9af7d6efdf app/src/main/java/com/zegoggles/smssync/activity/StatusPreference.java; Gradle exit=1
- RESULT run=M-24 cases=32 failed=2 expected=2 matches
- verdict: detected

### M-25 APPLYING 2026-12-24T18:34:14Z
- expected failing set (19): BackupsWaitTest#cancelledInsideAnUpload_theReplacementWaitsUntilItHasReturned, BackupsWaitTest#incomingBusy_broadcastWaits, BackupsWaitTest#limitOne_secondBeginsBeforeTheFirstHasStored_nothingPassedOver, BackupsWaitTest#manualThatWaits_foregroundOnce_waitPublished_replacedBeforeTheLogin, BackupsWaitTest#manualWhoseWaitIsNotStoredYet_keepsItsPlace, BackupsWaitTest#refusedLogin_theSecondAttemptIsInsideTheTurn, BackupsWaitTest#regularBusy_incomingWaits, BackupsWaitTest#regularBusy_manualWaits, BackupsWaitTest#smsBeforeTheWait_uploadedByTheSecondBackup, BackupsWaitTest#smsDuringTheWait_uploadedByTheWaitingBackup, BackupsWaitTest#switchedOffAndOnAgainDuringTheWait_theRunWorks, BackupsWaitTest#switchedOffDuringTheWait_broadcastAndManualBackUp, BackupsWaitTest#switchedOffDuringTheWait_incomingEndsAtItsTurn, BackupsWaitTest#switchedOffDuringTheWait_regularEndsAtItsTurn, BackupsWaitTest#waitAtAttemptsFourAndTen_eachRunReturnsItsOwnResult, BackupsWaitTest#waitingBackup_cancelledAsItsTurnComes_theNextOneIsServed, BackupsWaitTest#waitingBackup_cancelled_endsAtOnce_theNextOneIsServed, BackupsWaitTest#waitingBackups_workInOrderOfArrival, LateVisibleSmsOverlapAndGuardsTest#overlap_secondBackupInsideTheFirst_noRowLost_atMostTwice_thirdRunUploadsNothing
- restored: 2026-12-24T18:36:46Z sha-exit=0, porcelain as before
- edit: ok  08bd480771e8edf02386fac70fd50db4f3e5f3ad app/src/main/java/com/zegoggles/smssync/service/BackupTurn.kt; Gradle exit=1
- RESULT run=M-25 cases=38 failed=19 expected=19 matches
- verdict: detected

### M-6-a2 APPLYING 2026-12-24T18:36:55Z
- expected failing set (3): BackupsWaitTest#cancelledInsideAnUpload_theReplacementWaitsUntilItHasReturned, BackupsWaitTest#turnIsGivenBack_afterACancelDuringAnUpload, BackupsWaitTest#turnIsGivenBack_afterSuccess_nothing_retry_failure
- restored: 2026-12-24T18:38:07Z sha-exit=0, porcelain as before
- edit: ok  ab5bc6de20824dd15f08524a46e7dad5991c664b app/src/main/java/com/zegoggles/smssync/service/BackupTurn.kt; Gradle exit=1
- RESULT run=M-6 cases=32 failed=3 expected=3 matches
- verdict: detected

### M-13-a2 APPLYING 2026-12-24T18:38:18Z
- expected failing set (2): BackupsWaitTest#refusedLogin_theRunDoesNotWaitForItself_andGivesTheTurnBack, BackupsWaitTest#refusedLogin_theSecondAttemptIsInsideTheTurn
- restored: 2026-12-24T18:39:41Z sha-exit=0, porcelain as before
- edit: ok  a68f44bad0a7ca601e4c0f52ac972ff5d78fe081 app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt; Gradle exit=1
- RESULT run=M-13 cases=32 failed=2 expected=2 matches
- verdict: detected
