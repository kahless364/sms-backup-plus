---
status: implemented
severity: medium
artifact_type: change-request
requirements:
  - REQ-MODERNIZATION-020
design_docs:
  - DES-MODERNIZATION-014
related_stories:
  - U-082
  - U-084
  - U-070
  - BUG-031
tags:
  - change-record
  - modernization
  - des-014
  - req-020
  - sms-watermark
  - look-back
  - measurement-stop-rule
id: CR-019
title: 'DES-MODERNIZATION-014 (D14) and REQ-MODERNIZATION-020 follow the code after stories U-082 and U-084: the log lines and the stop rule of the late-SMS measurement, the order of upload beside a raised watermark, and what can still be missed'
type: DCR
domain: change-records
summary: 'Design DES-MODERNIZATION-014 (decision D14, the measurement of the late-SMS gap) and requirement REQ-MODERNIZATION-020 (completeness of the SMS backup) are brought in line with the code after stories U-082 (closed 2026-12-24, commit b73d503d) and U-084 (closed 2026-12-24, commit 9b7618d4): nineteen edits. Twelve text corrections, ten in the design and two dated notes in the requirement, were prepared in the plan of U-084 (sections 10.1 to 10.3; they include the two corrections H-1 and H-2 that U-082 handed over); five of them are reworded after the code review of U-084 (W-1), ruling 175 and the review of this record; three edits are bookkeeping and four were added by the review. No behaviour changes; the code is the reference.'
updated_at: '2026-12-24T04:46:12.913Z'
---

# CR-019: Design D14 and REQ-MODERNIZATION-020 after stories U-082 and U-084

## Metadata

| Field | Value |
|-------|-------|
| **CR Number** | CR-019 |
| **Type** | DCR (Design Correction), with two dated notes on one approved requirement that change no criterion's text |
| **Severity** | Medium |
| **Status** | Draft, amended after its review of 2026-12-24 after the orchestrator's decisions on it, and after the second pass; frontmatter `status` is the record of state |
| **Reported By** | Requirements Analyst, on the orchestrator's instruction (decision appendix, Records 69 to 71) |
| **Date Reported** | 2026-12-24 |
| **Source** | Sprint work: the plan of story U-084, sections 10.1 to 10.3 (rulings 139 and 174); its code review, finding W-1; ruling 175; the reviews of story U-082 |

This record brings two approved documents in line with the code. **The code is the reference and no behaviour changes.** It edits no
code, test, contract or story. It holds 19 edits: the plan's twelve (C-1 to C-12), three of bookkeeping (C-13 to C-15) and four that its review added (C-16 to C-19).

Line numbers of the two documents and of the code are at `82f7e714` (`HEAD` when this was written); under `app/` nothing differs from
`9b7618d4`. Rulings and Records are those of the decision appendix,
`sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md`.

---

## Finding

### Description

Story U-082 (commit `b73d503d`) and story U-084 (commit `9b7618d4`) closed on 2026-12-24. Their corrections of the documents had to
wait for U-084's commit. Some sentences of D14 have been untrue since story U-070 (`20035bfb`).

| Edit | What the document says today | What the code does |
|------|-----------------------------|--------------------|
| C-1, C-2, C-3, C-16 | A late SMS is "skipped for ever", "never selected again"; "There is no look-back window and no record"; "Yes, on the code: … is never backed up" | Since U-070 an SMS less than six hours below the watermark is selected if the record does not hold it |
| C-4 | The SMS query takes the stored watermark and an optional `LIMIT` | Since U-084 a run works from the watermark of its start; the `LIMIT` is left out in one state; a raise that comes meanwhile changes the order of upload |
| C-5 | A restore raises the watermark "when that is higher" | Since U-084 comparison and write are one step; before, a restore beside a backup could lower it |
| C-6 | A run counts if (i) to (iii) hold | A run whose query failed can also end in `nothing to backup`. Since U-082 most such failures leave a line, so the stop rule can exclude the run |
| C-7 | "Watermark advanced" at M5 shows that the gap does not exist | Since U-084 there are two lines, and the second shows the gap, closed by the look-back |
| C-8, C-9 | `nothing to backup` at M5 stands for a skip or a longer delay | On a build with U-070 it means that the app did not see the message yet |
| C-10 | The check of the fixed build names no line that shows the look-back at work | There are two: the look-back's own since U-070, and the upload's since U-084 |
| C-17, C-18 | To the owner: such messages may be missing "today, whatever this work does" | Untrue for a build with U-070 |
| C-11 | Two duplicates are accepted; nothing is said about operations that overlap | More outcomes are possible and accepted, the order of upload beside a raise is not simply by date, and some SMS can still be missed |
| C-12 | "The first backup" after a message became visible, or after the upgrade | Since U-082 it is the first one whose queries were answered |

### Source of Truth

1. The code at `9b7618d4`.
2. Stories U-082 and U-084, their Implementation Notes, and rulings 92, 132, 139, 162, 174 and 175.
3. The plan of story U-084, sections 10.1 to 10.3: the texts this record starts from.

### Evidence

| Fact | Place |
|------|-------|
| Watermark, marker and record are read in one hold of the record's lock | `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java:140-147`; the call: `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java:54` |
| Look-back query and forward query both get that watermark | `BackupItemsFetcher.java:116`, `:143`; `app/src/main/java/com/zegoggles/smssync/service/BackupQueryBuilder.java:109-122`, `:193-203` |
| No `LIMIT` while the run knows an entry above its watermark | `BackupItemsFetcher.java:142-143` |
| The order beside a raise | `BackupItemsFetcher.java:172-185`, `:207-208` |
| The restore's raise | `app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt:464-467`; `DataTypePreferences.java:167-172` |
| The two log lines after an upload | `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt:443-448` |
| The three lines of a failed query | `BackupItemsFetcher.java:104`, `:120`, `:330` |
| A first backup does not consult the record | `BackupItemsFetcher.java:54-67`; `BackupQueryBuilder.java:67-69` |
| A restore records, inserts, then raises | `RestoreWorker.kt:460-467` |
| The look-back's own line | `BackupItemsFetcher.java:200-204` |
| How far the forward rows are read | `BackupItemsFetcher.java:177` beside a raise, `:213-217` otherwise |
| A failed look-back query: no SMS, watermark unchanged | `BackupItemsFetcher.java:117-121` |
| A failed seeding: no marker, no look-back, newer SMS still taken | `BackupItemsFetcher.java:101-106` |
| Skip writes nothing when a query fails | `BackupItemsFetcher.java:249-253` |

#### W-1 against the code

The code review of U-084 (finding W-1) says that C-4 and C-11 are wrong about the order of upload, and that C-4's "once" is wrong. Both
points are right. Checked line by line:

- **The order: the reviewer's sentence is exact.** `chooseBesideARaise` puts first at most `first` unrecorded rows among the first
  `asked` rows above the raise. `first` is the limit minus the late rows the stored record does not hold (`:151`). `asked` is `first` plus the
  stored entries above the run's watermark (`:152`), which was the `LIMIT` before U-084 (`7f1dbd1d`, same file, `remaining + countAbove(before, watermark)`).
  All other rows follow by date, whether above the raise or not. Without a limit both numbers are unbounded, so every SMS above the raise goes first.
- **The guard test shows the other order.** `raiseDuringTheSeedQuery_olderSmsIsNotPassedOver`
  (`app/src/test/java/com/zegoggles/smssync/service/SmsRecordOverlapTest.kt:294-301`): limit 1, a raise to D + 7 h, SMS at D + 2 h and D + 11 h. The SMS at D
  is not in the stored record (its entry was pruned), so `first` is 0 and D + 2 h goes before D + 11 h. `recordedRowAboveARaise_olderSmsIsNotPassedOver`
  (`:320-330`) is a second case.
- **What the reviewer's text leaves inexact: the second reading does not serve the `LIMIT`.** The finding says watermark and record are read again
  "only for the `LIMIT` and the order". The values read again are `stored` (`:110`) and `raised` (`:141`); both feed only `first`, `asked` and the raise,
  that is, the order. The `LIMIT` comes from what the run itself knows, `run.entries()` (`:112`, `:136`, `:142`). With a limit the order also decides who waits.
  C-4 says it so.
- **Two conditions added.** The order changes only if the raise came before the forward query is sent (`:141`); a later one changes nothing in this run.
  And the state without `LIMIT` depends on the entries the run knows, also pruned ones, not only on those the record holds. C-4 says both; C-11 gets the first and had
  the second already.

#### A first backup beside a first restore (finding 3 b)

It holds, by reading. Without a watermark above 0 the run leaves the look-back path (`BackupItemsFetcher.java:55`) and sends the plain query (`:67`), with the watermark read again when the query is built
(`BackupQueryBuilder.java:69`). The record is not consulted, neither for the query nor for its rows. The restore writes the entry, inserts the row and raises the watermark, in this order, for each SMS. So the query returns:

- a restored SMS that is inserted but whose raise has not been stored when the query is built; and
- a restored SMS that is inserted between the building of the query and its execution, if it is dated above the watermark the query was built with. For this one the first raise may already have happened.

Because of the second case C-11 does not say "before it raised the watermark" for the backup, as the review proposed, but "was at work while a first backup chose its SMS". Ruling 89 accepts the case of a restore that is killed;
ruling 176 (decision appendix, Record 72) accepts this one. It costs second copies in the mailbox and no message, and it is older than U-082 and U-084 and unchanged by them. Whether a restore should wait for a running
backup, or refuse to start beside one, is the owner's open question (plan of U-084, SC-14), to be decided with story U-086.

**The same overlap can pass over the phone's own SMS.** This holds too, by reading. The run first reads the watermark at `BackupItemsFetcher.java:54` and finds none. If the restore stores its raise before the query is built, `BackupQueryBuilder.java:69`
reads the raised date, and the query asks only for later ones. No later backup makes up for it: a restore writes no marker, and the upload's write adds one only if no watermark was stored or the marker is there (`DataTypePreferences.java:201-203`).
So the next backup seeds and counts the phone's SMS of the six hours below the watermark as backed up (`BackupItemsFetcher.java:90-97`); older ones are out of reach. This is row 15 of the plan of U-084, section 2.1. C-11 names it as not covered,
with story U-085, whose scope concern SC-4 is the wider case of a restore before the first backup; it is on the owner's list, and the story itself takes only a comment.

#### Where ruling 175's order is named

Of the twelve texts, only C-11 describes what can still be missed after U-084. It names the order near its end. C-12 describes another accepted loss, the one
after a failed seeding (ruling 132). C-1 to C-10 list no remaining loss, so nothing is added there.

#### The three corrections the reviews of U-082 asked for

| Asked for | In the plan's text? |
|-----------|---------------------|
| H-1 uses the longer phrase of AC-1, which ends in "uploads it" (QA; the shorter one stands twice, in AC-1 and AC-4) | Yes, C-12 |
| H-1 says that after a failed seeding an SMS dated above the old watermark can be missed (code review, O-3) | Yes, C-12: "also when its date is above the old watermark" |
| The three outcome rows read "(i) to (iv)" (QA) | Yes, C-7, C-8 and C-9 |

Nothing had to be added.

---

## Triage

### Classification

- **Type:** DCR. The design describes code that has changed. The notes on the requirement state accepted readings of its criteria; no criterion's text, number or
  priority changes.
- **Root:** Design (D14). The documents were right when they were approved; the code moved on.
- **Layers affected:** 2, design and requirement (one file each).
- **Severity justification:** Medium. Nothing in production is wrong. But a measurement read by today's D14 could record "measured not affected" from a line
  that shows the opposite, or count a run whose query had failed, and that outcome would release targetSdk 37.

---

## Impact Analysis

### Layer Impact Matrix

| # | Layer | Affected? | Files | Edits | Action |
|---|-------|-----------|-------|-------|--------|
| 1 | Ground truth: the code at `9b7618d4` | Read only | see Evidence | — | None |
| 2 | Requirements | Yes, two dated notes | REQ-MODERNIZATION-020 | 4 | C-11, C-12, C-15, C-19 |
| 3 | Designs | Yes | DES-MODERNIZATION-014 | 15 | C-1 to C-10, C-13, C-14, C-16 to C-18 |
| 4 | Contracts | No | — | — | None; no contract states the watermark, the record or the order of upload |
| 5 | Code and tests | No | — | — | None |
| 6 | Stories and plans | Not edited | U-085, U-086 | — | See below |

### Who reads D14 and the notes later

| Reader | What it relies on |
|--------|-------------------|
| The measurement run S5-I1, if it is run at all | The stop rule, C-6 to C-9. It belongs to slice S5 (targetSdk 37), which has no story yet. **It is not part of story U-073,** whose text puts it out of scope (`sdlc/artifacts/build/sprints/sprint-025/U-073-runtime-libraries-latest-stable.md:120`) |
| The device check of the fixed build (REQ-MODERNIZATION-020 AC-25, BUG-021 AC-12) | "After the fix", C-10: two lines, by build |
| Story U-073 | REQ-MODERNIZATION-020 is among its requirements; the notes change no criterion it checks |
| Story U-085 | C-11 cites two of its scope concerns: SC-4 (the phone's own SMS after a restore on a phone without a watermark; on the owner's list, the story takes only a comment) and SC-6 (a result of several pages; a bug of its own, to be raised). When one is settled, that sentence of C-11 is due for a correction. The story changes reactions to failed and short reads and says that it changes no log line's beginning (`sdlc/artifacts/stories/U-085-late-visible-sms-look-back-robustness-part-3.md:337`). C-6 relies on that. If its first-run question is answered with a change, AC-17 needs a note of its own |
| Story U-086 | Its hand-over 1 removes parts of C-11 after its commit and quotes them (`sdlc/artifacts/stories/U-086-backups-wait-for-one-another.md:302`). The three quoted passages stand unchanged in C-11. Its hand-over 2 expects no text on overlapping backups in D14; that stays so |

---

## Proposed Change

### How the edits are written

- Each edit has an id, the document, the line at `82f7e714` as a help, the old text and the new text. **Apply by the text, not by the line.** Blank lines and leading spaces inside a
  block belong to the text.
- **The last line end of each block, before the closing fence, is not part of the text.** The old texts of C-2 to C-9, C-11, C-12 and C-16 end in the middle of a line, and those of C-17 and C-18 begin in one; they are found only that way.
- Five of the plan's edits insert text and leave their anchor standing: C-3, C-4, C-5, C-11 and C-12. There the old text would still be found after the edit. Both blocks are therefore
  extended by the words that follow in the document, so that the old text spans the place of the insertion. The resulting document is the same.
- C-19 adds the last paragraph of a file. Nothing follows its anchor, so there the old text stays (see its note).
- `id`, `status` and `artifact_type` of both documents stay.

| File key | Path |
|----------|------|
| `DES-014` | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-014-toolchain-runtime-libraries-platform-level-design.md` |
| `REQ-020` | `sdlc/artifacts/requirements/modernization/REQ-MODERNIZATION-020-backup-completeness-for-late-visible-messages.md` |

### DES-MODERNIZATION-014, edits C-1 to C-10 and C-16 to C-18

**C-1. [DES-014] `:90` — Overview, headline finding 1**
Old:
~~~text
original date is therefore skipped for ever once any later message has been backed up (D14).
~~~
New:
~~~text
original date is therefore skipped for ever (before story U-070) once any later message has been backed up (D14).
~~~

Text: the plan's, word for word. "For ever" ended with story U-070.

**C-2. [DES-014] `:251` — Assumption Ledger, row A5**
Old:
~~~text
is at or below the SMS watermark is never selected again |
~~~
New:
~~~text
is at or below the SMS watermark is never selected again (before story U-070; since then it is selected if it is less than six hours below the watermark and not in the record) |
~~~

Text: the plan's, word for word. The old text ends in the middle of a line. Source: the look-back query, `BackupQueryBuilder.java:193-203`, and the filter against the record, `BackupItemsFetcher.java:193-199`.

**C-3. [DES-014] `:1318-1320` — D14, "What the code does, verified."**
Old:
~~~text
**What the code does, verified.**

- The SMS backup query is
~~~
New:
~~~text
**What the code does, verified.** This describes the code before story U-070 (commit `20035bfb`).
Since then there are a look-back of six hours and a record of the SMS already backed up; for SMS the
watermark becomes the higher of the stored date and the batch's maximum; and Skip, as before, sets its
date outright, which can be lower than the stored one (the last bullet below leaves that out).

- The SMS backup query is
~~~

Text: **changed** in its last clause (finding 5, and point 3 of the second pass: Skip always set its date outright, `BackupWorker.kt` before `20035bfb`; today `DataTypePreferences.java:256-271`). The rest is the plan's. Both blocks are extended by the blank line and the beginning of the next bullet, so that the old text spans the place of the insertion, and end in the middle of a line. The added sentences govern the bullets below, "There is no look-back window and no record" included; "Answer." has a heading of its own and gets C-16. Source for the watermark: `DataTypePreferences.java:182-205`.

**C-4. [DES-014] `:1321-1322` — D14, first bullet: the query**
Old:
~~~text
  by `date` with an optional `LIMIT` (`BackupQueryBuilder.java:60-63`, `:103-116`).
- After every confirmed IMAP append, the watermark
~~~
New:
~~~text
  by `date` with an optional `LIMIT` (`BackupQueryBuilder.java:60-63`, `:103-116`). From story U-084
  on, a run that has a watermark chooses from one reading of the watermark, the marker and the
  record, taken together under the record's lock, and from the entries written to the record while it
  chooses; its look-back query and this query both use that watermark. It reads the stored record and
  the stored watermark once more, only for the order of the rows (with a per-run limit the order also
  decides which SMS wait). While the run knows an entry above its watermark, this query has no
  `LIMIT`, and the per-run limit is applied to the rows left after filtering. If the stored watermark
  has been raised before this query is sent, the late SMS go first, then those above the raise that a
  run before story U-084 would have taken (without a per-run limit: all of them), then the others,
  oldest first.
- After every confirmed IMAP append, the watermark
~~~

Text: **changed** (finding W-1, and what its check against the code showed; see "W-1 against the code"). Both blocks are extended by the beginning of the next bullet and end in the middle of a line.

**C-5. [DES-014] `:1329-1330` — D14, "Restore."**
Old:
~~~text
    higher (`RestoreWorker.kt:463-467`).
  - **Skip.** The SKIP backup type
~~~
New:
~~~text
    higher (`RestoreWorker.kt:463-467`). From story U-084 on the comparison and the write are one step
    under the record's lock; before, a restore beside a backup could lower the watermark.
  - **Skip.** The SKIP backup type
~~~

Text: the plan's, word for word; both blocks are extended by the beginning of the next bullet and end in the middle of a line. Source: `RestoreWorker.kt:464-467`, `DataTypePreferences.java:167-172`.

**C-6. [DES-014] `:1449-1451` — D14, "Stop rule", end of condition (iii), new condition (iv)**
Old:
~~~text
  shows t = date(B), later than the code message's date at T0.

A run also needs
~~~
New:
~~~text
  shows t = date(B), later than the code message's date at T0;
- (iv) none of the backups of the run logs `SMS are left to the next backup`, `this backup does not
  look back` or `error querying DB`: such a line means that a query failed (the last one also for MMS
  or the call log), and that run can also end in `nothing to backup` (story U-082). On a build without
  U-082 only the last of the three lines exists.

A run also needs
~~~

Text: the plan's (it carries H-2), with one sentence **added** at the end (finding 9). The old text ends in the middle of a line. Source: `BackupItemsFetcher.java:120`, `:104`, `:330`; before U-082 (`b73d503d^`) the file has only `error querying DB`.

**C-7. [DES-014] `:1457` — D14, outcome "Measured not affected"**
Old:
~~~text
| **Measured not affected** | (i) to (iii) hold, and at M5 the app logs `starting backup (1 messages)` and `BackupWorker: watermark advanced for SMS to <t>` (`BackupWorker.kt:423`), with t equal to the code row's `date` as the shell lists it at M4. If the shell does not list the row, t is later than date(B), and every code message from an earlier run or case is accounted for (backed up, or recorded as not visible by T0 + 6 h). |
~~~
New:
~~~text
| **Measured not affected** | (i) to (iv) hold, and at M5 the app logs `starting backup (1 messages)` and one of two lines. `BackupWorker: watermark advanced for SMS to <t>`, with t later than date(B): the released message carries a later date, and a build without the look-back would have picked it up too: **measured not affected**. `BackupWorker: append confirmed for SMS dated <t>, watermark stays at <date(B)>`: the message kept its date and the watermark had passed it; only the look-back (U-070) picked it up. That is **gap confirmed, closed by the look-back**, not this row. The second line exists from story U-084 on. The record names the commit of the build used for Run A; on a build with U-070 but without U-084 the first line appears in both cases, and t must be compared with date(B). In both cases every code message from an earlier run or case is accounted for (backed up, or recorded as not visible by T0 + 6 h), and t is compared with the code row's `date` where the shell lists the row at M4. |
~~~

Text: the plan's, word for word, "(i) to (iv)" included. The old text is the beginning of a table row and ends in the middle of the line. Source: `BackupWorker.kt:443-448`; before U-084 one line only (`7f1dbd1d`, `BackupWorker.kt:440`).

**C-8. [DES-014] `:1458` — D14, outcome "Gap confirmed"**
Old:
~~~text
| **Gap confirmed** | (i) to (iii) hold, M5 logs `nothing to backup`, and
~~~
New:
~~~text
| **Gap confirmed** | (i) to (iv) hold, M5 logs `nothing to backup` (on a build without U-070; on a build with it, see the second line of the row above), and
~~~

Text: the plan's, word for word, "(i) to (iv)" included. The old text ends in the middle of a line.

**C-9. [DES-014] `:1459` — D14, outcome "Gap not ruled out"**
Old:
~~~text
| **Gap not ruled out** | (i) to (iii) hold, M5 logs `nothing to backup`, and Run T shows it later than M5's time, never by T0 + 6 h, or was not run |
~~~
New:
~~~text
| **Gap not ruled out** | (i) to (iv) hold, M5 logs `nothing to backup`, and Run T shows it later than M5's time, never by T0 + 6 h, or was not run. On a build with U-070, `nothing to backup` at M5 means that the app did not see the message yet; a run that logs a failed query is excluded by (iv); a forward query that returns no cursor leaves no line and looks the same as nothing found |
~~~

Text: the plan's, word for word, "(i) to (iv)" included. The old text ends in the middle of a line. Source for the last clause: `BackupItemsFetcher.java:325-333` (without an exception, `performQuery` writes no line).

**C-10. [DES-014] `:1476` — D14, "After the fix."**
Old:
~~~text
- the next two manual backups log `nothing to backup` or `backup complete, backedUp=0`.
~~~
New:
~~~text
- the next two manual backups log `nothing to backup` or `backup complete, backedUp=0`;
- two lines show that the look-back found the message: from story U-070 on
  `BackupItemsFetcher: look-back selected <n> late SMS, skipped <m> already backed up`, which also decides
  M5 of Run A on such a build, and from story U-084 on
  `BackupWorker: append confirmed for SMS dated <t>, watermark stays at <w>`.
~~~

Text: **changed** (finding 8): the look-back's own line, which exists since `20035bfb`, is named beside the plan's. Source: `BackupItemsFetcher.java:200-204` (written only if a late SMS was selected); `BackupWorker.kt:447`.

**C-16. [DES-014] `:1335` — D14, the beginning of "Answer."**
Old:
~~~text
**Answer.** Yes, on the code: a message
~~~
New:
~~~text
**Answer.** Yes, on the code before story U-070: a message
~~~

Added by the review (finding 4). Both blocks end in the middle of a line.

**C-17. [DES-014] `:1520-1521` — D14, "For the product owner's information."**
Old:
~~~text
If so, the
all-targets WebOTP case may already affect you today, whatever this work does.
~~~
New:
~~~text
If so, the
WebOTP case may have left such messages out of backups made by a build before story U-070. A build with
it also backs up a message that becomes visible less than six hours below the SMS watermark.
~~~

Added by the review (finding 6). The old text begins in the middle of a line.

**C-18. [DES-014] `:2076-2077` — Open items for the product owner, "For your information"**
Old:
~~~text
If so, the WebOTP case may already leave such
     messages out of your backups today, whatever this work does.
~~~
New:
~~~text
If so, the WebOTP case may have left such
     messages out of backups made by a build before story U-070. A build with it also backs up a
     message that becomes visible less than six hours below the SMS watermark.
~~~

Added by the review (finding 6). The old text begins in the middle of a line.

### REQ-MODERNIZATION-020, edits C-11, C-12 and C-19

**C-11. [REQ-020] `:53` — "Description", a dated note after the paragraph that ends in "(AC-19)."**
Old:
~~~text
(AC-10), and the one after Android's own app backup when the platform changed a row (AC-19).

Terms used below
~~~
New:
~~~text
(AC-10), and the one after Android's own app backup when the platform changed a row (AC-19).

> **Note (2026-12-24): overlapping operations (rulings 89, 119, 139, 146, 149, 150, 153, 155, 162, 175 and 176).** Besides the two duplicates named above, these are accepted, once per SMS and run: an SMS that two backups running at the same time have both selected; and a restored SMS when a first restore on a phone without a watermark was cut off before it raised the watermark (ruling 89), or was at work while a first backup chose its SMS (ruling 176; a first backup does not consult the record). AC-15 describes a Reset while no backup is running; a backup that is running may still store a watermark afterwards; the next backup then does not upload every SMS again, and an SMS that only such a full upload would have caught can be missed (ruling 149). In AC-21, rows above the watermark that are already recorded, and further rows the provider returns while such an entry is known to the run, are not counted: with a per-run limit the app reads on after the limit is filled, but only to the next SMS that is not recorded or, beside a raise, until the rows it puts first have been looked for as well. No row dated W or more below the watermark is requested. When a restore or another backup raises the watermark while a backup is choosing its SMS, and before that backup asks for its newer SMS, the late-visible SMS are uploaded first, then those above the raise that a run before story U-084 would have taken (without a per-run limit, all of them), then the others, oldest first. AC-6's date order holds within each of these groups and not between them, nor, with a per-run limit, between that run and the next. An SMS that has to wait, for a place of the per-run limit or because the upload stops, can be left without a backup if a restore, another backup or that run itself puts the watermark six hours or more above it before the next backup; to that extent AC-9 and AC-11 do not hold beside such a raise (ruling 162). No SMS is ever recorded as backed up because of it. In a very narrow order an SMS can also be missed (ruling 175): in the instant of a restore's raise a backup stores a much later date, and an SMS dated between the two becomes visible only afterwards; the watermark stays at the later date, and an SMS six hours or more below it is out of the look-back's reach. Not covered here, and open as scope concerns of story U-085: a result of several pages whose rows change during the upload, so that one SMS is uploaded again or skipped (its SC-6); and a first restore that raises the watermark between a first backup's first reading of it and the building of that backup's query: the query then asks only for SMS dated above the raised watermark, and this and later backups pass over the phone's own SMS dated at or below it (its SC-4).

Terms used below
~~~

The note is inserted after the line that ends in "(AC-19)." and before "Terms used below". Text: **changed**: the date; rulings 149, 175 and 176 in the list, and rulings 89, 162 and 176 named where each applies; the restored SMS of a first backup (finding 3 b); the Reset (finding 2); what the app reads (finding 1); the order of upload (W-1); the last two sentences (ruling 175; finding 3 a and the overlap of a first restore with a first backup). The rest is the plan's, word for word. Both blocks are extended by the beginning of the next paragraph and end in the middle of a line.

**C-12. [REQ-020] `:150-154` — "Requirements", a dated note under the heading "Completeness of the SMS backup"**
Old:
~~~text
### Completeness of the SMS backup

#### Acceptance Criteria

- [ ] AC-1: Given an SMS
~~~
New:
~~~text
### Completeness of the SMS backup

> **Note (2026-12-24): a query that gets no answer (rulings 92 and 132; story U-082).** A backup whose look-back query got no answer from the phone takes no SMS, leaves the SMS watermark, backs up MMS and the call log and ends without an error. In AC-1 ("the first backup that completes without error after it became visible uploads it"), AC-4 and AC-14 "the first backup" is the first one whose SMS queries were answered. In AC-18 "the first backup after the upgrade" is the first one whose seeding query was answered. The backup whose seeding failed may already have raised the watermark. So an SMS that becomes visible before the backup that seeds, and is dated at or below the watermark of that backup, counts as backed up and can be missed, also when its date is above the old watermark; this is accepted. A Skip that cannot read the phone's SMS fails and changes nothing.

#### Acceptance Criteria

- [ ] AC-1: Given an SMS
~~~

The note is inserted between the heading and "#### Acceptance Criteria". Text: the plan's, word for word, with the date written out (it carries H-1). Both blocks are extended by the lines up to the beginning of AC-1 and end in the middle of a line.

**C-19. [REQ-020] `:511` — The end of the file, a new last paragraph**
Old:
~~~text
Amended 2026-11-21 by CR-016: cross-references only (Context sentence on REQ-MODERNIZATION-017; the epic sentence in Notes). No acceptance criterion, constraint or priority is changed.
~~~
New:
~~~text
Amended 2026-11-21 by CR-016: cross-references only (Context sentence on REQ-MODERNIZATION-017; the epic sentence in Notes). No acceptance criterion, constraint or priority is changed.

Amended 2026-12-24 by CR-019: two dated notes, on overlapping operations (Description) and on a query that gets no answer ("Completeness of the SMS backup"), after stories U-082 and U-084. They say how some criteria are read and name accepted cases in which some do not hold; the text of no acceptance criterion, constraint or priority is changed.
~~~

Added by the review (finding 7), in the form of the paragraph above it and of CR-018's R-1. **The old text stays:** nothing follows it in the file, so it cannot span the insertion. The script expects this for C-19 alone; the new text protects against a second application.

### Bookkeeping, edits C-13 to C-15

The plan does not have these three. The earlier records add their number to `change_records` of every document they edit and put a dated note under the title of
DES-MODERNIZATION-014. The orchestrator decided after the review that they stay.

**C-13. [DES-014] `:36-37` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-018
type: ''
~~~
New:
~~~text
  - CR-018
  - CR-019
type: ''
~~~

Added by this record. Bookkeeping, as in CR-018 (its edit E-0).

**C-14. [DES-014] `:63-66` — A dated note after the CR-018 note**
Old:
~~~text
> "Operator practicalities", now says what the backup type decides. Where story S4 relies on
> CNTR-MODERNIZATION-004, v5 is meant.

## Overview
~~~
New:
~~~text
> "Operator practicalities", now says what the backup type decides. Where story S4 relies on
> CNTR-MODERNIZATION-004, v5 is meant.

> Note added 2026-12-24 by CR-019 (no decision of this design changes). Overview item 1, row A5, D14 and
> the information to the owner under PO-1 follow the code after stories U-070, U-082 and U-084. The stop rule
> of D14 has a fourth condition, (iv), and its outcomes tell two log lines apart.

## Overview
~~~

Added by this record. Bookkeeping, as in CR-016, CR-017 and CR-018: a dated note under the title. C-1 to C-10 carry no date of their own.

**C-15. [REQ-020] `:14-15` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-016
id: REQ-MODERNIZATION-020
~~~
New:
~~~text
  - CR-016
  - CR-019
id: REQ-MODERNIZATION-020
~~~

Added by this record. Bookkeeping, as in CR-018 (its edit R-0).

### Order of application

**C-1 to C-19, in the order of their numbers. Any other order gives the same result:** no old text contains, touches or creates the text of another edit. The four added edits keep their numbers' place at the end, because none of them depends on an earlier one. The closest ones are:

- C-3, C-4 and C-5 stand in the same list of D14. C-3's old text ends inside the line before C-4's begins; C-4's ends inside the bullet after the query's, before C-5's begins.
- C-6 ends in the line below the stop rule's list; C-7, C-8 and C-9 are three neighbouring table rows, each matched by its own beginning.
- C-16 stands below C-5 in D14, with the Skip bullet and "There is no look-back window" between them. C-17 stands below C-10, at the end of D14.
- C-13, C-14 and C-18, and C-15 and C-19, are in other parts of their documents.

No edit's old text exists only after another edit. The check below applied all 19 in both directions with the same result.

---

## Applier's check

### The script

Save it as `cr019.py` in a folder outside every repository and run it from there. It reads the edits, the paths and the blobs from this record, so the texts exist only once. `check` writes
nothing. `apply` runs the same check and writes the two documents only if nothing is bad; it keeps the line ending each document has.

```python
"""CR-019 applier. Usage, from a folder outside every repository:
   python -I -X utf8 cr019.py <root> check|apply|applied [record]
<root>:  the repository, or a folder with copies of the two documents under the same relative paths.
record:  the path of CR-019; without it, the one under <root>.
check:   applies the edits in memory only, in the record's order and in the reverse one, and compares the end blobs.
apply:   the same check; writes the two documents only if nothing is bad. Keeps the line ending each has.
applied: reads the documents as they are: old texts 0 times, new texts once, and the end blobs.
C-19 adds the last paragraph of its document, so its old text stays: once as the beginning of the new one."""
import hashlib, os, re, sys
here = os.path.abspath(os.getcwd())
while True:
    if os.path.exists(os.path.join(here, '.git')): sys.exit('stop: the current directory is inside a repository')
    if os.path.dirname(here) == here: break
    here = os.path.dirname(here)
root, mode = sys.argv[1], sys.argv[2]
if mode not in ('check', 'apply', 'applied'): sys.exit('stop: unknown mode')
REC = 'sdlc/artifacts/build/change-records/CR-019-des-014-d14-and-req-020-after-u-082-and-u-084.md'
def raw(p):
    with open(p, 'rb') as f: return f.read()
def blob(b): return hashlib.sha1(b'blob %d\0' % len(b) + b).hexdigest()
def lf(t): return t.encode('utf8')
def crlf(t): return t.replace('\n', '\r\n').encode('utf8')
rec = raw(sys.argv[3] if len(sys.argv) > 3 else os.path.join(root, REC)).decode('utf8').replace('\r\n', '\n')
paths = dict(re.findall(r'^\| `([A-Z]+-\d+)` \| `(sdlc/[^`]+)` \|', rec, re.M))
want = {k: v for k, *v in re.findall(r'^\| `([A-Z]+-\d+)` blobs \| `(\w{40})` \| `(\w{40})` \| `(\w{40})` \|', rec, re.M)}
edits = re.findall(r'^\*\*(C-\d+)\. \[([A-Z]+-\d+)\][^\n]*\*\*\nOld:\n~~~text\n(.*?)\n~~~\nNew:\n~~~text\n(.*?)\n~~~$', rec, re.M | re.S)
edits.sort(key=lambda e: int(e[0][2:]))
stays = {i: n.count(o) for i, k, o, n in edits}
bad = 0
def test(ok, *what):
    global bad
    if not ok: bad += 1
    print('ok ' if ok else 'BAD', *what)
test([e[0] for e in edits] == ['C-%d' % n for n in range(1, 20)], 'edits read from the record:', len(edits))
test([i for i in stays if stays[i]] == ['C-19'] and stays['C-19'] == 1, 'only C-19 keeps its old text')
start, ending = {}, {}
for k, p in paths.items():
    b = raw(os.path.join(root, p))
    n, c = b.count(b'\n'), b.count(b'\r\n')
    ending[k] = 'LF' if c == 0 else 'CRLF' if c == n else 'mixed'
    start[k] = b.decode('utf8').replace('\r\n', '\n')
    test(ending[k] != 'mixed', k, 'line ending', ending[k], 'blob (LF form)', blob(lf(start[k])))
def run(order, show):
    text = dict(start)
    for i, k, o, n in order:
        before = (start[k].count(o), text[k].count(o), text[k].count(n))
        text[k] = text[k].replace(o, n)
        after = (text[k].count(o), text[k].count(n))
        good = (before, after) == ((1, 1, 0), (stays[i], 1))
        if show or not good:
            test(good, i, k, 'old at start %d, old before %d, new before %d; old after %d, new after %d' % (before + after))
    return text
if mode == 'applied':
    end = start
else:
    for k in paths: test(blob(lf(start[k])) == want[k][0], k, 'start blob is the recorded one')
    end = run(edits, True)
    test(run(edits[::-1], False) == end, 'reverse order gives the same two texts')
for i, k, o, n in edits:
    c = (end[k].count(o), end[k].count(n))
    if c != (stays[i], 1): test(False, i, k, 'at the end: old %d, new %d' % c)
for k in paths:
    print('    end', k, 'LF', blob(lf(end[k])), 'CRLF', blob(crlf(end[k])))
    test([blob(lf(end[k])), blob(crlf(end[k]))] == want[k][1:], k, 'end blobs are the recorded ones')
if mode == 'apply' and not bad:
    for k, p in paths.items():
        with open(os.path.join(root, p), 'wb') as f: f.write((crlf if ending[k] == 'CRLF' else lf)(end[k]))
    print('written:', len(paths), 'documents')
print('mode', mode, 'edits', len(edits), 'bad', bad)
sys.exit(1 if bad else 0)
```

- **Before applying:** `python -I -X utf8 cr019.py <repository> check` ends in `bad 0`, exit code 0.
- **Applying:** `python -I -X utf8 cr019.py <repository> apply` ends in `written: 2 documents` and `bad 0`.
- **After applying:** `python -I -X utf8 cr019.py <repository> applied` ends in `bad 0`. A further `check` then reports `BAD`, as it must: the edits are not applied twice.

### The blobs

Both documents use **LF** in the working copy and in the repository (`git ls-files --eol`: `i/lf w/lf`), so the working copy's form is the LF one. `core.autocrlf` is `true` here, so a fresh
checkout may give CRLF; the last column is for that case. `git add` stores the LF form either way.

| Document | Start, LF | End, LF | End, CRLF |
|----------|-----------|---------|-----------|
| `DES-014` blobs | `24f280d0b6c0fce90da17a5701a2d40db441e901` | `42e76f7efe6bcb8ad3f8f02cadc211ff88de3965` | `f58d445778c35f704734b5ba59cf3aef92bca8ed` |
| `REQ-020` blobs | `12b5ce37072f330f7b64fd68092db7ff54d70560` | `d28856fea3c830b53b204c8c697d3f15a9b945de` | `739f0b0a57b07c2718f3bf4895d9ca077a4d7d8d` |

The plan's end blobs were `d8200810…` and `498d1450…`. They were reproduced from the plan's own twelve texts before this record's changes were made. The new ones differ because of the
changed texts of C-3, C-4, C-6, C-10 and C-11, the written-out date in C-11 and C-12, and C-13 to C-19.

If a hook of the framework changes `updated_at` in a document's frontmatter when it is written, the end blob differs and `applied` reports it. Then compare with `git diff`: that line must be the only surplus.

### The output

Run on 2026-12-24, after the amendment, on fresh scratch copies of the two documents, outside the repository, with the script taken out of this record.

```text
$ cr019.py <copies, LF> check
ok  edits read from the record: 19
ok  only C-19 keeps its old text
ok  DES-014 line ending LF blob (LF form) 24f280d0b6c0fce90da17a5701a2d40db441e901
ok  REQ-020 line ending LF blob (LF form) 12b5ce37072f330f7b64fd68092db7ff54d70560
ok  DES-014 start blob is the recorded one
ok  REQ-020 start blob is the recorded one
ok  C-1 DES-014 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-2 DES-014 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-3 DES-014 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-4 DES-014 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-5 DES-014 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-6 DES-014 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-7 DES-014 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-8 DES-014 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-9 DES-014 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-10 DES-014 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-11 REQ-020 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-12 REQ-020 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-13 DES-014 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-14 DES-014 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-15 REQ-020 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-16 DES-014 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-17 DES-014 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-18 DES-014 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  C-19 REQ-020 old at start 1, old before 1, new before 0; old after 1, new after 1
ok  reverse order gives the same two texts
    end DES-014 LF 42e76f7efe6bcb8ad3f8f02cadc211ff88de3965 CRLF f58d445778c35f704734b5ba59cf3aef92bca8ed
ok  DES-014 end blobs are the recorded ones
    end REQ-020 LF d28856fea3c830b53b204c8c697d3f15a9b945de CRLF 739f0b0a57b07c2718f3bf4895d9ca077a4d7d8d
ok  REQ-020 end blobs are the recorded ones
mode check edits 19 bad 0
exit 0

$ cr019.py <copies, LF> apply      (the lines before "written" are those of the check)
written: 2 documents
mode apply edits 19 bad 0
exit 0

$ cr019.py <copies, LF> applied
ok  edits read from the record: 19
ok  only C-19 keeps its old text
ok  DES-014 line ending LF blob (LF form) 42e76f7efe6bcb8ad3f8f02cadc211ff88de3965
ok  REQ-020 line ending LF blob (LF form) d28856fea3c830b53b204c8c697d3f15a9b945de
    end DES-014 LF 42e76f7efe6bcb8ad3f8f02cadc211ff88de3965 CRLF f58d445778c35f704734b5ba59cf3aef92bca8ed
ok  DES-014 end blobs are the recorded ones
    end REQ-020 LF d28856fea3c830b53b204c8c697d3f15a9b945de CRLF 739f0b0a57b07c2718f3bf4895d9ca077a4d7d8d
ok  REQ-020 end blobs are the recorded ones
mode applied edits 19 bad 0
exit 0

$ cr019.py <copies, LF> check      (a second time; first BAD line and last line)
BAD DES-014 start blob is the recorded one
mode check edits 19 bad 41
exit 1

$ cr019.py <copies, CRLF> check, apply, applied, check      (last line of each)
mode check edits 19 bad 0
exit 0
mode apply edits 19 bad 0
exit 0
mode applied edits 19 bad 0
exit 0
mode check edits 19 bad 41
exit 1

$ git hash-object --no-filters, the four written files: design LF, requirement LF, design CRLF, requirement CRLF
42e76f7efe6bcb8ad3f8f02cadc211ff88de3965
d28856fea3c830b53b204c8c697d3f15a9b945de
f58d445778c35f704734b5ba59cf3aef92bca8ed
739f0b0a57b07c2718f3bf4895d9ca077a4d7d8d

$ cr019.py <repository> check      (last line)
mode check edits 19 bad 0
exit 0
```

---

## Cascade Analysis

**Root Layer:** Design (D14).
**Root Defect:** D14 describes the code as it was before the fix it asked for, and reads log lines that have changed.
**Cascade Direction:** Code first (U-070, U-082, U-084), then these two documents. Nothing follows downstream.

### Searches

`git grep` over `sdlc/artifacts/design` (contracts included) and `sdlc/artifacts/requirements`, at `82f7e714`, ignoring case, for: the log lines ("nothing to backup", "watermark advanced", "stays at", "append confirmed", "error querying DB",
"left to the next backup", "does not look back"); "skipped for ever", "never selected again", "look-back"; "first backup after"; "watermark", `max_synced`, `clearLastSyncData`; "ascending", "date order", "oldest first", `LIMIT`, "per-run limit"; "BUG-021", "S5-I1".

| Place | What it says | Result |
|-------|--------------|--------|
| DES-014 `:90`, `:251` | Skipped for ever; never selected again | Corrected by this record (C-1, C-2) |
| DES-014 `:1318-1342` | What the code does; "There is no look-back window"; "**Answer.** … is never backed up" | Corrected by this record (C-3 to C-5 and C-16) |
| DES-014 `:1346-1347` | "Restore does move the SMS watermark" | Consistent already |
| DES-014 `:1385-1387`, `:1408-1414`, `:1446-1448` | The count line, `nothing to backup`, M3 and condition (iii) | Consistent already. SMS B is newer than the watermark, so M3's line is still "watermark advanced". The cited line numbers of `BackupWorker.kt` have moved; the text of the lines has not |
| DES-014 `:1416-1422` | Run T, "On the unfixed build …" | Consistent already: it names the build |
| DES-014 `:1448-1451`, `:1457-1459`, `:1476` | Stop rule, three outcomes, "After the fix" | Corrected by this record (C-6 to C-10) |
| DES-014 `:1460-1462` | The other outcomes | Consistent already |
| DES-014 `:1520-1521`, `:2076-2077` | To the owner: the WebOTP case "may already affect you today", "may already leave such messages out" | Corrected by this record (C-17, C-18) |
| DES-014 `:2047` | Risk 1: OTP SMS permanently missing after targetSdk 37 | Consistent already: a risk, with BUG-021's fix as its mitigation |
| DES-014 `:1946`, `:2241-2288` | Audit responses that quote the log lines | Consistent already: history, not edited |
| DES-014 `:214`, `:1513`, `:2079` | The look-back of six hours as a decision | Consistent already |
| REQ-020 `:51-53` | "accepts two duplicates only" | Corrected by this record (C-11) |
| REQ-020 `:83-93` | Table "What the code does today", facts 1, 3, 4 and 7 (no look-back; no record; a restore "never lowers it") | Consistent already: dated 2026-11-21 and tied to commit `b9fd172f` |
| REQ-020, "What follows" | "Today's query would then never return it" | Consistent already: same dated context |
| REQ-020 AC-1, AC-4, AC-14, AC-18 | "The first backup …" | Corrected by this record (C-12) |
| REQ-020 AC-6, AC-9, AC-11, AC-15, AC-21 | Date order; nothing is lost; Reset; rows examined | Corrected by this record (C-11, as a reading) |
| REQ-020 AC-12, AC-22 | The watermark never moves back; recorded SMS do not count against the limit | Consistent already; U-084 made both true beside a restore too |
| REQ-020 AC-16 | A restore raises the watermark after each insert; "its watermark update [is] unchanged" | Consistent already: value, condition and place are the same; only the lock is new |
| REQ-020 AC-25 | `backedUp=1`, then `nothing to backup` or `backedUp=0` | Consistent already |
| REQ-020, "Why W is 6 hours" | Only a backup or a restore moves the watermark up | Consistent already |
| CNTR-MODERNIZATION-007 `:385` | An example comment, "maxSyncedDate bookkeeping unchanged" | Consistent already |
| DES-MODERNIZATION-005 `:516` | "the next trigger continues above the watermark" | Consistent already |
| DES-MODERNIZATION-012 `:651` | Skip marks the date without connecting to the server | Consistent already |
| CNTR-MODERNIZATION-004 to -006, EPIC-MODERNIZATION-006, REQ-MODERNIZATION-017 | They name backups, the look-back requirement or its order, but none of these facts | Nothing to correct |

### Affected In-Progress Work

None is being built. U-085 and U-086 are planned after this record; see "Who reads D14 and the notes later".

### Scope Concerns

The first draft had four. The orchestrator answered them after the review: C-13 to C-15 stay; the words on AC-21 are tightened (C-11); the two sentences to the owner are corrected (C-17, C-18); C-7 stays as it is,
because the row "Inconclusive: other" ("Anything else") covers t equal to date(B). Two more came with the amendment and are settled as well; see "After the review: orchestrator's decisions". **None is open.**

---

## Plan

- **Execution Window:** Inline, after approval, in one step and one commit of documents
- **Assigned To:** Orchestrator
- **Sprint:** None

### Fix Checklist

1. [x] Delta check of the amendment; approval of this record
2. [x] Both documents have no uncommitted change (`git status --short`)
3. [x] Script, mode `check`: `edits 19 bad 0`
4. [x] Script, mode `apply`: `written: 2 documents`, `edits 19 bad 0`
5. [x] Script, mode `applied`: `edits 19 bad 0`; `git hash-object` of both documents gives the LF end blobs of the table
6. [x] `git diff --stat` names three files until the commit: the two documents and the decision appendix (Record 72, with ruling 176); the frontmatter of both loads as YAML
7. [x] Search in both documents: "(i) to (iii)" none; "whatever this work does" none; "2026-12-24" on one line of the design and on three of the requirement; `<date>` none
8. [x] Fill in "Execution" and "Closure"; set this record to implemented; commit

If a text is changed in the review, the end blobs in the table change too: `check` then reports `BAD` for them and prints the new ones.

---

## Review (2026-12-24)

The independent review returned FAIL on one Blocker. It found the other new texts in agreement with the code, and its own run of the applier's check gave this record's end blobs. All eleven findings are taken.

| # | Severity | Finding | Result | Place |
|---|----------|---------|--------|-------|
| 1 | Blocker | What the app reads after its per-run limit is filled | Taken, reworded: "soon after" gives no bound, so the text names the two ends of the reading | C-11 |
| 2 | Should | A Reset beside a backup: what the next backup does not upload | Taken in the reviewer's words; ruling 149 added to the list | C-11 |
| 3 | Should | The list of outcomes reads as complete | (a) taken, with the effect named. (b) checked, holds, taken in wider words | C-11; "A first backup beside a first restore" |
| 4 | Should | "Answer." contradicts C-3 | Taken in the reviewer's words | C-16 |
| 5 | Should | Skip's date was always set outright | Taken in the reviewer's words | C-3 |
| 6 | Should | Two sentences to the owner | Taken in the reviewer's words | C-17, C-18 |
| 7 | Should | The closing "Amended" paragraph of the requirement | Taken; its last sentence also says that the notes state how some criteria are read | C-19 |
| 8 | Could | The look-back has had its own line since U-070 | Taken; in C-10, because C-7 stays as it is | C-10; Finding |
| 9 | Could | Condition (iv) on a build without U-082 | Taken as a sentence | C-6 |
| 10 | Observation | C-14's line range | Taken: `:63-66` | C-14 |
| 11 | Observation | No `updated_at` in this record | Not added by hand: the framework's status coordinator writes it when the status changes. CR-018 had it from its approval on | Frontmatter |

### After the review: orchestrator's decisions

| Point | Decision | Place |
|-------|----------|-------|
| A first backup uploads restored SMS while a first restore is at work (finding 3 b) | Accepted, ruling 176 (2026-12-24). The note names each ruling where it applies: 89 only for a restore that was cut off, 176 for this case, 149 for the Reset, 162 for the SMS that wait, 175 for the very narrow order | C-11 |
| The same overlap passes over the phone's own SMS | Named in the note's "Not covered here" sentence, with story U-085 (SC-4), after a check against the code at `9b7618d4` | C-11; "A first backup beside a first restore" |

### Second pass

The second review passed: no Blocker, all eleven findings closed, the end blobs reproduced, a second application refused. Its four points on wording and two small ones are taken.

| # | Severity | Point | Result | Place |
|---|----------|-------|--------|-------|
| 1 | Should | "Carried by story U-085" is not what the story says of SC-6 and SC-4 | Taken: "open as scope concerns of story U-085". Both are listed there as such, SC-6 for a bug of its own, SC-4 for the owner | C-11 |
| 2 | Should | The closing paragraph does not say that some criteria do not hold in accepted cases | Taken in the reviewer's words | C-19 |
| 3 | Could | The clause on Skip contradicts the last bullet of the same list | Taken in the reviewer's words | C-3 |
| 4 | Could | The dated note leaves out the place of C-18 | Taken in the reviewer's words. C-17 stands at the end of D14, C-18 under "Open items for the product owner", PO-1 | C-14 |
| 5 | Small | The decision appendix is modified too; ruling 176 is in it (Record 72) | Taken | Plan, step 6; "Not verified" |
| 6 | Small | The row for U-085 names SC-4 beside SC-6 | Taken | "Who reads D14 and the notes later" |

---

## Execution

Applied by the orchestrator on 2026-12-24, after the second review pass (PASS) and the record's approval (draft, in-review, approved through the Artifact Librarian).

### Changes Made

| File | Change | Layer |
|------|--------|-------|
| `sdlc/artifacts/design/modernization/DES-MODERNIZATION-014-toolchain-runtime-libraries-platform-level-design.md` | Edits C-1 to C-10 and C-16 to C-18, and the bookkeeping edits C-13 and C-14 (56 lines added, 14 removed by `git diff --stat`, which counts both documents' changed lines) | Design |
| `sdlc/artifacts/requirements/modernization/REQ-MODERNIZATION-020-backup-completeness-for-late-visible-messages.md` | Edits C-11, C-12 and C-19, and the bookkeeping edit C-15 (7 lines added) | Requirement |

No code, no test, no contract and no story file is changed by this record.

### Verification Evidence

The script of the section "Applier's check", taken out of this record after its approval and run from a folder outside the repository:

- `check` before applying: `mode check edits 19 bad 0`, exit code 0. Both documents had no uncommitted change.
- `apply`: `written: 2 documents`, `mode apply edits 19 bad 0`.
- `applied`: `mode applied edits 19 bad 0`; "end blobs are the recorded ones".
- A further `check`: `mode check edits 19 bad 41`, as intended.
- `git hash-object`: design `42e76f7efe6bcb8ad3f8f02cadc211ff88de3965`, requirement `d28856fea3c830b53b204c8c697d3f15a9b945de`: the LF end blobs of the table. Both files are `i/lf w/lf`. No hook changed `updated_at` in either document.
- `git diff --stat` named three files: the two documents and the decision appendix (Record 72).
- Searches in both documents: "(i) to (iii)" none; "whatever this work does" none; "2026-12-24" on one line of the design and on three of the requirement; `<date>` none.
- The frontmatter of both loads as YAML; `change_records` ends in CR-019 in both; both are still `approved`.

### Commit Traceability

| Commit | Date | Branch | Scope | Author |
|--------|------|--------|-------|--------|
| the commit that adds this record (its message names CR-019) | 2026-12-24 | `sdlc/modernization-plan` | this record, the two documents, the decision appendix (Record 72) | Orchestrator |

---

## Not verified

- **Nothing of the app was run:** no Gradle, test, device or network. Statements about the code are read at `82f7e714`; the tests named were read, not run.
- **The order of ruling 175** is derived from the code by QA of U-084. I followed the steps in the code; nobody has produced the order.
- **A first backup beside a first restore** (both outcomes) and what the app reads after its limit is filled (finding 1) are read in the code; I know of no test for the first, and none was run.
- **The result of several pages** was read in the SDK source by the planner of U-084, not by me, and was never run.
- **The accepted outcomes C-11 lists** rest on the plan of U-084, its gates and its reviews. I checked the sentences on the order, the raise, the `LIMIT`, the reading, the Reset, the first backup and the look-back's lower bound. That the list is complete is not claimed.
- **What Android 17 does** with a withheld SMS is unmeasured, as D14 says.
- **Whether a framework hook changes `updated_at`** when the script writes the documents.
- **The search covered design, contracts and requirements only,** not the stories, the bugs, the README or comments in the code.

---

## Artifacts Consulted

| Artifact | Read |
|----------|------|
| The plan of U-084, `sdlc/artifacts/build/sprints/sprint-025/U-084/plan.md` | Sections 2.5 (first part) and 10 (start) to 10.4; search hits elsewhere |
| `review-code.md` and `qa-results.md` of U-084 (same folder) | The first in full; of the second "The Six Cases" to the end, and search hits |
| `contract-verification.md` (section 4), `qa-results.md` and `review-code.md` of U-082 | Section 4; the parts on H-1, H-2 and O-3 |
| Stories U-082 and U-084 | Implementation Notes and Review Findings |
| Stories U-085, U-086, U-073 | Search hits; the hand-overs of U-086 |
| Decision appendix (path above) | Records 69 to 72; rulings 89, 119, 149, 162 and 176 |
| DES-MODERNIZATION-014 | Frontmatter to Overview, the ledger rows A1 to A10, D14, the audit responses, search hits |
| REQ-MODERNIZATION-020 | Full |
| CR-016, CR-017, CR-018 | Form, conventions, the script of CR-018 |
| Code at `82f7e714` | `BackupItemsFetcher.java`, `BackupQueryBuilder.java`, `DataTypePreferences.java`, `SmsBackupWindow.java`, `LateVisibleSmsCursor.java`, `BackupWorker.kt` and `RestoreWorker.kt` (the parts cited), `SmsRecordOverlapTest.kt:150-400`; `BackupItemsFetcher.java`, `BackupWorker.kt` and `RestoreWorker.kt` also at `7f1dbd1d`; `BackupItemsFetcher.java` also at `20035bfb` and before U-082, `BackupWorker.kt` before `20035bfb` |

---

## Closure

- **Root Cause Category:** Documents overtaken by the code: two stories changed behaviour that an approved design and an approved requirement describe; the corrections were prepared in the stories' plans and held back until the code was committed
- **Prevention Recommendation:** When a design's measurement reads log lines, the story that changes such a line names the design in its hand-overs, as U-084 did. A correction prepared in a plan is checked against the built code again before it is applied: W-1 was found only there.
- **Closed By:** Orchestrator
- **Date Closed:** 2026-12-24
