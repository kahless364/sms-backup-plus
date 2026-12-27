---
type: bug
status: ready
artifact_type: bug
severity: medium
priority: medium
complexity: medium
parallel_eligible: true
iteration: 1
requirements: []
design_docs: []
integration_contracts: []
dependencies: []
related_items: []
platforms: []
tags: []
id: BUG-043
title: Automatic backup can be switched on in the settings while no working backup is registered, after a move to a new phone or when a registered entry has failed, and nothing tells the user
domain: build
origin: code-review
updated_at: '2026-12-23T20:17:07.579Z'
---

# BUG-043: Automatic backup can be switched on in the settings while no working backup is registered, after a move to a new phone or when a registered entry has failed, and nothing tells the user

## Description

From two reviews of story U-076: the security review (finding SR-1, item 1) and the code review (finding R-2, item 2). Both findings were made by reading. This record read the code again and **also ran nothing**. The two items share one symptom: the settings say "on", no automatic backup runs, and the app shows no sign of it.

**State of the code described:** as of story U-076's change, which was not yet committed when this was written. `WorkManagerScheduler.kt` is blob `bc397dda…`, `BackupScheduler.java` is blob `bbb2945f…`. All other app files are those of HEAD (`ed66d4b4`). In the paths below, `…` stands for `app/src/main/java/com/zegoggles/smssync`.

**Words used here.** *Regular backup*: the periodic entry `REGULAR`. *Incoming trigger*: the periodic entry `CONTENT_TRIGGER`, which watches for new messages and starts the delayed incoming backup. *Settings event*: `SyncEvent.AutoBackupSettingsChanged`. *Read*: read in the code or the library. *Inferred*: follows from what was read, not run. *Recalled*: platform knowledge, not looked up.

### Item 1: a plain start of the app registers nothing (SR-1)

**Every call of the scheduler that concerns automatic backup** (read, search over `app/src/main`):

| Event | Place | What is called |
|-------|-------|----------------|
| The app starts | `…/App.java:169-294` | **Nothing.** It switches the receivers on or off (`:258`) and starts listening for the settings event (`:281-293`) |
| Settings event | `…/App.java:290`, `:373-385` | `cancelAll()`; then, with auto backup on, `scheduleRegular()`, and `scheduleContentTrigger()` if the incoming delay is above 0 |
| Restart of the phone | `…/receiver/BootReceiver.java:33` | `scheduleBootup()`: the regular backup only |
| The incoming trigger fires | `…/worker/BackupTriggerWorker.kt:68` | `scheduleIncoming()` |
| An SMS arrives | `…/receiver/SmsBroadcastReceiver.java:60` | `scheduleIncoming()`, but **this receiver is never given its broadcast** (contract CNTR-MODERNIZATION-004, line 50; BUG-023), and story U-077 deletes it |
| A manual backup ends | – | Nothing. No worker registers automatic backups |

**What sends the settings event** (read; CR-018, section E-4, has the same list): a change of auto backup (`…/activity/fragments/MainSettings.java:71`), of either schedule, "Require Wifi" or the old-scheduler switch (`AutoBackupSettings.java:19-24`), of SMS or MMS backup or "after call" (`AdvancedSettings.java:172`, `:293`); the call-log permission granted in the settings (`:205`); and an app update (`…/receiver/PackageReplacedReceiver.java:24-25`).

**Setting up the account does not send it.** Saving the mail password only stores it (`AdvancedSettings.java:391-393`). A Google sign-in sends `AccountAdded` (`…/activity/MainActivity.java:337`, `:486`), which only refreshes the settings screen (`MainSettings.java:75-77`). So the one thing the owner must do on a new phone, enter the login again, does not start automatic backups.

**What is registered after each sequence** (auto backup on, both schedules set, credential store healthy unless stated; from the code, not run):

| Sequence | Regular backup | Incoming trigger | How long the gap lasts |
|----------|----------------|------------------|------------------------|
| (a) Fresh install, account set up, auto backup switched on | Yes, at the switch | Yes, at the switch | No gap. Auto backup is off by default (`…/preferences/Defaults.java:11`), so the switch must be used |
| (b) Data restored from a cloud backup, app opened, login entered | **No** | **No** | No limit: until a settings event or a restart |
| (c) Direct transfer, Android 11 and older | **No** | **No** | As (b) |
| (c) Direct transfer, Android 12 and later | **No** | **No** | Longer: BUG-042, item 2, blocks every registration, also after a restart |
| (d) App data cleared and set up again | Yes, at the switch | Yes, at the switch | No gap: the switch is off again and must be used |
| (e) Restart after (b), or (c) on Android 11 and older | **Yes**, first run about 60 s later | **No** | The trigger: until a settings event |
| (f) App update, also after (b) | Yes | Yes | Ends the gap |
| (g) A settings event or app update while the "encryption failed" flag is set, which clears later | **No** | **No** | As (b): until the next settings event or restart |

- **What arrives in (b) and (c):** the default preferences, with the auto-backup switch, the schedules and the watermarks. WorkManager's database never arrives. BUG-042, item 1, has the table of files.
- **(e) with the regular schedule "Never":** the restart registers nothing (`WorkManagerScheduler.kt:287-292`), so nothing runs at all until a settings event.
- **(e) in general:** messages are then backed up at the regular interval (2 hours by default) instead of shortly after they arrive.
- **(g) is not in the reviews.** `App.rescheduleJobs()` calls `cancelAll()` before the scheduler looks at the flag (`App.java:374`, `:377`; `WorkManagerScheduler.kt:186-189`). The old registrations are cancelled and new ones refused. When the flag clears at a later start, nothing registers them again.
- **(f) and normal restarts were observed** on the Android 16 virtual device in U-076's check, on a phone that already had registrations: an update registered both entries, and a restart kept the incoming trigger (`evidence/AC21-log.txt`, `evidence/AC21-db-iii-boot.txt`). (b), (c), (e) and (g) were not observed.

**What U-076 changed.** Before, a restart registered one single backup and no lasting one (BUG-027). Now it registers the regular backup for good. The incoming trigger was not registered by a restart before and still is not. The app start did nothing before either; the original app's `App.java` (branch `master`) did not schedule at its start.

**What the user sees** (read): the box "Auto backup" is ticked and the line below it shows the schedule (`MainSettings.java:98-106`, `:125-152`). Both come from the preferences alone. The main screen follows only work started from the screen (`…/activity/MainViewModel.kt:146`, `:184`). **There is no sign that nothing is registered.** The only hint is that the date under "Last item backed up" does not move.

**Is it safe to register at every start of the app?** The findings a later plan needs; no fix is chosen here.

- **The contract neither requires nor forbids it.** CNTR-MODERNIZATION-004 (v5) binds the boot path (Rule 4, line 342) and the switch-off (Rule 4b, line 344). Its caller note (line 50) describes who calls today. Rule 4b states as a fact that "Starting the process or opening the main screen does not emit the event". INV-4 (line 300) says that an SMS change "MUST trigger backup", which is not met during the gap.
- **Sending the settings event at every start is not harmless** (inferred): `cancelAll()` stops a running regular backup, and the new registration has no first delay, so each start would begin a backup. It would also make the sentence of Rule 4b false.
- **`scheduleRegular()` alone fits the contract:** a registration that has run keeps its id and its schedule (lines 66-76, 81-91). For one that has not run yet, it drops the 60 s boot delay.
- **Open risk when a job itself starts the process** (inferred from WorkManager 2.9.1 and 2.12.0). The update would be queued before the job is reported to WorkManager. For an entry that is not yet known as running, the update cancels the system's job and schedules a new one. A due regular backup should then simply run. For the incoming trigger it is **not established** whether the message that fired the old job is lost.
- **The "encryption failed" flag is refreshed on a background thread** during the start (`App.java:201-218`). A registration made in `onCreate` can still read the old value.
- **Without a login,** a regular backup registered at the first start would run at once and find no account. What that run does was not traced.

### Item 2: a regular backup in state `FAILED` is not repaired (R-2)

**What the app does with such an entry** (read; WorkManager 2.9.1 class files):

| Path | Effect on a `FAILED` periodic entry |
|------|--------------------------------------|
| `cancelAll()`, `cancelRegular()` | None: cancelling skips finished entries |
| `scheduleRegular()`, `scheduleBootup()` | None: the update answers "not applied" and reports success. The fallback acts only on a failure (`WorkManagerScheduler.kt:334-335`), so it does not run. The log says "registered REGULAR (UPDATE)" (`:317`) |
| Settings event, app update | Both of the above, so none |

A `FAILED` entry never runs again. It goes away only when WorkManager tidies its database. That happens when the database is opened, normally once per process, and only if the entry's last enqueue time is more than one day back. The **next** boot or settings event then registers a new one. A settings event in the same process does not help, and an app update that cures the cause does not repair an entry that is younger than a day.

**How a periodic entry gets there:**

- **Not by a failed backup.** When a periodic worker returns failure, WorkManager resets the entry for its next period (read; the contract says so at line 352).
- **When WorkManager cannot create the worker** (read, 2.9.1): the app's worker factory does not know the class, and the attempt by reflection fails too. For this app that means a defective build, for example a worker without its generated factory (the case named in BUG-023), or a stored class name that no longer exists.
- **An error thrown while the app's factory builds the worker is different in 2.9.1:** it is not caught there. Inferred: the process ends and the entry is not marked `FAILED`. **In WorkManager 2.12.0 the same error is caught and the entry becomes `FAILED`** (read in its sources). Story U-073 brings that version, so this state becomes easier to reach.

**Other records that could lead there: none found.** BUG-030 (the attempt cap) returns a failure, which only costs one interval. BUG-032 and BUG-033 concern runs that start and end normally or end in a failure. BUG-034 is a translation. BUG-035 concerns manual backups and cursors, and BUG-036 the restore, which has its own one-time entry.

**The incoming trigger has the same weakness** (read). It is registered with the same kind of update (`WorkManagerScheduler.kt:234-239`), and its result is not looked at at all. A `FAILED` trigger stops all incoming backups in the same silent way. The review names only the regular backup.

**How a user would notice:** as in item 1, not at all. WorkManager writes one error line, "Could not create Worker", when it happens.

**Known before:** U-076's plan states it as a limitation (section 8.5) and its contract verification notes it (O-5). No limit in the contract names it. It is older than U-076.

## Steps to Reproduce

Derived from the code. **None was run.**

**Item 1**

1. On a phone or virtual device, set up an account, make one backup, switch auto backup on.
2. Bring the app's data to a freshly installed app by a cloud backup restore. Do not restart afterwards.
3. Open the app and enter the login again. Touch no other setting.
4. Look at the settings: auto backup is on, with its schedule. Look at the app's scheduled jobs: expected from the code, neither the regular backup nor the incoming trigger.
5. Restart the phone and look again: expected, the regular backup only.

**Item 2** (test harness; no normal use leads there)

1. Register, under the name `REGULAR`, a periodic entry whose worker class cannot be created, and let it become due. Expected: state `FAILED`.
2. Call `cancelAll()` and then `scheduleRegular()`.
3. Expected from the code: the entry is still `FAILED`, no other entry exists, and the log says "registered REGULAR (UPDATE)".

## Expected Behavior

1. When auto backup is on and the app can back up, the automatic backups that the settings show are registered, however the settings came to the phone.
2. An entry that can never run again does not block a new registration, and the log does not call it registered.

## Actual Behavior

1. After a move to a new phone nothing is registered until a restart (regular backup only), a changed backup setting or an app update (both).
2. A `FAILED` entry stays, is reported as registered, and blocks the regular backup for at least a day.

## Evidence

- `sdlc/artifacts/build/sprints/sprint-025/U-076/review-security.md`, SR-1; `review-code.md`, R-2; `plan.md`, sections 1 (L2, L3, L5, L6), 2.4 (item 10) and 8.5; `contract-verification.md`, O-5 (same folder; the reviews were uncommitted when this was written).
- Code: lines as named above. The two scheduler files were read as text rebuilt from HEAD with the story's edit tool, outside the repository; both blob ids matched.
- WorkManager 2.9.1 class files, read with `javap`: `WorkerUpdater`, `WorkerWrapper` (`runWorker`, `handleResult`, `setFailedAndResolve`), `WorkerFactory`, `CancelWorkRunnable`, `CleanupCallback`, `WorkDatabaseKt`. The 2.12.0 sources: `WorkerUpdater.kt:46-116`, `WorkerWrapper.kt:286-303`, `WorkDatabase.kt:185-202`, `SystemJobScheduler.java:233-245`.
- CNTR-MODERNIZATION-004, v5: lines 50, 66-76, 81-91, 300, 342-344, 352.
- **Tests:** a text search finds no test that calls `App`'s settings handler or checks what an app start registers. U-076's 32 new tests cover an absent, a waiting, a cancelled and a succeeded entry, not a `FAILED` one.

## Acceptance Criteria

"Registered" means: exactly one unfinished periodic entry under the name. "Both" means `REGULAR` and `CONTENT_TRIGGER`.

**Item 1**

- [ ] AC-1: given preferences with auto backup on, a positive regular schedule and an incoming delay above 0, a stored login, a healthy credential store and an empty WorkManager database, when the app has been opened (at the moment **Q-1** decides), then both are registered without a settings change, an app update or a restart. A test proves it and fails on today's code.
- [ ] AC-2: given the same state and only a restart, then both are registered. With the regular schedule "Never", only `CONTENT_TRIGGER` is. A test proves it and fails on today's code.
- [ ] AC-3: given both registered and the regular backup having run once, when the app starts again, then the ids, the period count and the next run time are unchanged and no backup is started. A regular backup that is running is not stopped.
- [ ] AC-4: when the incoming trigger's own job starts the app's process, the message that fired it still leads to an incoming backup; when the regular backup's job does, that backup runs. Shown on a device or virtual device; the record names the means.
- [ ] AC-5: an app start registers nothing that is switched off: neither with auto backup off, no `REGULAR` with the schedule "Never", no `CONTENT_TRIGGER` with the incoming delay "Never".
- [ ] AC-6: while the "encryption failed" flag is set, an app start registers nothing. In sequence (g), once the flag has cleared, both are registered again at the moment of AC-1. A test proves it and fails on today's code.
- [ ] AC-7: given a restored watermark and SMS record, one SMS older than the look-back window and one SMS newer than the watermark that arrived during the gap, then the first automatic backup uploads the newer one exactly once and the older one not at all.
- [ ] AC-8: what the settings show when auto backup is on and nothing is registered follows **Q-2**. If the answer is "nothing", the criterion is met by recording it.
- [ ] AC-9: sequence (b) is run once on a device or virtual device with the platform's backup tool, and both entries are read in WorkManager's database after the app was opened and the login entered.

**Item 2**

- [ ] AC-10: given a `FAILED` periodic entry under `REGULAR`, when `scheduleRegular()` runs, and in a second test `scheduleBootup()`, then the regular backup is registered under a new id. Both tests fail on today's code.
- [ ] AC-11: the same holds for `CONTENT_TRIGGER` and `scheduleContentTrigger()`.
- [ ] AC-12: a `FAILED` entry is not replaced while a gate is closed (auto backup off, "Never", "encryption failed" flag); one test per gate.
- [ ] AC-13: when an update was not applied, the log says so in one warning that holds no personal data.
- [ ] AC-14: if the new entry fails too, each call of the scheduler makes at most one new registration; there is no loop.

**Item 3 (added 2026-12-23; see the note "Item 3" below)**

- [ ] AC-16: given the regular schedule set to "Never" (or auto backup switched off) while a repair after a failed in-place update is under way, when the repair's registration has completed, then no regular backup is registered: the repair reads its gates once more after its registration and cancels what it registered if a gate is closed. A test drives the order "gate read as open, setting changed, registration" and fails on today's code. The known-limit sentence that story U-083's close adds to Rule 4a of CNTR-MODERNIZATION-004 is removed by this record's change record.

**Both**

- [ ] AC-15: existing tests, U-076's 32 included, pass unchanged except where a criterion above, with its change record, names a change. No coverage floor is lowered.

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: CNTR-MODERNIZATION-004 says, by a change record, which event registers what: the app start (if chosen), the incoming trigger on the boot path, and what happens to a `FAILED` entry. Rule 4b's sentence on the start of the process stays true or is changed with it.
- [ ] IC-2: a search over `app/src/main` lists every caller of `scheduleRegular`, `scheduleBootup` and `scheduleContentTrigger`, and the contract's caller note names the same ones.

## Impact Analysis

- **Who is hit, item 1:** the owner when moving to a new phone, or when reinstalling, if Android then restores the app's data (recalled). Also sequence (g).
- **What is lost: no SMS that stays on the phone.** The backup takes messages newer than the stored watermark (`…/service/BackupQueryBuilder.java:104-117`), and the watermark moves only after the server has confirmed the upload (`…/service/BackupWorker.kt:434-443`). The first backup after the gap, manual or automatic, therefore takes everything that arrived meanwhile. **What can be lost:** a message deleted during the gap, or the phone itself lost before the next backup.
- **A manual backup works during the gap** and catches up, but registers nothing.
- **Who is hit, item 2:** nobody in normal use with 2.9.1. It needs a defective build; with 2.12.0 also an error while the worker is built.
- **Layers:** `App`, the scheduler and its port text, the boot path; the settings screen if Q-2 asks for a sign. Contract as in IC-1.
- **Severity stays medium.** Item 1 is silent, has no time limit, and falls on the day a phone is replaced, when a backup matters most. It is not higher, because no message on the phone is lost, a manual backup works and a restart brings the regular backup back. Item 2 alone would be low.

## Suggested Approach

Advisory; nothing is decided.

- **Item 1, places that could register:** the app start, with an in-place update of each entry and never through the settings event; the moment a login is stored; opening the main screen, which avoids the case that a job starts the process. A check that registers only what is missing would avoid touching healthy entries, but must not block the main thread.
- **Item 1, boot path:** register the incoming trigger there too, under the same condition as `App.java:381`.
- **Sequence (g):** ask for the flag before cancelling, or register again when the flag clears.
- **Item 2:** look at the state of the entry after the update has reported success, or at the update's own answer, and use the existing fallback, which deletes every entry under the name (U-076's plan, L5).

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `…/App.java:169-294`, `:373-385` | A start registers nothing; a settings event cancels before the flag is read | Depends on Q-1; order in (g) |
| `…/scheduler/WorkManagerScheduler.kt:263-274` | The boot path registers the regular backup only | Also the incoming trigger |
| `…/scheduler/WorkManagerScheduler.kt:234-242`, `:309-355` | "Not applied" counts as registered | A `FAILED` entry is replaced |
| `…/scheduler/BackupScheduler.java` | Port text for the boot path | Follows the contract |
| `…/activity/fragments/MainSettings.java:98-152` | Shows the preferences only | Only if Q-2 asks for it |

## Existing Behavior to Preserve

- A restart keeps a registered regular backup, with its schedule once it has run, and does not stop a running one (contract, Rule 4; U-076).
- "Never" registers no regular backup and cancels an existing one (Rule 4a; BUG-026).
- With the "encryption failed" flag set, nothing is registered (U-054).
- A one-time entry left under `REGULAR` by an earlier build is replaced once, after the gates were read again (U-076).
- One unfinished entry per name (INV-1); the incoming trigger starts a delayed backup, never a direct one (INV-4).
- Switching auto backup off cancels what waits and lets a running backup finish (Rule 4b; story U-083).
- Nothing the old phone had backed up is uploaded again (REQ-MODERNIZATION-020, AC-19).

## Verification Steps

1. AC-1 to AC-3, AC-5 to AC-7: unit tests with WorkManager's test library, as in `WorkManagerSchedulerRegularBootTest`. AC-1, AC-3 and AC-5 need a test that goes through `App`.
2. AC-10 to AC-14: seed a `FAILED` entry with a worker class that cannot be created. That the harness reaches this state was not tried.
3. AC-4 and AC-9: a device check, reading WorkManager's database as in U-076's plan, section 9. The harness runs tasks at once, so it cannot show the order that AC-4 is about.

## Root Cause Analysis

Item 1: registration is tied to events (a changed setting, an update, a restart) on the assumption that WorkManager's database lives as long as the preferences. A backup restore breaks that assumption: the preferences travel, the database does not. Item 2: U-076's fallback asks whether the update failed, and WorkManager does not call "not applied" a failure.

## Technical Context

- The first run of a new regular registration has no delay on the settings path and 60 s on the boot path (`WorkManagerScheduler.kt:104`, `:194`, `:273`).
- The settings event is not stored for later listeners (`…/service/state/FlowSyncStateRepository.kt:39-43`).
- Both receivers are enabled in the manifest, and `App` sets them to the auto-backup setting at each start.
- The restart broadcast is not sent to an app that has never been opened since its installation (recalled; BUG-027 says the same).

## Supporting Documentation

- CNTR-MODERNIZATION-004, v5; CR-017; CR-018, section E-4; DES-MODERNIZATION-005; REQ-MODERNIZATION-020, AC-19.
- BUG-042 (what travels, and the credentials file that blocks the app), BUG-040 (the leftover restore position), BUG-027 and BUG-026 (fixed by U-076), BUG-023 (the incoming path), BUG-030, BUG-032, BUG-033 (the reverse case: switched off, but still registered).
- Stories U-073, U-075, U-076, U-077, U-081, U-083, U-086.

## Implementation Notes
<!-- Added by agents during build -->

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

### Item 3: a regular backup registered although the schedule says "Never" (SR-2; added by the orchestrator on 2026-12-23, ruling 171)

Story U-083's plan (Amendment A2, scope concern SC-8) and its contract verification of 2026-12-23 looked at security finding SR-2 of story U-076 again. When an in-place update of the regular backup fails (a database error), the scheduler reads its gates and then registers the backup anew. A change of the setting that lands between that reading and the registration is overtaken: its cancel comes first, the registration after it.

- **With auto backup switched off:** closed by story U-083. The entry stays registered, but every run it starts ends at once, with one log line and nothing uploaded.
- **With the regular schedule set to "Never":** open. A regular backup stays registered at the old interval and runs, although the settings say "Never", until the next restart, app update or change of an automatic-backup setting. This breaks Rule 4a of CNTR-MODERNIZATION-004 ("MUST register no regular backup when `getRegularTimeoutSecs() <= 0`"). The fault is in the registration path that story U-076 committed; U-083's criterion AC-14 protects that path, so U-083 does not change it.
- **How likely:** it needs a failed update and a change of the setting within the same moment. Found by reading; never observed.
- **The change, as U-083's plan describes it (section 2.2, Q6):** the repair reads its gates once more after its registration and cancels what it registered if a gate is closed. U-076's optional log change (its security finding SR-6: the fallback's warning prints the library's exception text) lies in the same lines and can be taken with it (U-083's SC-11).
- **Until then** the contract carries a known-limit sentence in Rule 4a, added at U-083's close. Criterion AC-16.

### Two other findings of the security review: not items here

- **SR-2** (a cancel that lands between the fallback's check and its registration is overtaken): since 2026-12-23 this is Item 3 above, with criterion AC-16.
- **SR-3** (the "encryption failed" flag is read when work is registered, not when it runs): BUG-032, item 3 and its AC-3, cover exactly this.

### Seen while reading, not part of either item

Switching the backup of the call log on or off does not send the settings event when the permission is already granted (`AdvancedSettings.java:172-179`). A registered incoming trigger then keeps watching, or not watching, the call log until the next settings event. Read only.

### Questions for the product owner

- **Q-1:** after you move to a new phone and have entered your login, should automatic backups start by themselves, or should the app ask you first?
- **Q-2:** should the settings show when auto backup is on but nothing is scheduled? If the app repairs this by itself, you would rarely see it.

### Scope concerns

- **For the owner:** Q-1 and Q-2. BUG-032, item 4, has a related open question: whether a failed automatic backup should be shown.
- **For the orchestrator:**
  1. Both items need a change record for CNTR-MODERNIZATION-004 (IC-1).
  2. Sequence (g) and the `FAILED` incoming trigger go beyond the two findings. They are included because they have the same cause and the same places in the code.
  3. **Story U-073 makes item 2 easier to reach** (WorkManager 2.12.0). Its hand-over text should name this.
  4. For a direct transfer to Android 12 and later, item 1 has no effect before BUG-042, item 2, is fixed.
  5. Registering at every start would also bring the fallback of security finding SR-7 to every start; the review relies on it not running there.
  6. The call-log switch (above) has no home.

### Where the record could go (proposal, not decided)

- **A story of its own for both items, after story U-083 and, for item 2, before or together with U-073.** Both items change the same registration code and the same contract.
- **Not in U-083 as written:** its AC-14 says that the bodies of the `schedule…` methods and U-076's registration path do not change.
- **Not in U-081:** its AC-11 limits it to the two workers and one new file.
- **BUG-033 could join:** it concerns the same settings event and the same screen, in the other direction.
- **Not in BUG-042's story,** which concerns backup rules and the credential store. The device check of AC-9 could share its set-up.

### Not verified

- Nothing was run: no restore, transfer, restart, `FAILED` entry or app start was made for this record.
- That Android restores the app's data before its first start, and restores it on a reinstall.
- What a regular backup does when no login is stored.
- The order of events when a job starts the process, and whether a pending message is lost when the incoming trigger is updated at that moment.
- That a worker-factory error in 2.9.1 ends the process; only the missing catch was read.
- When exactly WorkManager opens its database in a new process, and so whether the tidying comes before the registration of the same start.
- Whether any phone of the owner has ever been in one of these states.

### Addendum of 2026-12-27 (from the close of BUG-048)

One more way into the state of item 1, very narrow: the start that lifts the mark of an unavailable store ends (the process is killed) after the mark has gone and before WorkManager has stored the new registrations. If the entries were cancelled in the same start by an app update, none is registered until the next settings change, app update or, for the regular backup only, restart (CNTR-MODERNIZATION-003, "After it has gone").
