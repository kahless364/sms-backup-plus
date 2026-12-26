---
artifact_type: plan   # the value every other plan of this sprint and the framework's template carry
story_id: "U-088"
gate_id: "planning"
checkpoint: "planning"
verdict: "PASS"
agent: "Solution Architect"
timestamp: "2026-12-26T11:16:09Z"
iteration: 1
amendment: "A2"   # after the build's stop at injection M-14 (run 19, row D4); ruling 226: M-14's expected set and the tool's judge; no test, wait, code or pristine copy changes. A1: ruling 224
base_commit: "44c94c51"   # CR-025 implemented (documents only); the code is as at 0846512f
contracts_verified:
  - CNTR-MODERNIZATION-007   # v5 (CR-025): held against the planned code sentence by sentence by the contract verification; for A1 read in the sentences that gate cites
  - CNTR-MODERNIZATION-004   # v8 (CR-025): the same
  - CNTR-MODERNIZATION-006   # v1, amended in place by CR-025: the same
risks_identified: 15
---

# Implementation Plan: U-088 — A Message the Mail Server Refuses Holds Back Only Its Own Kind, and the Screen Gives the Server's Reason

**The loop.** `backupCursors` keeps its one loop over all rows of all kinds. Only around the upload of a message it now catches one type, the port's new `MessageRefusedException`. A call of it is a **pass**: a run has one, and a second one when its first meets a refused XOAUTH2 login and the token is renewed. On that catch nothing is recorded for the message (Rule 6 stands), the kind is noted for the pass and marked for what follows, and the loop goes on: no further row of that kind is converted (the cursor is moved through them, each still behind the loop's check for a cancellation), and the other kinds are backed up. Every other exception leaves the loop and ends the pass as today, also after a refusal: the connection error, the refused login or the cancellation then decides (WA-5).
**A pass in which a kind was refused never ends in success.** A run can, in one case: a first pass that noted a refusal and then met the refused XOAUTH2 login is followed by a second pass, which begins anew, offers every kind again and decides alone (CNTR-MODERNIZATION-004, Error Handling, "The result"). The end of such a pass: `MANUAL`: a failure at once with the reason `message_refused`, the refused kinds and the server's filtered text; no retry (PO-X). Every other type: a retry under the cap of INV-3 and, at the cap, a failure with the same data; but a first attempt whose refused kinds were all marked when it began fails at once and waits for the next trigger or period (WA-4).
**The state that remembers a refusal** is one boolean preference for each kind, `backup_refused_SMS`, `backup_refused_MMS`, `backup_refused_CALLLOG`, in the app's settings file beside the watermarks. It holds nothing of the message and nothing the server said. It is written when a kind is refused and removed when a pass that ended without another failure has gone through the kind, by Reset and by the removal of the account. No mark keeps a kind out of a backup.
**The new subtype.** The vendored `NegativeImapResponseException` becomes public and gets a nested `RefusedAppend`, thrown at the one place where a final reply to `APPEND` is not `OK`. The adapter catches it at one place, in `appendMessages`, and throws `MessageRefusedException` (a `MailException`) with the reply's free text, put through one filter. A refused search, `SELECT` or login cannot have the type.
**The screen.** A failed `MANUAL` backup whose result names `message_refused` gives the error state an app-owned `RefusedBackupException`; the status row shows "Error" and `The mail server refused a message (SMS). The server says: “Mailbox is full”. The next backup tries it again.`, or `… and gave no reason. …`. Two new English strings; no existing string changes. The worker's general failure reason is never shown.
**BUG-057's first criterion** is a part of its own (ruling 221): two lines in the loop, one test, one injection, two edits of existing tests, two runs of BUG-049's injections. `PART_B57 = False` in the tool and the deletion of the rows marked **B57** take it out.
**The tests:** 47 new ones for the story in four classes (1116 becomes **1163**): 31 fail first, 16 are guards; one more for BUG-057's part (**1164**). 36 injections for the story (33 before Amendment A1), one for the part, 7 of earlier items run again; every new test fails under at least one. **51 Gradle runs in three developer sessions** (17; 18, with M-14 twice and the stop of Amendment A2 between; 16); 46 without the part.
**What was done for this plan** (section 13): every edit of this plan was applied to a clone of the repository by the plan's own tool, and the blobs in the tool are those of that clone. The changed and new main files and all new and changed test files were **compiled** there, with the Kotlin compiler 2.4.21 and the JDK 25 against the class files of the last build; each of the 44 injections was applied, and each injected file compiled (for Amendment A1 all of it again, in a fresh clone of `44c94c51`). The filter and the library's parser were **run** on 20 replies. The size of the failure's data was **run** with WorkManager's own `Data` class. **No test of the app was run for the plan:** every "fails first" and every expected failing set is derived by reading, and is named so. **Since then the build has run** (the developer's log; Amendment A2): runs 1 to 18 as planned, and run 19, M-14, whose set was wrong.

Short names: `IMAP/` = `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/`; `Folder`, `Neg`, `Parser` = `IMAP/ImapFolder.java`, `IMAP/NegativeImapResponseException.java`, `IMAP/ImapResponseParser.java`; `Adapter`, `Port`, `Refused` = `K9MailTransport.java`, `MailTransport.java`, `MessageRefusedException.java` in `app/src/main/java/com/zegoggles/smssync/mail/transport/`; `BW`, `WC`, `Retry`, `Cursors` = `BackupWorker.kt`, `WorkerCancellation.kt`, `WorkerRetry.kt`, `BackupCursors.java` in `app/src/main/java/com/zegoggles/smssync/service/`; `Marks` = `preferences/DataTypePreferences.java`; `VM`, `Row` = `activity/MainViewModel.kt`, `activity/StatusPreference.java`; `Server` = `app/src/test/java/com/zegoggles/smssync/mail/transport/ScriptedImapServer.kt`. Line numbers of code are those of `0846512f`, which is the code of HEAD `44c94c51`. "Kind" = a `DataType`. Every statement about the code says how it is known: **read**, **traced** (followed call by call), **compiled**, **run** (in the scratch folder, outside the app), or **derived** (reasoned, not run).

## Amendment A1 (2026-12-26)

After the plan gates' first round on blob `f29fe1f8` (plan review FAIL, contract verification FAIL, depth check PASS) and ruling 224. **No behaviour of the planned production code changes:** comments, one javadoc, the wait and one fixture of the tests, one assertion, three injections, the steps' commands, and words. HEAD is `44c94c51`: CR-025 is applied, CNTR-MODERNIZATION-007 is v5 and CNTR-MODERNIZATION-004 v8.

| Gate | Id | What was done | Where |
|------|----|---------------|-------|
| Plan review | B-1 (a) | Section 11 no longer proposes texts: it points to CR-025 and lists what the record did otherwise. "Gone through" is handed to U-089 in the record's words | 11; 12, hand-over 1 |
| | B-1 (b) | The comment of `backupCursors`: a pass with a refusal never ends in success; the one case in which a run can | U-13; 3.1 |
| | B-1 (c) | "For the rest of the pass" in the three comments; the port's javadoc: "any other failure ends the pass". Its count of lines is kept, so the file's pair stays `8 5` | U-13, U-14, U-7 |
| | B-1 (d) | The filter's javadoc: at most 200 units; no surrogate pair is split | F-1 |
| | B-1 (e) | The comment of `BackupAttempt`: gone through only in a pass that ended without another failure; after a second pass the values are that pass's alone | N-4; 3.3 |
| | B-2 | Each step has its repeat as commands, with `-r2` names and without the tool's edit steps; `BASE` names the baseline; `newm` (new missed lines) and `pris` have the condition `cov` has; the `-r2` files are in the list | 7; 8; D5, D16 |
| | S-1 | The screen tests wait `3 * TURN_LIMIT_MS`; message, fragment and texts follow (S5 waits 30 s where it fails this way) | F-7; 6; the tool's `NEVER_ENDS` |
| | S-2 | One assertion on the counts a refused run publishes, in K1 and K2, through the fixture `RefusedTestAttempt`, which now records them; injection M-36 | F-5, F-6; 6 |
| | C-1 | The totals are those the plan review counted with JaCoCo's analyser; another total is a stop | 7, "Coverage"; D9 |
| | C-2 | Row D11 names "has ended within" | 9 |
| | C-3 | Injections M-34 (for W14) and M-35 (for X10); no guard is left without one | 6 |
| | C-4 | The fragment is `MailException: <none>` | the tool's `NOT_THE_TYPE` |
| | O-1 | Front matter, section 11 and the references name v5, v8 and `44c94c51` | head; 11 |
| | O-2, O-3, O-4 | Noted with W13, with M-14 and with R-49-14 | 6 |
| | O-5 | Noted: a recording double sees two `openFolder`; the real adapter sends nothing more | 3.7 |
| | O-6 | A kind that is switched off keeps its mark: in "The marks" and in the hand-over to U-089 | 3.2; 12 |
| | O-7 | No change: row D6 stops before `save` can judge an older run | 9 |
| Contract verification | B-1 | As plan review B-1 (a) and (b); the head says it of a pass | head; U-13; 11 |
| | B-2 | The six places: the head, 3.2's table, the comments of the marks (N-10) and of `BackupAttempt` (N-4, also at `successful`), section 11, the hand-over | head; 3.2; 3.3; N-4, N-10; 11; 12 |
| | B-3 | C2 names CR-025 as applied at `44c94c51` and is checked at I0 by the record's status and the five documents' blobs | 1; 7, I0; D1 |
| | S-1 | As plan review B-1 (d); "cut to 200" is gone with section 11's row 4 | F-1; 3.4 |
| | S-2 | The log's third list has the record's items of Z-3 and Z-6 | 8 |
| | S-3 | Cure (b): the two clauses of "The marks" that no test shows are named as read, here and for an addition to Z-3 at the close. Cure (a), a further case in W19, is not taken (ruling 224 (8)) | 3.2; 8; 11 |
| | S-4 | Taking BUG-057's part out now also needs a correction record for CR-025's eight Q texts | 3.7; C4; D17 |
| | S-5 | The device step names the log lines by which "where the tap fell" is told, and when it is recorded as "not told" | 10 |
| | C-1 | Not built (ruling 224 (7)): a result without a kind the app knows. Named | 3.6 |
| | C-2 | `holdBack` and `endRefused` say "pass" too | U-17 |
| | C-3 | The stale references are corrected; the design's row names four classes (Z-9) | head; 11; 12 |
| | C-4 | The two stated limits of the user name: in the javadoc, in the risks and under Security | F-1; R8; 14 |
| | O-1, O-3, O-5 | In the plan's words now: a switched-off kind; the `finally` still closes the folder; the count is asserted | 3.2; 3.1; 6 |
| | O-2, O-4, O-6, O-7 | Noted, nothing to change in the plan | 11 |
| Depth check | S-1 | As plan review S-1 | F-7 |
| | S-2 | One row for the second tap, one sentence in the QA words, and "Not verified" 10 says what was read | 3.6; 8; 13 |
| | C-1 | A rotation: the row is drawn again from the repository's state; its own saved state does not run | 3.6 |
| | C-2 | "No row is converted; the cursor is moved through them" | head; 3.1; U-14; 14 |
| | C-3 | The quotation marks do not hold the text in | 3.4; R8 |
| | C-4 | Not built (ruling 224 (7)): a test of the second tap; handed to the later story on the screen | 12 |
| | C-5 | The cost for each schedule is cited as the depth check's reckoning | 14 |
| | C-6 | A stop at W19 names the line | D3 |
| | C-7 | The two small things of the text are named | 3.4 |
| | O-1 to O-9 | Noted in a list of their own; O-2 goes to BUG-051 by ruling 224 (9), O-6 to U-089 | 12 |

**What moved.** The blobs of every state from `tests` on, of F-1, F-4, F-5, F-6 and F-7, of the injected states and of the tool (section 5; all from the clone, for both states of the part). **What did not:** the design; every result of sections 3.1 to 3.7; the 48 tests' names and count (10, 12, 20, 5, 1); the 39 red and 3 red results; the expected sets of the 41 earlier injections, but for two fragments (`30000 ms`; `MailException: <none>`); the four numstat pairs and the fifteen searches that CR-025's close-out fixes (counted again on the clone: section 13).

## Amendment A2 (2026-12-26)

**What stopped.** The build ran session 1 as planned (runs 1 to 17: the gate, the red run with 39 of 72, the fix, the part's red run, the complete change with 1164 tests, M-1 to M-12, each matching). In session 2 the check and M-13 (run 18) were as planned. **M-14 (run 19) did not match:** `RESULT run=M-14 cases=62 expected-failures=1 DOES NOT MATCH` (`evidence/M-14.txt`). A_SAME failed with the planned text. Beside it X5 (`RefusalTextTest.userName_isReplacedInAnyCase_beforeTheTextIsCut`) failed at its second asserting line: `MailException: <none>` where the refusal's type was expected. The other 60 passed. The fault was restored, the tree is at the state `final`, the session stopped by row D4. **Ruling 226: the expected set was wrong, not the code and not a test.** HEAD is `9129eeda`, the build's `START`. Line numbers that this amendment names are those of the working tree at `final`.

**What was wrong, and why the reading missed it.**

1. **The sentence was untrue.** Risk R4 said: "The other tests open new connections (traced, not run)". The planner had followed A_SAME and the worker tests, where each backup has a transport of its own, and wrote the sentence for all. X2, X3 and X5 upload two to four times through one transport and one folder.
2. **The reading stopped at the server.** It said what the scripted server does with the text (it reads the lines as commands; a line without a blank ends the connection's thread) and did not follow the library on the other end of the same socket. Read now: the library writes a message's text in **four writes** (the header lines, the empty line, the body, the line end; section 6). The server's thread ends at the second and closes the socket. A write that comes after that can fail, and the upload then ends as an I/O error: a plain `MailException`, not the refusal. **So the fault can change every upload that a tagged reply other than `OK` refuses, the first one of a test too, and not only an upload that follows.**
3. **"Traced, not run" named no evidence for a behaviour of two threads.** A trace follows one order of events. Which thread is first here is not fixed.

**What the first run shows** (read for A2 in the run's result files, which still lie in the build folder; they are no repository files and the next Gradle run removes them; the developer's log has the same three counts):

- The error streams hold the server's exception at `ScriptedImapServer.kt:101` 11 times for X, 6 times for A and 10 times for K; none for W and S. The uploads that a tagged reply other than `OK` refuses, counted in the tests: 12 in X, 10 in A, 10 in K. **So once in X and four times in A the server's thread had not come to the text's empty line when the test's end closed its socket:** the server's thread is often behind the test's thread.
- In K the two numbers are equal, and K has accepted uploads of SMS, MMS and calls beside the refused ones: an accepted upload ends no thread.
- X's 11 exceptions stand on the connections 1, 1, 1, 1, 1, 2, 1, 2, 3, 1, 2, in the order they were written. If that is the order of the tests (as the result file lists them), X5 has the last two: its second upload had a connection of its own, and the library had read the refusal on it and was writing the text when the upload failed. That fits an I/O error in that write (point 2). **It is a reading of the stream's order, no proof:** the result file holds no stack of the `MailException`, and the library's log line for an I/O error is not in the output.

**Probe 3** (run for A2: plain sockets on the loopback address of this machine, JDK 25; no class of the app or of the library). A client writes the six header lines, the empty line, `text` and the line end in four writes; a server reads lines, answers each line that has a blank, and closes the socket at the first line without one; when the server's thread has ended, the client sends one more command and reads.

| Pause before the third and the fourth write | Rounds | The fourth write failed | The command after it |
|---------------------------------------------|--------|-------------------------|----------------------|
| none; the server reads through a buffer, as the scripted server does | 300 | 5 | an I/O error in all 300 (in 220 at its write, in 80 at its read; no line was read) |
| 200 µs | 300 | 295 | an I/O error in all 300 |
| 2 ms; 50 ms | 300; 40 | 300; 40 | an I/O error in all |
| none; the server reads byte by byte | 300 | 0 | an I/O error in all 300 |

A write after the server's close can fail on this machine, and how often depends on timing alone. A command that follows on the same connection always met an I/O error there; the library answers that by closing the connection and opening another (`Folder:130-139`, read).

**What changed.**

| What | Where |
|------|-------|
| **M-14's set:** one test must fail with the planned text (A_SAME); **23 tests may fail or pass**, each named with its reason; 38 must pass. What a test of the 23 does under this fault is **not determined**, and the plan does not predict it | 6, "M-14 under Amendment A2" |
| **The tool's judge** has a may-fail set for a run (`MAY`): a test in it may fail or pass; a failure outside both sets, or a required test that passes or fails with another text, is `DOES NOT MATCH`. The result line of such a run ends `may-fail=23 of-them-failed=n`. For such a run the judge also counts the server's exception in each class's error stream. S3 under M-12 keeps its form (it must fail, with any text): that form does not fit a test that may pass | T-1; 6 |
| **The 30 runs not yet run** (M-15 to M-36, MB-1, the seven runs again) were read again for the same mechanism and for sets that rest on timing or on a sentence without evidence. **No set changes.** One required failure rests on a race with about 0.48 s of room (R-49-14) and stays required; one sequence on the wire is read and was never run (M-27, K8c) | 6, "The runs not yet run, read again" |
| **M-14 is run again under a name of its own,** `inj M-14 M-14-a2`; the first run's files stay. Before it the session takes the tool out of this plan again, in place of the old file, and checks it. Session 2 goes on with the runs 20 to 35, session 3 has the runs 36 to 51 | 7 |
| Rows D1, D4 and D12; risk R4 corrected, R14 and R15 new; "Not verified" 1 corrected, 13 new; the files `S2b-check.txt` and `M-14-a2.txt`; the log's words for AC-8 | 9; 12; 13; 8 |

**What did not change:** no test, no wait, no limit, no line of code, no pristine copy, no blob of a state or of an injected file, no expected set but M-14's, no criterion of CR-025's close-out. The tool differs from A1's in the judge, the new table `MAY`, one name and one line of its head (40 lines more, 8 fewer); its blob is `4b7d489be9cc7253c5c8af7facc7c0f2c3388517` (A1: `36f0258c0b27e45da08403633f5e752358f13ea2`).

**The sets of M-1 to M-13 stand as run.** None of them rests on this mechanism: of the faults that were run, only M-5 edits a file of the library, and it changes which exception the parser throws, not what the library writes. Without M-14 the library writes a message's text only after a go-ahead, and the scripted server reads that text by its length, not line by line (`Server:140-141`, read). **Not seen:** the result files of those runs are overwritten, and the evidence files hold no error stream; that no server thread ended with the exception in them is read, and it agrees with K's count in run 19.

**What was run for A2** (scratch folder outside the repository; no Gradle, no test of the app; the repository was only read):

| | What | Result |
|---|------|--------|
| Probe 3 | above | the table above |
| The new tool on the repository's working tree, read-only, from a scratch copy | `u state final` | 24 lines `ok`, exit 0: the tree is at `final`, and the new tool states the same blobs as A1's |
| The new judge on the first run's result files (in the build folder), with a stand-in for Gradle's log (one line `exit=1`) | `u judge M-14 …` | `RESULT run=M-14 cases=62 expected-failures=1 may-fail=23 of-them-failed=1 matches`; `ok  failed` A_SAME; `may failed` X5; 22 lines `may passed`, 38 `ok  passed`; the five counts 6, 11, 10, 0, 0 |
| The session's commands with a stand-in for `./gradlew`, in a scratch clone at `final` with the tool of A1 and then the tool of this plan's text | the first run as it was (`inj M-14`), the tool's replacement, the check `S2b-check`, `inj M-14 M-14-a2` | With the plan and the tool of A1, the stand-in's run gave `RESULT run=M-14 cases=62 expected-failures=1 DOES NOT MATCH` with `BAD failed` for X5 and `judge-exit=1`, as run 19 did. After the tool's replacement from this plan's text: `written`, this plan's tool blob, 24 lines `ok`, `state-exit=0`, the 24 status lines, and, at a HEAD that is `START`, `ancestor-exit=0` and nothing before `changed-since-start`; M-14's line there was that of the first run. `inj M-14 M-14-a2`: `APPLIED M-14`, `RESTORED`, `restore-exit=0`, `RESULT run=M-14 cases=62 expected-failures=1 may-fail=23 of-them-failed=1 matches`, `judge-exit=0`, 23 lines `may`, 38 `ok  passed`, no `BAD`. It wrote `M-14-a2.txt` and the four files `M-14-a2…` of the work folder; **the five files of the first run had the same blobs before and after.** Session 3's loop then gave M-14 the line of `M-14-a2.txt`. The stand-in puts run 19's result files in place and ends with 1: these are run 19's results judged twice, not a second run of the tests |
| The tool from this plan's text in a fresh clone of `44c94c51` | all steps, both states of `PART_B57`, the 44 faults applied and restored | every blob as stated, and each equal to A1's |
| The tool's two versions compared | `git diff --no-index` | the judge, `MAY`, `SIGN`, `A_SEVERAL`, one line of the head; no blob line |
| The plan's shell blocks | `bash -n` | no syntax error |

**Read for A2, and not read:** section 13, item 13.

## 1. Start Conditions, and the Ledger of the Story's Criteria

Each condition has a stop rule: if it does not hold, the developer stops and reports, and changes nothing.

| # | Condition | Checked by |
|---|-----------|------------|
| C1 | `START` is a commit on `sdlc/modernization-plan` that holds this plan, and whose code is that of `0846512f`: no file under `app`, `k9mail-vendored`, `build.gradle`, `settings.gradle`, `gradle` or `gradle.properties` has changed since | I0: `changed-since-code` prints nothing; `state start` |
| C2 | **CR-025 is `implemented` and applied** (the story's start condition 2; it is at `44c94c51`): the five documents have the blobs the record left. In Git's form with LF: CNTR-MODERNIZATION-004 `1a33cb263074de07dfcbd5f75f8cfc6dac4d30e4`, CNTR-MODERNIZATION-006 `df4d7352f9240dcee1234b6c1291a7b7a514349c`, CNTR-MODERNIZATION-007 `8ed4298bb6d1d2010e1af2da35e5b07dd3ba0507`, DES-MODERNIZATION-005 `75da3b2b23ca7e00271a3b4b7dec484bad055b1f`, DES-MODERNIZATION-009 `53eb0c223b424792e05b6d4c9af16f56abb1738a` (**run** for A1: `git rev-parse 44c94c51:<path>` gave these five) | I0: the record's `status:`; `git rev-parse HEAD:<path>` for the five; no difference of the working tree under the two folders |
| C3 | **Rulings 222 to 224 stand** (the story's notes). Ruling 222 has ruled SC-1 to SC-4 and SC-7 to SC-9 as section 12 recommends: `HungConnectionTest.kt:221`, the class comment and the constant of `RefusedAppendTest.kt` belong to "Tests that change on purpose" | The story's notes; the brief |
| C4 | Rulings 195, 196 and 221 and the decisions PO-U, PO-X and PO-W stand; the working assumptions WA-1 to WA-5 are as the story has them. **If the owner overrules one, this plan is amended first, and a correction of CR-025 follows it. If the owner says no or later to BUG-057's part, this plan is amended first and a correction record takes CR-025's eight Q texts out of the two contracts** (ruling 223 (6); section 3.7; section 12 says where each assumption decides something) | The story's notes; the brief |
| C5 | U-085, U-086, BUG-051 and BUG-049 are `done`; 1116 tests; WorkManager is 2.9.1; no other work item is being built | I0 |
| C6 | The brief names a work folder outside the repository | Row D13 |

**The story's own start conditions, read again at HEAD.** 1 and 5: met (the orchestrator's note in the story; `closingTransport` is at `WC:92-105`, **read**). 4: a run still ends at the first `MailException` (`BW:323-328`, `:156-159`, **read**), and a refusal is still thrown at the place of `Folder:1197-1200` (**read**). 6: `androidx.work:work-runtime-ktx:2.9.1` (`app/build.gradle`, **read**).

**The story's facts, read again at HEAD: what moved.**

| Fact | At HEAD |
|------|---------|
| F-1 | The loop is `BW:384-426`; `finally` closes the folders at `:434-437`. Since BUG-049 the whole work stands inside `closingTransport` (`BW:217`, `:533-535`), which also closes the transport |
| F-2 | `BW:323-328` (with `rethrowIfCancelled` first, since BUG-049), `:539-543`; `Retry:24-32` unchanged; the backoff values were not read again |
| F-3 | Unchanged: `Parser:119-123`, `Folder:1196-1200`, `:1231`, `:1254-1288`; `Neg:5-19`; `AlertResponse.java:14-25` |
| F-4 | Unchanged (`Parser:176-191`, `:415-435`). **Run** for this plan: section 13, probe 1 |
| F-5 | `RefusedAppendTest.kt:99-109`; `Adapter:425-450` (one folder object for each kind, `:440-450`) |
| F-6 | **No longer true.** The pooled connections are closed at the end of a run (`Adapter:284-287`; BUG-049) |
| F-7 | `BulkFetcher.java:19-36`; `Defaults.java:23` (`MAX_ITEMS_PER_SYNC = -1`) |
| F-8, F-9 | Not read again in the class files. `Data.MAX_DATA_BYTES` is 10240: **run** (probe 2) |
| F-10 | Not read again |
| F-11 | `Server` (`onAppend`, `append`; BUG-049 added a pause and counters); `LateVisibleSmsFixtures.kt:416-456`; `BackupTurnFixtures.kt:120-123` |
| F-12 | `strings.xml:19`; `Row:375-388`; `Marks:316-321` |
| F-13 | `State.java:42-54`; `Row:409-428`; `res/layout/status.xml:57-61` |
| "Affected Code" | `Marks.clearLastSyncData()` is at `:342-354`, not `:315-327`; `VM:252-254` unchanged; `Adapter:197-219` and the seam `:398-410` |
| "Tests that change on purpose" | The five places are where the story has them. **A sixth exists since BUG-049:** `HungConnectionTest.kt:221` (ruling 222 (1)) |

**Ledger.** Every criterion, and where it is answered.

| Criterion | Answer | Where |
|-----------|--------|-------|
| AC-1 (a) to (e) | Built. Tests K1 to K6 against the scripted server, `MANUAL` and, for (a), `REGULAR` | 3.1; 6 |
| AC-2 | Built. The asserting line "what the … backup left" of K1 to K7; the calendar: W18; **the count:** "counts the … backup published" of K1 and K2 (A1; injection M-36) | 3.1; 6 |
| AC-3, rows 1 to 7 | Rows 1 to 5: K8a to K8e (real library). Rows 6 and 7: W12, W13 (doubles: the scripted server cannot refuse a login, and a cancel needs a fixed point) | 3.1; 6 |
| AC-4 (a) to (h) | Built: W1 to W11, W15, W16, W20; (e) and (g) also K7, W10 | 3.2, 3.3; 6 |
| AC-5 | Built. X1 to X10; the table of AC-5 **run** on the parser and the filter (probe 1) | 3.4; 13 |
| AC-6 | Built. W17; 698 bytes at the most, **run** (probe 2) | 3.5 |
| AC-7 (a) to (e) | Built. S1 to S5; (e): two English strings, no other language file changes | 3.6 |
| AC-8 | Built: the three edits of `RefusedAppendTest.kt` (R-2 to R-4); the new assertion fails under M-14 (**read** again for A2, and **seen** in the build's run 19) | 6 |
| AC-9 | 36 injections (the story's 32 and M-33 to M-36). Every new test fails under at least one (A1: M-34 for W14, M-35 for X10) | 6 |
| AC-10 | Six places in two files, each named; the sixth by ruling 222 (1). BUG-057's part: four places in two files | 6 |
| AC-11 | The diff lists files of "Affected Code" only (ruling 222 (2) and (3) on the two that change in another way than the story thought); new preference keys: three; the count 1116 → 1163 (1164) | 7, 8 |
| AC-12 | The orchestrator's; a refusal cannot be shown | 10 |
| IC-1 | One place in the library (`Folder`, U-1), one in the adapter (`Adapter.appendMessages`, U-5); the filter is `Refused.textToShow` | 3.4 |
| IC-2 | `Neg` public with the nested type and the free text; `Folder` throws it; `NOTICE` | 3.4; ruling 222 (3) |
| IC-3 | `RestoreWorker.kt`, `BackupItemsFetcher.java`, `BackupQueryBuilder.java`, `BackupTurn.kt`, `BulkFetcher.java` and `scheduler/` unchanged; `Retry` gets a third parameter with a default, and a restore passes none | 4 |
| IC-4 | CR-025, applied; its close-out conditions are met by this plan (the fifteen searches, the counts of tests, the four numstat pairs) | 11 |
| IC-5 | `BackupWorker.attempt`, a `BackupAttempt` | 3.3 |
| IC-6 | U-13, U-18 (`BW`), U-7, U-8 (`Port`), U-4, U-6 (`Adapter`) | 4 |
| P-1 to P-7 | 3.4 (P-1); 3.1 (P-2); 3.3 (P-3); 3.2 (P-4); 2.4 (P-5, P-7); 3.2 (P-6) | |
| Ruling 221 (1): BUG-057, AC-1 | Section 3.7, the edit B-1, the test C1, the injection MB-1, the runs R-49-14 and R-49-16, the edits BT-1 to BT-4 | 3.7 |
| Ruling 221 (2) | Every use of a transport stays inside `closingTransport` (no new use outside `backupCursors`); the test double that wraps a transport passes `close()` on; a refusal in a cancelled run ends as a cancellation and is not noted (W14); no call on the folder of a refused kind, and none at all after any other error; the screen reads only the three named keys | 3.1, 3.6 |

## 2. What Is True at HEAD

### 2.1 The loop and its exits (traced)

`doWork` (`BW:117-165`) takes the turn (`:154`) and calls `backUpAtItsTurn` → `backUp` (`:198-218`), which creates the transport, reads the enabled kinds and runs `executeBackup` inside `closingTransport`. `fetchAndBackupItems` (`:279-335`) fetches all kinds with `BulkFetcher` (`:304`) and calls `backupCursors` (`:359-438`) when there is a row. The loop (`:384-426`) asks `ensureActive()` once for each row (`:385`), converts the row (`:390`) and calls `appendBatchAndUpdateWatermark` (`:400`, the seam of `:463-494`: `openFolder`, `appendMessages`, the write of watermark and record). **Any exception leaves the loop.** `finally` closes the folders. The exits:

| Thrown inside the loop | Caught at | Result today |
|------------------------|-----------|--------------|
| `XOAuth2FailedException` | `BW:316` | `handleAuthError`: a second transport and a second pass (`:522-535`); every `MailException` of that pass is `auth_error_after_refresh` (`:539-543`) |
| `RequiresLoginException` | `:319` | failure `auth_failed` |
| any other `MailException`, **a refused message included** | `:323` | in a cancelled run a cancellation (`:326`); else "MailException — retrying" and `retryOrGiveUp`: retry at attempts 0 to 3, failure `backoff_cap_exceeded` from 4 on |
| `SecurityException` | `:329` | failure `missing_permission` |
| anything else, a malformed reply's unchecked exception included | `:160` | in a cancelled run a cancellation; else failure with the exception's own text as the reason. **That text can be a provider's or the library's** (`:163`); the screen does not show it (`VM:252-254`) |

A `MailException` thrown before `fetchAndBackupItems` (no kind enabled, `:565`; the transport cannot be created) reaches `:156`.

### 2.2 The refusal below the port (read; run in probe 1)

`Folder.appendMessages` reads responses until one has a tag (`:1181-1194`) and throws `new NegativeImapResponseException("Command: … ; response: …", alertText)` when its first token is not `OK` (`:1196-1200`). The same class is thrown by `Parser.readStatusResponse` for every other refused command (`:119-123`), among them the `NOOP` or `SELECT` of `open()` at the head of `appendMessages` (`Folder:122-177`) and the `UID SEARCH` of `getUidFromMessageId` after an `OK` without `APPENDUID` (`:1254-1288`). The class is package-private. The adapter turns each into `new MailException(e)` (`Adapter:213-218`).

The parser reads a status response as: the status word; a response code in brackets as a list, if the next character is `[`; the rest of the line up to the carriage return as one string, if it is not empty (`Parser:176-191`). A tagged line with another first word is split into tokens (`:142-149`). One character for each byte (`:415-428`).

### 2.3 The screen (read)

`MainViewModel.startBackup` enqueues and observes the unique work (`VM:128-153`, `:198-215`). `mapWorkInfoToBackupState` (`:245-271`) maps `FAILED` to `BackupState(ERROR, …, MailException("BackupWorker failed"))` (`:252-254`) and reads nothing of the output. `StatusPreference.stateChanged` (`Row:390-431`) shows for `ERROR`: the login text for an auth exception, the permission text, the encryption warning, and otherwise "Error" with `status_unknown_error_details` and `state.getErrorMessage(…)`, which for a `MailException` is "Error" (`MailException.java:63-66`; `State.java:42-54`). `setViewAttributes(ERROR)` sets the buttons to their defaults (`Row:445-453`, `:489-494`). The details view is a plain `TextView` without `autoLink` (`status.xml:57-61`). `status_waiting_backup_details` (story U-086) exists in `values/strings.xml` only: **read** in all 25 `strings.xml` files by a search.

### 2.4 P-5 and P-7: who expects a retry from a refused manual run, and who reads the reason (searched)

`git grep` over `app/src/test` for `NO [`, `TAG NO`, `TAG BAD`, the retry line of the log, `"retry;` and `Result.retry()`:

| Test | Expects | After this story |
|------|---------|------------------|
| `RefusedAppendTest.refusedSms_leavesNoTrace_andTheNextBackupTakesIt` (`:163-172`) | `retry; …` and the log line "MailException — retrying" | `failure; …` and the new log line (R-6) |
| `RefusedAppendTest.secondOfThreeSmsRefused_…` (`:179-187`) | `retry; …` | `failure; …` (R-7) |
| **`HungConnectionTest.afterARefusedBackup_noConnectionOfTheRunIsLeftOpen` (`:217-223`)** | **`retry; watermark none; 0 recorded; on the server []`** | **`failure; …` (H-1; ruling 222 (1)).** Its second line, "0 of 3 still open", stays: the test registers no MMS provider and calls are off, so the run opens no further folder (**derived**) |

Every other test that makes an upload fail throws a plain `MailException`, which is no refusal by type (for instance `BackupWorkerWatermarkTest.kt:139`, whose text names `NO [NONEXISTENT]`): **read** in the search's hits. `KEY_FAILURE_REASON` is read in production by nobody (`BW`, `RestoreWorker.kt` and `Retry` only write it) and by nine test files, none of which expects a reason for a refused upload. `catch (… MailException)` stands in six places of production code: `BW:156`, `:323`, `:539`, and three in `RestoreWorker.kt`, which this story leaves alone. The test files that construct a `BackupWorker` give it a `Preferences` made from the context (**read** in nine of the ten by a search; the two factories inside `BW` do the same), so the new read of the marks meets no mock.

`backupCursors` is called by two tests directly and by the fixture `backupBelowTheTurn` (`BackupWorkerLoopCancellationTest.kt:92`, `:124`; `BackupTurnFixtures.kt:260`), and `appendBatchAndUpdateWatermark` by about thirty calls in four test classes: **both keep their signatures.**

### 2.5 What a limit per backup does (read)

`BulkFetcher.fetch` (`:19-36`) queries the kinds in their order and stops when the limit is used up. `BackupCursors` knows which kinds it was given (`cursorMap`, `Cursors:18`), but shows only counts, and `count(type)` is 0 for a kind without a row and for a kind that was not queried alike (`:64-67`).

## 3. The Change

### 3.1 The loop after the change (P-2)

`backupCursors`, from the loop to its end, as the complete change has it (the six lines marked BUG-057 are the part of 3.7):

```kotlin
            while (cursors.hasNext()) {
                currentCoroutineContext().ensureActive()

                val cursor = cursors.next()
                // U-088: a kind of which the server has refused a message is held back for the rest of the pass. No
                // further row of it is converted; the cursor is moved through them, each still behind the check above.
                // Its folder is neither opened nor uploaded to again in this pass.
                if (cursor.type in attempt.refused) continue
                Log.v(TAG, "BackupWorker: backing up: $cursor")

                val result = converter.convertMessages(cursor.cursor, cursor.type)
                if (!result.isEmpty) {
                    val messages = result.messages

                    Log.v(TAG, String.format(Locale.ENGLISH,
                        "BackupWorker: sending %d %s message(s) to server.",
                        messages.size, cursor.type))

                    // U-053 (TE-003): delegate confirmed-append + watermark gating to the
                    // named internal seam so tests can exercise this production code directly.
                    // U-088: only a refusal by the server is caught here; any other failure ends the pass as before.
                    // A refusal that arrives in a cancelled run is part of the cancellation and is not noted.
                    try {
                        // BUG-057 (AC-1): the folder is opened here, and the run asks once more whether it is cancelled,
                        // right before the upload. A cancel that came while the folder was being opened (for a run's
                        // first message two logins and a SELECT) begins no upload. The seam opens the folder again and
                        // gets the one the transport has.
                        transport.openFolder(cursor.type, preferences.dataTypePreferences)
                        currentCoroutineContext().ensureActive()
                        appendBatchAndUpdateWatermark(transport, cursor.type, result, preferences.dataTypePreferences)
                    } catch (e: MessageRefusedException) {
                        rethrowIfCancelled(e, TAG, "BackupWorker.backupCursors")
                        currentItemsToSync -= holdBack(cursor, e, preferences)
                        continue
                    }

                    // Calendar sync per CALLLOG batch (AC-10c / BackupTask.java:282-284)
                    if (cursor.type == DataType.CALLLOG && calendarSyncer != null) {
                        calendarSyncer.syncCalendar(result)
                    }

                    backedUpItems += messages.size
                } else {
                    Log.w(TAG, "BackupWorker: no messages converted")
                    // U-070 (AC-21): an SMS row that converts to nothing is recorded as examined
                    // (watermark unchanged), so the look-back does not select it again every run.
                    if (cursor.type == DataType.SMS) {
                        preferences.dataTypePreferences.recordExaminedSms(cursor.cursor)
                    }
                    currentItemsToSync -= 1
                }

                // Emit progress (AC-3b, replaces publishProgress(BackupState) + App.post at
                // BackupTask.java:292 and BackupTask.onProgressUpdate)
                setProgress(workDataOf(
                    PROGRESS_KEY_BACKED_UP to backedUpItems,
                    PROGRESS_KEY_ITEMS_TO_SYNC to currentItemsToSync,
                    PROGRESS_KEY_DATA_TYPE to (cursor.type?.name ?: ""),
                    PROGRESS_KEY_STATE to STATE_BACKUP
                ))
            }

            passEnded(cursors.queried(), preferences)
            if (attempt.refused.isNotEmpty()) return endRefused(config.backupType, backedUpItems)

            Log.i(TAG, "BackupWorker: backup complete, backedUp=$backedUpItems")
            return Result.success(workDataOf(
                PROGRESS_KEY_BACKED_UP to backedUpItems,
                PROGRESS_KEY_ITEMS_TO_SYNC to currentItemsToSync,
                PROGRESS_KEY_STATE to STATE_FINISHED
            ))
```

The catch stands around the upload only. It names one type, so a connection error, a refused login, a malformed reply's unchecked exception and a cancellation pass it as before. `ensureActive()` at the loop's head runs for every row, also for the rows that are passed over. **No row of a held-back kind is converted:** `cursors.next()` moves the cursor through them and nothing reads a column (a cursor over another process still fetches its windows of rows as it moves; the depth check, general knowledge of Android). **After a refusal the folder of the refused kind is neither opened nor uploaded to again in that pass** (no further row of the kind reaches the upload; the pass's `finally` still closes it with the others, which sends nothing), and after any other error no folder is used at all in that pass, so the unusable folder of BUG-051's review (O-3) and the unchecked exception after a cut connection (CNTR-MODERNIZATION-007, Error Handling) stay out of reach.

`rethrowIfCancelled` is the catch's first line: a refusal that arrives when the run is cancelled ends the run as a cancellation and is not noted (ruling 221 (2); test W14). A server's refusal is a whole tagged line that was read, so a close by the app cannot make one; the line is there for the bound decision, not against a known fault.

The count `currentItemsToSync` loses the rows that now wait, so the progress of the other kinds counts what this run can still do.

The four new functions of `BW` (U-17):

```kotlin
    /**
     * U-088: the mail server has refused a message of [cursor]'s kind. The kind is noted for this pass and
     * marked for the attempts and backups that follow, with one warning whose cause holds the server's whole
     * reply, as the device log had it before. Nothing is recorded for the message (CNTR-MODERNIZATION-007, Rule 6).
     *
     * @return how many rows of the kind now wait for the next backup, the refused one included
     */
    private fun holdBack(cursor: BackupCursors.CursorAndType, e: MessageRefusedException, preferences: Preferences): Int {
        attempt.refuse(cursor.type, e.serverText)
        preferences.dataTypePreferences.markRefused(cursor.type)
        Log.w(TAG, "BackupWorker: the mail server refused a message (${cursor.type}); this kind waits for the next backup", e)
        return cursor.cursor.count - cursor.cursor.position
    }

    /**
     * U-088: a pass has ended and nothing but, at most, refusals failed. Every kind it [queried] and did not find
     * refused is gone through, and loses its mark if it had one. A kind that the limit per backup left unqueried
     * keeps its mark.
     */
    private fun passEnded(queried: Set<DataType>, preferences: Preferences) {
        attempt.endPass(queried)
        preferences.dataTypePreferences.clearRefused(attempt.goneThrough)
    }

    /**
     * U-088: the end of a pass in which the server refused one or more kinds and nothing else failed. Such a pass
     * never ends in success, and a cancelled run ends as a cancellation, not with this result.
     *  - MANUAL: a failure at once, with the data for the screen, and no retry (the product owner's PO-X).
     *  - Every other type (BROADCAST_INTENT too: working assumption WA-3): a retry under the cap of INV-3, and at
     *    the cap a failure with the same data. But if this is the backup's first attempt and every kind refused
     *    in this pass was already marked when the attempt began its work, a failure at once: the next trigger or
     *    period tries again (working assumption WA-4).
     */
    private suspend fun endRefused(backupType: BackupType, backedUpItems: Int): Result {
        currentCoroutineContext().ensureActive()
        val kinds = attempt.refused.keys
        val data = refusalData()
        if (backupType == BackupType.MANUAL) {
            Log.w(TAG, "BackupWorker: backup ended, the mail server refused $kinds, backedUp=$backedUpItems; failure, no retry")
            return Result.failure(data)
        }
        val isNew = runAttemptCount > 0 || !attempt.knownAtStart.containsAll(kinds)
        if (!isNew) {
            Log.w(TAG, "BackupWorker: backup ended, the mail server refused $kinds as before, backedUp=$backedUpItems; failure, no retry")
            return Result.failure(data)
        }
        Log.w(TAG, "BackupWorker: backup ended, the mail server refused $kinds, backedUp=$backedUpItems; asking for a retry")
        return retryOrGiveUp(TAG, "BackupWorker", data)
    }

    /**
     * U-088 (AC-6): the data of a refusal's failure: the reason, the refused kinds in the worker's order and the
     * server's filtered text for the first of them, if it gave one. Nothing else of the server's, no folder and no
     * account name.
     */
    private fun refusalData(): androidx.work.Data {
        val builder = androidx.work.Data.Builder()
            .putString(KEY_FAILURE_REASON, REASON_MESSAGE_REFUSED)
            .putString(KEY_REFUSED_KINDS, attempt.refused.keys.joinToString(",") { it.name })
        attempt.refused.values.first()?.let { builder.putString(KEY_REFUSED_TEXT, it) }
        return builder.build()
    }
```

**The traces** (**derived** from the code above; the tests that show each are in section 6).

| Case | Uploaded | Recorded | Returned, with its data | Log | Screen (`MANUAL`) | Retry |
|------|----------|----------|-------------------------|-----|-------------------|-------|
| No refusal | everything the query returned | watermarks, SMS record and count as today; the marks of all queried kinds are removed (there are none, as a rule) | `success` with the counts | as today | "Done" with the count | no |
| A refusal in the first kind (the second of three SMS) | the first SMS, then all MMS and calls; the refused SMS was offered once; the third not at all | SMS watermark and record of the first SMS; MMS and calls as in an ordinary backup; mark SMS | `MANUAL`: `failure`, `message_refused`, kinds `SMS`, the text. Quiet, new: `retry` at attempts 0 to 3, the same failure from 4 on | one warning "the mail server refused a message (SMS); this kind waits for the next backup" with the port's exception, whose cause holds the whole reply; one warning at the end with the kinds | progress of the other kinds, then "Error" and the sentence | quiet only |
| A refusal in a middle kind (MMS) | all SMS; no further MMS; all calls | mark MMS; MMS watermark where the stored MMS left it | as above, kinds `MMS` | as above | as above | as above |
| A refusal in the last kind (calls) | all SMS and MMS; no further call | mark CALLLOG; no calendar entry for the refused call | as above | as above | as above | as above |
| A refusal known from an earlier run (the kind was marked when the attempt began; quiet; attempt 0) | as above | as above | `failure` with the data, at once | the end line says "as before" | — | no: the next trigger or period |
| A refusal, then a connection error in another kind | up to the error | the mark of the refused kind; nothing for the message in flight | the error's result: `retry` at attempts 0 to 3, `failure` `backoff_cap_exceeded` from 4 on, for every type | the refusal's warning, then "MailException — retrying" | the row keeps its last progress text during the retries; at the end "Error during backup/restore: Error". A later attempt that meets only the refusal ends as the second row | yes |
| A refusal, then a refused login | up to the error | the mark | `failure` `auth_failed` | as today | the login text | no |
| A cancel during an upload; the server answers within the 2 s | that upload too | that message; marks as written | none: a cancellation, at the loop's next check | "run cancelled" | "Canceled" | no |
| A cancel during an upload; no answer within the 2 s | the server may have the message | nothing for it (Rule 6: a later backup uploads it again; an MMS or call of the same date is not taken again, BUG-052) | none: the close makes a `MailException`, and `BW:326` ends the run as a cancellation | one warning that names the I/O error; "run cancelled" | "Canceled" | no |
| **B57** A cancel while the folder of a message is being opened | not that message | nothing | none: a cancellation at the new check | "run cancelled" | "Canceled" | no |
| A cancel after a refusal, with no row left behind the upload in flight | as far as confirmed | the mark; the confirmed upload | none: `endRefused` asks first, and the run ends as a cancellation, not with the refusal's result | "run cancelled" | "Canceled" | no |
| A refusal that arrives in a cancelled run | — | **no mark** | none: a cancellation | one warning that names the refusal; "run cancelled" | "Canceled" | no |
| A refusal in the second pass, after a renewed login | as in a first pass: that pass fetches and tries every kind again | marks of the first pass stay; what the first pass noted is dropped and the second pass notes anew | as a refusal in a first pass (today: `auth_error_after_refresh`) | as above | as above | as above |
| **A first pass that noted a refusal and then met the refused XOAUTH2 login (status 400), the token renewed** | the second pass offers every kind again, the refused message first of its kind | the first pass's mark stays unless the second pass goes through the kind | **the second pass decides alone: a success when the server now takes everything it offers** (the one case in which a run with a refusal succeeds), else as the rows above | the first pass's warning; then as an ordinary second pass | "Done", or as above | as the second pass ends |

**Nothing of a kind is passed over for good.** A held-back row is above its kind's watermark, or, for a late SMS, inside the look-back and not in the record; nothing is written for it (`holdBack` writes the mark only). The next backup's queries return it again: K7 shows it for SMS. **When the refusal ends**, that backup uploads the held-back rows and, when its pass ends without another failure, has gone through the kind and removes the mark. **When the refused message is deleted from the phone**, the query no longer returns it, the rows behind it are uploaded, and the same follows. The one exception is the story's stated limit 2 (an MMS with the second of the MMS stored before it; BUG-052), which this story does not change.

### 3.2 The marks (P-4), and AC-4 for each type (P-6)

In `Marks` (N-10), and one line in `clearLastSyncData()` (U-9):

```java
    // -------------------------------------------------------------------------
    // U-088: the marks. A kind of message is marked from the moment the mail server refuses one of its
    // messages until a pass of a backup that ended without another failure has gone through the kind
    // (it queried the kind and met no refusal in it), or until Reset or the removal of the account
    // forgets it. One key for each kind, in this preferences file; each write is one commit(). A mark
    // says that the kind was refused and nothing else: not which message, and nothing the server said.
    // No mark keeps a kind out of a backup.
    // -------------------------------------------------------------------------

    private static final String REFUSED_KEY_PREFIX = "backup_refused_";

    private static String refusedKey(DataType dataType) {
        return REFUSED_KEY_PREFIX + dataType.name();
    }

    /** @return the kinds that are marked as refused, as a new set */
    public @NonNull Set<DataType> getRefused() {
        final EnumSet<DataType> refused = EnumSet.noneOf(DataType.class);
        for (DataType type : DataType.values()) {
            if (sharedPreferences.getBoolean(refusedKey(type), false)) refused.add(type);
        }
        return refused;
    }

    /** Marks a kind: the mail server has refused a message of it. */
    public boolean markRefused(@NonNull DataType dataType) {
        synchronized (SMS_RECORD_LOCK) {
            return sharedPreferences.edit().putBoolean(refusedKey(dataType), true).commit();
        }
    }

    /** Removes the marks of these kinds: a pass that ended without another failure has gone through them. Writes nothing when none of them is marked. */
    public void clearRefused(@NonNull Set<DataType> dataTypes) {
        synchronized (SMS_RECORD_LOCK) {
            SharedPreferences.Editor editor = null;
            for (DataType type : dataTypes) {
                if (!sharedPreferences.contains(refusedKey(type))) continue;
                if (editor == null) editor = sharedPreferences.edit();
                editor.remove(refusedKey(type));
            }
            if (editor != null) editor.commit();
        }
    }

    // in clearLastSyncData(), inside its loop over the kinds:
                editor.remove(refusedKey(type));   // U-088: Reset and account removal forget the marks too
```

| | |
|---|---|
| Where | The default shared preferences, the file of the watermarks and of the SMS record. Three keys: `backup_refused_SMS`, `backup_refused_MMS`, `backup_refused_CALLLOG`; a boolean `true`, or absent |
| What | That a message of the kind was refused. No date, no id, no text, no count |
| Who writes | `BW.holdBack`, at the refusal, for every type of backup (`markRefused`) |
| Who clears | `BW.passEnded`, which is called at the three normal ends of a pass and nowhere else: **a mark goes only in a pass that ended without another failure, for the kinds that pass has gone through** (`clearRefused`; it writes nothing when none of them is marked, so an ordinary backup makes no new write). A kind whose rows were done before a connection error ended the pass keeps its mark one backup longer; nothing is lost by that. Also `clearLastSyncData()`, which Reset and the removal of the account call (`MainSettings.java:82`, `:94`) |
| Who reads | `BW.backUpAtItsTurn`, once, when the attempt begins its work, after its wait for a turn if it had one (`getRefused`), for `isNew` only |
| A kind that is switched off | Is not fetched, so no pass goes through it: it keeps its mark until Reset or the removal of the account (CNTR-MODERNIZATION-004, "The marks"; read by two gates in the planned code; no test) |
| **Shown by no test, read only** | (1) That a mark stays when its kind was gone through and the pass then ended on another failure: no test marks a kind, lets it be gone through and ends the pass on a connection error. (2) That the marks are read after the wait for a turn: no test lets a refused run wait. Both are for an addition to CR-025's close-out text Z-3 (contract verification S-3, cure (b)) |
| Lock | The writes stand inside the record's lock, like `clearLastSyncData()`. Each is one key and one `commit()`, so no reader sees half a write without it; the lock orders a Reset and a mark. It is never held during a mail call: the mark is written after the upload has thrown |
| A restore | Reads and writes none (`RestoreWorker.kt` is unchanged) |
| A Skip | Writes none and clears none. The kind's mark goes with the next pass that ended without another failure and has gone through the kind |
| An upgrade from `START` | Finds no key: no kind is marked |
| Android's own backup | Carries the three keys with the settings file (the story's limit 7). On the new phone the first refusal of a marked kind gets no quick retries; nothing is lost |
| A run that could not read the phone's SMS, or whose read ended early (U-085's addendum; SC-8 of the story) | Takes no SMS, ends in success, and so removes an SMS mark. Accepted by ruling 195; nothing here detects it |

**`isNew`** = `runAttemptCount > 0 || !knownAtStart.containsAll(refused kinds)`. **Derived** for each type:

| Type | Work | A new refusal | A known refusal, attempt 0 | After a failure |
|------|------|---------------|---------------------------|-----------------|
| `MANUAL` | one-time | failure at once, at any attempt | the same | the owner's tap, or the next automatic backup |
| `INCOMING` | one-time, enqueued with `REPLACE` by the content trigger | retry after 30, 60, 120 and 240 s; failure with the data at attempt 4 | failure at once | the next trigger enqueues a new work, whose attempt count is 0 |
| `REGULAR` | periodic | the same | the same | WorkManager records no failure for periodic work and keeps no output; the work waits for its next period with its attempt count at 0 (the story's F-9, not read again) |
| `BROADCAST_INTENT` | one-time | the same (**WA-3**) | the same | the next broadcast |

**A start that the system stopped** counts as an attempt (`Retry`, its comment, third paragraph). A known refusal met at attempt 1 or later therefore gets the quick retries, and after four stops the first refusal ends the work at once, as every mail failure does there (CNTR-MODERNIZATION-004, Error Handling, "A cancel and a system stop end differently"). **A `REPLACE` during the wait for a retry** (a new `INCOMING` trigger, a new tap) starts a new work at attempt 0. The mark of the first attempt is there, so a quiet replacement that meets only that refusal fails at once: the quick retries of a new refusal end with the first replacement. Both follow from the story's rule as written and are **marked for the owner under WA-4** (section 12).

### 3.3 What the attempt knows of itself (IC-5, P-3)

A second class in `BackupWorker.kt` (N-4), and the worker's field (N-2):

```kotlin
/**
 * U-088 (IC-5): what one attempt of a backup did. BackupWorker fills it as it goes; it is complete when doWork
 * returns a result, whether that is a success, a retry or a failure. An attempt that ends as a cancellation
 * returns no result and is not described here.
 *
 * An attempt has one pass, and a second one when its first meets a refused XOAUTH2 login and the token is
 * renewed. A kind is "gone through" when a pass that ended without another failure queried it and went through
 * every row the query returned without a refusal, also if it returned none. A kind that was refused, that is
 * switched off, that the limit per backup left unqueried, or that was finished before another failure ended the
 * pass is not gone through. After a second pass the refused kinds and the kinds gone through are those of the
 * second pass alone: the attempt can then be successful although its first pass noted a refusal.
 */
internal class BackupAttempt {
    private val refusedKinds = EnumMap<DataType, String?>(DataType::class.java)
    private val through = EnumSet.noneOf(DataType::class.java)

    /** (1) Whether the attempt did a backup. A Skip, and a run that ended because auto backup is off, did not. */
    var didBackup = false
        private set

    /** (5) Whether anything but a refusal failed: true from the start of the work, and of a second pass, until that pass has ended without such a failure. */
    var failedOtherwise = false
        private set

    /** The kinds that were marked as refused when the attempt began its work. */
    var knownAtStart: Set<DataType> = emptySet()
        private set

    /** (3) The kinds refused in the last pass, in the worker's order, each with the server's filtered text, or null where it gave none. */
    val refused: Map<DataType, String?> get() = refusedKinds

    /** (4) The kinds that were gone through in the last pass; empty unless that pass ended without another failure. */
    val goneThrough: Set<DataType> get() = through

    /** (2) Whether the attempt was a backup whose last pass ended without a refusal and without any other failure. */
    val successful: Boolean get() = didBackup && !failedOtherwise && refusedKinds.isEmpty()

    fun begin(marked: Set<DataType>) {
        didBackup = true
        failedOtherwise = true
        knownAtStart = marked.toSet()
    }

    /** The second pass, after a renewed login, starts anew: it fetches and tries every kind again. */
    fun beginPass() {
        refusedKinds.clear()
        through.clear()
        failedOtherwise = true
    }

    fun refuse(type: DataType, serverText: String?) {
        refusedKinds[type] = serverText
    }

    /** A pass has ended and nothing but, at most, refusals failed: what it [queried] and did not find refused is gone through. */
    fun endPass(queried: Set<DataType>) {
        through.addAll(queried - refusedKinds.keys)
        failedOtherwise = false
    }
}

// in BackupWorker:
    /**
     * U-088 (IC-5): what this attempt did, in the app's own words. Read it when doWork has returned a result
     * (story U-089 does); WorkManager's Result is not asked.
     */
    @androidx.annotation.VisibleForTesting(otherwise = androidx.annotation.VisibleForTesting.PRIVATE)
    internal val attempt = BackupAttempt()
```

`BackupWorker.attempt` is filled as the run goes and is complete when `doWork` returns a result. It is not read from WorkManager's `Result`.

- **(1) a backup or not.** `begin` is called in `backUpAtItsTurn`, right before `backUp`. A Skip goes to `backUp` directly (`BW:144-145`), and a run that ends because auto backup is off returns before (`:134`, `:188`): neither calls it.
- **(5) "anything else failed" is true until a pass says otherwise.** `begin` and `beginPass` set it; only `endPass` clears it, and `endPass` is called in three places, each the normal end of a pass: the end of the loop, and the two "nothing to back up" branches (`BW:309-314`; `:536-537`). **Every other way out sets nothing and so leaves it true:** the five catches of 2.1, the broad catch of `doWork` included, the failures of `handleAuthError`, and a `MailException` before the fetch. A new way out that somebody adds later is a failure by default.
- **(4) queried or not, and only at a pass's normal end.** `endPass` gets `cursors.queried()`, the kinds `BulkFetcher` has given the cursors (the new accessor, N-9; ruling 222 (2)). A kind without a row is among them; a kind the limit left out, and a kind that is switched off, is not. What was queried and not refused is gone through **when the pass ends without another failure**: a pass that a connection error ends fills nothing, also for a kind whose rows were all done before (W19 expects `through=[]` there).
- **(2), (3) after a second pass.** `beginPass` empties what the first pass noted. `refused` and `goneThrough` are then those of the second pass alone, so `successful` can be true although the first pass noted a refusal. Story U-089 reads the class with these two things in mind (CR-025, "What story U-089 must find").
- **A cancelled attempt** returns no result; IC-5 does not describe it, and the class says so.

### 3.4 The new subtype, and the text (P-1, IC-1, IC-2)

`Neg` in full is F-3 (section 5). The one throw, in `Folder` (U-1):

```java
                // BUG-051 (see NOTICE): only a final OK says that the message is stored.
                // U-088 (see NOTICE): the refusal has a type of its own, thrown here and nowhere else.
                if (response.size() < 1 || !ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.OK)) {
                    throw new NegativeImapResponseException.RefusedAppend(
                            "Command: " + command + "; response: " + response, response);
                }
```

`RefusedAppend` is constructed in one place, `Folder` (U-1). `Parser.readStatusResponse` still constructs the base class, so a refused `NOOP`, `SELECT` or `UID SEARCH` cannot have the subtype, whatever calls them: **read**; guard X8 and K8b, K8d; injection M-5.

The one catch, in `Adapter.appendMessages` before the catch of `MessagingException` (U-5), and the user name (N-11):

```java
        } catch (NegativeImapResponseException.RefusedAppend e) {
            // U-088: the one place of the adapter that says "the server has refused this message".
            throw new MessageRefusedException(
                    MessageRefusedException.textToShow(e.getResponseText(), store.userName()), e);

        /**
         * U-088: the account's user name, for the filter of a refusal's text. Decoded from the store's URI as the
         * constructor has decoded it, which is why it cannot fail here.
         */
        String userName() {
            return decodeUri(mStoreConfig.getStoreUri()).username;
        }
```

The catch stands in `appendMessages` and in no other operation. The test seam `translateMessagingException` (`Adapter:398-410`) is not given the branch, so that the decision stands in one place (IC-1); its javadoc says where a refusal is translated (U-6).

**The filter** is `MessageRefusedException.textToShow(raw, userName)` (F-1), **run** on the library's parser in probe 1:

| Final reply (after the tag) | Tokens the parser gives | Shown |
|-----------------------------|-------------------------|-------|
| `NO [OVERQUOTA] Mailbox is full` | `NO`, `[OVERQUOTA]`, the text | `Mailbox is full` |
| `NO`; `NO [LIMIT]`; `NO`, spaces, a tab and U+0001; `NO [LIMIT]` and two control characters | the status word, the code if any, the text if any | none |
| `BAD Message`, line feed, tab, `is too large` | `BAD`, the text with both characters | `Message is too large` |
| `NO` and 300 letters | | the first 199 and "…": 200 characters |
| `NO Quota of USER and User exceeded for user`, account `user` | | `Quota of … and … exceeded for …` |
| `NO`, 197 times `x`, `user is over quota` | | 197 times `x`, then `… …`: the name is replaced before the cut. Cut first, `us…` would be left |
| `FOO bar baz`; `BYE going down`; `PREAUTH hello` | split into tokens, or a status word that is neither `NO` nor `BAD` | none |
| `NO Mailbox is full`, account name empty or null | | unchanged |
| `NO 100%s %1$d <b>x</b> https://example.org` | | the same characters |
| `NO caf`, U+00E9, space, U+00A0, U+00AD, ` zero`, U+0085, `width` | one character for each byte | `café zero width` |
| (filter alone) 150 pairs of surrogates after one letter; a surrogate without its partner; U+200B, U+202E, U+2028 | | 200 units, the cut after a whole pair; a space each |

The rule: every code point of Unicode's Cc, Cf, Zl, Zp and Zs, and a surrogate without its partner, becomes a space; runs of them become one space; the ends are trimmed; the user name is replaced in any case of its letters; then a text longer than 200 UTF-16 units is cut to 199, or to 198 where 199 would split a pair, and "…" is added; an empty rest is no text. **Zs is beyond the story's list** (a no-break space is a space, and a text of them alone is no text; ruling 222 (5)). **The cut keeps surrogate pairs whole and nothing else:** a letter and a combining mark behind it can be parted (the contract verification's probe). **Two stated limits of the user name** (ruling 223 (4); CNTR-MODERNIZATION-007, "The server's reason"): it is searched in the text as the library has read it, one character for each byte, so a name with characters outside ASCII is not found in a text sent as UTF-8; and a name written in another form is not found. Two small things, within AC-5: a reply that is only the account's name is shown as `“…”`, and a cut behind a space leaves a space before the "…". A reply "made to look like the app's own words" is not told from another. It stands after "The server says:" and inside the app's quotation marks, **which do not hold it in: a reply can carry a closing mark of its own and go on** (the depth check ran such a text of 108 units; today the server can send only the ASCII mark). It is plain text of at most 200 units, shown to the owner alone after the owner's own tap, and nothing in it can be tapped. Every tagged line that is not `OK` is a refusal, also a line that is no IMAP at all and a `NO` under another tag (the depth check's run of the planned library files).

**The user name** is what the store has decoded from its URI (`Adapter`, N-11: `decodeUri(…).username`; the constructor of `ImapStore` decodes the same URI, `ImapStore.java:95-107`). For the owner's account it is the mail address.

**The exception's own message** is that of every `MailException` made from a cause: the cause's text, with the command and the reply. It goes to the device log, as today (AC-5, last sentence), and is never shown: the screen reads `getServerText()` by way of the worker's data only.

### 3.5 The way to the screen (AC-6)

The worker's constants (N-3): `REASON_MESSAGE_REFUSED = "message_refused"`, `KEY_REFUSED_KINDS = "refused_kinds"` (the `DataType` names in the worker's order, joined by commas, for example `SMS,CALLLOG`), `KEY_REFUSED_TEXT = "refused_text"` (absent when the first refused kind has no text). `refusalData()` writes these three and nothing else.

**The size, run** with `androidx.work.Data` of work-runtime 2.9.1 (probe 2): three kinds and no text 79 bytes; with 200 ASCII characters 298; with 200 characters of three bytes each 698; with 200 units of surrogate pairs 696. The bound is 200 units times three bytes in the encoding `Data` uses, plus 98. WorkManager refuses more than 10240.

### 3.6 The screen (AC-7)

`VM`: the `FAILED` branch calls `failureOf(workInfo.outputData)` (U-23), which is new (U-24):

```kotlin
    /**
     * U-088: what a failed backup tells the screen. Only a refusal by the mail server has words of its own: the
     * refused kinds and the server's filtered text, read from the worker's named keys. Every other failure is
     * shown as before. The worker's general failure reason can hold a provider's or a library's own text and is
     * never shown.
     */
    private fun failureOf(output: Data): Exception {
        if (output.getString(BackupWorker.KEY_FAILURE_REASON) != BackupWorker.REASON_MESSAGE_REFUSED) {
            return MailException("BackupWorker failed")
        }
        val kinds = output.getString(BackupWorker.KEY_REFUSED_KINDS).orEmpty().split(',')
            .mapNotNull { name -> DataType.values().firstOrNull { it.name == name } }
        return RefusedBackupException(kinds, output.getString(BackupWorker.KEY_REFUSED_TEXT))
    }
```

`Row`: one branch before the general one (U-27), and its text (U-28):

```java
                } else if (state.exception instanceof RefusedBackupException) {
                    // U-088: a backup the mail server refused. The headline is the one of every error.
                    statusLabel.setText(R.string.status_unknown_error);
                    syncDetailsLabel.setText(refusedDetails((RefusedBackupException) state.exception));
                } else {
                    final String errorMessage = state.getErrorMessage(getContext().getResources());
                    statusLabel.setText(R.string.status_unknown_error);

    /**
     * U-088: the details of a refused backup. The kinds in brackets are the names the app has for them. The
     * server's text is a format argument, never a format string, and is set as plain text.
     */
    private String refusedDetails(RefusedBackupException refused) {
        final StringBuilder kinds = new StringBuilder();
        for (DataType kind : refused.kinds) {
            if (kinds.length() > 0) kinds.append(", ");
            kinds.append(getString(kind.resId));
        }
        return refused.serverText == null
                ? getString(R.string.status_refused_details_no_reason, kinds)
                : getString(R.string.status_refused_details, kinds, refused.serverText);
    }
```

| | |
|---|---|
| The texts (**WA-1**) | `status_refused_details`: `The mail server refused a message (%1$s). The server says: “%2$s”. The next backup tries it again.` `status_refused_details_no_reason`: `The mail server refused a message (%1$s) and gave no reason. The next backup tries it again.` The kinds are `getString(kind.resId)` ("SMS", "MMS", "Call log"), joined by ", " |
| Other languages | Two entries in `values/strings.xml` only; the 24 other language files are not changed and fall back to English, as with `status_waiting_backup_details`. No existing string changes |
| Who sets the state | `MainViewModel`, from the `FAILED` work info of the backup it started. The worker sets no screen state. No notification (story U-089) |
| Plain text | `getString(id, args)` formats with the resource as the format string; the server's text is an argument. `setText(String)` on a view without `autoLink`. S3 shows the last row of AC-5's table character for character |
| Other readers of the state | `State.getErrorMessage` gives "Error" (`errorResourceId()` of the new exception); the exception's message is fixed words |
| A rotation | The repository keeps the error state while the process lives, and the new row is drawn again from it when it binds: an error state is not filtered out (`Row:234`). The row's own saved state does not run in the app: the status row has no key in `preferences.xml`, and a preference without a key is neither asked for its state nor given it back (the depth check's reading). **Read**; not run |
| **A second tap on "Backup" after a refused backup** | The first work the screen can see is the new one: the enqueue, which deletes the old failed work and inserts the new one in one transaction, stands before the first query on WorkManager's one executor (the depth check's reading of 2.9.1's class files). **The row keeps the earlier refusal's sentence, with the server's old words, until the new backup publishes its first state;** the button says "Backup" meanwhile. As today after any finished run. **Read; run by nobody, and no test is built for it** (ruling 224 (7); for the later story on the screen) |
| A refused manual backup, then an automatic one that the server takes | The automatic run is not observed: the row keeps the refusal until the next tap or the end of the process, as today's "Error" does |
| A refusal's result without a kind the app knows | The row would read "The mail server refused a message ()…". The worker never writes such data (`refusalData` is reached with at least one refused kind); no fallback is built (ruling 224 (7)) |
| A reopened screen, the same process | The repository still holds the error state, and the row shows it; the view model of the new screen observes nothing until the next tap (**read**; not run) |
| After the process has died | The repository starts at its initial state: the idle row. The reason is not shown again (the story's limit 6) |
| The idle row's date (**WA-2**) | Unchanged code. The date is the newest watermark of all kinds, so it moves when the other kinds are backed up while one is held back |
| A waiting backup beside a refusal | A `MANUAL` backup that waits shows "Waiting for another backup to finish…" (U-086); when its turn comes it runs as any other. A quiet backup's refusal is not shown, also while a manual one waits |
| **Never the general failure reason** | `failureOf` reads `KEY_FAILURE_REASON` only to compare it with the one constant, and shows nothing of it. S4 gives a failure whose reason is a library's exception text and expects the old row |

### 3.7 BUG-057's first criterion, a part of its own (ruling 221) — B57

```kotlin
                        // BUG-057 (AC-1): the folder is opened here, and the run asks once more whether it is cancelled,
                        // right before the upload. A cancel that came while the folder was being opened (for a run's
                        // first message two logins and a SELECT) begins no upload. The seam opens the folder again and
                        // gets the one the transport has.
                        transport.openFolder(cursor.type, preferences.dataTypePreferences)
                        currentCoroutineContext().ensureActive()
```

The two lines stand inside the `try` of the upload, before the call of `appendBatchAndUpdateWatermark`, which stays as it is and opens the folder a second time; the adapter hands out the folder it has (`Adapter:440-450`, **read**), so the real transport sends nothing more. A cancel that comes while the first `openFolder` runs is seen by the check, and the run ends as a cancellation before an upload begins. A double that counts calls sees `openFolder` twice for each message: that is why two existing tests change.

| | With the part | Without it (`PART_B57 = False`) |
|---|---|---|
| Edits | B-1 (`BW`); BT-1 (`LateVisibleSmsBackupTest.kt:408`); BT-2 to BT-4 (`LateVisibleSmsRegressionTest.kt:123`, `:125`, `:128`) | none of them |
| New file | F-8 `CancelBeforeUploadTest.kt` (test C1) | not written |
| The complete change | the tool's state `final` | the state `fixed` |
| `BW` | blob `7837821def851295e4c10972c40d89da44d0256f` | blob `2eb65ab59842b0bb296f9f491a7f3e812a9e573d` |
| Injections | MB-1; R-49-14 and R-49-16 (BUG-057's AC-6) | they go; all others stay, and the tool has their blobs for both states |
| Runs | 51 (M-14 twice: Amendment A2) | 46 |
| Tests | 1164 | 1163 |
| Change record | CR-025 was applied with the part (ruling 223 (6)): its edits Q-1 to Q-8 stand in the two contracts, which say "it is part of v8 (BUG-057, AC-1; not in the code until story U-088 is done with that part)" | **An amendment of this plan is not enough:** a correction record takes CR-025's eight Q texts out of CNTR-MODERNIZATION-004 and -007, and the record's close runs with `PART_B57 = False` (its close-out edits Y-1 to Y-9 go) |
| The steps | I3 and I4 as written | I3 and I4 go; the whole suite of I2 is then the one before the injections |

No test, no injection and no expected failing set of the story depends on the part: the story's tests do not count `openFolder`, and the two lines stand inside the `try`, so that the injections that touch the catch behave alike (**derived**; the plan review derived the sets for the state with the part and checked the other state's blobs only). A double that records calls sees `openFolder` twice for each message, which the story's "same transport calls" does not allow by its letter; ruling 221 and BUG-057's AC-6 cover it, and the real adapter sends nothing more (the plan review's O-5).

**What the part does not do** (BUG-057 stays open): its AC-2 (the scripted server holding the `SELECT`), AC-3 (an upload that itself lasts longer than the grace: a large message on a slow uplink is still cut; whether the grace should then count from the upload's last byte is that record's question), AC-4 (the three neighbours). **Shown:** with a double, that the check ends the run before the upload (C1). **Not shown:** anything with real sockets or on a device (section 10).

## 4. Exact Changes

`T-1` (section 5) holds every old and new text word for word and applies them; each old text is found exactly once, or nothing is written. A file keeps its line ends (CRLF in the working tree, LF in Git). The lists, in the order of their application:

**S, R and H: the test side (step `tests`).**

| Edit | File | The old text begins | Lines |
|------|------|---------------------|-------|
| S-1 | `Server` | `begins with "+" also reads the message's text; [CLOSE] closes the connecti` | 1 become 2 |
| S-2 | `Server` | `val ended = AtomicInteger()` | 1 become 5 |
| S-3 | `Server` | `var searchReply = "OK done"` | 1 become 5 |
| S-4 | `Server` | `"SELECT" -> send("* 0 EXISTS")` | 1 become 5 |
| S-5 | `Server` | `var message: Long? = null` | 1 become 2 |
| S-6 | `Server` | `if (step.startsWith("$TAG OK")) stored.add(message ?: NO_TEXT)` | 1 become 4 |
| S-7 | `Server` | `received.add(message)` | 1 become 3 |
| S-8 | `Server` | `private val DATE = Regex("X-smssync-date: ([0-9]+)")` | 1 become 2 |

| Edit | File | The old text begins | Lines |
|------|------|---------------------|-------|
| R-1 | `RefusedAppendTest.kt` | `* BackupWorker on top. What an upload promises: CNTR-MODERNIZATION-007 v3,` | 1 become 2 |
| R-2 | `RefusedAppendTest.kt` | `/** AC-2: the server refuses at once, so the text is never sent. */` | 7 become 6 |
| R-3 | `RefusedAppendTest.kt` | `* The first refusal has no text, so its reply is the bare status word.` | 2 become 4 |
| R-4 | `RefusedAppendTest.kt` | `assertThat(upload(D + 2000, folder = folder)).isEqualTo(D + 2000)` | 2 become 4 |
| R-5 | `RefusedAppendTest.kt` | `/** AC-1: a retry is asked for, watermark, record and count do not move, t` | 1 become 1 |
| R-6 | `RefusedAppendTest.kt` | `assertThat(backup(harness)).isEqualTo("retry; watermark none; 0 recorded; ` | 2 become 3 |
| R-7 | `RefusedAppendTest.kt` | `assertThat(backup(harness)).isEqualTo("retry; watermark D+0; 1 recorded; o` | 1 become 1 |
| R-8 | `RefusedAppendTest.kt` | `/** The exception of the library's ordinary commands, with the server's wo` | 4 become 4 |
| R-9 | `RefusedAppendTest.kt` | `const val PHONE = "+15550510001"` | 1 become 5 |

| Edit | File | The old text begins | Lines |
|------|------|---------------------|-------|
| H-1 | `HungConnectionTest.kt` | `assertWithMessage("the refused backup").that(backup(newTransport()))` | 2 become 2 |

**N: the version that does nothing (step `stub`).**

| Edit | File | The old text begins | Lines |
|------|------|---------------------|-------|
| N-1 | `BW` | `import kotlinx.coroutines.ensureActive` | 2 become 3 |
| N-2 | `BW` | `) : CoroutineWorker(context, params) {` | 3 become 10 |
| N-3 | `BW` | `const val KEY_FAILURE_REASON = "failure_reason"` | 1 become 7 |
| N-4 | `BW` | `} else null` | 4 become 65 |
| N-5 | `Retry` | `import androidx.work.ListenableWorker` | 1 become 2 |
| N-6 | `Retry` | `* Call this only where a run asks for a retry, never at its start.` | 3 become 7 |
| N-7 | `Retry` | `return ListenableWorker.Result.failure(workDataOf(BackupWorker.KEY_FAILURE` | 1 become 1 |
| N-8 | `Cursors` | `import java.util.ArrayList;` | 1 become 2 |
| N-9 | `Cursors` | `@Override public boolean hasNext() {` | 1 become 9 |
| N-10 | `Marks` | `public long getMostRecentSyncedDate() {` | 1 become 45 |
| N-11 | `Adapter` | `/** Package-private test seam: returns the resolved TrustedSocketFactory. ` | 1 become 9 |
| N-12 | `strings.xml` | `<string name="status_canceled">Canceled</string>` | 1 become 3 |

**U: the behaviour (step `fix`).**

| Edit | File | The old text begins | Lines |
|------|------|---------------------|-------|
| U-1 | `Folder` | `// BUG-051 (see NOTICE): only a final OK says that the message is stored.` | 5 become 6 |
| U-2 | `NOTICE` | `Changes made since then, by SMS Backup+ (behavior changes unless noted):` | 2 become 9 |
| U-3 | `Adapter` | `import com.fsck.k9.mail.store.imap.ImapStore;` | 1 become 2 |
| U-4 | `Adapter` | `* {@code result.getMaxDate()} independently. The confirmation is the serve` | 4 become 6 |
| U-5 | `Adapter` | `return result.getMaxDate();` | 5 become 9 |
| U-6 | `Adapter` | `* XOAuth2 first (subtype of AuthenticationFailed), then AuthenticationFail` | 3 become 4 |
| U-7 | `Port` | `* <p><b>Confirmed append (CNTR-MODERNIZATION-007 v3, Rule 6; BUG-010, BUG-` | 3 become 6 |
| U-8 | `Port` | `* @throws MailException on any IMAP failure, a refusal by the server inclu` | 2 become 2 |
| U-9 | `Marks` | `for (DataType type : DataType.values()) {` | 3 become 4 |
| U-10 | `BW` | `import com.zegoggles.smssync.mail.transport.MailTransport` | 1 become 2 |
| U-11 | `BW` | `setProgress(workDataOf(PROGRESS_KEY_STATE to STATE_CALC))` | 3 become 6 |
| U-12 | `BW` | `Log.i(TAG, "BackupWorker: nothing to backup")` | 2 become 3 |
| U-13 | `BW` | `* if batch N succeeds and batch N+1 fails, batch N's watermark remains com` | 3 become 14 |
| U-14 | `BW` | `val cursor = cursors.next()` | 2 become 6 |
| U-15 | `BW` | `// U-053 (TE-003): delegate confirmed-append + watermark gating to the` | 3 become 11 |
| U-16 | `BW` | `Log.i(TAG, "BackupWorker: backup complete, backedUp=$backedUpItems")` | 2 become 5 |
| U-17 | `BW` | `/**` | 2 become 65 |
| U-18 | `BW` | `* @throws MailException if [openFolder] or [appendMessages] fails` | 1 become 2 |
| U-19 | `BW` | `val newTransport = mailTransportFactory.create()` | 1 become 2 |
| U-20 | `BW` | `} else {` | 4 become 5 |
| U-21 | `VM` | `import androidx.lifecycle.viewModelScope` | 1 become 2 |
| U-22 | `VM` | `import com.zegoggles.smssync.service.exception.EncryptionDegradedException` | 1 become 2 |
| U-23 | `VM` | `WorkInfo.State.FAILED ->` | 5 become 4 |
| U-24 | `VM` | `private fun mapBackupProgressState(progressState: String): SmsSyncState? {` | 1 become 16 |
| U-25 | `Row` | `import com.zegoggles.smssync.activity.events.PerformAction;` | 1 become 2 |
| U-26 | `Row` | `import com.zegoggles.smssync.service.exception.EncryptionDegradedException` | 1 become 2 |
| U-27 | `Row` | `} else {` | 3 become 7 |
| U-28 | `Row` | `private void setViewAttributes(final SmsSyncState state) {` | 1 become 16 |

**BT and B: BUG-057's part (steps `b57tests` and `b57fix`).**

| Edit | File | The old text begins | Lines |
|------|------|---------------------|-------|
| BT-1 | `LateVisibleSmsBackupTest.kt` | `assertThat(run.calls).containsExactly("checkSettings", "openFolder", "appe` | 1 become 1 |
| BT-2 | `LateVisibleSmsRegressionTest.kt` | `"run=1\|watermark=1700000002000\|calls=[checkSettings, openFolder, appendM` | 1 become 1 |
| BT-3 | `LateVisibleSmsRegressionTest.kt` | `"run=2\|watermark=1700000003000\|calls=[checkSettings, openFolder, appendM` | 1 become 1 |
| BT-4 | `LateVisibleSmsRegressionTest.kt` | `"run=3\|watermark=1700000005000\|calls=[checkSettings, openFolder, appendM` | 1 become 1 |

| Edit | File | The old text begins | Lines |
|------|------|---------------------|-------|
| B-1 | `BW` | `try {` | 2 become 8 |

**`git diff --numstat`, added and removed lines** (from the clone). After N, for `app/src/main` and `k9mail-vendored`: `8 0` K9MailTransport.java, `44 0` DataTypePreferences.java, `9 0` BackupCursors.java, `75 0` BackupWorker.kt, `7 2` WorkerRetry.kt, `2 0` strings.xml, `43 1` NegativeImapResponseException.java. After U, for the code folders: `18 2` MainViewModel.kt, `21 0` StatusPreference.java, `19 3` K9MailTransport.java, `8 5` MailTransport.java, `45 0` DataTypePreferences.java, `9 0` BackupCursors.java, `174 2` BackupWorker.kt, `7 2` WorkerRetry.kt, `2 0` strings.xml, `1 1` HungConnectionTest.kt, `21 12` RefusedAppendTest.kt, `22 2` ScriptedImapServer.kt, `7 0` NOTICE, `3 2` ImapFolder.java, `43 1` NegativeImapResponseException.java. At the end: `18 2` MainViewModel.kt, `21 0` StatusPreference.java, `19 3` K9MailTransport.java, `8 5` MailTransport.java, `45 0` DataTypePreferences.java, `9 0` BackupCursors.java, `180 2` BackupWorker.kt, `7 2` WorkerRetry.kt, `2 0` strings.xml, `1 1` HungConnectionTest.kt, `21 12` RefusedAppendTest.kt, `22 2` ScriptedImapServer.kt, `1 1` LateVisibleSmsBackupTest.kt, `3 3` LateVisibleSmsRegressionTest.kt, `7 0` NOTICE, `3 2` ImapFolder.java, `43 1` NegativeImapResponseException.java. New files are untracked and have no pair.


**IC-3.** No edit touches `RestoreWorker.kt`, `BackupItemsFetcher.java`, `BackupQueryBuilder.java`, `BulkFetcher.java`, `BackupTurn.kt`, `WorkerCancellation.kt`, `State.java`, anything under `scheduler/`, a Gradle file or the manifest. `Retry` (N-5 to N-7): `retryOrGiveUp(tag, site, giveUpData: Data? = null)`; without the third argument it returns what it returned before.

**IC-6, the comments.** U-13 (the KDoc of `backupCursors`), U-18 (the seam's `@throws`), U-7 and U-8 (the port's javadoc of `appendMessages`), U-4 and U-6 (the adapter's).

## 5. New Files, and the Tool

The tool writes each file from this section; a blob is what Git stores for it.

#### F-1 `app/src/main/java/com/zegoggles/smssync/mail/transport/MessageRefusedException.java`

Blob `cdf287442bea1daeabc1a13c9cf774195fd2d8d9`. The port's type for a refused message, and the one filter. Written at the step `stub`.

```java
/*
 * Copyright (c) 2026 SMS Backup+
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.zegoggles.smssync.mail.transport;

import androidx.annotation.Nullable;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * U-088: the mail server has refused a message. Its final (tagged) reply to the message's
 * {@code APPEND} was not {@code OK}. Nothing else has this type: not a refused {@code SELECT},
 * {@code NOOP} or search, not a refused login, not an I/O error (CNTR-MODERNIZATION-007, Rule 6).
 *
 * <p>Consumers tell it by type, never by text (Rule 2). It carries the server's free text, filtered
 * and ready to show, or says that there is none. The exception's own message is that of every
 * {@link MailException}: the text of its cause, which goes to the device log and is never shown.
 */
public class MessageRefusedException extends MailException {

    /** The longest text that is shown, in UTF-16 units; the last one is then an ellipsis. */
    static final int MAX_SHOWN = 200;

    private static final String ELLIPSIS = "\u2026";

    private final String serverText;

    /**
     * @param serverText the server's free text as {@link #textToShow} gives it, or null when there is none
     * @param cause      the library's exception with the command and the whole reply, for the device log
     */
    public MessageRefusedException(@Nullable String serverText, @Nullable Throwable cause) {
        super(cause);
        this.serverText = serverText;
    }

    /** @return the server's free text, filtered and ready to show, or null when it gave none */
    @Nullable
    public String getServerText() {
        return serverText;
    }

    /**
     * The one filter between the server's words and the screen, in this order. Control, format, line,
     * paragraph and space characters, and a surrogate without its partner, become one space each run,
     * and the ends are trimmed. The account's user name is replaced by an ellipsis, in any case of its
     * letters; it is searched as the text has it, so a name with characters outside ASCII is not found
     * in a text that was sent as UTF-8 (the library reads one character for each byte), and a name
     * written in another form is not found. A text longer than {@link #MAX_SHOWN} UTF-16 units is cut
     * so that it has at most that many and ends in an ellipsis; no surrogate pair is split.
     *
     * @param raw      what followed the status word and the optional code in brackets, or null
     * @param userName the account's user name; null or empty replaces nothing
     * @return the text to show, or null when nothing is left
     */
    @Nullable
    static String textToShow(@Nullable String raw, @Nullable String userName) {
        if (raw == null) return null;
        final StringBuilder clean = new StringBuilder(raw.length());
        boolean afterSpace = true;
        for (int i = 0; i < raw.length(); ) {
            final int c = raw.codePointAt(i);
            i += Character.charCount(c);
            if (isSpaceOrNotShown(c)) {
                if (!afterSpace) clean.append(' ');
                afterSpace = true;
            } else {
                clean.appendCodePoint(c);
                afterSpace = false;
            }
        }
        String text = clean.toString().trim();
        if (userName != null && !userName.isEmpty()) {
            text = Pattern.compile(Pattern.quote(userName), Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE)
                    .matcher(text).replaceAll(Matcher.quoteReplacement(ELLIPSIS));
        }
        if (text.length() > MAX_SHOWN) {
            int end = MAX_SHOWN - 1;
            if (Character.isHighSurrogate(text.charAt(end - 1))) end--;
            text = text.substring(0, end) + ELLIPSIS;
        }
        return text.isEmpty() ? null : text;
    }

    /** Unicode Cc, Cf, Zl, Zp and Zs, and a surrogate without its partner. */
    private static boolean isSpaceOrNotShown(int c) {
        switch (Character.getType(c)) {
            case Character.CONTROL:
            case Character.FORMAT:
            case Character.LINE_SEPARATOR:
            case Character.PARAGRAPH_SEPARATOR:
            case Character.SPACE_SEPARATOR:
            case Character.SURROGATE:
                return true;
            default:
                return false;
        }
    }
}
```

#### F-2 `app/src/main/java/com/zegoggles/smssync/service/exception/RefusedBackupException.java`

Blob `8935e5206297ea3f08dff67832a305c3243bb168`. What the screen's error state carries. Written at the step `stub`.

```java
package com.zegoggles.smssync.service.exception;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.zegoggles.smssync.R;
import com.zegoggles.smssync.mail.DataType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * U-088: what the screen's error state carries when a backup started there has ended because the mail
 * server refused a message: the refused kinds, in the worker's order, and the server's filtered text for
 * the first of them, or null. The status row makes its own sentence of the two; every other reader of
 * the state gets the general error text. The exception's message is fixed words: it names no kind and
 * holds nothing the server said.
 */
public class RefusedBackupException extends Exception implements LocalizableException {
    public final @NonNull List<DataType> kinds;
    public final @Nullable String serverText;

    public RefusedBackupException(@NonNull List<DataType> kinds, @Nullable String serverText) {
        super("The mail server refused a message");
        this.kinds = Collections.unmodifiableList(new ArrayList<DataType>(kinds));
        this.serverText = serverText;
    }

    @Override
    public int errorResourceId() {
        return R.string.status_unknown_error;
    }
}
```

#### F-3 `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/NegativeImapResponseException.java`

Blob `bbc6ee7db6d280427aef24cdba2cdf3ffc7e77e3`. The vendored file in full, in place of the one at `START` (19 lines there): public, with the nested `RefusedAppend`. Written at the step `stub`; nothing throws the nested type before U-1.

```java
package com.fsck.k9.mail.store.imap;

import com.fsck.k9.mail.MessagingException;

// U-088 (see NOTICE): public, so that the app can name the nested RefusedAppend.
public class NegativeImapResponseException extends MessagingException {
    private static final long serialVersionUID = 3725007182205882394L;


    private final String alertText;


    public NegativeImapResponseException(String message, String alertText) {
        super(message, true);
        this.alertText = alertText;
    }

    public String getAlertText() {
        return alertText;
    }

    /**
     * U-088 (see NOTICE): the server's final (tagged) reply to an APPEND was not OK. ImapFolder.appendMessages
     * throws it at that one place, and nothing else does, so that a caller can tell a refused message from
     * every other refused command by type.
     */
    public static final class RefusedAppend extends NegativeImapResponseException {
        private static final long serialVersionUID = 1L;

        private final String responseText;

        RefusedAppend(String message, ImapResponse response) {
            super(message, AlertResponse.getAlertText(response));
            this.responseText = freeText(response);
        }

        /**
         * The reply's free text: what follows the status word NO or BAD and an optional response code in
         * brackets, as the parser has read it (one character for each byte, up to the end of the line).
         * Null when there is none, and for a reply with another status word.
         */
        public String getResponseText() {
            return responseText;
        }

        static String freeText(ImapResponse response) {
            if (response.size() < 2) {
                return null;
            }
            Object status = response.get(0);
            if (!ImapResponseParser.equalsIgnoreCase(status, Responses.NO) &&
                    !ImapResponseParser.equalsIgnoreCase(status, Responses.BAD)) {
                return null;
            }
            int text = response.get(1) instanceof ImapList ? 2 : 1;
            if (response.size() != text + 1 || !(response.get(text) instanceof String)) {
                return null;
            }
            return (String) response.get(text);
        }
    }
}
```

#### F-4 `app/src/test/java/com/zegoggles/smssync/mail/transport/RefusalTextTest.kt`

Blob `2b79ad35046f292815c179e4a2c21bbe30a63c9b`. Ten tests (X1 to X10).

```kotlin
package com.zegoggles.smssync.mail.transport

import android.content.Context
import com.fsck.k9.mail.internet.MimeMessage
import com.fsck.k9.mail.internet.MimeMessageHelper
import com.fsck.k9.mail.internet.TextBody
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.ConversionResult
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.mail.TlsTrustPolicy
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.GO_AHEAD
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.TAG
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.service.SmsFixture
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * U-088 (AC-5): what crosses the mail port when the server refuses a message: an exception type of its own, with
 * the server's free text ready to show. The adapter, the vendored ImapFolder and its connection are the real
 * ones; only the server is scripted, and its account's user name is "user". The last two tests call the one
 * filter directly, for inputs that cannot come over this server's connection.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class RefusalTextTest {

    private lateinit var context: Context
    private lateinit var server: ScriptedImapServer
    private lateinit var transport: K9MailTransport

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        server = ScriptedImapServer()
        transport = K9MailTransport(context, MailTransportConfig(server.uri, TlsTrustPolicy.SYSTEM_VALIDATED))
    }

    @After
    fun tearDown() {
        if (::transport.isInitialized) transport.closeFolders()
        server.close()
    }

    /** The type, the text after the code in brackets, and the library's exception as the cause, with the whole reply for the device log. */
    @Test
    fun refusedAppend_isAMessageRefusedException_withTheServersWords() {
        server.onAppend(GO_AHEAD, "$TAG NO [OVERQUOTA] Mailbox is full")
        val e = failureOfAnUpload()
        assertWithMessage("what the port gives for \"NO [OVERQUOTA] Mailbox is full\"").that(described(e))
            .isEqualTo("MessageRefusedException: Mailbox is full")
        assertWithMessage("cause of the refusal").that(e.cause?.javaClass?.simpleName).isEqualTo("RefusedAppend")
        assertWithMessage("message of the cause of the refusal").that(e.cause?.message.orEmpty()).contains("NO, [OVERQUOTA], Mailbox is full")
    }

    @Test
    fun replyWithoutWords_hasNoText() {
        for (reply in listOf("NO", "NO [LIMIT]", "NO \t \u0001 ", "BAD [CLIENTBUG] \u0007")) {
            assertWithMessage("what the port gives for a reply without words (${reply.length} characters)").that(refusal(reply))
                .isEqualTo("MessageRefusedException: <none>")
        }
    }

    @Test
    fun controlCharactersAndLineBreaks_becomeOneSpace() {
        assertWithMessage("what the port gives for a reply with a line feed and a tab").that(refusal("BAD Message\n\tis too large"))
            .isEqualTo("MessageRefusedException: Message is too large")
        assertWithMessage("what the port gives for a reply with a no-break space, a soft hyphen and a control character")
            .that(refusal("NO caf\u00e9 \u00a0\u00ad zero\u0085width")).isEqualTo("MessageRefusedException: caf\u00e9 zero width")
    }

    @Test
    fun longText_isCutTo200_andEndsInAnEllipsis() {
        val long = (0 until 300).joinToString("") { ('a' + it % 26).toString() }
        assertWithMessage("what the port gives for a text of 300 characters").that(refusal("NO $long"))
            .isEqualTo("MessageRefusedException: " + long.take(199) + "\u2026")
    }

    /** The server's account is "user". The second text has the name across the limit of 200. */
    @Test
    fun userName_isReplacedInAnyCase_beforeTheTextIsCut() {
        assertWithMessage("what the port gives for a text with the user name").that(refusal("NO Quota of USER and User exceeded for user"))
            .isEqualTo("MessageRefusedException: Quota of \u2026 and \u2026 exceeded for \u2026")
        assertWithMessage("what the port gives for a text with the user name across the limit")
            .that(refusal("NO " + "x".repeat(197) + "user is over quota"))
            .isEqualTo("MessageRefusedException: " + "x".repeat(197) + "\u2026 \u2026")
    }

    /** A tagged reply with another status word is a refusal by the story's definition; the parser splits it into tokens. */
    @Test
    fun otherStatusWord_isARefusalWithoutText() {
        assertWithMessage("what the port gives for the final reply \"FOO bar baz\"").that(refusal("FOO bar baz"))
            .isEqualTo("MessageRefusedException: <none>")
    }

    @Test
    fun formatCharactersAndMarkup_arePassedOnAsTheyAre() {
        assertWithMessage("what the port gives for a text with format characters, markup and a link").that(refusal("NO $TRICKY"))
            .isEqualTo("MessageRefusedException: $TRICKY")
    }

    /** P-1: no other refused command has the type, the search for the new message's id after an OK included. */
    @Test
    fun searchRefusedAfterTheOk_isNotARefusal_norIsARefusedSelect() {
        server.onAppend(GO_AHEAD, "$TAG OK stored")
        server.searchReply = "NO Search is off"
        assertWithMessage("what the port gives when the search after the OK is refused").that(described(failureOfAnUpload()).substringBefore(':'))
            .isEqualTo("MailException")
        server.selectReply = "NO Folder is locked"
        val other = K9MailTransport(context, MailTransportConfig(server.uri, TlsTrustPolicy.SYSTEM_VALIDATED))
        val opened = try {
            other.openFolder(DataType.MMS, Preferences(context).dataTypePreferences)
            "returned normally"
        } catch (e: MailException) {
            e.javaClass.simpleName
        } finally {
            other.closeFolders()
        }
        assertWithMessage("what the port gives when the SELECT is refused").that(opened).isEqualTo("MailException")
    }

    /** The filter itself: an empty or missing user name replaces nothing. */
    @Test
    fun emptyOrMissingUserName_replacesNothing() {
        assertWithMessage("the text with an empty user name").that(MessageRefusedException.textToShow("Mailbox is full", ""))
            .isEqualTo("Mailbox is full")
        assertWithMessage("the text without a user name").that(MessageRefusedException.textToShow("Mailbox is full", null))
            .isEqualTo("Mailbox is full")
    }

    /** The filter itself: the cut splits no surrogate pair, and a surrogate without its partner is not shown. */
    @Test
    fun noCharacterIsCutInHalf() {
        val faces = "\ud83d\ude00".repeat(150)
        val cut = MessageRefusedException.textToShow("a$faces", null)!!
        assertWithMessage("length, last character and the one before it, of 301 units cut after an odd number")
            .that("${cut.length} ${cut.last() == '\u2026'} ${Character.isLowSurrogate(cut[cut.length - 2])}").isEqualTo("200 true true")
        val even = MessageRefusedException.textToShow(faces, null)!!
        assertWithMessage("length, last character and the one before it, of 300 units cut after an even number")
            .that("${even.length} ${even.last() == '\u2026'} ${Character.isLowSurrogate(even[even.length - 2])}").isEqualTo("199 true true")
        assertWithMessage("a surrogate without its partner, and characters that are not shown")
            .that(MessageRefusedException.textToShow("a\ud83d b\u200b\u202ec\u2028d", null)).isEqualTo("a b c d")
    }

    // ---- Helpers ----------------------------------------------------------------------------------------------

    /** One upload whose final reply is [reply] after the go-ahead, and what the port gave for it. */
    private fun refusal(reply: String): String {
        server.onAppend(GO_AHEAD, "$TAG $reply")
        return described(failureOfAnUpload())
    }

    private fun described(e: MailException) =
        e.javaClass.simpleName + ": " + ((e as? MessageRefusedException)?.serverText ?: "<none>")

    private fun failureOfAnUpload(): MailException {
        val result = ConversionResult(DataType.SMS)
        val message = MimeMessage()
        message.setHeader("Message-ID", "<$D@test>")
        message.setHeader("X-smssync-date", D.toString())
        MimeMessageHelper.setBody(message, TextBody("text"))
        result.add(message, emptyMap())
        try {
            transport.appendMessages(transport.openFolder(DataType.SMS, Preferences(context).dataTypePreferences), result)
        } catch (e: MailException) {
            return e
        }
        throw AssertionError("no exception was thrown: the upload returned")
    }

    private companion object {
        const val D = SmsFixture.D
        const val TRICKY = "100%s %1\$d <b>x</b> https://example.org"
    }
}
```

#### F-5 `app/src/test/java/com/zegoggles/smssync/mail/transport/RefusedKindsTest.kt`

Blob `c52ddfa73d610223ffd213d8df791c5c7c07126f`. Twelve tests (K1 to K8e).

```kotlin
package com.zegoggles.smssync.mail.transport

import android.content.Context
import android.provider.CallLog
import androidx.preference.PreferenceManager
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.mail.TlsTrustPolicy
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.ACCEPTED
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.CLOSE
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.GO_AHEAD
import com.zegoggles.smssync.mail.transport.ScriptedImapServer.Companion.TAG
import com.zegoggles.smssync.service.BackupType
import com.zegoggles.smssync.service.LateSmsHarness
import com.zegoggles.smssync.service.MmsWithAddressAndText
import com.zegoggles.smssync.service.ProviderDouble
import com.zegoggles.smssync.service.RefusedTestAttempt
import com.zegoggles.smssync.service.SmsFixture
import com.zegoggles.smssync.service.registerProvider
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/**
 * U-088 (AC-1 to AC-3): a message the mail server refuses holds back only its own kind. The worker is the real
 * BackupWorker, the adapter, the vendored mail library and the sockets are the real ones, on the loopback
 * address; only the server is scripted, one script for each APPEND in the order of their arrival. All three
 * kinds are enabled and there is no limit per backup.
 *
 * The phone has SMS at D+0, D+1 and D+2 (seconds), MMS at D+120 and D+180 and calls at D+300 and D+360, as far
 * as a test adds them. A message is named by its kind and those seconds: "MMS+120".
 *
 * Every attempt runs inside the limit of [RefusedTestAttempt]; a connection the client leaves alone is closed
 * by the server after 30 s. No test can hang.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class RefusedKindsTest {

    private lateinit var context: Context
    private lateinit var harness: LateSmsHarness
    private lateinit var server: ScriptedImapServer
    private lateinit var mms: ProviderDouble
    private lateinit var calls: ProviderDouble

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        harness = LateSmsHarness(context)
        // Rule 4b: a REGULAR run ends at once while auto backup is off, and off is the default.
        PreferenceManager.getDefaultSharedPreferences(context).edit().putBoolean("enable_auto_sync", true).commit()
        mms = harness.registerMms()
        registerProvider(context, "mms", MmsWithAddressAndText(mms, PHONE))
        calls = harness.registerCallLog()
        harness.dataTypePreferences.setBackupEnabled(true, DataType.CALLLOG)
        server = ScriptedImapServer()
        ShadowLog.clear()
    }

    @After
    fun tearDown() {
        if (::server.isInitialized) server.close()
    }

    // ---- AC-1, AC-2: the run goes on with the other kinds -----------------------------------------------------

    /** AC-1 (a): the second of three SMS is refused, after its text. A manual backup then ends as a failure, at once. */
    @Test
    fun secondSmsRefused_theOtherKindsAreBackedUp_manual() = secondSmsRefused(BackupType.MANUAL, "failure(message_refused)")

    /** AC-1 (a): the same in an automatic backup, which asks for a retry of the new refusal. */
    @Test
    fun secondSmsRefused_theOtherKindsAreBackedUp_regular() = secondSmsRefused(BackupType.REGULAR, "retry")

    private fun secondSmsRefused(type: BackupType, end: String) {
        threeSms(); oneMms(); oneCall()
        server.onAppend(*ACCEPTED.toTypedArray())
        server.onAppend(GO_AHEAD, "$TAG NO [OVERQUOTA] Mailbox is full")
        val ended = backup(type)
        assertWithMessage("on the server after the $type backup").that(held()).isEqualTo("[SMS+0, MMS+120, CALLLOG+300]")
        assertWithMessage("offered to the server by the $type backup").that(offered()).isEqualTo("[SMS+0, SMS+1, MMS+120, CALLLOG+300]")
        assertWithMessage("APPEND commands of the $type backup").that(server.commandsNamed("APPEND").size).isEqualTo(4)
        assertWithMessage("end of the $type backup").that(ended).isEqualTo(end)
        assertWithMessage("what the $type backup left").that(left()).isEqualTo("SMS D+0; MMS D+120; CALLLOG D+300; 1 recorded; marked [SMS]")
        // AC-2, the count: of the five rows two SMS wait from the refusal on, so the other kinds count up to three.
        assertWithMessage("counts the $type backup published").that(last.progress.toString())
            .isEqualTo("[1 of 5 SMS, 2 of 3 MMS, 3 of 3 CALLLOG]")
    }

    /** AC-1 (b): the first of two MMS is refused. */
    @Test
    fun firstMmsRefused_theCallIsBackedUp_andTheSecondMmsIsNotOffered() {
        oneMms(); mms.add(D / 1000 + 180, null, null, type = SmsFixture.SENT); oneCall()
        server.onAppend(GO_AHEAD, "$TAG NO [OVERQUOTA] Mailbox is full")
        val ended = backup(BackupType.MANUAL)
        assertWithMessage("on the server after a backup whose first MMS was refused").that(held()).isEqualTo("[CALLLOG+300]")
        assertWithMessage("offered to the server by a backup whose first MMS was refused").that(offered()).isEqualTo("[MMS+120, CALLLOG+300]")
        assertWithMessage("end of a backup whose first MMS was refused").that(ended).isEqualTo("failure(message_refused)")
        assertWithMessage("what a backup left whose first MMS was refused").that(left())
            .isEqualTo("SMS none; MMS none; CALLLOG D+300; 0 recorded; marked [MMS]")
    }

    /** AC-1 (c), a guard: the calls are the last kind, so the run ends at the refusal as it did before. */
    @Test
    fun firstCallRefused_theSmsIsStored_andTheSecondCallIsNotOffered() {
        harness.sms.add(D, PHONE, "sms 0"); oneCall(); calls.add(D + 360_000, PHONE, null, type = CallLog.Calls.INCOMING_TYPE)
        server.onAppend(*ACCEPTED.toTypedArray())
        server.onAppend(GO_AHEAD, "$TAG NO [OVERQUOTA] Mailbox is full")
        backup(BackupType.MANUAL)
        assertWithMessage("on the server after a backup whose first call was refused").that(held()).isEqualTo("[SMS+0]")
        assertWithMessage("offered to the server by a backup whose first call was refused").that(offered()).isEqualTo("[SMS+0, CALLLOG+300]")
        assertWithMessage("watermarks and record after a backup whose first call was refused").that(left().substringBefore("; marked"))
            .isEqualTo("SMS D+0; MMS none; CALLLOG none; 1 recorded")
    }

    /** AC-1 (d): a full mailbox refuses one message of each kind. */
    @Test
    fun everyKindRefused_threeAppends_nothingStored() {
        harness.sms.add(D, PHONE, "sms 0"); oneMms(); oneCall()
        repeat(3) { server.onAppend(GO_AHEAD, "$TAG NO [OVERQUOTA] Mailbox is full") }
        val ended = backup(BackupType.MANUAL)
        assertWithMessage("offered to the server when the mailbox is full").that(offered()).isEqualTo("[SMS+0, MMS+120, CALLLOG+300]")
        assertWithMessage("on the server when the mailbox is full").that(held()).isEqualTo("[]")
        assertWithMessage("end of the backup when the mailbox is full").that(ended).isEqualTo("failure(message_refused)")
        assertWithMessage("what the backup left when the mailbox is full").that(left())
            .isEqualTo("SMS none; MMS none; CALLLOG none; 0 recorded; marked [SMS, MMS, CALLLOG]")
    }

    /** AC-1 (e): a refusal that comes instead of the go-ahead does the same; the message's text is then never sent. */
    @Test
    fun refusalWithoutTheGoAhead_doesTheSame() {
        threeSms(); oneMms(); oneCall()
        server.onAppend(*ACCEPTED.toTypedArray())
        server.onAppend("$TAG NO [OVERQUOTA] Mailbox is full")
        val ended = backup(BackupType.MANUAL)
        assertWithMessage("on the server after a refusal without the go-ahead").that(held()).isEqualTo("[SMS+0, MMS+120, CALLLOG+300]")
        assertWithMessage("APPEND commands of a backup with a refusal without the go-ahead").that(server.commandsNamed("APPEND").size).isEqualTo(4)
        assertWithMessage("end of a backup with a refusal without the go-ahead").that(ended).isEqualTo("failure(message_refused)")
        assertWithMessage("what a backup with a refusal without the go-ahead left").that(left())
            .isEqualTo("SMS D+0; MMS D+120; CALLLOG D+300; 1 recorded; marked [SMS]")
    }

    /** AC-4 (e), (g): the next backup offers the held-back SMS, and nothing a second time; when the server takes them, no mark is left. */
    @Test
    fun nextBackup_takesTheHeldBackSms_andNothingTwice() {
        threeSms(); oneMms(); oneCall()
        server.onAppend(*ACCEPTED.toTypedArray())
        server.onAppend(GO_AHEAD, "$TAG NO [OVERQUOTA] Mailbox is full")
        backup(BackupType.MANUAL)
        val before = server.receivedAs.size
        val ended = backup(BackupType.REGULAR)
        assertWithMessage("offered to the server by the next backup").that(offered(from = before)).isEqualTo("[SMS+1, SMS+2]")
        assertWithMessage("end of the next backup").that(ended).isEqualTo("success")
        assertWithMessage("what the next backup left").that(left()).isEqualTo("SMS D+2; MMS D+120; CALLLOG D+300; 3 recorded; marked []")
    }

    // ---- AC-3: only a refusal lets the run go on --------------------------------------------------------------

    /** Row 1, and AC-4 (h): a connection that ends during the first SMS ends the run with a retry, in a manual backup too. */
    @Test
    fun connectionEndsDuringTheFirstSms_isARetry_andNoOtherKindIsOffered() {
        harness.sms.add(D, PHONE, "sms 0"); oneMms()
        server.onAppend(GO_AHEAD, CLOSE)
        assertWithMessage("a backup whose connection ended during its first SMS").that(backup(BackupType.MANUAL) + " " + offered() + " " + left())
            .isEqualTo("retry [SMS+0] SMS none; MMS none; CALLLOG none; 0 recorded; marked []")
    }

    /** Row 2: the SMS is stored, but the search for its id is refused. That is no refusal of the message. */
    @Test
    fun searchRefusedAfterTheOk_isARetry_andNoOtherKindIsOffered() {
        harness.sms.add(D, PHONE, "sms 0"); oneMms()
        server.onAppend(GO_AHEAD, "$TAG OK stored")
        server.searchReply = "NO Search is off"
        assertWithMessage("a backup whose search after the OK was refused").that(backup(BackupType.MANUAL) + " " + offered() + " " + left())
            .isEqualTo("retry [SMS+0] SMS none; MMS none; CALLLOG none; 0 recorded; marked []")
    }

    /** Row 3: a reply that cannot be read fails the backup at once, as before. */
    @Test
    fun replyThatCannotBeRead_failsAtOnce_andNoOtherKindIsOffered() {
        harness.sms.add(D, PHONE, "sms 0"); oneMms()
        server.onAppend(GO_AHEAD, "* 99999999999 EXISTS")
        val ended = backup(BackupType.MANUAL)
        assertWithMessage("a backup whose reply could not be read").that(ended.substringBefore('(') + " " + offered() + " " + left())
            .isEqualTo("failure [SMS+0] SMS none; MMS none; CALLLOG none; 0 recorded; marked []")
    }

    /** Row 4: a folder the server refuses to open ends the run with a retry; a refused SELECT is no refused message. */
    @Test
    fun folderThatCannotBeOpened_isARetry_andNothingIsOffered() {
        harness.sms.add(D, PHONE, "sms 0"); oneMms()
        server.selectReply = "NO Folder is locked"
        assertWithMessage("a backup whose folder could not be opened")
            .that(backup(BackupType.MANUAL) + " " + server.commandsNamed("APPEND").size + " APPEND; " + left())
            .isEqualTo("retry 0 APPEND; SMS none; MMS none; CALLLOG none; 0 recorded; marked []")
    }

    /** Row 5, and AC-4 (h), ruling 196: after a refused SMS the connection ends during the first MMS. The error decides. */
    @Test
    fun smsRefused_thenTheConnectionEndsDuringTheFirstMms_isARetry_andNoCallIsOffered() {
        harness.sms.add(D, PHONE, "sms 0"); oneMms(); oneCall()
        server.onAppend(GO_AHEAD, "$TAG NO [OVERQUOTA] Mailbox is full")
        server.onAppend(GO_AHEAD, CLOSE)
        assertWithMessage("a backup with a refused SMS whose connection then ended during its first MMS")
            .that(backup(BackupType.MANUAL) + " " + offered() + " " + left())
            .isEqualTo("retry [SMS+0, MMS+120] SMS none; MMS none; CALLLOG none; 0 recorded; marked [SMS]")
    }

    // ---- Helpers ----------------------------------------------------------------------------------------------

    private fun threeSms() { for (n in 0L..2L) harness.sms.add(D + n * 1000, PHONE, "sms $n") }
    private fun oneMms() { mms.add(D / 1000 + 120, null, null, type = SmsFixture.SENT) }
    private fun oneCall() { calls.add(D + 300_000, PHONE, null, type = CallLog.Calls.INCOMING_TYPE) }

    /** The attempt of the last [backup], for what it published. */
    private lateinit var last: RefusedTestAttempt

    /** One attempt (attempt 0) of a backup of [type] over a transport of its own, and how it ended. */
    private fun backup(type: BackupType): String {
        last = RefusedTestAttempt(harness, type, 0, K9MailTransport(context, MailTransportConfig(server.uri, TlsTrustPolicy.SYSTEM_VALIDATED)))
        return last.run()
    }

    /** The messages the server has stored. */
    private fun held() = server.storedAs.map(::named).toString()

    /** The messages whose text the server has received, from the [from]th on. */
    private fun offered(from: Int = 0) = server.receivedAs.drop(from).map(::named).toString()

    /** "SMS 1700000002000" is "SMS+2"; the date of an MMS is in seconds. */
    private fun named(message: String): String {
        val (kind, date) = message.split(' ')
        return kind + "+" + if (kind == "MMS") date.toLong() - D / 1000 else (date.toLong() - D) / 1000
    }

    /** The watermark of each kind as seconds after D, the entries of the SMS record, and the marks. */
    private fun left(): String {
        val prefs = harness.dataTypePreferences
        val watermarks = DataType.values().joinToString("; ") { type ->
            val date = prefs.getMaxSyncedDate(type)
            "$type " + if (date < 0) "none" else "D+${(date - D) / 1000}"
        }
        return "$watermarks; ${prefs.getSmsBackupRecord().size} recorded; marked ${prefs.refused}"
    }

    private companion object {
        const val D = SmsFixture.D
        const val PHONE = "+15550880002"
    }
}
```

#### F-6 `app/src/test/java/com/zegoggles/smssync/service/RefusedBackupResultTest.kt`

Blob `2ee9f6b058c6f532036416cfd9695eb4341bb766`. Twenty tests (W1 to W20), and the fixtures `RefusingTestTransport`, `RefusedTestAttempt` and `withAnEasyTokenRefresh`, which K and S use too. Every class in it has "Test" in its name.

```kotlin
package com.zegoggles.smssync.service

import android.content.Context
import android.provider.CallLog
import androidx.preference.PreferenceManager
import androidx.work.Data
import androidx.work.ListenableWorker
import androidx.work.ProgressUpdater
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.TestProgressUpdater
import com.google.common.truth.Truth.assertWithMessage
import com.google.common.util.concurrent.ListenableFuture
import com.zegoggles.smssync.auth.TokenRefresher
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.mail.ConversionResult
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.mail.transport.BackupFolderHandle
import com.zegoggles.smssync.mail.transport.MailException
import com.zegoggles.smssync.mail.transport.MailTransport
import com.zegoggles.smssync.mail.transport.MessageRefusedException
import com.zegoggles.smssync.mail.transport.XOAuth2FailedException
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.DataTypePreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.service.exception.RequiresLoginException
import java.io.IOException
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/**
 * U-088: what the worker decides when the mail server refuses a message: how the attempt ends for each type of
 * backup, what it marks and when a mark goes, what its failure carries, and what it knows of itself at its end.
 * The worker is the real BackupWorker, run as WorkManager would start it; the transport is a double that
 * refuses by kind ([RefusingTestTransport]). The real mail library is in RefusedKindsTest.
 *
 * Every attempt runs on the test's thread inside the limit of [RefusedTestAttempt]; none can hang.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class RefusedBackupResultTest {

    private lateinit var context: Context
    private lateinit var harness: LateSmsHarness
    private lateinit var marks: DataTypePreferences
    private lateinit var mms: ProviderDouble
    private lateinit var calls: ProviderDouble

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        harness = LateSmsHarness(context)
        marks = harness.dataTypePreferences
        // Rule 4b: a REGULAR or INCOMING run ends at once while auto backup is off, and off is the default.
        PreferenceManager.getDefaultSharedPreferences(context).edit().putBoolean("enable_auto_sync", true).commit()
        mms = harness.registerMms()
        registerProvider(context, "mms", MmsWithAddressAndText(mms, PHONE))
        calls = harness.registerCallLog()
        marks.setBackupEnabled(true, DataType.CALLLOG)
        ShadowLog.clear()
    }

    // ---- AC-4: how a refused attempt ends ---------------------------------------------------------------------

    /** AC-4 (a), PO-X: a manual backup ends at once, at any attempt, whether the refusal is new or known. */
    @Test
    fun manualRefusal_failsAtOnce_whateverTheAttempt_newOrKnown() {
        harness.sms.add(D, PHONE, "sms 0")
        for (attempt in listOf(0, 2, 5)) {
            forget()
            assertWithMessage("end of a refused MANUAL backup at attempt $attempt, the refusal new")
                .that(refused(BackupType.MANUAL, attempt, DataType.SMS).run()).isEqualTo(REFUSED)
            assertWithMessage("end of a refused MANUAL backup at attempt $attempt, the refusal known")
                .that(refused(BackupType.MANUAL, attempt, DataType.SMS).run()).isEqualTo(REFUSED)
        }
    }

    /** AC-4 (b): a quiet backup with a new refusal asks for a retry at attempts 0 to 3. A backup that another app started is a quiet one (WA-3). */
    @Test
    fun quietNewRefusal_retriesAtAttempts0To3() {
        harness.sms.add(D, PHONE, "sms 0")
        for (type in QUIET) for (attempt in 0..3) {
            forget()
            assertWithMessage("end of a refused $type backup at attempt $attempt, the refusal new")
                .that(refused(type, attempt, DataType.SMS).run()).isEqualTo("retry")
        }
    }

    /** AC-4 (b2): at the cap the failure carries the refusal, not the cap. */
    @Test
    fun quietNewRefusal_givesUpAtTheCap_withTheRefusalsData() {
        harness.sms.add(D, PHONE, "sms 0")
        for (attempt in listOf(4, 64)) {
            forget()
            assertWithMessage("end of a refused REGULAR backup at attempt $attempt")
                .that(refused(BackupType.REGULAR, attempt, DataType.SMS).run()).isEqualTo(REFUSED)
        }
    }

    /** AC-4 (c), WA-4: a refusal that was known when the backup began gets no quick retries. */
    @Test
    fun quietKnownRefusal_firstAttempt_failsWithoutRetries() {
        harness.sms.add(D, PHONE, "sms 0")
        for (type in QUIET) {
            forget()
            marks.markRefused(DataType.SMS)
            assertWithMessage("end of the first attempt of a $type backup whose refusal was known")
                .that(refused(type, 0, DataType.SMS).run()).isEqualTo(REFUSED)
            assertWithMessage("end of the second attempt of a $type backup whose refusal was known")
                .that(refused(type, 1, DataType.SMS).run()).isEqualTo("retry")
        }
    }

    /** AC-4 (b): a mark of one kind does not take the retries from a new refusal of another kind. */
    @Test
    fun knownRefusalOfOneKind_doesNotStopTheRetriesOfANewOne() {
        harness.sms.add(D, PHONE, "sms 0")
        mms.add(D / 1000 + 120, null, null, type = SmsFixture.SENT)
        marks.markRefused(DataType.MMS)
        val attempt = refused(BackupType.REGULAR, 0, DataType.SMS, DataType.MMS)
        assertWithMessage("end of a REGULAR backup with a known refusal (MMS) and a new one (SMS)").that(attempt.run()).isEqualTo("retry")
    }

    // ---- AC-4 (d), (g): the marks -----------------------------------------------------------------------------

    /** A refusal marks its kind, in a manual backup too; the backup that goes through the kind removes the mark. */
    @Test
    fun refusal_writesAMark_alsoInAManualBackup_andAKindGoneThroughLosesIt() {
        harness.sms.add(D, PHONE, "sms 0")
        refused(BackupType.MANUAL, 0, DataType.SMS).run()
        assertWithMessage("marks after a refused MANUAL backup").that(marked()).isEqualTo("[SMS]")
        val next = RefusedTestAttempt(harness, BackupType.MANUAL, 0, RefusingTestTransport())
        assertWithMessage("end of the next backup, which the server takes").that(next.run()).isEqualTo("success")
        assertWithMessage("marks after the backup the server took").that(marked()).isEqualTo("[]")
    }

    /** "Gone through" also holds for a kind whose query returned no row, and when nothing at all is backed up. */
    @Test
    fun kindWithoutRows_isGoneThrough_andLosesItsMark_alsoWhenNothingIsBackedUp() {
        DataType.values().forEach { marks.markRefused(it) }
        assertWithMessage("end of a backup with nothing to back up").that(accepting(BackupType.MANUAL).run()).isEqualTo("success")
        assertWithMessage("marks after a backup with nothing to back up").that(marked()).isEqualTo("[]")
        marks.markRefused(DataType.MMS)
        harness.sms.add(D, PHONE, "sms 0")
        assertWithMessage("end of a backup of one SMS").that(accepting(BackupType.MANUAL).run()).isEqualTo("success")
        assertWithMessage("marks after a backup that found no MMS").that(marked()).isEqualTo("[]")
    }

    /** The same in the second pass after a renewed login: here the SMS is gone from the phone when that pass looks for it. */
    @Test
    fun secondPassThatFindsNothing_goesThroughItsKinds_andRemovesTheirMarks() {
        harness.sms.add(D, PHONE, "sms 0")
        marks.markRefused(DataType.SMS)
        val first = RecordingTransport().apply {
            onCheckSettings = {
                harness.sms.rows.clear()
                throw XOAuth2FailedException(400, null)
            }
        }
        val attempt = RefusedTestAttempt(harness, BackupType.MANUAL, 0, first, RefusingTestTransport(), engine = ::withAnEasyTokenRefresh)
        assertWithMessage("end of a backup whose second pass found nothing to upload").that(attempt.run()).isEqualTo("success")
        assertWithMessage("marks after a second pass that found nothing to upload").that(marked()).isEqualTo("[]")
    }

    /** A kind that was not queried, because the limit per backup was used up before it, keeps its mark. */
    @Test
    fun kindTheLimitLeftOut_keepsItsMark() {
        harness.sms.add(D, PHONE, "sms 0")
        mms.add(D / 1000 + 120, null, null, type = SmsFixture.SENT)
        harness.setMaxItemsPerSync(1)
        marks.markRefused(DataType.MMS)
        val attempt = accepting(BackupType.MANUAL)
        assertWithMessage("end of a backup whose limit the SMS used up").that(attempt.run()).isEqualTo("success")
        assertWithMessage("kinds offered by that backup").that(attempt.transport.offered.toString()).isEqualTo("[SMS]")
        assertWithMessage("marks after a backup that did not query the MMS").that(marked()).isEqualTo("[MMS]")
    }

    /** Reset and the removal of the account (both call clearLastSyncData) forget the marks. */
    @Test
    fun resetAndAccountRemoval_forgetTheMarks() {
        DataType.values().forEach { marks.markRefused(it) }
        marks.clearLastSyncData()
        assertWithMessage("marks after clearLastSyncData()").that(marked()).isEqualTo("[]")
    }

    /** AC-4 (g): a mark never keeps a kind out of a run. */
    @Test
    fun noMarkKeepsAKindOutOfARun() {
        harness.sms.add(D, PHONE, "sms 0")
        mms.add(D / 1000 + 120, null, null, type = SmsFixture.SENT)
        calls.add(D + 300_000, PHONE, null, type = CallLog.Calls.INCOMING_TYPE)
        DataType.values().forEach { marks.markRefused(it) }
        val attempt = accepting(BackupType.REGULAR)
        assertWithMessage("end of a backup whose kinds were all marked").that(attempt.run()).isEqualTo("success")
        assertWithMessage("kinds offered by a backup whose kinds were all marked").that(attempt.transport.offered.toString())
            .isEqualTo("[SMS, MMS, CALLLOG]")
    }

    // ---- AC-3, AC-4 (f), (h): a refusal and something else ----------------------------------------------------

    /** AC-4 (f): a refusal in the second pass, after a renewed login, ends as one in the first. */
    @Test
    fun refusalInTheSecondPass_endsAsInTheFirst() {
        harness.sms.add(D, PHONE, "sms 0")
        for ((type, end) in listOf(BackupType.REGULAR to "retry", BackupType.MANUAL to REFUSED)) {
            forget()
            val first = RecordingTransport().apply { onCheckSettings = { throw XOAuth2FailedException(400, null) } }
            val second = RefusingTestTransport().apply { refuse[DataType.SMS] = "Mailbox is full" }
            val attempt = RefusedTestAttempt(harness, type, 0, first, second, engine = ::withAnEasyTokenRefresh)
            assertWithMessage("end of a $type backup refused in its second pass").that(attempt.run()).isEqualTo(end)
            assertWithMessage("closes of the second transport of the $type backup").that(second.closes).isEqualTo(1)
        }
    }

    /** AC-3, row 6: a refused login after a refusal decides the result. */
    @Test
    fun refusalThenALoginError_isAuthFailed() {
        harness.sms.add(D, PHONE, "sms 0")
        mms.add(D / 1000 + 120, null, null, type = SmsFixture.SENT)
        calls.add(D + 300_000, PHONE, null, type = CallLog.Calls.INCOMING_TYPE)
        val attempt = refused(BackupType.MANUAL, 0, DataType.SMS)
        attempt.transport.onUpload = { if (it == DataType.MMS) throw RequiresLoginException() }
        assertWithMessage("kinds offered when a login is refused after a refusal").that(attempt.run() + " " + attempt.transport.offered)
            .isEqualTo("failure(auth_failed) [SMS, MMS]")
    }

    /** AC-3, row 7: a run that is cancelled after a refusal ends as a cancellation, with no result. The MMS is its last row. */
    @Test
    fun refusalThenACancelDuringTheNextKind_endsAsACancellation() {
        harness.sms.add(D, PHONE, "sms 0")
        mms.add(D / 1000 + 120, null, null, type = SmsFixture.SENT)
        val attempt = refused(BackupType.MANUAL, 0, DataType.SMS)
        attempt.transport.onUpload = { if (it == DataType.MMS) attempt.cancel() }
        assertWithMessage("end of a backup that was cancelled during its MMS, after a refused SMS").that(attempt.run()).isEqualTo("cancelled")
        assertWithMessage("uploads the cancelled backup had recorded").that(attempt.transport.recording.appended.size).isEqualTo(1)
        assertWithMessage("marks the cancelled backup left").that(marked()).isEqualTo("[SMS]")
    }

    /** Ruling 221 (2): a refusal that arrives when the run is already cancelled is part of the cancellation and is not noted. */
    @Test
    fun refusalThatArrivesInACancelledRun_isNotNoted() {
        harness.sms.add(D, PHONE, "sms 0")
        val transport = RefusingTestTransport()
        val attempt = RefusedTestAttempt(harness, BackupType.MANUAL, 0, transport)
        transport.onUpload = {
            attempt.cancel()
            throw MessageRefusedException("Mailbox is full", null)
        }
        assertWithMessage("end of a backup whose refusal arrived after its cancel").that(attempt.run()).isEqualTo("cancelled")
        assertWithMessage("marks after a refusal in a cancelled run").that(marked()).isEqualTo("[]")
    }

    /** AC-4 (h), guard: a manual backup that meets a connection error retries as before, and gives up at the cap. */
    @Test
    fun manualConnectionError_retriesAsBefore() {
        harness.sms.add(D, PHONE, "sms 0")
        for ((attempt, end) in listOf(0 to "retry", 3 to "retry", 4 to "failure(backoff_cap_exceeded)")) {
            val failing = accepting(BackupType.MANUAL, attempt)
            failing.transport.onUpload = { throw MailException(IOException("Connection reset")) }
            assertWithMessage("end of a MANUAL backup with a connection error at attempt $attempt").that(failing.run()).isEqualTo(end)
        }
    }

    /** AC-4 (h), ruling 196, WA-5: after a refusal in the same attempt the connection error still decides. */
    @Test
    fun manualConnectionErrorAfterARefusal_retriesAsBefore() {
        harness.sms.add(D, PHONE, "sms 0")
        mms.add(D / 1000 + 120, null, null, type = SmsFixture.SENT)
        calls.add(D + 300_000, PHONE, null, type = CallLog.Calls.INCOMING_TYPE)
        for ((attempt, end) in listOf(0 to "retry", 4 to "failure(backoff_cap_exceeded)")) {
            val failing = refused(BackupType.MANUAL, attempt, DataType.SMS)
            failing.transport.onUpload = { if (it == DataType.MMS) throw MailException(IOException("Connection reset")) }
            assertWithMessage("a MANUAL backup with a refused SMS and then a connection error, at attempt $attempt")
                .that(failing.run() + " " + failing.transport.offered).isEqualTo("$end [SMS, MMS]")
        }
    }

    // ---- AC-6: what the failure carries -----------------------------------------------------------------------

    @Test
    fun failureData_holdsTheReason_theKindsInOrder_andTheFirstText() {
        harness.sms.add(D, PHONE, "sms 0")
        mms.add(D / 1000 + 120, null, null, type = SmsFixture.SENT)
        calls.add(D + 300_000, PHONE, null, type = CallLog.Calls.INCOMING_TYPE)

        val two = RefusedTestAttempt(harness, BackupType.MANUAL, 0, RefusingTestTransport().apply {
            refuse[DataType.CALLLOG] = "Calls are closed"
            refuse[DataType.SMS] = "Mailbox is full"
        }).also { it.run() }
        assertWithMessage("data of a failure with a refused SMS and a refused call").that(two.data())
            .isEqualTo("failure_reason=message_refused; refused_kinds=SMS,CALLLOG; refused_text=Mailbox is full")

        forget()
        val firstWithout = RefusedTestAttempt(harness, BackupType.MANUAL, 0, RefusingTestTransport().apply {
            refuse[DataType.SMS] = null
            refuse[DataType.MMS] = "Too large"
        }).also { it.run() }
        assertWithMessage("data of a failure whose first refused kind has no text").that(firstWithout.data())
            .isEqualTo("failure_reason=message_refused; refused_kinds=SMS,MMS")

        forget()
        val longest = RefusedTestAttempt(harness, BackupType.MANUAL, 0, RefusingTestTransport().apply {
            DataType.values().forEach { refuse[it] = "\u20ac".repeat(200) }
        }).also { it.run() }
        assertWithMessage("kinds of a failure with three refused kinds").that(longest.data().substringBefore("; refused_text"))
            .isEqualTo("failure_reason=message_refused; refused_kinds=SMS,MMS,CALLLOG")
        val bytes = (longest.result as ListenableWorker.Result.Failure).outputData.toByteArray().size
        assertWithMessage("bytes of a failure with three kinds and a text of 200 characters of three bytes each").that(bytes).isLessThan(1000)
    }

    // ---- AC-2: the calendar -----------------------------------------------------------------------------------

    /** A refused call has no calendar entry; a stored one has. */
    @Test
    fun refusedCall_hasNoCalendarEntry_andAStoredOneHas() {
        calls.add(D + 300_000, PHONE, null, type = CallLog.Calls.INCOMING_TYPE)
        val calendar = Mockito.mock(CalendarSyncer::class.java)
        val withCalendar = { real: WorkerEngineFactory ->
            Mockito.spy(real).also { Mockito.doReturn(calendar).`when`(it).createCalendarSyncerIfEnabled(anyLookup()) }
        }
        RefusedTestAttempt(harness, BackupType.MANUAL, 0, RefusingTestTransport().apply { refuse[DataType.CALLLOG] = null },
            engine = withCalendar).run()
        assertWithMessage("calendar entries of a refused call").that(Mockito.mockingDetails(calendar).invocations.size).isEqualTo(0)
        RefusedTestAttempt(harness, BackupType.MANUAL, 0, RefusingTestTransport(), engine = withCalendar).run()
        assertWithMessage("calendar entries of a stored call").that(Mockito.mockingDetails(calendar).invocations.size).isEqualTo(1)
    }

    // ---- IC-5: what the attempt knows of itself ---------------------------------------------------------------

    @Test
    fun attemptOutcome_isKnownAfterASuccess_ARetry_AndAFailure() {
        harness.sms.add(D, PHONE, "sms 0")
        mms.add(D / 1000 + 120, null, null, type = SmsFixture.SENT)

        val refusedQuiet = refused(BackupType.REGULAR, 0, DataType.SMS).also { it.run() }
        assertWithMessage("outcome of a REGULAR attempt that asked for a retry after a refusal").that(refusedQuiet.outcome())
            .isEqualTo("backup=true successful=false refused=[SMS] through=[MMS, CALLLOG] otherFailure=false")

        forget()
        val refusedManual = refused(BackupType.MANUAL, 0, DataType.MMS).also { it.run() }
        assertWithMessage("outcome of a MANUAL attempt that failed on a refusal").that(refusedManual.outcome())
            .isEqualTo("backup=true successful=false refused=[MMS] through=[SMS, CALLLOG] otherFailure=false")

        val lost = accepting(BackupType.REGULAR)
        lost.transport.onUpload = { throw MailException(IOException("Connection reset")) }
        lost.run()
        assertWithMessage("outcome of an attempt that asked for a retry after a connection error").that(lost.outcome())
            .isEqualTo("backup=true successful=false refused=[] through=[] otherFailure=true")

        val broken = accepting(BackupType.REGULAR)
        broken.transport.onUpload = { throw IllegalStateException("unchecked") }
        assertWithMessage("end of an attempt with an unchecked exception").that(broken.run()).isEqualTo("failure(unchecked)")
        assertWithMessage("outcome of an attempt that failed on an unchecked exception").that(broken.outcome())
            .isEqualTo("backup=true successful=false refused=[] through=[] otherFailure=true")

        harness.sms.add(D + 1000, PHONE, "sms 1")
        harness.setMaxItemsPerSync(1)
        val limited = accepting(BackupType.REGULAR).also { it.run() }
        assertWithMessage("outcome of a successful attempt whose limit left two kinds unqueried").that(limited.outcome())
            .isEqualTo("backup=true successful=true refused=[] through=[SMS] otherFailure=false")

        harness.setMaxItemsPerSync(-1)
        val complete = accepting(BackupType.REGULAR).also { it.run() }
        assertWithMessage("outcome of a successful attempt").that(complete.outcome())
            .isEqualTo("backup=true successful=true refused=[] through=[SMS, MMS, CALLLOG] otherFailure=false")

        val skip = RefusedTestAttempt(harness, BackupType.SKIP, 0, RefusingTestTransport()).also { it.run() }
        assertWithMessage("outcome of a Skip").that(skip.outcome().substringBefore(" successful")).isEqualTo("backup=false")

        PreferenceManager.getDefaultSharedPreferences(context).edit().putBoolean("enable_auto_sync", false).commit()
        val off = accepting(BackupType.REGULAR)
        assertWithMessage("end of a REGULAR attempt while auto backup is off").that(off.run()).isEqualTo("success")
        assertWithMessage("outcome of a REGULAR attempt while auto backup is off").that(off.outcome().substringBefore(" refused"))
            .isEqualTo("backup=false successful=false")
    }

    // ---- Helpers ----------------------------------------------------------------------------------------------

    /** An attempt whose transport refuses every upload of [kinds] with the words "Mailbox is full". */
    private fun refused(type: BackupType, attempt: Int, vararg kinds: DataType) =
        RefusedTestAttempt(harness, type, attempt, RefusingTestTransport().apply { kinds.forEach { refuse[it] = "Mailbox is full" } })

    private fun accepting(type: BackupType, attempt: Int = 0) = RefusedTestAttempt(harness, type, attempt, RefusingTestTransport())

    private fun marked() = marks.refused.toString()

    /** Back to a phone on which nothing was refused and no SMS was backed up, so that each case uploads the same SMS. */
    private fun forget() = marks.clearRefused(DataType.values().toSet()).also { marks.clearLastSyncData() }

    private fun anyLookup() = Mockito.any(com.zegoggles.smssync.mail.PersonLookup::class.java) ?: harnessLookup

    private val harnessLookup by lazy { WorkerEngineFactory(context, Preferences(context), AuthPreferences(context)).createPersonLookup() }

    private companion object {
        const val D = SmsFixture.D
        const val PHONE = "+15550880001"
        const val REFUSED = "failure(message_refused)"
        val QUIET = listOf(BackupType.REGULAR, BackupType.INCOMING, BackupType.BROADCAST_INTENT)
    }
}

/** U-088: the token refresh after a refused login succeeds and does nothing (as in HungConnectionTest). */
internal fun withAnEasyTokenRefresh(real: WorkerEngineFactory): WorkerEngineFactory = Mockito.spy(real).also {
    Mockito.doReturn(Mockito.mock(TokenRefresher::class.java)).`when`(it).createTokenRefresher()
}

/**
 * U-088: a transport double that refuses by kind, as the real adapter does since this story: an upload of a kind
 * in [refuse] throws a MessageRefusedException with that kind's text (null: the server gave none). Everything
 * else is [recording]'s. It passes close() on (CNTR-MODERNIZATION-007, Rule 7) and counts the calls.
 */
internal class RefusingTestTransport(val recording: RecordingTransport = RecordingTransport()) : MailTransport by recording {
    val refuse = mutableMapOf<DataType, String?>()
    /** Called in every upload of a kind that is not refused, before the upload is recorded; it may throw. */
    var onUpload: ((DataType) -> Unit)? = null
    /** The kind of every upload that was begun, in order. */
    val offered = mutableListOf<DataType>()
    var closes = 0
        private set
    private var opened: DataType? = null

    override fun openFolder(type: DataType?, prefs: DataTypePreferences?): BackupFolderHandle {
        opened = type
        return recording.openFolder(type, prefs)
    }

    override fun appendMessages(folder: BackupFolderHandle?, result: ConversionResult?): Long {
        val type = checkNotNull(opened) { "fixture: an upload without an open folder" }
        offered.add(type)
        if (type in refuse) throw MessageRefusedException(refuse[type], null)
        onUpload?.invoke(type)
        return recording.appendMessages(folder, result)
    }

    override fun close() {
        closes++
        recording.close()
    }
}

/**
 * U-088: one attempt of BackupWorker as WorkManager would start it (its type as a tag, its attempt count), on the
 * caller's thread. It gets [transports] in this order, one each time it asks for one. The attempt ends within
 * six times TURN_LIMIT_MS or fails the test by name. What the worker publishes is handed on to the test library's
 * updater, as TurnBackup does, so a publication returns at once.
 */
internal class RefusedTestAttempt(
    private val harness: LateSmsHarness,
    private val type: BackupType,
    private val attempt: Int,
    vararg transports: MailTransport,
    private val engine: (WorkerEngineFactory) -> WorkerEngineFactory = { it }
) {
    private val waiting = ArrayDeque(transports.toList())
    private val run = RetryCapRun()

    /** Each count the attempt has published with an upload, in order: "<backed up> of <to sync> <kind>". */
    val progress: MutableList<String> = CopyOnWriteArrayList()

    /** The first transport, when it is a refusing one. */
    val transport: RefusingTestTransport = transports.filterIsInstance<RefusingTestTransport>().firstOrNull() ?: RefusingTestTransport()

    val worker: BackupWorker by lazy(LazyThreadSafetyMode.NONE) {
        val factory = object : WorkerFactory() {
            override fun createWorker(appContext: Context, workerClassName: String,
                                      workerParameters: WorkerParameters): ListenableWorker? {
                if (workerClassName != BackupWorker::class.java.name) return null
                val prefs = Preferences(appContext)
                val authPrefs = AuthPreferences(appContext)
                return BackupWorker(appContext, workerParameters, prefs, authPrefs, MailTransportFactory { waiting.removeFirst() },
                    ContactAccessor(), engine(WorkerEngineFactory(appContext, prefs, authPrefs)))
            }
        }
        TestListenableWorkerBuilder<BackupWorker>(harness.context)
            .setWorkerFactory(factory)
            .setTags(listOf(BackupWorker::class.java.name, type.name))
            .setRunAttemptCount(attempt)
            .setProgressUpdater(object : ProgressUpdater {
                override fun updateProgress(context: Context, id: UUID, data: Data): ListenableFuture<Void> {
                    if (data.getString(BackupWorker.PROGRESS_KEY_STATE) == BackupWorker.STATE_BACKUP) {
                        progress.add("${data.getInt(BackupWorker.PROGRESS_KEY_BACKED_UP, -1)} of " +
                            "${data.getInt(BackupWorker.PROGRESS_KEY_ITEMS_TO_SYNC, -1)} ${data.getString(BackupWorker.PROGRESS_KEY_DATA_TYPE)}")
                    }
                    return TestProgressUpdater().updateProgress(context, id, data)
                }
            })
            .build()
    }

    val result: ListenableWorker.Result? get() = run.result

    /** Cancels the attempt's job; for a transport's callback, which runs inside the attempt. */
    fun cancel() = run.job.cancel()

    /** Runs the attempt to its end: "success", "retry", "failure(<reason>)", "cancelled" or "threw <class>". */
    fun run(): String {
        runBlocking {
            withTimeoutOrNull(6 * TURN_LIMIT_MS) { runToEnd(run, worker) }
                ?: throw AssertionError("the $type attempt has not ended within ${6 * TURN_LIMIT_MS} ms")
        }
        return run.end
    }

    /** The failure's data, its keys in the worker's order of writing them: "failure_reason=…; refused_kinds=…; refused_text=…". */
    fun data(): String {
        val data = (run.result as? ListenableWorker.Result.Failure)?.outputData ?: return "no failure: ${run.end}"
        val known = listOf(BackupWorker.KEY_FAILURE_REASON, BackupWorker.KEY_REFUSED_KINDS, BackupWorker.KEY_REFUSED_TEXT)
        return (known.filter { data.keyValueMap.containsKey(it) } + (data.keyValueMap.keys - known.toSet()).sorted())
            .joinToString("; ") { "$it=${data.keyValueMap[it]}" }
    }

    /** IC-5: what the worker knows of the attempt at its end. */
    fun outcome(): String = worker.attempt.let {
        "backup=${it.didBackup} successful=${it.successful} refused=${it.refused.keys} through=${it.goneThrough} otherFailure=${it.failedOtherwise}"
    }
}
```

#### F-7 `app/src/test/java/com/zegoggles/smssync/activity/RefusedBackupScreenTest.kt`

Blob `47d8932cc3bf07cab1a0093236837d3f978bba4b`. Five tests (S1 to S5).

```kotlin
package com.zegoggles.smssync.activity

import android.content.Context
import android.os.Looper
import android.util.Log
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import androidx.preference.PreferenceViewHolder
import androidx.work.Configuration
import androidx.work.ListenableWorker
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.WorkManagerTestInitHelper
import androidx.work.workDataOf
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.App
import com.zegoggles.smssync.R
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.preferences.SecretStore
import com.zegoggles.smssync.scheduler.WorkManagerScheduler
import com.zegoggles.smssync.service.BackupType
import com.zegoggles.smssync.service.BackupWorker
import com.zegoggles.smssync.service.LateSmsHarness
import com.zegoggles.smssync.service.MmsWithAddressAndText
import com.zegoggles.smssync.service.RefusingTestTransport
import com.zegoggles.smssync.service.SmsFixture
import com.zegoggles.smssync.service.TURN_LIMIT_MS
import com.zegoggles.smssync.service.WorkerEngineFactory
import com.zegoggles.smssync.service.registerProvider
import com.zegoggles.smssync.service.state.BackupState
import com.zegoggles.smssync.service.state.SyncStateRepository
import java.util.concurrent.Executors
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * U-088 (AC-7): what the main screen says when a backup started there has ended because the mail server refused
 * a message. As in FinishedRunScreenTest, each test goes from MainViewModel through the scheduler and
 * WorkManager's test library to the real status row; the worker is a stand-in that returns a certain result, or
 * the real one over a transport that refuses.
 *
 * A run that does not end is waited for during three times TURN_LIMIT_MS, as in that class (the first test of
 * a process also loads the worker's classes inside its wait), and then fails its test by name.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class RefusedBackupScreenTest {

    private lateinit var context: Context
    private lateinit var harness: LateSmsHarness
    private lateinit var repository: SyncStateRepository
    private lateinit var row: StatusPreference
    private lateinit var view: View

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        harness = LateSmsHarness(context)
        repository = App.syncStateRepository()
        repository.emitState(BackupState())
        val themed = ContextThemeWrapper(context, R.style.SMSBackupPlusTheme_Light)
        view = LayoutInflater.from(themed).inflate(R.layout.status, FrameLayout(themed), false)
        row = StatusPreference(themed)
        row.onBindViewHolder(PreferenceViewHolder.createInstanceForTests(view))
        idle()
    }

    @After
    fun tearDown() {
        row.onDetached()
        WorkManager.getInstance(context).cancelAllWork()
    }

    /** AC-7 (a): the kind in brackets, or several, and the server's words. */
    @Test
    fun refusedBackup_showsTheKindAndTheServersWords() {
        assertWithMessage("the row after a backup whose SMS was refused").that(afterBackup(refusal("SMS", "Mailbox is full")))
            .isEqualTo("ERROR: Error, The mail server refused a message (SMS). The server says: \u201cMailbox is full\u201d. The next backup tries it again.")
        assertWithMessage("what another reader of the state gets as the error's text").that(repository.state.value.getErrorMessage(context.resources))
            .isEqualTo(context.getString(R.string.status_unknown_error))
        assertWithMessage("the row after a backup whose MMS and calls were refused").that(afterBackup(refusal("MMS,CALLLOG", "Over quota")))
            .isEqualTo("ERROR: Error, The mail server refused a message (MMS, Call log). The server says: \u201cOver quota\u201d. The next backup tries it again.")
    }

    /** AC-7 (b). */
    @Test
    fun refusedBackupWithoutWords_saysThatTheServerGaveNoReason() {
        assertWithMessage("the row after a backup whose SMS was refused without a reason").that(afterBackup(refusal("SMS", null)))
            .isEqualTo("ERROR: Error, The mail server refused a message (SMS) and gave no reason. The next backup tries it again.")
    }

    /** AC-7 (c): the server's words are a format argument and plain text. */
    @Test
    fun serversWords_areShownCharacterForCharacter() {
        assertWithMessage("the row after a refusal whose words hold format characters, markup and a link")
            .that(afterBackup(refusal("SMS", TRICKY)))
            .isEqualTo("ERROR: Error, The mail server refused a message (SMS). The server says: \u201c$TRICKY\u201d. The next backup tries it again.")
        val details = view.findViewById<TextView>(R.id.details_sync_label)
        assertWithMessage("links in the details, and its auto-link mask").that("${details.urls.size} ${details.autoLinkMask}").isEqualTo("0 0")
    }

    /** AC-7 (d): every other failed backup, and a failed restore, are shown as before, whatever their data hold. */
    @Test
    fun otherFailures_areShownAsBefore() {
        val asBefore = "ERROR: ${context.getString(R.string.status_unknown_error)}, " +
            context.getString(R.string.status_unknown_error_details, context.getString(R.string.status_unknown_error))
        for (reason in listOf("backoff_cap_exceeded", "auth_error_after_refresh", "For input string: \"99999999999\"")) {
            val result = ListenableWorker.Result.failure(workDataOf(BackupWorker.KEY_FAILURE_REASON to reason,
                BackupWorker.KEY_REFUSED_KINDS to "SMS", BackupWorker.KEY_REFUSED_TEXT to "Mailbox is full"))
            assertWithMessage("the row after a failed backup with the reason of ${reason.length} characters").that(afterBackup(result)).isEqualTo(asBefore)
        }
        assertWithMessage("the row after a failed backup without data").that(afterBackup(ListenableWorker.Result.failure())).isEqualTo(asBefore)
        repository.emitState(BackupState())
        viewModel(ending(refusal("SMS", "Mailbox is full"))).startRestore()
        waitForTheEnd("the failed restore")
        assertWithMessage("the row after a failed restore whose data name a refusal").that(shown()).isEqualTo(asBefore)
    }

    /**
     * AC-7 (a), from the worker to the row: the real BackupWorker, a refused SMS and a refused MMS. The backup
     * ends after one attempt, the row leaves the running state, and the buttons are as after any error.
     */
    @Test
    fun realRefusedManualBackup_endsAfterOneAttempt_withTheReason() {
        harness.sms.add(SmsFixture.D, PHONE, "sms 0")
        val mms = harness.registerMms()
        registerProvider(context, "mms", MmsWithAddressAndText(mms, PHONE))
        mms.add(SmsFixture.D / 1000 + 120, null, null, type = SmsFixture.SENT)
        val transport = RefusingTestTransport().apply {
            refuse[DataType.SMS] = "Mailbox is full"
            refuse[DataType.MMS] = "Mailbox is full"
        }
        viewModel(realBackup(transport)).startBackup(BackupType.MANUAL)
        waitForTheEnd("the refused backup")
        assertWithMessage("the row after the real worker's refused backup").that(shown())
            .isEqualTo("ERROR: Error, The mail server refused a message (SMS, MMS). The server says: \u201cMailbox is full\u201d. The next backup tries it again.")
        assertWithMessage("kinds the refused backup offered").that(transport.offered.toString()).isEqualTo("[SMS, MMS]")
        val backup = view.findViewById<Button>(R.id.sync_button)
        val restore = view.findViewById<Button>(R.id.restore_button)
        assertWithMessage("the buttons after the refused backup")
            .that("${backup.text} ${backup.isEnabled}, ${restore.text} ${restore.isEnabled}")
            .isEqualTo("${context.getString(R.string.ui_sync_button_label_idle)} true, ${context.getString(R.string.ui_restore_button_label_idle)} true")
    }

    // ---- Helpers ----------------------------------------------------------------------------------------------

    /** The failure the worker returns for a refusal: its reason, the kinds, and the text if there is one. */
    private fun refusal(kinds: String, text: String?): ListenableWorker.Result = ListenableWorker.Result.failure(
        if (text == null) workDataOf(BackupWorker.KEY_FAILURE_REASON to BackupWorker.REASON_MESSAGE_REFUSED, BackupWorker.KEY_REFUSED_KINDS to kinds)
        else workDataOf(BackupWorker.KEY_FAILURE_REASON to BackupWorker.REASON_MESSAGE_REFUSED, BackupWorker.KEY_REFUSED_KINDS to kinds,
            BackupWorker.KEY_REFUSED_TEXT to text))

    /**
     * The state the screen was given and the two lines of the row, after a backup that was started on the screen
     * and ended with [result]. Each call has a view model and a WorkManager of its own, as each test of
     * FinishedRunScreenTest has, so that no earlier work of the same name is there to be observed.
     */
    private fun afterBackup(result: ListenableWorker.Result): String {
        repository.emitState(BackupState())
        viewModel(ending(result)).startBackup(BackupType.MANUAL)
        waitForTheEnd("the backup")
        return shown()
    }

    /** A stand-in for either worker that returns [result]. */
    private fun ending(result: ListenableWorker.Result) = { appContext: Context, params: WorkerParameters ->
        object : Worker(appContext, params) {
            override fun doWork() = result
        }
    }

    private fun shown() = "${repository.state.value.state}: " +
        listOf(R.id.status_label, R.id.details_sync_label).joinToString(", ") { view.findViewById<TextView>(it).text }

    private fun idle() = shadowOf(Looper.getMainLooper()).idle()

    /** Runs the main thread's tasks until the run has ended, for three times TURN_LIMIT_MS at most; a run that has not ended fails here, by name. */
    private fun waitForTheEnd(what: String) {
        val limit = 3 * TURN_LIMIT_MS
        val end = System.nanoTime() + limit * 1_000_000
        idle()
        while (!repository.state.value.isFinished && System.nanoTime() < end) {
            Thread.sleep(10)
            idle()
        }
        assertWithMessage("$what has ended within $limit ms; state " + repository.state.value.state)
            .that(repository.state.value.isFinished).isTrue()
    }

    /** The view model over the real scheduler and the test library's WorkManager, whose only worker is [worker]. */
    private fun viewModel(worker: (Context, WorkerParameters) -> ListenableWorker): MainViewModel {
        val factory = object : WorkerFactory() {
            override fun createWorker(appContext: Context, workerClassName: String, workerParameters: WorkerParameters) =
                worker(appContext, workerParameters)
        }
        val config = Configuration.Builder()
            .setMinimumLoggingLevel(Log.DEBUG)
            .setExecutor(Executors.newSingleThreadExecutor())
            .setWorkerFactory(factory)
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)
        val secretStore = Mockito.mock(SecretStore::class.java)
        return MainViewModel(context, repository, WorkManagerScheduler(context, Preferences(context), secretStore), secretStore)
    }

    private fun realBackup(transport: RefusingTestTransport) = { appContext: Context, params: WorkerParameters ->
        val prefs = Preferences(appContext)
        val authPrefs = AuthPreferences(appContext)
        BackupWorker(appContext, params, prefs, authPrefs, MailTransportFactory { transport },
            ContactAccessor(), WorkerEngineFactory(appContext, prefs, authPrefs))
    }

    private companion object {
        const val PHONE = "+15550880003"
        const val TRICKY = "100%s %1\$d <b>x</b> https://example.org"
    }
}
```

#### F-8 `app/src/test/java/com/zegoggles/smssync/service/CancelBeforeUploadTest.kt`

Blob `7df474f157b992d24d6fa40351bce18d58c0be67`. **B57.** One test (C1). Written at the step `b57tests`; not written without BUG-057's part.

```kotlin
package com.zegoggles.smssync.service

import android.content.Context
import androidx.preference.PreferenceManager
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * BUG-057 (AC-1): the backup's loop asks once more whether the run is cancelled when the folder of a message is
 * open, right before the upload. A run that is cancelled while its folder is being opened uploads nothing.
 * Two backups are brought together as BackupTurnFixtures.kt describes; every wait has that file's limits.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class CancelBeforeUploadTest {

    private lateinit var context: Context
    private lateinit var harness: LateSmsHarness
    private lateinit var bench: TurnBench

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        harness = LateSmsHarness(context)
        PreferenceManager.getDefaultSharedPreferences(context).edit().putBoolean("enable_auto_sync", true).commit()
        bench = TurnBench(harness)
    }

    /** Every test here ends with this check: no run has kept the turn. It fails only a test that had passed. */
    @get:Rule
    val everyRunGivesTheTurnBack: TestWatcher = object : TestWatcher() {
        override fun succeeded(description: Description) = bench.close()
        override fun failed(e: Throwable, description: Description) {
            if (::bench.isInitialized) runCatching { bench.close() }
        }
    }

    /** The transport double waits in the first openFolder of the run; the run is cancelled there, and then let go. */
    @Test
    fun cancelledWhileTheFolderIsBeingOpened_neverUploads_andTheNextBackupTakesTheSms() {
        val id = harness.sms.add(SmsFixture.D, PHONE, "sms 0")
        val gate = bench.gate()
        val transport = RecordingTransport()
        transport.onOpenFolder = { if (transport.count("openFolder") == 1) gate.pass() }
        val cancelled = TurnBackup(harness, BackupType.REGULAR, transport = transport)
        bench.beside(cancelled)
        gate.awaitReached()
        cancelled.run.job.cancel()
        gate.open()
        val end = cancelled.finish()
        assertWithMessage("uploads of a backup that was cancelled while its folder was being opened")
            .that(transport.count("appendMessages")).isEqualTo(0)
        assertWithMessage("end of a backup that was cancelled while its folder was being opened").that(end).isEqualTo("cancelled")
        assertWithMessage("what that backup left").that("watermark ${harness.watermark()}; ${harness.dataTypePreferences.getSmsBackupRecord().size} recorded")
            .isEqualTo("watermark -1; 0 recorded")
        val next = TurnBackup(harness, BackupType.INCOMING)
        bounded {
            arrive(next)
            assertWithMessage("end of the next backup").that(next.awaitEnd()).isEqualTo("success")
        }
        assertWithMessage("uploads of the next backup").that(next.uploads.toString()).isEqualTo("[$id]")
    }

    private companion object {
        const val PHONE = "+15550570001"
    }
}
```

#### T-1 `sdlc/artifacts/build/sprints/sprint-025/U-088/evidence/tools/u088.py`

Blob `4b7d489be9cc7253c5c8af7facc7c0f2c3388517`. Step I0 writes it from this section; since Amendment A2 the second part of session 2 writes it again, in place of the file of A1 (blob `36f0258c0b27e45da08403633f5e752358f13ea2`).

```python
"""U-088: the tests, the version that does nothing, the fix, BUG-057's part, the injections and the verdict on a run.
From the repository root:
  python -B -I -X utf8 u088.py state start|tests|stub|fixed|b57tests|final   blobs of all files, nothing written
  python -B -I -X utf8 u088.py tests <plan.md>      F-4 to F-7 written from the plan, the edits S, R and H (the test side)
  python -B -I -X utf8 u088.py stub <plan.md>       F-1 to F-3 written from the plan, the edits N: types and functions that nothing calls
  python -B -I -X utf8 u088.py fix                  the edits U: the behaviour
  python -B -I -X utf8 u088.py b57tests <plan.md>   BUG-057's part: F-8, the edits BT (two existing tests)
  python -B -I -X utf8 u088.py b57fix               BUG-057's part: the edit B
  python -B -I -X utf8 u088.py pristine <WORK>      copies of the main files of the complete change
  python -B -I -X utf8 u088.py inject <WORK> <id>   one fault, only on the complete change
  python -B -I -X utf8 u088.py restore <WORK>       the pristine copies back
  python -B -I -X utf8 u088.py classes <run>        the --tests arguments of a run
  python -B -I -X utf8 u088.py judge <run> <test-results-dir> <Gradle's log>   a test of the run's may-fail set (MAY) may fail or pass
  python -B -I -X utf8 u088.py totals <test-results-dir>   the sums and one line for each class
  python -B -I -X utf8 u088.py cover <jacoco.xml>   the LINE counters of the packages, and the missed lines of the changed files with their text
  python -B -I -X utf8 u088.py newmissed <cover of I0> <cover of the end>
Texts are compared with LF; a file keeps the line ends it has. A blob is what Git would store.
PART_B57 = False takes BUG-057's part out: the complete change is then the state 'fixed', and the runs MB-1, R-49-14 and R-49-16 go."""
import glob, hashlib, os, re, sys
import xml.etree.ElementTree as ET

PART_B57 = True

IMAP = 'k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/'
NEG, FOLDER, NOTICE = IMAP + 'NegativeImapResponseException.java', IMAP + 'ImapFolder.java', 'k9mail-vendored/NOTICE'
MAIN = 'app/src/main/java/com/zegoggles/smssync/'
ADAPTER, PORT = MAIN + 'mail/transport/K9MailTransport.java', MAIN + 'mail/transport/MailTransport.java'
REFUSED_EX = MAIN + 'mail/transport/MessageRefusedException.java'
SCREEN_EX = MAIN + 'service/exception/RefusedBackupException.java'
BW, RETRY, CURSORS = MAIN + 'service/BackupWorker.kt', MAIN + 'service/WorkerRetry.kt', MAIN + 'service/BackupCursors.java'
DTP = MAIN + 'preferences/DataTypePreferences.java'
MVM, STATUS = MAIN + 'activity/MainViewModel.kt', MAIN + 'activity/StatusPreference.java'
STRINGS = 'app/src/main/res/values/strings.xml'
TEST = 'app/src/test/java/com/zegoggles/smssync/'
SERVER, APPEND_TEST = TEST + 'mail/transport/ScriptedImapServer.kt', TEST + 'mail/transport/RefusedAppendTest.kt'
TEXT_TEST, KINDS_TEST = TEST + 'mail/transport/RefusalTextTest.kt', TEST + 'mail/transport/RefusedKindsTest.kt'
RESULT_TEST, SCREEN_TEST = TEST + 'service/RefusedBackupResultTest.kt', TEST + 'activity/RefusedBackupScreenTest.kt'
CANCEL_TEST = TEST + 'service/CancelBeforeUploadTest.kt'
LATE_TEST, ORDER_TEST = TEST + 'service/LateVisibleSmsBackupTest.kt', TEST + 'service/LateVisibleSmsRegressionTest.kt'

# ---- N: the version that does nothing. Types, constants and functions that nothing calls yet ----------------
ATTEMPT_FIELD = r'''    /**
     * U-088 (IC-5): what this attempt did, in the app's own words. Read it when doWork has returned a result
     * (story U-089 does); WorkManager's Result is not asked.
     */
    @androidx.annotation.VisibleForTesting(otherwise = androidx.annotation.VisibleForTesting.PRIVATE)
    internal val attempt = BackupAttempt()

'''
ATTEMPT_CLASS = r'''
/**
 * U-088 (IC-5): what one attempt of a backup did. BackupWorker fills it as it goes; it is complete when doWork
 * returns a result, whether that is a success, a retry or a failure. An attempt that ends as a cancellation
 * returns no result and is not described here.
 *
 * An attempt has one pass, and a second one when its first meets a refused XOAUTH2 login and the token is
 * renewed. A kind is "gone through" when a pass that ended without another failure queried it and went through
 * every row the query returned without a refusal, also if it returned none. A kind that was refused, that is
 * switched off, that the limit per backup left unqueried, or that was finished before another failure ended the
 * pass is not gone through. After a second pass the refused kinds and the kinds gone through are those of the
 * second pass alone: the attempt can then be successful although its first pass noted a refusal.
 */
internal class BackupAttempt {
    private val refusedKinds = EnumMap<DataType, String?>(DataType::class.java)
    private val through = EnumSet.noneOf(DataType::class.java)

    /** (1) Whether the attempt did a backup. A Skip, and a run that ended because auto backup is off, did not. */
    var didBackup = false
        private set

    /** (5) Whether anything but a refusal failed: true from the start of the work, and of a second pass, until that pass has ended without such a failure. */
    var failedOtherwise = false
        private set

    /** The kinds that were marked as refused when the attempt began its work. */
    var knownAtStart: Set<DataType> = emptySet()
        private set

    /** (3) The kinds refused in the last pass, in the worker's order, each with the server's filtered text, or null where it gave none. */
    val refused: Map<DataType, String?> get() = refusedKinds

    /** (4) The kinds that were gone through in the last pass; empty unless that pass ended without another failure. */
    val goneThrough: Set<DataType> get() = through

    /** (2) Whether the attempt was a backup whose last pass ended without a refusal and without any other failure. */
    val successful: Boolean get() = didBackup && !failedOtherwise && refusedKinds.isEmpty()

    fun begin(marked: Set<DataType>) {
        didBackup = true
        failedOtherwise = true
        knownAtStart = marked.toSet()
    }

    /** The second pass, after a renewed login, starts anew: it fetches and tries every kind again. */
    fun beginPass() {
        refusedKinds.clear()
        through.clear()
        failedOtherwise = true
    }

    fun refuse(type: DataType, serverText: String?) {
        refusedKinds[type] = serverText
    }

    /** A pass has ended and nothing but, at most, refusals failed: what it [queried] and did not find refused is gone through. */
    fun endPass(queried: Set<DataType>) {
        through.addAll(queried - refusedKinds.keys)
        failedOtherwise = false
    }
}
'''
KEYS = r'''        /** U-088: the failure reason of an attempt that ended on nothing but messages the mail server refused. */
        const val REASON_MESSAGE_REFUSED = "message_refused"
        /** U-088: WorkData key of that failure: the refused kinds, DataType names in the worker's order, joined by commas. */
        const val KEY_REFUSED_KINDS = "refused_kinds"
        /** U-088: WorkData key of that failure: the server's filtered text for the first refused kind; absent when it gave none. */
        const val KEY_REFUSED_TEXT = "refused_text"
'''
MARKS = r'''    // -------------------------------------------------------------------------
    // U-088: the marks. A kind of message is marked from the moment the mail server refuses one of its
    // messages until a pass of a backup that ended without another failure has gone through the kind
    // (it queried the kind and met no refusal in it), or until Reset or the removal of the account
    // forgets it. One key for each kind, in this preferences file; each write is one commit(). A mark
    // says that the kind was refused and nothing else: not which message, and nothing the server said.
    // No mark keeps a kind out of a backup.
    // -------------------------------------------------------------------------

    private static final String REFUSED_KEY_PREFIX = "backup_refused_";

    private static String refusedKey(DataType dataType) {
        return REFUSED_KEY_PREFIX + dataType.name();
    }

    /** @return the kinds that are marked as refused, as a new set */
    public @NonNull Set<DataType> getRefused() {
        final EnumSet<DataType> refused = EnumSet.noneOf(DataType.class);
        for (DataType type : DataType.values()) {
            if (sharedPreferences.getBoolean(refusedKey(type), false)) refused.add(type);
        }
        return refused;
    }

    /** Marks a kind: the mail server has refused a message of it. */
    public boolean markRefused(@NonNull DataType dataType) {
        synchronized (SMS_RECORD_LOCK) {
            return sharedPreferences.edit().putBoolean(refusedKey(dataType), true).commit();
        }
    }

    /** Removes the marks of these kinds: a pass that ended without another failure has gone through them. Writes nothing when none of them is marked. */
    public void clearRefused(@NonNull Set<DataType> dataTypes) {
        synchronized (SMS_RECORD_LOCK) {
            SharedPreferences.Editor editor = null;
            for (DataType type : dataTypes) {
                if (!sharedPreferences.contains(refusedKey(type))) continue;
                if (editor == null) editor = sharedPreferences.edit();
                editor.remove(refusedKey(type));
            }
            if (editor != null) editor.commit();
        }
    }

'''
QUERIED = r'''    /**
     * U-088: the kinds this fetch has queried, also those whose query returned no row. A kind that the limit
     * per backup left out (BulkFetcher stops when the limit is used up) is not among them.
     */
    public EnumSet<DataType> queried() {
        return cursorMap.isEmpty() ? EnumSet.noneOf(DataType.class) : EnumSet.copyOf(cursorMap.keySet());
    }

'''
USER_NAME = r'''        /**
         * U-088: the account's user name, for the filter of a refusal's text. Decoded from the store's URI as the
         * constructor has decoded it, which is why it cannot fail here.
         */
        String userName() {
            return decodeUri(mStoreConfig.getStoreUri()).username;
        }

'''
TEXTS = r'''  <string name="status_refused_details">The mail server refused a message (<xliff:g id="kinds">%1$s</xliff:g>). The server says: \u201c<xliff:g id="server_text">%2$s</xliff:g>\u201d. The next backup tries it again.</string>
  <string name="status_refused_details_no_reason">The mail server refused a message (<xliff:g id="kinds">%1$s</xliff:g>) and gave no reason. The next backup tries it again.</string>
'''
GIVE_UP_OLD = '    return ListenableWorker.Result.failure(workDataOf(BackupWorker.KEY_FAILURE_REASON to "backoff_cap_exceeded"))\n'
GIVE_UP = '    return ListenableWorker.Result.failure(giveUpData ?: workDataOf(BackupWorker.KEY_FAILURE_REASON to "backoff_cap_exceeded"))\n'
N_EDITS = [
    (BW, 'import kotlinx.coroutines.ensureActive\nimport java.util.EnumSet\n',
         'import kotlinx.coroutines.ensureActive\nimport java.util.EnumMap\nimport java.util.EnumSet\n'),
    (BW, ') : CoroutineWorker(context, params) {\n\n    override suspend fun doWork(): Result {\n',
         ') : CoroutineWorker(context, params) {\n\n' + ATTEMPT_FIELD + '    override suspend fun doWork(): Result {\n'),
    (BW, '        const val KEY_FAILURE_REASON = "failure_reason"\n', '        const val KEY_FAILURE_REASON = "failure_reason"\n' + KEYS),
    (BW, '            } else null\n        }\n    }\n}\n', '            } else null\n        }\n    }\n}\n' + ATTEMPT_CLASS),
    (RETRY, 'import androidx.work.ListenableWorker\n', 'import androidx.work.Data\nimport androidx.work.ListenableWorker\n'),
    (RETRY, ''' * Call this only where a run asks for a retry, never at its start.
 */
internal fun ListenableWorker.retryOrGiveUp(tag: String, site: String): ListenableWorker.Result {
''', ''' * Call this only where a run asks for a retry, never at its start.
 *
 * U-088: [giveUpData] takes the place of the reason "backoff_cap_exceeded" in that failure: a backup
 * that asked for a retry because the mail server refused a message gives the refusal's data instead.
 * A restore passes none.
 */
internal fun ListenableWorker.retryOrGiveUp(tag: String, site: String, giveUpData: Data? = null): ListenableWorker.Result {
'''),
    (RETRY, GIVE_UP_OLD, GIVE_UP),
    (CURSORS, 'import java.util.ArrayList;\n', 'import java.util.ArrayList;\nimport java.util.EnumSet;\n'),
    (CURSORS, '    @Override public boolean hasNext() {\n', QUERIED + '    @Override public boolean hasNext() {\n'),
    (DTP, '    public long getMostRecentSyncedDate() {\n', MARKS + '    public long getMostRecentSyncedDate() {\n'),
    (ADAPTER, '        /** Package-private test seam: returns the resolved TrustedSocketFactory. */\n',
              USER_NAME + '        /** Package-private test seam: returns the resolved TrustedSocketFactory. */\n'),
    (STRINGS, '  <string name="status_canceled">Canceled</string>\n', TEXTS + '  <string name="status_canceled">Canceled</string>\n'),
]

# ---- U: the behaviour -------------------------------------------------------------------------------------
THROW_OLD = r'''                // BUG-051 (see NOTICE): only a final OK says that the message is stored.
                if (response.size() < 1 || !ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.OK)) {
                    throw new NegativeImapResponseException("Command: " + command + "; response: " + response,
                            AlertResponse.getAlertText(response));
                }
'''
THROW = r'''                // BUG-051 (see NOTICE): only a final OK says that the message is stored.
                // U-088 (see NOTICE): the refusal has a type of its own, thrown here and nowhere else.
                if (response.size() < 1 || !ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.OK)) {
                    throw new NegativeImapResponseException.RefusedAppend(
                            "Command: " + command + "; response: " + response, response);
                }
'''
GO_AHEAD_IF = '                    if (response.isContinuationRequested()) {\n                        EOLConvertingOutputStream eolOut'
NOTICE_OLD = 'Changes made since then, by SMS Backup+ (behavior changes unless noted):\n\n'
NOTICE_NEW = NOTICE_OLD + r'''  U-088    NegativeImapResponseException is public and has a nested class RefusedAppend,
           which ImapFolder.appendMessages throws for a final (tagged) reply to APPEND
           that is not OK, in place of the plain NegativeImapResponseException of
           BUG-051. No other command throws it. It carries the reply's free text: what
           follows the status word NO or BAD and an optional response code in brackets
           (null when there is none, and for another status word). The exception's
           message, the alert text and what is sent to the server are as before.
'''
CATCH_REFUSAL = r'''        } catch (NegativeImapResponseException.RefusedAppend e) {
            // U-088: the one place of the adapter that says "the server has refused this message".
            throw new MessageRefusedException(
                    MessageRefusedException.textToShow(e.getResponseText(), store.userName()), e);
'''
APPEND_TAIL = r'''            return result.getMaxDate();
        } catch (XOAuth2AuthenticationFailedException e) {
            throw new XOAuth2FailedException(e.getStatus(), e);
        } catch (AuthenticationFailedException e) {
            throw new RequiresLoginException();
'''
APPEND_DOC_OLD = r'''     * {@code result.getMaxDate()} independently. The confirmation is the server's final OK to each
     * message; on any other final reply the k-9 layer throws (BUG-051), and so does this method.
     * The rule, the date's unit (MMS: seconds) and the limits: CNTR-MODERNIZATION-007 v3, Rule 6.
     */
'''
APPEND_DOC = r'''     * {@code result.getMaxDate()} independently. The confirmation is the server's final OK to each
     * message; on any other final reply the k-9 layer throws (BUG-051), and so does this method:
     * a {@link MessageRefusedException} with the server's free text, filtered (U-088). No other
     * failure has that type, a refused search for the new message's id included.
     * The rule, the date's unit (MMS: seconds) and the limits: CNTR-MODERNIZATION-007, Rule 6.
     */
'''
SEAM_DOC_OLD = r'''     * XOAuth2 first (subtype of AuthenticationFailed), then AuthenticationFailed,
     * then magic-string check, then generic backstop.
     *
'''
SEAM_DOC = r'''     * XOAuth2 first (subtype of AuthenticationFailed), then AuthenticationFailed,
     * then magic-string check, then generic backstop. A refused APPEND is not translated here
     * but in {@link #appendMessages}, the only operation that can meet one (U-088).
     *
'''
PORT_DOC_OLD = r'''     * <p><b>Confirmed append (CNTR-MODERNIZATION-007 v3, Rule 6; BUG-010, BUG-051):</b> returns only
     * after the server has stored every message in {@code result}, and throws otherwise, also when the
     * server refuses a message. Callers MUST advance the watermark for this batch only after a normal
'''
PORT_DOC = r'''     * <p><b>Confirmed append (CNTR-MODERNIZATION-007, Rule 6; BUG-010, BUG-051, U-088):</b> returns only
     * after the server has stored every message in {@code result}, and throws otherwise. When the
     * server refuses a message (its final reply to the message's APPEND is not OK), it throws a
     * {@link MessageRefusedException}, which carries the server's free text for display; nothing else
     * has that type. The backup then holds back the refused message's kind for the rest of the pass
     * and goes on with the other kinds; any other failure ends the pass (CNTR-MODERNIZATION-004). Callers MUST advance the watermark for this batch only after a normal
'''
PORT_THROWS_OLD = r'''     * @throws MailException on any IMAP failure, a refusal by the server included; the caller must not
     *         advance the watermark
'''
PORT_THROWS = r'''     * @throws MailException on any IMAP failure; a refusal by the server is its subtype
     *         {@link MessageRefusedException}. The caller must not advance the watermark
'''
CLEAR_OLD = r'''            for (DataType type : DataType.values()) {
                editor.remove(type.maxSyncedPreference);
            }
            // U-070: Reset'''
FORGET = '                editor.remove(refusedKey(type));   // U-088: Reset and account removal forget the marks too\n'
CLEAR = r'''            for (DataType type : DataType.values()) {
                editor.remove(type.maxSyncedPreference);
''' + FORGET + r'''            }
            // U-070: Reset'''
BEGIN = '        attempt.begin(preferences.dataTypePreferences.refused)\n'
TURN_OLD = r'''            setProgress(workDataOf(PROGRESS_KEY_STATE to STATE_CALC))
        }
        return backUp(backupType)
'''
TURN = r'''            setProgress(workDataOf(PROGRESS_KEY_STATE to STATE_CALC))
        }
        // U-088 (IC-5): from here the attempt is a backup. Which kinds are marked as refused is read once, now:
        // a mark that this attempt writes itself does not make its own refusal a known one.
''' + BEGIN + r'''        return backUp(backupType)
'''
NOTHING_OLD = r'''                Log.i(TAG, "BackupWorker: nothing to backup")
                Result.success(workDataOf(PROGRESS_KEY_BACKED_UP to 0, PROGRESS_KEY_ITEMS_TO_SYNC to 0))
'''
NOTHING = r'''                Log.i(TAG, "BackupWorker: nothing to backup")
                passEnded(cursors.queried(), preferences)
                Result.success(workDataOf(PROGRESS_KEY_BACKED_UP to 0, PROGRESS_KEY_ITEMS_TO_SYNC to 0))
'''
LOOP_DOC_OLD = r'''     * if batch N succeeds and batch N+1 fails, batch N's watermark remains committed and only
     * batch N+1 is retried.
     *
'''
LOOP_DOC = r'''     * if batch N succeeds and batch N+1 fails, batch N's watermark remains committed and only
     * batch N+1 is retried.
     *
     * U-088: one failure does not leave the loop. A call of this function is a pass: a run has one, and a
     * second one when its first meets a refused XOAUTH2 login and the token is renewed. When the mail server
     * refuses a message ([MessageRefusedException]) while the run's job is active, nothing is recorded for
     * it, as after any throw; its kind is marked and held back for the rest of the pass (the refused message
     * and those behind it wait for the run's next attempt or the next backup), and the loop goes on with the
     * other kinds. A pass in which a kind was refused never ends in success ([endRefused]). A run can, in one
     * case: a first pass that noted a refusal and then met the refused XOAUTH2 login is followed by a second
     * pass, which begins anew, offers every kind again and decides alone. Every other exception leaves the
     * loop and ends the pass as before, also after a refusal: the connection error, the refused login or the
     * cancellation then decides the result.
     *
'''
SKIP_KIND = '                if (cursor.type in attempt.refused) continue\n'
HEAD_OLD = r'''                val cursor = cursors.next()
                Log.v(TAG, "BackupWorker: backing up: $cursor")
'''
HEAD = r'''                val cursor = cursors.next()
                // U-088: a kind of which the server has refused a message is held back for the rest of the pass. No
                // further row of it is converted; the cursor is moved through them, each still behind the check above.
                // Its folder is neither opened nor uploaded to again in this pass.
''' + SKIP_KIND + r'''                Log.v(TAG, "BackupWorker: backing up: $cursor")
'''
UPLOAD_OLD = r'''                    // U-053 (TE-003): delegate confirmed-append + watermark gating to the
                    // named internal seam so tests can exercise this production code directly.
                    appendBatchAndUpdateWatermark(transport, cursor.type, result, preferences.dataTypePreferences)
'''
UPLOAD_CALL = '                        appendBatchAndUpdateWatermark(transport, cursor.type, result, preferences.dataTypePreferences)\n'
CATCH = '                    } catch (e: MessageRefusedException) {\n'
HELD = r'''                        rethrowIfCancelled(e, TAG, "BackupWorker.backupCursors")
                        currentItemsToSync -= holdBack(cursor, e, preferences)
                        continue
                    }
'''
UPLOAD = r'''                    // U-053 (TE-003): delegate confirmed-append + watermark gating to the
                    // named internal seam so tests can exercise this production code directly.
                    // U-088: only a refusal by the server is caught here; any other failure ends the pass as before.
                    // A refusal that arrives in a cancelled run is part of the cancellation and is not noted.
                    try {
''' + UPLOAD_CALL + CATCH + HELD
END_OLD = r'''            Log.i(TAG, "BackupWorker: backup complete, backedUp=$backedUpItems")
            return Result.success(workDataOf(
'''
PASS_ENDED = '            passEnded(cursors.queried(), preferences)\n'
REFUSED_END = '            if (attempt.refused.isNotEmpty()) return endRefused(config.backupType, backedUpItems)\n'
END = PASS_ENDED + REFUSED_END + '\n' + END_OLD
MARK = '        preferences.dataTypePreferences.markRefused(cursor.type)\n'
CLEAR_MARKS = '        preferences.dataTypePreferences.clearRefused(attempt.goneThrough)\n'
STILL_ACTIVE = '        currentCoroutineContext().ensureActive()\n'
MANUAL_END = r'''        if (backupType == BackupType.MANUAL) {
            Log.w(TAG, "BackupWorker: backup ended, the mail server refused $kinds, backedUp=$backedUpItems; failure, no retry")
            return Result.failure(data)
        }
'''
IS_NEW = '        val isNew = runAttemptCount > 0 || !attempt.knownAtStart.containsAll(kinds)\n'
KINDS_DATA = '            .putString(KEY_REFUSED_KINDS, attempt.refused.keys.joinToString(",") { it.name })\n'
FIRST_TEXT = '        attempt.refused.values.first()?.let { builder.putString(KEY_REFUSED_TEXT, it) }\n'
SEAM_KDOC_OLD = r'''    /**
     * Confirmed-append / watermark-gating seam (U-053, TE-003).
'''
NEW_FUNCTIONS = r'''    /**
     * U-088: the mail server has refused a message of [cursor]'s kind. The kind is noted for this pass and
     * marked for the attempts and backups that follow, with one warning whose cause holds the server's whole
     * reply, as the device log had it before. Nothing is recorded for the message (CNTR-MODERNIZATION-007, Rule 6).
     *
     * @return how many rows of the kind now wait for the next backup, the refused one included
     */
    private fun holdBack(cursor: BackupCursors.CursorAndType, e: MessageRefusedException, preferences: Preferences): Int {
        attempt.refuse(cursor.type, e.serverText)
''' + MARK + r'''        Log.w(TAG, "BackupWorker: the mail server refused a message (${cursor.type}); this kind waits for the next backup", e)
        return cursor.cursor.count - cursor.cursor.position
    }

    /**
     * U-088: a pass has ended and nothing but, at most, refusals failed. Every kind it [queried] and did not find
     * refused is gone through, and loses its mark if it had one. A kind that the limit per backup left unqueried
     * keeps its mark.
     */
    private fun passEnded(queried: Set<DataType>, preferences: Preferences) {
        attempt.endPass(queried)
''' + CLEAR_MARKS + r'''    }

    /**
     * U-088: the end of a pass in which the server refused one or more kinds and nothing else failed. Such a pass
     * never ends in success, and a cancelled run ends as a cancellation, not with this result.
     *  - MANUAL: a failure at once, with the data for the screen, and no retry (the product owner's PO-X).
     *  - Every other type (BROADCAST_INTENT too: working assumption WA-3): a retry under the cap of INV-3, and at
     *    the cap a failure with the same data. But if this is the backup's first attempt and every kind refused
     *    in this pass was already marked when the attempt began its work, a failure at once: the next trigger or
     *    period tries again (working assumption WA-4).
     */
    private suspend fun endRefused(backupType: BackupType, backedUpItems: Int): Result {
''' + STILL_ACTIVE + r'''        val kinds = attempt.refused.keys
        val data = refusalData()
''' + MANUAL_END + IS_NEW + r'''        if (!isNew) {
            Log.w(TAG, "BackupWorker: backup ended, the mail server refused $kinds as before, backedUp=$backedUpItems; failure, no retry")
            return Result.failure(data)
        }
        Log.w(TAG, "BackupWorker: backup ended, the mail server refused $kinds, backedUp=$backedUpItems; asking for a retry")
        return retryOrGiveUp(TAG, "BackupWorker", data)
    }

    /**
     * U-088 (AC-6): the data of a refusal's failure: the reason, the refused kinds in the worker's order and the
     * server's filtered text for the first of them, if it gave one. Nothing else of the server's, no folder and no
     * account name.
     */
    private fun refusalData(): androidx.work.Data {
        val builder = androidx.work.Data.Builder()
            .putString(KEY_FAILURE_REASON, REASON_MESSAGE_REFUSED)
''' + KINDS_DATA + FIRST_TEXT + r'''        return builder.build()
    }

'''
SEAM_THROWS_OLD = '     * @throws MailException if [openFolder] or [appendMessages] fails\n'
SEAM_THROWS = r'''     * @throws MailException if [openFolder] or [appendMessages] fails; a [MessageRefusedException] when the server
     *   refuses the message. [backupCursors] catches that one, holds the kind back and goes on with the others (U-088)
'''
SECOND_OLD = r'''                    val newTransport = mailTransportFactory.create()
'''
SECOND = r'''                    attempt.beginPass()   // U-088: the second pass fetches and tries every kind again
                    val newTransport = mailTransportFactory.create()
'''
SECOND_PASS = r'''                        closingTransport(newTransport) {
                            backupCursors(retryCursors, retryConfig, preferences, converter, calendarSyncer, retryItemsToSync)
                        }
'''
SECOND_NOTHING_OLD = r'''                    } else {
                        Result.success(workDataOf(PROGRESS_KEY_BACKED_UP to 0, PROGRESS_KEY_ITEMS_TO_SYNC to 0))
                    }
                } catch (ignored: MailException) {
'''
SECOND_NOTHING = r'''                    } else {
                        passEnded(retryCursors.queried(), preferences)
                        Result.success(workDataOf(PROGRESS_KEY_BACKED_UP to 0, PROGRESS_KEY_ITEMS_TO_SYNC to 0))
                    }
                } catch (ignored: MailException) {
'''
RETRYING = r'''            rethrowIfCancelled(e, TAG, "BackupWorker.fetchAndBackupItems")
            Log.w(TAG, "BackupWorker: MailException — retrying", e)
'''
LOGIN_FAILED = '            Log.w(TAG, "BackupWorker: auth failed (RequiresLoginException)", e)\n'
TYPES = '        val typesToBackup = getEnabledBackupTypes(preferences)\n'
CALENDAR_OLD = '                    // Calendar sync per CALLLOG batch (AC-10c / BackupTask.java:282-284)\n'
FAILED_OLD = r'''            WorkInfo.State.FAILED ->
                BackupState(SmsSyncState.ERROR, 0, 0, backupType, null,
                    MailException("BackupWorker failed"))
            WorkInfo.State.CANCELLED ->
                BackupState(SmsSyncState.CANCELED_BACKUP, 0, 0, backupType, null, null)
'''
FAILED = r'''            WorkInfo.State.FAILED ->
                BackupState(SmsSyncState.ERROR, 0, 0, backupType, null, failureOf(workInfo.outputData))
            WorkInfo.State.CANCELLED ->
                BackupState(SmsSyncState.CANCELED_BACKUP, 0, 0, backupType, null, null)
'''
IS_REFUSAL = '        if (output.getString(BackupWorker.KEY_FAILURE_REASON) != BackupWorker.REASON_MESSAGE_REFUSED) {\n'
FAILURE_OF = r'''    /**
     * U-088: what a failed backup tells the screen. Only a refusal by the mail server has words of its own: the
     * refused kinds and the server's filtered text, read from the worker's named keys. Every other failure is
     * shown as before. The worker's general failure reason can hold a provider's or a library's own text and is
     * never shown.
     */
    private fun failureOf(output: Data): Exception {
''' + IS_REFUSAL + r'''            return MailException("BackupWorker failed")
        }
        val kinds = output.getString(BackupWorker.KEY_REFUSED_KINDS).orEmpty().split(',')
            .mapNotNull { name -> DataType.values().firstOrNull { it.name == name } }
        return RefusedBackupException(kinds, output.getString(BackupWorker.KEY_REFUSED_TEXT))
    }

'''
MAP_STATE_OLD = '    private fun mapBackupProgressState(progressState: String): SmsSyncState? {\n'
ROW_OLD = r'''                } else {
                    final String errorMessage = state.getErrorMessage(getContext().getResources());
                    statusLabel.setText(R.string.status_unknown_error);
'''
ROW = r'''                } else if (state.exception instanceof RefusedBackupException) {
                    // U-088: a backup the mail server refused. The headline is the one of every error.
                    statusLabel.setText(R.string.status_unknown_error);
                    syncDetailsLabel.setText(refusedDetails((RefusedBackupException) state.exception));
                } else {
                    final String errorMessage = state.getErrorMessage(getContext().getResources());
                    statusLabel.setText(R.string.status_unknown_error);
'''
WITH_TEXT = '                : getString(R.string.status_refused_details, kinds, refused.serverText);\n'
DETAILS = r'''    /**
     * U-088: the details of a refused backup. The kinds in brackets are the names the app has for them. The
     * server's text is a format argument, never a format string, and is set as plain text.
     */
    private String refusedDetails(RefusedBackupException refused) {
        final StringBuilder kinds = new StringBuilder();
        for (DataType kind : refused.kinds) {
            if (kinds.length() > 0) kinds.append(", ");
            kinds.append(getString(kind.resId));
        }
        return refused.serverText == null
                ? getString(R.string.status_refused_details_no_reason, kinds)
''' + WITH_TEXT + r'''    }

'''
SET_ATTRS_OLD = '    private void setViewAttributes(final SmsSyncState state) {\n'
U_EDITS = [
    (FOLDER, THROW_OLD, THROW),
    (NOTICE, NOTICE_OLD, NOTICE_NEW),
    (ADAPTER, 'import com.fsck.k9.mail.store.imap.ImapStore;\n',
              'import com.fsck.k9.mail.store.imap.ImapStore;\nimport com.fsck.k9.mail.store.imap.NegativeImapResponseException;\n'),
    (ADAPTER, APPEND_DOC_OLD, APPEND_DOC),
    (ADAPTER, APPEND_TAIL, APPEND_TAIL + CATCH_REFUSAL),
    (ADAPTER, SEAM_DOC_OLD, SEAM_DOC),
    (PORT, PORT_DOC_OLD, PORT_DOC),
    (PORT, PORT_THROWS_OLD, PORT_THROWS),
    (DTP, CLEAR_OLD, CLEAR),
    (BW, 'import com.zegoggles.smssync.mail.transport.MailTransport\n',
         'import com.zegoggles.smssync.mail.transport.MailTransport\nimport com.zegoggles.smssync.mail.transport.MessageRefusedException\n'),
    (BW, TURN_OLD, TURN),
    (BW, NOTHING_OLD, NOTHING),
    (BW, LOOP_DOC_OLD, LOOP_DOC),
    (BW, HEAD_OLD, HEAD),
    (BW, UPLOAD_OLD, UPLOAD),
    (BW, END_OLD, END),
    (BW, SEAM_KDOC_OLD, NEW_FUNCTIONS + SEAM_KDOC_OLD),
    (BW, SEAM_THROWS_OLD, SEAM_THROWS),
    (BW, SECOND_OLD, SECOND),
    (BW, SECOND_NOTHING_OLD, SECOND_NOTHING),
    (MVM, 'import androidx.lifecycle.viewModelScope\n', 'import androidx.lifecycle.viewModelScope\nimport androidx.work.Data\n'),
    (MVM, 'import com.zegoggles.smssync.service.exception.EncryptionDegradedException\n',
          'import com.zegoggles.smssync.service.exception.EncryptionDegradedException\nimport com.zegoggles.smssync.service.exception.RefusedBackupException\n'),
    (MVM, FAILED_OLD, FAILED),
    (MVM, MAP_STATE_OLD, FAILURE_OF + MAP_STATE_OLD),
    (STATUS, 'import com.zegoggles.smssync.activity.events.PerformAction;\n',
             'import com.zegoggles.smssync.activity.events.PerformAction;\nimport com.zegoggles.smssync.mail.DataType;\n'),
    (STATUS, 'import com.zegoggles.smssync.service.exception.EncryptionDegradedException;\n',
             'import com.zegoggles.smssync.service.exception.EncryptionDegradedException;\nimport com.zegoggles.smssync.service.exception.RefusedBackupException;\n'),
    (STATUS, ROW_OLD, ROW),
    (STATUS, SET_ATTRS_OLD, DETAILS + SET_ATTRS_OLD),
]

# ---- B: BUG-057's first criterion, a part of its own (ruling 221) ---------------------------------------------
ASK_AGAIN = '                        currentCoroutineContext().ensureActive()\n'
B57 = r'''                        // BUG-057 (AC-1): the folder is opened here, and the run asks once more whether it is cancelled,
                        // right before the upload. A cancel that came while the folder was being opened (for a run's
                        // first message two logins and a SELECT) begins no upload. The seam opens the folder again and
                        // gets the one the transport has.
                        transport.openFolder(cursor.type, preferences.dataTypePreferences)
''' + ASK_AGAIN
B_EDITS = [
    (BW, '                    try {\n' + UPLOAD_CALL, '                    try {\n' + B57 + UPLOAD_CALL),
]

# ---- the test side ------------------------------------------------------------------------------------------
STORED_OLD = '                if (step.startsWith("$TAG OK")) stored.add(message ?: NO_TEXT)\n'
STORED = r"""                if (step.startsWith("$TAG OK")) {
                    stored.add(message ?: NO_TEXT)
                    storedAs.add(named ?: "?")
                }
"""
S_EDITS = [
    (SERVER, """begins with "+" also reads the message's text; [CLOSE] closes the connection; [pause] waits (BUG-049).
""", """begins with "+" also reads the message's text; [CLOSE] closes the connection; [pause] waits (BUG-049).
 * Every SELECT is answered with [selectReply] (U-088).
"""),
    (SERVER, """    val ended = AtomicInteger()
""", """    val ended = AtomicInteger()
    /** U-088: the messages whose text has arrived, each as its kind and its date, for example "MMS 1700000120". */
    val receivedAs = CopyOnWriteArrayList<String>()
    /** U-088: the messages the server has answered with a final OK, in the same form. */
    val storedAs = CopyOnWriteArrayList<String>()
"""),
    (SERVER, """    var searchReply = "OK done"
""", """    var searchReply = "OK done"

    /** U-088: the final reply to every SELECT, without its tag. */
    @Volatile
    var selectReply = "OK done"
"""),
    (SERVER, """                    "SELECT" -> send("* 0 EXISTS")
""", """                    "SELECT" -> {
                        send("* 0 EXISTS")
                        send("$tag $selectReply")
                        continue
                    }
"""),
    (SERVER, """            var message: Long? = null
""", """            var message: Long? = null
            var named: String? = null
"""),
    (SERVER, STORED_OLD, STORED),
    (SERVER, """                    received.add(message)
""", """                    received.add(message)
                    named = (KIND.find(text)?.groupValues?.get(1) ?: "?") + " " + message
                    receivedAs.add(named)
"""),
    (SERVER, """        private val DATE = Regex("X-smssync-date: ([0-9]+)")
""", """        private val DATE = Regex("X-smssync-date: ([0-9]+)")
        private val KIND = Regex("X-smssync-datatype: ([A-Z]+)")
"""),
]
WORDS = """        assertWithMessage("words the server has read as commands and that are none of IMAP's")
            .that((server.commands.map { it.substringAfter(' ').substringBefore(' ') }.toSet() - IMAP_WORDS).toString()).isEqualTo("[]")
"""
R_EDITS = [
    (APPEND_TEST, """ * BackupWorker on top. What an upload promises: CNTR-MODERNIZATION-007 v3, Rule 6.
""", """ * BackupWorker on top. What an upload promises: CNTR-MODERNIZATION-007, Rule 6. Since story U-088 a refusal has
 * a type of its own, and a refused manual backup ends as a failure at once (RefusedKindsTest has the rest).
"""),
    (APPEND_TEST, """    /** AC-2: the server refuses at once, so the text is never sent. */
    @Test
    fun noInsteadOfTheGoAhead_isAFailedUpload_andTheTextIsNotSent() {
        server.onAppend("$TAG NO [OVERQUOTA] Mailbox is full")
        assertRefusal(failureOf(D), "NO, [OVERQUOTA], Mailbox is full")
        assertThat(server.received).isEmpty()
    }
""", """    /** AC-2: the server refuses at once, instead of the go-ahead. That the text is then not sent: the test of the same connection, below. */
    @Test
    fun noInsteadOfTheGoAhead_isAFailedUpload() {
        server.onAppend("$TAG NO [OVERQUOTA] Mailbox is full")
        assertRefusal(failureOf(D), "NO, [OVERQUOTA], Mailbox is full")
    }
"""),
    (APPEND_TEST, """     * The first refusal has no text, so its reply is the bare status word.
     */
""", """     * The first refusal has no text, so its reply is the bare status word. U-088 (ruling 194): nothing but
     * commands has reached the server, so the text of a message that was refused instead of the go-ahead was
     * not sent; the server would have read its lines as commands.
     */
"""),
    (APPEND_TEST, """        assertThat(upload(D + 2000, folder = folder)).isEqualTo(D + 2000)
        assertThat(server.stored).containsExactly(D + 2000)
""", """        assertThat(upload(D + 2000, folder = folder)).isEqualTo(D + 2000)
""" + WORDS + """        assertThat(server.stored).containsExactly(D + 2000)
"""),
    (APPEND_TEST, """    /** AC-1: a retry is asked for, watermark, record and count do not move, the log names the reason, and the next backup takes the SMS. */
""", """    /** AC-1: watermark, record and count do not move, the log names the reason, and the next backup takes the SMS. U-088: the manual backup fails at once. */
"""),
    (APPEND_TEST, """        assertThat(backup(harness)).isEqualTo("retry; watermark none; 0 recorded; on the server []")
        val reasons = appLines("BackupWorker: MailException — retrying").map { it.throwable?.cause?.message.orEmpty() }
""", """        assertThat(backup(harness)).isEqualTo("failure; watermark none; 0 recorded; on the server []")
        val reasons = appLines("BackupWorker: the mail server refused a message (SMS); this kind waits for the next backup")
            .map { it.throwable?.cause?.message.orEmpty() }
"""),
    (APPEND_TEST, """        assertThat(backup(harness)).isEqualTo("retry; watermark D+0; 1 recorded; on the server [0]")
""", """        assertThat(backup(harness)).isEqualTo("failure; watermark D+0; 1 recorded; on the server [0]")
"""),
    (APPEND_TEST, """    /** The exception of the library's ordinary commands, with the server's words, as the plain MailException. */
    private fun assertRefusal(e: MailException, reply: String) {
        assertThat(e.javaClass).isEqualTo(MailException::class.java)
        assertWithMessage("cause").that(e.cause?.javaClass?.simpleName).isEqualTo("NegativeImapResponseException")
""", """    /** U-088: the port's type for a refusal, which is a MailException; its cause is the library's type for a refused APPEND, with the server's words. */
    private fun assertRefusal(e: MailException, reply: String) {
        assertWithMessage("type of the failure").that(e.javaClass.simpleName).isEqualTo("MessageRefusedException")
        assertWithMessage("cause").that(e.cause?.javaClass?.simpleName).isEqualTo("RefusedAppend")
"""),
    (APPEND_TEST, """        const val PHONE = "+15550510001"
""", """        const val PHONE = "+15550510001"
        /** The commands of IMAP and of the extensions the vendored library can use. */
        val IMAP_WORDS = setOf("CAPABILITY", "NOOP", "LOGOUT", "STARTTLS", "AUTHENTICATE", "LOGIN", "SELECT", "EXAMINE", "CREATE",
            "DELETE", "RENAME", "SUBSCRIBE", "UNSUBSCRIBE", "LIST", "LSUB", "STATUS", "APPEND", "CHECK", "CLOSE", "EXPUNGE", "SEARCH",
            "FETCH", "STORE", "COPY", "UID", "NAMESPACE", "ID", "ENABLE", "COMPRESS", "IDLE", "DONE")
"""),
]
HUNG_TEST = TEST + 'mail/transport/HungConnectionTest.kt'
H_EDITS = [
    (HUNG_TEST, """        assertWithMessage("the refused backup").that(backup(newTransport()))
            .isEqualTo("retry; watermark none; 0 recorded; on the server []")
""", """        assertWithMessage("the refused backup").that(backup(newTransport()))
            .isEqualTo("failure; watermark none; 0 recorded; on the server []")
"""),
]
# BUG-057's part: the two existing tests that name openFolder
TWICE = 'calls=[checkSettings, openFolder, openFolder, appendMessages, openFolder, openFolder, appendMessages, closeFolders]",\n'
ONCE = 'calls=[checkSettings, openFolder, appendMessages, openFolder, appendMessages, closeFolders]",\n'
BT_EDITS = [
    (LATE_TEST, """        assertThat(run.calls).containsExactly("checkSettings", "openFolder", "appendMessages", "closeFolders").inOrder()
""", """        assertThat(run.calls).containsExactly("checkSettings", "openFolder", "openFolder", "appendMessages", "closeFolders").inOrder()
"""),
    (ORDER_TEST, '            "run=1|watermark=1700000002000|' + ONCE, '            "run=1|watermark=1700000002000|' + TWICE),
    (ORDER_TEST, '            "run=2|watermark=1700000003000|calls=[checkSettings, openFolder, appendMessages, closeFolders]",\n',
                 '            "run=2|watermark=1700000003000|calls=[checkSettings, openFolder, openFolder, appendMessages, closeFolders]",\n'),
    (ORDER_TEST, '            "run=3|watermark=1700000005000|' + ONCE, '            "run=3|watermark=1700000005000|' + TWICE),
]

# ---- the blobs of every state -----------------------------------------------------------------------------------
BLOBS = {
    'start': {
        'app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt': 'b70e0d004e177af6b3167c934e5537b9e0150324',
        'app/src/main/java/com/zegoggles/smssync/activity/StatusPreference.java': 'c3e0693c7f9bd8bc6450eb89ca8763f6efe91850',
        'app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java': 'b13fe7a7b1ef45779f4906d170fd5152ae03a941',
        'app/src/main/java/com/zegoggles/smssync/mail/transport/MailTransport.java': '6234feb262155bf7e2da61605609058e5457bcae',
        'app/src/main/java/com/zegoggles/smssync/mail/transport/MessageRefusedException.java': 'absent',
        'app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java': '4547002f2df19af6a8ab1ee5d69872e46feeb99e',
        'app/src/main/java/com/zegoggles/smssync/service/BackupCursors.java': '2f467770ce18e4e91075f8a00135aa7aa6b1859e',
        'app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt': 'e0f4b4fafd5f44c11405839e43571ca33f04bad2',
        'app/src/main/java/com/zegoggles/smssync/service/WorkerRetry.kt': 'ae5fc6aa8ce74874a9f942ea973640f10f9d42c2',
        'app/src/main/java/com/zegoggles/smssync/service/exception/RefusedBackupException.java': 'absent',
        'app/src/main/res/values/strings.xml': 'a480bb22d8613ac328d5b4e75b36e02ae243d752',
        'app/src/test/java/com/zegoggles/smssync/activity/RefusedBackupScreenTest.kt': 'absent',
        'app/src/test/java/com/zegoggles/smssync/mail/transport/HungConnectionTest.kt': 'f91e8969d51fa4d1fa02a4610c33a0e367aff8f9',
        'app/src/test/java/com/zegoggles/smssync/mail/transport/RefusalTextTest.kt': 'absent',
        'app/src/test/java/com/zegoggles/smssync/mail/transport/RefusedAppendTest.kt': '9e5b38d0fd08c300d1580236f1a58b9a14618111',
        'app/src/test/java/com/zegoggles/smssync/mail/transport/RefusedKindsTest.kt': 'absent',
        'app/src/test/java/com/zegoggles/smssync/mail/transport/ScriptedImapServer.kt': 'ba850354f2deb38f308c9c8d7528fef418175005',
        'app/src/test/java/com/zegoggles/smssync/service/CancelBeforeUploadTest.kt': 'absent',
        'app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsBackupTest.kt': 'e7abb9e89b21b68f919819c23a6bd5e83b92b576',
        'app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsRegressionTest.kt': '997a7c679463f7c6dfd2994a931d0575f570ccc3',
        'app/src/test/java/com/zegoggles/smssync/service/RefusedBackupResultTest.kt': 'absent',
        'k9mail-vendored/NOTICE': '84940f3873423457dea2b5a03baf210424ceae41',
        'k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java': '3424c53b3cf9dfe4beb60ca108103e7b4fb044b0',
        'k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/NegativeImapResponseException.java': 'd3609013ea16d50b2ce94fd13d4bba622cf55a5b',
    },
    'tests': {
        'app/src/test/java/com/zegoggles/smssync/activity/RefusedBackupScreenTest.kt': '47d8932cc3bf07cab1a0093236837d3f978bba4b',
        'app/src/test/java/com/zegoggles/smssync/mail/transport/HungConnectionTest.kt': '1acca0123fea1e40dd921411aef2bfde223e68a2',
        'app/src/test/java/com/zegoggles/smssync/mail/transport/RefusalTextTest.kt': '2b79ad35046f292815c179e4a2c21bbe30a63c9b',
        'app/src/test/java/com/zegoggles/smssync/mail/transport/RefusedAppendTest.kt': 'd7fbbd280a187bf48c1c9051afb6f5599ed2b718',
        'app/src/test/java/com/zegoggles/smssync/mail/transport/RefusedKindsTest.kt': 'c52ddfa73d610223ffd213d8df791c5c7c07126f',
        'app/src/test/java/com/zegoggles/smssync/mail/transport/ScriptedImapServer.kt': '2750a36bdb34bb22dc52a081a981ba7c9964ae36',
        'app/src/test/java/com/zegoggles/smssync/service/RefusedBackupResultTest.kt': '2ee9f6b058c6f532036416cfd9695eb4341bb766',
    },
    'stub': {
        'app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java': 'fb5b04d1b0c08b2fbe6ce96d1d847d964c1b0c35',
        'app/src/main/java/com/zegoggles/smssync/mail/transport/MessageRefusedException.java': 'cdf287442bea1daeabc1a13c9cf774195fd2d8d9',
        'app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java': '9869078cc11f23f79e6d29283a9550bdcc71b4c1',
        'app/src/main/java/com/zegoggles/smssync/service/BackupCursors.java': '02de8df82f8330997335044c11904bcef855c122',
        'app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt': 'f7137fa98ae9bd1f5739769ea00d9d32998af552',
        'app/src/main/java/com/zegoggles/smssync/service/WorkerRetry.kt': '6984435a46648163a3248a05f24f31f479fe6246',
        'app/src/main/java/com/zegoggles/smssync/service/exception/RefusedBackupException.java': '8935e5206297ea3f08dff67832a305c3243bb168',
        'app/src/main/res/values/strings.xml': '958f55f33199976a8fd80dec4aee18af0599c516',
        'k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/NegativeImapResponseException.java': 'bbc6ee7db6d280427aef24cdba2cdf3ffc7e77e3',
    },
    'fixed': {
        'app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt': '053c8d6558a5e94a05907182e13c581749e710b8',
        'app/src/main/java/com/zegoggles/smssync/activity/StatusPreference.java': 'c1bc8491b2940106de7fbdb937f6c1ca9b96236e',
        'app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java': '46e84e0ca5d744513ebd98428620d3032881b746',
        'app/src/main/java/com/zegoggles/smssync/mail/transport/MailTransport.java': 'b1a585d00dd0a401a4a9129ae267fd00f02c6fce',
        'app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java': 'db5f8ed66aee8e486521a228c34d13d9b94930ad',
        'app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt': '2eb65ab59842b0bb296f9f491a7f3e812a9e573d',
        'k9mail-vendored/NOTICE': 'd6d7b9d5d3e8934299106092f2da0054164f13c8',
        'k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java': '9f691db61ab521eb0e234b2557b4893131efbb2e',
    },
    'b57tests': {
        'app/src/test/java/com/zegoggles/smssync/service/CancelBeforeUploadTest.kt': '7df474f157b992d24d6fa40351bce18d58c0be67',
        'app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsBackupTest.kt': '8378697098ff31174755207de3f2af56561bbab7',
        'app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsRegressionTest.kt': '67949dbbf04ce324c952ae5bf99aac7a15d6e209',
    },
    'final': {
        'app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt': '7837821def851295e4c10972c40d89da44d0256f',
    },
}
for _before, _after in (('start', 'tests'), ('tests', 'stub'), ('stub', 'fixed'), ('fixed', 'b57tests'), ('b57tests', 'final')):
    BLOBS[_after] = {**BLOBS[_before], **BLOBS[_after]}
PARSER_BLOB, WC_BLOB = 'a6293ab5039da45b762040963733527a9dac5724', '0c10fc2105e1b3b431ba0b158c16c1d7ac9bf727'
# for each injection: the blobs of the files it changes, in the order of their paths
INJECTED = {
    'without': {
        'M-1': ['03ed8a032b334702f7fecc2b37c6ac1a254f1b25'],
        'M-2': ['371aea93c98263f66be45adc728e09c0b0474877'],
        'M-3': ['5f8fb6925b93be942eed881d8f7140759decc78f'],
        'M-4': ['5716ac705b1379e50e86cf10772e786de49261bb'],
        'M-5': ['af1277fecb0a8cd8199c12ab0f2fbe3b61d836a5', 'e27915e9a2221b550047bfaf86eae18c1c1d3506'],
        'M-6': ['2a96ba04ab41f4b6891b503b581560b0dcebf31b'],
        'M-7': ['f526ba7046a27ffe62c70985b72966dbfeb3ec0a'],
        'M-8': ['57db37741e321a9125bc796f207af3d38327541a'],
        'M-9': ['d698ad6d26e97eec38add87825714c2fd61c7f41'],
        'M-10': ['3cba68e0ced9fd45749d626eb9382bbf212d0873'],
        'M-11': ['f19d2e977d3d1e8ccc694ea9a1b11c4a4f3d226b'],
        'M-12': ['76103641b2a088af03d8a99fc739cea4ae30aea7'],
        'M-13': ['c4906927f7f71f36d9c9520e80ad7294d0cc1e9c'],
        'M-14': ['a1aade568df1ec2e50c0cc63b8bee618b8b3458e'],
        'M-15': ['85f4bc8cca24896ead6b2a8c084c77d006020f8d'],
        'M-16': ['b01fb2b490177b0b0adb03cde5830c2dd0951a6e'],
        'M-17': ['649baa1815a7b0bdb99c8f446e056515af04f188'],
        'M-18': ['8967819926b14a462ee386c0075d968840ae4123'],
        'M-19': ['2a05aee027a38160bfcc3359b0a7a0931e1a2850'],
        'M-20': ['495daafe54c4fe7c2305b0df0ad8d071f18a5793'],
        'M-21': ['defd9b78a946441575eb5c59ea9c70bdd6aef02a'],
        'M-22': ['3e74a9a4fc63f021f86cb715dcf7aed4c6ecf6b1'],
        'M-23': ['4e67ba3294bd0e3dab27153189f1858540c9e780'],
        'M-24': ['bb3c98f89d206d2f1a5ef66f8eab202fab8bfee7'],
        'M-25': ['9869078cc11f23f79e6d29283a9550bdcc71b4c1'],
        'M-26': ['65ae904acee6cb7e10a0129ae856b610adafcbba'],
        'M-27': ['0820f36d7bbadfb6e5d9286196cfc21b973e3429'],
        'M-28': ['19206763eee4565ba629bf68bc7266da5a76fd6d'],
        'M-29': ['f9703d0af8998e782957221885b2528f1a9492a2'],
        'M-30': ['ddd85d98ee456921b29b51c1398f26d797277a81'],
        'M-31': ['ac8b3fccaaf11b2cdc9d70bc3e3eb4db87e342ba'],
        'M-32': ['a7098f208c679bb1886796046517c6685fb648be'],
        'M-33': ['16f18fdc6e09d4fd458c7dc556e9c2309ae1941d'],
        'M-34': ['2b444f58c96fb2196f6666c9fd9b9a42d9cc9039'],
        'M-35': ['5cb70662d344dc3e5c6c870bcd53392c42dca89b'],
        'M-36': ['b1513bfb82e7081f5482ef76bb00fb9509e43d78'],
        'R-51-5': ['24b9b2ce80e5383dba326f42368a42feca68421f'],
        'R-49-3': ['522e5209e930f86553490691bde7d088167c5dcd'],
        'R-49-4': ['0c5384293ac0bce1950066854dcd35ef36cf3b23'],
        'R-49-5': ['292e50e6862aa5c84931dc565d9e9c9b6127aea8'],
        'R-86-13': ['15e5d3e81f4150f6e82d2b400905ad74630ae7c0'],
    },
    'with': {
        'M-1': ['da0a408e74db8298586bad286038ce6e9c018432'],
        'M-2': ['7e3e13cc9e1c0344b409028d1cc6e9857fb3dfa4'],
        'M-3': ['1f18ffbe6e4d756f82bdfc43f076c76996746988'],
        'M-4': ['9808e04cca5c074df294210e02617dae852d5384'],
        'M-5': ['af1277fecb0a8cd8199c12ab0f2fbe3b61d836a5', 'e27915e9a2221b550047bfaf86eae18c1c1d3506'],
        'M-6': ['1177cadba7a052582972abdd8eea6cbbcfa419c5'],
        'M-7': ['6c6a6b077f17c44472d919299a61aaf246312fe7'],
        'M-8': ['f0679a77422f631a4ce0c5806695f16865538763'],
        'M-9': ['64d4eed39139c979c1c38e08a51a48ab804b88e3'],
        'M-10': ['3cba68e0ced9fd45749d626eb9382bbf212d0873'],
        'M-11': ['f19d2e977d3d1e8ccc694ea9a1b11c4a4f3d226b'],
        'M-12': ['76103641b2a088af03d8a99fc739cea4ae30aea7'],
        'M-13': ['c4906927f7f71f36d9c9520e80ad7294d0cc1e9c'],
        'M-14': ['a1aade568df1ec2e50c0cc63b8bee618b8b3458e'],
        'M-15': ['9d3a01fdfa4b227bf519010f92e8f6a3471e35e3'],
        'M-16': ['097c105969e8d83baa621dae79cc48ec8783c55f'],
        'M-17': ['aeee809fdf721008796fe0195fca8d85a9deda24'],
        'M-18': ['1131a1b052374958d988465fefcbd65a5526b2e7'],
        'M-19': ['d55f2081dd9b599c47519b328619c1b8f847bad0'],
        'M-20': ['fc1760b99ff1f5f618ec7bc3025ce23d39af1aad'],
        'M-21': ['684b0ecff44203bbd8cbafcb2d2d263e1f90a938'],
        'M-22': ['ad3e92b4c6abfe300bbe3aa1bf47459b4b72d517'],
        'M-23': ['e31c73bb3487120e17257187fab62e73abf63e3d'],
        'M-24': ['c93ca65f346c43b922f64879c6c8021522f54b06'],
        'M-25': ['9869078cc11f23f79e6d29283a9550bdcc71b4c1'],
        'M-26': ['fd31e8882e776aeb9090e192a1187b005b25aa89'],
        'M-27': ['5ea80c1d7cb8d6b312302eb36b71220173c6c983'],
        'M-28': ['aa10dbab94e680930eed63d86fdf1516d20d2aba'],
        'M-29': ['b7ebf7e72e8646c56c109ca81e63e9d2360379c2'],
        'M-30': ['ddd85d98ee456921b29b51c1398f26d797277a81'],
        'M-31': ['ac8b3fccaaf11b2cdc9d70bc3e3eb4db87e342ba'],
        'M-32': ['2585723786e53f774035b13fd8d41ed8c50e42f7'],
        'M-33': ['16f18fdc6e09d4fd458c7dc556e9c2309ae1941d'],
        'M-34': ['89b70c124e4a98dd3354a98bf747d7a4bb40172e'],
        'M-35': ['5cb70662d344dc3e5c6c870bcd53392c42dca89b'],
        'M-36': ['cf95c8d4363e4d95fc3d2803b1e08333a64d2c2a'],
        'MB-1': ['874146efb1455ba1dc17057476e03288cf9567e4'],
        'R-51-5': ['bcfbdbcfeee1035115a0503398e86857d98dd0f2'],
        'R-49-3': ['fcc903b624db72a77a990efb3aeedf3e7c9acf8e'],
        'R-49-4': ['297436a689bc606f6970ac5bb0a53f014036ea23'],
        'R-49-5': ['7ad7e63aec915b173e3e17edfce968beabd1b2ec'],
        'R-86-13': ['b016b9217363697e3ff71b056303f3e9cf8a25af'],
        'R-49-14': ['005150228f59b3255bb7338392a7030944e070bf'],
        'R-49-16': ['382802c26dbacf3d6ba9adef34f5b9197e8611fa'],
    },
}

# ---- the injections: id -> [(file, old, new), ...], each on the complete change -----------------------------------
PARSER, TEXT_FILTER = IMAP + 'ImapResponseParser.java', REFUSED_EX
WC = MAIN + 'service/WorkerCancellation.kt'
HELD_END = '                    }\n'
END_HEAD = '    private suspend fun endRefused(backupType: BackupType, backedUpItems: Int): Result {\n'
ONLY_REFUSAL = '                    // U-088: only a refusal by the server is caught here; any other failure ends the pass as before.\n'
OPEN_TAIL = '            return new BackupFolderHandle(store.openFolder(type, prefs));\n        } catch (XOAuth2AuthenticationFailedException e) {\n'
FILTERED = '                    MessageRefusedException.textToShow(e.getResponseText(), store.userName()), e);\n'
NAME_OUT = r'''        if (userName != null && !userName.isEmpty()) {
            text = Pattern.compile(Pattern.quote(userName), Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE)
                    .matcher(text).replaceAll(Matcher.quoteReplacement(ELLIPSIS));
        }
'''
CUT = r'''        if (text.length() > MAX_SHOWN) {
            int end = MAX_SHOWN - 1;
            if (Character.isHighSurrogate(text.charAt(end - 1))) end--;
            text = text.substring(0, end) + ELLIPSIS;
        }
'''
NOT_CANCELLED = '                        rethrowIfCancelled(e, TAG, "BackupWorker.backupCursors")\n'
IF_SPLIT = '            if (Character.isHighSurrogate(text.charAt(end - 1))) end--;\n'
AS_REFUSAL = '            if (attempt.refused.isNotEmpty()) return endRefused(config.backupType, 0)\n'
UPLOAD51 = '        val confirmedMaxDate: Long = transport.appendMessages(folder, result)\n'
AGAIN = 'backupCursors(retryCursors, retryConfig, preferences, converter, calendarSyncer, retryItemsToSync)\n'
RETHROW_1 = '            rethrowIfCancelled(e, TAG, "BackupWorker.fetchAndBackupItems")\n'
RETHROW_2 = '                    rethrowIfCancelled(ignored, TAG, "BackupWorker.handleAuthError")   // BUG-049, as in fetchAndBackupItems\n'
GRACE = '    if (!workEnded.await(CANCEL_GRACE_MS, TimeUnit.MILLISECONDS)) closeQuietly(transport)\n'
AT_END = '        workEnded.countDown()\n        cancelWatch.complete()\n        closeQuietly(transport)\n'
INJ = {
    'M-1': [(BW, HELD, '                        throw e\n' + HELD_END)],
    'M-2': [(BW, SKIP_KIND, '')],
    'M-3': [(BW, REFUSED_END, '')],
    'M-4': [(BW, CATCH, CATCH.replace('MessageRefusedException', 'MailException')),
            (BW, 'holdBack(cursor, e, preferences)\n', 'holdBack(cursor, e as? MessageRefusedException ?: MessageRefusedException(null, e), preferences)\n')],
    'M-5': [(PARSER, '            throw new NegativeImapResponseException(message, alertText);\n',
                     '            throw new NegativeImapResponseException.RefusedAppend(message, response);\n'),
            (ADAPTER, OPEN_TAIL, OPEN_TAIL.replace('        } catch (XOAuth2', '        } catch (NegativeImapResponseException.RefusedAppend e) {\n'
                                                   '            throw new MessageRefusedException(null, e);\n        } catch (XOAuth2'))],
    'M-6': [(BW, SKIP_KIND, '                if (cursor.type in attempt.refused) {\n'
                            '                    if (cursor.type == DataType.SMS) preferences.dataTypePreferences.recordExaminedSms(cursor.cursor)\n'
                            '                    continue\n                }\n')],
    'M-7': [(BW, IS_NEW, '        val isNew = true\n')],
    'M-8': [(BW, IS_NEW, '        val isNew = runAttemptCount > 0 || attempt.knownAtStart.none { it in kinds }\n')],
    'M-9': [(BW, TYPES, TYPES[:-1] + '.apply { removeAll(preferences.dataTypePreferences.refused) }\n')],
    'M-10': [(ADAPTER, FILTERED, '                    e.getResponseText(), e);\n')],
    'M-11': [(TEXT_FILTER, NAME_OUT + CUT, CUT + NAME_OUT)],
    'M-12': [(STATUS, WITH_TEXT, '                : String.format(refused.serverText, kinds);\n')],
    'M-13': [(MVM, IS_REFUSAL, '        if (true) {\n')],
    'M-14': [(FOLDER, GO_AHEAD_IF, GO_AHEAD_IF.replace('response.isContinuationRequested()', 'response.isContinuationRequested() || '
              '(response.getTag() != null && !ImapResponseParser.equalsIgnoreCase(response.get(0), Responses.OK))'))],
    'M-15': [(BW, MANUAL_END, '')],
    'M-16': [(BW, HELD, HELD.replace('                        continue\n', '                        if (config.backupType == BackupType.MANUAL) '
              'return endRefused(config.backupType, backedUpItems)\n                        continue\n'))],
    'M-17': [(BW, IS_NEW, '        val isNew = false\n')],
    'M-18': [(BW, RETRYING, RETHROW_1 + '            if (config.backupType == BackupType.MANUAL) '
              'return Result.failure(workDataOf(KEY_FAILURE_REASON to "manual_ends_at_once"))\n' + RETRYING[len(RETHROW_1):])],
    'M-19': [(BW, MARK, '        if (BackupType.MANUAL.name !in tags) preferences.dataTypePreferences.markRefused(cursor.type)\n')],
    'M-20': [(BW, CLEAR_MARKS, '')],
    'M-21': [(BW, RETRYING, RETHROW_1 + AS_REFUSAL + RETRYING[len(RETHROW_1):]), (BW, LOGIN_FAILED, AS_REFUSAL + LOGIN_FAILED)],
    'M-22': [(BW, HELD, HELD[:-len(HELD_END)] + '                    } catch (e: MailException) {\n'
              '                        if (attempt.refused.isEmpty()) throw e\n                        continue\n' + HELD_END)],
    'M-23': [(BW, SECOND_PASS, SECOND_PASS[:-1] + '.let { if (attempt.refused.isEmpty()) it else '
              'Result.failure(workDataOf(KEY_FAILURE_REASON to "auth_error_after_refresh")) }\n')],
    'M-24': [(BW, FIRST_TEXT, FIRST_TEXT.replace('.first()', '.last()'))],
    'M-25': [(DTP, FORGET, '')],
    'M-26': [(BW, PASS_ENDED + REFUSED_END, '            passEnded(EnumSet.allOf(DataType::class.java), preferences)\n' + REFUSED_END)],
    'M-27': [(BW, HELD, HELD[:-len(HELD_END)] + '                    } catch (e: RuntimeException) {\n                        continue\n' + HELD_END)],
    'M-28': [(BW, END_HEAD + STILL_ACTIVE, END_HEAD)],
    'M-29': [(BW, ONLY_REFUSAL, '                    if (cursor.type == DataType.CALLLOG && calendarSyncer != null) calendarSyncer.syncCalendar(result)\n' + ONLY_REFUSAL)],
    'M-30': [(TEXT_FILTER, '        if (userName != null && !userName.isEmpty()) {\n', '        if (userName != null) {\n')],
    'M-31': [(MVM, IS_REFUSAL, '        if (false) {\n')],
    'M-32': [(BW, KINDS_DATA, '            .putString(KEY_REFUSED_KINDS, attempt.refused.keys.first().name)\n')],
    # beyond the story's table: the adapter's own decision, so that every test of the port's type is seen failing under a fault
    'M-33': [(ADAPTER, CATCH_REFUSAL, '')],
    # for the guards W14 and X10, and for AC-2's count (Amendment A1)
    'M-34': [(BW, HELD, HELD[len(NOT_CANCELLED):])],
    'M-35': [(TEXT_FILTER, IF_SPLIT, '')],
    'M-36': [(BW, 'currentItemsToSync -= holdBack(cursor, e, preferences)\n', 'holdBack(cursor, e, preferences)\n')],
    # BUG-057's part
    'MB-1': [(BW, B57, B57[:-len(ASK_AGAIN)])],
    # run again, word for word from the tools of BUG-051, BUG-049 and U-086
    'R-51-5': [(BW, UPLOAD51, '        dataTypePreferences.setMaxSyncedDateAfterAppend(type, result.maxDate, result.mapList)\n' + UPLOAD51)],
    'R-49-3': [(BW, RETHROW_1, '')],
    'R-49-4': [(BW, RETHROW_2, '')],
    'R-49-5': [(BW, SECOND_PASS, '                        ' + AGAIN)],
    'R-86-13': [(BW, AGAIN, 'BackupTurn.take({}) { ' + AGAIN[:-1] + ' }\n')],
    'R-49-14': [(WC, GRACE, '    closeQuietly(transport)\n')],
    'R-49-16': [(WC, AT_END, '        cancelWatch.complete()\n        closeQuietly(transport)\n')],
}
B57_ONLY = ('MB-1', 'R-49-14', 'R-49-16')   # the runs that go when BUG-057's part goes

# ---- the tests, and what each run must show ----------------------------------------------------------------------
PKG = 'com.zegoggles.smssync.'
A, X, K = PKG + 'mail.transport.RefusedAppendTest', PKG + 'mail.transport.RefusalTextTest', PKG + 'mail.transport.RefusedKindsTest'
W, S, C = PKG + 'service.RefusedBackupResultTest', PKG + 'activity.RefusedBackupScreenTest', PKG + 'service.CancelBeforeUploadTest'
HUNG, WAIT, SHOWN = PKG + 'mail.transport.HungConnectionTest', PKG + 'service.BackupsWaitTest', PKG + 'activity.FinishedRunScreenTest'
LATE, ORDER = PKG + 'service.LateVisibleSmsBackupTest', PKG + 'service.LateVisibleSmsRegressionTest'
A_NO, A_BAD, A_NOGO = 'noAfterTheText_isAFailedUpload', 'badAfterTheText_isAFailedUpload', 'noInsteadOfTheGoAhead_isAFailedUpload'
A_LOGIN, A_TAG = 'refusalThatNamesALogin_isStillAMailException', 'refusalUnderAnotherTag_isAFailedUpload'
A_SAME = 'afterARefusal_theNextUploadUsesTheSameConnection'
A_SEVERAL = 'severalMessagesInOneCall_theSecondRefused_theCallFails'
A_SMS, A_THREE = 'refusedSms_leavesNoTrace_andTheNextBackupTakesIt', 'secondOfThreeSmsRefused_theFirstCounts_theOthersWaitForTheNextBackup'
A_SEARCH, A_MALFORMED = 'searchRefusedAfterTheOk_theUploadFails_andIsRepeated', 'malformedReply_failsTheBackupAtOnce_andLeavesNoTrace'
X1, X2, X3 = 'refusedAppend_isAMessageRefusedException_withTheServersWords', 'replyWithoutWords_hasNoText', 'controlCharactersAndLineBreaks_becomeOneSpace'
X4, X5, X6 = 'longText_isCutTo200_andEndsInAnEllipsis', 'userName_isReplacedInAnyCase_beforeTheTextIsCut', 'otherStatusWord_isARefusalWithoutText'
X7, X8 = 'formatCharactersAndMarkup_arePassedOnAsTheyAre', 'searchRefusedAfterTheOk_isNotARefusal_norIsARefusedSelect'
X9, X10 = 'emptyOrMissingUserName_replacesNothing', 'noCharacterIsCutInHalf'
K1, K2 = 'secondSmsRefused_theOtherKindsAreBackedUp_manual', 'secondSmsRefused_theOtherKindsAreBackedUp_regular'
K3, K4 = 'firstMmsRefused_theCallIsBackedUp_andTheSecondMmsIsNotOffered', 'firstCallRefused_theSmsIsStored_andTheSecondCallIsNotOffered'
K5, K6, K7 = 'everyKindRefused_threeAppends_nothingStored', 'refusalWithoutTheGoAhead_doesTheSame', 'nextBackup_takesTheHeldBackSms_andNothingTwice'
K8A, K8B = 'connectionEndsDuringTheFirstSms_isARetry_andNoOtherKindIsOffered', 'searchRefusedAfterTheOk_isARetry_andNoOtherKindIsOffered'
K8C, K8D = 'replyThatCannotBeRead_failsAtOnce_andNoOtherKindIsOffered', 'folderThatCannotBeOpened_isARetry_andNothingIsOffered'
K8E = 'smsRefused_thenTheConnectionEndsDuringTheFirstMms_isARetry_andNoCallIsOffered'
W1, W2 = 'manualRefusal_failsAtOnce_whateverTheAttempt_newOrKnown', 'quietNewRefusal_retriesAtAttempts0To3'
W3, W4 = 'quietNewRefusal_givesUpAtTheCap_withTheRefusalsData', 'quietKnownRefusal_firstAttempt_failsWithoutRetries'
W5, W6 = 'knownRefusalOfOneKind_doesNotStopTheRetriesOfANewOne', 'refusal_writesAMark_alsoInAManualBackup_andAKindGoneThroughLosesIt'
W7, W8 = 'kindWithoutRows_isGoneThrough_andLosesItsMark_alsoWhenNothingIsBackedUp', 'kindTheLimitLeftOut_keepsItsMark'
W9, W10, W11 = 'resetAndAccountRemoval_forgetTheMarks', 'noMarkKeepsAKindOutOfARun', 'refusalInTheSecondPass_endsAsInTheFirst'
W12, W13 = 'refusalThenALoginError_isAuthFailed', 'refusalThenACancelDuringTheNextKind_endsAsACancellation'
W14, W15 = 'refusalThatArrivesInACancelledRun_isNotNoted', 'manualConnectionError_retriesAsBefore'
W16, W17 = 'manualConnectionErrorAfterARefusal_retriesAsBefore', 'failureData_holdsTheReason_theKindsInOrder_andTheFirstText'
W18, W19 = 'refusedCall_hasNoCalendarEntry_andAStoredOneHas', 'attemptOutcome_isKnownAfterASuccess_ARetry_AndAFailure'
W20 = 'secondPassThatFindsNothing_goesThroughItsKinds_andRemovesTheirMarks'
S1, S2 = 'refusedBackup_showsTheKindAndTheServersWords', 'refusedBackupWithoutWords_saysThatTheServerGaveNoReason'
S3, S4, S5 = 'serversWords_areShownCharacterForCharacter', 'otherFailures_areShownAsBefore', 'realRefusedManualBackup_endsAfterOneAttempt_withTheReason'
C1 = 'cancelledWhileTheFolderIsBeingOpened_neverUploads_andTheNextBackupTakesTheSms'
H_CANCEL = 'cancelledWhileItWaitsForTheServer_endsCancelled_andTheNextBackupIsServed'
H_IN_TIME = 'cancelledDuringAnUploadTheServerConfirmsInTime_theMessageCounts_andIsNotUploadedAgain'
H_SECOND_TRY = 'cancelledInTheSecondAttemptAfterARefusedLogin_theSecondTransportIsClosedToo'
H_SECOND_FAILS = 'secondAttemptFailsWhileTheRunIsNotCancelled_keepsItsMapping_andItsTransportIsClosedOnTheRunsThread'
H_REFUSED = 'afterARefusedBackup_noConnectionOfTheRunIsLeftOpen'
H_TRICKLE = 'serverThatNeverEndsItsAnswer_theUploadFailsAtTheLimit_andTheNextBackupTakesTheSms'
CASES = {
    A: {A_NO, A_BAD, A_NOGO, A_LOGIN, A_TAG, A_SAME, 'severalMessagesInOneCall_theSecondRefused_theCallFails',
        'okWithAppendUid_isStored_withoutASearch', 'okWithoutAppendUid_isStored_andTheMessageIsLookedUp', 'untaggedLinesBeforeTheOk_decideNothing',
        'connectionClosedBeforeTheReply_isAnIoError', A_SMS, A_THREE, A_SEARCH, A_MALFORMED},
    X: {X1, X2, X3, X4, X5, X6, X7, X8, X9, X10},
    K: {K1, K2, K3, K4, K5, K6, K7, K8A, K8B, K8C, K8D, K8E},
    W: {W1, W2, W3, W4, W5, W6, W7, W8, W9, W10, W11, W12, W13, W14, W15, W16, W17, W18, W19, W20},
    S: {S1, S2, S3, S4, S5},
    C: {C1},
    HUNG: 10, WAIT: 30, SHOWN: 9, LATE: 26, ORDER: 3,   # the other classes: the number of their tests
}
# what a failure must hold: the asserting line's own message and a piece of the value that was found ('' = any failure)
PLAIN = ('type of the failure', 'MailException')
NOT_THE_TYPE = 'MailException: <none>'
ONLY_FIRST = '[SMS+0]'
AS_ANY_ERROR = 'Error during backup/restore'
NEVER_ENDS = ('the refused backup has ended within 30000 ms',)
REAL_ROW = "the row after the real worker's refused backup"
ON_MANUAL, ON_REGULAR = 'on the server after the MANUAL backup', 'on the server after the REGULAR backup'
ON_MMS, ON_CALL = 'on the server after a backup whose first MMS was refused', 'on the server after a backup whose first call was refused'
FULL, NO_GO = 'offered to the server when the mailbox is full', 'on the server after a refusal without the go-ahead'
NEXT, THEN_LOST = 'offered to the server by the next backup', 'a backup with a refused SMS whose connection then ended during its first MMS'
LOST, NO_SEARCH = 'a backup whose connection ended during its first SMS', 'a backup whose search after the OK was refused'
UNREADABLE, LOCKED = 'a backup whose reply could not be read', 'a backup whose folder could not be opened'
END_MANUAL, END_REGULAR = 'end of the MANUAL backup', 'end of the REGULAR backup'
END_MMS, END_FULL = 'end of a backup whose first MMS was refused', 'end of the backup when the mailbox is full'
END_NO_GO = 'end of a backup with a refusal without the go-ahead'
MANUAL_NEW, MANUAL_KNOWN = 'end of a refused MANUAL backup at attempt 0, the refusal new', 'end of a refused MANUAL backup at attempt 0, the refusal known'
QUIET_NEW, AT_CAP = 'end of a refused REGULAR backup at attempt 0, the refusal new', 'end of a refused REGULAR backup at attempt 4'
KNOWN_FIRST = 'end of the first attempt of a REGULAR backup whose refusal was known'
KNOWN_SECOND = 'end of the second attempt of a REGULAR backup whose refusal was known'
MIXED = 'end of a REGULAR backup with a known refusal (MMS) and a new one (SMS)'
MARKED, UNMARKED = 'marks after a refused MANUAL backup', 'marks after the backup the server took'
NOTHING, RESET = 'marks after a backup with nothing to back up', 'marks after clearLastSyncData()'
SECOND_NOTHING_LEFT = ('marks after a second pass that found nothing to upload', '[SMS]')
SECOND_REGULAR, SECOND_MANUAL = 'end of a REGULAR backup refused in its second pass', 'end of a MANUAL backup refused in its second pass'
LOGIN, CANCELLED = 'kinds offered when a login is refused after a refusal', 'end of a backup that was cancelled during its MMS, after a refused SMS'
CONNECTION = 'end of a MANUAL backup with a connection error at attempt 0'
BOTH = 'a MANUAL backup with a refused SMS and then a connection error, at attempt 0'
DATA = 'data of a failure with a refused SMS and a refused call'
OUT_QUIET = 'outcome of a REGULAR attempt that asked for a retry after a refusal'
OUT_MANUAL, OUT_LOST = 'outcome of a MANUAL attempt that failed on a refusal', 'outcome of an attempt that asked for a retry after a connection error'
ROW_SMS, ROW_NONE = 'the row after a backup whose SMS was refused', 'the row after a backup whose SMS was refused without a reason'
ROW_TRICKY = 'the row after a refusal whose words hold format characters, markup and a link'
RED_A = {A_NO: PLAIN, A_BAD: PLAIN, A_NOGO: PLAIN, A_LOGIN: PLAIN, A_TAG: PLAIN,
         A_SMS: ('retry; watermark none; 0 recorded',), A_THREE: ('retry; watermark D+0; 1 recorded',)}
RED_X = {X1: ('what the port gives for "NO [OVERQUOTA] Mailbox is full"', NOT_THE_TYPE), X2: ('what the port gives for a reply without words (2 characters)', NOT_THE_TYPE),
         X3: ('what the port gives for a reply with a line feed and a tab', NOT_THE_TYPE), X4: ('what the port gives for a text of 300 characters', NOT_THE_TYPE),
         X5: ('what the port gives for a text with the user name', NOT_THE_TYPE), X6: ('what the port gives for the final reply "FOO bar baz"', NOT_THE_TYPE),
         X7: ('what the port gives for a text with format characters, markup and a link', NOT_THE_TYPE)}
RED_K = {K1: (ON_MANUAL, ONLY_FIRST), K2: (ON_REGULAR, ONLY_FIRST), K3: (ON_MMS, '[]'), K5: (FULL, ONLY_FIRST), K6: (NO_GO, ONLY_FIRST),
         K7: (NEXT, '[SMS+1, SMS+2, MMS+120, CALLLOG+300]'), K8E: (THEN_LOST, 'retry [SMS+0] SMS none')}
WANT = {
    'RED': {A: RED_A, X: RED_X, K: RED_K,
            W: {W1: (MANUAL_NEW, 'retry'), W3: (AT_CAP, 'failure(backoff_cap_exceeded)'), W4: (KNOWN_FIRST, 'retry'), W6: (MARKED, '[]'),
                W7: (NOTHING, '[SMS, MMS, CALLLOG]'), W9: (RESET, '[SMS, MMS, CALLLOG]'), W11: (SECOND_REGULAR, 'failure(auth_error_after_refresh)'),
                W12: (LOGIN, 'retry [SMS]'), W13: (CANCELLED, 'retry'), W16: (BOTH, 'retry [SMS]'), W17: (DATA, 'no failure: retry'),
                W19: (OUT_QUIET, 'backup=false successful=false refused=[] through=[] otherFailure=false'), W20: SECOND_NOTHING_LEFT},
            S: {S1: (ROW_SMS, AS_ANY_ERROR), S2: (ROW_NONE, AS_ANY_ERROR), S3: (ROW_TRICKY, AS_ANY_ERROR), S5: NEVER_ENDS},
            HUNG: {H_REFUSED: ('the refused backup', 'retry; watermark none; 0 recorded')}},
    'FIXED': {A: {}, X: {}, K: {}, W: {}, S: {}, HUNG: {}},
    'FINAL': {A: {}, X: {}, K: {}, W: {}, S: {}, HUNG: {}, C: {}, LATE: {}, ORDER: {}},
    'B57-RED': {C: {C1: ('uploads of a backup that was cancelled while its folder was being opened',)},
                LATE: {'ac19_onlyRowsWithinWAreReturned_oneExtraQuery_noExtraServerCall': ''}, ORDER: {'ac6_inOrderSequence_isTheStartCommitSequence': ''}},
    'M-1': {A: {A_SMS: ('retry; watermark none; 0 recorded',), A_THREE: ('retry; watermark D+0; 1 recorded',)}, X: {}, K: RED_K,
            W: {W1: (MANUAL_NEW, 'retry'), W3: (AT_CAP, 'failure(backoff_cap_exceeded)'), W4: (KNOWN_FIRST, 'retry'), W6: (MARKED, '[]'),
                W11: (SECOND_REGULAR, 'failure(auth_error_after_refresh)'), W12: (LOGIN, 'retry [SMS]'), W13: (CANCELLED, 'retry'),
                W16: (BOTH, 'retry [SMS]'), W17: (DATA, 'no failure: retry'), W19: (OUT_QUIET, 'refused=[] through=[] otherFailure=true')},
            S: {S5: NEVER_ENDS}},
    'M-2': {A: {A_THREE: ('on the server [0, 2]',)}, X: {},
            K: {K1: (ON_MANUAL, '[SMS+0, SMS+2, MMS+120, CALLLOG+300]'), K2: (ON_REGULAR, '[SMS+0, SMS+2, MMS+120, CALLLOG+300]'), K3: (ON_MMS, '[MMS+180, CALLLOG+300]'),
                K4: (ON_CALL, '[SMS+0, CALLLOG+360]'), K6: (NO_GO, '[SMS+0, SMS+2, MMS+120, CALLLOG+300]'), K7: (NEXT, '[SMS+1]')}, W: {}, S: {}},
    'M-3': {A: {A_SMS: ('success, 0 backed up; watermark none',), A_THREE: ('success, 1 backed up; watermark D+0; 1 recorded',)}, X: {},
            K: {K1: (END_MANUAL, 'success'), K2: (END_REGULAR, 'success'), K3: (END_MMS, 'success'), K5: (END_FULL, 'success'), K6: (END_NO_GO, 'success')},
            W: {W1: (MANUAL_NEW, 'success'), W2: (QUIET_NEW, 'success'), W3: (AT_CAP, 'success'), W4: (KNOWN_FIRST, 'success'), W5: (MIXED, 'success'),
                W11: (SECOND_REGULAR, 'success'), W13: (CANCELLED, 'success'), W17: (DATA, 'no failure: success')},
            S: {S5: (REAL_ROW, 'FINISHED_BACKUP')}},
    'M-4': {A: {A_SEARCH: ('failure; watermark none; 0 recorded; on the server [0]',)}, X: {},
            K: {K8A: (LOST, 'failure(message_refused) [SMS+0, MMS+120]'), K8B: (NO_SEARCH, 'failure(message_refused) [SMS+0, MMS+120]'),
                K8D: (LOCKED, 'failure(message_refused) 0 APPEND'), K8E: (THEN_LOST, 'failure(message_refused) [SMS+0, MMS+120, CALLLOG+300]')},
            W: {W15: (CONNECTION, 'failure(message_refused)'), W16: (BOTH, 'failure(message_refused) [SMS, MMS, CALLLOG]'), W19: (OUT_LOST, 'refused=[MMS]')}, S: {}},
    'M-5': {A: {A_SEARCH: ('failure; watermark none; 0 recorded; on the server [0]',)},
            X: {X8: ('what the port gives when the search after the OK is refused', 'MessageRefusedException')},
            K: {K8B: (NO_SEARCH, 'failure(message_refused) [SMS+0, MMS+120]'), K8D: (LOCKED, 'failure(message_refused) 0 APPEND')}, W: {}, S: {}},
    'M-6': {A: {A_THREE: ('failure; watermark D+0; 2 recorded',)}, X: {},
            K: {K1: ('what the MANUAL backup left', '2 recorded'), K2: ('what the REGULAR backup left', '2 recorded'),
                K6: ('what a backup with a refusal without the go-ahead left', '2 recorded'), K7: (NEXT, '[SMS+1]')}, W: {}, S: {}},
    'M-7': {A: {}, X: {}, K: {}, W: {W4: (KNOWN_FIRST, 'retry')}, S: {}},
    'M-8': {A: {}, X: {}, K: {}, W: {W5: (MIXED, 'failure(message_refused)')}, S: {}},
    'M-9': {A: {A_SMS: ('success, 0 backed up; watermark none',), A_THREE: ('success, 0 backed up; watermark D+0; 1 recorded',)}, X: {}, K: {K7: (NEXT, '[]')},
            W: {W1: (MANUAL_KNOWN, 'success'), W4: (KNOWN_FIRST, 'success'), W6: (UNMARKED, '[SMS]'), W7: ('end of a backup with nothing to back up', 'failure('),
                W10: ('end of a backup whose kinds were all marked', 'failure('), W16: ('a MANUAL backup with a refused SMS and then a connection error, at attempt 4', '[MMS]'),
                W18: ('calendar entries of a stored call',), W19: (OUT_LOST, 'successful=true'), W20: SECOND_NOTHING_LEFT}, S: {}},
    'M-10': {A: {}, X: {X2: ('what the port gives for a reply without words (7 characters)',), X3: ('what the port gives for a reply with a line feed and a tab',),
                        X4: ('what the port gives for a text of 300 characters',), X5: ('what the port gives for a text with the user name', 'USER and User')}, K: {}, W: {}, S: {}},
    'M-11': {A: {}, X: {X5: ('what the port gives for a text with the user name across the limit', 'us\u2026')}, K: {}, W: {}, S: {}},
    'M-12': {A: {}, X: {}, K: {}, W: {}, S: {S1: (ROW_SMS, 'ERROR: Error, Mailbox is full'), S3: '', S5: (REAL_ROW, 'ERROR: Error, Mailbox is full')}},
    'M-13': {A: {}, X: {}, K: {}, W: {}, S: {S1: (ROW_SMS, AS_ANY_ERROR), S2: (ROW_NONE, AS_ANY_ERROR), S3: (ROW_TRICKY, AS_ANY_ERROR), S5: (REAL_ROW, AS_ANY_ERROR)}},
    'M-14': {A: {A_SAME: ("words the server has read as commands and that are none of IMAP's",)}, X: {}, K: {}, W: {}, S: {}},
    'M-15': {A: {A_SMS: ('retry; watermark none; 0 recorded',), A_THREE: ('retry; watermark D+0; 1 recorded',)}, X: {},
             K: {K1: (END_MANUAL, 'retry'), K3: (END_MMS, 'retry'), K5: (END_FULL, 'retry'), K6: (END_NO_GO, 'retry')},
             W: {W1: (MANUAL_NEW, 'retry'), W11: (SECOND_MANUAL, 'retry'), W17: (DATA, 'no failure: retry')}, S: {S5: NEVER_ENDS}},
    'M-16': {A: {}, X: {}, K: {K1: (ON_MANUAL, ONLY_FIRST), K3: (ON_MMS, '[]'), K5: (FULL, ONLY_FIRST), K6: (NO_GO, ONLY_FIRST),
                               K7: (NEXT, '[SMS+1, SMS+2, MMS+120, CALLLOG+300]'), K8E: (THEN_LOST, 'failure(message_refused) [SMS+0] SMS none')},
             W: {W12: (LOGIN, 'failure(message_refused) [SMS]'), W13: (CANCELLED, 'failure(message_refused)'), W16: (BOTH, 'failure(message_refused) [SMS]'),
                 W17: (DATA, 'refused_kinds=SMS; refused_text'), W19: (OUT_MANUAL, 'through=[] otherFailure=true')},
             S: {S5: (REAL_ROW, 'message (SMS)')}},
    'M-17': {A: {}, X: {}, K: {K2: (END_REGULAR, 'failure(message_refused)')},
             W: {W2: (QUIET_NEW, 'failure(message_refused)'), W4: (KNOWN_SECOND, 'failure(message_refused)'), W5: (MIXED, 'failure(message_refused)'),
                 W11: (SECOND_REGULAR, 'failure(message_refused)')}, S: {}},
    'M-18': {A: {A_SEARCH: ('failure; watermark none; 0 recorded; on the server [0]',)}, X: {},
             K: {K8A: (LOST, 'failure(manual_ends_at_once)'), K8B: (NO_SEARCH, 'failure(manual_ends_at_once)'), K8D: (LOCKED, 'failure(manual_ends_at_once)'),
                 K8E: (THEN_LOST, 'failure(manual_ends_at_once)')},
             W: {W15: (CONNECTION, 'failure(manual_ends_at_once)'), W16: (BOTH, 'failure(manual_ends_at_once)')}, S: {}},
    'M-19': {A: {}, X: {}, K: {K1: ('what the MANUAL backup left', 'marked []'), K3: ('what a backup left whose first MMS was refused', 'marked []'),
                               K5: ('what the backup left when the mailbox is full', 'marked []'), K6: ('what a backup with a refusal without the go-ahead left', 'marked []'),
                               K8E: (THEN_LOST, 'marked []')},
             W: {W6: (MARKED, '[]'), W13: ('marks the cancelled backup left', '[]')}, S: {}},
    'M-20': {A: {}, X: {}, K: {K7: ('what the next backup left', 'marked [SMS]')}, W: {W6: (UNMARKED, '[SMS]'), W7: (NOTHING, '[SMS, MMS, CALLLOG]'), W20: SECOND_NOTHING_LEFT}, S: {}},
    'M-21': {A: {}, X: {}, K: {K8E: (THEN_LOST, 'failure(message_refused) [SMS+0, MMS+120] SMS none')},
             W: {W12: (LOGIN, 'failure(message_refused) [SMS, MMS]'), W16: (BOTH, 'failure(message_refused) [SMS, MMS]')}, S: {}},
    'M-22': {A: {}, X: {}, K: {K8E: (THEN_LOST, 'failure(message_refused) [SMS+0, MMS+120, CALLLOG+300]')}, W: {W16: (BOTH, 'failure(message_refused) [SMS, MMS, CALLLOG]')}, S: {}},
    'M-23': {A: {}, X: {}, K: {}, W: {W11: (SECOND_REGULAR, 'failure(auth_error_after_refresh)')}, S: {}},
    'M-24': {A: {}, X: {}, K: {}, W: {W17: (DATA, 'refused_text=Calls are closed')}, S: {}},
    'M-25': {A: {}, X: {}, K: {}, W: {W9: (RESET, '[SMS, MMS, CALLLOG]')}, S: {}},
    'M-26': {A: {}, X: {}, K: {}, W: {W8: ('marks after a backup that did not query the MMS', '[]'),
                                     W19: ('outcome of a successful attempt whose limit left two kinds unqueried', 'through=[SMS, MMS, CALLLOG]')}, S: {}},
    'M-27': {A: {A_MALFORMED: ('success, 0 backed up; watermark none',)}, X: {}, K: {K8C: (UNREADABLE, 'success [SMS+0, MMS+120]')},
             W: {W19: ('end of an attempt with an unchecked exception', 'success')}, S: {}},
    'M-28': {A: {}, X: {}, K: {}, W: {W13: (CANCELLED, 'failure(message_refused)')}, S: {}},
    'M-29': {A: {}, X: {}, K: {}, W: {W18: ('calendar entries of a refused call',)}, S: {}},
    'M-30': {A: {}, X: {X9: ('the text with an empty user name',)}, K: {}, W: {}, S: {}},
    'M-31': {A: {}, X: {}, K: {}, W: {}, S: {S4: ('the row after a failed backup with the reason of 20 characters', 'The mail server refused a message')},
             SHOWN: {'failedBackup_isStillAnError': ('The mail server refused a message',)}},
    'M-32': {A: {}, X: {}, K: {}, W: {W17: (DATA, 'refused_kinds=SMS; refused_text')}, S: {S5: (REAL_ROW, 'message (SMS)')}},
    'M-33': {A: RED_A, X: RED_X, K: RED_K, W: {}, S: {}},
    'M-34': {A: {}, X: {}, K: {}, W: {W14: ('marks after a refusal in a cancelled run', '[SMS]')}, S: {}},
    'M-35': {A: {}, X: {X10: ('length, last character and the one before it, of 300 units cut after an even number', '200 true false')}, K: {}, W: {}, S: {}},
    'M-36': {A: {}, X: {}, K: {K1: ('counts the MANUAL backup published', '2 of 5 MMS'), K2: ('counts the REGULAR backup published', '2 of 5 MMS')}, W: {}, S: {}},
    'MB-1': {C: {C1: ('uploads of a backup that was cancelled while its folder was being opened',)}, LATE: {}, ORDER: {}},
    'R-51-5': {A: {A_SMS: ('failure; watermark D+0; 1 recorded',), A_THREE: ('failure; watermark D+1; 2 recorded',), A_SEARCH: '', A_MALFORMED: ''},
               HUNG: {H_CANCEL: ('what the cancelled backup left', 'watermark D+0; 1 recorded'), H_REFUSED: ('the refused backup', 'failure; watermark D+0; 1 recorded'),
                      H_TRICKLE: ('the backup against the server that never ends its answer', 'retry; watermark D+0; 1 recorded')}},
    'R-49-3': {HUNG: {H_CANCEL: ('end of the cancelled backup', 'retry')}},
    'R-49-4': {HUNG: {H_SECOND_TRY: ('end of the backup that was cancelled in its second attempt', 'failure(auth_error_after_refresh)')}},
    'R-49-5': {HUNG: {H_SECOND_TRY: ('what ended the upload of the second transport', "the fixture's own limit"),
                      H_SECOND_FAILS: ('closes of the second transport', 'closed 0 time(s)')}},
    'R-86-13': {WAIT: {'refusedLogin_theRunDoesNotWaitForItself_andGivesTheTurnBack': '', 'refusedLogin_theSecondAttemptIsInsideTheTurn': ''},
                HUNG: {H_SECOND_TRY: ('fixture: the upload of the second transport was not reached',),
                       H_SECOND_FAILS: ('end of the backup whose second attempt failed', 'no result')}},
    'R-49-14': {HUNG: {H_IN_TIME: ('what the backup left that was cancelled during its upload', 'watermark none; 0 recorded')}},
    'R-49-16': {HUNG: {H_IN_TIME: ('closes after a work that ended inside the grace', '1 by the closing thread')}},
}
# ---- Amendment A2 (ruling 226): the tests whose result in a run is not determined; each may fail or pass ---------
# Under M-14 the library writes a refused message's text to the connection, in four writes: the header lines, the
# empty line, the body, the line end. The scripted server reads the lines as commands, ends that connection's thread
# at the empty line (an unchecked exception) and closes the socket. A write of the library that comes after that can
# end as an I/O error; the upload then fails as a plain MailException and not as a refusal. That can meet every
# upload that a tagged reply other than OK refuses, the first one of a test too. An upload that follows on the same
# folder finds its connection closed, and the library opens another. Which thread is first is a matter of timing:
# the plan does not say what such a test does, and the judge takes both. The value is the reason it prints.
ONE, AGAIN_ON_ONE = 'one refused upload', ' refused uploads on one folder, each after the other'
MAY = {
    'M-14': {
        A: {A_NO: ONE, A_BAD: ONE, A_NOGO: ONE, A_LOGIN: ONE, A_TAG: ONE, A_SEVERAL: ONE, A_SMS: ONE, A_THREE: ONE},
        X: {X1: ONE, X2: 'four' + AGAIN_ON_ONE, X3: 'two' + AGAIN_ON_ONE, X4: ONE, X5: 'two' + AGAIN_ON_ONE, X6: ONE, X7: ONE},
        K: {K1: ONE, K2: ONE, K3: ONE, K4: ONE, K5: 'three refused uploads, one of each kind, each on its own folder', K6: ONE, K7: ONE, K8E: ONE},
    },
}
# what the judge counts in the error stream of a class of such a run: the sign that a server thread has ended so
SIGN = {'M-14': 'IndexOutOfBoundsException'}
# the files whose missed lines 'cover' lists: (package in the report, source file)
SVC, MT = 'com/zegoggles/smssync/service', 'com/zegoggles/smssync/mail/transport'
COVERED = [(SVC, BW), (SVC, RETRY), (SVC, CURSORS), (MT, ADAPTER), (MT, REFUSED_EX), (MT, SERVER),
           ('com/zegoggles/smssync/service/exception', SCREEN_EX), ('com/zegoggles/smssync/preferences', DTP),
           ('com/zegoggles/smssync/activity', MVM), ('com/zegoggles/smssync/activity', STATUS)]

# lines of package activity that are covered or not by timing (BUG-045's thirty, by their text at the start commit)
TIMING = [
    ('MainViewModel.kt', '?: return null'),
    ('MainViewModel.kt', 'else -> null'),
    ('MainViewModel.kt', 'BackupWorker.STATE_LOGIN    -> SmsSyncState.LOGIN'),
    ('MainViewModel.kt', 'BackupWorker.STATE_CALC     -> SmsSyncState.CALC'),
    ('MainViewModel.kt', 'val progressState = workInfo.progress.getString(RestoreWorker.PROGRESS_KEY_STATE)'),
    ('MainViewModel.kt', '?: return null'),
    ('MainViewModel.kt', 'val smsSyncState = mapRestoreProgressState(progressState) ?: return null'),
    ('MainViewModel.kt', 'val currentItem = workInfo.progress.getInt(RestoreWorker.PROGRESS_KEY_CURRENT_ITEM, 0)'),
    ('MainViewModel.kt', 'val itemsToRestore = workInfo.progress.getInt(RestoreWorker.PROGRESS_KEY_ITEMS_TO_RESTORE, 0)'),
    ('MainViewModel.kt', 'val restoredCount = workInfo.progress.getInt(RestoreWorker.PROGRESS_KEY_RESTORED_COUNT, 0)'),
    ('MainViewModel.kt', 'RestoreState(smsSyncState, currentItem, itemsToRestore, restoredCount, 0, null, null)'),
    ('MainViewModel.kt', 'else -> null'),
    ('MainViewModel.kt', 'return when (progressState) {'),
    ('MainViewModel.kt', 'RestoreWorker.STATE_LOGIN    -> SmsSyncState.LOGIN'),
    ('MainViewModel.kt', 'RestoreWorker.STATE_CALC     -> SmsSyncState.CALC'),
    ('MainViewModel.kt', 'RestoreWorker.STATE_RESTORE  -> SmsSyncState.RESTORE'),
    ('StatusPreference.java', 'backupButton.setEnabled(false);'),
    ('StatusPreference.java', 'restoreButton.setText(R.string.ui_restore_button_label_restoring);'),
    ('StatusPreference.java', 'statusLabel.setText(R.string.status_restore);'),
    ('StatusPreference.java', 'syncDetailsLabel.setText(newState.getNotificationLabel(getContext().getResources()));'),
    ('StatusPreference.java', 'progressBar.setIndeterminate(false);'),
    ('StatusPreference.java', 'progressBar.setProgress(newState.currentRestoredCount);'),
    ('StatusPreference.java', 'progressBar.setMax(newState.itemsToRestore);'),
    ('StatusPreference.java', 'break;'),
    ('StatusPreference.java', 'statusLabel.setText(R.string.status_working);'),
    ('StatusPreference.java', 'syncDetailsLabel.setText(R.string.status_calc_details);'),
    ('StatusPreference.java', 'progressBar.setIndeterminate(true);'),
    ('StatusPreference.java', '}'),
    ('StatusPreference.java', 'calc();'),
    ('StatusPreference.java', 'break;'),
]
EXPECTED_MISSED = {f'MISSED {f} | {t}' for f, t in TIMING}   # no other line may be missed that was covered at the start


def read(path):
    with open(path, 'rb') as f:
        return f.read()


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'wb') as f:
        f.write(data)


def blob(data):
    data = data.replace(b'\r\n', b'\n')
    return hashlib.sha1(b'blob %d\0' % len(data) + data).hexdigest()


def must(wanted):
    bad = 0
    for path, want in wanted.items():
        found = blob(read(path)) if os.path.exists(path) else 'absent'
        bad += found != want
        print('ok ' if found == want else 'BAD', found, path if path.startswith(('app/', 'k9mail-vendored/')) else os.path.basename(path))
    if bad:
        sys.exit(1)


def swap(edits):
    """All old texts are looked for before anything is written."""
    texts, crlf = {}, {}
    for path, old, new in edits:
        if path not in texts:
            data = read(path)
            crlf[path] = b'\r\n' in data
            texts[path] = data.decode('utf-8').replace('\r\n', '\n')
        if texts[path].count(old) != 1:
            sys.exit(f'BAD old text found {texts[path].count(old)} times in {path}, nothing written:\n{old}')
        texts[path] = texts[path].replace(old, new)
    for path, text in texts.items():
        write(path, (text.replace('\n', '\r\n') if crlf[path] else text).encode('utf-8'))


def from_plan(plan, files):
    """Writes the files of section 5 from the plan's text; a file that exists keeps the line ends it has."""
    text = read(plan).decode('utf-8').replace('\r\n', '\n')
    for path in files:
        found = re.search(r'^#### F-\d+ \x60' + re.escape(path) + r'\x60\n.*?^\x60{3}(?:kotlin|java)\n(.*?)^\x60{3}$', text, re.S | re.M)
        if not found:
            sys.exit('BAD not in the plan: ' + path)
        body = found.group(1)
        if os.path.exists(path) and b'\r\n' in read(path):
            body = body.replace('\n', '\r\n')
        write(path, body.encode('utf-8'))


def judge(run, results, log):
    """A test of the run's set must fail with the set's texts; a test of its may-fail set (MAY, Amendment A2) may
    fail or pass; every other test must pass. A failure outside both sets, or a pass inside the first, does not match."""
    bad, cases, expected, open_cases, open_failed = 0, 0, 0, 0, 0
    for cls, want in WANT[run].items():
        may = MAY.get(run, {}).get(cls, {})
        if set(want) & set(may):
            sys.exit('BAD a test stands in both sets of ' + run)
        files = glob.glob(os.path.join(results, f'TEST-{cls}.xml'))
        suite = ET.parse(files[0]).getroot() if files else ET.Element('none')
        seen = set()
        for case in suite.iter('testcase'):
            name = case.get('name')
            seen.add(name)
            fault = case.find('failure') if case.find('failure') is not None else case.find('error')
            text = '' if fault is None else ((fault.get('message') or '') + '\n' + (fault.text or '')).split('\n\tat ')[0]
            texts = want.get(name)
            texts = (texts,) if isinstance(texts, str) else texts
            if name in may:
                good = case.find('skipped') is None
                open_failed += fault is not None
                print('may' if good else 'BAD', 'passed' if fault is None else 'failed', case.get('time') + ' s', name, '| not determined under this fault:', may[name])
            else:
                good = (fault is None and case.find('skipped') is None) if texts is None else fault is not None and all(t in text for t in texts)
                print('ok ' if good else 'BAD', 'passed' if fault is None else 'failed', case.get('time') + ' s', name)
            bad += not good
            if fault is not None:
                print('      ' + '\n      '.join(text.strip().splitlines()[:6]))
        known = CASES[cls]
        if (seen != known) if isinstance(known, set) else (len(seen) != known) or not (set(want) | set(may)) <= seen:
            bad += 1
            print(f'BAD cases of {cls}: {len(seen)} seen;', sorted(seen ^ known) if isinstance(known, set) else f'{known} expected, or an expected one is missing')
        cases, expected, open_cases = cases + len(seen), expected + len(want), open_cases + len(may)
        print(f"class {cls.split('.')[-1]} time {suite.get('time')} s")
        if run in SIGN:
            print(f"class {cls.split('.')[-1]} error stream: {(suite.findtext('system-err') or '').count(SIGN[run])} times {SIGN[run]}")
    end = [x for x in read(log).decode('utf-8', 'replace').splitlines() if x.startswith('exit=')]
    if len(end) != 1 or (end[0] == 'exit=0') != (expected + open_failed == 0):
        bad += 1
        print('BAD Gradle ended with', end or 'no exit line')
    open_text = f' may-fail={open_cases} of-them-failed={open_failed}' if run in MAY else ''
    print(f'RESULT run={run} cases={cases} expected-failures={expected}{open_text}', 'matches' if not bad else 'DOES NOT MATCH')
    sys.exit(1 if bad else 0)


def totals(results):
    sums, lines = [0, 0, 0, 0], []
    for path in sorted(glob.glob(os.path.join(results, 'TEST-*.xml'))):
        suite = ET.parse(path).getroot()
        counts = [int(suite.get(k, 0)) for k in ('tests', 'failures', 'errors', 'skipped')]
        sums = [a + b for a, b in zip(sums, counts)]
        lines.append(f"  {suite.get('name')} tests={counts[0]} failures={counts[1]} errors={counts[2]} skipped={counts[3]} {suite.get('time')} s")
    print(f'files={len(lines)} tests={sums[0]} failures={sums[1]} errors={sums[2]} skipped={sums[3]}', *lines, sep='\n')
    sys.exit(0 if lines else 1)


def cover(report):
    """The gate's report has the class filter applied. For each package of a changed file: its LINE counter. For each
    changed file: its lines in the report, and each missed line with its text (not its number, which moves)."""
    packages = {p.get('name'): p for p in ET.parse(report).getroot().iter('package')}
    for package in sorted({p for p, _ in COVERED}):
        counter = [c for c in packages[package].findall('counter') if c.get('type') == 'LINE'] if package in packages else []
        if counter:
            covered, missed = int(counter[0].get('covered')), int(counter[0].get('missed'))
            print(f"PACKAGE {package.replace('/', '.')} covered={covered} of {covered + missed}")
    for package, path in COVERED:
        name = os.path.basename(path)
        source = [s for s in packages[package].iter('sourcefile') if s.get('name') == name] if package in packages else []
        if not source:
            print(f'FILE {name} not in the report')
            continue
        text = read(path).decode('utf-8').replace('\r\n', '\n').split('\n')
        lines = list(source[0].iter('line'))
        missed = [text[int(x.get('nr')) - 1].strip() for x in lines if x.get('ci') == '0']
        print(f'FILE {name} lines={len(lines)} missed={len(missed)}')
        for m in missed:
            print(f'MISSED {name} | {m}')


def newmissed(before, after):
    def missed(path):
        found = {}
        for line in read(path).decode('utf-8').replace('\r\n', '\n').split('\n'):
            if line.startswith('MISSED '):
                found[line] = found.get(line, 0) + 1
        return found
    old, new = missed(before), missed(after)
    more = [(line, n - old.get(line, 0)) for line, n in sorted(new.items()) if n > old.get(line, 0)]
    for line, n in more:
        print(f'NEW x{n} {line}', '(expected: timing)' if line in EXPECTED_MISSED else '')
    unexpected = [line for line, n in more if line not in EXPECTED_MISSED]
    print('RESULT newmissed', 'none beyond the expected' if not unexpected else f'{len(unexpected)} texts beyond the expected: NOT OK')
    sys.exit(1 if unexpected else 0)


def main():
    cmd = sys.argv[1]
    end = BLOBS['final' if PART_B57 else 'fixed']
    injected = INJECTED['with' if PART_B57 else 'without']
    if cmd == 'judge':
        judge(sys.argv[2], sys.argv[3], sys.argv[4])
    elif cmd == 'totals':
        totals(sys.argv[2])
    elif cmd == 'cover':
        cover(sys.argv[2])
    elif cmd == 'newmissed':
        newmissed(sys.argv[2], sys.argv[3])
    elif cmd == 'classes':
        print(' '.join('--tests ' + cls for cls in WANT[sys.argv[2]]))
    elif cmd == 'state':
        must(BLOBS[sys.argv[2]])
    elif cmd == 'tests':
        must(BLOBS['start'])
        from_plan(sys.argv[2], [TEXT_TEST, KINDS_TEST, RESULT_TEST, SCREEN_TEST])
        swap(S_EDITS + R_EDITS + H_EDITS)
        must(BLOBS['tests'])
    elif cmd == 'stub':
        must(BLOBS['tests'])
        from_plan(sys.argv[2], [REFUSED_EX, SCREEN_EX, NEG])
        swap(N_EDITS)
        must(BLOBS['stub'])
    elif cmd == 'fix':
        must(BLOBS['stub'])
        swap(U_EDITS)
        must(BLOBS['fixed'])
    elif cmd == 'b57tests' and PART_B57:
        must(BLOBS['fixed'])
        from_plan(sys.argv[2], [CANCEL_TEST])
        swap(BT_EDITS)
        must(BLOBS['b57tests'])
    elif cmd == 'b57fix' and PART_B57:
        must(BLOBS['b57tests'])
        swap(B_EDITS)
        must(BLOBS['final'])
    else:
        mains = [path for path in end if path.startswith(('app/src/main/', 'k9mail-vendored/')) and end[path] != 'absent'] + [PARSER, WC]
        copies = {path: os.path.join(sys.argv[2], 'end-' + os.path.basename(path)) for path in mains}
        whole = {**end, PARSER: PARSER_BLOB, WC: WC_BLOB}
        saved = {copies[path]: whole[path] for path in copies}
        if cmd == 'pristine':
            must(whole)
            for path, copy in copies.items():
                write(copy, read(path))
            must(saved)
        elif cmd == 'inject':
            if sys.argv[3] in B57_ONLY and not PART_B57:
                sys.exit("BAD this run belongs to BUG-057's part, which is not built")
            must(whole)
            must(saved)
            faults = INJ[sys.argv[3]]
            swap(faults)
            changed = sorted({path for path, _, _ in faults})
            must({**whole, **dict(zip(changed, injected[sys.argv[3]]))})
            print('APPLIED', sys.argv[3])
        elif cmd == 'restore':
            must(saved)
            for path, copy in copies.items():
                if read(path) != read(copy):
                    write(path, read(copy))
            must(whole)
            print('RESTORED')
        else:
            sys.exit('unknown command')


main()
```

## 6. Tests

All labels are **derived** by reading, not run (section 13). "Red" = fails on the state `stub` (the tests, and the version of the production code that does nothing: section 7, I1) with the message given; "guard" = passes there and at the end. **Every asserting line of a new test has a message of its own** (`assertWithMessage`); the tool asks for that message and for a piece of the value that was found, never for how Truth sets a line.

**The version that does nothing** (the story's term "Red", last sentence). The new tests name types and functions that do not exist at `START`: `MessageRefusedException`, `BackupWorker.KEY_REFUSED_KINDS`, `KEY_REFUSED_TEXT`, `REASON_MESSAGE_REFUSED`, `BackupWorker.attempt`, `DataTypePreferences.getRefused()`, `markRefused`, `clearRefused`. The edits N and the files F-1 to F-3 add them, and the two strings, and nothing calls them: no behaviour changes (the adapter still throws the plain `MailException`, the worker's loop is untouched, `clearLastSyncData()` does not know the marks, the screen reads no reason). Three of the new types are complete there because they are one piece: the filter (F-1), the marks' three functions, and `BackupAttempt`. That is why X9 and X10, which call the filter directly, are guards.

### RefusalTextTest (X; F-4) — the port, the library and the scripted server; AC-5, P-1

| | Test | Label | First failing line at `stub`: its message; the value found |
|---|------|-------|-------------------------------------------------------------|
| X1 | `refusedAppend_isAMessageRefusedException_withTheServersWords` | red | what the port gives for "NO [OVERQUOTA] Mailbox is full"; `MailException: <none>` |
| X2 | `replyWithoutWords_hasNoText` | red | … for a reply without words (2 characters); the same |
| X3 | `controlCharactersAndLineBreaks_becomeOneSpace` | red | … for a reply with a line feed and a tab; the same |
| X4 | `longText_isCutTo200_andEndsInAnEllipsis` | red | … for a text of 300 characters; the same |
| X5 | `userName_isReplacedInAnyCase_beforeTheTextIsCut` | red | … for a text with the user name; the same |
| X6 | `otherStatusWord_isARefusalWithoutText` | red | … for the final reply "FOO bar baz"; the same |
| X7 | `formatCharactersAndMarkup_arePassedOnAsTheyAre` | red | … for a text with format characters, markup and a link; the same |
| X8 | `searchRefusedAfterTheOk_isNotARefusal_norIsARefusedSelect` | guard | fails under M-5 |
| X9 | `emptyOrMissingUserName_replacesNothing` | guard | fails under M-30 |
| X10 | `noCharacterIsCutInHalf` | guard | fails under M-35 (A1). The test is there because the server's bytes cannot hold a surrogate today (one character for each byte) and can after the move to another mail library. Its name stays; what it shows is that no surrogate pair is split |

### RefusedKindsTest (K; F-5) — the real worker, adapter, library and sockets; AC-1 to AC-3, AC-4 (e), (g), (h)

| | Test | Label | First failing line at `stub`; the value found |
|---|------|-------|-----------------------------------------------|
| K1 | `secondSmsRefused_theOtherKindsAreBackedUp_manual` (AC-1 (a), AC-2) | red | on the server after the MANUAL backup; `[SMS+0]`. **Its last line (A1) is AC-2's count:** "counts the MANUAL backup published" is `[1 of 5 SMS, 2 of 3 MMS, 3 of 3 CALLLOG]`: of five rows two SMS wait from the refusal on. It fails under M-36 |
| K2 | `secondSmsRefused_theOtherKindsAreBackedUp_regular` | red | on the server after the REGULAR backup; `[SMS+0]`. The same last line |
| K3 | `firstMmsRefused_theCallIsBackedUp_andTheSecondMmsIsNotOffered` (AC-1 (b)) | red | on the server after a backup whose first MMS was refused; `[]` |
| K4 | `firstCallRefused_theSmsIsStored_andTheSecondCallIsNotOffered` (AC-1 (c)) | guard | fails under M-2. It asserts what is stored, offered and recorded, not the end of the run |
| K5 | `everyKindRefused_threeAppends_nothingStored` (AC-1 (d)) | red | offered to the server when the mailbox is full; `[SMS+0]` |
| K6 | `refusalWithoutTheGoAhead_doesTheSame` (AC-1 (e)) | red | on the server after a refusal without the go-ahead; `[SMS+0]` |
| K7 | `nextBackup_takesTheHeldBackSms_andNothingTwice` (AC-4 (e), (g)) | red | offered to the server by the next backup; `[SMS+1, SMS+2, MMS+120, CALLLOG+300]` |
| K8a | `connectionEndsDuringTheFirstSms_isARetry_andNoOtherKindIsOffered` (AC-3, row 1; AC-4 (h)) | guard | fails under M-4, M-18 |
| K8b | `searchRefusedAfterTheOk_isARetry_andNoOtherKindIsOffered` (row 2) | guard | fails under M-4, M-5, M-18. A new test: the existing one of that name in `RefusedAppendTest` is not edited (AC-10), so the MMS is added here |
| K8c | `replyThatCannotBeRead_failsAtOnce_andNoOtherKindIsOffered` (row 3) | guard | fails under M-27 |
| K8d | `folderThatCannotBeOpened_isARetry_andNothingIsOffered` (row 4) | guard | fails under M-4, M-5, M-18 |
| K8e | `smsRefused_thenTheConnectionEndsDuringTheFirstMms_isARetry_andNoCallIsOffered` (row 5; AC-4 (h)) | red | a backup with a refused SMS whose connection then ended during its first MMS; `retry [SMS+0] SMS none` |

### RefusedBackupResultTest (W; F-6) — the real worker over a transport double that refuses by kind; AC-3 rows 6 and 7, AC-4, AC-6, IC-5

| | Test | Label | First failing line at `stub`; the value found |
|---|------|-------|-----------------------------------------------|
| W1 | `manualRefusal_failsAtOnce_whateverTheAttempt_newOrKnown` (AC-4 (a)) | red | end of a refused MANUAL backup at attempt 0, the refusal new; `retry` |
| W2 | `quietNewRefusal_retriesAtAttempts0To3` (AC-4 (b); **WA-3**) | guard | fails under M-3, M-17 |
| W3 | `quietNewRefusal_givesUpAtTheCap_withTheRefusalsData` (AC-4 (b2)) | red | end of a refused REGULAR backup at attempt 4; `failure(backoff_cap_exceeded)` |
| W4 | `quietKnownRefusal_firstAttempt_failsWithoutRetries` (AC-4 (c); **WA-4**) | red | end of the first attempt of a REGULAR backup whose refusal was known; `retry` |
| W5 | `knownRefusalOfOneKind_doesNotStopTheRetriesOfANewOne` (AC-4 (b)) | guard | fails under M-3, M-8, M-17 |
| W6 | `refusal_writesAMark_alsoInAManualBackup_andAKindGoneThroughLosesIt` (AC-4 (d)) | red | marks after a refused MANUAL backup; `[]` |
| W7 | `kindWithoutRows_isGoneThrough_andLosesItsMark_alsoWhenNothingIsBackedUp` | red | marks after a backup with nothing to back up; `[SMS, MMS, CALLLOG]` |
| W20 | `secondPassThatFindsNothing_goesThroughItsKinds_andRemovesTheirMarks` | red | marks after a second pass that found nothing to upload; `[SMS]` |
| W8 | `kindTheLimitLeftOut_keepsItsMark` | guard | fails under M-26 |
| W9 | `resetAndAccountRemoval_forgetTheMarks` | red | marks after clearLastSyncData(); `[SMS, MMS, CALLLOG]` |
| W10 | `noMarkKeepsAKindOutOfARun` (AC-4 (g)) | guard | fails under M-9 |
| W11 | `refusalInTheSecondPass_endsAsInTheFirst` (AC-4 (f)) | red | end of a REGULAR backup refused in its second pass; `failure(auth_error_after_refresh)` |
| W12 | `refusalThenALoginError_isAuthFailed` (AC-3, row 6) | red | kinds offered when a login is refused after a refusal; `retry [SMS]` |
| W13 | `refusalThenACancelDuringTheNextKind_endsAsACancellation` (AC-3, row 7) | red | end of a backup that was cancelled during its MMS, after a refused SMS; `retry` |
| W14 | `refusalThatArrivesInACancelledRun_isNotNoted` (ruling 221 (2)) | guard | at `stub` the same run ends as a cancellation through `BW:326`. Fails under M-34 (A1) |
| W15 | `manualConnectionError_retriesAsBefore` (AC-4 (h)) | guard | fails under M-4, M-18 |
| W16 | `manualConnectionErrorAfterARefusal_retriesAsBefore` (AC-4 (h); **WA-5**) | red | a MANUAL backup with a refused SMS and then a connection error, at attempt 0; `retry [SMS]` |
| W17 | `failureData_holdsTheReason_theKindsInOrder_andTheFirstText` (AC-6) | red | data of a failure with a refused SMS and a refused call; `no failure: retry` |
| W18 | `refusedCall_hasNoCalendarEntry_andAStoredOneHas` (AC-2) | guard | fails under M-29 |
| W19 | `attemptOutcome_isKnownAfterASuccess_ARetry_AndAFailure` (IC-5) | red | outcome of a REGULAR attempt that asked for a retry after a refusal; `backup=false successful=false refused=[] through=[] otherFailure=false` |

The row "cancelled during the first MMS" (W13) uses a double, so the grace does not decide anything in it: the double's upload cancels the run and then returns, the worker records it, and the run ends at `endRefused`'s check. The thread that would close the transport finds the work ended and closes nothing (BUG-049's addendum names the two ways to write this row; this is the first). The run comes as far as `endRefused` in a cancelled job because the test library's progress updater answers at once; under the real WorkManager the publication of the progress would itself end the run one step earlier, as a cancellation too (the plan review's O-2 and the depth check, read in the class files).

### RefusedBackupScreenTest (S; F-7) — from the view model through WorkManager's test library to the real status row; AC-7

| | Test | Label | First failing line at `stub`; the value found |
|---|------|-------|-----------------------------------------------|
| S1 | `refusedBackup_showsTheKindAndTheServersWords` (AC-7 (a)) | red | the row after a backup whose SMS was refused; `Error during backup/restore` |
| S2 | `refusedBackupWithoutWords_saysThatTheServerGaveNoReason` (AC-7 (b)) | red | the row after a backup whose SMS was refused without a reason; the same |
| S3 | `serversWords_areShownCharacterForCharacter` (AC-7 (c)) | red | the row after a refusal whose words hold format characters, markup and a link; the same |
| S4 | `otherFailures_areShownAsBefore` (AC-7 (d)) | guard | fails under M-31. Its last line, a failed restore, no fault of this story can break; it stands in the same test |
| S5 | `realRefusedManualBackup_endsAfterOneAttempt_withTheReason` (AC-7 (a), the real worker) | red | "the refused backup has ended within 30000 ms": the worker asks for a retry, WorkManager's test library does not start a work whose backoff has not run out, and the row never leaves the running state. **This test waits its 30 s whenever it fails this way** (at `stub`, under M-1 and M-15) |

### CancelBeforeUploadTest (C; F-8) — B57

| | Test | Label | First failing line on the state `fixed`; the value found |
|---|------|-------|----------------------------------------------------------|
| C1 | `cancelledWhileTheFolderIsBeingOpened_neverUploads_andTheNextBackupTakesTheSms` (BUG-057, AC-1) | red | uploads of a backup that was cancelled while its folder was being opened; 1 |

### No test may hang

| Wait | Its bound | What fails, by name |
|------|-----------|---------------------|
| An attempt of K or W (`RefusedTestAttempt.run`) | `withTimeoutOrNull(6 * TURN_LIMIT_MS)`: 60 s, where the attempt suspends | "the … attempt has not ended within 60000 ms" |
| A run's thread inside a socket read (K) | the scripted server closes a silent connection after 30 s (`Server`, `SILENCE_MS`); then the attempt's bound | the same, or the test's own line |
| The turn: a backup of an earlier test that still has it | K and W run each attempt on the test's thread and start none beside it, so a test of these classes cannot leave the turn taken; an attempt that waits for a turn somebody else left suspends and ends by the bound above | the same |
| The screen (S) | `waitForTheEnd`: `3 * TURN_LIMIT_MS`, 30 s, as `FinishedRunScreenTest` waits since BUG-045's code review: the first test of a process also loads the worker's classes inside its wait (A1; both gates' S-1) | "… has ended within 30000 ms; state …" |
| C1: the gate, the run beside the test, the next backup | `Gate.awaitReached` 10 s, `TurnRun.finish` 10 s, `bounded` 60 s, `awaitEnd` 10 s; the class's rule closes the bench after every test (`BackupTurnFixtures.kt`) | "fixture: the run has not reached the gate", "still runs", "no result", "the turn was still taken after the test" |

No test starts a backup inside another backup's callback on the same thread. The double of W wraps a `RecordingTransport` and passes `close()` on.

**Run time added to the suite: not measured.** Estimated from the neighbouring classes' times in BUG-049's evidence at 20 to 40 s for the five classes (53 or 54 tests with the changed ones, none with a planned wait; each of the five classes starts Robolectric once). The 30 s of S5 are spent only in the red run and under M-1 and M-15.

### Existing tests that change on purpose

| Edit | Place | Why | Becomes |
|------|-------|-----|---------|
| R-1 | `RefusedAppendTest.kt`, the class comment | it cites "v3" and says nothing of the type | two lines more |
| R-2 | `noInsteadOfTheGoAhead_isAFailedUpload_andTheTextIsNotSent` (`:73-79`) | AC-8, ruling 194: the assertion `server.received` is empty cannot fail | the name ends at `…_isAFailedUpload`, the assertion goes |
| R-3, R-4 | `afterARefusal_theNextUploadUsesTheSameConnection` (`:95-109`) | AC-8 | one assertion more, right after the third upload: the words the server has read as commands are all commands of IMAP. If the library had sent a refused message's text, the server would have read its header lines as commands. **The allowed words are the commands of IMAP and of its common extensions (31 words), not the exact set the library sends** (ruling 222 (5)). The plan review read that every command the library sends on this test's way begins with one of them; under M-14 the test's later line on the three `APPEND` would fail too and is not reached (run 19: the new line failed, with eight words) |
| R-5, R-6 | `refusedSms_leavesNoTrace_andTheNextBackupTakesIt` (`:161-172`) | the harness runs it as `MANUAL` (AC-4 (a)); the log line of a refusal is another one | `failure; …` in place of `retry; …`; the line "the mail server refused a message (SMS); this kind waits for the next backup", whose exception's cause still holds the reply |
| R-7 | `secondOfThreeSmsRefused_…` (`:179-187`) | AC-4 (a) | `failure; …` |
| R-8 | `assertRefusal` (`:245-250`) | it asserts the class `MailException` and the cause's class by name | the type `MessageRefusedException` and the cause `RefusedAppend`, each line with a message |
| R-9 | the companion (`:266-269`) | R-4 needs the words | one constant |
| **H-1** | **`HungConnectionTest.afterARefusedBackup_noConnectionOfTheRunIsLeftOpen` (`:221`)** | **a refused `MANUAL` run; in the list by ruling 222 (1)** | `failure; …` in place of `retry; …` |
| BT-1 **B57** | `LateVisibleSmsBackupTest.ac19_onlyRowsWithinWAreReturned_oneExtraQuery_noExtraServerCall` (`:408`) | the ordered check names `openFolder` once | twice |
| BT-2 to BT-4 **B57** | `LateVisibleSmsRegressionTest.ac6_inOrderSequence_isTheStartCommitSequence` (`:123`, `:125`, `:128`) | the expected call lists name `openFolder` once for each message | twice for each message |

`FinishedRunScreenTest.failedBackup_isStillAnError` is not edited; it is run under M-31. The scripted server gets a reply for `SELECT` and the kinds of the messages it has received and stored (S-1 to S-8); its behaviour without a script is as before.

### Injections (one at a time, on the complete change)

Each run executes the classes A (`RefusedAppendTest`), X, K, W and S, unless the table names others. Every other test of those classes must pass, but for the tests of a run's **may-fail set**, which only M-14 has (Amendment A2; its part below). The sets are **derived**; a run that differs is a stop (row D4). The tests of A stand under the tool's names: A_SMS = `refusedSms_leavesNoTrace_andTheNextBackupTakesIt`, A_THREE = `secondOfThreeSmsRefused_…`, A_SEARCH = `searchRefusedAfterTheOk_theUploadFails_andIsRepeated`, A_MALFORMED = `malformedReply_failsTheBackupAtOnce_andLeavesNoTrace`, A_SAME = `afterARefusal_theNextUploadUsesTheSameConnection`, A_SEVERAL = `severalMessagesInOneCall_theSecondRefused_theCallFails`, and A_NO, A_BAD, A_NOGO, A_LOGIN, A_TAG = the five tests that call `assertRefusal`. Where no value stands in brackets, the tool asks for the asserting line's message, or, for the unedited lines of A, for a piece of the text that was found.

| Id | The fault | Must fail, and only these (with the value found, where one is asked for) |
|----|-----------|-------------------------------------------------------------------------|
| M-1 | the loop's catch throws the refusal on: the run ends at it, as before (`BW`) | A_SMS, A_THREE; K1 (`[SMS+0]`), K2 (`[SMS+0]`), K3 (`[]`), K5 (`[SMS+0]`), K6 (`[SMS+0]`), K7 (`[SMS+1, SMS+2, MMS+120, CALLLOG+300]`), K8e (`retry [SMS+0] SMS none`); W1 (`retry`), W3 (`failure(backoff_cap_exceeded)`), W4 (`retry`), W6 (`[]`), W11 (`failure(auth_error_after_refresh)`), W12 (`retry [SMS]`), W13 (`retry`), W16 (`retry [SMS]`), W17 (`no failure: retry`), W19 (`refused=[] through=[] otherFailure=true`); S5 |
| M-2 | the rows behind a refused message are not passed over (`BW`) | A_THREE; K1 (`[SMS+0, SMS+2, MMS+120, CALLLOG+300]`), K2 (`[SMS+0, SMS+2, MMS+120, CALLLOG+300]`), K3 (`[MMS+180, CALLLOG+300]`), K4 (`[SMS+0, CALLLOG+360]`), K6 (`[SMS+0, SMS+2, MMS+120, CALLLOG+300]`), K7 (`[SMS+1]`) |
| M-3 | a run with a refusal goes on to the ordinary success (`BW`) | A_SMS, A_THREE; K1 (`success`), K2 (`success`), K3 (`success`), K5 (`success`), K6 (`success`); W1 (`success`), W2 (`success`), W3 (`success`), W4 (`success`), W5 (`success`), W11 (`success`), W13 (`success`), W17 (`no failure: success`); S5 (`FINISHED_BACKUP`) |
| M-4 | the loop's catch takes every `MailException` for a refusal (`BW`) | A_SEARCH; K8a (`failure(message_refused) [SMS+0, MMS+120]`), K8b (`failure(message_refused) [SMS+0, MMS+120]`), K8d (`failure(message_refused) 0 APPEND`), K8e (`failure(message_refused) [SMS+0, MMS+120, CALLLOG+300]`); W15 (`failure(message_refused)`), W16 (`failure(message_refused) [SMS, MMS, CALLLOG]`), W19 (`refused=[MMS]`) |
| M-5 | the parser throws the subtype for every refused command, and the adapter's `openFolder` translates it (`Adapter, Parser`) | A_SEARCH; X8 (`MessageRefusedException`); K8b (`failure(message_refused) [SMS+0, MMS+120]`), K8d (`failure(message_refused) 0 APPEND`) |
| M-6 | each SMS row that is passed over is recorded as examined (`BW`) | A_THREE; K1 (`2 recorded`), K2 (`2 recorded`), K6 (`2 recorded`), K7 (`[SMS+1]`) |
| M-7 | every refusal counts as new (`BW`) | W4 (`retry`) |
| M-8 | a refusal counts as known when any refused kind was marked (`BW`) | W5 (`failure(message_refused)`) |
| M-9 | the marked kinds are taken out of the kinds to back up (`BW`) | A_SMS, A_THREE; K7 (`[]`); W1 (`success`), W4 (`success`), W6 (`[SMS]`), W7 (`failure(`), W10 (`failure(`), W16 (`[MMS]`), W18, W19 (`successful=true`), W20 (`[SMS]`) |
| M-10 | the adapter passes the reply's text on without the filter (`Adapter`) | X2, X3, X4, X5 (`USER and User`) |
| M-11 | the filter cuts before it replaces the user name (`Refused`) | X5 (`us…`) |
| M-12 | the row uses the server's text as the format string (`Row`) | S1 (`ERROR: Error, Mailbox is full`), S3, S5 (`ERROR: Error, Mailbox is full`) |
| M-13 | the view model never reads the reason (`VM`) | S1 (`Error during backup/restore`), S2 (`Error during backup/restore`), S3 (`Error during backup/restore`), S5 (`Error during backup/restore`) |
| M-14 | the library writes the message's text after a final reply that is not `OK` (`Folder`) | A_SAME. **May fail or pass, not determined (A2):** A_NO, A_BAD, A_NOGO, A_LOGIN, A_TAG, A_SEVERAL, A_SMS, A_THREE; X1, X2, X3, X4, X5, X6, X7; K1, K2, K3, K4, K5, K6, K7, K8e. Every other test must pass |
| M-15 | a refused `MANUAL` run is treated as a quiet one (`BW`) | A_SMS, A_THREE; K1 (`retry`), K3 (`retry`), K5 (`retry`), K6 (`retry`); W1 (`retry`), W11 (`retry`), W17 (`no failure: retry`); S5 |
| M-16 | a `MANUAL` run ends at its first refusal (`BW`) | K1 (`[SMS+0]`), K3 (`[]`), K5 (`[SMS+0]`), K6 (`[SMS+0]`), K7 (`[SMS+1, SMS+2, MMS+120, CALLLOG+300]`), K8e (`failure(message_refused) [SMS+0] SMS none`); W12 (`failure(message_refused) [SMS]`), W13 (`failure(message_refused)`), W16 (`failure(message_refused) [SMS]`), W17 (`refused_kinds=SMS; refused_text`), W19 (`through=[] otherFailure=true`); S5 (`message (SMS)`) |
| M-17 | no refusal counts as new (`BW`) | K2 (`failure(message_refused)`); W2 (`failure(message_refused)`), W4 (`failure(message_refused)`), W5 (`failure(message_refused)`), W11 (`failure(message_refused)`) |
| M-18 | a `MANUAL` run that meets a `MailException` fails at once (`BW`) | A_SEARCH; K8a (`failure(manual_ends_at_once)`), K8b (`failure(manual_ends_at_once)`), K8d (`failure(manual_ends_at_once)`), K8e (`failure(manual_ends_at_once)`); W15 (`failure(manual_ends_at_once)`), W16 (`failure(manual_ends_at_once)`) |
| M-19 | a `MANUAL` run writes no mark (`BW`) | K1 (`marked []`), K3 (`marked []`), K5 (`marked []`), K6 (`marked []`), K8e (`marked []`); W6 (`[]`), W13 (`[]`) |
| M-20 | no mark is removed after a pass (`BW`) | K7 (`marked [SMS]`); W6 (`[SMS]`), W7 (`[SMS, MMS, CALLLOG]`), W20 (`[SMS]`) |
| M-21 | after a refusal, a later `MailException` or refused login ends the run with the refusal's result (`BW`) | K8e (`failure(message_refused) [SMS+0, MMS+120] SMS none`); W12 (`failure(message_refused) [SMS, MMS]`), W16 (`failure(message_refused) [SMS, MMS]`) |
| M-22 | after a refusal, a later `MailException` in the loop is passed over (`BW`) | K8e (`failure(message_refused) [SMS+0, MMS+120, CALLLOG+300]`); W16 (`failure(message_refused) [SMS, MMS, CALLLOG]`) |
| M-23 | a second pass with a refusal returns `auth_error_after_refresh` (`BW`) | W11 (`failure(auth_error_after_refresh)`) |
| M-24 | the text of the last refused kind (`BW`) | W17 (`refused_text=Calls are closed`) |
| M-25 | `clearLastSyncData()` leaves the marks (`Marks`) | W9 (`[SMS, MMS, CALLLOG]`) |
| M-26 | the loop's end takes all kinds for queried (`BW`) | W8 (`[]`), W19 (`through=[SMS, MMS, CALLLOG]`) |
| M-27 | an unchecked exception of an upload is passed over (`BW`) | A_MALFORMED; K8c (`success [SMS+0, MMS+120]`); W19 (`success`) |
| M-28 | `endRefused` does not ask whether the run is cancelled (`BW`) | W13 (`failure(message_refused)`) |
| M-29 | the calendar entry is also written before the upload (`BW`) | W18 |
| M-30 | an empty user name is replaced (`Refused`) | X9 |
| M-31 | every failed backup is read as a refusal (`VM`) | S4 (`The mail server refused a message`); FinishedRunScreenTest: failedBackup_isStillAnError |
| M-32 | only the first refused kind is named (`BW`) | W17 (`refused_kinds=SMS; refused_text`); S5 (`message (SMS)`) |
| M-33 | the adapter's catch of a refusal is gone (`Adapter`) | A_NO (`MailException`), A_BAD (`MailException`), A_NOGO (`MailException`), A_LOGIN (`MailException`), A_TAG (`MailException`), A_SMS, A_THREE; X1 (`MailException: <none>`), X2 (`MailException: <none>`), X3 (`MailException: <none>`), X4 (`MailException: <none>`), X5 (`MailException: <none>`), X6 (`MailException: <none>`), X7 (`MailException: <none>`); K1 (`[SMS+0]`), K2 (`[SMS+0]`), K3 (`[]`), K5 (`[SMS+0]`), K6 (`[SMS+0]`), K7 (`[SMS+1, SMS+2, MMS+120, CALLLOG+300]`), K8e (`retry [SMS+0] SMS none`) |
| M-34 | the loop's catch does not ask whether the run is cancelled (`BW`) | W14 (`[SMS]`) |
| M-35 | the cut does not look for a high surrogate (`Refused`) | X10 (`200 true false`) |
| M-36 | the count of what is left to do is not reduced by the rows that wait (`BW`) | K1 (`2 of 5 MMS`), K2 (`2 of 5 MMS`) |
| MB-1 | **B57** the check after the folder is opened is gone (`BW`) | C1 |

**Why some sets are wide.** M-1, M-3, M-15 and M-33 undo a centre of the change, so most red tests fail under them. M-9 leaves a marked kind out, and many tests of W run several attempts in one test, the later ones with marks.
**One text is not predicted:** S3 under M-12. The server's text is then the format string, and `%1$d` meets a text: the row's code throws inside the collector of the screen's state. Whether the test then reports that exception or its own line is not known; the tool takes any failure of S3 in that run.
**M-5 is one fault in two places** (the parser throws the subtype for every refused command; the adapter's `openFolder` translates it): the change has put the decision in two layers, and the story asks that both the search and the `SELECT` fail under it.
**M-33 to M-36 are beyond the story's table.** M-33: without it no fault would make X1, X6 and X7 fail. **M-34 and M-35 (A1; the plan review's C-3)** are the faults that the two guards W14 and X10 catch: the loop's catch without its look at the cancellation leaves the mark `[SMS]` in W14's last line, and the cut without its look for a high surrogate gives `200 true false` in X10's second line. **M-36 (A1; the plan review's S-2)** is the count that is not reduced: K1 and K2 then read `2 of 5 MMS` where three rows are left to do. Each was applied, compiled and derived as a full set over the five classes: no other test reads a published count, cuts a text of surrogates, or meets a refusal in a cancelled run.

### Run again, because their methods change

| Run | From | Injection, word for word | Why again | Classes; must fail |
|-----|------|--------------------------|-----------|--------------------|
| R-51-5 | BUG-051's M-5 | the watermark and the record are written before the upload | the caller of the seam is rewritten; Rule 6's "only after a normal return" | A: the four worker tests; `HungConnectionTest`: `cancelledWhileItWaits…`, `afterARefusedBackup…` (now `failure; watermark D+0; 1 recorded`), `serverThatNeverEnds…` |
| R-49-3 | BUG-049's M-3 | `rethrowIfCancelled` goes from the catch of `fetchAndBackupItems` | the loop above that catch is rewritten | `HungConnectionTest`: `cancelledWhileItWaits…` (`retry`) |
| R-49-4 | BUG-049's M-4 | the same in `handleAuthError` | `handleAuthError` is edited | `cancelledInTheSecondAttempt…` |
| R-49-5 | BUG-049's M-5 | the second pass without `closingTransport` | the same | `cancelledInTheSecondAttempt…`, `secondAttemptFails…` |
| R-86-13 | U-086's M-13 | the second pass takes the turn again | the same | `BackupsWaitTest`: two tests; `HungConnectionTest`: two |
| R-49-14 **B57** | BUG-049's M-14 | no grace | BUG-057, AC-6 | `cancelledDuringAnUploadTheServerConfirmsInTime…`. It is caught only while the close comes before the server's reply, about half a second of room, as in BUG-049's build (the plan review's O-4) |
| R-49-16 **B57** | BUG-049's M-16 | the closing thread closes although the work has ended | BUG-057, AC-6 | the same |

The expected texts of the six from BUG-049 and U-086 are those of BUG-049's tool, where they were seen. **Not run again, and why:** U-084's and U-085's injections sit in the write after the upload (`setMaxSyncedDateAfterAppend`) and in the fetch, which this story does not touch; U-086's M-6 sits in `BackupTurn.kt`, which it does not touch; the injections of U-081 (the retry cap) were not looked up, and `retryOrGiveUp` is asserted for every attempt by W1 to W5, W15 and W16 here and by the unchanged `BackupWorkerRetryCapTest` and `RestoreWorkerRetryCapTest` in the whole suite.

### M-14 under Amendment A2: one test must fail, 23 may fail or pass, 38 must pass

Line numbers in this part and in the next are those of the working tree at `final`. Of the library's files only `Folder` differs there from HEAD, and only below its line 1196.

**What the fault does, step by step** (each step **read**; step 3 and what follows it also **modelled** with plain sockets in probe 3; the whole **run once**, in the build's run 19):

1. The fault's line stands in the loop that reads the replies to an `APPEND` (`Folder:1182-1194`): the library writes the message's text not only after a go-ahead but also after a tagged reply whose first word is not `OK`. A tagged `OK` in any case of letters, an untagged line and a connection that ends do not take that branch. The planned throw follows as before (`Folder:1198-1201`).
2. **The text goes to the socket in four writes.** `MimeMessage.writeTo` (`MimeMessage.java:417-426`) lets the header write and flush its lines (`MimeHeader.java:96-107`), writes and flushes the empty line, and lets the body write itself; the body's stream flushes when it is closed (`TextBody.java:131-144`, `SignSafeOutputStream.java:79-92`); `Folder:1190-1192` adds the line end and flushes. Each flush empties the connection's buffer of 1024 bytes into the socket (`ImapConnection.java:250`). A message with several parts makes more writes.
3. **The scripted server stands at the top of its loop and reads each line as a command** (`Server:101`): the line is split at its first blank into two names. A header line has a blank: its second word is recorded, and the server answers `<first word> OK done` (`Server:102`, `:120`). **The empty line has none: the split gives one part, the thread ends with `IndexOutOfBoundsException`, and the socket is closed** (`Server:83-92`, which catches I/O errors only). The body and the line end may then still be on their way.
4. **At the same upload:** a write of the library that comes after the server's close can fail. That is an `IOException` inside `appendMessages`: the handler closes the connection and the folder and throws "IO Error" (`Folder:1249-1251`, `:1384-1394`), and the adapter makes a plain `MailException` of it (`Adapter:220-225`), **not a `MessageRefusedException`**. If no write fails, the refusal is thrown as planned. Which of the two happens depends on whether the server's thread comes to the empty line before the library's thread has made its last two writes. Probe 3: without a pause the last write failed in 5 of 300 rounds, with a pause of 200 µs in 295.
5. **At an upload that follows on the same folder** (one transport hands out the folder it has: `Adapter:448-458`): `appendMessages` first sends `NOOP` on the folder's connection (`Folder:130-139`). The server never answers it, because its thread ends at the empty line, which stands before that command. The library reads the server's answers to the header lines as replies with other tags and passes them over (`Parser:94-110`), and then meets the end of the stream or a reset; or its write of `NOOP` fails already. Each is an `IOException`: it closes the connection (`ImapConnection.java:671-686`, `:694-716`) and is not thrown on (`Folder:136-138`); the folder takes a new connection (`ImapStore.java:332-348`; a closed one does not come into the pool: `:356-362`), and the upload goes on over it. If it is refused, step 4 applies to it. Probe 3: the command after the server's close met an I/O error in every round. **By this reading an upload that follows is not harmed by what went before. That was never run alone; and every refused upload among them is one more case of step 4.**
6. **A folder of another kind, and a later backup of the same test, use other connections.** A new folder asks the store, which gives a pooled connection after a `NOOP` on it or makes a new one (`Folder:253-289`, `:86-110`). The connection of a refused kind's folder comes into the pool only at `closeFolders`, at the pass's end (`Folder:213-231`; it sends nothing), and the run then closes its transport. Every backup of these tests has a transport of its own.

**The test that must fail: A_SAME, with "words the server has read as commands and that are none of IMAP's".** Why this is determined (**read**; **seen** in run 19): its first upload is refused in place of the go-ahead and its second after the text, so the fault writes a text twice. The two lines that make these uploads (`RefusedAppendTest.kt:106-107`) take any `MailException`, the refusal and the I/O error alike. The second upload cannot send its `APPEND` before the server has closed the first connection (step 5: its `NOOP` waits for the end of the stream; or step 4 has closed the connection already, and only the server's close makes a write fail). The server closes only after it has recorded the six header words of the first message (`Server:102` stands before the answer and before the next line is read). The third upload is accepted over a new connection and returns its date (line 108). So line 109 finds at least those six words. The line behind it, on the three `APPEND`, is not reached.

**The 23 tests that may fail or pass.** In each of them the fault's branch runs at least once, so step 4 can meet it. **What such a test does under M-14 is not determined. This plan does not say which of them fail; in a second run it can be others, or none.** In run 19 one of them failed (X5) and 22 passed.

| Class | Tests | Uploads that a tagged reply other than `OK` refuses | What then depends on step 4 |
|-------|-------|------|------|
| A | A_NO, A_BAD, A_LOGIN, A_TAG | one each, after the text (`999 NO not for you` has a tag too) | `assertRefusal` asks for the type and for the cause |
| A | A_NOGO | one, in place of the go-ahead | the same |
| A | A_SEVERAL | one: the second message of one call | By reading, nothing: the test takes any `MailException` and reads what the server has stored and received, which is recorded before the reply goes out. It stands in the set because the fault's write happens in it |
| A | A_SMS, A_THREE | one each, in the first backup | an I/O error ends that backup with `retry`, where the test expects `failure` |
| X | X1, X4, X6, X7 | one each (`FOO bar baz` is a tagged reply other than `OK`) | the first asserting line asks for the type |
| X | **X2** (four), **X3** (two), **X5** (two) | **on one folder, each after the other:** steps 4 and 5 | every asserting line asks for the type |
| K | K1, K2, K3, K4, K6, K7, K8e | one each (K6: in place of the go-ahead) | an I/O error is no refusal: the run ends at it with `retry`, and no further kind is offered |
| K | K5 | three, one of each kind, each on its own folder and connection | the same, at each of them |

**The 38 tests that must pass,** and why the fault's branch does not run in them (**read**, test by test):

| Class | Tests | Why |
|-------|-------|-----|
| A | `okWithAppendUid_isStored_withoutASearch` | the final reply is `ok`: the fault compares without regard to case, as the throw does |
| A | `okWithoutAppendUid_isStored_andTheMessageIsLookedUp`, A_SEARCH | the `APPEND` gets its `OK`; the search is another command, read at another place (`Folder:1276`) |
| A | `untaggedLinesBeforeTheOk_decideNothing` | an untagged `NO` has no tag |
| A | `connectionClosedBeforeTheReply_isAnIoError` | no tagged reply comes. Its two uploads go to one folder, each ended by the script's close, the second over a new connection: as without the fault |
| A | A_MALFORMED | the library throws at the untagged line (`Folder:1185`), before the fault's line |
| X | X8 | the refused commands are the search and the `SELECT` |
| X | X9, X10 | they call the filter and open no connection |
| K | K8a, K8b, K8c, K8d | a connection that ends; a refused search; the untagged line; a refused `SELECT`, with no `APPEND` at all |
| W (20), S (5) | all | no library and no socket: W has `RefusingTestTransport` and the recording double, S its own workers and W's fixture. **Scope verified via grep:** `ScriptedImapServer(` is constructed in `RefusedAppendTest.kt`, `RefusalTextTest.kt`, `RefusedKindsTest.kt` and `HungConnectionTest.kt` and in no other file under `app/src/test`; `K9MailTransport` stands neither in W's file nor in S's |

**No test of K uploads again to the folder of a refused kind** (the loop passes the kind over: `BW:415`), and A's worker tests give each backup a transport of its own (`RefusedAppendTest.kt:259`): step 5 meets A_SAME, X2, X3 and X5 only. Those four are the tests ruling 226 (2) names, "that upload again on the same connection after a refusal". **The set is wider because the reading for A2 found step 4, which needs no second upload.**

**What M-14's run shows, and what it does not.** It shows that AC-8's one assertion sees a text that was sent without a go-ahead. The 23 show nothing in this run. Each new test among them must fail in the red run and under at least one other injection (X1 to X7, K1 to K3, K5 to K7 and K8e under M-33; K4 under M-2, which is run), and Amendment A2 changes none of those sets.

**How the tool judges it.** `MAY['M-14']` holds the 23 with their reasons. A test of it is printed as `may passed` or `may failed`, with the reason, and a failure with its first six lines; it is never `BAD` (but for a skipped test). Every other test is judged as before: A_SAME must fail with the planned text, the 38 must pass. The line `RESULT run=M-14 cases=62 expected-failures=1 may-fail=23 of-them-failed=n matches` names how many of the 23 failed. For each class of the run one line counts the server's exception in the class's error stream (`class … error stream: n times IndexOutOfBoundsException`): in run 19 these were 6, 11, 10, 0 and 0.

### The runs not yet run, read again for Amendment A2 (ruling 226 (3))

Two questions were put to each of the 30 runs. **(a)** Does the fault change what the library writes or reads on a connection, end a thread of the scripted server otherwise than its script does, or make the app use a connection again that the complete change leaves alone, so that a later upload or a later backup of the same test meets another state? **(b)** Does the expected set rest on timing, or on a sentence that names no evidence?

**Read for it:** each fault's own lines in the tool (`INJ`) against the tree at `final`; `BW:291-348` and `:386-533`; `WC:50-115`; the six steps above; every test of A, X, K and `HungConnectionTest` by its script; W13, W14, C1 and the fixture `RefusedTestAttempt` (`RefusedBackupResultTest.kt:243-265`, `:461-530`); `HungConnectionTest.kt` in full; the evidence of the earlier builds for the seven runs again (`sprint-025/BUG-049/evidence/M-3.txt`, `M-4.txt`, `M-5.txt`, `M-14.txt`, `M-16.txt`, `R-51-5.txt`, `R-86-13.txt`; `BUG-051/evidence/M-5.txt`: each `matches`, once). **The expected sets themselves were not derived a second time line by line:** they are the sets of A1, which the plan review derived too.

**To (a), for all 30:** only M-14 edits the library's write path. Read in `INJ`: M-15 to M-24, M-26 to M-29, M-32, M-34, M-36, MB-1, R-51-5, R-49-3, R-49-4, R-49-5 and R-86-13 edit `BW`; M-25 `Marks`; M-30 and M-35 `Refused`; M-31 `VM`; M-33 `Adapter`, its catch alone; R-49-14 and R-49-16 `WC`. None edits `Folder`, `Parser`, `ImapConnection.java` or the scripted server. So in all 30 every exchange on a connection is, byte for byte, one that the complete change can make; what a fault can change is which calls of the port the worker makes, and in which order. Three of them do that in a test with real sockets: M-16 (fewer), M-22 and M-27 (the run goes on after a failure).

| Run | (a) On the connections | (b) Timing, or a sentence without evidence | Result |
|-----|------------------------|---------------------------------------------|--------|
| M-15, M-17, M-18, M-19, M-20, M-21, M-23, M-24, M-25, M-26, M-32 | Nothing: they decide the run's end, a mark or the result's data after the port's calls have returned. The calls and their order are those of the complete change | M-15: S5 fails when its wait of 30 s runs out, a limit and no race; **seen** at `stub` (run 2) and under M-1 (run 6). The others: none | no change |
| M-16 | Fewer calls: a `MANUAL` run ends at its refusal; nothing follows on any connection. K7's next backup has its own transport | none | no change |
| M-22 | K8e goes on after the MMS folder's connection has ended (the script's close: the server's thread returns and closes; the library's handler closes its end), with the call on another folder and connection (step 6). **The same sequence on the wire ran under M-4** (run 9), which matched with the same piece `failure(message_refused) [SMS+0, MMS+120, CALLLOG+300]` | none | no change |
| M-27 | K8c: after the reply that cannot be read, the SMS folder keeps a connection on which the library has an `APPEND` without a final reply, while the server waits for a command. The fault lets the run go on with the MMS, which has a folder and connections of its own (step 6); the SMS folder's connection is not used again and is closed at the run's end. A_MALFORMED: one SMS, nothing follows. **Read; no run so far has uploaded anything after this reply** | none | no change; named in section 13 |
| M-28, M-34 | Nothing: W13 and W14 use the double | The cancel is called by the double inside the upload, on the attempt's own thread: no second thread and no wait. For M-28 the way from that cancel to the loop's end without a throw **ran under M-3** (run 8: W13 ended `success`) | no change |
| M-29, M-30, M-31, M-35 | Nothing: the calendar double; the filter, which X9 and X10 call directly (the uploads of X use the name `user` and no surrogate); the view model | S and `FinishedRunScreenTest` wait for a work's end up to 30 s, as in every run | no change |
| M-33 | The exchanges of the complete change; only the adapter's type differs. X2, X3 and X5 fail at their first asserting line, before a second upload | **Its set for A, X and K is the red run's** (the same objects in the tool; run 2 matched): at `stub` the adapter does not translate a refusal either. W and S use doubles | no change |
| M-36 | Nothing | The counts are recorded inside the publishing call, on the worker's thread (`RefusedBackupResultTest.kt:492-499`); the line passed in every run of session 1 in which K1 and K2 came to it | no change |
| MB-1 | Nothing: C, and the two changed classes, use recording doubles | C1's order is fixed by its gate (the test waits until the run stands in its first `openFolder`, cancels, then opens the gate), not by time. The same line was **seen** failing in run 4, on the code without the part's two lines | no change |
| R-51-5 | Nothing: the write of the watermark moves; the port's calls are those of the complete change | A: none. `HungConnectionTest`: its three tests come to the failing line through lines that rest on the class's own limits, as in each whole-suite run (runs 1, 3 and 5 passed); the pieces asked for (`watermark D+0; 1 recorded`) do not depend on time | no change |
| R-49-3 | The app closes a connection that waits for a reply; the server's thread ends by the socket's end, an I/O error that `serve` catches. The test's next backup has a recording double | A limit that runs out (the grace of 2 s), no race. Read for A2: a plain `MailException` still comes to the catch the fault edits (`BW:336`); the loop's new catch takes a refusal only (`BW:438`) | no change |
| R-49-4, R-49-5 | Nothing: both transports are doubles | Limits that run out (the grace; the fixture's 6 s) | no change |
| R-86-13 | Nothing: doubles | The bench's limits run out (about 100 s for the two classes in BUG-049's build); the two tests of `BackupsWaitTest` may fail with any text, as before | no change |
| **R-49-14** | The app closes the connection at the cancel, during the upload | **A race with a stated room.** The test fails only if the close comes before the server's reply, which the script sends 500 ms after it has the text (`REPLY_AFTER_MS`); the test cancels within one poll of 20 ms after that. If the machine stalls for about 0.48 s between the two, the reply wins, the test passes, and the run does not match. Seen once to fail (BUG-049's `M-14.txt`, after 0.33 s) | **The failure stays required:** in a may-fail set the run would show nothing. A run that does not match is row D4, and the report names the test's time |
| R-49-16 | Nothing changes on the wire | The test's last line waits for the closing thread's end before it counts (`HungConnectionTest.kt:482-485`): no race. The lines before it need the reply inside the grace, as in every whole-suite run | no change |

**What each run must print** (`cases` = the tests of its classes; `expected-failures`; for M-14 also the size of its may-fail set):

| Run | `cases` | `expected-failures` |
|-----|---------|---------------------|
| RED | 72 | 39 |
| FIXED | 72 | 0 |
| FINAL | 102 | 0 |
| B57-RED | 30 | 3 |
| M-1 | 62 | 20 |
| M-2 | 62 | 7 |
| M-3 | 62 | 16 |
| M-4 | 62 | 8 |
| M-5 | 62 | 4 |
| M-6 | 62 | 5 |
| M-7 | 62 | 1 |
| M-8 | 62 | 1 |
| M-9 | 62 | 12 |
| M-10 | 62 | 4 |
| M-11 | 62 | 1 |
| M-12 | 62 | 3 |
| M-13 | 62 | 4 |
| M-14 | 62 | 1; `may-fail=23 of-them-failed=n` |
| M-15 | 62 | 10 |
| M-16 | 62 | 12 |
| M-17 | 62 | 5 |
| M-18 | 62 | 7 |
| M-19 | 62 | 7 |
| M-20 | 62 | 4 |
| M-21 | 62 | 3 |
| M-22 | 62 | 2 |
| M-23 | 62 | 1 |
| M-24 | 62 | 1 |
| M-25 | 62 | 1 |
| M-26 | 62 | 2 |
| M-27 | 62 | 3 |
| M-28 | 62 | 1 |
| M-29 | 62 | 1 |
| M-30 | 62 | 1 |
| M-31 | 71 | 2 |
| M-32 | 62 | 2 |
| M-33 | 62 | 21 |
| M-34 | 62 | 1 |
| M-35 | 62 | 1 |
| M-36 | 62 | 2 |
| MB-1 | 30 | 1 |
| R-51-5 | 25 | 7 |
| R-49-3 | 10 | 1 |
| R-49-4 | 10 | 1 |
| R-49-5 | 10 | 2 |
| R-86-13 | 40 | 4 |
| R-49-14 | 10 | 1 |
| R-49-16 | 10 | 1 |

## 7. Steps

### 7.0 This block opens every shell call (from the repository root)

```bash
unset MSYS_NO_PATHCONV
W=sdlc/artifacts/build/sprints/sprint-025/U-088; E=$W/evidence; TL=$E/tools; PL=$W/plan.md
T=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools      # read-only: sanitize.py, jacoco_pkgs.py
R=app/build/test-results/testDebugUnitTest; JX=app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml
CODE="app k9mail-vendored build.gradle settings.gradle gradle gradle.properties"
DC=sdlc/artifacts/design/contracts; DM=sdlc/artifacts/design/modernization
DOCS5="$DC/CNTR-MODERNIZATION-004-backup-scheduler.md $DC/CNTR-MODERNIZATION-006-sync-state-repository.md $DC/CNTR-MODERNIZATION-007-mail-transport.md $DM/DES-MODERNIZATION-005-workmanager-scheduler-design.md $DM/DES-MODERNIZATION-009-mail-acl-k9-unpin-design.md"
CR=sdlc/artifacts/build/change-records/CR-025-a-refused-message-holds-back-only-its-own-kind-before-u-088.md
WORK="<the work folder the brief names>"; L=$WORK/logs              # raw logs, pristine copies; never named in a repository file
END=FINAL; ENDSTATE=final                                           # without BUG-057's part: END=FIXED; ENDSTATE=fixed
BASE=I0                                                             # the run whose missed lines are the baseline; I0-r2 after a repeat of I0
py() { python -B -I -X utf8 "$@"; }
u() { py $TL/u088.py "$@"; }
san() { rm -f "$2"; py $T/sanitize.py "$@"; echo "san-exit=$?"; }
ref() { if grep -nE 'HTTP[^ ]* (403|429)|status code (403|429)|Too Many Requests|Could not (GET|HEAD)|[Rr]ate.?limit' "$L/$1.log"; then echo "refusal=YES: row D7"; else echo "refusal=none"; fi; }
run() { local n=$1; shift; rm -rf app/build/test-results/testDebugUnitTest app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml
  ./gradlew --console=plain "$@" > "$L/$n.log" 2>&1; echo "exit=$?" >> "$L/$n.log"
  { grep -E '^BUILD |^exit=' "$L/$n.log"; ref "$n"; u totals $R; } > "$L/$n-run.txt" 2>&1; }
# save <verdict's name> <run>: Gradle's time and exit, the refusal check, the totals for each class and the verdict, in one evidence file
save() { { cat "$L/$2-blobs.txt" 2>/dev/null; cat "$L/$2-run.txt"; u judge "$1" $R "$L/$2.log"; echo "judge-exit=$?"; } > "$L/$2-all.txt" 2>&1
  san "$L/$2-all.txt" "$E/$2.txt"; grep -vE '^  com\.' "$E/$2.txt"; }
passed() { grep -qx 'exit=0' "$L/$1.log"; }
# cov, newm, pris <run>: only after a run whose test task has passed (exit=0); each refuses by itself otherwise
cov() { if ! passed $1; then echo "no coverage: the run of $1 did not pass"; return 1; fi
  py $T/jacoco_pkgs.py $JX > "$E/$1-coverage.txt"; u cover $JX > "$E/$1-missed.txt" 2>&1; grep -E '^PACKAGE|^FILE' "$E/$1-missed.txt"; }
newm() { if ! passed $1 || [ ! -f "$E/$1-missed.txt" ]; then echo "no newmissed: the run of $1 did not pass"; return 1; fi
  { u newmissed $E/$BASE-missed.txt $E/$1-missed.txt; echo "newmissed-exit=$?"; } > "$E/$1-newmissed.txt" 2>&1; cat "$E/$1-newmissed.txt"; }
pris() { if ! passed $1; then echo "no pristine copies: the run of $1 did not pass"; return 1; fi
  { u pristine "$WORK"; echo "pristine-exit=$?"; } > "$L/pristine.txt" 2>&1; san "$L/pristine.txt" "$E/pristine.txt"; cat "$E/pristine.txt"; }
# known: says whether the only failed test of the last run is the one with the known timing fault (BUG-039, item 11)
known() { py -c "
import glob, sys, xml.etree.ElementTree as ET
bad = [(c.get('classname'), c.get('name'), (f.get('message') or '') + (f.text or '')) for p in glob.glob(sys.argv[1] + '/TEST-*.xml')
       for c in ET.parse(p).getroot().iter('testcase') for f in list(c.findall('failure')) + list(c.findall('error'))]
one = len(bad) == 1 and bad[0][0].endswith('AuthPreferencesTest') and bad[0][1] == 'u035_oauth2User_notLoggedOut_tokensAvailableAfterMigration' and 'expected: oauth2-access' in bad[0][2] and 'null' in bad[0][2]
print('failed tests:', len(bad), '| only the known timing fault: row D16' if one else '')
" $R; }
# inj <id> [<name>]: one fault, its run and the restore, in one call; the name is the id unless a repeat gives another
inj() { local I=$1 N=${2:-$1}; u inject "$WORK" $I > "$L/$N-blobs.txt" 2>&1; if grep -qx "APPLIED $I" "$L/$N-blobs.txt"; then run $N $TEST $(u classes $I); fi
  { u restore "$WORK"; echo "restore-exit=$?"; } >> "$L/$N-blobs.txt" 2>&1; save $I $N; }
TEST=":app:testDebugUnitTest --rerun"
GATE=":app:assembleDebug $TEST :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport"
```

- One Gradle run at a time, in the foreground, tool timeout 600000 ms, never with `MSYS_NO_PATHCONV` set. If the harness moves it to the background, wait for the notice. **Never `--refresh-dependencies` or `--write-verification-metadata`.** A repository's refusal ends the session.
- **Every run that is to execute tests says `:app:testDebugUnitTest --rerun`** (`TEST`): after a build the test task is otherwise up to date and runs nothing.
- **Never the programs `diff` or `cmp`**; `git diff` and `git diff --no-index` are fine. No `unzip`/`zipinfo` (Python `zipfile`); `javap` only by a JDK's full path; `command ls -1`; Python writes CRLF in text mode (the tool writes bytes); Python always with `-B`. A planned `rm -rf` names its path, as in `run`.
- No commit, `git stash`, `reset`, `checkout` or `restore`. No process is stopped that this session did not start. No user-profile path, user name, host name or e-mail address in a repository file.
- The framework's hooks change the story's front matter, its row in `sprint-plan.md` and `sdlc/.skill-context.json`. Not the developer's; never edited back, never staged.
- **Every figure the log states stands in an evidence file.** What does not is left out of the log.
- **Never a stop between `inject` and `restore`:** both stand in one call (`inj`).
- **The whole suite runs on the complete change before any injection** (I4; without BUG-057's part: I2), and no injection before `pristine-exit=0`.
- **After a Gradle run whose test task failed, `cov`, `newm` and `pris` are not run:** each refuses by itself.
- **A test that does not behave as planned at its first run is a stop with evidence** (rows D3, D4), never an adjustment of the test, of a wait or of the code.
- **A repeat (rows D5 and D16) is the "Repeat" command of its step and nothing else.** It never calls `u tests`, `u stub`, `u fix`, `u b57tests` or `u b57fix` again: on a tree that is changed already those end with `BAD` and write nothing, and the tests would not run. A repeat checks the state with `u state …`, runs under the name with `-r2`, and leaves every file of the first run as it is. One repeat for a step; the log names both runs.

### Session 1 (runs 1 to 17)

### I0 — Start (run 1)

```bash
mkdir -p "$L" $TL
py -c "
import re, sys
t = open(sys.argv[1], encoding='utf-8', newline='').read().replace('\r\n', '\n')
b = re.search(r'^#### T-1 .*?^\x60{3}python\n(.*?)^\x60{3}$', t, re.S | re.M).group(1)
open(sys.argv[2], 'wb').write(b.encode()); print('written')
" $PL $TL/u088.py
{ git rev-parse HEAD; git status --porcelain --untracked-files=all -- $CODE; echo "porcelain-end"
git merge-base --is-ancestor 0846512f HEAD; echo "ancestor-exit=$?"; git diff --name-only 0846512f HEAD -- $CODE; echo "changed-since-code"
grep -m1 '^status:' "$CR"; for p in $DOCS5; do echo "$(git rev-parse HEAD:$p) ${p##*/}"; done; git status --porcelain -- $DC $DM; echo "documents-end"
git hash-object --no-filters $TL/u088.py; u state start; echo "state-exit=$?"
for s in U-085 U-086 BUG-051 BUG-049; do echo "$s $(grep -m1 '^status:' sdlc/artifacts/build/sprints/sprint-025/$s-*.md)"; done
grep -n "work-runtime-ktx" app/build.gradle
git grep -h "@Test" HEAD -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"; ./gradlew --status; } > "$L/I0-start.log" 2>&1; san "$L/I0-start.log" $E/I0-start.txt; cat $E/I0-start.txt
run I0 $GATE; san "$L/I0-run.txt" "$E/I0-gate.txt"; grep -vE '^  com\.' "$E/I0-gate.txt"; known; cov I0
```

Expected: `written`; HEAD, noted as `START`; nothing before `porcelain-end`; `ancestor-exit=0` and nothing before `changed-since-code`; `status: implemented`; **the five blobs of start condition C2, each before its file's name** (`1a33cb26…` CNTR-MODERNIZATION-004, `df4d7352…` -006, `8ed4298b…` -007, `75da3b2b…` DES-MODERNIZATION-005, `53eb0c22…` DES-MODERNIZATION-009; in full in C2), and nothing between them and `documents-end`; the tool's blob (when I0 ran, with the plan of A1: `36f0258c0b27e45da08403633f5e752358f13ea2`; this plan's tool is `4b7d489be9cc7253c5c8af7facc7c0f2c3388517` and is checked at `S2b-check`); 24 lines `ok` (7 of them `absent`), `state-exit=0`; four times `status: done`; `2.9.1`; `1116`; no daemon `BUSY`. Gate: `BUILD SUCCESSFUL`, `exit=0`, `refusal=none`, `files=113 tests=1116 failures=0 errors=0 skipped=2`; `failed tests: 0`. Coverage, the `PACKAGE` lines: `activity` 390 to 420 of 1023; `mail.transport` 325 of 367; `preferences` 490 (or 485) of 583; `service` 1535 of 1697; `service.exception` 15 of 19. The `FILE` lines: `BackupWorker.kt lines=200 missed=7`, `WorkerRetry.kt lines=4`, `BackupCursors.java lines=44`, `K9MailTransport.java lines=247`, `ScriptedImapServer.kt lines=77`, `DataTypePreferences.java lines=145`, `MainViewModel.kt lines=144`, `StatusPreference.java lines=297`; `MessageRefusedException.java` and `RefusedBackupException.java` are "not in the report". **Begin the implementation log now.**

**Repeat of I0** (rows D5, D16), the gate alone; the start checks are not run twice:

```bash
run I0-r2 $GATE; san "$L/I0-r2-run.txt" "$E/I0-r2-gate.txt"; grep -vE '^  com\.' "$E/I0-r2-gate.txt"; known; cov I0-r2
```

**After a repeat of I0 the baseline is `I0-r2`:** the line of block 7.0 reads `BASE=I0-r2` in every later call, and the log says so. The files `I0-gate.txt` of the failed first run stay; it wrote no coverage file.

### I1 — Red (run 2)

```bash
{ u tests $PL; echo "tests-exit=$?"; u stub $PL; echo "stub-exit=$?"; git diff --numstat -- app/src/main k9mail-vendored; } > "$L/I1-red-blobs.txt" 2>&1
grep -q "^stub-exit=0" "$L/I1-red-blobs.txt" && { run I1-red $TEST $(u classes RED); save RED I1-red; }
```

Expected: only `ok`; `tests-exit=0`, `stub-exit=0`; the numstat pairs of section 4, "after N"; `exit=1`; `RESULT run=RED cases=72 expected-failures=39 matches`; `judge-exit=0`. The 39: the 31 red tests of X, K, W and S; the seven tests of A that R-6 to R-8 change (five by the type, two by `retry;`); `HungConnectionTest.afterARefusedBackup…` by `retry;`. The 33 others pass: the 16 guards, the eight unchanged tests of A, and nine of `HungConnectionTest`. S5 takes its 30 s.

**Repeat of I1** (row D5 only):

```bash
u state stub > "$L/I1-red-r2-blobs.txt" 2>&1; grep -q BAD "$L/I1-red-r2-blobs.txt" || { run I1-red-r2 $TEST $(u classes RED); save RED I1-red-r2; }
```

### I2 — The story's fix, and the whole suite (run 3)

```bash
{ u fix; echo "fix-exit=$?"; git diff --numstat -- $CODE; } > "$L/I2-suite-blobs.txt" 2>&1
grep -q "^fix-exit=0" "$L/I2-suite-blobs.txt" && { run I2-suite $TEST :app:jacocoTestReport; save FIXED I2-suite; known; cov I2-suite && newm I2-suite; }
```

Expected: only `ok`; `fix-exit=0`; the numstat pairs of section 4, "after U"; `exit=0`; **`files=117 tests=1163 failures=0 errors=0 skipped=2`**; `RESULT run=FIXED cases=72 expected-failures=0 matches`; `failed tests: 0`; the coverage of "Coverage" below, column "fixed"; **`RESULT newmissed none beyond the expected`, `newmissed-exit=0`**.

**Repeat of I2** (rows D5, D16). The tree is changed already; `u fix` is not called:

```bash
u state fixed > "$L/I2-suite-r2-blobs.txt" 2>&1; grep -q BAD "$L/I2-suite-r2-blobs.txt" || { run I2-suite-r2 $TEST :app:jacocoTestReport; save FIXED I2-suite-r2; known; cov I2-suite-r2 && newm I2-suite-r2; }
```

### I3 — B57: red for BUG-057's part (run 4)

```bash
{ u b57tests $PL; echo "b57tests-exit=$?"; } > "$L/I3-b57red-blobs.txt" 2>&1
grep -q "^b57tests-exit=0" "$L/I3-b57red-blobs.txt" && { run I3-b57red $TEST $(u classes B57-RED); save B57-RED I3-b57red; }
```

Expected: only `ok`; `exit=1`; `RESULT run=B57-RED cases=30 expected-failures=3 matches`: C1 with its message, and the two edited tests, whose lists now expect the second `openFolder` that the code does not make yet.

**Repeat of I3** (row D5 only):

```bash
u state b57tests > "$L/I3-b57red-r2-blobs.txt" 2>&1; grep -q BAD "$L/I3-b57red-r2-blobs.txt" || { run I3-b57red-r2 $TEST $(u classes B57-RED); save B57-RED I3-b57red-r2; }
```

### I4 — B57: the part's fix, and the whole suite on the complete change, before any injection (run 5)

```bash
{ u b57fix; echo "b57fix-exit=$?"; git diff --numstat -- $CODE; } > "$L/I4-suite-blobs.txt" 2>&1
grep -q "^b57fix-exit=0" "$L/I4-suite-blobs.txt" && { run I4-suite $TEST :app:jacocoTestReport; save $END I4-suite; known; cov I4-suite && newm I4-suite; pris I4-suite; }
```

Expected: only `ok`; `exit=0`; **`files=118 tests=1164 failures=0 errors=0 skipped=2`**; `RESULT run=FINAL cases=102 expected-failures=0 matches`; `failed tests: 0`; the coverage of the column "end"; `RESULT newmissed none beyond the expected`; `pristine-exit=0`. (Without the part: I3 and I4 go, and `pris I2-suite` follows I2.)

**Repeat of I4** (rows D5, D16); `u b57fix` is not called:

```bash
u state final > "$L/I4-suite-r2-blobs.txt" 2>&1; grep -q BAD "$L/I4-suite-r2-blobs.txt" || { run I4-suite-r2 $TEST :app:jacocoTestReport; save $END I4-suite-r2; known; cov I4-suite-r2 && newm I4-suite-r2; pris I4-suite-r2; }
```

### I5 — Injections M-1 to M-12 (runs 6 to 17), each in one call of its own

```bash
inj M-1
```

Expected each time: only `ok`, `APPLIED M-n`, `RESTORED`, `restore-exit=0`; `exit=1`; `RESULT run=M-n cases=… expected-failures=… matches` with the numbers of section 6; `judge-exit=0`. After an interrupted call the first command is `u restore "$WORK"`.

**Repeat of an injection's run** (row D5 only; a set that does not match is row D4 and has no repeat by the developer; M-14's second run, `M-14-a2`, is Amendment A2's, not a repeat): `inj M-1 M-1-r2`. The fault is applied and restored again, and the files of the first run stay.

**End of session 1.** The log holds: `START`; the blobs; the totals of I0 to I4; the coverage of I0, I2 and I4; one line for each injection; each repeat with both runs' names; rows that fired. `./gradlew --status` shows no daemon `BUSY`. If the session has to end earlier: after I1, after I2, after I4 or between two injections, never elsewhere.

### Session 2 (runs 18 to 35)

**Its first part ran with the plan and the tool of Amendment A1** (tool blob `36f0258c0b27e45da08403633f5e752358f13ea2`): the check `S2-check`, M-13 (run 18, `matches`) and M-14 (run 19, which did not match the set of A1; row D4; Amendment A2). Its check was:

```bash
{ git rev-parse HEAD; git status --porcelain --untracked-files=all -- $CODE; git hash-object --no-filters $TL/u088.py; u state $ENDSTATE; echo "state-exit=$?"
for i in $(seq 1 12); do echo "M-$i $(grep -h '^RESULT' $E/M-$i.txt $E/M-$i-r2.txt 2>/dev/null | tail -1)"; done; ./gradlew --status; } > "$L/S2-check.log" 2>&1; san "$L/S2-check.log" $E/S2-check.txt; cat $E/S2-check.txt
```

Expected then, and found: `START`; under `app` and `k9mail-vendored` the lines of section 8, "Files", and nothing else; the tool's blob; only `ok`, `state-exit=0`; twelve `matches`; no daemon `BUSY`.

**Its second part (runs 20 to 35), after Amendment A2.** `START` is `9129eeda` (`evidence/I0-start.txt`); the brief names the HEAD, which is `START` or a commit after it that holds this plan. The tree is at the state `final`, and the pristine copies lie in the same work folder as before. **First the tool is taken out of this plan again, in place of the old file** (the old tool stays readable in Git: it is the tool of the plan at `START`); then the check; no Gradle run before both are as expected:

```bash
py -c "
import re, sys
t = open(sys.argv[1], encoding='utf-8', newline='').read().replace('\r\n', '\n')
b = re.search(r'^#### T-1 .*?^\x60{3}python\n(.*?)^\x60{3}$', t, re.S | re.M).group(1)
open(sys.argv[2], 'wb').write(b.encode()); print('written')
" $PL $TL/u088.py
{ git rev-parse HEAD; git merge-base --is-ancestor 9129eeda HEAD; echo "ancestor-exit=$?"; git diff --name-only 9129eeda HEAD -- $CODE; echo "changed-since-start"
git status --porcelain --untracked-files=all -- $CODE; git hash-object --no-filters $TL/u088.py; u state $ENDSTATE; echo "state-exit=$?"
for i in $(seq 1 14); do echo "M-$i $(grep -h '^RESULT' $E/M-$i.txt $E/M-$i-r2.txt $E/M-$i-a2.txt $E/M-$i-a2-r2.txt 2>/dev/null | tail -1)"; done; ./gradlew --status; } > "$L/S2b-check.log" 2>&1; san "$L/S2b-check.log" $E/S2b-check.txt; cat $E/S2b-check.txt
```

Expected: `written`; the HEAD the brief names; `ancestor-exit=0`, and nothing before `changed-since-start` (no file of the code folders was committed since `START`); the 24 lines of section 8, "Files", and nothing else under `app` and `k9mail-vendored`; **the tool's blob `4b7d489be9cc7253c5c8af7facc7c0f2c3388517`**; 24 lines `ok`, none `BAD`, `state-exit=0`; thirteen `matches` (M-1 to M-13) and, for M-14, the line of its first run, `RESULT run=M-14 cases=62 expected-failures=1 DOES NOT MATCH`; no daemon `BUSY`. Anything else is row D1.

**M-14's second run, under a name of its own (run 20):**

```bash
inj M-14 M-14-a2
```

Expected: only `ok`, `APPLIED M-14`, `RESTORED`, `restore-exit=0`; `exit=1`; one line `ok  failed … afterARefusal_theNextUploadUsesTheSameConnection` with "words the server has read as commands and that are none of IMAP's"; 23 lines that begin `may passed` or `may failed`, each with its reason; 38 lines `ok  passed`; no line `BAD`; five lines `class … error stream: n times IndexOutOfBoundsException`, with `0 times` for `RefusedBackupResultTest` and `RefusedBackupScreenTest`; **`RESULT run=M-14 cases=62 expected-failures=1 may-fail=23 of-them-failed=n matches`** with n from 0 to 23; `judge-exit=0`. **No n is a stop, and no test of the 23 is a finding, whichever of them fail** (section 6). A `BAD` line, or a result that does not match, is row D4 again.

The call writes only files whose names begin `M-14-a2` (`evidence/M-14-a2.txt`; in the work folder `M-14-a2.log`, `M-14-a2-run.txt`, `M-14-a2-blobs.txt`, `M-14-a2-all.txt`). **The files of the first run stay as they are** (`evidence/M-14.txt` and the four in the work folder). A repeat by row D5 is `inj M-14 M-14-a2-r2`. **The log names both runs:** run 19, `M-14`, judged by the set of A1, which was wrong (`DOES NOT MATCH`, row D4, Amendment A2); run 20, `M-14-a2`, judged by the set of A2, with its n, the tests of the 23 that failed, each with the first lines of its text, and the five counts.

Then `inj M-15` to `inj M-29`, one by one (runs 21 to 35), as planned.

### Session 3 (runs 36 to 51)

The check of session 2's second part **without its first command** (the tool's file stays; its blob is checked), under the names `S3-check` and with `seq 1 29`. Expected as there, with 29 `matches`: the line of M-14 is that of its second run, taken from `M-14-a2.txt`, and it ends `may-fail=23 of-them-failed=n matches`. Then `inj` for `M-30` to `M-36` (runs 36 to 42), for `MB-1` (run 43, **B57**), for `R-51-5`, `R-49-3`, `R-49-4`, `R-49-5`, `R-86-13` (runs 44 to 48) and for `R-49-14`, `R-49-16` (runs 49 and 50, **B57**). `R-86-13` takes longer: the bench waits for its limits. **`R-49-14` rests on a race with about 0.48 s of room** (section 6): if its one test passes, the run does not match, which is row D4; the report then names the test's time.

### I6 — End (run 51)

```bash
u state $ENDSTATE > "$L/I6-gate-blobs.txt" 2>&1; grep -q BAD "$L/I6-gate-blobs.txt" || { run I6-gate $GATE; save $END I6-gate; known; cov I6-gate && newm I6-gate; }
```

**Repeat of I6's gate** (rows D5, D16):

```bash
u state $ENDSTATE > "$L/I6-gate-r2-blobs.txt" 2>&1; grep -q BAD "$L/I6-gate-r2-blobs.txt" || { run I6-gate-r2 $GATE; save $END I6-gate-r2; known; cov I6-gate-r2 && newm I6-gate-r2; }
```

Then, once, after the gate run that passed:

```bash
# the change record's close-out: its code searches, here on the end state
{ q() { echo "--- $1"; git grep --untracked -nF -- "$1" -- $2; echo "lines=$(git grep --untracked -hF -- "$1" -- $2 | wc -l)"; }
M=app/src/main; V=k9mail-vendored
q 'NegativeImapResponseException.RefusedAppend' "$M $V/src"; q 'catch (e: MessageRefusedException)' $M; q 'new MessageRefusedException(' $M
q 'REASON_MESSAGE_REFUSED' $M; q 'KEY_REFUSED_KINDS' $M; q 'KEY_REFUSED_TEXT' $M; q '"backup_refused_"' $M; q 'status_refused_details' app/src/main/res
q 'RefusedBackupException(' $M; q 'retryOrGiveUp(' $M; q 'attempt.endPass(' $M; q 'attempt.begin' $M; q 'U-088' $V/NOTICE
echo "--- BUG-057's part"; q 'BUG-057' $M; q 'transport.openFolder(' $M/java/com/zegoggles/smssync/service/BackupWorker.kt
echo "--- other languages"; git grep --untracked -lF 'status_refused_details' -- 'app/src/main/res/values-*'; echo "other-languages-end"
echo "--- not touched"; git diff --numstat -- sdlc/artifacts/design sdlc/artifacts/requirements gradle settings.gradle build.gradle app/build.gradle app/src/main/AndroidManifest.xml $M/java/com/zegoggles/smssync/service/RestoreWorker.kt $M/java/com/zegoggles/smssync/service/BackupItemsFetcher.java $M/java/com/zegoggles/smssync/service/BackupQueryBuilder.java $M/java/com/zegoggles/smssync/service/BulkFetcher.java $M/java/com/zegoggles/smssync/service/BackupTurn.kt $M/java/com/zegoggles/smssync/service/WorkerCancellation.kt $M/java/com/zegoggles/smssync/scheduler $M/java/com/zegoggles/smssync/service/state/State.java; echo "not-touched-end"
echo "--- the four pairs"; git diff --numstat -- $V/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java $V/src/main/java/com/fsck/k9/mail/store/imap/NegativeImapResponseException.java $M/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java $M/java/com/zegoggles/smssync/mail/transport/MailTransport.java
echo "--- count A"; for f in mail/transport/RefusalTextTest.kt mail/transport/RefusedKindsTest.kt service/RefusedBackupResultTest.kt activity/RefusedBackupScreenTest.kt service/CancelBeforeUploadTest.kt; do echo "$(grep -c '@Test' app/src/test/java/com/zegoggles/smssync/$f) $f"; done
echo "--- changed"; git status --porcelain --untracked-files=all -- $M $V; } > "$L/I6-cr.log" 2>&1; san "$L/I6-cr.log" $E/I6-cr.txt; cat $E/I6-cr.txt
mkdir -p "$WORK/apk"; cp app/build/outputs/apk/debug/*.apk "$WORK/apk/end-app-debug.apk"
{ sha256sum < "$WORK/apk/end-app-debug.apk"; u state $ENDSTATE; git status --porcelain --untracked-files=all -- $CODE; git diff --numstat -- $CODE
git grep --untracked -h "@Test" -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"; } > "$L/I6-final.log" 2>&1; san "$L/I6-final.log" $E/I6-final.txt; cat $E/I6-final.txt
```

Expected: `exit=0`, `refusal=none`, `files=118 tests=1164 failures=0 errors=0 skipped=2`, `RESULT run=FINAL … matches`, `failed tests: 0`; the coverage of I4; `RESULT newmissed none beyond the expected`. **`I6-cr.txt`** (the counts are those of the scratch clone on the complete change, **run** there again for A1, and those CR-025's close-out asks for): `NegativeImapResponseException.RefusedAppend` `lines=2`; `catch (e: MessageRefusedException)` `lines=1`; `new MessageRefusedException(` `lines=1`; `REASON_MESSAGE_REFUSED` `lines=3`; `KEY_REFUSED_KINDS` `lines=3`; `KEY_REFUSED_TEXT` `lines=3`; `"backup_refused_"` `lines=1`; `status_refused_details` `lines=2`; `RefusedBackupException(` `lines=2`; `retryOrGiveUp(` `lines=6`; `attempt.endPass(` `lines=1`; `attempt.begin` `lines=2`; `U-088` `lines=1`. Under `--- BUG-057's part`: `BUG-057` `lines=1` and `transport.openFolder(` in `BackupWorker.kt` `lines=2` (without the part: 0 and 1). Nothing between `--- other languages` and its end, nothing between `--- not touched` and its end. **Under `--- the four pairs`: `3 2`, `43 1`, `19 3` and `8 5`** (CR-025, Z-4). **Under `--- count A`: 10, 12, 20, 5 and 1.** Under `--- changed`: the lines of section 8, "Files", for `app/src/main` and `k9mail-vendored`. `I6-final.txt`: the hash; only `ok`; the numstat pairs "at the end"; `1164` (without the part: `1163`). The checks read the working tree; after the commit the orchestrator repeats the searches with `<end>` and runs AC-11's `git diff --name-only <start> <end>`.

### Coverage

**Counted by the plan review with JaCoCo 0.8.16's own analyser** on the classes compiled from this plan's first text, the gate's class filter applied (a class whose file name holds "Test" is left out: the two `BackupWorker$TestableBackupWorkerFactory…` classes do not count, and the scripted server, a test helper without "Test" in its name, does). **Amendment A1 changes comments, one javadoc and classes of the tests whose names all hold "Test":** the line tables of the counted classes are the same before and after it (**run** for A1 with `javap` on both; not with JaCoCo). **Derived:** which lines the tests run.

| Package | I0 | fixed (I2) | end (I4, I6) | The files' lines (I0 → fixed → end) |
|---------|----|-----------|--------------|--------------------------------------|
| `service` | 1535 of 1697, 162 missed | 1599 of 1759, 160 missed | **1601 of 1761, 160 missed** | `BackupWorker.kt` 200 → 260 → 262 (22 of them `BackupAttempt`); `WorkerRetry.kt` 4 → 5; `BackupCursors.java` 44 → 45. Two lines that are missed today are run now: the calendar entry of a call (W18) and the second pass that finds nothing (W20) |
| `mail.transport` | 325 of 367, 42 missed | **368 of 410, 42 missed** | the same | `MessageRefusedException.java` 28; `ScriptedImapServer.kt` 77 → 88; `K9MailTransport.java` 247 → 251 |
| `preferences` | 490 (or 485) of 583 | **508 (or 503) of 601** | the same | `DataTypePreferences.java` 145 → 163 |
| `service.exception` | 15 of 19 | **20 of 24** | the same | `RefusedBackupException.java` 5 (S1 reads its `errorResourceId()` through the state) |
| `activity` | 390 to 420 of 1023 | 404 to 436 of 1037, by timing | the same | `MainViewModel.kt` 144 → 148; `StatusPreference.java` 297 → 307. BUG-045's thirty lines depend on timing; the tool knows them by their text at `START` and takes them as expected. S4 also runs two lines of a failed restore's mapping that are missed today |
| `mail` | 600 of 746 | the same | the same | no change |

**How a difference is judged** (row D9). **Another total than stated** for `service`, `mail.transport`, `preferences`, `service.exception` or `activity`, or another `lines=` in a `FILE` line, **is a stop.** **The missed count is the second stop row:** `service` must miss 160 lines, `mail.transport` 42, `preferences` 93 or 98, `service.exception` 4; fewer is no stop. **`newm` must print "none beyond the expected"**, at I2, I4 and I6: it compares, by their text, the missed lines of the ten changed files at the baseline and afterwards, so a new line that no test ran to a normal return is named. (JaCoCo reports a line as missed when each of its executions ends in an exception thrown from its call. The new lines that a test leaves by an exception, the upload inside the `try`, the two checks for a cancellation and `rethrowIfCancelled` in the catch, each return normally in other tests: K1, W13, W1. The plan review read the same.) `activity` is judged by `newm` alone, not by its covered count. No floor and no build file changes; every package stays far above its floor (70 % for `service*` and `mail*`, 10 % for `activity`).

## 8. The Implementation Log, the Scan, the Files

**The log** (`$W/implementation-log.md`) says: `START`, blobs, totals, coverage with the `PACKAGE` and `FILE` lines, the hash of the saved APK, the table of the Gradle runs with their times and verdicts, rows that fired, **the three new preference keys by name** (`backup_refused_SMS`, `backup_refused_MMS`, `backup_refused_CALLLOG`; AC-11), the added tests by name (47, and C1), the removed ones (none; one is renamed), **the test-side classes and whether their names hold "Test"** (all new ones do: `RefusalTextTest`, `RefusedKindsTest`, `RefusedBackupResultTest`, `RefusedBackupResultTestKt`, `RefusingTestTransport`, `RefusedTestAttempt`, `RefusedBackupScreenTest`, `CancelBeforeUploadTest`; the scripted server does not and is counted, with 11 new lines); every test with its label and what became of it; then, in three lists:

- **Shown by a probe that was seen failing:** each criterion with the runs in which its tests failed (the red run and the injections of section 6).
- **Rests on a guard:** K4, K8a to K8d, W2, W5, W8, W10, W14, W15, W18, X8, X9, X10, S4, each with the injection under which it was seen failing (A1: none is left without one). If a planned failure did not come, it stands here with its row.
- **Only read, derived, compiled or run outside the app, and run by nobody as a test** (in the contracts' words where they have them: CR-025's close-out texts Z-3 and Z-6, its hand-over 1 (e)):
  - that the waiting entries of a refused kind use a limit per backup up (limit (1) of CNTR-MODERNIZATION-004's bullet);
  - of limit (2), that a stop by the system raises the attempt count; the limits (3) to (7);
  - that a kind which is switched off keeps its mark;
  - a second pass that ends in success after a first pass that had noted a refusal;
  - **that a mark stays when its kind was gone through and the pass then ended on another failure; that the marks are read after the wait for a turn** (the two clauses of "The marks" that Z-3 does not yet name: section 11);
  - what the screen shows between the attempts of a `MANUAL` backup that met a connection error; after a second tap; after a rotation; on a reopened screen (the depth check's readings: 3.6);
  - what WorkManager does with the failure and the attempt count of periodic work, and that a replacement starts at attempt 0 (read by the depth check in 2.9.1's class files; the story's F-8, F-9);
  - a refusal by a real mail server: what it writes, and in which character set; a text beyond Latin-1, or one sent as UTF-8, as a server sends it; a user name outside ASCII;
  - every way into the known gap "the same date"; the restore of the known gap "a message the server refuses every time";
  - that the adapter hands out the folder it has, so that the second `openFolder` of BUG-057's part sends nothing (read by three gates); BUG-057's part with real sockets;
  - the cost of a server that refuses for ever, for each schedule (the depth check's reckoning, its section 3);
  - anything of a refusal on a device.

**In these words, in the log and in the QA record:**

- "AC-1 to AC-3: shown by tests against a scripted server on the loopback address, unencrypted, with a login by `LOGIN`. Rows 6 and 7 of AC-3 with a transport double. No refusal by a real mail server was seen."
- "AC-2: watermark, record, marks and the published counts of a refused run are shown by tests (the counts in two tests, for a refused SMS with one row behind it)."
- "AC-5: the type and the filter are shown by tests; the table of AC-5 was also run on the library's parser outside the app. Text that is not ASCII comes out as the library reads it, one character for each byte (the story's limit 5). A space of Unicode's class Zs is treated as a space, which the story's list does not name. No surrogate pair is split; a letter and a combining mark behind it can be. A user name with characters outside ASCII is not found in a text sent as UTF-8, and a name written in another form is not found (ruling 223 (4))."
- "AC-7: shown by tests of the real status row under Robolectric. A rotation, a reopened screen and a process that has died are read, not run. After a process death the reason is not shown again (the story's limit 6). After a second tap the row keeps the earlier refusal's sentence until the new backup publishes its first state; the first work the screen can see is the new one (read in WorkManager 2.9.1's class files by the depth check, not run)."
- "AC-8: the new assertion allows the commands of IMAP and of its common extensions, not the exact set the library sends; it was seen failing under M-14, in both runs of that injection (runs 19 and 20). Under that fault the scripted server ends a connection at the text's empty line, and an upload the server refuses can then end as an I/O error: 23 tests may fail or pass in that run, and n of them failed in run 20 (one, X5, in run 19)." (With the n of `M-14-a2.txt`; if its run matched.)
- "AC-12: a regression check only. The refusal itself cannot be shown: it needs a mail server that refuses on purpose."
- **B57:** "BUG-057, AC-1: built with this story. Shown with a transport double: a run that is cancelled while its folder is being opened uploads nothing. Not shown with real sockets or on a device. BUG-057's criteria 2 to 4 are not built; an upload that itself lasts longer than the grace of 2 s is still cut."
- For the working assumptions: "Built on WA-1 to WA-5 as the story has them; none was answered by the product owner before the build." (Or what the brief says.)

Last:

```bash
grep -rnE '[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+\.[A-Za-z]{2,}|Users[/\\]|AppData' $W/implementation-log.md $E --exclude-dir=tools; echo "scan-exit=$?"     # 1 = nothing found
grep -rnE 'scan|START' $W/implementation-log.md $E --exclude-dir=tools | grep -c "implementation-log.md"     # above 0: the scan's form reads the log
grep -rc '^RESULT' $E --exclude-dir=tools | grep -vc ':0$'     # above 0: the scan's form reads the evidence too
command ls -1 $TL     # u088.py only
```

(The tests name a message by `<date@test>`, which the first search would take for an address if an evidence file held it. The tool prints six lines of a failure at the most; if the scan finds such a line, row D10.)

**Files.** Under `app/src/main` and `k9mail-vendored`, 14 paths: ` M` for `Folder`, `Neg`, `k9mail-vendored/NOTICE`, `Adapter`, `Port`, `BW`, `Retry`, `Cursors`, `Marks`, `VM`, `Row`, `app/src/main/res/values/strings.xml`; `??` for `Refused` and `service/exception/RefusedBackupException.java`. Under `app/src/test`: ` M` for `ScriptedImapServer.kt`, `RefusedAppendTest.kt`, `HungConnectionTest.kt` and, **B57**, `LateVisibleSmsBackupTest.kt`, `LateVisibleSmsRegressionTest.kt`; `??` for `RefusalTextTest.kt`, `RefusedKindsTest.kt`, `RefusedBackupResultTest.kt`, `RefusedBackupScreenTest.kt` and, **B57**, `CancelBeforeUploadTest.kt`. **For the orchestrator's commit:** these; `$W/implementation-log.md`; `$TL/u088.py`; the evidence files `I0-{start,gate,coverage,missed}.txt`, `I1-red.txt`, `I2-suite.txt`, `I2-suite-{coverage,missed,newmissed}.txt`, `I3-b57red.txt`, `I4-suite.txt`, `I4-suite-{coverage,missed,newmissed}.txt`, `pristine.txt`, `M-1.txt` to `M-36.txt`, **`M-14-a2.txt`**, `MB-1.txt`, `S2-check.txt`, **`S2b-check.txt`**, `S3-check.txt`, the seven `R-….txt`, `I6-gate.txt`, `I6-gate-{coverage,missed,newmissed}.txt`, `I6-cr.txt`, `I6-final.txt`. **And, for each step that was repeated, the files of its second run beside those of its first:** `I0-r2-{gate,coverage,missed}.txt`; `I1-red-r2.txt`; `I2-suite-r2.txt` with `I2-suite-r2-{coverage,missed,newmissed}.txt`; `I3-b57red-r2.txt`; `I4-suite-r2.txt` with its three; `M-n-r2.txt` (for M-14's second run `M-14-a2-r2.txt`); `I6-gate-r2.txt` with its three. A first run that failed has no coverage files.

## 9. Decision Table (every row is binding; no row is a repair)

| Row | Observation | What the developer does |
|-----|-------------|-------------------------|
| D1 | At I0 or at a session's check: another HEAD than expected, another blob (the tool's included), another count, a change under `CODE` since `0846512f`, CR-025 not `implemented`, **one of the five documents with another blob than start condition C2 names, or a line before `documents-end`**, a story of C5 not `done`, another WorkManager version, a daemon `BUSY`, or a sign that another work item is being built. **At the check `S2b-check`:** another tool blob than this plan states, `ancestor-exit` other than 0, a line before `changed-since-start`, or a line of M-1 to M-13 without `matches` | Stop and report |
| D2 | A gate or the suite fails (a compiler or lint message included), or another total of tests | Except in D5 and D16: stop and report. A failing **existing** test is a stop, never an edit (AC-10) |
| D3 | The red run, of the story or of BUG-057's part, does not match: a test that must fail passes, a guard fails, another message or value | Except in D5: **stop and report** the case and its text. Nothing is adjusted: no test, no wait, no limit, no code, no expected set. A test with several asserting lines (W19 has nine states) stops at its first difference: the report names that line, and that the lines behind it were not reached |
| D4 | An injection or a run-again does not match | It is restored already (check with `u state $ENDSTATE`). Stop and report; no repeat. **No difference, and no row:** a test of a run's may-fail set that fails, or that passes (M-14's 23; the tool prints `may`) |
| D5 | The only extra failures are class-level ones with no test case run and "Couldn't create lock file … `.robolectric-download-lock`" | Not conclusive: infrastructure. **The step's "Repeat" command of section 7, once** (for an injection: `inj M-n M-n-r2`); never the step's first lines again. A second occurrence is a stop |
| D6 | The tool prints `BAD`, or one of its commands fails | Stop and report. Nothing else runs; never by Git |
| D7 | `refusal=YES`, or a dependency's verification fails | The session ends at once |
| D8 | A log without `exit=`, a run that reaches the 600000 ms, or the shell or a tool ends without a visible reason | With a fault injected first `u restore "$WORK"`, once `./gradlew --status` shows no `BUSY` daemon. Then stop, no second try, report |
| D9 | Coverage: another total than section 7 states for one of the five packages, or another `lines=` in a `FILE` line; a package's missed count above the stated one; `newm` with a text beyond the expected, at I2, I4 or I6; a floor that fails | Stop and report. **No stop:** `activity`'s covered count inside its range, and its missed lines inside the thirty the tool knows; fewer missed lines |
| D10 | `sanitize.py` refuses, or the scan finds a line | Leave the file out, stop and report the line numbers |
| D11 | In a run that must pass: a failure text "the turn was still taken", "fixture:", "has not ended within", **"has ended within"** (the screen tests' wait of 30 s ran out), "still runs", "no result" or `TimeoutCancellationException`; or one of the new classes takes more than 60 s | Stop and report the text and the times; no repeat |
| D12 | A test passes in one run and fails in another on the same code | Stop and report: a finding, also if a repeat would pass. The exception is D16. **A second exception (A2):** the 23 tests of M-14's may-fail set, between the two runs of M-14 and between a run and its repeat |
| D13 | The brief names no work folder | Ask; start nothing |
| D14 | A failure text "Cannot connect to host", "Unable to connect", "Address already in use" or another socket error at the first command; or every test of X or K takes 30 s | The loopback connection is blocked or does not answer as read (endpoint security?). Stop, no second try, report the text and the times |
| D15 | **Any other difference from an "Expected" paragraph:** another numstat pair, another `lines=` in `I6-cr.txt`, a line between `--- not touched` or `--- other languages` and its end, another `cases=` | Stop and report |
| D16 | A whole-suite run (I0, I2, I4, I6) whose **only** failed test is `AuthPreferencesTest.u035_oauth2User_notLoggedOut_tokensAvailableAfterMigration` with `expected: oauth2-access` and `but was : null` (`known` prints "only the known timing fault") | The known timing fault of BUG-039, item 11. **The step's "Repeat" command of section 7, once:** it runs under the name with `-r2`, the first run's files are kept and named in the log, and the tool's edit steps are not called again. After a repeat of I0 the baseline is `BASE=I0-r2`. A second occurrence, any other failed test beside it, or another message: stop and report. **It is never counted in an injection's verdict:** those runs do not execute its class |
| D17 | The product owner answers a working assumption or BUG-057's question during the build, otherwise than the plan builds | Stop at the end of the call in flight (restore first) and report: the plan is amended, nothing is adapted by the developer. The contracts already hold the texts of the assumptions and of BUG-057's part: a correction of CR-025 follows the amendment (for the part: its eight Q texts) |

## 10. Device: a Regression Check Only (the orchestrator's, after the reviews)

Inside the owner's allowance for the virtual device (decision appendix, Record 20, PO-G; ruling 196): app settings are changed through the app and put back; no system setting, no permission, no file or stored value of the app from outside, nothing uninstalled, no app data cleared. The APK is the one of I6, by its hash. `adb shell sync` and a wait before the emulator is stopped.

| Step | What it shows | What it does not show |
|------|---------------|-----------------------|
| 1. A manual backup with something to back up | "Done" with its count; the log has "backup complete" and no line "the mail server refused a message" | — |
| 2. A second manual backup at once | "Done", no items: the first left no mark and no held-back kind (the marks are not read from outside: by the result only) | — |
| 3. **B57.** A manual backup with at least one new message, "Stop" within the first second after the tap on "Backup", while the first message's folder is being opened (BUG-049's check measured the whole pass, opening and upload together, at 2.1 to 3.0 s). Three tries. Then a manual backup: its count. **Read in the device log for each try, by the lines the app writes** (the build is the debug one; read in the code, not run): the time of the tap on "Stop" is the line "WorkManagerCancelCollector: Cancel received, cancelling MANUAL" (with "user requested cancel" just before it); "BackupWorker: sending 1 … message(s) to server." is written when a message is converted, before its folder is opened; "watermark advanced for …" or "append confirmed for …" is written when its upload has been recorded; "BackupWorker: run cancelled" ends the run. **Where the tap fell:** no "sending" line before the cancel: *before the pass* (or in its conversion); a "sending" line before the cancel and neither a watermark line nor a warning after it: *before the check*; a watermark or "append confirmed" line after the cancel: *after the check* (the upload ended inside the grace). **A try with the warning "exception while the run was being cancelled" is recorded as "not told":** the line does not tell an opening that the close cut from an upload that it cut. The code writes no line at the check itself | Under the real WorkManager and the owner's server: whether a cancel that comes before the new check ends the run with no upload begun (no line for a stored message after the cancel, and the next backup takes the message). Each try is recorded with the time of the tap, where the tap fell by the rule on the left, and whether a line for a stored message follows the cancel (CR-025, Y-4) | That no second copy arises: the mail account's label is not read, and one message in it would be no proof for other timings. A try whose tap falls after the check shows the grace as BUG-049's check did, nothing new |
| 4. The idle row after step 1 | "Last item backed up" with the date of the newest item (WA-2, unchanged code) | — |

**Can any step show a refusal without disturbing the owner's account? No.** The owner's server takes every message the app has sent so far. A refusal on purpose would need a message the server must refuse (its size limit, or a mailbox filled to its quota): that either writes a made-up message of tens of megabytes into the phone's message store from outside, which the allowance excludes, and uploads it if the server takes it after all, or fills the owner's mailbox. A second, scripted server would need the account settings changed to it and an unencrypted or self-signed connection, and it would receive the owner's messages. None is planned. **The record says so and claims nothing about a refusal** (AC-12).

## 11. Contracts and Approved Texts: CR-025

This plan edits no approved document. **CR-025 has applied these changes in its own words** (`implemented` at `44c94c51`): CNTR-MODERNIZATION-007 is v5, CNTR-MODERNIZATION-004 is v8, CNTR-MODERNIZATION-006 stays v1 and is amended in place, and DES-MODERNIZATION-005 and -009 have their rows. **Where this plan's first text proposed a sentence and the record differs, the record governs** (its section "Against the plan's proposed texts"). The 19 proposed rows are no longer given here; they stand in the plan's first text (blob `f29fe1f8`). The notes of open code in the five documents say "until story U-088 is done"; the build makes them true.

**Contract gate.** The story's three contracts are `approved`. The story crosses the mail port (a new exception subtype and what a throw of it means), the worker's result (a new reason and two keys) and the screen's state (a new exception in the error state); CR-025 documents all three, and no other boundary is touched: no port operation, no signature, no `BackupType`, no `SmsSyncState` value, no scheduler operation. **The contract verification held 167 sentences of the three contracts, as CR-025 left them, against the planned code and found none untrue** and nothing that a contract forbids; Amendment A1 changes no behaviour of that code.

### What CR-025 did otherwise than the first text proposed

| First text, row | CR-025 | What the record says otherwise, and what this plan now says with it |
|-----------------|--------|---------------------------------------------------------------------|
| 1, the hierarchy | E-3 | Taken. Added: `getCause()` holds the command and the whole reply and is not for display; who consumes the type |
| 2, the translation table | E-4 | Taken; the generic row reads "every refused command but a message's `APPEND`, the search for a new message's id included" |
| 3, Rule 6, "Throw" | E-10 | Widened: every final, tagged reply to an `APPEND` that is not `OK` counts, also one with another status word than `NO` or `BAD`; no other operation of the port throws the type; a reply that cannot be read and a refused login are named |
| 4, "The server's reason" | E-11 | "Cut so that it has at most 200 and ends in an ellipsis; no surrogate pair is split" in place of "cut to 200 … never inside a character"; the order of the three steps; Zs; **two stated limits of the user name.** The filter's javadoc (F-1) and 3.4 say the same now |
| 5, the gap "refuses every time" | E-12 | "Every backup that comes as far as the message offers it again", with three limits beside "no other kind": the limit per backup, a restore or a Skip beside a held-back SMS, and that only a refused `APPEND` lets a run go on |
| 6, the gap "the same date" | E-13 | The record's author read both queries in `BackupQueryBuilder.java`. **A third way without a throw:** a run that is cancelled between two entries of one date. What a refusal does in this gap, with the mark that goes |
| 7, the example | E-14 | Taken as a comment |
| 8, version and changelog of CNTR-MODERNIZATION-007 | E-5 to E-9, E-15 | Taken; the policy's "a `State` update" is answered: `State` is not edited |
| 9, CNTR-MODERNIZATION-004, the new bullet | G-6, G-7, G-8 | **Not taken as worded, in five points.** (a) "A pass in which a kind was refused never ends in `Result.success()`. A run can still return it in one case …": the first text said it of a run, which was untrue of its own code. (b) "While the run's job is active". (c) Another failure "decides the result of the run as it does in a run without a refusal". (d) A mark "is removed when a pass that ended without another failure has gone through the kind". (e) The three keys by name. Added: when the marks are read; that a kind which is switched off keeps its mark. **The head, 3.1 to 3.3 and the comments U-13, U-14, U-17, N-4 and N-10 say (a) and (d) so now** |
| 10, a cancelled job | G-9 | Taken. One old sentence is corrected that the first text did not name: "In the second pass every `MailException` reaches that catch" is untrue of a refused message. Added: the marks written before a cancel stay |
| 11, the known gap | G-10 | "The reason of every other failure is only compared" in place of "is not read" (`failureOf` reads it to compare it). The gap now ends: "story U-089 is to change that for automatic backups. No story owns the rest of this gap." |
| 12, CNTR-MODERNIZATION-006 | J-3 | Taken, with who emits the state and the limits 6 and 8 |
| 13, the versions | G-2 to G-5, G-11 to G-13; J-2 | Taken |
| 14, DES-MODERNIZATION-009 | L-3, and L-2, L-4 | Taken; two rows more, found in the record's searches |
| 15, DES-MODERNIZATION-005 | O-2, O-3, O-4 | Taken. **At the close the design's row names four test classes, not three** (Z-9: `RefusalTextTest`, `RefusedKindsTest`, `RefusedBackupResultTest`, `RefusedBackupScreenTest`; 10, 12, 20 and 5 tests, 47 together) |
| 16 (B57), Rule 9: the further check | Q-1 | "An upload is therefore part of that rest only for a cancel that comes after this check, and an opening of a folder that itself outlasts the 2 s is cut before an upload has begun." |
| 17 (B57) | Q-2, Q-3 | "That measurement is of the whole pass, the opening of the folder and the upload together": the first text read it as a measurement of the opening |
| 18 (B57), "it is not built" | Q-4 | "It is part of v8 (BUG-057, AC-1; not in the code until story U-088 is done with that part)" |
| 19 (B57), CNTR-MODERNIZATION-007, "Rule 6 stands" | Q-6, Q-7 | Taken |
| "Checked and not untrue" | G-7, G-9, E-16; L-2, L-4 | **The list was too short.** The record found three more sentences untrue after the story: CNTR-MODERNIZATION-004, "as every mail failure there does" and "In the second pass every `MailException` reaches that catch"; CNTR-MODERNIZATION-007, Rule 7, "held back as behind a message that the server refuses every time" (a search that is cut is no refusal); and two rows of DES-MODERNIZATION-009 |

**Noted from the contract verification, with nothing to change in the plan:** the two contracts differ in one word (CNTR-MODERNIZATION-004: "in that pass"; CNTR-MODERNIZATION-007's example comment: "for the rest of the run"), which is the record's author's at the close (its O-2); CR-025's search 3 finds Java's form of a construction only, and the adapter's is the one construction in `app/src/main` (its O-6); a reply whose bracket is never closed is no refusal but a reply that cannot be read, as at HEAD (its O-7); the test double delegates the port with `by` and passes `close()` on (its O-4).

### At the close (CR-025's close-out; the orchestrator's)

The record's close-out texts are written already and are applied only if its conditions hold. **This plan meets each of them; where:**

| CR-025 asks for | Where the build shows it |
|-----------------|--------------------------|
| Its fifteen code searches with the counts 2, 1, 1, 3, 3, 3, 1, 2, 2, 6, 1, 2, 1 and, with BUG-057's part, 1 and 2 | `I6-cr.txt` (step I6); **counted on the clone for A1** |
| "Other languages" and "not touched" print nothing, `State.java` included | `I6-cr.txt` |
| Count A: 10, 12, 20, 5 and 1 tests in the five new files; 1164 tests (1163 without the part); 0 failed | `I6-cr.txt`; `I6-final.txt`; `I6-gate.txt`. **A1 adds no test** |
| The numstat pairs `3 2` (`ImapFolder.java`), `43 1` (`NegativeImapResponseException.java`), `19 3` (`K9MailTransport.java`), `8 5` (`MailTransport.java`) | `I6-cr.txt`. **A1's cure of the port's javadoc keeps its count of lines** |
| The log's sentence on AC-1 to AC-3 and on AC-12; the added tests by name | section 8, word for word as in the first text |
| The figures 79, 298, 698 and 696 of probe 2 | section 13 |
| The record of the check on a device: step 1 ("Done"); with the part, step 3 with three tries, each with the time of the tap, where the tap fell and whether a line for a stored message follows; the label not read | section 10 |

**For an addition to the close-out text Z-3** (the contract verification's S-3, cure (b); the orchestrator's): its list "read or derived, and run by nobody" does not yet name two clauses of "The marks" that no test shows: that a mark stays when its kind was gone through and the pass then ended on another failure, and that the marks are read after the wait for a turn. Section 8's third list names both.

**What story U-089 must find** is CR-025's list of that name; hand-over 1 of section 12 has it in the record's words.

## 12. Risks, Scope Concerns, Hand-Overs

### Risks

| # | Risk | Answer |
|---|------|--------|
| R1 | No test of the app was run for this plan; 31 red labels, 16 guards and 44 expected failing sets are derived (41 of them a second time, by the plan review). **One of the 44 was wrong (M-14; Amendment A2); 30 are not yet run** | Every asserting line has its own message; the tool names the first difference; rows D3 and D4 stop. The code and every injection are compiled |
| R2 | The MMS and call rows of K go through the real converter and the harness's provider doubles; this plan has read that `SmsRecordOverlapTest.logLine_lateSms` and `SmsProviderFaultsTest` do the same, not run it. The date header of an MMS is taken for its seconds (`HeaderGenerator.java:78`, read) | The first run of K shows it; a difference is row D3 |
| R3 | The suite has one process-wide turn; a test that leaves it taken hangs later ones | K, W and S start no backup beside the test's thread; C uses the bench and its closing rule |
| R4 | M-14 makes the library write a refused message's text; the scripted server reads its lines as commands and ends that connection's thread at the text's empty line with an unchecked exception (a stack trace in the class's error stream), and closes the socket. **Corrected by A2.** The answer that stood here, "The other tests open new connections (traced, not run)", was untrue: four tests upload again to the same folder, and, beyond that, the library can meet the closed socket while it still writes the text, so every upload that a tagged reply other than `OK` refuses can end as an I/O error | One test must fail (A_SAME: read, and seen in run 19), 23 may fail or pass, 38 must pass (section 6). The mechanism is **read** in the library and the fixture and **modelled** in probe 3; with the real library it was **run once** (run 19). Nobody has run it twice, and what a test of the 23 does is not determined |
| R5 | A known refusal at attempt 0 gives a quiet backup no retry; with the schedule "Never" and no new message nothing tries again, as today | The story's Notes; U-089 tells the owner |
| R6 | A mark that Android's backup carries to a new phone, or that stays after the owner changes the server, takes the quick retries from the first refusal there | The story's limit 7; nothing is lost |
| R7 | `NegativeImapResponseException` is public now: other code could catch the base class and take every refused command for a refusal | One catch in the app, of the nested type; M-5 shows what the tests do against the wider catch |
| R8 | The server's text is shown to the owner inside the app's sentence | Filtered; after "The server says:" and in quotation marks, which a reply can close itself (3.4); plain text; 200 units at most. The user name is taken out with two stated limits (a name outside ASCII in a text sent as UTF-8; a name in another form: ruling 223 (4)). No link, no markup, no format string (S3). Shown to the owner alone, on the owner's own screen |
| R9 | `service.exception` is a package under the floor of `service*` (70 %): 15 of 19 today | The new class's five lines are all run (S1): 20 of 24 |
| R10 | The two changed existing tests of BUG-057's part lock a call list that says `openFolder` twice; a later change that opens once breaks them | They are the ones BUG-057's AC-6 names |
| R11 | `HungConnectionTest`'s refused run counts three connections; if a later test set-up there enables calls, a refused run opens more | Read; H-1 changes one word only |
| R12 | The JaCoCo totals are the plan review's count on this plan's first text; Amendment A1 was checked against them by line tables only | A1 changes no executable line of a counted class (section 7); another total is a stop (D9) |
| R13 | The known timing fault of one existing test meets about one whole-suite run in five; this build has four such runs | Row D16 and the "Repeat" command of each step (the plan review's B-2) |
| R14 | In M-14's run 23 tests show nothing: a fault that only they would catch under that injection is not seen there | M-14 is in the list for AC-8's one assertion, which stays required. Each new test among the 23 must fail in the red run and under another injection (section 6); A2 changes none of those sets |
| R15 | R-49-14's one required failure rests on a race with about 0.48 s of room (the close against the server's reply); a stalled machine lets the test pass | Kept required, and named as timing in section 6 and at session 3; a run that does not match is row D4, and its report names the test's time. Seen once to fail, in BUG-049's build |

### Scope concerns (options and a recommendation each; who rules)

| # | Concern | Options | Recommendation | Who rules |
|---|---------|---------|----------------|-----------|
| SC-1 (**ruled: (a)**, ruling 222 (1)) | **A sixth place of an existing test must change, and the story's list has five:** `HungConnectionTest.kt:221` (BUG-049 added the test after the story was written) expects `retry;` from a refused `MANUAL` run. Also in `RefusedAppendTest.kt`: the class comment (R-1) and one constant for the new assertion (R-9), beside the five places | (a) add them to "Tests that change on purpose"; (b) leave H-1 out: the suite then fails at I2 | (a) | ruled |
| SC-2 (**ruled: (a)**, ruling 222 (2)) | `BackupCursors.java` gets an accessor `queried()`. The story lists the file "only if the plan lets the iterator skip a kind"; the plan does not let it skip, it needs to know which kinds were queried (AC-4 (d), IC-5) | (a) the accessor, three lines; (b) the worker repeats `BulkFetcher`'s arithmetic from the counts and the limit: no file changes, and two places must then agree for ever | (a) | the orchestrator |
| SC-3 (**ruled: (a)**, ruling 222 (3)) | The library's type: `NegativeImapResponseException` becomes public and gets a nested public subclass | (a) as planned: exactly the three vendored files the story lists; (b) a new top-level file for the subclass, the base stays package-private: a fourth file, which AC-11's list does not have | (a) | the orchestrator |
| SC-4 (**ruled**, ruling 222 (4); done by CR-025) | **Versions.** The story's C-9 was written before CR-023: it sends CNTR-004 "to version 7", which it has since | CNTR-004 to v8 and CNTR-007 to v5, CNTR-006 amended in place; or both amended in place without a step | the version steps: a new subtype and new result keys are what U-089 and the library move must find by a version | the orchestrator |
| SC-5 | **WA-4, two consequences the story does not spell out** (3.2): a known refusal gets its quick retries after all when the attempt count is above 0 because the system stopped an earlier start; and a new trigger that replaces a backup waiting for its retry ends the quick retries of a new refusal at once, because the mark is already there | (a) as the story's rule gives it; (b) count "known" by the mark's age or by a stored attempt, which needs a second stored value | (a): both are rare, neither loses anything, and every schedule tries again | **the product owner, with WA-4** |
| SC-6 | **BUG-057's part: the owner has not answered.** | (a) built with this story, as planned; (b) taken out by an amendment before the build: section 3.7 says what goes | (a), by ruling 221 | **the product owner** (the question is asked) |
| SC-7 (**ruled: (a)**, ruling 222 (5)) | The filter also takes Unicode's space class Zs for a space (a no-break space), beyond the story's list Cc, Cf, Zl, Zp | (a) as planned; (b) the story's four classes only: a text of no-break spaces is then shown as a text | (a) | the orchestrator |
| SC-8 (**ruled: (a)**, ruling 222 (5)) | AC-8's new assertion allows 31 command words of IMAP, not "the words the library uses", whose exact set nobody has run | (a) as planned: every word a message's text can put there is still caught; (b) record the library's words in a probe first and allow only those | (a) | the orchestrator |
| SC-9 (**ruled**, rulings 222 (5) and 224 (6)) | M-33 is an injection beyond the story's 32. With A1 so are M-34 to M-36, and X10 and W14 are no longer guards that no injection breaks | as planned, named | — | ruled |
| SC-10 | **The repeat of a refused manual backup after a connection error** (AC-4 (h), last sentence): at the retry, 30 s later, the same message is refused again and the backup ends with the reason. Between the two the screen shows the last progress text (the story's F-8). Built as the story has it | — | — | named for **the product owner with WA-5** |

**Where a working assumption decides something** (so that an answer can be followed):

| | In the code | In the tests and injections | In the texts |
|---|-------------|-----------------------------|--------------|
| WA-1 (the kinds in brackets) | `Row.refusedDetails` (U-28); the two strings (N-12); `KEY_REFUSED_KINDS` is needed for it | S1, S2, S3, S5; M-32 | CR-025: J-3, G-10, O-3 |
| WA-2 (the idle date moves) | no code: `Row:375-388` unchanged | none; device step 4 | — |
| WA-3 (`BROADCAST_INTENT` is quiet) | `endRefused`: the one comparison `backupType == BackupType.MANUAL` (U-17) | W2, W4 (the list `QUIET`) | CR-025: G-8, result (b); O-3; O-4 |
| WA-4 (a known refusal gets no quick retries) | `endRefused`: `isNew`; `BackupAttempt.knownAtStart`; the read in `backUpAtItsTurn` (U-11). **The marks themselves stay needed for nothing else:** if WA-4 is overruled, the marks, `knownAtStart`, W4, W5 to W10, W20 and M-7 to M-9, M-19, M-20, M-25, M-26 go with it, as the story says; `BackupAttempt.goneThrough` stays for IC-5 | W4, W5; M-7, M-8, M-17 | CR-025: G-8, result (c) and "The marks"; O-3; O-4; with them the limits (2), (3), (5) and (6) of G-8 and the mark's sentence in E-13 |
| WA-5 (the connection error decides) | no code of its own: the loop catches one type only, and `fetchAndBackupItems` keeps its catches | K8e, W12, W16; M-21, M-22 | CR-025: G-8, "What the run does", last sentence; G-10; J-3; O-3 |

### Hand-overs

1. **Story U-089.** CR-025's list "What story U-089 must find at the close" governs. In its words: CNTR-MODERNIZATION-004 at v8 with the bullet "A message the mail server refuses" and the changed "Known gap"; the worker's own record of an attempt, `BackupWorker.attempt`, a `BackupAttempt` with `didBackup`, `successful`, `refused`, `goneThrough` and `failedOtherwise`, complete when `doWork` returns a result and silent on an attempt that ends as a cancellation. **Two things about that record:** after a second pass, `refused` and `goneThrough` are those of the second pass alone, so that `successful` can be true although the first pass noted a refusal; and `goneThrough` is filled only when a pass has ended without another failure, so that a kind which was finished before another failure ended the pass is not in it. **The term "gone through" is CNTR-MODERNIZATION-004's: of a pass that ended without another failure.** The constants `REASON_MESSAGE_REFUSED`, `KEY_REFUSED_KINDS`, `KEY_REFUSED_TEXT`; the marks' three keys and three functions. **Story U-089 does not derive the refused kinds from the marks:** a mark can stay one backup longer than the refusal, and a kind that is switched off keeps its mark until Reset or the removal of the account. 1164 tests (1163 without BUG-057's part); the fixtures `RefusingTestTransport` and `RefusedTestAttempt` (which also records the counts a run publishes).
2. **BUG-057:** its AC-1, and of its AC-6 the two edited tests and the two runs again, are built (if SC-6 stands); its AC-5 is met by CR-025's Q texts. Open: AC-2 to AC-4; the device step's three tries.
3. **BUG-052:** unchanged in the code. The story's stated limit 2 stands. CNTR-MODERNIZATION-007's known gap "the same date" now also names a refusal with the mark that goes, the limit per backup, an entry that becomes visible late, and a run that is cancelled between two entries of one date; the last is not among that record's cases, and its planner decides whether it is a further one (CR-025, hand-over 4).
4. **BUG-053:** "hold back by kind" is `holdBack` and the loop's catch. A converter that reports an MMS it cannot read would need a type that the loop treats alike, and CNTR-MODERNIZATION-004's bullet says "after a refusal and after nothing else": that record's change record has to widen the sentence.
5. **BUG-035, item 2:** `retryCursors` is still never closed (`BW`, `handleAuthError`); this story adds two reads of it and no close.
6. **BUG-050:** none of its items; the refused row says no count.
7. **U-073 and the move to the current mail libraries:** the type `RefusedAppend` and its free text are two vendored changes (`NOTICE`); the current upstream library gives no server words for a failed `APPEND` (the story's hand-over 3). Then `MessageRefusedException.getServerText()` is null and the row says "gave no reason"; the type must be kept. The filter then meets real Unicode (X10), and the limit on a user name outside ASCII is to be read again.
8. **The later story on the screen (PO-P):** a restore or a Skip beside a held-back SMS (the story's SC-7); the reason after a process death (limit 6); **a test of a second tap on "Backup" after a refused backup** (the depth check's C-4; not built here by ruling 224 (7)); that the row keeps a refusal which an automatic backup has since cured; a general error for a refusal's result without a kind (the contract verification's C-1; the worker writes no such data).
9. **BUG-039, item 10:** all new test-side classes have "Test" in their names; the scripted server still has not.
10. **BUG-051's accepted limit "the tag is not compared"** (ruling 224 (9); the depth check's O-2, from its run of the library, the same on the last build): a tagged `OK` in place of the go-ahead counts as stored although the text was never sent, and a second go-ahead makes the library send the text twice. A server that keeps to the protocol does neither. Outside this story; the orchestrator's addendum at the close.

**Noted from the depth check's observations, with nothing to build:** a reply's line is read whole whatever its length, and its text stands twice in the library's exception, as at HEAD (O-3); the pass over held-back rows relies on the cursor's move, which fails only when the provider's process has died (O-4); the filtered text is kept in WorkManager's database for a failed `INCOMING` or `BROADCAST_INTENT` backup too (O-7; section 14); the whole message is uploaded at every try (O-8; section 14); a first backup in which every kind was refused leaves no watermark, so the next tap shows the first-backup dialog again, with "Skip" in it, as today after any failed first backup (O-9).

## 13. What Was Tried, and What Is Not Verified

**Run or compiled for this plan** (in a scratch folder outside the repository; no Gradle, no test of the app, no device, no network):

| | What | Result |
|---|------|--------|
| Tool | The plan's tool applied every edit list to a clone (of `70fb7261` for the first text, a fresh one of `44c94c51` for A1; the code is the same) in the order of section 7; each old text was found once | The blobs in the tool are those of the clone. After a round trip from this plan's text (section 5 written back by `tests`, `stub`, `b57tests`) every state's blobs matched |
| Compile, main | `javac` (JDK 25, `-Werror -Xlint:unchecked` for the app's files) for the two vendored and seven app Java files; the Kotlin compiler 2.4.21 of the Gradle cache for `BackupWorker.kt`, `WorkerRetry.kt`, `MainViewModel.kt`; against the class files of the last build and the dependency jars of the cache, with a generated stand-in for `R` that has the two new string ids | No error. One error was found and corrected on the way: the adapter needed the import of the library's exception (U-3) |
| Compile, tests | The five new test files, the scripted server and the four changed test files, against the test classes of the last build | No error; two warnings of a redundant cast in an unchanged file |
| Compile, injections | Each of the 44 injections applied on the complete change, and each injected file compiled | No error |
| **Amendment A1** | In a fresh clone of `44c94c51`: the regenerated tool applied in all its steps, taken from this plan's text; both states of `PART_B57`; all 44 faults applied and restored; the changed main files, the eleven new or changed test files and all 44 injected files compiled as before; CR-025's fifteen searches, its count A, the count of tests and the four numstat pairs counted on the complete change; the line tables of the counted classes compared with those before A1; `git rev-parse 44c94c51:<path>` for the five documents | Every blob as the tool states it; no compile error; 2, 1, 1, 3, 3, 3, 1, 2, 2, 6, 1, 2, 1 and, for the part, 1 and 2; 10, 12, 20, 5, 1; 1164; `3 2`, `43 1`, `19 3`, `8 5`; the same line tables; the five blobs of C2. **Not run again for A1:** probe 1 and probe 2 (the filter's code and the three values are unchanged) |
| **Amendment A2** | Probe 3 (plain sockets); the new tool on the repository's working tree, read-only, from a scratch copy (`u state final`); the new judge on the result files of run 19; the session's commands with a stand-in for `./gradlew` in a scratch clone; the tool from this plan's text in a fresh clone of `44c94c51`, all steps, both states of `PART_B57`, the 44 faults; `bash -n` on the shell blocks | The table in "Amendment A2". 24 lines `ok`; `RESULT run=M-14 cases=62 expected-failures=1 may-fail=23 of-them-failed=1 matches` for run 19's files; every blob of a state and of an injected file equal to A1's. **Not run again for A2:** the compiles (no file that is compiled changes), probes 1 and 2, the line tables, CR-025's searches |
| Probe 1 | The library's own `ImapResponseParser` (class files of the last build), the planned `RefusedAppend` and the planned filter, on 20 final replies and three direct inputs | The table of 3.4 |
| Probe 2 | `androidx.work.Data` of work-runtime 2.9.1 with the three keys | 79, 298, 698 and 696 bytes; the limit 10240 |
| Line tables | `javap -c -l` on the classes of the changed files, before and after, the gate's filter applied | Section 7, "Coverage" |
| Searches | The code searches of I6 on the clone's complete change | The counts of I6's "Expected" |

**Not verified:**

1. **No test of the app was run by the planner or by a gate.** Whether each new test passes on the complete change, fails at `stub` with the stated message, and fails under each injection as stated, is derived by reading the code and the fixtures. **The build has run since** (the developer's log): the red runs, the complete change and M-1 to M-13 were as derived; M-14 was not (Amendment A2); **the 30 runs after it are still derived only.** The plan review derived the red runs, the complete change and all 41 sets of the first text a second time, with the same result. **The three sets of A1 (M-34, M-35, M-36) and the new last line of K1 and K2 are derived by the planner alone.**
2. An MMS and a call written by the real library to the scripted server (the plan review read the provider doubles, the converter's headers and three existing tests that send such rows to a recording transport).
3. The JaCoCo totals after A1 (the plan review counted them for the first text; A1 was compared by line tables).
4. What a real mail server sends when it refuses, and in which character set; the owner's server was not asked.
5. The screen on a device; a rotation; a reopened screen.
6. WorkManager's handling of a failed periodic work and of the attempt count after a stop: **read by the depth check** in 2.9.1's class files (its section 3), as 3.2 has it; run by nobody.
7. BUG-057's part with real sockets and under the real WorkManager (the device step tries it).
8. **The domain's approved corpus was not read in full by the planner** (the contract verification read the three contracts in full as CR-025 left them). Read for the first text, as the documents stood at `70fb7261`: the story; CNTR-MODERNIZATION-007's hierarchy, translation table, versioning, Rules 1 to 7 as far as lines 373 to 480 and 612 to 642, Error Handling and the examples; CNTR-MODERNIZATION-004's INV-3, version line, Rules 7 to 9 and Error Handling; BUG-057. Read in the parts that this story names: CNTR-MODERNIZATION-006 (`:180-192`, `:322-340`), DES-MODERNIZATION-005 (`:378-396`), DES-MODERNIZATION-009 (`:176-188`), REQ-MODERNIZATION-020 (AC-9, AC-11, by a search). Not read: the other 26 requirement files, the other 12 design documents, CNTR-MODERNIZATION-005. No requirement of `type: standard` exists in the workspace (searched). The plans and reviews of BUG-051, U-085 and U-086 were read through their tools, their evidence and the parts the story cites, not in full; BUG-049's plan in its form, sections 1 to 3.1, 4 (head), 5 (head), 7 to 9 and 14. **BUG-052, BUG-053, BUG-055, BUG-056, BUG-058, BUG-032, BUG-035, BUG-050 and BUG-039 were not opened;** what this plan says of them is the story's and the brief's.
9. The backoff values, the policies and the unique names in the scheduler (`WorkManagerScheduler.kt`, `BackupTriggerWorker.kt`): not read by the planner; **read by the depth check, which found 3.2's table right in every row** (its section 3).
10. **A second tap on "Backup" right after a refused one.** Read by the depth check (its section 4), run by nobody, and not built as a test (ruling 224 (7)): the first work the screen can see is the new one, because the enqueue that deletes the old failed work stands before the first query on WorkManager's one executor; the old sentence, with the server's old words, stays on the row until the new run publishes its first state. The tests of S give each backup a WorkManager of its own. Whether a test of the second tap fits the test library's first query was not followed.
11. Lint and the two strings without translations: closed by the plan review's reading (`app/lint.xml` sets `MissingTranslation` to `ignore`); not run.
12. **For Amendment A1 the planner read:** the three gate artifacts in full; rulings 222 to 224; of CR-025 its sections "Against the plan's proposed texts", "The working assumptions", "The accepted limits", the close-out's table of searches and conditions, the texts Z-3, Z-6 and Y-4, "What story U-089 must find" and the hand-overs. **Not read:** the rest of CR-025 (its edits E, G, J, L, O, Q word for word, its script, its review); the three contracts as CR-025 left them, beyond the sentences the contract verification cites; `WorkManagerCancelCollector.kt` and `StatusPreference.java` beyond the log lines named in section 10. The stub state's test compile (the red run) was not repeated for A1; the plan review compiled it for the first text, and A1's changes of the tests name nothing that the edits U add.
13. **For Amendment A2.** **Read:** ruling 226 and the orchestrator's note before it, and ruling 225; `evidence/M-14.txt` in full; of the implementation log its hand-over, its summary, session 2's part, the table of the Gradle runs and the rows that fired (not its other parts); the result files of run 19 in the build folder (the failure's text, the three error streams); in the tree at `final`: `ScriptedImapServer.kt`, `RefusalTextTest.kt`, `RefusedAppendTest.kt`, `RefusedKindsTest.kt` in full, `HungConnectionTest.kt` (`:60-490`), `CancelBeforeUploadTest.kt` (`:30-76`), `RefusedBackupResultTest.kt` (`:236-272`, `:410-530`), `K9MailTransport.java` (`:1-400`, `:425-720`), `BackupWorker.kt` (`:291-372`, `:386-560`), `WorkerCancellation.kt` (`:1-115`), and of the library `ImapFolder.java` (`:118-292`, `:1155-1300`, `:1384-1400`), `ImapConnection.java` (`:104-120`, `:640-735`), `ImapResponseParser.java` (`:36-215`), `ImapStore.java` (`:320-372`), `MimeMessage.java` (`:417-426`), `MimeHeader.java` (`:96-124`), `TextBody.java` (`:42-53`, `:131-144`), `SignSafeOutputStream.java` (`:21-92`), `EOLConvertingOutputStream.java`; the result lines of eight evidence files of BUG-049 and BUG-051. **Not read, not run, not known:** (a) what the real library does under M-14 at each refused upload was run once, by the build; the planner has read it and has modelled the sockets, and has not run the library; (b) why X5 failed in run 19 is told from the order of the error stream and from the reading, and is not proved: no stack of its `MailException` is in the result file; (c) the developer's raw logs in the work folder (`M-14.log` and the copy of the result files) were not available to the planner; (d) the expected sets of the 30 runs not yet run were read again for the two questions of section 6 only, and not derived again line by line; (e) M-27 with K8c, an upload to another folder while one connection has an `APPEND` without a final reply: read, never run; (f) that no server thread ended with the exception in the runs 1 to 18: read, and agreeing with K's count in run 19, but not seen, because those result files are gone; (g) `W` and `S` were not read again in full: that they have no socket is known by a search and by their fixtures; (h) the new judge has judged the result files of run 19 only; `inj`, `run` and `save` with the name `M-14-a2` were run with a stand-in for `./gradlew`, not with Gradle; (i) probe 3 is of this machine and of plain sockets: another machine, or the library's own streams, can give other rates.

## 14. Criteria, Quality

| Criterion | Where | Kind |
|-----------|-------|------|
| AC-1, AC-2 | U-14 to U-17; K1 to K7, W18; M-1, M-2, M-6, M-16, M-29, M-33; the count: M-36 | derived; to be seen failing at I1 |
| AC-3 | the one typed catch (U-15); K8a to K8e, W12, W13, W14; M-4, M-5, M-21, M-22, M-27, M-28, M-34 | derived; rows 1 to 4 are guards |
| AC-4 | `endRefused`, `holdBack`, `passEnded`, the marks (U-9, U-11, U-12, U-16, U-17, U-19, U-20; N-10); W1 to W11, W15, W16, W20, K7; M-3, M-7 to M-9, M-15, M-17 to M-20, M-23, M-25, M-26 | derived |
| AC-5 | F-1, F-3, U-1, U-5; X1 to X10; M-5, M-10, M-11, M-30, M-33, M-35 | derived; the table run in probe 1 |
| AC-6 | `refusalData` (U-17), N-3; W17; M-24, M-32 | derived; the size run in probe 2 |
| AC-7 | U-21 to U-28, N-12, F-2; S1 to S5; M-12, M-13, M-31 | derived |
| AC-8 | R-2 to R-4, R-9; M-14 | read again for A2; seen failing in run 19; M-14's other 61 tests: section 6 |
| AC-9 | section 6; steps I1, I5 | — |
| AC-10 | section 6, "Existing tests that change on purpose"; SC-1 | — |
| AC-11 | I0, I6; section 8 | — |
| AC-12 | section 10 | the orchestrator's |
| IC-1, IC-2, IC-3, IC-6 | 3.4; section 4; `I6-cr.txt` | read, searched |
| IC-4 | section 11; CR-025 | by the record; its close-out conditions counted on the clone |
| IC-5 | `BackupAttempt` (N-4), U-11, U-12, U-16, U-19, U-20; W19; M-26 | derived |
| BUG-057, AC-1 (ruling 221) | B-1, F-8, BT-1 to BT-4; C1; MB-1, R-49-14, R-49-16 | derived; a double only |

**Quality Attribute Coverage (ISO/IEC 25010)**

| Characteristic | Finding |
|----------------|---------|
| Functional Suitability | One refused message no longer stops the other kinds, and a manual backup says why it failed. Nothing is skipped: the refused message and the later ones of its kind are offered again by every backup that comes as far as the message. The limits that stay are the story's eight (a limit per backup; two MMS of one second; a restore or Skip beside a held-back SMS; a folder that cannot be opened; text that is not ASCII; the open screen; Android's backup; a connection error in the same attempt) |
| Performance Efficiency | A refused run makes at most one more connection for each further kind, and all are closed at its end (BUG-049). Automatic backups repeat a known refusal once for each trigger or period, not five times in eight minutes (the story's count: 12 uploads a day for each refused kind at a schedule of two hours, in place of about 56). No row of a held-back kind is converted; the cursor is moved through them. One boolean read for each kind at the start of a backup; no write to the settings in a backup without a mark. The whole message is uploaded at each try, so a refused MMS on the 30-minute schedule is 48 uploads a day where today's code makes 192 (the depth check's reckoning for each schedule, its section 3; not run) |
| Compatibility | No port operation, signature or stored value of today changes. Three new preference keys, absent after an upgrade. The worker's result gets one new reason and two keys; a reader that does not know them shows "Error" as today. The vendored library's exception is public now; its message, alert text and what is sent to the server are unchanged |
| Usability | The owner reads the kind of message and the server's own words after one attempt, and can tap "Backup" again. English only; other languages fall back. The reason needs the open screen and is gone after a process death; an automatic backup tells nothing yet (U-089). A text that is not ASCII can look garbled |
| Reliability | Rule 6 stands: the mark is written, nothing else, when an upload throws. The run goes on only after the one type; after any other error it ends before another call on a transport. A cancelled run ends as a cancellation at every point (the loop's head, the catch, the end of a pass with a refusal, and, with BUG-057's part, right before each upload). Every way an attempt ends leaves "failed otherwise" set unless a pass has ended normally |
| Security | The server's words reach the screen through one filter: no control or format characters, no line breaks, at most 200 units, never a format string, plain text without links or markup. The account's user name is taken out with two stated limits: a name with characters outside ASCII is not found in a text sent as UTF-8, and a name written in another form is not found (ruling 223 (4)). The app's quotation marks do not hold the text in (3.4). The filtered text is stored in WorkManager's database with a failed one-time work, also for an `INCOMING` or `BROADCAST_INTENT` backup, where nothing shows it, until the next work of that name replaces it or it is pruned (the depth check's reading); it is in no preference. The device log holds the whole reply in the exception's cause, as it did. A mark holds no content. The general failure reason, which can hold a provider's or a library's text, is still never shown. A server can make a quiet backup fail every time and so repeat uploads: fewer than today (above) |
| Maintainability | One place decides "refused" in the library and one in the adapter; one filter; one function ends a refused attempt; one object describes the attempt for U-089. The upload seam and the loop keep their signatures, so no existing caller changes. BUG-057's part is one edit that the tool can leave out |
| Portability | Plain Java and Kotlin at every supported level; `Character.getType`, `java.util.regex` with `UNICODE_CASE`, `EnumMap`. Not applicable beyond that to this story's scope |

## 15. Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| Story U-088 | `sdlc/artifacts/build/sprints/sprint-025/U-088-a-refused-message-holds-back-only-its-own-kind-and-the-owner-is-told.md` | In full: criteria, facts, limits, obligations, assumptions, the two addenda, ruling 221 |
| CNTR-MODERNIZATION-007 (v4 for the first text; v5 since CR-025) | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-007-mail-transport.md` | The port: hierarchy, translation table, Rules 1 to 7 (in the parts section 13 names), Error Handling, examples |
| CNTR-MODERNIZATION-004 (v7 for the first text; v8 since CR-025) | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` | INV-3, Rules 7 to 9, Error Handling |
| CNTR-MODERNIZATION-006 v1 | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-006-sync-state-repository.md` | The waiting state; "Errors are state" (in part) |
| DES-MODERNIZATION-005, -009 | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-005-workmanager-scheduler-design.md`, `…-009-mail-acl-k9-unpin-design.md` | Design Validation; the translation table (in part) |
| REQ-MODERNIZATION-020 | `sdlc/artifacts/requirements/modernization/REQ-MODERNIZATION-020-*.md` | AC-9, AC-11 (by a search) |
| BUG-057 | `sdlc/artifacts/stories/BUG-057-a-cancel-during-the-first-message-of-a-backup-can-leave-a-second-copy.md` | In full |
| The plan gates' first round (A1) | `sdlc/artifacts/build/sprints/sprint-025/U-088/plan-review.md`, `contract-verification.md`, `expert-depth-check.md` | In full: every finding has a row in "Amendment A1" |
| CR-025 (A1) | `sdlc/artifacts/build/change-records/CR-025-a-refused-message-holds-back-only-its-own-kind-before-u-088.md` | In the parts section 13, item 12, names: what it did otherwise than this plan proposed; its close-out conditions; what U-089 must find |
| Rulings 222 to 224 (A1) | the story's "Implementation Notes" | In full |
| Rulings 225 and 226, and the orchestrator's note on the build (A2) | the story's "Implementation Notes" | In full; ruling 226 binds Amendment A2 |
| The build's evidence and log (A2) | `sdlc/artifacts/build/sprints/sprint-025/U-088/evidence/M-14.txt`, `sdlc/artifacts/build/sprints/sprint-025/U-088/implementation-log.md` | The run that did not match, in full; the log in the parts section 13, item 13, names |
| The result files of run 19 (A2) | `app/build/test-results/testDebugUnitTest/TEST-*.xml` (the build folder; no repository files) | The failure's text and the error streams of the five classes |
| The tests and fixtures under M-14 (A2) | `app/src/test/java/com/zegoggles/smssync/mail/transport/ScriptedImapServer.kt`, `RefusalTextTest.kt`, `RefusedAppendTest.kt`, `RefusedKindsTest.kt`, `HungConnectionTest.kt`; `app/src/test/java/com/zegoggles/smssync/service/RefusedBackupResultTest.kt`, `CancelBeforeUploadTest.kt`, `BackupTurnFixtures.kt` (`:99-111`) | In the tree at `final`: every test of A, X and K by its script; the cancel tests; the fixtures |
| The library's write and read paths (A2) | `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/imap/ImapFolder.java`, `ImapConnection.java`, `ImapResponseParser.java`, `ImapStore.java`; `k9mail-vendored/src/main/java/com/fsck/k9/mail/internet/MimeMessage.java`, `MimeHeader.java`, `TextBody.java`; `k9mail-vendored/src/main/java/com/fsck/k9/mail/filter/SignSafeOutputStream.java`, `EOLConvertingOutputStream.java` | The lines section 13, item 13, names: how a text is written, what a command after the server's close meets |
| `K9MailTransport.java`, `BackupWorker.kt`, `WorkerCancellation.kt` (A2) | `app/src/main/java/com/zegoggles/smssync/mail/transport/`, `app/src/main/java/com/zegoggles/smssync/service/` | In the tree at `final`: the folder the adapter hands out; the loop, its catches and ends; the close at a cancel |
| The earlier builds' runs of the seven runs again (A2) | `sdlc/artifacts/build/sprints/sprint-025/BUG-049/evidence/M-3.txt`, `M-4.txt`, `M-5.txt`, `M-14.txt`, `M-16.txt`, `R-51-5.txt`, `R-86-13.txt`; `sdlc/artifacts/build/sprints/sprint-025/BUG-051/evidence/M-5.txt` | Their result lines and failed tests: each matched, once |
| BUG-049's plan, tool and evidence | `sdlc/artifacts/build/sprints/sprint-025/BUG-049/plan.md`, `evidence/tools/bug049.py`, `evidence/I4-{coverage,missed,lines}.txt` | The form; the tool's frame; the injections run again; the coverage at HEAD |
| BUG-045's tool | `sdlc/artifacts/build/sprints/sprint-025/BUG-045/evidence/tools/bug045.py` | The thirty timing-dependent lines of package `activity` |
| The framework's plan template | the plugin's `templates/build-artifacts/build-plan.md` | The required parts |
| `BackupWorker.kt`, `WorkerCancellation.kt`, `WorkerRetry.kt`, `BackupTurn.kt`, `BulkFetcher.java`, `BackupCursors.java`, `BackupConfig.java` | `app/src/main/java/com/zegoggles/smssync/service/` | In full. The loop, its exits, the helper, the cap, the turn, the fetch |
| `BackupItemsFetcher.java` | the same folder | In part (`:78-89`, `:151-191`, `:233-291`): how a recorded SMS above the watermark is treated |
| `MailTransport.java`, `K9MailTransport.java`, `MailException.java`, `TemporaryImapException.java`, `XOAuth2FailedException.java`, `BackupFolderHandle.java`, `MailTransportConfig.java` | `app/src/main/java/com/zegoggles/smssync/mail/transport/` | In full |
| `ImapFolder.java` (`:95-330`, `:440-500`, `:1150-1300`), `NegativeImapResponseException.java`, `AlertResponse.java`, `ImapResponseParser.java` (`:60-200`, `:405-456`), `ImapStore.java` (`:43-125`, `:480-505`), `ImapResponse.java`, `NOTICE` | `k9mail-vendored/` | The refusal below the port |
| `DataTypePreferences.java` (`:40-135`, `:214-242`, `:285-374`), `SmsBackupWindow.java` (`:136-184`), `AuthPreferences.java` (`:240-312`), `Preferences.java` (`:245-262`), `Defaults.java` (by a search) | `app/src/main/java/com/zegoggles/smssync/preferences/` | The lock, Reset, the record's pruning, the store's URI |
| `MainViewModel.kt` (in full), `StatusPreference.java` (`:186-262`, `:360-500`), `MainSettings.java` (`:70-100`), `State.java`, `BackupState.java` (`:40-63`), the exception classes of `service/exception/`, `DataType.java`, `strings.xml` and the 24 other language files (by a search), `status.xml` (`:50-64`), `backup_descriptor.xml`, `app/build.gradle` (the dependencies and the coverage block) | `app/src/main/…`, `app/` | The screen, the texts, the gate's filter and floors |
| `RefusedAppendTest.kt`, `ScriptedImapServer.kt`, `LateVisibleSmsFixtures.kt`, `BackupTurnFixtures.kt`, `FinishedRunScreenTest.kt` (in full); `HungConnectionTest.kt` (`:60-235`, `:284-490`), `WaitingBackupScreenTest.kt`, `RetryCapFixtures.kt`, `WorkerLogs.kt`, `SmsBinaryColumnFixtures.kt`, `SmsRecordOverlapTest.kt`, `SmsProviderFaultsTest.kt`, `LateVisibleSmsBackupTest.kt`, `LateVisibleSmsRegressionTest.kt` (in part) | `app/src/test/java/com/zegoggles/smssync/` | The fixtures the new tests use; the tests that change |
| The class files of the last build, work-runtime 2.9.1 and the other jars of the Gradle cache | `app/build`, `k9mail-vendored/build`, the cache | The compiles and the two probes |

## Verdict

**PASS,** for a build that starts at a commit with this plan on `44c94c51`'s documents and code: CR-025 is `implemented` and applied (C2, checked at I0 by five blobs), and rulings 222 to 224 have settled the scope concerns that were the orchestrator's (C3). The three contracts are approved; the contract verification held 167 of their sentences against the planned code and found none untrue, and Amendment A1 changes no behaviour of that code. The plan's words and the planned comments now say "pass" where the contracts do, and "gone through" as CNTR-MODERNIZATION-004 has it. The loop, the marks, the subtype, the filter, the result's data and the screen are given as code that compiles; every edit is applied by the plan's own tool, whose blobs come from a clone of `44c94c51`; every injection applies and compiles; CR-025's close-out conditions are counted on that clone. **Amendment A2** changes one expected set and the tool's judge, after the build's run 19: M-14 has one test that must fail and 23 whose result under that fault is not determined; no test, wait, code or pristine copy changes, and `u state final` with the new tool prints the same 24 lines on the working tree. The build goes on at session 2's second part (runs 20 to 35). **What the plan did not have when it was written is a run of the app's tests:** the red labels and the expected failing sets are derived (by the planner, and for the first text a second time by the plan review), and the decision table stops the build at the first difference. BUG-057's first criterion is a part that one constant takes out of the code; taking it out of the contracts now needs a correction record.

## Phase Completion Report
---
story_id: "U-088"
phase: "planning"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-088/plan.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "Amendment A2 after the build's stop at injection M-14 (run 19, row D4) and ruling 226, at HEAD 9129eeda (the build's START). M-14's expected set was wrong: under that fault the library writes a refused message's text in four writes, the scripted server ends the connection's thread at the text's empty line and closes the socket, and a write after that can end the upload as an I/O error in place of the refusal. New set: A_SAME must fail with the planned text; 23 tests of A, X and K may fail or pass (not determined, not predicted); 38 must pass. The tool's judge has a may-fail set (MAY); its new blob is in section 5 and in the check S2b-check. M-14 is run again as inj M-14 M-14-a2; the first run's files stay. The 30 runs not yet run were read again for the same mechanism and for timing: no set changes; R-49-14 rests on a race with about 0.48 s of room and stays required; M-27 with K8c is read and was never run. Session 2 goes on with the runs 20 to 35, session 3 has 36 to 51. No test, wait, code, pristine copy or blob of a state changes: u state final with the new tool prints 24 ok on the repository's working tree. No Gradle and no test of the app was run by the planner. Amendment A1 stands as it was."
---
