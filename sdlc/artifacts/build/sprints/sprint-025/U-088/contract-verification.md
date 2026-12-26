---
artifact_type: gate-result
gate: contract-verification
gate_id: "contract-verification"
checkpoint: plan-gate
story_id: "U-088"
verdict: PASS
severity: blocking
iteration: 2
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-26T09:35:00Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-088/plan.md (Amendment A1, uncommitted, blob 817d5090a69eff3c9022385089df5bea172a7dff; tool 36f0258c0b27e45da08403633f5e752358f13ea2)"
base_commit: "44c94c51"
contracts_checked:
  - CNTR-MODERNIZATION-007 (mail transport, version 5 as CR-025 left it; read in full at the first round, unchanged since)
  - CNTR-MODERNIZATION-004 (scheduler, version 8 as CR-025 left it; the same)
  - CNTR-MODERNIZATION-006 (screen state, version 1 as CR-025 amended it; the same)
  - the five other contracts (as at the first round; none changed since)
designs_checked:
  - DES-MODERNIZATION-005 and DES-MODERNIZATION-009 (the rows of CR-025's edits; unchanged since the first round)
change_records_checked:
  - CR-025 (implemented; its 23 close-out conditions held against the amended plan; the five documents have its end blobs)
blockers: 0
recommendations: 2
---

# Gate Report: contract-verification (U-088), iteration 2

## Verdict: PASS

**The three Blockers of the first round are cured, and so are the five Shoulds.** All 27 places of the first round's list now have the contracts' words, or point to CR-025. **The amendment changed no behaviour of the planned production code:** in the four main files that differ from the first round, the lines that are not comments are the same (run). So the 167 rows of the first round's tables stand, and none is untrue.

No Blocker and no Should are new. Two Coulds and four Observations; none holds up the build.

**How it was checked.**

- **Read:** ruling 224 in the story's notes; the amended plan (blob `817d5090…`): its front matter and head, "Amendment A1", section 1, the prose of 3.1 to 3.4, 3.6 and 3.7, the tool's changed texts, sections 8, 10, 11 and 12 (the risks, the table of the working assumptions, the hand-overs), the Security row of 14 and the Verdict.
- **Searched:** the plan and the tool's texts for 30 old forms (section 1 below).
- **Run, the amended tool** (taken from the plan's text; blob `36f0258c…` as stated) in a second, fresh scratch clone of `44c94c51` outside the repository: `state start` (24 `ok`), `tests`, `stub`, `fix`, `b57tests`, `b57fix`, `state final` (24 `ok`); no line that is not `ok`.
- **Run, a comparison** of the first round's clone with the second one, file by file under `app/src/main` and `k9mail-vendored` (by `git diff --no-index` and in Python): four files differ, and with their comment lines taken out each is the same as before.
- **Run, step I0's start checks** as the plan writes them, on the repository (the commands that write nothing; section 2 below).
- **Run, CR-025's fifteen searches, its counts and the numstat pairs** on the second clone (section 4 below).
- **Not done:** no Gradle, no test of the app, no device, nothing compiled. The probes of the first round were not run again: the filter's code and the library's planned files have no changed line that is not a comment.

Line numbers of code in this pass are those of the second clone (state `final`). In `BackupWorker.kt` they are up to 8 higher than in the first round's tables, because comments grew; the tables of iteration 1 keep their numbers.

## 1. The 27 places of the first round

| # | Place | Now | Result |
|---|-------|-----|--------|
| 1 | The head, "never a success" | "**A pass in which a kind was refused never ends in success.** A run can, in one case: a first pass that noted a refusal and then met the refused XOAUTH2 login is followed by a second pass, which begins anew, offers every kind again and decides alone" | the contract's sentences (`C4`, "The result") |
| 2 | The comment of `backupCursors` (U-13), `BW:368-377` | "A call of this function is a pass … while the run's job is active … held back for the rest of the pass … A pass in which a kind was refused never ends in success ([endRefused]). A run can, in one case: …" | cured; true of the code (`beginPass`, `BW:631`) |
| 3, 7 | Section 11, row 9 | the row is gone; section 11's table says what CR-025's G-8 says in five points | cured |
| 4 | The head and 3.2's table, when a mark goes | "removed when a pass that ended without another failure has gone through the kind"; 3.2: "a mark goes only in a pass that ended without another failure, for the kinds that pass has gone through" | the contract's words |
| 5 | The comments of the marks (N-10), `Marks:318-322`, `:347` | "until a pass of a backup that ended without another failure has gone through the kind (it queried the kind and met no refusal in it)"; "a pass that ended without another failure has gone through them" | cured |
| 6 | The comment of `BackupAttempt` (N-4), `BW:833-838`, `:848-862` | "A kind is "gone through" when a pass that ended without another failure queried it … A kind that was refused, that is switched off, that the limit per backup left unqueried, or that was finished before another failure ended the pass is not gone through. After a second pass the refused kinds and the kinds gone through are those of the second pass alone: the attempt can then be successful although its first pass noted a refusal."; at (2): "whose last pass ended without a refusal and without any other failure"; at (3), (4): "in the last pass" | cured; each sentence held against `BW:865-886` (`begin`, `beginPass`, `refuse`, `endPass`): true |
| 8 | The hand-over to U-089 (section 12, 1; section 11, "At the close") | CR-025's list "governs", in its words: the two things about the record of an attempt; "The term "gone through" is CNTR-MODERNIZATION-004's: of a pass that ended without another failure"; "Story U-089 does not derive the refused kinds from the marks" | cured (C-5 on one clause) |
| 9 | Start condition C2; the contract gate; the Verdict | C2 names CR-025 as applied at `44c94c51` with the five blobs; I0 checks them; the Verdict says so | cured (section 2) |
| 10 | The filter's javadoc (F-1), `Refused:57-63` | "in this order … A text longer than {@link #MAX_SHOWN} UTF-16 units is cut so that it has at most that many and ends in an ellipsis; no surrogate pair is split", with the two stated limits of the user name | the contract's words (`C7`, "The server's reason") |
| 11 to 17, 19 to 22 | Section 11's rows | section 11 no longer proposes texts: "CR-025 has applied these changes in its own words … the record governs"; one row for each of the 19 with what the record says otherwise, and the row "Checked and not untrue": "The list was too short" with G-7, G-9, E-16, L-2, L-4 | cured |
| 18 | The design's row, three classes | "four test classes, not three (Z-9 …; 10, 12, 20 and 5 tests, 47 together)" | cured |
| 23 | 3.7, "without the part" | "An amendment of this plan is not enough: a correction record takes CR-025's eight Q texts out … and the record's close runs with `PART_B57 = False`"; the same in C4 and D17 | cured |
| 24 | Section 8, the third list | the items of Z-3 and Z-6, among them a kind that is switched off, a second pass that ends in success after a first that had noted a refusal, a user name outside ASCII, every way into the gap "the same date" | cured |
| 25 | Section 10, step 3 | the lines by which the time of the tap and the place of the tap are told; a try with the warning "is recorded as "not told"" | cured (section 4; O-2) |
| 26 | Section 14, Security; risk R8 | "taken out with two stated limits …" | cured |
| 27 | Front matter; "In the texts"; hand-over 3 | `44c94c51`, v5, v8; CR-025's edits by id; the third way without a throw | cured |

**The Coulds of the first round.** C-1 is not built, by ruling 224 (7), and 3.6 names it ("The worker never writes such data"). C-2: `holdBack` says "noted for this pass" (`BW:486`), `endRefused` "the end of a pass … Such a pass never ends in success" (`BW:510-511`), the loop's comment "for the rest of the pass … Its folder is neither opened nor uploaded to again in this pass" (`BW:412-414`). C-3 and C-4: taken.

**The search for old forms** (run on the amended plan, the tool's texts included). No line has: "Such a run", "never returns", "a backup has gone through", "a run has gone through", "as #9 has it", "the attempt queried it", "the attempt did not reach", "searches of section 11", "sentences of section 11", "for this attempt", "passed over unread", "the user name out", "Each backup tries", "with its upload", "#9", "#11". These are left, and each is right where it stands:

| Form | Where | Why it is right |
|------|-------|-----------------|
| "never inside a character", "cut to 200", "is not read", "it is not built", "for the rest of the run" | section 11's table and its note, as quotations of the first text or of `C7`'s example | they say what was replaced |
| `70fb7261`; v4, v7 | section 13 and section 15 ("for the first text") | history, marked so |
| v3 | the old texts of the edits R-1 and U-7, which the tool replaces | the text to be found at HEAD |
| "how a refused attempt ends"; "one function ends a refused attempt" | a heading in the test file F-6; section 14, Maintainability | neither says how it ends |
| "the backup that goes through the kind removes the mark" | the comment of test W6 (F-6) | true of that test's backup, whose pass ends without a failure (O-3) |

## 2. Step I0's check of start condition C2, run as written

The variables are those of the plan's block 7.0 (`DC`, `DM`, `DOCS5`, `CR`, `CODE`). Run on the repository at HEAD; these commands write nothing. The lines that the tool, Gradle and the evidence files would add were not run here.

```
44c94c51672bd60cdef9257f0d3dce5be883ef64
porcelain-end
ancestor-exit=0
changed-since-code
status: implemented
1a33cb263074de07dfcbd5f75f8cfc6dac4d30e4 CNTR-MODERNIZATION-004-backup-scheduler.md
df4d7352f9240dcee1234b6c1291a7b7a514349c CNTR-MODERNIZATION-006-sync-state-repository.md
8ed4298bb6d1d2010e1af2da35e5b07dd3ba0507 CNTR-MODERNIZATION-007-mail-transport.md
75da3b2b23ca7e00271a3b4b7dec484bad055b1f DES-MODERNIZATION-005-workmanager-scheduler-design.md
53eb0c223b424792e05b6d4c9af16f56abb1738a DES-MODERNIZATION-009-mail-acl-k9-unpin-design.md
documents-end
U-085 status: done
U-086 status: done
BUG-051 status: done
BUG-049 status: done
155:    implementation 'androidx.work:work-runtime-ktx:2.9.1'
1116
```

(Of the two lines that the search of `app/build.gradle` prints, the comment at `:133` is left out here.)

- **It prints what the plan expects:** the record's status; the five blobs that C2 names in full, each before its file's name; nothing between them and `documents-end`.
- **The five blobs are CR-025's "End, LF" blobs with the part for BUG-057** (the record's table; its script's mode `applied` ended in `bad 0` at the first round, and no document has changed since).
- **`git rev-parse HEAD:<path>` reads the commit,** and `git status --porcelain` for the two folders shows a document that is changed and not committed. The two together are the check; row D1 stops at another blob or at a line before `documents-end`.
- The tool's blob taken from the plan's text is `36f0258c0b27e45da08403633f5e752358f13ea2`, as I0 expects.

## 3. What the amendment changed at the three boundaries

**The code.** Four files under `app/src/main` differ from the first round's clone: `BackupWorker.kt`, `DataTypePreferences.java`, `MailTransport.java`, `MessageRefusedException.java`. Nothing under `k9mail-vendored` differs. With the comment lines taken out, each of the four is the same as before (run). No statement, signature, constant, string or key has changed.

**The changed comments, each against the contract:**

| Comment | Its words now | The contract | Result |
|---------|---------------|--------------|--------|
| The port's javadoc of `appendMessages` (`Port:75-76`) | "holds back the refused message's kind for the rest of the pass and goes on with the other kinds; any other failure ends the pass (CNTR-MODERNIZATION-004)" | `C4`: "each ends the pass at once, for every kind" | agrees; the file's pair is still `8 5` |
| The filter's javadoc | row 10 above | `C7`, "The server's reason" | agrees |
| The comments of the marks | row 5 above | `C4`, "The marks" | agrees |
| The comment of `backupCursors`; the loop's two comments; `holdBack`; `endRefused` | rows 2 and C-2 above; `endRefused`: "if this is the backup's first attempt and every kind refused in this pass was already marked when the attempt began its work, a failure at once" | `C4`, "What the run does", "The result", (c) | agrees |
| The comment of `BackupAttempt` and of its five values | row 6 above | `C4`, "The marks"; CR-025, "What story U-089 must find" | agrees |

**The new assertion on the published counts** (K1 and K2: `[1 of 5 SMS, 2 of 3 MMS, 3 of 3 CALLLOG]`). It reads the progress a run publishes through a new recorder in the fixture `RefusedTestAttempt`. The figures follow from the code as it was at the first round (`BW:440`: the count "to sync" falls by the two SMS that wait). **No sentence of the three contracts speaks of these counts** (searched and read: `C4` names the progress state of a waiting run only; `C6` carries the two numbers of `BackupState` without a rule for them). The assertion is for the story's AC-2. It adds no test: count A is unchanged.

**The three new injections** (M-34, M-35, M-36) change test evidence only. Their expected sets were not derived here.

**The hand-over to story U-089** (section 12, 1) has what CR-025's list has: the contract at v8 with its bullet and the changed known gap; `BackupWorker.attempt` with its five values; the two things about that record; the term "gone through" as the contract has it; the three constants; the marks' keys and functions; "does not derive the refused kinds from the marks"; 1164 tests; the two fixtures. Counted on the second clone: `class BackupAttempt` 1 line (`BW:840`); the three functions of the marks 3 lines; the fixtures in three test files.

## 4. CR-025's close-out conditions, on the second clone

| # | Text | Expected | Counted |
|---|------|----------|---------|
| 1 | `NegativeImapResponseException.RefusedAppend` | 2 | **2** (`Adapter:216`, `Folder:1199`) |
| 2 | `catch (e: MessageRefusedException)` | 1 | **1** (`BW:438`) |
| 3 | `new MessageRefusedException(` | 1 | **1** (`Adapter:218`) |
| 4 | `REASON_MESSAGE_REFUSED` | 3 | **3** (`VM:281`, `BW:542`, `:742`) |
| 5 | `KEY_REFUSED_KINDS` | 3 | **3** (`VM:284`, `BW:543`, `:744`) |
| 6 | `KEY_REFUSED_TEXT` | 3 | **3** (`VM:286`, `BW:544`, `:746`) |
| 7 | `"backup_refused_"` | 1 | **1** (`Marks:325`) |
| 8 | `status_refused_details` in `res` | 2 | **2** (`strings.xml:73`, `:74`) |
| 9 | `RefusedBackupException(` | 2 | **2** (`VM:286`, `ScreenEx:23`) |
| 10 | `retryOrGiveUp(` | 6 | **6** (`BW:168`, `:341`, `:532`; `RestoreWorker.kt:189`, `:264`; `Retry:29`) |
| 11 | `attempt.endPass(` | 1 | **1** (`BW:505`) |
| 12 | `attempt.begin` | 2 | **2** (`BW:205`, `:631`) |
| 13 | `U-088` in `NOTICE` | 1 | **1** (`:27`) |
| 14 | `BUG-057` | 1 with the part | **1** (`BW:431`) |
| 15 | `transport.openFolder(` in `BackupWorker.kt` | 2 with the part | **2** (`BW:435`, `:585`) |
| — | "Other languages"; "not touched", `State.java` included | nothing | **nothing** |
| — | Count A | 10, 12, 20, 5, 1 | **10, 12, 20, 5, 1** |
| — | The count of tests | 1164 | **1164** |
| — | numstat: `ImapFolder.java`, `NegativeImapResponseException.java`, `K9MailTransport.java`, `MailTransport.java` | `3 2`, `43 1`, `19 3`, `8 5` | **`3 2`, `43 1`, `19 3`, `8 5`** |

The longer comments added no line that a search finds. The pairs of the two other changed files moved (`DataTypePreferences.java` `45 0`, `BackupWorker.kt` `180 2`); no condition of CR-025 names them.

**The 23 conditions.** As at the first round (its section 6.3): the classes, the counts, the searches, the pairs, the log's sentences on AC-1 to AC-3 and on AC-12 (section 8, word for word as before), the figures of probe 2 (section 13) and the device step. The plan's step I6 now has `State.java` in its list "not touched". **No condition is one the amended plan cannot meet.**

**The device step's words against Y-4.**

| Y-4 needs | The plan's step 3 now |
|-----------|----------------------|
| three tries | "Three tries" |
| each stopped within the first second after the tap on "Backup" | ""Stop" within the first second after the tap on "Backup"" |
| the time of the tap on "Stop" | the line "WorkManagerCancelCollector: Cancel received, cancelling MANUAL" (read: `WorkManagerCancelCollector.kt:51`, a debug line that is always written) |
| where the tap fell (before the pass, before the check or after it) | a rule by three lines of the log: the "sending" line, a watermark or "append confirmed" line, the warning of a cancelled run |
| whether a line for a stored message follows the cancel | named |
| the label not read | "the mail account's label is not read" |

The lines the rule names exist where the plan says (read: `BW:422-424`, `:599-601` of the second clone; `WC:54`). The line "user requested cancel", which the step names as standing just before, is written in a debug build only (`StatusPreference.java:285`; `App.java:91`); the step says that the build is the debug one.

## 5. New findings

**No Blocker. No Should.**

### Coulds

- **C-5. "Keeps its mark until Reset or the removal of the account" says one way too few.** Plan, 3.2 (the row "A kind that is switched off") and hand-over 1 to U-089. The contract (`C4`, "The marks") says only that such a kind "keeps its mark". The mark also goes when the kind is switched on again and a pass that ends without another failure goes through it (`BW:505-506`, read). For story U-089 the conclusion of the sentence holds either way (the marks do not say which kinds are refused now). One clause, "while it is switched off", or left.
- **C-6. A bracket in 3.3 can be read as more than the test shows.** "a pass that a connection error ends fills nothing, also for a kind whose rows were all done before (W19 expects `through=[]` there)". In W19 the connection error comes at the first upload, so no kind's rows were done before; 3.2's row "Shown by no test, read only" and section 8 say it rightly. The bracket should name W19's case, or go.

### Observations

- **O-1. Cure (b) of S-3 is taken, and it leaves a task at the close.** The two clauses of "The marks" that no test shows are named as read in 3.2, in section 8 and in section 11 ("For an addition to the close-out text Z-3"). CR-025's Z-3 does not have them yet; the addition is the orchestrator's, and CR-025's own text allows it ("an addition at the close stays possible"). Until then the close-out text names less than is known, not something untrue.
- **O-2. A try that is recorded as "not told" needs other words than Y-4 has.** Y-4 says "the record says for each try where the tap fell (before the pass, before the check or after it)". If one of the three tries shows the warning of a cancelled run, that sentence is not exact for it, and an addition to the record words what the check showed. CR-025's stop rule for Y-4 names the number of tries and the label, not this case.
- **O-3. One test comment keeps the short form** ("the backup that goes through the kind removes the mark", W6). True of that test. Not a comment of the code.
- **O-4. The published counts are now asserted and still stand in no contract** (the first round's O-5). Nothing to change: the story's AC-2 owns them.

## 6. Not verified in this pass

- **No test of the app was run and nothing was compiled.** That the amended tests compile and that the new assertion passes are the plan's statements.
- **The three new injections, the changed wait of the screen tests, the fixture's recorder, the steps' repeat commands and the coverage figures** were not judged; they are the plan review's.
- **The probes of the first round were not repeated.** The filter and the library's planned files were compared instead: no line that is not a comment differs.
- **The amended plan was not read from its first line to its last.** Read: the parts named under "How it was checked". Not read again: section 2, the test files F-4 to F-8 beyond what the comparison showed, the tool beyond its changed texts, sections 6, 7 (but I0 and the list of I6) and 9 (but rows D1 and D17).
- **The device step's rule** was held against the lines the code writes, by reading. Whether a debug build's log shows them in the order the rule needs was not run.
- **Everything the first round lists as not verified** still holds (WorkManager, the scheduler, the library's URI decoder, the approved corpus beyond the three contracts, Android's own character tables).

## Artifacts Consulted in this pass

| Artifact | Path | Purpose |
|----------|------|---------|
| The amended plan (blob `817d5090…`) | `sdlc/artifacts/build/sprints/sprint-025/U-088/plan.md` | The parts named above |
| Story U-088, ruling 224 | `sdlc/artifacts/build/sprints/sprint-025/U-088-a-refused-message-holds-back-only-its-own-kind-and-the-owner-is-told.md` | What was ruled on the first round's findings |
| CR-025 (the close-out table, Y-4, Z-3, "What story U-089 must find") | `sdlc/artifacts/build/change-records/CR-025-a-refused-message-holds-back-only-its-own-kind-before-u-088.md` | The conditions and the words |
| The three contracts, at the sentences the 27 places cite | `sdlc/artifacts/design/contracts/` | The contract's words (unchanged since the first round: the blobs of section 2) |
| `BackupWorker.kt`, `DataTypePreferences.java`, `MailTransport.java`, `MessageRefusedException.java` as the amended tool writes them; the four amended test files, by their differences | the second scratch clone | The changed comments; the new assertion |
| `WorkManagerCancelCollector.kt` (`:51`), `StatusPreference.java` (`:285`), `App.java` (`:91`) | `app/src/main/java/com/zegoggles/smssync/` | The lines the device step names |

---

# Iteration 1 (plan blob `f29fe1f8`): FAIL — kept as it was written

## Verdict: FAIL

**The code that the plan builds does what the three contracts say at HEAD.** I held every sentence that CR-025 added or changed against the planned code and found none that the code breaks, and nothing that a contract forbids. The tables of section 2 have 167 rows: 121 "true", 15 unchanged rules that hold, 9 groups of planned tests that are as the design's row describes them, 5 sentences on the code before the story that are true of HEAD, 9 that are document only, 7 that the plan's code does not decide, and one not repeated. None is "untrue".

**The plan's own words do not agree with the contracts in three places that somebody relies on.** Two of them are written into the code as comments, and one is a start condition. Each is a Blocker by the rule of this engagement (a sentence of the plan that a developer or a contract relies on is untrue). All three are cured by an amendment of text; no behaviour, no test and no expected failing set changes.

| | Blocker | Cure |
|---|---------|------|
| B-1 | "Never a success" is said of a run and of an attempt. The contract says it of a pass and names the one case in which a run succeeds. The sentence stands in the plan's head, in its row 9 and in the comment of `backupCursors` that the tool writes | The contract's words in all three places |
| B-2 | "Gone through" and "the mark is removed" lack "in a pass that ended without another failure". The sentence stands in the plan's head, in two comments that the tool writes (one is the comment story U-089 reads) and in the hand-over to U-089 | The contract's words; the two things CR-025 lists for U-089 |
| B-3 | Start condition C2 names "the searches of section 11", which the plan does not have, and a state ("the sentences of section 11") that the contracts do not have: 64 of the 69 proposed sentences are not in them | C2 names CR-025 as applied and gets a check that can be run |

Five Shoulds, four Coulds and seven Observations follow in section 1.

**How it was checked.**

- **Read:** the story; the plan (its head, sections 1 to 4, the files F-1 to F-8, the tool's edit lists N, U and B, sections 6 to 15); CR-025 (the edits, the close-out, the hand-overs, the scope concerns); the three contracts in full as they stand at `44c94c51`; the code at HEAD named under "Artifacts Consulted".
- **Run, CR-025's script** (taken from the record's text), in the two modes that write nothing, on the repository: `applied` ends in `bad 0` (48 edits found once, the five end blobs, the marks of open code 11, 2, 7, 3, 3); `closeout` ends in `bad 0` (23 close-out edits apply, both ways round).
- **Run, the plan's tool** (taken from the plan's text; blob `939b90be…` as stated) in a scratch clone of `44c94c51` outside the repository: `state start` (24 `ok`), `tests`, `stub`, `fix`, `b57tests`, `b57fix`, `state final` (24 `ok`). The numstat pairs after `stub` and at the end are those of the plan's section 4. The resulting code was read; line numbers of code below are those of that clone (state `final`).
- **Run, CR-025's fifteen code searches and its counts** on that clone (section 6).
- **Run, two probes outside the app** with the JDK 25: the planned filter (`textToShow`, taken from the clone's file) on 29 inputs; and the library's own parser (class files of the last build) with the planned `RefusedAppend` on 18 final replies, and on one whose bracket is never closed.
- **Not done:** no Gradle, no test of the app, no device. The app's planned code was not compiled by me (the plan's author compiled it). Every statement on what the worker, the adapter and the screen do is by reading.

Short names as in the plan: `BW`, `Retry`, `Cursors`, `WC` = `BackupWorker.kt`, `WorkerRetry.kt`, `BackupCursors.java`, `WorkerCancellation.kt` in `app/src/main/java/com/zegoggles/smssync/service/`; `Marks` = `preferences/DataTypePreferences.java`; `Adapter`, `Port`, `Refused` = `K9MailTransport.java`, `MailTransport.java`, `MessageRefusedException.java` in `mail/transport/`; `ScreenEx` = `service/exception/RefusedBackupException.java`; `VM`, `Row` = `activity/MainViewModel.kt`, `activity/StatusPreference.java`; `Folder`, `Neg`, `Parser` = `ImapFolder.java`, `NegativeImapResponseException.java`, `ImapResponseParser.java` in `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/`. `C7`, `C4`, `C6` = the three contracts.

## 1. Findings

### Blockers

**B-1. "Never a success" is said of a run and of an attempt; the contract says it of a pass.**

- **The contract** (`C4`, Error Handling, "A message the mail server refuses", "The result"): "A pass in which a kind was refused never ends in `Result.success()`. A run can still return it in one case: its first pass noted a refusal and then met the refused XOAUTH2 login; the second pass begins anew, offers every kind again and decides alone, so that a success then says that the server took everything that pass offered."
- **The plan,** three places:
  1. Its head (line 21): "**The end of a refused attempt** is never a success."
  2. Section 11, row 9: "Such a run never returns `Result.success()`." (known: ruling 223 (1))
  3. The tool's text `LOOP_DOC` (edit U-13), which lands in the comment of `backupCursors` at `BW:371`: "Such a run never ends in success ([endRefused])." (known: CR-025, hand-over 1 (d))
- **Why it is untrue of the plan's own code** (reading): `handleAuthError` calls `attempt.beginPass()` (`BW:626`), which clears what the first pass noted (`BW:864-868`). The second pass then ends at `BW:465-466` with nothing refused, or at `BW:642`, and returns a success. No planned test shows a first pass that noted a refusal: in W20 and W11 the first pass fails at the check of the settings.
- **Who relies on it.** The story's IC-6 wants this comment true ("the comments in `BackupWorker.kt` that say a failed upload leaves the loop … say what a refusal does now"); IC-4 wants the contracts' sentences and the code to agree.
- **Amendment.** In all three places the contract's two sentences, for instance in the comment: "A pass in which a kind was refused never ends in success ([endRefused]). A run can, in one case: a first pass that noted a refusal and then met the refused XOAUTH2 login is followed by a second pass, which begins anew."

**B-2. "Gone through", and when a mark is removed, lack "in a pass that ended without another failure".**

- **The contract** (`C4`, the same bullet, "The marks"): "It is removed when a pass that ended without another failure has gone through the kind: the pass queried the kind and went through every row that the query returned without a refusal, also when the query returned none." CR-025, "What story U-089 must find": "after a second pass, `refused` and `goneThrough` are those of the second pass alone, so that `successful` can be true although the first pass noted a refusal; and `goneThrough` is filled only when a pass has ended without another failure, so that a kind which was finished before another failure ended the pass is not in it."
- **The plan,** six places:
  1. Its head (line 22): "removed when a backup has gone through the kind".
  2. Section 3.2, the table ("A Skip … The kind's mark goes with the next backup that goes through the kind").
  3. The tool's text `MARKS` (edit N-10), `Marks:317-318`: "until a backup has gone through the kind without a refusal"; and `Marks:346`: "a backup has gone through them".
  4. **The tool's text `ATTEMPT_CLASS` (edit N-4), `BW:828-830`:** "A kind is "gone through" when the attempt queried it and went through every row the query returned without a refusal, also if it returned none. A kind that was refused, that the limit per backup left unqueried, or that the attempt did not reach is not gone through." And `BW:854`: "(2) Whether the attempt was a backup that ended without a refusal and without any other failure."
  5. Section 11, row 9: "A mark is removed when a run has gone through its kind" (known: ruling 223 (2)).
  6. Section 11, "At the close", item 4, and hand-over 1: "the term "gone through" as #9 has it".
- **Why it is untrue of the plan's own code** (reading): the set is filled in `endPass` only (`BW:875-877`), and `endPass` is called through `passEnded` at the three normal ends of a pass (`BW:326`, `:465`, `:642`). A run that uploads every SMS and then meets a connection error at its first MMS leaves the loop without it: the SMS are not "gone through", and an SMS mark stays. By the comment of place 4 they are gone through. After a second pass `successful` is true although the first pass noted a refusal; the comment of `BW:854` says "ended without a refusal".
- **Who relies on it.** Story U-089 builds on this class (the story's IC-5: ""Gone through" is the Term above and means the same in story U-089"); its planner reads the comment of place 4.
- **Known and new.** Ruling 223 (2) names the story's Term and the plan's row 9. The two comments that the tool writes (places 3 and 4), the plan's head and the hand-over's words are found here.
- **Amendment.** Place 4: "A kind is "gone through" when a pass that ended without another failure queried it and went through every row the query returned without a refusal, also if it returned none. A kind that was refused, that the limit per backup left unqueried, or that was finished before another failure ended the pass is not gone through. After a second pass (a renewed login) the refused kinds and the kinds gone through are those of the second pass alone." At `BW:854`: "…whose last pass ended without a refusal and without any other failure." Places 1 to 3 and 5: "a pass that ended without another failure". Place 6: the two things of CR-025's list, and "as CNTR-MODERNIZATION-004's bullet has it" in place of "as #9 has it".

**B-3. Start condition C2 cannot be checked as it is written, and what it names does not hold at HEAD.**

- **The plan** (section 1): "C2 | The change record for the contracts is `implemented` (the story's start condition 2), with the sentences of section 11 as far as they are applied before the build | I0: the record's `status:`; the searches of section 11, "before the build"". Above the table: "if it does not hold, the developer stops and reports, and changes nothing."
- **What is there.** Section 11 has no search, and step I0 has one line for the record: `grep -m1 '^status:' "$CR"`. (BUG-049's plan had the searches; its gate ran them.)
- **Run for this gate:** each sentence of the column "True after the story" of section 11's 19 rows, searched word for word (white space made equal) in the five documents at HEAD. **Of 69 sentences 5 are found** (two half-sentences of row 9, one of row 16, both sentences of row 18). CR-025 did not take the plan's words in rows 3 to 6, 9, 10, 11 and 17 and added to the others.
- **Why a Blocker.** A developer who checks C2 as written finds no searches and, with any search by the plan's words, not the sentences. The stop rule then ends the session at I0.
- **Amendment.** C2: "CR-025 is `implemented` and applied: the five documents have the end blobs of its table "The blobs"." I0 gets, beside the `status:` line, `git ls-files -s` for the five documents. Counted at `44c94c51` (run): `1a33cb26…` (CNTR-MODERNIZATION-004), `df4d7352…` (-006), `8ed4298b…` (-007), `75da3b2b…` (DES-MODERNIZATION-005), `53eb0c22…` (DES-MODERNIZATION-009), which are the record's "End, LF" blobs with the part for BUG-057. Section 11 gets one line at its head: "CR-025 has applied these changes in its own words; where a row and the record differ, the record governs (its section "Against the plan's proposed texts")." Section 5 of this report lists the rows.

**What the amendment must keep.** The cures of B-1, B-2 and S-1 change three texts of the tool (`LOOP_DOC`, `ATTEMPT_CLASS`, `MARKS`) and the file F-1. With them change: the blobs of `BackupWorker.kt` and `DataTypePreferences.java` in every state from `stub` on and in every injection that touches them, the blob of F-1, the tool's own blob and I0's expected value of it. If a comment gains or loses a line, the numstat pairs of section 4 change too (row D15 stops at another pair). They must **not** change: the pairs of `ImapFolder.java` (`3 2`), `NegativeImapResponseException.java` (`43 1`), `K9MailTransport.java` (`19 3`) and `MailTransport.java` (`8 5`), which CR-025's condition for Z-4 fixes; and no new line may hold one of the record's fifteen search texts (for instance `attempt.begin`, `retryOrGiveUp(`, `BUG-057`).

### Shoulds

**S-1. The filter's javadoc says "never inside a character"; the contract says "no surrogate pair is split", and the code does the second.** Plan, file F-1, `Refused:60`: "a text longer than {@link #MAX_SHOWN} is cut, never inside a character, and ends in an ellipsis". Section 11, row 4: "cut to 200 with an ellipsis as its last, never inside a character". Contract (`C7`, Rule 6, "The server's reason"): "cut so that it has at most 200 and ends in an ellipsis; no surrogate pair is split". **Run** (probe, the planned filter): 198 letters, then a letter with a combining accent, then more text, is cut between the letter and its accent; 150 surrogate pairs give 199 units, not 200. Known for the javadoc (CR-025, hand-over 1 (d)); the "cut to 200" of row 4 is new. Amendment: the contract's clause in the javadoc. The test's name `noCharacterIsCutInHalf` can stay; its comment says "a surrogate".

**S-2. The plan's list of what nobody ran (section 8, third list) is shorter than the list the contracts will carry.** CR-025's close-out text Z-3 names as "read or derived, and run by nobody", among others: that the waiting entries of a refused kind use a limit per backup up; that a stop by the system raises the attempt count; the limits (3) to (7) of the bullet; that a kind which is switched off keeps its mark; a second pass that ends in success after a first pass that had noted a refusal; what the screen shows between the attempts of a `MANUAL` backup that met a connection error. Z-6 adds a user name outside ASCII and every way into the known gap "the same date". The plan's list has none of these. CR-025's hand-over 1 (e) asks that the log and the QA record "use the contracts' words for what was shown and for what nobody ran". Amendment: section 8's third list takes these items, in the record's words.

**S-3. Two clauses of "The marks" are shown by no planned test, and the close-out text does not name them as read.**

1. "removed when a pass **that ended without another failure** has gone through the kind". No test marks a kind, lets it be gone through and then ends the pass on another failure. W19's connection error is at the first upload; K8e, W12, W13 and W16 keep the mark of a kind that was refused in the same pass. A change that removed a mark as soon as a kind's rows were done would pass all 47 tests (derived by reading the tests' asserting lines; not run).
2. "The marks are read once in a run, when it begins its work (**after its wait for a turn**, if it had one)". No test of W, K or S lets a refused run wait.

Both are true by reading (`BW:205`; `BW:875-877`). Z-3's list "read or derived, and run by nobody" does not have them. **Cure, one of two:** (a) one more case at the end of W19 (a marked kind that is gone through before a connection error at the next kind: the mark stays and `through=[]`), which changes no count of tests but the file's blob; (b) an addition to Z-3 at the close that names both as read. (b) needs no change of the plan and is the smaller one; the orchestrator rules.

**S-4. "Without the part" is no longer what the plan's section 3.7 says.** Plan, 3.7, the row "Change record": "they go; CNTR-MODERNIZATION-004, Rule 9, keeps "it is not built (BUG-057)"". At HEAD the contract says: "it is part of v8 (BUG-057, AC-1; not in the code until story U-088 is done with that part)", because CR-025 was applied with the part (ruling 223 (6)). If the product owner says no or later, the plan's amendment is not enough: a correction record takes CR-025's eight Q texts out, and the record's close runs with `PART_B57 = False`. Amendment: that row of 3.7, start condition C4 and row D17 say so.

**S-5. The device step does not say how "where the tap fell" is told, and CR-025's Y-4 will say it in an approved contract.** Y-4: "the record says for each try where the tap fell (before the pass, before the check or after it) and whether a line for a stored message follows the cancel." Plan, section 10, step 3: "Read in the device log: the time of the tap on "Stop", "run cancelled", and whether a line "watermark advanced" or "append confirmed" … stands after the cancel." The planned code writes no line at the new check (`BW:430-431`, read). From the lines that exist the three places can be told only in part: no "sending … message(s) to server" line before the cancel means before the pass; a "watermark advanced" line after it means after the check; neither, and no warning, means before the check; a warning "exception while the run was being cancelled" does not tell an opening that was cut from an upload that was cut. Which line of the device log gives the time of the tap is not named either. Amendment: step 3 names these lines and says that a try with the warning is recorded as "not told"; Y-4's sentence then has what it needs, or gets an addition at the close.

### Coulds

- **C-1. A refusal's result without a kind the app knows gives "The mail server refused a message ()."** `VM:284-286` drops unknown names and builds the exception also from an empty list. `C4` ("Known gap") and `C6` say that the state carries the refused kinds. The worker never writes such data; a reader that falls back to the general error for an empty list would be the safer form. Left unless `VM` is amended for another reason.
- **C-2. Three planned comments say "run" or "attempt" where `C4` says "pass":** `BW:408-409` ("held back for the rest of the run … its folder is not used again"), `BW:481` ("noted for this attempt"), `BW:505` ("the end of an attempt in which …"). True of a run with one pass; `C7`'s own example comment says "for the rest of the run" too. With B-1's amendment, or left.
- **C-3. Stale references in the plan.** Front matter: `base_commit: "70fb7261"`, `contracts_verified` with v4, v7 and CR-020. Section 11's line numbers are those of the documents before CR-025. Row 15 names three test classes for the design's row; CR-025's Z-9 names four (with `RefusalTextTest`), 47 tests. Section 12, "In the texts": "section 11, #9, #11, #12" is now CR-025's G-8, G-10, J-3, O-3 and O-4. Hand-over 3 (BUG-052): the record names a third way without a throw.
- **C-4. "The user name out" (section 14, Security; risk R8) is said without the two stated limits** of `C7` (ruling 223 (4)): a name with characters outside ASCII is not found in a text sent as UTF-8, and a name in another form is not found. **Run** (probe): both hold. Also seen there: a user name of one blank replaces every blank ("an empty name replaces nothing" is true; a name of blanks is no case of the contract and cannot come from a mail address).

### Observations

- **O-1. Ruling 223 (5), judged against the planned code: true.** "A kind … that is switched off keeps its mark." The run fetches the enabled kinds only (`BW:215`; `Marks`, `enabled()`); `BulkFetcher` gives the cursors those kinds (`BulkFetcher.java:25-33`); `queried()` returns them (`Cursors:74-76`); `endPass` takes "queried and not refused" (`BW:876`); `clearRefused` removes those (`BW:501`). Nothing else removes a mark but `clearLastSyncData()` (`Marks:390`; a search of `app/src/main` for `refusedKey`). By reading; no test shows it, and Z-3 says so.
- **O-2. The two contracts differ in one word.** `C4`: "the folder of the refused kind is not used again in that pass". `C7`, the example's comment: "holds the refused kind back for the rest of the run"; its known gap: "in each run". Both are true of a run with one pass. For the record's author at the close; not the plan's.
- **O-3. `closeFolders()` still closes the folder of a refused kind** (`BW:476`, in `finally`). "Not used again" in `C4` is read here as: no opening and no upload (`BW:410` stands before `BW:430` and `:432`). The close does not throw (`C7`, Error Handling).
- **O-4. A test class now delegates the port with `by`** (`RefusingTestTransport`, the plan's F-6) and overrides `close()` to pass it on, as `C7`'s Rule 7, "Implementations", asks. The contract's "no class of the app delegates the port today" stays true of `app/src/main`; "not confirmed by a compile" stays too, because a class that overrides `close()` shows nothing about the default.
- **O-5. The count "items to sync" of a run's progress falls by the rows that now wait** (`BW:435`, `:491`). No contract sentence speaks of it; the screen shows it during the other kinds.
- **O-6. CR-025's search 3 (`new MessageRefusedException(`) finds Java's form only.** A construction in Kotlin has no `new`. A search of `app/src/main` for the bare name (run on the clone: 12 lines) shows one construction, `Adapter:218`.
- **O-7. A reply whose bracket is never closed is no refusal** (seen in the parser probe: `NO [` makes the library read on past the line; with a server that sends no more the read ends by its time limit, as an I/O error). As at HEAD; `C7`'s "a reply that cannot be read".

## 2. The contracts against the planned code, sentence by sentence

Verdicts: **true** = the planned code does it; **true (HEAD)** = a sentence about the code before the story, read at HEAD; **document** = no code; **not decidable** = the plan's code does not decide it (WorkManager, a device, another story's code). What a verdict rests on is reading unless a probe or a search is named.

### 2.1 CNTR-MODERNIZATION-007 v5 (edits E-1 to E-16, Q-6 to Q-8)

| Edit | The sentence, in short | Planned code | Verdict |
|------|------------------------|--------------|---------|
| E-1 | `CR-025` in the front matter | none | document |
| E-2 | `appendMessages` throws "also when the server refuses a message: then with the subtype" | `Adapter:216-219`; the port's javadoc (edits U-7, U-8) | true |
| E-3 | `MessageRefusedException extends MailException` | `Refused:32` | true |
| E-3 | "`appendMessages` throws it, and nothing else does" | one construction in `app/src/main` (`Adapter:218`; search, O-6) | true |
| E-3 | "MUST expose: `String getServerText()`", filtered or null | `Refused:52`; the filter `Refused:67-93` | true |
| E-3 | "`errorResourceId()` is that of `MailException`, so `State` needs no new branch" | `Refused` overrides nothing; `MailException.java:64-65`; `State.java` not edited | true |
| E-3 | "`getCause()` is the library's exception … for the device log, never for display" | `Adapter:218-219` passes the cause; the screen reads the result's keys only (`VM:280-287`) | true |
| E-3 | "Consumed by type in the backup worker's upload loop" | `BW:433` | true |
| E-4 | The library throws `RefusedAppend` "for a final, tagged reply to an `APPEND` that is not `OK`, and for nothing else" | `Folder:1198-1201`; the constructor is package-private (`Neg:32`); one construction in the library (search) | true |
| E-4 | "the adapter's `appendMessages`, at one place" gives the new type; the library's exception is its cause | `Adapter:216-219`, before the catch of `MessagingException` | true |
| E-4 | Consumer: the worker's loop, by type; `State` needs no new branch; the screen gets an exception of the app's own | `BW:433`; `ScreenEx`; `VM:286` | true |
| E-4 | Generic row: "every refused command but a message's `APPEND`, the search for a new message's id included" gives `MailException` | `Parser:119-123` still builds the base class; `Adapter:220-224` | true |
| E-5 | "the one consumer that tells it from the base type is the backup worker" | one typed catch in `app/src/main` (search 2: 1 line) | true |
| E-5 | "a consumer that catches `MailException` and does not know the subtype behaves as before" | the catches at `BW:165`, `:336`, `:645` and the three of `RestoreWorker.kt` are unchanged; none can receive the subtype: it is caught at `BW:433`, inside them | true |
| E-5 | "No operation and no signature changes"; "`State` is not edited" | `Port`: javadoc only (`8 5`); no edit under `service/state/` | true |
| E-6, E-7 | The labels of the older versions | none | document |
| E-8 | The note of open code, point (1): no such type; the library's exception is not public | `Neg` at HEAD: `class NegativeImapResponseException` (package-private); `Adapter:213-218` at HEAD | true (HEAD) |
| E-8 | Point (2): nothing reads or filters the free text | at HEAD the text stands only in the message built at `Folder:1198` | true (HEAD) |
| E-8 | Point (3): the worker does not go on after a refusal | `BW:323-328` at HEAD | true (HEAD) |
| E-8 | The changelog's items 1 to 5 | as E-3, E-4, E-10 to E-13 | true |
| E-9 | "v5 is such a revision …; `State` is not edited for it" | no edit of `State.java` | true |
| E-10 | "A refused `APPEND` has the subtype `MessageRefusedException`" | `Adapter:216-219` | true |
| E-10 | "Every final, tagged reply to an `APPEND` that is not `OK` counts as one, also a reply with another status word than `NO` or `BAD`" | `Folder:1198`: `size() < 1` or not `OK`. Probe: `FOO bar baz`, `BYE going down`, `PREAUTH hello` give the type, without a text | true (read; run) |
| E-10 | "No other failure has that subtype": an I/O error | `Folder:1249-1251` (the handler of `IOException`) | true |
| E-10 | … a reply that cannot be read | an unchecked exception or an `IOException` of the parser; neither is the type | true |
| E-10 | … a refused login | caught before, `Adapter:212-215` | true |
| E-10 | … "a folder that the server refuses to open (a refused `SELECT` or `NOOP` at the head of an upload included)" | `Folder:1160` (`open` at the head of `appendMessages`) goes through `Parser:119-123`: the base class | true |
| E-10 | … "the search for the new message's id after an `OK`" | `Folder:1232`, `:1276`, `:1287`: the base class, or a `MessagingException` | true |
| E-10 | "no other operation of the port throws it" | the catch stands in `appendMessages` only (search 1: 2 lines, one throw and one catch) | true |
| E-11 | The text is "what follows the status word `NO` or `BAD` and an optional response code in brackets, up to the carriage return, … one character for each byte (a line feed … becomes a space)" | `Neg:46-60`; `Parser:176-191` | true (run: 18 replies through the build's parser) |
| E-11 | "one filter, in this order" (clean, user name, cut) | `Refused:70-91` | true (run: 197 letters and the name give "… …"; cut first, "us…" would be left) |
| E-11 | "Every control, format, line-separator, paragraph-separator and space-separator character … and every surrogate without its partner counts as a space; a run of them becomes one space, and the ends are trimmed" | `Refused:71-82`, `:96-108` | true (run) |
| E-11 | "Each occurrence of the account's user name … is replaced by an ellipsis, whatever the case of its letters; an empty name replaces nothing" | `Refused:83-86` | true (run; also a name with signs of a regular expression) |
| E-11 | "as it is decoded from the store's URI" | `Adapter:501-503` (`decodeUri(…).username`) | true (read; not run) |
| E-11 | "a text longer than 200 UTF-16 units is cut so that it has at most 200 and ends in an ellipsis; no surrogate pair is split" | `Refused:87-91` | true (run: 200 units stay; 201 and 300 give 200; a pair at the cut gives 199) |
| E-11 | "null when nothing is left, when the reply has no free text, and for a reply with another status word" | `Refused:68`, `:92`; `Neg:47-58` | true (run) |
| E-11 | "Everything else is passed on as it is" | `Refused:78` | true (run: `%s`, `%1$d`, markup, a link) |
| E-11 | "a consumer shows it as plain text and as the server's words, never as a format string or as markup" | `Row:443-452`: the text is the second argument of `getString`; `Row:428`: `setText` of a `String`; the words "The server says:" and the quotation marks are the resource's | true |
| E-11 | "The exception's own message is not for display" | read by nobody but the log (`BW:490`) | true |
| E-11 | The stated limits: garbled text; a user name outside ASCII; a name in another form | none (limits) | true (run: all three seen) |
| E-11 | "A change of the mail library must keep the type" | none | not decidable (story U-073) |
| E-12 | "The app never skips it"; "Every backup that comes as far as the message offers it again" | nothing is written for a refused row or for a row that is passed over (`BW:433-437`, `:410`); the queries are not edited | true |
| E-12 | "it holds back the later entries of its own kind in each run. It holds back no other kind: after a refusal, and only then, the run goes on" | `BW:410`; `BW:433` (one type) | true |
| E-12 | Limit (1): a limit per backup | `BulkFetcher.java:23-34`, not edited | true |
| E-12 | Limit (2): a restore or a Skip beside a held-back SMS | no code of the plan | not decidable (as before v5; not traced again) |
| E-12 | Limit (3): "Only a refused `APPEND` lets a run go on. A folder that the server refuses to open or to create ends the run for every kind" | `openFolder` throws a `MailException` (`Adapter:181-186`), which leaves the loop (`BW:336-341`) | true |
| E-13 | "A refusal is such a throw …: a refused MMS that has the second of the MMS stored just before it is not offered again" | no write for a refused row; `BackupQueryBuilder.java` not edited | true by the record's reading of the query (not read again) |
| E-13 | "A later backup that meets no refusal and no other failure ends in success, and from v5 on it also removes the refusal's mark" | `BW:465`, `:499-502` | true |
| E-13 | The ways into the gap without a throw | no code of the plan | not decidable (the contract says: reasoned, run by nobody) |
| E-13 | "What the sentences of v5 rest on": the probe "gave … the texts that "The server's reason" describes"; "constructs the type at one place"; "catches it in `appendMessages` alone" | the plan's section 13; `Folder:1199`; `Adapter:216` | true (this gate's two probes agree) |
| E-14 | The example's comment: "catches a `MessageRefusedException` here, by its type, which only the upload throws, holds the refused kind back … and goes on with the other kinds" | `BW:433-437` | true (O-2 on "the rest of the run") |
| E-15 | The one-line note | none | document |
| E-16 | A search that is cut "is no refusal in the sense of Rule 6, and the run ends with it"; the other kinds are held back | the search throws the base class or a `MessagingException`; `BW:336-341` | true, before and after the build |
| Q-6 | "when the folder is open the engine asks once more whether the run is cancelled, and a cancelled run begins no upload" | `BW:430-431` | true, for a cancel that has reached the job at the check (`C4`'s Q-1 says it so) |
| Q-7 | The pointer to `C4`, Rule 9 | none | document |
| Q-8 | The changelog's entry for the part | `BW:430-431` | true |

**The unchanged rules of `C7`.**

| Rule | Planned code | Verdict |
|------|--------------|---------|
| Rule 1: no `com.fsck.k9` name crosses the port; none in `service/` | `Refused` imports no library type; the new import is in `Adapter` only; a search of `service/` and `activity/` on the clone: 0 | holds |
| Rule 2: classify by type, never by text | `BW:433` catches a type. The screen compares the result's reason with one constant (`VM:281`) and classifies nothing by the server's text | holds |
| Rule 6, "Caller": after a throw, of whatever type, nothing is recorded | the catch goes to `continue` (`BW:436`) before the calendar entry, the count and the progress; the write stays the one call after a normal return (`BW:581`, `:589`); `holdBack` writes the mark only (`BW:488-489`) | holds |
| Rule 7, "Who closes": each transport the run has used | every use of a transport in `BW` stands in `backupCursors` or in the seam it calls (`BW:394`, `:430`, `:476`, `:580-581`; search), and both calls of `backupCursors` stand inside `closingTransport` (`BW:229`, `:638`). No new use elsewhere | holds |
| Rule 7, "Implementations": a wrapper passes `close()` on | `RefusingTestTransport.close()` (F-6) calls the wrapped one's; W11 asserts one close of the second transport | holds (O-4) |
| Rule 7, "A call that a limit ends": "the engine makes no such call" on a folder whose cut connection could not be replaced | the run goes on after a refusal only, which cuts nothing; the folder of the refused kind is neither opened nor uploaded to again (`BW:410`); after any other exception no folder is used | holds |
| Rule 7, "Rule 6 stands" with BUG-057's part | `BW:430-432`: the check stands before the seam and nowhere between the upload and the write (BUG-057, IC-1) | holds |
| Error Handling: "All cross-boundary failures are communicated as app-owned `MailException` (or a subtype)" | the new type is a subtype | holds |

### 2.2 CNTR-MODERNIZATION-004 v8 (edits G-1 to G-13, Q-1 to Q-5)

| Edit | The sentence, in short | Planned code | Verdict |
|------|------------------------|--------------|---------|
| G-1 | `CR-025` in the front matter | none | document |
| G-2 | v8 "changes no operation, no signature, no `BackupType` value, no `SchedulerState` variant and no invariant" | nothing under `scheduler/` and no enum is edited (the clone's status) | true |
| G-2 | "gated by its tests" | the 47 planned tests | true as a plan; K-7 says that they do not exist yet |
| G-3, G-4 | The labels of the older versions | none | document |
| G-5 | K-7: "The first refusal ends the run … Every run then asks for a retry, a `MANUAL` run too, and fails at attempt 4 with the reason `backoff_cap_exceeded`; in a second pass it fails at once with `auth_error_after_refresh`. No kind is marked … `MainViewModel` reads nothing of the result of a failed backup" | `BW:323-328`, `:539-543`, `VM:252-254` at HEAD | true (HEAD) |
| G-5 | The changelog's items 1 to 5 | as G-8 to G-10 | true |
| G-6 | "A failed `doWork()` returns `Result.retry()` (after a refusal …: the bullet …)" | `BW:513-528` | true |
| G-7 | In a second pass a mail failure fails at once "that is not a refused message" | a refusal of the second pass is caught at `BW:433` inside the call of `BW:639` and ends in `endRefused`; the catch of `BW:645` does not see it | true |
| G-8 | "a refusal is the mail transport's `MessageRefusedException`"; a kind is a `DataType`, "the worker takes the enabled ones in this order" | `BW:433`; `DataType.java:16-18`; `BulkFetcher.java:25` walks the set in that order | true |
| G-8 | "a run has one pass, and a second one when its first meets a refused XOAUTH2 login and the token is renewed" | `BW:616-643` | true |
| G-8 | "When an upload fails with a refusal while the run's job is active, the worker records nothing for that message" | `BW:434-436` | true |
| G-8 | "notes the kind for the pass, marks it" | `BW:488-489` | true |
| G-8 | "passes over the rows of that kind that are left, without reading them and each behind the loop's check for a cancellation" | `BW:405`, `:410`; `Cursors:82-95` (`next()` moves the cursor and reads nothing) | true |
| G-8 | "goes on with the rows of the other kinds; the folder of the refused kind is not used again in that pass" | `BW:410`, `:436` | true (O-3) |
| G-8 | "the run's next attempt or the next backup queries them again, and nothing is skipped" | no write for those rows | true |
| G-8 | "A run goes on after a refusal and after nothing else" | followed: `XOAuth2FailedException`, `RequiresLoginException`, every other `MailException`, `SecurityException` and an unchecked exception all leave `backupCursors` (`BW:329-345`, `:169`) | true |
| G-8 | "A folder that the server refuses to open or to create, a refused login, a connection error, a reply that cannot be read and a missing permission … each ends the pass at once, for every kind, and decides the result of the run as it does in a run without a refusal" | the same catches, not edited | true |
| G-8 | "also when a kind was refused earlier in the same pass: the other failure then decides, the refused kind keeps its mark, and the result carries nothing of the refusal" | `BW:341`: `retryOrGiveUp` without the data; `passEnded` is not reached, so no mark is removed | true |
| G-8 | "A pass in which a kind was refused never ends in `Result.success()`" | `BW:465-466`, `:513-528`: a failure, a retry, or a cancellation | true |
| G-8 | "A run can still return it in one case …" | `BW:626`, `:864-868` | true (read; no planned test has a first pass that noted a refusal) |
| G-8 | "the worker asks once more whether the job is cancelled … and then returns as follows, in a first pass and in a second alike" | `BW:514`; the second pass runs the same function | true |
| G-8 | (a) "A `MANUAL` run returns `Result.failure()`, at every attempt and whether the refusal is new or known, and asks for no retry … the other kinds are backed up first" | `BW:517-520`, reached at the loop's end only | true |
| G-8 | (b) "Every other run (`INCOMING`, `REGULAR`, and `BROADCAST_INTENT` too …) asks for a retry under INV-3, which gives `Result.retry()` at attempts 0 to 3 and `Result.failure()` from attempt 4 on" | `BW:527`; `Retry:29-36` | true |
| G-8 | (c) "such a run at attempt 0, in which every kind that was refused in the pass was already marked when the run began its work, returns `Result.failure()` at once" | `BW:521-525`; `knownAtStart` is set once, at `BW:205` | true |
| G-8 | "The failures of (a), (b) and (c) carry the same data, in (b) in place of the reason `backoff_cap_exceeded`" | one `refusalData()` (`BW:516`); `Retry:36` | true |
| G-8 | "under `failure_reason` the reason `message_refused`; under `refused_kinds` the refused kinds, as `DataType` names in the worker's order, joined by commas (`SMS,CALLLOG`)" | `BW:537-538`, `:737-739`; the map is an `EnumMap`, so its order is that of `DataType` | true |
| G-8 | "under `refused_text` the server's filtered text … for the first refused kind in that order. That key is absent when the reply for the first refused kind had no text, also when the reply for a later kind had one" | `BW:539` | true |
| G-8 | "The data hold nothing else of the server's, no folder name and no account name" | three entries, no other (`BW:535-541`) | true |
| G-8 | "A retry carries no data" | `Retry:32` | true |
| G-8 | "For periodic work WorkManager records no failure … and … keeps no data of one" | WorkManager | not decidable (the contract says: the story's reading) |
| G-8 | "INV-3 does not change: the cap decides, as before, where a run asks for a retry, and it refuses no start" | `Retry:29-36`: one more argument with a default | true |
| G-8 | The marks: "One stored boolean for each kind (`backup_refused_SMS`, `backup_refused_MMS`, `backup_refused_CALLLOG`, in the app's settings file, beside the watermarks)" | `Marks:324-328`; the default preferences (`Preferences.java:67`, `:73`) | true |
| G-8 | "A mark says that a message of the kind was refused, and nothing else" | a boolean (`Marks:342`) | true |
| G-8 | "written at every refusal that the worker notes (not at one that arrives while the run's job is cancelled), by every type of backup, a `MANUAL` one too" | `BW:434` stands before `BW:435`; `holdBack` asks no type | true |
| G-8 | "removed when a pass that ended without another failure has gone through the kind …, also when the query returned none" | `BW:499-502`; three calls (`BW:326`, `:465`, `:642`) | true (S-3 on what shows it) |
| G-8 | "Reset and the removal of the account remove all marks" | `Marks:390`; `activity/fragments/MainSettings.java:82`, `:94` | true |
| G-8 | "A kind that a pass did not query keeps its mark: one that the limit per backup left out, and one that is switched off" | O-1 | true |
| G-8 | "read once in a run, when it begins its work (after its wait for a turn, if it had one: Rule 9), and they decide (c) and nothing else" | `BW:205`, the one reader in `app/src/main` (search), in `backUpAtItsTurn`, behind the wait and the second look at the setting (`BW:197`) | true (S-3) |
| G-8 | "No mark keeps a kind out of a run: every backup queries every enabled kind, as far as a limit per backup lets it" | the marks are read at `BW:205` only, for `knownAtStart` | true |
| G-8 | "A Skip, a restore and a run that ends because auto backup is off read no mark and write none" | a Skip goes to `backUp` (`BW:154`) and to `executeSkip`; `BW:143` and `:197` return before `BW:205`; `RestoreWorker.kt` is not edited | true |
| G-8 | Limit (1) | `BulkFetcher.java:29-33` | true |
| G-8 | Limit (2): a known refusal at attempt 1 or later gets the retries of (b); after four stops the first refusal ends one-time work as failed, with the refusal's data | `BW:521`, `:527`; `Retry:31-36` | true |
| G-8 | Limit (3): a replacing quiet backup starts at attempt 0 and finds the mark | the mark is in the settings; that a replacement starts at attempt 0 is WorkManager's | not decidable (the contract says: derived, not run) |
| G-8 | Limit (4): the schedule "Never" | the scheduler, not edited | not decidable (derived) |
| G-8 | Limit (5): Android's backup carries a mark; a changed server keeps it | nothing but `Marks:347-357` and `:390` removes one | true (the backup rules were not read again) |
| G-8 | Limit (6): "A kind whose rows could not be read comes back from the fetch as a kind without rows, so it counts as gone through" | `BackupItemsFetcher.java:410-415` returns an empty cursor; `Cursors:74-76` | true |
| G-8 | Limit (7): the mark of a refused MMS of the same second goes "also when another kind is refused in that pass" | `BW:876` | true |
| G-8 | Limit (8) | no reader but the screen's view model | true |
| G-8 | "What this bullet rests on": the figures of the probe | the plan's section 13 | not repeated here |
| G-9 | "In the second pass every `MailException` but a refused message reaches that catch" | `BW:433` inside `BW:639`; `BW:645` | true |
| G-9 | "caught inside the upload loop by its type, which only the upload throws, in both passes" | `BW:433`; one construction (`Adapter:218`) | true |
| G-9 | "While the run's job is cancelled it ends the run as a cancellation there, after the one warning that names it, and its kind is neither noted nor marked" | `BW:434`; `WC:50-59` writes the warning and throws | true (W14 asserts the end and the marks, not the warning) |
| G-9 | "the loop asks for a cancellation before every further row, the rows that it passes over included" | `BW:405` stands before `BW:410` | true |
| G-9 | "the worker asks once more before it returns the refusal's result: a run whose job is cancelled by then ends as a cancellation and returns no `Result`, and the marks that it has written stay" | `BW:514`; nothing removes a mark on that way | true |
| G-10 | "of a failed backup that it started and still observes it compares the result's `failure_reason` with `message_refused`, and when the two are equal it reads the refused kinds and the server's filtered text from the result's keys" | `VM:254-255`, `:280-287` | true |
| G-10 | "gives the screen's error state an exception of the app's own that carries them; the status row then names the kinds … and gives the server's words" | `VM:286`; `Row:425-428`, `:443-452` | true |
| G-10 | "Nothing else of a failed backup's result is shown: the reason of every other failure is only compared, and the worker's general failure reason … is never shown" | `VM:281-283` | true |
| G-10 | "shown only if the screen that started the backup is still open when the backup ends, and it is gone once the process has died" | the observation of `VM` is not edited | true |
| G-10 | "A `MANUAL` attempt in which a connection error decided asks for a retry at attempts 0 to 3 and shows nothing new" | `VM:270` (`else -> null`) | true (read; not run) |
| G-10 | "The end of any other run … is not observed" | not edited | true |
| G-11 | The status line of the notes | none | document |
| G-12 | "story U-088 does not edit that file" (the scheduler port) | no edit under `scheduler/` | true |
| G-13 | The note of 2026-12-26 | as G-8 to G-10 | true |
| Q-1 | "the worker opens the message's folder itself and then asks once more whether the run's job is cancelled, right before the upload" | `BW:430-431`; the seam's own opening gets the folder the adapter has (`Adapter:448-457`), so nothing is sent between the check and the upload | true |
| Q-1 | "A cancel that has reached the job by then begins no upload: the run ends as a cancellation there, and nothing of the message has been sent" | `BW:431` throws the job's cancellation; no typed catch takes it | true |
| Q-1 | "an opening of a folder that itself outlasts the 2 s is cut before an upload has begun" | `WC:92-110`; the `MailException` of `BW:430` reaches `BW:336-339` | true |
| Q-2, Q-3 | What the measured pass means with the check | a device | not decidable; nothing in the code contradicts it |
| Q-4 | "one planned test of the app with a transport double that waits in the opening of a folder … nothing with real sockets" | the plan's F-8 (C1) | true |
| Q-5 | The changelog's entry: "right before each upload, when the message's folder is open" | `BW:430-432`, for every message | true |

**The unchanged rules of `C4`.**

| Rule | Planned code | Verdict |
|------|--------------|---------|
| INV-3 | `Retry:29-36`: the same reckoning; a restore passes no data | holds |
| Rule 4b: an automatic run that starts, or whose turn comes, while auto backup is off ends "without reading messages or connecting" | `BW:143`, `:197` stand before `BW:205` | holds |
| Rule 7 (`cancel` is structured) and Rule 8 (`scheduleManual`) | no edit under `scheduler/` | hold |
| Rule 9: one backup at a time; the turn covers the whole work | `BW:205` stands inside the turn (`BW:163`); `BackupTurn.kt` is not edited; a refused quiet run returns its result and so gives the turn back before its retry | holds |
| "Cancellation is terminal, not failure" | the checks at `BW:405`, `:431`, `:434`, `:514` | holds |
| "A cancel and a system stop end differently" | not edited; limit (2) of the new bullet follows from it | holds |

### 2.3 CNTR-MODERNIZATION-006 (edits J-1 to J-3)

| Edit | The sentence, in short | Planned code | Verdict |
|------|------------------------|--------------|---------|
| J-1, J-2 | Front matter; the version line | none | document |
| J-3 | "until then the error state of every failed backup carries a plain `MailException`" | `VM:252-254` at HEAD | true (HEAD) |
| J-3 | "`MainViewModel` emits a `BackupState` with `state == ERROR` whose `exception` is the app-owned `service.exception.RefusedBackupException`" | `VM:254-255`, `:286`; `ScreenEx:19` | true |
| J-3 | "It carries the refused kinds (`DataType`, in the worker's order) and the server's filtered text for the first of them, or null" | `ScreenEx:20-27`; `VM:284-286` keeps the order of the result's list | true |
| J-3 | "its own message is fixed words" | `ScreenEx:24` | true |
| J-3 | "Its `errorResourceId()` is the general error text, so `State.getErrorMessage()` says "Error" and nothing of the server's" | `ScreenEx:30-32`; `State.java:49-50`; `strings.xml`, `status_unknown_error` | true |
| J-3 | "every reader of the state but the status row shows it as any other error" | the readers of the state's exception in `app/src/main` are the status row and `MainActivity.java:318` (a missing permission); searched | true |
| J-3 | "The status row makes its own sentence of the two values: the kinds in brackets, by the names the app has for them …, and the server's text as an argument of that sentence, as plain text; or it says that the server gave no reason" | `Row:425-428`, `:443-452`; `strings.xml:73-74` | true |
| J-3 | "No field, constructor, method signature or `SmsSyncState` value changes, and `State` is not edited" | no edit under `service/state/` | true |
| J-3 | "emitted only for a backup that the screen started and still observes when it ends; it lives until the next state is emitted, and no longer than the process" | the observation and the repository are not edited | true |
| J-3 | "at attempts 0 to 3 the attempt asks for a retry, no error state is emitted, and the status row keeps its last progress text" | `VM:270` | true (read; the contract says: not run) |
| J-3 | "An automatic backup's refusal has no state here" | the view model observes the work it started only | true |
| — | "Automatic backups are not shown" (unchanged) | not edited | holds |

### 2.4 The designs (edits L-1 to L-4, O-1 to O-4)

| Edit | The sentence, in short | Planned code or test | Verdict |
|------|------------------------|----------------------|---------|
| L-1, O-1 | Front matter | none | document |
| L-2 | `appendMessages` throws "also when the server refuses a message (then its subtype `MessageRefusedException` …)" | `Adapter:216-219` | true |
| L-3 | The row for `RefusedAppend`: one place in the adapter; the new type "(a `MailException`; carries the reply's free text, filtered for display, or none)"; the worker's loop, by type | as E-4 | true |
| L-4 | "from CNTR-MODERNIZATION-007 v5 also `MessageRefusedException`" among the `LocalizableException` subtypes | `Refused:32` | true |
| O-2 | The INV-3 row: "a run that ends on nothing but messages the mail server refused is the exception" | `BW:527` with the data; W3 | true |
| O-3 | Through the real worker, adapter and library: what a run does after a refused SMS (`MANUAL`, `REGULAR`), a refused MMS, a refused call, every kind, a refusal instead of the go-ahead; what is stored; the next backup | K1 to K7 | planned as described |
| O-3 | "a connection that ends, a refused search …, a reply that cannot be read and a folder that cannot be opened end the run …, and a connection that ends after a refusal decides the result" | K8a to K8e | planned as described |
| O-3 | The results (a), (b), (c) with their attempts and types; a known refusal of one kind beside a new one | W1 to W5 | planned as described (attempts 0, 2, 5; 0 to 3 for the three quiet types; 4 and 64 for `REGULAR`; 0 and 1) |
| O-3 | The marks: written, removed (also without rows and in a second pass), kept at a limit, "forgotten by `clearLastSyncData()`"; "no mark keeps a kind out of a run" | W6, W7, W20, W8, W9, W10 | planned as described |
| O-3 | A refusal in a second pass; a refused login, a connection error and a cancel after a refusal; a refusal in a cancelled run | W11, W12, W16, W13, W14 | planned as described |
| O-3 | "the data of a `MANUAL` run's failure hold the reason, the kinds in order and the text of the first, and nothing else, and stay under 1,000 bytes …" | W17 (its helper lists every key of the data) | planned as described |
| O-3 | "a refused call-log entry has no calendar entry" | W18 | planned as described |
| O-3 | "Through the port: the subtype, and the cases of the filter (two of them on the filter alone)" | X1 to X10 (X9, X10 on the filter) | planned as described |
| O-3 | The screen: the kinds and the words; no reason; three other failed backups, a failure without data and a failed restore; the real worker | S1 to S5 | planned as described |
| O-4 | The paragraph of 2026-12-26 | as G-8 | true |

## 3. The other direction: what the planned code does at these boundaries that no contract sentence covers

Searched for in the clone's diff of `app/src/main` and `k9mail-vendored`.

| What | Where | A contract sentence? |
|------|-------|----------------------|
| Three preference keys | `Marks:324-328` | yes: `C4`, "The marks", by name |
| One failure reason and two result keys | `BW:737-741` | yes: `C4`, by name and value |
| Two public exception types of the app | `Refused`, `ScreenEx` | yes: `C7`, the hierarchy; `C6`, Error Handling |
| The library's exception made public, with a nested public type | `Neg` | yes: `C7`, the translation table and the note of open code |
| Three public functions of the preferences class; `BackupCursors.queried()`; `retryOrGiveUp`'s third argument; `BackupAttempt` and `BackupWorker.attempt` | `Marks:331-357`; `Cursors:74`; `Retry:29`; `BW:124`, `:832` | none needed: none crosses a port. `BackupAttempt` is what story U-089 builds on; CR-025's hand-over lists it (B-2) |
| Four log lines at warning level: one at each refusal, with the port's exception and so the whole reply in its cause, and one at the end of a refused pass in three forms | `BW:490`, `:518`, `:523`, `:526` | none; no contract names a log line of the worker but the one warning in a cancelled run. The reply in the cause was in the log before, with the line "MailException — retrying" |
| The run's count "items to sync" falls by the rows that wait | `BW:435` | none (O-5) |
| Two English strings, in `values/` only | `strings.xml:73-74` | `C6` says what the row shows, not the ids |
| A changed default | none: `retryOrGiveUp` without the third argument returns what it returned (`Retry:36`) | — |
| A new permission, unique work name, dependency, manifest or build line | none | — |

**No boundary is crossed that a contract does not describe.** All eight contracts are `approved` (front matter read); the story names the three it crosses. CNTR-MODERNIZATION-005's sentence that a failed backup started by a broadcast "shows only in the log and in WorkManager's record" stays true (the record now also holds the refusal's data, for one-time work).

## 4. The marks of open code

Each thing the plan builds, and the note that says it is not built yet:

| The plan builds | The note at HEAD |
|-----------------|------------------|
| The library's type and its free text (U-1, F-3) | `C7`, "Code not yet at v5", point (1); DES-MODERNIZATION-009, the row of L-3 |
| The port's type and the filter (F-1, U-5) | the same note, points (1) and (2); DES-MODERNIZATION-009, L-2 and L-4 |
| The loop, the results, the marks (U-9 to U-20, N-2 to N-10) | `C7`'s note, point (3); `C4`, item K-7; DES-MODERNIZATION-005, O-2 to O-4 |
| The screen (U-21 to U-28, F-2, N-12) | `C4`, item K-7 ("`MainViewModel` reads nothing …"); `C6`, the head of the new bullet |
| The check before the upload (B-1) | `C4`, Rule 9, at three places; `C7`, "Rule 6 stands"; the two changelog entries of the part |
| The tests | `C4`, item K-7, last sentence; DES-MODERNIZATION-005, the head of the new row |

**Nothing the plan builds stands outside a note.** The script counts 11, 2, 7, 3 and 3 marks in the five documents (run), and none after the close-out (run in memory). The sentence of `C7`'s version line on the worker's catch is not in the note's list of affected places; the note's point (3) covers it.

## 5. The plan's sentences that disagree with the contracts and are to be amended

Known before this gate: rows 9 and 11 and 17 of section 11, the story's Term, the comment of `backupCursors` and the filter's javadoc (ruling 223 (1), (2); CR-025, hand-over 1 (d)). Marked **new** where this gate found the place.

| # | The plan's place | The plan's words | The contract's words | Finding |
|---|------------------|------------------|----------------------|---------|
| 1 | Head, line 21 (**new**) | "The end of a refused attempt is never a success." | `C4`: "A pass in which a kind was refused never ends in `Result.success()`. A run can still return it in one case …" | B-1 |
| 2 | Tool, `LOOP_DOC` (U-13), `BW:371` | "Such a run never ends in success ([endRefused])." | the same | B-1 |
| 3 | Section 11, row 9 | "Such a run never returns `Result.success()`." | the same | B-1 |
| 4 | Head, line 22; section 3.2, the table (**new**) | "removed when a backup has gone through the kind" | `C4`: "removed when a pass that ended without another failure has gone through the kind" | B-2 |
| 5 | Tool, `MARKS` (N-10), `Marks:317-318`, `:346` (**new**) | "until a backup has gone through the kind without a refusal"; "a backup has gone through them" | the same | B-2 |
| 6 | Tool, `ATTEMPT_CLASS` (N-4), `BW:828-830`, `:854` (**new**) | "A kind is "gone through" when the attempt queried it and went through every row … A kind that was refused, that the limit per backup left unqueried, or that the attempt did not reach is not gone through."; "ended without a refusal" | the same; CR-025, "What story U-089 must find", third row | B-2 |
| 7 | Section 11, row 9 | "A mark is removed when a run has gone through its kind" | the same | B-2 |
| 8 | Section 11, "At the close", item 4; section 12, hand-over 1 (**new** for the hand-over) | "the term "gone through" as #9 has it"; "the bullet of #9 and the changed known gap of #11" | CR-025's list for U-089: the two things about the record of an attempt; "Story U-089 does not derive the refused kinds from the marks"; the known gap now ends "story U-089 is to change that for automatic backups. No story owns the rest of this gap." | B-2 |
| 9 | Section 1, C2; section 11, "Contract gate"; the Verdict (**new**) | "with the sentences of section 11 … the searches of section 11, "before the build"" | CR-025's edits, which differ from section 11 in rows 3 to 6, 9, 10, 11 and 17 | B-3 |
| 10 | File F-1, `Refused:60` | "is cut, never inside a character" | `C7`: "no surrogate pair is split" | S-1 |
| 11 | Section 11, row 4 (**new** for "to 200") | "cut to 200 with an ellipsis as its last, never inside a character" | `C7`: "cut so that it has at most 200 and ends in an ellipsis"; the order of the three steps; Zs; the two stated limits of the user name | S-1 |
| 12 | Section 11, row 3 | "No other failure has that subtype: not an I/O error, not a refused `SELECT` or `NOOP`, and not the search …" | `C7` adds: every final reply that is not `OK`, also with another status word; "no other operation of the port throws it"; a reply that cannot be read; a refused login | B-3 (superseded) |
| 13 | Section 11, row 5 | "Each backup tries it again" | `C7`: "Every backup that comes as far as the message offers it again", with three limits | B-3 (superseded) |
| 14 | Section 11, row 6 | two ways without a throw | `C7`: a third (a run cancelled between two entries of one date); and what a refusal does in this gap, with the mark that goes | B-3 (superseded) |
| 15 | Section 11, row 9 | "and only then, the run … goes on"; "that failure decides the result by the rules above"; "`backup_refused_<kind>`" | `C4`: "while the run's job is active"; "decides the result of the run as it does in a run without a refusal"; the three keys by name; when the marks are read; a kind that is switched off | B-3 (superseded) |
| 16 | Section 11, row 10 | (adds three sentences) | `C4` also corrects "In the second pass every `MailException` reaches that catch" and adds "the marks that it has written stay" | B-3 (superseded) |
| 17 | Section 11, row 11 | "Every other reason is not read" | `C4`: "the reason of every other failure is only compared" (the plan's own `VM:281` reads it) | B-3 (superseded) |
| 18 | Section 11, row 15 (**new**) | three test classes | CR-025, Z-9: four classes, 47 tests | C-3 |
| 19 | Section 11, row 16 | "What must end within the 2 s is then the upload and its confirmation, counted from a cancel that comes after the check." | `C4`: "An upload is therefore part of that rest only for a cancel that comes after this check, and an opening of a folder that itself outlasts the 2 s is cut before an upload has begun." | B-3 (superseded) |
| 20 | Section 11, row 17 | "which the device check measured at 2.1 to 3.0 s with its upload" | `C4`: "That measurement is of the whole pass, the opening of the folder and the upload together." | B-3 (superseded) |
| 21 | Section 11, row 18 (**new**) | "it is built (BUG-057, AC-1)" | `C4`: "it is part of v8 (BUG-057, AC-1; not in the code until story U-088 is done with that part)" | B-3 (superseded) |
| 22 | Section 11, "Checked and not untrue" (**new**) | the list | CR-025 found three more sentences untrue after the story: `C4`, "as every mail failure there does" (G-7) and "In the second pass every `MailException` reaches that catch" (G-9); `C7`, Rule 7, "held back as behind a message that the server refuses every time" (E-16); and two rows of DES-MODERNIZATION-009 (L-2, L-4) | B-3 (superseded) |
| 23 | Section 3.7, the row "Change record" (**new**) | "they go; CNTR-MODERNIZATION-004, Rule 9, keeps "it is not built (BUG-057)"" | at HEAD the part is in the contracts; ruling 223 (6): a correction record | S-4 |
| 24 | Section 8, the third list (**new**) | eight items | CR-025, Z-3 and Z-6: the longer list | S-2 |
| 25 | Section 10, step 3 (**new**) | what is read in the device log | CR-025, Y-4: "where the tap fell (before the pass, before the check or after it)" | S-5 |
| 26 | Section 14, Security; risk R8 (**new**) | "the user name out" | `C7`: the two stated limits | C-4 |
| 27 | Front matter; section 12, "In the texts"; hand-over 3 (**new**) | v4, v7, `70fb7261`; "section 11, #9, #11, #12"; "widens the contract's words only" | v5, v8, `44c94c51`; CR-025's G-8, G-10, J-3, O-3, O-4; the third way | C-3 |

**Read and found to agree with the contracts:** the plan's section 3.1 (the loop, the four functions, the traces, among them the row "a refusal in the second pass": "what the first pass noted is dropped and the second pass notes anew"), 3.3's three bullets on `failedOtherwise` and on what was queried, 3.4 (the rule of the filter: "cut to 199, or to 198 where 199 would split a pair"), 3.5, 3.6, 3.7's code and its "what the part does not do"; the comments of `holdBack`'s return, `passEnded`, `refusalData`, the constants, `failureOf`, `refusedDetails`, `ScreenEx`, `queried()`, `userName()`, the port's and the adapter's javadocs, and the entry in `NOTICE`.

## 6. The start condition, the close-out conditions and the searches

### 6.1 Step I0 on the repository at `44c94c51` (run)

| Check of I0 | Expected by the plan | Found |
|-------------|----------------------|-------|
| `git merge-base --is-ancestor 0846512f HEAD` | 0 | 0 |
| `git diff --name-only 0846512f HEAD` for the code paths | nothing | nothing |
| The record's `status:` | `implemented` | `status: implemented` |
| The tool's blob | `939b90be38838d892ae75265f4b3fe3f7c80890d` | the same |
| `state start` | 24 `ok` | 24 `ok` (in the clone) |
| U-085, U-086, BUG-051, BUG-049 | four times `done` | four times `done` |
| WorkManager | 2.9.1 | `app/build.gradle:155` |
| The count of tests at HEAD | 1116 | 1116 |
| "The searches of section 11, "before the build"" | — | **not in the plan (B-3)** |

### 6.2 CR-025's code searches, on the clone with the complete change (run)

| # | Text | Expected | Counted | Saved by the plan's step I6 |
|---|------|----------|---------|-----------------------------|
| 1 | `NegativeImapResponseException.RefusedAppend` | 2 | **2** (`Adapter:216`, `Folder:1199`) | yes |
| 2 | `catch (e: MessageRefusedException)` | 1 | **1** (`BW:433`) | yes |
| 3 | `new MessageRefusedException(` | 1 | **1** (`Adapter:218`) | yes |
| 4 | `REASON_MESSAGE_REFUSED` | 3 | **3** (`VM:281`, `BW:537`, `:737`) | yes |
| 5 | `KEY_REFUSED_KINDS` | 3 | **3** (`VM:284`, `BW:538`, `:739`) | yes |
| 6 | `KEY_REFUSED_TEXT` | 3 | **3** (`VM:286`, `BW:539`, `:741`) | yes |
| 7 | `"backup_refused_"` | 1 | **1** (`Marks:324`) | yes |
| 8 | `status_refused_details` in `res` | 2 | **2** (`strings.xml:73`, `:74`) | yes |
| 9 | `RefusedBackupException(` | 2 | **2** (`VM:286`, `ScreenEx:23`) | yes |
| 10 | `retryOrGiveUp(` | 6 | **6** (`BW:168`, `:341`, `:527`; `RestoreWorker.kt:189`, `:264`; `Retry:29`) | yes |
| 11 | `attempt.endPass(` | 1 | **1** (`BW:500`) | yes |
| 12 | `attempt.begin` | 2 | **2** (`BW:205`, `:626`) | yes |
| 13 | `U-088` in `NOTICE` | 1 | **1** (`:27`) | yes |
| 14 | `BUG-057` | 1 with the part | **1** (`BW:426`) | yes |
| 15 | `transport.openFolder(` in `BackupWorker.kt` | 2 with the part | **2** (`BW:430`, `:580`) | yes |
| — | "Other languages" | nothing | **nothing** | yes |
| — | "Not touched" | nothing | **nothing** (none of those paths is in the clone's status) | yes |
| — | Count A | 10, 12, 20, 5, 1 | **10, 12, 20, 5, 1** | the totals for each class, from the test results |
| — | The count of tests | 1164 with the part | **1164** (1116 at HEAD) | yes |
| — | numstat: `ImapFolder.java`, `NegativeImapResponseException.java`, `K9MailTransport.java`, `MailTransport.java` | `3 2`, `43 1`, `19 3`, `8 5` | **`3 2`, `43 1`, `19 3`, `8 5`** | yes |
| — | `State.java` | nothing | **nothing** | by the status list |
| — | For U-089: `class BackupAttempt`; the three functions of the marks; the two fixtures | 1 line; 3 lines; at least one file | **1; 3; three files** | no (the orchestrator's, at the end commit) |

### 6.3 The 23 close-out conditions against the plan

| Edit | What the condition needs | In the plan? |
|------|--------------------------|--------------|
| Z-1, Z-2, Z-11 | Searches 2, 4 to 7, 10 to 12; "not touched"; 0 failed tests | yes (6.2; step I6) |
| Z-3 | 12, 20 and 5 tests in `RefusedKindsTest`, `RefusedBackupResultTest`, `RefusedBackupScreenTest`; the figures 79, 298, 698, 696; the log's sentence on AC-1 to AC-3; the device record, step 1 | yes: the classes and counts (F-5, F-6, F-7); section 13, probe 2; section 8, first sentence, word for word; section 10, step 1 |
| Z-3, its text | "every backup in them is one attempt at attempt 0, and one test runs two backups"; (a) at 0, 2 and 5; (b) at 0 to 3 for three types, 4 and 64 for `REGULAR`; (c) and attempt 1; the data of a `MANUAL` run's failure under 1,000 bytes | yes: K's one helper (`RefusedTestAttempt(harness, type, 0, …)`), K7; W1; W2, W3; W4; W17 |
| Z-4, Z-5, Z-12 to Z-14 | Searches 1, 3, 13; the four numstat pairs | yes (6.2) |
| Z-6 | 10 and 12 tests; the scripted server, unencrypted, `LOGIN`; the cases of the filter it lists; four characters of Latin-1 in one test | yes: X1 to X10 match the list one by one; X3 sends four such characters |
| Z-7 | Searches 8, 9; "other languages"; `State.java` unchanged; 5 tests | yes |
| Z-8 | Z-1 to Z-7 applied | the script |
| Z-9, Z-10 | 47 tests in four classes; 1116, then 1163 or 1164; the added tests by name in the log; the log's sentence on AC-12 | yes (section 8) |
| Y-1 to Y-3, Y-5, Y-6, Y-8 | Searches 14, 15; one test in `CancelBeforeUploadTest`; the story's notes on ruling 221 | yes |
| Y-4 | The device record, step 3: three tries, each stopped within the first second, the time of the tap, where the tap fell, whether a line for a stored message follows; the label not read | the three tries, the first second and the label: yes. **How "where the tap fell" is told: not said (S-5)** |
| Y-7, Y-9 | One test, with a transport double and no socket, that passed; the log's sentence on BUG-057, AC-1 | yes (F-8; section 8) |

**No condition is one the plan cannot meet.** One (Y-4) needs words the plan's device step does not yet have.

## 7. The stories that follow

- **U-089.** What it must find is in CR-025's list. The code has all of it (6.2, last row). The comment it will read is not yet right (B-2).
- **U-073.** The type and its free text are two changes of the vendored library, listed in `NOTICE`. `C7` binds a new adapter to the type; the text may be null.
- **BUG-052, BUG-053, BUG-057, BUG-058.** As CR-025's hand-overs 4 to 7 say. Of BUG-057 the plan builds AC-1 and IC-1 (`BW:430-432`) and names the edits of AC-6 (one ordered check, one expected call list of three lines).

## 8. Not verified

- **No test of the app was run, and the app's planned code was not compiled by me.** That the code and the tests compile, that 31 tests fail first, that 16 are guards and that the 41 injected faults are found as stated are the plan's statements. I did not derive any expected failing set.
- **Every statement on the worker, the adapter and the screen is by reading** of the clone with the plan applied. The two probes ran the filter alone and the library's parser with the planned type; neither ran the adapter, a socket or the worker.
- **The probes ran on a desktop JDK 25.** Which class a character has is the runtime's table. On Android only the first 256 code points can come from the library today (one character for each byte); for those the classes were counted on the desktop and are as the contract lists them. Not run on Android.
- **That `decodeUri(…).username` gives the account's user name for the owner's kind of account** was read in the adapter's new function only; the library's decoder was not read.
- **The fixtures of the tests** (`LateSmsHarness`, `RecordingTransport`, `RetryCapRun`, `TurnBench`, the scripted server and its eight edits) were not read; the tests were read for what they assert, not for whether they pass.
- **The injections, the coverage figures, the judge of the tool and the shell blocks of section 7** beyond the checks of I0 and the searches of I6.
- **WorkManager:** what it does with the data and the attempt count of periodic work, that a replacement starts at attempt 0, and that a failed one-time work keeps its output for the view model. The scheduler's code was not read (the depth check's part).
- **The approved corpus was not read in full.** Read in full: the three contracts, the story, CR-025's edits. DES-MODERNIZATION-005 and -009: the rows that CR-025 changed, as the script found them applied. The five other contracts: their status and a search. REQ-MODERNIZATION-020: its note on overlapping operations, fact 14 and AC-19 (Android's own backup), by a search. The other 26 requirement files and 12 designs were not opened; a search of both folders for `type: standard` finds nothing.
- **CR-025's close-out texts** were held against the planned tests clause by clause (2.4, 6.3); the record's own reasoning on the queries for MMS and the call log, and on the app's backup rules, was not repeated.
- **The device step** and everything on a device.

## Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| The common ground for the three gates | the orchestrator's brief | Sources, limits, how to judge |
| The plan (blob `f29fe1f8…`) | `sdlc/artifacts/build/sprints/sprint-025/U-088/plan.md` | Head; sections 1 to 4; F-1 to F-8; the tool's lists N, U, B; sections 6 to 15 |
| Story U-088 | `sdlc/artifacts/build/sprints/sprint-025/U-088-a-refused-message-holds-back-only-its-own-kind-and-the-owner-is-told.md` | In full: criteria, limits, assumptions, rulings 221 to 223, the two addenda |
| CR-025 | `sdlc/artifacts/build/change-records/CR-025-a-refused-message-holds-back-only-its-own-kind-before-u-088.md` | The rounds; "Against the plan's proposed texts"; every edit; the close-out with its conditions; the script; the reading of the contracts; hand-overs; scope concerns; "Not verified" |
| CNTR-MODERNIZATION-007 v5 | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-007-mail-transport.md` | In full |
| CNTR-MODERNIZATION-004 v8 | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` | In full |
| CNTR-MODERNIZATION-006 v1 | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-006-sync-state-repository.md` | In full |
| CNTR-MODERNIZATION-001, -002, -003, -005, -008 | `sdlc/artifacts/design/contracts/` | Status; a search |
| DES-MODERNIZATION-005, -009 | `sdlc/artifacts/design/modernization/` | The rows of CR-025's edits L and O, as applied |
| REQ-MODERNIZATION-020 | `sdlc/artifacts/requirements/modernization/REQ-MODERNIZATION-020-backup-completeness-for-late-visible-messages.md` | Status; the note of 2026-12-24; fact 14; AC-9, AC-11, AC-19 (by a search) |
| BUG-057 | `sdlc/artifacts/stories/BUG-057-a-cancel-during-the-first-message-of-a-backup-can-leave-a-second-copy.md` | AC-1 to AC-6, IC-1 |
| BUG-049's contract verification | `sdlc/artifacts/build/sprints/sprint-025/BUG-049/contract-verification.md` | The form |
| `BackupWorker.kt` (in full at HEAD; the diff and the changed parts in the clone), `WorkerRetry.kt`, `WorkerCancellation.kt`, `BackupCursors.java`, `BulkFetcher.java` (in full); `BackupItemsFetcher.java` (`:66-100`, the catches) | `app/src/main/java/com/zegoggles/smssync/service/` | The worker |
| `K9MailTransport.java` (`:80-700`), `MailException.java`, `MessageRefusedException.java` (as planned) | `app/src/main/java/com/zegoggles/smssync/mail/transport/` | The adapter, the types |
| `DataTypePreferences.java` (`:20-66`, `:316-380`, and as planned), `Preferences.java` (by a search) | `app/src/main/java/com/zegoggles/smssync/preferences/` | The marks, the enabled kinds |
| `MainViewModel.kt` (`:120-320`), `StatusPreference.java` (`:184-262`, `:386-432`), `fragments/MainSettings.java` (`:72-98`), `State.java`, `BackupState.java` (`:40-65`), `DataType.java`, `strings.xml` (by a search) | `app/src/main/…` | The screen |
| `ImapFolder.java` (`:1140-1300`), `ImapResponseParser.java` (`:55-204`, `:445-455`), `NegativeImapResponseException.java` (HEAD and as planned) | `k9mail-vendored/` | The refusal below the port |
| The class files of the last build of the vendored module | `k9mail-vendored/build/` | The parser probe |

### Phase Completion Report of iteration 1 (superseded by the one at the end of this file)
---
story_id: "U-088"
phase: "plan-gate/contract-verification"
verdict: "FAIL"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-088/contract-verification.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "Iteration 1 on plan blob f29fe1f8 and the contracts as CR-025 left them at 44c94c51. The planned code breaks no sentence of CNTR-MODERNIZATION-007 v5, -004 v8 or -006 and does nothing they forbid (167 rows checked; none untrue). Three Blockers, all in the plan's words: B-1 'never a success' said of a run and an attempt (the plan's head, row 9, the comment of backupCursors); B-2 'gone through' without 'in a pass that ended without another failure' (the plan's head, two comments the tool writes, among them the one story U-089 reads, and the hand-over to U-089); B-3 start condition C2 names searches the plan does not have and sentences the contracts do not have (5 of 69 found). Five Shoulds, four Coulds. CR-025's script: applied and closeout end in bad 0. The plan's tool applied in a scratch clone; all fifteen close-out searches, count A, 1164 tests and the four numstat pairs counted as expected; all 23 close-out conditions can be met, Y-4 needs words for the device step. Two probes run outside the app (the filter; the library's parser with the planned type). No test of the app run; the app's planned code not compiled by this gate."
---

## Phase Completion Report
---
story_id: "U-088"
phase: "plan-gate/contract-verification"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-088/contract-verification.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "Iteration 2 on plan blob 817d5090 (Amendment A1; tool 36f0258c) and the contracts as CR-025 left them at 44c94c51. The three Blockers and five Shoulds of the first round are cured: all 27 places have the contracts' words or point to CR-025; a search for 30 old forms finds none that is wrong where it stands. The amendment changed comment lines only in four main files (compared with the first round's clone), so the 167 rows of the first round stand, none untrue. Step I0's start checks, run as written, print status implemented, the five blobs of C2 and nothing before documents-end. CR-025's fifteen searches, count A (10, 12, 20, 5, 1), 1164 tests and the four numstat pairs counted unchanged on a fresh clone with the amended tool; the device step now has the words Y-4 needs. No new Blocker or Should; two Coulds (C-5 'until Reset or the removal of the account'; C-6 a bracket on W19) and four Observations (an addition to Z-3 at the close; a try recorded as 'not told' and Y-4). No test of the app run; nothing compiled; the new injections and the steps' commands not judged here."
---
