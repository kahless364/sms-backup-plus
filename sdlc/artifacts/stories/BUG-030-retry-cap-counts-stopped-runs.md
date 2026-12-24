---
type: bug
status: done
artifact_type: bug
severity: medium
priority: medium
complexity: low
parallel_eligible: true
iteration: 1
requirements:
  - REQ-MODERNIZATION-005
  - REQ-MODERNIZATION-015
design_docs:
  - DES-MODERNIZATION-005
integration_contracts:
  - CNTR-MODERNIZATION-004
dependencies: []
related_items:
  - BUG-024
  - BUG-029
  - U-015
  - U-070
  - U-071
  - U-073
  - U-074
  - U-075
  - U-076
  - CNTR-MODERNIZATION-004
  - DES-MODERNIZATION-005
  - REQ-MODERNIZATION-005
  - REQ-MODERNIZATION-015
platforms: []
tags:
  - workmanager
  - retry
  - backoff
  - inv-3
  - run-attempt-count
  - backup
  - restore
id: BUG-030
title: The retry cap refuses the fifth start of a backup or restore before it does any work, even when the earlier starts were only stopped by the system
domain: build
origin: code-review
updated_at: '2026-12-24T04:55:18.720Z'
resolution: done
---

# BUG-030: The retry cap refuses the fifth start of a backup or restore before it does any work, even when the earlier starts were only stopped by the system

## Description

`BackupWorker` and `RestoreWorker` begin with a check meant to keep the delay between retries at or below 300 s. The check looks at WorkManager's run-attempt count. From attempt 4, the fifth start, it returns `Result.failure()` without doing any work.

Two things are wrong with that:

- **The count is not a count of retries.** WorkManager raises it at every start. A start that ends because the system stopped the work, or because the process died, uses up an attempt like a retry does.
- **The check stands in the wrong place.** The 480 s it objects to is the delay that would *follow* a retry of attempt 4. By the time attempt 4 starts, its own wait (240 s, within the limit) is already over. Refusing the start prevents no delay; it only throws the start away.

So a backup that was stopped four times, each time after making progress, is refused at its fifth start and recorded as failed. No message is lost.

Found on 2026-12-22 by two plan gates of story U-074: `sdlc/artifacts/build/sprints/sprint-025/U-074/expert-depth-check.md` (S-2) and `contract-verification.md` in the same folder (section 2, "`runAttemptCount` after a stop"; O-2). Raised as its own bug by ruling 86 (decision appendix, Record 27). The second point above was found while writing this bug.

Code was read at commit `e2a9df01` with `git show`; its `app/` equals `fd70325a`. Story U-070 was committed while this was being written (`20035bfb`). It leaves the check and the four retries as they are and moves one of them, `BackupWorker.kt:275`, to `:282`. Marks used below:
- **read**: app code; the WorkManager 2.9.1 bytecode (`javap` on the AAR in the local Gradle cache); or the WorkManager 2.12.0 sources (sources JAR, same cache);
- **derived**: follows from what was read, not run;
- **not verified**.

The app uses WorkManager 2.9.1 (`app/build.gradle:155-156`).

**The chain:**

1. **The check** (read).
   - `BackupWorker.kt:128-137`: if `runAttemptCount > 0` and `BACKOFF_INITIAL_SECS shl runAttempt` exceeds `BACKOFF_MAX_SECS`, it logs a warning and returns `Result.failure` with reason `backoff_cap_exceeded` (`:135`). It stands before the `try` (`:146`), so nothing has been read or sent.
   - The constants are 30 and 300 (`WorkManagerScheduler.kt:102`, `:110`). `30 shl 3` is 240 and `30 shl 4` is 480, so the check bites from attempt 4.
   - **`RestoreWorker` has the same check** (`RestoreWorker.kt:151-158`), also before its `try` (`:165`).
2. **What raises the count** (read, 2.9.1).
   - `WorkerWrapper.trySetRunning` calls `incrementWorkSpecRunAttemptCount` at every start. The SQL is `run_attempt_count=run_attempt_count+1` (`WorkSpecDao_Impl$9`).
   - The worker receives the count as it was before this increment (`WorkerWrapper.runWorker`: count read at offset 363, `trySetRunning` at 573). The first run therefore sees 0.
3. **What does not reset it** (read, 2.9.1).
   - *A stop by the system:* `tryCheckForInterruptionAndResolve` calls `resolve(true)`. That sets `ENQUEUED`, the stop reason and the schedule marker, not the count.
   - *A process death:* `ForceStopRunnable.cleanUp` sets running work back to `ENQUEUED`, with a stop reason and the schedule marker, not the count.
   - *The worker's own retry:* `rescheduleAndResolve` sets the enqueue time to now and keeps the count, as it should.
   - *An `UPDATE` of periodic work:* `WorkerUpdater` copies the old count. After story U-076 the count therefore survives a phone restart (`sdlc/artifacts/build/sprints/sprint-025/U-076/expert-depth-check.md`, S-4).
4. **What resets it.**
   - *The end of a period:* `resetPeriodicAndResolve`, called for success and for failure (read, 2.9.1).
   - *A new enqueue:* under `REPLACE`, `EnqueueRunnable` cancels and deletes the old work and inserts the new `WorkSpec` (read, 2.9.1). Its count starts at 0 (`WorkSpec.kt:59`, 2.12.0). A **manual backup the user starts again** therefore begins at 0, and the cap does not misfire for it. Each new message does the same for `INCOMING` (`WorkManagerScheduler.kt:153`).
5. **What a retry's delay really is** (read, both versions).
   - `WorkSpec.calculateNextRunTime` gives `lastEnqueueTime + min(30 s × 2^(count − 1), 5 h)` (2.12.0 `WorkSpec.kt:431-436`; the same calculation in the 2.9.1 bytecode).
   - After the start at attempt N the stored count is N + 1. A retry of that run therefore waits 30 s × 2^N.
   - The retries wait 30, 60, 120 and 240 s. All four are allowed. Only a retry **of attempt 4** would wait 480 s.
   - The formula in the workers is right for the moment a run asks for a retry, and wrong as a condition for starting.
6. **What follows from a refusal.**
   - *One-time work* (incoming, manual, third-party broadcast, today's boot backup, restore): `handleResult` calls `setFailedAndResolve`; the work ends `FAILED` (read). An incoming backup then waits for the next message.
   - *The periodic regular backup:* the count is reset and the next run comes one whole interval later (read).
   - *What the user sees:* a manual backup or a restore shows an error (`MainViewModel.kt:249-251`, `:289-291`). `MainViewModel` observes only work started from the screen (`:146`, `:184`), so for automatic backups the refusal shows only in the log and in WorkManager's state (read).
   - *Nothing is lost:* the watermark moves only after a confirmed append (`BackupWorker.kt:417-423`), and the refused run touches nothing (read).
7. **WorkManager 2.12.0 behaves the same** (read). It increments at start (`WorkerWrapper.kt:481`), does not reset after a stop (`:438-445`) and resets at the end of a period (`:543`). It adds an experimental option that is off by default, `setBackoffForSystemInterruptions()` (`WorkRequest.kt:208`); see Suggested Approach (d).

**What the cap was meant to do.** INV-3 says: "Retry MUST be exponential, 30s initial, capped at 300s … The effective retry delay MUST never exceed 300s", realized "by capping retry scheduling" (CNTR-MODERNIZATION-004 `:280`). DES-MODERNIZATION-005 says the same (`:285`, `:482-484`). Both speak of the delay of a retry. Neither says that a backup gives up after four attempts, nor that a start may be refused.

**Why it matters now.** Story U-075 makes automatic backups ordinary jobs. The system may stop such a job after about ten minutes, or when its network constraint is lost (BUG-029, Suggested Approach, L5 and L6). The number of messages per run is unlimited by default (`Defaults.java:23`). A large backlog can then need several stopped runs, and the cap ends the work at the fifth start, exactly when there is most to do.

## Steps to Reproduce

**Unit level.** This needs the WorkManager test harness, as in `BackupWorkerIntegrationTest.kt:86-90`. Derived; not run for this artifact.

1. Register an SMS provider double with one message, and use a transport that records appends (`ProviderDouble` and `RecordingTransport` from story U-070's `LateVisibleSmsFixtures.kt`).
2. Build the worker with `TestListenableWorkerBuilder<BackupWorker>(context)`, `TestableBackupWorkerFactoryWithTransport(transport)` and `.setRunAttemptCount(4)`. The number stands for four starts that ended in a stop; the worker cannot tell the difference.
3. Call `doWork()`.
4. Observe: `Result.Failure` with reason `backoff_cap_exceeded`, no transport call, the message not backed up. With `.setRunAttemptCount(3)` the same message is backed up.

An existing test already pins this: `BackupWorkerIntegrationTest.doWork_backoffCapExceeded_returnsFailureWithReason` (`:176-187`) gives a worker at attempt 4 a transport that does not fail, and expects a failure.

**On a device: not run.** It would need story U-075's build, a backlog too large for one job window (or a way to make the system stop the job), and four stops of the same work with no new message in between, because a new message replaces `INCOMING` work. The log would show four stopped runs, then `W SMSBackup+: BackupWorker: backoff cap exceeded at attempt 4`.

## Expected Behavior

- A start is never refused because of how many starts came before it. A backup or restore the system stopped continues where it left off.
- The worker's own retries wait 30, 60, 120 and 240 s. When a run asks for a retry that would wait more than 300 s, the work ends as failed with reason `backoff_cap_exceeded`.

## Actual Behavior

- The fifth start of the same work returns `backoff_cap_exceeded` at once, whatever ended the first four.
- The same happens after four real retries: the fifth start waits 240 s and is then refused without trying.

## Evidence

| Evidence | What it shows |
|---|---|
| U-074 `expert-depth-check.md:117-139`, `:227-250` (S-2); U-074 `contract-verification.md:109`, `:171-173` (O-2) | The finding, from two independent gates |
| U-076 `expert-depth-check.md:362-378` (S-4) | The retry delays (30, 60, 120, 240 s); the count survives `UPDATE` |
| `service/BackupWorker.kt:125-137`, `service/RestoreWorker.kt:150-158` | The check, before any work, in both workers |
| WorkManager 2.9.1 bytecode: `WorkerWrapper` (`runWorker`, `trySetRunning`, `tryCheckForInterruptionAndResolve`, `resolve`, `rescheduleAndResolve`, `resetPeriodicAndResolve`, `handleResult`), `WorkSpecDao_Impl$9` and `$10`, `WorkSpec$Companion.calculateNextRunTime`, `ForceStopRunnable.cleanUp`, `WorkerUpdater`, `EnqueueRunnable` | What raises, keeps and resets the count; the delay formula |
| WorkManager 2.12.0 sources: `impl/WorkerWrapper.kt:423-451`, `:475-494`, `:524-551`; `impl/model/WorkSpec.kt:411-460`; `impl/utils/ForceStopRunnable.java:310-345`; `impl/WorkerUpdater.kt:67-80` | The same in the version story U-073 moves to |
| U-015 story `:140`; U-015 `plan.md:47-52` | The cap was specified at the retry, not at the start (Root Cause Analysis) |

**Existing tests of the cap** (`git grep` at `e2a9df01`, all in `app/src/test/java/com/zegoggles/smssync/service/`):

| Test | Pins the defect? |
|---|---|
| `BackupWorkerTest.inv3_backoffCap_atAttempt4_returnsFailure` (`:76`), `inv3_backoffCap_atAttempt3_doesNotCapYet` (`:93`) | No. The factory's transport throws `MailException`, so the run asks for a retry |
| `RestoreWorkerTest.inv3_backoffCap_atAttempt4_returnsFailure` (`:76`), `inv3_backoffCap_atAttempt3_doesNotCapYet` (`:95`) | No, same reason |
| `RestoreWorkerIntegrationTest.doWork_backoffCapExceeded_returnsFailureWithReason` (`:114`) | No, same reason |
| `BackupWorkerIntegrationTest.doWork_backoffCapExceeded_returnsFailureWithReason` (`:177`) | **Yes.** Nothing fails in this run except the check |
| Constants: `BackupWorkerTest:114`; `WorkManagerSchedulerTest:259`, `:274` | No |

## Acceptance Criteria

"Start" is the commit the fix story starts from. New tests go in a new class, `BackupWorkerRetryCapTest`, and a new class, `RestoreWorkerRetryCapTest` (working names). They use `TestListenableWorkerBuilder` with `setRunAttemptCount`.

- [ ] AC-1 (a backup start is never refused): with one SMS in the provider double and a recording transport, `BackupWorker.doWork()` at attempts 4, 10 and 64 returns `Result.Success`, with one append, the watermark at the confirmed date, and no log line containing "backoff cap exceeded". Test `start_afterManyAttempts_backsUp`. Attempts 4 and 10 are red at Start.
- [ ] AC-2 (nor a restore start): `RestoreWorker.doWork()` at attempt 4, with a transport that offers one message, restores it and returns `Result.Success`. Test `start_afterManyAttempts_restores`, red at Start.
- [ ] AC-3 (the cap still holds for the worker's own retries): when a run ends in `MailException`,
  - at attempts 0, 1, 2 and 3 it returns `Result.Retry`;
  - at attempts 4 and 64 it returns `Result.Failure` with reason `backoff_cap_exceeded`. Attempt 64 guards the arithmetic: `30L shl 64` is 30 again.

  This is checked at each of the four places that return a retry today: `BackupWorker.kt:167` and `:275`, `RestoreWorker.kt:197` and `:271`. Tests `ownRetry_withinCap_retries` and `ownRetry_beyondCap_fails`, one case per place.
- [ ] AC-4 (stops and retries mixed): the rule needs no knowledge of what ended the earlier starts. Any number of stops never refuses a start. If a run then asks for a retry of its own at attempt 4 or later, the work ends as failed even if some earlier starts were stops, because WorkManager would delay that retry by more than 300 s (Description, item 5). The KDoc of the new helper says so; AC-1 and AC-3 prove the two halves.
- [ ] AC-5 (existing INV-3 tests): all tests in the Evidence table pass unedited except one. `BackupWorkerIntegrationTest.doWork_backoffCapExceeded_returnsFailureWithReason` changes its **setup** only: the run must end in `MailException`, for example by disabling all backup types as `doWork_mailExceptionFromNoEnabledTypes_returnsRetry` (`:108-112`) does. Its assertions stay. Its comment "without calling the transport at all" is corrected. Reason: with an empty provider and no failure, that run now correctly succeeds.
- [ ] AC-6 (what is logged): when a retry is given up, exactly one `Log.WARN` line with tag `SMSBackup+` that begins `BackupWorker: backoff cap exceeded at attempt N` or `RestoreWorker: backoff cap exceeded at attempt N`. The beginning is today's, so the search patterns of the U-074 and U-076 device checks keep working. The existing `MailException` line stays. A start at attempt 4 or later writes the usual "starting backup" or "starting restore" line with its attempt number. Checked in the tests of AC-1 to AC-3.
- [ ] AC-7 (no message lost or duplicated):
  - `BackupWorkerWatermarkTest` and story U-070's tests pass unedited.
  - A new test runs a backup at attempt 3 that is cancelled after its first confirmed append, then a second worker at attempt 4 on the same data. Together the two runs append every message exactly once. Test `stoppedRun_thenAttempt4_continuesAboveTheWatermark`, red at Start.
- [ ] AC-8 (scope): `git diff --name-only <start> -- app/src/main` lists only `service/BackupWorker.kt`, `service/RestoreWorker.kt` and the one new helper file. No change to `WorkManagerScheduler.kt`: same policy, initial delay and constants.
- [ ] AC-9 (gate and counts):
  - `./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport` exits 0 at Start and at the end, with 0 failures, no more skipped tests than at Start, and no JaCoCo floor lowered.
  - The test count is recorded by the count rule (REQ-MODERNIZATION-015 AC-13 as amended by CR-016): at Start with its commit id, and at the end with the story's last commit. The difference equals the new tests, each named. No fixed count is stated.
- [ ] AC-10 (failure injections, each applied alone and restored by hash):
  - put the check back at the start of `BackupWorker.doWork`: AC-1 and AC-7 fail;
  - the same in `RestoreWorker.doWork`: AC-2 fails;
  - return a plain `Result.retry()` at each of the four places in turn: that place's case of AC-3 fails;
  - remove the overflow guard: AC-3 at attempt 64 fails.

### Integration Criteria (if fix modifies component boundaries)
- [ ] IC-1: `git grep -n "Result.retry()" -- app/src/main` finds one line, in the helper. A later retry cannot bypass the cap unnoticed.
- [ ] IC-2: CNTR-MODERNIZATION-004 v5, with the sentences under "Contract impact", is approved before the fix story is built.

## Impact Analysis

| # | Layer | Affected? | Where | Action |
|---|-------|-----------|-------|--------|
| 1 | Requirements | No | REQ-MODERNIZATION-005 `:56` ("30s/300s exponential backoff") | None; the fix meets it |
| 2 | Contract and design | Text only | CNTR-MODERNIZATION-004 `:280`, `:328`, and the v5 sentences drafted for U-074; DES-MODERNIZATION-005 `:285`, `:482-484` | "Contract impact" |
| 3 | Stories | Order | U-074 and U-075 (same two files); U-071 (its plan has text anchors in them); U-076 (its device check treats this refusal as not conclusive); U-073 (carries the new tests to 2.12.0) | "Placement" |
| 4 | Application code | Yes | `BackupWorker.kt`, `RestoreWorker.kt`, one new file | The fix |
| 5 | Tests | Yes | Two new classes; one existing test's setup | AC-1 to AC-7 |
| 6 | Build, manifest, vendored library | No | - | None |

Scope checked with `git grep` at `e2a9df01`: `backoff_cap_exceeded` occurs in two places in `app/src/main`, `runAttemptCount` is read in two, and `Result.retry()` is returned in four.

## Suggested Approach

Written by the Solution Architect on 2026-12-22. Advisory until story planning.

### Recommended: (e) apply the cap where the run asks for a retry, not where it starts

Remove the check from the top of both `doWork` functions. Replace the four `Result.retry()` returns with one helper in a new file, for example `service/WorkerRetry.kt`:

```kotlin
/** After attempt N, WorkManager delays a retry by 30 s * 2^N, whatever ended the earlier starts. */
internal fun retryOrGiveUp(runAttempt: Int, tag: String, site: String): ListenableWorker.Result {
    val delaySecs = BACKOFF_INITIAL_SECS shl runAttempt.coerceIn(0, 32)   // 32: no overflow
    if (delaySecs <= BACKOFF_MAX_SECS) return ListenableWorker.Result.retry()
    Log.w(tag, "$site: backoff cap exceeded at attempt $runAttempt (…)")
    return ListenableWorker.Result.failure(workDataOf("failure_reason" to "backoff_cap_exceeded"))
}
```

- **Why the worker need not tell a stop from a retry.** WorkManager does not apply the result of a stopped run (2.9.1: `onWorkFinished` calls `tryCheckForInterruptionAndResolve` first, and `handleResult` only if that finds no stop). A stopped run therefore never reaches the cap in effect. Only a run that asks for a retry does.
- **INV-3 holds exactly.** The formula gives the delay WorkManager will really use, including when stops have raised the count.
- **One more real attempt.** Today attempts 0 to 3 work and attempt 4 is refused. With the fix attempt 4 works too, after the same 240 s wait.
- **No stored state**, no new library call, the same on 2.9.1 and 2.12.0.

Three consequences, stated so that the plan does not discover them:

1. **Waits after many stops can exceed 300 s.** WorkManager also applies its delay to stopped work, counted from the last enqueue, which a stop does not move. The table shows when stopped work may start again (derived from the formula).

   | Starts so far | Earliest next start, after the last enqueue |
   |---|---|
   | 4 | 4 min |
   | 7 | 32 min |
   | 9 | 2 h 8 min |
   | 11 or more | 5 h (the library's maximum) |

   With runs of about ten minutes there is no extra wait until about the ninth start. The start is never later than 5 h after the last enqueue, plus whatever the system adds. For periodic work the last enqueue is the end of the previous period. This is a resume, not a retry, but INV-3 has to say so ("Contract impact"). It is still better than today, where the work ends.
2. **Nothing limits starts any more.** Today the check also ends a crash loop: a run whose process dies every time is refused at the fifth start. After the fix WorkManager keeps restarting it, as it does by default for any worker. No such crash is known. A higher limit on starts is not recommended, because it would bring this bug back for a larger backlog. A guard on "no progress since the last start" would need stored state and belongs in its own story if it is ever needed.
3. **A mail failure after many stops ends one-time work** (AC-4). The next trigger continues above the watermark.

### Options compared

| Option | What the library allows | INV-3 wording and tests | Verdict |
|---|---|---|---|
| **(a) Count only the worker's own retries**, in a stored counter | Work progress does not serve: it is deleted when a run returns a retry (`WorkerWrapper.onWorkFinished`), and all progress is deleted by `ForceStopRunnable.cleanUp` (2.12.0 `:339`). Output is stored only at success or failure. A preference keyed by work id would survive, but needs cleaning up | Would **break** INV-3: after four stops and one retry the counter says 1, but WorkManager waits 480 s | Rejected: more state, wrong result |
| **(b) Cap by elapsed time** | The worker is not given its enqueue time or its last delay; it would have to store them | A long stopped run looks like a long backoff, so a stop is still mistaken for a retry | Rejected |
| **(c) Drop the app's cap** | WorkManager's own ceiling is `MAX_BACKOFF_MILLIS` = 18,000,000 ms, 5 h (read, both versions) | The 300 s limit no longer holds. That is a change of INV-3's value, which the contract classes as a behavioural break (`:309`). Three or more tests change | Rejected: gives up a requirement to fix a misplaced check |
| **(d) Use the stop reason** | `getStopReason()` exists in 2.9.1 but is marked for API 31 and later (minSdk is 24); below 31 the library passes "unknown". It describes the current run. The next run cannot read the previous reason: `trySetRunning` sets it back to "not stopped" (-256) before the worker starts | Unchanged, but it cannot be built | Rejected |
| (d2) `setBackoffForSystemInterruptions()`, 2.12.0 only | Experimental. Moves the enqueue time to now at every stop and does not reset the count | The refusal stays, and waits after stops grow | Rejected; story U-073 should leave it off |
| **(e) Cap at the retry** | Needs only `runAttemptCount` | The rule is unchanged and now met exactly; two passages get clearer text; one test's setup changes | **Recommended** |

### Interactions

- **U-074.** Its `rethrowIfCancelled` is the first statement of the broad catches. The four retry places are typed `MailException` catches, which U-074 leaves alone (plan 2.3), so the two changes do not overlap in lines. A run that meets a stop as a `MailException` at attempt 4 or later writes the "backoff cap exceeded" line although WorkManager ignores the result. Device checks already decide by WorkManager's own line (ruling 85). U-074 plan 2.7 item 8 describes today's behaviour and becomes history.
- **U-075.** It makes stops common for automatic backups, and so makes this bug reachable. It moves lines in both `doWork` functions but keeps the check. A manual backup that entered the foreground is not stopped by the job scheduler (BUG-029, L4), so for manual work the remaining causes are process death and real retries.
- **Periodic work.** The end of a period resets the count, so the rule applies within one period. After U-076 the count survives a restart within a period; with the fix that no longer matters.
- **U-073 (WorkManager 2.12.0).** Nothing the fix relies on changes (Description, item 7). Its new tests are carried over unedited.

### Contract impact (for the v5 change record; Record 27, rulings 86 and 87)

The rule in INV-3 does not change, and `:310` classes the worker-side mechanism as non-breaking. These sentences change:

1. **`:280`, INV-3, realization.** Today: "the **300s cap is re-imposed at the worker** by capping retry scheduling." New: "the **300s cap is re-imposed at the worker, at the point where a run asks for a retry**: when WorkManager would delay that retry by more than 300s, the run returns `Result.failure()` instead of `Result.retry()`. The cap never refuses a start."
2. **`:280`, INV-3, clause.** After "The effective retry delay MUST never exceed 300s." add: "A start that resumes work the system stopped, or work whose process died, is not a retry. Its wait is WorkManager's own, at most 5h after the last enqueue."
3. **`:328`.** Today: "with the effective delay capped at 300s at the worker." New: "and a run whose retry would be delayed by more than 300s returns `Result.failure()` instead (INV-3)."
4. **The v5 text drafted in U-074's `contract-verification.md:135`.** Its last sentence, "A stopped run counts as a run attempt, so stops count towards the worker's INV-3 cap, and the attempt that exceeds the cap returns `Result.failure()`", describes the defect. Replace it with: "A stopped run counts as a run attempt. Stops therefore lengthen the delay of a later retry and can bring it over the INV-3 cap, but no number of stops refuses a start."

If v5 is approved before the fix is built, it needs an entry in a "Code not yet at v5" list until the fix story closes.

DES-MODERNIZATION-005 `:285` and `:482-484` can take the words of item 1 in the same record. `:484` claims "exact behavioral parity" with the legacy scheduler; see Not verified 3.

### Placement

**Directly after story U-078, before the small story that cancels waiting backups, and before U-073.**

- **After U-074 and U-075:** they edit the same two files.
- **After U-071 and U-072:** U-071's plan is written and has text anchors in the workers. Inserting a story before it means re-deriving its start state for a defect that loses nothing.
- **After U-076 to U-078:** no shared file. U-076's device check already records this refusal as "not conclusive".
- **Before the cancel story:** neither needs the other. Both wait for contract v5, and this one is smaller.
- **Before U-073:** the new tests then guard the WorkManager upgrade.

If a device check or the owner's daily use shows the refusal earlier, it can move to directly after U-074.

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` (`:125-137`, `:167`, `:275`; KDoc `:77-81`) | Refuses to start from attempt 4; returns plain retries | Check removed (`runAttempt` stays for the log line `:144`); two returns go through the helper; KDoc corrected |
| `app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt` (`:150-158`, `:197`, `:271`) | Same | Same |
| `app/src/main/java/com/zegoggles/smssync/service/WorkerRetry.kt` (new) | - | The helper |
| `app/src/test/java/com/zegoggles/smssync/service/BackupWorkerRetryCapTest.kt`, `RestoreWorkerRetryCapTest.kt` (new) | - | AC-1 to AC-3, AC-6, AC-7 |
| `app/src/test/java/com/zegoggles/smssync/service/BackupWorkerIntegrationTest.kt` (`:169-187`) | Pins the refusal | Setup and comment of one test (AC-5) |

Line numbers are those of `e2a9df01`. Story U-070 has moved one (`:275` is `:282` at `20035bfb`), and U-075 and U-074 will move more; the plan locates the places by their text.

## Existing Behavior to Preserve

- Exponential backoff from 30 s; the worker's own retries at 30, 60, 120 and 240 s; never a retry delayed by more than 300 s.
- The failure reason `backoff_cap_exceeded` and the beginning of its log line.
- Which exceptions lead to a retry and which to a failure. In particular, a `MailException` during the token refresh stays a failure (`BackupWorker.kt:467-470`, `RestoreWorker.kt:665-668`).
- `RestoreWorker` refreshes the message threads before it returns a retry (`:270`).
- The watermark moves only after a confirmed append; the restore checkpoint is unchanged.
- The cancellation behaviour of stories U-067 and U-074, and the foreground handling of U-075.

## Verification Steps

Run Gradle in a shell without `MSYS_NO_PATHCONV`.

1. **Start (AC-9).** Run the gate; record the count with the commit id.
2. **Red run.** Write the new tests and run them on unchanged code. AC-1 (attempts 4 and 10), AC-2 and AC-7 fail with `backoff_cap_exceeded`. AC-3 at attempts 0 to 4 passes. Record the result at attempt 64; it is not a proof of the defect, since `30L shl 64` is 30 and today's check lets that start through.
3. **Fix**, then a green run of the new tests.
4. **Regression (AC-5, AC-7).** Existing tests pass; `git diff <start> -- app/src/test` shows only the one edited test besides the new files.
5. **Failure injections (AC-10)**, each alone.
6. **Scope (AC-8, IC-1).** Run the `git diff --name-only` and the `git grep`.
7. **End (AC-9).** Gate and count with the story's last commit.
8. **Contract (IC-2).** Read the approved v5 text against the code.

No device run is required: the change is fully visible to unit tests, and reaching four stops on a device is not practical. If a later device check happens to show a start at attempt 4 or higher, keep its log.

## Root Cause Analysis

- **When it entered.** Commit `3c5778bb` (2026-06-03, story U-015) added the check to both workers. `git log -S"backoff_cap_exceeded" -- app/src/main` finds no other commit.
- **What was asked for.** The story put the cap at the retry: "if `doWork()` returns `Result.retry()` and the elapsed backoff duration … would exceed 300s, the worker caps the effective retry by returning `Result.failure()` instead" (U-015 story `:140`). The plan said the same: "returns `Result.failure()` instead of `Result.retry()`" (U-015 `plan.md:49-52`).
- **What was built.** The check went to the top of `doWork`, where it replaces the run rather than the retry.
- **Why it was not caught.**
  - The story asked for a test that "constructs the worker at attempt count N and asserts `Result.failure()`". A check at the start passes that test as well as a check at the retry.
  - U-015's QA and code review checked the arithmetic, not the position (`qa-results.md:61-67`, `review-code.md:25`).
  - No test ran a worker at attempt 4 that had work to do and could do it.
  - That WorkManager also counts stops was not considered. Until U-075 it seldom mattered.

## Technical Context

- **Severity: medium.** No data is lost, and the next trigger or period continues. But the refusal ends a backup that was making progress, and it does so when the backlog is largest. A manual backup or restore shows an error that has no real cause. Not **high**: it needs four unfinished starts of the same work, and any new message resets the incoming backup's count. Not **low**: story U-075 makes it easier to reach, and with the longest regular interval the delay can be a day.
- **Priority: medium.** It should be fixed in sprint 025, before the library upgrade, but nothing waits for it.
- **Complexity: low** (the scaffold said medium). One small helper, four call sites, no stored state, no scheduler change, no device run.
- **Origin: `code-review`** (kept): found by plan gates reading the library.
- **Attempt numbers.** "Attempt 4" is the fifth start; the count begins at 0.

## Supporting Documentation

- `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` (v4; `:280`, `:309`, `:310`, `:328`)
- `sdlc/artifacts/design/modernization/DES-MODERNIZATION-005-workmanager-scheduler-design.md` (`:285`, `:294-300`, `:380`, `:482-484`)
- `sdlc/artifacts/requirements/modernization/REQ-MODERNIZATION-005-migrate-scheduler-to-workmanager.md` (`:56`); REQ-MODERNIZATION-015 AC-13 as amended by CR-016 (count rule)
- `sdlc/artifacts/build/sprints/sprint-025/U-074/expert-depth-check.md`, `contract-verification.md`, `plan.md` (2.3, 2.7 item 8)
- `sdlc/artifacts/build/sprints/sprint-025/U-076/expert-depth-check.md` (S-4, S-6)
- `sdlc/artifacts/build/sprints/sprint-001/U-015-coroutineworker-backup-restore-rewrite.md` (`:140`); `sdlc/artifacts/build/sprints/sprint-001/U-015/plan.md` (`:47-52`)
- Decision appendix `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md`, Record 27 (rulings 85 to 87)

## Implementation Notes
<!-- Added by agents during build -->

**Closed by the orchestrator on 2026-12-24.** Fixed by story U-081 (commit `59e7eca3`, closed 2026-12-23): neither worker refuses a start by its attempt number; the retry cap counts only runs that asked for a retry. Contract item K-3 was deleted at that story's close (CR-018, close-out edit X-4). Tests for the automatic types at a high attempt number were added by story U-083.

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

### For the product owner

Nothing to decide. The fix restores what the contract already says.

### Observations outside this bug

- **The app gives up after about seven and a half minutes of mail failures.** The four waits add up to 450 s, plus the time of the attempts. The contract caps the *delay* at 300 s and does not say how many retries there are; giving up was U-015's way of meeting the cap. The U-015 story named an alternative, a new request with a 300 s delay. This bug keeps the giving up. If outages of the mail server ever prove a problem, that is a separate change.
- **`MailException("No backup types enabled")` is retried** (`BackupWorker.kt:489-492`, `:164-167`). No retry can cure a setting. Unchanged here.
- **The status screen shows no reason for a failure.** `MainViewModel` maps every failed backup to "BackupWorker failed" (`:249-251`) and does not read the failure reason. Already noted for v5 in U-074's `contract-verification.md:136`.

### Not verified

1. Nothing was run for this artifact: no Gradle, no test, no device. The test results named here, including which existing tests pass unedited, are derived from the code.
2. How the system's job scheduler spaces the restarts of a stopped job. It may add its own delay to the waits in the table.
3. Whether the legacy scheduler (Firebase JobDispatcher) went on retrying at 300 s or gave up. Its library was not read, so "exact behavioral parity" in the design is not confirmed.
4. How often the system stops a backup job in practice, and how large a backlog must be to need five starts. The ten-minute figure is from BUG-029, L5.
5. In which WorkManager version `getStopReason()` first appeared. It is present in 2.9.1.
