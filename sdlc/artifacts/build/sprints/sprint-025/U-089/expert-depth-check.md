---
artifact_type: gate-result
gate: expert-depth-check
gate_id: "expert-depth-check"
checkpoint: plan-gate
story_id: "U-089"
verdict: PASS
verdict_detail: "PASS on the second, limited pass (0 Blocker, 1 Should, 3 Could, 1 Observation). B-1 and S-1 are resolved: limit C and limit E are true of the code, and no leftover of the old sentence stands as a statement. P2-1: the 15 minutes do not begin again at a settings event, the new trigger can run at once; words only. Four places of the first pass are corrected"
severity: warning
iteration: 2
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-26T19:13:08Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-089/plan.md (iteration 1 with Amendments A1 and A2, working tree, blob 3a121317eb031c53c003d5f33d77bb9f8ce8d8ee)"
base_commit: "29db9ff8"
blockers: 0
---

# Gate Report: expert-depth-check — U-089

## Second pass: PASS

**Limit C and limit E now say what the code does. The build can start on this text.** One Should is left, a clause on the content trigger; it can be corrected without another round, because nothing in the build, the tests or the contract rests on it.

**Scope (ruling 235 (6)):** B-1, S-1 and what Amendment A2 changed. Sections 4 and 5 of the plan are the same text as in blob `e87962b8…`, and the tool taken out of the new text has the blob `ef85fc3d…` (both **run**). So the runs of the first pass hold for this text.

### 1. B-1: resolved

| Statement (3.7; 3.8, C; SC-10) | Judged |
|---|---|
| 510 s and 630 s and the time of five attempts; the next trigger at 900 s | True (run in the first pass with WorkManager's own reckoning; the code read) |
| Replaced first only from 390 s or 270 s for the five attempts, about 78 s or 54 s each | True: 77 s gives up at 895 s, 79 s at 905 s; 54 s at 900 s |
| With 30 minutes or 1 hour it is put off before it has started | True |
| A server that takes the connection and says nothing is slow enough: more than 1100 s | True: five reads of 120 s and 510 s are 1110 s |
| Failures that ask for no retry are not kept back by slow attempts; with the long delay nothing starts, a known refusal included | True (read) |
| With a regular schedule neither case keeps the notification away | True: `REGULAR` has its own name and no trigger replaces it |
| The option cures case (a), not case (b); so does a post at a retry | True (reasoned) |

**Leftovers.** I searched the plan for the old sentence and its variants. It stands only where the plan quotes it as untrue. The option's table, R16, hand-over 8, section 14, the head and the Verdict agree with 3.8. The contract's limit (3) stays untrue until the close, as ruled; the plan says so in 3.8 and section 11.

### 2. S-1: resolved

Limit E is true as worded.

- **"Each kind that it looked through gets the time":** true. The run dates the kinds it queried without a refusal; a kind that is off or was not queried keeps its time.
- **The two ways without a deletion** were read by the plan's author and run by nobody. **I ran both now,** with the real worker, after a day of refused logins with the notification shown:

| | The next backup | Calls to the server | Afterwards |
|---|---|---|---|
| After a Skip that passed over the waiting SMS | success | none | nothing shown, no stretch, SMS dated |
| SMS switched off, MMS on with nothing to send | success | none | nothing shown, no stretch, MMS dated |

The Skip itself left the notification and the stretch, as AC-3 (b) asks.

### 3. What the amendment's author found beyond me

| Finding | Judged |
|---|---|
| Connecting is given up after 30 s for all addresses together | **Right; I was wrong.** One clock runs over the whole loop (`ImapConnection.java:213-233`), and each try gets what is left of it (`:883-890`) |
| A settings event while auto backup is on registers the trigger anew | **Right, and I had missed it.** But the consequence is worded the wrong way round: P2-1 |
| "A known refusal is not affected" is untrue in case (b) | **Right, and I had missed it** |
| An attempt makes at most two commits | **Right:** the kinds' times, and then one of three: the stretch's time, the note, or the removal of both. A failure that stores the time cannot post in the same attempt. I had passed over the plan's "three" |

**Corrected in my first pass,** each marked there: the connect limit (section 4), "at most once in 15 minutes" (section 4 and B-1), the known refusal (B-1), and that limit E needs a deletion (S-1).

### 4. The sentences on what was run

**My runs are cited exactly** in the head, sections 6 and 13 and R1 to R9: the counts, the one existing test that fails by my set-up, M-4 to M-6 in the first set-up, M-26 with the tests compiled again, the probes, the API levels, the times. What they do not show is said beside them: no Gradle, no generated code, no coverage, no lint, no device, Android 15 alone for the platform's code, and process ends that were thrown errors. What the plan says of the other two gates' runs I did not check.

### 5. Findings

**Blocker:** none.

**Should**

- **P2-1. After a settings event the 15 minutes do not begin again; the new trigger can run at once.** Amendment A2, item 2 of "Found beyond the gates": "The 15 minutes between two triggers begin again when a settings event is handled"; 3.7: "so the 15 minutes can begin again there". Run now: a trigger that has just run may run next after 900 s; the same trigger cancelled and registered anew, as `App` does it, may run after 0 s. So the next message can replace the backup sooner than the table says, not later. 3.8 has it right ("can shorten that"). **The amendment says, in both places:** "a settings event that is handled while auto backup is on registers the trigger anew, and the new one can run at the next message, without a wait of 15 minutes". It touches one backup after each such change and no conclusion of the plan, which is why it does not hold the build up. The addition to CR-026 should take these words if it takes the clause.

**Could**

- **P2-2.** 3.7: "An upload that breaks off after more than a minute is slow enough too." With the default delay it takes about 78 s, with 3 minutes about 54 s; between them the sentence is not true. Say "after about 78 s (54 s)".
- **P2-3.** The 30 s begin after the server's name has been looked up (`ImapConnection.java:196`, `:213`: read). How long a lookup can hang is the platform's. Say "after the name has been found".
- **P2-4.** 3.8, E, "run by nobody" can now cite section 2 above.

**Observation**

- **P2-5.** 3.8, limit 8: "the login data are not carried over". That holds for Android's cloud backup, where the exclusion was made for it. BUG-042 records that the exclusions do not cover a direct transfer to a new phone on Android 12 and later. I did not look into what the app can do with the file there. My C-3 has the same gap.

### 6. Not verified in this pass

- Read: every line that the amendment added or changed. Not read again: the unchanged text. The sentences taken from the other two gates' reports were not held against those reports.
- Section 11's list for CR-026 was not held against CR-026; it is the contract verification's.
- The planned tests were not run again, because neither they nor the code changed.
- No slow or silent server was tried: the 30 s and 120 s are read. No Gradle, no device; nothing ran under the real WorkManager on Android.

## Phase Completion Report
---
story_id: "U-089"
phase: "plan-gate/expert-depth-check"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-089/expert-depth-check.md"
errors: []
notes: "Second, limited pass on blob 3a121317 (Amendment A2, ruling 235). B-1 and S-1 resolved; limit C's figures and limit E are true of the code, limit E's two ways without a deletion run now with the real worker. 0 Blocker, 1 Should (P2-1: after a settings event the new content trigger can run at once, it does not wait 15 minutes; words only, no new round needed), 3 Could, 1 Observation. Four places of the first pass corrected and marked. The contract's limit (3) stays untrue as worded until the addition to CR-026 at the close, as ruled."
---

---

# First pass (plan blob `e87962b8…`): FAIL, on one sentence; the design holds

*Kept as written, with the corrections of the second pass marked "Corrected in pass 2".*

**The rule, the store, the place and the notification do what the plan says. I found no order of events that posts falsely, posts twice beyond the stated exceptions, stays silent where the criteria promise a notification, or changes a backup's result.**

**The Blocker (B-1) is a limit that the plan and the contract state too widely.** Both say that with the regular schedule "Never", a connection error and steady messages, no backup ever gives up and nothing is posted. In the ordinary case it does give up, about nine minutes after the first message, and the notification comes. The product owner is being asked about this limit (SC-10), so the wording matters. **It needs new sentences in the plan and in CR-026's addition; no code, test, injection or blob changes.** I class it as a Blocker because the gate's rules name this case: an untrue sentence of the plan on which a contract rests.

**What is new since the plan: its tests have been run.** I compiled the planned change in a clone and ran it with JUnit directly, without Gradle:

| Run | Result |
|-----|--------|
| The 56 tests on the complete change | all pass |
| The red run (`stub`) | 45 fail, each at the line and with the value the tool holds |
| After the rule alone (`rule`) | 17 fail, as the tool holds |
| Each of the 41 injections | the plan's own judge says `matches` for all 41 |
| The 1164 existing tests on the complete change | 1161 pass, 2 skipped, 1 fails for my set-up's sake and fails the same way without the change |

This does not replace the build's Gradle runs. It says that the derived sets are right.

Three kinds of evidence are kept apart: **run** (mine: desktop Windows, JDK 25, outside Gradle and outside a device), **read** (the app's code, the plan, or class files), **reasoned** (from what was read; general knowledge is named as such).

## 1. What I did

| | What | Kind |
|---|------|------|
| Plan, story, contract | The plan in full except the tool's listing and steps I4 to I6; the story in full; CNTR-MODERNIZATION-004's bullet in full | read |
| Tool | Taken out of the plan (blob `ef85fc3d…`), applied in a clone of `29db9ff8` up to `state final`: every blob as stated | run |
| Test set-up | The main and test files compiled against the class files of the last build; the resources linked with the four new strings; `App`'s superclass set as Hilt's build step sets it; Robolectric 4.18.1 offline | run |
| State probe | The planned `BackupFailureNotice` and `DataTypePreferences` themselves, over a settings double with a memory and a file, in every order of four out of 26 events and in 60,000 random orders of 16 | run |
| Thread probe | The same classes with real settings, two or three threads and the main thread at once | run |
| Worker probes | Six cases with the real `BackupWorker` that the plan has no test for; the notification at API 24, 34, 35 and 37 | run |
| WorkManager 2.9.1 | `WorkSpec`, `WorkerWrapper`, `SystemJobInfoConverter`, `CoroutineWorker`, `Result.Retry`; its next-run reckoning also run | read, run |
| Android | `NotificationManagerService`, `PreferencesHelper`, `PermissionHelper`, `NotificationAttentionHelper`, `NotificationManager`, `SharedPreferencesImpl` of Android 15, from the class files the tests run on | read |
| App code | `BackupWorker.kt`, `BackupTurn.kt`, `WorkerRetry.kt`, `WorkerCancellation.kt`, `WorkManagerScheduler.kt`, `BackupTriggerWorker.kt`, `App.java`, `DataTypePreferences.java`, `BulkFetcher.java`; parts of `BackupItemsFetcher.java`, `MainSettings.java`, `Preferences.java`, `MainActivity.java` and the fixtures | read |

## 2. The rule as a state machine (area 1)

**Run, on the planned classes, not on a model.** The 26 events: attempts that fail, are refused or complete, with and without a retry, of `INCOMING`, `REGULAR`, `MANUAL` and `BROADCAST_INTENT`; a run that did nothing; a failed Skip; auto backup off with and without the event, and on; Reset; notifications off and on; a swipe; the clock 30 hours back and 400 days forward; a process that ends before or after a write (six places), and right after the switch-off's `apply()`. After every event the store, the kinds' times and the shown notification were compared with the contract's words, written down a second time.

| Invariant | Broken in |
|-----------|-----------|
| No second post in a stretch, but after a process end between post and note | 0 of 2,787,904 events (456,976 orders of four; 60,000 orders of sixteen) |
| No post before 24 hours, but after the clock was set forward | 0 (121 posts came early, each after the clock's jump) |
| A post whenever the words ask for one | 0 |
| No stretch, note or notification left by a complete backup | 0 |
| No failure counted while auto backup is off | 0 |
| Never a note without a stretch | 0 |

- **A process end after the switch-off's `apply()`** kept the old stretch, as limit (11) says.
- **Cancelled attempts** do not reach the class; tests C22 to C24 show that. C23 and C24 were seen failing under M-14 and C22 under M-34, as planned.

**Two attempts at once (run).**

| At the same moment | Rounds | Ends |
|--------------------|--------|------|
| Two automatic attempts give up after 25 hours | 1,750 | exactly one post, noted, in each |
| A failure and a complete backup | 250 | either a new stretch and nothing shown (116), or nothing at all (134) |
| A failure and the switch-off on the main thread | 250 | nothing stored, nothing shown, in each |
| A failure and Reset | 250 | a new stretch, nothing shown (194); or a notification without a stretch (56): the contract's second exception |
| Two failures, the switch-off and Reset | 200 | nothing stored, nothing shown, in each |

No deadlock. Read: the notice's lock is always taken before the store's, never the other way round, and the turn has been given back by then.

## 3. The clock (area 2)

- **Time zones and daylight saving** change nothing: the times are milliseconds since 1970 (read). Only the text's dates follow the zone.
- **"In the future becomes now"** happens only at the next failure (run). Until then the old time stands.
- **A wrong clock at a restart** can do two things (reasoned): a first failure stored with a time years back lets the next attempt that gives up post at once, which limit (10) names; and a kind can be shown with a date of the wrong year, which nothing names (O-7).
- **A clock that counts from the start of the phone** is not discussed in the plan. It begins again at each restart, so it could not measure a day alone. The phone's clock is the right choice.
- **How often it can come:** at most once in a stretch, and a stretch needs a day, so about once a day at worst, if one backup in between is complete.
- **The day also runs while nothing starts.** Two failures 26 hours apart with nothing between them post the notification (run; C-1).

## 4. WorkManager (area 3)

- **Read:** a periodic work that fails begins its next period with attempt 0; a retry waits 30 s × 2^n from the end of the attempt; two retries are equal by class; a stop cancels the job that the place asks.
- **`doWork` returns** on a thread of the default dispatcher, so the commits do not touch the main thread.
- **A stop between the place's question and the return** (reasoned): the attempt has been counted and WorkManager runs the work again. At worst one failure too many in a stretch that exists anyway.
- **The owner's own case, a 2-hour schedule with an incoming trigger:** `REGULAR` is never replaced and gives up in each period, 450 s and its attempts' time after its start. A lasting failure is reported about 24 to 26 hours after its first attempt. `REPLACE` of `INCOMING` plays no part.
- **Manual against automatic:** they share the turn, not the place's lock; a manual failure counts for nothing (C26, C27).

**The regular schedule "Never" (B-1).** The content trigger is itself periodic work of 15 minutes, so it cannot replace an `INCOMING` backup sooner than 15 minutes after its last run, however many messages come. (Corrected in pass 2: unless a settings event registers the trigger anew in between; the new one can run at once.) WorkManager's own reckoning, run:

| Incoming delay | Each attempt lasts | The fifth attempt gives up after | Earliest replacement | |
|---|---|---|---|---|
| 1 minute (default) | 0 to 1 s (host unknown, connection refused) | 510 to 515 s | 900 s | gives up |
| 1 minute | 60 s | 810 s | 900 s | gives up |
| 1 minute | 77 s; 79 s | 895 s; 905 s | 900 s | gives up; replaced |
| 3 minutes | 30 s; 54 s | 780 s; 900 s | 900 s | gives up; replaced |
| 30 minutes, 1 hour | any | — | 900 s | **never starts** while messages keep coming |

An attempt lasts that long when the server takes the connection and does not answer (the read limit is 120 s: read. Corrected in pass 2: connecting is given up after 30 s for all addresses together, not for each, so an address that never answers does not make an attempt that slow). Android can also stretch the waits. The plan's own device step (section 10, step 1) has an `INCOMING` backup give up after "about eight and a half minutes".

## 5. The notification on Android (area 4)

**Read in Android 15's class files; the contract holds most of this as general knowledge (C-5):**

| Statement | Found |
|-----------|-------|
| The first question is "no" while the permission is missing | `areNotificationsEnabled` asks `POST_NOTIFICATIONS` for the app's uid. Refused and never asked give the same answer |
| A blocked channel stays blocked although `App` creates it at each start | An existing channel's importance is only ever lowered, and only while the owner has changed nothing |
| A post for a channel that does not exist | Dropped with a log line; the app gets no exception. So it is noted as posted, as limit (8) says |
| "Alert once" | A second post under a shown id makes no sound |
| A tap | Removes a notification that has the auto-cancel flag |

- **Run at API 24, 34, 35 and 37:** text, lock-screen version, intent and flags are the same; at API 24, without channels, the post and "not allowed, then allowed" work too. The plan had this as not run.
- **`notify` throwing:** `SecurityException` is caught at the post; a dead system server and a bad icon give other `RuntimeException`s, caught one level up (read).
- **Another app** cannot change or read the intent: it is explicit, immutable and without extras (run, N11). An app with notification access reads the dates and nothing else.
- **Ids:** 3 is used by nothing else of the app (searched by the plan; N12).
- **Do Not Disturb, a work profile, battery saver, a locked device** (general knowledge): the notification waits or is shown silently as any other of default importance. Battery saver delays the backups, not the post.

## 6. What is stored and shown (area 5)

- Five keys: two times of day, a flag and three times. No message, address, folder, account or server text (read; N9 looks at every extra of the notification and its public version).
- **No path puts untrusted text into the notification.** The function is given a time and reads the kinds' names, the stored times and its own strings (read).
- **At a refusal** the other kinds show the time of the attempt that posts. SC-8 names it; it is right as described.
- **Android's backup** carries the note as well as the time (C-3).

## 7. The settings event, Reset, the removed account (area 6)

- **Limit (11) is right.** An `apply()` changes the memory at once and queues the write; a `commit()` writes the whole memory (read in Android 15's class file). So the kept stretch survives only if the process ends before any later write.
- **The setting's own write** is queued before the event is handled, and both go through one queue in order. Losing the first and keeping the second is not possible; losing both is the plan's addition (ii).
- **A removed account** forgets the stretch, then switches auto backup off without the event. Attempts that end afterwards find the setting off and are not counted (C25). The notification stays, as AC-3 (d) says.
- **After Reset** the next stretch replaces a notification that is still shown, silently (C-2).

## 8. Cost and harm (area 7)

- **Rule 9's 5 s are not touched:** the turn has been given back, and a cancelled run skips the place (read).
- **An exception in the place** cannot change the result: every `RuntimeException` ends in a warning (N16, N17; M-21 and M-40 were seen failing). An `Error` leaves `doWork`, as the plan says. The place does not suspend, so no cancellation can arise in it.
- **Time:** about 28 ms after a complete backup on my machine, nearly all of it one write to disk. The main thread waited 35 ms at the median and 325 ms at most for the lock while a worker's thread did nothing but the place (O-2).

## 9. The tests I trusted least (area 8)

Read line by line, then run.

| Test | Could it pass for a wrong reason, flake or hang? | Judged |
|------|--------------------------------------------------|--------|
| C24, C23 (cancelled, with a result) | The watcher thread ends with the work. Both failed under M-14 with the planned values and came out as planned in every other run | Sound |
| N16, N17 (the mocked manager) | The mock answers `null` for the channel, which counts as "not blocked"; each count of warnings is of one text. Both failed as planned under M-40 and M-21 | Sound |
| N18, N13 to N15 (allowed or not) | The shadow's flag, not the permission, answers. The plan says so | Sound for what they claim |
| A1, A2 (outside `service/`) | Real `App`, real event, main looper. Failed under M-17 and M-36 | Sound. See O-5 |
| The bench's clock and `ended` | A fixed clock for each attempt. A wrong end fails as "fixture: …" | Sound, but "no test can hang" is too much (C-4) |

**One thing about timing.** In my first set-up, which loaded classes very slowly, the first test of a class ran past the fixture's 60 s three times ("the REGULAR attempt has not ended within 60000 ms"). With a normal set-up the whole class takes 8 to 21 s. In story U-088's Gradle evidence a first test took 5 to 9 s. The margin is ample; the text is one that row D5 already names (O-4).

## 10. What would surprise the owner (area 9)

1. **The notification can go away although nothing works** (S-1).
2. **A day in which the phone was off or offline counts** (C-1).
3. **After a Reset the next notification comes without a sound** if the old one is still there (C-2).
4. **With auto backup restored to a new phone, a stretch that had been told is never told again** there until a backup is complete (C-3).

## 11. Findings

### Blocker

**B-1. Limit C is untrue as worded, and the contract repeats it.**

- **The plan's places.** 3.7: "With the regular schedule "Never" and messages that arrive more often than the retries last, for a whole day, a connection error never gives up and nothing is posted: limit C of 3.8." 3.8, C: "With the regular schedule "Never", a connection error and new messages every few minutes, no attempt comes that far (3.7)." Also the row "What it would cure" of the option, SC-10, and section 14, Functional Suitability.
- **The contract's place.** CNTR-MODERNIZATION-004 v9, limit (3) of the bullet: "with the regular schedule "Never", a connection error and new messages every few minutes, each `INCOMING` backup is replaced (INV-1) before its retries are used up (derived; the plan's limit C …)".
- **Why.** Section 4: run with WorkManager 2.9.1's own reckoning, read in `WorkerWrapper` and `SystemJobInfoConverter`. The triggers are at least 15 minutes apart; with the default delay the backup gives up after 510 s and its attempts' time. The depth check of story U-088 (its section 3, last table) says the same of the four waits.
- **What it does not touch.** The code, the 56 tests, the 41 injections, the tool and its blobs, the steps. The app tells the owner in more cases than the sentence says.
- **The amendment says**, in 3.7 and 3.8: "With the regular schedule 'Never' only an `INCOMING` backup can post. The content trigger runs at most once in 15 minutes, so a backup is replaced before it gives up only if its five attempts are slow (about 78 s or more each with the delay of 1 minute, 54 s with 3 minutes: a server that takes the connection and does not answer) or if Android stretches the waits. With a delay of 30 minutes or 1 hour, messages that keep coming put its start off each time, and it does not start at all: limit (1)." (Corrected in pass 2: "at most once in 15 minutes" has the exception above, and with the long delay a refusal that is already known is not reported either.) SC-10 is put to the product owner with these words.
- **CR-026's addition**, which SC-12 needs in any case before the close, words limit (3) in the same way and adds the last case to limit (1), whose list today says "the schedule 'Never' **without** new messages".

### Should

**S-1. A backup that finds nothing to send asks no server, and it ends the stretch.** Name it as a limit.

- **The plan's place.** 3.8, "What an owner should know, beyond the story's ten limits": A to D do not have it.
- **Why (run, with the real worker).** The server refuses the login at T and at T+25 h, and the notification is shown. The one waiting SMS is then deleted on the phone. The backup at T+27 h ends in success without a single call to the server; the stretch is forgotten, the notification is removed, and the SMS are dated with that time. If the message is deleted before the day is over, no notification comes. Some messaging apps delete one-time codes after 24 hours (general knowledge), so for an owner who gets few other messages this is not far-fetched. The message is lost without a sign.
- **It follows from the story's Term** ("nothing to back up" is complete), so it is no fault of the code. (Added in pass 2: it needs no deletion; a Skip, or switching the kind off, does the same.)
- **The amendment says:** a limit E: "A backup that finds nothing to send does not ask the server and counts as complete. If the waiting messages are deleted on the phone while the server refuses, the stretch ends, a shown notification goes away, and the date shown is that of a backup that contacted nobody." The same sentence goes into CR-026's addition, and to the product owner with limit B (B-5).

### Could

**C-1. The day runs while nothing starts.** Two failures 26 hours apart with the phone off or offline in between post the notification (run). It is PO-Y's rule. One sentence in 3.8 or beside limit (1) would say it.

**C-2. After Reset the next notification can be silent.** Reset leaves the old one shown; a new stretch then posts under the same id with "alert once", which Android mutes for a notification that is still there (run up to the post; the muting read). The same after a process that ended between `completed`'s commit and its `cancel`. Name it with limit (4), or accept it.

**C-3. Limit (8) has a second half.** Android's backup also copies the note. On the new phone, where the password is missing because the credentials are left out, every backup fails and none is reported: 100 hours of failures posted nothing (run). Limit (11) already words the same pair of cases.

**C-4. "No test can hang"** (the comment of `FailureTestBench`; section 6, "No test may hang") and "It ends within six times TURN_LIMIT_MS" (`FailureTestAttempt`). The limit ends an attempt only where it suspends: an upload that blocked for 75 s ended after 75 s (run). The app's older fixture says this correctly (`LateSmsHarness.backup`). No test of this story blocks. Correct section 6; the comments only if the tool is made again for another reason.

**C-5. Statements that need no longer be general knowledge.** Section 5's table and section 7's first point, all read in Android 15's class files, can be cited in section 13, item 5, and in CR-026's addition.

### Observations

- **O-1.** A third way to a second post (reasoned from what I read in `SharedPreferencesImpl`): the write of the note fails, no later write of the settings succeeds, and the process ends. Any later write cures it, because each writes the whole memory. It needs a full disk. Ruling 233 struck the clause; this is only the reading it lacked.
- **O-2.** The main thread can wait for the lock during a worker's write to disk. It takes a settings event and an attempt's end at the same moment.
- **O-3.** `autoBackupSwitchedOff` has no `try`. Only a dead system server could make its `cancel` throw, and the app would end with it.
- **O-4.** The 60 s of the fixture can run out on a very slow machine (section 9).
- **O-5.** `NOTIFICATION_ID` is a constant that the Kotlin compiler copies into the test classes. M-26 matches only when the tests are compiled again after the injection (run both ways). Gradle does that by itself; a hand-made run might not.
- **O-6.** A tap while the app is open puts a second main screen on top of the first, since the activity has no launch mode (manifest read; the effect is general knowledge). The progress notification does the same today.
- **O-7.** With a wrong clock the text can show a wrong year for a kind.
- **O-8.** Stops by Android raise the attempt number, so after four stops the first real failure gives up at once and can post in an old stretch. The plan says so in 3.7.

## 12. What rests on what

| Statement | Basis |
|-----------|-------|
| The rule and the store keep the contract's words | run: the planned classes over a double of the settings |
| Two attempts at once post once; no deadlock | run: the planned classes, real settings under Robolectric at API 29, on a desktop |
| The red run, the run after the rule, 41 injections, the final state | run: JUnit without Gradle, the plan's own judge. M-4 to M-6 did not match in my first, overloaded set-up (the 60 s limit) and match in the second; M-26 matches with the tests compiled again |
| The existing suite | run once on the complete change. `AppTest.shouldGetVersionCode` fails in my set-up with and without the change, because my resource package has no version code |
| B-1 | run: `WorkSpec.calculateNextRunTime`; read: how the period begins anew and that the trigger job gets it as its minimum latency |
| What Android does with the notification and the settings | read: Android 15 only. Seen on no device |
| Messaging apps that delete one-time codes; Do Not Disturb; battery saver | general knowledge |

## Not verified

- **No Gradle, no coverage figures, no lint, no device.** The coverage totals, the steps I0 to I6 and the shell blocks are the plan's.
- The tool's listing was run, not read line by line; steps I4 to I6 and CR-026 were read in parts only.
- API 36 (its platform file is not in the cache) and API 26 to 28, 30 to 33 were not run. The platform's code was read for Android 15 alone.
- Nothing ran under the real WorkManager on Android: a stop by the system, a `REPLACE`, a period, Doze. B-1's figures are the earliest times WorkManager allows.
- The process ends in my probe are thrown errors over a settings double, not processes that ended.
- `ImapConnection`'s time limits were read as constants; no slow server was tried.
- CNTR-MODERNIZATION-005, DES-MODERNIZATION-005 and the requirements were not checked against the plan; that is the other two gates' work.

## Phase Completion Report of the first pass (superseded by the one above)
---
story_id: "U-089"
phase: "plan-gate/expert-depth-check"
verdict: "FAIL"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-089/expert-depth-check.md"
errors:
  - "B-1: the plan's limit C (3.7, 3.8, SC-10) and limit (3) of CNTR-MODERNIZATION-004's bullet are untrue as worded; with the default delay an INCOMING backup gives up before the content trigger can replace it unless its attempts last about 78 s or more each"
notes: "1 Blocker (text only: the plan and CR-026's addition; no code, test, injection or blob), 1 Should, 5 Could, 8 Observation. Run outside Gradle in a clone of 29db9ff8: the planned tests in the states stub, rule and final and under all 41 injections, all as the tool holds; the 1164 existing tests on the complete change, one failure of my set-up that is the same without the change; the planned classes over 2,787,904 events in every order of four and in random orders of sixteen, no invariant broken; two attempts at once in 1,750 rounds, one post each. S-1: a backup that finds nothing to send asks no server and ends the stretch, so deleting the waiting messages removes the notification while the server still refuses; to be named as a limit and put to the product owner with B-5."
---
