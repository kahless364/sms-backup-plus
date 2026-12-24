---
type: bug
status: ready
artifact_type: bug
severity: low
priority: medium
complexity: medium
parallel_eligible: true
iteration: 1
requirements: []
design_docs: []
integration_contracts:
  - CNTR-MODERNIZATION-004
  - CNTR-MODERNIZATION-006
dependencies: []
related_items:
  - BUG-045
  - BUG-032
  - BUG-036
  - BUG-040
platforms: []
tags: []
id: BUG-050
title: Status texts after a restore, a cancel, a retry or a Skip show fixed or misleading numbers
domain: build
origin: code-review
updated_at: '2026-12-24T20:23:20.868Z'
---

# BUG-050: Status Texts After a Restore, a Cancel, a Retry or a Skip Show Fixed or Misleading Numbers

## Description

Bug record BUG-045 made the main screen show the real count after a finished backup and a finished restore. Its reviews and its plan found six more places where the line below the status headline shows a number that is fixed, partial or easily misread. None loses data; each can mislead the owner about what a run did. They were kept out of BUG-045 by ruling 188, because that record's criteria keep the worker's results and the cancelled mapping unchanged (its AC-5 and IC-1).

1. **Duplicates after a restore always read 0.** "Successfully restored N items (0 dups)." The restore worker counts duplicates while it runs but does not put the number into its result, and after a resumed restore it cannot be derived safely; `activity/MainViewModel.kt` therefore passes a literal 0.
2. **A cancelled run always says "0/0".** After a cancelled backup: "0/0 items successfully backed up."; after a cancelled restore: "0/0 items successfully restored." The cancelled branches of both mappings pass literal zeros; the items that were uploaded or restored before the cancel are stored, and the text says none were.
3. **After a Skip the row says "There were no items to backup."** True (a Skip uploads nothing), but it reads as if a backup had found nothing; a Skip marks everything on the phone as already backed up.
4. **A backup's count covers only its last attempt.** If a run uploads 40 of 100 items, loses its connection and is retried by WorkManager, the finished text says 60; the same after a login that was renewed part-way (`handleAuthError`). All 100 are backed up; the number undercounts (`service/BackupWorker.kt:377`, the retry at about `:323-326`, the renewed login at about `:520-532`).
5. **The limit hint goes by the number alone, and can be missed or appear wrongly.** "Maximum of N items per backup reached. Restart backup to continue." is shown when the count equals the configured limit. The limit counts rows before they are converted, so a run cut at the limit can upload fewer items (rows without an address, a person outside the chosen contact group, a call type that is switched off) and then shows no hint although more is waiting. A run that uploaded exactly as many items as the limit shows the hint although nothing more is waiting. And the limit is read when the text is made, so a limit set later to exactly the last count turns "Successfully backed up N items." into the limit text (`activity/StatusPreference.java:347`).
6. **The finished line says nothing about what could not be read, and carries no time.** If the phone's SMS could not be read (story U-082's rule: no SMS is taken, the run ends without an error), the line still reports the MMS or call-log entries that were uploaded; and the line stays on the screen while later automatic backups fail (BUG-032, item 4, is the record for a failed automatic backup that is shown nowhere; this point belongs with it).

Found in the plan, the gates and the reviews of BUG-045 (plan, scope concerns 1, 2 and 5; depth check S-2; code review S-3 and O-2; security review SR-3 and SR-4). By reading; items 1 and 3 were seen in that record's tests.

## Steps to Reproduce

1. Restore messages of which some are already on the phone: the text says "(0 dups)".
2. Start a backup of several messages and tap "Stop" after the first uploads: "0/0 items successfully backed up."
3. Use "Skip" in the first-run dialog or the settings: "Done", "There were no items to backup."

Items 4 to 6 need a connection that drops, a limit per backup, or a provider that fails; by reading.

## Expected Behavior

Each line says what the run did: the duplicates it skipped; how many items were done before a cancel; that a Skip skipped; the total of a run across its attempts; the limit hint when, and only when, the run stopped at the limit with more waiting; and whether a data type could not be read.

## Actual Behavior

As described above.

## Evidence

At the commit that closes BUG-045: `activity/MainViewModel.kt` (the cancelled branches of `mapWorkInfoToBackupState` and `mapWorkInfoToRestoreState`; the literal 0 for duplicates in the restore's finished branch); `activity/StatusPreference.java` (`finishedBackup`, about `:344-354`, and the restore's and the cancelled texts); `service/BackupWorker.kt` (the count starts at 0 in each attempt; the result data); `service/RestoreWorker.kt` (its result holds no duplicates number); `sdlc/artifacts/build/sprints/sprint-025/BUG-045/plan.md`, section 2 ("Limits that stay") and section 9; `…/BUG-045/review-code.md` (S-3, O-2); `…/BUG-045/review-security.md` (SR-3, SR-4); `…/BUG-045/expert-depth-check.md` (S-2, S-3, S-5).

## Acceptance Criteria

- [ ] AC-1: After a restore the number of duplicates shown is the number the restore skipped as already present, also after a resumed restore, or the text no longer names duplicates. A test with a fixed number of duplicates proves it (BUG-045's restore test reads the number from the state and stays green).
- [ ] AC-2: After a cancelled backup or restore the text gives the items done before the cancel, or does not give a count.
- [ ] AC-3: After a Skip the text says that the messages on the phone were marked as backed up, not that there were none.
- [ ] AC-4: A finished backup's count is the total of the run across its attempts and across a renewed login, or the text says "in the last attempt".
- [ ] AC-5: The limit hint is shown when the run stopped at the limit and more is waiting, and not otherwise; it does not change when the owner changes the limit afterwards.
- [ ] AC-6: Item 6 is decided together with BUG-032, item 4 (what the owner sees about a backup that could not read or that failed).

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: New keys in a worker's result are named constants of that worker, and CNTR-MODERNIZATION-004 says which keys a successful result carries and that it may carry none (contract verification of BUG-045, R-1), by change record.

## Impact Analysis

- **Who is affected:** the owner, when reading the line after a restore, a cancel, a retried backup or a Skip. With no limit per backup set (the owner's setting), item 5 does not occur.
- **Data:** none lost. The texts understate or misstate what happened.
- **Why low:** wording and counts only; the important count (a finished backup) is right since BUG-045.

## Suggested Approach

Plan it with the later story on what the main screen shows (the product owner's decision PO-P), which changes the same texts and mappings. Items 1, 2 and 4 need the workers to report more (a duplicates number; the count so far when cancelled, which a cancelled work cannot return as output, so it would come from the last progress; a count carried across attempts). Items 3 and 5 are texts and one condition.

## Affected Code

- `app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt`, `StatusPreference.java`
- `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt`, `RestoreWorker.kt` (results and progress)
- `app/src/main/res/values/strings.xml` and the translations of any changed string
- Tests beside `app/src/test/java/com/zegoggles/smssync/activity/FinishedRunScreenTest.kt`

## Existing Behavior to Preserve

- The finished counts of BUG-045; the running display; the failed state's texts.
- The rules of stories U-074 (cancel), U-081 (retry cap), U-082 and U-084 (what a run takes), U-086 (one backup at a time; the waiting state).

## Verification Steps

- Tests for each criterion, seen failing against the code before the change where they can.
- A device check of the texts, if the virtual device has room for an install.

## Root Cause Analysis

The screen's mappings were written to carry a state, not its numbers; BUG-045 filled in the two finished counts the workers already returned. The rest needs numbers the workers do not return yet.

## Technical Context

- WorkManager keeps no output for a cancelled work; a cancelled run's count would have to come from its last progress, which WorkManager deletes when a work finishes with success but, read in 2.9.1 by story U-086's depth check, keeps across a stop.
- Two neighbours about the restore: BUG-036 (a restore that loses its connection still ends as a success) and BUG-040 (a restore from a leftover checkpoint; the app is ended shortly after a restore gives the SMS role back). Unverified, from BUG-045's code review (O-1): if the app loses the default-SMS role during a restore, a rejected insert could be counted as one restored item (`RestoreWorker.kt:461-463`).

## Supporting Documentation

- BUG-045 and its work folder `sdlc/artifacts/build/sprints/sprint-025/BUG-045/`
- BUG-032, item 4; BUG-036; BUG-040
- Decision appendix, Records 80 (the list for the later story on the screen), 82 and the Record that closes BUG-045

## Implementation Notes
<!-- Added by agents during build -->

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

Raised on 2026-12-24 at the close of BUG-045, by ruling 188. Not placed; it belongs with the later story on what the main screen shows (PO-P).
