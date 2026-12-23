---
artifact_type: gate-report
story_id: "U-084"
gate_id: "plan-review"
checkpoint: "plan-gate"
subject: "sdlc/artifacts/build/sprints/sprint-025/U-084/plan.md (iteration 1 with Amendments A1 to A6, blob 9d900f26e73e97ddf62d297cfafa5e99a99747ef)"
verdict: "PASS"
agent: "Solution Architect (separate reviewer instance)"
reviewed_at_commit: "d3343493"
blockers: 0
observations: 4
---

# Plan Review: U-084 — Re-Check of Amendment A6

## Verdict of the sixth re-check

**PASS. No blocker.** The corrected statement is true and complete in all my orders, the plan's text and its code say the same about equal dates, and the table of fixed cases is true. All 76 code blocks equal A5's; every edit, test and tool is as confirmed for A3.

## Correction: my T1 was reported wrongly

**The planner is right.** In my report on A5 I wrote that today's code "loses nothing" in case T1 (limit 1). It loses b, and my own output said so; I misread it. My case had **no** gap in the first reading. The entry for T1 in B-7, below, is withdrawn as written. T2 and the finding itself stand: T2 needs no gap.

T1 traced again on both texts, with the times of every step:

| T1, limit 1 | Today | New code | Kinds |
|---|---|---|---|
| a is stored before the forward query, no gap (my case) | **loses b** | loses b | no difference |
| a is stored between today's two first readings | loses nothing | **loses b** | A and D |
| No gap; a third backup chooses after the second's first upload | loses nothing | **loses b** | D |
| No gap; the third chooses before that upload is stored | loses nothing | loses nothing | - |
| The gap, b one minute later | loses nothing | loses nothing | - |
| **T2** (no limit, the process dies) | loses nothing | **loses b** | B and D |

This agrees with the plan's rows (O-F1 on the wording of one of them).

## 1. Equal dates: plan and code agree

- `SmsBackupWindow.countAbove` counts `dateOf(entry) > watermark`. `chooseBesideARaise` uses it to decide what is "above", so an SMS dated exactly at the raise is one of the others and goes after those above it, oldest first.
- The comment of `chooseBesideARaise` says "above the raise", and 2.3 now says "a later date, not an equal one". Both describe the code.
- Today's forward query asks `date > ?` with the stored watermark, so today's run does not see such an SMS. A run that *begins* with that watermark finds it in the window query (`date <= ?`), as a late one, and takes it first.

**There is no difference between the text and the code.**

## 2. The corrected statement

> Without a restore an SMS is lost only if it became visible late, or if another backup uploads an SMS with exactly the same date while a backup chooses; and then only with a per-run limit, or if an upload ends early.

My clock generator again, now with equal dates (a waiting SMS takes another's date in half of the cases, an arriving or restored one in a third), a dying process, and the moment of every upload recorded, so that "while a backup chooses" could be tested literally. 1,500,000 orders:

| Without a Reset | Orders (with equal dates) | More / another | Fewer |
|---|---|---|---|
| No restore, limit | 500,000 (316,566) | 94 / 0 | 200 |
| No restore, no limit | 500,000 (316,566) | 20 / 0 | 183 |
| Beside a restore, limit | 150,000 (122,667) | 142 / 5 | 2,988 |
| Beside a restore, no limit | 150,000 (123,027) | 29 / 7 | 3,756 |
| No restore, backups wait for one another (10.6) | 200,000 (135,143) | **0 / 0** | 0 |

| Claim | Result |
|---|---|
| Every SMS lost without a restore was late or had such an equal date | **Yes:** 90 late, 43 equal date, **0 neither** |
| No late SMS and no such equal date: no loss | **0** of 715,041 |
| Equal date without a limit and without an early end: no loss | **0** of 3,833 |
| The sentence of 2.5 (no limit, no early end, nothing late) | **0** of 188,902, 120,342 of them with equal dates |
| No loss outside kinds A to D | 0 |
| No restored SMS uploaded, limit never exceeded | 0 |

## 3. The owner's text and the note

| Statement | Judgement |
|---|---|
| "one of the backups is then cut off within its first few uploads" | True; T2 is the case where both end at once |
| "or, more rarely still, one of two SMS with exactly the same time" | True |
| "Back up before you restore … Then no SMS is waiting that the restore could pass over" | **True.** With auto backup off and the backup finished, everything visible has been uploaded. An SMS that arrives during the restore carries the current time; a restored SMS would have to be dated six hours or more *after* it to pass it. That leaves only an SMS the phone holds back for hours, or restored SMS dated in the future (O-F2) |
| "switch auto backup on again" | Fits the code: it schedules a new regular backup |
| Reset uploads everything again, MMS and calls included | True: `clearLastSyncData()` removes the watermarks of all three types |
| "a later restore is not harmed by it" | True: the restore looks for an SMS or call that is already on the phone before it inserts |
| The note on the rulings | True, with the corrected sentence |

## 4. 10.6

- **The five places in four tests are the ones I found:** `LateVisibleSmsOverlapAndGuardsTest.kt:107` and `:123` (one test), `SmsProviderFaultsTest.kt:258` (`overlappingUpgradeSeeding_lateSmsUploaded`), and the two tests of this story.
- **The lock inside the `try` of `doWork()`** fits HEAD: the transport is created there, and the broad `catch` calls `rethrowIfCancelled` first.
- **Names and policies untouched, and the change record for the contract:** nothing contradicts the scheduler or the contract at HEAD.
- **Equal dates are covered by that story:** confirmed, 0 of 200,000.
- The figures in (d) for treating "equal" as "above" were not repeated; the rule is frozen.

## 5. Consistency

2.3, 2.5, SC-10, SC-11, 10.4, 10.5 and 10.6 agree with each other and with the unchanged edits, tests and tools. The old sentence stands in A5's history with its limit ("in orders in which no two SMS share a date") and a pointer to A6. Counts are as in A3: 32 edits, 20 tests, 18 injections, 8 re-runs, 31 Gradle runs.

## 6. Observations (none needs another round)

- **O-F1. The third form of T1** says that a third backup chooses "while the second uploads". Exactly: after the second's *first* upload. Earlier it finds b on both texts. On the new code's clock the second backup has then already ended; "while uploading" is measured on today's. The same holds for kind D in general.
- **O-F2.** The advice assumes the default, no limit per backup, as the owner's text says at its start. With a limit one backup may not be enough.
- **O-F3.** My earlier reports below contain statements that later ones correct: the first report's "nothing is lost", the stop count before A4, and T1 in the report on A5. The newest report governs.
- **O-F4.** The build is still the first real run of the 20 tests: nothing has run on Robolectric. The failing-first run (I1) comes before any production edit and stops the build if the analysis is wrong (D6).

## 7. Not checked

Nothing ran on Robolectric, on a device or with Gradle. The upload loop, restore loop and preference storage in my generator are stand-ins, and upload times are assumed. The planner's orders were not repeated. Orders with a Reset were not run. Whether and how often a phone gives two SMS the same date was not checked. The statements in 10.6 about Android's quotas and dead connections are general knowledge there and were not checked here.

---

*The re-checks of Amendments A5 to A1 and the report on iteration 1 follow unchanged.*


# Plan Review: U-084 — Re-Check of Amendment A5

## Verdict of the fifth re-check

**FAIL, one blocker, in the wording only, and a small one.** All 76 code blocks equal A4's; the code stays as it is.

- **Kinds A to D are complete and worded widely enough.** 0 losses outside them in 2,500,000 orders of a new, independent generator.
- **The corrected sentence holds.** 0 more and 0 another in 522,160 orders without a limit, an early end or a late SMS, 443,305 of them with another backup.
- **"Without a restore an SMS is lost only if it also became visible late" is not true.** There is one exception: **an SMS with exactly the same date as another one.** It is rare, but it also exists with the default settings, and the sentence stands in the owner's text without a condition.

## Blocker

### B-7. Without a restore: an SMS that was visible in time can be lost if it shares its date with another

**Fixed cases,** real classes, no restore, nothing late. Three SMS wait: a and b both dated + 4 h, c dated + 12 h; one old SMS at - 3 h. A second backup begins just before the first one stores its first upload, and asks for the forward rows just after it.

| Case | Today | New code |
|---|---|---|
| **T1.** Limit 1, nothing stops | second backup uploads an old SMS; b follows. Loses nothing | second backup uploads c. **Loses b** |
| **T2. No limit (default); the process dies after the second backup's first upload** | second backup was uploading an old SMS; b and c follow. Loses nothing | second backup has uploaded c. **Loses b** |
| T1 and T2 with b one minute later | loses nothing | loses nothing |
| T2 without the process dying | loses nothing | loses nothing |

**Why.** The first backup's upload of a raises the watermark to a's own date. For the second backup b is then not *above* the raise, so c goes first. The plan's reason, "a real backup takes the oldest first, so the older one must have appeared after it had asked", overlooks that b is not older but equal.

**How it shows in my orders without a restore** (1,000,000, with and without a limit): 201 SMS lost had become visible late, 2 had not. Both of these had the same date as another SMS. The planner's 165 of 165 is not disputed; equal dates are rare in random orders.

**It also explains O-D3.** All 40 losses without a restore, a late SMS or a write inside the first reading in my earlier generator were SMS with equal dates. They were not, as A5 says, caused by a second backup that took a newer SMS first.

**Kinds:** both cases fall under B and D as worded. No kind changes.

**Where:** 2.5 ("But without a restore an SMS is lost only if it also became visible late", and the reason after it); A5's table ("Without a restore every SMS lost had become visible late"); the owner's text in 10.4 and the story ("Without a restore this concerns only SMS that the phone itself held back for about six hours or more"); the note ("without one, only SMS that became visible late were lost").

**Fix (words only):**

> *Plan and note:* Without a restore an SMS is lost only if it became visible late, **or if it has exactly the same date as an SMS that another backup uploads at that moment**.
>
> *Owner's text:* Without a restore this concerns only SMS that the phone itself held back for about six hours or more, **or, more rarely still, one of two SMS with exactly the same time**.

Two SMS with one time can come about when a text goes to several people. I assume that; I did not check it on a phone. U-070 has a test for equal dates, so the case is a known one.

## 1. The generator

New for this re-check, and independent of the planner's. Every backup, the restore and each arrival is a coroutine on one virtual clock. Backups run the real `Fetcher`, `Prefs`, `Builder`, `Window` and cursors; queries take 0.1 to 10 ms before and after the answer, uploads 50 to 450 ms, and a repeated upload takes as long as a new one. One to three backups begin before, during or after each other; an upload is cut off or cancelled at any moment, or the whole process dies.
Time can pass inside today's first reading. It also fails if a query or a pause ever happens under the lock: none did.

**A correction on the way.** My first version let time pass at every read of a preference. Today's code reads more of them outside the lock, so its queries began a few milliseconds later and saw other SMS. That gave losses "outside the kinds" which were an artefact. The figures below are from the corrected version, in which both texts ask at the same time.

## 2. Kinds and sentence

| Without a Reset | Orders | More / another | Fewer |
|---|---|---|---|
| No limit | 1,250,000 | 261 / 72 | 30,936 |
| Limit | 1,250,000 | 1,304 / 71 | 23,196 |

| Claim | Result |
|---|---|
| No loss outside A to D | 0 with a limit, 0 without |
| Without a limit, what occurs | B alone 139; B with C 34; B with D 102; B, C and D 75; **C with D 54**. Never C alone, never D alone, never A alone: as the plan says |
| The corrected sentence | **0 / 0** of 522,160 |
| A late SMS alone does no harm without a limit | 0 of 105,354 |
| D's second half, "after it while a restore is still at work" | Needed, and wide enough: no loss with backups one after the other and no restore at work |
| No restored SMS uploaded, limit never exceeded | 0 in all orders |

## 3. Overlap and stopped backups

Read in the scheduler at HEAD and in the class files of WorkManager **2.9.1**.

- **Pairs without the owner:** `INCOMING` with `REGULAR`, and either with `BROADCAST_INTENT`. Right. The last one needs the setting for other apps as well.
- **The same name not side by side, with the one exception:** right. `stopAndCancelWork` removes the run from its maps and calls `interrupt`, which cancels the futures, tells the worker to stop and returns.
- **15 minutes:** right. The next run of periodic work is the last enqueue time plus the interval, and the trigger is set to 15 minutes.
- **1 minute:** right. The default is 60 s; the choices are 1, 3, 30 and 60 minutes, or never.
- **`REPLACE` on a running `INCOMING`:** stops it as described. The conclusion that it hits the first uploads only if that backup began about a quarter of an hour late follows.

## 4. The owner's text, sentence by sentence

| Statement | Judgement |
|---|---|
| A write in the moments in which a backup picks its SMS | True: in all 121 losses of six modes without a limit that I checked |
| Cut off within its first few uploads | True: at most 5 uploads in those runs |
| Or the SMS appears late while another backup starts | True |
| Six hours or more before one that was backed up or restored ahead of it | True |
| **"Without a restore this concerns only …"** | **Not quite: B-7** |
| Today's code loses in the same situations, and more often; 506 against 90,606 | True of the planner's orders; mine show the same picture (333 against 30,936) |
| What he can do | True, with O-E1 |
| After the next change only cases beside a restore are left | True in my orders: 0 losses of 500,000 without a restore |

## 5. The brief 10.6

**What it removes and leaves is right.** 1,000,000 orders in which backups wait for one another: without a restore 0 / 0; beside a restore 35 / 11 of 250,000 without a limit and 231 / 19 of 250,000 with one. "It does not remove D entirely" is right: D remains in the form "one after the other".

**The mechanism is sound.** All workers run in one process; the lock comes before the first reading; `handleAuthError` stays inside it; no name or policy changes.

**One trap the brief does not name (O-E2),** and one side effect (O-E3).

## 6. Consistency

2.5, 2.6, SC-10, SC-11, 10.3, 10.4, 10.5 and 10.6 agree with each other and with the unchanged edits, tests and tools, except for B-7. Counts are as in A3. A4's section still uses the numbers 1 to 4; the table in A5 translates them, and the introduction of A4 says that A5 corrects it.

## 7. Observations

- **O-E1. The advice before a restore could say one thing more: run a backup first.** Switching auto backup off and letting a running one finish does not back up SMS that wait. If the restore then brings SMS that are six hours or more newer, those that wait are passed (ruling 91). Another app can also still start a backup while auto backup is off.
- **O-E2. 10.6: existing tests would hang on such a lock.** Five places run a second backup *inside* the first, on the same thread, from the provider hook: `LateVisibleSmsOverlapAndGuardsTest.kt:107` and `:123`, `SmsProviderFaultsTest.kt:258` (U-082), and two of this story's tests (`otherBackupsUploadAndPrune_…`, `twoBackupsChooseAtOnce_…`). The inner run would wait for a lock that the outer one holds. The next story has to rewrite them on purpose; the brief should name them.
- **O-E3. 10.6: a waiting run that Android stops counts as a start.** After about four such starts the first real mail error ends one-time work without a retry (U-081's accepted limitation), and WorkManager also delays stopped work longer each time. Waiting makes that more likely.
- **O-E4. 10.6: one order in 1,000,000 lost a late SMS with backups one after the other and no restore still at work.** The first backup took longer on the new code, so the next one began later. The plan reports two such orders (S25). It concerns the next story only.
- **O-E5. "A second backup alone does no harm without a limit"** is right if nothing ends early (T2 shows the other side). The bold sentence says so; the short one in A5's introduction could.
- **O-E6. All statements about frequency rest on generated orders.** The plan and the story say so.

## 8. Not checked

Nothing ran on Robolectric, on a device or with Gradle. The upload loop, restore loop and preference storage are my stand-ins; upload times are assumed. The planner's 2,280,000 orders and his predicates were not repeated. X1, X2 and M-4 were run in the re-check of A4 on the same code; M-6 and the row "one after the other" were not run singly. Orders with a Reset were not run. Whether a phone gives two SMS the same date was not checked. The figures for the rejected cure were not repeated.

---

*The re-checks of Amendments A4 to A1 and the report on iteration 1 follow unchanged.*


# Plan Review: U-084 — Re-Check of Amendment A4

## Verdict of the fourth re-check

**FAIL, one blocker, in the wording only.** The code stays as it is; all 35 embedded blocks (edits, test file, tools) are byte-equal to A3.

- **The stop count is right** and matches the code.
- **The statement is not complete.** The four kinds name one event that can fall between this run's first uploads: the upload stops. There is a second one: **another backup chooses its SMS at that moment.** It causes losses with no stop at all: one with a limit that is outside the four kinds, and kind 3 without a limit.
- So the sentence "If the upload does not stop, then without a limit and without a Reset nothing is lost that today's code keeps" is not true as it stands.
- One added clause in three places closes the gap. All 94 uncovered losses I found have exactly that cause.

## A correction to my earlier reports

My 790,000 orders without a limit in the re-check of A3 counted a stop **after k new SMS**. Uploads that today's code repeats cost nothing there. So "(a) holds" was true of that mode only. Counted as the code does, it does not hold when the upload stops; the depth check was right.

## Blocker

### B-6. Another backup that chooses between this run's first uploads

**Why it belongs to the same count.** A4 argues, correctly, that a repeated upload is a full append. While today's run repeats an old SMS, the new run has already uploaded a newer one, and the stored watermark is higher. Whatever *looks* at the watermark then sees a different date. A stop is one such event (the next backup looks). Another backup that chooses its SMS at that moment is the other.

**Fixed cases,** real classes, watermark D, restored + 7 h and + 6.5 h at the window query, **no stop**, another backup right after this run's first upload:

| Case | Today | A4 | Kind in the plan |
|---|---|---|---|
| **X1.** Limit 1; + 2 h and + 9 h wait | uploads the old SMS; the other backup takes + 2 h; then + 9 h. Loses nothing | uploads + 9 h; the other backup no longer finds + 2 h. **Loses + 2 h** | **none** |
| X1 without the other backup | loses + 2 h | loses + 2 h | - |
| **X2. No limit;** + 12 h waits, + 5 h becomes visible after the query | uploads the old SMS; the other backup takes + 5 h and + 12 h. Loses nothing | uploads + 12 h first. **Loses + 5 h** | 3, but its text asks for a stop |
| X2 without the other backup | loses + 5 h | loses + 5 h | - |
| Control: no limit, + 2 h and + 9 h wait, nothing arrives | loses nothing | loses nothing | - |

**In my orders without a stop and without a write inside the first reading:** 70 waiting SMS lost with a limit, outside every kind, and 24 late ones without a limit, of 1,020,000 orders. In **all 94** another backup chose after the first upload, and in all 94 this run's own upload stood six hours or more above the lost SMS. The other backup need not be the operation that raised the watermark.

**Where:** 2.5, the conditions of kinds 2, 3 and 4, and "where none of them is present no SMS is lost"; the first row of A4's table for ruling 150 (a), "The upload does not stop"; SC-10 and SC-11; 10.4; the verdict; the story's note on rulings 145 to 155, items (2) and (3) and the sentence quoted above.

**Fix (words only):**

> (2) With a limit: while the new code has already uploaded an SMS six hours or more above one that waits, and today's code is still uploading old SMS again, **the upload ends or another backup chooses its SMS**. One SMS more is lost, or another one.
>
> (3) An SMS becomes visible after the backup has asked, dated six hours or more below a newer one that this backup or the next one uploads. With a limit; or without one if the upload also stops **or another backup chooses its SMS after this one has begun to upload**.
>
> (4) stays: without a limit the upload has to end, because every waiting SMS has been chosen.
>
> Without a limit and without a Reset, nothing is lost that today's code keeps **if the upload does not stop and no SMS becomes visible after the backup has asked**.

The planner's zero of 139,967 orders is not disputed: his points lie after the first *new* SMS, as mine did before. The one event is then placed later on today's text.

**What it means for rulings 151 and 155.** The mechanism, the raise within milliseconds and the six hours between two SMS are as accepted. The moment for the second event is seconds, not milliseconds: the time of one upload. Without a limit only kind 3 grows, and that kind is already put to the owner.

## 1. How a stop is counted

I read `backupCursors` and `appendBatchAndUpdateWatermark` at HEAD. **The plan's description is right:**

| Question | Code |
|---|---|
| One append per row? | Yes. Each pass takes one row, converts it, opens the folder, makes one `appendMessages` call and stores the watermark. Look-back rows come from the same cursor and are treated alike |
| Is a repeated upload a full append? | Yes. Nothing in the loop knows that a row was uploaded before |
| Connection lost | `appendMessages` throws, and nothing is stored for that row. If the server had already taken it, it is uploaded again (AC-10) |
| Job stopped or replaced | Append and store do not suspend, so the row in flight is finished **and stored**. The run ends at the next `setProgress` or `ensureActive()` |
| Process dies | Anywhere; at worst one duplicate |
| Rows the converter rejects | No append; they are recorded and cost almost no time |

## 2. The kinds, with the realistic timing

Same generator as before. New: the stop counts uploads of any kind, and so do the events between uploads and the steps of a second backup. The old mode runs beside it.

| Without a Reset | Orders | More / another | Falls under |
|---|---|---|---|
| No limit, no stop | 480,000 | 24 / 0 | kind 3, but without a stop: **B-6** |
| No limit, stop after k uploads of any kind | 480,000 | 2,248 / 576 | 4; 3 with a stop |
| Limit, no stop | 540,000 | 2,416 / 142 | 1; 3; **65 orders outside: B-6** |
| Limit, stop after k uploads of any kind | 480,000 | 2,228 / 171 | 1, 2, 3 |
| Old mode, no limit | 90,000 | 0 / 0 | - |
| Old mode, limit | 90,000 | 0 / 15 | 2 (O-D1) |

A4 is better than today in 275,629 of the 1,980,000 orders with the realistic timing. It never exceeded a limit and never uploaded a restored SMS.

- **Kind 1** by a restore or by another backup alone: confirmed. **Kind 2**, "one more, or another": confirmed. **Kind 4**, both, only with a stop: confirmed. **Kind 3**, "this or the next backup": confirmed; its condition is B-6.
- **In every loss of kinds 2 and 4 in the realistic mode** the run's own upload was the cause, as the plan says of all but one.
- **Fixed rows:** M-4 loses + 1.8 h on A4 and nothing today; the depth check's example for kind 2 loses nothing on either, and A4 uploads + 7.7 h first; B-5 as in the re-check of A3. **All as in the plan's table.**

## 3. When two backups can overlap

Checked in `WorkManagerScheduler.kt`, `App.java`, `BackupTriggerWorker.kt`, the receivers and WorkManager's sources (2.12.0; the app uses 2.9.1).

**Right:** five separate unique names; `REPLACE` for every one-time request and `UPDATE` for the periodic ones; no lock, mutex or limited executor in the app. With auto backup on and the owner doing nothing, `INCOMING` and `REGULAR` can run together, and either with `BROADCAST_INTENT` if another app sends it. `MANUAL` and `SKIP` need the owner. What A4 says of U-076, U-077, U-081 and U-083 agrees with their plans.

**Not quite right: "Two scheduled ones cannot: they share a name."** The exception given for triggered ones applies to scheduled ones too:

- When WorkManager stops a run (network lost, time limit, a settings change), it takes the work off its list at once and does not wait for the worker's thread. The same work can start again while the old run is still inside a blocking call. U-081's plan says the same of the restart ("goes back to `ENQUEUED` and starts again").
- The old run then still stores the upload in flight. That is one write by "another backup", and it needs no action by the owner.

It changes no kind. See O-D2.

## 4. Consistency

| Point | Result |
|---|---|
| Embedded files | 32 edits, F-1, T-1, T-2 equal to A3. Counts agree: 20 tests, 18 injections, 8 re-runs, 31 runs, 26 entries |
| 2.3 | The reason for the reading order is corrected and right. "The price of the order" is right |
| 2.6, SC-11 | The cure that was not taken: its description is consistent; its figures were not repeated (ruling 153) |
| 10.3 | True as worded: it speaks of an SMS that waits "for a place … or because the upload stops", and of the watermark put six hours above it "by a restore, another backup or that run itself". X1 is covered. AC-9 and AC-11 are named correctly |
| 10.4 (d) | Three kinds beside a Reset, and the later backup: complete against my earlier findings |
| Section 10, items 12 to 14 | Item 14 is right: the seeding branch asks only for the missing marker (`Fetcher:90`) |
| 10.5 | A brief, marked as reasoning. It contradicts nothing here |

## 5. Observations

- **O-D1.** The table's condition for kinds 2 and 4 says that the new run "has uploaded an SMS six hours or more above one that waits". In the old mode 15 orders lost it through a *later* raise instead. The code's timing gave none in my orders, one in the planner's. "Or a later raise does it" would cover both.
- **O-D2.** Better wording for the overlap: "Two scheduled or two triggered backups cannot run side by side, except that a run which was stopped or replaced may still be inside a blocking call when the next one starts; it can then store the upload in flight."
- **O-D3.** "So kinds 1, 3 and 4 can occur without the owner doing anything": **kind 2 can as well** (19 of 90,000 orders with second backups only and a limit).
- **O-D4.** A "stopped job" is more ordinary than a lost connection. When the content trigger fires while an `INCOMING` backup is uploading, `REPLACE` stops that backup. The owner should not picture a stop as a failure only.
- **O-D5.** U-084's note for the owner might say plainly that the two kinds without a limit need two SMS that are not backed up yet and lie six hours or more apart, plus a second operation in the milliseconds of the choice. The plan has this; the story's note has it only in part.
- **O-D6.** Counts of orders say nothing about how often a case occurs on a phone. The plan says so; the story's note should keep that sentence next to its numbers.

## 6. Not checked

Nothing ran on Robolectric, on a device or with Gradle. The upload loop, restore loop and preference storage are my stand-ins; the timing of real uploads was not measured. WorkManager was read at 2.12.0, not at 2.9.1. The planner's 870,000 orders, the outcome predicate and the figures of the cure in 2.6 were not repeated. Orders with a Reset were not run on A3 or A4. A second backup that itself stops halfway was modelled only by cutting its steps after five uploads.

---

*The re-checks of Amendments A3, A2 and A1 and the report on iteration 1 follow unchanged.*


# Plan Review: U-084 — Re-Check of Amendment A3

## Verdict of the third re-check

**FAIL, one blocker, in the wording only.** The code, tests, tools and counts are right, and no change to them is needed.

- **(a) holds.** Without a per-run limit and without a Reset, 790,000 of my orders show no SMS lost that today's code keeps: none more, none another.
- **(c) holds.** The seeding run is cured, with and without a limit.
- **(b) holds in substance:** every loss I found falls under one of the three kinds. But the plan and the story word **kind 1** as something only a *restore* can cause, and the plan's table words **kind 3** as something that happens beside a restore. **Both also happen with two overlapping backups and no restore at all.** By the terms of this re-check, a kind
  worded too narrowly is a blocker.

## Blocker

### B-5. Kinds 1 and 3 are worded too narrowly: a second backup alone is enough

**Kind 1, fixed case.** Per-run limit 1, watermark D, no restore, no Reset, no later raise. Another backup has chosen + 7 h. Then an SMS dated + 5 h becomes visible, and + 12 h is waiting too.

| The other backup stores its upload | Today | A3 |
|---|---|---|
| inside this run's first reading (between watermark and record) | loses nothing | **loses + 5 h** |
| during the window query | loses + 5 h | loses + 5 h |
| the same two cases without a limit | loses + 5 h | loses nothing |

The mechanism is the plan's kind 1: today's run finds the record already pruned, spends its place on an old SMS and stays behind. The new run waits for the lock and uploads + 12 h first.

**In my orders with a limit** (loss of an SMS that today's code keeps; only the other operation writes inside the reading):

| Orders, 30,000 each | Kind 1 through a second backup | Kind 1 through a restore |
|---|---|---|
| Two backups, second whole or upload by upload, **no restore** | 10 and 9 | - |
| The same, upload by upload, with arriving SMS, **no restore** | 195 (255 more together with kind 3) | - |
| Restore and second backup | 92 and 113 | 761 and 1,140 |

**Kind 3 without a restore:** 419 orders in 150,000 with one or two second backups, arriving SMS and a limit. Today's run lost its place to an old SMS that the *second backup* had pruned from the record. Also, "a newer SMS … which the new run uploads" is not always so: in 44 of 860 cases the newer SMS was uploaded by the *next* backup, which reached it one backup sooner than today.

**Where:** the table of 2.5 (kinds 1 and 3), "What must come together" and "In plain words"; SC-10; 10.4 and the story's note on rulings 145, 146, 150 and 151, item (1). Item (3) of the story's note is worded generally and is right.

**Fix (words only):**

> (1) **A restore or another backup** writes to the record within the microseconds in which today's backup reads the watermark and the record at its start.
>
> (3) An SMS becomes visible after the backup has asked, dated six hours or more below a newer SMS that is already on the phone and that this backup, or the next one, uploads sooner than today's code would. It happens beside a restore or beside another backup.

**What this means for ruling 151.** The mechanism, the need for a per-run limit and the size of the window are as accepted. Only the list of operations grows. Two backups can overlap without the owner doing anything (`INCOMING` and `REGULAR`; BUG-032, item 2), a restore cannot. The owner should hear that when asked.

## 1. Point (a): no limit, no Reset

Generator, widened again: 0 to 3 SMS already uploaded inside the six hours, 1 to 4 new and 0 to 2 late ones waiting, some that the converter rejects, equal dates in a quarter of the trials; restore steps, whole and stepwise second backups, Skip and arrivals with any date at nine points of the run; writes inside today's first reading after the watermark *or* after the marker; uploads that
stop after 0 to 5 new SMS; seeding runs with steps around the seed query and the window query; failing seed, window and forward queries. Real `Fetcher`, `Prefs`, `Builder`, `Window` and cursors; stand-ins for the rest.

| Situation (25 modes, 790,000 orders without a limit) | Orders that contained it |
|---|---|
| A restore writes inside the first reading | 138,101 |
| Another backup acts inside it | 135,633 |
| The upload stops | 320,000 |
| An SMS arrives after the first query was answered | 256,670 |
| Seeding run | 210,000 |
| Second backup | 567,119 |
| Skip | 60,000 |
| A query fails | 45,044 |

**Result: 0 lose more, 0 lose another.** A2 had 346. No restored SMS was uploaded, and no run uploaded an SMS twice.

My first pass showed about 50 such orders in two seeding modes. They came from my generator: it counted seeded old SMS as new uploads, and its points shifted when another backup had written the marker first. With both corrected they are gone.

## 2. Point (b): the classification with a limit

32 modes, 1,080,000 orders with a limit and without a Reset. **No loss outside the three kinds.** In modes that contain one situation only, only its kind appeared:

| Situation | Orders | New losses |
|---|---|---|
| Restore alone, no arrivals, no stop, nothing inside the reading | 30,000 | 0 |
| Seeding run, also with a second backup and with a stop | 120,000 | **0** (A2: 1,349) |
| A query fails | 60,000 | 0 (see O-C2) |
| Kind 2: the upload stops, beside a restore | 120,000 | 22, **all another SMS, none one more**; a late SMS was waiting in every one |
| Kind 2 beside second backups only | 150,000 | 0 |
| Kind 3: arrivals with any date, beside a restore | 180,000 | 375 |
| Kind 3 beside second backups only | 150,000 | 419 |
| Kind 1 | 5 modes | table in B-5 |

- **Kind 2 is worded correctly.** It appears only when the phone holds several uploaded SMS inside the six hours, as the plan's explanation needs.
- **Kind 3 needs a limit:** confirmed; without one there is none.
- **The predicate** restates the outcome, as the message says. I did not treat it as evidence.

**Fixed cases on A3:** P1 + 2 h; P2 + 2 h; P3 nothing; B-3 without a limit and with limit 2: + 1 h, as today; (a) and (b) nothing; (c) + 5 h; B-4 with a later raise: start + 6 h, A3 + 5 h and + 6 h. **All equal the plan's table.** B-3 beside a second backup and O-B1 were covered by the generator, not run singly.

## 3. Point (c): the seeding cure

No new loss in 120,000 seeding orders with a limit and none in 210,000 without. The limit was never exceeded.

**The order of the two readings.** I built the text with the stored record read *after* the look and let a restore write between them in 19,975 of 60,000 runs, limits 1 to 6. **No run exceeded its limit.** By reading, it cannot: the final comparison knows everything the stored record holds, so the late rows left plus `first` never exceed the limit. What can exceed is only `remaining`. The chosen order is harmless and worth keeping; the reason given for it is not right (O-C1).

**Ordinary runs:** 20,000 random runs without an overlap upload the same SMS in the same order on the start text, A2 and A3.

## 4. The new upload order

- **Watermark after a partial upload.** The SMS above the raise go first, so the stored watermark can jump past older SMS that still wait. If the run then stops, those are found only within six hours below it. Today's code does exactly the same; 10.3 and 10.4 say so ("or that run itself").
- **Per-run limit:** `first` never exceeds the places in the chosen order; never exceeded in any order.
- **Duplicates:** one run uploads an SMS at most once. Two overlapping runs that have both chosen it upload it once each, as today.
- **No raise:** the ordinary loop runs unchanged. The comparison above shows it, and U-070's tests assert the order of uploads.
- **All rows chosen beside a raise:** the plain cursor is no longer returned, so the new order is kept (E-32).

## 5. Edits, tests, tools

| Point | Result |
|---|---|
| Edits, from the start tree with U-083 | End blobs `a48a5138…`, `4c62b6bc…`, `de3c63c8…`, tool `9d020c90…`, script `fa77a8f6…`, the others as before; old texts once each; repeats, wrong order and wrong folder refused |
| Compile | API 36 and 37 with `-Werror`; F-1 with Kotlin 2.3.21 and 2.4.21 against stand-ins; all 24 Java injections |
| Failing sets | Start: 15 of my 19 scenarios fail and the four guards pass; A3: all pass; the log test by reading. That agrees with 16, 1 and 0. On A2 exactly the three named tests fail |
| Injections | My sets equal the plan's for all 16 that change Java, M-G2 and M-G15 to M-G18 among them. M-G5 and M-G6 by reading |
| `raiseDuringWindowQuery_…` | Expects + 4 h, then + 1 h instead of + 1 h, then + 4 h: the same two SMS in the new order, still exact and in order. **Not a weakening;** it now also catches M-G18 |
| The script, all 26 ids with a stand-in build | `matches`; 26 applied, 26 restored, 26 files. Killed run, `resume`, lost work folder, `restore`, second `restore`: as written; blobs unchanged |

**Breakage.** 31 runs (4 + 9 and 9 + 8 + 1), 26 entries, `T0 + 20`, `C0 + 20` and 26 files agree everywhere. The line numbers of section 10 I checked are right at the new end text. Item 13 is right: the comment in `LateVisibleSmsCursor.java` no longer fits. Item 12 is a design for a later story and contradicts nothing here. 10.3 fits AC-6 ("uploaded as it is today").

## 6. Observations

- **O-C1.** The sentence "read after it a run could have exceeded its limit" should say "could have counted more places than it has"; see section 3.
- **O-C2.** With a failing seed query, one order in 40,000 of an earlier pass left an SMS without a backup that today's code uploads. It had the date of the last uploaded one, and the next backup's seeding declared it backed up. By 2.5's definition that is not a loss.
- **O-C3.** 2.5 says that steps lie "inside today's first reading" and tried only the restore there. When the table is reworded, add the second backup to the list of orders, or say that the counts for kind 1 cover restores only.
- **O-C4.** In my orders A3 is better than today far more often than worse: 138,104 orders against 6,037, of 1,080,000 with a limit, although many modes were built to provoke kind 1.
- **O-C5.** SC-10 still asks for a ruling; ruling 151 exists and waits for this re-check and the owner.

## 7. Not checked

Nothing ran on Robolectric, on a device or with Gradle. The upload, restore and preference storage are my stand-ins; the two changed worker functions were read, not compiled. The failing sets of the eight re-runs were not derived beyond U-070's records; M-L8a stays shown only by comparison. The planner's 520,000 orders and the predicate's counts were not repeated. Point (d) was checked only
with the fixed case B-4 and by reading: 2.5, SC-9, 10.4 and the story's note name all three kinds. I did not run the generator with a Reset on A3. The variant offered in SC-10 was not measured on A3.

---

*The re-checks of Amendments A2 and A1 and the report on iteration 1 follow unchanged.*


# Plan Review: U-084 — Re-Check of Amendment A2

## Verdict of the second re-check

**FAIL, three blockers.** They all concern one claim: that A2 loses no SMS today's code keeps, unless a Reset is involved, and that with a Reset it loses only two kinds.

- **Inside the planner's own scope I confirm the bound.** With events aligned, 420,000 of my orders show no loss of an SMS that was visible when the run asked for it.
- **Outside that scope it does not hold.** The planner's generator could not place a restore inside the run's first reading, had no upgrade run and no interrupted upload. Each gives an order without a Reset in which A2 loses more SMS, or another one.
- **The first blocker cannot be coded away under the present rules** (reasoning in B-2). So this needs a ruling on an exact statement, not a third amendment of the code. I recommend keeping A2's code.

Edits, blobs, mechanism, lock, tests, tools and counts are right.

## Blockers

### B-2. One restore, no Reset: A2 can lose an SMS that today's code, iteration 1 and A1 all keep

Limit 1, watermark D, waiting SMS at + 2 h and + 9 h. One restore inserts + 7 h and + 6.5 h. **No later raise, no interruption.**

| When the restore lands | Start | A1 | A2 |
|---|---|---|---|
| **P1.** Inside the run's first reading (between watermark and record) | loses nothing | loses nothing | **loses + 2 h** |
| P2. During the window query | loses + 2 h | loses nothing | loses + 2 h |
| **P3.** During the seed query of the first backup after an upgrade | loses nothing | loses nothing | **loses + 2 h** |

**Why.** A2 gives the place first to the SMS above the raise (+ 9 h). Its upload moves the watermark to + 9 h, and + 2 h is then more than six hours below it: the run's *own* upload puts the older SMS out of reach. In P1 and P3 today's run does not get that far. The pruned
record makes the old SMS at D look late, it takes the only place, and + 2 h and + 9 h follow in the next two backups.

**How often in my orders** (a loss of an SMS that was visible when the run asked for it):

| Orders | Trials | New loss | A2 better |
|---|---|---|---|
| Restore; in half of the trials its first steps land inside the first reading | 60,000 | 521 | 12,868 |
| The same with a second backup | 60,000 | 648 | 10,405 |
| Restore beside the first backup after an upgrade (rows the seeding counts as backed up are left out) | 60,000 | 1,349 | 17,710 |

All need a per-run limit. In the first two rows most losses have a second cause: a restored SMS at or below D arrives just before the window query. A2 counts the late rows with what it knew *before* that query, so the restored row takes a place.
A1 loses the SMS there too. When the restore lands inside the first reading, today's code reads the record after it and does not count that row.

**Why no rule within the limit can meet the bound.** With A2's lock, P1 and P2 are the same order for the run. In P2 it must take + 9 h: today's code does, and if the restore later raises the watermark past it, not taking it is a new loss. In P1 it must not take + 9 h
before + 2 h. One place cannot do both.

I also tried the small change of counting the late rows after the window query. It removes the second cause but adds losses of the first kind inside the planner's scope (96 of 40,000 restore orders). I do not recommend it.

**What is wrong in the plan:** 2.1 rows 7, 8 and 17; 2.3 ("The added ones do no harm", and the conclusion drawn from "No SMS waits that did not wait before"); 2.5 ("Against today: nothing new … except beside a Reset"); SC-8 ("Gone; no ruling is asked"); 10.3 ("No sentence on a further loss is needed");
10.4 ("Nothing that is not possible today, except beside a Reset"); the story's note on ruling 146.

### B-3. An upload that stops halfway: A2 loses another SMS, also without a per-run limit

Waiting + 1 h and + 4 h; a restore raises the watermark to + 3 h during the window query; the upload stops after one message (connection lost, process ended); a later raise to + 10.5 h.

| Limit | Start | A2 |
|---|---|---|
| none (the default) | uploads + 4 h, loses + 1 h | uploads + 1 h, **loses + 4 h** |
| 2 | the same | the same |

**Why.** Today's forward query begins above the raise. A2 selects both SMS and uploads in date order, so the older one goes first. With events aligned, 98 of 60,000 orders with one restore and 34 of 60,000 with a second backup show it, 74 of these 132 without a limit. In every one the number of lost SMS is the same: it is another SMS, not one more.
Without an overlap during the run both texts behave alike (control case).

**The plan does not mention interrupted uploads** in the list of its orders. A sentence is enough. If the orchestrator wants it cured, the rows above the raise would have to be uploaded first, with and without a limit; I would not do that for an exchange of one SMS for another.

### B-4. Beside a Reset there is a further kind of loss that the story does not state

The plan's (d) in 10.4 and the story name two kinds: an SMS that becomes visible at that moment, and one already out of reach. I found a third: **an SMS that was visible, waiting and within reach, but had to wait for a place of the limit one backup longer than today.**

Fixed case: limit 1, waiting + 5 h and + 6 h; during the window query a Reset, then a restored SMS at D - 4 h.

| Text | Running backup | Next backups |
|---|---|---|
| start | the old SMS at D | + 5 h, then + 6 h |
| A2 | **nothing** | the old SMS at D, then + 5 h, then + 6 h |

A2 is one backup behind. If the restore raises the watermark by six hours or more past + 5 h after the next backup, + 5 h is lost and today's code would have kept it. In 60,000 orders with a restore and a Reset, 133 had a new loss: 16 were out of reach when the forward query began, **117 were not.** All 117 need a limit.
Section 2.5 says that no exact predicate is known; the sentence for QA must not then list the kinds as if they were all.

**Fix for (d):** add "With a per-run limit, an SMS that is waiting can also be backed up one backup later than today, and is lost if a restore raises the watermark by six hours or more past it before then."

### Wording that would close B-2 and B-3

> With these exceptions, no SMS is lost that today's code keeps. All need a restore that raises the watermark while a backup is choosing its SMS. (1) With a per-run limit, when the restore lands inside the run's first reading, or during the seeding of the first backup after an upgrade: today's run then spends its places on SMS it has already
> uploaded. The new one uploads newer SMS first, and an older one that is waiting can fall more than six hours behind them. A restored SMS at or below the run's watermark that arrives just before the window query can also take a place. (2) When the upload stops halfway, with or without a limit: the new run has uploaded the oldest SMS first, today's the ones above the raise. If a restore then
> raises the watermark by six hours or more past the rest, another SMS is lost than today, not one more.

The orchestrator then rules on this statement, as with ruling 149. In my orders A2 is better than today far more often than worse, in every mode.

## 1. The bound, in the planner's scope

Generator: 1 to 4 new and 0 to 2 late SMS waiting, some rejected by the converter; no limit, 1, 2 or 3; dates on three grids, a quarter of the trials with equal dates; restore steps (entry, insert, raise) spread over nine points, up to two backups after the run; second backup whole or upload by upload; two
restores; Skip; arriving SMS. Real `Fetcher`, `Prefs`, `Builder`, `Window` and cursors; my stand-ins for the rest.

**First pass: 800,000 orders, eight modes.** What they contained:

| Kind | Orders |
|---|---|
| Limit set, more SMS waiting than places | 273,584 |
| A raise below six hours before the forward query | 127,474 |
| A raise of six hours or more before it | 287,817 |
| Raises both before it and after the run | 60,421 |
| Second backup uploads before it | 412,125 |
| Skip before it | 100,142 |
| SMS arrives before it | 500,166 |

No restored SMS was uploaded by A2, no limit was exceeded, no SMS was uploaded twice by one run.

**Second pass: 420,000 orders (seven modes of 60,000) with aligned events.** In the first pass some losses were an artefact: "after the first upload" is an earlier moment on the start text, which first uploads an old SMS again. Aligned to the first *new* upload, they are gone.

| Beside the backup | A2 better | New loss, SMS visible when the run asked | New loss, SMS arrived after its query |
|---|---|---|---|
| Restore, arrivals | 12,619 | **0** | 136 |
| Restore, second backup, arrivals | 12,679 | **0** | 139 |
| Restore, two backups, arrivals | 12,453 | **0** | 104 |
| Two backups, arrivals | 3,270 | **0** | 115 |
| Restore, stepwise backup, arrivals | 11,251 | **0** | 206 |
| Two restores, second backup, arrivals | 19,380 | **0** | 66 |
| Restore, Skip, arrivals | 3,007 | **0** | 5 |

**The last column is not a blocker in my judgement.** An SMS arrives after the run has asked, dated six hours or more below an SMS already on the phone. A2 loses it because it has uploaded the newer SMS that today's run left behind. That is outside the look-back's six hours, any repair of the
wasted places has this effect, and the plan limits its own count to arrivals of up to about five hours. See O-B1.

**Fixed cases:** my F1, F2, F3, F5 and F7, the depth check's (a), (b) and (c), and S-1, run singly on the start text and on A2, give exactly the outcomes of the table in 2.5. S-1 on A1 and the row 16 case were run in the re-check of A1.

## 2. The mechanism

- **Lifetime.** `try`-with-resources closes the selection on every path: first run (closed before the query), look-back, exceptions in the seed, window and forward query, failed window query. The list held 0 entries after each, and after every batch of up to 100,000 orders. I could not make it leak.
- **A fetch that throws before its first reading** registers nothing: the set is added to the list only after the three values have been read.
- **All five adding methods** go through `tellSelectionsAndPrune` inside the lock, and it is the only place that prunes. The tool's check reports a second one.
- **Two runs at once:** each hears, and closing one leaves the other (test, and M-G14).
- **Under the lock:** preference reads, commits, set copies and additions. No query, network call or suspension point; no second lock.
- **2.2, statement by statement:** right. The first reading and the three looks take the lock. The raised watermark is one atomic read without it, taken before the look, so a raise that is seen always comes with its entry.

## 3. Edits, tests, injections, tools

| Point | Result |
|---|---|
| Edits | All end blobs as stated (`4c62b6bc…`, `fea183e8…`, `264c535e…`, tool `2b439e93…`, script `fa77a8f6…`, the other five unchanged); old texts once each; repeats, wrong order and wrong folder refused |
| Compile | Fixed text on API 36 and 37 with `-Werror`; F-1 with Kotlin 2.3.21 and 2.4.21 against stand-ins; all 22 Java injections on API 36 |
| Failing sets | Start: 15 of my 17 scenarios fail and both guards pass; end: all pass; the log test by reading. That agrees with 16, 1 and 0 |
| M-G1 to M-G4, M-G7 to M-G16 | Derived with my own simulation: **all 14 equal the plan's sets.** M-G5 and M-G6 by reading |
| Each new behaviour red first | Yes. The guards fail under M-G11 and M-G16, among others |
| Waits | `startAndWait` fails when it gives up; the new tests use no second thread |
| The script, all 24 ids with a stand-in build | `matches`, 24 applied, 24 restored, 24 files. Killed run refused the next id; `resume` stopped, also with the work folder lost; after `cat-file` it reported 25 and 24, and `restore` closed the entry: 25 and 25, the file's blob as before |
| Re-runs | M-L17 (2 cases) and M-L25 (1 case) read their sets from U-070's records. M-L25's re-anchored edit has the same effect as U-070's: the restore does not prune |

**Counts:** 29 runs (4 + 9 and 7 + 8 + 1), 24 entries, `T0 + 18`, `C0 + 18`, 24 evidence files: consistent. Section 10's line numbers are right at the new end text; `:163` is the line above `chooseBesideARaise`.

## 4. Observations

- **O-B1.** 10.4 should say that an SMS arriving after the run's query, dated six hours or more below one already on the phone, can be lost where today's slower run would still have found it.
- **O-B2.** The comment above `chooseBesideARaise` ends "so that no SMS waits now that did not then". That is true, but it reads as if nothing could be lost. If the `Fetcher` changes for another reason, add the exception of B-2; alone it is not worth new blobs.
- **O-B3.** SC-4 and SC-9 still say "please confirm"; rulings 139 and 149 exist.
- **O-B4.** B-2's first case needs a restore within the microseconds of the first reading. The upgrade case needs one during a query of the first backup after the update to a build with U-070; if the owner's phone has already made that backup, it cannot occur there.
- **O-B5.** My re-check of A1 asked for a corrected statement and advised against changing the code. A2 is nevertheless the better text: in the same orders it uploads no restored SMS and removes the losses of B-1.
- **O-B6.** An enumeration shows only what its generator can produce. The sentences for the story should name the scope ("in the orders tried") rather than say "nothing".

## 5. Not checked

Nothing ran on Robolectric, on a device or with Gradle. The upload loop, converter, resolver, preference storage and restore loop are my stand-ins. The two changed worker functions were read, not compiled. The failing sets of the eight re-runs were not derived beyond their recorded sets; M-L8a stays shown only
by comparison. The planner's 680,180 orders, its predicate and the figures for the variants in 2.6 were not repeated.

---

*The re-check of Amendment A1 and the report on iteration 1 follow unchanged.*


# Plan Review: U-084 — Re-Check of Amendment A1

## Verdict of the re-check

**FAIL, one blocker, in the text only.** Edits, tests, tools and injections are right, and A1 cures the loss it set out to cure. But SC-8 is not stated exactly. The fixed text also loses SMS that the start text keeps in
situations that do not meet the five conditions of section 2.5. The most ordinary one needs **one** restored SMS during the window query, not a first raise of six hours together with older restored SMS.

Ruling 145 was given on the narrower statement, so it has to be put to the orchestrator again. I do not recommend changing the code.

## Correction of my first report

My first report (below) said that the fixed text never lost an SMS the start text kept, in 40,000 random overlaps. **That conclusion was wrong for iteration 1.** My generator always ran a restore to its end inside one query, so it
could not produce the later raise that such a loss needs. The depth check found it. The statements in "Verdict", 2.4 and O-1 below that nothing is lost are withdrawn.

## Blocker

### B-1. SC-8's conditions are too narrow: there are new losses the plan does not state

**Where:** 2.5 ("a displaced SMS": "All of these must hold", and "all of the kind above" in the table), SC-8, R9, the sentences in 10.3 and 10.4, and the story's note on ruling 145.

**Fixed cases,** run with the real classes; watermark D, limit as given, "during" = at the start of the window query:

| Case | Start text | A1 | Condition not met |
|------|-----------|----|-------------------|
| **F2.** Limit 1. New SMS + 1 h and + 9 h wait. During: one restored SMS + 8 h. Later: restored + 16 h | uploads + 9 h, loses + 1 h | uploads + 1 h, **loses + 9 h** | (3): the place is taken by a **genuine** SMS |
| **F3.** The same with + 1 h, + 2 h, + 9 h and limit 2 | loses + 1 h and + 2 h | **loses + 9 h** | (3) |
| **F7.** Limit 1. New SMS + 1 h and + 4 h. During: one restored SMS **+ 3 h**. Later: restored + 10 h | uploads + 4 h, loses + 1 h | uploads + 1 h, **loses + 4 h** | (2) and (3): the first raise is only three hours |
| **F5.** Limit 1. During: two other backups upload + 1 h and + 8 h, then a new SMS + 9 h arrives. Later: restored + 16 h | loses nothing | uploads + 1 h again, **loses + 9 h** | (2) and (3): the first raise is by a backup |
| **F1.** The plan's own SC-8 example | loses nothing | loses + 9 h | none: all five hold |

**Why it happens.** The start text begins its forward query at the raised watermark and jumps over everything below it. The fixed text begins at the run's own watermark. *Any* SMS in between that the record does not hold then takes a place of the
limit, whoever raised the watermark.

**How it compares.** In F2, F3 and F7 the fixed text loses a different SMS, not more of them. Taking the older SMS first is the better behaviour. F1 and F5 lose one more than today.

**Random comparison.** New generator: restore cut into its steps (entry, insert, raise), second backups, Skip and arriving SMS, spread over seven points of the run; limits none, 1 and 2; 60,000 trials per row. "New loss" = a trial in which A1 loses
an SMS the start text keeps.

| Operations beside the backup | A1 better | New loss | SMS arrived after the forward query | Meets all five conditions | **Does not meet them** | of these, more SMS lost in total |
|---|---|---|---|---|---|---|
| Restore | 22,907 | 1,266 | 170 | 86 | **1,010** | 37 |
| Restore, second backup | 17,363 | 780 | 111 | 49 | **620** | 214 |
| Restore, Skip | 3,772 | 74 | 5 | 3 | **66** | 52 |
| Restore, two backups | 14,264 | 362 | 45 | 28 | **289** | 132 |
| Two backups, no restore | 5,320 | 120 | 120 | 0 | 0 | 0 |

- **The generator did produce the SC-8 case,** 166 times.
- **Every one of these losses needs a per-run limit.** Without a limit there was none, and F9 (F7 without a limit) uploads both SMS.
- "Arrived after the forward query" is not a defect of the fix: the run had already asked the provider, and the SMS then falls under the accepted look-back limit.
- The dates are deliberately extreme. The counts are orders of events, not probabilities.
- The plan's count found one kind only. I did not see its generator; a set of SMS without two new ones on both sides of the raise would explain it.

**Fix (text only; edits, blobs, tests and run counts stay).** Replace the five conditions in all the places named by:

> With a per-run limit, the fixed text can lose an SMS the start text keeps when all of these hold: (1) after the run's first reading and before its forward query, the watermark is raised, by a restore (one row is enough, by any amount), a second backup or Skip;
> (2) between the run's own watermark and that raise lie at least as many SMS that the run does not find in the record as the limit has places left: new SMS not yet uploaded, or restored, uploaded or skipped SMS whose entry was pruned again;
> (3) the SMS in question is dated above that raise; (4) before the next backup, a restore raises the watermark by six hours or more past it. If new SMS took the places, today's code usually loses those instead, so it is a different SMS and not one more.

Restored rows can also take a place when they are inserted as late as the start of the forward query; the wording above covers that. Then the orchestrator confirms or changes ruling 145 on this statement, and the story's note is
corrected.

**On the alternative in SC-8** ("rows no later run can reach do not count"): by reading, it cures F2, F3 and F5 but **not F7**, where the older SMS is within six hours of the raise when the run selects. So "0 orders" should not be repeated without a new count.

## What was re-checked

| Point | Result |
|-------|--------|
| **1. Edits** | From the start tree with U-083's edit: 0 mismatches for `start`, `part1`, `fixed`. End blobs `382ec25c…`, `0874f4e2…`, `d7ef1819…`, tool `838e4d38…`, script `fa77a8f6…`, the other five as before; `BackupWorker.kt` `30479589…`. Numstats as in section 3. Part 2 first, repeats and the wrong folder are refused, nothing written |
| Compile | `javac -Werror -Xlint:unchecked` on API 36 and 37: no error, also with each of the 15 Java injections (API 36). F-1 compiles with Kotlin 2.3.21 and 2.4.21 against stand-ins |
| **2. The deterministic case,** limits 1 and 2 | Rows at the window query: start keeps, iteration 1 **loses**, A1 keeps. At the start of the forward query: lost on all three. After it: kept on all three. As S16 and S17 say |
| Random comparison | B-1 |
| **3. The lock** | No provider query, network call or suspension point under it, no second lock. **The added reading does not take the lock, and does not need it:** like the last reading, it is one read of one preference, which is atomic. Only the first reading joins three values and takes the lock |
| **4. The guard** | Passes on the start text and on A1, fails on iteration 1's text and under M-G11 |
| `startAndWait` | It now fails unless the other thread has ended or was seen `BLOCKED` 50 times in a row. A wait that gives up can no longer pass |
| Failing sets | Start 10 of 11, part 1 one, end none. M-G1 to M-G4 and M-G7 to M-G11 derived with my own simulation, all equal to the plan; M-G4 fails the first case of AC-3 only. M-G5, M-G6 and the log test by reading |
| **5. `u084.py` and the script** | All 17 ids with a stand-in build: `matches`, 17 applied, 17 restored, 17 files. Killed run: the next id is refused, `resume` stops. Work folder lost as well: `cat-file`, `resume-ok 18/17`, `restore`, `18/18`, a second `restore` refused. All seven blobs unchanged |
| **6. Counts** | 22 runs: 4 + 6 in session 1, 5 + 6 + 1 in session 2. 17 entries, `T0 + 11`, `C0 + 11`, 17 evidence files: consistent everywhere |
| Section 10 | All line references I checked are right on the end text (`Fetcher` 64, 96, 107, 109, 125, 158, 176, 210, 227, 240; `BW` 266, 267, 368; `RW` 459; `LateVisibleSmsCursor` 43). Eleven items; none contradicts this plan. 10.1 keeps the design and requirement changes out of the tree until after the story's commit, as I6 and AC-10 need |

## Observations

- **O-A1. The plan still asks for a ruling that exists.** The amendment's introduction, SC-8 and the verdict say "ruling needed before the build". Update them together with B-1.
- **O-A2. 10.3 and 10.4 repeat the narrow form of SC-8.** 10.3 would go into REQ-MODERNIZATION-020 ("raises the watermark by six hours or more twice"). It needs the wording of B-1 before it is applied.
- **O-A3. A test for F2 is not needed.** The behaviour (older SMS first) is intended. If the orchestrator wants the case recorded, one sentence in 2.1, row 16, is enough.
- **O-A4. A Reset during a run.** The start text uploads everything after such a Reset, and so also catches a late SMS that arrives between the two queries. The fixed text treats that SMS as it would without a Reset: it can miss it if a newer upload is six hours
  ahead. In 30,000 trials with a Reset only, every new loss was an SMS that arrived during the run. This follows from "Changed on purpose"; one clause in the note for QA would make it complete.
- **O-A5. My earlier O-1 to O-7 are dealt with** as the amendment's table says. O-3 stands in section 10, item 10.

## Not checked

Nothing ran on Robolectric, on a device or with Gradle. The worker loops, the preference storage and the content resolver are my stand-ins. The failing sets of the six re-runs were not derived; I confirmed that they apply, compile and use U-070's
recorded sets. The planner's 490,776 orders were not repeated. The SDK statements in section 10 and the D14 and REQ-020 wordings were not compared with their sources again.

---

*The report on iteration 1 follows unchanged. Where it says that nothing is lost, the correction above applies.*


# Plan Review: U-084 (iteration 1)

## Verdict

**PASS. No blockers, seven observations.** A developer who follows the plan literally gets the result it describes. I found no step that can pass falsely, fail to run as written, or
damage the repository.

- **Loss:** in 40,000 random overlaps, the fixed text never lost an SMS that the start text kept.
- **The one correction worth making before the build is O-1.** "No worse than today" is not true for one kind of overlap: a few *restored* SMS can be uploaded once more where the start
  text would not upload them. Nothing is lost, and the story's "What stays", second point, already accepts it. Only the plan's text and the dated story note need the correction.

## 1. How it was checked

Scratch work ran outside the repository, behind a directory guard. App code came from `git archive HEAD` and `git show HEAD:`. No Gradle, no device, no network. The simulation is my own, not the
planner's. It runs the real `BackupItemsFetcher`, `DataTypePreferences`, `BackupQueryBuilder`, `SmsBackupWindow` and `LateVisibleSmsCursor` with the `MatrixCursor` and `MergeCursor` of an
old platform jar. The content resolver, the preference storage, the upload loop and the restore loop are my stand-ins.

| Check | Result |
|-------|--------|
| Start tree: HEAD, U-081 E-1 to E-8, U-082 by its own tool, **U-083 E-8** | Every start blob as the plan states. `BackupWorker.kt` comes out as `ced4ea53…`, as predicted |
| **This plan's seven old texts in `BackupWorker.kt` after U-083** (the plan left this open) | Each exactly once. U-083 edits none of the other six files |
| `files`, `apply 1`, `apply 2` | All end blobs and numstats as in section 3; `BackupWorker.kt` ends as `30479589…`; CRLF kept |
| Refusals: part 2 first, repeated `files`, `apply 1`, `apply 2`, wrong folder | All refused, nothing written |
| `text` in its three modes | `start` and `fixed` give 0 mismatches on the right tree, `part1` too; on wrong trees 16 (`part1` on the start) and 14 (`start` after part 1), exit 1 |
| `javac --release 17 -Werror -Xlint:unchecked` | Start and fixed text: no error against API 36 and API 37. All 14 Java injections compile against API 36 |
| F-1 with Kotlin 2.3.21 and 2.4.21 | Compiles with both (API 36, real Truth and JUnit, stand-ins for the rest) |
| Scenarios behind nine of the ten tests | 9 of 9 fail on the start text for the stated reason, 9 of 9 pass on the fixed text. The tenth (`logLine_lateSms`) by reading |
| Injections | Section 4 |

## 2. The concurrency design

### 2.1 The lock

- **Object:** one `private static final Object` in `DataTypePreferences`, shared by all instances. No `android:process` in any manifest at HEAD, so backup, restore and the Reset screen share it.
- **What runs under it:** I read every statement in all synchronized regions of the edited text. They hold only preference reads, `commit()`, parsing and set arithmetic. There is no provider query, network
  call or suspension point. The one callback is the platform's own: a `commit()` on the main thread calls preference listeners. A Reset does that today, and the two new regions do not add one,
  because they run in workers. No second app lock exists, so no lock-order deadlock is possible.
- **Visibility:** every write of the watermark, record and marker uses `commit()`. `apply()` is used only for other keys. Platform preferences publish both in memory at once, and the monitor
  gives the ordering across the three keys.
- **Writers outside the lock:** only the first-run marker of -1, which the story excludes (O-6).

### 2.2 The plan's 15 cases

| Case | Judgement |
|------|-----------|
| 1 (raise against an upload) | Right. Start ends at D + 1 h, fixed at D + 2 h |
| 2 (Reset against the raise) | Right by trace |
| 3, 4, 5 (Reset inside B1, before Qf, before B2) | Right. Fixed: late and new once; next run the two recorded ones; then nothing |
| 6, 11 | Right; nothing changes after the second reading |
| 7, 9, 10 (restore, limit 2) | Right. Start uploads the two old SMS and loses the late one; fixed uploads the late one only |
| 8 (restore during the upgrade seeding) | Right. Start uploads both seeded SMS, fixed none |
| 12 (entry pruned before the second reading) | Outcome right, but "the same holds today" is **incomplete**: O-1 |
| 13 (two backups) | "At most twice, none lost" is right; "the same" is **not exact**: O-1 |
| 14 (Skip), 15 (first run) | Right by trace |

**The key argument holds.** The late rows after the second reading are a subset of those counted before the forward query, because the first reading is part of both comparisons and the window cursor
is the same. So a forward row is taken only when every late row is taken, and the watermark cannot pass a late SMS the run has seen.

### 2.3 Cases the table lacks

- **Two overlapping backups.** The second one complete inside the first, at the forward query: each SMS once, the outer run uploads nothing. If both have already selected their rows, each uploads them, as today.
- **A restore that finishes between the two readings:** cases 9 and 10, plus O-1.
- **Cancellation between upload and record write:** not possible as a coroutine cancellation. `appendBatchAndUpdateWatermark` does not suspend; the loop checks for cancellation only between messages. Only a process
  death can fall there: one duplicate, as today.
- **A Reset after which the late SMS is uploaded first:** the watermark drops to that SMS's date and rises with the next one. If the run ends in between, the next one continues from the lower date: no loss.
- **A retry after the token refresh** fetches again and takes a new first reading. Right.

### 2.4 Random comparison

40,000 trials, same seeds on both texts. Random SMS, no limit or a limit of 1 to 3, a restore of 1 to 4 rows, a second backup or both, placed at the window or the forward query, then 14 further backups.

| | Start | Fixed |
|---|---|---|
| Genuine SMS never uploaded | 4,954 | 1,247 |
| Extra uploads of genuine SMS | 81,589 | 3,901 |
| Uploads of restored SMS | 8,315 | **13,995** |
| Most uploads of any one row | 2 | 2 |
| Trials in which the fixed text loses more than the start text | - | **0** |

The remaining losses fit the plan's 2.5: a restore raises the watermark by hours and leaves an SMS outside the six hours. The counts come from deliberately extreme inputs and are not rates to expect on a phone.

## 3. Item 10

- **A real reproduction.** With limit 1 and two rows sharing a rejected key, four backups on the start text upload nothing. Fixed: nothing, later 1, later 2, nothing.
- **The limit after filtering is exact.** Limit 3, one rejected row, ten new SMS: 3, 3, 3, 1, then nothing. The watermark is written only by an upload, as today.
- **Memory and time.** The code keeps row positions, not rows, and at most `limit` of them; the loop stops at the limit. The platform cursor pages its rows. The provider must still count the whole
  result once, which is what a phone without a per-run limit does on every run.
- **The state ends** with the next upload dated at or above the entry. Until then each run uploads up to the limit or records what the converter rejects, so it always makes progress.

## 4. Tests and injections

- **Forcing an interleaving:** the provider double's existing hook between queries; a preferences wrapper with a second thread between reads. The wait ends when that thread has finished or is seen
  `BLOCKED` 50 times in a row, so no sleep decides a result. No production seam is needed.
- **Failing-first set:** all ten, as planned.
- **Injections, failing sets derived with my own simulation:**

| Id | Sets observed | Plan |
|----|---------------|------|
| M-G1 | raise | equal |
| M-G2 | Reset at the window query; Reset inside B1 | equal |
| M-G3 | all three Resets, all three restores, the seeding | equal |
| M-G4 | all three restores | equal (plus U-070's recorded case) |
| M-G7, M-G8 | the shared key | equal |
| M-G9 | restore inside B1; Reset inside B1 | equal |
| M-G10 | the seeding | equal |
| M-G5, M-G6 | by reading: the log test | equal |

- **M-L8a is not a problem in the plan.** The developer is told to expect the **six** cases of U-070's recording, not 19. T-1 reads them from `M-L8a-cases.txt`, which holds exactly 49 cases and 6 failures, and U-070's log says
  the same. A different set in the real run stops the script and leads to D10, "stop and report"; nobody is asked to adapt the expectation. The fixed text can differ from the start text under this mutation only
  when an entry lies above the watermark under a limit, and there the accepted rows are the same. So the recorded set should hold; the worst outcome is a false stop.
- **The six re-runs** can all be applied. Two (M-L18a, M-L21) are re-anchored to lines this story rewrites, with the same meaning as U-070's edits. All six blobs match the plan's.

## 5. Tools and the two-session protocol

Run with a stand-in for Gradle that writes result files:

- M-G4, M-G5 and M-L8a: `matches`, exit 0, one entry, one `- restored:` line, one evidence file each.
- One failure missing: `DOES NOT MATCH`, exit 1, files restored. Unknown id, and a run before I4: refused, nothing done.
- Killed during Gradle: the entry stays open and the next id is refused.
- Work folder deleted with the injection in place: `resume` stops; after the recovery note's `git cat-file`: `resume-ok applied=5 restored=4`; `restore` closes the entry; a second `restore` is refused.
- At the end all seven blobs are the fixed ones and the porcelain list is as expected.

Result files are deleted before every test run and a missing one counts as a mismatch, so no check can read an earlier run's result.

**Standing rules:** all present (D3, D9, D11, D12; own `exit=` lines; `unset MSYS_NO_PATHCONV`; no `diff`, `cmp`, `unzip` or `zipinfo`; coverage in I6 step 2).
**Hand-over for D14:** both quoted log lines equal E-18 character for character. Lines 1322, 1332, 1457 and 1458 are where the plan says.

## 6. Blockers

None.

## 7. Observations

**O-1 (correct the text before the build). "No worse than today" is not true for restored SMS dated above the run's watermark.**
Where: 2.1 rows 12 and 13, 2.5 first point, R1, and the story's dated note on ruling 139.
What happens: the start text reads the watermark again for the forward query, so a raise by a restore during the window query hides the restored rows. The fixed text keeps the first watermark and selects them.
Those whose entry was pruned at once are uploaded.
Shown: watermark D, a restore of D + 10 h, D + 1 h and D + 2 h at the window query. The start text uploads neither of the two older restored rows, the fixed text uploads both once. (The start text uploads the old
SMS at D again instead.) A second backup that uploads across a gap of more than six hours at that point has the same effect: one SMS twice instead of once.
Why it is not a blocker: no SMS is lost, no row is uploaded more than twice, and the story's "What stays" accepts exactly this duplicate (DP-5 of U-070). Keeping one watermark is also what stops the losses.
Fix: in those places say "a restored row more than six hours below the raised watermark can be uploaded once, also in one case where it is not today". No edit, blob or test changes.

**O-2. The new method comment (E-6) calls that row "a late one".** If it lies above the run's watermark it is taken for a *new* one. The case itself is described. Changing the comment would change the `Fetcher` end blob
and its injection blobs, so I would leave it to story U-085, which edits this file anyway.

**O-3. One comment in `RestoreWorker.kt` becomes untrue.** Above the insert it says "The watermark raise below is unchanged." After E-11 the raise is a different call. AC-5 does not list it, and AC-10 allows only the raise to change
there. The orchestrator can hand it to U-085 or accept it.

**O-4. The plan can drop two open points.** U-083 is through its gates and its edit leaves all seven old texts intact, so L2, R6 and SC-6 are settled. The start blob is still recorded at I0, which is right.

**O-5. The two tests that restore on a second thread are the least certain part.** They run the restore worker's loop off the main thread under Robolectric, which neither the planner nor I could try. The plan names this (R2), and the
failing-first run shows it before any production edit. It can only cause a false stop.

**O-6. The comment on `getSmsBackupState` says no write of another backup falls between the three values.** The unlocked first-run marker of -1 is such a write. It is written only when nothing was found to back up and no watermark is
stored, and the story excludes it. For information.

**O-7. A mismatch in M-L8a should be read against the start text.** If the real run gives another set than the six, the report to the orchestrator should name the extra cases, because U-079 and U-082 changed the reader and
the row loops since the recording and neither re-ran this mutation in its plan's list. D10 already stops there.

## 8. Not checked

1. Nothing ran on Robolectric, on a device or with Gradle. The ten tests were compiled but not executed as written; I ran their scenarios in my own driver.
2. The changed functions of the two workers were read, not compiled. The test file compiled against stand-ins for the harness and the workers.
3. The failing sets of the six re-runs of U-070's mutations. I confirmed that they apply, compile and have the planned blobs, and that the tool uses the recorded sets.
4. That WorkManager starts all workers in the app's process, and how long the lock is waited for on a phone.
5. Coverage figures, `junit_totals.py` and the `jacoco` scripts on a real report.
6. The findings on item 11 in section 10 of the plan. They belong to U-085.
7. The text of U-071, U-072 and U-076 to U-078 for edits to the seven files. The start check at I0 decides that.

## 9. Artifacts consulted

| Artifact | Purpose |
|----------|---------|
| `sdlc/artifacts/build/sprints/sprint-025/U-084/plan.md`; the story U-084 | The subject; both in full |
| Plans U-081, U-082, U-083 in `sdlc/artifacts/build/sprints/sprint-025/` | Edits, tools and amendments that make the start text |
| `sdlc/artifacts/stories/BUG-031-late-visible-sms-robustness-findings-of-the-u-070-reviews.md` | Item 7 and the reproduction steps |
| `sdlc/artifacts/build/sprints/sprint-024/U-070/evidence/` | Mutation log and recorded sets |
| `sdlc/artifacts/design/modernization/DES-MODERNIZATION-014-toolchain-runtime-libraries-platform-level-design.md` | D14, the lines the hand-over cites |
| `BackupItemsFetcher.java`, `DataTypePreferences.java`, `SmsBackupWindow.java`, `LateVisibleSmsCursor.java` | In full, start and fixed text |
| `BackupQueryBuilder.java`, `BackupWorker.kt`, `RestoreWorker.kt`, `BulkFetcher.java`, `ConversionResult.java`, `K9MailTransport.java`, `MessageConverter.java` | The parts concerned |
| `LateVisibleSmsFixtures.kt`, `LateVisibleSmsOverlapAndGuardsTest.kt`, `SmsBinaryColumnFixtures.kt`, `WorkerLogs.kt` | Fixtures the new tests use |
