---
type: bug
status: ready
artifact_type: bug
severity: low
priority: medium
complexity: medium
parallel_eligible: true
iteration: 1
requirements:
  - REQ-MODERNIZATION-005
design_docs:
  - DES-MODERNIZATION-005
integration_contracts:
  - CNTR-MODERNIZATION-004
dependencies: []
related_items:
  - BUG-023
  - BUG-025
  - BUG-027
  - BUG-043
  - U-073
  - U-077
  - U-083
  - U-088
  - U-089
platforms: []
tags: []
id: BUG-062
title: After the app is swiped away, the next new message can fail to start its backup
domain: build
origin: code-review
updated_at: '2026-12-27T06:03:54.784Z'
---

# BUG-062: After the App Is Swiped Away, the Next New Message Can Fail to Start Its Backup

## Description

A new SMS starts a backup in two steps: Android starts the content trigger's job (`BackupTriggerWorker`), and that worker plans the delayed backup `INCOMING`. When the owner swipes the app away, Android records the end of the process as "USER REQUESTED". WorkManager takes every such end for a forced stop. At the next start of the process it cancels all its jobs and registers them anew. If a changed SMS store was already noted in the trigger's job, that note goes with the job: `INCOMING` is not planned, and the new trigger waits for the next change.

**No message is lost.** It stays above the watermark, and the next backup of any kind takes it.

**Not caused by story U-073.** It was seen with WorkManager 2.9.1 and with 2.12.0, and the code is the same in both.

### In which cases (read in the code, unless marked "seen")

The exit counts once: the first start of the process after it uses it up, because `App.onCreate` initialises WorkManager (`App.java:234`), whose check runs at each initialisation and stores the time (`setLastForceStopEventMillis`). The next swipe that ends a process is a new event.

| First start of the process after the exit | The new SMS |
|---|---|
| The app is opened, or started by anything else, **before** an SMS arrives | Not affected: the trigger is registered anew and sees the SMS |
| The trigger's own job, because an SMS arrived | **Not planned. Seen twice** |
| The app is opened **after** an SMS arrived, while the trigger's job still waits (its 15-minute period, or Android holds it) | **Not planned:** opening the app cancels the waiting job with its note. Not seen |
| The regular backup's job | Backed up: the job is stopped and registered anew, is due, and reads everything above the watermark |
| An `INCOMING` planned before the exit | Backed up: registered anew with what is left of its delay |
| Another app's `BACKUP` broadcast | Backed up by the backup it asks for |

The third row contradicts the app's own advice on the "Auto backup settings" screen: "Open the app to let a held backup run" (`strings.xml:177`). That is true for a planned `INCOMING`, not for a held trigger after a swipe.

### What it costs the owner

- **The backup is late, and nothing says so.** The message waits for the next trigger that works (the next SMS), the regular backup, or a tap on "Backup". The regular backup's default is every 2 hours (`Defaults.java:19`); the choices are 30 minutes to 24 hours, and "Never".
- **With the regular schedule "Never"** only the next SMS or a manual backup brings it. If no other SMS comes, there is no limit to the wait.
- The notification of story U-089 does not cover it: no backup was attempted, so none failed.

### Second item: a ready trigger job was not started for over 50 minutes

Beside the above, and **with a cause that is not proven**. After the swipe, the trigger's job was ready from 23:01 on, and Android had not started it by 23:54, when it was started by hand. With the process alive and the app in the background, a trigger ran within seconds of being due (22:44).

- **Possible, not shown:** Android 16's job scheduler lists `max_cpu_only_job_batch_delay_ms=1860000` (31 min) and `min_ready_cpu_only_jobs_count=3`, and the trigger asks for no network. Batching of such jobs would fit a delay, but 31 minutes do not explain more than 50. The emulator was idle, with few other jobs.
- **What the texts say:** the screen says "up to about 15 minutes later than this, **or longer**, for example if you rarely open the app" (BUG-025, the product owner's decision "Only correct the text"). CNTR-MODERNIZATION-004 gives 15 minutes as the trigger's period and promises no latest start. Neither is plainly false.
- **To measure on the owner's phone:** the process gone by a swipe, one SMS, the app not opened. Note when the trigger's job becomes ready, when it starts, its unsatisfied constraints and the standby bucket (`dumpsys jobscheduler`, `am get-standby-bucket`; both only read). Several times, by day and by night, and once with the process alive for comparison.
- **Open, for the owner or a story:** whether the screen's text and the contract's sentence need a change. Not decided here, and not part of the acceptance criteria.

## Steps to Reproduce

Android 11 or newer; auto backup on, incoming schedule 1 minute.

1. Open the app, leave it with Home, and swipe it away in the recents list. `dumpsys activity exit-info com.zegoggles.smssync` shows reason 10 (USER REQUESTED), subreason 22 (REMOVE TASK).
2. Send one SMS to the device. Do not open the app.
3. Wait until Android starts the trigger's job, or run the ready job with `cmd jobscheduler run` (without force).
4. Observe: the process starts, no line `BackupTriggerWorker.doWork`, no `INCOMING` in WorkManager's database.

For the table's third row (not tried): in place of step 3, open the app while the job still waits.

## Expected Behavior

An SMS that arrives after the app was swiped away leads to a planned `INCOMING` without a second SMS (CNTR-MODERNIZATION-004, INV-4: an SMS change "MUST trigger backup").

## Actual Behavior

The trigger's run is stopped before its worker starts, and nothing is planned until the SMS store changes again.

## Evidence

**Seen** (by the orchestrator, 2026-12-26, AVD Pixel_9_Pro, Android 16):

1. WorkManager 2.9.1, process ended by `am kill` (reason 10, subreason 24 KILL BACKGROUND). SMS at 21:52:57; Android started the process for the job at 21:53:07; the trigger's worker did not run. Database: `CONTENT_TRIGGER state=ENQUEUED stop_reason=1`, no `INCOMING`. Nothing had been planned 17 minutes later. The log extract of this run has no "force-stopped" line; that WorkManager took this path is concluded from the stop reason, the log's "Job didn't exist in JobStore" and the code. Also in `sdlc/artifacts/build/sprints/sprint-025/U-073/evidence/IC3-to-IC6-emulator.txt` ("Step 2, first try").
2. WorkManager 2.12.0 (`eb9c3eda`), app swiped away (reason 10, subreason 22). SMS at 22:59:30 and 23:49:35; the ready job run by hand at 23:54:06:

```
23:54:06.459 WM-SystemJobService: onStartJob for … f29c0388…
23:54:06.472 WM-ForceStopRunnable: Application was force-stopped, rescheduling.
23:54:06.474 WM-SystemJobService: onStopJob for … f29c0388…
23:54:06.498 WM-SystemJobScheduler: Scheduling work ID f29c0388… (…BackupTriggerWorker), Job ID 199
23:54:06.514 WM-Processor: WorkerWrapper interrupted for f29c0388… (…BackupTriggerWorker), reason: 1
23:54:06.516 WM-WorkerWrapper: Status for f29c0388… is ENQUEUED; not doing any work and rescheduling for later execution
```

**Read** (sources of 2.12.0; `ForceStopRunnable`, `rescheduleEligibleWork` and `WorkLauncherImpl` also in the class files of 2.9.1, with the same steps):

- `ForceStopRunnable.isForceStopped()`: on Android 11 and newer, any recorded exit with reason 10 and a time not before the stored one is a forced stop. The subreason is not looked at.
- `WorkManagerImpl.rescheduleEligibleWork()`: cancels all of WorkManager's jobs, then schedules the unfinished work again. A trigger is scheduled with its URIs only; nothing carries over that a change was noted.
- The check is queued on WorkManager's task thread when it is initialised, so before the start of the trigger's worker. The cancel makes Android stop the job, and the stop interrupts the worker. By the code this is a race that the worker could win; it lost both times.
- `App.onCreate` registers no work and looks for no messages. `BootReceiver` registers the regular backup only. `PackageReplacedReceiver` raises the settings event, and `App.rescheduleJobs()` registers both anew. No code of the app runs when WorkManager registers its jobs by itself.

**Not known:** how often the owner swipes the app away; whether the owner's phone records a swipe in the same way; which other exits Android records with reason 10; the third row of the table on a device.

## Acceptance Criteria

"An exit" is a recorded process exit with reason 10 that is newer than WorkManager's stored time. Unless stated otherwise: auto backup on, incoming delay above 0, encryption not degraded.

- [ ] AC-1: After an exit, with an SMS above the watermark and no unfinished `INCOMING`, a start of the process by the trigger's job leaves one `INCOMING` in state `ENQUEUED` with the delay of `getIncomingTimeoutSecs()`, without a further change of the SMS store. The test fails without the fix.
- [ ] AC-2: The same when the start is the opening of the main screen and the trigger's job is still waiting.
- [ ] AC-3: With no message above the watermark, a start plans nothing. With auto backup off, the incoming schedule "Never" or encryption degraded, a start plans nothing either. One test each.
- [ ] AC-4: An `INCOMING` that waits or runs at the start keeps its id and its due time, and is not cancelled.
- [ ] AC-5: A message that stays above the watermark after a backup (one the mail server refuses, story U-088) does not lead to a new `INCOMING` at every start. The plan states the bound; a test with three starts shows it.
- [ ] AC-6: The plan names the kinds covered: at least SMS, and calls when the trigger watches them. A test for each. Any reading of the message store happens off the main thread, and a missing permission plans nothing and does not end the app.
- [ ] AC-7 (device): the steps above on Android 16 end with `INCOMING` planned and the message backed up once, without a second SMS and without the regular backup. The second way (opening the app) as well.
- [ ] AC-8: The existing tests of the scheduler, the trigger's worker and the auto-backup switch pass unedited, or a changed one is named with its reason.

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: CNTR-MODERNIZATION-004 says by a change record what the fix makes true (see "Impact Analysis").

## Impact Analysis

- **Who is affected:** the owner, when the app was swiped away and the first message after it finds no process.
- **What is lost:** nothing; the backup is late, by up to the regular interval as a rule, without a limit under "Never".
- **Why severity low:** no message is lost or repeated, and the regular backup covers it. **Why priority medium:** swiping apps away is an everyday act, each swipe can cost the next message its prompt backup, and nothing tells the owner.

| Layer | Finding |
|---|---|
| App start | `App.java` (`onCreate`): would gain the look, if direction 1 is chosen |
| Scheduler | `WorkManagerScheduler.kt`: `scheduleIncoming()` has the gates of AC-3, but its `REPLACE` would restart a waiting `INCOMING` and cancel a running one (AC-4) |
| Message store | `BackupQueryBuilder.java` and `DataTypePreferences.java` hold the queries and the watermarks a look would use |
| Contract | CNTR-MODERNIZATION-004: INV-4 and Rule 5 ("the content trigger is the one incoming path"; `scheduleIncoming()` "called by the content-trigger worker"), the caller note and the table of unique names would gain a second caller. The two-stage delay stays. Rule 4b stays true if the look does not raise the settings event |

## Suggested Approach

Advisory; the planner decides. Compared briefly:

1. **A look at the start of the process:** if a message above the watermark exists and no `INCOMING` is unfinished, plan one. **The analyst's preference:** the only direction here that covers both affected rows, and it stays inside WorkManager. Cost: a query at each start, and the bound of AC-5. Queued behind WorkManager's own check, it does not race with it. To be weighed with BUG-043, item 1, which wants a registration at the start.
2. **The same look, only after an exit with reason 10.** Fewer queries, but the app would copy an internal rule of the library and keep a time of its own.
3. **A look when the trigger is registered** (`scheduleContentTrigger()`). Does not cure this bug by itself: WorkManager registers the trigger again without calling the app's code.
4. **A setting of WorkManager.** None found: no option of `Configuration` in 2.12.0 concerns the check. A false default process name would switch it off together with its cleanup; not to be used.
5. **A content job of the app's own, outside WorkManager.** Would not be cancelled, but brings back a second scheduling mechanism, which the contract retired.
6. **Text only,** as decided for BUG-025. At least "Open the app to let a held backup run" would then need a correction.

A receiver for incoming SMS is not a direction: the product owner had it removed (ruling 56, story U-077).

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `app/src/main/java/com/zegoggles/smssync/App.java` | Initialises WorkManager; looks for no messages | Direction 1 or 2 |
| `app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt`, `BackupScheduler.java` | `scheduleIncoming()` replaces what is there | A way to plan only when nothing is unfinished |
| `app/src/main/res/values/strings.xml` | "Open the app to let a held backup run" | Only with direction 6 |

## Existing Behavior to Preserve

- The two-stage delay: no backup on the raw change (INV-4, Rule 5).
- Auto backup off: nothing automatic is planned (Rule 4b, story U-083).
- One backup at a time (Rule 9); the marks of refused kinds (story U-088); the count of a day of failures (story U-089).
- A start of the process does not register the regular backup anew and starts none.

## Verification Steps

1. AC-1 to AC-6: unit tests, seen failing first where the criterion says so; then the gate.
2. AC-7: the "Steps to Reproduce" on the emulator. Read the exit's reason before the SMS; read WorkManager's database after the start.

## Root Cause Analysis

Intake note. WorkManager cannot tell a swipe from a forced stop by the reason alone and prefers to register too much. For work with a due time that is harmless. A content trigger's only record of the change is in the job that is cancelled, and the app has no second look.

## Technical Context

- On Android 10 and older the library uses another check (an alarm that a forced stop removes); by reading, a swipe does not set it off. The owner's phones run Android 11 or newer (BUG-025).
- WorkManager's jobs do not outlive a restart of the phone (`setPersisted(false)`), so a change that was noted but not yet handled should be gone after it too. Reasoned, not seen; direction 1 would cover it.
- After an app update the settings event registers the trigger anew as well. There the regular backup is also new and runs at once (seen in U-073's step 2), except under "Never".

## Supporting Documentation

- CNTR-MODERNIZATION-004: INV-4 and its notes, Rules 4, 4b and 5.
- BUG-025 (the 15-minute period, quota, the screen's text); BUG-043 (a start registers nothing); BUG-023 and BUG-027 (the trigger's rules; the restart).
- `sdlc/artifacts/build/research/2026-11-21-incoming-backup-delay-measurement.md`

## Implementation Notes
<!-- Added by agents during build -->

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

- Raised on 2026-12-26 from the device step of story U-073. Not placed in a sprint.
- **Question for the owner:** cure it in code (direction 1), or state it in the text (direction 6)? For BUG-025 the choice was the text; there the message's backup was late but planned, here it is not planned at all.
- The number of days or messages affected so far is not known.

### Addendum of 2026-12-27

**The product owner decided: a cure in the code,** not a text alone. The direction proposed to the owner is the first of "Suggested Approach": at the start of the process the app looks for messages that are not backed up yet and plans a backup. Sprint 026.
