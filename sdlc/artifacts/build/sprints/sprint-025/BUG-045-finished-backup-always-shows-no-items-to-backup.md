---
type: bug
status: done
sprint: '025'
artifact_type: bug
severity: medium
priority: medium
complexity: low
parallel_eligible: true
iteration: 1
requirements: []
design_docs: []
integration_contracts: []
dependencies: []
related_items:
  - BUG-032
  - U-082
platforms: []
tags: []
id: BUG-045
title: After a finished backup the screen always says "There were no items to backup", also when items were uploaded
domain: build
origin: code-review
updated_at: '2026-12-24T20:24:51.578Z'
resolution: done
updated_date: 2026-12-24
---

# BUG-045: After a Finished Backup the Screen Always Says "There were no items to backup", Also When Items Were Uploaded

## Description

When a backup that the main screen observes finishes with success, the status shows "Done" and below it "There were no items to backup.", whatever the backup uploaded. The line "Successfully backed up N item(s)." is never shown, and neither is "Maximum of N items per backup reached. Restart backup to continue."

The backup itself is right: the messages are uploaded and the watermark is advanced. Only the status text is wrong. The defect is older than story U-082 and has nothing to do with its change; it was found by reading in the reviews and QA of U-082 (security review S-2, code review, QA item 6) and then confirmed on a device by the orchestrator.

**Why it is more than a wrong word.** Since story U-082 a backup whose look-back query got no answer from the phone takes no SMS, keeps the SMS watermark and ends without an error (ruling 92): the screen shows "Done" and "There were no items to backup." (BUG-032, item 4). As long as *every* finished backup shows that line, the owner cannot tell a backup that uploaded messages from one that could not read them, and "Maximum of N items per backup reached" (the hint to start the backup again) is never seen by an owner who has set a limit per backup.

## Steps to Reproduce

1. On a phone or virtual device with the app configured for a mail account, receive one SMS that is not backed up yet.
2. Open the app and tap "Backup" (before an automatic backup takes the message).
3. Wait until the status shows "Done".
4. Read the line below "Done".

## Expected Behavior

"Successfully backed up 1 item." (the plural form for more; "Maximum of N items per backup reached. Restart backup to continue." when the run stopped at the configured limit; "There were no items to backup." only when the run uploaded nothing).

## Actual Behavior

"There were no items to backup."

## Evidence

**Device observation, 2026-12-23 (orchestrator; Android virtual device `Pixel_9_Pro`, SDK level 36; the app at story U-083's end build, whose `MainViewModel.kt` is the one at this record's commit).** One SMS sent to the device, "Backup" tapped four seconds later. The app's log (fixed lines only):

```
WorkManagerScheduler.scheduleManual: enqueued MANUAL with Constraints.NONE
BackupWorker.doWork: starting backup, type=MANUAL, attempt=0
BackupWorker: starting backup (1 messages)
BackupWorker: sending 1 SMS message(s) to server.
BackupWorker: backup complete, backedUp=1
WM-WorkerWrapper: Worker result SUCCESS for Work [ … tags={ com.zegoggles.smssync.service.BackupWorker, MANUAL } ]
```

On the screen afterwards, read from the view hierarchy by exact label: "Done" present once; "There were no items to backup." present once; "Successfully backed up 1 item." absent; "Error" absent.

**The code.** `activity/MainViewModel.kt:245-248`, in `mapWorkInfoToBackupState`:

```kotlin
WorkInfo.State.SUCCEEDED ->
    BackupState(SmsSyncState.FINISHED_BACKUP, 0, 0, backupType, null, null)
```

The second argument is the count of items backed up; it is the constant 0. `activity/StatusPreference.java:338-347` (`finishedBackup`) chooses the text from that count: the limit text when it equals the limit per backup, the "Successfully backed up" plural when it is above 0, "There were no items to backup." when it is 0. The worker does return the real count: `service/BackupWorker.kt:385-386` puts `PROGRESS_KEY_BACKED_UP` and `PROGRESS_KEY_ITEMS_TO_SYNC` into the data of `Result.success(...)`; the mapping does not read `workInfo.outputData`. (While a backup runs, the same function reads both keys from `workInfo.progress`, lines 257-258, so the running display is right.)

## Acceptance Criteria

- [ ] AC-1: Given a manual backup that uploaded N items (N above 0 and not equal to the limit per backup), when it finishes, then the state given to the screen carries N and the status text is the "Successfully backed up" plural for N. A test of the mapping with a succeeded `WorkInfo` whose output data holds N proves it and fails on today's code.
- [ ] AC-2: Given a backup that uploaded nothing, then the text is "There were no items to backup.", as today. A test proves it (a guard).
- [ ] AC-3: Given a limit per backup of L and a backup that uploaded exactly L items, then the text is "Maximum of L items per backup reached. Restart backup to continue." A test proves it and fails on today's code.
- [ ] AC-4: Given a succeeded `WorkInfo` without output data (work finished by an older build, or pruned data), then the count is 0 and nothing throws.
- [ ] AC-5: The failed, cancelled and running mappings are unchanged; existing tests pass unedited; no coverage floor is lowered.
- [ ] AC-6 (device): the steps above are repeated on a virtual device with one unsent SMS, and the screen shows "Successfully backed up 1 item."; the record says so, or "not run" with the reason. Not reported as passed without the observation.
- [ ] AC-7: Every other place that builds a finished state from a `WorkInfo` is listed with what it passes as the count (the function's comment says it mirrors `SmsBackupService.mapWorkInfoToBackupState()`; the notification of a finished backup, if one shows a count; the restore's finished state and its "Restored N items" text), and each is either corrected or shown to be right.

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: The keys read from the output data are the constants `BackupWorker` writes (`PROGRESS_KEY_BACKED_UP`, `PROGRESS_KEY_ITEMS_TO_SYNC`); no new key and no change to the worker's result.

## Impact Analysis

- **Who is affected:** every user after every successful backup that the main screen observes (manual; and automatic ones if the screen is open, to be checked under AC-7). The owner uses the app with no limit per backup, so the limit text is not missed in practice; the wrong "no items" line is seen every time.
- **Data:** none lost; the backup is complete. The harm is a status that says the opposite of what happened, and that hides the one case in which "no items" means "could not read" (BUG-032, item 4).
- **Since when:** not established. The mapping carries the comment "U-049 AC-3"; whether the count was 0 from the start of that story is for the planner to read from the history.

## Suggested Approach

Read the two counts from `workInfo.outputData` in the `SUCCEEDED` branch (default 0), as the `RUNNING` branch reads them from `workInfo.progress`. A change of a few lines in one function, with tests of the mapping. It can be planned alone or with the story for BUG-032, item 4, which decides what the owner sees about a backup that could not read the phone's messages; that story should not be planned without this one, because its "no items" case cannot be told apart otherwise.

## Affected Code

- `app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt:245-248` (the mapping; the restore's mapping near line 229 is read under AC-7)
- `app/src/main/java/com/zegoggles/smssync/activity/StatusPreference.java:338-347` (the text; expected to stay as it is)
- `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt:376-386` (the result data; read, not changed)

## Existing Behavior to Preserve

- The running display (progress, counts, data type) and the texts of the failed and cancelled states.
- "There were no items to backup." when nothing was uploaded.
- The worker's result data and its keys.

## Verification Steps

1. Tests of `mapWorkInfoToBackupState` for AC-1 to AC-4, failing first where the criteria say so.
2. The gate: `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification`.
3. The device step of AC-6.

## Root Cause Analysis

The finished state is built from the `WorkInfo`'s state alone; the count the worker returns in its output data is not read, and a literal 0 stands in its place. Why no test saw it: to be established by the planner (a search of `app/src/test` at this record's commit finds no test that names `mapWorkInfoToBackupState`).

## Technical Context

- WorkManager 2.9.1: `WorkInfo.outputData` holds the data of `Result.success(data)` for a finished one-time work; for periodic work the output of a finished period is not kept in the same way: the planner states what the screen can show after a regular backup.
- The screen observes one unique work name per backup type; which types it observes is read under AC-7.

## Supporting Documentation

- Story U-082's reports: `sdlc/artifacts/build/sprints/sprint-025/U-082/review-security.md` (S-1, S-2), `review-code.md` (its note on BUG-032 item 4), `qa-results.md` (item 6 of "what needs attention").
- BUG-032, item 4 (a failed automatic backup is shown nowhere) and its owner question Q-2.
- Decision appendix, Record 69.

## Implementation Notes
<!-- Added by agents during build -->

**The product owner's decision, 2026-12-24 (PO-Q; decision appendix, Record 77): "Right after U-086".** This record is fixed as a small change of its own in sprint 025, after story U-086 and before story U-085; it is placed by the next revision of the sprint plan.

**Orchestrator note, 2026-12-24 (ruling 188; decision appendix, Records 81 and 82): this record is built as a work item of its own (sprint 025, wave 14); the plan is written and gated.** Plan review PASS, contract verification PASS, depth check PASS with recommendations; Amendment A1 takes their findings. Binding on the developer in addition to the plan's text:

- **Planned size:** one production file (`activity/MainViewModel.kt`): the succeeded branch of the backup's mapping reads the two counts from the work's output data with the worker's own constants, default 0; **the restore's succeeded branch does the same with `RestoreWorker`'s keys**, because by AC-7 the restore's finished text is wrong in the same way (always "Successfully restored 0 items (0 dups)."); two comments that name deleted classes are corrected. Neither worker changes (IC-1). Nine new tests in one new file, from the view model through WorkManager's test library to the bound status row (five fail first, four guards); eight failure injections; twelve Gradle runs in one session (fifteen in two sessions after Amendment A2); 1049 tests at the start, 1058 at the end.
- **Since when:** the literal zeros date from story U-031 (commit `b5333a20`), not from U-049 as the comment suggests.
- **The line references of this record are from before story U-086:** `StatusPreference.finishedBackup` is now at about `:344`, the worker's result data at about `BackupWorker.kt:419-430`; the mapping itself is where it was.
- **Ruling 188: the plan's five scope concerns, as the planner recommends.** Not this work item, and raised as one low bug record at the close, for the later story on what the screen shows (PO-P): the number of duplicates after a restore always reads 0 (the worker does not report it); a cancelled backup always says "0/0 items successfully backed up." and a cancelled restore "0/0 items successfully restored." (AC-5 keeps the cancelled mapping unchanged); after a Skip the row says "There were no items to backup.". Settled by reading: an automatic backup that finishes while the screen is open shows nothing, before and after this change (the screen observes only a manual backup, a Skip and a restore). BUG-032, item 4, is not part of this work item.
- **Stated limits that stay (existing behaviour, not changed here):** the limit hint goes by the number alone, and the limit counts rows before they are converted, so a run cut at the limit can upload fewer items, or none, and then shows no hint; a backup's count and a restore's number cover the run's last attempt only (items uploaded before a retry or before a renewed login are not in the backup's count; code review, S-3); a restore's number is what its last attempt inserted (BUG-036 and BUG-040 are its neighbours); after a second tap the row keeps its last text, count included, until the new run reports its first state, as it kept "no items" before; if the screen is closed before a run ends, the finished state and its count never reach it.
- **Read in WorkManager 2.9.1 by the depth check:** state and output of a finished work are written in one transaction and read in one query, so the screen cannot see "finished" before the count.
- **Coverage:** the new tests bind the status row through running states, so some thirty lines of package `activity` are covered or not by timing; the plan names them and gives the range 390 to 420 of 1023 (corrected at the close; code review, S-2) for the end (by reading). The package's floor is 0.10; the gate cannot turn red from this. A difference inside the named set is noise and never a stop.
- **Not verified before the build:** none of the nine tests has run; an observed success through WorkManager's test library is new to this project's tests. A test that does not behave as planned stops the build; no test is adjusted.
- **AC-6 (device):** "not run" with the reason, unless the virtual device has room for an install; freeing its storage is the owner's (Record 80).

**Orchestrator note, 2026-12-24 (work item closed; rulings 189 and 190; decision appendix, Record 83).**

- **Built as planned, in two developer sessions.** Code commit `0f6934be`: `activity/MainViewModel.kt` (12 lines added, 4 removed) and the new `FinishedRunScreenTest.kt` with nine tests. 1058 tests, 0 failures, 2 skipped (1049 at the start). Five of the nine failed against the old code for the planned reasons; eight failure injections, each caught by exactly its planned tests. 15 Gradle runs by the developer, one by QA; no repeat.
- **Ruling 189: the code review's findings on the test were taken before the close (plan Amendment A2, session 2).** The first test of the new class took 10.4 to 12.2 s in whole-suite runs against a wait bounded at 10 s; by the reviewer's comparison at most about 3.4 s of that lie inside the wait, but nobody has measured it. The wait is now bounded at 30 s for this class, and a wait that runs out fails by name. The earlier evidence stands: every recorded result shows a finished state, which is all the new assertion asks; one injection was run again as a check.
- **AC-6 (device): not run.** The virtual device still has about 5 % of its storage free (`evidence/device-check.txt`); freeing it is the owner's. Nobody has seen "Successfully backed up 1 item." on a device with this build. QA does not count the criterion as passed.
- **Two bug records follow from this work item.** **BUG-051 (high): a message the mail server refuses is counted as backed up** (the security review's SR-1, confirmed by reading: the vendored library never tests the final reply of an `APPEND`). It is older than this work item, which changes only the text shown in that case: "Successfully backed up N items." where it said "There were no items to backup."; neither is true of a refused message. **Ruling 190:** the security review rated it Medium and called the rating a judgement; the record is rated high, because the loss from the backup is silent and lasting. **BUG-050 (low): the status texts that still show fixed or misleading numbers** (ruling 188's three, and three more from the reviews: a backup's count covers only its last attempt; the limit hint; what could not be read).
- **Coverage from this work item on:** package `activity` 390 to 420 covered lines of 1023; thirty named lines are covered or not by timing (plan, section 10; 419 in the developer's and in QA's last run, with `MainViewModel.kt:312` missed). A difference inside the named set is noise. `preferences` 481 or 476 of 574; `service` 1474 of 1645.
- **Hand-overs done at this close:** story U-085 (start state and the coverage set), story U-073 (what was read in WorkManager 2.9.1), BUG-032 item 4, BUG-036, BUG-039, BUG-040; for the later story on what the screen shows (PO-P): BUG-050 and Record 83.
- **Not verified by anyone:** the text on a device; that a second tap cannot bring back the previous run's count through WorkManager (inferred from its byte code); the share of the first test's time that lies inside the wait.

**Orchestrator note, 2026-12-24, after the close (decision appendix, Record 85): AC-6 is observed.** The owner allowed the orchestrator to fix the virtual device's storage; after that the end build was installed and the device step run as the plan's section 7 says. With one unsent SMS, "Backup" gave "Done" and "Successfully backed up 1 item."; the log shows `backup complete, backedUp=1`. Before it, with nothing to back up, the row said "There were no items to backup." (`BUG-045/evidence/device-check.txt`). QA's report was written before this and says "not run"; it stays as written.

## Review Findings
<!-- Summarized from workspace artifacts -->

- **Plan gates** (`BUG-045/plan-review.md`, `contract-verification.md`, `expert-depth-check.md`): all PASS. The fix is right field by field for backup and restore; no approved text is contradicted; WorkManager stores a finished work's state and output together (read in its byte code).
- **Code review** (`BUG-045/review-code.md`, two passes): PASS both times. Pass 1: S-1 (the wait's bound) and C-1 (a silent time-out), closed by Amendment A2; S-2 (the coverage range), C-2 (figures without evidence), closed in the log and the plan. Open and carried: S-3, O-2 (BUG-050); O-1 (BUG-036).
- **Security review** (`BUG-045/review-security.md`): PASS; no Critical or High by its own scale. SR-1 (Medium there): a refused upload is counted as backed up: BUG-051, rated high. SR-2: BUG-036. SR-3, SR-4: BUG-050 and BUG-032, item 4. No way found to forge the counts from outside the app.
- **QA** (`BUG-045/qa-results.md`): PASS; seven of eight criteria; AC-6 not run and not counted as passed; its own gate run green (1058 tests, 0 failures, 2 skipped); three injections rebuilt without the developer's tool.

## Notes

- Raised by the orchestrator on 2026-12-24 from the reviews and QA of story U-082, after the device observation above. Severity medium: no data is lost, but the status says the opposite of what happened after every successful backup, and it hides a real failure case.
- Not verified: an automatic backup finishing while the screen is open; the restore's finished text; a backup that stops at the limit per backup (read from the code only).
