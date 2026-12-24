---
artifact_type: gate-result
gate: expert-depth-check
gate_id: "expert-depth-check"
checkpoint: plan-gate
story_id: "BUG-045"
verdict: PASS
verdict_detail: "PASS with recommendations (0 must, 5 should, 4 could)"
severity: warning
iteration: 1
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-24T19:32:54Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/BUG-045/plan.md (iteration 1, working tree, blob 750c593e5725a14d692adacf4079c0ee090e7bcd)"
base_commit: "8e7edc69"
blockers: 0
---

# Gate Report: expert-depth-check — BUG-045

## Verdict: PASS with recommendations

The fix is right. WorkManager stores the state and the counts together, so the screen cannot see "succeeded" first and the count later. The tests wait on a bounded condition, and a run that does not end is a stop, not a longer wait. Nothing has to change in the code, the tests or the tool.

The five "should" items correct sentences that claim too much or leave something out. None changes a blob or adds a Gradle run.

## 1. What I did

- **Read in full:** the plan, the bug record, `MainViewModel.kt`, `StatusPreferenceFlowHelper.kt`, `BulkFetcher.java`, `WaitingBackupScreenTest.kt`.
- **Read in part:** `BackupWorker.kt`, `RestoreWorker.kt`, `StatusPreference.java`, `BackupItemsFetcher.java`, `WorkManagerScheduler.kt`, `MessageGenerator.java`, the test fixtures, `app/build.gradle`, BUG-036, BUG-039, BUG-040.
- **Read as byte code** (Gradle cache): `work-runtime` and `work-testing` 2.9.1, `room-runtime` and `room-ktx` 2.5.0. I did not read Robolectric's classes; what I say of its paused looper is general knowledge.
- **Ran in a scratch folder outside the repository:** the plan's two files extracted (blobs as stated) and `bug045.py fix` on a copy of `MainViewModel.kt` (end blob `b70e0d00…`, as stated).
- **Not done:** no Gradle, build, test, device or network. I did not repeat the planner's compilation or the Truth messages.

## 2. The points asked

### Point 1: state and output arrive together. Confirmed

- **Write (read):** `WorkerWrapper.onWorkFinished` opens a transaction, deletes the progress and calls `handleResult`. `setSucceededAndResolve` calls `setState(SUCCEEDED)` and `setOutput(…)` in a nested transaction, so all three are committed at once.
- **Read side (read):** the DAO selects `state` and `output` in one `SELECT`, and reads tags and progress in the same transaction.
- **So** "succeeded" with an empty output cannot come first, and cancelling the observer at the first finished state loses nothing.
- `Result.success()` carries `Data.EMPTY`. `Data.getInt` tests `instanceof Integer` and otherwise returns the default: no exception for a missing key or another type.

### Point 2: a second tap. The library part holds; one sentence does not (S-1)

- **Read:** `scheduleManual` and `scheduleRestore` use `REPLACE`. `EnqueueRunnable` cancels and deletes the old entry and inserts the new one in one transaction, on the serial task executor.
- **Read:** the flow is collected on a dispatcher over the same executor, and Room's query uses it too. The app calls `enqueue` before `collect`.
- **Inferred** from that order: the first query runs after the replacement, so the old `WorkInfo` is not seen.
- **But the row itself keeps the old text.** `ENQUEUED`, and `RUNNING` without progress, map to `null`, so nothing is emitted. After a second tap the row still says "Done, Successfully backed up 3 items." until the first progress (login or waiting).
- **How long:** normally moments. A run with nothing to back up publishes no progress, so the text stays until its end. A run that asks for a retry before any progress (no type enabled) leaves it through the waiting time, which starts at 30 seconds.
- **New with this fix?** The stale row is not. That it now names a number is. It is harmless and needs no code.

### Point 3: later openings, old entries. No fault

- Only `startBackup` and `startRestore` start an observer. After a process restart the row shows the idle text with the date of the last backup; the fix changes nothing there.
- While the process lives, the repository keeps the last state, so a reopened screen shows the last count.
- An entry written by an older build is never observed, because starting a run replaces it. The plan states this under AC-4.

### Point 4: the restore. The mapping is right; the limits are incomplete (S-3)

| Case | Text after the fix | True? |
|------|--------------------|-------|
| Nothing on the server, or both types off | 0 items (0 dups) | Yes |
| Five messages, all already on the phone | 0 items (0 dups) | The items yes; "0 dups" no, as before |
| Three messages, one already there | 2 items (0 dups) | The items yes; "0 dups" no, as before |
| Resumed after a retry or an earlier cancel | Only what the last attempt inserted | Yes for that attempt; low for the whole |
| Login renewed during the restore | All inserted rows | Yes: the same worker object keeps its sets |

- **"Restored" means inserted.** `restoredCount` counts the ids of inserted rows; a duplicate is skipped before it is counted. "5 items (0 dups)" for five duplicates cannot appear. **So there is no must here.**
- The four numbers go into the right constructor fields.
- **Not in the plan:** BUG-036 (a restore that loses its connection skips the rest and still ends as a success) and BUG-040 (a leftover checkpoint skips messages; Android ends the app about a second after a restore, when the SMS role is given back). The first makes "Successfully restored 40 items" appear for a restore that was cut off. The last means the corrected restore text may be visible for about a second only.

### Point 5: the limit text. The stated limit is too narrow (S-2)

- **The count cannot exceed the limit within one fetch.** The late rows are capped at the limit, the forward rows at what remains, and later types at the rest. One row gives at most one message.
- **It can fall short, and by many.** The limit counts rows before conversion. A row converts to nothing when it has no address, when its person is outside the chosen contact group, or when its call type is switched off. MMS and call-log queries have no contact-group clause. With a group set, a run cut at 100 rows can upload three and say "3 items", or none and say "no items".
- **A rarer cause:** rows dropped at the fetcher's last look because a restore inserted them meanwhile.
- The owner has no limit set, so this is a matter of the statement only.

### Point 6: the tests' mechanics. Sound by reading

- **Way in:** as in `WaitingBackupScreenTest`: the real scheduler, the test library's `WorkManager`, a worker factory, and the bound row without a preference screen.
- **Executors (read):** `initializeTestWorkManager(context, config)` puts WorkManager's own tasks and Room's queries on a synchronous serial executor; the worker runs on the given single thread or on the coroutine default. The two do not block each other.
- **No update is lost:** Room registers its observer before the first query, so a commit falls either into that query or into a new notice.
- **The wait:** the view model and the row both collect on `Main.immediate`, so one `idle()` delivers the state and the text. The test polls for a finished state for at most 10 seconds. A timeout shows an unfinished state or a cast error, and D3 makes that a stop.
- **Isolation:** each test starts with a new application, a new in-memory database and `emitState(BackupState())`. Only `MainViewModel` emits states.
- **One detail, no change needed (inferred):** with the synchronous executor the first finished state can be handled before `backupObserverJob` is assigned. The cancel then hits nothing and the observer outlives its test. Its database gets no further change, so it stays silent.
- **Coverage:** the lines of the running states depend on timing because updates are merged: a short run can end before "login" or "backing up" is seen. **No risk for the gate:** the floor of `activity` is 0.10, about 103 of 1023 lines, against about 295 today. I propose no change to remove the variation. The figure handed to U-085 needs a range (S-4).

### Point 7: the injections

- All seven fail for the stated reason. M-2 is caught because the progress is deleted in the same transaction.
- `itemsToSync` from the wrong key is caught: the test compares "3 of 5", although the text does not show the 5.
- Counts read in the backup's `FAILED` branch are caught. In a `CANCELLED` branch they would be 0 anyway, because a cancelled work has no output.
- **A visible fault that all 1057 tests would pass (S-5):** any wrong number of duplicates, for example `RESTORED_COUNT` in that field too: "Successfully restored 2 items (2 dups)." The restore tests take the expected number from the state itself. The blob check excludes it in this change; a later edit is not protected.

## 3. Recommendations

### Must

None.

### Should

- **S-1, section 1 (last paragraph) and R5.** Replace R5's answer by: "WorkManager cannot deliver the last run's result (inferred, section 1). The row itself keeps the last text, count included, until the new run reports its first progress or its end; before this change it kept 'no items' in the same way. Accepted." In section 1, replace "a second tap cannot show the last run's count" by "after a second tap WorkManager cannot deliver the last run's count (the row keeps its old text until the first new state: R5)".
- **S-2, section 2, "The limit text goes by the number alone".** Replace the sentence that begins "Conversely" by: "Conversely the limit counts rows before conversion. Rows that give no message (no address, a person outside the chosen contact group, a call type that is switched off) use up places, so a run cut at the limit can upload far fewer, or none, and then says 'Successfully backed up N items.' or 'There were no items to backup.' without the hint."
- **S-3, section 2, limits, and SC-1.** Add: "The restore's number is what the last attempt inserted. A restore that lost its connection still ends as a success (BUG-036), and one that starts from a leftover checkpoint leaves messages out (BUG-040, item 2): the number is then true, but 'Successfully restored' is not the whole truth. On Android 10 and later the app is ended about a second after a restore that gives the SMS role back (BUG-040, item 1), so the text may hardly be seen." Name both records in section 10 as neighbours.
- **S-4, section 10, U-085.** Replace "`activity` at I4's figure of 1023" by: "`activity` of 1023 lines; the covered figure varies between runs by up to some thirty lines (estimate), so U-085 judges it against a range or by named lines and never stops on a difference from I4's figure." Say the same in the BUG-039 line and for QA's own run.
- **S-5, section 4, "Not detected, and harmless".** Add: "Not detected, and visible: a wrong number of duplicates. The restore tests take it from the state, so that today's 0 is not fixed as right; that it is the literal 0 is read in the diff. The record for SC-1 must bring a test with a fixed number." List it in the implementation log under "only read".

### Could

- **C-1, section 2, "The count is that of the last attempt".** Add: "A backup whose login was renewed part-way (`handleAuthError`) reports only what it uploaded after the renewal, also within one attempt."
- **C-2, section 4, AC-5.** `WaitingBackupScreenTest` asserts the cancelled state and headline and leaves the details line out on purpose. Write "state and headline" instead of "state", and add the restore's failed and cancelled branches to what is "only read".
- **C-3, section 7, table.** Add a row: "The log has neither line for the manual run after 20 s: not ended; look once more after 20 s, then 'not run'." The table has no outcome for this today.
- **C-4, section 2, limits.** Add: "If the activity is destroyed before the run ends, the observer goes with it: the finished state and its count never reach the screen, and the stored state stays 'running' while the process lives (read; BUG-040 says so for the restore, and the backup has the same code)." For the orchestrator: BUG-040 names only the restore.

I looked for something to remove and found nothing worth the edit.

## 4. Not verified

- That the eight tests behave on Robolectric as read. The red run is the first trial, as the plan says.
- The size of the coverage variation, the behaviour on a device, and whether the WorkManager order in point 2 holds beyond the byte code read.
