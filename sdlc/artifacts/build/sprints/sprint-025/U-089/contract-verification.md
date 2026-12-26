---
artifact_type: gate-result
gate: contract-verification
gate_id: "contract-verification"
checkpoint: plan-gate
story_id: "U-089"
verdict: PASS
severity: blocking
iteration: 1
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-26T19:05:00Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-089/plan.md (Amendment A1, uncommitted, blob e87962b89210d11b56659c1356c4c4a87b270126; tool ef85fc3dedbd639e7f1112ac4ba5ce7e90a4d7d0)"
base_commit: "29db9ff8"
contracts_checked:
  - CNTR-MODERNIZATION-004 (scheduler, version 9 as CR-026 left it, blob 3ebbbe87; every sentence of edits G-1 to G-17; INV-1 to INV-3, Rules 4b and 7 to 9, Error Handling)
  - CNTR-MODERNIZATION-005 (broadcast, version 1 as CR-026 amended it, blob dc4d4fa2; edits E-1, E-2)
  - CNTR-MODERNIZATION-006 (screen state, not edited by CR-026, blob a89a49cf)
designs_checked:
  - DES-MODERNIZATION-005 (blob dfd37397; edits O-1 to O-4)
requirements_checked:
  - REQ-MODERNIZATION-001 (AC-24 to AC-27)
change_records_checked:
  - CR-026 (implemented; its 23 edits found as applied; its close-out table, eighteen searches and nine conditions held against the plan)
blockers: 0
recommendations: 3
---

# Gate Report: contract-verification (U-089), iteration 1

## Verdict: PASS

**The planned code does what the approved contracts say, and nothing they forbid.** 111 sentences were checked: 103 are true of the planned code by reading; six are true with a named condition (S-1 twice, C-1, C-2, O-2 and the known ruling 234 (1)); one is not decidable here (general knowledge of the platform); one is the statement that the tests are planned. None is plainly untrue.

**No Blocker. Three Shoulds, six Coulds, seven Observations.** The Shoulds need words, not code: S-1 in section 3.1 and in the addition to CR-026, S-2 in sections 6 and 14, S-3 in section 10. **None of the three needs a change of the tool, of a blob or of a run.** The start check prints what the plan expects. The close-out conditions of CR-026 can all be met, but for the places that ruling 234 (1) already names; section 6 lists them in full.

**How it was checked.**

- **Read:** the rulings 230 to 234; CR-026's edits, close-out and scope concerns; the places of the three contracts and the design named above, as applied; the plan but for the tool's expected sets and its judge; in a clone with the complete change, `BackupFailureNotice.kt`, the changed parts of the other files, and `BackupWorker.kt` from its class head to the end of `inferBackupType`, with `BackupAttempt`.
- **Run, in a scratch clone of `29db9ff8` outside the repository** (a full clone, documents and build files included): the plan's tool, taken from its text by the command of I0 (blob as stated): `state start`, `tests`, `stub`, `rule`, `notification`, `state final`, all lines `ok`; the numstat pairs after each state; the searches of I6; CR-026's own script in the modes `applied` and `closeout` (0 `BAD`, nothing written).
- **Run, on the repository, reading only:** the start checks of I0.
- **Read in class files** (`javap`): work-runtime 2.9.1, the `equals` of `Retry` and of `Failure`; androidx.core 1.9.0, the two questions, `notify` and the builder.
- **Not done:** no Gradle, no test of the app, no device, nothing compiled.

Line numbers: `N` = `BackupFailureNotice.kt`, `BW` = `BackupWorker.kt`, `Store` = `DataTypePreferences.java`, `App` = `App.java`, all of the complete change in the clone. `C4`, `C5`, `C6` = the contracts CNTR-MODERNIZATION-004, -005, -006.

## 1. Findings

### Shoulds

**S-1. A cancel that comes after the check: a result is then returned while the job is cancelled, and it is counted.** (Reasoned from the order of the statements; run by nobody.)
- **Place:** plan 3.1, "**A result returned while the run's job is cancelled is not counted**"; the comment in `doWork` (`BW:138-143`): "A result that is returned while the run's job is cancelled is not handed on either, a success no more than a failure"; section 13, "Not verified", item 7, which lists the races and not this one.
- **Why:** the job is asked once, at `BW:144`. Behind that stand a wait for `LOCK`, at most two commits and at most three calls of the notification manager (`N:64-139`), and then `return result`. A cancel that arrives in between ("Stop", a `REPLACE`, a stop by the system) finds the result already handed on. `C4` has the exact form in one sentence ("only while the run's job is active") and the absolute form in the next ("a result that is returned while the job is cancelled, a success too, count for nothing"); G-13 has the absolute form as well.
- **What follows, traced:** a success ends the stretch, and that backup really was complete. A failure begins a stretch, or posts, for an attempt that WorkManager does not record. The attempt's own result does not change. Harmless, and no code can close the window.
- **The amendment should say,** in 3.1 and in item 7: "The job is asked once, right before the hand-over. A cancel that arrives between that check and the return is not seen: the result is then counted although WorkManager does not apply it (reasoned)." The same clause belongs in the addition to CR-026 (section 6). The code comment may stay: it has the contract's words, and a change would change `BackupWorker.kt`'s blob in several states.

**S-2. Two sentences say that the count writes less than it does.** (Read.)
- **Place 1:** section 6, "Existing tests": "For a failed `INCOMING` or `REGULAR` attempt while auto backup is on: one commit and one line at level INFO. For everything else: nothing."
- **Place 2:** section 14, Performance Efficiency: "at most three reads of the settings", "A failed automatic attempt adds one commit only at the first failure of a stretch."
- **Why:** `N:88` dates the kinds of every attempt, of any type, that gave up on nothing but refusals (`C4`: "A kind's time is the time of the last attempt, of any type of backup, that went through the kind and either was complete or gave up on nothing but refusals"; the plan's own 3.4 says the same). So a refused `MANUAL` or `BROADCAST_INTENT` attempt that gives up and went through another kind makes one commit, and an automatic one makes it beside the stretch's; a post adds the note's commit. A later failure that asks for a retry in a stored stretch makes no commit and no line. An attempt that posts reads more than three values (the setting, the stretch, the note, each kind's switch and time).
- **What it reaches:** story U-088's `RefusedBackupResultTest` runs refused `MANUAL` attempts with more than one kind on, so it meets a write that the sentence denies. **No existing test was found to be disturbed** (read, by a search for counted commits and for reads of all settings: `LateVisibleSmsBackupTest`, `SmsBackupWindowTest` and `LateVisibleSmsSkipResetRestoreTest` take the new values).
- **The amendment should say:** "For any attempt that gave up on nothing but refusals, a `MANUAL` or `BROADCAST_INTENT` one too: one commit with the times of the kinds it went through, if there is one. For a failed automatic attempt while auto backup is on: one commit and one line only if it begins the stretch or finds its time in the future."

**S-3. The words that section 10 prescribes for the device record say more than the contract's close-out will say, and they have no form for a step that was not run.** (Read.)
- **Place:** "The count's beginning and its end were seen in the log under the real WorkManager (steps 1 and 2). … Its text, **its form on a locked screen, the tap** and its removal by a complete backup rest on the tests under Robolectric."
- **Why:** the close-out text Z-3 lists under "Shown by no test of the story, and seen by nobody": "what a locked screen shows … that a tap removes a notification that is set to go at a tap". The tests read what the app *gives* a locked screen (N10), the tap's intent and the auto-cancel flag (N11). Z-7 and Z-3 both send the reader to this record. And the first sentence is unconditional, although the paragraph before it allows that step 1 is "not run".
- **The amendment should say:** "Its text, what the app gives a locked screen, the tap's intent and its auto-cancel flag, and its removal by a complete backup rest on the tests under Robolectric. What a locked screen shows and that a tap removes it were seen by nobody." And: "If step 1 or 2 was not run or went otherwise, the first sentence says what was seen instead."

### Coulds

**C-1. The version for a locked screen also carries a time.** `C4`: "a public version that has the title and the icon alone"; the comment of `notification` (`N:150-154`) says the same. **Read in the class file:** the builder of androidx.core 1.9.0 sets `when` to `System.currentTimeMillis()` and `mShowWhen` to true in its constructor, and hands both to the platform's builder. So `titleAlone` (`N:162-165`) holds the time at which it was built, marked to be shown, and it comes from another clock than the attempt's. Nothing leaks. N10 does not see it. Words for the addition: "that has the title and the icon alone, beside the time at which it was made". Or `.setShowWhen(false)` in the code, which changes blobs and is not worth that by itself.

**C-2. "If the platform refuses the post" is true only of a refusal that is thrown.** `C4`: "the same if the platform refuses the post itself or the post fails otherwise: nothing is noted then either"; plan 3.5: "with a `SecurityException` (the permission can be taken away between the question and the post)"; the comment of test N16: "refuses the post as the platform does: with a SecurityException". A post that the system drops in silence, because notifications were switched off or the channel was blocked between the question and the post, throws nothing and is noted as posted (general knowledge of the platform; the service's source is not in the SDK here). The window is milliseconds. Limit (8) names the same outcome for a missing channel. Suggested: one clause in 3.5 and in the addition.

**C-3. The log line of a first failure promises too much in one case.** `N:121`: "an automatic backup failed; the day after which the owner is told begins now". It is written also when a stored time lay in the future and the note is stored (test C13's path). `C4`: "a stretch which has had its notification gets no other". "The count of the day begins now" would be true in both cases. The device step quotes the line; a change means new blobs, so it is worth it only if the tool is made again for another reason.

**C-4. Smaller words that say more or other than the contract** are in section 4's list, rows 6 to 13.

**C-5. SC-12 still stands as open.** Section 12, the Verdict and the completion report say "new and open … to be ruled before the build starts", and start condition C5 names "rulings 230 to 233". Ruling 234 (1) has ruled option (a). A developer who reads the plan alone would wait. One line in the plan, and "230 to 234" in C5.

**C-6. The addition to CR-026 must not reach the documents before `<end>`.** Start condition C3 and I0 want the three blobs of `29db9ff8` at `START`, and the record's "not touched" wants no change under `sdlc/artifacts/design` between `<start>` and `<end>`. If the addition is applied earlier, I0 stops by row D1, or the close-out's own condition fails. Hand-over 9 should say "written at any time, applied after `<end>`".

### Observations

- **O-1. Two attempts can be counted in the other order than they ended.** The turn is given back before the place is reached (`BW:137-145`), so a stalled thread could count a failure after the next backup's success, or a success after the next one's failure. The first begins a stretch behind a complete backup; the second forgets one failure. The lock keeps each count whole, as the plan says, but not their order. `C4`'s definition ("from the first failed attempt to the next complete backup") is then off by one attempt. It needs a thread that stands still for a whole backup; reasoned. Worth half a sentence in 3.1.
- **O-2. One process end is in the plan and in no contract sentence:** between the commit of `completed` and its `cancel` (3.3, fifth row) the stretch is gone and the notification stays although a backup is complete. `C4` (1) says without a condition that the notification is removed. For the addition, beside limit (11).
- **O-3. The two additions to limit (11)** (3.3; ruling 234 (2)) hold against the planned code: the kept stretch goes with `App:388`, with `N:105` or with `Store:481`; and `rescheduleJobs()` is reached only through the settings event.
- **O-4. "Nothing is posted … when the post throws"** (Z-3, "In short"): N16 and N17 compare the end, the stretch and the warnings, not what is shown; that nothing was posted follows from their double, which throws. The design's row words it exactly ("leave the attempt's result as it was, log one warning and note nothing").
- **O-5. The three lines at level INFO** (`N:103`, `:121`, `:138`) are named by no contract; the three warnings are. The device step rests on two of the three. No contract forbids them, and they hold no kind, address or text.
- **O-6. Ruling 233 is kept:** neither the plan nor a comment says what a failed write of the note leaves behind; the getter's comment says only what it returns.
- **O-7. The plan names ruling 231 (8)'s lint run as `:app:lintDebug`;** AC-27 of the requirement says `./gradlew lint`. The rule that is asked is the same one.

## 2. The contracts against the planned code, sentence by sentence

"True" = by reading the planned code at the place named. "Cond." = true with the condition of the finding named. "n. d." = not decidable here.

### 2.1 CNTR-MODERNIZATION-004: version, open code, changelog, notes

| # | Edit | Sentence in short | Planned code | Verdict |
|---|------|-------------------|--------------|---------|
| 1 | G-1, G-3 to G-5 | Front matter; labels of older versions | — | applied as written (run) |
| 2 | G-2 | No operation, signature, `BackupType`, `SchedulerState` or invariant changes | `scheduler/` and `BackupType.java` not edited (run) | True |
| 3 | G-2 | No result of a run and no work request changes | `BW:137`, `:147`: `return result`; `resultOf` is the old body | True |
| 4 | G-6, K-8 | Today the worker counts nothing and stores nothing of the kind | HEAD: no `.notify(`, none of the five keys | True |
| 5 | G-6, 1 | Looks at every attempt that returns a result while its job is active | `BW:144-146` | True |
| 6 | G-6, 2 | At the settings event with auto backup off: forgotten, notification removed | `App:383-388` | True |
| 7 | G-6, 3 | The notification says nothing of a refusal's reason and reads nothing of the server | `N:155-202`: neither function is given the attempt | True |
| 8 | G-6, 4 | A run that hangs or waits raises no notification | no result, so `BW:138` is not reached | True |
| 9 | G-6, 5 and 7; G-15 to G-17 | Assumptions named; code comes with U-089; port file not edited | numstat (run) | True |

### 2.2 CNTR-MODERNIZATION-004: the new bullet (G-12)

| # | Sentence in short | Planned code | Verdict |
|---|-------------------|--------------|---------|
| 10 | Complete = did a backup, last pass without a refusal and without another failure | `N:90`; `BackupAttempt.successful` | True |
| 11 | "Nothing to back up" is complete | `passEnded` before that success, first and second pass | True |
| 12 | The run whose second pass succeeded after a refusal in the first is complete | `BW:655`, `beginPass` empties the refused kinds | True |
| 13 | A Skip, and a run that ends because auto backup is off, did no backup | `begin` (`BW:229`) stands behind both | True |
| 14 | Looked at once, when `doWork()` has its result and before it returns it | `BW:137-147`; search 2: one call | True |
| 15 | Outside the turn of Rule 9 | `BackupTurn.take` ends inside `resultOf` | True |
| 16 | Only while the run's job is active | `BW:144` | True |
| 17 | An attempt that ends by throwing counts for nothing | no `finally`, no catch in `doWork` | True |
| 18 | A result returned while the job is cancelled, a success too, counts for nothing | `BW:144` | Cond.: S-1 |
| 19 | Of the result one thing is asked: is it a retry | `BW:145`; `Retry.equals` and `Failure.equals` compare the class first (class file) | True |
| 20 | (1) A complete backup of any type ends the stretch, `MANUAL` and broadcast included | `N:90-91`: no type is asked | True |
| 21 | Time and note removed in one write | `Store:417` | True |
| 22 | The notification is removed, whether a stretch was stored or not | `N:106`, outside the `if` of `:102` | Cond.: O-2 |
| 23 | (2) An automatic attempt that began its work and is not complete is a failure | `N:92` | True |
| 24 | If auto backup is on when the attempt ends; read then | `N:92`, inside the lock | True |
| 25 | Every reason counts: refusal, connection, login, permission, unexpected exception | each leaves `didBackup` true and `successful` false | True |
| 26 | The first failure stores the time by one write finished before the attempt returns | `N:120`; `Store.setFailingSince`: `commit()` | True |
| 27 | A failure before the attempt has begun its work is not counted | `didBackup` in `N:92` | True |
| 28 | For an automatic backup only an unexpected exception could be one | between `BW:151` and `:229`: two reads of the setting, the wait | True |
| 29 | (3) Gives up, 24 hours ago or earlier, not noted: posted | `N:123`: `now - since < DAY_MS` returns; equal goes on | True |
| 30 | Posted if the app may post; then noted | `N:125`, `:130`, `:137`, in this order | True |
| 31 | While the note is stored no other post, also after a swipe | `N:123` | True (limit (4)) |
| 32 | A retry posts nothing, however old the stretch | `N:123`, `!gaveUp` | True |
| 33 | (4) A failed `MANUAL` or broadcast backup counts for nothing | `N:89` names two types | True |
| 34 | A Skip, done or failed; a run with auto backup off | `didBackup` false | True |
| 35 | An automatic attempt that fails while auto backup is off | `N:92` | True |
| 36 | A restore | `RestoreWorker.kt` not edited; one call in all (run) | True |
| 37 | An attempt with a refusal ends no stretch | `successful` asks for no refused kind | True |
| 38 | The two automatic types share one stretch | one key | True |
| 39 | The clock: time of day in milliseconds, read once, when the attempt has its result | `BW:133`, `:145` | True for the count (C-1 for the public version's own time) |
| 40 | 24 hours a constant; no setting and no build type changes them | `N`, `DAY_MS`, private | True |
| 41 | A time in the future becomes the current time at the next failure; the note stays; the day begins anew | `N:115-123`; the note's key is not touched | True |
| 42 | Switch-off: stretch forgotten, notification removed, the kinds' times stay | `N:77-82` | True |
| 43 | Reset and the removal of the account forget the stretch and the times, and leave the notification | `Store:472-483`; callers `MainSettings.java:82`, `:94` | True |
| 44 | Id 3; the app's one channel, importance default | `N:206`; `App`, `createNotificationChannel` | True |
| 45 | With its sound | — | n. d.: the platform's |
| 46 | Not ongoing; alert once; the time of the attempt that posts | no `setOngoing`; `N:173`, `:174` | True |
| 47 | Title "Automatic backups are failing" | `strings.xml:53` | True |
| 48 | Each kind switched on when it is written, in the order SMS, MMS, call log | `N:189`; an `EnumSet` | True |
| 49 | Medium date and short time, or "not known", behind "Last complete backup:" | `N:191-201`; `strings.xml:54-55` | True |
| 50 | Then what to do; with no kind on, that sentence alone | `strings.xml:56`; the early return in `text` | True |
| 51 | The whole text also as the big text | `N:170` | True |
| 52 | A kind's time: the last attempt of any type that went through it and was complete or gave up on nothing but refusals | `N:88` | True |
| 53 | A retry, another failure, a cancelled job date no kind | `N:88`; `goneThrough` is empty then; `BW:144` | True (S-1's window) |
| 54 | The attempt that posts has just dated its kinds | `N:88` stands before `:93` | True |
| 55 | The text holds nothing of the server, a folder, the account, a message; no reason | `N:186-202` | True |
| 56 | Private visibility, a public version with the title and the icon alone | `N:162-165`, `:175-176` | Cond.: C-1 |
| 57 | Fixed, immutable intent for the main screen, no action, no extras; goes at a tap | `N:158-161`, `:172` | True |
| 58 | Right before the post two questions: enabled, channel blocked | `N:146-148` | True |
| 59 | Unknown channel counts as not blocked; before Android 8 none is known | `null` differs from "none"; class file: `null` below API 26 | True |
| 60 | One warning, nothing posted, nothing noted; the next attempt that gives up asks again | `N:125-128` | True |
| 61 | The same if the platform refuses the post or it fails otherwise | `N:131-136`; `:66-68`; the note stands behind | Cond.: C-2 |
| 62 | The setting "Notifications" is not asked, and has no effect | search 16: its definition alone | True |
| 63 | The permission is asked for as before; no new request | `MainActivity.java` not edited | True |
| 64 | The worker returns the result it had; no output data are read or changed | `BW:145-147` | True |
| 65 | A `RuntimeException` in the count or the post: one warning, no further; an `Error` leaves | `N:64-69` | True |
| 66 | No foreground service for automatic backups; nothing else is shown | the foreground request is unchanged in `resultOf`; one `.notify(` | True |
| 67 | Five keys, by these names, in the app's settings file; milliseconds; nothing of a message, server or account | `Store:373-379` | True |

### 2.3 CNTR-MODERNIZATION-004: the twelve limits, and what the bullet rests on

| # | Sentence in short | Planned code | Verdict |
|---|-------------------|--------------|---------|
| 68 | (1) Backups that never start, are stopped or hang are not reported | no result, no place | True |
| 69 | (2) A backup that cannot read the phone's messages counts as complete and dates the kind | an empty answer is queried and gone through | True |
| 70 | (3) A day of failures without a give-up is not reported | `N:123` | True (derived) |
| 71 | (3) A known refusal gives up at attempt 0 | `endRefused` | True |
| 72 | (4) First exception: a process end between the post and the note | `N:130`, `:137` | True (reasoned) |
| 73 | (4) Second exception: Reset after the stretch was read | `clearLastSyncData` does not hold `LOCK`; `setFailureNotified` then writes nothing | True (reasoned) |
| 74 | (4) Neither loses a notification | the post stands before the note | True |
| 75 | (5) After a restart, a swipe or a tap not again in the stretch | `N:123` reads the note alone | True |
| 76 | (6) A limit per backup: success ends the stretch, an unqueried kind keeps its time | `endPass(queried)` | True |
| 77 | (7) A refused MMS of the same second: the next backup counts as complete | record only | True |
| 78 | (8) The stretch travels with Android's own backup | `backup_descriptor.xml` leaves out two other files | True |
| 79 | (8) A post before the channel exists is noted as posted | `App.onCreate`: WorkManager first, then the channel; `null` counts as "may" | True (reasoned) |
| 80 | (9) After the update "not known" until an attempt has gone through | `NO_TIME` | True |
| 81 | (10) The clock wrong, forward or back | `N:115`, `:123` | True |
| 82 | (11) Switch-off: forgotten at once in the process, written later; what a process end in between leaves | `Store:427`, `apply()` | True (reasoned; O-3) |
| 83 | (12) A complete `MANUAL` backup every day ends every stretch | `N:90` | True |
| 84 | Rests on: two retries equal; the two questions as androidx.core asks them | class files, read again for this gate | True |
| 85 | Rests on: no test has run it, lint was not run, tests planned | the plan's section 13 | the state of today |

### 2.4 CNTR-MODERNIZATION-004: the other changed places, and the rules the change could touch

| # | Edit or rule | Sentence in short | Planned code | Verdict |
|---|--------------|-------------------|--------------|---------|
| 86 | G-7, Rule 4b | `App` then also forgets the stretch and removes the notification; on: forgets nothing | `App:383-388`, in the `else` branch, behind `cancelWaitingAutomatic()` | True |
| 87 | G-8, Rule 4b (3) | The disconnect forgets the stretch with the watermarks; a shown notification stays | `MainSettings.java:80-85`; `Store:472-483` | True |
| 88 | G-9, Rule 9 | A backup that waits or hangs tells nobody | as row 8 | True |
| 89 | G-10 | Story U-089 does not read the stored text | no `refused` and no output data in `N` | True |
| 90 | G-11, (8) | Of an automatic refusal only that backups are failing; of a broadcast's nothing | rows 7, 33 | True |
| 91 | G-13 | The count does not take the result of a stopped run, a success no more than a failure | `BW:144` | Cond.: S-1 |
| 92 | G-14 | Counted by the worker, not observed by the screen; the notification does not say why; a broadcast's failure tells nobody | `MainViewModel.kt` not edited; rows 7, 33 | True |
| 93 | INV-1 | Single flight, `REPLACE` | no request changes; the stretch is in the settings | True |
| 94 | INV-2 | Constraints | the same | True |
| 95 | INV-3 | The cap decides where a run asks for a retry | `WorkerRetry.kt` not edited; the place only compares | True |
| 96 | Rule 4b | An automatic run that starts while off ends with success, reads and connects to nothing | `resultOf` unchanged; the count sees `didBackup` false and writes nothing | True |
| 97 | Rule 7 | A cancel unwinds the run; no poll in its place | the check only skips the count | True |
| 98 | Rule 8 | `scheduleManual` | not touched | True |
| 99 | Rule 9 | The turn covers the work to its result; free within 5 s of a cancel | the place holds no turn; a cancelled run skips it, so it adds no time after a cancel; `LOCK` is never taken while the turn is held | True |
| 100 | Rule 9 | At most one backup reads, chooses and uploads | the count does none of these | True (O-1 for the order of the counts) |
| 101 | "Cancellation is terminal" | A cancelled run returns no `Result` through the broad catches | those catches are unchanged in `resultOf`; `doWork` adds none | True |
| 102 | The refusal's bullet, "The marks" | Written at a refusal, removed when gone through; decide (c) alone | `markRefused`, `clearRefused` unchanged; the count reads no mark; in `clearLastSyncData` the marks' removal is kept | True |

### 2.5 CNTR-MODERNIZATION-005, -006, DES-MODERNIZATION-005, REQ-MODERNIZATION-001

| # | Edit | Sentence in short | Planned code or plan | Verdict |
|---|------|-------------------|----------------------|---------|
| 103 | E-2 | The screen does not observe it, the count takes no failure of it; no notification | rows 33, 92; test C28 | True |
| 104 | E-2 | A complete broadcast backup ends a stretch and removes the notification | row 20; test C33 | True |
| 105 | E-2 | Nothing a sender can observe changes | receiver and manifest not edited (run) | True |
| 106 | `C6` | "Automatic backups are not shown"; the error state; `state` and `events` | no emission, no `setProgress`, no new output data; the listener of the settings names other keys. The one effect on the screen's side: the result of a `MANUAL` run comes later by the time of the count | True |
| 107 | O-2 | The row: what each of the 56 tests does | each clause held against the tests' text: types, attempt numbers, times and what is compared agree; N12's flag is ruling 234's | Cond.: ruling 234 (1) |
| 108 | O-3, O-4 | The note; posted directly by the worker's side when an attempt has ended | `N:130`, called from `BW:145` | True |
| 109 | AC-24 | The manifest has the permission | `AndroidManifest.xml:69`, not edited | True |
| 110 | AC-25, AC-26 | The request on API 33 and later, none below | `MainActivity.java`, not edited | True |
| 111 | AC-27 | No `MissingPermission` for the post | `N:129-136`: a catch of `SecurityException` in the function that posts; the library marks `notify` (class file). Lint not run: ruled (231 (8)), one run after the end gate | True as to form |

The count in the verdict: "Cond." are the rows 18, 22, 56, 61, 91 and 107; "n. d." is row 45; row 85 is the state of today.

## 3. The other direction: what the planned code does that no contract sentence covers

| What | Covered? |
|------|----------|
| Five new keys | by name in the bullet |
| A notification id, a use of the channel | the bullet. No new channel, no new permission, no manifest change (run) |
| `BackupFailureNotice`, a public class (`App` is Java), with one public function and one public constant; `BackupWorker.now`, internal and for tests; eight public functions and `NO_TIME` in `DataTypePreferences` | by no contract, and none is needed: they cross no described boundary. No port operation, no `SyncEvent`, no state |
| A lock of the process, taken on the main thread at the settings event | not named; the main thread can wait for two commits of an attempt. The plan's risk R9 has it. No contract sentence forbids it |
| Three lines at level INFO | O-5 |
| One more commit and one more call of the notification manager at every complete backup | the plan's R10. The contract implies both |
| A changed default, a changed output, a changed request | none (run and read) |

## 4. The sentences and comments against the contract's words (Amendment A1's claim)

**The claim holds for the main code's comments, with four exceptions; no comment states the rule other than the contract does.** Every comment of `BackupFailureNotice.kt`, of the store's block, of the two places in `BackupWorker.kt`, of `clearLastSyncData` and of `App` was held against the bullet and against the code beside it. The exceptions are the rows 1, 5, 6 and 11.

| # | Place | It says | The contract, or the code |
|---|-------|---------|---------------------------|
| 1 | 3.1; `BW:138-143` | not counted when returned while cancelled | S-1 |
| 2 | Section 6, "Existing tests" | "For everything else: nothing" | S-2 |
| 3 | Section 14, Performance | "one commit only at the first failure"; "at most three reads" | S-2 |
| 4 | Section 10, the record's words | "its form on a locked screen, the tap … rest on the tests" | S-3 |
| 5 | `N:150-154`; 3.4 | "the title and the icon alone" | C-1 |
| 6 | `Store`, `clearFailureStretchLater` | "keeps both in the file" | both only if the note was stored. `N`'s own comment has it: "and its note if it had one" |
| 7 | Section 14, Security | "On a locked screen that hides private content only the title is shown" | "what a locked screen then shows is the platform's and its settings'" |
| 8 | Section 14, Reliability | "The count cannot change a backup's result" | "an `Error` of the virtual machine would leave `doWork()` from there" |
| 9 | 3.5; the comment of N16 | the platform refuses "with a `SecurityException`" | C-2 |
| 10 | Section 12, R11 | "The notification is the only sign" | limit (1): "Last item backed up" that does not move can still be seen; the plan's own 3.8 A says so |
| 11 | `N:121`, a log text | "the day after which the owner is told begins now" | C-3 |
| 12 | The bench, `goesAtATap`; N11's second message | "Whether a tap removes the notification" | the flag is read; that a tap removes it is general knowledge. The tests' names stay: the record has them |
| 13 | The class comment of `BackupFailureCountTest` | "the others take 25" | C3 takes 26 hours, C7's second stretch 26; the contract says nothing of it |

**Checked and right:** the plan's head on the rule, on "complete", on the store and on "while the app may not post"; 2.1 (c) on a failure before the work; 3.2's table and its rows (a) to (l); 3.3's keys and its process ends; 3.8 A to D; every place that says "once", which names the two exceptions; section 8's words for the log; section 11's quotations of the record.

## 5. The start check (I0), run as written on the repository at `29db9ff8`

| Expected | Printed |
|----------|---------|
| HEAD; nothing before `porcelain-end` | `29db9ff8…`; nothing |
| `ancestor-exit=0` twice; nothing before `changed-since-code` | twice 0; nothing |
| The record's file name; `status: implemented` | both |
| Four blobs with names, in order | `3ebbbe87…`, `dc4d4fa2…`, `dfd37397…`, `a89a49cf…`, in that order, equal to C3's |
| `1`; nothing before `documents-end` | `1`; nothing |
| The tool's blob; 9 lines `ok`, 5 of them `absent`; `state-exit=0` | as expected (the tool taken out into the scratch folder, not into the story's) |
| Five times `status: done`; `2.9.1`; `1164` | five times; two lines, both with 2.9.1; 1164 |

**The check agrees with its "Expected".** `START` will be another commit; nothing in the check depends on `29db9ff8` being HEAD. Not run: `--status`, `sanitize.py`, the gate.

## 6. CR-026's close-out conditions, on the clone with the complete change

**The searches** (run with the commands of I6):

| Search | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 | 11 | 12 | 13 | 14 | 15 | 16 | 17 | 18 |
|--------|---|---|---|---|---|---|---|---|---|----|----|----|----|----|----|----|----|----|
| The record | 3 | 1 | 2 | 2 | 1 | 1 | 1 | 1 | 1 | 1 | 1 | 4 | 4 | 4 | 1 | 1 | 1, 1 | 1 |
| Printed | 3 | 1 | 2 | 2 | 1 | 1 | 1 | 1 | 1 | 1 | 1 | 4 | 4 | 4 | 1 | 1 | 1, 1 | 1 |

| Condition | Result |
|-----------|--------|
| "Other languages"; "not touched" | nothing printed, on a clone that holds the documents and the build files (the plan's clone did not) |
| Count A | 36, 18, 2 (and 0 in the bench); 1220 `@Test` in all = 1164 + 56 |
| The 56 names | the table of section 6 and the three files have the same names in the same order (run, by a script) |
| Numstat | after N `86 0`, `7 0`, `4 0`; after R and T `4 0`, `90 0`, `31 7`, `4 0`; the new file has 213 lines: as section 4 says |
| The tool's line for the final run | the tool prints it in the form that the record quotes (read) |
| Z-1, Z-2, Z-8, Z-9 | can be met |
| Z-3, Z-5, Z-6 | can be met but for "alert once" and 40: below |
| Z-4 | can be met: C28 and C33 |
| Z-7 | can be met, with S-3's words |
| The record's own script, `applied` and `closeout` | 23 and 9 edits, 0 `BAD`; the nine close-out edits fit the documents as they are |
| Lint, the end gate, the log, the device record | after the build |

**What ruling 234 (1) touches in the record and the design** (not a finding; the list for the addition):

1. Search 18, its note: "no planned test reads the flag".
2. "The log": "each of the 40 injections" (the end step counts 41 lines).
3. The row for Z-3, "What must be true": "nothing in the list "Shown by no test" has got a test".
4. The same row, "What shows it": "for "set to alert once (read in the code)"", and the stop for a test "changed in what it asserts", which excepts C24 alone.
5. "What each sentence of the close-out rests on", the row with N12: "**No planned test reads "alert once"**".
6. The new text of Z-3: "the id and the channel" gets the flag, and "that the notification is set to alert once (read in the code)" leaves the list "Shown by no test".
7. DES-MODERNIZATION-005, the row (O-2): `id, channel and "not ongoing"`, and "that the notification is set to alert once" in its list. **Z-6 changes only the first words of that list, so this needs a close-out edit of its own;** as it stands, `close` would leave the clause under "Not shown by any of them".
8. The script: the blobs after `close` of CNTR-MODERNIZATION-004 and DES-MODERNIZATION-005, the number of close-out edits ("9") with its conditions, and "The output".

**Other matter for the same addition:** S-1's window; C-1 and C-2, if taken; O-2; the two additions to limit (11) (ruling 234 (2)); O-4.

## 7. The device step against the close-out

- **Fits:** the notification is "not seen on a device" (Z-7, Z-3's last sentence), and the record says what was seen of the count. Section 10 keeps inside the allowance of the story's AC-11.
- **The lines it looks for are those of the code** (read): at a connection error "BackupWorker: MailException — retrying", then the place's line, once; at attempt 4 "backoff cap exceeded at attempt 4" and no line of this story; at the complete backup "backup complete, backedUp=…" and then the line that the count ends; with no stretch stored, none.
- **Does not fit:** S-3.
- **If the notification were seen after all,** Z-7 is replaced by an addition, and so must Z-3's last clause be ("and the notification on a device"); the record says it for Z-7 only.

## 8. Not verified

- **No test of the app was run, and nothing was compiled by me.** That the code, the tests and the 41 faults compile, that 45 tests fail first and that each fault is found as stated are the plan's statements. I derived no expected set and did not check the tool's 187 values.
- **Every "true" above is by reading** the clone. The races (S-1, O-1, rows 72, 73, 82) are reasoned from the order of the statements and the two locks.
- **The platform:** what a locked screen shows, the sound, a tap, a restart, a second post under one id, the answer while the permission is refused, a silent drop, what an `apply()` leaves when a process ends. General knowledge.
- **Lint's rule** for a call that needs a permission is general knowledge; lint was not run.
- **WorkManager's side** (that the result of a stopped run is not applied) is the contract's sentence, not read again.
- **Of the plan, not read:** the tool's expected sets, its judge and its coverage part (about 1,000 lines). The injections were read in their table, not applied. Coverage figures and the shell functions of 7.0 were not checked.
- **The test fixtures of story U-088** (`LateSmsHarness`, `RefusingTestTransport`, `RetryCapRun`) were not opened: whether the tests pass is the plan review's question.
- **The approved corpus was not read in full.** Of CNTR-MODERNIZATION-004: "Versioning", the validation rules, Error Handling and the Notes; not its interface part and not its example payloads. CNTR-MODERNIZATION-005 from its line 100 on; CNTR-MODERNIZATION-006 from its line 60 on. Of DES-MODERNIZATION-005 the edited places and the heads of the validation table. Of REQ-MODERNIZATION-001 the lines on the permission and on lint. The other contracts, designs and requirements: a search for "notif" with "no", "any", "only", "never" or "without", which found no sentence that the notification makes untrue. A search for `type: standard` in the requirements finds none.
- **CR-026's review rounds** were read only where a search led there.

## Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| The common ground for the three gates | the orchestrator's brief | Sources, limits, how to judge |
| The plan (blob `e87962b8…`) | `sdlc/artifacts/build/sprints/sprint-025/U-089/plan.md` | Head, Amendment A1, sections 1 to 15 but for the parts named above |
| Story U-089 | `sdlc/artifacts/build/sprints/sprint-025/U-089-the-owner-is-told-when-automatic-backups-have-failed-for-about-a-day.md` | Decisions, criteria, rulings 230 to 234 |
| CR-026 | `sdlc/artifacts/build/change-records/CR-026-one-notification-after-a-day-of-failed-automatic-backups-before-u-089.md` | The rounds, every edit, the close-out, the script (run), the reading of the contracts, scope concerns, "Not verified" |
| CNTR-MODERNIZATION-004 v9 | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` | The parts named in section 8 |
| CNTR-MODERNIZATION-005 v1 | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-005-backup-broadcast.md` | From line 100 on |
| CNTR-MODERNIZATION-006 v1 | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-006-sync-state-repository.md` | From line 60 on |
| DES-MODERNIZATION-005 | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-005-workmanager-scheduler-design.md` | The four edits; the validation table's heads |
| REQ-MODERNIZATION-001 | `sdlc/artifacts/requirements/modernization/REQ-MODERNIZATION-001-restore-play-store-eligibility.md` | AC-24 to AC-27 |
| Story U-088's contract verification | `sdlc/artifacts/build/sprints/sprint-025/U-088/contract-verification.md` | The form |
| `BackupFailureNotice.kt` (planned), `BackupWorker.kt`, `WorkerCancellation.kt`, `WorkerRetry.kt`, `BackupTurn.kt`, `BackupType.java` | `app/src/main/java/com/zegoggles/smssync/service/` | The place, the record, the turn, the cap |
| `DataTypePreferences.java`, `Preferences.java` (`:196-198`, `:254-263`), `App.java` (`:225-300`, `:340-405`), `FlowCollectHelper.kt`, `mail/DataType.java` | `app/src/main/java/com/zegoggles/smssync/` | The store, the switch-off, the channel, the settings event |
| `MainSettings.java` (`:70-100`), `MainActivity.java` (`:505-540`), `strings.xml`, `backup_descriptor.xml`, `lint.xml`, `AndroidManifest.xml` and `build.gradle` (by a search) | `app/` | Reset, the disconnect, the permission, Android's own backup, lint |
| The four planned test files; `RefusedBackupResultTest.kt`, `LateVisibleSmsBackupTest.kt`, `LateVisibleSmsSkipResetRestoreTest.kt` (in part) | `app/src/test/java/com/zegoggles/smssync/` | What the tests assert; what the change reaches |
| Class files of work-runtime 2.9.1 and androidx.core 1.9.0 | the Gradle cache | Rows 19, 59, 84, 111; C-1 |

## Phase Completion Report
---
story_id: "U-089"
phase: "plan-gate/contract-verification"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-089/contract-verification.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "Iteration 1 on plan blob e87962b8 (Amendment A1; tool ef85fc3d) and the contracts as CR-026 left them at 29db9ff8. 111 sentences checked, none plainly untrue; six true with a named condition. No Blocker. Three Shoulds, all prose, none needs the tool or a blob changed: S-1 a cancel between the job check and the return is not seen, so that result is counted (plan 3.1, item 7 of Not verified, the addition to CR-026); S-2 sections 6 and 14 say the count writes less than it does (a refused MANUAL or broadcast attempt dates its kinds too); S-3 the prescribed words of the device record say more than close-out text Z-3 and have no form for a step not run. Six Coulds, seven Observations. I0's start checks print what is expected; CR-026's eighteen searches, class counts, 56 names and numstat pairs hold on a full clone. Section 6 lists eight places that ruling 234 (1) touches; Z-6 alone does not take 'alert once' out of the design's list. Nothing compiled, no test run."
---
