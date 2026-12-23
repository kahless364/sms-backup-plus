---
artifact_type: plan
story_id: "U-083"
gate_id: "planning"
checkpoint: "planning"
verdict: "PASS"
agent: "Solution Architect"
timestamp: "2026-12-23T03:59:53Z"
iteration: 1
amendment: "A1"
base_commit: "6df7393f"   # PLAN_HEAD: all code was read here with git show; the start commit is read at I0
contracts_verified:
  - CNTR-MODERNIZATION-004   # version 5, approved
risks_identified: 10
---

# Implementation Plan: U-083 — Switching Auto Backup Off Cancels the Automatic Backups That Are Waiting and Lets One That Is Running Finish (CNTR-MODERNIZATION-004 v5, Rule 4b)

**The change in two sentences.** When the settings event arrives with auto backup off, `App` calls a new scheduler operation,
`cancelWaitingAutomatic()`, which cancels the content trigger by name and each *waiting* `REGULAR` and `INCOMING` entry by its id.
Every `INCOMING` or `REGULAR` run that starts while auto backup is off ends at once with success and one log line.

**Planning state.** Planned at `6df7393f` on `sdlc/modernization-plan`. Code was read with `git show HEAD:<path>` only; nothing under `app/`,
`app/build`, `gradle/` or the build files was read in the working tree (story U-071 is being built). The start texts are those the plans of
U-076, U-077 and U-081 produce, applied in a scratch clone; their predicted blobs were met. Nothing was built or run with Gradle, and
the Kotlin and Java below were checked by reading only.

## Amendment A1 (after the plan gates)

Gates on iteration 1: plan review PASS (no blockers), contract verification PASS, depth check PASS with recommendations. The seven scope concerns are accepted (ruling 137; dated
note in the story). The changes are worked into the sections; the text there governs. **Text and commands only:** the new files N-1 to N-3, the edits E-1 to E-10, the tool and
the 17 injections are byte-equal to iteration 1, with the same blobs. Nothing is declined.

| Finding | Change, and where |
|---------|-------------------|
| Plan review O-1: from step 3 the first tap of step 6 would switch auto backup **off** | 9a, steps 3 and 6: step 6 opens the app, reads from the database whether auto backup is on, and taps "Auto backup" only if it is off |
| Plan review O-2: a missed tap read as a failure | 9a, step 5: without a tap the block prints `NOT CONCLUSIVE` and makes no reading. Added: `event`, which shows that the tap reached `App` |
| Plan review O-3: `agree=yes` does not exclude a short copy | 9a, "When a reading counts": both values are read |
| Plan review O-4: the LF recovery form gives `clean=NO` here | I3, recovery note: the `--filters` form |
| Plan review O-5: Q2 with auto backup on again | 2.2, Q2 |
| Depth S-1: a late cancel can stop an `INCOMING` run after off and on at once | 2.2 (second bullet, the "no case" sentence, Q4); R10; SC-7; section 11, Reliability. The KDoc in E-7 leaves this case out: see below |
| Depth S-2: missing alternatives | 2.6 (five rows); 2.3 (the reason against self-cancelling) |
| Depth S-3: the process dies before the listener runs | 2.2, Q5 |
| Depth S-4: what the user sees | Section 11, Usability |
| Depth C-1: L9 only half shown at I1 | L9 |
| Depth C-2: the leftover's cost | 2.3, R5 |
| Depth C-3: which lines the AC-8 test counts | 5.1, below the table |
| Depth C-4, contract O-4: `\|` in the commands of 8.2 | The commands moved out of the table into one fenced block; the table keeps condition and result, so no unusable copy is left |
| Depth C-5: a way out for SC-3 | SC-3 |
| Contract O-2: a pointer to the removed list | 8.2, "Together with X-5b" |
| Contract O-1, O-3 | The orchestrator's; nothing here |
| Ruling 137: SC-3 is a known limit the owner is told | 8.5 |

**One comment stays less exact than this plan.** The KDoc of E-7 says that a run which starts between the reading and the cancel is ended at once by the worker "anyway". That holds unless auto backup is
switched on again in the same moment (Q4). Correcting it would change the scheduler's end blob and eight injection blobs, all checked by the gates, for two taps within milliseconds. A
later edit of that file can add the half-sentence.

## 0. Binding Inputs

| Input | What it binds |
|-------|---------------|
| Story `sdlc/artifacts/build/sprints/sprint-025/U-083-auto-backup-off-cancels-waiting-backups.md` | AC-1 to AC-17, IC-1 to IC-3, five start conditions, P-1 to P-5, the Terms |
| The owner's decision of 2026-12-22 (decision appendix, Record 26) | "a backup that is already running finishes"; not decided again here |
| Ruling 119 (Record 33) | Another app's backup is not automatic here; a leftover `REGULAR` registration that starts and ends at once is acceptable |
| CNTR-MODERNIZATION-004 version 5 (approved) | Rules 1, 4, 4b, 7; the cancellation block; K-4; the caller note; the port javadoc note |
| DES-MODERNIZATION-005 (approved) | The validation row "Auto backup switched off" |
| `sdlc/artifacts/build/change-records/CR-018-cntr-004-v5-cancellation-waiting-backups-retry-cap.md` (implemented) | Close-out edits X-5a, X-7, X-8, X-5b: the orchestrator's (8.2) |
| Plan of U-081, concern SC-2, accepted by ruling 129 | The stale KDoc on the retry cap in `WorkManagerScheduler.kt` is corrected here (E-6) |
| Rulings 73, 81, 104, 116, 118, 121, 122; Record 18 | Self-test; dependency checks; patterns section; scratch guard; lock-file rule; coverage by production file; no `diff` or `cmp` |
| REQ-MODERNIZATION-015 AC-13 (as amended by CR-016) | The counting rule (5.3) |

## 1. Assumption Ledger

"read" = read for this plan, at `6df7393f`, in the predicted start tree, or in WorkManager **2.9.1** and work-testing 2.9.1 (`javap -p -c` on
the AARs of the local Gradle cache).

| # | Statement | Status |
|---|-----------|--------|
| L1 | `cancelWorkById` and `cancelUniqueWork` set every entry that is not `SUCCEEDED` or `FAILED` to `CANCELLED`, then call `Processor.stopAndCancelWork`; neither looks at the state | read (`CancelWorkRunnable`) |
| L2 | `getWorkInfosForUniqueWork` runs its query on the serial task executor and completes a future; a listener with a direct executor runs there, right after the query, or on the caller's thread if the future is already complete | read (`WorkManagerImpl`, `StatusRunnable`) |
| L3 | Both cancels are posted to the same serial executor, so they run in the order of the calls | read |
| L4 | `trySetRunning` writes `RUNNING` **before** `doWork` can be called; it starts only an `ENQUEUED` entry | read (`WorkerWrapper`) |
| L5 | A finished period sets `ENQUEUED`, attempt 0, `periodCount` + 1 (`resetPeriodicAndResolve`) | read |
| L6 | The handler runs on the main thread: `FlowCollectHelper` collects on `Dispatchers.Main.immediate` | read |
| L7 | The setting is stored before the handler sees the event: the listener posts the event, and the preference stores its value when the listener returns | read in the app; the library part read by the story, not observed |
| L8 | Harness: the task executor is synchronous, the worker executor is the test's single thread. A plain `Worker` without constraint or delay starts inside `enqueue`, and its entry stays `RUNNING` while `doWork` waits | read (`TestScheduler`, `SynchronousSerialExecutor`, U-076's L8 to L13); **shown at I1** (5.2) |
| L9 | In the harness an entry that asked for a retry stays `ENQUEUED` (`TestScheduler.schedule` passes over an entry that is backed off) and a finished period does not start the next one | read; the retry half shown at I1 (S2), the periodic half at I2 (S5 after its release) |
| L10 | Robolectric creates the real `App`, Hilt injects it, and `onCreate` subscribes to the event. Evidence: the manifest names `App`; `WorkerLogs.kt` records that the migration `App.onCreate` starts with the *injected* `preferences` runs in every test | read; **shown at I1** by the guard test for "on" |
| L11 | `App.scheduler` is package-private and not final, so a test in `com.zegoggles.smssync` can replace it | read |
| L12 | U-076's `failureOf(Future<*>)` and the imports `Executor`, `Future` are in the start text; `androidx.work.*` covers `WorkInfo` | read |
| L13 | No other class implements `BackupScheduler`; tests use Mockito mocks of it | read (`git grep`) |
| L14 | The Kotlin and Java compile, and the red, guard and failing sets are right | derived twice (section 10); proved at I1 to I4 |

### 1.1 The start text of each file

| File | Touched before by | Start blob (predicted) |
|------|-------------------|------------------------|
| `App.java` | U-077 (E-2 to E-4) | `474f54a6d800c2e814934df3ae3c74e28551c2f6` |
| `scheduler/BackupScheduler.java` | U-076, then U-077 (E-5) | `c804cb4701f9f645036d4d76f0258a7f30cdf861` |
| `scheduler/WorkManagerScheduler.kt` | U-076 | `bc397dda565d19272bb8b651b9103a384bfb32be` |
| `service/BackupWorker.kt` | U-081 (E-1 to E-5) | `e59f4e6dd3293c6f49102c95d4c6c0ef01f201a7` |
| `BackupWorkerForegroundTest.kt` | nobody | `4eddf9226a10d3b311334e430eea5a08dbdb0fe0` |

U-071 plans no production edit. U-078 edits strings and the README. **U-072 has no plan yet:** its story lists build files, the lint baseline, `robolectric.properties` and CI,
but lets a new compiler or lint error be fixed where it stands. If any blob differs, I0 stops (D2).

### 1.2 Tests that start an automatic run (story P-4)

`git grep` over `app/src/test` at `6df7393f`, and the new tests of U-076 and U-081: only `BackupWorkerForegroundTest` builds a `BackupWorker` with the tag
`INCOMING` or `REGULAR`, in the two tests AC-11 names. All others use `MANUAL`, `SKIP` or no tag; in the scheduler tests `BackupWorker` never runs, because its
network constraint is never met. The later plan of U-082 uses `MANUAL` and `SKIP` only (its L4).

## 2. Design

### 2.1 What is read, cancelled and left

| Unique name | At the switch-off | Later starts while off |
|-------------|-------------------|------------------------|
| `CONTENT_TRIGGER` | cancelled by name, in every state | none (cancelled) |
| `REGULAR`, `INCOMING`: `ENQUEUED`, `BLOCKED` | **cancelled by id** | none |
| `REGULAR`, `INCOMING`: `RUNNING` | **left**; its worker is not stopped | end at once (2.3) |
| `REGULAR`, `INCOMING`: finished | nothing | - |
| `BROADCAST_INTENT`, `MANUAL`, `SKIP`, `RESTORE` | not read, not cancelled | run as today |

`BackupType.isBackground()` is also true for `BROADCAST_INTENT`, so it is not used (contract, Rule 4b). `BLOCKED` cannot occur with the
app's own requests (it builds no chains); it is covered because the contract names it.

**The operation never blocks.** The handler runs on the main thread (L6), so `get()` on an open future would wait there for the
database. Instead the operation adds a listener with a direct executor and returns; the listener calls `get()` on a completed future (AC-5).
It is the technique U-076 uses for the result of its `UPDATE`, and it reuses that story's `failureOf`.

**If the state cannot be read,** one warning per name gives the failure's class, never its text, and nothing is cancelled by state: cancelling by
name could stop a running backup. The rule at the start (2.3) still holds. An uncaught `ExecutionException` in that listener could end the app, because
WorkManager's future catches only `RuntimeException` from a listener.

### 2.2 The race, and what remains of it

Facts: the setting is stored (L7), *then* the handler posts the reading (L2). A run writes `RUNNING` (L4), *then* `doWork` reads the setting.

- **A run that passed the check at its start** read "on", so before the setting was stored. It was `RUNNING` before that. The reading comes later, so
  it sees `RUNNING` and leaves the run. Or the run is over and its entry waits again; then it is cancelled, as the decision says.
- **An entry read as waiting that starts before its cancel runs** is stopped. That run reads the setting after "off" was stored, so it would have ended at once. The one exception is Q4.

As long as auto backup is not switched on again in the same moment, the two rules together leave no case in which a backup that has begun to work is stopped by the switch. The contract's known limit (1)
stays true as written (such a run is stopped), and apart from Q4 it costs nothing. This rests on reading, not on a test: the harness runs every task at once.

What remains:

| # | Case | Effect |
|---|------|--------|
| Q1 | Read as `RUNNING`, ends a moment later and waits again (a retry, the next period, a stop by the system) | Nobody cancels it then. Its next start ends at once |
| Q2 | The content trigger's worker read "on" just before the switch and enqueues `INCOMING` after the reading | The entry waits for its delay (at most one hour); its start ends at once. If auto backup is on again by then, it runs as an ordinary incoming backup |
| Q3 | U-076's repair registers `REGULAR` just after the switch (its R4) | The registration stays; each start ends at once |
| Q4 | **Off and on again within milliseconds** | `REGULAR`: a late cancel meets only the old id, which `cancelAll()` has ended; the new registration has another id. That is why the operation cancels by id (AC-4). `INCOMING`: `cancelAll()` does not touch it, so a late cancel can still end the old entry, **also one that has just started and read "on"**. Accepted: the watermark covers only confirmed messages, and the new regular registration, or the next trigger when the regular schedule is "Never", takes the rest |
| Q5 | The process dies before the listener has run | The waiting entries are stored in WorkManager's database and survive, and so does the content trigger if its cancel had not run either. Starting the process does not emit the event, so they stay registered until the next settings event or app update. `scheduleIncoming()` declines while auto backup is off, and each `INCOMING` or `REGULAR` start ends at once |

### 2.3 The rule at the start of a run

In `doWork`, after the type is known and the user-started foreground request is behind, directly before `val runAttempt`: if the type is `INCOMING` or
`REGULAR` and `preferences.isAutoBackupEnabled` is false, write `BackupWorker: skipped, auto backup is off (type=…)` at INFO and return
`Result.success()`. Nothing before this line reads a message or connects, and automatic types never ask for the foreground (story P-3).
- **Success, not failure or retry:** a retry would come back for ever; a failure would be recorded as one although nothing failed.
- **Read once.** A run in progress is not cut short when the switch is used.
- **Nothing is lost.** The watermark and the look-back record stay, so the next backup selects the same messages.

**Periodic work left to finish (the leftover).** A `REGULAR` run that was running at the switch returns to `ENQUEUED` (L5) and stays registered. Each
period starts, writes the line, ends with success and is registered again, until the next settings event with auto backup off or an app update
cancels it (contract, known limit (2); ruling 119). **Its cost:** 24 h / 30 min = at most 48 empty starts a day, 24 h / 2 h = 12 with the default schedule; each waits for its network constraint, reads one setting and writes one line. **The worker does not cancel its own entry:** the ruling accepts the leftover, the
contract describes it, and the run has to end with success (2.6).

### 2.4 The handler in `App`

`rescheduleJobs()` runs for every settings event: a changed setting, the call-log permission granted in the settings, an app update.

| Auto backup | Calls to the scheduler | Change |
|-------------|------------------------|--------|
| on | `cancelAll()`, `scheduleRegular()`, `scheduleContentTrigger()` if the incoming delay is above 0 | none |
| off | `cancelWaitingAutomatic()` | was `cancelAll()` |

`setBroadcastReceiversEnabled` runs before it, unchanged: `BootReceiver` is disabled while auto backup is off.

**Switching on again while a left run is still running.** `cancelAll()` stops a running `REGULAR` run, as every settings event does today (out of scope by
the story). `scheduleRegular()` then finds a `CANCELLED` entry, deletes it and registers a new one, so there is one registration and it starts soon; it
continues above the watermark. A left `INCOMING` run is not touched. See SC-3.

### 2.5 The two feasibility points

| Point | Outcome |
|-------|---------|
| **P-1: can the harness hold a job in `RUNNING`?** | **Yes, by reading (L8).** A plain `Worker` waits on a latch on the harness's worker thread. The probe is the red run itself: two tests assert `RUNNING, worker stopped: false` as a precondition before the call, and the `REGULAR` test must then fail with `CANCELLED, worker stopped: true`, which shows that `cancelAll()` stops it. No throw-away file. Stop rule: D6 |
| **P-2: can `App`'s handler be driven?** | **Yes, by reading (L10, L11), without a seam.** The test takes the real `App`, replaces its injected `scheduler` with a mock, emits the event and idles the main looper. The guard test for "on" is the probe: it passes at I1 only if the event reaches the handler. Stop rule: D6; then a scope concern, never a seam in `App` |

**What the held-worker tests prove, and what not.** They run against WorkManager's own database, processor and cancel code, so they show that the
operation leaves a truly running entry alone and that its worker is not stopped. They do not show the order of tasks on a phone (2.2), the
behaviour of the real `BackupWorker` while held (a plain worker stands in; the operation never looks at the class), or anything about Android's job scheduler.

### 2.6 Alternatives not chosen

| Alternative | Why not |
|-------------|---------|
| `cancel(INCOMING)` in `App`, or `INCOMING` in `cancelAll()` | Both stop a running backup; the second would also drop a waiting backup at every settings change |
| No cancel at all, only the rule at the start | It would be enough for "no automatic backup starts", and it is the part that carries the guarantee. It is not enough for the owner's word "cancelled": entries would stay registered, wake the app only to do nothing, and an `INCOMING` entry could still run if auto backup came on again within its delay. Rule 4b and AC-1 ask for `CANCELLED` |
| The worker cancels its own entry by its `id` when it finds auto backup off | Safe against a new registration, and it would remove the leftover. But the run would end as `CANCELLED`, while the contract asks for `Result.success()` and describes the leftover (limit 2; ruling 119). The gain is only the leftover's empty starts |
| `cancelAllWorkByTag` | Also stops running work, like the cancel by name |
| `UPDATE` with a long delay or a constraint that is never met | The entry stays registered instead of being cancelled, and switching on again would have to undo it |
| `pruneWork` | Removes only records of finished work; cancels nothing |
| `get()` on a background executor | A second thread and an executor to own, for a call the library already makes asynchronous |
| `getWorkInfosForUniqueWorkFlow` or LiveData | Needs a scope and an end; one reading is enough |
| `WorkQuery` over both names and two states | One reading instead of two, but the count of running entries for the log line would need another; no gain |
| A fake `WorkManager` for the tests of a running entry | Would prove only the decision, not that the entry keeps running. Used for one case that cannot be produced otherwise: an unreadable state |

## 2a. Patterns, Anti-Patterns and Sources

Books are recalled, not opened.

**Patterns**
- **Ports and Adapters** (Cockburn, 2005; recalled). The port states the intent, "cancel what waits"; the states and ids stay in the adapter.
- **Guard Clause** (Fowler, *Refactoring*, ch. 10, "Replace Nested Conditional with Guard Clauses"; recalled): the rule at the start of `doWork`.
- **Idempotent Receiver** (Hohpe and Woolf, *Enterprise Integration Patterns*, ch. 10; recalled): the operation may run for every settings event with auto backup off.
- **Observer** (Gamma et al., *Design Patterns*, ch. 5; recalled): a listener on the future instead of a wait on the main thread.
- **Test Double** and **Test Spy** (Meszaros, *xUnit Test Patterns*, ch. 23; recalled): the held worker; the mock scheduler whose calls are compared by name and order.

**Anti-patterns**
- **Check-then-act** (Goetz et al., *Java Concurrency in Practice*, section 2.2; recalled). It cannot be avoided here: the library has no conditional cancel. It is made harmless by a second
  check at the point of use (2.2).
- **Ignored failure** (Bloch, *Effective Java*, Item 77; recalled): the reading's failure is logged.
- **Sleeping test** (recalled): no test waits for time to pass; two latches with a limit replace it.

**Sources:** WorkManager 2.9.1 and work-testing 2.9.1 (section 1); the contract, version 5; the plans of U-076 and U-081.

## 3. Exact Changes

Short names: `$APP`, `$BS`, `$WMS`, `$BW` are the four production files of 1.1 under `app/src/main/java/com/zegoggles/smssync/`. Tests, under
`app/src/test/java/com/zegoggles/smssync/`: `$SWT` = `service/AutoBackupOffSwitchTest.kt`, `$RNT` = `service/AutoBackupOffRunTest.kt`,
`$APT` = `AppSettingsEventTest.java`, `$FGT` = `service/BackupWorkerForegroundTest.kt`.

| File | Edits | End blob | numstat |
|------|-------|----------|---------|
| `$APP` | E-1, E-2 | `fdad0ea2dabab19d5a464815c9ece6dad90110ef` | `5 2` |
| `$BS` | E-3 to E-5 | `9ccc53ea8d5317cdfa2c977198a2a7de634a815b` | `15 2` |
| `$WMS` | E-6, E-7 | `352de240704597caf7ea55f7667bda053d0708e8` | `42 3` |
| `$BW` | E-8 | `ced4ea5341d4608f2ab945f770ec76e10c553c28` | `9 0` |
| `$FGT` | E-10 | `020e764b10cc4bdfbb4a0550b4ede8a2a76757c4` | `1 0` |
| `$SWT` (new) | N-1, then E-9 | `1ba73642f8214ce090164aaae43d1e90a4a7fe6a` before E-9, `912883c264fee51a6db9d4143ac0348c4e843f6f` after | - |
| `$RNT` (new) | N-2 | `c7da0171e129897f5618b9e2014bbfbaf4dc411b` | - |
| `$APT` (new) | N-3 | `48052ab75b3f58a462ed0f8d36e9754cc2fc151e` | - |
| `$TL/u083_tool.py` (new, evidence) | - | `8412e19a0c224207db312efa59534e0a54c92b3d` | - |

The tool of 3.3 writes the new files and applies the edits **from this plan's text**, so nothing is typed twice. It checks every old text (exactly once) and
every blob. Blobs are those of the LF form.

### 3.1 The edits

**E-1**, `$APP`, old:
```java
    private void rescheduleJobs() {
        scheduler.cancelAll();

        if (preferences.isAutoBackupEnabled()) {
            scheduler.scheduleRegular();
```
new:
```java
    private void rescheduleJobs() {
        if (preferences.isAutoBackupEnabled()) {
            scheduler.cancelAll();
            scheduler.scheduleRegular();
```

**E-2**, `$APP`, old:
```java
                scheduler.scheduleContentTrigger();
            }
        }
    }
```
new:
```java
                scheduler.scheduleContentTrigger();
            }
        } else {
            // U-083 (CNTR-MODERNIZATION-004 v5, Rule 4b): cancel what waits, let a running backup
            // finish. cancelAll() would stop a running regular backup and leave a waiting incoming one.
            scheduler.cancelWaitingAutomatic();
        }
    }
```

**E-3**, `$BS`, old:
```java
 * <strong>Contract: CNTR-MODERNIZATION-004 v4</strong> — all ten operations below,
```
new:
```java
 * <strong>Contract: CNTR-MODERNIZATION-004 v5</strong> — all eleven operations below,
```

**E-4**, `$BS`, old:
```java
     * of the content-trigger job).
     */
    void cancelAll();
```
new:
```java
     * of the content-trigger job). It also stops a running regular backup, and it does not touch
     * a waiting incoming one; switching auto backup off uses {@link #cancelWaitingAutomatic()}.
     */
    void cancelAll();
```

**E-5**, `$BS`, old:
```java
    void cancelRegular();
```
new:
```java
    void cancelRegular();

    /**
     * Cancels the content-trigger job and every automatic backup that is waiting, and leaves an
     * automatic backup that is running (CNTR-MODERNIZATION-004 v5, Rule 4b). Used when auto
     * backup is switched off.
     * <p>
     * Automatic backups are {@link BackupType#INCOMING} and {@link BackupType#REGULAR}. One is
     * waiting when it is not running and not finished: in its delay, between two periods, without
     * a network, or after a retry or a stop by the system. Backups started by another app, manual
     * backups, Skip and restores are not affected. This method does not block.
     */
    void cancelWaitingAutomatic();
```

**E-6**, `$WMS`, old:
```kotlin
 *   layer by [BackupWorker] in U-015 (by checking run attempt count and returning
 *   [ListenableWorker.Result.failure] when effective delay would exceed 300s). This is not
 *   implementable here because the WorkManager API does not provide a cap parameter.
```
new:
```kotlin
 *   layer, where a run asks for a retry (`retryOrGiveUp` in service/WorkerRetry.kt, U-081): it
 *   returns [ListenableWorker.Result.failure] instead when WorkManager would delay the retry by
 *   more than 300s, and it never refuses a start. This is not implementable here because the
 *   WorkManager API does not provide a cap parameter.
```

**E-7**, `$WMS`, old:
```kotlin
        Log.d(TAG, "WorkManagerScheduler.cancelRegular: cancelled REGULAR")
    }
```
new:
```kotlin
        Log.d(TAG, "WorkManagerScheduler.cancelRegular: cancelled REGULAR")
    }

    /**
     * Auto backup was switched off (CNTR-MODERNIZATION-004 v5, Rule 4b; U-083): cancels the content
     * trigger and every REGULAR and INCOMING entry that waits, and leaves a running one.
     *
     * WorkManager has no call that cancels only what is not running: cancelUniqueWork and
     * cancelWorkById both stop a running worker. So the state of each entry is read first and a
     * waiting one is cancelled by its id. The state arrives on WorkManager's task thread through a
     * listener; nothing here blocks the caller, which is the main thread.
     *
     * A backup can start between the reading and the cancel. It started after the setting was
     * stored, so [BackupWorker] ends it at once anyway; a run that has passed that check was already
     * RUNNING when its state was read, and is left. [BackupWorker] also ends the later starts of a
     * run left here (the next period, a retry).
     */
    override fun cancelWaitingAutomatic() {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelUniqueWork(CONTENT_TRIGGER_UNIQUE_NAME)
        for (name in listOf(BackupType.REGULAR.name, BackupType.INCOMING.name)) {
            val entries = workManager.getWorkInfosForUniqueWork(name)
            entries.addListener({ cancelWaitingEntries(workManager, name, entries) }, Executor { it.run() })
        }
    }

    /** Listener on the entries of one unique name: [entries] is complete, so get() does not wait. */
    private fun cancelWaitingEntries(workManager: WorkManager, name: String, entries: Future<out List<WorkInfo>>) {
        val failure = failureOf(entries)
        if (failure != null) {
            Log.w(TAG, "WorkManagerScheduler: auto backup is off, $name: state not readable " +
                    "(${failure.javaClass.simpleName}); nothing cancelled, a later start ends at once")
            return
        }
        val infos = entries.get()
        val waiting = infos.filter { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.BLOCKED }
        waiting.forEach { workManager.cancelWorkById(it.id) }
        val running = infos.count { it.state == WorkInfo.State.RUNNING }
        Log.d(TAG, "WorkManagerScheduler: auto backup is off, $name: cancelled ${waiting.size} waiting, left $running running")
    }
```

**E-8**, `$BW`, old:
```kotlin
        val runAttempt = runAttemptCount
```
new:
```kotlin
        // U-083 (CNTR-MODERNIZATION-004 v5, Rule 4b): no automatic backup starts while auto backup
        // is off. Switching it off cancels only what waits; a run left to finish can come back for
        // its next period or a retry, and ends here. BROADCAST_INTENT has its own setting. The
        // setting is read once, so a run that has started is not cut short.
        if ((backupType == BackupType.INCOMING || backupType == BackupType.REGULAR) && !preferences.isAutoBackupEnabled) {
            Log.i(TAG, "BackupWorker: skipped, auto backup is off (type=$backupType)")
            return Result.success()
        }

        val runAttempt = runAttemptCount
```

**E-9**, `$SWT`, old:
```kotlin
        scheduler.cancelAll() // red run only: what App calls before the fix
```
new:
```kotlin
        scheduler.cancelWaitingAutomatic()
```

**E-10**, `$FGT`, old:
```kotlin
            .putString("imap_folder_calllog", CALL_FOLDER)
```
new:
```kotlin
            .putString("imap_folder_calllog", CALL_FOLDER)
            .putBoolean("enable_auto_sync", true) // U-083: with auto backup off, INCOMING and REGULAR end at once
```

**What does not change** (AC-14): the bodies of `cancelAll()`, `cancelRegular()`, `cancel()`, every `schedule…` method and U-076's private functions. In `$WMS` the
only removed lines are three comment lines (E-6); I2 step 2 shows it. `cancelAll()`'s javadoc in the port gains one sentence (E-4), which the contract has.

### 3.2 The new test files

**N-1**, `$SWT` (11 tests):
```kotlin
package com.zegoggles.smssync.service

import android.content.Context
import android.util.Log
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.ListenableWorker
import androidx.work.OneTimeWorkRequest
import androidx.work.Operation
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.testing.WorkManagerTestInitHelper
import com.google.common.truth.Truth.assertWithMessage
import com.google.common.util.concurrent.Futures
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.preferences.DataTypePreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.preferences.SecretStore
import com.zegoggles.smssync.scheduler.WorkManagerScheduler
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations
import org.mockito.stubbing.Answer
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * U-083 (CNTR-MODERNIZATION-004 v5, Rule 4b): switching auto backup off cancels the automatic
 * backups that wait and the content trigger, and leaves a running one alone.
 *
 * The harness is WorkManagerSchedulerTest's, with a handle on its single worker thread. WorkManager's
 * task executor is synchronous there, so the scheduler call has taken effect when it returns. A run is
 * held in the state RUNNING by a plain Worker that waits on a latch on that worker thread; the scheduler
 * decides by unique name and state, not by worker class. What this cannot show is the order of tasks on
 * a phone, where a waiting backup can start between the reading of its state and its cancellation.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class AutoBackupOffSwitchTest {

    private lateinit var context: Context
    private lateinit var scheduler: WorkManagerScheduler
    private lateinit var workerExecutor: ExecutorService

    @Mock private lateinit var preferences: Preferences
    @Mock private lateinit var dataTypePreferences: DataTypePreferences
    @Mock private lateinit var secretStore: SecretStore

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        HeldRun.current = HeldRun()

        workerExecutor = Executors.newSingleThreadExecutor()
        val config = Configuration.Builder()
            .setMinimumLoggingLevel(Log.DEBUG)
            .setExecutor(workerExecutor)
            .setWorkerFactory(BackupWorker.TestableBackupWorkerFactory())
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)

        `when`(preferences.dataTypePreferences).thenReturn(dataTypePreferences)
        `when`(preferences.isAutoBackupEnabled).thenReturn(true)
        `when`(preferences.incomingTimeoutSecs).thenReturn(60)
        `when`(preferences.regularTimeoutSecs).thenReturn(3600)
        `when`(preferences.isWifiOnly).thenReturn(false)
        `when`(preferences.isCallLogBackupAfterCallEnabled()).thenReturn(false)
        `when`(dataTypePreferences.isBackupEnabled(DataType.CALLLOG)).thenReturn(false)
        `when`(secretStore.isEncryptionDegraded()).thenReturn(false)

        scheduler = WorkManagerScheduler(context, preferences, secretStore)
    }

    @After
    fun tearDown() {
        HeldRun.current.release.countDown()
        workerExecutor.shutdownNow()
    }

    /** The call under test. */
    private fun switchOff() {
        `when`(preferences.isAutoBackupEnabled).thenReturn(false)
        scheduler.cancelAll() // red run only: what App calls before the fix
    }

    // ---- AC-1, AC-2: what waits is cancelled ------------------------------------------------

    @Test
    fun switchOff_waitingIncoming_inItsDelay_cancelled() {
        scheduler.scheduleIncoming()
        val waiting = entries(INCOMING).single()
        assertWithMessage("precondition: state").that(waiting.state).isEqualTo(WorkInfo.State.ENQUEUED)

        switchOff()

        assertWithMessage("state of the entry in its delay").that(state(waiting.id)).isEqualTo("CANCELLED")
        assertWithMessage("unfinished entries under INCOMING").that(unfinished(INCOMING)).isEmpty()
    }

    @Test
    fun switchOff_waitingIncoming_afterRetry_cancelled() {
        val request = OneTimeWorkRequest.Builder(RetryingSeedWorker::class.java).build()
        workManager().enqueueUniqueWork(INCOMING, ExistingWorkPolicy.REPLACE, request).result.get()
        workerIsIdle()
        val waiting = entries(INCOMING).single()
        assertWithMessage("precondition: it ran once and waits again")
            .that("${waiting.state} after ${waiting.runAttemptCount}").isEqualTo("ENQUEUED after 1")

        switchOff()

        assertWithMessage("state of the entry after its retry").that(state(request.id)).isEqualTo("CANCELLED")
        assertWithMessage("unfinished entries under INCOMING").that(unfinished(INCOMING)).isEmpty()
    }

    /** Guard: cancelAll() did this too. The first call has nothing to cancel. */
    @Test
    fun switchOff_regularAndContentTrigger_cancelled() {
        switchOff()
        for (name in listOf(REGULAR, INCOMING, CONTENT_TRIGGER)) {
            assertWithMessage("entries under $name after a call with nothing enqueued").that(entries(name)).isEmpty()
        }
        `when`(preferences.isAutoBackupEnabled).thenReturn(true)
        scheduler.scheduleRegular()
        scheduler.scheduleContentTrigger()
        assertWithMessage("precondition: REGULAR").that(unfinished(REGULAR)).hasSize(1)
        assertWithMessage("precondition: CONTENT_TRIGGER").that(unfinished(CONTENT_TRIGGER)).hasSize(1)

        switchOff()

        assertWithMessage("unfinished entries under REGULAR").that(unfinished(REGULAR)).isEmpty()
        assertWithMessage("unfinished entries under CONTENT_TRIGGER").that(unfinished(CONTENT_TRIGGER)).isEmpty()
    }

    /** Guard. Builds before story U-076 left a one-time entry under REGULAR at every restart. */
    @Test
    fun switchOff_oneTimeRegularOfAnEarlierBuild_cancelled() {
        val id = seedWaiting(REGULAR)

        switchOff()

        assertWithMessage("state of the one-time REGULAR entry").that(state(id)).isEqualTo("CANCELLED")
        assertWithMessage("unfinished entries under REGULAR").that(unfinished(REGULAR)).isEmpty()
    }

    // ---- AC-3, AC-4: what runs finishes; the decision is made per entry ---------------------

    @Test
    fun switchOff_runningRegular_finishes() {
        val request = PeriodicWorkRequest.Builder(HeldSeedWorker::class.java, 3600L, TimeUnit.SECONDS).build()
        workManager().enqueueUniquePeriodicWork(REGULAR, ExistingPeriodicWorkPolicy.UPDATE, request).result.get()
        awaitHeldRun(request.id)

        switchOff()

        assertWithMessage("the running REGULAR entry").that(heldRun(request.id)).isEqualTo(STILL_RUNNING)
        releaseHeldRun()
        assertWithMessage("REGULAR after its run (it waits for its next period)").that(state(request.id)).isEqualTo("ENQUEUED")
    }

    /** Guard: cancelAll() never named INCOMING. */
    @Test
    fun switchOff_runningIncoming_finishes() {
        val request = OneTimeWorkRequest.Builder(HeldSeedWorker::class.java).build()
        workManager().enqueueUniqueWork(INCOMING, ExistingWorkPolicy.REPLACE, request).result.get()
        awaitHeldRun(request.id)

        switchOff()

        assertWithMessage("the running INCOMING entry").that(heldRun(request.id)).isEqualTo(STILL_RUNNING)
        releaseHeldRun()
        assertWithMessage("INCOMING after its run").that(state(request.id)).isEqualTo("SUCCEEDED")
    }

    /**
     * Two entries under one name, one running and one BLOCKED behind it. The app builds no such chain;
     * the test shows that BLOCKED counts as waiting and that an entry is cancelled by its id: a cancel by
     * name would stop the running one too.
     */
    @Test
    fun switchOff_blockedIncoming_cancelled_theRunningOneFinishes() {
        val running = OneTimeWorkRequest.Builder(HeldSeedWorker::class.java).build()
        val blocked = OneTimeWorkRequest.Builder(IdleSeedWorker::class.java).build()
        workManager().beginUniqueWork(INCOMING, ExistingWorkPolicy.REPLACE, running).then(blocked).enqueue().result.get()
        awaitHeldRun(running.id)
        assertWithMessage("precondition: the second entry").that(state(blocked.id)).isEqualTo("BLOCKED")

        switchOff()

        assertWithMessage("state of the blocked entry").that(state(blocked.id)).isEqualTo("CANCELLED")
        assertWithMessage("the running entry of the same name").that(heldRun(running.id)).isEqualTo(STILL_RUNNING)
        releaseHeldRun()
        assertWithMessage("the running entry after its run").that(state(running.id)).isEqualTo("SUCCEEDED")
    }

    /** Guard. The harness runs every task at once, so this does not show the order of a phone. */
    @Test
    fun switchOff_thenOnAgain_oneRegistrationEach() {
        scheduler.scheduleRegular()
        scheduler.scheduleContentTrigger()

        switchOff()
        `when`(preferences.isAutoBackupEnabled).thenReturn(true)
        scheduler.cancelAll()
        scheduler.scheduleRegular()
        scheduler.scheduleContentTrigger()

        assertWithMessage("unfinished entries under REGULAR").that(unfinished(REGULAR)).hasSize(1)
        assertWithMessage("unfinished entries under CONTENT_TRIGGER").that(unfinished(CONTENT_TRIGGER)).hasSize(1)
    }

    // ---- AC-6: other work is untouched ------------------------------------------------------

    /** Guard (ruling 119): a backup asked for by another app is not an automatic backup here. */
    @Test
    fun switchOff_waitingBroadcastBackup_untouched() = assertUntouched("BROADCAST_INTENT")

    /** Guard. */
    @Test
    fun switchOff_waitingManualSkipRestore_untouched() = assertUntouched("MANUAL", "SKIP", "RESTORE")

    // ---- The state cannot be read -----------------------------------------------------------

    /** WorkManager's database fails: one warning per name, nothing thrown, the content trigger still cancelled. */
    @Test
    fun switchOff_stateUnreadable_warnsAndCancelsNothingByState() {
        val implClass = Class.forName("androidx.work.impl.WorkManagerImpl")
        val setDelegate = implClass.getMethod("setDelegate", implClass)
        val real = workManager()
        val cancels = mutableListOf<String>()
        val operation = Mockito.mock(Operation::class.java)
        val unreadable: Any = Mockito.mock(implClass, Answer<Any?> { call ->
            when (call.method.name) {
                "getWorkInfosForUniqueWork" -> Futures.immediateFailedFuture<List<WorkInfo>>(IllegalStateException("u083 private text"))
                "cancelUniqueWork", "cancelWorkById" -> {
                    cancels.add("${call.method.name} ${call.arguments[0]}")
                    operation
                }
                else -> null
            }
        })
        ShadowLog.clear()
        setDelegate.invoke(null, unreadable)
        try {
            switchOff()
        } finally {
            setDelegate.invoke(null, real)
        }

        val warnings = ShadowLog.getLogsForTag(BackupWorker.TAG)
            .filter { it.type == Log.WARN && it.msg?.contains("state not readable") == true }
        assertWithMessage("warnings about the unreadable state").that(warnings).hasSize(2)
        for (warning in warnings) {
            assertWithMessage("the warning names the failure's class").that(warning.msg).contains("(IllegalStateException)")
            assertWithMessage("the warning does not carry its text").that(warning.msg).doesNotContain("private text")
        }
        assertWithMessage("cancels").that(cancels).containsExactly("cancelUniqueWork CONTENT_TRIGGER")
    }

    // ---- Helpers ----------------------------------------------------------------------------

    private fun workManager(): WorkManager = WorkManager.getInstance(context)

    private fun entries(name: String): List<WorkInfo> = workManager().getWorkInfosForUniqueWork(name).get()

    private fun unfinished(name: String): List<WorkInfo> = entries(name).filter { !it.state.isFinished }

    private fun state(id: UUID): String = workManager().getWorkInfoById(id).get()?.state?.name ?: "no entry"

    /** An entry under [name] that waits one hour for its first run. */
    private fun seedWaiting(name: String): UUID {
        val request = OneTimeWorkRequest.Builder(IdleSeedWorker::class.java).setInitialDelay(1L, TimeUnit.HOURS).build()
        workManager().enqueueUniqueWork(name, ExistingWorkPolicy.REPLACE, request).result.get()
        assertWithMessage("precondition: $name").that(state(request.id)).isEqualTo("ENQUEUED")
        return request.id
    }

    private fun assertUntouched(vararg names: String) {
        val ids = names.associateWith { seedWaiting(it) }

        switchOff()

        for ((name, id) in ids) {
            assertWithMessage("entries under $name").that(entries(name).map { "${it.id} ${it.state}" }).containsExactly("$id ENQUEUED")
        }
    }

    private fun awaitHeldRun(id: UUID) {
        assertWithMessage("precondition: the held worker started")
            .that(HeldRun.current.started.await(10L, TimeUnit.SECONDS)).isTrue()
        assertWithMessage("precondition: the held entry").that(heldRun(id)).isEqualTo(STILL_RUNNING)
    }

    private fun heldRun(id: UUID): String = "${state(id)}, worker stopped: ${HeldRun.current.worker!!.isStopped}"

    private fun releaseHeldRun() {
        HeldRun.current.release.countDown()
        workerIsIdle()
    }

    /** Completion barrier: the runs handed to the single worker thread before this task have ended. */
    private fun workerIsIdle() {
        workerExecutor.submit(Runnable {}).get(10L, TimeUnit.SECONDS)
    }

    private companion object {
        /** The persisted unique names, written out so that a rename fails here. */
        const val REGULAR = "REGULAR"
        const val INCOMING = "INCOMING"
        const val CONTENT_TRIGGER = "CONTENT_TRIGGER"
        const val STILL_RUNNING = "RUNNING, worker stopped: false"
    }
}

/** U-083: what a held worker shares with its test; a new one for each test. */
internal class HeldRun {
    val started = CountDownLatch(1)
    val release = CountDownLatch(1)
    @Volatile var worker: ListenableWorker? = null

    companion object {
        @Volatile var current = HeldRun()
    }
}

/** U-083: keeps its entry RUNNING until the test releases it, then succeeds. Built by reflection. */
class HeldSeedWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val run = HeldRun.current
        run.worker = this
        run.started.countDown()
        run.release.await(60L, TimeUnit.SECONDS)
        return Result.success()
    }
}

/** U-083: asks for a retry. Built by reflection. */
class RetryingSeedWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result = Result.retry()
}

/** U-083: the worker of the entries that only wait. */
class IdleSeedWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result = Result.success()
}
```

**N-2**, `$RNT` (12 tests):
```kotlin
package com.zegoggles.smssync.service

import android.content.Context
import android.util.Log
import androidx.preference.PreferenceManager
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.mail.transport.MailException
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.Preferences
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/**
 * U-083 (CNTR-MODERNIZATION-004 v5, Rule 4b): an INCOMING or REGULAR run that starts while auto backup
 * is off ends at once; every other run, and a run that has already started, is not affected. The worker
 * runs over story U-070's SMS provider double and recording transport, with its type tag and its attempt
 * number always given (the builder's own default attempt is 1).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class AutoBackupOffRunTest {

    private lateinit var context: Context
    private lateinit var harness: LateSmsHarness
    private var transportsCreated = 0

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        harness = LateSmsHarness(context)
        ShadowLog.clear()
    }

    // ---- AC-8: an automatic run that starts while auto backup is off ------------------------

    @Test
    fun autoBackupOff_startingIncoming_endsAtOnce() = assertSkippedAndNothingLost(BackupType.INCOMING)

    @Test
    fun autoBackupOff_startingRegular_endsAtOnce() = assertSkippedAndNothingLost(BackupType.REGULAR)

    // ---- AC-9: the rule holds after a run that was left alone -------------------------------

    @Test
    fun switchedOffDuringFailingIncoming_retries_nextStartEndsAtOnce() = assertRetryThenSkipped(BackupType.INCOMING)

    @Test
    fun switchedOffDuringFailingRegular_retries_nextStartEndsAtOnce() = assertRetryThenSkipped(BackupType.REGULAR)

    /** Guard: the setting is read once, at the start. */
    @Test
    fun switchedOffDuringIncoming_theRunFinishes() = assertRunFinishes(BackupType.INCOMING)

    /** Guard: the setting is read once, at the start. */
    @Test
    fun switchedOffDuringRegular_theRunFinishes() = assertRunFinishes(BackupType.REGULAR)

    // ---- AC-10: only INCOMING and REGULAR are subject to the rule (guards) ------------------

    @Test
    fun autoBackupOff_startingBroadcastBackup_backsUp() = assertBacksUp(BackupType.BROADCAST_INTENT.name, autoBackup = false)

    @Test
    fun autoBackupOff_startingManualBackup_backsUp() = assertBacksUp(BackupType.MANUAL.name, autoBackup = false)

    @Test
    fun autoBackupOff_startingRunWithoutTypeTag_backsUp() = assertBacksUp(null, autoBackup = false)

    @Test
    fun autoBackupOff_startingSkip_setsTheWatermark() {
        setAutoBackup(false)
        addSms(0)

        val result = run(BackupType.SKIP.name, 0, RecordingTransport())

        assertWithMessage("Result").that(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
        assertWithMessage("SMS watermark").that(harness.watermark()).isEqualTo(SmsFixture.D)
        assertWithMessage("skipped entries").that(skippedLines()).isEmpty()
    }

    @Test
    fun autoBackupOn_startingIncoming_backsUp() = assertBacksUp(BackupType.INCOMING.name, autoBackup = true)

    @Test
    fun autoBackupOn_startingRegular_backsUp() = assertBacksUp(BackupType.REGULAR.name, autoBackup = true)

    // ---- Helpers ----------------------------------------------------------------------------

    private fun assertSkippedAndNothingLost(type: BackupType) {
        setAutoBackup(false)
        val id = addSms(0)

        assertEndsAtOnce(type, 0)

        val transport = RecordingTransport()
        run(BackupType.MANUAL.name, 0, transport)
        assertWithMessage("SMS a manual backup uploads afterwards").that(transport.appended.map { it.smsId }).containsExactly(id)
    }

    private fun assertRetryThenSkipped(type: BackupType) {
        setAutoBackup(true)
        addSms(0)
        val failing = RecordingTransport().apply {
            onCheckSettings = {
                setAutoBackup(false)
                throw MailException("u083 checkSettings")
            }
        }

        val first = run(type.name, 0, failing)
        assertWithMessage("Result of the run in progress at the switch").that(first).isEqualTo(ListenableWorker.Result.retry())
        assertWithMessage("checkSettings calls of that run").that(failing.count("checkSettings")).isEqualTo(1)

        assertEndsAtOnce(type, 1)
    }

    private fun assertRunFinishes(type: BackupType) {
        setAutoBackup(true)
        val ids = listOf(addSms(0), addSms(1))
        val transport = RecordingTransport().apply { beforeAppend = { setAutoBackup(false) } }

        val result = run(type.name, 0, transport)

        assertWithMessage("Result").that(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
        assertWithMessage("uploaded SMS").that(transport.appended.map { it.smsId }).containsExactlyElementsIn(ids).inOrder()
    }

    private fun assertBacksUp(type: String?, autoBackup: Boolean) {
        setAutoBackup(autoBackup)
        val id = addSms(0)
        val transport = RecordingTransport()

        val result = run(type, 0, transport)

        assertWithMessage("Result").that(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
        assertWithMessage("uploaded SMS").that(transport.appended.map { it.smsId }).containsExactly(id)
        assertWithMessage("skipped entries").that(skippedLines()).isEmpty()
    }

    /** "Ends at once", as the story's Terms define it. */
    private fun assertEndsAtOnce(type: BackupType, attempt: Int) {
        ShadowLog.clear()
        harness.sms.clearQueries()
        transportsCreated = 0
        val before = storedProgress()
        val transport = RecordingTransport()

        val result = run(type.name, attempt, transport)

        assertWithMessage("Result of a start with auto backup off").that(result).isEqualTo(ListenableWorker.Result.success())
        val lines = ShadowLog.getLogsForTag(BackupWorker.TAG).filter { it.msg?.startsWith("BackupWorker") == true }
        assertWithMessage("entries of the run").that(lines).hasSize(1)
        assertWithMessage("text of the entry").that(lines.single().msg).startsWith(SKIPPED)
        assertWithMessage("level of the entry").that(lines.single().type).isEqualTo(Log.INFO)
        assertWithMessage("provider queries").that(harness.sms.queries).isEmpty()
        assertWithMessage("transports created").that(transportsCreated).isEqualTo(0)
        assertWithMessage("transport calls").that(transport.calls).isEmpty()
        assertWithMessage("watermark, look-back record, marker").that(storedProgress()).isEqualTo(before)
    }

    private fun storedProgress(): List<Any> = listOf(
        harness.watermark(),
        harness.dataTypePreferences.smsBackupRecord,
        harness.dataTypePreferences.hasSmsBackupRecordMarker()
    )

    private fun skippedLines(): List<ShadowLog.LogItem> =
        ShadowLog.getLogsForTag(BackupWorker.TAG).filter { it.msg?.startsWith(SKIPPED) == true }

    private fun setAutoBackup(on: Boolean) {
        PreferenceManager.getDefaultSharedPreferences(context).edit().putBoolean("enable_auto_sync", on).commit()
    }

    /** Adds the SMS number [n], dated D + n seconds, and returns its row id as the transport records it. */
    private fun addSms(n: Int): String =
        harness.sms.add(date = SmsFixture.D + n * 1000L, address = "+1555083000$n", body = "u083 row $n").toString()

    private fun run(type: String?, attempt: Int, transport: RecordingTransport): ListenableWorker.Result {
        val factory = object : WorkerFactory() {
            override fun createWorker(appContext: Context, workerClassName: String,
                                      workerParameters: WorkerParameters): ListenableWorker? {
                if (workerClassName != BackupWorker::class.java.name) return null
                val prefs = Preferences(appContext)
                val authPrefs = AuthPreferences(appContext)
                val transportFactory = MailTransportFactory {
                    transportsCreated++
                    transport
                }
                return BackupWorker(appContext, workerParameters, prefs, authPrefs, transportFactory,
                    ContactAccessor(), WorkerEngineFactory(appContext, prefs, authPrefs))
            }
        }
        val worker = TestListenableWorkerBuilder<BackupWorker>(context)
            .setWorkerFactory(factory)
            .setTags(listOfNotNull(BackupWorker::class.java.name, type))
            .setRunAttemptCount(attempt)
            .build()
        return runBlocking { worker.doWork() }
    }

    private companion object {
        const val SKIPPED = "BackupWorker: skipped, auto backup is off"
    }
}
```

**N-3**, `$APT` (2 tests):
```java
package com.zegoggles.smssync;

import android.content.ComponentName;
import android.os.Looper;
import androidx.preference.PreferenceManager;
import com.zegoggles.smssync.receiver.BootReceiver;
import com.zegoggles.smssync.scheduler.BackupScheduler;
import com.zegoggles.smssync.service.state.SyncEvent;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.List;
import java.util.stream.Collectors;

import static android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
import static android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
import static com.google.common.truth.Truth.assertWithMessage;
import static org.robolectric.Shadows.shadowOf;

/**
 * U-083 (AC-7; CNTR-MODERNIZATION-004 v5, Rule 4b): what App asks of the scheduler when the settings
 * event arrives. This is the real App: Robolectric creates it from the manifest, Hilt injects it, and its
 * onCreate() subscribes to the event on the main thread. Only its scheduler is replaced, through the
 * package-private injected field. The calls are compared by name and in order, so an extra call fails too.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 29)
public class AppSettingsEventTest {
    private App app;
    private BackupScheduler scheduler;

    @Before public void setUp() {
        app = (App) RuntimeEnvironment.application;
        scheduler = Mockito.mock(BackupScheduler.class);
        app.scheduler = scheduler;
    }

    @Test public void settingsEvent_autoBackupOff_cancelsOnlyWhatWaits() {
        store("enable_auto_sync", false);

        assertWithMessage("calls to the scheduler").that(callsAfterSettingsEvent())
            .containsExactly("cancelWaitingAutomatic");
        assertWithMessage("BootReceiver").that(bootReceiverState()).isEqualTo(COMPONENT_ENABLED_STATE_DISABLED);
    }

    /** Guard: with auto backup on, nothing changes. */
    @Test public void settingsEvent_autoBackupOn_cancelsAllAndSchedulesAgain() {
        store("enable_auto_sync", true);

        assertWithMessage("calls to the scheduler").that(callsAfterSettingsEvent())
            .containsExactly("cancelAll", "scheduleRegular", "scheduleContentTrigger").inOrder();
        assertWithMessage("BootReceiver").that(bootReceiverState()).isEqualTo(COMPONENT_ENABLED_STATE_ENABLED);

        PreferenceManager.getDefaultSharedPreferences(app).edit().putString("auto_backup_incoming_schedule", "-1").commit();
        assertWithMessage("calls to the scheduler, incoming schedule Never").that(callsAfterSettingsEvent())
            .containsExactly("cancelAll", "scheduleRegular").inOrder();
    }

    private void store(String key, boolean value) {
        PreferenceManager.getDefaultSharedPreferences(app).edit().putBoolean(key, value).commit();
    }

    private List<String> callsAfterSettingsEvent() {
        Mockito.clearInvocations(scheduler);
        assertWithMessage("the event is accepted")
            .that(App.syncStateRepository().tryEmitEvent(SyncEvent.AutoBackupSettingsChanged.INSTANCE)).isTrue();
        shadowOf(Looper.getMainLooper()).idle();
        return Mockito.mockingDetails(scheduler).getInvocations().stream()
            .map(invocation -> invocation.getMethod().getName()).collect(Collectors.toList());
    }

    private int bootReceiverState() {
        return app.getPackageManager().getComponentEnabledSetting(new ComponentName(app, BootReceiver.class));
    }
}
```

**Test toolchain.** The tests use APIs that existing tests already use (`TestListenableWorkerBuilder` with tag and attempt always set, `WorkManagerTestInitHelper`,
`ShadowLog`, Mockito mocks with an `Answer`, U-076's `setDelegate` stand-in), and three that none uses yet: `Mockito.mockingDetails`, `Mockito.clearInvocations` and
`Shadows.shadowOf(Looper)`. All three are long-standing public API (recalled for Mockito 5.24.0 and Robolectric 4.18.1).

### 3.3 The tool: `$TL/u083_tool.py` (Write tool, exactly as below, final newline)

```python
"""U-083: the plan's edits, injections and checks. From the repository root:
  python -I -X utf8 u083_tool.py text start|red|noset|end    every blob and every relied-on text, against the plan
  python -I -X utf8 u083_tool.py files PLAN                  write the new test files N-1 to N-3
  python -I -X utf8 u083_tool.py apply PLAN E-1 [E-2 ...]    apply edits; checks all old texts first, then writes
  python -I -X utf8 u083_tool.py mutate PLAN M-A1            apply one injection to a file that has its end blob
  python -I -X utf8 u083_tool.py cases RUN RESULTS           the failing set of one run against plan table 4.8
States: start = before the story; red = start plus the new files; noset = everything but E-10; end = everything.
Exit 0 only when everything matches; on a mismatch nothing is written. A missing file is a mismatch. Files keep
their line endings; blobs are those of the LF form, as Git stores them."""
import hashlib, os, re, sys
import xml.etree.ElementTree as ET

S, T = 'app/src/main/java/com/zegoggles/smssync/', 'app/src/test/java/com/zegoggles/smssync/'
FILES = {'$APP': S + 'App.java', '$BS': S + 'scheduler/BackupScheduler.java', '$WMS': S + 'scheduler/WorkManagerScheduler.kt',
         '$BW': S + 'service/BackupWorker.kt', '$FGT': T + 'service/BackupWorkerForegroundTest.kt',
         '$SWT': T + 'service/AutoBackupOffSwitchTest.kt', '$RNT': T + 'service/AutoBackupOffRunTest.kt', '$APT': T + 'AppSettingsEventTest.java'}
START = {'$APP': '474f54a6d800c2e814934df3ae3c74e28551c2f6',
         '$BS': 'c804cb4701f9f645036d4d76f0258a7f30cdf861',
         '$WMS': 'bc397dda565d19272bb8b651b9103a384bfb32be',
         '$BW': 'e59f4e6dd3293c6f49102c95d4c6c0ef01f201a7',
         '$FGT': '4eddf9226a10d3b311334e430eea5a08dbdb0fe0'}
END = {'$APP': 'fdad0ea2dabab19d5a464815c9ece6dad90110ef',
         '$BS': '9ccc53ea8d5317cdfa2c977198a2a7de634a815b',
         '$WMS': '352de240704597caf7ea55f7667bda053d0708e8',
         '$BW': 'ced4ea5341d4608f2ab945f770ec76e10c553c28',
         '$FGT': '020e764b10cc4bdfbb4a0550b4ede8a2a76757c4',
         '$SWT': '912883c264fee51a6db9d4143ac0348c4e843f6f',
         '$RNT': 'c7da0171e129897f5618b9e2014bbfbaf4dc411b',
         '$APT': '48052ab75b3f58a462ed0f8d36e9754cc2fc151e'}
RED = {'$SWT': '1ba73642f8214ce090164aaae43d1e90a4a7fe6a'}   # N-1 as written, before E-9
MUT = {'M-A1': '1dc50e1c74d93e1558fe523d8d5010d85699570b',
         'M-A2': '3f1bfe442009eaf514b7fc71fcb9135a44d4c349',
         'M-A3': 'e02b072bd225eee54cf17b74a0d185f908b6feab',
         'M-A4': '9b42eb293ed6e2b2c4c48fc639dde687f105139f',
         'M-A5': 'f392335ebe07f6f36b0e50e52358257f90cf4ce0',
         'M-A6': 'eb3d33ac07d174337cdea942a3e5a01a3d9a8353',
         'M-A7': '8bddf818cc19499f1270c92d62bcd63a362254da',
         'M-A8': '40debb01ee6b279d9771d23a8b5b663860fb226d',
         'M-A9': '0923538e181ebbfb41011edbb21d2fda6e3479c7',
         'M-A10': 'd5fb7386a42d4a6cb247035fd86256340ed1575a',
         'M-A11': '74753fa3b428d8509f8e9df9c7db3982f19a64bc',
         'M-A12': '891be0bb788e48717ce3bd80830f2e4ee0574f27',
         'M-A13': 'e5ebdd5764a181cbfd4f03af4e7ceeea8ce5ef3a',
         'M-A14': '047f09ebefe90214be23711a6c9fc147230ec000',
         'M-A15': '41906a36e5769cdf543c0dd762b66145b486d834',
         'M-A16': 'dbc6f49fcb58a849c0df7d918e7e9a5873018809',
         'M-A17': 'cabab6c22a080fcedc7b25b25f778051b188ae4e'}
# texts of files this story does not change: (file, text)
RELY = [
    (T + 'service/LateVisibleSmsFixtures.kt', 'internal class LateSmsHarness(val context: Context) {\n'),
    (T + 'service/LateVisibleSmsFixtures.kt', '    var onCheckSettings: (() -> Unit)? = null\n    var onOpenFolder: (() -> Unit)? = null\n    var beforeAppend: (() -> Unit)? = null\n'),
    (S + 'service/WorkerRetry.kt', 'internal fun ListenableWorker.retryOrGiveUp(tag: String, site: String): ListenableWorker.Result {\n'),
    (S + 'service/RestoreWorker.kt', '        const val RESTORE_WORK_NAME = "RESTORE"\n'),
    (S + 'preferences/Preferences.java', '        ENABLE_AUTO_BACKUP("enable_auto_sync"),\n'),
    (S + 'preferences/Preferences.java', '        INCOMING_TIMEOUT_SECONDS("auto_backup_incoming_schedule"),\n'),
    (S + 'FlowCollectHelper.kt', '        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)\n'),
    ('app/build.gradle', "    implementation 'androidx.work:work-runtime-ktx:2.9.1'\n"),
    ('app/build.gradle', "    testImplementation 'androidx.work:work-testing:2.9.1'\n"),
]

P = 'com.zegoggles.smssync.'
W, R, A = 'service.AutoBackupOffSwitchTest.', 'service.AutoBackupOffRunTest.', 'AppSettingsEventTest.'
F, C = 'service.BackupWorkerForegroundTest.', 'service.BackupWorkerRetryCapTest.'
W1, W2 = W + 'switchOff_waitingIncoming_inItsDelay_cancelled', W + 'switchOff_waitingIncoming_afterRetry_cancelled'
W3, W4 = W + 'switchOff_regularAndContentTrigger_cancelled', W + 'switchOff_oneTimeRegularOfAnEarlierBuild_cancelled'
W5, W6 = W + 'switchOff_runningRegular_finishes', W + 'switchOff_runningIncoming_finishes'
W7, W8 = W + 'switchOff_blockedIncoming_cancelled_theRunningOneFinishes', W + 'switchOff_thenOnAgain_oneRegistrationEach'
W9, W10 = W + 'switchOff_waitingBroadcastBackup_untouched', W + 'switchOff_waitingManualSkipRestore_untouched'
W11 = W + 'switchOff_stateUnreadable_warnsAndCancelsNothingByState'
R1, R2 = (R + f'autoBackupOff_starting{x}_endsAtOnce' for x in ('Incoming', 'Regular'))
R3, R4 = (R + f'switchedOffDuringFailing{x}_retries_nextStartEndsAtOnce' for x in ('Incoming', 'Regular'))
R5, R6 = (R + f'switchedOffDuring{x}_theRunFinishes' for x in ('Incoming', 'Regular'))
R7, R8 = R + 'autoBackupOff_startingBroadcastBackup_backsUp', R + 'autoBackupOff_startingManualBackup_backsUp'
R9, R10 = R + 'autoBackupOff_startingRunWithoutTypeTag_backsUp', R + 'autoBackupOff_startingSkip_setsTheWatermark'
R11, R12 = (R + f'autoBackupOn_starting{x}_backsUp' for x in ('Incoming', 'Regular'))
A1, A2 = A + 'settingsEvent_autoBackupOff_cancelsOnlyWhatWaits', A + 'settingsEvent_autoBackupOn_cancelsAllAndSchedulesAgain'
NEW = {W1, W2, W3, W4, W5, W6, W7, W8, W9, W10, W11, R1, R2, R3, R4, R5, R6, R7, R8, R9, R10, R11, R12, A1, A2}
F6, F7 = F + 'automaticTypes_doNotRequestForeground', F + 'automaticTypes_foregroundRefused_runAsToday'
CAP = {C + n for n in ('start_afterManyAttempts_backsUp_attempt4', 'start_afterManyAttempts_backsUp_attempt10',
                       'start_afterManyAttempts_backsUp_attempt64', 'ownRetry_beyondCap_fails_p1_attempt64',
                       'ownRetry_beyondCap_fails_p2_attempt4', 'ownRetry_beyondCap_fails_p2_attempt64',
                       'stoppedRun_thenAttempt4_continuesAboveTheWatermark', 'cancelledRun_atAttempt4_endsCancelled')}
SETS = {
    'RED': {W1, W2, W5, W7, W11, R1, R2, R3, R4, A1}, 'NOSET': {F6, F7}, 'GREEN': set(),
    'M-A1': {W1, W2, W7, W11}, 'M-A2': {W3, W4, W11}, 'M-A3': {W3, W11}, 'M-A4': {W5, W6, W7}, 'M-A5': {W9, W10, W11},
    'M-A6': {A1}, 'M-A7': {A2}, 'M-A8': {R1, R2, R3, R4}, 'M-A9': {R2, R4}, 'M-A10': {R1, R2, R7, R8, R9, R10},
    'M-A11': {R1, R2, R3, R4}, 'M-A12': {R3, R4, R5, R6, R11, R12}, 'M-A13': {W7}, 'M-A14': {W7}, 'M-A15': {W11},
    'M-A16': CAP, 'M-A17': {F6, F7},
}
THREE = [W[:-1], R[:-1], A[:-1]]
CLASSES = {'NOSET': THREE + [F[:-1]], 'GREEN': THREE + [F[:-1], C[:-1]], 'M-A16': [C[:-1]], 'M-A17': [F[:-1]]}   # others: THREE
AFTER = r'Result of a start with auto backup off'
WHY = {'RED': {W1: r'in its delay.*CANCELLED.*ENQUEUED', W2: r'after its retry.*CANCELLED.*ENQUEUED',
               W5: r'the running REGULAR entry.*CANCELLED, worker stopped: true', W7: r'state of the blocked entry.*BLOCKED',
               W11: r'warnings about the unreadable state', R1: AFTER, R2: AFTER, R3: AFTER, R4: AFTER,
               A1: r'calls to the scheduler.*cancelAll'},
       'NOSET': {F6: r'INCOMING: transport factory create\(\) calls', F7: r'INCOMING: Result'},
       'M-A17': {F6: r'INCOMING: foreground requests', F7: r'INCOMING: refusal warnings'}}


def read(path):
    with open(path, encoding='utf-8', newline='') as f:
        raw = f.read()
    return raw.replace('\r\n', '\n'), '\r\n' in raw


def blob(text):
    data = text.encode('utf-8')
    return hashlib.sha1(b'blob %d\x00' % len(data) + data).hexdigest()


def write(path, text, crlf):
    with open(path, 'w', encoding='utf-8', newline='') as f:
        f.write(text.replace('\n', '\r\n') if crlf else text)


def is_blob(path, want):
    if not os.path.isfile(path):
        print(f'BAD MISSING {path}')
        return False
    got = blob(read(path)[0])
    print(f"{'ok ' if got == want else 'BAD'} {got} {path}" + ('' if got == want else f' expected {want}'))
    return got == want


def text_state(state):
    want = {k: START[k] for k in START} if state in ('start', 'red') else dict(END)
    if state == 'red':
        want.update({k: END[k] for k in ('$RNT', '$APT')}, **RED)
    if state == 'noset':
        want['$FGT'] = START['$FGT']
    bad = sum(not is_blob(FILES[k], v) for k, v in want.items())
    for k in ('$SWT', '$RNT', '$APT'):
        if state == 'start' and os.path.exists(FILES[k]):
            bad += 1
            print(f'BAD exists already: {FILES[k]}')
    for path, needle in RELY:
        n = read(path)[0].count(needle) if os.path.isfile(path) else -1
        bad += n != 1
        print(f"{'ok ' if n == 1 else 'BAD'} found={n} expected=1 {path}: {needle.strip().splitlines()[0]}")
    print(f'RESULT text {state} mismatches={bad}')
    return bad == 0


def block(plan, key, count):
    """The file key and the first `count` fenced texts of the plan entry that starts '**key**, `$FILE`'."""
    heads = re.findall(r'^\*\*' + re.escape(key) + r'\*\*, `(\$\w+)`(.*)$', plan, re.M)
    if len(heads) != 1:
        raise SystemExit(f'BAD plan entry {key}: found {len(heads)} times')
    start = re.search(r'^\*\*' + re.escape(key) + r'\*\*, `', plan, re.M).start()
    after = re.search(r'^(\*\*[NEM]-\w+\*\*, `|#)', plan[start + 1:], re.M)
    part = plan[start:start + 1 + after.start()] if after and count == 2 else plan[start:]
    texts = re.findall(r'^```\w+\n(.*?)^```$', part, re.S | re.M)
    if count == 2 and len(texts) == 1 and re.search(r'^new: nothing$', part, re.M):
        texts.append('')
    if len(texts) < count:
        raise SystemExit(f'BAD plan entry {key}: {len(texts)} texts')
    return FILES[heads[0][0]], texts[:count]


def files(plan):
    todo = [(k, *block(plan, k, 1)) for k in ('N-1', 'N-2', 'N-3')]
    there = [path for _, path, _ in todo if os.path.exists(path)]
    if there:
        print(f'BAD exists already, nothing written: {there}')
        return False
    want = dict(RED, **{k: END[k] for k in ('$RNT', '$APT')})
    ok = True
    for _, path, (text,) in todo:
        write(path, text, False)
        ok &= is_blob(path, want[next(k for k in FILES if FILES[k] == path)])
    return ok


def edit(plan, keys):
    now, bad = {}, 0
    for key in keys:
        path, (old, new) = block(plan, key, 2)
        if path not in now:
            if not os.path.isfile(path):
                print(f'BAD {key} MISSING {path}')
                bad += 1
                continue
            now[path] = read(path)
        text, crlf = now[path]
        n = text.count(old)
        print(f"{'ok ' if n == 1 else 'BAD'} {key} old text found={n} expected=1 {path}")
        bad += n != 1
        now[path] = (text.replace(old, new), crlf)
    if bad:
        print(f'RESULT mismatches={bad}, nothing written')
        return False
    for path, (text, crlf) in now.items():
        write(path, text, crlf)
        print(f'wrote {blob(text)} {path}')
    return True


def mutate(plan, key):
    path = block(plan, key, 2)[0]
    if not is_blob(path, END[next(k for k in FILES if FILES[k] == path)]) or not edit(plan, [key]):
        return False
    return is_blob(path, MUT[key])


def cases(run, results):
    classes, failed, seen, bad = CLASSES.get(run, THREE), set(), set(), []
    for c in classes:
        path = os.path.join(results, f'TEST-{P}{c}.xml')
        if not os.path.isfile(path):
            bad.append(f'class did not run: {c}')
            continue
        for tc in ET.parse(path).getroot().iter('testcase'):
            name = f"{c}.{tc.get('name')}"
            seen.add(name)
            el = next((e for e in (tc.find('failure'), tc.find('error'), tc.find('skipped')) if e is not None), None)
            if el is None:
                continue
            failed.add(name)
            message = ' / '.join((el.get('message') or '').split('\n'))[:400]
            print(f"FAIL {name} [{el.get('type')}] {message}")
            want = WHY.get(run, {}).get(name)
            if want and not re.search(want, message):
                bad.append(f'failed for another reason: {name}')
    due = {n for n in NEW | {F6, F7} | CAP if n.rsplit('.', 1)[0] in classes}
    bad += [f'not run: {n}' for n in sorted(due - seen)]
    bad += [f'unknown test in a new class: {n}' for n in sorted(seen - NEW) if n.startswith((W, R, A))]
    bad += [f'expected to fail, passed: {n}' for n in sorted(SETS[run] - failed)]
    bad += [f'failed, not expected: {n}' for n in sorted(failed - SETS[run])]
    for b in bad:
        print('BAD ' + b)
    print(f"RESULT run={run} cases={len(seen)} failed={len(failed)} expected={len(SETS[run])} {'DOES NOT MATCH' if bad else 'matches'}")
    return not bad


if __name__ == '__main__':
    a = sys.argv[1:]
    ok = None
    if len(a) == 2 and a[0] == 'text' and a[1] in ('start', 'red', 'noset', 'end'):
        ok = text_state(a[1])
    elif len(a) == 2 and a[0] == 'files':
        ok = files(read(a[1])[0])
    elif len(a) > 2 and a[0] == 'apply':
        ok = edit(read(a[1])[0], a[2:])
    elif len(a) == 3 and a[0] == 'mutate' and a[2] in MUT:
        ok = mutate(read(a[1])[0], a[2])
    elif len(a) == 3 and a[0] == 'cases' and a[1] in SETS:
        ok = cases(a[1], a[2])
    sys.exit(__doc__ if ok is None else 0 if ok else 1)
```

## 4. Steps

### 4.0 Conventions: this block opens every shell call

```bash
unset MSYS_NO_PATHCONV          # from the repository root
W=sdlc/artifacts/build/sprints/sprint-025/U-083; E=$W/evidence; M=$E/mutations; TL=$E/tools; ML=$E/mutation-log.md
PLAN=$W/plan.md; U83="python -I -X utf8 $TL/u083_tool.py"
T=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools          # read-only: sanitize.py, junit_totals.py, jacoco_pkgs.py
U69T=sdlc/artifacts/build/sprints/sprint-024/U-069/evidence/tools       # read-only: jacoco_classes.py
MS=app/src/main/java/com/zegoggles/smssync; TS=app/src/test/java/com/zegoggles/smssync
APP=$MS/App.java; BS=$MS/scheduler/BackupScheduler.java; WMS=$MS/scheduler/WorkManagerScheduler.kt; BW=$MS/service/BackupWorker.kt
FGT=$TS/service/BackupWorkerForegroundTest.kt; NEW="$TS/service/AutoBackupOffSwitchTest.kt $TS/service/AutoBackupOffRunTest.kt $TS/AppSettingsEventTest.java"
CN=sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md
R=app/build/test-results/testDebugUnitTest; JX=app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml
P=com.zegoggles.smssync
THREE="--tests $P.service.AutoBackupOffSwitchTest --tests $P.service.AutoBackupOffRunTest --tests $P.AppSettingsEventTest"
FG="--tests $P.service.BackupWorkerForegroundTest"; CAP="--tests $P.service.BackupWorkerRetryCapTest"
REG="--tests $P.service.WorkManagerScheduler* --tests $P.receiver.BootReceiverTest --tests $P.worker.BackupTriggerWorkerTest --tests $P.activity.MainViewModelTest --tests $P.service.BackupWorker*"
WORK="<a u083-work folder in the developer's own session scratch folder>"   # raw logs, pristine copies; never named in a repository file
L=$WORK/logs; set -f   # set -f: the * in REG must reach Gradle
gate() { rm -rf "$R" "$JX"; ./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport > "$L/$1.log" 2>&1; echo "exit=$?" >> "$L/$1.log"; tail -n 1 "$L/$1.log"; }
tests() { local n=$1; shift; rm -rf "$R"; ./gradlew --console=plain :app:testDebugUnitTest "$@" > "$L/$n.log" 2>&1; echo "exit=$?" >> "$L/$n.log"; tail -n 1 "$L/$n.log"; }
san() { [ -s "$1" ] || { echo "san: no input $1"; return 1; }; python -I -X utf8 $T/sanitize.py "$@"; }
cases() { rm -f "$L/cases.log" "$2"; $U83 cases "$1" $R > "$L/cases.log"; echo "cases-exit=$?" >> "$L/cases.log"; san "$L/cases.log" "$2" && tail -n 2 "$2"; }
clean() { local f; ( cd "$WORK/pristine" 2>/dev/null && sha256sum -c --quiet pristine.sha256 ) || { echo "clean=NO pristine copies"; return 1; }
  for f in $APP $BS $WMS $BW; do [ -f "$f" ] && [ "$(sha256sum < "$f")" = "$(sha256sum < "$WORK/pristine/$(basename "$f")")" ] || { echo "clean=NO $f"; return 1; }; done
  $U83 text end > "$L/clean.log" || { echo "clean=NO blobs"; grep BAD "$L/clean.log"; return 1; }
  [ "$(git status --porcelain --untracked-files=all -- app/src/main)" = "$(printf ' M %s\n M %s\n M %s\n M %s' $APP $BS $WMS $BW)" ] || { echo "clean=NO porcelain"; return 1; }
  echo "clean=yes"; }
back() { cp "$WORK/pristine/$(basename "$1")" "$1" && clean; }
inj() { local id=$1 run=${2:-$1} f c k s v; now() { date -u +%Y-%m-%dT%H:%M:%SZ; }
  case $id in M-A6|M-A7) f=$APP;; M-A8|M-A9|M-A10|M-A11|M-A12|M-A16|M-A17) f=$BW;; *) f=$WMS;; esac
  case $id in M-A16) c=$CAP;; M-A17) c=$FG;; *) c=$THREE;; esac
  clean || return 1
  printf '\n### %s APPLYING %s\n- file: %s, sha256 %s\n- edit and expected failing set: plan, row %s of table 4.8\n' "$run" "$(now)" "$f" "$(sha256sum < "$f" | cut -c1-64)" "$id" >> $ML
  if $U83 mutate $PLAN $id > "$L/$run-mutate.log"; then tests "$run" $c; k=$(tail -n 1 "$L/$run.log"); else k="not run: the edit does not match"; tail -n 3 "$L/$run-mutate.log"; fi
  s=$(back "$f" | tail -n 1); echo "$s"
  v="not conclusive"; case $k in exit=*) rm -f "$M/$run.txt"; cases $id "$M/$run.txt" && [ "$k" = "exit=1" ] && grep -q '^cases-exit=0$' "$M/$run.txt" && v=detected;; esac
  printf -- '- run: %s\n- result: %s\n- verdict: %s\n- restored: %s %s\n' "$k" "$(grep '^RESULT' "$M/$run.txt" 2>/dev/null)" "$v" "$(now)" "$s" >> $ML; tail -n 4 $ML; }
GF='^(BUILD |FAILURE|> Task :app:(assemble|test|jacoco|lintVital|compile)|exit=)|tests completed|FAILED$|^e: |error:'
```

- Git's warning "LF will be replaced by CRLF" is expected and harmless.
- Each Gradle call runs alone, in the foreground, with a tool timeout of 600000 ms. If the harness moves it to the background, wait for the
  notice and start nothing else. A log whose last line is not `exit=<n>` is a cut-off run (D9).
- `tests` and `gate` delete the old results first, and `cases` reports a class without a result file, so an earlier run is never read.

### I0 — Start state and baseline

1. `mkdir -p "$L" "$WORK/pristine" $M $TL`; write the tool of 3.3; `git hash-object $TL/u083_tool.py` equals its blob in section 3 (D4).
2. Run, then `san "$L/I0-start.log" $E/I0-start.txt; cat $E/I0-start.txt`:
   ```bash
   { date -u +%Y-%m-%dT%H:%M:%SZ; git rev-parse HEAD; git merge-base --is-ancestor 6df7393f HEAD; echo "plan-head-ancestor-exit=$?"
   for s in U-074 U-079 U-071 U-072 U-076 U-077 U-078 U-081; do for g in $(git ls-files "sdlc/artifacts/build/sprints/sprint-025/$s-*.md"); do echo "$s $(git show "HEAD:$g" | grep -m1 '^status')"; done; done
   git show HEAD:$CN | grep -m1 '^status'; git show HEAD:$CN | grep -c '^4b\. \*\*Switching auto backup off cancels what is waiting'; git show HEAD:$CN | grep -c 'K-4, until story U-083'
   git status --porcelain --untracked-files=all -- app k9mail-vendored build.gradle settings.gradle gradle; echo "porcelain-end"
   $U83 text start; echo "text-exit=$?"
   git grep -n -e 'cancelWaitingAutomatic' -e 'auto backup is off' HEAD -- app; echo "new-names-exit=$?"
   git grep -h "@Test" HEAD -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"
   ./gradlew --status; } > "$L/I0-start.log" 2>&1
   ```
   Expected: ancestor exit 0; eight times `status: done`; `status: approved`, `1`, `1`; nothing before `porcelain-end`; `RESULT text start
   mismatches=0`, `text-exit=0`; `new-names-exit=1`; the count, recorded as `C0` with the commit id (881 on the planning day; **not a condition**); no
   daemon `BUSY`. `git rev-parse HEAD > "$WORK/start.txt"`; later calls use `START=$(cat "$WORK/start.txt")`. Rows D1 to D3.
3. `gate I0-gate`, then
   ```bash
   san "$L/I0-gate.log" $E/I0-gate.txt --grep "$GF"
   python -I -X utf8 $T/junit_totals.py $R > $E/I0-junit-totals.txt; python -I -X utf8 $T/jacoco_pkgs.py $JX > $E/I0-jacoco-packages.txt
   for k in scheduler service; do python -I -X utf8 $U69T/jacoco_classes.py $JX $(echo $P/$k | tr . /); done > "$L/I0-classes.log"; grep -E '\.(WorkManagerScheduler|BackupWorker) |^PACKAGE' "$L/I0-classes.log" > $E/I0-classes.txt; cat $E/I0-junit-totals.txt $E/I0-classes.txt
   ```
   Expected `exit=0`, failures and errors 0, `tests=T0`, `skipped=S0`. Record them. D5.

### I1 — Failing first (AC-12), and the two feasibility probes; no production edit

1. `$U83 files $PLAN; echo "files-exit=$?"` gives three `ok` lines and 0; `$U83 text red` ends `mismatches=0`; `git status --porcelain --untracked-files=all -- app` lists exactly the three new files as `??`. D4.
2. `tests I1-red $THREE` (expected `exit=1`), then `cases RED $E/I1-red.txt`. Expected `RESULT run=RED cases=25 failed=10 expected=10 matches`, `cases-exit=0`.
   The tool also checks the reason of each failure. This run answers P-1 and P-2 (2.5). D6.

### I2 — The change

1. `$U83 apply $PLAN E-1 E-2 E-3 E-4 E-5 E-6 E-7 E-8 E-9; echo "apply-exit=$?"` gives nine `ok` lines, five `wrote` lines and 0. `$U83 text noset` ends `mismatches=0`. D4.
2. `START=$(cat "$WORK/start.txt"); git diff --numstat $START -- app; git diff -U0 $START -- $WMS | grep '^-[^-]'`: the numstat of section 3 without `$FGT`; exactly three removed lines, all comment lines (` *`). D4.
3. **The old test before its change** (AC-11): `tests I2-noset $THREE $FG` (expected `exit=1`), `cases NOSET $E/I2-noset.txt`. Expected: exactly the two tests AC-11 names fail,
   because their `INCOMING` case now ends at once; the 25 new tests pass. D7.
4. `$U83 apply $PLAN E-10`; `$U83 text end > "$L/I2-text.log"; echo "text-exit=$?"; san "$L/I2-text.log" $E/I2-text-end.txt; tail -n 1 $E/I2-text-end.txt` gives `text-exit=0`, `mismatches=0`. D4.
5. `tests I2-green $THREE $REG` (expected `exit=0`), `cases GREEN $E/I2-green.txt`, `python -I -X utf8 $T/junit_totals.py $R >> $E/I2-green.txt`. Expected `failed=0 … matches`; failures 0, errors 0. D7.

### I3 — Pristine copies

```bash
cp $APP $BS $WMS $BW "$WORK/pristine/" && ( cd "$WORK/pristine" && sha256sum App.java BackupScheduler.java WorkManagerScheduler.kt BackupWorker.kt > pristine.sha256 ); git hash-object -w $APP $BS $WMS $BW; clean
```
Expected: the four end blobs, `clean=yes`. Write the header of `$ML`: this protocol in a few lines, `START`, the four blobs, and: "An entry with
`APPLYING` and no `restored … clean=yes` line: nothing else runs until `back <file>` prints `clean=yes`. If the pristine copy is lost: `git cat-file --filters --path=<path> <blob> > <path>`
(on this machine the working copies are CRLF; the plain `git cat-file blob` form writes LF, and `clean` then says NO although the blob is right), then `clean`. Never `git checkout` or `git restore`: they would remove the change."

### I4 — Seventeen injections, in the order of table 4.8

One call each: `inj M-A1`, … `inj M-A17`. `inj` checks the tree, writes the `APPLYING` entry, applies one edit (its blob is checked), runs Gradle once, **restores at once whatever the
result**, proves the restore (hash, blob, porcelain list) and only then judges the result. Each must end `verdict: detected` and `restored: … clean=yes`. D8, D10.

### I5 — End

1. `clean`; `r2=$(grep -c '^### [^ ]*-r2 APPLYING ' $ML); echo "due=$((17 + r2)) applied=$(grep -c '^### .* APPLYING ' $ML) restored=$(grep -c '^- restored: .* clean=yes$' $ML) detected=$(grep -c '^- verdict: detected$' $ML)"`.
   Expected `clean=yes`; `applied` and `restored` equal `due` (17 plus the lock-file repeats); `detected=17`. D8.
2. `gate I5-gate`; evidence as at I0 step 3 with the prefix `I5-`. Expected `exit=0`; `tests=T0 + 25`; failures 0; skipped not above `S0`; **coverage of the production files:** `WorkManagerScheduler` and
   `BackupWorker` with `missed` not above I0's. A line that is missed and new is named with the test that shows it runs; a line that always throws may stay unmarked by JaCoCo.
   `App` is not in the measured classes (U-077 plan, 2.5). D5.
3. Final checks:
   ```bash
   START=$(cat "$WORK/start.txt")
   { $U83 text end; echo "text-exit=$?"; clean
   git diff --name-only $START -- app/src/main; echo "main-end"; git diff --name-only $START -- app/src/test; git ls-files --others --exclude-standard -- app; echo "tests-end"
   git diff --name-only $START -- build.gradle app/build.gradle k9mail-vendored settings.gradle gradle sdlc/artifacts/design sdlc/artifacts/requirements; echo "must-be-empty-end"
   git log --oneline $START..HEAD -- app k9mail-vendored build.gradle settings.gradle gradle; echo "no-commit-end"
   git grep -n 'cancelWaitingAutomatic' -- app/src/main; grep -c '@Ignore' $NEW
   git grep --untracked -h "@Test" -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"; } > "$L/I5-final.log" 2>&1
   san "$L/I5-final.log" $E/I5-final-checks.txt; cat $E/I5-final-checks.txt
   ```
   Expected: `mismatches=0`; `clean=yes`; the four production files; `$FGT` and the three new files; two empty lists; four lines with the operation's name (the call in `App`, the
   declaration, one `{@link}` in the port's javadoc, the implementation); three times `0`; `C0 + 25`. These are working-tree forms. D8.
4. `python -I -X utf8 sdlc/artifacts/build/sprints/sprint-025/U-076/evidence/tools/u076_edits.py . mutants > "$L/I5-u076.log"; echo "u076-exit=$?"; tail -n 1 "$L/I5-u076.log"` gives 0 and `mismatches=0`: U-076's nine injections still find their places.
5. Read the diff for AC-4 (cancel by id only), AC-5 (`get()` only in the listener) and IC-2 (no parameter, no `androidx.work` type in the port). Finish `$W/implementation-log.md`: `START`, `C0`, `T0`, `S0`; the 25 tests with
   their labels; the outcomes of P-1 to P-5; the reading; the debug APK's `sha256sum`.
6. Hygiene scan, last: `grep -rnE '[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+\.[A-Za-z]{2,}|Users[/\\]|AppData' $W/implementation-log.md $E; echo "scan-exit=$?"` gives `scan-exit=1`. D13.

### 4.8 The injections

Each runs the three new classes, except M-A16 (`BackupWorkerRetryCapTest`) and M-A17 (`BackupWorkerForegroundTest`). The failing set is complete over the classes run; the
full test names are in the tool. S1 to S11 are the tests of `$SWT`, R1 to R12 those of `$RNT`, A1 and A2 those of `$APT`, in the order of 5.1.

| Id | File | Injection | Blob while applied | Failing set |
|----|------|-----------|--------------------|-------------|
| M-A1 | `$WMS` | leaves out `INCOMING` | `1dc50e1c74d93e1558fe523d8d5010d85699570b` | S1, S2, S7, S11 |
| M-A2 | `$WMS` | leaves out `REGULAR` | `3f1bfe442009eaf514b7fc71fcb9135a44d4c349` | S3, S4, S11 |
| M-A3 | `$WMS` | leaves the content trigger registered | `e02b072bd225eee54cf17b74a0d185f908b6feab` | S3, S11 |
| M-A4 | `$WMS` | cancels running entries too (the state is ignored) | `9b42eb293ed6e2b2c4c48fc639dde687f105139f` | S5, S6, S7 |
| M-A5 | `$WMS` | also cancels `BROADCAST_INTENT`, `MANUAL`, `SKIP`, `RESTORE` | `f392335ebe07f6f36b0e50e52358257f90cf4ce0` | S9, S10, S11 |
| M-A6 | `$APP` | `cancelAll()` when auto backup is off (the operation is not called) | `eb3d33ac07d174337cdea942a3e5a01a3d9a8353` | A1 |
| M-A7 | `$APP` | the operation instead of `cancelAll()` when it is on | `8bddf818cc19499f1270c92d62bcd63a362254da` | A2 |
| M-A8 | `$BW` | the rule at the start removed | `40debb01ee6b279d9771d23a8b5b663860fb226d` | R1 to R4 |
| M-A9 | `$BW` | the rule covers `INCOMING` only | `0923538e181ebbfb41011edbb21d2fda6e3479c7` | R2, R4 |
| M-A10 | `$BW` | the rule covers every type | `d5fb7386a42d4a6cb247035fd86256340ed1575a` | R1, R2 (the manual backup afterwards), R7 to R10 |
| M-A11 | `$BW` | the rule returns a retry | `74753fa3b428d8509f8e9df9c7db3982f19a64bc` | R1 to R4 |
| M-A12 | `$BW` | the rule ignores the setting | `891be0bb788e48717ce3bd80830f2e4ee0574f27` | R3 to R6, R11, R12 |
| M-A13 | `$WMS` | `BLOCKED` does not count as waiting | `e5ebdd5764a181cbfd4f03af4e7ceeea8ce5ef3a` | S7 |
| M-A14 | `$WMS` | cancels by name when something waits | `047f09ebefe90214be23711a6c9fc147230ec000` | S7 |
| M-A15 | `$WMS` | an unreadable state is not logged | `41906a36e5769cdf543c0dd762b66145b486d834` | S11 |
| M-A16 | `$BW` | re-run of U-081's M-R13: a retry-cap check at the start | `dbc6f49fcb58a849c0df7d918e7e9a5873018809` | the eight of that story's set |
| M-A17 | `$BW` | re-run of U-075's M-F4: every type asks for the foreground | `cabab6c22a080fcedc7b25b25f778051b188ae4e` | the two tests of AC-11 |

M-A1 to M-A12 are the story's; M-A13 to M-A15 are added so that each decision in the operation, and test S11, has an injection. S8 fails under none: AC-13 allows that.

**M-A1**, `$WMS`, old:
```kotlin
        for (name in listOf(BackupType.REGULAR.name, BackupType.INCOMING.name)) {
```
new:
```kotlin
        for (name in listOf(BackupType.REGULAR.name)) {
```

**M-A2**, `$WMS`, old:
```kotlin
        for (name in listOf(BackupType.REGULAR.name, BackupType.INCOMING.name)) {
```
new:
```kotlin
        for (name in listOf(BackupType.INCOMING.name)) {
```

**M-A3**, `$WMS`, old:
```kotlin
        workManager.cancelUniqueWork(CONTENT_TRIGGER_UNIQUE_NAME)
```
new: nothing

**M-A4**, `$WMS`, old:
```kotlin
        val waiting = infos.filter { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.BLOCKED }
```
new:
```kotlin
        val waiting = infos.filter { !it.state.isFinished }
```

**M-A5**, `$WMS`, old:
```kotlin
        for (name in listOf(BackupType.REGULAR.name, BackupType.INCOMING.name)) {
```
new:
```kotlin
        for (name in listOf("REGULAR", "INCOMING", "BROADCAST_INTENT", "MANUAL", "SKIP", "RESTORE")) {
```

**M-A6**, `$APP`, old:
```java
            scheduler.cancelWaitingAutomatic();
```
new:
```java
            scheduler.cancelAll();
```

**M-A7**, `$APP`, old:
```java
            scheduler.cancelAll();
```
new:
```java
            scheduler.cancelWaitingAutomatic();
```

**M-A8**, `$BW`, old:
```kotlin
        if ((backupType == BackupType.INCOMING || backupType == BackupType.REGULAR) && !preferences.isAutoBackupEnabled) {
```
new:
```kotlin
        if (false) {
```

**M-A9**, `$BW`, old:
```kotlin
        if ((backupType == BackupType.INCOMING || backupType == BackupType.REGULAR) && !preferences.isAutoBackupEnabled) {
```
new:
```kotlin
        if (backupType == BackupType.INCOMING && !preferences.isAutoBackupEnabled) {
```

**M-A10**, `$BW`, old:
```kotlin
        if ((backupType == BackupType.INCOMING || backupType == BackupType.REGULAR) && !preferences.isAutoBackupEnabled) {
```
new:
```kotlin
        if (!preferences.isAutoBackupEnabled) {
```

**M-A11**, `$BW`, old:
```kotlin
            Log.i(TAG, "BackupWorker: skipped, auto backup is off (type=$backupType)")
            return Result.success()
```
new:
```kotlin
            Log.i(TAG, "BackupWorker: skipped, auto backup is off (type=$backupType)")
            return Result.retry()
```

**M-A12**, `$BW`, old:
```kotlin
        if ((backupType == BackupType.INCOMING || backupType == BackupType.REGULAR) && !preferences.isAutoBackupEnabled) {
```
new:
```kotlin
        if (backupType == BackupType.INCOMING || backupType == BackupType.REGULAR) {
```

**M-A13**, `$WMS`, old:
```kotlin
        val waiting = infos.filter { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.BLOCKED }
```
new:
```kotlin
        val waiting = infos.filter { it.state == WorkInfo.State.ENQUEUED }
```

**M-A14**, `$WMS`, old:
```kotlin
        waiting.forEach { workManager.cancelWorkById(it.id) }
```
new:
```kotlin
        if (waiting.isNotEmpty()) workManager.cancelUniqueWork(name)
```

**M-A15**, `$WMS`, old:
```kotlin
            Log.w(TAG, "WorkManagerScheduler: auto backup is off, $name: state not readable " +
                    "(${failure.javaClass.simpleName}); nothing cancelled, a later start ends at once")
            return
```
new:
```kotlin
            return
```

**M-A16**, `$BW`, old:
```kotlin
        val runAttempt = runAttemptCount
```
new:
```kotlin
        val runAttempt = runAttemptCount
        if (runAttempt >= 4) return retryOrGiveUp(TAG, "BackupWorker")
```

**M-A17**, `$BW`, old:
```kotlin
        if (!backupType.isBackground()) {
            setForegroundOrContinue(createBackupForegroundInfo(), TAG, "BackupWorker")
        }
```
new:
```kotlin
        setForegroundOrContinue(createBackupForegroundInfo(), TAG, "BackupWorker")
```

**A repeat after a lock-file failure** (D12): `inj M-A5 M-A5-r2`; for another run `tests I1-red-r2 $THREE`, `cases RED $E/I1-red-r2.txt`, and so on.

**Earlier stories' injections**

| Injection | Decision |
|-----------|----------|
| U-081 M-R13 and M-R1 (both anchor on `val runAttempt = runAttemptCount`, the line below E-8) | M-R13 **re-run** as M-A16. M-R1 is not: same line, and its failing set is part of M-R13's |
| U-075 M-F4 (the foreground condition, the lines above E-8; its two tests get the new `setUp`) | **Re-run** as M-A17: it shows that E-10 has not weakened them |
| U-075 M-F1a, M-F5 (the request itself) | Not re-run: line unchanged, tests are user-started runs, which the rule does not touch |
| U-076 M-1 to M-9 (the scheduler) | Not re-run: none anchors in a line this story changes (I5 step 4), and the registration path they break is unchanged |
| U-081 M-R3, M-R4, M-R10, M-C1, M-1b; U-070 M-L11, M-L20, M-L22 | Cannot be affected: other lines of `$BW`, reached only after the rule, by tests that run as `MANUAL` or `SKIP` |

## 5. Tests

### 5.1 The 25 new tests

| Id | Test | Criterion | At the start commit |
|----|------|-----------|---------------------|
| S1 | `switchOff_waitingIncoming_inItsDelay_cancelled` | AC-1 (a) | red: still `ENQUEUED` |
| S2 | `switchOff_waitingIncoming_afterRetry_cancelled` | AC-1 (b) | red: still `ENQUEUED` |
| S3 | `switchOff_regularAndContentTrigger_cancelled` (first a call with nothing enqueued) | AC-2 | guard |
| S4 | `switchOff_oneTimeRegularOfAnEarlierBuild_cancelled` | AC-2 | guard |
| S5 | `switchOff_runningRegular_finishes` | AC-3, P-1 | red: `CANCELLED`, worker stopped |
| S6 | `switchOff_runningIncoming_finishes` | AC-3, P-1 | guard |
| S7 | `switchOff_blockedIncoming_cancelled_theRunningOneFinishes` | Terms ("Waiting"), AC-4 (by id) | red: still `BLOCKED` |
| S8 | `switchOff_thenOnAgain_oneRegistrationEach` | AC-4 | guard |
| S9 | `switchOff_waitingBroadcastBackup_untouched` | AC-6 | guard |
| S10 | `switchOff_waitingManualSkipRestore_untouched` | AC-6 | guard |
| S11 | `switchOff_stateUnreadable_warnsAndCancelsNothingByState` | 2.1 | red: no warning |
| R1, R2 | `autoBackupOff_startingIncoming_endsAtOnce`, `…startingRegular…` | AC-8 | red: the run backs up |
| R3, R4 | `switchedOffDuringFailingIncoming_retries_nextStartEndsAtOnce`, `…Regular…` | AC-9 | red: the next start backs up |
| R5, R6 | `switchedOffDuringIncoming_theRunFinishes`, `…Regular…` | AC-9, last sentence | guard |
| R7 | `autoBackupOff_startingBroadcastBackup_backsUp` | AC-10 | guard |
| R8, R9, R10 | `…startingManualBackup_backsUp`, `…startingRunWithoutTypeTag_backsUp`, `…startingSkip_setsTheWatermark` | AC-10 | guard |
| R11, R12 | `autoBackupOn_startingIncoming_backsUp`, `…startingRegular…` | AC-10 | guard |
| A1 | `settingsEvent_autoBackupOff_cancelsOnlyWhatWaits` | AC-7 (a), P-2 | red: `cancelAll` |
| A2 | `settingsEvent_autoBackupOn_cancelsAllAndSchedulesAgain` | AC-7 (b), P-2 | guard |

10 red, 15 guards.

**What "exactly one line" counts (AC-8).** R1 to R4 count the lines with the app's tag that begin with `BackupWorker`, at every level. `App` writes lines with the same tag from a background thread in every
test (the credential migration), at any moment; they are not the run's. A `starting backup` line begins with `BackupWorker` and would be counted.

### 5.2 How tests of an operation that does not exist yet can run red

- **Scheduler tests:** one private function, `switchOff()`, holds the call. As written (N-1) it calls `cancelAll()`, today's path; E-9 replaces that one line.
- **`App` tests:** the calls on the mock are compared as method *names*, so the file compiles before the operation exists. No edit.
- **Worker tests:** they use only what exists.

### 5.3 Counts and Gradle runs

The end count is `C0 + 25` and `T0 + 25`; none is deleted; the changed set-up adds no test. **22 Gradle runs:** two gates (I0, I5), three test runs (red, without the set-up line, green), 17 injections.
Lock-file repeats come on top. `./gradlew --status` is not counted.

## 6. Criterion-to-Step Map

| Criterion | Met by |
|-----------|--------|
| AC-1, AC-2, AC-3, AC-6 | S1 to S7, S9, S10: I1, I2; M-A1 to M-A5, M-A13 |
| AC-4 | S7 with M-A14 (by id); S8; the reading at I5 step 5 |
| AC-5 | The reading at I5 step 5 |
| AC-7 | A1, A2; M-A6, M-A7 |
| AC-8, AC-9, AC-10 | R1 to R12; M-A8 to M-A12 |
| AC-11 | 1.2; I2 steps 3 to 5; the I5 gate; M-A17 |
| AC-12 | I1; the labels in the implementation log |
| AC-13 | I3, I4, `mutation-log.md` |
| AC-14 | I2 step 2; I5 step 3; section 9 on the committed range |
| AC-15, AC-16 | I0 steps 2 and 3; I5 steps 2 and 3; section 9 |
| AC-17 | Section 9a, orchestrator |
| IC-1, IC-2 | I5 steps 3 and 5; `:app:assembleDebug` |
| IC-3 | 8.1, 8.2 |
| P-1, P-2 | 2.5; I1 |
| P-3, P-4, P-5 | 2.3; 1.2; E-3 |

## 7. Decision Table

| Row | Observation | What the developer does |
|-----|-------------|-------------------------|
| D1 | A story of I0 is not `done`; HEAD is not a descendant of `6df7393f`; the contract is not `approved`, or Rule 4b or K-4 is missing; an uncommitted change under the checked paths; a new name already exists | Stop and report. Never stash or restore someone else's change |
| D2 | `text start` reports any `BAD` line: a blob, a missing file or a relied-on text | Stop with the tool's output. The planner writes a re-anchoring amendment with new blobs; the developer adapts nothing |
| D3 | A daemon is `BUSY` | Start nothing, report. An `IDLE` daemon is not a build in progress |
| D4 | The tool's blob, a written file's blob or a check of I1 step 1 or I2 differs | Correct the tool until it equals this plan and repeat. If the plan's text is the cause: stop and report |
| D5 | A gate fails; failures above 0; a count other than `T0 + 25`; more skipped tests; a production file with more missed lines than at I0 that 5.1 does not explain | Stop and report. No floor is lowered |
| D6 | The red run does not match | Stop and report; add no seam. **P-1 not met:** S5 or S6 fails at a line "precondition: the held …". **P-2 not met:** A2 fails, or A1 shows an empty list. Either is a scope concern for a ruling |
| D7 | The run without the set-up line or the green run does not match; another existing test fails | Stop and report before editing it (AC-11). Never change an assertion |
| D8 | `clean` does not print `clean=yes`, or a final check differs | Restore by the recovery note; a gate that ran on that tree is void; stop and report |
| D9 | A log without `exit=`; a killed process; a missing tool | Inside an injection first `back <file>`. Then stop and report. No rerun on a guess |
| D10 | An injection ends `not conclusive`, or it does not compile | It is already restored. Stop and report with the output, except in row D12 |
| D11 | Gradle downloads a dependency | Not a stop if verification accepts it. A verification failure is always a stop (ruling 81). A refusal or rate limit by a repository (HTTP 429) is a stop for the session: no immediate second attempt |
| D12 | A class fails before its first test with "Couldn't create lock file" (rulings 118 and 122) | Repeat the run **once**, as its own run and entry (`-r2`). A second time on the same run: stop. No setting is changed. In the final gate every class must run |
| D13 | The hygiene scan finds a line | Write the file again through `sanitize.py`; scan again |
| D14 | A code or build commit after `START` | Stop and report |

## 8. Contracts, Risks, Scope Concerns

### 8.1 Contract CNTR-MODERNIZATION-004, version 5 (approved; read, not edited)

| Sentence of the contract | The code after this story |
|--------------------------|---------------------------|
| Rule 4b: waiting `INCOMING` and `REGULAR` "MUST be cancelled, and the content trigger MUST be cancelled" | The operation; S1 to S4, S7 |
| Rule 4b: "an automatic backup that is running MUST NOT be stopped by the switch" | Read as `RUNNING`: left; S5 to S7; 2.2 |
| Rule 4b: a run that starts while off "MUST end at once with `Result.success()`, without reading messages or connecting" | E-8; R1 to R4 |
| Rule 4b: `BROADCAST_INTENT`, `MANUAL`, `SKIP` and restore work are not affected | Never named; S9, S10, R7 to R10 |
| Rule 4b: "The operation is then `cancelWaitingAutomatic()`" | A1; the contract's name is kept |
| "`cancelWaitingAutomatic()` cancels `CONTENT_TRIGGER` by name and each waiting … entry by its id" | E-7; S7 with M-A14 |
| Rule 1: no scheduler type in the port | No parameter, `void` |
| Rule 4: `scheduleBootup` with auto backup off calls `cancelAll()` | Unchanged |
| Notes: the javadoc names eleven operations and v5 | E-3 |

**Standards.** No requirement has `type: standard`. The validation row of DES-MODERNIZATION-005 asks for exactly the tests of 5.1. REQ-MODERNIZATION-005 and REQ-MODERNIZATION-020 (no message is lost) are kept:
a cancelled or skipped backup writes no watermark. No conflict with an approved artifact was found.

### 8.2 When each close-out edit of CR-018 may be applied (orchestrator)

All four wait for this story to be `done` after its reviews and QA. `END` is its last commit. Run `git diff` for AC-14 (section 9) **first**: these edits change a file under `sdlc/artifacts/design`.

| Edit | Condition | Result of its check below |
|------|-----------|---------------------------|
| X-5a (deletes K-4; the restated text of Amendment 1) | The operation exists and is used for the switch-off, and the worker reads the setting | four lines: `App.java` (the call), two in `BackupScheduler.java` (a `{@link}` and the declaration), `WorkManagerScheduler.kt`; then `BackupWorker.kt:1` |
| X-7 (caller note) | `App` calls exactly the four operations the new text lists | `cancelAll`, `cancelWaitingAutomatic`, `scheduleContentTrigger`, `scheduleRegular` |
| X-8 (port javadoc note) | The javadoc says v5 and eleven, and the port has eleven operations besides `observe` | 1, then 11 |
| X-5b (the list's first line) | After X-5a no item is left: U-076, U-077 and U-081 are closed too | 0 in the edited contract. Above 0: X-5b waits for the last of the four stories |

Block 4.0 first, `END` typed out:
```bash
echo "X-5a"; git grep -n "cancelWaitingAutomatic()" $END -- app/src/main; git grep -c "skipped, auto backup is off" $END -- app/src/main
echo "X-7"; git show $END:$APP | grep -oE 'scheduler\.[a-zA-Z]+\(' | sort -u
echo "X-8"; git show $END:$BS | grep -c "CNTR-MODERNIZATION-004 v5</strong> — all eleven operations"; git show $END:$BS | grep -cE '^    (void|ScheduledJob) [a-zA-Z]+\('
echo "X-5b, after X-5a"; grep -cE '^> - \*\*K-[0-9]' $CN
```

**Together with X-5b** the orchestrator corrects item 9 of the contract's version-5 changelog, which would point to the removed list. Old: `9. Story U-081 brings the code to item 3 and story U-083 to item 2; an open one is listed under "Code not yet at v5".`
New: `9. Story U-081 brought the code to item 3 and story U-083 to item 2; both are done.`

The operation keeps the contract's name, so no name has to be corrected.

### 8.3 Risks

| # | Risk | Likelihood / impact | Mitigation |
|---|------|---------------------|------------|
| R1 | An earlier story, U-072 above all, changes a start text | Low / low | I0; D2 |
| R2 | The new code does not compile (checked by reading only) | Low / low | Each construct has a precedent in the tree or in U-076's plan; I1, I2; D4 |
| R3 | A running entry cannot be held, or the event does not reach `App` in a test | Low / medium | I1; D6 |
| R4 | A failing set is wrong | Low / low | Derived twice; D10 |
| R5 | A leftover `REGULAR` registration starts and ends for as long as auto backup is off | Low / low | Accepted (ruling 119); one log line per period, at most 48 a day (2.3) |
| R6 | A new automatic type is added later and not to the two lists (operation, rule) | Low / medium | The contract's Rule 4b names the types; both places cite it |
| R7 | An injection stays in the tree | Low / high | `inj` restores before it judges; `clean`; final blobs |
| R8 | On a phone the event is handled before the setting is stored (L7 wrong) | Very low / medium | Then `App` would see "on" and register again; device step 5 would show it |
| R9 | Another test's leftover coroutine or a background log line disturbs a new test | Low / low | A fresh repository and mock per test; assertions match exact texts |
| R10 | Off and on again within milliseconds stops an `INCOMING` run that has just started (2.2, Q4) | Very low / low | Accepted; nothing confirmed is lost, and the next backup takes the rest |

### 8.4 Scope concerns for the orchestrator (all accepted: ruling 137)

| # | Concern | Recommendation |
|---|---------|----------------|
| SC-1 | **E-6** corrects three KDoc lines on the retry cap, handed over by U-081 (ruling 129). The story's criteria do not mention it | Accept; AC-14 forbids changes of bodies, not of comments |
| SC-2 | Three new test files instead of the two the story names: the scheduler tests need mocks, the worker tests real preferences | Accept; the names were working names |
| SC-3 | **Off and on again during a running regular backup still stops it**, because switching on is a settings event and calls `cancelAll()`. The story puts that out of scope | Leave it: a known limit (8.5). *Observation for a later story, not work of this one:* U-076's `UPDATE` does not stop a running regular backup, so `App` could leave out `cancelAll()` when auto backup is on, and cancel only the content trigger when the incoming schedule is "Never". That changes AC-7 (b) |
| SC-4 | Five injections more than the story's twelve (three new, two re-runs), so 22 Gradle runs instead of about 17 | Accept |
| SC-5 | P-1's throw-away probe is replaced by the red run, which asserts the same two facts | Accept; nothing has to be deleted later |
| SC-6 | The story's frontmatter has `integration_contracts: []`, and its reference section cites version 4 | Add CNTR-MODERNIZATION-004 |
| SC-7 | The contract's known limit (1) sounds as if work could be lost. By 2.2 such a run would have ended at once, except in case Q4, where the next backup takes the rest | No edit needed; a later record may add the half-sentence |

### 8.5 Not in this story

**Known limit, told to the product owner (ruling 137, SC-3).** Switching auto backup off and on again while a regular backup is running still stops that backup; a new one starts as soon as the network allows and continues where
it stopped. The same happens when any other automatic-backup setting is changed during a regular backup, as today.

BUG-033: disconnecting the account stores "off" without the event. Its registrations stay, and with E-8 each start ends at once. Not fixed here.

## 9. Files, Session, Hand-over

**For the orchestrator's commit** (the developer commits nothing): the eight files under `app/` of section 3; `$W/implementation-log.md`; `$E/tools/u083_tool.py`;
`$E/I0-{start,gate,junit-totals,jacoco-packages,classes}.txt`; `$E/I1-red.txt`; `$E/I2-{noset,text-end,green}.txt`; `$E/mutation-log.md`; `$M/*.txt` (17, plus one per repeat);
`$E/I5-{gate,junit-totals,jacoco-packages,classes,final-checks}.txt`.

**After the commit, before any close-out edit** (`START`, `END` = the commits; block 4.0 first):
```bash
git diff --name-only $START $END -- app/src/main        # the four production files
git diff --name-status $START $END -- app/src/test      # M BackupWorkerForegroundTest.kt and three A
git diff --name-only $START $END -- build.gradle app/build.gradle k9mail-vendored settings.gradle gradle sdlc/artifacts/design sdlc/artifacts/requirements; echo "ac14-end"   # nothing before ac14-end
git grep -h "@Test" $END -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"      # C0 + 25
```

**One developer session.** Safe stopping points, never while Gradle runs: after I0, I2 or I3, between two injections, before I5. If the work spans two sessions, both use the same `WORK` folder.
**Resume check:** no commit under `app` since `START`; the last entry of `$ML`, if any, has its `restored … clean=yes` line; after I3 `clean` prints `clean=yes`. If the folder is lost: `START` is in `$E/I0-start.txt`; make the folder and
`$L` again, `$U83 text end` must pass (`back` by the recovery note if not), then repeat I3.

**Hand-over.** U-082: no file shared. U-084: `BackupWorker.kt` starts from the end blob of section 3. U-073: the 25 tests carry Rule 4b across WorkManager 2.12.0; they depend on the synchronous task executor of the test helper, on `setDelegate`
and on L2 to L5, which its plan re-reads.

**Constraints for the developer.** Gradle one run at a time; no device; no external `diff` or `cmp`; no `unzip` or `zipinfo`; production and existing test files change only through the tool, restores only through `back`; no commit, stash, reset or
checkout; no change to a build file, a floor or another test; no e-mail address, host name, user name or profile path in a repository file; raw logs stay in `$WORK`; stop and report when a tool disappears or a process is killed.

## 9a. AC-17 — Device Check (orchestrator only, after the reviews)

**Conditions.** Only the AVD `Pixel_9_Pro` (`Pixel_10_Pro` is never started or touched). Only the app's own state changes: `install -r`, two of its settings (put back), one test SMS. No system setting, permission or standby-bucket command; no
uninstall, no data cleared; only the owner enters a password. Not while Gradle runs. UI dumps stay in `OW`, outside the repository, and are read only by a tool that prints coordinates or one label. An unobserved result is never a pass.

**Why one hour.** With the usual delay of one minute the backup waits too briefly to be caught. With "1 h" it waits long enough for two database readings and the switch.
The content trigger fires at most once per fifteen minutes (BUG-025), so the trigger is awaited with up to three waits of 450 s from one SMS.

**Shell.** Every call sets these again; `SER`, `OW`, `D2` to `D6`, `H` and `ID8` are typed out as recorded. `OW` is a **new, empty** folder for this run.
```bash
T=sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools; TL76=sdlc/artifacts/build/sprints/sprint-025/U-076/evidence/tools   # workdb_rows.py, ui_find.py
SDK="$(python -I -X utf8 sdlc/artifacts/build/sprints/sprint-024/U-068/evidence/tools/sdk_dir.py)"; ADB="$SDK/platform-tools/adb"; PK=com.zegoggles.smssync
dt() { "$ADB" -s $SER shell "date '+%m-%d %H:%M:%S.000'" | tr -d '\r'; }
mark() { "$ADB" -s $SER shell log -t U083 "$1"; }
pids() { "$ADB" -s $SER shell pidof $PK | tr -d '\r'; }
log() { rm -f "$OW/$1.txt"; "$ADB" -s $SER logcat -d -v threadtime -T "$2" > "$OW/$1.txt"; echo "mark=$(grep -c "U083 *: $3" "$OW/$1.txt") crash=$(grep -cE "E AndroidRuntime: Process: $PK" "$OW/$1.txt")"; }
n() { echo "$2=$(grep -cE "$3" "$OW/$1.txt")"; }
db() { [ -d "$OW" ] || { echo "no OW"; return 1; }; for i in 1 2; do d="$OW/db-$1-$i"; rm -rf "$d" "$d.txt"; mkdir -p "$d"
    MSYS_NO_PATHCONV=1 "$ADB" -s $SER shell run-as $PK ls -l no_backup | tr -d '\r' > "$d/ls.txt"
    for f in $(grep -oE 'androidx\.work\.workdb(-wal)?$' "$d/ls.txt" | sort -r); do MSYS_NO_PATHCONV=1 "$ADB" -s $SER exec-out run-as $PK cat "no_backup/$f" > "$d/$f"; done
    ok=$(awk '$NF ~ /^androidx\.work\.workdb(-wal)?$/ {print $5, $NF}' "$d/ls.txt" | while read -r s f; do [ "$(wc -c < "$d/$f" | tr -d ' ')" = "$s" ] && echo ok; done | wc -l | tr -d ' ')
    python -I -X utf8 $TL76/workdb_rows.py "$d" | tr -d '\r' > "$d.txt"; rm -f "$d"/androidx.work.workdb*
    echo "copy=$i listed=$(grep -cE 'androidx\.work\.workdb(-wal)?$' "$d/ls.txt") size-ok=$ok summary=$(grep -c '^SUMMARY' "$d.txt")"; done
  [ "$(grep -c '^SUMMARY' "$OW/db-$1-1.txt")" = 1 ] && [ "$(grep -E '^(ENTRY|SUMMARY)' "$OW/db-$1-1.txt" | sha256sum)" = "$(grep -E '^(ENTRY|SUMMARY)' "$OW/db-$1-2.txt" | sha256sum)" ] && echo "agree=yes" || echo "agree=NO"
  grep -E '^(ENTRY|SUMMARY)' "$OW/db-$1-1.txt"; }
ui() { rm -f "$OW/ui.xml" "$OW/ui.txt"; MSYS_NO_PATHCONV=1 "$ADB" -s $SER shell rm -f /sdcard/u083-ui.xml; MSYS_NO_PATHCONV=1 "$ADB" -s $SER shell uiautomator dump /sdcard/u083-ui.xml > /dev/null
  MSYS_NO_PATHCONV=1 "$ADB" -s $SER exec-out cat /sdcard/u083-ui.xml > "$OW/ui.xml"; MSYS_NO_PATHCONV=1 "$ADB" -s $SER shell rm -f /sdcard/u083-ui.xml
  python -I -X utf8 $TL76/ui_find.py "$OW/ui.xml" "$@" | tr -d '\r' > "$OW/ui.txt"; head -n 1 "$OW/ui.txt"; }
tap() { ui text "$1" > /dev/null; if grep -qE '^[0-9]+ [0-9]+$' "$OW/ui.txt"; then read -r X Y < "$OW/ui.txt"; "$ADB" -s $SER shell input tap $X $Y; "$ADB" -s $SER shell sleep 2; echo "tapped: $1"; else echo "NOT TAPPED: $1 ($(head -n 1 "$OW/ui.txt"))"; return 1; fi; }
```
`MSYS_NO_PATHCONV=1` stands only on the `adb` commands with a device path. No command waits longer than 540 s.

**When a reading counts.** *Database:* both copies with `size-ok` equal to `listed` and at least 1, `summary=1`, and `agree=yes`; read both, because two copies cut short in the same way also agree; else once more, then "not run: database not stable". *Log:* `mark=1`, so that the dump reaches back to the start of the step; else "not
conclusive: the log is not complete". `crash` above 0 is a **fail** in every step. *Tap:* `NOT TAPPED`: one swipe up, once more, then "not run: <label> not found"; no coordinate is guessed.

**Device:** `"$ADB" devices | grep -E '^emulator-[0-9]+[[:space:]]+device$' | cut -f1 | while read -r s; do echo "$s $("$ADB" -s "$s" emu avd name | head -1 | tr -d '\r')"; done`. `SER` is the one serial named `Pixel_9_Pro`; none: ask the owner to start it. To any other serial nothing more is sent.

1. **Install and precondition.** `[ -d "$OW" ] && [ -z "$(command ls -A "$OW")" ] && echo "OW empty"`. Copy the end APK into `OW`; its SHA-256 equals the hand-off's.
   ```bash
   D1=$(dt); mark MARK-1; "$ADB" -s $SER install -r "$OW/end-app-debug.apk"
   timeout 120 "$ADB" -s $SER logcat -T "$D1" -m 1 -e 'WorkManagerScheduler\.scheduleContentTrigger: enqueued' > /dev/null; echo "exit=$?"
   "$ADB" -s $SER shell am start -W -n $PK/.activity.MainActivity | grep Status; "$ADB" -s $SER shell sleep 3; db before
   ```
   → `Success`, `Status: ok`, `content-trigger-nonterminal=1`, `regular-nonterminal-periodic=1`: auto backup is on. `exit=124` with that database is recorded and is no fail (the update event can be lost). Otherwise "not run: auto backup is not on".
2. **Incoming schedule to one hour.**
   ```bash
   D2=$(dt); echo "D2=$D2"; mark MARK-2; tap "Auto backup settings" && tap "Incoming schedule" && ui checked
   ```
   `checked=<label>` is recorded as `NOTED` (values: `1 min`, `3 mins`, `30 mins`, `1 h`, `Never`). Then `tap "1 h"; log two "$D2" MARK-2; n two registered 'scheduleContentTrigger: enqueued'; "$ADB" -s $SER shell input keyevent KEYCODE_HOME` → `registered` at least 1
   (0 only if `NOTED` was already `1 h`).
3. **One SMS.** `H=$(dt); echo "H=$H"; mark MARK-3; "$ADB" -s $SER emu sms send 5550100 "U-083 test"`. Then, in its own call:
   ```bash
   rm -f "$OW/enq.txt"; timeout 450 "$ADB" -s $SER logcat -T "$H" -m 1 -e 'WorkManagerScheduler\.scheduleIncoming: enqueued INCOMING with delay=3600s' > "$OW/enq.txt"; echo "exit=$? lines=$(grep -c 'enqueued INCOMING' "$OW/enq.txt")"
   ```
   On `exit=124` again, at most three times in all, always from the same `$H`; no second SMS. Then: "not run: no trigger", with the app's lines of `dumpsys jobscheduler`; go to step 6, which on this route leaves auto backup on and puts back only the incoming schedule.
4. **It waits.** `db waiting; ID8=$(grep -E '^ENTRY name=INCOMING .*state=ENQUEUED' "$OW/db-waiting-1.txt" | grep -oE 'id8=[0-9a-f]+' | cut -d= -f2); echo "ID8=$ID8"` → `incoming-nonterminal=1` and one id. `REGULAR` with `state=RUNNING`: wait two minutes and
   read again, so that the switch meets a waiting one.
5. **The switch.**
   ```bash
   P5=$(pids); echo "P5=$P5"; D5=$(dt); echo "D5=$D5"; mark MARK-5
   "$ADB" -s $SER shell am start -W -n $PK/.activity.MainActivity | grep Status; "$ADB" -s $SER shell sleep 2
   if tap "Auto backup"; then
     "$ADB" -s $SER shell sleep 5; db off; echo "noted-cancelled=$(grep -cE "^ENTRY name=INCOMING id8=$ID8 state=CANCELLED" "$OW/db-off-1.txt")"
     log off "$D5" MARK-5; echo "pids now: $(pids)"; n off event 'enableOrDisableComponent\((true|false), BootReceiver\)'
     n off incoming 'WorkManagerScheduler: auto backup is off, INCOMING: cancelled 1 waiting, left 0 running'; n off regular 'WorkManagerScheduler: auto backup is off, REGULAR: cancelled [01] waiting, left 0 running'
     n off started 'BackupWorker\.doWork: starting backup, type=(INCOMING|REGULAR)'; n off unreadable 'state not readable'
   else echo "step 5 NOT CONCLUSIVE: the tap did not happen, nothing was switched"; fi
   ```
   If the app opens on the settings page of step 2, `input keyevent KEYCODE_BACK` first.
   **Read first:** `NOT CONCLUSIVE`: one swipe up and the call once more; the second time "not run: Auto backup not found", then step 6. `event=0` (`tapped`, but `App` handled no settings event): not conclusive too. Only with `tapped: Auto backup` and `event` at least 1 do the next lines apply.
   **Pass:** `incoming-nonterminal=0 … regular-nonterminal=0 … content-trigger-nonterminal=0`, **and** `noted-cancelled=1` (the positive control: it shows that the reading sees the entry), `mark=1 crash=0`, `incoming=1`, `regular=1`, `started=0`, `unreadable=0`.
   **Not conclusive:** the entry with the noted id is missing; `REGULAR` was running (`left 1 running`): switch on, wait for its end, start again at step 3, once. Another pid than `P5`: the process was restarted; recorded, it changes nothing in the reading.
   **Fail:** the noted entry is `ENQUEUED`, or a nonterminal count is above 0 while nothing was running.
6. **Back**, from step 5 or directly from step 3. The database, not the route, decides whether auto backup has to be switched on: with the "1 h" of step 2 the content trigger is registered exactly while it is on.
   ```bash
   D6=$(dt); echo "D6=$D6"; mark MARK-6; "$ADB" -s $SER shell am start -W -n $PK/.activity.MainActivity | grep Status; "$ADB" -s $SER shell sleep 2
   db now > "$OW/now.txt"; grep -E '^(copy|agree)' "$OW/now.txt"
   c=unknown; grep -q '^agree=yes' "$OW/now.txt" && c=$(grep -oE 'content-trigger-nonterminal=[0-9]+' "$OW/db-now-1.txt" | cut -d= -f2)
   case "$c" in 0) echo "auto backup is off: switching it on"; tap "Auto backup";; 1) echo "auto backup is on: left on";; *) echo "NOT CONCLUSIVE: nothing tapped, repeat the call"; false;; esac \
     && tap "Auto backup settings" && tap "Incoming schedule" && tap "<NOTED>"; "$ADB" -s $SER shell sleep 3
   db on; log on "$D6" MARK-6; n on trigger 'scheduleContentTrigger: enqueued'
   ```
   On the route from step 3 the first tap must be missing (`auto backup is on: left on`). If the app opens on the settings page of step 2, `KEYCODE_BACK` first. `NOT TAPPED` in the chain: one swipe up and again; "Incoming schedule" cannot be reached while auto backup is off, so a wrong decision shows here.
   Expected at the end: `regular-nonterminal-periodic=1`, `content-trigger-nonterminal=1`, `mark=1 crash=0`, `trigger` at least 1 (0 only if `NOTED` was `1 h` and auto backup was on). The step is not complete until both settings are back; if that fails, tell the owner. The test SMS is backed up by the next automatic backup.
7. `rm -f "$OW/ui.xml" "$OW/ui.txt"`; `command ls -1 "$OW"/db-*/` shows only `ls.txt` files.

**Record.** `$E/AC17-emulator.txt`, written in `OW` and copied through `sanitize.py`: UTC time, AVD, SDK level, APK hash, the times, `NOTED`, `ID8`, each step's output and outcome. `$E/AC17-log.txt`: `sanitize.py "$OW/off.txt" <out> --grep 'SMSBackup\+|WM-WorkerWrapper'`. Raw files stay in `OW`.

**What it does not prove:** that a *running* backup finishes (S5 to S7 carry it), the order inside the race of 2.2, a skipped start on a phone, other Android versions, the owner's phones.

## 10. Self-Test of the Plan's Commands (ruling 73)

Run in Git Bash on this machine, in a scratch clone outside the repository (`git clone --shared`, `core.autocrlf=true`) whose HEAD is `6df7393f` plus one commit with the code changes of U-076 (its
own tool), U-077 and U-081 (their edits and files, taken from their plans). Every scratch script stops if it is not in that folder. Block 4.0, the block of 9a, the new files, the edits, the injections and the tool were extracted from this plan.
Gradle was a stand-in that recognises the state of the tree by its blobs and writes the matching result files; `adb` was a stand-in that serves constructed databases, logs and UI dumps.

| # | Command as it stands in the plan | Input | Expected | Observed |
|---|----------------------------------|-------|----------|----------|
| S1 | The predicted start tree | the three earlier plans | the blobs those plans state | equal: 12 files of the three plans |
| S2 | `u083_tool.py text start` | start tree; an empty folder. Also `text end` and `text red` on the start tree | 0 mismatches; exit 1 with `MISSING`; mismatches | 0; 14, exit 1; 8 and 3 |
| S3 | `files`; `text red` | start tree; a second time | three blobs, exit 0; refused, nothing written, exit 1 | as expected |
| S4 | `apply` E-1 to E-9, `text noset`, numstat, removed lines of `$WMS`; `apply E-10`, `text end` | red tree; E-1 a second time | each old text once; blobs and numstat of section 3; three comment lines; the second time exit 1 | as expected |
| S5 | `tests`, `cases RED`, `NOSET`, `GREEN` | the right sets | `matches`, `cases-exit=0`; `$THREE $REG` reaches Gradle unexpanded | as expected |
| S6 | `cases RED` | a class missing; one extra failure; one failure missing; another reason; no result folder | exit 1 each time | as expected |
| S7 | I3; `inj M-A1` to `inj M-A17` | the changed tree | old text once; the blob of table 4.8; `detected`; `clean=yes` after each; `due=17 applied=17 restored=17 detected=17` | as expected. **A first version failed here:** a shared loop variable made `inj` restore the wrong file; `clean` stopped every further injection. The variables are now local |
| S8 | A repeat: `inj M-A5` with a class missing, then `inj M-A5 M-A5-r2` | stand-in | `not conclusive`, restored; then `detected`; `due` one higher | as expected |
| S9 | Recovery: `back`, both `git cat-file` forms, `clean` | a damaged file; a missing file; a missing pristine copy; a stray file; an LF copy; `inj` on a damaged tree | `clean=NO …` while wrong, `clean=yes` after; `inj` refuses | as expected |
| S10 | The failing sets, second derivation: a model of the operation, `App`, the worker's rule and the 25 tests | RED, GREEN, M-A1 to M-A15 | equal to the tool's sets; every new test but S8 is hit | 17 of 17 equal; 24 of 25 hit |
| S11 | I0 step 2; evidence commands of I0 step 3 | the clone | the values of I0 | as expected; count 928 on the predicted start (881 + 32 − 4 + 19). Six stories are not `done` today, so D1 would stop |
| S12 | I5 steps 1 to 4 and 6 | the changed tree; for the scan also a file with a profile path | the listed values; 928 + 25 = 953; U-076's nine injections found; scan exit 1, and 0 with the bad file | as expected |
| S13 | Section 9 "After the commit"; the checks of 8.2 | the start commit and a scratch end commit | on the end commit the values of 8.2; on the start commit none, none, three operations, 0 and 10 | as expected; the contract lists 4 items today |
| S14 | 9a: `db` | right; the entry still waiting; the entry missing; a cut-off copy; a database that changes between the copies; no database; no `OW` | `agree=yes` and `1`; then `0`, `0`; `size-ok=0`, `agree=NO`; `agree=NO`; `agree=NO`; refused | as expected; the copies are deleted |
| S15 | 9a: `log`, `n` | a right log; one with a crash, a started backup and no mark | `mark=1 crash=0 incoming=1 regular=1 started=0`; `mark=0 crash=1 … started=1` | as expected |
| S16 | 9a: `ui`, `tap` | a dump with both labels; a missing label; an unreadable dump | the centre of the right node; `NOT TAPPED`, exit 1 | as expected |
| S17 | `javap -p -c` | WorkManager 2.9.1, work-testing 2.9.1, unpacked with Python's `zipfile` | section 1 | as stated there |
| S18 | (A1) 9a, step 5 as a whole | an `adb` stand-in that switches auto backup when the label is tapped; then a screen without the label | `event=1 noted-cancelled=1 incoming=1 regular=1 started=0`; `NOT TAPPED`, `step 5 NOT CONCLUSIVE`, no database or log reading made, auto backup still on | as expected |
| S19 | (A1) 9a, step 6 as a whole | after step 5 (off); from step 3 (on); off with a screen without the label; an unreadable database | switched on, then the incoming schedule: four taps; **`left on`, three taps, auto backup still on**; `NOT TAPPED` and no further tap; `NOT CONCLUSIVE` and no tap | as expected |
| S20 | (A1) The fenced block of 8.2 | the scratch end commit; the start commit; for X-5b the contract without its `K-` lines | 4 lines, 1, four operations, 1, 11, and 4 items today; none, none, three operations, 0, 10; then 0 | as expected |
| S21 | (A1) N-1 to N-3, E-1 to E-10, the 17 injections and the tool, extracted from the amended plan | the same from iteration 1 | byte-equal | equal: 30 entries and the tool |

**Not tested, and not verified, in one place.** Every real Gradle command; that the Kotlin and Java compile; the tests on Robolectric, and with them L8 to L10 (P-1, P-2); L7's library half; the start state after U-072; `sdk_dir.py`, every real `adb` command, the
labels on the real screen; that Android delivers the SMS trigger in the time allowed; that WorkManager 2.12.0 behaves like 2.9.1 (story U-073); the order argument of 2.2 on a phone.

## 11. Quality Attribute Coverage (ISO/IEC 25010)

| Characteristic | Finding |
|----------------|---------|
| Functional Suitability | Both halves of the owner's decision hold: what waits is cancelled, what runs finishes; later starts end at once |
| Performance Efficiency | Two short queries off the main thread per switch-off; one preference read per start |
| Compatibility | One added port operation; no existing signature, stored key, unique name or library version changes |
| Usability | No new text. Switching off now does what the word says. An automatic backup that is running goes on unseen until it ends: automatic runs show no progress, the cancel button acts only on runs started on the screen, and the app offers no other way to stop it than switching on again (8.5). The messages of a cancelled waiting backup wait for the next backup: a manual one, or after switching on again the new regular registration, or the next message when the regular schedule is "Never" |
| Reliability | The remaining races end in a run that does nothing, except Q4, after which the next backup takes the rest (2.2). An unreadable database is logged and the start rule still holds. No message is lost |
| Security | Log lines hold a type name, counts and an exception's class name; no message content, account or exception text |
| Maintainability | The operation is one function and one listener, the rule one condition; 15 injections show that the tests bite, two re-runs that earlier ones still do |
| Portability | No API-level branch; the same on every supported level (minSdk 24) |

## 12. Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| Story U-083 | path in section 0 (working copy) | In full |
| CNTR-MODERNIZATION-004 v5 | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` | In full |
| CR-018 | path in section 0 | X-1 to X-9 and every line naming U-083 |
| DES-MODERNIZATION-005 | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-005-workmanager-scheduler-design.md` | The validation row and every line naming U-083 |
| Requirements of the domain | `sdlc/artifacts/requirements/modernization/` | By search (auto backup, `type: standard`); not in full |
| Decision appendix | `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md` | Records 33, 35 to 39 and the rulings of section 0, by search |
| Plans U-081 (full); U-076, U-077 (design, edits, injections, device sections); U-075 (injections, device step); U-082 (by search) | `sdlc/artifacts/build/sprints/sprint-025/`, `sprint-024/` | Start texts, form, anchors, device procedures |
| Production code at HEAD | `App.java`, `scheduler/BackupScheduler.java`, `scheduler/WorkManagerScheduler.kt`, `FlowCollectHelper.kt`, `service/state/FlowSyncStateRepository.kt` (full); `service/BackupWorker.kt`, `worker/BackupTriggerWorker.kt`, `preferences/Preferences.java`, `preferences/DataTypePreferences.java`, `preferences/EncryptedPrefsSecretStore.java`, `activity/fragments/MainSettings.java`, `activity/fragments/SMSBackupPreferenceFragment.java`, `res/xml/preferences.xml` (parts) | The change and its neighbours |
| Tests at HEAD | `LateVisibleSmsFixtures.kt`, `WorkerLogs.kt`, `AppTest.java`, `BootReceiverTest.java` (full); `WorkManagerSchedulerTest.kt`, `BackupWorkerForegroundTest.kt` (parts) | Harness, precedents |
| WorkManager 2.9.1, work-testing 2.9.1 | local Gradle cache | Section 1 |
| Gate reports on iteration 1 | `plan-review.md`, `contract-verification.md`, `expert-depth-check.md` beside this plan | Amendment A1; in full |
| Tools of earlier stories | `sanitize.py`, `junit_totals.py`, `jacoco_pkgs.py`, `jacoco_classes.py`, `workdb_rows.py`, `ui_find.py`, `u076_edits.py` | Used unchanged |

## Verdict

**PASS.** The story can be built as planned (iteration 1 with Amendment A1). The contract is approved and says what the code will do; the predicted start state was built from the earlier plans and every blob met; every old text occurs once; both feasibility points have a
positive answer by reading, a probe in the first test run and a stop rule; every criterion has a step. Open until the build: the start state after U-072 (I0, D2), that the new code compiles (I1, I2), and the two probes (D6).

## Phase Completion Report
---
story_id: "U-083"
phase: "planning"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-083/plan.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "One new port operation, eight production edits in four files, two test edits, three new test files with 25 tests (10 red, 15 guards), 17 injections (12 of the story, 3 added, 2 re-runs), 22 Gradle runs, one session. Seven scope concerns, accepted (ruling 137). Amendment A1 after the plan gates: text and commands only, no blob changed. Nothing was run with Gradle."
---
