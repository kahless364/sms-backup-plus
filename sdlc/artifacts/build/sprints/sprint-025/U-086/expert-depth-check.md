---
artifact_type: gate-result
gate: expert-depth-check
gate_id: "expert-depth-check"
checkpoint: plan-gate
story_id: "U-086"
verdict: PASS
verdict_detail: "PASS with recommendations (1 must, 3 should, 6 could); the must is due before the build starts"
severity: warning
iteration: 1
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-24T16:44:00Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-086/plan.md (iteration 1, working tree, blob 0478ca4280cbd40969e9a82ad080b46d3f5d753d)"
base_commit: "f0c5c96a"
blockers: 0
---

# Gate Report: expert-depth-check — U-086

## Verdict: PASS with recommendations

**The production design is sound.** I found no deadlock, no lost turn and no lost backup in the applied code, and coroutines 1.7.3 does what the plan needs, read in 1.7.3 itself.

**One test cannot pass as written (M-1), so the build must not start before it is corrected.** The rewritten overlap test (E-13) starts its busy backup as `REGULAR`, but auto backup is off by default and nothing in that test switches it on. The run ends at Rule 4b and never reaches the gate. The plan would stop at its first test run (rows D6 and D18). That is a safe stop and gives no false evidence, which is why this is a must and not a FAIL.

## 1. What I did

- **Read in full:** the plan, the story, `BackupWorker.kt`, `MainViewModel.kt`, `StatusPreference.java`, `WorkManagerCancelCollector.kt`, `WorkerCancellation.kt`, `StatusPreferenceFlowHelper.kt`, `RetryCapFixtures.kt`, `LateVisibleSmsFixtures.kt`.
- **Read in part:** `WorkerForeground.kt`, `WorkerRetry.kt`, `State.java`, `FlowSyncStateRepository.kt`, `App.java`, the manifest, `WorkManagerScheduler.kt`, both build files, `LateVisibleSmsOverlapAndGuardsTest.kt`, `AutoBackupOffRunTest.kt`, the mail library's timeouts.
- **Read as byte code:** the lock classes of coroutines 1.7.3, compared method by method with 1.8.1, whose sources I read; WorkManager 2.9.1 (`Processor`, `WorkerWrapper`, `CoroutineWorker`, `WorkProgressUpdater`); its test library; Gradle 9.9.2 (time limit, test worker).
- **Ran:** the plan's tool in a scratch clone outside the repository: parts 0, 1 and 2 applied, `RESULT mode=fixed mismatches=0`. I read the result.
- **Not done:** no Gradle, build, test, device or network. Robolectric's classes were not read. Statements marked *(general knowledge)* or *(inferred)* are not from code I read.

## 2. Point 1: the lock

| Question | Answer | Basis |
|----------|--------|-------|
| Fair? | Yes. Each waiter takes the next cell of a rising index, and each release serves the next cell | 1.7.3 byte code |
| Can a newcomer overtake? | No. With a waiter in line the count is at most 0 after a release, and `tryAcquire` needs more than 0 | the same |
| Is a permit lost if a cancel races with the hand-over? | No. The hand-over carries a cancellation action that sets the owner and calls `unlock`, so the next waiter is served | `CancellableContinuationWithOwner.tryResume`, 1.7.3 |
| Is 1.8.1 a fair stand-in for 1.7.3? | Yes. After removing renamed fields, every method of the lock and its queue is the same or differs only in local-variable numbering, one constant-load form and an accessor's name | comparison of the byte code |
| `unlock` in a `finally`? Only after the lock was taken? | Yes to both. The `try` begins after `lock()` has returned, and nothing between them suspends | applied `BackupTurn.kt` |
| `unlock` by another run? | Not in production: one private field, one caller. No owner is given, so nothing would report it. In tests `TurnBench.close()` can do it (S-2) | applied code |
| Taken twice by one run? | No. `handleAuthError` calls `fetch` and `backupCursors`; neither reaches `BackupTurn` | search and reading: one use |

L4 and L5 can now cite 1.7.3 itself (C-1).

## 3. Point 2: publishing the waiting state

- The code uses `tryLock()`, then publishes, then `lock()`. A run that waits has always published first.
- If the holder releases between the two steps, the run publishes "waiting" and gets the lock at once. `waited` is then true, so `CALC` replaces the state. Harmless.
- `setProgressAsync` hands the state to WorkManager's serial executor. A later `setProgress` of the same run is queued behind it, so the waiting state cannot arrive after `CALC`.
- Place in line counts from `lock()`, not from `tryLock()`. Two runs that arrive within the time of one log line can swap. No SMS is lost, but one comment promises more (C-2).
- After the end nothing stale shows: `onWorkFinished` deletes the progress, and `MainViewModel` maps finished work by its state only. A replaced run has a new id.

## 4. Point 3: cancellation

- **The `finally` cannot be lost.** `unlock()` does not suspend and nothing suspending stands before it, so it runs in a cancelled coroutine too. It runs on the thread that was blocked in the upload.
- **Dispatcher:** `CoroutineWorker` uses `Dispatchers.Default`, and `BackupWorker` does not override it.
- **A cancel while waiting** ends in `CancellationException`; the broad `catch` asks `rethrowIfCancelled` first. WorkManager has already recorded `CANCELLED`, or `ENQUEUED` after a stop by the system.
- **A system stop does not reach every waiting run.** `Processor.stopWork` ignores the request while the worker is in the foreground ("Ignored stopWork. WorkerWrapper … is in foreground"). A manual run whose foreground request was accepted is therefore not stopped by the job's time limit. L9's case, old progress in the same process, needs a refused foreground request. E-3's replacement by `CALC` is still right; the plan's wording is too general (C-3).

## 5. Point 4: deadlock and starvation

- **One process:** the manifest has no `android:process`, WorkManager is initialised in `App.onCreate()` with only a worker factory, and no `RemoteWorkManager` is used. L12 can be called read as far as the app's side goes.
- **Main thread:** it never takes or awaits the lock. The cancel goes from the button to an event, then to `cancelUniqueWork` on an IO thread.
- **A blocked upload:** reads end after 120 s and connecting after 30 s. A write has no limit in the library; TCP normally gives up after roughly 15 minutes or more *(general knowledge)*. So "for ever" is unlikely, and the process's end always frees the lock.
- **Frozen process** *(inferred)*: if Android stops the busy job and freezes the cached process, the lock stays held until the next job thaws it. The next backup then waits up to the read limit. A delay, no loss.
- **Foreground time limit** *(general knowledge)*: the app targets API 35, and WorkManager 2.9.1 has no `onTimeout`. On Android 15 and later, overrunning the daily limit can crash the process. A waiting manual backup would then take the busy one down with it. The uploaded part is stored, so this is a delay too (C-3).

## 6. Point 5: threads

Waiting runs hold no thread. At most one backup blocks a thread of the pool, beside a restore or a Skip; before the change it could be four. The waiter resumes on its own dispatcher. Nothing is exhausted.

## 7. Point 6: how the tests work

- **"Returned" means "at the lock".** Before the lock a manual run can suspend only in `setForeground`, and the test double answers with a finished future, which `CoroutineWorker` reads without suspending. If something else suspended, `situation()` would say so, because the waiting line is missing.
- **Auto backup in the rewritten overlap test: M-1.** `Defaults.ENABLE_AUTO_BACKUP` is `false`; neither the test's `setUp`, `LateSmsHarness`, `TurnBackup` nor `TurnBench` sets it. `BackupsWaitTest` and the whole-way screen test do. The plan's model (S6) covered only `BackupsWaitTest`, and compiling cannot show it.
- **The limits:** `withTimeout` inside `runBlocking`, not a JUnit rule, so Robolectric's main thread is kept. It ends a suspended test. For a blocked thread the bounds are 10 s for joins and gate waits, 120 s inside a gate, then the six minutes.
- **The 60 s apply only inside `bounded { }`.** `WaitingBackupScreenTest` and the plain `h.backup…()` calls of the overlap test stand outside it (C-4).
- **The six-minute limit is sound.** Gradle interrupts the task, stops the test JVMs (`stopNow`) and fails with "Timeout has been exceeded"; that text is in 9.9.2. The last full suite took about one minute of test time, so the margin is wide. Neither class depends on the configuration cache *(inferred)*.
- **Real executors:** the two-argument `initializeTestWorkManager` replaces the serial executor by a synchronous one. The worker still runs on `Dispatchers.Default`, but progress is stored at once. The screen test therefore says nothing about the order of stored progress (C-5).
- **Most likely trouble:** the row's layout under a theme and Room's flow on the paused main looper. Rows D6 and D18 make both a stop, not an adjustment.

## 8. Point 7: the injections

- **M-6, M-12, M-13, M-15 and M-17 end as named failures.** The assertion speaks after 10 s, the scope cancels the waiting run, and the verdict can be `detected`.
- **A poisoned lock does not spread in the injection runs.** `build.gradle` sets four parallel test JVMs with up to 100 classes each. A `TurnBench` test waits for a free lock at the start and frees it at the end. No test-only door in production is needed.
- **But `close()` frees the lock too early (S-2).** At I2 the whole-way screen test is expected to fail while its manual backup waits. `close()` opens the gate, the busy run ends, the manual run rightfully gets the turn, and `close()` takes it away. That run then fails in its own `unlock()`, or releases the lock of the next test in that JVM.

Faults I tried against the tests:

| Fault | Found by |
|-------|----------|
| Second check of the setting made before the wait | the two `switchedOffDuringTheWait_…EndsAtItsTurn` |
| Waiting state published by `BROADCAST_INTENT` | `incomingBusy_broadcastWaits` |
| `unlock` also when `lock()` threw | `waitingBackup_cancelled_…` (the next one no longer "waits") |
| Lock taken after the first provider query | all tests that use `arriveAndWait` |
| **Turn given back before the second fetch after a refused login** | **no test (S-1)** |
| **Limit read before the wait** | **no test (C-6)** |

## 9. Point 8: the screen

- **Stop while waiting works:** `isRunning()` makes the button send the cancel event, `cancelUniqueWork` stops the worker, and the suspended `lock()` ends.
- **Same screen, or rotation:** the repository replays the state, and the row shows it at once.
- **Process killed and restarted:** the row says "Idle" and the button starts a new backup, which replaces the waiting one. As today.
- **Screen closed, process alive (S-3):** swiping the app away destroys the activity while the foreground service keeps the process. `onCleared()` ends the observer and the cancel listener, but the repository keeps `WAITING_BACKUP`. After reopening, the row says "Waiting…" for good, "Stop" turns to a disabled "Stopping", nothing is cancelled, and Restore stays disabled until the process ends. The same trap exists today with the state `BACKUP`. Limit 5 of the story accepts the cause but does not state this effect.

## 10. Point 9: the device check

- **Observable with certainty:** yes, if the log holds `waiting for another backup to finish (type=MANUAL)`. The worker writes it only after a failed `tryLock()`. The order in step 3 proves the rest.
- **Sound and harmless:** five SMS need a login and five uploads, which is longer than the tap needs *(inferred)*. `waits=0` is rightly "not conclusive". The cost is five to ten test mails.
- **Look at besides:** foreground-service errors and the notification (C-7).

## 11. Recommendations

### Must (before the build starts)

**M-1. Section 3.1, E-13: the busy backup must be of a type that runs with auto backup off.**
Replace both `TurnBackup(h, BackupType.REGULAR)` with `TurnBackup(h, BackupType.BROADCAST_INTENT)`. With only this change the end blob of `OverlapT` is `b6a5d0fd341d5d8d7b2368160583379739bf326d` instead of `2a7d0015…`; it stands in section 3, `FILES` of T-1 and section 10 (U-085), and T-1's own blob changes with it. The expected failing sets and reasons stay. Add to section 14 that S6 did not cover the three rewritten classes, and check them by hand for the same kind of assumption.

### Should

**S-1. Sections 5.2 and 9 (C5): nothing shows that the second fetch and upload stand inside the turn.**
The story's Terms and Rule 9 include them. `refusedLogin_…` runs alone, so it passes if the turn is given back before the second fetch. Add one red test, with the engine of `refusedLogin_…`:
```kotlin
val gate = bench.gate()
refused.transport.onCheckSettings = { if (++logins == 1) throw XOAuth2FailedException(400, null) }
refused.transport.beforeAppend = { gate.pass() }   // only the second attempt gets this far
bench.beside(refused)
gate.awaitReached()
bounded { arriveAndWait(second); gate.open(); /* both end with success */ }
```
Counts to follow: 31 tests, 19 of them red, 1048 in all, `WAITERS`, `SIZE`, `SUITE`, and the sets of M-1 to M-5. It also fails under M-13 ("fixture: the run has not reached the gate"), so the story's words for M-13, "no other test fails", need the orchestrator's consent. If the test is declined, add to "Only read" in section 9: "that the second fetch and upload after a refused login stand inside the turn".

**S-2. Section 3.2, F-2, `TurnBench.close()`: wait before freeing the lock.**
Put this line before the loop that unlocks:
```kotlin
for (look in 1..200) if (mutex.isLocked) Thread.sleep(10)   // a run that was just served may still end by itself
```
In F-4 also cancel what is left: put the body of the `use` block of the whole-way test into `try { … } finally { WorkManager.getInstance(context).cancelAllWork() }`. It then runs before `close()` opens the gate, so the manual run never gets the turn. Correct the comment "Only after a failed test is the turn still taken here": a rightful holder can have it.

**S-3. Section 2.4 ("Not replaced"), section 8 and section 10: state the closed-screen case.**
Proposed words: "If the screen is closed while a manual backup waits and the process lives on, the row shows the waiting state after reopening until the process ends; 'Stop' then cancels nothing and Restore stays disabled. The same happens today with the state `BACKUP`; a wait makes it more likely." Hand it to PO-P's story or to a defect of its own. No code change in this story.

### Could

**C-1. Section 1, L4 and L5:** cite 1.7.3: "The lock and queue methods of 1.7.3 and 1.8.1 are the same byte code but for names and local-variable numbers."

**C-2. Section 3.2, F-1, the comment of `take`:** replace "so nothing it does can cost the caller its place in the line" with "so the caller gets into the line at once; two runs that arrive in the same instant may do so in either order".

**C-3. L9, section 2.4 and R9:** add "WorkManager ignores the job's stop while the worker is in the foreground, so this case needs a refused foreground request." To R9: "If Android ends the process for overrunning the foreground limit, the busy backup ends with it; what it had uploaded is stored."

**C-4. Section 4.0 and R5:** "a whole test ends after 60 s" becomes "what stands inside `bounded` ends after 60 s; the screen tests and the plain backups of the overlap test are bounded by the six minutes only". L15 can add: four test JVMs, up to 100 classes each.

**C-5. Sections 5.1 and 9 (C11):** "WorkManager's own threads" becomes "the worker's own thread; the test library stores progress synchronously". Add to C11's limits: "not the order in which WorkManager stores progress".

**C-6. Section 3.2, F-3, `switchedOffDuringTheWait_broadcastAndManualBackUp`:** move `h.setMaxItemsPerSync(1)` to directly after `arriveAndWait(manual)`. The test then also fails if the limit is read before the wait. No new test, no new run; by reading, the expected sets stay.

**C-7. Section 9a, step 3:** also count `ForegroundServiceDidNotStartInTime|ForegroundServiceStartNotAllowed|ForegroundServiceDidNotStopInTime` (expected 0), and note whether the notification "Backing up" is present during the wait.

I would remove nothing.
