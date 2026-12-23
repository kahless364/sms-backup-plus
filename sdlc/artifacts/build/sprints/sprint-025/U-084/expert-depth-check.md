---
artifact_type: gate-result
gate: expert-depth-check
gate_id: "expert-depth-check"
checkpoint: plan-gate
story_id: "U-084"
verdict: PASS
verdict_detail: "PASS with recommendations for Amendment A5 (3 should, 4 could); A4: FAIL (M-6, text); A3: FAIL (M-4, M-5); A2: FAIL (M-2, M-3); A1: FAIL (M-1, text); iteration 1: PASS with recommendations"
severity: warning
iteration: 1
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-23T08:46:11Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-084/plan.md (Amendment A5, blob bdcf242ae77600cc10459bd2c397abbdd9b00c9d; before: A4, blob 0504f5f0…; A3, blob 0c66fb3e…; A2, blob 977d0162…; A1, blob 5341de2f…; iteration 1, blob 44952ba4…)"
base_commit: "eddb0982"
blockers: 0
---

# Gate Report: expert-depth-check — U-084

## Delta re-check of Amendment A5 (2026-12-23, plan blob `bdcf242ae77600cc10459bd2c397abbdd9b00c9d`)

### Verdict: PASS with recommendations (3 should, 4 could); no must

- **The statement of the four kinds is true and complete in my model,** and so are the corrected sentence and "without a restore only late SMS". I found no counter-example.
- **S-11 (should):** the owner's text is right, but its advice misses the most useful step, a backup *before* the restore, and says too little about Reset.
- **S-12, S-13 (should, for the brief 10.6 only):** existing tests would hang with the lock, and a stopped waiter has a price the brief does not name.
- All code, test and tool blobs equal those of A3.

### 1. The four kinds

My model, every upload one step, the backups overlapping in every way, 24,000 orders for each row:

| Orders without a Reset | More or another SMS lost |
|---|---|
| No limit; no stop, no late SMS; a restore and one or two other backups, a seeding run included, writes inside the first reading included | 0 of 72,000 |
| No limit; late SMS, no stop: no other backup / with other backups | 0 of 48,000 / 0 of 48,000 |
| Limit; one restore, writes inside the first reading, ordinary or seeding run | 0 of 48,000 (the planner's clock finds kind A here; my model does not reach its timing) |
| Limit; one restore, late SMS | 28, all kind C |
| **No restore,** other backups; no late SMS, with and without a stop | **0 of 48,000** with a limit, 0 of 48,000 without (from the re-check of A4) |
| **No restore,** late SMS | 84 with a limit, every one of them an SMS that appeared late; 0 of 48,000 without |
| Everything together, with a limit | every loss within A to D |

- **No loss outside the kinds,** and none narrower than worded. Kind D is the right general form of my M-6. That C together with D can lose an SMS without a limit I could not reproduce in 48,000 orders; I did not find it wrong either.
- The four kinds are now causes and not descriptions of single orders. That is why they hold where the earlier wordings did not.

### 2. The owner's text

**True, not overstated, and mostly in plain words.** The two halves of the condition match kinds B, C and D without a limit, and the numbers are those of his setting (407 + 99 = 506). Two details: "that backup is then cut off" can also be the *other* backup ("one of the backups"); and "in the very moments in which a backup picks its SMS" is right for the cause, though another backup may join over the next seconds.

**S-11 (should): the advice.**

- *"Switch auto backup off and let a running backup finish"* removes the overlap. It does **not** protect the SMS that are waiting at that moment: with auto backup off nothing backs them up, and a restore that brings back an SMS six hours or more newer puts them out of reach. That loss exists today too and is larger than everything 2.5 speaks of. **A backup before the restore closes it.** It also helps on a new phone: without a first backup the next one counts the phone's own SMS of the last six hours as backed up (section 10, item 14).
- It does not say that auto backup has to be switched **on** again, and that until then nothing is backed up.
- A backup started by another app is not stopped by the switch.
- *Reset:* "with duplicates" hides the size. It is one more copy of **every** SMS on the phone that is already in the mailbox, and of MMS and calls too, if they are backed up: with ten thousand SMS, ten thousand more mails, again at every Reset, and it can take hours. A later restore is not harmed: an SMS already on the phone is skipped.

**Replace "*What you can do:* … with duplicates." by:**

> *What you can do.* Before a restore: switch auto backup off, press Backup and wait until it is done, then restore, then switch auto backup on again. Then nothing waits that the restore could pass over. If you think an SMS is missing, "Reset", pressed while no backup runs, backs up everything on the phone once more. That puts a second copy of every message into the mailbox, also of MMS and calls, and can take hours.

### 3. The brief 10.6

**The mechanism is right.** A `Mutex` around the whole run, taken after the foreground request and before the first reading, is what I would build. Its waiters are served in the order they came, a waiting run blocks no thread and leaves at once when it is cancelled, and `withLock` gives the lock back on every end of the run. One process only (the manifest names no other). Taking it once at the outside is necessary, because it cannot be entered twice.

**S-12 (should): existing tests would hang.** Several tests start a complete second backup **from inside** the first, on the same thread, through `doWork()`: two places in `LateVisibleSmsOverlapAndGuardsTest` (`:107`, `:123`), U-082's `overlappingUpgradeSeeding_lateSmsUploaded`, and this story's `otherBackupsUploadAndPrune_…` and `twoBackupsChooseAtOnce_bothHear`. With the lock the inner one waits for the outer one for ever. Add to the brief:

> **Existing tests change on purpose.** A second backup started inside the first through `doWork()` waits for ever. These tests are rewritten: either they expect the second one to wait, or, where they guard the record's own lock and the hearing, they start below the lock, at the fetch. The hearing of U-084 stays needed, because a restore still overlaps.

**S-13 (should): the price of waiting.**

1. *Every stop counts as a run attempt.* The contract says so ("A stopped run counts as a run attempt", "after four stops by the system, the first real mail failure of one-time work ends it as failed without a retry"). "A stop alone never ends it" is true, but a backup stopped four times while waiting loses its retry at the first real failure. The brief should say it or find a way around it.
2. *Waiting is running, for Android.* It uses up the job's time and also the app's quota of run time, keeps the phone awake, and for a waiting manual backup it uses up the time allowed for its foreground service. Behind a first backup of some hours an automatic one would start, wait about ten minutes, be stopped and start again, several times. (General knowledge, to be checked.) A cheaper form for that case: an automatic run that finds the lock taken leaves a **stored** mark and ends, and the holder looks once more before it gives the lock back. It must be stored, because the process can die.
3. *How long a blocked upload holds the lock.* "Up to 30 s to connect, 120 s to read" is per call and covers reading only; one upload makes several calls, and nothing in the code limits a *write* into a dead connection. That can take many minutes, until the system gives the connection up. The brief should name the other blocking calls inside the lock as well: the token refresh, the calendar, the contacts and the provider.

**C-11 (could): cancellation.** The waiting call throws a `CancellationException`. It must reach WorkManager as that and not pass through the broad `catch` as a failure; story U-074's rule covers it if the lock is taken inside that `try`. Say where it stands.
**C-12 (could):** a test that hangs keeps the lock for all later tests of the same process. Let the tests use a time limit, or give each its own `Mutex`.

**The two questions.** *A restore and the lock: no,* I agree with the planner, for its own reason (either side could wait for hours) and because the lock would not help: a restore passes a waiting SMS beside a backup or after it. What helps is the backup before the restore (S-11), which the restore screen could offer. *A manual backup ahead of waiting ones: no.* Order of arrival is simple and cannot starve anyone; the one that runs is not interrupted in either case, and a manual one that comes later usually finds the work done.

### 4. The reasons, and 10.5

- **2.6 and SC-11: fair now.** They say plainly that an order of upload exists that cures kind B without a late SMS, that the old stop mode is weak evidence, and what the real reasons are.
- **10.5: right.** Question (e) is put as the owner's, with the requirement's own preference; C-9 and C-10 are taken correctly. The order of work, 10.6 and U-085 first and then deciding whether anything is left, is what I would advise.
- **C-13 (could):** in question (a) name the owner's own remedy, a backup before each restore. With it and with 10.6 little is left for which the root cure would be needed.
- **C-14 (could):** 10.6 says "auto backup off during a restore does the same" as the lock would. Add "except for a backup started by hand or by another app".

### Not verified in this re-check

- The planner's 2,280,000 orders and its common clock. My model has steps, not durations, and its figures are no probabilities.
- Android's limits and quotas, how long a write into a dead connection blocks, and WorkManager's treatment of a stopped waiter: general knowledge or the contract's text, not tested.
- The words of the owner's text against the final screens. Nothing was compiled or run with Gradle.

### Phase Completion Report (delta re-check of A5)
---
story_id: "U-084"
phase: "plan-gate/expert-depth-check"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-084/expert-depth-check.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
notes: "PASS with recommendations, no must. The four kinds and the corrected sentence hold. S-11: advise a backup before a restore and state the size of a Reset. S-12, S-13 concern the brief 10.6 only."
---

**The earlier results follow, unchanged.**

---

## Delta re-check of Amendment A4 (2026-12-23, plan blob `0504f5f08cd031b5ea924155c100bb4e2be45ecc`)

### Verdict: FAIL (warning severity), one must, text only

- **M-6 (must):** the four kinds are not complete. **With a per-run limit** there is a fifth: two backups choose at overlapping times beside a restore. Nothing has to stop, to arrive or to fall into the first reading. The sentence "always in one of four
  kinds" in 2.5, 10.4 and the story has to change. No code and no freeze is in question; I would accept this kind like the others.
- **For the default settings the statement is true and complete in my model:** without a limit 0 of 120,000 orders lose more or another SMS when the upload does not stop, and every loss beside a stop falls under kind 3 or 4.
- The planner's correction of my cure is right. The reason given for not taking it is weaker than the plan says (section 2).

**How checked.** All code, test and tool blobs equal those of A3. In my model each upload of any backup is now one step, as `backupCursors` does it, and second backups may overlap in every way.

**A correction of my own report on A3.** The example I gave there for kind 2 (+ 7.7 and + 18.1 h) came from a run of my *cure*, not of A3. The planner is right: A3 uploads + 7.7 h first. The finding stands without it: in 75 of 106 losses under kind 2 no late SMS was waiting.

### 1. M-6: the fifth kind

**Fixed case.** Limit 1. The SMS at D is recorded; + 7, + 11 and + 19 h wait. Backups A and C have both begun and asked for the window. A restore inserts + 9 and + 8 h. A chooses and uploads **one** SMS. Then C chooses.

| | A | C | Later | Lost |
|---|---|---|---|---|
| Today | uploads D again, so + 11 h is not stored yet | takes + 11 h as well: a duplicate | + 7 h (four hours below), + 19 h | nothing |
| New text | uploads + 11 h | knows that; the next SMS above the raise is + 19 h | + 7 h is twelve hours below | **+ 7 h** |

Followed by hand through the applied code: for C the raised watermark is + 11 h, `first = 1`, `asked = 1`, and + 19 h is the first row above it. The planner could not see it, because its second backups take their steps "after they had chosen".

It is very rare: a limit, a restore, two backups, and an upload of one inside the choice of the other. In my model it is 1 to 5 of 24,000 orders beside a restore and a second backup. I found none without a limit and none in two backups without a restore.

**Text for 2.5 and the story:**

> (5) With a limit, two backups choose at overlapping times beside a restore: today the first one is still uploading old SMS again, so the second one picks the same new SMS once more; under the new code the first has already stored it, and the second takes a newer one, six hours or more above one that waits.

Write "always in one of **five** kinds" and, in kind 3, "after **a** backup has asked": with two backups it can be the second one's question.

### 2. The stops, the kinds and the cure

- **How a stop is counted:** right as read in the code, one append per row and then the commit.
- **Kinds 2 and 4: worded exactly.** In all 700 losses beside one restore and a stop, it was the run's own upload that lay six hours or more above the SMS that waited. "One more, or another one" is right, and no late SMS is needed.
- **The correction of my cure is right:** "the first `wasted` of the others" could be an SMS above the raise. Only those at or below it may go first. With that, my model gives 0 more and 0 another in 24,000 orders beside one restore, no limit, the upload stopping.
- **Can the old mode happen?** *Not as a stop that comes with time or after a number of appends.* A lost connection, the end of a job or a dead process does not know which SMS is new, and an old SMS costs a full append. Then "after k new SMS" would mean that today's run made one or more appends more than the new one in the same time. Uploads differ in length, so that is
  not impossible, but nothing makes it the normal case. One situation comes near to it: the server refuses *one particular* SMS. Then both texts end at the same SMS; but every later backup would end there too, and this is another defect. So "the two modes ask for opposite orders" is correct as logic, but **the 381 orders of the old mode are weak evidence against the cure.** The better reasons are the freeze, that kind 3 stays in any case, and
  that the corrected cure also loses an SMS here and there that A3 keeps. S-8 (should): say so in 2.6 and SC-11, because the owner is asked about kind 4 and should not think that no order of upload can cure it.

### 3. Fair to the owner?

**Mostly, but it reads like a proof, and it leaves out what he can do.**

| Point | Finding |
|-------|---------|
| The numbers | Not overstated. But they mix the settings. His setting, no limit, is the better news: 47 orders lose more and 6 another, 46,630 lose fewer, of 290,090 |
| "Orders" | Nowhere in the note is it said that they are no probabilities. 2.5 says it |
| What must coincide with the default settings | Understated: kind 4 is given only as "as (2), without a limit". That two SMS not yet backed up must lie six hours or more apart, and that the upload must break within its first few SMS, stands in 2.5 only |
| What a loss means | Missing: the SMS stays on the phone, and nothing tells him that it is not in the backup |
| What helps | Missing: a Reset while no backup runs uploads everything again, at the price of duplicates; and with auto backup off during a restore the two do not meet, as long as no other app starts a backup |
| Today's code | The note could say more plainly that the same coincidences cost more SMS today |

**S-9 (should): put this in front of the note, for the owner:**

> **In short.** With your settings (no limit per backup) the new code can miss an SMS that today's code would have saved only if all of this comes together: a restore, or a second backup, writes within the milliseconds in which a backup chooses its SMS; the connection breaks, or Android stops the backup, within its first few uploads; and two SMS that are not backed up yet are dated six hours or more apart, or one appears on the phone six hours or more late. Today's code loses SMS in the same situations, and in far more of the cases
> we tried: the new code did worse in 53 of 290,090 and better in 46,630. These are cases tried on a computer, not a forecast. A missed SMS stays on the phone, but nothing tells you that it is not in the backup. "Reset", pressed while no backup is running, backs up everything again, with duplicates. To be on the safe side, switch auto backup off while you restore.

### 4. Backups that wait for one another (a later story)

One process-wide lock around a whole backup run is the right form. One chain of work under a single name is not: contract CNTR-MODERNIZATION-004 (INV-1) gives each type its own name with REPLACE, and periodic work cannot join a chain. The run must take the lock before it reads anything. **It removes** the "another backup" cause of kinds 1, 3, 4 and 5, the duplicates of two overlapping backups and the defect of row 13; then only a restore, which the owner starts, can overlap.
**It costs waiting.** A triggered backup behind a long one uses up its own time as an ordinary job (about ten minutes) while it waits; Android then stops it and starts it later. A cancelled run inside a blocked append keeps the lock until the connection times out, so the wait must be cancellable, and a manual backup should show that it waits. **Giving up instead of waiting is the trap:** if a run ends because another one is busy, an SMS that arrived after that one had asked has lost its trigger and waits for the next message or schedule. So: wait,
or leave a mark that makes the busy run look once more at its end. I see no new way to *lose* an SMS, only to delay one; a delayed one is lost only if a restore passes it by six hours, as today. **It is much cheaper and safer than the root cure,** a few lines, no stored format, no requirement change, **and a complement to it:** it does nothing about a restore, nor about SMS that wait because of a limit. I would do it first, as the answer to BUG-032, item 2, and decide on the root cure afterwards; with auto backup off during a restore,
little is then left for the default settings. Ruling 119 is not in the way, because the reasons against keeping backup and restore apart (hours of waiting, in both directions) weigh less between backups, which are normally short.

### 5. The brief for the root cure (10.5) and item 14

**Right in the main:** two jobs in one date is the root, and the two forms, what each protects and the owner's questions are well put. Three points:

- **S-10 (should): one rule prefers a loss.** "A record that is cut or lost must raise the settled date, not lower it" passes over every SMS that waits. The requirement says "a duplicate is preferred to a lost message". The other choice uploads everything above the date again, perhaps thousands. That is a question for the owner, (e), not a rule.
- **C-9 (could): the size is less frightening than it sounds.** The record grows between a restore and the end of the next backup that leaves nothing waiting; then the date moves up and the record is pruned. It stays large only if every backup leaves something, for example with a small limit.
- **C-10 (could): two backups.** Say how two runs move the date: under the lock, and only upwards. For the cheap form also who may clear it: a run must not remove a date that another one has set.

**Item 14 is right.** Read in the applied code: a restore stores a watermark and no marker, so the next backup takes the seeding branch (`:90`) and records every visible SMS of those six hours. The test it proposes would be red today.

### Not verified in this re-check

- The planner's 870,000 orders and their code. My model is mine and simplified; its figures are no probabilities.
- How long Android lets a waiting job run, and how WorkManager treats it after a stop: general knowledge, not tested.
- Nothing was compiled or run with Gradle.

### Phase Completion Report (delta re-check of A4)
---
story_id: "U-084"
phase: "plan-gate/expert-depth-check"
verdict: "FAIL"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-084/expert-depth-check.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
notes: "One must, text only. M-6: with a per-run limit there is a fifth kind, two backups choosing at overlapping times beside a restore. For the default settings the statement is true and complete. S-9 gives a short text for the owner."
---

**The earlier results follow, unchanged.**

---

## Delta re-check of Amendment A3 (2026-12-23, plan blob `0c66fb3e49a875f00b1ca5f27ce9ee2da50164da`)

### Verdict: FAIL (warning severity), two musts

- **M-4 (code, or a ruling): point (a) of ruling 150 does not hold.** Without a limit and without a Reset, A3 loses an SMS that the start text keeps when the upload stops. The start text, A1 and A2 all keep it. It
  concerns the default setting, and the new upload order causes it.
- **M-5 (text): kinds 2 and 3 are stated too narrowly.** Kind 2 can lose one SMS *more* and needs no late SMS; kind 3 can occur without a limit.
- **The seeding cure is right as built,** the planner's correction included. Kind 1 is stated correctly, and I agree that no rule within the limit avoids it.

**How checked.** All 32 edits applied in the scratch folder; every blob the plan states for the files I can build, the tools, the test file and the injections is right. My model now has the stored-record count, the new upload order, a stop, arrivals with any date, writes inside the first reading, and seeding.

### 1. M-4: an upload that stops, without a limit

**Fixed case.** No limit. Watermark D, the SMS at D is recorded; new ones wait at + 1.8 h and + 10.9 h. During the window query a restore inserts + 6.5 h and + 6.6 h. **The first upload succeeds, then the connection is gone.**

| Text | The one upload | Later | Lost |
|---|---|---|---|
| Start | D again (its entry was pruned, so it looks late) | + 1.8 h, + 10.9 h | nothing |
| A1, A2 | + 1.8 h | + 10.9 h | nothing |
| **A3** | **+ 10.9 h** | the watermark is now 9.1 h above + 1.8 h | **+ 1.8 h** |

No second raise is needed: the run's own first upload does it.

**Why the planner's enumeration shows 0.** Its stop comes "after 0 to 3 **new** SMS", so what today's code uploads a second time costs nothing. A lost connection or the end of the job comes after a time, that is after a number of *uploads*, whatever they carry. Counted so, 30,000 orders for each row, no limit:

| More / another | A2 | A3 | with the cure below |
|---|---|---|---|
| Restore; the upload stops | 0 / 98 | **152 / 32** | **0 / 0** |
| the same, second backup | 0 / 0 | 0 / 0 | 0 / 0 |
| the same, two second backups | 0 / 0 | 0 / 0 | 0 / 0 |
| Seeding run; the upload stops | 12 / 338 | **134 / 2** | **0 / 0** |
| the same, second backup | 0 / 0 | 0 / 0 | 0 / 0 |

Counted in the planner's way I also find 0 / 0 for A3 with one restore, seeding included. So its figures are right for its question; the question is not the one a phone asks.

**Cure (a few lines).** Today's run wastes its first uploads on old SMS. Use exactly these uploads for the oldest waiting ones; from then on go as A3 does:

1. At the last look also read the record as stored, and count `wasted`: the window rows that the run knows but the stored record no longer holds. Today's run would upload these again.
2. Order of upload: the late SMS; then the first `wasted` of the *others*; then the SMS above the raise; then the rest of the others. Which SMS are chosen does not change.

After any number of uploads the new run has then uploaded at least what today's run has, and its watermark is no higher because of it. The example of B-3 has nothing wasted, so it runs as in A3, and its guard should stay green. I tested the rule in the model, not code. A guard for the fixed case belongs with it (green at the start, red on A3).

If this is not wanted, ruling 150 (a) has to be withdrawn for uploads that stop, and the story's "without a per-run limit, none" with it.

### 2. M-5: the three kinds

| Kind | Finding |
|------|---------|
| **1. Inside today's first reading** | **Right.** What the new run can see is the same in both orders (P1 and P2). In P1 it would have to take the older SMS first, in P2 the newer one; with one place it cannot do both. Only exceeding the limit would |
| **2. The upload stops, with a limit** | **Too narrow.** Counted by uploads, A3 loses *more* in 89 of 30,000 orders and another in 5, and a late SMS need not be waiting. Example: limit 2, new + 7.7 and + 18.1 h, a seeding run, restored + 5.3 and - 1.1 h, a stop after one upload: today's run has uploaded only the restored SMS and keeps both; the new one has uploaded + 18.1 h and loses + 7.7 h. "Always another SMS, never one more" is true only if today's second uploads cost no time. With the cure of M-4 fewer remain (60 and 5) |
| **3. An SMS arrives after the run has asked** | Right with a limit; "asked" means the window query for a late SMS and the forward query for a newer one. **But it does not need a limit if the upload also stops:** today's run has got less far, so its watermark is lower. I found no order of upload that avoids it: 28 of 30,000 orders with A2 and also with the cure of M-4 (A3 has 235, most of them M-4 itself). Such an SMS becomes visible six hours or more after its date, so it lies outside what the look-back promises |

**Outside the kinds:** with one restore I found nothing. With a second backup that chooses *while* the first one does, 5 of 60,000 orders lose another SMS. There the second backup itself does different work on the two texts, so I do not count them, as before; the planner's second backups start to upload only after they have chosen.

**Text for 2.5, SC-10, 10.4 and the story** (with the cure of M-4; without it, (0) comes first):

> (0, only without the cure) without a limit: the upload stops after the run has uploaded an SMS six hours or more above an older one that waits. (2) With a limit, the upload stops: the new run has already taken a newer SMS where today's run was still uploading old ones again; one SMS more, or another one, is lost. (3) An SMS becomes visible after the backup has asked, dated six hours or more below a newer one the run uploads; with a limit, or without one if the upload stops.

"Without a limit there is no such kind" in 2.5 and "**without a per-run limit, none**" in the story then need "except (3)". Ruling 151 should be confirmed on this text; I think all three can be accepted.

### 3. The seeding cure and when a run seeds

- **As built: right.** Reading the stored record just before the look makes it a subset of what the run knows, so `first` never exceeds `remaining`. My own order of the two readings could have broken the limit. `first = 0` gives `asked = 0`: no priority, the oldest first, as today's run would have made no forward query at all.
- With a limit and no stop, my model gives 0 more and 0 another in 30,000 seeding orders (A2: 161 and 3), and nothing outside kind 3 when SMS arrive.
- **The planner's wider statement is right, and my "once per phone" was wrong.** It also happens on a new phone that restores before its first backup, and after a Reset followed by a restore. M-2 was therefore less rare than I said; it is cured in any case.
- **C-8 (could):** "A phone that has made one backup … has the marker" should read "that has uploaded an SMS, seeded or skipped". A first backup that finds no SMS writes -1 and no marker; if a restore follows, the next backup seeds. Also, the code's comment calls this branch "Upgrade" only.
- **For the owner's list, older than this story:** such a run counts every SMS up to six hours below the restored watermark as backed up, also one that never was. For an upgrade the requirement accepts that (AC-18); it says nothing of a new phone or a Reset.

### 4. The new upload order

It is sound for what it was built for, a stop followed by another large raise. Its price should be stated: **during the run the stored watermark can stand far above SMS that the run has chosen but not yet uploaded.** If the run ends then, the next one looks only six hours down. A2 and A1 did not have this among the forward rows. It is also why requirement AC-9 and AC-11 are touched (contract report).
The cure of M-4 removes the part that is worse than today; the rest is today's behaviour. Reading the rows back and forth costs at most one extra page change.

### 5. The root cure, as a direction

**Sound, and I would prefer it to more rules of this kind.** With a date "settled up to here" that only a backup moves, neither a restore nor the order of upload can put a waiting SMS out of reach, so rules like `chooseBesideARaise` could go. Two conditions: the record must keep everything above that date, also what a restore writes; and the look-back of six hours has to be measured from that date and not from the watermark. The size is the real cost: the record is one string that is rewritten at every write,
so after a large restore a file or a small database is needed. **A cheaper form** is to store the date of the oldest SMS a run leaves waiting, and to prune only below it while it is set. Normally nothing waits, the record stays as small as today, and no duplicates arise. Without the longer record every SMS between that date and the look-back would be uploaded again, after a restore perhaps thousands, so I would not do that.
The cheap form has one gap: it protects only SMS that a run has *seen*. An SMS that arrived after the last backup and is passed by a restore before the next one is still lost; only the settled date saves it. If the owner wants that case closed, the full form is the right story.

### 6. What else a specialist would say

- **S-7 (should): stop refining the comparison with today's code.** Four amendments have chased a bound that is defined by the accidents of the old code. After M-4 I would freeze the rule, state what is left as above, and put further effort into section 5. In my model the choice between the rules moves the number of lost SMS by about 3 %; the story as a whole lowers it by about a fifth beside one restore and by four fifths beside a second backup (no limit, upload stops).
- **Item 12 of section 10** is right: the number is compared under the same lock as the write, the screen alone is not enough, and the restore that goes on after a Reset is named as open. One addition: account removal calls the same method, so it is covered too, and there ending the run matters more, because the account has changed.
- **C-7** as taken is right. S-6 is taken correctly.

### Not verified in this re-check

- The planner's 520,000 orders and their code. My figures compare designs; they are no probabilities.
- The cure as Java, and that the guard for B-3 stays green with it. Nothing was compiled or run with Gradle.
- How long an upload takes compared with a second upload of an old SMS; I assume that they are alike.

### Phase Completion Report (delta re-check of A3)
---
story_id: "U-084"
phase: "plan-gate/expert-depth-check"
verdict: "FAIL"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-084/expert-depth-check.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
notes: "Two musts. M-4: without a limit, an upload that stops loses an SMS the start text, A1 and A2 keep; a small change of the upload order cures it in the model, or ruling 150 (a) is restated. M-5, text: kinds 2 and 3 are wider than stated. The seeding cure is right as built."
---

**The earlier results follow, unchanged.**

---

## Delta re-check of Amendment A2 (2026-12-23, plan blob `977d01620861bf83e1f71cf308c13397ecd00377`)

### Verdict: FAIL (warning severity), two musts

- **M-2 (code, a few lines): the bound of ruling 146 does not hold in the run that seeds after an upgrade.** There A2 loses an SMS that the start text keeps, without a Reset, without a second backup and with one
  small raise. The planner's orders do not include a seeding run. The cause is how "what today's code would take" is computed.
- **M-3 (text): the Reset orders of SC-9 are described too narrowly.** About a fifth of the SMS lost there were visible and within reach. Ruling 149 should be confirmed on the full statement.
- **For ordinary runs (the record's marker is there) my model agrees with the planner: 0 more, 0 another,** with two small reservations in section 1. The mechanism is sound.

**How checked.** All 30 edits applied in the scratch folder; every blob in the plan that can be computed from `HEAD` and U-082's edits is right, and so are those of the 24 injections. I wrote a new model from the resulting code, not from the planner's description: seeding, Skip, one or two second backups that also choose while the first one does, arriving
SMS, recorded rows above the watermark, limits 1 to 3 and none, 60,000 random orders per kind.

### 1. M-2: the seeding run

**Fixed case.** Limit 1; an upgrade: watermark D, no marker; an SMS at D (backed up by the old version), new ones at + 2 h and + 11 h. During the **seed query** a restore inserts + 7 h.

| | First backup | Later | Lost |
|---|---|---|---|
| Start text | uploads D again (its entry was pruned at once, so it looks late and takes the place) | + 2 h, then + 11 h | nothing |
| A1, and the third way alone | + 2 h | + 11 h | nothing |
| **A2** | **+ 11 h:** it lies above the raise, so it gets the place | the run's own upload has put + 2 h nine hours below the watermark | **+ 2 h** |

I followed this through the applied code by hand and in the model. It needs one restored SMS, a raise of any size, and no later raise at all.

**Why.** Today's code takes at most `remaining` SMS above the raise, and it computes `remaining` from the record **as stored**, in which seeded entries can be missing. A2 computes it from the entries the run has **heard**. That is right for choosing, but it is
not what today's code would do: the start text has fewer places left, so it does not carry the watermark so far. The added SMS above the raise is taken before an older one that waits, against the promise in 2.3 ("The added ones do no harm").

**Is it wide?** The gap is as long as the seed query and one write, so as real as the window query of the other cases. But it can happen once per phone, in the first backup after the upgrade from a version before U-070, with a limit and a restore at that moment. If every phone in use has already made that backup, it cannot occur; the
owner may accept it for that reason. **Ruling 146 leaves only these two ways: cure it, or bring it to the owner.** The cure is small.

**Proposed cure.** Count for the priority with the record as stored, and let the priority reach no further than today's places. In `getSmsItemsWithLookBack`, after `before`:

```java
        // What a run did before U-084 depends on the record as it is stored, not on what this run has heard.
        final Set<String> stored = preferences.getSmsBackupRecord();
```

In the first pass also count `lateStored` (rows not in `stored`), and then:

```java
            final int first = max > 0 ? max - Math.min(lateStored, max) : max;
            // asked = first + SmsBackupWindow.countAbove(stored, watermark)
```

`chooseBesideARaise` gets `first` too, and a row goes to `chosen` only if `above > 0 && above <= asked && chosen.size() < Math.min(first, places)`; otherwise to `others`. The loop's condition and the filling from the oldest stay.

| Model, 60,000 orders each | A2: more / another | with the cure |
|---|---|---|
| Restore, ordinary run | 0 / 0 | 0 / 0, the same SMS saved |
| Arriving SMS | 0 / 0 | 0 / 0 |
| Restore and one second backup | 0 / 0 | 0 / 0 |
| **Restore, seeding run** | **241 / 20** | **0 / 0**, and fewer SMS lost in all |

I tested the rule, not code. A guard test for the fixed case (green at the start, red on A2) belongs with it; the seeding run belongs in the planner's enumeration.

**The same cause in an ordinary run.** There the start of the selection and the first look are two neighbouring statements without a query between them, and the table treats them as one moment. If a restore's writes fall exactly between them, A2 loses more there too (33 of 40,000 orders with one restore, 0 with the cure). In practice that needs the
thread to be held up at that point for the length of two file writes. The cure removes it at no extra cost.

**Skip** cannot be judged with my model: it counts every SMS visible at Skip as skipped, so nothing is left to lose.

**Two second backups:** 5 of 60,000 orders showed a difference (1 more, 4 another), with and without the cure. There the other backups themselves do different work on the two texts, so "the same order" no longer means the same thing. I do not count them as a finding, but "0" is a statement about the planner's
way of cutting a second backup into steps ("after they had chosen"), and 2.5 should say so.

### 2. Why my earlier model showed 0 for the third way

The planner is right. My restores beside a second backup had one or two SMS, and few of my orders had the second backup choose first and upload last. With more restored SMS I now find 139 of 60,000 orders with one second backup in which the third way alone loses more. The part of
the explanation about Skip I can neither confirm nor refute, for the reason given in section 1.

### 3. The order of places

- **Well defined?** Yes, except for M-2. The run reads the stored watermark once, just before the forward query, where the start text reads it for that query. A change after that moment meets both texts alike. The rows above the raise are counted as the old `LIMIT` counted them, recorded ones included.
- **Does it cost elsewhere?** Late SMS are not touched: all of them still come before any forward row. In ordinary runs every SMS that the third way saves and A2 leaves is one the start text loses too ("another": 0).
- **S-6 (should): say what is given up.** A2 can lose an older SMS **by the run's own upload**, with no second raise. Limit 1, waiting + 1.8 h and + 10.9 h, restored + 6.5 h during the window query: the run uploads + 10.9 h, and + 1.8 h is out of reach. The start text does the same; A1 and the
  third way save both. 2.5 names only "a restore raises the watermark by six hours or more past one that waits". Add: "or if this run itself takes an SMS six hours or more above it, because today's code would have taken that one". I also tried "never take an SMS that puts an older waiting one out of reach": it saves about as many as the third way, but breaks the bound (106 more, 532 another beside a second backup). So the choice is right for ruling 146.

### 4. The mechanism's risks

| Point | Finding |
|-------|---------|
| Lifetime, `try` block | Right. The selection starts as the resource itself, so nothing can fail between start and block; `return` inside closes it after the rows are chosen. A first run closes it before its query |
| Two runs | Right. `remove(this)` compares by identity, since the class defines no `equals` |
| The five adding methods | Complete: the record is written by `putSmsRecord` in these five and removed only by the Reset. All hold the lock; the seeding with its marker check takes it twice, which Java allows |
| Memory, ABA case, one process | Right |
| Not answered | **C-7 (could):** an entry is told before `commit()`, and a restore's before the insert. If either then fails, the run passes over an SMS whose entry may not be stored. Harmless: after an upload the server has it, and for a restore the text came from the server. One line in the table would do |
| Wrong in one place | The comment of E-29, "so that no SMS waits now that did not then", is not true in the seeding run. With the cure it is |

### 5. SC-9: beside a Reset

**The cause is stated rightly, the kind of SMS is not.** In my model 1,348 SMS were lost by A2 and kept by the start text. Of these, 1,038 were already out of reach when the run began, as the plan says. **310 were visible and within reach.** Example: limit 3; waiting - 2.7, + 1.3, + 1.9 and + 20.4 h;
restored + 5.2 h; a Reset before the third upload. A2 has chosen - 2.7, + 1.3 and + 20.4 h. The last one is stored after the Reset, so + 1.9 h is out of reach. The start text had stored its last SMS before the Reset and so uploads everything again. A few cases need no limit: after a Reset a restore stores a watermark without a marker, and the next backup seeds
and counts waiting SMS as backed up. The plan mentions this in half a sentence; the QA note does not.

**M-3, text for SC-9, 2.5 and the story's addition (d):**

> (d) After a Reset in the middle of a backup, today's code often uploads every SMS on the phone again, and so also catches SMS that would otherwise be missed: one that becomes visible at that moment, one already out of reach, or one that was still waiting (because of a per-run limit, or because the next backup counts it as backed up). The new code can miss such an SMS (ruling 149).

I think ruling 149 can stand: the cause is the same accident.

**Is there no cure?** Not within this plan, I agree. **For a later story (recommendation):** let a backup notice a Reset. The Reset, under the lock, counts up a number; a run remembers the number of its start; after an upload it checks it under the same lock, and if it has changed it stores nothing and ends. The Reset then has its full effect,
at the price of one duplicate for the upload in flight. Stopping the backup from the screen is good for the user but not enough alone, because an upload in flight can still store its result after the Reset. A restore that goes on after the Reset needs its own answer, since it stores a watermark again.

### 6. D-1 and D-2

Both taken correctly: the failed run at the last row in 2.5 and in section 10, row 11, marked "derived"; the sentence on the alternative in 2.6 now speaks of "more SMS".

### Not verified in this re-check

- The planner's 680,180 orders and their code. My counts come from another model and other dates; they compare designs and are no probabilities.
- The proposed cure as Java. Nothing was compiled or run with Gradle.
- Whether a phone still exists that has not made its first backup since U-070.

### Phase Completion Report (delta re-check of A2)
---
story_id: "U-084"
phase: "plan-gate/expert-depth-check"
verdict: "FAIL"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-084/expert-depth-check.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
notes: "Two musts. M-2: in the run that seeds after an upgrade A2 loses an SMS the start text keeps; small cure given, or the owner accepts it. M-3, text only: SC-9 also covers waiting SMS that were within reach. Ordinary runs: bound confirmed."
---

**The earlier results follow, unchanged.**

---

## Delta re-check of Amendment A1 (2026-12-23, plan blob `5341de2f887859d4726033bd820058ed3b42c609`)

### Verdict: FAIL (warning severity), for one point of text, M-1

- **The code of A1 is sound, and I would build it.** The planner's reason for not taking my line is right.
- **M-1 (must):** what remains is stated too narrowly. SC-8's conditions are not all necessary: there are three further ways to a loss that the start text does not have. Ruling 145 rests on
  the narrow statement, and ruling 143 says that a fix for loss "does not ship with an unstated new loss". The cure is text and a renewed ruling; no code, blob, tool or test changes.
- **A third way exists (R-1):** it removes every case in which *more* SMS are lost than today, never exceeds the limit and changes no requirement. The owner should see it beside the other two.

**How checked.** The amended edits applied in the scratch folder: the blobs of `Prefs`, `Fetcher`, F-1, T-1, T-2 and of all injections are right, and every old text occurs once. My model now reads the record a third time, uploads SMS by SMS, and
compares the start text and A1 on the same order of steps, with one to four waiting SMS, limits 1 to 3, a restore of one to four SMS, a second backup, and a Reset.

### 1. The cure (E-9)

**Sound.** Joining the reading withholds nothing that should be uploaded. An entry is written only for an SMS that is on the server, was rejected, seeded, skipped or restored; my line would have ignored an entry seen before the forward query and pruned after
it, and would have uploaded that SMS again. The joined set only grows during a run, so the rule "forward rows only if all late rows" still holds. `lateBefore` is counted before the new reading, so a run can stay under its limit, never pass a late SMS.

The failing sets follow from the new text: M-G4 now fails only the first case of AC-3 (in the other two the added reading has seen the entries), and M-G11 fails only the guard.

### 2. M-1: the residual is wider than stated

SC-8 as worded is sufficient, but its conditions (2) and (3) are not necessary:

| Kind | Example (watermark D) | Which condition of SC-8 fails | More lost than today? |
|------|------------------------|-------------------------------|-----------------------|
| **a. One restored SMS is enough** | Limit 2, new SMS + 9 h and + 10 h. During the window query: restored + 8 h, then + 1 h; later restored + 17 h. The run uploads + 1 h and + 9 h; + 10 h is lost | (3): one further restored SMS, though the limit has two places. Another waiting SMS takes the other | Yes, by one |
| **b. No restored SMS at all in the window query** | Limit 2, new SMS + 1, + 8, + 9 and + 10 h, two backups at once. After the first run's reading the second uploads + 1 h and + 8 h, which prunes the entry of + 1 h. The first uploads + 1 h again and + 9 h; a later restore of + 17 h puts + 10 h out of reach | (2) and (3): the raise and the pruned SMS come from a second backup (BUG-032, item 2) | Yes, by one |
| **c. The phone's own older SMS takes the place** | Limit 1, new SMS + 5 h and + 9.6 h; restored + 7.9 h during the window query, later + 26.6 h. Today + 9.6 h is uploaded and + 5 h is lost; with A1 the reverse | (3), and often (2): any raise will do, also one below six hours | **No.** One for one, and the older SMS is the one saved |

Kind c is by far the most frequent in the model. It is a good exchange, but it is still an SMS that today's code uploads and A1 does not. The planner's count has no such order, probably because its sets of dates hold no two waiting SMS of this kind.

**What all of them have in common** (it held for each of 4,612 such losses in 480,000 random orders, and it follows from the code):

1. a per-run limit;
2. the stored watermark is raised above the run's own one between the first reading and the forward query, by a restore or a second backup;
3. the lost SMS is dated above that raised watermark and has to wait, because other SMS take the places of the limit;
4. a restore raises the watermark by six hours or more past it before the next backup.

**With a Reset** the comparison means little: today's code then uploads every SMS on the phone by accident, also those already out of reach, and that outcome was given up on purpose (ruling 119, Q-3). There the limit is no condition. **The seeding run** adds no
kind of its own. **MMS and calls** have their own watermarks, which no restore raises (read in `RestoreWorker`): a displaced one is delayed, not lost. **Two backups without a restore** lose nothing on either text.

**Text for 2.5,** in place of the bullet "Row 12, a displaced SMS":

> - **An SMS that has to wait (with a per-run limit), SC-8.** The run keeps its first watermark. If a restore or a second backup raises the stored one before the forward query, today's code jumps ahead to the raised value; this one does not. SMS that today's code would have jumped over now come
>   first and take places of the limit, and an SMS dated above the raise waits. If a restore then raises the watermark by W or more past it before the next backup, it is lost. A place can be taken by (a) a restored SMS whose entry was pruned during the run (one is enough, if other SMS take the remaining places); (b) an SMS that a second backup has uploaded and
>   pruned during the run; (c) an SMS of the phone that nobody has uploaded: then the older one is saved and the newer one lost, and no more are lost than today. Only (a) and (b) lose more than today.

Change with it: R9, SC-8, the parenthesis "(all of the kind above, limit 1)" in the table ("in the sets of dates tried"), the last lines of 10.3 and 10.4, and the verdict's sentence. In the story, the note on ruling 145 and the words "the one order of events" need the same correction.

**My advice on the ruling:** it can stay as it is. Kind a and b are as rare as the stated case, and c costs nothing. In the model A1 loses 13 % fewer SMS than today where a restore overlaps a limited run.

### 3. The alternative, and a third way

**"Rows no later run can reach do not count against the limit."** The direction is right: no order in my model loses more SMS than today (kind c still exchanges one for another, so "0 orders worse" is true of the number, not of each SMS). The description lacks what
the owner needs most, and one text is wrong:

- *What the extra rows are:* SMS of the phone that **no later run will ever upload**, plus the few restored ones of kind a. The limit is exceeded exactly by what would otherwise be lost, today and with A1.
- *When:* only in a run during which a restore or another backup raises the watermark; every other run keeps its limit.
- *How far:* up to all waiting SMS older than six hours below the raise. With thousands waiting this can take hours; if the job is stopped, the rest is lost as it is today.
- *Wrong:* the story's note and ruling 145 say "a whole **restored** backlog". It is the phone's own backlog. The plan's 2.6 has it right ("as many rows as the raise leaves behind").

Proposed for the owner: "A backup that overlaps a restore may exceed your limit, by the SMS that would otherwise never be backed up. It saves more SMS than any other choice (in the model 36 % fewer lost than today, against 13 %)."

**R-1 (should): put a third way before the owner.** Let a running backup hear of every entry written meanwhile, also if it is pruned at once:

- `getSmsBackupState()` registers a set for the run, under the lock; every method of `Prefs` that adds an entry adds it to the registered sets too, before pruning.
- The two later readings return the record joined with the run's set; the run takes its set off the list in a `finally`.

| In the model | start | A1 | rows out of reach not counted | this |
|---|---|---|---|---|
| Orders that lose more SMS than today (restore, or restore and second backup; 139,470 with a limit) | - | 118 | 0 | **0** |
| Orders that upload a restored SMS (the same, and 27,420 without a limit) | 5,241 | 5,338 | 7,152 | **0** |
| SMS lost, restore against one backup with a limit | 94,626 | 81,986 | 60,385 | 80,565 |
| Exceeds the limit | - | no | yes | no |

It closes the one blind spot of the design (added *and* removed between two readings), so kinds a and b and row 12 with its duplicate are gone. It loses nowhere else in the model, for the reason A1 does not: every entry is a true statement. Kind c and what is left of
row 16 stay. *Price:* about 25 lines, all in `Prefs` and `Fetcher`, a static list that must be cleaned up, edits inside methods that this plan so far only inserts text beside (so some of U-070's mutations need a second look), and an amendment A2 with its gates. It works only within one process, as the lock does.
I tested the idea, not code. **If simplicity counts more, accepting the residual with the text of M-1 is a sound choice too.**

### 4. The other findings

| Finding | State |
|---------|-------|
| S-1 | Cured; guard and M-G11 are right |
| S-2 | Done: 2.1 rows 12 and 13, 2.5, R1, the story |
| S-3 | **The mechanism is right** as far as SDK 36 shows: a position outside the window calls `fillWindow`, which runs the statement again and takes rows by number. One detail is missing (D-1) |
| S-4 | Done, both comments are exact now. The new sentence "counts against the limit" is true |
| C-1 to C-6 | Done as asked. The paragraph "Two backups at once" is right without a restore; kind b belongs beside it |

**D-1 (could), for section 10, row 11.** `SQLiteCursor` counts once and keeps the number. After a deletion the last position therefore no longer exists: once a later page has been fetched, the read of it throws and the run ends as failed. So the skipped SMS leaves an indirect trace,
unless the per-run limit ends the run earlier. In 2.5 write "dated earlier than the current one" for "below the current position", which can be read both ways.

**D-2 (could), for 2.6.** "**0 orders** worse than the start text" should read "no order loses more SMS than the start text", for the reason given above.

### Not verified in this re-check

- The planner's 490,776 orders were not repeated, nor their sets of dates seen; why kind c is missing there is a guess.
- The percentages come from random dates in my model. They compare designs and say nothing about how often anything happens on a phone.
- Nothing was compiled or run with Gradle. That a read after a deletion throws is derived from the source.

### Phase Completion Report (delta re-check)
---
story_id: "U-084"
phase: "plan-gate/expert-depth-check"
verdict: "FAIL"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-084/expert-depth-check.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
notes: "One must, text only: M-1, the residual of SC-8 is wider than stated; ruling 145 to be confirmed on the corrected statement. The code of A1 is sound."
---

**The report on iteration 1 follows, unchanged.**

---

## Verdict: PASS with recommendations

The core idea is right: take the union of two readings, do not react to a difference. It needs no retry and no rule for conflicts, and it removes far more than the story asked for.
Four things should change:

- **S-1 (one line of code, one test):** the decision to drop the `LIMIT` looks only at the first reading. Restored rows that arrive after it can fill the `LIMIT`, and a new SMS that today's code uploads can be lost.
- **S-2 (text):** "no worse than today" is wrong for restored rows above the run's watermark.
- **S-3 (text and a hand-over):** row 11, "Restore after B2: correct", holds only while the result fits into one cursor window.
- **S-4 (two comment lines):** two of the new comments are not exact, in a story about true comments.

**Read for this report:** the plan in full; the production files with U-082's and this plan's edits applied in a scratch folder; `SQLiteCursor`, `SQLiteQuery`, `CursorToBulkCursorAdaptor`, `ContextImpl` and
`PreferenceManager` (relevant parts) in the SDK 36 sources; the vendored `ImapFolder`. I also wrote a small model of the protocol, which runs every order of steps of one backup with a restore, a Reset or a second
backup, on the start design, the planned one and the amended one of S-1. It has no Android in it, and its counts are orders of steps, not probabilities.

## 1. The eight self-check criteria

| # | Criterion | Finding |
|---|-----------|---------|
| 1 | Pattern grounding | **Met.** Section 2a is present (ruling 104), and each pattern is tied to a place in this code. The usual name an expert would look for, optimistic concurrency, is missing (C-1) |
| 2 | Anti-pattern recognition | **Met.** Check-then-act, the sleep that hopes, the same-thread hook and the retry against a moving value are named and avoided |
| 3 | Trade-off articulation | **Met, one gap.** Five options for item 10 and seven alternatives, each with a reason. The price of keeping the lower watermark is not stated for the `LIMIT` (S-1, S-2) |
| 4 | Citation depth | **Met.** Chapters are given and marked "recalled, not opened"; SDK sources are named as read. One section number could be better (C-5) |
| 5 | Quality attributes (ISO/IEC 25010) | **Met.** All eight are judged. The reliability row should name S-1 if it is not taken |
| 6 | Tooling evidence | **Met.** Blobs, exact failing sets, missed lines per class. I recomputed all blobs of the injections: all right |
| 7 | Sequencing rigor | **Met.** Red run, two parts, regression, injections, gate; the session split and its resume check are thought through |
| 8 | Anti-slop check | **Met.** The table of 15 interleavings is what a senior reviewer would ask for and seldom gets. Its gaps are the subject of S-1 to S-3 |

## 2. The concurrency design

| Question | Finding |
|----------|---------|
| **Is the comparison complete?** | Rows are compared one by one with the union of both readings. Watermark, marker and record come from one moment. The watermark is not read again on purpose: a run that adapts to it would lose the late SMS below the new window. The marker needs no second look: it only decides about the seed, and U-082 checks it again under the lock |
| **ABA** (changed and changed back) | *Removed, then added again* between the readings: harmless, the first reading holds the entry. *Added, then removed* between the readings: neither holds it. This is the only blind spot. The restore's own pruning makes it (row 12). A Reset can make it too: a row restored after the first reading is then uploaded, which is what a Reset asks for. With a second backup the first run uploads the SMS once more |
| **Between the second reading and the upload** | Nothing is checked again. A second backup can upload the same SMS: a duplicate. A row a restore inserts later is not in the result, with one exception (S-3) |
| **Between the upload and the write** | A crash gives one duplicate (requirement AC-10). A Reset there is overwritten by the commit ("Changed on purpose") |
| **The lock** | One static monitor for a few preference calls. `synchronized` is not fair, but there are at most a few threads and each holds it for one read or one commit, so starvation does not matter here. The Reset on the main thread can wait for one file write, as today. No suspension point lies inside |
| **Visibility** | Every write of the three values is a `commit()`; it changes the values in memory first, then the file. The lock alone would not be enough: it works because all `Preferences` objects share **one** `SharedPreferences` object per file and process (`ContextImpl.sSharedPrefsCache`). The plan relies on that and does not say so (C-1) |
| **Two backups at once** (BUG-032, item 2) | Row 13 has one line for it. In the model no SMS is lost and none is uploaded more than twice, once by each run. The fix even removes a defect the plan does not claim: today, a second backup that prunes makes the first upload old, recorded SMS again (C-2) |
| **Duplicate or loss?** | Every remaining race ends in a duplicate, except three that need a per-run limit or a large raise: row 12, "more late SMS than the limit", and S-1. In all three the restore's raise causes the loss. The first two are ruled |

## 3. Recommendations: should

### S-1. Restored rows that arrive after the first reading can fill the `LIMIT`

`recordedAbove` is computed from `before`, the reading at the start. Rows that a restore writes and inserts between that reading and the forward query are not in it. They are dated above the run's
watermark, so the query returns them first, they use up the `LIMIT`, and the second reading drops them. This is item 10 again, by another door.

| Step (limit 1, watermark D, a new SMS at D + 2 h) | Today | Planned |
|---|---|---|
| The run reads D; a restore inserts a row at D + 1 h and raises | | |
| Forward query | from D + 1 h: finds the new SMS | from D, `LIMIT 1`: finds the restored row |
| Result of the run | new SMS uploaded | nothing uploaded |
| The restore goes on and raises to D + 9 h or more | - | the new SMS is out of the six hours: **lost** |

In the model (limit 2, two restored rows below a new SMS, then a raise by 10 h) the SMS is lost in 220 of 5005 orders today, in 1002 with the plan and in 36 with the change below. The restore's real order, oldest
upload first, is the order that does this. It stays rare: a per-run limit is off by default, and the rows must arrive within one window query. The sentence "so it makes progress" (2.3) is not true for such a run.

**Change, in E-9** (new text):

```java
                // U-084 (BUG-031, item 10): recorded rows above the watermark are returned by every run and
                // would fill a LIMIT. How many there are is not known, so then there is none.
                // Looked up again here: a restore may have written such entries since the start of the run.
                final boolean recordedAbove = SmsBackupWindow.countAbove(before, watermark) > 0
                        || SmsBackupWindow.countAbove(preferences.getSmsBackupRecord(), watermark) > 0;
                forward = performQuery(queryBuilder.getQueryForSMS(group, watermark, recordedAbove ? -1 : remaining));
```

It stays inside ruling 139: "while the record holds an entry above the watermark". Only a row written between this look and the query itself can still do it. Never sending a `LIMIT` would close that too, but it would change the query of every limited run.

**One guard test** (green on the start text, red on the plan's present text):

```kotlin
    /** Limit 1: a row restored above the watermark after the run began must not use up the limit. */
    @Test
    fun restoredRowAboveTheWatermark_duringWindowQuery_newSmsUploaded() {
        h.sms.add(D, PHONE, "watermark row")
        assertThat(ids(backup())).hasSize(1)
        h.setMaxItemsPerSync(1)
        val new = h.sms.add(D + 2 * HOUR, PHONE, "new")
        atTheNextQuery(WINDOW) { restore(h.preferences, restored(D + HOUR)) }
        assertWithMessage("uploads of the backup with the restore").that(ids(backup())).containsExactly(new)
        assertThat(backup().calls).isEmpty()
    }
```

By reading, it fails under M-G7 and under M-G4, so both failing sets grow by it; the planner derives the sets. It is a guard, so the red run expects 10 failures of 11 cases.
Add a row to the table in 2.1: "Restore between B1 and Qf, limit set, restored rows above D: Qf's `LIMIT` is filled by them".

**If the change is not wanted,** state the case in 2.5 and in R1, and in the story's note. Then it is an accepted loss, not an overlooked one.

### S-2. "No worse than today"

2.5 says of row 12 "The same holds today", and R1 says "no worse than today". That is right for a restored row *below* the run's watermark. For one *above* it, today's forward query starts at the raised watermark and does not return the
row; the planned query does. The bug names this price (item 4), and it is the right one to pay. **Change (text only).** In 2.5 replace "The same holds today." by:

> For a restored row at or below the run's watermark the same holds today. For one above it this is new: today's forward query reads the raised watermark and does not return the row. BUG-031, item 4, accepts this price, because
> the re-read watermark could pass over a genuine SMS.

In R1 write "stated in the method's comment; new for rows above the run's watermark" instead of "no worse than today".

### S-3. Positions are not stable over a long upload

A result larger than one cursor window is read in pages, and each page **runs the query again** (`SQLiteCursor.fillWindow`, `SQLiteQuery.fillWindow`, through `CursorToBulkCursorAdaptor.getWindow`; read in SDK 36). `LateVisibleSmsCursor` and the plain
forward cursor go by position, and the pages are fetched while the upload runs, possibly for hours. If a row with an earlier date is inserted or deleted meanwhile, all later positions move by one:

- **Inserted** (a restore after B2): a row already uploaded comes again, or the restored row itself is uploaded. So row 11, "Correct", is not exact.
- **Deleted** (the user deletes an old SMS during a first backup): one SMS is skipped, and later uploads move the watermark past it. The next run finds it only if it lies in the last six hours; otherwise it is lost without a trace.

This needs more rows than one window holds (some thousands of SMS, estimated), so it is a matter of large first backups. It is older than U-070, and nothing here causes it. In item 10's state the query without `LIMIT` makes a second page more likely.

**Change (text only).** Row 11, "Today" and "After the fix": "Correct while the result fits into one cursor window; otherwise see 2.5". Add to 2.5:

> **A result of several pages.** Each further page runs the query again, and rows are addressed by position. A row inserted or deleted below the current position during the upload moves the rest by one: one SMS is uploaded
> again, or one is skipped and, if older than six hours, lost. Older than U-070 and not cured here.

**For the orchestrator:** record this as a new item (BUG-031 for U-085, which deals with reads that end early, or a bug of its own). It is derived from the source, not run. A cure to assess: remember the last date and `_id` read, and compare on every move.

### S-4. Two comments that are not exact

| Edit | Text | Why not exact | Instead |
|------|------|---------------|---------|
| E-5 | "one consistent reading; the whole run works from this watermark" | A first run goes on to `buildQueryForDataType`, which reads the stored one again; E-3's own comment says so | "one consistent reading; a run that looks back works from this watermark throughout" |
| E-6 | "It is taken for a late one and uploaded once" | A row above the run's watermark is taken for a new one | "It looks like one not backed up and is uploaded once" |

**What an amendment for S-1 and S-4 costs.** I applied exactly these texts: `Fetcher` ends as `a9db2badc1debe03e0d501982c09000eb7a22fc0`, numstat `37 15`, and every injection's old text still occurs once. New blobs while applied:

| M-G2 | M-G3 | M-G4 | M-G7 | M-G8 | M-G10 | M-L8a | M-L18a | M-L19i | M-L19ii | M-L21 |
|---|---|---|---|---|---|---|---|---|---|---|
| `4655625a` | `cc023be1` | `617193b4` | `0e28a81f` | `d045c001` | `52f083f5` | `a7bf5f94` | `b73b6483` | `920beba7` | `de53e4ae` | `eac30ff7` |

The blobs of F-1 and T-1, the count (`T0 + 11`, `C0 + 11`), the case numbers and the two failing sets change with the new test. The number of Gradle runs does not.

## 4. Recommendations: could

**C-1. Name the design and what it rests on.** Suggested for 2.2:

> This is a snapshot, slow work outside the lock, and a second reading, as in optimistic concurrency control, but without its last step: there is no "has it changed? then start again". The union makes that unnecessary. So the ABA
> problem has one form only: an entry added *and* removed between the two readings (row 12). The lock protects one object: all `Preferences` of the process share one `SharedPreferences` per file, and every write under the lock is a `commit()`.

**C-2. Give row 13 its reason.** Suggested:

> Two backups (`INCOMING`, `REGULAR` and a broadcast are not kept apart; BUG-032, item 2) can each upload the same SMS once. None is lost: with the same limit, a run raises the watermark only after it has taken every late SMS it saw. Fixed on
> the way: until now a second backup that pruned the record made the first upload old, recorded SMS again.

**C-3. Let the test helper fail when it gives up.** After 3000 looks `startAndWait` returns silently, and the test goes on with an order nobody forced. After the loop add:
`check(!thread.isAlive || blocked >= 50) { "the other operation neither finished nor waited for the lock" }`. Worth doing with S-1, since F-1 changes then anyway.

**C-4. Say what the query without `LIMIT` costs, and what a stop does.** Suggested for R3:

> The number of uploads stays the limit, so the ten minutes of an ordinary job are no closer than before. The provider sorts and counts all rows above the watermark once, and the app holds one window of them. Progress is saved per message: a stopped run
> loses at most the one in flight, and late SMS come first. An entry with a date far in the future keeps the state for good; that costs time only.

**C-5. A better place in the book.** For "one lock for one invariant" the usual reference in *Java Concurrency in Practice* is 2.4, "Guarding state with locks" (from memory). 4.1 is about designing a class around its invariants.

**C-6. Put M-L8a first among the six re-runs.** It is the only set the simulation could not show. If it differs, the stop comes before five other runs, not after one.

## 5. Tests: worth and proportion

**Deterministic.** Yes. An overlap between queries runs in the provider's hook. One between two reads of the preferences runs on a second thread, and the first goes on only when that one has ended or waits for the lock. M-G1 and M-G9 prove that the
lock, and not luck, makes the tests pass. The limit of the method: it shows the orders someone thought of. The model found S-1 by trying them all, which is why I recommend the guard.

**Honest.** The plan says three times that nothing ran on Robolectric, lists the stand-ins, and reports M-L8a's 19 failures instead of 6 without explaining them away. Its substitute, the same effect on the start and the fixed text, is a fair argument and not a proof.

**The first real step is an adequate check.** I1 runs all 10 tests on Robolectric before any production edit and compares the label of the assertion each fails at, not just the count. D6 stops on any difference, and "began during" tells a hook that was never
reached from a wrong analysis. What I1 cannot show is that the fixed code really makes the second thread wait; I2, M-G1 and M-G9 do.

**Proportionate, at the upper end.** Each added test matches a defect of today's code, and each added injection guards a line no other one covers. The six re-runs could go without harm to a criterion, as the plan says. I would keep them: the method they
target is rewritten. I would add nothing beyond the guard of S-1.

## Overall Verdict

**Verdict:** PASS (with recommendations: S-1 to S-4 should; C-1 to C-6 could)

**Rationale:** The design is sound, its reasons are given, and its tests would notice each defect coming back. S-1 is the one point where the result can be worse than today for a real SMS. It is rare and cheap to cure before the build, and dear to find afterwards.

**Iteration:** 1

## Not verified

- That any of the code compiles, the changes of S-1 and the guard test included, and any test result.
- The model is mine and simplified: whole steps, no crash, no paging, one restore or one second backup at a time. The case of S-1 was also followed by hand in the applied code.
- S-3 rests on the SDK 36 source. How many SMS fill one window, and whether vendors' providers behave the same, is not known.
- The book references, the plan's and mine, are from memory.
- How long the window query takes on a phone, and so how likely S-1 and row 12 are.

## Phase Completion Report
---
story_id: "U-084"
phase: "plan-gate/expert-depth-check"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-084/expert-depth-check.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
---
