---
type: bug
status: ready
artifact_type: bug
severity: medium
priority: medium
complexity: medium
parallel_eligible: true
iteration: 1
requirements:
  - REQ-MODERNIZATION-013
design_docs: []
integration_contracts: []
dependencies: []
related_items:
  - BUG-018
  - BUG-030
  - BUG-036
  - U-016
  - U-067
  - U-074
  - U-081
  - CNTR-MODERNIZATION-004
platforms: []
tags:
  - restore
  - default-sms-role
  - process-kill
  - checkpoint
  - silent-failure
id: BUG-040
title: After a restore the system kills the app when it gives the SMS role back, and a restore can resume from a leftover checkpoint and silently skip messages
domain: build
origin: qa
updated_at: '2026-12-23T16:32:52.605Z'
---

# BUG-040: After a restore the system kills the app when it gives the SMS role back, and a restore can resume from a leftover checkpoint and silently skip messages

## Description

Two findings of the device run of story U-071's final build on the Android 16 virtual device (2026-12-23): a manual backup that uploaded one SMS and a manual restore, both ending with success. Story U-071 changed no app source, so both are behaviour of the app as it is, not of the new toolchain. **The raw log is outside the repository; what `evidence/IC5-devices.txt` quotes is all this record has of it.** Line numbers are those of HEAD. In the paths below, `…` stands for `app/src/main/java/com/zegoggles/smssync`.

### Item 1: the app is killed when it gives the default-SMS role back (F-1)

**Observed:**

- 10:23:19.787 the restore finishes and clears its checkpoint; 10:23:19.793 the worker's result is SUCCESS.
- 10:23:19.794 the app logs "restoring SMS provider null".
- 10:23:20.830 the system removes the app from the SMS role and gives it to the Messages app.
- 10:23:20.835 the system logs "Killing …com.zegoggles.smssync (adj 0): permissions revoked".
- The launcher was in front and `pidof` returned nothing. The default SMS app at the end equals the one before. No dialog was shown.

**Read from the code:**

- The hand-back runs when the screen receives a restore state that `isFinished()` and the app holds the role (`…/activity/MainActivity.java:311-314`). On Android 10 and later it disables the SMS-deliver receiver (`…/activity/SmsDefaultRoleHelper.kt:128-131`; `…/compat/SmsReceiver.java:94-99`, with `DONT_KILL_APP`). The flag covers the component change, not what the system does when the role goes.
- **The restore's worker has ended before this, on success and on failure.** The screen's finished state comes from the work's terminal state (`…/activity/MainViewModel.kt:285-293`); the worker never publishes a finished state as progress. So the thread refresh (`…/service/RestoreWorker.kt:333`) and the checkpoint clear (`:342`, a synchronous commit) have run before a success is shown.
- **What is persisted:** the inserted rows; for each restored SMS a committed entry in the backup record before the insert (`…/preferences/DataTypePreferences.java`, `recordRestoredSms`); the raised watermark; the cleared checkpoint.
- **What the user sees and loses (read):** the finished-restore status lives only in memory (`…/service/state/FlowSyncStateRepository.kt:31`), so after the kill the next start shows the initial state. No end-of-restore notification exists; the only notification is the foreground one, which ends with the worker. No count of what was restored is kept. **Inferred:** the user sees the app disappear about a second after the restore ends, and may take it for a crash.
- **"Finished" includes a cancelled restore** (`…/service/state/State.java:86-88`). A cancelled work is terminal for the screen while `doWork` may still be inside a blocking fetch or insert. **Inferred:** cancelling a restore also hands the role back and kills the process, possibly while the worker is still running. WorkManager does not run a cancelled work again. The checkpoint stays (item 2).
- **A second path hands the role back at app start (read):** `SmsDefaultRoleHelper.checkDefaultSmsApp` (`:147-151`), called from `MainActivity.onCreate` (`:160`), gives the role back whenever the app holds it and the in-memory state is not a running restore. In a new process that state is the initial one, whatever WorkManager is doing. Nothing re-observes a running restore (`observeRestoreWork` is called only from `startRestore`). **Inferred, not run:** if the process dies during a restore and the user opens the app while WorkManager is running that restore again, the app drops the role and is killed with the restore under way; the next run has no role. What the SMS provider does with an insert from an app that does not hold the role is not verified; if it reports success without storing, the restore would count rows it did not write.
- **Also read:** if the screen is closed during a restore and opened again in the same process, the stored state stays "running" and nothing updates it, so the role is not given back while that process lives.
- **A backup at that moment:** restored rows change the SMS store, so the content trigger can queue an incoming backup during a restore; a running or waiting backup lives in the same process. CNTR-MODERNIZATION-004 (Error Handling, "Process death is not an error") says that work that is not finished is run again by WorkManager after process death. **Inferred:** a waiting backup runs later; a running one is cut off and run again, and an upload that the server accepted before the app recorded it could be sent twice. Whether such a stop counts against the retry cap is the subject of BUG-030 and story U-081.
- **Older than the modernisation:** the disabling of the receiver to give the role back on Android 10 and later came with commit `d028242b` ("Android Q fixes", 2019-10-22), and the helper's comment says "behavior preserved". **Inferred:** the kill is as old as that. No older build was compared, so it is not shown.
- **BUG-018** quotes the same hand-back line and the role removal, and records that "the app process then exited" (its Actual Behavior and Technical Context). It did not record a kill by the system or its reason; it reads the role's return as happening after the exit. **Inferred:** it saw this kill, on the failure path.

**Not established:** which permissions the role's removal revokes, and whether the SMS permissions the user had granted for backups are still there afterwards; this decides whether automatic backups keep working after a restore. Why the process was killed beyond the system's words "permissions revoked". Behaviour below Android 10, where the app sends an intent instead (`SmsDefaultRoleHelper.kt:132-135`).

### Item 2: a restore resumes from a checkpoint left by an earlier restore and leaves messages out (F-2)

**Observed:** "SharedPreferencesCheckpointStore.read(RESTORE) = 4", "resuming from checkpoint=4", counts 6 to 33 of 33, "finished (restored=0, uids=28)". Five of the 33 messages on the server were not examined. Nothing was missing on the device, so nothing was lost. BUG-018 named the possibility from the code. **Where the leftover came from is not established** (probably a device check of 2026-12-22 that cancelled a restore; this is a guess).

**What the checkpoint is (read):**

- A **position in the list fetched by the run**, not a UID and not a count of restored messages: the index of the last item that was inserted (`…/service/RestoreWorker.kt:315-321`, `:480`, `:564`). The next run starts at that index plus one (`:302-308`).
- It is written only after an insert. A message skipped as a duplicate or failed does not move it.
- The value 0 means "none" (`…/service/RestoreCheckpointStore.kt`, `NO_CHECKPOINT`), so a checkpoint of the first item only is ignored.
- One key for all restores, `checkpoint_RESTORE` (`…/service/SharedPreferencesCheckpointStore.kt:91`; `MainViewModel.kt:179-181`). It does not name the account, the folder or the restore settings.

**The order of the list (read):** the SMS folder first, then the call-log folder (`RestoreWorker.kt:241-253`). Within a folder the search result is sorted by UID, newest first (vendored `ImapFolder.search`), and then reversed, so oldest UID first. When the folder holds more than the restore limit, it is instead sorted by sent date, cut to the newest `max` and reversed (`…/mail/BackupImapStore.java`, `getMessages`). The list is fetched anew by every run.

**So the position does not name the same message when the folder changes:**

- messages appended to a folder that is under the limit go to the end: earlier positions hold;
- a message deleted or marked deleted on the server moves every later one down by one;
- with the folder over the limit, each new message pushes the oldest out of the window, and every position moves down;
- with call log restore on, new SMS lengthen the SMS part, which sits before the call-log part.

**How a checkpoint is left behind (read):** it is removed only at the two success returns (`:342`, `:428`). It stays after: a cancel by the user; a second restore request (`REPLACE`, `WorkManagerScheduler.kt`, `scheduleRestore`); a system stop; process death; a `MailException` that asks for a retry (`:194-197`, `:268-272`); the retry cap (`:150-158`); a failed token refresh or login; `illegal_state` or any other failure, BUG-018's thread refresh included (still unguarded at `:634`). BUG-036's case is the opposite: it **clears** the checkpoint and reports success. The role-hand-back kill of item 1 cannot come before the clear on the success path. Nothing else removes it: the app's Reset does not (`Preferences.reset`, `clearLastSyncData`), and only the worker uses the store.

**Intended and stale (read):**

- **Intended:** resumption when WorkManager runs the same request again after process death or a retry (CNTR-MODERNIZATION-004, rule 6 and Error Handling; DES-MODERNIZATION-005, "Durable restore checkpoint").
- **Intended, as written:** keeping it after a cancel "so that a subsequent re-schedule can resume from the same position if desired" (story U-016, AC-7).
- **Stale:** the app never asks whether it is desired. A new restore the user starts, of any age, with another account, folder or setting, uses the same value.

**Cases in which a user does not get a message back. All are derived by reading; none was run.**

| # | Case | Result |
|---|------|--------|
| a | Restore cancelled after N messages; the user deletes one of those N on the phone; new restore | The deleted message is below the checkpoint and is not examined: not restored |
| b | Cancelled or failed restore; then d messages below the checkpoint are deleted on the server; new restore | Up to d messages that were never restored slide below the checkpoint and are skipped |
| c | Folder over the restore limit; d new messages are backed up after the unfinished restore | The window moves by d; up to d not-yet-restored messages are skipped |
| d | SMS and call log restore on; the checkpoint lies in the call-log part; new SMS are backed up | New SMS that fall below the checkpoint are skipped |
| e | Another account or folder is set before the next restore | Its first messages are skipped, although none was ever restored |
| f | The list is now no longer than the checkpoint plus one | No message is examined; the restore reports success with 0 restored |
| g | All SMS removed from the phone after an unfinished restore (app data kept); new restore | The first ones are missing |
| h | **Inferred:** `restore_checkpoints` is not excluded from Android's backup of app data (`app/src/main/res/xml/backup_descriptor.xml` excludes two other files; `AndroidManifest.xml:81-82`), so a leftover could travel to a new phone | The first restore there would skip messages that are not on the phone. Not tested |

**What limits the harm:** a restore that ends with success clears the checkpoint, so the restore after it examines everything, and the duplicate checks keep it from inserting anything twice. The user is not told that a second restore is needed.

## Steps to Reproduce

**Item 1** (observed; Android 10 or later):

1. Configure an account whose backup folder holds messages; the app is not the default SMS app.
2. Start a restore and accept "Set as default".
3. Wait for the end. Observe: about a second later the app leaves the screen and its process is gone.

**Item 2** (derived, not run; case a):

1. Three or more SMS are in the backup folder and missing on the phone; folder under the restore limit.
2. Start a restore and cancel it after at least two were inserted (with one, the checkpoint is 0 and is ignored). With few messages the window is short.
3. Delete the first restored SMS on the phone.
4. Start a new restore. Observe: "resuming from checkpoint=…", and the deleted SMS does not come back.

## Expected Behavior

1. A restore ends in a way the user can see and understand. The app gives the role back without appearing to crash, and without cutting off work that is running. Which way, is the product owner's decision.
2. A restore that the user starts gives back every message of the folder that the settings select and that is not on the phone. Resuming an interrupted run skips only messages that were in fact handled.

## Actual Behavior

1. The system kills the app one second after the restore's result.
2. The run starts at a stored position and reports success; earlier messages are not examined.

## Evidence

- `sdlc/artifacts/build/sprints/sprint-025/U-071/evidence/IC5-devices.txt`: part A step 3, and F-1 to F-3 (uncommitted when this was written; all device results rest on the orchestrator's record).
- Code at HEAD, lines as named above.
- `sdlc/artifacts/build/sprints/sprint-001/U-016-durable-restore-checkpoint.md`: AC-7. CNTR-MODERNIZATION-004. DES-MODERNIZATION-005.
- `sdlc/artifacts/stories/BUG-018-restore-reports-failure-after-success.md`.

## Acceptance Criteria

**Item 1.** AC-1 needs the product owner's decision, which is **not taken here** (question Q-1 under Notes).

- [ ] AC-1: the owner's decision Q-1 on the hand-back is recorded and carried out; on an Android 10 or later device, the end of a restore behaves as decided, and the record says whether the process was killed, and when.
- [ ] AC-2: the user can learn the result of the restore (finished, failed or cancelled) even if the process ends at the hand-back, in the form the decision names.
- [ ] AC-3: the role is not given back while a restore worker is running or waiting to run again, on a cancel and at app start included; a test proves both.
- [ ] AC-4: after a restore, however it ends, the previous SMS app is the default again no later than the point the decision names.
- [ ] AC-5: after the hand-back it is checked on a device that the permissions backup needs are still granted, and an automatic or manual backup afterwards succeeds.

**Item 2.**

- [ ] AC-6: a restore the user starts after an unfinished one examines every selected message, or resumes only by a means that identifies the handled messages themselves; a test with cases a, b and e fails on today's code.
- [ ] AC-7: when WorkManager runs the same interrupted request again, it still resumes without duplicates, also after messages were added to or removed from the folder in between (cases c, d); tests prove it.
- [ ] AC-8: a checkpoint of another account, folder or setting, or one restored from Android's backup, is never applied; a test proves the first, and the second is shown by the backup descriptor or by the identity the checkpoint carries.
- [ ] AC-9: a restore that examined no message although the folder holds some does not report itself like a complete one (case f).

**Both.**

- [ ] AC-10: existing tests pass unchanged except where a criterion above, with its change record, names a change; no coverage floor is lowered.

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: if the checkpoint's meaning or the rule for cancel changes, CNTR-MODERNIZATION-004 and the `RestoreCheckpointStore` port, its adapter and every test double follow by a change record.

## Impact Analysis

- **User:** item 1 happens at the end of the restores on Android 10 or later that go through the role hand-back; item 2 only after an unfinished restore, but then silently.
- **Layers (grep over `app/src/main`):** `MainActivity`, `SmsDefaultRoleHelper`, `MainViewModel` (item 1); `RestoreWorker`, `RestoreCheckpointStore`, `SharedPreferencesCheckpointStore`, `WorkManagerScheduler.scheduleRestore`, possibly the mail transport's handles (they carry the UID) and `backup_descriptor.xml` (item 2).
- **Contract:** item 2 touches what CNTR-MODERNIZATION-004 and U-016 AC-7 say about the checkpoint.
- **Severity stays medium:** item 2 can lose a message the user expects back while the app reports success, but it needs an unfinished restore first and a second successful restore recovers; item 1 loses no data that is shown here.

## Suggested Approach

Advisory; nothing is decided.

- **Item 1, alternatives in principle:** (a) keep the hand-back as it is and tell the user before the restore, or with a notification at its end, that the app will close; (b) give the role back only when the user leaves the app, or on the user's press of a button; (c) ask the system's role dialog for the previous holder. **Not verified:** that (c) is possible at all: the role request the app uses asks for the app itself (`SmsDefaultRoleHelper.kt:110`), and it records no previous holder on Android 10 or later (F-3). Whether (b) avoids the kill or only moves it is not verified either.
- **Item 2:** store with the checkpoint what identifies the run (the work request's id, so that only a re-execution resumes), or the UIDs or the folder's UID validity with the last handled UID; or clear the checkpoint when the user starts a restore. The last is smallest and changes U-016's intent for a cancel.

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `…/activity/MainActivity.java:311-314` | Gives the role back on any finished restore state | Per Q-1; not while a worker runs |
| `…/activity/SmsDefaultRoleHelper.kt:127-151` | Disables the receiver; at start too, from memory state only | Ask WorkManager whether a restore is unfinished |
| `…/service/RestoreWorker.kt:302-308`, `:480`, `:564` | Resumes by list position | Item 2 |
| `…/service/RestoreCheckpointStore.kt`, `SharedPreferencesCheckpointStore.kt` | One integer under one key | Carry an identity, or clear on a user start |
| `app/src/main/res/xml/backup_descriptor.xml` | Does not exclude the checkpoint file | Possibly exclude it |

## Existing Behavior to Preserve

- After a restore the previous SMS app is the default again.
- The write order: insert, then checkpoint, then the next item; duplicate checks on both types.
- A restore interrupted by process death resumes without inserting anything twice.
- The write-ahead record of restored SMS (story U-070), so that no backup uploads them again.
- A cancelled run ends as a cancellation (story U-074).

## Verification Steps

1. AC-1 to AC-5: restore on a virtual device with Android 10 or later; read the log for the role removal and the kill; open the app again; run a backup.
2. AC-3: cancel a restore with a slow transport in a test; start the screen with an unfinished restore work in a test.
3. AC-6 to AC-9: unit tests with a fake transport whose folder changes between two runs.

## Root Cause Analysis

Item 1: the app holds the role only for the restore and gives it up by disabling its receiver while its own process is in use; the system revokes the role's permissions and kills the process (the system's log words; the permission mechanics are not analysed). Item 2: the checkpoint is a position in a list that is rebuilt by each run, and it outlives the request it belongs to.

## Technical Context

- Restore work: one-off, unique name `RESTORE`, `REPLACE`, no network constraint, exponential backoff.
- Settings of the device run: `max_items_per_restore=500`, call log restore on, starred only off.
- Story U-067 made cancellation stop the restore loop at the next item; story U-074 made such a run end as cancelled. Both leave the checkpoint.

## Supporting Documentation

- REQ-MODERNIZATION-013 (background execution); CNTR-MODERNIZATION-004; DES-MODERNIZATION-005.
- Stories U-016, U-067, U-074, U-081; BUG-018, BUG-030, BUG-036.

## Implementation Notes
<!-- Added by agents during build -->

**Added by the orchestrator on 2026-12-23, after the record was written (a read-only look at the same virtual device, `sdlc/artifacts/build/sprints/sprint-025/U-071/evidence/IC5-devices.txt`, part C):** after the restore and the role removal the app still holds READ_SMS, WRITE_SMS and READ_CONTACTS (granted; app-op READ_SMS "allow"), so it can still read SMS for a backup. RECEIVE_SMS, SEND_SMS, RECEIVE_MMS, READ_CALL_LOG and WRITE_CALL_LOG are not granted; whether the role removal took them away or they were never granted on this device (call log backup is off there) is not established, because no reading from before the restore exists. No backup was run after the restore. This answers part of the first point under "Not verified"; a story on this record should read the permissions before and after a restore, with call log backup on.

**Added by the orchestrator on 2026-12-23 (security review of story U-072, finding SR-2; bug record BUG-042):** AC-8 of this record relies on the backup descriptor to keep the restore checkpoint from travelling to another phone. On Android 12 and later a device-to-device transfer does not use that descriptor (the app has no data-extraction rules), so the assumption holds for cloud backup only. A story on this record takes BUG-042 into account.

**Added by the orchestrator on 2026-12-24 (BUG-045 closed, commit `0f6934be`; its depth check, S-3 and C-4):** two notes. (1) Since BUG-045 the finished restore's text carries the real number; on Android 10 and later the app is ended about a second after a restore that gives the SMS role back (item 1 of this record), so that text may hardly be seen. (2) This record says for the restore that a finished state never reaches the screen if the activity is destroyed before the run ends, and that the stored state then stays "running" while the process lives. **The backup has the same code** (`MainViewModel`'s observer is cancelled with the activity); story U-086's stated limit about a reopened screen is the same thing seen from the waiting state. It belongs to the later story on what the screen shows (PO-P; decision appendix, Record 80, point 2).

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

**F-3 (a note, not an item):** the previous role holder is logged as null. On Android 10 and later it is never recorded (`SmsDefaultRoleHelper.kt:84-88` records it only below) and not used (`:130-131`).

**Seen while reading, not part of either item:** the limit on restored items is applied to each folder and then again to the joined list (`RestoreWorker.kt:255-256`), so when the SMS folder alone reaches the limit, no call-log entry is restored. Read only.

### Questions for the product owner

- **Q-1 (item 1):** what should happen at the end of a restore: close as now and say so, keep the role until the user leaves or presses a button, or another way? While the app keeps the role, it receives the incoming SMS.
- **Q-2 (item 2):** should a restore that the user starts again always begin at the first message? It costs time on a large folder and nothing else is lost, because duplicates are skipped.

### Scope concerns

- **For the owner:** Q-1 and Q-2.
- **For the orchestrator:** (1) Clearing the checkpoint on a user-started restore goes against story U-016's AC-7 and the port's documented rule; it is a contract change, not a bug fix alone. (2) AC-3 reaches the start-up check of the role, which this record found by reading and the device run did not show. (3) BUG-018's fix and BUG-036's fix change the same two functions; plan their order. (4) BUG-018's thread-refresh call is still unguarded at HEAD although its record is `ready`.

### Where the items go (proposal, not decided)

- A story of its own for item 1, after Q-1; it needs a device.
- Item 2 together with the restore work of BUG-036 (same worker, same checkpoint, its AC-2 relies on the checkpoint), and with BUG-018 if not yet built.
- BUG-032 to BUG-035 do not take either: BUG-032 is about automatic backups, and BUG-033 and BUG-035 showed no mention of restore in a text search.

### Not verified

- Every case of item 2's table, and every "inferred" statement of item 1: nothing was run beyond the one device run.
- The raw log; only the quoted lines are known.
- The kill on any build older than HEAD, below Android 10, on a physical phone, and on the cancel and failure paths.
- Which permissions are revoked, and whether backup still works afterwards.
- How the SMS provider treats inserts from an app without the role.

### Addendum of 2026-12-27: the product owner's answers, and a new finding

- **Q-1 (the end of a restore):** the role is given back at once, as today, and a notification says the result, for example "Restore finished: 28 messages restored". The app may still be closed by Android.
- **Q-2 (the start of a restore):** a restore that the user starts always begins at the first message. A run that Android or WorkManager interrupts and starts again by itself may still go on from its checkpoint.
- **New, read in the code by the orchestrator:** while the app holds the SMS role, `compat/MmsReceiver.onReceive` is empty, so an MMS that arrives during a restore is neither stored nor fetched: the app loses it (what the network does afterwards is not known). An incoming SMS is stored (`compat/SmsReceiver.storeMessage`), without an alert. Not run on a device. The owner knew of both when choosing; how short the role is held, and what the user is told before a restore, belongs to the story on item 1.
