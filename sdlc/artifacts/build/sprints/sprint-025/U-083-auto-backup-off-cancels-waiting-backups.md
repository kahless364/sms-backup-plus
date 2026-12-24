---
type: story
status: done
sprint: '025'
artifact_type: user-story
priority: medium
complexity: medium
parallel_eligible: true
iteration: 1
requirements: []
design_docs: []
integration_contracts: []
dependencies:
  - U-074
  - U-076
  - U-077
  - U-078
  - U-081
change_records: []
related_items:
  - BUG-023
  - BUG-025
  - BUG-032
  - U-069
  - U-073
  - U-075
  - U-082
  - U-084
  - REQ-MODERNIZATION-005
  - REQ-MODERNIZATION-015
  - CR-016
  - CR-017
  - DES-MODERNIZATION-005
  - CNTR-MODERNIZATION-004
  - CNTR-MODERNIZATION-005
platforms: []
tags:
  - workmanager
  - scheduler
  - auto-backup
  - cancellation
  - incoming-backup
  - regular-backup
  - settings
  - device-check
gate_additions: []
id: U-083
title: Switching auto backup off cancels the automatic backups that are waiting and lets one that is running finish
pipeline: ''
domain: modernization
requirement_source: improvement:po-d-auto-backup-off-cancels-waiting-backups
updated_at: '2026-12-24T00:28:40.067Z'
resolution: done
updated_date: 2026-12-24
---

# U-083: Switching Auto Backup Off Cancels the Automatic Backups That Are Waiting and Lets One That Is Running Finish

## Story
As the owner of this private, unpublished SMS Backup+ build (its only user),
I want switching auto backup off to cancel the automatic backups that are waiting, while one that is already running finishes,
So that no automatic backup starts after I have switched them off, and none is cut off in the middle.

Source: the product owner's decision PO-D of 2026-12-22 (decision appendix, Record 26): "Cancel it (Recommended)", recorded as "Switching auto backup off also cancels automatic backups that are waiting; a backup that is already running finishes." Placement and the contract change: ruling 82. The question came from BUG-023, PO-1. The decision is binding and is not re-decided here.

**What happens today, and what has to change.** Switching the setting off runs `App.rescheduleJobs()`, which calls `scheduler.cancelAll()` and schedules nothing (`App.java:290`, `:373-385`). `cancelAll()` cancels `REGULAR` and `CONTENT_TRIGGER` (`scheduler/WorkManagerScheduler.kt:403-407`). Against the decision that is wrong in both directions:

| Work | Decision | Today |
|------|----------|-------|
| `INCOMING`, waiting | cancelled | **left**; it runs up to an hour later |
| `INCOMING`, running | finishes | finishes |
| `REGULAR`, waiting | cancelled | cancelled |
| `REGULAR`, running | finishes | **stopped**, because `cancelUniqueWork` also stops running work |

**The tension, exactly.** WorkManager has no call that means "cancel only if waiting". `cancelUniqueWork` and `cancelWorkById` both set every unfinished entry to `CANCELLED` and then stop its worker (read, L1). So the state has to be read first, and only entries that are waiting are cancelled. A running backup that is left alone is then not finished with: a regular backup returns to waiting when its run ends (L2), and so does any backup that asks for a retry or is stopped by the system. Without a second rule it would start again with auto backup off. Therefore two rules are needed:

1. **At the switch:** cancel what waits, leave what runs.
2. **At the start of an automatic run:** if auto backup is off, do nothing.

**Out of scope** (none is an acceptance criterion):
- Any change to a backup started by another app's broadcast (`BROADCAST_INTENT`). It is not an automatic backup for this story (ruling 119): it is neither cancelled by the switch nor refused at its start. AC-6 and AC-10 test that.
- Manual backup, Skip and restore.
- Disconnecting the account, which switches auto backup off without the settings event ("Observations outside this story").
- What other settings changes do while auto backup is on: `cancelAll()` and re-registration stay as they are, including that a settings change then stops a running regular backup.
- The schedule "Never" (story U-076, contract Rule 4a), the trigger period (BUG-025), the encryption-degraded gate at run time (BUG-032, item 3).
- Any text in the app or the README, and any contract or design edit.

## Acceptance Criteria

**Terms.** `<start>` is the commit this story starts from; `<end>` is its last commit. Line references are at commit `b39a3970`; stories U-076, U-077 and U-081 change three of these files before `<start>`, so every place is located by its text.

- **Automatic backup** = a `BackupWorker` run enqueued under the unique name `INCOMING` or `REGULAR`. `CONTENT_TRIGGER` is the observer that enqueues `INCOMING`; it is not a backup, and it is cancelled in every state, as today. A run started by another app's broadcast (`BROADCAST_INTENT`) is **not** an automatic backup here: the "3rd party integration" setting allows it with auto backup off, and the owner's words were about backups the app schedules itself.
- **Waiting** = `WorkInfo.State` is `ENQUEUED` or `BLOCKED`. That includes work in its initial delay, work held by its network constraint, a regular backup between two periods, and work that waits after a retry or after a stop by the system. **Running** = `RUNNING`.
- **The switch-off** = `App` handles `SyncEvent.AutoBackupSettingsChanged` while `preferences.isAutoBackupEnabled()` is false.
- **Ends at once** = the run returns `Result.Success` and the app writes exactly one line for it with tag `SMSBackup+`, at `Log.INFO`, beginning `BackupWorker: skipped, auto backup is off`. There is no `starting backup` line, no message provider is read, no transport call is made and nothing is uploaded. WorkManager writes its own line for the finished work, with the result SUCCESS.
- **The operation** = the new scheduler operation of AC-1 to AC-3 (working name `cancelWaitingAutomatic()`).
- **Harness** = the set-up of `WorkManagerSchedulerTest.kt:42-81`. A running entry is held by a test-local plain `Worker` that waits on a latch and is enqueued directly under the unique name; the operation decides by name and state, not by class (obligation P-1).

**Red** = the test fails at `<start>` for the reason given. A test of the operation that does not exist yet is run at `<start>` against today's path, `cancelAll()`; the plan says how. **Guard** = the test passes at `<start>` and must still pass at `<end>`.

### A. At the switch

- [ ] AC-1 (a waiting incoming backup is cancelled; **red**: `cancelAll()` does not name `INCOMING`): Given `INCOMING` waiting (a) in its initial delay, enqueued by `scheduler.scheduleIncoming()`, and (b) after a run that asked for a retry, when the operation runs, then the entry with that id is `CANCELLED` and no unfinished entry is left under `INCOMING`.
- [ ] AC-2 (a waiting regular backup and the content trigger are cancelled; **guard**): Given `scheduleRegular()` and `scheduleContentTrigger()` called, when the operation runs, then no unfinished entry is left under `REGULAR` or `CONTENT_TRIGGER`. A one-time entry that an earlier build left waiting under `REGULAR` is cancelled too. With nothing enqueued under any name, the operation does nothing and does not throw.
- [ ] AC-3 (a running backup finishes; `REGULAR` **red**: `cancelAll()` stops it; `INCOMING` **guard**): Given an entry under `REGULAR`, and in a second test under `INCOMING`, whose worker is running, when the operation runs, then the entry is still `RUNNING` and its worker's `isStopped` is false. When the latch is released, the worker returns its own result: the `INCOMING` entry ends `SUCCEEDED`, and the `REGULAR` entry is not `CANCELLED`.
- [ ] AC-4 (decided per entry, by id): The operation cancels each waiting entry with `cancelWorkById` on the id it has read, never with `cancelUniqueWork` on `REGULAR` or `INCOMING`. Given auto backup is switched off and on again at once (the operation, then `cancelAll()`, `scheduleRegular()`, `scheduleContentTrigger()`), then exactly one unfinished entry exists under `REGULAR` and one under `CONTENT_TRIGGER`, so a late cancellation cannot hit the new registration. Checked by reading the diff, and by a test that is a **guard**: the harness runs every WorkManager task at once, so the test cannot show the order of a phone.
- [ ] AC-5 (nothing blocks the caller): The operation never calls `get()` on a future that is not complete, because it is called on the main thread. Checked by reading the diff.
- [ ] AC-6 (other work is untouched; **guard**): Given a waiting entry under `BROADCAST_INTENT`, when the operation runs, then the entry keeps its id and its state. Test `switchOff_waitingBroadcastBackup_untouched`. The same holds for waiting entries under `MANUAL`, `SKIP` and `RESTORE`, in a second test.
- [ ] AC-7 (the operation is used for the switch-off, and only for it):
  - (a) **Red.** Given auto backup off, when `App` handles the event, then the scheduler receives the operation once, and neither `cancelAll()` nor any `schedule…` call.
  - (b) **Guard.** Given auto backup on, when `App` handles the event, then the scheduler receives `cancelAll()`, `scheduleRegular()` and, with an incoming delay above 0, `scheduleContentTrigger()`, in that order, and not the operation. A waiting `INCOMING` therefore survives a change of any other setting, as today.

### B. At the start of an automatic run

- [ ] AC-8 (no automatic backup starts while auto backup is off; **red**: today the run backs up): Given auto backup off, one SMS not yet backed up and a recording transport, when `BackupWorker.doWork()` runs with the tag `INCOMING`, and in a second case `REGULAR`, then it ends at once, as defined under Terms, and leaves the watermark, the look-back record and its marker unchanged. A manual backup afterwards uploads the SMS once, so nothing is lost.
- [ ] AC-9 (the rule holds after a run that was left alone; **red**): Given a run with the tag `INCOMING`, and in a second case `REGULAR`, that started with auto backup on and ends in a `MailException` after the setting was switched off, then that run still returns `Result.Retry`, and the next start of the same type, at attempt 1, behaves as in AC-8. The run in progress is not cut short: the setting is read once, at the start.
- [ ] AC-10 (only `INCOMING` and `REGULAR` are subject to the rule; **guard**): Given auto backup off, when `doWork()` runs with the tag `BROADCAST_INTENT`, then the SMS is uploaded and no `skipped` line is written. Test `autoBackupOff_startingBroadcastBackup_backsUp`. The same holds for the tag `MANUAL` and for no type tag; with `SKIP`, the watermark is set. Given auto backup on, `INCOMING` and `REGULAR` upload the SMS.

### C. Tests and proof

- [ ] AC-11 (existing tests): Every existing test passes unedited except `BackupWorkerForegroundTest`. Its tests `automaticTypes_doNotRequestForeground` (`:326`) and `automaticTypes_foregroundRefused_runAsToday` (`:346`) run `INCOMING` and `REGULAR` with default preferences, and auto backup is off by default (`preferences/Defaults.java:11`), so AC-8 would end those runs early. Only its `setUp` changes: it switches auto backup on. No assertion changes. If another existing test fails for the same reason, stop and report before editing it. The tests of stories U-069 and U-076, `boot_autoBackupOff_cancelsAll` among them, pass unedited.
- [ ] AC-12 (failing first): The new tests are written and run before the production edit. Each result agrees with its label, and each red test fails for the reason given, not on a fixture error. The output is kept in the story's evidence folder.
- [ ] AC-13 (each new test detects something): Each injection below is applied alone by the protocol of story U-070's plan, section I8 (hash first, a write-ahead `APPLYING` line with the expected failing set, one edit, one targeted run, restore from the saved copy, hash and porcelain checked, a `restored` line), and recorded in `mutation-log.md`. No injection is present at a gate, a review or a commit. Met when every injection is detected and every new test fails under at least one. The guard test of AC-4 is the one exception, for the reason given there.

  | Id | Injection (one change) | Must fail at least |
  |----|------------------------|--------------------|
  | M-A1 | the operation leaves out `INCOMING` | AC-1 |
  | M-A2 | the operation leaves out `REGULAR` | AC-2 |
  | M-A3 | the operation leaves out `CONTENT_TRIGGER` | AC-2 |
  | M-A4 | the operation cancels running entries too | AC-3 (both) |
  | M-A5 | the operation also cancels `BROADCAST_INTENT`, `MANUAL`, `SKIP` and `RESTORE` | AC-6 |
  | M-A6 | `App` calls `cancelAll()` when auto backup is off | AC-7 (a) |
  | M-A7 | `App` calls the operation instead of `cancelAll()` when auto backup is on | AC-7 (b) |
  | M-A8 | remove the rule at the start of `doWork` | AC-8, AC-9 |
  | M-A9 | the rule covers `INCOMING` only | the `REGULAR` cases of AC-8, AC-9 |
  | M-A10 | the rule covers every type | AC-10 |
  | M-A11 | the rule returns `Result.retry()` | AC-8 |
  | M-A12 | the rule ignores the setting and always skips `INCOMING` and `REGULAR` | AC-10 (auto backup on) |

### D. Scope, gates and device

- [ ] AC-14 (smallest change): `git diff --name-only <start> <end> -- app/src/main` lists exactly `App.java`, `scheduler/BackupScheduler.java`, `scheduler/WorkManagerScheduler.kt` and `service/BackupWorker.kt`, each under `app/src/main/java/com/zegoggles/smssync/`. The bodies of `cancelAll()`, `cancelRegular()`, `cancel()`, every `schedule…` method and story U-076's private registration path do not change. `git diff --name-only <start> <end> -- build.gradle app/build.gradle k9mail-vendored settings.gradle gradle sdlc/artifacts/design sdlc/artifacts/requirements` prints nothing.
- [ ] AC-15 (test counts, REQ-MODERNIZATION-015 AC-13 as amended by CR-016): `git grep -h "@Test" <commit> -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"` is recorded at `<start>` with that commit's id and at the end with the story's last commit. The difference equals this story's new tests, each listed by name; tests from other changes are listed separately and not counted. No fixed count is stated here.
- [ ] AC-16 (gate): `./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport` exits 0 at `<start>` and at the end, with 0 failed tests and no more skipped tests than at `<start>`. No coverage floor is lowered and no test is `@Ignore`d.
- [ ] AC-17 (device, orchestrator only): On the emulator `Pixel_9_Pro`, by the steps under "Device check", an incoming backup that is waiting when auto backup is switched off is `CANCELLED` in WorkManager's database, no unfinished entry is left under `INCOMING`, `REGULAR` or `CONTENT_TRIGGER`, and after switching on again `REGULAR` and `CONTENT_TRIGGER` are registered. An outcome that was not observed is "not run: <reason>", never a pass. That a *running* backup finishes is not checked on the device; AC-3 carries it.

### Integration Criteria

- [ ] IC-1 (the new operation is reachable): The operation is declared in `BackupScheduler`, implemented in `WorkManagerScheduler`, and called from `App.rescheduleJobs()`, which the switch reaches by `MainSettings` (`addPreferenceListener(ENABLE_AUTO_BACKUP.key)`, `:71`) → `SyncEvent.AutoBackupSettingsChanged` → `FlowCollectHelper.collectAutoBackupSettings` → `App`. `git grep -n "<operation name>" <end> -- app/src/main` shows exactly the declaration, the implementation and that one call, besides comments.
- [ ] IC-2 (the port stays free of Android types): The operation takes no parameter and names no `androidx.work` type (contract Rule 1). No existing signature changes, so no caller and no mock needs an update. Checked by `:app:assembleDebug` and AC-11.
- [ ] IC-3 (the contract says what the code does): When the story closes, the approved text of CNTR-MODERNIZATION-004 holds the sentences listed under "Integration Contract References". Checked by reading. See start condition 3.

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `app/src/main/java/com/zegoggles/smssync/App.java` (`rescheduleJobs()`, `:373-385`) | `cancelAll()` on every settings event, then schedules if auto backup is on | Off: the new operation. On: unchanged |
| `app/src/main/java/com/zegoggles/smssync/scheduler/BackupScheduler.java` (cancellation operations, `:145-165`) | `cancelAll`, `cancelRegular`, `cancel` | One new operation with its javadoc |
| `app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt` (`:398-432`) | Cancels by unique name | The operation: `CONTENT_TRIGGER` by name; `REGULAR` and `INCOMING` by state and id, through a listener on `getWorkInfosForUniqueWork` |
| `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` (`doWork`, after `inferBackupType()`, `:125`) | Does not read the setting | The rule of AC-8 |
| `app/src/test/java/com/zegoggles/smssync/service/AutoBackupOffTest.kt`, one test class for `App` in package `com.zegoggles.smssync` (new, working names) | - | AC-1 to AC-10 |
| `app/src/test/java/com/zegoggles/smssync/service/BackupWorkerForegroundTest.kt` (`setUp`, `:205`) | Auto backup at its default, off | Switched on (AC-11) |

Read, not changed: `MainSettings.java`, `SMSBackupPreferenceFragment.java`, `FlowCollectHelper.kt`, `BackupBroadcastReceiver.java`, `BootReceiver.java`, `PackageReplacedReceiver.java`, `BackupTriggerWorker.kt`, `MainViewModel.kt`.

## Existing Behavior to Preserve

- With auto backup on, a settings change or an app update cancels and re-registers `REGULAR` and `CONTENT_TRIGGER` and leaves a waiting `INCOMING` alone (BUG-023, Suggested Approach: the cancel of `INCOMING` must not go into `cancelAll()`, because every settings change calls it).
- Everything story U-076 delivers: the periodic registration, the repair, "Never".
- `scheduleBootup()` with auto backup off calls `cancelAll()` (contract Rule 4).
- Manual backup, Skip, restore and the third-party broadcast work with auto backup off. The broadcast's only gate is "3rd party integration" (`receiver/BackupBroadcastReceiver.java:51`; frozen by CNTR-MODERNIZATION-005).
- Cancelling a manual backup or a restore with the sync button still stops the running work.
- The cancellation behaviour of story U-074, the foreground handling of story U-075 and the retry rule of story U-081.
- No message is lost: a cancelled or skipped backup leaves the watermark where it was.

## Verification Steps

Run Gradle in a shell without `MSYS_NO_PATHCONV`.

1. **Start conditions** (Technical Context). Record `<start>` and the count (AC-15). Run the gate (AC-16).
2. **Failing first (AC-12).** Write the tests; run them on the unchanged code; compare each result with its label.
3. **Fix** the scheduler and the port, then `App`, then the worker. Run the new classes; all pass (AC-1 to AC-10).
4. **Regression (AC-11).** Record that the two named tests of `BackupWorkerForegroundTest` fail without the new line in `setUp` and pass with it. Run the scheduler, boot and trigger tests.
5. **Injections (AC-13)**, one at a time. Read `mutation-log.md`.
6. **End.** Gate (AC-16), then the commands of AC-14, AC-15 and IC-1. Commands that name `<end>` run on the committed state; before the commit the working-tree form is used and stated as such.
7. **Read** the diff for AC-4, AC-5 and IC-2, and the contract for IC-3.
8. **Device check (AC-17), orchestrator only,** after the reviews.

### Device check
Only the AVD `Pixel_9_Pro`; `Pixel_10_Pro` is never started or touched. Only the app's own state changes, and its two settings are put back. No system setting, permission or standby-bucket change; no uninstall, no data cleared; only the owner enters a password. Not while Gradle runs. No screenshot or UI dump goes into the repository. WorkManager's database is read as story U-076's plan describes (section 9, procedure DB, with its tool `workdb_rows.py`: two copies that agree, sizes checked, copies deleted after the read); the tool also prints the `INCOMING` entries.

1. Precondition: auto backup on, an account configured. Note the incoming schedule. Database: `content-trigger-nonterminal=1`.
2. In the app, set the incoming schedule to one hour, so that the backup waits long enough to be observed.
3. Send one test SMS to the emulator. The content trigger fires at most once per fifteen minutes: wait up to three times 450 s for the line `WorkManagerScheduler.scheduleIncoming: enqueued INCOMING`. If it does not come, the step is "not run: no trigger".
4. Database: `incoming-nonterminal=1`. Note the entry's id.
5. In the app, switch auto backup off. Database: `incoming-nonterminal=0`, `regular-nonterminal=0`, `content-trigger-nonterminal=0`, **and** the entry with the noted id is listed as `CANCELLED`. That entry is the positive control here, because U-076's own control (a live content trigger) cannot hold while auto backup is off. If the entry is missing, the reading is not trusted.
6. In the app, switch auto backup on and put the incoming schedule back. Database: one live periodic `REGULAR` entry and `content-trigger-nonterminal=1`.

## Platform Work Breakdown

| Platform | Scope | Agent |
|----------|-------|-------|
| Android (Kotlin and Java, WorkManager, Robolectric) | The operation, `App`, the rule in the worker, the tests, the injections, the gates | Developer |
| Contract text | The sentences listed below, in the version-5 change record | Orchestrator, Artifact Librarian |
| Device check | AC-17 | Orchestrator (never a subagent) |

## Technical Context

### Which work is automatic
The unique names in use (`WorkManagerScheduler.kt`; contract, "Unique work names and policies"):

| Name | Started by | Can wait? | This story |
|------|------------|-----------|------------|
| `INCOMING` | the content trigger, after a new message | up to one hour, longer without a network | waiting: cancelled; running: finishes |
| `REGULAR` | the schedule (periodic) | between periods | waiting: cancelled; running: finishes |
| `CONTENT_TRIGGER` | registered by the app | always | cancelled, as today |
| `BROADCAST_INTENT` | another app, if "3rd party integration" is on | only after a failed or stopped run; no delay, no network constraint (`:309-316`) | not touched |
| `MANUAL`, `SKIP`, `RESTORE` | the user, on the screen | only after a failed or stopped run | not touched |

`BROADCAST_INTENT` is left out because it has its own setting, works with auto backup off by design, and each run is asked for by an app the owner has allowed. The code does group it with the automatic types in one place (`BackupType.isBackground()`; `BackupWorker.kt:122`), but that place decides only about the notification. Ruled by ruling 119.

### The paths by which auto backup goes off
- **The switch in the settings:** the event reaches `App`, and both rules apply.
- **Disconnecting the account:** `MainSettings.onAccountRemoved()` calls `setChecked(false)` (`:83`). In `androidx.preference` 1.1.0 that stores the value but does not call the change listener (read: `TwoStatePreference.setChecked` has no `callChangeListener` call; `onClick` has). So no event is sent, and `REGULAR`, `INCOMING` and `CONTENT_TRIGGER` stay registered. AC-8 stops every backup that starts afterwards; `scheduleIncoming()` already declines (`:139`). The registrations stay until the next settings event. A bug of its own: see "Observations outside this story".
- **The process dies between storing the setting and handling the event:** AC-8 covers it.
- **Story U-076's narrow race** (its plan, risk R4 and section 10 item 12): a repair can register `REGULAR` just after a switch-off, and no boot removes it, because `App` disables `BootReceiver` when auto backup is off (`App.java:358-361`). AC-8 makes such a registration harmless.

### Library facts (WorkManager 2.9.1)

| # | Fact | How known |
|---|------|-----------|
| L1 | `cancelUniqueWork` and `cancelWorkById` run `CancelWorkRunnable`, which sets every entry that is not `SUCCEEDED` or `FAILED` to `CANCELLED` and then calls `Processor.stopAndCancelWork`. Neither looks at whether the entry is running | read for this story in the bytecode of the cached AAR; the same calls are in the 2.12.0 sources |
| L2 | At the end of a run of periodic work, `resetPeriodicAndResolve` sets the state to `ENQUEUED` and the attempt count to 0 | read, the same way |
| L3 | `getWorkInfosForUniqueWork` answers through a future that is completed on WorkManager's one serial task executor. The start of a run and every cancel go through that executor too | read, the same way |
| L4 | A listener on that future runs without blocking the caller | read by U-076's plan (L11) |
| L5 | In the test harness the task executor is synchronous and the worker executor is a separate thread, so a plain `Worker` that waits on a latch should hold `RUNNING` while the test goes on | derived from U-076's plan (L8 to L13); not run |

**What remains of the race.** Between the reading of the state and the cancel, a waiting backup can start. It is then stopped although it had just begun. By L3 only a start that is already in the executor's queue can fall in between. It ends as a cancelled run (story U-074), nothing confirmed is lost, and it cannot start again. This is accepted; the public API offers no atomic form.

### Start conditions (each with a stop rule)
1. **Stories U-076, U-077, U-078 and U-081 are done and committed.** U-076 rewrites `scheduleRegular()` and `scheduleBootup()`, and `cancelAll()` keeps its text (its plan, 3.5). U-077 edits `App.java` near `setBroadcastReceiversEnabled`, not `rescheduleJobs()`. U-081 removes the check that stands below the place where AC-8's rule goes. If one of them is not closed, stop and report.
2. **The state after them is as their plans say:** `App.rescheduleJobs()` still begins with `scheduler.cancelAll()`; `cancelAll()` still consists of `cancelRegular()` and the cancel of `CONTENT_TRIGGER`; `BackupWorker.doWork()` still begins with `inferBackupType()`. If not, stop for a re-anchoring amendment.
3. **The contract's version-5 text is approved** (ruling 82). If it is not approved, the build does not start: stop and report (ruling 119).
4. **WorkManager is still 2.9.1** (`app/build.gradle:155`). If not, the library facts are read again first.
5. **Committed between stories, and the gate is green at `<start>`.** If not, stop and report.

### Plan obligations
- **P-1.** Show by a throw-away probe at `<start>` that a latch-holding plain `Worker` is `RUNNING` in the harness and that `cancelAll()` stops it. If it cannot be held, AC-3 is not testable this way: stop and report. AC-3 is not reduced to a reading without a ruling.
- **P-2.** Show how `App`'s handler is reached in a unit test: the injected fields are package-private (`App.java:120`, `:141`), the handler runs on the main dispatcher. If the event cannot be driven, raise a scope concern before adding a seam to `App`.
- **P-3.** Decide where in `doWork` the rule stands. It must come before any provider or network access and must not ask for the foreground. `rethrowIfCancelled` and the user-started foreground request are not touched.
- **P-4.** Check every existing test that builds a `BackupWorker` with the tag `INCOMING` or `REGULAR` (AC-11 names the two found with `git grep` at `b39a3970`), including tests that stories U-074 to U-081 add.
- **P-5.** The port's javadoc names the number of operations ("all ten operations", `BackupScheduler.java:36`) and the contract version. Both are made true.

### Implementation constraints
- No agent calls the external programs `diff` or `cmp` (decision appendix, Record 18). Scratch work stays outside the repository behind a guard (ruling 116). A re-download that Gradle's verification accepts is not a stop; a verification failure always is (ruling 81).
- No dependency change, no new preference key, no new unique work name. The developer commits nothing and runs no device step.

### Accepted limitation
A regular backup that was running at the switch stays registered when it ends. Each later start ends at once under AC-8, with one log line and no access to messages or network, until the next settings event or app update cancels it. It happens only if the switch is used during a regular backup. Accepted by ruling 119.

### Placement
Sprint 025, after U-078 and before U-073 (ruling 82). Order by ruling 119: U-081, **U-083**, U-082, U-084. This story and U-081 edit neighbouring lines at the start of `BackupWorker.doWork`, and U-081 removes a block there. U-082 shares no production file with this story; U-084 shares only `BackupWorker.kt`, in other places.

## Supporting Documentation

- Decision appendix `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md`: Record 26 (the owner's decision; ruling 82), Record 27 (ruling 87), Record 28 (ruling 94), Record 29 (ruling 99), Record 32 (ruling 116), Record 33 (ruling 119).
- `sdlc/artifacts/stories/BUG-023-content-trigger-backup-skips-scheduling-checks.md` (PO-1, and the ruling on the smallest change). BUG-023 suggested `cancel(INCOMING)` in `App`. That call also stops a running backup, so it does not meet the owner's later decision.
- `sdlc/artifacts/build/sprints/sprint-025/U-076/plan.md` (L1 to L25; 2.1; 2.4 items 6 and 9; R4; section 9; section 10 item 12); `sdlc/artifacts/build/sprints/sprint-025/U-077/plan.md` (section 3; section 10); `sdlc/artifacts/build/sprints/sprint-025/U-074/contract-verification.md` (O-3).
- `sdlc/artifacts/stories/BUG-032-automatic-backup-findings-of-the-u-075-reviews.md` (items 1 and 3).
- REQ-MODERNIZATION-015 AC-13 as amended by CR-016. This story changes no requirement.

## Integration Contract References

- CNTR-MODERNIZATION-004 v4 (`sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md`): `cancelAll()` and `cancelRegular()` (`:106-109`), `cancel` (`:110-112`), Rule 4 (`:319`), Rule 7 (`:323`). CNTR-MODERNIZATION-005: the broadcast's gate, not changed.
- **This story edits no contract or design file.** Hand-over to the version-5 change record (rulings 82 and 87):

  1. **The sentence on waiting and running,** as a new rule after 4a: "**4b. Switching auto backup off cancels what is waiting and leaves what is running.** When auto backup is switched off, every automatic backup (`INCOMING`, `REGULAR`) that is waiting (`ENQUEUED` or `BLOCKED`, a wait after a retry or after a stop by the system included) MUST be cancelled, and the content trigger MUST be cancelled; an automatic backup that is running MUST NOT be stopped by the switch. An `INCOMING` or `REGULAR` run that starts while auto backup is off MUST end at once with `Result.success()`, without reading messages or connecting. `BROADCAST_INTENT`, `MANUAL`, `SKIP` and restore work are not affected."
  2. **The operation,** in the block of the cancellation operations: "`cancelWaitingAutomatic(): Unit` — cancels the content trigger and every `INCOMING` and `REGULAR` entry that is waiting; leaves running entries (Rule 4b). Used when auto backup is switched off."
  3. **`cancelAll()`** (`:107`), added: "It also stops a running regular backup. The switch-off of auto backup does not use it (Rule 4b)."
  4. **A known limit of the rule:** "A backup that starts between the reading of its state and its cancellation is stopped; WorkManager offers no atomic form."
  5. The number of operations in the changelog (ten becomes eleven). Adding an operation is additive, as `scheduleManual` was in version 2. DES-MODERNIZATION-005 `:94` and `:443` list the cancellation operations.

## Implementation Notes
<!-- Added by agents during build -->

**Orchestrator notes, 2026-12-22 (ruling 137; decision appendix, Record 40): the plan's seven scope concerns are accepted as the planner recommends.**

- **Contract.** This story is built against CNTR-MODERNIZATION-004 version 5 (change record CR-018): Rule 4b, the operation `cancelWaitingAutomatic()` (the contract's name is kept), item K-4 of the list "Code not yet at v5". The close-out edits X-5a, X-5b, X-7 and X-8 of CR-018 are applied by the orchestrator when this story is done.
- **One comment corrected on the way:** the outdated retry-cap comment in the scheduler that story U-081's plan handed over (ruling 129).
- **Three new test files** instead of two, and 22 Gradle runs instead of about 17; the failing-first run serves as the probe for the two feasibility points (holding a job in the running state; driving the app's settings handler from a test), each with a stop rule.
- **Out of scope, as the story says:** switching auto backup off and on again while a regular backup is running still stops that backup, because switching on cancels and re-registers. Recorded for the product owner's list; no criterion of this story covers it.
- **A periodic regular backup that was left to finish stays registered;** each later period starts and ends at once, with one log line and nothing uploaded, until the next settings event or app update.

**Plan gates (2026-12-22): plan review PASS, contract verification PASS, depth check PASS with recommendations, all at iteration 1; Amendment A1 takes every recommendation and observation and changes text and commands only (the new files, the edits, the tool and the 17 injections are byte-equal to iteration 1).** Binding on the developer and on the device step in addition to the plan's text:

- **Start:** the commit that closes story U-081. The plan's first step re-checks every old text against the predicted start (the texts after stories U-076, U-077 and U-081); a mismatch is a stop for a re-anchoring amendment.
- **Planned size:** eight production edits in four files, two test edits, 25 new tests in three files (10 fail first), 17 failure injections, 22 Gradle runs, one session.
- **The failing-first run is the probe for both feasibility points;** if the test that holds a regular backup in the running state does not fail on the start code with a cancelled, stopped worker, the plan's row stops the build.
- **Races that remain, each stated in the plan:** an entry read as waiting can start before its cancel arrives and is then stopped (it began after the switch and would have ended at once); if the switch goes off and on within milliseconds, a late cancel can still stop an incoming backup that has just started; if the process dies before the state is read, the waiting work survives and ends at its next start.
- **One code comment is slightly inexact by ruling** (it says a run that starts between the reading and the cancel ends at once "anyway", which leaves out the off-and-on case): left as it is, because correcting it would change blobs the gates have checked; it is corrected with the next change to that file.
- **What the user sees:** a running automatic backup goes on unseen and cannot be cancelled from the screen; the messages of a cancelled waiting backup wait for the next backup.
- **Device step:** on the route where no trigger fired, auto backup is still on and only the incoming schedule is put back; a missed tap is "not conclusive", never a failure or a pass.

**Orchestrator note, 2026-12-23 (ruling 169; decision appendix, Record 62): binding additions from story U-076, to be planned before this story is built.** Story U-076 changed `WorkManagerScheduler.kt` (the regular registration is now an in-place update with a fallback). Its reviews and QA left four points with this story, the next to change that class and the one that builds a waiting test worker:

1. **A test that a running regular backup is not stopped by a restart's registration:** hold a periodic `REGULAR` run in `RUNNING` (a waiting worker), call `scheduleBootup()`, and assert that the entry is still `RUNNING` under the same id and the worker was not stopped. The claim is read in WorkManager 2.9.1's classes and has no test (code review of U-076, R-1; security review SR-5; QA). This is a criterion of this story from now on.
2. **Three assertions** (code review R-3; QA showed the third fault passes all tests): the first-run delay is 0 after `scheduleRegular()`; it is 60 s in the boot-over-seed tests, the fallback included; the fallback's result is not read with a blocking call on the caller's thread (an `Operation` that completes later).
3. **The race of security review SR-2:** a cancel that lands between the fallback's gate check and its enqueue is overtaken, so a backup that was switched off can be registered; under "Never" the next restart cancels it. This story's switch-off path is where it is closed or stated.
4. **The guards** T24 to T30 of U-076's test class were never seen failing (R-4): an injection that breaks each is worth its run when the harness exists.

This story's plan was written before U-076's change: it expects the scheduler at blob `bc397dda565d19272bb8b651b9103a384bfb32be`, which is the committed one, but the story's quoted lines have moved (`:398-432` is now `:488-522`), its planned test total (953) changes with these additions, and code review R-10 of U-076 (two v5 conditions the port's javadoc omits) belongs here. **The plan is amended by its author and passes its plan review again before the build.**

**Orchestrator note, 2026-12-23 (story U-077 closed; QA's finding F-3):** no test covers the conditions in `App.rescheduleJobs()`, the method this story changes; `App.java` changed in U-077 (one line added, three removed, around the component toggles), so quoted lines may have moved. The plan's amendment (ruling 169) takes both into account.

**Orchestrator note, 2026-12-23 (story U-081 closed; its code review F-1 and QA Q-1; binding, with the additions of ruling 169):** U-081's new tests start the backup worker at attempt 4 or later for the manual type only. QA put the old refusal back for automatic backups only and every test passed. This story adds a type check at exactly that place (its rule goes directly above `val runAttempt = runAttemptCount`, which stands once in `BackupWorker.kt`; the file is at blob `e59f4e6dd3293c6f49102c95d4c6c0ef01f201a7` since U-081): its tests therefore include a start at attempt 4 or later for the incoming and for the regular type. Until this story is built, automatic work that the system stopped no longer ends at its fifth start after auto backup is switched off (security review of U-081: BUG-033 is slightly worse meanwhile).

**Orchestrator note, 2026-12-23 (ruling 171; decision appendix, Record 66): the plan is amended twice more and has passed its gates again. Where this note and the notes of 2026-12-22 above differ, this note holds.**

- **Amendment A2** plans the binding additions of the three notes above (ruling 169's four points, U-077's tests of the settings handler, U-081's test gap, the port's comment); **Amendment A3** takes the recommendations of the second gate pass (plan review PASS, contract verification PASS, depth check PASS with recommendations; all at iteration 2).
- **Planned size now:** the eight production edits of the first plan plus one comment edit; 46 new tests in four files (14 fail first), 30 failure injections, 35 Gradle runs, **two developer sessions** (the change and its green run; then the injections and the end gate), 928 to 974 tests.
- **Scope concerns SC-8 to SC-11 are accepted (ruling 171).** SC-8: with the regular schedule "Never", a narrow window remains after a failed in-place update in which a regular backup stays registered; it is Item 3 of BUG-043 (criterion AC-16), and the contract gets a known-limit sentence at this story's close (close-out edits X-10 to X-13, after a dated addition to change record CR-018).
- **Not verified before the build:** the behaviour of the new tests on Robolectric (everything was compiled outside Gradle; no test was run). The plan's decision rows stop the build if a test does not behave as planned; no test is adjusted.
- The front matter's `integration_contracts` is still empty (ruling 137 accepted adding CNTR-MODERNIZATION-004); the framework's check passes either way (plan review, F-5).

**Orchestrator notes at the close, 2026-12-24 (decision appendix, Record 67).** The story is one commit, `456664ca`, on start commit `162bdb11` (a documentation commit on the commit that closes story U-081; nothing under `app` lies between them): four production files, one line in an existing test, five new test files (49 tests; 928 to 977, 0 failures, 2 skipped), the plan's Amendment A4, the log and the evidence. Three developer sessions, 38 Gradle runs, no repeat; no repository refused.

- **What changed for the user:** when auto backup is switched off, the automatic backups that are waiting are cancelled (an incoming backup in its delay, the regular backup waiting for its next period, the SMS trigger); one that is running finishes, unseen, and cannot be stopped from the screen (the owner's decision of 2026-12-22). An automatic backup that starts while auto backup is off ends at once, before it reads a message or connects.
- **Failing first and the injections:** 14 of the first 46 new tests failed on the unchanged code for the planned reasons; one of them showed the bug itself (a running regular backup was stopped by the switch). 31 injected faults were each detected by exactly the planned tests, each restore proven; 48 of the 49 new tests failed under at least one, the one exception (S8) is the one AC-13 allows. QA repeated three injections with the planned sets.
- **The rework (code review, first pass: FAIL on evidence, blocker B-1).** The log had called the order of state reading, cancel and starting run unverifiable by test, for a reason both reviewers found untrue. Amendment A4 added a probe on a hand-stepped task executor (`AutoBackupOffOrderTest`, three tests) and injection M-A31; it worked on its one run as written. Observed on WorkManager's own queue: a start before the reading is left and finishes; a start between the reading and the cancel is stopped; a start behind the cancel never runs its worker. Not shown: the real main looper, Android's job scheduler, several threads at once. The second pass closed B-1.
- **AC-17, the device check (orchestrator, Android 16 virtual device, the end gate's build):** passed. With an incoming backup waiting under a one-hour delay and the regular backup waiting, the switch cancelled both and the trigger, read from WorkManager's database by the noted id; nothing started, no crash; both changed settings were put back and read back. It does not show a running backup left to finish (a run lasts seconds on that device); that rests on the tests. It is also the only cover of the step from the settings switch to the settings event (code review W-2, handed to story U-086). Two sentences of the record were corrected after QA (Q-3).
- **What the owner should know (not all of it is in the story's text above):**
  - *Switched off and on again during a regular backup:* the backup is stopped by the switch-on and a new one starts; it continues where the first stopped (known, ruling 137).
  - *A Backup or a Restore started while a regular backup that was left running still runs:* the two overlap; nothing on screen shows the running one. An SMS can be uploaded twice; beside a restore an SMS can, rarely, be missed. The same overlap exists today whenever auto backup is on. Story U-086 (backups wait for one another) closes the backup half; the restore half has no story yet and is on the owner's list.
  - *With the regular schedule "Never":* the narrow window of BUG-043, Item 3 stays (ruling 171); the contract now says so.
- **Coverage figure to expect from now on:** package `preferences` reads 449 (or 444) covered lines instead of 448 (or 443): `AppSettingsEventTest` runs one getter for real (`Preferences.java:201`); the five lines that come and go are in `CredentialMigrationGate.java` (QA).
- **The contract** is at version 5 with no open-code list: the close-out edits X-5a, X-7, X-8 and X-5b of change record CR-018 and four further ones (X-10 to X-13, a dated addition to CR-018) are applied, after the plan's checks on the commit.
- **BUG-033 stays open.** It is about disconnecting the account: the registrations stay after a disconnect. Since this story each automatic start then ends at once.

## Review Findings
<!-- Summarized from workspace artifacts -->

**Closed 2026-12-24.**

| Gate | Verdict | Report | Findings |
|------|---------|--------|----------|
| Plan gates, second pass | PASS (three) | `sdlc/artifacts/build/sprints/sprint-025/U-083/plan-review.md`, `contract-verification.md`, `expert-depth-check.md` | On Amendment A2; every recommendation taken in Amendment A3 (Record 66) |
| Code review | FAIL, then PASS WITH FINDINGS | `sdlc/artifacts/build/sprints/sprint-025/U-083/review-code.md` | First pass: no fault in the production code; blocker B-1 on evidence (an unverified claim with an untrue reason). Second pass, after the probe of Amendment A4: B-1 closed. W-1 (Low): a regular backup left running can overlap a Backup or Restore started after the switch-off. W-2 (Low): no test of the step from the switch to the settings event. W-3 (Low): U-073's hand-over was narrower than the plan's list. O-7: the third order test does not assert that its start was queued; only M-A31 shows it |
| Security review | PASS WITH FINDINGS | `sdlc/artifacts/build/sprints/sprint-025/U-083/review-security.md` | Nothing Critical or High. Every automatic start passes the start rule before a message is read or a connection opened. S-1 (Low, by the owner's decision): a running backup finishes and cannot be stopped in the app. S-2 (older): another app's broadcast can still start a backup. S-3: BUG-043 Item 3. S-4 (older): BUG-033. S-5: the log's untrue reason (the same as B-1; corrected by the rework) |
| QA | PASS | `sdlc/artifacts/build/sprints/sprint-025/U-083/qa-results.md` | 21 of 21 criteria, eight with a stated reading; its own clean gate (977 tests); three injections repeated; the device record judged step by step. Q-1 (Low): a start rule that also ends a run whose own schedule is "Never" passes every test. Q-2: story U-084's advice to the owner needs a sentence. Q-3: two sentences of the device record (corrected). Q-4: as O-7 |

**Hand-overs recorded at close (orchestrator; decision appendix, Record 67):**

- **To story U-086:** the backup half of W-1; the test of W-2 (sketch in the plan, section 8.5); two tests for Q-1.
- **To story U-084:** the sentence for its advice to the owner (Q-2); its plan expects `BackupWorker.kt` at this story's end blob `ced4ea53…`, which is the committed one.
- **To story U-073:** the plan's full list of library internals the 49 tests depend on (W-3); after the library raise M-A31 is run again, and the third order test gets an assertion that its start was queued (O-7, Q-4).
- **To BUG-032** (item 4, S-1), **BUG-033** (what this story changes for it), **BUG-043** (Item 3 stands; the optional log change).
- **To the owner's list:** a restore beside a regular backup that was left running.

## Notes

### Rulings (orchestrator, 2026-12-22; decision appendix, Record 33, ruling 119)
- **Q-1 (another app's backup):** not an automatic backup for this story; neither cancelled by the switch nor refused at its start (Terms, AC-6, AC-10).
- **Q-2 (disconnecting the account):** a separate bug, raised by the orchestrator; not fixed here (below).
- **Q-3 (the leftover registration):** acceptable; what "ends at once" means is defined under Terms.
- **Q-4 (contract version 5):** approved before this story is built (start condition 3).
- **Q-5 (the order):** U-081, U-083, U-082, U-084; all after U-078 and before U-073.

No question is open.

### Observations outside this story
- **Disconnecting the account switches auto backup off without the settings event.** `app/src/main/java/com/zegoggles/smssync/activity/fragments/MainSettings.java:83` (at `b39a3970`): `onAccountRemoved()` calls `setChecked(false)`, which stores the value but does not call the change listener. `App` therefore does not run `rescheduleJobs()`: `REGULAR`, a waiting `INCOMING` and `CONTENT_TRIGGER` stay registered, and `BootReceiver` stays enabled until the next app start. After this story the automatic runs among them end at once. The orchestrator raises it as a bug.

### Not verified
1. Nothing was run for this story. "Red" and "guard" are derived from the code at `b39a3970`; AC-12 is where they are proved.
2. That a running entry can be held in the harness (L5, P-1), and that `App`'s handler can be driven in a unit test (P-2).
3. That the settings event is handled after the new value is stored: the handler posts the event (`SMSBackupPreferenceFragment.java:40`), and the preference is stored when the listener returns. Read in the app and in `TwoStatePreference.onClick`; not observed.
4. The behaviour under WorkManager 2.12.0 beyond L1. Story U-073 carries the new tests over.

### Size
About 12 failure injections and 17 Gradle runs, at most two developer sessions, and one device step. The plan's figures govern.
