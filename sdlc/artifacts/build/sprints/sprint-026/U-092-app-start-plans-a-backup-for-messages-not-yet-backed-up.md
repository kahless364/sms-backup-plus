---
type: story
status: planned
sprint: '026'
artifact_type: user-story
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
dependencies:
  - BUG-048
  - U-090
  - U-091
change_records: []
related_items:
  - BUG-062
  - BUG-025
  - BUG-043
  - BUG-046
  - BUG-052
  - BUG-053
  - BUG-054
  - U-070
  - U-073
  - U-077
  - U-083
  - U-088
  - U-089
  - U-093
platforms: []
tags: []
gate_additions: []
id: U-092
title: At its start the app plans a backup for messages not yet backed up
pipeline: ''
domain: modernization
requirement_source: bug:BUG-062
updated_at: '2026-12-27T13:22:52.631Z'
---

# U-092: At Its Start the App Plans a Backup for Messages Not Yet Backed Up

## Story
As the owner of this private, unpublished SMS Backup+ build (its only user),
I want the app to look, each time Android or I start it, whether a message waits that no backup has taken, and then to plan the usual delayed backup,
So that a message that arrives after I swiped the app away is backed up without waiting for the next message, the regular backup or a tap on "Backup".

## What the owner will see

| | Today | After this story |
|---|-------|------------------|
| You swipe the app away; an SMS arrives; Android starts the app for it | No backup is planned. The SMS waits for the next SMS, the regular backup (every 2 hours by default) or a tap; with the regular schedule "Never" without a limit | A backup is planned with your "Incoming schedule" delay |
| You swipe the app away; an SMS arrives; you open the app | The same | The same: a backup is planned |
| Nothing waits | Nothing | Nothing: no backup, no notification |
| A message that cannot be backed up stays (refused by the server, or unreadable) | The regular backup tries it | The look adds at most one try in 24 hours for it |

No text on the screen changes. The sentence "Open the app to let a held backup run" (`values/strings.xml:177`) becomes true for the case in which it is false today.

## Source and scope

The product owner's decision 1 of 2026-12-27 (decision appendix, Record 110): "a cure in the code. At each start the app looks for messages not yet backed up and plans a backup." Bug record BUG-062, direction 1. Built after BUG-048, U-090 and U-091, before U-093 (rulings 253 and 254). The owner's decision 3 of the same day (Record 111): **after a restart of the phone the look may plan a backup too, but only if a message waits.** With nothing waiting, a restart starts nothing, as decided on 2026-12-22 (Record 26).

**Out of scope:**
- Registering a missing regular backup or content trigger (BUG-043, item 1: ruled out of this story by ruling 254; Scope Concern 1). BUG-048 registers them again in one case; "Beside BUG-048" says how the two stand to each other.
- Why a ready trigger job was not started for over 50 minutes (BUG-062, second item). Where Android does not start the app, there is no start and no look.
- What a backup selects: BUG-046 (future dates), BUG-052 (equal dates), BUG-053 (unreadable MMS), BUG-054. The look inherits their gaps on purpose (AC-4).
- Any change to the restore worker, the backup worker, the trigger's worker or the regular backup.

## Behaviour today (read at `19531d7c`)

Paths without a prefix are under `app/src/main/java/com/zegoggles/smssync/`. "Library" is WorkManager 2.12.0, read in its sources.

1. **A start plans nothing.** `App.onCreate` (`App.java:169-294`) starts the credential migration on a thread of its own (`:200-218`), initialises WorkManager (`:234`), sets the boot receiver by the auto-backup setting (`:258`) and listens for the settings event (`:281-293`). It calls no operation of the scheduler.
2. **The library's check comes first, in order.** Initialising queues `ForceStopRunnable` on the library's serial task thread (`WorkManagerImpl.java:260`). An exit with reason 10 newer than the stored time counts as a forced stop (`ForceStopRunnable.java:251-253`); all jobs are cancelled and registered anew (`:283-288`, `WorkManagerImpl.java:614-631`). A trigger's note that something changed is lost with its job.
3. **What is queued later runs later.** The start of a worker (`WorkLauncher.kt:55`), an enqueue and the reading of work states (`StatusRunnable.kt:71`) use the same serial thread, first in, first out (`SerialExecutorImpl.java:50-71`). So the answer to a state query sent after `initialize` arrives only after the check has ended, its retries included.
4. **`scheduleIncoming()` cannot be used as it is.** It has the gates (`scheduler/WorkManagerScheduler.kt:143-153`), but its `REPLACE` (`:163`) restarts a waiting `INCOMING` and cancels a running one. `KEEP` leaves an entry that is `ENQUEUED` or `RUNNING` and inserts nothing (`EnqueueRunnable.kt:224-232`).
5. **What a backup selects:**
   - SMS: dated above the watermark, no drafts, within the chosen contact group (`service/BackupQueryBuilder.java:109-122`, `:155-169`); and SMS up to 6 hours below it that the look-back record does not hold (`:193-204`; `service/BackupItemsFetcher.java:117-199`; `preferences/SmsBackupWindow.java:51`). An SMS above the watermark that the record holds is passed over (`BackupItemsFetcher.java:278-285`).
   - MMS: dated above the watermark in whole seconds, no delivery reports (`BackupQueryBuilder.java:124-142`). Calls: dated above the watermark (`:144-153`). Neither query knows the contact group.
6. **Entries that stay above the watermark after a backup:** a message the server refused, and those of its kind behind it (`service/BackupWorker.kt:454-466`); a run of MMS or calls that convert to nothing at the end of their kind (`:474-482`): an MMS without recipients or outside the group (`mail/MessageGenerator.java:129-135`), a call of a type that is switched off or outside the group (`:194-199`). For SMS the record prevents the second case (`BackupWorker.kt:478-480`). **An SMS dated in the future is not such a case:** once uploaded it raises the watermark to its own date and hides later SMS from the backup, and so from the look (BUG-046).
7. **The trigger watches** `content://sms`, and the call log only when calls are backed up and "after call" is on (`WorkManagerScheduler.kt:218-224`).

## Behaviour wanted

**The look** is one short piece of work, at most once in each process, whatever started it (screen, job, broadcast, restart, update). It has five steps:

1. **On the main thread, in `App.onCreate`, after WorkManager is initialised:** if auto backup is off or the incoming delay is not above 0, nothing further is started: no thread, no WorkManager call. Else the look is handed to a background thread.
2. **It waits** for the answer to "which `INCOMING` exists", so it stands behind the library's check (fact 3), and for the end of the credential migration, which refreshes the "encryption failed" flag and the login (`CredentialMigrationGate`). That gate waits at most 10 s and then lets its caller go on without saying so (`preferences/CredentialMigrationGate.java:83`, `:143-168`); **if the migration has not ended by then, the look ends** and plans nothing. It must not hold up the library's task thread.
3. **It stops** if an unfinished `INCOMING` exists, encryption is degraded, no login is stored, or a permission needed for reading is missing.
4. **It asks the phone's message store** the backup's own question, for each *counted kind*, and writes nothing to watermark, record or marker.
5. **It plans** `INCOMING` if something waits and the bound (AC-7) allows it: the same request as `scheduleIncoming()` makes, with the full delay, but with `KEEP`. When WorkManager reports the request as stored, the look notes the bound, and not before.

**Beside BUG-048** (built first). When a start finds the "encryption failed" mark set and the migration takes it away, that record posts one step to the main thread which registers the regular backup and the trigger without cancelling anything (its AC-2). The look stands beside that step:
- Both wait for the end of the same migration, and neither waits for the other. The look reads the mark after the migration, so at such a start it is allowed to plan.
- The look registers nothing, and that step plans no `INCOMING`. They use different unique names, so every order ends with the same entries.
- A regular backup registered anew runs at once and takes what waits; an `INCOMING` that the look has planned then finds nothing and ends without asking the server. With the regular schedule "Never" there is no such backup, and the look's `INCOMING` is what sends the messages that arrived during the block.
- At every other start BUG-048 calls the scheduler for nothing (its AC-2 (e)). The look's call is not part of that promise: it is this story's.

**Counted kind:** SMS and MMS when their backup is switched on; calls when their backup *and* "after call" are on (WA-1); each only when a watermark is stored for it (the preference exists; -1 counts as stored). So a first backup, after installation or Reset, never starts by itself because of the look.

## Acceptance Criteria

**Terms.** *Start* = the entry point that `App.onCreate` calls, run to its end. *Planned* = exactly one `INCOMING`, `ENQUEUED`, due `getIncomingTimeoutSecs()` after planning. *Waits* = a backup starting now would select it. **Unless stated otherwise:** auto backup on, incoming delay 60 s, encryption not degraded, login stored, permissions given, SMS and MMS switched on with stored watermarks, the SMS record with its marker, no unfinished `INCOMING`. **Red** = fails at the start commit; **guard** = holds today and must hold. A new test for a guard must fail under one of the faults listed below. Labels are derived, not run.

### A. What is planned

- [ ] AC-1 (SMS; red): Given one SMS above the watermark, when the app starts, then a backup is planned without a further change of the SMS store, and when it runs it uploads that SMS once. The same with the regular schedule "Never". *Unit test with the real scheduler and the provider double.*
- [ ] AC-2 (late SMS; red): Given an SMS 1 hour below the watermark that the record does not hold, then a backup is planned; with the SMS in the record, nothing is. *Unit test.*
- [ ] AC-3 (MMS and calls; red for "planned"): *One unit test per row.*

  | What waits | Planned |
  |---|---|
  | One MMS | yes |
  | One call; call backup and "after call" on | yes |
  | One call; call backup on, "after call" off | no |
  | One call or MMS; backup of its kind off | no |

- [ ] AC-4 (the look and the backup agree): For each state below, the look's answer for a counted kind equals "the backup's own selection (`BackupItemsFetcher`) returns a row". *One parameterised unit test that asks both on the same store.*
  - Waits: a sent SMS with a contact group chosen; a received one from the group; an SMS dated in the future and not yet uploaded.
  - Does not wait: a draft; a received SMS from outside the group; a delivery report; an SMS above the watermark that the record holds; an MMS with the watermark's own second (BUG-052); an SMS of today below a watermark in the future (BUG-046).
  - After a backup that uploaded everything, nothing waits.
  - **Without the record's marker** (an upgrade, or after a restore) the look counts only SMS above the watermark and does not seed the record.
  - Before and after every look, watermarks, record, marker and refusal marks are equal.
- [ ] AC-5 (nothing is planned; guard): *One unit test per row, each with an SMS above the watermark where the state allows one.*

  | State | Store queries |
  |---|---|
  | Auto backup off; incoming schedule "Never" (-1), or 0 | 0, and no thread and no WorkManager call |
  | Encryption degraded; the flag is set only by this start's migration | 0 |
  | The migration has not ended when the gate's 10 s are over | 0 |
  | No login stored | 0 |
  | `READ_SMS` missing; `READ_CALL_LOG` missing while calls count; `READ_CONTACTS` missing with a contact group chosen | 0 |
  | No watermark at all (new installation, Reset) | 0 |
  | A kind without a stored watermark, while the others have nothing waiting | none for that kind |
  | Nothing waits | see AC-9 |
  | The store gives no cursor or throws | nothing is planned for that kind |

### B. What must not go wrong

- [ ] AC-6 (an existing `INCOMING` is kept; guard): Given an `INCOMING` that waits in its delay, waits after a retry, or runs, when the app starts with an SMS above the watermark, then its id, state and due time are unchanged and nothing is cancelled. Given the trigger's worker calls `scheduleIncoming()` (a) before the look reads the states, (b) between that reading and the look's enqueue, (c) after the enqueue, then in each order exactly one unfinished `INCOMING` is left. In (a) and (b) it is the trigger's; in (c) `REPLACE` puts the trigger's in place of the look's, as with every new message today. *Unit tests; the orders are forced, not timed.*
- [ ] AC-7 (the bound; red once the look exists without it): For the **same waiting messages** the look plans at most one backup in 24 hours.
  - (a) An SMS the server refuses stays. Three starts within 24 hours, each after the planned backup has ended: one `INCOMING` in all. The same with an MMS that converts to nothing.
  - (b) A further message arrives beside the one that stays: the next start plans again. This holds for SMS, MMS and calls, and for a late SMS that is older than the one that stays.
  - (c) A start 24 hours after the last planning plans again. A stored time that lies in the future counts as passed.
  - (d) What is remembered is numbers only (for example count, highest row id and time): no address, text or digest. It outlives the process; Reset and account removal forget it.
  - (e) It is written (with `commit()`) only after WorkManager has reported the enqueue as stored. The report also comes when `KEEP` kept an `INCOMING` that somebody else had enqueued in the meantime; that one takes the same messages. While the enqueue is held back, or if it fails, no bound is stored, and a new start plans. *Test: the enqueue is held back on WorkManager's task thread, the look is given up there, a second start follows.*

  *Unit tests with an injected clock.*
- [ ] AC-8 (order, threads, failure): *Unit tests; (a) with a WorkManager task executor that the test holds back.*
  - (a) While an earlier task on WorkManager's task thread has not ended, the look has queried no store and enqueued nothing. When it ends, the look goes on.
  - (b) No store query, no wait and no reading of the login or the flag happens on the main thread, and no store query on WorkManager's task thread.
  - (c) An exception in any step ends the look with one warning that names the exception's class and not its text; the app goes on.
  - (d) A second call in the same process does nothing.
- [ ] AC-9 (cost): Unit test: a look makes at most one state query to WorkManager and **five store queries** (contact group, SMS above, SMS window, MMS, calls); it asks MMS and calls for no more than row id and date, and never opens a mail connection. With an unfinished `INCOMING`: no store query. Device: D-3 holds the time at **500 ms or less**.
- [ ] AC-10 (beside other work; guard): *Unit tests.*
  - Restore under way: an SMS that the restore has inserted does not count, also when the look's queries ran before the restore raised the watermark. Reading the stored record afterwards is not enough: the restore's next write drops entries more than 6 hours below the raised watermark (`preferences/DataTypePreferences.java:289-301`, `:152-157`). The look therefore holds a `beginSmsSelection()` (`:139-146`) from before its first SMS query until its rows are compared, and closes it on every way out. The restore's entry is not touched.
  - Manual or regular backup running: it is not touched. The look may plan an `INCOMING` beside it, as a new message does today; that one waits for its turn (Rule 9), finds nothing and ends without asking the server.
  - App update: the settings event registers both entries as today; the look changes neither.
  - (red) BUG-048's step at the same start, run before, during and after the look: in each order the regular backup and the trigger are registered once, one `INCOMING` exists if an SMS waits, and nothing is cancelled. With the regular schedule "Never": the trigger and the `INCOMING`.
- [ ] AC-11 (existing tests, gates, scope): The tests of the scheduler, the trigger's worker, the auto-backup switch, the look-back and `App` pass unedited, or a changed one is named with its reason. BUG-048's test of its AC-2 (e) ("no call to the scheduler") must look at that record's own step, or it is changed here by name, because the look may call the scheduler at such a start. Gates: unit tests, 18 coverage floors, lint; no floor lowered. `@Test` count: 1225 at `19531d7c`; the count at this story's start (after BUG-048, U-090 and U-091) and at its end are recorded, and the difference is listed by name. No new permission, receiver, unique work name, dependency or text.
- [ ] AC-12 (the process may end at any point; red): Given a waiting SMS, and a process that ends at any point of the look (for example because U-091's end part gives the SMS role back and Android ends the app about a second after its start), then afterwards either an `INCOMING` is stored, or the next start plans one. *Unit test, one case per step: the look is stopped after the state query, after the migration, after the store queries, after the hand-over of the enqueue but before it is stored, after it is stored but before the bound, and after the bound; then a second look runs. In the first four cases the second look plans; in the last two the stored `INCOMING` keeps its id and due time.* If the process ends between "stored" and the bound, a message that cannot be backed up gets one try more than AC-7 allows; accepted.

**Faults that the tests must catch** (each put in alone, then taken out; recorded):

| Fault | Caught by |
|---|---|
| F-1: the look plans with `REPLACE` | AC-6 |
| F-2: the look window below the watermark is not asked | AC-2 |
| F-3: the record is ignored | AC-2, AC-4, AC-10 |
| F-4: calls count without "after call" | AC-3 |
| F-5: a kind without a watermark counts | AC-5 |
| F-6: the bound is missing; F-7: it ignores new messages; F-8: it never ends | AC-7 (a); (b); (c) |
| F-9: the look does not wait for WorkManager's task thread | AC-8 (a) |
| F-10: the flag is read before the migration has ended | AC-5 |
| F-11: the look seeds the record | AC-4 |
| F-12: an exception is let through | AC-8 (c) |
| F-13: `App.onCreate` does not call the look | IC-1 |
| F-14: the bound is written when the enqueue is handed over | AC-7 (e), AC-12 |
| F-15: the look goes on after the gate's 10 s | AC-5 |
| F-16: the look reads the stored record and holds no selection | AC-10, restore |

### C. Device (orchestrator, `Pixel_9_Pro`, Android 16)

The account that is already set up is used; no password is typed and no system setting is changed. App settings are changed through the app and put back. The evidence holds no number, text or account. Before `emu kill` or a restart: `adb shell sync` and wait.

- [ ] D-1 (the trigger's job starts the app): Regular schedule "Never", incoming 1 minute, nothing waiting. Open the app, Home, swipe it away; `dumpsys activity exit-info` shows reason 10. Send one SMS to the device; do not open the app. When the trigger's job is ready, let Android start it, or run it with `cmd jobscheduler run` without force. Then WorkManager's database holds one `INCOMING`, `ENQUEUED`, and about a minute later the log shows one backup with `backedUp=1`. The record says whether "Application was force-stopped, rescheduling" stands in the log and whether the trigger's worker ran; both outcomes pass.
- [ ] D-2 (opening the app): The same, but the app is opened while the trigger's job still waits. Same result.
- [ ] D-3 (nothing waits, and the time): Ten cold starts with nothing waiting: no `INCOMING`, and the look's first and last log lines are at most 500 ms apart in each. If a start takes longer, the figure is reported and the orchestrator decides; it is not raised silently.
- [ ] D-4 (kept): With incoming 30 minutes and an `INCOMING` waiting, swipe the app away and open it: same id and same due time in the database.
- [ ] D-5 (restart; the product owner's decision 3, Record 111): Regular "Never", app swiped away, one SMS, `adb reboot` before the trigger ran, app not opened: one `INCOMING` is planned after the boot and backs the SMS up once. A second restart with nothing waiting: no `INCOMING`, no backup.

### Integration Criteria

- [ ] IC-1: `App.onCreate` begins the look after `WorkManager.initialize` (`App.java:234`) and on every start. A test with the real `App` shows the call with auto backup on, and none with it off.
- [ ] IC-2: The port gains one operation, "plan the incoming backup if none is unfinished". It shares gates and request with `scheduleIncoming()` through one builder; `scheduleIncoming()` itself behaves as before.
- [ ] IC-3: The selection clauses stay in `BackupQueryBuilder` and the record's rules in `SmsBackupWindow` and `DataTypePreferences`; the look uses them and copies none. `BackupItemsFetcher`'s results for a backup do not change (ruling 153).
- [ ] IC-4: The look does not raise the settings event and calls neither `scheduleRegular()`, `scheduleContentTrigger()` nor any cancel. BUG-048's step stays the only thing that registers them at a plain start.
- [ ] IC-5: The change record of "Contract sentences that change" is implemented before the code, and at the close code and contract agree.

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `App.java` (`onCreate`) | Plans nothing | Begins the look |
| A new class for the look, and one for its question (in `service/`, because `BackupQueryBuilder` is package-private) | - | Steps 2 to 5; names are the plan's |
| `scheduler/BackupScheduler.java`, `WorkManagerScheduler.kt` | `scheduleIncoming()` with `REPLACE` | One operation more, with `KEEP`; one builder |
| `service/BackupQueryBuilder.java` | Queries with all columns | Possibly the same queries with fewer columns |
| `preferences/DataTypePreferences.java` (`clearLastSyncData()`, `:472-489`) | Forgets the marks | What the bound remembers; Reset forgets it |
| `preferences/CredentialMigrationGate.java` (`:143-173`) | Returns in the same way whether the migration ended or the 10 s are over | A way to tell the two apart; its other callers behave as before |
| Tests: new classes in `service/` and beside `AppSettingsEventTest` | `ProviderDouble`, `LateSmsHarness` and `ScriptedImapServer` exist | AC-1 to AC-10, AC-12, IC-1 |

## Existing Behavior to Preserve

- No backup on the raw change; the full incoming delay (INV-4, Rule 5).
- Auto backup off: nothing automatic is planned (Rule 4b, U-083). If it is switched off while the look runs, its `INCOMING` ends at once at its start, as limit (2) of Rule 4b says.
- One backup at a time (Rule 9); the marks of refused kinds (U-088); the count of a day of failures (U-089).
- The look registers neither the regular backup nor the trigger, and moves no due time. What BUG-048 registers at a start stays as that record leaves it.
- `backup_refused_*`, watermarks, record and marker are written by the same code as today only.

## Bounds and stated limits

1. The look sees what a backup sees. What BUG-046, BUG-052 and BUG-054 hide from the backup stays hidden.
2. **The first entry of a kind without a watermark** (the first MMS ever, on a phone whose first backup found none) does not lead to a planned backup; the next backup of any type takes it, as today.
3. After a planned backup has failed for good, the same messages get no second one from the look for 24 hours. The trigger, the regular backup and "Backup" are not bound by this.
4. Auto backup switched off and on again within those 24 hours cancels the planned backup, and the look does not plan it again. With a regular schedule the switch itself starts a backup; with "Never" the message waits for the next trigger, a tap or the end of the 24 hours.
5. If Android ends or freezes the process during the look, either the `INCOMING` is already stored or the next start looks again (AC-12).
6. An MMS or call that the converter drops (outside the group, a call type switched off) costs a planned backup that logs in and uploads nothing, at most once in 24 hours while it stays the newest of its kind (AC-7).
7. A restored call that is newer than the call watermark counts as waiting (with "after call" on), because a restore raises no watermark for calls (`service/RestoreWorker.kt:543-564`). The planned backup uploads it again, as any backup does today. Nothing is lost; the mailbox holds that call twice.

## Weighed and not chosen

- **Looking only after an exit with reason 10:** fewer queries, but it copies an internal rule of the library and does not cover a restart.
- **A plain "newest date above the watermark" test:** one row per kind, but it misses late SMS and plans a backup at every start for drafts, for SMS outside the group and for what the record holds.
- **The look as a WorkManager worker:** Android would keep the process for it, but each start would write to WorkManager's database and add a unique name.
- **No bound in time, "once per message for ever":** with "Never" a message that failed once would wait for the next SMS without a limit, which is the bug.

## Contract sentences that change (change record before the code)

`sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md`, lines at `19531d7c`:

| Line | Sentence today | Why |
|---|---|---|
| 303 (INV-1) | "Enqueuing a job kind that is already pending MUST replace it" | The new operation keeps it |
| 306 (INV-4) | "Known gap: the first change after the app was swiped away can pass without a backup, until a further change or another backup (seen on an emulator with Android 16; BUG-062)." | Closed, with the limits above |
| 306 and 308 | "The content trigger is the one incoming path (v4…" | The look is a second one, for messages already there |
| 195 (table) | `INCOMING` … "`REPLACE`" … "`scheduleIncoming()`, called by the content-trigger worker" | Second caller, with `KEEP` |
| 477-478 | "scheduleIncoming() is its only builder. There is no second incoming path (v4)." | As above |
| 51, 56 | The lists of consumers and callers: `App` (`cancelAll`, `scheduleRegular`, `scheduleContentTrigger` and … `cancelWaitingAutomatic`) | `App` gains the new call |
| 62-138, 140 | The operations of the port | One more: eleven become twelve |
| 499 | "the javadoc names eleven operations and contract version 5" | Twelve; the port is edited here |
| 96 and 352 (Rule 4) | "starts no separate boot backup" | Stays true of `scheduleBootup()`; needs the sentence that the look also runs after a restart and plans a backup only if a message waits (Record 111) |
| 365 (the notice after a day of failures), limit (1) | "Backups that never start are not reported (… the schedule "Never" without new messages …)" | Under "Never" the look can start a backup without a new message, at most once in 24 hours for the same ones. New sentence: an `INCOMING` that the look planned counts like any other |

**Stays true, to be checked:** line 354, "Starting the process or opening the main screen does not emit the event." **New text needed:** the look's gates, counted kinds, bound and limits. **Follows:** `sdlc/artifacts/design/modernization/DES-MODERNIZATION-005-workmanager-scheduler-design.md`, the port's operations (`:95`, `:109`, `:457`) and a test row beside `:392`.

## Working assumptions

Neither blocks. Both stand by ruling 254 and are named to the product owner at the close.

| # | Question | Working assumption |
|---|---|---|
| WA-1 | You can back up calls without "after call". Should a waiting call then also lead to a backup at the app's start? | **No.** With "after call" off you chose that a call starts no backup; it goes with the next one |
| WA-3 | A message that cannot be backed up stays waiting. How often may the app's start try it? | **At most once in 24 hours** for the same messages; a new message is not held up by it |

## Scope Concerns

1. **BUG-043, item 1, is eased and not cured.** When the settings say "on" and nothing is registered, each start of the app now plans a backup for what waits, once a login is stored. But nothing starts the app when a message arrives, so between two openings nothing happens. BUG-048 registers the two entries at a start only when that start has lifted the "encryption failed" mark; it does not help a phone that was moved. Registering in general needs the owner's answer to that record's Q-1, a rule for the boot path and care for a waiting trigger, and it changes other rules of the contract. BUG-043 stays open with its criteria (ruling 254).
2. **More failures can be counted.** With the regular schedule "Never", a failing `INCOMING` planned by the look counts towards the notice after a day of failures (U-089) and can end in it. This follows from that story's rule and is wanted; the sentence is in the contract list above (line 365).
3. **U-091** adds an end part that also starts in `App.onCreate`, acts only while the app holds the SMS role, and can end the process. Neither waits for the other; AC-12 covers the end of the process.
4. **BUG-046's cure,** when built, changes what lies above the watermark. AC-4's test then has to be run against it.
5. **BUG-062, second item** (a ready job not started) stays with that record.

## Verification Steps

1. Record the start commit and the `@Test` count; run the gates.
2. Write the tests of AC-1 to AC-10, AC-12 and IC-1 first, against a look that does nothing; compare each result with its label.
3. Build in three parts, tests after each: the port's operation; the question to the store; the look with its bound and its call in `App`.
4. Put in F-1 to F-16 one at a time; record which test fails.
5. Gates again; read the production diff for IC-2 to IC-4.
6. Device: D-1 to D-5, after the reviews.

**How this story meets BUG-062:** its AC-1 is AC-1, D-1; AC-2 is AC-1, D-2; AC-3 is AC-5; AC-4 is AC-6, D-4; AC-5 is AC-7; AC-6 is AC-3, AC-5, AC-8; AC-7 is D-1, D-2; AC-8 is AC-11; IC-1 is IC-5.

## Platform Work Breakdown

| Platform | Scope | Agent |
|----------|-------|-------|
| Android (Kotlin and Java, WorkManager, Robolectric) | AC-1 to AC-12, IC-1 to IC-4 | Developer |
| Contract and design text | The change record, before the code; IC-5 | Orchestrator, Artifact Librarian |
| Device | D-1 to D-5 | Orchestrator |

## Technical Context

- `App` is created in every Robolectric test. Auto backup is off by default (`preferences/Defaults.java:11`), so step 1 on the main thread keeps the look out of the existing tests. A gate that is read later, on another thread, would make them depend on timing.
- `KEEP` does not keep a `BLOCKED` entry. No production code makes a blocked `INCOMING`; the reading of the states covers it anyway.
- At the start of a process an `INCOMING` left as `RUNNING` is put back to `ENQUEUED` by the library's check (`ForceStopRunnable.java:323-337`), so it reads the store anew and takes the waiting message.
- `BackupItemsFetcher.getItemsForDataType` cannot serve as the look's question unchanged: without a marker it seeds the record (`:122-135`).
- The unit tests run at API 29, where the library's check uses an alarm and not the exit reasons. The cause of BUG-062 therefore shows on the device only; the unit tests show the look.

## Supporting Documentation

- BUG-062 with its addendum; BUG-048, AC-2; BUG-043, item 1; BUG-046; BUG-052; BUG-053; BUG-054.
- `sdlc/artifacts/build/sprints/sprint-025/U-073/evidence/IC8-emulator.txt`, "Beside the plan".
- Decision appendix `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md`, Records 26, 110 and 111; rulings 253 to 255.
- REQ-MODERNIZATION-005, criterion 3; REQ-MODERNIZATION-020 (the look-back; unchanged).

## Integration Contract References

CNTR-MODERNIZATION-004 v9: INV-1, INV-4, Rules 4, 4a, 4b, 5 and 9, the table of unique names. This story does not edit it.

## Implementation Notes
<!-- Added by agents during build -->

**Orchestrator note, 2026-12-27: the product owner's answers and ruling 254 (Record 111).** 
- **WA-2, answered by the product owner:** the look may run after a restart of the phone too, and plans a backup only if a message waits. This replaces, for that case alone, the answer of 2026-12-22 ("Just resume the schedule"; Record 26): with nothing waiting, a restart still starts nothing.
- **WA-1 and WA-3:** the working assumptions stand (a waiting call does not count when "after call" is off; at most one planned backup in 24 hours for the same waiting messages). They are named to the product owner at the close.
- **WA-4:** BUG-043, item 1, stays out and keeps its record.
- **For the planner (U-091's SC-4):** the process may end about a second after a start that gives the SMS role back; what the look has planned by then must be kept by WorkManager, or be planned at the next start.

**Ruling 255 (orchestrator), 2026-12-27, on the review of the four stories (two FAILs: one Blocker each in U-090 and U-091; ten Shoulds):** all Blockers and Shoulds are taken into the stories before their plans. For this story: S-9 (the note of what was planned is written only after WorkManager has stored the request) and S-10 (wherever the process ends during the look, an `INCOMING` is stored or the next start plans one), C-12 to C-15.

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

**Read:** all code, contract and library lines named above. **Run:** nothing for this story, apart from the count of `@Test` (1225). **Seen earlier by the orchestrator:** the lost trigger, twice (BUG-062).

**Not verified:**
1. The 500 ms and five queries are targets set here, not measurements.
2. BUG-062's third table row and the loss of the note at a restart: read or reasoned, not seen; D-2 and D-5 show them.
3. That Android lets the process live long enough for the look after a job was stopped or a broadcast has ended (limit 5, AC-12).
4. That an MMS alone does not set off the trigger on `content://sms`. If so, the look is the first thing besides the regular backup that notices one.
5. What BUG-048, U-090 and U-091 leave in `App.java` and the restore worker; all three are unbuilt. The line numbers in `App.java` and `CredentialMigrationGate.java` are to be read again at the start.
6. How often the owner swipes the app away, and whether the owner's phone records it as the emulator does.
