---
artifact_type: plan
story_id: "U-085"
gate_id: "planning"
checkpoint: "planning"
verdict: "PASS"
agent: "Solution Architect"
timestamp: "2026-12-25T05:44:53Z"
iteration: 5
amendment: "A4"   # after the stop at M-H27 in session 2; ruling 204: two expected texts of the tool, a third session (A3: text only, ruling 203; A2: after CR-022, Part 1; A1: after the first pass)
base_commit: "4b0d298e"   # CR-022, Part 1, applied; documents only since 2098f2e0
contracts_verified:
  - CNTR-MODERNIZATION-004   # v6, Rule 9
  - CNTR-MODERNIZATION-007   # v3, Rule 6
risks_identified: 6
---

# Implementation Plan: U-085 — A Read of the Phone's SMS That Ends Early Is Not a Complete One; a First Backup With a Limit Gets Going; the First-Run Marker Does Not Replace a Restore's Watermark

**The change:** `BackupItemsFetcher.java` counts the rows it reads and compares them with the number announced; a first run with a per-run limit no longer spends the limit on rows it has already rejected; `DataTypePreferences.java` gets one method that checks and writes the first-run marker under the record's lock, and `BackupWorker.kt` calls it; and the first upload of a phone makes the record forget the SMS it has not reached, so that none is left out for good (PO-AB). `RestoreWorker.kt` and `LateVisibleSmsCursor.java`: comment lines only.
**The tests:** 33 new ones in four classes (1073 becomes **1106**), 17 fail first, 16 are guards. Four existing test files change: a time limit in the shared harness, two tests renamed (one of them made stricter), one given a start value, comments.
**The work:** three developer sessions (the third since A4), **45 Gradle runs** (16, 15 and 14), 39 injections (29 of this story, 10 of earlier ones). The developer commits nothing and decides nothing: what is not expected is a row of section 8.
**All start conditions are met** (section 1). CR-022, Part 1, is applied and committed (section 10). **For the orchestrator:** three remarks on wording and the facts for the bug record of rulings 200 and 201 (section 10).

Short names: `Fetcher` = `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java`; `Prefs` = `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java`; `BW`, `RW` = `BackupWorker.kt`, `RestoreWorker.kt`; `Late` = `LateVisibleSmsCursor.java`; `Harness` = `LateVisibleSmsFixtures.kt`; `Overlap` = `LateVisibleSmsOverlapAndGuardsTest.kt`; `BackupIT`, `RestoreIT` = the two worker integration tests. Line numbers are those at HEAD unless "after" stands beside them. "Model" = section 12.

## Amendment A4 (after the stop at M-H27)

Session 2 stopped at row D4: M-H27 failed exactly the three planned tests, but the tool looked for a text that Truth does not print for one of them. **The fault is the tool's; the code and the tests are right.** Ruling 204: the two expected texts are corrected; no test and no production file changes; M-H27 is run again and not judged again from its saved result. The rest of the build is a short third session.

| Point | What changed | Place |
|-------|--------------|-------|
| M-H27, `groupWidened_uploadStops…`; M-H29, `firstRun_rejectedRowIsTriedAgain` | Expected are now two fragments, `expected to be empty` and `[checkSettings`, instead of `but was: [checkSettings`. Truth pads `but was` when it also prints a line `value of:`, so the old text depended on that line; the new ones do not | T-1; 5 |
| The other expectations of the runs to come | Checked one by one against the form of the assertion and against the texts of the corrected model: all hold | 5 |
| What the model lacked | The bytecode library ASM: without it Truth silently leaves out the line `value of:` | 12 |
| Session 3 | Start check, M-H27 again, M-H28, M-H29, the ten re-runs, I6: 14 runs, 45 in all | 6 |
| The injection log | The new entry of M-H27 is marked `(a4)`; the old one, `NOT AS PLANNED`, stays. At the end 40 `APPLYING`, 40 `restored`, 39 `detected`, 1 `NOT AS PLANNED` | 6 (I6); 7 |
| The tool | The two texts, and an optional mark for an entry (`inject <WORK> <id> <mark>`). Nothing else | T-1 |

| Item | Before (A3) | Now |
|------|-------------|-----|
| `u085.py` | `11b7a63ec052668a24423dce7d731a5283a3a831` | `1289541284fcbc4ba28319c60c1a3f8e38c9c880` |
| Gradle runs | 44 (16, 28) | **45 (16, 15, 14)** |
| Sessions | 2 | 3 |

**Every source, test and injected blob is that of Amendment A3, checked:** the 37 edits, the five files and the injected states were taken out of this text in a new scratch folder and compared. Tests, injections and re-runs keep their numbers (33 and 1106; 29 and 10).

## Amendment A3 (after the second pass of the plan gates; text only)

Plan review, contract verification and depth check: PASS on Amendment A2 (plan blob `20780896…`). Each finds the cure sound to build as it stands. The build starts on this text without a further gate. **No statement, test, code comment or tool line changes.** Ruling 203: decision appendix, Record 95. Nothing is declined.

| Finding | What changed in the text | Place |
|---------|--------------------------|-------|
| Depth check S-1 | `watermark > 0` has no test and no injection: said | 2.9; 7 ("Only read") |
| Depth check S-2 | The second order of events of ruling 200 | 2.9 (table; "What stays"); 10 |
| Contract verification R-3; **ruling 203** | The case behind remark 3 (a failed seeding, then a restore's raise): accepted, same advice, same bug record | 2.8; 2.9 ("What stays"); 10 |
| Depth check C-1; plan review O-1 | The reason for the entries that stay is narrowed to the rows the query returns | 2.9 |
| Depth check C-2 | The stronger reason why nothing goes up twice | 2.9 |
| Depth check C-3 | The log may cite the second model, as a model | 7; 12 |
| Plan review C-1 | A row for a Reset while a backup is uploading | 2.9 |
| Plan review C-2 | SC-P5: seventeen added injections, not eleven | 11 |
| Plan review O-2, O-3, O-4 | Notes: what the sets of M-H27 and M-H29 do not say; the red run is the first trial of the real converter and contacts (row D3); only the planner has counted the coverage totals, which I3 compares | 5; 12; 6 (I3, unchanged) |
| Contract verification R-1, R-2; the three remarks, **ruling 203** | Section 10 gives the orchestrator's steps at the close, in order | 10 |
| Contract verification R-4 | The accepted duplicate also for a restore at work when the first upload is stored | Verdict |
| Contract verification R-5 | Ruling 201's case reaches the requirement only through Z-2 | 10 |
| Found while doing this | The comment of E-35 names only the restore that "was cut off", not one at work (ruling 202). Left as it is, so that the blobs stay; noted for the close | 10 |

**Every source, test, tool and injected blob is that of Amendment A2, checked:** the tool, the 37 edits and the five files were taken out of this text in a new scratch folder and compared. `u085.py` `11b7a63ec052668a24423dce7d731a5283a3a831`; `Fetcher` part 1 `b42f4cd35e194628c1ea9ca8a880f5f401a49d94`, fixed `e8e8585eb355dd40b767cd14ccbc59b6f63173c5`. The counts are unchanged as well.

## Amendment A2 (after CR-022)

CR-022, Part 1, is applied and committed (`4b0d298e`, documents only). The requirement states the first run and the cure; the story has a criterion for it, AC-14. The sections below are corrected in place. **No statement of code and no test changes; two code comments do.** Rulings 200, 201 and 202: decision appendix, Record 94.

| Point | What changed | Place |
|-------|--------------|-------|
| `START` and the start record | `START` is `4b0d298e` or a later commit on it that changes documents only. I0 shows that, compares the requirement's blob with the record's table (`9ce4c75c…`), and prints the design's; I6 compares both again | 1; 6 (I0, I6); 8 (D1) |
| AC-14 | Named with its six tests and M-H25 to M-H29. **The story's names, labels and "must fail at least" agree with the test file and the injection table**; nothing had to be corrected on either side | 2; 5; 7; 13 |
| Fact 9 (a restore's raise before the first upload) | Corrected as CR-022's Z-4 words it: 2.8, the comment of E-10 (which had the same gap for a run without the marker), the log's text | 2.8; 3; 7; 10 |
| "Widened before that upload" | "Before the backup that makes it began": the comment of E-17, 2.9 and the facts. No test's comment says it: in the tests the group changes between two backups | 2.9; 3; 10 |
| The searches of CR-022's close-out | Their lines are untouched. I6 saves their output as `I6-cr022.txt` | 6 (I6); 7; 10 |
| Section 10 | "Before the build" is history; "after the commit" names Z-1 to Z-8 and D-1 to D-3; the facts for the bug record of rulings 200 and 201 are new | 10 |
| The amended requirement against the plan | Gone through sentence by sentence. **The planned code does what it says.** Three remarks on wording for the orchestrator, none against the code | 10 |
| Rulings 200 to 202 | SC-P6 is decided (200); 201 and 202 in 2.9 and in the bug record's facts | 2.9; 10; 11 |

| Item | Before (A1) | Now |
|------|-------------|-----|
| `Fetcher` part 1; fixed (comments only) | `ab0972d4…`; `f1a25c32…` | `b42f4cd35e194628c1ea9ca8a880f5f401a49d94`; `e8e8585eb355dd40b767cd14ccbc59b6f63173c5` |
| `u085.py` | `ed07c01b…` | `11b7a63e…` |
| Injected states on `Fetcher` | | new (in `INJECTED` of T-1); those on `Prefs`, M-H12 and M-H22 unchanged |
| Every other file, numstat pair and line number | | unchanged |
| Tests 33 and 1106 (17 fail first, 16 guards); edits 37; injections 29 and 10; Gradle runs 16 and 28 | | unchanged |

## Amendment A1 (after the plan gates)

(History. Blobs in this section are those of A1; where it differs, Amendment A2 and the sections govern.)

Plan review FAIL (B-1, B-2), contract verification FAIL (B-1), depth check PASS with recommendations; the review of CR-022 found a loss of SMS that the first run of ruling 197 widens. The product owner decided **PO-AB:** "Cure it in U-085 if sound". Rulings 198 and 199 are cited where they apply (decision appendix, Records 92 and 93).

**The cure is sound, in the form of 2.9, and is built.** It differs from the reviewer's proposal in one sign: entries dated **at or above** the first watermark go, not only those above it. An SMS with the same date as the first uploaded one would still be lost otherwise (seen in the model). No approved sentence stands against it apart from the ones CR-022 changes. The sections below are corrected in place.

| Finding | Taken | Place |
|---------|-------|-------|
| **CR-022's review, B-1; PO-AB:** SMS left out for good after a widened group | **Yes, cured:** E-35, E-36, six tests, five injections | 2.9; 3; 5 |
| Found while doing it: the lock test of `Overlap` writes a first watermark beside entries that must stay; with the cure it would fail now and then | Yes: it starts from a watermark (E-37). Its question, the lock, is the same | 2.9; 3 |
| Plan review **B-1:** M-H15 fails three tests | Yes: the third is in its set; the injected blob changes only with the file. *Why the model had not shown it:* it ran M-H15 before that test was written, and I did not run it again. **All injections were run again on the final files**, each set compared with the tool's table by the tool's own `judge` (section 12). No other set of the plan was wrong; M-H10 has gained one of the new tests | 5; T-1; 12 |
| Plan review **B-2**; contract verification **B-1** | Yes: CR-022, Part 1, before the build. `START` is its commit; I0 reads the requirement's blob from the applied record | 1; 6 (I0); 10 |
| Plan review S-1 | Yes: D1 covers I0, I5 and I6; new last row D14 | 8 |
| S-2: `mutation-log.md` | **Met as written:** the tool writes the `APPLYING` entry with the expected set before the edit, the `restored` line, and the verdict | 6; T-1 |
| C-1, C-2, C-3 | Yes | 9; 7; 10 |
| O-1: coverage totals earlier | Yes: compared after I3 | 6 (I3) |
| O-2: the marker half of the AC-5 condition | Yes: M-H24 | 5 |
| O-3, O-4, O-5 | Notes. O-4: the fixture is a fair model of a provider that dies and does not model a row deleted between two pages (section 7). O-5: the rulings are in Records 92 and 93, committed with CR-022 | 2.1; 7 |
| Contract verification R-1, R-2 | Yes, in the facts for CR-022; ruling 199 is cited, not PO-Z | 10 |
| R-3, R-9 | Yes: the texts are CR-022's | 10; 13 |
| R-4 | Yes: Record 92 | 1; 14 |
| R-5 | Yes: only SC-P2 and SC-P3 are new; the first two leftovers and `Overlap`'s comment stand in BUG-047, AC-7 | 7; 11 |
| R-6, R-7 | Yes: the wish to U-088 is gone | 11 |
| R-8 | Yes | 10 |
| Depth check S-1, S-2 | Yes | 1; 7; 11 |
| S-3 | Yes, in the code too (E-10), and in 2.8 | 3; 2.8 |
| S-4 | Yes; the cheap cure is handed over | 11 |
| C-1 | For the bug record only | 11 |
| C-2, C-3, C-5 | Yes | 2.2; 11 (R2); 2.8 |
| C-4 | Yes, in the log, not in the file | 7 |
| Review of CR-022, observation on E-17's comment | Yes: true with the cure, and it names it | 3 |

Nothing is declined.

| Item | Before | Now |
|------|--------|-----|
| `Fetcher` part 1; fixed | `102f45a0…`; `2826859e…` | `ab0972d4…`; `f1a25c32…` (comments) |
| `Prefs` part 1; fixed | `9be136c0…`; `fdd24d69…` | unchanged; `4547002f2df19af6a8ab1ee5d69872e46feeb99e` |
| `Overlap` | `0ae252c7…` | `9874c71d98f17acc61870620c0e4c182b20716c8` |
| `SmsFirstRunTest.kt` | `99617272…` | `cff0ae157adc9a595aeeee232fed4aa67166c2f7` |
| `u085.py` | `a99b6355…` | `ed07c01b…` |
| `BW`, `RW`, `Late`, `Harness`, `BackupIT`, `RestoreIT`; the other four new files | | unchanged |
| Injected states | | all on `Fetcher` and `Prefs` new (in `INJECTED` of T-1); M-H12 and M-H22 unchanged |
| Tests: new, in all; failing first, guards | 27, 1100; 15, 12 | **33, 1106; 17, 16** |
| Edits; injections, re-runs | 34; 23, 10 | **37; 29, 10** |
| Gradle runs: session 1, session 2, in all | 16, 22, 38 | **16, 28, 44** |

## 1. Start Conditions, and the Ledger of the Items

| # | Condition of the story | At HEAD `4b0d298e` (the code is as at `2098f2e0`) |
|---|------------------------|--------------------|
| 1 | SC-1 is ruled | **Met:** ruling 197, option (b) (Record 92); its reason corrected in Record 93; PO-AB |
| 2 | U-081, U-082, U-083, U-084, U-086 are done and committed | **Met:** all `done`; BUG-045 and BUG-051 too |
| 3 | The place of every item is confirmed | **Met:** table below. `Fetcher` is `a48a5138…`, untouched since U-084 |
| 4 | U-086's answer on the restore is read | **Met:** a restore does not take the lock (`BW:144-154`; CNTR-MODERNIZATION-004 v6, Rule 9: "A restore neither waits nor is waited for; `SKIP` likewise"). AC-7 stands |
| 5 | No other story is being built, the gate is green | Checked at I0; row D1 |
| + | The requirement allows the first run (Blockers B-2 and B-1 of the gates) | **Met:** CR-022, Part 1, in `4b0d298e`; the requirement is `9ce4c75c49ff1dde586e74cb7a6b5399ba57b5bd`. `START` is that commit or a later one of documents only; I0 shows both |

Each place was found once by its text. No item is gone, so no amendment of the story is needed; what U-086 changes is in section 2.

| Item | Place at HEAD | Text | State |
|------|---------------|------|-------|
| Item 11, P-1: the seed | `Fetcher:277` | `while (cursor.moveToNext()) {` in `entriesOf`; called at `:95` and `:247` | there |
| P-3: Skip's newest date | `Fetcher:264` | `if (!cursor.moveToFirst()) return DataType.Defaults.MAX_SYNCED_DATE;` | there |
| Item 11, P-2: the window | `Fetcher:130`, `:193` | `for (int i = 0; window.moveToPosition(i); i++) {` (twice, one per pass) | there |
| P-4, seed half | `Fetcher:276-283` | a `try` with a `finally` and no `catch` | there |
| P-5: the marker | `Fetcher:105` | `lookBack = false;` | there |
| Item 12, P-6 | `Fetcher:54-67`; `BW:408-412` | the first-run branch ends in `buildQueryForDataType(dataType, group, max)`; `recordExaminedSms` | there; the story's `BW:368` moved with U-086 |
| P-7: the -1 marker | `BW:309-312`; `Preferences.java:220-227` | `if (preferences.isFirstBackup) {`, then two `setMaxSyncedDate` | there; moved from `:266-268` |
| P-8: the converter | `MessageConverter.java`, `getMessageMap`, `value = "[BLOB]";` | | there; a test only |
| P-9 | `BackupIT:166`; `RestoreIT:110`, `:114-116` | the three texts of the story's table | there |
| P-10 | `RW:459` | "The watermark raise below is unchanged." | there |
| P-13 | `Late:12-14` | "each group in the provider's ascending date order" | there |
| P-14, comment | `Fetcher:91-93` | "Upgrade (REQ-MODERNIZATION-020 AC-18): …" | there |

**Platform and library facts** (SDK 36 sources, read for this plan):

| Fact | Place |
|------|-------|
| `moveToPosition` answers false at the end (position = count) and when `onMove` answers false (position = -1); a loop cannot tell them apart | `android/database/AbstractCursor.java:250-277` |
| `getCount()` of the remote cursor is a stored number; `onMove` catches `RemoteException` ("the remote process is dead") and answers false | `android/database/BulkCursorToCursorAdaptor.java` |
| The wrapper passes the count on; `ContentResolver.query` asks for the count once before it returns | `CursorWrapper.java:64-65`; `ContentResolver.java:1250`, `:3873` |
| A provider's own exception crosses as `SQLiteException` or a subclass, among others | `DatabaseUtils.java`, `readExceptionFromParcel` |
| A read at position -1 throws `CursorIndexOutOfBoundsException` | `AbstractCursor.java:533-537` |
| Not in the Java source, recalled: for a row the window lacks (one was deleted between two pages), `getString` throws `IllegalStateException`, but `isNull` answers true. `entryOf` asks `isNull` first, so the seed and window loops read such a row as one without a key, and the count check does not see it (BUG-047) | story, "Not Verified" 5; depth check S-1 |

Two limits of the case (SDK 36 sources): a result that fits one window comes complete with the query's answer, so a read can end early only from the second window on, or when the provider sends no window with its answer. And the cursor holds a stable reference to its provider; the platform's own comments say that the system ends the app's process too when that provider dies (`BulkCursorToCursorAdaptor.getExtras`, `ContentResolver.query`). The quiet end is then what the app sees in the moment before that. The cure keeps this moment from writing a marker or raising the watermark.

**App facts the plan rests on:** `isFirstBackup()` asks `contains` for SMS, MMS and the call log in this order, nobody else asks for these keys during a run (`Preferences.java:220-227`; searched). The callers of the two methods whose inside changes: `getItemsForDataType` from `BulkFetcher.java:26` only, `skipSms` from `BW:255` only (scope verified with `git grep`). SMS come first in `DataType`, so the limit SMS see is the whole one (`BulkFetcher.java:84-95`). `BackupCursors.next()` ignores the answer of its moves (`:77`, `:80`): if the provider dies during the *upload*, the next cell read throws and the run ends as failed; nothing is passed over (read; not part of this story).

## 2. What U-086 and BUG-051 Change, Criterion by Criterion

| Criterion | Meaning after U-086 and BUG-051 |
|-----------|---------------------------------|
| AC-1, AC-2, AC-3, AC-4, AC-8 | **Unchanged.** They name no other operation |
| AC-5 | **Loses a case and gets a sharper rule** (2.1): the "other writer" can only be a Skip |
| AC-6 | **Unchanged**, with one addition: the cure of 2.9 (PO-AB). Rulings 89 and 197 |
| AC-7 | **Loses the case "another backup"**, keeps the restore. Set-up unchanged: no backup inside a backup (2.2) |
| AC-9 | **More comment places** (ruling 197, SC-8): every text in `app/src/main` that names another backup beside a backup, found by search (2.5) |
| AC-10 | The fixture has "Test" in its class names, so the coverage report leaves it out (BUG-039, item 10) |
| AC-12 | **Re-anchored by ruling 197:** besides the two integration tests, `Harness` and `Overlap` change, each edit in section 3 |
| **AC-14** | New with CR-022 (S-8): the cure of 2.9. Its six tests, their labels and M-H25 to M-H29 are those of section 5 |
| AC-11 | Met as written: `mutation-log.md`, written by the tool |
| AC-13 | Start 1073. A device check is offered as a regression check only (section 9); AC-13's "not run: not reachable" stands for the criteria |
| BUG-051 | A refused upload is a `MailException`: watermark, record and marker stay. No case of this story assumes otherwise; no test here needs a real refusal |

### 2.1 AC-5: the state can arise, so it is built

**Who can write the marker beside a running backup?** Three methods write it: `setMaxSyncedDateAfterAppend` (`Prefs:202`, the upload), `seedSmsBackupRecord` (`:236`, a backup's seeding) and `setSmsWatermarkAndSeed` (`:268`, Skip). The first two run only inside a backup of the four types with a turn, so since U-086 never beside another. **Skip does:** `BW:144-145` branches off before `BackupTurn.take`. A restore and a Reset never write the marker; a Reset removes it.

**Can a Skip fall into the seed query of a backup that found a watermark and no marker?** The screen offers Skip only while there is no watermark (`MainActivity.java:395-396`). One way is enough, and it was read step by step: an automatic backup has read the watermark of the version before U-070 and waits for its seed query. Its running is not shown and blocks no button (`StatusPreference.java:234`). The owner taps Reset (`MainSettings.java`, `onSettingsReset`: the watermarks go), then Backup (no watermark: the first-backup dialog), then Skip. The Skip worker takes no turn, writes the marker and ends; then the seed query of the backup fails.

It needs a seed query that lasts as long as those taps and then fails. Narrow, but nothing in the code excludes it: **AC-5 is built with its test.**

**The story's line alone would do harm in exactly this state.** It says: look again whether the marker is there. But Skip's record begins six hours below the date *Skip* has set, not below the watermark the run works from. If Skip has set a later date (an SMS newer than the old watermark was on the phone, the usual reason to have an automatic backup at all), the record does not hold the SMS below the run's watermark, and all of them would be taken for late ones and uploaded again, against AC-13 of REQ-MODERNIZATION-020. With a backup as the writer, as the story assumed, both dates were the same. So the condition has a second half: **the stored watermark must not be above the run's.** Then Skip's record reaches at least as far down as this run's window, and what lies above Skip's date and was visible does not exist, because Skip takes the newest one. If it is above, the run does not look back, as today. Both halves have a test and an injection (M-H8, M-H16). The marker and the date are two reads without the lock; the plan review and the depth check looked for a harmful order between them and found none. The same gap is open today where the seeding *succeeds* beside a Skip: SC-P3, not built, because AC-12 allows only a change that ends the choice or switches the look-back on.

The warning "this backup does not look back" is written only when it is true, so that DES-MODERNIZATION-014, D14, condition (iv) keeps its meaning.

### 2.2 AC-7 and P-B

A restore takes no turn, so it can raise the watermark at any moment of a backup. **The read after which the second thread starts** is `contains(max_synced_date_calllog)`: the last of the three questions, in `isFirstBackup()` before the change and in the new method after it. The test's preferences object starts the restore there, before the asking thread gets its answer.

- *Without the lock* the calling thread waits until the restore has ended (it holds nothing the restore needs), then goes on and writes -1 over D. No timing is left to chance: the test fails in every run (model: 20 of 20; "expected: 1700000000000, but was : -1").
- *With the lock* the restore waits in `recordRestoredSms`; after 50 looks 10 ms apart that find it `BLOCKED` the calling thread writes -1 and lets go; the restore inserts and raises -1 to D (model: 20 of 20 pass).

Bounds: 3000 looks (at least 30 s) for the start, 60 s for the end; a time-out names itself.

*Not kept apart from the marker:* a Skip with SMS backup switched off writes the MMS date without the lock (`BW:257`). In the moment between check and write -1 can replace it, and the next backup uploads the skipped MMS. No loss, older than this story; with SMS switched on it cannot happen, because Skip then writes SMS first, under the lock.

### 2.3 P-C: the cursors when a run takes no SMS

First pass short: only the window cursor exists; second pass short: both. Both ways go through `closeBoth` in the same `catch`. The tests count every cursor the provider handed out in that run and ask each whether it is closed; M-F8 and M-F9 take one `close()` away each.

### 2.4 SC-1 (b) and P-E: the first run

`Fetcher` asks for the record only without a watermark and with a limit. **Nothing in the look-back changes:** the new branch stands in the `if (preferences != null)` block after the `return getSmsItemsWithLookBack(…)`, calls none of its methods and shares only `isRecorded`, `performQuery` and the cursor class. A first run without a limit, or with an empty record, sends the query it always sent (`ac15_…` guards).

The run sends today's query without `LIMIT`, walks it in date order, takes every recorded row and at most `max` others, and stops at the next other one. Recorded rows are converted again in every run until the first upload.

**What the shared limit leaves for MMS and calls.** `BulkFetcher` subtracts the rows of the SMS cursor, recorded ones included, and stops at 0. With limit *n*, *k* recorded rows and *f* others taken they get `max(0, n - k - f)`, never less than 0:

| Phone without a watermark | At the start | After |
|---|---|---|
| At least *n* rejected SMS first, then a normal one | SMS, MMS and calls never begin | SMS begin once the rejected ones before it are recorded (*n* with each run); from the first upload on there is a watermark, recorded rows are dropped, and MMS and calls get what SMS leave |
| Fewer than *n* rejected | MMS and calls get the rest | the same |
| **At least *n* rejected SMS and no normal one at all** | MMS and calls never begin | **the same: SC-P2** |

The app offers 100, 200, 500 or "All messages" (`arrays.xml:3-15`), so the stall needs at least a hundred rejected SMS that are older than every other. The owner's setting has no limit (story, fact 6).

### 2.5 The comments beyond the story's table

| Place | Finding |
|-------|---------|
| `Fetcher:78`, `:96`; `Prefs:244` | Untrue since U-086: E-1, E-4, E-16 |
| `Fetcher:111`, `:163`; `Prefs:137` | The same, found by the search; not named by the review: E-6, E-9, E-19 |
| `Fetcher:147` | **Already right:** it speaks of "a restore running at the same time". Not changed |
| `Fetcher:83` | Leaves out "and no raise" (code review O-3 of U-084): E-2 |
| `BackupQueryBuilder.java:172-173` | "The forward SMS query … unchanged": true of its text only (the same O-3). AC-12 does not let this story touch the file. Hand-over |
| `Overlap:27-32`, `:96` | Untrue since U-086: E-27, E-29 |
| `Overlap:157-158` (the story's `:138-139`) | Describes a second upload that U-084 ended: E-30. The test's name and its assertion said the same ("at most one duplicate", once or twice). Both now say once (E-30, E-31), so that the text rests on the test; M-G3 shows it failing |

### 2.6 U-084's gaps, and the notes of U-082

| Gap | Now |
|-----|-----|
| Code review W-2: the condition `raised == watermark` (`Fetcher:220`) with a contact group | `raise_nothingDropped_smsAboveItStillFirst`; M-H20 |
| W-3: the record's lock in Skip's write and at the end of a selection | `skipsWrite_waitsForAWriteInProgress`, `endOfAChoice_waitsForAWriteInProgress`; M-H18, M-H19 |
| QA F-1: `+ countAbove(stored, watermark)` (`Fetcher:152`) | `raise_rowRecordedBefore_keepsItsPlaceInTheCount`; M-H21 |
| U-084, A7: a read error in the first window pass closes the cursor | `windowReadError_firstPass_…`; M-F8, M-G19 |
| U-082, W-2: no test reads the two backup warnings | AC-1, AC-3 and AC-4 compare the whole line |
| U-082, W-3: a `SecurityException` through an SMS query | `missingPermission_isNotAFailedRead`, five queries and one row; M-H13, M-H14 |

"The two gaps" of U-084's hand-over are W-2 and W-3 (U-086's plan, SC-8); F-1 came with note 2. All are still open at HEAD: the lines are unchanged and no test of U-086 touches them.

### 2.7 A time limit for `LateSmsHarness.backup` (U-086, C-2)

`withTimeoutOrNull` of 60 s (`6 * TURN_LIMIT_MS`, the limit of `bounded`) around `doWork()`. A backup that waits for a turn nobody gives back is suspended in `Mutex.lock()`, so the limit ends it there; `doWork()` passes the cancellation on (`WorkerCancellation.kt`), and the test fails with "the backup has not ended within 60000 ms: does an earlier one still have the turn?". It cannot end a call that blocks its thread. It covers the nine existing classes that go through the harness, and three of the new ones. **Not covered:** the tests that call `doWork()` themselves (`BackupWorkerIntegrationTest` five places, `BackupWorkerTest` three, `AutoBackupOffRunTest` one, and the classes with a `runBlocking` test body: `BackupWorkerForegroundTest`, `BackupWorkerCancelledRunTest`, `BackupWorkerRetryCapTest`): SC-P4. M-H22 shows the limit at work.

### 2.8 Every loop over SMS rows (IC-3; for the log)

The seeding reads the SMS of six hours, not all SMS; so does the look-back's window.

| Loop, move (line after the change) | An early end there |
|---|---|
| Seed rows, `entriesOf` (`:353`) | Reported: upgrade: no marker, no look-back; Skip: warning, failure, nothing written |
| Newest date, `newestSmsDate` (`:333`) | Reported: Skip fails |
| Window, first pass (`:167`), second pass (`:260`) | Reported: no SMS in this run |
| Forward rows, `selectRows` (`:281`) and `chooseBesideARaise` (`:237`) | No check: a row not read is dated no earlier than those read, so it waits for the next backup (beside a restore's raise: only if it lies less than six hours below the raised date **and the record has its marker**, that is, not after a seeding that failed: ruling 203). With the same date as the last uploaded one it lies in the next run's window and is not in the record |
| First-run rows, `getFirstRunSmsItems` (`:88`) | No check, for the same reason; if the record holds the row, the first upload makes it forget it (2.9). Beside a restore's raise the next backup takes it only if the first upload was stored *before* that raise and the row lies less than six hours below it: an upload stored after the raise writes no marker, and the next backup counts the row as backed up (ruling 201) |
| `forward.moveToPosition(-1)` (`:290`) | Only sets the cursor back |
| `getMostRecentTimestampForQuery` (`:383`) | MMS and calls in Skip: still -1. Leftover 1 of SC-8 |

### 2.9 The first watermark and the record (PO-AB; AC-14)

**The loss.** Before the first upload the record holds SMS that no backup has uploaded: a first run with a contact group rejects sent SMS to others (the group's query returns *every* sent SMS) and records them. A first run tries recorded rows again. But the moment one SMS is uploaded there is a watermark, and from then on every run passes over what the record holds. Recorded SMS that this run has not reached are then never looked at again. Two ways not to reach them: the run stops at its limit, or its upload stops. Older than this story (U-070); with a limit ruling 197's first run records more of them than before.

**The cure (E-36), three lines in `setMaxSyncedDateAfterAppend`:**

```java
if (stored <= 0 && watermark > 0) {
    record.removeIf(entry -> SmsBackupWindow.dateOf(entry) >= watermark);
}
```

They stand before the appended row's own entry is added. **Why it is right:** a first run takes the rows in date order from the oldest and leaves none out (`getFirstRunSmsItems`, or the query itself). So when the first SMS is uploaded, every older row *that this run's query returns* has just been looked at in this very run and was rejected *now*: its entry is right and stays. One that a chosen group leaves out lies below the new watermark and is not asked for again, with or without its entry, except by the look-back's six hours after the group is widened. What is dated at or above it is either still to come in this run, which records it again if it is rejected again, or is not reached, and then must not be in the record. **Why "at or above":** SMS of the same date can stand behind the first one. In the model 128 of 20,000 histories with a widened group lose an SMS with ">", none with ">=". **No SMS of the phone goes up twice by this:** while no watermark above 0 is stored, the record holds no uploaded SMS dated above 0, because each such upload stores a watermark and only a Reset removes it, together with the record. `watermark > 0` keeps the record when the first SMS has no usable date; then there is still no watermark. This half of the condition has no test and no injection; without it rejected SMS would only be looked at again.

**Every case that passes the method**

| Case | Before | After | Why right |
|------|--------|-------|-----------|
| MMS, calls | their own date, `Prefs:184-186` | the same | The method returns before the cure |
| Every later backup: a watermark above 0 is stored | the record grows and is pruned | the same | `stored <= 0` is false (guard `laterUpload_…`; M-H27) |
| **An ordinary first backup without a limit, no group: the owner's case** | Every SMS uploaded once. The record can hold only SMS without an address (rejected earlier in this run, or in an earlier run without an upload) or a cut-off restore's one | **The same uploads in the same order.** Entries at or above the first upload go and are written again when the run comes to them; one of the first upload's own date can be looked at once more by the next backup | Guard `firstRun_withoutALimit_…`; 10,000 ordinary histories in the model: the same uploads with and without the cure |
| First backup with a limit, record empty | today's query | the same | Nothing to remove |
| … recorded entries dated before the first uploaded SMS | stay | stay | Looked at in this run, rejected again |
| … recorded entries dated after it | stay for ever | removed; looked at again | The cure |
| SMS without an address behind the stop | recorded, never convertible | Looked at **once** more: it takes a place of the limit in one later run, is recorded, and stays, because then a watermark is stored | `groupWidened_recordedSmsBehindTheStop_…` has one. Cost: for *k* of them at most *k* divided by the limit, rounded up, further runs that go on to the next rows; no standstill |
| A restore cut off between insert and raise, no watermark | one restored SMS in the record (below) | It may be uploaded once more | The accepted duplicate (below) |
| A restore beside the first backup | the lock is held for the whole read and write | the same | A raise before the write: `stored > 0`, the cure does not act. A raise after it: compared under the same lock. In between: nothing. What can be removed is the entry of the one SMS in flight. **After a raise before the first upload is stored,** entries above the raised date stay: ruling 200, second order (section 10) |
| A Reset while a backup is uploading | the Reset removes watermarks, record and marker; the next upload stores a watermark again (ruling 149) | the same, and that upload counts as a first one | The record then holds only what was rejected or restored since the Reset. A rejected SMS is looked at once more; nothing is lost |
| Watermark set by a restore, Skip, Reset; marker -1 | other methods | the same | `raiseSmsWatermark`, `setSmsWatermarkAndSeed`, `clearLastSyncData`, `markFirstRunDone` are not touched |
| Another run that is choosing its SMS | none can (one backup at a time) | the same | It would hear the entries that stay |

**The two sequences, step by step.** S = sent, outside the group; R = received, outside.

*Limit 1; S1, R1, R2, S2 by date.*

| Run | Rows taken | Uploaded | Record afterwards |
|-----|-----------|----------|-------------------|
| 1, group | S1 | - | S1 |
| 2, group | S1, S2 | - | S1, S2 |
| 3, everybody | S1 (recorded), R1; stops at R2 | S1: **S2's entry goes**; R1 | S1, R1 |
| 4 | R2 | R2 | S1, R1, R2 |
| 5 | S2 | **S2** (before: never) | all |

*No limit; S1, S2; the connection fails after the first upload.* Run 1, group: both recorded. Run 2, everybody: S1 uploaded, **S2's entry goes**, the upload of S2 fails. Run 3: S2 is above the watermark and not in the record: uploaded.

**Restored SMS uploaded again: the exact bound.** A restore writes an SMS's entry, inserts the SMS and raises the watermark, one SMS after the other (`RW:460-467`), and an SMS that is on the phone already gets no entry. So while there is **no** watermark, a restore has left at most **one** inserted SMS in the record: the one whose raise is missing. The bound is therefore *one SMS for each restore that was cut off between an insert and its raise*, or that is at that point when the first upload is stored; not a batch and not all restored SMS. Each goes up **at most once more** (model: 10,000 histories with one or two such restores, never twice).

*Is that covered?* A cut-off restore: **yes**, by ruling 89 and by the requirement's note as it stands ("a restored SMS when a first restore on a phone without a watermark was cut off before it raised the watermark (ruling 89)"); a first backup that runs to its end uploads that SMS already today. The cure adds only the runs that stop before it, which skipped it by luck. A restore beside the first backup: covered in substance by ruling 176, and by its words since **ruling 202**; the requirement now says "or stored its first upload", and AC-16 names the exception itself. The entry's form (date and digest) cannot tell a restored SMS from a rejected one, so a narrower cure would need a new stored format; for one duplicate that is not worth it.

**What stays.** (1) Once an SMS has been uploaded, an SMS that is rejected is recorded and not tried again when the group is widened later: the app's rule since U-070, here also for what the first uploading run itself rejects. A backup reads the group when it begins (`BW:205-212`, `:295-301`), so the group must be widened before the backup that makes the first upload *began*. (2) If the first watermark comes from a *restore* and not from an upload, rejected SMS dated above it keep their entry and are passed over: this method is not the one that writes it. It needs a group, a first backup without any upload, a restore, and then a widened group; "back up before you restore" (PO-Z) does not help there, because that backup uploaded nothing. The same happens with the group widened *before* the restore, if the restore's raise falls between a first backup's choice and its first stored upload, and that backup ends before the SMS above the raise; not starting a restore beside a first backup avoids this order. **Ruling 200:** a stated limit of the requirement. (3) If a restore raises the watermark after a first backup has chosen its SMS and before its first upload is stored, SMS dated at or below the raised date that this backup leaves waiting are not taken later (**ruling 201**; older than this story). (4) After an upgrade, a backup whose seeding failed writes no marker. If a restore then raises the watermark, the next backup counts the SMS still waiting at or below the raised date as backed up, also those less than six hours below it (**ruling 203**; older than this story). The facts of (2) to (4): section 10.

## 3. Exact Changes

| File | Start | After part 0 / 1 / 2 | Lines at the end |
|------|-------|----------------------|------------------|
| `service/BackupItemsFetcher.java` (`Fetcher`) | `a48a5138…` | - / `b42f4cd35e194628c1ea9ca8a880f5f401a49d94` / `e8e8585eb355dd40b767cd14ccbc59b6f63173c5` | `119 35` |
| `preferences/DataTypePreferences.java` (`Prefs`) | `4c62b6bc…` | - / `9be136c0c556821557ad4840eaebd0c50c51271b` / `4547002f2df19af6a8ab1ee5d69872e46feeb99e` | `31 4` |
| `service/BackupWorker.kt` (`BW`) | `d01ac664…` | - / - / `2d479c4dfea36440e6fa84eff57e4faa7d973400` | `3 5` |
| `service/RestoreWorker.kt` (`RW`) | `f5b9c5e5…` | - / - / `b5b89f3789c4f2fb08d4bf072045d66cb4dc213e` | `1 1` |
| `service/LateVisibleSmsCursor.java` (`Late`) | `f8e920a6…` | - / - / `5b4af203828db7b59e7cddb5a92a10298395525d` | `2 1` |
| `service/LateVisibleSmsFixtures.kt` (`Harness`) | `e00ce4bb…` | `6b0d64cd7e4ff4b670fad8a9edec6ca8337c4202` / - / - | `9 1` |
| `service/LateVisibleSmsOverlapAndGuardsTest.kt` (`Overlap`) | `1ccf5ed0…` | `9874c71d98f17acc61870620c0e4c182b20716c8` / - / - | `13 15` |
| `service/BackupWorkerIntegrationTest.kt` (`BackupIT`) | `2572525b…` | - / - / `1775252fb3752309533e94a7eb52b8dca22ae602` | `1 1` |
| `service/RestoreWorkerIntegrationTest.kt` (`RestoreIT`) | `6d210473…` | - / - / `5309c92cd8e615ac9b88f4f383e69ee1abc1aabb` | `3 3` |

Part 0 is test code and goes in with the new tests; part 1 is the reads (AC-1 to AC-5); part 2 the first run, the first watermark and the comments (AC-6, AC-7, AC-9, PO-AB). Every old text stands exactly once in the file at the moment its part is applied. The tool (T-1) reads the edits from here. In `selectRows` the loop variable of the window pass gets another name (`read`), because its value is needed behind the loop; the conditions that take or pass over a row keep their text.

#### E-1 Fetcher part 1

old:
```java
     * <p>U-084: a restore, a Reset or another backup may run at the same time. The rows are compared
```
new:
```java
     * <p>U-084: a restore, a Reset or a Skip may run at the same time. The rows are compared
```

#### E-2 Fetcher part 1

old:
```java
     * With nothing late and nothing dropped, the forward cursor is returned as it is.
     */
```
new:
```java
     * With nothing late, nothing dropped and no raise, the forward cursor is returned as it is.
     *
     * <p>U-085: rows are read as complete only when as many were read as the cursor announced. A message
     * store that dies between two pages keeps that number and answers "no more rows".
     */
```

#### E-3 Fetcher part 1

old:
```java
            // Upgrade (REQ-MODERNIZATION-020 AC-18): a watermark from the version before U-070 and no
            // record. Every SMS visible now within W below the watermark is treated as backed up
            // (today's outcome for it); an SMS that becomes visible later is backed up.
```
new:
```java
            // Upgrade (REQ-MODERNIZATION-020 AC-18): a watermark from the version before U-070 and no
            // marker. Every SMS visible now within W below the watermark is treated as backed up
            // (that version's outcome for it); an SMS that becomes visible later is backed up.
            // The same state arises when a restore has raised the watermark on a phone that had none.
            // The phone's own SMS of those six hours then count as backed up although nobody backed
            // them up, like the older ones below them (the owner's decision PO-Z: back up before a restore).
```

#### E-4 Fetcher part 1

old:
```java
                // U-082: false when an overlapping backup has seeded in the meantime; its record is used.
```
new:
```java
                // U-082: false when a Skip has written the marker in the meantime; its record is used.
```

#### E-5 Fetcher part 1

old:
```java
                // U-082: a failed query is not "no SMS". No marker is written and this run does not
                // look back; the next run seeds. Rows a restore recorded are still filtered below.
                Log.w(TAG, "BackupItemsFetcher: this backup does not look back, " + e.getMessage());
                lookBack = false;
            }
```
new:
```java
                // U-082: a failed query is not "no SMS". No marker is written and this run does not
                // look back; the next run seeds. Rows a restore recorded are still filtered below.
                // U-085: unless a Skip has written the marker meanwhile and has set no later date than this
                // run's watermark. Its record then covers this run's window. With a later date it does not:
                // it begins W below that date, and the SMS before it would be taken for late ones.
                lookBack = preferences.hasSmsBackupRecordMarker()
                        && preferences.getMaxSyncedDate(DataType.SMS) <= watermark;
                if (!lookBack) Log.w(TAG, "BackupItemsFetcher: this backup does not look back, " + e.getMessage());
            }
```

#### E-6 Fetcher part 1

old:
```java
        // First look, to count the late rows (after an upgrade with this run's seed or another backup's).
```
new:
```java
        // First look, to count the late rows (after an upgrade with this run's seed or a Skip's).
```

#### E-7 Fetcher part 1

old:
```java
        } catch (QueryFailedException e) {
            // U-082: newer SMS would raise the watermark past a late one nobody has looked for, so
            // this run takes no SMS at all and the next one catches up.
            Log.w(TAG, "BackupItemsFetcher: SMS are left to the next backup, " + e.getMessage());
            return emptyCursor();
        }
```
new:
```java
        } catch (QueryFailedException e) {
            return leftToTheNextBackup(e);
        }
```

#### E-8 Fetcher part 1

old:
```java
            for (int i = 0; window.moveToPosition(i); i++) {
                final String entry = SmsBackupWindow.entryOf(window);
                if (!isRecorded(before, entry)) lateBefore++;
                if (!isRecorded(stored, entry)) lateStored++;
            }
```
new:
```java
            int read = 0;
            for (; window.moveToPosition(read); read++) {
                final String entry = SmsBackupWindow.entryOf(window);
                if (!isRecorded(before, entry)) lateBefore++;
                if (!isRecorded(stored, entry)) lateStored++;
            }
            failIfEndedEarly(window, read, "window query");
```

#### E-9 Fetcher part 1

old:
```java
        } catch (RuntimeException e) {
            // U-082: until the rows are handed over, nobody else can close these cursors.
            window.close();
            if (forward != null) forward.close();
            throw e;
        }
    }

    /**
     * U-084: the forward rows, in the order of upload, of a run during which a restore or another backup
     * has raised the watermark. If it is raised further, a later run looks only at SMS less than W below
```
new:
```java
        } catch (QueryFailedException e) {
            closeBoth(window, forward);
            return leftToTheNextBackup(e);
        } catch (RuntimeException e) {
            closeBoth(window, forward);
            throw e;
        }
    }

    /** U-082: until the rows are handed over, nobody else can close these cursors. */
    private static void closeBoth(@NonNull Cursor window, @Nullable Cursor forward) {
        window.close();
        if (forward != null) forward.close();
    }

    /**
     * U-082: newer SMS would raise the watermark past a late one nobody has looked for, so this run
     * takes no SMS at all and the next one catches up. U-085: also when the window rows end early.
     */
    private static @NonNull Cursor leftToTheNextBackup(@NonNull QueryFailedException e) {
        Log.w(TAG, "BackupItemsFetcher: SMS are left to the next backup, " + e.getMessage());
        return emptyCursor();
    }

    /** U-085: {@code read} is the number of rows (not of entries) read before the cursor said "no more". */
    private static void failIfEndedEarly(@NonNull Cursor cursor, int read, @NonNull String query)
            throws QueryFailedException {
        if (read < cursor.getCount()) throw new QueryFailedException(query, "ended early", null);
    }

    /**
     * U-084: the forward rows, in the order of upload, of a run during which a restore or a Skip
     * has raised the watermark. If it is raised further, a later run looks only at SMS less than W below
```

#### E-10 Fetcher part 1

old:
```java
    /** The rows of both queries that the record does not hold. If it throws, the caller closes both cursors. */
```
new:
```java
    /**
     * The rows of both queries that the record does not hold. If it throws, the caller closes both cursors.
     * Only the window rows must be complete (U-085): a forward row that is not read is dated no earlier
     * than those that are, so it still waits for the next backup (beside a raise of the watermark only if
     * it is less than W below the raised one and the record has its marker: the price of such a raise).
     */
```

#### E-11 Fetcher part 1

old:
```java
                                              @NonNull Cursor window, @Nullable Cursor forward) {
        final List<Integer> late = new ArrayList<Integer>();
        int alreadyBackedUp = 0;
        for (int i = 0; window.moveToPosition(i); i++) {
            if (isRecorded(record, SmsBackupWindow.entryOf(window))) {
                alreadyBackedUp++;
            } else if (max <= 0 || late.size() < max) {
                late.add(i);
            }
        }
```
new:
```java
                                              @NonNull Cursor window, @Nullable Cursor forward)
            throws QueryFailedException {
        final List<Integer> late = new ArrayList<Integer>();
        int alreadyBackedUp = 0;
        int read = 0;
        for (; window.moveToPosition(read); read++) {
            if (isRecorded(record, SmsBackupWindow.entryOf(window))) {
                alreadyBackedUp++;
            } else if (max <= 0 || late.size() < max) {
                late.add(read);
            }
        }
        failIfEndedEarly(window, read, "window query");
```

#### E-12 Fetcher part 1

old:
```java
     * <p>U-082: when a query fails, or the newest date is not a number, nothing is written.
```
new:
```java
     * <p>U-082, U-085: when a query fails, its rows end early or cannot be read, or the newest date is
     * not a number, nothing is written.
```

#### E-13 Fetcher part 1

old:
```java
            if (!cursor.moveToFirst()) return DataType.Defaults.MAX_SYNCED_DATE;
            return cursor.getLong(0);
        } catch (SQLiteException e) { // BUG-031 item 9: a binary date cannot be read as a number
```
new:
```java
            if (!cursor.moveToFirst()) {
                failIfEndedEarly(cursor, 0, "newest-date query");
                return DataType.Defaults.MAX_SYNCED_DATE;
            }
            return cursor.getLong(0);
        } catch (SQLiteException e) { // BUG-031 item 9: a binary date cannot be read as a number
```

#### E-14 Fetcher part 1

old:
```java
    /** Reads the record entries of the rows and closes the cursor. */
    private static @NonNull Set<String> entriesOf(@NonNull Cursor cursor) {
        final Set<String> entries = new HashSet<String>();
        try {
            while (cursor.moveToNext()) {
                final String entry = SmsBackupWindow.entryOf(cursor);
                if (entry != null) entries.add(entry);
            }
        } finally {
```
new:
```java
    /**
     * Reads the record entries of the seed query's rows and closes the cursor. U-085: rows that end early
     * or cannot be read are a failed query. A row without an entry (its date is not a number) is a row read.
     */
    private static @NonNull Set<String> entriesOf(@NonNull Cursor cursor) throws QueryFailedException {
        final Set<String> entries = new HashSet<String>();
        try {
            int read = 0;
            for (; cursor.moveToNext(); read++) {
                final String entry = SmsBackupWindow.entryOf(cursor);
                if (entry != null) entries.add(entry);
            }
            failIfEndedEarly(cursor, read, "seed query");
        } catch (SQLiteException | IllegalStateException e) {
            throw new QueryFailedException("seed query", e);
        } finally {
```

#### E-15 Fetcher part 1

old:
```java
     * U-082: a query got no answer. The message names the query and the class of the exception,
     * never the exception's own text. Checked, so that every caller states what a failure means.
     */
    private static final class QueryFailedException extends Exception {
        QueryFailedException(@NonNull String query, @Nullable RuntimeException cause) {
            super("the " + query + " failed (" + (cause == null ? "no cursor" : cause.getClass().getSimpleName()) + ")", cause);
        }
    }
```
new:
```java
     * U-082: a query got no answer, or (U-085) not all of it. The message names the query and the class
     * of the exception, never the exception's own text. Checked, so that every caller states what a
     * failure means.
     */
    private static final class QueryFailedException extends Exception {
        QueryFailedException(@NonNull String query, @Nullable RuntimeException cause) {
            this(query, cause == null ? "no cursor" : cause.getClass().getSimpleName(), cause);
        }

        QueryFailedException(@NonNull String query, @NonNull String reason, @Nullable RuntimeException cause) {
            super("the " + query + " failed (" + reason + ")", cause);
        }
    }
```

#### E-16 Prefs part 1

old:
```java
     * U-082 (BUG-031, item 2 d): {@link #seedSmsBackupRecord} for a backup that found no marker and
     * then queried the phone. If an overlapping backup has written the marker since, nothing is
     * written: an SMS that became visible in between would be recorded although nobody uploaded it.
```
new:
```java
     * U-082 (BUG-031, item 2 d): {@link #seedSmsBackupRecord} for a backup that found no marker and
     * then queried the phone. If a Skip beside it has written the marker since, nothing is written:
     * an SMS that became visible in between would be recorded although nobody uploaded it.
```

#### E-17 Fetcher part 2

old:
```java
                // Without a watermark the record is not consulted (BUG-031, item 5). A restore on a new
                // phone that was cut off between its first insert and the raise of the watermark can
                // therefore cause one duplicate. Kept for two reasons. Rows dropped after the query's
                // LIMIT could leave a phone with a per-run limit with nothing to upload in every run.
                // And the record also holds rows the converter rejected: a first run would no longer try
                // them, and could end without an upload.
            }
        }
```
new:
```java
                // Without a watermark no row is dropped because the record holds it (BUG-031, item 5). A
                // restore on a new phone that was cut off between its first insert and the raise of the
                // watermark can therefore cause one duplicate. Kept because the record also holds the rows
                // the converter has rejected, and a first run tries them again: a backup that begins with a
                // widened contact group uploads them, as long as no SMS has been uploaded before it. Those it
                // does not reach go to the next ones (DataTypePreferences.setMaxSyncedDateAfterAppend).
                // U-085 (item 12): they take no place of the per-run limit, though. Otherwise as many
                // rejected rows as the limit, dated before all others, would be all that any run looks at.
                if (max > 0) {
                    final Set<String> record = preferences.getSmsBackupRecord();
                    if (!record.isEmpty()) return getFirstRunSmsItems(record, group, max);
                }
            }
        }
```

#### E-18 Fetcher part 2

old:
```java
    /**
     * U-070 (REQ-MODERNIZATION-020, BUG-021): the SMS rows of a run once a watermark exists.
```
new:
```java
    /**
     * U-085 (BUG-031, item 12): the SMS rows of a first run with a per-run limit, once the record holds an
     * entry. The query of every first run, but without its LIMIT: how many of its rows are recorded is not
     * known. In date order come at most {@code max} rows that the record does not hold, and every recorded
     * row before the next one of those. A run can so upload more than the limit, if recorded rows are no
     * longer rejected. Rows that end early need no answer here: see selectRows.
     */
    private @NonNull Cursor getFirstRunSmsItems(@NonNull Set<String> record, @Nullable ContactGroupIds group, int max) {
        final Cursor rows = performQuery(queryBuilder.buildQueryForDataType(DataType.SMS, group, -1));
        final List<Integer> chosen = new ArrayList<Integer>();
        try {
            int counted = 0;
            for (int i = 0; rows.moveToPosition(i); i++) {
                if (!isRecorded(record, SmsBackupWindow.entryOf(rows)) && ++counted > max) break;
                chosen.add(i);
            }
        } catch (RuntimeException e) {
            rows.close();
            throw e;
        }
        return LateVisibleSmsCursor.of(emptyCursor(), new ArrayList<Integer>(), rows, chosen);
    }

    /**
     * U-070 (REQ-MODERNIZATION-020, BUG-021): the SMS rows of a run once a watermark exists.
```

#### E-19 Prefs part 2

old:
```java
     * restore, a Reset, Skip or another backup's upload falls between the three values. Only the
     * first-run marker of -1 (BackupWorker, nothing to back up) is written without it.
     */
```
new:
```java
     * restore, a Reset or a Skip falls between the three values.
     */
```

#### E-20 Prefs part 2

old:
```java
    public void clearLastSyncData() {
```
new:
```java
    /**
     * U-085: the first-run marker. A backup that has found nothing on a phone without any watermark sets
     * those of SMS and MMS to -1, so that it is no longer the first one. The check and the write are one
     * step under the record's lock: a date that a restore stores at the same time is never replaced.
     *
     * @return true when the marker has been written; false when some data type already had a watermark
     */
    public boolean markFirstRunDone() {
        synchronized (SMS_RECORD_LOCK) {
            for (DataType type : DataType.values()) {
                if (sharedPreferences.contains(type.maxSyncedPreference)) return false;
            }
            return sharedPreferences.edit()
                .putLong(DataType.SMS.maxSyncedPreference, MAX_SYNCED_DATE)
                .putLong(MMS.maxSyncedPreference, MAX_SYNCED_DATE)
                .commit();
        }
    }

    public void clearLastSyncData() {
```

#### E-21 BW part 2

old:
```kotlin
                // First-backup sentinel: write MAX_SYNCED_DATE so future runs know a backup was done
                if (preferences.isFirstBackup) {
                    preferences.dataTypePreferences.setMaxSyncedDate(DataType.SMS, DataType.Defaults.MAX_SYNCED_DATE)
                    preferences.dataTypePreferences.setMaxSyncedDate(DataType.MMS, DataType.Defaults.MAX_SYNCED_DATE)
                }
```
new:
```kotlin
                // First-backup sentinel, so that future runs know a backup was done. U-085: written only
                // while there is no watermark, checked under the record's lock (a restore may run beside).
                preferences.dataTypePreferences.markFirstRunDone()
```

#### E-22 RW part 2

old:
```kotlin
            // the watermark. The watermark raise below is unchanged.
```
new:
```kotlin
            // the watermark. The watermark is raised below, after the insert.
```

#### E-23 Late part 2

old:
```java
 * rows of the look-back (window) query first, then the accepted rows of the forward query,
 * each group in the provider's ascending date order. Only positions are mapped; every value
```
new:
```java
 * rows of the look-back (window) query first, then the accepted rows of the forward query,
 * each group in the order the fetch has chosen: normally the provider's date order; beside a
 * raise of the watermark the forward group has two parts. Only positions are mapped; every value
```

#### E-24 Harness part 0

old:
```kotlin
import kotlinx.coroutines.runBlocking
import org.robolectric.shadows.ShadowContentResolver
```
new:
```kotlin
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import org.robolectric.shadows.ShadowContentResolver
```

#### E-25 Harness part 0

old:
```kotlin
     * the worker's preferences object; [engine] may replace its WorkerEngineFactory.
     */
```
new:
```kotlin
     * the worker's preferences object; [engine] may replace its WorkerEngineFactory.
     *
     * U-085: the run has the limit of [bounded]. A backup that waits for a turn nobody gives back is
     * suspended; without a limit it would hold the whole test run and name no test. The limit ends a run
     * only where it suspends, not inside a call that blocks its thread.
     */
```

#### E-26 Harness part 0

old:
```kotlin
        return runBlocking { worker.doWork() }
```
new:
```kotlin
        return runBlocking {
            withTimeoutOrNull(6 * TURN_LIMIT_MS) { worker.doWork() }
                ?: throw AssertionError("the backup has not ended within ${6 * TURN_LIMIT_MS} ms: does an earlier one still have the turn?")
        }
```

#### E-27 Overlap part 0

old:
```kotlin
 * U-070, additions asked for by its code review. M-2: overlapping runs lose no message and upload
 * each at most twice, and the record's lock keeps every entry. L-3: the widened row limit, a
 * rejected row above the watermark, and equal dates split by the per-run limit.
 *
 * The two overlap tests run one fixed interleaving each, on one thread, through the hooks of the
 * provider double and the recording transport. They do not explore other interleavings.
 */
```
new:
```kotlin
 * U-070, additions asked for by its code review. M-2: overlapping runs lose no message and upload
 * each once, and the record's lock keeps every entry. L-3: the widened row limit, a
 * rejected row above the watermark, and equal dates split by the per-run limit.
 *
 * The two overlap tests run fixed interleavings, through the hooks of the provider double and the
 * recording transport, and do not explore others. In the first the busy backup has a thread of its
 * own, because the second one waits for it (U-086); in the second the restore runs inside the
 * backup, on the same thread.
 */
```

#### E-28 Overlap part 0

old:
```kotlin
    private fun assertEachUploadedOnceOrTwice(rows: Collection<Long>, uploads: List<Long>) {
        val counts = uploads.groupingBy { it }.eachCount()
        rows.forEach { assertWithMessage("uploads of row $it (all uploads: $uploads)").that(counts[it] ?: 0).isIn(1..2) }
    }

```
new:
```kotlin
```

#### E-29 Overlap part 0

old:
```kotlin
    fun overlap_secondBackupInsideTheFirst_noRowLost_atMostTwice_thirdRunUploadsNothing() {
```
new:
```kotlin
    fun overlap_secondBackupWaitsForTheFirst_everyRowUploadedOnce_thirdRunUploadsNothing() {
```

#### E-30 Overlap part 0

old:
```kotlin
     * watermark) goes. Every phone row is uploaded, also the late one that the raise left more
     * than W below the watermark; no row is uploaded more than twice over all runs (the one whose
     * entry was pruned may be: accepted limitation); no restored row is uploaded.
     */
    @Test
    fun overlap_restoreRaisesTheWatermarkAndPrunesInsideABackup_noRowLost_atMostOneDuplicate() {
```
new:
```kotlin
     * watermark) goes. Every phone row is uploaded once over all runs: also the late one that the
     * raise left more than W below the watermark, and also the one whose entry was pruned, because
     * the backup knows the record of its start (U-084). No restored row is uploaded.
     */
    @Test
    fun overlap_restoreRaisesTheWatermarkAndPrunesInsideABackup_everyRowUploadedOnce() {
```

#### E-31 Overlap part 0

old:
```kotlin
        assertEachUploadedOnceOrTwice(phoneRows, uploads)
        assertWithMessage("uploads of restored rows").that(uploads - phoneRows.toSet()).isEmpty()
```
new:
```kotlin
        assertWithMessage("uploads of all runs").that(uploads).containsExactlyElementsIn(phoneRows)
```

#### E-32 BackupIT part 2

old:
```kotlin
    // INV-3 backoff cap in doWork (covers the cap-exceeded early-return branch)
```
new:
```kotlin
    // INV-3 backoff cap in doWork (applied where a run asks for a retry, U-081)
```

#### E-33 RestoreIT part 2

old:
```kotlin
    // INV-3 backoff cap — doWork early-exit branch
```
new:
```kotlin
    // INV-3 backoff cap in doWork (applied where a run asks for a retry, U-081)
```

#### E-34 RestoreIT part 2

old:
```kotlin
     * returns [Result.failure] with reason "backoff_cap_exceeded" before calling any
     * transport methods.
     */
```
new:
```kotlin
     * returns [Result.failure] with reason "backoff_cap_exceeded" instead of the retry the
     * run asked for.
     */
```

#### E-35 Prefs part 2

old:
```java
     * marker is written only if the stored watermark was not above 0 or the marker is already
     * there, so this write can never hide the need for the upgrade seeding.
     */
```
new:
```java
     * marker is written only if the stored watermark was not above 0 or the marker is already
     * there, so this write can never hide the need for the upgrade seeding.
     *
     * <p>U-085: the first watermark also makes the record forget the rows dated at or above it. Before
     * it the record holds only rows that no backup has uploaded: rejected ones, which a first run tries
     * again, and one that a restore was inserting when it was cut off. Kept, they would be passed over
     * from now on, also those this first run has not reached. A rejected row that stays rejected is
     * recorded again when a backup looks at it; the restored one may be uploaded once more.
     */
```

#### E-36 Prefs part 2

old:
```java
            final Set<String> record = getSmsBackupRecord();
            if (appendedRows != null) {
```
new:
```java
            final Set<String> record = getSmsBackupRecord();
            if (stored <= 0 && watermark > 0) {
                record.removeIf(entry -> SmsBackupWindow.dateOf(entry) >= watermark);
            }
            if (appendedRows != null) {
```

#### E-37 Overlap part 0

old:
```kotlin
        assertThat(backupPreferences).isNotSameInstanceAs(restorePreferences)

```
new:
```kotlin
        assertThat(backupPreferences).isNotSameInstanceAs(restorePreferences)
        // The write of the first watermark makes the record forget rows on purpose (U-085); this is a later one.
        backupPreferences.setMaxSyncedDate(DataType.SMS, D - 1)

```

## 4. New Files

#### F-1 `app/src/test/java/com/zegoggles/smssync/service/ShortReadTestFixtures.kt`

Blob `51661f0736541122e2079044fbf4e5e083580d75`. The cursor that ends early, its provider, the two helpers for a second thread, a restore. Not counted by the coverage report (class names).

```kotlin
package com.zegoggles.smssync.service

import android.content.ContentProvider
import android.content.ContentValues
import android.content.SharedPreferences
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import androidx.preference.PreferenceManager
import androidx.work.ListenableWorker
import androidx.work.testing.TestListenableWorkerBuilder
import com.zegoggles.smssync.preferences.Preferences
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout

/*
 * U-085: a message store that stops answering halfway, and a second thread between two looks at the
 * preferences. Every class here has "Test" in its name, so that the coverage report leaves it out.
 */

/** U-085: from row [row] on (0 is the first), in pass [pass] and every later one, a move answers false, or throws. */
internal class EarlyEndTestFault(val row: Int, val pass: Int = 1, val exception: (() -> RuntimeException)? = null)

/**
 * U-085: a cursor that keeps the number of rows it announced and stops handing them over, as Android's
 * cursor does when the provider's process dies between two pages. A pass begins with a move to row 0.
 */
internal class ShortReadTestCursor(names: Array<String>, private val fault: EarlyEndTestFault?) : MatrixCursor(names) {
    private var pass = 0

    override fun onMove(oldPosition: Int, newPosition: Int): Boolean {
        if (newPosition == 0) pass++
        if (fault != null && pass >= fault.pass && newPosition >= fault.row) {
            fault.exception?.let { throw it() }
            return false
        }
        return super.onMove(oldPosition, newPosition)
    }
}

/**
 * U-085: the SMS authority of a [ProviderDouble] whose answers can end early. Every query goes to [rows],
 * which selects, sorts and records as before; the result is copied into a [ShortReadTestCursor].
 */
internal class ShortReadTestProvider(private val rows: ProviderDouble) : ContentProvider() {
    private val faults = mutableMapOf<SmsQuery, EarlyEndTestFault>()
    private var rowWithoutKey: SmsQuery? = null
    /** Every query since the last [clear] and the cursor it got. */
    val answers = mutableListOf<Pair<SmsQuery, Cursor>>()

    fun endEarly(query: SmsQuery, fault: EarlyEndTestFault) { faults[query] = fault }

    /** The answers of [query] get one more row, at the end, whose date is not a number. */
    fun addRowWithoutKey(query: SmsQuery) { rowWithoutKey = query }

    fun clear() {
        faults.clear()
        rowWithoutKey = null
        answers.clear()
    }

    override fun onCreate() = true
    override fun getType(uri: Uri): String? = rows.getType(uri)
    override fun insert(uri: Uri, values: ContentValues?): Uri? = rows.insert(uri, values)
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?) =
        rows.update(uri, values, selection, selectionArgs)
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?) =
        rows.delete(uri, selection, selectionArgs)

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?,
                       selectionArgs: Array<out String>?, sortOrder: String?): Cursor? {
        val query = SmsQuery.of(projection, selection)
        val source = rows.query(uri, projection, selection, selectionArgs, sortOrder) ?: return null
        val copy = ShortReadTestCursor(source.columnNames, faults[query])
        while (source.moveToNext()) {
            copy.addRow(Array<Any?>(source.columnCount) { column ->
                when (source.getType(column)) {
                    Cursor.FIELD_TYPE_NULL -> null
                    Cursor.FIELD_TYPE_INTEGER -> source.getLong(column)
                    else -> source.getString(column)
                }
            })
        }
        if (query == rowWithoutKey) copy.addRow(Array<Any?>(source.columnCount) { "not a number" })
        source.close()
        answers.add(query to copy)
        return copy
    }
}

/** U-085: the app's preferences. The hooks are called when a key has been looked up, before the app gets the answer. */
internal class WatchedTestPreferences(
    h: LateSmsHarness,
    private val afterContains: (key: String?) -> Unit = {},
    private val afterGetLong: (key: String?) -> Unit = {}
) : SharedPreferences by PreferenceManager.getDefaultSharedPreferences(h.context) {
    private val stored = PreferenceManager.getDefaultSharedPreferences(h.context)

    override fun contains(key: String?): Boolean = stored.contains(key).also { afterContains(key) }
    override fun getLong(key: String?, defValue: Long): Long = stored.getLong(key, defValue).also { afterGetLong(key) }
}

/** U-085: another operation of the app, on a thread of its own, begun while the calling thread stands between two reads. */
internal class SecondTestThread(private val action: () -> Unit) {
    var started = false
        private set
    private var failure: Throwable? = null
    private val thread = Thread { try { action() } catch (t: Throwable) { failure = t } }.apply { isDaemon = true }

    /**
     * Starts the operation and looks at it every 10 ms until it has ended, or has waited for a lock at 50
     * looks in a row: then the calling thread holds that lock, and the operation goes on once it is
     * released. Ends after 3000 looks at the latest.
     */
    fun startAndWatch(): String {
        started = true
        thread.start()
        var blocked = 0
        repeat(3_000) {
            thread.join(10)
            if (!thread.isAlive) return ENDED
            blocked = if (thread.state == Thread.State.BLOCKED) blocked + 1 else 0
            if (blocked == 50) return WAITS
        }
        return "has neither ended nor waited for a lock"
    }

    /** Waits for the end of the operation, a minute at most, and passes on its failure. */
    fun finish() {
        thread.join(6 * TURN_LIMIT_MS)
        failure?.let { throw it }
        check(started && !thread.isAlive) { "fixture: the other operation " + if (started) "has not ended" else "was never started" }
    }

    companion object {
        const val ENDED = "has ended"
        const val WAITS = "waits for the lock"
    }
}

/** U-085: an SMS as a restore inserts it. */
internal fun restoredTestSms(date: Long) = ContentValues().apply {
    put("date", date); put("address", "+15550300001"); put("body", "restored $date"); put("type", SmsFixture.INBOX); put("read", 1)
}

/** U-085: one restore through RestoreWorker's insert loop, which must succeed. */
internal fun LateSmsHarness.restoreInTest(vararg items: ContentValues) {
    val worker = TestListenableWorkerBuilder<RestoreWorker>(context)
        .setWorkerFactory(RestoreWorker.TestableRestoreWorkerFactory(InMemoryCheckpointStore(), RestoreInsertInterceptor.NoOp))
        .build()
    val result = runBlocking {
        withTimeout(6 * TURN_LIMIT_MS) { worker.executeRestoreWithValues(items.toList(), 0, Preferences(context), context, "u085") }
    }
    check(result is ListenableWorker.Result.Success) { "fixture: the restore ended with $result" }
}
```

#### F-2 `app/src/test/java/com/zegoggles/smssync/service/SmsShortReadTest.kt`

Blob `5f9f08d437fa86edf8469f288d330b26ba82d9e6`. 14 tests.

```kotlin
package com.zegoggles.smssync.service

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteException
import android.provider.CallLog
import android.util.Log
import androidx.work.ListenableWorker
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.preferences.DataTypePreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.service.SmsFixture.D
import com.zegoggles.smssync.service.SmsFixture.HOUR
import com.zegoggles.smssync.service.SmsFixture.SENT
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/**
 * U-085 (BUG-031, item 11 and the leftovers of U-082 and U-084): a read of the phone's SMS that ends
 * early, or fails at a row, is not taken for a complete one. Driven through BackupWorker.doWork, except
 * where a test calls the fetcher to see the rows of one fetch.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class SmsShortReadTest {

    private lateinit var h: LateSmsHarness
    private lateinit var reads: ShortReadTestProvider
    private val preferences: DataTypePreferences get() = h.dataTypePreferences

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        h = LateSmsHarness(RuntimeEnvironment.application)
        reads = ShortReadTestProvider(h.sms)
        registerProvider(h.context, "sms", reads)
    }

    /** The provider of story U-082, for an unreadable cell, a query without an answer or one that throws. */
    private fun useFaults() = SmsProviderFaults(h.sms).also { registerProvider(h.context, "sms", it) }

    /** One backup, which must succeed. */
    private fun backup(): RecordingTransport {
        val transport = RecordingTransport()
        assertWithMessage("end of the backup").that(h.backup(transport)).isInstanceOf(ListenableWorker.Result.Success::class.java)
        return transport
    }

    /** What a backup uploaded, in order, as "TYPE id". */
    private fun uploads(t: RecordingTransport) = t.appended.map {
        Regex("X-smssync-datatype=([A-Z]+)").find(it.canonical)!!.groupValues[1] + " " + it.smsId
    }

    private fun warnings(beginning: String) = workerLogs(Log.WARN).map { it.msg }.filter { it.startsWith(beginning) }

    private fun fetch(): Cursor =
        BackupItemsFetcher(h.context.contentResolver, BackupQueryBuilder(preferences)).getItemsForDataType(DataType.SMS, null, -1)

    /** The ids of the rows of one fetch, in order. */
    private fun fetchedIds(): List<Long> = fetch().use { cursor ->
        generateSequence { if (cursor.moveToNext()) cursor.getLong(cursor.getColumnIndexOrThrow("_id")) else null }.toList()
    }

    private fun assertNothingPrivate(result: ListenableWorker.Result) {
        val reason = result.outputData.getString(BackupWorker.KEY_FAILURE_REASON)
        val logged = ShadowLog.getLogs().filter { it.type >= Log.DEBUG }
            .flatMap { item -> listOf(item.msg) + generateSequence(item.throwable) { it.cause }.map { it.message } }
        (logged + reason).filterNotNull().forEach {
            assertThat(it).doesNotContain(SENDER)
            assertThat(it).doesNotContain(TEXT)
        }
    }

    // ---- AC-1, AC-4: the seeding after an upgrade ----------------------------------------------------

    /**
     * A watermark D without a marker, five SMS below it and one above. [spoil] makes the seed query give
     * two rows of the five it announces; [repair] ends that.
     */
    private fun incompleteSeedAtUpgrade(cause: String, repair: () -> Unit = { reads.clear() }, spoil: () -> Unit) {
        preferences.setMaxSyncedDate(DataType.SMS, D)
        (1..5).forEach { h.sms.add(D - it * HOUR, SENDER, TEXT) }
        val above = h.sms.add(D + MINUTE, "+15550200009", "above the watermark")
        spoil()
        ShadowLog.clear()
        val transport = RecordingTransport()
        val result = h.backup(transport)
        assertWithMessage("end of the backup").that(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
        assertWithMessage("uploads beside the incomplete seeding").that(uploads(transport)).containsExactly("SMS $above")
        assertWithMessage("marker after the incomplete seeding").that(preferences.hasSmsBackupRecordMarker()).isFalse()
        assertWithMessage("warnings").that(warnings("BackupItemsFetcher: this backup does not look back"))
            .containsExactly("BackupItemsFetcher: this backup does not look back, the seed query failed ($cause)")
        assertNothingPrivate(result)

        repair()
        assertWithMessage("transport calls of the run that seeds").that(backup().calls).isEmpty()
        assertWithMessage("marker after the seeding").that(preferences.hasSmsBackupRecordMarker()).isTrue()
    }

    /** AC-1. */
    @Test
    fun shortSeed_upgrade() = incompleteSeedAtUpgrade("ended early") { reads.endEarly(SmsQuery.SEED, EarlyEndTestFault(row = 2)) }

    /** AC-4: the move to a further row throws. */
    @Test
    fun seedReadError_upgrade_move() = incompleteSeedAtUpgrade("SQLiteException") {
        reads.endEarly(SmsQuery.SEED, EarlyEndTestFault(row = 2) { SQLiteException("fixture: $SENDER $TEXT") })
    }

    /** AC-4: a cell cannot be read. */
    @Test
    fun seedReadError_upgrade_cell() {
        val faults = useFaults()
        incompleteSeedAtUpgrade("IllegalStateException", repair = { faults.clear() }) { faults.markCell(SmsQuery.SEED, unreadableText()) }
    }

    private fun unreadableText() = CellFault(2, "body", 1) { IllegalStateException("fixture: $SENDER $TEXT") }

    /** AC-1, guard: rows are counted, not entries. The seed query's last row has no key; the seeding is complete. */
    @Test
    fun seedRowWithoutKey_isNotAShortRead() {
        preferences.setMaxSyncedDate(DataType.SMS, D)
        (1..2).forEach { h.sms.add(D - it * HOUR, SENDER, "on the phone $it") }
        reads.addRowWithoutKey(SmsQuery.SEED)
        assertWithMessage("transport calls").that(backup().calls).isEmpty()
        assertWithMessage("rows of the seed query").that(reads.answers.single { it.first == SmsQuery.SEED }.second.count).isEqualTo(3)
        assertWithMessage("marker after a complete seeding").that(preferences.hasSmsBackupRecordMarker()).isTrue()
        assertThat(preferences.getSmsBackupRecord()).hasSize(2)
    }

    // ---- AC-2, AC-4: Skip ----------------------------------------------------------------------------

    /** What Skip can change for SMS. */
    private fun state(): List<Any> =
        listOf(h.watermark(), preferences.getSmsBackupRecord(), preferences.hasSmsBackupRecordMarker())

    /** Five SMS within six hours, an older watermark without a marker, one recorded SMS; Skip cannot read all of [query]. */
    private fun skipFails(query: String, cause: String, repair: () -> Unit = { reads.clear() }, spoil: () -> Unit) {
        (0..4).forEach { h.sms.add(D - it * HOUR, SENDER, TEXT) }
        preferences.setMaxSyncedDate(DataType.SMS, D - 10 * HOUR)
        preferences.recordRestoredSms(ContentValues().apply { put("date", D - HOUR); put("address", SENDER); put("body", TEXT) })
        val before = state()
        spoil()
        ShadowLog.clear()
        val transport = RecordingTransport()
        val result = h.backup(transport, skip = true)
        assertWithMessage("end of the Skip").that(result).isInstanceOf(ListenableWorker.Result.Failure::class.java)
        assertWithMessage("Skip warnings").that(warnings("BackupItemsFetcher: Skip not done"))
            .containsExactly("BackupItemsFetcher: Skip not done, nothing is changed, the $query failed ($cause)")
        assertWithMessage("watermark, record and marker after Skip").that(state()).isEqualTo(before)
        assertThat(transport.calls).isEmpty()
        assertNothingPrivate(result)

        repair()
        assertThat(h.backup(RecordingTransport(), skip = true)).isInstanceOf(ListenableWorker.Result.Success::class.java)
        assertWithMessage("transport calls of the backup after a complete Skip").that(backup().calls).isEmpty()
    }

    /** AC-2 (a). */
    @Test
    fun shortSeed_skip() = skipFails("seed query", "ended early") { reads.endEarly(SmsQuery.SEED, EarlyEndTestFault(row = 2)) }

    /** AC-2 (b): one row is announced, and the move to it answers false. */
    @Test
    fun shortNewest_skip() = skipFails("newest-date query", "ended early") { reads.endEarly(SmsQuery.NEWEST_DATE, EarlyEndTestFault(row = 0)) }

    /** AC-4: the move to a further row throws. */
    @Test
    fun seedReadError_skip_move() = skipFails("seed query", "SQLiteException") {
        reads.endEarly(SmsQuery.SEED, EarlyEndTestFault(row = 2) { SQLiteException("fixture: $SENDER $TEXT") })
    }

    /** AC-4: a cell cannot be read. */
    @Test
    fun seedReadError_skip_cell() {
        val faults = useFaults()
        skipFails("seed query", "IllegalStateException", repair = { faults.clear() }) { faults.markCell(SmsQuery.SEED, unreadableText()) }
    }

    // ---- AC-3: the look-back's window ------------------------------------------------------------------

    /**
     * Two uploaded SMS (D - 5 h 30 min and D), a late one at D - 5 h, a new one at D + 2 h, an MMS and a
     * call. From pass [pass] on, the window rows end after the first of three.
     */
    private fun shortWindow(pass: Int) {
        h.sms.add(D - 5 * HOUR - 30 * MINUTE, SENDER, "recorded")
        h.sms.add(D, SENDER, "watermark row")
        assertThat(backup().appended).hasSize(2)
        val mms = h.registerMms()
        registerProvider(h.context, "mms", MmsWithAddressAndText(mms, SENDER))
        val calls = h.registerCallLog()
        preferences.setBackupEnabled(true, DataType.CALLLOG)
        val late = h.sms.add(D - 5 * HOUR, SENDER, "late")
        val new = h.sms.add(D + 2 * HOUR, SENDER, "new")
        val waitingMms = mms.add(D / 1000 + 60, null, null, type = SENT)
        val waitingCall = calls.add(D + MINUTE, SENDER, null, type = CallLog.Calls.INCOMING_TYPE)

        reads.clear()
        reads.endEarly(SmsQuery.WINDOW, EarlyEndTestFault(row = 1, pass = pass))
        ShadowLog.clear()
        assertWithMessage("uploads beside the incomplete window").that(uploads(backup()))
            .containsExactly("MMS $waitingMms", "CALLLOG $waitingCall").inOrder()
        assertWithMessage("watermark after the incomplete window").that(h.watermark()).isEqualTo(D)
        assertWithMessage("warnings").that(warnings("BackupItemsFetcher: SMS are left to the next backup"))
            .containsExactly("BackupItemsFetcher: SMS are left to the next backup, the window query failed (ended early)")
        val expected = if (pass == 1) listOf(SmsQuery.WINDOW) else listOf(SmsQuery.WINDOW, SmsQuery.FORWARD)
        assertWithMessage("SMS queries").that(reads.answers.map { it.first }).isEqualTo(expected)
        assertWithMessage("cursors left open").that(reads.answers.filter { !it.second.isClosed }).isEmpty()

        reads.clear()
        assertWithMessage("uploads of the next backup").that(uploads(backup())).containsExactly("SMS $late", "SMS $new").inOrder()
        assertThat(backup().calls).isEmpty()
    }

    @Test
    fun shortWindow_firstPass() = shortWindow(pass = 1)

    @Test
    fun shortWindow_secondPass() = shortWindow(pass = 2)

    /**
     * Guard (hand-over of U-084): a window row that cannot be read in the first pass still fails the whole
     * run (ruling 197, SC-2), and the window cursor is closed. There is no forward cursor yet.
     */
    @Test
    fun windowReadError_firstPass_failsTheFetch_cursorClosed() {
        preferences.setMaxSyncedDate(DataType.SMS, D)
        h.sms.add(D - HOUR, SENDER, "on the phone")
        val faults = useFaults()
        faults.markCell(SmsQuery.WINDOW, CellFault(0, "body", 1) { IllegalStateException("fixture: row not readable") })
        val thrown = assertThrows(IllegalStateException::class.java) { fetch() }
        assertThat(thrown).hasMessageThat().isEqualTo("fixture: row not readable")
        assertWithMessage("window cursor closed").that(faults.lastCursor(SmsQuery.WINDOW).isClosed).isTrue()
    }

    // ---- AC-5: the marker after a failed seeding -------------------------------------------------------

    /** AC-5: the marker is written, and an SMS becomes visible, while the seed query is on its way to no answer. */
    @Test
    fun failedSeed_markerWrittenMeanwhile_looksBack() {
        preferences.setMaxSyncedDate(DataType.SMS, D)
        val hidden = h.sms.add(D - HOUR, SENDER, "hidden")
        h.sms.hide(hidden)
        useFaults().answer(SmsQuery.SEED) {
            Preferences(h.context).dataTypePreferences.seedSmsBackupRecord(emptyList())
            h.sms.release(hidden)
            null
        }
        ShadowLog.clear()
        assertWithMessage("rows of this fetch").that(fetchedIds()).containsExactly(hidden)
        assertThat(warnings("BackupItemsFetcher: this backup does not look back")).isEmpty()
    }

    /**
     * Guard: since U-086 only a Skip can write the marker beside a backup, and its record begins six hours
     * below the date it sets. Here that is D + 4 h, so the record does not hold the SMS at D - 1 h, which
     * the version before U-070 backed up. It must not be taken for a late one.
     */
    @Test
    fun failedSeed_skipMeanwhileSetsALaterDate_olderSmsNotUploaded() {
        preferences.setMaxSyncedDate(DataType.SMS, D)
        h.sms.add(D - HOUR, SENDER, "backed up by the old version")
        h.sms.add(D + 10 * HOUR, SENDER, "skipped")
        val faults = useFaults()
        faults.answer(SmsQuery.SEED) {
            faults.clear()
            BackupItemsFetcher(h.context.contentResolver, BackupQueryBuilder(preferences)).skipSms(preferences)
            null
        }
        assertWithMessage("rows of this fetch").that(fetchedIds()).isEmpty()
        assertWithMessage("the Skip ran").that(h.watermark()).isEqualTo(D + 10 * HOUR)
        assertThat(preferences.hasSmsBackupRecordMarker()).isTrue()
    }

    // ---- Hand-over of U-082 ----------------------------------------------------------------------------

    /** Guard: a missing permission is not a failed read, at any SMS query and at a further row. It ends the run with its own reason. */
    @Test
    fun missingPermission_isNotAFailedRead() {
        h.sms.add(D - HOUR, SENDER, TEXT)
        h.sms.add(D, SENDER, TEXT)
        fun assertRefused(point: String, skip: Boolean) {
            ShadowLog.clear()
            val before = state()
            val result = h.backup(RecordingTransport(), skip = skip)
            assertWithMessage("reason at $point").that(result.outputData.getString(BackupWorker.KEY_FAILURE_REASON)).isEqualTo("missing_permission")
            assertWithMessage("state at $point").that(state()).isEqualTo(before)
            assertWithMessage("warnings at $point").that(warnings("BackupItemsFetcher:")).isEmpty()
        }
        fun queryRefused(query: SmsQuery, point: String, skip: Boolean) {
            useFaults().answer(query) { throw SecurityException("fixture") }
            assertRefused(point, skip)
        }
        queryRefused(SmsQuery.NEWEST_DATE, "Skip's newest-date query", skip = true)
        queryRefused(SmsQuery.SEED, "Skip's seed query", skip = true)
        registerProvider(h.context, "sms", reads)
        reads.endEarly(SmsQuery.SEED, EarlyEndTestFault(row = 1) { SecurityException("fixture") })
        assertRefused("a row of Skip's seed query", skip = true)
        preferences.setMaxSyncedDate(DataType.SMS, D)
        queryRefused(SmsQuery.SEED, "the upgrade's seed query", skip = false)
        preferences.seedSmsBackupRecord(emptyList())
        queryRefused(SmsQuery.WINDOW, "the window query", skip = false)
        queryRefused(SmsQuery.FORWARD, "the forward query", skip = false)
    }

    private companion object {
        const val MINUTE = 60_000L
        const val SENDER = "+15550200001"
        /** The text of a message; it must never reach a log line or a failure reason. */
        const val TEXT = "private text 271828"
    }
}
```

#### F-3 `app/src/test/java/com/zegoggles/smssync/service/SmsFirstRunTest.kt`

Blob `cff0ae157adc9a595aeeee232fed4aa67166c2f7`. 13 tests.

```kotlin
package com.zegoggles.smssync.service

import android.content.ContentValues
import android.content.SharedPreferences
import androidx.preference.PreferenceManager
import androidx.work.ListenableWorker
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.service.SmsFixture.D
import com.zegoggles.smssync.service.SmsFixture.HOUR
import com.zegoggles.smssync.service.SmsFixture.INBOX
import com.zegoggles.smssync.service.SmsFixture.SENT
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * U-085 (BUG-031, item 12): a first backup with a per-run limit gets past SMS the converter rejects, and
 * the first-run marker of -1 never replaces a date that a restore stores at the same time.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class SmsFirstRunTest {

    private lateinit var h: LateSmsHarness

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        h = LateSmsHarness(RuntimeEnvironment.application)
    }

    /** One backup, which must succeed. */
    private fun backup(sharedPreferences: SharedPreferences? = null): RecordingTransport {
        val transport = RecordingTransport()
        assertWithMessage("end of the backup").that(h.backup(transport, sharedPreferences = sharedPreferences))
            .isInstanceOf(ListenableWorker.Result.Success::class.java)
        return transport
    }

    private fun ids(t: RecordingTransport) = t.appended.map { it.smsId!!.toLong() }

    /** An SMS without an address: the converter returns nothing for it. */
    private fun rejected(date: Long) = h.sms.add(date, "", "no address")

    private fun normal(date: Long) = h.sms.add(date, "+15550100001", "normal $date")

    /** What the backups upload one after the other; one more backup then makes no transport call. */
    private fun assertUploads(vararg expected: List<Long>) {
        assertWithMessage("uploads of the backups").that(expected.map { ids(backup()) }).isEqualTo(expected.toList())
        assertWithMessage("transport calls of a further backup").that(backup().calls).isEmpty()
    }

    // ---- AC-6 ------------------------------------------------------------------------------------------

    @Test
    fun firstRun_limitOne_rejectedRowFirst_laterSmsUploaded() {
        h.setMaxItemsPerSync(1)
        rejected(D)
        val normal = normal(D + MINUTE)
        assertUploads(emptyList(), listOf(normal))
    }

    @Test
    fun firstRun_limitOne_twoRejectedRows_laterSmsUploaded() {
        h.setMaxItemsPerSync(1)
        rejected(D)
        rejected(D + MINUTE)
        val normal = normal(D + 2 * MINUTE)
        assertUploads(emptyList(), emptyList(), listOf(normal))
    }

    /** The recorded rows take no place of the limit, and the others still keep to it. */
    @Test
    fun firstRun_limitTwo_recordedRowsDoNotCount_theOthersDo() {
        h.setMaxItemsPerSync(2)
        rejected(D)
        rejected(D + MINUTE)
        val (first, second, third) = (2..4).map { normal(D + it * MINUTE) }
        assertUploads(emptyList(), listOf(first, second), listOf(third))
    }

    /** Guard: a row outside the chosen contact group is recorded, and is uploaded once the group is everybody. */
    @Test
    fun firstRun_rejectedRowIsTriedAgain() {
        val contacts = h.registerContacts()
        contacts.contacts[FRIEND] = 7L to 70L
        contacts.groups[5L] = mutableListOf(FRIEND)
        setContactGroup(5)
        h.setMaxItemsPerSync(1)
        // The query lets every sent SMS through; the converter then looks at its recipient.
        val sent = h.sms.add(D, "+15550200002", "to somebody outside the group", type = SENT)
        assertThat(backup().appended).isEmpty()
        assertWithMessage("entries after the first backup").that(h.dataTypePreferences.getSmsBackupRecord()).hasSize(1)
        assertThat(h.preferences.isFirstBackup).isTrue()

        setContactGroup(-1)
        assertWithMessage("uploads after the group was widened").that(ids(backup())).containsExactly(sent)
        assertThat(backup().calls).isEmpty()
    }

    // ---- PO-AB: SMS recorded before the first upload are not left out ----------------------------------

    /** The group of one friend, who has sent nothing. The query then returns the sent SMS only, and the converter rejects them. */
    private fun chooseTheGroupOfAFriend() {
        val contacts = h.registerContacts()
        contacts.contacts[FRIEND] = 7L to 70L
        contacts.groups[5L] = mutableListOf(FRIEND)
        setContactGroup(5)
    }

    private fun sent(date: Long, address: String = "+15550200002") = h.sms.add(date, address, "sent $date", type = SENT)

    /**
     * The first run stops at its limit before it reaches all recorded SMS: two sent ones, dated around three
     * received ones that the group's query never returned, and one without an address at the end. After the
     * group is widened every SMS is uploaded once; the one without an address is looked at once more, not for ever.
     */
    @Test
    fun groupWidened_recordedSmsBehindTheStop_uploaded() {
        chooseTheGroupOfAFriend()
        h.setMaxItemsPerSync(2)
        val sent1 = sent(D)
        val received = (1..3).map { normal(D + it * MINUTE) }
        val sent2 = sent(D + 4 * MINUTE)
        sent(D + 5 * MINUTE, address = "")
        assertThat(listOf(backup(), backup()).flatMap { ids(it) }).isEmpty()

        setContactGroup(-1)
        assertWithMessage("uploads of four backups after the group was widened").that((1..4).flatMap { ids(backup()) })
            .isEqualTo(listOf(sent1) + received + sent2)
        assertWithMessage("transport calls of a further backup").that(backup().calls).isEmpty()
    }

    /** The upload stops after the first SMS, for example with the connection. The next backup takes the others, also the one of the same date. */
    @Test
    fun groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded() {
        chooseTheGroupOfAFriend()
        val (first, twin, later) = listOf(sent(D), sent(D, "+15550200003"), sent(D + MINUTE))
        assertThat(backup().appended).isEmpty()

        setContactGroup(-1)
        assertWithMessage("uploads before the stop").that(uploadsUntilTheStop()).containsExactly(first)
        assertWithMessage("uploads after the stop").that(ids(backup())).containsExactly(twin, later).inOrder()
        assertThat(backup().calls).isEmpty()
    }

    /** One backup whose second upload fails. */
    private fun uploadsUntilTheStop(): List<Long> {
        val stopped = RecordingTransport().apply { beforeAppend = { check(appended.isEmpty()) { "fixture: the upload stops" } } }
        h.backup(stopped)
        return ids(stopped)
    }

    /** Guard: an ordinary first backup without a limit. What it rejects stays recorded, and the next backup has nothing to do. */
    @Test
    fun firstRun_withoutALimit_everySmsOnce_rejectedOnesStayRecorded() {
        rejected(D)
        val first = normal(D + MINUTE)
        rejected(D + 2 * MINUTE)
        val second = normal(D + 3 * MINUTE)
        rejected(D + 4 * MINUTE)
        assertUploads(listOf(first, second))
        assertThat(h.dataTypePreferences.getSmsBackupRecord()).hasSize(5)
    }

    /** Guard: only the first watermark makes the record forget. A rejected SMS above a later one is not looked at again. */
    @Test
    fun laterUpload_recordedSmsAboveIt_notLookedAtAgain() {
        normal(D)
        assertThat(backup().appended).hasSize(1)
        rejected(D + 2 * MINUTE)
        assertThat(backup().appended).isEmpty()
        assertUploads(listOf(normal(D + MINUTE)))
    }

    /**
     * Guard, the price: a restore was cut off between the insert of an SMS and the raise of the watermark. A
     * first backup uploads that SMS at most once more, also when its upload stops before it (rulings 89, 176).
     */
    @Test
    fun cutOffRestore_restoredSmsUploadedOnceMoreAtMost() {
        val own1 = normal(D)
        insertAsACutOffRestore(D + HOUR)
        val own2 = normal(D + 2 * HOUR)
        val uploads = uploadsUntilTheStop() + ids(backup()) + ids(backup())
        assertWithMessage("uploads of the phone's own SMS").that(uploads.filter { it == own1 || it == own2 }).containsExactly(own1, own2)
        assertWithMessage("uploads of the restored SMS").that(uploads - setOf(own1, own2)).containsNoDuplicates()
        assertThat(backup().calls).isEmpty()
    }

    private fun insertAsACutOffRestore(date: Long) {
        val sms: ContentValues = restoredTestSms(date)
        h.dataTypePreferences.recordRestoredSms(sms)
        h.sms.add(date, sms.getAsString("address"), sms.getAsString("body"), type = INBOX)
    }

    /** Guard, the price beside a running restore: only the SMS it is inserting at the moment of the first upload can go up once more. */
    @Test
    fun restoreBesideTheFirstUpload_onlyTheSmsInFlightUploadedOnceMore() {
        normal(D)
        val inFlight = restoredTestSms(D + HOUR)
        val transport = RecordingTransport().apply {
            beforeAppend = { h.dataTypePreferences.recordRestoredSms(inFlight) }
        }
        h.backup(transport)
        // The restore goes on: it inserts the SMS, raises the watermark, and restores two more.
        val inserted = h.sms.add(D + HOUR, inFlight.getAsString("address"), inFlight.getAsString("body"))
        h.dataTypePreferences.raiseSmsWatermark(D + HOUR)
        h.restoreInTest(restoredTestSms(D + 2 * HOUR), restoredTestSms(D + 30 * MINUTE))
        assertThat(h.sms.rows).hasSize(4)
        val uploads = ids(backup()) + ids(backup())
        assertWithMessage("uploads of restored SMS").that(uploads - inserted).isEmpty()
        assertWithMessage("uploads of the SMS in flight").that(uploads).containsNoDuplicates()
        assertThat(backup().calls).isEmpty()
    }

    private fun setContactGroup(id: Int) {
        PreferenceManager.getDefaultSharedPreferences(h.context).edit().putString("backup_contact_group", id.toString()).commit()
    }

    /** The rows are read before anybody else could close their cursor (as in U-082's look-back). */
    @Test
    fun firstRun_rowNotReadable_cursorClosed() {
        rejected(D)
        h.dataTypePreferences.recordRestoredSms(restoredTestSms(D))
        val faults = SmsProviderFaults(h.sms)
        registerProvider(h.context, "sms", faults)
        faults.markCell(SmsQuery.FORWARD, CellFault(0, "body", 1) { IllegalStateException("fixture: row not readable") })
        val fetcher = BackupItemsFetcher(h.context.contentResolver, BackupQueryBuilder(h.dataTypePreferences))
        val thrown = assertThrows(IllegalStateException::class.java) { fetcher.getItemsForDataType(DataType.SMS, null, 1) }
        assertThat(thrown).hasMessageThat().isEqualTo("fixture: row not readable")
        assertWithMessage("cursor closed").that(faults.lastCursor(SmsQuery.FORWARD).isClosed).isTrue()
    }

    // ---- AC-7 ------------------------------------------------------------------------------------------

    /**
     * AC-7: a backup has found nothing and has asked for the last of the three watermarks, the call log's;
     * before it has the answer, a restore on a second thread inserts an SMS dated D and raises the
     * watermark. Without the lock the restore ends first and the marker of -1 replaces D. With it the
     * restore waits at the record's lock until the marker is written, and raises -1 to D.
     */
    @Test
    fun firstRunMarker_overlappingRestore() {
        val restore = SecondTestThread { h.restoreInTest(restoredTestSms(D)) }
        val watched = WatchedTestPreferences(h, afterContains = { key ->
            if (key == DataType.CALLLOG.maxSyncedPreference && !restore.started) restore.startAndWatch()
        })
        assertThat(backup(watched).calls).isEmpty()
        assertWithMessage("the restore began at the check").that(restore.started).isTrue()
        restore.finish()
        assertThat(h.sms.rows).hasSize(1)
        assertWithMessage("watermark after both").that(h.watermark()).isEqualTo(D)
        assertWithMessage("transport calls of the next backup").that(backup().calls).isEmpty()
    }

    /** Guard: the marker belongs to a phone without any watermark; the call log's alone is enough to leave it out. */
    @Test
    fun firstRunMarker_notBesideAnotherWatermark() {
        val stored = PreferenceManager.getDefaultSharedPreferences(h.context)
        h.dataTypePreferences.setMaxSyncedDate(DataType.CALLLOG, D)
        backup()
        assertWithMessage("an SMS watermark").that(stored.contains(DataType.SMS.maxSyncedPreference)).isFalse()
        assertWithMessage("an MMS watermark").that(stored.contains(DataType.MMS.maxSyncedPreference)).isFalse()
    }

    private companion object {
        const val MINUTE = 60_000L
        const val FRIEND = "+15550200001"
    }
}
```

#### F-4 `app/src/test/java/com/zegoggles/smssync/service/SmsSelectionGapsTest.kt`

Blob `df9e371843db2b82bb60b090c77cd11587628bdb`. 4 tests.

```kotlin
package com.zegoggles.smssync.service

import androidx.preference.PreferenceManager
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.service.SmsFixture.D
import com.zegoggles.smssync.service.SmsFixture.HOUR
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * U-085: guards for four places of story U-084 that no test saw (its code review, W-2 and W-3; its QA,
 * F-1): two terms of the choice beside a raise, and the record's lock in Skip and at the end of a selection.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class SmsSelectionGapsTest {

    private lateinit var h: LateSmsHarness

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        h = LateSmsHarness(RuntimeEnvironment.application)
    }

    private fun ids(t: RecordingTransport) = t.appended.map { it.smsId!!.toLong() }

    private fun add(date: Long) = h.sms.add(date, FRIEND, "waiting $date", person = FRIEND_RAW_ID)

    /** A restore raises the watermark to D + 3 h at the start of the next look-back query. */
    private fun raiseAtTheNextWindowQuery() {
        h.sms.beforeQuery = {
            if (it.startsWith("date > ? AND date <= ?")) {
                h.sms.beforeQuery = null
                h.restoreInTest(restoredTestSms(D + 3 * HOUR))
            }
        }
    }

    /**
     * W-2: a contact group leaves the restored SMS out of the query, so nothing is dropped. The rows are
     * still not in the provider's order: the one above the raise goes first, and the upload stops after it.
     */
    @Test
    fun raise_nothingDropped_smsAboveItStillFirst() {
        val contacts = h.registerContacts()
        contacts.contacts[FRIEND] = 7L to FRIEND_RAW_ID
        contacts.groups[5L] = mutableListOf(FRIEND)
        PreferenceManager.getDefaultSharedPreferences(h.context).edit().putString("backup_contact_group", "5").commit()
        val first = add(D)
        assertThat(ids(h.backupRecording())).containsExactly(first)
        val plus1 = add(D + HOUR)
        val plus4 = add(D + 4 * HOUR)
        raiseAtTheNextWindowQuery()
        val stopped = RecordingTransport().apply { beforeAppend = { check(appended.isEmpty()) { "fixture: the upload stops" } } }
        h.backup(stopped)
        assertThat(h.sms.beforeQuery).isNull()
        assertWithMessage("uploads before the stop").that(ids(stopped)).containsExactly(plus4)
        assertWithMessage("uploads of the next backup").that(ids(h.backupRecording())).containsExactly(plus1)
    }

    /**
     * F-1: a rejected row above the raise that an earlier backup recorded stands for the place it had in a
     * query with a LIMIT, so the run goes on to the next row above the raise, as before U-084. (D + 1 h
     * then waits out of the look-back's reach: the accepted price of such a raise, ruling 162.)
     */
    @Test
    fun raise_rowRecordedBefore_keepsItsPlaceInTheCount() {
        add(D)
        assertThat(h.backupRecording().appended).hasSize(1)
        h.setMaxItemsPerSync(1)
        h.sms.add(D + 4 * HOUR, "", "no address")
        assertThat(h.backupRecording().appended).isEmpty()
        assertThat(h.dataTypePreferences.getSmsBackupRecord()).hasSize(2)
        add(D + HOUR)
        val plus9 = add(D + 9 * HOUR)
        raiseAtTheNextWindowQuery()
        assertWithMessage("uploads of the backup with the raise").that(ids(h.backupRecording())).containsExactly(plus9)
        assertThat(h.sms.beforeQuery).isNull()
    }

    /** What [other] does while a restore stands inside the record's lock, between its reading and its write. */
    private fun duringARestoresEntry(other: () -> Unit): String {
        val second = SecondTestThread(other)
        var seen = "never started"
        val watched = WatchedTestPreferences(h, afterGetLong = { key ->
            if (key == DataType.SMS.maxSyncedPreference && !second.started) seen = second.startAndWatch()
        })
        Preferences(h.context, watched).dataTypePreferences.recordRestoredSms(restoredTestSms(D + HOUR))
        second.finish()
        return seen
    }

    /** W-3: Skip's write. Afterwards both entries are there. */
    @Test
    fun skipsWrite_waitsForAWriteInProgress() {
        h.dataTypePreferences.setMaxSyncedDate(DataType.SMS, D)
        val skip = Preferences(h.context).dataTypePreferences
        val seen = duringARestoresEntry { skip.setSmsWatermarkAndSeed(D + 2 * HOUR, listOf("${D + 2 * HOUR}:0123456789abcdef")) }
        assertWithMessage("Skip's write beside a restore's").that(seen).isEqualTo(SecondTestThread.WAITS)
        assertThat(h.watermark()).isEqualTo(D + 2 * HOUR)
        assertThat(h.dataTypePreferences.getSmsBackupRecord()).hasSize(2)
    }

    /** W-3: the end of a backup's choice, which changes the list a write goes through. */
    @Test
    fun endOfAChoice_waitsForAWriteInProgress() {
        h.dataTypePreferences.setMaxSyncedDate(DataType.SMS, D)
        val run = h.dataTypePreferences.beginSmsSelection()
        val seen = duringARestoresEntry { run.close() }
        assertWithMessage("the end of a choice beside a restore's write").that(seen).isEqualTo(SecondTestThread.WAITS)
        assertThat(run.entries()).hasSize(1)
    }

    private companion object {
        const val FRIEND = "+15550200001"
        const val FRIEND_RAW_ID = 70L
    }
}
```

#### F-5 `app/src/test/java/com/zegoggles/smssync/service/SmsBinaryConverterTest.kt`

Blob `32be322a5859d712073e86a1e61dae57e06b41b0`. 2 tests.

```kotlin
package com.zegoggles.smssync.service

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.preferences.SmsBackupWindow
import com.zegoggles.smssync.service.SmsFixture.D
import com.zegoggles.smssync.service.SmsFixture.INBOX
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * U-085 (rulings 103 and 124): the app's converter on a real binary cell, read through the platform's own
 * SQLiteCursor. The entry stored after an upload is made from the converted row and must be the one the
 * look-back makes from the phone's row, or the SMS is uploaded again by every backup. The database is
 * Robolectric's; no phone and no vendor's SMS provider is involved.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class SmsBinaryConverterTest {

    private fun assertBinaryConverted(column: String) {
        @Suppress("DEPRECATION")
        val context: Context = RuntimeEnvironment.application
        AuthPreferences(context).setImapUser(SmsFixture.OWNER)
        val engine = WorkerEngineFactory(context, Preferences(context), AuthPreferences(context))
        val converter = engine.createMessageConverter(engine.createPersonLookup(), ContactAccessor())
        SQLiteDatabase.create(null).use { db ->
            db.execSQL("CREATE TABLE sms (_id INTEGER, thread_id INTEGER, address TEXT, date INTEGER, read INTEGER, status INTEGER, type INTEGER, body TEXT)")
            db.insertOrThrow("sms", null, ContentValues().apply {
                put("_id", 1); put("thread_id", 1); put("address", "+15550100001"); put("date", D)
                put("read", 1); put("status", -1); put("type", INBOX); put("body", "hello")
                put(column, byteArrayOf(1, 2, 3))
            })
            db.query("sms", null, null, null, null, null, null).use { row ->
                assertThat(row.moveToFirst()).isTrue()
                assertThat(row.getType(row.getColumnIndexOrThrow(column))).isEqualTo(Cursor.FIELD_TYPE_BLOB)
                val converted = converter.convertMessages(row, DataType.SMS).mapList
                assertWithMessage("converted rows").that(converted).hasSize(1)
                assertWithMessage("the converted $column").that(converted.single()[column]).isEqualTo("[BLOB]")
                assertWithMessage("entry of the converted row").that(SmsBackupWindow.entryOf(converted.single()))
                    .isEqualTo(SmsBackupWindow.entryOf(row))
            }
        }
    }

    @Test
    fun converter_realBinaryBody() = assertBinaryConverted("body")

    @Test
    fun converter_realBinaryAddress() = assertBinaryConverted("address")
}
```

#### T-1 `sdlc/artifacts/build/sprints/sprint-025/U-085/evidence/tools/u085.py`

Blob `1289541284fcbc4ba28319c60c1a3f8e38c9c880`.

```python
"""U-085: the edits, the injections and the verdict on a run. From the repository root, always python -B -I -X utf8:
  u085.py state start|red|part1|fixed            blobs of every file this story touches or relies on; writes nothing
  u085.py files <plan>                           writes the five new test files (only where none exists)
  u085.py apply <plan> 0|1|2                     the edits of that part, only on files in the state before it
  u085.py copies <WORK>                          pristine copies of the fixed files
  u085.py inject <WORK> <id> [<mark>]            writes the APPLYING entry into mutation-log.md, then one fault, only on the fixed files
  u085.py restore <WORK>                         the pristine copies back, and the entry's "restored" line
  u085.py verdict <id> <evidence file>           the entry's failing tests and its verdict, from the judge's output
  u085.py classes <run>                          the --tests arguments of a run
  u085.py judge RED|PART1|SUITE|<id> <test-results-dir> <Gradle's log>
  u085.py totals <test-results-dir>              the sums and one line for each class
Every old text is looked for before anything is written. Texts are compared with LF; a file keeps the line
ends it has. A blob is what Git would store."""
import datetime, glob, hashlib, os, re, subprocess, sys
import xml.etree.ElementTree as ET

M, T = 'app/src/main/java/com/zegoggles/smssync/', 'app/src/test/java/com/zegoggles/smssync/service/'
P = 'com.zegoggles.smssync.service.'
MUTATIONS = 'sdlc/artifacts/build/sprints/sprint-025/U-085/evidence/mutation-log.md'
# name in the edits -> (path, blob at the start, after part 0, after part 1, after part 2)
FILES = {
    'Fetcher': (M + 'service/BackupItemsFetcher.java',
        'a48a5138f3e26e44398e86c53e6480af7fbf8372', 'a48a5138f3e26e44398e86c53e6480af7fbf8372',
        'b42f4cd35e194628c1ea9ca8a880f5f401a49d94', 'e8e8585eb355dd40b767cd14ccbc59b6f63173c5'),
    'Prefs': (M + 'preferences/DataTypePreferences.java',
        '4c62b6bca1bfde464480518b0ce38ad82790df3c', '4c62b6bca1bfde464480518b0ce38ad82790df3c',
        '9be136c0c556821557ad4840eaebd0c50c51271b', '4547002f2df19af6a8ab1ee5d69872e46feeb99e'),
    'BW': (M + 'service/BackupWorker.kt',
        'd01ac664b88b0eee86022141b7987d602d714a28', 'd01ac664b88b0eee86022141b7987d602d714a28',
        'd01ac664b88b0eee86022141b7987d602d714a28', '2d479c4dfea36440e6fa84eff57e4faa7d973400'),
    'RW': (M + 'service/RestoreWorker.kt',
        'f5b9c5e5c2a7f12dc30c51dba15560a86c653d09', 'f5b9c5e5c2a7f12dc30c51dba15560a86c653d09',
        'f5b9c5e5c2a7f12dc30c51dba15560a86c653d09', 'b5b89f3789c4f2fb08d4bf072045d66cb4dc213e'),
    'Late': (M + 'service/LateVisibleSmsCursor.java',
        'f8e920a6f76251ee70e5b35f19e018646b667ecb', 'f8e920a6f76251ee70e5b35f19e018646b667ecb',
        'f8e920a6f76251ee70e5b35f19e018646b667ecb', '5b4af203828db7b59e7cddb5a92a10298395525d'),
    'Harness': (T + 'LateVisibleSmsFixtures.kt',
        'e00ce4bb75d20e9b36d0c8c0b8abc03e668b91b0', '6b0d64cd7e4ff4b670fad8a9edec6ca8337c4202',
        '6b0d64cd7e4ff4b670fad8a9edec6ca8337c4202', '6b0d64cd7e4ff4b670fad8a9edec6ca8337c4202'),
    'Overlap': (T + 'LateVisibleSmsOverlapAndGuardsTest.kt',
        '1ccf5ed053ad423137c37b0ec79db1b85028e417', '9874c71d98f17acc61870620c0e4c182b20716c8',
        '9874c71d98f17acc61870620c0e4c182b20716c8', '9874c71d98f17acc61870620c0e4c182b20716c8'),
    'BackupIT': (T + 'BackupWorkerIntegrationTest.kt',
        '2572525b3fc857d792a8cf8c6d1ad3a8042e4fd5', '2572525b3fc857d792a8cf8c6d1ad3a8042e4fd5',
        '2572525b3fc857d792a8cf8c6d1ad3a8042e4fd5', '1775252fb3752309533e94a7eb52b8dca22ae602'),
    'RestoreIT': (T + 'RestoreWorkerIntegrationTest.kt',
        '6d210473059a66f8909b6a3500c831c5b8507a9b', '6d210473059a66f8909b6a3500c831c5b8507a9b',
        '6d210473059a66f8909b6a3500c831c5b8507a9b', '5309c92cd8e615ac9b88f4f383e69ee1abc1aabb'),
}
SAME = {   # not touched by any part; the injections M-H12 and M-H22 edit the first two
    M + 'mail/MessageConverter.java': '0458602b33f1ff87195db24a2852bd9a969fb110',
    M + 'service/BackupTurn.kt': '0e892529f97c43bb685e2ce7cbae4dd2377151d4',
    M + 'service/BulkFetcher.java': '4ab8cc23f215816ea5fdf24b57f560fc0eee23ab',
    M + 'service/BackupQueryBuilder.java': '682c78fa651ff79f48e03acdfc6366d11a08dc58',
    M + 'service/BackupCursors.java': '2f467770ce18e4e91075f8a00135aa7aa6b1859e',
    M + 'preferences/SmsBackupWindow.java': '5b2679bfc4ee671d630a796b3e8ee6bbc5e0d6ea',
    M + 'preferences/Preferences.java': '3f71b4b9c48e03c7ce97647f48557268d09bbde1',
    T + 'BackupTurnFixtures.kt': 'b46ffae48715df1666ee3fa08cd7a73bafe5aa18',
    T + 'SmsProviderFaults.kt': '81bc44588cce30dc3fe4b0ac58f65f65324d132c',
    T + 'SmsProviderFaultsTest.kt': '279b0258ca455247bfe0f142a60abb6d34aa7749',
    T + 'SmsRecordOverlapTest.kt': '0441b8f47735d0323819d5504be2720f80e2e7dc',
    T + 'UpgradeSeedLockTest.kt': 'f2307dc25be64cb8f7b52a55ca1e6d5c4cb671b0',
    T + 'SmsBinaryColumnFixtures.kt': 'a9c0c6285883d30a8ae4c8f24753bf7dea496225',
    T + 'WorkerLogs.kt': 'cfe7f9334f148ae34557ab8b8ca6b14c562fc836',
}
NEW = {
    T + 'ShortReadTestFixtures.kt': '51661f0736541122e2079044fbf4e5e083580d75',
    T + 'SmsShortReadTest.kt': '5f9f08d437fa86edf8469f288d330b26ba82d9e6',
    T + 'SmsFirstRunTest.kt': 'cff0ae157adc9a595aeeee232fed4aa67166c2f7',
    T + 'SmsSelectionGapsTest.kt': 'df9e371843db2b82bb60b090c77cd11587628bdb',
    T + 'SmsBinaryConverterTest.kt': '32be322a5859d712073e86a1e61dae57e06b41b0',
}
STATE = {'start': 0, 'red': 1, 'part1': 2, 'fixed': 3}

# id -> (name in FILES or the two of main(), old, new), in the order of the runs
EARLY = '            failIfEndedEarly(cursor, read, "seed query");\n'
NEWEST = '                failIfEndedEarly(cursor, 0, "newest-date query");\n'
CAUGHT = 'catch (SQLiteException | IllegalStateException e)'
AGAIN = ('                lookBack = preferences.hasSmsBackupRecordMarker()\n'
         '                        && preferences.getMaxSyncedDate(DataType.SMS) <= watermark;\n')
WARN = '                if (!lookBack) Log.w(TAG, "BackupItemsFetcher: this backup does not look back, " + e.getMessage());\n'
FORWARD = 'return performQuery(queryBuilder.buildQueryForDataType(DataType.SMS, group, max));\n'
COUNT = '                if (!isRecorded(record, SmsBackupWindow.entryOf(rows)) && ++counted > max) break;\n'
LEFT = '        } catch (QueryFailedException e) {\n            return leftToTheNextBackup(e);\n'
CLOSE = '        window.close();\n        if (forward != null) forward.close();\n'
MARK = '''        synchronized (SMS_RECORD_LOCK) {
            for (DataType type : DataType.values()) {
                if (sharedPreferences.contains(type.maxSyncedPreference)) return false;
            }
'''
SKIPS = '''        synchronized (SMS_RECORD_LOCK) {
            final Set<String> record = getSmsBackupRecord();
            record.addAll(entries);
            tellSelectionsAndPrune(record, watermark);
'''
END = '''            synchronized (SMS_RECORD_LOCK) {
                SMS_SELECTIONS.remove(this);
'''
FORGET = '''            if (stored <= 0 && watermark > 0) {
                record.removeIf(entry -> SmsBackupWindow.dateOf(entry) >= watermark);
            }
'''
TOLD = '''            tellSelectionsAndPrune(record, watermark);
            final SharedPreferences.Editor editor = sharedPreferences.edit()
                .putLong(dataType.maxSyncedPreference, watermark);
'''
SEED = 'entriesOf(queryOrFail(queryBuilder.buildSmsSeedQuery(newest), "seed query"))'
FAULTS = {
    'M-H1': ('Fetcher', EARLY, ''),
    'M-H2': ('Fetcher', EARLY, EARLY.replace('read,', 'entries.size(),')),
    'M-H3': ('Fetcher', NEWEST, ''),
    'M-H4': ('Fetcher', '            failIfEndedEarly(window, read, "window query");\n        ' + '    // Late rows', '            // Late rows'),
    'M-H5': ('Fetcher', '        failIfEndedEarly(window, read, "window query");\n        if (!late', '        if (!late'),
    'M-H6': ('Fetcher', CAUGHT, 'catch (IllegalStateException e)'),
    'M-H7': ('Fetcher', CAUGHT, 'catch (SQLiteException e)'),
    'M-H8': ('Fetcher', AGAIN, '                lookBack = false;\n'),
    'M-H9': ('Fetcher', 'queryBuilder.buildQueryForDataType(DataType.SMS, group, -1)', 'queryBuilder.buildQueryForDataType(DataType.SMS, group, max)'),
    'M-H10': ('Fetcher', COUNT, '                if (isRecorded(record, SmsBackupWindow.entryOf(rows))) continue;\n                if (++counted > max) break;\n'),
    'M-H11': ('Prefs', MARK, MARK.replace('        synchronized (SMS_RECORD_LOCK) {\n', '', 1).replace('\n            }\n', '\n            }\n        synchronized (SMS_RECORD_LOCK) {\n')),
    'M-H12': ('Conv', 'value = "[BLOB]";', 'value = "[binary]";'),
    'M-H13': ('Fetcher', 'catch (SQLiteException | NullPointerException e)', 'catch (RuntimeException e)'),
    'M-H14': ('Fetcher', CAUGHT, 'catch (RuntimeException e)'),
    'M-H15': ('Fetcher', COUNT, ''),
    'M-H16': ('Fetcher', AGAIN, '                lookBack = preferences.hasSmsBackupRecordMarker();\n'),
    'M-H17': ('Prefs', MARK, MARK.replace('DataType type : DataType.values()', 'DataType type : new DataType[] { DataType.SMS }')),
    'M-H18': ('Prefs', SKIPS, SKIPS.replace('synchronized (SMS_RECORD_LOCK) ', '')),
    'M-H19': ('Prefs', END, END.replace('synchronized (SMS_RECORD_LOCK) ', '')),
    'M-H20': ('Fetcher', 'forward != null && raised == watermark && accepted', 'forward != null && accepted'),
    'M-H21': ('Fetcher', 'first + SmsBackupWindow.countAbove(stored, watermark) : first;', 'first : first;'),
    'M-H22': ('Turn', '            mutex.unlock()\n', '            if (waited) mutex.unlock()\n'),
    'M-H23': ('Fetcher', '            rows.close();\n            throw e;\n', '            throw e;\n'),
    'M-H24': ('Fetcher', AGAIN, '                lookBack = preferences.getMaxSyncedDate(DataType.SMS) <= watermark;\n'),
    'M-H25': ('Prefs', FORGET, ''),
    'M-H26': ('Prefs', FORGET, FORGET.replace('>= watermark', '> watermark')),
    'M-H27': ('Prefs', FORGET, FORGET.replace('stored <= 0 && ', '')),
    'M-H28': ('Prefs', FORGET, '            if (stored <= 0 && watermark > 0) {\n                record.clear();\n            }\n'),
    'M-H29': ('Prefs', TOLD, FORGET + TOLD),
    'M-F1': ('Fetcher', AGAIN, '                preferences.seedSmsBackupRecord(new HashSet<String>());\n'),
    'M-F2': ('Fetcher', SEED, 'entriesOf(performQuery(queryBuilder.buildSmsSeedQuery(newest)))'),
    'M-F4': ('Fetcher', NEWEST + '                return DataType.Defaults.MAX_SYNCED_DATE;\n', '                throw new QueryFailedException("newest-date query", null);\n'),
    'M-F5': ('Fetcher', LEFT, '        } catch (QueryFailedException e) {\n            ' + FORWARD),
    'M-F8': ('Fetcher', CLOSE, '        if (forward != null) forward.close();\n'),
    'M-F9': ('Fetcher', CLOSE, '        window.close();\n'),
    'M-F12': ('Fetcher', AGAIN + WARN, '                ' + FORWARD),
    'M-G3': ('Fetcher', '            final Set<String> record = run.entries();\n', '            final Set<String> record = preferences.getSmsBackupRecord();\n'),
    'M-G17': ('Fetcher', 'if (!isRecorded(stored, entry)) lateStored++;', 'if (!isRecorded(before, entry)) lateStored++;'),
    'M-G19': ('Fetcher', CLOSE, '        if (forward != null) {\n            window.close();\n            forward.close();\n        }\n'),
}

INJECTED = {
    'M-H1': '48f605685407bdc44d4171d5693388187b815b65', 'M-H2': '61353016abd64955360e4e9e3e8510c8b6405f55',
    'M-H3': '5d853830e1c1941426d0dc0239c5ddb6068bcfc9', 'M-H4': 'a1042fc202090b9def45d45b381bc08e56749bb6',
    'M-H5': '6ae19fc13f4decf2f64fd1622376ca695d07ce2f', 'M-H6': '23e277597d53d104874a1bbc2030f4c3570020e9',
    'M-H7': 'adb6ac44b406d247e89500fcf9e695001dbc8b88', 'M-H8': '131605f3886267b27ad41e798b69715a890c1e95',
    'M-H9': 'a6ab0a3ef8def0eadf380e898e6bb17ac550510f', 'M-H10': '9bf6e82de0edad39f847987a33e4c74959bb9472',
    'M-H11': '53454a7a7555f60b66dd30d5788dffc252dd13da', 'M-H12': 'e68fece97c7fc3c0c20dcad012593f8c4b2d3387',
    'M-H13': 'd03cb4502f715da911b4cb56fc0991580316e4c5', 'M-H14': '2798f70df30ac2f2f5efe1b413a5bcfe90f1aadd',
    'M-H15': '016f612e6829129f7dbc80c1e79b62137b275d8f', 'M-H16': 'b7c5a7f42a023f9c56bfe0be09649e5d9db989d9',
    'M-H17': '34c1784fdb5130dbaa194fb30fc2c89d782f48a3', 'M-H18': 'ee6e4af96174bbbfef5c27bb4e2dc5e58ac52296',
    'M-H19': '21dd91ec1a5697ebf38df8e10140fdcc6cdcf970', 'M-H20': '01ac3152777cf1550e6ae6a5c021d3890825b845',
    'M-H21': '55bb053a6d2f99b9faf288513dfffdcdfe122bf7', 'M-H22': '4130e5df29e05d7b9e88074346219baca56c50b6',
    'M-H23': 'b8ef410490c56d1bd6efe3291d19879213a93bc0', 'M-H24': 'ab6d8f3fd5a56baf13fb9cedd4e476179d364e6e',
    'M-H25': '4fdb14a81a2f1cfbe0fb06a363c0bb5dc4e4faf0', 'M-H26': 'e88af48e2571de897a0adc596dabadd9110eb9bd',
    'M-H27': 'fe026eb288fe189ee3702e014daa8718212fb8d8', 'M-H28': 'eece14000c0cc33999803dc52f81aa6cc4b9e882',
    'M-H29': 'b3f9615d0dc3c5e0fb3c0b96a3595766fd48cda4', 'M-F1': 'e234088532946cdb55ca8a992d69b35713da47c9',
    'M-F2': '456ce59bd31ea9711e9d1fdcf7456cbdb61b0388', 'M-F4': '3475ed52ad5e396aedb61fd904dbe0e8a3d2e18f',
    'M-F5': '64225f072b2a40160a8f387cef6715f506f54ee5', 'M-F8': '34c14051f36b8351f8bcca316f696e66f1f7da67',
    'M-F9': '84b84fd58362f442ca34a941a3f432906699991f', 'M-F12': '5584131b28dc683bd46506008113d5f2f32b6cd9',
    'M-G3': '78b26f36a1f84ed5b1baf809170b249fcc7358f4', 'M-G17': 'b8aec7f0c31693d785aaea576fc6a5bcfa500c6c',
    'M-G19': '5bc7fb6a74d88992880b6367343cc298e44e8ba3',
}

# the classes of every run but the whole suite, with their number of tests
CLASSES = {'SmsShortReadTest': 14, 'SmsFirstRunTest': 13, 'SmsSelectionGapsTest': 4, 'SmsBinaryConverterTest': 2, 'SmsProviderFaultsTest': 17,
           'SmsRecordOverlapTest': 22, 'UpgradeSeedLockTest': 1, 'LateVisibleSmsOverlapAndGuardsTest': 6}
ONE = ('LateVisibleSmsOverlapAndGuardsTest', 'equalDatesSplitByTheLimit_bothUploadedAcrossTwoRuns_neitherTwice')   # the only test of M-H22
NARROW = ('M-H27', 'M-H29')   # these faults hit every backup: only SmsFirstRunTest is run, whose set says what they show
SUITE = (112, 1106, 2)   # result files, tests, skipped tests: 108 + 4, 1073 + 33, 2

S1, KEYLESS, S2, N2 = 'shortSeed_upgrade', 'seedRowWithoutKey_isNotAShortRead', 'shortSeed_skip', 'shortNewest_skip'
W1, W2 = 'shortWindow_firstPass', 'shortWindow_secondPass'
UM, UC, KM, KC = 'seedReadError_upgrade_move', 'seedReadError_upgrade_cell', 'seedReadError_skip_move', 'seedReadError_skip_cell'
BACK, LATER = 'failedSeed_markerWrittenMeanwhile_looksBack', 'failedSeed_skipMeanwhileSetsALaterDate_olderSmsNotUploaded'
FIRSTPASS, PERMISSION = 'windowReadError_firstPass_failsTheFetch_cursorClosed', 'missingPermission_isNotAFailedRead'
L1, L2, L3 = 'firstRun_limitOne_rejectedRowFirst_laterSmsUploaded', 'firstRun_limitOne_twoRejectedRows_laterSmsUploaded', 'firstRun_limitTwo_recordedRowsDoNotCount_theOthersDo'
AGAINTRIED, UNREADABLE = 'firstRun_rejectedRowIsTriedAgain', 'firstRun_rowNotReadable_cursorClosed'
MARKER, OTHERMARK = 'firstRunMarker_overlappingRestore', 'firstRunMarker_notBesideAnotherWatermark'
BEHIND, STOPPED = 'groupWidened_recordedSmsBehindTheStop_uploaded', 'groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded'
ORDINARY, ABOVE = 'firstRun_withoutALimit_everySmsOnce_rejectedOnesStayRecorded', 'laterUpload_recordedSmsAboveIt_notLookedAtAgain'
CUTOFF, BESIDE = 'cutOffRestore_restoredSmsUploadedOnceMoreAtMost', 'restoreBesideTheFirstUpload_onlyTheSmsInFlightUploadedOnceMore'
NODROP, PLACE = 'raise_nothingDropped_smsAboveItStillFirst', 'raise_rowRecordedBefore_keepsItsPlaceInTheCount'
SKIPLOCK, ENDLOCK = 'skipsWrite_waitsForAWriteInProgress', 'endOfAChoice_waitsForAWriteInProgress'
U1, U2 = 'failedSeed_upgrade_noCursor', 'failedSeed_upgrade_exception'
THROWS = 'forwardQueryThrows_windowCursorClosed'
CALLED = ('expected to be empty', '[checkSettings')   # Truth pads "but was" when it also prints "value of:" (Amendment A4)
SEEDING, UPLOADS = 'uploads beside the incomplete seeding', 'uploads of the backups'
OPEN, ASWINDOW, ASFORWARD = 'cursors left open', 'window cursor closed', 'forward cursor closed'
ENDED, SKIPPED, WARNED = ('end of the backup', 'ListenableWorker.Result.Failure'), ('end of the Skip', 'ListenableWorker.Result.Success'), 'Skip warnings'
RESET, NEXT = 'uploads of the backup with the Reset', 'uploads of this backup and the next'
FIRST = {L1: UPLOADS, L2: UPLOADS, L3: UPLOADS}
WIDENED = {BEHIND: ('uploads of four backups after the group was widened', 'missing (1): 5'), STOPPED: ('uploads after the stop', 'missing (2): 2, 3')}
PART2 = {**FIRST, **WIDENED, UNREADABLE: 'nothing was thrown', MARKER: ('watermark after both', 'but was : -1')}
# run -> the tests that must fail, each with the text (or all of the texts) its failure must hold; every other test must pass
WANT = {
    'RED': {S1: (SEEDING, 'unexpected (3)'), S2: SKIPPED, N2: SKIPPED, W1: ('uploads beside the incomplete window', 'unexpected (1)'),
            W2: ('uploads beside the incomplete window', 'unexpected (1)'), UM: ENDED, UC: ENDED, KM: WARNED, KC: WARNED,
            BACK: ('rows of this fetch', 'missing (1)'), **PART2},
    'PART1': PART2, 'SUITE': {},
    'M-H1': {S1: (SEEDING, 'unexpected (3)'), S2: SKIPPED},
    'M-H2': {KEYLESS: 'marker after a complete seeding'},
    'M-H3': {N2: SKIPPED},
    'M-H4': {W1: 'SMS queries'},
    'M-H5': {W2: ('uploads beside the incomplete window', 'unexpected (1)')},
    'M-H6': {UM: ENDED, KM: WARNED},
    'M-H7': {UC: ENDED, KC: WARNED},
    'M-H8': {BACK: ('rows of this fetch', 'missing (1)')},
    'M-H9': FIRST,
    'M-H10': {AGAINTRIED: 'uploads after the group was widened', BEHIND: 'uploads of four backups after the group was widened'},
    'M-H11': {MARKER: ('watermark after both', 'but was : -1')},
    'M-H12': {'converter_realBinaryBody': 'the converted body', 'converter_realBinaryAddress': 'the converted address'},
    'M-H13': {PERMISSION: "reason at Skip's newest-date query", THROWS: 'nothing was thrown', 'selectionEndsWithTheFetch_alsoWhenItFails': 'nothing was thrown'},
    'M-H14': {PERMISSION: "reason at a row of Skip's seed query"},
    'M-H15': {L2: UPLOADS, L3: UPLOADS, UNREADABLE: 'nothing was thrown'},
    'M-H16': {LATER: 'rows of this fetch'},
    'M-H17': {MARKER: 'the restore began at the check', OTHERMARK: 'an SMS watermark'},
    'M-H18': {SKIPLOCK: ("Skip's write beside a restore's", 'has ended')},
    'M-H19': {ENDLOCK: ("the end of a choice beside a restore's write", 'has ended')},
    'M-H20': {NODROP: 'uploads before the stop'},
    'M-H21': {PLACE: 'uploads of the backup with the raise'},
    'M-H22': {ONE[1]: 'the backup has not ended within 60000 ms'},
    'M-H23': {UNREADABLE: 'cursor closed'},
    'M-H24': {S1: (SEEDING, 'unexpected (5)'), UM: (SEEDING, 'unexpected (5)'), UC: (SEEDING, 'unexpected (5)'), U1: 'unexpected (2)', U2: 'unexpected (2)'},
    'M-H25': WIDENED,
    'M-H26': {STOPPED: ('uploads after the stop', 'missing (1): 2')},
    'M-H27': {STOPPED: CALLED, ABOVE: 'transport calls of a further backup', BESIDE: 'uploads of restored SMS'},
    'M-H28': {L1: 'transport calls of a further backup', L2: 'transport calls of a further backup', L3: UPLOADS, ORDINARY: 'transport calls of a further backup'},
    'M-H29': {L1: 'transport calls of a further backup', L2: 'transport calls of a further backup', L3: UPLOADS, AGAINTRIED: CALLED,
              BEHIND: 'uploads of four backups after the group was widened', STOPPED: 'uploads after the stop', ABOVE: 'expected to be empty',
              ORDINARY: 'transport calls of a further backup', CUTOFF: "uploads of the phone's own SMS", BESIDE: 'uploads of restored SMS'},
    'M-F1': {S1: (SEEDING, 'unexpected (5)'), UM: (SEEDING, 'unexpected (5)'), UC: (SEEDING, 'unexpected (5)'), LATER: 'rows of this fetch',
             U1: 'unexpected (2)', U2: 'unexpected (2)'},
    'M-F2': {'failedSeed_skip_noCursor': 'instance of', 'failedSeed_skip_exception': 'instance of'},
    'M-F4': {N2: WARNED, 'emptyPhone_skip': 'instance of'},
    'M-F5': {'failedWindow_nothingPassedOver_noCursor': 'unexpected (1)', 'failedWindow_nothingPassedOver_exception': 'unexpected (1)'},
    'M-F8': {W1: OPEN, W2: OPEN, FIRSTPASS: ASWINDOW, 'lateException_window': ASWINDOW, 'lateException_forward': ASWINDOW, THROWS: ASWINDOW},
    'M-F9': {W2: OPEN, 'lateException_window': ASFORWARD, 'lateException_forward': ASFORWARD},
    'M-F12': {S1: 'warnings', UM: 'warnings', UC: 'warnings', BACK: 'rows of this fetch',
              'failedSeed_upgrade_restoredSmsAboveTheWatermark_notUploaded': 'unexpected (1)'},
    'M-G3': {'everyWayIntoTheRecord_isHeard': 'recorded meanwhile', 'otherBackupsUploadAndPrune_newSmsUploaded': 'uploads after the other backups',
             'resetBetweenTheQueries': RESET, 'resetBetweenWatermarkAndRecord': RESET, 'resetDuringTheForwardQuery': RESET,
             'restorePrunes_betweenWatermarkAndRecord_lateSmsUploaded': NEXT, 'restorePrunes_duringForwardQuery_lateSmsUploaded': NEXT,
             'restorePrunes_duringWindowQuery_lateSmsUploaded': NEXT, 'restoredRowPrunedAtOnce_newSmsUploaded': 'uploads of the new SMS',
             'twoBackupsChooseAtOnce_bothHear': 'uploads of restored SMS',
             'upgradeSeeding_restorePrunesDuringTheSeedQuery_nothingUploaded': 'uploads after the upgrade',
             'overlap_restoreRaisesTheWatermarkAndPrunesInsideABackup_everyRowUploadedOnce': ('uploads of all runs', 'unexpected (1)')},
    'M-G17': {'raiseDuringTheSeedQuery_olderSmsIsNotPassedOver': 'uploads of four backups'},
    'M-G19': {W1: OPEN, FIRSTPASS: ASWINDOW, THROWS: ASWINDOW},
}


def read(path):
    with open(path, 'rb') as f:
        return f.read()


def write(path, data):
    with open(path, 'wb') as f:
        f.write(data)


def text(path):
    return read(path).decode('utf-8').replace('\r\n', '\n')


def blob(data):
    data = data.replace(b'\r\n', b'\n')
    return hashlib.sha1(b'blob %d\0' % len(data) + data).hexdigest()


def must(wanted):
    bad = 0
    for path, want in wanted.items():
        found = blob(read(path)) if os.path.exists(path) else 'absent'
        bad += found != want
        print('ok ' if found == want else 'BAD', found, path if path.startswith('app/') else os.path.basename(path))
    if bad:
        sys.exit(1)


def blobs(n):
    """The files of the state n: 0 start, 1 red, 2 part 1, 3 fixed."""
    return {**{path: b[n] for path, *b in FILES.values()}, **SAME, **{path: b if n else 'absent' for path, b in NEW.items()}}


def swap(edits):
    texts, crlf = {}, {}
    for path, old, new in edits:
        if path not in texts:
            crlf[path], texts[path] = b'\r\n' in read(path), text(path)
        if texts[path].count(old) != 1:
            sys.exit(f'BAD old text found {texts[path].count(old)} times in {path}, nothing written:\n{old}')
        texts[path] = texts[path].replace(old, new)
    for path, t in texts.items():
        write(path, (t.replace('\n', '\r\n') if crlf[path] else t).encode('utf-8'))


def files(plan):
    found = re.findall(r'^#### F-\d `([^`]+)`\n.*?^```kotlin\n(.*?)^```$', text(plan), re.S | re.M)
    if {p: blob(t.encode()) for p, t in found} != NEW or any(os.path.exists(p) for p in NEW):
        sys.exit('BAD the plan does not hold exactly the five files, or one exists already; nothing written')
    for path, t in found:
        write(path, t.encode('utf-8'))
        print('ok  written', path)


def apply(plan, part):
    found = re.findall(r'^#### E-\d+ (\w+) part (\d)\n+old:\n```\w+\n(.*?)^```\nnew:\n```\w+\n(.*?)^```$', text(plan), re.S | re.M)
    if len(found) != 37:
        sys.exit(f'BAD the plan holds {len(found)} edits, not 37; nothing written')
    must(blobs(part) if part else {**blobs(0), **NEW})
    swap([(FILES[name][0], old, new) for name, p, old, new in found if int(p) == part])
    must(blobs(part + 1))


def note(line):
    with open(MUTATIONS, 'a', encoding='utf-8', newline='\n') as f:
        f.write(line + '\n')


def now():
    return datetime.datetime.now(datetime.timezone.utc).strftime('%Y-%m-%dT%H:%M:%SZ')


def verdict(name, evidence):
    t = text(evidence)
    failing = re.findall(r'^(?:ok |BAD) failed \S+ s \S+ (\S+)$', t, re.M)
    result = re.findall(r'^RESULT .*$', t, re.M)
    note('- failed: ' + (', '.join(sorted(failing)) or 'none'))
    note('- ' + (result[-1] if result else 'RESULT none'))
    note('- verdict: ' + ('detected' if result and result[-1].endswith(' matches') else 'NOT AS PLANNED: row D4') + '\n')


def cases(path):
    for case in ET.parse(path).getroot().iter('testcase'):
        fault = next((e for e in (case.find('failure'), case.find('error')) if e is not None), None)
        yield case.get('name'), case.get('time'), case.find('skipped') is not None, \
            None if fault is None else (fault.get('message') or fault.text or 'no text')


def judge(run, results, log):
    want, bad, seen, skipped = WANT[run], 0, 0, 0
    own = {ONE[0]: 1} if run == 'M-H22' else {'SmsFirstRunTest': CLASSES['SmsFirstRunTest']} if run in NARROW else CLASSES
    found = {os.path.basename(p)[5:-4]: p for p in glob.glob(os.path.join(results, 'TEST-*.xml'))}
    failed = set()
    for cls, path in sorted(found.items()):
        mine = cls.startswith(P) and cls[len(P):] in own
        rows = list(cases(path))
        seen += len(rows)
        skipped += sum(r[2] for r in rows)
        if mine and len(rows) != own[cls[len(P):]] or not mine and run != 'SUITE':
            bad += 1
            print('BAD unexpected class or number of tests:', cls, len(rows))
        for name, seconds, skip, fault in rows:
            texts = want.get(name) if mine else None
            texts = (texts,) if isinstance(texts, str) else texts
            good = (fault is None) == (texts is None) and not (mine and skip) and all(t in fault for t in texts or ())
            bad += not good
            if fault is not None:
                failed.add(name)
            if mine or not good:
                print('ok ' if good else 'BAD', 'passed' if fault is None else 'failed', f'{seconds} s', cls[len(P):] if mine else cls, name)
            if fault is not None:
                print('      ' + '\n      '.join(fault.split('\n\tat ')[0].strip().splitlines()[:12]))
    for name in sorted(set(want) - failed):
        bad += 1
        print('BAD expected to fail, did not:', name)
    for cls in own:
        if P + cls not in found:
            bad += 1
            print('BAD no result file:', cls)
    end = [x for x in read(log).decode('utf-8', 'replace').splitlines() if x.startswith('exit=')]
    if len(end) != 1 or (end[0] == 'exit=0') != (not want):
        bad += 1
        print('BAD Gradle ended with', end or 'no exit line')
    if run == 'SUITE' and (len(found), seen, skipped) != SUITE:
        bad += 1
        print('BAD the suite has', (len(found), seen, skipped), 'not', SUITE)
    print(f'RESULT run={run} cases={seen} failed={len(failed)} expected-failures={len(want)}', 'matches' if not bad else 'DOES NOT MATCH')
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


def main():
    cmd, a = sys.argv[1], sys.argv[2:]
    paths = {**{name: f[0] for name, f in FILES.items()}, 'Conv': M + 'mail/MessageConverter.java', 'Turn': M + 'service/BackupTurn.kt'}
    pristine = {p: b for p, b in blobs(3).items() if p.startswith(M)}
    if cmd == 'state':
        must(blobs(STATE[a[0]]))
    elif cmd == 'files':
        must(blobs(0))
        files(a[0])
    elif cmd == 'apply':
        apply(a[0], int(a[1]))
    elif cmd == 'classes':
        print(f'--tests {P}{".".join(ONE)}' if a[0] == 'M-H22' else ' '.join(f'--tests {P}{c}' for c in (['SmsFirstRunTest'] if a[0] in NARROW else CLASSES)))
    elif cmd == 'judge':
        judge(*a)
    elif cmd == 'totals':
        totals(a[0])
    elif cmd == 'verdict':
        verdict(*a)
    elif cmd in ('copies', 'inject', 'restore'):
        copy = {p: os.path.join(a[0], 'fixed-' + os.path.basename(p)) for p in pristine}
        saved = {copy[p]: b for p, b in pristine.items()}
        if cmd == 'copies':
            must(blobs(3))
            for p in pristine:
                write(copy[p], read(p))
            must(saved)
        elif cmd == 'inject':
            must(blobs(3))
            must(saved)
            name, old, new = FAULTS[a[1]]
            note(f'### {a[1]} APPLYING {now()}' + (f' ({a[2]})' if len(a) > 2 else ''))
            note(f'- file: {paths[name]}, blob before {blob(read(paths[name]))}, blob expected {INJECTED[a[1]]}')
            note(f'- expected failing set ({len(WANT[a[1]])}): ' + ', '.join(sorted(WANT[a[1]])))
            swap([(paths[name], old, new)])
            must({**blobs(3), paths[name]: INJECTED[a[1]]})
            print('APPLIED', a[1], paths[name])
        else:
            must(saved)
            for p in pristine:
                if read(p) != read(copy[p]):
                    write(p, read(copy[p]))
            must(blobs(3))
            status = subprocess.run(['git', 'status', '--porcelain', '--', 'app/src/main'], capture_output=True, text=True).stdout.split('\n')[:-1]
            changed = {p for p, b in blobs(3).items() if p.startswith(M) and b != blobs(0)[p]}
            if {s[3:] for s in status} != changed:
                sys.exit(f'BAD git status under app/src/main: {status}')
            note(f'- restored: {now()}, every blob is the fixed one, git status names the {len(changed)} changed files and no other')
            print('RESTORED')
    else:
        sys.exit(__doc__)


main()
```

## 5. Tests

**Waits.** No test sleeps and hopes. The two-thread tests look at the second thread every 10 ms and end after 3000 looks; its end is awaited for 60 s; every backup and restore has 60 s. What runs out names itself: "has neither ended nor waited for a lock", "fixture: the other operation has not ended", "the backup has not ended within 60000 ms". No test starts a backup inside another one; `failedSeed_skipMeanwhile…` runs Skip's fetch inside a *fetch*, below the turn.

**P-A.** The results at the start were derived from the text at HEAD and then confirmed in the model with the class files of HEAD: 17 fail, with these texts.

| Test | Criterion | At the start |
|------|-----------|--------------|
| *`SmsShortReadTest`* | | |
| `shortSeed_upgrade` | AC-1 | **fails:** "uploads beside the incomplete seeding … unexpected (3)" |
| `seedRowWithoutKey_isNotAShortRead` | AC-1 | guard; M-H2 |
| `shortSeed_skip` | AC-2 (a) | **fails:** "end of the Skip … expected instance of … Failure … but was … Success" |
| `shortNewest_skip` | AC-2 (b) | **fails**, the same text |
| `shortWindow_firstPass`, `…_secondPass` | AC-3, P-C | **fail:** "uploads beside the incomplete window … unexpected (1)": the new SMS |
| `seedReadError_upgrade_move`, `…_cell` | AC-4 | **fail:** "end of the backup … expected instance of … Success … but was … Failure" |
| `seedReadError_skip_move`, `…_cell` | AC-4 | **fail:** "Skip warnings … missing (1)" |
| `failedSeed_markerWrittenMeanwhile_looksBack` | AC-5 | **fails:** "rows of this fetch … missing (1)" |
| `failedSeed_skipMeanwhileSetsALaterDate_olderSmsNotUploaded` | AC-5, second half (2.1) | guard: today's run does not look back at all; M-H16 |
| `windowReadError_firstPass_failsTheFetch_cursorClosed` | SC-2; gap of U-084 | guard; M-F8, M-G19 |
| `missingPermission_isNotAFailedRead` | gap of U-082 | guard; M-H13, M-H14 |
| *`SmsFirstRunTest`* | | |
| `firstRun_limitOne_rejectedRowFirst_laterSmsUploaded` | AC-6 | **fails:** "uploads of the backups": `[[], []]` instead of `[[], [2]]` |
| `firstRun_limitOne_twoRejectedRows_laterSmsUploaded` | AC-6 | **fails:** `[[], [], []]` instead of `[[], [], [3]]` |
| `firstRun_limitTwo_recordedRowsDoNotCount_theOthersDo` | AC-6: the limit still holds | **fails**, the same label |
| `firstRun_rejectedRowIsTriedAgain` | AC-6 (b) | guard; M-H10 |
| `firstRun_rowNotReadable_cursorClosed` | the new loop closes its cursor | **fails:** "nothing was thrown": the loop does not exist yet |
| `groupWidened_recordedSmsBehindTheStop_uploaded` | PO-AB, first sequence (limit 2) | **fails with the loss itself:** "uploads of four backups after the group was widened … missing (1): 5" |
| `groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded` | PO-AB, second sequence, and an SMS of the same date | **fails:** "uploads after the stop … missing (2): 2, 3" |
| `firstRun_withoutALimit_everySmsOnce_rejectedOnesStayRecorded` | 2.9, the owner's case | guard; M-H28, M-H29 |
| `laterUpload_recordedSmsAboveIt_notLookedAtAgain` | 2.9, later backups | guard; M-H27 |
| `cutOffRestore_restoredSmsUploadedOnceMoreAtMost` | 2.9, the price; rulings 89, 176 | guard; M-H29 |
| `restoreBesideTheFirstUpload_onlyTheSmsInFlightUploadedOnceMore` | the same beside a running restore | guard; M-H27, M-H29 |
| `firstRunMarker_overlappingRestore` | AC-7, P-B | **fails:** "watermark after both … expected: 1700000000000 … but was : -1" |
| `firstRunMarker_notBesideAnotherWatermark` | AC-7: the check is as wide as before | guard; M-H17 |
| *`SmsSelectionGapsTest`*, four tests | 2.6 | guards; M-H18 to M-H21 |
| *`SmsBinaryConverterTest`* `converter_realBinaryBody`, `…Address` | AC-8 | guards; M-H12 |

The story estimated 17 tests; all of them are here under its names. Sixteen are added: six for the gaps the orchestrator handed over, four for what this plan adds (the second half of AC-5, the limit that still holds, the closed cursor, the width of the marker's check), six for PO-AB. With limit 1 the review's first sequence loses nothing on today's code, which is slower but reaches S2; the test uses limit 2 and three received SMS, where today's code loses it too.

**Existing tests the change could turn red:** none expected but the one below. Searched: every test that names the first-run marker, `isFirstBackup`, `-1`, `LIMIT`, the two warnings or the seeding. **One would have been turned red by the cure, now and then:** `recordLock_twoThreadsWithSeparatePreferences_everyEntryIsKept` (E-37). The model ran 44 of the other tests of the eight classes, the six tests of `SmsBackupWindowTest` and 47 more of the five classes of U-070 and U-079 before and after the change with equal results (11 cases cannot run there, in both states). The whole suite (I3) decides: row D2.

### Injections (one at a time, on the fixed files; each run is the eight classes of `CLASSES`; M-H22 a single test; M-H27 and M-H29, which spoil every backup, one class)

"Must fail" is the complete set; the texts are in `WANT` of T-1. Seen in the model, on the final files, for all but M-H12 and M-H22, which are derived by hand.

| Id | Fault | Must fail |
|----|-------|-----------|
| M-H1 | the count check of the seed rows removed | `shortSeed_upgrade`, `shortSeed_skip` |
| M-H2 | entries compared instead of rows | `seedRowWithoutKey_…`. (AC-1 itself stays green: two entries are fewer than five too. The story's cell "AC-1, the guard" is read as the guard) |
| M-H3 | `moveToFirst()` false is "no SMS" whatever the count | `shortNewest_skip` |
| M-H4 | the count check of the first window pass removed | `shortWindow_firstPass`, at "SMS queries": the second pass still catches it, one query later |
| M-H5 | the count check of the second pass removed | `shortWindow_secondPass` |
| M-H6 | `SQLiteException` of the seed rows let through | the two `…_move` |
| M-H7 | `IllegalStateException` let through | the two `…_cell` |
| M-H8 | the look-back stays off after a failed seeding | `failedSeed_marker…` |
| M-H9 | the first-run query keeps its `LIMIT` | the two `firstRun_limitOne_…`, `firstRun_limitTwo_…` |
| M-H10 | recorded rows dropped in a first run | `firstRun_rejectedRowIsTriedAgain`; since A1 also `groupWidened_recordedSmsBehindTheStop_…` |
| M-H11 | the marker's check outside the lock | `firstRunMarker_overlappingRestore` |
| M-H12 | another text for a binary value in `MessageConverter` | the two `converter_…` |
| M-H13 | the strict query catches every `RuntimeException` | `missingPermission_…`; `forwardQueryThrows_…`, `selectionEndsWithTheFetch_…` |
| M-H14 | the seed rows' `catch` takes every `RuntimeException` | `missingPermission_…` |
| M-H15 | the first run's limit is not applied | `firstRun_limitOne_twoRejectedRows_…`, `firstRun_limitTwo_…`; `firstRun_rowNotReadable_…` (the deleted line holds the loop's only read of a row: "nothing was thrown") |
| M-H16 | the marker alone decides (the story's line) | `failedSeed_skipMeanwhile…` |
| M-H17 | the marker's check asks for the SMS watermark only | both `firstRunMarker_…` |
| M-H18 | no lock in Skip's write | `skipsWrite_…` |
| M-H19 | no lock at the end of a selection | `endOfAChoice_…` |
| M-H20 | `raised == watermark` removed from the shortcut | `raise_nothingDropped_…` |
| M-H21 | `countAbove(stored, watermark)` removed | `raise_rowRecordedBefore_…` |
| M-H22 | a backup that did not wait keeps its turn (`BackupTurn.kt`) | the one test it runs, `equalDatesSplitByTheLimit_…`, after 60 s, with the harness's text |
| M-H23 | the first run's cursor not closed on an exception | `firstRun_rowNotReadable_…` |
| M-H24 | the marker half of the AC-5 condition removed, only the date is compared | `shortSeed_upgrade`, the two `seedReadError_upgrade_…`, the two `failedSeed_upgrade_…` |
| M-H25 | the record forgets nothing (the cure removed) | the two `groupWidened_…` |
| M-H26 | only entries *above* the first watermark go (the reviewer's sign) | `groupWidened_uploadStops…`: the SMS of the same date |
| M-H27 | the record forgets at every upload; `SmsFirstRunTest` only | `laterUpload_…`, `restoreBeside…`, `groupWidened_uploadStops…` |
| M-H28 | the whole record goes at the first watermark | `firstRun_withoutALimit_…`, the two `firstRun_limitOne_…`, `firstRun_limitTwo_…` |
| M-H29 | the record forgets *after* the uploaded SMS has been added; `SmsFirstRunTest` only | `cutOffRestore_…`, `restoreBeside…`, `firstRun_withoutALimit_…`, `laterUpload_…`, the two `groupWidened_…`, the three `firstRun_limit…`, `firstRun_rejectedRowIsTriedAgain` |

M-H27 and M-H29 run one class only, so their sets say nothing about the other classes; that is enough for AC-11. M-H1 to M-H12 are the story's. M-H13 to M-H29 are added: each belongs to a guard that would otherwise fail under nothing, or to a line this plan adds.

**The expected texts of the runs to come (A4).** How Truth 1.4.5 builds a failure (its bytecode): first the message of `assertWithMessage`, on a line of its own; then, if it can tell from the test's bytecode what was asserted on, `value of: …`; then the facts. The keys of all facts that have a value are padded to the longest, so `but was` changes its spaces with the other lines. **A message, and a key without its colon, always survive; a key with its colon does not.** Which lines get `value of:` was asked of Truth's own inference, with the test classes of the last build:

| Run | Test (line of the assertion that fails) | Form | Expected fragment | Finding |
|-----|------|------|-------------------|---------|
| M-H27, again | `groupWidened_uploadStops…` (`SmsFirstRunTest:150`) | no message; `value of: getCalls()` | `expected to be empty`, `[checkSettings` | **corrected**; seen in the real run |
| | `laterUpload_…` (`:56`), `restoreBeside…` (`:218`) | message | the messages | hold; seen in the real run |
| M-H28 | the two `firstRun_limitOne_…`, `firstRun_withoutALimit_…` (`:56`); `firstRun_limitTwo_…` (`:55`) | message | the messages | hold |
| M-H29 | `firstRun_rejectedRowIsTriedAgain` (`:104`) | no message; the inference gives nothing here, so the old text would have held by this check | `expected to be empty`, `[checkSettings` | **corrected**, so that it does not depend on that |
| | `laterUpload_…` (`:178`) | no message; `value of: getAppended()` | `expected to be empty` (a line without a value, never padded) | holds |
| | `groupWidened_uploadStops…` (`:149`) | message, then `value of: ids(...)` | the message | holds |
| | the other seven (`:55`, `:56`, `:135`, `:192`, `:218`) | message | the messages | hold |
| M-F1 | the two `failedSeed_upgrade_…` (`SmsProviderFaultsTest:83`) | no message, no `value of:` | `unexpected (2)` (a key without its colon) | hold; seen in M-H24 |
| | `shortSeed_upgrade`, the two `seedReadError_upgrade_…` (`SmsShortReadTest:97`); `failedSeed_skipMeanwhile…` (`:279`) | message | the message; `unexpected (5)` | hold |
| M-F2 | the two `failedSeed_skip_…` (`SmsProviderFaultsTest:143`) | no message, no `value of:` | `instance of` | hold |
| M-F4 | `shortNewest_skip` (`SmsShortReadTest:156`) | message, then `value of:` | the message | holds |
| | `emptyPhone_skip` (`SmsProviderFaultsTest:181`) | no message, no `value of:` | `instance of` | holds |
| M-F5 | the two `failedWindow_…` (`SmsProviderFaultsTest:230`) | no message, no `value of:` | `unexpected (1)` | hold |
| M-F8, M-F9, M-G19 | the short windows (`SmsShortReadTest:217`), `windowReadError_…` (`:242`), the two `lateException_…` (`SmsProviderFaultsTest:285`, `:286`), `forwardQueryThrows_…` (`SmsRecordOverlapTest:437`) | message | the messages | hold |
| M-F12 | `shortSeed_upgrade`, the two `seedReadError_upgrade_…` (`SmsShortReadTest:99`), `failedSeed_marker…` (`:259`) | message | the messages | hold |
| | `failedSeed_upgrade_restoredSms…` (`SmsProviderFaultsTest:111`) | no message, no `value of:` | `unexpected (1)` | holds |
| M-G3 | eleven of `SmsRecordOverlapTest` (`:126`, `:176`, `:216`, `:236`, `:258`, `:279`, `:357`, `:375`) | message (`:357` also `value of:`) | the messages | hold |
| | `overlap_restoreRaises…_everyRowUploadedOnce` (`Overlap:184`) | message | the message; `unexpected (1)` | holds |
| M-G17 | `raiseDuringTheSeedQuery_…` (`SmsRecordOverlapTest:305`) | message | the message | holds |

This story changed the assertion of one test among these, `overlap_restoreRaises…` (E-31); its text is of this plan. The texts of the others come from U-082 and U-084 and their lines are unedited.

**P-D, earlier injections.** Of the eight the story names, five anchor in lines this story changes: M-F1, M-F2 (its line keeps its text, the method it calls changes), M-F5, M-F8, and M-G17 (inside the loop whose head changes). **M-G11, M-G16 and M-G18 do not:** their lines and the lines around them are the same; they are not run again. Four more, not named by the story, anchor in changed lines and are run too: M-F4, M-F9, M-F12, M-G19. M-G3 is run to see the stricter assertion of `Overlap` fail.

| Id | Form now | Must fail |
|----|----------|-----------|
| M-F1 | the two lines `lookBack = …;` replaced by an empty seeding | the two `failedSeed_upgrade_…` as before; `shortSeed_upgrade`, the two `seedReadError_upgrade_…`, `failedSeed_skipMeanwhile…` |
| M-F2 | word for word | the two `failedSeed_skip_…` as before |
| M-F4 | in the new block of the newest date | `emptyPhone_skip` as before; `shortNewest_skip` (another reason in the warning) |
| M-F5 | in the first of the two `catch` blocks | the two `failedWindow_…` as before |
| M-F8, M-F9 | in `closeBoth` | the two `lateException_…` as before; the short windows; `windowReadError_…` and `forwardQueryThrows_…` (M-F8) |
| M-F12 | with the warning's line | `failedSeed_upgrade_restoredSms…` as before; `shortSeed_upgrade`, the two `seedReadError_upgrade_…`, `failedSeed_marker…` |
| M-G3 | word for word | the eleven of U-084; **`overlap_restoreRaises…_everyRowUploadedOnce`** |
| M-G17 | word for word | `raiseDuringTheSeedQuery_…` as before |
| M-G19 | in `closeBoth` | `forwardQueryThrows_…` as before; `shortWindow_firstPass`, `windowReadError_…` |

## 6. Steps

### 6.0 This block opens every shell call (from the repository root)

```bash
unset MSYS_NO_PATHCONV
W=sdlc/artifacts/build/sprints/sprint-025/U-085; E=$W/evidence; TL=$E/tools; PL=$W/plan.md
T=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools      # read-only: sanitize.py, jacoco_pkgs.py
B45=sdlc/artifacts/build/sprints/sprint-025/BUG-045/evidence/tools/bug045.py      # read-only: the named lines of package activity
R=app/build/test-results/testDebugUnitTest; JX=app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml
FP=app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java
DS=sdlc/artifacts/design/modernization/DES-MODERNIZATION-014-toolchain-runtime-libraries-platform-level-design.md
ST=sdlc/artifacts/build/sprints/sprint-025/U-085-late-visible-sms-look-back-robustness-part-3.md
RQ=sdlc/artifacts/requirements/modernization/REQ-MODERNIZATION-020-backup-completeness-for-late-visible-messages.md; CR=sdlc/artifacts/build/change-records/CR-022-req-020-first-run-with-a-limit-before-u-085.md
WATCH="app k9mail-vendored build.gradle settings.gradle gradle gradle.properties sdlc/artifacts/design sdlc/artifacts/requirements"
WORK="<the work folder the brief names>"; L=$WORK/logs              # raw logs, pristine copies; never named in a repository file
py() { python -B -I -X utf8 "$@"; }
u85() { py $TL/u085.py "$@"; }
san() { rm -f "$2"; py $T/sanitize.py "$@"; echo "san-exit=$?"; }
ref() { if grep -nE 'HTTP[^ ]* (403|429)|status code (403|429)|Too Many Requests|Could not (GET|HEAD)|[Rr]ate.?limit' "$L/$1.log"; then echo "refusal=YES: row D7"; else echo "refusal=none"; fi; }
run() { local n=$1; shift; rm -rf app/build/test-results/testDebugUnitTest app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml
  ./gradlew --console=plain "$@" > "$L/$n.log" 2>&1; echo "exit=$?" >> "$L/$n.log"
  { grep -E '^BUILD |^exit=' "$L/$n.log"; ref "$n"; u85 totals $R; } > "$L/$n-run.txt" 2>&1; }
# save <verdict's name> <run>: Gradle's time and exit, the refusal check, the totals for each class and the verdict, in one evidence file
save() { { cat "$L/$2-blobs.txt" 2>/dev/null; cat "$L/$2-run.txt"; u85 judge "$1" $R "$L/$2.log"; echo "judge-exit=$?"; } > "$L/$2-all.txt" 2>&1
  san "$L/$2-all.txt" "$E/$2.txt"; grep -vE '^  com\.' "$E/$2.txt"; }
# the injection's entry in mutation-log.md gets its verdict; then the entry is shown
logged() { u85 verdict "$1" "$E/$1.txt"; tail -n 8 $E/mutation-log.md; }
cov() { py $T/jacoco_pkgs.py $JX > "$E/$1-coverage.txt"; grep -E 'smssync\.(activity|mail|mail\.transport|preferences|service) ' "$E/$1-coverage.txt"
  py $B45 cover end $JX > "$E/$1-lines.txt" 2>&1; echo "cover-exit=$?" >> "$E/$1-lines.txt"; cat "$E/$1-lines.txt"; }
frozen() { tr -d '\r' | sed -n '/ chooseBesideARaise(@NonNull/,/^    }$/p' > "$L/frozen.txt"; wc -l < "$L/frozen.txt"; sha256sum < "$L/frozen.txt"; }
GATE=":app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport"
```

- One Gradle run at a time, in the foreground, tool timeout 600000 ms, never with `MSYS_NO_PATHCONV` set. If the harness moves it to the background, wait for the notice. **Never `--refresh-dependencies` or `--write-verification-metadata`.** A repository's refusal ends the session.
- **Never the programs `diff` or `cmp`**; `git diff` and `git diff --no-index` are fine. No `unzip`/`zipinfo` (Python `zipfile`); `javap` only by a JDK's full path; `command ls -1`; Python writes CRLF in text mode; Python always with `-B`. A planned `rm -rf` names its path, as in `run`.
- No commit, `git stash`, `reset`, `checkout` or `restore`. No process is stopped that this session did not start. No user-profile path, user name, host name or e-mail address in a repository file.
- The framework's hooks change the story's front matter, its row in `sprint-plan.md` and `sdlc/.skill-context.json`. Not the developer's; never edited back.
- **Every figure the log states stands in an evidence file.** What does not is left out of the log.
- **Never a stop between `inject` and `restore`:** both stand in one call.

### Session 1

**`START` is `4b0d298e`** (CR-022, Part 1; Records 92 to 94) **or a later commit on it that changes documents only,** such as the one that adds this plan.

### I0 — Start (run 1)

```bash
mkdir -p "$L" $TL
py -c "
import re, sys
t = open(sys.argv[1], encoding='utf-8', newline='').read().replace('\r\n', '\n')
b = re.search(r'^#### T-1 .*?^\x60{3}python\n(.*?)^\x60{3}$', t, re.S | re.M).group(1)
open(sys.argv[2], 'wb').write(b.encode()); print('written')
" $PL $TL/u085.py
{ git rev-parse HEAD; git status --porcelain --untracked-files=all -- $WATCH; echo "porcelain-end"
git merge-base --is-ancestor 4b0d298e HEAD; echo "ancestor-exit=$?"; git diff --name-only 4b0d298e HEAD -- $WATCH; echo "changed-since-end"
echo "requirement $(git hash-object $RQ) record $(grep '^| `REQ-020` blobs' $CR | grep -oE '[0-9a-f]{40}' | sed -n 3p)"; echo "design $(git hash-object $DS) record $(grep '^| `DES-014` blobs' $CR | grep -oE '[0-9a-f]{40}' | sed -n 3p)"
grep -m1 '^status:' $CR; echo "AC-14 in the story: $(grep -c '^- \[ \] AC-14 (PO-AB' $ST)"
git hash-object --no-filters $TL/u085.py; u85 state start; echo "state-exit=$?"
for s in U-081 U-082 U-083 U-084 U-086; do echo "$s $(grep -m1 '^status:' sdlc/artifacts/build/sprints/sprint-025/$s-*.md)"; done
git grep -h "@Test" HEAD -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"; git show HEAD:$FP | frozen; ./gradlew --status; } > "$L/I0-start.log" 2>&1; san "$L/I0-start.log" $E/I0-start.txt; cat $E/I0-start.txt
run I0 $GATE; san "$L/I0-run.txt" "$E/I0-gate.txt"; grep -vE '^  com\.' "$E/I0-gate.txt"; cov I0
```

Expected: `written`; HEAD, noted as `START`; nothing before `porcelain-end`; `ancestor-exit=0` and nothing before `changed-since-end` (neither code nor requirement nor design has changed since `4b0d298e`); **`requirement` and `record` both `9ce4c75c49ff1dde586e74cb7a6b5399ba57b5bd`, `design` and `record` both `1e6068184aa10823f23c2944c66876104bd8acb0`**; `status: implemented`; `AC-14 in the story: 1`; `1289541284fcbc4ba28319c60c1a3f8e38c9c880`; only `ok`, the five new files `absent`, `state-exit=0`; five times `status: done`; `1073`; `14` and `7716edd860e7a2f3728b47e786109f67360220c7b92382eddfdc2eb76fbd5d7a`; no daemon `BUSY`. Gate: `exit=0`, `refusal=none`, `files=108 tests=1073 failures=0 errors=0 skipped=2`. Coverage: `activity` 390 to 420 of 1023 with `RESULT cover end OK`; `mail` 600 of 746, `mail.transport` 314 of 357, `preferences` 481 or 476 of 574, `service` 1474 of 1645. **Begin the implementation log now.**

### I1 — Red (run 2)

```bash
{ u85 files $PL && u85 apply $PL 0; echo "apply-exit=$?"; } > "$L/I1-red-blobs.txt" 2>&1
grep -q "^apply-exit=0" "$L/I1-red-blobs.txt" && run I1-red :app:testDebugUnitTest $(u85 classes RED); save RED I1-red
```

Expected: only `ok`, `apply-exit=0`; `exit=1`; 79 cases, 17 failed with the texts of section 5; `RESULT run=RED cases=79 failed=17 expected-failures=17 matches`; `judge-exit=0`. The two edited tests of `Overlap` pass on the old code: their case ended with U-084 and U-086.

### I2 — Part 1: the reads (run 3)

```bash
{ u85 apply $PL 1; echo "apply-exit=$?"; } > "$L/I2-part1-blobs.txt" 2>&1
grep -q "^apply-exit=0" "$L/I2-part1-blobs.txt" && run I2-part1 :app:testDebugUnitTest $(u85 classes PART1); save PART1 I2-part1
```

Expected: `exit=1`; only the four `firstRun_…`, the two `groupWidened_…` and the one `firstRunMarker_…` of part 2 still fail: `RESULT run=PART1 cases=79 failed=7 expected-failures=7 matches`. **A safe place to stop** (the story's line).

### I3 — Part 2: the first run and the comments; the whole suite before any injection (run 4)

```bash
{ u85 apply $PL 2; echo "apply-exit=$?"; git diff --numstat -- $WATCH; } > "$L/I3-suite-blobs.txt" 2>&1
grep -q "^apply-exit=0" "$L/I3-suite-blobs.txt" && run I3-suite :app:testDebugUnitTest :app:jacocoTestReport; save SUITE I3-suite; cov I3
{ u85 copies "$WORK"; echo "copies-exit=$?"; } > "$L/I3-copies.log" 2>&1; san "$L/I3-copies.log" $E/I3-copies.txt; cat $E/I3-copies.txt
```

Expected: only `ok`; the nine numstat pairs of section 3 and no other line (Git's notes about line ends are no finding); `exit=0`; **`files=112 tests=1106 failures=0 errors=0 skipped=2`**; `RESULT run=SUITE … matches`; `copies-exit=0`; the coverage **totals** of I6 already now: `service` 1679, `preferences` 583 (another total: row D10, here and not at the last run).

### I4 — Injections M-H1 to M-H12 (runs 5 to 16), each in one call of its own

```bash
I=M-H1; u85 inject "$WORK" $I > "$L/$I-blobs.txt" 2>&1; if grep -q "^APPLIED $I " "$L/$I-blobs.txt"; then run $I :app:testDebugUnitTest $(u85 classes $I); fi
{ u85 restore "$WORK"; echo "restore-exit=$?"; } >> "$L/$I-blobs.txt" 2>&1; save $I $I; logged $I
```

Expected each time: only `ok`, `APPLIED …`, `RESTORED`, `restore-exit=0`; `exit=1`; `RESULT run=M-Hn … matches`; `judge-exit=0`. **AC-11's protocol:** `inject` writes into `$E/mutation-log.md`, before it edits, the line `### M-Hn APPLYING <time>` with the file, its blob and the expected failing set; `restore` compares every blob, runs `git status --porcelain -- app/src/main` and adds the `restored` line; `logged` adds the failing tests and `verdict: detected`. After an interrupted call the first command is `u85 restore "$WORK"`.

**End of session 1.** The log holds: `START`; the blobs; the totals of I0 to I3; the coverage of I0; for each injection so far its line; the next id; rows that fired. Daemon: `./gradlew --status` shows none `BUSY`. If the session has to end earlier: after I2, after I3 or between two injections, never elsewhere.

### Session 2

### I5 — Check, then the other injections (runs 17 to 31; the rest in session 3)

```bash
{ git rev-parse HEAD; git status --porcelain --untracked-files=all -- $WATCH; git hash-object --no-filters $TL/u085.py; u85 state fixed; echo "state-exit=$?"; for i in $(seq 1 12); do echo "M-H$i $(grep -h '^RESULT' $E/M-H$i.txt)"; done; grep -cE '^### .* APPLYING|^- restored: |^- verdict: detected' $E/mutation-log.md; ./gradlew --status; } > "$L/I5-check.log" 2>&1; san "$L/I5-check.log" $E/I5-check.txt; cat $E/I5-check.txt
```

Expected: `START`; nine ` M` and five `??` under `app/`, nothing else; the tool's blob; only `ok`; twelve `matches`; `36` (three lines for each injection). Another HEAD is right only if the brief names it. If a pristine copy is gone: `u85 copies "$WORK"` (it checks the fixed state itself).

Then the call of I4 for `M-H13` to `M-H29` and `M-F1 M-F2 M-F4 M-F5 M-F8 M-F9 M-F12 M-G3 M-G17 M-G19`, one by one. M-H22 takes a minute longer and runs one test: `cases=1`; M-H27 and M-H29 run one class: `cases=13`.

**Session 2 ended here at M-H27 (row D4):** runs 17 to 31, M-H13 to M-H26 `detected`, M-H27 stopped by the tool's wrong text (Amendment A4).

### Session 3

### I5, continued — Check, M-H27 again, then the rest (runs 32 to 44)

The shell block of 6.0 opens every call, as before.

```bash
cp $TL/u085.py "$WORK/u085-a3.py"; git hash-object --no-filters $TL/u085.py $PL
py -c "
import re, sys
t = open(sys.argv[1], encoding='utf-8', newline='').read().replace('\r\n', '\n')
b = re.search(r'^#### T-1 .*?^\x60{3}python\n(.*?)^\x60{3}$', t, re.S | re.M).group(1)
open(sys.argv[2], 'wb').write(b.encode()); print('written')
" $PL $TL/u085.py
{ git rev-parse HEAD; git diff --name-only f03483b2 HEAD -- $WATCH; echo "changed-since-end"; git status --porcelain --untracked-files=all -- $WATCH; git hash-object --no-filters $PL $TL/u085.py; u85 state fixed; echo "state-exit=$?"; u85 copies "$WORK" > "$L/I5a4-copies.txt" 2>&1; echo "copies-exit=$?"
for w in '^### .* APPLYING' '^- restored: ' '^- verdict: detected' '^- verdict: NOT'; do echo "$w $(grep -cE "$w" $E/mutation-log.md)"; done; ./gradlew --status; } > "$L/I5-check-a4.log" 2>&1; san "$L/I5-check-a4.log" $E/I5-check-a4.txt; cat $E/I5-check-a4.txt
```

Expected: first `11b7a63ec052668a24423dce7d731a5283a3a831` (the tool of sessions 1 and 2) and the plan's blob, then `written`. HEAD is `f03483b2…` or a later commit; nothing before `changed-since-end`; nine ` M` and five `??` under `app/`, nothing else; the plan's blob **as the brief names it**; the tool `1289541284fcbc4ba28319c60c1a3f8e38c9c880`; only `ok` and `state-exit=0`: no injection is applied; `copies-exit=0`; the injection log `27`, `27`, `26`, `1`; no daemon `BUSY`.

**M-H27 again (run 32),** under a name of its own, so that the first run's files stay:

```bash
I=M-H27; N=M-H27-a4; u85 inject "$WORK" $I a4 > "$L/$N-blobs.txt" 2>&1; if grep -q "^APPLIED $I " "$L/$N-blobs.txt"; then run $N :app:testDebugUnitTest $(u85 classes $I); fi
{ u85 restore "$WORK"; echo "restore-exit=$?"; } >> "$L/$N-blobs.txt" 2>&1; save $I $N; u85 verdict $I "$E/$N.txt"; tail -n 8 $E/mutation-log.md
```

Expected: `RESULT run=M-H27 cases=13 failed=3 expected-failures=3 matches`, `restore-exit=0`, `judge-exit=0`; in the log `### M-H27 APPLYING <time> (a4)` and `verdict: detected`.

Then the call of I4 for `M-H28 M-H29 M-F1 M-F2 M-F4 M-F5 M-F8 M-F9 M-F12 M-G3 M-G17 M-G19` (runs 33 to 44), one by one; M-H29 with `cases=13`. No entry and no evidence file of the 26 good runs is touched. Safe places to stop: between two injections, and before I6.

### I6 — End (run 45)

```bash
u85 state fixed > "$L/I6-gate-blobs.txt" 2>&1; run I6-gate $GATE; save SUITE I6-gate; cov I6
# CR-022's close-out: the searches of its conditions, here on the end state
{ q() { echo "--- $1"; git grep -nF -- "$1" -- "$2"; echo "lines=$(git grep -hF -- "$1" -- "$2" | wc -l)"; }
q 'return getFirstRunSmsItems(record, group, max);' $FP; q 'record.removeIf(entry -> SmsBackupWindow.dateOf(entry) >= watermark);' app/src/main
q 'failIfEndedEarly(' $FP; q 'preferences.getMaxSyncedDate(DataType.SMS) <= watermark' $FP; q 'markFirstRunDone()' app/src/main
git grep -nF -B 1 'record.removeIf(' -- app/src/main; echo "requirement $(git hash-object $RQ)"; echo "design $(git hash-object $DS)"; } > "$L/I6-cr022.log" 2>&1; san "$L/I6-cr022.log" $E/I6-cr022.txt; cat $E/I6-cr022.txt
mkdir -p "$WORK/apk"; cp app/build/outputs/apk/debug/*.apk "$WORK/apk/end-app-debug.apk"
{ sha256sum < "$WORK/apk/end-app-debug.apk"; u85 state fixed; git status --porcelain --untracked-files=all -- $WATCH; git diff --numstat -- $WATCH
git grep --untracked -h "@Test" -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"
echo "--- AC-12, the frozen rule"; frozen < $FP; git diff -U0 -- $FP | grep -nE '^[-+].*\b(lateBefore|lateStored|remaining|raised|recordedAbove|first|asked)\b *(=[^=]|\+\+)'; echo "grep-exit=$?"
echo "--- IC-2"; git grep -n "setMaxSyncedDate(DataType\." -- app/src/main; echo "grep-exit=$?"; git grep -n "markFirstRunDone" -- app/src/main
echo "--- comment lines only"; git diff -U0 -- app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt app/src/main/java/com/zegoggles/smssync/service/LateVisibleSmsCursor.java app/src/test/java/com/zegoggles/smssync/service/BackupWorkerIntegrationTest.kt app/src/test/java/com/zegoggles/smssync/service/RestoreWorkerIntegrationTest.kt | grep -E '^[-+][^-+]'
echo "--- IC-3"; grep -n "moveTo" $FP; echo "--- AC-11"; for w in '^### .* APPLYING' '^- restored: ' '^- verdict: detected' '^- verdict: NOT'; do echo "$w $(grep -cE "$w" $E/mutation-log.md)"; done; } > "$L/I6-final.log" 2>&1; san "$L/I6-final.log" $E/I6-final.txt; cat $E/I6-final.txt
```

Expected: `exit=0`, `refusal=none`, `files=112 tests=1106 failures=0 errors=0 skipped=2`, `RESULT run=SUITE … matches`; nine ` M`, five `??`, nothing else; the nine numstat pairs; `1106`; the frozen rule `14` and the hash of I0; no assignment changed (`grep-exit=1`); IC-2 prints nothing (`grep-exit=1`), then two lines (`Prefs`, `BW`); comment lines only; the nine lines of 2.8; the injection log with 40, 40, 39 and 1 (M-H27 stands there twice). **`I6-cr022.txt`:** `lines=1`, `1`, `5`, `1`, `2`; the `removeIf` line below `if (stored <= 0 && watermark > 0) {`; the requirement and the design with the blobs of I0. In `I6-gate.txt` every test that AC-1 to AC-8 and AC-14 name stands as passed (AC-13). The checks read the working tree; after the commit the orchestrator repeats AC-12's `git diff` commands with `<start>` and `<end>`.

**Coverage.** Totals counted with JaCoCo's own analyser on the compiled classes: `service` **1679** lines (1645 + 34 `Fetcher` - 2 `BW` + 2 `Harness`), `preferences` **583** (574 + 9). `Harness` is the only test-side class that changes a total; every new class has "Test" in its name and is not counted. Covered, derived: `service` about 1511 (every new line; six lines of `BW` that no test reached, the two `SecurityException` branches), not below 1505; `preferences` 490 or 485; `mail` 600 of 746, `mail.transport` 314 of 357; `activity` `cover end OK`. No floor and no build file changes.

## 7. The Implementation Log, the Scan, the Files

**The log** (`$W/implementation-log.md`) says: `START`, blobs, totals, coverage, the hash of the saved APK, Gradle runs with their times, rows that fired (D4 at M-H27); **the table of runs shows M-H27 twice:** the first run with "the planned three failed; the tool's text was wrong, ruling 204", the second marked `a4`; every test with its label (red, guard) and what became of it; the table of 2.8 (IC-3); then, in three lists:

- **Shown by a probe that was seen failing:** AC-1, AC-2, AC-3 (both passes, cursors included), AC-4, AC-5 (first half at I1, second half through M-H16), AC-6 (the tries after a widened group through M-H10), **AC-14: both sequences of the loss at I1, and that later backups, the owner's first backup and a restored SMS are as 2.9 says through M-H25 to M-H29**, AC-7, AC-8 (through M-H12), the six gaps of 2.6, the harness's limit (M-H22), `Overlap`'s "once" (M-G3).
- **Rests on a guard that no injection makes fail:** one half of `cutOffRestore_…`: that the *restored* SMS goes up at most once more. M-H29 makes that test fail at its other half; the bound itself is read (2.9).
- **Only read:** that a real provider that dies behaves as section 1 says, and how rarely it can (its last paragraph); that a row deleted between two pages is not seen by the count check, and is not modelled by the fixture: there the move answers true (BUG-047); that `BackupCursors.close()` closes the MMS and call-log cursors of AC-3 (the test asks the SMS cursors only); AC-4 for other exceptions than the two named (section 11, R2); the state of 2.1 on a phone; the forward rows without a check (2.8), and that beside a restore's raise such a row is taken later only with the conditions stated there; what is left to MMS and calls (2.4); the comments (AC-9, each row ticked); that one hold covers check and write in `markFirstRunDone`; that the record is kept when the first uploaded SMS has no date above 0 (`watermark > 0` in the cure): no test, no injection; without it rejected SMS would only be looked at again.

For the cases the planner's histories leave out (a restore or a Reset beside the first upload, a change between two groups) the log may cite the depth check's model (`expert-depth-check.md`, pass 2, section 1: about 16,100 histories in each of four settings, no SMS lost or doubled because of the cure). It is a model, not a test of the app.

**IC-4, "When BUG-031 can close"**, point by point:

| # | Point | Evidence |
|---|-------|----------|
| 1 | U-079, U-082, U-084 and this story are done | `I0-start.txt` for the first ones (U-079: its front matter); this story: by the orchestrator at the close |
| 2 | Items 1 to 12 each have a story and a criterion, or a ruling | 1: U-079. 2, 3, 9, row I-6 of 7: U-082. 4, 6, 8, 10, the rest of 7: U-084. 5: ruling 89, and ruling 197 keeps it. 11: AC-1 to AC-3. 12: AC-6 |
| 3 | The three hand-overs of ruling 139 | AC-4; AC-8; AC-5: their tests in `I1-red.txt`, `I3-suite.txt`, `M-H6`, `M-H7`, `M-H8`, `M-H12`, `M-H16` |
| 4 | What is left out has a home | SC-6: BUG-047. SC-2: ruling 197. SC-4, SC-5: PO-Z, PO-AA. SC-8: the first two stand in BUG-047, AC-7; the third is done here (E-27 to E-31), to be noted there at the close |

**AC-13, device, in these words:** "not run: not reachable. Neither a provider that dies between two pages nor the overlap of AC-7 can be produced on purpose." Last:

```bash
grep -rnE '[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+\.[A-Za-z]{2,}|Users[/\\]|AppData' $W/implementation-log.md $E --exclude-dir=tools; echo "scan-exit=$?"     # 1 = nothing found
grep -rnE 'scan|START' $W/implementation-log.md $E --exclude-dir=tools | grep -c "implementation-log.md"     # above 0: the scan's form reads the log
command ls -1 $TL     # u085.py only
```

**Files for the orchestrator's commit:** the nine files of section 3; the five new test files; `$W/implementation-log.md`; `$TL/u085.py`; `$E/I0-{start,gate,coverage,lines}.txt`, `I1-red.txt`, `I2-part1.txt`, `I3-{suite,copies,coverage,lines}.txt`, `I5-{check,stop,check-a4}.txt`, `mutation-log.md`, the 39 files `M-….txt`, `M-H27-{texts,a4}.txt`, `I6-{gate,coverage,lines,final,cr022}.txt`.

## 8. Decision Table (no row is a repair)

| Row | Observation | What the developer does |
|-----|-------------|-------------------------|
| D1 | At I0, I5 or I6 another HEAD than expected, another blob (the requirement's, the design's and the tool's included), count or hash of the frozen rule, a story of condition 2 not `done`, CR-022 not `implemented`, a change since `4b0d298e` under `WATCH`, no AC-14 in the story, other changed or new files under `WATCH` than stated, other numstat pairs, fewer than twelve `matches`, a daemon `BUSY`, or a sign that another story is being built | Stop and report |
| D2 | A gate or the suite fails, or another total | Except in D5: stop and report. A failing **existing** test is a stop, never an edit |
| D3 | The red run or the run of part 1 does not match: a red test passes, a guard fails, another text | Except in D5: **stop and report** the case and its text. Nothing is adjusted |
| D4 | An injection does not match | It is restored already (check with `u85 state fixed`). Stop and report; no repeat |
| D5 | The only extra failures are class-level ones with no test case run and "Couldn't create lock file … `.robolectric-download-lock`" | Not conclusive: infrastructure. The same step **once** more, its files named with `-r2`. A second occurrence is a stop |
| D6 | The tool prints `BAD`, or `restore` or `copies` fails | Stop and report. Nothing else runs; never by Git |
| D7 | `refusal=YES`, or a dependency's verification fails | The session ends at once |
| D8 | A log without `exit=`, a run that reaches the 600000 ms, or the shell or a tool ends without a visible reason | With a fault injected first `u85 restore "$WORK"`, once `./gradlew --status` shows no `BUSY` daemon. Then stop, no second try, report |
| D9 | A test that hangs or runs out: "has neither ended nor waited for a lock", "has not ended", "the backup has not ended within 60000 ms" outside M-H22, `TimeoutCancellationException`; or "the turn was still taken" | Stop and report the text and the time; no repeat. (In the runs that must fail, only if the verdict does not match) |
| D10 | Coverage: another **total** than stated for `service`, `preferences`, `mail`, `mail.transport`; `service` below 1505, `preferences` other than 490 or 485 (after I3 and at I6; 481 or 476 at I0), `mail` or `mail.transport` below I0; `cover end NOT OK` | Stop and report. **No stop:** `activity` inside the thirty named lines; `service` above 1505 |
| D11 | `sanitize.py` refuses, or the scan finds a line | Leave the file out, stop and report the line numbers |
| D12 | A test passes in one run and fails in another on the same code | Stop and report: a finding, also if a repeat would pass |
| D13 | The brief names no work folder | Ask; start nothing |
| D14 | **Any other difference from an "Expected" paragraph:** another numstat pair, a changed assignment of the frozen rule, a hit of the IC-2 search, a changed line that is not a comment, another `@Test` count, another number in the injection log or in `I6-cr022.txt` | Stop and report |

## 9. Device: a Regression Check Only (orchestrator, after the reviews)

**What cannot be shown there, and why.** A provider that dies between two pages, or a row it cannot read: nothing inside the allowance makes one. The overlap of AC-7 and the Skip of AC-5: moments that cannot be hit on purpose. **A first backup with a limit:** it needs a phone without a watermark, which on this device only Reset gives. Reset is no setting that can be put back, and the backup after it would upload every message once more; besides, the smallest limit the app offers is 100, so the case needs a hundred SMS without an address. All of this is "not run", with these reasons.

**Worth a short check:** that an ordinary backup with a limit still works, because the rows of the look-back's window now pass a changed loop in every backup, and every SMS upload passes the method of 2.9 (its new lines act only at the first one). A run without any of the four warnings says nothing about reads that end early. Only `Pixel_9_Pro`, never `Pixel_10_Pro`. No system setting, no permission taken away, no uninstall, no clearing of app data, nothing written into the app's data from outside. The shell block, `ui`, `tap`, `mark`, `log` and `n` are those of `U-083/plan.md`, section 9a; `OW` is a new empty folder outside the repository.

1. `MSYS_NO_PATHCONV=1 "$ADB" -s $SER shell df /data` shows at least 1 GB available, else "not run: storage".
2. Copy the saved APK to `OW`, compare its hash with the log's; `install -r`, then `shell sync` and `shell sleep 10`: `Success`.
3. In the app's settings open "Items per backup", note the checked value (`NOTED`; `ui checked`), choose "100".
4. Steps 2 and 3 of `BUG-045/plan.md`, section 7, with two SMS ("U-085 test 1", "U-085 test 2") sent one after the other. **Observed** means: "Done", "Successfully backed up 2 items.", one log line `backedUp=2`, and **no** line that holds `SMS are left to the next backup`, `this backup does not look back`, `Skip not done` or `error querying DB`. If the automatic backup took one of them first: not conclusive, once more with two further SMS, then "not run".
5. "Backup" once more: "There were no items to backup.", log `nothing to backup`: the look-back's window holds both SMS and uploads neither again.
6. Put "Items per backup" back to `NOTED` and read it back. **The check is not complete until then.**
7. Delete the raw captures; `sync` and `sleep 10` before any shutdown. Record: `$E/device-check.txt` through `sanitize.py`: date, device, SDK level, APK hash, label counts, fixed log lines, `NOTED`, outcome. View dumps and pictures show the account's address and never go in.

One of the four warnings on this device would be a **finding of value:** the provider really gave an incomplete answer.

## 10. Contracts and Approved Texts; the Change Record CR-022

**Contracts: none changes, none becomes untrue.** CNTR-MODERNIZATION-004 v6, Rule 9 (approved): one backup at a time; a restore and `SKIP` neither wait nor are waited for. The plan relies on it (2.1, 2.2) and touches neither the turn nor its users. The record's lock is taken inside the turn by a backup, and alone by a restore, a Skip and a Reset; nothing takes the turn while it holds the record's lock. Rule 8 (`SKIP` through `executeSkip`) holds. CNTR-MODERNIZATION-007 v3, Rule 6 (approved): the caller stores only after a normal return; the write after the append is still that one call, after a normal return and from the returned date; what the record forgets at the first watermark is decided inside it. No contract speaks of the watermark's first-run value, of Skip's failure or of the first run's query. No new boundary: the new method is inside the app's own preferences class, called from the one place that wrote the marker before. **Wiring:** `BackupWorker.fetchAndBackupItems` calls `BulkFetcher` → `Fetcher` (unchanged entry) and `markFirstRunDone`; Skip goes through `skipSms` (unchanged entry).

**This story edits no approved document.**

| When | What |
|------|------|
| **Before the build: done.** CR-022, Part 1, commit `4b0d298e` | It took facts 1 to 8, 10, 11 and 13 below into a note on the first run and into AC-16, AC-17, AC-21, AC-23, AC-24, the Description, the Constraints and the note on overlapping operations, with a note that the code follows. **It changed two:** fact 9 did not hold in a first run beside a restore's raise, and "widened before that upload" is now "before the backup that makes it began", because a backup reads the group when it begins (`BW:205-212`, `:295-301`). Both are corrected below. Facts 9, 12 and 14 go into the close-out |
| **After the commit: CR-022's close-out edits,** Z-1 to Z-8 (the requirement) and D-1 to D-3 (DES-MODERNIZATION-014), all eleven by its script, or none | Z-1, Z-8: the note of open code goes. Z-2, Z-6, Z-7: the open concerns, now ruled. Z-3, Z-4: a read that ends early. Z-5: the marker -1 beside a restore. D-1 to D-3: condition (iv) of D14. **The orchestrator checks the record's conditions on the end commit;** I6 saves the same five searches from the end state (`I6-cr022.txt`), and the end gate runs every test they name |
| **At the close: a bug record** for rulings 200, 201 and 203 | Its facts stand below |

**The orchestrator's steps at the close, in this order** (ruling 203 for 2 and 3):

1. The end commit; CR-022's conditions checked on it.
2. **A dated addition in CR-022, with ruling 203, before its close-out script runs.** Z-4's New text gets the sentence end of remark 3 below. The script reads its texts from the record, so the change is made there and never by hand in the requirement. With the same close-out remarks 1 and 2 are corrected. The script tests for exactly eleven close-out edits: an existing edit is widened, or that number changes too. The record's two "After close-out" blobs of the requirement are computed again; `close` does not compare its result with them.
3. The addition is committed; then `closeout`, then `close`, then the blobs are compared by hand with the new values.
4. The bug record for rulings 200, 201 and 203, and the other hand-overs of section 11.
5. The QA record says of AC-24's evidence: "without edits to their statements".
6. For a later change of `DataTypePreferences.java`: the comment of E-35 says "one that a restore was inserting when it was cut off"; it should also name a restore at work at that moment (ruling 202).

**Until the close, ruling 201's case stands only in the decision appendix:** it reaches the requirement through Z-2 and in no other way. If `close` is not run, it needs another change record, as CR-022 says for Z-2, Z-6 and Z-7.

### The amended requirement against the planned code

| Text | The code |
|------|----------|
| Note, "Entries before the first upload" | `BW:408-412`; `RW:460-467`: true |
| "When the limit works differently"; "What that run does" | E-17, E-18: watermark not above 0, `max > 0`, record not empty; every recorded row and at most `max` others in date order; stops before the next other one: true |
| "What the first upload does, with a limit or without"; AC-17, second half | E-36: true. The uploaded SMS's own entry is added after the removal |
| "What follows"; "What stays"; the price; limits (1) to (5) | True (2.4, 2.9, section 11); shown by the two `groupWidened_…` and the guards |
| AC-16: the exception, once more | 2.9, the bound: true |
| AC-17 (a), (b), (c), (d) and the guard | The two `firstRun_limitOne_…`; `firstRun_limitTwo_…`; `groupWidened_recordedSmsBehindTheStop_…`; `groupWidened_uploadStops…`; `firstRun_rejectedRowIsTriedAgain`: numbers and order as written |
| AC-17: -1 to SMS and MMS; the first run lasts until a watermark exists | E-20, E-21: true |
| AC-21, both halves | The look-back's queries are unchanged; the loop of E-18 ends at the first SMS beyond the limit that the record does not hold: true |
| AC-23, both bounds and what the first watermark removes | E-36, then the pruning that is there: true |
| AC-24, both exceptions | True |
| "or stored its first upload" (ruling 202) | True; `restoreBesideTheFirstUpload_…` |

**Three remarks for the orchestrator, on words and not on the code** (all taken by ruling 203; corrected at the close, steps above):

1. *The note says "Entries dated before it stay".* Of these, the ones dated six hours or more below the first upload go in the same write, by the pruning that has been there since U-070. AC-23 says so rightly. Harmless, because no query reaches them again; the two sentences of the requirement differ.
2. *AC-24's evidence, "`BackupWorkerWatermarkTest` and `BackupWorkerIntegrationTest` pass without edits":* E-32 changes one comment line of the second, as the story's AC-9 asks. No statement of a test changes.
3. *Z-4, not yet applied, last sentence of its fourth point:* "If a restore raises the watermark above it meanwhile, the next backup takes it only if it is less than six hours below the raised date (ruling 162), and in a first run only if the first upload was stored before that raise". There is a second kind of run whose upload writes no marker: **the first backup after an upgrade whose seeding failed.** After a raise the next backup seeds and counts such an SMS as backed up too. Proposed: "…, and in a first run, or in a backup whose seeding failed, only if the record is marked as complete by then". Seen in the model, on the code at HEAD and on the planned code; not on a phone.

### Facts for the bug record (rulings 200, 201 and 203)

All were seen in a model only (section 12; the second order of ruling 200 in the depth check's), older than this story and not changed by it. None was run on Robolectric or a phone. Each loses an SMS without a sign. In each a Reset while no backup runs, followed by a backup, sends every SMS on the phone once more, the missing ones included.

**Ruling 200: a restore, not an upload, writes the first watermark.**
1. No watermark. A contact group is chosen; sent SMS S1 (10:00) and S2 (16:00) go to others.
2. A first backup rejects and records both. Nothing is uploaded: no watermark, no marker.
3. A restore inserts an SMS dated 12:00 and raises the watermark to 12:00 (`raiseSmsWatermark` writes the date only). The entries of S1 and S2 stay.
4. The group is set to everybody. The next backup finds a watermark and no marker, seeds, and counts S1 as backed up (PO-Z). S2 is above the watermark, but the record holds it: passed over, in every later backup too.

"Back up before you restore" does not help here: that backup uploaded nothing.

**The same with the group widened before the restore.** S1 (10:00) and S2 (16:00) are recorded, and the group is set to everybody. A first backup begins and has chosen its SMS. Before its first upload is stored, a restore raises the watermark to 12:00. The upload of S1 finds a stored date above 0, so the record forgets nothing. If this backup ends before S2 (at its limit, or because its upload stops), S2 is above the watermark and held by the record: passed over by every later backup. A restore that is not started beside a first backup avoids this order.

**Ruling 201: a restore overtakes a first backup that has not uploaded yet.**
1. No watermark, empty record. Own SMS P1 (10:00), P2 (11:00), P3 (12:00). A first backup has chosen: with a limit P1 only; without one all three.
2. Before its first upload is stored, a restore inserts an SMS dated 13:00 and raises the watermark to 13:00.
3. The upload of P1 is stored: the watermark stays at 13:00, the higher date. The stored value was above 0 and there is no marker, so **no marker is written** (`Prefs:209-211` after the change) and the record forgets nothing.
4. The backup ends: at its limit, or because the upload of P2 fails.
5. The next backup finds 13:00 and no marker, seeds the six hours below it, and counts P2 and P3 as backed up. They are never uploaded.

Had the upload of P1 been stored *before* the raise, it would have written the marker, and the next backup would have found P2 and P3 as late SMS.

**Ruling 203: a seeding that failed, then a restore's raise.** Accepted with the same advice as PO-Z and rulings 199 and 201.
1. After an upgrade: a watermark of 10:00 and no marker. New SMS N1 (11:00), N2 (12:00), N3 (13:00).
2. A backup's seed query fails, or its rows end early. The backup does not look back and uploads what is above the watermark; at its limit, or because its upload stops, it ends after N1. The watermark is 11:00. The stored value was above 0 and there is no marker, so **no marker is written**.
3. A restore inserts an SMS dated 14:00 and raises the watermark to 14:00.
4. The next backup finds 14:00 and no marker, seeds the six hours below it, and counts N2 and N3 as backed up. They are never uploaded, although they lie less than six hours below the raised date.

Without the restore the next backup would seed up to 11:00 and upload N2 and N3 as new SMS.

**Why the restore's raise is left as it is:** it runs for every restored SMS and by story U-084 does one thing, a compared write of one number under the record's lock. Letting the first raise forget entries as well would cure S2 but not S1, which PO-Z leaves out all the same, and it does nothing for rulings 201 and 203, which are about the missing marker. The loose ends of a restore beside or just before a first backup belong weighed together (Record 94).

### Facts for CR-022 (given with A1; 6 and 9 corrected with A2)

1. **When the first run changes.** Only while the stored SMS watermark is not above 0 (no value, or the marker -1), a limit per backup is set (100, 200 or 500 in the app) and the record holds at least one entry. Then the SMS query is the one of every first run, but without its `LIMIT`. In every other first run query, rows and order are as before.
2. **Which rows the run takes.** In date order from the oldest: every row the record holds, and at most as many other rows as the limit. It stops before the next other row. Recorded rows behind that place are not taken.
3. **What counts.** Recorded rows take no place of the limit **among SMS**. If they are no longer rejected, a run uploads more SMS than the limit. For MMS and calls every SMS row the run takes counts, recorded ones included: they get the limit minus all of them, at least 0.
4. **Who can have written an entry before the first upload.** (a) A backup that examined an SMS and rejected it: no address, or outside the chosen contact group. With a group the query leaves out *received* SMS from others, so those are never recorded; *sent* SMS to others are. (b) A restore that was cut off between the insert of an SMS and the raise of the watermark: at most one inserted SMS for each such restore. An SMS whose date is not a number never gets an entry.
5. **What the first upload does (new; with a limit and without).** When a backup stores the first SMS watermark, the record forgets every entry dated at or above it, except the uploaded SMS itself. Entries dated before it stay; those SMS were looked at in the same run and rejected.
6. **What follows.** An SMS that was rejected before the first upload, and no longer is because the contact group was widened before the backup that makes it began, is uploaded by that backup or by the ones after it, also if that backup stops at its limit or its upload fails after some SMS. No Reset is needed. Each such SMS is uploaded once. So the Description, AC-9 and AC-11 hold for both sequences of the review; no statement of a loss is needed for them.
7. **The price.** (a) A restored SMS of 4 (b) can be uploaded once more. Ruling 89 and the present note cover the cut-off restore. For a restore **beside** the first backup the note says "while a first backup chose its SMS (ruling 176)"; true is: "while a first backup chose its SMS or stored its first upload". The bound is the one SMS the restore is inserting at that moment. (b) An SMS that is still rejected and lies behind the stop is looked at once more, and takes one place of the limit in one later run.
8. **"No SMS is dropped because the record holds it"** is right for a first run only in the sense "a first run does not leave out an SMS because the record holds it"; SMS behind the stop wait. From the first watermark on, a recorded SMS is passed over.
9. **"Waits for the next backup"** (an SMS that was not read because the rows ended early): true in a first run too, because of 5. Beside a raise of the watermark by a restore it is true only if the SMS lies less than six hours below the raised date and the record has its marker by then: in a first run only if the first upload was stored before that raise (ruling 201), and not in a backup whose seeding failed (ruling 203).
10. **The sentence on the test** `firstRun_rejectedRowIsTriedAgain`: "on a phone whose only SMS was rejected because of the contact group, the next backup after the group is set to everybody uploads it". For the general statement the evidence is now `groupWidened_recordedSmsBehindTheStop_uploaded` and `groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded`, which both fail on the code before the story. `firstRun_rejectedRowIsTriedAgain` is a guard and no evidence for an exception.
11. **Not cured.** (a) SC-P2: a phone with at least as many rejected SMS as the limit and not one other SMS backs up neither MMS nor calls (ruling 198: a stated limit). (b) The time a limited first run takes grows with the square of the number of recorded rows (section 11, R4). (c) SMS rejected once a watermark exists, or by the run that makes the first upload, are not tried again after the group is widened: since U-070. (d) If a *restore* writes the first watermark, rejected SMS dated above it keep their entry and are passed over: ruling 200.
12. **A restore that runs while a first backup builds its query:** the query asks only above the raised date, and this and later backups pass over the phone's own SMS dated at or below it. Accepted **by ruling 199**, with the same advice as PO-Z; PO-Z itself concerns the six hours after a restore on a phone that has never backed up.
13. **The record's size (AC-23).** Without a watermark nothing is removed: it is bounded by the number of SMS that were rejected or that a cut-off restore recorded. The first watermark removes what is dated at or above it and what lies six hours or more below it. After that, rejected SMS above the watermark stay in the record too.
14. **The -1 marker:** written only while none of the three watermarks is stored, checked and written in one step under the record's lock; a date a restore stores is no longer replaced by it.

## 11. Risks, Scope Concerns, Hand-Overs

| # | Risk | Answer |
|---|------|--------|
| R1 | A provider that always announces more rows than it gives: SMS backup would stand still, each run ending in success | The warning in the log at every run; the store would have to be broken in the same way each time. Not seen anywhere; ruling 92 accepts the reaction. BUG-032, item 4, and U-089 are where the owner would learn of it (hand-over) |
| R2 | A seed that can never be read (one bad row): no marker, so no look-back, in every run | As with a failed query since U-082: new SMS are backed up, late ones are not; the warning is in the log. Before, every backup failed. **Two classes only are taken** (`SQLiteException`, `IllegalStateException`): an `IllegalArgumentException`, `UnsupportedOperationException` or `OperationCanceledException` from a seed row still ends the backup or the Skip without the warning and with the provider's text. Right as a decision (M-H14 guards it) |
| R3 | The tests differ on Robolectric from the model | The red run is their first real trial; D3 |
| R4 | A first run without `LIMIT` reads a large result | It stops after the limit plus the rejected rows. Each run converts every recorded row again, and for each of them `recordExaminedSms` reads and writes out the whole record, which nothing prunes without a watermark. The time grows with the square of their number: on a desktop 1 s for 1,000, 32 s for 5,000, 122 s for 10,000 (the depth check's measurement); a phone is slower. From roughly ten thousand rejected SMS before the first normal one, an automatic backup could reach WorkManager's ten minutes in every run and not get further; one started by hand is not bound by them. Accepted: only with a limit, and today a hundred are enough to stall |
| R5 | `BLOCKED` not reached on a slow machine | 30 s of looks; a miss names itself; D9 |
| R6 | The 60 s of the harness hit a slow but sound backup | The longest harness test runs 200 backups, each with a limit of its own |

**Scope concerns.** All are decided: SC-P1 to SC-P5 by ruling 198, SC-P6 by ruling 200, each as recommended. A2 and A3 raise none.

| # | Concern | Options | Recommendation |
|---|---------|---------|----------------|
| **SC-P1** | **AC-5 is built with a second condition** (Skip's date not above the run's watermark; 2.1), an added guard and an injection. The story's one line alone would upload up to six hours of old SMS again in the only state that is left | (a) As planned. (b) The story's line alone. (c) Leave AC-5 out | (a). One comparison; it keeps the criterion's test and its meaning |
| **SC-P2** | **A phone with at least as many rejected SMS as the limit and no other SMS never backs up MMS or calls** (2.4): `BulkFetcher` counts recorded rows against the shared limit. The same before; ruling 197 says recorded rows "do not count against the limit", but AC-12 does not list `BulkFetcher.java` | (a) State it (CR-022) and give it to the record of SC-8. (b) Change `BulkFetcher` here: the fetcher would have to say how many rows count | (a). It needs a limit (the owner has none), a hundred rejected SMS and not one normal SMS |
| SC-P3 | **The same gap as SC-P1 where the seeding succeeds:** a Skip that sets a later date while the seed query of a backup runs makes that backup take the SMS below its own watermark for late ones (`Fetcher:95-100`, `lookBack` stays true). Second copies, no loss. Read, not run; older than this story, and since U-086 only Skip can cause it | (a) Into the record of SC-8. (b) Here: the condition of SC-P1 for both ways, one line, against AC-12's third check | (a) |
| SC-P4 | Tests that call `doWork()` without the harness keep no limit (2.7) | (a) A small later clean-up, or BUG-039. (b) A limit for the test task, a build change. (c) More edits here | (a) |
| **SC-P6** (A1; **ruling 200: (a)**) | **What the cure of 2.9 leaves:** if a *restore* writes the first watermark, SMS rejected before and dated above it keep their entry and are passed over after the group is widened. Seen in the model with A2 | (a) State it in CR-022 and put it into the bug record of the close. (b) Let `raiseSmsWatermark` forget as well: then the entry of a restored SMS in flight is at stake there too, and a rule of U-084 is touched | (a). It needs a chosen group, a first backup that uploads nothing, a restore, and then a widened group. With the owner's settings (no group is known to me) it is far off |
| SC-P5 | Size: 38 Gradle runs (44 since A1, 45 since A4) against the story's "18 to 20 without the re-runs". Seventeen added injections (M-H13 to M-H29), ten re-runs. Two sessions still suffice (a third since the stop, A4) | (a) As planned. (b) Without M-H13, M-H14, M-H18 to M-H21: the handed-over gaps would have guards nobody has seen fail | (a) |

**Hand-overs.**

- **The orchestrator, SC-8's two leftovers, for the bug record beside BUG-047.** (1) *Skip for MMS and calls stores -1 when the newest-date query fails:* `BW:257-260` stores what `getMostRecentTimestamp` returns; its query is the tolerant one (`Fetcher:301-312`, `performQuery`), so a failure and "nothing there" are both -1 (`MAX_SYNCED_DATE`), and so is a `moveToFirst()` that answers false although a row was announced. The next backup then takes every MMS or call. The cure for SMS stands beside it (`newestSmsDate`). (2) *An SMS with a binary date is uploaded by every backup:* SQLite sorts a BLOB above every number (`SmsProviderFaultsTest.realBinaryNewestDate_skip` shows it), so `date > ?` returns the row always; its entry is null (`SmsBackupWindow.java:83-90`), so the record never holds it (`Fetcher:287-289`), and what the upload stores comes from the other rows. Not run. **Both stand already in BUG-047, AC-7; they are not raised a second time.** `Overlap`'s comment, the third item there, is done here (E-30). **New for the record of the close:** SC-P2; rulings 200 and 201 (their facts: section 10); the cheap cure for R4 (`recordExaminedSms` can return at once when the stored text already contains the entry); and SC-P3 with the one rule that covers it and SC-P1: the run may look back if it has written the marker itself, or if a Skip's marker stands with a date not above the run's watermark: `lookBack = preferences.seedSmsBackupRecordUnlessMarked(seed) || skipCovers(watermark)` after a seeding that succeeded, `lookBack = skipCovers(watermark)` after one that failed. The first half must stay: a restore's raise during an own, successful seeding must not switch the look-back off.
- **`BackupQueryBuilder.java:172-173`:** the comment says the forward query is unchanged; since U-084 it takes the watermark as a parameter. For whoever next changes that file (BUG-047 is likely).
- **BUG-047:** the count check does not see its case (a row deleted between two pages keeps the first count). A sign that costs nothing: the seed and window queries ask for `date > ?`, so no row they return can have a NULL date. A NULL date there means that the window lacks the row. New places: `Fetcher` after the change `:88`, `:167`, `:260`, `:281`; `ShortReadTestCursor` can end a pass, but does not change rows between pages.
- **BUG-049, U-088, U-089 (`BackupWorker.kt`):** start blob `2d479c4dfea36440e6fa84eff57e4faa7d973400`; lines below `:309` move up by two, nothing else changes. **Both accept already that a backup which could not read the SMS counts as complete** (U-088, SC-8; U-089, B-5, F-10 and limit 2). A read that ends early is a further way into that state, nothing they have to detect: such a run would remove an SMS refusal mark (U-088, AC-4 (d)) and counts for U-089, also with a store that always answers short (R1). U-089's line references of F-10 move.
- **U-073:** the platform behaviour in section 1 was read in SDK 36. `ShortReadTestCursor` relies on `AbstractCursor.moveToPosition` calling `onMove` for each real move.
- **BUG-039, item 10:** all new test helpers have "Test" in their class names; the pattern `**/*Test*.*` leaves them out.
- **The owner's list, for the orchestrator to put into words** (PO-Z): "Before you restore on a phone, make a backup on it first. If you restore on a phone that has never backed up, the app takes the phone's own SMS dated up to the newest restored one for backed up, and does not send them. If that has happened: Reset while no backup runs, then back up; that sends everything on the phone once more." And: "With a contact group: SMS that were left out because of the group are backed up if you widen the group before you start the backup that sends the first SMS. After that they are not, unless you press Reset."

## 12. What Was Tried, and What Is Not Verified

**Done outside the repository, in the planner's scratch folder; no Gradle, no JUnit or Robolectric run, no device, no network:**

- `Fetcher`, `Prefs`, `Late` in the states part 1 and fixed compiled with JDK 25; `BW`, `RW` fixed, the five new test files and the four changed ones with Kotlin 2.4.21, all against the class files of the last build; the tests also against the unchanged code. No error, no warning in a new file.
- **For A1 everything was compiled again** and every state and injection run again.
- **The model:** a small program on a plain JVM that runs the test classes' own text against the real compiled `Fetcher`, `Prefs`, `BulkFetcher`, `BackupCursors`, `LateVisibleSmsCursor`, `Preferences`, with the framework's cursor classes from an Android 4.4 jar of the local cache. **Stand-ins:** the log, the content resolver and provider base class, the context; the worker (a port of its loop, of Skip and of its `catch` blocks); the restore's insert (a port); the converter ("no address, or outside the group: nothing"). It ran the start, part 1, the fixed state and 37 of the 39 injections, all on the final files; its failure texts were then given to the tool's `judge`, which found every set and text as planned. AC-7's test 20 times on each side.
- **What the model lacked (A4).** It used the same Truth, 1.4.5, but not the bytecode library ASM, which Truth's own `pom` names. Truth reads the test's class file with it to write the line `value of: …`; if the library is missing it leaves the line out without a word. So the model's texts had no such line and no padding from it. With ASM added the model prints the real text of M-H27 letter by letter. The model was then run again for the start, part 1, the fixed state, M-H27 and 13 more of the finished runs: **the failure texts of all 52 failed cases equal the real ones** in `evidence/` (apart from the exception's class name in front of five and the worker's counts in a success). *What else could be wrong for this reason:* only a text that contains `but was` or another padded key with its colon. The tool had two, both corrected; `but was : -1` of the first-run marker is proven by three real runs. Which tests fail, and in which line, does not depend on it.
- **For the cure, random histories in the model:** 30,000 phones without a watermark, one to nine SMS (sent and received, inside and outside the group, without an address, with equal dates, within minutes or over 15 hours), a limit of 1 to 4 or none, uploads that stop, one or two cut-off restores; in 20,000 the group is widened before the first upload.

| Code | Histories in which an own SMS was never uploaded | An own SMS uploaded twice | A restored SMS uploaded more than once |
|------|---|---|---|
| HEAD (standstills of item 12 included) | 7,519 | 0 | 0 |
| This plan without the cure | 4,438 | 0 | 0 |
| With "above" instead of "at or above" | 128 | 0 | 0 |
| **With the cure** | **0** | **0** | **0** |

  The generator is built to provoke the loss: the figures are no forecast. The uploads of the 10,000 histories without a group are the same with and without the cure. It covers the backup's side; a restore *beside* a backup is covered by one test, not by the histories. **The depth check's own model** (pass 2, written from the rules and not from the app's classes) adds a change between groups and a restore or a Reset beside the first upload: no SMS lost or doubled because of the cure.
- **Not in the model:** `SmsBinaryConverterTest`, `realBinaryNewestDate_skip` (both need Android's database), the first test of `Overlap` (needs the real worker), M-H12, M-H22.
- **For A2:** `Fetcher` compiled again in both states (comments only, so no run of the 39 injections was repeated; their blobs were computed anew). The two orders of rulings 200 and 201 and the one of remark 3 (section 10) were run in the model on the code at HEAD and on the planned code: the SMS are left out in both, and in the counter-case (the upload stored before the raise) they are uploaded.
- The totals of section 6 with JaCoCo's analyser 0.8.16 on the old and the new class files.
- All shell blocks and the tool, taken from this text, run in a new clone of `4b0d298e`, with a stand-in for `gradlew` that recognises the state of the sources and writes result files with the model's failure texts (those of M-H12 and M-H22 written by hand), and the last build's coverage report. Every blob, set and total as stated: 44 runs, all 43 verdicts `matches`, the injection log complete (39, 39, 39, 0), the searches for CR-022 1, 1, 5, 1 and 2; an address put into the log was found by the scan. This tests the commands, not the tests, and not the coverage at the end.

**For A4** the commands of session 3 were replayed in a new clone of `f03483b2` with the working tree's fourteen files and evidence, and the stand-in for Gradle. M-H27 got the real failure texts of `M-H27-texts.txt`: the old tool rejects them, the new one accepts them. The new tool rejects the same run when the test fails at another assertion (line 145), when it passes, and when a fourth test fails. The other runs got the texts of the corrected model: 14 runs, all `matches`; the injection log ends with 40, 40, 39 and 1.

**For A3** nothing was compiled or replayed: only text outside the edits, the files and the tool has changed, which the comparison of the blobs shows.

**Not verified:** every new test on Robolectric; the whole suite after the change; the covered lines (derived); M-H12 and M-H22 (by hand); the real converter and contacts in the group tests (the model's converter is a port; the red run is their first trial, row D3); the behaviour of a real SMS provider that dies; the state of 2.1 on a phone.

## 13. Criteria, Quality, Artifacts

| Criterion | Where |
|-----------|-------|
| AC-1 | E-8, E-14, E-15; `shortSeed_upgrade`, guard; M-H1, M-H2 |
| AC-2 | E-13, E-14; `shortSeed_skip`, `shortNewest_skip`; M-H1, M-H3; `emptyPhone_skip` with M-F4 |
| AC-3 | E-7 to E-11; `shortWindow_…`; M-H4, M-H5, M-F8, M-F9 |
| AC-4 | E-14; `seedReadError_…`; M-H6, M-H7; `lateException_window` unedited; SC-2: `windowReadError_…` |
| AC-5 | E-5; 2.1; two tests; M-H8, M-H16 |
| AC-6 | E-17, E-18; four tests and one for the cursor; M-H9, M-H10, M-H15, M-H23; 2.4 |
| **AC-14** (PO-AB) | E-35, E-36 (E-37); **red:** `groupWidened_recordedSmsBehindTheStop_uploaded`, `groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded`; **guards:** `firstRun_withoutALimit_everySmsOnce_rejectedOnesStayRecorded`, `laterUpload_recordedSmsAboveIt_notLookedAtAgain`, `cutOffRestore_restoredSmsUploadedOnceMoreAtMost`, `restoreBesideTheFirstUpload_onlyTheSmsInFlightUploadedOnceMore`; M-H25 to M-H29; 2.9 |
| AC-7, IC-2 | E-20, E-21; two tests; M-H11, M-H17; 2.2 |
| AC-8 | `SmsBinaryConverterTest`; M-H12 |
| AC-9 | E-3, E-17, E-22, E-23, E-32 to E-34; 2.5 for the added places |
| AC-10, AC-11 | I1; I4, I5 with `mutation-log.md`; section 5 |
| AC-12 | I6; as re-anchored in section 2. `Overlap`'s two tests are changed on purpose |
| AC-13 | I0, I6; section 9 |
| IC-1 | No signature changes; the compiler and the unedited callers |
| IC-3, IC-4 | 2.8; I6 |

**Requirements the plan must not break** (REQ-MODERNIZATION-020, approved): AC-1, AC-4, AC-9 to AC-11 (nothing passed over, nothing recorded without an upload) are what this story strengthens; AC-7 and AC-13 (no second copy) are why SC-P1 exists; **AC-16, AC-17, AC-21, AC-23, AC-24, the Description and the Constraints, as CR-022 has reworded them, are met by the planned code** (section 10, sentence by sentence); AC-9 and AC-11 hold for both sequences of PO-AB and not beside a restore's raise (rulings 162, 200, 201, 203); AC-18 as before, "answered" now includes "completely"; AC-20: no MMS or call query changes; AC-22 speaks of late and of backed-up SMS and is untouched: the rule for the first run is CR-022's. REQ-MODERNIZATION-015 AC-13: the count rule, I0 and I6. No requirement of `type: standard` exists. DES-MODERNIZATION-014's two constraints on this code (no change to the mail port, nothing that depends on the mail library) hold.

**Quality Attribute Coverage (ISO/IEC 25010)**

| Characteristic | Finding |
|----------------|---------|
| Functional Suitability | An incomplete answer of the phone is no longer taken for all of its SMS; a limited first backup starts |
| Performance Efficiency | One comparison for each pass. The first run without `LIMIT`: R4. The number of queries does not change |
| Compatibility | No stored key, format or signature changes; the marker's value is the same |
| Usability | Unchanged on the screen; Skip now fails visibly where it reported success with half a record |
| Reliability | The heart of the change; the price is R1 and R2, both with a line in the log |
| Security | Less than before: a provider's text no longer reaches the log or the failure reason when a seed row cannot be read during Skip. Tested |
| Maintainability | One place says what "complete" means (`failIfEndedEarly`), one closes the cursors, one writes the marker |
| Portability | Read in SDK 36; the behaviour of `AbstractCursor` is the same in the Android 4.4 classes the model used |

## 14. Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| U-085; its orchestrator notes | `sdlc/artifacts/build/sprints/sprint-025/U-085-late-visible-sms-look-back-robustness-part-3.md` | The specification |
| U-084: plan (sections 10, 10.6, tool), QA results, code review; U-082: tool, plan (parts); U-086: plan (parts), tool, code and plan review (parts); BUG-051: plan, evidence; BUG-045: plan (parts), tool; U-083: plan, section 9a | `sdlc/artifacts/build/sprints/sprint-025/` | Brief, gaps, injections, conventions, device helpers |
| U-088, U-089, BUG-049 (parts) | the same folder | Hand-overs |
| BUG-031 (items, "Where the items go", observations); BUG-047 | `sdlc/artifacts/stories/` | What closes, what is parked |
| Decision appendix: rulings 89, 91, 92, 119, 139, 149, 153, 157, 162, 175, 176, 184, 197 to 204; PO-AB; Records 89 to 95 (ruling 204 from the assignment) | `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md` | What is bound |
| CR-022, its close-out edits and both passes of its review; the three gate reports of this plan, both passes | `sdlc/artifacts/build/change-records/`; `sdlc/artifacts/build/sprints/sprint-025/U-085/` | Amendments A1 to A3 |
| The build's evidence and log up to the stop | `sdlc/artifacts/build/sprints/sprint-025/U-085/evidence/`, `implementation-log.md` | Amendment A4 |
| Truth 1.4.5 (`Fact`, `Platform`, `ActualValueInference`), read as bytecode | the Gradle cache | How a failure is printed |
| REQ-MODERNIZATION-020 (full, approved; as amended by CR-022) | `sdlc/artifacts/requirements/modernization/` | Every criterion cited |
| DES-MODERNIZATION-014, D14 (parts, approved); the other designs searched for the first run, the look-back and the marker | `sdlc/artifacts/design/modernization/` | Condition (iv) |
| CNTR-MODERNIZATION-004 (Rules 4b, 8, 9), CNTR-MODERNIZATION-007 (Rule 6), CNTR-MODERNIZATION-006 (status): all approved | `sdlc/artifacts/design/contracts/` | Who waits for whom; what an upload promises |
| `BackupItemsFetcher.java`, `BackupQueryBuilder.java`, `BulkFetcher.java`, `BackupCursors.java`, `LateVisibleSmsCursor.java`, `BackupWorker.kt`, `BackupTurn.kt`, `WorkerCancellation.kt` (full); `RestoreWorker.kt` (the insert) | `app/src/main/java/com/zegoggles/smssync/service/` | The code changed and its neighbours |
| `DataTypePreferences.java`, `SmsBackupWindow.java` (full); `Preferences.java` (parts) | `app/src/main/java/com/zegoggles/smssync/preferences/` | The record, the lock, the marker |
| `MessageConverter.java`, `MessageGenerator.java`, `HeaderGenerator.java`, `PersonLookup.java`, `DataType.java`, `ConversionResult.java` (parts) | `app/src/main/java/com/zegoggles/smssync/mail/` | Rejected rows, `[BLOB]` |
| `MainActivity.java`, `StatusPreference.java`, `fragments/MainSettings.java` (parts); `arrays.xml`, `strings.xml` | `app/src/main/` | Who can start a Skip; the limits offered |
| `LateVisibleSmsFixtures.kt`, `BackupTurnFixtures.kt`, `SmsProviderFaults.kt`, `SmsBinaryColumnFixtures.kt`, `RetryCapFixtures.kt`, `WorkerLogs.kt`, `SmsProviderFaultsTest.kt`, `SmsRecordOverlapTest.kt`, `UpgradeSeedLockTest.kt`, `LateVisibleSmsOverlapAndGuardsTest.kt` (full); `LateVisibleSmsBackupTest.kt`, `SmsBinaryColumnTest.kt`, the two integration tests (parts) | `app/src/test/java/com/zegoggles/smssync/service/` | Harness, patterns, places edited |
| `app/build.gradle` (coverage) | `app/build.gradle` | What is counted |
| `AbstractCursor`, `BulkCursorToCursorAdaptor`, `CursorWrapper`, `MergeCursor`, `SQLiteCursor`, `DatabaseUtils`, `ContentResolver` | Android SDK 36 sources | Section 1 |

## Verdict

**PASS.** Every start condition is met and every item is anchored at HEAD. Each criterion has a test whose failure was derived and then seen in a model with the real classes, or is a named guard with an injection that makes it fail; each state the developer passes through is checked by its blob. The cure the product owner asked for is sound, changes nothing in an ordinary first backup and costs at most one accepted duplicate for each restore that was cut off, or is at work when the first upload is stored, between an insert and its raise (rulings 89, 176 and 202). The approved requirement now says what is built, and the planned code meets it sentence by sentence. All three plan gates have passed (second pass, on Amendment A2). Since A4 two expected texts of the tool are right and a third session finishes the build.

## Phase Completion Report
---
story_id: "U-085"
phase: "planning"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-085/plan.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "Amendment A4 after the stop at M-H27 (row D4; a wrong expected text of the tool; ruling 204). Two expected texts corrected, the other expectations of the runs to come checked. Every source, test and injected blob is that of A3. Session 3: M-H27 again, M-H28, M-H29, ten re-runs, end gate: 14 runs, 45 in all."
---
