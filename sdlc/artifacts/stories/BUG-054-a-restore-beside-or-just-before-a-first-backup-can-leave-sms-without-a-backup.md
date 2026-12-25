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
integration_contracts: []
dependencies: []
related_items:
  - U-085
  - BUG-031
  - BUG-047
  - U-084
platforms: []
tags: []
id: BUG-054
title: A restore beside or just before a first backup can leave SMS without a backup
domain: build
origin: code-review
updated_at: '2026-12-25T18:13:57.865Z'
---

# BUG-054: A Restore beside or Just before a First Backup Can Leave SMS without a Backup

## Description

Four orders of events in which a restore raises the SMS watermark while the look-back record has no marker yet, or while it still holds entries of rejected SMS. In each, later backups take SMS for backed up that no backup has uploaded, without a sign. All four are older than story U-085 and were not changed by it; they were found while its plan was modelled and are accepted for now by rulings 199 to 203 with the advice "back up before you restore" (the product owner's decision PO-Z). The requirement states them since change record CR-022's close-out (REQ-MODERNIZATION-020, the notes on overlapping operations and on a read that ends early). **This record gathers them so that they are weighed together** (Record 94), not one by one.

In every case nothing is lost on the phone, and a Reset while no backup runs, followed by a backup, sends every SMS on the phone once more, the missing ones included.

1. **A restore, not an upload, writes the first watermark (ruling 200).** A contact group is chosen; sent SMS S1 (10:00) and S2 (16:00) go to others. A first backup rejects and records both and uploads nothing: no watermark, no marker. A restore inserts an SMS dated 12:00 and raises the watermark to 12:00 (`raiseSmsWatermark` writes the date only); the entries of S1 and S2 stay. The group is set to everybody. The next backup finds a watermark and no marker, seeds, and counts S1 as backed up (PO-Z). S2 is above the watermark, but the record holds it: it is passed over in every later backup. "Back up before you restore" does not help here: that backup uploaded nothing. The cure of U-085's AC-14 acts only when an *upload* stores the first watermark.
2. **The same with the group widened before the restore (ruling 200, second order).** S1 and S2 are recorded, the group is set to everybody, a first backup has chosen its SMS. Before its first upload is stored, a restore raises the watermark to 12:00. The upload of S1 then finds a stored date above 0, so the record forgets nothing. If this backup ends before S2 (at its limit, or because its upload stops), S2 is above the watermark and held by the record: passed over for good.
3. **A restore overtakes a first backup that has not uploaded yet (ruling 201).** No watermark, empty record; own SMS P1 (10:00), P2 (11:00), P3 (12:00). A first backup has chosen (with a limit P1 only; without one all three). Before its first upload is stored, a restore inserts an SMS dated 13:00 and raises the watermark to 13:00. The upload of P1 is stored: the watermark stays at 13:00; the stored value was above 0 and there is no marker, so no marker is written. The backup ends at its limit, or because the upload of P2 fails. The next backup finds 13:00 and no marker, seeds the six hours below it, and counts P2 and P3 as backed up. Had the upload of P1 been stored before the raise, it would have written the marker, and the next backup would have found P2 and P3 as late SMS.
4. **A seeding that failed, then a restore's raise (ruling 203).** After an upgrade: a watermark of 10:00 and no marker; new SMS N1 (11:00), N2 (12:00), N3 (13:00). A backup's seed query fails, or its rows end early; the backup does not look back and uploads what is above the watermark; at its limit, or because its upload stops, it ends after N1 (watermark 11:00, no marker). A restore inserts an SMS dated 14:00 and raises the watermark to 14:00. The next backup finds 14:00 and no marker, seeds the six hours below it, and counts N2 and N3 as backed up, although they lie less than six hours below the raised date.

Beside these stands **ruling 199** (a restore that runs while a first backup builds its query: the query asks only above the raised date, and this and later backups pass over the phone's own SMS dated at or below it), accepted with the same advice.

## Steps to Reproduce

Not reproduced on a phone or on Robolectric. Each order was seen in a model of the selection and the record (U-085's plan, section 12; the second order of case 1 in the depth check's model). Unit tests can take a restore's steps in a fixed order, as `SmsFirstRunTest.restoreBesideTheFirstUpload_onlyTheSmsInFlightUploadedOnceMore` does: start a first backup that blocks before its first upload is stored, raise the watermark as a restore does, let the upload finish, stop the backup after its first SMS, run a further backup and list what was uploaded.

## Expected Behavior

An SMS on the phone that no backup has uploaded and that is not rejected is uploaded by a later backup without a Reset; or, where that is not built, the owner is told at the moment a restore is started on a phone in such a state.

## Actual Behavior

The SMS named above are counted as backed up or passed over, in every later backup, until a Reset.

## Evidence

- `sdlc/artifacts/build/sprints/sprint-025/U-085/plan.md`, section 10, "Facts for the bug record (rulings 200, 201 and 203)", and section 12 (the model; nothing here was run on the app).
- `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java` at the commit that closes U-085: `setMaxSyncedDateAfterAppend` (the marker is written only when the stored value was not above 0 or the marker stands; the record forgets only then) and `raiseSmsWatermark` (a compared write of the date, nothing else).
- Decision appendix, Records 92 to 95 (rulings 199 to 203), Record 90 (PO-Z).

## Acceptance Criteria

- [ ] AC-1: The planner states, for each of the four orders and for ruling 199, whether one rule cures them together (for example: a restore's first raise on a phone whose record has no marker is treated as the first watermark is by an upload, or a restore marks nothing and a backup that finds a watermark without a marker does not count SMS above the date it worked from as seeded), and what each candidate rule costs (second copies of restored SMS; the entry of a restored SMS in flight; the rule of story U-084 that the raise does one thing). A scope concern goes to the product owner if a cure changes what "back up before you restore" promises.
- [ ] AC-2: For each order that is cured, a unit test takes its steps in the stated order and fails on the code before the fix with the SMS named above missing from the uploads.
- [ ] AC-3: For each order that is not cured, the requirement's note keeps stating it, and what the owner is told (AC-4) covers it.
- [ ] AC-4: The story for the product owner's decision PO-P (Restore beside a running backup: show and block) is weighed with this record: if Restore cannot be started while a backup runs, orders 2 and 3 and ruling 199 need a restore that started first; the planner says which orders remain.
- [ ] AC-5: An ordinary first backup, a restore on a phone that has backed up before, and a restore followed by a backup upload what they upload today (the guards of U-084 and U-085 pass unedited, or each edit is named).

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: `raiseSmsWatermark` stays one compared write under the record's lock, or the change to it is named and the injections of story U-084 that guard it are run again.

## Impact Analysis

- **Who is affected:** the owner, when restoring on a phone that has never completed a first upload (a new phone, or after a Reset), or while a first backup is running, or after an upgrade whose first seeding failed.
- **What is lost:** the backup copy of some of the phone's own SMS, silently, until a Reset.
- **Why low:** each order needs a restore at one of these moments; orders 1 and 2 need a contact group as well; orders 3 and 4 need a backup that stops early (a per-backup limit, which the owner does not use, or a failed upload). The advice of PO-Z avoids all but order 1.

## Suggested Approach

Weigh the four orders with the PO-P story (Restore and Backup shown and blocked against each other) and with BUG-047. The plan of U-085 explains why the raise was left as it is: letting the first raise forget entries would cure S2 of order 1 but not S1, and does nothing for orders 3 and 4, which are about the missing marker.

## Affected Code

- `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java` (`raiseSmsWatermark`, `setMaxSyncedDateAfterAppend`, `seedSmsBackupRecordUnlessMarked`)
- `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java` (the seeding and the first run)
- `app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt` (the raise after each inserted SMS)

## Existing Behavior to Preserve

- The rules of stories U-070, U-079, U-082, U-084, U-085 and U-086 (the look-back, the record, the turn); the confirmed append (BUG-051); a restore neither waits for a backup nor is waited for (CNTR-MODERNIZATION-004, Rule 9) unless the PO-P story changes that.

## Verification Steps

- The tests of AC-2, seen failing first; the injections of stories U-084 and U-085 that guard the raise and the first watermark, run again; the gate.

## Root Cause Analysis

The record's marker ("seeded, complete") is written by an upload or a seeding, never by a restore, while a restore can write the watermark that the marker's absence is judged against.

## Technical Context

- The comments in `DataTypePreferences.java` (`:182-185`) and `BackupItemsFetcher.java` (`:59-61`) name only a restore that was cut off; they should also name a restore at work at that moment (ruling 202; U-085's code review, W-4). To be corrected with the next change of these files.
- `SmsFirstRunTest.firstRunMarker_overlappingRestore` and `cutOffRestore_restoredSmsUploadedOnceMoreAtMost` do not assert their own set-up (that the restore was seen waiting; that the first upload stopped), and in the two "at most once more" tests the stronger assertion stands first, so no injection makes the second fail (U-085's code review, N-1, N-2). To be changed with the next change of that file.

## Supporting Documentation

- `sdlc/artifacts/build/sprints/sprint-025/U-085/plan.md` (sections 10 to 12), `review-code.md`, `qa-results.md`
- REQ-MODERNIZATION-020 (the notes on overlapping operations and on a read that ends early), CR-022
- BUG-047; the product owner's decisions PO-P and PO-Z

## Implementation Notes
<!-- Added by agents during build -->

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

Raised on 2026-12-25 at the close of story U-085 (rulings 200, 201 and 203; the plan's hand-over). Not placed. Nothing in it was run on the app.
