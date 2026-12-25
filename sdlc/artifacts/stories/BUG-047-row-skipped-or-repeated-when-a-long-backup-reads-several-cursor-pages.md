---
type: bug
status: ready
artifact_type: bug
severity: medium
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
  - U-084
  - BUG-031
platforms: []
tags: []
id: BUG-047
title: During a long backup a message deleted or inserted on the phone makes the backup skip one message or upload one twice
domain: build
origin: code-review
updated_at: '2026-12-24T04:47:19.830Z'
---

# BUG-047: During a Long Backup a Message Deleted or Inserted on the Phone Makes the Backup Skip One Message or Upload One Twice

## Description

A backup reads the messages it has chosen through one database cursor, from the oldest to the newest, and uploads them as it goes. The phone's message store does not hand over the whole result at once: it fills one window of rows at a time and, when the reader moves past the end of a window, **runs the query again** and takes the next rows by their position in the new result. If a message dated earlier than the current position has been deleted in the meantime, every later row has moved up by one: the next position holds the row after the next, and one message is never read. If a message has been inserted there, the rows move down, and one message is read, and uploaded, twice.

A skipped SMS is found again only by the look-back of story U-070, that is only if it lies less than six hours below the watermark its successors set; otherwise it is missing from the mailbox for good, and nothing says so. For MMS and the call log there is no look-back at all.

It needs a result of more rows than one window holds (some thousands, by estimate), so in practice a first backup, a backup after a Reset, or a backup after a long time without one, during which the user or another app deletes or receives a message that sorts before the current position. It is older than story U-070 and concerns SMS, MMS and the call log alike.

**Found by reading** the platform's source (API 36: `SQLiteCursor`, `CursorToBulkCursorAdaptor.getWindow`, `AbstractCursor`, `BulkCursorToCursorAdaptor`) by the planner of story U-084 (its plan, section 2.5 and section 10, row 11; the depth check's finding S-3); listed as scope concern SC-6 of story U-085 with the recommendation to raise it as a bug of its own. **Not reproduced.**

## Steps to Reproduce

Not run. By the reading:

1. A phone with several thousand SMS that are not backed up (a first backup, or after Reset).
2. Start a backup. While it uploads (it takes long enough), delete one old SMS on the phone that the backup has already passed, before the reader moves to its next window of rows.
3. After the backup: one SMS that stood directly after the window's end is not in the mailbox. (With an SMS inserted at an old date instead of a deletion: one SMS is in the mailbox twice.)
4. Indirect trace after a deletion: the store counted the rows once, at the start; the read of the last position then fails, and the run ends as failed, unless a limit per backup ended it before (derived, not observed).

## Expected Behavior

Every message the backup chose is uploaded exactly once, whatever is deleted or inserted on the phone while it runs; or the backup notices that its result has changed and starts that part again.

## Actual Behavior

By the reading: one message skipped (and lost if it is an SMS more than six hours below the new watermark, or an MMS or call at any distance), or one uploaded twice.

## Evidence

- Plan of story U-084, `sdlc/artifacts/build/sprints/sprint-025/U-084/plan.md`, section 2.5 ("A result of several pages") and section 10, row 11: the mechanism, the classes read, the places in the app (`LateVisibleSmsCursor.java:43` and the plain forward cursor that `BackupCursors` moves), and two possible cures.
- Story U-085, `sdlc/artifacts/build/sprints/sprint-025/U-085-…md`: its table of items (P-11), its technical note 2 ("What the count check does not see: a row deleted between two pages. `SQLiteCursor` keeps its first count and fills a further window by running the query again"), and SC-6.
- REQ-MODERNIZATION-020 names the case as not covered (its note of 2026-12-24, change record CR-019).

## Acceptance Criteria

- [ ] AC-1 (the mechanism is shown first): a test with a provider double, or a real in-memory database behind a cursor of more than one window, in which a row before the current position is deleted between two windows, shows on today's code that one row is not handed to the backup. If the mechanism cannot be shown (the platform behaves otherwise than read), the record is closed with that finding and no code changes.
- [ ] AC-2: with the fix, in the same test every chosen row is uploaded exactly once after a deletion, and after an insertion.
- [ ] AC-3: the same for MMS and for the call log, each with its own test, or the record names why a type is not affected.
- [ ] AC-4: a backup of a store that does not change behaves as today: the same rows, the same order, the same watermark; the tests of stories U-070, U-079, U-082 and U-084 pass unedited. The cost is stated (memory for ids or positions; extra queries) for a store of 50,000 messages.
- [ ] AC-5: the limit per backup, the look-back and the SMS backup record work together with the fix (a row found again after a shift is not uploaded twice because it is also in the look-back's window).
- [ ] AC-6 (device, if reachable): on a virtual device with enough SMS for more than one window, a deletion during the upload; the mailbox afterwards holds every remaining SMS once. Recorded as observed, or as "not run" with the reason.
- [ ] AC-7: three leftovers that story U-085's SC-8 parks with this record are each fixed here or given a home: Skip for MMS and calls stores -1 when the newest-date query fails; an SMS with a binary date is uploaded by every backup; the comment at `LateVisibleSmsOverlapAndGuardsTest.kt:138-139` that describes a case story U-084 ended.

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: if the cursor handed from the fetcher to the worker changes its contract (it may answer "result changed, start again"), every caller is listed and handles it; `BackupWorker`'s loop and the restore are named with what they do.

## Impact Analysis

- **Who is affected:** an owner whose phone changes its messages during a long backup. With the owner's use (automatic backups of a few messages at a time) a result of several windows does not arise; it arises at the first backup on a phone with a long history and after every Reset, and the owner is told to press Reset when an SMS seems missing (story U-084's text), which is exactly a long backup.
- **Data:** one message per event, missing from the mailbox without a sign, or doubled.
- **Why medium:** silent loss, but it needs a rare coincidence during rare long runs, and it is read, not observed.

## Suggested Approach

To be planned; the two cures the planner of U-084 names: (a) remember the date and the id of the last row handed over and compare them on every move into a new window, restarting from "after that row" when they no longer fit; (b) read the positions and ids first (a cheap query), then fetch rows by id in batches. AC-1 comes first: the mechanism is shown in a test before anything is changed.

## Affected Code

- `app/src/main/java/com/zegoggles/smssync/service/LateVisibleSmsCursor.java` (about line 43)
- `app/src/main/java/com/zegoggles/smssync/service/BackupCursors.java` (the forward cursor it moves)
- `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java`, `service/BackupWorker.kt` (the loop that reads and uploads)

## Existing Behavior to Preserve

- The order of upload (oldest first; the order beside a raised watermark of story U-084), the limit per backup, the watermark only raised after confirmed uploads, the look-back and its record, the strict queries of story U-082.

## Verification Steps

1. The test of AC-1 on today's code.
2. Tests for AC-2 to AC-5.
3. The gate: `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification`.
4. The device step of AC-6, if a store of that size can be made on the virtual device.

## Root Cause Analysis

The backup treats a cursor over another process's database as a fixed list. It is a view by position that the store rebuilds window by window; between two windows the list can change.

## Technical Context

- The size of a cursor window (2 MB by default on current Android) bounds how many rows fit; the number of SMS rows per window depends on their length. The planner's "some thousands" is an estimate.
- Robolectric's cursor shadows may not reproduce the window refill of the real `SQLiteCursor` across processes; AC-1 has to say what its test stands on.

## Supporting Documentation

- `sdlc/artifacts/build/sprints/sprint-025/U-084/plan.md` (2.5; section 10 row 11; "Sources read, SDK 36")
- `sdlc/artifacts/build/sprints/sprint-025/U-085-…md` (P-11, SC-6, SC-8)
- Decision appendix, Record 73

## Implementation Notes
<!-- Added by agents during build -->

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

- Raised by the orchestrator on 2026-12-24, as story U-085's scope concern SC-6 recommends (option (a): a bug of its own), so that the case has a home outside BUG-031 and that bug can be closed with U-085.
- Not verified: everything here is read from the platform's source by an earlier planner; nothing was run, and the orchestrator did not re-read the SDK source for this record.

### Addendum of 2026-12-25 (from the close of story U-085)

From U-085's plan (section 11, hand-overs) and reviews:

- **U-085's count check does not see this bug's case.** `failIfEndedEarly` compares the rows read with the rows announced; a row deleted between two pages keeps the first count (Android's `SQLiteCursor` answers true to every move). New places where rows are read in a loop after U-085: `BackupItemsFetcher.java:88`, `:167`, `:260`, `:281`. The test double `ShortReadTestCursor` can end a pass but does not change rows between pages.
- **A sign that costs nothing:** the seed and window queries ask for `date > ?`, so no row they return can have a NULL date. A NULL date there means that the cursor's window lacks the row.
- **`BackupQueryBuilder.java:172-173`:** the comment says the forward query is unchanged; since U-084 it takes the watermark as a parameter. To be corrected by whoever next changes that file.
- The two leftovers of U-085's SC-8 (Skip for MMS and calls stores -1 when the newest-date query fails; an SMS with a binary date is uploaded by every backup) stand in this record's AC-7 already and were not raised a second time.
- The read of the contact group has the same weakness for a failed or short read; it is BUG-055, point 3.
