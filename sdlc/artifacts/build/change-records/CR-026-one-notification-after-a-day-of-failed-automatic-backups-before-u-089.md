---
status: implemented
severity: medium
artifact_type: change-request
requirements: []
design_docs:
  - DES-MODERNIZATION-005
related_stories:
  - U-089
  - U-088
  - U-073
  - BUG-032
  - BUG-061
tags:
  - change-record
  - modernization
  - cntr-004
  - cntr-005
  - backup-scheduler
  - backup-broadcast
  - failure-notification
id: CR-026
title: 'CNTR-MODERNIZATION-004 to v9, and CNTR-MODERNIZATION-005 and DES-MODERNIZATION-005 amended in place, before story U-089 is built: one notification when automatic backups have failed for a day'
type: DCR
domain: change-records
summary: 'Before story U-089 is built, CNTR-MODERNIZATION-004 (to v9) states that the backup worker counts the failures of automatic backups and posts one notification when they have lasted about a day: the first attempt of an INCOMING or REGULAR backup that ends in a retry or a failure starts a stretch, a complete backup of any type ends it, an attempt that gives up when the stretch is 24 hours old or more posts once per stretch; what does not count (a cancelled or stopped attempt, a manual backup, a backup another app started, auto backup off); the times of the last complete backup for each kind; notifications that are not allowed; the limits. CNTR-MODERNIZATION-005 says in place that a failed backup another app started raises no notification. DES-MODERNIZATION-005 follows.'
updated_at: '2026-12-26T17:13:14.298Z'
---

# CR-026: One notification after a day of failed automatic backups; CNTR-MODERNIZATION-004 goes to v9, and CNTR-MODERNIZATION-005 and DES-MODERNIZATION-005 are amended in place, before story U-089 is built

## Metadata

| Field | Value |
|-------|-------|
| **CR Number** | CR-026 |
| **Type** | DCR (Design Correction): two approved contracts and one approved design say what the code does today; story U-089 changes that, and its start condition 3 wants the texts to say so before the plan gates |
| **Severity** | Medium |
| **Status** | Draft, third round of 2026-12-26 (the second review pass: FAIL on one clause, which the orchestrator rules struck; "Third round"; before it the first pass: PASS, with four Shoulds and seven Coulds; "Second round"); frontmatter `status` is the record of state |
| **Reported By** | Requirements Analyst, on the orchestrator's instruction (ruling 231 (10)) |
| **Date Reported** | 2026-12-26 |
| **Source** | Sprint work: the plan of story U-089 (blob `d1d6248d56e2d4e6be99c10459eea0f7049839fe`), its section 11, "Contracts and Approved Texts: For the Change Record"; the story's "For the change record" (C-1 to C-6); the orchestrator's rulings 230 and 231 in the story's Implementation Notes; for the second round the first review pass ("Review (2026-12-26)" at the end of this record) and ruling 232 on this record's scope concerns |

**This record has two parts.** The 23 edits before the build (G, E and O) make three approved documents say what the code will do when story U-089 is built, with a note at each place that the code is not there yet. The close-out edits (Z) take those notes out at the story's close and say what was shown. **No part can be left out:** the story builds one thing, and no edit stands without the others. **The record changes no code, no test and no story.**

Line numbers of documents and of code are those of `HEAD` when this was written, `839f90fb`, whose code is that of `83d6272f`. "The story" = U-089, `sdlc/artifacts/build/sprints/sprint-025/U-089-the-owner-is-told-when-automatic-backups-have-failed-for-about-a-day.md`; "the plan" = `sdlc/artifacts/build/sprints/sprint-025/U-089/plan.md`. `BW` = `service/BackupWorker.kt`, `Store` = `preferences/DataTypePreferences.java` and `Notice` = `service/BackupFailureNotice.kt` (planned; it does not exist) under `app/src/main/java/com/zegoggles/smssync/`.

**The ids of this record.** G = CNTR-MODERNIZATION-004, E = CNTR-MODERNIZATION-005, O = DES-MODERNIZATION-005; Z = the close-out edits; K-8 = the item of open code that G-6 writes into CNTR-MODERNIZATION-004. The plan uses other letters for its own things, and this record cites some of them: C-1 to C-6 and X-1 to X-5 are the rows of its section 11; C1 to C36, N1 to N18, A1 and A2 (without a hyphen) are its tests; M with a number is a fault that the plan puts into the code to prove a test; SC with a number is one of its scope concerns; A, B, C and D are the limits of its section 3.8.

**Words.** An *attempt* is one execution of `BackupWorker.doWork()`; it *gives up* when it returns `Result.failure()`. An *automatic backup* has the type `INCOMING` or `REGULAR`. A *stretch* is the time from the first failed attempt to the next complete backup. *The note* is the stored value that says the stretch has had its notification. *Evidence words:* **read** = read by this record's author in the file named; **the plan's reading** = said by the plan and not read again here; **derived, not run** = what a planned test is to show, by the plan's reading and its model; **reasoned** = concluded from the order of statements, run by nobody; **general knowledge** = of the platform, read in no class file.

## Second round (2026-12-26)

The first review pass gave PASS with four Shoulds and seven Coulds ("Review (2026-12-26)" at the end of this record, which is left as the reviewer wrote it). Ruling 232 in the story's Implementation Notes rules this record's nine scope concerns. This round takes the four Shoulds and six of the seven Coulds, and adds two things that the author found while the Shoulds were held against the planned code. **The number of edits is as before (23, and 9 close-out edits); the texts of G-11, G-12, E-2, O-2, Z-3 and Z-4 changed, so all six blobs of the three documents changed,** and the script, the table of blobs and the output are those of this round.

Each Should was held against the planned code (the plan's section 3.2, the class in full) before it was taken; in none was the reviewer found wrong.

| Finding | Cured or left | What was read, and the words now |
|---------|---------------|-----------------------------------|
| S-1 (G-12, limit (4): "only if the first was swiped away") | Cured | **Read:** the planned notification has `setAutoCancel(true)`, one constant id and `setOnlyAlertOnce(true)`; limit (5) of the same bullet names the restart. A tapped notification and one that a restart removed are gone as a swiped one is. Now: "The owner sees such a second post as a second notification if the first is no longer shown by then (swiped away, tapped, or gone with a restart of the phone); one that is still shown is replaced under its id." That a second post under the same id takes the place of the first is the platform's, and "What this bullet rests on" lists it as general knowledge |
| S-2 (G-11: limit (8) of the refusal's bullet rests on WA-4) | Cured | G-11 now has "(working assumption WA-4 of story U-089, open to the product owner)" behind "of a refusal in a backup that a broadcast started nothing". Item 5 of the changelog entry (G-6) is not changed: its "each says so" is true with this |
| S-3 (G-12: "The opened notification shows the whole text") | Cured | **Read:** the planned code sets the text a second time as the big text; the planned tests N1 to N4 compare that text with the first (the bench adds it only where it differs). What an opened notification shows is the platform's. Now: "The whole text is also set as the notification's big text, which the platform shows when the notification is opened (general knowledge; seen by nobody)." "What an opened notification shows" stands in the list of general knowledge in "What this bullet rests on", in the list "Shown by no test" of the close-out text (Z-3), in the row's list (O-2) and in "Not verified" |
| S-4 (E-2: "nothing observes the end of a run that a broadcast started") | Cured | **Read:** the planned `doWork` hands an attempt of every type to the count, and the planned `count` takes a complete backup of any type and a failure of the two automatic types only. Now: "the screen does not observe the end of a run that a broadcast started, and the worker's count takes no failure of it, so a failure shows only in the log and in WorkManager's record". The bracket's mark of open code now says "until then the app has neither that count nor that notification", since the new clause speaks of the count |
| C-1 (limit (9): "until an attempt has gone through it") | Taken | "until an attempt that was complete, or that gave up on nothing but refusals, has gone through it" |
| C-2 ("If either answer is "no"") | Taken | "If the first answer is "no" or the second "yes"" |
| C-3 ("alert once" and the notification's time are not in the form) | Taken | "it is not ongoing, it is set to alert once, and it carries the time of the attempt that posts it". **No planned test reads "alert once"** (the bench's reader of the form gives the ids, the channel and "ongoing": **read**), so it stands in the lists "Shown by no test" (Z-3) and "Not to be shown" (O-2) as read in the code; the time is compared by every test that reads what is shown |
| C-4 ((3): the condition "if the app may post" stands five parts later) | Taken | "the worker posts the notification, if the app may post (below), and then notes that it has" |
| C-5 (a third way to a second post: the note's write fails) | Taken in this round; **struck in the third round** (B-1 of the second review pass) | **Read:** the planned `failed` calls `setFailureNotified()` and does not ask its answer. In this round limit (4) was given a third exception, "the same if the write of the note fails, because the code does not ask that write's answer", and the author called it reasoned. What a failed write leaves behind had been read by nobody; "Third round" says what became of the clause |
| C-6 (Z-4: "is named in") | Taken | "a test for each of the two sentences is described in DES-MODERNIZATION-005 §Design Validation" |
| C-7 (the second half of the story's limit 2, BUG-053, as a clause in limit (7)) | Left | Ruling 232 (7): it stays in the story. Neither the author nor the reviewer has read the converter for it |
| The author's own, 1 (limit (5)) | Changed | "like one that was swiped away it is not posted again" left out the tap for the same reason as S-1. Now: "like one that was swiped away or tapped" |
| The author's own, 2 (the tables of this record) | Changed | "Against the plan's proposed texts" (the rows on "once" and on C-1b), "The accepted limits" (the row on "once per stretch"), the table "What each sentence of the close-out rests on" (no test reads "alert once") and "Not verified" (the platform) follow the texts above |

**Ruling 232, beside each scope concern** (the table "Scope Concerns" stands as it was written):

| Concern | Ruling 232 | What follows in this record |
|---------|------------|-----------------------------|
| 1 (test C24) | The plan's test is wrong as written; the plan is amended before the build, and its author reads every expected value again | The close-out table says so at Z-3; no sentence of an edit leans on the wrong value |
| 2 (limit (11), the switch-off with `apply()`) | Stays in the contract as reasoned by this record's author; the plan's author confirms or corrects it in the amendment | Unchanged. If it is corrected, the limit follows by an addition |
| 3 (SC-8, SC-10, SC-11) | They stand in the contract as unanswered | Unchanged |
| 4 (a failure before the attempt has begun its work) | The contract names it | Unchanged |
| 5 (CNTR-MODERNIZATION-005's sentence before the bracket) | It stays, and is reworded when the product owner has answered WA-4 | Unchanged; S-4 is of the bracket's first clause |
| 6 (CNTR-MODERNIZATION-006) | Not edited by this record; its two places go to the documentation pass | Unchanged |
| 7 (the story's limit 2, second half) | Stays in the story | C-7 left |
| 8 (the story's C-1 words) | This record's words govern | Unchanged |
| 9 (edit O-4) | Taken; the three older sentences of the design go to the documentation pass | Unchanged |

**Run for this round:** the build of the record on fresh copies of the three documents (`check`, `apply`, `applied`, `check` again, `closeout`, `close`, and the two failures of writing), and `check` read-only on the repository; "The output" has what they printed. **Not run and not read for this round:** nothing of the app; no document or code beyond the places named in the table; the reviewer's helper runs were not repeated as such.

## Third round (2026-12-26)

The second review pass gave FAIL on one clause ("Second pass" in the review at the end of this record, left as the reviewer wrote it): B-1, with one new Should (S-5) and two new Coulds (C-8, C-9). The orchestrator rules that the clause is struck and that no other sentence about a failed write takes its place. **The number of edits is as before (23, and 9 close-out edits); the texts of G-12, O-2 and Z-3 changed, so the blobs of CNTR-MODERNIZATION-004 and DES-MODERNIZATION-005 changed, after `apply` and after `close`; those of CNTR-MODERNIZATION-005 are those of the second round.** Two rows of the close-out table changed (Z-1 and Z-3) and one search was added, and with them two printed `condition` lines.

| Finding | What was done |
|---------|---------------|
| B-1 (G-12, limit (4): "the same if the write of the note fails, because the code does not ask that write's answer") | **Struck.** The author had taken the clause in the second round from the review's C-5 and called it reasoned, without a reading of what a failed write leaves behind. The reviewer's reading of the platform's settings store (API levels 34 and 36.1; the reviewer's, not read by the author) is that the value stays in memory, so that a process which lives on posts nothing more. Limit (4) has two exceptions again: "(4) "Once per stretch" has two exceptions, both reasoned from the order of the code's statements and run by nobody. A process that ends between the post and the note posts once more at the next attempt that gives up. The owner sees such a second post as a second notification if the first is no longer shown by then (swiped away, tapped, or gone with a restart of the phone); one that is still shown is replaced under its id. And an attempt that has read the stretch can post although Reset has just forgotten it. Neither loses a notification." What followed the third exception follows back: "the two exceptions" in (3) of the bullet; the list "Shown by no test" of Z-3 ("a process that ends between two writes, and with it limits (4) and (11)"); the rows on "once" in "Against the plan's proposed texts" and in "The accepted limits"; the row for C-5 in "Second round", which now says that the clause was struck. **This record says nothing of a failed write of the note, in either direction** |
| C-8 (the design's list and Z-3's list differ by the failed write) | Cured with B-1: both name "a process that ends between two writes", and neither names a failed write |
| S-5 (nothing in the close-out table reads "set to alert once") | Taken. Search 18: `.setOnlyAlertOnce(true)` in `app/src/main/java/com/zegoggles/smssync/service/BackupFailureNotice.kt`, 1 line. **Read** in the plan's text of the class (its line 319: exactly that text, once in the class; the plan's file has it a second time, in the tool's text that writes the same line); not run. Named in "What shows it" for Z-1 and for Z-3 |
| C-9 (the tap is not in the lists of general knowledge) | Taken: "that a tap removes a notification that is set to go at a tap" stands in the list of general knowledge in "What this bullet rests on" (G-12), in the close-out's list (Z-3), in the design row's list (O-2) and in "Not verified", item 5 |

**Run for this round:** the build of the record on fresh copies of the three documents (`check`, `apply`, `applied`, `check` again, `closeout`, `close`, and the two failures of writing), and `check` read-only on the repository; "The output" has what they printed. **Not run and not read for this round:** nothing of the app; the platform's source that the reviewer cites; no document or code beyond the plan's line named above.

---

## Finding

### Description

Today an automatic backup that fails tells the owner nothing. `doWork()` returns its result to WorkManager and nothing in the app looks at it (**read**: `BW:126-174`; the story's facts F-1 and F-2); the screen follows only a backup that it started (CNTR-MODERNIZATION-004 v8, "Known gap"). The product owner decided that the owner is told by one notification when automatic backups have failed for about a day (PO-V), counted from the first failure and posted when an automatic backup gives up again, once per stretch (PO-Y), and that nothing else is shown (PO-K).

Story U-089 builds that. Its plan passed with ruling 231; **no code of it exists, and no test of the app has run it.** Three approved documents will then say less than the code does, or say something untrue:

| Document | What becomes untrue or incomplete |
|----------|-----------------------------------|
| CNTR-MODERNIZATION-004 v8 | Error Handling says nothing of telling the owner. "Known gap" says that the end of an automatic run "is not observed, so a refusal there tells the owner nothing; story U-089 is to change that". The bullet "A message the mail server refuses" leaves to story U-089 whether it reads the stored text, and its limit (8) says that nothing tells the owner. Rule 4b does not say that the switch-off forgets the stretch. "What the worker does when its job is cancelled" and Rule 9's "The owner's remedy" do not say that a cancelled or hanging run raises no notification |
| CNTR-MODERNIZATION-005 v1 | Error Handling calls it "an open decision, BUG-032, item 4" whether a failed backup that a broadcast started raises a notification. The story decides it by a working assumption: none (WA-4) |
| DES-MODERNIZATION-005 | Design Validation has no row for the new behaviour. Its sentence "where a user-visible notification is required it uses `setForeground` / `getForegroundInfo`" (`:137-138`) is incomplete: the new notification is posted directly (found by the full reading of the document; "Evidence") |

### Is this a change of meaning for the user?

Yes, and a decided one. The owner gets a notification that did not exist (PO-V, PO-Y). For a sender of the broadcast nothing changes. No operation of the scheduler port, no signature, no `BackupType`, no `SchedulerState` variant, no invariant, no result of a run and no work request changes (**the plan's reading**, its "Contract gate"; **read** for the result: the planned `doWork` returns the value that the old body gave, the plan's section 3.1).

Five things in it are not the product owner's decisions but working assumptions of the orchestrator, open to the owner (the story's WA-1 to WA-5); three questions of the plan are the owner's and unanswered (its SC-8, SC-10 and SC-11). Each stands in the contract's sentence that it decides, by name.

### Source of Truth

1. The product owner's decisions PO-V (decision appendix, Record 88), PO-Y (Record 90) and PO-K, as the story's bound decisions B-1 to B-3 quote them; B-4 (the security review of BUG-051); B-5 (ruling 195); B-6 (ruling 196).
2. The orchestrator's rulings 230 and 231, which bind this record: CNTR-MODERNIZATION-004 goes to version 9; CNTR-MODERNIZATION-005 and DES-MODERNIZATION-005 change in place; the plan's scope concerns SC-1 to SC-7 and SC-9 are ruled as the plan recommends; SC-8, SC-10 and SC-11 are the product owner's.
3. The planned code: the plan's sections 3 to 5. **Where a row of the plan's section 11 and the plan's own code differ, this record writes what the code supports** and lists the difference ("Against the plan's proposed texts").

### Evidence

- **Read in the code at `839f90fb`:** `BW:116-174` (`doWork`, the two ends because auto backup is off, the two catches), `:190-207` (`backUpAtItsTurn`, `attempt.begin`), `:828-887` (`BackupAttempt`); `Store:386-399` (`clearLastSyncData`); `App.java:94`, `:276-291`, `:350-354`, `:371-386`; `activity/fragments/MainSettings.java:74-97`; `activity/MainActivity.java:162`, `:507-524`; `preferences/Preferences.java:261-262` and a search for its one caller (none).
- **Read in the plan:** sections 2.1, 3 (in full), 4, 11, 12 and 13 in full; of section 5 the class `Notice` as section 3.2 gives it, the bench's function heads and comments, and every test's calls and asserting lines; of section 6 the table of tests, the table of asserting lines and the cases without a test; of section 7 the end step I6 and "Coverage"; sections 8 and 10.
- **The three design documents in full:** CNTR-MODERNIZATION-005 was read in full by this record's author. CNTR-MODERNIZATION-004, DES-MODERNIZATION-005 and CNTR-MODERNIZATION-006 were read in full, for this record, by a second reader (an agent with no part in the plan), who was given what the story builds and the places already edited, and reported every other sentence that the change would make untrue or incomplete, with its line. The author read each reported place in the document and decided: one became edit O-4; the others are in "A reading of the contracts as amended", item 6, and Scope Concerns 6 and 9. Of those three the author read the parts named under "Not verified", item 9.
- **No code of the story was compiled or run for this record,** and no test. What the plan compiled and ran is in its section 13: the code, the tests and each of 40 injected trees were compiled outside the app; a model of the rule and of the tests was run; no test of the app.

---

## Triage

- **Type:** DCR. **Root:** the design layer (two contracts, one design); the requirement layer has no requirement for this notification (the story says so; **read**: a search of `sdlc/artifacts/requirements` for "notif" finds the progress notifications, the permission and its lint, and sentences that keep notification behaviour through other changes; none forbids a further notification).
- **Layers Affected:** 1 (design), in 3 documents.
- **Severity Justification:** Medium. Without the edits the contracts would say, after the story, that nothing tells the owner of a failing automatic backup, and would leave open a question that the code answers. Nothing is lost or exposed by the gap itself.

---

## Impact Analysis

### Layer Impact Matrix

| Layer | Affected | What |
|-------|----------|------|
| Requirements | No | No requirement covers a notification about failed backups. REQ-MODERNIZATION-001 asks for the permission, its request and a lint report without `MissingPermission` for notification posting (its AC-24 to AC-27; **read**). The plan's post is the app's first direct post; whether lint is content is ruled to be run by the orchestrator after the build (ruling 231 (8)). No requirement is edited |
| Design: contracts | Yes | CNTR-MODERNIZATION-004 to v9 (17 edits); CNTR-MODERNIZATION-005 in place (2 edits) |
| Design: documents | Yes | DES-MODERNIZATION-005 in place (4 edits) |
| Code, tests | No | Story U-089 |
| Stories | No | The story is not edited by this record; hand-overs are listed under "Cascade Analysis" |

### The version steps

- **CNTR-MODERNIZATION-004: v8 to v9** (ruling 230 (4)). Non-breaking for consumers: no operation, signature, `BackupType`, `SchedulerState` variant or invariant changes. The new behaviour is on the worker's side of the boundary.
- **CNTR-MODERNIZATION-005: stays v1,** amended in place (ruling 230 (4)). Nothing a sender can observe changes.
- **DES-MODERNIZATION-005:** a design; amended in place (ruling 231 (10)).
- **CNTR-MODERNIZATION-006: not edited.** Its sentence "Automatic backups are not shown" (`:187-190`) is about the state that the screen observes, and stays true: a notification is no state of the screen (the story, "Integration Contract References"). Its pointer at `:365-366`, "An automatic backup's refusal has no state here ("Automatic backups are not shown" stands; story U-089)", stays true as well. Whether that pointer should name the notification is Scope Concern 6.

### Who reads the contracts

The developer of story U-089, its reviewers and QA (IC-5: "the contracts say what the code does"); story U-073, which raises the libraries under the place; the later story on the screen (PO-P), which can show the stretch on the main screen; the owner of BUG-032, BUG-051 and BUG-061.

---

## Proposed Change

### How the edits are written

- Each edit has an id, the document's key in brackets, its line at `839f90fb` as a help, the old text and the new text. **Apply by the text, not by the line.**
- The last line end of a block, before the closing fence, is not part of the text. Many texts begin or end inside a line.
- An insertion spans its place, so that the old text is gone afterwards. **Exceptions: G-17, O-3 and O-4** only add (the last bullet and the last paragraph of a file; a bracket behind a sentence that stays); their old text stays, once.
- The edits do not overlap, and their order does not matter; the script tries both directions. `id`, `status` and `artifact_type` of every document stay.
- A document keeps its own line endings; an inserted line gets the ending of its place. In this working copy the three documents have CRLF throughout. Git stores the LF form.
- The new lines of E-2 and O-4 are wrapped at about 96 columns, as the lines around them.

| File key | Path |
|----------|------|
| `CNTR-004` | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` |
| `CNTR-005` | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-005-backup-broadcast.md` |
| `DES-005` | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-005-workmanager-scheduler-design.md` |

### How the code that is not built yet is marked

As CR-025 did it. CNTR-MODERNIZATION-004 gets **one note of open code before its changelog** (item K-8 of its list), which says how the code differs until story U-089 is done and names every place it affects; the last item of the new changelog entry points to it. The new bullet ends with a part "What this bullet rests on, until story U-089 is done", which the close-out replaces by "What was shown". In the two other documents the mark stands in the sentence itself (E-2, O-2, O-3, O-4). Item K-8 also says that the tests which the new version line and changelog call a gate are planned and do not exist yet. The script counts the marks: none in the three documents at the start; 5, 1 and 4 after the edits (CNTR-MODERNIZATION-004, CNTR-MODERNIZATION-005, DES-MODERNIZATION-005); none after the close-out.

### Against the plan's proposed texts

The plan's section 11 proposes a new truth for each place and then checks seven of its own phrases against its code. This record took each row to the planned code again. **Where the words below are not the plan's, the reason is given; "taken" means taken in substance, in this record's wording.**

| Plan's row | Edit | What this record did with it |
|------------|------|------------------------------|
| C-1, the rule | G-12 | Taken, with five things made exact. (a) *"A backup is complete when its last pass ended without a refusal and without another failure"*: the code asks first whether the attempt did a backup (`BackupAttempt.successful` is `didBackup && !failedOtherwise && refused.isEmpty()`, **read** at `BW:863`), so the bullet says "did a backup and …", names "nothing to back up" as complete and names the one run whose second pass succeeded after a first-pass refusal (ruling 230 (1)). (b) *"when an attempt … returns a retry or a failure"*: the planned `count` asks `attempt.didBackup`, so a failure before `attempt.begin` (`BW:205`) is not counted. For an automatic backup only an unexpected exception could be one (**read**: between the head of `doWork` and `begin` an automatic run reads the setting, waits for its turn and reads the setting again). The bullet says "that began its work" and names the case. (c) *"A stored time that lies in the future becomes the current time"*: only a failure does that (`failed`), and the note stays, so the day begins anew and, if the stretch had its notification, none comes again in it. The bullet says "at the next failure; the note stays as it is, and the day begins anew". (d) *"The worker returns the result it had"*: said with the plan's own condition (a `RuntimeException` is caught; an `Error` is not). (e) *"while auto backup is on"*: said with the moment at which the setting is read (when the attempt ends) |
| C-1, "once" | G-12, (3) and limit (4) | The plan's own check: not true without a condition. The bullet says "posts the notification and then notes that it has. While the note is stored it posts no other", and limit (4) names the two exceptions (a process that ends between the post and the note; Reset between an attempt's read and its post), both **reasoned** |
| C-1a, what is stored | G-12, "What is stored"; (2); limit (4) | The five keys by name: taken. *"each write of an attempt is one commit"*: the bullet says it of the stretch's time only ("one write that is finished before the attempt returns"), which is the one write a planned test asserts (C11: one `commit()` of that key and no `apply()`). That the note and the kinds' times are written by `commit()` too is **read** in the planned `Store` and asserted by no test; it is left to the code |
| C-1b, the notification | G-12, "The notification" | Taken. *"private on a locked screen, with the title alone in its place"* is written as what the app asks of the platform (the plan's own check). Added from the plan's section 3.4: the kinds' order, the date's form, the words "Last complete backup:", and that the whole text is also set as the big text (the story's AC-4 (a)); what an opened notification then shows is the platform's. Two things of the planned form that the plan's row does not name are said too: "alert once" and the notification's time |
| C-1c, the limits | G-12, limits (1) to (12) | "The accepted limits, and where each stands" below |
| C-2, "Known gap" | G-14 | Taken. *"A failed `BROADCAST_INTENT` backup tells nobody"* carries its working assumption (WA-4) |
| C-3, Rule 4b | G-7, G-8 | Taken. The sentence on the disconnect says "with the watermarks" (**read**: `MainSettings.java:80-85` calls `clearLastSyncData()`) |
| C-4, CNTR-005 | E-2 | Taken into the bracket. **The sentence before the bracket is not changed** ("any failure of the enqueued backup … is surfaced through the app's own notification/state channels"): the story's C-4 and the plan's row change the open decision, not that sentence. With WA-4 it is a target that the app does not meet for such a backup, and the bracket says so. Scope Concern 5 |
| C-5, the row | O-2 | The row is written from the planned tests' code, test by test. *"what was seen failing and under which fault; what nobody ran"* cannot be said before the build: the row says "planned", and the close-out and an addition at the close complete it |
| C-6, versions | G-1 to G-6, G-15 to G-17, E-1, O-1, O-3 | Taken |
| — (not a row of the plan) | O-4 | DES-MODERNIZATION-005 `:137-138` says how the worker shows a notification; the new one is not shown that way. A bracket behind the sentence, which stays. Scope Concern 9 |
| X-1 | G-10 | Taken; "held by BUG-061" stays where it stood |
| X-2, limit (8) | G-11 | **Not the plan's words.** *"Of a refusal in a run that the screen did not start the owner learns, after a day, only that automatic backups are failing"* is untrue of a backup that a broadcast started, which is such a run and is not counted (the planned `count`: `automatic` names two types; C28). The limit says it for automatic backups, and says "nothing" for a backup that a broadcast started |
| X-3 | G-13 | Taken; "a success no more than a failure" added (ruling 231 (2)) |
| X-4 | G-9 | Taken |
| X-5 | G-16 | Taken; the story's IC-3 named (the port's file is under `scheduler/`, **read**) |

**Two things in the plan that are not about its section 11,** found while its tests were read, are Scope Concerns 1 and 2: the expected text of test C24 names a time that the bench does not produce, and the switch-off's `apply()` leaves a window that the plan's table of orders does not have.

### The working assumptions, and where a sentence rests on one

Ruling 230 (5): WA-1 to WA-5 stay working assumptions, and each place where one decides something is marked. **The decisions PO-V, PO-Y and PO-K are named as decisions** in G-12's head and at the three sentences of the rule that they decide.

| Assumption | Sentence that rests on it | Edit |
|------------|---------------------------|------|
| WA-1 (the text; what a locked screen is given; the channel with its sound) | The whole part "The notification" of the bullet, named in its head | G-12 |
| WA-2 (nothing is shown while notifications are not allowed) | The whole part "While the app may not post", named in its head | G-12 |
| WA-3 (the setting "Notifications" does not control it) | "The setting "Notifications" of the app's own settings is not asked …; it has no effect today" (**read**: `Preferences.isNotificationEnabled()` has no caller) | G-12 |
| WA-4 (a failed backup that another app started raises none and is not counted; a complete one ends a stretch) | "(1) A complete backup of any type … one that a broadcast started included"; "(4) … a failed backup that a broadcast started"; "A failed backup that a broadcast started tells nobody"; limit (8) of the refusal's bullet; CNTR-MODERNIZATION-005's bracket | G-12, G-14, G-11, E-2 |
| WA-5 (a complete backup of any type ends the stretch, a manual one too) | "(1) A complete backup of any type ends the stretch, a `MANUAL` one … included"; limit (12); CNTR-MODERNIZATION-005's bracket, for "a complete backup that a broadcast started" | G-12, E-2 |
| Story U-088's WA-4 (a known refusal gives up at its first attempt) | Limit (3), last sentence | G-12 |
| Story U-088's WA-3 (a backup that another app started is a quiet one) | No sentence of this record: what such a backup returns is CNTR-MODERNIZATION-004 v8's, and the count does not ask it | — |
| Ruling 231 (2) (a result returned while the job is cancelled counts for nothing, a success too): the orchestrator's ruling, not an assumption | "What counts", third sentence; G-13 | G-12, G-13 |

The design's row (O-2) and its note (O-3) name the same assumptions.

### The accepted limits, and where each stands

The story has ten stated limits, the plan four more (A to D). Each was held against the question whether a reader of the rule would otherwise expect more.

| Limit | Where it stands | Why |
|-------|-----------------|-----|
| Story 1 (backups that never start); plan A (attempts that Android stops, or that hang) | The bullet, limit (1); Rule 9, "The owner's remedy" (G-9) | "Failed for a day" reads as "not backed up for a day". A is new with BUG-049 (the story's addendum of 2026-12-25) and is not among the story's ten: ruling 230 (3) has it named |
| Story 2 (a backup that cannot read the phone's messages counts as complete); plan B | The bullet, limit (2), with B-5 and ruling 195 | The rule's word "complete" would otherwise be read as "everything is backed up" |
| Plan C (a day of failures of which none gives up) | The bullet, limit (3), marked as the product owner's and unanswered (SC-10) | PO-Y's own words produce it; an owner with the schedule "Never" would expect the notification |
| "Once per stretch": a process that ends between the post and the note; Reset at the wrong moment | The bullet, limit (4) | The plan's own check of "once" |
| Story 5 (a restart of the phone; a swipe) | The bullet, limit (5) | "Once" then means that an owner who misses it is not told again |
| Story 4 (a limit per backup) | The bullet, limit (6) | "Complete" again |
| Story 3 (a refused MMS of the same second) | The bullet, limit (7), by a pointer to the refusal's bullet | Short; the matter is stated there |
| Story 8 (Android's own backup carries the stretch to a new phone), and the channel's first moment there (the plan's section 3.5) | The bullet, limit (8) | A notification on the first day of a new phone would be unexpected |
| Story 9 (after the update every kind reads "not known") | The bullet, limit (9) | The text would otherwise be read as "never backed up" |
| Story 10 (the phone's clock) | The bullet, limit (10), and "The clock" | The 24 hours are wall time |
| This record's (the switch-off's later write) | The bullet, limit (11); Scope Concern 2 | **Reasoned by this record's author; not in the story or the plan** |
| WA-5's consequence (a manual backup every day) | The bullet, limit (12) | The story's own words for WA-5 |
| Story 6 (after Reset a shown notification stays) | The bullet, "Switching off, and Reset"; Rule 4b, limit (3) (G-8) | It is behaviour, said where Reset is said |
| Story 7 (a blocked channel) | Does not arise: the channel is asked (the plan's section 3.5; the bullet, "While the app may not post") | — |
| Plan D (the date of a kind is the time of the last attempt that went through it, which is also the attempt that posts) | The bullet, "The notification" (SC-8) and limit (2) | It is what the text says, not a limit of the count |
| **Left to the story and its plan, and not in a contract:** the times "when it comes, for each schedule" (the story's computed table); the plan's P-4 cases beyond limits (1) and (3) (a start that the system stopped brings the retry cap nearer; a run that waited is counted at its end); P-5 (kinds that the owner changes during a run); the option of the plan's section 3.8 (a rule that counts starts), which is the product owner's (SC-11) and is named in the changelog entry only | — | A contract says what the code does; these are derivations for a schedule or a moment, or a rule that is not built |

### CNTR-MODERNIZATION-004, edits G-1 to G-17

**G-1. [CNTR-004] `:20-21` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-025
id: CNTR-MODERNIZATION-004
~~~
New:
~~~text
  - CR-025
  - CR-026
id: CNTR-MODERNIZATION-004
~~~

**G-2. [CNTR-004] `:312` — Versioning, Current version (the plan's row C-6; ruling 230 (4))**
Old:
~~~text
- **Current version:** v8 (amended in place by CR-025, 2026-12-26).
~~~
New:
~~~text
- **Current version:** v9 (amended in place by CR-026, 2026-12-26). v9 is non-breaking for consumers: it changes no operation, no signature, no `BackupType` value, no `SchedulerState` variant and no invariant, so no consumer migration is required; no result of a run and no work request changes either. That the worker counts the failed attempts of automatic backups and posts one notification when they have failed for a day, and that the switch-off of auto backup forgets that count (Error Handling; Rule 4b), is new behaviour, gated by its tests (Changelog, v9, items 1 and 2). `status` remains `approved`.
- **Previous version:** v8 (amended in place by CR-025, 2026-12-26).
~~~

**G-3. [CNTR-004] `:313` — Versioning, the bullet of v7**
Old:
~~~text
- **Previous version:** v7 (amended in place by CR-023, 2026-12-25, and corrected
~~~
New:
~~~text
- **Version before that:** v7 (amended in place by CR-023, 2026-12-25, and corrected
~~~

**G-4. [CNTR-004] `:314` — Versioning, the bullet of v6**
Old:
~~~text
- **Version before that:** v6 (amended in place by CR-020, 2026-12-24).
~~~
New:
~~~text
- **The version before those:** v6 (amended in place by CR-020, 2026-12-24).
~~~

**G-5. [CNTR-004] `:315` — Versioning, the bullet of v5**
Old:
~~~text
- **The version before those:** v5 (amended in place by CR-018, 2026-12-22).
~~~
New:
~~~text
- **Before those again:** v5 (amended in place by CR-018, 2026-12-22).
~~~

**G-6. [CNTR-004] `:316-320` — The list of open code, and the changelog entry of v9**
Old:
~~~text
(Changelog, v4, item 2); no invariant's clause changes. `status` remains `approved`.

### Changelog

- **
~~~
New:
~~~text
(Changelog, v4, item 2); no invariant's clause changes. `status` remains `approved`.

> **Code not yet at v9 (CR-026).** v9 states the target. Until the work item named in an item is done, the code differs as the item says; the orchestrator deletes the item when that work item closes. The items K-1 to K-7 of the lists for v4 to v8 are done (stories U-076, U-077, U-081, U-083, U-086 and U-088; bug record BUG-049).
> - **K-8, until story U-089 is done:** the worker counts nothing and posts no notification about failed backups. An automatic backup that fails tells the owner nothing, however long it fails. Nothing is stored of a stretch of failures or of the last attempt that went through a kind; the switch-off of auto backup, Reset and the removal of the account forget nothing of the kind. Affected here: in Error Handling the bullet "One notification after a day of failed automatic backups", the sentence on that count in "What the worker does when its job is cancelled", the changed sentences of "Known gap", and in the bullet "A message the mail server refuses" the words on story U-089 in "The result" and in limit (8); in Rule 4b the sentences on the stretch; in Rule 9 the words on the notification in "The owner's remedy". The tests that gate items 1 and 2 of the changelog entry of v9 are planned with story U-089 and do not exist until it is done.

### Changelog

- **v9 — 2026-12-26 (CR-026; story U-089; the product owner's decisions PO-V of 2026-12-24, decision appendix Record 88, PO-Y of the same day, Record 90, and PO-K, the appendix's row on the progress notification for automatic backups; the orchestrator's rulings 195, 196, 230 and 231).** Non-breaking for consumers: no operation, signature, `BackupType` value, `SchedulerState` variant or invariant changes, and no result of a run and no work request. 1. **One notification after a day of failed automatic backups (Error Handling, a new bullet).** The worker looks at every attempt that returns a result while its job is active. A failed attempt of an `INCOMING` or `REGULAR` backup begins a stretch while auto backup is on; a complete backup of any type ends it; when such an attempt gives up and the stretch is 24 hours old or more, the worker posts one notification and notes that. The bullet says what counts and what does not, what the notification holds, what happens while the app may not post, what is stored, and twelve accepted limits. The changed behaviour is intended and is gated by the tests of the row "One notification after a day of failed automatic backups" in DES-MODERNIZATION-005 §Design Validation. 2. **Rule 4b:** when the settings event is handled while auto backup is off, the stretch is forgotten and the notification removed. 3. **Known gap,** and two places of the bullet "A message the mail server refuses": the end of an automatic run is counted by the worker and still not observed by the screen; the notification says nothing of a refusal's reason and reads nothing of the server. 4. A result that is returned while the run's job is cancelled is not counted (Error Handling; ruling 231 (2)); a run that hangs or waits raises no notification (Rule 9). 5. Sentences of items 1 and 3 rest on the working assumptions WA-1 to WA-5 of story U-089 and on WA-4 of story U-088, which the product owner has not answered; each says so. Three questions of the story's plan are the product owner's and unanswered (the text at a refusal; a day of failures of which no attempt gives up; a rule that counts starts instead of failures); the bullet names the first two at their places. 6. Frontmatter: `CR-026` in `change_records`. 7. The code reaches items 1 to 4 with story U-089; until then the list of open code above says how it differs.
- **
~~~

**G-7. [CNTR-004] `:349` — Rule 4b: the switch-off forgets the stretch (the plan's row C-3)**
Old:
~~~text
The operation is then `cancelWaitingAutomatic()`. Starting the process
~~~
New:
~~~text
The operation is then `cancelWaitingAutomatic()`. `App` then also forgets the stretch of failed automatic backups and removes its notification; a settings event that is handled while auto backup is on forgets nothing (v9, CR-026; story U-089; Error Handling, "One notification after a day of failed automatic backups"). Starting the process
~~~

**G-8. [CNTR-004] `:349` — Rule 4b, known limit (3): disconnecting the account (the plan's row C-3)**
Old:
~~~text
and each start ends at once (BUG-033). (v5, CR-018;
~~~
New:
~~~text
and each start ends at once (BUG-033). The disconnect forgets the stretch of failed automatic backups by itself, with the watermarks, and a notification that is shown stays (v9, CR-026; story U-089). (v5, CR-018;
~~~

**G-9. [CNTR-004] `:354` — Rule 9, "The owner's remedy": a run that waits or hangs raises no notification (the plan's row X-4)**
Old:
~~~text
Nothing in the app does it, and an automatic backup that waits tells nobody.
~~~
New:
~~~text
Nothing in the app does it, and an automatic backup that waits or hangs tells nobody: the notification of story U-089 does not come for it either, because a run that returns no result is not counted (v9, CR-026; Error Handling, "One notification after a day of failed automatic backups", limit (1)).
~~~

**G-10. [CNTR-004] `:359` — Error Handling, "A message the mail server refuses", "The result": story U-089 does not read the stored text (the plan's row X-1)**
Old:
~~~text
(held by BUG-061; story U-089 decides whether it reads the text there).
~~~
New:
~~~text
(held by BUG-061; story U-089 does not read it there: its notification holds nothing of the server; v9, CR-026).
~~~

**G-11. [CNTR-004] `:359` — the same bullet, limit (8) (the plan's row X-2)**
Old:
~~~text
(8) Nothing tells the owner of a refusal in a run that the screen did not start ("Known gap" below; story U-089).
~~~
New:
~~~text
(8) Of a refusal in an automatic backup the owner learns, after a day of failed automatic backups, only that they are failing, and of a refusal in a backup that a broadcast started nothing (working assumption WA-4 of story U-089, open to the product owner) (v9, CR-026; story U-089; the bullet "One notification after a day of failed automatic backups" and "Known gap" below).
~~~

**G-12. [CNTR-004] `:359-360` — Error Handling: a new bullet, "One notification after a day of failed automatic backups" (the plan's rows C-1, C-1a, C-1b and C-1c)**
Old:
~~~text
and a second one right after it found nothing to back up.
- **No silent swallowing across the port
~~~
New:
~~~text
and a second one right after it found nothing to back up.
- **One notification after a day of failed automatic backups (v9, CR-026; story U-089; the product owner's decisions PO-V, PO-Y and PO-K; rulings 195, 196, 230 and 231).** In this bullet an attempt is one execution of `doWork()`, and it gives up when it returns `Result.failure()`. An automatic backup is one of the type `INCOMING` or `REGULAR`. A backup is complete when the worker's own record of the attempt says that it did a backup and that its last pass ended without a refusal and without another failure: "nothing to back up" is complete, and so is the one run of the bullet above whose second pass succeeded after a first pass that had noted a refusal; a Skip and a run that ends because auto backup is off did no backup. A stretch is the time from the first failed attempt to the next complete backup. **What counts.** The worker looks at each attempt once, when `doWork()` has its result and before it returns it, outside the turn of Rule 9, and only while the run's job is active. An attempt that ends by throwing, as a cancelled one does, and a result that is returned while the job is cancelled, a success too, count for nothing: WorkManager does not apply such a result (ruling 231 (2)). Of the result the worker asks one thing, whether it is a retry (ruling 231 (1)); everything else it takes from its own record of the attempt and from the clock. (1) A complete backup of any type ends the stretch, a `MANUAL` one and one that a broadcast started included (working assumptions WA-5 and WA-4 of story U-089, open to the product owner): the stored time and the note are removed in one write, and the notification is removed, whether a stretch was stored or not. (2) An attempt of an automatic backup that began its work and is not complete is a failure, if auto backup is on when the attempt ends; the setting is read then, not when the attempt started or failed. Every reason counts: a refusal, new or known, a connection error, a refused login, a missing permission, an unexpected exception. If no stretch is stored, the failure begins one: the worker stores the time, with one write that is finished before the attempt returns (PO-Y: from the first failure). A failure before the attempt has begun its work is not counted; for an automatic backup only an unexpected exception could be one (read in the worker as it is today). (3) If such a failure gives up, the stretch began 24 hours ago or earlier and it is not noted as posted, the worker posts the notification, if the app may post (below), and then notes that it has (PO-V; PO-Y: when an automatic backup gives up again). While the note is stored it posts no other, also after the owner has swiped the notification away (PO-Y: once per stretch; the two exceptions are limit (4)). An attempt that asks for a retry posts nothing, however old the stretch is. (4) These count for nothing, neither as a failure nor as an end: a failed `MANUAL` backup, a refused one included; a failed backup that a broadcast started (WA-4 of story U-089; ruling 196); a Skip, done or failed; a run that ends because auto backup is off (Rule 4b); an automatic attempt that fails while auto backup is off; a restore. An attempt with a refusal ends no stretch, although its other kinds were backed up. The two automatic types share one stretch. **The clock.** The time is the phone's clock (the system's time of day in milliseconds), read once when the attempt has its result. The 24 hours are a constant of the code; no setting and no build type changes them. A stored time that lies in the future (for instance because the clock was set back behind the first failure) becomes the current time at the next failure; the note stays as it is, and the day begins anew, so that a stretch which has had its notification gets no other. **Switching off, and Reset.** When `App` handles the settings event while auto backup is off (Rule 4b), the stretch is forgotten and the notification removed. The kinds' times stay. Reset and the removal of the account forget the stretch and the kinds' times, and leave a notification that is shown. **The notification (its text, what it gives a locked screen and its channel are working assumption WA-1 of story U-089, open to the product owner).** It has the id 3 and the app's one channel, whose importance is the default one, with its sound; it is not ongoing, it is set to alert once, and it carries the time of the attempt that posts it. Its title is "Automatic backups are failing". Its text names each kind that is switched on when the notification is written, in the order SMS, MMS, call log, with a time (the phone's medium date and short time) or "not known", behind the words "Last complete backup:", and then says what to do ("Open the app and tap Backup to try it."); with no kind switched on it is that last sentence alone. The whole text is also set as the notification's big text, which the platform shows when the notification is opened (general knowledge; seen by nobody). A kind's time is the time of the last attempt, of any type of backup, that went through the kind and either was complete or gave up on nothing but refusals ("gone through" as the bullet above has it: in a pass that ended without another failure). An attempt that will be retried, one that another failure ended and one whose job is cancelled date no kind. The attempt that posts has just dated the kinds it went through, so that beside a kind that is held back the other kinds show the time of that very attempt (the plan's scope concern SC-8: the product owner's, unanswered). The text holds nothing of the server, of a folder, of the account or of a message, and no reason: the refused kinds and the server's filtered text are not read. The app asks the platform for private visibility, with a public version that has the title and the icon alone; what a locked screen then shows is the platform's and its settings' (general knowledge; seen by nobody). Its content intent is a fixed, immutable intent of the app for the main screen, without an action and without extras, and the notification is set to go at a tap. **While the app may not post (working assumption WA-2 of story U-089, open to the product owner: nothing is shown anywhere then).** Right before the post the worker asks the platform two things: whether the app's notifications are enabled, and whether the app's channel is blocked. A channel that the platform does not know counts as not blocked; before Android 8 it knows none. From Android 13 on the first is also "no" while the permission to post is refused (the platform's documented behaviour: general knowledge, read in no class file). If the first answer is "no" or the second "yes", the worker logs one warning, posts nothing and notes nothing, so that the next automatic attempt that gives up asks again; the same if the platform refuses the post itself or the post fails otherwise: nothing is noted then either. The setting "Notifications" of the app's own settings is not asked (working assumption WA-3 of story U-089, open to the product owner); it has no effect today. The app asks for the permission as before, on Android 13 and later whenever the main screen is created while it is missing; this adds no request. **The attempt's result.** The worker returns the result it had: the count reads no output data and changes none. A `RuntimeException` thrown in the count or in the post is logged as one warning and goes no further; an `Error` of the virtual machine would leave `doWork()` from there as from any other place. Automatic backups ask for no foreground service and show nothing else (PO-K). **What is stored.** Five keys in the app's settings file, beside the watermarks and the marks: `auto_backup_failing_since`, `auto_backup_failure_notified`, and `backup_gone_through_at_SMS`, `backup_gone_through_at_MMS` and `backup_gone_through_at_CALLLOG`. The times are in milliseconds; no key holds anything of a message, of the server or of the account. **Accepted limits, and what follows from the rule as it is written (rulings 195, 196, 230 (3) and 231; story U-089, "Stated limits"; the limits A to C of its plan).** (1) Only an attempt that returns a result is counted. Backups that never start are not reported (no network, "Require Wifi" without Wi-Fi, the schedule "Never" without new messages, Android holding the work back, the app force-stopped, the encryption gate), and neither are attempts that Android stops before they end or that hang in a call that nothing ends (Rule 9, its accepted limits): the count never begins and no notification comes; what the owner can still see is that "Last item backed up" on the main screen does not move. (2) A backup that cannot read the phone's SMS, MMS or call log, or that is handed fewer SMS than were announced (story U-085's finding, in the addendum of story U-089), takes nothing of that kind and ends as a success. It counts as complete: it ends a stretch, removes the notification and dates the kind (bound decision B-5 of story U-089; ruling 195). If that happened at every backup, nothing would be backed up and no notification would come. (3) The notification is posted by an attempt that gives up. A day of failures of which no attempt gives up is not reported: with the regular schedule "Never", a connection error and new messages every few minutes, each `INCOMING` backup is replaced (INV-1) before its retries are used up (derived; the plan's limit C and its scope concern SC-10: the product owner's, unanswered). A refusal that is already known gives up at attempt 0 and is not affected; that rests on working assumption WA-4 of story U-088. (4) "Once per stretch" has two exceptions, both reasoned from the order of the code's statements and run by nobody. A process that ends between the post and the note posts once more at the next attempt that gives up. The owner sees such a second post as a second notification if the first is no longer shown by then (swiped away, tapped, or gone with a restart of the phone); one that is still shown is replaced under its id. And an attempt that has read the stretch can post although Reset has just forgotten it. Neither loses a notification. (5) After a restart of the phone a notification that was shown is gone (general knowledge of the platform), and like one that was swiped away or tapped it is not posted again in the same stretch: the owner who misses it is not told again before a backup has been complete and a new day of failures has passed. (6) With a limit per backup set, a backup that returned success at the limit ends the stretch although more is waiting; a kind that it did not query keeps its older time. (7) A refused MMS that has the second of the MMS stored before it is not offered again (the bullet above, limit (7); BUG-052), so that the next backup counts as complete although that MMS is not stored. (8) The stored stretch travels with Android's own backup of the app's settings to a new phone, where the first attempt that gives up could be reported at once. In the app's very first process there, a post that falls before the channel exists would be dropped by the system and noted as posted (reasoned; the plan's section 3.5). (9) After the update to the version with this rule every kind reads "not known" until an attempt that was complete, or that gave up on nothing but refusals, has gone through it; failures before the update are not counted. (10) If the phone's clock was wrong at the first failure, or is set forward, the notification can come at once; set back, but not behind the first failure, it comes later (reasoned from the comparison of the two times). (11) The switch-off forgets the stretch at once in the running process and writes that to the settings file a moment later. A process that ends in between keeps the old stretch in the file; if auto backup is switched on again, the first attempt that gives up could then be reported at once, or, where the old note was kept too, not at all before a backup has been complete (reasoned by the author of CR-026 from the planned code; run by nobody). (12) A complete `MANUAL` backup every day ends every stretch, so that the owner is not told that the automatic backups fail (WA-5 of story U-089). **What this bullet rests on, until story U-089 is done.** No test of the app has run it. It is read from the planned code of story U-089 (the plan's sections 3 to 5), which the planner compiled outside the app. The planner also ran a model of the rule and of the planned tests; the model is the same reading written a second time and does not run the worker. Read by the planner in class files: that two retries of WorkManager 2.9.1 are equal, and the two questions to the platform as androidx.core 1.9.0 asks them. General knowledge of the platform, read in no class file and seen on no device: what a locked screen shows, what an opened notification shows, that a tap removes a notification that is set to go at a tap, that a second post under the same id takes the place of the first, that a notification outlives the process and not a restart of the phone, that the channel's default importance has a sound, and what the first question answers while the permission is refused. The tests of story U-089 are planned, and what they are to show is derived, not run. Lint was not run on the post (REQ-MODERNIZATION-001, AC-27). The orchestrator replaces this part when story U-089 closes.
- **No silent swallowing across the port
~~~

**G-13. [CNTR-004] `:363` — Error Handling, "What the worker does when its job is cancelled": the count takes no such result (the plan's row X-3; ruling 231 (2))**
Old:
~~~text
A run that meets no further cancellation check may finish normally; WorkManager does not apply the `Result` of a stopped run. A `CancellationException` thrown
~~~
New:
~~~text
A run that meets no further cancellation check may finish normally; WorkManager does not apply the `Result` of a stopped run, and the count of failed automatic backups does not take it either, a success no more than a failure (v9, CR-026; story U-089; ruling 231 (2)). A `CancellationException` thrown
~~~

**G-14. [CNTR-004] `:365` — Error Handling, "Known gap": the worker counts, the screen does not observe (the plan's row C-2)**
Old:
~~~text
The end of any other run (`INCOMING`, `REGULAR`, `BROADCAST_INTENT`) is not observed, so a refusal there tells the owner nothing; story U-089 is to change that for automatic backups. No story owns the rest of this gap.
~~~
New:
~~~text
The end of any other run (`INCOMING`, `REGULAR`, `BROADCAST_INTENT`) is not observed by the screen. The worker itself counts the failed attempts of `INCOMING` and `REGULAR` backups and posts one notification after a day (v9, CR-026; story U-089; the bullet "One notification after a day of failed automatic backups"). The notification does not say why: of a refusal in such a run the owner learns the kind and the server's words only from a `MANUAL` backup. A failed backup that a broadcast started tells nobody (working assumption WA-4 of story U-089, open to the product owner). No story owns the rest of this gap.
~~~

**G-15. [CNTR-004] `:492` — Notes, Status bullet**
Old:
~~~text
- **Status:** approved (v8 amended in place by CR-025;
~~~
New:
~~~text
- **Status:** approved (v9 amended in place by CR-026; v8 amended in place by CR-025;
~~~

**G-16. [CNTR-004] `:493-494` — Notes, Port javadoc (the plan's row X-5)**
Old:
~~~text
and story U-088 does not edit that file (its IC-3).
- **Amended 2026-11-21 by CR-015 (v3):**
~~~
New:
~~~text
and story U-088 does not edit that file (its IC-3). v9 changes no operation, and story U-089 does not edit that file (its IC-3).
- **Amended 2026-11-21 by CR-015 (v3):**
~~~

**G-17. [CNTR-004] `:499` — Notes, a new last bullet (the old text stays)**
Old:
~~~text
See the Changelog, v8.
~~~
New:
~~~text
See the Changelog, v8.
- **Amended 2026-12-26 by CR-026 (v9):** the worker counts the failed attempts of automatic backups and posts one notification when they have failed for a day: from the first failure, when an automatic backup gives up again, once per stretch; a complete backup of any type ends the stretch; a result of a cancelled job, a failed manual backup, a failed backup that a broadcast started and a Skip count for nothing; nothing is posted while the app may not post (Error Handling). The switch-off of auto backup forgets the stretch (Rule 4b). Sentences rest on working assumptions of story U-089 that the product owner has not answered (WA-1 to WA-5); each says so. See the Changelog, v9.
~~~

### CNTR-MODERNIZATION-005, edits E-1 and E-2 (version 1 stays; ruling 230 (4))

**E-1. [CNTR-005] `:10-11` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-020
id: CNTR-MODERNIZATION-005
~~~
New:
~~~text
  - CR-020
  - CR-026
id: CNTR-MODERNIZATION-005
~~~

**E-2. [CNTR-005] `:217-220` — Error Handling, "Backup enqueue/execution failure": the bracket; no notification for such a failure (the plan's row C-4)**
Old:
~~~text
  completion*. (Not met today on the app's own side: nothing observes the end of a run that a
  broadcast started, so a failure shows only in the log and in WorkManager's record;
  CNTR-MODERNIZATION-004 v5, Known gap. Whether such a failure raises a notification is an open
  decision, BUG-032, item 4. Noted by CR-018; nothing a sender can observe changes.)
~~~
New:
~~~text
  completion*. (Not met on the app's own side: the screen does not observe the end of a run that
  a broadcast started, and the worker's count takes no failure of it, so a failure shows only in
  the log and in WorkManager's record;
  CNTR-MODERNIZATION-004, Known gap; noted by CR-018. Such a failure raises no notification
  (story U-089; working assumption WA-4 of that story, by ruling 196, open to the product
  owner): the app's one notification about failed backups counts `INCOMING` and `REGULAR`
  backups only (CNTR-MODERNIZATION-004 v9, Error Handling). A complete backup that a broadcast
  started ends a stretch of failed automatic backups there and removes that notification (the
  working assumptions WA-4 and WA-5 of story U-089).
  Not in the code until story U-089 is done: until then the app has neither that count nor that
  notification.
  Amended in place by CR-026; nothing a sender can observe changes.)
~~~

### DES-MODERNIZATION-005, edits O-1 to O-4 (in place; ruling 231 (10))

**O-1. [DES-005] `:22-24` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-025
type: ''
id: DES-MODERNIZATION-005
~~~
New:
~~~text
  - CR-025
  - CR-026
type: ''
id: DES-MODERNIZATION-005
~~~

**O-2. [DES-005] `:394-396` — Design Validation: a new row behind the row of story U-088 (the plan's row C-5)**
Old:
~~~text
a text beyond Latin-1, or one sent as UTF-8, as a server sends it. |

### Public broadcast contract — ADB test (AC-4)
~~~
New:
~~~text
a text beyond Latin-1, or one sent as UTF-8, as a server sends it. |
| **One notification after a day of failed automatic backups (CNTR-MODERNIZATION-004 v9, Error Handling and Rule 4b; CNTR-MODERNIZATION-005, Error Handling; CR-026)** | Planned with story U-089, which adds the tests and records which of them fail before the change; none of them exists until that story is done, and this row says what they are to show. Each attempt is the real `BackupWorker.doWork()`, started as WorkManager starts it, with its type and its attempt number, over provider doubles and a transport double, under Robolectric at API 29; every time comes from a clock that the test sets, and no test waits. A failure is a `REGULAR` attempt whose one SMS the server refuses, which asks for a retry at attempt 1 and gives up at attempt 4, unless the test is about another failure; a complete backup is an attempt at attempt 0 that the server takes. `BackupFailureCountTest` (36 tests). The rule: after a first failure, attempts that give up every two hours and at 23 hours 59 minutes show nothing; the notification is shown when an attempt gives up at exactly 24 hours, and at 26 hours; further attempts that give up at 27 and at 50 hours do not post it again, nor does one after the owner has swiped it away; a complete backup at 20 hours begins the day anew, and after a complete backup a second day of failures is shown again; an attempt at 20 hours that stores an MMS and a call and is refused for the SMS ends no stretch; a first failure five days after the last complete backup shows nothing; an attempt that asks for a retry at 25 hours shows nothing; the first failure's time is written by one `commit()` and no `apply()` before the attempt returns, and a second worker posts from it (no process is ended); a stored time in the future becomes the current time and nothing is shown, and the note of a posted notification stays; an `INCOMING` failure and a `REGULAR` attempt that gives up share one stretch; a failure of a run during which auto backup is switched off and the switch-off is handled is not counted, and the count starts at the next failure after it is on again (the test calls the function that `App` calls). What counts, one test each, at attempt 0: a new refusal of an `INCOMING` backup, and of a `REGULAR` backup a known refusal, a connection error, a refused login, a missing permission and an unexpected exception. What does not count: an attempt that ends as a cancellation; a failure, and a success, that an attempt whose job is cancelled still returns; a failure of an attempt that ends while auto backup is off; a `MANUAL` attempt that gives up on a connection error and a refused `MANUAL` backup; an attempt of a backup that a broadcast started that gives up on a refusal; a failed Skip. A complete backup of each of the four types ends the stretch and removes the notification; a Skip and a run that ends because auto backup is off do not; `clearLastSyncData()` forgets the stretch and leaves the notification. `BackupFailureNotificationTest` (18 tests): title and text with three kinds switched on, of which the refused one shows its older time and the two others the time of the attempt that posts; with a kind that has no time; with a kind that was switched off after its last backup; with no kind switched on. The kinds' times after a `MANUAL` attempt that gave up on a refused SMS, after a complete backup under a limit per backup that queried the SMS only, after an attempt that will be retried, and after a complete backup and then `clearLastSyncData()`. That the notification and its public version hold none of six texts of the message, the server's reply, the folder, the owner and the reason; what a lock screen that hides private content is given; the activity, the immutability, the missing action and extras of the tap's intent, and auto-cancel; id, channel and "not ongoing". With the app's notifications switched off, and with the channel blocked, the attempt returns its failure, nothing is posted, one warning is logged and the stretch is not noted; once notifications are allowed the next attempt that gives up posts (once more at API 35). A post that throws a `SecurityException`, and one that throws another exception, leave the attempt's result as it was, log one warning and note nothing. `FailureNoticeSwitchOffTest` (2 tests), with a scheduler double: the settings event forgets the stretch and removes the notification while auto backup is off, and keeps both while it is on. Five things here follow working assumptions of story U-089 that the product owner has not answered: the text, the form and the channel (WA-1), nothing while the app may not post (WA-2), a backup that a broadcast started (WA-4), a complete manual backup that ends the stretch (WA-5), and, by having no test and no code, the setting "Notifications" (WA-3); the known refusal that gives up at attempt 0 rests on WA-4 of story U-088. Not to be shown by any of them: a restore; a refused permission to post, which under Robolectric does not change the platform's answer; a process that ends between two writes; two attempts, or an attempt and a settings event or Reset, at the same time; an attempt that another failure ended, which dates no kind; a failure before an attempt has begun its work; a kind that is switched on or off during a run; the notification below API 26, where no channel exists; what a locked screen shows, what an opened notification shows, that a tap removes a notification that is set to go at a tap, the channel's sound and a restart of the phone; that the notification is set to alert once; the accepted limits of the contract's bullet; anything on a device before the story's check there. |

### Public broadcast contract — ADB test (AC-4)
~~~

**O-3. [DES-005] `:553` — Notes, a new last paragraph (the old text stays)**
Old:
~~~text
Story U-088 brought the code there; it is done. No operation of the scheduler port and no constraint or policy of this design changes by it.
~~~
New:
~~~text
Story U-088 brought the code there; it is done. No operation of the scheduler port and no constraint or policy of this design changes by it.

Amended 2026-12-26 by CR-026 (CNTR-MODERNIZATION-004 v9; CNTR-MODERNIZATION-005 amended in place): the worker counts the failed attempts of automatic backups and posts one notification when they have failed for a day; a complete backup of any type ends the count, and the switch-off of auto backup forgets it (a new validation row). That a complete manual backup and one that a broadcast started end the count, and that a failed backup that a broadcast started is not counted, rests on the working assumptions WA-5 and WA-4 of story U-089, which are open to the product owner. Story U-089 brings the code there; until it is done the note of open code in CNTR-MODERNIZATION-004 says how the code differs. No operation of the scheduler port and no constraint or policy of this design changes by it.
~~~

**O-4. [DES-005] `:137-138` — Technology mapping: the one notification that is not a run's foreground request (found by the full reading; not in the plan's section 11; the old text stays)**
Old:
~~~text
required it
uses `setForeground` / `getForegroundInfo`.
~~~
New:
~~~text
required it
uses `setForeground` / `getForegroundInfo`. (One notification is not a run's and is not posted that
way: after a day of failed automatic backups the worker's side posts it directly, when an attempt
has ended; CNTR-MODERNIZATION-004 v9, Error Handling; CR-026.
Not in the code until story U-089 is done.)
~~~

---

## Close-out edits for the close of story U-089

Applied by the orchestrator after the story's last code commit (`<end>`), all together, with the script's mode `close`. `<start>` is the commit the story's build starts from. They need no version step.

**These texts are written before the build.** They say what the story's tests are to show, by the code of the planned tests (the plan's section 5) and the plan's section 6, and nothing of what was seen failing: that is known only from the build's log. They are true only if the build ends as planned; the table gives for each edit what must be true and what shows it, and the script prints that line for each edit. **If something in the table does not hold, no close-out edit is applied:** the orchestrator does not run `close`, and the difference goes to an addition to this record, which corrects the texts of the first part as well; story U-089 is not set to done before that. The notes of open code say "until story U-089 is done", and they keep the contracts true only as long as that holds.

**An addition at the close is expected in any case** (as CR-025 had one): it holds each close-out text against the build's log, the reviews and the device record, and adds, for the row of DES-MODERNIZATION-005 and for "What was shown", which asserting lines were the first to fail in a run and which have only passed. The plan says that each of its 55 asserting lines is the first failing line of at least one run (its section 6; **derived, not run**); until the log shows it, no text of this record says "seen failing".

**The searches are those the plan's end step saves** (its step I6, in the story's `evidence/I6-cr.txt`, on the working tree; the counts of 1 to 15 are the plan's, **run** by the planner on a scratch clone with the complete change; 16 to 18 are this record's, and their counts are read, not run). The orchestrator repeats them on the committed state with `git grep -nF '<text>' <end> -- <path>`:

| # | Text | Path | Lines |
|---|------|------|-------|
| 1 | `BackupFailureNotice(` | `app/src/main` | 3 (the class, the worker, `App`) |
| 2 | `.attemptEnded(` | `app/src/main` | 1 |
| 3 | `autoBackupSwitchedOff(` | `app/src/main` | 2 |
| 4 | `resultOf(` | `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` | 2 |
| 5 | `result == Result.retry()` | `app/src/main` | 1 |
| 6 | `currentCoroutineContext().isActive` | `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` | 1 |
| 7 | `.notify(` | `app/src/main` | 1 |
| 8 | `NOTIFICATION_ID = 3` | `app/src/main` | 1 |
| 9 | `"auto_backup_failing_since"` | `app/src/main` | 1 |
| 10 | `"auto_backup_failure_notified"` | `app/src/main` | 1 |
| 11 | `"backup_gone_through_at_"` | `app/src/main` | 1 |
| 12 | `notification_auto_backup_failing_` | `app/src/main/res` | 4 |
| 13 | `R.string.notification_auto_backup_failing_` | `app/src/main/java` | 4 |
| 14 | `currentTimeMillis` | `app/src/main` | 4 |
| 15 | `isBackground()` | `app/src/main/java/com/zegoggles/smssync/service/BackupFailureNotice.kt` | 1 (its comment) |
| 16 | `isNotificationEnabled` | `app/src/main` | 1 (its definition, as at `839f90fb`: **run** there) |
| 17 | `fun broadcastFailure_isNotCounted` and `fun completeBroadcastBackup_endsTheStretch_andRemovesTheNotification` | `app/src/test` | 1 each |
| 18 | `.setOnlyAlertOnce(true)` | `app/src/main/java/com/zegoggles/smssync/service/BackupFailureNotice.kt` | 1 (**read** in the plan's text of the class, its line 319; no planned test reads the flag) |

- **"Other languages":** `git grep -lF 'notification_auto_backup_failing_' <end> -- 'app/src/main/res/values-*'` prints nothing.
- **"Not touched":** `git diff --numstat <start> <end>` for `sdlc/artifacts/design`, `sdlc/artifacts/requirements`, `k9mail-vendored`, `gradle`, `settings.gradle`, `build.gradle`, `app/build.gradle`, `app/src/main/AndroidManifest.xml`, and under `app/src/main/java/com/zegoggles/smssync/` for `service/RestoreWorker.kt`, `service/WorkerRetry.kt`, `service/BackupTurn.kt`, `service/WorkerCancellation.kt`, `service/BackupItemsFetcher.java`, `activity/MainViewModel.kt`, `activity/StatusPreference.java`, `mail/transport` and `scheduler` prints nothing; no existing test file is changed. (The documents under `sdlc/artifacts/design` change by this record before `<start>` and by its close-out after `<end>`, not between the two.)
- **Count A:** `git grep -c "@Test" <end> -- <file>` for a test file under `app/src/test/java/com/zegoggles/smssync/`: `service/BackupFailureCountTest.kt` 36, `service/BackupFailureNotificationTest.kt` 18, `FailureNoticeSwitchOffTest.kt` 2.
- **The end gate:** the story's gate, with 0 failed tests; 1220 tests (1164 and the 56 new ones), 2 skipped; the tool's line `RESULT run=FINAL cases=56 expected-failures=0 matches`.
- **The log:** the story's `mutation-log.md` has one line with `matches` for each of the 40 injections, and the implementation log has the three lists of the plan's section 8.
- **Lint:** the orchestrator's one run of `:app:lintDebug` after the end gate (ruling 231 (8)) reports nothing for `BackupFailureNotice.kt`.
- **The device record** says what was seen of the count in the log, and that the notification was not seen on a device.

If a line of the code is written in another form than the plan has it, a search is adapted; the criteria decide, not the letters.

| Edit | What must be true | What shows it |
|------|-------------------|---------------|
| **Z-1** | The code does what the bullet "One notification after a day of failed automatic backups", the sentences of Rule 4b and Rule 9, the sentence on the count in "What the worker does when its job is cancelled", the changed "Known gap" and the two places of the refusal's bullet say. One place in `doWork` hands every returned result of an active job to the count; one post; five keys; the 24 hours a constant; the restore, the retry rule, the turn, the fetch, the screen, the mail transport and the scheduler unchanged | Searches 1 to 11, 14 to 16 and 18 print the lines of the table; "not touched" prints nothing; the end gate has 0 failed tests. **A second line for search 2 or search 7, or a line under "not touched", stops the close-out:** the bullet's "once", "one post" and "a restore does not count" are then no longer read |
| **Z-2** | As Z-1 | As Z-1 |
| **Z-3** | The 56 tests exist under their planned names, in three classes, and passed in the end gate. Each sentence of "In short" is asserted by the test that the table "What each sentence of the close-out rests on" names; nothing in the list "Shown by no test" has got a test or was seen. Lint reports nothing for the post. The notification was not seen on a device | Count A prints 36, 18 and 2; search 18 prints 1 line, for "set to alert once (read in the code)"; the end gate has 1220 tests and 0 failed; the tool's line for the final run says `matches`; the log's list of added tests has the 56 names of the plan's section 6; "Lint" and "The device record" above. **A test of the plan that was dropped, changed in what it asserts or added stops the close-out** (test C24's expected text is corrected by an amendment of the plan before the build: Scope Concern 1, ruling 232 (1); that correction alone is no stop) |
| **Z-4** | A failed backup that a broadcast started is not counted, and a complete one ends the stretch | Search 17 prints 1 line for each name; the end gate has 0 failed tests |
| **Z-5** | As Z-3, for the row's first sentence: the tests exist and passed, and the story's log records which failed before the change and under which fault | As Z-3; "The log" above |
| **Z-6** | As Z-3, for the row's list "Not shown by any of them" | As Z-3 |
| **Z-7** | The notification was not seen on a device, and the device record says what was seen of the count | "The device record" above. If the notification was seen on a device, this edit is replaced by an addition |
| **Z-8** | As Z-1 | As Z-1 |
| **Z-9** | The post is made directly by the worker's side, not by a foreground request | Search 7 prints 1 line, in `BackupFailureNotice.kt`; "not touched" prints nothing |

### What each sentence of the close-out rests on

Read in the code of the planned tests (the plan's section 5), not in its tables. "Attempt n" is the attempt number that the test gives the worker; a failure is a `REGULAR` attempt with a refused SMS unless a type is named. **Each test stops at its first failing asserting line;** a test with two asserting lines is named with both.

| Sentence of "What was shown" (Z-3) | Planned test, and what its asserting line compares |
|-------------------------------------|-----------------------------------------------------|
| nothing under a day; a first failure five days after a complete backup | C1: a retry at T, failures every two hours from 2 h to 22 h and at 23 h 59 min; none shown. C9: a complete backup at T−5 d, a failure at T; none shown |
| exactly 24 hours, and 26 hours | C2: a retry at T (attempt 1), a failure at T+24 h (attempt 4); the shown notification's title and time. C3: the same with a failure at 26 h |
| "not again" after further failures and after a swipe | C4: after the day, failures at 27 and 50 h; the one notification still has the time T+25 h. C5: all notifications removed by the test, a failure at 50 h; none shown |
| a second stretch | C7: the day, a complete backup at 30 h, a retry at 31 h, a failure at 57 h; shown with the time T+57 h. C6 (two lines): a complete backup at 20 h, a failure at 25 h; none shown, and the stretch stored as T+25 h, not noted |
| an attempt with a refusal | C8: MMS and call log switched on; at 20 h an attempt 1 that stores one MMS and one call and is refused for the SMS (a retry); a failure at 25 h; shown |
| a retry after a day | C10: retries at T and at T+25 h (attempt 1); none shown. Its last statement, a complete backup at 26 h, has no asserting line behind it |
| a stored time in the future | C12: a retry at T+48 h, then a failure at T; none shown, the stretch stored as T, not noted. C13: the day, a failure at T−10 h, a failure at T+16 h; the notification of T+25 h, the stretch stored as T−10 h, noted |
| the two automatic types in one stretch | C14: an `INCOMING` retry at T (attempt 1), a `REGULAR` failure at 25 h; shown |
| one `commit()`, and a second worker | C11 (two lines): the first worker gets settings that count writes; at its end one `commit()` that holds the stretch's key, and no `apply()`; then a second worker with the ordinary settings fails at 25 h; shown |
| each reason of a failure once | C16 (`INCOMING`, attempt 0, a new refusal: a retry), C17 (attempt 0, the SMS marked as refused before: a failure), C18 to C21 (attempt 0; the upload throws a connection error, a refused login, a `SecurityException`, another exception): the attempt's end and the stretch stored as T |
| what does not count | C22 (cancelled at the upload; ends as a cancellation), C23 (cancelled at the upload, which then throws a refused login; returns `failure(auth_failed)`), C25 (auto backup set off during the run, without the switch-off's function; a retry), C26 (`MANUAL`, attempt 4, a connection error), C27 (`MANUAL`, attempt 0, a refusal), C28 (`BROADCAST_INTENT`, attempt 4, a refusal), C29 (a Skip whose SMS query throws): the attempt's end, and no stretch stored. C15: auto backup set off and the switch-off's function called during an attempt 1, on again, a failure at seven days; none shown, the stretch stored as that time |
| a success that a cancelled attempt still returns | C24: the day, then an attempt 0 at 30 h that is cancelled at its one upload and returns success; the notification and the stretch as before. **Its expected text names the time T+24 h, and the bench's day posts at T+25 h: Scope Concern 1; the plan is amended (ruling 232 (1))** |
| a complete backup of each of the four types | C30 to C33: the day, then a complete backup (attempt 0) of the type at 30 h; none shown, no stretch, no note |
| a Skip, and a run that ends because auto backup is off | C34, C35: the day, then the run at 30 h; the notification, the stretch and the note as before. C35 also checks, as a fixture, that the transport was not called |
| Reset | C36 and the second line of N8 call `clearLastSyncData()` itself: the stretch and the times are gone, the notification is still shown. **That the screen's Reset and the removal of the account call that function is read** (`MainSettings.java:80-85`, `:93-97`), shown by no test of this story |
| the text | N1 to N4: title and text as one string, with each time of an attempt replaced by its name; the opened notification's text only where it differs |
| the kinds' times | N5 (a complete backup at T; a `MANUAL` attempt 0 at 2 h with a refused SMS: SMS T, MMS and call log T+2 h), N6 (a limit per backup of 1; a complete backup at 2 h: SMS T+2 h, the others T), N7 (a retry at 2 h: all T), N8 (two lines: SMS and MMS dated and the call log not, with the call log switched off; after `clearLastSyncData()` none) |
| nothing of the server, a folder, the account or a message | N9: six texts (the SMS's number and body, the server's refusal text, a folder name set in the settings, the fixture's owner, the reason's name) are looked for in every extra and the ticker of the notification and of its public version; none is found |
| a locked screen, the tap, the id and the channel | N10 (visibility, and the public version's title and text), N11 (two lines: the intent's activity, immutability, action and extras; the auto-cancel flag), N12 (the shown ids, the channel, "ongoing"). **No planned test reads "alert once"** (the bench's reader of the form gives the ids, the channel and "ongoing"). The notification's time is read by every test that compares what is shown |
| notifications switched off, a blocked channel, a post that throws | N13, N15: the attempt's end, none shown, the stretch not noted, one warning of "may not post". N14, and N18 at API 35: allowed again, a failure at 27 h; shown with that time. N16, N17: a notification manager double that throws; the attempt's end, the stretch not noted, one warning |
| the settings event | A1, A2: a stored stretch with its note and a notification under id 3; the event is emitted with auto backup off, or on, and the main looper run; the count of notifications, the stretch and the note |

### The close-out edits, Z-1 to Z-9

**Z-1. [CNTR-004] The list of open code (written by G-6)**
Old:
~~~text
> **Code not yet at v9 (CR-026).** v9 states the target. Until the work item named in an item is done, the code differs as the item says; the orchestrator deletes the item when that work item closes. The items K-1 to K-7 of the lists for v4 to v8 are done (stories U-076, U-077, U-081, U-083, U-086 and U-088; bug record BUG-049).
> - **K-8, until story U-089 is done:** the worker counts nothing and posts no notification about failed backups. An automatic backup that fails tells the owner nothing, however long it fails. Nothing is stored of a stretch of failures or of the last attempt that went through a kind; the switch-off of auto backup, Reset and the removal of the account forget nothing of the kind. Affected here: in Error Handling the bullet "One notification after a day of failed automatic backups", the sentence on that count in "What the worker does when its job is cancelled", the changed sentences of "Known gap", and in the bullet "A message the mail server refuses" the words on story U-089 in "The result" and in limit (8); in Rule 4b the sentences on the stretch; in Rule 9 the words on the notification in "The owner's remedy". The tests that gate items 1 and 2 of the changelog entry of v9 are planned with story U-089 and do not exist until it is done.

### Changelog
~~~
New:
~~~text
### Changelog
~~~

**Z-2. [CNTR-004] Changelog of v9, item 7 (written by G-6)**
Old:
~~~text
7. The code reaches items 1 to 4 with story U-089; until then the list of open code above says how it differs.
~~~
New:
~~~text
7. Story U-089 brought the code to items 1 to 4; its tests are those of the row that item 1 names.
~~~

**Z-3. [CNTR-004] The bullet "One notification after a day of failed automatic backups": what it rests on becomes what was shown (written by G-12)**
Old:
~~~text
**What this bullet rests on, until story U-089 is done.** No test of the app has run it. It is read from the planned code of story U-089 (the plan's sections 3 to 5), which the planner compiled outside the app. The planner also ran a model of the rule and of the planned tests; the model is the same reading written a second time and does not run the worker. Read by the planner in class files: that two retries of WorkManager 2.9.1 are equal, and the two questions to the platform as androidx.core 1.9.0 asks them. General knowledge of the platform, read in no class file and seen on no device: what a locked screen shows, what an opened notification shows, that a tap removes a notification that is set to go at a tap, that a second post under the same id takes the place of the first, that a notification outlives the process and not a restart of the phone, that the channel's default importance has a sound, and what the first question answers while the permission is refused. The tests of story U-089 are planned, and what they are to show is derived, not run. Lint was not run on the post (REQ-MODERNIZATION-001, AC-27). The orchestrator replaces this part when story U-089 closes.
~~~
New:
~~~text
**What was shown (story U-089).** By tests of the app, which passed in the end gate of the story's build (1220 tests, 0 failures, 2 skipped): `BackupFailureCountTest` (36 tests), `BackupFailureNotificationTest` (18) and `FailureNoticeSwitchOffTest` (2), under Robolectric. In the first two classes every attempt is the real `doWork()`, started with its type and its attempt number over provider doubles and a transport double, and every time comes from a clock that the test sets: no test waited, and no backup failed for a day. The row "One notification after a day of failed automatic backups" in DES-MODERNIZATION-005 §Design Validation says what each test does, with the types and the attempt numbers. In short, they assert: nothing under a day, and nothing at a first failure five days after a complete backup; the notification at exactly 24 hours and at 26 hours; "not again" after further failures and after a swipe; a second stretch; that an attempt with a refusal ends no stretch; nothing at a retry after a day; a stored time in the future; the two automatic types in one stretch; that the first failure's time is written by one `commit()` before the attempt returns, and that a second worker posts from it (no process was ended); each reason of a failure once; what does not count, with a failure and a success that an attempt whose job is cancelled still returns; that a complete backup of each of the four types ends the stretch and removes the notification, and that a Skip and a run that ends because auto backup is off do not; that `clearLastSyncData()` forgets the stretch and the kinds' times and leaves the notification (that Reset and the removal of the account call it is read); the text; the kinds' times; that the notification holds nothing of the server, a folder, the account or a message; what a locked screen is given, the tap's intent, the id and the channel; that nothing is posted and nothing noted with the app's notifications switched off, with the channel blocked and when the post throws; and the settings event with auto backup off and on. Which asserting line failed in which run, before the change and under which fault, is in the story's implementation log; an addition to CR-026 at the story's close says it, and nothing of it is said here. Lint ran once on the built code, outside the gate, and reported nothing for the post (REQ-MODERNIZATION-001, AC-27; ruling 231 (8)). **Shown by no test of the story, and seen by nobody:** a restore, whose file the story does not edit; that automatic backups ask for no foreground service, for which the story has no new test (the tests of earlier stories for it passed in the end gate); a refused permission to post (under Robolectric the platform's answer does not follow the permission); a process that ends between two writes, and with it limits (4) and (11); two attempts that end at the same time, and an attempt that ends during the settings event or during Reset (reasoned from the lock and the order of the statements); that an attempt which another failure ended dates no kind (read: such an attempt has gone through no kind); a failure before the attempt has begun its work; a kind that is switched on or off during a run; the notification before Android 8, where no channel exists; the limits (1) to (3), (5) and (7) to (10), and of limit (6) that such a backup ends the stretch; that the notification is set to alert once (read in the code); what a locked screen shows, what an opened notification shows, that a tap removes a notification that is set to go at a tap, what a second post under the same id does, the channel's sound and a restart of the phone (general knowledge of the platform); what WorkManager does with the result of a stopped run (read in 2.9.1 for earlier stories, not again); and the notification on a device: it needs a stretch of a day, which nothing inside the owner's allowance for the device produces (the story's device record says what was seen there of the count).
~~~

**Z-4. [CNTR-005] Error Handling: the mark of open code (written by E-2)**
Old:
~~~text
  working assumptions WA-4 and WA-5 of story U-089).
  Not in the code until story U-089 is done: until then the app has neither that count nor that
  notification.
  Amended in place by CR-026;
~~~
New:
~~~text
  working assumptions WA-4 and WA-5 of story U-089). Built with story U-089; a test for each of
  the two sentences is described in DES-MODERNIZATION-005 §Design Validation.
  Amended in place by CR-026;
~~~

**Z-5. [DES-005] Design Validation, the row's first sentence (written by O-2)**
Old:
~~~text
Planned with story U-089, which adds the tests and records which of them fail before the change; none of them exists until that story is done, and this row says what they are to show. Each attempt is the real
~~~
New:
~~~text
Shown by 56 tests in three classes, which story U-089 added and which passed in its end gate (1220 tests, 0 failures); the story's log records which of them failed before the change and under which fault. Each attempt is the real
~~~

**Z-6. [DES-005] Design Validation, the row: "Not to be shown" (written by O-2)**
Old:
~~~text
Not to be shown by any of them: a restore;
~~~
New:
~~~text
Not shown by any of them: a restore;
~~~

**Z-7. [DES-005] Design Validation, the row's end: the device (written by O-2)**
Old:
~~~text
anything on a device before the story's check there. |
~~~
New:
~~~text
the notification on a device, which needs a stretch of a day (the story's device record says what was seen there of the count). |
~~~

**Z-8. [DES-005] Notes, the paragraph of CR-026 (written by O-3)**
Old:
~~~text
Story U-089 brings the code there; until it is done the note of open code in CNTR-MODERNIZATION-004 says how the code differs.
~~~
New:
~~~text
Story U-089 brought the code there; it is done.
~~~

**Z-9. [DES-005] Technology mapping, the bracket (written by O-4)**
Old:
~~~text
CNTR-MODERNIZATION-004 v9, Error Handling; CR-026.
Not in the code until story U-089 is done.)
~~~
New:
~~~text
CNTR-MODERNIZATION-004 v9, Error Handling; CR-026; built with story U-089.)
~~~

---

## Addition of 2026-12-26, at the close of story U-089

Story U-089 is built (commit `e3c39fe0`), reviewed, checked on a device and validated. This record was applied before the build (commit `29db9ff8`), and its nine close-out edits were written before it, from the planned tests. **This addition holds each of them against what ran,** replaces three, adds sixteen that correct or complete sentences of the applied text (rulings 232 to 237), and gives the conditions of the close-out table as they were found on the commit. The orchestrator runs `closeout` and `close` afterwards: 25 edits in the three documents. The fourth review pass and what it changed: "Last round".

`<start>` is `b0105ea6` and `<end>` is `e3c39fe0`. Line numbers of code are those of `e3c39fe0`. "The log", "the QA record", "the code review", "the security review", "the contract verification" and "the depth check" are `implementation-log.md`, `qa-results.md`, `review-code.md`, `review-security.md`, `contract-verification.md` and `expert-depth-check.md` in `sdlc/artifacts/build/sprints/sprint-025/U-089/`; "the evidence" is its folder `evidence/`. C1 to C36, N1 to N18, A1 and A2 are the tests by the ids of the log's table. "Run outside Gradle by the depth check" = run in a scratch clone on a desktop, on the code that the plan's tool writes; the tool's blob is the same, and so are the blobs of the four main files in the commit. It is no result of the build (ruling 235 (5)).

**What this addition changes outside itself:** the script under "Applier's check" (it knows the three replaced edits and holds the new blobs after the close-out), the last two columns of the table of blobs with the sentence behind it, and "The output" (run again). The rounds, the edits of the first part, the nine close-out edits with their table, the reviewer's section and "Execution" are as they were. The replaced edits stay in the record with their ids; the script reads them and does not apply them.

### What was read for it

In full: this record; CR-025's addition at its close and its script; the six reports named above; `device-check.txt`, `lint.txt`, `I6-cr.txt`, `I6-final.txt`, `mutation-log.md` and `M-41.txt`; the three new test classes and the bench; `BackupFailureNotice.kt`; BUG-042. The story from its head to the end. The plan's amendments, its sections 1 to 3 and 11 to 13, of section 6 the parts on what a failing test proves, the existing tests and the injections, and section 10. In the code: the place and the record in `BackupWorker.kt` with the ways to a result, the settings event in `App.java`, the scheduler's three enqueues, `BackupTriggerWorker.kt`, `WorkerRetry.kt`, `MainSettings.java:70-100`, `backup_descriptor.xml`. The new block of `DataTypePreferences.java` was read in the plan's section 3.3, whose blob is the commit's.

**Tabulated by a script of this author:** in the 43 evidence files of runs with planned failures (`I1-red.txt`, `I2-rule.txt`, `M-1.txt` to `M-41.txt`), every failing line of every test with the value expected and the value found.

### The nine close-out edits, one by one

"Stands" = every sentence of the edit's new text is true of what ran, and the edit is applied as written.

| Edit | Result | Against what |
|------|--------|--------------|
| Z-1 | Stands | The list of open code goes: the code does what item K-8 said it did not yet do (the searches below), and the tests that gate items 1 and 2 of the changelog exist and passed (`I6-gate.txt`) |
| Z-2 | **Replaced by Z-10** | Its sentence is true; the changelog entry gets an item 8 on what the close corrected and added |
| Z-3 | **Replaced by Z-11** | (1) "Set to alert once" is read by N12 and proven by M-41 (ruling 234 (1)). (2) It said nothing of how far the tests are proven and left that to this addition. (3) "Nothing is posted … when the post throws": N16 and N17 compare the end, the stretch and the warning; that nothing was posted follows from their double, which throws (the contract verification's O-4). (4) "Seen by nobody" was too much for what the depth check ran outside Gradle or read in Android 15's class files. (5) Missing from what no test shows: an attempt that posts after a connection error, a refused login, a missing permission or an unexpected exception, or of the type `INCOMING`; a complete backup that removes a notification without a stretch; a cancel after the job was asked. (6) Its list of limits took in three of which a test shows a part. (7) The device check's figures are now known |
| Z-4 | Stands | C28 and C33 passed at the end gate and were seen failing (M-22; I1, M-7, M-15, M-29, M-35). The design's row describes both |
| Z-5 | **Replaced by Z-12** | True as far as it goes; the figures of the build are now said, and where the parts that only passed are listed |
| Z-6 | Stands | Three words. The list behind them is corrected by Z-26 |
| Z-7 | Stands | `device-check.txt`: the notification was not seen; the count's beginning and its end were seen in the log |
| Z-8, Z-9 | Stand | The searches; "not touched" prints nothing; the one post is at `BackupFailureNotice.kt:130` |

### The eight places of ruling 234 (1)

The contract verification lists them (its section 6). Five are sentences of this record on its own close-out. They stay as written before the build; **what holds in their place:**

| # | Place | What holds now |
|---|-------|----------------|
| 1 | Search 18, its note "no planned test reads the flag" | N12 reads the flag. The search still prints its 1 line |
| 2 | "The log": "each of the 40 injections" | **Each of the 41 injections.** `mutation-log.md` has 41 lines with `matches`, each with `RESTORED` |
| 3 | The row of Z-3, "nothing in the list "Shown by no test" has got a test" | Z-11's list is made after the build and has no "alert once" |
| 4 | The same row: "read in the code"; the stop for a test "changed in what it asserts", which excepts C24 alone | **A test of the plan that was dropped, added, or changed in what it asserts stops the close-out, but for two changes that are ruled: C24's expected text (232 (1)) and N12, which also reads "alert once" (234 (1)).** Z-6 and every row that says "As Z-3" are read with this |
| 5 | "What each sentence of the close-out rests on", the row with N12 | N12's line compares `ids=[3] channel=sms_backup_plus ongoing=false alertsOnce=true` |
| 6 | The new text of Z-3 | Z-11 |
| 7 | The design's row, twice | Z-25 (what N12 reads) and Z-26 (the list) |
| 8 | The script, its blobs, its counts, "The output" | Done anew |

### The smaller matters, and where each stands

| Matter | Stands in | Why there, or why not |
|--------|-----------|-----------------------|
| Limit (3), untrue as worded (ruling 235 (1)); the settings event (236 (1)) | Z-20 | Its case with a long delay is a backup that never starts: Z-19, limit (1) |
| A backup that finds nothing to send (235 (3); 236 (3)) | Z-24, a new limit (13) | It is not of limit (2)'s kind: there the backup cannot read, here there is nothing to read. Numbered last, so that no other number moves |
| A cancel after the job was asked (the contract verification's S-1) | Z-14 in the bullet; Z-15, one clause, where the same is said of the cancelled job | Both had the absolute form |
| The day runs while nothing starts (the depth check's C-1) | Z-19, limit (1) | A reader of "backups that never start are not reported" would expect the day to stand still. C3 shows it: nothing runs between its two failures |
| After a Reset the next notification can be silent (C-2); a process that ends between `completed`'s write and its removal (the contract verification's O-2) | Z-16 | Both leave a notification without a stretch: one sentence for both |
| The copied note on a new phone (C-3; ruling 237 (4)); the login data (236 (3)) | Z-22, limit (8) | "Left out" is said of a cloud backup alone. BUG-042, which ran nothing, says that a direct transfer on Android 12 and later copies the file, that the new phone cannot read it, and that the app then refuses every backup; the limit points there |
| What was read in Android 15's class files (C-5) | Z-11, Z-16, Z-18, Z-22 | Named with the version and the reader |
| The two additions to limit (11) (ruling 234 (2)) | Z-23 | |
| "Run by nobody" in limits (4) and (11) | Z-21, Z-23 | **Found for this addition:** the depth check ran both exceptions of (4) and the kept stretch of (11) |
| The public version's own time (the contract verification's C-1) | Z-17 | "The title and the icon alone" was incomplete |
| A post that is dropped without an exception (its C-2) | Z-18 | "If the platform refuses the post" was true of a refusal that is thrown only |
| **Left to the story:** two attempts counted in the other order than they ended (O-1); a wrong year with a wrong clock (O-7); that no notification is no proof that backups work, and how a server can keep it away (the security review's S-2); the app's log lines | The plan's 3.1 and 3.8; BUG-056 and the closing note (ruling 237 (4)); — | The first is off by one attempt and needs a thread that stands still for a whole backup; the second follows from limit (10); the third is limit (1) seen from an attacker; no contract names log lines |
| A failed write of the note | Nowhere | Ruling 233 |

### What each new or changed sentence rests on

| Sentence | Rests on |
|----------|----------|
| The 56 tests passed (Z-11, Z-12) | `I6-gate.txt`: `files=121 tests=1220 failures=0 errors=0 skipped=2`, `RESULT run=FINAL cases=56 expected-failures=0 matches`; `qa-gate.txt`, the validation's own run with the same totals |
| Each seen failing; 45 on the version that does nothing; every asserting line the first to fail in some run (Z-11, Z-12) | `I1-red.txt` (`RESULT run=RED cases=56 expected-failures=45 matches`); the log's two tables; this author's tabulation: 56 of 56 names, and each of the plan's asserting lines, with a found value that differs |
| What no test shows of a post (Z-11, Z-26) | Read in the three test classes: every attempt that posts there is a `REGULAR` one that a refusal ended, and in N4 one without a kind switched on. That the depth check's worker posted after a refused login: its S-1 (a refused login at T and at T+25 h, the notification shown). The clock set forward: its section 2 (121 early posts, each after the clock's jump) |
| The parts that have only passed (Z-11) | The same tabulation: a part is in the list if no run found another value of it. **Two are in neither the log nor the QA record:** the private visibility (N10: `visibility=private` also in `I2-rule.txt` and `M-19.txt`) and that a switched-off kind gets no time (N8). The five pieces: only `[u089-folder]` was ever found (`M-38.txt`). The attempt's result: in every failing line that has one it is the expected one; without a catch N16 (`I2-rule.txt`) and N17 (`I2-rule.txt`, `M-21.txt`) ended with the exception. The note after a corrected time (C13): `told=false` only under M-6, which writes no note at all. "No note" (`told=false`) in C6, C16, C18, C22, C23, C25 to C29, N16 and N17: found so in every run ("Last round", B-3) |
| Lint (Z-11) | `lint.txt`: `Lint found no new issues`; 0 lines for `BackupFailureNotice` and for `MissingPermission`; one run |
| The device (Z-11, Z-20) | `device-check.txt`, steps 1 to 3: the trigger at 14:22:34.678, the last attempt's end at 14:32:08.524; the orchestrator's record, whose raw logs are outside the repository |
| Limit (3) (Z-20) | *Read:* the four delays (`arrays.xml:92-106`) and the default (`Defaults.java`); the trigger's 15 minutes (`WorkManagerScheduler.kt:126`, `:226-240`); its worker calls `scheduleIncoming()` (`BackupTriggerWorker.kt:68`), which enqueues with the delay and `REPLACE` (`WorkManagerScheduler.kt:155-163`); the waits 30, 60, 120 and 240 s and the end at attempt 4 (`WorkerRetry.kt:14-36`); the settings event cancels the trigger and registers it anew (`App.java:373-381`, `WorkManagerScheduler.kt:494-498`); a read waits up to 120 s (`RemoteStore.java:21`). *Computed:* 60 + 450 = 510 s and 180 + 450 = 630 s before the attempts' own time; so 8.5 and 10.5 minutes; 900 − 510 = 390 s and 900 − 630 = 270 s for five attempts. *Run outside Gradle by the depth check* with WorkManager 2.9.1's `calculateNextRunTime`: 77 s gives up and 79 s is replaced; 54 s with 3 minutes; the new trigger may run after 0 s. That Android stretches waits: seen once, 574 s on the device against 510 s and the attempts' time of well under a second each |
| Limit (1), the long delay (Z-19) | As limit (3); the depth check's row "30 minutes, 1 hour: never starts while messages keep coming" |
| Limit (1), the day runs on (Z-19) | C3, seen failing in `I1-red.txt` and `M-3.txt`; the depth check's run with the worker |
| Limit (13) (Z-24) | *Read:* `BackupWorker.kt:343-351` (no rows: `passEnded`, success, no call of the transport's `checkSettings`), `:280-307` (a Skip sets the watermarks), `BackupFailureNotice.kt:88-107`. *Run outside Gradle by the depth check* with the real worker: the deleted SMS (its S-1); after a Skip, and with SMS switched off and MMS on (its second pass, section 2): success, no call to the server, nothing shown, no stretch, the kind dated. No test of the app |
| Limit (4) (Z-21) | Read: `BackupFailureNotice.kt:123-137`; `DataTypePreferences.setFailureNotified`. Run outside Gradle: the state probe (a second post only after a process end between post and note; the end was a thrown error over a double of the settings); 250 rounds of a failure and Reset at once, 56 of them with a notification without a stretch |
| Limit (8) (Z-22) | Read: `backup_descriptor.xml` leaves out `credentials.xml` and `pinned_certs.xml` only; `BackupFailureNotice.kt:123`. Run outside Gradle: 100 hours of failures with the note in place posted nothing. The dropped post: read by the depth check in Android 15; the moment before the channel: `App.java:232-248`, reasoned |
| Limit (10) (Z-27) | The depth check's section 2: a clock set 400 days forward among the events of its state probe; 121 early posts, each after the clock's jump. The rest: reasoned, as before |
| Limit (11) (Z-23) | Read: `clearFailureStretchLater` (`apply()`); `rescheduleJobs()`. Run outside Gradle: that the old stretch is kept. The plan's 3.3 for the two additions: reasoned |
| A cancel after the check (Z-14, Z-15) | Read: one question at `BackupWorker.kt:144`, the return at `:147`; reasoned |
| A notification without a stretch (Z-16) | Read: `clearLastSyncData()` cancels nothing; the removal at `BackupFailureNotice.kt:106` stands outside the condition of `:102`; no test (the code review's W-2); the depth check's state probe found none left by a complete backup. "Alert once" without a sound: read by the depth check in Android 15 |
| The public version's time (Z-17) | Read by the contract verification and by the plan's author in the class file of androidx.core 1.9.0; not by this author |
| The permission; a post that is dropped (Z-18) | The first: read by the depth check in Android 15's class files. The second: general knowledge; `BackupFailureNotice.kt:129-137` notes every post that does not throw |

### The further close-out edits, Z-10 to Z-26 (Z-27 and Z-28: "Last round")

Written as the nine are. Z-10, Z-11 and Z-12 have the old text of the edit they replace. Every old text was written by the first part of this record. No two edits that are applied share a word of a document.

| Edit | What must be true | What shows it |
|------|-------------------|---------------|
| **Z-10** | As Z-1; the close corrects and adds what item 8 names | "The conditions of the close-out table, at `e3c39fe0`" below: all hold; the edits Z-13 to Z-24, Z-27 and Z-28 are applied by the same run |
| **Z-11** | The 56 tests exist under their planned names in three classes and passed in the end gate; none was dropped or added, and two were changed as ruled (C24 by 232 (1), N12 by 234 (1)); each of the 41 injections matches; lint has nothing for the post; the notification was seen by nobody | Holds: count A 36, 18, 2; `I6-gate.txt`; `mutation-log.md`, 41 lines; the log's table with the 56 names; `lint.txt`; `device-check.txt` |
| **Z-12** | As Z-11 | As Z-11 |
| **Z-13** | The bullet has thirteen limits after the close | Z-24 is applied by the same run |
| **Z-14** | The job is asked once, before the count | Holds: search 6 (`BackupWorker.kt:144`) |
| **Z-15** | As Z-14 | As Z-14 |
| **Z-16** | Reset removes no notification; a complete backup removes it whether a stretch is stored or not | Holds: read (`BackupFailureNotice.kt:101-107`; `MainSettings.java:82`, `:94`) |
| **Z-17** | The public version is built from the title and the icon | Holds: read (`BackupFailureNotice.kt:162-165`) |
| **Z-18** | The note follows every post that does not throw | Holds: read (`BackupFailureNotice.kt:129-137`) |
| **Z-19** | A content trigger replaces an `INCOMING` backup that waits for its delay | Holds: read (`WorkManagerScheduler.kt:155-163`) |
| **Z-20** | The delays, the waits and the trigger's interval are those of the text; nothing under `scheduler` changed in the story | Holds: read; "not touched" prints nothing |
| **Z-21** | The post stands before the note | Holds: read (`BackupFailureNotice.kt:130`, `:137`) |
| **Z-22** | The app's backup rules leave out two files, and not the settings | Holds: read (`backup_descriptor.xml`) |
| **Z-23** | The switch-off writes with `apply()` | Holds: read (`clearFailureStretchLater`) |
| **Z-24** | A backup without rows ends in success without a call to the server | Holds: read (`BackupWorker.kt:343-351`) |
| **Z-25** | N12 reads the flag | Holds: `BackupFailureNotificationTest.kt:165`; `M-41.txt` |
| **Z-26** | None of the cases it names has a test | Holds: read in the three test classes |

**Z-10. [CNTR-004] Changelog of v9, item 7, and a new item 8: what the close of story U-089 corrected and added (in place of Z-2)**
Old:
~~~text
7. The code reaches items 1 to 4 with story U-089; until then the list of open code above says how it differs.
~~~
New:
~~~text
7. Story U-089 brought the code to items 1 to 4; its tests are those of the row that item 1 names. 8. **Completed at the close of story U-089 (2026-12-26; CR-026, its addition at the close; the orchestrator's rulings 232 to 237); no version step.** In the bullet, limit (3) is corrected: it had said that a connection error is never reported with the schedule "Never" and new messages every few minutes, and with a delay of 1 or 3 minutes that is so only if the attempts, or the waits between them, take long. Limit (1) has the long delay that new messages put off each time; limit (13), a backup that finds nothing to send, is new, and whether it is wanted is a fourth question to the product owner, unanswered; limits (4), (8), (10) and (11), "What counts" (with it item 4 above, and the sentence on the count in "What the worker does when its job is cancelled"), "Switching off, and Reset", "The notification" and "While the app may not post" are more exact; and the bullet says what was shown and by what. No operation, signature, `BackupType` value, `SchedulerState` variant or invariant changes.
~~~

**Z-11. [CNTR-004] The bullet "One notification after a day of failed automatic backups": what was shown, as the build showed it (in place of Z-3)**
Old:
~~~text
**What this bullet rests on, until story U-089 is done.** No test of the app has run it. It is read from the planned code of story U-089 (the plan's sections 3 to 5), which the planner compiled outside the app. The planner also ran a model of the rule and of the planned tests; the model is the same reading written a second time and does not run the worker. Read by the planner in class files: that two retries of WorkManager 2.9.1 are equal, and the two questions to the platform as androidx.core 1.9.0 asks them. General knowledge of the platform, read in no class file and seen on no device: what a locked screen shows, what an opened notification shows, that a tap removes a notification that is set to go at a tap, that a second post under the same id takes the place of the first, that a notification outlives the process and not a restart of the phone, that the channel's default importance has a sound, and what the first question answers while the permission is refused. The tests of story U-089 are planned, and what they are to show is derived, not run. Lint was not run on the post (REQ-MODERNIZATION-001, AC-27). The orchestrator replaces this part when story U-089 closes.
~~~
New:
~~~text
**What was shown (story U-089).** *By 56 tests of the app,* which passed in the end gate of the build (`evidence/I6-gate.txt` beside the story's plan: 1220 tests, 0 failures, 2 skipped) and in the validation's own run of the gate: `BackupFailureCountTest` (36 tests), `BackupFailureNotificationTest` (18) and `FailureNoticeSwitchOffTest` (2), under Robolectric. In the first two classes every attempt is the real `doWork()`, started with its type and its attempt number over provider doubles and a transport double, and every time comes from a clock that the test sets: no test waited, and no backup failed for a day. The row "One notification after a day of failed automatic backups" in DES-MODERNIZATION-005 §Design Validation says what each test does. In short, they assert: nothing under a day, and nothing at a first failure five days after a complete backup; the notification at exactly 24 hours and at 26 hours; "not again" after further failures and after a swipe; a second stretch; that an attempt with a refusal ends no stretch; nothing at a retry after a day; a stored time in the future; the two automatic types in one stretch; that the first failure's time is written by one `commit()` before the attempt returns, and that a second worker posts from it (no process was ended); that each reason of a failure begins a stretch; what does not count, with a failure and a success that an attempt whose job is cancelled still returns; that a complete backup of each of the four types ends the stretch and removes the notification, and that a Skip and a run that ends because auto backup is off do not; that `clearLastSyncData()` forgets the stretch and the kinds' times and leaves the notification (that Reset and the removal of the account call it is read); the text; the kinds' times; that the notification holds none of six pieces (of the server, the folder, the account, the message and the reason's name); what a locked screen is given, the tap's intent, the id, the channel, and that the notification is set to go at a tap and to alert once; that nothing is posted and nothing noted with the app's notifications switched off and with the channel blocked; that a post which throws leaves the attempt's result as it was and nothing noted; and the settings event with auto backup off and on. *How far they are proven:* each of the 56 was seen failing, 45 on the version of the code that does nothing (`evidence/I1-red.txt`) and each under at least one of the 41 faults that the build put into the complete code one at a time (`evidence/M-1.txt` to `evidence/M-41.txt`; the story's implementation log names the runs), and each asserting line was the first to fail in some run. Of what one line compares together, these parts have only passed: the private visibility; the channel and "not ongoing"; that the tap's intent has no action and no extras; that the opened notification has the same text; that a switched-off kind gets no time; that `clearLastSyncData()` leaves the notification; five of the six pieces, all but the folder; that nothing is noted where the post throws, where a new refusal, a connection error or the first failure after a complete backup begins a stretch, and where an attempt counts for nothing while no stretch is stored; and the attempt's own result, except where the post throws. That the note stays when a stored time in the future is corrected was found otherwise only under the fault that writes no note at all. *By lint,* run once on the built code outside the gate: no new issue, and nothing for the post (`evidence/lint.txt`; REQ-MODERNIZATION-001, AC-27). *On a device* (`evidence/device-check.txt`: a virtual device at API level 36, one run): with a server name that does not exist, the five attempts of an `INCOMING` backup failed, the log had the line of the count's beginning once, and no notification came, as the rule has it; a complete manual backup afterwards wrote the line of the count's end, and the stretch was gone from the settings file. *Outside Gradle, by the depth check of the story's plan on the same code, and by no test of the app:* what limits (3), (4), (8), (10), (11) and (13) name as run; a post after a refused login; two attempts that give up at the same moment (one noted post in each of 1,750 rounds; not tried without the lock); an attempt that ends during the switch-off or during Reset; that a complete backup leaves no notification behind, also where no stretch is stored; the notification's text, its version for a locked screen, its intent and its flags at API levels 24, 34, 35 and 37 (one test of the app reads its title and time at 35). *Read by the same check in the class files of Android 15, and of no other version:* that the first question answers "no" while the permission is missing, that a blocked channel stays blocked although the app creates it at each start, that a post for an unknown channel is dropped without an exception, that a second post under an id that is still shown makes no sound if it is set to alert once, and that a tap removes a notification that is set to go at a tap. *Read by the planner in the class files of WorkManager 2.9.1 and androidx.core 1.9.0:* that two retries are equal, how the two questions are asked, and that the public version has a time of its own. **Shown by no test of the app:** a restore, whose file the story does not edit; a refused permission to post (under Robolectric the platform's answer does not follow the permission); a process that really ends between two writes; a cancel that comes after the job was asked; a post by an attempt of the type `INCOMING`, and one after a connection error, a refused login, a missing permission or an unexpected exception (each was only shown to begin a stretch; by reading there is one way to the post for all); that an attempt which another failure ended dates no kind; a failure before the attempt has begun its work; a kind that is switched on or off during a run; and the accepted limits, except for the two failures 26 hours apart in (1), the swipe in (5), the kept older time in (6), "not known" in (9) and that a complete `MANUAL` backup ends a stretch in (12). That automatic backups ask for no foreground service has no new test; the tests of earlier stories for it passed in the end gate. **Seen by nobody:** the notification on any screen, which needs a stretch of a day; so also what a locked screen and an opened notification show, a tap, the channel's sound, a second post under the same id and a restart of the phone. What is not named above as read is general knowledge of the platform. What WorkManager does with the result of a stopped run was read in 2.9.1 for earlier stories, not again.
~~~

**Z-12. [DES-005] Design Validation, the row's first sentence, with the figures of the build (in place of Z-5)**
Old:
~~~text
Planned with story U-089, which adds the tests and records which of them fail before the change; none of them exists until that story is done, and this row says what they are to show. Each attempt is the real
~~~
New:
~~~text
Shown by 56 tests in three classes, which story U-089 added and which passed in its end gate (1220 tests, 0 failures, 2 skipped). 45 of them failed on the version of the code that does nothing, and each of the 56 failed under at least one of the 41 faults that the build put into the complete code one at a time; the story's implementation log names the runs. Which parts have only passed, and what was run or read outside the tests, is in CNTR-MODERNIZATION-004 v9, Error Handling, at the end of the bullet of this name. Each attempt is the real
~~~

**Z-13. [CNTR-004] Changelog of v9, item 1: the number of the limits (with Z-24)**
Old:
~~~text
what is stored, and twelve accepted limits.
~~~
New:
~~~text
what is stored, and thirteen accepted limits.
~~~

**Z-14. [CNTR-004] The bullet, "What counts": the job is asked once (the contract verification's S-1; ruling 235 (4))**
Old:
~~~text
count for nothing: WorkManager does not apply such a result (ruling 231 (2)).
~~~
New:
~~~text
count for nothing: WorkManager does not apply such a result (ruling 231 (2)). The job is asked once, right before the count; a cancel that comes after that and before the return is not seen, and the result is then counted (reasoned from the order of the statements; run by nobody).
~~~

**Z-15. [CNTR-004] Error Handling, "What the worker does when its job is cancelled": the same, where it is said of the cancelled job (written by G-13)**
Old:
~~~text
does not take it either, a success no more than a failure (v9, CR-026; story U-089; ruling 231 (2)).
~~~
New:
~~~text
does not take it either if the cancel came before the count asked the job, a success no more than a failure (v9, CR-026; story U-089; ruling 231 (2)).
~~~

**Z-16. [CNTR-004] The bullet, "Switching off, and Reset": a notification without a stretch (the depth check's C-2; the contract verification's O-2)**
Old:
~~~text
Reset and the removal of the account forget the stretch and the kinds' times, and leave a notification that is shown.
~~~
New:
~~~text
Reset and the removal of the account forget the stretch and the kinds' times, and leave a notification that is shown. Such a notification, and one that is left because the process ended between the write and the removal of (1), goes with the next complete backup, the switch-off, a tap, a swipe or a restart of the phone; a new stretch that posts before that takes its place without a sound, because the notification is set to alert once (the missing sound: read by the depth check of story U-089 in Android 15's class files).
~~~

**Z-17. [CNTR-004] The bullet, "The notification": the public version has a time of its own (the contract verification's C-1)**
Old:
~~~text
with a public version that has the title and the icon alone;
~~~
New:
~~~text
with a public version that has the title, the icon and the time at which it was made, and no text;
~~~

**Z-18. [CNTR-004] The bullet, "While the app may not post": the permission was read in Android 15; a post that is dropped in silence (the depth check's C-5; the contract verification's C-2)**
Old:
~~~text
From Android 13 on the first is also "no" while the permission to post is refused (the platform's documented behaviour: general knowledge, read in no class file). If the first answer is "no" or the second "yes", the worker logs one warning, posts nothing and notes nothing, so that the next automatic attempt that gives up asks again; the same if the platform refuses the post itself or the post fails otherwise: nothing is noted then either.
~~~
New:
~~~text
From Android 13 on the first is also "no" while the permission to post is refused (the platform's documented behaviour; read by the depth check of story U-089 in the class files of Android 15 alone; shown by no test). If the first answer is "no" or the second "yes", the worker logs one warning, posts nothing and notes nothing, so that the next automatic attempt that gives up asks again; the same if the post throws, whatever the exception. A post that the system drops without an exception, because the notifications or the channel were switched off between the question and the post, is noted as posted (general knowledge of the platform; run by nobody).
~~~

**Z-19. [CNTR-004] The bullet, the head of the limits and limit (1): the long delay, and the day that runs on (ruling 235 (1); the depth check's C-1)**
Old:
~~~text
(rulings 195, 196, 230 (3) and 231; story U-089, "Stated limits"; the limits A to C of its plan).** (1) Only an attempt that returns a result is counted. Backups that never start are not reported (no network, "Require Wifi" without Wi-Fi, the schedule "Never" without new messages, Android holding the work back, the app force-stopped, the encryption gate), and neither are attempts that Android stops before they end or that hang in a call that nothing ends (Rule 9, its accepted limits): the count never begins and no notification comes; what the owner can still see is that "Last item backed up" on the main screen does not move.
~~~
New:
~~~text
(rulings 195, 196, 230 (3), 231 and 234 to 237; story U-089, "Stated limits"; the limits A to E of its plan).** (1) Only an attempt that returns a result is counted. Backups that never start are not reported (no network, "Require Wifi" without Wi-Fi, the schedule "Never" without new messages, Android holding the work back, the app force-stopped, the encryption gate), and neither are attempts that Android stops before they end or that hang in a call that nothing ends (Rule 9, its accepted limits): they begin no count and bring no notification; what the owner can still see is that "Last item backed up" on the main screen does not move. With the schedule "Never" and a delay of 30 minutes or 1 hour for new messages, messages that keep coming have the same effect: each content trigger that comes before the delay has passed replaces the waiting backup, so that none starts (INV-1; it rests on what limit (3) rests on). Once a stretch has begun, its day runs on while nothing starts: two failures 26 hours apart with nothing between them post the notification (a test of the app).
~~~

**Z-20. [CNTR-004] The bullet, limit (3): when a day of failures brings no give-up (ruling 235 (1) and (2); ruling 236 (1))**
Old:
~~~text
(3) The notification is posted by an attempt that gives up. A day of failures of which no attempt gives up is not reported: with the regular schedule "Never", a connection error and new messages every few minutes, each `INCOMING` backup is replaced (INV-1) before its retries are used up (derived; the plan's limit C and its scope concern SC-10: the product owner's, unanswered). A refusal that is already known gives up at attempt 0 and is not affected; that rests on working assumption WA-4 of story U-088.
~~~
New:
~~~text
(3) The notification is posted by an attempt that gives up. With the regular schedule "Never", a day of slow connection errors is not reported while messages keep coming: the next content trigger, at the earliest 15 minutes after the last, replaces each `INCOMING` backup (INV-1) before its fifth attempt has ended. That takes attempts of about 78 s or more each with the default delay of 1 minute, about 54 s with 3 minutes, as with a server that takes the connection and then says nothing; less if the waits between the attempts are longer than INV-3's, or if a settings event has registered the trigger anew, which can then run at the next message. With these two delays a connection that fails at once is otherwise reported: such a backup gives up about 8.5 minutes after its trigger with the delay of 1 minute, about 10.5 with 3 minutes. So is a refusal that is already known, which gives up at attempt 0 (working assumption WA-4 of story U-088). With a delay of 30 minutes or 1 hour neither is reported while such messages put the start off: limit (1). With any other regular schedule this limit does not arise, because no trigger replaces a `REGULAR` backup. (The delays, the waits and the trigger are read in the code; the times were run by the depth check of story U-089 with WorkManager 2.9.1's own reckoning, outside the app; on a device one backup with the delay of 1 minute gave up 9 min 34 s after its trigger. The plan's scope concern SC-10: the product owner's, unanswered.)
~~~

**Z-21. [CNTR-004] The bullet, limit (4): both exceptions were run outside Gradle**
Old:
~~~text
(4) "Once per stretch" has two exceptions, both reasoned from the order of the code's statements and run by nobody.
~~~
New:
~~~text
(4) "Once per stretch" has two exceptions, read in the order of the code's statements and run by the depth check of story U-089 outside Gradle (the first with a thrown error in place of a process that ends), by no test of the app.
~~~

**Z-22. [CNTR-004] The bullet, limit (8): the note travels too (ruling 237 (4); the depth check's C-3; ruling 236 (3))**
Old:
~~~text
(8) The stored stretch travels with Android's own backup of the app's settings to a new phone, where the first attempt that gives up could be reported at once. In the app's very first process there, a post that falls before the channel exists would be dropped by the system and noted as posted (reasoned; the plan's section 3.5).
~~~
New:
~~~text
(8) The stored stretch and its note travel with Android's own backup of the app's settings to a new phone. Without the note, the first attempt that gives up there could be reported at once. With it, no failure there is reported until a complete backup, Reset or the switch-off removes it (run by the depth check of story U-089 outside Gradle: 100 hours of failures posted nothing), and failures are likely there, because a cloud backup leaves the login data out (read in the app's backup rules; for a direct transfer see bug record BUG-042). In the app's very first process there, a post that falls before the channel exists would be dropped by the system and noted as posted (reasoned; the plan's section 3.5; the drop is read in Android 15's class files by the depth check).
~~~

**Z-23. [CNTR-004] The bullet, limit (11): what ends the kept stretch, and the setting's own write (ruling 234 (2))**
Old:
~~~text
A process that ends in between keeps the old stretch in the file; if auto backup is switched on again, the first attempt that gives up could then be reported at once, or, where the old note was kept too, not at all before a backup has been complete (reasoned by the author of CR-026 from the planned code; run by nobody).
~~~
New:
~~~text
A process that ends in between keeps the old stretch in the file, until a complete backup, Reset or the next settings event that is handled while auto backup is off removes it; if auto backup is switched on again before that, the first attempt that gives up could be reported at once, or, where the old note was kept too, not at all before a backup has been complete. If the write of the setting itself is lost with it, the file still says "on", and the old stretch goes on while its notification is gone. (That the stretch is kept was run by the depth check of story U-089 outside Gradle, with a thrown error in place of a process that ends; the rest is reasoned.)
~~~

**Z-24. [CNTR-004] The bullet, a new limit (13): a backup that finds nothing to send (ruling 235 (3); ruling 236 (3))**
Old:
~~~text
(12) A complete `MANUAL` backup every day ends every stretch, so that the owner is not told that the automatic backups fail (WA-5 of story U-089).
~~~
New:
~~~text
(12) A complete `MANUAL` backup every day ends every stretch, so that the owner is not told that the automatic backups fail (WA-5 of story U-089). (13) A backup that finds nothing to send asks no server and is complete, so it ends the stretch, removes the notification and dates the kinds it looked through, although the server may still refuse every message. That happens when all waiting messages are deleted on the phone, when a Skip passes over them, or when their kind is switched off while another kind stays on that has nothing to send. Messages deleted so were never backed up, and nothing says it (all three run by the depth check of story U-089 with the real worker outside Gradle, by no test of the app; whether it is wanted is the product owner's question, unanswered).
~~~

**Z-25. [DES-005] Design Validation, the row: what test N12 reads (ruling 234 (1))**
Old:
~~~text
id, channel and "not ongoing".
~~~
New:
~~~text
id, channel, "not ongoing" and "alert once".
~~~

**Z-26. [DES-005] Design Validation, the row's list "Not shown by any of them": without "alert once", and with what the reviews found (ruling 234 (1); the code review's W-2; the QA record's "Shown by Nothing")**
Old:
~~~text
that the notification is set to alert once; the accepted limits of the contract's bullet;
~~~
New:
~~~text
a post by an attempt of the type `INCOMING`, and one after a connection error, a refused login, a missing permission or an unexpected exception; a complete backup that removes a notification without a stretch; a cancel that comes after the worker has asked its job; the accepted limits of the contract's bullet, but for what this row names;
~~~

### The conditions of the close-out table, at `e3c39fe0`

Run for this addition on the commit, with `git grep -nF '<text>' e3c39fe0 -- <path>` for the searches. Each line gives the search's number, the number of lines it printed, and where they are.

```text
search 1:  lines=3   App.java:388; BackupFailureNotice.kt:54; BackupWorker.kt:145
search 2:  lines=1   BackupWorker.kt:145
search 3:  lines=2   App.java:388; BackupFailureNotice.kt:77
search 4:  lines=2   BackupWorker.kt:137, :151
search 5:  lines=1   BackupWorker.kt:145
search 6:  lines=1   BackupWorker.kt:144
search 7:  lines=1   BackupFailureNotice.kt:130
search 8:  lines=1   BackupFailureNotice.kt:206
search 9:  lines=1   DataTypePreferences.java:373
search 10: lines=1   DataTypePreferences.java:374
search 11: lines=1   DataTypePreferences.java:375
search 12: lines=4   values/strings.xml:53, :54, :55, :56
search 13: lines=4   BackupFailureNotice.kt:156, :188, :195, :201
search 14: lines=4   SmsReceiver.java:64; BackupWorker.kt:133, :740; RestoreWorker.kt:705
search 15: lines=1   BackupFailureNotice.kt:48
search 16: lines=1   Preferences.java:261
search 17: lines=1, 1   BackupFailureCountTest.kt:307; :333
search 18: lines=1   BackupFailureNotice.kt:173
other languages:  git grep -lF 'notification_auto_backup_failing_' e3c39fe0 -- 'app/src/main/res/values-*'   prints nothing
not touched:      git diff --numstat b0105ea6 e3c39fe0 -- <the paths of the list>   prints nothing
existing tests:   git diff --name-status b0105ea6 e3c39fe0 -- app/src/test   four files, each A
count A:          BackupFailureCountTest.kt 36; BackupFailureNotificationTest.kt 18; FailureNoticeSwitchOffTest.kt 2
the count of tests (AC-10's command): 1164 at b0105ea6; 1220 at e3c39fe0
numstat b0105ea6 e3c39fe0:  4 0  App.java;  90 0  DataTypePreferences.java;  213 0  BackupFailureNotice.kt;  31 7  BackupWorker.kt;  4 0  strings.xml;
                  81 0  FailureNoticeSwitchOffTest.kt;  385 0  BackupFailureCountTest.kt;  238 0  BackupFailureNotificationTest.kt;  280 0  BackupFailureTestBench.kt
mutation-log.md:  41 lines with `matches`; each of M-1.txt to M-41.txt has its RESULT line with `matches` and RESTORED
since the build:  git diff --numstat e3c39fe0 HEAD -- app k9mail-vendored   prints nothing
```

**Every condition holds, with the two that are worded anew** ("The eight places", rows 2 and 4). The end gate is `I6-gate.txt` and the QA record's own run; the implementation log has the plan's three lists and the 56 names; `refusal=none` stands in every file of a Gradle run, and there is no repeat (no file `-r2`). Rulings 230 to 237 are in the story at `e3c39fe0`. No Gradle run was made for this addition.

### How the close-out is run

From a folder outside every repository, with the script as it stands under "Applier's check":

```text
python -I -X utf8 -B cr026.py <repository root> applied
python -I -X utf8 -B cr026.py <repository root> closeout
python -I -X utf8 -B cr026.py <repository root> close
```

`applied` and `closeout` write nothing. `close` writes the three documents or, if a check is bad, none. No `KEY=blob` argument is needed: the documents have the blobs that the first part left (`git ls-files -s`: `3ebbbe87…`, `dc4d4fa2…`, `dfd37397…`). The script applies 25 close-out edits: Z-1, Z-4, Z-6 to Z-28. "The output" has what the runs on copies printed, and what was run on the repository.

### The blobs after the close-out

| Document | Before the close-out (as applied), LF | working copy | After the close-out, LF | working copy |
|----------|---------------------------------------|--------------|-------------------------|--------------|
| CNTR-MODERNIZATION-004 | `3ebbbe87cafa8e77a39791df51ad9e6704ec4a10` | `e4cdc06e7b10f64faee3bb0b1c2f5681be8ab47f` | `aeaed3f62ff5e11065e74adab5f962976176ae10` | `606a593076d5599087f36e438b3b7bf8d1fe43a4` |
| CNTR-MODERNIZATION-005 | `dc4d4fa2523c845a35796371f35194f6cc1dbbf8` | `8e7621281cd97dc140490a30699bfdc2e6f281eb` | `8aa8b93aa2006dcf1e914d2be4e9ce04c9c8bfde` | `bf51a9f4556a2275bcfee5dcb8465ecc126a4075` |
| DES-MODERNIZATION-005 | `dfd37397d623a971606eebab1f3b1b4af6a6277b` | `a45a15aeea8c4e8b187a635da49111040cf90119` | `f6af35672b0888f4441b2c8c27b9f6218be0ceb8` | `62bc560a3bc90b535455cffc8fd8a1df05fb795b` |

CNTR-MODERNIZATION-005 gets the blob that the first part named, since Z-4 is its only close-out edit. The marks of open code are 0, 0 and 0 after the close-out, as at the start.

### For the orchestrator

1. **A fourth question to the product owner,** beside SC-8, SC-10, SC-11 and WA-1 to WA-5: limit (13), in the plan's words (its section 3.8, E). SC-10 is asked in its corrected form.
2. **BUG-039, the item of ruling 237 (2):** three things more that no run found otherwise: that nothing is noted where the post throws (N16, N17; no fault writes the note there), the private visibility (N10; a notification without the call has the same value, `I2-rule.txt`) and that a switched-off kind gets no time (N8).
3. **BUG-042** is pointed to by limit (8): when it is solved, that limit's words on the login data are read again.
4. **Story U-073:** limit (3) rests on WorkManager 2.9.1's reckoning and on 15 minutes as the least interval of periodic work.

### Last round (2026-12-26, after the fourth review pass)

The fourth review pass ("Fourth pass: the addition at the close" in the review section) gave FAIL with two Blockers, three Shoulds and six Coulds. Each was held against the code or the evidence first; **none was found wrong, and all eleven are cured or taken,** some in other words than proposed; of C-11 one of its two places is left, with the reason. Five edit texts changed (Z-10, Z-11, Z-16, Z-20, Z-24), and two edits are new (Z-27, Z-28); only the two blobs of CNTR-MODERNIZATION-004 after the close-out changed. In the addition itself the counts, the rows of its tables that name these sentences and item 2 of "For the orchestrator" follow. The review section is as the reviewer wrote it.

| Finding | Held against | What was done | Edit |
|---------|--------------|---------------|------|
| B-2 | `arrays.xml:92-106` (60, 180, 1800 and 3600 s), `WorkManagerScheduler.kt:126`, `:155-163` (the delay and `REPLACE`), `WorkerRetry.kt:14-16`: with 1800 or 3600 s each trigger, 900 s after the last at the earliest, replaces a backup that has not started. 180 + 450 = 630 s | Cured in the proposed sense. "Is reported" holds for the delays of 1 and 3 minutes, about 8.5 and 10.5 minutes after the trigger; for the long delays the limit points to (1). **Two words are other than proposed:** "otherwise reported", because long waits or a settings event can have a fast failure replaced too, as the sentence before says; and in item 8 "only if the attempts, or the waits between them, take long" for "for slow attempts only", for the same reason | Z-20, Z-10 |
| B-3 | A script split every asserting line into its parts and compared each part with every value found in the 43 evidence files. For N16 and N17: `I1-red.txt:323`, `:330`, `M-3.txt:248`, `:255`, `M-40.txt:99` have `told=false`; `I2-rule.txt:141`, `:144` and `M-21.txt:96` have the double's exception and no value. The parts "no note" without another value are those of C6, C16, C18, C22, C23, C25 to C29, N16 and N17, as the review has them | Cured: one clause for all of them. The script found **no further part** that the list lacks. One thing is named here and not in the contract: the screen that the tap's intent names was found otherwise only where there was no intent at all (N11 in `I2-rule.txt`) | Z-11 |
| S-6 | The limits' own words: (3), (4), (8), (11) and (13) were run by the depth check, by no test | Cured as proposed | Z-11 |
| S-7 | `BackupFailureNotificationTest.kt:222-233` (N18 at API 35 reads title and time); the depth check's section 5 ("text, lock-screen version, intent and flags") | Cured, in fewer words | Z-11 |
| S-8 | `BackupWorker.kt:343-351`: a kind with rows leads to the server; the depth check's second pass, section 2: "MMS on with nothing to send" | Cured as proposed | Z-24 |
| C-10 | `BackupFailureNotice.kt:77-82`: the removal asks for no stretch; the restart is limit (5)'s | Taken | Z-16 |
| C-11 | Item 4 and the note keep the short form | Taken in item 8, which points to item 4 and to the cancelled job. The note is not edited: it is a summary that ends in "See the Changelog, v9" | Z-10 |
| C-12 | The depth check's section 2: 400 days forward; 121 early posts | Taken by an edit of its own; Z-11 then names (10) among the limits and needs no clause for it | Z-27, Z-11 |
| C-13 | `BackupFailureNotificationTest.kt:139`: number, body, the server's words, folder, account, the reason's name | Taken | Z-11 |
| C-14 | The plan's 3.4; the contract verification's C-1 | Taken | Z-11 |
| C-15 | Rulings 232 and 233 made sentences of the bullet too (a failure before the work has begun; the two exceptions) | Taken, as "230 to 237" | Z-28 |

**Read once more as wholes, after the cures, in a closed copy:** limits (1), (3) and (13) and "What was shown". No contradiction found: the long delay is stated in (1), and (3) points to it; a known refusal is reported in (3) for the short delays alone; (13) says when the server is not asked. "What was shown" stays long, because each kind of evidence has its own list; nothing in it is said twice but the title and time at API 35.

| Edit | What must be true | What shows it |
|------|-------------------|---------------|
| **Z-27** | The depth check ran a clock that is set forward | Holds: its report, section 2 |
| **Z-28** | Rulings 230 to 237 are in the story | Holds: read at `e3c39fe0` |

**Z-27. [CNTR-004] The bullet, limit (10): the clock set forward was run outside Gradle (the fourth review pass, C-12)**
Old:
~~~text
it comes later (reasoned from the comparison of the two times).
~~~
New:
~~~text
it comes later (the clock set forward was run by the depth check of story U-089 outside Gradle; the rest is reasoned from the comparison of the two times).
~~~

**Z-28. [CNTR-004] The head of the bullet: the rulings (the fourth review pass, C-15)**
Old:
~~~text
PO-V, PO-Y and PO-K; rulings 195, 196, 230 and 231).** In this bullet
~~~
New:
~~~text
PO-V, PO-Y and PO-K; rulings 195, 196 and 230 to 237).** In this bullet
~~~

**Run for this round,** all by this record's author, since the reviewer had no shell: the script, taken out of the record, on fresh copies of the documents from `839f90fb` (`check`, `apply`, `applied`, `check` again, `closeout`, `close`) and from `HEAD` (`applied`, `closeout`, `close`, `close` again); `git hash-object` on each closed copy, in both forms; the two failures of writing; and on the repository `applied` and `closeout`, with this record in its place. The results stand under "The output". Not run: `close` on the repository; Gradle; a device.

### Not verified in this addition

1. **Nothing was built or run but the script and Git's read commands.** No Gradle, no device. A test's result is from the evidence files, the log and the QA record.
2. **What the depth check ran or read is cited, not repeated:** its probes of the class and the worker, WorkManager's reckoning, and Android 15's class files. Its scratch files are not in the repository; that it ran the committed code rests on the tool's blob and the blobs of the four main files.
3. **The class file of androidx.core** (Z-17) and WorkManager's treatment of a stopped run's result were not opened.
4. **The plan was not read in full:** not its sections 4, 5, 7 to 9, 14 and 15, but for the text of the class and of the store. The plan review was not read.
5. **BUG-042 ran nothing itself**; what a cloud backup or a transfer does on a phone was seen by nobody.
6. **The three documents were not read again in full.** Each old text was found once by the script, the changed bullet was read as a whole in a closed copy, and searches for "until", "planned", "twelve" and "run by nobody" were made there.
7. The device's raw logs are outside the repository; `device-check.txt` is the orchestrator's summary.
8. `close` was run on copies only.

---

## Order of application

1. **Now, before the plan gates of story U-089** (its start condition 3): the 23 edits G, E and O, all together, with the script's mode `apply`; the commit; this record to `implemented`. The plan then gets its amendment with the three blobs of "The blobs" (ruling 231 (10)).
2. **The build of story U-089,** which edits no document under `sdlc/artifacts/design`.
3. **At the close of story U-089,** after its last code commit, the reviews, the lint run of ruling 231 (8) and the device record: the conditions of the close-out table are checked; an addition to this record holds the close-out texts against what ran; then the close-out edits Z, all together, with the mode `close`.

CR-018's open close-out edit X-6 (story U-073) replaces the sentence "These states are read in the library, not observed on a device; story U-073 observes them." in CNTR-MODERNIZATION-004. No edit of this record contains or touches it. The script counts it: once at the start, after the edits and after the close-out.

---

## Applier's check

### The script

Standard library only. It reads this record for the paths, the edits and the conditions, and holds the expected blobs itself. It refuses to run inside a repository: save it under the name `cr026.py` in a folder outside every repository and run it from there, with the repository's root as its first argument.

~~~python
"""CR-026 applier. Usage, from a folder outside every repository:
   python -I -X utf8 -B cr026.py <root> check|apply|applied|closeout|close [record [KEY=blob ...]]
<root>:   the repository, or a folder with copies of the documents under the same relative paths.
check:    proves that each old text stands exactly once in its document, applies the edits in memory, both
          ways round, compares the blobs and simulates the close-out. Writes nothing.
apply:    the same check; writes the three documents only if nothing is bad, and prints each one's new blob.
          Each new text goes to a file beside its document first, and the documents are replaced only
          when all three are written; if a replacement fails, those already replaced are put back.
applied:  reads the documents as they are: old texts gone, new texts once, end blobs.
closeout: at the close of story U-089: applies the close-out edits in memory, both ways round, and prints
          the condition of each. Writes nothing. Each document must have its end blob (LF form), or the
          one given as KEY=blob.
close:    the same; writes the documents only if nothing is bad, and prints each one's new blob.
REPLACED: the close-out edits that the addition at the close of story U-089 replaces by others; they are
          read from the record and not applied."""
import hashlib, os, re, sys
REPLACED = {'Z-2': 'Z-10', 'Z-3': 'Z-11', 'Z-5': 'Z-12'}
here = os.path.abspath(os.getcwd())
while True:
    if os.path.exists(os.path.join(here, '.git')): sys.exit('stop: the current directory is inside a repository')
    if os.path.dirname(here) == here: break
    here = os.path.dirname(here)
if len(sys.argv) < 3 or sys.argv[2] not in ('check', 'apply', 'applied', 'closeout', 'close'): sys.exit(__doc__)
root, mode = sys.argv[1], sys.argv[2]
REC = 'sdlc/artifacts/build/change-records/CR-026-one-notification-after-a-day-of-failed-automatic-backups-before-u-089.md'
X6 = 'These states are read in the library, not observed on a device; story U-073 observes them.'
ADDS = ('G-17', 'O-3', 'O-4')    # these only add: their old text stays
# document -> line endings of the working copy, blob at the start in LF form, blob at the start as the working copy has it
START = {
    'CNTR-004': ('crlf', '9719b3b262197203c4c151d89cc5ec3122e00283', '989a631f4d161ffbcff7d2d38dd14874afcd61e0'),
    'CNTR-005': ('crlf', '024056def3d6d42e6dd4a4f36efd2ef7b89574dd', 'ac94ed509789093446dc7865b07f6801d78a8c39'),
    'DES-005': ('crlf', '6709b18dcbaabf360da96e6ec6c65f6f7404816c', '29e589a427c3e6706263a3e4335c720cbe37a79c')}
# document -> after the edits: LF form, working copy; after the close-out: LF form, working copy
WANT = {
    'CNTR-004': ('3ebbbe87cafa8e77a39791df51ad9e6704ec4a10', 'e4cdc06e7b10f64faee3bb0b1c2f5681be8ab47f', 'aeaed3f62ff5e11065e74adab5f962976176ae10', '606a593076d5599087f36e438b3b7bf8d1fe43a4'),
    'CNTR-005': ('dc4d4fa2523c845a35796371f35194f6cc1dbbf8', '8e7621281cd97dc140490a30699bfdc2e6f281eb', '8aa8b93aa2006dcf1e914d2be4e9ce04c9c8bfde', 'bf51a9f4556a2275bcfee5dcb8465ecc126a4075'),
    'DES-005': ('dfd37397d623a971606eebab1f3b1b4af6a6277b', 'a45a15aeea8c4e8b187a635da49111040cf90119', 'f6af35672b0888f4441b2c8c27b9f6218be0ceb8', '62bc560a3bc90b535455cffc8fd8a1df05fb795b')}
# marks of open code in each document: at the start (and again after the close-out); after the edits
OPEN = re.compile(r'(?i)code not yet at v|not\s+in\s+the\s+code\s+until|until\s+story\s+U-089\s+is\s+done|'
                  r'until\s+that\s+story\s+is\s+done|until\s+it\s+is\s+done|(?:note|list)\s+of\s+open\s+code')
OPEN_START = {'CNTR-004': 0, 'CNTR-005': 0, 'DES-005': 0}
OPEN_END = {'CNTR-004': 5, 'CNTR-005': 1, 'DES-005': 4}
def raw(p):
    with open(p, 'rb') as f: return f.read().decode('utf8')
def lf(t): return t.replace('\r\n', '\n')
def blob(t): return hashlib.sha1(b'blob %d\0' % len(t.encode('utf8')) + t.encode('utf8')).hexdigest()
def style(t):
    n, c = t.count('\n'), t.count('\r\n')
    return 'lf' if c == 0 else 'crlf' if c == n else 'mixed'
rec = lf(raw(sys.argv[3] if len(sys.argv) > 3 else os.path.join(root, REC)))
given = dict(a.split('=', 1) for a in sys.argv[4:])
path_rows = re.findall(r'^\| `([A-Z]+-\d+)` \| `(sdlc/[^`]+)` \|', rec, re.M)
paths = dict(path_rows)
rows = re.findall(r'^\*\*([A-Z]-\d+)\. \[([A-Z]+-\d+)\][^\n]*\*\*\nOld:\n~~~text\n(.*?)\n~~~\n'
                  r'New:\n~~~text\n(.*?)\n~~~$', rec, re.M | re.S)
term_rows = re.findall(r'^\| \*\*(Z-\d+)\*\* \| (.+?) \| (.+?) \|$', rec, re.M)
terms = dict((i, (must, shows)) for i, must, shows in term_rows)
def of(letters): return [r for r in rows if r[0][0] in letters]
edits, z = of('GEO'), of('Z')
close = [r for r in z if r[0] not in REPLACED]
docs, docs2 = sorted({r[1] for r in edits}), sorted({r[1] for r in close})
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
def run(text, order, show, name='old at start'):
    first, text = text, dict(text)
    for i, k, o, n in order:
        # an edit that only adds keeps its old text; a close-out edit that only deletes has a new text that is a part of its old one
        s, b, was = lf(first[k]).count(o), lf(text[k]).count(o), lf(text[k]).count(n)
        good = s == b == 1 and was == o.count(n)
        if b == 1: text[k] = do(text[k], o, n)
        a = lf(text[k]).count(o), lf(text[k]).count(n)
        good = good and a == (n.count(o), 1)
        if show or not good:
            test(good, i, k, name + ' %d, old before %d, new before %d; old after %d, new after %d' % ((s, b, was) + a))
    return text
def compare(text, at, name, keys):
    for k in keys:
        w = (START[k][1:] + WANT[k])[at:at + 2]
        test(blob(lf(text[k])) == w[0], k, name, 'blob, LF form', blob(lf(text[k])))
        if style(text[k]) == START[k][0]: test(blob(text[k]) == w[1], k, name, 'blob, working copy (%s)' % START[k][0], blob(text[k]))
        else: print('    ', k, name, 'working copy has other line endings than recorded; not compared')
def marks(text, stage):
    c4, c5, d5 = lf(text['CNTR-004']), lf(text['CNTR-005']), lf(text['DES-005'])
    test(c4.count(X6) == 1, stage + ': CR-018 X-6 finds its old text once')
    v = [len(re.findall(r'^- \*\*Current version:\*\* %s ' % n, d, re.M)) for n, d in (('v8', c4), ('v9', c4), ('v1', c5))]
    test(v == ([1, 0, 1] if stage == 'start' else [0, 1, 1]), stage + ': current versions v8, v9 of CNTR-004; v1 of CNTR-005: %d %d %d' % tuple(v))
    names = [d.count(s) for s, d in (('auto_backup_failing_since', c4), ('One notification after a day of failed automatic backups', c4),
                                     ('is an open\n  decision, BUG-032, item 4', c5), ('BackupFailureCountTest', d5), ('CR-026', c4), ('CR-026', c5), ('CR-026', d5))]
    test([n > 0 for n in names] == [stage != 'start'] * 2 + [stage == 'start'] + [stage != 'start'] * 4,
         stage + ': the first key and the bullet\'s title in CNTR-004; the open decision in CNTR-005; the first test class in DES-005; CR-026 in the three: ' + ' '.join(str(n) for n in names))
    found = dict((k, len(OPEN.findall(lf(text[k])))) for k in sorted(paths))
    want = OPEN_END if stage == 'end' else OPEN_START
    test(found == want, stage + ': marks of open code (' + ', '.join(sorted(paths)) + '): ' + ' '.join(str(found[k]) for k in sorted(paths)))
def closing(text):
    out = run(text, close, True, 'old before the close-out')
    test(run(text, close[::-1], False) == out, 'close-out: reverse order gives the same texts')
    marks(out, 'close')
    return out
def store(text, keys):
    """Each new text goes to a file beside its document; the documents are replaced only when all are written.
    If a replacement fails, the documents already replaced are put back from what was read before."""
    global bad
    target = dict((k, os.path.join(root, paths[k])) for k in keys)
    before, done, failed = {}, [], None
    try:
        for k in keys:
            with open(target[k], 'r+b') as f: before[k] = f.read()    # fails here if the document cannot be written
            with open(target[k] + '.cr026-new', 'wb') as f: f.write(text[k].encode('utf8'))
        for k in keys:
            os.replace(target[k] + '.cr026-new', target[k])
            done.append(k)
    except OSError as e:
        failed, back = e, []
        for k in done:
            try:
                with open(target[k], 'wb') as f: f.write(before[k])
                back.append(k)
            except OSError: pass
        bad += 1
        print('BAD writing failed at a document (%s). Replaced before the failure: %s; put back: %s; still changed: %s'
              % (type(e).__name__, ' '.join(done) or 'none', ' '.join(back) or 'none', ' '.join(k for k in done if k not in back) or 'none'))
        print('    If a document is still changed, restore the documents from Git (git checkout -- <the paths of the file keys>) and run again.')
    finally:
        for k in keys:
            if os.path.exists(target[k] + '.cr026-new'): os.remove(target[k] + '.cr026-new')
    if failed: return
    for k in keys: print('written:', k, 'new blob, LF form', blob(lf(text[k])), '; working copy', blob(text[k]))
    print('written: %d documents' % len(keys))
test(sorted(paths) == sorted(START) and len(path_rows) == 3
     and [len(of(c)) for c in 'GEOZ'] == [17, 2, 4, 28] and len(rows) == 51 and len({r[0] for r in rows}) == 51
     and all(r[1] in paths for r in rows) and all('..' not in p for p in paths.values()) and len(docs) == 3
     and len(term_rows) == 28 and sorted(terms) == sorted(r[0] for r in z)
     and all(a in terms and b in terms for a, b in REPLACED.items()),
     '3 paths, 17 + 2 + 4 edits, 28 close-out edits (3 of them replaced by others) and one condition for each, each found once in the record')
start = {k: raw(os.path.join(root, p)) for k, p in paths.items()}
if mode in ('closeout', 'close'):
    for k in docs2:
        now, base = blob(lf(start[k])), given.get(k, WANT[k][0])
        test(now == base, k, 'is as expected before the close-out; blob, LF form', now)
    out = closing(start)
    for i, k, o, n in close: print('condition', i + ':', terms[i][0], '|| shown by:', terms[i][1])
    if not given: compare(out, 4, 'close', docs2)
    print('after the close-out, LF form:', ' '.join('%s=%s' % (k, blob(lf(out[k]))) for k in docs2))
    if mode == 'close' and not bad: store(out, docs2)
elif mode == 'applied':
    for i, k, o, n in edits: test((lf(start[k]).count(o), lf(start[k]).count(n)) == (n.count(o), 1), i, k, 'old text gone (%s: stays), new text once' % ', '.join(ADDS))
    compare(start, 2, 'end', docs)
    marks(start, 'end')
else:
    compare(start, 0, 'start', docs)
    marks(start, 'start')
    for i, k, o, n in edits: test(lf(start[k]).count(o) == 1 and (n.count(o) == 1) == (i in ADDS), i, k, 'old text stands exactly once at the start')
    end = run(start, edits, True)
    test(run(start, edits[::-1], False) == end, 'reverse order gives the same texts')
    compare(end, 2, 'end', docs)
    marks(end, 'end')
    compare(closing(end), 4, 'close', docs)
    if mode == 'apply' and not bad: store(end, docs)
print('mode', mode, 'edits', len(edits), 'close-out', len(close), 'bad', bad)
sys.exit(1 if bad else 0)
~~~

**To apply:** `python -I -X utf8 -B cr026.py <repository root> apply`, from the folder that holds the script. Afterwards `applied` reads the documents back. **At the close:** `closeout`, then `close` (the addition, "How the close-out is run"). Three of the close-out edits are replaced by others of that addition (the constant `REPLACED`); the script reads them and does not apply them.

### The blobs

`git hash-object` gives the same values: the LF form is what Git stores (`git ls-files -s` after `git add`), the working copy is the file with its CRLF line ends (`git hash-object --no-filters <path>`).

| Document | At the start (`839f90fb`), LF form | After `apply`, LF form | After `apply`, working copy | After `close`, LF form | After `close`, working copy |
|----------|-------------------------------------|------------------------|-----------------------------|------------------------|-----------------------------|
| `CNTR-MODERNIZATION-004` | `9719b3b262197203c4c151d89cc5ec3122e00283` | `3ebbbe87cafa8e77a39791df51ad9e6704ec4a10` | `e4cdc06e7b10f64faee3bb0b1c2f5681be8ab47f` | `aeaed3f62ff5e11065e74adab5f962976176ae10` | `606a593076d5599087f36e438b3b7bf8d1fe43a4` |
| `CNTR-MODERNIZATION-005` | `024056def3d6d42e6dd4a4f36efd2ef7b89574dd` | `dc4d4fa2523c845a35796371f35194f6cc1dbbf8` | `8e7621281cd97dc140490a30699bfdc2e6f281eb` | `8aa8b93aa2006dcf1e914d2be4e9ce04c9c8bfde` | `bf51a9f4556a2275bcfee5dcb8465ecc126a4075` |
| `DES-MODERNIZATION-005` | `6709b18dcbaabf360da96e6ec6c65f6f7404816c` | `dfd37397d623a971606eebab1f3b1b4af6a6277b` | `a45a15aeea8c4e8b187a635da49111040cf90119` | `f6af35672b0888f4441b2c8c27b9f6218be0ceb8` | `62bc560a3bc90b535455cffc8fd8a1df05fb795b` |

The blobs after `close` are those of the 25 close-out edits that are applied since the addition at the close of story U-089; those of the nine edits written before the build were, in LF form, `de493d63…`, `8aa8b93a…` and `8e15edb2…`. The columns before them are as they were.

### The output

**Run again at the close of story U-089, with the script as it stands** (the runs of the first part had the same edits before the build and nine close-out edits). On fresh copies of the three documents as `839f90fb` has them, with their CRLF line ends, in a folder outside every repository: `check`; `apply`; `applied`; `check` again, which must be `BAD` (the old texts are gone); `closeout`; `close`. On fresh copies as `HEAD` has them, which is the state the first part left: `applied`, `closeout` and `close`; the three printed what they printed on the first copies, line for line. A second `close` there ends with exit 1 and writes nothing. The bytes of each closed copy were hashed with `git hash-object --no-filters`, as they are and in LF form, and give the script's figures. **Two failures of writing were made** in the mode `close`: with the second document read-only, and with the second replacement made to fail; in both the script ended with exit 1 and its `BAD writing failed` line, without a traceback, the three copies had their blobs of before, and no file `.cr026-new` was left.

**On the repository, with this record in its place, `applied` and `closeout` were run, which write nothing:** both ended in `bad 0`, and their output was that of the copies, line for line. `check` belongs to the state before the first part and was run on the repository then. `close` was not run on the repository; that is the orchestrator's.

`check` (on the copies as `839f90fb` has them):

~~~text
ok  3 paths, 17 + 2 + 4 edits, 28 close-out edits (3 of them replaced by others) and one condition for each, each found once in the record
ok  CNTR-004 start blob, LF form 9719b3b262197203c4c151d89cc5ec3122e00283
ok  CNTR-004 start blob, working copy (crlf) 989a631f4d161ffbcff7d2d38dd14874afcd61e0
ok  CNTR-005 start blob, LF form 024056def3d6d42e6dd4a4f36efd2ef7b89574dd
ok  CNTR-005 start blob, working copy (crlf) ac94ed509789093446dc7865b07f6801d78a8c39
ok  DES-005 start blob, LF form 6709b18dcbaabf360da96e6ec6c65f6f7404816c
ok  DES-005 start blob, working copy (crlf) 29e589a427c3e6706263a3e4335c720cbe37a79c
ok  start: CR-018 X-6 finds its old text once
ok  start: current versions v8, v9 of CNTR-004; v1 of CNTR-005: 1 0 1
ok  start: the first key and the bullet's title in CNTR-004; the open decision in CNTR-005; the first test class in DES-005; CR-026 in the three: 0 0 1 0 0 0 0
ok  start: marks of open code (CNTR-004, CNTR-005, DES-005): 0 0 0
ok  G-1 CNTR-004 old text stands exactly once at the start
ok  G-2 CNTR-004 old text stands exactly once at the start
ok  G-3 CNTR-004 old text stands exactly once at the start
ok  G-4 CNTR-004 old text stands exactly once at the start
ok  G-5 CNTR-004 old text stands exactly once at the start
ok  G-6 CNTR-004 old text stands exactly once at the start
ok  G-7 CNTR-004 old text stands exactly once at the start
ok  G-8 CNTR-004 old text stands exactly once at the start
ok  G-9 CNTR-004 old text stands exactly once at the start
ok  G-10 CNTR-004 old text stands exactly once at the start
ok  G-11 CNTR-004 old text stands exactly once at the start
ok  G-12 CNTR-004 old text stands exactly once at the start
ok  G-13 CNTR-004 old text stands exactly once at the start
ok  G-14 CNTR-004 old text stands exactly once at the start
ok  G-15 CNTR-004 old text stands exactly once at the start
ok  G-16 CNTR-004 old text stands exactly once at the start
ok  G-17 CNTR-004 old text stands exactly once at the start
ok  E-1 CNTR-005 old text stands exactly once at the start
ok  E-2 CNTR-005 old text stands exactly once at the start
ok  O-1 DES-005 old text stands exactly once at the start
ok  O-2 DES-005 old text stands exactly once at the start
ok  O-3 DES-005 old text stands exactly once at the start
ok  O-4 DES-005 old text stands exactly once at the start
ok  G-1 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-2 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-3 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-4 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-5 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-6 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-7 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-8 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-9 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-10 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-11 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-12 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-13 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-14 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-15 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-16 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  G-17 CNTR-004 old at start 1, old before 1, new before 0; old after 1, new after 1
ok  E-1 CNTR-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  E-2 CNTR-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  O-1 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  O-2 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  O-3 DES-005 old at start 1, old before 1, new before 0; old after 1, new after 1
ok  O-4 DES-005 old at start 1, old before 1, new before 0; old after 1, new after 1
ok  reverse order gives the same texts
ok  CNTR-004 end blob, LF form 3ebbbe87cafa8e77a39791df51ad9e6704ec4a10
ok  CNTR-004 end blob, working copy (crlf) e4cdc06e7b10f64faee3bb0b1c2f5681be8ab47f
ok  CNTR-005 end blob, LF form dc4d4fa2523c845a35796371f35194f6cc1dbbf8
ok  CNTR-005 end blob, working copy (crlf) 8e7621281cd97dc140490a30699bfdc2e6f281eb
ok  DES-005 end blob, LF form dfd37397d623a971606eebab1f3b1b4af6a6277b
ok  DES-005 end blob, working copy (crlf) a45a15aeea8c4e8b187a635da49111040cf90119
ok  end: CR-018 X-6 finds its old text once
ok  end: current versions v8, v9 of CNTR-004; v1 of CNTR-005: 0 1 1
ok  end: the first key and the bullet's title in CNTR-004; the open decision in CNTR-005; the first test class in DES-005; CR-026 in the three: 1 8 0 1 16 2 4
ok  end: marks of open code (CNTR-004, CNTR-005, DES-005): 5 1 4
ok  Z-1 CNTR-004 old before the close-out 1, old before 1, new before 1; old after 0, new after 1
ok  Z-4 CNTR-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-6 DES-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-7 DES-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-8 DES-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-9 DES-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-10 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-11 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-12 DES-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-13 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-14 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 1, new after 1
ok  Z-15 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-16 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 1, new after 1
ok  Z-17 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-18 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-19 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-20 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-21 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-22 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-23 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-24 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 1, new after 1
ok  Z-25 DES-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-26 DES-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-27 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-28 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  close-out: reverse order gives the same texts
ok  close: CR-018 X-6 finds its old text once
ok  close: current versions v8, v9 of CNTR-004; v1 of CNTR-005: 0 1 1
ok  close: the first key and the bullet's title in CNTR-004; the open decision in CNTR-005; the first test class in DES-005; CR-026 in the three: 1 8 0 1 15 2 4
ok  close: marks of open code (CNTR-004, CNTR-005, DES-005): 0 0 0
ok  CNTR-004 close blob, LF form aeaed3f62ff5e11065e74adab5f962976176ae10
ok  CNTR-004 close blob, working copy (crlf) 606a593076d5599087f36e438b3b7bf8d1fe43a4
ok  CNTR-005 close blob, LF form 8aa8b93aa2006dcf1e914d2be4e9ce04c9c8bfde
ok  CNTR-005 close blob, working copy (crlf) bf51a9f4556a2275bcfee5dcb8465ecc126a4075
ok  DES-005 close blob, LF form f6af35672b0888f4441b2c8c27b9f6218be0ceb8
ok  DES-005 close blob, working copy (crlf) 62bc560a3bc90b535455cffc8fd8a1df05fb795b
mode check edits 23 close-out 25 bad 0
~~~

`apply` (the lines after those of `check`):

~~~text
written: CNTR-004 new blob, LF form 3ebbbe87cafa8e77a39791df51ad9e6704ec4a10 ; working copy e4cdc06e7b10f64faee3bb0b1c2f5681be8ab47f
written: CNTR-005 new blob, LF form dc4d4fa2523c845a35796371f35194f6cc1dbbf8 ; working copy 8e7621281cd97dc140490a30699bfdc2e6f281eb
written: DES-005 new blob, LF form dfd37397d623a971606eebab1f3b1b4af6a6277b ; working copy a45a15aeea8c4e8b187a635da49111040cf90119
written: 3 documents
mode apply edits 23 close-out 25 bad 0
~~~

`applied`:

~~~text
ok  3 paths, 17 + 2 + 4 edits, 28 close-out edits (3 of them replaced by others) and one condition for each, each found once in the record
ok  G-1 CNTR-004 old text gone (G-17, O-3, O-4: stays), new text once
ok  G-2 CNTR-004 old text gone (G-17, O-3, O-4: stays), new text once
ok  G-3 CNTR-004 old text gone (G-17, O-3, O-4: stays), new text once
ok  G-4 CNTR-004 old text gone (G-17, O-3, O-4: stays), new text once
ok  G-5 CNTR-004 old text gone (G-17, O-3, O-4: stays), new text once
ok  G-6 CNTR-004 old text gone (G-17, O-3, O-4: stays), new text once
ok  G-7 CNTR-004 old text gone (G-17, O-3, O-4: stays), new text once
ok  G-8 CNTR-004 old text gone (G-17, O-3, O-4: stays), new text once
ok  G-9 CNTR-004 old text gone (G-17, O-3, O-4: stays), new text once
ok  G-10 CNTR-004 old text gone (G-17, O-3, O-4: stays), new text once
ok  G-11 CNTR-004 old text gone (G-17, O-3, O-4: stays), new text once
ok  G-12 CNTR-004 old text gone (G-17, O-3, O-4: stays), new text once
ok  G-13 CNTR-004 old text gone (G-17, O-3, O-4: stays), new text once
ok  G-14 CNTR-004 old text gone (G-17, O-3, O-4: stays), new text once
ok  G-15 CNTR-004 old text gone (G-17, O-3, O-4: stays), new text once
ok  G-16 CNTR-004 old text gone (G-17, O-3, O-4: stays), new text once
ok  G-17 CNTR-004 old text gone (G-17, O-3, O-4: stays), new text once
ok  E-1 CNTR-005 old text gone (G-17, O-3, O-4: stays), new text once
ok  E-2 CNTR-005 old text gone (G-17, O-3, O-4: stays), new text once
ok  O-1 DES-005 old text gone (G-17, O-3, O-4: stays), new text once
ok  O-2 DES-005 old text gone (G-17, O-3, O-4: stays), new text once
ok  O-3 DES-005 old text gone (G-17, O-3, O-4: stays), new text once
ok  O-4 DES-005 old text gone (G-17, O-3, O-4: stays), new text once
ok  CNTR-004 end blob, LF form 3ebbbe87cafa8e77a39791df51ad9e6704ec4a10
ok  CNTR-004 end blob, working copy (crlf) e4cdc06e7b10f64faee3bb0b1c2f5681be8ab47f
ok  CNTR-005 end blob, LF form dc4d4fa2523c845a35796371f35194f6cc1dbbf8
ok  CNTR-005 end blob, working copy (crlf) 8e7621281cd97dc140490a30699bfdc2e6f281eb
ok  DES-005 end blob, LF form dfd37397d623a971606eebab1f3b1b4af6a6277b
ok  DES-005 end blob, working copy (crlf) a45a15aeea8c4e8b187a635da49111040cf90119
ok  end: CR-018 X-6 finds its old text once
ok  end: current versions v8, v9 of CNTR-004; v1 of CNTR-005: 0 1 1
ok  end: the first key and the bullet's title in CNTR-004; the open decision in CNTR-005; the first test class in DES-005; CR-026 in the three: 1 8 0 1 16 2 4
ok  end: marks of open code (CNTR-004, CNTR-005, DES-005): 5 1 4
mode applied edits 23 close-out 25 bad 0
~~~

`check` a second time, on the applied copies: exit 1, with 89 lines `BAD` (each old text is gone, and the blobs are not those of the start); its last line is `mode check edits 23 close-out 25 bad 89`.

`closeout`:

~~~text
ok  3 paths, 17 + 2 + 4 edits, 28 close-out edits (3 of them replaced by others) and one condition for each, each found once in the record
ok  CNTR-004 is as expected before the close-out; blob, LF form 3ebbbe87cafa8e77a39791df51ad9e6704ec4a10
ok  CNTR-005 is as expected before the close-out; blob, LF form dc4d4fa2523c845a35796371f35194f6cc1dbbf8
ok  DES-005 is as expected before the close-out; blob, LF form dfd37397d623a971606eebab1f3b1b4af6a6277b
ok  Z-1 CNTR-004 old before the close-out 1, old before 1, new before 1; old after 0, new after 1
ok  Z-4 CNTR-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-6 DES-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-7 DES-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-8 DES-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-9 DES-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-10 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-11 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-12 DES-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-13 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-14 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 1, new after 1
ok  Z-15 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-16 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 1, new after 1
ok  Z-17 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-18 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-19 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-20 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-21 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-22 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-23 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-24 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 1, new after 1
ok  Z-25 DES-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-26 DES-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-27 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-28 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  close-out: reverse order gives the same texts
ok  close: CR-018 X-6 finds its old text once
ok  close: current versions v8, v9 of CNTR-004; v1 of CNTR-005: 0 1 1
ok  close: the first key and the bullet's title in CNTR-004; the open decision in CNTR-005; the first test class in DES-005; CR-026 in the three: 1 8 0 1 15 2 4
ok  close: marks of open code (CNTR-004, CNTR-005, DES-005): 0 0 0
condition Z-1: The code does what the bullet "One notification after a day of failed automatic backups", the sentences of Rule 4b and Rule 9, the sentence on the count in "What the worker does when its job is cancelled", the changed "Known gap" and the two places of the refusal's bullet say. One place in `doWork` hands every returned result of an active job to the count; one post; five keys; the 24 hours a constant; the restore, the retry rule, the turn, the fetch, the screen, the mail transport and the scheduler unchanged || shown by: Searches 1 to 11, 14 to 16 and 18 print the lines of the table; "not touched" prints nothing; the end gate has 0 failed tests. **A second line for search 2 or search 7, or a line under "not touched", stops the close-out:** the bullet's "once", "one post" and "a restore does not count" are then no longer read
condition Z-4: A failed backup that a broadcast started is not counted, and a complete one ends the stretch || shown by: Search 17 prints 1 line for each name; the end gate has 0 failed tests
condition Z-6: As Z-3, for the row's list "Not shown by any of them" || shown by: As Z-3
condition Z-7: The notification was not seen on a device, and the device record says what was seen of the count || shown by: "The device record" above. If the notification was seen on a device, this edit is replaced by an addition
condition Z-8: As Z-1 || shown by: As Z-1
condition Z-9: The post is made directly by the worker's side, not by a foreground request || shown by: Search 7 prints 1 line, in `BackupFailureNotice.kt`; "not touched" prints nothing
condition Z-10: As Z-1; the close corrects and adds what item 8 names || shown by: "The conditions of the close-out table, at `e3c39fe0`" below: all hold; the edits Z-13 to Z-24, Z-27 and Z-28 are applied by the same run
condition Z-11: The 56 tests exist under their planned names in three classes and passed in the end gate; none was dropped or added, and two were changed as ruled (C24 by 232 (1), N12 by 234 (1)); each of the 41 injections matches; lint has nothing for the post; the notification was seen by nobody || shown by: Holds: count A 36, 18, 2; `I6-gate.txt`; `mutation-log.md`, 41 lines; the log's table with the 56 names; `lint.txt`; `device-check.txt`
condition Z-12: As Z-11 || shown by: As Z-11
condition Z-13: The bullet has thirteen limits after the close || shown by: Z-24 is applied by the same run
condition Z-14: The job is asked once, before the count || shown by: Holds: search 6 (`BackupWorker.kt:144`)
condition Z-15: As Z-14 || shown by: As Z-14
condition Z-16: Reset removes no notification; a complete backup removes it whether a stretch is stored or not || shown by: Holds: read (`BackupFailureNotice.kt:101-107`; `MainSettings.java:82`, `:94`)
condition Z-17: The public version is built from the title and the icon || shown by: Holds: read (`BackupFailureNotice.kt:162-165`)
condition Z-18: The note follows every post that does not throw || shown by: Holds: read (`BackupFailureNotice.kt:129-137`)
condition Z-19: A content trigger replaces an `INCOMING` backup that waits for its delay || shown by: Holds: read (`WorkManagerScheduler.kt:155-163`)
condition Z-20: The delays, the waits and the trigger's interval are those of the text; nothing under `scheduler` changed in the story || shown by: Holds: read; "not touched" prints nothing
condition Z-21: The post stands before the note || shown by: Holds: read (`BackupFailureNotice.kt:130`, `:137`)
condition Z-22: The app's backup rules leave out two files, and not the settings || shown by: Holds: read (`backup_descriptor.xml`)
condition Z-23: The switch-off writes with `apply()` || shown by: Holds: read (`clearFailureStretchLater`)
condition Z-24: A backup without rows ends in success without a call to the server || shown by: Holds: read (`BackupWorker.kt:343-351`)
condition Z-25: N12 reads the flag || shown by: Holds: `BackupFailureNotificationTest.kt:165`; `M-41.txt`
condition Z-26: None of the cases it names has a test || shown by: Holds: read in the three test classes
condition Z-27: The depth check ran a clock that is set forward || shown by: Holds: its report, section 2
condition Z-28: Rulings 230 to 237 are in the story || shown by: Holds: read at `e3c39fe0`
ok  CNTR-004 close blob, LF form aeaed3f62ff5e11065e74adab5f962976176ae10
ok  CNTR-004 close blob, working copy (crlf) 606a593076d5599087f36e438b3b7bf8d1fe43a4
ok  CNTR-005 close blob, LF form 8aa8b93aa2006dcf1e914d2be4e9ce04c9c8bfde
ok  CNTR-005 close blob, working copy (crlf) bf51a9f4556a2275bcfee5dcb8465ecc126a4075
ok  DES-005 close blob, LF form f6af35672b0888f4441b2c8c27b9f6218be0ceb8
ok  DES-005 close blob, working copy (crlf) 62bc560a3bc90b535455cffc8fd8a1df05fb795b
after the close-out, LF form: CNTR-004=aeaed3f62ff5e11065e74adab5f962976176ae10 CNTR-005=8aa8b93aa2006dcf1e914d2be4e9ce04c9c8bfde DES-005=f6af35672b0888f4441b2c8c27b9f6218be0ceb8
mode closeout edits 23 close-out 25 bad 0
~~~

`close` (the lines after those of `closeout`):

~~~text
written: CNTR-004 new blob, LF form aeaed3f62ff5e11065e74adab5f962976176ae10 ; working copy 606a593076d5599087f36e438b3b7bf8d1fe43a4
written: CNTR-005 new blob, LF form 8aa8b93aa2006dcf1e914d2be4e9ce04c9c8bfde ; working copy bf51a9f4556a2275bcfee5dcb8465ecc126a4075
written: DES-005 new blob, LF form f6af35672b0888f4441b2c8c27b9f6218be0ceb8 ; working copy 62bc560a3bc90b535455cffc8fd8a1df05fb795b
written: 3 documents
mode close edits 23 close-out 25 bad 0
~~~

---

## A reading of the contracts as amended

Read once more as a whole, after the edits, on the applied copies: CNTR-MODERNIZATION-004 from "Versioning" to the end of "Error Handling" and its Notes; CNTR-MODERNIZATION-005's "Error Handling"; DES-MODERNIZATION-005's Design Validation table and its last paragraphs.

1. **One rule, said once.** The rule stands in the new bullet of CNTR-MODERNIZATION-004. Rule 4b, Rule 9, "What the worker does when its job is cancelled", "Known gap", the two places of the refusal's bullet and CNTR-MODERNIZATION-005 each say one consequence and point to the bullet. None restates the 24 hours or the condition for the post.
2. **No two sentences disagree** on: which types are counted (`INCOMING`, `REGULAR`: the bullet, "Known gap", CNTR-MODERNIZATION-005, the row); what ends a stretch (the bullet (1), CNTR-MODERNIZATION-005, the row, the design's note); a result of a cancelled job (the bullet, G-13); the switch-off (Rule 4b, the bullet, limit (11)); Reset and the disconnect (the bullet, Rule 4b's limit (3)).
3. **Sentences that stay as they are, and were looked at:** INV-1 to INV-4 and the unique-work table (no request and no enqueue changes); "Cancellation is terminal, not failure" (`:362`); "Process death is not an error … No restart machinery in the worker" (`:361`: the stretch is a stored value that a later attempt reads; nothing restarts); the caller note (`:54`: `App`'s new call is to the worker's side, not to the port); Rule 4b's sentence "`BackupType.isBackground()` is also true for `BROADCAST_INTENT`, so it is not the test for this rule", which holds for the count as well (the planned `count` compares the two types by name: **read** in the plan's section 3.2); "No silent swallowing across the port (target; not met today …)" (`:360`: still not met; the notification is not the port's `Failed` state); CNTR-MODERNIZATION-006's "Automatic backups are not shown".
4. **The earlier versions' texts are not changed:** the changelog entries of v1 to v8, the bullets of the earlier versions under "Versioning" (three of them get the next label), and every "What was shown" of an earlier story.
5. **What a reader could still take for more than is true,** and where the text stops it: "failed for a day" (limits (1) and (3)); "complete" (limits (2), (6) and (7)); "once" (limits (4) and (5)); "Last complete backup:" beside the time of an attempt that was refused for another kind (the sentence on the attempt that posts; SC-8); "the owner is told" while notifications are not allowed (WA-2, in the head of that part).
6. **The second reader's other candidates** ("Evidence"), each read by the author at its place. (a) "A quiet run", "a quiet backup" in the refusal's bullet of CNTR-MODERNIZATION-004 (`:359`) and in the row of story U-088 (DES-MODERNIZATION-005 `:394`): the word names the runs that the screen did not start, by what they return at a refusal. After the story two of the three types can end in a notification and the third cannot; the word says nothing of that, and the new bullet does not use it. Not edited. (b) DES-MODERNIZATION-005 `:131` ("the worker is a thin adapter that calls core logic and reports progress"), `:220-221` ("the worker owns only threading, lifecycle, constraint/result mapping, and progress emission") and `:269` (the Components row of `BackupWorker`; no row for the new class): these describe the design of the migration and have not followed the turn of Rule 9, the marks or the transports' close either. Not edited; Scope Concern 9. (c) Line references to `BackupWorker.kt` in CNTR-MODERNIZATION-004 (`:111`, `:161`, `:183`, `:353`) are of an older commit and move again with the story: not this record's subject. (d) CNTR-MODERNIZATION-006 `:187` and `:365-366`: Scope Concern 6.
7. **Before the close** the bullet's last part says that no test of the app has run it, and item K-8 says how the code differs. **After the close** the bullet says which tests passed and what nothing showed; it does not say which test was seen failing.

---

## Cascade Analysis

### Searches

Over the 22 files under `sdlc/artifacts/design` and the 27 under `sdlc/artifacts/requirements` at `839f90fb` (**run**, in Python; without regard to case unless said): "notif" (8 design and contract files; 5 requirements and 3 epics), "POST_NOTIFICATIONS" (2 and 2), "channel" as a word's beginning (7 and 1), "silent" (17 and 13), "quiet" (4 and 0), "no story owns" (1 file: CNTR-MODERNIZATION-004 `:365`, edited by G-14), "not observed" (1 file, 2 lines: `:365`, edited, and CR-018's sentence on story U-073, not touched), and, with a capital, the setting's name "Notifications" (no file), as `isNotificationEnabled` too (no file).

- **Read, of the hits:** every hit in CNTR-MODERNIZATION-004, -005 and -006 and in DES-MODERNIZATION-005; REQ-MODERNIZATION-001 (`:37`, `:117-129`: the permission, its request before the first progress notification, and lint: AC-24 to AC-27); REQ-MODERNIZATION-013, -015, -017 and -018 (the lines of the hits: the foreground notification of a manual backup, the permission prompt, and three sentences that keep "notification behaviour" through that requirement's own change); DES-MODERNIZATION-014 (the lines of the hits) and, of DES-MODERNIZATION-001, -008 and -012, the lines of the hits that also hold "only", "every", "never", "automatic", "background" or "without".
- **Found:** no approved sentence says that the app posts no other notification, or that an automatic backup posts none. One sentence says how the worker shows a notification (DES-MODERNIZATION-005 `:137-138`; edit O-4). "quiet" stands in CNTR-MODERNIZATION-004 and DES-MODERNIZATION-005 for a run that the screen did not start, and in two other designs for unrelated things. **No requirement becomes untrue.** The setting "Notifications" is in no approved document.
- **Not opened:** the three epics with hits; the hits for "silent", which were looked at by file and count only (the word stands for failures that are swallowed, in other domains).
- **No requirement of `type: standard`** is in the workspace (**the plan's reading**, its section 13, item 11; not searched again).

### Stories and work items

| Item | What this record means for it |
|------|-------------------------------|
| Story U-089 | Its start condition 3 is met when this record is `implemented`. Its IC-5 is checked against the sentences as this record words them. Its plan gets the blobs by an amendment (ruling 231 (10)), and the correction of test C24 (Scope Concern 1) |
| Story U-073 (the libraries) | The plan's hand-over 5: three things of the libraries' present versions that the count rests on (two retries are equal; `NotificationManagerCompat.from` takes the manager of the context it is given; the channel question answers `null` below API 26), and lint's rule. CR-018's X-6 stays open |
| The later story on the screen (PO-P) | WA-2 (the main screen while notifications are not allowed), WA-3 (the setting without effect), the stretch on the main screen, a notification that stays after Reset |
| BUG-032, item 4 | Its open decision is answered for now by WA-4 (CNTR-MODERNIZATION-005, E-2). Limit (2)'s cure (a mark in the result when SMS were left) is its addendum and is not built |
| BUG-061, item 5 | The stored text of a failed quiet backup is still read by nothing (G-10) |
| BUG-033 | The disconnect without the settings event: G-8 says what it does to the stretch |
| BUG-052 | Limit (7) |

### Hand-overs (the orchestrator writes them; no story is edited by this record)

1. **To the product owner,** with the story's questions: WA-1 to WA-5; SC-8 (the bullet's sentence on the attempt that posts); SC-10 (limit (3)); SC-11 (the rule that counts starts; the changelog entry names it); B-5 (limit (2)).
2. **To the planner of story U-089:** Scope Concerns 1 and 2.
3. **To the close of story U-089:** the close-out table; the addition at the close.

### Affected In-Progress Work

Story U-089 is the only work item in progress; its build has not started. No other record is open against the three documents but CR-018's X-6.

---

## Plan

1. The review of this record.
2. The orchestrator's rulings on the Scope Concerns.
3. `apply`, the commit, `status: implemented`.
4. At the story's close: the conditions, the addition, `close`.

### Fix Checklist

- [ ] The 23 edits applied by the script; `applied` prints no `BAD`; the three blobs are those of "The blobs"
- [ ] CNTR-MODERNIZATION-004 says v9; CNTR-MODERNIZATION-005 says v1
- [ ] The plan of story U-089 amended with the three blobs
- [ ] At the close: every row of the close-out table holds; the addition is written; `close` applied; the marks of open code are those of the start again

---

## Scope Concerns

For the orchestrator. Each was written to the decision as approved; none was resolved silently. **Ruling 232 has ruled all nine** ("Second round" has the ruling beside each); the table stands as it was written for the first round.

| # | Concern | Options | Recommendation |
|---|---------|---------|----------------|
| 1 | **Test C24 of the plan expects a time that its own bench does not produce** (**read**; not run). `successReturnedByACancelledAttempt_endsNoStretch` calls `aDayOfFailures()`, which gives up at T+25 h and asserts `@T+25h` itself, and then expects `shown=… @T+24h since=T+0h told=true`. The class's own constant for the same state has `@T+25h`, and the tool's expected values for this test under two faults have `@T+25h` too. By reading, the test fails on the complete change at its own line. The plan's model reported no failing test in the final state; the model holds the failing values against the tests' text, not the expected ones | (a) an amendment of the plan corrects the expected text before the build; (b) the build finds it at its step I3 and stops by its decision table | (a). The close-out table treats that correction as no change of what the test asserts |
| 2 | **The switch-off forgets the stretch with `apply()`** (the planned `clearFailureStretchLater`; chosen because the event is handled on the main thread, where a `commit()` trips the app's thread policy: the plan's section 2.2). A process that ends before the file is written keeps the old stretch, and the note if there was one. The plan's table of orders (its section 3.3) has five process ends and not this one. **Reasoned by this record's author; not in the story or the plan.** It stands in the bullet as limit (11), with those words | (a) limit (11) stays as written; (b) the planner confirms or corrects it, and the bullet follows by an addition; (c) it is struck from the contract and left to the plan | (b), with (a) until then |
| 3 | **Three sentences of the bullet state something that is the product owner's and unanswered:** the times that the posting attempt has just written (SC-8), limit (3) (SC-10), and, in the changelog entry only, the rule that counts starts (SC-11). Each says so. An answer that changes the rule changes the bullet by a new record | — | No ruling needed now |
| 4 | **"Every reason counts" has one edge that the story's AC-2 (a) does not name:** a failure before the attempt has begun its work is not counted (the planned `count` asks `didBackup`). For an automatic backup only an unexpected exception between the head of `doWork` and `attempt.begin` could be one (**read**). The bullet names it. The plan's test for an unexpected exception throws at the upload, behind that point | (a) as written; (b) the plan counts such a failure too (the rule then cannot rest on the record alone) | (a) |
| 5 | **CNTR-MODERNIZATION-005's sentence before the bracket is not changed:** "any failure of the enqueued backup … is surfaced through the app's own notification/state channels". The story's C-4 and the plan's row replace the open decision only. With WA-4 the sentence is a target that the app does not meet for such a backup, by an assumption and no longer by an open question | (a) as written: the bracket says "Not met" and why; (b) the sentence is reworded when the product owner has answered WA-4 | (a) now, (b) with the answer |
| 6 | **CNTR-MODERNIZATION-006 is not edited** (the story: it "does not change"; ruling 231 (10) names three documents). Its sentences stay true as sentences about the screen's state. Two places can still mislead a reader after the story: the bold words "Automatic backups are not shown" (`:187`) read alone, and the pointer "("Automatic backups are not shown" stands; story U-089)" (`:365-366`), which does not say that story U-089 tells the owner by a notification and shows nothing of the refusal | (a) as it is; (b) one clause there, by a ruling that adds the document to this record | (a) |
| 7 | **The story's limit 2, second half** (an MMS whose addresses cannot be read is passed over, and the backup counts as complete; BUG-053) is not in the bullet's limit (2): this record did not read that code, and did not repeat it from the story | (a) left to the story; (b) added after a reading | (a) |
| 9 | **Edit O-4 is not in the plan's section 11 or in the story's table.** It adds a bracket to DES-MODERNIZATION-005 `:137-138`, the one approved sentence that says how the worker shows a notification. Three further sentences of that design (`:131`, `:220-221`, `:269`) describe the worker as a thin adapter that only maps results and emits progress, and its Components table has no row for the new class; they were already incomplete before this story and are not edited | (a) O-4 as written, the three others left; (b) O-4 dropped (the script's counts change by one edit and one close-out edit); (c) the Components table gets a row for `BackupFailureNotice`, and for `BackupTurn` with it | (a) |
| 8 | **The story's C-1 words are narrowed in three places** ("once per stretch"; "a complete backup of any type ends it"; "The attempt's result does not depend on it"), each by the plan's own check of its code. The decisions PO-Y and ruling 231 (2) are not changed by it; the bullet says the condition beside the decision | — | Named so that the difference from the story's table is seen |

---

## Not verified

1. **No code of story U-089 was compiled or run for this record, and no test.** Every sentence on what the code does is read from the plan's text of the planned code; the planner compiled that code outside the app and ran no test of the app.
2. **What the planned tests show is derived, not run.** This record read each test's calls and asserting lines; it did not check the plan's table "first failing line in" or its 40 failing sets, and it repeats neither.
3. **The plan was not read in full:** not its section 1, 9, 14 and 15, not the bench's function bodies beyond `aDayOfFailures`, `ended`, `completes` and `lockScreen`, not the tool (its expected values were read for test C24 only), not the list of injections beyond the tables of section 6, not the steps I0 to I5.
4. **The story was read in parts:** its bound decisions, AC-1 to AC-7, the head of AC-8, AC-10 and AC-11, the integration criteria, the start conditions, the facts, "When it comes", the stated limits, the plan obligations, the ruled scope concerns, the working assumptions, "Not Verified", the hand-overs, "For the change record", the Implementation Notes and the three addenda. Not read: its head down to "Source and scope", the table of injections in AC-8, AC-9, and "Affected Code" to "Platform Work Breakdown".
5. **The platform:** what a locked screen shows; what an opened notification shows; that a tap removes a notification that is set to go at a tap; that a second post under the same id takes the place of the first and, set to alert once, stays without a sound; that a notification outlives the process and not a restart; the channel's sound; what `areNotificationsEnabled()` answers while the permission is refused; that pending `apply()` writes are finished when an activity stops. General knowledge; read in no class file by this record.
6. **The libraries:** that two `Result.retry()` are equal and what `NotificationManagerCompat` asks are the plan's readings of class files, not read again.
7. **Limit (4), limit (11) and the first moment of limit (8)** are reasoned from the order of statements.
8. **Lint** was not run (ruling 231 (8) places it after the build).
9. **What the author read of the documents, and what a second reader read.** The author read in full at `839f90fb`: CNTR-MODERNIZATION-005. Of CNTR-MODERNIZATION-004 the author read for this record: the head of Versioning and of the changelog; Rule 4b; the end of Rule 9; of Error Handling the bullet "A message the mail server refuses" (its sentences on a second pass, "The result", the accepted limits, the end), the two bullets behind it, "What the worker does when its job is cancelled" at the edited sentence, and "Known gap"; the Notes; and every line that a search for "notif", "U-089", "tells nobody", "tells the owner", "Nothing tells", "nobody" and "No story owns" found. Of DES-MODERNIZATION-005: `:126-138`, `:216-221`, `:263-272`, the Design Validation table's row heads and the row of story U-088, `:426-434`, the last paragraphs. Of CNTR-MODERNIZATION-006: `:185-190` and `:355-366`. **The rest of those three documents was read by the second reader only** ("Evidence"); a sentence that this reader passed over and that no search found is not ruled out. The other approved documents: by the searches of "Cascade Analysis". `receiver/BackupBroadcastReceiver.java` was read for its gate and its one call; `scheduler/WorkManagerScheduler.kt` was not opened: no edit of this record says anything of it.
10. **The decision appendix, BUG-032, BUG-051 and BUG-061** were not opened for this record: what it says of PO-V, PO-Y, PO-K and of those items is the story's.
11. **The script on the repository** ran in the mode `check` only. `apply` ran on copies.

---

## Artifacts Consulted

| Artifact | Used for |
|----------|----------|
| `sdlc/artifacts/build/sprints/sprint-025/U-089/plan.md` (blob `d1d6248d56e2d4e6be99c10459eea0f7049839fe`) | The planned code and tests; section 11's rows; the limits; the scope concerns |
| `sdlc/artifacts/build/sprints/sprint-025/U-089-the-owner-is-told-when-automatic-backups-have-failed-for-about-a-day.md` | B-1 to B-6; the criteria and Terms; the stated limits; WA-1 to WA-5; C-1 to C-6; rulings 230 and 231; the addenda |
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` (v8, blob `9719b3b262197203c4c151d89cc5ec3122e00283`) | Edited |
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-005-backup-broadcast.md` (v1, blob `024056def3d6d42e6dd4a4f36efd2ef7b89574dd`) | Edited |
| `sdlc/artifacts/design/modernization/DES-MODERNIZATION-005-workmanager-scheduler-design.md` (blob `6709b18dcbaabf360da96e6ec6c65f6f7404816c`) | Edited |
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-006-sync-state-repository.md` (blob `a89a49cf01f87fb73da5d52de94f03f7be423a2c`) | Looked at; not edited |
| `sdlc/artifacts/requirements/modernization/REQ-MODERNIZATION-001-restore-play-store-eligibility.md` | AC-24 to AC-27 |
| `sdlc/artifacts/build/change-records/CR-025-a-refused-message-holds-back-only-its-own-kind-before-u-088.md` | The form of this record and of its script; "What story U-089 must find, as built" |
| `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt`, `preferences/DataTypePreferences.java`, `preferences/Preferences.java`, `App.java`, `activity/MainActivity.java`, `activity/fragments/MainSettings.java`, `receiver/BackupBroadcastReceiver.java` at `839f90fb` | The places named under "Evidence" |

---

## Review (2026-12-26)

**Verdict: PASS.** No Blocker. Four Shoulds, seven Coulds, four Observations. This is the first of two passes. Each new sentence of the 23 edits was held against the planned code itself (the plan's `doWork`, `BackupFailureNotice` and the store's block, as its sections 3.1 to 3.3 give them in full) and against the code at `839f90fb` where it speaks of today; none says of the planned code what that code does not do. The Shoulds are one "only" that two cases break, one working assumption that is not named where this record's own table says it is, one sentence on the platform without its word, and one older clause that the new text of the same bracket contradicts. The mechanics hold: all 32 texts apply by text and in both orders, every blob of the table is the one computed, `check` writes nothing, and a failed write leaves all three documents as they were. The record can be approved and applied once each Should is taken or declined with a reason; texts that are taken change the blobs, and `check` and the table are then done again.

Short names as in this record. "The planned code" is the plan's sections 3 to 5; none of it exists, and no test of the app was run for this review either. Line numbers of code are those of `839f90fb`; "the plan, `:n`" is a line of the plan's file.

### Blockers

None.

### Shoulds

| # | Edit | Finding | Expected words |
|---|------|---------|----------------|
| S-1 | G-12, limit (4) | **"which the owner sees a second time only if the first was swiped away meanwhile": two other cases break the "only", and the bullet names both elsewhere.** A notification that the owner has tapped is gone as well ("set to go at a tap"), and so is one after a restart of the phone (limit (5)); a restart is itself a way in which the process ends between the post and the note. In each the next attempt that gives up posts a notification that the owner sees a second time. That a notification which is still shown is replaced without a second sound rests on "alert once", which the planned code sets and the bullet does not say (C-3) | "…, which the owner sees a second time if the first is no longer shown by then (swiped away, tapped, or gone with a restart of the phone); one that is still shown is replaced in its place." |
| S-2 | G-11; G-6, item 5; the table "The working assumptions" | **Limit (8) of the refusal's bullet rests on WA-4 and does not say so.** "…and of a refusal in a backup that a broadcast started nothing" is true only because a failed backup that a broadcast started is not counted, which is working assumption WA-4. This record's table lists the sentence under WA-4 as one that names it, and item 5 of the new changelog entry says of such sentences "each says so". G-14 and E-2 name the assumption for the same fact; G-11 does not | G-11: "…, and of a refusal in a backup that a broadcast started nothing (working assumption WA-4 of story U-089, open to the product owner) (v9, CR-026; …)" |
| S-3 | G-12, "The notification"; "What this bullet rests on" | **"The opened notification shows the whole text" reads as something the platform was seen to do.** The planned code sets the text a second time as the notification's big text (the plan, `:316`); what an opened notification then shows is the platform's. The sentence beside it on the locked screen has its word ("general knowledge; seen by nobody"); this one has none, and the list of what is general knowledge in "What this bullet rests on" does not have it either. The same holds for what a tap does: "is set to go at a tap" is worded rightly, as what the app sets | "The whole text is also set as the notification's big text, which the platform shows when the notification is opened (general knowledge; seen by nobody)." And in the list: "…, what an opened notification shows, …" |
| S-4 | E-2 | **The bracket keeps "nothing observes the end of a run that a broadcast started", and three sentences on says that a complete backup that a broadcast started ends a stretch and removes the notification.** After the story the worker's count looks at the end of every attempt, such a backup's too (the planned `doWork` hands every type to `attemptEnded`, and `completed` acts for any type). In CNTR-MODERNIZATION-004 the same clause got its two words for this reason (G-14: "is not observed by the screen"); here it did not. What follows from the clause stays true: a failure of such a backup shows only in the log and in WorkManager's record | "(Not met on the app's own side: the screen does not observe the end of a run that a broadcast started, and the worker's count takes no failure of it, so a failure shows only in the log and in WorkManager's record; …" |

### Coulds

| # | Edit | Finding | Proposed |
|---|------|---------|----------|
| C-1 | G-12, limit (9) | "every kind reads "not known" until an attempt has gone through it": an attempt that went through the kind and will be retried dates nothing (the planned `count`: `!attempt.failedOtherwise && !willBeRetried`; the planned test N7) | "…until an attempt that was complete, or that gave up on nothing but refusals, has gone through it" |
| C-2 | G-12, "While the app may not post" | "whether the app's channel is blocked … If either answer is "no"": for the second question the answer that stops the post is "yes" | "whether the app's notifications are enabled, and whether the app's channel is not blocked", or "If the first answer is "no" or the second "yes"" |
| C-3 | G-12, "The notification" | Two things that the planned code sets are not in the form: "alert once" (`:319`), on which limit (4) leans, and the notification's time, which is that of the attempt that posts (`:320`) | One clause: "it alerts once, and it carries the time of the attempt that posts it" |
| C-4 | G-12, (3) | "(3) If such a failure gives up, …, the worker posts the notification": the condition "if the app may post" stands five parts later | "…the worker posts the notification, if the app may post (below), and then notes that it has" |
| C-5 | G-12, limit (4) | A third way to a second post, by the same reading: the note is written with a `commit()` whose answer the planned `failed` does not ask; if that write fails, the stretch is posted and not noted | Add: "the same if the write of the note fails" (reasoned; run by nobody), or leave it to the plan |
| C-6 | Z-4 | "one test for each of the two sentences is named in DES-MODERNIZATION-005 §Design Validation": the row describes the two tests and names neither; search 17 has their names | "is described in", or the two names |
| C-7 | G-12, limit (2) | The second half of the story's limit 2 (an MMS whose addresses cannot be read is passed over, and the backup counts as complete: BUG-053) is not in the bullet. Ruling 232 (7) leaves it in the story. Limits (2), (6) and (7) exist to keep "complete" from being read as "everything is backed up", and this is a fourth case of it; neither the author nor this reviewer read that code | After a reading: one clause in limit (7), "…, and an MMS that the converter passes over (BUG-053)" |

### Observations

- **Test C24's wrong value is leaned on by no sentence.** Its expected text has `@T+24h` where the bench's day posts at T+25 h (the plan, `:790-794`, `:1257`; ruling 232 (1)). O-2 and the close-out text name the case ("a success that an attempt whose job is cancelled still returns") and no time; the close-out table treats the correction as no change of what the test asserts.
- **The close-out texts say "assert", "passed" and "shown by no test", and nowhere "seen failing".** The table "What each sentence of the close-out rests on" was held against the code of the planned tests: the 36, 18 and 2 tests are there under the names of search 17 and of the row; each line of the table says what the test's asserting line compares, with the types and attempt numbers that the bench's helpers give (a retry is attempt 1, a give-up attempt 4, a complete backup attempt 0: the plan, `:780-787`).
- **This review's section holds no line of the three forms that the script reads from the record;** the script's own test of its counts proves that at every run.
- **`X6`** stands in the script for CR-018's open close-out edit: at the start, after the edits and after the close-out the script tests that its old text stands once in CNTR-MODERNIZATION-004, and each time it did. Nothing of this record touches that sentence.

### Read and found right

| Text | Against |
|------|---------|
| G-12, the definitions and "What counts", (1) to (4) | The planned `doWork` (the plan, `:132-143`): one place behind `resultOf`, asked only while the job is active, the clock read once there. The planned `count`, `completed` and `failed` (`:238-285`): the kinds are dated first; `successful` ends the stretch for any type and removes the notification whether a stretch is stored or not; a failure needs `didBackup`, one of the two types by name and the setting as it is then; the first failure and a stored time in the future store the time with a `commit()`; the post needs a result that is no retry, 24 hours or more (`now - since < DAY_MS` is false at exactly 24 hours) and no note; the note is written behind the post. `BackupAttempt.successful` (`BW:863`). For an automatic run nothing but an unexpected exception can fail before `attempt.begin` (`BW:133-205`: no foreground request for these types, the setting, the wait for the turn, the setting again). The five departures from the plan's row C-1 are right |
| "The clock"; "Switching off, and Reset"; G-7; G-8 | `since > now` in the planned `failed`; `clearFailureStretchLater` and the `cancel` in `autoBackupSwitchedOff` (`:231-236`, `:457-461`); `rescheduleJobs()` has one caller, the settings event's handler, and one branch for "off" (`App.java:283-290`, `:371-386`); the disconnect stores "off" without the event (Rule 4b, limit (3)) and calls `clearLastSyncData()`, which the plan's edit R-9 widens |
| "The notification"; "While the app may not post"; "The attempt's result" | The planned `notification`, `text` and `mayPost` (`:292-347`): the title, the kinds that are switched on then in the enumeration's order, the medium date and short time, "not known", the last sentence alone with no kind; private visibility and a public version of title and icon; an immutable activity intent without action or extras; auto-cancel; id 3. The channel is the app's one, created with the default importance (`App.java:350-354`). The two questions, the `null` of an unknown channel, the catch of `SecurityException` around the post and the catch of `RuntimeException` around the count. `isNotificationEnabled()` has no caller in the main code (searched). The permission is asked for whenever the main screen is created while it is missing (`MainActivity.java:514-523`) |
| The twelve limits | Each against the planned code or, where it says so, as reasoning. (3): `INCOMING` is enqueued with `REPLACE` (read in the first pass of CR-025). (6): the planned test N6. (8) and (11) are reasoned and say so; (11) is this record's own and is right by the planned `apply()`. The story's ten limits and the plan's A to D each stand where the table "The accepted limits" says, with C-7 for the half that ruling 232 (7) leaves out |
| G-9, G-10, G-13, G-14; G-2 to G-6, G-15 to G-17 | A run that returns no result does not reach the place; the planned `text` is given neither the attempt nor the result; the place asks the job as `rethrowIfCancelled` does; the version bullets keep their texts behind their new labels; K-8 says of today what the code at `839f90fb` does (nothing reads a result: `BW:126-174`) |
| O-2 to O-4 | The row against the planned tests' code, test by test (the plan, `:1028-1341`, `:1418-1604`, `:1666-1681`); the design's one sentence on a notification (`:137-138`) is the only one a search of that document finds |
| The working assumptions | PO-V, PO-Y and PO-K stand as decisions in the head and at the three sentences they decide; WA-1, WA-2 and WA-3 in the heads or sentences of their parts; WA-4 and WA-5 at (1) and (4), in "Known gap", in CNTR-MODERNIZATION-005 and in the design's row and note; story U-088's WA-4 at limit (3). With S-2 for limit (8) |
| The marks of open code | 5, 1 and 4 after the edits, each listed with its place: every one is a mark of this record; none at the start and none after the close-out. K-8 names every edited place of CNTR-MODERNIZATION-004 |
| Completeness | Own searches of CNTR-MODERNIZATION-004, -005 and -006 and of DES-MODERNIZATION-005 for a notification, for "tells nobody", "tells the owner", "nothing tells", "quiet" and "silent", and of CNTR-MODERNIZATION-005 for an automatic backup; REQ-MODERNIZATION-001's criteria 24 to 27 read. No sentence found that becomes untrue and is not edited, except the clause of S-4, which stands inside an edit |

### Script

Taken out of this record and run by a helper agent in a new folder outside every repository, because the reviewer has no shell; the reviewer read the script and the results.

| Run | Result |
|-----|--------|
| `check` on the repository | `mode check edits 23 close-out 9 bad 0`, exit code 0, 88 lines `ok`; the output is the first block of "The output" line for line; the three documents, the record and `git status --short` unchanged |
| On copies: `check`, `apply`, `applied`, `check` again, `closeout`, `close`, `close` again | `bad 0`, nothing written; `written: 3 documents`, `bad 0`; `bad 0`; `bad 89`, nothing written; `bad 0`, 9 lines `condition`; `written: 3 documents`, `bad 0`; `bad 21`, nothing written. No traceback |
| The blobs | All 15 values of the table equal those computed with `git hash-object`, in both forms, after `apply` and after `close`; the start values are those of the index at `839f90fb` |
| The conditions | The 9 lines that `closeout` prints are, cell for cell, the rows of the close-out table |
| Line endings | The three documents are CRLF throughout before, after `apply` and after `close`; each ends with a line end |
| A document that cannot be opened; a replacement made to fail at the second document | `BAD writing failed …`, exit code 1, no traceback; in the second one document was replaced and put back; after each all three documents were as before and no file was left beside them |
| One more condition row in a copy of the record | `BAD 3 paths, 17 + 2 + 4 edits, 9 close-out edits and one condition for each, each found once in the record`, exit code 1, nothing written |
| The old text of E-2 a second time in a copy of its document | `BAD E-2 … old at start 2 …`, exit code 1, nothing written; with its first line alone a second time, the blobs are `BAD` and nothing is written |
| Started from inside the repository | Stops at once, exit code 1 |

### To be ruled by the orchestrator

1. **Ruling 232 (7)** (the second half of the story's limit 2 stays out of the contract): C-7. The reviewer would add the clause after a reading of the converter; without the reading the ruling is right.
2. **Ruling 232 (5)** (CNTR-MODERNIZATION-005's sentence before the bracket stays): no disagreement; S-4 is of the bracket's own first clause.
3. **Ruling 232 (2)** (limit (11) stays as reasoned by the author): agreed by this reviewer's reading of the planned `clearFailureStretchLater`; the plan's author confirms it, as the ruling has it.
4. Texts that are taken change the blobs after `apply` and after `close`.

### Not verified in the review

- **Nothing of the app was built or run.** The planned code was read in the plan's sections 2.1, 3.1 to 3.8 and 4; of section 5 the bench's helpers, the whole of the three test classes' test functions and the settings-event test; the tool, the injections and the plan's sections 6 to 14 were not read, section 11 included: the plan's proposed sentences are known to this review only as this record's table quotes them.
- **The three documents were not read in full for this pass.** CNTR-MODERNIZATION-004 was read on the applied copy at the version lines, the changelog entry and the new bullet in full, and in this record's edit texts at Rule 4b, Rule 9, the refusal's bullet, the cancelled job, "Known gap" and the Notes; its Rule 9 and its Error Handling were read in full in the passes on CR-025, at an earlier state. CNTR-MODERNIZATION-005 was read in its Error Handling and searched; DES-MODERNIZATION-005 and CNTR-MODERNIZATION-006 were searched. A sentence that no search finds and that lies outside those parts is not ruled out by this review either.
- **The closed copies** were not read; the close-out texts were read in this record, and the copies agree with them by their blobs and by the marks' count of none.
- **The story** was read in its bound decisions, stated limits, working assumptions, "For the change record" and rulings 230 to 232; its criteria and addenda were not.
- **The platform and the libraries:** nothing was read in a class file; what the plan read there is the plan's.
- **Not opened:** `BackupBroadcastReceiver.java`, `DataTypePreferences.java` and `MainSettings.java` at `839f90fb` for this pass (the last two were read at an earlier commit for CR-025); the decision appendix; BUG-032, BUG-033, BUG-053 and BUG-061.
- **The script's runs are the helper agent's.**

### Second pass

**Verdict: FAIL.** One Blocker (B-1), one new Should (S-5), two new Coulds (C-8, C-9). The Blocker is one clause of limit (4) that the second round took from this review's own Could C-5: held against the platform's source, the clause is untrue for a process that lives on, and the finding it came from was wrong in the same way. The fault began in the first pass of this review, not with the author. The four Shoulds are cured. C-1 to C-4 and C-6 are taken and right; C-7 is left as ruled. The two contracts were read in full on the applied copies, and no older sentence was found that the new bullet makes untrue and that no edit touches; no contradiction with a neighbour was found. The mechanics hold: 23 edits and 9 close-out edits, every mode ends in `bad 0` where it should, all 15 values of the table of blobs are the ones computed. The cure of B-1 changes G-12 and Z-3, and with them the two blobs of CNTR-MODERNIZATION-004 after `apply` and the two after `close`.

"The planned code" is the plan's section 3.2 (the class, `:214-358`) and the store's block (`:404-476`); none of it exists. "The plan, `:n`" is a line of the plan's file.

#### The earlier findings

| # | Now | Held against |
|---|-----|--------------|
| S-1 | Cured | Limit (4) now reads "…if the first is no longer shown by then (swiped away, tapped, or gone with a restart of the phone); one that is still shown is replaced under its id." The planned notification has auto-cancel (`:318`) and one constant id (`:351`). That a second post under one id takes the place of the first is the platform's, and "What this bullet rests on" and the close-out's list name it as general knowledge. The clause that now stands between the two halves of this sentence is B-1 |
| S-2 | Cured | G-11 names the assumption behind "nothing"; item 5 of the changelog entry ("each says so") is true with it |
| S-3 | Cured | "The whole text is also set as the notification's big text, which the platform shows when the notification is opened (general knowledge; seen by nobody)": the first half is the planned `:316`, the second has its word, and "what an opened notification shows" stands in the bullet's list of general knowledge, in the close-out's list, in the design's row and in "Not verified" |
| S-4 | Cured | E-2: "the screen does not observe the end of a run that a broadcast started, and the worker's count takes no failure of it, so a failure shows only in the log and in WorkManager's record". The planned `count` (`:243-248`) takes a failure of the two automatic types only and a complete backup of any type. The mark of open code beside it ("neither that count nor that notification") covers the new clause until the story is done |
| C-1 | Taken; right | Limit (9) against `:242` (`!attempt.failedOtherwise && !willBeRetried`) |
| C-2 | Taken; right | "If the first answer is "no" or the second "yes"" against `:292-294` |
| C-3 | Taken; right for the edit, with S-5 for the close | "it is set to alert once, and it carries the time of the attempt that posts it" against `:319-320`. The bench's reader of what is shown gives each notification's time (the plan, `:809`), so every test that compares what is shown compares the time; no reader gives "alert once", as the record now says |
| C-4 | Taken; right | "(3) … posts the notification, if the app may post (below), and then notes that it has" |
| C-5 | Taken; **the words are untrue: B-1** | Below |
| C-6 | Taken; right | Z-4: "a test for each of the two sentences is described in" |
| C-7 | Left, as ruling 232 (7) has it | Nobody has read the converter; without that reading the ruling is right |
| The author's own, 1 | Right | Limit (5): "like one that was swiped away or tapped", by the same auto-cancel; with C-9 |
| The author's own, 2 | Follow the texts | The record's tables on "once" follow B-1's cure as well |

#### Blocker

| # | Edit | The words | Why | Expected words |
|---|------|-----------|-----|----------------|
| B-1 | G-12, limit (4); with it the close-out text of Z-3 ("a process that ends between two writes and a write of the note that fails, and with them limits (4) and (11)"), the rows on "once" in "Against the plan's proposed texts" and in "The accepted limits", the row for C-5 in "Second round", and items 5 and 7 of "Not verified" | "(4) "Once per stretch" has three exceptions, each reasoned from the order of the code's statements and run by nobody. A process that ends between the post and the note posts once more at the next attempt that gives up; **the same if the write of the note fails, because the code does not ask that write's answer.**" | **The sentence says that a failed write of the note brings a second post at the next attempt that gives up. In the process that made the write it does not.** The order of the statements shows only that the planned `failed` goes on whatever `setFailureNotified()` answers (`:283`). What the next attempt then reads is the platform's, and nobody had read it. Read now, for this pass, in the platform's source of its settings store (`SharedPreferencesImpl.java`, API levels 34 and 36.1, by the reviewer's helper, who quoted the lines): `commit()` puts the new value into the store's memory first and writes the file afterwards; each of the three ways in which the write of the file can fail only sets the answer `false` and takes nothing back from memory; `getBoolean` reads memory; and the next write that succeeds writes the whole of memory to the file. So after a failed write the planned `isFailureNotified` (`:427-429`) answers `true` for as long as the process lives, the planned `failed` returns at `:270`, and nothing is posted a second time: "once" holds there. A second post needs more than the failed write: the process must also end before a later write of the settings file has succeeded. That is the first exception with a longer window, not a third one, and the ground that the sentence gives ("because the code does not ask that write's answer") does not carry what it says. **The fault is this review's:** C-5 of the first pass said "if that write fails, the stretch is posted and not noted" and offered these words, without a reading of what a failed write leaves; the author took them and reported them as reasoned. For the levels that were not read (24 to 33, and 36) the sentence says more than is known either way | Either strike the clause (two exceptions again, "both reasoned", "Neither loses a notification"; S-1's cure stays), or narrow it: "(4) "Once per stretch" has two exceptions, both reasoned from the order of the code's statements and run by nobody. A process that ends between the post and the note posts once more at the next attempt that gives up; so does a process that ends after a write of the note has failed and before a later write of the settings file has succeeded, because the code does not ask that write's answer (while the process lives, the note is read from memory and nothing is posted again: read in the platform's source for API levels 34 and 36.1, at no other level). The owner sees such a second post as … And an attempt that has read the stretch can post although Reset has just forgotten it. Neither loses a notification." Z-3's list then reads "a process that ends between two writes, also after a write of the note that failed, and with it limits (4) and (11)"; the record's tables and "Not verified" follow, and item 5 there names what a failed write leaves in memory |

#### Should

| # | Edit | Finding | Expected |
|---|------|---------|----------|
| S-5 | The close-out table, the rows for Z-1 and Z-3; the searches | **The close-out will say "that the notification is set to alert once (read in the code)", and nothing in the close-out table reads it.** The words were added in this round (C-3), rightly, to the bullet and to the list "Shown by no test". No planned test reads that flag, as the record says; and none of the searches 1 to 17 prints its line. Every other part of the notification's form that the bullet states has a planned test (the time, auto-cancel, "ongoing", the visibility, the intent, the big text). If the build leaves the line out, all 56 tests pass, every search prints its lines, and `close` writes a contract that says "it is set to alert once" and "read in the code" of code that does not have it. The preamble of the close-out promises that "the table gives for each edit what must be true and what shows it" | One search more, as 16 and 17 are this record's own: `.setOnlyAlertOnce(true)` in `app/src/main/java/com/zegoggles/smssync/service/BackupFailureNotice.kt`, 1 line (the count read in the plan, `:319`; not run), named in "What shows it" for Z-1 or for Z-3. This changes a condition's cell and the printed `condition` line, and no blob |

#### Coulds

| # | Edit | Finding | Proposed |
|---|------|---------|----------|
| C-8 | O-2 and its close-out | The design's row lists "a process that ends between two writes" among what is not to be shown, and the close-out text of Z-3 lists "a process that ends between two writes and a write of the note that fails": the two lists differ by the case that B-1 is about | With B-1's cure both lists name the same thing, or neither names the failed write |
| C-9 | G-12, limits (4) and (5); "What this bullet rests on"; Z-3; O-2 | "tapped" now stands twice as a way in which a notification is no longer shown. That the platform removes at a tap a notification that is "set to go at a tap" is general knowledge; the planned test N11 reads the flag only. The lists of general knowledge name the locked screen, the opened notification, the second post under one id, the process and the restart, and not the tap | In the three lists: "…, that a tap removes a notification that is set to go at a tap, …" |

#### The documents, read in full for this pass

Read on the copies after `apply` of this round, made from fresh copies at `839f90fb`.

| Document | Read in full | Result |
|----------|--------------|--------|
| CNTR-MODERNIZATION-004 | The whole document, 507 lines: the head, Overview, Contract Boundary with the Consumers row and the caller note, the port's block, `BackupType`, the table of unique names, the value objects, INV-1 to INV-4 with their notes, Versioning with the list of open code and every changelog entry, the breaking change policy, Rules 1 to 9 (Rule 9 with all ten limits and "The owner's remedy"), every bullet of Error Handling (the refusal's bullet with "The marks", its eight limits and "What was shown"; the new bullet; the cancelled job; a cancel and a system stop; "Known gap"), the examples, the dependencies, the Notes | (a) No older sentence found that the new bullet makes untrue or incomplete and that no edit touches. (b) No contradiction found; the neighbours one by one below |
| CNTR-MODERNIZATION-005 | The whole document, 295 lines | (a) One older sentence is a target that the app does not meet for a backup that a broadcast started ("is surfaced through the app's own notification/state channels"): it is Scope Concern 5, ruled by ruling 232 (5), and the bracket behind it says "Not met" and why. Nothing else. (b) None: the bracket, Rule 5 on repeated broadcasts and the paragraph on "immediate" agree with the new bullet |
| DES-MODERNIZATION-005 | §Design Validation, `:380-440` of the applied copy: the table of the invariants and rules with all eleven rows, the new row among them, and the five parts behind it. The rest of the document was not read in this pass | (a) None: the row on the switch-off ("`App` calls `cancelWaitingAutomatic()` for the switch-off and only for it") stays true, since the forgetting of the stretch is no port call. (b) None; C-8 is a difference between this record's own two lists |
| CNTR-MODERNIZATION-006 (not edited) | `:160-191` (the states, `WAITING_BACKUP` with "Automatic backups are not shown") and `:322-374` (the end of the rules, Error Handling in full); the rest searched for an automatic backup, the three quiet types and a notification: the one further hit is a line of example code (`:405`) | (a) None: both places speak of the screen's state, which the story leaves alone; they are Scope Concern 6 (ruling 232 (6)) |

The neighbours of the new bullet in CNTR-MODERNIZATION-004, each held against it:

| Neighbour | Result |
|-----------|--------|
| The refusal's bullet: results (a) to (c) | Agree. A known refusal fails at once at attempt 0 by (c), which is "gives up" in the new bullet; limit (3) there says so and names WA-4 of story U-088. A `MANUAL` run's failure by (a) is a give-up on nothing but refusals and dates the kinds it went through |
| "The marks" and the refusal's limits (1), (4) to (7) | Agree. "Gone through" has one meaning in both bullets. A mark can go at an attempt that will be retried while the kind's time is not written then: two rules, and each bullet states its own. The marks "decide (c) and nothing else": the planned text reads no mark. Limits (6) and (7) there are limits (2) and (7) here; the limit per backup is limit (6) here; the settings file on a new phone is limit (8) here |
| The refusal's limit (8) (G-11) and "The result" (G-10) | Agree, with the assumption now named |
| "What the worker does when its job is cancelled" | Agrees: a run that ends as a cancellation returns no result, and a result that a cancelled job still returns is not counted (G-13; the planned `doWork` asks the job) |
| "A cancel and a system stop end differently"; INV-3 | Agree. After stops by the system an attempt can give up at a lower number of real failures; the new bullet counts by the result, whatever the number |
| Rule 4b with its three limits | Agrees: a run that ends because auto backup is off returns a success and did no backup, so it ends no stretch; the settings event forgets the stretch; the removal of the account forgets it by itself and leaves the notification, in both places |
| Rule 9 and "The owner's remedy"; its limit (5) | Agree: the count is outside the turn; a run that hangs or waits returns no result and is limit (1) here |
| INV-1 | Agrees: limit (3) here rests on the `REPLACE` of `INCOMING`, and a replaced run is a cancelled one |
| "Known gap" | Agrees, with WA-4 named |
| The Consumers row, the caller note, the Notes | Nothing becomes untrue: the story adds no call of the port |

One sentence was read and is left as an observation, not a finding: the Overview says "Where a later version adds a rule the legacy code did not have (v5, Rule 4b; v6, Rule 9), the rule says so." The bullets of Error Handling for v8 and v9 are not Validation Rules and say nothing of the legacy code; what the legacy app did when automatic backups failed was read by nobody for this record or this review.

#### Script

Taken out of the record anew and run by a helper agent in a new folder outside every repository; the reviewer read the results. The script of this round differs from the first round's in three lines, the expected blobs after the edits and after the close-out, and in nothing else.

| Run | Result |
|-----|--------|
| `check` on the repository | `mode check edits 23 close-out 9 bad 0`, exit code 0, 88 lines `ok`; the 89 lines are the first block of "The output" line for line; the three documents, the record and `git status --short` unchanged |
| On fresh copies from `839f90fb`: `check`, `apply`, `applied`, `closeout`, `close`, `close` again | `bad 0`, nothing written; `written: 3 documents`, `bad 0`; `bad 0`; `bad 0`, 9 lines `condition`; `written: 3 documents`, `bad 0`; `bad 21`, nothing written. No traceback, no file left beside a document |
| The blobs | All 15 values of the table equal those computed with `git hash-object`: the three at the start, and after `apply` and after `close` each document in the LF form and as the working copy (the twelve). After `apply`, LF form: `b3a70034…`, `dc4d4fa2…`, `fea692c4…`; after `close`: `6937f4b9…`, `8aa8b93a…`, `480658fc…` |
| The marks of open code | None at the start; 5, 1 and 4 after the edits; none after the close-out. The same places as in the first round: in CNTR-MODERNIZATION-004 the head of the list, K-8 twice, item 7 of the changelog entry and the head of "What this bullet rests on"; in CNTR-MODERNIZATION-005 the bracket; in DES-MODERNIZATION-005 the bracket of O-4, the row, and the note twice |
| Line endings | CRLF throughout in the three documents after `apply` and after `close`; each ends with a line end |
| From the first round to this one | In the applied copies: 19 runs of changed words in CNTR-MODERNIZATION-004 (all in the two bullets of G-11 and G-12), 3 in CNTR-MODERNIZATION-005 (E-2), 2 in DES-MODERNIZATION-005 (O-2); in the closed copies 22, 4 and 2. Each was read; none lies outside the six edits that "Second round" names. This review's section of the first pass is byte for byte as it was written |

#### To be ruled by the orchestrator

1. **B-1:** whether the clause is struck or narrowed. Struck is the smaller text and says nothing that needs the platform; narrowed tells the product owner of a real, rare way to a second notification and rests on a reading of two API levels.
2. **The third pass** can be of the changed texts alone (limit (4), Z-3, the search of S-5) with the script and the four blobs of CNTR-MODERNIZATION-004.

#### Not read or run in this pass

- **Nothing of the app was built or run,** and no test. The planned code was read again in the plan's `:196-385` and `:404-493`; the plan's sections 6 to 14 were not read, as before.
- **The platform's source** was read by the helper, who quoted `commit()`, the part of `commitToMemory()` that changes the map, `getBoolean` and the failing ways out of `writeToFile` for API levels 34 and 36.1; the reviewer read the quotations and no file. API level 36 and the levels 24 to 33, which the app also supports, were not read. The settings store of Robolectric, on which the planned tests run, was not read. Who else can make the store read its file again inside a living process was not traced.
- **DES-MODERNIZATION-005 outside §Design Validation** and **CNTR-MODERNIZATION-006 outside the two parts named** were not read in this pass.
- **The closed copies** were not read in full: their differences from the first round's closed copies were read word by word, and the close-out texts of Z-3 and Z-4 in this record.
- **The record itself** was read anew at "Second round", at the six changed edits, the close-out table and its table of sentences, the searches, the changed rows of its tables and "Not verified"; its unchanged parts were not read again. Of "The output" only the block for `check` was compared with a run.
- **The two failures of writing, the doubled condition row, the doubled old text and the start from inside the repository** were not run again: the script differs from the one they were run on in the three lines of expected blobs only.
- **The story, the decision appendix and the bug records** were not opened in this pass.
- **The script's runs are the helper agent's.**

### Third pass

**Verdict: PASS.** No Blocker, no Should. A limited pass, as asked: the texts that the third round changed, read at their places as wholes; a search for what is left of the struck clause; the script and the blobs. B-1 is cured by striking, as the orchestrator ruled; S-5 and C-9 are taken and right; C-8 is cured with B-1. C-7 stays left, as ruling 232 (7) has it. The record can be approved and applied.

#### The findings of the second pass

| # | Now | Read |
|---|-----|------|
| B-1 | Cured | Limit (4) on the applied copy, as a whole: "(4) "Once per stretch" has two exceptions, both reasoned from the order of the code's statements and run by nobody. A process that ends between the post and the note posts once more at the next attempt that gives up. The owner sees such a second post as a second notification if the first is no longer shown by then (swiped away, tapped, or gone with a restart of the phone); one that is still shown is replaced under its id. And an attempt that has read the stretch can post although Reset has just forgotten it. Neither loses a notification." Each sentence is what the planned `failed` does by the order of its statements (the plan, `:262-285`), with the platform's part named in the bullet's list of general knowledge. In (3): "(PO-Y: once per stretch; the two exceptions are limit (4))". The close-out's list: "a process that ends between two writes, and with it limits (4) and (11)". The rows on "once" in "Against the plan's proposed texts" and in "The accepted limits" name two cases; "Not verified", item 5, names no write |
| S-5 | Cured | Search 18 stands in the table of searches (`.setOnlyAlertOnce(true)` in the class's file, 1 line, the count read in the plan's `:319` and not run; the head of the table says so for 16 to 18). The row of the close-out table for Z-1 has "Searches 1 to 11, 14 to 16 and 18 print the lines of the table", the row for Z-3 has "search 18 prints 1 line, for "set to alert once (read in the code)"", and `closeout` prints both as conditions. A build that leaves the line out now stops the close-out |
| C-8 | Cured with B-1 | The design's row and the close-out's list both name "a process that ends between two writes" and nothing of a failed write, before and after the close-out |
| C-9 | Taken; right | "that a tap removes a notification that is set to go at a tap" stands in the list of general knowledge of "What this bullet rests on", in the close-out's list behind "what an opened notification shows", in the design's row in both of its states, and in "Not verified", item 5 |

#### What is left of the struck clause

Searched, without regard to case and with any white space between the words, for eleven wordings of it ("write of the note", "note fails", "note that fail", "note has failed", "write's answer", "does not ask that", "three exceptions", "of the three", "failed write", "write that fails", "write fails").

| Where | Result |
|-------|--------|
| The three documents after `apply` and after `close` | Nothing of the clause. The one wording with hits, "of the three", stands three times in the row and the bullet of story U-088 ("each of the three quiet types", "the first of the three failed backups"), which this record does not write |
| The record's edit texts and close-out texts | No hit lies inside an edit |
| The rest of the record | Quotations only: the row for C-5 in "Second round", the table of "Third round", and this review's sections of the first and second pass. The other hits of "of the three" speak of the three documents, types, forms and test classes |

One thing is said here so that it is not read into the contract: "two exceptions" holds with the reading of the second pass, by which a process that ends after a failed write of the note, before a later write of the settings file has succeeded, is the first exception with a longer window. By the ruling the contract says nothing of a failed write, in either direction; that reading stays this review's.

#### Script

Taken out of the record anew and run by a helper agent in a new folder outside every repository; the reviewer read the results. The script differs from the second round's in two lines, the expected blobs of CNTR-MODERNIZATION-004 and of DES-MODERNIZATION-005.

| Run | Result |
|-----|--------|
| `check` on the repository | `mode check edits 23 close-out 9 bad 0`, exit code 0, 88 lines `ok`; the 89 lines are the first block of "The output" line for line; the three documents, the record and `git status --short` unchanged |
| On fresh copies from `839f90fb`: `check`, `apply`, `applied`, `closeout`, `close`, `close` again | `bad 0`, nothing written; `written: 3 documents`, `bad 0`; `bad 0`; `bad 0`, 9 lines `condition`; `written: 3 documents`, `bad 0`; `bad 21`, nothing written. No traceback, no file left beside a document |
| The blobs | All 15 values of the table equal those computed with `git hash-object`: the three at the start and the twelve after `apply` and after `close`. The four of CNTR-MODERNIZATION-005 are those of the second round; the four of CNTR-MODERNIZATION-004 and the four of DES-MODERNIZATION-005 are new (after `apply`, LF form: `3ebbbe87…` and `dfd37397…`; after `close`: `de493d63…` and `8e15edb2…`), as "Third round" says |
| The marks of open code | None at the start; 5, 1 and 4 after the edits, at the places of the second round; none after the close-out |
| Line endings | CRLF throughout in the three documents after `apply` and after `close` |
| From the second round to this one | In the applied copies: six runs of changed words in CNTR-MODERNIZATION-004, all in the new bullet ("two" in (3); "two", "both", the struck clause and "Neither" in limit (4); the tap in the list of general knowledge), none in CNTR-MODERNIZATION-005, one in DES-MODERNIZATION-005 (the tap). In the closed copies eight, none and one: the same, and the two changes of the close-out's list. Each was read. In the record 34 places changed, all before this review's section, which is byte for byte as it was written |

#### Not read or run in this pass

- **Nothing of the app was built or run,** and no test; nothing of the platform was read again.
- **Only the changed texts were read:** the whole of the new bullet on the applied copy (with (3) and limit (4)), the close-out text of Z-3, the design row's list in both states, the table of searches, the close-out table's rows, "Third round", the two changed rows of the record's tables and items 3 to 7 of "Not verified". The rest of the three documents and of the record was not read again; what the second pass read of them stands for the state of the second round, and the listing of changed words shows no change outside the places named.
- **The plan** was read at `:262-285` and `:319` only. That the text of search 18 stands once in the planned class is read there; the plan's second place for it (`:2042`, in the tool's text) was found by a search and not read in its context.
- **Of "The output"** only the block for `check` was compared with a run; the two `condition` lines for Z-1 and Z-3 were read as the helper's run printed them.
- **The two failures of writing, the doubled condition row, the doubled old text and the start from inside the repository** were not run again: the script differs from the one they were run on in lines of expected blobs only.
- **The script's runs are the helper agent's.**

### Fourth pass: the addition at the close (2026-12-26)

**Verdict: FAIL.** Two Blockers (B-2, B-3), three Shoulds (S-6 to S-8), six Coulds (C-10 to C-15). All are words of CNTR-MODERNIZATION-004, in Z-10, Z-11, Z-16, Z-20 and Z-24; the other two documents close as written. No code, test or run is touched by them. The rest of the 23 texts was held against the built code, the tests and the evidence and is right. **This reviewer has no shell: the script was read and not run, and no blob was computed.** The cure changes the two blobs of CNTR-MODERNIZATION-004 after `close`.

Another reviewer wrote the first three passes. Line numbers of code are those of `e3c39fe0`.

#### Blockers

| # | Edit | The words | Why | Proposed words |
|---|------|-----------|-----|----------------|
| B-2 | Z-20, limit (3); with it Z-10, item 8 | Z-20: "A connection that fails at once is reported: such a backup gives up about 8.5 minutes after its trigger. So is a refusal that is already known, which gives up at attempt 0". Z-10: "and that is so for slow attempts only" | **Untrue for two of the four delays, and against limit (1) of the same bullet.** With 30 minutes or 1 hour and messages that keep coming, no backup starts (Z-19 says so), so neither the connection error nor the known refusal is reported. The depth check says this of the known refusal in so many words (its second pass, section 1, and the correction it marked at B-1). For the delay of 3 minutes the figure is another one: 180 + 450 = 630 s, 10.5 minutes (`arrays.xml:100-106`, `WorkerRetry.kt:14-16`). In Z-10 the "only" leaves out the long delay in the same way. The other figures of limit (3) are right: 390 s and 270 s for five attempts, 78 s and 54 s each | Z-20: "With these two delays a connection that fails at once is reported: such a backup gives up about 8.5 minutes after its trigger with the delay of 1 minute, and about 10.5 minutes after it with 3 minutes. So is a refusal that is already known, which gives up at attempt 0 (working assumption WA-4 of story U-088). With a delay of 30 minutes or 1 hour neither is reported while messages that keep coming put the start off: limit (1)." Z-10: "…, and with a delay of 1 or 3 minutes that is so for slow attempts only." |
| B-3 | Z-11, "How far they are proven" | "Of what one line compares together, these parts have only passed: …; and the attempt's own result, except where the post throws." | **The list reads as complete, and it leaves out a part that the same paragraph names as asserted: that nothing is noted when the post throws.** In N16 and N17 every value found has `told=false`: `I1-red.txt:323`, `:330`; `M-3.txt:248`, `:255`; `M-40.txt:99`. In `I2-rule.txt` both ended with the double's exception, and in `M-21.txt` N17 did. None of the 41 faults writes the note at a post that throws; M-20 writes it where the app may not post, which proves N13 and N15 only. By the record's own rule ("a part is in the list if no run found another value of it") it belongs in the list. So does "no note" in C6 (its second line), C16, C18, C22, C23 and C25 to C29, which is of less weight | Before "and the attempt's own result": "that nothing is noted when the post throws; that there is no note where a new refusal, a connection error or the first failure after a complete backup begins a stretch, and where an attempt counts for nothing and no stretch is stored;". The row "The parts that have only passed" and item 2 of "For the orchestrator" (BUG-039) follow |

#### Shoulds

| # | Edit | Finding | Proposed words |
|---|------|---------|----------------|
| S-6 | Z-11, "Shown by no test of the app" | "and the accepted limits, except for what they name as shown **or run**": what the limits (3), (4), (8), (11) and (13) name as run was run by the depth check and by no test. The clause takes these runs out of the list "Shown by no test of the app", as if a test had made them. The paragraph says the right thing further up, and so does each limit; hence no Blocker | "and the accepted limits, except for the two failures 26 hours apart in (1), the swipe in (5), the kept older time in (6), "not known" in (9) and that a complete `MANUAL` backup ends a stretch in (12)" |
| S-7 | Z-11, "Outside Gradle, by the depth check …, and by no test of the app" | "the notification at API levels 24, 34, 35 and 37" stands under "by no test of the app". N18 is a test of the app at API 35 and reads the shown notification's title and time there | "the notification's text, its version for a locked screen, its intent and its flags at API levels 24, 34, 35 and 37 (that it is shown at 35, with its title and time, is read by a test of the app too)" |
| S-8 | Z-24, limit (13) | "or when their kind is switched off while another kind stays on": a condition is missing. If the other kind has something to send, the backup does ask the server. The depth check ran the case "MMS on with nothing to send" | "or when their kind is switched off while another kind stays on that has nothing to send" |

#### Coulds

| # | Edit | Finding | Proposed |
|---|------|---------|----------|
| C-10 | Z-16 | "goes with the next complete backup, a tap or a swipe" leaves out two ways: the settings event while auto backup is off (`BackupFailureNotice.kt:80`, under no condition) and a restart of the phone (limit (5)) | "goes with the next complete backup, the switch-off, a tap, a swipe or a restart of the phone" |
| C-11 | Changelog of v9, item 4; the note "Amended 2026-12-26 by CR-026 (v9)" | Both keep the absolute form that Z-14 and Z-15 make exact ("A result that is returned while the run's job is cancelled is not counted"). Item 4 points to Error Handling, and item 8 says that "What counts" is more exact | In item 8: "…, "What counts" (with it item 4 above and the sentence on the count in "What the worker does when its job is cancelled")". Z-15 is then named there too |
| C-12 | Limit (10), not edited | It says "reasoned from the comparison of the two times"; Z-11 says that the depth check ran a clock that is set forward | One clause: "…; the clock set forward was run by the depth check outside Gradle" |
| C-13 | Z-11, "In short" | "six pieces of the server, a folder, the account and a message": the sixth is the name of the refusal's reason, which is the app's (`BackupFailureNotificationTest.kt:139`). The design's row has it | "…, the account, a message and the reason's name" |
| C-14 | Z-11, "Read by the planner" | The public version's time (Z-17) is said without its ground. The plan (its 3.4) and the contract verification read it in androidx.core 1.9.0 | Add: "and that the public version has a time of its own" |
| C-15 | The head of the bullet, not edited | It names rulings 195, 196, 230 and 231; Z-19 brings the later ones to the head of the limits only | "rulings 195, 196, 230, 231 and 234 to 237" |

#### Held against the code and the evidence, and found right

| Text | Against |
|------|---------|
| Z-1, Z-13 | The five keys, the one post and the one call are in the code; the changelog's "twelve" is the only place outside the bullet that counts the limits |
| Z-4, Z-6 to Z-9 | C28 and C33; `BackupFailureNotice.kt:90-92`, `:130`; `device-check.txt` |
| Z-11, the runs | 56 of 56 tests have a fault under which they failed, and 45 failed in the red run (the log's two tables); each asserting line has a run in which it failed first. **Every "but was" line of `I1-red.txt`, `I2-rule.txt` and the 41 files was read for the list of parts that only passed;** but for B-3 the list agrees, C13's exception included |
| Z-11, the device, lint, the class files | `device-check.txt` (14:22:34.678 to 14:32:08.524 is 9 min 34 s), `lint.txt`; the depth check's section 5 for Android 15 and no other version. With S-6 and S-7, no run of the depth check reads as a test |
| Z-12, Z-25, Z-26 | The figures as above; `BackupFailureNotificationTest.kt:165` and `M-41.txt`; every attempt that posts in the tests is a `REGULAR` one |
| Z-14, Z-15 | `BackupWorker.kt:144-147`: one question, then the count, then the return |
| Z-16 to Z-18 | `BackupFailureNotice.kt:101-107`, `:123-138`, `:162-165`; C-10 |
| Z-19 | `WorkManagerScheduler.kt:126`, `:155-163`; C3 is a test with 26 hours |
| Z-21 to Z-23 | The depth check's sections 2 and 7 and its C-3; `App.java:382-388`; `DataTypePreferences.java:425-429`; `backup_descriptor.xml`; BUG-042 for the direct transfer |
| Z-24 | `BackupWorker.kt:343-351`; the three runs in the depth check's two passes; with S-8 |

#### Completeness and coherence

- **Rulings 234 to 237 and the eight places** are covered: the lists of the addition were held against the rulings' text and the contract verification's section 6.
- **The old forms, searched in the design folder:** "every few minutes", "twelve accepted limits", "run by nobody" at limits (4) and (11), "set to alert once" in the design's list, and each mark "until story U-089 is done" stand only inside old texts of edits that are applied. After the close "every few minutes" stands once, in item 8, as what limit (3) had said.
- **The bullet as it will stand** was put together from the document and the edits and read whole, with Rule 4b, "The owner's remedy", the version line, the changelog entry, the bracket of CNTR-MODERNIZATION-005 and the design's row. One contradiction: B-2. No limit is said twice; the long delay stands in (1) and is pointed to from (3).
- **Assumptions and decisions:** WA-1 to WA-5, story U-088's WA-4, PO-V, PO-Y and PO-K keep their marks. SC-8, SC-10, SC-11 and the backup with nothing to send stand as the product owner's and unanswered.

#### Script

**Read, not run.** `REPLACED` takes Z-2, Z-3 and Z-5 out of the list that is applied; `store` writes all three documents or puts back what it replaced; the printed conditions are taken from the table's rows. A search finds 26 close-out texts and 26 condition rows, as the script's first test wants. The old texts of Z-13 to Z-18, Z-20, Z-21 and Z-24 to Z-26 were found in the documents by a search, in whole or by a part, and the others by reading. For the next round: new blobs for CNTR-MODERNIZATION-004 in `WANT` and in the two tables, and "The output" again.

#### Not read or run in this pass

- **Nothing was run:** not `applied`, `closeout` or `close`, on no copy and not on the repository; no `git hash-object`; no Gradle, no device. That the documents are those of `e3c39fe0` rests on Git's status at the start of this session, which names none of them.
- **The depth check's runs and its readings of Android 15** are cited from its report; no class file was opened.
- **Of the plan:** sections 3.4 to 3.8, 11 to 13 and the lines on five injections; not its other sections. The plan review was not read.
- **Of CNTR-MODERNIZATION-004:** its examples and value objects were not read; of DES-MODERNIZATION-005 the validation rows and the notes only; of CNTR-MODERNIZATION-005 the bracket and its neighbours only.
- `I6-gate.txt`, `I6-cr.txt` and `qa-gate.txt` were not opened: their totals are the log's and the QA record's. The commit's numstat pairs were not computed again.

### Fifth pass (2026-12-26)

**Verdict: PASS.** No Blocker, no Should, no new Could. A limited pass, as asked: the seven edit texts of "Last round" (Z-10, Z-11, Z-16, Z-20, Z-24, Z-27, Z-28), each read as a whole against the code and the evidence, and the limits (1), (3) and (13) together. B-2 and B-3 are cured, S-6 to S-8 are cured, C-10 to C-15 are taken. The close-out can be applied once `applied` and `closeout` end in `bad 0` on the repository. **This reviewer has no shell and ran nothing.**

#### The findings of the fourth pass

| # | Now | Held against |
|---|-----|--------------|
| B-2 | Cured, in Z-20 and Z-10 | The delays 60, 180, 1800 and 3600 s; 510 s and 630 s are 8.5 and 10.5 minutes. **The author's two departures from my words are right:** "otherwise reported", since long waits or a trigger registered anew can have a fast failure replaced too; and in item 8 "only if the attempts, or the waits between them, take long". That item 8 does not name the settings event leaves nothing untrue: such an event touches one backup, and the sentence speaks of errors that are never reported |
| B-3 | Cured, in Z-11 | The one clause covers N16 and N17 (the post throws), C16 (a new refusal), C18 (a connection error), C6 (the first failure after a complete backup), and C22, C23 and C25 to C29 (what counts for nothing while no stretch is stored). It does not take in the tests in which the note was found otherwise: C17 and C19 to C21 under M-1, C24 under M-6 and M-14, C34 and C35 under M-6 and M-16, N13 and N15 under M-20 |
| S-6, S-7, S-8 | Cured, in Z-11 and Z-24 | The five things in the limits that tests show are C3, C5, N6, N2 and C30; N18 reads title and time at API 35; a kind with rows leads to the server (`BackupWorker.kt:343-344`) |
| C-10, C-13, C-14 | Taken; right | `BackupFailureNotice.kt:77-82`, and limit (5) for the restart; `BackupFailureNotificationTest.kt:139`; the plan's 3.4 |
| C-11 | Taken in item 8; the note is left | The reason given holds: the note is a summary that sends the reader to the changelog, and item 8 there makes item 4 exact |
| C-12, C-15 | Taken, as Z-27 and Z-28 | The depth check's section 2 (400 days forward; 121 early posts, each after the clock's jump). Z-27 claims that run for the clock set forward only and leaves the rest as reasoned. "230 to 237" is right: rulings 232 and 233 shaped the bullet as well |

#### Limits (1), (3) and (13), read together

No contradiction is left. With the schedule "Never", (3) says what is reported and what is not for the delays of 1 and 3 minutes; for 30 minutes and 1 hour it points to (1), which says that no backup starts while messages keep coming. (13) speaks of a backup that has run and found nothing, and names its condition for a kind that is switched off. What the depth check ran is named as such in (3) and (13); the two failures 26 hours apart in (1) are a test of the app.

#### Script, and what was not read or run

- **Read, not run:** the script's counts are 28 close-out texts, 28 conditions and 51 edits in all, of which 25 close-out edits are applied; the two new blobs of CNTR-MODERNIZATION-004 are the same in the script, in both tables and in "The output"; the old texts of Z-27 and Z-28 stand once each in the design folder (a search). The runs are the author's; the run on the repository is the orchestrator's.
- **Not read again:** the edits that did not change, the three documents beyond these two old texts, "The output" beyond the lines with the blobs, the counts and the modes, and the plan. The author's script over the 43 evidence files was not seen; its list agrees with the fourth pass's own reading of the values.
- **Nothing of the app was built or run,** no device was used, and no class file was opened.

---

## Execution

Applied by the orchestrator on 2026-12-26, after three rounds of the author, three review passes (PASS with four Shoulds; FAIL on one clause that the second round had added; PASS after the clause was struck), rulings 230 to 233, and the record's approval (draft, in-review, approved through the Artifact Librarian). Applied before the plan gates of story U-089.

### Changes Made

| File | Change | Layer |
|------|--------|-------|
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` | G-1 to G-17: version 9; Error Handling with the new bullet "One notification after a day of failed automatic backups" and its twelve limits; Rule 4b (the switch-off and the disconnect); Rule 9, "The owner's remedy"; the refusal's bullet in two places; the cancelled job; the known gap; the notes | Contract |
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-005-backup-broadcast.md` | E-1, E-2: version 1, amended in place; Error Handling: a failed backup that another app started raises no notification (working assumption WA-4) | Contract |
| `sdlc/artifacts/design/modernization/DES-MODERNIZATION-005-workmanager-scheduler-design.md` | O-1 to O-4: a row of Design Validation for the notification, its note, one bracket | Design |

No code, no test and no story is changed by this record. The 9 close-out edits (Z-1 to Z-9) are open until story U-089 closes.

### Verification Evidence

The script of this record, taken out after its approval and run from a folder outside the repository:

- `check`: `mode check edits 23 close-out 9 bad 0`; `apply`: `written: 3 documents`, `mode apply edits 23 close-out 9 bad 0`; `applied`: `mode applied edits 23 close-out 9 bad 0`.
- The blobs of the three documents after `apply` (`git hash-object`, LF form) are those of this record's table: CNTR-MODERNIZATION-004 `3ebbbe87cafa8e77a39791df51ad9e6704ec4a10`, CNTR-MODERNIZATION-005 `dc4d4fa2523c845a35796371f35194f6cc1dbbf8`, DES-MODERNIZATION-005 `dfd37397d623a971606eebab1f3b1b4af6a6277b`. The two contracts are still `approved`.
- Rulings 230 to 233 are in the decision appendix, Record 104, each named once in the singular.

### Commit Traceability

| Commit | Date | Branch | Scope | Author |
|--------|------|--------|-------|--------|
| the commit that adds this record (its message names CR-026) | 2026-12-26 | `sdlc/modernization-plan` | this record, the three documents, story U-089's notes (rulings 230 to 233), the decision appendix (Record 104) | Orchestrator |

**Open after this commit:** the plan gates of story U-089; the plan's amendment (its test C24, ruling 232 (1); limit (11), ruling 232 (2); the start check's blobs); the close-out edits at the story's close; a correction of this record if the product owner overrules a working assumption.

### Close-out (2026-12-26, at the close of story U-089)

Story U-089 was built as the first part of this record and the plan's Amendments A1 and A2 say (end commit `e3c39fe0`; code review, security review and QA: PASS). The orchestrator then:

1. Had the addition "at the close of story U-089" written: of the nine close-out edits written before the build six stand and three are replaced (Z-10 to Z-12); sixteen are new (Z-13 to Z-28). It was reviewed (FAIL on two sentences, cured in a last round, then PASS; rulings 234 to 238).
2. Checked the conditions of the close-out table on `e3c39fe0` (the addition has their output): the eighteen searches print the table's counts; nothing under "other languages" and "not touched"; the new classes have 36, 18 and 2 tests; 1164 tests at `b0105ea6` and 1220 at `e3c39fe0`, 0 failures and 2 skipped in the end gate and in QA's own executed run; 41 injections, each matching; lint without a new issue; the device record.
3. Took the script out of this record again and ran it from a folder outside the repository, without further arguments: `applied`, `closeout` and `close` each end in `bad 0`; `close` wrote 3 documents.
4. Compared: `git hash-object` gives `aeaed3f62ff5e11065e74adab5f962976176ae10` for CNTR-MODERNIZATION-004, `8aa8b93aa2006dcf1e914d2be4e9ce04c9c8bfde` for CNTR-MODERNIZATION-005 and `f6af35672b0888f4441b2c8c27b9f6218be0ceb8` for DES-MODERNIZATION-005: the table's values after the close-out. The two contracts are still `approved`; no note of open code is left.
5. Wrote the addenda into BUG-032, BUG-039 (item 13), BUG-051, BUG-056, BUG-061 and story U-073, and Record 106 with rulings 237 and 238.

| File | Change | Layer |
|------|--------|-------|
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` | The note of open code is gone; what was shown, by which kind of evidence, what has only passed and what nobody has seen; limits (1), (3), (4), (8), (10) and (11) corrected; a new limit (13); the job is asked once whether it is cancelled | Contract |
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-005-backup-broadcast.md` | The mark of open code is gone | Contract |
| `sdlc/artifacts/design/modernization/DES-MODERNIZATION-005-workmanager-scheduler-design.md` | The row with the build's figures; "alert once" is shown by a test; the marks of open code are gone | Design |

**What stays outside this record:** the product owner's open questions (the working assumptions WA-1 to WA-5; the text at a refusal; limits (1), (2), (3) and (13); a rule that counts what did not run). If one is answered otherwise, the code is amended and a correction of this record follows.

---

## Closure

- **Root Cause Category:** A new behaviour that the product owner decided (one notification after a day of failed automatic backups), stated in the approved contracts before the code was built and corrected against the build at its close
- **Prevention Recommendation:** A limit that names a frequency ("every few minutes") is held against the code that sets the frequency before it is approved or put to the owner. This one was written by the planner, taken by the record, passed by three review passes and put to the owner by the orchestrator before the plan's depth check worked the times through.
- **Closed By:** Orchestrator (the first part implemented on 2026-12-26 before the plan gates; twenty-five close-out edits applied on 2026-12-26 when story U-089 closed)
- **Date Closed:** 2026-12-26
