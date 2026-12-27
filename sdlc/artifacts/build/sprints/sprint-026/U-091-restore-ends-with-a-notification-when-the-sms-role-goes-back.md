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
  - REQ-MODERNIZATION-017
design_docs:
  - DES-MODERNIZATION-005
  - DES-MODERNIZATION-007
integration_contracts:
  - CNTR-MODERNIZATION-004
  - CNTR-MODERNIZATION-006
  - CNTR-MODERNIZATION-007
dependencies:
  - U-090
change_records: []
related_items:
  - BUG-040
  - BUG-018
  - BUG-036
  - BUG-050
  - BUG-058
  - BUG-062
  - U-075
  - U-086
  - U-089
  - U-092
platforms: []
tags: []
gate_additions: []
id: U-091
title: A restore ends with a notification of its result, and the SMS role goes back as soon as the restore has really ended
pipeline: ''
domain: modernization
requirement_source: bug:BUG-040
updated_at: '2026-12-27T13:22:51.747Z'
---

# U-091: A Restore Ends with a Notification of Its Result, and the SMS Role Goes Back as Soon as the Restore Has Really Ended

## Story
As the owner of this private, unpublished SMS Backup+ build (its only user),
I want a restore to give the SMS role back by itself when it has really ended, and to leave a notification that says how it ended,
So that I know the result although Android closes the app at that moment, and my own SMS app is without its role for as short a time as possible.

## What the owner will see

| | Today | After this story |
|---|-------|------------------|
| The restore ends while the app is open | The app disappears about a second later, without a word | The app still disappears; a notification says the result, for example "Restore finished. Restored: 28. Already on this phone: 5." |
| You press Home during a restore | **The app stays your SMS app until you open it again**, also hours after the restore has ended | The role goes back when the restore ends; the notification tells you |
| You tap "Stop" | The role goes back at once, possibly while a message is still being fetched | The role goes back when the restore has really stopped, usually within about 5 seconds; "Restore stopped" |
| You open the app while an interrupted restore is running again by itself | The app gives the role back and is closed in the middle of the restore | The restore goes on, and the app shows its progress and "Stop" |
| The connection is lost and nothing more gets through | The app tries again and stays your SMS app meanwhile; if the phone sleeps, possibly for hours | After about 10 minutes without progress the restore ends: "Restore incomplete", with the numbers, and the role goes back. If the phone sleeps, usually after 10 to 20 minutes |
| Before a restore | An explanation, the first time only; nothing about picture messages | The explanation each time, with a sentence on picture messages (MMS) |
| A picture message arrives during a restore | It is lost and nothing says so | It is still lost; the notification at the end says that it happened |

## Source and scope

BUG-040, item 1 (its AC-1 to AC-5) with its addenda of 2026-12-23, 12-24 and 12-27; decision appendix, Record 110, point 4, and rulings 253 to 255, 257 and 262. From BUG-058: its AC-1, the closing of a restore's mail connections (AC-13); the rest of that record stays there. Built after U-090 and on its result.

**Out of scope:**
- What a restore examines, its checkpoint, its retries, its result and its counts, and the limit of 10 minutes **while a worker runs**: U-090.
- Storing or fetching an MMS (scope concern SC-3).
- What the status row shows after a restore (BUG-050; the later story PO-P). What it shows **during** one that goes on by itself is part of this story (AC-14).
- Android 9 and older, where the role goes back through a question by Android that needs the open screen: unchanged. The owner's phones have Android 11 or later.

## Bound decisions

| # | Decision | Source |
|---|----------|--------|
| B-1 | "The role goes back at once, and a notification says the result." The app may still be closed by Android | Record 110, point 4; BUG-040, addendum of 12-27, Q-1 |
| B-2 | The role is not given back while a restore runs or waits to run again. B-4 ends the waiting | BUG-040, AC-3; the cut of sprint 026 |
| B-3 | A run that Android or WorkManager interrupts may go on by itself from its checkpoint, within B-4 | BUG-040, addendum of 12-27, Q-2; U-090 |
| B-4 | After about 10 minutes without progress the restore ends as incomplete, the role goes back and the owner is told. Progress is one more message handled; the time runs across the attempts and the waits | Product owner, ruling 262 |

**How B-1 and B-2 fit together (settled here):** "at once" means at once after the restore has ended, not at once after the tap on "Stop".

## Settled in this story

- **S-1, who does it: neither the screen nor the worker, but one part of the app that lives as long as the process** (below: the *end part*). It is started with each restore the owner asks for, at the start of each `RestoreWorker.doWork()`, and at each start of the process in which the app holds the role or the restore mark (S-3) is not empty.
  - *Not the screen:* it may be stopped, closed or never have existed in a restarted process.
  - *Not the worker:* it cannot know how its run ends. A tap on "Stop", a replacement by a new restore and a stop by the system all reach it as a cancellation, and only the first is an end. A worker that gave the role back itself could also be killed before WorkManager has recorded its result; the restore would then run again, without the role.
- **S-2, the order:** (1) WorkManager has recorded the end, (2) the notification is posted, (3) the mark of S-3 is emptied and the role goes back. The process ends about 1 s after (3).
- **S-3, what the app remembers: the restore mark.** The role alone is not enough: between Android's "yes" and the stored request the app holds the role and WorkManager lists nothing, or only an older restore that has ended. So the app keeps one stored value, written durably:

  | Mark | Written |
  |------|---------|
  | **asked** | Directly before Android's question is put; and again directly before each request is handed over, in the same turn of the main thread |
  | **the request's id**, with the time at which it was handed over | When WorkManager has answered a query made after the request was handed over; also whenever a look finds an unfinished restore (over "asked" only if the app holds the role) |
  | **empty** | After a "no"; when no restore could be planned; after the result was posted and before the role goes back; when "asked" has run out |

  The end part **looks** at the start of the process, when the main screen is created, when `doWork()` starts, at each change WorkManager reports, when the alarm of S-4 goes off, and every 60 s while the mark is "asked". It first ends a restore whose time is up (S-4). Then, if the app holds the role, the first rule that fits applies:

  | Rule | Found | What happens |
  |------|-------|--------------|
  | R1 | The restore has not ended (see Terms) | The role stays |
  | R2 | The mark is "asked" | The role stays and no ended entry is reported. **Time limit:** if the app has held the role for 60 s and there is still no request, the mark is emptied and the role goes back, without a notification |
  | R3 | The mark is an id | If WorkManager lists it as ended, its result is posted. Then the mark is emptied and the role goes back |
  | R4 | The mark is empty | The role goes back, no notification |

  Without the role, only the posting of R3 applies and nothing is handed back.

  **The limit counts from the moment the app is seen to hold the role, not from the writing of the mark.** Android's question may stay open for any time. If the process ended meanwhile, `App.onCreate` runs before the screen receives the "yes"; a limit counted from the writing would have run out by then and would take the role from the restore that is about to begin.

  **Two conditions:** (1) The mark is written, and the hand-back decided and done, on the main thread. A look whose mark was written after its query began is thrown away and repeated. (2) After a hand-back the role no longer counts as held (the receiver is off), although Android removes it only about 1 s later. A tap on Restore in that second starts nothing and writes nothing.

- **S-4, the limit of 10 minutes while no worker runs.** While `doWork()` executes, U-090 decides. This part is for a restore that waits for its next try, or whose process is gone.

  *A restore never waits for the network.* Its request has no constraint (`Constraints.NONE`, `scheduler/WorkManagerScheduler.kt:471-487`): without a network a try starts, fails and counts. So the wait lasts longer than planned only if Android holds the next try back, because the phone sleeps (Doze), the app is frozen in the background, or its process is gone.

  | Means | Needs | When it acts | Verdict |
  |-------|-------|--------------|---------|
  | A timer in the process | nothing | To the second while the process is awake. Not while it is frozen or the phone sleeps, not without the process | Adds nothing: whenever it runs, the restore's own next try runs too, at most 240 s after the last |
  | A second WorkManager request | nothing; a new unique name, a change under `scheduler/` | With the process awake on time; otherwise by Android's job scheduler, which holds jobs back in Doze, possibly for hours | Adds nothing: the restore's own next try is such a request, equally without a constraint, and due earlier |
  | An exact alarm | From Android 12 the permission SCHEDULE_EXACT_ALARM, which from Android 14 on is refused until the owner grants it in the settings | On time, also in Doze | Too much for "about" |
  | **An inexact alarm that is allowed in Doze** (`AlarmManager.setAndAllowWhileIdle`, waking the phone) | No permission on Android 11 to 16; one receiver of the app's own in the manifest, not exported | Never early; usually within 10 minutes after the time, in Doze too; it starts the app's process if that is gone | **Chosen:** the only one that acts when the restore's own next try does not |

  **How exact "about 10 minutes" then is:** if the tries run on time, U-090 ends the restore at about 10 minutes. If Android holds them back, the alarm ends it **usually 10 to 20 minutes after the last progress**, later in the cases under "What can still take longer".

  **The rule.** The alarm stands as long as the mark is not empty: for the last progress plus 10 minutes; while the mark is "asked", 10 minutes after the look, or 60 s once the app holds the role. Each look sets it anew, and emptying the mark removes it. A look that finds "asked" without the role sets none, so that a question left open does not wake the phone for ever.

  At each look, with or without the role: if the mark is an id, WorkManager lists that request as unfinished, no `doWork()` executes, and the last progress is 10 minutes old or older, then the end part (1) adds "time is up" to the mark, durably, (2) cancels **that id**, not the unique name. When WorkManager reports it as ended, R3 posts and gives the role back. WorkManager itself can only say "cancelled"; the words "time is up" in the mark make the report "incomplete" (AC-4). They count only for a request that WorkManager lists as cancelled: a result the worker recorded first is reported as it is.

  *The last progress* is the time in the checkpoint (U-090, IC-4) if it names this request, otherwise the time of the hand-over in the mark. A time that lies more than a minute in the future (the clock was set back) counts as run out.
- **S-5, beside the credential store's start (BUG-048).** `App.onCreate` starts `CredentialStoreStart` on a thread of its own; it may post one step to the main thread that registers the automatic backups again. That step is lost if the process ends first, and a hand-back ends the process about 1 s later. So in a new process no hand-back is done before `CredentialMigrationGate` is signalled (10 s at most, the gate's own limit); the step was posted before the signal and therefore runs first.

### Every order, and who holds the role afterwards

| # | Order | Role afterwards, and how it goes back |
|---|-------|---------------------------------------|
| O-1 | Tap, "yes", request stored, restore ends | With the app until the end (R1), then back (R3) |
| O-2 | Tap, then "no" or Back | Never with the app; the mark is emptied |
| O-3 | The question stays open for any time, then "yes" | As O-1 |
| O-4 | The question stays open, the app is swiped away, no answer | Not with the app. "Asked" stays and does no harm: the next tap writes it anew. If the owner later makes the app the SMS app in Android's settings, R2 gives the role back after 60 s |
| O-5 | The question is open, the process ends, "yes" | Stays (R2, whatever the age of the mark); the screen is created again, gets the "yes" and stores the request: as O-1 |
| O-6 | As O-5, but the screen does not come back | Back after 60 s (R2). If the "yes" arrives later still, the role is not held, and `activity/MainActivity.java:241-246` starts nothing |
| O-7 | "Yes", the process ends before the request is stored | No restore will run. The alarm or the next start looks; back 60 s later (R2) |
| O-8 | Request stored, the process ends before its id is written | Stays (R1, which writes the id), then as O-1 |
| O-9 | A restore that ended earlier is still listed when a new one is asked for | Stays (R2); the old one is not reported. Storing the new request deletes the old entry in the same transaction |
| O-10 | A restore ends, and the owner taps Restore before the role has gone back | The main thread decides. Tap first: the role stays for the new restore, the old result is not posted. Hand-back first: the tap starts nothing |
| O-11 | A new request replaces an unfinished restore | Stays until the new one has ended and the old one has left `doWork()` (R1) |
| O-12 | "Yes", but no restore can be planned | Back at once; "Restore failed" |
| O-13 | The process ends between the end of the restore and the hand-back | At the next look, by the alarm at the latest: before the mark was emptied R3 (at most the same notification again, under the same id), after it R4 |
| O-14 | The process ends during the restore or a wait | Stays (R1) while WorkManager runs it again, then as O-1 |
| O-15 | The owner makes another app the SMS app during the restore | Not with the app; the result is posted, nothing is handed back |
| O-16 | The app was made the SMS app in Android's settings, without a restore | Back at the next look (R4), as today |
| O-17 | The restore waits for its next try, Android holds the try back, the time runs out | Stays until the alarm's look has ended the request, then back (R3); "Restore incomplete" |
| O-18 | As O-17, but the process is gone | The alarm starts the process; as O-17 |
| O-19 | The next try starts just **before** the look decides (the network is back) | Stays: `doWork()` executes, so the look ends nothing and sets the alarm anew. U-090 decides |
| O-20 | The next try starts just **after** the look has decided | Stays until `doWork()` has been left (R1; AC-13: 5 s), then back. Reported once, as incomplete; what the try still handled is in the checkpoint and is counted |
| O-21 | The last message is handled and the result recorded just before the cancel | WorkManager does not cancel ended work. R3 reports "finished", once, and gives the role back |
| O-22 | "Stop" at the very moment | Both cancel the same request; it ends once and is reported once: as incomplete if the look had written "time is up", otherwise as stopped. Then back |
| O-23 | A new restore is asked for at the very moment | "Asked" takes the place of "time is up"; the cancel names the old id only and cannot meet the new request. Stays (R2), then as O-1; the old one is not reported |
| O-24 | The phone restarts during the restore or a wait | The alarm is gone. After the restart WorkManager starts the process, and the look either ends the restore or sets the alarm anew. A try that starts first: O-19 |
| O-25 | The process ends between "time is up", the cancel and the report | The alarm still stands. The next look cancels again (without effect if done) or reports (R3) |
| O-26 | The alarm goes off although there was progress, or during a run | Stays; the alarm is set anew |

**Why no order fails.** *No restore loses the role:* a restore that will run is either stored, and then unfinished (R1), or lies between the tap and the storing, and then the mark is "asked" (R2). WorkManager answers the query after the request on the same serial queue, so there is no gap between the two. If "asked" runs out, the late "yes" finds no role and starts nothing. *No restore is ended while it runs, and none is reported twice:* the time limit is looked at only while no `doWork()` executes, and a run that slips in is waited for (R1). Everything is reported at one place, R3, which needs an ended request and empties the mark on the main thread; the only repetition is O-13, under the same id. *The role never stays without an end:* a restore ends by itself, by U-090's limit or by S-4; R2 ends after 60 s, R3 and R4 at once. While no process of the app runs, the alarm starts one, as long as the mark is not empty.

## Acceptance Criteria

**Terms.** Line references are at `9fff9dc7`; U-090 moves those in `RestoreWorker.kt`. Paths without a prefix are under `app/src/main/java/com/zegoggles/smssync/`.

- **Unfinished restore:** WorkManager lists an entry under the unique name `RESTORE` in a state that is not terminal (enqueued, running, blocked).
- **The restore has ended:** there is no unfinished restore, **and** no `RestoreWorker.doWork()` is still executing in this process.
- **Restore mark, look, R1 to R4:** S-3. **Time is up, alarm:** S-4. **O-1 to O-26:** the table of orders.
- **Hand-back:** `SmsReceiver.disable` (`compat/SmsReceiver.java:100-105`), Android 10 and later.
- **Red** = the test fails on the code before this story, for the reason given. **Guard** = it passes before and after. The labels are derived, not run.

### A. When the role goes back

- [ ] AC-1 (after a restore): Given the app holds the role, at SDK 30 and with the real `MainViewModel`, scheduler and WorkManager's test library, then:

  | | Situation | Role | Label |
  |---|-----------|------|-------|
  | a | The restore succeeds or fails, the screen is visible | Goes back, once | guard |
  | b | The same, the screen is stopped (Home) | Goes back without the screen coming back | red |
  | c | The same, the screen is destroyed | Goes back | red |
  | d | "Stop" while the worker is held inside a fetch | **Stays** until `doWork()` has been left, then goes back | red |
  | e | "Stop" while the restore waits for its next try | Goes back | guard |
  | f | An attempt ends and asks for a retry | Stays, until the time is up (AC-16) | guard |
  | g | The system stops the run (it is enqueued again) | Stays | guard |
  | h | A second restore replaces the first | Stays for as long as the second is unfinished, also when the first leaves `doWork()` later. The first gets no notification: the replacement deletes its entry | guard |
  | i | The role was granted, but no restore could be planned (`activity/MainViewModel.kt:168-175`, `:188-192`) | Goes back; notification "Restore failed" | red (the notification) |
  | j | The app does not hold the role when the restore ends | Nothing is handed back and the receiver is not touched; the notification is posted | red (the notification) |
  | k | An earlier restore, ended and reported, is still listed when the owner starts a new one; the end part looks at every step between the tap and the stored request | Stays; the old one is not reported; the new request is watched by its id | red once the end part exists (M-16) |
  | l | A new restore is asked for and stored while a look still waits for its answer (O-10) | Stays | red once the end part exists (M-19) |

  *How:* the hand-back is read from the receiver's component state; the held fetch is a transport double with a gate (`Gate` in the test fixtures). For g the test refuses the foreground and stops the run as WorkManager's job service does. In ordinary use WorkManager ignores such a stop for a restore, which runs in the foreground (CNTR-MODERNIZATION-004, Rule 9, limit (10): only Android's time limit reaches it); on the device DV-4 stands for g.
- [ ] AC-2 (the order; **red**): At the moment of the hand-back WorkManager already lists the work as ended, notification 4 is already posted and the mark is empty. *How:* a double of the hand-back looks at all three when it is called.
- [ ] AC-3 (at a start): Given the app holds the role, when the process starts, with or without a screen, or the main screen is created, then:

  | | Mark, and what WorkManager lists under `RESTORE` | Expected | Label |
  |---|------|----------|-------|
  | a | An unfinished restore whose time is not up, whatever the mark | The role stays; when that restore ends, AC-1 and AC-4 hold | red |
  | b | The mark is the id of an ended one | The result is posted from what WorkManager stored, then the role goes back | red |
  | c | Empty mark; nothing listed, or a restore that was already reported | The role goes back, no notification | guard with a screen, red without |
  | d | "Asked", written an hour ago; nothing listed, **or an ended entry**; the screen is being created again to receive the "yes" | The role stays, nothing is reported, the restore starts | red |
  | e | "Asked"; no "yes" arrives (O-6, O-7) | The role stays for 60 s, then goes back; no notification | red |
  | f | An id that is no longer listed | The role goes back, no notification | guard with a screen, red without |

  No start of the app gives the role back on the strength of the state in memory alone, as `activity/SmsDefaultRoleHelper.kt:147-152` does today.
- [ ] AC-15 (a restore run again without the role; **red**): Given a new process, no role and an empty mark (as after an update of the app during a restore), when WorkManager runs the restore again and it ends as incomplete, then notification 4 is posted and nothing is handed back.

- [ ] AC-16 (the time is up while no worker runs; **red**): Given an unfinished restore, no `doWork()` executing, and a clock that the test moves, when a look finds the last progress 10 minutes old, then:

  | | Situation | Expected |
  |---|-----------|----------|
  | a | It waits for its next try; 5 restored, 3 found, 24 not checked | The request is cancelled; one notification "Restore incomplete" with these numbers and the sentence of AC-4; then the role goes back |
  | b | The same in a new process that the alarm has started, without a screen | The same |
  | c | The last progress is 9 minutes old | Nothing is ended; the alarm stands for the 10th minute |
  | d | `doWork()` executes (O-19), however old the last progress | Nothing is ended or handed back by this story; the alarm stands anew |
  | e | The try starts after "time is up" was written (O-20) | The role stays until `doWork()` has been left; one report, incomplete, which counts what the try handled |
  | f | The worker records its success before the cancel (O-21) | One report, "Restore finished" |
  | g | "Stop" (O-22), or a new request (O-23), between "time is up" and the cancel | "Stop": one report. New request: it is neither cancelled nor reported, and the role stays |
  | h | The process ends after "time is up" was written and before the cancel (O-25) | The next look ends it; one report |
  | i | The app does not hold the role | Ended and reported; nothing is handed back |
  | j | No checkpoint names the request (no try has read a list) | Counted from the hand-over; "Restore failed" with the sentence of AC-4 |
  | k | The last progress lies an hour in the future | Counts as run out |

- [ ] AC-17 (the alarm; **red**): (a) from the tap on Restore until the mark is empty one alarm stands, for the times of S-4; a new one replaces the old. (b) It is inexact, allowed in Doze and wakes the phone; no permission is added. (c) After a restart of the phone, where Android has dropped it, the first look sets it again (O-24). (d) After every end no alarm stands. (e) A look that finds "asked" without the role sets none. (f) Its receiver is not exported, its intent is explicit and immutable and carries no data; `onReceive` keeps the process awake until the look has finished, for less than 10 s.
- [ ] AC-18 (not before the credential store's step; **red** once the end part exists): Given a new process with an ended restore to report, and a credential migration that is held, then the role goes back only after the migration has ended and the step of `CredentialStoreStart` has run; if the migration does not end, after 10 s.

### B. The notification

- [ ] AC-4 (its text; **red**): new English strings in `values/strings.xml`, no existing string changed.

  | End | Title | Text |
  |-----|-------|------|
  | Finished | Restore finished | Restored: 28. Already on this phone: 5. |
  | Finished, the folder held nothing or nothing was selected | Restore finished | There was nothing to restore. |
  | Finished, but some messages could not be restored (`not_restorable_count` above 0) | Restore finished | Restored: 28. Already on this phone: 5. Could not be restored: 2. They are still in your mail account. |
  | Incomplete (state `INCOMPLETE_RESTORE`: the connection was lost for good, or the phone rejected an SMS) | Restore incomplete | Restored: 5. Already on this phone: 3. Not checked: 24. Open the app and start the restore again. |
  | Ended after 10 minutes without progress, by S-4 or by the worker (U-090) | Restore incomplete | Restored: 5. Already on this phone: 3. Not checked: 24. There was no progress for 10 minutes or longer, so the restore was ended. Open the app and start the restore again. |
  | The same, before any list was read | Restore failed | There was no progress for 10 minutes or longer, so the restore was ended. Open the app and start the restore again. |
  | Stopped by the owner | Restore stopped | Restored: 12. Start the restore again to get the rest. |
  | Failed before any message was looked at | Restore failed | Open the app and start the restore again. |
  | The login was refused before any message was looked at | Restore failed | The mail server refused the login. Check the account in the app, then start the restore again. |
  | The login was refused after the list had been read | Restore incomplete | Restored: 5. Already on this phone: 3. Not checked: 24. The mail server refused the login. Check the account in the app, then start the restore again. |

  - **On the open screen** the end by S-4 is shown as U-090, AC-11 (b), shows an incomplete restore, with the same numbers and the same sentence on the 10 minutes. It is never shown as "canceled", although WorkManager reports a cancelled work, whichever of the screen and the end part hears of the end first.
  - "Restored: 28." stands in place of the owner's example "28 messages restored", because the number can include calls.
  - **One rule for the title, the same as on the screen (U-090, AC-10 and AC-11):** the result's `state` decides, and for a restore ended by S-4 the checkpoint: "incomplete" if it names the request, "failed" if not. `FINISHED_RESTORE` is "finished", `INCOMPLETE_RESTORE` is "incomplete" with its numbers whatever the reason, and a failure without `state` is "failed". A login reason changes only the last sentences.
  - The states and numbers are those of U-090, AC-10. "Could not be restored" and "Not checked" are left out when they are 0. The incomplete text names both if both are above 0. Drafts and unsent SMS (`left_out_count`) are not mentioned, as on the screen.
  - **A number that is not known is left out with its sentence, never shown as 0.** WorkManager keeps no data of a stopped restore; its number comes from the checkpoint, which stays after a cancel (U-090, IC-4), and only if the checkpoint names the stopped request.
  - A failure whose reason is not one of the login reasons (`auth_failed`, `auth_error`, `auth_error_after_refresh`, `token_refresh_failed`) gets the text of its state. The reason itself is never shown.
- [ ] AC-5 (what it is; **red**): As `service/BackupFailureNotice.kt:155-178`: the app's one channel; icon; whole text also as big text; a tap opens the main screen through a fixed immutable intent without extras and removes it; not ongoing; alert once; private visibility, with a public version that holds title and icon only. Its id is **4** (1 to 3 are taken; 2 is the restore's progress notification, which WorkManager removes at the end). The next restore the owner starts removes it. Neither text nor extras hold an address, a message's text, a folder, a server, an account or the worker's failure reason. *How:* the failure's data carry planted values of each kind; none is found in the notification.
- [ ] AC-6 (the app may not post): Given the app's notifications are off or its channel is blocked, or the post throws, then one warning is logged, **the role goes back all the same**, the worker's result is unchanged and no dialog appears. The app asks for the permission only where it does today (`activity/MainActivity.java:514-524`).

### C. Picture messages

- [ ] AC-7 (told before; **red**): Whenever a restore is started and the app does not hold the role, the app's own explanation comes before Android's question, not only the first time (`SmsDefaultRoleHelper.kt:78-82`). Below the present text it says: "Picture messages (MMS) that arrive during the restore are lost: only the default SMS app gets them, and SMS Backup+ cannot save them. A long restore makes this more likely." It can be left with "Cancel" or Back; then no role is asked for and no restore starts. The sentence is a string of its own, so that phones in other languages show it too (14 translations of the present text would otherwise hide it).
- [ ] AC-8 (told after; **red**): Each MMS announcement that reaches `compat/MmsReceiver` while the restore mark is not empty is counted in the app's settings, as a number and nothing else. The mark is a stored value, so the receiver asks no other part of the app and needs no `goAsync()`. The notification at the end adds: "1 picture message (MMS) arrived during the restore and was not saved. Ask the sender to send it again." (plural form for more). Delivery and read reports are not counted. A new restore that the owner starts begins at 0; a run that starts again by itself, or in a new process, keeps the count. *How:* the test hands the receiver an intent with an announcement (`0x8C 0x82` at the start of `data`), a delivery report (`0x8C 0x86`), and none.

### D. Backups at that moment

- [ ] AC-9: The hand-back does not wait for a backup, and this story cancels, replaces and plans none. (a) A waiting `INCOMING` or `REGULAR` entry and the content trigger are the same entries before and after a hand-back (**guard**). (b) A backup that runs when the process ends is run again by WorkManager; no message is lost. A second copy in the mail account is possible only for the one upload that the server had stored and the app had not yet recorded: the known gap of CNTR-MODERNIZATION-007, Rule 6, not widened and not closed here.

### E. Proof and scope

- [ ] AC-10 (each new test can fail): the red tests are seen failing before the production edit. Then each injection alone:

  | Id | Injection | Must fail |
  |----|-----------|-----------|
  | M-1 | the hand-back is done by the screen again | AC-1 b, c |
  | M-2 | a cancelled work counts as ended while `doWork()` still runs | AC-1 d |
  | M-3 | an enqueued restore counts as ended | AC-1 f, g; AC-3 a |
  | M-4 | the role goes back before the notification | AC-2 |
  | M-5 | the role goes back when `doWork()` is left, before WorkManager has the result | AC-2 |
  | M-6 | the start looks at the state in memory only | AC-3 a |
  | M-7 | a start with an ended restore posts nothing | AC-3 b |
  | M-8 | an unknown count is shown as 0 | AC-4 |
  | M-9 | an incomplete restore gets the text of a finished one; the number of another request's checkpoint is shown | AC-4 |
  | M-10 | the failure reason is added to the text | AC-5 |
  | M-11 | a post that is not possible keeps the role | AC-6 |
  | M-12 | the explanation comes only the first time | AC-7 |
  | M-13 | every WAP push is counted | AC-8 |
  | M-14 | the count is lost with the process | AC-8 |
  | M-15 | the end of a replaced restore hands the role back | AC-1 h |
  | M-16 | the mark "asked" is not looked at | AC-1 k, AC-3 d |
  | M-17 | the 60 s count from the writing of the mark | AC-3 d |
  | M-18 | "asked" never runs out | AC-3 e |
  | M-19 | a look that a new request has overtaken is not repeated | AC-1 l |
  | M-20 | the mark is not emptied after the post | AC-2 |
  | M-21 | no close at a cancel | AC-13 a |
  | M-22 | no close at the end of an attempt | AC-13 b |
  | M-23 | the second transport is not closed | AC-13 c |
  | M-24 | `doWork()` does not start the end part | AC-15 |
  | M-25 | the screen observes only a restore that it started itself | AC-14 a, b |
  | M-26 | a restore that waits for its next try shows nothing | AC-14 b |
  | M-27 | no alarm is set | AC-17 a |
  | M-28 | the alarm is not set anew by a look | AC-16 c, d; AC-17 c |
  | M-29 | the alarm is left standing after the end | AC-17 d |
  | M-30 | the time is judged while `doWork()` executes | AC-16 d |
  | M-31 | the unique name is cancelled in place of the id | AC-16 g |
  | M-32 | the end by S-4 is reported or shown as stopped | AC-16 a, AC-4 |
  | M-33 | "time is up" outweighs a result of the worker | AC-16 f |
  | M-34 | "time is up" is kept in memory only | AC-16 h |
  | M-35 | the time counts from the hand-over although the checkpoint has a later progress | AC-16 c |
  | M-36 | the hand-back does not wait for the credential store's step | AC-18 |
  | M-37 | a question left open keeps setting alarms | AC-17 e |

- [ ] AC-13 (the mail connections, BUG-058, AC-1; **red**): with the real `K9MailTransport` against the scripted IMAP server,
  - (a) given "Stop" while the worker waits in a read, `doWork()` is left within 5 s and the run ends as a cancellation;
  - (b) after every end of an attempt (finished, incomplete, retry, failure, cancellation) no mail connection is open;
  - (c) both hold for the second transport after a renewed login (`service/RestoreWorker.kt:661-664`).

  The backup's helper does it (`closingTransport`, `service/WorkerCancellation.kt:92`), around the work of each transport. The known gaps of CNTR-MODERNIZATION-007, Rule 7, hold for a restore as for a backup.
- [ ] AC-14 (a restore that goes on is shown; **red**): Given an unfinished restore that this screen did not start, when the main screen is opened, also in a new process, then:
  - (a) while it runs, the status row shows its progress as for a restore just started, and the button says "Stop";
  - (b) while it waits for its next try, the row shows the running text with the numbers of the checkpoint if that names this request, otherwise "Working" without numbers; the button says "Stop" in both cases (today a waiting entry gives no state, `activity/MainViewModel.kt:306-330`, and only the state `RESTORE` sets the button);
  - (c) "Stop" cancels it in (a) and (b), and AC-1 d and e hold;
  - (d) its end is shown as U-090, AC-11, says;
  - (e) with no unfinished restore the screen shows what it shows today; an ended entry is not shown.
- [ ] AC-11 (gate): unit tests, the 18 coverage floors and lint pass; no floor is lowered and lint has no new issue. The `@Test` count (1254 at `9fff9dc7`, U-090's added) grows by exactly the tests listed by name. `git diff` shows no change under `scheduler/` or in a build file, and in `AndroidManifest.xml` only the one receiver of S-4; no new permission, channel, unique work name or dependency.
- [ ] AC-12 (device, `Pixel_9_Pro`, Android 16, by the orchestrator, after the reviews; no system setting changed, no password typed): DV-1 to DV-7 under "Verification Steps".

### Integration Criteria

- [ ] IC-1: On Android 10 and later the end part is the only production caller of `SmsReceiver.disable`. `MainActivity.onRestoreStateChanged` (`:311-315`) and the start-up check (`:160`, `:497-504`) no longer hand back by themselves.
- [ ] IC-2: The end part is reached from the start of the process (`App.onCreate`, after WorkManager's initialisation at `App.java:243`), from the owner's request for a restore, and from the start of `RestoreWorker.doWork()`, and from the alarm, each without a screen being visible. At a start without the role and with an empty mark it makes no WorkManager query.
- [ ] IC-3: `RestoreWorker` gains only the start of the end part, what tells it that `doWork()` was entered and left, and the closing of its transports (AC-13). Its checkpoint calls, progress and foreground request are U-090's, unchanged. So are its results, with one exception: where a cancel cuts a call, the run now ends as a cancellation within the 5 s (by U-090, AC-13) and not when the call returns.
- [ ] IC-4: The contracts say what the code does, by a change record that comes before the code ("For the change record").
- [ ] IC-5: In `App.onCreate` the end part's step stands after `WorkManager.initialize` and so after `CredentialMigrationGate.prepare()` (`App.java:210`). It opens no credential, does not hold `onCreate` up, and never waits for the gate on the main thread (`CredentialMigrationGate.awaitIfNeeded` does not wait there).
- [ ] IC-6: The time of the last progress and the 10 minutes are read from the places that U-090, IC-4, names; the 10 minutes stand in the code once.

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| new class in `service/` | none | The end part: watches `RESTORE`, ends a restore whose time is up, posts, hands back, sets and removes the alarm |
| new receiver, and its entry in `AndroidManifest.xml` | none | Not exported; lets the end part look (S-4) |
| `activity/MainActivity.java` (`:160`, `:311-315`, `:497-504`) | Hands back on any finished state, only while visible; checks memory at start | Leaves both to the end part on Android 10 and later |
| `activity/SmsDefaultRoleHelper.kt` (`:73-98`, `:127-152`) | Explanation once; hand-back and start-up check need the activity | Explanation each time; the check asks WorkManager |
| `activity/MainViewModel.kt` (`:166-193`, `:224-241`, `:306-330`, `:355-358`) | Observes only a restore that it started; the "Stop" listener too | Tells the end part; removes an old result; observes an unfinished restore when it is created, with "Stop" (AC-14); shows the end by S-4 as incomplete |
| `activity/StatusPreference.java` (`:197-229`, `:300-323`) | Only the state `RESTORE` sets the button to "Stop" | "Stop" also while a restore waits (AC-14 b) |
| `activity/Dialogs.java` (`:361-378`) | One text, one button | The MMS sentence, "Cancel" |
| `App.java` (`onCreate`) | Nothing about restores | Starts the end part (IC-2, IC-5) |
| `service/RestoreWorker.kt` | Nobody can ask whether `doWork()` still runs; its transports are never closed | IC-3, AC-13 |
| `service/WorkerCancellation.kt`, `mail/transport/MailTransport.java` (`:150`) | Comments: only a backup closes its transport | True again |
| `compat/MmsReceiver.java` (`:8-9`) | `onReceive` is empty | Counts (AC-8) |
| `preferences/` | none | The restore mark (S-3); one number for AC-8 |
| `res/values/strings.xml` | none | New strings |

## Existing Behavior to Preserve

- After every restore the previous SMS app is the default again; the app does not keep the role without an unfinished restore, but for the 60 s of R2.
- Every restore asks for the role, also one of the call log only. **This stays on purpose:** the app never requests `WRITE_CALL_LOG` at run time (read: no such request in `app/src/main`), so such a restore may depend on the role for it (not verified).
- A refused role question starts no restore (seen on Android 16, story U-073).
- An SMS that arrives during the restore is stored (`compat/SmsReceiver.java:55-91`).
- The progress notification, id 2, and the restore that goes on without it when Android refuses the foreground (U-075).
- What the screen shows, but for AC-14; the finished text is still visible for about a second.
- The notification of failing automatic backups, id 3 (U-089).
- The way on Android 9 and older.

## How long the app holds the role

While it holds the role, an MMS that arrives is lost. Android sends the announcement to the default SMS app only and leaves fetching and storing to it (read in Android 16's sources: `Telephony.java`, `WapPushOverSms.java`). What the network does later is not known.

| Phase | How long today | With this story |
|-------|----------------|-----------------|
| From the owner's "yes" to the worker's start | Well under a second (run: 34 ms from planning to start) | the same |
| The restore itself | **By far the longest in normal use.** Run on the virtual device: 100 messages in 14.2 s, about 0.14 s each; 8 messages in about 28 s in an earlier run, about 3.5 s each. Every message is fetched, also one that is already on the phone (`RestoreWorker.kt:516-522`). Computed: 500 messages 1 to 30 minutes, 5,000 (limit "All") 12 minutes to almost 5 hours | the same; the owner is told |
| After the end, app visible | About 1 s (run) | the same |
| After the end, app left with Home or closed | **Without limit, until the app is opened again;** if the process lives on after the screen was destroyed, not even then (read: `MainActivityFlowHelper.kt:23`, `MainViewModel.kt:365-370`, `SmsDefaultRoleHelper.kt:148`) | About 1 s |
| After "Stop" | About 1 s | About 5 s at most, and about 1 s more until Android has removed the role; longer in the limits (1) to (4) of CNTR-MODERNIZATION-004, Rule 9 |
| After a lost connection | Four waits, 30 + 60 + 120 + 240 s = 7.5 minutes, and five tries, each up to 120 s or 300 s and more with a silent server; if Android holds a try back, hours. No upper bound | **About 10 minutes after the last progress** if the tries run on time (U-090); usually 10 to 20 minutes if Android holds them back (S-4). Reckoned, not run |
| After a "yes" whose restore never starts (O-6, O-7) | Until the app is opened | 60 s from the next look; without a process the alarm looks, usually 10 to 20 minutes after the tap |
| After the process was killed | Until WorkManager starts the restore again and it ends; or until the owner opens the app, which ends the restore | Until the restore, run again, has ended; if WorkManager does not run it again in time, usually 10 to 20 minutes after the last progress |
| After "Force stop" in Android's settings | Until the app is opened | the same; nothing of the app runs |

**What this story does to keep it short:** the hand-back after Home, after a killed process and after a "yes" without a restore, and the limit of 10 minutes. After "Stop" the role stays a few seconds longer than today, on purpose (B-2). It does not make the restore faster.

### What can still take longer than about 10 minutes without progress

1. **A call that does not end** although U-090's limit closes the connection: the known gaps of CNTR-MODERNIZATION-007, Rule 7, in which a close ends nothing at once, above all an encrypted connection whose closing alert cannot be written (gap 1). `doWork()` then still executes, and B-2 keeps the role. It ends when the call or the process ends.
2. **The alarm comes later than usual.** In Doze Android lets such an alarm through only every 9 to 15 minutes. If the owner has restricted the app's battery use, or Android has put the app into its most restricted class because it is hardly used, it can take up to a day or until the app is opened.
3. **The phone is off,** or was restarted and not yet unlocked.
4. **"Force stop"** in Android's settings: the alarm is gone and nothing of the app runs until it is opened.
5. **No alarm stands and no process runs.** Two narrow orders: the process ends between the emptying of the mark and the hand-back (O-13); or the question was left open for so long that its alarm has gone off, and after the "yes" neither the screen nor the process comes back (O-6). The next start of the app gives the role back.

Not a case of these: a slow restore. Each handled message starts the 10 minutes anew, so a restore that handles one message every 9 minutes keeps the role for as long as it takes.

## Verification Steps

Unit tests: by the table of each criterion. Device, with the app's settings read before and put back after, and 100 items per restore as in story U-073:

1. **DV-1, end with the app open:** delete one test SMS, restore. Read: the notification and its numbers; that it is still there after the process has gone; `dumpsys activity exit-info` (expected reason: permission change, not "user requested"); the role holder; the time from the worker's result to the role's change (expected about 1 s, at most 5 s).
2. **DV-2, end after Home:** the same, Home right after the start, the app not opened again. Same readings.
3. **DV-3, "Stop"** during the restore: "Restore stopped"; from the log the time from the tap until `doWork()` was left (at most 5 s) and until the role's change. That the tap falls into a waiting read cannot be forced here; AC-13 proves that case.
4. **DV-4, a killed process:** during a restore `run-as com.zegoggles.smssync kill -9 <pid>` (debug build). When WorkManager runs the restore again, open the app: it shows the progress and "Stop" (AC-14). The role stays until the end; one result notification.
5. **DV-5, permissions and backups:** `dumpsys package` before, during and after a restore, POST_NOTIFICATIONS included, and with call log backup on if its permission is already granted. After the hand-back a manual backup ends in "Done", and an SMS sent to the emulator starts an automatic one (BUG-040, AC-5).
6. **DV-6, an SMS during a restore** (`adb emu sms send`): it is in the Messages app afterwards, once.
7. **DV-7, the alarm:** `dumpsys alarm` during a restore lists one alarm of the app, inexact and allowed while idle, for the 10th minute; none after the end. In a second restore the process is ended as in DV-4: the alarm still stands.

**Not to be shown on this device, and to be recorded as such:** an incoming MMS (the emulator cannot send one: assumed), refused notifications (a system setting), what a locked screen shows, an incomplete restore and the end by S-4 (both need a lost connection; the plan may name a way without a changed setting), a phone of the owner.

## Platform Work Breakdown

| Platform | Scope | Agent |
|----------|-------|-------|
| Android (Kotlin, Java, WorkManager, Robolectric) | AC-1 to AC-11, AC-13 to AC-18 | Developer |
| Contracts | "For the change record", before the code | Orchestrator, Artifact Librarian |
| Device | AC-12 | Orchestrator |

## Technical Context

### What this story takes from U-090 (its draft of 2026-12-27; not built yet)

U-090, IC-4, is the one place that names what this story receives; the keys stand in the table of its AC-10. If this section and IC-4 differ, IC-4 holds.

| # | Taken | Used for |
|---|-------|----------|
| N-1 | AC-10: the states, the five counts and the reasons, in every end of a request whose list was read; a failure without `state` never read a list | AC-4, every row but "Restore stopped" |
| N-2 | IC-4 and D-2: the checkpoint names its request, holds the same counts and stays after a cancel. (The last progress, U-090's other source, is gone when an attempt ends) | "Restore stopped"; AC-14 b |
| N-3 | AC-9: an SMS that the phone rejects is not counted as restored and ends the restore as incomplete | AC-1 j; F-5 |
| N-4 | AC-13: a `MailException` in a cancelled restore ends it as a cancellation | AC-13 a |
| N-5 | IC-4: the time of the last progress in the checkpoint, the 10 minutes, and the reason of an end by the limit. Being written by U-090's author; it has to survive a restart of the phone | S-4, AC-16; the sentence of AC-4 |

If U-090 is built differently, the plan of this story follows it; this story does not change the worker's rules.

### Facts

| # | Fact | Basis |
|---|------|-------|
| F-1 | At the hand-back Android removes the role about 1 s later and kills the process: "permissions revoked", with the app in front | run: `sprint-025/U-071/evidence/IC5-devices.txt`, F-1; again in `sprint-025/U-073/evidence/IC3-to-IC6-emulator.txt`, step 7 |
| F-2 | WorkManager had recorded the result 6 to 12 ms after the worker's last line | run: the same two logs |
| F-3 | The screen hands back only while it is at least started; a stopped screen collects nothing | read: `activity/MainActivityFlowHelper.kt:22-31` |
| F-4 | The view model's observer ends with the screen; the "Stop" listener too | read: `MainViewModel.kt:365-370` |
| F-5 | An insert that Android refuses does not fail: it returns an address that ends in `/0`, and the worker counts it today (U-090, AC-9, ends that) | read: `ContentProvider.java:1893-1900` of Android 16; `RestoreWorker.kt:461-463`. That this happens to an app without the role is general knowledge, not run |
| F-6 | WorkManager takes only an exit with reason 10 for a forced stop; a permission change is reason 8 | read: `ForceStopRunnable` 2.12.0; `ApplicationExitInfo.java:125`. That this kill is recorded with 8 is assumed (DV-1) |
| F-7 | READ_SMS and POST_NOTIFICATIONS were still granted after a restore; RECEIVE_SMS had come with the role | run: the two logs of F-1 |
| F-8 | In WorkManager 2.12.0 a request, a cancel and a query run one after the other on the same serial queue, and REPLACE cancels and deletes the old entries in the transaction that stores the new request | read: `WorkContinuationImpl.java:189-196`, `StatusRunnable.kt:71`, `EnqueueRunnable.kt:53`, `:240-250` |
| F-9 | An ended entry stays listed for at least a day unless a new request replaces it | read: `WorkDatabase.kt:171-201` |
| F-10 | A cancel leaves a request that has already ended untouched | read: `CancelWorkRunnable.kt` ("`!it.isFinished`") |
| F-11 | WorkManager plans a waiting try twice: by a timer in the process and by a job with a minimum delay, not kept over a restart of the phone; for that it has a receiver of its own, switched on while work is unfinished | read: `GreedyScheduler.java:153-160`, `DefaultRunnableScheduler.java:48`, `SystemJobInfoConverter`, `UnfinishedWorkListener.kt:65` |
| F-12 | `setAndAllowWhileIdle` asks for no permission, is never exact, and in Doze can be held for "such as 15 minutes"; alarms are cleared by a restart of the phone; an exact one needs SCHEDULE_EXACT_ALARM | read: `AlarmManager.java` of Android 16, `:63`, `:1205-1217`, `:1309`. The usual delay of up to 10 minutes, the 9 minutes in Doze and the battery classes are general knowledge; the server side is not in the SDK's sources |

### Stated limits

1. A result is not told if the process ends between the end of a restore and the post, and WorkManager has cleaned up the entry before the next start; nor if the owner asks for a new restore first (O-10).
2. After a killed process the next look comes from WorkManager, Android, the owner or the alarm. After O-13, if the mark was already empty, there is no alarm: the role then goes back at the next start.
3. If the app is left while a restore is waiting for its next try, nothing outside the app says so until it ends, at the latest by the limit. The app itself shows it when it is opened (AC-14).
4. In the second between the hand-back and Android's removal of the role, an SMS would be sent to a receiver that is already switched off. This is so today at every restore; what Android then does is not known.
5. An MMS that arrives while the app is the SMS app without a restore (chosen in Android's settings) is lost and not counted.
6. After O-7 the owner is not told that no restore was started; the screen offers Restore again.
7. The 10 minutes follow the phone's clock (N-5). Set forward, it ends a waiting restore early; set back, it ends it at once or up to as much later as it was set back, at most about a minute (S-4).
8. In O-20 the notification can say "incomplete" although the try had just handled the last message. A new restore then finds everything on the phone.

### For the change record (before the code)

| Where | Sentence today | Why it changes |
|-------|----------------|----------------|
| CNTR-MODERNIZATION-006, lines 50-51 | "There is exactly one instance per process, and it is the sole source of truth for "what is the current sync state"" | Whether a restore has ended is asked of WorkManager and of the worker |
| CNTR-MODERNIZATION-006, lines 170-171 | "The "is a sync running?" query that `isServiceWorking()`/`isServiceIdle()` answered today becomes `repository.state.value.isRunning()` — a read of this single source of truth." | Not for the hand-back of the role; the example at line 430 needs the same exception |
| CNTR-MODERNIZATION-004, line 371 ("Known gap") | "No story owns the rest of this gap." | The end of a restore is told outside the screen from now on |
| CNTR-MODERNIZATION-004, line 357 (Rule 7) | "A restore's transport is not closed at a cancel (CNTR-MODERNIZATION-007, its Rule 7): a cancelled restore unwinds when its call returns." | It is closed, as a backup's (AC-13). Also "The worker therefore closes a backup's mail transports" in the same rule |
| CNTR-MODERNIZATION-007, lines 641-644 (Rule 7) | "**A restore** does not close its transport, neither at a cancel nor at its end (ruling 208; BUG-058): the thread of a cancelled restore goes on until its call returns, and a restore leaves its pooled connections open until the server drops them." | The same. U-090 changes the part on a lost connection first |
| CNTR-MODERNIZATION-007, line 349 ("Previous version") | "it is called in one place, a helper of the backup worker (`closingTransport`) that only `BackupWorker` uses" | `RestoreWorker` uses it too. The line tells the history of v4: a new version entry says it, the old one stays |
| CNTR-MODERNIZATION-004, line 367 ("Process death is not an error") | "A non-terminal `OneTimeWorkRequest`/`PeriodicWorkRequest` is re-executed by WorkManager after process death/reboot; restore resumes from the durable checkpoint. No restart machinery in the worker." | Not a restore whose 10 minutes have run out: the app ends it. U-090 changes the part on the checkpoint |
| CNTR-MODERNIZATION-004, line 370 ("A cancel and a system stop end differently") | "after "Stop" on the screen `CANCELLED`" | Stays true, but `CANCELLED` no longer means "Stop" alone: a restore that S-4 ends is `CANCELLED` too, and is told and shown as incomplete |
| DES-MODERNIZATION-005, line 199 (ADR-005-A) | "Adopt AndroidX WorkManager as the single background-execution API." | A dated note: one alarm stands beside it. It plans no backup and no restore, it only lets the app look at a waiting one |

Line 369 of CNTR-MODERNIZATION-004 is changed by U-090 (a `MailException` in a cancelled restore); this story relies on it and does not change it.

**To be added,** because no contract says anything of it: to CNTR-MODERNIZATION-004, Error Handling, one bullet "The end of a restore" (who posts, the order S-2, the restore mark with R1 to R4, the limit of 10 minutes with its alarm, id 4, the limits above). In line 359, limit (10), "the run goes on without its notification" stays true and should say "its progress notification". No operation, signature or work request changes. Line 48 of CNTR-MODERNIZATION-006 (who publishes a state) stays true: `MainViewModel` shows the end by S-4, the end part publishes nothing.

### Working assumptions (the story does not wait; named to the product owner at the close)

- WA-1: the texts of AC-4, AC-7 and AC-8, and the default channel with its sound. The words follow U-090's for the screen (its WA-2); if the owner changes those, these follow.
- WA-2: the answers to Q-1, Q-3 and Q-4 (Notes).
- WA-3: 60 s for "asked" (S-3). It has to be longer than the time from the start of the process until the screen has received the "yes" (assumed: a few seconds).
- WA-4: "about 10 minutes" is met by an alarm that usually comes 10 to 20 minutes after the last progress when Android holds the tries back (S-4).

## Supporting Documentation

- REQ-MODERNIZATION-017, AC-10 (role hand-over and hand-back; the original SMS app is the default again).
- BUG-040, BUG-018 (Technical Context, on the role), BUG-058; decision appendix, Record 110.

## Integration Contract References

- CNTR-MODERNIZATION-004: unique-name table (`RESTORE`), Rule 7, Rule 9, Error Handling ("One notification after a day of failed automatic backups" as the model; "Process death is not an error"; "A cancel and a system stop end differently").
- CNTR-MODERNIZATION-006: the state shown on the screen.
- CNTR-MODERNIZATION-007: Rule 7 (closing a transport, time limits, known gaps); Rule 6 (AC-9).

## Implementation Notes
<!-- Added by agents during build -->

**Orchestrator note, 2026-12-27: the product owner's answers and ruling 254 (Record 111).** 
- **Q-2, answered by the product owner:** keep trying for about 8 minutes, as today; the app holds the SMS role meanwhile.
- **Q-1, Q-3 and Q-4:** the working assumptions stand (the MMS sentence before every restore; a missed MMS is named at the end; nothing is shown if notifications are off). They are named to the product owner at the close.
- **SC-1 is taken into this story:** a restore closes its mail connections when it ends and when it is cancelled, by the helper that the backup uses, with a criterion of its own (BUG-058, AC-1). Without it "Stop" could leave the role with the app for minutes. The planner adds the criterion and the sentence of CNTR-MODERNIZATION-007 to the change record. The rest of BUG-058 stays there.

**Ruling 255 (orchestrator), 2026-12-27, on the review of the four stories (two FAILs: one Blocker each in U-090 and U-091; ten Shoulds):** all Blockers and Shoulds are taken into the stories before their plans. For this story: B-2 (a stored note "asked for a restore", with a time limit, so that the end part never takes the role from a restore that is about to begin), S-6 (the criterion, the fault and the contract sentences for closing the connections), S-7 (the start of the worker starts the end part), S-8 **by observing**: a restore that goes on after the app was opened again is shown with its progress and with "Stop"; C-7 to C-11.

**Ruling 257 (orchestrator), 2026-12-27:** the story's reading of ruling 255 is confirmed: the time limit of the stored note runs from the moment at which the app is seen to hold the SMS role, not from the writing of the note, because Android's question can stay open for any time. 60 s stand as a working assumption (WA-3). An overall limit for the time that a restore may hold the role after a lost connection has been proposed to the product owner (about 10 minutes without progress); until there is an answer the story is built without it, as U-090, L-8, says.

**Product owner's decision, 2026-12-27 (ruling 262): an overall limit for a restore without progress.** It replaces the answer "keep trying" of the same day, which was given for "about 8 minutes", and ruling 257's "built without it". The restore keeps trying after a lost connection, but **after about 10 minutes without any progress it ends as incomplete, the SMS role goes back, and the owner is told.** A new restore begins from the start and skips what is there.

- *Progress* = one more message handled (restored, found there, or given up on). The time runs across the attempts and the waits between them, and starts anew with each handled message.
- U-090 carries the rule while a worker runs. This story makes sure that it also holds while **no** worker runs (a wait between attempts, a wait for the network, a process that has ended), as far as Android allows, and says plainly what remains.

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

### Questions for the product owner

None is open.

| # | Question | Answer |
|---|----------|--------|
| Q-1 | Explain before every restore that picture messages arriving meanwhile are lost? | Working assumption: yes, each time. It costs one tap for each restore; shown once only, the owner would never see it, because his phone has already noted the explanation as seen |
| Q-2 | After a lost connection keep trying, with the SMS role held? | **Answered by the product owner (ruling 262): yes, but after about 10 minutes without progress the restore ends as incomplete, the role goes back and he is told** (B-4) |
| Q-3 | Say at the end that a picture message arrived and was not saved? | Working assumption: yes. A number, never a sender |
| Q-4 | If notifications are off for the app, the result is shown nowhere once the app has closed. Acceptable? | Working assumption: yes for now, as for the notification of failing backups |

### Scope concerns

- **SC-1, closing a restore's mail connections:** part of this story by ruling 254 (AC-13).
- **SC-2, a restore that runs without the role,** for instance because the owner makes another app the SMS app meanwhile: U-090, AC-9, ends it as incomplete at the first rejected SMS. This story adds the notification (AC-1 j, AC-15).
- **SC-3, storing the MMS: it does not need to be in this story.** The app would have to read the announcement, fetch the message over the mobile network for the right SIM card, take it apart, write it into Android's MMS store in several tables, try again after a failure and confirm to the network. It has no code for any of this; not even a restore writes MMS (README, line 20). It could not be tried on the virtual device (assumed). That is a story larger than this one, for messages that arrive in a short and rare time. The cheap remedies are here: hold the role shorter, say it before, say it after.
- **SC-4, for U-092: both stories add something to the start of the process.** If the app starts with the role of an ended restore, the process is killed about a second later (after "asked" has run out, about a minute later). What U-092 plans must be with WorkManager by then, or be found again at the next start.

- **SC-6, size: too much for one build.** Recommended cut, along a line that leaves each part whole:
  - **This story:** the hand-back, the result, the limit and the closing of the connections: AC-1 to AC-6, AC-9 to AC-13, AC-15 to AC-18.
  - **A new story after it:** what the owner sees around it: the MMS sentence before and the count after (AC-7, AC-8), and the running restore shown again (AC-14), with M-12 to M-14, M-25 and M-26.

  Between the two the app is safe: a restore that goes on by itself keeps its role and is reported, but the reopened screen does not show it; a tap on Restore replaces it (O-11). Until this is ruled, the story stands whole.

### Not verified

- **Nothing was run for this story.** Every "red" and "guard" is derived from the code. What is marked "run" comes from the two device logs of F-1 and from BUG-018.
- That a posted notification outlives this kind of kill, and that the permission to post stays if the owner had not granted it himself: if the role brought it, Android could take it and the notification away again (DV-1, DV-5).
- How the kill is recorded, and that waiting jobs outlive it (F-6; DV-1, DV-5).
- U-090 was read as a draft; none of its keys or states exists yet, and its part on the limit was still being written.
- That an incoming MMS reaches the receiver on the owner's phone, and in the form of AC-8. The two message types are read in Android 16's sources (`PduHeaders.java:42`, `:104`, `:108`); that the type stands first is general knowledge.
- That a screen created again loses the role before the answer arrives (AC-3 d): read from the order of `onCreate` and `onActivityResult`, not run. That Android's question closes when the app is swiped away (O-4) is assumed.
- How late the alarm comes on the owner's phone, and that it starts a process that is gone or frozen: general knowledge, not run (DV-7 shows only that it stands).
- That an SMS or MMS which reaches the sleeping app lets it look earlier: likely, because it starts or thaws the process; not counted on.
- Whether a restore of the call log needs the role for its permission.
