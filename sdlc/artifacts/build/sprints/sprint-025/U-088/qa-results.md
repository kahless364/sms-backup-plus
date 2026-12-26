---
artifact_type: qa-results
story_id: "U-088"
verdict: "PASS"
agent: "QA Analyst"
timestamp: "2026-12-26T12:59:00Z"
ac_total: 18      # AC-1 to AC-12, IC-1 to IC-6
ac_passed: 18     # 8 met without a ruling's reading; 10 met by a ruling's reading, on the working tree, or as far as due; see "How I counted"
ac_failed: 0
tests_run: 1164   # QA's own gate run; the test task was executed (not up to date); the result files were written by that run
tests_passed: 1162   # 0 failures, 0 errors, 2 skipped, as at the start
---

# QA Validation: U-088

## Verdict: PASS

No criterion is unmet. Eight of the eighteen are met as they are written. Ten are met only with a reading that a ruling of the orchestrator records, or on the working tree in place of a commit that does not exist yet, or as far as they are due before the close; the table names the ruling for each, and this record does not report any of those ten as simply met.

**What this PASS does not say** (in full under "Shown by Nothing"): no refusal by a real mail server was seen by anybody, on a device or off it. Every test of the story runs in a unit-test process on desktop Java, against a scripted server on the loopback address without encryption, or against a transport double. The filter of the server's text has never run on Android's runtime. The device check shows an ordinary backup and three cancelled runs; it shows nothing of a refusal and says so. The product owner has answered none of the working assumptions WA-1 to WA-5 and has not yet said yes to BUG-057's part (ruling 221).

**State validated:** the working tree on `73bce2b8`, uncommitted: 17 changed and 7 new files under `app` and `k9mail-vendored`. The plan's tool (`python -B -I -X utf8 sdlc/artifacts/build/sprints/sprint-025/U-088/evidence/tools/u088.py state final`) printed 24 lines `ok` before my gate run and 24 after it. The code at HEAD is the code at `START` (`git diff 9129eeda 73bce2b8 -- app k9mail-vendored gradle settings.gradle build.gradle`: 0 lines). I wrote this file and `evidence/qa-gate.txt` and nothing else; I staged and committed nothing, ran no injection and no device.

### How I counted

Eighteen criteria. A criterion counts as passed when it is met, or when the part that is not met to the letter is a recorded ruling in the story's notes.

- **Met as written (8):** AC-1, AC-2, AC-3, AC-6, AC-7, IC-1, IC-3, IC-5.
- **Met by a ruling's reading, on the working tree, or as far as due (10):** AC-4 (rulings 223 (1) and (2), 224 (1)), AC-5 (222 (5), 223 (4)), AC-8 (222 (5)), AC-9 (222 (5), 224 (6), 226, 227, 228 (4)), AC-10 (221 (1), 222 (1)), AC-11 (222 (2) and (3); the commands that need the end commit are still to be run), AC-12 (the orchestrator's record; 228 (7)), IC-2 (222 (3)), IC-4 (222 (4); the close-out waits for the close), IC-6 (228 (1)).

A reader who counts only criteria met as written gets eight of eighteen.

## The Gate Run

One run, from the repository root, in a shell without `MSYS_NO_PATHCONV`, in the foreground:

`./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest --rerun :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport`

| What | Result |
|------|--------|
| Gradle | `BUILD SUCCESSFUL in 1m 25s`, `exit=0`; start 12:47:23Z, end 12:48:49Z by the clock. `157 actionable tasks: 4 executed, 153 up-to-date` |
| Which tasks were executed | `:app:testDebugUnitTest`, `:app:lintVitalRelease`, `:app:jacocoTestReport`, `:app:jacocoTestCoverageVerification` (the four `> Task` lines without `UP-TO-DATE`). Compile and assemble tasks were up to date |
| Were the tests executed by this run? | **Yes.** The 118 result files have one modification time, 12:48:45Z, inside the run's window; the suites' own time stamps run from 12:47:39Z to 12:48:40Z. The suites' times add up to 232.7 s (the tests run in several processes) |
| The XML results, counted with a script of my own | `files 118 {'tests': 1164, 'failures': 0, 'errors': 0, 'skipped': 2}` |
| The five new classes | `RefusalTextTest` 10, `RefusedKindsTest` 12, `RefusedBackupResultTest` 20, `RefusedBackupScreenTest` 5, `CancelBeforeUploadTest` 1; each 0 failures, 0 errors, 0 skipped |
| The two skipped | `AppTest.shouldGetVersionName`, `AuthPreferencesTest.u012_robolectricSmoke_encryptedPrefsSecretStore_migrateFromPlaintext`, as at the start |
| `AuthPreferencesTest` (BUG-039, item 11) | 46 tests, 0 failures; no repeat was needed |
| Coverage of my run's report (`jacocoTestReport.xml`, written by this run) | `service` 1603/1761 (158 missed), `mail.transport` 368/410, `activity` 436/1037, `preferences` 508/601, `service.exception` 20/24: the figures of `evidence/I6-gate-coverage.txt` |
| A repository's refusal | none: no line with 403, 429 or "Could not GET" |
| The debug APK | `assembleDebug` was up to date; `sha256sum app/build/outputs/apk/debug/app-debug.apk` gives `61527c9a1223d9c807a5b443693c94c811ac11a08678d18b9aed7277b9f4cd8c`, the hash in `evidence/I6-final.txt` and in `evidence/device-check.txt` |

The run's output is saved through the sanitizer as `sdlc/artifacts/build/sprints/sprint-025/U-088/evidence/qa-gate.txt` (241 lines). It printed JaCoCo's long-standing note that the execution data of `MainActivity` does not match its class file; I did not look into it. The coverage verification passed.

## Acceptance Criteria Results

Paths without a prefix are under `app/src/main/java/com/zegoggles/smssync/`; test paths under `app/src/test/java/com/zegoggles/smssync/`. Test names as the plan has them: K = `RefusedKindsTest`, W = `RefusedBackupResultTest`, X = `RefusalTextTest`, S = `RefusedBackupScreenTest`, C1 = `CancelBeforeUploadTest`. "Red" = `evidence/I1-red.txt` (`RESULT run=RED cases=72 expected-failures=39 matches`).

| AC | Status | Evidence |
|----|--------|----------|
| AC-1 | **Met.** | Code: `service/BackupWorker.kt:438-442` (the one typed catch; `holdBack`, then `continue`), `:415` (the rows of a refused kind are passed over, behind the check of `:409`). Tests, read in their code: (a) `mail/transport/RefusedKindsTest.kt:75`, `:79`, helper `:81-94` (`MANUAL` and `REGULAR`: held `[SMS+0, MMS+120, CALLLOG+300]`, offered `[SMS+0, SMS+1, MMS+120, CALLLOG+300]`, 4 `APPEND`); (b) `:98`; (c) `:111` (guard); (d) `:124`; (e) `:137`. Red: K1 `expected: [SMS+0, MMS+120, CALLLOG+300]`, `but was : [SMS+0]`. Passed in my gate run. In (b) to (d) "no `APPEND` was sent" rests on what the server holds and received: the scripted server accepts every upload that has no script, so a further `APPEND` would have been stored |
| AC-2 | **Met;** two clauses rest on reading. | Tests: the line "what the … backup left" of K1 to K7 (`RefusedKindsTest.kt:90`, `:105`, `:118`, `:131`, `:145`, `:160`); the counts `[1 of 5 SMS, 2 of 3 MMS, 3 of 3 CALLLOG]` (`:92-93`; seen failing under M-36); the calendar `service/RefusedBackupResultTest.kt:329` (W18; M-29: `expected: 0`, `but was : 1`). Code: nothing is written for a refused message (`BackupWorker.kt:438-442` leaves before the seam's write at `:594`); the calendar call stands behind the `continue` (`:445-447`). **By reading only:** "nothing … was converted" (`:415` stands before `convertMessages` at `:418`; no test counts conversions), and the case "only a late SMS" (no test puts a late SMS beside a refusal; the seam `:572-603` is unchanged but for one comment line) |
| AC-3 | **Met.** Row 2 by a new test, not by the existing one with an MMS added: the plan governs (its ledger; AC-10 would not allow the edit). Rows 6 and 7 with a transport double. | Code: only `MessageRefusedException` is caught in the loop (`BackupWorker.kt:438`); every other exception leaves it to the unchanged catches `:329-344`. Rows 1 to 5: `RefusedKindsTest.kt:167`, `:176`, `:186`, `:196`, `:206`. Row 6: `RefusedBackupResultTest.kt:231` (`failure(auth_failed) [SMS, MMS]`). Row 7: `:243` (`cancelled`; the check `BackupWorker.kt:519`). Guards K8a to K8d seen failing under M-4, M-5, M-27; K8e, W12, W13 red and under M-21, M-22, M-28. The refused kind's folder: no `openFolder` or upload for it after `:415` |
| AC-4 | **Met by rulings 223 (1), 223 (2) and 224 (1):** "never returns `Result.success()`" is true of a pass, and a run can succeed in one case (a second pass after a refused XOAUTH2 login); "gone through" has "in a pass that ended without another failure". | Code: `BackupWorker.kt:470-471`, `endRefused` `:518-533` ((a) `:522-525`; `isNew` `:526`; (c) `:527-530`; (b), (b2) `:532` with `service/WorkerRetry.kt:29-36`); marks `:494`, `:504-507`, `:326`, `:647`, read once at `:205`; `preferences/DataTypePreferences.java:332`, `:341`, `:348`, `:391`; Reset and account removal call `clearLastSyncData()` (`activity/fragments/MainSettings.java:82`, `:94`). Tests: (a) W1 `RefusedBackupResultTest.kt:81` (attempts 0, 2, 5; new and known); (b) W2 `:94` (three quiet types, attempts 0 to 3), W5 `:130`; (b2) W3 `:105` (attempts 4 and 64); (c) W4 `:116`; (d) W6 `:142`, W7 `:153`, W20 `:165`, W8 `:181`, W9 `:194`; (e) K7 `RefusedKindsTest.kt:151`; (f) W11 `:217`; (g) W10 `:202`; (h) W15 `:269`, W16 `:280`, K8a, K8e. Each seen failing (see "The Injection Protocol"). **By reading only:** "It outlives the process" (`commit()` into the settings file that holds the watermarks; no process death was run) |
| AC-5 | **Met; by ruling 222 (5)** the filter also takes Unicode's space separators (Zs) and a lone surrogate for a space, which the story's list does not name; two limits of the name's replacement are stated limits by ruling 223 (4). | Type: `mail/transport/MessageRefusedException.java:32` (a `MailException`), thrown at one place, `mail/transport/K9MailTransport.java:216-219`, with the library's exception as its cause. Free text: `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/NegativeImapResponseException.java:46-60`. Filter: `MessageRefusedException.java:70-96` (spaces `:72-85`, the name `:86-89`, the cut `:90-94`). Tests against the scripted server, each row of the table: `mail/transport/RefusalTextTest.kt:53`, `:63`, `:71`, `:79`, `:87`, `:97`, `:103`; the empty name and the surrogates on the filter alone, `:130`, `:139`; no other refused command has the type, `:110`. X1 to X7 red; X8 under M-5, X9 under M-30, X10 under M-35 |
| AC-6 | **Met.** | `BackupWorker.kt:540-546` (`refusalData`), the constants `:742`, `:744`, `:746`. Test W17 `RefusedBackupResultTest.kt:295-323`: `failure_reason=message_refused; refused_kinds=SMS,CALLLOG; refused_text=Mailbox is full` (the kinds in the worker's order although the double was given the call first; the whole key set is compared, so no other key exists); no text when the first kind has none; under 1,000 bytes with three kinds and 200 characters of three bytes each. Red, and under M-24 and M-32 |
| AC-7 | **Met.** | `activity/MainViewModel.kt:255`, `:280-287`; `activity/StatusPreference.java:425-428`, `:443-452`; `service/exception/RefusedBackupException.java:19-33`; `app/src/main/res/values/strings.xml:73-74`. Tests through the view model, the scheduler, WorkManager's test library and the real row: (a) S1 `activity/RefusedBackupScreenTest.kt:94` and, with the real worker, S5 `:142` (one attempt: the double was offered `[SMS, MMS]` once; the buttons); (b) S2 `:105`; (c) S3 `:112` (the text character for character; `0 0` for links and the auto-link mask); (d) S4 `:122` (three other reasons, a failure without data, a failed restore). (e): the diff of `strings.xml` is `2 0`; no file under `app/src/main/res/values-*` has the new name (searched). S1, S2, S3, S5 red; S4 under M-31, with the unedited `FinishedRunScreenTest.failedBackup_isStillAnError` beside it |
| AC-8 | **Met; by ruling 222 (5)** the new assertion allows 31 command words of IMAP and its common extensions, not the exact set the library uses. | `mail/transport/RefusedAppendTest.kt:76` (the name without its end; the assertion on `server.received` is gone from the diff), `:109-110` (the new assertion), `:275-277` (the 31 words; counted). It failed under M-14 in both runs with its own message: `evidence/M-14.txt:129` and `evidence/M-14-a2.txt:129`, `expected: []`, `but was : [<1700000000000@test>, 1700000000000, 1.0, text/plain;, …]` |
| AC-9 | **Met by rulings 222 (5), 224 (6), 226, 227 and 228 (4).** The plan's 36 injections and MB-1 govern over the story's 32; the record is the implementation log's table with its evidence files, not a file `mutation-log.md`; M-14 matched at its second run, under Amendment A2. | See "The Injection Protocol" and "M-14's Two Runs". Red run before the production edit: `evidence/I1-red.txt`, 39 of 72 failed, `matches`. Every one of the story's 32 rows has its "must fail at least" tests among the failed ones of its evidence file (checked row by row). All 48 new tests fail in one evidence file or more (my own count from the 47 files). No injection is in the tree: 24 lines `ok` before and after my gate run |
| AC-10 | **Met by rulings 222 (1) and 221 (1).** Six places by the story and ruling 222 (1), with the class comment and one constant; four places of BUG-057's part by ruling 221 (1) and the gated plan (its edits BT-1 to BT-4). | `git diff HEAD --stat -- app/src/test`: five files, `48 insertions(+), 19 deletions(-)`. Read in the diff: `RefusedAppendTest.kt` (the class comment; `:76`; `:109-110`; `:171` and the log line `:172`; `:189`; `:251-253`; `:275-277`), `HungConnectionTest.kt:221` (one word), `service/LateVisibleSmsBackupTest.kt:408` and `service/LateVisibleSmsRegressionTest.kt:123`, `:125`, `:128` (`openFolder` twice). `ScriptedImapServer.kt` (`22 2`) is a helper, named in "Affected Code": a reply for `SELECT`, two lists; its path without a script is as before (`:105-109`, `:120`). No other existing test file is in the diff |
| AC-11 | **Met on the working tree; `BackupCursors.java` and the public nested type by rulings 222 (2) and (3).** The commands that name `<end>` cannot be run: there is no end commit. | See "AC-10 and AC-11 by My Own Commands" |
| AC-12 | **Met by the orchestrator's record, which I cannot check against a device; one deviation by ruling 228 (7).** | `evidence/device-check.txt`, step 1: "Done", "Successfully backed up 2 items."; it says twice that it shows nothing of a refusal. See "The Device Check" |
| IC-1 | **Met.** | One throw in the library, `ImapFolder.java:1199` (the only construction of `RefusedAppend`; the plain class is thrown at `ImapResponseParser.java:122` alone); one catch in the adapter, `K9MailTransport.java:216`; one construction of the port's type, `:218`; one filter, `MessageRefusedException.java:70`. My searches: 2, 1, 1 lines |
| IC-2 | **Met; the class is public with a nested type by ruling 222 (3).** | `git diff HEAD --numstat`: `ImapFolder.java` `3 2`, `NegativeImapResponseException.java` `43 1`, `k9mail-vendored/NOTICE` `7 0`; no fourth vendored file. The message and the alert text are as before (`NegativeImapResponseException.java:32-35`) |
| IC-3 | **Met.** | `git diff --numstat HEAD` prints nothing for `RestoreWorker.kt`, `BackupItemsFetcher.java`, `BackupQueryBuilder.java`, `BulkFetcher.java`, `BackupTurn.kt`, `WorkerCancellation.kt` and `scheduler/`. `service/WorkerRetry.kt:29`: the third parameter has the default `null`; the restore's two calls pass two arguments (`service/RestoreWorker.kt:189`, `:264`) |
| IC-4 | **Met as far as due; versions by ruling 222 (4)** (CNTR-MODERNIZATION-004 is at 8 and -007 at 5, where the story's C-9 says "to version 7"). The 23 close-out edits wait for the close. | See "Behavioral Contract Verification" and "CR-025's Close-Out Conditions" |
| IC-5 | **Met.** No production code reads the record yet: story U-089 is its reader (the story's hand-over 1). | `BackupWorker.kt:124` (`attempt`), `:840-887` (`BackupAttempt`): (1) `didBackup` `:845`, set at `:205` only; (2) `successful` `:863`; (3) `refused` `:857`; (4) `goneThrough` `:860`; (5) `failedOtherwise` `:849`. Test W19 `RefusedBackupResultTest.kt:345-389`: a retry after a refusal, a failure after a refusal, a retry after a connection error, a failure on an unchecked exception, two successes (one with a limit), a Skip, a run ended because auto backup is off |
| IC-6 | **Met by ruling 228 (1).** One older sentence of the loop's comment, read alone, is untrue of a refusal. | `BackupWorker.kt:361-364` ("the exception propagates out of the loop"), and right behind it `:368-377` ("one failure does not leave the loop", with what a refusal does). The seam's comment `:567-568`; the port's javadoc `mail/transport/MailTransport.java:71-79`, `:86-87`; the adapter's `K9MailTransport.java:195-198` |

## AC-10 and AC-11 by My Own Commands

| Check | Command | Result |
|-------|---------|--------|
| Main and vendored files | `git diff --name-only HEAD -- app/src/main k9mail-vendored`; `git status --short -- app k9mail-vendored` | 12 changed: `MainViewModel.kt`, `StatusPreference.java`, `K9MailTransport.java`, `MailTransport.java`, `DataTypePreferences.java`, `BackupCursors.java`, `BackupWorker.kt`, `WorkerRetry.kt`, `values/strings.xml`, `NOTICE`, `ImapFolder.java`, `NegativeImapResponseException.java`. 2 new: `mail/transport/MessageRefusedException.java`, `service/exception/RefusedBackupException.java`. Each is a file or a place of "Affected Code" |
| Must print nothing | `git diff --name-only HEAD` and `git status --short` for `sdlc/artifacts/design`, `sdlc/artifacts/requirements`, `gradle`, `settings.gradle`, `build.gradle`, `app/build.gradle`, `app/src/main/AndroidManifest.xml` | nothing |
| Test count at HEAD | `git grep -h "@Test" HEAD -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' \| grep -c "@Test"` | `1116` |
| Test count in the working tree | the same count over the files | `1164`; the difference 48 = 10 + 12 + 20 + 5 + 1 added, 0 removed, 1 renamed. All 48 names stand in the implementation log (checked by a script) |
| Preference keys | the diff of `DataTypePreferences.java` | one prefix, `backup_refused_` with the `DataType`'s name (`:325`): `backup_refused_SMS`, `backup_refused_MMS`, `backup_refused_CALLLOG`, named in the log's section "The New Preference Keys". No other key in the diff |
| Permission, unique work name, dependency | the manifest, `scheduler/` and every Gradle file are unchanged | none |
| Coverage floors | `app/build.gradle` is unchanged | none lowered; the verification passed in my run |
| `@Ignore` | `git diff HEAD -- app/src/test` searched for `@Ignore` and `assume` | none; 2 skipped tests, as at the start |
| New test helpers | names read | `RefusingTestTransport`, `RefusedTestAttempt`, and the top-level function in `RefusedBackupResultTest.kt`: each class name holds "Test". The scripted server is an existing helper and is named in the log with its lines |
| The gate at the start and at the end | `evidence/I0-gate.txt`, `evidence/I6-gate.txt`, my run | 1116 / 0 failures / 2 skipped, `exit=0`; 1164 / 0 / 2, `exit=0`; 1164 / 0 / 2, `exit=0` |

**Not run, because there is no end commit:** `git diff --name-only <start> <end>` and the count at `<end>`. They are the orchestrator's after the commit (the plan's I6). The working tree against HEAD is the same comparison as long as the commit takes exactly these 24 files.

## Requirement Scope Coverage (Requirement Traceability)

| Referenced Doc | Scope in Doc | Scope Implemented | Gap |
|----------------|--------------|-------------------|-----|
| REQ-MODERNIZATION-020, AC-9 and AC-11 (read at `:236-249`; the rest of the file not read) | An SMS whose upload the server did not confirm is not treated as backed up, and a later backup appends it | A refusal writes the mark and nothing else (`BackupWorker.kt:438-442`, `:492-497`); K1 and K7 show watermark, record and the next backup (`RefusedKindsTest.kt:90`, `:158-160`); the unedited `BackupWorkerWatermarkTest` passed in my run | None. The story changes no criterion of it |
| DES-MODERNIZATION-009, `:151`, `:187`, `:293` (those rows read) | `appendMessages` throws the subtype for a refused message; the translation row for `RefusedAppend`, at one place | `K9MailTransport.java:216-219`; `MessageRefusedException.java:32` | None. The rows still say "not in the code until story U-088 is done": a close-out edit |
| DES-MODERNIZATION-005, Design Validation, the row "A message the mail server refuses" (`:394`, read in full) and the INV-3 row (`:387`) | What the story's tests are to show, item by item | Each item held against a test's code: the real library (K1 to K8e), the double (W1 to W20), the port (X1 to X10), the screen (S1 to S5) | None found. The row is worded as planned ("none of them exists until that story is done"): a close-out edit |
| CNTR-MODERNIZATION-007 v5, -004 v8, -006 | See "Behavioral Contract Verification" | | |

## Capabilities Inventory Verification

The story modifies code and replaces none. I held the log's inventory against the diff: in `BackupWorker.kt` two lines are removed (`git diff HEAD`: the call of the seam, which stands again inside the `try` at `:437`, and one `@throws` line of the seam's comment); every other hunk adds.

| Capability | Status in Log | Verified in Code | File:Line | Result |
|------------|---------------|------------------|-----------|--------|
| The loop: the check at each row, the conversion, the seam, the calendar entry, `recordExaminedSms`, the progress, the success, the `finally` | RETAINED | Yes | `service/BackupWorker.kt:408-482` | PASS |
| The seam `appendBatchAndUpdateWatermark` | RETAINED | Yes | `:572-603`; `BackupWorkerWatermarkTest` passed in my run | PASS |
| The catches of `fetchAndBackupItems`, `doWork`, `handleAuthError` | RETAINED but for a refusal, changed on purpose (AC-1, AC-4 (a), (f)) | Yes | `:165-173`, `:329-344`, `:650-657`; the runs again R-49-3, R-49-4, R-49-5, R-86-13 each `matches` | PASS; the change is what AC-4 (f) and CNTR-MODERNIZATION-004 v8 ask |
| `retryOrGiveUp` | RETAINED | Yes | `service/WorkerRetry.kt:29-36` | PASS |
| `BackupCursors`: iterator, counts, close | RETAINED, one accessor added | Yes | `service/BackupCursors.java:74-76` | PASS |
| Watermarks, the SMS record, `clearLastSyncData()` | RETAINED, one key more for each kind | Yes | `preferences/DataTypePreferences.java:386-391` | PASS |
| The adapter's translations | RETAINED, one catch before the general one | Yes | `mail/transport/K9MailTransport.java:212-225` | PASS |
| The library's throw for a final reply that is not `OK`, its message and alert text | RETAINED | Yes | `ImapFolder.java:1197-1201`; `NegativeImapResponseException.java:32-35` | PASS |
| The view model's `FAILED` branch for every other reason | RETAINED | Yes | `activity/MainViewModel.kt:281-283`; S4; `FinishedRunScreenTest` passed in my run | PASS |
| The row's other error branches | RETAINED | Yes | `activity/StatusPreference.java:425` stands before the general branch and after the three special ones | PASS |
| The scripted server without a script | RETAINED | Yes | `mail/transport/ScriptedImapServer.kt:105-109`, `:120` | PASS |

No item is marked INTENTIONALLY REMOVED.

## Integration Path Verification

| New Component | Expected Entry Point | Dispatch Mechanism | Path Tested | Result |
|---------------|----------------------|--------------------|-------------|--------|
| `NegativeImapResponseException.RefusedAppend` | a backup's upload | thrown at `ImapFolder.java:1199` | `BackupWorker.doWork` (`:126`) → `backUpAtItsTurn` (`:195`) → `backUp` (`:210`) → `fetchAndBackupItems` (`:291`) → `backupCursors` (`:383`) → the seam (`:572`) → `K9MailTransport.appendMessages` (`:201`) → the library. K1 runs this whole path over real sockets | PASS |
| `MessageRefusedException` and its filter | the same | thrown at `K9MailTransport.java:218`, caught by type at `BackupWorker.kt:438` | as above; X1 to X8 through the port | PASS |
| `holdBack`, `passEnded`, `endRefused`, `refusalData` | the same | called at `BackupWorker.kt:440`, `:326`/`:470`/`:647`, `:471`, `:521` | K1 to K7, W1 to W20 | PASS |
| The marks (`getRefused`, `markRefused`, `clearRefused`) | a backup's start, a refusal, a pass's end; Reset and account removal | `BackupWorker.kt:205`, `:494`, `:506`; `DataTypePreferences.java:391` from `MainSettings.java:82`, `:94` | W4 to W10, W20; that Reset and account removal call `clearLastSyncData()` is read, and the test calls that function | PASS |
| `BackupCursors.queried()` | a pass's end | `BackupWorker.kt:326`, `:470`, `:647` | W7, W8, W19 | PASS |
| `MainViewModel.failureOf`, `RefusedBackupException`, `StatusPreference.refusedDetails`, the two strings | a backup started on the screen that ends as failed | `MainViewModel.kt:255` → `:280`; `StatusPreference.java:425` → `:443` | S5: view model → scheduler → WorkManager's test library → the real worker → the real row | PASS |
| `retryOrGiveUp(…, giveUpData)` | a quiet refused run | `BackupWorker.kt:532` | W2, W3 | PASS |
| `BackupAttempt` (`didBackup`, `successful`, `failedOtherwise`) | the end of an attempt | filled at `BackupWorker.kt:205`, `:493`, `:505`, `:631`; `refused`, `goneThrough` and `knownAtStart` are read by the worker (`:415`, `:506`, `:526`) | W19 reads all five. **`didBackup`, `successful` and `failedOtherwise` are read by tests only:** IC-5 asks for them as what story U-089 builds on, and the story's hand-over 1 names that story as the reader | PASS; a tracked hand-over, not dead code by this story's criteria |
| The check before the upload (BUG-057) | each upload | `BackupWorker.kt:435-436` | C1 (`service/CancelBeforeUploadTest.kt:49`), with a double | PASS |

## Behavioral Contract Verification

Read: CNTR-MODERNIZATION-007's hierarchy (`:217-225`), translation rows (`:250-251`), Rule 6 from "Throw" to "What the sentences of v5 rest on" (`:425-544`) and the backup example (`:895-925`); CNTR-MODERNIZATION-004's bullet "A message the mail server refuses" (`:362`, in full), the bullet on a cancelled job (`:366`, in full), item K-7 and BUG-057's sentences of Rule 9 (`:357`); CNTR-MODERNIZATION-006's clause on the error state (`:334-359`). The rest of the three contracts was not read.

| Contract | Expected Behavior | Actual Behavior | Result |
|----------|-------------------|-----------------|--------|
| CNTR-007 v5, hierarchy | `MessageRefusedException extends MailException`; `getServerText()`; no own `errorResourceId()`; the cause is the library's exception | `MessageRefusedException.java:32`, `:52`, `:45-48` | PASS |
| CNTR-007 v5, Rule 6, "Throw" | every final tagged reply to an `APPEND` that is not `OK` is the subtype; no other failure and no other operation has it | `ImapFolder.java:1197-1201`; `K9MailTransport.java:216` in `appendMessages` alone; X6 (another status word), X8 (the search, a `SELECT`) | PASS |
| CNTR-007 v5, Rule 6, "The server's reason" | the free text after `NO` or `BAD` and an optional code; spaces, then the name, then the cut to at most 200 UTF-16 units with an ellipsis; null when nothing is left | `NegativeImapResponseException.java:46-60`; `MessageRefusedException.java:70-96`; the name from the store's URI, `K9MailTransport.java:501-503` | PASS |
| CNTR-004 v8, "What the run does" | nothing recorded; the kind noted and marked; its rows passed over behind the check; no other failure lets the run go on | `BackupWorker.kt:438-442`, `:492-497`, `:409-415` | PASS. "The folder of the refused kind is not used again" is true of the adapter's folder object, not of the mailbox: SMS and MMS share a label by default (the code review's W-2; ruling 228 (2) words it at the close) |
| CNTR-004 v8, "The result", (a), (b), (c), and the data | as AC-4 and AC-6 | `BackupWorker.kt:518-546` | PASS |
| CNTR-004 v8, "The marks" | three booleans beside the watermarks; written at a noted refusal; removed for the kinds a pass went through, and by Reset and account removal; read once, after the wait for a turn; decide (c) only; a Skip, a restore and a run ended by the auto-backup switch read and write none | `DataTypePreferences.java:325-358`, `:391`; `BackupWorker.kt:205` (inside `backUpAtItsTurn`, which a Skip does not enter: `:153-154`), `:494`, `:506`, `:526` | PASS. Two clauses are shown by no test: see "Shown by Nothing" |
| CNTR-004 v8, the cancelled job | a refusal in a cancelled run ends as a cancellation and is neither noted nor marked; one more check before the refusal's result | `BackupWorker.kt:439`, `:519`; W14, W13 | PASS |
| CNTR-004 v8, Rule 9 (BUG-057, AC-1) | the worker opens the folder and asks once more, right before the upload | `BackupWorker.kt:435-437` | PASS |
| CNTR-006, the error state of a refused backup | `ERROR` with `RefusedBackupException`: the kinds in the worker's order, the text or null, fixed words, the general error text as its resource; `State` not edited | `MainViewModel.kt:280-287`; `RefusedBackupException.java:19-33`; S1 asserts that another reader of the state gets "Error" (`RefusedBackupScreenTest.kt:97-98`); `service/state/State.java` is not in the diff | PASS |
| The worker's keys against the view model's | `failure_reason`, `refused_kinds`, `refused_text` | both sides use the worker's constants (`BackupWorker.kt:740-746`; `MainViewModel.kt:281`, `:284`, `:286`) | PASS |

## Runtime Claims

The log's inventory has six entries, each with a stated design and raw output in a named evidence file. Held against the story's criteria whose truth needs a run:

| Criterion | Entry | Design, as I judge it | Result |
|-----------|-------|-----------------------|--------|
| AC-1, AC-2, AC-4 (e): what is left when an upload is cut by a refusal | 1 (K1, K7) | The real worker, adapter, library and sockets on loopback; fails on the code before the change and under M-1, M-2, M-6, M-9. Not TLS, not a real server | Adequate for what it claims |
| AC-3, row 7: a cancel after a refusal | 3 (W13) | A double whose MMS upload cancels the job and returns; the log names the limit (under the real WorkManager the run would end one step earlier, read, not run); fails under M-28 | Adequate, with its stated limit |
| Ruling 221 (2): a refusal that arrives in a cancelled run | 4 (W14) | A fixed order on one thread; seen failing once, under M-34 (`evidence/M-34.txt:178`) | Adequate |
| AC-4 (a), AC-7 (a): one attempt, and the row leaves the running state | 5 (S5) | Through WorkManager's test library; fails after 30 s where the worker asks for a retry (red, M-1, M-15) | Adequate |
| BUG-057, AC-1 | 2 (C1) | A double that holds `openFolder` at a gate; fails without the check (`evidence/I3-b57red.txt`, `evidence/MB-1.txt:121`). Not real sockets | Adequate for the order of the steps; the grace against a real close is the device check's, three tries |
| BUG-049's behaviour kept | 6 (R-49-14, R-49-16) | R-49-14 rests on a race of about half a second, run once | Adequate; the one run is named as such |

No entry is an escape-hatch justification. **One sentence of AC-4 (d) has no entry and no run: "It outlives the process."** I take it as settled by reading (one `commit()` into the app's settings file, `DataTypePreferences.java:343`; the tests read a mark through a new `Preferences` object in each worker); no process was ended to show it.

## Edge Cases Tested

- A refusal instead of the go-ahead, and one after the text: K6, K1; the text is then not sent: `RefusedAppendTest.kt:109-110`.
- Every kind refused: K5 (three marks, the failure with three kinds).
- A reply without words, with a code only, with control characters only: X2. Another status word: X6.
- An empty or missing user name: X9. A text of exactly 200 units is not cut (`MessageRefusedException.java:90`, `>`): read, no test.
- A name across the limit of 200: X5. Surrogate pairs at the cut, a lone surrogate: X10.
- Nothing to back up with all kinds marked: W7 (`BackupWorker.kt:326`). A second pass that finds nothing: W20.
- A limit per backup that leaves a marked kind unqueried: W8, W19.
- A failure's data that name a refusal under another reason, and a failed restore with such data: S4.
- A result with the reason `message_refused` and no kind: the row would show empty brackets. The worker never writes it (`BackupWorker.kt:543` joins a set that is not empty at `:471`); not built, by ruling 224 (7).
- A kind name in the data that the app does not know is dropped (`MainViewModel.kt:285`): read, no test.

## The Injection Protocol

From the 47 evidence files of the injections and the two red runs (45 and 2), read by a script of my own (each `RESULT` line, the totals, `RESTORED`, `restore-exit`, and every line `failed`):

- **44 of 45 injection runs end `matches`, `judge-exit=0`, `RESTORED`, `restore-exit=0`:** M-1 to M-13, M-15 to M-36, `M-14-a2`, MB-1, and the seven runs again (R-51-5, R-49-3, R-49-4, R-49-5, R-86-13, R-49-14, R-49-16). The one that does not is `M-14.txt` (`DOES NOT MATCH`, `judge-exit=1`), also restored.
- **The story's 32 rows:** for each, the tests of its column "Must fail at least" are among the failed ones of its file. The injections' texts in the tool (`evidence/tools/u088.py:893-953`) are one change each (M-4, M-5 and M-21 are one fault in two places, which the plan names) and say what the story's table says.
- **48 of 48 new tests seen failing,** by my own count: 32 in the red run or `I3-b57red` (the 16 others are the guards), and all 48 under an injection or more. None is left out under AC-9's exception; the plan names one line of S4, the failed restore, as a line no fault of this story can break (`plan.md:3890`).
- **A sample of 37 test-and-run pairs, read with the first lines of the failure's text.** The four guards seen failing only in the last session: W14 under M-34 (`expected: []`, `but was : [SMS]`); X9 under M-30 (`expected: Mailbox is full`, `but was : …M…a…i…l…b…`); X10 under M-35 (`expected: 199 true true`, `but was : 200 true false`); S4 under M-31 (the general error expected). Among the others: K4 under M-2 (`[SMS+0, CALLLOG+360]`), K8a under M-4, K8c under M-27 (`success`), K8d and X8 under M-5, K8e under M-22, K7 under M-9, K1 and K2 under M-36 (`2 of 5 MMS`), K3 under M-16; W1 under M-15, W2 under M-17, W3 under M-3, W4 under M-7, W5 under M-8, W6 under M-19, W7 under M-20, W8 under M-26, W9 under M-25, W10 under M-9, W11 under M-23 (`failure(auth_error_after_refresh)`), W12 under M-21, W13 under M-28, W15 under M-18, W17 under M-24 and M-32, W18 under M-29; S2 under M-13, S3 under M-12, S5 under M-32; X3 under M-10, X5 under M-11; C1 under MB-1 (`expected: 0`, `but was : 1`). Each text is the one the plan's table gives.
- **The protocol of story U-070's plan, section I8** (read at its head, `sdlc/artifacts/build/sprints/sprint-024/U-070/plan.md:3477-3497`): an uncommitted change, the blobs first, one fault, one run, a restore from a pristine copy, the blobs again, never present at a gate. Each evidence file shows these steps (`APPLIED`, the injected blob, the `end-…` copies, `RESTORED`). The write-ahead file `mutation-log.md` of that protocol does not exist here: ruling 228 (4).

**What "seen failing" means here, and what it does not:** a test is seen failing at its first failing line. Later lines of a test with several cases have only passed: the `INCOMING` and `BROADCAST_INTENT` cases of W2 and W4 (the `REGULAR` case fails first), attempts 2 and 5 of W1, attempt 64 of W3, the `MANUAL` case of W11, the lines of W19 behind the first. Every injection ran once.

## M-14's Two Runs

- `evidence/M-14.txt`: 2 failures of 62. The required test failed with the planned text (`:129`). Beside it `RefusalTextTest.userName_isReplacedInAnyCase_beforeTheTextIsCut` failed (`:153`, `but was : MailException: <none>`), which the set of Amendment A1 did not allow: `DOES NOT MATCH`.
- `evidence/M-14-a2.txt`: 2 failures of 62. The required test failed with the same text (`:129`). Of the 23 tests that may fail or pass one failed, another one than before: `longText_isCutTo200_andEndsInAnEllipsis` (`:148`, `may failed`, `but was : MailException: <none>`). `RESULT run=M-14 cases=62 expected-failures=1 may-fail=23 of-them-failed=1 matches`.

**Is AC-8 shown? Yes.** AC-8 asks that the new assertion fails under M-14. It did, in both runs, with the words of two messages' header lines that the scripted server read as commands: the fault's own effect, and nothing a timing decides (the plan's reading of why; I read the fault's text in the tool, `u088.py:913-914`, and the test, and agree). What the two runs do not show: anything about the other 23 tests under this fault, and whether the set of 23 is the right one (the plan's reading, ruling 227 (1); in two runs two different tests of it failed, each as a plain mail failure, which fits the reading). That M-14 `matches` is so by Amendment A2 and rulings 226 and 227, not by the set the plan gates passed.

## The Device Check (AC-12)

From `evidence/device-check.txt` (the orchestrator's; raw logs are outside the repository and I did not see them).

**What it shows:** on the virtual device, over the owner's account with TLS, an ordinary manual backup of two SMS ended in "Done", "Successfully backed up 2 items." (step 1); a second one at once found nothing (step 2); the idle row gives the newest item's date (step 4). For BUG-057's part: three tries with a tap on "Stop" about 0.2 s after the first "sending" line; each run ended as a cancellation 1.4 to 1.9 s after the tap with no line for a stored message and no warning, and the next backup took both messages. The APK is the debug build of I6 by its hash, which is the hash of the file in the build folder now.

**What it does not show, and says so:** a refusal (none arose, none can be made); the marks (not read); that no second copy arose in the mail account (the label was not read); the check itself (concluded from the lines around it); a tap that falls after the check; an opening that outlasts the grace.

**The owner's allowance:** no setting was changed, no permission taken, nothing written into the app from outside, nothing uninstalled, no data cleared, by the record's own words. **One mistake, named in the record and in ruling 228 (7):** the app was force-stopped once between steps 2 and 4 and opened again (scheduled jobs 0 before the start, 2 after it). A force-stop is none of the five things AC-12 forbids; it is also not among the things the owner's answer of Record 20 allows by name (a restore, the role hand-over, setting toggles, backups to the other folders). I count AC-12 as met by ruling 228 (7) for that point.

**It claims nothing about a refusal.** Its first lines and its last part both say so.

## CR-025's Close-Out Conditions

The 23 close-out edits are applied by the orchestrator after this validation. Their conditions, as far as they can be checked now:

| Condition | My result |
|-----------|-----------|
| The fifteen searches | Run by me on the working tree with `git grep --untracked -nF`: 2, 1, 1, 3, 3, 3, 1, 2, 2, 6, 1, 2, 1, 1, 2: the record's counts, with BUG-057's part |
| "Other languages" | no file under `app/src/main/res/values-*` has `status_refused_details` |
| "Not touched" | `git diff --numstat HEAD` prints nothing for the listed paths, `State.java` included |
| Count A | 10, 12, 20, 5, 1 |
| The numstat pairs | `3 2` `ImapFolder.java`, `43 1` `NegativeImapResponseException.java`, `19 3` `K9MailTransport.java`, `8 5` `MailTransport.java` |
| The end gate | 1164 tests, 0 failed, in `evidence/I6-gate.txt` and in my run |
| The device record, steps 1 and 3 | "Done" in step 1; three tries in step 3, each with the time of the tap and where it fell; the label was not read |

**Still to do at the close, on the committed state:** the searches with `<end>`, `git diff --numstat <start> <end>`. Additions that the rulings already order: the two clauses of "The marks" that no test shows (ruling 225 (3)), the folder object (ruling 228 (2)), where AC-9's record is (ruling 228 (4)).

## Findings of the Two Reviews

- **Code review, PASS, 4 warnings.** W-1 (the older sentence of the loop's comment): I read `BackupWorker.kt:358-377` and agree with ruling 228 (1) that the block as a whole says what a refusal does; held to each sentence alone, IC-6 would fail on that one. W-2 (the folder object): agreed, read at `K9MailTransport.java:448-457`. W-3 (the scripted server ends a thread at a line without a blank): read at `ScriptedImapServer.kt:101`; it touches no product code. W-4 (`mutation-log.md`): ruling 228 (4). Its observation O-5 is under "Issues Found", 1.
- **Security review, PASS, 6 Low.** None changes a criterion. S-1 (the server's words can close the app's quotation marks) and S-2 (a name stored with a blank at its end) go to a bug record at the close (ruling 228 (5)). S-6 is under "Shown by Nothing".

## Issues Found

1. **One sentence of "Existing Behavior to Preserve" no longer holds at the port:** "an ordinary run … has the same transport calls". With BUG-057's part each message has two calls of `openFolder` (`BackupWorker.kt:435`, `:585`). On the wire nothing more is sent, by reading (the adapter hands out the folder it has, `K9MailTransport.java:448-457`); `HungConnectionTest` still counts 3 connections for a refused backup in my run. The form is the one ruling 221 (1) orders, and four test places were edited for it. Not a criterion; stated so that nobody reads "the same calls" into this PASS.
2. **No end commit exists.** AC-11's two commands with `<end>` and the change record's searches on the committed state are open until the commit.
3. **Three members of the attempt's record are read by tests only** (`didBackup`, `successful`, `failedOtherwise`). IC-5 asks for them for story U-089, and the hand-over is in the story. The code review's O-2 names four edges of the record for that story.
4. **The working assumptions WA-1 to WA-5 and BUG-057's part are unanswered by the product owner.** AC-4 (b), (c) and (h) and AC-7 are built as the story words them; if the owner overrules one, the plan's section 12 says what goes.
5. **AC-3, row 2, names an existing test "with an MMS added";** the build left that test as it is and added K8b. AC-10 would not have allowed the edit. The behaviour is shown.
6. **The package `service` has two missed lines fewer than the plan reckoned** (158 against 160, the same in my run). Nobody has named the two lines (ruling 228 (6)).

## Shown by Nothing

No test of the app and no run on a device has shown any of this. It is read, reasoned, or not known.

- **A refusal by a real mail server:** what it writes, in which character set, whether it names the account. Anything of a refusal on a device, over TLS, or under the real WorkManager.
- **The filter on Android's runtime.** Its character classes and its search without regard to case ran on desktop Java only.
- **A text beyond Latin-1, or one sent as UTF-8, as a server sends it; a user name outside ASCII, or written in another form** (stated limits, ruling 223 (4)).
- **"It outlives the process"** (AC-4 (d)), and a mark after an app update or on a new phone.
- **Of the marks:** that a kind which is switched off keeps its mark; that a mark stays when its kind was gone through and the pass then ended on another failure; that the marks are read after the wait for a turn.
- **A run that ends in success after its first pass noted a refusal** (the one case of ruling 223 (1)): W20's first pass fails before any upload.
- **A limit per backup that refused, waiting entries use up** (stated limit 1); a start that the system stopped; a quiet backup that replaces one waiting for its retry; the schedule "Never" (the limits (2) to (5) of the contract's bullet).
- **The waits of 30, 60, 120 and 240 s after a refusal,** and what WorkManager does with the failure and the attempt count of periodic work (read by the depth check in the library's class files).
- **The screen** between the attempts of a manual backup that met a connection error; after a second tap on "Backup"; after a rotation; on a reopened screen; after the process has died.
- **Two entries of one date** (stated limit 2; BUG-052), in every way into that gap.
- **That the second `openFolder` sends nothing,** as a run with a check of the commands; BUG-057's part with real sockets in a test.
- **On the device:** that no second copy arose in the mail account; a tap after the check; an opening longer than the grace.
- **Later cases of tests with several cases** have only passed ("The Injection Protocol", last paragraph), among them `BROADCAST_INTENT` as a quiet backup (WA-3).
- **A second run of any injection.** R-49-14 rests on a race and ran once.
- **A full lint.** `lintVitalRelease` ran in my gate run and passed; no other lint task was called.

## Not Examined

- **The plan** beyond: the ledger of section 1, the tables of section 6 for the existing tests, the injections, the runs again and M-14 under Amendment A2, sections 13 and 14, and the tool's injection table. Not its sections 2 to 5, 7 to 12, nor the amendments' own text at its head.
- **The implementation log** beyond: its head, hand-over and summary, the three lists, the runtime claims, the inventory, the contract table, the integration path, the keys, the list of test-side classes, and "Not Run, Not Checked" for session 3. Not its session parts step by step.
- **`plan-review.md`, `contract-verification.md`, `expert-depth-check.md`:** not read.
- **CR-025** beyond its close-out table of searches and conditions and its "Not verified". None of its edit texts.
- **The three contracts** beyond the clauses named under "Behavioral Contract Verification"; the two design documents beyond the rows that name this story; REQ-MODERNIZATION-020 beyond AC-9 to AC-11; no other requirement or design file. Story U-089, BUG-052, BUG-053 and BUG-057: not opened.
- **The decision appendix** beyond the lines on PO-G.
- **The vendored library** beyond the upload loop (`ImapFolder.java:1160-1215`), the new type and a search for every place that throws or catches the base class. Not the search for a new message's id, not the parser.
- **The fixtures** `LateSmsHarness`, `RecordingTransport`, `TurnBench`, `TurnBackup`, `RetryCapRun`: how they render an attempt's end is taken from the tests' expected texts and the evidence.
- **WorkManager's and Android's sources.**
- **The evidence files:** every `RESULT`, totals and restore line of 51 files and every `failed` line by script; the failure texts of the sample read; `M-34.txt` read in full. The output of passing tests was not read. `I6-cr.txt` in its first part; I ran its searches again myself. The developer's raw logs are outside the repository.
- **Nothing was run by me but** the gate, the tool's read-only state check (twice), Git's read commands, and scripts that count files I name above.

## Test Results

QA's gate run: 1164 tests in 118 result files; 0 failures, 0 errors, 2 skipped; 1162 passed. `BUILD SUCCESSFUL in 1m 25s`, `exit=0`. The test task, `lintVitalRelease`, the coverage report and the coverage verification were executed; the debug and release builds were up to date.

The build's runs, from the evidence: I0 1116 tests, green; the red run 39 of 72 failed as planned; I2 1163, green; the red run of BUG-057's part 3 of 30; I4 1164, green; 45 injection runs, 44 `matches` and one, M-14's first, not; I6 1164, green.

## Regression Results

- No existing test failed in my run. The test with the known timing fault passed.
- Existing test files in the diff: `RefusedAppendTest.kt`, `HungConnectionTest.kt`, `LateVisibleSmsBackupTest.kt`, `LateVisibleSmsRegressionTest.kt`, at the ten places named under AC-10, and the helper `ScriptedImapServer.kt`.
- The seven injections of BUG-051, BUG-049 and U-086 whose methods this story changes were applied again by the build and caught (each `matches`).
- `skipped=2` at I0, at I6 and in my run.
- On a device: an ordinary manual backup over the owner's encrypted connection ended in "Done" (the device record, step 1).

## Phase Completion Report
---
story_id: "U-088"
phase: "validation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-088/qa-results.md"
story_status: "review"
current_build_phase: "validation"
ac_passed: 18
ac_total: 18
tests_run: 1164
tests_passed: 1162
errors: []
notes: "PASS. No criterion is unmet. 8 of 18 are met as written (AC-1, AC-2, AC-3, AC-6, AC-7, IC-1, IC-3, IC-5); 10 are met by a ruling's reading, on the working tree, or as far as due (AC-4, AC-5, AC-8, AC-9, AC-10, AC-11, AC-12, IC-2, IC-4, IC-6). QA's gate run executed the tests: 118 files, 1164 tests, 0 failures, 0 errors, 2 skipped, 1m 25s. 48 of 48 new tests seen failing in the evidence; AC-8's assertion failed in both runs of M-14. Not shown by anything: a refusal by a real server, on a device, over TLS or under the real WorkManager; the filter on Android's runtime. Open until the commit: AC-11's commands with the end commit. WA-1 to WA-5 and BUG-057's part are unanswered by the product owner."
---
