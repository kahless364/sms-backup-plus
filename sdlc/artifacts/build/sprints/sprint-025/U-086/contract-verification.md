---
artifact_type: gate-result
gate: contract-verification
gate_id: "contract-verification"
checkpoint: plan-gate
story_id: "U-086"
verdict: PASS
severity: blocking
iteration: 1
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-24T16:45:00Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-086/plan.md (iteration 1, blob 0478ca4280cbd40969e9a82ad080b46d3f5d753d)"
base_commit: "f0c5c96a"
contracts_checked:
  - CNTR-MODERNIZATION-004 (scheduler, version 6, approved)
  - CNTR-MODERNIZATION-005 (the broadcast, approved)
  - CNTR-MODERNIZATION-006 (state repository, approved, amended by CR-020)
designs_checked:
  - DES-MODERNIZATION-005 (validation rows for Rules 4b and 9)
  - DES-MODERNIZATION-007 (search hits)
requirements_checked:
  - REQ-MODERNIZATION-020 (note on overlapping operations)
blockers: 0
recommendations: 6
---

# Gate Report: contract-verification — U-086

## Verdict: PASS

- **Blockers:** none. The planned code meets every binding sentence of CR-020.
- **One sentence of CNTR-MODERNIZATION-006 has an exception the plan does not name.** If the main screen is destroyed during the wait, nothing replaces `WAITING_BACKUP` on the screen. The story accepts this as its limit 5, and every other running state behaves the same today (**R-1**).
- **IC-3 has no reader after the close-out edits.** The plan's only reading comes while the contracts still say "not yet in the code" (**R-2**).
- **Four sentences are met but only partly tested** (**R-3**).

**How this was checked.** The changed contract texts and the clauses named in the brief were read, not every document in full. The plan's tools were run in a scratch clone: `text start` gave 0 mismatches, parts 0 to 2 were applied, `text fixed` gave 0 mismatches. The resulting `BackupWorker.kt` was read. CR-020's script was run there in modes `closeout` and `close`. The class files of kotlinx-coroutines 1.7.3 and WorkManager 2.9.1 were read in part. No Gradle, build, test or device. None of the 30 tests has run.

## 1. Rule 9, sentence by sentence

| Sentence | Plan | Test | Result |
|----------|------|------|--------|
| "At most one backup run of the types `INCOMING`, `REGULAR`, `BROADCAST_INTENT` and `MANUAL` reads, chooses and uploads at a time in the process." | 2.1, 2.2; E-2, E-3, F-1 | Three tests of AC-1; `limitOne_…` | Met. See "Inside the turn" |
| "A run that finds another one busy MUST wait, in order of arrival, and then run" | F-1 | `waitingBackups_workInOrderOfArrival` (three in line), `manualWhoseWaitIsNotStoredYet_keepsItsPlace` (two) | Met. See "Order" |
| "(an automatic run that starts, or whose turn comes, while auto backup is off: Rule 4b)" | 2.3 | AC-6 | Met; section 2 |
| "it MUST NOT fail, ask for a retry or end because another one is busy" | F-1: a failed `tryLock()` leads only to `lock()` | All three: the waiting run ends with "success" and, in `smsDuringTheWait_…`, uploads the new SMS. M-4 (ends) and M-5 (retry) must be detected. Failing has no injection of its own; the same assertions exclude it | Met |
| "The wait MUST be cancellable (Rule 7)." | The wait stands inside the `try` | Two `waitingBackup_cancelled…` tests, the whole-way screen test | Met |
| "A run that is cancelled or stopped after its turn has come counts as busy until it has returned." | 2.2; `finally` in F-1 | `cancelledInsideAnUpload_…` | Met. The turn is given back just before `doWork()` returns; in between the run only picks its result and logs |
| "Accepted limit: while a call of such a run is blocked, later backups wait" | R1 | Same test | Met |
| "A restore neither waits nor is waited for; `SKIP` likewise." | 2.2, by type; `RestoreWorker.kt` not edited | Four tests of AC-9 | Met |

**Inside the turn.** `backUp()` holds the transport's creation, the enabled types, the limit, the contact group, the fetch, the upload and the second fetch after a refused login. Before the turn the run does only four things: it reads its tags, asks for the foreground (`MANUAL`), reads the auto-backup setting and logs. The only callers of `BulkFetcher` and `BackupItemsFetcher` in `app/src/main` are in this worker. The service code starts no coroutine or thread of its own in a backup, so none outlives the turn.

**Order.**
- *Read in the 1.7.3 class files:* `tryAcquire()` succeeds only with a permit count above 0. `release()` raises the count by one, so it stays at 0 or below while somebody waits, and a newcomer cannot overtake. `lock()` tries `tryLock()` first and then queues.
- *Still inferred:* that the queue is served strictly by index, and that a waiter cancelled at the moment it is served passes the lock on. The plan rests both on class files, the 1.8.1 sources and its model (L4, L5). `…cancelledAsItsTurnComes…` tests the second.
- *One small gap:* between the failed `tryLock()` and `lock()` the run logs and hands over its state. On WorkManager's threads another run can get in line in that moment. The order is therefore the order of reaching `lock()`. That satisfies the rule, but the comment in F-1 ("nothing it does can cost the caller its place in the line") says slightly more (**R-4**).

**Tests that assert more than the contract says; none contradicts it:** the exact order of published states, one waiting line in the log, "Stop" and the disabled Restore button still there at `LOGIN` (CR-020 expects this), and the two "schedule Never" tests handed over by U-083.

## 2. Rule 4b

"An `INCOMING` or `REGULAR` run that waits for its turn (Rule 9) has not begun … If auto backup is off then, it MUST end with `Result.success()`, without reading messages or connecting."

- **Place:** first statement of `backUpAtItsTurn()` (E-3), before the transport is created, and only after a wait.
- **Types:** `INCOMING` and `REGULAR` only. `BROADCAST_INTENT` and `MANUAL` never match; tested, and M-9 covers it.
- **Log:** `BackupWorker: skipped, auto backup is off (type=…)`, the same line as at the start, once.
- **`cancelWaitingAutomatic()`:** not changed. Nothing under `scheduler/` is in the plan's file table or in the applied diff.
- **Off, then on again during the wait:** the run does its work, because the setting is read fresh at the turn and nothing stores the earlier value. The plan does not mention this case and no test covers it (**R-3**).

## 3. Rule 7 and a cancelled run

Rule 7: "It MUST cooperatively cancel the running coroutine (unwinding at the next suspension point)". Error Handling: "the run ends by throwing a `CancellationException` and returns no `Result`".

- **A waiting run that is cancelled:** `lock()` throws, the broad `catch` calls `rethrowIfCancelled`, which logs `BackupWorker: run cancelled` once and throws again. The `unrecoverable error` line is not reached. Tested, with the next waiter served; M-7 covers the place of the wait.
- **A run that is replaced:** the new run waits until the old one has returned. Tested with `INCOMING` by cancelling the job, not through WorkManager's `REPLACE`. CNTR-005's Validation Rule 5 ("repeated triggers coalesce") stays true.

## 4. Error Handling and the retry cap

- "Stops while a run waits for its turn (Rule 9) count too": true without code, because WorkManager counts starts. The plan adds no counter.
- INV-3 "never refuses a start": the cap stands only in `retryOrGiveUp`, which E-1 to E-4 do not touch.
- `waitAtAttemptFour_…` has two waiting runs at attempt 4. One fails at its own login and gives up; the other backs up. Both follow version 5. No test pins anything else. Attempts above 4 are not tested with a wait.

## 5. Invariants and Rules 1 to 8

- In the scratch clone, after all three parts, `git diff --name-only` for `scheduler/`, `RestoreWorker.kt` and `worker/` prints nothing. No unique name, policy, delay, constraint or backoff changes, so INV-1 to INV-4 and Rules 1 to 8 are untouched.
- The foreground request of a `MANUAL` run stays the first act of `doWork()`, before the wait. `manualThatWaits_foregroundOnce_…` asserts that it happens once.

## 6. CNTR-MODERNIZATION-006, `WAITING_BACKUP`

| Sentence | Plan | Result |
|----------|------|--------|
| "`isRunning()` is `true` and `isFinished()` is `false`" | E-6; row test; M-21 | Met |
| "the backup button cancels the waiting backup and does not request another one" | `onBackup()` unchanged; both screen tests check the events | Met |
| "labels that button "Stop" until it is pressed and disables the Restore button" | E-8; M-20. After a press: "Stopping", disabled, as today | Met |
| "Only a `MANUAL` backup that has to wait." | `announceWait()`, only after a failed `tryLock()`; M-10, M-11 | Met |
| "`BackupWorker` publishes a progress state for the wait, and `MainViewModel` maps it" | E-4, E-7 | Met |
| "A backup that does not wait, a Skip and a restore never have it." | 2.4 | Met, with the short exception the plan states in section 12 (see below) |
| "replaced before the run's first transport call, or by the state of the run's end" | `CALC`, stored before `mailTransportFactory.create()` | Met by the worker; exception on the screen: **R-1** |
| "A cancel during the wait gives `CANCELED_BACKUP`." | Existing mapping; whole-way test | Met |
| "An automatic backup, or one that the … broadcast started, has no state here" | No publication for these types | Met |

**A later start after a system stop.** Confirmed in the class files: WorkManager 2.9.1 deletes progress when work has finished and in `ForceStopRunnable.cleanUp`, not in `resolve`. So an old waiting state can survive a stop. A start with `runAttemptCount > 0` publishes `CALC` at its turn, which is enough for "replaced". The test starts a run at attempt 1 and checks that `CALC` comes first; it does not put an old waiting state into WorkManager. Until `CALC` is stored the old state can show for a moment. The plan says so.

**Other states.** No other mapping changes. `CALC` keeps its meaning but appears once more for a waiting or restarted manual run.

**Consumers.** Every place in CR-020's table is covered. A search for `isRunning` in `app/src/main` found only `StatusPreference` (two places) and `SmsDefaultRoleHelper.kt:148`; the last acts on a restore state only.

**R-1 in detail.** `MainViewModel.onCleared()` stops the observer. The repository lives as long as the process and keeps its last value. If the screen is destroyed during the wait and opened again, it shows "Waiting for another backup to finish…" even after the backup has ended, and "Stop" has no listener. `LOGIN`, `CALC` and `BACKUP` behave the same today. The story accepts it (limit 5), but a wait makes it more likely. The plan never mentions limit 5.

## 7. CNTR-MODERNIZATION-005

- The receiver and `scheduleImmediate()` are not edited.
- `BROADCAST_INTENT` is the waiting type in `incomingBusy_broadcastWaits`, `switchedOffDuringTheWait_broadcastAndManualBackUp` and both cancel tests. It is the busy type in `waitingBackups_…` and the AC-6 tests.
- "A further broadcast during that wait replaces the waiting backup … and the new one waits at the end of the line" is true by construction. Its two halves are tested apart: `inv1_replace_immediate_…` (existing) and the cancel tests. No single test shows both (**R-3**).

## 8. The design's validation rows

The rows for Rule 9 and Rule 4b name no test. They describe behaviour and point to "its AC-1 to AC-9" and "its AC-6". Section 5.2 of the plan maps each test to a criterion, and every sentence of both rows has a test. **No text has to follow a name at the close.** The row's "also at attempt 4 and later" is shown for 4 only.

## 9. Close-out edits Z-1 to Z-8

In the scratch clone with the plan applied, `closeout` and `close` both ended with `bad 0`. Afterwards no list of open code, no K-5 and no marker in CNTR-006 is left, and `grep -c 'Code not yet at v6'` gives 0.

| Edit | Shown by | Exact? |
|------|----------|--------|
| Z-1, Z-3 | `git grep "BackupTurn"`: two lines, as expected. The IC-2 diff: empty. AC-1 to AC-9 "in its end gate" | The commands work as written. For the criteria the plan names the I3 suite and the totals of I6: **R-5** |
| Z-2 | Only after Z-1; the script checks it | Yes |
| Z-4 to Z-7 | The end gate | As Z-1 |
| Z-8 | `git grep "WAITING_BACKUP"`: the four files CR-020 names, and `BackupWorker.kt` | Yes |

**Untrue after the edits?**
- *The three contracts:* only the case of R-1. The known gap's wording is true of the planned code.
- *The port's javadoc* keeps "v5" by ruling 183. Old line references to `BackupWorker.kt` and `State.java` in the contracts were already out of date.

**IC-3, "Checked by reading".** The plan has the developer read the contracts at I6 step 4. At that point K-5 and the CNTR-006 marker still stand, and IC-3 speaks of "when the story closes". Nobody is named for the reading after the edits: **R-2**.

## 10. Other approved artifacts

- **REQ-MODERNIZATION-020:** Z-5 and Z-6 agree with the plan. Two backups can no longer select the same SMS at the same time. A Skip can still raise the watermark beside a backup, and Z-6 says so. The sentence on "another backup" before the next one rightly stays.
- **README (E-12):** no approved requirement or design quotes the changed sentence. The README line references in CNTR-005 and REQ-020 point above it and do not move.
- **DES-MODERNIZATION-007, `:89`** calls `SmsSyncState` "an 11-constant enum". It describes the code before that migration and binds nothing. Observation only.

## 11. Front matter

`integration_contracts` is `[]`. The body names all three contracts, and all three are `approved`. The sprint plan's contract gate accepted this for U-086, and an earlier review recorded that the framework's check passes either way. Observation: **R-6**.

## Recommendations

None blocks the build. None needs a change to code or tests, so no blob of the plan has to move.

| # | Place in the plan | What |
|---|-------------------|------|
| R-1 | 2.4 ("Not replaced"), 9 ("Not claimed"), 10 (row PO-P) | Name the story's limit 5: if the main screen is destroyed during the wait, the waiting state stays until the next backup or restore started there, or the end of the process. Hand it to PO-P's story |
| R-2 | 10, 12, I6 step 4 | Add a reading for IC-3 after Z-1 to Z-8, by the orchestrator or QA: the three contracts against the code at `END`, with the result recorded |
| R-3 | 5.2, 9 | Say in the log that these are read and not tested: auto backup off and on again during the wait; a broadcast that replaces a waiting broadcast, as one sequence; a wait at attempts above 4; and that a cancelled waiter made no provider query after the cancel (it follows from "no transport created", which the test asserts) |
| R-4 | 9 ("Only read"), F-1 | Add that the order is the order of reaching `lock()`, a moment after the failed `tryLock()`. Give the F-1 comment to the code review, since IC-4 asks for true comments |
| R-5 | 10, the line with `I3-suite.txt` | CR-020 asks for the end gate. Right after I6, run `u86 check SUITE $R` on the end gate's own results and keep the output as evidence |
| R-6 | 12 | The orchestrator may enter the three contracts in the story's `integration_contracts` |

## Not verified

- No test has run; "met" means that the planned text does what the sentence says.
- The plan's injections and its model of the order were not repeated.
- How WorkManager stops or replaces a waiting run on a device.
- The command in R-5 was read in the tool, not run.
