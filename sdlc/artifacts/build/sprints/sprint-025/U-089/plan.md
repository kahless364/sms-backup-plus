---
artifact_type: plan   # the value every other plan of this sprint and the framework's template carry
story_id: "U-089"
gate_id: "planning"
checkpoint: "planning"
verdict: "PASS"
agent: "Solution Architect"
timestamp: "2026-12-26T19:09:59Z"
iteration: 1   # amended in place before the plan gates: Amendment A1 (2026-12-26)
amendment: "A2"   # after the plan gates' first round (ruling 235): words only; no code, test, injection, tool text or blob of the tool changes
base_commit: "29db9ff8"   # holds CR-026 as implemented; the code is that of 83d6272f (no file under the code folders differs: run)
contracts_verified:
  - CNTR-MODERNIZATION-004   # v9, approved (CR-026; blob 3ebbbe87…). Read as applied: the bullet "One notification after a day of failed automatic backups", Rule 4b, Rule 9, "Known gap", the note of open code
  - CNTR-MODERNIZATION-005   # v1, approved, amended in place by CR-026 (blob dc4d4fa2…). Read as applied: its Error Handling
risks_identified: 16
---

# Implementation Plan: U-089 — The Owner Is Told, by One Notification, When Automatic Backups Have Failed for About a Day

**The place.** `BackupWorker.doWork()` keeps what it did in a private function, `resultOf`, and becomes four statements: it infers the type, takes the result of `resultOf`, hands the attempt to a new class, `BackupFailureNotice`, and returns the result. Every `return` of the old body is now a return of `resultOf`, so every result passes the one place; a run that ends by throwing (a cancelled one) does not. The place stands outside the turn of story U-086, so the new class has a lock of its own.
**The rule** (PO-Y, B-5; **the words of CNTR-MODERNIZATION-004 v9, Error Handling, "One notification after a day of failed automatic backups", govern**). An attempt of an `INCOMING` or `REGULAR` backup that began its work and is not complete is a failure, if auto backup is on when the attempt ends. If no stretch is stored, the failure begins one: the time is stored. A backup is complete when the attempt did a backup and its last pass ended without a refusal and without another failure; a complete backup of any type ends the stretch and removes the notification. When such a failure gives up (the result is not a retry), the stretch began 24 hours ago or earlier and it is not noted as posted, the notification is posted, if the app may post, and that is then noted; while the note is stored no other is posted (the two exceptions: 3.1 and 3.3). Nothing counts while the run's job is cancelled, whatever the run returns, and nothing that ends by throwing.
**What the rule reads** is the worker's own record of the attempt (story U-088's `BackupAttempt`) and one thing of WorkManager's `Result`: whether it equals `Result.retry()` (ruling 231 (1)).
**The store** is five keys in the app's settings file, beside the watermarks and the marks: `auto_backup_failing_since`, `auto_backup_failure_notified`, and `backup_gone_through_at_SMS`, `_MMS`, `_CALLLOG`. The stretch's time is written by one `commit()` before the attempt returns (a test asserts it: C11); that the note and the kinds' times are written by `commit()` too is read in the planned store. The notification is posted first and noted afterwards: a process that ends between the two posts once more at the next attempt that gives up, and loses none. **The switch-off forgets the stretch with an `apply()`:** a process that ends before the file is written keeps the old stretch (3.3; the contract's limit (11)).
**The notification** has the id 3, the app's one channel, the title `Automatic backups are failing` and the text `Last complete backup: SMS <time>, MMS <time>, Call log <time>. Open the app and tap Backup to try it.` for the kinds that are switched on. It is not ongoing, is set to alert once, and carries the time of the attempt that posts it. For a locked screen that hides private content it asks for the title alone; a tap opens the main screen through an immutable intent without an action and without extras, and the notification is set to go at a tap.
**While the app may not post** (its notifications are switched off, which from Android 13 on includes a refused permission; or its channel is blocked) nothing is posted, one warning is logged, and nothing is noted, so the next automatic attempt that gives up asks again. The post itself stands in a `try` whose catch names `SecurityException`, the form that lint's `MissingPermission` check asks of a call the library marks as needing the permission (REQ-MODERNIZATION-001, AC-27; lint is run once by the orchestrator after the end gate: ruling 231 (8)). **The blocked channel is one further condition of the same check, so it stays in AC-6 with M-33, and the story's limit 7 falls away.**
**The tests:** 56 new ones in three classes (1164 becomes **1220**): 45 fail first, 11 are guards. **41 injections** (the story's 33 and eight more, so that no new test is left without one and "alert once" is read); each new test fails under at least one, and each of the 55 asserting lines is the first failing line of at least one run. **46 Gradle runs in three developer sessions** (17, 17, 12).
**What was done for this plan** (section 13): every edit was applied by the plan's own tool to a fresh clone of `29db9ff8`, and the blobs in the tool are those of the clone. The four main code files (three changed, one new) and the four new test files were **compiled** in the states `stub`, `rule` and `final` (JDK 25 `javac` with `-Werror -Xlint:unchecked`, the Kotlin compiler 2.4.21, against the class files of the last build); each of the 41 injections was applied, and each injected tree compiled with the tests. The line totals were **counted** with JaCoCo 0.8.16's own analyser. Every "fails first" and every expected failing set is derived, with a model of the rule that is the planner's reading of the code written a second time (section 6); since Amendment A1 the model takes every expected value from the text of the Kotlin tests.
**What the plan gates ran** (Amendment A2; section 13). The depth check ran, outside Gradle in a scratch clone of `29db9ff8`, the 56 planned tests in the three states (45, 17 and 0 fail), each of the 41 injections and the 1164 existing tests on the complete change; the tool's judge says `matches` for the red run, the run after the rule and all 41 injections. Of the existing tests 1161 passed, 2 were skipped and one, `AppTest.shouldGetVersionCode`, failed by that set-up, and fails there without the change too. **So the red labels and the expected sets are derived, and were run outside Gradle by the depth check.** These runs show no Gradle build, no coverage, no lint and no device. **No test of the app was run by the build,** which has not begun, nor by the planner: the build's own runs decide (ruling 235 (5)).

Short names: `BW`, `Notice`, `Turn`, `WC`, `Retry` = `BackupWorker.kt`, `BackupFailureNotice.kt`, `BackupTurn.kt`, `WorkerCancellation.kt`, `WorkerRetry.kt` in `app/src/main/java/com/zegoggles/smssync/service/`; `Store` = `preferences/DataTypePreferences.java`; `App` = `App.java`, both under `app/src/main/java/com/zegoggles/smssync/`. Line numbers of code are those of HEAD `29db9ff8`, whose code is that of `839f90fb` and `83d6272f`; line numbers of CNTR-MODERNIZATION-004 and DES-MODERNIZATION-005 are those of `29db9ff8` unless a place says "at `839f90fb`". "The contract's bullet" = CNTR-MODERNIZATION-004 v9, Error Handling, "One notification after a day of failed automatic backups" (`:366`). "Kind" = a `DataType`. T is the time of the first failure. Every statement about the code says how it is known: **read**, **traced** (followed call by call), **compiled**, **run** (in a scratch folder, outside the app), **counted**, or **derived** (reasoned, not run by the planner). Each of these words means the planner, unless another is named.

## Amendment A1 (2026-12-26): CR-026 Is Implemented; Test C24 Corrected; the Plan's Words Held Against the Contract

**Why.** The first text of this plan (blob `d1d6248d56e2d4e6be99c10459eea0f7049839fe`, written at `839f90fb`) was given to the author of the change record. CR-026 is `implemented` at `29db9ff8`, and its author found one planned test wrong (ruling 232 (1)). This amendment is made in place, before the plan gates; the first text is not kept beside it. **Nothing of the app was run for it either:** the tool was made again, applied to a fresh clone of `29db9ff8`, and the code, the tests and all 41 injected trees were compiled again (section 13).

| # | Point | What this amendment does | Where |
|---|-------|--------------------------|-------|
| 1 | **C24 was wrong as written** (ruling 232 (1)). `successReturnedByACancelledAttempt_endsNoStretch` calls `aDayOfFailures()`, which gives up at T+25 h, and expected `shown=… @T+24h since=T+0h told=true` | The expected value is the class's constant `NOTIFIED` (`shown=… @T+25h since=T+0h told=true`). **What follows in the tool:** the blob of F-3 and so every state's blobs; the sets themselves do not change for C24, because the tool holds the value a failing line *finds*, and those were right: in the red run and under M-3 C24 fails at the bench's line with `none`, under M-6 at its own line with `… @T+25h since=T+0h told=false`, under M-14 with `shown=none since=none told=false` (**read** again, each against the code). **With the first text** C24 would have failed at its own line wherever the tool expects it to pass, first in the run after the rule (I2: all of C pass there), then in the suite of I3 and under each of the first text's 37 faults that leave C24 alone: the build would have stopped at I2 by row D5 | F-3; section 6 |
| 2 | **The model did not find it.** Its check looked for each expected value anywhere in the test file, and the constant's own definition answered for C24 | **Every expected value of the 56 tests was read again**, one by one, against the bench's helpers and the planned code, and every value the tool holds for the red run, for `rule` and for each of the 41 faults (187 values) against the code. **A new check, test by test and line by line** (below), which names C24 when it is given the first text's files. **Nothing else was found wrong among the expected values.** What else this amendment corrects is listed below the table | section 6, "How the expected values were checked"; section 13 |
| 3 | **Limit (11) of the contract's bullet** (ruling 232 (2)): the switch-off forgets the stretch with `apply()` | **Confirmed against the planned code.** The row is in the table of process ends, with two things beyond the contract's sentence, for the orchestrator: what forgets the kept stretch after all, and what follows if the write of the setting itself is lost too | 3.3; section 11 |
| 4 | **The contract's words govern** where they differ from the first text's section 11 | Section 11 is now a pointer to CR-026 with what the record did otherwise. The sentences of this plan and **every comment of the planned code** were held against the bullet one by one; 23 comments of the main code and five of the test code were reworded (section 4, "Comments") | 3.1 to 3.5; section 4; section 11 |
| 5 | **Start condition C3 and step I0** | CR-026 applied at `29db9ff8`: its `status: implemented`, the three documents' blobs from the commit, and nothing changed under the two folders since. `START` is the commit that will hold this amended plan | section 1; I0 |
| 6 | **CR-026's close-out conditions** | Its eighteen searches were **run** on the clone's complete change; all eighteen print the record's counts. They, the test counts and the other conditions stand in step I6 as "Expected". **After point 7 its conditions on "alert once" and on the number of injections (40) do not hold as written:** scope concern SC-12 | I6; SC-12 |
| 7 | **"Alert once" was read by no test** | The bench's reader of the form now also gives the flag, and N12's one asserting line compares it (`… ongoing=false alertsOnce=true`); no new fixture. **Injection M-41** removes `setOnlyAlertOnce(true)`; N12 alone fails under it. 41 injections, 46 Gradle runs (17, 17, 12). **This changes what N12 asserts, which CR-026's close-out and the row of DES-MODERNIZATION-005 as applied do not expect:** SC-12, with the way back | F-2, F-4; section 6; SC-12 |

**Corrected beyond C24** (each found while the plan and the planned comments were held against the contract's bullet and the code):

1. *"At most one repeat"* (the first text's head, 3.3 and section 14): untrue. Each process that ends between the post and the note brings one more post at the next attempt that gives up; the contract says "posts once more at the next attempt that gives up". Reworded in all three places.
2. *"four fixed strings"* (3.4 and the comment of `text`): the function `text` reads three (the frame "Last complete backup: …", "not known" and the sentence on what to do); the title is the fourth and is set by `notification`.
3. *The table of 2.1, row 12, and "every reason counts"* (3.2): an exception that is thrown before `attempt.begin` (`BW:205`) leaves `didBackup` false, and the rule does not count it. The first text gave row 12 the record "`failedOtherwise`" without that case. The contract names it (ruling 232 (4)); so do 2.1, 3.2 and section 6 now.
4. *The class's comment* said a stretch begins when an attempt "ends in a retry or in a failure"; the code asks the record (`didBackup` and not `successful`), not the result. *The comment of `attemptEnded`* said "an exception thrown in here is logged"; the catch is for `RuntimeException`. *The comment in `App`* said "the switch-off"; the branch runs at every settings event that is handled while auto backup is off. *The comment of the clock* said "nothing else in the app sets it", a sentence about other code. The others of the 28 are in the table of section 4.
5. *After the rule alone* (the run of I2) N12 now fails too: the plain notification of that state is not set to alert once. 17 tests fail there, not 16.
6. *Section 13 of the first text* said that every expected value of the model had been "held against the text of the Kotlin tests by a script". That script looked in the whole file. The sentence is replaced by what the new check does.

**Not changed:** the rule, the place, the store's keys and functions, the texts, every test's name and every statement of a test but the two expected values (C24, N12) and one reader of the bench; the injections M-1 to M-40; the steps' form; the decision table. Comments changed, so every blob of a main file changed, and the numstat pairs with them (section 4).

**The blobs of the complete change,** from the fresh clone of `29db9ff8` to which the tool of this text was applied (Git's form with LF; the tool holds them, with those of the states `start`, `tests`, `stub` and `rule` and of each injected file):

| File | At `29db9ff8` | Complete change |
|------|---------------|-----------------|
| `app/src/main/java/com/zegoggles/smssync/App.java` | `fdad0ea2dabab19d5a464815c9ece6dad90110ef` | `b63726d1a278ece57c3c438da2991af6710f1b25` |
| `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java` | `db5f8ed66aee8e486521a228c34d13d9b94930ad` | `7fbc64748e374eef80eb2890d52c4824c7fe030c` |
| `app/src/main/java/com/zegoggles/smssync/service/BackupFailureNotice.kt` | — | `47588ad7044ac4837a16a66f07b43149abc208cc` |
| `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` | `7837821def851295e4c10972c40d89da44d0256f` | `1e210b04a27696862efbe773d723b06958df57c2` |
| `app/src/main/res/values/strings.xml` | `958f55f33199976a8fd80dec4aee18af0599c516` | `47267121b79bb3bde3b5d9358e25ae0b2e77ae01` |
| `app/src/test/java/com/zegoggles/smssync/FailureNoticeSwitchOffTest.kt` | — | `d894fce764a4b78f09c42f63088031d609adc888` |
| `app/src/test/java/com/zegoggles/smssync/service/BackupFailureCountTest.kt` | — | `1e3382c8aa08c1ef656080b822d4fdfcd1434c4f` |
| `app/src/test/java/com/zegoggles/smssync/service/BackupFailureNotificationTest.kt` | — | `7b6a3c6d57eb992be1f7b2b78080c5ee4219c2f4` |
| `app/src/test/java/com/zegoggles/smssync/service/BackupFailureTestBench.kt` | — | `ee1db3dde2885373d3139e5be732c7122dd63132` |

## Amendment A2 (2026-12-26): Limit C Put Right; Limit E Added; the Findings of the Plan Gates Taken as Text

**Why.** The first round of the plan gates ran on the text with Amendment A1 (blob `e87962b89210d11b56659c1356c4c4a87b270126`): contract verification PASS, plan review PASS, depth check FAIL on one sentence (B-1). Ruling 235 binds this amendment. **It changes words only: no code, test, injection, edit, tool text or blob; sections 4 and 5 are as they were,** and the tool taken out of this text by the command of I0 has the blob `ef85fc3dedbd639e7f1112ac4ba5ce7e90a4d7d0` as before (**run**; the two sections compared byte by byte with the text before). The counts stay: 56 tests, 41 injections, 46 Gradle runs in sessions of 17, 17 and 12. It was written by another author than the plan's first two texts, who ran no test of the app.

**What was untrue.** The plan said that with the regular schedule "Never", a connection error and new messages every few minutes no backup ever gives up, so that nothing is posted. In the ordinary case a backup does give up, about eight and a half minutes after its trigger, and the notification comes. What is left of the limit is in 3.8, C, with the figures in 3.7. **The contract's limit (3) has the same untrue form and is not corrected now** (ruling 235 (2)): section 11 says how and when it is.

| Gate | Finding | What was done | Where |
|------|---------|---------------|-------|
| Contract verification | S-1 | A cancel after the check is not seen. Said where the check is described and among what is not verified; in the list for CR-026. The code comment stays (hand-over 10) | 3.1; 13, item 7; 6; 8; 11 (D) |
| Contract verification | S-2 | What the count writes: the two sentences are written anew, for refused `MANUAL` and broadcast attempts too. **Beyond the finding:** an attempt makes at most two commits, not three (counted in the planned `count`, `completed` and `failed`) | 6, "Existing tests"; 14, Performance; 3.1; R9 |
| Contract verification | S-3 | The device record's words say what the tests read and what nobody saw; a form for a step that was not run or went otherwise | 10 |
| Contract verification | C-1 | The version for a locked screen has the time at which it was made (read again in the class file). The code stays | 3.4; 14, Security; 11 (D) |
| Contract verification | C-2 | A post that is dropped without an exception is noted as posted | 3.5; 11 (D) |
| Contract verification | C-3 | **Not taken:** the log text is code. Named for the next edit | hand-over 10 |
| Contract verification | C-4 | Its list: rows 1 to 5 and 9 with S-1 to S-3, C-1 and C-2; rows 7, 8 and 10 (Security, Reliability, R11) worded as it says. **Rows 6, 11, 12 and 13 not taken:** a log text and comments of the code and the tests. Named | 14; 12, R11; hand-over 10 |
| Contract verification | C-5 | SC-12 is ruled; C5 names the rulings 230 to 235 | 1; 12; Verdict |
| Contract verification | C-6 | When the addition to CR-026 may be applied | 7, I6; 11 |
| Contract verification | O-1 | Two attempts can be counted in the other order than they ended | 3.1; 13, item 7 |
| Contract verification | O-2 | A process that ends between `completed`'s commit and its `cancel`: for the addition | 3.3; 11 (D) |
| Contract verification | O-3, O-6, O-7 | **Nothing to do:** the first two confirm the plan; the third names another form of the same lint run (ruling 231 (8) says which one) | — |
| Contract verification | O-4 | "Nothing is posted" when the post throws: for the addition | 11 (D) |
| Contract verification | O-5 | **Not taken:** three lines at level INFO that no contract names. No contract forbids them, and the addition need not describe them | — |
| Plan review | S-1 | As C-5 and C-6 above | 1; 7, I6; 11; 12; Verdict |
| Plan review | C-1 | **Not taken:** the head comment of `BackupFailureCountTest` is in the tool. Named | hand-over 10 |
| Plan review | C-2 | A run cancelled during its last upload returns its success only if the progress update has been stored by then (read again in the class file). C24's comment stays | 2.1 (a); hand-over 10 |
| Plan review | C-3 | "At most one of the rows D2 to D5" | 9 |
| Plan review | C-4 | Four more test classes mock a class of the platform (searched again) | 12, R3 |
| Plan review | O-1 | With the depth check's O-5 | 6, M-26 |
| Plan review | O-2 | **Not taken:** R8 and the release lint see the change first at I6. True, no sentence says otherwise, and the steps do not change | — |
| Plan review | O-3, O-5 | **Nothing to do:** both confirm a sentence of the plan (O-5's general knowledge has been read since: section 13, item 5) | — |
| Plan review | O-4 | Done by the depth check: the 56 tests ran outside Gradle | 13 |
| Depth check | B-1 | **Limit C is put right** in every place that had it, checked against the code. **Beyond the finding:** see below, 1 to 4 | 3.7; 3.8, C, and the option's table; 11 (A); 12, R16, SC-10, hand-over 8; 14; Verdict |
| Depth check | S-1 | The new limit E, with its question to the product owner beside B-5 | 3.8, E; 11 (B); 12, SC-11, hand-over 8; 14 |
| Depth check | C-1 | The day also runs while nothing starts | 3.8, "Three smaller things"; 11 (D) |
| Depth check | C-2 | After a Reset the next notification can be silent | 3.8; 3.3; 11 (D) |
| Depth check | C-3 | Android's own backup carries the note as well | 3.8; R12; 11 (D) |
| Depth check | C-4 | Section 6 says what the limit of the bench can end. **The two code comments are not taken** (the tool). Named | 6, "No test may hang"; hand-over 10 |
| Depth check | C-5 | What was read in Android 15's class files is cited as that, for that level alone | 13, item 5; 3.3 to 3.5; 8; 11 (D) |
| Depth check | O-1 | **Not taken:** a third way to a second post, after a failed write of the note. Ruling 233 struck the clause, and the plan says only what the code does | — |
| Depth check | O-2, O-3 | The wait of the main thread as measured; the switch-off without a `try` | 12, R9 |
| Depth check | O-4 | The 60 s can run out on a slow set-up | 6, "No test may hang" |
| Depth check | O-5 | M-26 needs the tests compiled again | 6, M-26; 13 |
| Depth check | O-6 | A tap while the app is open puts a second main screen on the first | 3.4 |
| Depth check | O-7 | A wrong clock can show a wrong year | 3.8, D |
| Depth check | O-8 | **Nothing to do:** 3.7 says it | — |

**Found beyond the gates while limit C and limit E were held against the code** (read; run by nobody):

1. *Connecting is given up after 30 s for all addresses of the server together* (`ImapConnection.java:213-233`), not for each address, as the depth check's section 4 has it. So an address where nothing answers does not make an attempt slow enough for limit C (a) by itself; a server that takes the connection and then says nothing does (3.7).
2. *After a settings event the next trigger can come sooner than 15 minutes:* a settings event that is handled while auto backup is on registers the trigger anew, and the new one can run at the next message, without a wait of 15 minutes (run by the depth check with WorkManager's own reckoning, outside the app): `App:373-379` cancels the content trigger and registers it anew (3.7).
3. *Limit C (b) also touches a refusal that is already known.* The plan and the contract's limit (3) said without a condition that such a refusal "is not affected". That holds for slow attempts only (3.7; section 11 (A)).
4. *The two cures that the plan names do not cure all of limit C.* The option of 3.8 and SC-10's option (b) help with slow attempts; in case (b) no attempt starts, and neither helps (3.8; SC-10).
5. *Limit E needs no deletion:* a Skip, or switching a kind off, can leave a backup with nothing to send as well (3.8, E).

## 1. Start Conditions, the Story's Facts at HEAD, and the Ledger of Its Criteria

Each condition has a stop rule: if it does not hold, the developer stops and reports, and changes nothing.

| # | Condition (the story's number) | Checked by |
|---|--------------------------------|------------|
| C1 | `START` is the commit on `sdlc/modernization-plan` that holds this amended plan. `29db9ff8`, which holds the change record of C3 as implemented, is its ancestor, and its code is that of `83d6272f`: no file under `app`, `k9mail-vendored`, `build.gradle`, `settings.gradle`, `gradle` or `gradle.properties` has changed since (**run** for HEAD `29db9ff8`: `git diff --name-only 83d6272f 29db9ff8` over these prints nothing) | I0: `ancestor-exit=0` twice, nothing before `changed-since-code`; `state start` |
| C2 | (1) Stories U-088, U-085 and BUG-049 are `done` and committed (**read** in their front matter at HEAD; U-083 and U-086, the other two dependencies, are `done` too) | I0: five times `status: done` |
| C3 | (3) **The change record for the contracts is `implemented` and applied: CR-026, at `29db9ff8`** (Amendment A1; **run**: `status: implemented` in the record at that commit, and `git rev-parse 29db9ff8:<path>` for each document). In Git's form with LF: CNTR-MODERNIZATION-004, now v9, **`3ebbbe87cafa8e77a39791df51ad9e6704ec4a10`**; CNTR-MODERNIZATION-005, amended in place, **`dc4d4fa2523c845a35796371f35194f6cc1dbbf8`**; DES-MODERNIZATION-005, with its row, **`dfd37397d623a971606eebab1f3b1b4af6a6277b`**; CNTR-MODERNIZATION-006, which the record does not edit, `a89a49cf01f87fb73da5d52de94f03f7be423a2c` as before. The three changed documents are `approved` (**run**: their `status:` at that commit). **At `START` nothing under `sdlc/artifacts/design/contracts` and `sdlc/artifacts/design/modernization` differs from `29db9ff8`,** in the commit or in the working tree | I0: the record's `status:`; four lines of a blob and a file's name; `v9`; nothing before `documents-end` |
| C4 | (2) Story U-088 gives what this story needs: below, **read** at HEAD, with ruling 230 (1) | this section |
| C5 | (4) PO-Y stands; rulings 195, 196 and 230 to 235 stand; the working assumptions WA-1 to WA-5 are as the story has them, and story U-088's WA-3 and WA-4 are as that story built them. **If the owner overrules one, this plan is amended first** (section 12 says where each decides something) | the story's notes; the brief; row D14 |
| C6 | (5) WorkManager is 2.9.1 (**read**: `app/build.gradle:155`) | I0 |
| C7 | (6) No other work item is being built; 1164 tests; the gate is green at `START` | I0 |
| C8 | The brief names a work folder outside the repository | row D12 |

**Start condition 2, read at HEAD** (ruling 230 (1) binds the reading; **no difference from it was found**).

1. *An attempt with a refusal never returns success, for every type.* **True of a pass** (`BW:471`: a pass with a noted refusal ends in `endRefused`, which returns a retry or a failure for every type, `:518-533`). **A run can return success in one case** (`BW:631`: `attempt.beginPass()` empties the refused kinds before the second pass after a renewed XOAUTH2 login). That attempt has `successful == true` and an empty `refused`: it is complete in this story's sense, as ruling 230 (1) says.
2. *At the end of an attempt the worker knows, in one place and in a form of its own:* `BackupWorker.attempt` (`BW:123-124`), a `BackupAttempt` (`BW:840-887`) with (1) `didBackup`, (2) `successful`, (3) `refused` (a map of kind to the server's filtered text), (4) `goneThrough`, (5) `failedOtherwise`, and `knownAtStart`. `didBackup` becomes true in `backUpAtItsTurn` (`BW:205`), after both ends because auto backup is off (`:143`, `:197`), and never for a Skip, which does not go through the turn (`:153-154`). **It does not say whether the result is a retry or a failure:** scope concern SC-1.
3. *A refusal that ends an automatic backup returns `Result.failure()` with the reason `message_refused` and the refused kinds:* `refusalData()` (`BW:540-546`), given to `retryOrGiveUp` as the failure's data (`:532`; `Retry:36`).

**"Gone through" is read as story U-088 built it** (ruling 230 (2)): `goneThrough` is filled only by `endPass` (`BW:883-886`), which `passEnded` calls when a pass has ended and nothing but, at most, refusals failed (`:326`, `:470`, `:647`); `beginPass` empties it (`:872-876`). **So `goneThrough` is empty whenever `failedOtherwise` is true** (derived from these four places): an attempt that ended on another failure has gone through no kind.

**The story's facts, read again at HEAD: what moved.**

| Fact | At HEAD |
|------|---------|
| F-1 | True: `git grep` for `.notify(` over `app/src/main` finds nothing (**run**). The foreground request is at `BW:133-136`, its notification at `:700-723`, the id 1 at `:729`; the restore's id 2 at `RestoreWorker.kt:718` |
| F-2 | `MainViewModel.kt:148`, `:200-227` (moved by story U-088); the contract's known gap is at `CNTR-MODERNIZATION-004-backup-scheduler.md:372` since CR-026, which reworded it: the worker counts, the screen does not observe |
| F-3 | Unchanged: `AndroidManifest.xml:69`; `MainActivity.java:162`, `:514-525`, `:536-538` |
| F-4 | Unchanged: `App.java:94`, `:245-247`, `:349-355`. **The channel is created after WorkManager is initialised** (`:231-236` before `:245-247`), in the same `onCreate` |
| F-5 | `BW:177-182` (the two types by name); `WorkManagerScheduler.kt:155-160`, `:297-304` unchanged |
| F-6 | `Retry:29-37` (moved); a refused login `BW:332-335`, a missing permission `:342-344`, the broad catch `:169-173`. WorkManager's `WorkerWrapper` was not read again (story U-088's reviews read it) |
| F-7 | Unchanged: `preferences.xml:267-271`; `Preferences.java:261-263`, whose getter still has no caller (**run**: one hit, the declaration) |
| F-8 | `Store:67-78`; `getMostRecentSyncedDate` is now at `:360-365`; `StatusPreference.java:377-390` |
| F-9 | Unchanged: `arrays.xml:74-106`; `Defaults.java:15`, `:19` |
| F-10 | `BackupItemsFetcher.java:409-417` (a failed query of MMS, calls or forward SMS gives an empty answer), `:157`, `:194`, `:213` (the SMS are left to the next backup); the lines moved with story U-085, the behaviour is as the fact says |
| F-11 | `BackupTurnFixtures.kt:120-123`, `AutoBackupOffRunTest.kt:253-258` unchanged; `currentTimeMillis` occurs at `compat/SmsReceiver.java:64`, `BW:716` and `RestoreWorker.kt:705`, none behind a clock that can be set (**run**) |
| F-12 | Unchanged: `MainSettings.java:80-85` (the removal of the account), `:93-96` (Reset); both call `clearLastSyncData()`, now at `Store:386-399` |
| "Affected Code" | `doWork()` is `BW:126-174`; `backUpAtItsTurn` `:195-207`; `App.rescheduleJobs()` `:371-386`. **`backUpAtItsTurn` is not edited:** its early return is a return of `resultOf` like the others |

**Ledger.** Every criterion, and where it is answered.

| Criterion | Answer | Where |
|-----------|--------|-------|
| AC-1 (a) to (l) | Built. Tests C1 to C15; each row of the table traced through the code | 3.2; 6 |
| AC-2 (a) | Built: one test for each of the six reasons, through `doWork` (C16 to C21). **A failure before the attempt has begun its work is not counted** (the contract names it; ruling 232 (4)); no test makes one | 2.1; 3.2; 6 |
| AC-2 (b) | Built: C22 to C29, C35. **The restore has no test:** `RestoreWorker.kt` is not edited and has no call of the new class (the end gate's search and numstat) | 3.2; 6; SC-6 |
| AC-3 (a) to (d) | Built: C30 to C36, N8; (c) with the real `App`: A1, A2 | 3.2, 3.3; 6 |
| AC-4 (a) to (c) | Built: N1 to N9. **By (b) as written, the attempt that posts has just dated the kinds it went through:** the text then gives them the time of that attempt (3.4; SC-8) | 3.4; 6 |
| AC-5 (a) to (c) | Built: N10 to N12. N12 also reads "alert once" (Amendment A1; SC-12) | 3.4; 6 |
| AC-6 | Built with the channel: N13 to N18. The permission's refusal is the same check on the platform and is in no test (P-3) | 3.5; 6 |
| AC-7 | No code of this story asks for the foreground or changes the status row. Rests on unchanged files, on the existing `BackupWorkerForegroundTest` (`automaticTypes_doNotRequestForeground`, `userStartedTypes_requestForegroundOnce`) and on C1, C9 and C10, whose reader lists every notification that is shown | 6; SC-6 |
| AC-8 | The clock: 3.6. The red run, the run after the rule, the suite, 41 injections, each with its full expected set | 6; 7 |
| AC-9 | No existing test is edited. **Which existing tests the change can reach was read** (section 6, "Existing tests"); the depth check ran all 1164 on the complete change, outside Gradle (section 13) | 6; row D5 |
| AC-10 | Five main files (four changed, one new), all in "Affected Code"; five new keys by name; 1164 becomes 1220; the gate | 7; 8 |
| AC-11 | The orchestrator's. The count's begin and end can be seen in the log; the notification cannot | 10 |
| IC-1 | `doWork` and `resultOf` | 3.1 |
| IC-2 | The attempt's record, and one comparison with `Result.retry()` | 3.1; SC-1 |
| IC-3 | The eight named files and folders are not edited; `resultOf` returns what `doWork` returned | 3.1; 4; `I6-cr.txt` |
| IC-4 | `BackupWorker.now`; the 24 hours are a private constant | 3.6 |
| IC-5 | CR-026, implemented at `29db9ff8`, before the plan gates. Its words govern; what it did otherwise than this plan's first text proposed | 11 |
| P-1 to P-6 | 3.1 (P-1); 3.3 (P-2); 3.5 (P-3); 3.7 (P-4, P-5); 10 (P-6) | |
| Ruling 230 (3) | The limits in plain words, and the rule that does not count failures as an option with its cost | 3.8 |
| Rulings 231 to 233 | The scope concerns as ruled (section 12); C24 corrected; limit (11) confirmed (3.3); of a failed write of the note "posted" this plan says only what the code does (section 11) | Amendment A1 |
| Rulings 234 and 235 | SC-12 ruled as option (a); limit C put right; limit E added; the gates' findings taken as text | Amendment A2 |
| Ruling 228 (1) of story U-088 | The sentence of the loop's comment is reworded (edit R-5) | 4 |

## 2. What Is True at HEAD

### 2.1 Every way `doWork` ends (traced)

`doWork` (`BW:126-174`) returns a result from the places below, or throws. Nothing looks at the result (F-1, F-2).

| # | Where | What ends there | Returns | The attempt's record then |
|---|-------|-----------------|---------|---------------------------|
| 1 | `:143` | An `INCOMING` or `REGULAR` run that starts while auto backup is off | `Result.success()` | `didBackup` false |
| 2 | `:197` | Such a run whose turn comes while auto backup is off | `Result.success()` | `didBackup` false |
| 3 | `:154`, `:256-283` | A Skip: done, or a missing permission | success, or `failure(missing_permission)` | `didBackup` false |
| 4 | `:327`, `:648` | Nothing to back up, in the first pass or in the second | success | `successful` |
| 5 | `:474` | The loop has ended and nothing was refused | success | `successful` |
| 6 | `:471`, `:518-533` | The loop has ended with a refusal and nothing else failed | `MANUAL`: failure. Others: retry, or failure at the cap or at attempt 0 with a known refusal | `refused` not empty, `failedOtherwise` false |
| 7 | `:332-335` | A refused login | `failure(auth_failed)` | `failedOtherwise` |
| 8 | `:336-341` | A `MailException` in the run's work with its transport | retry, or failure at the cap; **in a cancelled run it throws** (`:339`) | `failedOtherwise` |
| 9 | `:342-344` | A missing permission | `failure(missing_permission)` | `failedOtherwise` |
| 10 | `:329-331`, `:611-666` | A refused XOAUTH2 login: the second pass's own end (rows 4 to 6), or `auth_error_after_refresh`, `token_refresh_failed`, `auth_error` | success, retry or failure | by the second pass |
| 11 | `:165-168` | A `MailException` before the run's work with its transport: no kind is switched on (`:673-679`), or the first transport cannot be created (`:214`). Both stand behind `attempt.begin` (`:205`) for every type but a Skip | retry, or failure at the cap; **also in a cancelled run** (no check there) | `failedOtherwise`; for a Skip `didBackup` false |
| 12 | `:169-173` | Any other exception | `failure(<the exception's message>)`; **in a cancelled run it throws** (`:170`) | `failedOtherwise`; **`didBackup` false if it was thrown before `attempt.begin`** (`:205`) |
| 13 | `:135`; `:409`, `:436`, `:519` | An exception of the foreground request; a check for a cancellation | throws | not asked |

**Three things follow, and the design uses them.** (a) *A run whose job is cancelled can still return a result:* rows 7, 9 and 11 have no check, and a run that is cancelled during its last upload meets no further check of the worker's own. Behind that upload stands one `setProgress`: it returns at once if the update has been stored by then, and otherwise suspends, and a cancelled job then ends there as a cancellation (**read** for Amendment A2 in work-runtime 2.9.1's class file of `CoroutineWorker`; the plan review's C-2). So such a run returns its success only in the first case (rows 4 and 5; CNTR-MODERNIZATION-004, Error Handling: "A run that meets no further cancellation check may finish normally; WorkManager does not apply the `Result` of a stopped run"). (b) *For a backup, a returned success and `successful` go together* (rows 4, 5 and 10: `passEnded` stands right before each success, and a pass with a refusal never reaches one). Between `passEnded` and the return stand a log line, the closing of the folders (`:481`, which "does not throw" by the port's contract), the closing of the cursors (`BackupCursors.java:101-109`, which catches) and the closing of the transport (`WC:113-115`, which catches). **If one of them threw all the same, the result would be a failure and the record would still say `successful`:** the rule reads the record and would take the attempt for complete. Read, not run; named in "Not verified". (c) *Between the head of `doWork` and `attempt.begin`* (`:126-205`, **read** again for Amendment A1) an automatic run reads the setting (`:143`), waits for its turn (`:163`) and reads the setting again (`:197`); a `MANUAL` run also asks for the foreground (`:135`) and may set a progress (`:201`). An exception there ends in row 12 or 13 with `didBackup` false. **The rule asks `didBackup`, so such a failure is not counted.** The contract's bullet says it: "A failure before the attempt has begun its work is not counted; for an automatic backup only an unexpected exception could be one" (ruling 232 (4)).

### 2.2 The two neighbours of the place (read)

- **The turn** (`Turn:44-55`): `BackupTurn.take` gives the turn back in a `finally` before it returns. What stands after it in `doWork` is outside the turn. Two runs (an `INCOMING` and a `REGULAR` one, or one of them and a `MANUAL` one) end one after the other in their work, but their last lines can run at the same time on two threads.
- **The settings event** (`App.java:280-291`, `:371-386`; `FlowCollectHelper.kt:24-37`): handled on the main thread. `App` sets a thread policy that detects disk writes on the thread that creates the application, in every build (`:388-395`): a `commit()` there is such a write, an `apply()` is not. `rescheduleJobs()` has one caller, that handler (`:289`; **run**: a search). The settings screen emits the event from a message it posts in `onPreferenceChange` (`SMSBackupPreferenceFragment.java:35-51`), and androidx.preference 1.1.0 then writes the changed setting itself with an `apply()` (`Preference.persistBoolean` and `tryCommit`: **read** in its class file), so the setting's own write is handed over before the event is handled. A start of the process or of the main screen does not emit the event (CNTR-MODERNIZATION-004, Rule 4b).

## 3. The Change

### 3.1 The one place (IC-1, IC-2, IC-3; P-1)

`doWork` after the change (the tool writes it; **compiled**):

```kotlin
    override suspend fun doWork(): Result {
        val backupType = inferBackupType()
        val result = resultOf(backupType)
        // U-089 (IC-1): every result that doWork returns comes past here, whichever line of resultOf returned it:
        // a success, a retry, a failure, the failure of the broad catch, and both ends because auto backup is off.
        // No turn of BackupTurn is held here. A run that ends by throwing, as a cancelled one does, does not come
        // here. A result that is returned while the run's job is cancelled is not handed on either, a success no
        // more than a failure (CNTR-MODERNIZATION-004 v9, Error Handling: WorkManager does not apply the result
        // of a stopped run).
        if (currentCoroutineContext().isActive) {
            BackupFailureNotice(applicationContext, preferences).attemptEnded(backupType, attempt, result == Result.retry(), now())
        }
        return result
    }

    /** The run from its foreground request to its result: what doWork did before U-089, with the type handed in. */
    private suspend fun resultOf(backupType: BackupType): Result {
```

`resultOf` is the old body of `doWork` from its second statement on, word for word; the type, which the old body inferred in its first statement, is handed in (edits R-3 and R-4).

- **Every returned result passes the place** (P-1; **traced** against the table of 2.1). Each `return` and each value of the `try` in rows 1 to 12 is a return of `resultOf`, and `doWork` has no other source of a result than `val result = resultOf(backupType)`. Rows 2 to 10 return from functions that `resultOf` calls, row 1, 11 and 12 from `resultOf` itself. **The result the attempt returns is the one `resultOf` gave** (`return result`): IC-3.
- **A run that ends by throwing does not pass it** (row 13, and rows 8 and 12 in a cancelled run): the exception leaves `resultOf` and `doWork`; there is no `finally`. Injection M-34 puts a catch there, and test C22 fails under it.
- **A result returned while the run's job is cancelled is not counted** (rows 7, 9, 11, and 4 and 5 after a cancel during the last upload): the place asks the job, as `rethrowIfCancelled` does (`WC:50-52`). Neither a failure (C23) nor a success (C24) counts: WorkManager does not apply such a result, and the work is run again or is replaced. **For a success this was the plan's reading; ruling 231 (2) rules it so, and the contract's bullet says it** ("a result that is returned while the job is cancelled, a success too"). **The job is asked once, right before the hand-over.** A cancel that arrives between that check and the return of `doWork` is not seen: the result is then counted, although WorkManager does not apply it (reasoned from the order of the statements; run by nobody). In between stand a wait for the lock, the count and perhaps the post. A success counted so was a complete backup; a failure counted so begins a stretch, or posts, for an attempt that WorkManager does not record. The attempt's result stays the same, and no check in the code can close the window.
- **What the place reads** (IC-2; ruling 231 (1)): the type, the attempt's record, the clock, and `result == Result.retry()`. `Result.retry()` is public API; the equality of two retries is that of their class (**read** in work-runtime 2.9.1's class file: `ListenableWorker$Result$Retry.equals` compares `getClass()`). No restricted class is named, no output data and no exception's text is read.
- **Outside the turn** (P-1; 2.2). Two attempts can reach the place at the same time, and the settings event runs on the main thread. `BackupFailureNotice` therefore holds one lock of the process, `LOCK`, around everything that reads the stored stretch and then writes it or posts: `attemptEnded` and `autoBackupSwitchedOff`. Inside the lock the count reads the setting "auto backup": it is read when the attempt ends, not when it started or failed (the contract's words). **So two attempts cannot both post** (the second one finds the note of the first: both the post and the note stand inside the lock), **and no write is lost** (each read-then-write is inside the lock). **The lock keeps each count whole, not the order of the counts:** the turn has been given back before the place is reached, so a thread that stands still there for the length of a whole backup would count its attempt after the next one's (reasoned); the stretch is then off by one attempt. The lock is held for at most two commits (the kinds' times, and either the stretch or the note) and three calls of the notification manager (two questions and the post); it is taken once in an attempt, after the turn has been given back, so it cannot keep a turn.
- **The lock does not cover Reset and the removal of the account**, which call `clearLastSyncData()` under the record's lock of `Store`. Followed for each order (**derived**): the note "posted" is written by `setFailureNotified()` only while the stretch's time is stored, looked for and written under that record's lock (3.3), so a Reset that falls between an attempt's read and its note leaves no note without a stretch. What can happen: an attempt that has read the stretch posts its notification although Reset has just forgotten the stretch (the notification stays, as AC-3 (d) lets one stay; **this is the second of the two exceptions to "once per stretch" in the contract's limit (4)**, the first is in 3.3); and an attempt that completes at that moment writes the times of its kinds after Reset has removed them (they are true: that backup was complete then).

### 3.2 The rule (AC-1 to AC-3)

`BackupFailureNotice` after the change, in full (the tool makes it from file F-1 and the edits R-6 to R-8 and T-1 to T-4; **compiled**; the scratch copy and the tool's result are the same blob):

```kotlin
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
package com.zegoggles.smssync.service

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.zegoggles.smssync.App
import com.zegoggles.smssync.R
import com.zegoggles.smssync.activity.MainActivity
import com.zegoggles.smssync.preferences.DataTypePreferences
import com.zegoggles.smssync.preferences.Preferences
import java.text.DateFormat
import java.util.Date

/**
 * U-089 (CNTR-MODERNIZATION-004 v9, Error Handling, "One notification after a day of failed automatic backups").
 *
 * BackupWorker hands in each attempt that has a result while its job is active ([attemptEnded]). An attempt of an
 * automatic backup (INCOMING or REGULAR) that began its work and is not complete is a failure, if auto backup is
 * on when it is handed in. If no stretch is stored, the failure begins one: its time is stored. If the failure
 * will not be retried, the stretch began 24 hours ago or earlier and no note says that the notification was
 * posted, the notification is posted, if the app may post, and that is then noted. An attempt that is complete,
 * of any type of backup, ends the stretch: the time and the note are removed, and so is the notification.
 * [autoBackupSwitchedOff] forgets the stretch and removes the notification too.
 * DataTypePreferences.clearLastSyncData forgets the stretch and removes no notification.
 *
 * What an attempt was is read from BackupWorker's own record of it. "Complete" is [BackupAttempt.successful]: the
 * attempt did a backup, and its last pass ended without a refusal and without another failure. A Skip and a run
 * that ended because auto backup is off did no backup and count for nothing. A failed MANUAL or BROADCAST_INTENT
 * backup counts for nothing either: BackupType.isBackground() is true for BROADCAST_INTENT and is not asked here.
 *
 * BackupWorker calls [attemptEnded] outside the turn of BackupTurn, so two attempts can end at the same time,
 * and App calls [autoBackupSwitchedOff] on the main thread. Both read the stored stretch and then write it, and
 * both do so under [LOCK].
 */
class BackupFailureNotice(private val context: Context, private val preferences: Preferences) {

    /**
     * BackupWorker.doWork calls this when it has its result, and only while the run's job is active; that check
     * stands there. [attempt] is the worker's record of the attempt, [willBeRetried] says that the result is a
     * retry, [now] is the worker's clock in milliseconds. A RuntimeException thrown in here is logged as one
     * warning and goes no further, so doWork returns the result it had; an Error is not caught. (A
     * SecurityException of the post has a catch of its own in [failed].)
     */
    internal fun attemptEnded(type: BackupType, attempt: BackupAttempt, willBeRetried: Boolean, now: Long) {
        try {
            synchronized(LOCK) { count(type, attempt, willBeRetried, now) }
        } catch (e: RuntimeException) {
            Log.w(BackupWorker.TAG, "BackupWorker: the count of failed automatic backups, or its notification, failed", e)
        }
    }

    /**
     * Forgets the stretch and removes the notification; the kinds' times stay. The stretch is gone for this
     * process at once, and the settings file is written later (an apply(): App calls this on the main thread).
     * A process that ends before that write keeps the old stretch, and its note if it had one, in the file
     * (CNTR-MODERNIZATION-004 v9, limit (11) of the bullet named above).
     */
    fun autoBackupSwitchedOff() {
        synchronized(LOCK) {
            preferences.dataTypePreferences.clearFailureStretchLater()
            NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
        }
    }

    private fun count(type: BackupType, attempt: BackupAttempt, willBeRetried: Boolean, now: Long) {
        val store = preferences.dataTypePreferences
        // An attempt that is complete, and one that will not be retried and failed on nothing but refusals, date
        // the kinds they went through. An attempt that did no backup went through none.
        if (!attempt.failedOtherwise && !willBeRetried) store.setGoneThroughAt(attempt.goneThrough, now)
        val automatic = type == BackupType.INCOMING || type == BackupType.REGULAR
        if (attempt.successful) {
            completed(store)
        } else if (attempt.didBackup && automatic && preferences.isAutoBackupEnabled) {
            failed(store, gaveUp = !willBeRetried, now = now)
        }
    }

    /**
     * A complete backup: the stored time and the note are removed in one write, and the notification is removed,
     * whether a stretch was stored or not (DataTypePreferences.clearLastSyncData can leave one shown without a stretch).
     */
    private fun completed(store: DataTypePreferences) {
        if (store.failingSince != DataTypePreferences.NO_TIME) {
            Log.i(BackupWorker.TAG, "BackupWorker: a backup is complete; the count of failed automatic backups ends")
        }
        store.clearFailureStretch()
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }

    /**
     * A failure: an attempt of an automatic backup that began its work and is not complete, while auto backup is on.
     * [gaveUp]: it will not be retried.
     */
    private fun failed(store: DataTypePreferences, gaveUp: Boolean, now: Long) {
        var since = store.failingSince
        if (since == DataTypePreferences.NO_TIME || since > now) {
            // No stretch is stored: this failure begins one. Or the stored time lies in the future (for instance
            // because the phone's clock was set back behind the first failure): it becomes the current time, the
            // day begins anew, and the note of a posted notification stays as it is.
            since = now
            store.setFailingSince(now)
            Log.i(BackupWorker.TAG, "BackupWorker: an automatic backup failed; the day after which the owner is told begins now")
        }
        if (!gaveUp || now - since < DAY_MS || store.isFailureNotified) return
        val manager = NotificationManagerCompat.from(context)
        if (!mayPost(manager)) {
            Log.w(BackupWorker.TAG, "BackupWorker: automatic backups have failed for a day, but the app may not post notifications")
            return
        }
        try {
            manager.notify(NOTIFICATION_ID, notification(now))
        } catch (e: SecurityException) {
            // notify threw a SecurityException after mayPost had said yes. Nothing is noted, so the next automatic
            // attempt that gives up asks again.
            Log.w(BackupWorker.TAG, "BackupWorker: automatic backups have failed for a day, but the notification was refused", e)
            return
        }
        store.setFailureNotified()
        Log.i(BackupWorker.TAG, "BackupWorker: automatic backups have failed for a day; the owner is told by a notification")
    }

    /**
     * Asks the platform two things: whether the app's notifications are enabled, and whether the app's channel has
     * another importance than "none". A channel that the platform does not know counts as not blocked; before
     * Android 8 it knows none.
     */
    private fun mayPost(manager: NotificationManagerCompat): Boolean =
        manager.areNotificationsEnabled() &&
            manager.getNotificationChannelCompat(App.CHANNEL_ID)?.importance != NotificationManagerCompat.IMPORTANCE_NONE

    /**
     * The notification: the fixed title; the text of [text], also as the big text; a content intent for
     * MainActivity, immutable, without an action and without extras; auto-cancel; private visibility, with a
     * public version that has the title and the icon alone; "alert once"; and [now] as its time.
     */
    private fun notification(now: Long): Notification {
        val title = context.getString(R.string.notification_auto_backup_failing_title)
        val text = text()
        val opensTheApp = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val titleAlone = NotificationCompat.Builder(context, App.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .build()
        return NotificationCompat.Builder(context, App.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(opensTheApp)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setWhen(now)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(titleAlone)
            .build()
    }

    /**
     * The kinds that are enabled now, in the order of DataType, each with its stored time
     * (DataTypePreferences.getGoneThroughAt; the default locale's medium date and short time) or "not known"; then
     * what the owner can do. With no kind enabled, only the latter. It is made of the kinds' names, those times and
     * three fixed texts, and of nothing else.
     */
    private fun text(): String {
        val store = preferences.dataTypePreferences
        val whatToDo = context.getString(R.string.notification_auto_backup_failing_action)
        val kinds = store.enabled()
        if (kinds.isEmpty()) return whatToDo
        val format = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        val times = kinds.joinToString(", ") { kind ->
            val at = store.getGoneThroughAt(kind)
            val time = if (at == DataTypePreferences.NO_TIME) {
                context.getString(R.string.notification_auto_backup_failing_not_known)
            } else {
                format.format(Date(at))
            }
            context.getString(kind.resId) + " " + time
        }
        return context.getString(R.string.notification_auto_backup_failing_last, times) + " " + whatToDo
    }

    companion object {
        /** The notification's id. 1 is the backup's progress notification, 2 the restore's. */
        const val NOTIFICATION_ID = 3

        private const val DAY_MS = 24 * 60 * 60 * 1000L

        /** One for the process: every BackupFailureNotice reads and writes the same stored stretch. */
        private val LOCK = Any()
    }
}
```

**How each kind of attempt is told** (from the record, never from the result but for "retry"):

| | `didBackup` | `successful` | Counts as |
|---|---|---|---|
| A backup that ended without a refusal and without another failure (2.1, rows 4, 5, 10) | true | true | **complete:** ends the stretch, whatever its type (WA-5), also `BROADCAST_INTENT` (WA-4) |
| A backup with a refusal, or with any other failure (rows 6 to 12) | true | false | **a failure**, if the type is `INCOMING` or `REGULAR` and auto backup is on when the attempt ends; it **gives up** if the result is not a retry. For `MANUAL` and `BROADCAST_INTENT`: nothing |
| A Skip, done or failed; a run that ended because auto backup is off (rows 1 to 3); a failure before the attempt has begun its work (2.1 (c)) | false | false | **nothing** |
| A run whose job is cancelled | not asked | not asked | **nothing** |

**AC-1, row by row** (**traced** through `count`, `completed` and `failed`; T+n is the time `doWork` is given by its clock when it ends).

| Row | Attempts | What the code does | Result |
|-----|----------|--------------------|--------|
| (a) | fails at T; gives up at T+2 h … T+23 h 59 min | T: no stretch, so the time T is stored; a retry posts nothing. Later: `now - since` is below `DAY_MS` | nothing (C1) |
| (b) | gives up at T+24 h; or at T+26 h | `now - since < DAY_MS` is false at exactly 24 h; not noted; posted; noted | posted (C2, C3) |
| (c) | gives up again; the owner swipes it away; gives up again | `store.isFailureNotified` is true: `failed` returns before it posts | not again (C4, C5) |
| (d) | fails at T; complete at T+20 h; gives up at T+25 h | `completed` removes the time and the note; at T+25 h there is no stretch: the time T+25 h is stored | nothing; since T+25 h (C6) |
| (e) | after (b): complete; fails; gives up a day later | `completed` removes the note with the time; the new stretch is posted like the first | posted again (C7) |
| (f) | fails at T; at T+20 h an attempt stores the MMS and the call and is refused for the SMS; gives up later | the attempt of T+20 h has a refusal: `successful` is false, the stretch stays | posted at the first give-up from T+24 h on (C8) |
| (g) | complete at T−5 d; gives up at T | no stretch at T: the time T is stored; `now - since` is 0 | nothing (C9) |
| (h) | fails at T; a retry at T+25 h; then complete | `gaveUp` is false: `failed` returns before it posts | nothing (C10) |
| (i) | gives up at T; the process ends; gives up at T+24 h | the time is written by `setFailingSince` with a `commit()` before `doWork` returns; a new process reads it from the settings file | posted (C11: the commit, and a second worker; a process that ends is not simulated) |
| (j) | the stored time is later than now | Only a failure does this (`failed`): `since > now`, so the time becomes now, with the log line of a first failure; `now - since` is 0, nothing is posted; the note is not touched, so the day begins anew and a stretch that has had its notification gets no other | C12, C13 |
| (k) | `INCOMING` fails at T; `REGULAR` gives up at T+24 h | one stored time for both types | posted (C14) |
| (l) | `REGULAR` runs; auto backup is switched off and the event handled; the run fails; on again seven days later; gives up | the event's handler forgets the stretch (3.3); the run ends with the setting off: not counted; seven days later there is no stretch | nothing; since that attempt (C15) |

**AC-2.** (a) A refusal, new (a retry) or known (a failure at once, by story U-088's WA-4), a connection error, a refused login, a missing permission and an unexpected exception are rows 6, 8, 7, 9 and 12 of 2.1: each has `didBackup` and not `successful`, and each stores the time (C16 to C21). **One edge, which the contract names:** a failure before the attempt has begun its work has `didBackup` false and is not counted (2.1 (c)); no test makes one (C21 throws at the upload, behind that point). (b) A cancelled attempt: 3.1 (C22 to C24). An automatic attempt that fails while auto backup is off: the setting is read at the place (C25; C15 with the event). A `MANUAL` or `BROADCAST_INTENT` attempt: `automatic` is false (C26 to C28). A Skip: `didBackup` is false (C29, C34). A run that ends because auto backup is off: `didBackup` is false (C35). A restore: `RestoreWorker.kt` has no call of the class.

**AC-3.** (a) `completed`: one commit removes the time and the note; the notification is cancelled **at every complete backup, whether a stretch is stored or not**, because Reset can leave a shown notification without a stretch (AC-3 (d)). (b) 2.1, rows 1 to 3. (c) `App.rescheduleJobs()`, in the branch for "auto backup is off", calls `autoBackupSwitchedOff()` after `cancelWaitingAutomatic()` (edit R-11): the stretch is forgotten with an `apply()` (2.2) and the notification cancelled; the kinds' times stay. That branch runs at every settings event that is handled while auto backup is off, not at the switch alone. With auto backup on the handler forgets nothing (A2). (d) `clearLastSyncData()` removes the five keys in its own commit and cancels nothing (edit R-9).

### 3.3 The store (P-2)

The new block of `DataTypePreferences.java` (edit N-2; **compiled** with `-Werror`):

```java
    // -------------------------------------------------------------------------
    // U-089: what BackupFailureNotice keeps in this preferences file. A stretch of failed automatic
    // backups has two keys: its time, which BackupFailureNotice stores at a failure, and a note that
    // its notification has been posted. setFailureNotified writes the note only if the time is
    // stored, and each of the three functions that remove the time removes the note in the same
    // write. Each kind has one more key: a time that BackupFailureNotice stores for the kinds an
    // attempt went through. The times are longs, in milliseconds as the worker's clock gives them.
    // The functions below store and forget; BackupFailureNotice decides.
    // -------------------------------------------------------------------------

    /** What a getter of a time answers when none is stored. */
    public static final long NO_TIME = -1L;

    private static final String FAILING_SINCE_KEY = "auto_backup_failing_since";
    private static final String FAILURE_NOTIFIED_KEY = "auto_backup_failure_notified";
    private static final String GONE_THROUGH_AT_KEY_PREFIX = "backup_gone_through_at_";

    private static String goneThroughAtKey(DataType dataType) {
        return GONE_THROUGH_AT_KEY_PREFIX + dataType.name();
    }

    /** @return the stored time of the stretch ({@link #setFailingSince}), or {@link #NO_TIME} */
    public long getFailingSince() {
        return sharedPreferences.getLong(FAILING_SINCE_KEY, NO_TIME);
    }

    /** Stores the stretch's time, with a commit(). The note is left as it is. */
    public boolean setFailingSince(long time) {
        return sharedPreferences.edit().putLong(FAILING_SINCE_KEY, time).commit();
    }

    /** @return whether the note is stored ({@link #setFailureNotified}) */
    public boolean isFailureNotified() {
        return sharedPreferences.getBoolean(FAILURE_NOTIFIED_KEY, false);
    }

    /**
     * Notes, with a commit(), that the stored stretch has had its notification. The look for the stretch
     * and the write are one step under the record's lock, which {@link #clearLastSyncData} holds too.
     *
     * @return true when the note was written; false when no stretch is stored (nothing is written then)
     *         or when the commit failed
     */
    public boolean setFailureNotified() {
        synchronized (SMS_RECORD_LOCK) {
            return sharedPreferences.contains(FAILING_SINCE_KEY)
                && sharedPreferences.edit().putBoolean(FAILURE_NOTIFIED_KEY, true).commit();
        }
    }

    private boolean hasFailureStretch() {
        return sharedPreferences.contains(FAILING_SINCE_KEY) || sharedPreferences.contains(FAILURE_NOTIFIED_KEY);
    }

    /** Forgets the stretch and its note in one commit(). Writes nothing when neither is stored. */
    public void clearFailureStretch() {
        if (hasFailureStretch()) {
            sharedPreferences.edit().remove(FAILING_SINCE_KEY).remove(FAILURE_NOTIFIED_KEY).commit();
        }
    }

    /**
     * The same with apply(), for the main thread: both are gone for this process at once, and the file is
     * written later. A process that ends before that write keeps both in the file.
     */
    public void clearFailureStretchLater() {
        if (hasFailureStretch()) {
            sharedPreferences.edit().remove(FAILING_SINCE_KEY).remove(FAILURE_NOTIFIED_KEY).apply();
        }
    }

    /** @return the time that {@link #setGoneThroughAt} stored for {@code dataType}, or {@link #NO_TIME} */
    public long getGoneThroughAt(@NonNull DataType dataType) {
        return sharedPreferences.getLong(goneThroughAtKey(dataType), NO_TIME);
    }

    /** Stores {@code time} for each of these kinds in one commit(). Writes nothing for an empty set. */
    public void setGoneThroughAt(@NonNull Set<DataType> dataTypes, long time) {
        if (dataTypes.isEmpty()) return;
        final SharedPreferences.Editor editor = sharedPreferences.edit();
        for (DataType type : dataTypes) {
            editor.putLong(goneThroughAtKey(type), time);
        }
        editor.commit();
    }
```

| Key | Value | Written | Removed |
|-----|-------|---------|---------|
| `auto_backup_failing_since` | the stretch's time: that of its first failure, or of a later failure that found the stored time in the future; the worker's clock in milliseconds | `setFailingSince`, from `failed`: at the first failure of a stretch, and when the stored time lies in the future. One `commit()` | `clearFailureStretch` (a complete backup; `commit()`); `clearFailureStretchLater` (a settings event that is handled while auto backup is off; `apply()`); `clearLastSyncData` (Reset, the removal of the account) |
| `auto_backup_failure_notified` | `true` once `failed` has noted the post (the note follows the post: the two exceptions of the contract's limit (4)) | `setFailureNotified`, from `failed`, **after** the notification manager has taken the notification, and only while the time is stored. One `commit()` | with the time, in the same write, by the three functions above |
| `backup_gone_through_at_SMS`, `_MMS`, `_CALLLOG` | the time of the last attempt, of any type, that went through the kind and either was complete or was not retried and failed on nothing but refusals | `setGoneThroughAt`, from `count`: one `commit()` for all kinds of an attempt | `clearLastSyncData` |

All five are in the app's default settings file (`<package>_preferences.xml`), beside the watermarks and story U-088's marks; none holds anything of a message, of the server or of the account. They come into the code with this story's one code commit; no stored value of today changes, and after an update all five are absent (the story's limit 9).

**A process that ends between two writes** (P-2; **derived** from the order of the statements in `failed`, `completed` and `autoBackupSwitchedOff`; no test ends a process):

| The process ends | What is left | What follows |
|------------------|--------------|--------------|
| after the time is stored, before anything else | a stretch | as if the attempt had ended: nothing is lost |
| before `notify` | a stretch of a day, not posted | the next automatic attempt that gives up posts it: late, not lost |
| **between `notify` and the note** | the notification is shown (a notification outlives the process: general knowledge of the platform), and the stretch is not noted | the next automatic attempt that gives up posts once more under the same id: **the first of the two exceptions to "once per stretch" in the contract's limit (4).** The owner sees it as a second notification if the first is no longer shown by then (swiped away, tapped, or gone with a restart of the phone); one that is still shown is replaced under its id (general knowledge of the platform; the notification is set to alert once). **Each such end brings one more post; none is lost** |
| between the commit of `completed` and its `cancel` | no stretch; the notification is still shown | the owner's tap or swipe, or the next complete backup, removes it (the `cancel` does not ask for a stretch). No sentence of the contract has this case (section 11). If a new stretch posts before that, the post can be silent (3.8, "Three smaller things") |
| between the times and the rest of `count` | the kinds are dated, the stretch is as before | the next attempt decides again |
| **after the switch-off's `apply()` and before the settings file is written** (Amendment A1; the contract's limit (11); ruling 232 (2)) | in the file: the old stretch, and its note if it had one. The notification is gone (its `cancel` is a call to the system) | **Confirmed against the planned code:** `autoBackupSwitchedOff` calls `clearFailureStretchLater`, which removes both keys with `apply()` (R-7, N-2; **read**), because the event is handled on the main thread (2.2). In the next process nothing forgets the old stretch by itself: `rescheduleJobs()` runs only at the settings event, and a start of the process emits none (2.2). While auto backup is off, nothing counts and nothing posts. **If auto backup is on again,** the first automatic failure finds the old time: without the note, the first attempt that gives up 24 hours or more after that time posts at once; with the note, none is posted before a backup has been complete. That is the contract's sentence. **Two things beyond it** (section 11): the kept stretch is forgotten after all by the next settings event that is handled while auto backup is off (the event is also emitted by the settings of the kinds and of the schedules and by an update of the app: `AutoBackupSettings.java:19`, `AdvancedSettings.java:172`, `:203-205`, `:293`, `PackageReplacedReceiver.java:20-26`; **run**: a search), by the next complete backup, or by Reset; and if the setting's own write, which is an `apply()` too and is handed over first (2.2), was lost with it, the file says "on", the old stretch goes on as if nothing had been switched, and its notification is gone. How long the window is, is the platform's: an `apply()` changes the values in memory at once and queues the write of the file; a `commit()` writes everything that is in memory (**read by the depth check** in Android 15's class file of `SharedPreferencesImpl`; no other level was read). So the old stretch is kept only if the process ends before any later write to that file is finished. The setting's own write is queued before the stretch's, so losing the first and keeping the second is not possible (the depth check's reading). **Reasoned; the depth check ran it with a double of the settings and a thrown error in place of a process that ends** |

The other order, note first and post second, would lose the one notification of a stretch when the process ends between the two, and would note a notification that an error kept from being posted (AC-6). It is not built.

### 3.4 The notification (AC-4, AC-5)

- **Texts** (edit N-3; four new English strings; no other language file changes, and `app/lint.xml` sets `MissingTranslation` to `ignore`, as for story U-088's strings: **read**):

```xml
  <string name="notification_auto_backup_failing_title">Automatic backups are failing</string>
  <string name="notification_auto_backup_failing_last">Last complete backup: <xliff:g id="kinds_with_times">%1$s</xliff:g>.</string>
  <string name="notification_auto_backup_failing_not_known">not known</string>
  <string name="notification_auto_backup_failing_action">Open the app and tap Backup to try it.</string>
```

- **Title and text** (AC-4 (a), (c)): the functions `notification` and `text` above. The kinds are those that are switched on **when the notification is written**, in the order SMS, MMS, call log, under the names of `DataType.resId` (`SMS`, `MMS`, `Call log`: `strings.xml:290-292`, **read**). The time is `java.text.DateFormat.getDateTimeInstance(MEDIUM, SHORT)` of the phone's locale, the class the idle row uses for "Last item backed up" (`StatusPreference.java:387-389`; the row takes the default lengths, with seconds). `not known` stands for a kind without a stored time. With no kind switched on, the text is the last sentence alone. The whole text is also set as the big text; what an opened notification then shows is the platform's (general knowledge; seen by nobody). **Nothing else can come into it:** the function `text` reads the kinds, their times and three fixed strings (the title, the fourth, is set by `notification`); it is not given the attempt, so the refused kinds and the server's filtered text of a failed `INCOMING` backup are not read (the question of story U-088's addendum, item 7: **decided: not read**).
- **Which time a kind has** (AC-4 (b)): `count` dates the kinds of `attempt.goneThrough` when the attempt did not fail otherwise and will not be retried, which is: a complete attempt, and an attempt that gave up on nothing but refusals, of any type. **A consequence of (b) as the story words it:** the automatic attempt that gives up on a refused SMS and posts has, a statement earlier, dated the MMS and the call log, which it went through. The notification then reads, for example, `SMS not known, MMS <now>, Call log <now>`: the kind that is held back shows its older time or `not known`, the others the time of this attempt (N1; SC-8).
- **Form** (AC-5): `VISIBILITY_PRIVATE`, and a public version built from the title and the icon alone. The support library's builder adds the time at which that version was made and marks it to be shown (**read** in androidx.core 1.9.0's class file: the constructor of `NotificationCompat.Builder` takes `System.currentTimeMillis()`); it gives nothing away, and N10 does not look at it. The content intent is `PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), FLAG_UPDATE_CURRENT or FLAG_IMMUTABLE)`, the same call as the backup's progress notification makes (`BW:703-707`), so it is the same pending intent, without an action and without extras; `setAutoCancel(true)`; not ongoing; `setOnlyAlertOnce(true)` (the flag is read by N12 since Amendment A1; that a second post under an id that is still shown makes no sound was read by the depth check in Android 15's class files, and seen on no device); id 3 (`BackupFailureNotice.NOTIFICATION_ID`; 1 and 2 are taken: F-1); the channel `App.CHANNEL_ID`, whose importance is the default one, with its sound (WA-1). `setWhen(now)`: the notification carries the time of the attempt that posted it, which is also how the tests tell a second post from the first. The main screen has no launch mode in the manifest (**read**: `AndroidManifest.xml:85-92`), so a tap while the app is open puts a second main screen on top of the first (general knowledge); a tap on the backup's progress notification does the same today.

### 3.5 While the app may not post (AC-6; P-3)

`mayPost` is one expression of two conditions, asked right before the post:

| Condition | Platform API (through `NotificationManagerCompat` of androidx.core 1.9.0, **read** in its class file) | Exists | False when |
|-----------|-------------------------------------------------------------------------------------------|--------|-----------|
| `areNotificationsEnabled()` | `NotificationManager.areNotificationsEnabled()` | from API 24, the app's lowest level | the owner has switched the app's notifications off; **from Android 13 (API 33) on also while the permission to post is refused** (the platform's documented behaviour; **read by the depth check** in Android 15's class files: the question asks for the permission, and "refused" and "never asked" give the same answer) |
| `getNotificationChannelCompat(App.CHANNEL_ID)?.importance != IMPORTANCE_NONE` | `NotificationManager.getNotificationChannel(id)` and the channel's importance | from API 26 (Android 8); below it the call answers `null` and the condition is true | the owner has blocked the channel |

**So a blocked channel is one further condition in the same place, and it stays in AC-6** (ruling 196's "if that is one check"): M-33 is kept, and the story's limit 7 does not arise. Named with it: a channel that does not exist answers `null` too and counts as "may post"; `App` creates the channel at every start of the process (F-4), so that is only the moment between WorkManager's start and the channel's creation in the app's very first process on a phone, and only with a stretch that Android's own backup has carried there (the story's limit 8). A notification posted then would be dropped by the system and noted as posted (reasoned; that the system drops a post for a channel it does not know, with a log line and without an exception, was read by the depth check in Android 15's class files; the contract's limit (8) has it).

**If the app may not post:** one warning (`BackupWorker: automatic backups have failed for a day, but the app may not post notifications`), nothing is posted, the note is not written. The next automatic attempt that gives up asks again. **If the post throws a `SecurityException`** (the permission can be taken away between the question and the post): the catch that stands around the post logs one warning (`… but the notification was refused`) and returns; the note, which stands after it, is not written. **A post that the system drops without an exception is noted as posted:** the code cannot see it. That is the case of the missing channel above, and also that of notifications switched off, or a channel blocked, in the moment between the question and the post (general knowledge; run by nobody). **If anything else throws** in the post or in the count: the catch of `attemptEnded` logs one warning with the exception, and `doWork` returns its result. That catch is for `RuntimeException`: the function suspends nowhere, so no cancellation passes through it.

**Why the post has a catch of its own** (REQ-MODERNIZATION-001, AC-27: "`./gradlew lint` produces zero violations related to … `MissingPermission` for notification posting"). androidx.core 1.9.0 marks `NotificationManagerCompat.notify` with `@RequiresPermission(POST_NOTIFICATIONS)` (**read** in its class file), and this is the app's first direct post (F-1). Lint's `MissingPermission` check asks that such a call be guarded in its own function by a permission check or by a catch of `SecurityException` itself; a catch of a wider type, or one in a calling function, does not count (general knowledge of lint's rule; **lint was not run**, and the story's gate has no lint task: scope concern SC-9).

**How a test reads this** (P-3; **read** in Robolectric 4.18.1's class files). `ShadowNotificationManager` keeps every posted notification by id, whatever the app is allowed: `getNotification(id)`, `size()`. Its `areNotificationsEnabled()` answers a flag that `setNotificationsEnabled(false)` clears and that is true again for each test; **it does not follow the permission at any API level.** A channel is blocked by creating it again with the importance "none", which the shadow takes as the platform does a lower importance. The tests run at API 29, where no permission to post exists; N18 runs the "not allowed, then allowed" case once at API 35, where it exists and is granted to a test by default. **A refused permission itself is in no test:** under Robolectric it would not change the answer of the check, and on a device it is the platform that makes `areNotificationsEnabled()` false. An error while posting is made with a notification manager that throws, once a `SecurityException` and once another exception (a Mockito mock behind a `ContextWrapper`, as `TokenRefresherTest` mocks the account manager; `NotificationManagerCompat.from` takes the manager from the context it is given: **read**).

### 3.6 The clock (IC-4, AC-8)

`BackupWorker` gets one property, `internal var now: () -> Long = System::currentTimeMillis`, marked `@VisibleForTesting` (edit N-1), and the place calls it once, when the run has its result. A test sets it on the worker it has built; production never does. The 24 hours are the private constant `DAY_MS` of `BackupFailureNotice`; no setting, no build type and no intent reaches it. The constructor of `BackupWorker` is not changed: 12 existing test files build the worker with its seven arguments (**run**: a search; AC-9).

### 3.7 P-4 and P-5 (derived)

- **A start that the system stopped** (attempt number above 0). The stopped attempt ends as a cancellation and counts for nothing: no time is stored, no stretch is ended. The rule reads no attempt number. The next start has a higher number, so the retry cap of story U-081 is nearer: after four stops the first real failure returns a failure at once, and if the stretch is a day old that attempt posts. **A backup that is stopped at every start never returns a result:** limit A of 3.8.
- **A `REPLACE` of `INCOMING` during its retries.** The content trigger fires again, the waiting retry is cancelled (it never runs; a running one ends as a cancellation), and the new work starts at attempt 0. The stretch is in the settings, not in the work, so it goes on across replacements. **But an `INCOMING` backup that is replaced before its last attempt has ended does not give up** (after a connection error or a new refusal the attempts 0 to 3 ask for a retry and attempt 4 gives up: `Retry:29-37`). With a regular schedule this does not matter: `REGULAR` is periodic work under a name of its own, no trigger replaces it, and it gives up in each period in which Android lets its five attempts end. **With the regular schedule "Never"** only an `INCOMING` backup can post, and whether it is replaced in time is a matter of these figures (**corrected by Amendment A2:** the first text said that messages which arrive more often than the retries last are enough; they are not):

  | Incoming delay (the app's choices) | The backup gives up, counted from the trigger that enqueued it | The next trigger, at the earliest | It is replaced first |
  |---|---|---|---|
  | 1 min (the default) | 60 + 450 = 510 s, about eight and a half minutes, and the time of its five attempts | 900 s | only if the five attempts together take 390 s or more, about 78 s each |
  | 3 mins | 180 + 450 = 630 s and the time of its five attempts | 900 s | only if they together take 270 s or more, about 54 s each |
  | 30 mins; 1 h | it does not start before 1800 s; 3600 s | 900 s | **before it has started,** by each trigger that comes before the delay has passed |

  **What the figures rest on.** *Read:* the choices and the default (`arrays.xml:92-106`, `Defaults.java:15`); the content trigger is periodic work of 15 minutes (`WorkManagerScheduler.kt:126`, `:226-238`); its worker is the one caller of `scheduleIncoming()` (`BackupTriggerWorker.kt:68`; a search), which enqueues one `INCOMING` with the owner's delay and `REPLACE` (`WorkManagerScheduler.kt:155-163`); a retry waits 30 s × 2^n, which is 30, 60, 120 and 240 s, together 450 s (`Retry`; WorkManager 2.9.1's `WorkSpec.calculateNextRunTime`, read in its class file for Amendment A2). The trigger watches the SMS store and, if a backup after a call is switched on, the call log (`:218-224`), so "messages" stands for what fires it; other changes of the SMS store than a new message can fire it too (general knowledge). *Computed:* the sums. *Run by the depth check* with that same function of WorkManager, outside the app: the times of the table, for attempts of 0 to 79 s; it read in the class files that a wait runs from the end of the attempt and that the trigger's period begins anew at its end. All are the earliest times that WorkManager allows. **Seen on no device.** Android can start the retries later than that, and a retry also waits for the network that the work asks for; then shorter attempts are enough to be replaced. And a settings event that is handled while auto backup is on registers the trigger anew (`App:373-379`), and the new one can run at the next message, without a wait of 15 minutes.

  **Which attempts are that slow.** Not one whose server name does not exist or whose connection is refused: it fails at once. Not one to an address where nothing answers: connecting is given up after 30 s, counted once the name has been found and for all addresses of the host together (`ImapConnection.java:213-233`, `RemoteStore.java:20`: read). But one to a server that takes the connection and then says nothing: each read waits up to 120 s (`RemoteStore.java:21`, `ImapConnection.java:239`: read), so the backup would give up after more than 1100 s, and the trigger comes at 900 s. An upload that breaks off after about 78 s (54 s with the delay of 3 minutes) or more is slow enough too.

  Both cases are limit C of 3.8. A failure that asks for no retry (a refusal that is already known, by story U-088's WA-4; a refused login; a missing permission) gives up at attempt 0, so slow attempts do not keep it from being reported. A backup that never starts meets no failure at all, a known refusal included.
- **A run that waited for its turn.** The time is taken at the place, when the run ends, not when it started. A run whose turn comes while auto backup is off did no backup (2.1, row 2). A run that waits for ever returns nothing: limit A.
- **Kinds that the owner changes during a run** (P-5). The run reads the switched-on kinds once, when it begins its work (`BW:215`), and the second pass uses the same set (`BackupConfig.retryWithTransport`). `goneThrough` holds only kinds of that set. A kind that is switched off during the run is still dated if the run went through it; a kind that is switched on during the run is not. The notification's text reads the switches again when it is written: it names a kind that is on now, with the time it has or `not known`, and leaves out a kind that is off now, whatever time it has (N3).

### 3.8 The limits of the rule, in plain words, and a rule that does not count failures (ruling 230 (3))

The rule is built as PO-Y and B-5 have it: it counts failed attempts. **The plan decides neither of the two questions of the addenda; they are the product owner's.** What an owner should know, beyond the story's ten limits (C put right and E added by Amendment A2):

- **A. Attempts that Android stops, or that hang, count for nothing.** If Android stops every automatic backup before it has ended (each needs longer than the time a background job gets, or waits behind one that does), or if a backup hangs in a call that nothing ends, no attempt ever ends with a result. The count never begins and no notification comes. The only sign is that "Last item backed up" on the main screen stands still.
- **B. A backup that cannot read the phone's messages counts as complete.** If the phone does not let the app read its SMS, MMS or call log, or hands over fewer SMS than it announced, the backup takes nothing of that kind and ends as a success. It ends a stretch of failures, removes the notification, and the kind gets the time of that backup. If it happened at every backup, nothing would be backed up and no notification would ever come.
- **C. With the regular schedule "Never" and messages that keep coming, two cases are not reported.** The notification is posted by an attempt that gives up. With "Never" only the backup after a new message can do that, and each new trigger replaces the one before it. **In the ordinary case the owner is told all the same:** with the default delay of 1 minute and a connection that fails at once, the backup gives up about eight and a half minutes after its trigger, and the next trigger comes 15 minutes after it at the earliest (a change of the app's settings can shorten that: 3.7). (The first text of this plan, and the contract's limit (3), say that new messages every few minutes are enough to prevent it. That is untrue.) What is left:
  - **(a) Slow attempts.** The five attempts together take so long that the next trigger replaces the backup before the last of them has ended: about 78 s or more for each with the delay of 1 minute, about 54 s with 3 minutes; less if Android or a missing network makes the waits between them longer. A server that takes the connection and then does not answer is such a case. The attempts fail and are counted, but none gives up, and nothing is posted for as long as every backup is replaced in time. The first one that is not replaced gives up and, if the stretch is a day old by then, posts.
  - **(b) A long delay.** With the delay "30 mins" or "1 h" every trigger that comes before the delay has passed puts the start off again. For as long as that goes on no backup starts at all, whether the server would take it or not; so nothing fails, nothing is counted and nothing is posted. This is a backup that never starts, which is what the story's limit 1 is about; its list names "a schedule 'Never' without new messages" and not this case.

  With any regular schedule but "Never" neither case keeps the notification away, because the regular backup is not replaced. The figures are read and computed, and were run by the depth check with WorkManager's own reckoning outside the app; seen on no device (3.7).
- **D. The date of a kind is the time of the last attempt that went through it**, which is also the attempt that posts (3.4), and for a kind of limit B or E it can be newer than its last real backup. With a wrong clock it can also show a wrong year.
- **E. A backup that finds nothing to send asks no server, and it ends the stretch.** "Nothing to back up" counts as complete (the story's Term). So if the waiting messages are deleted on the phone while the server still refuses them or cannot be reached, the next backup finds nothing, ends as a success without one call to the server, ends the stretch and removes a notification that is shown; and each kind that it looked through gets the time of a backup that contacted nobody. If they are deleted before the day is over, that stretch brings no notification. The deleted messages were never backed up, and nothing says so. The next message that cannot be backed up begins a new stretch, and a new day. **Run by the depth check** with the real worker, outside Gradle: a refused login at T and at T+25 h, the notification shown; the one waiting SMS deleted; the backup at T+27 h a success without a call to the server, the notification gone, the SMS dated with that time. No test of this story shows it. By reading (`BW:256-283`, `:315-328`; run by nobody) the same follows without a deletion if a Skip has passed over the waiting messages, or if their kind is switched off while another kind is on that has nothing to send. **For the product owner, together with B-5:** "If you delete the waiting messages while the mail server still refuses them, the app has nothing left to back up, takes that for a complete backup and removes the notification. Is that what you want?"

**Three smaller things that sharpen limits of the story** (the depth check's C-1 to C-3):

- *Limit 1.* The day also runs while nothing starts: two failures 26 hours apart, with the phone switched off or without a network in between, post the notification (run by the depth check). That is PO-Y's rule.
- *Limit 6.* After a Reset the old notification stays. If it is still shown when a new stretch posts, the new one takes its place under the same id without a sound, because it is set to alert once (the post: run by the depth check; the missing sound: read by it in Android 15's class files). The same after a process that ended between the commit of `completed` and its `cancel` (3.3).
- *Limit 8.* Android's own backup carries the note as well as the time. A stretch that had been told on the old phone is then not told again on the new one before a backup has been complete there; and the login data are not carried over (`backup_descriptor.xml` leaves out `credentials.xml`: read), so backups there fail until the owner has logged in again (run by the depth check: 100 hours of failures with the note in place posted nothing).

**Where these stand in the contract since CR-026:** A in the bullet's limit (1) and in Rule 9, "The owner's remedy"; B in limit (2); C in limit (3), marked as the product owner's and unanswered, **in the untrue form**; D in "The notification" and in limit (2); **E in no limit:** the bullet only says that "nothing to back up" is complete. The addition to CR-026 at the close puts limit (3) right and adds E (section 11; ruling 235 (2) and (3)). The bullet has twelve limits. Two of them were not in this plan's first text: (11), the switch-off's later write (3.3), and (12), a complete `MANUAL` backup every day ends every stretch (WA-5, in the story's own words).

**The option: "no automatic backup has been complete for about a day although one was due". Not built.**

| | |
|---|---|
| The rule | "Due" cannot mean "scheduled": a phone without a network for two days would then be reported, which PO-V's "short outages stay quiet" and the story's limit 1 exclude. It would mean "started": the first **start** of an automatic backup after the last complete one begins the stretch, and the notification is posted when an automatic backup starts or ends 24 hours or more after that start and no backup has been complete since |
| Code | A second call at the head of `doWork`, before the foreground request and before the wait for the turn (a run that waits behind a hung one has started, so it would post); the stretch's key is written at a start instead of at a failure; the rest of `BackupFailureNotice` stays. About 15 lines more, and the stored key changes its meaning |
| Tests | The rows of AC-1 change: (a), (g) and (h) are told by starts; a new row for a start that is stopped at every attempt and one for a run that waits; about 8 tests more and 4 injections; `resultOf` and the place stay |
| What it would cure | Limit A, and case (a) of limit C: attempts that are stopped, hang or are replaced have started, and are reported after a day |
| What it would not cure | Case (b) of limit C: no backup starts there. Limit E: a backup that finds nothing is complete. Limit B: such a backup returns a success. That needs a mark in the worker's result when SMS were left to the next backup (BUG-032, item 4, addendum), and then B-5 is the question |
| What it would report wrongly | A first backup, or one after a long pause, that is still running after a day and is not failing (a second automatic start then posts "failing"); a day in which every start was a retry of a short outage that has in fact passed. The first needs a notion of progress, which is another story |
| Who decides | It replaces PO-Y's "from the first failure" by "from the first start". **The product owner** |

## 4. Exact Changes

Every edit is an exact old text and an exact new text in the tool (file T-1 of section 5: the lists `N_EDITS`, `R_EDITS` and `T_EDITS`, in this order). The tool looks for every old text before it writes anything; a text that is not found exactly once ends it with `BAD`, and nothing is written. **Run** on the clone: each old text was found once, in each state.

| Edit | File | Old text (where) | New text | In the tool |
|------|------|------------------|----------|-------------|
| **N: the version that does nothing** | | | | |
| F-1 | `Notice` (new) | — | The class with its two functions empty, its comment, its constants and its lock | section 5 |
| N-1 | `BW` | the field `attempt`, before `doWork` (`:124-126`) | + the property `now` with its comment (7 lines) | `CLOCK` |
| N-2 | `Store` | before `getMostRecentSyncedDate()` (`:360`) | + the block of 3.3 (86 lines) | `STORE` |
| N-3 | `strings.xml` | behind `notification_auth_failure` (`:52`) | + the four strings of 3.4 | `TEXTS` |
| **R: the rule (AC-1 to AC-3)** | | | | |
| R-1 | `BW` | the import of `ensureActive` (`:54`) | + `import kotlinx.coroutines.isActive` | |
| R-2 | `BW` | the comment of `attempt` (`:120-121`): "Read it when doWork has returned a result (story U-089 does); WorkManager's Result is not asked." | "It is final when the run has its result; doWork then hands it to BackupFailureNotice (U-089), if the run's job is active. Of WorkManager's Result doWork asks one thing: whether it is a retry." | `ATTEMPT_DOC` |
| R-3 | `BW` | the head of `doWork` and the first line of its comment (`:126-127`) | the new `doWork` of 3.1, the head of `resultOf`, and that comment line with "(by doWork)" | `DO_WORK` |
| R-4 | `BW` | `val backupType = inferBackupType()` behind that comment (`:133`) | removed there (it stands in `doWork` now) | `INFER` |
| R-5 | `BW` | the loop's comment (`:361-364`): "… the exception propagates out of the loop before [setMaxSyncedDateAfterAppend] can be called, so the watermark is never updated for the failed batch." | "… [setMaxSyncedDateAfterAppend] is not called, so the watermark is never updated for the failed batch; whether the exception then leaves the loop is said below (U-088)." **Ruling 228 (1) of story U-088:** since that story a refused message's exception does not leave the loop | `LOOP_DOC` |
| R-6 | `Notice` | the empty body of `attemptEnded` | `synchronized(LOCK) { count(type, attempt, willBeRetried, now) }` | `ENDED_BODY` |
| R-7 | `Notice` | the empty body of `autoBackupSwitchedOff` | the body of 3.2 | `SWITCHED_OFF` |
| R-8 | `Notice` | before the companion object | + `count` (without the line that dates the kinds), `completed`, `failed` (posting without a check) and a notification that has the title, the channel, the icon and the time alone | `RULE`, `PLAIN_NOTIFICATION` |
| R-9 | `Store` | in `clearLastSyncData()` (`:391-392`) | + the removal of each kind's time, of the stretch's time and of its note, in the same commit | `RESET` |
| R-10 | `App` | the import of `BackupScheduler` (`:46`) | + the import of `BackupFailureNotice` | |
| R-11 | `App` | `scheduler.cancelWaitingAutomatic();` in `rescheduleJobs()` (`:384`) | + a comment of two lines and `new BackupFailureNotice(this, preferences).autoBackupSwitchedOff();` | `OFF` |
| **T: the notification (AC-4 to AC-6)** | | | | |
| T-1 | `Notice` | the body of `attemptEnded` | the same inside `try`, with the catch that logs one warning | `ENDED_SAFELY` |
| T-2 | `Notice` | the head of `count` | + the line that dates the kinds, with its comment | `DATING` |
| T-3 | `Notice` | the plain post in `failed` | the question `mayPost` with its warning and return, then the post inside a `try` whose catch names `SecurityException`, with its warning and return | `POSTING` |
| T-4 | `Notice` | the plain notification | `mayPost`, the whole `notification` and `text` | `NOTIFICATION` |

**Comments.** Each new or changed comment says what the code beside it does (the story's lesson from U-088's IC-6): the place's comment names the results that pass it and the two that do not; `resultOf`'s comment says that it is the old body with the type handed in; the store's block says who writes each key and that it decides nothing.

**Amendment A1: every comment of the planned code was held against the contract's bullet and against the code beside it, one by one.** Twenty-three comments of the main code and five of the test code were reworded; no statement of the main code changed, and of the test code two expected values and one reader (Amendment A1, points 1 and 7).

| Comment | The first text said | Why it was more or other than the contract or the code | Now |
|---------|---------------------|-------------------------------------------------------|-----|
| The class (`Notice`) | a stretch begins when an attempt "ends in a retry or in a failure"; the notification is posted when it "ends in a failure"; "forgotten when auto backup is switched off … by Reset and the removal of the account" | The code asks the record, not the result, so a failure before the attempt has begun its work is not counted. Who calls `clearLastSyncData` is other code's | "began its work and is not complete … if auto backup is on when it is handed in"; "will not be retried"; what `autoBackupSwitchedOff` and `clearLastSyncData` do. "Complete" with "the attempt did a backup" |
| `attemptEnded` | "the end of an attempt whose job is active"; "an exception thrown in here is logged" | The check stands in `doWork`. The catch is for `RuntimeException` | says where the check stands; "A RuntimeException … an Error is not caught" |
| `autoBackupSwitchedOff` | "Auto backup was switched off: the stretch is forgotten" | It runs at every settings event that is handled while auto backup is off, and the file is written later (limit (11)) | what it does, the `apply()`, and what a process that ends before the write keeps |
| The line that dates the kinds | "one that gave up on nothing but refusals" | The line asks "not retried", not a failure | "one that will not be retried and failed on nothing but refusals" |
| `completed` | "also one that Reset left without a stretch" | The contract: "whether a stretch was stored or not" | one write; the notification removed whether a stretch was stored or not |
| `failed`, and its first branch | "it returned a failure, not a retry"; "(the phone's clock was set back)" | The function is told "not retried". The cause is one of several | "it will not be retried"; "for instance because …"; "the day begins anew" |
| The catch at the post | "The platform refused the post" | The code knows that `notify` threw a `SecurityException` | that |
| `notification` | "as the backup's progress notification has it" | A sentence about other code | "without an action and without extras" |
| `text` | "the time of the last attempt that went through it"; "four fixed texts" | It reads a stored time and three texts | "its stored time (`getGoneThroughAt`)"; "three fixed texts"; the kinds' order |
| The clock (`BW`) | "Nothing else in the app sets it" | A sentence about all other code | what it is, and that `doWork` reads it once, when it hands the attempt on |
| `attempt` (`BW`, R-2) | "It is complete when the run has its result" | "complete" is the rule's word for a backup; and the hand-over has a condition | "final"; "if the run's job is active" |
| The place (`BW`, R-3) | "is not counted either: WorkManager does not apply it" | A success too (ruling 231 (2)); the reason is the contract's sentence, which this plan's author did not read in WorkManager | "a success no more than a failure", with the contract named; "No turn of BackupTurn is held here" |
| The store's block and six of its comments (`Store`) | "the time of its first failure"; "true when the stored stretch has had its notification"; "the time of the last attempt that went through the kind"; "since the epoch"; "Reset or the removal of the account has forgotten it" | The store keeps what it is given: the stretch's time can be that of a later failure (a stored time in the future), a notification can be posted without its note (limit (4)), and who calls the store is other code's | what each function writes and returns; `clearFailureStretchLater`: what a process that ends before the write keeps |
| Two comments in `clearLastSyncData` (R-9) | "A notification that is shown stays" | A sentence about the platform's state | "No notification is removed here" |
| `App` (R-11) | "the switch-off also ends the stretch" | The branch runs at every settings event that is handled while auto backup is off | that, with Rule 4b named |
| Tests: C4, C12, N12, and in the bench `form` and `blockTheChannel` | "(c): once in a stretch"; "The owner blocks the app's channel: Android then gives it the importance none" | "once" has its conditions; the second is a sentence about the platform | "no second post while the note is stored"; what the fixture does | **Three older sentences of `BW` are changed because this story makes them untrue or because ruling 228 (1) hands one over** (R-2, R-3's comment line, R-5); no other existing comment is touched. `Turn`'s comment "BackupWorker.doWork takes it, once" stays true as it is written (the turn is taken in what `doWork` calls), and that file is not edited (IC-3).

**`git diff --numstat` over the code folders** (**run** on the clone; the new file is not tracked and is not listed):

| State | `App.java` | `DataTypePreferences.java` | `BackupWorker.kt` | `strings.xml` |
|-------|-----------|---------------------------|-------------------|---------------|
| after N (`stub`) | — | `86 0` | `7 0` | `4 0` |
| after R (`rule`) and after T (`final`, the end) | `4 0` | `90 0` | `31 7` | `4 0` |

`BackupFailureNotice.kt` has 84 lines at `stub` and 213 at the end. Not edited, and checked at the end gate: `RestoreWorker.kt`, `WorkerRetry.kt`, `BackupTurn.kt`, `WorkerCancellation.kt`, `BackupItemsFetcher.java`, `MainViewModel.kt`, `StatusPreference.java`, `mail/transport/`, `scheduler/`, the manifest, the build files, `k9mail-vendored`, and every document under `sdlc/artifacts/design` and `sdlc/artifacts/requirements`.

## 5. New Files, and the Tool

The tool writes each of these files from this section (`u tests`, `u stub`); a block's text is the file's text, byte for byte, with LF.

#### F-1 `app/src/main/java/com/zegoggles/smssync/service/BackupFailureNotice.kt`

(the version that does nothing; the edits R-6 to R-8 and T-1 to T-4 make it the class of 3.2)

```kotlin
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
package com.zegoggles.smssync.service

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.zegoggles.smssync.App
import com.zegoggles.smssync.R
import com.zegoggles.smssync.activity.MainActivity
import com.zegoggles.smssync.preferences.DataTypePreferences
import com.zegoggles.smssync.preferences.Preferences
import java.text.DateFormat
import java.util.Date

/**
 * U-089 (CNTR-MODERNIZATION-004 v9, Error Handling, "One notification after a day of failed automatic backups").
 *
 * BackupWorker hands in each attempt that has a result while its job is active ([attemptEnded]). An attempt of an
 * automatic backup (INCOMING or REGULAR) that began its work and is not complete is a failure, if auto backup is
 * on when it is handed in. If no stretch is stored, the failure begins one: its time is stored. If the failure
 * will not be retried, the stretch began 24 hours ago or earlier and no note says that the notification was
 * posted, the notification is posted, if the app may post, and that is then noted. An attempt that is complete,
 * of any type of backup, ends the stretch: the time and the note are removed, and so is the notification.
 * [autoBackupSwitchedOff] forgets the stretch and removes the notification too.
 * DataTypePreferences.clearLastSyncData forgets the stretch and removes no notification.
 *
 * What an attempt was is read from BackupWorker's own record of it. "Complete" is [BackupAttempt.successful]: the
 * attempt did a backup, and its last pass ended without a refusal and without another failure. A Skip and a run
 * that ended because auto backup is off did no backup and count for nothing. A failed MANUAL or BROADCAST_INTENT
 * backup counts for nothing either: BackupType.isBackground() is true for BROADCAST_INTENT and is not asked here.
 *
 * BackupWorker calls [attemptEnded] outside the turn of BackupTurn, so two attempts can end at the same time,
 * and App calls [autoBackupSwitchedOff] on the main thread. Both read the stored stretch and then write it, and
 * both do so under [LOCK].
 */
class BackupFailureNotice(private val context: Context, private val preferences: Preferences) {

    /**
     * BackupWorker.doWork calls this when it has its result, and only while the run's job is active; that check
     * stands there. [attempt] is the worker's record of the attempt, [willBeRetried] says that the result is a
     * retry, [now] is the worker's clock in milliseconds. A RuntimeException thrown in here is logged as one
     * warning and goes no further, so doWork returns the result it had; an Error is not caught. (A
     * SecurityException of the post has a catch of its own in [failed].)
     */
    internal fun attemptEnded(type: BackupType, attempt: BackupAttempt, willBeRetried: Boolean, now: Long) {
    }

    /**
     * Forgets the stretch and removes the notification; the kinds' times stay. The stretch is gone for this
     * process at once, and the settings file is written later (an apply(): App calls this on the main thread).
     * A process that ends before that write keeps the old stretch, and its note if it had one, in the file
     * (CNTR-MODERNIZATION-004 v9, limit (11) of the bullet named above).
     */
    fun autoBackupSwitchedOff() {
    }

    companion object {
        /** The notification's id. 1 is the backup's progress notification, 2 the restore's. */
        const val NOTIFICATION_ID = 3

        private const val DAY_MS = 24 * 60 * 60 * 1000L

        /** One for the process: every BackupFailureNotice reads and writes the same stored stretch. */
        private val LOCK = Any()
    }
}
```

#### F-2 `app/src/test/java/com/zegoggles/smssync/service/BackupFailureTestBench.kt`

(the bench, the attempt and the context whose notification manager throws)

```kotlin
package com.zegoggles.smssync.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import android.util.Log
import androidx.preference.PreferenceManager
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.App
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.mail.transport.MailTransport
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.DataTypePreferences
import com.zegoggles.smssync.preferences.Preferences
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import org.mockito.Mockito
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowLog

/**
 * U-089: a phone with one SMS that is not backed up yet, a mail server that takes it or refuses it, a clock that
 * the test sets, and what the tests read: the notifications that are shown and what the app has stored.
 *
 * Times are given in milliseconds after [T]. Auto backup is on. Only SMS are switched on, so an attempt whose SMS
 * the server refuses has gone through no kind. The worker is the real BackupWorker, run as WorkManager would start
 * it; the transport is story U-088's double. Every attempt runs on the test's thread inside the limit of
 * [FailureTestAttempt], and none is started inside another one: no test can hang.
 */
internal class FailureTestBench(val context: Context) {
    val harness = LateSmsHarness(context)
    val store: DataTypePreferences get() = harness.dataTypePreferences
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val mms: ProviderDouble = harness.registerMms()
    val calls: ProviderDouble
    private var smsAdded = 0
    private val timesOfAttempts = sortedSetOf<Long>()

    init {
        registerProvider(context, "mms", MmsWithAddressAndText(mms, PHONE))
        calls = harness.registerCallLog()
        store.setBackupEnabled(false, DataType.MMS)
        setAutoBackup(true)
        addSms()
        ShadowLog.clear()
    }

    fun setAutoBackup(on: Boolean) {
        PreferenceManager.getDefaultSharedPreferences(context).edit().putBoolean("enable_auto_sync", on).commit()
    }

    fun enable(vararg kinds: DataType) = kinds.forEach { store.setBackupEnabled(true, it) }

    fun disable(vararg kinds: DataType) = kinds.forEach { store.setBackupEnabled(false, it) }

    /** One more SMS on the phone, a second later than the one before. */
    fun addSms(): Long = harness.sms.add(SmsFixture.D + 1000L * smsAdded++, PHONE, BODY)

    // ---- attempts ---------------------------------------------------------------------------------------------

    /** A mail server that refuses every SMS with the words [REFUSAL]. */
    fun refusing() = RefusingTestTransport().apply { refuse[DataType.SMS] = REFUSAL }

    /** A mail server that takes everything. */
    fun accepting() = RefusingTestTransport()

    /** One attempt of [type] with the attempt number [number], at the time [at] after T. */
    fun attempt(type: BackupType, at: Long, number: Int, transport: MailTransport,
                workerContext: Context = context, sharedPreferences: SharedPreferences? = null): FailureTestAttempt {
        timesOfAttempts.add(T + at)
        return FailureTestAttempt(this, type, number, T + at, transport, workerContext, sharedPreferences)
    }

    /** An attempt whose SMS the server refuses and that will be retried: attempt 1, whatever was refused before. */
    fun fails(at: Long, type: BackupType = BackupType.REGULAR): String = ended("retry", attempt(type, at, 1, refusing()))

    /** An attempt whose SMS the server refuses and that gives up: attempt 4, where the retry cap allows no retry. */
    fun givesUp(at: Long, type: BackupType = BackupType.REGULAR): String = ended(GAVE_UP, attempt(type, at, 4, refusing()))

    /** A backup that the server takes. Afterwards the phone gets a new SMS, so that a later attempt has one to fail on. */
    fun completes(at: Long, type: BackupType = BackupType.REGULAR): String =
        ended("success", attempt(type, at, 0, accepting())).also { addSms() }

    /** A first failure at T and an attempt that gives up at T+25h, a day and an hour later: the notification is shown. */
    fun aDayOfFailures() {
        fails(0)
        givesUp(25 * HOUR)
        assertWithMessage("what is shown after a day of failures").that(shown()).isEqualTo("$TITLE @T+25h")
    }

    /** Runs [attempt]. Another end than [end] is the fixture's fault, not the notice's: the result of an attempt is the same in every state of this story. */
    fun ended(end: String, attempt: FailureTestAttempt): String =
        attempt.run().also { check(it == end) { "fixture: the attempt ended with $it, not with $end" } }

    // ---- what is shown ----------------------------------------------------------------------------------------

    /** The notifications that are shown, in the order of their ids (0 to 9 are looked at; any other counts as "more"). */
    fun active(): List<Notification> = IDS.mapNotNull { shadowOf(manager).getNotification(it) }

    fun ids(): String = IDS.filter { shadowOf(manager).getNotification(it) != null }.toString() +
        if (shadowOf(manager).size() > active().size) " and more" else ""

    /** "none", or each shown notification as "<title> @<its time>". */
    fun shown(): String = active().joinToString(" & ") { "${title(it)} @${label(it.`when`)}" }.ifEmpty { "none" } +
        if (shadowOf(manager).size() > active().size) " and more" else ""

    /**
     * Title and text of the one notification, and the text of the opened notification where that is another one.
     * A time that is written as the notification writes the time of one of the attempts is given as "<T+25h>".
     */
    fun texts(): String {
        val one = active().singleOrNull() ?: return shown()
        val text = named(one.extras.getCharSequence(Notification.EXTRA_TEXT))
        val opened = named(one.extras.getCharSequence(Notification.EXTRA_BIG_TEXT))
        return "${title(one)} | $text" + if (opened == text) "" else " | opened: $opened"
    }

    /** [text] with each time of an attempt, written in the phone's format (medium date, short time), replaced by its name. */
    private fun named(text: CharSequence?): String? = timesOfAttempts.fold(text?.toString()) { soFar, time ->
        soFar?.replace(DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(time)), "<${label(time)}>")
    }

    /** What a lock screen that hides private content is given. */
    fun lockScreen(): String {
        val one = active().singleOrNull() ?: return shown()
        val visibility = when (one.visibility) {
            Notification.VISIBILITY_PRIVATE -> "private"
            Notification.VISIBILITY_PUBLIC -> "public"
            else -> "secret"
        }
        val inItsPlace = one.publicVersion?.let { "${title(it)} | ${named(it.extras.getCharSequence(Notification.EXTRA_TEXT))}" } ?: "none"
        return "visibility=$visibility in its place=$inItsPlace"
    }

    /** What a tap on the one notification opens. */
    fun tap(): String {
        val one = active().singleOrNull() ?: return shown()
        val pending = one.contentIntent ?: return "nothing"
        val intent = shadowOf(pending).savedIntent
        val target = if (shadowOf(pending).isActivity) intent.component?.className else "no activity"
        return "activity=$target immutable=${shadowOf(pending).isImmutable} action=${intent.action} extras=${intent.extras?.keySet()}"
    }

    /** Whether a tap removes the one notification. */
    fun goesAtATap(): String = active().singleOrNull()?.let { "${it.flags and Notification.FLAG_AUTO_CANCEL != 0}" } ?: shown()

    /** The ids that are shown and, of the one notification, its channel and two of its flags: "ongoing" and "alert once". */
    fun form(): String {
        val one = active().singleOrNull() ?: return "ids=${ids()}"
        return "ids=${ids()} channel=${one.channelId} ongoing=${one.flags and Notification.FLAG_ONGOING_EVENT != 0}" +
            " alertsOnce=${one.flags and Notification.FLAG_ONLY_ALERT_ONCE != 0}"
    }

    /** Everything a notification says, its version for a locked screen included: every extra with its value, and the ticker. */
    @Suppress("DEPRECATION")   // Bundle.get: the values are of any type, and only their text is wanted
    fun everything(): String = active().flatMap { listOfNotNull(it, it.publicVersion) }.joinToString(" ") { n ->
        n.extras.keySet().sorted().joinToString(" ") { key -> "$key=${n.extras.get(key)}" } + " ticker=${n.tickerText}"
    }

    /** The owner swipes every notification away. */
    fun swipeAway() = manager.cancelAll()

    fun allowNotifications(allowed: Boolean) = shadowOf(manager).setNotificationsEnabled(allowed)

    /** Gives the app's channel the importance "none", which is what the check of "may post" reads as blocked. */
    fun blockTheChannel() {
        manager.createNotificationChannel(NotificationChannel(App.CHANNEL_ID, "default", NotificationManager.IMPORTANCE_NONE))
        check(manager.getNotificationChannel(App.CHANNEL_ID)?.importance == NotificationManager.IMPORTANCE_NONE) {
            "fixture: the channel is not blocked"
        }
    }

    // ---- what is stored ---------------------------------------------------------------------------------------

    fun stretch(): String = "since=${label(store.failingSince)} told=${store.isFailureNotified}"

    fun state(): String = "shown=${shown()} ${stretch()}"

    /** The stored time of each kind. */
    fun times(): String = DataType.values().joinToString(" ") { "${it.name}=${label(store.getGoneThroughAt(it))}" }

    /** The warnings of the app whose text begins with [beginning]. */
    fun warnings(beginning: String): Int = workerLogs(Log.WARN).count { it.msg?.startsWith(beginning) == true }

    companion object {
        /** The time of the first failure in most tests: 2027-01-15 08:00 UTC. */
        const val T = 1_800_000_000_000L
        const val MINUTE = 60_000L
        const val HOUR = 60 * MINUTE
        const val DAY = 24 * HOUR
        const val TITLE = "Automatic backups are failing"
        const val WHAT_TO_DO = "Open the app and tap Backup to try it."
        const val GAVE_UP = "failure(message_refused)"
        const val PHONE = "+15550890001"
        const val BODY = "u089 body kiwi"
        const val REFUSAL = "Mailbox is full u089"
        const val NOT_ALLOWED = "BackupWorker: automatic backups have failed for a day, but the app may not post notifications"
        const val POST_REFUSED = "BackupWorker: automatic backups have failed for a day, but the notification was refused"
        const val NOTICE_FAILED = "BackupWorker: the count of failed automatic backups, or its notification, failed"
        private val IDS = 0..9

        fun title(notification: Notification): String? = notification.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()

        /** A time as the tests name it: "none", "T+24h", "T+23h59m", "T-10h". */
        fun label(time: Long): String {
            if (time == DataTypePreferences.NO_TIME) return "none"
            val minutes = (time - T) / MINUTE
            val hours = Math.abs(minutes) / 60
            val rest = Math.abs(minutes) % 60
            return "T" + (if (minutes < 0) "-" else "+") + "${hours}h" + (if (rest != 0L) "${rest}m" else "")
        }
    }
}

/**
 * U-089: one attempt of BackupWorker as WorkManager would start it (its type as a tag, its attempt number), on the
 * caller's thread, with [time] on the worker's clock. It ends within six times TURN_LIMIT_MS or fails the test by
 * name. Only the worker itself is given [workerContext]; everything else gets the context WorkManager hands over.
 */
internal class FailureTestAttempt(
    private val bench: FailureTestBench,
    private val type: BackupType,
    private val number: Int,
    private val time: Long,
    val transport: MailTransport,
    private val workerContext: Context,
    private val sharedPreferences: SharedPreferences?
) {
    private val run = RetryCapRun()

    /** Cancels the attempt's job; for a transport's callback, which runs inside the attempt. */
    fun cancel() = run.job.cancel()

    /** Runs the attempt to its end: "success", "retry", "failure(<reason>)" or "cancelled". */
    fun run(): String {
        val factory = object : WorkerFactory() {
            override fun createWorker(appContext: Context, workerClassName: String,
                                      workerParameters: WorkerParameters): ListenableWorker? {
                if (workerClassName != BackupWorker::class.java.name) return null
                val prefs = if (sharedPreferences != null) Preferences(appContext, sharedPreferences) else Preferences(appContext)
                val authPrefs = AuthPreferences(appContext)
                return BackupWorker(workerContext, workerParameters, prefs, authPrefs, MailTransportFactory { transport },
                    ContactAccessor(), WorkerEngineFactory(appContext, prefs, authPrefs))
            }
        }
        val worker = TestListenableWorkerBuilder<BackupWorker>(bench.context)
            .setWorkerFactory(factory)
            .setTags(listOf(BackupWorker::class.java.name, type.name))
            .setRunAttemptCount(number)
            .build()
        worker.now = { time }
        runBlocking {
            withTimeoutOrNull(6 * TURN_LIMIT_MS) { runToEnd(run, worker) }
                ?: throw AssertionError("the $type attempt has not ended within ${6 * TURN_LIMIT_MS} ms")
        }
        return run.end
    }
}

/** U-089: the app's context with a notification manager that allows notifications and then takes none: posting throws [error]. */
internal class PostingFailsTestContext(base: Context, error: RuntimeException) : ContextWrapper(base) {
    private val takesNone: NotificationManager = Mockito.mock(NotificationManager::class.java).also {
        Mockito.doReturn(true).`when`(it).areNotificationsEnabled()
        Mockito.doThrow(error).`when`(it).notify(Mockito.isNull(), Mockito.anyInt(), Mockito.any())
    }

    override fun getSystemService(name: String): Any? =
        if (name == Context.NOTIFICATION_SERVICE) takesNone else super.getSystemService(name)
}
```

#### F-3 `app/src/test/java/com/zegoggles/smssync/service/BackupFailureCountTest.kt`

(C1 to C36)

```kotlin
package com.zegoggles.smssync.service

import android.content.Context
import android.provider.CallLog
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.mail.transport.MailException
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.service.FailureTestBench.Companion.DAY
import com.zegoggles.smssync.service.FailureTestBench.Companion.GAVE_UP
import com.zegoggles.smssync.service.FailureTestBench.Companion.HOUR
import com.zegoggles.smssync.service.FailureTestBench.Companion.MINUTE
import com.zegoggles.smssync.service.FailureTestBench.Companion.PHONE
import com.zegoggles.smssync.service.FailureTestBench.Companion.TITLE
import com.zegoggles.smssync.service.exception.RequiresLoginException
import java.io.IOException
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * U-089 (AC-1 to AC-3): when the stretch of failed automatic backups begins and ends, what counts as a failure,
 * and when its one notification is posted. Every attempt is the real BackupWorker.doWork with its type and its
 * attempt number, and the time comes from the clock the test sets: no test waits.
 *
 * A failure is, unless a test says otherwise, an attempt whose one SMS the mail server refuses: it is retried at
 * attempt 1 and gives up at attempt 4. Only one test gives up at exactly 24 hours; the others take 25. Each
 * asserting line has a message of its own.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class BackupFailureCountTest {

    private lateinit var context: Context
    private lateinit var bench: FailureTestBench

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        bench = FailureTestBench(context)
    }

    // ---- AC-1: when ---------------------------------------------------------------------------------------------

    /** (a), guard: failures of less than a day stay quiet. */
    @Test
    fun underADay_nothingIsShown() {
        bench.fails(0)
        for (hours in 2..22 step 2) bench.givesUp(hours * HOUR)
        bench.givesUp(23 * HOUR + 59 * MINUTE)
        assertWithMessage("what is shown after failures of less than a day").that(bench.shown()).isEqualTo("none")
    }

    /** (b): the attempt that gives up exactly 24 hours after the first failure posts it. */
    @Test
    fun atExactlyADay_theNotificationIsShown() {
        bench.fails(0)
        bench.givesUp(DAY)
        assertWithMessage("what is shown when a backup gives up exactly a day after the first failure").that(bench.shown())
            .isEqualTo("$TITLE @T+24h")
    }

    /** (b), second case. */
    @Test
    fun afterMoreThanADay_theNotificationIsShown() {
        bench.fails(0)
        bench.givesUp(26 * HOUR)
        assertWithMessage("what is shown when a backup gives up 26 hours after the first failure").that(bench.shown())
            .isEqualTo("$TITLE @T+26h")
    }

    /** (c): no second post while the note is stored. A second post would carry the time of the later attempt. */
    @Test
    fun furtherFailures_doNotPostAgain() {
        bench.aDayOfFailures()
        bench.givesUp(27 * HOUR)
        bench.givesUp(50 * HOUR)
        assertWithMessage("what is shown after further failures on the following days").that(bench.shown())
            .isEqualTo("$TITLE @T+25h")
    }

    /** (c): also when the owner has swiped it away. */
    @Test
    fun afterASwipe_itDoesNotComeBack() {
        bench.aDayOfFailures()
        bench.swipeAway()
        bench.givesUp(50 * HOUR)
        assertWithMessage("what is shown after the owner swiped it away and a backup gave up again").that(bench.shown())
            .isEqualTo("none")
    }

    /** (d): a complete backup ends the stretch, and the next failure begins a new one. */
    @Test
    fun completeBackupInBetween_startsTheDayAnew() {
        bench.fails(0)
        bench.completes(20 * HOUR)
        bench.givesUp(25 * HOUR)
        assertWithMessage("what is shown at T+25h, after a complete backup at T+20h").that(bench.shown()).isEqualTo("none")
        assertWithMessage("the stretch at T+25h, after a complete backup at T+20h").that(bench.stretch())
            .isEqualTo("since=T+25h told=false")
    }

    /** (e): a new stretch gets a notification of its own. */
    @Test
    fun afterACompleteBackup_aSecondDayOfFailuresIsShownAgain() {
        bench.aDayOfFailures()
        bench.completes(30 * HOUR)
        bench.fails(31 * HOUR)
        bench.givesUp(57 * HOUR)
        assertWithMessage("what is shown after a second day of failures").that(bench.shown()).isEqualTo("$TITLE @T+57h")
    }

    /** (f): an attempt that stores the MMS and the call and is refused for the SMS does not end the stretch. */
    @Test
    fun partlySuccessfulAttempt_doesNotStartTheDayAnew() {
        bench.enable(DataType.MMS, DataType.CALLLOG)
        bench.fails(0)
        bench.mms.add(SmsFixture.D / 1000 + 120, null, null, type = SmsFixture.SENT)
        bench.calls.add(SmsFixture.D + 300_000, PHONE, null, type = CallLog.Calls.INCOMING_TYPE)
        val server = bench.refusing()
        bench.ended("retry", bench.attempt(BackupType.REGULAR, 20 * HOUR, 1, server))
        check(server.recording.appended.size == 2) { "fixture: the MMS and the call were not stored" }
        bench.givesUp(25 * HOUR)
        assertWithMessage("what is shown at T+25h, after a partly successful attempt at T+20h").that(bench.shown())
            .isEqualTo("$TITLE @T+25h")
    }

    /** (g), guard: the day is not counted from the last complete backup. */
    @Test
    fun firstFailureDaysAfterTheLastCompleteBackup_showsNothing() {
        bench.completes(-5 * DAY)
        bench.givesUp(0)
        assertWithMessage("what is shown at the first failure, five days after the last complete backup").that(bench.shown())
            .isEqualTo("none")
    }

    /** (h), guard: an attempt that will be retried posts nothing. */
    @Test
    fun retryAfterADay_showsNothing() {
        bench.fails(0)
        bench.fails(25 * HOUR)
        assertWithMessage("what is shown after an attempt that will be retried, 25 hours after the first failure").that(bench.shown())
            .isEqualTo("none")
        bench.completes(26 * HOUR)
    }

    /**
     * (i): the first failure is in the settings file when the attempt ends, by one commit() and no apply(); a
     * second worker, which has none of the first one's objects, posts from it. A process that ends is not simulated.
     */
    @Test
    fun firstFailureIsWrittenAtOnce_andASecondWorkerPostsFromIt() {
        val counting = CountingSharedPreferences(androidx.preference.PreferenceManager.getDefaultSharedPreferences(context))
        bench.ended(GAVE_UP, bench.attempt(BackupType.REGULAR, 0, 4, bench.refusing(), sharedPreferences = counting))
        assertWithMessage("writes of the first failure's time when the attempt has ended")
            .that("commits=${counting.commits.filter { "auto_backup_failing_since" in it }} applies=${counting.applies}")
            .isEqualTo("commits=[[auto_backup_failing_since]] applies=0")
        bench.givesUp(25 * HOUR)
        assertWithMessage("what is shown when a second worker gives up 25 hours later").that(bench.shown()).isEqualTo("$TITLE @T+25h")
    }

    /** (j): at a failure, a stored time that lies in the future becomes the current time, and nothing is posted. */
    @Test
    fun timeInTheFuture_becomesTheCurrentTime() {
        bench.fails(48 * HOUR)
        bench.givesUp(0)
        assertWithMessage("what is shown and stored when the clock was set back behind the first failure").that(bench.state())
            .isEqualTo("shown=none since=T+0h told=false")
    }

    /** (j): the note that the notification was posted stays, so the same stretch gets no second one. */
    @Test
    fun timeInTheFuture_keepsTheNoteOfThePostedNotification() {
        bench.aDayOfFailures()
        bench.givesUp(-10 * HOUR)
        bench.givesUp(16 * HOUR)
        assertWithMessage("what is shown and stored a day after the clock was set back in a stretch that had its notification")
            .that(bench.state()).isEqualTo("shown=$TITLE @T+25h since=T-10h told=true")
    }

    /** (k): INCOMING and REGULAR share one stretch. */
    @Test
    fun incomingAndRegular_shareOneStretch() {
        bench.fails(0, BackupType.INCOMING)
        bench.givesUp(25 * HOUR, BackupType.REGULAR)
        assertWithMessage("what is shown when REGULAR gives up 25 hours after INCOMING failed").that(bench.shown())
            .isEqualTo("$TITLE @T+25h")
    }

    /** (l): a run that fails after the switch-off is not counted; the count starts at the next failure. */
    @Test
    fun failureAfterTheSwitchOff_isNotCounted_andTheCountStartsAtTheNextFailure() {
        val switchedOffMeanwhile = bench.refusing().apply {
            recording.onOpenFolder = {
                bench.setAutoBackup(false)
                BackupFailureNotice(context, Preferences(context)).autoBackupSwitchedOff()   // what App does at the settings event
            }
        }
        bench.ended("retry", bench.attempt(BackupType.REGULAR, 0, 1, switchedOffMeanwhile))
        bench.setAutoBackup(true)
        bench.givesUp(7 * DAY)
        assertWithMessage("what is shown and stored at the first failure after auto backup was switched on again").that(bench.state())
            .isEqualTo("shown=none since=T+168h told=false")
    }

    // ---- AC-2 (a): every reason counts --------------------------------------------------------------------------

    /** An INCOMING backup, so that one test shows a failure of that type alone beginning a stretch. */
    @Test
    fun newRefusal_counts() {
        val end = bench.attempt(BackupType.INCOMING, 0, 0, bench.refusing()).run()
        assertWithMessage("end and stretch of an INCOMING attempt with a new refusal").that("$end ${bench.stretch()}")
            .isEqualTo("retry since=T+0h told=false")
    }

    /** A refusal that was known when the attempt began fails at once (story U-088, its working assumption WA-4). */
    @Test
    fun knownRefusal_counts() {
        bench.store.markRefused(DataType.SMS)
        val end = bench.attempt(BackupType.REGULAR, 0, 0, bench.refusing()).run()
        assertWithMessage("end and stretch of an attempt with a known refusal").that("$end ${bench.stretch()}")
            .isEqualTo("$GAVE_UP since=T+0h told=false")
    }

    @Test
    fun connectionError_counts() = assertCounts("a connection error", "retry") { throw MailException(IOException("Connection reset")) }

    @Test
    fun refusedLogin_counts() = assertCounts("a refused login", "failure(auth_failed)") { throw RequiresLoginException() }

    @Test
    fun missingPermission_counts() =
        assertCounts("a missing permission", "failure(missing_permission)") { throw SecurityException("no permission in this test") }

    /** The result that doWork's broad catch returns. */
    @Test
    fun unexpectedException_counts() = assertCounts("an unexpected exception", "failure(unchecked)") { throw IllegalStateException("unchecked") }

    // ---- AC-2 (b): what does not count ---------------------------------------------------------------------------

    /** A cancelled attempt ends by throwing and returns no result. The second SMS gives the loop a check to stop at. */
    @Test
    fun cancelledAttempt_isNotCounted() {
        bench.addSms()
        val transport = bench.accepting()
        val attempt = bench.attempt(BackupType.REGULAR, 0, 1, transport)
        transport.onUpload = { attempt.cancel() }
        assertWithMessage("end and stretch of an attempt that was cancelled").that("${attempt.run()} ${bench.stretch()}")
            .isEqualTo("cancelled since=none told=false")
    }

    /** A refused login keeps its result in a cancelled run (CNTR-MODERNIZATION-004, Error Handling): it is returned, and not counted. */
    @Test
    fun failureReturnedByACancelledAttempt_isNotCounted() {
        val transport = bench.accepting()
        val attempt = bench.attempt(BackupType.REGULAR, 0, 1, transport)
        transport.onUpload = {
            attempt.cancel()
            throw RequiresLoginException()
        }
        assertWithMessage("end and stretch of a cancelled attempt that still returned a failure").that("${attempt.run()} ${bench.stretch()}")
            .isEqualTo("failure(auth_failed) since=none told=false")
    }

    /** A run that is cancelled during its last upload meets no further check and returns its success: it ends no stretch. */
    @Test
    fun successReturnedByACancelledAttempt_endsNoStretch() {
        bench.aDayOfFailures()
        val transport = bench.accepting()
        val attempt = bench.attempt(BackupType.REGULAR, 30 * HOUR, 0, transport)
        transport.onUpload = { attempt.cancel() }
        bench.ended("success", attempt)
        assertWithMessage("what is shown and stored after a cancelled attempt that still returned a success").that(bench.state())
            .isEqualTo(NOTIFIED)
    }

    /** Auto backup is switched off in the settings while the run works; no settings event is handled. */
    @Test
    fun failureWhileAutoBackupIsOff_isNotCounted() {
        val offMeanwhile = bench.refusing().apply { recording.onOpenFolder = { bench.setAutoBackup(false) } }
        val end = bench.attempt(BackupType.REGULAR, 0, 1, offMeanwhile).run()
        assertWithMessage("end and stretch of an automatic attempt that failed while auto backup was off").that("$end ${bench.stretch()}")
            .isEqualTo("retry since=none told=false")
    }

    @Test
    fun manualFailure_isNotCounted() {
        val lost = bench.accepting().apply { onUpload = { throw MailException(IOException("Connection reset")) } }
        val end = bench.attempt(BackupType.MANUAL, 0, 4, lost).run()
        assertWithMessage("end and stretch of a MANUAL attempt that gave up on a connection error").that("$end ${bench.stretch()}")
            .isEqualTo("failure(backoff_cap_exceeded) since=none told=false")
    }

    @Test
    fun refusedManualBackup_isNotCounted() {
        val end = bench.attempt(BackupType.MANUAL, 0, 0, bench.refusing()).run()
        assertWithMessage("end and stretch of a refused MANUAL attempt").that("$end ${bench.stretch()}")
            .isEqualTo("$GAVE_UP since=none told=false")
    }

    /** A backup that another app started is not an automatic one (working assumption WA-4). */
    @Test
    fun broadcastFailure_isNotCounted() {
        val end = bench.attempt(BackupType.BROADCAST_INTENT, 0, 4, bench.refusing()).run()
        assertWithMessage("end and stretch of a BROADCAST_INTENT attempt that gave up").that("$end ${bench.stretch()}")
            .isEqualTo("$GAVE_UP since=none told=false")
    }

    @Test
    fun failedSkip_isNotCounted() {
        bench.harness.sms.beforeQuery = { throw SecurityException("no permission in this test") }
        val end = bench.attempt(BackupType.SKIP, 0, 0, bench.accepting()).run()
        assertWithMessage("end and stretch of a Skip that failed").that("$end ${bench.stretch()}")
            .isEqualTo("failure(missing_permission) since=none told=false")
    }

    // ---- AC-3: what ends a stretch -------------------------------------------------------------------------------

    @Test
    fun completeManualBackup_endsTheStretch_andRemovesTheNotification() = assertACompleteBackupEndsIt(BackupType.MANUAL)

    @Test
    fun completeRegularBackup_endsTheStretch_andRemovesTheNotification() = assertACompleteBackupEndsIt(BackupType.REGULAR)

    @Test
    fun completeIncomingBackup_endsTheStretch_andRemovesTheNotification() = assertACompleteBackupEndsIt(BackupType.INCOMING)

    @Test
    fun completeBroadcastBackup_endsTheStretch_andRemovesTheNotification() = assertACompleteBackupEndsIt(BackupType.BROADCAST_INTENT)

    /** (b): a Skip returns a success and backs nothing up. */
    @Test
    fun skip_doesNotEndTheStretch() {
        bench.aDayOfFailures()
        bench.ended("success", bench.attempt(BackupType.SKIP, 30 * HOUR, 0, bench.accepting()))
        assertWithMessage("what is shown and stored after a Skip").that(bench.state()).isEqualTo(NOTIFIED)
    }

    /** (b): so does an automatic run that ends because auto backup is off (here: off in the settings, no event handled). */
    @Test
    fun runThatEndsBecauseAutoBackupIsOff_doesNotEndTheStretch() {
        bench.aDayOfFailures()
        bench.setAutoBackup(false)
        val transport = bench.accepting()
        bench.ended("success", bench.attempt(BackupType.REGULAR, 30 * HOUR, 0, transport))
        check(transport.recording.calls.isEmpty()) { "fixture: the run did not end at once" }
        assertWithMessage("what is shown and stored after an automatic run that ended because auto backup is off").that(bench.state())
            .isEqualTo(NOTIFIED)
    }

    /** (d): Reset and the removal of the account (both call clearLastSyncData) forget the stretch and leave the notification. */
    @Test
    fun reset_forgetsTheStretch_andLeavesTheNotification() {
        bench.aDayOfFailures()
        bench.store.clearLastSyncData()
        assertWithMessage("what is shown and stored after clearLastSyncData()").that(bench.state())
            .isEqualTo("shown=$TITLE @T+25h since=none told=false")
    }

    // ---- Helpers --------------------------------------------------------------------------------------------------

    /** AC-2 (a): one REGULAR attempt at T whose upload ends with [failure]. */
    private fun assertCounts(reason: String, end: String, failure: () -> Unit) {
        val transport = bench.accepting().apply { onUpload = { failure() } }
        val ended = bench.attempt(BackupType.REGULAR, 0, 0, transport).run()
        assertWithMessage("end and stretch of an attempt with $reason").that("$ended ${bench.stretch()}")
            .isEqualTo("$end since=T+0h told=false")
    }

    private fun assertACompleteBackupEndsIt(type: BackupType) {
        bench.aDayOfFailures()
        bench.completes(30 * HOUR, type)
        assertWithMessage("what is shown and stored after a complete $type backup").that(bench.state())
            .isEqualTo("shown=none since=none told=false")
    }

    private companion object {
        /** A stretch that began at T and has had its notification at T+25h. */
        const val NOTIFIED = "shown=$TITLE @T+25h since=T+0h told=true"
    }
}
```

#### F-4 `app/src/test/java/com/zegoggles/smssync/service/BackupFailureNotificationTest.kt`

(N1 to N18)

```kotlin
package com.zegoggles.smssync.service

import android.content.Context
import androidx.preference.PreferenceManager
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.service.FailureTestBench.Companion.BODY
import com.zegoggles.smssync.service.FailureTestBench.Companion.GAVE_UP
import com.zegoggles.smssync.service.FailureTestBench.Companion.HOUR
import com.zegoggles.smssync.service.FailureTestBench.Companion.NOTICE_FAILED
import com.zegoggles.smssync.service.FailureTestBench.Companion.NOT_ALLOWED
import com.zegoggles.smssync.service.FailureTestBench.Companion.PHONE
import com.zegoggles.smssync.service.FailureTestBench.Companion.POST_REFUSED
import com.zegoggles.smssync.service.FailureTestBench.Companion.REFUSAL
import com.zegoggles.smssync.service.FailureTestBench.Companion.TITLE
import com.zegoggles.smssync.service.FailureTestBench.Companion.WHAT_TO_DO
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * U-089 (AC-4 to AC-6): what the notification says, the time it gives for each kind, its form, and what happens
 * while the app may not post. The notification is read from Robolectric's notification manager; the attempts are
 * those of [FailureTestBench], which also gives a time in the text by its name ("<T+25h>") when it is written in
 * the phone's format. The tests run at API 29, where no permission to post exists; one runs at API 35.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class BackupFailureNotificationTest {

    private lateinit var context: Context
    private lateinit var bench: FailureTestBench

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        bench = FailureTestBench(context)
    }

    // ---- AC-4 (a): the text -------------------------------------------------------------------------------------

    /** The SMS was last gone through two hours before the failures began; the attempt that gives up goes through the other two kinds. */
    @Test
    fun text_namesEachKindThatIsSwitchedOn_withItsTime() {
        bench.enable(DataType.MMS, DataType.CALLLOG)
        bench.completes(-2 * HOUR)
        bench.fails(0)
        bench.givesUp(25 * HOUR)
        assertWithMessage("title and text after a day of failures, with three kinds switched on").that(bench.texts())
            .isEqualTo("$TITLE | Last complete backup: SMS <T-2h>, MMS <T+25h>, Call log <T+25h>. $WHAT_TO_DO")
    }

    @Test
    fun text_saysNotKnown_forAKindWithoutATime() {
        bench.fails(0)
        bench.givesUp(25 * HOUR)
        assertWithMessage("title and text after a day of failures on a phone that never had a complete backup").that(bench.texts())
            .isEqualTo("$TITLE | Last complete backup: SMS not known. $WHAT_TO_DO")
    }

    /** The MMS have a time, and are switched off when the notification is written. */
    @Test
    fun text_leavesOutAKindThatIsSwitchedOff() {
        bench.enable(DataType.MMS)
        bench.completes(-2 * HOUR)
        bench.disable(DataType.MMS)
        bench.fails(0)
        bench.givesUp(25 * HOUR)
        assertWithMessage("title and text after a day of failures, the MMS switched off after their last backup").that(bench.texts())
            .isEqualTo("$TITLE | Last complete backup: SMS <T-2h>. $WHAT_TO_DO")
    }

    /** With no kind switched on every automatic backup fails before it has a mail connection. */
    @Test
    fun text_withNoKindSwitchedOn_saysOnlyWhatToDo() {
        bench.disable(DataType.SMS)
        bench.ended("retry", bench.attempt(BackupType.REGULAR, 0, 1, bench.accepting()))
        bench.ended("failure(backoff_cap_exceeded)", bench.attempt(BackupType.REGULAR, 25 * HOUR, 4, bench.accepting()))
        assertWithMessage("title and text after a day of failures with no kind switched on").that(bench.texts())
            .isEqualTo("$TITLE | $WHAT_TO_DO")
    }

    // ---- AC-4 (b): the time of each kind ------------------------------------------------------------------------

    /** A manual backup that gives up on nothing but the refused SMS dates the two kinds it went through. */
    @Test
    fun refusedKind_keepsItsOlderTime() {
        bench.enable(DataType.MMS, DataType.CALLLOG)
        bench.completes(0)
        bench.ended(GAVE_UP, bench.attempt(BackupType.MANUAL, 2 * HOUR, 0, bench.refusing()))
        assertWithMessage("times of the kinds after a backup at T+2h whose SMS was refused").that(bench.times())
            .isEqualTo("SMS=T+0h MMS=T+2h CALLLOG=T+2h")
    }

    /** With a limit of one message per backup the SMS uses the limit up, and the other kinds are not queried. */
    @Test
    fun kindTheLimitLeftOut_keepsItsOlderTime() {
        bench.enable(DataType.MMS, DataType.CALLLOG)
        bench.completes(0)
        bench.harness.setMaxItemsPerSync(1)
        bench.completes(2 * HOUR)
        assertWithMessage("times of the kinds after a complete backup at T+2h that queried the SMS only").that(bench.times())
            .isEqualTo("SMS=T+2h MMS=T+0h CALLLOG=T+0h")
    }

    /** The attempt went through the MMS and the calls, and it will be tried again. */
    @Test
    fun attemptThatWillBeRetried_datesNoKind() {
        bench.enable(DataType.MMS, DataType.CALLLOG)
        bench.completes(0)
        bench.fails(2 * HOUR)
        assertWithMessage("times of the kinds after an attempt at T+2h that will be retried").that(bench.times())
            .isEqualTo("SMS=T+0h MMS=T+0h CALLLOG=T+0h")
    }

    /**
     * A complete backup dates every kind it went through, also one without a message (the MMS); a kind that is
     * switched off gets none. AC-3 (d): Reset and the removal of the account (both call clearLastSyncData) forget the times.
     */
    @Test
    fun completeBackup_datesEachKindItWentThrough_andResetForgetsTheTimes() {
        bench.enable(DataType.MMS)
        bench.completes(0)
        assertWithMessage("times of the kinds after a complete backup at T").that(bench.times()).isEqualTo("SMS=T+0h MMS=T+0h CALLLOG=none")
        bench.store.clearLastSyncData()
        assertWithMessage("times of the kinds after clearLastSyncData()").that(bench.times()).isEqualTo("SMS=none MMS=none CALLLOG=none")
    }

    // ---- AC-4 (c): what it does not say -------------------------------------------------------------------------

    @Test
    fun notification_holdsNothingOfTheServer_theMessages_orTheAccount() {
        PreferenceManager.getDefaultSharedPreferences(context).edit().putString("imap_folder", FOLDER).commit()
        bench.aDayOfFailures()
        val forbidden = listOf(PHONE, BODY, REFUSAL, FOLDER, SmsFixture.OWNER, BackupWorker.REASON_MESSAGE_REFUSED)
        assertWithMessage("pieces of the server, the folder, the account or a message in the notification")
            .that(forbidden.filter { it in bench.everything() }.toString()).isEqualTo("[]")
    }

    // ---- AC-5: its form -----------------------------------------------------------------------------------------

    @Test
    fun lockedScreen_getsTheTitleAlone() {
        bench.aDayOfFailures()
        assertWithMessage("what a lock screen that hides private content is given").that(bench.lockScreen())
            .isEqualTo("visibility=private in its place=$TITLE | null")
    }

    @Test
    fun tap_opensTheMainScreen_andRemovesTheNotification() {
        bench.aDayOfFailures()
        assertWithMessage("what a tap on the notification opens").that(bench.tap())
            .isEqualTo("activity=com.zegoggles.smssync.activity.MainActivity immutable=true action=null extras=null")
        assertWithMessage("whether a tap removes the notification").that(bench.goesAtATap()).isEqualTo("true")
    }

    /** 1 and 2 are the ids of the backup's and the restore's progress notifications. The form also says whether it alerts once. */
    @Test
    fun notification_hasAnIdOfItsOwn_theAppsChannel_andIsNotOngoing() {
        bench.aDayOfFailures()
        assertWithMessage("id, channel and kind of the notification").that(bench.form()).isEqualTo("ids=[3] channel=sms_backup_plus ongoing=false alertsOnce=true")
    }

    // ---- AC-6: while the app may not post -----------------------------------------------------------------------

    @Test
    fun notificationsSwitchedOff_nothingIsPosted_andTheStretchStaysOpen() {
        bench.fails(0)
        bench.allowNotifications(false)
        val end = bench.attempt(BackupType.REGULAR, 25 * HOUR, 4, bench.refusing()).run()
        assertWithMessage("end, notification, stretch and warnings while the app's notifications are switched off")
            .that("$end ${bench.state()} warnings=${bench.warnings(NOT_ALLOWED)}")
            .isEqualTo("$GAVE_UP shown=none since=T+0h told=false warnings=1")
    }

    @Test
    fun onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts() {
        bench.fails(0)
        bench.allowNotifications(false)
        bench.givesUp(25 * HOUR)
        bench.allowNotifications(true)
        bench.givesUp(27 * HOUR)
        assertWithMessage("what is shown at T+27h, after the owner allowed notifications").that(bench.shown()).isEqualTo("$TITLE @T+27h")
    }

    @Test
    fun blockedChannel_countsAsNotAllowed() {
        bench.fails(0)
        bench.blockTheChannel()
        val end = bench.attempt(BackupType.REGULAR, 25 * HOUR, 4, bench.refusing()).run()
        assertWithMessage("end, notification, stretch and warnings while the app's channel is blocked")
            .that("$end ${bench.state()} warnings=${bench.warnings(NOT_ALLOWED)}")
            .isEqualTo("$GAVE_UP shown=none since=T+0h told=false warnings=1")
    }

    /** The worker's notification manager refuses the post as the platform does: with a SecurityException. */
    @Test
    fun postThatThePlatformRefuses_staysInTheWorker_andTheStretchStaysOpen() {
        bench.fails(0)
        val refusing = PostingFailsTestContext(context, SecurityException("posting is refused in this test"))
        val end = bench.attempt(BackupType.REGULAR, 25 * HOUR, 4, bench.refusing(), workerContext = refusing).run()
        assertWithMessage("end, stretch and warnings of an attempt whose notification the platform refused")
            .that("$end ${bench.stretch()} warnings=${bench.warnings(POST_REFUSED)}")
            .isEqualTo("$GAVE_UP since=T+0h told=false warnings=1")
    }

    /** Any other exception of the post, or of the count, stays in the worker too. */
    @Test
    fun otherErrorWhilePosting_staysInTheWorker_andTheStretchStaysOpen() {
        bench.fails(0)
        val failing = PostingFailsTestContext(context, IllegalStateException("posting fails in this test"))
        val end = bench.attempt(BackupType.REGULAR, 25 * HOUR, 4, bench.refusing(), workerContext = failing).run()
        assertWithMessage("end, stretch and warnings of an attempt whose notification could not be posted")
            .that("$end ${bench.stretch()} warnings=${bench.warnings(NOTICE_FAILED)}")
            .isEqualTo("$GAVE_UP since=T+0h told=false warnings=1")
    }

    /** At an API level that has the permission to post, the same check answers. Robolectric's answer does not follow the permission. */
    @Test
    @Config(sdk = [35])
    fun atApi35_onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts() {
        bench.fails(0)
        bench.allowNotifications(false)
        bench.givesUp(25 * HOUR)
        bench.allowNotifications(true)
        bench.givesUp(27 * HOUR)
        assertWithMessage("what is shown at T+27h at API 35, after the owner allowed notifications").that(bench.shown())
            .isEqualTo("$TITLE @T+27h")
    }

    private companion object {
        const val FOLDER = "u089-folder"
    }
}
```

#### F-5 `app/src/test/java/com/zegoggles/smssync/FailureNoticeSwitchOffTest.kt`

(A1, A2)

```kotlin
package com.zegoggles.smssync

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.os.Looper
import androidx.preference.PreferenceManager
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.preferences.DataTypePreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.scheduler.BackupScheduler
import com.zegoggles.smssync.service.BackupFailureNotice
import com.zegoggles.smssync.service.state.SyncEvent
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * U-089 (AC-3 (c)): what the settings event does to a stretch of failed automatic backups. This is the real App,
 * as in AppSettingsEventTest: Robolectric creates it, Hilt injects it, and its onCreate() subscribes to the event
 * on the main thread; only its scheduler is replaced. The stretch and its notification are put in place as
 * BackupFailureNotice leaves them, under the id it uses.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class FailureNoticeSwitchOffTest {

    private lateinit var app: App
    private lateinit var store: DataTypePreferences
    private lateinit var manager: NotificationManager

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        app = RuntimeEnvironment.application as App
        app.scheduler = Mockito.mock(BackupScheduler::class.java)
        store = Preferences(app).dataTypePreferences
        manager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        store.setFailingSince(SINCE)
        store.setFailureNotified()
        manager.notify(BackupFailureNotice.NOTIFICATION_ID, Notification.Builder(app, App.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification).setContentTitle("a shown notification").build())
    }

    @Test
    fun settingsEvent_autoBackupOff_forgetsTheStretch_andRemovesTheNotification() {
        setAutoBackup(false)
        handleTheSettingsEvent()
        assertWithMessage("notifications and stretch after the settings event with auto backup off").that(state())
            .isEqualTo("shown=0 since=${DataTypePreferences.NO_TIME} told=false")
    }

    /** Guard: a settings event while auto backup is on (another setting changed, or the app was updated) forgets nothing. */
    @Test
    fun settingsEvent_autoBackupOn_keepsTheStretch() {
        setAutoBackup(true)
        handleTheSettingsEvent()
        assertWithMessage("notifications and stretch after the settings event with auto backup on").that(state())
            .isEqualTo("shown=1 since=$SINCE told=true")
    }

    private fun state() = "shown=${shadowOf(manager).size()} since=${store.failingSince} told=${store.isFailureNotified}"

    private fun setAutoBackup(on: Boolean) {
        PreferenceManager.getDefaultSharedPreferences(app).edit().putBoolean("enable_auto_sync", on).commit()
    }

    private fun handleTheSettingsEvent() {
        check(App.syncStateRepository().tryEmitEvent(SyncEvent.AutoBackupSettingsChanged)) { "fixture: the event was not accepted" }
        shadowOf(Looper.getMainLooper()).idle()
    }

    private companion object {
        const val SINCE = 1_800_000_000_000L
    }
}
```

#### T-1 `sdlc/artifacts/build/sprints/sprint-025/U-089/evidence/tools/u089.py`

(the developer takes it out of this plan at I0; its blob is `ef85fc3dedbd639e7f1112ac4ba5ce7e90a4d7d0`)

```python
"""U-089: the tests, the version that does nothing, the rule, the notification, the injections and the verdict on a run.
From the repository root:
  python -B -I -X utf8 u089.py state start|tests|stub|rule|final   blobs of all files, nothing written
  python -B -I -X utf8 u089.py tests <plan.md>      F-2 to F-5 written from the plan: the bench and the three test classes
  python -B -I -X utf8 u089.py stub <plan.md>       F-1 written from the plan, the edits N: the store, the clock, a class that does nothing, the texts
  python -B -I -X utf8 u089.py rule                 the edits R: the one place in doWork, the rule, the switch-off, Reset (AC-1 to AC-3)
  python -B -I -X utf8 u089.py notification         the edits T: the text, the times, the form, "not allowed" (AC-4 to AC-6)
  python -B -I -X utf8 u089.py pristine <WORK>      copies of the main files of the complete change
  python -B -I -X utf8 u089.py inject <WORK> <id>   one fault, only on the complete change
  python -B -I -X utf8 u089.py restore <WORK>       the pristine copies back
  python -B -I -X utf8 u089.py classes <run>        the --tests arguments of a run
  python -B -I -X utf8 u089.py judge <run> <test-results-dir> <Gradle's log>   exit 0: matches; 1: does not; 2: a whole-suite run whose only failure is the known timing fault
  python -B -I -X utf8 u089.py totals <test-results-dir>   the sums and one line for each class
  python -B -I -X utf8 u089.py known <test-results-dir>    the failed tests of a whole-suite run, and whether the only one is the known timing fault
  python -B -I -X utf8 u089.py cover <jacoco.xml>   the LINE counters of the packages, and the missed lines of the changed files with their text
  python -B -I -X utf8 u089.py newmissed <cover of I0> <cover of the end>
Texts are compared with LF; a file keeps the line ends it has. A blob is what Git would store."""
import glob, hashlib, os, re, sys
import xml.etree.ElementTree as ET

MAIN = 'app/src/main/java/com/zegoggles/smssync/'
BW = MAIN + 'service/BackupWorker.kt'
NOTICE = MAIN + 'service/BackupFailureNotice.kt'
DTP = MAIN + 'preferences/DataTypePreferences.java'
APP = MAIN + 'App.java'
STRINGS = 'app/src/main/res/values/strings.xml'
TEST = 'app/src/test/java/com/zegoggles/smssync/'
BENCH = TEST + 'service/BackupFailureTestBench.kt'
COUNT_TEST = TEST + 'service/BackupFailureCountTest.kt'
NOTIFICATION_TEST = TEST + 'service/BackupFailureNotificationTest.kt'
APP_TEST = TEST + 'FailureNoticeSwitchOffTest.kt'

# ---- N: the version that does nothing. The store, the clock, the texts; a class whose two functions are empty ------
STORE = r'''    // -------------------------------------------------------------------------
    // U-089: what BackupFailureNotice keeps in this preferences file. A stretch of failed automatic
    // backups has two keys: its time, which BackupFailureNotice stores at a failure, and a note that
    // its notification has been posted. setFailureNotified writes the note only if the time is
    // stored, and each of the three functions that remove the time removes the note in the same
    // write. Each kind has one more key: a time that BackupFailureNotice stores for the kinds an
    // attempt went through. The times are longs, in milliseconds as the worker's clock gives them.
    // The functions below store and forget; BackupFailureNotice decides.
    // -------------------------------------------------------------------------

    /** What a getter of a time answers when none is stored. */
    public static final long NO_TIME = -1L;

    private static final String FAILING_SINCE_KEY = "auto_backup_failing_since";
    private static final String FAILURE_NOTIFIED_KEY = "auto_backup_failure_notified";
    private static final String GONE_THROUGH_AT_KEY_PREFIX = "backup_gone_through_at_";

    private static String goneThroughAtKey(DataType dataType) {
        return GONE_THROUGH_AT_KEY_PREFIX + dataType.name();
    }

    /** @return the stored time of the stretch ({@link #setFailingSince}), or {@link #NO_TIME} */
    public long getFailingSince() {
        return sharedPreferences.getLong(FAILING_SINCE_KEY, NO_TIME);
    }

    /** Stores the stretch's time, with a commit(). The note is left as it is. */
    public boolean setFailingSince(long time) {
        return sharedPreferences.edit().putLong(FAILING_SINCE_KEY, time).commit();
    }

    /** @return whether the note is stored ({@link #setFailureNotified}) */
    public boolean isFailureNotified() {
        return sharedPreferences.getBoolean(FAILURE_NOTIFIED_KEY, false);
    }

    /**
     * Notes, with a commit(), that the stored stretch has had its notification. The look for the stretch
     * and the write are one step under the record's lock, which {@link #clearLastSyncData} holds too.
     *
     * @return true when the note was written; false when no stretch is stored (nothing is written then)
     *         or when the commit failed
     */
    public boolean setFailureNotified() {
        synchronized (SMS_RECORD_LOCK) {
            return sharedPreferences.contains(FAILING_SINCE_KEY)
                && sharedPreferences.edit().putBoolean(FAILURE_NOTIFIED_KEY, true).commit();
        }
    }

    private boolean hasFailureStretch() {
        return sharedPreferences.contains(FAILING_SINCE_KEY) || sharedPreferences.contains(FAILURE_NOTIFIED_KEY);
    }

    /** Forgets the stretch and its note in one commit(). Writes nothing when neither is stored. */
    public void clearFailureStretch() {
        if (hasFailureStretch()) {
            sharedPreferences.edit().remove(FAILING_SINCE_KEY).remove(FAILURE_NOTIFIED_KEY).commit();
        }
    }

    /**
     * The same with apply(), for the main thread: both are gone for this process at once, and the file is
     * written later. A process that ends before that write keeps both in the file.
     */
    public void clearFailureStretchLater() {
        if (hasFailureStretch()) {
            sharedPreferences.edit().remove(FAILING_SINCE_KEY).remove(FAILURE_NOTIFIED_KEY).apply();
        }
    }

    /** @return the time that {@link #setGoneThroughAt} stored for {@code dataType}, or {@link #NO_TIME} */
    public long getGoneThroughAt(@NonNull DataType dataType) {
        return sharedPreferences.getLong(goneThroughAtKey(dataType), NO_TIME);
    }

    /** Stores {@code time} for each of these kinds in one commit(). Writes nothing for an empty set. */
    public void setGoneThroughAt(@NonNull Set<DataType> dataTypes, long time) {
        if (dataTypes.isEmpty()) return;
        final SharedPreferences.Editor editor = sharedPreferences.edit();
        for (DataType type : dataTypes) {
            editor.putLong(goneThroughAtKey(type), time);
        }
        editor.commit();
    }

'''
CLOCK = r'''    /**
     * U-089 (IC-4): the clock of the count of failed automatic backups: the system's time of day in milliseconds,
     * unless a test sets another. doWork reads it once, when it hands the attempt to BackupFailureNotice.
     */
    @androidx.annotation.VisibleForTesting(otherwise = androidx.annotation.VisibleForTesting.PRIVATE)
    internal var now: () -> Long = System::currentTimeMillis

'''
TEXTS = r'''  <string name="notification_auto_backup_failing_title">Automatic backups are failing</string>
  <string name="notification_auto_backup_failing_last">Last complete backup: <xliff:g id="kinds_with_times">%1$s</xliff:g>.</string>
  <string name="notification_auto_backup_failing_not_known">not known</string>
  <string name="notification_auto_backup_failing_action">Open the app and tap Backup to try it.</string>
'''
ATTEMPT_FIELD = '    internal val attempt = BackupAttempt()\n\n'
LOGIN_ERROR_TEXT = '  <string name="notification_auth_failure">SMSBackup+ login error</string>\n'
N_EDITS = [
    (BW, ATTEMPT_FIELD + '    override suspend fun doWork(): Result {\n', ATTEMPT_FIELD + CLOCK + '    override suspend fun doWork(): Result {\n'),
    (DTP, '    public long getMostRecentSyncedDate() {\n', STORE + '    public long getMostRecentSyncedDate() {\n'),
    (STRINGS, LOGIN_ERROR_TEXT, LOGIN_ERROR_TEXT + TEXTS),
]

# ---- R: the rule (AC-1 to AC-3) ---------------------------------------------------------------------------------
ATTEMPT_DOC_OLD = r'''     * U-088 (IC-5): what this attempt did, in the app's own words. Read it when doWork has returned a result
     * (story U-089 does); WorkManager's Result is not asked.
'''
ATTEMPT_DOC = r'''     * U-088 (IC-5): what this attempt did, in the app's own words. It is final when the run has its result;
     * doWork then hands it to BackupFailureNotice (U-089), if the run's job is active. Of WorkManager's Result
     * doWork asks one thing: whether it is a retry.
'''
DO_WORK_OLD = r'''    override suspend fun doWork(): Result {
        // U-075 (BUG-029): the type is inferred first, and only a run the user started from the
'''
IF_ACTIVE = '        if (currentCoroutineContext().isActive) {\n'
ENDED = '            BackupFailureNotice(applicationContext, preferences).attemptEnded(backupType, attempt, result == Result.retry(), now())\n'
PLACE = IF_ACTIVE + ENDED + '        }\n'
DO_WORK_HEAD = r'''    override suspend fun doWork(): Result {
        val backupType = inferBackupType()
        val result = resultOf(backupType)
        // U-089 (IC-1): every result that doWork returns comes past here, whichever line of resultOf returned it:
        // a success, a retry, a failure, the failure of the broad catch, and both ends because auto backup is off.
        // No turn of BackupTurn is held here. A run that ends by throwing, as a cancelled one does, does not come
        // here. A result that is returned while the run's job is cancelled is not handed on either, a success no
        // more than a failure (CNTR-MODERNIZATION-004 v9, Error Handling: WorkManager does not apply the result
        // of a stopped run).
'''
RESULT_OF = r'''        return result
    }

    /** The run from its foreground request to its result: what doWork did before U-089, with the type handed in. */
    private suspend fun resultOf(backupType: BackupType): Result {
        // U-075 (BUG-029): the type is inferred first (by doWork), and only a run the user started from the
'''
DO_WORK = DO_WORK_HEAD + PLACE + RESULT_OF
INFER_OLD = r'''        // (WorkerForeground.kt). The notification itself is unchanged (App.CHANNEL_ID, id 1, dataSync).
        val backupType = inferBackupType()
        if (!backupType.isBackground()) {
'''
INFER = r'''        // (WorkerForeground.kt). The notification itself is unchanged (App.CHANNEL_ID, id 1, dataSync).
        if (!backupType.isBackground()) {
'''
LOOP_DOC_OLD = r'''     * k-9 append returned normally (no exception). If [openFolder] or [appendMessages] throws
     * (folder error, login error, append error, cancellation), the exception propagates out of
     * the loop before [setMaxSyncedDateAfterAppend] can be called, so the watermark is never updated for
     * the failed batch. Per-batch watermark writes are preserved (durable checkpoint behavior):
'''
LOOP_DOC = r'''     * k-9 append returned normally (no exception). If [openFolder] or [appendMessages] throws
     * (folder error, login error, append error, cancellation), [setMaxSyncedDateAfterAppend] is not
     * called, so the watermark is never updated for the failed batch; whether the exception then leaves
     * the loop is said below (U-088). Per-batch watermark writes are preserved (durable checkpoint behavior):
'''
ENDED_BODY_OLD = r'''    internal fun attemptEnded(type: BackupType, attempt: BackupAttempt, willBeRetried: Boolean, now: Long) {
    }
'''
COUNTED = '        synchronized(LOCK) { count(type, attempt, willBeRetried, now) }\n'
ENDED_BODY = '    internal fun attemptEnded(type: BackupType, attempt: BackupAttempt, willBeRetried: Boolean, now: Long) {\n' + COUNTED + '    }\n'
SWITCHED_OFF_OLD = r'''    fun autoBackupSwitchedOff() {
    }
'''
SWITCHED_OFF = r'''    fun autoBackupSwitchedOff() {
        synchronized(LOCK) {
            preferences.dataTypePreferences.clearFailureStretchLater()
            NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
        }
    }
'''
STORE_VAL = '        val store = preferences.dataTypePreferences\n'
AUTOMATIC = '        val automatic = type == BackupType.INCOMING || type == BackupType.REGULAR\n'
IF_SUCCESSFUL = '        if (attempt.successful) {\n'
IF_FAILED = '        } else if (attempt.didBackup && automatic && preferences.isAutoBackupEnabled) {\n'
FAILED_CALL = '            failed(store, gaveUp = !willBeRetried, now = now)\n'
CANCEL = '        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)\n'
CLEAR = '        store.clearFailureStretch()\n'
IF_FIRST = '        if (since == DataTypePreferences.NO_TIME || since > now) {\n'
SINCE_NOW = '            since = now\n            store.setFailingSince(now)\n'
IF_NOT_YET = '        if (!gaveUp || now - since < DAY_MS || store.isFailureNotified) return\n'
POST_PLAIN = '        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification(now))\n'
NOTED = '        store.setFailureNotified()\n'
PLAIN_NOTIFICATION = r'''    /** The notification, so far: the fixed title, on the app's channel, with the time of the attempt. */
    private fun notification(now: Long): Notification =
        NotificationCompat.Builder(context, App.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.notification_auto_backup_failing_title))
            .setWhen(now)
            .build()

'''
RULE = r'''    private fun count(type: BackupType, attempt: BackupAttempt, willBeRetried: Boolean, now: Long) {
''' + STORE_VAL + AUTOMATIC + IF_SUCCESSFUL + r'''            completed(store)
''' + IF_FAILED + FAILED_CALL + r'''        }
    }

    /**
     * A complete backup: the stored time and the note are removed in one write, and the notification is removed,
     * whether a stretch was stored or not (DataTypePreferences.clearLastSyncData can leave one shown without a stretch).
     */
    private fun completed(store: DataTypePreferences) {
        if (store.failingSince != DataTypePreferences.NO_TIME) {
            Log.i(BackupWorker.TAG, "BackupWorker: a backup is complete; the count of failed automatic backups ends")
        }
''' + CLEAR + CANCEL + r'''    }

    /**
     * A failure: an attempt of an automatic backup that began its work and is not complete, while auto backup is on.
     * [gaveUp]: it will not be retried.
     */
    private fun failed(store: DataTypePreferences, gaveUp: Boolean, now: Long) {
        var since = store.failingSince
''' + IF_FIRST + r'''            // No stretch is stored: this failure begins one. Or the stored time lies in the future (for instance
            // because the phone's clock was set back behind the first failure): it becomes the current time, the
            // day begins anew, and the note of a posted notification stays as it is.
''' + SINCE_NOW + r'''            Log.i(BackupWorker.TAG, "BackupWorker: an automatic backup failed; the day after which the owner is told begins now")
        }
''' + IF_NOT_YET + POST_PLAIN + NOTED + r'''        Log.i(BackupWorker.TAG, "BackupWorker: automatic backups have failed for a day; the owner is told by a notification")
    }

'''
RESET_OLD = r'''                editor.remove(refusedKey(type));   // U-088: Reset and account removal forget the marks too
            }
'''
FORGET_TIMES = '                editor.remove(goneThroughAtKey(type));   // U-089: and the time that setGoneThroughAt stored for the kind\n'
FORGET_STRETCH = r'''            // U-089: and the stretch of failed automatic backups with its note. No notification is removed here.
            editor.remove(FAILING_SINCE_KEY);
            editor.remove(FAILURE_NOTIFIED_KEY);
'''
RESET = '                editor.remove(refusedKey(type));   // U-088: Reset and account removal forget the marks too\n' + FORGET_TIMES + '            }\n' + FORGET_STRETCH
RESCHEDULE_HEAD = '    private void rescheduleJobs() {\n'
OFF_OLD = r'''            scheduler.cancelWaitingAutomatic();
        }
    }
'''
OFF_CALL = '            new BackupFailureNotice(this, preferences).autoBackupSwitchedOff();\n'
OFF = r'''            scheduler.cancelWaitingAutomatic();
            // U-089 (CNTR-MODERNIZATION-004 v9, Rule 4b): while auto backup is off, each settings event that is
            // handled here also forgets the stretch of failed automatic backups and removes its notification.
''' + OFF_CALL + r'''        }
    }
'''
R_EDITS = [
    (BW, 'import kotlinx.coroutines.ensureActive\n', 'import kotlinx.coroutines.ensureActive\nimport kotlinx.coroutines.isActive\n'),
    (BW, ATTEMPT_DOC_OLD, ATTEMPT_DOC),
    (BW, DO_WORK_OLD, DO_WORK),
    (BW, INFER_OLD, INFER),
    (BW, LOOP_DOC_OLD, LOOP_DOC),
    (NOTICE, ENDED_BODY_OLD, ENDED_BODY),
    (NOTICE, SWITCHED_OFF_OLD, SWITCHED_OFF),
    (NOTICE, '    companion object {\n', RULE + PLAIN_NOTIFICATION + '    companion object {\n'),
    (DTP, RESET_OLD, RESET),
    (APP, 'import com.zegoggles.smssync.scheduler.BackupScheduler;\n',
          'import com.zegoggles.smssync.scheduler.BackupScheduler;\nimport com.zegoggles.smssync.service.BackupFailureNotice;\n'),
    (APP, OFF_OLD, OFF),
]

# ---- T: the notification (AC-4 to AC-6) --------------------------------------------------------------------------
CATCH = '        } catch (e: RuntimeException) {\n'
ENDED_SAFELY = ('    internal fun attemptEnded(type: BackupType, attempt: BackupAttempt, willBeRetried: Boolean, now: Long) {\n'
                '        try {\n    ' + COUNTED + CATCH +
                '            Log.w(BackupWorker.TAG, "BackupWorker: the count of failed automatic backups, or its notification, failed", e)\n'
                '        }\n    }\n')
DATED = '        if (!attempt.failedOtherwise && !willBeRetried) store.setGoneThroughAt(attempt.goneThrough, now)\n'
DATING = r'''        // An attempt that is complete, and one that will not be retried and failed on nothing but refusals, date
        // the kinds they went through. An attempt that did no backup went through none.
''' + DATED
IF_MAY_NOT = '        if (!mayPost(manager)) {\n'
POST = '            manager.notify(NOTIFICATION_ID, notification(now))\n'
CATCH_REFUSED = '        } catch (e: SecurityException) {\n'
POSTING = r'''        val manager = NotificationManagerCompat.from(context)
''' + IF_MAY_NOT + r'''            Log.w(BackupWorker.TAG, "BackupWorker: automatic backups have failed for a day, but the app may not post notifications")
            return
        }
        try {
''' + POST + CATCH_REFUSED + r'''            // notify threw a SecurityException after mayPost had said yes. Nothing is noted, so the next automatic
            // attempt that gives up asks again.
            Log.w(BackupWorker.TAG, "BackupWorker: automatic backups have failed for a day, but the notification was refused", e)
            return
        }
'''
ENABLED = '            manager.getNotificationChannelCompat(App.CHANNEL_ID)?.importance != NotificationManagerCompat.IMPORTANCE_NONE\n'
ARE_ENABLED = '        manager.areNotificationsEnabled() &&\n'
IMMUTABLE = '            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE\n'
TITLE_ALONE = r'''        val titleAlone = NotificationCompat.Builder(context, App.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .build()
'''
AUTO_CANCEL = '            .setAutoCancel(true)\n'
ALERT_ONCE = '            .setOnlyAlertOnce(true)\n'
IF_NO_KIND = '        if (kinds.isEmpty()) return whatToDo\n'
KINDS = '        val kinds = store.enabled()\n'
WHOLE_TEXT = '        return context.getString(R.string.notification_auto_backup_failing_last, times) + " " + whatToDo\n'
NOTIFICATION = r'''    /**
     * Asks the platform two things: whether the app's notifications are enabled, and whether the app's channel has
     * another importance than "none". A channel that the platform does not know counts as not blocked; before
     * Android 8 it knows none.
     */
    private fun mayPost(manager: NotificationManagerCompat): Boolean =
''' + ARE_ENABLED + ENABLED + r'''
    /**
     * The notification: the fixed title; the text of [text], also as the big text; a content intent for
     * MainActivity, immutable, without an action and without extras; auto-cancel; private visibility, with a
     * public version that has the title and the icon alone; "alert once"; and [now] as its time.
     */
    private fun notification(now: Long): Notification {
        val title = context.getString(R.string.notification_auto_backup_failing_title)
        val text = text()
        val opensTheApp = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java),
''' + IMMUTABLE + r'''        )
''' + TITLE_ALONE + r'''        return NotificationCompat.Builder(context, App.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(opensTheApp)
''' + AUTO_CANCEL + ALERT_ONCE + r'''            .setWhen(now)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(titleAlone)
            .build()
    }

    /**
     * The kinds that are enabled now, in the order of DataType, each with its stored time
     * (DataTypePreferences.getGoneThroughAt; the default locale's medium date and short time) or "not known"; then
     * what the owner can do. With no kind enabled, only the latter. It is made of the kinds' names, those times and
     * three fixed texts, and of nothing else.
     */
    private fun text(): String {
''' + STORE_VAL + r'''        val whatToDo = context.getString(R.string.notification_auto_backup_failing_action)
''' + KINDS + IF_NO_KIND + r'''        val format = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        val times = kinds.joinToString(", ") { kind ->
            val at = store.getGoneThroughAt(kind)
            val time = if (at == DataTypePreferences.NO_TIME) {
                context.getString(R.string.notification_auto_backup_failing_not_known)
            } else {
                format.format(Date(at))
            }
            context.getString(kind.resId) + " " + time
        }
''' + WHOLE_TEXT + r'''    }

'''
T_EDITS = [
    (NOTICE, ENDED_BODY, ENDED_SAFELY),
    (NOTICE, STORE_VAL + AUTOMATIC, STORE_VAL + DATING + AUTOMATIC),
    (NOTICE, POST_PLAIN, POSTING),
    (NOTICE, PLAIN_NOTIFICATION, NOTIFICATION),
]

# ---- the blobs of every state ---------------------------------------------------------------------------------------
BLOBS = {
    'start': {
        'app/src/main/java/com/zegoggles/smssync/App.java': 'fdad0ea2dabab19d5a464815c9ece6dad90110ef',
        'app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java': 'db5f8ed66aee8e486521a228c34d13d9b94930ad',
        'app/src/main/java/com/zegoggles/smssync/service/BackupFailureNotice.kt': 'absent',
        'app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt': '7837821def851295e4c10972c40d89da44d0256f',
        'app/src/main/res/values/strings.xml': '958f55f33199976a8fd80dec4aee18af0599c516',
        'app/src/test/java/com/zegoggles/smssync/FailureNoticeSwitchOffTest.kt': 'absent',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureCountTest.kt': 'absent',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureNotificationTest.kt': 'absent',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureTestBench.kt': 'absent',
    },
    'tests': {
        'app/src/main/java/com/zegoggles/smssync/App.java': 'fdad0ea2dabab19d5a464815c9ece6dad90110ef',
        'app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java': 'db5f8ed66aee8e486521a228c34d13d9b94930ad',
        'app/src/main/java/com/zegoggles/smssync/service/BackupFailureNotice.kt': 'absent',
        'app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt': '7837821def851295e4c10972c40d89da44d0256f',
        'app/src/main/res/values/strings.xml': '958f55f33199976a8fd80dec4aee18af0599c516',
        'app/src/test/java/com/zegoggles/smssync/FailureNoticeSwitchOffTest.kt': 'd894fce764a4b78f09c42f63088031d609adc888',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureCountTest.kt': '1e3382c8aa08c1ef656080b822d4fdfcd1434c4f',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureNotificationTest.kt': '7b6a3c6d57eb992be1f7b2b78080c5ee4219c2f4',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureTestBench.kt': 'ee1db3dde2885373d3139e5be732c7122dd63132',
    },
    'stub': {
        'app/src/main/java/com/zegoggles/smssync/App.java': 'fdad0ea2dabab19d5a464815c9ece6dad90110ef',
        'app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java': '26519c3050526588cd32bc4847646e493d360591',
        'app/src/main/java/com/zegoggles/smssync/service/BackupFailureNotice.kt': '3f6ee1d21d4791a2cd6acd1a0f3a62221f6bf1a7',
        'app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt': '7e83e72dcd6bd0ab0d623d1c0ae54852ff200cf8',
        'app/src/main/res/values/strings.xml': '47267121b79bb3bde3b5d9358e25ae0b2e77ae01',
        'app/src/test/java/com/zegoggles/smssync/FailureNoticeSwitchOffTest.kt': 'd894fce764a4b78f09c42f63088031d609adc888',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureCountTest.kt': '1e3382c8aa08c1ef656080b822d4fdfcd1434c4f',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureNotificationTest.kt': '7b6a3c6d57eb992be1f7b2b78080c5ee4219c2f4',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureTestBench.kt': 'ee1db3dde2885373d3139e5be732c7122dd63132',
    },
    'rule': {
        'app/src/main/java/com/zegoggles/smssync/App.java': 'b63726d1a278ece57c3c438da2991af6710f1b25',
        'app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java': '7fbc64748e374eef80eb2890d52c4824c7fe030c',
        'app/src/main/java/com/zegoggles/smssync/service/BackupFailureNotice.kt': 'bb50f2c08d7de8c837f7a17f82c1d6e73135d6af',
        'app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt': '1e210b04a27696862efbe773d723b06958df57c2',
        'app/src/main/res/values/strings.xml': '47267121b79bb3bde3b5d9358e25ae0b2e77ae01',
        'app/src/test/java/com/zegoggles/smssync/FailureNoticeSwitchOffTest.kt': 'd894fce764a4b78f09c42f63088031d609adc888',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureCountTest.kt': '1e3382c8aa08c1ef656080b822d4fdfcd1434c4f',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureNotificationTest.kt': '7b6a3c6d57eb992be1f7b2b78080c5ee4219c2f4',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureTestBench.kt': 'ee1db3dde2885373d3139e5be732c7122dd63132',
    },
    'final': {
        'app/src/main/java/com/zegoggles/smssync/App.java': 'b63726d1a278ece57c3c438da2991af6710f1b25',
        'app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java': '7fbc64748e374eef80eb2890d52c4824c7fe030c',
        'app/src/main/java/com/zegoggles/smssync/service/BackupFailureNotice.kt': '47588ad7044ac4837a16a66f07b43149abc208cc',
        'app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt': '1e210b04a27696862efbe773d723b06958df57c2',
        'app/src/main/res/values/strings.xml': '47267121b79bb3bde3b5d9358e25ae0b2e77ae01',
        'app/src/test/java/com/zegoggles/smssync/FailureNoticeSwitchOffTest.kt': 'd894fce764a4b78f09c42f63088031d609adc888',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureCountTest.kt': '1e3382c8aa08c1ef656080b822d4fdfcd1434c4f',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureNotificationTest.kt': '7b6a3c6d57eb992be1f7b2b78080c5ee4219c2f4',
        'app/src/test/java/com/zegoggles/smssync/service/BackupFailureTestBench.kt': 'ee1db3dde2885373d3139e5be732c7122dd63132',
    },
}

# ---- the injections: id -> [(file, old, new), ...], each on the complete change -------------------------------------
DAY_LINE = '        private const val DAY_MS = 24 * 60 * 60 * 1000L\n'
ID_LINE = '        const val NOTIFICATION_ID = 3\n'
SINCE_KEPT = '        return sharedPreferences.edit().putLong(FAILING_SINCE_KEY, time).commit();\n'
CLEAR_COMMIT = '            sharedPreferences.edit().remove(FAILING_SINCE_KEY).remove(FAILURE_NOTIFIED_KEY).commit();\n'
NOT_ALLOWED_END = ('            Log.w(BackupWorker.TAG, "BackupWorker: automatic backups have failed for a day, but the app may not post notifications")\n'
                   '            return\n')
RESULT = '        val result = resultOf(backupType)\n'
BROAD_FAILURE = '            Result.failure(workDataOf(KEY_FAILURE_REASON to (e.message ?: "unknown")))\n'
FILE_END = '        through.addAll(queried - refusedKinds.keys)\n        failedOtherwise = false\n    }\n}\n'
FAILED_HEAD = '    private fun failed(store: DataTypePreferences, gaveUp: Boolean, now: Long) {\n        var since = store.failingSince\n'
KINDS_OF = 'com.zegoggles.smssync.mail.DataType'
INJ = {
    'M-1': [(NOTICE, IF_NOT_YET, '        if (!gaveUp || store.isFailureNotified) return\n')],
    'M-2': [(NOTICE, DAY_LINE, DAY_LINE.replace('24', '25'))],
    'M-3': [(NOTICE, IF_FIRST, '        if (since != now) {\n')],
    'M-4': [(NOTICE, IF_SUCCESSFUL, '        if (attempt.successful || attempt.goneThrough.isNotEmpty()) {\n')],
    'M-5': [(NOTICE, SINCE_NOW, '            since = ' + KINDS_OF + '.values().map { store.getGoneThroughAt(it) }.filter { it != DataTypePreferences.NO_TIME }.maxOrNull() ?: now\n'
                                '            store.setFailingSince(since)\n')],
    'M-6': [(NOTICE, NOTED, '')],
    'M-7': [(DTP, CLEAR_COMMIT, '            sharedPreferences.edit().remove(FAILING_SINCE_KEY).commit();\n')],
    'M-8': [(NOTICE, IF_NOT_YET, '        if (now - since < DAY_MS || store.isFailureNotified) return\n')],
    'M-9': [(DTP, SINCE_KEPT, '        sharedPreferences.edit().putLong(FAILING_SINCE_KEY, time).apply();\n        return true;\n')],
    'M-10': [(NOTICE, IF_FIRST, '        if (since == DataTypePreferences.NO_TIME) {\n')],
    'M-11': [(NOTICE, IF_FAILED, IF_FAILED.replace(') {', ' && attempt.refused.isNotEmpty()) {'))],
    'M-12': [(BW, RESULT, '        val result = try {\n            resultOf(backupType)\n        } catch (notSeen: NotSeenInjected) {\n            return notSeen.result\n        }\n'),
             (BW, BROAD_FAILURE, '            throw NotSeenInjected(Result.failure(workDataOf(KEY_FAILURE_REASON to (e.message ?: "unknown"))))\n'),
             (BW, FILE_END, FILE_END + '\n/** Injected (M-12): carries the broad catch\'s failure past the place in doWork. */\n'
                                       'internal class NotSeenInjected(val result: ListenableWorker.Result) : RuntimeException()\n')],
    'M-13': [(NOTICE, AUTOMATIC, AUTOMATIC.replace('REGULAR\n', 'REGULAR || type == BackupType.MANUAL\n'))],
    'M-14': [(BW, IF_ACTIVE, '        run {\n')],
    'M-15': [(NOTICE, CLEAR + CANCEL, CLEAR)],
    'M-16': [(NOTICE, IF_SUCCESSFUL, '        if (!attempt.failedOtherwise && attempt.refused.isEmpty() && !willBeRetried) {\n')],
    'M-17': [(APP, OFF_CALL, '')],
    'M-18': [(NOTICE, DATED, DATED.replace('attempt.goneThrough', 'attempt.goneThrough + attempt.refused.keys'))],
    'M-19': [(NOTICE, TITLE_ALONE, TITLE_ALONE.replace('            .build()\n', '            .setContentText(text)\n            .build()\n'))],
    'M-20': [(NOTICE, NOT_ALLOWED_END, NOT_ALLOWED_END.replace('            return\n', '            store.setFailureNotified()\n            return\n'))],
    'M-21': [(NOTICE, CATCH, '        } catch (e: IllegalMonitorStateException) {\n')],
    'M-22': [(NOTICE, AUTOMATIC, '        val automatic = type.isBackground()\n')],
    'M-23': [(NOTICE, FAILED_CALL, FAILED_CALL.replace('now = now)', 'now = now, incoming = type == BackupType.INCOMING)')),
             (NOTICE, FAILED_HEAD, '    private fun failed(store: DataTypePreferences, gaveUp: Boolean, now: Long, incoming: Boolean) {\n'
                                   '        val apart = androidx.preference.PreferenceManager.getDefaultSharedPreferences(context)\n'
                                   '        var since = if (incoming) apart.getLong("auto_backup_failing_since_INCOMING", DataTypePreferences.NO_TIME) else store.failingSince\n'),
             (NOTICE, SINCE_NOW, '            since = now\n'
                                 '            if (incoming) apart.edit().putLong("auto_backup_failing_since_INCOMING", now).commit() else store.setFailingSince(now)\n')],
    'M-24': [(DTP, FORGET_TIMES, ''), (DTP, FORGET_STRETCH, '')],
    'M-25': [(NOTICE, KINDS, '        val kinds = ' + KINDS_OF + '.values().toList()\n')],
    'M-26': [(NOTICE, ID_LINE, ID_LINE.replace('3', '1'))],
    'M-27': [(NOTICE, AUTO_CANCEL, '')],
    'M-28': [(NOTICE, IF_FAILED, '        } else if (attempt.didBackup && automatic) {\n')],
    'M-29': [(DTP, CLEAR_COMMIT, '            sharedPreferences.edit().remove(FAILURE_NOTIFIED_KEY).commit();\n')],
    'M-30': [(NOTICE, IF_FAILED, '        } else if ((attempt.didBackup && automatic || type == BackupType.SKIP) && preferences.isAutoBackupEnabled) {\n')],
    'M-31': [(NOTICE, DATED, DATED.replace('attempt.goneThrough', 'preferences.dataTypePreferences.enabled()'))],
    'M-32': [(NOTICE, IF_NO_KIND, '')],
    'M-33': [(NOTICE, ARE_ENABLED + ENABLED, '        manager.areNotificationsEnabled()\n')],
    'M-34': [(BW, RESULT, '        val result = try {\n            resultOf(backupType)\n        } catch (e: kotlinx.coroutines.CancellationException) {\n'
                          '            BackupFailureNotice(applicationContext, preferences).attemptEnded(backupType, attempt, false, now())\n'
                          '            throw e\n        }\n')],
    'M-35': [(NOTICE, IF_SUCCESSFUL, '        if (attempt.successful && automatic) {\n')],
    'M-36': [(APP, RESCHEDULE_HEAD, RESCHEDULE_HEAD + '        new BackupFailureNotice(this, preferences).autoBackupSwitchedOff();\n')],
    'M-37': [(NOTICE, DATED, '        store.setGoneThroughAt(attempt.goneThrough, now)\n')],
    'M-38': [(NOTICE, WHOLE_TEXT, WHOLE_TEXT.replace('+ " " + whatToDo', '+ " " + store.getFolder(' + KINDS_OF + '.SMS) + " " + whatToDo'))],
    'M-39': [(NOTICE, IMMUTABLE, IMMUTABLE.replace('FLAG_IMMUTABLE', 'FLAG_MUTABLE'))],
    'M-40': [(NOTICE, CATCH_REFUSED, '        } catch (e: IllegalMonitorStateException) {\n')],
    'M-41': [(NOTICE, ALERT_ONCE, '')],
}
# for each injection: the blobs of the files it changes, in the order of their paths
INJECTED = {
    'M-1': ['04a1b08098506f1b4f75b452038d1083e1b606b4'],
    'M-2': ['b167f32190ef381927898509205450bf66052a16'],
    'M-3': ['2eef84b4d9ea498a80776bc38d575740ccbc0424'],
    'M-4': ['7bbe0dc712c21496ab5ca873c1ee440ec393a528'],
    'M-5': ['f880e617111f6491d0654a923c4b51513cab4ebd'],
    'M-6': ['9166b5f7bb349be79cecf52dbfa7f4c14163580b'],
    'M-7': ['bdf83b5b527ca1e46118dd1470e593dd0282c5b0'],
    'M-8': ['356170092758eca692ce9ced96063a3483899030'],
    'M-9': ['688ec6bb256153cf75e8435681d6a39f9c33105e'],
    'M-10': ['8b549fad689db5e5b0e764c1cc2e2ffca76dc2bd'],
    'M-11': ['31c0972988bf5c7257c54ec85233ecfd3ea4cdf8'],
    'M-12': ['bd3e1e2de57fac6a362f2867e7006dfc72fc5d15'],
    'M-13': ['8bb43a41944e506cfd2945fc8537759920db35a9'],
    'M-14': ['0806d8605c270c8e2f1ada766171b23ece0a30aa'],
    'M-15': ['fe6e3ac740b3d1f0ac9b78b6326317c12bb9a22f'],
    'M-16': ['35a753ef98db5b90b34909feda2f96414c427195'],
    'M-17': ['4593901f53d4dab1b137e2187416d545e78178e2'],
    'M-18': ['c784520e3ea829af19cbbcfd9111642787050fa8'],
    'M-19': ['0eab3a4094f6b7cbd8428118d5452575400deaad'],
    'M-20': ['e3ca4a5ff048ef42d4e8000f9ac538234b6114db'],
    'M-21': ['acff3b08b74e72f711acc8e6cc2f22e1dc706cdd'],
    'M-22': ['cf9257600837cc014fa13efa3bf2ce1aebdd52d5'],
    'M-23': ['ef249a0498e934d1c20cfd05141dec2abb76d552'],
    'M-24': ['26519c3050526588cd32bc4847646e493d360591'],
    'M-25': ['a1423efccf5596157c684acb5cd9cc16d87618b7'],
    'M-26': ['495f1fca5f98d154bd16c913a2b464ce87483356'],
    'M-27': ['fe36ac3aabe1d66813c8ae14a8598f1eb2a1b290'],
    'M-28': ['8804f84de4af4e40d3791463ebf6e1c26a245a2b'],
    'M-29': ['bcd8c7a3dacab618b14471a14bfb2275ef6a0ebf'],
    'M-30': ['b0ad902f584a4e16213f459b6d904dbe6aa44d1d'],
    'M-31': ['c48f2a405a4c7dfc983d72928a0433c5aa3e5d95'],
    'M-32': ['31a95efbcfbeba8691dc7e0dc9cc59a5cf33e24c'],
    'M-33': ['f6af3ac357cd01ac9954b51cbd248ba86c71bd04'],
    'M-34': ['694844ff2d6f287a8b72ceb34801189577e43abe'],
    'M-35': ['1923bc929fba33f0e5adc6de52c1ebfb797bf187'],
    'M-36': ['9a8ac4654f72ca837219f61ee2887b405d50fd96'],
    'M-37': ['4948c7a59fde7cb77d000774479b7109d93c8307'],
    'M-38': ['2396e60763d3333a366d82e433c20285c7e39f74'],
    'M-39': ['5303ff2ed65dc01a37ae6a9bc5e2992ae87e95eb'],
    'M-40': ['9a418dced4c29fce78674eb688ba79e643212ce8'],
    'M-41': ['43289e3a9f5b6f2aa5d79a1d5081c568323c5c9b'],
}

# ---- the tests, and what each run must show --------------------------------------------------------------------------
PKG = 'com.zegoggles.smssync.'
C, N, A = PKG + 'service.BackupFailureCountTest', PKG + 'service.BackupFailureNotificationTest', PKG + 'FailureNoticeSwitchOffTest'
CASES = {
    C: {
        'underADay_nothingIsShown',
        'atExactlyADay_theNotificationIsShown',
        'afterMoreThanADay_theNotificationIsShown',
        'furtherFailures_doNotPostAgain',
        'afterASwipe_itDoesNotComeBack',
        'completeBackupInBetween_startsTheDayAnew',
        'afterACompleteBackup_aSecondDayOfFailuresIsShownAgain',
        'partlySuccessfulAttempt_doesNotStartTheDayAnew',
        'firstFailureDaysAfterTheLastCompleteBackup_showsNothing',
        'retryAfterADay_showsNothing',
        'firstFailureIsWrittenAtOnce_andASecondWorkerPostsFromIt',
        'timeInTheFuture_becomesTheCurrentTime',
        'timeInTheFuture_keepsTheNoteOfThePostedNotification',
        'incomingAndRegular_shareOneStretch',
        'failureAfterTheSwitchOff_isNotCounted_andTheCountStartsAtTheNextFailure',
        'newRefusal_counts',
        'knownRefusal_counts',
        'connectionError_counts',
        'refusedLogin_counts',
        'missingPermission_counts',
        'unexpectedException_counts',
        'cancelledAttempt_isNotCounted',
        'failureReturnedByACancelledAttempt_isNotCounted',
        'successReturnedByACancelledAttempt_endsNoStretch',
        'failureWhileAutoBackupIsOff_isNotCounted',
        'manualFailure_isNotCounted',
        'refusedManualBackup_isNotCounted',
        'broadcastFailure_isNotCounted',
        'failedSkip_isNotCounted',
        'completeManualBackup_endsTheStretch_andRemovesTheNotification',
        'completeRegularBackup_endsTheStretch_andRemovesTheNotification',
        'completeIncomingBackup_endsTheStretch_andRemovesTheNotification',
        'completeBroadcastBackup_endsTheStretch_andRemovesTheNotification',
        'skip_doesNotEndTheStretch',
        'runThatEndsBecauseAutoBackupIsOff_doesNotEndTheStretch',
        'reset_forgetsTheStretch_andLeavesTheNotification',
    },
    N: {
        'text_namesEachKindThatIsSwitchedOn_withItsTime',
        'text_saysNotKnown_forAKindWithoutATime',
        'text_leavesOutAKindThatIsSwitchedOff',
        'text_withNoKindSwitchedOn_saysOnlyWhatToDo',
        'refusedKind_keepsItsOlderTime',
        'kindTheLimitLeftOut_keepsItsOlderTime',
        'attemptThatWillBeRetried_datesNoKind',
        'completeBackup_datesEachKindItWentThrough_andResetForgetsTheTimes',
        'notification_holdsNothingOfTheServer_theMessages_orTheAccount',
        'lockedScreen_getsTheTitleAlone',
        'tap_opensTheMainScreen_andRemovesTheNotification',
        'notification_hasAnIdOfItsOwn_theAppsChannel_andIsNotOngoing',
        'notificationsSwitchedOff_nothingIsPosted_andTheStretchStaysOpen',
        'onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts',
        'blockedChannel_countsAsNotAllowed',
        'postThatThePlatformRefuses_staysInTheWorker_andTheStretchStaysOpen',
        'otherErrorWhilePosting_staysInTheWorker_andTheStretchStaysOpen',
        'atApi35_onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts',
    },
    A: {
        'settingsEvent_autoBackupOff_forgetsTheStretch_andRemovesTheNotification',
        'settingsEvent_autoBackupOn_keepsTheStretch',
    },
}
# for each run and class: the tests that must fail, each with the message of the asserting line that fails first and the
# value found there (None: the test ends with another exception, and the text is looked for in it); every other test passes
WANT = {
    'RED': {
        C: {
            'atExactlyADay_theNotificationIsShown':
                ('what is shown when a backup gives up exactly a day after the first failure', 'none'),
            'afterMoreThanADay_theNotificationIsShown':
                ('what is shown when a backup gives up 26 hours after the first failure', 'none'),
            'furtherFailures_doNotPostAgain':
                ('what is shown after a day of failures', 'none'),
            'afterASwipe_itDoesNotComeBack':
                ('what is shown after a day of failures', 'none'),
            'completeBackupInBetween_startsTheDayAnew':
                ('the stretch at T+25h, after a complete backup at T+20h', 'since=none told=false'),
            'afterACompleteBackup_aSecondDayOfFailuresIsShownAgain':
                ('what is shown after a day of failures', 'none'),
            'partlySuccessfulAttempt_doesNotStartTheDayAnew':
                ('what is shown at T+25h, after a partly successful attempt at T+20h', 'none'),
            'firstFailureIsWrittenAtOnce_andASecondWorkerPostsFromIt':
                ("writes of the first failure's time when the attempt has ended", 'commits=[] applies=0'),
            'timeInTheFuture_becomesTheCurrentTime':
                ('what is shown and stored when the clock was set back behind the first failure', 'shown=none since=none told=false'),
            'timeInTheFuture_keepsTheNoteOfThePostedNotification':
                ('what is shown after a day of failures', 'none'),
            'incomingAndRegular_shareOneStretch':
                ('what is shown when REGULAR gives up 25 hours after INCOMING failed', 'none'),
            'failureAfterTheSwitchOff_isNotCounted_andTheCountStartsAtTheNextFailure':
                ('what is shown and stored at the first failure after auto backup was switched on again', 'shown=none since=none told=false'),
            'newRefusal_counts':
                ('end and stretch of an INCOMING attempt with a new refusal', 'retry since=none told=false'),
            'knownRefusal_counts':
                ('end and stretch of an attempt with a known refusal', 'failure(message_refused) since=none told=false'),
            'connectionError_counts':
                ('end and stretch of an attempt with a connection error', 'retry since=none told=false'),
            'refusedLogin_counts':
                ('end and stretch of an attempt with a refused login', 'failure(auth_failed) since=none told=false'),
            'missingPermission_counts':
                ('end and stretch of an attempt with a missing permission', 'failure(missing_permission) since=none told=false'),
            'unexpectedException_counts':
                ('end and stretch of an attempt with an unexpected exception', 'failure(unchecked) since=none told=false'),
            'successReturnedByACancelledAttempt_endsNoStretch':
                ('what is shown after a day of failures', 'none'),
            'completeManualBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown after a day of failures', 'none'),
            'completeRegularBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown after a day of failures', 'none'),
            'completeIncomingBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown after a day of failures', 'none'),
            'completeBroadcastBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown after a day of failures', 'none'),
            'skip_doesNotEndTheStretch':
                ('what is shown after a day of failures', 'none'),
            'runThatEndsBecauseAutoBackupIsOff_doesNotEndTheStretch':
                ('what is shown after a day of failures', 'none'),
            'reset_forgetsTheStretch_andLeavesTheNotification':
                ('what is shown after a day of failures', 'none'),
        },
        N: {
            'text_namesEachKindThatIsSwitchedOn_withItsTime':
                ('title and text after a day of failures, with three kinds switched on', 'none'),
            'text_saysNotKnown_forAKindWithoutATime':
                ('title and text after a day of failures on a phone that never had a complete backup', 'none'),
            'text_leavesOutAKindThatIsSwitchedOff':
                ('title and text after a day of failures, the MMS switched off after their last backup', 'none'),
            'text_withNoKindSwitchedOn_saysOnlyWhatToDo':
                ('title and text after a day of failures with no kind switched on', 'none'),
            'refusedKind_keepsItsOlderTime':
                ('times of the kinds after a backup at T+2h whose SMS was refused', 'SMS=none MMS=none CALLLOG=none'),
            'kindTheLimitLeftOut_keepsItsOlderTime':
                ('times of the kinds after a complete backup at T+2h that queried the SMS only', 'SMS=none MMS=none CALLLOG=none'),
            'attemptThatWillBeRetried_datesNoKind':
                ('times of the kinds after an attempt at T+2h that will be retried', 'SMS=none MMS=none CALLLOG=none'),
            'completeBackup_datesEachKindItWentThrough_andResetForgetsTheTimes':
                ('times of the kinds after a complete backup at T', 'SMS=none MMS=none CALLLOG=none'),
            'notification_holdsNothingOfTheServer_theMessages_orTheAccount':
                ('what is shown after a day of failures', 'none'),
            'lockedScreen_getsTheTitleAlone':
                ('what is shown after a day of failures', 'none'),
            'tap_opensTheMainScreen_andRemovesTheNotification':
                ('what is shown after a day of failures', 'none'),
            'notification_hasAnIdOfItsOwn_theAppsChannel_andIsNotOngoing':
                ('what is shown after a day of failures', 'none'),
            'notificationsSwitchedOff_nothingIsPosted_andTheStretchStaysOpen':
                ("end, notification, stretch and warnings while the app's notifications are switched off", 'failure(message_refused) shown=none since=none told=false warnings=0'),
            'onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts':
                ('what is shown at T+27h, after the owner allowed notifications', 'none'),
            'blockedChannel_countsAsNotAllowed':
                ("end, notification, stretch and warnings while the app's channel is blocked", 'failure(message_refused) shown=none since=none told=false warnings=0'),
            'postThatThePlatformRefuses_staysInTheWorker_andTheStretchStaysOpen':
                ('end, stretch and warnings of an attempt whose notification the platform refused', 'failure(message_refused) since=none told=false warnings=0'),
            'otherErrorWhilePosting_staysInTheWorker_andTheStretchStaysOpen':
                ('end, stretch and warnings of an attempt whose notification could not be posted', 'failure(message_refused) since=none told=false warnings=0'),
            'atApi35_onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts':
                ('what is shown at T+27h at API 35, after the owner allowed notifications', 'none'),
        },
        A: {
            'settingsEvent_autoBackupOff_forgetsTheStretch_andRemovesTheNotification':
                ('notifications and stretch after the settings event with auto backup off', 'shown=1 since=1800000000000 told=true'),
        },
    },
    'RULE': {
        C: {},
        N: {
            'text_namesEachKindThatIsSwitchedOn_withItsTime':
                ('title and text after a day of failures, with three kinds switched on', 'Automatic backups are failing | null'),
            'text_saysNotKnown_forAKindWithoutATime':
                ('title and text after a day of failures on a phone that never had a complete backup', 'Automatic backups are failing | null'),
            'text_leavesOutAKindThatIsSwitchedOff':
                ('title and text after a day of failures, the MMS switched off after their last backup', 'Automatic backups are failing | null'),
            'text_withNoKindSwitchedOn_saysOnlyWhatToDo':
                ('title and text after a day of failures with no kind switched on', 'Automatic backups are failing | null'),
            'refusedKind_keepsItsOlderTime':
                ('times of the kinds after a backup at T+2h whose SMS was refused', 'SMS=none MMS=none CALLLOG=none'),
            'kindTheLimitLeftOut_keepsItsOlderTime':
                ('times of the kinds after a complete backup at T+2h that queried the SMS only', 'SMS=none MMS=none CALLLOG=none'),
            'attemptThatWillBeRetried_datesNoKind':
                ('times of the kinds after an attempt at T+2h that will be retried', 'SMS=none MMS=none CALLLOG=none'),
            'completeBackup_datesEachKindItWentThrough_andResetForgetsTheTimes':
                ('times of the kinds after a complete backup at T', 'SMS=none MMS=none CALLLOG=none'),
            'lockedScreen_getsTheTitleAlone':
                ('what a lock screen that hides private content is given', 'visibility=private in its place=none'),
            'tap_opensTheMainScreen_andRemovesTheNotification':
                ('what a tap on the notification opens', 'nothing'),
            'notification_hasAnIdOfItsOwn_theAppsChannel_andIsNotOngoing':
                ('id, channel and kind of the notification', 'ids=[3] channel=sms_backup_plus ongoing=false alertsOnce=false'),
            'notificationsSwitchedOff_nothingIsPosted_andTheStretchStaysOpen':
                ("end, notification, stretch and warnings while the app's notifications are switched off", 'failure(message_refused) shown=Automatic backups are failing @T+25h since=T+0h told=true warnings=0'),
            'onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts':
                ('what is shown at T+27h, after the owner allowed notifications', 'Automatic backups are failing @T+25h'),
            'blockedChannel_countsAsNotAllowed':
                ("end, notification, stretch and warnings while the app's channel is blocked", 'failure(message_refused) shown=Automatic backups are failing @T+25h since=T+0h told=true warnings=0'),
            'postThatThePlatformRefuses_staysInTheWorker_andTheStretchStaysOpen': (None, 'posting is refused in this test'),
            'otherErrorWhilePosting_staysInTheWorker_andTheStretchStaysOpen': (None, 'posting fails in this test'),
            'atApi35_onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts':
                ('what is shown at T+27h at API 35, after the owner allowed notifications', 'Automatic backups are failing @T+25h'),
        },
        A: {},
    },
    'FINAL': {
        C: {},
        N: {},
        A: {},
    },
    'M-1': {
        C: {
            'underADay_nothingIsShown':
                ('what is shown after failures of less than a day', 'Automatic backups are failing @T+2h'),
            'completeBackupInBetween_startsTheDayAnew':
                ('what is shown at T+25h, after a complete backup at T+20h', 'Automatic backups are failing @T+25h'),
            'firstFailureDaysAfterTheLastCompleteBackup_showsNothing':
                ('what is shown at the first failure, five days after the last complete backup', 'Automatic backups are failing @T+0h'),
            'firstFailureIsWrittenAtOnce_andASecondWorkerPostsFromIt':
                ('what is shown when a second worker gives up 25 hours later', 'Automatic backups are failing @T+0h'),
            'timeInTheFuture_becomesTheCurrentTime':
                ('what is shown and stored when the clock was set back behind the first failure', 'shown=Automatic backups are failing @T+0h since=T+0h told=true'),
            'failureAfterTheSwitchOff_isNotCounted_andTheCountStartsAtTheNextFailure':
                ('what is shown and stored at the first failure after auto backup was switched on again', 'shown=Automatic backups are failing @T+168h since=T+168h told=true'),
            'knownRefusal_counts':
                ('end and stretch of an attempt with a known refusal', 'failure(message_refused) since=T+0h told=true'),
            'refusedLogin_counts':
                ('end and stretch of an attempt with a refused login', 'failure(auth_failed) since=T+0h told=true'),
            'missingPermission_counts':
                ('end and stretch of an attempt with a missing permission', 'failure(missing_permission) since=T+0h told=true'),
            'unexpectedException_counts':
                ('end and stretch of an attempt with an unexpected exception', 'failure(unchecked) since=T+0h told=true'),
        },
        N: {},
        A: {},
    },
    'M-2': {
        C: {
            'atExactlyADay_theNotificationIsShown':
                ('what is shown when a backup gives up exactly a day after the first failure', 'none'),
        },
        N: {},
        A: {},
    },
    'M-3': {
        C: {
            'atExactlyADay_theNotificationIsShown':
                ('what is shown when a backup gives up exactly a day after the first failure', 'none'),
            'afterMoreThanADay_theNotificationIsShown':
                ('what is shown when a backup gives up 26 hours after the first failure', 'none'),
            'furtherFailures_doNotPostAgain':
                ('what is shown after a day of failures', 'none'),
            'afterASwipe_itDoesNotComeBack':
                ('what is shown after a day of failures', 'none'),
            'afterACompleteBackup_aSecondDayOfFailuresIsShownAgain':
                ('what is shown after a day of failures', 'none'),
            'partlySuccessfulAttempt_doesNotStartTheDayAnew':
                ('what is shown at T+25h, after a partly successful attempt at T+20h', 'none'),
            'firstFailureIsWrittenAtOnce_andASecondWorkerPostsFromIt':
                ('what is shown when a second worker gives up 25 hours later', 'none'),
            'timeInTheFuture_keepsTheNoteOfThePostedNotification':
                ('what is shown after a day of failures', 'none'),
            'incomingAndRegular_shareOneStretch':
                ('what is shown when REGULAR gives up 25 hours after INCOMING failed', 'none'),
            'successReturnedByACancelledAttempt_endsNoStretch':
                ('what is shown after a day of failures', 'none'),
            'completeManualBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown after a day of failures', 'none'),
            'completeRegularBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown after a day of failures', 'none'),
            'completeIncomingBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown after a day of failures', 'none'),
            'completeBroadcastBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown after a day of failures', 'none'),
            'skip_doesNotEndTheStretch':
                ('what is shown after a day of failures', 'none'),
            'runThatEndsBecauseAutoBackupIsOff_doesNotEndTheStretch':
                ('what is shown after a day of failures', 'none'),
            'reset_forgetsTheStretch_andLeavesTheNotification':
                ('what is shown after a day of failures', 'none'),
        },
        N: {
            'text_namesEachKindThatIsSwitchedOn_withItsTime':
                ('title and text after a day of failures, with three kinds switched on', 'none'),
            'text_saysNotKnown_forAKindWithoutATime':
                ('title and text after a day of failures on a phone that never had a complete backup', 'none'),
            'text_leavesOutAKindThatIsSwitchedOff':
                ('title and text after a day of failures, the MMS switched off after their last backup', 'none'),
            'text_withNoKindSwitchedOn_saysOnlyWhatToDo':
                ('title and text after a day of failures with no kind switched on', 'none'),
            'notification_holdsNothingOfTheServer_theMessages_orTheAccount':
                ('what is shown after a day of failures', 'none'),
            'lockedScreen_getsTheTitleAlone':
                ('what is shown after a day of failures', 'none'),
            'tap_opensTheMainScreen_andRemovesTheNotification':
                ('what is shown after a day of failures', 'none'),
            'notification_hasAnIdOfItsOwn_theAppsChannel_andIsNotOngoing':
                ('what is shown after a day of failures', 'none'),
            'notificationsSwitchedOff_nothingIsPosted_andTheStretchStaysOpen':
                ("end, notification, stretch and warnings while the app's notifications are switched off", 'failure(message_refused) shown=none since=T+25h told=false warnings=0'),
            'onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts':
                ('what is shown at T+27h, after the owner allowed notifications', 'none'),
            'blockedChannel_countsAsNotAllowed':
                ("end, notification, stretch and warnings while the app's channel is blocked", 'failure(message_refused) shown=none since=T+25h told=false warnings=0'),
            'postThatThePlatformRefuses_staysInTheWorker_andTheStretchStaysOpen':
                ('end, stretch and warnings of an attempt whose notification the platform refused', 'failure(message_refused) since=T+25h told=false warnings=0'),
            'otherErrorWhilePosting_staysInTheWorker_andTheStretchStaysOpen':
                ('end, stretch and warnings of an attempt whose notification could not be posted', 'failure(message_refused) since=T+25h told=false warnings=0'),
            'atApi35_onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts':
                ('what is shown at T+27h at API 35, after the owner allowed notifications', 'none'),
        },
        A: {},
    },
    'M-4': {
        C: {
            'partlySuccessfulAttempt_doesNotStartTheDayAnew':
                ('what is shown at T+25h, after a partly successful attempt at T+20h', 'none'),
        },
        N: {
            'text_namesEachKindThatIsSwitchedOn_withItsTime':
                ('title and text after a day of failures, with three kinds switched on', 'none'),
        },
        A: {},
    },
    'M-5': {
        C: {
            'completeBackupInBetween_startsTheDayAnew':
                ('the stretch at T+25h, after a complete backup at T+20h', 'since=T+20h told=false'),
            'firstFailureDaysAfterTheLastCompleteBackup_showsNothing':
                ('what is shown at the first failure, five days after the last complete backup', 'Automatic backups are failing @T+0h'),
        },
        N: {},
        A: {},
    },
    'M-6': {
        C: {
            'furtherFailures_doNotPostAgain':
                ('what is shown after further failures on the following days', 'Automatic backups are failing @T+50h'),
            'afterASwipe_itDoesNotComeBack':
                ('what is shown after the owner swiped it away and a backup gave up again', 'Automatic backups are failing @T+50h'),
            'timeInTheFuture_keepsTheNoteOfThePostedNotification':
                ('what is shown and stored a day after the clock was set back in a stretch that had its notification', 'shown=Automatic backups are failing @T+16h since=T-10h told=false'),
            'successReturnedByACancelledAttempt_endsNoStretch':
                ('what is shown and stored after a cancelled attempt that still returned a success', 'shown=Automatic backups are failing @T+25h since=T+0h told=false'),
            'skip_doesNotEndTheStretch':
                ('what is shown and stored after a Skip', 'shown=Automatic backups are failing @T+25h since=T+0h told=false'),
            'runThatEndsBecauseAutoBackupIsOff_doesNotEndTheStretch':
                ('what is shown and stored after an automatic run that ended because auto backup is off', 'shown=Automatic backups are failing @T+25h since=T+0h told=false'),
        },
        N: {},
        A: {},
    },
    'M-7': {
        C: {
            'afterACompleteBackup_aSecondDayOfFailuresIsShownAgain':
                ('what is shown after a second day of failures', 'none'),
            'completeManualBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete MANUAL backup', 'shown=none since=none told=true'),
            'completeRegularBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete REGULAR backup', 'shown=none since=none told=true'),
            'completeIncomingBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete INCOMING backup', 'shown=none since=none told=true'),
            'completeBroadcastBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete BROADCAST_INTENT backup', 'shown=none since=none told=true'),
        },
        N: {},
        A: {},
    },
    'M-8': {
        C: {
            'retryAfterADay_showsNothing':
                ('what is shown after an attempt that will be retried, 25 hours after the first failure', 'Automatic backups are failing @T+25h'),
        },
        N: {},
        A: {},
    },
    'M-9': {
        C: {
            'firstFailureIsWrittenAtOnce_andASecondWorkerPostsFromIt':
                ("writes of the first failure's time when the attempt has ended", 'commits=[] applies=1'),
        },
        N: {},
        A: {},
    },
    'M-10': {
        C: {
            'timeInTheFuture_becomesTheCurrentTime':
                ('what is shown and stored when the clock was set back behind the first failure', 'shown=none since=T+48h told=false'),
            'timeInTheFuture_keepsTheNoteOfThePostedNotification':
                ('what is shown and stored a day after the clock was set back in a stretch that had its notification', 'shown=Automatic backups are failing @T+25h since=T+0h told=true'),
        },
        N: {},
        A: {},
    },
    'M-11': {
        C: {
            'connectionError_counts':
                ('end and stretch of an attempt with a connection error', 'retry since=none told=false'),
            'refusedLogin_counts':
                ('end and stretch of an attempt with a refused login', 'failure(auth_failed) since=none told=false'),
            'missingPermission_counts':
                ('end and stretch of an attempt with a missing permission', 'failure(missing_permission) since=none told=false'),
            'unexpectedException_counts':
                ('end and stretch of an attempt with an unexpected exception', 'failure(unchecked) since=none told=false'),
        },
        N: {
            'text_withNoKindSwitchedOn_saysOnlyWhatToDo':
                ('title and text after a day of failures with no kind switched on', 'none'),
        },
        A: {},
    },
    'M-12': {
        C: {
            'unexpectedException_counts':
                ('end and stretch of an attempt with an unexpected exception', 'failure(unchecked) since=none told=false'),
        },
        N: {},
        A: {},
    },
    'M-13': {
        C: {
            'manualFailure_isNotCounted':
                ('end and stretch of a MANUAL attempt that gave up on a connection error', 'failure(backoff_cap_exceeded) since=T+0h told=false'),
            'refusedManualBackup_isNotCounted':
                ('end and stretch of a refused MANUAL attempt', 'failure(message_refused) since=T+0h told=false'),
        },
        N: {},
        A: {},
    },
    'M-14': {
        C: {
            'failureReturnedByACancelledAttempt_isNotCounted':
                ('end and stretch of a cancelled attempt that still returned a failure', 'failure(auth_failed) since=T+0h told=false'),
            'successReturnedByACancelledAttempt_endsNoStretch':
                ('what is shown and stored after a cancelled attempt that still returned a success', 'shown=none since=none told=false'),
        },
        N: {},
        A: {},
    },
    'M-15': {
        C: {
            'completeManualBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete MANUAL backup', 'shown=Automatic backups are failing @T+25h since=none told=false'),
            'completeRegularBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete REGULAR backup', 'shown=Automatic backups are failing @T+25h since=none told=false'),
            'completeIncomingBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete INCOMING backup', 'shown=Automatic backups are failing @T+25h since=none told=false'),
            'completeBroadcastBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete BROADCAST_INTENT backup', 'shown=Automatic backups are failing @T+25h since=none told=false'),
        },
        N: {},
        A: {},
    },
    'M-16': {
        C: {
            'skip_doesNotEndTheStretch':
                ('what is shown and stored after a Skip', 'shown=none since=none told=false'),
            'runThatEndsBecauseAutoBackupIsOff_doesNotEndTheStretch':
                ('what is shown and stored after an automatic run that ended because auto backup is off', 'shown=none since=none told=false'),
        },
        N: {},
        A: {},
    },
    'M-17': {
        C: {},
        N: {},
        A: {
            'settingsEvent_autoBackupOff_forgetsTheStretch_andRemovesTheNotification':
                ('notifications and stretch after the settings event with auto backup off', 'shown=1 since=1800000000000 told=true'),
        },
    },
    'M-18': {
        C: {},
        N: {
            'text_namesEachKindThatIsSwitchedOn_withItsTime':
                ('title and text after a day of failures, with three kinds switched on', 'Automatic backups are failing | Last complete backup: SMS <T+25h>, MMS <T+25h>, Call log <T+25h>. Open the app and tap Backup to try it.'),
            'text_saysNotKnown_forAKindWithoutATime':
                ('title and text after a day of failures on a phone that never had a complete backup', 'Automatic backups are failing | Last complete backup: SMS <T+25h>. Open the app and tap Backup to try it.'),
            'text_leavesOutAKindThatIsSwitchedOff':
                ('title and text after a day of failures, the MMS switched off after their last backup', 'Automatic backups are failing | Last complete backup: SMS <T+25h>. Open the app and tap Backup to try it.'),
            'refusedKind_keepsItsOlderTime':
                ('times of the kinds after a backup at T+2h whose SMS was refused', 'SMS=T+2h MMS=T+2h CALLLOG=T+2h'),
        },
        A: {},
    },
    'M-19': {
        C: {},
        N: {
            'lockedScreen_getsTheTitleAlone':
                ('what a lock screen that hides private content is given', 'visibility=private in its place=Automatic backups are failing | Last complete backup: SMS not known. Open the app and tap Backup to try it.'),
        },
        A: {},
    },
    'M-20': {
        C: {},
        N: {
            'notificationsSwitchedOff_nothingIsPosted_andTheStretchStaysOpen':
                ("end, notification, stretch and warnings while the app's notifications are switched off", 'failure(message_refused) shown=none since=T+0h told=true warnings=1'),
            'onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts':
                ('what is shown at T+27h, after the owner allowed notifications', 'none'),
            'blockedChannel_countsAsNotAllowed':
                ("end, notification, stretch and warnings while the app's channel is blocked", 'failure(message_refused) shown=none since=T+0h told=true warnings=1'),
            'atApi35_onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts':
                ('what is shown at T+27h at API 35, after the owner allowed notifications', 'none'),
        },
        A: {},
    },
    'M-21': {
        C: {},
        N: {
            'otherErrorWhilePosting_staysInTheWorker_andTheStretchStaysOpen': (None, 'posting fails in this test'),
        },
        A: {},
    },
    'M-22': {
        C: {
            'broadcastFailure_isNotCounted':
                ('end and stretch of a BROADCAST_INTENT attempt that gave up', 'failure(message_refused) since=T+0h told=false'),
        },
        N: {},
        A: {},
    },
    'M-23': {
        C: {
            'incomingAndRegular_shareOneStretch':
                ('what is shown when REGULAR gives up 25 hours after INCOMING failed', 'none'),
            'newRefusal_counts':
                ('end and stretch of an INCOMING attempt with a new refusal', 'retry since=none told=false'),
        },
        N: {},
        A: {},
    },
    'M-24': {
        C: {
            'reset_forgetsTheStretch_andLeavesTheNotification':
                ('what is shown and stored after clearLastSyncData()', 'shown=Automatic backups are failing @T+25h since=T+0h told=true'),
        },
        N: {
            'completeBackup_datesEachKindItWentThrough_andResetForgetsTheTimes':
                ('times of the kinds after clearLastSyncData()', 'SMS=T+0h MMS=T+0h CALLLOG=none'),
        },
        A: {},
    },
    'M-25': {
        C: {},
        N: {
            'text_saysNotKnown_forAKindWithoutATime':
                ('title and text after a day of failures on a phone that never had a complete backup', 'Automatic backups are failing | Last complete backup: SMS not known, MMS not known, Call log not known. Open the app and tap Backup to try it.'),
            'text_leavesOutAKindThatIsSwitchedOff':
                ('title and text after a day of failures, the MMS switched off after their last backup', 'Automatic backups are failing | Last complete backup: SMS <T-2h>, MMS <T-2h>, Call log not known. Open the app and tap Backup to try it.'),
            'text_withNoKindSwitchedOn_saysOnlyWhatToDo':
                ('title and text after a day of failures with no kind switched on', 'Automatic backups are failing | Last complete backup: SMS not known, MMS not known, Call log not known. Open the app and tap Backup to try it.'),
        },
        A: {},
    },
    'M-26': {
        C: {},
        N: {
            'notification_hasAnIdOfItsOwn_theAppsChannel_andIsNotOngoing':
                ('id, channel and kind of the notification', 'ids=[1] channel=sms_backup_plus ongoing=false alertsOnce=true'),
        },
        A: {},
    },
    'M-27': {
        C: {},
        N: {
            'tap_opensTheMainScreen_andRemovesTheNotification':
                ('whether a tap removes the notification', 'false'),
        },
        A: {},
    },
    'M-28': {
        C: {
            'failureAfterTheSwitchOff_isNotCounted_andTheCountStartsAtTheNextFailure':
                ('what is shown and stored at the first failure after auto backup was switched on again', 'shown=Automatic backups are failing @T+168h since=T+0h told=true'),
            'failureWhileAutoBackupIsOff_isNotCounted':
                ('end and stretch of an automatic attempt that failed while auto backup was off', 'retry since=T+0h told=false'),
        },
        N: {},
        A: {},
    },
    'M-29': {
        C: {
            'completeBackupInBetween_startsTheDayAnew':
                ('what is shown at T+25h, after a complete backup at T+20h', 'Automatic backups are failing @T+25h'),
            'completeManualBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete MANUAL backup', 'shown=none since=T+0h told=false'),
            'completeRegularBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete REGULAR backup', 'shown=none since=T+0h told=false'),
            'completeIncomingBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete INCOMING backup', 'shown=none since=T+0h told=false'),
            'completeBroadcastBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete BROADCAST_INTENT backup', 'shown=none since=T+0h told=false'),
        },
        N: {},
        A: {},
    },
    'M-30': {
        C: {
            'failedSkip_isNotCounted':
                ('end and stretch of a Skip that failed', 'failure(missing_permission) since=T+0h told=false'),
        },
        N: {},
        A: {},
    },
    'M-31': {
        C: {},
        N: {
            'text_namesEachKindThatIsSwitchedOn_withItsTime':
                ('title and text after a day of failures, with three kinds switched on', 'Automatic backups are failing | Last complete backup: SMS <T+25h>, MMS <T+25h>, Call log <T+25h>. Open the app and tap Backup to try it.'),
            'text_saysNotKnown_forAKindWithoutATime':
                ('title and text after a day of failures on a phone that never had a complete backup', 'Automatic backups are failing | Last complete backup: SMS <T+25h>. Open the app and tap Backup to try it.'),
            'text_leavesOutAKindThatIsSwitchedOff':
                ('title and text after a day of failures, the MMS switched off after their last backup', 'Automatic backups are failing | Last complete backup: SMS <T+25h>. Open the app and tap Backup to try it.'),
            'refusedKind_keepsItsOlderTime':
                ('times of the kinds after a backup at T+2h whose SMS was refused', 'SMS=T+2h MMS=T+2h CALLLOG=T+2h'),
            'kindTheLimitLeftOut_keepsItsOlderTime':
                ('times of the kinds after a complete backup at T+2h that queried the SMS only', 'SMS=T+2h MMS=T+2h CALLLOG=T+2h'),
        },
        A: {},
    },
    'M-32': {
        C: {},
        N: {
            'text_withNoKindSwitchedOn_saysOnlyWhatToDo':
                ('title and text after a day of failures with no kind switched on', 'Automatic backups are failing | Last complete backup: . Open the app and tap Backup to try it.'),
        },
        A: {},
    },
    'M-33': {
        C: {},
        N: {
            'blockedChannel_countsAsNotAllowed':
                ("end, notification, stretch and warnings while the app's channel is blocked", 'failure(message_refused) shown=Automatic backups are failing @T+25h since=T+0h told=true warnings=0'),
        },
        A: {},
    },
    'M-34': {
        C: {
            'cancelledAttempt_isNotCounted':
                ('end and stretch of an attempt that was cancelled', 'cancelled since=T+0h told=false'),
        },
        N: {},
        A: {},
    },
    'M-35': {
        C: {
            'completeManualBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete MANUAL backup', 'shown=Automatic backups are failing @T+25h since=T+0h told=true'),
            'completeBroadcastBackup_endsTheStretch_andRemovesTheNotification':
                ('what is shown and stored after a complete BROADCAST_INTENT backup', 'shown=Automatic backups are failing @T+25h since=T+0h told=true'),
        },
        N: {},
        A: {},
    },
    'M-36': {
        C: {},
        N: {},
        A: {
            'settingsEvent_autoBackupOn_keepsTheStretch':
                ('notifications and stretch after the settings event with auto backup on', 'shown=0 since=-1 told=false'),
        },
    },
    'M-37': {
        C: {},
        N: {
            'attemptThatWillBeRetried_datesNoKind':
                ('times of the kinds after an attempt at T+2h that will be retried', 'SMS=T+0h MMS=T+2h CALLLOG=T+2h'),
        },
        A: {},
    },
    'M-38': {
        C: {},
        N: {
            'text_namesEachKindThatIsSwitchedOn_withItsTime':
                ('title and text after a day of failures, with three kinds switched on', 'Automatic backups are failing | Last complete backup: SMS <T-2h>, MMS <T+25h>, Call log <T+25h>. SMS Open the app and tap Backup to try it.'),
            'text_saysNotKnown_forAKindWithoutATime':
                ('title and text after a day of failures on a phone that never had a complete backup', 'Automatic backups are failing | Last complete backup: SMS not known. SMS Open the app and tap Backup to try it.'),
            'text_leavesOutAKindThatIsSwitchedOff':
                ('title and text after a day of failures, the MMS switched off after their last backup', 'Automatic backups are failing | Last complete backup: SMS <T-2h>. SMS Open the app and tap Backup to try it.'),
            'notification_holdsNothingOfTheServer_theMessages_orTheAccount':
                ('pieces of the server, the folder, the account or a message in the notification', '[u089-folder]'),
        },
        A: {},
    },
    'M-39': {
        C: {},
        N: {
            'tap_opensTheMainScreen_andRemovesTheNotification':
                ('what a tap on the notification opens', 'activity=com.zegoggles.smssync.activity.MainActivity immutable=false action=null extras=null'),
        },
        A: {},
    },
    'M-40': {
        C: {},
        N: {
            'postThatThePlatformRefuses_staysInTheWorker_andTheStretchStaysOpen':
                ('end, stretch and warnings of an attempt whose notification the platform refused', 'failure(message_refused) since=T+0h told=false warnings=0'),
        },
        A: {},
    },
    'M-41': {
        C: {},
        N: {
            'notification_hasAnIdOfItsOwn_theAppsChannel_andIsNotOngoing':
                ('id, channel and kind of the notification', 'ids=[3] channel=sms_backup_plus ongoing=false alertsOnce=false'),
        },
        A: {},
    },
}

# may-fail sets: run -> {class: {test: reason}}. None of this story's runs has one: no fault here meets a second thread,
# a socket or a shared fixture (section 6). The judge keeps the form for a run that an amendment gives one.
MAY = {}
# the files whose missed lines 'cover' lists: (package in the report, source file)
SVC, PREFS, ROOT = 'com/zegoggles/smssync/service', 'com/zegoggles/smssync/preferences', 'com/zegoggles/smssync'
COVERED = [(SVC, BW), (SVC, NOTICE), (PREFS, DTP), (ROOT, APP)]
EXPECTED_MISSED = set()   # no line of the four files is known to be covered or not by timing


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
        print('ok ' if found == want else 'BAD', found, path if path.startswith('app/') else os.path.basename(path))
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


def same(shown, value):
    """Truth shortens two long strings where they are equal and writes an ellipsis there (it keeps 20 characters
    around the difference, and only shortens when that hides 60 or more). What is shown must then be the planned
    value's end, its beginning, or a piece of it."""
    lead, tail = shown.startswith('\u2026'), shown.endswith('\u2026')
    core = shown[1 if lead else 0:len(shown) - (1 if tail else 0)]
    if lead and tail:
        return core in value
    if lead:
        return value.endswith(core)
    return value.startswith(core) if tail else shown == value


def judge(run, results, log):
    """A test of the run's set must fail at the asserting line with the set's message, and with the value the set names;
    a test of its may-fail set (MAY) may fail or pass; every other test must pass. The value is looked for behind
    Truth's "but was", whatever blanks stand around the colon (see same()); where the set gives no message (the test
    ends with an exception of another kind), the value is looked for in the whole text."""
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
            if name in may:
                good = case.find('skipped') is None
                open_failed += fault is not None
                print('may' if good else 'BAD', 'passed' if fault is None else 'failed', case.get('time') + ' s', name, '| not determined under this fault:', may[name])
            elif name not in want:
                good = fault is None and case.find('skipped') is None
                print('ok ' if good else 'BAD', 'passed' if fault is None else 'failed', case.get('time') + ' s', name)
            else:
                message, value = want[name]
                was = re.search(r'^\s*but was\s*: ?(.*)$', text, re.M)
                if message is None:
                    good = fault is not None and value in text
                else:
                    good = fault is not None and message in text and was is not None and same(was.group(1).rstrip(), value)
                print('ok ' if good else 'BAD', 'passed' if fault is None else 'failed', case.get('time') + ' s', name)
                if not good and fault is not None:
                    print(f'      planned: {message} | {value}')
            bad += not good
            if fault is not None:
                print('      ' + '\n      '.join(text.strip().splitlines()[:6]))
        known = CASES[cls]
        if seen != known or not (set(want) | set(may)) <= seen:
            bad += 1
            print(f'BAD cases of {cls}: {len(seen)} seen;', sorted(seen ^ known))
        cases, expected, open_cases = cases + len(seen), expected + len(want), open_cases + len(may)
        print(f"class {cls.split('.')[-1]} time {suite.get('time')} s")
    end = [x for x in read(log).decode('utf-8', 'replace').splitlines() if x.startswith('exit=')]
    others = failed(results, set(WANT[run]))
    if not bad and end == ['exit=1'] and expected + open_failed == 0 and only_known(others):
        # a whole-suite run in which this run's classes are as planned and the one failed test is the known one
        print(f'RESULT run={run} cases={cases} expected-failures={expected} NOT CONCLUSIVE: only the known timing fault failed (row D4)')
        sys.exit(2)
    if len(end) != 1 or (end[0] == 'exit=0') != (expected + open_failed == 0):
        bad += 1
        print('BAD Gradle ended with', end or 'no exit line', '| failed outside this run\'s classes:', [f'{c}.{n}' for c, n, _ in others][:5])
    open_text = f' may-fail={open_cases} of-them-failed={open_failed}' if run in MAY else ''
    print(f'RESULT run={run} cases={cases} expected-failures={expected}{open_text}', 'matches' if not bad else 'DOES NOT MATCH')
    sys.exit(1 if bad else 0)


def failed(results, without=frozenset()):
    """Every failed test of the result files, but for the classes of [without]: (class, test, the failure's text)."""
    return [(c.get('classname'), c.get('name'), (f.get('message') or '') + (f.text or ''))
            for p in sorted(glob.glob(os.path.join(results, 'TEST-*.xml')))
            for c in ET.parse(p).getroot().iter('testcase') if c.get('classname') not in without
            for f in list(c.findall('failure')) + list(c.findall('error'))]


def only_known(tests):
    """True when the one failed test is the one with the known timing fault (BUG-039, item 11), with its text."""
    return (len(tests) == 1 and tests[0][0].endswith('AuthPreferencesTest')
            and tests[0][1] == 'u035_oauth2User_notLoggedOut_tokensAvailableAfterMigration'
            and 'oauth2-access' in tests[0][2] and 'null' in tests[0][2])


def known(results):
    """For a whole-suite run that no set is held against (I0): how many tests failed, and whether it is only the known one."""
    tests = failed(results)
    print('failed tests:', len(tests), '| only the known timing fault: row D4' if only_known(tests) else '')
    for c, n, _ in tests[:10]:
        print(f'  {c}.{n}')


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
        if not source or not os.path.exists(path):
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
    end = BLOBS['final']
    if cmd == 'judge':
        judge(sys.argv[2], sys.argv[3], sys.argv[4])
    elif cmd == 'totals':
        totals(sys.argv[2])
    elif cmd == 'known':
        known(sys.argv[2])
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
        from_plan(sys.argv[2], [BENCH, COUNT_TEST, NOTIFICATION_TEST, APP_TEST])
        must(BLOBS['tests'])
    elif cmd == 'stub':
        must(BLOBS['tests'])
        from_plan(sys.argv[2], [NOTICE])
        swap(N_EDITS)
        must(BLOBS['stub'])
    elif cmd == 'rule':
        must(BLOBS['stub'])
        swap(R_EDITS)
        must(BLOBS['rule'])
    elif cmd == 'notification':
        must(BLOBS['rule'])
        swap(T_EDITS)
        must(BLOBS['final'])
    else:
        mains = [path for path in end if path.startswith('app/src/main/java/')]
        copies = {path: os.path.join(sys.argv[2], 'end-' + os.path.basename(path)) for path in mains}
        saved = {copies[path]: end[path] for path in copies}
        if cmd == 'pristine':
            must(end)
            for path, copy in copies.items():
                write(copy, read(path))
            must(saved)
        elif cmd == 'inject':
            must(end)
            must(saved)
            faults = INJ[sys.argv[3]]
            swap(faults)
            changed = sorted({path for path, _, _ in faults})
            must({**end, **dict(zip(changed, INJECTED[sys.argv[3]]))})
            print('APPLIED', sys.argv[3])
        elif cmd == 'restore':
            must(saved)
            for path, copy in copies.items():
                if read(path) != read(copy):
                    write(path, read(copy))
            must(end)
            print('RESTORED')
        else:
            sys.exit('unknown command')


main()
```

## 6. Tests

**56 new tests in three classes; no existing test is edited.** Every attempt in them is the real `BackupWorker.doWork()`, built as WorkManager builds it (its type as a tag, its attempt number), over story U-070's provider doubles and story U-088's transport double `RefusingTestTransport`. The time is `worker.now`, set for each attempt: **no test waits.** Each asserting line is `assertWithMessage(…).that(<one text>).isEqualTo(<one text>)` with a message of its own; a text holds, in words, what is shown and what is stored (`shown=… since=T+25h told=true`), so that a failure names what was found.

**A failure** is, unless a test says otherwise, an attempt whose one SMS the server refuses: at attempt 1 it asks for a retry, at attempt 4 it gives up (`failure(message_refused)`), whatever story U-088's marks say. The bench switches only SMS on, so such an attempt has gone through no kind and stores no time. **A complete backup** is a `REGULAR` attempt that the server takes; the bench then adds a new SMS, so that a later attempt has one to fail on. **The day:** `aDayOfFailures()` fails at T and gives up at T+25 h; only C2 gives up at exactly 24 h, so that the fault "25 hours" meets one test.

**Labels.** *Red* = fails on the version that does nothing (`stub`: the store, the clock and a class whose functions are empty), at the line and with the value the tool names. *Guard* = passes there. **Derived** by the model of section 13, and for each test by reading; **run outside Gradle by the depth check** (Amendment A2; section 13): the 45 fail at the line and with the value the tool holds, the 11 pass.

| Id | Test | Criterion | What it shows | Label | At `stub` | Fails under |
|----|------|-----------|---------------|-------|-----------|-------------|
| C1 | `underADay_nothingIsShown` | AC-1 (a) | failures of less than a day post nothing | guard | — | M-1 |
| C2 | `atExactlyADay_theNotificationIsShown` | AC-1 (b) | posted at exactly 24 h | red | line 1: `none` | M-2, M-3 |
| C3 | `afterMoreThanADay_theNotificationIsShown` | AC-1 (b) | posted at 26 h | red | line 1: `none` | M-3 |
| C4 | `furtherFailures_doNotPostAgain` | AC-1 (c) | not posted again | red | line 1: `none` | M-3, M-6 |
| C5 | `afterASwipe_itDoesNotComeBack` | AC-1 (c) | not again after a swipe | red | line 1: `none` | M-3, M-6 |
| C6 | `completeBackupInBetween_startsTheDayAnew` | AC-1 (d) | a complete backup ends the stretch; the next failure begins one | red | line 2: `since=none told=false` | M-1, M-5, M-29 |
| C7 | `afterACompleteBackup_aSecondDayOfFailuresIsShownAgain` | AC-1 (e) | a second stretch is posted | red | line 1: `none` | M-3, M-7 |
| C8 | `partlySuccessfulAttempt_doesNotStartTheDayAnew` | AC-1 (f) | an attempt with a refusal ends no stretch | red | line 1: `none` | M-3, M-4 |
| C9 | `firstFailureDaysAfterTheLastCompleteBackup_showsNothing` | AC-1 (g) | not counted from the last complete backup | guard | — | M-1, M-5 |
| C10 | `retryAfterADay_showsNothing` | AC-1 (h) | a retry posts nothing | guard | — | M-8 |
| C11 | `firstFailureIsWrittenAtOnce_andASecondWorkerPostsFromIt` | AC-1 (i) | one commit, no apply; a second worker posts | red | line 1: `commits=[] applies=0` | M-1, M-3, M-9 |
| C12 | `timeInTheFuture_becomesTheCurrentTime` | AC-1 (j) | a time in the future becomes now | red | line 1: `shown=none since=none told=false` | M-1, M-10 |
| C13 | `timeInTheFuture_keepsTheNoteOfThePostedNotification` | AC-1 (j) | the note stays | red | line 1: `none` | M-3, M-6, M-10 |
| C14 | `incomingAndRegular_shareOneStretch` | AC-1 (k) | one stretch for both types | red | line 1: `none` | M-3, M-23 |
| C15 | `failureAfterTheSwitchOff_isNotCounted_andTheCountStartsAtTheNextFailure` | AC-1 (l) | the switch-off, then a failure, then on again | red | line 1: `shown=none since=none told=false` | M-1, M-28 |
| C16 | `newRefusal_counts` | AC-2 (a) | a new refusal, of an INCOMING backup | red | line 1: `retry since=none told=false` | M-23 |
| C17 | `knownRefusal_counts` | AC-2 (a) | a known refusal | red | line 1: `failure(message_refused) since=none told=false` | M-1 |
| C18 | `connectionError_counts` | AC-2 (a) | a connection error | red | line 1: `retry since=none told=false` | M-11 |
| C19 | `refusedLogin_counts` | AC-2 (a) | a refused login | red | line 1: `failure(auth_failed) since=none told=false` | M-1, M-11 |
| C20 | `missingPermission_counts` | AC-2 (a) | a missing permission | red | line 1: `failure(missing_permission) since=none told=false` | M-1, M-11 |
| C21 | `unexpectedException_counts` | AC-2 (a), IC-1 | the broad catch's failure | red | line 1: `failure(unchecked) since=none told=false` | M-1, M-11, M-12 |
| C22 | `cancelledAttempt_isNotCounted` | AC-2 (b), IC-1 | a thrown cancellation | guard | — | M-34 |
| C23 | `failureReturnedByACancelledAttempt_isNotCounted` | AC-2 (b) | a failure returned by a cancelled run | guard | — | M-14 |
| C24 | `successReturnedByACancelledAttempt_endsNoStretch` | AC-3 (a) by ruling 231 (2) | a success returned by a cancelled run ends no stretch | red | line 1: `none` | M-3, M-6, M-14 |
| C25 | `failureWhileAutoBackupIsOff_isNotCounted` | AC-2 (b) | auto backup off when the attempt ends | guard | — | M-28 |
| C26 | `manualFailure_isNotCounted` | AC-2 (b) | a MANUAL failure | guard | — | M-13 |
| C27 | `refusedManualBackup_isNotCounted` | AC-2 (b) | a refused MANUAL backup | guard | — | M-13 |
| C28 | `broadcastFailure_isNotCounted` | AC-2 (b), WA-4 | a BROADCAST_INTENT failure | guard | — | M-22 |
| C29 | `failedSkip_isNotCounted` | AC-2 (b) | a failed Skip | guard | — | M-30 |
| C30 | `completeManualBackup_endsTheStretch_andRemovesTheNotification` | AC-3 (a), WA-5 | complete, MANUAL | red | line 1: `none` | M-3, M-7, M-15, M-29, M-35 |
| C31 | `completeRegularBackup_endsTheStretch_andRemovesTheNotification` | AC-3 (a) | complete, REGULAR | red | line 1: `none` | M-3, M-7, M-15, M-29 |
| C32 | `completeIncomingBackup_endsTheStretch_andRemovesTheNotification` | AC-3 (a) | complete, INCOMING | red | line 1: `none` | M-3, M-7, M-15, M-29 |
| C33 | `completeBroadcastBackup_endsTheStretch_andRemovesTheNotification` | AC-3 (a), WA-4 | complete, BROADCAST_INTENT | red | line 1: `none` | M-3, M-7, M-15, M-29, M-35 |
| C34 | `skip_doesNotEndTheStretch` | AC-3 (b) | a Skip | red | line 1: `none` | M-3, M-6, M-16 |
| C35 | `runThatEndsBecauseAutoBackupIsOff_doesNotEndTheStretch` | AC-3 (b), AC-2 (b) | a run that ends because auto backup is off | red | line 1: `none` | M-3, M-6, M-16 |
| C36 | `reset_forgetsTheStretch_andLeavesTheNotification` | AC-3 (d) | Reset; the notification stays | red | line 1: `none` | M-3, M-24 |
| N1 | `text_namesEachKindThatIsSwitchedOn_withItsTime` | AC-4 (a), (b) | three kinds with their times | red | line 1: `none` | M-3, M-4, M-18, M-31, M-38 |
| N2 | `text_saysNotKnown_forAKindWithoutATime` | AC-4 (a) | "not known" | red | line 1: `none` | M-3, M-18, M-25, M-31, M-38 |
| N3 | `text_leavesOutAKindThatIsSwitchedOff` | AC-4 (a) | a kind that is off is not named | red | line 1: `none` | M-3, M-18, M-25, M-31, M-38 |
| N4 | `text_withNoKindSwitchedOn_saysOnlyWhatToDo` | AC-4 (a) | no kind: the last sentence alone | red | line 1: `none` | M-3, M-11, M-25, M-32 |
| N5 | `refusedKind_keepsItsOlderTime` | AC-4 (b) | a refused kind is not dated | red | line 1: `SMS=none MMS=none CALLLOG=none` | M-18, M-31 |
| N6 | `kindTheLimitLeftOut_keepsItsOlderTime` | AC-4 (b) | a kind that was not queried is not dated | red | line 1: `SMS=none MMS=none CALLLOG=none` | M-31 |
| N7 | `attemptThatWillBeRetried_datesNoKind` | AC-4 (b) | a retry dates nothing | red | line 1: `SMS=none MMS=none CALLLOG=none` | M-37 |
| N8 | `completeBackup_datesEachKindItWentThrough_andResetForgetsTheTimes` | AC-4 (b), AC-3 (d) | a complete backup dates; Reset forgets | red | line 1: `SMS=none MMS=none CALLLOG=none` | M-24 |
| N9 | `notification_holdsNothingOfTheServer_theMessages_orTheAccount` | AC-4 (c) | nothing of the server, folder, account, message | red | line 1: `none` | M-3, M-38 |
| N10 | `lockedScreen_getsTheTitleAlone` | AC-5 (a) | private, with the title alone | red | line 1: `none` | M-3, M-19 |
| N11 | `tap_opensTheMainScreen_andRemovesTheNotification` | AC-5 (b) | the intent; auto-cancel | red | line 1: `none` | M-3, M-27, M-39 |
| N12 | `notification_hasAnIdOfItsOwn_theAppsChannel_andIsNotOngoing` | AC-5 (c) | id 3, the channel, not ongoing; "alert once" (Amendment A1) | red | line 1: `none` | M-3, M-26, M-41 |
| N13 | `notificationsSwitchedOff_nothingIsPosted_andTheStretchStaysOpen` | AC-6 | notifications off | red | line 1: `failure(message_refused) shown=none since=none told=false warnings=0` | M-3, M-20 |
| N14 | `onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts` | AC-6 | allowed again: posted | red | line 1: `none` | M-3, M-20 |
| N15 | `blockedChannel_countsAsNotAllowed` | AC-6 | the channel is blocked | red | line 1: `failure(message_refused) shown=none since=none told=false warnings=0` | M-3, M-20, M-33 |
| N16 | `postThatThePlatformRefuses_staysInTheWorker_andTheStretchStaysOpen` | AC-6 | the post throws a SecurityException | red | line 1: `failure(message_refused) since=none told=false warnings=0` | M-3, M-40 |
| N17 | `otherErrorWhilePosting_staysInTheWorker_andTheStretchStaysOpen` | AC-6 | the post throws another exception | red | line 1: `failure(message_refused) since=none told=false warnings=0` | M-3, M-21 |
| N18 | `atApi35_onceNotificationsAreAllowed_theNextAttemptThatGivesUpPosts` | AC-6, P-3 | the same at API 35 | red | line 1: `none` | M-3, M-20 |
| A1 | `settingsEvent_autoBackupOff_forgetsTheStretch_andRemovesTheNotification` | AC-3 (c) | the settings event with auto backup off | red | line 1: `shown=1 since=1800000000000 told=true` | M-17 |
| A2 | `settingsEvent_autoBackupOn_keepsTheStretch` | AC-3 (c) | the settings event with auto backup on | guard | — | M-36 |

**Red: 45. Guards: 11** (C1, C9, C10, C22, C23, C25 to C29, A2). **After the rule alone (state `rule`) 17 tests of N still fail** and all of C and A pass; N9 passes there too (the plain notification says nothing forbidden). N12 fails there at its own line since Amendment A1: the plain notification has the id and the channel and is not set to alert once.

### What a failing test proves, and which lines are proven

A test stops at its first failing line (QA's finding on story U-088). **So each case of the story that must be proven has a test of its own, and a test has a second asserting line only where the first is the same line in several tests** (the day of failures) **or where two lines belong to one sequence.** The 55 asserting lines (32 in C, 20 in N, 2 in A, and the one of the bench's `aDayOfFailures`), each with the runs in which it is the first line to fail (**derived**; the depth check's runs of the red state, of the state after the rule and of the 41 injections, outside Gradle, matched the tool, which holds these lines):

| Test | Asserting line (its message) | First failing line in |
|------|------------------------------|-----------------------|
| C1 | what is shown after failures of less than a day | M-1 |
| C2 | what is shown when a backup gives up exactly a day after the first failure | the red run, M-2, M-3 |
| C3 | what is shown when a backup gives up 26 hours after the first failure | the red run, M-3 |
| C4 | what is shown after further failures on the following days | M-6 |
| C5 | what is shown after the owner swiped it away and a backup gave up again | M-6 |
| C6 | what is shown at T+25h, after a complete backup at T+20h | M-1, M-29 |
| C6 | the stretch at T+25h, after a complete backup at T+20h | the red run, M-5 |
| C7 | what is shown after a second day of failures | M-7 |
| C8 | what is shown at T+25h, after a partly successful attempt at T+20h | the red run, M-3, M-4 |
| C9 | what is shown at the first failure, five days after the last complete backup | M-1, M-5 |
| C10 | what is shown after an attempt that will be retried, 25 hours after the first failure | M-8 |
| C11 | writes of the first failure's time when the attempt has ended | the red run, M-9 |
| C11 | what is shown when a second worker gives up 25 hours later | M-1, M-3 |
| C12 | what is shown and stored when the clock was set back behind the first failure | the red run, M-1, M-10 |
| C13 | what is shown and stored a day after the clock was set back in a stretch that had its notification | M-6, M-10 |
| C14 | what is shown when REGULAR gives up 25 hours after INCOMING failed | the red run, M-3, M-23 |
| C15 | what is shown and stored at the first failure after auto backup was switched on again | the red run, M-1, M-28 |
| C16 | end and stretch of an INCOMING attempt with a new refusal | the red run, M-23 |
| C17 | end and stretch of an attempt with a known refusal | the red run, M-1 |
| C18 | end and stretch of an attempt with a connection error | the red run, M-11 |
| C19 | end and stretch of an attempt with a refused login | the red run, M-1, M-11 |
| C20 | end and stretch of an attempt with a missing permission | the red run, M-1, M-11 |
| C21 | end and stretch of an attempt with an unexpected exception | the red run, M-1, M-11, M-12 |
| C22 | end and stretch of an attempt that was cancelled | M-34 |
| C23 | end and stretch of a cancelled attempt that still returned a failure | M-14 |
| C24 | what is shown and stored after a cancelled attempt that still returned a success | M-6, M-14 |
| C25 | end and stretch of an automatic attempt that failed while auto backup was off | M-28 |
| C26 | end and stretch of a MANUAL attempt that gave up on a connection error | M-13 |
| C27 | end and stretch of a refused MANUAL attempt | M-13 |
| C28 | end and stretch of a BROADCAST_INTENT attempt that gave up | M-22 |
| C29 | end and stretch of a Skip that failed | M-30 |
| C30 | what is shown and stored after a complete MANUAL backup | M-7, M-15, M-29, M-35 |
| C31 | what is shown and stored after a complete REGULAR backup | M-7, M-15, M-29 |
| C32 | what is shown and stored after a complete INCOMING backup | M-7, M-15, M-29 |
| C33 | what is shown and stored after a complete BROADCAST_INTENT backup | M-7, M-15, M-29, M-35 |
| C34 | what is shown and stored after a Skip | M-6, M-16 |
| C35 | what is shown and stored after an automatic run that ended because auto backup is off | M-6, M-16 |
| C36 | what is shown and stored after clearLastSyncData() | M-24 |
| N1 | title and text after a day of failures, with three kinds switched on | the red run, the run after the rule, M-3, M-4, M-18, M-31, M-38 |
| N2 | title and text after a day of failures on a phone that never had a complete backup | the red run, the run after the rule, M-3, M-18, M-25, M-31, M-38 |
| N3 | title and text after a day of failures, the MMS switched off after their last backup | the red run, the run after the rule, M-3, M-18, M-25, M-31, M-38 |
| N4 | title and text after a day of failures with no kind switched on | the red run, the run after the rule, M-3, M-11, M-25, M-32 |
| N5 | times of the kinds after a backup at T+2h whose SMS was refused | the red run, the run after the rule, M-18, M-31 |
| N6 | times of the kinds after a complete backup at T+2h that queried the SMS only | the red run, the run after the rule, M-31 |
| N7 | times of the kinds after an attempt at T+2h that will be retried | the red run, the run after the rule, M-37 |
| N8 | times of the kinds after a complete backup at T | the red run, the run after the rule |
| N8 | times of the kinds after clearLastSyncData() | M-24 |
| N9 | pieces of the server, the folder, the account or a message in the notification | M-38 |
| N10 | what a lock screen that hides private content is given | the run after the rule, M-19 |
| N11 | what a tap on the notification opens | the run after the rule, M-39 |
| N11 | whether a tap removes the notification | M-27 |
| N12 | id, channel and kind of the notification | the run after the rule, M-26, M-41 |
| N13 | end, notification, stretch and warnings while the app's notifications are switched off | the red run, the run after the rule, M-3, M-20 |
| N14 | what is shown at T+27h, after the owner allowed notifications | the red run, the run after the rule, M-3, M-20 |
| N15 | end, notification, stretch and warnings while the app's channel is blocked | the red run, the run after the rule, M-3, M-20, M-33 |
| N16 | end, stretch and warnings of an attempt whose notification the platform refused | the red run, M-3, M-40 |
| N17 | end, stretch and warnings of an attempt whose notification could not be posted | the red run, M-3 |
| N18 | what is shown at T+27h at API 35, after the owner allowed notifications | the red run, the run after the rule, M-3, M-20 |
| A1 | notifications and stretch after the settings event with auto backup off | the red run, M-17 |
| A2 | notifications and stretch after the settings event with auto backup on | M-36 |
| C4, C5, C7, C13, C24, C30, C31, C32, C33, C34, C35, C36, N9, N10, N11, N12 (the bench) | what is shown after a day of failures | the red run, M-3 |

**No asserting line is left that only passes.** What is asserted in one text together, and so is proven only as a whole: in C13, that the note stays (`told=true`) beside the new time; in C36, that the notification stays beside the forgotten stretch; in N11, that the intent has no action and no extras beside its target; in N12, the channel and "not ongoing" beside the id and beside "alert once" (M-26 changes the id alone and M-41 the flag alone; no fault changes the channel or "ongoing"); in the texts of N1 to N4, that the opened notification holds the same text (the reader adds `| opened: …` only when it differs); in N13 and N15, the unchanged result beside the stretch. No fault was put into one of these parts alone.

**Cases that have no test, named:** a restore (AC-2 (b); the file is not edited); a failure before the attempt has begun its work, which is not counted (2.1 (c); 3.2); a process that ends before the switch-off's write (3.3; the contract's limit (11)); an attempt that ended on another failure stores no time (AC-4 (b): such an attempt has gone through no kind by story U-088's record, which its test W19 asserts; a test here could fail under no single fault); a refused permission on Android 13 and later (3.5); a process that really ends (C11 shows the commit and a second worker); a kind that is switched on or off during a run (3.7); the notification at API 24 or 25, where no channel exists (the condition is read in the library's class file; the depth check ran the notification at API 24, 34, 35 and 37 in a probe of its own, outside Gradle: the same text, version for a locked screen, intent and flags, and at API 24 the post and "not allowed, then allowed" work without a channel); two attempts at the same moment (3.1); a cancel that arrives after the place has asked the job (3.1); a waiting message that is deleted (3.8, E). In N11 the last line reads the auto-cancel flag; that a tap then removes the notification is the platform's.

### How the expected values were checked (Amendment A1)

The first text's check held each expected value of the model against the whole text of a test file. C24's wrong value passed it: the model had the right value, and the file held that value too, in the definition of the constant `NOTIFIED`. **Three things were done this time.**

1. **Read, one by one.** For each of the 56 tests: its statements against the bench's helpers (which attempt at which time, with which type and attempt number; what the helper asserts itself), then its expected value against the planned code: the time in `@T+…` and in `<T+…>`, `since=`, `told=`, the count of warnings, the date of each kind. Then each of the 187 values that the tool holds as "found" (45 for the red run, 17 for the run after the rule, the others for the 41 faults), against the code in that state. For this reading the worker's own code was read again where a fixture rests on it: the end of a refused pass (`BW:518-533`), the cap (`Retry`), the record (`BW:840-887`), the failure with no kind switched on (`:673-679`, behind `:205`), and which writes of the store are an `apply()` (one, `Store:42`, not on an attempt's path). **Found wrong: C24, and nothing else.**
2. **The model takes the expected values from the Kotlin tests.** A script takes each `@Test` function out of the three test files and gives, in the order of the function's text, every asserting line with its message and its expected value (constants, the helpers' parameters and the bench's own asserting line filled in) and every attempt the test starts, with its type and its time. The model's run compares what it finds with **that** expected value, not with one written into the model. A wrong expected value in a test now shows as a failing test in the state `final`.
3. **Six checks, for each test and each asserting line** (**run**: 56 tests; 76 asserting lines met, the bench's line counted in each of the 16 tests that call it; 127 attempts). (1) The same asserting lines, in the same order, with the same messages. (2) Each expected value of the Kotlin text is the one the model's author wrote down. (3) Each is what the model finds on the complete change. (4) The attempts of the Kotlin test are the model's, by type, time and order, and by "retry" where the text says it. (5) **Without the model:** every time that an expected value names is the time of an attempt of that test. (6) The same for every value the model finds, in each state and under each fault. **0 differences.** Given the test files of the first text, check 5 names C24 (`T+24h`, where the test's attempts are at T+0h, T+25h and T+30h), and so do checks 2 and 3; these two also name N12 there, because the model has the amended reader of the form.

**What this does not do.** The values that the model *finds* are still the planner's reading of the code; point 1 is the only check of them among these three, and none of the three runs the worker (the depth check has run it since: section 13). Check 5 would not find a wrong `since=` that happens to be the time of another attempt of the same test, and no check but the reading would find a wrong `told=` that the model shares.

### No test may hang

Every attempt runs on the test's thread inside `withTimeoutOrNull(6 * TURN_LIMIT_MS)` and fails the test by name when it has not ended (`FailureTestAttempt.run`, as story U-088's fixture). **That limit ends an attempt only where the attempt suspends.** A call that blocks the thread runs on to its own end (the depth check: an upload that blocked for 75 s ended after 75 s, beyond the limit of 60 s). So the limit alone does not keep a test from hanging; what does is that no test of this story makes a call that blocks (**read**: no sleep, latch, socket or second thread in the four files). Two comments of the bench say more than that and stay, because the tool does not change (hand-over 10). On a slow set-up the 60 s can run out: in the depth check's first one, which loaded classes very slowly, the first test of a class did so three times; in its second set-up a whole class took 8 to 21 s. Row D5 names the text. No attempt is started beside another one and none inside another one's callback: the callbacks of the tests only cancel the attempt's own job, change a setting, or call `autoBackupSwitchedOff()`, which takes the notice's lock while no attempt holds it (the attempt is inside its upload, before the place). The process-wide turn is given back by `BackupTurn.take` before `resultOf` returns, so nothing of this story, and no fault of section "Injections", can leave it taken. A cancel starts story BUG-049's watcher thread, which waits for the work's end, finds it at once and closes nothing (`WC:107-110`).

### Existing tests (AC-9): what the change reaches (read for this plan; run outside Gradle by the depth check)

Every existing test that runs `doWork` now runs the place too. For a complete backup, of any type, that is one more commit through the worker's own preferences (the times), no write for the stretch (none is stored), and a `cancel` of the id 3. For any attempt that gave up on nothing but refusals, a `MANUAL` or `BROADCAST_INTENT` one too: one commit with the times of the kinds it went through, if there is one. For a failed `INCOMING` or `REGULAR` attempt while auto backup is on: one commit for the stretch and one line at level INFO, if it begins the stretch or finds its time in the future; otherwise nothing for the stretch and no line, as long as the stretch is less than a day old. For every other attempt: no write and no line. Outside `doWork`: `clearLastSyncData()` removes five more keys in the commit it makes already, and a settings event that is handled while auto backup is off asks the store for a stretch (none is stored, so nothing is written) and cancels the id 3. Looked for, by a search over `app/src/test`, and read: the tests that count commits (`LateVisibleSmsBackupTest.ac10…` counts the commits that hold an SMS key and asserts that no `apply()` was made: the worker's path makes none; `SmsBackupWindowTest` calls the store alone); the tests that count log lines (`AutoBackupOffRunTest.assertEndsAtOnce` counts the lines that begin "BackupWorker" of a run that ends because auto backup is off: the place writes none for it; `BackupWorkerCancelledRunTest` and the restore's tests ask for warnings and errors: the notice warns only when a day-old stretch cannot be posted); the tests with preferences of their own (`InMemorySharedPreferences`, `WatchedPreferences`, `CountingSharedPreferences`: the new calls are ordinary reads and commits); `AppSettingsEventTest` (it lists the calls on the scheduler: the new call is not one); `BackupWorkerForegroundTest` (an exception of the foreground request still leaves `doWork`: there is no catch around `resultOf`). **This is a reading of the places a search found.** The depth check then ran all 1164 on the complete change, outside Gradle: 1161 passed, 2 were skipped, and `AppTest.shouldGetVersionCode` failed because its hand-made resource package has no version code; it fails there without the change too. **The build's own whole suite at I3 decides,** and a failing existing test is a stop (row D5), never an edit.

### Injections (one at a time, on the complete change)

The story's 33, and **eight more (M-34 to M-41)** so that C22, C30 and C33 in their own right, A2, N7, N9, the first line of N11 and N16 are not left without a fault of their own (SC-5), and so that the reading of "alert once" in N12 has one (Amendment A1; SC-12). Each is applied by `inj`, compiled by Gradle, run against the three new classes (56 cases), judged and restored in one call: the protocol of story U-070's plan, section I8 (an uncommitted change, the blobs first, one fault, one run, the restore, the blobs again), with the evidence file `M-n.txt` for each and, at I6, the story's `mutation-log.md` made from them. **Every expected set is derived** (the model of section 13, read against the code), was derived a second time by the plan review with a model of its own (187 entries, no difference), and was run outside Gradle by the depth check, whose 41 runs the tool's judge calls `matches`; the tool holds, for each failing test, the message of the line that fails first and the value found there.

| Id | The fault (one change) | The story: must fail at least | Fails | What the set rests on |
|----|------------------------|------------------------------|-------|-----------------------|
| M-1 | `failed` does not ask for the stretch's age | AC-1 (a), (g) | **10:** C1, C6, C9, C11, C12, C15, C17, C19, C20, C21 | Every attempt that gives up while no note is stored posts. A test whose first failure is a retry and whose first give-up comes a day later posts at the same attempt as without the fault and passes |
| M-2 | `DAY_MS` is 25 hours | AC-1 (b), at exactly 24 h | **1:** C2 | Only C2 gives up at exactly 24 hours; every other test takes 25 or more |
| M-3 | the time is written at every failure (`since != now`) | AC-1 (b) | **31:** C2, C3, C4, C5, C7, C8, C11, C13, C14, C24, C30, C31, C32, C33, C34, C35, C36, N1, N2, N3, N4, N9, N10, N11, N12, N13, N14, N15, N16, N17, N18 | No stretch becomes a day old: every test that needs a posted notification fails at the line that looks for it; the tests that read the time after one failure pass |
| M-4 | an attempt that went through a kind ends the stretch, refused or not | AC-1 (f) | **2:** C8, N1 | In the bench only SMS are on, so a refused attempt has gone through no kind. C8 and N1 switch more kinds on |
| M-5 | the stretch begins at the newest stored time of a kind | AC-1 (g) | **2:** C6, C9 | C6 fails at its second line (the stretch reads T+20h), C9 at its one line. Where a complete backup stands shortly before a day of failures the post still comes at the same attempt (C7, N1, N3) |
| M-6 | the note is not written | AC-1 (c) | **6:** C4, C5, C13, C24, C34, C35 | Every later give-up posts again (C4, C5, C13), and the three tests that read `told=true` see `false` (C24, C34, C35) |
| M-7 | `clearFailureStretch` removes the time only | AC-1 (e) | **5:** C7, C30, C31, C32, C33 | The note outlives a complete backup: the four tests of a complete backup read `told=true`, and C7's second stretch is not posted |
| M-8 | `failed` does not ask whether the attempt gave up | AC-1 (h) | **1:** C10 | C10 alone has a retry at a stretch of a day |
| M-9 | `setFailingSince` writes with `apply()` | AC-1 (i) | **1:** C11 | C11's first line reads the commits and the applies. Every other test reads the value from memory, where an `apply()` puts it at once (SC-3) |
| M-10 | a time in the future is kept | AC-1 (j) | **2:** C12, C13 | C12 and C13 are the only tests with a clock that goes back |
| M-11 | only an attempt with a refusal counts | AC-2 (a) | **5:** C18, C19, C20, C21, N4 | C18 to C21, and N4, whose failures (no kind switched on) are no refusals |
| M-12 | the broad catch's failure is carried past the place (three edits) | AC-2 (a), the unexpected exception | **1:** C21 | The result is the same. C21 alone ends in the broad catch (SC-4) |
| M-13 | `MANUAL` counts as automatic | AC-2 (b) | **2:** C26, C27 | C26 and C27 are the tests with a failed `MANUAL` attempt and a read of the stretch. N5's refused `MANUAL` attempt begins a stretch too, but that test reads the times |
| M-14 | the place does not ask whether the job is active | AC-2 (b) | **2:** C23, C24 | C23 and C24 return a result from a cancelled run; C22 throws and does not come to the place |
| M-15 | `completed` does not cancel the notification | AC-3 (a) | **4:** C30, C31, C32, C33 | The four tests of a complete backup. In C7 the second post replaces the notification that stayed |
| M-16 | "complete" is "nothing failed and no retry", also for an attempt that did no backup | AC-3 (b) | **2:** C34, C35 | C34 (a Skip) and C35 (a run that ends because auto backup is off). C29, the failed Skip, has no stretch to end (SC-4) |
| M-17 | `App` does not call `autoBackupSwitchedOff()` | AC-3 (c) | **1:** A1 | A1. C15 calls the function itself |
| M-18 | the refused kinds are dated too | AC-4 (b) | **4:** N1, N2, N3, N5 | N5, and the three text tests whose attempt at T+25h is refused for the SMS (N1 to N3: the SMS reads T+25h) |
| M-19 | the public version has the text | AC-5 (a) | **1:** N10 | N10 alone reads the public version |
| M-20 | the note is written although the app may not post | AC-6 | **4:** N13, N14, N15, N18 | N13 and N15 read `told=true`; N14 and N18 get no post when notifications are allowed again |
| M-21 | the catch of `attemptEnded` is for a type that is never thrown | AC-6 | **1:** N17 | N17's mock throws an `IllegalStateException`, which then leaves `doWork`: the test ends with it. N16's `SecurityException` is caught at the post |
| M-22 | "automatic" is `type.isBackground()` | AC-2 (b) | **1:** C28 | C28: `BROADCAST_INTENT` is a background type. `MANUAL` and `SKIP` are not |
| M-23 | the time of an `INCOMING` backup is kept under a key of its own (three edits) | AC-1 (k) | **2:** C14, C16 | C14 and C16 are the two tests with a failed `INCOMING` attempt |
| M-24 | `clearLastSyncData` removes neither the stretch nor the times (two edits) | AC-3 (d) | **2:** C36, N8 | C36, and N8 at its second line |
| M-25 | every kind is named, switched on or not | AC-4 (a) | **3:** N2, N3, N4 | N2, N3 and N4. In N1 all three are on |
| M-26 | the id is 1 | AC-5 (c) | **1:** N12 | N12 reads the id (its line then has `ids=[1]`, and the flag as it is). The other readers look at the ids 0 to 9, and A1 and A2 use the class's constant. **The set needs the tests compiled again after the injection:** the compiler copies the constant into the test classes, and with old ones A1 fails as well, with `shown=1` (the depth check ran it both ways). Gradle compiles them again by itself (the depth check's statement; not seen in a run). If this run does not match and A1 is the extra failure, that is the first thing to look at; it is row D5 all the same |
| M-27 | no `setAutoCancel` | AC-5 (b) | **1:** N11 | N11, at its second line |
| M-28 | the setting "auto backup" is not read | AC-1 (l), AC-2 (b) | **2:** C15, C25 | C15 and C25 are the tests in which an automatic attempt fails while the setting is off |
| M-29 | `clearFailureStretch` removes the note only | AC-1 (d), AC-3 (a) | **5:** C6, C30, C31, C32, C33 | C6 at its first line (the old stretch is a day old at T+25h and is posted), and the four tests of a complete backup |
| M-30 | a Skip counts as an automatic backup | AC-2 (b) | **1:** C29 | C29. A Skip that succeeds counts as a failure too under this fault; C34 passes because its stretch has had its notification (SC-4) |
| M-31 | the switched-on kinds are dated, not those gone through | AC-4 (b), with a limit | **5:** N1, N2, N3, N5, N6 | N6 (the limit), N5 (the refused kind), and N1 to N3 |
| M-32 | the first sentence stays with no kind | AC-4 (a) | **1:** N4 | N4 |
| M-33 | the channel is not asked | AC-6, the blocked channel | **1:** N15 | N15 |
| M-34 | a cancellation thrown out of `resultOf` is counted | IC-1 (plan) | **1:** C22 | C22 alone ends by throwing |
| M-35 | only an `INCOMING` or `REGULAR` backup ends a stretch | AC-3 (a), WA-5 (plan) | **2:** C30, C33 | C30 and C33. The bench's complete backups are `REGULAR` |
| M-36 | `App` forgets the stretch at every settings event | AC-3 (c) (plan) | **1:** A2 | A2 |
| M-37 | the kinds are dated at every attempt's end | AC-4 (b) (plan) | **1:** N7 | N7. An attempt that failed otherwise has gone through no kind and dates none under this fault either |
| M-38 | the text names the SMS folder | AC-4 (c) (plan) | **4:** N1, N2, N3, N9 | N9, and N1 to N3, whose text is compared whole |
| M-39 | the intent is mutable | AC-5 (b) (plan) | **1:** N11 | N11, at its first line |
| M-40 | the catch at the post is for a type that is never thrown | AC-6 (plan) | **1:** N16 | N16: the `SecurityException` reaches the catch of `attemptEnded`, which writes another warning |
| M-41 | no `setOnlyAlertOnce` | AC-5 (c) (Amendment A1) | **1:** N12 | N12, at its second line: its reader of the form is the only one that gives the flag |

**What every set rests on, and the collateral that was looked for** (ruling 230 (6); story U-088's M-14).

1. **No fault changes a result of `doWork`,** but for M-21, where the mock's exception leaves it in the one test whose mock throws something else than a `SecurityException` (N17). So the bench's checks of an attempt's end (`fixture: the attempt ended with …`) hold under every fault, and no test fails for the fixture's sake. M-12 carries the same failure past the place and returns it.
2. **No shared fixture.** The settings are a test's own (Robolectric gives each test new application data; story U-088's tests rest on the same for the marks), the posted notifications, the channel and the "allowed" flag of Robolectric's notification manager are put back after each test (**read**: `ShadowNotificationManager.reset()`), and the new production code has no static state but the lock object. M-23 writes one more key into the test's own settings; M-12 adds a class. **So the order of the tests does not matter, and a fault cannot reach from one test into the next.**
3. **A later case of the same test.** Each test is modelled to its first failing line, and the tool is held against that line alone. What a test would do behind it is not predicted and not needed.
4. **The turn.** The place stands behind `BackupTurn.take`. M-12, M-14 and M-34 edit `doWork` outside the turn; M-21 throws after the turn was given back. No fault can leave it taken.
5. **A stored key that another test reads.** M-7, M-9, M-24 and M-29 change what the store writes or removes: each was followed through every test that reads the stretch or the times (the model does this for all 56).
6. **Timing and threads.** None: one thread acts on the notice in every test. The watcher thread of a cancel (C22 to C24) touches nothing once the work has ended. `App`'s credential migration writes one warning at any moment, which the bench's count of warnings leaves out by its text.
7. **The three broad sets** (M-3 with 31 tests, M-1 with 10, M-6 with 6) are broad because the fault changes the rule's core, not because of a fixture: under M-3 no stretch ever becomes a day old, so every test that needs a posted notification fails at the line that looks for it. Their sets are the model's; a difference in one of them is row D5 like any other.

**No set is "not determined": the tool's may-fail table is empty.** Where the model is wrong about what the code does, a run does not match and the build stops there (row D5); the model's own limits are in section 13.

## 7. Steps

### 7.0 This block opens every shell call (from the repository root)

```bash
unset MSYS_NO_PATHCONV
W=sdlc/artifacts/build/sprints/sprint-025/U-089; E=$W/evidence; TL=$E/tools; PL=$W/plan.md
T=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools      # read-only: sanitize.py, jacoco_pkgs.py
R=app/build/test-results/testDebugUnitTest; JX=app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml
CODE="app k9mail-vendored build.gradle settings.gradle gradle gradle.properties"
DC=sdlc/artifacts/design/contracts; DM=sdlc/artifacts/design/modernization
DOCS4="$DC/CNTR-MODERNIZATION-004-backup-scheduler.md $DC/CNTR-MODERNIZATION-005-backup-broadcast.md $DM/DES-MODERNIZATION-005-workmanager-scheduler-design.md $DC/CNTR-MODERNIZATION-006-sync-state-repository.md"
WORK="<the work folder the brief names>"; L=$WORK/logs              # raw logs, pristine copies; never named in a repository file
BASE=I0                                                             # the run whose missed lines are the baseline; I0-r2 after a repeat of I0
py() { python -B -I -X utf8 "$@"; }
u() { py $TL/u089.py "$@"; }
san() { rm -f "$2"; py $T/sanitize.py "$@"; echo "san-exit=$?"; }
ref() { if grep -nE 'HTTP[^ ]* (403|429)|status code (403|429)|Too Many Requests|Could not (GET|HEAD)|[Rr]ate.?limit' "$L/$1.log"; then echo "refusal=YES: row D2"; else echo "refusal=none"; fi; }
lock() { if grep -q 'robolectric-download-lock' "$L/$1.log"; then echo "lock=YES: row D3"; else echo "lock=none"; fi; }
run() { local n=$1; shift; rm -rf app/build/test-results/testDebugUnitTest app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml
  ./gradlew --console=plain "$@" > "$L/$n.log" 2>&1; echo "exit=$?" >> "$L/$n.log"
  { grep -E '^BUILD |^exit=' "$L/$n.log"; ref "$n"; lock "$n"; u totals $R; } > "$L/$n-run.txt" 2>&1; }
# save <verdict's name> <run>: Gradle's time and exit, the two checks, the totals for each class and the verdict, in one evidence file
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
# inj <id> [<name>]: one fault, its run and the restore, in one call; the name is the id unless a repeat gives another
inj() { local I=$1 N=${2:-$1}; u inject "$WORK" $I > "$L/$N-blobs.txt" 2>&1; if grep -qx "APPLIED $I" "$L/$N-blobs.txt"; then run $N $TEST $(u classes $I); fi
  { u restore "$WORK"; echo "restore-exit=$?"; } >> "$L/$N-blobs.txt" 2>&1; save $I $N; }
TEST=":app:testDebugUnitTest --rerun"
GATE=":app:assembleDebug $TEST :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport"
```

- One Gradle run at a time, in the foreground, tool timeout 600000 ms, never with `MSYS_NO_PATHCONV` set. If the harness moves it to the background, wait for the notice. **Never `--refresh-dependencies` or `--write-verification-metadata`.** A repository's refusal ends the session.
- **Every run that is to execute tests says `:app:testDebugUnitTest --rerun`** (`TEST`): after a build the test task is otherwise up to date and runs nothing.
- **Never the programs `diff` or `cmp`**; `git diff` is fine. No `unzip`/`zipinfo` (Python `zipfile`); `javap` only by a JDK's full path; `command ls -1`; Python always with `-B`, and the tool writes bytes. A planned `rm -rf` names its path, as in `run`.
- No commit, `git stash`, `reset`, `checkout` or `restore`. No process is stopped that this session did not start. No user-profile path, user name, host name or e-mail address in a repository file.
- The framework's hooks change the story's front matter, its row in `sprint-plan.md` and `sdlc/.skill-context.json`. Not the developer's; never edited back, never staged.
- **Every figure the log states stands in an evidence file.** What does not is left out of the log.
- **Never a stop between `inject` and `restore`:** both stand in one call (`inj`). After an interrupted call the first command is `u restore "$WORK"`.
- **The whole suite runs on the complete change before any injection** (I3), and no injection before `pristine-exit=0`.
- **After a Gradle run whose test task failed, `cov`, `newm` and `pris` are not run:** each refuses by itself.
- **A test that does not behave as planned at its first run is a stop with evidence** (row D5), never an adjustment of the test, of a time, of the code or of an expected set.
- **A repeat (rows D3 and D4) is the "Repeat" command of its step and nothing else.** It never calls `u tests`, `u stub`, `u rule` or `u notification` again: on a tree that is changed already those end with `BAD` and write nothing. A repeat checks the state with `u state …`, runs under the name with `-r2`, and leaves every file of the first run as it is. One repeat for a step; the log names both runs.
- **The verdict of a run is the tool's `RESULT` line and nothing else:** `matches`, `DOES NOT MATCH`, or `NOT CONCLUSIVE` (a whole-suite run in which the new classes are as planned and the only failed test is the one with the known timing fault). For the gate at I0, which no set is held against, `u known` says the same.

### Session 1 (runs 1 to 17)

### I0 — Start (run 1)

```bash
mkdir -p "$L" $TL
py -c "
import re, sys
t = open(sys.argv[1], encoding='utf-8', newline='').read().replace('\r\n', '\n')
b = re.search(r'^#### T-1 .*?^\x60{3}python\n(.*?)^\x60{3}$', t, re.S | re.M).group(1)
open(sys.argv[2], 'wb').write(b.encode()); print('written')
" $PL $TL/u089.py
CR=$(command ls -1 sdlc/artifacts/build/change-records/CR-026-*.md 2>/dev/null | head -1)       # the story's change record
{ git rev-parse HEAD; git status --porcelain --untracked-files=all -- $CODE; echo "porcelain-end"
git merge-base --is-ancestor 83d6272f HEAD; echo "ancestor-exit=$?"; git merge-base --is-ancestor 29db9ff8 HEAD; echo "ancestor-exit=$?"
git diff --name-only 83d6272f HEAD -- $CODE; echo "changed-since-code"
echo "record: ${CR##*/}"; grep -m1 '^status:' "$CR"; for p in $DOCS4; do echo "$(git rev-parse HEAD:$p) ${p##*/}"; done
grep -c 'Current version:\*\* v9' $DC/CNTR-MODERNIZATION-004-backup-scheduler.md; git diff --name-only 29db9ff8 HEAD -- $DC $DM; git status --porcelain -- $DC $DM; echo "documents-end"
git hash-object --no-filters $TL/u089.py; u state start; echo "state-exit=$?"
for s in U-088 U-085 BUG-049 U-083 U-086; do echo "$s $(grep -m1 '^status:' sdlc/artifacts/build/sprints/sprint-025/$s-*.md)"; done
grep -n "work-runtime-ktx" app/build.gradle
git grep -h "@Test" HEAD -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"; ./gradlew --status; } > "$L/I0-start.log" 2>&1; san "$L/I0-start.log" $E/I0-start.txt; cat $E/I0-start.txt
run I0 $GATE; san "$L/I0-run.txt" "$E/I0-gate.txt"; grep -vE '^  com\.' "$E/I0-gate.txt"; u known $R; cov I0
```

Expected: `written`; HEAD, noted as `START` (the commit that holds this amended plan); nothing before `porcelain-end`; `ancestor-exit=0` twice (the code's commit and `29db9ff8`, which holds CR-026) and nothing before `changed-since-code`; the record's file name, `CR-026-one-notification-after-a-day-of-failed-automatic-backups-before-u-089.md`, and `status: implemented`; **four lines of a blob and a file's name, in this order: `3ebbbe87cafa8e77a39791df51ad9e6704ec4a10 CNTR-MODERNIZATION-004-backup-scheduler.md`, `dc4d4fa2523c845a35796371f35194f6cc1dbbf8 CNTR-MODERNIZATION-005-backup-broadcast.md`, `dfd37397d623a971606eebab1f3b1b4af6a6277b DES-MODERNIZATION-005-workmanager-scheduler-design.md`, `a89a49cf01f87fb73da5d52de94f03f7be423a2c CNTR-MODERNIZATION-006-sync-state-repository.md`** (C3; **run** at `29db9ff8`); `1` (the version line says v9); nothing between it and `documents-end` (no document of the two folders differs from `29db9ff8`, in the commit or in the working tree); the tool's blob **`ef85fc3dedbd639e7f1112ac4ba5ce7e90a4d7d0`**; 9 lines `ok` (5 of them `absent`), `state-exit=0`; five times `status: done`; `2.9.1`; `1164`; no daemon `BUSY`. Gate: `BUILD SUCCESSFUL`, `exit=0`, `refusal=none`, `lock=none`, `files=118 tests=1164 failures=0 errors=0 skipped=2`; `failed tests: 0`. Coverage, the `PACKAGE` lines: `com.zegoggles.smssync` 22 of 29; `preferences` 508 (or 503) of 601; `service` 1603 of 1761. The `FILE` lines: `BackupWorker.kt lines=262 missed=5`, `BackupFailureNotice.kt not in the report`, `DataTypePreferences.java lines=163 missed=9`, `App.java lines=20`. (These are the figures of story U-088's end gate, `evidence/I6-gate-coverage.txt` and `I6-gate-missed.txt` of that story: **read**.) **Begin the implementation log now.**

**Repeat of I0** (rows D3, D4), the gate alone; the start checks are not run twice:

```bash
run I0-r2 $GATE; san "$L/I0-r2-run.txt" "$E/I0-r2-gate.txt"; grep -vE '^  com\.' "$E/I0-r2-gate.txt"; u known $R; cov I0-r2
```

**After a repeat of I0 the baseline is `I0-r2`:** the line of block 7.0 reads `BASE=I0-r2` in every later call, and the log says so. The file `I0-gate.txt` of the first run stays; that run wrote no coverage file.

### I1 — Red: the tests against the version that does nothing (run 2)

```bash
{ u tests $PL; echo "tests-exit=$?"; u stub $PL; echo "stub-exit=$?"; git diff --numstat -- $CODE; } > "$L/I1-red-blobs.txt" 2>&1
grep -q "^stub-exit=0" "$L/I1-red-blobs.txt" && { run I1-red $TEST $(u classes RED); save RED I1-red; }
```

Expected: only `ok`; `tests-exit=0`, `stub-exit=0`; the numstat pairs of section 4, "after N"; `exit=1`; **`RESULT run=RED cases=56 expected-failures=45 matches`**; `judge-exit=0`. The 45 red tests fail at the line and with the value the tool holds; the 11 guards pass.

**Repeat of I1** (row D3 only):

```bash
u state stub > "$L/I1-red-r2-blobs.txt" 2>&1; grep -q BAD "$L/I1-red-r2-blobs.txt" || { run I1-red-r2 $TEST $(u classes RED); save RED I1-red-r2; }
```

### I2 — The first part: the rule and its store (run 3)

```bash
{ u rule; echo "rule-exit=$?"; git diff --numstat -- $CODE; } > "$L/I2-rule-blobs.txt" 2>&1
grep -q "^rule-exit=0" "$L/I2-rule-blobs.txt" && { run I2-rule $TEST $(u classes RULE); save RULE I2-rule; }
```

Expected: only `ok`; `rule-exit=0`; the numstat pairs "after R"; `exit=1`; **`RESULT run=RULE cases=56 expected-failures=17 matches`**; `judge-exit=0`: all of C (36) and A (2) pass, and of N the one that needs nothing of the second part (N9); the other 17 of N fail as the tool holds. N16 and N17 end with the mock's exception (`posting is refused in this test`, `posting fails in this test`): the two catches come with the second part.

**Repeat of I2** (row D3 only); `u rule` is not called:

```bash
u state rule > "$L/I2-rule-r2-blobs.txt" 2>&1; grep -q BAD "$L/I2-rule-r2-blobs.txt" || { run I2-rule-r2 $TEST $(u classes RULE); save RULE I2-rule-r2; }
```

### I3 — The second part: the notification; the whole suite on the complete change, before any injection (run 4)

```bash
{ u notification; echo "notification-exit=$?"; git diff --numstat -- $CODE; } > "$L/I3-suite-blobs.txt" 2>&1
grep -q "^notification-exit=0" "$L/I3-suite-blobs.txt" && { run I3-suite $TEST :app:jacocoTestReport; save FINAL I3-suite; cov I3-suite && newm I3-suite; pris I3-suite; }
```

This run is also the story's regression step (Verification step 4): the whole suite holds the classes of the backup worker, of the refusals, the retry cap, the cancelled run, the turn, the auto-backup switch, the foreground, Reset and the status row.

Expected: only `ok`; `notification-exit=0`; the numstat pairs "after T"; `exit=0`; **`files=121 tests=1220 failures=0 errors=0 skipped=2`**; `RESULT run=FINAL cases=56 expected-failures=0 matches`; `judge-exit=0`; the coverage of "Coverage" below; **`RESULT newmissed none beyond the expected`, `newmissed-exit=0`**; `pristine-exit=0` with 4 lines `ok` for the copies.

**Repeat of I3** (rows D3, D4); `u notification` is not called:

```bash
u state final > "$L/I3-suite-r2-blobs.txt" 2>&1; grep -q BAD "$L/I3-suite-r2-blobs.txt" || { run I3-suite-r2 $TEST :app:jacocoTestReport; save FINAL I3-suite-r2; cov I3-suite-r2 && newm I3-suite-r2; pris I3-suite-r2; }
```

### I4 — Injections M-1 to M-13 (runs 5 to 17), each in one call of its own

```bash
inj M-1
```

Expected each time: only `ok`, `APPLIED M-n`, `RESTORED`, `restore-exit=0`; `exit=1`; `RESULT run=M-n cases=56 expected-failures=<the number of section 6> matches`; `judge-exit=0`.

**Repeat of an injection's run** (row D3 only; a set that does not match is row D5 and has no repeat by the developer): `inj M-1 M-1-r2`. The fault is applied and restored again, and the files of the first run stay.

**End of session 1.** The log holds: `START`; the blobs; the totals of I0 to I3; the coverage of I0 and I3; one line for each injection; each repeat with both runs' names; rows that fired. `./gradlew --status` shows no daemon `BUSY`. If the session has to end earlier: after I1, after I2, after I3 or between two injections, never elsewhere.

### Session 2 (runs 18 to 34)

First the check; no Gradle run before it is as expected:

```bash
{ git rev-parse HEAD; git status --porcelain --untracked-files=all -- $CODE; git hash-object --no-filters $TL/u089.py; u state final; echo "state-exit=$?"
for i in $(seq 1 13); do echo "M-$i $(grep -h '^RESULT' $E/M-$i.txt $E/M-$i-r2.txt 2>/dev/null | tail -1)"; done; ./gradlew --status; } > "$L/S2-check.log" 2>&1; san "$L/S2-check.log" $E/S2-check.txt; cat $E/S2-check.txt
```

Expected: `START`; under `app` the 9 lines of section 8, "Files", and nothing else; the tool's blob; 9 lines `ok`, `state-exit=0`; thirteen `matches`; no daemon `BUSY`. Then `inj M-14` to `inj M-30`, one by one (runs 18 to 34).

### Session 3 (runs 35 to 46)

The same check under the name `S3-check` and with `seq 1 30`: thirty `matches`. Then `inj M-31` to `inj M-41` (runs 35 to 45).

### I6 — End (run 46)

```bash
u state final > "$L/I6-gate-blobs.txt" 2>&1; grep -q BAD "$L/I6-gate-blobs.txt" || { run I6-gate $GATE; save FINAL I6-gate; cov I6-gate && newm I6-gate; }
```

**Repeat of I6's gate** (rows D3, D4):

```bash
u state final > "$L/I6-gate-r2-blobs.txt" 2>&1; grep -q BAD "$L/I6-gate-r2-blobs.txt" || { run I6-gate-r2 $GATE; save FINAL I6-gate-r2; cov I6-gate-r2 && newm I6-gate-r2; }
```

Then, once, after the gate run that passed:

```bash
# the code searches for IC-1 to IC-4, AC-10 and the change record's close, here on the end state
{ q() { echo "--- $1"; git grep --untracked -nF -- "$1" -- $2; echo "lines=$(git grep --untracked -hF -- "$1" -- $2 | wc -l)"; }
M=app/src/main; J=$M/java/com/zegoggles/smssync
q 'BackupFailureNotice(' $M; q '.attemptEnded(' $M; q 'autoBackupSwitchedOff(' $M; q 'resultOf(' $J/service/BackupWorker.kt
q 'result == Result.retry()' $M; q 'currentCoroutineContext().isActive' $J/service/BackupWorker.kt; q '.notify(' $M; q 'NOTIFICATION_ID = 3' $M
q '"auto_backup_failing_since"' $M; q '"auto_backup_failure_notified"' $M; q '"backup_gone_through_at_"' $M
q 'notification_auto_backup_failing_' $M/res; q 'R.string.notification_auto_backup_failing_' $M/java; q 'currentTimeMillis' $M; q 'isBackground()' $J/service/BackupFailureNotice.kt
q 'isNotificationEnabled' $M; q 'fun broadcastFailure_isNotCounted' app/src/test; q 'fun completeBroadcastBackup_endsTheStretch_andRemovesTheNotification' app/src/test; q '.setOnlyAlertOnce(true)' $J/service/BackupFailureNotice.kt
echo "--- other languages"; git grep --untracked -lF 'notification_auto_backup_failing_' -- 'app/src/main/res/values-*'; echo "other-languages-end"
echo "--- not touched"; git diff --numstat -- sdlc/artifacts/design sdlc/artifacts/requirements k9mail-vendored gradle settings.gradle build.gradle app/build.gradle $M/AndroidManifest.xml $J/service/RestoreWorker.kt $J/service/WorkerRetry.kt $J/service/BackupTurn.kt $J/service/WorkerCancellation.kt $J/service/BackupItemsFetcher.java $J/activity/MainViewModel.kt $J/activity/StatusPreference.java $J/mail/transport $J/scheduler; git status --porcelain -- app/src/test | grep -v '^??'; echo "not-touched-end"
echo "--- count"; for f in service/BackupFailureCountTest.kt service/BackupFailureNotificationTest.kt FailureNoticeSwitchOffTest.kt service/BackupFailureTestBench.kt; do echo "$(grep -c '@Test' app/src/test/java/com/zegoggles/smssync/$f) $f"; done
echo "--- changed"; git status --porcelain --untracked-files=all -- app k9mail-vendored; } > "$L/I6-cr.log" 2>&1; san "$L/I6-cr.log" $E/I6-cr.txt; cat $E/I6-cr.txt
# the story's mutation-log.md (AC-8): one line for each run of an injection, from the evidence files
{ echo "# U-089: the injections, one at a time on the complete change (applied, run, restored in one call)"; echo
for i in $(seq 1 41); do for f in $E/M-$i.txt $E/M-$i-r2.txt; do [ -f "$f" ] && echo "- M-$i, ${f##*/}: $(grep -hE '^APPLIED|^RESTORED|^restore-exit|^RESULT' "$f" | tr '\n' ' ')"; done; done; } > $E/mutation-log.md; grep -c 'matches' $E/mutation-log.md
mkdir -p "$WORK/apk"; cp app/build/outputs/apk/debug/*.apk "$WORK/apk/end-app-debug.apk"
{ sha256sum < "$WORK/apk/end-app-debug.apk"; u state final; git status --porcelain --untracked-files=all -- $CODE; git diff --numstat -- $CODE
git grep --untracked -h "@Test" -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"; } > "$L/I6-final.log" 2>&1; san "$L/I6-final.log" $E/I6-final.txt; cat $E/I6-final.txt
```

Expected: `exit=0`, `refusal=none`, `lock=none`, `files=121 tests=1220 failures=0 errors=0 skipped=2`, `RESULT run=FINAL cases=56 expected-failures=0 matches`; the coverage of I3; `RESULT newmissed none beyond the expected`. **`I6-cr.txt`: the eighteen searches of CR-026's close-out table, in its order and with its counts** (Amendment A1; **run** with these commands on the scratch clone of `29db9ff8` with the complete change: each printed the count below):

| # | Text | Where | `lines=` |
|---|------|-------|----------|
| 1 | `BackupFailureNotice(` | `app/src/main` | 3 (the class, `BW`, `App`) |
| 2 | `.attemptEnded(` | `app/src/main` | 1 |
| 3 | `autoBackupSwitchedOff(` | `app/src/main` | 2 |
| 4 | `resultOf(` | `BackupWorker.kt` | 2 |
| 5 | `result == Result.retry()` | `app/src/main` | 1 |
| 6 | `currentCoroutineContext().isActive` | `BackupWorker.kt` | 1 |
| 7 | `.notify(` | `app/src/main` | 1 (in `BackupFailureNotice.kt`) |
| 8 | `NOTIFICATION_ID = 3` | `app/src/main` | 1 |
| 9 to 11 | `"auto_backup_failing_since"`, `"auto_backup_failure_notified"`, `"backup_gone_through_at_"` | `app/src/main` | 1 each |
| 12 | `notification_auto_backup_failing_` | `app/src/main/res` | 4 |
| 13 | `R.string.notification_auto_backup_failing_` | `app/src/main/java` | 4 |
| 14 | `currentTimeMillis` | `app/src/main` | 4 (the three of F-11 and the worker's clock) |
| 15 | `isBackground()` | `BackupFailureNotice.kt` | 1 (its comment) |
| 16 | `isNotificationEnabled` | `app/src/main` | 1 (its definition; no caller) |
| 17 | `fun broadcastFailure_isNotCounted`; `fun completeBroadcastBackup_endsTheStretch_andRemovesTheNotification` | `app/src/test` | 1 each |
| 18 | `.setOnlyAlertOnce(true)` | `BackupFailureNotice.kt` | 1 |

**A second line for search 2 or search 7 stops the record's close-out** (its row Z-1). Nothing between `--- other languages` and its end, nothing between `--- not touched` and its end (no approved document, no build file, none of the files of IC-3, and no existing test). Under `--- count`: 36, 18, 2 and 0 (the record's "Count A": 36, 18, 2). Under `--- changed`: the 9 lines of section 8, "Files". **`mutation-log.md`:** `41`, one line for each injection with `APPLIED M-n`, `RESTORED`, `restore-exit=0` and its `RESULT … matches` (a repeated run has a second line). **The record's close-out says 40 here; with M-41 it is 41: SC-12, ruled by 234 (1).** **Nothing of the addition to CR-026 may stand in a file under `sdlc/artifacts/design` before `I6-cr.txt` is saved:** `--- not touched` would print a line (row D13), and at I0 the blobs of C3 would differ (row D1).

**The other conditions of the record's close-out table, and whose they are:** the end gate with 0 failed tests, 1220 tests and 2 skipped, and the tool's line `RESULT run=FINAL cases=56 expected-failures=0 matches` (this step, above); the log's three lists and the 56 names (section 8); **lint**, one run of `:app:lintDebug` by the orchestrator after this gate and before the reviews, which must report nothing for `BackupFailureNotice.kt` (ruling 231 (8); not the developer's, and not part of the gate); **the device record** (section 10; the orchestrator's). **One condition does not hold as the record words it:** "nothing in the list 'Shown by no test' has got a test" and "a test of the plan that was … changed in what it asserts": N12 reads "alert once" since Amendment A1 (SC-12, ruled as option (a); the addition to CR-026 at the close words the condition anew). `I6-final.txt`: the hash; only `ok`; the numstat pairs "after T"; `1220`. The checks read the working tree; after the commit the orchestrator repeats the searches with `<end>` and runs AC-10's `git diff --name-only <start> <end>`.

### Coverage

**Counted for this plan with JaCoCo 0.8.16's own analyser** (`org.jacoco.core` and ASM 9.11.1 from the Gradle cache) on the class files that the plan's compile produced, the gate's filter applied (a class file whose name holds "Test" is left out). The same count on the class files of the last build gives `BackupWorker.kt` 262 and `DataTypePreferences.java` 163, the figures of story U-088's end gate, so the count agrees with the gate's. **Derived:** which lines the tests run.

| Package | I0 | end (I3, I6) | The files' lines (I0 → end) |
|---------|----|--------------|------------------------------|
| `service` | 1603 of 1761, 158 missed | **1687 of 1845, 158 missed** | `BackupWorker.kt` 262 → 268 (the clock, and five lines of the new `doWork` for the one that moved); `BackupFailureNotice.kt` 78, all run |
| `preferences` | 508 (or 503) of 601, 93 (or 98) missed | **533 (or 528) of 626** | `DataTypePreferences.java` 163 → 188, 9 missed as before |
| `com.zegoggles.smssync` | 22 of 29 | the same | `App.java` 20: **the gate's report holds only the nested classes of `App`** (its build file leaves `App.class` out of one class root, and the other holds test classes only: **read**, and counted), so the new line in `rescheduleJobs()` is in no counter. A1 runs it |

**How a difference is judged** (row D8). Another total for `service` or `preferences`, or another `lines=` in a `FILE` line, is a stop. `service` must miss 158 lines, `preferences` 93 or 98; fewer is no stop. **`newm` must print "none beyond the expected"**, at I3 and I6: it compares, by their text, the missed lines of the four files at the baseline and afterwards. Every new line returns normally in at least one test (the post in C2; the two catches' lines in N16 and N17; the warning of "not allowed" in N13; the `apply()` of the switch-off in A1; **derived**). No floor and no build file changes; `service` stays above 90 %, `preferences` above 84 %, against floors of 70 % and 65 %. All new test-side classes have "Test" in their names (`BackupFailureCountTest`, `BackupFailureNotificationTest`, `FailureNoticeSwitchOffTest`, `FailureTestBench`, `FailureTestAttempt`, `PostingFailsTestContext`, each with its nested classes; the file `BackupFailureTestBench.kt` has no top-level function, so no class `…Kt`): **read** in the compiled class files. The new production classes (`BackupFailureNotice`, its companion, and three synthetic classes of `BackupWorker`) have not.

## 8. The Implementation Log, the Scan, the Files

**The log** (`$W/implementation-log.md`) says: `START`, blobs, totals, coverage with the `PACKAGE` and `FILE` lines, the hash of the saved APK, the table of the 46 Gradle runs with their times and verdicts, rows that fired, **the five new preference keys by name** (`auto_backup_failing_since`, `auto_backup_failure_notified`, `backup_gone_through_at_SMS`, `backup_gone_through_at_MMS`, `backup_gone_through_at_CALLLOG`; AC-10), the 56 added tests by name, the removed ones (none), **the test-side classes and that each name holds "Test"** (section 7, "Coverage"), every test with its label and what became of it; then, in three lists:

- **Shown by a test that was seen failing:** each criterion with the runs in which its tests failed, and for each asserting line the run in which it was the first to fail (the table of section 6, with the runs as they came out).
- **Rests on a guard:** C1, C9, C10, C22, C23, C25 to C29 and A2, each with the injection under which it was seen failing. If a planned failure did not come, it stands here with its row.
- **Only read, derived, compiled or counted, and shown by no test of this story** (some of it the depth check ran in probes of its own, outside Gradle: section 13. The log may say so with that source; it is no result of the build):
  - a restore stores nothing and posts nothing; a refused permission on Android 13 and later; a process that really ends between two writes (the table of 3.3); a process that ends before the switch-off's write (3.3; the contract's limit (11)); two attempts that end at the same moment, and an attempt that ends during the settings event or during Reset (3.1); a cancel that arrives after the place has asked the job (3.1); a failure before the attempt has begun its work (2.1 (c));
  - an attempt that ended on another failure dates no kind; a kind that is switched on or off during a run (3.7);
  - the notification at API 24 and 25; a channel that does not exist;
  - what Android shows on a locked screen, after a restart, for a blocked channel or at a tap, and what it does with "alert once" at a second post under the same id (general knowledge of the platform, or read by the depth check in Android 15's class files: section 13, item 5; seen on no device; the two flags themselves are read by N11 and N12);
  - a start that the system stopped, a replaced `INCOMING` backup, a run that waited (3.7); the limits A to E of 3.8;
  - which existing tests the change reaches (section 6): shown only by the whole suite;
  - anything of the notification on a device (section 10).

**In these words, in the log and in the QA record:**

- "AC-1 to AC-3: shown by tests in which every attempt is the real worker with its type and attempt number, over a transport double, and every time comes from a clock the test sets. No test waited, and no backup ran for a day."
- "AC-1 (i): the test shows that the first failure's time is written by one commit() before the attempt returns, and that a second worker posts from it. No process was ended."
- "AC-4: the times in the text are the phone's medium date and short time; the tests tell them by the attempts' times, not by a fixed text. The attempt that posts has just dated the kinds it went through."
- "AC-5: the id, the channel, 'not ongoing' and 'alert once' are read from the posted notification, the last one as a flag. Whether a second post under the same id is silent was seen by nobody."
- "AC-6: shown for notifications that are switched off, for a blocked channel and for a notification manager that throws (a SecurityException, and another exception). A refused permission is the platform's answer to the same question and was not tested; Robolectric's answer does not follow the permission."
- "AC-7: no new test; the files are unchanged, and the existing foreground tests passed."
- "AC-11: see the device record. The notification was not seen on a device: it needs a day."
- For the working assumptions: "Built on WA-1 to WA-5 as the story has them, and on story U-088's WA-3 and WA-4 as built; none was answered by the product owner before the build." (Or what the brief says.)

Last:

```bash
grep -rnE '[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+\.[A-Za-z]{2,}|Users[/\\]|AppData' $W/implementation-log.md $E --exclude-dir=tools; echo "scan-exit=$?"     # 1 = nothing found
grep -rnE 'scan|START' $W/implementation-log.md $E --exclude-dir=tools | grep -c "implementation-log.md"     # above 0: the scan's form reads the log
grep -rc '^RESULT' $E --exclude-dir=tools | grep -vc ':0$'     # above 0: the scan's form reads the evidence too
command ls -1 $TL     # u089.py only
```

**Files.** Under `app`, 9 paths: ` M` for `App.java`, `preferences/DataTypePreferences.java`, `service/BackupWorker.kt` and `res/values/strings.xml`; `??` for `service/BackupFailureNotice.kt` and, under `app/src/test/java/com/zegoggles/smssync/`, for `FailureNoticeSwitchOffTest.kt`, `service/BackupFailureCountTest.kt`, `service/BackupFailureNotificationTest.kt` and `service/BackupFailureTestBench.kt`. Nothing under `k9mail-vendored`. **For the orchestrator's commit:** these; `$W/implementation-log.md`; `$TL/u089.py`; the evidence files `I0-{start,gate,coverage,missed}.txt`, `I1-red.txt`, `I2-rule.txt`, `I3-suite.txt`, `I3-suite-{coverage,missed,newmissed}.txt`, `pristine.txt`, `M-1.txt` to `M-41.txt`, `mutation-log.md`, `S2-check.txt`, `S3-check.txt`, `I6-gate.txt`, `I6-gate-{coverage,missed,newmissed}.txt`, `I6-cr.txt`, `I6-final.txt`. **And, for each step that was repeated, the files of its second run beside those of its first** (`…-r2…`). A first run that failed has no coverage files.

## 9. Decision Table (every row is binding; no row is a repair)

**For one Gradle run at most one of the rows D2 to D5 applies (a run that is as expected has none), and they are asked in this order.** The run's verdict is the tool's `RESULT` line (for I0: the line of `u known`); a line `BAD` of the judge belongs to a verdict `DOES NOT MATCH` and is no row of its own.

| Row | Observation | What the developer does |
|-----|-------------|-------------------------|
| D1 | At I0 or at a session's check: another HEAD than expected, another blob (the tool's included), another count, a change under `CODE` since `83d6272f`, **`29db9ff8` not an ancestor, the change record missing or not `implemented`, a document of C3 whose blob is not the one C3 names, the version line not v9, or a line before `documents-end`**, a story of C2 not `done`, another WorkManager version, a daemon `BUSY`, a line of an earlier injection without `matches`, or a sign that another work item is being built | Stop and report |
| D2 | The run's file says `refusal=YES`, or a dependency's verification fails | The session ends at once; report |
| D3 | The run's file says `lock=YES` (Robolectric could not create its lock file; class-level failures with no test case run) | Not conclusive: infrastructure. **The step's "Repeat" command of section 7, once.** A second occurrence is a stop |
| D4 | The verdict is `NOT CONCLUSIVE`: a whole-suite run (I0, I3, I6) whose only failed test is `AuthPreferencesTest.u035_oauth2User_notLoggedOut_tokensAvailableAfterMigration` with `expected: oauth2-access` and `null`, the known timing fault of BUG-039, item 11 (at I0: `u known` prints "only the known timing fault") | **The step's "Repeat" command, once:** under the name with `-r2`; the first run's files are kept and named in the log. After a repeat of I0 the baseline is `BASE=I0-r2`. A second occurrence is a stop. An injection's run cannot have this verdict: it does not execute that class |
| D5 | The verdict is `DOES NOT MATCH`, or at I0 any failed test or another total: a gate or the suite fails (a compiler or lint message included); a test that must fail passes; a guard or an existing test fails; another message or value; another number of cases | **Stop and report** the run, the test and its text. Nothing is adjusted: no test, no time, no code, no expected set; a failing existing test is never edited (AC-9). An injection is restored already (check with `u state final`); there is no repeat. The report names the text if it holds "has not ended within", "fixture:", "the turn was still taken" or `TimeoutCancellationException`, and the times if a new class took more than 60 s |
| D6 | A command of the tool other than `judge` prints `BAD` or fails (`state`, `tests`, `stub`, `rule`, `notification`, `pristine`, `inject`, `restore`, `cover`, `newmissed`) | Stop and report. Nothing else runs; never repaired by Git |
| D7 | A log without `exit=`, a run that reaches the 600000 ms, or the shell or a tool ends without a visible reason | With a fault injected first `u restore "$WORK"`, once `./gradlew --status` shows no `BUSY` daemon. Then stop, no second try, report |
| D8 | Coverage, after a run that passed: another total than section 7 states for `service` or `preferences`, another `lines=` in a `FILE` line, a missed count above the stated one, `newm` with a text beyond the expected, or a floor that fails | Stop and report. **No stop:** fewer missed lines; `preferences` with its second pair of figures |
| D9 | `sanitize.py` refuses, or the scan finds a line | Leave the file out, stop and report the line numbers |
| D10 | A test passes in one run and fails in another on the same code | Stop and report: a finding, also if a repeat would pass. The one exception is the test of row D4 |
| D11 | The same step meets row D3 or row D4 a second time | Stop and report both runs |
| D12 | The brief names no work folder | Ask; start nothing |
| D13 | **Any other difference from an "Expected" paragraph:** another numstat pair, another `lines=` in `I6-cr.txt`, a line between `--- not touched` or `--- other languages` and its end, another hash line | Stop and report |
| D14 | The product owner answers a working assumption, PO-Y or B-5 during the build otherwise than the plan builds | Stop at the end of the call in flight (restore first) and report: the plan is amended, nothing is adapted by the developer, and a correction of the change record follows the amendment |

## 10. Device (AC-11; P-6): What It Can Show and What It Cannot (the orchestrator's, after the reviews)

Inside the owner's allowance for the virtual device (decision appendix, Record 20, PO-G; ruling 196): app settings are changed through the app and put back; no system setting is changed (the clock is one), no permission is taken away, no file or stored value of the app is written from outside, nothing is uninstalled, no app data are cleared, **and the app is not force-stopped** (story U-088's check did so once by mistake). The APK is the one of I6, by its hash. `adb shell sync` and a wait before the emulator is stopped. An SMS is sent to the device as in the earlier checks.

**The notification itself cannot be made to appear inside the allowance.** It needs a stretch that began 24 hours ago or earlier. The stretch's time is a stored value of the app (not written from outside), the 24 hours are a constant that no setting reaches (IC-4, by design), and the phone's clock is a system setting. Leaving the device on for a day with the server address wrong is the only way left, and the story does not ask for it (AC-11: "the 24 hours cannot be waited for on a device"). **So the parts of AC-11 that need the notification on a screen (its text, the locked screen, the tap, that a complete backup removes it) are "not run", and AC-4 to AC-6 rest on the tests.** What the device can show is that the count begins and ends, under the real WorkManager, by the lines the app writes at level INFO (the build is the debug one; the lines are **read** in the planned code, not run).

| Step | What it shows | What it does not show |
|------|---------------|-----------------------|
| 0. Before: the app's settings are written down (the server address above all; auto backup on; the regular schedule; whether notifications are allowed is only read on the app's page of the system settings, not changed). A manual backup: "Done" | The starting point. The log has no line of this story if no stretch was stored; after an earlier failure it has "BackupWorker: a backup is complete; the count of failed automatic backups ends" | — |
| 1. In the app's settings the server address is changed to a host name that does not exist (P-6). One SMS is sent to the device. Wait for the incoming backup (its delay, one minute by default) and its retries: 30, 60, 120 and 240 s, about eight and a half minutes in all | **At the first attempt:** "BackupWorker: MailException — retrying" and, right after it, **"BackupWorker: an automatic backup failed; the day after which the owner is told begins now"**, once. At the attempts 1 to 3 the first line again and the second not (the stretch is stored). At attempt 4 "backoff cap exceeded at attempt 4" and no line of this story (the stretch is minutes old). No notification is shown, which is the rule: a short outage stays quiet | That the attempt at the cap would post after a day. Whether the line appears depends on an SMS that is not backed up yet: without one the backup connects to nothing and ends as a success |
| 2. The server address is put back and compared with the note of step 0. A manual backup | "Done" with its count; the log has "BackupWorker: backup complete, backedUp=1" and **"BackupWorker: a backup is complete; the count of failed automatic backups ends"** | That a shown notification goes away: none was shown |
| 3. A second SMS and its incoming backup, with the right address | "backup complete"; **no** line "an automatic backup failed" and no line "a backup is complete; the count …" (nothing was stored any more) | — |
| 4. The idle row and the settings | The settings read as in step 0; nothing of this story on the main screen (AC-7) | — |

**If step 1 does not behave as read** (the settings screen does not take the address, the incoming backup does not start within a few minutes, or it fails in another way than by a connection error), the step is recorded as "not run" with what was seen, the address is put back, and step 2 is still made. By reading, the change of the address has no side effect: the field is a plain text setting (`preferences.xml:22`), the certificate pin, if one is enrolled, is stored by host and is touched only by its own two settings (`AdvancedSettings.java:400-425`), and a host name that does not exist fails in `checkSettings` as a connection error (`ImapStore.checkSettings`, `K9MailTransport.java:157-170`). **Not tried.**

**The record says, in these words, if the steps 1 and 2 were run and went as the table says:** "The count's beginning and its end were seen in the log under the real WorkManager (steps 1 and 2). The notification was not seen on a device: it needs a stretch of a day, and nothing inside the allowance makes one. Its text, what the app gives a locked screen, the tap's intent and its auto-cancel flag, and its removal by a complete backup rest on the tests under Robolectric. What a locked screen shows, and that a tap removes the notification, were seen by nobody."

**If step 1 or step 2 was not run, or went otherwise,** the first sentence is left out. In its place stands, for each of the two steps, what is true of it: "Step <1 or 2> was run, and the count's <beginning or end> was seen in the log under the real WorkManager."; or "Step <1 or 2> was not run: <the reason>. The count's <beginning or end> was not seen on a device; it rests on the tests under Robolectric."; or "Step <1 or 2> went otherwise: <what was seen>." The rest stays as it is. Without step 1 the line for the end cannot come at step 2 either, unless a stretch was stored before (step 0).

## 11. Contracts and Approved Texts: CR-026, and What It Did Otherwise Than This Plan's First Text Proposed

This plan edits no approved document. **CR-026 is `implemented` at `29db9ff8`** (`sdlc/artifacts/build/change-records/CR-026-one-notification-after-a-day-of-failed-automatic-backups-before-u-089.md`; start condition C3): CNTR-MODERNIZATION-004 is v9, CNTR-MODERNIZATION-005 and DES-MODERNIZATION-005 are amended in place, and CNTR-MODERNIZATION-006 is not edited (ruling 232 (6)). **The record's words, and the contracts' words as applied, govern.** The first text of this plan proposed a new truth for each place (its rows C-1 to C-6 and X-1 to X-5). The record took each to the planned code again; its section "Against the plan's proposed texts" says what it did with each. **This section no longer holds the proposals.** It says where the record's words are other than the first text's, and what this plan does about each (Amendment A1, point 4).

**Contract gate.** The story's two contracts are `approved` (CNTR-MODERNIZATION-004 v9; CNTR-MODERNIZATION-005 v1, amended in place; **run**: their `status:` at `29db9ff8`). The story crosses one boundary that they describe: what the worker does at the end of an attempt, and what `App` does at the settings event while auto backup is off (CNTR-MODERNIZATION-004, Error Handling and Rule 4b); for a sender of the broadcast nothing observable changes (CNTR-MODERNIZATION-005). No port operation, no signature, no `BackupType`, no `SchedulerState` variant, no invariant, no result of a run and no work request changes. **Read as applied at `29db9ff8` for this amendment:** in CNTR-MODERNIZATION-004 the bullet "One notification after a day of failed automatic backups" (`:366`) in full, with its twelve limits and "What this bullet rests on"; Rule 4b (`:355`); the sentences that CR-026 changed in Rule 9, in "A message the mail server refuses", in "What the worker does when its job is cancelled" and in "Known gap" (by the record's edits G-7 to G-11, G-13 and G-14); the note of open code K-8 (`:321`); in CNTR-MODERNIZATION-005 the bracket in Error Handling (`:216-226`); the row of DES-MODERNIZATION-005 (`:399`). **The planned code contradicts no sentence of them** that was read: each was held against the code, and each comment of the code against them (section 4, "Comments"). What they state before the code exists is marked there "until story U-089 is done". **What does not fit this amended plan** is listed under "The addition to CR-026 at the close" below: the places that say "alert once" is read by no test (SC-12), and **limit (3) of the bullet, which is untrue as worded** (Amendment A2; ruling 235 (1)). The planned code does not contradict limit (3): the app tells the owner in more cases than it says.

| The first text (its row) | The record, and the contract as applied | This plan now |
|--------------------------|------------------------------------------|---------------|
| C-1: "A backup is complete when its last pass ended without a refusal and without another failure" | "did a backup and …"; "nothing to back up" is complete, and so is the one run whose second pass succeeded after a first-pass refusal; a Skip and a run that ends because auto backup is off did no backup | The head; 3.2's table; the class's comment says "the attempt did a backup, and its last pass ended …" |
| C-1: "when an attempt … returns a retry or a failure" | "An attempt of an automatic backup that began its work and is not complete is a failure"; "A failure before the attempt has begun its work is not counted; for an automatic backup only an unexpected exception could be one" (ruling 232 (4)) | **The first text said more than the code does.** 2.1, row 12 and (c); 3.2; the comments of the class and of `failed`. No test makes such a failure (section 6) |
| C-1: "A stored time that lies in the future becomes the current time" | "… at the next failure; the note stays as it is, and the day begins anew, so that a stretch which has had its notification gets no other" | 3.2, row (j); the comment in `failed`; C12 and C13 |
| C-1: "while auto backup is on" | "if auto backup is on when the attempt ends; the setting is read then, not when the attempt started or failed" | 3.1; 3.2's table; the class's comment ("when it is handed in") |
| C-1: "The worker returns the result it had" | "A `RuntimeException` thrown in the count or in the post is logged as one warning and goes no further; an `Error` of the virtual machine would leave `doWork()` from there" | 3.5; the comment of `attemptEnded` |
| C-1: "posts one notification and then notes it; while the note is stored it posts no other" | The same, with limit (4): "'Once per stretch' has two exceptions", a process that ends between the post and the note, and Reset between an attempt's read and its post. **Ruling 233 struck a third clause** (a failed write of the note), which is not in the contract | 3.3 (the process), 3.1 (Reset). **No sentence of this plan and no comment says "once" without them.** Of a failed write of the note this plan says one thing, read in the planned code: `failed` does not look at what `setFailureNotified()` returns |
| C-1a: "each write of an attempt is one commit" | Said of the stretch's time only ("one write that is finished before the attempt returns"), the one write a planned test asserts (C11) | The head and 3.3 say which write a test asserts, and that the other two are read in the planned store |
| C-1b: "private on a locked screen, with the title alone in its place" | Written as what the app asks of the platform. Added: the kinds' order, the date's form, the words "Last complete backup:", the big text, "alert once", the notification's time | 3.4. **N12 reads "alert once" since Amendment A1; the record says that no planned test does:** SC-12 |
| C-1c: the limits | Twelve limits. (11), the switch-off's later write, is the record's own; (12) is WA-5's consequence | 3.3 has the row for (11), confirmed; 3.8 says where A to D stand |
| C-2, C-3, C-6, X-1, X-3, X-4, X-5 | Taken, in the record's wording; the disconnect "with the watermarks"; X-3 with "a success no more than a failure" | Nothing to do |
| C-4 | Taken into the bracket; the sentence before the bracket stays, and the bracket says "Not met" (ruling 232 (5)) | Nothing to do |
| C-5: the design's row | Written from the planned tests' code, test by test; "planned" until the close | The row says of N12 `id, channel and "not ongoing"`: SC-12, and the list below |
| X-2: "Of a refusal in a run that the screen did not start the owner learns, after a day, only that automatic backups are failing" | **Not taken: untrue** of a backup that a broadcast started, which is such a run and is not counted. The limit says it for automatic backups, and "nothing" for a backup that a broadcast started | **The first text was wrong here** (its own test C28 says so). No sentence of this plan repeats it |
| — | O-4: a bracket in DES-MODERNIZATION-005 behind the sentence on how the worker shows a notification (ruling 232 (9)) | Not read as applied; nothing of this plan rests on it |

**For the orchestrator, from point 3 of Amendment A1.** Limit (11) is confirmed as the contract words it (3.3). The row of 3.3 has two things beyond it, both reasoned from the planned code and from what was read of the settings screen and of androidx.preference 1.1.0 (2.2), and run by nobody: (i) the stretch that was kept is forgotten after all by the next settings event that is handled while auto backup is off, by the next complete backup, or by Reset; (ii) if the write of the setting itself was lost with it, the file says "on", the old stretch goes on, and its notification is gone, so that with the note kept none comes again before a backup has been complete. **Ruled since:** both go into the addition to CR-026 at the close (ruling 234 (2)).

**Which sentences rest on a working assumption:** the record's table "The working assumptions, and where a sentence rests on one" has each sentence with its edit; section 12 of this plan has, for each assumption, the code and the tests.

**The addition to CR-026 at the close** (rulings 234 (1) and (2), 235 (2) to (4); the orchestrator's). **It may be written at any time, but nothing of it goes into a file under `sdlc/artifacts/design` before the output of I6 (`I6-cr.txt`) is saved, nor into the story's code commit:** the start check (I0) and the end check (I6) compare the documents, and the record's own condition "not touched" compares the two commits. It is applied with the close-out edits, after the story's last code commit. **Until then limit (3) of the contract's bullet stays as it is:** it stands under the bullet's mark of open code, and no step of the build rests on it.

*(A) Limit (3) is put right, and limit (1) gets the case that belongs there.* In place of "with the regular schedule "Never", a connection error and new messages every few minutes, each `INCOMING` backup is replaced (INV-1) before its retries are used up": limit C (a) of 3.8, with its figures and what they rest on. The sentence after it, that a refusal which is already known "gives up at attempt 0 and is not affected", then holds for (a). Limit C (b), the delay of 30 minutes or 1 hour that new messages put off each time, goes to limit (1), whose list has only "the schedule "Never" without new messages".

*(B) A new limit:* limit E of 3.8, a backup that finds nothing to send.

*(C) The eight places that "alert once" and the 41st injection touch* (listed by the contract verification, its section 6):

1. Search 18, its note: "no planned test reads the flag".
2. "The log": "each of the 40 injections" (the end step counts 41 lines).
3. The row for Z-3, "What must be true": "nothing in the list "Shown by no test" has got a test".
4. The same row, "What shows it": for "set to alert once (read in the code)", and the stop for a test "changed in what it asserts", which excepts C24 alone.
5. "What each sentence of the close-out rests on", the row with N12: "No planned test reads "alert once"".
6. The new text of Z-3: "the id and the channel" gets the flag, and "that the notification is set to alert once (read in the code)" leaves the list "Shown by no test".
7. The row of DES-MODERNIZATION-005 (`:399`): `id, channel and "not ongoing"`, and "that the notification is set to alert once" in its list. **Z-6 changes only the first words of that list, so this needs a close-out edit of its own.**
8. The record's script: the blobs after `close` of CNTR-MODERNIZATION-004 and DES-MODERNIZATION-005, the number of close-out edits ("9") with its conditions, and "The output". (A) and (B) change that blob of CNTR-MODERNIZATION-004 as well.

*(D) Smaller matter, each with its place in this plan:* the two things beyond limit (11) ("For the orchestrator" above; ruling 234 (2)); a cancel that arrives after the job was asked (3.1), for the bullet and for the sentence of the record's edit G-13; a process that ends between the commit of `completed` and its `cancel`, which no sentence has (3.3); the public version, which also carries the time at which it was made (3.4); a post that the system drops without an exception, which is noted (3.5), where the bullet says "if the platform refuses the post itself"; the three smaller things of 3.8 (the day also runs while nothing starts; a silent post after a Reset; the note travels with Android's own backup, for limit (8)); what the depth check read in Android 15's class files, where the bullet says "general knowledge" (section 13, item 5); and in Z-3's "In short", "nothing is posted" when the post throws: N16 and N17 compare the end, the stretch and the warnings, and that nothing was posted follows from their double, which throws.

**At the close.** The record's close-out edits Z-1 to Z-9 are the orchestrator's, after the story's last code commit, and only if its table holds. Step I6 has every condition of that table as "Expected", with the eighteen searches in the record's order; the conditions that are not the developer's (lint, the device record) are named there. The record's references to lines of this plan (`:262-285`, `:319`, `:809`, `:2042`) are those of the first text (blob `d1d6248d56e2d4e6be99c10459eea0f7049839fe`); in this text the class stands in section 3.2 and the tool in section 5.

## 12. Risks, Scope Concerns, Hand-Overs

### Risks

| # | Risk | Answer |
|---|------|--------|
| R1 | **No test of the app was run by the planner, and none by the build yet.** 45 red labels, 11 guards, the set of the run after the rule and 41 expected failing sets are derived, by the planner with a model that is the same reading written a second time. **This risk is much smaller since the plan gates** (Amendment A2; section 13): the plan review derived every set again with a model of its own, and the depth check ran the 56 tests in the three states and under all 41 injections, outside Gradle, with the results the tool holds. What is left is what a run outside Gradle does not show: Gradle's own compile, Hilt's generated code, the order and the processes of its test runs. **The first text had one wrong expected value (C24), which the model's check did not find** | Every asserting line has its own message and the tool holds the value found at it; the first difference stops the build (row D5). The code, the tests and every injected tree are compiled. Since Amendment A1 the model takes each expected value from the Kotlin text, and six checks hold each test against it (section 6); what the model finds is still one reading, and the depth check's runs are what holds it against the worker |
| R2 | The suite has one process-wide turn; a test that leaves it taken hangs later ones | The place stands behind the turn; no test starts a backup beside or inside another; every attempt has the limit of story U-088's fixture |
| R3 | N16 and N17 give the worker a context whose notification manager is a Mockito mock. Mocking a class of the platform under Robolectric is used in the project (`TokenRefresherTest` mocks the account manager, four other test classes `ContentResolver`: a search). **Closed as far as a run outside Gradle can:** the plan review ran a mock built in the same way, the depth check N16 and N17 themselves | Only these two tests depend on it; a failure of the fixture is row D5 with its text |
| R4 | N18 runs the bench at API 35. `BackupWorkerForegroundTest` runs backups there with the same harness; the depth check ran N18 at API 35 outside Gradle, and it passes | One test; a difference is row D5 |
| R5 | The 1164 existing tests were not run against the change under Gradle; what it reaches was read by a search (section 6). The depth check ran them outside Gradle: 1161 passed, 2 skipped, one failed for its set-up's sake, and does so without the change too | The whole suite at I3, before any injection; an existing test that fails is a stop, never an edit |
| R6 | The tool's judge reads Truth's text. Truth shortens two long strings where they are equal (**read** in Truth 1.4.5's class file: 20 characters of context, and only when 60 or more are hidden); the judge allows for a shortened value. Run on made-up reports by the planner, on Truth's real messages for all 184 pairs of values by the plan review, and on the reports of the depth check's runs (section 13) | A value that is shown otherwise than read makes a run "not match" although the test did as planned: row D5, and the report shows the text |
| R7 | The times in the text are written by the platform's formatter for the phone's locale; under JDK 25 its text holds a narrow no-break space. The tests never spell a date: the bench replaces a time that is written as the same call writes it by its name | If the replacement does not happen, the text test fails with the raw date in its message |
| R8 | **Lint was not run.** The post is the app's first direct `notify`, and the library marks it as needing the permission. The code has the catch that lint's rule asks for; whether the lint of this project's AGP is content was not seen (REQ-MODERNIZATION-001, AC-27) | SC-9, ruled as (b): the orchestrator runs `:app:lintDebug` once after the end gate; a finding for `BackupFailureNotice.kt` is a correction by an amendment before the commit (ruling 231 (8)) |
| R9 | The lock of `BackupFailureNotice` is held during commits and calls of the notification manager; the settings event waits for it on the main thread | Two commits and three short calls at the most; it is never held while the turn is held or across a suspension. The depth check measured the wait of the main thread on a desktop computer, while a worker's thread did nothing but the place: 35 ms at the median, 325 ms at most. `autoBackupSwitchedOff` has no `try`: an exception of its `cancel` would leave the handler of the settings event; by the depth check's reading only a system server that has ended could cause one |
| R10 | Every complete backup of every type now makes one more commit (the times of its kinds) and one call of the notification manager (the `cancel`) | Milliseconds on the worker's thread, once in an attempt |
| R11 | The notification is the only message the owner gets (what can be seen besides is that "Last item backed up" does not move), and while the note of a stretch is stored it is not posted again. After a restart of the phone or a swipe it is gone until a backup has been complete and a new day of failures has passed (the story's limit 5); the owner who misses it is not told again | The story's decision (PO-Y, "once per stretch"). The later story on the screen (PO-P) can show the stretch on the main screen: the two stored values are there for it |
| R12 | The stretch's time travels with Android's own backup to a new phone, and a wrong clock at the first failure can bring the notification at once (the story's limits 8 and 10; the note travels too: 3.8); a time in the future is the one case the code repairs | Stated limits |
| R13 | The known timing fault of one existing test meets about one whole-suite run in five; this build has three such runs (I0, I3, I6) | Row D4 and the "Repeat" command of each step; the tool gives such a run a verdict of its own, so that no other row answers it |
| R14 | The totals of "Coverage" are counted on class files of the plan's own compiler calls, not of Gradle's | The same calls give 262 and 163 lines for the two unchanged files, as Gradle's build does (**run**); another total is a stop (row D8) |
| R16 | **CR-026's close-out texts and the row of DES-MODERNIZATION-005 as applied were written from the first text of this plan.** Amendment A1 changes two things they describe: N12 reads "alert once", and there are 41 injections. Limit (3) of the bullet is untrue as worded (Amendment A2) | Ruled: SC-12 by 234 (1), limit (3) by 235 (2). One addition to the record, applied with its close-out; section 11 lists what it covers. Everything else that the record's table reads is as it was: its eighteen searches print its counts on the amended change (**run**), the 56 names and the three class counts are unchanged, and C24's correction is one the record expects |
| R15 | Story U-073 raises androidx.core and WorkManager. This story uses `NotificationManagerCompat.from(context)` taking the manager from the given context (N16, N17 rest on it), `getNotificationChannelCompat`, and the equality of two `Result.retry()` | Hand-over 5 |

### Scope concerns (options and a recommendation each; who rules)

**Ruled since the first text** (ruling 231): SC-1 to SC-3 and SC-5 to SC-7 as option (a), SC-4 as planned, SC-9 as option (b). **The product owner's, unanswered:** SC-8, SC-10 and SC-11; they stand in the contract as unanswered (ruling 232 (3)). **Ruled since Amendment A1:** SC-12, as option (a) (ruling 234 (1)). **None is open that the build has to wait for.** The rows are kept as they were put, with the ruling in the last column; SC-10 is put anew, because its first form was untrue (Amendment A2; ruling 235 (1) and (7)).

| # | Concern | Options | Recommendation | Who rules |
|---|---------|---------|----------------|-----------|
| SC-1 | **IC-2 says the place reads "not WorkManager's `Result`". The attempt's record does not say whether the attempt will be retried,** and AC-1 turns on it ("gives up") | (a) as planned: one comparison, `result == Result.retry()`, public API, no data read; (b) a field of `BackupAttempt` set at the three places that call `retryOrGiveUp` (`BW:168`, `:341`, `:532`): three more edits in story U-088's code, and the place then reads no `Result` at all | (a): one place instead of three, and IC-2's reason (the output data are restricted) is kept | **ruled, (a): ruling 231 (1)** |
| SC-2 | **A result returned while the run's job is cancelled counts for nothing, also a success** (3.1; C23, C24). AC-2 (b) says it for a failure; for a success AC-3 (a) could be read the other way ("a complete backup … removes") | (a) as planned: WorkManager does not apply such a result, the work runs again or is replaced, and the next backup that completes ends the stretch; (b) a success ends the stretch whatever the job's state: one condition less at the place for it, C24 turned round | (a): one rule for a cancelled job, and the notification never goes away for a backup that WorkManager counts as stopped | **ruled, (a): ruling 231 (2)** |
| SC-3 | **AC-1 (i) and M-9.** A test under Robolectric cannot end the process. C11 shows that the time is written by one `commit()` before the attempt returns and that a second worker posts from it. M-9 is built as "the time is written by `apply()`": a static field would leak from one test into the next of the same sandbox (not determined), and a field of the notice would be the red run again | (a) as planned; (b) no test for (i) beyond C2, and M-9 dropped with the reason | (a) | **ruled, (a): ruling 231 (3)** |
| SC-4 | **Four injections of the story's list are built in a form that the design allows.** M-12: the split of `doWork` leaves no single line that bypasses the place, so the fault is three edits that carry the broad catch's failure past it. M-16: no `Result` reaches the rule, so "every success ends the stretch" is "every attempt that did not fail, also one that did no backup". M-23: `INCOMING`'s time under a key of its own, three edits. M-30: a Skip counts as automatic, which also counts a Skip that succeeded | as planned, named | — | **ruled, as planned: ruling 231 (4)** |
| SC-5 | **56 tests, not about 30; 40 injections, not 33; 45 Gradle runs** (with Amendment A1's M-41: 41 and 46; SC-12). One case, one test (QA's finding on story U-088), and no new test without a fault of its own: M-34 (a thrown cancellation is counted), M-35 (only an automatic backup ends a stretch), M-36 (every settings event forgets), M-37 (the kinds are dated at every end), M-38 (the text names the folder), M-39 (a mutable intent), M-40 (the post's own catch is gone) | (a) as planned; (b) fewer tests with several cases each, and the lines that only pass named | (a) | **ruled, (a): ruling 231 (5)** |
| SC-6 | **No new test for the restore (AC-2 (b)) and for AC-7.** Both are "nothing changes" for files this story does not edit | (a) as planned: the end gate's numstat and search, and the existing foreground tests; (b) a restore test that asserts "no stretch, no notification": it could fail under no fault of this story | (a) | **ruled, (a): ruling 231 (6)** |
| SC-7 | **One test class stands outside `service/`:** `FailureNoticeSwitchOffTest` is in the root test package, beside `AppSettingsEventTest`, because it sets `App`'s package-private scheduler field as that test does. "Affected Code" says "under `…/service/`" | (a) as planned; (b) from `service/` with the real scheduler and the test WorkManager: more moving parts for one assertion | (a) | **ruled, (a): ruling 231 (7)** |
| SC-8 | **The text at a refusal** (3.4): by AC-4 (b) as written, the attempt that gives up on a refused SMS dates the MMS and the call log, and the notification it posts shows them with the time of that minute: "SMS not known, MMS Dec 27, 9:00 AM". True by the rule, and it can read as "the MMS were backed up a minute ago" beside "backups are failing" | (a) as the story has it; (b) the attempt that posts does not date kinds; (c) the text says it otherwise ("held back: SMS") | (a), named for the owner with WA-1 | **the product owner, with WA-1** |
| SC-9 | **REQ-MODERNIZATION-001, AC-27** asks for a lint report without `MissingPermission` for notification posting. The story's gate has no lint task, and no plan of this sprint ran lint; the project's lint has `warningsAsErrors` and a baseline of 52 entries | (a) as planned: the code in the form lint's rule asks for, lint not run, named; (b) the orchestrator runs `:app:lintDebug` once at the close, outside the developer's sessions and outside the gate, and reads only the lines of `BackupFailureNotice.kt`; a finding there is a correction before the commit | (b) | **ruled, (b): ruling 231 (8)** |
| SC-10 | **Limit C of 3.8, put right by Amendment A2.** It concerns only an owner whose regular schedule is "Never" and whose messages keep coming. **In plain words:** "You have set the regular schedule to 'Never', so the app backs up only after new messages. If the mail server cannot be reached, or refuses your messages at once, you are told after the first new message that comes a day or more after the first failure. In two cases you are not told while new messages keep coming. First: the server is so slow that each try takes more than about a minute; then the backup for the next message replaces the failing one before it gives up. Second: you have set the delay for new messages to 30 minutes or 1 hour, and the next message always comes before that time is over; then no backup starts at all. Is it enough that these two cases are written down as limits, or do you want to be told in them too?" It follows from PO-Y's "an automatic backup gives up again" and from INV-1's `REPLACE`; the story's limits do not name it, but the second case is of the kind of its limit 1 | (a) named among the limits; (b) the notification is posted at a retry too once the stretch is a day old (M-8's fault made the rule): AC-1 (h) turned round. **(b) would cure the first case only;** the second needs another way of scheduling, because there no attempt starts | (a), and the question to the owner with the option of 3.8 | **the product owner** |
| SC-11 | **The option of 3.8** (count starts, not failures), limit B (B-5) and, with it, limit E: a backup that finds nothing to send asks no server and ends the stretch (Amendment A2) | 3.8 | not built (ruling 230 (3)) | **the product owner** |
| SC-12 | **Amendment A1 lets N12 read "alert once" and adds injection M-41, as the amendment was asked to do; CR-026 and DES-MODERNIZATION-005 as applied describe the first text.** (i) The approved row of DES-MODERNIZATION-005 (`:399`) says of N12 `id, channel and "not ongoing"` and lists "that the notification is set to alert once" under "Not to be shown by any of them". (ii) CR-026's close-out: its condition for Z-3 ("nothing in the list 'Shown by no test' has got a test"; "a test of the plan that was dropped, changed in what it asserts or added stops the close-out"), the words "set to alert once (read in the code)" in the texts of Z-3 and Z-6, the note at search 18 ("no planned test reads the flag"), and "The log: … each of the 40 injections". **With this amendment these do not hold as written.** What does hold: the eighteen searches with the record's counts (**run**), the 56 names, the counts 36, 18 and 2, 1220 tests, "not touched" | (a) as amended, and the record gets an addition **before** the close that says in those places that N12 reads the flag and that the log has 41 lines (the record expects an addition at the close in any case); (b) the reading is taken out again: in F-2 the function `form` loses its second line and its comment, in F-4 N12's expected text loses ` alertsOnce=true`, M-41 goes, the counts are 40 and 45 again, and "alert once" is named among what is only read, with search 18 for it. That is a further amendment of this plan, because the tool's blobs change | (a): a flag on which the contract's limit (4) leans is then read by a test and proven by a fault, at the cost of a few words in the record. **Until the addition exists the close-out is not applied** (the record's own rule) | **ruled, (a): ruling 234 (1).** The addition is made at the close (section 11) |

**Where a working assumption decides something** (so that an answer can be followed):

| | In the code | In the tests and injections | In the contracts (CR-026's own table of the assumptions has each sentence) |
|---|-------------|-----------------------------|--------------|
| WA-1 (the text, the locked screen, the channel) | the four strings (N-3); `notification` and `text` (T-4) | N1 to N4, N9 to N12; M-19, M-25, M-32, M-38 | the bullet, "The notification" |
| WA-2 (nothing is shown while notifications are not allowed) | `mayPost` and its warning (T-3, T-4). No code for the main screen | N13 to N15, N18; M-20, M-33 | the bullet, "While the app may not post". The PO-P story: hand-over 1 |
| WA-3 (the setting "Notifications" does not control it) | no code: `Preferences.isNotificationEnabled()` still has no caller | none | the bullet: "The setting 'Notifications' … is not asked". If overruled: one condition in `mayPost`, a test, and the setting's text |
| WA-4 (a failed backup of another app raises none; a complete one ends a stretch) | `count`: the value `automatic` names two types; `completed` asks no type | C28, C33; M-22, M-35 | the bullet, (1) and (4); "Known gap"; limit (8) of the refusal's bullet; CNTR-MODERNIZATION-005's bracket |
| WA-5 (a complete backup of any type ends the stretch, a manual one too) | `count`: `if (attempt.successful)` without the type | C30, C33; M-35 (the fault is the other answer: only `INCOMING` and `REGULAR` end a stretch) | the bullet, (1) and limit (12); CNTR-MODERNIZATION-005's bracket |
| Story U-088's WA-4 (a known refusal fails at once at attempt 0) | none of this story | C17 only. The bench's failures use the attempts 1 and 4, which do not depend on it | — |
| Story U-088's WA-3 (`BROADCAST_INTENT` is a quiet backup) | none of this story | C28 gives up at attempt 4 by it | — |

### Hand-overs

1. **The later story on the screen (PO-P):** the main screen while notifications are not allowed (WA-2); the stretch on the main screen, for which `getFailingSince()` and `isFailureNotified()` are there; the setting "Notifications" without effect and its leftover strings (F-7); that a shown notification stays after Reset.
2. **BUG-032, item 4:** its AC-4 is met by this story (Q-2). Its addendum (a mark in the result when SMS were left to the next backup) is limit B's cure and is not built.
3. **BUG-051, AC-5:** its second half is met, together with story U-088. **BUG-061, item 5:** the filtered text of a failed quiet backup is still stored where nothing shows it; this story does not read it (3.4).
4. **BUG-050, item 6:** unchanged; the notification eases it.
5. **Story U-073** (the libraries): after the raise, that a failed attempt still passes the place (the story's hand-over 6) and three things this story rests on in the libraries' present versions: `NotificationManagerCompat.from(context)` takes the manager from the context it is given; `getNotificationChannelCompat` answers `null` below API 26; two `Result.retry()` are equal. And that lint's `MissingPermission` is content with the post (SC-9: the orchestrator's one run after this story's end gate says it for today's versions).
6. **BUG-039, item 10:** every new test-side class has "Test" in its name. **Item 11:** the known timing fault has a verdict of its own in this story's tool (`NOT CONCLUSIVE`), which a later tool can take.
7. **BUG-052, BUG-053, BUG-056, BUG-057:** not touched. BUG-056's limits (a backup that hangs) are limit A here: such a run tells nobody, also after this story.
8. **The product owner's open questions,** none of which blocks the build: WA-1 to WA-5; SC-8 (the text at a refusal); SC-10 (limit C, in the words of its row: the first form was untrue and had been put to the owner so, ruling 235 (7)); SC-11 (the rule that counts starts; limit A); B-5 (limit B, and with it limit E). They stand in the contract as unanswered (ruling 232 (3)), SC-10 in the untrue form until the addition to CR-026, limit E not at all.
9. **CR-026, for the orchestrator** (Amendment A1): the addition of section 11, "The addition to CR-026 at the close", with its list; nothing of it under `sdlc/artifacts/design` before `I6-cr.txt` is saved; and that the record's references to lines of this plan (`:262-285`, `:319`, `:809`, `:2042`) are those of the first text, blob `d1d6248d56e2d4e6be99c10459eea0f7049839fe`.
10. **For the next edit that makes the tool again** (Amendment A2; ruling 235 (4)). These texts of the planned code say more, or other, than is true; no behaviour depends on them, and each would change blobs, so they stay now (section 4's sentence that each new or changed comment says what the code beside it does holds but for these):
    - F-2, the comment of `FailureTestBench`: "no test can hang"; and the comment of `FailureTestAttempt`: "It ends within six times TURN_LIMIT_MS or fails the test by name". The limit ends an attempt only where it suspends (section 6).
    - F-2, the comment of `goesAtATap`, and in F-4 N11's second message: "whether a tap removes the notification". What is read is the auto-cancel flag.
    - F-3, the class's comment: "Only one test gives up at exactly 24 hours; the others take 25." C3 and C7's second stretch take 26: "25 or more".
    - F-3, C24's comment: a run cancelled during its last upload "meets no further check and returns its success". Only if the progress update behind the upload has been stored by then (2.1 (a)).
    - F-4, N16's comment: the manager "refuses the post as the platform does". The platform can also drop a post without an exception (3.5).
    - `DataTypePreferences.clearFailureStretchLater`: a process that ends before the write "keeps both in the file". Both only if the note was stored.
    - `BackupFailureNotice.notification`: a public version "that has the title and the icon alone". It has the time at which it was made too (3.4).
    - `BackupFailureNotice.failed`, a log text: "the day after which the owner is told begins now". It is written too when a stored time lay in the future while the note is stored (C13), and then nobody is told: "the count of the day begins now". The device step quotes this text.
    - `BackupWorker.doWork`: the comment on a result returned while the job is cancelled has the contract's words and may stay; the job is asked once (3.1).

## 13. What Was Tried, and What Is Not Verified

**Run, compiled or counted for this plan** (in a scratch folder outside the repository; **no Gradle, no test of the app, no device, no network**; the repository was only read):

| | What | Result |
|---|------|--------|
| Tool | **For Amendment A1, again from the start:** the tool, taken out of this plan's text by the command of step I0, applied its steps to a fresh clone of `29db9ff8` (`state start`, `tests`, `stub`, `rule`, `notification`, `state final`, `pristine`), the files F-1 to F-5 written from this plan's text; then `inject` and `restore` for each of the 41 faults | The tool's blob as stated; 121 lines `ok` up to `pristine` (with a `state` call after each step), none `BAD`; the numstat pairs of section 4; 41 times `APPLIED` and `RESTORED`; the blobs in the tool are those of the clone. An edit step called a second time ends with `BAD` and writes nothing |
| Compile, main | In each of the states `stub`, `rule` and `final`: `javac` of JDK 25 (`-Werror -Xlint:unchecked`, source and target 17) for `DataTypePreferences.java` and `App.java`; the Kotlin compiler 2.4.21 of the Gradle cache for `BackupWorker.kt` and `BackupFailureNotice.kt`; against the class files of the last build under `app/build` and `k9mail-vendored/build`, the 81 library jars the last build's lint model lists, the SDK's `android.jar` of level 37, and a generated stand-in for `R` that has the four new string ids | No error, no warning |
| Compile, tests | In each of the three states: the four new test files, against the test classes of the last build, Robolectric 4.18.1, Truth 1.4.5, Mockito 5.24.0, work-testing 2.9.1 | No error; one deprecation warning was met and is suppressed in the bench with its reason |
| Compile, injections | Each of the 41 injections applied by the tool's own lists on the complete change, the injected tree compiled (main and tests), and the pristine state put back | Each old text found once; no error; the blobs of the injected files are in the tool |
| Count | JaCoCo 0.8.16's analyser (`org.jacoco.core`, ASM 9.11.1) on the compiled classes, a class file with "Test" in its name left out; the same on the class files of the last build, and on the two unchanged files compiled by the plan's own calls | Section 7, "Coverage". The last build and the plan's own compile of the unchanged files both give 262 and 163 |
| Model | A model of the rule, of the bench and of the 56 tests (about 600 lines of Python), run for the states `stub`, `rule`, `final` and for the 41 faults. **Since Amendment A1 it takes every message and every expected value from the Kotlin tests' own text** (a reader of about 120 lines: each `@Test` function, its asserting lines in order, its attempts), and six checks hold each test against it (section 6). The first text's script looked for each value in the whole file, and found nothing wrong where C24 was | 45, 17 and 0 failing tests; the 41 sets of section 6; the six checks: 0 differences in 56 tests, 76 asserting lines and 127 attempts; **on the first text's test files the checks name C24** (three of them) and N12 (two, for the amended reader); every test fails under at least one fault; no asserting line is the first failing line of no run |
| Judge | The tool's `judge` on 16 made-up sets of result files (the first text's 13, and three for Amendment A1), written from the model's sets in the form of story U-088's evidence | `matches` for the red run as planned, for the same with every value shortened as Truth shortens, for the run after the rule (two tests end with the mocks' exceptions), for M-3 and M-38, and for a suite that passes; `DOES NOT MATCH` for another value, a guard that fails, a red test that passes, a Gradle exit that does not fit, a suite with another failed test, and a suite with the known fault and another; `NOT CONCLUSIVE` with exit 2 for a suite whose only failed test is the known one. For Amendment A1: `matches` for M-41; `DOES NOT MATCH` for the run after the rule and for the suite when C24 fails as the first text's would have. **Made-up files: no report of a real run was judged** |
| Searches | The code searches of I6, with the commands of that step, and the numstat pairs, on the fresh clone's complete change | The eighteen counts of I6's "Expected", which are those of CR-026's close-out table; nothing under "other languages" and "not touched"; 36, 18, 2 and 0. The clone holds `app/src` and `k9mail-vendored/src` only: for the documents and the build files "not touched" says nothing there |
| Class files read | `javap` on Robolectric's `ShadowNotificationManager` and `ShadowPendingIntent`; androidx.core 1.9.0's `NotificationManagerCompat`; work-runtime 2.9.1's `ListenableWorker$Result$Retry`, `ListenableWorker`, `CoroutineWorker.setProgress`; work-testing's `TestProgressUpdater`; Truth's `ComparisonFailures`. **For Amendment A1:** `ShadowNotificationManager.notify` again (it keeps a post whatever the channel or the flag "enabled" says); androidx.core 1.9.0's `NotificationCompat$Builder.setOnlyAlertOnce` and `NotificationCompatBuilder` (the flag 8 is handed to the platform's builder as the flag 16 of auto-cancel is, which N11 reads); androidx.preference 1.1.0's `Preference.persistBoolean` and `tryCommit` (an `apply()`) | 2.2, 3.1, 3.3, 3.5, section 6 and R6 |
| Shell | `bash -n` on the plan's shell blocks. **For Amendment A1:** the start checks of I0 that only read (Git and `grep`; not the tool, not Gradle), on the repository at `29db9ff8` | no syntax error; the checks print what I0 expects: two `ancestor-exit=0`, nothing changed since the code's commit, `status: implemented`, the four blobs of C3, `1`, nothing before `documents-end`, five times `status: done`, `2.9.1`, `1164` |

**Run by the plan gates on blob `e87962b8…` of this plan, whose code, tests and tool are those of this text** (Amendment A2; cited from `plan-review.md`, `contract-verification.md` and `expert-depth-check.md` of this story; not repeated by this plan's author, and **not results of the build**):

| Gate | What it ran | Result |
|------|-------------|--------|
| Depth check | **The tests of the app, with JUnit directly, outside Gradle,** in a scratch clone of `29db9ff8`: main and test files compiled against the class files of the last build, the resources linked with the four new strings, `App`'s superclass set as Hilt's build step sets it, Robolectric 4.18.1 offline. The 56 planned tests at `stub`, at `rule` and on the complete change; each of the 41 injections; the 1164 existing tests on the complete change | 45, 17 and 0 of the 56 fail, each at the line and with the value the tool holds. The tool's judge says `matches` for all 41 injections. In a first, overloaded set-up M-4, M-5 and M-6 did not match, because the limit of 60 s ran out; in the second they do. M-26 matches only if the tests are compiled again after the injection. Of the 1164: 1161 pass, 2 are skipped, `AppTest.shouldGetVersionCode` fails, because that set-up's resource package has no version code, and fails there without the change too |
| Depth check | Probes of its own: the planned rule and store over a double of the settings, in every order of four out of 26 events and in 60,000 random orders of 16; two attempts, the settings event and Reset at the same moment on several threads, with real settings; six cases with the real worker (3.8, E among them); the notification at API 24, 34, 35 and 37; WorkManager's own reckoning of the next run (3.7) | No sentence of the rule broken in 2,787,904 events. Two attempts that give up at the same moment: one post in each of 1,750 rounds; no deadlock. A process that ends was a thrown error there |
| Plan review | Truth 1.4.5 on all 184 pairs of expected and found value, and its real messages given to the tool's `judge`; a Robolectric probe of its own with a copy of the notification's code (API 29 and 35); a second model of the 56 tests; the shell blocks of section 7 with a stand-in for `./gradlew`; the compile of the three states and of all 41 injected trees | `matches` in 44 of 44 runs; the form, "may not post", the blocked channel, the mocked manager and the reset between tests as the tests expect; 187 entries, no difference; the steps, their repeats and the decision table's verdicts as written |
| Contract verification | The tool, the searches of I6 and the record's own script on a full clone, documents and build files included | As I6 expects; nothing under "other languages" and "not touched" |

**What these runs do not show:** no Gradle build and none of its tasks (Hilt's code generation, the resource compile, R8), no coverage figure, no lint, no device. They ran on a desktop computer under JDK 25. That Gradle compiles the tests again after M-26 is the depth check's statement. **No test of the app was run by the build:** it has not begun, and its runs decide.

**Not verified:**

1. **No test of the app was run by the planner, for the first text, for Amendment A1 or for Amendment A2, and none by the build.** Whether each new test passes on the complete change, fails at `stub` and at `rule` at the stated line with the stated value, and fails under each injection as stated, is derived: by reading, and by the model, which is the same reading in another form. **It was then run outside Gradle by the depth check, with the result that the tool holds (above).** Under Gradle it is not shown yet. **The first text's C24 shows what that can miss.** The new checks close the way that mistake went (an expected value that is not the model's); a value that the model finds wrongly, and the test expects as wrongly, would still pass them. The model does not run the worker: it is told what each kind of attempt leaves in the worker's record (2.1), and that is read.
2. **The fixtures.** That an attempt with a refused SMS ends in a retry at attempt 1 and in a failure at attempt 4, that a `REGULAR` attempt the server takes ends in success, that a Skip fails with a `SecurityException` of the SMS provider, that a run cancelled during its one upload returns its success, and that a refused login in a cancelled run returns its failure: each traced in `BackupWorker.kt` and in story U-088's fixtures, none run by the planner; the depth check's runs of the 56 tests met all of them, outside Gradle. The bench checks each end and fails with "fixture: …" if one is otherwise.
3. **Robolectric.** That each test has settings of its own and that the notification manager's state is put back between tests (read for the manager; the settings rest on the existing tests' practice); that a Mockito mock of `NotificationManager` works under it (R3); the bench at API 35 (R4). The plan review's probe and the depth check's runs found all of this as expected, outside Gradle.
4. **The existing 1164 tests against the change, under Gradle** (R5). Outside Gradle: above.
5. **The platform. Nothing of it was seen on a device.** *Read by the depth check in the class files of Android 15, and of no other level:* `areNotificationsEnabled()` asks for the permission to post, and "refused" and "never asked" give the same answer; a channel that the owner has blocked stays blocked although `App` creates it at each start; a post for a channel that does not exist is dropped with a log line, and the app gets no exception; a second post under an id that is still shown makes no sound if it is set to alert once; a tap removes a notification that has the auto-cancel flag; an `apply()` changes the memory at once and queues the write, a `commit()` writes the whole memory (3.3). *General knowledge, read in no class file:* what a locked screen shows; that a notification outlives the process and not a restart; that a post is dropped in silence when notifications are switched off, or the channel is blocked, between the question and the post; that the platform's builder keeps the flag that the support library hands it.
6. **Lint** (R8, SC-9), and the four strings without translations (the project's lint file sets `MissingTranslation` to `ignore`: read).
7. **Two attempts that end at the same time; an attempt that ends during the settings event or during Reset; a process that ends between two writes, or after the switch-off's `apply()` and before the file is written:** reasoned from the order of the statements and the two locks (3.1, 3.3). No test has two threads, and none ends a process. The depth check ran the first two with several threads in a probe outside Gradle, and found what 3.1 says; the ends of a process it ran as thrown errors. **Also reasoned only, and run by nobody:** a cancel that arrives between the place's one question to the job and the return of `doWork` (the result is then counted although WorkManager does not apply it), and two attempts that are counted in the other order than they ended (3.1).
8. **An exception thrown between the end of a pass and the return of its success** (2.1): the rule would take such an attempt for complete. Read: the three calls there catch or "do not throw".
9. **WorkManager's side:** what it does with the result of a stopped run, with a failed periodic work and with the attempt count: read by story U-088's reviews and by the depth check in 2.9.1's class files, not again here. Its reckoning of the next run was run by the depth check outside the app, and read for Amendment A2 (3.7). A stop, a `REPLACE` and a period under the real WorkManager were run by nobody.
10. **The device step:** the server address of P-6 was read, not tried; the log lines are those of the planned code.
11. **The approved corpus was not read in full.** Read in full: the story, with rulings 230 to 233 (for Amendment A2: its limits, obligations and assumptions, and rulings 230 to 235); CNTR-MODERNIZATION-004 at `839f90fb` (v8), and for Amendment A1 the places that CR-026 changed, as applied at `29db9ff8` (section 11 names them; the changelog entry of v9 and the Notes were not read again). **CR-026 was read in part** (1512 lines): "How the edits are written", "Against the plan's proposed texts", the two tables of the assumptions and of the limits (`:173-257`); the edits G-7 to G-11, G-13 and G-14; the close-out's head, its searches, its table and "What each sentence of the close-out rests on" (`:553-633`); its Scope Concerns; every line that names "alert once" (a search). Not read: its review rounds, its script, the texts of the close-out edits Z-1 to Z-9, and O-1, O-3 and O-4. Read in the parts named: CNTR-MODERNIZATION-005 (head, Versioning, Error Handling), CNTR-MODERNIZATION-006 (`:180-192`), DES-MODERNIZATION-005 (Design Validation; a search for "notif"), REQ-MODERNIZATION-001 (the lines on the notification permission and on lint, by a search), REQ-MODERNIZATION-020 (by a search for Reset). **Not read:** the other 25 requirement files and 13 design documents of the domain, CNTR-MODERNIZATION-001 to -003, -007 and -008. A search for "notif" over the requirements found eight files; the hits of the five requirement files were read (the progress notifications, the permission, and two sentences that keep the notification behaviour through another story's change), and none says that the app posts no other notification; the three epics were not opened. No requirement of `type: standard` exists in the workspace (searched). The decision appendix was read for PO-G only; BUG-032, BUG-050, BUG-051, BUG-061 and the review of the two stories were not opened: what this plan says of them is the story's. **For Amendment A2** nothing more of the corpus was read than the bullet of CNTR-MODERNIZATION-004 and, by a search, the places of CR-026 that section 11 lists; the list itself is the contract verification's.
12. **Story U-088's plan, tool, log and gate artifacts** were read for their form and their lessons (the plan's head and amendments, its sections 1 and 7 to 15; the tool's frame; the gates' findings by their headings), not in full.

## 14. Criteria, Test Strategy, Quality

### Acceptance Criteria Mapping

| Criterion | Where | Kind |
|-----------|-------|------|
| AC-1 | `count`, `completed`, `failed` (R-8, T-2, T-3); C1 to C15; M-1 to M-10, M-23, M-28, M-29 | derived; run outside Gradle by the depth check; to be seen failing at I1 or under its injection |
| AC-2 | the place (R-3), `count`; C16 to C29; M-11 to M-14, M-22, M-28, M-30, M-34 | derived; run outside Gradle by the depth check |
| AC-3 | `completed`, `autoBackupSwitchedOff` (R-7), `App` (R-11), `clearLastSyncData` (R-9); C30 to C36, N8, A1, A2; M-7, M-15 to M-17, M-24, M-29, M-35, M-36 | derived; run outside Gradle by the depth check |
| AC-4 | `text`, the dating of the kinds (T-2, T-4), the strings (N-3); N1 to N9; M-18, M-25, M-31, M-32, M-37, M-38 | derived; run outside Gradle by the depth check |
| AC-5 | `notification` (T-4); N10 to N12; M-19, M-26, M-27, M-39, M-41 | derived; run outside Gradle by the depth check |
| AC-6 | `mayPost`, the two catches (T-1, T-3, T-4); N13 to N18; M-20, M-21, M-33, M-40 | derived; run outside Gradle by the depth check; the permission itself: read by it in Android 15's class files |
| AC-7 | no code; section 6 | read |
| AC-8 | the clock (N-1); sections 6 and 7 | — |
| AC-9 | section 6, "Existing tests" | read; run outside Gradle by the depth check |
| AC-10 | I0, I6; section 8 | — |
| AC-11 | section 10 | the orchestrator's |
| IC-1 to IC-4 | 3.1, 3.6; section 4; `I6-cr.txt` | traced, compiled, searched |
| IC-5 | section 11 | by CR-026, implemented at `29db9ff8` |

### Test Strategy

Unit tests under Robolectric only, as the story asks: the real worker over doubles of the mail server and of the phone's providers, a clock that is handed in, Robolectric's notification manager for what is shown, and the real `App` for the settings event. One case, one test; one asserting line, one message; a text that names what was found. Three runs before any fault (`stub`, `rule`, the suite on the complete change), then one fault at a time with its whole expected set. No test with two threads, with sockets or with waiting. What tests cannot show here is named in section 13 and goes to the device step and to the change record's "what nobody ran".

### Quality Attribute Coverage (ISO/IEC 25010)

| Characteristic | Finding |
|----------------|---------|
| Functional Suitability | The owner gets one notification when automatic backups have failed for a day, and none for a short outage; it goes away when a backup is complete again. The rule counts failed attempts that return a result: attempts that are stopped or hang and a backup that cannot read the phone's messages are not reported; with the regular schedule "Never" and messages that keep coming, neither are slow attempts that are replaced before they give up, nor a backup whose start a long delay puts off each time; and a backup that finds nothing to send ends the stretch without asking the server (3.8), beside the story's ten limits |
| Performance Efficiency | At the end of every attempt: one lock and a few reads of settings that are held in memory; at most two commits. A complete backup adds one commit (the times), a second one if a stretch was stored, and one call of the notification manager. An attempt of any type that gave up on nothing but refusals adds one commit with the times of the kinds it went through, if there is one. A failed automatic attempt adds one commit if it begins the stretch or finds its time in the future; the attempt that posts reads each kind's switch and time as well, makes three calls of the notification manager and adds the commit of the note. Nothing runs between attempts: no new work, no alarm, no schedule |
| Compatibility | No stored value of today changes; five new keys, absent after an update. No port operation, work request, unique name, permission, channel or setting is added. The worker's results are the same. The progress notifications keep their ids 1 and 2. The notification's intent is the one the progress notification already uses |
| Usability | A fixed English title and text with the last time of each kind in the phone's own date format; other languages fall back to English. It says what to do, not why (the reason needs a manual backup). While the note of a stretch is stored it does not come again, also not after a swipe or a restart (the two exceptions: the contract's limit (4)). While the app may not post, nothing tells the owner (WA-2). At a refusal the other kinds show the time of the attempt that posted (SC-8) |
| Reliability | Every result of `doWork` passes one place by construction; a cancelled run counts for nothing. No `RuntimeException` of the count or the post changes a backup's result: it ends in a warning. An `Error` of the virtual machine would leave `doWork` from there as from any other place. A cancel that arrives after the place has asked the job is not seen (3.1). The stretch outlives the process (a commit before the attempt returns); a process that ends between the post and the note brings one more post at the next attempt that gives up, and loses none. The switch-off's forgetting is written to the file a moment later: a process that ends in between keeps the old stretch (the contract's limit (11)). Two attempts that end together, and the settings event, are kept apart by one lock; Reset by the store's own lock and the rule that the note is written only while the stretch is stored |
| Security | The notification holds four fixed strings, the names of the kinds and times: nothing of the server, a folder, the account or a message, and the function that writes it is not given the attempt. For a locked screen that hides private content the app gives a version with the title, the icon and the time at which it was made; what is shown there is the platform's and its settings'. The intent is explicit, immutable, without extras. No new permission, no exported component, no new stored secret: the five keys hold two times, three times and a flag. The log lines of the count name no kind, address or text. The server's filtered text of a failed quiet backup is still stored by WorkManager where nothing shows it (BUG-061), and this story does not read it. A mail server can make every backup fail and so bring the one notification, which is what it is for |
| Maintainability | One class holds the rule and the notification; the store only stores. The place is five lines, and the old body of `doWork` is unchanged but for its head. The tests name states in words; the tool holds every edit, every state's blobs and every expected set. Three older comments are corrected where this story or ruling 228 (1) makes them untrue |
| Portability | Plain Kotlin and Java at every supported level (API 24 to 37). The channel is asked through the support library, which answers "no channel" below API 26; the permission's effect from API 33 on comes with the platform's own answer. The depth check ran the notification at API 24, 34, 35 and 37 outside Gradle; no other level below 29 was run |

## 15. Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| Story U-089 | `sdlc/artifacts/build/sprints/sprint-025/U-089-the-owner-is-told-when-automatic-backups-have-failed-for-about-a-day.md` | In full: decisions, criteria, start conditions, facts, limits, obligations, assumptions, "For the change record", ruling 230, the three addenda |
| CNTR-MODERNIZATION-004 v8, and v9 as applied | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` | v8 at `839f90fb` in full (499 lines): the port, the invariants, Rules 1 to 9, Error Handling, the known gap, versions and notes. **v9 at `29db9ff8`** (507 lines; blob `3ebbbe87…`): the bullet "One notification after a day of failed automatic backups" (`:366`) in full, Rule 4b (`:355`), the note of open code (`:321`), its status and version line |
| CR-026 | `sdlc/artifacts/build/change-records/CR-026-one-notification-after-a-day-of-failed-automatic-backups-before-u-089.md` | Its status; `:173-257` (how the edits are written; "Against the plan's proposed texts"; the assumptions; the limits); the edits G-7 to G-11, G-13, G-14; `:553-633` (the close-out's searches, its table, what each sentence rests on); its Scope Concerns; a search for "alert once" |
| Rulings 231, 232 and 233 | the story's "Implementation Notes" | In full: the plan's scope concerns ruled; C24; limit (11); the struck clause on a failed write of the note |
| Rulings 234 and 235 (for Amendment A2) | the same | In full: SC-12; the addition to CR-026; limit C; limit E; how the gates' findings are taken |
| The three gate artifacts of this story, first round (for Amendment A2) | `sdlc/artifacts/build/sprints/sprint-025/U-089/contract-verification.md`, `plan-review.md`, `expert-depth-check.md` | In full: every finding, and what each gate ran |
| For Amendment A2, read for limits C and E: `WorkManagerScheduler.kt` (`:86-330`, `:494-504`), `BackupTriggerWorker.kt`, `WorkerRetry.kt`, `BackupWorker.kt` (`:118-350`, `:375-482`, `:840-887`), `BulkFetcher.java`, `BackupItemsFetcher.java` (`:310-335`), `App.java` (`:371-386`), `Defaults.java`, `arrays.xml` (`:74-106`), `backup_descriptor.xml`, `AndroidManifest.xml` (`:84-101`) | `app/src/main/` | Who enqueues `INCOMING`, when, and what a backup without anything to send does |
| `ImapConnection.java` (`:100-150`, `:190-240`, `:805-905`), `ImapStore.java` (`:320-330`), `RemoteStore.java` (`:20-21`) (for Amendment A2) | `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/` | How long an attempt can last |
| CNTR-MODERNIZATION-005 v1 | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-005-backup-broadcast.md` | Head, Versioning, Error Handling (`:1-30`, `:150-232`) at `839f90fb`; as applied at `29db9ff8` (blob `dc4d4fa2…`) its status and Error Handling with the bracket (`:210-226`) |
| CNTR-MODERNIZATION-006 | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-006-sync-state-repository.md` | `:180-192`: "Automatic backups are not shown" |
| DES-MODERNIZATION-005 | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-005-workmanager-scheduler-design.md` | Design Validation (`:376-410`) and a search for "notif" at `839f90fb`; as applied at `29db9ff8` (blob `dfd37397…`) its status and the row "One notification after a day of failed automatic backups" (`:399`) in full |
| REQ-MODERNIZATION-001, -020 and three more | `sdlc/artifacts/requirements/modernization/REQ-MODERNIZATION-001-restore-play-store-eligibility.md` and others | By a search: the notification permission, its request, the lint criterion AC-27; Reset in REQ-MODERNIZATION-020 |
| CR-025 | `sdlc/artifacts/build/change-records/CR-025-a-refused-message-holds-back-only-its-own-kind-before-u-088.md` | Its status only |
| The decision appendix | `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md` | PO-G (the allowance for the virtual device), by a search |
| Story U-088's plan, with its Amendments A1 and A2 | `sdlc/artifacts/build/sprints/sprint-025/U-088/plan.md` | The form; what its first text got wrong; sections 1 and 7 to 15 |
| Story U-088's tool | `sdlc/artifacts/build/sprints/sprint-025/U-088/evidence/tools/u088.py` | The frame of this plan's tool |
| Story U-088's gate artifacts, device record and end evidence | `sdlc/artifacts/build/sprints/sprint-025/U-088/plan-review.md`, `contract-verification.md`, `expert-depth-check.md` (their findings by headings), `evidence/device-check.txt`, `evidence/I1-red.txt`, `evidence/I6-gate.txt`, `I6-gate-coverage.txt`, `I6-gate-missed.txt`, `I6-final.txt` | What the gates look for; the judge's output; the figures at this story's start |
| The framework's plan template and report standard | the plugin's `templates/build-artifacts/build-plan.md`, `knowledge/standards/phase-completion-report.md` | The required parts |
| `BackupWorker.kt`, `WorkerCancellation.kt`, `BackupTurn.kt`, `WorkerRetry.kt`, `BackupCursors.java`, `BulkFetcher.java`, `BackupType.java` | `app/src/main/java/com/zegoggles/smssync/service/` | In full: every end of `doWork`, the attempt's record, the turn, the cap |
| `BackupItemsFetcher.java` (`:70-100`, `:186-200`, `:300-442`), `BackupConfig.java` (`:48-58`) | the same folder | A failed query; Skip; the second pass's kinds |
| `DataTypePreferences.java`, `App.java`, `FlowCollectHelper.kt`, `mail/DataType.java` | `app/src/main/java/com/zegoggles/smssync/` | In full: the marks, Reset, the channel, the settings event |
| For Amendment A1, read again: `BackupWorker.kt` (`:120-348`, `:380-546`, `:600-690`, `:836-887`), `WorkerRetry.kt`, `RetryCapFixtures.kt` (`:15-45`), `LateVisibleSmsFixtures.kt` (`:367-388`), `App.java` (`:371-386`), `activity/fragments/SMSBackupPreferenceFragment.java` (`:18-51`); by a search: the writes of `DataTypePreferences.java` and `Preferences.java`, the callers of the settings event, `BackupType.isBackground`, the kinds' defaults and names | `app/src/` | The fixtures' ends and the store's writes, for the second reading of the expected values; the switch-off's path, for limit (11) |
| `scheduler/WorkManagerScheduler.kt`, `worker/BackupTriggerWorker.kt`, `receiver/BackupBroadcastReceiver.java` | the same | In full: the work requests, `REPLACE`, the broadcast |
| `Preferences.java` (`:60-125`, `:190-262`), `MainActivity.java` (`:155-166`, `:505-545`), `StatusPreference.java` (`:370-395`), `MainSettings.java` (`:60-110`), `AdvancedSettings.java` (`:400-445`), `K9MailTransport.java` (`:157-170`), `strings.xml` (`:44-68`, the kinds' names), `arrays.xml` (`:70-108`), `Defaults.java`, `preferences.xml` (`:262-274`), `backup_descriptor.xml`, `app/lint.xml`, `app/build.gradle` (dependencies, lint, the coverage block) | `app/` | The setting, the permission's request, the date on the idle row, Reset, the server address, the gate's filter and floors |
| `RefusedBackupResultTest.kt`, `BackupTurnFixtures.kt`, `LateVisibleSmsFixtures.kt`, `RetryCapFixtures.kt`, `WorkerLogs.kt`, `AutoBackupOffRunTest.kt`, `AppSettingsEventTest.java` (in full); `BackupWorkerForegroundTest.kt` (`:1-226`, `:440-500`), `SmsProviderFaults.kt` (`:1-60`), `SmsBackupRecordSizeTest.kt`, `UpgradeSeedLockTest.kt`, `LateVisibleSmsBackupTest.kt`, `LateVisibleSmsSkipResetRestoreTest.kt`, `LateVisibleSmsOverlapAndGuardsTest.kt`, `TokenRefresherTest.java` (in part); searches over `app/src/test` for commits, log lines and settings that tests read | `app/src/test/java/com/zegoggles/smssync/` | The fixtures the new tests use; what the change reaches |
| `robolectric.properties` | `app/src/test/resources/` | The API level of the tests |
| Class files of Robolectric 4.18.1, androidx.core 1.9.0, androidx.preference 1.1.0, work-runtime and work-testing 2.9.1, Truth 1.4.5; the class files of the last build; JaCoCo 0.8.16 and ASM 9.11.1; the Kotlin compiler 2.4.21 | the Gradle cache; `app/build`, `k9mail-vendored/build` | The reads of section 13, the compiles and the count. For Amendment A2, again: `CoroutineWorker.setProgress` and `WorkSpec.calculateNextRunTime` (work-runtime 2.9.1), the constructor of `NotificationCompat.Builder` (androidx.core 1.9.0) |

## Verdict

**PASS,** for a build that starts at the commit which holds this amended plan, on the code of `83d6272f`, with CR-026 implemented at `29db9ff8`. The story's start condition 2 holds as ruling 230 (1) reads it: the worker's record of an attempt has the five things the story needs, read in the code at HEAD, and no criterion had to be adapted. The two contracts of the story are approved, CNTR-MODERNIZATION-004 as v9, and the planned code contradicts no sentence of them that was read as applied; where the first text of this plan said more or other than the contract's bullet, in its sentences and in the comments of the planned code, it is corrected (Amendment A1; section 4 has each comment, section 11 each row). The one place, the rule, the store, the notification and the check "may the app post" are given as code that compiles; every edit is applied by the plan's own tool, whose blobs come from a fresh clone of `29db9ff8`; every one of the 41 injections applies and compiles. **The first text had one test with a wrong expected value (C24); it is corrected, and every expected value was read again and is now held against the model test by test.** The 45 red labels, the set of the run after the rule and the 41 expected failing sets are derived, by reading and by a model of the rule, **and were run outside Gradle by the depth check, with the results the tool holds** (Amendment A2). **What the plan still does not have is a run under Gradle:** no test of the app was run by the build, there is no coverage figure and no lint, and nothing was seen on a device; the decision table stops the build at the first difference. **What the rule does not report is named in plain words** (attempts that are stopped or hang; a backup that cannot read the phone's messages; with the regular schedule "Never" and messages that keep coming, slow attempts that are replaced before they give up and a long delay that is put off each time; a backup that finds nothing to send and so ends the stretch), with the rule that counts starts as an option that is not built; these, PO-Y, B-5 and the working assumptions are the product owner's. **The first round of the plan gates found one sentence untrue, limit C; Amendment A2 puts it right here, and the addition to CR-026 will do so in the contract at the close** (ruling 235 (2)). Of the twelve scope concerns nine are ruled (rulings 231 and 234 (1)) and three are the product owner's and unanswered. None is open that the build has to wait for.

## Phase Completion Report
---
story_id: "U-089"
phase: "planning"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-089/plan.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "Amendment A2 (2026-12-26), in place, after the first round of the plan gates on blob e87962b8 (contract verification PASS, plan review PASS, depth check FAIL on the sentence B-1), at HEAD 29db9ff8; ruling 235. Words only: no code, test, injection, edit, tool text or blob changes; the tool's blob is ef85fc3d as before; 56 tests (45 red, 11 guards; 1164 becomes 1220), 41 injections, 46 Gradle runs in three sessions (17, 17, 12). (1) Limit C put right in 3.7, 3.8, SC-10 and every other place: with the default delay a backup gives up about 510 s and its attempts' time after its trigger, before the next trigger at 900 s; what is left, only with the regular schedule Never and messages that keep coming, is slow attempts (about 78 s or more each, 54 s with a delay of 3 minutes) and a delay of 30 minutes or 1 hour that each trigger puts off, so that no backup starts. (2) New limit E: a backup that finds nothing to send asks no server and ends the stretch; to the product owner with B-5. (3) The other findings of the three gates taken as text, or named with the reason; what needs the tool is in hand-over 10. (4) Section 11 lists what the addition to CR-026 at the close covers; nothing of it under sdlc/artifacts/design before I6-cr.txt is saved; the contract's limit (3) stays untrue as worded until then (ruling 235 (2)). (5) Section 13 and the head cite what the gates ran: the depth check ran the 56 tests in three states, all 41 injections and the 1164 existing tests outside Gradle, with the results the tool holds. No test of the app was run by the build or by the planner; no Gradle, no coverage, no lint, no device. Scope concerns: SC-1 to SC-7, SC-9 and SC-12 ruled; SC-8, SC-10 and SC-11 are the product owner's."
---
