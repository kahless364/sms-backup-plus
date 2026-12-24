---
artifact_type: plan-review
story_id: "BUG-045"
gate_id: "plan-review"
checkpoint: "plan-gate"
verdict: "PASS"
agent: "Solution Architect (separate reviewer instance)"
timestamp: "2026-12-24T19:27:22Z"
iteration: 1
reviewed_artifact: "sdlc/artifacts/build/sprints/sprint-025/BUG-045/plan.md (blob 750c593e5725a14d692adacf4079c0ee090e7bcd, iteration 1, working tree)"
base_commit: "8e7edc69"
blockers: 0
observations: 4
---

# Plan Review: BUG-045 (plan iteration 1)

## Verdict: PASS

No Blocker. Two Should (F-1, F-2), four Could, four Observations.
The fix is right field by field, for the backup and for the restore, and every criterion has a test, a reading or the device step.
Both Should concern the coverage figure of package `activity`: a correct session, or the start of U-085, could be stopped by a number that only varies with timing. No floor is at risk.
I find none of the five points of ruling 188 wrong on the facts (one wording: F-5).

**How it was checked.**
- I read the bug record, the plan, `MainViewModel.kt`, the finished-state parts of `StatusPreference.java`, the result paths of both workers, the scheduler, the state classes and the test fixtures.
- In a scratch clone outside the repository I extracted the test and the tool from the plan, applied the fix, and applied and restored all seven injections.
- I printed five of the expected failure texts with Truth 1.4.5 itself.
- I read class files of WorkManager 2.9.1 and its test library, and the coverage report already in the checkout (294 of 1016).
- I ran no Gradle, test or device command and used no network. I did not compile the Kotlin; that rests on the plan's own record (section 12). That the eight tests behave as planned stays unproven until the red run.

## Findings

| # | Severity | Where | Finding | Suggested correction |
|---|----------|-------|---------|----------------------|
| F-1 | **Should** | I0, expected figures (line 566); D1, D2 (lines 623, 624) | Only 295 or 294 of 1016 is accepted for `activity`. Those are the two values seen so far, not the two possible ones. In the report in the checkout (294) the only ruled line missed is `:266`; a run that also misses `:256` (seen only if the observer meets a running backup without progress) gives 293. The same package has read 188, 196, 197 and 198 before (BUG-039, item 4), and U-087's review had the same finding (its F-2, ruling 179). A correct start would then be a stop | Accept 285 to 295 of 1016 at I0 **if every line missed beyond the 295 state is one of the ten ruled lines**, and let I0 print the missed lines of `MainViewModel.kt` with the command I4 already has. D2 names this exception |
| F-2 | **Should** | I4, coverage (lines 597 to 601, 609); section 10, U-085 (line 676) and BUG-039 (line 678) | The plan itself says that up to some thirty lines will newly vary with timing, but hands U-085 one figure ("`activity` at I4's figure of 1023"). U-085's start check would then stop on noise. I4 lists only the missed lines of `MainViewModel.kt`, although about half of the varying lines are in `StatusPreference.java` ("Backing up" `:249-256`, "Restoring" `:201-208`), so the evidence would not show which lines differ | I4 lists the missed lines of both files. The hand-over gives the named set of timing-dependent lines and a lower bound (I4's figure less those of the set that were covered), and says that a difference inside the set is noise. Better still, F-3 |
| F-3 | Could | Section 4; I4; R2 (line 659) | The new variation can mostly be avoided. Two SMS and `RecordingTransport.beforeAppend` holding the second upload keep the run at "1 of 2" until the test has seen it; the fixtures exist (`Gate`, `beforeAppend`). That covers the running branch and the row's "Backing up" in every run, and gives AC-5 a test of the running display, which is only read today. For the restore, `RestoreInsertInterceptor.afterInsert` is a possible holding point | Add one such backup test (9 tests, 1058 in all; counts, the tool's `ALL` and blobs follow). If not taken: one sentence why, and F-2 is needed in full |
| F-4 | Could | Section 4, `failedBackup_isStillAnError` (line 500); injections (lines 507 to 519) | The test's stand-in returns a failure whose data holds the count 3, exactly to catch a failed branch that reads the data. No injection shows that it does. By reading it would: "ERROR 3 of 0" instead of "ERROR 0 of 0" | Add M-8: the first `0` of the failed branch read from `outputData`; must fail this test alone, having seen `ERROR 3 of 0: …` (12 runs). Or say why not. For `backupOfNothing_…` none is needed: it passes a real zero through, and M-4 covers the default |
| F-5 | Could | SC-2 (line 669) | "A cancelled backup or restore always says '0/0 items successfully backed up.'" The restore's text is "0/0 items successfully restored." (`strings.xml:45`). The defect is as described | Correct the sentence, so that the new bug record quotes the right text |
| F-6 | Could | Section 7, step 3 and its table (lines 644 to 650) | (a) Step 2 leaves "Done" and "There were no items to backup." on the screen. If the second tap does not register, or the run takes longer than 20 s, that old text, or "Working", is what is read, and the log has no `backedUp=` line. No row covers it. (b) The log is used without the rule of U-083, section 9a, that a reading counts only with its mark in it | (a) A row: "no `backup complete` or `nothing to backup` line since `D3`: read once more after 60 s, then not conclusive". (b) Set and check the mark, or name that rule as valid here |
| F-7 | Observation | Section 2, table (lines 48 to 57) | One more place consumes a finished restore: `MainActivity.java:311-314` uses `isFinished()` to give back the default SMS app. It reads no count and is unaffected | One row, for completeness |
| F-8 | Observation | Section 9 (lines 664 to 672) | The five concerns still read as open | Name ruling 188 and the new low bug record |
| F-9 | Observation | `waitForTheEnd` (lines 282 to 289), D3 | A run that needs more than 10 s fails its test by name. It cannot pass for a red one: `judge` wants the exact finished text, and D3 names the case. Ten real seconds are ample for one small run, but it is a limit on a slow machine | None |
| F-10 | Observation | AC-3's test (lines 209 to 215) | The run really stops at the limit: three SMS, limit 2, and `BulkFetcher` passes 2 on as the query's limit. The test does not assert that the third SMS stayed behind | None needed |

## 1. Completeness

| Criterion | Judgement |
|-----------|-----------|
| AC-1 | Met. N = 1 with the real worker, N = 3 (of 5) with a stand-in; state and text both compared; strings from the resources |
| AC-2 | Met (guard, real worker) |
| AC-3 | Met. The limit is the real preference `max_items_per_sync`. "The number alone decides" is a fair reading: `finishedBackup` compares `currentSyncedItems` with `getMaxItemsPerSync()` and nothing else (`StatusPreference.java:344-353`). "No limit" is -1, so a real count never equals it |
| AC-4 | Met. `Result.success()` without data stands at two places, `BackupWorker.kt:134` and `:188`, both for `INCOMING` and `REGULAR` only. All other successes carry both counts (`:268`, `:314`, `:427-431`, `:532`). `Data.getInt` returns the default for a missing key |
| AC-5 | Met. No existing test asserts a finished state's count or text after an observed success. `WaitingBackupScreenTest` ends in "Canceled"; `EncryptionDegradedGateTest` looks only at the encryption error; `MainViewModelTest` uses a mocked scheduler and starts no work; `StatusPreferenceTest` and the state tests build their own states. There is no `androidTest`. None would turn red. The failed, cancelled and running branches are untouched in the diff |
| AC-6 | Met, with F-6 |
| AC-7 | Met, with F-7; checked by reading, below |
| IC-1 | Met. The worker's constants, no new key, workers unchanged |

**AC-7.**
- *Observed names:* `getWorkInfosForUniqueWorkFlow` is called at two places, both in the view model, with `MANUAL` or `SKIP` (`MainActivity.java:410`, `:543`, `:557`) and `RESTORE`. The only other reader of work states is `WorkManagerScheduler.kt:524`, which builds no state. There is no widget.
- *Running with a finished state:* impossible today. `STATE_FINISHED` stands only in results (`BackupWorker.kt:430`; `RestoreWorker.kt:165`, `:340`, and `:426` in the path that only tests use).
- *Notifications:* none shows a count.

**The restore, field by field.**

| Field of `RestoreState` | Meaning | Key the plan reads | Right? |
|---|---|---|---|
| `currentRestoredCount` | position in the list | `PROGRESS_KEY_CURRENT_ITEM` | Yes |
| `itemsToRestore` | total | `PROGRESS_KEY_ITEMS_TO_RESTORE` | Yes |
| `actualRestoredCount` ("Successfully restored N") | rows inserted | `PROGRESS_KEY_RESTORED_COUNT` (`smsIds` + `callLogIds`, added to only after an insert) | Yes |
| `duplicateCount` ("M dups") | duplicates | none exists; 0 | Yes, as ruled |

A success with both restore types off carries only the state; the counts are then 0.

## 2. The fix as edits

Reproduced: each old text found once, end blob `b70e0d00…`, numstat `12 4`, line ends kept, nothing else in the file moves. Both new comments are true. The end check for the word "Mirrors" finds nothing in `app/src/main`. The start blobs of L1 match.

## 3. The tests' design

- **How the end is reached.** The test library runs in its default mode with synchronous task and main-thread executors (byte code of `WorkManagerTestInitHelper`). The work has no constraint and no delay, so it starts at enqueue. The worker ends on another thread; the observer's update is posted to the main looper, which the wait drains every 10 ms. The view model's observer and the row both run there, so when the state is finished and the looper is idle, the row is up to date.
- **"Fails first."** Certain by reading: the old code gives 0 of 0 whatever the run did. A set-up error or a run out of time gives another text, which `judge` refuses. Its form, "but was : …", is what Truth prints.
- **Restore.** Three items come from `RecordingTransport.restoreItems`, one is already in the provider double. The real `RestoreWorker` passes over that one by its own duplicate check, inserts two and returns 3, 3 and 2.
- **Separation.** Every test gets a new in-memory WorkManager; the state is reset in `setUp`; the observer ends itself on a finished run; `tearDown` detaches the row and cancels leftover work.

## 4. The injections

All seven apply to the stated blobs and restore cleanly. Derived by me:
- **M-2:** progress is deleted in the same transaction that stores the end (`WorkerWrapper.onWorkFinished`), so the three tests with a real count see 0 of 0.
- **M-3:** only the 3-and-5 test can tell the keys apart.
- **M-6:** 3 of 3 with "3 items"; the test without counts stays green.

The sets and texts of the other four also follow from the code. The two faults asked about are covered: the backup's count from the wrong key by M-3, the restored number from the position by M-6. A swap of the restore's position and total is invisible, as the plan says. Missing: F-4.

## 5. Steps and decision table

- The counts agree everywhere: 8 tests, 4 and 4, 1049 to 1057 (reproduced with the plan's own command), 7 injections, 11 runs.
- The whole suite runs before any injection. Restores come from a pristine copy with a blob check. No row is a repair.
- The conventions are kept: refresh switches, refusals, `diff` and `cmp`, the work folder, the scan.

**Is the new variation a danger to the gate? No.** The floor of `activity` is 0.10 (`app/build.gradle:427`), about 103 of 1023 lines, and the package stands near 295. The lines vary because WorkManager's updates are merged: a fast run can end before the observer has seen "login" or "backing up". It is noise in comparisons, not a red gate; hence Should (F-1, F-2) and not Blocker. I4's own judgement rests on certain lines and is sound.

## 6. The device section

It needs neither the owner's password nor a system setting. `sync` with a wait stands after the install and before a shutdown. 1 GB is a reasonable cautious figure: the install was refused at about 322 MB. "Not run: storage" is the honest result today. See F-6.

## 7. The libraries (WorkManager 2.9.1)

| Statement | Basis |
|-----------|-------|
| A success stores state and output in one transaction | Read: `setSucceededAndResolve` |
| Progress is deleted when a run ends | Read: `onWorkFinished` |
| A periodic success goes back to `ENQUEUED`, without output | Read: `resetPeriodicAndResolve` stores no output |
| `getInt` does not throw | Read |
| A second tap cannot show the last run's count | Partly read: enqueue goes to the task thread, the database's queries run on the executor it is given, and the flow uses the same executor's dispatcher. The order itself stays inferred, as the plan says |

## Artifacts consulted

| Artifact | Path |
|----------|------|
| Bug record; plan | `sdlc/artifacts/build/sprints/sprint-025/` |
| BUG-039 (item 4) | `sdlc/artifacts/stories/` |
| U-087's plan review, U-083's plan (section 9a), U-086's log and QA results (parts) | `sdlc/artifacts/build/sprints/sprint-025/` |
| Decision appendix, Records 80 and 81 (parts) | `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md` |
| CNTR-MODERNIZATION-004, CNTR-MODERNIZATION-006 (both approved; searched, not read in full) | `sdlc/artifacts/design/contracts/` |
| Requirements and designs (searched for the finished texts and states; nothing prescribes them) | `sdlc/artifacts/requirements/`, `sdlc/artifacts/design/` |
| `MainViewModel.kt`, `StatusPreference.java`, `StatusPreferenceFlowHelper.kt`, `MainActivity.java` (parts) | `app/src/main/java/com/zegoggles/smssync/activity/` |
| `BackupWorker.kt`, `RestoreWorker.kt`, `BulkFetcher.java`, `WorkerForeground.kt`, `WorkManagerCancelCollector.kt`, the state classes | `app/src/main/java/com/zegoggles/smssync/service/` |
| `WorkManagerScheduler.kt`; `DataType.java`; `Preferences.java` (parts); `strings.xml`, `arrays.xml` (parts) | `app/src/main/` |
| `WaitingBackupScreenTest.kt`, `LateVisibleSmsFixtures.kt`, `BackupTurnFixtures.kt`; `MainViewModelTest.kt` and others by search | `app/src/test/java/com/zegoggles/smssync/` |
| Coverage rules; the present coverage report | `app/build.gradle`; `app/build/reports/jacoco/` |
| WorkManager 2.9.1, its test library, Truth 1.4.5 | Gradle cache |
