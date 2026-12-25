### M-H1 APPLYING 2026-12-25T05:01:21Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected 48f605685407bdc44d4171d5693388187b815b65
- expected failing set (2): shortSeed_skip, shortSeed_upgrade
- restored: 2026-12-25T05:02:17Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: shortSeed_skip, shortSeed_upgrade
- RESULT run=M-H1 cases=79 failed=2 expected-failures=2 matches
- verdict: detected

### M-H2 APPLYING 2026-12-25T05:02:25Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected 61353016abd64955360e4e9e3e8510c8b6405f55
- expected failing set (1): seedRowWithoutKey_isNotAShortRead
- restored: 2026-12-25T05:03:23Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: seedRowWithoutKey_isNotAShortRead
- RESULT run=M-H2 cases=79 failed=1 expected-failures=1 matches
- verdict: detected

### M-H3 APPLYING 2026-12-25T05:03:30Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected 5d853830e1c1941426d0dc0239c5ddb6068bcfc9
- expected failing set (1): shortNewest_skip
- restored: 2026-12-25T05:04:23Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: shortNewest_skip
- RESULT run=M-H3 cases=79 failed=1 expected-failures=1 matches
- verdict: detected

### M-H4 APPLYING 2026-12-25T05:04:31Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected a1042fc202090b9def45d45b381bc08e56749bb6
- expected failing set (1): shortWindow_firstPass
- restored: 2026-12-25T05:05:24Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: shortWindow_firstPass
- RESULT run=M-H4 cases=79 failed=1 expected-failures=1 matches
- verdict: detected

### M-H5 APPLYING 2026-12-25T05:05:31Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected 6ae19fc13f4decf2f64fd1622376ca695d07ce2f
- expected failing set (1): shortWindow_secondPass
- restored: 2026-12-25T05:06:24Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: shortWindow_secondPass
- RESULT run=M-H5 cases=79 failed=1 expected-failures=1 matches
- verdict: detected

### M-H6 APPLYING 2026-12-25T05:06:32Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected 23e277597d53d104874a1bbc2030f4c3570020e9
- expected failing set (2): seedReadError_skip_move, seedReadError_upgrade_move
- restored: 2026-12-25T05:07:25Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: seedReadError_skip_move, seedReadError_upgrade_move
- RESULT run=M-H6 cases=79 failed=2 expected-failures=2 matches
- verdict: detected

### M-H7 APPLYING 2026-12-25T05:07:33Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected adb6ac44b406d247e89500fcf9e695001dbc8b88
- expected failing set (2): seedReadError_skip_cell, seedReadError_upgrade_cell
- restored: 2026-12-25T05:08:33Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: seedReadError_skip_cell, seedReadError_upgrade_cell
- RESULT run=M-H7 cases=79 failed=2 expected-failures=2 matches
- verdict: detected

### M-H8 APPLYING 2026-12-25T05:08:41Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected 131605f3886267b27ad41e798b69715a890c1e95
- expected failing set (1): failedSeed_markerWrittenMeanwhile_looksBack
- restored: 2026-12-25T05:09:35Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: failedSeed_markerWrittenMeanwhile_looksBack
- RESULT run=M-H8 cases=79 failed=1 expected-failures=1 matches
- verdict: detected

### M-H9 APPLYING 2026-12-25T05:09:43Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected a6ab0a3ef8def0eadf380e898e6bb17ac550510f
- expected failing set (3): firstRun_limitOne_rejectedRowFirst_laterSmsUploaded, firstRun_limitOne_twoRejectedRows_laterSmsUploaded, firstRun_limitTwo_recordedRowsDoNotCount_theOthersDo
- restored: 2026-12-25T05:10:37Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: firstRun_limitOne_rejectedRowFirst_laterSmsUploaded, firstRun_limitOne_twoRejectedRows_laterSmsUploaded, firstRun_limitTwo_recordedRowsDoNotCount_theOthersDo
- RESULT run=M-H9 cases=79 failed=3 expected-failures=3 matches
- verdict: detected

### M-H10 APPLYING 2026-12-25T05:10:44Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected 9bf6e82de0edad39f847987a33e4c74959bb9472
- expected failing set (2): firstRun_rejectedRowIsTriedAgain, groupWidened_recordedSmsBehindTheStop_uploaded
- restored: 2026-12-25T05:11:40Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: firstRun_rejectedRowIsTriedAgain, groupWidened_recordedSmsBehindTheStop_uploaded
- RESULT run=M-H10 cases=79 failed=2 expected-failures=2 matches
- verdict: detected

### M-H11 APPLYING 2026-12-25T05:11:48Z
- file: app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java, blob before 4547002f2df19af6a8ab1ee5d69872e46feeb99e, blob expected 53454a7a7555f60b66dd30d5788dffc252dd13da
- expected failing set (1): firstRunMarker_overlappingRestore
- restored: 2026-12-25T05:12:45Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: firstRunMarker_overlappingRestore
- RESULT run=M-H11 cases=79 failed=1 expected-failures=1 matches
- verdict: detected

### M-H12 APPLYING 2026-12-25T05:12:53Z
- file: app/src/main/java/com/zegoggles/smssync/mail/MessageConverter.java, blob before 0458602b33f1ff87195db24a2852bd9a969fb110, blob expected e68fece97c7fc3c0c20dcad012593f8c4b2d3387
- expected failing set (2): converter_realBinaryAddress, converter_realBinaryBody
- restored: 2026-12-25T05:13:49Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: converter_realBinaryAddress, converter_realBinaryBody
- RESULT run=M-H12 cases=79 failed=2 expected-failures=2 matches
- verdict: detected

### M-H13 APPLYING 2026-12-25T05:17:04Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected d03cb4502f715da911b4cb56fc0991580316e4c5
- expected failing set (3): forwardQueryThrows_windowCursorClosed, missingPermission_isNotAFailedRead, selectionEndsWithTheFetch_alsoWhenItFails
- restored: 2026-12-25T05:18:01Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: forwardQueryThrows_windowCursorClosed, missingPermission_isNotAFailedRead, selectionEndsWithTheFetch_alsoWhenItFails
- RESULT run=M-H13 cases=79 failed=3 expected-failures=3 matches
- verdict: detected

### M-H14 APPLYING 2026-12-25T05:18:10Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected 2798f70df30ac2f2f5efe1b413a5bcfe90f1aadd
- expected failing set (1): missingPermission_isNotAFailedRead
- restored: 2026-12-25T05:19:05Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: missingPermission_isNotAFailedRead
- RESULT run=M-H14 cases=79 failed=1 expected-failures=1 matches
- verdict: detected

### M-H15 APPLYING 2026-12-25T05:19:13Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected 016f612e6829129f7dbc80c1e79b62137b275d8f
- expected failing set (3): firstRun_limitOne_twoRejectedRows_laterSmsUploaded, firstRun_limitTwo_recordedRowsDoNotCount_theOthersDo, firstRun_rowNotReadable_cursorClosed
- restored: 2026-12-25T05:20:07Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: firstRun_limitOne_twoRejectedRows_laterSmsUploaded, firstRun_limitTwo_recordedRowsDoNotCount_theOthersDo, firstRun_rowNotReadable_cursorClosed
- RESULT run=M-H15 cases=79 failed=3 expected-failures=3 matches
- verdict: detected

### M-H16 APPLYING 2026-12-25T05:20:14Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected b7c5a7f42a023f9c56bfe0be09649e5d9db989d9
- expected failing set (1): failedSeed_skipMeanwhileSetsALaterDate_olderSmsNotUploaded
- restored: 2026-12-25T05:21:08Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: failedSeed_skipMeanwhileSetsALaterDate_olderSmsNotUploaded
- RESULT run=M-H16 cases=79 failed=1 expected-failures=1 matches
- verdict: detected

### M-H17 APPLYING 2026-12-25T05:21:16Z
- file: app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java, blob before 4547002f2df19af6a8ab1ee5d69872e46feeb99e, blob expected 34c1784fdb5130dbaa194fb30fc2c89d782f48a3
- expected failing set (2): firstRunMarker_notBesideAnotherWatermark, firstRunMarker_overlappingRestore
- restored: 2026-12-25T05:22:12Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: firstRunMarker_notBesideAnotherWatermark, firstRunMarker_overlappingRestore
- RESULT run=M-H17 cases=79 failed=2 expected-failures=2 matches
- verdict: detected

### M-H18 APPLYING 2026-12-25T05:22:20Z
- file: app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java, blob before 4547002f2df19af6a8ab1ee5d69872e46feeb99e, blob expected ee6e4af96174bbbfef5c27bb4e2dc5e58ac52296
- expected failing set (1): skipsWrite_waitsForAWriteInProgress
- restored: 2026-12-25T05:23:18Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: skipsWrite_waitsForAWriteInProgress
- RESULT run=M-H18 cases=79 failed=1 expected-failures=1 matches
- verdict: detected

### M-H19 APPLYING 2026-12-25T05:23:26Z
- file: app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java, blob before 4547002f2df19af6a8ab1ee5d69872e46feeb99e, blob expected 21dd91ec1a5697ebf38df8e10140fdcc6cdcf970
- expected failing set (1): endOfAChoice_waitsForAWriteInProgress
- restored: 2026-12-25T05:24:22Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: endOfAChoice_waitsForAWriteInProgress
- RESULT run=M-H19 cases=79 failed=1 expected-failures=1 matches
- verdict: detected

### M-H20 APPLYING 2026-12-25T05:24:30Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected 01ac3152777cf1550e6ae6a5c021d3890825b845
- expected failing set (1): raise_nothingDropped_smsAboveItStillFirst
- restored: 2026-12-25T05:25:36Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: raise_nothingDropped_smsAboveItStillFirst
- RESULT run=M-H20 cases=79 failed=1 expected-failures=1 matches
- verdict: detected

### M-H21 APPLYING 2026-12-25T05:25:47Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected 55bb053a6d2f99b9faf288513dfffdcdfe122bf7
- expected failing set (1): raise_rowRecordedBefore_keepsItsPlaceInTheCount
- restored: 2026-12-25T05:26:53Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: raise_rowRecordedBefore_keepsItsPlaceInTheCount
- RESULT run=M-H21 cases=79 failed=1 expected-failures=1 matches
- verdict: detected

### M-H22 APPLYING 2026-12-25T05:27:00Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupTurn.kt, blob before 0e892529f97c43bb685e2ce7cbae4dd2377151d4, blob expected 4130e5df29e05d7b9e88074346219baca56c50b6
- expected failing set (1): equalDatesSplitByTheLimit_bothUploadedAcrossTwoRuns_neitherTwice
- restored: 2026-12-25T05:28:42Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: equalDatesSplitByTheLimit_bothUploadedAcrossTwoRuns_neitherTwice
- RESULT run=M-H22 cases=1 failed=1 expected-failures=1 matches
- verdict: detected

### M-H23 APPLYING 2026-12-25T05:28:49Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected b8ef410490c56d1bd6efe3291d19879213a93bc0
- expected failing set (1): firstRun_rowNotReadable_cursorClosed
- restored: 2026-12-25T05:29:42Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: firstRun_rowNotReadable_cursorClosed
- RESULT run=M-H23 cases=79 failed=1 expected-failures=1 matches
- verdict: detected

### M-H24 APPLYING 2026-12-25T05:29:49Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected ab6d8f3fd5a56baf13fb9cedd4e476179d364e6e
- expected failing set (5): failedSeed_upgrade_exception, failedSeed_upgrade_noCursor, seedReadError_upgrade_cell, seedReadError_upgrade_move, shortSeed_upgrade
- restored: 2026-12-25T05:30:43Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: failedSeed_upgrade_exception, failedSeed_upgrade_noCursor, seedReadError_upgrade_cell, seedReadError_upgrade_move, shortSeed_upgrade
- RESULT run=M-H24 cases=79 failed=5 expected-failures=5 matches
- verdict: detected

### M-H25 APPLYING 2026-12-25T05:30:51Z
- file: app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java, blob before 4547002f2df19af6a8ab1ee5d69872e46feeb99e, blob expected 4fdb14a81a2f1cfbe0fb06a363c0bb5dc4e4faf0
- expected failing set (2): groupWidened_recordedSmsBehindTheStop_uploaded, groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded
- restored: 2026-12-25T05:32:12Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: groupWidened_recordedSmsBehindTheStop_uploaded, groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded
- RESULT run=M-H25 cases=79 failed=2 expected-failures=2 matches
- verdict: detected

### M-H26 APPLYING 2026-12-25T05:32:20Z
- file: app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java, blob before 4547002f2df19af6a8ab1ee5d69872e46feeb99e, blob expected e88af48e2571de897a0adc596dabadd9110eb9bd
- expected failing set (1): groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded
- restored: 2026-12-25T05:33:39Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded
- RESULT run=M-H26 cases=79 failed=1 expected-failures=1 matches
- verdict: detected

### M-H27 APPLYING 2026-12-25T05:33:47Z
- file: app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java, blob before 4547002f2df19af6a8ab1ee5d69872e46feeb99e, blob expected fe026eb288fe189ee3702e014daa8718212fb8d8
- expected failing set (3): groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded, laterUpload_recordedSmsAboveIt_notLookedAtAgain, restoreBesideTheFirstUpload_onlyTheSmsInFlightUploadedOnceMore
- restored: 2026-12-25T05:34:37Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded, laterUpload_recordedSmsAboveIt_notLookedAtAgain, restoreBesideTheFirstUpload_onlyTheSmsInFlightUploadedOnceMore
- RESULT run=M-H27 cases=13 failed=3 expected-failures=3 DOES NOT MATCH
- verdict: NOT AS PLANNED: row D4

### M-H27 APPLYING 2026-12-25T05:48:39Z (a4)
- file: app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java, blob before 4547002f2df19af6a8ab1ee5d69872e46feeb99e, blob expected fe026eb288fe189ee3702e014daa8718212fb8d8
- expected failing set (3): groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded, laterUpload_recordedSmsAboveIt_notLookedAtAgain, restoreBesideTheFirstUpload_onlyTheSmsInFlightUploadedOnceMore
- restored: 2026-12-25T05:49:07Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded, laterUpload_recordedSmsAboveIt_notLookedAtAgain, restoreBesideTheFirstUpload_onlyTheSmsInFlightUploadedOnceMore
- RESULT run=M-H27 cases=13 failed=3 expected-failures=3 matches
- verdict: detected

### M-H28 APPLYING 2026-12-25T05:49:16Z
- file: app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java, blob before 4547002f2df19af6a8ab1ee5d69872e46feeb99e, blob expected eece14000c0cc33999803dc52f81aa6cc4b9e882
- expected failing set (4): firstRun_limitOne_rejectedRowFirst_laterSmsUploaded, firstRun_limitOne_twoRejectedRows_laterSmsUploaded, firstRun_limitTwo_recordedRowsDoNotCount_theOthersDo, firstRun_withoutALimit_everySmsOnce_rejectedOnesStayRecorded
- restored: 2026-12-25T05:50:43Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: firstRun_limitOne_rejectedRowFirst_laterSmsUploaded, firstRun_limitOne_twoRejectedRows_laterSmsUploaded, firstRun_limitTwo_recordedRowsDoNotCount_theOthersDo, firstRun_withoutALimit_everySmsOnce_rejectedOnesStayRecorded
- RESULT run=M-H28 cases=79 failed=4 expected-failures=4 matches
- verdict: detected

### M-H29 APPLYING 2026-12-25T05:50:50Z
- file: app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java, blob before 4547002f2df19af6a8ab1ee5d69872e46feeb99e, blob expected b3f9615d0dc3c5e0fb3c0b96a3595766fd48cda4
- expected failing set (10): cutOffRestore_restoredSmsUploadedOnceMoreAtMost, firstRun_limitOne_rejectedRowFirst_laterSmsUploaded, firstRun_limitOne_twoRejectedRows_laterSmsUploaded, firstRun_limitTwo_recordedRowsDoNotCount_theOthersDo, firstRun_rejectedRowIsTriedAgain, firstRun_withoutALimit_everySmsOnce_rejectedOnesStayRecorded, groupWidened_recordedSmsBehindTheStop_uploaded, groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded, laterUpload_recordedSmsAboveIt_notLookedAtAgain, restoreBesideTheFirstUpload_onlyTheSmsInFlightUploadedOnceMore
- restored: 2026-12-25T05:51:56Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: cutOffRestore_restoredSmsUploadedOnceMoreAtMost, firstRun_limitOne_rejectedRowFirst_laterSmsUploaded, firstRun_limitOne_twoRejectedRows_laterSmsUploaded, firstRun_limitTwo_recordedRowsDoNotCount_theOthersDo, firstRun_rejectedRowIsTriedAgain, firstRun_withoutALimit_everySmsOnce_rejectedOnesStayRecorded, groupWidened_recordedSmsBehindTheStop_uploaded, groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded, laterUpload_recordedSmsAboveIt_notLookedAtAgain, restoreBesideTheFirstUpload_onlyTheSmsInFlightUploadedOnceMore
- RESULT run=M-H29 cases=13 failed=10 expected-failures=10 matches
- verdict: detected

### M-F1 APPLYING 2026-12-25T05:52:02Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected e234088532946cdb55ca8a992d69b35713da47c9
- expected failing set (6): failedSeed_skipMeanwhileSetsALaterDate_olderSmsNotUploaded, failedSeed_upgrade_exception, failedSeed_upgrade_noCursor, seedReadError_upgrade_cell, seedReadError_upgrade_move, shortSeed_upgrade
- restored: 2026-12-25T05:53:01Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: failedSeed_skipMeanwhileSetsALaterDate_olderSmsNotUploaded, failedSeed_upgrade_exception, failedSeed_upgrade_noCursor, seedReadError_upgrade_cell, seedReadError_upgrade_move, shortSeed_upgrade
- RESULT run=M-F1 cases=79 failed=6 expected-failures=6 matches
- verdict: detected

### M-F2 APPLYING 2026-12-25T05:53:08Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected 456ce59bd31ea9711e9d1fdcf7456cbdb61b0388
- expected failing set (2): failedSeed_skip_exception, failedSeed_skip_noCursor
- restored: 2026-12-25T05:54:04Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: failedSeed_skip_exception, failedSeed_skip_noCursor
- RESULT run=M-F2 cases=79 failed=2 expected-failures=2 matches
- verdict: detected

### M-F4 APPLYING 2026-12-25T05:54:12Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected 3475ed52ad5e396aedb61fd904dbe0e8a3d2e18f
- expected failing set (2): emptyPhone_skip, shortNewest_skip
- restored: 2026-12-25T05:55:06Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: emptyPhone_skip, shortNewest_skip
- RESULT run=M-F4 cases=79 failed=2 expected-failures=2 matches
- verdict: detected

### M-F5 APPLYING 2026-12-25T05:55:13Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected 64225f072b2a40160a8f387cef6715f506f54ee5
- expected failing set (2): failedWindow_nothingPassedOver_exception, failedWindow_nothingPassedOver_noCursor
- restored: 2026-12-25T05:56:16Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: failedWindow_nothingPassedOver_exception, failedWindow_nothingPassedOver_noCursor
- RESULT run=M-F5 cases=79 failed=2 expected-failures=2 matches
- verdict: detected

### M-F8 APPLYING 2026-12-25T05:56:24Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected 34c14051f36b8351f8bcca316f696e66f1f7da67
- expected failing set (6): forwardQueryThrows_windowCursorClosed, lateException_forward, lateException_window, shortWindow_firstPass, shortWindow_secondPass, windowReadError_firstPass_failsTheFetch_cursorClosed
- restored: 2026-12-25T05:57:36Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: forwardQueryThrows_windowCursorClosed, lateException_forward, lateException_window, shortWindow_firstPass, shortWindow_secondPass, windowReadError_firstPass_failsTheFetch_cursorClosed
- RESULT run=M-F8 cases=79 failed=6 expected-failures=6 matches
- verdict: detected

### M-F9 APPLYING 2026-12-25T05:57:43Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected 84b84fd58362f442ca34a941a3f432906699991f
- expected failing set (3): lateException_forward, lateException_window, shortWindow_secondPass
- restored: 2026-12-25T05:58:37Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: lateException_forward, lateException_window, shortWindow_secondPass
- RESULT run=M-F9 cases=79 failed=3 expected-failures=3 matches
- verdict: detected

### M-F12 APPLYING 2026-12-25T05:58:43Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected 5584131b28dc683bd46506008113d5f2f32b6cd9
- expected failing set (5): failedSeed_markerWrittenMeanwhile_looksBack, failedSeed_upgrade_restoredSmsAboveTheWatermark_notUploaded, seedReadError_upgrade_cell, seedReadError_upgrade_move, shortSeed_upgrade
- restored: 2026-12-25T05:59:40Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: failedSeed_markerWrittenMeanwhile_looksBack, failedSeed_upgrade_restoredSmsAboveTheWatermark_notUploaded, seedReadError_upgrade_cell, seedReadError_upgrade_move, shortSeed_upgrade
- RESULT run=M-F12 cases=79 failed=5 expected-failures=5 matches
- verdict: detected

### M-G3 APPLYING 2026-12-25T05:59:46Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected 78b26f36a1f84ed5b1baf809170b249fcc7358f4
- expected failing set (12): everyWayIntoTheRecord_isHeard, otherBackupsUploadAndPrune_newSmsUploaded, overlap_restoreRaisesTheWatermarkAndPrunesInsideABackup_everyRowUploadedOnce, resetBetweenTheQueries, resetBetweenWatermarkAndRecord, resetDuringTheForwardQuery, restorePrunes_betweenWatermarkAndRecord_lateSmsUploaded, restorePrunes_duringForwardQuery_lateSmsUploaded, restorePrunes_duringWindowQuery_lateSmsUploaded, restoredRowPrunedAtOnce_newSmsUploaded, twoBackupsChooseAtOnce_bothHear, upgradeSeeding_restorePrunesDuringTheSeedQuery_nothingUploaded
- restored: 2026-12-25T06:00:43Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: everyWayIntoTheRecord_isHeard, otherBackupsUploadAndPrune_newSmsUploaded, overlap_restoreRaisesTheWatermarkAndPrunesInsideABackup_everyRowUploadedOnce, resetBetweenTheQueries, resetBetweenWatermarkAndRecord, resetDuringTheForwardQuery, restorePrunes_betweenWatermarkAndRecord_lateSmsUploaded, restorePrunes_duringForwardQuery_lateSmsUploaded, restorePrunes_duringWindowQuery_lateSmsUploaded, restoredRowPrunedAtOnce_newSmsUploaded, twoBackupsChooseAtOnce_bothHear, upgradeSeeding_restorePrunesDuringTheSeedQuery_nothingUploaded
- RESULT run=M-G3 cases=79 failed=12 expected-failures=12 matches
- verdict: detected

### M-G17 APPLYING 2026-12-25T06:00:49Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected b8aec7f0c31693d785aaea576fc6a5bcfa500c6c
- expected failing set (1): raiseDuringTheSeedQuery_olderSmsIsNotPassedOver
- restored: 2026-12-25T06:01:53Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: raiseDuringTheSeedQuery_olderSmsIsNotPassedOver
- RESULT run=M-G17 cases=79 failed=1 expected-failures=1 matches
- verdict: detected

### M-G19 APPLYING 2026-12-25T06:02:07Z
- file: app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java, blob before e8e8585eb355dd40b767cd14ccbc59b6f63173c5, blob expected 5bc7fb6a74d88992880b6367343cc298e44e8ba3
- expected failing set (3): forwardQueryThrows_windowCursorClosed, shortWindow_firstPass, windowReadError_firstPass_failsTheFetch_cursorClosed
- restored: 2026-12-25T06:03:04Z, every blob is the fixed one, git status names the 5 changed files and no other
- failed: forwardQueryThrows_windowCursorClosed, shortWindow_firstPass, windowReadError_firstPass_failsTheFetch_cursorClosed
- RESULT run=M-G19 cases=79 failed=3 expected-failures=3 matches
- verdict: detected

