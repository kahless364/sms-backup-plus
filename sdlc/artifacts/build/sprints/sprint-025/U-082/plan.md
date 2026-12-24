---
artifact_type: plan
story_id: "U-082"
gate_id: "planning"
checkpoint: "planning"
verdict: "PASS"
agent: "Solution Architect"
timestamp: "2026-12-24T01:26:32Z"
iteration: 1
amendment: "A4"
base_commit: "9a455b6b"   # PLAN_HEAD of iteration 1; Amendment A2 was written at f1c0c52e, where every start blob is met; the start commit is read at I0
contracts_verified: ["CNTR-MODERNIZATION-004 v5 (approved; no change needed)"]
risks_identified: 10
---

# Implementation Plan: U-082 — A Failed SMS Query Is Not "No SMS", Skip Fails Cleanly, Every Cursor Is Closed (BUG-031, items 2, 3, 9, row I-6 of 7)

**The fix in short.** A new private method, `queryOrFail`, reports a failed query by a checked exception, so each caller must
say what a failure means. Upgrade seeding: no marker, no look-back in this run. Window query: no SMS in this run. Skip: one
warning, a failure, nothing written. The marker is looked for again under the record's lock. The second half of the
look-back moves into its own method, so that one `catch` closes both cursors. Forward rows are counted, not read, when the
record cannot hold any of them.

**SC-1 (section 9) is ruled:** ruling 132 (decision appendix, Record 37; dated note in the story) accepts the added method. The story's AC-12 wants the marker check inside
`seedSmsBackupRecord`. An existing test, which AC-11 says must pass unedited, forbids exactly that. The plan adds a method
beside it, which is what IC-1 asks for. **Ruling 173** makes one exception to "unedited", for another test (Amendment A4, E-10).

**Planning state.** Code was read with `git show HEAD:<path>` at `9a455b6b`. The working tree under `app/`, the build files
and `app/build` were not read. Nothing was run with Gradle. Line numbers are those of `9a455b6b`; tools locate places by text.
**Amended (A2) at `f1c0c52e`,** the commit that closes story U-083: `Fetcher`, `Prefs`, `Builder` and `Window` are unchanged there, so their line numbers still hold; those of `BW` moved (table in section 1). `app/build` was read for class files and the last coverage report only.

Short names: `Fetcher` = `service/BackupItemsFetcher.java`, `Prefs` = `preferences/DataTypePreferences.java`, `BW` =
`service/BackupWorker.kt`, `Builder` = `service/BackupQueryBuilder.java`, `Window` = `preferences/SmsBackupWindow.java`, all
under `app/src/main/java/com/zegoggles/smssync/`.

## Amendment A4 (2026-12-24, after the first session stopped at I3, row D7; ruling 173)

**What happened.** I0 to I2 ran as planned; L6 and L7 are answered with yes. At I3 the edits and all 18 new tests were right, and one existing test failed: `BackupWorkerIntegrationTest#doWork_skipTag_executesSkipWithoutConnectingToImap`. It runs Skip without any `sms` provider, so the newest-date query gives no cursor. AC-2 makes that a failure on purpose; AC-11 wants the test to pass unedited.
**Ruling 173:** AC-11 is read with one exception. In this one test the set-up is corrected, so that its stated premise, an empty provider, is true. No assertion, no other existing test and no production line changes.
**The plan's own mistake:** L5 says that a missing provider gives no cursor, but the plan did not look for existing tests that run Skip without one, although the class stood in `REG`. The simulation of iteration 1 did not run that class (S6).

| # | Point | Change, and where |
|---|-------|-------------------|
| 1 | The edit | E-10 (3.1), part 3 of the tool: one line in the test and a true comment; numstat `4 1` |
| 2 | Other existing tests | None by reading (5.3). I3 now proves it: the whole unit-test suite runs on the fix **before** the pristine copies are taken (I3; D7) |
| 3 | `judge GREEN` said "matches" for a failed run | The tool looks at every class that ran and says so in a line of its own; a failure in another class ends in `DOES NOT MATCH`. `judge` also compares Gradle's exit code and ends with `judged: OK` or `judged: NOT OK`. New run name `SUITE` with the totals 995 and 2. **The other modes:** RED and PART1 judged only this story's classes too, but only those ran. The injection script was not blind: it wants exit 1, and in U-070's runs an existing test that fails unexpectedly was, and is, `not conclusive`, a stop by D10. 3.3; 4.0 |
| 4 | "No existing test is edited" | One modified file beside three added: I7 step 3; section 10; section 6 (AC-8, AC-11); constraints |
| 5 | The next session | I3, "Continue here"; 10.1: three sessions |
| 6 | The log, the evidence | 10.3; commit list; C2 in 10a |
| 7 | For the owner | 10.4 |
| 8 | Two notes of the developer | The tools: I0 step 2 means the script given there; writing the same text with another tool is as good, because the blob decides. L5's connection to this test: L15 |

**Changed blobs:** T-1 (`88155ccc…`); new: `BackupWorkerIntegrationTest.kt` from `104a39b8…` to `2572525b…`. **Unchanged:** both production end blobs, F-1 to F-3, T-2, E-1 to E-9, all 22 injections with their sets.
**Counts:** 18 new tests, 13 injections, 9 re-runs and 995 tests at the end, as before; ten edits; **28 Gradle runs** (4 made; 1 in session 2; 23 in session 3).

## Amendment A3 (2026-12-24, after the plan review's second pass; ruling 172; before the build)

Plan review of Amendment A2: PASS (iteration 2; no blocker, 3 "should", 4 "could", 5 observations). Ruling 172 accepts SC-6. The changes are worked into the sections; the text there governs.
(Counts, T-1's blob and the number of sessions in Amendments A1 to A3 are those of their time.)

**Changed blobs:** F-3 (`f2307dc2…`) and T-1 (`a988b0da…`, in which only F-3's blob differs). **Unchanged:** T-2, E-1 to E-9, F-1, F-2, both production end blobs, all 22 injections with their blobs and expected sets, and every count: 18 tests (16 red), 13 injections, 9 re-runs, 27 Gradle runs, 995 at the end.

| Finding | Taken? | Change, and where |
|---------|--------|-------------------|
| S-1: the second writer's arrival is not verified | Taken | **The record's lock is a monitor:** `DataTypePreferences` holds it only through `synchronized (SMS_RECORD_LOCK)`, on a static object, and uses nothing from `java.util.concurrent`. A thread kept out by it is therefore `BLOCKED`. F-3 now reads the thread's state every 10 ms, for 10 s at most: ended gives "has written", `BLOCKED` at 50 looks in a row gives "waits", otherwise "has not arrived", and the test fails. 50 in a row, because a thread can be `BLOCKED` for a moment on another monitor, for example a class loader's; a single look would take that for the record's lock. 3.2; 2.2; R10; D7; S34, S35 |
| S-2: C6 is worded wider than its probe | Taken | The claim says what is observed; M-F13 alone is named as the failure that shows the lock; that the write is under the same hold is read, and the code review has to read the method (O-4). 10a, table, "Not claimed" and skeleton |
| S-3: ruling 172 is not in the text | Taken, the plan's part | Section 9 (heading, SC-6, SC-7), Verdict. The story file is the orchestrator's |
| C-1: a lost work folder before I4 | Taken | 10.1: `$WORK/pristine` is made again too |
| C-2: no name for the repeat of a gate | Taken | D11: `gate <name>-r2`, evidence under the same name |
| C-3: AC-7 has no entry | Taken | 10a: claim C7, with its place in the skeleton |
| C-4: AC-1's last sentence | Taken | 10a, C1 and skeleton |
| O-1: two older classes that run backups are not in `REG` | **Declined** | AC-11 does not name them, they are unchanged in what they test here, and the gate at I7 runs them. (`REG` is used at I3 only; the injection runs never use it) |
| O-2, O-3, O-5 | Nothing to do here | O-3 (U-084's `REG`) is the orchestrator's; it stands in 10.2 |

## Amendment A2 (2026-12-24, before the build, after stories U-071 to U-083)

(Where this section differs from Amendment A3 or the sections, those govern: the blob of T-1, the wording of the lock claim, "SC-6 to be ruled".)

Written at `f1c0c52e`. Seven stories were built and closed after iteration 1 (U-071, U-072, U-076, U-077, U-078, U-081, U-083). **None of them made a production edit or a test of this plan wrong:** the two start blobs are met, every anchor stands as often as the tool
expects, and the nine edits give the same end blobs. Changes are worked into the sections; the text there governs.
**Unchanged, byte for byte:** E-1 to E-9, F-1, F-2, the end blobs of `Fetcher` and `Prefs`, the 21 injections of iteration 1. **Added:** one test (F-3) and one injection (M-F13), for a claim that had no probe (point 5). **Changed:** T-1 and T-2.
Counts now: **18 tests (16 red, 2 guards), 13 injections, 9 re-runs, 27 Gradle runs, 995 tests at the end (977 + 18).**

| # | Point | Change | Place |
|---|-------|--------|-------|
| 1 | Start state | `START` must descend from `f1c0c52e`; nine stories are read as `done` from the commit, not from the working tree; `C0` 977. L1 holds, `Builder` included. The 14 classes of `REG` all exist under their names and still have 114 tests. Added to `REG`: `AutoBackupOffRunTest` and `BackupWorkerRetryCapTest`, which run whole backups and Skip through the changed fetch. The other new classes do not reach it, or start no backup of their own; the end gate runs them | I0; L1, L2, L11; 4.0; I3; D1 |
| 2 | Toolchain | Nothing in the tests depends on an older behaviour: F-1 to F-3 compile against the present libraries, and Truth 1.4.4 and 1.4.5 print the same words for every kind of assertion used here. **Neither the old nor the new tool judges a failure by its class name** (ruling 168); the new one prints the type for the reader. JaCoCo's report is read by the two older scripts without a change | L13; 5.1, "Toolchain"; section 11, S22, S23 |
| 3a | No refresh; a refusal ends the session (rulings 136, 138) | `ref` after every run, also inside the injection script. **Row D12 was incomplete:** it named only the harmless download | 4.0; T-2; D12 |
| 3b | Work folder (ruling 133) | Named by the orchestrator's brief. "Made by session 1" is gone | 4.0; I0; I5; D16 |
| 3c | The framework's hooks | Every `git status` of the plan names paths under `app` or the build files, so none trips on them (each checked). The status lines at I0 come from `HEAD` | 4.0; I0; D15 |
| 3d | Verdicts | The old script knew only "matches" and "STOP". It checked reasons in the red run only and counted a skipped test as a failure. Now: `detected`, `survived`, `not conclusive`; a reason for every expected failure of this story, and for U-070's nine sets the leading words U-070 recorded; a skipped test is a disturbance. The one allowed repeat is an entry of its own (`r2`) | T-1, T-2; I5, I6; D10, D10a, D11 |
| 3e | Coverage | `preferences` reads 449 or 444 of 547 at the start and is expected at 451 or 446 of 549 at the end. The story's own effect is read from the class `DataTypePreferences`, which does not flicker | L12; I0 step 4; I7 step 2; D5 |
| 3f | The APK | No step compares APK hashes. No device step: AC-15 says so | 4.0 |
| 4 | The two sessions | Log begun at I0, "Hand-over" kept up to date, a table of what the second session runs first, `u82 next` for the next injection, `u82 text red` for a stop after I1 | I0 step 5; I4, I5; section 10 |
| 5 | Runtime claims | Listed with their probes in the new section 10a. **One had neither a probe nor a true reason:** that no other backup can write between the second look for the marker and the seeding's write. Leaving the lock out would have passed all 17 tests, and a probe is possible. Planned: F-3 with M-F13 | 10a; 2.2; F-3; 5.1; SC-6 |
| 6 | Hand-overs from closed stories | U-079: its two (item 10; a converter test) go to U-084 and U-085, not here. U-081: "Edits no worker. The five `BackupWorker.kt` texts it relies on are still there". U-083: "no file shared". BUG-031: items 10 to 12 are not this story's. BUG-036, BUG-040: none. BUG-035 item 2 (the cursors of the second fetch) "with or after story U-082": stays out, 2.3 | here |
| 7 | What follows | The end blobs are unchanged, so **U-084's expectation (`10f5afba…`, `59575cd3…`) stands.** H-1 and H-2: every phrase they cite is still there, and neither note is there yet; U-077's edit of DES-MODERNIZATION-014 touched other lines | Section 10 |
| 8 | Found on re-reading: item 11 of BUG-031, C-1 and C-5 are carried by **story U-085** since ruling 139, not by U-084 | Corrected wherever the plan named U-084 for them; Amendment A1 below keeps its words | 2.1, 2.3, 2.5, R9 |
| 8 | Found: lines of `BW` moved; the present floors and figures | Table below L13; L12 | Section 1 |
| 8 | Found: gates used a coverage report that an earlier run could have left | `gate` deletes the old report first | 4.0 |

(Amendment A1 follows as it was written: its counts, its "`resume`" text and its "handed to U-084" are those of its time.)

## Amendment A1 (after the plan gates)

Gates on iteration 1: plan-review PASS (nine observations), contract-verification PASS (four), expert-depth-check PASS (three "should", five
"could"). Written at `52fbf53d`; `git diff --stat 9a455b6b 52fbf53d -- app` is empty. The changes are worked into the sections, whose text governs.
**No embedded file changed:** E-1 to E-9, F-1, F-2, T-1 and T-2 keep their text and their blobs, and so do all 21 injections. Counts are as before:
17 tests, 12 injections, 9 re-runs, 26 Gradle runs, two sessions.

| Finding | Change, and where |
|---------|-------------------|
| Plan-review O-1; one work folder for both sessions | I5, "Resume check": a function `resume` that makes the folders, writes `pristine.sha256` from the log and the copies from the proven tree. 4.0: `WORK` is one folder, made by session 1. I4 writes the sha256 lines into the log by command. A lost folder: I5 |
| Plan-review O-2 (kill between the two writes of `apply 1`) | D9 names it. No tool change: nothing passes in that state, as the report says |
| Plan-review O-3 (the entry's own success is not checked) | **Script not changed:** in that case the files are restored and the script stops, only its message is wrong; a change would give T-2 a new blob for that. `resume` checks that the log can be written before the first injection; D10 explains the message |
| Plan-review O-4 (what moves for U-084) | 2.5 |
| Plan-review O-5 (provider dies after answering) | With depth S-1 |
| Plan-review O-6 (the reason of a failure in an injection run) | I5: the developer reads the `FAIL` lines; D10. Not put into T-1: its reason check is for the red run, and Truth's wording may change |
| Plan-review O-7 (no test for the seed cursor on a failing read) | "Not verified" 7. No test: the `finally` is unchanged and AC-6 does not name this cursor |
| Plan-review O-8, O-9 | I7 step 1: approved repeats count too; I5: the same path list as I7 |
| Contract O-1, H-1, H-2 | Section 10: the third command of AC-12; when H-1 and H-2 may be applied |
| Contract O-2, O-3 (U-084's item list; Record 37) | For the orchestrator. Record 37 is there now |
| Contract O-4: SC-1 is ruled | Introduction, I0 step 1, D1, section 9, verdict |
| Depth S-1, the silent short read | 2.1 "A short read", R9, "Not verified" 8, reliability row. **Not fixed here:** the story defines a failed query as null, `SQLiteException` or `NullPointerException`, and no criterion asks for more. Handed to U-084 as item 11 of BUG-031 |
| Depth S-2, what a failed seeding can lose | R3 replaced; new row in 2.4 |
| Depth S-3, "Done" after a failed window query | R1, usability row; handed to BUG-032, item 4 |
| Depth C-1 (`SQLiteException` while seed rows are read) | **Declined here, handed to U-084 with S-1.** Checked against the criteria: AC-5 is about the newest date ("throws `SQLiteException` from `getLong(0)`") and is met. AC-6 asks that an exception "leaves the method and both cursors are closed", for the window and forward rows. AC-1 and AC-2 speak of a query that fails, as defined. A cell of a seed row that throws `SQLiteException` is already read as `[BLOB]` (U-079), so only a failing *move* is left. It ends the run or Skip with nothing written. A test for it needs a cursor whose move throws, which the fixture's comment lists as not modelled. U-084 changes these loops for S-1 anyway |
| Depth C-2, a table of failure kinds | 2.1 |
| Depth C-3, C-4 | 2.3 |
| Depth C-5 (look for the marker again after a failed seeding) | **Declined here, noted for U-084** (2.5). It needs a failed query and an overlapping backup in the same moment, no criterion asks for it, and it would be a line without a test. What remains without it: that one run raises the watermark without looking back although a record exists |
| Depth, section 5: a successful seed followed by a later failure | One sentence in 2.1, "A partly processed run" |

## 0. Binding Inputs

- Story `sdlc/artifacts/build/sprints/sprint-025/U-082-late-visible-sms-look-back-robustness.md` (15 criteria, 2 integration criteria).
- BUG-031 items 2, 3, 7 (I-6), 9 and rulings 89 to 92, 119 (Q-2: Skip fails cleanly on a binary date).
- Conduct: rulings 18, 73, 81, 96, 100, 104, 116, 118 and 122 (lock-file rule, standing), 120 and 121 (coverage); since Amendment A2 also 133 (work folder), 136 and 138 (no refresh, a refusal ends the session), 139 (what story U-085 carries), 168 (Truth's nested failure class).
- The framework's checklist for runtime claims, version 1.9.0 of the plugin (section 10a).
- REQ-MODERNIZATION-020 (AC-1, 7, 13, 16 to 18, 20), REQ-MODERNIZATION-015 AC-13 with CR-016.

## 1. Assumption Ledger

| # | Statement | How it is known |
|---|-----------|-----------------|
| L1 | Start blobs: `Fetcher` `6af6f455…`, `Prefs` `38de9961…`; both unchanged since `b39a3970` | `git rev-parse`; `git diff --name-only b39a3970 HEAD --` on these two and `Builder` prints nothing. Read again at `f1c0c52e` (A2) |
| L2 | **No earlier story changed `Fetcher`, `Prefs`, `Builder` or `Window`.** U-071, U-072, U-074, U-076 to U-079, U-081 and U-083 are `done` at `f1c0c52e` | `git diff --stat 9a455b6b HEAD -- app`; the front matter in the commit; I0 is the judge |
| L3 | This plan edits **no line of `BW`**. It relies on five of its lines (the Skip call, the newest-date call, the two failure mappings, the broad catch). U-081 changed the start check and the two `Result.retry()` places, U-083 added a check after `inferBackupType()` for `INCOMING` and `REGULAR` only (`BW:133` now); none of the five lines changed | read at `f1c0c52e`; each counted once by the tool |
| L4 | The tests run as `MANUAL` or `SKIP`, so U-083's check never applies. `LateSmsHarness.backup` does not set the run attempt; `TestListenableWorkerBuilder` starts at **1**, not 0. No new test depends on it: there is no retry in any of them | read; U-075 Amendment A1 |
| L5 | `ContentResolver.query` returns null when no provider is found and for every `RemoteException`, `DeadObjectException` included; it calls `getCount()` before returning, so a failing database throws there | SDK 36 source |
| L6 | `CursorWindow.getLong` is documented to throw `SQLiteException` for a BLOB. That Robolectric's native SQLite does so is **proved by `realBinaryNewestDate_skip`**, not before. `MatrixCursor.getLong` instead parses the value's text (a byte array gives `NumberFormatException`), and U-079's `UnreadableCellCursor` returns the stored number, as its comment says **Answered at I1: it throws** | SDK 36 source; test |
| L7 | A binary date sorts above every number | U-079 S17 (desktop SQLite); proved by the same test at I1: **yes** |
| L8 | `AbstractCursor.moveToPosition` is final and calls `onMove` once per real move; a move to the current position, before the first or behind the last row does not call it (story P-1) | SDK 36 source |
| L9 | U-079's `MmsWithAddressAndText` converts a whole MMS and can be used unedited (story P-2) | its tests are green at HEAD |
| L10 | `MainViewModel.kt:249` (unchanged) maps `WorkInfo.State.FAILED` to an error state, so a failed Skip shows as a failure, without its reason | read; contract, "Known gap" |
| L11 | Test count: **977** at `f1c0c52e`, 2 skipped in the last gate (881 at `9a455b6b`). Recorded at I0 as `C0`, `T0` | `git grep`; U-083, `qa-results.md` |
| L12 | Floors: `service` 0.70, `preferences` 0.65. At U-083's end: `service` 1216/1384 (it also counts test helpers), `preferences` 449/547. The latter reads 449 or 444: five lines of `CredentialMigrationGate` come and go (BUG-039, item 3; 444 is derived, not seen). In that report `BackupItemsFetcher` has 89 lines, 3 missed, and `DataTypePreferences` 109, 13 missed. **After the change JaCoCo counts 110 and 111,** and 2 for the new exception class: 549 lines in `preferences` | `app/build.gradle`; the report of 2026-12-23; JaCoCo 0.8.16's own analysis of both files compiled in the scratch folder, which gives 89 and 109 for the start texts |
| L13 | Toolchain at the start: Gradle 9.9.2, Android Gradle Plugin 9.5.2, Kotlin 2.4.21, compileSdk 37, Robolectric 4.18.1 (tests at SDK 29), Mockito 5.24.0, Truth 1.4.5, JaCoCo 0.8.16, WorkManager 2.9.1 | the build files at `f1c0c52e` |
| L14 | Gradle's result files put the exception's class in front of the message (`com.google.common.truth.Platform$ComparisonFailureWithFacts: …` for a failed comparison under Truth 1.4.5). The tool looks for words inside the message and cuts a class name in front of it, nested or not | U-083's evidence `I1-red.txt`; section 11, S22 |
| L15 | **An absent provider and a phone without SMS looked the same until this story; now they differ.** `BackupWorkerIntegrationTest` registers no `sms` provider, so by L5 its queries give no cursor (Robolectric does the same). For Skip that is now a failure; for a run without a watermark (`doWork_noData_returnsSuccess`) it is still "nothing found". **For U-084, U-085 and U-086: a test that runs Skip, or a backup above a stored watermark, must register an `sms` provider** (`registerProvider(context, "sms", ProviderDouble(DataType.SMS))`, or `LateSmsHarness`, which does it) | seen at I3 on 2026-12-24, `I3-regression-failure.txt`; read |

**Lines of `BW` this plan cites** (`9a455b6b` → `f1c0c52e`; the texts are the same but for the retries, which U-081 replaced by its helper):

| Place | Then | Now |
|-------|------|-----|
| A mail failure is retried | `:171`, `:287` | `:167`, `:283` |
| The broad catch of `doWork` | `:172` | `:168` |
| `missing_permission`, Skip and backup | `:223`, `:288` | `:219`, `:284` |
| The fetch; the cursors closed in `finally` | `:263`; `:292` | `:259`; `:288` |
| The second fetch after a token refresh | `:478` | `:474` |

## 2. Design

### 2.1 Every SMS query of the look-back, the seeding and Skip

"Fails" is the story's term: null, `SQLiteException` or `NullPointerException`.

| Query, place at HEAD | A failure today | Harm today | After the fix |
|----------------------|-----------------|------------|---------------|
| Upgrade seed: `queryEntries(queryBuilder.buildSmsSeedQuery(watermark))` (`:77`) | an empty set; the marker is written | the SMS of the last six hours are uploaded again | one WARN; no marker; empty window; the forward query runs; **success**. The next run seeds |
| Window: `performQuery(queryBuilder.buildSmsWindowQuery(group, watermark))` (`:85`) | an empty cursor | **loss:** newer SMS raise the watermark; a late one leaves the window | one WARN; no SMS; MMS and calls go on; **success**; watermark and record untouched |
| Skip, newest date: `getMostRecentTimestamp(DataType.SMS)` (`:151`) | -1 is stored | the next backup uploads **every** SMS | the Skip warning; `IllegalStateException`; **failure**; nothing written |
| Skip, seed: `queryEntries(queryBuilder.buildSmsSeedQuery(newest))` (`:153`) | the watermark is set, nothing recorded | skipped SMS are uploaded | as above |
| Forward (`:57`, `:96`), MMS, call log (`:57`, `:190`) | "nothing found"; "error querying DB" for an exception | none for a backup | unchanged, same log line |

**The danger to exclude is real at HEAD** in the second and third row: `failedWindow_…` and `failedNewest_…` show it.

**Other exceptions.** `SecurityException` (a permission revoked during the run) already leaves the fetch and ends as
`missing_permission` (`BW:223`, `:288`). `IllegalStateException` and the rest reach the broad catch (`BW:172`) and end as a
failure. Both happen before anything is written, for the backup and for Skip, where the write is the last step. Unchanged.

**No retry.** Today only mail failures are retried (`BW:171`, `:287`); the contract's Error Handling gives a failure that is not
retried as `Result.failure()`, and U-081 puts a cap on the retries there are. A failed window query is not a failed run: MMS and calls were backed up, and the next trigger catches up. A failed
Skip was asked for on the screen and is pressed again. So U-081's helper is not involved.

**Every kind of failure.** The rule: what the old code took for "empty" is caught; everything else already stopped the run and still does. Nothing that
throws can store a wrong fact, because Skip writes last and the watermark is written only after an upload.

| Kind | At the query | Later, while rows are read |
|------|--------------|-----------------------------|
| null: no such provider, or any `RemoteException` | **Caught** | A dead provider gives no error at all: "A short read" |
| `DeadObjectException` | The platform asks once more, then answers null: **caught**. Wrapped in a `RuntimeException` by a provider: let through, the run fails | The same |
| `SQLiteException` (disk, corrupt or locked database) | **Caught.** The platform counts the rows inside `query`, so most such errors appear here | Newest date: **caught** (item 9). A cell in the look-back: read as `[BLOB]` (U-079). A failing move: let through; nothing is written; both cursors are closed. In Skip without its warning, and the provider's own text reaches the log, as today: for U-085 (C-1) |
| `NullPointerException` | **Caught**, as before this story | Let through |
| `SecurityException` (permission revoked) | Let through on purpose: `missing_permission` tells the user what to do; "failed, try again" would hide it | The same |
| `IllegalArgumentException` (a provider rejects a column or selection) | Let through: an error that repeating does not cure must not look like a passing one. The run fails, MMS and calls included, as today | The same |
| `OperationCanceledException` | Cannot come from the app, which passes no cancellation signal. From a provider: let through, the run fails | The same |
| `IllegalStateException` (a row does not fit the cursor's window) | - | Let through; both cursors are closed (AC-6) |

The window query reads the same columns as the forward query, so a provider that rejects a column has always stopped SMS backup.

**A short read: not cured here.** If the provider dies while rows are being read, or gives no further page, the platform's cursor does not throw.
`BulkCursorToCursorAdaptor.onMove` returns false, and `moveToNext` answers as at the end of the rows (read, SDK 36). The seed loop then stores
an incomplete record, so the missing SMS are uploaded again. The window loops do not see a late SMS, and newer ones raise the watermark past it: the loss of AC-3 by
another door. `newestSmsDate` would store -1; that is practically excluded, because a database cursor arrives with its first page (recalled).
- *What helps already:* a provider that is dead **at the query** is caught. The forward rows are safe: they are uploaded in date order, so what is not
  read stays above the watermark.
- *What does not help:* `queryOrFail` cannot see it, and nothing compares the number of rows read with the number announced.
- *What would:* that comparison. On the app's side `getCount()` of a provider's cursor returns the number sent along with the cursor; it neither fills a
  window nor fails unless the cursor is closed (read). The filling happens in the provider, inside `query`. A `SQLiteCursor` used directly does fill on its
  first `getCount()` and can throw there.
- *How likely:* it needs more rows than one cursor window holds, and a death between two pages. Android normally ends the app too when such a provider
  dies (a comment in `ContentResolver.query`; not observed).

It is item 11 of BUG-031, carried by story U-085 (ruling 139).

**A partly processed run.** The fetch ends before the first upload (`BW:263`), so no item of the run is uploaded when an SMS
query fails. What earlier runs recorded stays; so does a successful seeding of the same run, which is true whatever
fails after it. The second fetch after a token refresh (`BW:478`) takes the same path.

**Item 9.** The newest date is read inside the same method; `SQLiteException` from `getLong` counts as a failed query. The
seed rows need nothing new: their reader (U-079) gives no entry for a binary date. A row of the *seed* query that cannot be
read for another reason (for example `IllegalStateException`) fails Skip without a change, but without the Skip warning;
the story asks for no more.

**What is logged.** One WARN per failure, with the query's name and the exception's class: `BackupItemsFetcher: Skip not
done, nothing is changed, the seed query failed (SQLiteException)`. The exception thrown out of Skip has no cause on purpose:
the worker logs it with its stack and puts its message into the result, and a provider's message may quote a row.

**Upgrade with a failed seeding, precisely.** The window is empty, not skipped: the forward rows are still compared with the
record, so a row a restore has just inserted above the watermark is not uploaded (REQ-020 AC-16). The guard
`failedSeed_upgrade_restoredSmsAboveTheWatermark_notUploaded` pins this; injection M-F12 is the simpler form that breaks it.

### 2.2 The marker under the lock (item 2 d)

`seedSmsBackupRecordUnlessMarked(entries)` in `Prefs` holds `SMS_RECORD_LOCK`, looks for the marker, and only without one
calls the unchanged `seedSmsBackupRecord` (Java locks can be taken again by the same thread). If an overlapping backup has
written the marker, nothing is written, and the run goes on with that backup's record.

**Why not inside `seedSmsBackupRecord`, as the story words it.** `LateVisibleSmsOverlapAndGuardsTest.kt:215` calls that
method while another thread's first append has already written the marker, and expects every entry to be kept (`:227`).
BUG-031 asked to check this ("Not verified", 2). Run on the real `Prefs` with stand-in Android classes: 0 of 600 entries lost
with the new method beside it; **150 of 600 lost** with the check inside, in three runs out of three.

**The look and the write are one step** (Amendment A2). `overlappingUpgradeSeeding_lateSmsUploaded` runs both backups on one thread, so it shows the look and not the lock: with `synchronized` taken away from the new method all 17 tests of iteration 1 would pass. F-3 closes that gap. A second thread starts its own write at the moment
of the second look. The lock is a `synchronized` monitor, so a writer that is kept out shows the state `BLOCKED`, and the test asks for that state (Amendment A3). Without the lock the writer ends, and the first backup would then act on an answer that is no longer true (M-F13).

### 2.3 Every cursor

| Cursor | Opened (HEAD) | Closed today | After the fix |
|--------|---------------|--------------|---------------|
| Seed (upgrade, Skip) | `:163` | `finally`, `:170` | the same `finally`, in `entriesOf` |
| Newest date | `:190` | `finally`, `:198` | Skip's own reader has the same `finally`; the old one is unchanged |
| Window | `:85` | normal path without late rows `:133`; with late rows by the worker's `finally` (`BW:292`) through the merged cursor; exception only up to `:102` | exception anywhere until the rows are handed over |
| Forward | `:96` | by the worker; **on an exception: never** | the same `catch` closes it |

- *Early return* (window failed): nothing is open. *No forward query* (limit used up): nothing to close.
- *Cancellation* (U-074): the fetch does not suspend, so no cancellation can arise in it. Later the worker's `finally` runs.
- The `catch` is for `RuntimeException`; an `Error` ends the process.
- *Why by hand:* `try`-with-resources (the code level is Java 17) would fit the seed and newest-date cursors, where `finally` is kept as in the existing code; it
  does not fit the window and forward cursors, which must stay open on success because the worker closes them.
- Not here: cursors of `BulkFetcher` when a later type throws, and the second fetch after a token refresh (BUG-035, item 2, which that bug places "with or after story U-082"; `BW` is outside this story by AC-12).

**The unneeded read** is `for (int i = 0; forward.moveToPosition(i); i++)` (`:125`). With no entry above the watermark its
body never reads a row, but on a phone each move can fetch a page of the backlog from the provider. The new condition counts
to `getCount()`, which `:132` already asks for. The rows, their order and the limit stay. The plan measures moves (0 for 10
and for 100 rows, was 10 and 100), **not time**. Two side effects, both harmless: `getCount()` is asked once per row, but only returns a stored number; and a
forward row that cannot be loaded now fails when the upload reaches it, after the rows before it are uploaded and recorded, and no longer in the fetch.

### 2.4 Alternatives not chosen

| Alternative | Why not |
|-------------|---------|
| A nullable result instead of an exception | Loses the exception's class for the log, and a forgotten null check brings the defect back |
| Fail the whole run on a failed window query | MMS and calls would stop too; ruling 92 (Q-2) says "takes no SMS" |
| Retry | See 2.1 |
| Give `getMostRecentTimestamp` a failure | IC-1 and `BackupItemsFetcherTest` freeze -1; Skip for MMS and calls is outside this story |
| A second newest-date query that ignores binary dates | Ruled out (story, item 9) |
| Edit the lock test | AC-11 |
| Take no SMS after a failed seeding, as after a failed window query | It would lose less (R3): the watermark would stay, and the forward query of the next run would still find an SMS dated above it. But AC-1 asks for the SMS above the watermark, and a seeding that fails on every run would stop SMS backup altogether. Before U-070 such an SMS was lost too |
| Look for the marker again after a failed seeding | Amendment A1, C-5 |
| Indent the whole second half into the `try` | About 35 changed lines, and U-084 edits them next. The extracted method keeps every line of it |

### 2.5 What stays for story U-084, and what it will find

| U-084's item | Place | Touched here? |
|--------------|-------|---------------|
| The restore's raise outside the lock | `RestoreWorker.kt`, the raise after the insert | No |
| Forward query reads the watermark again | `Builder:113`, `Fetcher:96-97` | No; both lines unchanged |
| Rows compared with both reads of the record; the per-run limit (items 8, 10) | `Fetcher:83`, `:106`, `:110`, `:126` | `:83`, `:110`, `:126` unchanged. **`:106` moves into the `try`** (four more spaces) and its result is passed to `selectRows`, so U-084 can pass the union of both reads there |
| Comments `Fetcher:51-55`, `:66-68`; log line and comments in `BW`, `K9MailTransport`, `MessageConverter` | - | No |

U-084 must anchor on the text after this story; its start conditions say so. Its P-5 (`forwardRowsNotRead`) holds as long as
the count of entries above the watermark is taken from the set the rows are compared with.

Also for U-084:
- The comment above the second read is indented with it. The filtering and the "late SMS" log line now stand in the static method `selectRows`, which gets the
  record as a parameter. U-084's line numbers shift.
- **For story U-085, not U-084** (ruling 139, made after Amendment A1): item 11 of BUG-031 (the short read), C-1 (a `SQLiteException` from a move over the seed rows, treated as a failed
  query) and C-5 (after a failed seeding, use the record of a backup that has seeded meanwhile). U-084's own table and U-085's story say the same.

## 2a. Patterns, Anti-Patterns and Sources

Books recalled, not opened; SDK sources read.

- **Special Case / Null Object** (Fowler, *Patterns of Enterprise Application Architecture*; recalled). `performQuery` returns
  an empty cursor for a failure. Right where both cases mean the same; the defect came from reusing it where the answer is
  stored. It stays for the first kind only.
- **Fail fast; checked exceptions for recoverable conditions** (Bloch, *Effective Java*, items 70 and 73; recalled). The
  exception is private, translated at the boundary, and names the query.
- **Double-checked test under a lock** (Goetz, *Java Concurrency in Practice*, "check-then-act"; recalled). The upgrade path
  was check, query, act without a lock; the query must stay outside it, so the check is repeated inside.
- **Execute-around / resource owner** (recalled). One frame owns both cursors until they are handed over.
- **Decorator and Saboteur** (Meszaros, *xUnit Test Patterns*; recalled): `SmsProviderFaults`. F-3 is a decorator over the preferences that opens the critical moment on purpose instead of hoping for it with many repetitions.
- *Anti-patterns avoided:* error hiding (a catch that returns a plausible value); duplicated knowledge (the set of
  "failures" is decided in `queryOrFail` only, and `performQuery` calls it); a message copied from a foreign exception.
- Sources read: `AbstractCursor`, `MatrixCursor`, `MergeCursor`, `CursorWindow`, `ContentResolver` of SDK 36.

## 3. Exact Changes

Each old text occurs exactly once. The tool of section 3.3 reads the edits from this file and applies them; it refuses if a
text does not occur exactly once, keeps the file's line endings and compares the result's blob.

| State (mode of `u82 text`) | `Fetcher` | `Prefs` | `SkipTest` | numstat against the start |
|-------|-----------|---------|------------|---------------------------|
| `start`, `red` | `6af6f4551e551b23bc056a08afef53e694a4900d` | `38de99619791a23222c6db1b26f6e49a6a8ae2bb` | `104a39b8e750fcf60e85c371996d24356866a472` | - |
| `part1` | `d19d7acdd977dfb364ad376166926cca0d616fbd` | `59575cd3494a4d7ad258f5808a8bdb47a1132068` | as above | - |
| `fixed`, after part 2: **the state of the tree when session 1 stopped** | `10f5afbab75dddf79ad682bba122b7d337624ba4` | `59575cd3494a4d7ad258f5808a8bdb47a1132068` | as above | `96 24` and `14 0` |
| `end`, after part 3 | `10f5afbab75dddf79ad682bba122b7d337624ba4` | `59575cd3494a4d7ad258f5808a8bdb47a1132068` | `2572525b3fc857d792a8cf8c6d1ad3a8042e4fd5` | `96 24`, `14 0` and `4 1` |

`SkipTest` = `app/src/test/java/com/zegoggles/smssync/service/BackupWorkerIntegrationTest.kt`, the one existing test file that is edited (ruling 173).

### 3.1 Edits

#### E-1 Fetcher part 1 (item 2 a, d, c: the seeding and the window query)

old:
```java
            final Set<String> seed = queryEntries(queryBuilder.buildSmsSeedQuery(watermark));
            preferences.seedSmsBackupRecord(seed);
            Log.i(TAG, String.format(Locale.ENGLISH,
                    "BackupItemsFetcher: look-back seeded %d SMS already on the phone (upgrade)", seed.size()));
        }
        // First read: only to size the forward query's LIMIT.
        final Set<String> before = preferences.getSmsBackupRecord();

        final Cursor window = performQuery(queryBuilder.buildSmsWindowQuery(group, watermark));
```
new:
```java
            try {
                final Set<String> seed = entriesOf(queryOrFail(queryBuilder.buildSmsSeedQuery(watermark), "seed query"));
                // U-082: false when an overlapping backup has seeded in the meantime; its record is used.
                if (preferences.seedSmsBackupRecordUnlessMarked(seed)) {
                    Log.i(TAG, String.format(Locale.ENGLISH,
                            "BackupItemsFetcher: look-back seeded %d SMS already on the phone (upgrade)", seed.size()));
                }
            } catch (QueryFailedException e) {
                // U-082: a failed query is not "no SMS". No marker is written and this run does not
                // look back; the next run seeds. Rows a restore recorded are still filtered below.
                Log.w(TAG, "BackupItemsFetcher: this backup does not look back, " + e.getMessage());
                lookBack = false;
            }
        }
        // First read: only to size the forward query's LIMIT.
        final Set<String> before = preferences.getSmsBackupRecord();

        final Cursor window;
        try {
            window = lookBack ? queryOrFail(queryBuilder.buildSmsWindowQuery(group, watermark), "window query") : emptyCursor();
        } catch (QueryFailedException e) {
            // U-082: newer SMS would raise the watermark past a late one nobody has looked for, so
            // this run takes no SMS at all and the next one catches up.
            Log.w(TAG, "BackupItemsFetcher: SMS are left to the next backup, " + e.getMessage());
            return emptyCursor();
        }
```

#### E-2 Fetcher part 1 (the flag)

old:
```java
        if (!preferences.hasSmsBackupRecordMarker()) {
```
new:
```java
        boolean lookBack = true;
        if (!preferences.hasSmsBackupRecordMarker()) {
```

#### E-3 Fetcher part 1 (items 2 b and 9: Skip)

old:
```java
     * @return the number of SMS recorded
     * @throws SecurityException if app does not hold necessary permissions
     */
    public int skipSms(@NonNull DataTypePreferences preferences) {
        final long newest = getMostRecentTimestamp(DataType.SMS);
        final Set<String> seed = newest > 0
                ? queryEntries(queryBuilder.buildSmsSeedQuery(newest))
                : new HashSet<String>();
        preferences.setSmsWatermarkAndSeed(newest, seed);
```
new:
```java
     * <p>U-082: when a query fails, or the newest date is not a number, nothing is written.
     *
     * @return the number of SMS recorded
     * @throws SecurityException if app does not hold necessary permissions
     * @throws IllegalStateException if the phone's SMS cannot be read; the message carries no provider text
     */
    public int skipSms(@NonNull DataTypePreferences preferences) {
        final long newest;
        final Set<String> seed;
        try {
            newest = newestSmsDate();
            seed = newest > 0
                    ? entriesOf(queryOrFail(queryBuilder.buildSmsSeedQuery(newest), "seed query"))
                    : new HashSet<String>();
        } catch (QueryFailedException e) {
            Log.w(TAG, "BackupItemsFetcher: Skip not done, nothing is changed, " + e.getMessage());
            // Without the cause: the worker logs this exception, and a provider's message may quote a row.
            throw new IllegalStateException("Skip not done, " + e.getMessage());
        }
        preferences.setSmsWatermarkAndSeed(newest, seed);
```

#### E-4 Fetcher part 1 (the reader of the seed rows takes an open cursor)

old:
```java
    private @NonNull Set<String> queryEntries(@Nullable BackupQueryBuilder.Query query) {
        final Set<String> entries = new HashSet<String>();
        final Cursor cursor = performQuery(query);
        try {
```
new:
```java
    /** Skip's newest SMS date; -1 only when the phone has no SMS (getMostRecentTimestamp also answers -1 for a failure). */
    private long newestSmsDate() throws QueryFailedException {
        final Cursor cursor = queryOrFail(queryBuilder.buildMostRecentQueryForDataType(DataType.SMS), "newest-date query");
        try {
            if (!cursor.moveToFirst()) return DataType.Defaults.MAX_SYNCED_DATE;
            return cursor.getLong(0);
        } catch (SQLiteException e) { // BUG-031 item 9: a binary date cannot be read as a number
            throw new QueryFailedException("newest-date query", e);
        } finally {
            cursor.close();
        }
    }

    /** Reads the record entries of the rows and closes the cursor. */
    private static @NonNull Set<String> entriesOf(@NonNull Cursor cursor) {
        final Set<String> entries = new HashSet<String>();
        try {
```

#### E-5 Fetcher part 1 (one place that decides what a failed query is)

old:
```java
    @SuppressLint("Recycle")
    private @NonNull Cursor performQuery(@Nullable BackupQueryBuilder.Query query) {
        if (query == null) return emptyCursor();
        try {
            final Cursor cursor = resolver.query(
```
new:
```java
    /**
     * U-082: a query got no answer. The message names the query and the class of the exception,
     * never the exception's own text. Checked, so that every caller states what a failure means.
     */
    private static final class QueryFailedException extends Exception {
        QueryFailedException(@NonNull String query, @Nullable RuntimeException cause) {
            super("the " + query + " failed (" + (cause == null ? "no cursor" : cause.getClass().getSimpleName()) + ")", cause);
        }
    }

    /** For callers to whom "failed" and "nothing found" are the same: forward SMS, MMS, call log. */
    private @NonNull Cursor performQuery(@Nullable BackupQueryBuilder.Query query) {
        if (query == null) return emptyCursor();
        try {
            return queryOrFail(query, "query");
        } catch (QueryFailedException e) {
            if (e.getCause() != null) Log.w(TAG, "error querying DB", e.getCause());
            return emptyCursor();
        }
    }

    /** U-082: for callers that store or act on the answer; {@code name} is for the log. */
    @SuppressLint("Recycle")
    private @NonNull Cursor queryOrFail(@NonNull BackupQueryBuilder.Query query, @NonNull String name)
            throws QueryFailedException {
        final Cursor cursor;
        try {
            cursor = resolver.query(
```

#### E-6 Fetcher part 1 (the end of the same method)

old:
```java
            return cursor == null ? emptyCursor() : cursor;
        } catch (SQLiteException e) {
            Log.w(TAG, "error querying DB", e);
            return emptyCursor();
        } catch (NullPointerException e) {
            Log.w(TAG, "error querying DB", e);
            return emptyCursor();
        }
    }
```
new:
```java
        } catch (SQLiteException | NullPointerException e) {
            throw new QueryFailedException(name, e);
        }
        if (cursor == null) throw new QueryFailedException(name, null);
        return cursor;
    }
```

#### E-7 Prefs part 1 (item 2 d: the marker is looked for again under the lock)

old:
```java
    /**
     * Skip (REQ-MODERNIZATION-020 AC-13): the SMS watermark is set outright, as Skip always did,
```
new:
```java
    /**
     * U-082 (BUG-031, item 2 d): {@link #seedSmsBackupRecord} for a backup that found no marker and
     * then queried the phone. If an overlapping backup has written the marker since, nothing is
     * written: an SMS that became visible in between would be recorded although nobody uploaded it.
     * The check and the write are under one hold of the lock, which this thread may take again.
     *
     * @return true when the entries and the marker were written
     */
    public boolean seedSmsBackupRecordUnlessMarked(@NonNull Collection<String> entries) {
        synchronized (SMS_RECORD_LOCK) {
            return !hasSmsBackupRecordMarker() && seedSmsBackupRecord(entries);
        }
    }

    /**
     * Skip (REQ-MODERNIZATION-020 AC-13): the SMS watermark is set outright, as Skip always did,
```

#### E-8 Fetcher part 2 (item 3: both cursors are closed on an exception)

old:
```java
        } catch (RuntimeException e) {
            window.close();
            throw e;
        }

        // Second read, after both queries have returned (REQ-MODERNIZATION-020 AC-16 with a restore
        // running at the same time): every restored row these queries returned is in this read.
        final Set<String> record = preferences.getSmsBackupRecord();
```
new:
```java

            // Second read, after both queries have returned (REQ-MODERNIZATION-020 AC-16 with a restore
            // running at the same time): every restored row these queries returned is in this read.
            final Set<String> record = preferences.getSmsBackupRecord();
            return selectRows(record, watermark, max, remaining, window, forward);
        } catch (RuntimeException e) {
            // U-082: until the rows are handed over, nobody else can close these cursors.
            window.close();
            if (forward != null) forward.close();
            throw e;
        }
    }

    /** The rows of both queries that the record does not hold. If it throws, the caller closes both cursors. */
    private static @NonNull Cursor selectRows(@NonNull Set<String> record, long watermark, int max, int remaining,
                                              @NonNull Cursor window, @Nullable Cursor forward) {
```

#### E-9 Fetcher part 2 (item 3: the backlog is not read for nothing)

old:
```java
            for (int i = 0; forward.moveToPosition(i); i++) {
```
new:
```java
            // U-082: without an entry above the watermark no forward row can be recorded, so the rows
            // are only counted here; moving through them would read the whole backlog once for nothing.
            for (int i = 0; entriesAbove > 0 ? forward.moveToPosition(i) : i < forward.getCount(); i++) {
```

#### E-10 SkipTest part 3 (ruling 173: the premise of one existing test is made true)

old:
```kotlin
     * The SKIP path queries content providers for the most recent timestamp and sets the
     * watermark; with an empty Robolectric provider the timestamps default to 0.
     */
    @Test
    fun doWork_skipTag_executesSkipWithoutConnectingToImap() {
```
new:
```kotlin
     * The SKIP path queries content providers for the most recent timestamp and sets the
     * watermark; with an empty SMS provider that is -1, "no message".
     * U-082: the empty provider is registered here. Without any provider the query gives no cursor,
     * and Skip fails on purpose, because it cannot tell what the phone holds.
     */
    @Test
    fun doWork_skipTag_executesSkipWithoutConnectingToImap() {
        registerProvider(context, "sms", ProviderDouble(DataType.SMS))
```

**Why here and so small.** `registerProvider` and `ProviderDouble` are U-070's, in the same package; `LateSmsHarness` registers an empty provider in the same way, and `emptyPhone_skip` runs Skip on it. No import is needed. The `mms` provider, which Skip asks next (MMS is on by default), stays absent: Skip reads its newest date through `performQuery`,
where no cursor still means "nothing found" (AC-2 and IC-2 change SMS only). The comment said "the timestamps default to 0"; the value is -1 (`DataType.Defaults.MAX_SYNCED_DATE`) and always was.
**The other seven tests of the class are not affected:** the line stands inside this one test, and Robolectric empties its provider table after each test (`ShadowContentResolver.reset`, read in 4.18.1). Registering it in `setUp` would have changed the run of `doWork_noData_returnsSuccess` as well.

### 3.2 New files

Written by the tool (LF). Blobs: F-1 `81bc44588cce30dc3fe4b0ac58f65f65324d132c`, F-2 `26b6707e2655d20225a06d69d5a4e0165f3804ce`, F-3 (Amendments A2, A3) `f2307dc25be64cb8f7b52a55ca1e6d5c4cb671b0`.
F-3 uses only methods that exist at the start, so it compiles and is red there. It finds the critical look by its place (the first one after the seed query), not by a count, because U-084 adds another look before the query.
F-1 wraps `ProviderDouble` and is registered over it for `sms`, as U-079's `BinaryCellProvider` is. Its cursor throws from `getLong` as well as
from `getString`, which the older fixture does not; `realBinaryNewestDate_skip` compares it with the platform's cursor.

#### F-1 `app/src/test/java/com/zegoggles/smssync/service/SmsProviderFaults.kt`

```kotlin
package com.zegoggles.smssync.service

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri

/** U-082: the SMS queries the app sends, told apart by their projection and selection. */
internal enum class SmsQuery {
    /** Skip: the date of the newest SMS. */
    NEWEST_DATE,
    /** Upgrade and Skip: the SMS that count as backed up. */
    SEED,
    /** The look-back below the watermark. */
    WINDOW,
    /** The SMS above the watermark. */
    FORWARD;

    companion object {
        fun of(projection: Array<out String>?, selection: String?): SmsQuery = when {
            selection == "type <> ?" -> NEWEST_DATE
            selection?.startsWith("date > ? AND date <= ? AND type <> ?") == true -> if (projection == null) WINDOW else SEED
            selection?.startsWith("date > ? AND type <> ?") == true -> FORWARD
            else -> throw AssertionError("SmsQuery: unrecognised selection [$selection]")
        }
    }
}

/** U-082: the cell ([row], [column]) throws from its read number [atRead] on (1 is the first). */
internal class CellFault(val row: Int, val column: String, val atRead: Int, val exception: () -> RuntimeException)

/**
 * U-082: a MatrixCursor that counts its moves and throws when the cell of [fault] is read with
 * getString or getLong. AbstractCursor.moveToPosition is final and calls onMove for every real move,
 * so onMove is where moves are counted; a move to where the cursor already is, before the first row
 * or behind the last one is not a move. Whether it was closed is isClosed.
 */
internal class WatchedCursor(private val names: Array<String>, private val fault: CellFault?) : MatrixCursor(names) {
    var moves = 0
        private set
    private var reads = 0

    override fun onMove(oldPosition: Int, newPosition: Int): Boolean {
        moves++
        return super.onMove(oldPosition, newPosition)
    }

    override fun getString(column: Int): String? {
        failIfMarked(column)
        return super.getString(column)
    }

    override fun getLong(column: Int): Long {
        failIfMarked(column)
        return super.getLong(column)
    }

    private fun failIfMarked(column: Int) {
        val f = fault ?: return
        if (position != f.row || names[column] != f.column) return
        reads++
        if (reads >= f.atRead) throw f.exception()
    }
}

/**
 * U-082 (BUG-031, item 7, row I-6): the SMS authority of a [ProviderDouble] that can fail. Every
 * call goes to [rows], which selects, sorts and records as before, and the result is copied into a
 * [WatchedCursor]. For a chosen query it can instead give another answer (null, an exception, or any
 * cursor), or return a cursor with one unreadable cell.
 *
 * Still not modelled: the paging of a real cursor window (a row too big for it, or a window that
 * cannot be filled, fails in the move and not in the read), and the database's own ordering of a
 * binary date (above every number); [rows] compares and sorts by the row's stored date.
 */
internal class SmsProviderFaults(private val rows: ProviderDouble) : ContentProvider() {
    private val answers = mutableMapOf<SmsQuery, () -> Cursor?>()
    private val cells = mutableMapOf<SmsQuery, CellFault>()
    private val returned = mutableListOf<Pair<SmsQuery, WatchedCursor>>()

    /** From now on [query] is answered by [answer], which returns a cursor or null, or throws. */
    fun answer(query: SmsQuery, answer: () -> Cursor?) { answers[query] = answer }

    /** From now on the cursors of [query] have an unreadable cell. */
    fun markCell(query: SmsQuery, fault: CellFault) { cells[query] = fault }

    /** Ends every fault. */
    fun clear() {
        answers.clear()
        cells.clear()
    }

    /** The cursor the last [query] returned. */
    fun lastCursor(query: SmsQuery): WatchedCursor = returned.last { it.first == query }.second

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
        answers[query]?.let { return it() }
        val source = rows.query(uri, projection, selection, selectionArgs, sortOrder) ?: return null
        val copy = WatchedCursor(source.columnNames, cells[query])
        while (source.moveToNext()) {
            copy.addRow(Array<Any?>(source.columnCount) { column ->
                when (source.getType(column)) {
                    Cursor.FIELD_TYPE_NULL -> null
                    Cursor.FIELD_TYPE_INTEGER -> source.getLong(column)
                    else -> source.getString(column)
                }
            })
        }
        source.close()
        returned.add(query to copy)
        return copy
    }
}
```

#### F-2 `app/src/test/java/com/zegoggles/smssync/service/SmsProviderFaultsTest.kt`

```kotlin
package com.zegoggles.smssync.service

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.provider.CallLog
import android.util.Log
import androidx.work.ListenableWorker
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.preferences.DataTypePreferences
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
import org.robolectric.shadows.ShadowLog

/**
 * U-082 (BUG-031, items 2, 3 and 9): a failed SMS query is not taken for "no SMS", Skip changes
 * nothing when it cannot read the phone's messages, and the look-back closes what it opens. Driven
 * through BackupWorker.doWork, except the cursor tests (AC-6, AC-7), which call the fetcher.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class SmsProviderFaultsTest {

    private lateinit var h: LateSmsHarness
    private lateinit var faults: SmsProviderFaults
    private val preferences: DataTypePreferences get() = h.dataTypePreferences

    /** The two ways a query fails: no cursor, and an exception whose own text quotes a message. */
    private val noCursor: () -> Cursor? = { null }
    private val exception: () -> Cursor? = { throw SQLiteException("fixture: $SENDER $TEXT") }

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        h = LateSmsHarness(RuntimeEnvironment.application)
        faults = SmsProviderFaults(h.sms)
        registerProvider(h.context, "sms", faults)
    }

    /** One backup, which must succeed. */
    private fun backup(): RecordingTransport {
        val transport = RecordingTransport()
        assertThat(h.backup(transport)).isInstanceOf(ListenableWorker.Result.Success::class.java)
        return transport
    }

    /** What a backup uploaded, in order, as "TYPE id". */
    private fun uploads(t: RecordingTransport) = t.appended.map {
        Regex("X-smssync-datatype=([A-Z]+)").find(it.canonical)!!.groupValues[1] + " " + it.smsId
    }

    private fun values(date: Long, text: String) = ContentValues().apply {
        put("date", date); put("address", SENDER); put("body", text); put("type", INBOX); put("read", 1)
    }

    private fun establishWatermarkAtD() {
        val id = h.sms.add(D, SENDER, "watermark row")
        assertThat(uploads(backup())).containsExactly("SMS $id")
        assertThat(h.watermark()).isEqualTo(D)
        assertThat(preferences.hasSmsBackupRecordMarker()).isTrue()
    }

    // ---- AC-1: the upgrade -----------------------------------------------------------------------

    private fun failedSeedAtUpgrade(failure: () -> Cursor?) {
        preferences.setMaxSyncedDate(DataType.SMS, D)
        h.sms.add(D - 2 * HOUR, SENDER, "old 1")
        h.sms.add(D - HOUR, SENDER, "old 2")
        val above = h.sms.add(D + MINUTE, SENDER, "above the watermark")
        faults.answer(SmsQuery.SEED, failure)
        assertThat(uploads(backup())).containsExactly("SMS $above")
        assertWithMessage("marker after the failed seeding").that(preferences.hasSmsBackupRecordMarker()).isFalse()

        faults.clear()
        assertWithMessage("transport calls of the run that seeds").that(backup().calls).isEmpty()
        assertWithMessage("marker after the seeding").that(preferences.hasSmsBackupRecordMarker()).isTrue()

        val late = h.sms.add(D - 3 * HOUR, SENDER, "visible late")
        assertThat(uploads(backup())).containsExactly("SMS $late")
        assertThat(backup().calls).isEmpty()
    }

    /** AC-1, the query returns null. */
    @Test
    fun failedSeed_upgrade_noCursor() = failedSeedAtUpgrade(noCursor)

    /** AC-1, the query throws. */
    @Test
    fun failedSeed_upgrade_exception() = failedSeedAtUpgrade(exception)

    /** Guard: also in the run without a look-back, a restored SMS above the watermark is not uploaded. */
    @Test
    fun failedSeed_upgrade_restoredSmsAboveTheWatermark_notUploaded() {
        preferences.setMaxSyncedDate(DataType.SMS, D)
        preferences.recordRestoredSms(values(D + MINUTE, "restored"))
        h.sms.add(D + MINUTE, SENDER, "restored")
        val new = h.sms.add(D + 2 * MINUTE, SENDER, "new")
        faults.answer(SmsQuery.SEED, noCursor)
        assertThat(uploads(backup())).containsExactly("SMS $new")
    }

    // ---- AC-2, AC-5: Skip ------------------------------------------------------------------------

    /** Everything Skip can change: the three watermarks, the record and the marker. */
    private fun state(): List<Any> =
        DataType.values().map { preferences.getMaxSyncedDate(it) } +
            preferences.getSmsBackupRecord() + preferences.hasSmsBackupRecordMarker()

    private fun skipWarnings() = workerLogs(Log.WARN).map { it.msg }.filter { it.startsWith("BackupItemsFetcher: Skip not done") }

    /**
     * Skip on a phone with SMS, an MMS and a call newer than the stored watermarks, a record and no
     * marker (so that a written marker shows); [query] fails for the reason [cause] once [arrange] ran.
     */
    private fun skipFails(query: String, cause: String, arrange: () -> Unit) {
        h.sms.add(D - HOUR, SENDER, TEXT)
        h.sms.add(D + HOUR, SENDER, TEXT)
        h.registerMms().add(D / 1000 + 60, null, null, type = SENT)
        h.registerCallLog().add(D + MINUTE, SENDER, null, type = CallLog.Calls.INCOMING_TYPE)
        preferences.setBackupEnabled(true, DataType.CALLLOG)
        preferences.setMaxSyncedDate(DataType.SMS, D)
        preferences.setMaxSyncedDate(DataType.MMS, D / 1000)
        preferences.setMaxSyncedDate(DataType.CALLLOG, D)
        preferences.recordRestoredSms(values(D - HOUR, TEXT))
        val before = state()
        arrange()
        ShadowLog.clear()

        val transport = RecordingTransport()
        val result = h.backup(transport, skip = true)
        assertThat(result).isInstanceOf(ListenableWorker.Result.Failure::class.java)
        assertWithMessage("watermarks, record and marker after Skip").that(state()).isEqualTo(before)
        assertThat(transport.calls).isEmpty()
        assertWithMessage("Skip warnings").that(skipWarnings()).hasSize(1)
        assertThat(skipWarnings().single()).contains("the $query failed ($cause)")

        val reason = (result as ListenableWorker.Result.Failure).outputData.getString(BackupWorker.KEY_FAILURE_REASON)
        val logged = ShadowLog.getLogs().filter { it.type >= Log.DEBUG }
            .flatMap { item -> listOf(item.msg) + generateSequence(item.throwable) { it.cause }.map { it.message } }
        (logged + reason).filterNotNull().forEach {
            assertThat(it).doesNotContain(SENDER)
            assertThat(it).doesNotContain(TEXT)
        }
    }

    /** AC-2, the seed query returns null. */
    @Test
    fun failedSeed_skip_noCursor() = skipFails("seed query", "no cursor") { faults.answer(SmsQuery.SEED, noCursor) }

    /** AC-2, the seed query throws. */
    @Test
    fun failedSeed_skip_exception() = skipFails("seed query", "SQLiteException") { faults.answer(SmsQuery.SEED, exception) }

    /** AC-2, the newest-date query returns null. */
    @Test
    fun failedNewest_skip_noCursor() =
        skipFails("newest-date query", "no cursor") { faults.answer(SmsQuery.NEWEST_DATE, noCursor) }

    /** AC-2, the newest-date query throws. */
    @Test
    fun failedNewest_skip_exception() =
        skipFails("newest-date query", "SQLiteException") { faults.answer(SmsQuery.NEWEST_DATE, exception) }

    /** AC-2, guard: a phone without SMS is not a failure. */
    @Test
    fun emptyPhone_skip() {
        preferences.setMaxSyncedDate(DataType.SMS, D)
        ShadowLog.clear()
        assertThat(h.backup(RecordingTransport(), skip = true)).isInstanceOf(ListenableWorker.Result.Success::class.java)
        assertThat(h.watermark()).isEqualTo(-1L)
        assertThat(preferences.hasSmsBackupRecordMarker()).isTrue()
        assertThat(skipWarnings()).isEmpty()
    }

    /** AC-5: the newest date throws from getLong, as Android's cursor does for a binary value. */
    @Test
    fun binaryNewestDate_skip() = skipFails("newest-date query", "SQLiteException") {
        faults.markCell(SmsQuery.NEWEST_DATE, CellFault(0, "date", 1) { SQLiteException("fixture: $SENDER $TEXT") })
    }

    /**
     * AC-5 with the platform's own cursor: a binary date in an in-memory SQLite database. It is the
     * newest (it sorts above every number) and getLong throws SQLiteException, as [WatchedCursor]
     * does. The database is Robolectric's; no phone and no vendor's SMS provider is involved.
     */
    @Test
    fun realBinaryNewestDate_skip() {
        SQLiteDatabase.create(null).use { db ->
            db.execSQL("CREATE TABLE sms (date INTEGER)")
            db.insertOrThrow("sms", null, ContentValues().apply { put("date", D + 2 * HOUR) })
            db.insertOrThrow("sms", null, ContentValues().apply { put("date", byteArrayOf(1, 2, 3)) })
            fun newest(): Cursor = db.query("sms", arrayOf("date"), null, null, null, null, "date DESC", "1")
            newest().use { row ->
                assertThat(row.moveToFirst()).isTrue()
                assertThat(row.getType(0)).isEqualTo(Cursor.FIELD_TYPE_BLOB)
                assertThrows(SQLiteException::class.java) { row.getLong(0) }
            }
            val handedOver = newest()
            skipFails("newest-date query", "SQLiteException") { faults.answer(SmsQuery.NEWEST_DATE) { handedOver } }
            assertWithMessage("the newest-date cursor is closed").that(handedOver.isClosed).isTrue()
        }
    }

    // ---- AC-3: the window query ------------------------------------------------------------------

    private fun failedWindow(failure: () -> Cursor?) {
        establishWatermarkAtD()
        val mms = h.registerMms()
        registerProvider(h.context, "mms", MmsWithAddressAndText(mms, SENDER))
        val calls = h.registerCallLog()
        preferences.setBackupEnabled(true, DataType.CALLLOG)
        val late = h.sms.add(D - 5 * HOUR, SENDER, "late")
        val new = h.sms.add(D + 2 * HOUR, SENDER, "new")
        val waitingMms = mms.add(D / 1000 + 60, null, null, type = SENT)
        val waitingCall = calls.add(D + MINUTE, SENDER, null, type = CallLog.Calls.INCOMING_TYPE)

        faults.answer(SmsQuery.WINDOW, failure)
        assertThat(uploads(backup())).containsExactly("MMS $waitingMms", "CALLLOG $waitingCall").inOrder()
        assertThat(h.watermark()).isEqualTo(D)

        faults.clear()
        assertThat(uploads(backup())).containsExactly("SMS $late", "SMS $new").inOrder()
        assertThat(backup().calls).isEmpty()
    }

    /** AC-3, the query returns null. */
    @Test
    fun failedWindow_nothingPassedOver_noCursor() = failedWindow(noCursor)

    /** AC-3, the query throws. */
    @Test
    fun failedWindow_nothingPassedOver_exception() = failedWindow(exception)

    // ---- AC-4: overlapping first runs after an upgrade ---------------------------------------------

    /** AC-4: the second backup seeds and writes the marker while the first one is about to query. */
    @Test
    fun overlappingUpgradeSeeding_lateSmsUploaded() {
        preferences.setMaxSyncedDate(DataType.SMS, D)
        h.sms.add(D - HOUR, SENDER, "visible at the upgrade")
        val hidden = h.sms.add(D - 2 * HOUR, SENDER, "hidden")
        h.sms.hide(hidden)
        val inner = RecordingTransport()
        h.sms.beforeQuery = {
            h.sms.beforeQuery = null
            h.backup(inner)
            assertWithMessage("marker after the second backup").that(preferences.hasSmsBackupRecordMarker()).isTrue()
            h.sms.release(hidden)
        }
        val outer = backup()
        assertWithMessage("the second backup ran inside the first").that(h.sms.beforeQuery).isNull()
        assertThat(uploads(inner) + uploads(outer) + uploads(backup())).containsExactly("SMS $hidden")
    }

    // ---- AC-6, AC-7: cursors -----------------------------------------------------------------------

    private fun fetch(max: Int): Cursor =
        BackupItemsFetcher(h.context.contentResolver, BackupQueryBuilder(preferences)).getItemsForDataType(DataType.SMS, null, max)

    /** The body of the first row of [query] cannot be read from read number [atRead] on. */
    private fun lateException(query: SmsQuery, atRead: Int) {
        establishWatermarkAtD()
        h.sms.add(D + MINUTE, SENDER, "new")
        // An entry above the watermark, so that the forward rows are looked up in the record.
        preferences.recordRestoredSms(values(D + 2 * MINUTE, "restored"))
        faults.markCell(query, CellFault(0, "body", atRead) { IllegalStateException("fixture: row not readable") })
        val thrown = assertThrows(IllegalStateException::class.java) { fetch(-1) }
        assertThat(thrown).hasMessageThat().isEqualTo("fixture: row not readable")
        assertWithMessage("window cursor closed").that(faults.lastCursor(SmsQuery.WINDOW).isClosed).isTrue()
        assertWithMessage("forward cursor closed").that(faults.lastCursor(SmsQuery.FORWARD).isClosed).isTrue()
    }

    /** AC-6 (a): the second pass over the window rows throws. */
    @Test
    fun lateException_window() = lateException(SmsQuery.WINDOW, atRead = 2)

    /** AC-6 (b): the pass over the forward rows throws. */
    @Test
    fun lateException_forward() = lateException(SmsQuery.FORWARD, atRead = 1)

    private fun forwardRowsNotRead(withLateSms: Boolean) {
        establishWatermarkAtD()
        val expected = mutableListOf<Long>()
        if (withLateSms) expected += h.sms.add(D - HOUR, SENDER, "late")
        var moves = 0
        fun rows(max: Int): List<Long> = fetch(max).use { cursor ->
            moves = faults.lastCursor(SmsQuery.FORWARD).moves
            generateSequence { if (cursor.moveToNext()) cursor.getLong(cursor.getColumnIndexOrThrow("_id")) else null }.toList()
        }
        (1..10).forEach { expected += h.sms.add(D + it * MINUTE, SENDER, "new $it") }
        assertThat(rows(-1)).isEqualTo(expected)
        val movesFor10 = moves
        (11..100).forEach { expected += h.sms.add(D + it * MINUTE, SENDER, "new $it") }
        assertThat(rows(5)).isEqualTo(expected.take(5))
        assertThat(rows(-1)).isEqualTo(expected)
        assertWithMessage("moves of the forward cursor for 100 rows, compared with 10").that(moves).isEqualTo(movesFor10)
    }

    /** AC-7: nothing is late. */
    @Test
    fun forwardRowsNotRead_nothingLate() = forwardRowsNotRead(withLateSms = false)

    /** AC-7: one late SMS. */
    @Test
    fun forwardRowsNotRead_oneLateSms() = forwardRowsNotRead(withLateSms = true)

    private companion object {
        const val MINUTE = 60_000L
        const val SENDER = "+15550200001"
        /** The text of a message; it must never reach a log line or a failure reason. */
        const val TEXT = "private text 314159"
    }
}
```

#### F-3 `app/src/test/java/com/zegoggles/smssync/service/UpgradeSeedLockTest.kt`

```kotlin
package com.zegoggles.smssync.service

import android.content.SharedPreferences
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.preferences.SmsBackupWindow
import com.zegoggles.smssync.service.SmsFixture.D
import com.zegoggles.smssync.service.SmsFixture.HOUR
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * U-082 (BUG-031, item 2 d): the upgrade seeding looks for the marker again after its query, and no
 * other backup can write between that look and the seeding's own write. SmsProviderFaultsTest shows
 * the look itself, with both backups on one thread; here the second backup is a second thread.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class UpgradeSeedLockTest {

    /** Preferences that call [afterLook] once the marker was looked for, before the app gets the answer. */
    private class WatchedPreferences(private val stored: SharedPreferences, private val afterLook: () -> Unit) :
        SharedPreferences by stored {
        override fun contains(key: String?): Boolean {
            val there = stored.contains(key)
            if (key == SmsBackupWindow.MARKER_KEY) afterLook()
            return there
        }
    }

    /**
     * Looks at [writer] every 10 ms until it has ended, or has waited for a lock at 50 looks in a row,
     * for 10 s at most. BLOCKED is the state of a thread that waits for a synchronized block, as the
     * record's lock is one; 50 in a row, because a thread can be BLOCKED for a moment elsewhere, for
     * example while a class is loaded. A writer that comes too late is not taken for one kept out.
     */
    private fun arrival(writer: Thread): String {
        var blocked = 0
        repeat(1_000) {
            when (writer.state) {
                Thread.State.TERMINATED -> return "has written"
                Thread.State.BLOCKED -> if (++blocked == 50) return "waits"
                else -> blocked = 0
            }
            Thread.sleep(10)
        }
        return "has not arrived"
    }

    /**
     * The other backup starts to write at the first look after the seed query. It must arrive at the
     * record's lock and be kept waiting there, and it must finish after the seeding.
     */
    @Test
    fun markerLookedForAgain_anotherBackupsWriteWaitsForTheSeeding() {
        @Suppress("DEPRECATION")
        val context = RuntimeEnvironment.application
        val stored = InMemorySharedPreferences()
        val other = Preferences(context, stored).dataTypePreferences
        other.setMaxSyncedDate(DataType.SMS, D)
        var queried = false
        val sms = ProviderDouble(DataType.SMS).apply {
            add(D - HOUR, "+15550200001", "visible at the upgrade")
            beforeQuery = { queried = true }
        }
        registerProvider(context, "sms", sms)

        val otherBackup = Thread { other.seedSmsBackupRecord(emptyList()) }.apply { isDaemon = true }
        var write = "not started, no second look"
        val watched = WatchedPreferences(stored) {
            if (queried && otherBackup.state == Thread.State.NEW) {
                otherBackup.start()
                write = arrival(otherBackup)
            }
        }
        val upgraded = Preferences(context, watched).dataTypePreferences
        BackupItemsFetcher(context.contentResolver, BackupQueryBuilder(upgraded)).getItemsForDataType(DataType.SMS, null, -1).close()

        assertWithMessage("the other backup's write at the second look for the marker").that(write).isEqualTo("waits")
        otherBackup.join(10_000)
        assertWithMessage("the other backup ends after the seeding").that(otherBackup.isAlive).isFalse()
        assertThat(upgraded.hasSmsBackupRecordMarker()).isTrue()
        assertWithMessage("entries of the seeding").that(upgraded.getSmsBackupRecord()).hasSize(1)
    }
}
```

### 3.3 Tools

Blobs (T-1 of Amendment A4, T-2 of Amendment A2): T-1 `88155ccc59c6b0f2c5161fa23a033213913ff404`, T-2 `7cde151fd5cc51cd311e108b404bd5c0d2c2132e`. T-1 applies the edits, counts anchors, compares failing
sets with the reason of each failure, and names the next injection. T-2 runs one injection: clean check, write-ahead entry with the expected set, one edit, one Gradle run, restore by copy, proof
(sha256 of both files and the exact porcelain lines), `- restored:` line, search for a refusal, comparison, `- verdict:` line. It refuses to start while an entry is open or when the run has an entry already.

#### T-1 `sdlc/artifacts/build/sprints/sprint-025/U-082/evidence/tools/u082.py`

```python
"""U-082 tool. From the repository root, always: python -I -X utf8 u082.py <command> ...
  files <plan.md>            write F-1 to F-3 (LF); refuses if one exists
  apply <plan.md> <part>     apply the edits of part 1, 2 or 3; all or none (3: the existing test of ruling 173)
  text start|red|part1|fixed|end   count every anchor and compare blobs (red: the start plus the new files;
                             fixed: both production files done; end: the existing test's set-up corrected too)
  inject <id>                apply one injection and compare the blob; refuses if the file is not the fixed one
  expect <run>               print the expected failing set of a run
  cases <run> <results>      failing set of this story's two classes against SETS, with the reasons of WHY; every
                             other class that ran must have no failure; SUITE: also the totals of the whole suite
  recorded <M-L..> <results> failing set of U-070's five classes against the set and the reasons U-070 recorded
  next                       counts of the mutation log, and the next injection without the verdict "detected"
Exit 0 only when everything matches. Files keep their line endings (CRLF or LF). A failure is judged by the
test's name and the message, never by the exception's class. SURVIVED: the run is sound, but a test that
should have failed passed; DOES NOT MATCH: anything else, so the run shows nothing."""
import hashlib, os, re, sys
import xml.etree.ElementTree as ET

S = 'app/src/main/java/com/zegoggles/smssync/'
T = 'app/src/test/java/com/zegoggles/smssync/service/'
FE, PR = S + 'service/BackupItemsFetcher.java', S + 'preferences/DataTypePreferences.java'
IT = T + 'BackupWorkerIntegrationTest.kt'   # the one existing test file that is edited (ruling 173)
BW, OG, FX = S + 'service/BackupWorker.kt', T + 'LateVisibleSmsOverlapAndGuardsTest.kt', T + 'LateVisibleSmsFixtures.kt'
NAMES = {'Fetcher': FE, 'Prefs': PR, 'SkipTest': IT}
REC = 'sdlc/artifacts/build/sprints/sprint-024/U-070/evidence/mutations/'
LOG = 'sdlc/artifacts/build/sprints/sprint-025/U-082/evidence/mutation-log.md'
IT_START, IT_END = '104a39b8e750fcf60e85c371996d24356866a472', '2572525b3fc857d792a8cf8c6d1ad3a8042e4fd5'
BLOBS = {  # state -> (Fetcher, Prefs, SkipTest)
    'start': ('6af6f4551e551b23bc056a08afef53e694a4900d', '38de99619791a23222c6db1b26f6e49a6a8ae2bb', IT_START),
    'red': ('6af6f4551e551b23bc056a08afef53e694a4900d', '38de99619791a23222c6db1b26f6e49a6a8ae2bb', IT_START),
    'part1': ('d19d7acdd977dfb364ad376166926cca0d616fbd', '59575cd3494a4d7ad258f5808a8bdb47a1132068', IT_START),
    'fixed': ('10f5afbab75dddf79ad682bba122b7d337624ba4', '59575cd3494a4d7ad258f5808a8bdb47a1132068', IT_START),
    'end': ('10f5afbab75dddf79ad682bba122b7d337624ba4', '59575cd3494a4d7ad258f5808a8bdb47a1132068', IT_END),
}
NEW = {T + 'SmsProviderFaults.kt': '81bc44588cce30dc3fe4b0ac58f65f65324d132c',
       T + 'SmsProviderFaultsTest.kt': '26b6707e2655d20225a06d69d5a4e0165f3804ce',
       T + 'UpgradeSeedLockTest.kt': 'f2307dc25be64cb8f7b52a55ca1e6d5c4cb671b0'}
EMPTY = '            return emptyCursor();\n'
LEFT = '            Log.w(TAG, "BackupItemsFetcher: SMS are left to the next backup, " + e.getMessage());\n'
SEED = 'entriesOf(queryOrFail(queryBuilder.buildSmsSeedQuery(newest), "seed query"))'
FLAG = '                lookBack = false;\n'
LOOP = '            for (int i = 0; entriesAbove > 0 ? forward.moveToPosition(i) : i < forward.getCount(); i++) {\n'
CLOSE = '            window.close();\n            if (forward != null) forward.close();\n'
SKIP = '            Log.w(TAG, "BackupItemsFetcher: Skip not done, nothing is changed, " + e.getMessage());\n'
FORWARD = 'return performQuery(queryBuilder.buildQueryForDataType(DataType.SMS, group, max));\n'
HELD = '            return !hasSmsBackupRecordMarker() && seedSmsBackupRecord(entries);\n'
# id -> (file, old, new), in the order of the runs. M-F1 to M-F13 are this story's; M-L are U-070's, re-anchored where noted in the plan.
INJ = {
    'M-F1': (FE, FLAG, '                preferences.seedSmsBackupRecord(new HashSet<String>());\n'),
    'M-F2': (FE, SEED, 'entriesOf(performQuery(queryBuilder.buildSmsSeedQuery(newest)))'),
    'M-F3': (FE, 'queryOrFail(queryBuilder.buildMostRecentQueryForDataType(DataType.SMS), "newest-date query")',
             'performQuery(queryBuilder.buildMostRecentQueryForDataType(DataType.SMS))'),
    'M-F4': (FE, 'if (!cursor.moveToFirst()) return DataType.Defaults.MAX_SYNCED_DATE;',
             'if (!cursor.moveToFirst()) throw new QueryFailedException("newest-date query", null);'),
    'M-F5': (FE, LEFT + EMPTY, LEFT + '            ' + FORWARD),
    'M-F6': (PR, 'return !hasSmsBackupRecordMarker() && seedSmsBackupRecord(entries);', 'return seedSmsBackupRecord(entries);'),
    'M-F7': (FE, 'throw new QueryFailedException("newest-date query", e);', 'return DataType.Defaults.MAX_SYNCED_DATE;'),
    'M-F8': (FE, CLOSE, '            if (forward != null) forward.close();\n'),
    'M-F9': (FE, CLOSE, '            window.close();\n'),
    'M-F10': (FE, LOOP, '            for (int i = 0; forward.moveToPosition(i); i++) {\n'),
    'M-F11': (FE, SKIP, ''),
    'M-F12': (FE, FLAG, '                ' + FORWARD),
    'M-F13': (PR, '        synchronized (SMS_RECORD_LOCK) {\n' + HELD + '        }\n', HELD[4:]),
    'M-L1': (FE, '        boolean lookBack = true;\n', '        boolean lookBack = false;\n'),
    'M-L5': (FE, '            if (isRecorded(record, SmsBackupWindow.entryOf(window))) {\n', '            if (false) {\n'),
    'M-L15': (FE, SEED, 'new HashSet<String>()'),
    'M-L17': (FE, '                if (entriesAbove > 0 && isRecorded(record, SmsBackupWindow.entryOf(forward))) continue;\n',
              '                if (false) continue;\n'),
    'M-L18a': (FE, '        if (!preferences.hasSmsBackupRecordMarker()) {\n', '        if (false) {\n'),
    'M-L18b': (PR, '        return sharedPreferences.contains(SmsBackupWindow.MARKER_KEY);\n', '        return false;\n'),
    'M-L19i': (FE, '            remaining = max > 0 ? max - Math.min(lateBefore, max) : max;\n', '            remaining = max;\n'),
    'M-L19ii': (FE, '                if (!isRecorded(before, SmsBackupWindow.entryOf(window))) lateBefore++;\n', '                lateBefore++;\n'),
    'M-L26': (FE, '            final Set<String> record = preferences.getSmsBackupRecord();\n', '            final Set<String> record = before;\n'),
}
INJ_BLOBS = {
    'M-F1': '9097a17b6110', 'M-F2': '5ccdd664074e', 'M-F3': 'f855e34fc259', 'M-F4': '9aa3c27be048',
    'M-F5': 'f72ef5fb80f4', 'M-F6': 'c1d61e835850', 'M-F7': 'a55034ed241f', 'M-F8': 'e2e026ac1874',
    'M-F9': '219c6f81492e', 'M-F10': '2f8908a31b77', 'M-F11': 'c55a55485b95', 'M-F12': 'a8e7f4f93bec',
    'M-F13': '4f237aeff1dc',
    'M-L1': '1485e50fc642', 'M-L5': '6fbfdfdd68f0', 'M-L15': '2a759d136c62', 'M-L17': '1c26c7934c9b',
    'M-L18a': '1dfa4d0ffa52', 'M-L18b': 'e8a1d117ab85', 'M-L19i': '6bcd87fe98fc', 'M-L19ii': '53e4c15d43a6',
    'M-L26': '6613778d3ecb',
}
UPGRADE = {'failedSeed_upgrade_noCursor', 'failedSeed_upgrade_exception'}
GUARDS = {'failedSeed_upgrade_restoredSmsAboveTheWatermark_notUploaded', 'emptyPhone_skip'}
SKIPSEED = {'failedSeed_skip_noCursor', 'failedSeed_skip_exception'}
SKIPNEW = {'failedNewest_skip_noCursor', 'failedNewest_skip_exception'}
BINARY = {'binaryNewestDate_skip', 'realBinaryNewestDate_skip'}
WINDOW = {'failedWindow_nothingPassedOver_noCursor', 'failedWindow_nothingPassedOver_exception'}
OVERLAP = {'overlappingUpgradeSeeding_lateSmsUploaded'}
CLOSED = {'lateException_window', 'lateException_forward'}
MOVES = {'forwardRowsNotRead_nothingLate', 'forwardRowsNotRead_oneLateSms'}
LOCK = {'markerLookedForAgain_anotherBackupsWriteWaitsForTheSeeding'}
RED = UPGRADE | SKIPSEED | SKIPNEW | BINARY | WINDOW | OVERLAP | CLOSED | MOVES | LOCK
ALL = RED | GUARDS
SUITE = (995, 2)   # tests and skipped tests of the whole suite: 977 + 18
SETS = {'RED': RED, 'PART1': CLOSED | MOVES, 'GREEN': set(), 'SUITE': set(),
        'M-F1': UPGRADE, 'M-F2': SKIPSEED, 'M-F3': SKIPNEW, 'M-F4': {'emptyPhone_skip'}, 'M-F5': WINDOW, 'M-F6': OVERLAP | LOCK,
        'M-F7': BINARY, 'M-F8': CLOSED, 'M-F9': CLOSED, 'M-F10': MOVES, 'M-F11': SKIPSEED | SKIPNEW | BINARY,
        'M-F12': GUARDS - {'emptyPhone_skip'}, 'M-F13': LOCK}


def why(text, names):
    return {n: text for n in names}


# what the message of each expected failure must contain, so that a test does not fail for another reason
UNREAD, NOLOOK = {**why('window cursor closed', CLOSED), **why('moves of the forward cursor', MOVES)}, why('no second look', LOCK)
WHY = {'RED': {**why('unexpected (', UPGRADE | WINDOW), **why('instance of', SKIPSEED | SKIPNEW), **why('Skip warnings', BINARY),
               **why('missing (1)', OVERLAP), **UNREAD, **NOLOOK},
       'PART1': UNREAD, 'M-F1': why('unexpected (2)', UPGRADE), 'M-F2': why('instance of', SKIPSEED), 'M-F3': why('instance of', SKIPNEW),
       'M-F4': why('instance of', {'emptyPhone_skip'}), 'M-F5': why('unexpected (1)', WINDOW), 'M-F6': {**why('missing (1)', OVERLAP), **NOLOOK},
       'M-F7': why('instance of', BINARY), 'M-F8': why('window cursor closed', CLOSED), 'M-F9': why('forward cursor closed', CLOSED),
       'M-F10': why('moves of the forward cursor', MOVES), 'M-F11': why('Skip warnings', SKIPSEED | SKIPNEW | BINARY),
       'M-F12': why('unexpected (1)', GUARDS - {'emptyPhone_skip'}), 'M-F13': why('has written', LOCK)}
# (name, file, text, count at start, after part 1, after part 2); old and new texts of the edits are checked by apply
ANCHORS = [
    ('lock-test-seeds', OG, 'restorePreferences.seedSmsBackupRecord(listOf(expected[i]))', 1, 1, 1),
    ('seed-method', PR, '    public boolean seedSmsBackupRecord(@NonNull Collection<String> entries) {\n', 1, 1, 1),
    ('unless-marked', PR, 'seedSmsBackupRecordUnlessMarked(', 0, 1, 1),
    ('unless-marked-use', FE, 'seedSmsBackupRecordUnlessMarked(', 0, 1, 1),
    ('queryOrFail', FE, 'queryOrFail(', 0, 6, 6),
    ('performQuery', FE, 'performQuery(', 6, 4, 4),
    ('selectRows', FE, 'selectRows(', 0, 0, 2),
    ('key-window', FE, 'SmsBackupWindow.entryOf(window)', 2, 2, 2),
    ('key-forward', FE, 'SmsBackupWindow.entryOf(forward)', 1, 1, 1),
    ('key-seed', FE, 'SmsBackupWindow.entryOf(cursor)', 1, 1, 1),
    ('BW-skip', BW, 'fetcher.skipSms(preferences.dataTypePreferences)', 1, 1, 1),
    ('BW-newest', BW, 'fetcher.getMostRecentTimestamp(type)', 1, 1, 1),
    ('BW-broad-catch', BW, 'Log.e(TAG, "BackupWorker: unrecoverable error", e)', 1, 1, 1),
    ('BW-reason', BW, 'Result.failure(workDataOf(KEY_FAILURE_REASON to (e.message ?: "unknown")))', 1, 1, 1),
    ('BW-permission', BW, 'Log.w(TAG, "BackupWorker: SecurityException during SKIP for $type", e)', 1, 1, 1),
    ('FX-double', FX, 'internal class ProviderDouble(private val kind: DataType) : ContentProvider() {\n', 1, 1, 1),
    ('FX-hook', FX, '    var beforeQuery: ((String) -> Unit)? = null\n', 1, 1, 1),
    ('memory-prefs', OG, 'internal class InMemorySharedPreferences : SharedPreferences {\n', 1, 1, 1),
    ('FX-backup', FX, '    fun backup(transport: MailTransport, skip: Boolean = false,', 1, 1, 1),
    ('MMS-fixture', T + 'SmsBinaryColumnFixtures.kt', 'internal class MmsWithAddressAndText(private val rows: ProviderDouble, private val recipient: String)', 1, 1, 1),
    ('log-helper', T + 'WorkerLogs.kt', 'internal fun workerLogs(priority: Int): List<ShadowLog.LogItem> =\n', 1, 1, 1),
]


def load(path):
    """-> (text with LF, True if the file has CRLF); a missing file ends the tool."""
    if not os.path.isfile(path):
        sys.exit(f'BAD no such file: {path}')
    raw = open(path, 'rb').read()
    crlf = b'\r\n' in raw
    if crlf and raw.count(b'\n') != raw.count(b'\r\n'):
        sys.exit(f'BAD mixed line endings: {path}')
    return raw.decode('utf-8').replace('\r\n', '\n'), crlf


def write(results):
    """Writes (path, text, crlf, expected blob or its beginning) only if every blob is the expected one."""
    ok = all(blob(text).startswith(want) for _, text, _, want in results)
    for path, text, crlf, want in results:
        if ok:
            with open(path, 'wb') as f:
                f.write((text.replace('\n', '\r\n') if crlf else text).encode('utf-8'))
        print(f"{'ok ' if blob(text).startswith(want) else 'BAD'} {blob(text)} {'' if ok else 'NOT WRITTEN '}{path}")
    return ok


def blob(text):
    b = text.encode('utf-8')
    return hashlib.sha1(b'blob %d\0' % len(b) + b).hexdigest()


def swap(path, pairs):
    text, crlf = load(path)
    for name, old, new in pairs:
        if text.count(old) != 1:
            sys.exit(f'BAD {name}: old text found {text.count(old)} times in {path}; nothing written')
        text = text.replace(old, new)
    return text, crlf


def files(plan):
    found = re.findall(r'^#### F-\d+ `([^`]+)`\n+```kotlin\n(.*?)^```$', load(plan)[0], re.S | re.M)
    if [p for p, _ in found] != list(NEW) or any(os.path.exists(p) for p in NEW):
        sys.exit('BAD the plan does not hold exactly F-1 to F-3, or one of them exists already; nothing written')
    return write([(path, text, False, NEW[path]) for path, text in found])


def apply(plan, part):
    found = re.findall(r'^#### (E-\d+) (Fetcher|Prefs|SkipTest) part (\d)[^\n]*\n+old:\n```\w+\n(.*?)^```\nnew:\n```\w+\n(.*?)^```$',
                       load(plan)[0], re.S | re.M)
    if [e[0] for e in found] != [f'E-{i}' for i in range(1, 11)]:
        sys.exit('BAD the plan does not hold exactly E-1 to E-10; nothing written')
    done = {}
    for name, path in NAMES.items():
        pairs = [(i, old, new) for i, f, p, old, new in found if f == name and p == part]
        if pairs:
            done[path] = swap(path, pairs)
    want = dict(zip((FE, PR, IT), BLOBS[{'1': 'part1', '2': 'fixed', '3': 'end'}[part]]))
    return write([(path, text, crlf, want[path]) for path, (text, crlf) in done.items()])


def text(mode):
    bad = 0
    for path, want in zip((FE, PR, IT), BLOBS[mode]):
        got = blob(load(path)[0])
        bad += got != want
        print(f"{'ok ' if got == want else 'BAD'} blob={got[:8]} expected={want[:8]} {path}")
    for name, path, needle, *counts in ANCHORS:
        n, want = load(path)[0].count(needle), counts[{'start': 0, 'red': 0, 'part1': 1, 'fixed': 2, 'end': 2}[mode]]
        bad += n != want
        print(f"{'ok ' if n == want else 'BAD'} {name} found={n} expected={want} {path}")
    for path, want in NEW.items():
        got = blob(load(path)[0]) if os.path.isfile(path) else 'absent'
        fine = got == ('absent' if mode == 'start' else want)
        bad += not fine
        print(f"{'ok ' if fine else 'BAD'} {got[:8]} {path}")
    print(f'RESULT mode={mode} mismatches={bad}')
    return bad == 0


def inject(name):
    path, old, new = INJ[name]
    if blob(load(path)[0]) != BLOBS['fixed'][(FE, PR).index(path)]:
        sys.exit(f'BAD {path} is not the fixed file; nothing written')
    got, crlf = swap(path, [(name, old, new)])
    return write([(path, got, crlf, INJ_BLOBS[name])])


def kind(message):
    """The leading words of a failure: 'missing', 'unexpected', 'expected to be empty', 'SMS queries', ..."""
    first = re.sub(r'^[\w$]+(\.[\w$]+)+: ', '', message).split(' / ')[0]
    return re.split(r'[(:\[]', first)[0].strip()


def recording(name):
    """-> (every case, {failing case: leading words of its recorded message})"""
    rows = [l.split() for l in load(f'{REC}{name}-cases.txt')[0].split('\n') if l.startswith('com.') and '#' in l]
    said = dict(l.split(' :: ', 1) for l in load(f'{REC}{name}-message.txt')[0].split('\n') if ' :: ' in l)
    return {r[0] for r in rows}, {r[0]: kind(said[r[0].split('#')[1]]) for r in rows if r[1] in ('FAIL', 'ERROR')}


def expect(run):
    names = recording(run)[1] if run.startswith('M-L') else SETS[run]
    print(f'expected failing set ({len(names)}): ' + ', '.join(sorted(n.rsplit('.', 1)[-1] for n in names)))
    return True


def failing(results, classes):
    """-> ({failed case: message}, every case, disturbances)"""
    failed, seen, odd = {}, set(), set()
    for cls in classes:
        path = os.path.join(results, f'TEST-{cls}.xml')
        if not os.path.isfile(path):
            odd.add(f'no result file: {cls}')
            continue
        for tc in ET.parse(path).getroot().iter('testcase'):
            key = f"{cls}#{tc.get('name')}"
            seen.add(key)
            if tc.find('skipped') is not None:
                odd.add(f'skipped: {key}')
            el = next((e for e in (tc.find('failure'), tc.find('error')) if e is not None), None)
            if el is not None:
                failed[key] = ' / '.join((el.get('message') or '').split('\n'))
                print(f"FAIL {key} [{el.get('type')}] {failed[key][:400]}")
    return failed, seen, odd


def elsewhere(run, results, classes):
    """The classes that ran besides [classes]: none may have a failing test. -> disturbances"""
    rest = sorted(set(f[5:-4] for f in os.listdir(results) if re.fullmatch(r'TEST-.*\.xml', f)) - set(classes)) if os.path.isdir(results) else []
    failed, seen, odd = failing(results, rest)
    skips = sum(o.startswith('skipped: ') for o in odd)
    print(f"{'BAD' if failed else 'ok '} other classes={len(rest)} tests={len(seen)} failed={len(failed)} skipped={skips}")
    bad = {f'failed in another class: {k}' for k in failed}
    if run == 'SUITE' and (len(seen) + len(ALL), skips) != SUITE:
        bad.add(f'the whole suite has {len(seen) + len(ALL)} tests, {skips} skipped, not {SUITE[0]} and {SUITE[1]}')
    return bad


def compare(run, seen, every, failed, want, wrong, odd):
    passed = want - failed
    other = (('disturbed', odd), ('not run', every - seen), ('unknown', seen - every),
             ('failed, not expected', failed - want), ('failed for another reason', wrong))
    for label, names in other + (('expected to fail, passed', passed),):
        for n in sorted(names):
            print(f'BAD {label}: {n}')
    sound = not any(names for _, names in other)
    end = 'matches' if sound and not passed else 'SURVIVED' if sound and run in INJ else 'DOES NOT MATCH'
    print(f'RESULT run={run} cases={len(seen)} failed={len(failed)} expected={len(want)} {end}')
    return end == 'matches'


def cases(run, results):
    classes = ['com.zegoggles.smssync.service.' + c for c in ('SmsProviderFaultsTest', 'UpgradeSeedLockTest')]
    failed, seen, odd = failing(results, classes)
    odd |= elsewhere(run, results, classes)
    short = {k.split('#')[1]: v for k, v in failed.items()}
    wrong = {n for n, m in short.items() if n in SETS[run] and WHY[run][n] not in m}
    return compare(run, {k.split('#')[1] for k in seen}, ALL, set(short), SETS[run], wrong, odd)


def recorded(name, results):
    every, want = recording(name)
    classes = sorted({k.split('#')[0] for k in every})
    failed, seen, odd = failing(results, classes)
    odd |= elsewhere(name, results, classes)
    wrong = {n for n, m in failed.items() if n in want and kind(m) != want[n]}
    return compare(name, seen, every, set(failed), set(want), wrong, odd)


def following():
    log = load(LOG)[0]
    verdict = {}
    for part in re.split(r'^### ', log, flags=re.M)[1:]:
        found = re.search(r'^- verdict: (detected|survived|not conclusive)', part, re.M)
        verdict[part.split(' APPLYING ')[0]] = found.group(1) if found else 'none'
    count = lambda v: sum(x == v for x in verdict.values())
    print(f"applied={len(verdict)} restored={len(re.findall('^- restored: ', log, re.M))} detected={count('detected')} "
          f"survived={count('survived')} not-conclusive={count('not conclusive')} no-verdict={count('none')}")
    due = [i for i in INJ if 'detected' not in (verdict.get(i), verdict.get(i + '-r2'))]
    print(f"next={due[0] if due else 'none: go to I7'}")
    return True


if __name__ == '__main__':
    a = sys.argv[1:]
    here = (len(a) == 2 and a[0] == 'files' and files, len(a) == 3 and a[0] == 'apply' and a[2] in ('1', '2', '3') and apply,
            len(a) == 2 and a[0] == 'text' and a[1] in BLOBS and text, len(a) == 2 and a[0] == 'inject' and a[1] in INJ and inject,
            len(a) == 2 and a[0] == 'expect' and (a[1] in SETS or a[1] in INJ) and expect,
            a == ['next'] and following,
            len(a) == 3 and a[0] == 'cases' and a[1] in SETS and cases,
            len(a) == 3 and a[0] == 'recorded' and a[1] in INJ and a[1].startswith('M-L') and recorded)
    run = next((f for f in here if f), None)
    if run is None:
        sys.exit(__doc__)
    sys.exit(0 if run(*a[1:]) else 1)
```

#### T-2 `sdlc/artifacts/build/sprints/sprint-025/U-082/evidence/tools/u082_inject.sh`

```bash
#!/usr/bin/env bash
# U-082: one failure injection, start to end. From the repository root, one id per call:
#   WORK=<work folder> bash sdlc/artifacts/build/sprints/sprint-025/U-082/evidence/tools/u082_inject.sh <id> [r2]
# Order: clean check, write-ahead entry, edit, one Gradle run, restore at once, proof, comparison, verdict.
# "r2" after the id: the one repeat the decision table allows, as its own entry <id>-r2.
# "restore" as the only argument puts the fixed files back (after an interrupted call) and proves it.
set -u
unset MSYS_NO_PATHCONV
id=${1:?id or restore}; run=$id${2:+-$2}; : "${WORK:?}"
U=sdlc/artifacts/build/sprints/sprint-025/U-082/evidence
LOG=$U/mutation-log.md; TOOL=$U/tools/u082.py
SAN=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools/sanitize.py
R=app/build/test-results/testDebugUnitTest
FE=app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java
PR=app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java
P=com.zegoggles.smssync
now() { date -u +%Y-%m-%dT%H:%M:%SZ; }
stop() { echo "STOP $run: $*"; exit 1; }
clean() { sha256sum -c --quiet "$WORK/pristine.sha256" && [ "$(git status --porcelain -- app/src/main)" = " M $PR"$'\n'" M $FE" ]; }
restore() {
  cp "$WORK/pristine/BackupItemsFetcher.java" "$FE" && cp "$WORK/pristine/DataTypePreferences.java" "$PR" && clean || return 1
  echo "- restored: $(now) sha-exit=0, porcelain as before" >> "$LOG"
}
refused() { grep -nE 'HTTP[^ ]* (403|429)|status code (403|429)|Too Many Requests|Could not (GET|HEAD)|[Rr]ate.?limit' "$1"; }
entries() { echo "$(grep -c '^### .* APPLYING ' "$LOG") $(grep -c '^- restored: ' "$LOG")"; }
[ -f "$LOG" ] && [ -f "$WORK/pristine.sha256" ] || stop "no log or no pristine copies (step I4)"
read -r applied restored <<< "$(entries)"
if [ "$id" = restore ]; then
  [ "$applied" -eq $((restored + 1)) ] || stop "no open entry ($applied applied, $restored restored)"
  restore || stop "RESTORE FAILED: recovery note of the log"
  echo "restored"; exit 0
fi
case ${2:-} in ''|r2) ;; *) stop "the second argument can only be r2" ;; esac
case $id in
  M-F*) mode=cases; T="--tests $P.service.SmsProviderFaultsTest --tests $P.service.UpgradeSeedLockTest" ;;
  M-L*) mode=recorded; T="--tests $P.service.LateVisibleSmsRegressionTest --tests $P.service.LateVisibleSmsBackupTest --tests $P.service.LateVisibleSmsSkipResetRestoreTest --tests $P.service.BackupQueryBuilderWindowTest --tests $P.preferences.SmsBackupWindowTest" ;;
  *) stop "unknown id" ;;
esac
[ "$applied" -eq "$restored" ] || stop "an entry is open ($applied applied, $restored restored)"
! grep -q "^### $run APPLYING " "$LOG" || stop "$run has an entry already; nothing done"
clean || stop "not clean before the injection; nothing done"
expected=$(python -I -X utf8 "$TOOL" expect "$id") || stop "no expected set; nothing done"
{ echo; echo "### $run APPLYING $(now)"; echo "- $expected"; } >> "$LOG"
if python -I -X utf8 "$TOOL" inject "$id" > "$WORK/logs/$run-edit.log" 2>&1; then
  rm -rf app/build/test-results/testDebugUnitTest
  # shellcheck disable=SC2086
  ./gradlew --console=plain :app:testDebugUnitTest $T > "$WORK/logs/$run.log" 2>&1; g=$?
  echo "exit=$g" >> "$WORK/logs/$run.log"
else
  g=none
fi
restore || stop "RESTORE FAILED: recovery note of the log; nothing else runs"
cat "$WORK/logs/$run-edit.log"
echo "- edit: $(tail -n 1 "$WORK/logs/$run-edit.log" | tr -d '\r'); Gradle exit=$g" >> "$LOG"
v="not conclusive"; reason="the failing set or a reason does not match"
if [ "$g" = none ]; then
  reason="the edit was refused or gave another blob"
elif refused "$WORK/logs/$run.log"; then
  reason="refusal=YES, a repository refused: row D12, the session ends"
else
  python -I -X utf8 "$TOOL" "$mode" "$id" "$R" > "$WORK/logs/$run-cases.log" 2>&1
  last=$(tail -n 1 "$WORK/logs/$run-cases.log" | tr -d '\r')
  echo "- $last" >> "$LOG"; echo "$last"
  mkdir -p "$U/mutations"
  if ! python -I -X utf8 "$SAN" "$WORK/logs/$run-cases.log" "$U/mutations/$run.txt"; then reason="sanitize refused: row D14"
  else
    case "$g $last" in
      "1 RESULT "*" matches") v=detected ;;
      *" SURVIVED") v=survived; reason="the run is sound and a test that should have failed passed: row D10a" ;;
    esac
  fi
fi
echo "- verdict: $v" >> "$LOG"; echo "verdict: $v"
[ "$v" = detected ] || stop "$reason"
```

## 4. Steps

### 4.0 Conventions: this block opens every shell call

```bash
unset MSYS_NO_PATHCONV          # from the repository root, in every call; shell state does not persist
W=sdlc/artifacts/build/sprints/sprint-025/U-082; E=$W/evidence; TL=$E/tools; ML=$E/mutation-log.md
T=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools          # read-only: sanitize.py, junit_totals.py, jacoco_pkgs.py
U69T=sdlc/artifacts/build/sprints/sprint-024/U-069/evidence/tools       # read-only: jacoco_classes.py
R=app/build/test-results/testDebugUnitTest; JX=app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml
MS=app/src/main/java/com/zegoggles/smssync; TS=app/src/test/java/com/zegoggles/smssync/service
FE=$MS/service/BackupItemsFetcher.java; PR=$MS/preferences/DataTypePreferences.java
P=com.zegoggles.smssync.service; NEW="--tests $P.SmsProviderFaultsTest --tests $P.UpgradeSeedLockTest"
REG="--tests $P.LateVisibleSmsBackupTest --tests $P.LateVisibleSmsRegressionTest --tests $P.LateVisibleSmsSkipResetRestoreTest --tests $P.LateVisibleSmsOverlapAndGuardsTest --tests $P.BackupQueryBuilderWindowTest --tests $P.SmsBackupRecordSizeTest --tests $P.SmsBinaryColumnTest --tests $P.BackupItemsFetcherTest --tests $P.BackupQueryBuilderTest --tests $P.BulkFetcherTest --tests $P.BackupCursorsTest --tests $P.BackupWorkerWatermarkTest --tests $P.BackupWorkerIntegrationTest --tests $P.AutoBackupOffRunTest --tests $P.BackupWorkerRetryCapTest --tests com.zegoggles.smssync.preferences.SmsBackupWindowTest"   # the first run of I3 only (done); since Amendment A4 I3 runs the whole suite
WORK="<the work folder the orchestrator's brief names>"   # one folder for all sessions: raw logs, pristine copies, start.txt; never chosen by the developer, never named in a repository file
L=$WORK/logs; START=$(cat "$WORK/start.txt" 2>/dev/null)   # written at I0 step 3
u82() { python -I -X utf8 $TL/u082.py "$@"; }
ref() { if grep -nE 'HTTP[^ ]* (403|429)|status code (403|429)|Too Many Requests|Could not (GET|HEAD)|[Rr]ate.?limit' "$1"; then echo "refusal=YES: row D12, the session ends"; return 1; else echo "refusal=none"; fi; }
gate() { rm -rf app/build/test-results/testDebugUnitTest app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml; ./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport > "$L/$1.log" 2>&1; echo "exit=$?" >> "$L/$1.log"; tail -n 1 "$L/$1.log"; ref "$L/$1.log"; }
tests() { local n=$1; shift; rm -rf app/build/test-results/testDebugUnitTest; ./gradlew --console=plain :app:testDebugUnitTest "$@" > "$L/$n.log" 2>&1; echo "exit=$?" >> "$L/$n.log"; tail -n 1 "$L/$n.log"; ref "$L/$n.log"; }
san() { [ -s "$1" ] || { echo "san: no input $1"; return 1; }; rm -f "$2"; python -I -X utf8 $T/sanitize.py "$@"; echo "san-exit=$?"; }
judge() { local w=exit=1 g; case $1 in GREEN|SUITE) w=exit=0;; esac; g=$(tail -n 1 "$L/$2.log"); u82 cases "$1" $R > "$L/$2-cases.log"; echo "cases-exit=$?" >> "$L/$2-cases.log"
  if [ "$g" = "$w" ] && grep -q '^cases-exit=0$' "$L/$2-cases.log"; then echo "judged: OK (Gradle $g)"; else echo "judged: NOT OK (Gradle $g, wanted $w)"; fi >> "$L/$2-cases.log"; san "$L/$2-cases.log" "$E/$2.txt"; grep -E '^(BAD|ok  other|RESULT|judged)' "$L/$2-cases.log"; }
GF='^(BUILD |FAILURE|> Task :app:(assemble|test|jacoco|lintVital|compile)|exit=)|tests completed|FAILED$|^e: |error:'
```

- **Only `judged: OK` is a good end of `judge`;** "matches" alone speaks of the tests, not of Gradle's exit code. `tests <name>` without classes runs the whole unit-test suite. `$NEW` is written without quotes. `gate` runs at I0 and I7 only; its log goes through `san` with `--grep "$GF"`. Both delete the old results first, so a result file is always from that run. The removed paths are written out: a harness may refuse a removal whose target is a variable.
- **No Gradle command with `--refresh-dependencies` or `--write-verification-metadata`, ever** (rulings 136 and 138). After every run `ref` searches the log for a repository's refusal, and the injection script does the same; anything but `refusal=none` ends the session at once (D12).
  A bare `403` is no refusal: a stack trace holds lines such as `SandboxTestRunner.java:403`, and `ref` does not match them.
- **The work folder is the one the orchestrator's brief names** (ruling 133), the same for all sessions. A brief without one: ask, start nothing (D16).
- **The framework's hooks change files while the session runs:** the front matter of the story file, this story's row in the sprint plan, `sdlc/.skill-context.json`. They are not the developer's, are never edited back or staged, and are no unclean tree. Every `git status` of this plan
  names `app`, `app/src/main`, `k9mail-vendored`, `gradle` or the build files, so none trips on them (D15).
- **No step compares APK hashes:** the debug APK is not byte-reproducible since U-076, and this plan never reads one. **There is no device step** (AC-15: "not run: not reachable").
- One Gradle run at a time, in the foreground, tool timeout 600000 ms. If the harness moves it to the background, wait for the
  notice and start nothing else. A log whose last line is not `exit=<n>` is a cut-off run (D9).
- Git's warning "LF will be replaced by CRLF" is expected and harmless.

### I0 — Start state and baseline (1 Gradle run)

1. `grep -c "ruling 132" sdlc/artifacts/build/sprints/sprint-025/U-082-late-visible-sms-look-back-robustness.md` prints 1 or more: the story carries the ruling
   on SC-1 (D1).
2. `mkdir -p "$L" "$WORK/pristine" $E/mutations $TL`, then write the two tools from this plan:
```bash
python -I -X utf8 -c "
import re, sys
t = open(sys.argv[1], encoding='utf-8', newline='').read().replace('\r\n', '\n')
for p, b in re.findall(r'^#### T-\d \x60([^\x60]+)\x60\n+\x60{3}\w+\n(.*?)^\x60{3}$', t, re.S | re.M):
    open(p, 'wb').write(b.encode()); print(p)
" $W/plan.md
git hash-object --no-filters $TL/u082.py $TL/u082_inject.sh; bash -n $TL/u082_inject.sh; echo "syntax-exit=$?"
```
   Expected: two paths, the two blobs of 3.3, `syntax-exit=0` (D4).
3. Run, then `san "$L/I0-start.log" $E/I0-start.txt; cat $E/I0-start.txt`:
   ```bash
   git rev-parse HEAD > "$WORK/start.txt"
   { date -u +%Y-%m-%dT%H:%M:%SZ; git rev-parse HEAD; git merge-base --is-ancestor f1c0c52e HEAD; echo "plan-head-ancestor-exit=$?"
   for s in 071 072 074 076 077 078 079 081 083; do for g in $(git ls-files "sdlc/artifacts/build/sprints/sprint-025/U-$s-*.md"); do echo "U-$s $(git show "HEAD:$g" | grep -m1 '^status')"; done; done
   git diff --name-only b39a3970 HEAD -- $FE $PR $MS/service/BackupQueryBuilder.java; echo "three-files-end"
   git status --porcelain --untracked-files=all -- app k9mail-vendored build.gradle settings.gradle gradle; echo "porcelain-end"
   u82 text start; echo "text-exit=$?"
   git grep -h "@Test" HEAD -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"
   ./gradlew --status; } > "$L/I0-start.log" 2>&1
   ```
   Expected: `plan-head-ancestor-exit=0`; nine times `status: done`; nothing before
   `three-files-end` and `porcelain-end`; `RESULT mode=start mismatches=0`, `text-exit=0`; the count, recorded as `C0` (**977** at `f1c0c52e`; another number means a commit under `app` this plan does not know: D1); no
   daemon `BUSY` (`IDLE` is normal). `START` is the printed commit. Rows D1 to D3. `--status` is not counted as a run.
4. `gate I0-gate`, then
   ```bash
   san "$L/I0-gate.log" $E/I0-gate.txt --grep "$GF"
   python -I -X utf8 $T/junit_totals.py $R > $E/I0-junit-totals.txt; python -I -X utf8 $T/jacoco_pkgs.py $JX > $E/I0-jacoco-packages.txt
   for k in service preferences; do python -I -X utf8 $U69T/jacoco_classes.py $JX com/zegoggles/smssync/$k; done > "$L/I0-classes.log"
   grep -E '\.(BackupItemsFetcher|DataTypePreferences|CredentialMigrationGate)[ $]|^PACKAGE' "$L/I0-classes.log" > $E/I0-classes.txt; cat $E/I0-junit-totals.txt $E/I0-classes.txt
   ```
   Expected `exit=0`, `refusal=none`, `failures=0 errors=0`; record `T0` and `S0` (977 and 2 in U-083's last gate) and the missed lines `F0` of `BackupItemsFetcher` and `P0` of `DataTypePreferences` (3 and 13 in the report of 2026-12-23). Row D5.
5. **Begin `$W/implementation-log.md` now, not at the end:** `START`, `C0`, `T0`, `S0`, `F0`, `P0`, and a section "Hand-over" (section 10), which is brought up to date after every finished step.

### I1 — Tests first (1 run)

`u82 files $W/plan.md` → three `ok` lines; `u82 text red | tail -n 1` → `mismatches=0` (D4). `git status --porcelain --untracked-files=all -- app` lists exactly the three files as
`??`. `tests I1-red $NEW`, expected `exit=1`; `judge RED I1-red`. Expected `RESULT run=RED cases=18 failed=16 expected=16 matches`, `cases-exit=0`: 16 red, 2 guards
passing, each failure with the reason of 5.1. Row D6. No production file has been edited.

### I2 — Part 1: failed queries (1 run)

`u82 apply $W/plan.md 1` → two `ok` lines; `u82 text part1 | tail -n 1` → `mismatches=0` (D4). `tests I2-part1 $NEW`, expected `exit=1`;
`judge PART1 I2-part1` → `failed=4 expected=4 matches`: only the four cursor tests still fail. Row D7.

### I3 — Part 2: cursors, the one existing test, and the whole suite (2 runs: 1 made, 1 to come)

**Done in session 1.** `u82 apply $W/plan.md 2`; `u82 text fixed` `mismatches=0`; the numstat of section 3; evidence `I3-checks.txt`. The run `I3-green` (`$NEW $REG`) ended with `exit=1`: 163 tests, one failure, the test of ruling 173. Its evidence, `I3-green.txt` and `I3-regression-failure.txt`, stays as it is and is not written again.

**Continue here (session 2),** after block 4.0:
1. `$START` is `91faada18948939ee7ffa325c22b8d2592512861`, as in the log; `git log --oneline $START..HEAD -- app k9mail-vendored build.gradle settings.gradle gradle` prints nothing (D13). Commits of documents in between are no matter.
2. **The tools again:** the command of I0 step 2 (without its `mkdir`); the two blobs of 3.3, `syntax-exit=0` (D4). It overwrites the older `u082.py`.
3. `u82 text fixed | tail -n 1` → `RESULT mode=fixed mismatches=0`: the tree is as session 1 left it. Anything else: D8.
4. `u82 apply $W/plan.md 3; echo "apply-exit=$?"` → one `ok` line with `2572525b…`, `apply-exit=0` (D4). Then, and `san "$L/I3-e10.log" $E/I3-e10-checks.txt; cat $E/I3-e10-checks.txt`:
   ```bash
   { u82 text end; echo "text-exit=$?"; git diff --numstat $START -- app; git diff --name-status $START -- app/src/test; git status --porcelain --untracked-files=all -- app; } > "$L/I3-e10.log" 2>&1
   ```
   Expected `mismatches=0`, `text-exit=0`; `14 0`, `96 24` and `4 1`; exactly one `M` under `app/src/test`, `BackupWorkerIntegrationTest.kt`; three ` M` and three `??` (D8).
5. **The whole suite on the fix:** `tests I3-suite` (expected `exit=0`), `judge SUITE I3-suite`. Expected `ok  other classes=101 tests=977 failed=0 skipped=2`, `RESULT run=SUITE cases=18 failed=0 expected=0 matches`, `judged: OK (Gradle exit=0)`; then
   `python -I -X utf8 $T/junit_totals.py $R >> $E/I3-suite.txt; tail -n 1 $E/I3-suite.txt` → `files=103 tests=995 failures=0 errors=0 skipped=2`. Row D7: **a second existing test that fails is a stop for the orchestrator, not a further exception.**
6. The log: section 10.3.

### I4 — Pristine copies and the log's header (0 runs); end of session 2

```bash
cp $FE $PR "$WORK/pristine/" && sha256sum $FE $PR > "$WORK/pristine.sha256"; cat "$WORK/pristine.sha256"
git hash-object -w $FE $PR; git ls-files --eol $FE $PR
```
Write `$ML` with: the protocol in one sentence (3.3, T-2), the two blobs, the
line endings, and the recovery note: "An entry with `APPLYING` and without `- restored:` means nothing else runs until
`WORK=… bash $TL/u082_inject.sh restore` prints `restored`. If the copies are lost: `git cat-file --filters --path=<file> <blob> >
<file>` (for a file shown as `w/lf`: `git cat-file blob <blob> > <file>`), then `sha256sum -c`. Never `git checkout` or
`git restore`: they would remove the fix." Neither `### ` nor a line starting `- restored: ` may occur in the header.
Then add `START` and the two sha256 lines as they are, because the resume check reads them from there:
```bash
{ echo; echo "START=$START"; cat "$WORK/pristine.sha256"; } >> $ML; grep -cE '^START=[0-9a-f]{40}$|^[0-9a-f]{64} [ *]app/src/main/' $ML      # 3
u82 next                                                                                       # applied=0 restored=0 …, next=M-F1
```

**Hand-over point.** Session 2 ends here with the fix in the working tree, the whole suite green, no injection applied, and the section "Hand-over" written (section 10).

### I5 — This story's thirteen injections (13 runs)

**Resume check**, at the start of session 3 and of every later one (4.0 first):
```bash
resume() {
  [ -d "${WORK:?}" ] || echo "work folder lost: made again"
  mkdir -p "$WORK/logs" "$WORK/pristine" || return 1
  [ -w "$ML" ] || { echo "STOP: the log is missing or not writable"; return 1; }
  grep -E '^[0-9a-f]{64} [ *]app/src/main/' "$ML" > "$WORK/pristine.sha256"
  [ "$(wc -l < "$WORK/pristine.sha256")" -eq 2 ] || { echo "STOP: the log does not hold the two sha256 lines"; return 1; }
  sed -n 's/^START=//p' "$ML" > "$WORK/start.txt"; START=$(cat "$WORK/start.txt")
  [ "${#START}" -eq 40 ] || { echo "STOP: the log does not hold START"; return 1; }
  sha256sum -c --quiet "$WORK/pristine.sha256" || { echo "STOP: the tree is not the fixed one"; return 1; }
  cp "$FE" "$PR" "$WORK/pristine/" || return 1
  echo "resume-ok applied=$(grep -c '^### .* APPLYING ' "$ML") restored=$(grep -c '^- restored: ' "$ML")"
}
resume; u82 text end | tail -n 1; u82 next
git log --oneline $START..HEAD -- app k9mail-vendored build.gradle settings.gradle gradle; echo "commits-end"
```
Expected: `resume-ok` with two equal numbers (0 and 0 before the first injection), `mismatches=0`, the next id, nothing before `commits-end`; `$START` is the one of the implementation log. The copies are taken from the tree
only after the tree has passed the recorded sha256 values. Otherwise:
- **The work folder is lost:** `resume` makes it again, under the same name, from the log and the proven tree, and the work goes on. The raw logs are gone; the evidence is the
  sanitised files in `$E`, and no run is repeated for them. The log of the story says so.
- **`STOP: the tree is not the fixed one`:** an injection is still in place. If the pristine copies exist: `WORK=$WORK bash $TL/u082_inject.sh restore`. If they are
  lost: the recovery note's `git cat-file` commands with the blobs in the log. Then `resume` again.
- **`resume-ok` with unequal numbers:** the files are right but an entry is open: `WORK=$WORK bash $TL/u082_inject.sh restore` closes it. That entry has no verdict, so `u82 next` names the id again: its new run is `… <id> r2`, after the report of D9.
- Any other `STOP`, or a commit listed: stop and report (D9, D13).

Then, one call per id, in table order: `WORK=$WORK bash $TL/u082_inject.sh M-F1` … `M-F13`; **`u82 next` always names the next one.** Expected:
an `ok` line with the blob, `RESULT run=<id> … matches`, `written <n> lines`, `verdict: detected`, exit 0. The script writes the entry before the edit, runs Gradle once, restores directly
afterwards and proves it, then searches for a refusal and compares. Verdicts:
- `detected`: Gradle ended with 1, exactly the tests of the table failed, each for the reason in `WHY` (T-1).
- `survived`: the run was sound, and a test that should have failed passed. A finding about the tests: recorded, nothing is adjusted (D10a).
- `not conclusive`: anything else (another test failed, another reason, a class did not run, a skip, a refusal). The run shows nothing (D10 to D12).

| Id | The one change (exact text: `INJ` in T-1) | Blob while applied | Failing set (exact) |
|----|-------------------------------------------|--------------------|---------------------|
| M-F1 | the failed upgrade seeding stores an empty seed and looks back | `9097a17b…` | `failedSeed_upgrade_noCursor`, `…_exception` |
| M-F2 | Skip's seed query through `performQuery` | `5ccdd664…` | `failedSeed_skip` ×2 |
| M-F3 | Skip's newest-date query through `performQuery` | `f855e34f…` | `failedNewest_skip` ×2 |
| M-F4 | an empty newest-date result is a failure | `9aa3c27b…` | `emptyPhone_skip` |
| M-F5 | after a failed window query the forward rows are taken | `f72ef5fb…` | `failedWindow_nothingPassedOver` ×2 |
| M-F6 | the marker is not looked for again (`Prefs`) | `c1d61e83…` | `overlappingUpgradeSeeding_lateSmsUploaded`, `markerLookedForAgain_anotherBackupsWriteWaitsForTheSeeding` |
| M-F7 | `SQLiteException` of the newest date gives -1 | `a55034ed…` | `binaryNewestDate_skip`, `realBinaryNewestDate_skip` |
| M-F8 | the window cursor is not closed on an exception | `e2e026ac…` | `lateException_window`, `lateException_forward` |
| M-F9 | the forward cursor is not closed on an exception | `219c6f81…` | the same two |
| M-F10 | the full loop over the forward rows | `2f8908a3…` | `forwardRowsNotRead` ×2 |
| M-F11 | no Skip warning | `c55a5548…` | `failedSeed_skip` ×2, `failedNewest_skip` ×2, `binaryNewestDate_skip`, `realBinaryNewestDate_skip` |
| M-F12 (added) | a failed seeding returns the plain forward query | `a8e7f4f9…` | `failedSeed_upgrade_restoredSmsAboveTheWatermark_notUploaded` |
| M-F13 (added, A2) | the second look and the write without the lock around both (`Prefs`) | `4f237aef…` | `markerLookedForAgain_anotherBackupsWriteWaitsForTheSeeding` |

Each of the 18 tests fails under at least one. M-F1 to M-F11 are the story's rows.

### I6 — Nine of story U-070's mutations again (9 runs)

Same script: `M-L1`, `M-L5`, `M-L15`, `M-L17`, `M-L18a`, `M-L18b`, `M-L19i`, `M-L19ii`, `M-L26`. The run covers U-070's 49 cases, and the failing set
must equal the one U-070 recorded in `sprint-024/U-070/evidence/mutations/<id>-cases.txt` (23, 33, 3, 2, 3, 25, 1, 3 and 1 cases). The reason is compared by the leading words of the message recorded in `<id>-message.txt` ("missing", "expected to be empty", …).

| Id | Why again | Anchor |
|----|-----------|--------|
| M-L1, M-L15 | their lines are rewritten | **re-anchored**, same effect: `lookBack = false`; Skip's seed replaced by an empty set |
| M-L5, M-L17, M-L18a, M-L19i, M-L19ii, M-L26 | their lines stand in the method that is changed | same text (M-L26: four more spaces) |
| M-L18b | the new `Prefs` method reads the marker through the mutated line | same text |

**Not repeated, with the reason.** `Fetcher`: M-L8a, M-L21 (conditions in `getItemsForDataType`, which is not edited).
`Prefs`: M-L8b, M-L10, M-L12a, M-L12b, M-L14a, M-L14b, M-L23, M-L25 (this story only inserts one method; these lines and the methods around
them are byte-equal, each old text still occurs once). `Builder`, `Window`, `BW`, `RestoreWorker.kt`: the other ids; these files are
not edited. **U-079's M-B1 to M-B7** stand in `Window` and `MessageConverter.java`, not edited; the calls into the reader are
the same (`key-…` anchors of T-1), and `SmsBinaryColumnTest` passes in I3.

### I7 — End (1 run)

1. `u82 next`: `applied` and `restored` equal, 22 plus one for each `r2` entry (each named in the implementation log); `detected=22`; `next=none: go to I7`. D8.
2. `gate I7-gate`; evidence as in I0 step 4 (`I7-…`). Expected `exit=0`, `refusal=none`; tests `T0 + 18` (995), failures 0, skipped not above `S0`; and, from `$E/I7-classes.txt`:

   | Coverage | Expected | Judged? |
   |----------|----------|---------|
   | class `BackupItemsFetcher` | 110 lines (89 at the start), at most `F0 + 1` missed | yes, D5 |
   | class `BackupItemsFetcher$QueryFailedException` | 2 lines, 0 missed | yes, D5 |
   | class `DataTypePreferences` | 111 lines (109 at the start: the new method has two), missed `P0` | yes, D5 |
   | package `preferences` | total 549 (547); covered 451 **or** 446 | reported. The five lines that come and go are `CredentialMigrationGate.java:157`, `:164`, `:165`, `:172`, `:173`, of a migration that `App` starts on a background thread (BUG-039, item 3). A difference of 5 that shows in that class's row is the flicker and not this story |
   | package `service` | grows with the 23 lines above and the helper classes of F-1 (it counts test helpers in the package) | reported |
   | package `activity` | 188, 197 or 198 | reported (BUG-039, item 4) |

   One line may be reported as missed although it runs, when a call on it always throws (ruling 120). Row D5.
3. Run, then `san "$L/I7-final.log" $E/I7-final-checks.txt; cat $E/I7-final-checks.txt`:
   ```bash
   { u82 text end; echo "text-exit=$?"; sha256sum -c --quiet "$WORK/pristine.sha256"; echo "sha-exit=$?"
   git status --porcelain --untracked-files=all -- app; git diff --name-only $START -- app/src/main
   git diff --name-status $START -- app/src/test; git diff --numstat $START -- app/src/test; echo "tests-end"
   git diff --name-only $START -- build.gradle app/build.gradle k9mail-vendored settings.gradle gradle sdlc/artifacts/design sdlc/artifacts/requirements; echo "build-end"
   git log --oneline $START..HEAD -- app k9mail-vendored build.gradle settings.gradle gradle; echo "commits-end"
   git grep --untracked -h "@Test" -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"
   git grep -nE "performQuery\(|queryOrFail\(" -- app/src/main; } > "$L/I7-final.log" 2>&1
   ```
   Expected: `mismatches=0`; `sha-exit=0`; ` M` for `$PR`, `$FE` and `BackupWorkerIntegrationTest.kt`, and three `??`; the two production files; **exactly one modified existing test, `BackupWorkerIntegrationTest.kt`, with `4 1`** (ruling 173); nothing between `tests-end` and
   `build-end` and `commits-end`; `C0 + 18` (995); four `performQuery(` lines and six `queryOrFail(` lines. Row D8.
4. Finish the implementation log (begun at I0): the 18 tests with label and criterion (5.1), the counts, the list of IC-2 (5.2), SC-1's ruling, **the section "Runtime Claims" from 10a**, and for
   AC-15: "**not run: not reachable**. A provider failure or a binary date cannot be produced on the emulator with the app's
   own state; it would need another app that writes to, or replaces, the SMS provider."
5. Hygiene, last: `grep -rnE '[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+\.[A-Za-z]{2,}|Users[/\\]|AppData' $W/implementation-log.md $E --include='*.txt' --include='*.md'; echo "scan-exit=$?"` → `scan-exit=1`.

**Gradle runs: 28.** Session 1: I0, I1, I2 and the first run of I3 (4, made). Session 2: the whole suite of I3 (1). Session 3: 13 + 9 + 1 (23). Repeats (`r2`) come on top. The story estimated 17; the nine re-runs, M-F12, M-F13 and the suite of I3 are the
difference, minus one (regression and second green run were one).

## 5. Tests

### 5.1 The 18 tests

| Test | Criterion | Start | Reason of the failure at the start |
|------|-----------|-------|------------------------------------|
| `failedSeed_upgrade_noCursor`, `…_exception` | AC-1 | red | the two SMS below D are uploaded ("unexpected (2)") |
| `failedSeed_upgrade_restoredSmsAboveTheWatermark_notUploaded` | added (2.1) | guard | - |
| `failedSeed_skip_noCursor`, `…_exception` | AC-2 | red | Skip returns `Success` |
| `failedNewest_skip_noCursor`, `…_exception` | AC-2 | red | Skip returns `Success` |
| `emptyPhone_skip` | AC-2 | guard | - |
| `failedWindow_nothingPassedOver_noCursor`, `…_exception` | AC-3 | red | the new SMS is uploaded |
| `overlappingUpgradeSeeding_lateSmsUploaded` | AC-4 | red | "missing (1)": never uploaded |
| `binaryNewestDate_skip` | AC-5 | red | no Skip warning (failure and state are right already) |
| `realBinaryNewestDate_skip` | AC-5, L6, L7 | red | the same, after the assertions on the platform's cursor pass |
| `lateException_window`, `lateException_forward` | AC-6 | red | "window cursor closed" is false |
| `forwardRowsNotRead_nothingLate`, `…_oneLateSms` | AC-7 | red | 100 moves against 10; the assertions on rows, order and limit before it pass |
| `markerLookedForAgain_anotherBackupsWriteWaitsForTheSeeding` (`UpgradeSeedLockTest`) | added (A2): AC-4, the word "lock" of item 2 d | red | "no second look": the start code never looks again after the query |

16 red, 2 guards. The story names ten tests; the null and the exception case are separate tests here, so that one cannot hide the
other, and four are added (the restored row, the real database, the split of AC-7, the lock). In the `…_exception` tests the exception's text
quotes an address and a message, so the check that neither reaches the log or the failure reason can fail.

**Toolchain** (read again for Amendment A2; L13). F-1 to F-3 compile with Kotlin 2.4.21 against API 37, Robolectric 4.18.1, Truth 1.4.5, WorkManager 2.9.1 and the present test classes, without a warning on them. `RuntimeEnvironment.application`, `ShadowLog.LogItem` and `ShadowContentResolver.registerProviderInternal` are
used by existing tests in the same way. That Robolectric 4.18.1 gives a real SQLite cursor for a binary cell is shown by U-079's database test, green in every gate since the raise; `getLong` on it is open until I1 (L6). No new test uses a Mockito mock. Truth's words in `WHY` are those Truth 1.4.5 prints (S22).

### 5.2 Who treats a failure how (IC-2)

`queryOrFail`: upgrade seed (no marker, no look-back), window (no SMS), Skip's newest date and seed (`Failure`), and `performQuery`
itself. `performQuery`: `getItemsForDataType` (first run, MMS, call log), the forward query, `getMostRecentTimestamp` (Skip for MMS and call
log): "nothing found", as today.

### 5.3 Every existing test that could meet the changed queries (Amendment A4)

Searched at `91faada1` in `app/src/test`: every use of Skip, of the fetcher, of a worker that is built or scheduled, and every registered provider. The fix changes an outcome only for Skip, and for a run **above a stored watermark**, when an SMS query gives no cursor or throws; a run without a watermark goes the old way. "Ran" = passed in the run of 2026-12-24 on the fix.

| Test class | Reaches the changed queries? | Affected? |
|------------|------------------------------|-----------|
| `BackupWorkerIntegrationTest` | Skip, without a provider | **Yes, one test:** E-10. `doWork_noData_returnsSuccess` has no provider either, but no watermark; the other six never query (ran) |
| `BackupWorkerForegroundTest` | Skip (`skip_foregroundRefused_sameOutcomeAsAllowed`, `userStartedTypes_requestForegroundOnce`) and whole backups | No: `LateSmsHarness` registers `sms`, with one SMS. The refused Skip runs after the watermark was set back to -1, on the same provider. Not run yet |
| `BackupWorkerCancelledRunTest` | Whole backups | No: `LateSmsHarness`, four SMS; first runs without a watermark. Its tests want no warning, and the fix adds none when no query fails. Not run yet |
| `AutoBackupOffRunTest`, `BackupWorkerRetryCapTest`, `SmsBinaryColumnTest`, `SmsBackupRecordSizeTest`, the four `LateVisibleSms…Test` classes | Skip or backups above a watermark | No: `LateSmsHarness`, or a wrapper over its provider (ran) |
| `BackupItemsFetcherTest` | The fetcher over a mock that gives null, throws `SQLiteException` or throws `NullPointerException` | No: its builder is a mock without preferences, so there is no look-back, and `getMostRecentTimestamp` is unchanged (ran) |
| `BulkFetcherTest`, `BackupCursorsTest`, `BackupQueryBuilder…Test`, `SmsBackupWindowTest`, `BackupWorkerWatermarkTest` | A mocked fetcher, cursors, query texts, the record, one method of the worker | No (ran) |
| `BackupWorkerLoopCancellationTest` | `backupCursors` with its own cursor | No: no fetch |
| `BackupWorkerTest`, `WorkManagerSchedulerTest`, `WorkManagerSchedulerRegularBootTest`, `RegularRegistrationTest`, the other two `AutoBackupOff…Test` classes, `BackupTriggerWorkerTest` | They build or schedule `BackupWorker` with `TestableBackupWorkerFactory`, or run a stand-in worker | No: that factory's transport throws before any query, and a stand-in makes none |
| `EncryptionDegradedGateTest` | `startBackup(SKIP)` | No: refused before anything is scheduled |
| The `RestoreWorker…Test` classes | A provider for `sms` of their own | No: a restore uses neither the fetcher nor the new method; the methods of `Prefs` it uses are unchanged |

This is reading, and reading missed one test before. The run `I3-suite` is the proof.

## 6. Criterion-to-Step Map

| Criterion | Met by |
|-----------|--------|
| AC-1 to AC-7 | the tests of 5.1: I1 red or guard, I2 and I3 green; as runtime claims: 10a |
| AC-8 | F-1; the name-status list of I3 step 4 and I7 step 3. "Every other existing test file stays unedited" with the exception of ruling 173 |
| AC-9 | I1: `I1-red.txt` with the reason check |
| AC-10 | I5, `mutation-log.md`; I6 in addition |
| AC-11 | I3 (the whole suite), I7 (gate, name-status list). **With one exception (ruling 173):** the set-up of `doWork_skipTag_executesSkipWithoutConnectingToImap` registers the empty provider its comment speaks of (E-10); no assertion changes. The criterion's "lists added files only" is read as three added files and this one modified |
| AC-12 | I7 step 3; its sentence on `Prefs`: SC-1 |
| AC-13, AC-14 | I0, I7 |
| AC-15 | I7 step 4 |
| IC-1 | 2.2; the gate |
| IC-2 | 5.2; I7 steps 3 and 4 |
| Start conditions 1 to 3 | I0 step 3 and 4 |
| The checklist for runtime claims | 10a; I7 step 4 |
| P-1 to P-4 | L8; L9; L7; 2.4 last row and 2.5 |

## 7. Decision Table

| Row | Observation | What the developer does |
|-----|-------------|-------------------------|
| D1 | The story carries no note of ruling 132; an earlier story not `done`; HEAD not a descendant of `f1c0c52e`; another `C0` than 977; an uncommitted change under the checked paths | Stop and report. Never stash or restore someone else's change |
| D2 | `text start` reports any mismatch, a blob included, or the three files differ from `b39a3970` | Stop and report the output: the planner writes a re-anchoring amendment. The developer adapts nothing |
| D3 | A Gradle daemon is `BUSY` | Start nothing and report. An `IDLE` daemon is not a build in progress |
| D4 | A blob, or a check after `apply` or `files`, differs | Stop and report. `apply` and `files` write nothing when a text or file is not as expected |
| D5 | A gate fails; failures above 0; `S0` above 2; another count than `T0 + 18`; more missed lines in one of the three classes of I7 step 2 than stated there | Except in row D11: stop and report. No floor is lowered. A package figure is reported and never a stop while the gate is green |
| D6 | The red run does not match | Except in row D11: stop and report. A guard that fails or a red test that passes means the analysis is wrong; `realBinaryNewestDate_skip` failing before "Skip warnings" means L6 or L7 is wrong. If **only** `failed for another reason` lines appear and each printed failure states the reason of 5.1 in other words, record it and go on |
| D7 | I2 or I3 does not match: `judged: NOT OK`, or another total than 995 with 2 skipped at I3 | Except in row D11: stop and report. **An existing test that fails in `I3-suite` is a stop for the orchestrator;** ruling 173 covers one test and is not stretched. Never change an assertion. The lock test failing with **"has not arrived"** says nothing about the code: the second thread did not reach the lock within 10 s (a stalled machine). It is a stop as well; whether the run is repeated is the orchestrator's decision |
| D8 | A final check, a hash or the porcelain differs | Stop; `restore` if an entry is open; a gate that ran on that tree is void; report |
| D9 | A log without `exit=`; a killed process; a missing tool | With an open entry first `restore` (after `./gradlew --status` shows no `BUSY` daemon). Then stop and report. No rerun on a guess. A call that was cut off by the 600000 ms limit is this row, and so is a kill during `apply 1`: the two files are written one after the other, and `u82 text` then reports mismatches in every mode |
| D10 | An injection ends `not conclusive`, or `STOP` is printed | If `RESTORE FAILED`: first `sha256sum -c $WORK/pristine.sha256`; if both files are right, only the log could not be written; otherwise the recovery note. Nothing else runs. Then, except in row D11, stop and report with the `BAD` and `FAIL` lines of `$E/mutations/<id>.txt` |
| D10a | An injection ends `survived` | It is already restored. A finding about the tests, not a disturbance: no repeat, no change to a test. Stop and report the injection and the tests that passed; the planner amends |
| D11 | The only extra failures are class-level ones with "Couldn't create lock file" (Robolectric; rulings 118, 122) | The run is not conclusive; run the same step **once** more as its own run and entry: `… u082_inject.sh <id> r2`, or `tests <name>-r2` with `judge <RUN> <name>-r2`, or `gate <name>-r2` with its evidence under that name (`I0-gate-r2.txt`, `I7-gate-r2.txt`; the totals and coverage files are written from the repeat). A second occurrence on the same step: stop. No setting is changed. The final gate must have every class run |
| D12 | Gradle downloads a dependency | Not a stop if verification accepts it. A verification failure is always a stop (ruling 81). **`refusal=YES`** (HTTP 403 or 429 on a request, "Too Many Requests", "Could not GET" or "HEAD", "rate limit"; rulings 136 and 138): the session ends at once. No second run, no other mirror, order, download or proxy, and never `--refresh-dependencies` or `--write-verification-metadata`. The injection script has already restored the files; report the matched lines. A bare `403` in a stack-trace line is no refusal |
| D13 | A code or build commit after `START` | Stop and report |
| D14 | `sanitize.py` refuses, or the scan finds a line | Correct the input file's machine details and repeat; never edit a result by hand |
| D15 | The front matter of the story file, this story's row in the sprint plan or `sdlc/.skill-context.json` changes during the session | The framework's hooks did it (writing the implementation log is one trigger). Leave it, do not stage it, go on; name it in the log |
| D16 | The brief names no work folder | Ask the orchestrator; start nothing |

## 8. Risks

| # | Risk | Likelihood / impact | Mitigation |
|---|------|---------------------|------------|
| R1 | A window query that fails on every run stops SMS backup, with a warning only | Very low / medium | Ruled (Q-2). A failed forward query has always done the same. **What the user sees is not true:** a manual backup shows "Done" and "There were no items to backup."; an automatic one shows nothing. The only trace is the warning in the system log. Handed to BUG-032, item 4, where the decision is the product owner's |
| R2 | A seeding that fails on every run means no look-back at all | Very low / low | A WARN in every run; the state before U-070 |
| R3 | After a failed seeding, every SMS that becomes visible before the run that seeds, and is dated at or below the watermark **of that run**, counts as backed up. The failed run may have raised the watermark, so this includes SMS dated above the old one | Very low / one or a few SMS lost | SC-2, ruling 132; alternative in 2.4 |
| R4 | Failing sets derived wrongly | Low / low | Derived by hand and by running the real test text and production code (S6); D10 |
| R5 | U-070's sets change through the changed method | Low / low | Derived by hand only; D10 stops |
| R6 | Robolectric's database behaves otherwise (L6) | Low / low | U-079's `p1` proves `getString`; D6 |
| R7 | The build toolchain changes something the tests use | Low / medium | 5.1, "Toolchain"; the red run shows it before any edit |
| R9 | A provider that dies between two pages of rows ends the seed or window loop early without an error (2.1, "A short read"): duplicates, or a late SMS lost | Very low / one or a few SMS | Not cured here; item 11 of BUG-031, story U-085 |
| R8 | The injection script fails between edit and restore | Low / medium | Write-ahead entry, `restore`, blobs in the object store; tested with a killed run (S9) |
| R10 | F-3 depends on the second thread reaching the lock. On a machine that stalls for 10 s it does not | Very low / low: one lost run | The test then fails with "has not arrived" and never passes by timing (D7; under M-F13 the verdict is `not conclusive`). The limit of the state itself: `BLOCKED` does not name the monitor. 50 looks in a row, about half a second, exclude a short wait elsewhere (S35), not one of that length |

## 9. Scope Concerns (SC-1 to SC-5 ruled: ruling 132, decision appendix, Record 37; SC-6 ruled: ruling 172, 2026-12-24)

SC-1 to SC-5 are accepted as recommended; the story carries the dated note. The nine re-runs of I6 stay.

| # | Concern | Recommended, and ruled |
|---|---------|--------------------|
| **SC-1** (ruled) | **The story contradicts itself.** AC-12: "In `Prefs` only `seedSmsBackupRecord` and its comment change." AC-11: `LateVisibleSmsOverlapAndGuardsTest` passes unedited. The check inside that method makes its lock test lose 150 of 600 entries (2.2) | Accept the added method `seedSmsBackupRecordUnlessMarked`; `seedSmsBackupRecord` stays unchanged and is still used in production. IC-1 already says "New methods stand beside the old ones". A dated note in the story for QA |
| SC-2 | After a failed seeding, "the first backup after the upgrade" of REQ-020 AC-18 is read as the first one whose seeding works | Accept; BUG-031 (item 2 a) argues the same |
| SC-3 | 17 tests, 12 injections and 26 Gradle runs instead of about 10, 11 and 17. A targeted run took about 50 seconds in U-079 | Accept; I6 can be dropped without touching a criterion |
| SC-4 | M-F1 and M-F5 change the reaction to the failure, not the query call: with a checked exception the direct form does not compile. The effect is the story's | Accept |
| SC-5 | The edits and new files are written by a tool that reads this plan, and the injections by a script, instead of the Edit tool | Accept; every result is checked against a blob |
| **SC-6** (A2; ruled: ruling 172, accepted) | One test, one new test file, one injection and one Gradle run more: 18, 13, 27. No production text changes and no existing or planned test changes | Accept. The claim "under the lock" stands in the story, in the code's comment and in the review's checklist, and without F-3 a version without the lock passes everything. |
| **SC-7** (A2, information) | The story's note of 2026-12-22 says that the short read, the read error in the seed's rows and the marker after a failed seeding go to story U-084. Since ruling 139 they are U-085's | The orchestrator corrects it in the story file, with a dated note on ruling 172, the counts and the work folder; no effect on the build |

## 10. Files, Sessions, Hand-over, Constraints

**For the orchestrator's commit** (the developer commits nothing): `$FE`, `$PR`, `BackupWorkerIntegrationTest.kt` (modified, ruling 173), the three new test files; `$W/implementation-log.md`;
`$E/tools/` (2); `$E/I0-{start,gate,junit-totals,jacoco-packages,classes}.txt`, `I1-red`, `I2-part1`, `I3-checks`, `I3-green`, `I3-regression-failure`, `I3-e10-checks`, `I3-suite`, `I7-{gate,junit-totals,jacoco-packages,classes,final-checks}`; `$E/mutation-log.md`; `$E/mutations/` (22, plus one per repeat).
Not in it: `sdlc/.skill-context.json`, and what the framework's hooks write into the story's front matter and the sprint plan, unless the orchestrator wants it.

**After the commit** (`END` = that commit; orchestrator or QA):
```bash
git diff --name-status $START $END -- app/src/test        # M BackupWorkerIntegrationTest.kt and three A
git diff --name-only $START $END -- app/src/main          # Prefs and Fetcher
git diff --name-only $START $END -- build.gradle app/build.gradle k9mail-vendored settings.gradle gradle sdlc/artifacts/design sdlc/artifacts/requirements   # nothing
git grep -h "@Test" $END -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"     # C0 + 18 = 995
git grep -nE "performQuery\(|queryOrFail\(" $END -- app/src/main                                  # 4 and 6 lines
```
**Two document corrections wait for this commit** (orchestrator; texts in `contract-verification.md`, section 4): H-1, a dated note in REQ-MODERNIZATION-020 on "the first
backup…", and H-2, a condition in D14's stop rule of DES-MODERNIZATION-014 that excludes runs which log a failed query. They are applied **only after `$END`** and
are not in the working tree before it, because AC-12 and I7 step 3 expect no change to designs or requirements between `$START` and `$END`.
Read again at `f1c0c52e` (Amendment A2; line breaks ignored): in the requirement the heading "Completeness of the SMS backup" and the phrases of AC-1, AC-14 and AC-18 stand once each; in the design condition (iii), behind which the new (iv) goes, stands once; neither note is there yet.

### 10.1 Three developer sessions

The first ran I0 to I3 and stopped (4 Gradle runs, made). **The second** does I3 from "Continue here" and I4 (1 run) and **always** ends there. **The third,** a fresh one, does I5 to I7 (23 runs, as planned before). All use the work folder the brief names. A session that has to stop earlier or in between (a stop row, or it knows part of its own work only from a summary because its context was shortened) stops at a safe point:
after I0, I1, I2, I3 or I4, or after a finished injection (its `- verdict:` line is written). Never while Gradle runs, never between `APPLYING` and `- restored:`.

*What the implementation log holds at any time,* section "Hand-over", brought up to date after every finished step:

| Item | Value |
|------|-------|
| Last finished step; next step | `I…` or an injection's id; what comes next |
| `START`; `C0`, `T0`, `S0`; `F0`, `P0` | from I0 |
| L6 and L7 (does a binary date throw, does it sort first) | known since I1 |
| Repeats (`r2`) and rows of section 7 that fired | each with its step, or "none" |
| Gradle runs so far; `refusal=none` after each | number |

*What the next session runs first,* after block 4.0, by the last finished step; `$START` must be the log's, and `git log --oneline $START..HEAD -- app k9mail-vendored build.gradle settings.gradle gradle` must print nothing (D13):

| Stopped after | Command | Must print | Next step |
|---------------|---------|------------|-----------|
| I0 | `u82 text start \| tail -n 1` | `RESULT mode=start mismatches=0` | I1 |
| I1 | `u82 text red \| tail -n 1` | `RESULT mode=red mismatches=0` | I2 |
| I2 | `u82 text part1 \| tail -n 1` | `RESULT mode=part1 mismatches=0` | I3 |
| **I3 without its suite run (session 1, now)** | I3, "Continue here", steps 1 to 3 | `RESULT mode=fixed mismatches=0` | I3 step 4 |
| I3 step 4 or 5 | `u82 text end \| tail -n 1` | `RESULT mode=end mismatches=0` | the suite run if `$E/I3-suite.txt` does not end as expected, otherwise I4 |
| I4, or an injection | the resume check of I5 | `resume-ok` with equal numbers, `mismatches=0`, `next=<id>` | that id; at `next=none: go to I7` step I7 |

Another result: D8; nothing is repaired by hand. If the work folder is lost before I4, make it, `$L` and `$WORK/pristine` again (`mkdir -p "$L" "$WORK/pristine"`) and write `start.txt` from the log.

### 10.2 For the stories that follow

- **U-084:** its start blobs `10f5afba…` and `59575cd3…` are this story's end blobs, unchanged by Amendments A2 to A4. `BackupWorkerIntegrationTest.kt` has a new blob (E-10); see L15 before writing a test without a provider. `SmsProviderFaultsTest` still has 17 tests. New for it: `UpgradeSeedLockTest`, which belongs in its regression set beside that class (its end gate runs it in any case); by reading, its edits leave
  that test true: the look and the write stay under one hold of the lock, and its own added look comes before the query. M-F13's old text is not among its edits.
- **U-085:** the short read, the read error in the seed's rows, the marker after a failed seeding (2.5).
- **U-086** makes backups wait for one another. `UpgradeSeedLockTest` writes to the preferences and starts no second backup, so it does not hang there; `overlappingUpgradeSeeding_lateSmsUploaded` is already in that story's table.

**Constraints.** No external `diff` or `cmp`, no `unzip` or `zipinfo`. No adb, no device. Gradle one run at a time, never with `--refresh-dependencies` or `--write-verification-metadata`; a refusal ends the session (D12). No commit, stash, reset, checkout or
restore by Git. No change to an existing test but E-10, made by the tool (ruling 173); none to a build file, the verification file or a floor. No `@Ignore`. No e-mail address, host
name, user name or profile path in a repository file; raw logs stay in `$WORK`. Scratch work outside the repository behind a guard (ruling 116). Stop and report when a tool disappears or a process is killed.

### 10.3 What the log says about the stop

- **"Hand-over":** last finished step I3 (then I4), next step I5; the row "Repeats and rows that fired" keeps **D7 at I3** and adds "settled by ruling 173 and Amendment A4"; Gradle runs 5; the plan's blob of this amendment. The front matter's `verdict: "FAIL"` stands until I7; `files_changed` becomes 3 with E-10, and `tests_passing` comes from `I3-suite`.
- **I3:** what session 1 wrote stays. Below it a part "I3, continued (session 2)": the ruling in one sentence; E-10 with its numstat and blob; that no assertion changed; the suite run with its three lines and totals. The sentence on `BackupWorkerForegroundTest` ("has not run on the fix") gets its answer from that run.
- **"Deviations":** AC-11's exception by name, with ruling 173, and that `I3-green.txt` says "matches" for a run that failed, because the tool then judged this story's classes only.
- **"Runtime Claims":** where the entries quote the `RESULT` line of `I3-green`, the lines of `I3-suite` take its place, and the note that the run as a whole failed goes. C2 gets the two additions of 10a.

### 10.4 For the owner (the orchestrator copies this at the close)

> **Skip when the phone's message store does not answer.** You see "Skip" only in the question before the first backup (and before the first one after a reset). Until now Skip then reported success although it had read nothing; it noted "no message yet", and the next backup would have uploaded every SMS on the phone. Now it fails: the screen shows "Error" and "Error during backup/restore: BackupWorker failed", nothing is changed, and the next tap on Backup asks the same question again. The reason ("Skip not done …") stands only in the system log.
>
> On an ordinary phone you will hardly ever meet this. A missing SMS permission is another case: Android refuses the query, and Skip fails with the same words on the screen, before and after this change. A phone without any SMS is not an error either; Skip succeeds there.

**How far that is known.** Read in the code: the path (`Dialogs.java`, `MainViewModel.kt`, `StatusPreference.java`, `strings.xml`), the value -1 (not 0), and that the first-backup question comes back because no date is stored. Read in the SDK 36 source: `ContentResolver.query` answers null when there is no such provider or its process dies twice in a row;
a refused permission throws instead. The SDK's notes on `Telephony` say that its APIs are not available on all devices, so a tablet without telephony **may** have no SMS store; whether a given one has is not verified. **One case stays undetected:** if Android withholds the messages through its app-operations setting instead of the permission, it answers with an *empty* cursor
(`ContentProvider.Transport.query`), which no app can tell from a phone without SMS. When a phone does that in everyday use is not verified.

## 10a. Runtime Claims of the Implementation Log

The framework's checklist (`knowledge/checklists/live-verification-checklist.md` of the plugin) asks for a probe, or a true reason, for every claim that no reading can settle, and it rejects a probe that could not fail. In U-083 a reason was not true, and the review failed on it. **The log makes these seven claims
and no others.** Each has a probe that is seen failing; **no escape-hatch entry is planned.**

| # | Claim | Class | Probe | Can it fail? |
|---|-------|-------|-------|--------------|
| C1 | A seed or window query that returns no cursor or throws `SQLiteException` is not taken for "no SMS": no marker is written after a failed seeding; after a failed window query no SMS is uploaded and the watermark stays; the next run catches up; and an SMS that becomes visible after the run that seeds is uploaded once | other (reaction to a failing provider) | `failedSeed_upgrade` ×2, `failedWindow_nothingPassedOver` ×2, the guard of the restored SMS; the whole worker over a provider that fails | I1; M-F1, M-F5, M-F12 |
| C2 | Skip that cannot read the newest date or the seed returns a failure and leaves the three watermarks, the record and the marker as they were; no address or text reaches the log or the reason | other | `failedSeed_skip` ×2, `failedNewest_skip` ×2, guard `emptyPhone_skip`; and the existing `doWork_skipTag_executesSkipWithoutConnectingToImap`: with an empty provider Skip succeeds with 0 and 0 (`I3-suite`), without any provider it failed with "no cursor" (`I3-regression-failure.txt`) | I1; M-F2, M-F3, M-F4, M-F11 |
| C3 | A date the database holds as binary makes `getLong` throw, sorts as the newest, and ends Skip as in C2 | other (library behaviour) | `realBinaryNewestDate_skip` on Robolectric's own SQLite, `binaryNewestDate_skip` on the fixture | I1; M-F7 |
| C4 | A read that throws after both queries have returned leaves neither the window nor the forward cursor open | other (resource) | `lateException_window`, `lateException_forward` | I1; M-F8, M-F9 |
| C5 | Two overlapping first runs after an upgrade: if the second has seeded between the first one's look and its query, an SMS released directly afterwards is uploaded once | concurrency/races | `overlappingUpgradeSeeding_lateSmsUploaded`: the second backup runs complete at that very point. One thread is a true picture here, because the claim is about this one order | I1; M-F6 |
| C6 | While the seeding looks for the marker a second time it holds the record's lock: another backup's write that starts then has to wait, and ends after the seeding. *(That the seeding's write is under the same hold is read, not observed: one `synchronized` block)* | concurrency/races | `markerLookedForAgain_anotherBackupsWriteWaitsForTheSeeding`: a second thread starts its write at that look; it must be seen `BLOCKED`, which is how a thread waits for a `synchronized` block, and must end afterwards | M-F13, and only M-F13, shows the lock. (I1 and M-F6 fail because there is no second look) |
| C7 | With no entry above the watermark, the fetch hands over the forward rows without moving through them: the number of moves is the same for 10 and for 100 rows, and the rows, their order and the limit stay (AC-7) | other (calls to the platform's cursor) | `forwardRowsNotRead_nothingLate`, `…_oneLateSms`, on a cursor that counts its moves | I1; M-F10 |

C7 is a count of calls. It is no claim about time, and the log makes none.

**Not claimed, so that nobody has to prove it** (the log repeats these lines):
- *How a phone's provider fails.* That the platform answers null when the provider is dead is read in the SDK source (L5). The story defines a failed query by what the app receives, and that is what the probes give it.
- *A provider that dies between two pages of rows:* not cured here (2.1); story U-085.
- *The seed cursor is closed when a row cannot be read:* settled by reading, an unchanged `finally` around the loop. `realBinaryNewestDate_skip` shows the close of the newest-date cursor.
- *One hold of the lock, not two:* the probe of C6 passes also if the look and the write each take the lock by themselves (S24, S34). Another backup could then write the marker between the two, and no test can force that moment without a hook in the production code, which the story forbids. That both stand in one `synchronized` block is read. **The code review has to read `seedSmsBackupRecordUnlessMarked` for this, and so does whoever edits it later.**
- *Process death.* Skip writes once, in one commit, after both queries: read, not probed. The log does not say "survives a crash".
- *What the screen shows* after a failed Skip or a failed window query (R1, L10): read in the code.
- *A binary date across a process boundary, or a vendor's provider:* AC-15.

**Skeleton for the log** (`<…>` from the evidence, message lines without the test's name; nothing else is changed). A probe that did not behave as stated is a stop (D6, D7, D10, D10a) and is never rewritten as an escape hatch:

~~~markdown
## Runtime Claims

- **Claim:** After an upgrade or with a stored watermark, a seed or window query that gives no cursor or throws `SQLiteException` is not taken for "no SMS": no marker after a failed seeding; no SMS uploaded and the watermark unchanged after a failed window query; the next run catches up, and an SMS that becomes visible after the run that seeds is uploaded once.
  **Class:** other: reaction to a failing provider
  **Probe design:** The whole worker (`doWork`) over a provider registered for `sms` that answers null or throws for one chosen query, then works again. It can fail: at the start commit all four did, and under M-F1, M-F5 and M-F12.
  **Probe command + raw output:** `tests I1-red $NEW`: `<one FAIL line of failedSeed_upgrade, one of failedWindow>`; `tests I3-suite`: `<RESULT line>`; `u082_inject.sh M-F1`, `M-F5`, `M-F12`: `<their RESULT lines>`
  **Limits:** the provider runs in the app's process; how a phone's provider fails is read, not observed.
- **Claim:** A Skip that cannot read the newest date or the seed returns a failure, changes none of the three watermarks, the record or the marker, and writes one warning without address or text.
  **Class:** other: reaction to a failing provider
  **Probe design:** As above, with an SMS, an MMS and a call newer than the stored watermarks, so that a half-done Skip would show, and an exception whose text quotes an address and a message. It can fail: at the start commit, and under M-F2, M-F3, M-F4 and M-F11.
  **Probe command + raw output:** `tests I1-red $NEW`: `<one FAIL line of failedSeed_skip, one of failedNewest_skip>`; `<RESULT line of I3-suite>`; `<RESULT lines of M-F2, M-F3, M-F4, M-F11>`. The other side, an existing test: `doWork_skipTag_executesSkipWithoutConnectingToImap` failed without any `sms` provider: `<its three message lines in I3-regression-failure.txt>`; with an empty provider (E-10) it passes in `I3-suite`: Skip succeeds with 0 and 0
- **Claim:** A newest SMS date stored as a binary value makes `getLong` throw `SQLiteException`, sorts above every number, and ends Skip as above.
  **Class:** other: library behaviour
  **Probe design:** An in-memory table of the SQLite that Robolectric <version> carries; the test asserts the cell's type, the exception and the order before it runs Skip on that cursor. It can fail: under M-F7 Skip succeeds.
  **Probe command + raw output:** `tests I1-red $NEW`: `<FAIL line of realBinaryNewestDate_skip: "Skip warnings">`; `<RESULT line of I3-suite>`; `<RESULT line of M-F7>`
  **Limits:** no phone's database and no process boundary.
- **Claim:** An exception while rows are read, after both queries have returned, leaves neither the window nor the forward cursor open.
  **Class:** other: resource
  **Probe design:** The fetcher over cursors that throw at one marked cell, in the second pass over the window rows and in the pass over the forward rows; both cursors are asked whether they are closed. It can fail: at the start commit, and under M-F8 (window) and M-F9 (forward).
  **Probe command + raw output:** `<two FAIL lines of I2-part1>`; `<RESULT line of I3-suite>`; `<RESULT lines of M-F8, M-F9>`
- **Claim:** If a second backup seeds and writes the marker after the first one looked for it and before the first one's query, an SMS that becomes visible directly afterwards is uploaded once.
  **Class:** concurrency/races
  **Probe design:** A complete second backup runs at the start of the first one's seed query and the hidden SMS is released behind it; the order is fixed by the provider's hook and asserted. It can fail: at the start commit and under M-F6 the SMS is never uploaded.
  **Probe command + raw output:** `<FAIL line of I1-red>`; `<RESULT line of I3-suite>`; `<FAIL and RESULT line of M-F6>`
  **Limits:** this one order, on one thread. The order that needs two threads is the next claim.
- **Claim:** While the seeding looks for the marker a second time it holds the record's lock: another backup's write that starts then has to wait, and ends after the seeding.
  **Class:** concurrency/races
  **Probe design:** `UpgradeSeedLockTest`: at that look a second thread with its own preferences object starts the write every seeding uses. Its arrival is checked: it must be `BLOCKED`, the state of a thread that waits for a `synchronized` block, at 50 looks in a row, and must end after the seeding. A thread that does not arrive within 10 s fails the test. It can fail: with the lock taken away around the look and the write (M-F13) the other thread has written.
  **Probe command + raw output:** `<RESULT line of I3-suite>`; `<FAIL and RESULT line of M-F13: "has written">`. At the start commit it fails for another reason, there is no second look: `<FAIL line of I1-red>`
  **Limits:** that the seeding's write is under the same hold as the look is read, not observed (one `synchronized` block in `seedSmsBackupRecordUnlessMarked`); two separate holds would pass, so the code review has to read that method. Preferences in memory, not the file.
- **Claim:** With no record entry above the watermark, the fetch hands over the forward rows without moving through them: as many moves for 100 rows as for 10, with the same rows, order and limit.
  **Class:** other: calls to the platform's cursor
  **Probe design:** The fetcher over a cursor that counts its moves (`onMove`), with nothing late and with one late SMS. It can fail: at the start commit and under M-F10 there are 100 moves against 10.
  **Probe command + raw output:** `<two FAIL lines of I1-red>`; `<RESULT line of I3-suite>`; `<RESULT line of M-F10>`
  **Limits:** moves, not time.

**Not claimed:** <the seven lines of plan 10a>
~~~

## 11. Self-Test of the Plan's Commands (ruling 73)

Run in Git Bash on this machine, in the planner's scratch folder outside the repository, behind the guard of ruling 116. The scratch
repository was filled with `git archive HEAD` and cloned with `core.autocrlf=true`, so the two production files were CRLF. Tools and
files were taken out of this plan's text by the plan's own command. **S1 to S21 belong to iteration 1 and Amendment A1 (old tools, 17 tests, 21 injections); S22 to S33 to Amendment A2, S34 to S36 to Amendment A3, S37 to S41 to Amendment A4:** a fresh clone of the repository at `f1c0c52e`, every command taken from this text by script.

| # | Command as it stands in the plan | Input | Expected | Observed |
|---|----------------------------------|-------|----------|----------|
| S1 | the extraction of I0 step 2, `git hash-object --no-filters`, `bash -n` | this plan | two paths; the blobs of 3.3; `syntax-exit=0` | as expected |
| S2 | `u82 text start`, `part1`, `fixed` | right state; the other states | `mismatches=0`, exit 0; otherwise mismatches, exit 1 | as expected, all three modes |
| S3 | `u82 files`, `u82 apply … 1`, `… 2` | the start state; a second time; part 2 before part 1 | `ok` and the blobs of section 3, CRLF kept; refused; refused, nothing written | first version of the tool wrote a wrong file in the last case; corrected (blob checked before writing), then as expected |
| S4 | `git diff --numstat`, porcelain, `git ls-files --eol` of I3, I4 | the fixed tree | `14 0`, `96 24`; two ` M`, two `??`; `w/crlf` | as expected |
| S5 | Compile: production files and each of the 21 injections with `javac --release 17 -Werror -Xlint:unchecked`; F-1, F-2 with Kotlin 2.3.21 and 2.4.21 | real: API 36 (also 37), WorkManager 2.9.1, Robolectric 4.15.1, Truth 1.4.4, JUnit 4.13.2; stand-ins: `App`, `R`, `PersonRecord`, harness, transport | no error | no error |
| S6 | The 17 tests and all failing sets, by simulation | the real `Fetcher`, `Prefs`, `Window`, `Builder`, `BulkFetcher`, `BackupCursors`, `LateVisibleSmsCursor`, the real `ProviderDouble`, F-1 and F-2, on a plain JVM; hand-written stand-ins for the Android classes, Robolectric and the worker's loop | the sets of T-1 | start 15 of 17 with the reasons of 5.1; part 1: 4; fixed: 0; M-F1 to M-F12: 2, 2, 2, 1, 2, 1, 2, 2, 2, 2, 6, 1; all equal |
| S7 | SC-1: the lock test's steps on the real `Prefs` | the new method beside the old; the check inside | 0 lost; entries lost | 0 and 150 of 600, three times |
| S8 | `u82_inject.sh` for all 21 ids | a stand-in `gradlew`: the simulation for M-F, **a replay of U-070's recorded results** for M-L | `matches`, exit 0; 21 entries, 21 restored; 21 evidence files | as expected. For M-L this tests the tool, not the behaviour |
| S9 | `u82_inject.sh` before I4; killed during Gradle; next id; `restore` twice; a damaged file | - | refused; entry open; refused; `restored`, then refused; refused | as expected |
| S10 | Recovery: `git cat-file --filters --path=<file> <blob> > <file>` | both files overwritten | `sha256sum -c` fails, then passes | as expected |
| S11 | `u82 cases` | right set; another run's id; no result file; unknown id; no argument | exit 0; then exit 1 | as expected |
| S12 | The final checks of I7 and the commands of section 10 | before and after a commit | as stated; 881 → 898; 4 and 6 lines | as expected; Git prints its LF/CRLF warning |
| S13 | SAN with and without the filter; the hygiene scan | a gate log; a profile path; the evidence folder | 3 of 4 lines, `0`; refused, `1`; `scan-exit=1` | as expected |
| S15 | (A1) `resume` with the three commands around it (I5), taken from this file | everything there; a work folder without `logs`, `pristine` and `pristine.sha256`; the work folder lost; only `pristine.sha256` missing | `resume-ok` with equal numbers, `mismatches=0`; the files made again; for a lost folder the line `work folder lost: made again`; the next injection runs | as expected; M-F6 ran on the rebuilt folder, exit 0 |
| S16 | (A1) `resume` with an injection left in the tree (script killed during the stand-in Gradle run) | copies there; work folder lost as well | `STOP: the tree is not the fixed one`, nothing copied. Then `restore` and `resume-ok`; or `git cat-file`, `resume-ok applied=3 restored=2`, `restore`, equal numbers | as expected |
| S17 | (A1) `resume` on wrong input; the commit list | log missing; log without the sha256 lines; `WORK` unset; a commit that changes `app/build.gradle` | `STOP`, exit 1 (three times); the commit is listed | as expected |
| S18 | (A1) the command of I4 that writes the sha256 lines | the real two files | `2` | `2` |
| S19 | (A1) the added command of "After the commit" | the story's commit; a range that also holds a design file | nothing; the file's path | as expected |
| S20 | (A1) `grep -c "ruling 132"` (I0 step 1) | the story; another story | 1 or more; 0 | 1; 0 |
| S21 | (A1) the embedded parts: extraction, then S2 and S3 again on this text | the amended file; compared with iteration 1 | the same bytes and blobs | equal: 9 edits, F-1, F-2, T-1, T-2 |
| S14 | The other U-070 anchors in `Prefs` and `Fetcher` | the fixed files | each once | as expected (9 texts) |
| S22 | (A2) Truth's words for each kind of assertion in `WHY` and in U-070's records | Truth 1.4.5 and 1.4.4, called from a small program on a plain JVM | the same words | the same; only the class name differs (`Platform$ComparisonFailureWithFacts`) and the way a nested class is written in "instance of" |
| S23 | (A2) Compile F-1 to F-3 | Kotlin 2.4.21, API 37, Robolectric 4.18.1, Truth 1.4.5, WorkManager 2.9.1, the app's and the tests' own classes as last built, before the change | no error | no error. So F-3 can run red at the start |
| S24 | (A2) F-3's steps on the real `Prefs` with the tests' own in-memory preferences on a plain JVM; the fetcher and the provider are replaced by their order of calls; three runs each | start; fixed; M-F13; M-F6; the look and the write each under a lock of its own | "no second look"; "waits"; "has written"; "no second look"; - | as expected, three times each. The last variant gives "waits": F-3 does not tell it from the right code (10a) |
| S25 | (A2) Measured lines of both files | JaCoCo 0.8.16's analysis of the compiled classes, start and fixed | 89 and 109, as the last report says | 89 and 109; then 110 and 111, and 2 for the exception class |
| S26 | (A2) I0 to I4 as written | a stand-in `gradlew` that recognises the tree by its blobs and writes result files in Gradle's form, class name in front of the message | the figures of section 4 | as expected: nine `done`, `C0` 977; red 16 of 18, part 1: 4, green 0; `files=18 tests=163`. A first version of the plan had a sentence between the heading and the code of F-3, and `u82 files` refused; corrected |
| S27 | (A2) All 22 injections, each id from `u82 next` | the same stand-in; for M-L U-070's recorded results with their messages | `matches`, `verdict: detected`, 22 entries, then `next=none: go to I7` | as expected. This tests the tools; for the tests' behaviour see S6 and S24 |
| S28 | (A2) Verdicts and refusals of `u082_inject.sh` | an expected failure missing; another reason (one of this story, one of U-070); a skipped test; the lock-file error, then `r2`; the same id again; another second argument; status code 429 | `survived`; five times `not conclusive` (429: with `refusal=YES`); `r2`: `detected`; refused twice with nothing done | as expected; the files restored each time |
| S29 | (A2) Killed during the stand-in run; next id; resume; `restore` twice; `r2` | - | `no-verdict=1`; refused; `STOP: the tree is not the fixed one`; `restored`, then refused; `detected` | as expected |
| S30 | (A2) `ref` | a refusal; the lines `SandboxTestRunner.java:403` and `Http 1403` | `refusal=YES`; `refusal=none` | as expected |
| S31 | (A2) The resume check | work folder lost; log without `START`, without the sha256 lines, missing | folder made again, `start.txt` too; `STOP` three times | as expected |
| S32 | (A2) I7 and "After the commit" | end tree; a commit in the scratch clone; the low state of `preferences` | section 4's figures; three `A`; 995; 451 and 446 of 549 | as expected; `scan-exit=1` |
| S33 | (A2) Compile the 22 injected states (`javac --release 17 -Werror -Xlint:unchecked`, API 37); U-084's old texts in `Prefs` and `Fetcher` on the end blobs | - | no error; those of its part 1 once each | 22 of 22; 19 of 19 old texts, once each |
| S34 | (A3) F-3's changed steps, its function `arrival` taken from this text, on the real `Prefs` as in S24; three runs each | start; fixed; M-F13; M-F6; two separate holds | "no second look"; "waits"; "has written"; "no second look"; "waits" (the stated limit) | as expected |
| S35 | (A3) The same with a second writer that is held up, on the fixed text and on M-F13 | it never arrives (sleeps 60 s); it is parked on a `java.util.concurrent` lock; it arrives after 3 s; it is `BLOCKED` on another monitor for 0.2 s first | "has not arrived" on both; the same; "waits" and "has written"; "waits" and "has written" | as expected |
| S36 | (A3) Compile as S23; S26, S27, S28 (the lock test with "has not arrived" under M-F13), S30 to S32 again on this text; blobs of all 22 injections | a fresh clone at `f1c0c52e` | as in those rows; `not conclusive`; unchanged | as expected |
| S37 | (A4) Compile `BackupWorkerIntegrationTest.kt` with E-10 | as S23, with the test classes last built | no error | no error; three warnings on casts that were there before |
| S38 | (A4) "Continue here", steps 1 to 5 | a scratch clone at `91faada1` with session 1's files copied in: the fix, the three new tests, the old tools, the log, the evidence; the stand-in for Gradle, which fails the Skip test as long as the provider is not registered | tools written over the old ones; `fixed`, then `end`, `mismatches=0`; `4 1`, one `M`; 101 other classes, 977 tests; `files=103 tests=995` | as expected; `judged: OK` |
| S39 | (A4) The blind spot: the first run of I3 once more in the stand-in, before E-10; the suite before E-10; the suite with one test less; with a third skipped test; a green result with `exit=1` | - | `judged: NOT OK` each time, with the test or the totals named | as expected. The old tool says "matches" for the first |
| S40 | (A4) I4, the resume check, all 22 injections, I7, "After the commit" on that tree; an existing test that fails for its own reason in M-L15; apply part 3 a second time, and before part 2 is in | - | `detected=22`; I7 with one `M` and three `A`, 995; `not conclusive`; refused, nothing written; part 3 is independent of part 2, and `text` then reports mismatches | as expected |
| S41 | (A4) Blobs of the production end state and of all 22 injections | - | unchanged | unchanged |

The restore is tested on CRLF files with uncommitted changes, which is the state at the build. `rs` of U-071 restores files to HEAD and is not
usable here, because HEAD does not hold the fix.

**Not verified**
1. The planner ran nothing on Robolectric or with Gradle. S6 uses stand-ins; L6 and L7 are answered since I1. S6 was not repeated for Amendment A2, because the files it ran are byte-equal. F-3 and the other 17 ran on Robolectric at I1 to I3 on 2026-12-24, as planned. **Not run: E-10 and the whole suite on the fix** (I3, step 5).
2. The behaviour under U-070's nine mutations is derived by hand: they change the same decisions, and none of U-070's scenarios contains a failed query.
3. `jacoco_classes.py` on the new report, and the missed-line figure.
4. When a phone's SMS provider fails, and how long the unneeded read took.
5. (Settled by Amendment A2: the seven stories are built; the start state was read at `f1c0c52e`.) Open instead: that the leading words of the messages U-070 recorded still come out of its tests; S22 shows it for the library only. A difference is a stop by D10, not a silent pass.
6. That a debug build with these changes runs on a phone: AC-15, not run.
7. That the seed cursor is closed when reading a row fails: no test; the `finally` is unchanged and was read.
8. The short read of 2.1: seen in the SDK source, never observed; no test shows it, and the fixture does not model it. That Android ends the app when the
   provider dies, and that a cursor arrives with its first page, are recalled.
9. The two texts on the screen in R1: read by the gates in the code, not seen.

## 12. Contracts and Quality Attributes

**Contracts.** The story crosses no component boundary: no port, scheduler, preference key or stored format changes, so
`integration_contracts: []` is right. CNTR-MODERNIZATION-004 (v5, approved), Error Handling: a failure that is not retried returns
`Result.failure()`; Skip does. **REQ-MODERNIZATION-020:** AC-13 (Skip), AC-16, AC-17, AC-20 kept; AC-1 now also holds after a failed window
query; AC-18: SC-2. No approved requirement has `type: standard`. DES-MODERNIZATION-014 (D14) reads the "watermark advanced" line, which is unchanged.

| Characteristic (ISO/IEC 25010) | Finding |
|--------------------------------|---------|
| Functional suitability | Two losses and two sources of duplicates removed; each has a failing test |
| Performance efficiency | One full pass over the forward rows less; no added query. Moves are measured, time is not |
| Compatibility | Preference keys, record format and query texts unchanged |
| Usability | A failed Skip shows as a failure and can be repeated; the screen does not give the reason (known gap of the contract). After a failed window query a manual backup shows "Done" and "There were no items to backup." (R1) |
| Reliability | A failed query is never stored as a fact; the next run recovers without the user. The look for the marker and the seeding are one step for other threads (F-3). A read that ends early without an error is not noticed (R9). Every cursor has an owner |
| Security | No provider text in a log line, exception or result; tested with an exception that quotes a message |
| Maintainability | One place defines a failed query; the checked exception makes a new caller decide; `selectRows` depends on its arguments only |
| Portability | Only API available at the minimum level 24; compiled against 36 and 37, and against today's libraries (S23, S33) |

## 13. Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| Story U-082; stories U-081, U-083, U-084 | `sdlc/artifacts/build/sprints/sprint-025/` | U-082, U-084 in full; the others' scope and criteria |
| BUG-031 | `sdlc/artifacts/stories/BUG-031-late-visible-sms-robustness-findings-of-the-u-070-reviews.md` | In full |
| Plan U-079, its evidence | `sdlc/artifacts/build/sprints/sprint-025/U-079/` | Plan in full; form, fixtures, coverage |
| Plans U-071, U-076, U-077, U-078, U-081 | `sdlc/artifacts/build/sprints/sprint-025/` | Searched for the files of this story; U-071 4.0 |
| Story U-070: plan, mutation log and records | `sdlc/artifacts/build/sprints/sprint-024/U-070/` | Plan: by search; log and the nine recorded sets: read |
| Gate reports on iteration 1 | `sdlc/artifacts/build/sprints/sprint-025/U-082/plan-review.md`, `contract-verification.md`, `expert-depth-check.md` | In full (Amendment A1) |
| Sprint plan; decision appendix | `sdlc/artifacts/build/sprints/sprint-025/sprint-plan.md`; `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md` | Order; Records 31 to 36 in full, ruling 132 |
| REQ-MODERNIZATION-020, -015 | `sdlc/artifacts/requirements/modernization/` | 020: criteria AC-1 to AC-25; 015: AC-13 |
| CNTR-MODERNIZATION-004 | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` | Status, Error Handling |
| Other approved requirements and designs | `sdlc/artifacts/requirements/`, `sdlc/artifacts/design/` | Searched for the look-back only; not read in full |
| Production code at HEAD | `Fetcher`, `Prefs`, `Builder`, `Window`, `LateVisibleSmsCursor.java`, `BulkFetcher.java`, `BackupCursors.java`, `BackupWorker.kt`, `mail/DataType.java` (full); `activity/MainViewModel.kt` (part) | Sections 1 and 2 |
| Tests at HEAD | `LateVisibleSmsFixtures.kt`, `SmsBinaryColumnFixtures.kt`, `SmsBinaryColumnTest.kt`, `LateVisibleSmsOverlapAndGuardsTest.kt`, `LateVisibleSmsSkipResetRestoreTest.kt`, `BackupItemsFetcherTest.java`, `WorkerLogs.kt` (full); `LateVisibleSmsBackupTest.kt`, `SmsBackupWindowTest.kt` (parts) | Fixtures; SC-1 |
| Build file at HEAD | `app/build.gradle` (parts) | Floors, compiler flags, versions |
| **For Amendment A2:** the plan, `review-code.md`, `qa-results.md` and `implementation-log.md` of U-083; for Amendment A3 `plan-review.md` of this story, iteration 2, in full | `sdlc/artifacts/build/sprints/sprint-025/U-083/` | The three reports in full; of the plan its tool and sections 4.0 to I6, 7 and 9; the model for conventions, sessions and claims |
| Decision appendix, Records 62 to 67; rulings 116, 118, 120 to 122, 133, 136, 138, 139, 168 to 170 | as above | Records in full |
| BUG-039 (items 3, 4), BUG-031, BUG-035, BUG-036, BUG-040; U-079, U-081, U-083 (notes, findings); U-084 (plan), U-085, U-086 (stories) | `sdlc/artifacts/stories/`, `sdlc/artifacts/build/sprints/sprint-025/` | Searched for this story, its two files and what it hands over |
| REQ-MODERNIZATION-020, DES-MODERNIZATION-014 at `f1c0c52e` | as above | The phrases of H-1 and H-2; U-077's edit |
| Checklist for runtime claims | `knowledge/checklists/live-verification-checklist.md` of the plugin, version 1.9.0 | In full (10a) |
| At `f1c0c52e`: `Fetcher`, `BackupWorker.kt`, `WorkerRetry.kt`, `LateVisibleSmsFixtures.kt`, `LateVisibleSmsOverlapAndGuardsTest.kt`, `WorkerLogs.kt`; `Prefs`, `app/build.gradle` (parts); the four older evidence scripts | `app/`, `sdlc/artifacts/build/sprints/` | Start state, F-3, coverage |
| SDK sources, API 36 | `AbstractCursor`, `MatrixCursor`, `MergeCursor`, `CursorWindow`, `AbstractWindowedCursor`, `ContentResolver`, `BulkCursorToCursorAdaptor`, `CursorToBulkCursorAdaptor`, `SQLiteCursor` (parts) | L5, L6, L8, 2.1 |

## Verdict

**PASS.** The story can be built as planned. Each of the four query failures and both cursor defects has a test that fails on today's code for the
stated reason; the fix is two files, and every injection is detected in the simulation. SC-1 to SC-5 are ruled (ruling 132). Amendment A1 answers every finding of the three gates without a change to an embedded file.
Amendment A2 finds the start state as predicted at `f1c0c52e`, changes no production edit and no planned test, and adds one test with one injection for the one runtime claim that had no proof (SC-6, accepted by ruling 172). Amendment A3 takes the findings of the plan review's second pass: the lock test now verifies that the second writer has arrived at the lock. All scope concerns are ruled.
**Amendment A4** settles the stop at I3 by ruling 173: one existing test gets the empty provider it speaks of, the whole suite runs before the injections, and the tool no longer overlooks a failure outside this story's classes. No production text changed; no condition is open. Open: the whole suite on the fix (I3, D7), and the injections.

## Phase Completion Report
---
story_id: "U-082"
phase: "planning"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-082/plan.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "Amendment A4 after the stop at I3 (D7) and ruling 173: E-10 registers an empty sms provider in one existing test, made by the tool as part 3; no assertion and no production line changes. I3 now runs the whole suite (995 tests) before the pristine copies. u082.py fails visibly on a failure in any class that ran; judge also checks the exit code of Gradle. Production end blobs, the three new test files, u082_inject.sh and all 22 injections unchanged. 28 Gradle runs in three sessions (4 made, 1, 23). By reading, no second existing test is affected."
---
