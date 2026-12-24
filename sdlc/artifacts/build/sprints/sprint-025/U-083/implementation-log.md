---
artifact_type: implementation-log
story_id: "U-083"
verdict: "PASS"
agent: "Developer"
timestamp: "2026-12-24T00:11:36Z"
files_changed: 5
files_created: 5
tests_added: 49
tests_passing: 975   # the gate of I6: 977 tests, 0 failures, 0 errors, 2 skipped
---

# Implementation Log: U-083

Plan: `sdlc/artifacts/build/sprints/sprint-025/U-083/plan.md` (iteration 1 with Amendments A1 to A4). Three sessions: I0 to I3, then I4 and I5, then the rework step I6 after the code review (B-1). **All are complete; no stop row fired.** The sections I0 to I5 are left as they were recorded; the counts after I6 are in section "I6: Rework".

## Hand-over

| Item | Value |
|------|-------|
| Last finished step | I6, outcome A (the probe is kept): the probe passed at its one run, M-A31 detected, the gate green with 977 tests, the final checks as expected, `clean=yes`, `probe=yes` |
| `START` | `162bdb116edbf59fe2c709ed6f504a5d0853085f` |
| `C0`, `T0`, `S0` | 928, 928, 2 |
| P-1 | **Met.** The harness holds a plain `Worker` in `RUNNING`: S5 and S6 passed their preconditions, and at the start code S5 failed with `CANCELLED, worker stopped: true`, so `cancelAll()` stops a running regular backup |
| P-2 | **Met, without a seam in `App`.** The event reaches the handler of the real `App`: A2 (guard, auto backup on) passed, and A1 failed with the call `cancelAll`, not with an empty list |
| Next step | None for the developer. The orchestrator: the code review's second look at B-1, QA, the commit (plan section 9: ten files under `app/`, five of them new) |
| Gradle runs | 38: 4 in the first session (baseline gate, red, before E-10, green), 31 in the second (30 injections, end gate), 3 in the third (probe, M-A31, gate); `refusal=none` after each |
| `-r2` repeats, rows that fired | no repeat, no stop row. D15 (information): the framework's hook changed the story's front matter when this log was first written (`updated_at`, and `current_build_phase` from `implementation` to `review`); left as it is |
| For U-073 | The probe adds to what that story has to read again: the last three rows of the table in plan section 9, and `AutoBackupOffOrderTest` in its AC-23 |
| Still open | AC-17 (device check; its evidence is the orchestrator's, `evidence/AC17-emulator.txt` and `AC17-log.txt`) and IC-3 (the contract's close-out edits): both the orchestrator's. AC-14 and AC-15 on the committed range, after the commit |

## I0: Start State and Baseline

| Item | Read | Plan |
|------|------|------|
| `START` | `162bdb11`, a descendant of `6df7393f` (documentation commit on top of `addddad1`) | the start commit is read here |
| Eight earlier stories | all `done` | `done` |
| Contract | `approved`; Rule 4b and K-4 once each | the same |
| `git status` on the checked paths | empty | empty |
| `u083_tool.py text start` | `mismatches=0` | the same |
| New names in `app` | none | none |
| Count at `START` (`C0`) | 928 | 928 |
| Baseline gate | `exit=0`, `refusal=none`, BUILD SUCCESSFUL in 1 min 12 s | `exit=0` |
| `T0`, `S0` | 928 tests, 0 failures, 0 errors, 2 skipped | 928 and 2 |
| `WorkManagerScheduler`, `BackupWorker` missed lines | 25; 16 | recorded |

In the baseline gate the compile tasks were up to date; the unit tests ran.

## I1: Failing First (AC-12)

No production edit. The tool wrote the four new test files; all four blobs equal the plan's. Run on the unchanged code: `exit=1`, `refusal=none`,
`RESULT run=RED cases=46 failed=14 expected=14 matches`. The tool also checked the reason of each failure. Evidence: `evidence/I1-red.txt`.

| Red test | Failed with |
|----------|-------------|
| S1, S2, S13 | the entry is still `ENQUEUED` instead of `CANCELLED` |
| S5 | `CANCELLED, worker stopped: true` instead of `RUNNING, worker stopped: false` |
| S7 | the blocked entry is still `BLOCKED` |
| S11 | no warning about the unreadable state (0 instead of 2) |
| S12 | `cancelUniqueWork REGULAR` while the state is open |
| R1 to R4, R13, R14 | the start with auto backup off backed up one item |
| A1 | `cancelAll` instead of `cancelWaitingAutomatic` |

The 32 guards passed. The points of plan section 2.5 that only this run could show: G1 (WorkManager's own `UPDATE` leaves the held run alone, and it ends into its next
period) and G7, G8 (the caller does not wait) passed on the unchanged code; S12 failed for its labelled reason, so its stand-in with an open state behaves as read.

## I2: The Change

| Step | Result |
|------|--------|
| E-1 to E-9 and E-11 by the tool | ten `ok` lines, five files written, `text noset` `mismatches=0` |
| numstat against `START` | `App.java` 5/2, `BackupScheduler.java` 23/7, `WorkManagerScheduler.kt` 42/3, `BackupWorker.kt` 9/0: the plan's |
| Removed lines of `WorkManagerScheduler.kt` | three, all comment lines |
| Run before E-10 (AC-11) | `exit=1`; `RESULT run=NOSET cases=58 failed=2 expected=2 matches`: exactly `automaticTypes_doNotRequestForeground` and `automaticTypes_foregroundRefused_runAsToday`; the 46 new tests pass. Evidence: `evidence/I2-noset.txt` |
| E-10 by the tool | `text end` `mismatches=0`; `BackupWorkerForegroundTest.kt` 1/0. Evidence: `evidence/I2-text-end.txt` |
| Green run | `exit=0`; `RESULT run=GREEN cases=101 failed=0 expected=0 matches`; 17 classes, 185 tests, 0 failures, 0 errors, 0 skipped. Evidence: `evidence/I2-green.txt` |

**Two case counts are one lower than in the plan's self-test** (row S31: 59 and 102; read here: 58 and 101). Nothing is missing: `BackupWorkerForegroundTest.kt`
has 13 `@Test` lines, but the last one belongs to a second class in that file, `BackupWorkerForegroundApi24Test`, which `cases` does not count. The steps of
section 4 state no count for these two runs, and the tool's judgement does not use one.

## I3: Pristine Copies

The four production files are copied to the work folder with their SHA-256 list; `git hash-object -w` gives the four end blobs of plan section 3; `clean=yes`.
The header of `evidence/mutation-log.md` is written.

## I4: Thirty Injections (AC-13)

The second session began with the checks of plan section 9: `START` equal, no commit under the checked paths since then, `clean=yes`, the mutation log at its header's last line, `next=M-A1`,
the nine files at the end blobs of plan section 3. Then one `inj` call per row, in the order of table 4.8. Every run: `exit=1`, `refusal=none`, the failing set and the reason of each failure as the
plan states, `cases-exit=0`, `verdict: detected`, `restored … clean=yes`. No repeat. Evidence: `evidence/mutation-log.md`, `evidence/mutations/`.

| Id | Cases | Failed = expected | | Id | Cases | Failed = expected | | Id | Cases | Failed = expected |
|----|------|------|-|----|------|------|-|----|------|------|
| M-A1 | 37 | 5 | | M-A11 | 37 | 6 | | M-A16 | 31 | 14 |
| M-A2 | 37 | 3 | | M-A12 | 37 | 8 | | M-A17 | 12 | 2 |
| M-A3 | 37 | 3 | | M-A13 | 37 | 1 | | M-A21 | 78 | 5 |
| M-A4 | 37 | 3 | | M-A14 | 37 | 2 | | M-A25 | 46 | 2 |
| M-A5 | 37 | 3 | | M-A15 | 37 | 1 | | M-A26 | 46 | 3 |
| M-A6 | 37 | 1 | | M-A29 | 37 | 1 | | M-A27 | 46 | 2 |
| M-A7 | 37 | 3 | | M-A30 | 37 | 1 | | M-A28 | 46 | 1 |
| M-A8 | 37 | 6 | | M-A18 | 37 | 3 | | M-A22 | 78 | 3 |
| M-A9 | 37 | 3 | | M-A19 | 37 | 2 | | M-A23 | 78 | 2 |
| M-A10 | 37 | 11 | | M-A20 | 37 | 1 | | M-A24 | 78 | 1 |

Checked by script over the thirty result files: 45 of the 46 new tests failed under at least one injection. The one that did not is S8 (`switchOff_thenOnAgain_oneRegistrationEach`), the exception
AC-13 allows.

## I5: End

| Check | Result |
|-------|--------|
| Counts | `due=30 applied=30 restored=30 detected=30`; `next=none: go to I5`; `clean=yes` |
| End gate (AC-16) | `exit=0`, `refusal=none`, BUILD SUCCESSFUL in 1 min 49 s; **974 tests**, 0 failures, 0 errors, 2 skipped; floors held |
| `WorkManagerScheduler` | covered 162 to 179, missed 25 to 25; no line of the new operation (`:520-542`) is missed |
| `BackupWorker` | covered 166 to 169, missed 16 to 16; no line of the new rule is missed |
| Tool | `text end` `mismatches=0`; U-076's nine injections still find their places (`u076-exit=0`, `mismatches=0`) |
| Changed under `app/src/main` (AC-14) | exactly the four production files |
| Changed under `app/src/test` | `BackupWorkerForegroundTest.kt` and the four new files; no `@Ignore` in the new files |
| Build files, designs, requirements; commits since `START` | nothing; none |
| `@Test` lines (AC-15) | 928 at `START`, 974 in the working tree: +46, all of this story |

AC-14 and AC-15 are read here in their working-tree form; plan section 9 has the commands for the committed range.

**End APK.** The debug APK of the end gate was copied at once to `apk/end-app-debug.apk` in the work folder the orchestrator named; the device check installs that copy.
SHA-256 `0c17472cf895a46b7d3c035059509f6b3002c9b09332f8b132c92682ab4894ad`, built from these blobs (`git hash-object`, each equal to the plan's):

| File | Blob |
|------|------|
| `App.java` | `fdad0ea2dabab19d5a464815c9ece6dad90110ef` |
| `BackupScheduler.java` | `fc0f2472d4b521d6e399370d7f4d357f820da5bf` |
| `WorkManagerScheduler.kt` | `352de240704597caf7ea55f7667bda053d0708e8` |
| `BackupWorker.kt` | `ced4ea5341d4608f2ab945f770ec76e10c553c28` |
| `BackupWorkerForegroundTest.kt` | `020e764b10cc4bdfbb4a0550b4ede8a2a76757c4` |
| `AutoBackupOffSwitchTest.kt` | `3300853fb596a73a2f4dfa81d2322f2f4a37a5c9` |
| `AutoBackupOffRunTest.kt` | `8068b9b3d8ae379ad277924b77b3325c4d2c4761` |
| `AppSettingsEventTest.java` | `f0326b2310adfb6d0d41d7c1f4c555c359be0405` |
| `RegularRegistrationTest.kt` | `3b6e8ad1452809b56531ccc79b7193c98b175430` |
| `AutoBackupOffOrderTest.kt` (added at I6, after the APK) | `5ef3549f5878322473bed6df1ed2a2b574ed0fda` |

**Coverage of other packages** (`I0-` against `I5-jacoco-packages.txt`):

- `activity`: 198 both times.
- `preferences`: 448 to 449. This is not the pattern of BUG-039 item 3 (443 or 448). By reading, the new line is `Preferences.java:201`, `getIncomingTimeoutSecs()`: every earlier test mocks that
  getter, and `AppSettingsEventTest` is the first to run it on real preferences. The I0 report was not kept line by line, so the two reports were not compared on this. If it is so, later stories read 449 (or 444) here.
- The root package `com.zegoggles.smssync`: 17 to 22 of 29, all gains, from the same test class (it drives the event through `FlowCollectHelper` and `App`'s observer).
- `service`: 1176 of 1342 to 1205 of 1373. JaCoCo also counts test helper classes in this package, as it did before this story. 28 of the 31 added lines, 26 of them covered, are helpers of the new
  tests (`CallerThread`, `HeldRun`, the seed workers). Without them the package reads 1179 of 1345 (87.7 %), so the floor (0.85) does not depend on them.

## I6: Rework (Amendment A4; code review B-1)

**Outcome A: the probe is kept.** Third session. No step was repeated and nothing was corrected.

| Step | Result |
|------|--------|
| 1. Before the tool changed | `START` equal to `HEAD`; no commit under the checked paths; the nine files; `clean=yes`; no Gradle daemon running |
| 2. The tool | written again from plan 3.3, blob `4402c7d5315b7225714e4e5be580e4ebb22ca4e4`; `RESULT text end mismatches=0 probe=no`; `clean=yes` |
| 3. The probe | N-5 written by the tool, blob as planned; `mismatches=0 probe=yes`. One run as written: `exit=0`, `refusal=none`, `RESULT run=PROBE cases=3 failed=0 expected=0 matches`. Evidence: `evidence/I6-probe.txt` |
| 4. M-A31 | `exit=1`, `refusal=none`, `RESULT run=M-A31 cases=3 failed=3 expected=3 matches`, `verdict: detected`, `restored … clean=yes`. Evidence: `evidence/mutations/M-A31.txt`. Now `applied=31 restored=31 detected=31` |
| 5. The gate | `exit=0`, `refusal=none`, BUILD SUCCESSFUL in 1 min 30 s; **977 tests**, 0 failures, 0 errors, 2 skipped; floors held. `WorkManagerScheduler` missed 25, `BackupWorker` missed 16, as at I5 |
| 6. Final checks | `mismatches=0 probe=yes`; `clean=yes`; the four production files; `BackupWorkerForegroundTest.kt` and five new files; the two lists that must be empty are empty; four lines with the operation's name; no `@Ignore` in the five new files; 977 `@Test` lines (928 at `START`, +49). Evidence: `evidence/I6-final-checks.txt` |

- **Gradle runs:** 3 (probe, M-A31, gate); 38 in all.
- **Coverage against I5:** only package `service` differs, 1205 of 1373 to 1216 of 1384: the 11 lines of the test helper `SteppedExecutor`, all covered. `activity` 198 and `preferences` 449 as at I5.
- **The APK of record is still that of I5** (the four production blobs are the same). The gate's APK was not copied, and the saved copy has the same SHA-256 as before.
- **How O2 and O3 establish the order.** In O2 the assertion on the line of the reading stands after the claim, so under M-A31 it was not reached; there the failure itself shows the order, because with the states swapped only an entry read as `RUNNING` is cancelled. O3 asserts that the entry still waits when its start is asked for; that the cancel ran before the worker's start follows from the result (`CANCELLED`, no worker created), not from an assertion of its own.

## Plan Obligations and the Reading of the Diff

| Item | Outcome |
|------|---------|
| P-1, P-2 | Met at I1; see "Hand-over" |
| P-3 | The rule stands in `doWork` after the type is known and after the user-started foreground request, directly before `val runAttempt` (`BackupWorker.kt:133-136`). Nothing before it reads a message or connects. Automatic types never reach the foreground request; M-A17 shows that the tests see it if they do. The foreground request and `rethrowIfCancelled` are unchanged |
| P-4 | Only `automaticTypes_doNotRequestForeground` and `automaticTypes_foregroundRefused_runAsToday` ran an automatic type with auto backup off: exactly these two failed before E-10 (I2), and no other existing test failed at the end gate. E-10 adds one line to `setUp`; no assertion changed |
| P-5 | The port's javadoc says "CNTR-MODERNIZATION-004 v5" and "all eleven operations" (`BackupScheduler.java:36`) |
| AC-4, by reading | Met. `REGULAR` and `INCOMING` entries are cancelled only by `cancelWorkById` on the id just read (`WorkManagerScheduler.kt:539`). The operation's only `cancelUniqueWork` names the content trigger (`:522`). S7 and S12 fail when it cancels by name (M-A14) |
| AC-5, by reading | Met. The caller's thread only posts the cancel, asks for the two lists and adds two listeners (`:520-527`). `get()` is called twice, inside `failureOf(entries)` (`:531`) and at `:537`, both in the listener and both on `entries`, the future whose completion started it. The results of the cancels are not read. S12 fails when either is done (M-A29, M-A30) |
| IC-2, by reading | Met. `void cancelWaitingAutomatic()` has no parameter (`BackupScheduler.java:187`); the port imports nothing from `androidx.work` (its two `androidx` imports are annotations). No existing signature changed. `:app:assembleDebug` passes |
| IC-1 | `git grep` shows the call, the declaration, the implementation and one `{@link}` in the javadoc |
| AC-14, bodies | The diff touches no body of `cancelAll()`, `cancelRegular()`, `cancel()`, a `schedule…` method or U-076's registration path. The other changes there are comments (E-6, E-11) |

## The 49 New Tests

Red = failed at `START` for its labelled reason; guard = passed there. All pass after the change.

| Class | Red | Guard |
|-------|-----|-------|
| `AutoBackupOffSwitchTest` (13) | S1 `switchOff_waitingIncoming_inItsDelay_cancelled`, S2 `switchOff_waitingIncoming_afterRetry_cancelled`, S5 `switchOff_runningRegular_finishes`, S7 `switchOff_blockedIncoming_cancelled_theRunningOneFinishes`, S11 `switchOff_stateUnreadable_warnsAndCancelsNothingByState`, S12 `switchOff_stateStillOpen_callerDoesNotWait`, S13 `switchOff_encryptionDegraded_waitingIncoming_cancelled` | S3 `switchOff_regularAndContentTrigger_cancelled`, S4 `switchOff_oneTimeRegularOfAnEarlierBuild_cancelled`, S6 `switchOff_runningIncoming_finishes`, S8 `switchOff_thenOnAgain_oneRegistrationEach`, S9 `switchOff_waitingBroadcastBackup_untouched`, S10 `switchOff_waitingManualSkipRestore_untouched` |
| `AutoBackupOffRunTest` (20) | R1 `autoBackupOff_startingIncoming_endsAtOnce`, R2 `autoBackupOff_startingRegular_endsAtOnce`, R3 `switchedOffDuringFailingIncoming_retries_nextStartEndsAtOnce`, R4 `switchedOffDuringFailingRegular_retries_nextStartEndsAtOnce`, R13 `autoBackupOff_incomingAtHighAttempts_endsAtOnce`, R14 `autoBackupOff_regularAtHighAttempts_endsAtOnce` | R5 `switchedOffDuringIncoming_theRunFinishes`, R6 `switchedOffDuringRegular_theRunFinishes`, R7 `autoBackupOff_startingBroadcastBackup_backsUp`, R8 `autoBackupOff_startingManualBackup_backsUp`, R9 `autoBackupOff_startingRunWithoutTypeTag_backsUp`, R10 `autoBackupOff_startingSkip_setsTheWatermark`, R11 `autoBackupOn_startingIncoming_backsUp`, R12 `autoBackupOn_startingRegular_backsUp`, R15 `autoBackupOn_incomingAtHighAttempts_backsUp`, R16 `autoBackupOn_regularAtHighAttempts_backsUp`, R17 `autoBackupOff_manualAtHighAttempts_backsUp`, R18 `autoBackupOn_manualAtAnyAttempt_backsUp`, R19 `autoBackupOff_broadcastAtHighAttempts_backsUp`, R20 `autoBackupOff_skipAtHighAttempts_setsTheWatermark` |
| `AppSettingsEventTest` (4) | A1 `settingsEvent_autoBackupOff_cancelsOnlyWhatWaits` | A2 `settingsEvent_autoBackupOn_cancelsAllAndSchedulesAgain`, A3 `settingsEvent_autoBackupOn_incomingDelayZero_noContentTrigger`, A4 `settingsEvent_autoBackupOn_regularNever_isLeftToTheScheduler` |
| `RegularRegistrationTest` (9) | none | G1 `boot_whileRegularIsRunning_leavesItRunning`, G2 `regular_nothingRegistered_firstRunHasNoDelay`, G3 `regular_overOneTimeSeed_firstRunHasNoDelay`, G4 `boot_overOneTimeSeed_enqueued_firstRunAfter60s`, G5 `boot_overOneTimeSeed_cancelled_firstRunAfter60s`, G6 `boot_overOneTimeSeed_succeeded_firstRunAfter60s`, G7 `boot_updateStillOpen_callerDoesNotWait`, G8 `fallback_enqueueStillOpen_callerDoesNotWait`, G9 `boot_beforeTheFirstRun_keepsTheEntry_firstRunAfter60s` |
| `AutoBackupOffOrderTest` (3; I6) | none | O1 `startBetweenTheReadingAndTheCancel_isStopped`, O2 `startBeforeTheReading_isLeft_andFinishes`, O3 `cancelBeforeTheStart_theWorkerNeverRuns`. Written after the change and not run at `START`, where they do not compile (they call the new operation); seen failing under M-A31 |

## Deviations and Notes on the Plan

- No deviation from the plan's steps, texts or expected sets.
- Self-test row S31 states 59 and 102 cases for two runs of I2; 58 and 101 are right (see I2).
- Plan I5 step 2 says that `App` is not among JaCoCo's measured classes. That is right for the class `App` itself; its nested classes are measured (`App.java`, 14 of 20 lines). Nothing depends on it.
- Plan 4.8 says of M-A31 that each test fails "after its placement assertions have passed". For O2 one of the two stands after the claim (see I6). No effect on the result.

## Files

| File under `app/src/` | Edit | Why |
|------|------|-----|
| `main/java/com/zegoggles/smssync/App.java` | E-1, E-2 | auto backup off calls the new operation; on: unchanged calls |
| `main/java/com/zegoggles/smssync/scheduler/BackupScheduler.java` | E-3 to E-5, E-11 | the operation in the port; javadoc |
| `main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt` | E-6, E-7 | the operation; an outdated comment on the retry cap |
| `main/java/com/zegoggles/smssync/service/BackupWorker.kt` | E-8 | an automatic run that starts while auto backup is off ends at once |
| `test/java/com/zegoggles/smssync/service/BackupWorkerForegroundTest.kt` | E-10 | set-up line, AC-11 |
| `test/java/com/zegoggles/smssync/service/AutoBackupOffSwitchTest.kt` (new) | N-1, E-9 | 13 tests |
| `test/java/com/zegoggles/smssync/service/AutoBackupOffRunTest.kt` (new) | N-2 | 20 tests |
| `test/java/com/zegoggles/smssync/AppSettingsEventTest.java` (new) | N-3 | 4 tests |
| `test/java/com/zegoggles/smssync/service/RegularRegistrationTest.kt` (new) | N-4 | 9 tests |
| `test/java/com/zegoggles/smssync/service/AutoBackupOffOrderTest.kt` (new, I6) | N-5 | 3 tests: the order of reading, cancel and start |

**Integration path:** the settings event reaches `App.rescheduleJobs()`, which calls `cancelWaitingAutomatic()` (`App.java:384`), declared at `BackupScheduler.java:187` and
implemented at `WorkManagerScheduler.kt:520`. The start rule stands in `BackupWorker.doWork()` (`BackupWorker.kt:134`).

## Contract Adherence

CNTR-MODERNIZATION-004, version 5 (the story's front matter lists no contract; ruling 137 names this one). No deviation.

| Clause | Code |
|--------|------|
| Rule 4b: the content trigger is cancelled by name, each waiting entry by its id | `WorkManagerScheduler.kt:522`, `:539` |
| Rule 4b: a running automatic backup is not stopped | `WorkManagerScheduler.kt:538-539` cancels only `ENQUEUED` and `BLOCKED` |
| Rule 4b: a run that starts while off ends at once with success; other types are not affected | `BackupWorker.kt:133-135` |
| Rule 4b: the switch-off uses `cancelWaitingAutomatic()` | `App.java:384` |
| Rule 1: no scheduler type in the port; eleven operations, version 5 | `BackupScheduler.java:187`, `:36` |

## Runtime Claims

- **Claim:** The switch-off leaves a running `REGULAR` or `INCOMING` entry running, and its worker is not stopped.
  **Class:** concurrency/races
  **Probe design:** S5 to S7 hold a real worker in `RUNNING` on WorkManager 2.9.1's own database and processor. It can fail: with `cancelAll()` S5 did.
  **Probe command + raw output:** `tests I1-red $FOUR`: `the running REGULAR entry … expected: RUNNING, worker stopped: false / but was : CANCELLED, worker stopped: true`; after the change `tests I2-green $FOUR $REG`: `RESULT run=GREEN cases=101 failed=0 expected=0 matches`
- **Claim:** A restart's registration does not stop a running regular backup.
  **Class:** concurrency/races
  **Probe design:** G1 calls `scheduleBootup()` over a held periodic run. It can fail: with `cancelAll()` on the boot path (M-A21) it did. No process ends in it, so it shows the registration, not a real restart.
  **Probe command + raw output:** `inj M-A21`: `the running REGULAR entry / expected: … RUNNING, worker stopped: false / but was : … ENQUEUED, worker stopped: true`; without the fault the green run above and the end gate
- **Claim:** Neither the switch-off nor the registration waits on the caller's thread for a result of WorkManager.
  **Class:** concurrency/races
  **Probe design:** S12, G7 and G8 call from a second thread while the results stay open. They can fail: under M-A27 to M-A30 they did.
  **Probe command + raw output:** `inj M-A29`: `the switch-off while the state is open / expected: returned / but was : still waiting after 10 s`; `inj M-A30`: `the listener while its cancels are open / … still waiting after 10 s`; M-A27 and M-A28 the same for `scheduleBootup()` and its fallback; without the faults the green run above and the end gate
- **Claim:** Whichever of the reading, the cancel and a starting run comes first, the switch-off does what plan section 2.2 says: a start before the reading is left and finishes; a start between the reading and the cancel is stopped; a start behind the cancel never runs its worker.
  **Class:** concurrency/races
  **Probe design:** `AutoBackupOffOrderTest` gives WorkManager a task executor whose tasks the test runs one by one (`Configuration.Builder.setTaskExecutor`; work-testing then keeps the library's own `SerialExecutorImpl`). O1 to O3 place the start at the three points and check the place by the stored state and by the line written at the reading. It can fail: with the states swapped in the operation (M-A31) all three did.
  **Probe command + raw output:** `tests I6-probe $OT`: `RESULT run=PROBE cases=3 failed=0 expected=0 matches`; `inj M-A31`: `the entry that ran before the reading / expected: RUNNING, worker stopped: false / but was : CANCELLED, worker stopped: true`; `the entry whose cancel came first / expected: CANCELLED / but was : RUNNING`; `the entry after its cancel / expected: CANCELLED, worker stopped: true / but was : RUNNING, worker stopped: false`, `RESULT run=M-A31 cases=3 failed=3 expected=3 matches`; the gate I6: `files=101 tests=977 failures=0 errors=0 skipped=2`
  **What it shows about a phone:** the order argument on WorkManager 2.9.1's own queue, database, processor and cancel. **What it does not:** the real main looper (there a cancel can also fall between the state RUNNING and the call of doWork), Android's job scheduler, several threads at once. The worker is a held stand-in; that a real automatic run started with auto backup off does nothing is shown by R1, R2, R13 and R14. That "off" is stored before the event is handled is read, not observed.

## Phase Completion Report
---
story_id: "U-083"
phase: "implementation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-083/implementation-log.md"
story_status: "in-progress"
current_build_phase: "code-review"
files_changed:
  - "app/src/main/java/com/zegoggles/smssync/App.java"
  - "app/src/main/java/com/zegoggles/smssync/scheduler/BackupScheduler.java"
  - "app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt"
  - "app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/BackupWorkerForegroundTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/AutoBackupOffSwitchTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/AutoBackupOffRunTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/AppSettingsEventTest.java"
  - "app/src/test/java/com/zegoggles/smssync/service/RegularRegistrationTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/AutoBackupOffOrderTest.kt"
tests_run: 977
tests_passed: 975
errors: []
---
