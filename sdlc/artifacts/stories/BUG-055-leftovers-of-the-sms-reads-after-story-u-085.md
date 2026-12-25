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
  - BUG-032
  - BUG-054
platforms: []
tags: []
id: BUG-055
title: 'Leftovers of the SMS reads after story U-085: Skip, a limited first run, the contact group, open cursors'
domain: build
origin: code-review
updated_at: '2026-12-25T18:13:57.872Z'
---

# BUG-055: Leftovers of the SMS Reads after Story U-085

## Description

Story U-085 closed the reads of the phone's SMS that BUG-031 named. Its reviews, its plan and BUG-031's own list of observations leave eight smaller points in the same code. None loses a message with the owner's settings (no per-backup limit, no contact group known); each is recorded here so that BUG-031 can close with every leftover in a record.

1. **Skip: an unreadable newest-date row escapes the Skip warning** (code review of U-085, W-1). `BackupItemsFetcher.newestSmsDate` (`:330-343`) catches `SQLiteException` only. An `IllegalStateException` from `moveToFirst` or `getLong` leaves `skipSms` as it is; `BackupWorker.kt:160-163` puts it and its message into the log and the failure reason. Skip fails visibly and writes nothing; what is missing is the fixed warning without the provider's text, as the seed's rows have it since U-085 (AC-4). The Javadoc at `:308` ("the message carries no provider text") is not true for this row.
2. **A limited first backup stops at one row that can never be read** (security review, S-2). Since U-085 the first run with a limit reads its rows before the upload (`BackupItemsFetcher.java:86-95`); an exception in any of them ends the whole fetch, so SMS, MMS and calls all stay behind at every run. Before, the SMS ahead of that row were uploaded first. It needs a limit, no watermark, a record with an entry, and a row that can never be read (a binary cell is not such a row). The failure is visible. A cure: when some rows are already chosen, hand those over and let the upload meet the bad row.
3. **The read of the contact group is not checked** (security review, S-3; older, unchanged). `contacts/ContactAccessor.java:77-91`: no cursor gives an empty group, not "everybody"; a failed or short read gives a smaller group. The query then returns only sent SMS and those of the smaller group; a later upload moves the watermark past the received ones, which are out of reach after six hours. Traced by reading, not reproduced. It needs a chosen contact group.
4. **Before the first upload, the time of a limited first run grows with the square of the number of rejected SMS** (plan, R4; security review, S-4). Each run converts every recorded row again, and for each `recordExaminedSms` reads and writes out the whole record. On a desktop: 1 s for 1,000 rejected SMS, 32 s for 5,000, 122 s for 10,000 (the depth check's measurement). A cheap cure: `recordExaminedSms` returns at once when the stored text already contains the entry.
5. **A phone with at least as many rejected SMS as the limit and no other SMS never backs up MMS or calls** (plan, SC-P2; ruling 198: a stated limit). `BulkFetcher` counts recorded rows against the shared limit. The same before U-085.
6. **A Skip with a later date during a successful seeding** makes that backup take SMS below its own watermark for late ones (plan, SC-P3; security review, I-2): second copies of up to six hours of SMS, no loss. The plan names one rule that covers this and the condition of U-085's AC-5: the run may look back if it has written the marker itself, or if a Skip's marker stands with a date not above the run's watermark. Its first half must stay: a restore's raise during an own, successful seeding must not switch the look-back off. Beside it: a Reset between the marker check and the date check of AC-5, after a Skip with a later date, switches the look-back on (code review, N-3); a Reset asks for a full upload anyway.
7. **Cursors already fetched are not closed when a later type's fetch throws** (`service/BulkFetcher.java`, about `:24-27`; BUG-031, "Observations outside this bug"; code review, N-4; QA, F-1). Since U-085 the first run's cursor can be among them. The other leak named there, the cursors of the retry after a token refresh, is BUG-035, item 2.
8. **A first run with a limit whose rows end early can report success without a line in the log** (code review, W-2), and **a store that announces more rows than it gives at every read stops SMS backup while each run reports success** (security review, S-1). Both are the silent side of "SMS are left to the next backup" and belong to BUG-032, item 4 (failed look-backs are not shown); they are named here only so that this record is complete. See the addendum there.

## Steps to Reproduce

Not reproduced on a phone. Points 1, 2, 3 and 7 can be shown by unit tests with the cursor doubles of story U-085 (`ShortReadTestFixtures.kt`) and a contacts double; point 4 by a timing with a record of some thousand entries; points 5 and 6 by tests in the form of `SmsFirstRunTest` and `SmsSelectionGapsTest`.

## Expected Behavior

A failure to read is told apart from "nothing there" in these places too, is visible where it stops a backup, carries no text of the phone's message store, and leaves no cursor open.

## Actual Behavior

As described per point.

## Evidence

At the commit that closes U-085: the files and lines named per point; `sdlc/artifacts/build/sprints/sprint-025/U-085/review-code.md` (W-1, W-2, N-3, N-4), `review-security.md` (S-1 to S-4, I-2), `qa-results.md` (F-1), `plan.md` (section 11: R1, R2, R4, SC-P2, SC-P3), `expert-depth-check.md` (the timing).

## Acceptance Criteria

- [ ] AC-1 (point 1): `newestSmsDate` treats `IllegalStateException` as it treats `SQLiteException`; a test with a newest-date row that throws it shows Skip failing with its warning and without the exception's text, and fails on today's code. The Javadoc is true afterwards. The planner says whether the other exception classes of the plan's R2 are taken too.
- [ ] AC-2 (point 2): a limited first run that meets a row it cannot read after it has chosen at least one SMS uploads the chosen ones; a test proves it and fails on today's code. Or the planner states why the visible failure is to stay.
- [ ] AC-3 (point 3): a contact-group read that returns no cursor, throws, or ends early fails the backup, or the planner proposes another reaction with its reason; a test proves it and fails on today's code. A group that is really empty is treated as today.
- [ ] AC-4 (point 4): `recordExaminedSms` does not rewrite a record that already holds the entry; a test counts the writes. The timing with 5,000 recorded entries is stated before and after.
- [ ] AC-5 (points 5 and 6): each is cured with a test that fails first, or stays a stated limit with the ruling named.
- [ ] AC-6 (point 7): `BulkFetcher` closes the cursors it has fetched when a later fetch throws; a test proves it and fails on today's code.
- [ ] AC-7: The selection of SMS in every other case is unchanged: the tests of stories U-070 to U-085 pass unedited, or each edit is named.

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: If the contact group's read gets a result "could not be read", it is expressed as the SMS reads express it since story U-082.

## Impact Analysis

- **Who is affected:** the owner only with a per-backup limit (points 2, 4, 5), a contact group (point 3), or a failure of the phone's own providers at the moment of a Skip or a backup (points 1, 7).
- **What is lost:** point 3 can leave received SMS out for good; the others cost a visible failure, time, second copies or an open cursor.
- **Why low:** none occurs with the owner's settings as far as known; point 3 needs a failure of the contacts provider during a backup.

## Suggested Approach

One small story. Points 1, 4 and 7 are a few lines each with one test; point 2 changes the selection that U-085's plan gates passed and needs the same care (its injections run again); point 3 lies in a file the SMS stories did not touch.

## Affected Code

- `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java`, `BulkFetcher.java`
- `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java` (`recordExaminedSms`)
- `app/src/main/java/com/zegoggles/smssync/contacts/ContactAccessor.java`

## Existing Behavior to Preserve

- The rules of stories U-070 to U-086 and BUG-051; a read error in the window rows still fails the run (U-085, SC-2, ruling 197).

## Verification Steps

- The tests of AC-1 to AC-6, seen failing first; the injections of U-084 and U-085 that guard the changed methods, run again; the gate.

## Root Cause Analysis

The same as BUG-031's: places that read the phone's data and take a failure for "nothing there", or that were outside the files the SMS stories were allowed to change.

## Technical Context

- Four comment places are incomplete since U-085 (code review, W-4): `DataTypePreferences.java:182-185` and `BackupItemsFetcher.java:59-61` (see BUG-054, Technical Context) and `BackupItemsFetcher.java:394-395` (the message can also say "no cursor" or "ended early"). `BackupQueryBuilder.java:172-173` says the forward query is unchanged; since U-084 it takes the watermark as a parameter.
- Not tested in U-085 ("only read"): that the seed cursor and the newest-date cursor are closed on the new ways out; the lock around the cure of AC-14; the half `watermark > 0` of its condition.

## Supporting Documentation

- `sdlc/artifacts/build/sprints/sprint-025/U-085/` (plan, reviews, QA results, implementation log)
- BUG-031 (closed with this record raised), BUG-032 (item 4), BUG-035 (item 2), BUG-047, BUG-054

## Implementation Notes
<!-- Added by agents during build -->

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

Raised on 2026-12-25 at the close of story U-085 from its reviews, its QA results and its plan's hand-overs. Not placed.
