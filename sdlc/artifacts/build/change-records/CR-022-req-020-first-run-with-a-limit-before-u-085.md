---
status: implemented
severity: medium
artifact_type: change-request
requirements:
  - REQ-MODERNIZATION-020
design_docs:
  - DES-MODERNIZATION-014
related_stories:
  - U-085
  - U-070
  - U-082
  - U-084
  - BUG-031
  - BUG-047
tags:
  - change-record
  - modernization
  - req-020
  - des-014
  - sms-watermark
  - look-back
  - first-run
  - per-run-limit
id: CR-022
title: 'REQ-MODERNIZATION-020 states the first run as story U-085 builds it: with a limit per backup and an entry in the look-back record no LIMIT is sent and recorded SMS take no place of the limit; the first upload makes the record forget what is dated at or above it; close-out edits for the requirement and for D14 of DES-MODERNIZATION-014'
type: RCR
domain: change-records
summary: 'REQ-MODERNIZATION-020 (backup completeness for late-visible messages) is changed before story U-085 is built, because the story''s first-run change (ruling 197, option (b) of its scope concern SC-1: once the look-back record holds an entry, a first backup with a limit per backup sends no LIMIT, and recorded rows are tried again but do not count against the limit) contradicts sentences that say the first run stays identical to today: AC-17, the Description, the Constraints, AC-24, AC-21 and the note on overlapping operations. The record states the new behaviour of the first run with a limit, names what stays identical, and says that the code follows with U-085. It also states the cure of the product owner''s decision PO-AB: when a backup stores the first SMS watermark, the record forgets every entry dated at or above it, so that no SMS rejected before the first upload is left out after the contact group is widened. Close-out edits after U-085''s commit record what else that build made true (notes on a read that ends early, on the first-run marker and a restore, and condition (iv) of D14 in DES-MODERNIZATION-014).'
updated_at: '2026-12-25T04:33:29.274Z'
---

# CR-022: The first run with a limit per backup, in REQ-MODERNIZATION-020 before story U-085

## Metadata

| Field | Value |
|-------|-------|
| **CR Number** | CR-022 |
| **Type** | RCR (Requirement Change), with corrections at the close that only record what the build made true |
| **Severity** | Medium |
| **Status** | Draft, reworked after the first review pass; the points of the second pass (PASS) taken (2026-12-24); frontmatter `status` is the record of state |
| **Reported By** | Requirements Analyst, on the orchestrator's instruction |
| **Date Reported** | 2026-12-24 |
| **Source** | Sprint work: two failed plan gates of story U-085, `contract-verification.md` (B-1) and `plan-review.md` (B-2); rulings 197 to 202; the product owner's decisions PO-Z, PO-AA and PO-AB; the plan's Amendment A1 |

**Part 1** is applied before U-085's start commit: the requirement states the new first run and what the first upload does, so that the build contradicts no approved sentence. A note says that the code is not there yet. **Part 2** is applied after U-085's end commit: that note goes, and two documents get what the build made true. **The record changes no code and no test.**

Line numbers are at `bbe5f6be` (`HEAD` when this was written). "The requirement" = REQ-MODERNIZATION-020; "the plan" = `sdlc/artifacts/build/sprints/sprint-025/U-085/plan.md`, with its Amendment A1 (blob `32749c58…`); `Fetcher`, `Prefs`, `BW`, `RW` = `BackupItemsFetcher.java`, `DataTypePreferences.java`, `BackupWorker.kt`, `RestoreWorker.kt` under `app/src/main/java/com/zegoggles/smssync/`. Rulings and Records are those of the decision appendix, `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md`.

---

## Finding

### Description

With a limit per backup, a first run whose oldest SMS are all rejected by the converter (no address, or outside the chosen contact group) takes the same SMS every time and never uploads anything (BUG-031, item 12). Ruling 197 cures that in U-085. The requirement says in six places that the first run does not change:

| # | Place | Sentence at `bbe5f6be` | Against the plan's edits E-17 and E-18 |
|---|-------|------------------------|----------------------------------------|
| 1 | AC-17, `:268-269` | "First run after installation, no watermark: behaviour is identical to today. Every visible SMS is selected, subject to the maximum items per sync, and uploaded once" | E-18 sends the query without `LIMIT` and does not count recorded SMS; a run can upload more than the maximum |
| 2 | Description, `:50-52` | "The fix … must not change how Skip, Reset, restore, the first run, MMS and the call log behave, except as AC-14 … and AC-16 … state." | The first run changes, and the exceptions do not name it |
| 3 | Constraints, `:421-423` | "backup and restore results are identical for the user before and after (the Skip outcome of AC-14 and the restore outcome of AC-16 differ on purpose …)" | A third difference |
| 4 | AC-24, `:323-326` | "When no row ever becomes visible below the watermark, a sequence of backups uploads the same messages, in the same order, … as the code before the fix does." | The stalled phone now uploads |
| 5 | AC-21, `:302-303` | "The extra SMS rows that a backup examines beyond today's are limited to rows dated within W below the watermark at the start of the run." | The run reads past the limit, and there is no watermark |
| 6 | Note on overlapping operations, `:57` | "a first backup does not consult the record" | E-17 reads the record when a limit is set |

**A loss that the first draft left as a question.** With this rule alone, an SMS that was rejected before the first upload can be left without a backup for good. The contact group is widened, a first run uploads some SMS, and stops at its limit (found by the review) or because the upload fails (this record's SC-1). The recorded SMS it has not reached are then above the watermark, and later runs pass over them. The loss is older than U-085; the rule removes its bound. The reason ruling 197 gave, "Nothing is lost by it", was wrong and is corrected in Record 93. The product owner decided PO-AB, the plan found the cure sound and builds it (its section 2.9, E-35, E-36), and Part 1 states the rule **with the cure**.

E-17 puts `if (!record.isEmpty()) return getFirstRunSmsItems(record, group, max);` into the first-run branch; E-18 is that method.

### Is this a change of meaning for the user?

**Yes,** for a first backup with a limit per backup set and at least one entry in the record. The backup goes past SMS it cannot convert instead of standing still, and it can upload more SMS than the limit. A second change concerns a first backup **with a limit or without**: if the contact group was widened after SMS had been rejected and before the backup with the first upload began, those SMS are now all backed up. The price is one restored SMS more on the server in a narrow case (R-4, "Price").

**Not affected:** an ordinary first backup without a limit and without a group: the same uploads in the same order. That is the owner's case; the owner uses no limit, and no group is known. Nor a first run with a limit whose record is empty. Once a watermark is stored, no rule changes: SMS above it that the first upload made the record forget are taken like new ones.

### Source of Truth

1. **The product owner, PO-AB** (2026-12-24, Record 93): "Cure it in U-085 if sound". The plan's Amendment A1 finds it sound; its section 10, "Facts for CR-022", is the source of the texts, checked against the plan's code.
2. **Ruling 197** (2026-12-24, Record 92; its reason corrected in Record 93): the story's SC-1, option (b): "Once the look-back record holds an entry, a first run with a limit per backup sends no `LIMIT`; recorded rows are tried again but do not count against the limit"; item 5 of BUG-031 stays as ruling 89 left it. SC-2, option (a): a read error in the first pass over the window rows fails the whole run. AC-5 of the story is kept.
3. **Ruling 198** (2026-12-24, Record 92): AC-5 is built with one more condition (the plan's SC-P1). SC-P2 is a stated limit: a phone with at least as many rejected SMS as the limit and no normal SMS still never backs up MMS or call-log entries.
4. **The product owner** (2026-12-24, Record 90): **PO-Z**, after a restore on a phone that has never backed up, the next backup counts the phone's own SMS of the six hours before as backed up: stated, and the advice stands, back up before you restore. **PO-AA**, a Reset during a running backup stays as it is.
5. **Ruling 199** (orchestrator, 2026-12-24, Record 93): PO-Z does not literally cover a restore that runs while a first backup builds its query, which passes over all of the phone's own SMS up to the raised date. It is accepted with the same advice (back up before you restore; do not start a restore beside a first backup) by this ruling, **not** by the owner's decision.
6. **Ruling 200** (orchestrator, 2026-12-24): the plan's SC-P6 is a stated limit. If a *restore* writes the first watermark, SMS rejected earlier and dated above it keep their entry and are passed over after the group is widened. It is stated in R-4 and goes into a bug record at U-085's close.
7. **Ruling 201** (orchestrator, 2026-12-24): this record's SC-5, a restore that overtakes a first backup before its first upload is stored, is accepted with the same advice (Z-2, Z-4).
8. **Ruling 202** (orchestrator, 2026-12-24): ruling 176's acceptance also covers a restore that is at work when a first backup stores its first upload. No text of ruling 176 changes (R-3, R-4, R-10).

Rulings 200 to 202 are written into the decision appendix with the Record that applies Part 1 (Record 94).

### Evidence

The plan's edits were applied with the plan's own tool in a scratch clone (all blobs as the plan states), and the result was read. "after" = line there.

| Fact | Where |
|------|-------|
| "First run" for the choice of SMS: the stored watermark is not above 0, so also after the sentinel -1 | `Fetcher:55` |
| Before: the plain query with its `LIMIT`, the record not read | `Fetcher:59-67` |
| After: only with a limit and a record that is not empty. All SMS are asked for in date order; the loop takes each recorded one and at most `max` others, and ends at the next other one | `Fetcher:67-70`, `:83-97` after |
| A rejected SMS is recorded, and only then stops counting | `BW:408-412`; `Prefs`, `recordExaminedSms` |
| A restore records an SMS, inserts it, then raises the watermark | `RW:460-467` |
| **After: when an upload stores the first SMS watermark, entries dated at or above it are removed, then the uploaded SMS's own entry is added.** Only this method does it, and only if the stored value was not above 0 | `Prefs:196-206` after |
| Recorded SMS dated before the first uploaded one were looked at in the same run, because the run goes in date order from the oldest and leaves none out | `Fetcher:83-97` after; without a limit the query itself |
| A restore, a Skip and a Reset write the watermark by other methods, which forget nothing in this way | `Prefs`, `raiseSmsWatermark`, `setSmsWatermarkAndSeed`, `clearLastSyncData` |
| An upload writes the marker only if no watermark above 0 was stored, or the marker is there. A first run beside which a restore has raised the watermark first leaves no marker, so the next backup seeds | `Prefs:209-211` after; SC-5 |
| With a contact group the query returns every *sent* SMS and received ones only from the group | `BackupQueryBuilder.java`, `groupSelection` |
| Nothing is removed from the record while there is no watermark | `SmsBackupWindow.java`, `prune` |
| What SMS leave for MMS and calls is the limit less all rows of the SMS cursor, recorded ones too | `BulkFetcher.java:29-33` |
| An early end: seed rows, newest date and both window passes report it; forward and first-run rows do not | `Fetcher:172`, `:267`, `:334`, `:357` after |
| **A window that ends early gives a run without SMS that ends without an error; only a read error (an exception) fails the run** | `Fetcher:192-198` after; U-085's AC-3; ruling 197, SC-2 |
| While seeding, an `SQLiteException` or `IllegalStateException` from a row counts as a failed query; any other exception fails the backup | the plan's E-14 |

---

## Triage

- **Type:** RCR. The meaning of an approved requirement changes for the first run, by ruling 197 and the product owner's decision PO-AB.
- **Root:** Requirement. It was right for story U-070; ruling 197 and PO-AB decide otherwise.
- **Layers affected:** requirement (1 file), design at the close (1 file), the story's text (1 file).
- **Severity justification:** Medium. The owner is not affected, but two plan gates fail without it.

---

## Impact Analysis

| # | Layer | Affected? | Files | Edits | Action |
|---|-------|-----------|-------|-------|--------|
| 1 | Rulings | Read only | — | — | None |
| 2 | Requirements | Yes | REQ-MODERNIZATION-020 | 12 now, 8 at the close | R-1 to R-12; Z-1 to Z-8 |
| 3 | Designs | At the close | DES-MODERNIZATION-014 | 3 | D-1 to D-3 |
| 4 | Contracts | No | — | — | None speaks of the watermark, the record or the limit |
| 5 | Stories | Yes | U-085 | 9 now | S-1 to S-9 |
| 6 | Code and tests | **No** | — | — | U-085 |

### The criteria that change their letter

| Criterion | Still testable? | Shown by, in U-085 |
|-----------|-----------------|--------------------|
| AC-17 | Yes | Unchanged part: the existing first-run tests, among them `ac15_firstRun_sendsOnlyTodaysQuery_andUploadsEverySmsOnce`. **These fail on the code before the story:** (a) `firstRun_limitOne_rejectedRowFirst_laterSmsUploaded` and `firstRun_limitOne_twoRejectedRows_laterSmsUploaded`; (b) `firstRun_limitTwo_recordedRowsDoNotCount_theOthersDo`; (c) `groupWidened_recordedSmsBehindTheStop_uploaded`; (d) `groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded`. Guards, which pass before it too: `firstRun_rejectedRowIsTriedAgain`, `firstRun_withoutALimit_everySmsOnce_rejectedOnesStayRecorded`, `laterUpload_recordedSmsAboveIt_notLookedAtAgain` |
| AC-16 | Yes | Its present tests start from a watermark and stay as they are. The exception: `cutOffRestore_restoredSmsUploadedOnceMoreAtMost`, `restoreBesideTheFirstUpload_onlyTheSmsInFlightUploadedOnceMore` (guards) |
| AC-21 | Yes, in two parts | With a watermark: story U-070's tests. First run: `firstRun_limitTwo_…` shows that the limit holds for the others. **That the SMS after the stop are not read is shown by no test, only by reading the loop;** the criterion says so |
| AC-23 | Yes | Its present test, which has a watermark. The bound before the first upload is shown by no test; it follows from the two writers of an entry before that upload |
| AC-24 | Yes | Unchanged part: its present evidence (U-085 changes one comment line of `BackupWorkerIntegrationTest` and no test in it). The first exception: the tests (a) and (b) of AC-17. The second states what stories U-070 and U-084 built |

---

## Proposed Change

### How the edits are written

- Each edit has an id, the document, its line at `bbe5f6be` as a help, the old text and the new text. **Apply by the text, not by the line.**
- The last line end of a block, before the closing fence, is not part of the text. Some texts begin or end inside a line.
- An insertion spans its place, so that the old text is gone afterwards. **Exception: R-9** adds the last paragraph of a file; its old text stays.
- The edits of one part do not overlap, and their order does not matter. `id`, `status` and `artifact_type` of every document stay.

| File key | Path |
|----------|------|
| `REQ-020` | `sdlc/artifacts/requirements/modernization/REQ-MODERNIZATION-020-backup-completeness-for-late-visible-messages.md` |
| `DES-014` | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-014-toolchain-runtime-libraries-platform-level-design.md` |
| `STORY-085` | `sdlc/artifacts/build/sprints/sprint-025/U-085-late-visible-sms-look-back-robustness-part-3.md` |

### Against the proposed texts

| Source | Here | Difference, and why |
|--------|------|---------------------|
| Contract verification, B-1, text 1 | R-4, R-5 | Taken and widened: what counts as a first run; which SMS count; what the first upload makes the record forget (PO-AB); the cost (depth check, S-4). The note stands under the section's heading, as the note of CR-019 does, not between two criteria. In AC-17 itself the case is stated and gets evidence, so that the criterion can be tested without the note |
| The same, texts 2 to 5 | R-2, R-8, R-3, R-1, R-9 | Taken |
| The same, rows d and e | R-7, R-6 | The gate wanted AC-21 and AC-24 "read with this note". Their own words change here, because their letter is what the build breaks. For AC-24 the gate named only the stalled phone; the order of uploads over the runs also differs if a first run was stopped after it had recorded a rejected SMS, so the exception names the state and not one phone |
| Plan review, B-2; C-3 | R-2, R-3, R-5, R-6; R-4 | Taken: the entry a cut-off restore leaves |
| Plan before its amendment, section 10, row 1 | R-4 | **Replaced.** "As long as no SMS has been rejected, the first run is as before" is untrue after a cut-off restore; "take no place of the limit" is true among SMS only (contract verification, R-1) |
| Row 2 | Z-2 | Taken; the overlap is attributed to ruling 199 and not to PO-Z (R-2) |
| Row 3 | Z-3, Z-4 | Taken as a note of its own beside the corrected one. Added: what an early end is and how rare, the read error in the window rows, the reads without a check beside a raise (depth check, S-1 to S-3) |
| Row 4 | D-3 | Taken; "could not be read" is limited to the seeding, because the same error in the window rows fails the run and writes neither line |
| Row 5 | Z-8, D-1, D-2 | Taken, with the dated note in the design (R-3) |
| The assignment: "in the look-back's window rows the run fails" | Z-4 | **Not taken for an early end.** By ruling 197 (SC-2) and the code only a read *error* fails the run; an early end leaves the SMS to the next backup |
| Plan, section 10, facts 1 to 14 | R-3 to R-7, R-10, R-11, Z-2 to Z-5 | Taken, except for fact 9 in one point: for an SMS a first run has not read, "less than six hours below the raised date" is not enough if the restore raised the watermark **before** the first upload. Then no marker is written, and the next backup counts the six hours as backed up. Z-4 says so; SC-5 |
| Fact 7 (a): "or stored its first upload"; accepted by ruling 202 | R-3 | **In Part 1.** The cure is stated there, and its price belongs beside it; at the close, the note of Part 1 would name a price that the note on overlapping operations does not have |
| Plan, section 2.9: "AC-16 as a sentence … holds only with that note, as before" | R-10 | **A clause in Part 1.** AC-16 says "any SMS". That was too wide since ruling 89, and the build now uploads such an SMS in runs that skipped it until now. The gates failed on sentences of this kind. The clause points to the note and accepts nothing new |
| Depth check, benchmark figures | not taken | They are a desktop's; the growth is stated without them |

### REQ-MODERNIZATION-020, edits R-1 to R-12

**R-1. [REQ-020] `:16-17` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-020
id: REQ-MODERNIZATION-020
~~~
New:
~~~text
  - CR-020
  - CR-022
id: REQ-MODERNIZATION-020
~~~

**R-2. [REQ-020] `:51-52` — Description: the exceptions**
Old:
~~~text
Skip, Reset, restore, the first run, MMS and the call log behave, except as AC-14 (a message hidden
at Skip time) and AC-16 (no restored message uploaded after an interrupted restore) state. Where a
~~~
New:
~~~text
Skip, Reset, restore, the first run, MMS and the call log behave, except as AC-14 (a message hidden
at Skip time), AC-16 (no restored message uploaded after an interrupted restore) and AC-17 (a first
run with a per-run limit, once the record holds an entry) state. Where a
~~~

**R-3. [REQ-020] `:57` — Note on overlapping operations: a first backup and the record**
Old:
~~~text
(ruling 176; a first backup does not consult the record)
~~~
New:
~~~text
or stored its first upload (rulings 176 and 202; a first backup does not leave out an SMS that the record holds, and its first upload makes the record forget what is dated at or above it)
~~~

**R-4. [REQ-020] `:236-240` — The new note on the first run, and the note of open code**
Old:
~~~text
### Skip, Reset, restore, first run, upgrade and Android's own backup

#### Acceptance Criteria
~~~
New:
~~~text
### Skip, Reset, restore, first run, upgrade and Android's own backup

> **Note (2026-12-24): a first run with a per-run limit, and the first upload (rulings 89, 176, 197,
> 198, 200 and 202; the product owner's decision PO-AB; story U-085; CR-022).** "The record" is the bookkeeping: an
> entry for each SMS that was uploaded, rejected or restored, or that a Skip or an upgrade counted as
> backed up.
>
> - **Entries before the first upload.** Two things write them. A backup does, for each SMS it examined and
>   *rejected*: no address, or outside the chosen contact group. With a group these are above all *sent*
>   SMS; the query leaves out received SMS from others, so they get no entry. And a restore does, for each
>   SMS it is about to insert. While there is no watermark, an inserted SMS has such an entry only if the
>   restore was cut off before it raised the watermark, or is just at that point: one SMS for each such
>   restore.
> - **When the limit works differently.** There is no SMS watermark above 0 (none yet, or only the sentinel
>   -1), a per-run limit is set, and the record holds at least one entry.
> - **What that run does.** Its SMS query carries no `LIMIT`. The run goes through the SMS in date order
>   from the oldest, takes every one the record holds and at most as many others as the limit, and stops at
>   the next other one; what lies behind that place waits. An SMS the record holds is tried again and takes
>   no place of the limit among SMS. Any other SMS takes one, also if it is then rejected.
> - **What the first upload does, with a limit or without.** When a backup stores the first SMS watermark
>   above 0, the record forgets every entry dated at or above it, except that of the uploaded SMS itself. Entries
>   dated before it stay: the same run has just looked at those SMS and rejected them.
> - **What follows.** An SMS that was rejected before the first upload, and no longer is because the contact
>   group was widened before the backup that makes it began, is uploaded once: by that backup or by the ones
>   after it, also if that backup stops at its limit or its upload fails after some SMS. No Reset is needed.
> - **Why.** Before, rejected SMS filled the limit in every run. With at least as many of them as the
>   limit, dated before all others, no SMS was ever uploaded (BUG-031, item 12). And an entry that stayed
>   above the first watermark kept an SMS out for good that no backup had uploaded.
> - **What stays.** Without a per-run limit, or while the record holds no entry, the first run selects its
>   SMS as the version before the fix did. A first run does not leave out an SMS because the record holds
>   it. Once a watermark is stored, later runs pass over an SMS the record holds.
> - **Price, accepted.** The one SMS of such a restore can be uploaded once more (rulings 89, 176 and 202;
>   the note on overlapping operations). An SMS that is still rejected and lies behind the place where the run
>   of the first upload ended, or has the date of that upload, is looked at once more, and takes a place of
>   the limit in one later run.
> - **Accepted limits.** (1) A run can upload more SMS than the limit: those the record holds and that
>   are no longer rejected, or that come from a restore. (2) The SMS the record holds still count against
>   what the limit leaves for MMS and the call log. A phone with at least as many rejected SMS as the limit
>   and no other SMS backs up neither, as before (ruling 198). (3) Every run converts the SMS the record
>   holds again, and nothing is removed from the record while there is no watermark. The time of a run
>   therefore grows with their number, and faster than in proportion; with very many, Android can stop an
>   automatic backup before it reaches a new SMS. (4) An SMS that is rejected once there is a watermark, or
>   by the run that makes the first upload, is not tried again after the group is widened, as since story
>   U-070. (5) If a *restore* and not an upload writes the first watermark, an SMS that was rejected before
>   and is dated above it keeps its entry and is passed over, also after the group is widened (ruling 200).

> **Code not yet there, until story U-085 is done (CR-022).** This requirement states the target. Until
> then the first run with a per-run limit behaves as before: its SMS query carries the `LIMIT`, and an SMS
> the record holds takes a place like any other. And the first upload, with a limit or without, makes the
> record forget nothing: an SMS that was rejected before and is dated at or after that upload is passed
> over by later runs, also if the contact group has been widened, and can stay without a backup until a
> Reset. Affected here: the note above; AC-17; what AC-16, AC-21, AC-23 and AC-24 say of a first run or of
> the first watermark; "or stored its first upload" in the note on overlapping operations; the exceptions
> that name AC-17 in the Description and in the Constraints. The orchestrator deletes this note when U-085
> closes.

#### Acceptance Criteria
~~~

**R-5. [REQ-020] `:268-272` — AC-17**
Old:
~~~text
- [ ] AC-17: First run after installation, no watermark: behaviour is identical to today. Every
  visible SMS is selected, subject to the maximum items per sync, and uploaded once; when the first
  run finds nothing, the sentinel -1 is written to the SMS and MMS watermarks as today
  (`BackupWorker.kt:257-261`); the app stays in its first run until a watermark exists. Evidence:
  the existing first-run tests pass without edits.
~~~
New:
~~~text
- [ ] AC-17: First run after installation, no watermark: without a per-run limit, and with one as long
  as the record holds no entry, behaviour is identical to the version before the fix. Every
  visible SMS is selected, subject to the maximum items per sync, and uploaded once; when the first
  run finds nothing, the sentinel -1 is written to the SMS and MMS watermarks as today
  (`BackupWorker.kt:257-261`); the app stays in its first run until a watermark exists. With a per-run
  limit, once the record holds an entry, a run selects in date order every SMS the record holds and at
  most as many others as the limit, and stops at the next other one. When a backup stores the first SMS
  watermark above 0, with a limit or without, the record forgets every entry dated at or above it, except that of
  the uploaded SMS. So an SMS that was rejected before that upload, and no longer is because the contact
  group was widened before the backup that makes it began, is uploaded once, by that backup or by the ones
  after it (the note "a first run with a per-run limit" above, with its price and limits). Evidence: the existing first-run tests pass
  without edits; and unit tests: (a) limit 1, and one, then two, rejected SMS dated before a normal one:
  the second, then the third, backup uploads the normal one; (b) limit 2, two rejected SMS in the record
  and three later normal ones: one backup uploads two of these, the next one the third; (c) limit 2 and a
  contact group: two sent SMS outside the group are in the record, three received ones are dated between
  them and an SMS without an address after them; after the group is set to everybody the next backups
  upload each of the five once, and one more backup uploads nothing; (d) no limit, three sent SMS outside
  the group in the record, two of them with the same date: after the group is set to everybody an upload
  stops after the first, and the next backup uploads the other two. As a guard, on a phone whose only SMS
  was rejected because of the contact group, the next backup after the group is set to everybody uploads
  it.
~~~

**R-6. [REQ-020] `:302-305` — AC-21**
Old:
~~~text
- [ ] AC-21: The extra SMS rows that a backup examines beyond today's are limited to rows dated
  within W below the watermark at the start of the run. Evidence: a unit test with a provider double
  that records which rows it returned, asserting that no row dated W or more below the watermark at
  the start of the run is returned to the backup.
~~~
New:
~~~text
- [ ] AC-21: Once there is a watermark, the extra SMS rows that a backup examines beyond today's are
  limited to rows dated within W below the watermark at the start of the run. A first run examines
  extra rows only with a per-run limit and an entry in the record (AC-17): those after the place where
  the `LIMIT` would have ended, up to the SMS at which the run stops. Evidence: a unit test with a
  provider double that records which rows it returned, asserting that no row dated W or more below the
  watermark at the start of the run is returned to the backup; for the first run, the unit test (b) of
  AC-17, and reading the loop that selects, which ends at the first SMS beyond the limit that the
  record does not hold.
~~~

**R-7. [REQ-020] `:323-329` — AC-24**
Old:
~~~text
  same folder, and leaves the same watermark after each run, as the code before the fix does.
  Evidence: `BackupWorkerWatermarkTest`
~~~
New:
~~~text
  same folder, and leaves the same watermark after each run, as the code before the fix does. An
  exception is a first run with a per-run limit once the record holds an entry: it selects as AC-17
  states, so a phone whose oldest SMS are rejected ones, at least as many as the limit, uploads its
  other SMS, which the code before the fix never did. Another, since stories U-070 and U-084: a rejected
  SMS above the watermark that the record holds is not tried again and takes no place of the limit.
  Evidence for the first exception: the unit tests (a) and (b) of AC-17. Evidence for the rest:
  `BackupWorkerWatermarkTest`
~~~

**R-8. [REQ-020] `:422-423` — Constraints, "Behaviour preserved"**
Old:
~~~text
  results are identical for the user before and after (the Skip outcome of AC-14 and the restore
  outcome of AC-16 differ on purpose, for the reasons given there).
~~~
New:
~~~text
  results are identical for the user before and after (the Skip outcome of AC-14, the restore
  outcome of AC-16 and, with a per-run limit, the first run of AC-17 differ on purpose, for the
  reasons given there and in the note on that first run).
~~~

**R-9. [REQ-020] `:521` — The end of the file, a new last paragraph (the old text stays)**
Old:
~~~text
and that sentence stays. The text of no acceptance criterion, constraint or priority is changed.
~~~
New:
~~~text
and that sentence stays. The text of no acceptance criterion, constraint or priority is changed.

Amended 2026-12-24 by CR-022, before story U-085 was built (rulings 197 to 200 and 202; the product owner's decision PO-AB): the first run with a per-run limit changes once the record holds an entry, and the first upload makes the record forget the entries dated at or above it. Changed are AC-17, AC-21, AC-24, one constraint, one sentence of the Description, one clause of the note on overlapping operations and one sentence of the Verification Method; AC-16 names the exception that this note already accepted, and AC-23 states the record's bound also for the time before the first watermark; a note on the first run is new. No number and no priority is changed. The code follows with U-085; until then a second note says so.
~~~

**R-10. [REQ-020] `:259-260` — AC-16: the exception that the note on overlapping operations accepts**
Old:
~~~text
after a restore, a later backup does not upload any SMS that the restore
  inserted, and does not skip a late-visible SMS that AC-1 requires to be uploaded. The restore's own
~~~
New:
~~~text
after a restore, a later backup does not upload any SMS that the restore
  inserted (exception: on a phone without an SMS watermark, the restored SMS that the note on overlapping
  operations names, once more; rulings 89, 176 and 202), and does not skip a late-visible SMS that AC-1
  requires to be uploaded. The restore's own
~~~

**R-11. [REQ-020] `:312-314` — AC-23: the bound, also before the first watermark**
Old:
~~~text
- [ ] AC-23: The local storage the fix adds does not grow with the age of the installation. Its size
  is bounded by the number of SMS dated within W below the watermark, and the fix story states the
  largest size it expects, with its reasoning. Keeping
~~~
New:
~~~text
- [ ] AC-23: The local storage the fix adds does not grow with the age of the installation. Once there is
  an SMS watermark, its size is bounded by the number of SMS dated less than W below the watermark or
  above it (above it: SMS that were rejected or that a restore recorded). While there is none, nothing is
  removed, and it is bounded by the number of SMS that were rejected or that a restore recorded; when a
  backup stores the first watermark, the entries dated at or above it, except that of the uploaded SMS, and
  those dated W or more below it go. The fix story states the largest size it expects, with its reasoning. Keeping
~~~

**R-12. [REQ-020] `:448` — Verification Method: the part of AC-21 that is read**
Old:
~~~text
Static: AC-12 (display lines), AC-20 and the constraints by `git diff` (no change under
~~~
New:
~~~text
Static: for AC-21 the end of the first run's loop, by reading the code; AC-12 (display lines), AC-20 and
the constraints by `git diff` (no change under
~~~

### Story U-085, edits S-1 to S-9

CR-020 changed the text of the story it preceded by script; so does this record, where the story would be untrue before it is built. The file has uncommitted changes of the orchestrator, so it is checked by text and not by blob. S-4 fills the front matter as CR-021's W-1 did for BUG-051. S-6 gives the cure a criterion, because QA judges against the story's criteria; S-7 to S-9 name it where the story lists criteria. "When BUG-031 can close" stays: the cure is no item of that bug.

**S-1. [STORY-085] `:18-19` — Frontmatter, `change_records`**
Old:
~~~text
change_records: []
related_items:
~~~
New:
~~~text
change_records:
  - CR-022
related_items:
~~~

**S-2. [STORY-085] `:208` — Existing Behavior to Preserve: the first run**
Old:
~~~text
- A first run without a limit, and one with a limit and no rejected row, are as before (REQ-MODERNIZATION-020 AC-17).
~~~
New:
~~~text
- A first run without a limit, and one with a limit as long as the record holds no entry, select their SMS as before (REQ-MODERNIZATION-020 AC-17, as changed by CR-022). New for every first run is what the first upload makes the record forget (the product owner's decision PO-AB; the same criterion).
~~~

**S-3. [STORY-085] `:338` — Supporting Documentation: when the requirement changes**
Old:
~~~text
If SC-1 is answered (a) or (b), AC-17 ("identical to today") needs a dated note by change record after this story's commit.
~~~
New:
~~~text
SC-1 is answered (b) (ruling 197): CR-022 changes AC-17 and the sentences that go with it before this story's start; its close-out edits follow after this story's commit.
~~~

**S-4. [STORY-085] `:10-12` — Frontmatter: requirement and design**
Old:
~~~text
requirements: []
design_docs: []
integration_contracts: []
~~~
New:
~~~text
requirements:
  - REQ-MODERNIZATION-020
design_docs:
  - DES-MODERNIZATION-014
integration_contracts: []
~~~

**S-5. [STORY-085] `:238` — Platform Work Breakdown: when the requirement changes**
Old:
~~~text
the notes on REQ-MODERNIZATION-020 after the commit;
~~~
New:
~~~text
CR-022 on REQ-MODERNIZATION-020 (Part 1 before the start, the close-out edits after the commit);
~~~

**S-6. [STORY-085] `:179-181` — A new criterion AC-14 after AC-13**
Old:
~~~text
No device step replaces it, and it is not reported as passed.

### Integration Criteria
~~~
New:
~~~text
No device step replaces it, and it is not reported as passed.

### E. The first upload and the record (the product owner's decision PO-AB)

- [ ] AC-14 (PO-AB, 2026-12-24, decision appendix, Record 93; REQ-MODERNIZATION-020 AC-17 as changed by CR-022; **red**: a rejected SMS that the first uploading run has not reached is never uploaded): When a backup stores the first SMS watermark above 0, with a limit per backup or without, the look-back record forgets every entry dated at or above it, except that of the uploaded SMS. So an SMS that was rejected before that upload and no longer is, because the contact group was widened before the backup that makes it began, is uploaded once, by that backup or the ones after it, also if that backup stops at its limit or its upload fails after some SMS. An ordinary first backup without a limit uploads the same SMS in the same order as before. By what the record forgets, a restored SMS is uploaded again at most once, and only the one SMS of a restore that was cut off, or is at work, between an insert and its raise of the watermark (rulings 89, 176 and 202).
  - **Red:** `groupWidened_recordedSmsBehindTheStop_uploaded` (the run stops at its limit) and `groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded` (no limit; the upload stops; one of the others has the date of the uploaded SMS).
  - **Guards:** `firstRun_withoutALimit_everySmsOnce_rejectedOnesStayRecorded` (the ordinary first backup), `laterUpload_recordedSmsAboveIt_notLookedAtAgain` (only the first watermark does it), `cutOffRestore_restoredSmsUploadedOnceMoreAtMost`, `restoreBesideTheFirstUpload_onlyTheSmsInFlightUploadedOnceMore`. All six are in `SmsFirstRunTest`.
  - **Injections,** by the protocol of AC-11, with the complete failing sets in the plan:

  | Id | Injection (one change) | Must fail at least |
  |----|------------------------|--------------------|
  | M-H25 | the record forgets nothing | both `groupWidened_…` |
  | M-H26 | only entries above the first watermark go, not those of its date | `groupWidened_uploadStops…` |
  | M-H27 | the record forgets at every upload | `laterUpload_…`, `restoreBeside…` |
  | M-H28 | the whole record goes at the first watermark | `firstRun_withoutALimit_…` |
  | M-H29 | the record forgets after the uploaded SMS has been added | `cutOffRestore_…`, `restoreBeside…`, `firstRun_withoutALimit_…`, `laterUpload_…`, both `groupWidened_…` |

### Integration Criteria
~~~

**S-7. [STORY-085] `:178` — AC-13, Gate: what the end gate shows**
Old:
~~~text
with 0 failed tests and no more skipped tests than at `<start>`. No coverage floor is lowered
~~~
New:
~~~text
with 0 failed tests and no more skipped tests than at `<start>`. The end gate runs every test named in AC-1 to AC-8 and AC-14. No coverage floor is lowered
~~~

**S-8. [STORY-085] `:193` — Affected Code: `DataTypePreferences.java`**
Old:
~~~text
| - | Check and write of the first-run marker under the lock |
~~~
New:
~~~text
| - | Check and write of the first-run marker under the lock (AC-7); in the write after an upload, what the first watermark makes the record forget (AC-14) |
~~~

**S-9. [STORY-085] `:197` — Affected Code: the new tests**
Old:
~~~text
(AC-10) | - | AC-1 to AC-8 |
~~~
New:
~~~text
(AC-10) | - | AC-1 to AC-8, AC-14 |
~~~

---

## Close-out edits for the close of story U-085

Applied by the orchestrator after U-085's last commit (`<end>`), all together. `<fetcher>` = `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java`. The searches of the code print nothing at `bbe5f6be`; their results after the fix were seen in a scratch clone with the amended plan applied.

| Edit | What must be true | What shows it |
|------|-------------------|---------------|
| Z-1, Z-8 | A first run with a limit chooses as R-4 says | U-085's AC-6 passes in the end gate, with the tests (a) and (b) of the table above. `git grep -nF "return getFirstRunSmsItems(record, group, max);" <end> -- <fetcher>` prints one line |
| Z-1, Z-8 | **The cure:** the first watermark that an upload stores makes the record forget the entries dated at or above it | The two `groupWidened_…` tests and the guards `firstRun_withoutALimit_…`, `laterUpload_…`, `cutOffRestore_…` and `restoreBesideTheFirstUpload_…` pass. `git grep -nF "record.removeIf(entry -> SmsBackupWindow.dateOf(entry) >= watermark);" <end> -- app/src/main` prints one line, in `DataTypePreferences.java`, below `if (stored <= 0 && watermark > 0) {`. **With `>` instead of `>=` the condition is not met** |
| Z-2 | BUG-047 exists; PO-Z and rulings 199 and 201 stand in the decision appendix | `git grep -n -e "Ruling 199" -e "Ruling 201" -e "PO-Z, on story" <end> -- sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md` prints three lines, one for each. A search of the whole tree would find this record |
| Z-3, Z-4, D-3 | Reads that end early are reported in the four places; a failed seeding looks for a Skip's marker; a read error in the window rows still fails the run | U-085's AC-1 to AC-5 and the test `windowReadError_firstPass_failsTheFetch_cursorClosed` pass. `git grep -nF "failIfEndedEarly(" <end> -- <fetcher>` prints five lines (the method and four calls); `git grep -nF "preferences.getMaxSyncedDate(DataType.SMS) <= watermark" <end> -- <fetcher>` prints one |
| Z-5 | Check and write of the first-run marker are one step under the record's lock | U-085's AC-7 and IC-2 pass. `git grep -nF "markFirstRunDone()" <end> -- app/src/main` prints two lines, in `DataTypePreferences.java` and `BackupWorker.kt` |
| Z-6 | PO-AA stands in the decision appendix, and U-085 did not change what a Reset does | Record 90; the story's diff |
| Z-7 | As Z-2 and Z-6 | As there |
| D-1, D-2 | All other close-out edits are applied | The script applies them together |
| All | Both documents are as this record left them | The script compares their LF blobs and writes nothing if one differs. If `git log` explains the difference, the orchestrator gives the record's path and the present blobs as the last arguments |

If a line is written in another form, the search is adapted; the criteria decide. **If U-085 is built otherwise than R-4 or Z-4 says, none is applied by this script:** it writes all eleven or nothing. The difference goes to a new change record, which also takes over Z-2, Z-6 and Z-7, because these do not depend on the build. If the plan gates should reject the cure after Part 1 is applied, Part 1 **and the close-out edits** are corrected by a change record before the build.

**Z-1. [REQ-020] The note of open code**
Old:
~~~text
> **Code not yet there, until story U-085 is done (CR-022).** This requirement states the target. Until
> then the first run with a per-run limit behaves as before: its SMS query carries the `LIMIT`, and an SMS
> the record holds takes a place like any other. And the first upload, with a limit or without, makes the
> record forget nothing: an SMS that was rejected before and is dated at or after that upload is passed
> over by later runs, also if the contact group has been widened, and can stay without a backup until a
> Reset. Affected here: the note above; AC-17; what AC-16, AC-21, AC-23 and AC-24 say of a first run or of
> the first watermark; "or stored its first upload" in the note on overlapping operations; the exceptions
> that name AC-17 in the Description and in the Constraints. The orchestrator deletes this note when U-085
> closes.

#### Acceptance Criteria

- [ ] AC-13: Skip
~~~
New:
~~~text
#### Acceptance Criteria

- [ ] AC-13: Skip
~~~

**Z-2. [REQ-020] `:57` — Note on overlapping operations: the two concerns that were open**
Old:
~~~text
Not covered here, and open as scope concerns of story U-085: a result of several pages whose rows change during the upload, so that one SMS is uploaded again or skipped (its SC-6); and a first restore that raises the watermark between a first backup's first reading of it and the building of that backup's query: the query then asks only for SMS dated above the raised watermark, and this and later backups pass over the phone's own SMS dated at or below it (its SC-4).
~~~
New:
~~~text
Not covered here: a result of several pages whose rows change during the upload, so that one SMS is uploaded again or skipped (BUG-047). Three outcomes of a restore on a phone that has never backed up are accepted, with the advice to back up before a restore. After such a restore the next backup counts the phone's own SMS of the six hours below the watermark that the restore has set as backed up (the product owner's decision PO-Z); older ones are out of the look-back's reach. And a first restore can raise the watermark between a first backup's first reading of it and the building of that backup's query: the query then asks only for SMS dated above the raised watermark, and this and later backups pass over the phone's own SMS dated at or below it (accepted with the same advice as PO-Z, and not to start a restore beside a first backup: ruling 199). The raise can also come after that query and before the first upload is stored. SMS dated at or below the raised date that this first backup then leaves waiting, at its limit or because its upload stops, are not taken by later backups, also when they are less than six hours below that date: the next backup counts those as backed up (accepted with the same advice: ruling 201).
~~~

**Z-3. [REQ-020] `:156` — Note on a query that gets no answer: an answer that ends early**
Old:
~~~text
got no answer from the phone takes no SMS, leaves the SMS watermark,
~~~
New:
~~~text
got no answer from the phone, or one that ended early (next note), takes no SMS, leaves the SMS watermark,
~~~

**Z-4. [REQ-020] `:156-160` — A new note after it: a read that ends early**
Old:
~~~text
A Skip that cannot read the phone's SMS fails and changes nothing.

#### Acceptance Criteria
~~~
New:
~~~text
A Skip that cannot read the phone's SMS fails and changes nothing.

> **Note (CR-022, at the close of story U-085; rulings 197 and 198): a read of the phone's SMS that ends
> early.** A read ends early when the phone announced more rows than the app could then read, because the
> phone's message store stopped answering in between. An answer that fits one page arrives whole, so this
> is to be expected only with a very long answer. Such a read is not taken for a complete one: in the note
> above, and where it explains AC-1, AC-4, AC-14 and AC-18, "answered" means answered to the last
> announced row.
>
> - **Look-back:** the backup takes no SMS, as if there had been no answer, and ends without an error. A
>   row that cannot be read (an error, not an early end) fails the whole backup, as before.
> - **Seeding after an upgrade:** rows that end early, or cannot be read because of an `SQLiteException` or
>   an `IllegalStateException`, count as not answered. The record is not marked as complete, this backup
>   uploads the SMS above the watermark and does not look back, and the next one seeds. If a Skip has
>   marked the record meanwhile and has set no later date than the watermark this backup works from, the
>   backup looks back all the same.
> - **Skip:** it fails and changes nothing.
> - **SMS above the watermark, and a first run:** not checked. An SMS that was not read is dated no
>   earlier than those that were, so it waits for the next backup, in a first run too. If a restore raises
>   the watermark above it meanwhile, the next backup takes it only if it is less than six hours below the
>   raised date (ruling 162), and in a first run, or in a backup whose seeding failed, only if the record
>   is marked as complete by then (rulings 201 and 203): in a first run that is so if its first upload
>   was stored before the raise; a backup whose seeding failed does not mark it.
>
> A row that is deleted or added while an answer is being read is not noticed this way (BUG-047).

#### Acceptance Criteria
~~~

**Z-5. [REQ-020] A new note before the one on the first run with a limit: the marker and a restore**
Old:
~~~text
### Skip, Reset, restore, first run, upgrade and Android's own backup

> **Note (2026-12-24): a first run with a per-run limit
~~~
New:
~~~text
### Skip, Reset, restore, first run, upgrade and Android's own backup

> **Note (CR-022, at the close of story U-085): the sentinel -1 of AC-17 and a restore.** A first run that
> finds nothing writes -1 only while no data type has a watermark. Check and write are one step under the
> record's lock, so -1 no longer replaces an SMS watermark that a restore stores at the same time. Before,
> it could, and the next backup then uploaded the restored SMS.

> **Note (2026-12-24): a first run with a per-run limit
~~~

**Z-6. [REQ-020] `:57` — Note on overlapping operations: the Reset**
Old:
~~~text
would have caught can be missed (ruling 149).
~~~
New:
~~~text
would have caught can be missed (ruling 149; it stays so by the product owner's decision PO-AA).
~~~

**Z-7. [REQ-020] `:57` — Note on overlapping operations: the rulings in its title**
Old:
~~~text
153, 155, 162, 175 and 176).**
~~~
New:
~~~text
153, 155, 162, 175, 176, 199 and 201; the product owner's decisions PO-Z and PO-AA).**
~~~

**Z-8. [REQ-020] The amendment line of this record**
Old:
~~~text
The code follows with U-085; until then a second note says so.
~~~
New:
~~~text
U-085 brought the code there. At its close the notes on overlapping operations and on a query that gets no answer were corrected, and two notes were added, on a read of the phone's SMS that ends early and on the sentinel -1 beside a restore; these change the text of no acceptance criterion, constraint or priority.
~~~

**D-1. [DES-014] `:38-39` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-020
type: ''
~~~
New:
~~~text
  - CR-020
  - CR-022
type: ''
~~~

**D-2. [DES-014] `:72-75` — A note after the CR-020 note**
Old:
~~~text
> backup at a time, Rule 9). Where story S4 relies on that contract, v6 is meant.

## Overview
~~~
New:
~~~text
> backup at a time, Rule 9). Where story S4 relies on that contract, v6 is meant.

> Note added by CR-022 at the close of story U-085 (no decision of this design changes). The explanation of
> condition (iv) in the stop rule of D14 also names an answer of the phone that ended early or could not be
> read. The condition itself, the outcomes and the beginnings of the three log lines are the same.

## Overview
~~~

**D-3. [DES-014] `:1473-1474` — D14, "Stop rule", condition (iv)**
Old:
~~~text
such a line means that a query failed (the last one also for MMS
  or the call log), and that run
~~~
New:
~~~text
such a line means that a query failed (the last one also for MMS
  or the call log) or, for the first two lines and from story U-085 on, that the rows of its answer ended
  early or, in the seeding, could not be read; and that run
~~~

---

## Addition of 2026-12-25, before the close-out (ruling 203)

Written by the orchestrator after story U-085's end commit `8e441332` and before `closeout` and `close` were run. Ruling 203 (Record 95) took three remarks of U-085's plan (section 10, "Three remarks for the orchestrator") that concern words of this record and not the code. The plan's gates passed them at their second round. The script reads its texts from this record, so the corrections are made here and never by hand in the requirement.

| What | Before | Now | Why |
|------|--------|-----|-----|
| **Z-4,** the last sentence of its fourth point (changed in place above) | "…, and in a first run only if the first upload was stored before that raise (ruling 201)." | "…, and in a first run, or in a backup whose seeding failed, only if the record is marked as complete by then (rulings 201 and 203): in a first run that is so if its first upload was stored before the raise; a backup whose seeding failed does not mark it." | There is a second kind of run whose upload writes no marker: the first backup after an upgrade whose seeding failed. After a restore's raise the next backup seeds and counts such an SMS as backed up too (ruling 203). Seen in the planner's model on the code before and after U-085; not on a phone |
| **Z-9,** new | The note on the first run (R-4, applied in Part 1): "Entries dated before it stay" | Those dated six hours or more below the first upload are removed in the same write | The pruning that has been there since story U-070 removes them; AC-23 as reworded by R-11 says so already. Harmless, because no query reaches them again; the two sentences of the requirement differed |
| **Z-10,** new | AC-24's evidence (R-12, applied in Part 1): the two test classes "pass without edits" | "pass without edits to their statements" | U-085 changed one comment line of `BackupWorkerIntegrationTest.kt`, as the story's AC-9 asks. No statement of a test changed (QA results of U-085, AC-9 and AC-12) |
| **The script,** its first test | `len(close) == 11` | `len(close) == 13` | Z-9 and Z-10. Wherever this record says "eleven" close-out edits or "Z-1 to Z-8", read thirteen and Z-1 to Z-10 |
| **"After close-out" blobs of `REQ-020`** in the table of blobs | `8d67ae7c68907dc5f7cacff0063e6e83eb7f95ea` | The value in the table now | Computed again with the three corrections. `DES-014` is unchanged: D-1 to D-3 are as reviewed |

The section "The output" below shows the run of 2026-12-24 with the earlier values and stays as it happened. Z-9 and Z-10 overlap no other edit; the script tries the thirteen in both orders. **The conditions of the close-out were checked on `8e441332`:** the five searches of the code print 1, 1 (in `DataTypePreferences.java`, below `if (stored <= 0 && watermark > 0) {`), 5, 1 and 2 lines; the search of the decision appendix prints three lines (PO-Z, ruling 199, ruling 201); BUG-047 exists; U-085's end gate and an executed run of the gate on the commit show 1106 tests, 0 failures, 2 skipped.

**Z-9. [REQ-020] The note on the first run with a limit: entries dated before the first upload**
Old:
~~~text
Entries
>   dated before it stay: the same run has just looked at those SMS and rejected them.
~~~
New:
~~~text
Entries
>   dated before it stay, except those dated six hours or more below it, which are removed in the same write
>   (AC-23) and which no query reaches again. The same run has just looked at the SMS of the entries that
>   stay and rejected them.
~~~

**Z-10. [REQ-020] AC-24, the evidence for the rest**
Old:
~~~text
`BackupWorkerWatermarkTest` and `BackupWorkerIntegrationTest` pass without edits (so the
~~~
New:
~~~text
`BackupWorkerWatermarkTest` and `BackupWorkerIntegrationTest` pass without edits to their statements (so the
~~~

## Order of application

R and S in any order; the script tries both directions. **Before** U-085's start commit: its AC-12 allows no change under `sdlc/artifacts/design` and `sdlc/artifacts/requirements` between start and end. Z and D, in any order, **after** its end commit.

---

## Applier's check

### The script

Save it as `cr022.py` in a folder outside every repository and run it from there. It reads edits, paths and blobs from this record. A document keeps its own line endings; an inserted line gets the ending of its place.

```python
"""CR-022 applier. Usage, from a folder outside every repository:
   python -I -X utf8 cr022.py <root> check|apply|applied|closeout|close [record [blob of REQ-020 [blob of DES-014]]]
check:    applies R and S in memory, both ways round, compares the blobs, simulates the close-out.
apply:    the same check; writes the requirement and the story only if nothing is bad.
applied:  reads the documents as they are: old texts gone, new texts once, end blobs.
closeout: at U-085's close, applies Z and D in memory, both ways round. Writes nothing. Both documents must
          have their recorded end blobs (LF form), or those given as the last arguments.
close:    the same; writes the requirement and the design only if nothing is bad."""
import hashlib, os, re, sys
here = os.path.abspath(os.getcwd())
while True:
    if os.path.exists(os.path.join(here, '.git')): sys.exit('stop: the current directory is inside a repository')
    if os.path.dirname(here) == here: break
    here = os.path.dirname(here)
if len(sys.argv) < 3 or sys.argv[2] not in ('check', 'apply', 'applied', 'closeout', 'close'): sys.exit(__doc__)
root, mode = sys.argv[1], sys.argv[2]
REC = 'sdlc/artifacts/build/change-records/CR-022-req-020-first-run-with-a-limit-before-u-085.md'
def raw(p):
    with open(p, 'rb') as f: return f.read().decode('utf8')
def lf(t): return t.replace('\r\n', '\n')
def blob(t): return hashlib.sha1(b'blob %d\0' % len(t.encode('utf8')) + t.encode('utf8')).hexdigest()
rec = lf(raw(sys.argv[3] if len(sys.argv) > 3 else os.path.join(root, REC)))
paths = dict(re.findall(r'^\| `([A-Z]+-\d+)` \| `(sdlc/[^`]+)` \|', rec, re.M))
# key -> start LF, start working copy, end LF, end working copy, close LF, close working copy
want = {k: re.findall(r'`(\w{40})`', r) for k, r in re.findall(r'^\| `([A-Z]+-\d+)` blobs (\|.*)$', rec, re.M)}
rows = re.findall(r'^\*\*([RSZD]-\d+)\. \[([A-Z]+-\d+)\][^\n]*\*\*\nOld:\n~~~text\n(.*?)\n~~~\n'
                  r'New:\n~~~text\n(.*?)\n~~~$', rec, re.M | re.S)
edits, close = [r for r in rows if r[0][0] in 'RS'], [r for r in rows if r[0][0] in 'ZD']
bad = 0
def test(ok, *what):
    global bad
    bad += not ok
    print('ok ' if ok else 'BAD', *what)
def do(text, old, new):
    m = re.search('\r?\n'.join(re.escape(l) for l in old.split('\n')), text)
    i = text.find('\n', m.start())
    end = '\r\n' if i > 0 and text[i - 1] == '\r' else '\n'
    return text[:m.start()] + new.replace('\n', end) + text[m.end():]
def run(text, order, show):
    first, text = text, dict(text)
    for i, k, o, n in order:
        # Z-1 only deletes: its new text is there before, inside the old one. R-9 only adds: its old text stays.
        s, b, was = lf(first[k]).count(o), lf(text[k]).count(o), lf(text[k]).count(n)
        good = s == b == 1 and was == o.count(n)
        if b == 1: text[k] = do(text[k], o, n)
        a = lf(text[k]).count(o), lf(text[k]).count(n)
        good = good and a == (n.count(o), 1)
        if show or not good:
            test(good, i, k, 'old at start %d, old before %d, new before %d; old after %d, new after %d' % ((s, b, was) + a))
    return text
def compare(text, at, name):
    for k, w in want.items():
        test(blob(lf(text[k])) == w[at], k, name, 'blob, LF form', blob(lf(text[k])))
        if '\r\n' not in text[k]: test(blob(text[k]) == w[at + 1], k, name, 'blob, working copy', blob(text[k]))
        else: print('    ', k, name, 'working copy has other line endings than recorded; not compared')
def closing(text):
    out = run(text, close, True)
    test(run(text, close[::-1], False) == out, 'close-out: reverse order gives the same texts')
    test('Code not yet there' not in out['REQ-020'], 'after the close-out: no note of open code')
    return out
def store(text, keys):
    for k in keys:
        with open(os.path.join(root, paths[k]), 'wb') as f: f.write(text[k].encode('utf8'))
    print('written: %d documents' % len(keys))
start = {k: raw(os.path.join(root, p)) for k, p in paths.items()}
test(len(paths) == 3 and len(edits) == 21 and len(close) == 13 and set(want) == {'REQ-020', 'DES-014'}
     and all(len(w) == 6 for w in want.values()), 'paths, edits, close-out edits and blobs read from the record')
if mode in ('closeout', 'close'):
    for n, k in enumerate(('REQ-020', 'DES-014')):
        now, base = blob(lf(start[k])), sys.argv[4 + n] if len(sys.argv) > 4 + n else want[k][2]
        test(now == base, k, 'is as expected before the close-out; blob, LF form', now)
    out = closing(start)
    if mode == 'close' and not bad: store(out, ('REQ-020', 'DES-014'))
elif mode == 'applied':
    for i, k, o, n in edits: test((lf(start[k]).count(o), lf(start[k]).count(n)) == (n.count(o), 1), i, k, 'old text gone (R-9: stays), new text once')
    compare(start, 2, 'end')
else:
    compare(start, 0, 'start')
    end = run(start, edits, True)
    test(run(start, edits[::-1], False) == end, 'reverse order gives the same texts')
    compare(end, 2, 'end')
    compare(closing(end), 4, 'close')
    if mode == 'apply' and not bad: store(end, ('REQ-020', 'STORY-085'))
print('mode', mode, 'texts', len(edits), 'close-out', len(close), 'bad', bad)
sys.exit(1 if bad else 0)
```

- **Before applying:** `python -I -X utf8 cr022.py <repository> check` ends in `bad 0`, exit code 0.
- **Applying:** `… apply` ends in `written: 2 documents` and `bad 0`; then `… applied` ends in `bad 0`. A further `check` reports `BAD`, as it must.
- **At U-085's close:** `… closeout`, then `… close`. Both refuse a document that has changed since `apply`, unless its blob is given.

### The blobs

| Document | Start, LF | Start, working copy | End, LF | End, working copy | After close-out, LF | After close-out, working copy |
|----------|-----------|---------------------|---------|-------------------|---------------------|-------------------------------|
| `REQ-020` blobs | `6a9845ce49f81bc617ccf07b6db67c431b85d399` | `6a9845ce49f81bc617ccf07b6db67c431b85d399` | `9ce4c75c49ff1dde586e74cb7a6b5399ba57b5bd` | `9ce4c75c49ff1dde586e74cb7a6b5399ba57b5bd` | `88dec72ce6f95264d08c3f07d49c12e98b8e3f21` | `88dec72ce6f95264d08c3f07d49c12e98b8e3f21` |
| `DES-014` blobs | `1e6068184aa10823f23c2944c66876104bd8acb0` | `1e6068184aa10823f23c2944c66876104bd8acb0` | `1e6068184aa10823f23c2944c66876104bd8acb0` | `1e6068184aa10823f23c2944c66876104bd8acb0` | `8c8e91645854ff1e697f4357319972602b91689f` | `8c8e91645854ff1e697f4357319972602b91689f` |

**How they were computed:** the documents were copied from the working copy to a scratch folder outside the repository and the script was run on the copies (`apply`, then `close`). "Working copy" is `git hash-object --no-filters` of the copy, "LF" the same on the text with every CRLF turned into LF. The two are equal, because both documents have LF throughout in this working copy. The start values equal the blobs of `HEAD`. If Git checks a document out with CRLF, the script compares the LF form only. The design does not change in Part 1.

**The story's file is not compared by blob.** Its old texts must be there once, which the script tests. As it is today (`107daf4cde146c9d13fcbc9b5e0121de9f34c1ef`), S-1 to S-9 give `0b54a2f3cdec397dca041d3d556029eb42b75ecf`.

If a hook of the framework changes `updated_at` when a document is written, `applied` reports a wrong blob; `git diff` must then show that line as the only surplus.

### The output

Run on 2026-12-24, after the second review pass, on fresh scratch copies, with the script taken out of this record.

```text
$ cr022.py <copies> check
ok  paths, edits, close-out edits and blobs read from the record
ok  REQ-020 start blob, LF form 6a9845ce49f81bc617ccf07b6db67c431b85d399
ok  REQ-020 start blob, working copy 6a9845ce49f81bc617ccf07b6db67c431b85d399
ok  DES-014 start blob, LF form 1e6068184aa10823f23c2944c66876104bd8acb0
ok  DES-014 start blob, working copy 1e6068184aa10823f23c2944c66876104bd8acb0
ok  R-1 REQ-020 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  R-2 REQ-020 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  R-3 REQ-020 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  R-4 REQ-020 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  R-5 REQ-020 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  R-6 REQ-020 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  R-7 REQ-020 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  R-8 REQ-020 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  R-9 REQ-020 old at start 1, old before 1, new before 0; old after 1, new after 1
ok  R-10 REQ-020 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  R-11 REQ-020 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  R-12 REQ-020 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  S-1 STORY-085 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  S-2 STORY-085 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  S-3 STORY-085 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  S-4 STORY-085 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  S-5 STORY-085 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  S-6 STORY-085 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  S-7 STORY-085 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  S-8 STORY-085 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  S-9 STORY-085 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  reverse order gives the same texts
ok  REQ-020 end blob, LF form 9ce4c75c49ff1dde586e74cb7a6b5399ba57b5bd
ok  REQ-020 end blob, working copy 9ce4c75c49ff1dde586e74cb7a6b5399ba57b5bd
ok  DES-014 end blob, LF form 1e6068184aa10823f23c2944c66876104bd8acb0
ok  DES-014 end blob, working copy 1e6068184aa10823f23c2944c66876104bd8acb0
ok  Z-1 REQ-020 old at start 1, old before 1, new before 1; old after 0, new after 1
ok  Z-2 REQ-020 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-3 REQ-020 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-4 REQ-020 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-5 REQ-020 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-6 REQ-020 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-7 REQ-020 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Z-8 REQ-020 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  D-1 DES-014 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  D-2 DES-014 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  D-3 DES-014 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  close-out: reverse order gives the same texts
ok  after the close-out: no note of open code
ok  REQ-020 close blob, LF form 8d67ae7c68907dc5f7cacff0063e6e83eb7f95ea
ok  REQ-020 close blob, working copy 8d67ae7c68907dc5f7cacff0063e6e83eb7f95ea
ok  DES-014 close blob, LF form 8c8e91645854ff1e697f4357319972602b91689f
ok  DES-014 close blob, working copy 8c8e91645854ff1e697f4357319972602b91689f
mode check texts 21 close-out 11 bad 0
exit 0

$ cr022.py <copies> closeout        (before apply)
BAD REQ-020 is as expected before the close-out; blob, LF form 6a9845ce49f81bc617ccf07b6db67c431b85d399
BAD Z-1 REQ-020 old at start 0, old before 0, new before 1; old after 0, new after 1
BAD Z-5 REQ-020 old at start 0, old before 0, new before 0; old after 0, new after 0
BAD Z-8 REQ-020 old at start 0, old before 0, new before 0; old after 0, new after 0
BAD Z-8 REQ-020 old at start 0, old before 0, new before 0; old after 0, new after 0
BAD Z-5 REQ-020 old at start 0, old before 0, new before 0; old after 0, new after 0
BAD Z-1 REQ-020 old at start 0, old before 0, new before 1; old after 0, new after 1
mode closeout texts 21 close-out 11 bad 7

$ cr022.py <copies> close        (before apply)
mode close texts 21 close-out 11 bad 7
(nothing written)

$ cr022.py <copies> apply
written: 2 documents
mode apply texts 21 close-out 11 bad 0

$ cr022.py <copies> applied
mode applied texts 21 close-out 11 bad 0

$ cr022.py <copies> check        (again, on the changed copies)
mode check texts 21 close-out 11 bad 50

$ cr022.py <copies> apply        (again)
mode apply texts 21 close-out 11 bad 50
(nothing written)

$ cr022.py <copies> closeout
mode closeout texts 21 close-out 11 bad 0

$ cr022.py <copies> close
written: 2 documents
mode close texts 21 close-out 11 bad 0

$ cr022.py <copies> close        (again)
mode close texts 21 close-out 11 bad 24
```

`check` was also run read-only against the repository from the scratch folder: `mode check texts 21 close-out 11 bad 0`, exit code 0; the three documents were unchanged afterwards. Started from inside the repository, the script stops at once. On copies turned to CRLF, `apply` and `close` end in `bad 0`, and the documents stay CRLF throughout.

---

## Cascade Analysis

**Root Layer:** Requirement. **Root Defect:** it promises an unchanged first run, and ruling 197 and PO-AB change it. **Cascade Direction:** requirement and story text (Part 1), then the code (U-085), then Part 2.

### Searches

At `bbe5f6be`, ignoring case, over `sdlc/artifacts/requirements`, `sdlc/artifacts/design` and the stories of sprint 025: "first run", "first-run", "first backup", "first-backup", "identical to today", "maximum items", `LIMIT`, "per-run", "does not consult the record", "-1". Nearly all hits of "-1" are parts of ids such as AC-1 and ADR-006-1; only those that name the watermark or a setting were read.

| Place | What it says | Disposition |
|-------|--------------|-------------|
| REQ-020 `:51`, `:57` (first backup), `:268-272`, `:302-305`, `:323-329`, `:421-423` | the six sentences | Edited here (R-2, R-3, R-5 to R-8) |
| REQ-020 AC-16 `:259-260` | "any SMS that the restore inserted" | Edited here (R-10) |
| REQ-020 AC-23 `:312-314`; Verification Method `:448` | the record's bound; what is read and not tested | Edited here (R-11, R-12) |
| REQ-020 Description `:42-43` ("exactly once"), AC-9, AC-11 | no message is lost by a stop or a failed upload | Stand: with the cure they hold for both sequences of the review. The limits (4) and (5) of R-4 concern SMS that were rejected, as AC-2 allows |
| REQ-020 `:57` (concerns, Reset, title), `:156` | open concerns of U-085; an unanswered query | Edited at the close (Z-2 to Z-4, Z-6, Z-7) |
| REQ-020 `:57`, the sentence on AC-21 | rows above the watermark that are already recorded | Stands: it speaks of a run that has a watermark |
| REQ-020 `:87-100` | "What the code does today", at `b9fd172f`; the sentinel, the shared limit | Stands: dated |
| REQ-020 AC-1, AC-6, AC-22 | the limit for late SMS and for SMS above the watermark | Stand: a watermark exists there |
| REQ-020 AC-15 `:252-258` | after a Reset the app is in its first run; more than one backup with a maximum | Stands: a Reset empties the record. AC-17 then applies as changed |
| REQ-020 AC-18, AC-19, AC-20 | the upgrade; another phone; MMS and call-log queries | Stand. MMS and calls get what they got from the shared limit |
| REQ-020 `:355-376` (Rationale), `:425-452` | the bound; out of scope; verification | Stand |
| DES-014 `:1473-1474` | condition (iv) | Edited at the close (D-3) |
| DES-014 `:1332-1342` | the query "with an optional `LIMIT`"; "a run that has a watermark" | Stands: the `LIMIT` is optional, and the first run is not described |
| DES-014 `:1398`, `:1429`, `:1467`, `:1519` | the measurement starts after a completed first backup | Stands |
| DES-014, outcome "Gap not ruled out" | "a run that logs a failed query is excluded by (iv)" | Stands: such a run is still excluded |
| DES-014 `:1545` | "the handling of restore, Skip, first run and upgrade" belongs to BUG-021 | Stands |
| CNTR-004 `:86-88`, `:189`, `:220`, `:317`, `:339`; DES-005 `:450`, `:471` | the first run of a *scheduled* backup; `-1` as "Never" | Another meaning |
| CNTR-007 `:376` | -1 for an upload call without a message | Another meaning |
| REQ-001, REQ-005, REQ-017 to -019; DES-001, -003, -006, -008; CNTR-003, -005 | permission prompts, coverage limits, other uses | Another meaning |

### Stories

| Story | What it cites | Disposition |
|-------|---------------|-------------|
| U-085 | AC-17, twice; when the requirement changes | Edited here (S-2, S-3, S-5); the cure gets a criterion (S-6 to S-9) |
| U-088 | REQ-020 AC-9 and AC-11 (`:411`); the shared limit (`:308`, `:320`) | Stands. Neither AC-17 nor the app's first run is cited |
| U-089 | AC-15 (`:222`); a kind the limit left out (`:98`, `:137`, `:284`) | Stands |
| U-073 | REQ-020 as "the completeness rule … not changed here" (`:354`). Its own AC-17, AC-21 and AC-24 are other criteria | Stands: U-073 does not change it |
| BUG-049, BUG-051 | Nothing on the first run | Stand |
| U-082 `:157`, U-084 `:161` | "The first run without a watermark is as before (… AC-17)" | Closed; true of what they built |
| BUG-021 (in `sdlc/artifacts/stories`), AC-6 and AC-7 | "First run (no watermark): behaviour identical to today" | Closed; the requirement governs where the two differ (its Notes) |

**For U-085's plan and story** (not edited here):

1. The plan's fact 9 and row "Forward rows" of its 2.8: see "Against the proposed texts" and SC-5. No code depends on it.
2. The comment of E-18 names only "no longer rejected" as the way past the limit; a restored SMS is the other.
3. The story now has a criterion for the cure, AC-14 (S-6). The plan's table of criteria (its section 13) lists the tests under PO-AB and does not name it yet.
4. The plan's start commit is the one that applies this record, and its start check reads the requirement's blob from it.

### Affected In-Progress Work

| Story | Sprint | Phase | Action |
|-------|--------|-------|--------|
| U-085 | 025 | Plan gates, two failed | The gates are repeated against the changed requirement |

---

## Plan

- **Execution Window:** Part 1 inline, after approval, before U-085's start commit; Part 2 after its end commit
- **Assigned To:** Orchestrator
- **Sprint:** 025

### Fix Checklist

1. [x] Independent review, first pass (FAIL, one Blocker); reworked. [x] Second pass (PASS); its seven points taken. [ ] Approval of this record
2. [ ] Records 92 and 93 are committed, and **rulings 200 to 202 are recorded** (Record 94), with Part 1: R-3, R-4, R-9 and R-10 cite rulings 200 and 202, the close-out ruling 201
3. [ ] The requirement and the design have no uncommitted change
4. [ ] Script, mode `check`: `bad 0`
5. [ ] Before the commit: the story's file also holds the orchestrator's and the hooks' uncommitted changes. S-1 to S-9 leave them alone, and the commit carries them too. Script, mode `apply`: `written: 2 documents`, `bad 0`; mode `applied`: `bad 0`
6. [ ] `git hash-object` of the requirement gives the "End, LF" blob; the front matter of both files loads as YAML; "Code not yet there" stands in the requirement once
7. [ ] "Execution" filled in; this record set to implemented; commit
8. [x] **Done on 2026-12-25 (as thirteen edits, Z-1 to Z-10 and D-1 to D-3; see the addition of 2026-12-25 and "Close-out" under Execution). Was: stays open: Z-1 to Z-8 and D-1 to D-3,** by the orchestrator, when U-085 closes. After `close`, `git hash-object` of the two documents gives the "After close-out" blobs, or the difference is the one `git log` explains. At the same time the bug record with the limits of rulings 200 and 201 is written

If a text is changed in the review, the end blobs change too: `check` then reports `BAD` and prints the new ones.

---

## Scope Concerns

The first draft raised four, the rework a fifth. All are answered. **None is open.**

| # | Question | Answer | Place |
|---|----------|--------|-------|
| SC-1 | A recorded SMS can be left out for good when a first upload stops halfway; the review showed that a stop at the limit is enough | **PO-AB: cured in U-085.** The plan's Amendment A1 finds the cure sound. The one case it leaves (a restore writes the first watermark) is a stated limit: ruling 200 | R-3 to R-5; close-out condition of Z-1 |
| SC-2 | AC-23 did not hold by its letter before the first upload | A clause, with the reviewer's wording and the plan's fact 13 | R-11 |
| SC-3 | Z-2, Z-6 and Z-7 could be applied in Part 1 | They stay at the close; the note then changes once | Close-out |
| SC-4 | U-085's front matter names neither the requirement nor the design | Filled, as CR-021 did for BUG-051 | S-4 |

**SC-5: a restore overtakes a first backup that has not uploaded yet. Accepted with the same advice: ruling 201** (Z-2, Z-4, and the bug record of ruling 200). The first backup has asked for its SMS; the restore then raises the watermark to X; only then does the backup store its first upload. That write leaves no marker (`Prefs:209-211` after; the same at `bbe5f6be`). SMS dated at or below X that this run leaves waiting, at its limit or because the upload stops, are not taken by the next backup: it seeds, and counts those of the six hours below X as backed up. Ruling 162 names a waiting SMS that a raise puts **six hours or more** below the watermark; here less is enough. It is older than U-085 and unchanged by it. Read in the code, not run.

---

## Not verified

- **Nothing of the app was built or run:** no Gradle, test, device or network. The behaviour is read from the code at `bbe5f6be` and from the plan's edits in a scratch clone. U-085's tests prove it. That the cure is sound was followed in the code for both sequences; the planner's model of it was not repeated.
- **The plan may change** when its gates are repeated. The close-out conditions name lines of the plan with Amendment A1.
- **Rulings 200 to 202** are taken from the assignment; they were not in the decision appendix when this was written. Record 93 was there, uncommitted.
- **How a message store that dies behaves,** and that an answer of one page arrives whole: from the plan and the depth check, which read the SDK 36 sources; not read again, not observed.
- **That Android stops a long automatic backup** in the case of limit (3): the depth check gives it as general knowledge.
- **The older line references into code** inside the requirement (for example `BackupWorker.kt:257-261`) were left as they are.
- **Whether a framework hook** changes `updated_at` when the files are written.

---

## Artifacts Consulted

| Artifact | Read |
|----------|------|
| REQ-MODERNIZATION-020; story U-085; its three gate reports | Full |
| Plan of U-085 | Iteration 1: sections 1, 2, 3 (production edits), 5 to 14, the first-run tests, the tool (part). With Amendment A1: the amendment, 2.8, 2.9, the changed edits, `SmsFirstRunTest.kt`, the test table, sections 10 and 11 |
| DES-MODERNIZATION-014 | Front matter, notes at the head, D14 (part); search hits |
| CR-021 | Full |
| CR-019, CR-020 | Edits and form (CR-019); structure, close-out edits, cascade, scope concerns (CR-020) |
| Decision appendix | Records 90 to 93; rulings 175 and 176; search hits for ruling 149 |
| U-073, U-088, U-089, U-082, U-084, BUG-021, BUG-031, BUG-047, BUG-049, BUG-051; the other requirements, designs and contracts | Search hits |
| Code | `BackupItemsFetcher.java`, `SmsBackupWindow.java`, `BulkFetcher.java` (full); `DataTypePreferences.java`, `BackupQueryBuilder.java`, `LateVisibleSmsCursor.java`, `BackupWorker.kt`, `RestoreWorker.kt`, `MessageGenerator.java`, `Preferences.java` (the places named) |

---

## Review (2026-12-24)

**Verdict: FAIL.** One Blocker, six Shoulds, eight Coulds, three Observations. The Blocker needs a ruling first and then a few sentences in R-4 and R-5. Everything else in Part 1, the close-out edits and the script hold up.

"At" = line of this record. `Fetcher` "after" = the file with the plan applied in a scratch clone. "Rejected" and "the record" are used as R-4 uses them; this document is called "CR-022" here.

### SC-1, judged

**The gap is real, wider than SC-1 says, and U-085 makes it worse in one case. Option (b) remains the best of the three options, but the reason ruling 197 gives, "Nothing is lost by it", is wrong.**

**No failed upload is needed.** The first run stops at its limit. Rejected SMS dated after that place are in the record and above the new watermark, so every later run passes over them (`Fetcher:280` after). Example with a limit of 1 and a contact group. The group's query returns every *sent* SMS, and received ones only from the group (`BackupQueryBuilder.java:164-168`). On the phone, by date: S1 (sent, outside the group), R1 and R2 (received, outside), S2 (sent, outside).

| Run | Code at `bbe5f6be` | With U-085 |
|-----|--------------------|------------|
| 1, group set | S1 rejected, recorded | the same |
| 2, group set | S1 again; S2 is never reached | S1 again; S2 rejected, recorded |
| 3, group now "everybody" | uploads S1 | uploads S1 and R1, stops at R2 |
| later | uploads R1, R2, S2 | uploads R2. **S2 is passed over for good; only a Reset takes it** |

With a limit of 2 the code at `bbe5f6be` loses S2 as well. The gap is therefore older than U-085, but there at most about one limit's worth of SMS can be recorded and lost. U-085 lifts that bound.

| Question | Answer |
|----------|--------|
| The author's sequence (the upload stops after the first SMS) | Real, by reading. It also exists today without a limit |
| No address | No loss: such an SMS can never be converted |
| Restored SMS | No loss: it is on the server |
| Outside the contact group | **A loss the owner would not expect.** Nothing has been backed up yet, the group is widened, and the note says such SMS are "tried again". Adding a contact to the group, or a contacts lookup that failed for a moment (BUG-031, I-4), has the same effect |
| Is it the app's rule elsewhere? | Yes, since story U-070: once a watermark exists, a rejected SMS is recorded and not tried again. New is only that the first run promises the opposite and keeps it in part |
| Against the requirement | The failed upload breaks AC-9 ("the next backup appends the batch. No message is lost") and AC-11 by its evidence. The case without a failure breaks the Description ("every SMS message that is visible … exactly once") |
| The cure SC-1 names (take an SMS out of the record when it is tried again) | **Not enough:** S2 is not tried in run 3 |
| Is option (b) wrong? | No. (a) would lose all these SMS every time, (c) keeps the standstill. But the story gave (a) to the owner because it "can leave an SMS out", and (b) can too |

**A small cure, by reading only, not tried:** in `setMaxSyncedDateAfterAppend`, when the stored watermark was not above 0, drop the entries dated above the new watermark. SMS still rejected are recorded again when they are examined. The price is at most the one restored SMS that rulings 89 and 176 already accept, because a restore raises the watermark after each insert. It cures both sequences.

### Blocker

| # | Edit, at | Finding | Required |
|---|----------|---------|----------|
| B-1 | R-4 `:225-228`; R-5 `:261-268`; impact `:71`; SC-1 `:844` | **Part 1 would put a rule into the approved requirement whose consequence is a lost SMS, and not say so.** The note says a recorded SMS "is tried again" and "No SMS is dropped because the record holds it"; "later runs pass over an SMS the record holds, as before" does not tell the reader that this includes SMS never uploaded. Which text is right depends on a ruling that has not been made, and ruling 197 rests on a wrong fact | **The orchestrator rules first** (see "To be ruled"). **If the loss is accepted,** R-4, "What stays", ends: "As soon as one SMS has been uploaded there is a watermark, and later runs pass over every SMS the record holds. So an SMS that was rejected before, and no longer is because the contact group was changed, is uploaded only if the run that makes the first upload reaches it. If it is dated after the SMS at which that run stops, or the upload ends before it, no later backup takes it; only a Reset does. To that extent the Description, AC-9 and AC-11 do not hold (ruling n; bug record n)." R-5 gets a short pointer to it. **If it is cured in U-085,** the note says that instead, and the plan gets the edit and a test for each sequence. In both cases `:71` ("Not affected: … every run once a watermark exists") and SC-1 are corrected |

### Shoulds

| # | Edit, at | Finding | Proposed |
|---|----------|---------|----------|
| 1 | R-5 `:267-268` (c) | **Untrue as a general sentence:** "an SMS rejected because of the contact group is uploaded by the next backup after the group is set to everybody" fails for S2 above. The test `firstRun_rejectedRowIsTriedAgain` has one SMS on the phone | "(c) on a phone whose only SMS was rejected because of the contact group, the next backup after the group is set to everybody uploads it" |
| 2 | R-7 `:299-300` | **"The one exception" is untrue.** Above a watermark the app has differed from the code before the fix since stories U-070 and U-084: a rejected SMS is recorded, is not tried again after the group is widened, and takes no place of the limit. The old code tried it in every run and could stand still on it | "An exception is a first run …", and one sentence: "Another, since stories U-070 and U-084: an SMS above the watermark that was examined and rejected is not tried again and takes no place of the limit" |
| 3 | R-7 `:302-303`; impact `:123`, `:125` | **(c) is no evidence for the exception.** It passes on the code at `bbe5f6be` (the plan calls it a guard; injection M-H10 shows that it detects something). Only (a) and (b) fail there | R-7: "the unit tests (a) and (b) of AC-17". In `:123` mark `firstRun_rejectedRowIsTriedAgain` as a guard |
| 4 | SC-2 `:845`; a new edit on AC-23 | **Agreed that a clause is needed, but "once there is a watermark" is not enough.** AC-23: "Its size is bounded by the number of SMS dated within W below the watermark". Rejected SMS dated *above* the watermark stay in the record too (`recordExaminedSms` removes only what is W or more below), today as well. "The first upload prunes the record" holds only for entries W or more below that upload's date. The growth before a first upload is old without a limit; with one, U-085 lifts the bound | "Once there is an SMS watermark, its size is bounded by the number of SMS dated less than W below the watermark or above it. While there is none, nothing is removed, and it is bounded by the number of SMS that were rejected or that a restore has recorded." The rest of AC-23 stays |
| 5 | Close-out `:377` | **The check for Z-2 passes without the ruling.** `git grep -n "Ruling 199" <end>` searches the whole tree and finds this change record (`:78`, `:855`) | Search only the decision appendix: `… <end> -- sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md` |
| 6 | Z-4 `:452-454` | "An SMS that was not read … waits for the next backup" is untrue for an SMS the record holds in a first run: the next backup has a watermark and passes over it (B-1) | Add "(in a first run not an SMS the record holds: see the note on a first run with a per-run limit)", unless the cure is built |

### Coulds

| # | Edit, at | Finding | Proposed |
|---|----------|---------|----------|
| 7 | R-3 `:195` | "drops no SMS because the record holds it" can be read the wrong way round. The same words stand in R-4 `:226` | "a first backup does not leave out an SMS that the record holds" |
| 8 | R-4 `:215-216` | "Outside the chosen contact group" is nearly always a *sent* SMS; the query already leaves out received ones | "… or outside the chosen contact group, which concerns sent SMS above all: the query leaves received ones out" |
| 9 | R-6; Verification Method (`:445` of the requirement) | AC-21 now rests in part on reading the loop; the method still lists it as unit level only | One clause there, or accept |
| 10 | D-2 `:536` | "the three log lines are the same": their beginnings are; the end can now read "(ended early)" | "the beginnings of the three log lines" |
| 11 | Z-4 `:449` | One line is three times as long as the others | Break it |
| 12 | Fix Checklist, 8 | No step confirms the result of `close`; the script compares no blob after writing | "`git hash-object` gives the 'After close-out' blobs, or the difference is the one `git log` explains" |
| 13 | S-1 to S-3; checklist, 7 | Safe beside the orchestrator's uncommitted notes, but the commit then carries those notes too. The story's `:238` still says "the notes on REQ-MODERNIZATION-020 after the commit" | Say the first in the checklist; the second as one more edit, or leave it |
| 14 | Close-out `:385` | "None is applied" also holds back Z-2, Z-6 and Z-7, which do not depend on the build | "Z-2, Z-6 and Z-7 then go into the new change record" |

### Observations

- **For U-085's plan.** The comment of E-17, "one that was outside the chosen contact group is uploaded once the group is widened", has the fault of Should 1. The owner's text in the plan's section 11 ("tried again only until the first SMS has been backed up") already states the rule; it should add that some can then be left out.
- **An SMS whose date is not a number** never enters the record, so "from the next run on it is in the record" (R-4) does not hold for it. Such rows sort last; no change needed.
- **The script** does not refuse a path with `..` in the file table. The three paths are plain.

### The other scope concerns

- **SC-2:** option (b), with the wording of Should 4.
- **SC-3:** option (a) is right. The three texts wait only for the close, and the note then changes once. See Could 14.
- **SC-4:** the orchestrator's. Filling both fields is better: this record changes the requirement for this story, and CR-021 did the same for BUG-051.

### Read and found right

| Text | Against |
|------|---------|
| The six sentences of the finding | The requirement at `bbe5f6be`, word for word |
| R-4: when it applies, what the run does, limits (1) to (3) | `Fetcher:59-69`, `:82-96` after; `BulkFetcher.java:25-33`; `RestoreWorker.kt:460-467`; `SmsBackupWindow.java:174-180` |
| R-4, the note of open code | `Fetcher:59-67` at `bbe5f6be`: the `LIMIT` is sent, the record is not read |
| R-5 (a), (b) | `firstRun_limitOne_rejectedRowFirst_…`, `firstRun_limitOne_twoRejectedRows_…`, `firstRun_limitTwo_…`: by reading, all three fail on the code at `bbe5f6be` |
| R-2 and R-8 | They name the same three exceptions. R-6 is exact, and honest about what no test shows |
| Z-2, Z-6, Z-7 | PO-Z and PO-AA in Record 90. Nothing of ruling 199 is given to the owner |
| Z-4: an early end gives a run without SMS that ends without an error; a read error fails it | `Fetcher:191-197` after; ruling 197, SC-2; U-085's AC-3. The author's correction of the assignment is right |
| Z-5; D-3 | The plan's E-20 and E-21; the warnings of `Fetcher:143`, `:211` after and the text of D14. "For the first two lines" and "in the seeding" are exact |
| Close-out searches | One, five, one and two lines in the clone, none at `bbe5f6be`. A changed comment does not disturb them, and "the criteria decide" covers another form |
| Rulings 197, 198; PO-Z, PO-AA | Quoted rightly. Only the wrong reason of ruling 197 needs a correction where it stands |
| Cascade | Own search over requirements, designs and the sprint's stories: no further sentence on the first run or the limit that the build contradicts, apart from B-1 and Shoulds 2 and 4 |

### Script

Taken out of this record and run in a new folder outside the repository, by a helper agent on the reviewer's instruction, because the reviewer had no shell. The reviewer read the script and the results. In the repository only `check` was run; the documents were unchanged afterwards.

| Run | Result |
|-----|--------|
| `check`, on the repository and on copies | `mode check texts 12 close-out 11 bad 0`, exit 0; the output is the record's, line for line |
| `closeout` and `close` before `apply` | `bad 7`, exit 1; nothing written |
| On copies: `apply`, `applied`, `closeout`, `close`; the same on CRLF copies | Each `bad 0`, exit 0; CRLF copies stay CRLF |
| `check` after `apply`; a second `apply` | `bad 32`, exit 1; nothing written |
| A second `close` | `bad 24`, exit 1; nothing written |
| One line more in the requirement: `apply`; `close`; `close` with its blob given | `bad 6`; `bad 1`; `bad 0`, and the extra line is kept |
| An old text of Z-1, then of Z-5, removed and the blob given | `bad 2` each; nothing written |

All blobs of the table and the story's two are the same as computed with `git hash-object`. The front matters load as YAML. The script writes only the two named files of each mode, and only at `bad 0`. Found once by hand: the old texts of R-2, R-6 and R-8. The plan's tool gave all nine blobs of its section 3 in the clone.

### To be ruled by the orchestrator

1. **The loss of B-1: accept and state it, with a bug record; or cure it in U-085,** whose plan is being amended anyway. The reviewer recommends the cure if the small one above holds in the plan; otherwise a statement and a bug record that names **both** sequences.
2. **Whether the owner is asked,** if it is accepted: the story reserved an option that "can leave an SMS out" for the owner. The owner's own setting has no limit.
3. **Ruling 197's "Nothing is lost by it"** is corrected in either case.
4. Ruling 199 is recorded, and SC-4 is decided.

### Not verified in the review

Nothing of the app was built or run. Both sequences of SC-1, the small cure and all statements on test results are by reading. How contacts and the `person` column behave on a real phone was not checked. The platform facts behind Z-4 are the depth check's. If texts change, the end blobs change, and `check` has to be run again.

### Second pass

**Verdict: PASS.** No Blocker, two Shoulds, five Coulds. **The Blocker and all fourteen numbered findings are closed,** by the changed texts and not by the summary. Part 1 can be approved and applied once Should 1 is taken or declined and rulings 200 and 201 are recorded. Should 2 concerns the close-out only. If the words below are taken as they stand and `check` ends in `bad 0` with new blobs, no third pass is needed.

"At" = line of this record after the rework (blob `723c8e50…`). "After" = the code with the plan's Amendment A1 applied in a new scratch clone.

| # | Grade | Edit, at | Finding | Proposed |
|---|-------|----------|---------|----------|
| 1 | Should | R-4 `:245-247`; R-5 `:300-301` | **"Widened before that upload" promises a little too much.** A backup reads the contact group once, when it begins. If the group is widened while that backup runs and before its first upload, the backup still rejects by the old group, records those SMS again, and later runs pass over them. Limit (4) of the same note says so ("or by the run that makes the first upload"), so the two sentences contradict each other | In both places: "because the contact group was widened before the backup that makes it began" |
| 2 | Should | Z-2 `:533`; Z-7 `:618`; Z-4 `:575`; condition `:492` | Ruling 201 is not in the close-out texts yet. The sentence is below. "Two outcomes" is then wrong | Z-2: "Three outcomes", and the sentence below at its end. Z-7: "176, 199 and 201". Z-4, at its end: "(ruling 201)". Condition: also search for "Ruling 201"; it prints three lines then |
| 3 | Could | R-11 `:404-405` | "the entries dated at or above it … go" leaves out the one that stays | "… at or above it, except that of the uploaded SMS, …" |
| 4 | Could | R-4 `:242`; R-5 `:298` | "The first SMS watermark" can be read as the sentinel -1, which the requirement also calls a watermark value | "the first SMS watermark above 0" |
| 5 | Could | R-4 `:255-256` | A rejected SMS with the *same date* as the first uploaded one also loses its entry and is looked at once more, wherever the run stopped | "… and lies behind the place where the run of the first upload ended, or has the date of that upload, is looked at once more …" |
| 6 | Could | `:500` | If the gates reject the cure, more than Part 1 is wrong: Z-1 quotes the note of open code, and the conditions name the cure | "… Part 1 **and the close-out edits** are corrected by a change record before the build" |
| 7 | Could | `:176` | The heading says "edits R-1 to R-9"; there are twelve | "R-1 to R-12" |

**The sentence for Z-2 (ruling 201), at the end of its new text:**

> "The raise can also come after that query and before the first upload is stored. SMS dated at or below the raised date that this first backup then leaves waiting, at its limit or because its upload stops, are not taken by later backups, also when they are less than six hours below that date: the next backup counts those as backed up (accepted with the same advice: ruling 201)."

### Second pass: the cure against the code

| Sentence of the note | Result |
|----------------------|--------|
| Who writes entries before the first upload; at most one inserted SMS for each such restore | True: `BW:408-412`; `RW:460-467`. The insert and the raise follow each other directly |
| When the limit works differently; what that run does | True: `Fetcher:67-70`, `:83-97` after |
| **The first upload makes the record forget every entry dated at or above it, except its own** | **True, with a limit and without:** `Prefs:196-204` after. The removal stands before the own entry is added, and runs only if the stored value is not above 0 and the new one is. "Except its own" holds because one upload call carries one SMS |
| Entries dated before it stay, because the run has just looked at those SMS | True: the run goes from the oldest and leaves none out |
| What follows: uploaded once, no Reset | True for a group widened before the backup began (point 1). A restore beside it is limit (5) and the note on overlapping operations |
| What stays; the price; the five limits | True; point 5 for the price. (5): `raiseSmsWatermark` forgets nothing |

**"At or above" is right, and the reviewer's "above" was not.** An SMS with the date of the first upload can stand behind it in the same run.

**My example, traced again (limit 1; S1, R1, R2, S2).** Runs 1 and 2 record S1 and S2. Run 3, group "everybody": S1 is uploaded and S2's entry goes; R1 is uploaded; the run stops at R2. Run 4 uploads R2, run 5 uploads S2. **Each once.** The failed upload: S1 is uploaded and S2's entry goes; the upload of S2 fails; the next backup finds S2 above the watermark and not in the record, and uploads it. So the Description's "exactly once", AC-9 and AC-11 hold for both sequences. They do not hold by their letter for limits (4) and (5), which the note states.

**The criteria**

| Criterion | Test in the plan | On the code at `bbe5f6be` |
|-----------|------------------|---------------------------|
| AC-17 (a) | `firstRun_limitOne_rejectedRowFirst_laterSmsUploaded`, `firstRun_limitOne_twoRejectedRows_laterSmsUploaded` | fail |
| AC-17 (b) | `firstRun_limitTwo_recordedRowsDoNotCount_theOthersDo` | fails |
| AC-17 (c) | `groupWidened_recordedSmsBehindTheStop_uploaded` | **fails:** the second sent SMS keeps its entry and is never uploaded |
| AC-17 (d) | `groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded` | **fails:** both others keep their entries |
| AC-17, guard | `firstRun_rejectedRowIsTriedAgain` | passes, as the text says |

The texts of (c) and (d) describe these tests exactly. AC-16's clause and AC-23 are true (point 3). AC-24 has the right two exceptions, and the cure adds none: the code before the fix also tried rejected SMS again. R-2 and R-8 are therefore right to name only the run with a limit.

### Second pass: the questions put to the reviewer

- **The bound on restored SMS** holds: one SMS for each restore that was cut off, or is at work, between an insert and its raise. The cut-off restore is ruling 89 by its words. For the restore at work, ruling 176 speaks of a backup that "chooses its SMS"; "or stored its first upload" goes a step further, in the same sense and at the same price. By the standard that led to ruling 199, **the orchestrator should say in the next Record that ruling 176 covers it.** No text here changes.
- **Without a limit (the owner's case)** an ordinary first backup uploads the same SMS in the same order. Worse than at `bbe5f6be` is one thing only: a first backup that stops early, or runs beside a restore, can now upload that one restored SMS again, where the kept entry prevented it. No SMS is lost by the cure.
- **The correction of fact 9 is right,** and so is Z-4. If the raise comes before the first upload is stored, that write finds a watermark above 0 and no marker, and writes none (`Prefs:209` after). The next backup seeds.
- **SC-5 is described rightly.** The bug record for rulings 200 and 201 should hold: both orders of events, step by step; that neither was run; that both are older than U-085; that "back up before you restore" does not help in the case of ruling 200, because that backup uploaded nothing; that a Reset while no backup runs, then a backup, sends everything once more; and the reason why `raiseSmsWatermark` was not changed (the plan's SC-P6).
- **Order: apply and commit Part 1 first, then run the gates, then build.** The gates failed because the approved text said otherwise, so they need the changed text, and the plan's start reads it. The note of open code keeps the requirement honest meanwhile. The fallback is acceptable with point 6.
- **For the orchestrator:** the story has no criterion for the cure (`:936`). It should get one before the gates, because QA judges against the story's criteria.

### Second pass: script and conditions

Run by a helper agent in a new folder outside the repository, as in the first pass. In the repository only `check` was run; its documents were unchanged afterwards.

| Run | Result |
|-----|--------|
| `check`, on the repository and on copies | `mode check texts 17 close-out 11 bad 0`, exit 0; the output is the record's, line for line |
| Started from inside a repository | Stops at once, exit 1 |
| `closeout` and `close` before `apply` | `bad 7`, exit 1; nothing written |
| `apply`, `applied`, `closeout`, `close`, on LF and on CRLF copies | Each `bad 0`, exit 0 |
| `check` after `apply`; a second `apply` | `bad 42`, exit 1; nothing written |
| A second `close` | `bad 24`, exit 1; nothing written |
| `close` on a requirement with one line more | `bad 1`, exit 1; nothing written |

Every blob of the table and the story's two match. The front matters load as YAML. In the script only the number of edits has changed. The plan's tool gave all nine blobs of its section 3.

**The close-out conditions** give the stated counts in the clone (one, one, five, one and two lines) and nothing at `bbe5f6be`. With `>` instead of `>=` the search for the cure prints nothing, as the record says. "Ruling 199" stands so far only in the uncommitted decision appendix; Fix Checklist, 2, covers that.

**Not verified:** nothing of the app was built or run; the test results are by reading. The planner's model of 30,000 histories was not repeated. Rulings 200 and 201 were read only as they were given to the reviewer.

---

## Execution

Part 1 was applied by the orchestrator on 2026-12-24, after both review passes (FAIL on one Blocker, then PASS), the product owner's decision PO-AB on that Blocker, the plan's amendment that builds the cure, the reviewer's points taken, and the record's approval (draft, in-review, approved through the Artifact Librarian). Applied before story U-085's plan gates are run again and before its start commit, as the two failed gates require.

### Changes Made

| File | Change | Layer |
|------|--------|-------|
| `sdlc/artifacts/requirements/modernization/REQ-MODERNIZATION-020-backup-completeness-for-late-visible-messages.md` | Edits R-1 to R-12: the Description's and the Constraints' exceptions; the note on overlapping operations ("or stored its first upload"); a new note on a first run with a per-run limit and on what the first upload does, with its price and accepted limits; the note of open code; AC-16, AC-17, AC-21, AC-23, AC-24; the Verification Method; the amendment paragraph | Requirement |
| `sdlc/artifacts/build/sprints/sprint-025/U-085-late-visible-sms-look-back-robustness-part-3.md` | Edits S-1 to S-9: `change_records`, `requirements`, `design_docs`; three sentences corrected; the new criterion AC-14 for the cure (PO-AB) and the places that list the criteria | Story text (not built) |

No code and no test is changed by this record; the code follows in story U-085. The design DES-MODERNIZATION-014 is changed only by the close-out edits.

### Verification Evidence

The script of the section "Applier's check", taken out of this record after its approval and run from a folder outside the repository:

- `check` before applying: `mode check texts 21 close-out 11 bad 0`, exit code 0. The requirement had no uncommitted change; the story's file had the orchestrator's notes and the hooks' changes (it is checked by text).
- `apply`: `written: 2 documents`, `mode apply texts 21 close-out 11 bad 0`.
- `applied`: `mode applied texts 21 close-out 11 bad 0`.
- A further `check`: `bad 50`, exit code 1, as intended.
- `closeout` (the close-out edits simulated on the applied state): `bad 0`.
- `git hash-object` of the requirement gives `9ce4c75c49ff1dde586e74cb7a6b5399ba57b5bd`, the table's value after `apply` (the same with `--no-filters`); it is still `approved`; "Code not yet there, until story U-085" is in it once.
- The story's front matter lists REQ-MODERNIZATION-020, DES-MODERNIZATION-014 and CR-022; its criterion AC-14 is in place.
- Rulings 200, 201 and 202 are in the decision appendix, Record 94 (the close-out condition for Z-2 searches there for "PO-Z", "Ruling 199" and "Ruling 201").

### Commit Traceability

| Commit | Date | Branch | Scope | Author |
|--------|------|--------|-------|--------|
| the commit that adds this record (its message names CR-022) | 2026-12-24 | `sdlc/modernization-plan` | this record, the requirement, story U-085's text, the decision appendix (Records 92 to 94) | Orchestrator |

### Close-out (2026-12-25, at the close of story U-085)

Story U-085 was built as R-4 and Z-4 say (end commit `8e441332`; code review, security review and QA: PASS). The orchestrator then:

1. Checked the conditions of the close-out on `8e441332` (the addition of 2026-12-25 lists the results).
2. Wrote the addition of 2026-12-25 (ruling 203): Z-4's sentence, the new edits Z-9 and Z-10, the script's count, the requirement's blob after the close-out; committed it (`706b0228`).
3. Took the script out of this record again and ran it from a folder outside the repository: `closeout`: `mode closeout texts 21 close-out 13 bad 0`; `close`: `written: 2 documents`, `mode close texts 21 close-out 13 bad 0`.
4. Compared: `git hash-object` of the requirement gives `88dec72ce6f95264d08c3f07d49c12e98b8e3f21` and of the design `8c8e91645854ff1e697f4357319972602b91689f`, the table's "After close-out" values. Both documents are still `approved`. "Code not yet there" is no longer in the requirement.

| File | Change | Layer |
|------|--------|-------|
| `sdlc/artifacts/requirements/modernization/REQ-MODERNIZATION-020-backup-completeness-for-late-visible-messages.md` | Z-1 to Z-10: the note of open code is gone; the two concerns that were open, the Reset and the rulings in the note on overlapping operations; a read that ends early (two notes); the marker -1 beside a restore; entries six hours or more below the first upload; AC-24's evidence; the amendment line | Requirement |
| `sdlc/artifacts/design/modernization/DES-MODERNIZATION-014-toolchain-runtime-libraries-platform-level-design.md` | D-1 to D-3: `change_records`, a note after the CR-020 note, condition (iv) of D14's stop rule | Design |

**What stays outside this record:** the cases a restore beside or just before a first backup leaves (rulings 199 to 203) are stated in the requirement by Z-2 and Z-4 and gathered in BUG-054; the leftovers of the reads in BUG-055.

**Was open after the commit of Part 1, and is done by the close-out above:** the close-out edits Z-1 to Z-8 and D-1 to D-3, applied by the orchestrator after story U-085's end commit under their conditions. **If the plan gates reject the cure**, a change record corrects Part 1 and the close-out edits before the build (the record's fallback).

---

## Closure

- **Root Cause Category:** A ruling on a story's scope that changed approved behaviour of the requirement without the requirement being changed first; and a reason given for that ruling ("nothing is lost by it") that the code did not bear out
- **Prevention Recommendation:** Before a ruling lets a story change behaviour, the requirement's sentences on that behaviour are searched and listed; and where a ruling's reason is a claim about what the code does, the claim is checked by a trace or a model before it is relied on.
- **Closed By:** Orchestrator (Part 1 implemented on 2026-12-24; the thirteen close-out edits applied on 2026-12-25 when story U-085 closed)
- **Date Closed:** 2026-12-25
