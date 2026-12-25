---
artifact_type: gate-result
gate: expert-depth-check
gate_id: "expert-depth-check"
checkpoint: plan-gate
story_id: "U-085"
verdict: PASS
verdict_detail: "PASS with recommendations (0 must, 2 should, 3 could); the cure of the first watermark is sound to build"
severity: warning
iteration: 2
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-25T04:49:08Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-085/plan.md (iteration 1 with Amendments A1 and A2, working tree, blob 207808964a06218b3ea1643d9e459471d9b62050)"
base_commit: "4b0d298e"
blockers: 0
---

# Gate Report: expert-depth-check — U-085, pass 2

## Verdict: PASS with recommendations

**The cure is sound to build as it stands.** It loses no SMS that is kept today, it never sends one of the phone's own SMS twice, and it changes nothing in an ordinary first backup beyond one possible extra look at a rejected SMS.

The two "should" items are text. One line of the cure has no test, and the log should say so. And ruling 200's case has a second order of events that the facts for the bug record leave out.

## 1. What I did in this pass

- **Applied the plan with its own tool** in a new clone of `4b0d298e`: five new files, three parts, all 39 injections with `restore`. Every blob and numstat pair is as stated.
- **Read as they will be:** `DataTypePreferences.java`, the first-run part of `BackupItemsFetcher.java`, the changed lock test, `SmsFirstRunTest.kt`.
- **Read:** the restore's insert loop, every writer of the SMS watermark and of the record (searched), sections 1, 2, 5, 7 to 12 of the plan, CR-022's note, AC-14 to AC-17, AC-23 and AC-24 of the requirement, AC-14 of the story, rulings 200 to 202.
- **Wrote a model of my own** in Python from the rules, not from the planner's model or the app's classes. It adds what the planner's histories leave out: a change from one group to another, equal dates in a different order at each query, a restore of up to four SMS beside the first uploading backup, and a Reset beside it.
- **Not done:** no Gradle, build, test, device or network. Test results are derived by reading.

**My model:** 30,000 histories for each row, built to provoke the loss. About 16,100 of them count: there the group was widened before any upload.

| Beside the first uploading backup | Lost at least one SMS without the cure | With "above" | **With the cure** | Lost or doubled only because of the cure |
|---|---|---|---|---|
| nothing | 2,358 | 216 | **0** | 0 |
| a restore cut off before | 2,966 | 251 | **0** | 0 |
| a restore at work | 6,527 | 5,181 | 5,025 | 0 |
| a Reset | 0 | 0 | 0 | 0 |

- The 5,025 are the accepted cases of rulings 162, 200 and 201. The cure adds none.
- A restored SMS went up at most once more, and never more than one in a history.
- The last column comes from a second run with fixed random choices, which compares each history with itself.

## 2. The points asked

### Point 1: the reasoning

**Sound, with one word to narrow (C-1).** Both kinds of first run take an unbroken stretch from the oldest SMS on. `ORDER BY date` comes from the query; the choice, the conversion and the upload go row by row, and each append carries one SMS.

| Question | Answer |
|---|---|
| Can an entry **below** the first upload belong to an SMS this run did not examine? | Yes, in one way: a *received* SMS that an earlier run recorded and that another group's query now leaves out. The entry loses nothing: such an SMS lies below the new watermark, where a chosen group leaves it anyway |
| Equal dates | their order may differ between queries; ">=" makes that harmless |
| Date not a number | no entry; sorts last |
| Date 0 | the watermark becomes 0, nothing is forgotten, and the cure acts at the next upload. Right |
| A row that arrives after the query | has no entry |
| Later uploads of the same run | the stored watermark is above 0; the cure does not act again. **Confirmed** |
| Can an entry **at or above** belong to an SMS already uploaded? | No. Every upload with a date above 0 stores a watermark, and only a Reset removes it, together with the record. **While there is no watermark, the record holds no uploaded SMS that the cure could remove.** This is the strongest reason why nothing goes up twice |
| To a restored SMS? | yes, the stated price (point 3) |

### Point 2: the condition, the lock, the commit

- **`stored`** is read inside the record's lock, in the same hold as the write. No value and the marker -1 both give -1.
- **Above 0** after a Skip, an upgrade or a restore: the cure does not act. That is right for Skip and upgrade, whose entries mean "backed up". For the restore it is ruling 200 (S-2).
- **Every writer takes the lock:** the restore's entry and its raise, Skip for SMS, the seeding, `recordExaminedSms`, Reset, and since this story the marker. After E-21 no production code calls the unlocked `setMaxSyncedDate` for SMS. So a restore cannot write between this method's read and write.
- **One `commit()`** carries watermark, record and marker, and the platform replaces the file as a whole. Neither half-state can exist. If the write to disk fails and the process then dies, the old state returns whole: the SMS goes up again, as before.
- `removeIf` needs API 24, which is the app's minimum. The record is a new, mutable set on each read.

### Point 3: the price

**The bound of one is right.** `insertSmsValues` works on one SMS at a time: entry, insert, raise. There is no batch and no suspension between insert and raise.

- The first raise stores a date above 0. From then on the cure cannot act, so entries of earlier restored SMS are safe.
- An entry whose insert was refused belongs to no SMS on the phone.
- A resumed restore finds the SMS on the phone and goes on. So it is one for each cut, as the plan says.

### Point 4: phones without a rejected SMS, a restore or a limit

| Situation | The cure |
|---|---|
| First backup ever | nothing to remove |
| After a Skip or an upgrade | does not act, and should not |
| **After a Reset** | `clearLastSyncData` removes watermarks, record and marker in one commit. Nothing is left to forget |
| A Reset while a backup runs | that run's next upload counts as a first one. The record then holds only what was rejected or restored since the Reset; a rejected SMS may be looked at once more |
| Every phone with a stored watermark, so every updated phone | does not act |

### Point 5: tests, injections, the changed lock test

- **Both red tests fail at the start** for the reason stated. I followed them run by run: SMS 5 is missing in the first, SMS 2 and 3 in the second.
- **Injections:** the cure removed (M-H25), "above" (M-H26), the first half of the condition (M-H27), the whole record (M-H28), the removal after the SMS's own entry (M-H29). **The second half, `watermark > 0`, has none (S-1).**
- **E-37 is a correction, not a weakening.** The test asks whether two threads lose each other's entries. With the cure, its first write would forget on purpose whatever the restore's thread had written by then, so the result would depend on which thread came first. Starting from a stored watermark takes that away; every read and write still goes through the same lock, and M-H18 and M-H19 look at two more users of it.
- **What the planner's model leaves out:** the real converter and contacts are used by the tests themselves, so the red run shows a difference at once. The restore beside the first upload rests on one lock and one test; my model found nothing new there except the order in S-2.
- No new wait, thread or sleep. The six tests run on one thread.

### Point 6: with the row count and the first-run rule

- **First run ends early:** what was read is still an unbroken stretch from the oldest, and the cure frees the entries behind it. It closes the gap that the plan's "no check" would otherwise leave.
- **AC-5's condition** needs a stored watermark, the cure needs none. They never meet in one state.
- **The marker** is written in the same commit as the first watermark. Entries below it stay, so the record still covers its window.

### Pass 1's findings

S-1 to S-4 and C-1 to C-5 are taken as asked. The comment of E-10 now names both conditions.

## 3. Recommendations

**Must:** none.

### Should

**S-1. `watermark > 0` has no test and no injection.** Place: section 7, list "Only read"; 2.9, sentence on `watermark > 0`. Without this half the record would be emptied when the first uploaded SMS has the date 0 or none. That costs further looks at rejected SMS, not an SMS, so a sentence is enough:

> "that the record is kept when the first uploaded SMS has no date above 0 (`watermark > 0` in the cure): no test, no injection; without it rejected SMS would only be looked at again"

**S-2. Ruling 200 has a second order of events, without a group change after the restore.** Place: section 10, "Facts for the bug record", ruling 200; 2.9, table row "A restore beside the first backup" and "What stays" (2). Found in my model; the requirement's limit (5) covers it in words, the facts do not. Add:

> "**The same with the group widened before the restore.** S1 (10:00) and S2 (16:00) are recorded, and the group is set to everybody. A first backup begins and has chosen its SMS. Before its first upload is stored, a restore raises the watermark to 12:00. The upload of S1 finds a stored date above 0, so the record forgets nothing. If this backup ends before S2 (at its limit, or because its upload stops), S2 is above the watermark and held by the record: passed over by every later backup. A restore that is not started beside a first backup avoids this order."

### Could

**C-1. Narrow one sentence.** Place: 2.9, "Why it is right". "Every older row has just been looked at" is true of the rows the query returns. Proposed: "every older row *that this run's query returns* has just been looked at …; one that a chosen group leaves out lies below the new watermark and is not asked for again, with or without its entry, except by the look-back's six hours after the group is widened." The requirement's "the same run has just looked at those SMS" has the same small gap; for a later change record, not for this one.

**C-2. Put the stronger reason beside it.** Place: 2.9, after "Why 'at or above'": "No SMS of the phone goes up twice by this: while no watermark above 0 is stored, the record holds no uploaded SMS dated above 0, because each such upload stores a watermark and only a Reset removes it, together with the record."

**C-3. The log may cite the second model** as evidence for the cases the planner's leaves out (a restore or a Reset beside the first upload, a change of group): this report, section 1. It is a model, not a test of the app.

Nothing should be removed. A narrower cure would need a new stored format, and a wider one (in the restore's raise) would touch a rule of U-084.

## 4. What rests on what

| Statement | Basis |
|---|---|
| Lock, order of writes, bound of one, Reset | read in the code |
| Blobs, edits, 39 injections | run in a clone |
| No loss and no second copy from the cure | the argument in point 1, and two independent models |
| File replaced as a whole | read in `SharedPreferencesImpl` (SDK 36), in part |
| Results of the tests | read; first real trial at I1 |

## Pass 1

Plan blob `a6b5281dfeee54b496711471b1906acbb4b44266`, base commit `bbe5f6be`, 2026-12-25. **Verdict: PASS with recommendations (0 must, 4 should, 5 could).**

| Id | Finding | Now |
|---|---|---|
| S-1 | A row the window lacks is read as nulls, not as an exception; the count check does not see it (BUG-047) | taken |
| S-2 | Say how rarely a read can end early: one window needs no second call, and the system ends the app with its provider | taken |
| S-3 | "It still waits for the next backup" is untrue beside a raise (E-10, 2.8) | taken, in the code too |
| S-4 | R4: the time of a limited first run grows with the square of the rejected SMS | taken |
| C-1 | One rule for SC-P1 and SC-P3, for the bug record | taken |
| C-2 | Skip with SMS switched off writes the MMS date without the lock | taken |
| C-3 | Name the exceptions E-14 does not take | taken |
| C-4 | Name what the fixture does not model | taken, in the log |
| C-5 | The seeding reads six hours of SMS, not all | taken |
