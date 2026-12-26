---
status: implemented
severity: medium
artifact_type: change-request
requirements: []
design_docs:
  - DES-MODERNIZATION-005
  - DES-MODERNIZATION-009
related_stories:
  - U-088
  - BUG-057
  - U-089
  - U-073
  - BUG-052
  - BUG-053
  - BUG-058
tags:
  - change-record
  - modernization
  - cntr-004
  - cntr-006
  - cntr-007
  - backup-scheduler
  - mail-transport
  - sync-state
  - refused-message
id: CR-025
title: 'CNTR-MODERNIZATION-007 to v5, CNTR-MODERNIZATION-004 to v8 and CNTR-MODERNIZATION-006 amended in place before story U-088 is built: a message the mail server refuses holds back only its own kind, and a manual backup fails at once with the server''s reason; a part of its own for the check for a cancel right before the upload (BUG-057)'
type: DCR
domain: change-records
summary: 'Before story U-088 is built, CNTR-MODERNIZATION-007 (to v5), CNTR-MODERNIZATION-004 (to v8) and CNTR-MODERNIZATION-006 (v1, amended in place) state what a message the mail server refuses does: a new subtype MessageRefusedException at the mail port with the server''s filtered text; the run goes on with the other kinds and marks the refused kind; a pass in which a kind was refused never ends in success; a manual backup that only refusals stopped fails at once with the reason message_refused, the refused kinds and the text, every other backup retries under INV-3 unless the refusal was already known; the error state of the screen carries an exception of the app''s own for it. DES-MODERNIZATION-009 and DES-MODERNIZATION-005 follow. A part of its own states the check for a cancel right before the upload (BUG-057, AC-1; ruling 221), which can be left out.'
updated_at: '2026-12-26T07:59:51.252Z'
---

# CR-025: A message the mail server refuses holds back only its own kind, and a manual backup fails at once with the server's reason; CNTR-MODERNIZATION-007 goes to v5 and CNTR-MODERNIZATION-004 to v8, and CNTR-MODERNIZATION-006 is amended in place, before story U-088 is built

## Metadata

| Field | Value |
|-------|-------|
| **CR Number** | CR-025 |
| **Type** | DCR (Design Correction): three approved contracts and two approved designs say what the code does today; story U-088 changes that, and its start condition 2 wants the texts to say so before the build |
| **Severity** | Medium |
| **Status** | Draft, third round of 2026-12-26 (the second review pass: PASS, with two new Coulds, both taken: "Third round"; before it the first pass: FAIL, 3 Blockers, 13 Shoulds, 12 Coulds: "Second round"); frontmatter `status` is the record of state |
| **Reported By** | Requirements Analyst, on the orchestrator's instruction (ruling 222 (8)) |
| **Date Reported** | 2026-12-26 |
| **Source** | Sprint work: the plan of story U-088 (blob `f29fe1f89dfdcc28f034ec46ffe9400a7aa6545d`), its section 11, "Contracts and Approved Texts; For the Change Record"; the story's "For the change record" (C-1 to C-9); the orchestrator's rulings 221 and 222 in the story's Implementation Notes; for the second round the first review pass ("Review (2026-12-26)" at the end of this record) and ruling 223 on this record's scope concerns |

**This record has two parts and a part of its own inside each.** The edits before the build (E, G, J, L and O for the story; Q for bug record BUG-057) make five approved documents say what the code will do when story U-088 is built, with a note at each place that the code is not there yet. The close-out edits (Z for the story; Y for BUG-057) take those notes out at the story's close and say what was shown. **The part for BUG-057 can be left out:** one constant of the script, `PART_B57`, decides, and no edit of the story's part needs an edit of that part. **The record changes no code, no test and no story.**

Line numbers of documents and of code are those of `HEAD` when this was written, `70fb7261`, whose code is that of `0846512f`. "The story" = U-088, `sdlc/artifacts/build/sprints/sprint-025/U-088-a-refused-message-holds-back-only-its-own-kind-and-the-owner-is-told.md`; "the plan" = `sdlc/artifacts/build/sprints/sprint-025/U-088/plan.md`. `BW`, `WC`, `Retry` = `BackupWorker.kt`, `WorkerCancellation.kt`, `WorkerRetry.kt` in `app/src/main/java/com/zegoggles/smssync/service/`; `Adapter` = `mail/transport/K9MailTransport.java` and `VM` = `activity/MainViewModel.kt` under `app/src/main/java/com/zegoggles/smssync/`; `Folder` = `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java`. Rulings are the orchestrator's. The product owner's decisions in this matter are PO-U and PO-X (and PO-W for the placement); the five working assumptions WA-1 to WA-5 of the story are not decisions of the product owner.

**The ids of this record.** E = CNTR-MODERNIZATION-007, G = CNTR-MODERNIZATION-004, J = CNTR-MODERNIZATION-006, L = DES-MODERNIZATION-009, O = DES-MODERNIZATION-005; Q = the part for BUG-057, in the two contracts; Z and Y = the close-out edits of the story's part and of BUG-057's part. The plan uses other letters for its own things, and this record cites some of them: K, W, X, S and C with a number are tests of the plan, M with a number is a fault that the plan puts into the code to prove a test, and "probe 1" and "probe 2" are the two probes outside the app of the plan's section 13.

**Two rules are called "Rule 7", and two things are called "limit".** CNTR-MODERNIZATION-004 has a Rule 7 (`cancel` is structured) and a Rule 9 (one backup at a time); CNTR-MODERNIZATION-007 has a Rule 6 (confirmed append) and a Rule 7 (closing a transport). A text here that crosses from one contract to the other names the contract. "A limit per backup" is the owner's setting for the number of items of one backup; "an accepted limit" is something the app does not do and that a ruling has accepted.

---

## Second round (2026-12-26)

After the first review pass ("Review (2026-12-26)" at the end of this record: FAIL, 3 Blockers, 13 Shoulds, 12 Coulds) and ruling 223, which rules this record's eleven scope concerns, all as recommended. **Every Blocker and every Should is cured, and all twelve Coulds are taken.** Each finding was checked against the planned code or today's code before its words were changed; no finding was found wrong. Where the reviewer's words are not taken letter for letter, the row says why. The reviewer's section is as the reviewer wrote it.

**For this round the planned test code was read in full** (the plan's files F-4 to F-8, its lines 948 to 2230): every test that a close-out sentence names, and the other tests of the five classes. That reading found six more places where a sentence said more, or other, than the test's code does; they are in the second table.

No edit was added or removed: 40 and 8 before the build, 14 and 9 at the close, as before. The texts of 16 edits before the build and of 5 close-out edits changed (Z-1 and Y-3 among them, because they follow G-5 and Q-3), so the blobs after the edits and after the close-out are new, and so are the numbers of the marks of open code (11, 2, 7, 3 and 3; without BUG-057's part 5, 2, 4, 3 and 3).

| Finding | Checked against | What was done | Edit |
|---------|-----------------|---------------|------|
| B-1: a connection error in a `MANUAL` run "ends with the general error" is untrue at attempts 0 to 3 | `Retry:26-27` (a retry at attempts 0 to 3); `VM:269` (`else -> null`: no state for work that waits); the planned test W16 (attempt 0: a retry; attempt 4: the failure `backoff_cap_exceeded`); the story's AC-4 (h) | Cured in both places. The sentences say: at attempts 0 to 3 the attempt asks for a retry and no error state is emitted; a later attempt that meets only the refusal ends with the refusal's reason; the general error comes at the cap of INV-3 or on another failure; and they name WA-5. That the status row keeps its last progress text meanwhile is marked as the story's reading, not run | J-3, G-10 |
| B-2: "Since v5 … a refusal is such a throw too" dates an old gap from this story | Rule 6, "Throw", since version 3; `BackupQueryBuilder.java:124-142`; the story's stated limit 2 ("it stays so") | Cured: "A refusal is such a throw, as it was before v5"; new with v5 is only that the refusal's mark goes; "and no other failure" added. The changelog's item 4 says the same, and so does limit (7) of the new bullet | E-13, E-8, G-8 |
| B-3 (a): X9 runs on the filter alone | The plan, `:1080-1087` | Cured: the empty or missing user name stands with the surrogate pairs, "on the filter alone" | Z-6 |
| B-3 (b): W9 calls `clearLastSyncData()`; no test runs Reset or the removal of the account | The plan, `:1581-1587`; `MainSettings.java:82`, `:94` (read in the first round) | Cured in both places: "is forgotten by `clearLastSyncData()`"; that Reset and the removal of the account call it is said to be read | Z-3, O-3 |
| B-3 (c): S4 covers five failures, not "every other" | The plan, `:2032-2047` | Cured in both places: three other failed backups, a failure without data and a failed restore; "every other failure" is said to be read (one comparison) | Z-3, O-3 |
| B-3 (d): the head of the bullet says of all of it "shown by the five tests" | The plan, `:2004-2073`; its section 8 | Cured: the state, its general text for other readers and what the status row makes of it are shown; "the limits at the end of this bullet are read, not run" | Z-7 |
| S-1: "written at every refusal" against the cancelled case | The planned catch (`rethrowIfCancelled` first); the planned test W14 | Cured with the reviewer's words | G-8 |
| S-2: "Nothing else of a result is shown" | `VM:247-251` (the counts of a finished backup are read from the result) | Cured: "of a failed backup's result"; in the changelog "of such a result" | G-10, G-5 |
| S-3: "every backup that reaches the message's kind" | The planned loop: a pass can end, or hold the kind back, before the message | Cured with the reviewer's words: "comes as far as the message" | E-12 |
| S-4: "at most 698 bytes" reads as measured | The plan, 3.5 and section 13: three texts were run; the bound is reckoned | Cured in both places with the reviewer's words | G-8, Z-3 |
| S-5: sentences on a working assumption that do not say so | The story's table of working assumptions; the planned tests W2, W4, W16, S1 | Cured. O-3 has one sentence on four assumptions (the reviewer named three; the kinds in brackets on the screen, WA-1, are in the row too). O-4 names WA-3 and WA-4. G-13 no longer counts: "Sentences of the new bullet and of "Known gap" rest on … (WA-1, WA-3, WA-4 and WA-5)"; the changelog's item 4 names the two of the known gap as well. The table "The working assumptions" is written anew | O-3, O-4, G-13, G-5 |
| S-6: "Accepted limits." names nobody for the two limits of the user name | Ruling 223 (4) | Cured: "Stated limits (story U-088, stated limit 5; ruling 223 (4))", and why they are acceptable ("the text is shown to the owner alone", the ruling's reason) | E-11 |
| S-7: three faults in Q-3 and the clause before it | The planned check (the plan, 3.7); Q-1's own sentence on an opening that outlasts the 2 s | Cured. Q-3 takes the old clause into its old text and says "without the check of v8 the rest of such a pass outlasts the grace when a cancel comes early in it"; then, with the check, the two ways (the check ends the run; the close cuts the opening first). **Not taken from the reviewer's words:** "before the check of v8 … could outlast", because until the build there is no check and the past tense would be untrue; and "how it divides was not measured", because this record's author did not read BUG-049's device record for it: the sentence says only that the measurement is of the whole pass | Q-3, Y-3 |
| S-8: after the close two sentences on the check on a device disagree | Y-4's words | Cured with the reviewer's words: "anything of a refusal on a device: the story's check there met none …" | Z-3, Z-6 |
| S-9: "format characters" beside the filter's "format" class | The plan, `:1054-1058`, `:1131` (`%s`, `%1$d`) | Cured: "the signs of a format string (`%s`, `%1$d`), markup and a link" | Z-6 |
| S-10: "gated by its tests" reads as if the tests were there | The new version line and changelog | Cured: K-7 has one sentence more; it goes with the item at the close | G-5 (Z-1 follows) |
| S-11: the list of what nobody ran is not whole | The planned tests W11 and W20 (the first pass fails at the check of the settings and notes nothing) | Cured: the three things are added, and one more (what the screen shows between the attempts of a manual backup that met a connection error) | Z-3 |
| S-12: the summary in the front matter | Ruling 223 (1) | Cured: "a pass in which a kind was refused never ends in success" | front matter |
| S-13: "writes all documents or none" does not hold when a write fails | The script's `store`; run again for this round | **Cured in the script and in the words.** `store` writes each new text to a file beside its document, replaces the documents only when all are written and, if a replacement fails, puts back those already replaced; it prints what happened and the command that restores. Run on copies for this round: a document that cannot be written, and a replacement made to fail at the third document, both end with exit code 1, no traceback, all five documents as at the start and no file left beside them. The sentence in "Close-out edits" is corrected, and "Applier's check" says what a failed write leaves | the script; "Close-out edits"; "Applier's check" |
| C-1 | The script's own output ("old after 1") | Taken: the edits whose old text stays are G-13, L-3, O-4, Q-5 and Q-8. Q-3 is no longer one of them since S-7 | "How the edits are written"; the script |
| C-2 | The applied copy | Taken: "The version before those:" for v5 | G-4 |
| C-3 | The story's F-4; the planned test X3 | Taken: "up to the carriage return … (a line feed before the carriage return is part of the text and becomes a space)" | E-11 |
| C-4 | The planned `try` holds the seam and, with BUG-057's part, the opening and the check | Taken in both places: "by its type, which only the upload throws" | G-9, E-14 |
| C-5 | A trigger can come within minutes | Taken: "without the retries of (b)"; the same in limit (5) | G-8 |
| C-6 | CNTR-MODERNIZATION-005 (a broadcast starts a backup where the owner allows it) | Taken | G-8 |
| C-7 | The repository holds one state | Taken: "it lives until the next state is emitted, and no longer than the process" | J-3 |
| C-8 | Y-4's sentence | Taken: the condition asks for three tries, each stopped within the first second | the close-out table |
| C-9 | The table of the working assumptions | Taken: "they go with (c) if working assumption WA-4 is overruled" | G-8 |
| C-10 | The script's search | Taken: the search also finds "until that story is done"; DES-MODERNIZATION-005 now counts 3 marks after the edits | the script |
| C-11 | The script | Taken: the script tests that it finds 5 rows of paths, 71 edits and 23 condition rows, each once, before it uses them. This section and the reviewer's hold no line of those three forms; the author's build tests that | the script |
| C-12 | The planned nested type | Taken: "the same base class" | E-10 |
| Observation 1 (two comments of the planned code say what ruling 223 (1) corrects) | The plan's edit U-13; its file F-1 | Handed to the plan's author: hand-over 1 (d) | "Hand-overs" |
| Observation 2 (the scheduler's `REPLACE`) | The reviewer's reading | "Not verified", 6, says that the reviewer read it | "Not verified" |
| Observation 4 (`related_stories`) | — | BUG-053 and BUG-058 added | front matter |
| Observation 5 (limits (4) and (5) of the new bullet carry no word on what they rest on) | The plan's risks R5 and R6; the app's backup rules (read in the first round) | Each now says: derived, or read; run by nobody | G-8 |

**Found by this record's author in the second round, by reading the planned tests:**

| Place | What the first round said | What the test's code does | Now |
|-------|---------------------------|---------------------------|-----|
| Z-6; O-3 | No test sends a text that is not ASCII through the server: "only the tests of the filter alone meet such characters" | X3 sends four characters of Latin-1 through the scripted server (a letter with an accent, a no-break space, a soft hyphen, a control character), and they arrive as one character each (the plan, `:1026-1027`) | "a text beyond Latin-1, or one sent as UTF-8, as a server sends it" is what nobody runs |
| O-3; Z-3 | "a `MANUAL` run returns a failure at every attempt"; "fails at attempt 4 with the refusal's data" | W1 runs attempts 0, 2 and 5; W3 runs a `REGULAR` run at attempts 4 and 64 and reads the reason only (the plan, `:1470-1501`) | The attempts and the type are named; "by its reason" |
| Z-3 | "the results (a), (b) and (c) with their data" | Only W17 reads the data, of `MANUAL` runs (`:1683-1712`). It also asserts that the data of three kinds with a text of 200 characters of three bytes stay under 1,000 bytes: a test of the app, not only the probe | "each of these failures by its reason, and the data of a `MANUAL` run's failure, which stay under 1,000 bytes …" |
| Z-3 | "Read or derived, and run by nobody: the limits (2) to (6)" | W4 runs a known refusal at attempt 1 and expects a retry (`:1512-1513`): that half of limit (2) is shown | "of limit (2), that a stop by the system raises the attempt count" is what nobody runs |
| O-3 | "a refusal that arrives in a cancelled run is not noted" | W14 asserts the end and the marks (`:1643-1654`) | "ends it as a cancellation and is not marked" |
| O-3 | "the like for a refused MMS and for a refused call-log entry" | K3 and K4 are `MANUAL` runs; all twelve tests of that class run one attempt at attempt 0 (`:1359-1360`) | "the like in a `MANUAL` run"; Z-3 says "each one attempt at attempt 0" |


## Third round (2026-12-26)

After the second review pass ("Second pass" in the review section at the end of this record: PASS, with two new Coulds). Both are taken, and nothing else is changed. Three texts changed (E-8, G-8 and the close-out text of Z-3), so the blobs of CNTR-MODERNIZATION-007 and CNTR-MODERNIZATION-004 after the edits and after the close-out are new; the other three documents keep theirs. The numbers of edits and of marks of open code are as in the second round. The rows of "Second round" stand as they were written; where its last row quotes Z-3 ("each one attempt at attempt 0"), the words are now those of C-14 below.

| Finding | Checked against | What was done | Edit |
|---------|-----------------|---------------|------|
| C-13: "the mark goes with the next backup that succeeds" (the changelog's item 4) and "with the next backup that meets no refusal and no other failure" (limit (7)) are narrower than the rule of "The marks" | The planned `passEnded` and `endPass` (the plan, 3.1 and 3.3): at the normal end of a pass every kind that was queried and not refused is gone through and loses its mark, before the pass's result is decided, also when another kind was refused in it; `holdBack` writes a mark for the refused kind only. The planned test W19 expects `refused=[SMS] through=[MMS, CALLLOG]` | Both places are worded after the rule. Item 4: "… the refusal's mark goes with the next pass that goes through the kind and ends without another failure (CNTR-MODERNIZATION-004 v8, Error Handling, "The marks")". Limit (7): "… its mark goes as "The marks" says: with the next pass that goes through the MMS and ends without another failure, also when another kind is refused in that pass". E-13's own sentence stays, as the reviewer says: it tells what a backup without a refusal and without another failure does, not when the mark goes | E-8, G-8 |
| C-14: "12 tests, each one attempt at attempt 0" is untrue of K7 | The plan's file F-5: eleven tests run one backup; K7 runs two, a `MANUAL` one and then a `REGULAR` one (`:1288-1298`); the class's one helper starts every backup as one attempt at attempt 0 (`:1359-1360`) | "12 tests; every backup in them is one attempt at attempt 0, and one test runs two backups, a `MANUAL` one and then a `REGULAR` one" | Z-3 |


---

## Finding

### Description

Story U-088 is planned and not built. When it is built, six groups of sentences in approved documents are untrue or say too little:

1. **The mail port has three exception types under `MailException`, and a refused `APPEND` is a plain `MailException`** (CNTR-MODERNIZATION-007 `:191-220`, `:236`, `:396-399`; DES-MODERNIZATION-009 `:150`, `:186`, `:291`). The story adds a fourth type, `MessageRefusedException`, thrown for a refused `APPEND` and for nothing else.
2. **"Not promised here: what the owner is shown about the server's reason"** (CNTR-MODERNIZATION-007 `:417`). The new type carries the server's free text, filtered for display.
3. **A refused message holds back everything behind it, the other kinds included** (CNTR-MODERNIZATION-007 `:429-433`), and the comparison with it in Rule 7 (`:513`). After the story it holds back its own kind only.
4. **Every failed run asks for a retry and fails at attempt 4 with `backoff_cap_exceeded`; in a second pass every mail failure fails at once; every `MailException` of a second pass reaches one catch** (CNTR-MODERNIZATION-004 `:354`, `:358`; DES-MODERNIZATION-005 `:386`). After the story a refusal is the exception in all three.
5. **`MainViewModel` maps a failed work to the status shown "without the failure reason"** (CNTR-MODERNIZATION-004 `:360`), and the error state of the screen carries nothing of a refusal (CNTR-MODERNIZATION-006 `:330-333`). After the story it reads one reason.
6. **The known gap "the same date" names only a call that throws** (CNTR-MODERNIZATION-007 `:434-441`). Ruling 196 wants the two ways without a throw named.

A seventh group belongs to bug record BUG-057, whose first criterion ruling 221 has put into the story's plan as a part that can be taken out: CNTR-MODERNIZATION-004's Rule 9 says "there is no further check" between the head of the loop and the upload and "it is not built (BUG-057)" (`:350`), and CNTR-MODERNIZATION-007's Rule 7 names an upload that begins late in the grace (`:631-633`, `:638-639`).

### Is this a change of meaning for the user?

Yes, and it is the product owner's: PO-U ("Limit the hold-up, show reason") and PO-X ("Stop at once, show reason"). The owner sees it in three places. A refused SMS no longer keeps MMS and call-log entries out of the backup. A manual backup that only refusals stopped ends after one attempt with the kind of message and the server's own words, where today it retries for about seven and a half minutes and then shows "Error". An automatic backup that meets a refusal it already knows tries once for each trigger or period instead of five times in about eight minutes; that last point is not the owner's decision but working assumption WA-4, and the contract says so.

Nothing is skipped: the refused message and the later ones of its kind are offered again by every backup that reaches them. What stays possible is said in the contracts as accepted limits ("The accepted limits, and where each stands").

The part for BUG-057 changes nothing the owner sees, unless a second copy of a first message after "Stop" counts: the check makes that less likely, and nobody has seen one.

### Source of Truth

- **For what the code will do:** the plan, sections 3.1 to 3.7 (the planned code, compiled outside the app), 4 (the exact changes) and 5 (the tool with every old and new text of the code). Where a row of the plan's section 11 and the plan's own code differ, this record follows the code and says so ("Against the plan's proposed texts"; "Scope Concerns").
- **For what the code does today:** the code at `70fb7261`, read for this record: `BW:117-165`, `:186-218`, `:279-335`, `:359-438`, `:463-494`, `:502-555`; `Retry` in full; `WC` in full; `BulkFetcher.java` in full; `BackupQueryBuilder.java:50-170`; `BackupItemsFetcher.java:70-96`, `:186-214`, `:404-418`; `Adapter:170-287`, `:414-475`; `VM:120-280`; `Folder:1176-1202`; `MailException.java:60-66`.
- **For what was decided:** the story's "Bound decisions" (PO-U, PO-X, PO-W; rulings 194 to 196), its "Stated limits", its working assumptions, and rulings 221 and 222 in its Implementation Notes.
- **For the documents:** CNTR-MODERNIZATION-004 version 7, CNTR-MODERNIZATION-007 version 4 and CNTR-MODERNIZATION-006 version 1, each read in full at `70fb7261` for this record; DES-MODERNIZATION-005 and DES-MODERNIZATION-009 in the parts that the searches found.

### Evidence

What each new sentence rests on is one of four kinds, and the contracts name the kind where they state a bound or a behaviour:

| Kind | What there is | What there is not |
|------|---------------|-------------------|
| A test of the app | Nothing yet. The plan has 47 tests for the story and one for BUG-057's part; their names are in its section 6 | **No test of the app was run for the plan or for this record.** Every "fails first" and every expected result is derived by reading |
| A probe outside the app that was run | Probe 1: the library's own parser from the last build, the planned type for a refused `APPEND` and the planned filter, on 20 final replies and three direct inputs. Probe 2: WorkManager's own data class (work-runtime 2.9.1) with the three values of the failure: 79, 298, 698 and 696 bytes, against a limit of 10,240 (the plan, section 13) | Neither probe ran the worker, the adapter or a socket |
| Reading | The planned code (the plan's sections 3 to 5), which the planner compiled outside the app; the code at `HEAD` named above; for this record both queries of `BackupQueryBuilder.java` (`:124-142`, `:144-153`), where the plan's author had read one | The planned code is in the plan's text only; this record did not apply the plan's tool or compile anything |
| General knowledge | That a retry of WorkManager carries no data | What WorkManager does with the failure and the attempt count of periodic work is the story's reading of 2.9.1 (its F-9), not read again |

---

## Triage

- **Type:** DCR
- **Root:** the contract layer. The code is as the contracts say today; the story's plan changes the code, and the contracts must lead (the story's start condition 2).
- **Layers Affected:** 2 (contracts; designs). Code and tests follow with story U-088; stories are told by hand-over.
- **Severity Justification:** Medium. Nothing is wrong on a device today. Without this record the build of story U-088 does not start, and after the build three approved contracts would say what the code no longer does.

---

## Impact Analysis

### Layer Impact Matrix

| # | Layer | Affected? | Files | Occurrences | Action Needed |
|---|-------|-----------|-------|-------------|---------------|
| 1 | Decisions (PO-U, PO-X; rulings 195, 196, 221, 222) | — | decision appendix; the story | — | Ground truth |
| 2 | Requirements | No | REQ-MODERNIZATION-020 | 0 | None: its AC-9 and AC-11 are kept (nothing counts as backed up before the server's confirmation), and its note on overlapping operations is cited, not changed |
| 3 | Contracts | Yes | CNTR-MODERNIZATION-007, -004, -006 | 16 + 13 + 3 edits; with BUG-057's part 3 and 5 more | The edits E, G, J (and Q) |
| 4 | Designs | Yes | DES-MODERNIZATION-009, -005 | 4 + 4 edits | The edits L and O |
| 5 | Stories and bug records | Told | U-088, U-089, U-073, BUG-052, BUG-053, BUG-057, BUG-058 | — | Hand-overs, written by the orchestrator; no story is edited by this record |
| 6 | Code and tests | Later | the story's "Affected Code" | — | Story U-088 |

CNTR-MODERNIZATION-005 is not edited: its sentence that a failure of a backup started by a broadcast "shows only in the log and in WorkManager's record" (`:217-219`) stays true, and story U-089 changes that contract next.

### The version steps

Ruling 222 (4) binds: **CNTR-MODERNIZATION-007 goes to version 5** (a new app-owned exception subtype is a revision by that contract's own policy, `:362-364`), **CNTR-MODERNIZATION-004 goes to version 8** (new behaviour of the worker, a new failure reason and two keys; no operation, signature, `BackupType` value, `SchedulerState` variant or invariant changes), and **CNTR-MODERNIZATION-006 stays version 1 and is amended in place**, as CR-020 did (no type, field, signature or value changes). The story's C-9 says "to version 7" for CNTR-MODERNIZATION-004; CR-023 gave that number away after the story was written.

The policy of CNTR-MODERNIZATION-007 also asks for "a `State` update" with a new subtype. `State` is not edited: the plan gives the new type the base type's text, and the screen gets an exception of its own (CNTR-MODERNIZATION-006). The version line and the policy say so (E-5, E-9).

The part for BUG-057 takes no version step of its own: with the part, v8 and v5 each have a second changelog entry that names the part; without it, those entries are not written and Rule 9 keeps "it is not built (BUG-057)".

### Who reads the contracts

- **The developer of story U-088** builds against these texts; the story's IC-4 is checked against them at the close.
- **The plan gates of story U-088** (plan review, contract verification, depth check) read them next, before the build.
- **Story U-089** changes CNTR-MODERNIZATION-004 and CNTR-MODERNIZATION-005 next and builds on the worker's own record of an attempt.
- **Story U-073 and the move to the current mail libraries:** CNTR-MODERNIZATION-007's "Backward compatibility" binds a new adapter to the exception mapping and to Rule 6; from v5 that includes the type for a refusal.
- **BUG-052, BUG-053, BUG-057, BUG-058:** each cites a clause that this record touches or leaves ("Hand-overs").

---

## Proposed Change

### How the edits are written

- Each edit has an id, the document's key in brackets, its line at `70fb7261` as a help, the old text and the new text. **Apply by the text, not by the line.**
- The last line end of a block, before the closing fence, is not part of the text. Many texts begin or end inside a line.
- An insertion spans its place, so that the old text is gone afterwards. **Exceptions: G-13, L-3, O-4, Q-5 and Q-8** only add (the last bullet or paragraph of a file; a table row or a changelog entry before one that stays); their old text stays, once.
- The edits of one part do not overlap, and their order does not matter; the script tries both directions. `id`, `status` and `artifact_type` of every document stay.
- **No edit of the story's part contains or needs a text of BUG-057's part,** and the two parts share no word of any document. E-8 and Q-8 stand next to each other in CNTR-MODERNIZATION-007's changelog, and G-5 and Q-5 in CNTR-MODERNIZATION-004's: the story's edit ends with the bullet's mark `- **`, and the part's edit begins with the next word.
- A document keeps its own line endings; an inserted line gets the ending of its place. In this working copy CNTR-MODERNIZATION-004, -006, -007 and DES-MODERNIZATION-005 have CRLF throughout; DES-MODERNIZATION-009 has LF in its lines 12 to 14 and CRLF elsewhere. Git stores the LF form of all of them.
- Where a new text in CNTR-MODERNIZATION-007 or CNTR-MODERNIZATION-006 is a block of wrapped lines, it is wrapped anew at 96 columns; a line that is changed by hand can be shorter.

| File key | Path |
|----------|------|
| `CNTR-004` | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` |
| `CNTR-006` | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-006-sync-state-repository.md` |
| `CNTR-007` | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-007-mail-transport.md` |
| `DES-005` | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-005-workmanager-scheduler-design.md` |
| `DES-009` | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-009-mail-acl-k9-unpin-design.md` |

### How the code that is not built yet is marked

As CR-023 did it for BUG-049. Each of the two contracts with a version step gets **one note of open code before its changelog** (CNTR-MODERNIZATION-004: item K-7 of its list; CNTR-MODERNIZATION-007: a note of its own), which says how the code differs until story U-088 is done and names every place it affects; the last item of the new changelog entry points to it. Where a document has no such note, the mark stands in the sentence itself: in CNTR-MODERNIZATION-006's new bullet, in the rows of the two designs, and in every sentence of BUG-057's part, which must not lean on the story's note. Two parts say what the new sentences rest on before the build ("What the sentences of v5 rest on" in Rule 6; "What this bullet rests on" in CNTR-MODERNIZATION-004's new bullet); the close-out replaces them by "What was shown". Item K-7 also says that the tests which the new version line and changelog call a gate are planned and do not exist yet. The script counts the marks: none at the start, 11, 2, 7, 3 and 3 in the five documents after the edits (5, 2, 4, 3 and 3 without BUG-057's part), none after the close-out.

### Against the plan's proposed texts

The plan's section 11 has 19 rows. **No row is copied where it says more than is known or than the plan's own code does.** The checks that the orchestrator's instruction for this record asks for are in the rows 3, 5, 6, 9, 10 and 11.

| Plan, row | Here | Taken? Difference, and why |
|-----------|------|----------------------------|
| 1, the hierarchy | E-3 | Taken. Added: that `getCause()` holds the command and the whole reply and is not for display (the plan, 3.4), and who consumes the type |
| 2, the translation table | E-4 | Taken. The generic row keeps a bracket, reworded: "every refused command but a message's `APPEND`, the search for a new message's id included". The plan's sentence on `State` stands in the new row's last cell |
| 3, Rule 6, "Throw" | E-10 | **Taken with one widening and its basis.** "No other failure has that subtype" is a "no other": it rests on a reading of the planned library change (one place constructs the type, `Folder`, the plan's edit U-1; its constructor is not public) and of the planned adapter (one catch, in `appendMessages`). Tests X8, K8b and K8d are planned, not run. The basis stands in the new bullet "What the sentences of v5 rest on" (E-13). Added: that every final reply that is not `OK` counts, also one with another status word than `NO` or `BAD` (the story's Terms; probe 1 ran three such replies), since the rule's existing words say "a tagged `NO` or `BAD`"; and that no other operation of the port throws the type |
| 4, "The server's reason" | E-11 | **Taken and made exact in four points.** (a) "Cut to 200 … never inside a character": the planned filter cuts to 199 units, or to 198 where 199 would split a surrogate pair, and adds an ellipsis; it does not keep a letter together with a combining mark. The text says "at most 200 … no surrogate pair is split". (b) The order (clean, then the user name, then the cut) is said, because the story's AC-5 depends on it. (c) Unicode's class Zs is named with ruling 222 (5). (d) **Two limits that the plan does not state:** the user name is searched in the text as the library has read it, one character for each byte, so a name with characters outside ASCII is not found in a text sent as UTF-8; and a name written in another form is not found. Reasoned by this record's author from the plan's F-1 and the story's F-4; run by nobody (Scope Concern 4). Added: that the text is the server's own and is shown as such; what a change of the mail library must keep (the story's hand-over 3) |
| 5, known gap "refuses every time" | E-12 | **Not taken as worded.** "Each backup tries it again" is not true of a backup that ends before it reaches the kind, of one whose limit per backup was used up before the kind was queried, or of a Skip: the text says "every backup that comes as far as the message" (second round: the first said "that reaches the message's kind", which a pass breaks that ends, or holds the kind back, before it comes to the message). "No other kind" is kept with its three limits beside it: the limit per backup (the plan's row has it), a restore or a Skip beside a held-back SMS (the story's stated limit 3; with REQ-MODERNIZATION-020's own words "six hours or more"), and that only a refused `APPEND` lets a run go on (stated limit 4). What v4 said is kept in one sentence, as history |
| 6, known gap "the same date" | E-13 | **Worded with its basis, and one way more.** A refusal is a way into the gap since version 3, and the text says so; new with v5 is only the mark that goes (second round: the first said "since v5"). The plan read the call-log query in the source and the MMS query's text in a test. This record's author read both queries in `BackupQueryBuilder.java` at `HEAD` (`:124-142`: `date > ?` with the stored date in seconds; `:144-153`: `date > ?`; `:61-64`: the order by date with the limit) and `BulkFetcher.java`. The text says that the ways without a throw are reasoned from that reading and were run by nobody. **A third way without a throw is named, which neither the plan nor ruling 196 has:** a run that is cancelled between two entries of one date, by the same reasoning (Scope Concern 3). Added: what a refusal does in this gap (the story's stated limit 2), with the mark that goes |
| 7, the backup example | E-14 | Taken as a comment; the example leaves the catch out and says so |
| 8, version and changelog of CNTR-MODERNIZATION-007 | E-5 to E-9, E-15 | Taken. The plan names ruling 221 in the changelog; the orchestrator's instruction for this record names 195, 196, 221 and 222, and all four stand. Added: the breaking-change policy's "a `State` update" is answered (E-5, E-9) |
| 9, CNTR-MODERNIZATION-004, the new bullet | G-6, G-7, G-8 | **Not taken as worded in five points.** (a) **"Such a run never returns `Result.success()`" is untrue of the plan's own code:** when a first pass has noted a refusal and then meets the refused XOAUTH2 login, the second pass begins anew (`beginPass()` forgets what the first noted) and can end in success. The text says that a pass with a refusal never ends in success, and names the one case in which a run can (Scope Concern 1). (b) "When an upload fails with `MessageRefusedException`, and only then, the run … goes on": not while the run's job is cancelled; said, with a pointer. (c) "That failure decides the result by the rules above": in a second pass the rule is another (`auth_error_after_refresh`), and a refused login or a missing permission is no retry; the text says "as it does in a run without a refusal". (d) "A mark is removed when a run has gone through its kind": the planned code removes marks only when a pass has ended without another failure (`passEnded` is called at the three normal ends of a pass); a kind that was finished before another failure ended the pass keeps its mark. The text says so (Scope Concern 2). (e) "Marks it in the app's settings": the three keys are named. **Added from the plan's own section 3.2 and from reading:** when the marks are read (once, when the run begins its work, after a wait for its turn); that a kind which is switched off keeps its mark (this author's reading; Scope Concern 5); the two things that follow from (c) for a stopped start and for a replacement (the plan's SC-5); the schedule "Never" (the plan's R5); Android's backup and a changed server (R6; stated limit 7); a kind whose rows could not be read (the plan's 3.2; read in `BackupItemsFetcher.java`); that the key `refused_text` is absent when the first refused kind had no text although a later one had. **G-7 is not in the plan:** the sentence "in a backup's second pass … it fails at once, as every mail failure there does" becomes untrue for a refusal |
| 10, a cancelled job | G-9 | Taken. "Otherwise it is noted and the run goes on to the loop's next check" is kept in other words. **One old sentence is corrected that the plan does not name:** "In the second pass every `MailException` reaches that catch" is untrue of a refused message, which is caught in the loop. Added: that the marks written before a cancel stay |
| 11, the known gap | G-10 | **Not taken as worded in one point.** "Every other reason is not read": the planned `failureOf` reads the reason of every failed backup and compares it with one constant. The text says "is only compared" and "never shown". Added: for whom the reason is shown (a backup that the screen started and still observes), the story's stated limits 6 and 8, and which working assumption the kinds rest on |
| 12, CNTR-MODERNIZATION-006 | J-3 | Taken. Added: who emits the state (`MainViewModel`), the working assumption WA-1 for the kinds in brackets, the limits 6 and 8, and that an automatic backup's refusal has no state |
| 13, the versions of CNTR-MODERNIZATION-004 and -006 | G-2 to G-5, G-11 to G-13; J-2 | Taken |
| 14, DES-MODERNIZATION-009, the translation table | L-3 | Taken, with the mark of open code in the row. **Two rows more, found in this record's searches:** the table of port operations (L-2) and the table of components (L-4) |
| 15, DES-MODERNIZATION-005 | O-2, O-3, O-4 | Taken. The new row names no test class before the build and says that its tests are planned; the class names come with the close-out (Z-9), as the plan's "When" says |
| 16 (B57), Rule 9: the further check | Q-1 | Taken. "What must end within the 2 s is then the upload and its confirmation, counted from a cancel that comes after the check" is said as "an upload is part of that rest only for a cancel that comes after this check". Added: an opening of a folder that itself outlasts the 2 s is cut before an upload has begun (reasoned from the plan's 3.7 and the helper `closingTransport`) |
| 17 (B57), "needs no slow server" | Q-2, Q-3 | **Taken in two edits.** The plan's sentence "which the device check measured at 2.1 to 3.0 s with its upload" would say that the opening was measured; the contract's own sentence is of the whole pass. Q-3 says that the measurement is of the whole pass, and what follows from it without the check and with it; it takes the clause "so that a cancel early in that pass outlasts the grace there" into its old text, because with the check that clause is untrue of a cancel that comes before the check (second round). The device words of the close are Y-4 |
| 18 (B57), "it is not built" | Q-4 | Taken. Added: what the part rests on (one planned test with a transport double; nothing with real sockets), and BUG-057's AC-4 |
| 19 (B57), CNTR-MODERNIZATION-007, "Rule 6 stands" | Q-6, Q-7 | Taken |
| "Checked and not untrue" | — | Read again for this record, in the full reading of the three contracts. **One sentence that the plan's list does not have is untrue after the story:** CNTR-MODERNIZATION-007, Rule 7, "what comes after that message is held back as behind a message that the server refuses every time" (`:513`): a cut search is no refusal, so it holds back every kind. E-16 corrects it in words that are true before and after the build |
| "At the close" | Z-1 to Z-14; Y-1 to Y-9; "What story U-089 must find" | Taken, with a condition for each edit |

### The working assumptions, and where a sentence rests on one

The five working assumptions of the story are the orchestrator's, open to the product owner. Each sentence that rests on one says so in the contract, so that an answer can be followed:

| | Sentences that name the working assumption | What else goes with it if it is overruled |
|---|-----------|-------------------------------------------|
| WA-1 (the screen names the kind) | J-3: "the kinds in brackets …"; G-10: "names the kinds"; O-3: its sentence on the four assumptions | The key `refused_kinds` in G-8, if the screen is then its only reader |
| WA-2 (the idle date moves) | none: no approved text speaks of the idle row's date | Left to the story |
| WA-3 (`BROADCAST_INTENT` is quiet) | G-8, result (b); O-3; O-4 | The tests of O-3 that run the three quiet types |
| WA-4 (a known refusal gets no quick retries) | G-8, result (c), and "The marks" ("they go with (c) if …"); O-3; O-4 | **The marks as a whole,** which exist for (c) alone: the part "The marks" and the limits (2), (3), (5) and (6) of G-8; item 1 of the changelog of v8; the sentence on the refusal's mark in E-13; item K-7 |
| WA-5 (a connection error decides) | G-8, "What the run does", last sentence; G-10 and J-3: what a `MANUAL` attempt does and shows when a connection error decided; O-3 | Nothing more |

G-13 and item 4 of the changelog of v8 (in G-5) name the four assumptions that CNTR-MODERNIZATION-004 rests on. Counted on the applied copies, the words "working assumption" stand 8 times in CNTR-MODERNIZATION-004, 2 times in CNTR-MODERNIZATION-006, 2 times in DES-MODERNIZATION-005, and in no other of the five documents, with or without the part for BUG-057.

If the product owner overrules one before the build, the plan is amended first (the story's start condition 3), and a correction of this record follows it.

### The accepted limits, and where each stands

| Limit (the story's "Stated limits"; the plan's risks R5 and R6) | Where a reader of the rule finds it |
|------|------|
| 1. A limit per backup lets a refused kind hold back the others | CNTR-MODERNIZATION-007, Rule 6, the known gap (E-12, (1)); CNTR-MODERNIZATION-004, the new bullet (G-8, (1)) |
| 2. Two MMS of one second: the refused one is lost, and the backup looks complete | CNTR-MODERNIZATION-007, known gap "the same date" (E-13); a pointer in G-8, (7) |
| 3. A restore or a Skip beside a held-back SMS | CNTR-MODERNIZATION-007, the known gap (E-12, (2)). The advice "no restore while a backup ends in an error" is left to the story |
| 4. A folder that the server refuses to open or to create ends the whole run | CNTR-MODERNIZATION-007 (E-10; E-12, (3)); CNTR-MODERNIZATION-004 (G-8, "What the run does") |
| 5. Text that is not ASCII can look garbled | CNTR-MODERNIZATION-007, "The server's reason" (E-11) |
| 6. The reason needs the open screen and is gone after a process death | CNTR-MODERNIZATION-006 (J-3); CNTR-MODERNIZATION-004, "Known gap" (G-10) |
| 7. Android's own backup carries a mark; so does a changed server | CNTR-MODERNIZATION-004 (G-8, (5)) |
| 8. A connection error in the same run hides the reason | CNTR-MODERNIZATION-004 (G-8; G-10); CNTR-MODERNIZATION-006 (J-3) |
| The schedule "Never" with a known refusal (R5) | CNTR-MODERNIZATION-004 (G-8, (4)) |

**Left to the story and the plan, on purpose:** the cost of the repeats in uploads a day; that the status row keeps its last progress text between the retries of a manual backup that met a connection error (the story's F-8; the plan's SC-10); a rotation and a reopened screen (read, not run); what the idle row's date does (WA-2); and everything of BUG-053.

### CNTR-MODERNIZATION-007, edits E-1 to E-16 (the story's part)

**E-1. [CNTR-007] `:15-16` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-024
id: CNTR-MODERNIZATION-007
~~~
New:
~~~text
  - CR-024
  - CR-025
id: CNTR-MODERNIZATION-007
~~~

**E-2. [CNTR-007] `:119-120` — The interface, the comment of `appendMessages`: the subtype**
Old:
~~~text
        // highest message date among them. Throws otherwise, also when the server refuses
        // a message (Validation Rule 6; v3, CR-021).
~~~
New:
~~~text
        // highest message date among them. Throws otherwise, also when the server refuses
        // a message: then with the subtype MessageRefusedException (Validation Rule 6; v3,
        // CR-021; the subtype: v5, CR-025).
~~~

**E-3. [CNTR-007] `:213-215` — The exception hierarchy: a fourth type (the plan's row 1)**
Old:
~~~text
    // State.isAuthException() (rewired from the k-9 type at State.java:79-81).

(reused, existing — Preserved Core, NOT new)
~~~
New:
~~~text
    // State.isAuthException() (rewired from the k-9 type at State.java:79-81).

mail.transport.MessageRefusedException                // NEW in v5 (CR-025; story U-088)
    extends MailException
    // The server has refused a message: its final (tagged) reply to the message's APPEND
    // was not OK (Validation Rule 6). appendMessages throws it, and nothing else does.
    // MUST expose: String getServerText() — the reply's free text, filtered for display,
    //   or null when there is none (Rule 6, "The server's reason").
    // errorResourceId() is that of MailException, so State needs no new branch and shows
    //   it as it shows the base type. getCause() is the library's exception, whose text
    //   holds the command and the whole reply: for the device log, never for display.
    // Consumed by type in the backup worker's upload loop (CNTR-MODERNIZATION-004 v8,
    //   Error Handling).

(reused, existing — Preserved Core, NOT new)
~~~

**E-4. [CNTR-007] `:236` — The translation table: a row of its own for a refused `APPEND` (the plan's row 2)**
Old:
~~~text
| generic `MessagingException` (connect/folder/append/getMessages/fetch failure; an `APPEND` the server refuses is an append failure, Rule 6) |
~~~
New:
~~~text
| `com.fsck.k9.mail.store.imap.NegativeImapResponseException.RefusedAppend` (v5, CR-025: a nested type that story U-088 adds to the vendored library; the library throws it for a final, tagged reply to an `APPEND` that is not `OK`, and for nothing else) | the adapter's `appendMessages`, at one place | `MessageRefusedException` (carries the reply's free text, filtered, or none; the library's exception is its cause) | the backup worker's upload loop, by TYPE (CNTR-MODERNIZATION-004 v8, Error Handling). `State` needs no new branch: the screen's error state gets an exception of the app's own (CNTR-MODERNIZATION-006, Error Handling) |
| generic `MessagingException` (connect/folder/append/getMessages/fetch failure; every refused command but a message's `APPEND`, the search for a new message's id included, Rule 6) |
~~~

**E-5. [CNTR-007] `:332` — Versioning, Current version (the plan's row 8)**
Old:
~~~text
- **Current version:** v4 (amended in place by CR-023, 2026-12-25, and corrected
~~~
New:
~~~text
- **Current version:** v5 (amended in place by CR-025, 2026-12-26). v5 adds one app-owned exception subtype, `MessageRefusedException`, for a message that the server refuses, with the server's free text for display, and says in Rule 6 what a refusal is and what it holds back. The policy below calls a new subtype a breaking change for `State` and asks for a contract revision and a `State` update. This is the revision (ruling 222 (4)). `State` is not edited: the subtype has the base type's text, and the one consumer that tells it from the base type is the backup worker, which catches it in its upload loop (CNTR-MODERNIZATION-004 v8, Error Handling). No operation and no signature changes, and a consumer that catches `MailException` and does not know the subtype behaves as before. New for the producer is the duty to throw the subtype for a refused `APPEND` and for nothing else; new for the engine is what Rule 6 says a backup does after it. `status` remains `approved`.
- **Previous version:** v4 (amended in place by CR-023, 2026-12-25, and corrected
~~~

**E-6. [CNTR-007] `:333` — Versioning, the bullet of v3**
Old:
~~~text
- **Previous version:** v3 (amended in place by CR-021, 2026-12-24).
~~~
New:
~~~text
- **Version before that:** v3 (amended in place by CR-021, 2026-12-24).
~~~

**E-7. [CNTR-007] `:334` — Versioning, the bullet of v2**
Old:
~~~text
- **Version before that:** v2 (amended in place by DES-MODERNIZATION-012 / REQ-MODERNIZATION-012;
~~~
New:
~~~text
- **Earlier versions:** v2 (amended in place by DES-MODERNIZATION-012 / REQ-MODERNIZATION-012;
~~~

**E-8. [CNTR-007] `:334-338` — The note of open code, and the changelog entry of v5**
Old:
~~~text
no port signature changes).

### Changelog

- **
~~~
New:
~~~text
no port signature changes).

> **Code not yet at v5 (CR-025), until story U-088 is done.** v5 states the target. The code differs in three points. (1) There is no type `MessageRefusedException`: a refused `APPEND` is thrown as a plain `MailException`, like every other refused command, and the vendored library's `NegativeImapResponseException` is not public and has no nested type for it. (2) Nothing reads or filters the free text of a refusing reply; it stands only in the message of the exception's cause, together with the command. (3) The backup worker does not go on after a refusal: a refused message holds back everything that comes after it in the run, the other kinds included, as the known gap said before v5. Affected here: the fourth type of the exception hierarchy and its row in the translation table; the bracket in the interface's comment; in Rule 6 the sentences on the subtype in "Throw", the part "The server's reason", in the known gap "a message the server refuses every time" that the run goes on with the other kinds, and in the known gap "the same date" the sentence on the refusal's mark; the comment of v5 in the backup example. The orchestrator deletes this note when story U-088 closes.

### Changelog

- **v5 — 2026-12-26 (CR-025; story U-088; the product owner's decisions PO-U of 2026-12-24, decision appendix Record 88, and PO-X of the same day, Record 90; the orchestrator's rulings 195, 196, 221 and 222).**
  1. **New app-owned exception subtype `MessageRefusedException`,** a `MailException`. `appendMessages` throws it when the server's final reply to a message's `APPEND` is not `OK`, and nothing else throws it; it has a row of its own in the translation table. The policy below asks for a contract revision for a new subtype: this is it (ruling 222 (4)). No operation and no signature changes, and `State` is not edited.
  2. **Rule 6, "The server's reason",** in place of "Not promised here": the exception carries the reply's free text, filtered for display, or none.
  3. **Rule 6, known gap "a message the server refuses every time":** it holds back the later entries of its own kind and no other kind, because after a refusal the run goes on with the other kinds (CNTR-MODERNIZATION-004 v8, Error Handling); the app never skips a message (PO-U). Three accepted limits are named: a limit per backup, a restore or a Skip beside a held-back SMS, and that only a refused `APPEND` lets a run go on.
  4. **Rule 6, known gap "the same date"** (ruling 196): a refusal is named as a way into it, which it was before v5 too; new with v5 is only that the refusal's mark goes with the next pass that goes through the kind and ends without another failure (CNTR-MODERNIZATION-004 v8, Error Handling, "The marks"). And the gap is open without a throw as well: when a run ends between two entries of one date, and for an entry that becomes visible late. Reasoned from a reading of the two queries; run by nobody; BUG-052 holds the gap.
  5. Consequences in the interface's comment, in the breaking-change policy and in the backup example; a bullet in Rule 6 says what the sentences of v5 rest on.
  6. **Frontmatter:** `CR-025` in `change_records`.
  7. The code reaches items 1 to 3 with story U-088; until then the note above says how it differs.
- **
~~~

**E-9. [CNTR-007] `:364` — Breaking change policy: what v5 did with it**
Old:
~~~text
  branch may be required) — it requires a contract revision and a `State` update. Adding a new
~~~
New:
~~~text
  branch may be required) — it requires a contract revision and a `State` update (v5 is such
  a revision, for `MessageRefusedException`; `State` is not edited for it, and "Current
  version" says why). Adding a new
~~~

**E-10. [CNTR-007] `:398-399` — Rule 6, "Throw": the subtype, and what does not have it (the plan's row 3)**
Old:
~~~text
     whatever its text says, and so is an I/O error. A login refused as the connection is opened
~~~
New:
~~~text
     whatever its text says, and so is an I/O error. A refused `APPEND` has the subtype
     `MessageRefusedException` (v5, CR-025; story U-088). Every final, tagged reply to an
     `APPEND` that is not `OK` counts as one, also a reply with another status word than `NO`
     or `BAD`, which no server that keeps to the protocol sends. No other failure has that
     subtype, and no other operation of the port throws it: not an I/O error, not a reply that
     cannot be read, not a refused login, not a folder that the server refuses to open (a
     refused `SELECT` or `NOOP` at the head of an upload included), and not the search for the
     new message's id after an `OK`, although the library throws the same base class for
     every refused command. A login refused as the connection is opened
~~~

**E-11. [CNTR-007] `:417` — Rule 6: "The server's reason" in place of "Not promised here" (the plan's row 4)**
Old:
~~~text
   - **Not promised here:** what the owner is shown about the server's reason.
~~~
New:
~~~text
   - **The server's reason (v5, CR-025; story U-088; the product owner's decisions PO-U and
     PO-X).** A `MessageRefusedException` carries the refusing reply's free text for display,
     through `getServerText()`: what follows the status word `NO` or `BAD` and an optional
     response code in brackets, up to the carriage return, as the library has read it, one
     character for each byte (a line feed before the carriage return is part of the text and
     becomes a space). Before it is given out it passes one filter, in this order. Every
     control, format, line-separator, paragraph-separator and space-separator character
     (Unicode Cc, Cf, Zl, Zp and Zs; Zs by ruling 222 (5)) and every surrogate without its
     partner counts as a space; a run of them becomes one space, and the ends are trimmed.
     Each occurrence of the account's user name, as it is decoded from the store's URI, is
     replaced by an ellipsis, whatever the case of its letters; an empty name replaces
     nothing. Then a text longer than 200 UTF-16 units is cut so that it has at most 200 and
     ends in an ellipsis; no surrogate pair is split. The text is null when nothing is left,
     when the reply has no free text, and for a reply with another status word than `NO` or
     `BAD`. Everything else is passed on as it is. The filter removes what cannot be shown,
     not what misleads: the text is the server's own, and a consumer shows it as plain text
     and as the server's words, never as a format string or as markup. The exception's own
     message is not for display (the hierarchy above). What is shown, and to whom, is the
     consumer's (CNTR-MODERNIZATION-004 v8, Error Handling; CNTR-MODERNIZATION-006, Error
     Handling). Stated limits (story U-088, stated limit 5; ruling 223 (4)). A text that is
     not ASCII can come out garbled, because the library reads one character for each byte.
     For the same reason a user name with characters outside ASCII is not found in a text
     that the server sends as UTF-8, and a name that the server writes in another form (a
     part of it, or encoded) is not found either (reasoned from the library's reading and
     the filter; run by nobody; the text is shown to the owner alone). What a real mail
     server writes when it refuses, and in which character set, is not known. A change of
     the mail library must keep the type; with a library that gives no free text for a
     failed `APPEND` the text is null (Backward compatibility).
~~~

**E-12. [CNTR-007] `:429-433` — Rule 6, known gap "a message the server refuses every time" (the plan's row 5)**
Old:
~~~text
   - **Known gap: a message the server refuses every time.** Each backup tries it again
     (exception: the next gap), and until the cause is removed it holds back what comes after
     it: a refused SMS the SMS after it in the run and all MMS and call-log entries; a refused
     MMS the later MMS and all call-log entries; a refused call-log entry the later ones. The
     product owner has not decided otherwise (BUG-051, plan, SC-1).
~~~
New:
~~~text
   - **Known gap: a message the server refuses every time (v5, CR-025; story U-088).** The app
     never skips it on its own: the product owner has decided so (PO-U). Every backup that
     comes as far as the message offers it again (exception: the next gap), and until the
     cause is removed it holds back the later entries of its own kind in each run. It holds
     back no other kind: after a refusal, and only then, the run goes on with the other kinds
     (CNTR-MODERNIZATION-004 v8, Error Handling, "A message the mail server refuses"). Before
     v5 a refused SMS also held back all MMS and call-log entries, and a refused MMS all
     call-log entries. Three accepted limits (rulings 195 and 196; story U-088, "Stated
     limits" 1, 3 and 4). (1) With a limit per backup set (the default is none), the kinds
     share the limit in their order, the waiting entries of the refused kind count against it
     in every run, and when they use it up the later kinds are not even queried: a refused
     SMS then holds back MMS and call-log entries as before v5, and a refused MMS call-log
     entries (read in `BulkFetcher`). (2) A held-back SMS waits like any SMS whose upload has
     stopped: if the watermark is put six hours or more above it before the next backup (a
     restore can do that), no later backup takes it (REQ-MODERNIZATION-020, its note of
     2026-12-24 on overlapping operations; as before v5). A Skip marks everything on the
     phone as backed up, the refused and the held-back entries included; the owner asks for
     that with it. (3) Only a refused `APPEND` lets a run go on. A folder that the server
     refuses to open or to create ends the run for every kind, like any other failure and as
     before v5.
~~~

**E-13. [CNTR-007] `:440-442` — Rule 6, known gap "the same date": a refusal, and the ways without a throw (the plan's row 6; ruling 196); a new bullet on what the sentences of v5 rest on**
Old:
~~~text
(added at the close of
     bug record BUG-049).
7. **Closing a transport, and the time limits of a call
~~~
New:
~~~text
(added at the close of
     bug record BUG-049). A refusal is such a throw, as it was before v5: a refused MMS that
     has the second of the MMS stored just before it is not offered again. A later backup
     that meets no refusal and no other failure ends in success, and from v5 on it also
     removes the refusal's mark (CNTR-MODERNIZATION-004 v8, Error Handling), so that the
     entry is missing from the backup and nothing shows it (accepted until BUG-052 is fixed:
     ruling 195; story U-088, stated limit 2). The gap is open without a throw as well
     (named with v5; ruling 196): when a run ends between two entries of one date, because
     the limit per backup falls between them or because the run is cancelled there; and for
     an entry that becomes visible on the phone only after a later one of its kind was
     stored. All of this rests on one reading: the queries for MMS and for the call log ask
     for a date later than the stored one, the MMS query in seconds, in the order of the
     dates and cut at the limit, and neither kind has a look-back (`BackupQueryBuilder`).
     The ways without a throw are reasoned from that reading and were run by nobody. BUG-052
     holds the gap; story U-088 does not build it.
   - **What the sentences of v5 rest on (CR-025), until story U-088 is done.** No test of the
     app has run them. The planned code was read and, outside the app, compiled (the plan of
     story U-088, its sections 3 to 5 and 13). One probe outside the app was run for that
     plan: the library's own parser from the last build, the planned type for a refused
     `APPEND` and the planned filter gave, for 20 final replies and three direct inputs, the
     texts that "The server's reason" describes. That no other failure has the subtype is
     read in the planned change of the library, which constructs the type at one place, the
     test of the final reply to an `APPEND`, and in the planned adapter, which catches it in
     `appendMessages` alone. What a backup does after a refusal is read in the planned
     worker. The tests of story U-088 are planned, and what they are to show is derived, not
     run. The orchestrator replaces this bullet when story U-088 closes.
7. **Closing a transport, and the time limits of a call
~~~

**E-14. [CNTR-007] `:797-799` — Example, backup write path: the catch of a refusal is left out (the plan's row 7)**
Old:
~~~text
            // ... only now: watermark (from confirmedMaxDate), look-back record, count ...
        }
~~~
New:
~~~text
            // ... only now: watermark (from confirmedMaxDate), look-back record, count ...
            // v5 (CR-025): this example leaves one catch out. The worker catches a
            // MessageRefusedException here, by its type, which only the upload throws, holds
            // the refused kind back for the rest of the run and goes on with the other kinds
            // (CNTR-MODERNIZATION-004 v8, Error Handling).
        }
~~~

**E-15. [CNTR-007] `:879` — Notes, the one-line note**
Old:
~~~text
and corrected in place per CR-024. Status: approved.
~~~
New:
~~~text
and corrected in place per CR-024; v5 amended in place per CR-025 (the exception subtype `MessageRefusedException` for a message that the server refuses, and what Rule 6 says of a refusal). Status: approved.
~~~

**E-16. [CNTR-007] `:513-514` — Rule 7, "The time limits of a call": what a cut search holds back (found in the reading; not a row of the plan)**
Old:
~~~text
     after that message is held back as behind a message that the server refuses every time
     (Rule 6). By reading; run by nobody; whether a given server names the id is that server's
~~~
New:
~~~text
     after that message in the run is held back, the other kinds of message included: a search
     that is cut is no refusal in the sense of Rule 6, and the run ends with it. By reading;
     run by nobody; whether a given server names the id is that server's
~~~

### CNTR-MODERNIZATION-004, edits G-1 to G-13 (the story's part)

**G-1. [CNTR-004] `:19-20` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-024
id: CNTR-MODERNIZATION-004
~~~
New:
~~~text
  - CR-024
  - CR-025
id: CNTR-MODERNIZATION-004
~~~

**G-2. [CNTR-004] `:311` — Versioning, Current version (the plan's row 13)**
Old:
~~~text
- **Current version:** v7 (amended in place by CR-023, 2026-12-25, and corrected
~~~
New:
~~~text
- **Current version:** v8 (amended in place by CR-025, 2026-12-26). v8 is non-breaking for consumers: it changes no operation, no signature, no `BackupType` value, no `SchedulerState` variant and no invariant, so no consumer migration is required. What a backup run does after the mail server has refused a message (it goes on with the other kinds; a `MANUAL` run then fails at once and asks for no retry; every other run asks for one unless the refusal was already known), the reason and the two keys that such a failure carries, and that `MainViewModel` reads them for a backup started on the screen (Error Handling), is new behaviour, gated by its tests (Changelog, v8, items 1 to 3). `status` remains `approved`.
- **Previous version:** v7 (amended in place by CR-023, 2026-12-25, and corrected
~~~

**G-3. [CNTR-004] `:312` — Versioning, the bullet of v6**
Old:
~~~text
- **Previous version:** v6 (amended in place by CR-020, 2026-12-24).
~~~
New:
~~~text
- **Version before that:** v6 (amended in place by CR-020, 2026-12-24).
~~~

**G-4. [CNTR-004] `:313` — Versioning, the bullet of v5**
Old:
~~~text
- **Version before that:** v5 (amended in place by CR-018, 2026-12-22).
~~~
New:
~~~text
- **The version before those:** v5 (amended in place by CR-018, 2026-12-22).
~~~

**G-5. [CNTR-004] `:314-318` — The list of open code, and the changelog entry of v8**
Old:
~~~text
(Changelog, v4, item 2); no invariant's clause changes. `status` remains `approved`.

### Changelog

- **
~~~
New:
~~~text
(Changelog, v4, item 2); no invariant's clause changes. `status` remains `approved`.

> **Code not yet at v8 (CR-025).** v8 states the target. Until the work item named in an item is done, the code differs as the item says; the orchestrator deletes the item when that work item closes. The items K-1 to K-6 of the lists for v4 to v7 are done (stories U-076, U-077, U-081, U-083 and U-086; bug record BUG-049).
> - **K-7, until story U-088 is done:** a message that the mail server refuses is a mail failure like any other. The first refusal ends the run, and no later entry of any kind is offered in it. Every run then asks for a retry, a `MANUAL` run too, and fails at attempt 4 with the reason `backoff_cap_exceeded`; in a second pass it fails at once with `auth_error_after_refresh`. No kind is marked, and the reason `message_refused` and the keys `refused_kinds` and `refused_text` do not exist. `MainViewModel` reads nothing of the result of a failed backup, and the screen shows the general error for each. Affected here, all in Error Handling: the bullet "A message the mail server refuses"; the two brackets on a refusal in the bullet "Worker failure"; the sentences on a refused message in "What the worker does when its job is cancelled"; the exception for a refusal in "Known gap". The tests that gate items 1 to 3 of the changelog entry of v8 are planned with story U-088 and do not exist until it is done.

### Changelog

- **v8 — 2026-12-26 (CR-025; story U-088; the product owner's decisions PO-U of 2026-12-24, decision appendix Record 88, and PO-X of the same day, Record 90; the orchestrator's rulings 195, 196, 221 and 222).** Non-breaking for consumers: no operation, signature, `BackupType` value, `SchedulerState` variant or invariant changes. 1. **A message the mail server refuses (Error Handling, a new bullet).** After a refusal, and only then, a backup run goes on with the other kinds of message; the refused kind is marked and waits. A pass in which a kind was refused never ends in success. If nothing else failed, a `MANUAL` run fails at once and asks for no retry (PO-X); every other run asks for a retry under INV-3, or, at attempt 0 with every refused kind already marked, fails at once and waits for its next trigger or period. That failure carries the reason `message_refused`, the refused kinds and the server's filtered text. Any other failure decides as before. The changed behaviour is intended and is gated by the tests of the row "A message the mail server refuses" in DES-MODERNIZATION-005 §Design Validation. 2. **A refusal in a cancelled run (Error Handling).** It is part of the cancellation and is not marked; a run that is cancelled after a refusal ends as a cancellation and not with the refusal's result. 3. **Known gap.** Of a failed backup that the screen started, `MainViewModel` reads the refusal's kinds and text from the result; nothing else of such a result is shown. 4. Three sentences of item 1 rest on working assumptions of story U-088 that the product owner has not answered (WA-3, WA-4 and WA-5), and two of the known gap of item 3 (WA-1 and WA-5); each says so. 5. INV-3's rule and values are unchanged: the cap decides, as before, where a run asks for a retry, and a refused run that reaches it gives the refusal's data in its failure. 6. Frontmatter: `CR-025` in `change_records`. 7. The code reaches items 1 to 3 with story U-088; until then the list of open code above says how it differs.
- **
~~~

**G-6. [CNTR-004] `:354` — Error Handling, "Worker failure": a bracket for a refusal (the plan's row 9, first part)**
Old:
~~~text
A failed `doWork()` returns `Result.retry()`; WorkManager
~~~
New:
~~~text
A failed `doWork()` returns `Result.retry()` (after a refusal by the mail server: the bullet "A message the mail server refuses"); WorkManager
~~~

**G-7. [CNTR-004] `:354` — Error Handling, "Worker failure": the second pass (found in the reading; not a row of the plan)**
Old:
~~~text
as every mail failure there does.
~~~
New:
~~~text
as every mail failure there does that is not a refused message (the bullet "A message the mail server refuses").
~~~

**G-8. [CNTR-004] `:354-355` — Error Handling: a new bullet, "A message the mail server refuses" (the plan's row 9)**
Old:
~~~text
the two figures only happen to be equal (v7, CR-023).
- **No silent swallowing across the port
~~~
New:
~~~text
the two figures only happen to be equal (v7, CR-023).
- **A message the mail server refuses (v8, CR-025; story U-088; the product owner's decisions PO-U and PO-X; rulings 195, 196, 221 and 222).** In this bullet a refusal is the mail transport's `MessageRefusedException`: the server's final reply to the upload of one message was not `OK` (CNTR-MODERNIZATION-007 v5, its Rule 6). A kind is a `DataType` (SMS, MMS, call log; the worker takes the enabled ones in this order). A pass is one fetch of the enabled kinds and one walk through the rows that it returned; a run has one pass, and a second one when its first meets a refused XOAUTH2 login and the token is renewed. **What the run does.** When an upload fails with a refusal while the run's job is active, the worker records nothing for that message (Rule 6 of that contract), notes the kind for the pass, marks it (below), passes over the rows of that kind that are left, without reading them and each behind the loop's check for a cancellation, and goes on with the rows of the other kinds; the folder of the refused kind is not used again in that pass. The refused entry and the later entries of its kind wait: the run's next attempt or the next backup queries them again, and nothing is skipped (PO-U). A run goes on after a refusal and after nothing else. A folder that the server refuses to open or to create, a refused login, a connection error, a reply that cannot be read and a missing permission are no refusal: each ends the pass at once, for every kind, and decides the result of the run as it does in a run without a refusal. That holds in a `MANUAL` run too, and also when a kind was refused earlier in the same pass: the other failure then decides, the refused kind keeps its mark, and the result carries nothing of the refusal (working assumption WA-5 of story U-088, by ruling 196, open to the product owner). **The result.** A pass in which a kind was refused never ends in `Result.success()`. A run can still return it in one case: its first pass noted a refusal and then met the refused XOAUTH2 login; the second pass begins anew, offers every kind again and decides alone, so that a success then says that the server took everything that pass offered. When the loop of a pass has ended with one kind or more refused and nothing else has failed, the worker asks once more whether the job is cancelled ("What the worker does when its job is cancelled") and then returns as follows, in a first pass and in a second alike (before v8 a refusal in a second pass was the failure `auth_error_after_refresh`). (a) A `MANUAL` run returns `Result.failure()`, at every attempt and whether the refusal is new or known, and asks for no retry (PO-X: the owner reads the reason and can tap "Backup" again). It does not end at the refused message: the other kinds are backed up first. (b) Every other run (`INCOMING`, `REGULAR`, and `BROADCAST_INTENT` too: working assumption WA-3 of story U-088, open to the product owner) asks for a retry under INV-3, which gives `Result.retry()` at attempts 0 to 3 and `Result.failure()` from attempt 4 on. (c) But such a run at attempt 0, in which every kind that was refused in the pass was already marked when the run began its work, returns `Result.failure()` at once, without the retries of (b), and is tried again by its next trigger or period (ruling 195; working assumption WA-4 of story U-088, open to the product owner: it narrows PO-X's "automatic backups keep their quiet retries"). The failures of (a), (b) and (c) carry the same data, in (b) in place of the reason `backoff_cap_exceeded`: under `failure_reason` the reason `message_refused`; under `refused_kinds` the refused kinds, as `DataType` names in the worker's order, joined by commas (`SMS,CALLLOG`); under `refused_text` the server's filtered text (CNTR-MODERNIZATION-007, its Rule 6, "The server's reason") for the first refused kind in that order. That key is absent when the reply for the first refused kind had no text, also when the reply for a later kind had one. The data hold nothing else of the server's, no folder name and no account name. A retry carries no data. For periodic work WorkManager records no failure (the bullet above) and, by the story's reading of WorkManager 2.9.1, keeps no data of one. INV-3 does not change: the cap decides, as before, where a run asks for a retry, and it refuses no start. **The marks.** One stored boolean for each kind (`backup_refused_SMS`, `backup_refused_MMS`, `backup_refused_CALLLOG`, in the app's settings file, beside the watermarks). A mark says that a message of the kind was refused, and nothing else: no message, no date, nothing the server said. It is written at every refusal that the worker notes (not at one that arrives while the run's job is cancelled), by every type of backup, a `MANUAL` one too. It is removed when a pass that ended without another failure has gone through the kind: the pass queried the kind and went through every row that the query returned without a refusal, also when the query returned none. Reset and the removal of the account remove all marks. A kind that a pass did not query keeps its mark: one that the limit per backup left out, and one that is switched off. The marks are read once in a run, when it begins its work (after its wait for a turn, if it had one: Rule 9), and they decide (c) and nothing else; they go with (c) if working assumption WA-4 is overruled. No mark keeps a kind out of a run: every backup queries every enabled kind, as far as a limit per backup lets it. A Skip, a restore and a run that ends because auto backup is off read no mark and write none. **Accepted limits, and what follows from the rule as it is written (rulings 195 and 196; story U-088, "Stated limits").** (1) A limit per backup (the default is none) is shared by the kinds in their order. The waiting entries of a refused kind count against it in every pass, and when they use it up no later kind is queried: the refused kind then holds back the later kinds after all, and their marks stay. (2) A start that the system stopped counts as an attempt ("A cancel and a system stop end differently"). A known refusal that is met at attempt 1 or later therefore gets the retries of (b), and after four such stops the first refusal ends one-time work as failed, with the refusal's data, as every mail failure does there. (3) A quiet backup that replaces one which waits for its retry (a new `INCOMING` trigger, a further broadcast) starts at attempt 0 and finds the mark that the replaced one wrote. If it meets only that refusal, it fails at once by (c): the retries of (b) for a new refusal end with the first replacement. (2) and (3) follow from (c) as story U-088 words it; they are derived, not run, and are named for the product owner with WA-4. (4) With the regular schedule "Never" and no change of the phone's messages, nothing tries a known refusal again until the owner taps "Backup" or another app sends the backup broadcast, as before v8 once the retries had ended (derived from the schedules and the triggers; run by nobody). (5) A mark belongs to the settings file that Android's own backup copies to a new phone, and it stays when the owner changes the server or the user name without removing the account. The first refusal there is then taken for a known one and gets none of the retries of (b); every backup still tries every kind, and nothing is lost (read in the app's backup rules, which leave out two other files only; run by nobody). (6) A kind whose rows could not be read comes back from the fetch as a kind without rows, so it counts as gone through and loses its mark; the next refusal of it is new again (read in `BackupItemsFetcher`; accepted with ruling 195). (7) A refused MMS that has the second of the MMS stored before it is not offered again, as before v8, and its mark goes as "The marks" says: with the next pass that goes through the MMS and ends without another failure, also when another kind is refused in that pass (CNTR-MODERNIZATION-007, its Rule 6, known gap "the same date"; BUG-052). (8) Nothing tells the owner of a refusal in a run that the screen did not start ("Known gap" below; story U-089). **What this bullet rests on, until story U-088 is done.** No test of the app has run it. It is read from the planned code of story U-088 (the plan's sections 3.1 to 3.5; that code was compiled outside the app). One probe outside the app was run for that plan: WorkManager's own data class (work-runtime 2.9.1) took the failure's three values in 79 bytes for three kinds without a text and in 298, 698 and 696 bytes with three texts of 200 units (ASCII, characters of three bytes, surrogate pairs), against the library's limit of 10,240; that 698 is the most for any text of 200 units is reckoned from the encoding, not run. The tests of story U-088 are planned, and what they are to show is derived, not run. That a failed periodic work keeps no data and begins its next period at attempt 0 is the story's reading of WorkManager 2.9.1, not read again. The orchestrator replaces this part when story U-088 closes.
- **No silent swallowing across the port
~~~

**G-9. [CNTR-004] `:358` — Error Handling, "What the worker does when its job is cancelled": a refused message (the plan's row 10)**
Old:
~~~text
In the second pass every `MailException` reaches that catch, also one that is thrown because the second transport cannot be created or because the server refuses the XOAUTH2 login a second time: in a cancelled run each ends as a cancellation.
~~~
New:
~~~text
In the second pass every `MailException` but a refused message reaches that catch, also one that is thrown because the second transport cannot be created or because the server refuses the XOAUTH2 login a second time: in a cancelled run each ends as a cancellation. A refused message (`MessageRefusedException`; v8, CR-025; story U-088) reaches neither of these catches: it is caught inside the upload loop by its type, which only the upload throws, in both passes. While the run's job is cancelled it ends the run as a cancellation there, after the one warning that names it, and its kind is neither noted nor marked. While the job is active it is noted, and the run goes on (the bullet "A message the mail server refuses"); the loop asks for a cancellation before every further row, the rows that it passes over included. When the loop has ended with a refusal noted, the worker asks once more before it returns the refusal's result: a run whose job is cancelled by then ends as a cancellation and returns no `Result`, and the marks that it has written stay.
~~~

**G-10. [CNTR-004] `:360` — Error Handling, "Known gap": one reason is read (the plan's row 11)**
Old:
~~~text
For a backup or restore started on the screen, `MainViewModel` maps `WorkInfo.State` to the status shown, without the failure reason; the end of any other run (`INCOMING`, `REGULAR`, `BROADCAST_INTENT`) is not observed. No story owns this gap.
~~~
New:
~~~text
For a backup or restore started on the screen, `MainViewModel` maps `WorkInfo.State` to the status shown, without the failure reason, with one exception (v8, CR-025; story U-088): of a failed backup that it started and still observes it compares the result's `failure_reason` with `message_refused`, and when the two are equal it reads the refused kinds and the server's filtered text from the result's keys `refused_kinds` and `refused_text` and gives the screen's error state an exception of the app's own that carries them; the status row then names the kinds (working assumption WA-1 of story U-088, open to the product owner) and gives the server's words (CNTR-MODERNIZATION-006, Error Handling). Nothing else of a failed backup's result is shown: the reason of every other failure is only compared, and the worker's general failure reason, which can hold a provider's or a library's own text, is never shown. The refusal's reason is shown only if the screen that started the backup is still open when the backup ends, and it is gone once the process has died (accepted: story U-088, stated limit 6). A `MANUAL` attempt in which a connection error decided asks for a retry at attempts 0 to 3 and shows nothing new; the backup then ends with the refusal's reason if a later attempt meets only the refusal, and with the general error if it ends at the cap of INV-3 or on another failure (working assumption WA-5 of story U-088, open to the product owner; stated limit 8). The end of any other run (`INCOMING`, `REGULAR`, `BROADCAST_INTENT`) is not observed, so a refusal there tells the owner nothing; story U-089 is to change that for automatic backups. No story owns the rest of this gap.
~~~

**G-11. [CNTR-004] `:487` — Notes, Status bullet**
Old:
~~~text
- **Status:** approved (v7 amended in place by CR-023 and corrected in place by CR-024;
~~~
New:
~~~text
- **Status:** approved (v8 amended in place by CR-025; v7 amended in place by CR-023 and corrected in place by CR-024;
~~~

**G-12. [CNTR-004] `:488-489` — Notes, Port javadoc**
Old:
~~~text
and bug record BUG-049 does not edit that file.
- **Amended 2026-11-21 by CR-015 (v3):**
~~~
New:
~~~text
and bug record BUG-049 does not edit that file. v8 changes no operation, and story U-088 does not edit that file (its IC-3).
- **Amended 2026-11-21 by CR-015 (v3):**
~~~

**G-13. [CNTR-004] `:493` — Notes, a new last bullet (the old text stays)**
Old:
~~~text
See the Changelog, v7.
~~~
New:
~~~text
See the Changelog, v7.
- **Amended 2026-12-26 by CR-025 (v8):** after a refusal by the mail server, and only then, a backup run goes on with the other kinds of message and marks the refused kind; a pass with a refusal never ends in success; a `MANUAL` run that only refusals stopped fails at once with the reason `message_refused`, the refused kinds and the server's filtered text, and every other run asks for a retry under INV-3 unless the refusal was already known; a refusal in a cancelled run is part of the cancellation; `MainViewModel` reads the refusal's kinds and text for a backup started on the screen (Error Handling). Sentences of the new bullet and of "Known gap" rest on working assumptions of story U-088 that the product owner has not answered (WA-1, WA-3, WA-4 and WA-5); each says so. See the Changelog, v8.
~~~

### CNTR-MODERNIZATION-006, edits J-1 to J-3 (the story's part; version 1 stays, ruling 222 (4))

**J-1. [CNTR-006] `:10-11` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-020
id: CNTR-MODERNIZATION-006
~~~
New:
~~~text
  - CR-020
  - CR-025
id: CNTR-MODERNIZATION-006
~~~

**J-2. [CNTR-006] `:272` — Versioning, Current version: amended in place (the plan's row 13)**
Old:
~~~text
- **Current version:** v1 (amended in place by CR-020, 2026-12-24: the additive value `WAITING_BACKUP`)
~~~
New:
~~~text
- **Current version:** v1 (amended in place by CR-020, 2026-12-24: the additive value `WAITING_BACKUP`; and by CR-025, 2026-12-26: what the error state of a backup that the mail server refused carries, under Error Handling; no type, field, signature or value changes; ruling 222 (4))
~~~

**J-3. [CNTR-006] `:333-334` — Error Handling: the error state of a refused backup (the plan's row 12)**
Old:
~~~text
  itself; consumers render the error from the carried `State`.
- **Back-pressure.**
~~~
New:
~~~text
  itself; consumers render the error from the carried `State`.
- **The error state of a refused backup (CR-025; story U-088; not in the code until that
  story is done: until then the error state of every failed backup carries a plain
  `MailException`).** When a backup that was started on the screen fails because the mail
  server refused a message and nothing else failed (CNTR-MODERNIZATION-004 v8, Error
  Handling), `MainViewModel` emits a `BackupState` with `state == ERROR` whose `exception` is
  the app-owned `service.exception.RefusedBackupException`. It carries the refused kinds
  (`DataType`, in the worker's order) and the server's filtered text for the first of them,
  or null (CNTR-MODERNIZATION-007 v5, its Rule 6, "The server's reason"); its own message is
  fixed words. Its `errorResourceId()` is the general error text, so `State.getErrorMessage()`
  says "Error" and nothing of the server's, and every reader of the state but the status row
  shows it as any other error. The status row makes its own sentence of the two values: the
  kinds in brackets, by the names the app has for them (working assumption WA-1 of story
  U-088, open to the product owner), and the server's text as an argument of that sentence,
  as plain text; or it says that the server gave no reason. No field, constructor, method
  signature or `SmsSyncState` value changes, and `State` is not edited. Accepted limits (story
  U-088, stated limits 6 and 8). The state is emitted only for a backup that the screen
  started and still observes when it ends; it lives until the next state is emitted, and no
  longer than the process: after the process has died the screen starts at `INITIAL`, and
  the reason is not shown again. A connection error in the same attempt decides in place of
  the refusal (working assumption WA-5 of story U-088, open to the product owner): at
  attempts 0 to 3 the attempt asks for a retry, no error state is emitted, and the status
  row keeps its last progress text until the next attempt (the story's reading of
  WorkManager and of the view model; not run). If a later attempt meets only the refusal,
  the backup ends with this state; if it ends at the cap of INV-3 or on another failure,
  the state is the general one. An automatic backup's refusal has no state here ("Automatic
  backups are not shown" stands; story U-089).
- **Back-pressure.**
~~~

### DES-MODERNIZATION-009, edits L-1 to L-4 (the story's part)

**L-1. [DES-009] `:18-20` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-024
type: ''
id: DES-MODERNIZATION-009
~~~
New:
~~~text
  - CR-024
  - CR-025
type: ''
id: DES-MODERNIZATION-009
~~~

**L-2. [DES-009] `:150` — The table of port operations, `appendMessages`: the subtype (found in the searches; not a row of the plan)**
Old:
~~~text
throws `MailException`, also when the server refuses a message, or `RequiresLoginException` (CNTR-MODERNIZATION-007 v3, Rule 6; CR-021) |
~~~
New:
~~~text
throws `MailException`, also when the server refuses a message (then its subtype `MessageRefusedException`: CNTR-MODERNIZATION-007 v5; CR-025; not in the code until story U-088 is done), or `RequiresLoginException` (CNTR-MODERNIZATION-007 v3, Rule 6; CR-021) |
~~~

**L-3. [DES-009] `:186` — The translation table: the row for a refused `APPEND` (the plan's row 14)**
Old:
~~~text
| generic `MessagingException` (connect/folder/append/fetch failures) | engine catches → `ERROR` |
~~~
New:
~~~text
| `NegativeImapResponseException.RefusedAppend` (a nested type that story U-088 adds to the vendored library: the server's final reply to a message's `APPEND` was not `OK`) | the adapter's `appendMessages`, at one place | `MessageRefusedException` (a `MailException`; carries the reply's free text, filtered for display, or none) | the backup worker's upload loop, by **type**; `State` needs no new branch (CNTR-MODERNIZATION-007 v5, Rule 6; CR-025). Not in the code until story U-088 is done |
| generic `MessagingException` (connect/folder/append/fetch failures) | engine catches → `ERROR` |
~~~

**L-4. [DES-009] `:291` — The table of components: the fourth exception type (found in the searches; not a row of the plan)**
Old:
~~~text
| `MailException` + `TemporaryImapException` + `XOAuth2FailedException` (new `LocalizableException` subtypes) |
~~~
New:
~~~text
| `MailException` + `TemporaryImapException` + `XOAuth2FailedException` (new `LocalizableException` subtypes); from CNTR-MODERNIZATION-007 v5 also `MessageRefusedException`, for a message that the server refuses (CR-025; not in the code until story U-088 is done) |
~~~

### DES-MODERNIZATION-005, edits O-1 to O-4 (the story's part)

**O-1. [DES-005] `:21-23` — Frontmatter, `change_records`**
Old:
~~~text
  - CR-024
type: ''
id: DES-MODERNIZATION-005
~~~
New:
~~~text
  - CR-024
  - CR-025
type: ''
id: DES-MODERNIZATION-005
~~~

**O-2. [DES-005] `:386` — Design Validation, the row "INV-3 backoff fidelity": the exception (the plan's row 15)**
Old:
~~~text
with the reason `backoff_cap_exceeded` at attempts 4 and 64, after it has done its work;
~~~
New:
~~~text
with the reason `backoff_cap_exceeded` at attempts 4 and 64, after it has done its work (from CNTR-MODERNIZATION-004 v8 on a run that ends on nothing but messages the mail server refused is the exception: the row "A message the mail server refuses" below; not in the code until story U-088 is done);
~~~

**O-3. [DES-005] `:392-394` — Design Validation: a new row after the row of BUG-049 (the plan's row 15)**
Old:
~~~text
that a close ends a read on Android's TLS was not run there (the same place, (d)). |

### Public broadcast contract
~~~
New:
~~~text
that a close ends a read on Android's TLS was not run there (the same place, (d)). |
| **A message the mail server refuses (CNTR-MODERNIZATION-004 v8, Error Handling; CNTR-MODERNIZATION-007 v5, its Rule 6; CNTR-MODERNIZATION-006, Error Handling; CR-025)** | Planned with story U-088, which adds the tests and records which of them fail before the change; none of them exists until that story is done, and this row says what they are to show. Through the real worker, adapter and mail library, against a scripted server on the loopback address: after a refused SMS the MMS and the call-log entries of the run are stored, the refused SMS was offered once and no later SMS was offered, in a `MANUAL` and in a `REGULAR` run; the like in a `MANUAL` run for a refused MMS and for a refused call-log entry, for a run in which every kind is refused, and for a refusal that comes instead of the go-ahead; for a refused kind the watermark and the look-back record hold only what was stored; the next backup offers the held-back SMS and uploads nothing twice. Only a refusal lets a run go on: a connection that ends, a refused search for a stored message's id, a reply that cannot be read and a folder that cannot be opened end the run as before, with no other kind offered, and a connection that ends after a refusal decides the result. With a transport double that refuses by kind: a `MANUAL` run returns a failure with the reason `message_refused` at attempts 0, 2 and 5, whether the refusal is new or known; a quiet run of each of the three types with a new refusal asks for a retry at attempts 0 to 3, and a `REGULAR` run fails at attempts 4 and 64 with the reason `message_refused` in place of `backoff_cap_exceeded`; a quiet run of each type at attempt 0 whose refusal was known fails at once, and at attempt 1 it asks for a retry; a known refusal of one kind does not end the retries for a new refusal of another; a mark is written at a refusal, by a `MANUAL` run too, is removed for a kind that was gone through, also for one without rows and in a second pass, is kept for a kind that the limit per backup left out, and is forgotten by `clearLastSyncData()`, which Reset and the removal of the account call (that both call it is read); no mark keeps a kind out of a run; a refusal in a second pass ends as one in a first; a refused login after a refusal is `auth_failed`; a connection error after a refusal in a `MANUAL` run is a retry at attempt 0 and the failure `backoff_cap_exceeded` at attempt 4; a run that is cancelled after a refusal ends as a cancellation and keeps its mark, and a refusal that arrives in a cancelled run ends it as a cancellation and is not marked; the data of a `MANUAL` run's failure hold the reason, the kinds in order and the text of the first, and nothing else, and stay under 1,000 bytes with three kinds and a text of 200 characters of three bytes each; a refused call-log entry has no calendar entry. Through the port: the subtype, and the cases of the filter (two of them on the filter alone). From the view model through WorkManager's test library to the status row: the row names the kinds and gives the server's words character for character, or says that the server gave no reason; three other failed backups, a failure without data and a failed restore are shown as before (that every other failure is shown so is read: one comparison); a refused `MANUAL` backup of the real worker over a transport double ends after one attempt with the reason. Four of these follow working assumptions of story U-088 that the product owner has not answered: `BROADCAST_INTENT` as a quiet run (WA-3), the known refusal (WA-4), the connection error that decides (WA-5) and, on the screen, the kinds in brackets (WA-1); the two contracts say so at each place. Not to be shown by any of them: a refusal by a real mail server; anything on an encrypted connection or on a device (the owner's server refuses nothing); a text beyond Latin-1, or one sent as UTF-8, as a server sends it. |

### Public broadcast contract
~~~

**O-4. [DES-005] `:549` — Notes, a new last paragraph (the old text stays)**
Old:
~~~text
Bug record BUG-049 brought the code there; it is done. No operation of the scheduler port and no constraint or policy of this design changes.
~~~
New:
~~~text
Bug record BUG-049 brought the code there; it is done. No operation of the scheduler port and no constraint or policy of this design changes.

Amended 2026-12-26 by CR-025 (CNTR-MODERNIZATION-004 v8, CNTR-MODERNIZATION-007 v5; CNTR-MODERNIZATION-006 amended in place): after a refusal by the mail server, and only then, a backup run goes on with the other kinds of message; a `MANUAL` run that only refusals stopped fails at once with the server's reason, and every other run retries under INV-3 unless the refusal was already known (the INV-3 validation row; a new validation row). That a backup which another app started is one of these other runs rests on working assumption WA-3 of story U-088, and the exception for a known refusal on WA-4; both are open to the product owner. Story U-088 brings the code there; until it is done the notes of open code in the contracts say how the code differs. No operation of the scheduler port and no constraint or policy of this design changes by it.
~~~

### The part for bug record BUG-057, edits Q-1 to Q-8 (the plan's rows 16 to 19; a part of its own, ruling 222 (8))

**Q-1. [CNTR-004] `:350` — Rule 9: one further check, right before the upload (the plan's row 16)**
Old:
~~~text
Between the check for a cancellation at the head of the loop and the upload there is no further check.
~~~
New:
~~~text
Between the check for a cancellation at the head of the loop and the upload there is one further check (v8, CR-025, its part for bug record BUG-057, AC-1; built with story U-088 by ruling 221): the worker opens the message's folder itself and then asks once more whether the run's job is cancelled, right before the upload. A cancel that has reached the job by then begins no upload: the run ends as a cancellation there, and nothing of the message has been sent. An upload is therefore part of that rest only for a cancel that comes after this check, and an opening of a folder that itself outlasts the 2 s is cut before an upload has begun. (Not in the code until story U-088 is done with that part: until then there is no further check, and an upload begins whenever the calls before it end within the 2 s.)
~~~

**Q-2. [CNTR-004] `:350` — Rule 9: what still needs no slow server (the plan's row 17)**
Old:
~~~text
That needs no slow server: a large message on a slow uplink can do it, and so can the first message of a run; a server that is slow to confirm does it too.
~~~
New:
~~~text
That needs no slow server: a large message on a slow uplink can do it, and a server that is slow to confirm does it too. The first message of a run can do it only by its upload and its confirmation: the time that its folder takes to open does not count for a cancel that comes before the check (the same part of v8, with its note of open code).
~~~

**Q-3. [CNTR-004] `:350` — Rule 9: what the measured pass means without the check and with it (the plan's row 17)**
Old:
~~~text
longer than the grace, so that a cancel early in that pass outlasts the grace there; the passes of later messages lasted 0.4 to 1.0 s. A phone on a mobile network was not measured.
~~~
New:
~~~text
longer than the grace: without the check of v8 the rest of such a pass outlasts the grace when a cancel comes early in it; the passes of later messages lasted 0.4 to 1.0 s. A phone on a mobile network was not measured. That measurement is of the whole pass, the opening of the folder and the upload together. With the check of v8 a cancel that comes in such a pass before the check begins no upload: when the folder is open, the check ends the run, and if the opening outlasts the 2 s, the close cuts the opening first (not in the code until story U-088 is done with that part).
~~~

**Q-4. [CNTR-004] `:350` — Rule 9: the check is part of v8 (the plan's row 18)**
Old:
~~~text
A check for a cancellation right before the upload would spare the first message; it is not built (BUG-057).
~~~
New:
~~~text
A check for a cancellation right before the upload spares the first message for a cancel that comes while its folder is being opened; it is part of v8 (BUG-057, AC-1; not in the code until story U-088 is done with that part). An upload that itself lasts longer than the grace is still cut (BUG-057, AC-3), and that record's three neighbours stay as they are (its AC-4). What the part rests on: a reading of the planned code, and one planned test of the app with a transport double that waits in the opening of a folder (planned; derived, not run); nothing with real sockets, under the real WorkManager or on a device.
~~~

**Q-5. [CNTR-004] `:318` — Changelog: the part's own entry (the old text stays)**
Old:
~~~text
v7 — 2026-12-25 (CR-023; bug record BUG-049;
~~~
New:
~~~text
v8, the part for bug record BUG-057 — 2026-12-26 (CR-025, its edits Q-1 to Q-4; BUG-057, AC-1; the orchestrator's ruling 221, by which the part is built with story U-088 and is left out if the product owner says no or later).** Rule 9: the worker asks once more whether the run is cancelled right before each upload, when the message's folder is open, so that a cancel which comes while a folder is being opened begins no upload. No operation, signature, `BackupType` value, `SchedulerState` variant, invariant or figure changes. BUG-057's AC-2 to AC-4 stay open. The code reaches this with story U-088; until then Rule 9 says at its places how the code differs.
- **v7 — 2026-12-25 (CR-023; bug record BUG-049;
~~~

**Q-6. [CNTR-007] `:631-633` — Rule 7, "Rule 6 stands": an upload no longer begins late in the grace (the plan's row 19)**
Old:
~~~text
     an upload that is itself slow does it, and so does one that begins late in the grace
     because the calls before it, the opening of a folder with its logins, took their time; a
     server that is slow to confirm does it too. If the call returns within the grace, the
~~~
New:
~~~text
     an upload that is itself slow does it, and a server that is slow to confirm does it too.
     An upload does not begin late in the grace because the calls before it, the opening of a
     folder with its logins, took their time: when the folder is open the engine asks once
     more whether the run is cancelled, and a cancelled run begins no upload
     (CNTR-MODERNIZATION-004 v8, Rule 9; v5, CR-025, its part for bug record BUG-057, AC-1; not
     in the code until story U-088 is done with that part: until then such an upload begins).
     If the call returns within the grace, the
~~~

**Q-7. [CNTR-007] `:638-639` — Rule 7, "Rule 6 stands": the pointer (the plan's row 19)**
Old:
~~~text
     second copy in a mail account. What the check on a device measured, and what is not built:
     CNTR-MODERNIZATION-004, Rule 9; BUG-057.
~~~
New:
~~~text
     second copy in a mail account. What the check on a device measured, what of bug record
     BUG-057 is part of v5 and what is not: CNTR-MODERNIZATION-004, Rule 9; BUG-057.
~~~

**Q-8. [CNTR-007] `:338` — Changelog: the part's own entry (the old text stays)**
Old:
~~~text
v4 — 2026-12-25 (CR-023; bug record BUG-049;
~~~
New:
~~~text
v5, the part for bug record BUG-057 — 2026-12-26 (CR-025, its edits Q-6 and Q-7; BUG-057, AC-1; the orchestrator's ruling 221).** Rule 7, "Rule 6 stands": an upload does not begin late in the grace behind the opening of a folder, because the engine asks once more whether the run is cancelled right before the upload (CNTR-MODERNIZATION-004 v8, Rule 9). No operation, signature or exception mapping changes. The code reaches this with story U-088; until then the sentence says how the code differs.
- **v4 — 2026-12-25 (CR-023; bug record BUG-049;
~~~

---

## Close-out edits for the close of story U-088

Applied by the orchestrator after the story's last code commit (`<end>`), all together, with the script's mode `close`. `<start>` is the commit the story's build starts from. They need no version step.

**These texts are written before the build.** They say what the story's tests show, by the plan's section 6, and what its check on a device shows, by the plan's section 10. They are true only if the build ends as planned; the table gives for each edit what must be true and what shows it, and the script prints that line for each edit. **If something in the table does not hold, no close-out edit is applied:** the orchestrator does not run `close`, and the difference goes to an addition to this record or to a new change record, which corrects the texts of the first part as well, and story U-088 is not set to done before that. The notes of open code say "until story U-088 is done", and they keep the contracts true only as long as that holds.

**The searches are those the plan's end step saves** (its step I6, in the story's `evidence/I6-cr.txt`, on the working tree; the counts are the plan's, from its scratch clone on the complete change). The orchestrator repeats them on the committed state with `git grep -nF '<text>' <end> -- <path>`:

| # | Text | Path | Lines |
|---|------|------|-------|
| 1 | `NegativeImapResponseException.RefusedAppend` | `app/src/main`, `k9mail-vendored/src` | 2 |
| 2 | `catch (e: MessageRefusedException)` | `app/src/main` | 1 |
| 3 | `new MessageRefusedException(` | `app/src/main` | 1 |
| 4 | `REASON_MESSAGE_REFUSED` | `app/src/main` | 3 |
| 5 | `KEY_REFUSED_KINDS` | `app/src/main` | 3 |
| 6 | `KEY_REFUSED_TEXT` | `app/src/main` | 3 |
| 7 | `"backup_refused_"` | `app/src/main` | 1 |
| 8 | `status_refused_details` | `app/src/main/res` | 2 |
| 9 | `RefusedBackupException(` | `app/src/main` | 2 |
| 10 | `retryOrGiveUp(` | `app/src/main` | 6 |
| 11 | `attempt.endPass(` | `app/src/main` | 1 |
| 12 | `attempt.begin` | `app/src/main` | 2 |
| 13 | `U-088` | `k9mail-vendored/NOTICE` | 1 |
| 14 | `BUG-057` | `app/src/main` | 1 with the part for BUG-057, 0 without |
| 15 | `transport.openFolder(` | `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` | 2 with the part, 1 without |

- **"Other languages":** `git grep -lF 'status_refused_details' <end> -- 'app/src/main/res/values-*'` prints nothing.
- **"Not touched":** `git diff --numstat <start> <end>` for `sdlc/artifacts/design`, `sdlc/artifacts/requirements`, `gradle`, `settings.gradle`, `build.gradle`, `app/build.gradle`, `app/src/main/AndroidManifest.xml`, and under `app/src/main/java/com/zegoggles/smssync/service/` for `RestoreWorker.kt`, `BackupItemsFetcher.java`, `BackupQueryBuilder.java`, `BulkFetcher.java`, `BackupTurn.kt`, `WorkerCancellation.kt`, and for `app/src/main/java/com/zegoggles/smssync/scheduler` prints nothing. (The documents under `sdlc/artifacts/design` change by this record before `<start>` and by its close-out after `<end>`, not between the two.)
- **Count A:** `git grep -c "@Test" <end> -- <file>` for a test file under `app/src/test/java/com/zegoggles/smssync/`: `mail/transport/RefusalTextTest.kt` 10, `mail/transport/RefusedKindsTest.kt` 12, `service/RefusedBackupResultTest.kt` 20, `activity/RefusedBackupScreenTest.kt` 5, and, with the part for BUG-057, `service/CancelBeforeUploadTest.kt` 1.
- **The end gate:** the story's AC-11, with 0 failed tests; 1164 tests with the part for BUG-057, 1163 without.

If a line of the code is written in another form than the plan has it, a search is adapted; the criteria decide, not the letters.

| Edit | What must be true | What shows it |
|------|-------------------|---------------|
| **Z-1** | The worker goes on after a refusal and after nothing else; it marks the refused kind; a pass with a refusal never ends in success; the results (a), (b) and (c), their data and the marks are as the bullet "A message the mail server refuses" says. The fetch of the phone's messages and the sharing of a limit per backup are as this record read them | Search 2 prints 1 line (one typed catch, in the upload loop of `BackupWorker.kt`); searches 4, 5 and 6 print 3 lines each; search 7 prints 1 line; search 10 prints 6 lines; search 11 prints 1 line; search 12 prints 2 lines; "not touched" prints nothing. The end gate has 0 failed tests. **A second catch of `MessageRefusedException`, or a line for `BulkFetcher.java`, `BackupItemsFetcher.java`, `BackupQueryBuilder.java` or `RestoreWorker.kt` under "not touched", stops the close-out:** limits (1) and (6) of the bullet and the known gap "the same date" are then no longer read |
| **Z-2** | As Z-1 | As Z-1 |
| **Z-3** | The three test classes exist with 12, 20 and 5 tests and passed in the end gate; the figures of the probe are those of the plan's section 13; the story's check on a device recorded that an ordinary manual backup ended in "Done" and claims nothing about a refusal | Count A gives 12 for `RefusedKindsTest.kt`, 20 for `RefusedBackupResultTest.kt` and 5 for `RefusedBackupScreenTest.kt`; the end gate; QA's own run; the implementation log's sentence on AC-1 to AC-3 (the plan's section 8: a scripted server on the loopback address, unencrypted, with a login by `LOGIN`); the plan's section 13, probe 2 (79, 298, 698 and 696 bytes); the story's record of its check on a device, step 1. **If that check was not run, or a backup there did not end in "Done", the close-out stops** |
| **Z-4** | The library throws the nested type at one place and the adapter catches it at one place; the vendored change is listed; nothing else of the library's upload changed | Search 1 prints 2 lines (the throw in `ImapFolder.java`, the catch in `K9MailTransport.java`); search 3 prints 1 line; search 13 prints 1 line; the numstat pairs of `<start>` to `<end>` are `3 2` for `ImapFolder.java`, `43 1` for `NegativeImapResponseException.java`, `19 3` for `K9MailTransport.java` and `8 5` for `MailTransport.java`. **Another pair for `ImapFolder.java` stops the close-out:** Rule 6 and known gap 8 of Rule 7 describe its upload loop as it is |
| **Z-5** | As Z-4 | As Z-4 |
| **Z-6** | The two test classes exist with 10 and 12 tests and passed in the end gate; the tests run against the scripted server, unencrypted, with a login by `LOGIN`; the story's check on a device as in Z-3 | Count A gives 10 for `RefusalTextTest.kt` and 12 for `RefusedKindsTest.kt`; the end gate; the implementation log's sentence on AC-1 to AC-3 (the plan's section 8); the story's record of its check on a device, step 1 |
| **Z-7** | The view model reads the three named keys and nothing else of a failed backup's result; the status row has the two new English texts and no other language file has them; `State.java` is unchanged | Search 9 prints 2 lines; search 8 prints 2 lines; "other languages" prints nothing; `git diff --numstat <start> <end> -- app/src/main/java/com/zegoggles/smssync/service/state/State.java` prints nothing; count A gives 5 for `RefusedBackupScreenTest.kt`; the end gate |
| **Z-8** | Z-1 to Z-7 are applied | The script applies the close-out edits together or not at all |
| **Z-9** | The four classes have 12, 20, 10 and 5 tests, 47 together, and the count of tests rose by 47 for the story's part | Count A; AC-11's count: 1116 at `<start>`, 1163 at `<end>` without the part for BUG-057 and 1164 with it; the added tests are listed by name in the implementation log |
| **Z-10** | As Z-9; no test of the story meets a real mail server, an encrypted connection or a device | As Z-9; the implementation log's sentences on AC-1 to AC-3 and on AC-12 |
| **Z-11** | As Z-1 | As Z-1 |
| **Z-12** | As Z-4 | As Z-4 |
| **Z-13** | As Z-4 | As Z-4 |
| **Z-14** | As Z-4 | As Z-4 |
| **Y-1** | The worker opens the folder and asks once more for a cancellation right before each upload; the product owner has not said no or later to the part (then it is taken out before the build, and this record is applied with `PART_B57 = False`) | Search 14 prints 1 line and search 15 prints 2 lines; count A gives 1 for `CancelBeforeUploadTest.kt`; the end gate; the story's notes on ruling 221 |
| **Y-2** | As Y-1 | As Y-1 |
| **Y-3** | As Y-1 | As Y-1 |
| **Y-4** | As Y-1; and the story's check on a device holds its step 3 with three tries, each stopped within the first second after the tap on "Backup" and each with the time of the tap on "Stop", where the tap fell and whether a line for a stored message follows the cancel; the mail account's label was not read | The story's record of its check on a device, step 3. **If the step was not run, or has another number of tries, or the label was read, the sentence is untrue: the close-out stops, and an addition to this record words what the check showed** |
| **Y-5** | As Y-1 | As Y-1 |
| **Y-6** | As Y-1 | As Y-1 |
| **Y-7** | `CancelBeforeUploadTest` has one test, with a transport double and no socket, and it passed | Count A gives 1 for `CancelBeforeUploadTest.kt`; the end gate; the implementation log's sentence on BUG-057, AC-1 |
| **Y-8** | As Y-1 | As Y-1 |
| **Y-9** | As Y-7 | As Y-7 |

The old text of each close-out edit is written by the edit named in its title; Y-7 and Y-9 change sentences that stand in the documents today and that the first part leaves alone. Z-1 and Z-4 only delete: their new text is the end of their old one.

**Z-1. [CNTR-004] The list of open code (written by G-5)**
Old:
~~~text
> **Code not yet at v8 (CR-025).** v8 states the target. Until the work item named in an item is done, the code differs as the item says; the orchestrator deletes the item when that work item closes. The items K-1 to K-6 of the lists for v4 to v7 are done (stories U-076, U-077, U-081, U-083 and U-086; bug record BUG-049).
> - **K-7, until story U-088 is done:** a message that the mail server refuses is a mail failure like any other. The first refusal ends the run, and no later entry of any kind is offered in it. Every run then asks for a retry, a `MANUAL` run too, and fails at attempt 4 with the reason `backoff_cap_exceeded`; in a second pass it fails at once with `auth_error_after_refresh`. No kind is marked, and the reason `message_refused` and the keys `refused_kinds` and `refused_text` do not exist. `MainViewModel` reads nothing of the result of a failed backup, and the screen shows the general error for each. Affected here, all in Error Handling: the bullet "A message the mail server refuses"; the two brackets on a refusal in the bullet "Worker failure"; the sentences on a refused message in "What the worker does when its job is cancelled"; the exception for a refusal in "Known gap". The tests that gate items 1 to 3 of the changelog entry of v8 are planned with story U-088 and do not exist until it is done.

### Changelog
~~~
New:
~~~text
### Changelog
~~~

**Z-2. [CNTR-004] Changelog of v8, item 7 (written by G-5)**
Old:
~~~text
7. The code reaches items 1 to 3 with story U-088; until then the list of open code above says how it differs.
~~~
New:
~~~text
7. Story U-088 brought the code to items 1 to 3; it is done.
~~~

**Z-3. [CNTR-004] Error Handling, "A message the mail server refuses": what was shown, in place of what the bullet rests on (written by G-8)**
Old:
~~~text
**What this bullet rests on, until story U-088 is done.** No test of the app has run it. It is read from the planned code of story U-088 (the plan's sections 3.1 to 3.5; that code was compiled outside the app). One probe outside the app was run for that plan: WorkManager's own data class (work-runtime 2.9.1) took the failure's three values in 79 bytes for three kinds without a text and in 298, 698 and 696 bytes with three texts of 200 units (ASCII, characters of three bytes, surrogate pairs), against the library's limit of 10,240; that 698 is the most for any text of 200 units is reckoned from the encoding, not run. The tests of story U-088 are planned, and what they are to show is derived, not run. That a failed periodic work keeps no data and begins its next period at attempt 0 is the story's reading of WorkManager 2.9.1, not read again. The orchestrator replaces this part when story U-088 closes.
~~~
New:
~~~text
**What was shown (story U-088).** By tests of the app. With the real worker, adapter and mail library, against a scripted server on the loopback address, unencrypted and with a login by `LOGIN` (`RefusedKindsTest`, 12 tests; every backup in them is one attempt at attempt 0, and one test runs two backups, a `MANUAL` one and then a `REGULAR` one): what a run does after a refused SMS, a refused MMS and a refused call-log entry, after a refusal of every kind and after a refusal that comes instead of the go-ahead, in a `MANUAL` run and, for a refused SMS, in a `REGULAR` run too; what is stored, recorded and marked for the refused kind; that the next backup offers the held-back SMS and uploads nothing twice; and that a connection that ends, a refused search after the `OK`, a reply that cannot be read and a folder that cannot be opened end the run with no other kind offered, a connection that ends after a refusal included. With the real worker over a transport double that refuses by kind (`RefusedBackupResultTest`, 20 tests): result (a) at attempts 0, 2 and 5; the retry of (b) at attempts 0 to 3 for each of the three quiet types, and its failure at attempts 4 and 64 for a `REGULAR` run; result (c) for each quiet type, and the retry of a known refusal at attempt 1; each of these failures by its reason, and the data of a `MANUAL` run's failure, which stay under 1,000 bytes with three kinds and a text of 200 characters of three bytes each; that a mark is written, by a `MANUAL` run too, is removed for a kind that was gone through, also for one without rows and in a second pass, is kept for a kind that the limit per backup left out, and is forgotten by `clearLastSyncData()` (that Reset and the removal of the account call it is read); that no mark keeps a kind out of a run; a refusal in a second pass; a refused login, a connection error and a cancel after a refusal; a refusal that arrives in a cancelled run; and what the worker knows of an attempt when it ends. From the view model through WorkManager's test library to the status row, under Robolectric (`RefusedBackupScreenTest`, 5 tests): what the screen shows for a refused `MANUAL` backup, and that it shows three other failed backups, a failure without data and a failed restore as before (that it does so for every other failure is read: one comparison). Run outside the app, in a probe for the story's plan: WorkManager's own data class (work-runtime 2.9.1) took the failure's three values in 79 bytes for three kinds without a text and in 298, 698 and 696 bytes with three texts of 200 units (ASCII, characters of three bytes, surrogate pairs), against the library's limit of 10,240; that 698 is the most for any text of 200 units is reckoned from the encoding, not run. Read or derived, and run by nobody: that the waiting entries of a refused kind use a limit per backup up (limit (1)); of limit (2), that a stop by the system raises the attempt count; the limits (3) to (7); that a kind which is switched off keeps its mark; a second pass that ends in success after a first pass that had noted a refusal; what the screen shows between the attempts of a `MANUAL` backup that met a connection error; what WorkManager does with the failure and the attempt count of periodic work (the story's reading of 2.9.1); a refusal by a real mail server; and anything of a refusal on a device: the story's check there met none, because the owner's server refuses nothing; an ordinary manual backup still ended in "Done".
~~~

**Z-4. [CNTR-007] The note of open code (written by E-8)**
Old:
~~~text
> **Code not yet at v5 (CR-025), until story U-088 is done.** v5 states the target. The code differs in three points. (1) There is no type `MessageRefusedException`: a refused `APPEND` is thrown as a plain `MailException`, like every other refused command, and the vendored library's `NegativeImapResponseException` is not public and has no nested type for it. (2) Nothing reads or filters the free text of a refusing reply; it stands only in the message of the exception's cause, together with the command. (3) The backup worker does not go on after a refusal: a refused message holds back everything that comes after it in the run, the other kinds included, as the known gap said before v5. Affected here: the fourth type of the exception hierarchy and its row in the translation table; the bracket in the interface's comment; in Rule 6 the sentences on the subtype in "Throw", the part "The server's reason", in the known gap "a message the server refuses every time" that the run goes on with the other kinds, and in the known gap "the same date" the sentence on the refusal's mark; the comment of v5 in the backup example. The orchestrator deletes this note when story U-088 closes.

### Changelog
~~~
New:
~~~text
### Changelog
~~~

**Z-5. [CNTR-007] Changelog of v5, item 7 (written by E-8)**
Old:
~~~text
  7. The code reaches items 1 to 3 with story U-088; until then the note above says how it differs.
~~~
New:
~~~text
  7. Story U-088 brought the code to items 1 to 3; it is done.
~~~

**Z-6. [CNTR-007] Rule 6: what was shown, in place of what the sentences of v5 rest on (written by E-13)**
Old:
~~~text
   - **What the sentences of v5 rest on (CR-025), until story U-088 is done.** No test of the
     app has run them. The planned code was read and, outside the app, compiled (the plan of
     story U-088, its sections 3 to 5 and 13). One probe outside the app was run for that
     plan: the library's own parser from the last build, the planned type for a refused
     `APPEND` and the planned filter gave, for 20 final replies and three direct inputs, the
     texts that "The server's reason" describes. That no other failure has the subtype is
     read in the planned change of the library, which constructs the type at one place, the
     test of the final reply to an `APPEND`, and in the planned adapter, which catches it in
     `appendMessages` alone. What a backup does after a refusal is read in the planned
     worker. The tests of story U-088 are planned, and what they are to show is derived, not
     run. The orchestrator replaces this bullet when story U-088 closes.
~~~
New:
~~~text
   - **What was shown (v5; story U-088).** By tests of the app, against a scripted server on
     the loopback address, unencrypted, with the real adapter and mail library. Through the
     port (`RefusalTextTest`, 10 tests): a refused `APPEND` is a `MessageRefusedException`
     with the server's words and with the library's exception as its cause; through the
     server, these cases of the filter: a reply without words; control characters, a line
     feed, a no-break space and a soft hyphen; a long text; the user name in any case of its
     letters, replaced before the cut; another status word; the signs of a format string
     (`%s`, `%1$d`), markup and a link, which are passed on. A search that is refused after
     the `OK`, and a refused `SELECT`, are no refusal. And, on the filter alone, that an
     empty or a missing user name replaces nothing and that no surrogate pair is cut. With
     the real worker on top (`RefusedKindsTest`, 12 tests): that a refusal holds back its
     own kind only, and that four other failures end the run (CNTR-MODERNIZATION-004 v8,
     Error Handling, "What was shown"). By a probe outside the app, run for the plan of
     story U-088: the library's own parser from the build before the story, the planned type
     and the planned filter gave, for 20 final replies and three direct inputs, the texts
     that "The server's reason" describes. Read or reasoned only, and run by nobody: what a
     real mail server writes when it refuses, and in which character set; a text beyond
     Latin-1, or one sent as UTF-8, as a server sends it (one test sends four characters of
     Latin-1 through the scripted server, and the filter alone meets characters beyond
     them); a user name outside ASCII; the limit per backup and the restore of the known gap
     "a message the server refuses every time"; every way into the known gap "the same
     date"; and anything of a refusal on a device: the story's check there met none, because
     the owner's server refuses nothing; an ordinary manual backup still ended in "Done".
~~~

**Z-7. [CNTR-006] Error Handling, "The error state of a refused backup": the note of open code goes, what was shown comes (written by J-3)**
Old:
~~~text
- **The error state of a refused backup (CR-025; story U-088; not in the code until that
  story is done: until then the error state of every failed backup carries a plain
  `MailException`).** When a backup that was started on the screen fails because the mail
~~~
New:
~~~text
- **The error state of a refused backup (CR-025; story U-088; the state, its general text
  for other readers and what the status row makes of it are shown by the five tests of
  `RefusedBackupScreenTest`, from the view model through WorkManager's test library to the
  status row under Robolectric, and on no device; the limits at the end of this bullet are
  read, not run).** When a backup that was started on the screen fails because the mail
~~~

**Z-8. [DES-005] The amendment paragraph of this record (written by O-4)**
Old:
~~~text
Story U-088 brings the code there; until it is done the notes of open code in the contracts say how the code differs.
~~~
New:
~~~text
Story U-088 brought the code there; it is done.
~~~

**Z-9. [DES-005] Design Validation, the row "A message the mail server refuses": the test classes (written by O-3)**
Old:
~~~text
Planned with story U-088, which adds the tests and records which of them fail before the change; none of them exists until that story is done, and this row says what they are to show.
~~~
New:
~~~text
Shown by 47 tests in four classes, which story U-088 added (its AC-1 to AC-8) and of which it records those that fail before the change: `RefusedKindsTest` (12 tests), `RefusedBackupResultTest` (20), `RefusalTextTest` (10) and `RefusedBackupScreenTest` (5).
~~~

**Z-10. [DES-005] Design Validation, the same row: what no test shows (written by O-3)**
Old:
~~~text
Not to be shown by any of them:
~~~
New:
~~~text
Not shown by any of them:
~~~

**Z-11. [DES-005] Design Validation, the row "INV-3 backoff fidelity": the mark of open code (written by O-2)**
Old:
~~~text
the row "A message the mail server refuses" below; not in the code until story U-088 is done);
~~~
New:
~~~text
the row "A message the mail server refuses" below);
~~~

**Z-12. [DES-009] The table of port operations, `appendMessages`: the mark of open code (written by L-2)**
Old:
~~~text
CNTR-MODERNIZATION-007 v5; CR-025; not in the code until story U-088 is done), or
~~~
New:
~~~text
CNTR-MODERNIZATION-007 v5; CR-025), or
~~~

**Z-13. [DES-009] The translation table, the row for a refused `APPEND`: the mark of open code (written by L-3)**
Old:
~~~text
(CNTR-MODERNIZATION-007 v5, Rule 6; CR-025). Not in the code until story U-088 is done |
~~~
New:
~~~text
(CNTR-MODERNIZATION-007 v5, Rule 6; CR-025) |
~~~

**Z-14. [DES-009] The table of components, the fourth exception type: the mark of open code (written by L-4)**
Old:
~~~text
for a message that the server refuses (CR-025; not in the code until story U-088 is done) |
~~~
New:
~~~text
for a message that the server refuses (CR-025) |
~~~

**Y-1. [CNTR-004] Rule 9, the further check: the note of open code (written by Q-1)**
Old:
~~~text
is cut before an upload has begun. (Not in the code until story U-088 is done with that part: until then there is no further check, and an upload begins whenever the calls before it end within the 2 s.)
~~~
New:
~~~text
is cut before an upload has begun.
~~~

**Y-2. [CNTR-004] Rule 9, "needs no slow server": the pointer to the note (written by Q-2)**
Old:
~~~text
(the same part of v8, with its note of open code)
~~~
New:
~~~text
(the same part of v8)
~~~

**Y-3. [CNTR-004] Rule 9, the measured pass: the mark of open code (written by Q-3)**
Old:
~~~text
the close cuts the opening first (not in the code until story U-088 is done with that part).
~~~
New:
~~~text
the close cuts the opening first.
~~~

**Y-4. [CNTR-004] Rule 9, the check is part of v8: what was shown, and the words of the check on a device (written by Q-4)**
Old:
~~~text
it is part of v8 (BUG-057, AC-1; not in the code until story U-088 is done with that part). An upload that itself lasts longer than the grace is still cut (BUG-057, AC-3), and that record's three neighbours stay as they are (its AC-4). What the part rests on: a reading of the planned code, and one planned test of the app with a transport double that waits in the opening of a folder (planned; derived, not run); nothing with real sockets, under the real WorkManager or on a device.
~~~
New:
~~~text
it is part of v8 (BUG-057, AC-1; built with story U-088). An upload that itself lasts longer than the grace is still cut (BUG-057, AC-3), and that record's three neighbours stay as they are (its AC-4). What the part rests on: one test of the app with a transport double that waits in the opening of a folder (`CancelBeforeUploadTest`, one test): a run that is cancelled there uploads nothing, and the next backup takes the message. Nothing with real sockets. On a device (the check of story U-088, recorded with the story's evidence; a virtual device and the owner's mail server): a manual backup was stopped three times within the first second after the tap, and the record says for each try where the tap fell (before the pass, before the check or after it) and whether a line for a stored message follows the cancel. No try shows that a second copy cannot arise: the mail account's label was not read.
~~~

**Y-5. [CNTR-004] Changelog, the part's entry: the code is there (written by Q-5)**
Old:
~~~text
The code reaches this with story U-088; until then Rule 9 says at its places how the code differs.
~~~
New:
~~~text
Story U-088 brought the code there; it is done.
~~~

**Y-6. [CNTR-007] Rule 7, "Rule 6 stands": the mark of open code (written by Q-6)**
Old:
~~~text
     (CNTR-MODERNIZATION-004 v8, Rule 9; v5, CR-025, its part for bug record BUG-057, AC-1; not
     in the code until story U-088 is done with that part: until then such an upload begins).
~~~
New:
~~~text
     (CNTR-MODERNIZATION-004 v8, Rule 9; v5, CR-025, its part for bug record BUG-057, AC-1).
~~~

**Y-7. [CNTR-007] Rule 7, "What was shown", (c): a cancel early in a pass was run by one test, with a double (the old text is at `:718-719` of HEAD)**
Old:
~~~text
     leaves a second copy ("Rule 6 stands": nobody ran a cancel early in a pass of the loop, or
     a large message on a slow link); that the close at a cancel has a thread of its own; that
~~~
New:
~~~text
     leaves a second copy ("Rule 6 stands": a cancel early in a pass of the loop was run by one
     test of the app, with a transport double that waits in the opening of a folder and with
     no real socket (`CancelBeforeUploadTest`, story U-088; bug record BUG-057, AC-1); nobody
     ran a large message on a slow link); that the close at a cancel has a thread of its own;
     that
~~~

**Y-8. [CNTR-007] Changelog, the part's entry: the code is there (written by Q-8)**
Old:
~~~text
The code reaches this with story U-088; until then the sentence says how the code differs.
~~~
New:
~~~text
Story U-088 brought the code there; it is done.
~~~

**Y-9. [DES-005] Design Validation, the row of BUG-049: a cancel early in a pass (the old text is at `:392` of HEAD)**
Old:
~~~text
a reply that comes near the end of the grace, a cancel that falls early in a pass of the loop, anything on a device.
~~~
New:
~~~text
a reply that comes near the end of the grace, a cancel that falls early in a pass of the loop with real sockets (with a transport double that waits in the opening of a folder it is shown by `CancelBeforeUploadTest`, one test, which story U-088 added for bug record BUG-057, AC-1: the run uploads nothing), anything on a device.
~~~

### What story U-089 must find at the close

Story U-089 changes CNTR-MODERNIZATION-004 and CNTR-MODERNIZATION-005 next and builds on what story U-088 leaves in the code (its IC-5). This is the plan's "At the close", item 4, as a list that the orchestrator checks at `<end>` and hands over; it is no edit of a document. Each name is the plan's; if a name differs at `<end>`, the real one is handed over, and that is no reason to stop (story U-089, its start conditions).

| What | Where, and how it is checked at `<end>` |
|------|------------------------------------------|
| CNTR-MODERNIZATION-004 at version 8, with the bullet "A message the mail server refuses" and the changed "Known gap" | The script's line "current versions" after `close`; the sentence "The end of any other run (`INCOMING`, `REGULAR`, `BROADCAST_INTENT`) is not observed" stands once, followed by "so a refusal there tells the owner nothing; story U-089 is to change that for automatic backups. No story owns the rest of this gap." Story U-089's own "For the change record", C-2, quotes the old end of that sentence ("is not observed. No story owns this gap.") and must be read against the new one |
| The worker's own record of an attempt: `BackupWorker.attempt`, a `BackupAttempt` with `didBackup`, `successful`, `refused`, `goneThrough` and `failedOtherwise`; complete when `doWork` returns a result, and silent on an attempt that ends as a cancellation | `git grep -n "class BackupAttempt" <end> -- app/src/main` prints 1 line; search 12 prints 2 lines |
| **Two things about that record which the story's words do not say** (this record's Scope Concerns 1 and 2): after a second pass, `refused` and `goneThrough` are those of the second pass alone, so that `successful` can be true although the first pass noted a refusal; and `goneThrough` is filled only when a pass has ended without another failure, so that a kind which was finished before another failure ended the pass is not in it | The plan's section 3.3 (`beginPass`, `endPass`); read by story U-089's planner in the code at its `<start>` |
| The constants `REASON_MESSAGE_REFUSED`, `KEY_REFUSED_KINDS` and `KEY_REFUSED_TEXT` | Searches 4 to 6 |
| The marks: three keys `backup_refused_SMS`, `backup_refused_MMS`, `backup_refused_CALLLOG`, and the three functions `getRefused`, `markRefused` and `clearRefused` of `DataTypePreferences` | Search 7; `git grep -n -e "getRefused()" -e "markRefused(" -e "clearRefused(" <end> -- app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java` prints 3 lines. **Story U-089 does not derive the refused kinds from the marks** (its own start conditions) |
| The term "gone through", as the bullet has it: of a pass that ended without another failure | CNTR-MODERNIZATION-004, the new bullet, "The marks" |
| The count of tests: 1164 with the part for BUG-057, 1163 without | AC-11's count at `<end>` |
| The test fixtures `RefusingTestTransport` and `RefusedTestAttempt` | `git grep -l -e "RefusingTestTransport" -e "RefusedTestAttempt" <end> -- app/src/test` prints at least one file |
| That a failed periodic work keeps no data, so that story U-089 reads the worker's record and not WorkManager's result | The story's F-9; not read again for this record |

### CR-018's open close-out edit X-6

X-6 of CR-018 (story U-073) replaces the sentence "These states are read in the library, not observed on a device; story U-073 observes them." in CNTR-MODERNIZATION-004. No edit of this record contains or touches it. The script counts it: once at the start, after the edits and after the close-out.

---

## Addition of 2026-12-26, at the close of story U-088

Story U-088 is built (commit `83d6272f`), reviewed, checked on a device and validated. This record was applied before the build with `PART_B57 = True` (commit `44c94c51`), and the part for BUG-057 was built. Its 23 close-out edits were written before the build, from the planned tests. **This addition holds each of them against what ran,** replaces seven by texts that say what was shown and no more, adds eight edits that the rulings 225 and 228 and the contract verification's close notes ask for, and gives the conditions of the close-out table as they were found on the commit. The orchestrator runs `closeout` and `close` afterwards.

`<start>` is `9129eeda` and `<end>` is `83d6272f`. Line numbers of code are those of `83d6272f`. "The log" = `sdlc/artifacts/build/sprints/sprint-025/U-088/implementation-log.md`; "the evidence" = the files of `sdlc/artifacts/build/sprints/sprint-025/U-088/evidence/`, named here by their file names; "the QA record", "the code review", "the security review" and "the contract verification" = `qa-results.md`, `review-code.md`, `review-security.md` and `contract-verification.md` in the story's folder. Rulings 224 to 228 are in the story's Implementation Notes.

**What this addition changes outside itself:** the script under "Applier's check" (it knows the seven replaced edits and holds the new blobs after the close-out), the two tables of blobs (their last two columns), "The output" (run again with the script as it stands, on copies of the documents as they were before this record), and two sentences beside the script that name its counts. Nothing else: the rounds, the edits of the first part, the 23 close-out edits and their table, the reviewer's section and "Execution" are as they were. The seven replaced edits stay in the record with their ids; the script reads them and does not apply them.

### What was read for it

In full: the story's rulings 224 to 228; `evidence/device-check.txt`; bug record BUG-061; the log's head, summary, "The Three Lists" and "In the Plan's Words"; the QA record's parts on the injections, on M-14, on the device check, on this record's conditions, "Shown by Nothing" and "Not Examined"; the code review's warnings and observations; the contract verification's second pass, sections 4 and 5. In the evidence: the totals and `RESULT` lines of `I1-red.txt`, `I3-b57red.txt`, `I4-suite.txt`, `I6-gate.txt` and `I6-final.txt`; the failing lines of `M-7.txt` and `M-17.txt`; the lines of `M-14.txt` and `M-14-a2.txt` around the required test and the `RESULT` lines of both. In the code at `83d6272f`: the five new test files, which are letter for letter the files of the plan as amended (compared by script); the loop of `BackupWorker.kt` (`:405-446`); the filter (`MessageRefusedException.java:60-100`); the adapter's folder objects (`K9MailTransport.java:432-458`); the default labels (`DataType.java:16-17`); `AlertResponse.java`; the stored user name (`AuthPreferences.java:204-206`, `:304-306`); the two strings (`strings.xml:73-74`).

### The 23 close-out edits, one by one

"Stands" = every sentence of the edit's new text is true of what ran, and the edit is applied as written. "Replaced" = the edit is not applied; the edit named takes its place, with the same old text.

| Edit | Result | Against what |
|------|--------|--------------|
| Z-1 | Stands | The list of open code goes: the code does what item K-7 said it did not yet do (the searches below), and the tests that the version line calls a gate exist and passed (`I6-gate.txt`) |
| Z-2 | **Replaced by Z-15** | Its sentence is true; the changelog entry gets an item 8 on what the close added, and names the bug records that hold what stays open, BUG-061 among them (ruling 228 (5)) |
| Z-3 | **Replaced by Z-16** | Five things. (1) It did not say how far the tests are proven: each was seen failing at its first failing case only, so the cases for `INCOMING` and `BROADCAST_INTENT` of the retry and of the known refusal, attempts 2 and 5 of a `MANUAL` run and attempt 64 of the cap have only passed (read in `M-17.txt:171-177` and `M-7.txt:179-185`, where the `REGULAR` case fails; since the last round the list is whole and made from all the evidence files, and the `MANUAL` case of a refusal in a second pass, which this row named with the QA record, is not in it: it failed under M-15). (2) The two clauses of "The marks" that no test shows were missing (ruling 225 (3)). (3) Nothing said that the fault M-14 proves none of these tests (rulings 226 and 227). (4) "That a mark outlives the process" and the waits between the attempts were missing from what nobody ran (the QA record, "Shown by Nothing"). (5) The evidence is now named. Everything else of its text is true of the built tests, which are the planned ones |
| Z-4 | Stands | The note of open code goes: searches 1 and 3, and the four numstat pairs |
| Z-5 | **Replaced by Z-17** | As Z-2, for CNTR-MODERNIZATION-007 |
| Z-6 | **Replaced by Z-18** | (1) How far the ten tests are proven, with their evidence. (2) Under M-14 one test of this class failed in each of its two runs (`M-14.txt:153`: `userName_isReplacedInAnyCase_beforeTheTextIsCut`; `M-14-a2.txt:148`: `longText_isCutTo200_andEndsInAnEllipsis`), each as a plain mail failure; the text says that this shows nothing (rulings 226 and 227). (3) The security review's two runs of the built filter are a probe outside the app and are named. (4) "The filter on Android's own runtime" was missing from what nobody ran (BUG-061, item 6). Everything else stands |
| Z-7 | Stands | Five tests of `RefusedBackupScreenTest` passed (`I6-gate.txt:36`); S1 asserts the state, the row's two lines and the general text for another reader; "the limits at the end of this bullet are read, not run" agrees with the QA record's list |
| Z-8 | Stands | — |
| Z-9 | **Replaced by Z-19** | "(its AC-1 to AC-8)" was wrong: AC-8 is met by an edited test of `RefusedAppendTest`, which is none of the 47. "Of which it records those that fail before the change" is now a figure: 31 failed on the version that does nothing, 16 are guards, each seen failing under one fault (the log, "The Three Lists"). The limit of "seen failing" is said, and that two tests assert the published counts (Amendment A1 of the plan) |
| Z-10 | Stands | No test of the story met a real mail server, an encrypted connection or a device (the log, "In the Plan's Words") |
| Z-11 | Stands | — |
| Z-12, Z-13, Z-14 | Stand | Searches 1 and 3 |
| Y-1, Y-2, Y-3 | Stand | Search 14 prints 1 line and search 15 prints 2 (`BackupWorker.kt:435`, `:585`); `CancelBeforeUploadTest` passed at the end gate and failed without the check (`I3-b57red.txt`; `MB-1.txt`). On the device no opening outlasted the 2 s, so the second half of Y-3's sentence ("the close cuts the opening first") stays reasoned |
| Y-4 | **Replaced by Y-10** | **One clause was untrue of what was done, and the figures are now known.** It said that each try was stopped "within the first second after the tap"; the record has the tap on "Stop" 1.26 to 1.46 s after the worker's start line and 0.21 to 0.22 s after the line that the first message is being sent. It said that the record tells for each try where the tap fell; it does, and all three fell before the check, which is now said with what it is concluded from. No try's tap was left unplaced (ruling 225 (3): no words of its own were needed). The evidence of the one test is named |
| Y-5, Y-6 | Stand | — |
| Y-7 | **Replaced by Y-11** | True of the test; the three tries on a device are a second run of "a cancel early in a pass", and the sentence stands in the list of what nobody ran |
| Y-8 | Stands | — |
| Y-9 | Stands | The sentence is of tests of the app; the device is named in the same row's last words, which bug record BUG-049's close wrote |

### The edits that are new

| Edit | Asked for by | Where it stands, and why there |
|------|--------------|--------------------------------|
| Z-20 | Ruling 228 (2); the code review's W-2 | CNTR-MODERNIZATION-004, the new bullet: "the folder object of the refused kind, with its connection". CNTR-MODERNIZATION-007 has no sentence of the like |
| Z-21 | Ruling 228 (5); BUG-061, item 5 | CNTR-MODERNIZATION-004, the new bullet, where it says what becomes of a failure's data: a reader of "For periodic work WorkManager … keeps no data of one" would take it that nothing is stored for a quiet backup |
| Z-22, Z-23 | The contract verification's observation O-2 | CNTR-MODERNIZATION-007, the example's comment and the known gap: "pass" where they said "run", with the one case in which a run has two |
| Z-24 | Ruling 228 (5); BUG-061, items 1, 2 and 6 | CNTR-MODERNIZATION-007, "The server's reason", among the stated limits |
| Z-25, Z-26 | Ruling 228 (5); the security review's note N-4 | CNTR-MODERNIZATION-007, "Throw", right behind "Every final, tagged reply … counts as one", which the case breaks; and Error Handling, whose count of the known unchecked exceptions goes from three to four |
| Z-27 | Ruling 228 (5); BUG-061, item 1 | CNTR-MODERNIZATION-006, the new bullet, where it says that the status row shows the server's text "as plain text" |

**BUG-061's seven items, and where each stands:** item 1 (the quotation marks) in Z-24 and Z-27; item 2 (a name with a blank at its end) in Z-24; item 5 (the text stored with a failed quiet one-time backup) in Z-21; item 6 (desktop Java only) in Z-24 and in Z-18's list; item 7 (the note N-4) in Z-25 and Z-26. **Two are left to the bug record.** Item 4 (only the adapter's one call filters): the contract already binds the producer ("Before it is given out it passes one filter"), and what is open is a safeguard in the code, which goes to story U-073 with the hand-over. Item 3 (the filter walks a whole line before it cuts: 16.5 s for a line of 40 million characters on a desktop, by the review's run): no sentence of "The server's reason" states a time. **It does touch one stated bound,** and that is named here for the orchestrator and not edited: CNTR-MODERNIZATION-004's Rule 9 lets the turn be free within 5 s of a cancel but for ten accepted limits, and by the review's reasoning the filter's time runs on the worker's thread and is not ended by a cancel. It needs a reply of many million characters, which no server that works as mail servers do sends, and it was measured on a desktop only; if it is to stand in Rule 9, it is an eleventh limit there, by the record that takes BUG-061 up.

### What each new or changed sentence rests on

| Sentence | Rests on |
|----------|----------|
| The tests passed (Z-16, Z-18, Z-19, Y-10) | `I6-gate.txt`: `BUILD SUCCESSFUL`, `files=118 tests=1164 failures=0 errors=0 skipped=2`; the QA record's own gate run with the same totals |
| What each class shows (Z-16, Z-18) | The test files at `83d6272f`, read in the second round as the plan had them and compared by script now: equal to the amended plan's, which differs from the first plan in one assertion of two tests (the published counts) and in the wait of the screen tests |
| "Seen failing at least once"; "31 … and the 16 others" (Z-16, Z-18, Z-19) | The log, "The Three Lists": lists 1 and 2 with the run for each test; `I1-red.txt` (`RESULT run=RED cases=72 expected-failures=39 matches`); the QA record's own count ("48 of 48 new tests seen failing") |
| "At its first failing case only" (Z-16, Z-19) | Read: `M-17.txt:171-177` (the retry: "end of a refused REGULAR backup at attempt 0", expected `retry`, was `failure(message_refused)`) and `M-7.txt:179-185` (the known refusal: "the first attempt of a REGULAR backup", expected the failure, was `retry`); the tests' loops begin with `REGULAR` (`RefusedBackupResultTest.kt:96`, `:118`, `:412`). Since the last round: a search of the 47 evidence files of the two red runs and of the faults for every failing line of every test ("Last round", the second table) |
| M-14 (Z-16, Z-18) | Rulings 226 and 227; `M-14.txt:202` (`DOES NOT MATCH`), `M-14-a2.txt:207` (`may-fail=23 of-them-failed=1 matches`); `M-14-a2.txt:129` and `:148` |
| The two clauses of "The marks" (Z-16) | Ruling 225 (3); the log's list 3; the QA record, "Shown by Nothing" |
| The folder object (Z-20) | Read: one map entry for each `DataType` (`K9MailTransport.java:434-435`, `:448-457`); `SMS` and `MMS` both take `PreferenceKeys.IMAP_FOLDER` and `Defaults.SMS_FOLDER` (`DataType.java:16-17`). Not run as such: no test asserts which mailbox an MMS goes to after a refused SMS |
| A failed one-time work keeps its data (Z-21) | The security review's reading of WorkManager 2.9.1's class files (its S-5; BUG-061, item 5). **Not read for this record.** That the worker returns the same data for every type is read (`BackupWorker.kt:532`, `:542-544`) |
| A name with a blank at its end; a straight quotation mark (Z-24, Z-27) | Run by the security review on the built filter outside the app (BUG-061, items 1 and 2). Read for this record in the filter: the name is searched as it is stored, as a literal (`MessageRefusedException.java:86-88`), after the text was trimmed (`:85`); a quotation mark is in none of the six classes that become a space (`:99-110`). That the stored name is not trimmed: `AuthPreferences.java:204-206`, `:304-306` |
| Desktop Java only (Z-18, Z-24) | The tests run under Robolectric on the build's Java runtime; the probes ran on a desktop. That nothing which can arrive today depends on the difference is the security review's reasoning |
| The case that is no refusal (Z-25, Z-26) | The security review's note N-4: reasoned from the parser, run by nobody. Read for this record: the nested type's constructor takes the alert's text first, and `AlertResponse.getAlertText` returns the reply's third element as a string when its second is the list `[ALERT]` (`AlertResponse.java:14-25`). The parser was not read |
| The check on a device (Y-10, Y-11; the last words of Z-16 and Z-18) | `device-check.txt`, every figure from its lines 28 to 41; the place of the "sending" line before the opening of the folder is read (`BackupWorker.kt:423`, `:435`) |

### The further close-out edits, Z-15 to Z-27, Y-10 and Y-11

Written as the 23 are. Z-15 to Z-19, Y-10 and Y-11 have the old text of the edit they replace. The old texts of Z-26 and Y-11 stand in CNTR-MODERNIZATION-007 since before this record; every other old text was written by the first part. No two edits of the close-out share a word of a document.

| Edit | What must be true | What shows it |
|------|-------------------|---------------|
| **Z-15** | As Z-1; bug record BUG-061 exists and holds the security review's six findings and its note N-4 | "The conditions of the close-out table, at `83d6272f`" below: all hold. `sdlc/artifacts/stories/BUG-061-the-mail-servers-words-on-the-screen-limits-of-the-filter-and-of-the-sentence.md` is committed with the close |
| **Z-16** | As Z-3; the evidence files that the text names are in `<end>`; the story's check on a device recorded "Done" for an ordinary manual backup and nothing to back up for the next | Holds: count A gives 12, 20 and 5; `I6-gate.txt`, `I1-red.txt`, `M-7.txt`, `M-17.txt` and `device-check.txt` are in `83d6272f`; `device-check.txt`, steps 1 and 2 |
| **Z-17** | As Z-4 and Z-15 | Holds |
| **Z-18** | As Z-6; `M-5.txt`, `M-30.txt` and `M-35.txt` are in `<end>` and name the three guards | Holds: count A gives 10 and 12; the log's table of the guards (X8 under M-5, X9 under M-30, X10 under M-35) |
| **Z-19** | As Z-9: 47 tests in the four classes, 1164 in all; 31 of the 47 fail on the version that does nothing | Holds: count A; 1116 at `9129eeda` and 1164 at `83d6272f`; the log's summary of I1 and its two lists |
| **Z-20** | The adapter keeps one folder object for each kind, and SMS and MMS have one default label | Holds, by reading at `83d6272f` (above) |
| **Z-21** | The worker returns the refusal's data for every type of backup that fails on a refusal | Holds: search 10 (`BackupWorker.kt:532`) and searches 4 to 6 |
| **Z-22** | As Z-1 (the worker holds a kind back for a pass; a second pass begins anew) | Holds: search 12 (`attempt.beginPass()` at `BackupWorker.kt:631`) |
| **Z-23** | As Z-22 | Holds |
| **Z-24** | The filter is as the security review ran it: nothing of the mail port or the library changed after its review | Holds: `git diff --numstat 83d6272f HEAD -- app k9mail-vendored` prints nothing |
| **Z-25** | The library's test of the final reply and its reading of the alert's text are as the review read them | Holds: the numstat pair of `ImapFolder.java` is `3 2`; `AlertResponse.java` is not among the changed files |
| **Z-26** | As Z-25 | Holds |
| **Z-27** | The app's sentence puts the server's text between quotation marks | Holds: search 8 (`strings.xml:73`) |
| **Y-10** | As Y-1; the story's check on a device holds three tries of BUG-057's part with the times that the text names, and the mail account's label was not read | Holds: `device-check.txt:28-41`, `:45` |
| **Y-11** | As Y-7 and Y-10 | Holds |

**Z-15. [CNTR-004] Changelog of v8, item 7, and a new item 8: what the close of story U-088 added (in place of Z-2)**
Old:
~~~text
7. The code reaches items 1 to 3 with story U-088; until then the list of open code above says how it differs.
~~~
New:
~~~text
7. Story U-088 brought the code to items 1 to 3; it is done. 8. **Completed at the close of story U-088 (2026-12-26; CR-025, its addition at the close; the orchestrator's rulings 224 to 228); no version step.** The bullet "A message the mail server refuses" says what was shown and by what: the tests of the app with the evidence of the build, the probe outside the app, and what nobody ran, among it two clauses of "The marks". It says "the folder object of the refused kind, with its connection" where it said "the folder", because SMS and MMS share one mailbox. It says that a failed one-time backup of a quiet type stores the server's filtered text where nothing shows it. The bug records that hold what stays open: BUG-061 (the server's words on the screen, and where they are stored) and, for the same date, BUG-052. No operation, signature, `BackupType` value, `SchedulerState` variant, invariant or figure changes.
~~~

**Z-16. [CNTR-004] Error Handling, "A message the mail server refuses": what was shown, as the build showed it (in place of Z-3)**
Old:
~~~text
**What this bullet rests on, until story U-088 is done.** No test of the app has run it. It is read from the planned code of story U-088 (the plan's sections 3.1 to 3.5; that code was compiled outside the app). One probe outside the app was run for that plan: WorkManager's own data class (work-runtime 2.9.1) took the failure's three values in 79 bytes for three kinds without a text and in 298, 698 and 696 bytes with three texts of 200 units (ASCII, characters of three bytes, surrogate pairs), against the library's limit of 10,240; that 698 is the most for any text of 200 units is reckoned from the encoding, not run. The tests of story U-088 are planned, and what they are to show is derived, not run. That a failed periodic work keeps no data and begins its next period at attempt 0 is the story's reading of WorkManager 2.9.1, not read again. The orchestrator replaces this part when story U-088 closes.
~~~
New:
~~~text
**What was shown (story U-088).** By tests of the app, which passed in the end gate of the build (`evidence/I6-gate.txt` beside the story's plan: 1164 tests, 0 failures, 2 skipped) and in the validation's own run of the gate. With the real worker, adapter and mail library, against a scripted server on the loopback address, unencrypted and with a login by `LOGIN` (`RefusedKindsTest`, 12 tests; every backup in them is one attempt at attempt 0, and one test runs two backups, a `MANUAL` one and then a `REGULAR` one): what a run does after a refused SMS, a refused MMS and a refused call-log entry, after a refusal of every kind and after a refusal that comes instead of the go-ahead, in a `MANUAL` run and, for a refused SMS, in a `REGULAR` run too; what is stored, recorded and marked for the refused kind; that the next backup offers the held-back SMS and uploads nothing twice; and that a connection that ends, a refused search after the `OK`, a reply that cannot be read and a folder that cannot be opened end the run with no other kind offered, a connection that ends after a refusal included. With the real worker over a transport double that refuses by kind (`RefusedBackupResultTest`, 20 tests): result (a) at attempts 0, 2 and 5; the retry of (b) at attempts 0 to 3 for each of the three quiet types, and its failure at attempts 4 and 64 for a `REGULAR` run; result (c) for each quiet type, and the retry of a known refusal at attempt 1; each of these failures by its reason, and the data of a `MANUAL` run's failure, which stay under 1,000 bytes with three kinds and a text of 200 characters of three bytes each; that a mark is written, by a `MANUAL` run too, is removed for a kind that was gone through, also for one without rows and in a second pass, is kept for a kind that the limit per backup left out, and is forgotten by `clearLastSyncData()` (that Reset and the removal of the account call it is read); that no mark keeps a kind out of a run; a refusal in a second pass; a refused login, a connection error and a cancel after a refusal; a refusal that arrives in a cancelled run; and what the worker knows of an attempt when it ends. From the view model through WorkManager's test library to the status row, under Robolectric (`RefusedBackupScreenTest`, 5 tests): what the screen shows for a refused `MANUAL` backup, and that it shows three other failed backups, a failure without data and a failed restore as before (that it does so for every other failure is read: one comparison). How far these 37 tests are proven: each was seen failing at least once, on the version of the code that does nothing (`evidence/I1-red.txt`) or, where it passes there, under one of the faults that the build put into the complete code one at a time (`evidence/M-1.txt` to `evidence/M-36.txt`; the story's implementation log names the run for each). A test stops at its first failing line, so a run proves one asserting line of it, and a line that failed in no run has only passed. Of what is named above these lines are: of (a), attempts 2 and 5; of the retry of (b), attempts 1 to 3 of a `REGULAR` run and every attempt of an `INCOMING` and of a `BROADCAST_INTENT` run (the `REGULAR` case at attempt 0 fails first: `evidence/M-17.txt`), and of its failure attempt 64; of (c) and of the retry of a known refusal at attempt 1, the cases for `INCOMING` and for `BROADCAST_INTENT` (`evidence/M-7.txt`); of the data, the key that is absent, the three kinds in order and the size; of the marks, a kind without rows beside a kind that is backed up, that the kind which the limit left out was not offered, and the kinds that a run offered whose kinds were all marked; that a backup which the server takes ends in success; that a run in which a refusal arrives after the cancel ends as a cancellation (its missing mark is the line that failed); of what the worker knows of an attempt, its lines after an unchecked exception, after a complete success, for a Skip and for a run that ends because auto backup is off; of the tests with the scripted server, the lines on what was offered and on the number of uploads where a line on what the server holds stands before them, what was recorded for a refused call-log entry, and what the server holds after a refusal of every kind; of the screen, the general text for another reader, the row for two kinds from a result that the test makes itself, that the row holds no link, the buttons, and, of the other failures, all but the first of the three failed backups, the failure without data and the failed restore with them. Each fault ran once, M-14 twice. M-14 proves none of these tests: under it the scripted server's conversation breaks, and what a test that uses that server does then is not determined (rulings 226 and 227). Run outside the app, in a probe for the story's plan: WorkManager's own data class (work-runtime 2.9.1) took the failure's three values in 79 bytes for three kinds without a text and in 298, 698 and 696 bytes with three texts of 200 units (ASCII, characters of three bytes, surrogate pairs), against the library's limit of 10,240; that 698 is the most for any text of 200 units is reckoned from the encoding, not run. Read or derived, and run by nobody: that the waiting entries of a refused kind use a limit per backup up (limit (1)); of limit (2), that a stop by the system raises the attempt count; the limits (3) to (7); two clauses of "The marks", that a mark is kept when another failure ends the pass after its kind was gone through, and that the marks are read after the wait for a turn; that a kind which is switched off keeps its mark; that a mark outlives the process; a second pass that ends in success after a first pass that had noted a refusal; the waits of 30, 60, 120 and 240 s between the attempts of a quiet backup; what the screen shows between the attempts of a `MANUAL` backup that met a connection error; what WorkManager does with the failure and the attempt count of periodic work (the story's reading of 2.9.1); a refusal by a real mail server; and anything of a refusal on a device: the story's check there (`evidence/device-check.txt`) met none, because the owner's server refuses nothing; an ordinary manual backup of two messages still ended in "Done", and a second one right after it found nothing to back up.
~~~

**Z-17. [CNTR-007] Changelog of v5, item 7, and a new item 8: what the close of story U-088 added (in place of Z-5)**
Old:
~~~text
  7. The code reaches items 1 to 3 with story U-088; until then the note above says how it differs.
~~~
New:
~~~text
  7. Story U-088 brought the code to items 1 to 3; it is done.
  8. **Completed at the close of story U-088 (2026-12-26; CR-025, its addition at the close; the orchestrator's rulings 224 to 228); no version step.** Rule 6 says what was shown and by what, and what nobody ran. "The server's reason" has a third stated limit of the user name's replacement (a stored name with a blank at its end) and says that the filter has run on a desktop Java runtime only and that the server's words can close a consumer's quotation marks. "Throw" and Error Handling name one known case that is no refusal although its reply is tagged and not `OK` (an unchecked exception; reasoned, run by nobody; as before v5). The known gap "a message the server refuses every time" and the backup example say "pass" where they said "run", as CNTR-MODERNIZATION-004 does. The bug records that hold what stays open: BUG-061 (the filter and the server's words) and, for the same date, BUG-052. No operation, signature or exception mapping changes.
~~~

**Z-18. [CNTR-007] Rule 6: what was shown, as the build showed it (in place of Z-6)**
Old:
~~~text
   - **What the sentences of v5 rest on (CR-025), until story U-088 is done.** No test of the
     app has run them. The planned code was read and, outside the app, compiled (the plan of
     story U-088, its sections 3 to 5 and 13). One probe outside the app was run for that
     plan: the library's own parser from the last build, the planned type for a refused
     `APPEND` and the planned filter gave, for 20 final replies and three direct inputs, the
     texts that "The server's reason" describes. That no other failure has the subtype is
     read in the planned change of the library, which constructs the type at one place, the
     test of the final reply to an `APPEND`, and in the planned adapter, which catches it in
     `appendMessages` alone. What a backup does after a refusal is read in the planned
     worker. The tests of story U-088 are planned, and what they are to show is derived, not
     run. The orchestrator replaces this bullet when story U-088 closes.
~~~
New:
~~~text
   - **What was shown (v5; story U-088).** By tests of the app, against a scripted server on
     the loopback address, unencrypted, with the real adapter and mail library; they passed in
     the end gate of the build (`evidence/I6-gate.txt` beside the story's plan: 1164 tests, 0
     failures). Through the port (`RefusalTextTest`, 10 tests): a refused `APPEND` is a
     `MessageRefusedException` with the server's words and with the library's exception as
     its cause; through the server, these cases of the filter: a reply without words;
     control characters, a line feed, a no-break space and a soft hyphen; a long text; the
     user name in any case of its letters, replaced before the cut; another status word; the
     signs of a format string (`%s`, `%1$d`), markup and a link, which are passed on. A
     search that is refused after the `OK`, and a refused `SELECT`, are no refusal. And, on
     the filter alone, that an empty or a missing user name replaces nothing and that no
     surrogate pair is cut. Each of the ten was seen failing at least once: seven on the
     version of the code that does nothing (`evidence/I1-red.txt`), the other three each
     under one fault that the build put into the complete code (the search and the `SELECT`:
     `evidence/M-5.txt`; the user name: `evidence/M-30.txt`; the surrogate pairs:
     `evidence/M-35.txt`). A test stops at its first failing line, so a run proves one
     asserting line of it, and a line that failed in no run has only passed. Of what is
     named above these are: that the library's exception is the cause; of the replies without
     words, the two with a response code in brackets; the four characters of Latin-1; the
     refused `SELECT` (the worker's test of a folder that cannot be opened failed under the
     same fault); the missing user name; and of the surrogate pairs the cut after an odd
     number of units and the surrogate without its partner. Under one fault, M-14, the
     scripted server's conversation breaks, and what a test that uses that server does then
     is not determined: the failure of one of these ten in each of its two runs shows
     nothing (rulings 226 and 227). With the real
     worker on top (`RefusedKindsTest`, 12 tests): that a refusal holds back its own kind
     only, and that four other failures end the run (CNTR-MODERNIZATION-004 v8, Error
     Handling, "What was shown"). By probes outside the app: for the plan of story U-088 the
     library's own parser from the build before the story, the planned type and the planned
     filter gave, for 20 final replies and three direct inputs, the texts that "The server's
     reason" describes; and the security review of story U-088 ran the built filter for the
     three limits of the user name and for the quotation mark, as "The server's reason"
     says. Read or reasoned only, and run by
     nobody: what a real mail server writes when it refuses, and in which character set; a
     text beyond Latin-1, or one sent as UTF-8, as a server sends it (one test sends four
     characters of Latin-1 through the scripted server, and the filter alone meets
     characters beyond them); a user name outside ASCII, or in another form, through the
     library and a server; the filter on Android's own runtime;
     the limit per backup and the restore of the known gap "a message the server refuses
     every time"; every way into the known gap "the same date"; and anything of a refusal on
     a device: the story's check there (`evidence/device-check.txt`) met none, because the
     owner's server refuses nothing; an ordinary manual backup still ended in "Done".
~~~

**Z-19. [DES-005] Design Validation, the row "A message the mail server refuses": the test classes, and how far the tests are proven (in place of Z-9)**
Old:
~~~text
Planned with story U-088, which adds the tests and records which of them fail before the change; none of them exists until that story is done, and this row says what they are to show.
~~~
New:
~~~text
Shown by 47 tests in four classes, which story U-088 added (its AC-1 to AC-7): `RefusedKindsTest` (12 tests), `RefusedBackupResultTest` (20), `RefusalTextTest` (10) and `RefusedBackupScreenTest` (5). All passed in the build's end gate (1164 tests, 0 failures, 2 skipped). 31 of them failed on the version of the code that does nothing, and the 16 others, which pass there, each failed under one of the faults that the build put into the complete code one at a time; the story's implementation log names the run for each. A test stops at its first failing line, so a run proves one asserting line of it; a line that failed in no run has only passed, among them the cases for `INCOMING` and for `BROADCAST_INTENT`, the later attempts of the retry, of a `MANUAL` run and of the cap, the absent key and the size of the failure's data, and all but the first of the other failures on the screen. The two contracts have the whole list (CNTR-MODERNIZATION-004 v8, Error Handling, and CNTR-MODERNIZATION-007 v5, its Rule 6, each under "What was shown"). Two of the tests also assert the counts that a refused run publishes.
~~~

**Z-20. [CNTR-004] Error Handling, "What the run does": the folder object, not the mailbox (ruling 228 (2); the code review's W-2)**
Old:
~~~text
the folder of the refused kind is not used again in that pass.
~~~
New:
~~~text
the folder object of the refused kind, with its connection, is not used again in that pass. That is said of the object, not of the mailbox on the server: the adapter keeps one folder object with a connection of its own for each kind, and SMS and MMS always have one label, because both read one setting for the folder's name, with one default (the call log has a setting of its own), so that after a refused SMS the MMS of the same pass are uploaded to the same mailbox, over the MMS's own object (read in `K9MailTransport`, `DataType` and `DataTypePreferences`).
~~~

**Z-21. [CNTR-004] Error Handling, "The result": where the failure's data stay (ruling 228 (5); BUG-061, item 5)**
Old:
~~~text
A retry carries no data. For periodic work WorkManager records no failure (the bullet above) and, by the story's reading of WorkManager 2.9.1, keeps no data of one.
~~~
New:
~~~text
A retry carries no data. For periodic work WorkManager records no failure (the bullet above) and keeps no data of one; a failed one-time work keeps its data (both read in the class files of WorkManager 2.9.1, the first for the story, the second by the security review of story U-088). So the server's filtered text of a failed `INCOMING` or `BROADCAST_INTENT` backup is stored in WorkManager's database as that of a `MANUAL` one is, and nothing shows it (held by BUG-061; story U-089 decides whether it reads the text there).
~~~

**Z-22. [CNTR-007] Example, backup write path: "pass" where it said "run" (the contract verification's O-2)**
Old:
~~~text
            // the refused kind back for the rest of the run and goes on with the other kinds
~~~
New:
~~~text
            // the refused kind back for the rest of the pass and goes on with the other kinds
~~~

**Z-23. [CNTR-007] Rule 6, known gap "a message the server refuses every time": "pass" where it said "run" (the contract verification's O-2)**
Old:
~~~text
     cause is removed it holds back the later entries of its own kind in each run. It holds
     back no other kind: after a refusal, and only then, the run goes on with the other kinds
~~~
New:
~~~text
     cause is removed it holds back the later entries of its own kind in each pass (a run has
     a second pass only after a renewed XOAUTH2 login, and that pass offers every kind
     again). It holds back no other kind: after a refusal, and only then, the run goes on
     with the other kinds
~~~

**Z-24. [CNTR-007] Rule 6, "The server's reason": a third limit of the user name; the quotation marks; the filter's time; desktop Java only (ruling 228 (5); BUG-061, items 1, 2, 3 and 6)**
Old:
~~~text
     Handling). Stated limits (story U-088, stated limit 5; ruling 223 (4)). A text that is
     not ASCII can come out garbled, because the library reads one character for each byte.
     For the same reason a user name with characters outside ASCII is not found in a text
     that the server sends as UTF-8, and a name that the server writes in another form (a
     part of it, or encoded) is not found either (reasoned from the library's reading and
     the filter; run by nobody; the text is shown to the owner alone). What a real mail
~~~
New:
~~~text
     Handling). Stated limits (story U-088, stated limit 5; rulings 223 (4) and 228 (5); bug
     record BUG-061 holds those of the filter). A text that is not ASCII can come out
     garbled, because the library reads one character for each byte. For the same reason a
     user name with characters outside ASCII is not found in a text that the server sends as
     UTF-8, and a name that the server writes in another form (a part of it, or encoded) is
     not found either (reasoned from the library's reading and the filter; run by the
     security review of story U-088 on the built filter, outside the app, for a name with an
     umlaut sent as UTF-8 and for a part of an address, and found as stated; through the
     library or a server run by nobody; the text is shown to the owner alone). A stored name
     with a blank at its end is not found in a text that has the name without the blank (run
     by the same review on the built filter). The filter lets a straight quotation mark
     through, so the server's words can close the quotation marks between which a consumer
     shows them, with a straight mark where the app's are curly (run by the same review;
     CNTR-MODERNIZATION-006, Error Handling). The filter walks the whole line before it cuts,
     so its time grows with the line's length (run by the same review on a desktop: 16.5 s
     for a line of 40 million characters with a name of 254); by that review's reasoning this
     time runs on the worker's thread and a cancel does not end it, so the bound of
     CNTR-MODERNIZATION-004's Rule 9 is not stated for it. The filter has run on a desktop
     Java runtime only, in the tests of the app and in the probes; on Android its character
     classes and its search without regard to case use other tables, and the story's check
     on a device could make no refusal (by the same review nothing that can arrive today,
     one character for each byte, depends on the difference: reasoned). What a real mail
~~~

**Z-25. [CNTR-007] Rule 6, "Throw": one known case that is no refusal (ruling 228 (5); the security review's note N-4)**
Old:
~~~text
     `APPEND` that is not `OK` counts as one, also a reply with another status word than `NO`
     or `BAD`, which no server that keeps to the protocol sends. No other failure has that
~~~
New:
~~~text
     `APPEND` that is not `OK` counts as one, also a reply with another status word than `NO`
     or `BAD`, which no server that keeps to the protocol sends. One known case is none,
     although its reply is tagged and not `OK`: a reply that is no status reply and has
     `[ALERT]` with a list in round brackets behind it would make the library throw an
     unchecked exception as it takes the alert's text, and that exception would cross the
     port (reasoned by the security review of story U-088 from the parser; run by nobody; the
     same before v5; held by BUG-061; Error Handling). No other failure has that
~~~

**Z-26. [CNTR-007] Error Handling: a fourth known unchecked exception (ruling 228 (5); the security review's note N-4; the old text stands in the document since before this record)**
Old:
~~~text
exceptions are three: a malformed reply (Rule 6); a further call on a folder whose cut
~~~
New:
~~~text
exceptions are four: a malformed reply (Rule 6); a tagged reply to an `APPEND` that is no status
reply and has `[ALERT]` with a list behind it (Rule 6, "Throw"; reasoned, run by nobody; held by
BUG-061); a further call on a folder whose cut
~~~

**Z-27. [CNTR-006] Error Handling, "The error state of a refused backup": the quotation marks do not bind the server's words (ruling 228 (5); BUG-061, item 1)**
Old:
~~~text
  as plain text; or it says that the server gave no reason. No field, constructor, method
~~~
New:
~~~text
  as plain text; or it says that the server gave no reason. The sentence puts the server's
  text between quotation marks, and the filter lets a straight quotation mark through: the
  server's words can close the quotation themselves, with a straight mark where the app's
  are curly, and read on as if they were the app's (run by the security review of story
  U-088 on the built filter, outside the app; held by BUG-061). No field, constructor, method
~~~

**Y-10. [CNTR-004] Rule 9, the check is part of v8: what was shown, and what the check on a device showed (in place of Y-4)**
Old:
~~~text
it is part of v8 (BUG-057, AC-1; not in the code until story U-088 is done with that part). An upload that itself lasts longer than the grace is still cut (BUG-057, AC-3), and that record's three neighbours stay as they are (its AC-4). What the part rests on: a reading of the planned code, and one planned test of the app with a transport double that waits in the opening of a folder (planned; derived, not run); nothing with real sockets, under the real WorkManager or on a device.
~~~
New:
~~~text
it is part of v8 (BUG-057, AC-1; built with story U-088). An upload that itself lasts longer than the grace is still cut (BUG-057, AC-3), and that record's three neighbours stay as they are (its AC-4). What the part rests on. One test of the app with a transport double that waits in the opening of a folder (`CancelBeforeUploadTest`, one test): a run that is cancelled there uploads nothing, and the next backup takes the message; the test failed without the check (`evidence/I3-b57red.txt` beside the story's plan, and `evidence/MB-1.txt` with the check taken out again) and passes with it. No test with real sockets. On a device (the check of story U-088, `evidence/device-check.txt`: a virtual device at API level 36, the owner's mail server over an encrypted connection, the real WorkManager): three tries, each a manual backup of two new messages with a tap on "Stop" 0.21 to 0.22 s after the log's line that the first message is being sent, which the worker writes before it opens the folder. The runs ended as cancellations 1.423, 1.560 and 1.888 s after the tap, inside the grace, with no line for a stored message and no warning of an exception in a cancelled run, and the backup after each took both messages. So in all three the tap fell before the check, by the lines around it: the code writes no line at the check, and that a run ended there, and not at the loop's head or by the close, is concluded and not seen. No try fell after the check, and no opening outlasted the 2 s. In the four backups of that check that ran to their end, the pass of a first message took 2.0 to 2.7 s. That no second copy arose in the mail account was not looked at: its label was not read.
~~~

**Y-11. [CNTR-007] Rule 7, "What was shown", (c): a cancel early in a pass was run by one test with a double, and three times on a device (in place of Y-7; the old text stands in the document since before this record)**
Old:
~~~text
     leaves a second copy ("Rule 6 stands": nobody ran a cancel early in a pass of the loop, or
     a large message on a slow link); that the close at a cancel has a thread of its own; that
~~~
New:
~~~text
     leaves a second copy ("Rule 6 stands": a cancel early in a pass of the loop was run by one
     test of the app, with a transport double that waits in the opening of a folder and with
     no real socket (`CancelBeforeUploadTest`, story U-088; bug record BUG-057, AC-1), and
     three times on a device, where each run ended before an upload was recorded
     (CNTR-MODERNIZATION-004, Rule 9); nobody ran a large message on a slow link); that the
     close at a cancel has a thread of its own; that
~~~

### The conditions of the close-out table, at `83d6272f`

Run for this addition on the commit, with `git grep -nF '<text>' 83d6272f -- <path>` for the searches. Each line gives the search's number, the number of lines it printed, and where they are.

```text
search 1:  lines=2   K9MailTransport.java:216; ImapFolder.java:1199
search 2:  lines=1   BackupWorker.kt:438
search 3:  lines=1   K9MailTransport.java:218
search 4:  lines=3   MainViewModel.kt:281; BackupWorker.kt:542, :742
search 5:  lines=3   MainViewModel.kt:284; BackupWorker.kt:543, :744
search 6:  lines=3   MainViewModel.kt:286; BackupWorker.kt:544, :746
search 7:  lines=1   DataTypePreferences.java:325
search 8:  lines=2   values/strings.xml:73, :74
search 9:  lines=2   MainViewModel.kt:286; RefusedBackupException.java:23
search 10: lines=6   BackupWorker.kt:168, :341, :532; RestoreWorker.kt:189, :264; WorkerRetry.kt:29
search 11: lines=1   BackupWorker.kt:505
search 12: lines=2   BackupWorker.kt:205, :631
search 13: lines=1   k9mail-vendored/NOTICE:27
search 14: lines=1   BackupWorker.kt:431
search 15: lines=2   BackupWorker.kt:435, :585
other languages:  git grep -lF 'status_refused_details' 83d6272f -- 'app/src/main/res/values-*'   prints nothing
not touched:      git diff --numstat 9129eeda 83d6272f -- <the paths of the list, State.java with them>   prints nothing
count A:          RefusalTextTest.kt 10; RefusedKindsTest.kt 12; RefusedBackupResultTest.kt 20; RefusedBackupScreenTest.kt 5; CancelBeforeUploadTest.kt 1
the count of tests (AC-11's command): 1116 at 9129eeda; 1164 at 83d6272f
numstat 9129eeda 83d6272f:  3 2  ImapFolder.java;  43 1  NegativeImapResponseException.java;  19 3  K9MailTransport.java;  8 5  MailTransport.java
State.java:       git diff --numstat 9129eeda 83d6272f -- <its path>   prints nothing
since the build:  git diff --numstat 83d6272f HEAD -- app k9mail-vendored   prints nothing
```

**Every condition of the table holds,** with the part for BUG-057. Three remarks:

- **Search 12** finds `attempt.begin(` and `attempt.beginPass()`: the count 2 is the plan's, and it means one call of each.
- **The end gate** is `I6-gate.txt` (`files=118 tests=1164 failures=0 errors=0 skipped=2`) and the QA record's own run with the same totals. No Gradle run was made for this addition.
- **The stop rules of Z-3, Z-6 and Y-4** ask for the story's check on a device: it was run; step 1 ended in "Done"; step 3 has three tries, and the label was not read. Y-4's own condition as the second round wrote it ("each stopped within the first second after the tap on "Backup"") is **not** what the record shows, which is why Y-4 is replaced and not applied.

Also checked for "What story U-089 must find": `git grep -n "class BackupAttempt" 83d6272f -- app/src/main` prints 1 line (`BackupWorker.kt:840`); the three functions of the marks are at `DataTypePreferences.java:332`, `:341` and `:348`; `RefusingTestTransport` and `RefusedTestAttempt` are named in three test files. Rulings 221 to 228 are found in the story at `83d6272f`, each by its name in the singular.

### How the close-out is run

From a folder outside every repository, with the script as it stands under "Applier's check" and `PART_B57 = True`, which is the state that was applied:

```text
python -I -X utf8 -B cr025.py <repository root> applied
python -I -X utf8 -B cr025.py <repository root> closeout
python -I -X utf8 -B cr025.py <repository root> close
```

`applied` and `closeout` write nothing. `close` writes the five documents or, if a check is bad, none; what it does when a write fails is said under "Applier's check". No `KEY=blob` argument is needed: the five documents have the blobs that this record's first part left (`git ls-files -s` at `83d6272f`: `1a33cb26…`, `df4d7352…`, `8ed4298b…`, `75da3b2b…`, `53eb0c22…`). The script applies 33 close-out edits: 23 of the story's part (Z-1, Z-4, Z-7, Z-8, Z-10 to Z-28) and 10 of BUG-057's (Y-1 to Y-3, Y-5, Y-6, Y-8 to Y-12).

### The output on copies, and on the repository

Run on 2026-12-26 on fresh copies of the five documents and of this record, taken from the working tree at `83d6272f`, in a scratch folder outside the repository. Where lines are left out, a line in square brackets says how many and of what kind.

```text
$ cr025.py <copies> applied
ok  5 paths, 40 + 8 edits, 28 + 12 close-out edits (7 of them replaced by others) and one condition for each, each found once in the record
PART_B57 = True ; edits 48 ; close-out edits 33
[48 lines left out: `ok`, one for each of the 48 edits of the first part: "old text gone (G-13, L-3, O-4, Q-5, Q-8: stays), new text once"]
ok  CNTR-004 end blob, LF form 1a33cb263074de07dfcbd5f75f8cfc6dac4d30e4
ok  CNTR-004 end blob, working copy (crlf) 9eed1cf761c13ab0eb7d8f74dbf62628db717ee3
ok  CNTR-006 end blob, LF form df4d7352f9240dcee1234b6c1291a7b7a514349c
ok  CNTR-006 end blob, working copy (crlf) b2807bde5157fd27aad74f267ecb4196d80f1d76
ok  CNTR-007 end blob, LF form 8ed4298bb6d1d2010e1af2da35e5b07dd3ba0507
ok  CNTR-007 end blob, working copy (crlf) b8f0a655ef8d99fe7febb5bf679a8c8b54f4d4a8
ok  DES-005 end blob, LF form 75da3b2b23ca7e00271a3b4b7dec484bad055b1f
ok  DES-005 end blob, working copy (crlf) 6f490aa980d7f5c986f15d176ad2449268765f62
ok  DES-009 end blob, LF form 53eb0c223b424792e05b6d4c9af16f56abb1738a
ok  DES-009 end blob, working copy (mixed) 3df7b5f421906105a672b9d03abf8b2aa833fc51
ok  end: CR-018 X-6 finds its old text once
ok  end: current versions v7, v8 of CNTR-004; v4, v5 of CNTR-007; v1 of CNTR-006: 0 1 0 1 1
ok  end: MessageRefusedException is named in CNTR-004, CNTR-006, CNTR-007, DES-005, DES-009: yes no yes no yes
ok  end: the words of BUG-057's part (three of today, one of the part, one of today): 0 0 1 0
ok  end: marks of open code (CNTR-004, CNTR-006, CNTR-007, DES-005, DES-009): 11 2 7 3 3
mode applied PART_B57 True edits 48 close-out 33 bad 0

$ cr025.py <copies> closeout
ok  5 paths, 40 + 8 edits, 28 + 12 close-out edits (7 of them replaced by others) and one condition for each, each found once in the record
PART_B57 = True ; edits 48 ; close-out edits 33
ok  CNTR-004 is as expected before the close-out; blob, LF form 1a33cb263074de07dfcbd5f75f8cfc6dac4d30e4
ok  CNTR-006 is as expected before the close-out; blob, LF form df4d7352f9240dcee1234b6c1291a7b7a514349c
ok  CNTR-007 is as expected before the close-out; blob, LF form 8ed4298bb6d1d2010e1af2da35e5b07dd3ba0507
ok  DES-005 is as expected before the close-out; blob, LF form 75da3b2b23ca7e00271a3b4b7dec484bad055b1f
ok  DES-009 is as expected before the close-out; blob, LF form 53eb0c223b424792e05b6d4c9af16f56abb1738a
ok  Z-1 CNTR-004 old before the close-out 1, old before 1, new before 1; old after 0, new after 1
ok  Z-4 CNTR-007 old before the close-out 1, old before 1, new before 1; old after 0, new after 1
ok  Z-7 CNTR-006 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-8 DES-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-10 DES-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-11 DES-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-12 DES-009 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-13 DES-009 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-14 DES-009 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-15 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-16 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-17 CNTR-007 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-18 CNTR-007 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-19 DES-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-20 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-21 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-22 CNTR-007 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-23 CNTR-007 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-24 CNTR-007 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-25 CNTR-007 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-26 CNTR-007 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-27 CNTR-006 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-28 CNTR-007 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Y-1 CNTR-004 old before the close-out 1, old before 1, new before 1; old after 0, new after 1
ok  Y-2 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Y-3 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Y-5 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Y-6 CNTR-007 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Y-8 CNTR-007 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Y-9 DES-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Y-10 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Y-11 CNTR-007 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Y-12 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  close-out: reverse order gives the same texts
ok  close: CR-018 X-6 finds its old text once
ok  close: current versions v7, v8 of CNTR-004; v4, v5 of CNTR-007; v1 of CNTR-006: 0 1 0 1 1
ok  close: MessageRefusedException is named in CNTR-004, CNTR-006, CNTR-007, DES-005, DES-009: yes no yes no yes
ok  close: the words of BUG-057's part (three of today, one of the part, one of today): 0 0 1 0
ok  close: marks of open code (CNTR-004, CNTR-006, CNTR-007, DES-005, DES-009): 0 0 0 0 0
[33 lines left out: `condition`, one for each close-out edit that is applied, with the two cells of its row]
ok  CNTR-004 close blob, LF form 9719b3b262197203c4c151d89cc5ec3122e00283
ok  CNTR-004 close blob, working copy (crlf) 989a631f4d161ffbcff7d2d38dd14874afcd61e0
ok  CNTR-006 close blob, LF form a89a49cf01f87fb73da5d52de94f03f7be423a2c
ok  CNTR-006 close blob, working copy (crlf) b6257453610d4d915d7e02f7d75e0969d493bd6d
ok  CNTR-007 close blob, LF form 4ff4d2114cf089437510ba73122473b615b741f0
ok  CNTR-007 close blob, working copy (crlf) 5afefa011ce555c4b8a2bfcfca2ae4c84d8ca8dc
ok  DES-005 close blob, LF form 6709b18dcbaabf360da96e6ec6c65f6f7404816c
ok  DES-005 close blob, working copy (crlf) 29e589a427c3e6706263a3e4335c720cbe37a79c
ok  DES-009 close blob, LF form 4ba6dbe77a4a04bd0e8727a6c00da86db8291778
ok  DES-009 close blob, working copy (mixed) 1871181ebaf5c036216f686515a9c0e6e3b885dd
after the close-out, LF form: CNTR-004=9719b3b262197203c4c151d89cc5ec3122e00283 CNTR-006=a89a49cf01f87fb73da5d52de94f03f7be423a2c CNTR-007=4ff4d2114cf089437510ba73122473b615b741f0 DES-005=6709b18dcbaabf360da96e6ec6c65f6f7404816c DES-009=4ba6dbe77a4a04bd0e8727a6c00da86db8291778
mode closeout PART_B57 True edits 48 close-out 33 bad 0

$ cr025.py <copies> close
[1 lines left out: the lines `ok` of mode `closeout`, as above]
PART_B57 = True ; edits 48 ; close-out edits 33
[44 lines left out: the lines `ok` of mode `closeout`, as above]
[33 lines left out: `condition`, as in `closeout`]
[10 lines left out: the lines `ok` of mode `closeout`, as above]
after the close-out, LF form: CNTR-004=9719b3b262197203c4c151d89cc5ec3122e00283 CNTR-006=a89a49cf01f87fb73da5d52de94f03f7be423a2c CNTR-007=4ff4d2114cf089437510ba73122473b615b741f0 DES-005=6709b18dcbaabf360da96e6ec6c65f6f7404816c DES-009=4ba6dbe77a4a04bd0e8727a6c00da86db8291778
written: CNTR-004 new blob, LF form 9719b3b262197203c4c151d89cc5ec3122e00283 ; working copy 989a631f4d161ffbcff7d2d38dd14874afcd61e0
written: CNTR-006 new blob, LF form a89a49cf01f87fb73da5d52de94f03f7be423a2c ; working copy b6257453610d4d915d7e02f7d75e0969d493bd6d
written: CNTR-007 new blob, LF form 4ff4d2114cf089437510ba73122473b615b741f0 ; working copy 5afefa011ce555c4b8a2bfcfca2ae4c84d8ca8dc
written: DES-005 new blob, LF form 6709b18dcbaabf360da96e6ec6c65f6f7404816c ; working copy 29e589a427c3e6706263a3e4335c720cbe37a79c
written: DES-009 new blob, LF form 4ba6dbe77a4a04bd0e8727a6c00da86db8291778 ; working copy 1871181ebaf5c036216f686515a9c0e6e3b885dd
written: 5 documents
mode close PART_B57 True edits 48 close-out 33 bad 0
```

After `close` the two blobs of each copy were computed with `git hash-object` and found equal to the script's own figures. **On the repository, with this record in its place, `applied` and `closeout` were run, which write nothing:** both ended in `bad 0`, and their output was the same, letter for letter, as on the copies. `close` was not run on the repository; that is the orchestrator's.

### The blobs after the close-out

The blobs after the edits are unchanged (the documents are applied). The blobs after the close-out are new for all five documents; the tables under "The blobs" have them for both values of `PART_B57`. For the state that was applied:

| Document | Before the close-out (as applied), LF | working copy | After the close-out, LF | working copy |
|----------|---------------------------------------|--------------|-------------------------|--------------|
| CNTR-004 | `1a33cb263074de07dfcbd5f75f8cfc6dac4d30e4` | `9eed1cf761c13ab0eb7d8f74dbf62628db717ee3` | `9719b3b262197203c4c151d89cc5ec3122e00283` | `989a631f4d161ffbcff7d2d38dd14874afcd61e0` |
| CNTR-006 | `df4d7352f9240dcee1234b6c1291a7b7a514349c` | `b2807bde5157fd27aad74f267ecb4196d80f1d76` | `a89a49cf01f87fb73da5d52de94f03f7be423a2c` | `b6257453610d4d915d7e02f7d75e0969d493bd6d` |
| CNTR-007 | `8ed4298bb6d1d2010e1af2da35e5b07dd3ba0507` | `b8f0a655ef8d99fe7febb5bf679a8c8b54f4d4a8` | `4ff4d2114cf089437510ba73122473b615b741f0` | `5afefa011ce555c4b8a2bfcfca2ae4c84d8ca8dc` |
| DES-005 | `75da3b2b23ca7e00271a3b4b7dec484bad055b1f` | `6f490aa980d7f5c986f15d176ad2449268765f62` | `6709b18dcbaabf360da96e6ec6c65f6f7404816c` | `29e589a427c3e6706263a3e4335c720cbe37a79c` |
| DES-009 | `53eb0c223b424792e05b6d4c9af16f56abb1738a` | `3df7b5f421906105a672b9d03abf8b2aa833fc51` | `4ba6dbe77a4a04bd0e8727a6c00da86db8291778` | `1871181ebaf5c036216f686515a9c0e6e3b885dd` |

**The other value of `PART_B57` is kept consistent:** the script holds its blobs, and "The output" shows its six runs on copies of the documents as they were before this record. It was not applied anywhere and is of no use to the repository as it stands.

### What story U-089 must find, as built

This takes the place of the list "What story U-089 must find at the close" for the hand-over; that list was written before the build and stays as it was. Line numbers are those of `83d6272f`.

| What | Where |
|------|-------|
| CNTR-MODERNIZATION-004 at version 8, after this record's close-out: the bullet "A message the mail server refuses" with "What was shown"; the known gap, whose last sentences are "The end of any other run (`INCOMING`, `REGULAR`, `BROADCAST_INTENT`) is not observed, so a refusal there tells the owner nothing; story U-089 is to change that for automatic backups. No story owns the rest of this gap." | The script's line "current versions" after `close` |
| The worker's record of an attempt, `BackupWorker.attempt`, a `BackupAttempt` (`didBackup`, `successful`, `refused`, `goneThrough`, `failedOtherwise`, `knownAtStart`) | `BackupWorker.kt:840`; filled at `:205` (`begin`), `:505` (`endPass`) and `:631` (`beginPass`). **No production code reads it today,** and the member is marked as visible for tests only (the code review's O-2 (c)) |
| **Once a second pass has begun, `refused` and `goneThrough` hold only what that pass noted** (`beginPass` clears both), so `successful` can be true although the first pass noted a refusal. If the token refresh fails, no second pass begins: the record then still holds the first pass's refused kinds, with `failedOtherwise` true (the code review's O-2 (d); `beginPass` stands behind the refresh, read) | `BackupWorker.kt:631` |
| **`goneThrough` is filled only when a pass has ended without another failure** (ruling 223 (2)). Shown by no test: a kind that was finished before another failure ended the pass (W19's connection error comes at the first upload) | `BackupWorker.kt:505`; the contract verification's C-6 |
| **A reader of the record asks first whether the attempt returned a result.** `passEnded` runs before the last check for a cancellation, so in a run that then ends as a cancellation the record says `failedOtherwise = false`, and the marks of the kinds gone through are already removed (the code review's O-2 (a)). An attempt that fails before `begin` returns a failure while the record says `didBackup = false` and `failedOtherwise = false` (O-2 (b)) | `BackupWorker.kt:205`; read by the code review, not by this record's author beyond the three calls |
| The constants `REASON_MESSAGE_REFUSED`, `KEY_REFUSED_KINDS`, `KEY_REFUSED_TEXT` | `BackupWorker.kt:742`, `:744`, `:746` |
| The marks: the keys `backup_refused_SMS`, `backup_refused_MMS`, `backup_refused_CALLLOG`; `getRefused`, `markRefused`, `clearRefused` | `DataTypePreferences.java:325`, `:332`, `:341`, `:348`. **Story U-089 does not derive the refused kinds from the marks.** A kind that is switched off keeps its mark until it is switched on again and a pass that ends without another failure goes through it, or until Reset or the removal of the account (the contract verification's C-5; the plan said "until Reset or the removal of the account", one way too few) |
| The term "gone through": of a pass that ended without another failure | CNTR-MODERNIZATION-004, the new bullet, "The marks" |
| **The older sentence of the loop's comment is reworded by story U-089** at its edit of the worker (ruling 228 (1)): "If [openFolder] or [appendMessages] throws …, the exception propagates out of the loop" is untrue of a refusal when read alone; the paragraph behind it says what a refusal does | `BackupWorker.kt:361-364`, `:368`; the code review's W-1, with a wording |
| **The server's filtered text is stored with a failed `INCOMING` or `BROADCAST_INTENT` backup** and read by nothing; story U-089 says whether it reads it there. If not, BUG-061 proposes that only a `MANUAL` failure stores it | BUG-061, item 5; Z-21 |
| 1164 tests. The fixtures `RefusingTestTransport`, `RefusedTestAttempt` and `withAnEasyTokenRefresh` | `RefusedBackupResultTest.kt`, used by two other classes |
| **The scripted server of the tests is fragile under a fault:** it ends a connection's thread at a line without a blank and answers `OK` to any command it does not know. Under a fault that makes the library write something unexpected, tests that use it can fail or pass (M-14; rulings 226 and 227). An item of BUG-039 (ruling 228 (3)) | `ScriptedImapServer.kt:101`; the code review's W-3 |

### Hand-overs at the close (the orchestrator writes them; no story is edited by this record)

The nine hand-overs of "Cascade Analysis" stand. What the build, the reviews and the rulings add:

1. **Story U-088, its closing note.** The record of AC-9 is the log's table of the Gradle runs with its 45 evidence files, not a file `mutation-log.md` (ruling 228 (4)). "Keeps its mark until Reset or the removal of the account" is said with the third way (the contract verification's C-5; ruling 225 (2)). With BUG-057's part each message has two calls of `openFolder` at the port; on the wire nothing more is sent, by reading (the QA record's issue 1). The working assumptions WA-1 to WA-5 and BUG-057's part are still unanswered by the product owner.
2. **Story U-089:** the table above.
3. **Story U-073.** (a) One folder object with a connection of its own for each kind is what keeps a refused kind's connection out of the rest of the pass; it is a property of today's adapter and no rule of the port (ruling 228 (2); the code review's W-2). A mail library that hands out one folder for each name changes what Z-20's sentence says. (b) Only the adapter's one call filters the server's text; the exception's constructor takes any string (BUG-061, item 4). (c) The filter has run on desktop Java only, and with a library that decodes UTF-8 it meets text that the stated limits of "The server's reason" were not written for (BUG-061, item 6).
4. **BUG-061** (new, low, not placed): the security review's six findings and its note N-4. Named in the two contracts' changelogs and in "The server's reason". Its item 3 (the filter's time on a very long line) touches the bound of CNTR-MODERNIZATION-004's Rule 9 and is not in a contract (above).
5. **BUG-039, a new item:** the scripted server's two habits (ruling 228 (3)), with the code review's proposal.
6. **BUG-057.** Its AC-1 is built, and its AC-5 is met by this record's part. The check on a device ran three tries that fell before the check; no try fell after it, no opening outlasted the grace, and the label was not read. Its AC-2 to AC-4 stay open.
7. **BUG-051,** by an addendum of the orchestrator (ruling 224 (9)): a tagged `OK` in place of the go-ahead counts as stored although the text was never sent, and a second go-ahead sends the text twice (the depth check's run of the library; not read for this record and in no contract).
8. **BUG-052** and the later story on the screen (PO-P): as before.

### Last round (2026-12-26, after the third review pass)

The third review pass ("Third pass: the addition at the close" in the review section) gave PASS with seven Shoulds and three Coulds. **All seven Shoulds are cured and all three Coulds are taken;** each was checked first against the evidence or the code, and none was found wrong. Seven edit texts of this addition changed (Z-15, Z-16, Z-18, Z-19, Z-20, Z-24, Z-27), and two edits are new (Z-28, Y-12); the blobs after the close-out are new for the three contracts and for DES-MODERNIZATION-005. In the addition itself two rows of its tables and two sentences were corrected to fit (the row of Z-3, the row "At its first failing case only", the count of the edits that the script applies, and item 2 of "Not verified"). Nothing else was changed.

| Finding | Checked against | What was done | Edit |
|---------|-----------------|---------------|------|
| S-14: the list of what "has only passed" is not whole | A search of the 47 evidence files of the two red runs and of the faults (`I1-red.txt`, `I3-b57red.txt`, `M-1.txt` to `M-36.txt`, `M-14-a2.txt`, `MB-1.txt`, the seven `R-….txt`) for the first line of every failure of every test, held against the asserting lines of the test files at `83d6272f` | Cured, and wider than the reviewer's examples: the list is now every asserting line of the 37 tests that failed in no run, as far as a sentence above it names what the line asserts (the second table). **One case of the first list was wrong the other way:** the `MANUAL` case of a refusal in a second pass did fail, under M-15 (`M-15.txt`: "end of a MANUAL backup refused in its second pass"); the QA record names it among the cases that only passed, and so did this addition. The rule is worded as it is: a test stops at its first failing line, so a run proves one line; another run can prove a later one | Z-16, Z-19 |
| S-15: "Every fault ran once" | `M-14.txt`, `M-14-a2.txt` | Cured: "Each fault ran once, M-14 twice." | Z-16 |
| S-16: the limit of the proof is missing in CNTR-MODERNIZATION-007 | The same search, for the ten tests of `RefusalTextTest` | Cured, with two cases more than the reviewer's five: that the library's exception is the cause (the second and third line of the first test failed in no run), and the two replies without words that have a response code in brackets | Z-18 |
| S-17: "run by nobody" of the two stated limits of the user name | `review-security.md:68`, `:76-77` (read): both run on the built filter, a part of an address and a name with an umlaut sent as UTF-8 | Cured: the sentence names the review's run and what it ran; "through the library or a server run by nobody" stays. A name that is "encoded" was not among the review's cases and is covered by "reasoned" | Z-24, Z-18 |
| S-18: one clause speaks of the build as to come | Ruling 221; ruling 223 (6); the part is built (search 14) | Cured by a further edit of the part: "by which the part was built with story U-088; the product owner has not answered, and if the answer is no, an amendment takes the part out of the code and a correction of CR-025 takes it out of the contracts". Y-5 stands | Y-12 |
| S-19: "one label by default" says less than the code | `DataTypePreferences.java:60-62` (`getFolder`: the kind's own setting, with the kind's default); `DataType.java:16-18`: SMS and MMS name one setting and one default, the call log another setting and another default | Cured: "SMS and MMS always have one label, because both read one setting for the folder's name, with one default (the call log has a setting of its own)"; the changelog's item 8 says "share one mailbox" | Z-20, Z-15 |
| S-20: BUG-061, item 3 (the filter's time) | The orchestrator's ruling for this round: one sentence among the stated limits, no eleventh limit in Rule 9. The figures: BUG-061, item 3 (the security review's run; not repeated). Rule 9 as it stands after the close: the 5 s are stated for "a thread of the run that waits in a read or in a TLS handshake on a mail connection, or in a write on an unencrypted one", and the head of its limits says "In these cases", not "only in these" (read in the closed copy) | Cured as ruled: one sentence in "The server's reason". No sentence of Rule 9 contradicts it. BUG-061's item 3 is now named in a contract; the paragraph above that left it to the bug record is overtaken in that point | Z-24 |
| C-15 | `strings.xml:73`: the app's marks are U+201C and U+201D | Taken in both places: "with a straight mark where the app's are curly" | Z-24, Z-27 |
| C-16 | `device-check.txt:44` | Taken: "the story's check on a device could make no refusal" | Z-24 |
| C-17 | The changelog of v5, item 5, after the close | Taken, by a further edit: "a bullet in Rule 6 said what the sentences of v5 rested on before the build (at the close: what was shown, item 8)" | Z-28 |
| The third Observation (the comment of `run`) | The script | The comment names Y-1 too | the script |

**The asserting lines that failed in no run, by test.** Made by the search named under S-14; a test that is not in this table had every one of its asserting lines fail in some run. Z-16 and Z-18 carry these lines as far as their sentences name what is asserted; the lines of the last two rows are named in no contract sentence.

| Test class | Lines that have only passed |
|------------|-----------------------------|
| `RefusedBackupResultTest` | A refused `MANUAL` run at attempts 2 and 5. The retry of a new refusal: `REGULAR` at attempts 1 to 3, `INCOMING` and `BROADCAST_INTENT` at every attempt. The cap at attempt 64. A known refusal, first and second attempt, for `INCOMING` and `BROADCAST_INTENT`. The success of the next backup after a refused one; of the backup whose second pass found nothing; of the backup whose limit left a kind out, and the kinds it offered. The second case of the kind without rows (an SMS backed up, no MMS). The kinds offered by a run whose kinds were all marked. The data: the absent key, the three kinds, the size. The end of a run in which a refusal arrives after the cancel. The record of an attempt: after an unchecked exception, after a complete success, for a Skip, with auto backup off |
| `RefusedKindsTest` | "Offered to the server" after a refused SMS (both types), a refused MMS and a refused call; the number of `APPEND` commands (three tests); watermarks and record after a refused call; "on the server" when every kind is refused; the end of the next backup |
| `RefusedBackupScreenTest` | The general text for another reader; the row for MMS and call log from a made result; no link in the row; the buttons and the kinds offered of the real worker's run; of the other failures the second and third reason, the failure without data and the failed restore |
| `RefusalTextTest` | The cause and its message; the replies `NO [LIMIT]` and `BAD [CLIENTBUG]` with a control character; the four characters of Latin-1; the refused `SELECT`; the missing user name; the cut after an odd number of units; the surrogate without its partner with the characters that are not shown |
| `RefusedBackupResultTest`, in no contract sentence | The closes of the second transport after a refusal in a second pass; the uploads recorded by a run cancelled after a refusal; a `MANUAL` connection error at attempts 3 and 4 |
| `CancelBeforeUploadTest` | The end as a cancellation, what the cancelled backup left, the end of the next backup and its uploads (the count of uploads is the line that failed) |

The last row touches Y-10's sentence "a run that is cancelled there uploads nothing, and the next backup takes the message": its second half has only passed. Y-10 says of the test that it "failed without the check and passes with it", which is true of the test; the half is named here and not in the contract, because this round's instruction is to change nothing but the findings (for the orchestrator: one clause, if wanted).

| Edit | What must be true | What shows it |
|------|-------------------|---------------|
| **Z-28** | As Z-6: the bullet on what the sentences rest on is replaced at this close | Holds: Z-18 is applied by the same run of the script |
| **Y-12** | As Y-1; the product owner has not answered on the part for BUG-057 | Holds: search 14 prints 1 line; no answer is named in the story's notes at `83d6272f` (rulings 221 to 228) or in the QA record ("Issues Found", 4) |

**Z-28. [CNTR-007] Changelog of v5, item 5: the bullet on what the sentences rested on is now "What was shown" (the third review pass, C-17)**
Old:
~~~text
a bullet in Rule 6 says what the sentences of v5 rest on.
~~~
New:
~~~text
a bullet in Rule 6 said what the sentences of v5 rested on before the build (at the close: what was shown, item 8).
~~~

**Y-12. [CNTR-004] Changelog, the part's entry: the part is built, and what happens if the product owner says no (the third review pass, S-18)**
Old:
~~~text
the orchestrator's ruling 221, by which the part is built with story U-088 and is left out if the product owner says no or later).**
~~~
New:
~~~text
the orchestrator's ruling 221, by which the part was built with story U-088; the product owner has not answered, and if the answer is no, an amendment takes the part out of the code and a correction of CR-025 takes it out of the contracts).**
~~~

### Not verified in this addition

1. **Nothing was built or run but the script and Git's read commands.** No Gradle, no device. Every statement on a test's result is from the evidence files, the log and the QA record.
2. **The log was not read from its first line to its last** (1803 lines): its head, summary, "The Three Lists" and "In the Plan's Words" were read; its session parts, its table of the Gradle runs and its "Test Results" were not. Of the 45 evidence files of the faults, `M-7.txt`, `M-17.txt`, `M-14.txt` and `M-14-a2.txt` were read at the lines named; in the last round all of them and the two red runs were searched by a script for each test's failing lines, and not read otherwise.
3. **The two reviews and the QA record were not read in full.** Of the security review only what BUG-061 carries was read; its runs of the built filter were not repeated. That a failed one-time work keeps its data (Z-21) and the case of Z-25 and Z-26 are the security review's, not read or run here beyond the lines named.
4. **The plan gates' reports** (`plan-review.md`, `expert-depth-check.md`) and the contract verification's first pass were not read. The plan as amended was read at Amendment A1's table only; its test files by the comparison with the built ones.
5. The built main code was read at the places named, not in full; that it is the planned code is the log's (`u state final`: 24 lines `ok`, `I6-final.txt`) and was not compared for this record.
6. The device's raw logs are outside the repository; `device-check.txt` is the orchestrator's summary.
7. The applied documents were not read again in full. Each old text of the new edits was found exactly once by the script, and the new texts were read at their places in a closed copy.
8. `close` was run on copies only.

---

## Order of application

E, G, J, L, O and, with the part for BUG-057, Q, in any order; the script tries both directions. **Before** the plan gates of story U-088 and before its start commit: the plan's start conditions C1 and C2 want a start commit that holds this record as `implemented`. Z and, with the part, Y, in any order, **after** the story's `<end>`.

- **The part for BUG-057 is decided before `apply`,** by the constant `PART_B57` at the head of the script: `True` as this record is written (ruling 221: the part is built with the story unless the product owner says no or later). The same value is used at the close. If the product owner says no or later **after** this record was applied with `True` and before the build, a correction record takes the eight Q texts out again; their old texts are in this record.
- E-5, E-6 and E-7 change the labels of three neighbouring bullets, and so do G-2, G-3 and G-4. Each old text names its own version and date, so each finds its text after the others.
- E-8 puts the note of open code before the heading "### Changelog" and the entry of v5 after it, in one edit, as CR-023 did; Z-4 takes the note out again and keeps the heading. G-5 and Z-1 do the same in CNTR-MODERNIZATION-004.
- G-6, G-7 and G-8 change three places of one bullet and add the bullet after it; G-9 and G-10 change one place each of two other bullets. They share no word.
- Q-1 to Q-4 change four places of one line, Rule 9; they share no word with one another or with an edit of the story's part.
- E-10 to E-13 and E-16 replace or extend whole bullets of Rule 6 and three lines of Rule 7 and wrap them anew at 96 columns.

---

## Applier's check

### The script

Save it as `cr025.py` in a folder outside every repository and run it from there. It reads the paths, the edits and the conditions of the close-out from this record, and it holds the blobs itself, for both values of `PART_B57`. It reads and writes bytes: a document keeps its own line endings, mixed ones too, and an inserted line gets the ending of its place. It uses the standard library only and calls no other program.

```python
"""CR-025 applier. Usage, from a folder outside every repository:
   python -I -X utf8 -B cr025.py <root> check|apply|applied|closeout|close [record [KEY=blob ...]]
<root>:   the repository, or a folder with copies of the documents under the same relative paths.
check:    proves that each old text stands exactly once in its document, applies the edits in memory, both
          ways round, compares the blobs and simulates the close-out. Writes nothing.
apply:    the same check; writes the five documents only if nothing is bad, and prints each one's new blob.
          Each new text goes to a file beside its document first, and the documents are replaced only
          when all five are written; if a replacement fails, those already replaced are put back.
applied:  reads the documents as they are: old texts gone, new texts once, end blobs.
closeout: at the close of story U-088: applies the close-out edits in memory, both ways round, and prints
          the condition of each. Writes nothing. Each document must have its end blob (LF form), or the
          one given as KEY=blob.
close:    the same; writes the documents only if nothing is bad, and prints each one's new blob.
PART_B57: True takes the part for bug record BUG-057 too (edits Q-1 to Q-8, the close-out edits Y);
          False leaves both out, and the documents then say of BUG-057 what they say today.
REPLACED: the close-out edits that the addition at the close of story U-088 replaces by others; they are
          read from the record and not applied."""
import hashlib, os, re, sys
PART_B57 = True
REPLACED = {'Z-2': 'Z-15', 'Z-3': 'Z-16', 'Z-5': 'Z-17', 'Z-6': 'Z-18', 'Z-9': 'Z-19', 'Y-4': 'Y-10', 'Y-7': 'Y-11'}
here = os.path.abspath(os.getcwd())
while True:
    if os.path.exists(os.path.join(here, '.git')): sys.exit('stop: the current directory is inside a repository')
    if os.path.dirname(here) == here: break
    here = os.path.dirname(here)
if len(sys.argv) < 3 or sys.argv[2] not in ('check', 'apply', 'applied', 'closeout', 'close'): sys.exit(__doc__)
root, mode = sys.argv[1], sys.argv[2]
REC = 'sdlc/artifacts/build/change-records/CR-025-a-refused-message-holds-back-only-its-own-kind-before-u-088.md'
X6 = 'These states are read in the library, not observed on a device; story U-073 observes them.'
# document -> line endings of the working copy, blob at the start in LF form, blob at the start as the working copy has it
START = {
    'CNTR-004': ('crlf', '4aaa74f29ed88d9394dbfc4221150287a9af5e25', 'ffbb4f1d27c786c7938aba05748ae7e01e214201'),
    'CNTR-006': ('crlf', '63277172d49a4b36d7ba65baba9f94cf544091f1', '396e716ebd83e96cee3c8fc4be4ad70830cb9d4e'),
    'CNTR-007': ('crlf', 'b5bedcb93ca1e4968dcbbb3e8a595b3578c72cc2', '0d7203dac763abeae15eeb9d15e3bcb1f350675e'),
    'DES-005': ('crlf', 'b55e1f086820b858b72301ee73d861a7d4a01087', '70a9fcdc909ffbf3f68eb6a0cd5946fece72b497'),
    'DES-009': ('mixed', 'a149b3e01aac7a764ec9acabaa1969d10db484d3', 'e2edf6cb1cc82108ebae28e0618e147a3fd7d3ab')}
# PART_B57 -> document -> after the edits: LF form, working copy; after the close-out: LF form, working copy
WANT = {True: {
    'CNTR-004': ('1a33cb263074de07dfcbd5f75f8cfc6dac4d30e4', '9eed1cf761c13ab0eb7d8f74dbf62628db717ee3', '9719b3b262197203c4c151d89cc5ec3122e00283', '989a631f4d161ffbcff7d2d38dd14874afcd61e0'),
    'CNTR-006': ('df4d7352f9240dcee1234b6c1291a7b7a514349c', 'b2807bde5157fd27aad74f267ecb4196d80f1d76', 'a89a49cf01f87fb73da5d52de94f03f7be423a2c', 'b6257453610d4d915d7e02f7d75e0969d493bd6d'),
    'CNTR-007': ('8ed4298bb6d1d2010e1af2da35e5b07dd3ba0507', 'b8f0a655ef8d99fe7febb5bf679a8c8b54f4d4a8', '4ff4d2114cf089437510ba73122473b615b741f0', '5afefa011ce555c4b8a2bfcfca2ae4c84d8ca8dc'),
    'DES-005': ('75da3b2b23ca7e00271a3b4b7dec484bad055b1f', '6f490aa980d7f5c986f15d176ad2449268765f62', '6709b18dcbaabf360da96e6ec6c65f6f7404816c', '29e589a427c3e6706263a3e4335c720cbe37a79c'),
    'DES-009': ('53eb0c223b424792e05b6d4c9af16f56abb1738a', '3df7b5f421906105a672b9d03abf8b2aa833fc51', '4ba6dbe77a4a04bd0e8727a6c00da86db8291778', '1871181ebaf5c036216f686515a9c0e6e3b885dd')}, False: {
    'CNTR-004': ('260c84a11ac5420cf3310c6434fc2ee02d4c3149', '8d79cfdf611013a9beb59d0a679240f853e8261f', '3d67a0db61e8cf0b778d479966a5e2383701ce54', '0df8901bbdf8093aa5a253b11c196780f562b2f7'),
    'CNTR-006': ('df4d7352f9240dcee1234b6c1291a7b7a514349c', 'b2807bde5157fd27aad74f267ecb4196d80f1d76', 'a89a49cf01f87fb73da5d52de94f03f7be423a2c', 'b6257453610d4d915d7e02f7d75e0969d493bd6d'),
    'CNTR-007': ('32dfd1b6b3eb562a24e5b8d32cda99ef7f11d16e', '881b82417718772ae7d89e9109c4a0cb9805df75', '9708728213cc84c3dfc6c2eaa727fd159bb38504', '240fb5ca560f7002acd876e26599ed443d786966'),
    'DES-005': ('75da3b2b23ca7e00271a3b4b7dec484bad055b1f', '6f490aa980d7f5c986f15d176ad2449268765f62', '190274211da5037eb564290a3cd760df795c2bb7', '8ee0444ec67d1487292fb17c8adbabde59fbc445'),
    'DES-009': ('53eb0c223b424792e05b6d4c9af16f56abb1738a', '3df7b5f421906105a672b9d03abf8b2aa833fc51', '4ba6dbe77a4a04bd0e8727a6c00da86db8291778', '1871181ebaf5c036216f686515a9c0e6e3b885dd')}}[PART_B57]
# marks of open code in each document: at the start (and again after the close-out); after the edits
OPEN = re.compile(r'(?i)code not yet at v|not\s+in\s+the\s+code\s+until|until\s+story\s+U-088\s+is\s+done|'
                  r'until\s+that\s+story\s+is\s+done|until\s+then\b|until\s+it\s+is\s+done|note\s+of\s+open\s+code\)')
OPEN_START = {'CNTR-004': 0, 'CNTR-006': 0, 'CNTR-007': 0, 'DES-005': 0, 'DES-009': 0}
OPEN_END = {True: {'CNTR-004': 11, 'CNTR-006': 2, 'CNTR-007': 7, 'DES-005': 3, 'DES-009': 3},
            False: {'CNTR-004': 5, 'CNTR-006': 2, 'CNTR-007': 4, 'DES-005': 3, 'DES-009': 3}}[PART_B57]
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
term_rows = re.findall(r'^\| \*\*([ZY]-\d+)\*\* \| (.+?) \| (.+?) \|$', rec, re.M)
terms = dict((i, (must, shows)) for i, must, shows in term_rows)
def of(letters): return [r for r in rows if r[0][0] in letters]
story, part, z, y = of('EGJLO'), of('Q'), of('Z'), of('Y')
edits, close = story + (part if PART_B57 else []), [r for r in z + (y if PART_B57 else []) if r[0] not in REPLACED]
left = [] if PART_B57 else part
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
        # G-13, L-3, O-4, Q-5 and Q-8 only add: their old text stays. Z-1, Z-4 and Y-1 only delete: their new text is an end or a beginning of their old one.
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
    c4, c6, c7 = lf(text['CNTR-004']), lf(text['CNTR-006']), lf(text['CNTR-007'])
    test(c4.count(X6) == 1, stage + ': CR-018 X-6 finds its old text once')
    v = [len(re.findall(r'^- \*\*Current version:\*\* %s ' % n, d, re.M)) for n, d in (('v7', c4), ('v8', c4), ('v4', c7), ('v5', c7), ('v1', c6))]
    test(v == ([1, 0, 1, 0, 1] if stage == 'start' else [0, 1, 0, 1, 1]), stage + ': current versions v7, v8 of CNTR-004; v4, v5 of CNTR-007; v1 of CNTR-006: %d %d %d %d %d' % tuple(v))
    names = [d.count('MessageRefusedException') > 0 for d in (c4, c6, c7, lf(text['DES-005']), lf(text['DES-009']))]
    test(names == [stage != 'start', False, stage != 'start', False, stage != 'start'], stage + ': MessageRefusedException is named in CNTR-004, CNTR-006, CNTR-007, DES-005, DES-009: ' + ' '.join('yes' if n else 'no' for n in names))
    b57 = [d.count(s) for s, d in (('there is no further check.', c4), ('it is not built (BUG-057)', c4), ('one further check (v8', c4), ('and so does one that begins late in the grace', c7))]
    test(b57 == ([1, 1, 0, 1] if stage == 'start' or not PART_B57 else [0, 0, 1, 0]), stage + ': the words of BUG-057\'s part (three of today, one of the part, one of today): %d %d %d %d' % tuple(b57))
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
            with open(target[k] + '.cr025-new', 'wb') as f: f.write(text[k].encode('utf8'))
        for k in keys:
            os.replace(target[k] + '.cr025-new', target[k])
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
            if os.path.exists(target[k] + '.cr025-new'): os.remove(target[k] + '.cr025-new')
    if failed: return
    for k in keys: print('written:', k, 'new blob, LF form', blob(lf(text[k])), '; working copy', blob(text[k]))
    print('written: %d documents' % len(keys))
test(sorted(paths) == sorted(START) and len(path_rows) == 5 and (len(story), len(part), len(z), len(y)) == (40, 8, 28, 12)
     and len(rows) == 88 and len({r[0] for r in rows}) == 88 and all(r[1] in paths for r in rows)
     and all('..' not in p for p in paths.values()) and len(docs) == 5
     and len(term_rows) == 40 and sorted(terms) == sorted(r[0] for r in z + y)
     and all(a in terms and b in terms and a[0] == b[0] for a, b in REPLACED.items()),
     '5 paths, 40 + 8 edits, 28 + 12 close-out edits (7 of them replaced by others) and one condition for each, each found once in the record')
print('PART_B57 =', PART_B57, '; edits', len(edits), '; close-out edits', len(close))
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
    for i, k, o, n in edits: test((lf(start[k]).count(o), lf(start[k]).count(n)) == (n.count(o), 1), i, k, 'old text gone (G-13, L-3, O-4, Q-5, Q-8: stays), new text once')
    for i, k, o, n in left: test((lf(start[k]).count(o), lf(start[k]).count(n)) == (1, 0), i, k, 'left out: old text once, new text absent')
    compare(start, 2, 'end', docs)
    marks(start, 'end')
else:
    compare(start, 0, 'start', docs)
    marks(start, 'start')
    for i, k, o, n in story + part + [r for r in z + y if r[0] in ('Z-26', 'Y-7', 'Y-9', 'Y-11')]:
        test(lf(start[k]).count(o) == 1, i, k, 'old text stands exactly once at the start')
    end = run(start, edits, True)
    test(run(start, edits[::-1], False) == end, 'reverse order gives the same texts')
    for i, k, o, n in left: test((lf(end[k]).count(o), lf(end[k]).count(n)) == (1, 0), i, k, 'left out: old text once, new text absent')
    compare(end, 2, 'end', docs)
    marks(end, 'end')
    compare(closing(end), 4, 'close', docs)
    if mode == 'apply' and not bad: store(end, docs)
print('mode', mode, 'PART_B57', PART_B57, 'edits', len(edits), 'close-out', len(close), 'bad', bad)
sys.exit(1 if bad else 0)
```

- **Before applying:** `python -I -X utf8 -B cr025.py <repository> check` ends in `bad 0`, exit code 0. It proves for every edit, also for those of a part that is left out, that the old text stands exactly once in its document.
- **Applying:** `… apply` prints one line `written:` with the new blobs for each of the five documents and ends in `written: 5 documents` and `bad 0`; then `… applied` ends in `bad 0`. A further `check` reports `BAD`, as it must.
- **When a write fails** (second round; the review's S-13). The script writes no document when a check is bad. When all checks are good, it writes each new text to a file beside its document (`<name>.cr025-new`) and puts the five in place only when all five are written. A document that cannot be opened for writing stops it before anything is put in place. If putting one in place fails, it writes back the documents it has already replaced and prints `BAD writing failed …` with three lists: replaced before the failure, put back, still changed; the exit code is 1. If a document is "still changed", or the script ends with a traceback, restore the five documents from Git (`git checkout -- <the five paths of the table of file keys>`) and run again; a file `.cr025-new` that is left over is deleted by hand. The replacement of five files is not one step of the file system: the script narrows the window, it cannot close it.
- **At the close of story U-088:** `… closeout`, then `… close`. Both print one line `condition` for each close-out edit, with what must be true and what shows it; the script cannot test those itself. Both refuse a document that has changed since `apply`, unless its present blob (LF form) is given as `KEY=<blob>` after the record's path.
- **Without the part for BUG-057:** the same commands with `PART_B57 = False` in the script. The edits Q and Y are then not applied; `check` and `applied` still prove that each old text of Q stands once and that no new text of Q is there.

**What the script also tests,** at the start, after the edits and after the close-out: CR-018's open close-out edit X-6 finds its old text once in CNTR-MODERNIZATION-004; the current versions (v7 and v4 at the start; v8 and v5 afterwards; v1 of CNTR-MODERNIZATION-006 throughout); in which documents `MessageRefusedException` is named (none at the start; afterwards the two contracts with a version step and DES-MODERNIZATION-009); four word groups of BUG-057's part, which show whether the part is in; and the marks of open code in each document, by one search for the words that every such mark of this record holds ("Code not yet at v", "not in the code until", "until story U-088 is done", "until that story is done", "until then", "until it is done", "note of open code)"): none at the start, the recorded numbers after the edits, none after the close-out. Before it uses them, the script tests that it has found 5 rows of paths and, since the addition at the close of story U-088 and its last round, 88 edits and 40 condition rows in this record (71 and 23 before the addition), each id once (second round; the review's C-11): a further line of one of these three forms anywhere in the record is reported as `BAD`. Seven of the close-out edits are replaced by others of that addition (the constant `REPLACED`); the script reads them and does not apply them.

### The blobs

**`PART_B57 = True`**

| Document | Line endings | Start, LF | Start, working copy | End, LF | End, working copy | After the close-out, LF | After the close-out, working copy |
|----------|--------------|-----------|---------------------|---------|-------------------|-------------------------|-----------------------------------|
| `CNTR-004` blobs | crlf | `4aaa74f29ed88d9394dbfc4221150287a9af5e25` | `ffbb4f1d27c786c7938aba05748ae7e01e214201` | `1a33cb263074de07dfcbd5f75f8cfc6dac4d30e4` | `9eed1cf761c13ab0eb7d8f74dbf62628db717ee3` | `9719b3b262197203c4c151d89cc5ec3122e00283` | `989a631f4d161ffbcff7d2d38dd14874afcd61e0` |
| `CNTR-006` blobs | crlf | `63277172d49a4b36d7ba65baba9f94cf544091f1` | `396e716ebd83e96cee3c8fc4be4ad70830cb9d4e` | `df4d7352f9240dcee1234b6c1291a7b7a514349c` | `b2807bde5157fd27aad74f267ecb4196d80f1d76` | `a89a49cf01f87fb73da5d52de94f03f7be423a2c` | `b6257453610d4d915d7e02f7d75e0969d493bd6d` |
| `CNTR-007` blobs | crlf | `b5bedcb93ca1e4968dcbbb3e8a595b3578c72cc2` | `0d7203dac763abeae15eeb9d15e3bcb1f350675e` | `8ed4298bb6d1d2010e1af2da35e5b07dd3ba0507` | `b8f0a655ef8d99fe7febb5bf679a8c8b54f4d4a8` | `4ff4d2114cf089437510ba73122473b615b741f0` | `5afefa011ce555c4b8a2bfcfca2ae4c84d8ca8dc` |
| `DES-005` blobs | crlf | `b55e1f086820b858b72301ee73d861a7d4a01087` | `70a9fcdc909ffbf3f68eb6a0cd5946fece72b497` | `75da3b2b23ca7e00271a3b4b7dec484bad055b1f` | `6f490aa980d7f5c986f15d176ad2449268765f62` | `6709b18dcbaabf360da96e6ec6c65f6f7404816c` | `29e589a427c3e6706263a3e4335c720cbe37a79c` |
| `DES-009` blobs | mixed | `a149b3e01aac7a764ec9acabaa1969d10db484d3` | `e2edf6cb1cc82108ebae28e0618e147a3fd7d3ab` | `53eb0c223b424792e05b6d4c9af16f56abb1738a` | `3df7b5f421906105a672b9d03abf8b2aa833fc51` | `4ba6dbe77a4a04bd0e8727a6c00da86db8291778` | `1871181ebaf5c036216f686515a9c0e6e3b885dd` |

**`PART_B57 = False`** (the part for BUG-057 left out)

| Document | Line endings | Start, LF | Start, working copy | End, LF | End, working copy | After the close-out, LF | After the close-out, working copy |
|----------|--------------|-----------|---------------------|---------|-------------------|-------------------------|-----------------------------------|
| `CNTR-004` blobs | crlf | `4aaa74f29ed88d9394dbfc4221150287a9af5e25` | `ffbb4f1d27c786c7938aba05748ae7e01e214201` | `260c84a11ac5420cf3310c6434fc2ee02d4c3149` | `8d79cfdf611013a9beb59d0a679240f853e8261f` | `3d67a0db61e8cf0b778d479966a5e2383701ce54` | `0df8901bbdf8093aa5a253b11c196780f562b2f7` |
| `CNTR-006` blobs | crlf | `63277172d49a4b36d7ba65baba9f94cf544091f1` | `396e716ebd83e96cee3c8fc4be4ad70830cb9d4e` | `df4d7352f9240dcee1234b6c1291a7b7a514349c` | `b2807bde5157fd27aad74f267ecb4196d80f1d76` | `a89a49cf01f87fb73da5d52de94f03f7be423a2c` | `b6257453610d4d915d7e02f7d75e0969d493bd6d` |
| `CNTR-007` blobs | crlf | `b5bedcb93ca1e4968dcbbb3e8a595b3578c72cc2` | `0d7203dac763abeae15eeb9d15e3bcb1f350675e` | `32dfd1b6b3eb562a24e5b8d32cda99ef7f11d16e` | `881b82417718772ae7d89e9109c4a0cb9805df75` | `9708728213cc84c3dfc6c2eaa727fd159bb38504` | `240fb5ca560f7002acd876e26599ed443d786966` |
| `DES-005` blobs | crlf | `b55e1f086820b858b72301ee73d861a7d4a01087` | `70a9fcdc909ffbf3f68eb6a0cd5946fece72b497` | `75da3b2b23ca7e00271a3b4b7dec484bad055b1f` | `6f490aa980d7f5c986f15d176ad2449268765f62` | `190274211da5037eb564290a3cd760df795c2bb7` | `8ee0444ec67d1487292fb17c8adbabde59fbc445` |
| `DES-009` blobs | mixed | `a149b3e01aac7a764ec9acabaa1969d10db484d3` | `e2edf6cb1cc82108ebae28e0618e147a3fd7d3ab` | `53eb0c223b424792e05b6d4c9af16f56abb1738a` | `3df7b5f421906105a672b9d03abf8b2aa833fc51` | `4ba6dbe77a4a04bd0e8727a6c00da86db8291778` | `1871181ebaf5c036216f686515a9c0e6e3b885dd` |

**How they were computed:** the five documents were copied from the working copy at `70fb7261` to a scratch folder outside the repository, and the script, taken from this record's parts, was run on fresh copies for each value of `PART_B57` (`check`, `apply`, `applied`, `check` again, `closeout`, `close`). "Working copy" is `git hash-object --no-filters` of the copy; "LF" is the same on the text with every CRLF turned into LF. After `apply` and after `close` each copy's two blobs were computed with `git hash-object` and found equal to the script's own figures, for both values. The start values, LF, are the blobs of `HEAD` (`git ls-files -s` at `70fb7261`); the five documents have no uncommitted change. CNTR-MODERNIZATION-006 and DES-MODERNIZATION-009 are the same for both values; DES-MODERNIZATION-005 differs only after the close-out (Y-9). The script compares the working-copy form only when a document's line endings are of the recorded kind.

If a hook of the framework changes `updated_at` when a document is written, `applied` reports a wrong blob; `git diff` must then show that line as the only surplus.

### The output

Run again on 2026-12-26 for the addition at the close of story U-088, with the script as it stands above, on fresh copies in a scratch folder outside the repository. **The copies are the five documents as they were before this record was applied** (taken from Git at `70fb7261`, with the line endings of the working copy; their blobs are the start blobs of the tables), because the documents in the repository are applied now and mode `check` reports `BAD` there, as it must. What was run on copies of the documents as they stand, and on the repository, is in that addition. Where lines are left out, a line in square brackets says how many and of what kind; those lines are the author's, not the script's.

`PART_B57 = True`, mode `check`, in full:

```text
$ cr025.py <copies> check
ok  5 paths, 40 + 8 edits, 28 + 12 close-out edits (7 of them replaced by others) and one condition for each, each found once in the record
PART_B57 = True ; edits 48 ; close-out edits 33
ok  CNTR-004 start blob, LF form 4aaa74f29ed88d9394dbfc4221150287a9af5e25
ok  CNTR-004 start blob, working copy (crlf) ffbb4f1d27c786c7938aba05748ae7e01e214201
ok  CNTR-006 start blob, LF form 63277172d49a4b36d7ba65baba9f94cf544091f1
ok  CNTR-006 start blob, working copy (crlf) 396e716ebd83e96cee3c8fc4be4ad70830cb9d4e
ok  CNTR-007 start blob, LF form b5bedcb93ca1e4968dcbbb3e8a595b3578c72cc2
ok  CNTR-007 start blob, working copy (crlf) 0d7203dac763abeae15eeb9d15e3bcb1f350675e
ok  DES-005 start blob, LF form b55e1f086820b858b72301ee73d861a7d4a01087
ok  DES-005 start blob, working copy (crlf) 70a9fcdc909ffbf3f68eb6a0cd5946fece72b497
ok  DES-009 start blob, LF form a149b3e01aac7a764ec9acabaa1969d10db484d3
ok  DES-009 start blob, working copy (mixed) e2edf6cb1cc82108ebae28e0618e147a3fd7d3ab
ok  start: CR-018 X-6 finds its old text once
ok  start: current versions v7, v8 of CNTR-004; v4, v5 of CNTR-007; v1 of CNTR-006: 1 0 1 0 1
ok  start: MessageRefusedException is named in CNTR-004, CNTR-006, CNTR-007, DES-005, DES-009: no no no no no
ok  start: the words of BUG-057's part (three of today, one of the part, one of today): 1 1 0 1
ok  start: marks of open code (CNTR-004, CNTR-006, CNTR-007, DES-005, DES-009): 0 0 0 0 0
ok  E-1 CNTR-007 old text stands exactly once at the start
ok  E-2 CNTR-007 old text stands exactly once at the start
ok  E-3 CNTR-007 old text stands exactly once at the start
ok  E-4 CNTR-007 old text stands exactly once at the start
ok  E-5 CNTR-007 old text stands exactly once at the start
ok  E-6 CNTR-007 old text stands exactly once at the start
ok  E-7 CNTR-007 old text stands exactly once at the start
ok  E-8 CNTR-007 old text stands exactly once at the start
ok  E-9 CNTR-007 old text stands exactly once at the start
ok  E-10 CNTR-007 old text stands exactly once at the start
ok  E-11 CNTR-007 old text stands exactly once at the start
ok  E-12 CNTR-007 old text stands exactly once at the start
ok  E-13 CNTR-007 old text stands exactly once at the start
ok  E-14 CNTR-007 old text stands exactly once at the start
ok  E-15 CNTR-007 old text stands exactly once at the start
ok  E-16 CNTR-007 old text stands exactly once at the start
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
ok  J-1 CNTR-006 old text stands exactly once at the start
ok  J-2 CNTR-006 old text stands exactly once at the start
ok  J-3 CNTR-006 old text stands exactly once at the start
ok  L-1 DES-009 old text stands exactly once at the start
ok  L-2 DES-009 old text stands exactly once at the start
ok  L-3 DES-009 old text stands exactly once at the start
ok  L-4 DES-009 old text stands exactly once at the start
ok  O-1 DES-005 old text stands exactly once at the start
ok  O-2 DES-005 old text stands exactly once at the start
ok  O-3 DES-005 old text stands exactly once at the start
ok  O-4 DES-005 old text stands exactly once at the start
ok  Q-1 CNTR-004 old text stands exactly once at the start
ok  Q-2 CNTR-004 old text stands exactly once at the start
ok  Q-3 CNTR-004 old text stands exactly once at the start
ok  Q-4 CNTR-004 old text stands exactly once at the start
ok  Q-5 CNTR-004 old text stands exactly once at the start
ok  Q-6 CNTR-007 old text stands exactly once at the start
ok  Q-7 CNTR-007 old text stands exactly once at the start
ok  Q-8 CNTR-007 old text stands exactly once at the start
ok  Z-26 CNTR-007 old text stands exactly once at the start
ok  Y-7 CNTR-007 old text stands exactly once at the start
ok  Y-9 DES-005 old text stands exactly once at the start
ok  Y-11 CNTR-007 old text stands exactly once at the start
ok  E-1 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  E-2 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  E-3 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  E-4 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  E-5 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  E-6 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  E-7 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  E-8 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  E-9 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  E-10 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  E-11 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  E-12 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  E-13 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  E-14 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  E-15 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  E-16 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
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
ok  G-13 CNTR-004 old at start 1, old before 1, new before 0; old after 1, new after 1
ok  J-1 CNTR-006 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  J-2 CNTR-006 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  J-3 CNTR-006 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  L-1 DES-009 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  L-2 DES-009 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  L-3 DES-009 old at start 1, old before 1, new before 0; old after 1, new after 1
ok  L-4 DES-009 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  O-1 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  O-2 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  O-3 DES-005 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  O-4 DES-005 old at start 1, old before 1, new before 0; old after 1, new after 1
ok  Q-1 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Q-2 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Q-3 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Q-4 CNTR-004 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Q-5 CNTR-004 old at start 1, old before 1, new before 0; old after 1, new after 1
ok  Q-6 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Q-7 CNTR-007 old at start 1, old before 1, new before 0; old after 0, new after 1
ok  Q-8 CNTR-007 old at start 1, old before 1, new before 0; old after 1, new after 1
ok  reverse order gives the same texts
ok  CNTR-004 end blob, LF form 1a33cb263074de07dfcbd5f75f8cfc6dac4d30e4
ok  CNTR-004 end blob, working copy (crlf) 9eed1cf761c13ab0eb7d8f74dbf62628db717ee3
ok  CNTR-006 end blob, LF form df4d7352f9240dcee1234b6c1291a7b7a514349c
ok  CNTR-006 end blob, working copy (crlf) b2807bde5157fd27aad74f267ecb4196d80f1d76
ok  CNTR-007 end blob, LF form 8ed4298bb6d1d2010e1af2da35e5b07dd3ba0507
ok  CNTR-007 end blob, working copy (crlf) b8f0a655ef8d99fe7febb5bf679a8c8b54f4d4a8
ok  DES-005 end blob, LF form 75da3b2b23ca7e00271a3b4b7dec484bad055b1f
ok  DES-005 end blob, working copy (crlf) 6f490aa980d7f5c986f15d176ad2449268765f62
ok  DES-009 end blob, LF form 53eb0c223b424792e05b6d4c9af16f56abb1738a
ok  DES-009 end blob, working copy (mixed) 3df7b5f421906105a672b9d03abf8b2aa833fc51
ok  end: CR-018 X-6 finds its old text once
ok  end: current versions v7, v8 of CNTR-004; v4, v5 of CNTR-007; v1 of CNTR-006: 0 1 0 1 1
ok  end: MessageRefusedException is named in CNTR-004, CNTR-006, CNTR-007, DES-005, DES-009: yes no yes no yes
ok  end: the words of BUG-057's part (three of today, one of the part, one of today): 0 0 1 0
ok  end: marks of open code (CNTR-004, CNTR-006, CNTR-007, DES-005, DES-009): 11 2 7 3 3
ok  Z-1 CNTR-004 old before the close-out 1, old before 1, new before 1; old after 0, new after 1
ok  Z-4 CNTR-007 old before the close-out 1, old before 1, new before 1; old after 0, new after 1
ok  Z-7 CNTR-006 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-8 DES-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-10 DES-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-11 DES-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-12 DES-009 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-13 DES-009 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-14 DES-009 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-15 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-16 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-17 CNTR-007 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-18 CNTR-007 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-19 DES-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-20 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-21 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-22 CNTR-007 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-23 CNTR-007 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-24 CNTR-007 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-25 CNTR-007 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-26 CNTR-007 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-27 CNTR-006 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Z-28 CNTR-007 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Y-1 CNTR-004 old before the close-out 1, old before 1, new before 1; old after 0, new after 1
ok  Y-2 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Y-3 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Y-5 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Y-6 CNTR-007 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Y-8 CNTR-007 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Y-9 DES-005 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Y-10 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Y-11 CNTR-007 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  Y-12 CNTR-004 old before the close-out 1, old before 1, new before 0; old after 0, new after 1
ok  close-out: reverse order gives the same texts
ok  close: CR-018 X-6 finds its old text once
ok  close: current versions v7, v8 of CNTR-004; v4, v5 of CNTR-007; v1 of CNTR-006: 0 1 0 1 1
ok  close: MessageRefusedException is named in CNTR-004, CNTR-006, CNTR-007, DES-005, DES-009: yes no yes no yes
ok  close: the words of BUG-057's part (three of today, one of the part, one of today): 0 0 1 0
ok  close: marks of open code (CNTR-004, CNTR-006, CNTR-007, DES-005, DES-009): 0 0 0 0 0
ok  CNTR-004 close blob, LF form 9719b3b262197203c4c151d89cc5ec3122e00283
ok  CNTR-004 close blob, working copy (crlf) 989a631f4d161ffbcff7d2d38dd14874afcd61e0
ok  CNTR-006 close blob, LF form a89a49cf01f87fb73da5d52de94f03f7be423a2c
ok  CNTR-006 close blob, working copy (crlf) b6257453610d4d915d7e02f7d75e0969d493bd6d
ok  CNTR-007 close blob, LF form 4ff4d2114cf089437510ba73122473b615b741f0
ok  CNTR-007 close blob, working copy (crlf) 5afefa011ce555c4b8a2bfcfca2ae4c84d8ca8dc
ok  DES-005 close blob, LF form 6709b18dcbaabf360da96e6ec6c65f6f7404816c
ok  DES-005 close blob, working copy (crlf) 29e589a427c3e6706263a3e4335c720cbe37a79c
ok  DES-009 close blob, LF form 4ba6dbe77a4a04bd0e8727a6c00da86db8291778
ok  DES-009 close blob, working copy (mixed) 1871181ebaf5c036216f686515a9c0e6e3b885dd
mode check PART_B57 True edits 48 close-out 33 bad 0
```

`PART_B57 = True`, the modes `apply`, `applied`, `check` once more, `closeout` and `close`, one after the other on the same copies:

```text
$ cr025.py <copies> apply
[1 lines left out: the lines `ok` of mode `check`, as above]
PART_B57 = True ; edits 48 ; close-out edits 33
[180 lines left out: the lines `ok` of mode `check`, as above]
written: CNTR-004 new blob, LF form 1a33cb263074de07dfcbd5f75f8cfc6dac4d30e4 ; working copy 9eed1cf761c13ab0eb7d8f74dbf62628db717ee3
written: CNTR-006 new blob, LF form df4d7352f9240dcee1234b6c1291a7b7a514349c ; working copy b2807bde5157fd27aad74f267ecb4196d80f1d76
written: CNTR-007 new blob, LF form 8ed4298bb6d1d2010e1af2da35e5b07dd3ba0507 ; working copy b8f0a655ef8d99fe7febb5bf679a8c8b54f4d4a8
written: DES-005 new blob, LF form 75da3b2b23ca7e00271a3b4b7dec484bad055b1f ; working copy 6f490aa980d7f5c986f15d176ad2449268765f62
written: DES-009 new blob, LF form 53eb0c223b424792e05b6d4c9af16f56abb1738a ; working copy 3df7b5f421906105a672b9d03abf8b2aa833fc51
written: 5 documents
mode apply PART_B57 True edits 48 close-out 33 bad 0

$ cr025.py <copies> applied
ok  5 paths, 40 + 8 edits, 28 + 12 close-out edits (7 of them replaced by others) and one condition for each, each found once in the record
PART_B57 = True ; edits 48 ; close-out edits 33
[48 lines left out: `ok`, one for each edit: "old text gone (G-13, L-3, O-4, Q-5, Q-8: stays), new text once"]
ok  CNTR-004 end blob, LF form 1a33cb263074de07dfcbd5f75f8cfc6dac4d30e4
ok  CNTR-004 end blob, working copy (crlf) 9eed1cf761c13ab0eb7d8f74dbf62628db717ee3
ok  CNTR-006 end blob, LF form df4d7352f9240dcee1234b6c1291a7b7a514349c
ok  CNTR-006 end blob, working copy (crlf) b2807bde5157fd27aad74f267ecb4196d80f1d76
ok  CNTR-007 end blob, LF form 8ed4298bb6d1d2010e1af2da35e5b07dd3ba0507
ok  CNTR-007 end blob, working copy (crlf) b8f0a655ef8d99fe7febb5bf679a8c8b54f4d4a8
ok  DES-005 end blob, LF form 75da3b2b23ca7e00271a3b4b7dec484bad055b1f
ok  DES-005 end blob, working copy (crlf) 6f490aa980d7f5c986f15d176ad2449268765f62
ok  DES-009 end blob, LF form 53eb0c223b424792e05b6d4c9af16f56abb1738a
ok  DES-009 end blob, working copy (mixed) 3df7b5f421906105a672b9d03abf8b2aa833fc51
ok  end: CR-018 X-6 finds its old text once
ok  end: current versions v7, v8 of CNTR-004; v4, v5 of CNTR-007; v1 of CNTR-006: 0 1 0 1 1
ok  end: MessageRefusedException is named in CNTR-004, CNTR-006, CNTR-007, DES-005, DES-009: yes no yes no yes
ok  end: the words of BUG-057's part (three of today, one of the part, one of today): 0 0 1 0
ok  end: marks of open code (CNTR-004, CNTR-006, CNTR-007, DES-005, DES-009): 11 2 7 3 3
mode applied PART_B57 True edits 48 close-out 33 bad 0

$ cr025.py <copies> check
[1 lines left out: of which 181 begin with `BAD`: the documents are no longer at their start]
PART_B57 = True ; edits 48 ; close-out edits 33
[233 lines left out: of which 181 begin with `BAD`: the documents are no longer at their start]
mode check PART_B57 True edits 48 close-out 33 bad 181

$ cr025.py <copies> closeout
ok  5 paths, 40 + 8 edits, 28 + 12 close-out edits (7 of them replaced by others) and one condition for each, each found once in the record
PART_B57 = True ; edits 48 ; close-out edits 33
ok  CNTR-004 is as expected before the close-out; blob, LF form 1a33cb263074de07dfcbd5f75f8cfc6dac4d30e4
ok  CNTR-006 is as expected before the close-out; blob, LF form df4d7352f9240dcee1234b6c1291a7b7a514349c
ok  CNTR-007 is as expected before the close-out; blob, LF form 8ed4298bb6d1d2010e1af2da35e5b07dd3ba0507
ok  DES-005 is as expected before the close-out; blob, LF form 75da3b2b23ca7e00271a3b4b7dec484bad055b1f
ok  DES-009 is as expected before the close-out; blob, LF form 53eb0c223b424792e05b6d4c9af16f56abb1738a
[33 lines left out: `ok`, one for each close-out edit]
ok  close-out: reverse order gives the same texts
ok  close: CR-018 X-6 finds its old text once
ok  close: current versions v7, v8 of CNTR-004; v4, v5 of CNTR-007; v1 of CNTR-006: 0 1 0 1 1
ok  close: MessageRefusedException is named in CNTR-004, CNTR-006, CNTR-007, DES-005, DES-009: yes no yes no yes
ok  close: the words of BUG-057's part (three of today, one of the part, one of today): 0 0 1 0
ok  close: marks of open code (CNTR-004, CNTR-006, CNTR-007, DES-005, DES-009): 0 0 0 0 0
[33 lines left out: `condition`, one for each close-out edit, with the two cells of its row in the close-out table]
ok  CNTR-004 close blob, LF form 9719b3b262197203c4c151d89cc5ec3122e00283
ok  CNTR-004 close blob, working copy (crlf) 989a631f4d161ffbcff7d2d38dd14874afcd61e0
ok  CNTR-006 close blob, LF form a89a49cf01f87fb73da5d52de94f03f7be423a2c
ok  CNTR-006 close blob, working copy (crlf) b6257453610d4d915d7e02f7d75e0969d493bd6d
ok  CNTR-007 close blob, LF form 4ff4d2114cf089437510ba73122473b615b741f0
ok  CNTR-007 close blob, working copy (crlf) 5afefa011ce555c4b8a2bfcfca2ae4c84d8ca8dc
ok  DES-005 close blob, LF form 6709b18dcbaabf360da96e6ec6c65f6f7404816c
ok  DES-005 close blob, working copy (crlf) 29e589a427c3e6706263a3e4335c720cbe37a79c
ok  DES-009 close blob, LF form 4ba6dbe77a4a04bd0e8727a6c00da86db8291778
ok  DES-009 close blob, working copy (mixed) 1871181ebaf5c036216f686515a9c0e6e3b885dd
after the close-out, LF form: CNTR-004=9719b3b262197203c4c151d89cc5ec3122e00283 CNTR-006=a89a49cf01f87fb73da5d52de94f03f7be423a2c CNTR-007=4ff4d2114cf089437510ba73122473b615b741f0 DES-005=6709b18dcbaabf360da96e6ec6c65f6f7404816c DES-009=4ba6dbe77a4a04bd0e8727a6c00da86db8291778
mode closeout PART_B57 True edits 48 close-out 33 bad 0

$ cr025.py <copies> close
[1 lines left out: the lines `ok` of mode `closeout`, as above]
PART_B57 = True ; edits 48 ; close-out edits 33
[44 lines left out: the lines `ok` of mode `closeout`, as above]
[33 lines left out: `condition`, as in `closeout`]
[10 lines left out: the lines `ok` of mode `closeout`, as above]
after the close-out, LF form: CNTR-004=9719b3b262197203c4c151d89cc5ec3122e00283 CNTR-006=a89a49cf01f87fb73da5d52de94f03f7be423a2c CNTR-007=4ff4d2114cf089437510ba73122473b615b741f0 DES-005=6709b18dcbaabf360da96e6ec6c65f6f7404816c DES-009=4ba6dbe77a4a04bd0e8727a6c00da86db8291778
written: CNTR-004 new blob, LF form 9719b3b262197203c4c151d89cc5ec3122e00283 ; working copy 989a631f4d161ffbcff7d2d38dd14874afcd61e0
written: CNTR-006 new blob, LF form a89a49cf01f87fb73da5d52de94f03f7be423a2c ; working copy b6257453610d4d915d7e02f7d75e0969d493bd6d
written: CNTR-007 new blob, LF form 4ff4d2114cf089437510ba73122473b615b741f0 ; working copy 5afefa011ce555c4b8a2bfcfca2ae4c84d8ca8dc
written: DES-005 new blob, LF form 6709b18dcbaabf360da96e6ec6c65f6f7404816c ; working copy 29e589a427c3e6706263a3e4335c720cbe37a79c
written: DES-009 new blob, LF form 4ba6dbe77a4a04bd0e8727a6c00da86db8291778 ; working copy 1871181ebaf5c036216f686515a9c0e6e3b885dd
written: 5 documents
mode close PART_B57 True edits 48 close-out 33 bad 0
```

`PART_B57 = False`, on fresh copies, the same six runs:

```text
$ cr025.py <copies> check
ok  5 paths, 40 + 8 edits, 28 + 12 close-out edits (7 of them replaced by others) and one condition for each, each found once in the record
PART_B57 = False ; edits 40 ; close-out edits 23
ok  CNTR-004 start blob, LF form 4aaa74f29ed88d9394dbfc4221150287a9af5e25
ok  CNTR-004 start blob, working copy (crlf) ffbb4f1d27c786c7938aba05748ae7e01e214201
ok  CNTR-006 start blob, LF form 63277172d49a4b36d7ba65baba9f94cf544091f1
ok  CNTR-006 start blob, working copy (crlf) 396e716ebd83e96cee3c8fc4be4ad70830cb9d4e
ok  CNTR-007 start blob, LF form b5bedcb93ca1e4968dcbbb3e8a595b3578c72cc2
ok  CNTR-007 start blob, working copy (crlf) 0d7203dac763abeae15eeb9d15e3bcb1f350675e
ok  DES-005 start blob, LF form b55e1f086820b858b72301ee73d861a7d4a01087
ok  DES-005 start blob, working copy (crlf) 70a9fcdc909ffbf3f68eb6a0cd5946fece72b497
ok  DES-009 start blob, LF form a149b3e01aac7a764ec9acabaa1969d10db484d3
ok  DES-009 start blob, working copy (mixed) e2edf6cb1cc82108ebae28e0618e147a3fd7d3ab
ok  start: CR-018 X-6 finds its old text once
ok  start: current versions v7, v8 of CNTR-004; v4, v5 of CNTR-007; v1 of CNTR-006: 1 0 1 0 1
ok  start: MessageRefusedException is named in CNTR-004, CNTR-006, CNTR-007, DES-005, DES-009: no no no no no
ok  start: the words of BUG-057's part (three of today, one of the part, one of today): 1 1 0 1
ok  start: marks of open code (CNTR-004, CNTR-006, CNTR-007, DES-005, DES-009): 0 0 0 0 0
[92 lines left out: `ok`, one for each edit, as above; with the eight edits Q "left out: old text once, new text absent"]
ok  reverse order gives the same texts
[8 lines left out: `ok`, one for each edit, as above; with the eight edits Q "left out: old text once, new text absent"]
ok  CNTR-004 end blob, LF form 260c84a11ac5420cf3310c6434fc2ee02d4c3149
ok  CNTR-004 end blob, working copy (crlf) 8d79cfdf611013a9beb59d0a679240f853e8261f
ok  CNTR-006 end blob, LF form df4d7352f9240dcee1234b6c1291a7b7a514349c
ok  CNTR-006 end blob, working copy (crlf) b2807bde5157fd27aad74f267ecb4196d80f1d76
ok  CNTR-007 end blob, LF form 32dfd1b6b3eb562a24e5b8d32cda99ef7f11d16e
ok  CNTR-007 end blob, working copy (crlf) 881b82417718772ae7d89e9109c4a0cb9805df75
ok  DES-005 end blob, LF form 75da3b2b23ca7e00271a3b4b7dec484bad055b1f
ok  DES-005 end blob, working copy (crlf) 6f490aa980d7f5c986f15d176ad2449268765f62
ok  DES-009 end blob, LF form 53eb0c223b424792e05b6d4c9af16f56abb1738a
ok  DES-009 end blob, working copy (mixed) 3df7b5f421906105a672b9d03abf8b2aa833fc51
ok  end: CR-018 X-6 finds its old text once
ok  end: current versions v7, v8 of CNTR-004; v4, v5 of CNTR-007; v1 of CNTR-006: 0 1 0 1 1
ok  end: MessageRefusedException is named in CNTR-004, CNTR-006, CNTR-007, DES-005, DES-009: yes no yes no yes
ok  end: the words of BUG-057's part (three of today, one of the part, one of today): 1 1 0 1
ok  end: marks of open code (CNTR-004, CNTR-006, CNTR-007, DES-005, DES-009): 5 2 4 3 3
[23 lines left out: `ok`, one for each edit, as above; with the eight edits Q "left out: old text once, new text absent"]
ok  close-out: reverse order gives the same texts
ok  close: CR-018 X-6 finds its old text once
ok  close: current versions v7, v8 of CNTR-004; v4, v5 of CNTR-007; v1 of CNTR-006: 0 1 0 1 1
ok  close: MessageRefusedException is named in CNTR-004, CNTR-006, CNTR-007, DES-005, DES-009: yes no yes no yes
ok  close: the words of BUG-057's part (three of today, one of the part, one of today): 1 1 0 1
ok  close: marks of open code (CNTR-004, CNTR-006, CNTR-007, DES-005, DES-009): 0 0 0 0 0
ok  CNTR-004 close blob, LF form 3d67a0db61e8cf0b778d479966a5e2383701ce54
ok  CNTR-004 close blob, working copy (crlf) 0df8901bbdf8093aa5a253b11c196780f562b2f7
ok  CNTR-006 close blob, LF form a89a49cf01f87fb73da5d52de94f03f7be423a2c
ok  CNTR-006 close blob, working copy (crlf) b6257453610d4d915d7e02f7d75e0969d493bd6d
ok  CNTR-007 close blob, LF form 9708728213cc84c3dfc6c2eaa727fd159bb38504
ok  CNTR-007 close blob, working copy (crlf) 240fb5ca560f7002acd876e26599ed443d786966
ok  DES-005 close blob, LF form 190274211da5037eb564290a3cd760df795c2bb7
ok  DES-005 close blob, working copy (crlf) 8ee0444ec67d1487292fb17c8adbabde59fbc445
ok  DES-009 close blob, LF form 4ba6dbe77a4a04bd0e8727a6c00da86db8291778
ok  DES-009 close blob, working copy (mixed) 1871181ebaf5c036216f686515a9c0e6e3b885dd
mode check PART_B57 False edits 40 close-out 23 bad 0

$ cr025.py <copies> apply
[1 lines left out: the lines `ok` of mode `check`, as above]
PART_B57 = False ; edits 40 ; close-out edits 23
[170 lines left out: the lines `ok` of mode `check`, as above]
written: CNTR-004 new blob, LF form 260c84a11ac5420cf3310c6434fc2ee02d4c3149 ; working copy 8d79cfdf611013a9beb59d0a679240f853e8261f
written: CNTR-006 new blob, LF form df4d7352f9240dcee1234b6c1291a7b7a514349c ; working copy b2807bde5157fd27aad74f267ecb4196d80f1d76
written: CNTR-007 new blob, LF form 32dfd1b6b3eb562a24e5b8d32cda99ef7f11d16e ; working copy 881b82417718772ae7d89e9109c4a0cb9805df75
written: DES-005 new blob, LF form 75da3b2b23ca7e00271a3b4b7dec484bad055b1f ; working copy 6f490aa980d7f5c986f15d176ad2449268765f62
written: DES-009 new blob, LF form 53eb0c223b424792e05b6d4c9af16f56abb1738a ; working copy 3df7b5f421906105a672b9d03abf8b2aa833fc51
written: 5 documents
mode apply PART_B57 False edits 40 close-out 23 bad 0

$ cr025.py <copies> applied
ok  5 paths, 40 + 8 edits, 28 + 12 close-out edits (7 of them replaced by others) and one condition for each, each found once in the record
PART_B57 = False ; edits 40 ; close-out edits 23
[48 lines left out: `ok`, one for each edit: "old text gone (G-13, L-3, O-4, Q-5, Q-8: stays), new text once"]
ok  CNTR-004 end blob, LF form 260c84a11ac5420cf3310c6434fc2ee02d4c3149
ok  CNTR-004 end blob, working copy (crlf) 8d79cfdf611013a9beb59d0a679240f853e8261f
ok  CNTR-006 end blob, LF form df4d7352f9240dcee1234b6c1291a7b7a514349c
ok  CNTR-006 end blob, working copy (crlf) b2807bde5157fd27aad74f267ecb4196d80f1d76
ok  CNTR-007 end blob, LF form 32dfd1b6b3eb562a24e5b8d32cda99ef7f11d16e
ok  CNTR-007 end blob, working copy (crlf) 881b82417718772ae7d89e9109c4a0cb9805df75
ok  DES-005 end blob, LF form 75da3b2b23ca7e00271a3b4b7dec484bad055b1f
ok  DES-005 end blob, working copy (crlf) 6f490aa980d7f5c986f15d176ad2449268765f62
ok  DES-009 end blob, LF form 53eb0c223b424792e05b6d4c9af16f56abb1738a
ok  DES-009 end blob, working copy (mixed) 3df7b5f421906105a672b9d03abf8b2aa833fc51
ok  end: CR-018 X-6 finds its old text once
ok  end: current versions v7, v8 of CNTR-004; v4, v5 of CNTR-007; v1 of CNTR-006: 0 1 0 1 1
ok  end: MessageRefusedException is named in CNTR-004, CNTR-006, CNTR-007, DES-005, DES-009: yes no yes no yes
ok  end: the words of BUG-057's part (three of today, one of the part, one of today): 1 1 0 1
ok  end: marks of open code (CNTR-004, CNTR-006, CNTR-007, DES-005, DES-009): 5 2 4 3 3
mode applied PART_B57 False edits 40 close-out 23 bad 0

$ cr025.py <copies> check
[1 lines left out: of which 148 begin with `BAD`: the documents are no longer at their start]
PART_B57 = False ; edits 40 ; close-out edits 23
[212 lines left out: of which 148 begin with `BAD`: the documents are no longer at their start]
mode check PART_B57 False edits 40 close-out 23 bad 148

$ cr025.py <copies> closeout
ok  5 paths, 40 + 8 edits, 28 + 12 close-out edits (7 of them replaced by others) and one condition for each, each found once in the record
PART_B57 = False ; edits 40 ; close-out edits 23
ok  CNTR-004 is as expected before the close-out; blob, LF form 260c84a11ac5420cf3310c6434fc2ee02d4c3149
ok  CNTR-006 is as expected before the close-out; blob, LF form df4d7352f9240dcee1234b6c1291a7b7a514349c
ok  CNTR-007 is as expected before the close-out; blob, LF form 32dfd1b6b3eb562a24e5b8d32cda99ef7f11d16e
ok  DES-005 is as expected before the close-out; blob, LF form 75da3b2b23ca7e00271a3b4b7dec484bad055b1f
ok  DES-009 is as expected before the close-out; blob, LF form 53eb0c223b424792e05b6d4c9af16f56abb1738a
[23 lines left out: `ok`, one for each close-out edit]
ok  close-out: reverse order gives the same texts
ok  close: CR-018 X-6 finds its old text once
ok  close: current versions v7, v8 of CNTR-004; v4, v5 of CNTR-007; v1 of CNTR-006: 0 1 0 1 1
ok  close: MessageRefusedException is named in CNTR-004, CNTR-006, CNTR-007, DES-005, DES-009: yes no yes no yes
ok  close: the words of BUG-057's part (three of today, one of the part, one of today): 1 1 0 1
ok  close: marks of open code (CNTR-004, CNTR-006, CNTR-007, DES-005, DES-009): 0 0 0 0 0
[23 lines left out: `condition`, one for each close-out edit, with the two cells of its row in the close-out table]
ok  CNTR-004 close blob, LF form 3d67a0db61e8cf0b778d479966a5e2383701ce54
ok  CNTR-004 close blob, working copy (crlf) 0df8901bbdf8093aa5a253b11c196780f562b2f7
ok  CNTR-006 close blob, LF form a89a49cf01f87fb73da5d52de94f03f7be423a2c
ok  CNTR-006 close blob, working copy (crlf) b6257453610d4d915d7e02f7d75e0969d493bd6d
ok  CNTR-007 close blob, LF form 9708728213cc84c3dfc6c2eaa727fd159bb38504
ok  CNTR-007 close blob, working copy (crlf) 240fb5ca560f7002acd876e26599ed443d786966
ok  DES-005 close blob, LF form 190274211da5037eb564290a3cd760df795c2bb7
ok  DES-005 close blob, working copy (crlf) 8ee0444ec67d1487292fb17c8adbabde59fbc445
ok  DES-009 close blob, LF form 4ba6dbe77a4a04bd0e8727a6c00da86db8291778
ok  DES-009 close blob, working copy (mixed) 1871181ebaf5c036216f686515a9c0e6e3b885dd
after the close-out, LF form: CNTR-004=3d67a0db61e8cf0b778d479966a5e2383701ce54 CNTR-006=a89a49cf01f87fb73da5d52de94f03f7be423a2c CNTR-007=9708728213cc84c3dfc6c2eaa727fd159bb38504 DES-005=190274211da5037eb564290a3cd760df795c2bb7 DES-009=4ba6dbe77a4a04bd0e8727a6c00da86db8291778
mode closeout PART_B57 False edits 40 close-out 23 bad 0

$ cr025.py <copies> close
[1 lines left out: the lines `ok` of mode `closeout`, as above]
PART_B57 = False ; edits 40 ; close-out edits 23
[34 lines left out: the lines `ok` of mode `closeout`, as above]
[23 lines left out: `condition`, as in `closeout`]
[10 lines left out: the lines `ok` of mode `closeout`, as above]
after the close-out, LF form: CNTR-004=3d67a0db61e8cf0b778d479966a5e2383701ce54 CNTR-006=a89a49cf01f87fb73da5d52de94f03f7be423a2c CNTR-007=9708728213cc84c3dfc6c2eaa727fd159bb38504 DES-005=190274211da5037eb564290a3cd760df795c2bb7 DES-009=4ba6dbe77a4a04bd0e8727a6c00da86db8291778
written: CNTR-004 new blob, LF form 3d67a0db61e8cf0b778d479966a5e2383701ce54 ; working copy 0df8901bbdf8093aa5a253b11c196780f562b2f7
written: CNTR-006 new blob, LF form a89a49cf01f87fb73da5d52de94f03f7be423a2c ; working copy b6257453610d4d915d7e02f7d75e0969d493bd6d
written: CNTR-007 new blob, LF form 9708728213cc84c3dfc6c2eaa727fd159bb38504 ; working copy 240fb5ca560f7002acd876e26599ed443d786966
written: DES-005 new blob, LF form 190274211da5037eb564290a3cd760df795c2bb7 ; working copy 8ee0444ec67d1487292fb17c8adbabde59fbc445
written: DES-009 new blob, LF form 4ba6dbe77a4a04bd0e8727a6c00da86db8291778 ; working copy 1871181ebaf5c036216f686515a9c0e6e3b885dd
written: 5 documents
mode close PART_B57 False edits 40 close-out 23 bad 0
```

A write that fails, `PART_B57 = True`, mode `apply` on fresh copies; the lines of mode `check` before them are left out. First with the fourth document made read-only, then with the third replacement made to fail (the script was started through three lines that put a failing function in the place of `os.replace`). After each run all five documents had their start blobs and no file was left beside them:

```text
$ cr025.py <copies> apply        (DES-005 is read-only)
BAD writing failed at a document (PermissionError). Replaced before the failure: none; put back: none; still changed: none
    If a document is still changed, restore the documents from Git (git checkout -- <the paths of the file keys>) and run again.
mode apply PART_B57 True edits 48 close-out 33 bad 1

$ cr025.py <copies> apply        (the third replacement fails)
BAD writing failed at a document (PermissionError). Replaced before the failure: CNTR-004 CNTR-006; put back: CNTR-004 CNTR-006; still changed: none
    If a document is still changed, restore the documents from Git (git checkout -- <the paths of the file keys>) and run again.
mode apply PART_B57 True edits 48 close-out 33 bad 1
```

---

## A reading of the contracts as amended

**How it was read.** Each of the three contracts was read in full, first line to last, as it stands at `70fb7261`, before the edits were written. On the applied copies (`PART_B57 = True`) each changed place was held against that reading, and the copies were searched for the words of the old rules ("refuses every time", "held back", "holds back", "Not promised", "every `MailException`", "every mail failure", "mail failure like any other", "`backoff_cap_exceeded`", "without the failure reason", "no further check", "is not built", "first message of a run", "ends the run", "ends the loop", "three types"). **The applied copies were not read again from the first line to the last** ("Not verified", 3). In the second round the changed texts were read once more at their places in the applied copies, and the searches were repeated.

**Contradictions between an old sentence and a new one, and what became of each:**

| # | Document | Old sentence | New sentence | What became of it |
|---|----------|--------------|--------------|-------------------|
| 1 | CNTR-MODERNIZATION-004, Error Handling, "Worker failure" | "A failed `doWork()` returns `Result.retry()`" | A `MANUAL` run that only refusals stopped returns a failure and asks for no retry; so does a quiet run with a known refusal | Corrected: G-6 puts a bracket into the old sentence |
| 2 | The same bullet | "in a backup's second pass after a refused login it fails at once, as every mail failure there does" | A refusal in a second pass ends as one in a first | Corrected: G-7. Not in the plan's rows |
| 3 | CNTR-MODERNIZATION-004, "What the worker does when its job is cancelled" | "In the second pass every `MailException` reaches that catch" | A refused message is caught in the upload loop | Corrected: G-9. Not in the plan's rows |
| 4 | CNTR-MODERNIZATION-004, "Known gap" | "without the failure reason … No story owns this gap" | One reason is read; story U-089 changes the gap further | Corrected: G-10 |
| 5 | CNTR-MODERNIZATION-007, Rule 7, "The time limits of a call" | "what comes after that message is held back as behind a message that the server refuses every time" | A refused message holds back its own kind only | Corrected: E-16, in words that are true before and after the build. Not in the plan's rows |
| 6 | CNTR-MODERNIZATION-007, breaking-change policy | A new subtype "requires a contract revision and a `State` update" | v5 adds a subtype and does not edit `State` | Answered in E-5 and E-9: why `State` needs no update |
| 7 | CNTR-MODERNIZATION-007, the hierarchy, `MailException` | "errorResourceId() → R.string.err_communication_error (… confirm exact id at impl)" | E-3 and J-3: the new type has the base type's text, "the general error text", which says "Error" | **Left.** The code returns `R.string.status_unknown_error` (`MailException.java:64-65`, read). The old line is inexact since before this record; the new sentences name no resource id and are true of the code. Scope Concern 7 |
| 8 | CNTR-MODERNIZATION-004, Rule 9, with the part for BUG-057 | "the pass of a backup's first message lasted 2.1 to 3.0 s in ten backups, longer than the grace, so that a cancel early in that pass outlasts the grace there" | Q-1: a cancel that comes before the check begins no upload | **Corrected in the second round (the review's S-7).** The first round left the clause and put a sentence behind it. The clause is what was concluded from the measurement, not the measurement, and with the check it is untrue of a cancel that comes before the check. Q-3 now takes it into its old text and says what follows without the check and with it |
| 9 | CNTR-MODERNIZATION-006, "Errors are state", and the Producer row | "Engine failures are conveyed as a `State` … emitted via `emitState`"; the engine publishes | J-3: `MainViewModel` emits the error state, from the result of the work it observes | **Left.** The old sentences are loose about who emits and were so before this record (`VM:205-207`, read); J-3 is exact and contradicts nothing they bind |

**Read against the new sentences and found to agree:**

- CNTR-MODERNIZATION-004, INV-3: its clause and its realization say what a run gets that asks for a retry; results (a) and (c) return a failure without asking, and the cap refuses no start. Item 5 of the new changelog entry says so.
- CNTR-MODERNIZATION-004, "A cancel and a system stop end differently": "after four stops by the system, the first real mail failure of one-time work ends it as failed without a retry" holds for a refusal too, with the refusal's data (G-8, limit (2)).
- CNTR-MODERNIZATION-004, Rule 4b and Rule 9: a run that ends because auto backup is off reads no mark; a refused quiet backup holds no turn between its retries ("Between two attempts the turn of Rule 9 is free").
- CNTR-MODERNIZATION-004, the table of unique names: `MANUAL` keeps its backoff criteria; after a refusal it asks for no retry, so they are not used. No sentence says that they are.
- CNTR-MODERNIZATION-004, the current-version line, "gated by its tests": the tests do not exist until the build. Item K-7 of the list of open code says how the code differs until then, as CR-023's line did for BUG-049.
- CNTR-MODERNIZATION-007, Rule 2 ("classify by type, never by text"): the worker tells a refusal by its type; the text is carried for display and classifies nothing.
- CNTR-MODERNIZATION-007, Rule 6, "Caller": "After a throw, of whatever type, it MUST NOT" record: nothing is recorded for a refused message. "A message can be uploaded twice … a later message of the same call is refused" stays; the worker uploads one message with each call.
- CNTR-MODERNIZATION-007, Rule 7, "A call that a limit ends": "the engine makes no such call" (a further call on a folder whose cut connection could not be replaced). After the story a run goes on after a refusal only, which is no cut; the folder of the refused kind is not used again, and after any other error no folder is used (the plan, 3.1; read).
- CNTR-MODERNIZATION-007, Rule 7, "What was shown", (a): "No connection is left open after a backup, also after one whose upload the server refused." That test has SMS only; the plan changes one word of it (ruling 222 (1)) and derives that its count of connections stays. True as written.
- CNTR-MODERNIZATION-007, Error Handling: "All cross-boundary failures are communicated as app-owned `MailException` (or a subtype)".
- CNTR-MODERNIZATION-006, "Automatic backups are not shown": stands, and J-3 points to it. Its breaking-change policy ("the carried `State` payload shape"): the field `exception` keeps its type; a new exception class is no change of shape.
- REQ-MODERNIZATION-012, `:49`: a library exception "must surface … as `MailException`, with `getCause()` returning the original": the new type is a `MailException` with the library's exception as its cause.

**Older statements that are not this record's and stay:** the overview and the boundary diagram of CNTR-MODERNIZATION-007 name `BackupTask`, `RestoreTask` and `ServiceBase` as consumers; the last line of CNTR-MODERNIZATION-006 calls the approved contract a draft.

---

## Cascade Analysis

**Root Layer:** contracts. **Root Defect:** none today; after story U-088 the contracts would describe the old behaviour. **Cascade Direction:** mid-stream down: contracts, designs, then code and tests with the story.

### Searches

Over the 22 files of `sdlc/artifacts/design` and the 27 files of `sdlc/artifacts/requirements`, case-insensitive, at `70fb7261`: "refus", "backoff_cap_exceeded", "failure reason", "failure_reason", "MailException", "Error during", "holds back", "held back", "three types", "retry", `"Error"`. Fifteen files have a hit. Each hit line was read for "refus", "backoff_cap_exceeded", "failure reason", "holds back" and "held back", and for "MailException" in DES-MODERNIZATION-005, -009 and -014 and in CNTR-MODERNIZATION-001. **The lines with "retry" outside the three contracts, and the lines with "MailException" in DES-MODERNIZATION-012 and REQ-MODERNIZATION-012, were not read one by one** (the table says what was done instead).

| Document | Hit | Finding |
|----------|-----|---------|
| CNTR-MODERNIZATION-004, -006, -007 | all | Read in full; the edits E, G, J |
| CNTR-MODERNIZATION-005 `:214-220` | a failed backup that a broadcast started "shows only in the log and in WorkManager's record" | Stays true. Story U-089 changes this contract next |
| CNTR-MODERNIZATION-001 `:196` | the transport's exception is translated "to an app-owned `MailException`/`TemporaryImapException`" | Stays true; no edit |
| DES-MODERNIZATION-005 `:386`, `:392`, and its notes | the INV-3 row; the row of BUG-049 | O-2, O-3, O-4; Y-9 at the close. `:291`, `:504`, `:524`, `:545` (the cap never refuses a start) stay true |
| DES-MODERNIZATION-009 `:150`, `:186`, `:291` | the port operations, the translation table, the components | L-2, L-3, L-4. `:109-110`, `:148-152`, `:256-270`, `:481` name `MailException` as the base type and stay true |
| DES-MODERNIZATION-012 | 40 lines with `MailException` | **Not read line by line.** A search of those lines for "append", "refus", "retry", "subtype", "three" and "hierarchy" finds two, both on `XOAuth2FailedException extends MailException`, which stays true |
| DES-MODERNIZATION-014 `:1825` | "Worker failure reason `auth_failed`" | Stays true |
| DES-MODERNIZATION-008, DES-MODERNIZATION-003, EPIC-MODERNIZATION-001, REQ-MODERNIZATION-003 | "refus" or "retry" in another sense (the build, the CI) | Nothing |
| REQ-MODERNIZATION-005 `:93` | the cap of INV-3: "no start is refused" | Stays true |
| REQ-MODERNIZATION-012 `:49`, `:51` | the exception mapping is preserved (two of its seven lines with `MailException`; the other five were not read) | Stays true (above) |
| REQ-MODERNIZATION-020 `:59`, `:236`, `:246` | the note on overlapping operations; AC-9; AC-11 | Kept; E-12 cites the note |

No requirement of `type: standard` exists in the workspace (the plan's search; not repeated).

### Stories and work items

| Item | State | What this record means for it |
|------|-------|-------------------------------|
| U-088 | in progress, planned | Start condition 2 is met when this record is `implemented`. Its IC-4 is read against these texts at the close |
| BUG-057 | open, not placed | With the part: its AC-1 is built with story U-088 and its AC-5 is met by Q-1 to Q-4. AC-2 to AC-4 stay open |
| U-089 | planned next | Its change record starts from CNTR-MODERNIZATION-004 version 8 |
| U-073 | later in the sprint | The type for a refusal is part of the exception mapping that a new adapter must keep |
| BUG-052 | open | The contract's known gap "the same date" now has its three cases and a fourth way (a cancel between two entries) |
| BUG-053, BUG-058 | open | No clause they cite changes in meaning |

### Hand-overs (the orchestrator writes them; no story is edited by this record)

1. **Story U-088.** (a) Its front matter gets `CR-025` in `change_records`. (b) Its "Integration Contract References" name CNTR-MODERNIZATION-007 v3 and CNTR-MODERNIZATION-004 v6; after this record they are v5 and v8 (v4 and v7 since CR-023). (c) Its C-9 says "to version 7"; ruling 222 (4) governs. (d) **For the plan's author, before the plan gates:** two rows of the plan's section 11 say other than the plan's code, and this record follows the code (Scope Concerns 1 and 2): "Such a run never returns `Result.success()`" (row 9), and "A mark is removed when a run has gone through its kind" (row 9) with the story's Term "gone through", which does not say "in a pass that ended without another failure". The plan's row 11 ("Every other reason is not read") and its row 17 ("which the device check measured … with its upload") are reworded here. Two comments of the planned code say what ruling 223 (1) and this record correct, and the story's IC-6 wants the comments true (the review's first Observation): the planned comment of `backupCursors` (the plan's edit U-13: "Such a run never ends in success") and the planned javadoc of the filter (its file F-1: "is cut, never inside a character", where the contract says that no surrogate pair is split). (e) The plan's log sentences (its section 8) and the QA record use the contracts' words for what was shown and for what nobody ran. (f) The story's check on a device is recorded with its evidence, with step 1 ("Done") and, with the part for BUG-057, step 3 with three tries; the close-out edits Z-3, Z-6 and Y-4 need that record.
2. **Story U-089.** "What story U-089 must find at the close" (above). Its "For the change record", C-2, quotes the end of the known gap as it stood before this record; its change record words that row against G-10's text. Its start condition 3 reads CNTR-MODERNIZATION-004 at version 8.
3. **Story U-073 and the move to the current mail libraries.** CNTR-MODERNIZATION-007, "Backward compatibility", binds a new adapter to the exception mapping and to Rule 6. From v5 that means: a refused `APPEND` is still told by type and thrown as `MessageRefusedException`, and nothing else is; the free text may be null where the library gives none (the current upstream library throws "APPEND failed" without the server's words, by the story's hand-over 3), and the screen then says that the server gave no reason. The filter then meets real Unicode: the limit of E-11 on a user name outside ASCII, and the garbled text, belong to the vendored library's reading and are to be read again.
4. **BUG-052.** CNTR-MODERNIZATION-007's known gap "the same date" now names a refusal (with the mark that goes and the backup that looks complete), the limit per backup, an entry that becomes visible late, and a run that is cancelled between two entries of one date. The last is not among the record's three cases; its planner decides whether it is a fourth. The gap is "held by BUG-052", as before.
5. **BUG-053.** "Hold back by kind" is in the contract (CNTR-MODERNIZATION-004, the new bullet). A converter that reports an MMS it cannot read would need a type that the loop treats alike; the bullet says "after a refusal and after nothing else", so that record's change record has to widen that sentence.
6. **BUG-057.** With the part: its AC-1 is built with story U-088; its AC-5 is met by Q-1 to Q-4 and Q-6, Q-7 when this record is applied with `PART_B57 = True`; of its AC-6 the plan names the edited tests. Its AC-2 to AC-4 stay open, and Rule 9 says so. Without the part nothing of it changes.
7. **BUG-058.** No clause on a restore changes. A restore reads no mark and writes none (G-8).
8. **The later story on the screen (PO-P).** A restore or a Skip beside a held-back SMS (E-12, (2)); the reason after a process death and on a reopened screen (J-3; G-10).
9. **The product owner's open questions that these texts carry:** WA-1, WA-3, WA-4 (with the two things that follow from it, limits (2) and (3) of G-8) and WA-5; and whether the part for BUG-057 is built now (ruling 221).

### Affected In-Progress Work

| Story | Sprint | Phase | Action |
|-------|--------|-------|--------|
| U-088 | 025 | planning, before the plan gates | This record is applied and set to `implemented` first; hand-over 1 |
| U-089 | 025 | planned, not started | Hand-over 2 |
| U-073 | 025 | planned, not started | Hand-over 3 |

---

## Plan

- **Execution Window:** Inline, before the plan gates of story U-088
- **Assigned To:** the orchestrator applies the script after two review passes
- **Estimated Effort:** the application is three runs of the script; the close-out two more
- **Sprint:** 025

### Fix Checklist

- [ ] Two review passes of this record; rulings on the Scope Concerns
- [ ] `PART_B57` set as the product owner's answer or ruling 221 has it
- [ ] `check` ends in `bad 0` on the repository
- [ ] `apply` writes five documents; `applied` ends in `bad 0`; the five blobs are those of "The blobs"
- [ ] Contracts: CNTR-MODERNIZATION-007 at v5, CNTR-MODERNIZATION-004 at v8, CNTR-MODERNIZATION-006 at v1 with its new bullet
- [ ] Designs: DES-MODERNIZATION-009 (three rows), DES-MODERNIZATION-005 (two rows, one paragraph)
- [ ] Hand-overs 1 to 9 written
- [ ] This record set to `implemented`, before the plan gates
- [ ] At the close of story U-088: the conditions of the close-out table checked; `closeout`, then `close`; the marks of open code are 0 in all five documents
- [ ] Verification: after `close`, a search for "until story U-088 is done" and "not in the code until" in the five documents finds nothing

---

## Scope Concerns

For the orchestrator. Each with its options and a recommendation. **Ruling 223 has ruled all eleven as recommended** (the story's Implementation Notes): (1) and (2) confirm the wording after the code; (4) makes the two limits of the filter stated limits, and E-11 now cites the ruling; (6) `PART_B57 = True`; (7) the resource id is left for the contract's next amendment; (8) the close-out texts are written now. The table stands as it was written, for the record.

| # | Concern | Options | Recommendation |
|---|---------|---------|----------------|
| 1 | **The plan's row 9 and the plan's code disagree: "Such a run never returns `Result.success()`".** When a first pass has noted a refusal and then meets the refused XOAUTH2 login, the second pass begins anew and can end in success (`beginPass()` clears what the first pass noted; the plan, 3.3). The story's AC-4 is not broken by it: it speaks of an attempt in which "nothing else failed". The worker's record of the attempt then says `successful` although a refusal was seen in the first pass | (a) As this record words it: "a pass … never ends in success", with the one case named. (b) The plan is amended so that a second pass keeps what the first noted; code and tests change | (a). The success is true: the second pass offered every kind again and the server took all. The plan's author corrects row 9 and tells story U-089 (hand-overs 1 and 2) |
| 2 | **The story's Term "gone through" and the plan's code disagree in one case.** The Term: the attempt "queried the kind and went through every row the query returned without a refusal". The code fills `goneThrough`, and removes marks, only when a pass has ended without another failure. A kind that was finished before a connection error ended the pass keeps its mark, and is not "gone through" for story U-089 | (a) As this record words it, after the code ("a pass that ended without another failure"). (b) The code is changed to record a kind as soon as its rows are done | (a). A mark that stays one backup longer loses nothing; story U-089's own rule stores a time only for an attempt that "is complete or gave up only because of refusals", which agrees with the code. The story's Term gets the six words by a note of the orchestrator |
| 3 | **A third way into the gap "the same date" that no ruling names:** a run that is cancelled between two entries of one date (E-13). It follows from the same reading of the two queries as the two ways of ruling 196, and it is older than this story | (a) Keep it, marked as reasoned and run by nobody. (b) Strike it and keep to the two ways of ruling 196 | (a). The sentence is true by the same reading; leaving it out would make the list look complete |
| 4 | **Two limits of the filter that neither the story nor the plan states** (E-11): a user name with characters outside ASCII is not found in a text sent as UTF-8, and a name written in another form is not found. The contract calls them accepted limits, and no ruling has accepted them | (a) Rule them accepted: the owner's user name is a mail address, and the text is shown to the owner alone. (b) The story gets a criterion for them. (c) The sentence says "not covered" in place of "accepted" until a ruling | (a), by a ruling before this record is applied; (c) if no ruling comes |
| 5 | **A kind that is switched off keeps its mark** (G-8, "The marks"). Read by this record's author from the enabled kinds and from `queried()`; the plan does not say it. The first refusal after the kind is switched on again is then taken for a known one | (a) Keep the sentence. (b) Strike it | (a). It follows from the rule, and nothing is lost by it; it is of a kind with limit (5) |
| 6 | **The part for BUG-057: the product owner has not answered.** This record is written so that it can be applied with or without the part | (a) Apply with `PART_B57 = True` now, by ruling 221. (b) Apply with `False` and bring the part later by a record of its own | (a). If the owner then says no or later, the plan is amended and a correction record takes the eight Q texts out |
| 7 | **An older inexact line in CNTR-MODERNIZATION-007:** the hierarchy says of `MailException` "errorResourceId() → R.string.err_communication_error (… confirm exact id at impl)"; the code returns `R.string.status_unknown_error` | (a) Leave it; it is not the story's. (b) One more edit in this record | (a), and a note for the contract's next amendment. This record's new sentences name no resource id |
| 8 | **The close-out texts are written before the build,** where CR-023's were written at the close. They say what the planned tests show. If a test is dropped or shows less, a sentence of Z-3, Z-6 or Z-9 is untrue; Y-4 needs the device step with three tries | (a) As here, with the stop rules of the close-out table. (b) Only the notes are taken out by this record, and "What was shown" is written by an addition at the close | (a), as the orchestrator's instruction for this record asks. The table's conditions are the guard; an addition at the close stays possible and is likely for the words of the check on a device |
| 9 | **Three sentences of an approved contract will rest on working assumptions** (WA-3, WA-4, WA-5) and two on WA-1. Each says so. If the owner overrules one after the build, contract and code change together | (a) As here. (b) Wait for the owner's answers before this record is applied | (a). The story's start condition 3 already says that an overruled assumption is followed before the build; the table "The working assumptions" says what goes with each |
| 10 | **With the part for BUG-057, a version has two changelog entries** ("v8" and "v8, the part for bug record BUG-057"), and the current-version line does not name the part | (a) As here: the part stays removable. (b) One entry; the part is then no longer a part of its own | (a), by ruling 222 (8) |
| 11 | **DES-MODERNIZATION-012 was not read** beyond a search of its 40 lines with `MailException` | (a) Accept. (b) A reading before this record is applied | (a). It is the design of the sealed exception boundary; the search found no sentence on a refused upload |

---

## Not verified

1. **No test of the app was run, by the plan or by this record.** Every sentence on what the code will do is read from the plan's text. This record did not apply the plan's tool, compile the planned code or run a probe; the two probes are the plan's.
2. **The planned code was read in the plan's sections 3.1 to 3.7 and in the edit lists N, U and B of its tool** (its lines 2277 to 2795) and in the new files F-1 to F-3. **In the second round the plan's five test files were read in full** (F-4 to F-8, its lines 948 to 2230), and each close-out sentence that names a test was held against that test's code. Still not read: the fixtures that those tests use and that exist today or are changed by the plan (the scripted server, `LateSmsHarness`, `RecordingTransport`, `RetryCapRun`, `TurnBench` and the like), the plan's injections and its steps other than I0 and I6. That the scripted server is unencrypted and takes a login by `LOGIN` is the plan's own sentence for the implementation log (its section 8), and how the fixtures render an attempt's end ("failure(<reason>)") is taken from the tests' expected texts.
3. **The applied copies of the documents were not read again from the first line to the last** ("A reading of the contracts as amended"). The three contracts were read in full at `70fb7261`; DES-MODERNIZATION-005 and DES-MODERNIZATION-009 only at the places that the searches found.
4. Of the 22 design documents and 27 requirement files, those without a hit in the searches were not opened; DES-MODERNIZATION-012 was searched, not read; the lines with "retry" in DES-MODERNIZATION-003, -008 and -014, EPIC-MODERNIZATION-001 and REQ-MODERNIZATION-003, -005 and -012 were counted, not read, except REQ-MODERNIZATION-005 `:93`.
5. What a real mail server writes when it refuses, and in which character set; whether the owner has a limit per backup set (the story takes it from BUG-052).
6. What WorkManager does with the failure, the data and the attempt count of periodic work; the backoff values and the unique names in `WorkManagerScheduler.kt` and `BackupTriggerWorker.kt` were not read for this record (the plan's section 13, items 6 and 9, sends them to the depth check). The reviewer of the first pass read that `INCOMING`, `BROADCAST_INTENT` and `MANUAL` are each enqueued with `REPLACE` under a name of their own (the review's second Observation), which is what limit (3) of G-8 needs.
7. That the second `openFolder` of BUG-057's part sends nothing: the adapter hands out the folder it has (`Adapter:440-450`, read); not run.
8. The two limits of the filter of Scope Concern 4, the third way of Scope Concern 3 and the mark of a kind that is switched off (Scope Concern 5) are this record's own reasoning; nobody ran them.
9. BUG-052, BUG-053, BUG-058 and story U-073 were searched for the clauses they cite, not read in full; story U-089 was read in the lines that name a contract, IC-5 or "gone through". The decision appendix was searched for PO-U, PO-X and rulings 195 and 196, not for 221 and 222, which stand in the story's notes.
10. The modes of the script that write (`apply`, `close`) were run on copies in a scratch folder only; so were the two runs of a write that fails, of which the second is made to fail by a function put in the place of `os.replace` and not by a real fault of a file system. On the repository only `check` was run, which writes nothing, with this record in its place: it ended in `bad 0`, and its output was the same, letter for letter, as on the copies.
11. The line numbers given as a help in the titles of the edits are those of `70fb7261` and were not checked one by one against the script, which applies by the text.

---

## Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| The plan of story U-088 (blob `f29fe1f89dfdcc28f034ec46ffe9400a7aa6545d`) | `sdlc/artifacts/build/sprints/sprint-025/U-088/plan.md` | Its head and sections 1 to 4; of section 5 the files F-1 to F-3 and the tool's edit lists N, U and B; the tables of section 6; of section 7 the steps I0 and I6 and "Coverage"; sections 8 (in part) and 10 to 15 |
| Story U-088 | `sdlc/artifacts/build/sprints/sprint-025/U-088-a-refused-message-holds-back-only-its-own-kind-and-the-owner-is-told.md` | In full: criteria, limits, assumptions, "For the change record", rulings 221 and 222 |
| CNTR-MODERNIZATION-007 v4 | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-007-mail-transport.md` | In full |
| CNTR-MODERNIZATION-004 v7 | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` | In full |
| CNTR-MODERNIZATION-006 v1 | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-006-sync-state-repository.md` | In full |
| CNTR-MODERNIZATION-005 | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-005-backup-broadcast.md` | Error Handling (`:204-230`) |
| DES-MODERNIZATION-005, -009 | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-005-workmanager-scheduler-design.md`, `sdlc/artifacts/design/modernization/DES-MODERNIZATION-009-mail-acl-k9-unpin-design.md` | Front matter; Design Validation (`:374-399`); the notes (`:540-549`); the tables of port operations, translation and components |
| REQ-MODERNIZATION-020 | `sdlc/artifacts/requirements/modernization/` | The note on overlapping operations (`:59`); AC-9 to AC-11 |
| BUG-057 | `sdlc/artifacts/stories/BUG-057-a-cancel-during-the-first-message-of-a-backup-can-leave-a-second-copy.md` | In full |
| Story U-089; BUG-052, BUG-053, BUG-058; story U-073 | `sdlc/artifacts/build/sprints/sprint-025/`, `sdlc/artifacts/stories/` | By a search for the clauses they cite |
| CR-023, CR-024 | `sdlc/artifacts/build/change-records/` | The form: the section order, how the edits are written, the note of open code, the close-out table, the script |
| The code at `70fb7261` | `app/src/main/java/com/zegoggles/smssync/`, `k9mail-vendored/` | The places named under "Source of Truth" |
| The first review pass; ruling 223 | "Review (2026-12-26)" at the end of this record; the story's Implementation Notes | Second round: every finding; the ruling on the eleven scope concerns |

---

## Review (2026-12-26)

**Verdict: FAIL.** Three Blockers, thirteen Shoulds, twelve Coulds, five Observations. This is the first of two independent passes. Each Blocker is a sentence that is untrue in a case it covers, or that says more than the named test can show; each is cured by words, without a new edit and without a change of the plan's code. The mechanics hold: all 71 texts apply by text and in both orders for both values of `PART_B57`, every blob of the two tables is the one computed, `check` writes nothing, and the part for BUG-057 comes out and goes in without a trace in the other part.

Short names as in this record. Line numbers of code are those of `70fb7261`; "the plan, `:n`" is a line of the plan's file (blob `f29fe1f8…`). "The planned code" is the plan's sections 3 and 5 with the edit lists N, U and B of its tool; none of it exists yet, and no test of the app was run for this review either.

### Blockers

| # | Edit | Finding | Expected words |
|---|------|---------|----------------|
| B-1 | J-3; G-10 with it | **"A connection error in the same run decides in place of the refusal, and the state is then the general one" (J-3) and "a `MANUAL` run in which a connection error decided ends with the general error" (G-10) are untrue at attempts 0 to 3, which is where such a run usually stands.** There the run returns `Result.retry()` (`Retry:26-27`), the work goes back to `ENQUEUED`, and `MainViewModel` maps that to no state (`VM:269`, `else -> null`): no error state is emitted, and the status row keeps its last progress text (the story's F-8). The next attempt comes 30 s later; if it meets only the refusal, result (a) applies and the screen shows the refusal's reason. The story says so (AC-4 (h): "the screen **can** then say only "Error". If a later attempt ends on a refusal only, (a) applies to that attempt"), and the plan calls it the expected course (its SC-10: "at the retry, 30 s later, the same message is refused again and the backup ends with the reason"). The general state comes only when the backup ends at the cap of INV-3 or on another failure. Both sentences drop the "can" and the later attempt, and neither says that the rule is working assumption WA-5, although this record's own table lists them under it | J-3: "A connection error in the same attempt decides in place of the refusal (working assumption WA-5 of story U-088, open to the product owner): the attempt asks for a retry and emits no error state, and the status row keeps its last progress text until the next attempt. If a later attempt meets only the refusal, the backup ends with this state; if it ends at the cap of INV-3 or on another failure, the state is the general one." G-10: "… and it is gone once the process has died. A `MANUAL` attempt in which a connection error decided asks for a retry and shows nothing new; the backup then ends with the refusal's reason if a later attempt meets only the refusal, and with the general error if it ends at the cap of INV-3 (working assumption WA-5; accepted: story U-088, stated limits 6 and 8)." |
| B-2 | E-13; E-8, item 4, with it | **"Since v5 (CR-025; ruling 196) a refusal is such a throw too" is untrue of v3, of v4 and of the code today.** A refused `APPEND` has thrown since v3 (Rule 6, "Throw"), the run ended, and the next MMS query asked for `date > ?` in seconds (`BackupQueryBuilder.java:124-142`): a refused MMS with the second of the MMS stored before it was not offered again before v5 either. The gap's first sentence ("whose call throws") has covered it since CR-021, and the story says "This is BUG-052, case 1; it stays so" (stated limit 2). New with v5 are the mark that goes and that the other kinds are backed up meanwhile; this record's own note of open code names only "the sentence on the refusal's mark". As written, the sentence dates a way to lose a message from story U-088, for BUG-052's planner and for whoever reads the history. The next sentence, "A later backup that meets no other refusal then ends in success", also needs "and no other failure" | "A refusal is such a throw, as it was before v5: a refused MMS that has the second of the MMS stored just before it is not offered again. A later backup that meets no refusal and no other failure ends in success, and from v5 on it also removes the refusal's mark (CNTR-MODERNIZATION-004 v8, Error Handling), so that the entry is missing from the backup and nothing shows it (accepted until BUG-052 is fixed: ruling 195; story U-088, stated limit 2)." In the changelog, item 4: "a refusal is named as a way into it, which it was before v5 too, and the gap is open without a throw as well: …" |
| B-3 | The close-out texts of Z-6, Z-3 and Z-7; O-3 as Z-9 leaves it | **Four places say that a test shows more than the planned test can show.** (a) Z-6 lists "an empty or a missing user name" among the cases shown "Through the port" and "against a scripted server". The planned test X9 calls the filter directly (the plan, `:1080-1087`; its section 6: "X9 and X10, which call the filter directly"). (b) Z-3: "the marks, … at Reset and at the removal of the account"; O-3: "is forgotten by Reset and by the removal of the account". W9 marks the three kinds and calls `clearLastSyncData()` (the plan, `:1581-1587`); that Reset and the removal of the account call that function is read (`MainSettings.java:82`, `:94`), and no test runs either. (c) Z-3: "that it shows every other failure as before"; O-3: "every other failure is shown as before". S4 gives three reasons, one failure without data and one failed restore (the plan, `:2034-2047`); "every other" is the reading of the one comparison in `failureOf`. (d) Z-7 puts "shown by the five tests of `RefusedBackupScreenTest` …" in the head of the whole bullet. The bullet's limits (a screen that no longer observes, the process that has died, the connection error) are read and not run (the plan, section 8: "A rotation, a reopened screen and a process that has died are read, not run") | (a) Z-6: take "an empty or a missing user name" out of the bracket and write at the end "and, on the filter alone, that an empty or a missing user name replaces nothing and that no surrogate pair is cut". (b) Z-3: "at the call that Reset and the removal of the account make (`clearLastSyncData()`; that both make it is read)"; O-3: "and is forgotten by `clearLastSyncData()`, which Reset and the removal of the account call". (c) Z-3: "and that it shows three other failed backups, a failure without data and a failed restore as before (that it does so for every other failure is read: one comparison)"; O-3 likewise. (d) Z-7: "(CR-025; story U-088; what the state carries and what the status row makes of it is shown by the five tests of `RefusedBackupScreenTest`, …, and on no device; the limits at the end of this bullet are read, not run)" |

### Shoulds

| # | Edit | Finding | Expected words |
|---|------|---------|----------------|
| S-1 | G-8, "The marks" | **"It is written at every refusal, by every type of backup" contradicts G-9 and item 2 of the new changelog entry.** A refusal that arrives while the run's job is cancelled is "neither noted nor marked" (`rethrowIfCancelled` is the catch's first line; the planned test W14 expects no mark). The bullet defines a refusal as the exception, so the cancelled case is one | "It is written at every refusal that the worker notes (not at one that arrives while the run's job is cancelled), by every type of backup, a `MANUAL` one too." |
| S-2 | G-10; G-5, item 3 | **"Nothing else of a result is shown" is untrue of a result as such.** The counts of a finished backup are read from the worker's result and shown (`VM:247-251`; BUG-045). The sentence is true of a failed backup's result only, and the contract verification will read it against the view model | "Nothing else of a failed backup's result is shown: …"; in the changelog "nothing else of such a result is shown" |
| S-3 | E-12 | **"Every backup that reaches the message's kind offers it again"** is the wording this record chose for exactness, and one case breaks it: a pass that ends, or holds the kind back, before it comes to the message. An earlier refused message of the same kind, a connection error or a cancel at an earlier row of the kind all do that | "Every backup that comes as far as the message offers it again (exception: the next gap)" |
| S-4 | G-8, "What this bullet rests on"; Z-3 | **"in at most 698 bytes with a text of 200 units" reads as a bound that the probe measured.** Probe 2 ran three texts of 200 units: 298, 698 and 696 bytes (the plan, 3.5 and section 13). That no text of 200 units needs more is reckoned from the encoding ("200 units times three bytes …, plus 98"), not run | "… and in 298, 698 and 696 bytes with three texts of 200 units (ASCII, characters of three bytes, surrogate pairs), against the library's limit of 10,240; that 698 is the most for any text of 200 units is reckoned from the encoding, not run" (both places) |
| S-5 | O-3, O-4; G-13 | **Sentences that rest on a working assumption and do not say so.** O-3 states as what the tests are to show: a quiet run that retries (`BROADCAST_INTENT` in it: WA-3), a known refusal that fails at once (WA-4), a connection error after a refusal that decides (WA-5). O-4 states the same rule. Neither names an assumption; this record's table lists O-3 only under "what else goes with it". G-13 says "Three sentences rest on working assumptions": with WA-1 in "Known gap" there are four in that contract (J-3 and G-10: with B-1) | O-3, before "Through the port": "Three of these follow working assumptions of story U-088 that the product owner has not answered: `BROADCAST_INTENT` as a quiet run (WA-3), the known refusal (WA-4), the connection error that decides (WA-5); CNTR-MODERNIZATION-004 v8 says so at each place." O-4: "… unless the refusal was already known (the last on working assumption WA-4 of story U-088)". G-13: "Four sentences rest on working assumptions of story U-088 (WA-1, WA-3, WA-4, WA-5) …" |
| S-6 | E-11 | **"Accepted limits." names nobody for the two limits of the user name.** They are this record's own finding (Scope Concern 4); ruling 223 (4) has since made them stated limits. The text was written before the ruling and cites only "stated limit 5" for the first | "… is not found either (reasoned from the library's reading and the filter; run by nobody; stated limits by ruling 223 (4))" |
| S-7 | Q-3, and the clause before it that stays (`PART_B57 = True`) | **Three faults in one place.** (i) "a cancel early in such a pass meets the check when the folder is open": not when the opening itself outlasts the 2 s; then it is cut and meets no check (Q-1 says so). (ii) "no longer has to outlast the grace" has no subject that fits: a cancel outlasts nothing. (iii) The clause right before, "so that a cancel early in that pass outlasts the grace there", stays, and after the build it is untrue for a cancel that comes before the check. It is not the measurement but what was concluded from it. How the 2.1 to 3.0 s divide between the opening and the upload was not measured | Q-3 takes the clause into its old text: "… lasted 2.1 to 3.0 s in ten backups, longer than the grace, so that before the check of v8 the rest of such a pass could outlast the grace; … A phone on a mobile network was not measured. That measurement is of the whole pass, the opening of the folder and the upload together; how it divides was not measured. With the check of v8 a cancel that comes in such a pass before the check begins no upload: either the folder is open within the 2 s and the check ends the run, or the opening is cut (not in the code until story U-088 is done with that part)." Y-3 follows |
| S-8 | Z-3 and Z-6, beside Y-4 (`PART_B57 = True`) | **After the close two sentences of one contract disagree.** Z-3 and Z-6: "anything on a device, where the story's check showed only that an ordinary manual backup still ends in "Done"". Y-4, in the same contract as Z-3: the same check stopped a manual backup three times and recorded where each tap fell. Without the part the sentence is right | "… and anything of a refusal on a device: the story's check there met none, because the owner's server refuses nothing; an ordinary manual backup still ended in "Done"" |
| S-9 | Z-6, beside E-11 | **"format characters, markup and a link, which are passed on" stands in the bullet list whose filter makes "every control, format, … character" a space.** The test means the signs of a format string (`%s`, `%1$d`), not Unicode's class Cf | "the signs of a format string (`%s`, `%1$d`), markup and a link, which are passed on" |
| S-10 | G-2; G-5, item 1 | **"is new behaviour, gated by its tests" and "is gated by the tests of the row …" read as if the tests were there.** K-7 says how the code differs and not that the tests do not exist; only DES-MODERNIZATION-005's row says it | K-7, one sentence more: "The tests that gate items 1 to 3 are planned with story U-088 and do not exist until it is done." It goes with the item at the close |
| S-11 | Z-3, "Read or derived, and run by nobody" | **The list is not the whole of what no test runs.** Missing: that a kind which is switched off keeps its mark (this record's own reading, Scope Concern 5); the one case of "The result", a run whose first pass noted a refusal and whose second pass ends in success (W20's first pass fails at the check of the settings and notes none: the plan, `:1554-1566`); limit (7) | Add: "that a kind which is switched off keeps its mark; a second pass that ends in success after a first pass that had noted a refusal; limit (7)" |
| S-12 | The front matter, `summary` | "the run goes on with the other kinds, marks the refused kind and **never ends with success**" is the sentence of the plan's row 9 that this record corrects (Scope Concern 1; ruling 223 (1)) | "…; a pass in which a kind was refused never ends in success; …" |
| S-13 | The script, `store`; "Close-out edits", second paragraph | **"The script writes all documents or none" does not hold when a write fails.** `store` writes the five documents one after the other. Run on a copy whose fourth document could not be written: three documents written, a traceback, no line `written: 5 documents`, exit code 1. A second `apply` or `check` then reports `BAD` for the three and writes nothing, so the applier has to restore them by hand. A file that another program holds open does this on Windows | Either `store` writes each text to a file beside its document first and renames all five when all are written, or the applier's check says: "If `apply` or `close` ends with a traceback, some documents are written and some are not: restore the five from Git (`git checkout -- <the five paths>`) and run again." And the sentence becomes "the script writes no document when a check is bad" |

### Coulds

| # | Edit | Finding | Proposed |
|---|------|---------|----------|
| C-1 | "How the edits are written" | "Exceptions: G-13, O-4, Q-5 and Q-8 only add": the old texts of L-3 and Q-3 stay as well (this record's own output: "old after 1" for both). The script handles them; its comment and the line of mode `applied` name four | "G-13, L-3, O-4, Q-3, Q-5 and Q-8" in the three places |
| C-2 | G-4 | After it CNTR-MODERNIZATION-004 has two bullets "Earlier versions:" one after the other (v5; v4 and before) | "The version before those:" for v5, or one bullet |
| C-3 | E-11 | "up to the end of the line": the library reads up to the carriage return, and a line feed inside is part of the text (the story's F-4; probe 1 ran such a reply) | "up to the carriage return (a line feed before it is part of the text and becomes a space)" |
| C-4 | G-9; E-14 | "around the upload alone": the `try` holds the seam, which opens the folder, uploads and writes watermark and record; with the part for BUG-057 also the opening and the check before it | "caught inside the upload loop by its type, which only the upload throws" |
| C-5 | G-8, (c) | "is tried again by its next trigger or period, not within minutes": a trigger can come within minutes | "…, without the retries of (b)" |
| C-6 | G-8, (4) | "nothing tries a known refusal again until the owner taps "Backup"": a broadcast of another app does, where the owner allows it | "… until the owner taps "Backup" or another app sends the backup broadcast" |
| C-7 | J-3 | "it lives as long as the process": the next state that is emitted replaces it | "it lives until the next state, and no longer than the process" |
| C-8 | The close-out table, Y-4 | The sentence says "within the first second after the tap"; the condition asks only for three tries with their times | The condition: "…, each stopped within the first second after the tap on "Backup"" |
| C-9 | G-8, "The marks" | The marks exist for (c) alone (this record's table of the working assumptions); the part says "they decide (c) and nothing else" and not what follows | "…, and they decide (c) and nothing else; they go with it if working assumption WA-4 is overruled" |
| C-10 | "What the script also tests" | "the words that every such mark of this record holds": O-3's own mark ("none of them exists until that story is done") holds none of them and is not counted; Z-9 takes it out by its text | Say so, or add `until\s+that\s+story\s+is\s+done` to the search, which by reading counts one more in DES-MODERNIZATION-005 after the edits (not run) |
| C-11 | The script, `terms` | The conditions are read into a dictionary from the whole record. A later table row of the form of a condition row, anywhere in the record, would replace a condition without a `BAD` | Test that the search finds 23 rows before the dictionary is made |
| C-12 | E-10 | "although the library throws one class for every refused command": after the story it throws a subclass of that class for the `APPEND` | "although the library throws the same base class for every refused command" |

### Observations

- **For the plan's author, with the amendments after the plan gates.** The planned comment of `backupCursors` (the plan's edit U-13) says "Such a run never ends in success ([endRefused])": the sentence of row 9 that ruling 223 (1) corrects, now inside the code (the story's IC-6 wants the comments true). The planned javadoc of the filter says "is cut, never inside a character" (F-1), where the contract will say that no surrogate pair is split.
- **This record's "Not verified", 6, is closed for one point.** Read for this review: `INCOMING`, `BROADCAST_INTENT` and `MANUAL` are each enqueued with `REPLACE` under a name of their own (`WorkManagerScheduler.kt:163`, `:407`, `:448`). So "a new `INCOMING` trigger, a further broadcast" in limit (3) of G-8 is right, and a new tap replaces a manual backup only.
- **This review's section holds no line of the three forms that the script reads from the record** (an edit's head, a row of the table of paths, a condition row). The second pass should keep to that (C-11).
- **`related_stories`** in the front matter has no BUG-053 and BUG-058, which get a hand-over.
- **The two parts on what the texts rest on** name their kinds: a probe that was run (probe 1 for the filter's texts, probe 2 for the sizes), reading (the one place that makes the type, the one catch, the worker), tests that are planned and derived, and the story's reading of WorkManager. The limits that are reasoned say so where they stand (E-11, E-13, limits (2), (3) and (6) of G-8). Limits (4) and (5) of G-8 carry no such word; they are the story's stated limit 7 and the plan's risk R5.

### Read and found right

| Text | Against |
|------|---------|
| G-8, "What the run does" and "The result", (a) to (c), the data | The plan, 3.1 (`:142-211`, `:230-284`) and the edit lists (`:2562-2659`): the one typed catch, `rethrowIfCancelled` first, `holdBack`, the skip at the loop's head behind `ensureActive()`, `passEnded` before `endRefused`, `isNew = runAttemptCount > 0 \|\| !knownAtStart.containsAll(kinds)`, `giveUpData` in place of the cap's reason (`:2417-2418`). `Retry:26-31`: a retry at attempts 0 to 3, a failure from 4 on. The order of the kinds is that of the enumeration (`DataType.java:16-18`), which the map of the refused kinds keeps |
| "A pass with a refusal never ends in success; a run can, in one case" (Scope Concern 1; ruling 223 (1)) | `beginPass()` clears what the first pass noted (the plan, `:2328-2332`) and is called before the second transport is made (`:2668`); a second pass comes only after an XOAUTH2 refusal with status 400 and a renewed token (`BW:512-535`). Agreed |
| "The marks": when read, written, removed; "gone through" in the code's sense (Scope Concern 2; ruling 223 (2)) | `begin` right before `backUp` in `backUpAtItsTurn` (the plan, `:2529-2539`), so after the wait for a turn and not in a Skip (`BW:144-145`) nor in a run that ends because auto backup is off (`BW:134`, `:188`); `passEnded` at the loop's end and in both "nothing to back up" branches (`:2543-2545`, `:2680-2682`) and nowhere else; `clearLastSyncData()` (`:2520-2528`). A kind that is switched off is not among the enabled kinds that `BulkFetcher` is given, so `queried()` does not hold it: Scope Concern 5 is right by this reading |
| Limits (1) and (6) of G-8; E-12, (1) | `BulkFetcher.java:23-34`: the limit is shared in order, and the loop ends when it is used up; the default is −1 (`Defaults.java:23`). `BackupItemsFetcher.java:409-417` and `:211-214`: a query that fails gives an empty cursor, which is added as a queried kind |
| E-13, the ways without a throw | `BackupQueryBuilder.java:61-64` (order by date, the limit), `:124-142` (MMS, `date > ?` in seconds), `:144-153` (call log, `date > ?`). The cancel between two entries of one date follows from the same reading (Scope Concern 3) |
| E-3, E-4, E-10 | The planned throw stands at the one test of the final reply (`Folder:1196-1200`; the plan, `:2454-2459`); the constructor of the nested type is not public (`:915`); the planned catch stands in `appendMessages` before the catch of the base class (`:2471-2481`; `Adapter:209-218`); `open()` at the head of an upload and the search after the `OK` go through other code (`Folder:1160`, `:1231`, `:1274-1275`). A tagged reply in place of the go-ahead ends the same loop (`Folder:1182-1194`) |
| E-11, the filter | The plan's F-1 (`:794-835`): the classes, the one space for a run, the trim, the name replaced before the cut, the cut to 199 or 198 units and an ellipsis, null for an empty rest; `freeText` (`:929-943`): null for another status word and for a reply without text. The four departures from the plan's row 4 are right |
| G-9 | `WC:50-59`: one warning, then the job's own cancellation; `endRefused` asks first (the plan, `:2596`, `:2640`). The marks are not touched on that way |
| G-10, J-3 apart from B-1, S-2 and C-7 | The planned `failureOf` (the plan, `:2704-2716`) and `RefusedBackupException` (F-2): one comparison, two keys, fixed words, the general error text (`MailException.java:63-66`). The observation lives in `viewModelScope` (`VM:198-215`) |
| K-7 and the note of open code in CNTR-MODERNIZATION-007 | The code at `70fb7261`: `BW:323-328`, `:539-543`, `VM:252-254`, `Adapter:213-218`. Each sentence that describes code which is not built stands under one of the two notes or carries its own mark; the close-out takes every mark out (the marks were listed for both values of `PART_B57`: 10, 2, 7, 2, 3 and 4, 2, 4, 2, 3 after the edits, none after the close-out) |
| E-16 | True before and after the build: a cut search throws a plain `MailException`, and the run ends |
| Q-1, Q-2, Q-4 to Q-8 | The plan, 3.7 and edit B-1 (`:2786-2795`): the two lines stand inside the `try`, before the seam; the adapter hands out the folder it has (`Adapter:440-450`). BUG-057: AC-1 is the check, AC-2 to AC-4 stay open, AC-5 is the contract's sentence |
| Separability | Without the part: the documents name BUG-057 on as many lines as at `70fb7261` (2, 3 and 1), Rule 9 keeps "there is no further check" and "it is not built (BUG-057)", and no text of the story's part names the check before the upload. With the part: each of its sentences carries its own mark and leans on neither note. S-7 and S-8 are the two places where the two parts meet |
| The versions and the changelogs | Each old bullet keeps its text behind its new label (with C-2). PO-U and PO-X are cited as the product owner's, with their Records; rulings 195, 196, 221 and 222 as the orchestrator's; the part for BUG-057 as ruled, not as answered |
| Completeness | Own searches over `sdlc/artifacts/design` and `sdlc/artifacts/requirements` for a refusal, the retry and its reason, the failure reason and who reads it, the exception types by name, and an upload that fails. No sentence found that becomes untrue and is not edited, except the clause of S-7. CNTR-MODERNIZATION-005 `:214-220` stays true |
| The close-out table | The searches, their counts, the pairs and the test counts are those of the plan's step I6 and section 6 (10 + 12 + 20 + 5 = 47, and 1; 1116 + 47 = 1163). The words of Y-4 are those of the plan's section 10, step 3 |

### Script

Taken out of this record and run in a new folder outside every repository, by a helper agent on the reviewer's instruction, because the reviewer had no shell. The reviewer read the script, the results and the amended copies. Nothing was run with the repository as its root; `git status --short` was the same before and after.

| Run | Result |
|-----|--------|
| The start | The five working files and the index have the blobs of the columns "Start"; no uncommitted change under `sdlc/artifacts/design` |
| `PART_B57 = True`: `check`, `apply`, `applied`, `check` again, `closeout`, `close`, `close` again | `bad 0` (169 lines `ok`), no file changed; `written: 5 documents`, `bad 0`; `bad 0`; `bad 180`, nothing written; `bad 0`, nothing written; `written: 5 documents`, `bad 0`; `bad 51`, nothing written. No traceback and no line "not compared" |
| `PART_B57 = False`, the same seven | `bad 0` (160 lines `ok`); written, `bad 0`; `bad 0`; `bad 148`; `bad 0`; written, `bad 0`; `bad 33` |
| The blobs | All 60 values of the two tables equal those computed with `git hash-object` after `apply` and after `close`, in both forms |
| Line endings | The four CRLF documents stay CRLF; DES-MODERNIZATION-009 keeps its lines 12 to 14 as LF and no other; every file ends with a line end |
| A text twice; a text gone | `BAD … old at start 2 …` and `BAD … old at start 0 …`, each run `bad 9`, exit code 1, no traceback, nothing written |
| A document that cannot be written, `apply` | Three documents written, two not; a traceback; exit code 1 (S-13) |
| Started from inside the repository | Stops at once, exit code 1 |
| Front matter | All documents load as YAML after `apply` and after `close`; `change_records` gains `CR-025` in each |

By reading: an edit is applied by its text, with either line end; counts are taken on the LF form; an old text that stands twice or not at all, or a new text that is there already, is reported and nothing is written; both orders are compared; `check`, `applied` and `closeout` never reach `store`; `closeout` and `close` compare each document with "End, LF" first. The script cannot know the conditions of the close-out table; those are the orchestrator's.

### To be ruled by the orchestrator

1. **The words of B-1 to B-3.** Texts that are taken change the end blobs: `check` and the two tables of blobs are done again, and the changed texts are read once more.
2. **Ruling 223 (9) says of the sentences that rest on a working assumption "each says so".** J-3 and G-10 do not for WA-5 (B-1); O-3 and O-4 do not at all (S-5). The ruling stands with those words added.
3. **Ruling 223 (8), the close-out texts written before the build.** No disagreement with the ruling. B-3 and S-8, S-9 and S-11 show what it costs: the texts are written from the names and labels of the plan's test tables (this record's "Not verified", 2), and four of them say more than the test's code does. With the words above they can stand.
4. **S-7 changes a clause that BUG-049's close wrote.** Either Q-3 takes it in, or it stays and the contract says of a measured pass something that the check makes untrue; the reviewer recommends the first.
5. **S-13:** the script is changed, or the instruction is added.
6. **For the plan's author:** the first Observation.

### Not verified in the review

- **Nothing of the app was built or run.** The planned code was read in the plan's sections 3.1 to 3.7, in the files F-1 to F-3 and in the edit lists N, U and B. Of the planned tests the code of X6 to X10, W4, W5, W8 to W10, W13, W14, W20, S1 to S5 and C1 was read; the others by their rows in the plan's section 6. The plan's two probes were not repeated.
- **The script's runs are the helper agent's.** The reviewer read the amended copies with the part for BUG-057 at every changed place and in the lines around it, and the copies without the part by their differences and by searches; no amended copy was read from its first line to its last.
- **WorkManager:** what it does with a retry, a failure and the attempt count of periodic work is general knowledge and the story's reading; no class file was read.
- **Not read:** the library's parser and its decoding of the store's URI; `StatusPreference.java` and `State.java`; `MainSettings.java` beyond the two lines that call `clearLastSyncData()`; DES-MODERNIZATION-012 and the requirement files beyond the searches' hits; the decision appendix (PO-U, PO-X and their Records as the story cites them; rulings 221 to 223 in the story's notes); stories U-089 and U-073; BUG-052, BUG-053 and BUG-058.
- **By reasoning only:** B-1's course of a retry on the screen (the view model and the story's F-8, not run); what `Character.getType` gives for each class.
- **The line numbers** in the titles of the edits were not checked one by one.

### Second pass

**Verdict: PASS.** No Blocker stands and no Should is open. The three Blockers and the thirteen Shoulds are cured in the edits' texts as they now stand, and the twelve Coulds are taken. The two departures from this review's words in S-7 are right. The six places that the author found in the second round are corrected to what the planned tests' code does. New with this pass: two Coulds (C-13, C-14) and three Observations; none is an untrue sentence of the kind the first pass failed. The record can be approved and applied as it stands; if the words of C-13 or C-14 are taken, the end blobs change, and `check` and the two tables are done again.

Each new sentence was held against the planned code or the planned test's code, as in the first pass. The texts of the 16 edits and the 5 close-out edits that changed were read as wholes in this record, each beside the neighbours that the first pass read on the applied copies. The new copies agree with those texts by their blobs, and a search of them for the words of the first round that were found wrong finds none.

**The earlier findings**

| Finding | The words now | Held against | Result |
|---------|---------------|--------------|--------|
| B-1 | J-3: "A connection error in the same attempt decides … at attempts 0 to 3 the attempt asks for a retry, no error state is emitted, and the status row keeps its last progress text until the next attempt (the story's reading …; not run). If a later attempt meets only the refusal, the backup ends with this state; if it ends at the cap of INV-3 or on another failure, the state is the general one." G-10 says the same of a `MANUAL` attempt. Both name WA-5 | `Retry:26-27`; `VM:252-254`, `:269`; the planned `failureOf`; the planned test W16 (attempt 0: a retry; attempt 4: `backoff_cap_exceeded`; the plan, `:1669-1679`); the story's AC-4 (h) and F-8 | Cured |
| B-2 | E-13: "A refusal is such a throw, as it was before v5 … A later backup that meets no refusal and no other failure ends in success, and from v5 on it also removes the refusal's mark"; the ways without a throw "named with v5". The changelog's item 4 and limit (7) follow | Rule 6, "Throw"; `BackupQueryBuilder.java:124-142`; the planned `passEnded` | Cured. C-13 is a remainder in the changelog's item 4 and in limit (7) |
| B-3 (a) | Z-6: "And, on the filter alone, that an empty or a missing user name replaces nothing and that no surrogate pair is cut" | The plan, `:1080-1101` | Cured |
| B-3 (b) | Z-3 and O-3: "is forgotten by `clearLastSyncData()`", with "that Reset and the removal of the account call it is read" | The plan, `:1581-1587`; `MainSettings.java:82`, `:94` | Cured |
| B-3 (c) | Z-3 and O-3: "three other failed backups, a failure without data and a failed restore", with "every other failure … is read: one comparison" | The plan, `:2034-2047` | Cured |
| B-3 (d) | Z-7: "the state, its general text for other readers and what the status row makes of it are shown by the five tests …; the limits at the end of this bullet are read, not run" | The plan, `:2006-2073` (S1 asserts the general text) | Cured |
| S-1 | G-8: "at every refusal that the worker notes (not at one that arrives while the run's job is cancelled)" | The planned catch; W14 (`:1643-1654`) | Cured |
| S-2 | G-10: "Nothing else of a failed backup's result is shown"; G-5: "of such a result" | `VM:247-251` | Cured |
| S-3 | E-12: "Every backup that comes as far as the message offers it again" | The planned loop | Cured |
| S-4 | G-8 and Z-3: the three figures of the probe, and "that 698 is the most … is reckoned from the encoding, not run" | The plan, 3.5 and section 13 | Cured |
| S-5 | O-3: one sentence on four assumptions; O-4: WA-3 and WA-4; G-13 and the changelog's item 4: the four by name | The story's table of working assumptions; counted on the applied copies: "working assumption" stands 8, 2 and 2 times in CNTR-MODERNIZATION-004, CNTR-MODERNIZATION-006 and DES-MODERNIZATION-005, as the record says | Cured |
| S-6 | E-11: "Stated limits (story U-088, stated limit 5; ruling 223 (4))" | Ruling 223 (4) in the story's notes | Cured |
| S-7 | Q-3 takes the old clause into its old text: "without the check of v8 the rest of such a pass outlasts the grace when a cancel comes early in it"; "With the check of v8 a cancel that comes in such a pass before the check begins no upload: when the folder is open, the check ends the run, and if the opening outlasts the 2 s, the close cuts the opening first" | The plan, 3.7 and its edit B-1; `WC:92-110` | Cured. **Both departures are right.** "Without the check" is true before and after the build, where this review's "before the check of v8 … could" would have been untrue until the build. "How it divides was not measured" would have been a sentence on a record that neither the author nor this reviewer read; the text says only that the measurement is of the whole pass. Without the part the old clause stays, and is true there |
| S-8 | Z-3 and Z-6: "anything of a refusal on a device: the story's check there met none …" | Y-4's words | Cured |
| S-9 | Z-6: "the signs of a format string (`%s`, `%1$d`), markup and a link" | The plan, `:1054-1058`, `:1131` | Cured |
| S-10 | K-7: "The tests that gate items 1 to 3 of the changelog entry of v8 are planned with story U-088 and do not exist until it is done"; Z-1 takes it out with the item | The script counts it as a mark (11 in CNTR-MODERNIZATION-004) | Cured |
| S-11 | Z-3: the list names the switched-off kind, the second pass that ends in success after a first pass that had noted a refusal, the limits (3) to (7), and what the screen shows between the attempts | W11 and W20 (`:1554-1566`, `:1604-1616`) | Cured |
| S-12 | The summary: "a pass in which a kind was refused never ends in success" | Ruling 223 (1) | Cured |
| S-13 | `store` writes each text to a file beside its document, replaces the five only when all are written, and writes back what it has replaced if a replacement fails; "Applier's check" says what a failed write leaves and that the window is narrowed, not closed; "Close-out edits" no longer says "all documents or none" | Read; run on a copy whose fourth document could not be written: `BAD writing failed …`, exit code 1, no traceback, all five documents as at the start, no file left beside them | Cured. The branch that writes back was read and not run in this pass (second Observation) |
| C-1 to C-12 | As the rows of "Second round" say | Each read at its place; C-10 and C-11 run (below) | Taken |

**The six places that the author found**

| Place | The words now | The test's code | Result |
|-------|---------------|-----------------|--------|
| Z-6; O-3 | "a text beyond Latin-1, or one sent as UTF-8, as a server sends it" is what nobody runs; "one test sends four characters of Latin-1 through the scripted server" | X3 (the plan, `:1026-1027`): a letter with an accent, a no-break space, a soft hyphen and a control character of Latin-1. The scripted server writes each character as one byte (`ScriptedImapServer.kt:133`, read for this pass) | Right |
| O-3; Z-3 | "at attempts 0, 2 and 5, whether the refusal is new or known"; "a `REGULAR` run fails at attempts 4 and 64 with the reason `message_refused`" | W1 (`:1470-1479`), W2 (`:1483-1490`: the three quiet types, attempts 0 to 3), W3 (`:1494-1501`) | Right |
| Z-3; O-3 | "the data of a `MANUAL` run's failure, which stay under 1,000 bytes with three kinds and a text of 200 characters of three bytes each"; O-3 adds "and nothing else" | W17 (`:1683-1712`); the fixture prints every key of the data (`:1895-1900`), so "nothing else" is asserted | Right |
| Z-3 | "of limit (2), that a stop by the system raises the attempt count" is what nobody runs | W4 (`:1505-1515`): a known refusal at attempt 1 is a retry, for each quiet type | Right |
| O-3 | "a refusal that arrives in a cancelled run ends it as a cancellation and is not marked" | W14 (`:1643-1654`) | Right |
| O-3; Z-3 | "the like in a `MANUAL` run for a refused MMS and for a refused call-log entry"; "each one attempt at attempt 0" | K3 to K6 are `MANUAL` runs; the class's one helper runs attempt 0 (`:1359-1360`) | Right, with C-14 |

**New findings**

| # | Edit | Finding | Proposed |
|---|------|---------|----------|
| C-13 | E-8, item 4; G-8, limit (7) | "the refusal's mark goes with the next backup that succeeds" and "its mark goes with the next backup that meets no refusal and no other failure" name a narrower case than the rule of "The marks" in the same bullet. A pass that goes through the MMS and ends on a refusal of another kind removes the MMS mark as well (the planned `endPass`: what was queried and not refused; W19 expects `refused=[SMS] through=[MMS, CALLLOG]`), and that backup does not succeed. E-13's own sentence is right, because it says what such a backup does and not when the mark goes. The second half of limit (7) follows this review's own words of the first pass | Item 4: "new with v5 is only that the refusal's mark goes with the next pass that goes through the kind". Limit (7): "…, and its mark goes with the next pass that goes through the MMS and ends without another failure" |
| C-14 | Z-3 | "(`RefusedKindsTest`, 12 tests, each one attempt at attempt 0)": K7 runs two backups, a `MANUAL` one and then a `REGULAR` one (the plan, `:1288-1298`) | "12 tests; every backup in them is one attempt at attempt 0" |

**Observations**

- **The self-test of the three counts** reports `BAD` and the script goes on to its other checks; nothing is written, because `store` runs only when nothing is bad. A copy of this record with one more condition row gave `bad 1` and exit code 1.
- **The branch of `store` that writes back** did not run in this pass: the copy that could not be written failed at the opening, before any replacement. By reading it is right: it writes back, from the bytes read before, the documents already replaced, and it lists what it could not put back. The author's run of it used a function in the place of `os.replace` (this record's "Not verified", 10).
- **This pass's section, like the first,** holds no line of the three forms that the script reads from the record; the script's own test now proves that at every run.

**Script**

Taken out of this record again (181 lines) and run by a helper agent on fresh copies, in a folder outside every repository; the reviewer read the script as it stands and the results.

| Run | Result |
|-----|--------|
| `PART_B57 = True`: `check`, `apply`, `applied`, `check` again, `closeout`, `close`, `close` again | `bad 0` (169 lines `ok`), nothing written; `written: 5 documents`, `bad 0`; `bad 0`; `bad 179`, nothing written; `bad 0`, 23 lines `condition`; `written: 5 documents`, `bad 0`; `bad 51`, nothing written. No traceback, no line "not compared", no file left beside a document |
| `PART_B57 = False`, the same seven | `bad 0` (160 lines `ok`); written, `bad 0`; `bad 0`; `bad 148`; `bad 0`, 14 lines `condition`; written, `bad 0`; `bad 33` |
| The blobs | All 60 values of the two tables equal those computed with `git hash-object` after `apply` and after `close`, in both forms |
| The marks of open code | 11, 2, 7, 3, 3 after the edits and 5, 2, 4, 3, 3 without the part; none at the start and none after the close-out. Each was listed with its place: every one is a mark of this record |
| Line endings | As in the first pass: CRLF kept, DES-MODERNIZATION-009 with its lines 12 to 14 as LF, every file ends with a line end |
| A document that cannot be written, `apply` | One line `BAD writing failed at a document (PermissionError). Replaced before the failure: none; put back: none; still changed: none`, exit code 1, no traceback, the five documents unchanged, no file left |
| One more condition row in a copy of the record, `check` | `BAD 5 paths, 40 + 8 edits, 14 + 9 close-out edits and one condition for each, each found once in the record`, exit code 1, nothing written |
| Started from inside the repository | Stops at once, exit code 1 |
| `check` on the repository, with this record in its place | `mode check PART_B57 True edits 48 close-out 23 bad 0`, exit code 0; the output is the same as on the copies; the five documents, the record and `git status --short` are unchanged |
| Separability | Without the part the documents name BUG-057 on as many lines as at `70fb7261`, after the edits and after the close-out; with and without the part CNTR-MODERNIZATION-006 and DES-MODERNIZATION-009 are the same, and DES-MODERNIZATION-005 differs only after the close-out; no text of the story's part names the check before the upload |

**Not read or run in this pass**

- **Nothing of the app was built or run.** Of the planned tests the code of X1 to X5, the whole of `RefusedKindsTest`, W1 to W3, W6, W7, W11, W12, W16, W17, W19 and the fixture's `data()` was read in addition to the first pass; W15, W18 and the fixtures other than those two functions were not.
- **The script's runs are the helper agent's.** Of the new copies the reviewer read the closed bullet of CNTR-MODERNIZATION-006 and the list of the marks; the other changed places were read in this record's edit texts and not again on the copies, and no amended copy was read from its first line to its last. The copies without the part were held against those with it by the counts of their differing lines and by searches.
- **The record outside the changed texts** was read in "Second round", "How the edits are written", the two tables after it, "Close-out edits" with its table, "Applier's check", the hand-overs and "Not verified". "The output" was not read again; the helper's runs stand for it.
- **The app's backup rules** (`backup_descriptor.xml`) and the scripted server's two lines on its character set were read for this pass; WorkManager, the library's parser, `StatusPreference.java` and `State.java` were not, as before.
- **The device record of BUG-049** was not read (S-7).

### Third pass: the addition at the close (2026-12-26)

**Verdict: PASS.** No Blocker. Seven Shoulds (S-14 to S-20), three Coulds (C-15 to C-17), four Observations. No sentence of the 31 close-out texts says that a test, a fault or the device showed something that the test's code, the evidence file or the device record does not hold, and no figure is wrong. What the Shoulds find is of another kind: four limits of "seen failing" and of "run by nobody" that are worded narrower or wider than the evidence (S-14 to S-17), one clause that still speaks of the build as open (S-18), one "by default" that says less than the code (S-19), and the item the author left out on purpose (S-20). The close-out can be applied once each Should is taken or declined with a reason; texts that are taken change the blobs after the close-out, and `closeout` and the table are then done again.

Read for this pass, not the author's account of it: the closed copies of the documents (made by `close` on copies of `83d6272f`) at every place that a replaced or a new edit changes, and at the changelogs; rulings 224 to 228; `device-check.txt` in full; the QA record's parts on the injections, M-14, the device and "Shown by Nothing"; the security review's findings S-1 to S-6 in detail and its notes; BUG-061's items; the evidence files named below; and the code at `83d6272f` where a sentence says what it does. Line numbers of code are those of `83d6272f`.

**What was held against what, and found right**

| Text | Against |
|------|---------|
| The totals (Z-16, Z-18, Z-19): 1164 tests, 0 failures, 2 skipped; 47 tests in four classes; 31 and 16 | `I6-gate.txt:25`, `:28` and the class lines `:36`, `:79`, `:81`, `:117`; `I1-red.txt:110-116` (4 + 7 + 7 + 13 = 31 of the 47 failed on the version that does nothing); the log's table of the guards with a run for each |
| "the `REGULAR` case fails first" (Z-16) | `M-17.txt:171-177` ("at attempt 0, the refusal new": expected `retry`); `M-7.txt:179-185` ("the first attempt of a REGULAR backup whose refusal was known") |
| M-14 (Z-16, Z-18) | `M-14.txt:202` (`DOES NOT MATCH`), `M-14-a2.txt:207` (`may-fail=23 of-them-failed=1 matches`); one test of `RefusalTextTest` failed in each run; rulings 226 and 227 |
| Two tests assert the published counts (Z-19) | `RefusedKindsTest.kt:92`, in the helper of K1 and K2 |
| Y-10, every figure | `device-check.txt:29-31`: the tap 0.210, 0.222 and 0.214 s after the "sending" line; the end 1.423, 1.560 and 1.888 s after the tap; 0 stored, no warning; `:13`, `:37`: 2672, 2033, 2295 and 2049 ms for a first message; `:45`: the label not read. The "sending" line stands before the opening of the folder (`BackupWorker.kt:423`, `:435`). That the tap fell before the check is said as concluded, which is what the device record says (`:46-47`). `CancelBeforeUploadTest` failed in `I3-b57red.txt:57` and `MB-1.txt:121` and passed in `I6-gate.txt:225` |
| Y-11 | Three tries on a device, none with an upload recorded; the sentence stands under what is read or reasoned, with the test and the device named |
| Y-9 (stands) | Its list is of what no test of the app shows; the device is no test of the app |
| Z-20, but for S-19 | One map entry and one folder object for each kind (`K9MailTransport.java:434-435`, `:448-457`); a folder takes a connection of its own when it opens (`ImapFolder.java:144`) |
| Z-21 | The worker gives the same data for every type (`BackupWorker.kt:532`, `:544`); that a failed one-time work keeps its output and a periodic one stores none is the security review's reading of the class files (its S-5), and the text says so |
| Z-22, Z-23 | `attempt.beginPass()` (`BackupWorker.kt:631`); the skip of a refused kind is by pass (`:415`) |
| Z-24, the blank at the name's end; Z-27 | The security review's S-2, case (a), and S-1: both run on the built filter outside the app. The app's string (`strings.xml:73`) |
| Z-25, Z-26 | `AlertResponse.java:15-24`: the third element is taken as a string when the second is the list `[ALERT]`. Both places say "reasoned … run by nobody" and "the same before v5", as the review's note N-4 does. **The count is right after the edit:** a malformed reply; the reply with `[ALERT]` and a list; a further call on a folder whose connection could not be replaced; in a restore, the reading of a body. Four, and "one more stands in the adapter itself" stays as it was |
| Z-15, Z-17 | Each sentence of the two items 8 names something that the same close-out writes; BUG-061 has the review's six findings and its note as seven items |
| The sixteen edits that stand | Z-1 and Z-4 take out the two notes; Z-7's head names what S1 to S5 assert; Z-8, Z-10 to Z-14, Y-1 to Y-3, Y-5 (with S-18), Y-6 and Y-8 take out a mark or put "it is done" in its place |

**Shoulds**

| # | Edit | Finding | Expected words |
|---|------|---------|----------------|
| S-14 | Z-16; Z-19 | **The list of the cases that "have only passed" is given as the list and is not whole, and two of the missing cases are claimed a few lines above it.** By the tests' code and the evidence, no file of the evidence has a failing line for attempt 1, 2 or 3 of the retry of (b), for any type: the loop of that test begins with `REGULAR` at attempt 0, and it fails there under each fault that breaks it. And none has a failing line for the second and third case of the data test: the key that is absent when the first refused kind has no text, and the size under 1,000 bytes. The paragraph says "the retry of (b) at attempts 0 to 3 for each of the three quiet types" and "the data …, which stay under 1,000 bytes" among what was shown. The QA record's own list, from which this one is taken, also names "the lines of W19 behind the first" | Z-16: "… and its later cases have only passed, among them: of (b) the attempts 1 to 3 of every type and attempt 64; of (b) and (c) the cases for `INCOMING` and for `BROADCAST_INTENT` …; attempts 2 and 5 of (a); the `MANUAL` case of a refusal in a second pass; of the data, the key that is absent and the size." Z-19: "…: among them the cases for `INCOMING` and for `BROADCAST_INTENT`, the later attempts of the retry, of a `MANUAL` run and of the cap, …" |
| S-15 | Z-16 | **"Every fault ran once."** M-14 ran twice (`M-14.txt`, `M-14-a2.txt`), and Z-18 says "in each of its two runs" in the other contract. The sentence is the QA record's, which has the same slip | "Every fault ran once, M-14 twice." |
| S-16 | Z-18 | **CNTR-MODERNIZATION-007 gets "Each of the ten was seen failing at least once" without the limit that CNTR-MODERNIZATION-004 gets.** Five cases that its list of what was shown names have only passed, by a search of every evidence file for their asserting lines: the four characters of Latin-1 through the server (the second case of X3; this record's own second-round correction rests on it); the refused `SELECT` at the port (the second half of X8: under M-5 only "when the search after the OK is refused" failed, `M-5.txt:151-154`); the missing user name (X9: only the empty one failed, `M-30.txt:149`); and of X10 the cut after an odd number of units and the surrogate without its partner (only the even cut failed, `M-35.txt:145`). The bracket "(the search and the `SELECT`: `evidence/M-5.txt`; …)" names the test by two cases of which one failed | After the bracket: "A test with several cases was seen failing at its first failing case only. Of these ten the later cases have only passed: the four characters of Latin-1, the refused `SELECT` (the worker's test of a folder that cannot be opened failed under the same fault), the missing user name, and of the surrogate pairs the cut after an odd number of units and the surrogate without its partner." |
| S-17 | Z-24, in what it leaves; Z-18 | **"run by nobody" is no longer true of the two stated limits of the user name.** The security review ran both on the built filter, outside the app: "the two stated limits (ruling 223 (4)) were run too and are as stated" (`review-security.md:68`, with the rows "another form" and "outside ASCII, sent as UTF-8" of its table, `:76-77`). Z-24 rewrites the sentence before and the sentence after and leaves "(reasoned from the library's reading and the filter; run by nobody; …)"; Z-18 lists "a user name outside ASCII" under "run by nobody" and says of the review's runs only "the two limits that "The server's reason" names as run". The fault is on the cautious side; the sentence is untrue all the same | Z-24: "(reasoned from the library's reading and the filter; run by the security review of story U-088 on the built filter, outside the app, and found as stated; through the library or a server by nobody; the text is shown to the owner alone)". Z-18: "ran the built filter for the four limits of the user name and of the quotation mark"; in the list "a user name outside ASCII through the library" |
| S-18 | Y-5, as it stands; the changelog entry of BUG-057's part in CNTR-MODERNIZATION-004 | **After the close one clause still speaks of the build as to come:** "the orchestrator's ruling 221, by which the part is built with story U-088 and is left out if the product owner says no or later", right before "Story U-088 brought the code there; it is done." The part is built; it can no longer be left out, only taken out by a correction record (ruling 224 (8)). The product owner has not answered (the QA record, "Issues Found", 4) | A further close-out edit with that clause as its old text: "the orchestrator's ruling 221, by which the part was built with story U-088; the product owner has not answered, and if the answer is no, a correction record takes the part out of the contracts and the code" |
| S-19 | Z-20; Z-15, item 8 | **"SMS and MMS have one label by default" says less than the code and lets a reader think that the owner can part them.** Both kinds read one setting, `imap_folder`, with one default name (`DataType.java:16-17`; `DataTypePreferences.java:60-62`): they have one label whatever the owner sets. The words follow ruling 228 (2) and the code review's W-2. Read for this pass, as the coordinator asked | Z-20: "…, and SMS and MMS have one label, because both read one setting with one default name, so that after a refused SMS …". Item 8: "because SMS and MMS share one mailbox" |
| S-20 | Left out on purpose: BUG-061, item 3, and CNTR-MODERNIZATION-004's Rule 9 | **Rule 9 as it will stand says nothing that is more than is known; but after the close no approved text names the one case that this story adds.** The bound of 5 s is stated for "a thread of the run that waits in a read or in a TLS handshake on a mail connection, or in a write on an unencrypted one"; the head of the limits says "In these cases the turn stays taken for longer", not "only in these"; and the count stands as "ten accepted limits, each stated" (the changelog of v7; the Notes), a count of what is stated. A thread that computes is the subject of no sentence there, and limit (9) names four calls outside the mail transport. So no sentence becomes untrue. What a reader of the rule does not learn: the filter walks the whole line of a refusing reply before it cuts, on the run's thread, and by the security review's reasoning neither the cancel nor the close ends it (its S-3: 16.5 s for a line of 40 million characters with a name of 254 on a desktop; a phone was not measured; the effect on the turn is reasoned and run by nobody). Z-24 names items 1, 2 and 6 of the bug record and not this one, and the two items 8 describe BUG-061 by the screen, the filter's limits and the stored text. It cannot stand among the "Accepted limits" before a ruling accepts it; the author is right in that | The smallest true wording, one sentence and no eleventh limit. In Z-24, among the stated limits: "The filter walks the whole line before it cuts, so its time grows with the line's length (run by the same review on a desktop: 16.5 s for a line of 40 million characters with a name of 254); by that review's reasoning this time runs on the worker's thread and a cancel does not end it, so the bound of CNTR-MODERNIZATION-004's Rule 9 is not stated for it (held by BUG-061)." If the orchestrator wants it in Rule 9 itself: after "… and room for a loaded phone.", "The 5 s are stated for a thread that waits on a mail connection, not for one that computes (one known case: the filter of a very long refusing reply, CNTR-MODERNIZATION-007, its Rule 6; BUG-061)." |

**Coulds**

| # | Edit | Finding | Proposed |
|---|------|---------|----------|
| C-15 | Z-24; Z-27 | "the filter lets a straight quotation mark through: the server's words can close the quotation themselves": the app's marks are curly (`strings.xml:73`), and the curly mark cannot arrive today (the review's S-1: "the forgery shows a straight mark where the app's is curly") | "…, with a straight mark where the app's are curly" |
| C-16 | Z-24 | "no refusal can be made on a device": none can be made there without disturbing the owner's account (`device-check.txt:44`) | "and the story's check on a device could make no refusal" |
| C-17 | Z-17 leaves it | Item 5 of the changelog of v5 still says "a bullet in Rule 6 says what the sentences of v5 rest on"; after the close that bullet is "What was shown", which item 8 names | "(at the close: what was shown, item 8)" behind it |

**Observations**

- **The script.** `REPLACED` names the seven edits and their successors; the close-out list leaves the seven out; the self-test asks for 27 and 11 close-out edits, 86 edits and 38 condition rows, each id once, and for a condition row of every replaced edit and of its successor. The 31 `condition` lines that `closeout` prints are, cell for cell, the rows of the two tables for those 31 ids. Both ways of a failed write were run this time: a document that cannot be opened (nothing replaced), and a replacement made to fail at the third document (two replaced, both put back). After each all five documents were as before, the exit code was 1, and no file was left beside a document.
- **The tables for `PART_B57 = False`** cannot be reached from the repository any more. They were checked on copies of the documents as they were at `70fb7261`: `check` ends in `bad 0` for both values, all 40 values of the two tables are the ones computed, and the two `check` blocks of "The output" are the script's output line for line. In the block for `False` the third line in square brackets describes close-out lines as edit lines; its count is right.
- **The comment of `run`** names Z-1 and Z-4 as the edits that only delete; Y-1 is a third (its figures in the output are the same). The script handles it by the counts.
- **For the story's closing note, not for this record:** ruling 224 (9) sends two findings of the depth check on the go-ahead to BUG-051's accepted limit. CNTR-MODERNIZATION-007's Rule 6 has no sentence on them, and this record adds none; that is as the ruling has it.

**The amended documents after `close`**

Run by a helper agent on fresh copies of the working files at `83d6272f`, in a folder outside every repository; `applied` and `closeout` were also run on the repository, where they write nothing.

| Run | Result |
|-----|--------|
| The repository: `applied`, `closeout` | `mode applied PART_B57 True edits 48 close-out 31 bad 0`; `mode closeout PART_B57 True edits 48 close-out 31 bad 0`, 31 lines `condition`; the five documents, the record and `git status --short` unchanged |
| Copies: `applied`, `closeout`, `close`, `close` again | `bad 0`; `bad 0`; `written: 5 documents`, `bad 0`; `bad 67`, nothing written |
| The blobs | The ten values after the close-out, computed with `git hash-object` in both forms, are those of the table under "The blobs after the close-out" and of the table for `PART_B57 = True`; the documents at `83d6272f` have that table's values before the close-out |
| The marks of open code | 11, 2, 7, 3 and 3 before; none in any of the five documents after |
| Line endings | CRLF kept; DES-MODERNIZATION-009 with its lines 12 to 14 as LF |
| Sentences that speak of the build as to come | A search of the closed copies for the story, the part, the test classes and the words "planned", "not yet", "is to": one found, S-18. "the planned type and the planned filter" in Z-18 is of the probe that ran before the build, and "story U-089 is to change that" is of the next story. The two version lines and the two changelogs agree with their items 8 |

**Not read or run in this pass**

- **Nothing of the app was built or run, and no device was used.** The evidence files were searched for the asserting lines named above and read at the lines cited; no evidence file was read in full, and the output of passing tests not at all. `I6-cr.txt` and `I6-final.txt` were not opened: the searches' counts are taken from the author's run on the commit and the QA record's own.
- **The implementation log** was read at its table of the guards and at the lines a search found; `review-code.md` and `contract-verification.md` were not opened (W-2 and O-2 as the rulings and the QA record give them).
- **The built tests** were not compared with the amended plan's by this reviewer; the test code was read in the plan in the earlier passes, and at `83d6272f` only at the lines cited.
- **The library's parser** was not read: the case of Z-25 is the security review's reasoning, checked here only in `AlertResponse.java`. WorkManager's class files were not read.
- **The closed copies** were read where a replaced or a new edit changes them and in the lines around, Rule 9 and the new bullet in full, the bullet of CNTR-MODERNIZATION-006 and the two changelogs. Where a standing edit only takes out a mark (the three rows of DES-MODERNIZATION-009, the row "INV-3" of DES-MODERNIZATION-005, "Rule 6 stands" in CNTR-MODERNIZATION-007), the copy was not read again; the marks' count of none stands for those. No document was read from its first line to its last. The addition was read from its head to the conditions at `83d6272f` and at "How the close-out is run"; "The output", "What story U-089 must find, as built", the hand-overs at the close and "Not verified in this addition" were not read.
- **The script's runs are the helper agent's.**

---

## Execution

Applied by the orchestrator on 2026-12-26, after three rounds of the author, two review passes (FAIL on three Blockers in words, then PASS with two Coulds, both taken in the third round), rulings 221 to 223, and the record's approval (draft, in-review, approved through the Artifact Librarian). Applied with `PART_B57 = True` (ruling 223 (6)), before the plan gates of story U-088.

### Changes Made

| File | Change | Layer |
|------|--------|-------|
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-007-mail-transport.md` | E-1 to E-16 and Q-6 to Q-8: version 5; the subtype `MessageRefusedException`, the translation table, Rule 6 (the throw, the server's reason, the two known gaps), the example, one sentence of Rule 7; "Rule 6 stands" for BUG-057's part | Contract |
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` | G-1 to G-13 and Q-1 to Q-5: version 8; Error Handling with the new bullet on a refused message, the cancelled job, the known gap on the failure reason; Rule 9 for BUG-057's part | Contract |
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-006-sync-state-repository.md` | J-1 to J-3: version 1, amended in place; "Errors are state" | Contract |
| `sdlc/artifacts/design/modernization/DES-MODERNIZATION-009-mail-acl-k9-unpin-design.md`, `DES-MODERNIZATION-005-workmanager-scheduler-design.md` | L-1 to L-4; O-1 to O-4 | Design |

No code, no test and no story is changed by this record. The 23 close-out edits (Z-1 to Z-14, Y-1 to Y-9) are open until story U-088 closes.

### Verification Evidence

The script of this record, taken out after its approval and run from a folder outside the repository:

- `check`: `mode check PART_B57 True edits 48 close-out 23 bad 0`; `apply`: `written: 5 documents`, `mode apply PART_B57 True edits 48 close-out 23 bad 0`; `applied`: `mode applied PART_B57 True edits 48 close-out 23 bad 0`.
- The blobs of the five documents after `apply` (`git hash-object`, LF form) are those of this record's table for `PART_B57 = True`: CNTR-MODERNIZATION-004 `1a33cb26`, CNTR-MODERNIZATION-006 `df4d7352`, CNTR-MODERNIZATION-007 `8ed4298b`, DES-MODERNIZATION-005 `75da3b2b`, DES-MODERNIZATION-009 `53eb0c22`.
- Marks of open code after the edits: 11, 2, 7, 3 and 3 in the five documents, as `applied` printed them. The three contracts are still `approved`.
- Rulings 221, 222 and 223 are in the decision appendix, Record 101, each named once in the singular.

### Commit Traceability

| Commit | Date | Branch | Scope | Author |
|--------|------|--------|-------|--------|
| the commit that adds this record (its message names CR-025) | 2026-12-26 | `sdlc/modernization-plan` | this record, the five documents, story U-088's notes (rulings 221 to 223), the decision appendix (Record 101) | Orchestrator |

**Open after this commit:** the plan gates of story U-088; the plan's amendment in its row 9 and in its two code comments (ruling 223 (1); this record's hand-over 1); the close-out edits at the story's close; a correction record for the eight Q texts if the product owner says no or later to BUG-057's part.

### Close-out (2026-12-26, at the close of story U-088)

Story U-088 was built as the first part of this record and the plan's Amendments A1 and A2 say (end commit `83d6272f`; code review, security review and QA: PASS). The orchestrator then:

1. Had the addition "at the close of story U-088" written by this record's author: of the 23 close-out edits written before the build sixteen stand and seven are replaced (Z-15 to Z-19, Y-10, Y-11), and ten are new (Z-20 to Z-28, Y-12). It was reviewed once (PASS with seven Shoulds, all taken in a last round; rulings 228 and 229).
2. Checked the conditions of the close-out table on `83d6272f` (the addition has their output): the fifteen searches print 2, 1, 1, 3, 3, 3, 1, 2, 2, 6, 1, 2, 1, 1 and 2 lines; nothing under "other languages" and "not touched"; the tests of the five new classes are 10, 12, 20, 5 and 1; 1116 tests at `9129eeda` and 1164 at `83d6272f`, 0 failures and 2 skipped in the end gate and in QA's own executed run; the four pairs are `3 2`, `43 1`, `19 3`, `8 5`.
3. Took the script out of this record again and ran it from a folder outside the repository, without further arguments: `applied`: `mode applied PART_B57 True edits 48 close-out 33 bad 0`; `closeout`: `mode closeout PART_B57 True edits 48 close-out 33 bad 0`; `close`: `written: 5 documents`, `mode close PART_B57 True edits 48 close-out 33 bad 0`.
4. Compared: `git hash-object` gives `9719b3b262197203c4c151d89cc5ec3122e00283` for CNTR-MODERNIZATION-004, `a89a49cf01f87fb73da5d52de94f03f7be423a2c` for CNTR-MODERNIZATION-006, `4ff4d2114cf089437510ba73122473b615b741f0` for CNTR-MODERNIZATION-007, `6709b18dcbaabf360da96e6ec6c65f6f7404816c` for DES-MODERNIZATION-005 and `4ba6dbe77a4a04bd0e8727a6c00da86db8291778` for DES-MODERNIZATION-009: the table's values after the close-out. The three contracts are still `approved`; no note of open code is left in the five documents.
5. Wrote bug record BUG-061 (the security review's six Low findings and its note N-4; the number BUG-060 is not used), the addenda into BUG-039 (item 12), BUG-051, BUG-052, BUG-057 and stories U-089 and U-073, and Record 103 with rulings 226 to 229.

| File | Change | Layer |
|------|--------|-------|
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` | The note of open code is gone; "What this bullet rests on" became what was shown, with the cases that have only passed and what nobody ran; the folder object, not the mailbox; the text stored with a failed quiet one-time backup; Rule 9 with what the one test and the three tries on a device showed; the changelog names BUG-061 and BUG-052 | Contract |
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-007-mail-transport.md` | The note of open code is gone; "What was shown" for Rule 6 with the limit of the proof; "pass" where the example and the known gap said "run"; "The server's reason" with a third stated limit of the name's replacement, the quotation marks, desktop Java only and the filter's time on a very long line; a tagged reply that is no refusal (reasoned, run by nobody) in "Throw" and in Error Handling | Contract |
| `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-006-sync-state-repository.md` | The mark of open code is gone; the quotation marks do not bind the server's words | Contract |
| `sdlc/artifacts/design/modernization/DES-MODERNIZATION-005-workmanager-scheduler-design.md`, `DES-MODERNIZATION-009-mail-acl-k9-unpin-design.md` | The test classes by name with what each ran against; the marks of open code are gone | Design |

**What stays outside this record:** BUG-061 (the server's words on the screen), BUG-057 (its criteria 2 to 5), BUG-052 (the same date), BUG-039 item 12 (the tests' scripted server), the working assumptions WA-1 to WA-5 and BUG-057's part, which the product owner has not answered: if one is overruled, the code is amended and a correction of this record follows.

**Was open after the commit of the first part, and is done by the close-out above:** the close-out edits, applied by the orchestrator when story U-088 closed, under the conditions of their table.

---

## Closure

- **Root Cause Category:** A change of behaviour that the product owner decided (a refused message holds back only its own kind; a manual backup stops at once and shows the reason), stated in the approved contracts before the code was built and corrected against the build at its close
- **Prevention Recommendation:** A plan's proposed contract sentences are held against the plan's own code by the record's author before they are approved ("never", "only", "every" above all); a close-out text written before a build is read again against the evidence at the close, test by test, and says which cases of a test have only passed.
- **Closed By:** Orchestrator (the first part implemented on 2026-12-26 before the plan gates; the thirty-three close-out edits applied on 2026-12-26 when story U-088 closed)
- **Date Closed:** 2026-12-26
