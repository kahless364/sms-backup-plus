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
  - U-074
  - U-079
  - U-081
  - U-082
  - U-083
change_records: []
related_items:
  - BUG-031
  - BUG-010
  - BUG-021
  - BUG-032
  - U-070
  - U-073
  - REQ-MODERNIZATION-015
  - REQ-MODERNIZATION-020
  - CR-016
  - DES-MODERNIZATION-014
platforms: []
tags:
  - sms-backup
  - look-back
  - watermark
  - restore
  - concurrency
  - duplicate-prevention
  - logging
  - bug-fix
gate_additions: []
id: U-084
title: A restore or a Reset that overlaps a backup no longer loses a late SMS, lowers the SMS watermark or selects a row twice, and the look-back's log line and comments are true
pipeline: ''
domain: modernization
requirement_source: bug:BUG-031
updated_at: '2026-12-24T04:14:12.380Z'
resolution: done
updated_date: 2026-12-24
---

# U-084: A Restore or a Reset That Overlaps a Backup No Longer Loses a Late SMS, Lowers the SMS Watermark or Selects a Row Twice, and the Look-Back's Log Line and Comments Are True

## Story
As the owner of this private, unpublished SMS Backup+ build (its only user),
I want a backup to treat every SMS correctly when a restore or a Reset runs at the same moment, and its log to say what really happened to the watermark,
So that an overlap loses no late SMS and uploads none twice, and I can rely on the log in device checks.

Source: bug BUG-031 (`sdlc/artifacts/stories/BUG-031-late-visible-sms-robustness-findings-of-the-u-070-reviews.md`), with rulings 89, 91 and 92 (decision appendix, Record 28) and ruling 119 (Record 33). The rulings are binding and are not re-decided here.

**Which items of BUG-031 this story carries.** Item 1 is story U-079. Items 2 to 9 are shared by story U-082 and this story, each exactly once:

| Item | Subject | Story |
|------|---------|-------|
| 2, 3, 9 and row I-6 of 7 | Failed queries, cursors, Skip on a binary date, fixtures | U-082 |
| **4** | The restore can lower the watermark; two reads of the watermark in one run | **this story**, AC-1, AC-2 |
| **5** | An interrupted first restore on a phone without a watermark | **this story**: stays a documented limitation (ruling 89); a comment, AC-5 |
| **6** | Untrue comments and one misleading log line | **this story**, AC-4, AC-5 |
| **7, the rows other than I-6** | Smaller observations | **this story**: row I-7 is a comment, AC-5. The bug decides "no action" or "document here" for the others; its table is their record, and nothing in the code changes for them |
| **8** | A restore during a backup with a per-run limit can lose a late SMS | **this story**, AC-3 |

**BUG-031 can be closed when this story is done,** because U-079 and U-082 are done before it starts.

**Not in this story** (none is an acceptance criterion):
- **Story U-082:** failed queries, cursors, the unneeded read of the backlog, Skip on a binary date, and the fixture for provider faults.
- A rule that keeps a backup and a restore, or two backups, from running at the same time (ruling 119, Q-1 of U-082; BUG-032, item 2).
- The six-hour look-back itself, the record's format, the text of any query, the first run without a watermark, the unlocked first-run marker of -1.
- The correction of design DES-MODERNIZATION-014, D14 (hand-over, Notes).

## Acceptance Criteria

**Terms.** `<start>` is the commit this story starts from; `<end>` is its last commit. Line references are at commit `b39a3970`, read with `git show b39a3970:<path>`. U-082 changes `Fetcher` and one method of `Prefs` before this story, and U-074, U-081 and U-083 change the workers, so locate every place by its text; the plan re-anchors at `<start>`. Short names, under `app/src/main/java/com/zegoggles/smssync/`: `Fetcher` = `service/BackupItemsFetcher.java`, `Builder` = `service/BackupQueryBuilder.java`, `Prefs` = `preferences/DataTypePreferences.java`, `BW` = `service/BackupWorker.kt`, `RW` = `service/RestoreWorker.kt`.

"The record" is the stored list of SMS already backed up; "the marker" is the preference that says the record is complete; D is the fixtures' base date. *Window query*: the SMS of the six hours below the watermark (`Builder:188`). *Forward query*: the SMS above it (`Builder:104`).

**Red** = the test fails at `<start>` for the reason given. U-082 changes none of these reasons.

### A. Overlapping operations (items 4 and 8)

- [ ] AC-1 (a restore never lowers the watermark; **red**: the raise at `RW:469-471` compares and writes without the record's lock): Given a restore that has read the SMS watermark for its raise, when a backup commits a higher watermark on a second thread before the restore writes, then the watermark ends at the higher value. The test waits for the second thread for a bounded time only: with the fix that thread waits for the lock and finishes afterwards. A hook on the same thread would prove nothing, because the lock can be re-entered by it. Test `restoreRaise_overlappingBackup`.
- [ ] AC-2 (one run, one watermark; **red**: after a Reset between the two reads, at `Fetcher:51` and `Builder:113`, the run uploads every SMS, and those of the window twice): Given watermark D, two recorded SMS and one late SMS within six hours below D, and one new SMS above D, when a Reset happens at the start of the window query, then that run uploads the late SMS and the new one exactly once each, and neither of the recorded ones. The window query and the forward query of a run use the same watermark value. The next run uploads the two recorded SMS once each, because the Reset has emptied the record and they lie within six hours below the new watermark. Test `resetBetweenTheQueries`. The changed outcome is described under "Changed on purpose".
- [ ] AC-3 (a restore during a backup with a per-run limit; **red**: the old rows use up the limit and the late SMS is never uploaded; item 8): Given a per-run limit of 2, watermark D, SMS at D minus 5 h and D minus 5 h plus 1 min that are uploaded and recorded, and a late SMS at D minus 4 h, when a restore during the backup raises the watermark by 3 h and prunes the record, then over this run and the next one the late SMS is uploaded exactly once, the two old SMS are not uploaded again, and no restored SMS is uploaded. A further run makes no transport call. Two cases: the restore at the start of the forward query, and at the start of the window query. Tests `restorePrunes_duringForwardQuery_lateSmsUploaded`, `restorePrunes_duringWindowQuery_lateSmsUploaded`.

### B. The log and the comments are true (items 5, 6 and 7)

- [ ] AC-4 (the log line; **red** for the late SMS):
  - After an upload that leaves the stored SMS watermark at the confirmed date, the line is today's, character for character: `BackupWorker: watermark advanced for SMS to <date>` (`BW:443`).
  - After the upload of a late SMS that line does not appear. The line is `BackupWorker: append confirmed for SMS dated <date>, watermark stays at <stored>`.
  - MMS and call log keep today's line in every case.
  - All at `Log.DEBUG`, tag `SMSBackup+`, dates only. Test `logLine_lateSms`, with one SMS that advances the watermark, one late SMS and one call.
- [ ] AC-5 (comments, checked by reading; the reviewer ticks each row):

  | Place | What the comment must say |
  |-------|---------------------------|
  | `BW:71`, `:303`, `:308`, `:404`, `:432` | the step after the upload is `setMaxSyncedDateAfterAppend`, not `setMaxSyncedDate` |
  | `BW:429-430`, `:436-438` | for SMS the watermark becomes the higher of the stored and the confirmed date |
  | `Fetcher:66-68` | what protects a row that a restore inserts at the same time, as true after AC-2 and AC-3; the word "never" only if it holds |
  | `Fetcher:51-55` | item 5: without a watermark the record is not consulted, so an interrupted first restore can cause one duplicate; the two reasons why that is kept (BUG-031, Item 5) |
  | `mail/transport/K9MailTransport.java:203-205` | item 7, row I-7: for SMS the caller uses the returned date as the lower bound of the new watermark |
  | `mail/MessageConverter.java:231-232` | the text `[BLOB]` is also used by `SmsBackupWindow.entryOf` and must stay equal to it (left to this story by ruling 103) |

  In `K9MailTransport.java` and `MessageConverter.java` only comment lines change.

### C. Tests and proof

- [ ] AC-6 (failing first): The tests are written and run before the production edit, in a new file (working name `app/src/test/java/com/zegoggles/smssync/service/SmsRecordOverlapTest.kt`). Each fails for the reason in its criterion, not on a compile or fixture error. The overlaps use the `beforeQuery` hook of `ProviderDouble` (`LateVisibleSmsFixtures.kt:111`); the hook on the preferences that AC-1 needs is part of the new file. The output is kept in the story's evidence folder, and the implementation log lists every test with its label.
- [ ] AC-7 (each new test detects something): Each injection below is applied alone by the protocol of story U-070's plan, section I8 (hash first, a write-ahead `APPLYING` line with the expected failing set, one edit, one targeted run, restore from the saved copy, hash and `git status --porcelain -- app/src/main` checked, a `restored` line), and recorded in `mutation-log.md`. No injection is present at a gate, a review or a commit. The plan derives the complete failing set of each row beforehand. Met when every injection is detected and every new test fails under at least one.

  | Id | Injection (one change) | Must fail at least |
  |----|------------------------|--------------------|
  | M-G1 | the restore's raise is taken out of the lock | AC-1 |
  | M-G2 | the forward query reads the watermark again | AC-2 |
  | M-G3 | the rows are compared with the later read of the record only | AC-3, both cases |
  | M-G4 | the rows are compared with the first read of the record only | AC-3, a restored SMS is uploaded |
  | M-G5 | today's log line is written in every case | AC-4 |
  | M-G6 | the new log line is written for every SMS | AC-4 |

- [ ] AC-8 (nothing else breaks): Every existing test passes unedited, in particular the tests of story U-070 (`LateVisibleSmsBackupTest`, `LateVisibleSmsRegressionTest`, `LateVisibleSmsSkipResetRestoreTest`, `LateVisibleSmsOverlapAndGuardsTest`, `BackupQueryBuilderWindowTest`, `SmsBackupWindowTest`, `SmsBackupRecordSizeTest`), of stories U-079 and U-082, `BackupItemsFetcherTest`, `BackupQueryBuilderTest`, `BackupWorkerWatermarkTest`, `BackupWorkerIntegrationTest` and the restore tests. `git diff --name-status <start> <end> -- app/src/test` lists added files only.
- [ ] AC-9 (the mutation targets of story U-070 keep their text): At `<start>` and at `<end>`, each of these whole lines, with its indentation, occurs exactly once in `BackupWorker.kt`: `val confirmedMaxDate: Long = transport.appendMessages(folder, result)`, `if (cursor.type == DataType.SMS) {`, `if (type == DataType.SMS) {`. The same holds in `RestoreWorker.kt` for `preferences.dataTypePreferences.recordRestoredSms(values)` and `val uri = ctx.contentResolver.insert(Consts.SMS_PROVIDER, values)`, and the first still stands before the second. Counted with `git show <commit>:<path> | grep -c -x -F -- '<line>'`.

### D. Scope and gates

- [ ] AC-10 (scope): `git diff --name-only <start> <end> -- app/src/main` lists exactly `Fetcher`, `Builder`, `Prefs`, `BW`, `RW`, `mail/transport/K9MailTransport.java` and `mail/MessageConverter.java`. In `RW` only the raise at `:469-472` changes; in `BW` only the log statement and comments. `git diff --name-only <start> <end> -- build.gradle app/build.gradle k9mail-vendored settings.gradle gradle sdlc/artifacts/design sdlc/artifacts/requirements` prints nothing. There is no new preference key.
- [ ] AC-11 (test counts, REQ-MODERNIZATION-015 AC-13 as amended by CR-016): `git grep -h "@Test" <commit> -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"` is recorded at `<start>` with that commit's id and at the end with the story's last commit. The difference equals this story's new tests, each listed by name; tests from other changes are listed separately and not counted. No fixed count is stated here.
- [ ] AC-12 (gate): `./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport` exits 0 at `<start>` and at the end, with 0 failed tests and no more skipped tests than at `<start>`. No coverage floor is lowered and no test is `@Ignore`d.
- [ ] AC-13 (device: none): The QA record says "not run: not reachable". An overlap within one query cannot be produced on the emulator on purpose. No device step replaces it, and it is not reported as passed.

### Integration Criteria

- [ ] IC-1 (no signature that an existing caller or test uses changes): New methods stand beside the old ones, in `Prefs` and in `Builder`. `buildQueryForDataType` keeps its signature. Checked by `:app:assembleDebug` and AC-8.
- [ ] IC-2 (one way to raise the SMS watermark outside a first run): `git grep -n "setMaxSyncedDate(DataType.SMS" <end> -- app/src/main` finds only the first-run marker in `BW` (`:270` at `b39a3970`). `RW` calls the new locked method.
- [ ] IC-3 (BUG-031 is complete): The implementation log lists items 1 to 9 of the bug, each with the story and the criterion that carries it, before the bug is closed.

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java` (`:45-138`) | The rows are compared with the second read of the record only; the forward query reads its own watermark | Compared with both reads; one watermark per run; two comments |
| `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java` (new methods) | - | The locked raise; a consistent reading of watermark and record |
| `app/src/main/java/com/zegoggles/smssync/service/BackupQueryBuilder.java` (`:104-117`) | The forward query reads the watermark itself | A form that takes the watermark; the query text unchanged |
| `app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt` (`:469-472`) | Raises the watermark without the lock | Calls the locked method; same value, condition and position |
| `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` (`:443`; comments of AC-5) | One log line for both cases | AC-4, AC-5 |
| `app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java`, `mail/MessageConverter.java` | Comments | AC-5, comment lines only |
| `app/src/test/java/com/zegoggles/smssync/service/SmsRecordOverlapTest.kt` (new, working name) | - | AC-1 to AC-4 |

## Existing Behavior to Preserve

- Everything story U-070 delivers: a late SMS is uploaded exactly once, within the per-run limit, oldest first; rows already in the record do not count against the limit.
- Everything story U-082 delivers: failed queries, closed cursors, no unneeded read of the forward rows, Skip.
- Upload first, then save (BUG-010). The SMS watermark, the record and the marker are written in one commit.
- The first run without a watermark is as before (REQ-MODERNIZATION-020 AC-17).
- The text of every query, and the number of queries.
- The restore writes a row's entry before the insert and raises the watermark after it, only to a higher date (REQ-MODERNIZATION-020 AC-16).
- A Reset while no backup is running: the next backup is a first run again (REQ-MODERNIZATION-020 AC-15).
- No address or message text in a log line, an exception message or a preference.

### Changed on purpose: a Reset that lands during a running backup
Accepted by ruling 119 (Q-3 of U-082). **QA does not read this as a regression.**

| The Reset lands | Until now | After this story |
|-----------------|-----------|------------------|
| between the run's two readings of the watermark (within milliseconds) | that run uploads every SMS on the phone, and those of the last six hours twice | that run uploads only what it had come for, once |
| later in the run, before an SMS is uploaded | that run uploads only what it had selected | unchanged |

In both rows the upload after the Reset stores a watermark again. The next backup then uploads the SMS of the six hours below it once more, because the Reset has emptied the record, and older SMS are not uploaded again. To have everything uploaded again, press Reset while no backup is running. If the running backup uploads no SMS after the Reset, the Reset has its full effect. This table is derived from the code at `b39a3970`; AC-2 tests its first row.

## Verification Steps

Run Gradle in a shell without `MSYS_NO_PATHCONV`.

1. **Start conditions** (Technical Context). Record `<start>`, the count (AC-11) and the text counts (AC-9). Run the gate (AC-12).
2. **Failing first (AC-6).** Write the tests; run the new class on the unchanged code. Read the reason of each failure.
3. **Fix** in two parts, with a green run after each: overlaps (AC-1 to AC-3), log and comments (AC-4, AC-5).
4. **Regression (AC-8).** Run the named existing test classes.
5. **Injections (AC-7)**, one at a time. Read `mutation-log.md`: each entry has its write-ahead line, its failing tests and its `restored` line.
6. **End.** Gate (AC-12), then the commands of AC-8 to AC-11 and IC-2. Commands that name `<end>` run on the committed state; before the commit the working-tree form is used and stated as such.
7. **Read** the production diff against AC-5 and AC-10, write the list of IC-3, and record AC-13.

## Platform Work Breakdown

| Platform | Scope | Agent |
|----------|-------|-------|
| Android (Java and Kotlin production code; Kotlin tests with Robolectric) | The fixes, the tests, the injections, the gates | Developer |
| Design text | DES-MODERNIZATION-014, D14 (hand-over, Notes) | Orchestrator |
| Device | None (AC-13) | - |

## Technical Context

### Item 4 and item 6
BUG-031, "Suggested Approach", "Per item", governs both. A locked raise in `Prefs`, which writes only a higher date; one watermark for both queries of a run. For the log line, the stored SMS watermark is compared with the confirmed date, for SMS only, because the stored MMS date is in seconds (`Prefs:68-69`).

### Item 8: how the loss happens, and the ruled fix
**The loss** (read at `b39a3970`). The run reads the record twice: before the queries, to size the limit (`Fetcher:83`), and after them, to filter the rows (`:106`). The restore raises the watermark after one insert (`RW:471`) and prunes the record against it before the next (`Prefs:198`). If that falls between the two reads, rows the first read still held look late, use up the limit and are uploaded again. The real late SMS is then more than six hours below the raised watermark.

**The fix (ruling 119).** The rows are compared with both reads together: a row that was recorded when the run began, or is recorded now, is never late. The watermark and the record are read as one consistent pair at the start of the run. Restored rows are still recognised by the second read.

**Assessed and not chosen: no backup while a restore runs, and the reverse** (BUG-031 asks to assess it first). One of the two would have to wait or give up. A restore can run for hours, and a first backup too. A backup that asks for a retry instead would run into the retry cap of story U-081. It would also need a rule in the scheduler contract. It can still be decided with BUG-032, item 2.

**What stays.**
- If more genuinely late SMS wait than the limit allows, and a restore raises the watermark by hours at that moment, those left for the next run can fall out of the six hours. That is the accepted limit of the look-back, measured from the watermark (ruling 91). It also happens when the restore runs just after the backup.
- If a restore raises the watermark between the two queries, the forward query still selects from the lower value. The restored rows are in the second read and are dropped; one whose entry was already pruned could be uploaded once. Decision DP-5 of story U-070 prefers that duplicate to a loss.

### Start conditions (each with a stop rule)
1. **Stories U-074, U-079, U-081, U-083 and U-082 are done and committed.** U-082 has rewritten parts of the method this story changes; the others have changed `BW`, `RW` and the reader in `SmsBackupWindow.java`. If one is not closed, stop and report.
2. **The places are as described:** `Fetcher` still reads the record once before and once after the queries; `Builder` still reads the watermark in the forward query; `RW` still compares and writes the raise directly after the insert; `BW` still has one `watermark advanced` line. If one differs, stop for a re-anchoring amendment.
3. **No other story is being built** from this story's start to its commit, and the gate is green at `<start>`. If not, stop and report.

### Plan obligations (not verified when this story was written)
- **P-1.** Read `LateVisibleSmsOverlapAndGuardsTest.kt` against the new behaviour. Its restore test allows each phone row one or two uploads and no upload of a restored row (`:142-172`), so it should pass unedited. Its comment on the accepted duplicate then describes a case that no longer occurs; the comment is recorded, not edited.
- **P-2.** Establish that the hook of AC-1 (a preferences wrapper that starts the second thread when the restore reads the watermark) fails on the unlocked code in every run, not only in most. The follow-up tests of story U-070 needed in-memory preferences for that (`LateVisibleSmsOverlapAndGuardsTest.kt:180-182`).
- **P-3.** For AC-3, derive the red result by hand for both cases. The bug's probe ran only the first one, and its code was removed. If the second case is not red at `<start>`, label it a guard and say why.
- **P-4.** Say whether a test can reach a restore that falls between the reading of the watermark and the first reading of the record (`Fetcher:51`, `:83`). If the preferences hook of AC-1 can do it, add the test; if not, the consistent pair is proved by reading and recorded so.
- **P-5.** Confirm that U-082's test `forwardRowsNotRead` still holds when the rows are compared with both reads.

### Implementation constraints
- No agent calls the external programs `diff` or `cmp`; comparisons use `git diff --no-index` or `sha256sum` (decision appendix, Record 18). Scratch work stays outside the repository behind a guard (ruling 116). A re-download that Gradle's verification accepts is not a stop; a verification failure always is (ruling 81).
- No existing test file is edited, no dependency changes, no production seam is added only for a test. The developer commits nothing.

### Planned size
5 tests (all red; a sixth if P-4 allows it), 6 failure injections, about 12 Gradle runs (two gates, one red run, two green runs, one regression run, six injections): one to two developer sessions. A safe place to stop is after the green runs, before the first injection. The plan's figures govern.

### Placement
Sprint 025, after U-078 and before U-073. Order by ruling 119: U-081, U-083, U-082, **U-084**.

## Supporting Documentation

- Bug: `sdlc/artifacts/stories/BUG-031-late-visible-sms-robustness-findings-of-the-u-070-reviews.md` (items 4 to 8; "Orchestrator rulings"; "Suggested Approach"; its AC-9 and AC-10 and the matching parts of its AC-15, which this story replaces).
- First part: `sdlc/artifacts/build/sprints/sprint-025/U-082-late-visible-sms-look-back-robustness.md`.
- `sdlc/artifacts/build/sprints/sprint-025/U-079/plan.md` (SC-3, the comment in the converter).
- `sdlc/artifacts/build/sprints/sprint-024/U-070/`: `plan.md` (2.4 to 2.7, I8), `review-code.md` (M-1, L-2, L-4, I-7), `qa-results.md` (F-5), `evidence/followup-tests-log.md` (the probe of item 8).
- Decision appendix `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md`: Record 28 (rulings 89, 91, 92, 95), Record 30 (ruling 103), Record 32 (ruling 116), Record 33 (ruling 119).
- REQ-MODERNIZATION-020 AC-7, AC-10, AC-12, AC-15 to AC-17; REQ-MODERNIZATION-015 AC-13 as amended by CR-016. This story changes no requirement.

## Integration Contract References

None. No port, scheduler, preference key or stored format changes.

## Implementation Notes
<!-- Added by agents during build -->

**Orchestrator note, 2026-12-22 (decision appendix, Record 35, ruling 124): this story also carries item 10 of BUG-031** (added after this story was written; `sdlc/artifacts/stories/BUG-031-late-visible-sms-robustness-findings-of-the-u-070-reviews.md`): with a per-run limit, rows above the watermark that share a key already in the record are selected and rejected on every run and can keep later SMS from being selected. The plan establishes it by a failing test first (a per-run limit of 1 and two such rows), decides the fix with item 8 (the selection and the two reads of the record), and adds one test that runs the message converter on a real binary cell from an in-memory database, as story U-079's database test does for the key reader. If the plan finds that item 10 makes the story too large for two sessions, it says so as a scope concern before the build.

**Orchestrator note, 2026-12-22 (ruling 135; decision appendix, Record 39): further hand-overs to this story from the plan gates of story U-082.** Where this story's item table and IC-3 list the items of BUG-031 it carries, read them with items 10 and 11 added. (1) **Item 11:** a provider that dies between two pages of rows gives a partial read that looks complete; the planner of U-082 read in the platform's source that the cursor's count is the number the provider sent with the cursor and does not fill a window, so comparing it with the rows actually read is cheap: the plan decides whether that detects the case. (2) A read error during the seed's rows is treated like a failed query. (3) After a failed seeding the marker is looked for again. (4) One line this story anchors on moved in U-082 (the second read of the record; U-082's plan, section 2.5, names it). If these make the story too large for two sessions, the plan says so as a scope concern before the build.

**Orchestrator notes, 2026-12-22 (ruling 139; decision appendix, Record 41): the plan's scope concerns.**

- **The story is split (the plan's SC-1).** This story keeps its own 13 acceptance criteria and item 10 of BUG-031 (the per-run limit and rows that share a key). A third story (U-085, to be written) takes what the two notes above added beyond that: item 11 (a short read taken for a complete one), a read error during the seed's rows, looking for the marker again after a failed seeding, the test that runs the message converter on a real binary cell, and the test comments story U-081 handed over. BUG-031 closes with that story, not with this one. Where this story's text says BUG-031 can be closed when it is done, read: when story U-085 is done.
- **The comment and log-line corrections stay in this story** (they are its AC-4 and AC-5).
- **Item 10's fix drops the `LIMIT` of the forward query in one rare state** (while the record holds an entry above the watermark) and applies the per-run limit after filtering; the story's sentence that every query text is preserved is read with this exception. The watermark is not touched by the fix.
- **Planned size (as amended after the plan gates, Amendments A1 to A6; A4 to A6 change text only):** 32 edits in seven production files, 20 tests (16 failing first, 4 guards), 18 failure injections and eight re-runs of story U-070's, 31 Gradle runs in two sessions (13 and 18) in one work folder. One method becomes package-private and gains a parameter. In `DataTypePreferences` new methods stand beside the old ones, and five existing methods that add to the record now prune it through a new private method that first tells the running backups; their signatures and the values they store are unchanged.
- **What stays possible after this story** (as the plan stands with Amendment A6; the earlier wordings were not exact)**.** With a per-run limit (the default is none), an SMS that has to wait because other SMS took the places of the limit is lost if a restore raises the watermark by six hours or more past it before the next backup, or if the running backup itself uploads an SMS six hours or more above it (the accepted limit of the look-back, ruling 91). Without a limit the same can happen to SMS that are left when an upload stops. Two backups that run at the same time can each upload an SMS that both had already chosen. A restored SMS is no longer uploaded when a restore overlaps a backup that looks back. What is lost that today's code keeps: see the note on rulings 145 to 162.
- **Found by the planner, outside this story (BUG-031, item 12):** on a first run with a per-run limit, SMS backup never begins if the oldest SMS are ones the converter rejects and there are at least as many as the limit. Read in the code and seen in the planner's simulation; carried by story U-085.
- **After this story's commit** the orchestrator corrects design D14 as the plan's hand-over text gives it (by change record).

**For the owner, in short (2026-12-23; the plan's Amendments A5 and A6).** With your settings (no limit per backup) the new code misses an SMS that today's code would have saved only if all this meets: a restore, or a second backup, writes in the very moments in which a backup picks its SMS; one of the backups is then cut off within its first few uploads, or the SMS appears on the phone late while another backup starts; and the SMS is dated six hours or more before one that was backed up or restored ahead of it. Without a restore this concerns only SMS that the phone itself held back for about six hours or more, or, more rarely still, one of two SMS with exactly the same time.
Today's code loses SMS in the same situations, and more often: in 1,139,417 cases on a computer, built to provoke losses, the new code did worse in 506 and better in 90,606. That is no forecast for your phone. A missed SMS stays on the phone, but nothing tells you that it is not in the backup.
*What you can do.* **Back up before you restore:** switch auto backup off, press Backup and wait until it is done, restore, then switch auto backup on again. Then no SMS is waiting that the restore could pass over. If you think an SMS is missing, press "Reset" while no backup runs: the next backup saves everything on the phone once more. That puts a second copy of every message into the mailbox, MMS and calls included if you back them up, and can take hours; a later restore is not harmed by it. After the next planned change (backups wait for one another) only cases beside a restore are left.

**Orchestrator notes, 2026-12-22 (rulings 143 and 145; decision appendix, Record 43): after the plan gates.**

- **The loss the depth check found is cured (rulings 143, 146 and 150; the plan's Amendments A2 and A3).** The plan's first text would have lost an SMS that today's code uploads (a per-run limit; restored rows arriving during the window query). Now a running backup hears of every entry written to the record while it chooses its SMS, also of one that is pruned at once, and if the watermark is raised meanwhile it takes and uploads first the SMS today's code would have taken. The run that seeds the record, and an upload that stops halfway, are cured as well. The cases the gates named are fixed cases of the plan, and six of them are tests.
- **Rulings 145, 146, 150, 151, 153, 155, 157 and 162 (decision appendix, Records 43, 44, 46, 47, 49, 50, 52 and 53): what is lost that today's code keeps.** An absolute bound cannot be met (ruling 150), and the selection rule is frozen (ruling 153). The planner compared today's code and the new code in 2,280,000 orders of events without a Reset, with the real fetch, preference, query, record and cursor classes; every backup ran the real fetch path in its own thread on one shared clock, and each upload took time. They were built to provoke losses; their numbers are not probabilities. *Without a per-run limit (the default):* 407 of 1,139,417 lose more and 99 another SMS, 90,606 lose fewer. *With a limit:* 1,912 of 1,140,583 lose more and 162 another SMS, 81,374 lose fewer. The root is one: where today's code uploads an old SMS once more, the new code has already uploaded a newer one, and the watermark stands higher. This begins, in all but a few of the orders, with a restore or **another backup** that writes within the milliseconds in which a backup chooses its SMS. The SMS is then lost in one of four ways, always because it lies six hours or more below the watermark. (A) Only with a limit: the other operation writes in the microseconds in which today's backup reads the watermark and the record at its start. (B) The upload ends early: the connection breaks, Android stops the backup, or its process dies. (C) The SMS becomes visible after a backup has asked; with a limit, or without one if (B) or (D) comes in addition. (D) Another backup chooses its SMS while this one is choosing or uploading, or after it while a restore is still at work; with a limit, or without one if (B) or (C) comes in addition. **Without a limit and without a Reset nothing is lost that today's code keeps if no upload ends early and no SMS becomes visible after a backup has asked** (0 of 526,441 orders, whatever other backups did). **Two backups can overlap without the owner doing anything:** with auto backup on, a scheduled one beside one triggered by a message, and either beside one that another app starts, because each has its own name in WorkManager and nothing keeps them apart (BUG-032, item 2). A restore runs only when the owner starts it; without one, an SMS was lost only if it had become visible late, or if another backup uploaded an SMS with exactly the same date while a backup was choosing (the latter only with a limit, or if an upload ended early). An early end is not only a failure: a further message can replace a backup that is uploading, if that backup began about a quarter of an hour late. The next story, "backups wait for one another" (ruling 157), leaves only the cases beside a restore. Ruling 162 confirms the four kinds on this wording for the build of this story, subject to the gates' last re-check of the text and to the owner, who may choose otherwise before the build. Orders with a Reset in the middle of a running backup fall under ruling 149.
- **For QA: the table "Changed on purpose" is read with four additions (the plan's SC-7 and SC-9).** (a) A Reset between the forward query and the last reading of the record behaves as the first row: recorded SMS are no longer uploaded again (`resetDuringTheForwardQuery`). (b) In the one backup that seeds after an upgrade, a Reset during the seeding is followed by the seed's write, so the next backup does not repeat the last six hours. (c) If the running backup uploads only late SMS after the Reset, the watermark is the date of the last of them; the next backup repeats the SMS above that date and those of the six hours below it. In these three nothing is lost. (d) After a Reset in the middle of a backup, today's code often uploads every SMS on the phone again, and so also catches SMS that would otherwise be missed: one that becomes visible at that moment, one already out of reach, or one that was still waiting (because of a per-run limit, or because the next backup counts it as backed up). The new code can miss such an SMS (ruling 149). With a per-run limit it can also back up an SMS one backup later than today; if a restore raises the watermark by six hours or more past that SMS before then, it is lost.
- **Hand-overs after this story's commit, by change record, not before:** eight corrections of design D14 and a dated note on REQ-MODERNIZATION-020 (the plan's sections 10.2 and 10.3). Nothing of them is committed or left in the working tree between the story's start and its commit.
- **Outside this story:** a long upload that passes the end of a cursor window can skip one SMS when an earlier-dated SMS is deleted meanwhile (older than story U-070; read in the SDK source, not run; also concerns MMS and calls): to be raised as a bug of its own. The plan's section 10 is the brief for story U-085 (eleven items). Two candidates for later stories come out of the plan's gates: a running backup that notices a Reset, stores nothing and ends (the plan's section 10, item 12); and a root cure for SMS left waiting under a per-run limit — a second stored date, "everything up to here is settled", that only a backup moves, so that a raise of the watermark can no longer put a waiting SMS out of reach (it needs the record kept beyond six hours, probably in a file or database, and changes to the requirement and the design; a story of its own).

**The plan is through its gates (2026-12-23): iteration 1 with Amendments A1 to A6 — plan review PASS (on A6), contract verification PASS and depth check PASS with recommendations (on A5; A6 changes text only).** Six gate rounds; the code, tests and tools are those of Amendment A3 (32 edits in seven production files, 20 tests, 18 failure injections, eight re-runs, 31 Gradle runs in two sessions). What the gates leave for the build:

- **Nothing has run on Robolectric yet.** The planner's and the reviewers' results come from simulations with the real fetch, preference, query, record and cursor classes, with the upload loop and the storage stood in. The first real run of the 20 tests is the failing-first step of the build; it comes before any production edit and stops the build if the analysis is wrong.
- **The statement of what is lost that today's code keeps** (the notes above) was confirmed by two independent generators at realistic timing (the plan review: no loss outside kinds A to D in 2,500,000 orders; the corrected sentence for the default settings 0 of 522,160; without a restore only late-visible SMS or one of two SMS with exactly the same date, 0 of 715,041 orders otherwise). The selection rule is frozen (ruling 153).
- **The story that follows this one, "backups wait for one another" (ruling 157),** is written from the plan's section 10.6; the root cure (a second stored date) has its brief in 10.5; story U-085 takes section 10's items. After this story's commit: the corrections of design D14 and the dated note on REQ-MODERNIZATION-020 (the plan's 10.2 and 10.3), by change record.
- **For the owner before the build:** the text "For the owner, in short" above, and the choice ruling 162 leaves open (the four kinds accepted for the build unless the owner says otherwise).

**Orchestrator note, 2026-12-24 (story U-083 closed; its QA finding Q-2; binding for this story's planning and for what the owner is told):** the advice "For the owner, in short" above says: switch auto backup off, press Backup and wait until it is done, restore, then switch auto backup on again. Since U-083, switching auto backup off cancels the automatic backups that are waiting and **lets one that is already running finish; nothing on the screen shows that run**, and it cannot be stopped there. A Backup or a Restore started in that time runs beside it. The advice therefore needs a sentence when it is given to the owner: after switching off, an automatic backup that was already running goes on to its end unseen (seconds to minutes on a store that is backed up already; a first backup can take much longer); the manual Backup of the advice then runs beside it, and after story U-086 waits for it. This story's plan expects `BackupWorker.kt` at U-083's end blob `ced4ea5341d4608f2ab945f770ec76e10c553c28`, which is the committed one.

**Handed over by story U-082 at its close (2026-12-24; decision appendix, Record 69). Binding for this story's planning:**

1. **Start blobs:** `service/BackupItemsFetcher.java` `10f5afbab75dddf79ad682bba122b7d337624ba4` and `preferences/DataTypePreferences.java` `59575cd3494a4d7ad258f5808a8bdb47a1132068` (U-082's end blobs, as this story's plan expects); `service/BackupWorkerIntegrationTest.kt` is now `2572525b…` (one test's set-up was corrected under ruling 173).
2. **The regression set names `UpgradeSeedLockTest`** (U-082's lock test; code review W-4, QA) and `SmsProviderFaultsTest`.
3. **One test this story adds** (U-082 QA, F-1): the window cursor is closed when the forward query throws before a forward cursor exists. Left open there, all tests of U-082 pass; the production code is right today, and this story edits that method.
4. **One change record after this story's commit** (corrected the same day: the first wording of this point said "before this story's build", which contradicts this story's own notes above: its corrections of design D14 and its note on REQ-MODERNIZATION-020 describe the code after this story and may not be in the tree between its start and its commit). That change record also carries U-082's two document corrections, which wait until then: H-1 in REQ-MODERNIZATION-020 and H-2 in design D14 of DES-MODERNIZATION-014, with the three corrections named in U-082's close-out notes. U-082's contract verification foresaw this ("H-2 can go with it"). Until then design D14 and the requirement read as before U-082; this story's plan anchors its own corrections in those texts as they are.
5. **U-082's plan was amended four times after its gates; this story's plan was written before them.** Before the build it gets the same refresh U-082's got (the start state, the newer session rules, the runtime claims each with a probe, a search for existing tests that the change turns red: U-082 stopped on one, ruling 173).

**Orchestrator note, 2026-12-24 (ruling 174; decision appendix, Record 70): the plan is amended (A7, then A8 after a plan review) and where this note and the earlier notes differ, this note holds. Binding on the developer in addition to the plan's text:**

- **Start:** the commit that closes story U-082 or a documentation commit on it; all seven production files are at the plan's start blobs at `1c35323b`; 995 tests at the start (2 skipped).
- **Planned size now:** the production edits of Amendment A6, unchanged (the seven end blobs are the same); **22 tests (17 fail first, 5 guards), 20 failure injections and eight re-runs of story U-070's, 33 Gradle runs in two sessions (4 and 29)**, 1017 tests expected at the end. Two tests were added by Amendment A7: the guard that the window cursor is closed when the forward query throws before a forward cursor exists (U-082's QA, F-1; injection M-G19), and a lock test for a claim the plan had made without proof (a backup's look at the known entries waits for a write in progress; injection M-G20; scope concern SC-12, accepted by ruling 174).
- **The whole unit-test suite runs on the complete change at I3,** before the pristine copies and the injections. By the planner's and the reviewer's reading no existing test is affected; if one fails there, the build stops and the orchestrator rules (the lesson of U-082, ruling 173). No existing test is edited without a ruling.
- **The work folder is the one the orchestrator's brief names** (ruling 133). **No Gradle command with `--refresh-dependencies` or `--write-verification-metadata`; a refusal by a repository ends the session** (rulings 136, 138).
- **The document corrections after this story's commit are now twelve, in one change record:** ten in design DES-MODERNIZATION-014 (D14) and two dated notes in REQ-MODERNIZATION-020; they include U-082's H-1 and H-2 (the plan's sections 10.1 to 10.3; SC-13, accepted by ruling 174). Where the notes above say "eight corrections of design D14 and a dated note", read ten and two. Nothing of them is in the tree between this story's start and its commit.
- **The advice "For the owner, in short" above is replaced at the close** by the text of the plan's section 10.4, which adds what cannot be seen on the screen: what a backup did (BUG-045), an automatic backup that was already running when auto backup was switched off (story U-083), and a backup another app starts.
- **Not verified before the build:** none of the 22 tests has run on Robolectric. A test that does not behave as planned at its first run stops the build; no test is adjusted.
- **For the code review:** that the readings at a backup's start, and the raise of the watermark, each happen under one hold of the record's lock is read, not observed (plan 11a, "Not claimed").

**Orchestrator notes at the close, 2026-12-24 (decision appendix, Record 71; ruling 175).** The story is one commit, `9b7618d4`, on start commit `7f1dbd1d` (a documentation commit on the commit that closes story U-082): seven production files (two of them comment lines only), one new test file with 22 tests (995 to 1017, 0 failures, 2 skipped); no existing test changed. Two developer sessions, 33 Gradle runs, no repeat; no repository refused.

- **What changed:** a backup reads its watermark, its marker and its record under the record's lock and is told of every entry written while it chooses its rows; a restore only raises the SMS watermark, under the same lock; a Reset or a restore that begins during a backup's first reading waits for it; rows that are already recorded take no place of the limit per backup, and no row is selected twice; the log line for a late SMS says what happened.
- **Failing first and the injections:** 17 of the 22 new tests failed on the unchanged code for the planned reasons, three of them showing the defects themselves (a watermark left an hour too low after an overlapping restore; two recorded SMS uploaded again after a Reset between two readings; a late SMS missing after a restore pruned the record). The whole suite ran green on the complete change before any injection; no existing test was affected. 28 injection runs (20 of this story, eight of story U-070's repeated) were each detected by exactly the planned tests and messages; QA repeated four and added two faults of its own, one detected.
- **The lock:** that `beginSmsSelection` and `raiseSmsWatermark` each hold the record's lock once for all their steps was read by the code review, the security review and QA; no test can tell one hold from two. No provider query runs under the lock.
- **What was seen failing only in part** (the log's "Limits" lines; judged by the code review to hide no fault that matters): of "a backup is told only while it chooses" the first of five checks; of two claims what the next backup uploads; of the log-line claim the MMS and call lines; of "every entry written meanwhile is heard" the seeding alone, the other four writing methods together.
- **AC-13 (device):** not run: not reachable, as the criterion says. An overlap within one query cannot be produced on the virtual device on purpose.
- **Ruling 175 (QA's O-1).** One very narrow order ends worse than before and is not covered by the wording of ruling 162's four kinds: a restore has read the watermark for its raise; in that instant a backup stores an upload dated much later; an SMS dated in between becomes visible only after that backup has asked. Before, the restore then set the watermark back and the next backup found the SMS by accident; now the watermark stays and the SMS is out of the look-back's reach. It needs no limit, no broken upload and no second backup. Accepted: AC-1 demands exactly this end value, the old code kept the SMS only through the defect this story removes, and an SMS that appears eight hours below the watermark is outside what the look-back promises (ruling 91). The list of accepted kinds is read with this fifth, and the owner is told (below). Derived from the code by QA; not run.
- **Found on the way, older than this story and unchanged by it: BUG-046** (medium): one SMS dated far in the future raises the watermark to that date, every later SMS is then left out without a sign, and Reset alone does not cure it.

**For the owner, in short (2026-12-24; this text replaces the paragraph of 2026-12-23 above; the plan's section 10.4 with the additions the security review and QA asked for).**

With your settings (no limit per backup) the new code misses an SMS that the code before it would have saved only if all this meets: a restore, or a second backup, writes in the very moments in which a backup picks its SMS; one of the backups is then cut off within its first few uploads, or the SMS appears on the phone late while another backup starts; and the SMS is dated six hours or more before one that was backed up or restored ahead of it. Without a restore this concerns only SMS that the phone itself held back for about six hours or more, or, more rarely still, one of two SMS with exactly the same time. One more order was found at the close (ruling 175): a restore and a backup write in the same instant, and an SMS dated between what the two of them saved shows up on the phone only afterwards.

The code before this story lost SMS in the same situations, and more often: in 1,139,417 cases in a model on a computer, built to provoke losses (the planner's model, run outside the build; not a test of the app), the new code did worse in 506 and better in 90,606. That is no forecast for your phone. A missed SMS stays on the phone, but nothing tells you that it is not in the backup.

*What to do: back up before you restore.* Switch auto backup off; press Backup and wait until the screen says "Done"; restore; switch auto backup on again. Then no SMS that this backup could read is still waiting for the restore to pass over it. Do it when no automatic backup is due, some time after the last one. **On a phone that has never been backed up, back up first: a restore before the first backup passes over the phone's own older messages, and they are then never saved.**

*What you cannot see.* (1) What the backup did: after every successful backup the screen says "There were no items to backup", also when messages were uploaded. That line is wrong at present (BUG-045). A backup that could not read the phone's SMS ends as "Done" too. Only the mailbox shows what arrived. (2) An automatic backup that was already running when you switched auto backup off: it goes on to its end, normally within seconds to minutes, a first backup much longer, and the screen neither shows it nor stops it. (3) A backup that another app starts: through "3rd party integration" if you have switched that on, and, also with it off, by opening this app's main screen with a request to back up.

*The worst case.* Your Backup, or the restore, runs beside such an unseen backup. Then a message can land in the mailbox twice or, very rarely, be missed as described above. Once "backups wait for one another" is built (story U-086), your Backup waits for the one that is running; a restore still does not.

*If you think an SMS is missing,* press "Reset" while no backup runs, and mind the unseen ones here too: switch auto backup off and wait a while first, because a backup that is still running takes away part of the Reset's effect. The next backup then saves everything on the phone once more. That puts a second copy of every message into the mailbox, MMS and calls included if you back them up, and can take hours; a later restore is not harmed by it. **Two cases in which Reset does not help:** an SMS on the phone that is dated in the future (delete it first, then Reset: BUG-046); and a change of the mail account while a backup is still running (that backup stores its position again, and the new mailbox then never gets the older SMS: wait until no backup runs before you disconnect; story U-085 and BUG-033).

## Review Findings
<!-- Summarized from workspace artifacts -->

**Closed 2026-12-24.**

| Gate | Verdict | Report | Findings |
|------|---------|--------|----------|
| Plan review of Amendment A7 | PASS | `sdlc/artifacts/build/sprints/sprint-025/U-084/plan-review.md` | No blocker; three "should", all wording, taken in Amendment A8 (Record 70) |
| Code review | PASS WITH FINDINGS | `sdlc/artifacts/build/sprints/sprint-025/U-084/review-code.md` | Nothing above Low; no production line to change. The lock read and right in both methods; no provider query under it. Six traced cases end better or the same, apart from the accepted kinds and a Reset during a backup (ruling 149). W-1 (Low): the waiting document corrections C-4 and C-11 state the order of upload more simply than the code has it (to correct before the change record). W-2, W-3 (Low): two test gaps (the `raised == watermark` condition; the lock in Skip and at the end of a selection). Seven faults named that all 1017 tests would pass; all 28 injected texts recomputed |
| Security review | PASS WITH FINDINGS | `sdlc/artifacts/build/sprints/sprint-025/U-084/review-security.md` | Nothing Critical or High; backups more complete than before; no upload loop, no deadlock, no new way in, no change of the stored format. S-1 (Medium, older, unchanged): an SMS dated in the future stops the SMS backup for good (now BUG-046). S-2 (Low): the accepted kinds; no practical way for a remote sender to cause one. S-3 (Low, mostly older): a backup still uploading during a Reset or an account disconnect stores the watermark again. S-4 (Low): the owner's text (completed above). S-5 (Low, older): another app can start and cut off backups |
| QA | PASS | `sdlc/artifacts/build/sprints/sprint-025/U-084/qa-results.md` | 15 of 16 criteria met; AC-13 recorded as "not run: not reachable", not as passed. Its own clean gate (1017 tests); four injections repeated; two own faults, one undetected (F-1, Low: the count of rows above the watermark dropped at `BackupItemsFetcher.java:152`; it matters only with a limit per backup). O-1: the narrow order of ruling 175. All twelve waiting document corrections found once each |

**Hand-overs recorded at close (orchestrator; decision appendix, Record 71):**

- **One change record, next:** the twelve document corrections of the plan's sections 10.1 to 10.3 (ten in design D14 of DES-MODERNIZATION-014, two dated notes in REQ-MODERNIZATION-020; story U-082's H-1 and H-2 among them), with the code review's rewording of C-4 and C-11 (W-1) and a half-sentence for the order of ruling 175.
- **To story U-085:** the start blobs `service/BackupItemsFetcher.java` `a48a5138…` and `preferences/DataTypePreferences.java` `4c62b6bc…`; a test for QA's F-1; the account-disconnect case in its SC-5 (security review S-3); BUG-031's items 11 and 12 and the three leftovers of ruling 139.
- **To story U-086:** tests for W-2 and W-3; the kinds of loss it removes (a second backup) and the one it does not (beside a restore).
- **To BUG-033** (a backup running at a disconnect stores the watermark again), **BUG-032 and BUG-035** (another app starts and cuts off backups), **BUG-046** (raised).

## Notes

### Rulings (orchestrator, 2026-12-22; decision appendix, Record 33, ruling 119)
The questions were asked in story U-082, before the split.
- **Q-1 (item 8):** yes; the rows are compared with both reads of the record (AC-3).
- **Q-2 (item 9):** carried by U-082.
- **Q-3 (a Reset during a running backup):** the changed outcome is accepted ("Changed on purpose", AC-2).
- **Q-4 (the split):** two stories, U-082 and this one.
- **Q-5 (the order):** U-081, U-083, U-082, U-084; all after U-078 and before U-073.

No question is open.

### Hand-over to the orchestrator
DES-MODERNIZATION-014, D14, Run A, outcome "Measured not affected" (`:1452`) reads the line "watermark advanced" as proof that the watermark had not passed the message. After this story there are two lines: "watermark advanced" means the released row carries a later date, and "watermark stays" means the watermark had passed it. The design should name both and say which build Run A uses (ruling 95; BUG-031, "Hand-over to the orchestrator: design D14"). Step M3 (`:1407`) and condition (iii) (`:1443`) need no new wording; the line numbers cited there have moved.

### Not verified
1. Nothing was run for this story. "Red" is derived from the code at `b39a3970`; AC-6 is where it is proved.
2. The fix of item 8 and the table on the Reset were checked by following the code by hand, not by a test.
