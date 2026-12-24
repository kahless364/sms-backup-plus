---
artifact_type: gate-report
story_id: "U-084"
gate_id: "plan-review"
checkpoint: "plan-gate"
subject: "sdlc/artifacts/build/sprints/sprint-025/U-084/plan.md (iteration 1 with Amendments A1 to A7, working tree, blob b0d21d2c123489ecf0b3103667af214d59097408)"
verdict: "PASS"
agent: "Solution Architect (separate reviewer instance)"
reviewed_at_commit: "1c35323b"
blockers: 0
observations: 14
---

# Plan Review: U-084 — Amendment A7

## 1. Verdict

**PASS. No blocker; three Shoulds, seven Coulds, four observations.** The three Shoulds are wording only: two sentences of the document corrections that the code contradicts, one runtime claim that says more than its test shows, and the owner's advice. No edit, test, injection or tool has to change for them.

- **The two new tests are sound.** Each fails for the right reason under its injection, in bounded time, and cannot pass by timing.
- **The replay has no mismatch:** seven end blobs, F-1, both tools, all 28 injected blobs, and both corrected documents.
- **No existing test should stop the build** at I2 or I3, as far as reading can show.
- **No escape-hatch reason is untrue.**
- **No contract is touched.** The edits change no port, scheduler, preference key or stored format.

"Observations" in the front matter counts every finding below that is not a blocker.

## 2. Findings

### Should

**S-1. Two sentences of the merged design corrections are not true of the code.** Place: 10.2, C-6 (lines 2605-2607), C-9 (line 2642), and the sentence on the merge (line 2528).
- C-6 says of the three log lines: "such a line means that an SMS query failed". `error querying DB` is written by `performQuery`, which the MMS and call-log queries use too.
- C-9 says "a run whose query failed is excluded by (iv)". A **forward** SMS query that returns no cursor logs nothing: `performQuery` writes the line only `if (e.getCause() != null)`. Such a run also ends in `nothing to backup`, and (iv) does not catch it.
- *On ruling 174, SC-13:* the merge itself is right. Only its premise that (iv) excludes every failed query is too wide.
- *Fix:* C-6: "such a line means that a query failed (the last one also for MMS or the call log)". C-9: "a run that **logs** a failed query is excluded by (iv); a forward query that returns no cursor leaves no line and looks the same as nothing found". Change line 2528 to match. The end blob of the design (`b3657378…`) then changes.

**S-2. Claim C8 says more than its probe shows.** Place: 11a, table row C8 (line 2853) and the skeleton (line 2912).
- The claim: the SMS above the raise goes first "and then the oldest of the others, with a per-run limit of 2 **and without a limit**".
- `uploadStops_smsAboveTheRaiseWentFirst` is the only test without a limit. It has one other SMS, and the upload stops before it. It shows that the SMS above the raise goes first, and that the next backup uploads the other one. It shows no order among the others.
- *Fix:* "With a limit of 2 the SMS above the raise is uploaded first and then the oldest of the others; without a limit the SMS above the raise is uploaded first, and when the upload stops after it, the next backup uploads the other one."

**S-3. The owner's advice leaves out two things he will meet.** Place: 10.4 (lines 2695-2696).
- *Too mild:* for a restore beside the unseen automatic backup it names only a duplicate. Without a limit, kind B, and C together with D, are possible there as well (2.5), so an SMS can also be missed.
- *What he will see:* he is told to press Backup and "wait until it is done". Today the screen then says that there were no items to back up, after every successful backup (BUG-045). A backup that could not read the SMS store also ends as "Done" (ruling 92), and then "no SMS is waiting" does not hold.
- *Fix:* after "a message can then land in the mailbox twice" add "or, very rarely, be missed as described above". After "wait until it is done" add "(the screen says 'Done'; the line about no items is wrong at present)".
- *Also useful:* "Reset while no backup runs" needs the same warning about an unseen run. It now stands only in the note below the text, which the owner does not read.

### Could

- **C-1. Damaged characters.** 10.1, line 2511: the four short blobs read `24f280d0â€¦` and so on. It is the only such line and it is new in A7. Write `…`.
- **C-2. I2 can pass without its regression set.** Section 4, I2 (line 2182), and `check PART1`. With results of the new class only, the tool prints `other classes=0`, `matches`. The plan records the 54 classes and 578 tests but does not judge them. I3 demands exactly 1017 and 2, so nothing can slip through the session. *Fix, text only:* "fewer than 578 tests is row D7".
- **C-3. A misleading reason in T-2.** If the failing set matches but Gradle ended with 0, the script rightly says `not conclusive`, but gives "the failing set or a reason does not match". The log line above shows `Gradle exit=0`. One sentence in D10 is enough; a new blob for T-2 is not worth it.
- **C-4. How to read the old texts of 10.2.** C-2, C-6, C-7, C-8 and C-9 end in the middle of a line. They are found only if the last line end of the block is left off. Say so in 10.1 ("How to apply").
- **C-5. The rule for the documents is not where the developer looks.** That nothing of 10.2 and 10.3 may be in the tree stands in 10.1 and is checked at I6. Add to the constraints of section 11: "No change under `sdlc/artifacts/design` or `sdlc/artifacts/requirements`."
- **C-6. "Not claimed" (11a, lines 2862 and 2866).** For four of the five writing methods U-070's `recordLock_twoThreadsWithSeparatePreferences_everyEntryIsKept` does show with two threads that no entry is lost; only Skip, the list and the sets are purely read. Name it. Also add the statement of 2.2 that no deadlock is possible: it is a runtime statement, it is read, and it is in neither list.
- **C-7. Claim C11 (line 2856, skeleton line 2925).** "When the forward query throws" holds for an exception the fetch passes on; the test uses `IllegalStateException`. After an `SQLiteException` the fetch goes on with an empty cursor. Add "with an exception the fetch does not tolerate".

### Observations

- **O-1.** SC-12 and SC-13 still say "To be ruled" and "To be confirmed", and the verdict says SC-12 to SC-14 wait. Ruling 174 has decided the first two.
- **O-2.** The story's note on hand-overs still says "eight corrections of design D14 and a dated note"; it is now ten and two. 10.4 has no replacement for that bullet.
- **O-3.** The advice does not say that another app can start a backup while auto backup is off, if that setting is on. 2.5 says it.
- **O-4.** Nothing has run on Robolectric yet. `lookDuringAWrite_…` runs its real steps for the first time at I2, as D7 says.

## 3. The two new tests

### `lookDuringAWrite_waitsForItsEntry`, M-G20

| Question | Answer |
|---|---|
| Kind of lock | `synchronized` on one static `Object` in `DataTypePreferences`. A waiting thread is `BLOCKED`; that is the right state to look for |
| How the look meets a write | `recordRestoredSms` reads the watermark inside the lock and before it tells anybody. The wrapper starts the look at that read. The constructors read no watermark, so the hook cannot fire early |
| Is the arrival verified? | **Yes.** `startAndWait` returns only if the thread has ended or was `BLOCKED` at 50 looks in a row; otherwise the test fails with its own message |
| Too early or too late | Too early: the look has seen 0 entries, and the test wants 1. Too late: it is never taken for "kept out" |
| Bounds | 3000 looks of 10 ms, 60 s for the end, a daemon thread |
| Without the lock | The look ends at once with 0 entries: a failed assertion with the label the tool expects. No hang, no pass by timing |
| Slow machine | It only takes longer. For a wrong pass under M-G20 the look would have to be blocked by some other lock for half a second; the injection would then end `survived` and be seen |
| Claim C6 | Says what is observed, for one order |
| M-G20 | Takes the lock from the copy only. Set: this test alone; the others look on the thread that writes |

**The code review's two methods** (`beginSmsSelection`, `raiseSmsWatermark`) are the right ones for "one hold, not two". The next line of the plan adds the five writing methods, `tellSelectionsAndPrune` and `close()`. The reason given is true: with two holds the other thread gets in between only by chance, and no hook of a test lies between them.

### `forwardQueryThrows_windowCursorClosed`, M-G19

- It reaches QA's order: seed query, window query with a watched cursor, then the forward query throws. `queryOrFail` catches only `SQLiteException` and `NullPointerException`, so the exception reaches the `catch` with `forward == null`.
- At the start it passes for the right reason: U-082's `catch` closes the window cursor.
- M-G19 closes it only if there is a forward cursor. That is QA's fault, and only this test looks at the cursor. Set: this test alone.

## 4. Existing tests

Searched at `1c35323b`: every read or write of a watermark, every use of a limit, every reading of log text, every mock of the preferences.

| Risk | Tests looked at | Result |
|---|---|---|
| Watermark goes **down** | `ac11_skip_stillSetsTheWatermarkOutright`, Skip in `SmsProviderFaultsTest` (to -1), `ac13_reset_…`, the restore tests of `LateVisibleSmsSkipResetRestoreTest` | Safe. Skip and Reset still write outright. No test expects a restore to lower it |
| Rows per run with a limit | `widenedLimit_…`, `rejectedRowAboveTheWatermark_…`, `equalDatesSplitByTheLimit_…`, `ac2a`, `ac2b` (MMS gets `LIMIT 2`), `ac2c`, `ac15_firstRun_…`, `ac21_…`, `BackupItemsFetcherTest` | Safe. The first is the nearest: its second run now has no `LIMIT`, skips two rows and uploads the same one |
| Log lines | `ac22_…`, `hasDebugLine` in the foreground tests, the exact lines of the retry and cancel tests | Safe. No test reads the changed line; `ac22` finds only dates in the new one |
| Query texts | `BackupQueryBuilderTest`, `BackupQueryBuilderWindowTest` | Safe. `buildQueryForDataType` keeps text and arguments |
| Order of reads and locks | `UpgradeSeedLockTest`, `lateException_window` (second read of a cell), `overlappingUpgradeSeeding_…`, both overlap tests of U-070 | Safe, each followed step by step on the end text |

**I expect no stop at I2 or I3.** The mocks of `DataTypePreferences` stand under no fetch or restore.

## 5. Runtime claims

Derived from the test text:

- **C1 (two threads):** the raise reads D; the backup's commit of D + 2 h starts and is blocked. The raise stores D + 1 h, then the commit stores the higher date. Without the lock the commit ends first and is overwritten.
- **C2 (two threads):** the first reading of the watermark lies inside `beginSmsSelection`; the other operation is blocked until marker and record are read. Under M-G9 it ends in between, and both tests fail.
- **C6 (two threads):** section 3.
- **C8 (four orders):** limit 2: + 4 h, + 1 h, then + 2 h, then nothing. No limit: + 4 h, stop, then + 1 h. Recorded row above the raise: + 1 h, then + 9 h; with M-G16 + 9 h goes first and + 1 h is lost. Seeding: as the plan says. The wording is S-2.

**Coverage.** AC-1 is C1, AC-2 is C3, AC-3 is C4, AC-4 is C10, item 10 is C9. In the design sections only the statement on deadlock is in neither list (C-6).

**The model figure.** 11a and the owner's text name it as a model outside the build; 2.5 and SC-11 report it as generated orders. Nowhere is it given as a test result.

## 6. Tools

`check` was run on made-up result files, and `u084_inject.sh` with a stand-in for Gradle.

| Case | Result |
|---|---|
| Right set, all 28 ids | `matches` |
| No test fails, all 28 ids | `SURVIVED` |
| Another reason, or "neither finished nor waited" | `DOES NOT MATCH` |
| Class-level lock-file error | `DOES NOT MATCH`; the message is printed, so the reader can apply D11 |
| Empty or missing result folder | `DOES NOT MATCH` in every mode tried |
| SUITE with one test less, a third skip, or a failure in another class | `DOES NOT MATCH` |
| PART1 with a failure in another class | `DOES NOT MATCH` |
| **PART1 without the regression classes** | **`matches`: C-2** |
| Script: right set, exit 1 | `detected` |
| Script: right set, exit 0 | `not conclusive`, files restored (C-3) |
| Script: no result files | `not conclusive`, files restored |
| Script: status 429 | `not conclusive`, D12 named; the same id again refused; `r2` accepted |
| `next` | Names the first id without `detected`; an `r2` counts for its id |

## 7. Replay

In a clone at `1c35323b` outside the repository, with CRLF files as here:

| Step | Result |
|---|---|
| Tools and F-1 | `47c9c9ec…`, `12173e4a…`, `9e40da70…`; `bash -n` without error |
| `text` in all four modes | `mismatches=0` each |
| `apply 2` before `apply 1` | Refused, nothing written |
| Seven end blobs, numstat | As in section 3, equal to Amendment A6's |
| 20 injections, 8 re-runs | All 28 blobs as stated; restored; `fixed` again without a mismatch |
| I0 checks | Ten stories `done`, five times `1`, count 995, with F-1 1017 |
| IC-2, comment filter | One line in `BackupWorker.kt`; no line other than a comment under `mail/` |

## 8. Consistency and sessions

- **Counts agree everywhere:** 22 (17 and 5), 20 and 8, 33 (4 and 29), 995 and 1017. The older figures stand only in A1 to A6, SC-4 and the self-test rows, each marked as of its time.
- **The regression set** has 578 tests by my count too.
- **Decision table:** the new rows D10a and D15 to D17 contradict no older row. **Criterion map:** complete, the hand-over notes included.
- **Session 2** is realistic: 28 runs of about a minute and one gate of about three. The plan says where to stop when the context is shortened, and what is never interrupted.
- **Hand-over:** state, blob, next step, command and expected output stand in the plan and the log. A new session has to guess nothing.

## 9. The twelve document corrections

- Each old text stands exactly once. All twelve apply in the plan's order and in reverse, with the stated blobs `b3657378…` and `498d1450…` (see C-4 for the line ends).
- H-1 and H-2 are in them with the three corrections: the AC-1 phrase that ends in "uploads it"; the SMS above the old watermark after a failed seeding; the three rows with "(i) to (iv)". No "(i) to (iii)" is left.
- The content of C-6 and C-9: S-1.

## 10. The owner's advice against the code

`cancelWaitingAutomatic` cancels the content trigger and the waiting `REGULAR` and `INCOMING` work, and leaves running work alone. `BackupWorker` reads the setting once at its start, so a running backup goes on to its end and a later start ends at once. **The new sentences are right.** What is missing is in S-3.

## 11. Not checked

Nothing ran with Gradle, on Robolectric or on a device. I did not compile the edits, the test file or the injections; the plan reports that (S34, S38). The planner's simulation and the figures of 2.5 were not repeated. The failing sets of M-G1 to M-G18 were confirmed in the earlier passes; here I read them only against the two new tests. The coverage figures and the reading of WorkManager's classes were not repeated. That nothing on the screen shows the unseen run is taken from U-083's QA.

## 12. Earlier passes of this gate

Their full text is in the Git history of this file (last at `1c35323b`).

| Pass | Verdict | In short |
|---|---|---|
| Iteration 1 | PASS | O-1 to O-7; its statement "nothing is lost" was withdrawn later |
| Amendment A1 | FAIL | B-1: the loss it left was stated too narrowly |
| Amendment A2 | FAIL | B-2 to B-4: losses outside the stated bound |
| Amendment A3 | FAIL | B-5: kinds 1 and 3 worded too narrowly; code right |
| Amendment A4 | FAIL | B-6: another backup that chooses meanwhile; wording only |
| Amendment A5 | FAIL | B-7: two SMS with the same date; wording only |
| Amendment A6 | PASS | O-F1 to O-F4; no blocker left |
| **Amendment A7** | **PASS** | This report |
