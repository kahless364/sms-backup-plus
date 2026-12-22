---
artifact_type: qa-results
story_id: "U-070"
verdict: "PASS"
agent: "QA Analyst"
timestamp: "2026-12-22T21:32:40Z"
ac_total: 27
ac_passed: 27
ac_failed: 0
tests_run: 821
tests_passed: 819
---

# QA Validation: U-070

Verdict: PASS

Subject: commit `20035bfb`; start commit `fd70325a`. All 27 acceptance criteria and IC-1 to IC-3 are met. IC-4 is optional and was not run. Six low-severity findings are open; none makes a criterion unmet. Two runtime claims stay **UNVERIFIED** (findings F-1 and F-2). F-1 also shows, from the code, that one of them ("never a loss" when backups overlap) is too strong as worded.

Everything here was checked with unit tests, a provider double and code reading. Nothing was run on a device or on Android 17.

Short names used below: `BIF` = `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java`, `BQB` = `.../service/BackupQueryBuilder.java`, `BW` = `.../service/BackupWorker.kt`, `RW` = `.../service/RestoreWorker.kt`, `LVC` = `.../service/LateVisibleSmsCursor.java`, `DTP` = `.../preferences/DataTypePreferences.java`, `SBW` = `.../preferences/SmsBackupWindow.java`. Tests: `LB` = `app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsBackupTest.kt`, `LS` = `.../service/LateVisibleSmsSkipResetRestoreTest.kt`, `LR` = `.../service/LateVisibleSmsRegressionTest.kt`, `SZ` = `.../service/SmsBackupRecordSizeTest.kt`, `QW` = `.../service/BackupQueryBuilderWindowTest.kt`, `WT` = `.../preferences/SmsBackupWindowTest.kt`. Every test cited passed in the gate run of record.

## Test Results

### Gate run of record

| Item | Result |
|------|--------|
| Before the run | `git status --short -- app README.md gradle` empty; HEAD `20035bfb`; `MSYS_NO_PATHCONV` count 0; `app/build/test-results` deleted |
| Command | `./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport` |
| Start, end | 2026-12-22 15:23:34 to 15:32:26 local time (UTC-6). One run, moved to the background by the tool, completion notice awaited |
| Result | `BUILD SUCCESSFUL in 8m 48s`, `exit=0`, `154 actionable tasks: 6 executed, 148 up-to-date` |
| Tasks | `assembleDebug` UP-TO-DATE; test, coverage verification, coverage report and `assembleRelease` listed as run |
| Dependency verification | No failure |
| JUnit XML | 87 files, **821 tests, 0 failures, 0 errors, 2 skipped** (expected values) |
| Skipped | `AppTest.shouldGetVersionName` and `AuthPreferencesTest.u012_robolectricSmoke_encryptedPrefsSecretStore_migrateFromPlaintext`; both were already ignored at the start commit |
| JaCoCo LINE | `service` 1024/1174 = **87.2 %** (floor 70 %, `app/build.gradle:363`); `preferences` 446/545 = **81.8 %** (floor 65 %, `app/build.gradle:517`) |
| After the run | The same status command is empty. HEAD had moved to `e28d83f9`, which adds only the BUG-030 story file |

No other Gradle command was run.

### Counts (count rule)

| Commit | `@Test` count |
|--------|---------------|
| `fd70325a` | 771 |
| `20035bfb` | 821 (+50) |

### The 50 new cases (all PASS, from the XML)

- `LateVisibleSmsRegressionTest` (3): `ac1_lateVisibleSms_isUploadedOnceByTheNextBackup`, `ac1_lateVisibleSms_afterBackupsInBetween_isUploadedOnce`, `ac6_inOrderSequence_isTheStartCommitSequence`
- `LateVisibleSmsBackupTest` (26): `ac2a_limitN_nPlusOneLate_firstRunUploadsN_nextRunUploadsTheLast`, `ac2b_lateRowsCountAgainstTheLimit_mmsBudgetReducedByExactlyThatNumber`, `ac2c_alreadyBackedUpWindowRows_areNotCountedAgainstTheLimit`, `ac3_lateDraftAndOutOfGroupNotUploaded_inGroupUploaded_windowCarriesTheSameClauses`, `ac5_lateRowAtWMinus1msBelowTheWatermark_isUploaded`, `ac5_rowExactlyWBelowTheWatermark_isNotReturnedByTheProvider`, `ac7_runsWithALateRow_noRowIdentityOrTripleTwice`, `ac8_rowWhoseTypeChangesFromOutboxToSent_isNotAppendedAgain`, `ac9_openFolderFails_nothingSaved_rowsUploadedByTheNextBackup`, `ac9_appendFails_nothingSaved_rowsUploadedByTheNextBackup`, `ac9_loginFails_nothingSaved_rowsUploadedByTheNextBackup`, `ac9_cancelledDuringTheAppend_nothingSaved_rowsUploadedByTheNextBackup`, `ac10_deathAfterTheServerConfirmed_onlyThatMessageTwice_oneCommitPerRowCarriesBoth`, `ac11_backupOfOnlyAnOlderLateRow_neverLowersTheWatermark`, `ac11_confirmedDateMinusOne_leavesTheWatermarkUnchanged`, `ac15_firstRun_sendsOnlyTodaysQuery_andUploadsEverySmsOnce`, `ac15_recordOnlyWritesKeepTheFirstRun_emptyFirstRunWritesTheSentinel`, `ac16_upgrade_firstBackupUploadsExactlyTheForwardRows_laterLateRowUploaded`, `ac18_mmsAndCallLog_keepTodaysQueries_noWindowQuery_lateRowsNotSelected`, `ac18_mmsWatermark_isWrittenAsToday_inSecondsAndOutright`, `ac19_onlyRowsWithinWAreReturned_oneExtraQuery_noExtraServerCall`, `ac20_pruning_entryWMinus1msBelowKeptAndSuppresses_entryExactlyWBelowRemoved`, `ac21_rowsTheConverterRejects_recordedAsExamined_lateSmsNotStarved_noLogin`, `ac22_logLinesCarryCountsOnly_noAddressOrBodyAnywhere`, `ic2_xoauthRetryPath_alsoRunsTheLookBack`, `race_restoreRecordsAndInsertsWhileTheQueriesRun_restoredRowsNotUploaded`
- `LateVisibleSmsSkipResetRestoreTest` (11): `ac11_skip_stillSetsTheWatermarkOutright`, `ac12a_skip_everySmsVisibleAtSkip_isNeverUploaded`, `ac12b_skip_smsHiddenAtSkipAndReleasedWithinW_isUploadedOnce`, `ac12_skipWithoutSms_leavesTheSmsWatermarkAndRecordUntouched`, `ac13_reset_backupThenUploadsEveryVisibleSmsOnce_withTheLimit`, `ac13_reset_thenSkip_nothingVisibleIsUploaded`, `ac14a_restoreFromTheServer_laterBackupUploadsNoneOfTheRestoredSms`, `ac14b_deathAfterTheInsertBeforeTheWatermarkIsRaised_rowNotUploaded`, `ac14c_lateRowBeforeARestoreThatRaisesTheWatermark_isUploaded`, `ac17_androidBackupToAnotherPhone_firstBackupThereUploadsNothingAlreadyBackedUp`, `ac17_androidBackupToAnotherPhone_smsTheOldPhoneNeverUploaded_isUploaded`
- `SmsBackupWindowTest` (6): `ac4_lookBackIsSixHours`, `entry_isTheDateAndAStableDigest_ofLengthPrefixedFields`, `record_roundTrips_prunesAtOrBelowWatermarkMinusW_countsEntriesAbove`, `afterAppend_sms_maxOfStoredAndConfirmed_oneCommit_markerOnlyWhenSafe`, `clearLastSyncData_removesTheRecordAndTheMarker`, `recordRestoredSms_recordsOnlyRowsTheWindowCanReach`
- `BackupQueryBuilderWindowTest` (3): `windowQuery_selectsWBelowTheWatermark_draftsExcluded_sortedByDate_noLimit`, `windowQuery_carriesTheForwardQuerysContactGroupClause`, `seedQuery_sameBounds_noGroupClause_keyColumnsOnly`
- `SmsBackupRecordSizeTest` (1): `ac20_twoHundredBackupsOfFifty_recordAfterThe200thNoLargerThanAfterThe2nd` (281.3 s)

## Acceptance Criteria Results

| AC | Status | Evidence checked |
|----|--------|------------------|
| AC-1 | PASS | Look-back at `BIF:85-114`. Tests `LR:42`, `LR:58`. Red on the start commit: `evidence/I1-red-message.txt` shows `[date > 2000 AND type <> 3] ... returned=[]` and A missing. Not ignored |
| AC-2 | PASS | Budget at `BIF:91-97`, `:112`, `:126-127`; shared budget in `BulkFetcher.java:19-36` (unchanged). (a) `LB:67`, (b) `LB:79`, (c) `LB:97`, order asserted. (b) asserts the MMS query; the call-log budget follows from the same unchanged loop, by reading. The exception when another run prunes between the two record reads is the accepted limitation |
| AC-3 | PASS | Window query at `BQB:188-199` carries the draft exclusion and the group clause; `LB:118` and `QW:35` assert both texts |
| AC-4 | PASS | One definition, `SBW:50` (my own `git grep` on the commit). The comment above it has the derivation, the watermark reasoning, Run T and the change-record rule. Readers: `BQB:217-223`, `SBW:166-172`. Test `WT:34` |
| AC-5 | PASS | `LB:145` (W minus 1 ms uploaded), `LB:153` (exactly W not returned) |
| AC-6 | PASS | The literal in `LR:80` was captured on the start commit (`evidence/I1-ac6-capture.txt`) and passed there (`I1-start-confirm.txt`). It passes unchanged now. Forward cursor returned as it is: `BIF:132-136`. The seam signature is unchanged (`BW:417-422`). `BackupQueryBuilderTest` 8, `BackupWorkerWatermarkTest` 6 and `BackupWorkerIntegrationTest` 8 pass, unedited |
| AC-7 | PASS | `LB:165`: four runs; no row id, `Message-ID` or triple twice; the first row lies within W below the watermark |
| AC-8 | PASS | The key has no type (`SBW:82-93`, `:136-140`); `LB:183` |
| AC-9 | PASS | The write comes after `openFolder` and `appendMessages` (`BW:429-438`). `LB:207`, `:212`, `:217`, `:222` check watermark, record and the next upload. Cancellation is a thrown `CancellationException`, not a cancelled job |
| AC-10 | PASS | One commit carries both values (`DTP:111-128`). `LB:234` (only the in-flight message twice, one commit, no `apply()`) and `WT:78`. The process death is simulated by an exception. All-or-nothing under a real kill rests on the platform and is **UNVERIFIED** (F-2); the story declares this under "Limits of the evidence" |
| AC-11 | PASS | `DTP:113` takes the maximum, for SMS only (`DTP:108-110`). `LB:265`, `LB:274`, `LS:100`. `AdvancedSettings.java:230` and `StatusPreference.java:370` are not in the diff |
| AC-12 | PASS | `BW:209-219`, `BIF:150-159`. `LS:59` (a), `LS:75` (b), `LS:87` (types without SMS); the transport throws on any call |
| AC-13 | PASS | `DTP:225-237` clears record and marker; callers `MainSettings.java:82`, `:94`. `LS:115`, `LS:132`, `WT:98` |
| AC-14 | PASS | Write-ahead call at `RW:464`, before the insert at `RW:465`. `LS:165` (a), `LS:181` (b), `LS:197` (c), `LB:514` (restore during the queries). (d) The diff of `RW` is the four added lines only; restore tests 11, 18 and 13 pass, unedited |
| AC-15 | PASS | No look-back at or below 0 (`BIF:52`). Sentinel unchanged (`BW:265-268`). `Preferences.java:220-227` reads only the watermark keys. `LB:288`, `LB:305` |
| AC-16 | PASS | Seeding at `BIF:73-81`, `DTP:154-164`. `LB:326` asserts the exact rows. The log states how an empty record is treated. Failure case in F-3 |
| AC-17 | PASS | `LS:277`, `LS:285`; the helper parses `backup_descriptor.xml`. The record is in the default preferences file, which the descriptor does not exclude |
| AC-18 | PASS | `BQB` has two hunks only, `@@ -13,0 +14 @@` and `@@ -163,0 +165,59 @@`, so old lines 118-147 are untouched. `LB:344`, `LB:365` |
| AC-19 | PASS | `LB:390`: no row W or more below is returned; 3 queries on the upgrade run, 2 on later runs; calls `checkSettings, openFolder, appendMessages, closeFolders`; an idle run makes none. `LR:80` compares the call list with the start commit's |
| AC-20 | PASS | `SZ:21`: 200 backups of 50 SMS, **PASS in 281.3 s**; 50 entries after the 2nd run, count and length no larger after the 200th, 10,000 appends without a duplicate. Boundary: `LB:420`, `WT:60`. No count cap (`SBW:166-172`). Expected size is stated in the story and the log |
| AC-21 | PASS | `BW:364-368`, `DTP:136-147`; `LB:438` |
| AC-22 | PASS | Log lines at `BIF:79`, `:116-119`, `:156` carry counts only. `LB:458` checks log lines at DEBUG and above, exception messages and every preference value; entries match date plus 16 hex characters. Scope as ruled |
| AC-23 | PASS | The two deliberate changes: `LS:75`, `LS:181`. No existing test file edited; all named classes pass. The log names the ruled differences. Two unlikely failure cases are in F-3 and F-4 |
| AC-24 | PASS | See "Mutation evidence" below |
| AC-25 | PASS | `git log fd70325a..20035bfb -- gradle/verification-metadata.xml` lists only `6739a619`; `20035bfb` touches nothing under `gradle/`. No change to the manifest, build files, `settings.gradle`, `app/lint-baseline.xml` or `k9mail-vendored/`; no new library import. `MailTransport.java:74-77`: only Javadoc lines changed. The class hash is `f2e34262...3a9` in debug and release, equal to the recorded start value |
| AC-26 | PASS | `README.md:280-284` has the requirement's sentence word for word; `README.md:87-90` has the Skip sentence. The Reset answer and the "Package file was not signed" answer are unchanged and still true. Javadoc corrected at `MailTransport.java:74-77` |
| AC-27 | PASS | Gate and counts above; `toolchainVersion=25` in `gradle/gradle-daemon-jvm.properties`. Start gate: `evidence/I0-gates.txt`, exit 0, 771 tests, 2 skipped. `app/build.gradle` unchanged; no new `@Ignore` or `Assume` |
| IC-1 | PASS | I re-ran the search on the commit. Every hit is in the log's account: reads at `BIF:51`, `BQB:113`, `:120`, `:145`; writes at `BW:213`, `:266-267`, `:438`, `RW:471`, `DTP:123`, `:177`; clear at `DTP:225`; first-run check at `Preferences.java:222`; two display lines |
| IC-2 | PASS | See "Integration Path Verification" |
| IC-3 | PASS | No signature or constructor changed. Null builder preferences are handled at `BIF:48-49`; `BackupItemsFetcherTest` 7 of 7, unedited |
| IC-4 | NOT APPLICABLE | Optional; run by the orchestrator if at all; not run at the time of this report |

### Mutation evidence (AC-24)

I parsed the 37 `*-cases.txt` files against the test names in the commit, instead of relying on the log's summary.

- Every one of the 37 runs (26 ids) has at least one failing new test. Every one of the 50 new tests fails under at least one mutation.
- The number of failing tests in each run equals the number in the log, including the corrected sets of M-L8 (a), 6 tests, and M-L4 (a), 9 tests.
- The seven production blobs in the commit equal the seven blobs recorded in the mutation log, so the mutated code is the committed code. Six of the seven test files equal the plan's text. The seventh, `LR`, differs from it: it holds the captured literal and the logged line-break escape.
- **M-L23:** `BackupQueryBuilderWindowTest` did not run, because Robolectric could not create its download lock file. The rule is still met without its three cases in that run. M-L23 is detected by `LS:100`, which failed on its own assertion (expected 1700000000000, was 1700018000000). The three missing tests fail in other runs (M-L2, M-L3, M-L4, M-L9). M-L23 is the only mutation that `LS:100` fails under, so that result matters, and it is a genuine assertion failure.
- `LB:207` and `LB:217` (folder open fails, login fails) fail under mutations, but not through their "nothing saved" assertions. The log discloses this. The code order at `BW:429-438` settles the point.

## Integration Path Verification

| Component | Entry point | Call path | Verified |
|-----------|-------------|-----------|----------|
| Look-back, `LVC` | `BackupWorker.doWork` | `BW:258` -> `BulkFetcher.fetch` -> `BIF:45` -> `BIF:53` -> `BQB:188` -> `LVC.of` at `BIF:137` | yes (`LR`, `LB`) |
| Look-back on the XOAuth2 retry | `BackupWorker.doWork` | `handleAuthError` -> `BW:473` -> the same fetch | yes (`LB:487`, two window queries) |
| Upgrade seeding | `BackupWorker.doWork` | `BIF:73-81` -> `BQB:206` -> `DTP:154` | yes (`LB:326`) |
| Skip seeding | `doWork` with type SKIP | `executeSkip` -> `BW:211` -> `BIF:150` -> `DTP:171` | yes (`LS:59`) |
| Watermark and record write | Backup loop | `appendBatchAndUpdateWatermark` -> `BW:438` -> `DTP:106` | yes (`LB:234`) |
| Examined rows | Backup loop | `BW:367` -> `DTP:136` | yes (`LB:438`) |
| Restore write-ahead | `RestoreWorker.doWork` | `insertSmsValues` -> `RW:464` -> `DTP:191` | yes (`LS:165`) |
| Reset, account removal | `MainSettings.java:94`, `:82` | `clearLastSyncData` -> `DTP:225` | yes (callers by reading; `LS:115` from `clearLastSyncData`) |

`BulkFetcher(` occurs at two call sites, `BW:258` and `BW:473`, as before.

## Behavioral Contract Verification

| Contract | Clause | Implementation | Match |
|----------|--------|----------------|-------|
| CNTR-MODERNIZATION-007 (mail port) | No signature change; only the existing calls used | `BW:429-430`; Javadoc-only change at `MailTransport.java:74-77` | yes |
| CNTR-MODERNIZATION-004 (scheduler, INV-4) | Enqueue path and debounce unchanged | No scheduler, receiver or trigger file in the diff | yes |
| Append, then save (BUG-010) | Nothing saved before the server confirms | `BW:429-438` | yes |
| `setMaxSyncedDate`, `getMaxSyncedDate` | Same meaning; MMS in seconds | `DTP:66-77` unchanged; `DTP:108-110` | yes |
| `clearLastSyncData` | Also clears record and marker | `DTP:225-237` | yes |
| `getItemsForDataType` | Same result for MMS, call log, first run and in-order SMS | `BIF:47-57`, `:132-136` | yes |
| Restore | Duplicate check, raise and checkpoint order unchanged | `RW:456-479`; one call added at `:464` | yes |

## Requirement Scope Coverage

| Requirement | Scope item | Covered | Evidence |
|-------------|------------|---------|----------|
| REQ-MODERNIZATION-020 | AC-1 to AC-6, completeness | yes | `LR:42`, `LB:67`, `LB:118`, `SBW:50`, `LB:145`, `README.md:280-284`, `LR:80` |
| REQ-MODERNIZATION-020 | AC-7 to AC-11, no duplicate, no false "backed up" | yes | `LB:165`, `LB:183`, `LB:207-222`, `LB:234` |
| REQ-MODERNIZATION-020 | AC-12, watermark | yes | `LB:265` |
| REQ-MODERNIZATION-020 | AC-13 to AC-19, Skip, Reset, restore, first run, upgrade, new phone | yes | `LS:59`, `LS:75`, `LS:115`, `LS:165-197`, `LB:288`, `LB:326`, `LS:277`, `LS:285` |
| REQ-MODERNIZATION-020 | AC-20 to AC-24, MMS and call log, cost, size, in-order | yes | `LB:344`, `LB:390`, `LB:97`, `SZ:21`, `LR:80` |
| REQ-MODERNIZATION-020 | AC-25, device check of the fixed build | Not this story's | Tracked in the story ("Not this story's"); belongs to the targetSdk 37 story. BUG-021 stays open for it |
| REQ-MODERNIZATION-017 | Constraint "Behavior preserved" | yes | AC-23 above |
| REQ-MODERNIZATION-015 | AC-13, count rule | yes | Counts above |
| DES-MODERNIZATION-014 | D14 and S5: 6-hour look-back, fix lands before the targetSdk change | yes | `SBW:50`; I read the parts of the design that concern BUG-021, not the whole document |

## Regression Results

- `git show --stat 20035bfb -- app README.md`: the sixteen expected files and no other.
- `git diff --name-status fd70325a 20035bfb -- app/src/test`: seven additions, no edit, no deletion.
- `app/build.gradle` and `AndroidManifest.xml` are unchanged since `fd70325a`.
- All fourteen existing test classes the plan pins pass (152 cases). The full suite has 0 failures.
- BUG-024, BUG-025, BUG-026, BUG-027, BUG-029 and BUG-030 are known, are not this story's defects and did not count against it.

## The Two Runtime Claims Marked Unverified

| Claim | Criteria that depend on it | Committed test | Effect on this verdict |
|-------|----------------------------|----------------|------------------------|
| Overlapping backups, or a backup and a pruning restore: no loss, at most one duplicate per row | None. AC-7 is about consecutive backups. AC-14 needs the restored rows to stay out, and a restore running during a backup's queries is covered by `LB:514` | None for two backups, and none for pruning by a restore | **UNVERIFIED.** The criteria are met without it. Finding F-1 |
| The preferences write is all-or-nothing if the process is killed during it | AC-10, its consequence "no crash can leave the watermark advanced and the record behind" | Only that both values are in one `commit()` (`LB:234`, `WT:78`) | **UNVERIFIED.** The part of AC-10 the code controls is met and tested. The rest is platform behaviour, which the story declares as not tested. Finding F-2 |

The developer's reason for leaving the first claim untested is process, not feasibility: the log itself says a narrower test looks feasible. That would fail a criterion that depended on the claim; none does. The reason for the second is specific: it needs a kill inside the file write on a device or emulator.

## Findings

| Id | Severity | Finding | What would settle it |
|----|----------|---------|----------------------|
| F-1 | Low | **Overlapping backups are untested, and "never a loss" is not strictly true.** On the first run after an upgrade, `BIF:73-81` checks the marker, queries and then writes, without holding the lock across the three steps. If two backups overlap there, an SMS released after the first one's window query and before the second one's seed query is recorded as backed up although neither uploads it. Found by reading, not reproduced. It can happen only while the marker is absent, in a very short interval | A test using the provider double's query hook. To close it, re-check the marker under the lock before adding the seed. At minimum, correct the wording of the claim |
| F-2 | Low | Atomicity of `commit()` under a process kill is not verified on any platform level the app runs on | A kill test on a device or emulator, or a recorded reading of the platform code for API 36 and 37 |
| F-3 | Low | **A failed seed query is treated as an empty phone.** `performQuery` turns a null cursor or an `SQLiteException` into an empty cursor (`BIF:213-219`). The upgrade path then writes the marker with no entries (`BIF:77-78`), and Skip does the same (`BIF:152-155`). A later backup would upload up to six hours of SMS again. Duplicates only, once. Found by reading, not reproduced | Do not write the marker when the seed query fails; add a test with a provider that returns null for the seed query |
| F-4 | Low | **A binary value in an SMS address or body could stop SMS backups.** `MessageConverter.java:230-233` catches the `SQLiteException` that such a column raises and uploads "[BLOB]". The new key calculation reads the same column without that catch (`SBW:112`, called at `BIF:91`). Once such a row is inside the window, every fetch would throw, the watermark could not advance, and backups would fail until the row is removed or the app is reset. Such rows should be very rare. Found by reading, not reproduced | Handle the exception in the key calculation the way the converter does; add a test whose cursor throws |
| F-5 | Low | The debug line at `BW:439` says "watermark advanced for SMS to" the confirmed date. For a late SMS the watermark does not move, so the line is wrong. DES-MODERNIZATION-014 D14 reads this line in its device procedure | Log the stored watermark, or reword the line; tell the owner of the D14 procedure |
| F-6 | Low | Record keeping: in `evidence/mutation-log.md`, M-L1 has the same time (17:21Z) for "applying" and "restored", although its run took 2 min 31 s. The result is not in doubt: its case file shows 23 failures and the next entry starts at 17:23Z | A correction note in the log |

F-3 and F-4 are the two worth fixing first. Both are small changes in this story's new code, and F-4 would have the worst effect if it happened. Neither is a named criterion or a case the story asks to be tested, so they do not change the verdict.

Accepted and not a finding: the SMS taken in one run can exceed the per-run limit when another run prunes the record between the two reads (orchestrator's ruling).

## Phase Completion Report
---
story_id: "U-070"
phase: "validation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-024/U-070/qa-results.md"
story_status: "review"
current_build_phase: "null"
ac_passed: 27
ac_total: 27
errors: []
notes: "IC-1 to IC-3 pass; IC-4 optional, not run. Six low findings (F-1 to F-6). Two runtime claims remain UNVERIFIED (F-1, F-2). BUG-021 moves to review, not closed."
---
