---
type: story
status: done
sprint: '025'
artifact_type: user-story
priority: medium
complexity: medium
parallel_eligible: true
iteration: 1
requirements: []
design_docs: []
integration_contracts: []
dependencies:
  - U-078
  - U-079
  - U-081
  - U-083
change_records: []
related_items:
  - BUG-031
  - BUG-010
  - BUG-021
  - U-070
  - U-071
  - U-073
  - U-084
  - REQ-MODERNIZATION-015
  - REQ-MODERNIZATION-020
  - CR-016
platforms: []
tags:
  - sms-backup
  - look-back
  - watermark
  - robustness
  - cursor
  - skip
  - duplicate-prevention
  - bug-fix
gate_additions: []
id: U-082
title: A failed SMS query is no longer taken for "no SMS", Skip fails cleanly when it cannot read the phone's messages, and the look-back closes every cursor it opens
pipeline: ''
domain: modernization
requirement_source: bug:BUG-031
updated_at: '2026-12-24T02:19:17.996Z'
resolution: done
updated_date: 2026-12-24
---

# U-082: A Failed SMS Query Is No Longer Taken for "No SMS", Skip Fails Cleanly When It Cannot Read the Phone's Messages, and the Look-Back Closes Every Cursor It Opens

## Story
As the owner of this private, unpublished SMS Backup+ build (its only user),
I want the look-back for late-visible SMS to notice when the phone's message store does not answer or a row cannot be read,
So that such a moment neither loses an SMS nor uploads one twice, and Skip never does half its work.

Source: bug BUG-031 (`sdlc/artifacts/stories/BUG-031-late-visible-sms-robustness-findings-of-the-u-070-reviews.md`), with ruling 92 (decision appendix, Record 28) and ruling 119 (Record 33). The rulings are binding and are not re-decided here.

**Which items of BUG-031 this story carries.** Item 1 is story U-079. Items 2 to 9 are shared by this story and story U-084, each exactly once:

| Item | Subject | Story |
|------|---------|-------|
| **2** | A failed provider query is taken for "no SMS" | **this story**, AC-1 to AC-4 |
| **3** | Cursors left open; the backlog read once for nothing | **this story**, AC-6, AC-7 |
| **7, row I-6** | The fixtures cannot model a failing provider | **this story**, AC-8 |
| **9** | A binary value in the date column makes Skip fail | **this story**, AC-5 |
| 4, 5, 6, 8 and the other rows of 7 | Overlaps, the log line, the comments | U-084 |

**BUG-031 stays open when this story is done.** It closes with U-084.

**How this story follows story U-079** (`sdlc/artifacts/build/sprints/sprint-025/U-079-binary-value-in-an-sms-row-no-longer-stops-backups.md`). U-079 changes only the reader of address, body and date in `preferences/SmsBackupWindow.java`. This story starts from that text and does not edit that file.

**Not in this story** (none is an acceptance criterion):
- **Story U-084:** the restore's raise of the watermark, one watermark per run, the loss when a restore overlaps a limited backup, the "watermark advanced" line, and every untrue comment of items 5 to 7.
- Skip for MMS and call log when the newest-date query fails; the cursors of `BulkFetcher` and of the second attempt after a token refresh; the unlocked first-run marker of -1 (BUG-031, "Observations outside this bug").
- An SMS with a binary date being uploaded by every backup (older than story U-070).
- The six-hour look-back itself, the record's format, the text of any query, the first run without a watermark.

## Acceptance Criteria

**Terms.** `<start>` is the commit this story starts from; `<end>` is its last commit. Line references are at commit `b39a3970`, read with `git show b39a3970:<path>`; no story before this one changes `Fetcher`, `Builder` or `Prefs`. Short names, under `app/src/main/java/com/zegoggles/smssync/`: `Fetcher` = `service/BackupItemsFetcher.java`, `Builder` = `service/BackupQueryBuilder.java`, `Prefs` = `preferences/DataTypePreferences.java`, `BW` = `service/BackupWorker.kt`. "The record" is the stored list of SMS already backed up; "the marker" is the preference that says the record is complete; D is the fixtures' base date.

**The queries.** *Seed query*: `Builder:206`. *Newest-date query*: `Builder:85-91`. *Window query*: `Builder:188`. *Forward query*: `Builder:104`. **A query fails** when the provider returns null, or throws `SQLiteException` or `NullPointerException`; today all three become an empty cursor (`Fetcher:203-221`). A criterion with a failing query is tested for null and for `SQLiteException`.

**The Skip warning** = exactly one `Log.WARN` line with tag `SMSBackup+` that begins `BackupItemsFetcher: Skip not done`. It names the query that failed and, if there was an exception, only its class name.

**Red** = the test fails at `<start>` for the reason given. **Guard** = it passes at `<start>` and must still pass at `<end>`.

### A. A failed query is not "no SMS" (items 2 and 9)

- [ ] AC-1 (upgrade; **red**: the marker is written and the SMS below D are uploaded again, `Fetcher:77-78`): Given a stored watermark D without a marker, two SMS within six hours below D and one above it, when the seed query fails, then the run succeeds, uploads exactly the SMS above D and writes no marker. When the next run's seed query works, that run writes the marker and uploads nothing. An SMS that becomes visible after that second run, within six hours below the watermark, is uploaded once. Test `failedSeed_upgrade`.
- [ ] AC-2 (Skip; **red**: success is returned, and the watermark becomes the newest date without a record, or -1; `Fetcher:151-155`): Given a watermark, a record and SMS within the last six hours, when the seed query fails, and in a second test the newest-date query, then Skip returns `Result.Failure`, the Skip warning is written, and the SMS watermark, the record, the marker and the MMS and call-log watermarks are unchanged. SMS is the first type that Skip handles (`mail/DataType.java`, enum order). The failure reason and the log hold no address and no text. Tests `failedSeed_skip`, `failedNewest_skip`.
  - **Guard** `emptyPhone_skip`: on a phone without SMS, Skip succeeds, writes -1 as today, and writes no Skip warning.
- [ ] AC-3 (the window query; **red**: the new SMS is uploaded and the late one never is, `Fetcher:85`): Given watermark D, a late SMS at D minus 5 h, a new SMS at D plus 2 h, and an MMS and a call waiting, when the window query fails, then the run succeeds, uploads the MMS and the call, uploads no SMS and leaves the SMS watermark at D. The next run uploads the late SMS and the new one once each. Test `failedWindow_nothingPassedOver`.
- [ ] AC-4 (overlapping first runs after an upgrade; **red**: the released SMS is recorded as backed up and never uploaded): Given a stored watermark without a marker, when a complete second backup runs at the start of the first run's seed query and a hidden SMS within six hours below the watermark is released directly after it, then that SMS is uploaded exactly once over the first run and one more run. Test `overlappingUpgradeSeeding_lateSmsUploaded`.
- [ ] AC-5 (a binary date, item 9): Given a newest-date cursor that throws `SQLiteException` from `getLong(0)`, as Android does for a binary value, when Skip runs, then it returns `Result.Failure`, the Skip warning is written, and the watermark, the record and the marker are unchanged. Test `binaryNewestDate_skip`. **Red** for the warning: today the only line is the general `BackupWorker: unrecoverable error`. The failure and the unchanged state are today's outcome already (`Fetcher:193`); the test pins them, so that AC-2's change cannot turn this case into a half-done Skip.

### B. Cursors (item 3)

- [ ] AC-6 (every cursor is closed; **red**: neither is closed when a read fails at `Fetcher:106-137`): Given a row read that throws `IllegalStateException` (a) in the second pass over the window rows and (b) in the pass over the forward rows, when `getItemsForDataType` runs, then the exception leaves the method and both cursors are closed. Tests `lateException_window`, `lateException_forward`.
- [ ] AC-7 (the backlog is not read for nothing; **red**: the loop at `Fetcher:125-129` moves through every row): Given no record entry above the watermark, when the fetch returns 10 and then 100 forward rows, then the number of moves of the forward cursor before it is handed over is the same for both. Two cases: nothing late, and one late SMS. The rows handed over, and their order, are the same as at `<start>`, with and without a per-run limit. Test `forwardRowsNotRead`.

### C. Tests and proof

- [ ] AC-8 (fixtures; item 7, row I-6): A new file `app/src/test/java/com/zegoggles/smssync/service/SmsProviderFaults.kt` wraps the `ProviderDouble` of story U-070 (a final class, `LateVisibleSmsFixtures.kt:101`) and can, for one chosen query:
  - return null, or throw a given exception;
  - return a cursor that throws a given exception for a marked cell, from `getString` or `getLong`, at the first or at a later read;
  - report whether each returned cursor was closed and how often it was moved.

  `LateVisibleSmsFixtures.kt`, `SmsBinaryColumnFixtures.kt` (story U-079) and every other existing test file stay unedited. The class comment says what is still not modelled: real cursor-window paging, and the database's own ordering of a binary date.
- [ ] AC-9 (failing first): The tests are written and run before the production edit. Each red test fails for the reason in its criterion, not on a compile or fixture error; the guard passes. The output is kept in the story's evidence folder, and the implementation log lists every test with its label.
- [ ] AC-10 (each new test detects something): Each injection below is applied alone by the protocol of story U-070's plan, section I8 (hash first, a write-ahead `APPLYING` line with the expected failing set, one edit, one targeted run, restore from the saved copy, hash and `git status --porcelain -- app/src/main` checked, a `restored` line), and recorded in `mutation-log.md`. No injection is present at a gate, a review or a commit. The plan derives the complete failing set of each row beforehand. Met when every injection is detected and every new test fails under at least one.

  | Id | Injection (one change) | Must fail at least |
  |----|------------------------|--------------------|
  | M-F1 | a failed seed query counts as empty at the upgrade | AC-1 |
  | M-F2 | a failed seed query counts as empty in Skip | AC-2, `failedSeed_skip` |
  | M-F3 | a failed newest-date query counts as "no SMS" | AC-2, `failedNewest_skip` |
  | M-F4 | an empty newest-date result counts as a failure | AC-2, `emptyPhone_skip` |
  | M-F5 | a failed window query counts as empty | AC-3 |
  | M-F6 | the marker is not checked again under the lock | AC-4 |
  | M-F7 | the `SQLiteException` of the newest date is caught and -1 used | AC-5 |
  | M-F8 | the window cursor is not closed on an exception | AC-6 |
  | M-F9 | the forward cursor is not closed on an exception | AC-6 |
  | M-F10 | the full loop over the forward rows is put back | AC-7 |
  | M-F11 | the Skip warning is not written | AC-2, AC-5 |

- [ ] AC-11 (nothing else breaks): Every existing test passes unedited, in particular the tests of story U-070 (`LateVisibleSmsBackupTest`, `LateVisibleSmsRegressionTest`, `LateVisibleSmsSkipResetRestoreTest`, `LateVisibleSmsOverlapAndGuardsTest`, `BackupQueryBuilderWindowTest`, `SmsBackupWindowTest`, `SmsBackupRecordSizeTest`), of story U-079, `BackupItemsFetcherTest`, `BackupQueryBuilderTest`, `BulkFetcherTest`, `BackupCursorsTest` and `BackupWorkerWatermarkTest`. `git diff --name-status <start> <end> -- app/src/test` lists added files only.

### D. Scope and gates

- [ ] AC-12 (smallest change): `git diff --name-only <start> <end> -- app/src/main` lists exactly `service/BackupItemsFetcher.java` and `preferences/DataTypePreferences.java`, each under `app/src/main/java/com/zegoggles/smssync/`. In `Prefs` only `seedSmsBackupRecord` and its comment change. `git diff --name-only <start> <end> -- build.gradle app/build.gradle k9mail-vendored settings.gradle gradle sdlc/artifacts/design sdlc/artifacts/requirements` prints nothing. There is no new preference key.
- [ ] AC-13 (test counts, REQ-MODERNIZATION-015 AC-13 as amended by CR-016): `git grep -h "@Test" <commit> -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"` is recorded at `<start>` with that commit's id and at the end with the story's last commit. The difference equals this story's new tests, each listed by name; tests from other changes are listed separately and not counted. No fixed count is stated here.
- [ ] AC-14 (gate): `./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport` exits 0 at `<start>` and at the end, with 0 failed tests and no more skipped tests than at `<start>`. No coverage floor is lowered and no test is `@Ignore`d.
- [ ] AC-15 (device: none): The QA record says "not run: not reachable". A provider failure or a binary date cannot be produced on the emulator with the app's own state. No device step replaces it, and it is not reported as passed.

### Integration Criteria

- [ ] IC-1 (no signature that an existing caller or test uses changes): New methods stand beside the old ones. `getMostRecentTimestamp` still answers -1 for a query without rows for every type (`BackupItemsFetcherTest.java:74`), and `skipSms`, `getItemsForDataType` and `seedSmsBackupRecord` keep their signatures. Checked by `:app:assembleDebug` and AC-11.
- [ ] IC-2 (every caller that stores or acts on a query's answer can tell failure from empty): `git grep -n "performQuery(" <end> -- app/src/main` and the calls of the new query method are listed in the implementation log, each with its caller and what a failure does there. The seed, newest-date (SMS) and window queries report failure; the forward, MMS and call-log queries still treat it as "nothing found".

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java` (`:71-138`, `:150-173`, `:189-221`) | A failed query counts as empty; cursors stay open on a late exception; every forward row is read | Items 2, 3 and 9 |
| `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java` (`:154-164`) | Seeds without looking for the marker again | The check under the lock |
| `app/src/test/java/com/zegoggles/smssync/service/SmsProviderFaults.kt`, `SmsProviderFaultsTest.kt` (new, working names) | - | AC-1 to AC-8 |

Read, not changed: `BW` (its broad catch turns a failed Skip into `Result.failure`), `Builder`, `LateVisibleSmsCursor.java`, `BulkFetcher.java`, `SmsBackupWindow.java`.

## Existing Behavior to Preserve

- Everything story U-070 delivers: a late SMS is uploaded exactly once, within the per-run limit, oldest first; rows already in the record do not count against the limit.
- Upload first, then save (BUG-010).
- The first run without a watermark is as before (REQ-MODERNIZATION-020 AC-17).
- The text of every query, and the number of queries when none fails.
- A failed forward, MMS or call-log query counts as "nothing found".
- Skip connects to no server and sets the watermark outright, even to a lower date.
- The key of a normal row and the text `[BLOB]` (story U-079).
- No address or message text in a log line, an exception message or a preference.

**Changed on purpose** (not a regression):

| Moment | Until now | After this story |
|--------|-----------|------------------|
| Skip while the message store does not answer | reports success; the next backup uploads messages the user chose to skip, or everything | reports a failure and changes nothing; Skip can be pressed again |
| A backup whose window query fails | uploads the new SMS and may pass over a late one | uploads no SMS in this run and catches up in the next |

## Verification Steps

Run Gradle in a shell without `MSYS_NO_PATHCONV`.

1. **Start conditions** (Technical Context). Record `<start>` and the count (AC-13). Run the gate (AC-14).
2. **Failing first (AC-8, AC-9).** Write the fixture and the tests; run the new class on the unchanged code. Compare each result with its label and read the reason of each failure.
3. **Fix** in two parts, with a green run after each: failed queries (AC-1 to AC-5), cursors (AC-6, AC-7).
4. **Regression (AC-11).** Run the named existing test classes.
5. **Injections (AC-10)**, one at a time. Read `mutation-log.md`: each entry has its write-ahead line, its failing tests and its `restored` line.
6. **End.** Gate (AC-14), then the commands of AC-11 to AC-13 and IC-2. Commands that name `<end>` run on the committed state; before the commit the working-tree form is used and stated as such.
7. **Read** the production diff against AC-12, and record AC-15.

## Platform Work Breakdown

| Platform | Scope | Agent |
|----------|-------|-------|
| Android (Java production code; Kotlin tests with Robolectric) | The fixes, the fixture, the tests, the injections, the gates | Developer |
| Device | None (AC-15) | - |

## Technical Context

### The approach
BUG-031, "Suggested Approach", "Per item", governs items 2 and 3. In short:
- **Item 2:** a query method that reports failure, for the seed, newest-date (SMS) and window queries. Upgrade: no marker and no look-back in this run. Skip: an unchecked exception before anything is written. Window: no SMS in this run. Overlap: look for the marker again under the lock, and write nothing if it is there.
- **Item 3:** close both cursors on an exception; when no record entry lies above the watermark, take the number of accepted rows from the cursor's count and the remaining limit.
- **Item 9 (ruling 119):** Skip fails cleanly, with the warning and no state change. It stays unusable until the row with the binary date is deleted. A second query for the newest date that is a number was considered and not chosen: it adds a query text for a case nobody has met.

### Start conditions (each with a stop rule)
1. **Stories U-078, U-079, U-081 and U-083 are done and committed.** U-079 has changed the reader in `SmsBackupWindow.java`, which this story's keys go through; the others precede it by the ruled order. If one is not closed, stop and report.
2. **`Fetcher`, `Prefs` and `Builder` are as at `b39a3970`:** `git diff --name-only b39a3970 <start> --` on the three files prints nothing, or only what the toolchain stories U-071 and U-072 record as forced by a new compiler or lint. Any other difference is a stop for a re-anchoring amendment.
3. **No other story is being built** from this story's start to its commit, and the gate is green at `<start>`. If not, stop and report.

### Plan obligations (not verified when this story was written)
- **P-1.** Establish how the fixture counts moves. `AbstractCursor.moveToPosition` is final and `onMove` is the hook (recalled). If a count needs another way, say so before the build.
- **P-2.** AC-3 needs an MMS that converts completely. Say whether the MMS provider of story U-079's fixture file can be used without editing it.
- **P-3.** That a binary date sorts above every number was checked on desktop SQLite only (U-079's plan, S17). AC-5 does not depend on it, because its cursor throws in any case.
- **P-4.** Keep the shape of the method small: story U-084 changes the comparison of the rows in the same method directly afterwards.

### Implementation constraints
- No agent calls the external programs `diff` or `cmp`; comparisons use `git diff --no-index` or `sha256sum` (decision appendix, Record 18). Scratch work stays outside the repository behind a guard (ruling 116). A re-download that Gradle's verification accepts is not a stop; a verification failure always is (ruling 81).
- No existing test file is edited, no dependency changes, no production seam is added only for a test. The developer commits nothing.

### Planned size
10 tests (9 red, 1 guard), 11 failure injections, about 17 Gradle runs (two gates, one red run, two green runs, one regression run, eleven injections): two developer sessions. A safe place to stop is after the green runs, before the first injection. The plan's figures govern.

### Placement
Sprint 025, after U-078 and before U-073. Order by ruling 119: U-081, U-083, **U-082**, U-084.

## Supporting Documentation

- Bug: `sdlc/artifacts/stories/BUG-031-late-visible-sms-robustness-findings-of-the-u-070-reviews.md` (items 2, 3, 7 row I-6, 9; "Orchestrator rulings"; "Suggested Approach"; its AC-3 to AC-8 and the matching parts of its AC-11 and AC-15, which this story replaces).
- Second part: `sdlc/artifacts/build/sprints/sprint-025/U-084-late-visible-sms-look-back-robustness-part-2.md`.
- Story U-079 and `sdlc/artifacts/build/sprints/sprint-025/U-079/plan.md` (section 2; "The date column"); its `expert-depth-check.md` (item 9).
- `sdlc/artifacts/build/sprints/sprint-024/U-070/`: `plan.md` (2.4 to 2.7, I8), `review-code.md` (L-1, L-5, I-6), `review-security.md` (I1), `qa-results.md` (F-1, F-3).
- Decision appendix `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md`: Record 28 (rulings 92, 94), Record 32 (ruling 116), Record 33 (ruling 119).
- REQ-MODERNIZATION-020 AC-1, AC-7, AC-13, AC-17, AC-18; REQ-MODERNIZATION-015 AC-13 as amended by CR-016. This story changes no requirement.

## Integration Contract References

None. No port, scheduler, preference key or stored format changes.

## Implementation Notes
<!-- Added by agents during build -->

**Orchestrator notes, 2026-12-22 (ruling 132; decision appendix, Record 37): rulings on the plan's scope concerns.**

- **AC-12 is read with AC-11 (the plan's SC-1).** AC-12 words the second look for the marker as a check inside `seedSmsBackupRecord`; an existing lock test calls that method with the marker present and must pass unedited (AC-11). In the planner's simulation the check inside the method lost 150 of 600 record entries in that test. The check is therefore made in a small method beside it, under the record's lock, as IC-1 allows. AC-12 is met when two overlapping first runs seed once, shown by its test.
- **"The first backup after the upgrade" (REQ-MODERNIZATION-020 AC-18)** is read, after a failed seeding, as the first backup whose seeding works (SC-2).
- **Planned size (SC-3):** 17 tests, 12 failure injections, nine re-runs of story U-070's injections, 26 Gradle runs in two sessions. The nine re-runs stay: this story edits the file they anchor in.
- **Two injections change the reaction to a failure, not the query call,** because the direct form does not compile (SC-4).
- **Edits and injections are applied by the plan's two embedded tools and checked against file hashes,** not made by hand (SC-5). The tools write only the files the plan lists.

**Plan gates (2026-12-22): plan review PASS, contract verification PASS, depth check PASS with recommendations, all at iteration 1; Amendment A1 takes the recommendations and observations and changes text and commands only (every embedded file, the nine edits and the 21 injections are byte-equal to iteration 1).** Binding on the developer in addition to the plan's text:

- **Start:** the commit that closes story U-083. The plan's first step re-checks every old text; a mismatch is a stop for a re-anchoring amendment.
- **Planned size:** nine edits in two production files, 17 tests (15 fail first; one on a real in-memory database), 12 failure injections and nine re-runs of story U-070's, 26 Gradle runs in two sessions, both in the work folder session 1 created.
- **The real-database test decides one platform fact:** whether reading a binary date as a number throws. If it does not, the plan's row for it stops the build at the first test step; the Skip fix is then re-planned, not adapted.
- **Known and accepted in this story:** after a failed window query the run backs up no SMS, keeps the watermark, uploads MMS and calls, and succeeds (ruling 92); the only trace is a warning in the log, and a manual backup then shows "Done" and "There were no items to backup" (handed to BUG-032, item 4). After a failed seeding an SMS that becomes visible before the next seeding run can be missed.
- **Not in this story, handed to story U-084:** a provider that dies between two pages of rows (BUG-031, item 11); a read error during the seed's rows; looking for the marker again after a failed seeding.
- **After this story's commit, not before,** the orchestrator applies two document corrections the contract check asked for: a dated note in REQ-MODERNIZATION-020 on "the first backup after the upgrade", and design D14's stop rule excluding runs that log a failed query.

**Orchestrator note, 2026-12-24 (ruling 172; decision appendix, Record 68): the plan is amended (A2, then A3 after a second plan review) and where this note and the notes of 2026-12-22 above differ, this note holds. Binding on the developer in addition to the plan's text:**

- **Start:** the commit that closes story U-083 or a documentation commit on it; both production files are as the plan predicted (start blobs met at `f1c0c52e`); 977 tests at the start.
- **Planned size now:** nine edits in two production files, **18 tests in three new files (16 fail first, 2 guards), 13 failure injections and nine re-runs of story U-070's, 27 Gradle runs in two sessions (4 and 23)**, 995 tests expected at the end. The added test (`UpgradeSeedLockTest`, with injection M-F13) proves a claim the first plan made without proof: while the seeding looks for the marker a second time it holds the record's lock, and another backup's write that starts then has to wait. Scope concern SC-6 is accepted (ruling 172).
- **The work folder is the one the orchestrator's brief names** (ruling 133), for both sessions; it is not made by session 1 in a place of its choice.
- **No Gradle command with `--refresh-dependencies` or `--write-verification-metadata`; a refusal by a repository ends the session** (rulings 136 and 138).
- **Correction of the note above ("Not in this story, handed to story U-084"):** since ruling 139 the three items named there (a provider that dies between two pages of rows, BUG-031 item 11; a read error during the seed's rows; looking for the marker again after a failed seeding) belong to story **U-085**, not U-084 (the plan's SC-7).
- **Not verified before the build:** no test has run on Robolectric. Two are most likely to differ at their first run: the real-database test of a binary date (it decides a platform fact; the plan's row stops the build if it does not throw) and the new lock test. A stop there is a result; no test is adjusted.
- **For the code review:** that the second look for the marker and the seeding's write are under **one** hold of the lock is read, not observed; no test can force two separate holds apart without a hook in the production code (plan review, O-4).

**Orchestrator notes at the close, 2026-12-24 (decision appendix, Record 69; ruling 173).** The story is one commit, `b73d503d`, on start commit `91faada1` (a documentation commit on the commit that closes story U-083): two production files, three new test files (18 tests), one existing test's set-up (977 to 995 tests, 0 failures, 2 skipped), the plan's Amendment A4, the log and the evidence. Two developer sessions, 28 Gradle runs, no repeat; no repository refused.

- **What changed:** the SMS queries of the look-back, of the seeding and of Skip report a failure instead of answering "no SMS". After a failed seeding no marker is stored and the next run seeds again. After a failed look-back query the run takes no SMS and keeps the watermark. A Skip that cannot read the phone's SMS fails and changes nothing. The seeding looks for its marker a second time under the record's lock. Every cursor of the changed paths is closed, also when an exception leaves.
- **Ruling 173 (the stop in the first session).** One existing test, `BackupWorkerIntegrationTest#doWork_skipTag_executesSkipWithoutConnectingToImap`, ran Skip with no `sms` provider at all and passed only because "no cursor" counted as "no SMS". AC-2 makes that a failure on purpose; AC-11 says every existing test passes unedited. AC-11 is read with this one exception: the test registers an empty `sms` provider, so that the premise its own comment states holds; no assertion changed (its comment was also corrected: the stored value with an empty provider is -1, not 0). The whole suite was then run on the fix before any injection: 995 green, no second test affected. Both reviews and QA judged the ruling right on the facts.
- **Failing first and the injections:** 16 of the 18 new tests failed on the unchanged code for the planned reasons; both platform questions were answered yes (reading a binary date as a number throws; it sorts first). 22 injection runs (13 of this story, 9 of story U-070's repeated) were each detected by exactly the planned tests, each restore proven; QA repeated three.
- **The lock:** that the second look for the marker and the seeding's write are under **one** hold of the lock was read by the code review, the security review and QA (`DataTypePreferences.java:174-178`); no test can tell one hold from two. The SMS query runs before the lock is taken.
- **AC-15 (device):** not run: not reachable, as the criterion says. A provider failure or a binary date cannot be produced on the virtual device with the app's own state.
- **Two sentences of the log's runtime claims were narrowed after the code review (W-1),** before the commit: a Skip whose *query* fails is claimed, not one whose seed row cannot be read (story U-085, AC-4); a binary date sorts above the number in the probe, not "every number".
- **What the owner should know:**
  - *Skip when the phone's SMS store does not answer:* until now Skip reported success although it had read nothing, and the next backup would have uploaded every SMS on the phone. Now it fails: the screen shows "Error", nothing is changed, and the next tap on Backup asks again. On an ordinary phone this is hardly ever met; a phone without any SMS is not an error. With a binary date in the newest SMS, trying Skip again does not help. For MMS and calls Skip is unchanged (a failed query there still counts as "nothing found").
  - *A backup whose look-back query fails* takes no SMS, keeps its position, still backs up MMS and calls, and **ends in "Done" and "There were no items to backup"** (ruling 92; BUG-032, item 4). It repeats as long as the query fails; the next backup whose query is answered catches up.
  - *After a failed seeding* (the first backup after the upgrade could not read the SMS store), an SMS that the phone shows late, before the next run that seeds, can be missed for good; the code before this story would have uploaded it, at the price of duplicates (accepted by ruling 132).
  - *Not detectable by any app:* if Android withholds SMS through its app-operations setting, it answers with an empty result, which looks like a phone without SMS.
  - **Found on the way and confirmed on a device (BUG-045):** after every successful backup the screen says "There were no items to backup", also when items were uploaded. The backup is right; the text is wrong. Until BUG-045 is fixed the "Done / no items" of a failed look-back query cannot be told from an ordinary backup.
- **The two document corrections that waited for this commit (H-1 in REQ-MODERNIZATION-020, H-2 in design D14 of DES-MODERNIZATION-014) are not applied by hand:** both documents are approved, and the contract verification asks for H-1 "by change record". They go into one change record together with story U-084's own corrections of D14 and of the requirement, **after U-084's commit** (U-084's corrections describe the code after that story and may not be in the tree before its commit; U-082's contract verification says of H-2 that it "can go with it"). Texts: `sdlc/artifacts/build/sprints/sprint-025/U-082/contract-verification.md`, section 4, with three corrections from the reviews: H-1 is anchored on the longer AC-1 phrase that ends in "uploads it" (the shorter one occurs twice); H-1 also says that after a failed seeding an SMS dated above the old watermark can be missed (code review O-3); H-2's three outcome rows "(i) to (iii) hold" become "(i) to (iv)" (QA).

## Review Findings
<!-- Summarized from workspace artifacts -->

**Closed 2026-12-24.**

| Gate | Verdict | Report | Findings |
|------|---------|--------|----------|
| Plan review, second pass | PASS | `sdlc/artifacts/build/sprints/sprint-025/U-082/plan-review.md` | On Amendment A2; its three "should" taken in Amendment A3 (Record 68) |
| Code review | PASS WITH FINDINGS | `sdlc/artifacts/build/sprints/sprint-025/U-082/review-code.md` | Nothing above Low; no production line to change. The lock is one hold; ruling 173 right on the facts; all 22 injected texts rebuilt, every blob equal. W-1 (Low): two runtime claims worded too widely (corrected before the commit). W-2: no test reads the two backup warnings. W-3: no test sends a `SecurityException` through an SMS query. W-4: U-084's regression set does not name `UpgradeSeedLockTest`. Eight faults named that all 995 tests would pass |
| Security review | PASS WITH FINDINGS | `sdlc/artifacts/build/sprints/sprint-025/U-082/review-security.md` | Nothing Critical or High. Both losses of BUG-031 item 2 closed; the query runs before the lock; no cursor left open; no personal data in the new log lines or reasons. S-1 (Medium, known): a failed window query still ends as "Done" (BUG-032 item 4). S-2 (Low, older): every successful backup shows "no items" (now BUG-045). S-3 (Low, accepted by ruling 132): the loss after a failed seeding. S-4: the owner's text covered Skip only (completed above) |
| QA | PASS | `sdlc/artifacts/build/sprints/sprint-025/U-082/qa-results.md` | 16 of 17 criteria met; AC-15 recorded as "not run: not reachable", not as passed. Its own clean gate (995 tests); three injections repeated with the planned sets and messages. F-1 (Low): a window cursor left open when the forward query throws before a forward cursor exists passes every test (the production code is right there). Package `preferences` read 446 of 549, the second known value |

**Hand-overs recorded at close (orchestrator; decision appendix, Record 69):**

- **To story U-084:** its expected start blobs for the two production files are this story's end blobs (`10f5afba…`, `59575cd3…`); its regression set names `UpgradeSeedLockTest`; one test for QA's F-1; the change record for H-1, H-2 and its own D14 correction comes before its build.
- **To story U-085:** tests that read the two backup warnings (W-2) and that send a `SecurityException` through an SMS query (W-3); the row case of Skip (its AC-4).
- **To story U-086:** BUG-035 item 2 ("with or after U-082"): the worker file was outside this story.
- **To BUG-032 item 4 and the new BUG-045:** what "Done / no items" means.

## Notes

### Rulings (orchestrator, 2026-12-22; decision appendix, Record 33, ruling 119)
- **Q-1 (item 8):** rows are compared with both reads of the record. Carried by U-084.
- **Q-2 (item 9):** Skip fails cleanly on a binary date, with a clear log line and no state change (AC-5).
- **Q-3 (a Reset during a running backup):** the changed outcome is accepted. Carried by U-084; this story does not change it.
- **Q-4 (the split):** two stories, this one and U-084.
- **Q-5 (the order):** U-081, U-083, U-082, U-084; all after U-078 and before U-073.

No question is open.

### Not verified
1. Nothing was run for this story. "Red" and "guard" are derived from the code at `b39a3970`; AC-9 is where they are proved.
2. When the SMS provider returns null or throws in practice, and how long the unneeded read takes on a phone with a large backlog.
3. That Android's `getLong` throws `SQLiteException` for a binary value rests on U-079's plan ("The date column"); it was not read again.
