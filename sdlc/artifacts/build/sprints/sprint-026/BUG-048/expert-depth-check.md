---
artifact_type: gate-result
gate: expert-depth-check
gate_id: "expert-depth-check"
checkpoint: plan-gate
story_id: "BUG-048"
verdict: PASS
verdict_detail: "PASS with recommendations (0 must, 0 should, 1 could). M-1 is cured: the error leaves the status row, also over a rotation. The findings of iteration 1 are answered, and six of the seven faults that no test caught are caught now; the seventh is accepted by ruling 258"
severity: warning
iteration: 2
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-27T14:59:41Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-026/BUG-048/plan.md (iteration 2, blob c59398e3d9ce2c3daa4b39ec9e3b0270ac88a980); evidence/tools/faults.md (blob 830487e1a3039aaed4deda1c8d126143d36de178)"
base_commit: "23431bf9"
blockers: 0
---

# Gate Report: expert-depth-check — BUG-048, iteration 2

## Verdict: PASS, with one could

**The plan is sound to build.** The encryption error now leaves the status row when the mark has gone, also if the phone is turned before, during or after the step. The other findings of iteration 1 are answered.

**The tests do not depend on chance, as far as I can see and run:** 2225 test runs in two orders of the classes, two Java processes side by side, no failure.

The one "could" is a line that keeps the assertion on the gate from going blind if someone rewords a log text. It changes no code of the app.

## 1. What I ran in this iteration

Outside Gradle, as in iteration 1: sources from HEAD, the new plan's texts applied and checked with its own tool. The code under `app/` is the same at `23431bf9` as at `6d001c1d`.

| Run | Result |
|---|---|
| Red state, the 29 new tests | 19 failed, 10 passed: as planned |
| Complete change, the 29 new tests | 0 failed |
| My X1, X2, X3, X6, X7, X8 against the new tests | each caught, by exactly one test |
| The new faults F-22, F-23, F-27 | exactly the named test failed, each time |
| My probe of the status row around a rotation, 6 cases | 0 failed; under F-22 four of them failed |
| The two new classes 40 times over; and, beside it, 15 rounds with three existing classes in between | 1160 and 1065 test runs, 0 failed |

Not repeated: the random orders, the real encryption library and the whole suite. Nothing that they rest on has changed; the planner ran the whole suite again.

## 2. The findings of iteration 1

| Finding | State | How I know |
|---|---|---|
| **M-1** The error stays on the screen | **Cured** | N-1 publishes `INITIAL` with the type `MANUAL`; the test reads the real row; F-22 is caught |
| **S-1** Two contract sentences without a test | **Answered** | X2 and X3 are caught; F-23, F-24 |
| **S-2** The threads that `App` uses | **Answered** | X1 and X7 are caught; F-25, F-26 |
| **C-1** The setting is read in the step | **Answered** | X6 is caught; F-27 |
| **C-2** X8, the gate opened too early | **Answered** | X8 is caught; F-28. See C-5 |
| **C-2** X5, `apply()` for the leftovers | **Accepted**, ruling 258 (3) | Named in section 4 of the plan |
| **C-3** A sign-in without a refresh token | **Handed over** | Ruling 258 (5): an addendum to BUG-042 at the close |
| **C-4** The figure of the reads | **Corrected** | Section 12 of the plan |

## 3. The points asked

### The idle state of type `MANUAL`, reader by reader

I searched `app/src/main` for every reader of the state, of `isBackground()` and of `INITIAL`. The plan's table is complete and right.

| Reader | With `INITIAL` of type `MANUAL` | Basis |
|---|---|---|
| The status row | Draws "Idle" and the date of the last backup; both buttons enabled, with their normal labels | run |
| `MainActivity.onBackupStateChanged` | Asks the type, then acts only on a missing permission: nothing. It gets the state again at each return to the screen, still nothing | read; the state carries no permission error: run |
| `onBackup`, `onRestore`, `SmsDefaultRoleHelper` | Ask whether something runs: no | read; `isRunning` false: run |
| `isFinished()` | False, so the default SMS app is not touched | run |
| `BackupWorker.kt:158` | Asks its own type, not the state | read |

### At a rotation

| Case | The row afterwards |
|---|---|
| Error, step, rotation, second rotation | Idle |
| Error, rotation, step | Idle |
| Error, the row is gone during the step, new row with the saved picture | Idle |
| Error after "Skip", step | Idle |

With `BackupState()` (F-22) each of the four keeps the encryption error.

### Risk R7: real, and rightly accepted

| "Permission problem" is on the row, then the phone is turned | The row afterwards |
|---|---|
| in a process that has published no state yet | Permission problem |
| after the step | **Idle** |
| after a backup that was started on the screen, **as today** | Done |

So the plan's comparison holds: a text that comes from an event and not from a state is lost at a rotation today too. The app asks for the permission again when a backup from the screen fails for want of it (`MainActivity.java:318-319`, read). A cure would belong to the row, not to this record.

### Can the tests pass or fail by chance?

- **`appOnCreate_runsTheStart`, the threads.** Both values are set on the migration's thread and read after `credentialMigration.get(…)`, which orders the two. They begin with the failing value, so a migration that never runs does not pass. The step can only wait in the main looper, because the test holds that thread until `idle()`.
- **The same, the gate's log line.** With X8 the line is written on the same thread just before the migration, so the fault is always caught. The other way round, the test can fail wrongly only if the start of an *earlier* test's `App` is still at work. This test's own start is over before the log is cleared, because `setUp` waits for it. The earlier one began before it and would have to outlast the new `App`, its complete start and the set-up of WorkManager. I did not see it in 70 runs of this test. It cannot be ruled out, but it needs no action.
- **`oneLineForTheOldEntries_andOneForTheMark`.** This class does not wait for the real `App`'s migration, which can log under the same tag meanwhile. Without a key store it writes a warning and a debug line, and the test counts information lines only. Robolectric's log takes lines from two threads safely (read in its compiled code), so none is lost. 70 runs, no failure.
- **A log left by another test** does no harm: both tests clear the log themselves, right before the part they read.
- **The order of the classes.** Each test gets a new `App`, a new state and new files. The gate itself is static and stays open after the first start in a process; that is why the test asks the log and not the gate, and it is the right choice.

## 4. The finding of this iteration

**C-5 (could). The assertion on the gate goes blind if the log text changes.** It looks for "migration gate signalled" and is content if it finds nothing. I reworded the line in `CredentialMigrationGate` *and* put X8 in: all 29 tests passed. *Expected* in `appOnCreate_runsTheStart`, after the assertion on `gateOpen`:

```kotlin
        assertWithMessage("fixture: the gate's log line is found once it is open")
            .that(ShadowLog.getLogs().any { "migration gate signalled" in it.msg.orEmpty() }).isTrue()
```

Run: with this line the 17 tests of the class pass, and with the reworded log text exactly this test fails. No expected set of a fault changes by it as far as I can see; I did not run the faults with it. The build does not need it.

## 5. Iteration 1, kept as evidence

It looked at the plan's blob `635ddcfc…` on `6d001c1d`; its verdict was FAIL because of M-1. "The plan" below is that one. The states of the findings are in section 2.

### 5.1 What I ran then

All of it outside Gradle, from HEAD's sources and the plan's texts, applied with the plan's own tool. As in the planner's set-up, `App` was compiled against `Hilt_App` and the new injected field was filled by one line.

| Run | Result |
|---|---|
| Red state, the 29 new tests | 19 failed, 10 passed: as planned |
| Complete change, the 29 new tests | 0 failed |
| My probe of the status row on the complete change | **3 of 3 cases failed** (M-1) |
| My probe of the tidying up with the real `EncryptedSharedPreferences` 1.1.0 and Tink 1.8.0 | 6 of 6 passed |
| My probe of random orders: real threads, WorkManager's real serial queue | 1000 starts, 0 without both registrations. In 415 the mark was still set when the event was sent, in 585 it had gone |
| Twelve faults of my own | 5 caught, **7 not** (5.3) |
| Five of the planner's: F-1, F-2b, F-9, F-11, F-13 | exactly the named tests failed |
| The plan with the texts of 5.2 (M-1, S-1, S-2, C-1): the 29 tests | red state 19 failed, complete change 0 failed |
| The same, whole suite | 1252 run, 2 ignored; 3 failed for a reason of my own set-up, below |

**The three failures** were in `BackupImapStoreDelegateIntegrationTest`: "Could not start mail server" on a fixed port, because two suites ran at once. Run alone, the class passed (9 of 9).

**I did not run the whole suite on the unchanged plan.** The runs above were on the plan with my texts, and on the plan with my faults in it.

### 5.2 The findings, as written then

#### Must

**M-1. The encryption error does not leave the screen.**

- **What the plan claims.** Summary, line 4: the step "takes the encryption error off the screen". Section 2, line 7: "it shows the error before R begins, and R replaces it." Section 12: "the error leaves the screen by itself." The contract demands it: "The encryption error leaves the screen if it is still what the screen shows" (CNTR-MODERNIZATION-003, "After it has gone").
- **Why it is not so.** The step publishes `BackupState()`. Its type is `UNKNOWN` (`BackupState.java:17`), and `BackupType.isBackground()` is true for every type but `MANUAL` and `SKIP`. The row drops such a state before it draws anything, at `StatusPreference.java:236`:

  ```java
  if (newState.backupType.isBackground() && newState.state != SmsSyncState.ERROR) return;
  ```

- **Run,** with the real row, the real view model and the planned `CredentialStoreStart`:

  | The error came from | Row before the step | Row after the step | Repository after the step |
  |---|---|---|---|
  | opening the app | Encryption error — backup paused | **the same** | `INITIAL`, no exception |
  | a tap on "Backup" | the same | **the same** | the same |
  | a tap on "Restore" | the same | **the same** | the same |

- **How likely.** It needs the owner to open the app during the start that lifts the block. The screen's check then runs right after `App.onCreate`, while the migration still has to open the store. How long that takes on a phone was not measured.
- **Expected code** in N-1 (with imports of `BackupType` and `SmsSyncState`):

  ```kotlin
        if (repository.state.value.exception is EncryptionDegradedException) {
            // The status row shows no state of a background type but an error, and BackupState() is of type UNKNOWN,
            // which counts as one (StatusPreference.backupStateChanged). So the idle state is of type MANUAL.
            repository.emitState(BackupState(SmsSyncState.INITIAL, 0, 0, BackupType.MANUAL, null, null))
        }
  ```

  I advise against changing the filter in `StatusPreference` instead. The row collects the current state as soon as it is bound, so an idle state let through there would overwrite the snapshot that is restored after a rotation (read, not run).
- **Expected test** in N-4, `theEncryptionErrorOnTheScreen_goesWithTheMark`. Before the loop, with imports of `ContextThemeWrapper`, `LayoutInflater`, `FrameLayout`, `TextView`, `PreferenceViewHolder` and `StatusPreference`:

  ```kotlin
        val themed = ContextThemeWrapper(app, R.style.SMSBackupPlusTheme_Light)
        val view = LayoutInflater.from(themed).inflate(R.layout.status, FrameLayout(themed), false)
        val row = StatusPreference(themed)
        row.onBindViewHolder(PreferenceViewHolder.createInstanceForTests(view))
        val label = view.findViewById<TextView>(R.id.status_label)
  ```

  In the loop, in place of the comparison with `BackupState().toString()`; and `row.onDetached()` after the loop:

  ```kotlin
            assertThat(label.text.toString()).isEqualTo(app.getString(R.string.status_encryption_degraded))
            startAndStep()
            assertThat(repository.state.value.exception).isNull()
            assertThat(repository.state.value.state).isEqualTo(SmsSyncState.INITIAL)
            assertThat(label.text.toString()).isEqualTo(app.getString(R.string.status_idle))
  ```

- **Run:** with this code the test passes; with the plan's `BackupState()` exactly this test fails. **Take that in as a new fault, F-22.** The old text of F-16 contains the changed line and has to be written anew: the tool refused it. The figures become 24 faults and 26 Gradle runs; the tests stay 29.

#### Should

**S-1. Two sentences of the contract have no test that would notice their breach.** Both faults passed all 29 tests and the existing suite.

- **X2: the migration overwrites the two tokens.** "A value in the store wins" is tested for the password alone, and so is F-6. *Expected* in `noMarker_aValueInTheStoreIsKept_andTheOldEntryGoes`, one round for each name:

  ```kotlin
        for (name in OLD.keys) {
            files.store().clear()
            OLD.forEach { (old, value) -> files.putOld(old, value) }
            files.putEncrypted(name, "new $name")
            files.putMark()
            files.store().migrateFromPlaintext()
            assertWithMessage(name).that(files.credentials()).isEqualTo(encrypted(OLD + (name to "new $name")) + MARKER)
        }
  ```

- **X3: the mark goes before the store's commit.** The contract: "If that start migrates, it goes after the commit of the migration." *Expected* in `noMarker_mark_oldEntries_areMigrated_andTheMarkGoes`:

  ```kotlin
        assertThat(files.writes.map { it.substringBefore(' ') })
            .containsExactly("store", "credentials", "credentials_meta").inOrder()
  ```

**S-2. Nothing tests on which threads `App` runs the start and the step.** The proof in section 2 rests on the step being on the main thread, and story U-035 on the migration not being there. `theStep_runsOnTheMainThread_…` makes its own executor, so it says nothing about the one `App` hands over.

- **X1:** `App` passes `Runnable::run` instead of the main executor. **X7:** `App` runs the start on the main thread. Neither was caught, by the new tests or by the existing suite.
- *Expected* in `appOnCreate_runsTheStart`: the stand-in for `migrate()` sets `migratedOnTheMainThread = Looper.myLooper() == Looper.getMainLooper()`, and between the `get(…)` and `idle()` stand

  ```kotlin
        assertWithMessage("migrated on the main thread").that(migratedOnTheMainThread).isFalse()
        Mockito.verify(app.scheduler, Mockito.never()).scheduleRegular()
  ```

**Checked for S-1, S-2 and C-1:** with these texts each of X1, X2, X3, X6 and X7 is caught by exactly one test. **Expected sets change.** Of those I ran again, F-2b and F-9 now also fail `noMarker_mark_…`, and F-10 also fails `appOnCreate_…` and `autoBackupOff_…`. The planner has to run all faults again and take the sets from there.

#### Could

- **C-1. "R reads the setting itself" is not tested** (X6: the setting is read before the migration). *Expected* at the end of `autoBackupOff_nothingIsRegistered`: set the mark, switch auto backup on, `start()`, switch it off, `idle()`, nothing registered.
- **C-2. Two smaller faults also pass everything:** the gate is signalled before the start runs (X8), and the leftovers are removed with `apply()` (X5). X8 concerns behaviour of today that this change moves code around. X5 costs one repetition at the next start at most.
- **C-3. A sign-in without a refresh token stores "none", and that does not count as held.** The app does so when the account comes from the phone's account list (`AccountManagerAuthActivity.java:165`, `TokenRefresher.java:69`). With the real library `contains` is then true and `get` is null (run). So a migration that comes later puts the *old* refresh token beside the *new* access token, and beside a marker the old entry stays for good. It is so at HEAD, it agrees with the contract's word "holds", and it needs a failed first migration as well. One sentence in the record's scope concerns is enough.
- **C-4. "One to three more reads per start"** (section 12): at a healthy start it is five look-ups in memory (the mark twice, the three names once) and one small file that is loaded on the migration's thread. No harm; the figure is wrong.

### 5.3 My faults, on the plan of iteration 1

| | What a careless developer does | Caught by the plan's tests |
|---|---|---|
| X1 | `App` hands over an executor that runs at once | **no** (S-2) |
| X2 | the migration overwrites the two tokens | **no** (S-1) |
| X3 | the mark goes before the store's commit | **no** (S-1) |
| X4 | leftovers: `contains()` asked instead of `get()` | yes, 1 test |
| X5 | leftovers: `apply()` instead of `commit()` | **no** (C-2) |
| X6 | auto backup is read before the migration | **no** (C-1) |
| X7 | `App` runs the start on the main thread | **no** (S-2) |
| X8 | `App` signals the gate before the start runs | **no** (C-2) |
| X9 | the step calls `scheduleBootup()` | yes, 2 |
| X10 | the refresh token is forgotten in the leftovers | yes, 1 |
| X11 | only a backup's error leaves the screen, not a restore's | yes, 1 |
| X12 | leftovers go only if both values are equal | yes, 3 |

The seven were also run with the existing suite: X7 alone, the other six together in one build. No assertion of an existing test failed. In the build with six, seven tests met the port problem of 5.1; that class alone then passed.

### 5.4 The five questions

**1. Does an order leave the automatic backups unregistered? None found.**

- **Fact 8 is right,** read in the library's source (2.12.0). `CancelWorkRunnable.forName` and `enqueueUniquelyNamedPeriodic` both hand their work to `workTaskExecutor.serialTaskExecutor`, one queue in the order of the calls. An `UPDATE` that finds a cancelled entry deletes it and enters the new one. If the `UPDATE` fails on a leftover one-time entry, the scheduler's fallback joins the same queue later and reads the mark again.
- **Callers.** Searched: `cancelAll()` and the two registrations are called by `App.rescheduleJobs()`, and `scheduleBootup()` by `BootReceiver`, all on the main thread. `emitState` is called in `MainViewModel` only.
- **`Dispatchers.Main.immediate`** can run the handler inside the sender's call, but on the main thread, and so never inside the step.
- **A WorkManager that is not initialised yet:** the step is posted, so it runs after `App.onCreate` has returned.
- **A second process:** no component in the merged manifests names one.
- **Exceptions:** one in `migrate()` does not skip the step (F-11, run). One in the handler of the event or in the step ends the app, as one in the handler does today.

**2. Can a credential be lost or damaged? Not by this change.**

| Case | Result |
|---|---|
| Old and encrypted entries in one file | run with the real library: they stand side by side; only held ones go; the store's values stay readable |
| Two views on one file | both are the same object in one process, because the library asks Android for the same file (read) |
| A value that cannot be decrypted, or is missing | run with the real library: the old entry stays, the mark goes |
| An empty string in the store | counts as held, the old entry goes (run). Right: only a later action can have stored it |
| `commit()` fails | read: the old entries then stay on disk and the next start repeats the tidying up. A failed removal of the mark repeats the step, which does no harm |
| `contains` on the plain view | finds readable names only; the library's names are encrypted (run) |
| Is a value in the store always the newer one? | Yes. One gap: a password stored between the question and the migration's commit is overwritten, as at HEAD. The window is that of a few calls |

**3. A blocked phone at the update that brings this change:**

1. Android starts the app for the "package replaced" message. `App.onCreate` hands the migration to its thread.
2. The settings event of the update is handled. If the mark is still set, both entries are cancelled and the new ones refused.
3. The migration opens the store, finds the marker, removes held leftovers and then the mark, and posts the step.
4. The step registers both. The regular backup is a new entry without a delay, so it runs as soon as the network allows and takes what the block held back. At "Never" the next message, a tap or story U-092 does.
5. If the owner opens the app before the mark has gone, the error appears, and by the plan of iteration 1 it stayed there (M-1, now cured). The buttons work all the same.
6. If the store still cannot be opened, the mark stays, and the update has cancelled both entries, as today.

**4. The tests.** 5.1 to 5.3.

**5. A healthy start** writes nothing: the plan's guard, and my run with the real library, where the file's content was equal before and after. The additional reads are those of C-4, off the main thread.

## 6. What stays unproven

- The Gradle build, Hilt's generated injection of the new field, coverage and lint.
- The phone's key store: a real failed opening, how often it happens, and how long an opening takes.
- Anything on a device. The plan's device check cannot show the error leave the screen, and says so.
- A process that ends between the mark's removal and the registration (the known limit).
- A rotation of the real activity: my probe saved and restored the row alone.
- The other new and changed faults, which only the planner ran on this iteration.

## Phase Completion Report
---
story_id: "BUG-048"
phase: "plan-gate/expert-depth-check"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-026/BUG-048/expert-depth-check.md"
errors: []
notes: "Iteration 2: 0 must, 0 should, 1 could. M-1 cured and run on the real status row, also around a rotation; R7 is real and the same as today after a backup started on the screen. S-1, S-2, C-1, C-4 and X8 answered, X5 accepted (ruling 258), C-3 handed to BUG-042. X1, X2, X3, X6, X7, X8 and F-22, F-23, F-27 each caught as expected. 2225 test runs in two class orders without a failure. C-5: one control line so that the assertion on the gate does not go blind if the log text changes."
---
