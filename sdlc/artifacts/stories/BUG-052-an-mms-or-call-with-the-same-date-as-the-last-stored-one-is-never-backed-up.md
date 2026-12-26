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
  - CNTR-MODERNIZATION-007
dependencies: []
related_items:
  - BUG-051
  - BUG-053
  - U-070
platforms: []
tags: []
id: BUG-052
title: An MMS or call-log entry with the same date as the last stored one is never backed up
domain: build
origin: code-review
updated_at: '2026-12-25T00:52:59.470Z'
---

# BUG-052: An MMS or Call-Log Entry With the Same Date as the Last Stored One Is Never Backed Up

## Description

For MMS and call-log entries the app remembers one date per type, the watermark, and each backup asks the phone for entries with a date **greater than** it (`service/BackupQueryBuilder.java`: `date > ?` for both types; the MMS date is in whole seconds). There is no look-back record for these types as there is for SMS since story U-070. So an entry is never taken again once the watermark stands at its date, whether or not that entry itself was stored. Three ways lead there:

1. **A refusal or a failed upload between two entries of the same date.** Two MMS with the same second: the first is stored and the watermark moves to that second; the upload of the second throws (since BUG-051 a refusal by the server does; a lost connection always did). The next backup asks for MMS after that second and never sees the second one. Rule 6 of CNTR-MODERNIZATION-007 states this as its known gap "the same date".
2. **The limit per backup falls between two MMS of the same second, in a run that succeeds.** The query is cut at the limit; the first of the two is in, the second is not; the watermark moves to their second. No error is involved.
3. **An MMS that becomes visible later with a second that is already stored** (a message that the phone finishes downloading after a newer one was backed up, or a restored one). For SMS this is the "late-visible" case that stories U-070 to U-085 cure; MMS and calls have no such cure.

For call-log entries the date is in milliseconds, so two entries with the same date are unlikely, and case 3 hardly arises; the record keeps them for completeness.

Nothing is lost on the phone. What is missing is the backup copy of that one entry, silently and for good, unless the owner uses "Reset" and backs up again.

Found by reading: BUG-051's plan (scope concern SC-2), the review of change record CR-021, and BUG-051's security review (SR-2, which added cases 2 and 3). **Not reproduced.** Older than this engagement's changes.

## Steps to Reproduce

Not reproduced. A unit test can show case 2: two MMS rows with the same `date`, a limit per backup of 1; back up twice; the second row is never uploaded.

## Expected Behavior

Every MMS and call-log entry on the phone is backed up once, also when it shares its date with one that was stored before it.

## Actual Behavior

The entry is never selected again.

## Evidence

At the commit that closes BUG-051: `app/src/main/java/com/zegoggles/smssync/service/BackupQueryBuilder.java` (`getQueryForMMS`, about `:124-142`: `DATE > ?` with the watermark in seconds; `getQueryForCallLog`, about `:144-153`: `DATE > ?`); `preferences/DataTypePreferences.java` (`setMaxSyncedDateAfterAppend`: for MMS and call log the watermark becomes the returned date); `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-007-mail-transport.md`, Rule 6, "Known gap: the same date"; `sdlc/artifacts/build/sprints/sprint-025/BUG-051/review-security.md`, SR-2.

## Acceptance Criteria

- [ ] AC-1: Two MMS with the same date, the upload of the second fails: a later backup uploads the second. A test proves it and fails on today's code.
- [ ] AC-2: Two MMS with the same date and a limit per backup that falls between them: the next backup uploads the second. A test proves it and fails on today's code.
- [ ] AC-3: The same two cases for call-log entries, or a stated reason why they cannot arise.
- [ ] AC-4: No MMS or call-log entry is uploaded twice because of the cure, beyond what Rule 6's accepted limit already allows; a test of an ordinary run of several entries with distinct dates stays as it is.
- [ ] AC-5: Case 3 (an MMS that becomes visible later) is either cured, or stated as a limit with what would cure it; the planner proposes, and a scope concern goes to the product owner if the cure is as large as the SMS look-back.
- [ ] AC-6: Rule 6's known gap "the same date" is corrected by change record to what the fix makes true.

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: If the watermark's meaning or a new stored value changes what a restore, a Reset or a Skip must write, those are changed in the same work item and the contracts that describe them by change record.

## Impact Analysis

- **Who is affected:** the owner, for MMS that share a second (group messages and bursts of pictures can) when a limit per backup is set or an upload fails between them; with no limit set (the owner's setting) only cases 1 and 3 remain.
- **What is lost:** the backup copy of single MMS, silently.
- **Why low:** it needs two MMS in the same second and a cut exactly between them; but when it happens nothing shows it.

## Suggested Approach

For case 1 and 2: select `date >= watermark` for these types and remember which entries of the watermark's own date are already stored (their ids), or order by date and id and store both. The SMS look-back (REQ-MODERNIZATION-020) is the model; whether MMS and calls get the whole look-back (which would also cure case 3) is the planner's question for the product owner.

## Affected Code

- `app/src/main/java/com/zegoggles/smssync/service/BackupQueryBuilder.java`
- `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java`
- `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt`, `BackupItemsFetcher.java` (read; changed if the cure needs it)

## Existing Behavior to Preserve

- The SMS look-back and its record (stories U-070 to U-085); one backup at a time (U-086); the confirmed append (BUG-051).

## Verification Steps

- The tests of AC-1 to AC-4, seen failing first where the criteria say so; the gate.

## Root Cause Analysis

One date per type as the only memory of what is stored, with a strict "greater than", cannot tell two entries of the same date apart.

## Technical Context

- The MMS provider's `date` is in seconds; the app stores the MMS watermark in the same preference format as the others and divides by 1000 when it queries.
- REQ-MODERNIZATION-020 covers SMS only; no approved requirement says what "complete" means for MMS and calls (review of CR-021, its scope concern 3).

## Supporting Documentation

- BUG-051 and its work folder `sdlc/artifacts/build/sprints/sprint-025/BUG-051/` (plan, SC-2; `review-security.md`, SR-2)
- Change record CR-021; CNTR-MODERNIZATION-007 v3, Rule 6
- Decision appendix, Records 86 and the Record that closes BUG-051

## Implementation Notes
<!-- Added by agents during build -->

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

Raised on 2026-12-24 at the close of BUG-051, by ruling 191. Not placed.

### Addendum of 2026-12-25 (from the close of BUG-049)

**A new way into this gap since BUG-049 (its security review, S-3; ruling 219 (2)).** Before BUG-049 a cancelled backup always finished the upload in flight. Now a cancelled run is cut when its work has not ended within a grace of 2 s. If the cut falls on the upload of an MMS or a call-log entry that has the date of the entry of its kind stored just before it in the same run, the upload throws, nothing is recorded for it, and the next backup's query (`date > ?`, `service/BackupQueryBuilder.java:124-152`) does not take it again. In practice these are two MMS of the same second (MMS dates are whole seconds; call-log dates are milliseconds). SMS are taken again by the look-back record, with the exception CNTR-MODERNIZATION-007's Rule 6 names. The two contracts say so since CR-023's close-out. Read, not run. The cure is this record's own (a query that also takes the entries of the stored date that were not uploaded); BUG-057's check for a cancel before the upload narrows the way in but does not close the gap.

### Addendum of 2026-12-26 (from the close of story U-088)

**The contracts now name three ways into this gap without a throw** (CNTR-MODERNIZATION-007 v5, Rule 6, known gap "the same date"; CR-025): the limit per backup falls between two entries of one date; an entry becomes visible only after a later one of its kind was stored; a run is cancelled between two entries of one date. All three are reasoned from a reading of the two queries (`BackupQueryBuilder.java`: `date > ?`) and were run by nobody. **And a refusal is a way into it, as it was before story U-088:** a refused MMS or call-log entry with the date of the one stored before it is not offered again; since story U-088 its kind's mark goes with the next pass that goes through the kind and ends without another failure, and the backup then looks complete (story U-088's stated limit 2; the security review's note N-3: a server can choose which of two MMS of one second it refuses). Story U-088 built nothing of this record.
