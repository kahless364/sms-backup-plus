---
artifact_type: qa-results
story_id: "U-075"
verdict: "PASS"
agent: "QA Analyst"
timestamp: "2026-12-22T23:44:46Z"
ac_total: 12
ac_passed: 12
ac_failed: 0
tests_run: 845
tests_passed: 843
---

# QA Validation: U-075

Verdict: PASS

AC-1 to AC-12 and IC-1 to IC-3 pass. AC-12 passes on steps (iii), (i) and (iv). **Its step (ii), the backup after a
restart, was not reached and is not reported as passed:** the system held the job, so the boot case rests on step (i) and
on AC-3's unit tests. See "AC-12 judged from the emulator record".

Subject: commit `e38da720`, start commit `806b0f99`. `git status --short -- app gradle README.md` was empty before and
after the gate run.

Short paths: `BW`, `RW`, `WF` = `app/src/main/java/com/zegoggles/smssync/service/{BackupWorker,RestoreWorker,WorkerForeground}.kt`;
`BT`, `RT` = `app/src/test/java/com/zegoggles/smssync/service/{BackupWorkerForegroundTest,RestoreWorkerForegroundTest}.kt`.

## Gate Run of Record

| Item | Value |
|------|-------|
| Tasks | `:app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport`, `app/build/test-results` deleted first, `MSYS_NO_PATHCONV` not set |
| Start, end (UTC) | 2026-12-22T23:02:04Z, 23:06:48Z |
| Result | `BUILD SUCCESSFUL in 4m 41s`, `exit=0` |
| Tasks executed | 154 actionable: 6 executed, 148 up-to-date. The tests, the JaCoCo report and the coverage check ran; both compilations and the R8 step were up-to-date (inputs unchanged since the developer's final gate) |
| JUnit | files 91, tests 845, failures 0, errors 0, skipped 2 (as expected) |
| Skipped | One each in `AppTest` and `AuthPreferencesTest`: existing, not this story's |

No dependency-verification failure. No other Gradle command was run. JaCoCo warned that its execution data for
`MainActivity` does not match; the same kind of warning is recorded in earlier stories (for example U-051, U-057) and no
`service` class is affected.

## Counts

`git grep` count rule: 827 at `806b0f99`, 845 at `e38da720`, difference 18. All 18 new cases pass in my run:

- `BackupWorkerForegroundTest` (12): `manual_foregroundRefused_continuesAndBacksUp`, `manual_foregroundAllowed_backsUp_control`,
  `skip_foregroundRefused_sameOutcomeAsAllowed`, `manual_foregroundRefusedThroughFailedFuture_continuesAndBacksUp`,
  `manual_foregroundRefusedThroughPendingFuture_continuesAndBacksUp`, `automaticTypes_doNotRequestForeground`,
  `automaticTypes_foregroundRefused_runAsToday`, `userStartedTypes_requestForegroundOnce`,
  `foreground_otherIllegalState_propagates`, `foreground_typeException_propagates`,
  `foreground_securityException_propagates`, `foreground_cancelled_endsCancelled`
- `BackupWorkerForegroundApi24Test` (1): `manual_atApi24_otherIllegalState_propagatesWithoutLinkageError`
- `RestoreWorkerForegroundTest` (5): `restore_requestsForegroundOnce`, `restore_foregroundRefused_continues`,
  `restore_foreground_otherIllegalState_propagates`, `restore_foreground_typeException_propagates`,
  `restore_foreground_cancelled_endsCancelled`

## Acceptance Criteria Results

| AC | Status | Evidence checked |
|----|--------|------------------|
| AC-1 | PASS | `WF:47-51` returns `false` on the refusal and `BW:125-128` ignores the result, so the run goes on to the `try` at `BW:150`. `BT:225` with `BT:455` asserts Success, one append, and the watermark at the confirmed date. `BT:260` compares a refused Skip with an allowed one (same Result, same watermark). Red on the unchanged workers with the refusal itself (`evidence/I2-red-a1-cases.txt`) |
| AC-2 | PASS | The one log call is `WF:50`: fixed prefix with the site, plus the exception's simple class name. No throwable, no message content. `BT:127` asserts exactly one entry with the prefix, WARN, tag, full text, no throwable, and no ERROR entry under the tag. `BT:465` checks every log entry under every tag for the body, address, account and both folders (called by both AC-1 tests). The starting line is asserted in both. The restore is covered at `RT:78` (once, prefix `RestoreWorker:`, no account name). `git grep assumenosideeffects` over `app` finds nothing |
| AC-3 | PASS | `BW:126` asks only if `!backupType.isBackground()`; `BackupType.java:37-39` makes that MANUAL and SKIP only. `BT:326` (0 requests, starting line, `retry()`) and `BT:346` (refusing updater: `retry()`, no warning) each loop over INCOMING, REGULAR, BROADCAST_INTENT and no type tag. Both red at Start |
| AC-4 | PASS | `BT:369`, for MANUAL and SKIP: one request, first event of the run, before `create()` and the first provider query; id 1, `App.CHANNEL_ID`, type dataSync. The diff hunks (`BW` old 119-123 and 142) do not touch `createBackupForegroundInfo()` (`BW:536`) |
| AC-5 | PASS | `WF:48` rethrows a cancellation first, `WF:49` tests only the refusal, `WF:53` rethrows the rest; `SecurityException` never enters the catch. Tests `BT:399` (a), `BT:404` (b, both type exceptions), `BT:414` (c), `BT:419` (d). SDK level: `@Config(sdk = [35])` at `BT:182` and `RT:42`; the XML shows the type tests ran, not skipped. They construct classes that exist only from API 34, so they could not have passed at the project default of 29 |
| AC-6 | PASS | `RW:148` asks on every run. `RT:62` (once, before `create()`, id 2, channel, dataSync), `RT:78` (refusal: `retry()`, starting line, one warning, no ERROR), `RT:95`, `RT:100`, `RT:110` (AC-5 (a), (b), (d) for the restore) |
| AC-7 | PASS | Reading recorded in plan 2.5 and the log; I checked it again, see "AC-7" below. The stop condition does not occur |
| AC-8 | PASS | `git diff --name-only 806b0f99 e38da720 -- app/src/main` lists exactly the three files; build files, `gradle`, manifest, design and change records: empty. `BW` hunks are inside `doWork()` (`BW:118-176`); the one `RW` hunk is the call and its comment (`RW:144-148`). Tests: two added files only. `git show --stat e38da720` otherwise holds this story's own documents and evidence |
| AC-9 | PASS | My gate: exit 0, 0 failures, skipped 2 = Start. `service` LINE coverage 1079/1239 = 87.1 % against the 0.70 floor (`app/build.gradle:359-363`), up from 1041/1203 = 86.5 %. `WorkerForegroundKt` 9 covered, 0 missed; `ForegroundRefusal` 1, 0. `app/build.gradle` unchanged; no `@Ignore` in the new tests |
| AC-10 | PASS | 827 to 845 by the committed form, difference 18, named above |
| AC-11 | PASS | See "Failure injections" below |
| AC-12 | PASS, step (ii) not reached | `evidence/AC12-emulator.txt` and its four log extracts. (iii) PASS on the repeat, (i) PASS, (iv) PASS, (ii) not reached (neither pass nor fail), (v) and the helper in (vi) not run. The code observed: `BW:126` skips the request for INCOMING, `BW:127` makes it for MANUAL |
| IC-1 | PASS | At `e38da720` the only call of `setForeground(` in `app/src/main` is `WF:45` (the other four hits are comments); `setForegroundOrContinue` has its definition `WF:39` and two calls `BW:127`, `RW:148`. No hunk touches a constructor, factory or notification builder |
| IC-2 | PASS | `WF:47-53` as required (cancellation rethrown as the first act). Recorded for U-074 in the implementation log's block for the story. The story's own Implementation Notes do not carry it yet (finding F-2) |
| IC-3 | PASS | By code reading and unit test, see "Integration Path Verification". Device step (iii) is part of AC-12 |
| P-1 | PASS | SDK 35 and 24 classes ran in my gate |
| P-2 | PASS | As AC-7 |

### AC-12 judged from the emulator record

Judged against the story's AC-12, the rulings SC-1 to SC-9 and plan section 9. I ran the story's `ac12_run.py` and
`dt_secs.py` again on the log extracts; every tool line I could rebuild equals the record's.

| Step | Outcome | What I checked |
|------|---------|----------------|
| (iii) manual, on screen | PASS (repeat) | `AC12-iii-log.txt`, work `2802e36e…`: `Moving WorkSpec … to the foreground` 17:10:20.475, start `type=MANUAL` .482, `backedUp=15`, `Worker result SUCCESS` 17:10:40.524. Notification id 1, channel `sms_backup_plus`, title "Backing up" |
| (i) incoming, off screen | PASS | Below |
| (ii) boot, never opened | NOT REACHED | `AC12-ii-log.txt`: bootup line 17:23:20.468, then no start. Neither pass nor fail |
| (iv) no refusal off screen | PASS | Over (i) only, as the plan requires at least one observed off-screen run. The record also counts no refusal line in the whole log since the boot |
| (v) | Not run | Needs a system setting (SC-3); optional |
| (vi) Android 7.0 | Install and launch clean; helper not run | Needs the owner to enter the app password (SC-2) |

**(i), the step that proves the fix.** All for work `01a1181b…` in `AC12-i-log.txt`:

- Start `type=INCOMING` 17:21:45.525; `watermark advanced for SMS to 1797981067426` 17:21:50.789; `backup complete,
  backedUp=1` .792; `Worker result SUCCESS` .797.
- The watermark is 17:11:07 device time, the second the test SMS was sent. So the message backed up is the test SMS.
- No `Moving WorkSpec` line and no refusal line. The extracts of (iii), made with the same filter, do show the former, so
  its absence means something.
- Off-screen rule met: 641.525 s after Home (at least 58 needed), the launcher on top both times, process state 8, not TOP.
- The start came 10 min 38 s after the SMS, within the story's 15 minutes.
- Per the record: no notification with id 1 and no foreground service at the start.

I found no wrong reading of a tool line. The extracts do not contain the `dumpsys` output, so the notification, service,
process-state, top-activity and job lines rest on the record's own transcription.

**(iii), the two deviations.** They do not weaken the step. Fifteen SMS only make the run longer; the request for the
foreground comes before any message is read (`BW:125-128`). The notification was already there in the reading at the
start, so the second reading only confirms it. Attempt 1 was correctly left "not conclusive": its run line passes, but
the notification list had no record. Why it had none is not established.

**(ii), does the story allow the criterion to pass?** I rely on this sentence of AC-12 (ii): "If it does not start in that
window and `dumpsys jobscheduler` shows the job held for quota or standby (`WITHIN_QUOTA` unsatisfied, as in the
observation's Run 2), (ii) is recorded "not reached: held by the system's job quota (BUG-025)" with that line as evidence.
That is neither a pass nor a failure of this criterion: it is not reported as passed, and the orchestrator states in the QA
record that the boot case rests on (i) and AC-3."

- Its condition is met: no start in the window (waits to 17:39:07, window end 17:38:07), `WITHIN_QUOTA` unsatisfied,
  bucket NEVER.
- The sentence does not say in so many words that AC-12 passes without (ii). That is my reading: the story foresaw this
  outcome, gave it a substitute basis and did not make it a failure. (i), (iii) and (iv) meet their own conditions.
- `CONNECTIVITY` was unsatisfied too, so quota may not be the only cause.
- **Statement the story asks for: the boot case rests on step (i) and on AC-3** (`BT:326`, `BT:346`, REGULAR case).
- To observe it, one cold boot is needed in which the system lets the job run (quota and connectivity satisfied, app never
  opened), ending in SUCCESS without a refusal.

One more supporting line, not mentioned in the record: a REGULAR run at 17:04:23 in attempt 1's log ended SUCCESS without
asking for the foreground. The app was on screen and there was nothing to back up, so it does not replace (ii).

**(vi).** Sufficient as ruled. SC-2 says "not run: needs the owner to enter the app password" is not a failure. Row D25
allows recording why the release build was not run. "Unsigned" alone would be weak, but the record cites the dex evidence,
which I confirmed separately (next sections). The clean install says nothing about the release build itself.

**Deviations and incident.** No bearing on the result:

- The installed copy has SHA-256 `95e01dd8…`, equal to the hand-off and to the APK after my gate.
- The "System UI isn't responding" dialog and the load came before the steps that count. My gate ended 23:06:48Z; attempt
  2 began 23:10:12Z and (i) 23:11:00Z. "Wait" changes no setting.

**Hygiene.** The five files hold no e-mail address, host name, user name or profile path. The fictional sender 5550100
appears, as expected.

### AC-7: a refused manual backup or restore

I read the WorkManager 2.9.1 bytecode again and agree with the plan:

- **Result applied:** `Processor.onExecuted` calls `cleanUpWorkerUnsafe`, which removes the work from the foreground,
  enqueued and run maps. So the work does not stay `RUNNING` because of the refusal.
- **No notification:** in `WorkForegroundUpdater` the refusal comes from `startForeground` (offset 70), before the
  notification is posted (offset 96). It then goes to `setException`.
- **Progress still shown:** `MainViewModel.kt` maps a RUNNING work's progress to a state, and
  `StatusPreference.java:234` suppresses only background types.
- **System stop ignored:** `Processor.stopWork` returns early for work in the foreground map ("Ignored stopWork").

Tests cover that the run continues and returns its Result (`BT:225`, `BT:260`, `BT:287`, `BT:303`, `RT:78`), including
the pending-future form production uses. **Unverified:** a refused run inside a real WorkManager on a device (step (v)
is ruled not run, SC-3), and what the system does with the process if it stops the job meanwhile (BUG-029 Not verified 5).

## Failure Injections (AC-11, judged by reading)

12 entries, 12 `restored` lines, each with matching hash, diff hash and porcelain. I compared each `-cases.txt` with the
plan's table 4.8 and the messages with the test code.

| Id | Observed failing set | Equals plan |
|----|----------------------|-------------|
| M-F1a | F1, F3, F4, F5 (the refusal escapes) | yes |
| M-F1b | R2 | yes |
| M-F2 | F9, F10, F12, F13, R3, R4, R5 | yes |
| M-F3 | F10, R4 | yes |
| M-F4 | F6, F7 | yes |
| M-F5 | F1, F3, F4, F5, F8 to F13 | yes |
| M-F6 | F1, F3, F4, F5, R2 | yes |
| M-F7 | R1 to R5 | yes |
| M-L11 | B10, B12, B13 of 67 cases | yes, and equal to U-070's recorded set |
| M-L20 | B17, B23 | yes, and equal to U-070's |
| M-L22 | S3 | yes, and equal to U-070's |
| M-X1 (informational) | none | allowed outcome |

11 counted, all detected. Every new test except the control F2 fails under at least one injection. The committed blobs
(`3f2f0c76`, `9be01b15`, `0782f85f`) equal the restored ones, so no injection is in the commit.

M-X1 shows that the unit tests do **not** prove the `SDK_INT` guard: removing it goes unnoticed. That protection rests on
the code and the dex check below.

## Release-Build Check (plan I6, row D25)

I extracted the dex files of my gate's APKs again and listed references with `dexdump`.

- **Debug** (23 dex files): the refusal's type is named only by `ForegroundRefusal` and the library's
  `SystemForegroundService$Api31Impl`.
- **Release** (1 dex file), three classes name it:
  - `h3.g`, mapped as `ForegroundRefusal$$ExternalSyntheticApiModelOutline0`: the single `instance-of`;
  - the library's `SystemForegroundService$e`;
  - a stub R8 defines under the framework class's own name; its static initialiser throws `NoClassDefFoundError`.
- **Chain:** only the holder `h3.h` calls `h3.g`, and only `h3.r` (`WorkerForegroundKt`) uses the holder.
- **Caller:** `h3.r` does not name the type, also not in its catch table (`IllegalStateException` only). It tests
  `CancellationException`, then `SDK_INT < 31` and branches away before it touches the holder.

**Row D25's expected value** (`holder-lines=1`) was simply written for a build without outlining. R8 moved the check one
class further from the caller, which is stricter than planned.

**The protection holds in the release build:** code that loads on API 24 to 30 has no reference to the API 31 class.
This is a reading of the bytecode; no run on a real Android below 12 was made (device step (vi)).

The debug APK's `sha256` is still the hand-off's `95e01dd8…`, so my gate did not change the file the device check uses.

## Integration Path Verification

| Component | Entry Point | Call Path | Verified |
|-----------|-------------|-----------|----------|
| `setForegroundOrContinue` (backup) | Backup or Skip on screen | `WorkManagerScheduler.scheduleManual` (`:341`, MANUAL and SKIP only, tag `:353`) to WorkManager to `BW:118` to `BW:127` to `WF:39` | yes (code, `BT:369`) |
| `setForegroundOrContinue` (restore) | Restore on screen | `scheduleRestore` (`:380`, request `:385`) to WorkManager to `RW:143` to `RW:148` to `WF:39` | yes (code, `RT:62`) |
| Automatic runs, no request | SMS, schedule, boot, broadcast | `scheduleIncoming`, `scheduleRegular`, `scheduleBootup`, `scheduleImmediate` tag INCOMING `:149`, REGULAR `:189` and `:277`, BROADCAST_INTENT `:312`; `BW:520` resolves them; `BW:126` skips the request | yes (code, `BT:326`) |
| `ForegroundRefusal` | `WF:49` | Only behind the `SDK_INT` test | yes (code, dex) |

## Behavioral Contract Verification

| Contract | Clause | Implementation | Match |
|----------|--------|----------------|-------|
| CNTR-MODERNIZATION-004 | Manual foreground and notification semantics kept | `BW:126-128`, `BW:536`; `BT:369` | yes |
| CNTR-MODERNIZATION-004 | Scheduling unchanged | No diff in `WorkManagerScheduler.kt`; `WorkManagerSchedulerTest` 25 of 25 pass | yes |
| Worker results | `MailException` to retry, broad catch to failure, 300 s cap | `BW:130-142`, `BW:168-175`, `RW:150-158`, `RW:194-201`; no hunk there | yes |
| Log lines read by device checks | Starting lines unchanged | `BW:148`, `RW:163`; asserted in `BT:225`, `BT:260`, `BT:326`, `RT:78` | yes |

## Requirement Scope Coverage

The story lists no `requirements`; its source is BUG-029, option (c).

| Requirement | Scope item | Covered | Evidence |
|-------------|------------|---------|----------|
| BUG-029, ruling 60 | Automatic types do not ask; user-started ones do; only the refusal is absorbed | yes in code and unit tests; success off screen observed on Android 16 (AC-12 (i)) | `BW:125-128`, `RW:148`, `WF:39-55` |
| REQ-MODERNIZATION-013 AC-8 | A documented decision on foreground promotion | yes | Plan 2.1; `BW:119-128` |
| REQ-MODERNIZATION-005 | Scheduling behaviour preserved | yes | AC-8 |
| REQ-MODERNIZATION-015 AC-13 | Count rule | yes | 827 to 845 |
| DES-MODERNIZATION-005 | Foreground only where a notification is required | yes | `BW:126` |

Scope basis: the requirement and design rows were judged from the passages quoted in the story and plan 8.1, not from a
fresh full reading of those documents.

### Capabilities inventory

| Capability | Status in log | Result |
|------------|---------------|--------|
| Foreground request, user-started backup | RETAINED | PASS, `BW:125-128` |
| Foreground request, automatic backup | INTENTIONALLY REMOVED | Justified by AC-3 and ruling 60 |
| Foreground request, restore | RETAINED | PASS, `RW:148` |
| Type inference | RETAINED, moved | PASS, `BW:125`, function `BW:520` |
| Backoff cap, starting line, `try`, catches | RETAINED | PASS, `BW:130-175` |
| Notification builders | RETAINED | PASS, `BW:536`; no hunk in either |

### Runtime claims

| Claim | State |
|-------|-------|
| An automatic backup started off screen succeeds on Android 16 | Verified for INCOMING on the emulator, AC-12 (i). Design: Home pressed, one SMS, start 641 s later; raw lines in `evidence/AC12-i-log.txt` |
| The boot backup (REGULAR) succeeds off screen | **UNVERIFIED** on a device: held by the system, AC-12 (ii). Supported by AC-3's tests and by (i), the same code path |
| A refused manual backup or restore continues on a device | **UNVERIFIED** on a device: step (v) not run (SC-3). Supported by unit tests |
| The refusal class is never loaded below API 31 on a real device | **UNVERIFIED** on a device; supported by the dex reading above |

## Test Results

845 run, 843 passed, 2 skipped, 0 failed.

## Regression Results

- `git diff --name-status 806b0f99 e38da720 -- app/src/test`: the two additions only.
- `app/build.gradle`, `gradle/` and the manifest are unchanged.
- U-070's tests pass in my run: `LateVisibleSmsBackupTest` 26, `LateVisibleSmsSkipResetRestoreTest` 11,
  `LateVisibleSmsRegressionTest` 3, `BackupQueryBuilderWindowTest` 3, `SmsBackupWindowTest` 6, `SmsBackupRecordSizeTest` 1,
  and the six follow-up tests in `LateVisibleSmsOverlapAndGuardsTest`.
- U-067's `BackupWorkerLoopCancellationTest`: 2 of 2 pass.

## Findings

No blocker, no major finding.

| Id | Severity | Finding |
|----|----------|---------|
| F-1 | Info | Step (ii) of AC-12 was not reached. Worth a look when a later story's device check has a boot backup that is allowed to run |
| F-2 | Low | The story's Implementation Notes still begin "None yet"; the start commit, P-1 to P-3, the U-074 line (IC-2) and the stale comments are only in the implementation log. The orchestrator copies them at close-out |
| F-3 | Info | No unit test detects removal of the `SDK_INT` guard (M-X1). A later edit there needs the dex check again, or a run below API 31 |
| F-4 | Info | Rows D16 (b) and D25 are wrong expected values in the plan, not defects: 9 and 1 lines with 0 missed; the outlined holder |

BUG-024 to BUG-027, BUG-030, BUG-031 and the stale comment at `BackupWorkerIntegrationTest.kt:40` were not held against
this story.

## Phase Completion Report
---
story_id: "U-075"
phase: "validation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-024/U-075/qa-results.md"
story_status: "review"
current_build_phase: "null"
ac_passed: 12
ac_total: 12
errors: []
notes: "AC-12 passes on (iii), (i), (iv); (ii) not reached (held by the system), not reported as passed: the boot case rests on (i) and AC-3."
---
