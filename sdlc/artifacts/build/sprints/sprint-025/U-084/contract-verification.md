---
artifact_type: gate-result
gate: contract-verification
gate_id: "contract-verification"
checkpoint: plan-gate
story_id: "U-084"
verdict: PASS
severity: blocking
iteration: 1
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-23T08:46:11Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-084/plan.md (Amendment A5, blob bdcf242ae77600cc10459bd2c397abbdd9b00c9d; before: A4, blob 0504f5f0…; A3, blob 0c66fb3e…; A2, blob 977d0162…; A1, blob 5341de2f…; iteration 1, blob 44952ba4…)"
base_commit: "eddb0982"
contracts_checked:
  - CNTR-MODERNIZATION-004 (searched for the watermark and the look-back: neither is specified there)
designs_checked:
  - DES-MODERNIZATION-014 (D14 in full; every other line on the watermark or the look-back)
requirements_checked:
  - REQ-MODERNIZATION-020 (AC-1 to AC-25, Description, Rationale)
blockers: 0
---

# Gate Report: contract-verification — U-084

## Delta re-check of Amendment A5 (2026-12-23, plan blob `bdcf242ae77600cc10459bd2c397abbdd9b00c9d`)

### Verdict: PASS

No blocker and no correction that the build has to wait for. A5 changes text only; the code, test and tool blobs are those of A3.

### 1. 10.4: the texts for the story

| Text | Finding |
|------|---------|
| For the owner, in short | True, and in the story. Two improvements to the advice (a backup before the restore; the size of a Reset): depth report, S-11 |
| "What stays possible" | Right; the pointer now names the note |
| Rulings 145 to 157 | **Right:** the four kinds, the corrected sentence and the two sentences on overlapping backups agree with 2.5 and with the depth check. The story's version adds ruling 162 |
| QA addition (d), "New methods", planned size | Unchanged and right |

The requirement note in 10.3 covers all four kinds ("a restore, another backup or that run itself"). It needs no change.

### 2. 10.5, "Texts that change"

**Complete now.** All criteria I had listed are there, with the two terms, the rationale, design row A5, lines 89-91 and the tests. The descriptor is marked as "to be checked". One small addition: AC-19 is about the record *and* the new date, as the text says, so its unit test (it copies exactly the files the descriptor allows) changes too if the record becomes a file or a database.

### 3. 10.6 and the contract CNTR-MODERNIZATION-004 v5

**The contract says nothing on runs of different types.** INV-1 allows "at most one non-terminal work item per unique name"; it neither promises that different types run side by side nor forbids it. So the lock breaks no invariant, no name and no policy. **It does need a change record,** and more than the one sentence the brief plans:

| Clause | What the lock does to it | Needed |
|--------|--------------------------|--------|
| INV-1, single-flight | Untouched. `REPLACE` still stops a running backup of the same name; the new one then waits until the old one has really returned | New rule: "At most one backup run reads, chooses and uploads at a time in the process; the others wait, in the order they came. A restore is not included." |
| **Rule 4b,** auto backup off | **Touched twice.** (1) A run that waits is *running* for WorkManager, so `cancelWaitingAutomatic()` leaves it. (2) "An automatic backup that is running MUST NOT be stopped by the switch": the check after the wait ends such a run although it had started before the switch. That is the sensible outcome, but the words forbid it | Say: a run that is still waiting for its turn counts as one that starts while auto backup is off; it ends with `Result.success()`, without reading or connecting |
| **Error Handling,** "A stopped run counts as a run attempt" and the limit "after four stops … the first real mail failure … without a retry" | Stops while waiting count too, so the limit is reached more easily | Name it, or change it with the story |
| INV-3, the cap | Untouched: a waiting run asks for no retry | None |
| Rule 7, "`cancel` is structured" | Met: waiting is a suspension point | None; a test |
| "What the worker does when its job is cancelled" | Holds for a cancel while waiting | None; a test |
| Rule 3 and Rule 8, `scheduleImmediate` and `scheduleManual` | They fix how the work is *enqueued* ("immediate", no delay, no network constraint), and that stays. The backup itself may now begin later. CNTR-MODERNIZATION-005 (another app's broadcast) takes over the same words | One sentence in both contracts: "immediate" is about the enqueueing |
| Observation: `SchedulerState`, and "`MainViewModel` maps `WorkInfo.State`" | A waiting run is reported as running. If the screen is to say that it waits, the worker needs a progress value for it | Mention it; the port does not change |
| INV-4 and Rule 5, content trigger | Untouched | None |
| Breaking change policy | No signature, enum value or invariant changes, so it is not breaking for consumers | Version 6, additive |

**The brief's row "No change to the scheduler, to stored data or to requirements"** is right for requirements and for the scheduler. It is right for stored data only if a waiting run really waits; the depth report names a form that would store a mark.

**For requirement REQ-MODERNIZATION-020:** after 10.6 the clause "an SMS that two backups running at the same time have both selected" in the note of 10.3 would no longer describe a case. The story should correct it by change record.

### Not verified in this re-check

CNTR-MODERNIZATION-005 was judged by what version 5 of the scheduler contract quotes from it, and not read again. The blobs of `BW` and `RW`, which depend on U-081 and U-083. Nothing was compiled or run.

### Phase Completion Report (delta re-check of A5)
---
story_id: "U-084"
phase: "plan-gate/contract-verification"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-084/contract-verification.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
notes: "PASS for Amendment A5; nothing holds up the build. The lock story (10.6) needs a change record for CNTR-MODERNIZATION-004 that also covers Rule 4b and the count of stops."
---

**The earlier results follow, unchanged.**

---

## Delta re-check of Amendment A4 (2026-12-23, plan blob `0504f5f08cd031b5ea924155c100bb4e2be45ecc`)

### Verdict: PASS

No blocker. A4 changes text only, and the code and test blobs are those of A3, so the mapping of the criteria stands. **One statement in the story needs a correction** ("always in one of four kinds": depth report, M-6), and the list of texts in 10.5 is incomplete.

### 1. 10.3, the note for REQ-MODERNIZATION-020

**Right, and ready to use.** The order "late-visible first, then those above the raise, then the others, oldest first" is what the applied code does. AC-9 and AC-11 are named, with the limit "to that extent … beside such a raise". "No SMS is ever recorded as backed up because of it" is true: an entry is written only after a confirmed upload, a rejection, a seeding, Skip or a restore. The fifth kind needs no further sentence; "another backup or that run itself" covers it. Rulings 153 and 155 can be added to the heading.

### 2. 10.4 and the story

| Sentence | Finding |
|----------|---------|
| "What stays possible" | Right. "Next note but one" is a weak pointer; "see the note on rulings 145 to 155" would keep |
| Ruling 143 | Right |
| Rulings 145 to 155 | Right for the default settings. "Always in one of four kinds" is not right with a limit: add kind 5, and in kind 3 write "after a backup has asked". The depth report also has a short text to put in front for the owner (S-9). The two sentences on overlapping backups are right |
| QA addition (d) | Right; the sentence on the limit now stands at the end |
| "New methods"; planned size | Right, and in the story |

### 3. 10.5: the texts that the root cure would change

The list names the Description, AC-1, 5, 12, 15, 16, 18, 21 and 23, the note of 10.3, design D14, and the backup descriptor. **Missing in REQ-MODERNIZATION-020:**

| Text | Why |
|------|-----|
| The terms "Watermark" and "Late-visible message" | Both are defined by the one stored date |
| AC-3 and the Rationale, "Why W is 6 hours" | "It is measured against the watermark", with the reasoning on what a restore may do to it |
| AC-4 and AC-22 | "W minus 1 ms below the watermark"; "dated within W below the watermark" |
| AC-6 | "a date above the watermark" |
| AC-9 to AC-11 | They say what is saved after an upload; there would be one value more. In return their restriction in the note of 10.3 could go |
| AC-13 and AC-14 | What Skip sets, and from where the six hours below it are counted |
| AC-17 | A phone that restores before its first backup would be in its first run. Today it is not |
| AC-19 | Named only for the descriptor. The new date must travel together with the record |

**Other texts:**

- **Design DES-MODERNIZATION-014:** besides D14 also row A5 (line 251) and lines 89-91, where the correction of 10.2 would be out of date again.
- **The backup descriptor probably needs no change.** It only *excludes* two files, so a new file or database is copied by default (general knowledge of the platform). What has to be checked is that record and date are restored together. Better: "check, not change".
- **README:** the sentence on six hours may stay; the answer on Reset stays.
- **Contracts:** none speaks of the watermark.
- **Tests:** story U-070's test that fixes the pruning by a restore, and those of `chooseBesideARaise` from this story, would have to change on purpose.

One sentence of the brief stands against the requirement: a lost record "must raise the settled date" prefers a loss to duplicates (depth report, S-10).

### 4. Section 10, item 14

Consistent with AC-18, which accepts such a seeding "after upgrading from the current version" only. For a new phone and for a Reset the requirement says nothing, and AC-15 ("nothing left from earlier backups suppresses any SMS") leans the other way when a restore follows a Reset. It is rightly placed on the owner's list and not in this story.

### Not verified in this re-check

The blobs and line numbers of `BW` and `RW`, which depend on U-081 and U-083. The behaviour of Android's own backup with a new file. Nothing was compiled or run.

### Phase Completion Report (delta re-check of A4)
---
story_id: "U-084"
phase: "plan-gate/contract-verification"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-084/contract-verification.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
notes: "PASS for Amendment A4. The requirement note is ready. Correct 'four kinds' in the story (depth M-6) and complete the list of texts in 10.5."
---

**The earlier results follow, unchanged.**

---

## Delta re-check of Amendment A3 (2026-12-23, plan blob `0c66fb3e49a875f00b1ca5f27ce9ee2da50164da`)

### Verdict: PASS

No blocker for the story's criteria, and no contract is touched. **Two hand-over texts need a correction before use:** the note for the requirement (AC-9 and AC-11 are missing) and the story's statement of what is lost (depth report, M-4 and M-5). The depth check's M-4 is a must in the code or for a ruling.

### 1. 10.3, the note for REQ-MODERNIZATION-020

**The sentences on AC-6 and on an SMS that has to wait are right in substance.** Two changes:

1. **The new upload order touches AC-9 and AC-11 too.** The note names only AC-6.
   - AC-9: after an interruption "the next backup appends the batch. No message is lost".
   - AC-11: "every message the server did not confirm is appended by a later backup".

   Beside a raise the run uploads newer SMS first. If it stops then, an older one that it had chosen can lie six hours or more below the watermark, and no later backup takes it. The confirmed-append rule itself holds: the watermark is written only after a confirmed upload, and nothing is *recorded* that the server does not have. But the watermark no longer means that everything older has been dealt with, up to the six hours. Today's
   code has the same gap beside a raise, because it does not choose the older SMS at all.
2. **Late SMS are a group of their own and come first.** The note says "the SMS above the raise are uploaded first and then the others".

**Replace the last two sentences by:**

> When a restore or another backup raises the watermark while a backup is choosing its SMS, the late-visible SMS are uploaded first, then those above the raise, then the others. AC-6's date order holds within each of these groups and not between them, nor, with a per-run limit, between that run and the next. An SMS that has to wait, for a place of the per-run limit or because the upload stops, can be left without a backup if a restore, another
> backup or that run itself puts the watermark six hours or more above it before the next backup; to that extent AC-9 and AC-11 do not hold beside such a raise. No SMS is ever recorded as backed up because of it.

If the depth check's cure for M-4 is taken, write "then those above the raise and the others in the order the plan gives" instead of "then those above the raise, then the others".

**Other criteria:** AC-1, 5, 7, 8, 10, 12, 14, 16 to 18, 20, 22 and 23 are not touched by the upload order. AC-24 speaks of a phone on which no SMS becomes visible late and compares with the code before the fix; without a raise during the fetch the order is unchanged. AC-15 and AC-21 are covered by the note as before.

### 2. 10.4 and the story

| Sentence | Finding |
|----------|---------|
| "What stays possible" | Right, also for an upload that stops without a limit. Its last sentence, "without a limit no SMS is lost that today's code keeps", is not (depth, M-4) |
| Rulings 145 to 151 | "**Without a per-run limit, none**" and "another SMS is lost, never one more" need the correction of M-5. Until M-4 is cured, the default setting is affected |
| QA addition (d) | All three kinds are there. The inserted sentence on the limit now stands between the list and "The new code can miss such an SMS", so "such" points to the wrong thing. Move the inserted sentence to the end |
| "New methods" | **Right:** five methods, signatures and stored values unchanged. It is in the story |
| Planned size | Agrees with the plan: 32 edits, 20 tests, 18 injections, eight re-runs, 31 runs. The new test file holds 20 tests |

### 3. 10.2, design D14

Item 3 with its added clause is true: "those above a raise that came meanwhile first" describes how the places are given. The other seven items are unchanged and right. The design says nothing on the order of upload, so no further note is needed.

### 4. Section 10

- **Line numbers of `BackupItemsFetcher.java`:** all right at the new end text (67, 95, 105, 112, 130, 172, 177, 188, 193, 247, 264, 277). Those of `BW` and `RW` depend on U-081 and U-083 and were not checked. If M-4 is cured, those from the last look on move again.
- **Item 12 (a backup that notices a Reset):** rightly marked as not for U-085 without a decision, because it changes what a Reset does. It would bring AC-15 closer to its letter. It needs its own sentence in "Changed on purpose".
- **Item 13 (comment in `LateVisibleSmsCursor.java:13-14`):** the quoted words are there, and AC-10 forbids the edit here. The new wording is true. Until U-085 one untrue comment remains, in a story about true comments; it is outside AC-5's table, so AC-5 is met.

### 5. The criteria that A3 touches

| Criterion | Finding |
|-----------|---------|
| AC-3 | Met; without other waiting SMS the order plays no part |
| AC-5 | The comments of E-5 to E-7, E-9, E-10 and E-29 are true. "Because the upload stops" in E-29 gives the reason correctly, but not the price (depth, section 4) |
| AC-6, AC-7 | Met: 16 red tests, four guards, 18 injections, all blobs right |
| AC-10, IC-1, IC-2, AC-9 | Unchanged and met |
| AC-11 | `C0 + 20` |
| "Upload first, then save"; one commit | Kept |
| "At most twice"; per-run limit; six-hour window | Kept. `first` never exceeds the places, because the stored record is read before the look |

### Not verified in this re-check

The start and end blobs of `RW` and `BW`; compiling or running anything.

### Phase Completion Report (delta re-check of A3)
---
story_id: "U-084"
phase: "plan-gate/contract-verification"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-084/contract-verification.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
notes: "PASS for Amendment A3. Before use: the requirement note must also name AC-9 and AC-11; correct the story's statement of what is lost (depth M-4, M-5)."
---

**The earlier results follow, unchanged.**

---

## Delta re-check of Amendment A2 (2026-12-23, plan blob `977d01620861bf83e1f71cf308c13397ecd00377`)

### Verdict: PASS

No blocker: every criterion of the story still has evidence that can show it, and no contract is touched. **Three texts must be corrected before they are used** (section 1). The depth check has a must in the code (M-2, the seeding run); if it is cured, the blobs, the counts and one test more change, not what is judged here.

### 1. The hand-over texts (10.3 and 10.4)

**"No sentence on a further loss is needed: what can be lost is within AC-1 and AC-5" is not right.** Example: limit 1; SMS waiting at + 1.8 h and + 10.9 h; a restore raises the watermark to + 6.5 h during the window query. The run uploads + 10.9 h first, and + 1.8 h is lost.

- AC-1 and AC-5 except only an SMS that **a restore** has put W or more below the watermark. Here the restore went less than five hours past it; the backup's own upload did the rest.
- AC-6 asks that an SMS above the watermark is uploaded "by the next backup, in ascending `date` order and with the same per-run item limit semantics". This run takes the newer SMS before the older one.

Today's code does the same, so A2 makes nothing worse. But A2 now does it by a rule, so the requirement should say it.

**Who says "oldest first"?**

| Text | Affected? |
|------|-----------|
| REQ-MODERNIZATION-020, AC-6: "in ascending `date` order" | **Yes, note needed** |
| The story and the bug: "a late SMS is uploaded exactly once, within the per-run limit, oldest first" | No. It speaks of late SMS, and these still come first and in date order |
| DES-MODERNIZATION-014, the contracts, the README | Nothing on the order in which a limited run takes SMS |

**Add to the note of 10.3,** instead of "No sentence on a further loss is needed":

> When the watermark is raised while a backup with a per-run limit is choosing its SMS, the places of the limit go first to the SMS above the raise and then to the oldest of the others, so AC-6's date order holds within the run but not between that run and the next. An SMS that has to wait can be left without a backup if a restore, or that run itself, puts it six hours or more below the watermark before the next backup.

The rest of 10.3 is right: the two further duplicates, AC-15 and AC-21. A restored SMS beside a backup that looks back is rightly no longer in the list.

**In 10.4 and in the story:**

1. "What stays possible": after "is lost if a restore raises the watermark by six hours or more past it before the next backup" add "**, or if the running backup itself uploads an SMS six hours or more above it**". "Nothing that is not possible today" is true for ordinary runs only, until the depth check's M-2 is cured. The same holds for the note on ruling 145 ("loses no SMS that the start text keeps").
2. The addition (d) for QA also has to name an SMS that was still waiting; text in the depth report, M-3.

Section 10.2 (design D14) is unchanged and right. One word can be added to its item 3: "the per-run limit is applied to the rows left after filtering" stays true, also with the order of places.

### 2. The criteria that A2 touches

| Criterion | Finding |
|-----------|---------|
| AC-3 | Met. The restored SMS and the two old ones are heard, the late one takes its place |
| AC-5 | The comments of E-1, E-5, E-6, E-9 and E-10 are true. The one of E-29 is true except in the seeding run (depth, M-2) |
| AC-6 | Met: 16 red tests with a reason each, two guards labelled as such |
| AC-7 | **Met.** M-G3 fails both cases of AC-3, as the story asks; M-G4 fails them too, with a restored SMS uploaded. Computed from the tool: each of the 18 tests is in at least one failing set. All 24 blobs are right |
| AC-10 | **Met.** The same seven files, and no new preference key: the list is held in memory only. The criterion limits what may change inside `RW` and `BW`, not inside `Prefs`. In `RW` only the raise changes, in `BW` only the log statement and comments |
| AC-11 | The new file adds 18 tests: `C0 + 18` |
| IC-1 | Met: no signature changes in `Prefs`. The words "New methods stand beside the old ones" and the story's table ("new methods") no longer tell all: five existing methods now call another private method where they pruned. The stored values are the same. A dated half-sentence in the story is enough |
| IC-2, AC-9 | Unchanged |

### 3. The clauses verified before

| Clause | After A2 |
|--------|----------|
| Selection rule (ruling 119: a row recorded at the start or now is never late) | Kept, and stronger: also a row recorded in between |
| Six-hour window | Unchanged; no query asks for a row W or more below the run's watermark |
| "At most twice" | Kept: once per run. Two backups that had both chosen an SMS each upload it |
| Per-run limit (AC-22) | Kept, never exceeded. Late SMS count against it and come first. Only the order among the SMS above the watermark differs, as in section 1 |
| Upload first, then save; one commit | Unchanged |

### 4. Line numbers in section 10

Those of `BackupItemsFetcher.java` are right at the new end text: 67, 95, 105, 109, 126, 169, 180, 185, 239, 256 and 269. One is off by a line: `chooseBesideARaise` begins at `:164` (`:163` ends its comment). If M-2 is cured, those after about line 105 move again. Those of `BW` and `RW` depend on U-081 and U-083 and were not checked.

### Not verified in this re-check

The start and end blobs of `RW` and `BW`; compiling and running anything. The loss in section 1 was followed in the applied code and in my model.

### Phase Completion Report (delta re-check of A2)
---
story_id: "U-084"
phase: "plan-gate/contract-verification"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-084/contract-verification.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
notes: "PASS for Amendment A2. Correct 10.3 (AC-6's date order and the loss by the run's own upload) and two notes in the story before they are used."
---

**The earlier results follow, unchanged.**

---

## Delta re-check of Amendment A1 (2026-12-23, plan blob `5341de2f887859d4726033bd820058ed3b42c609`)

### Verdict: PASS

No blocker. **Two texts must be corrected before they are used,** because they state the accepted loss (SC-8) too narrowly: the last sentence of 10.3, and the story's notes on rulings 139 and 145. The reason and the wording for the plan are in the depth report, M-1. No criterion depends on it.

### 1. The hand-overs (10.1 to 10.4)

| Section | Finding |
|---------|---------|
| 10.1, timing | **Right.** I6 step 3 and AC-10 check designs and requirements from `$START` to `$END` and in the working tree; both are clean now. The story file is outside these checks. The story's note repeats the rule |
| 10.2, item 1 (line 1457) | **Right.** The condition on messages from an earlier run or case is back, and t is compared with the row's `date` |
| 10.2, items 2 to 8 | **Right and complete:** line 1458 from iteration 1, and my six places (1320-1321, 251, 89-91, 1332-1333 through item 6, 1459, 1472-1475). The quoted words exist at these lines |
| 10.3, the note for REQ-MODERNIZATION-020 | **Right.** It names the further duplicates, AC-15 while no backup runs, and AC-21. "Once per SMS and run" is exact: two overlapping backups can each upload an SMS |
| 10.3, the sentence for SC-8 | **To be corrected,** below |
| 10.4, QA sentence (SC-7) | **Right,** and in the story already, with all three additions |
| 10.4, "What stays possible" | Right except for its last clause, "the one order of events in which today's code would have kept it" |

**The sentence for the requirement.** The plan's says that a restore "that raises the watermark by six hours or more twice around one backup" can leave an SMS without a backup. The first raise can be smaller, and it can come from a second backup. Instead:

> With a per-run limit, an SMS that had to wait for a later backup, because other SMS took the places of the limit, can be left without a backup if a restore raises the watermark by six hours or more past it in the meantime (AC-1, AC-5).

This is within the requirement: AC-1 excepts an SMS when "a restore raised the SMS watermark to W or more above D0 before that backup", and AC-5 says such an SMS "is not guaranteed to be backed up".

**The story.** In "What stays possible after this story" end the last sentence with: "…it is lost; the plan's section 2.5 names the cases in which today's code would have kept it." In the note on ruling 145 replace the list "All of these must hold" by:

> A per-run limit is set (the default is none). During the backup's window query a restore or a second backup raises the watermark. SMS that today's code would then have jumped over take the places of the limit, and a newer SMS, dated above that raise, has to wait. Before the next backup a restore raises the watermark six hours or more past it. Where the
> places were taken by the phone's own older SMS, the older one is saved instead and no more are lost than today.

The same note, and ruling 145, describe the alternative as exceeding the limit "by up to a whole restored backlog". It is the phone's **own** waiting SMS, namely those that no later backup could reach. The owner decides on this sentence, so it should be right.

### 2. The brief for U-085 (section 10)

- **The first-run marker** is row 7: the place, the race, its effect (a duplicate, no loss) and a test. Right: with -1 stored, the next backup starts from the beginning. This closes O-4.
- All subjects of ruling 139 are there: item 11 (rows 1 to 3), the seed's read error (4), the marker after a failed seeding (5), item 12 (6), the converter test (8), the test comments (9). Rows 10 and 11 are new and belong to nobody else.
- Row 6 rightly asks for a ruling, because REQ-MODERNIZATION-020 AC-17 keeps the first run "identical to today".
- Row 11 (several pages) should become a bug of its own, as the plan and the story say. **It is not raised yet;** until then these two texts are its only record.
- Row 7 would leave IC-2's search without a line in `BW`. That is a matter for U-085 and does not touch this story.

### 3. Did A1 change what I had verified?

| Clause | After A1 |
|--------|----------|
| Selection rule (compare with both reads, ruling 119) | Kept and widened: the first and the last reading as before, and one between them. AC-3 holds for both cases |
| Six-hour window | Unchanged. No query asks for a row at or beyond W |
| Query texts and their number | No added query. The state without `LIMIT` is a little wider: also when the entry was written during the run. It is still "while the record holds an entry above the watermark", as the story's note says |
| Duplicates | At most once per run and SMS, so at most twice with two backups. Same key: as before |
| Per-run limit (AC-22) | Kept; no run exceeds it |
| AC-2 (Reset) | Unchanged: the forward query still takes the run's own watermark |
| AC-5 | The comments of E-1, E-5, E-6, E-9 and E-10 were read against the applied code and are true |
| AC-7 | M-G4 fails one case of AC-3 instead of two, with "a restored SMS is uploaded". The criterion asks for "at least AC-3, a restored SMS is uploaded" and names "both cases" only for M-G3. **Met** |
| AC-6, AC-11 | The guard is labelled and expected green in the red run; the count is `C0 + 11`. Met |
| AC-10, IC-1, IC-2 | Same seven files, no new key, no other signature |

The blobs of the changed files, the new test, both tools and all injections were recomputed and are right.

### 4. Earlier observations

O-1 (Record 41), O-2, O-3 and O-4 are settled. Section 5's decision is taken (rulings 143 and 145), subject to the corrected statement.

### Not verified in this re-check

Line numbers of section 10 that refer to `BackupWorker.kt` and `RestoreWorker.kt` after U-081 and U-083; those of `BackupItemsFetcher.java` that I looked up are right. Nothing was compiled or run.

### Phase Completion Report (delta re-check)
---
story_id: "U-084"
phase: "plan-gate/contract-verification"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-084/contract-verification.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
notes: "PASS for Amendment A1. Correct the SC-8 sentence in 10.3 and two notes in the story before they are used."
---

**The report on iteration 1 follows, unchanged.**

---

## Verdict: PASS

- **Blockers:** none.
- All 13 acceptance and 3 integration criteria have a step whose evidence can show them.
- The split of ruling 139 is clean: nothing is in both stories and no item is in neither.
- **One decision before the build (section 5):** with a per-run limit, the plan opens one rare way to lose a new SMS that today's code uploads. No
  criterion covers it, so it does not block. The story's note and the plan do not mention it. A one-line cure is in the depth report, S-1.
- **For the orchestrator:** dated sentences for the story (section 3), hand-over texts for the requirement and the design (sections 6 and 7),
  and the missing Record 41 (section 8).

**How this was checked.** U-082's nine edits and then this plan's 20 edits were applied to the `HEAD` files in a scratch folder outside the
repository. Every old text occurs exactly once. The start and end blobs of `Fetcher`, `Prefs`, `Builder`, `K9MailTransport.java` and
`MessageConverter.java`, the blobs of F-1, T-1 and T-2, and all 14 injection blobs the plan states are right. I read the resulting code and ran
a small model of the interleavings (depth report, section 2). Nothing was compiled or run with Gradle, and no working-tree file under `app/` was read.

## 1. Criteria to steps

| Criterion | Step and evidence | Shows the criterion? |
|-----------|-------------------|----------------------|
| AC-1 | E-1, E-11; `restoreRaise_overlappingBackup` (I1 red, I2 green); M-G1 | Yes. The commit runs on a second thread, and the wait is bounded. The hook skips the restore's earlier read for the row's entry, so it lands in the raise |
| AC-2 | E-1 to E-5, E-9; `resetBetweenTheQueries`; M-G2 | Yes: the late and the new SMS once and in order, the two recorded ones in the next run, then no call |
| AC-3 | E-9, E-10; the two `restorePrunes_during…` tests; M-G3, M-G4 | Yes, with the story's own dates and limit. Six rows are on the phone, so the restore did run |
| AC-4 | E-18; `logLine_lateSms`; M-G5, M-G6 | Yes. An MMS is added, whose stored date is in seconds: the case a wrong comparison would break |
| AC-5 | E-5, E-6, E-10, E-12 to E-17, E-19, E-20; I6 step 4; the comment filter of I3 | Yes, every place of the table has an edit. Two sentences are not exact (depth report, S-4) |
| AC-6 | I1: `RESULT run=RED … matches`, with the label each test must fail at | Yes |
| AC-7 | I5, `mutation-log.md`; sets in T-1 | Yes. M-G1 to M-G6 are the story's rows. Computed from T-1: each of the 10 tests is in at least one set |
| AC-8 | I3 (`$REG`), I6 (gate, `tests-unchanged-exit`), "After the commit" | Yes |
| AC-9 | I0 step 2, I6 step 3, "After the commit" | Yes. On the applied files: 1, 1, 1, and the record line stands directly before the insert |
| AC-10 | I3 numstat, I6 step 3, "After the commit" | Yes. The end blobs also show that no preference key is added |
| AC-11 | `C0` at I0; `C0 + 10` at I6 and after the commit; names in the log | Yes. The new file adds exactly 10 to the count |
| AC-12 | Gates at I0 and I6 | Yes |
| AC-13 | 6.1; I6 step 4 | Yes, with the wording "not run: not reachable" |
| IC-1 | E-1 to E-4; the gate | Yes, read with SC-5 (section 4) |
| IC-2 | `git grep` at I6 and after the commit | Yes. On the applied files: only the first-run marker in `BW` |
| IC-3 | Section 6 of the plan; I6 step 4 | Yes for the list. Its purpose ("before the bug is closed") now belongs to U-085; the note of ruling 139 says so. The log should also name item 12 |

## 2. The bug and the split (ruling 139)

| Item | Ruling in the bug | This plan | Agrees? |
|------|-------------------|-----------|---------|
| 4 | Q-1: the raise goes under the lock | E-1, E-11, and one watermark per run | Yes |
| 5 | "stays a documented limitation"; "**Item 5.** Comment only." The story: "a comment, AC-5" | Only the comment of E-5 | Yes |
| 6 | Fix | E-12 to E-19 | Yes |
| 7 except I-6 | I-7 is a comment; the others need no action | E-19; nothing else | Yes |
| 8 | Ruling 119: compare with both reads; no mutual exclusion | E-1, E-5 to E-8, E-10: the first reading is one consistent set, and a row is skipped when its key is in either | **Exactly that.** Keeping backups and restores apart is listed as not chosen (2.6) |
| 10 | Taken with item 8; a failing test first | E-9; `limitOne_twoRowsShareARecordedKey_…`, red at the start; M-G7, M-G8 | Yes |

**What moves to U-085:**

| Subject | Ruling 139 (story note) | Bug, "Where the items go" | Plan |
|---------|:---:|:---:|:---:|
| Item 11, short read | yes | yes | section 10 |
| Item 12, first run with a limit | yes (fifth bullet) | yes | section 9, as "a bug of its own"; the ruling decides otherwise |
| Read error during the seed's rows | yes | yes | section 10 |
| The marker after a failed seeding | yes | yes | section 10 |
| Converter test on a real binary cell | yes | yes | section 10 |
| Test comments from U-081 | yes | **not named** | section 10, with a fourth place in `RestoreWorkerCheckpointTest.kt:55-57` |

- No row is built by this plan and no subject is lost. The U-081 comments are no item of the bug, so the bug need not name them, but **U-085 must**: the story's note and the
  plan are their only record now.
- Section 10 says the new story "touches `Fetcher` only". With item 12 that may no longer hold.
- **Closing the bug:** the story says so in three places (item table, IC-3, "BUG-031 can be closed when this story is done"). The note corrects them.

## 3. "Changed on purpose" and SC-7

The table is still true of the design for what it promises: nothing is lost, and SMS older than the six hours are not uploaded again. The plan's two remarks:

> (a) "Later in the run … unchanged" is not exact for the instant between Qf and B2 (row 5): there the run uploaded recorded rows again, and no longer does.
> (b) In the one run that seeds after an upgrade, a Reset during the seed query is followed by the seed write; the next backup then does not repeat the six hours. Both without a loss.

Both are right. I found a third, (c): if the running backup uploads **only late SMS** after the Reset, the stored watermark is the date of the last one. The next
backup then repeats the SMS *above* that date too, not only the six hours below it.

**QA needs a dated sentence**, because (a) and (c) differ from the table's words. Proposed for the Implementation Notes:

> **Orchestrator note (SC-7), for QA: the table "Changed on purpose" is read with three additions.** (a) A Reset between the forward query and the second reading of the
> record behaves as the first row: recorded SMS are no longer uploaded again (`resetDuringTheForwardQuery`). (b) In the one backup that seeds after an upgrade, a Reset during the
> seeding is followed by the seed's write, so the next backup does not repeat the last six hours. (c) If the running backup uploads only late SMS after the Reset, the
> watermark is the date of the last of them; the next backup repeats the SMS above that date and those of the six hours below it. Nothing is lost in any of the three.

## 4. The other scope concerns

| Concern | Departs from a criterion's words? | Covered by the note? |
|---------|-----------------------------------|----------------------|
| SC-2, comments stay here | No, they are AC-4 and AC-5 | Yes (second bullet) |
| SC-3, no `LIMIT` in one state | **Yes:** "The text of every query, and the number of queries" (Existing Behavior), "the text of any query" (Not in this story), "the query text unchanged" (Affected Code). The selection and its arguments stay; only the `LIMIT` in the sort order goes | Yes. The note names "the story's sentence that every query text is preserved"; the other two are the same statement |
| SC-4, more tests and runs | No. "The plan's figures govern" | Yes ("Planned size": 20 edits, seven files, 10 tests, 10 and 6 injections, 21 runs; all equal to the plan) |
| SC-5, a private method becomes package-private with a parameter | **Yes, by the letter of IC-1:** "New methods stand beside the old ones, in `Prefs` and in `Builder`". Its aim holds: the method was private, so no caller or test used it, and `buildQueryForDataType` keeps its signature | Yes ("One method becomes package-private and gains a parameter") |
| SC-6, start blob of `BW` | No. I0 records it; the old texts are the condition | Not needed |
| SC-7 | See section 3 | Not yet |

I found no other departure from a criterion's words.

## 5. What remains possible

**Row 12 of the plan** (a restored row dated six hours or more below a watermark the same restore has just raised).

- *The story states it:* in ruling 139's note ("What stays possible after this story") and in "What stays", second point.
- *The late SMS it can displace is within the requirement.* AC-1: "This holds unless a restore raised the SMS watermark to W or more above D0 before that backup (AC-5)". The
  "following backup" that would have to take the displaced SMS runs after such a raise. AC-5 says the same.
- *The second upload of the restored row is not within its letter.* The Description says: "This requirement accepts two duplicates only, both bounded", an interruption after a confirmed append (AC-10) and
  Android's own app backup (AC-19). AC-16 speaks of "a later backup", not of one that overlaps, so no criterion is broken. The principle "a duplicate is preferred to a
  lost message" and the rulings cover it. It needs a dated note (section 6).

**"No worse than today" is not exact.** Today the forward query reads the watermark again, after the restore has raised it. From now on it starts at the lower value of the run. Two outcomes are therefore new:

1. **A restored row dated above the run's watermark can be uploaded once.** The bug names this price under item 4 and the story under "What stays". It was accepted knowingly; only the words "no worse than today" are wrong for it.
2. **A new SMS can be lost, with a per-run limit. No document names this.** Restored rows above the run's watermark fill the `LIMIT` and are then dropped, so the new
   SMS behind them is not selected. If the restore then raises the watermark by six hours or more past that SMS, no later run finds it. Today's code uploads it in this order of events. It needs a limit, as many restored
   rows as the limit leaves between the first reading and the forward query, and the large raise. AC-5 excuses the end result, but it is a step back on the point this story is about.

**Decision asked of the orchestrator:** take S-1 of the depth report as an amendment (recommended), or accept outcome 2 in the story's note. In both cases replace "no worse than today" there by:

> rare, and needing a restore's write within milliseconds of a backup's readings. One part is new: because a run now keeps its first watermark, a restored row above it can be uploaded once.

## 6. Hand-over: REQ-MODERNIZATION-020 (by change record, after this story)

Nothing the plan builds breaks a criterion. AC-7, 8, 12, 14, 17, 18, 20, 22, 23 and 24 are kept. AC-6 asks for "the same per-run item limit semantics", and the limit still counts uploaded or examined unrecorded rows only. These phrases need a note:

| Phrase | Why |
|--------|-----|
| Description: "accepts two duplicates only" | Rulings 89 and 139, and "What stays", accept further ones |
| AC-15: "nothing left from earlier backups suppresses any SMS" | A Reset during a running backup (ruling 119, Q-3) |
| AC-21: "The extra SMS rows that a backup examines beyond today's are limited to rows dated within W below the watermark" | In item 10's state the forward query has no `LIMIT`, so the provider may return more rows above the watermark. The evidence clause (no row dated W or more below) is still met. The plan's section 12 calls AC-21 "kept"; that is true of the evidence clause only |

Proposed note:

> **Overlapping operations (rulings 89, 119 and 139).** Besides the two duplicates named in the Description, these are accepted, once per SMS: a restored SMS when a backup runs at the same
> moment as the restore, or when a first restore on a phone without a watermark was cut off before it raised the watermark; and an SMS that two backups running at the same time have both
> selected. AC-15 describes a Reset while no backup is running. In AC-21, rows above the watermark that are already recorded, and further rows the provider
> returns in that state, are not counted: the app stops reading at the per-run limit.

## 7. Hand-over: DES-MODERNIZATION-014, D14

**The plan's quotations.** All exist where the plan says: lines 1322-1323, 1328-1330, 1332, 1335 ("Answer."), 1412, 1448, 1457 and 1458. (The story and the bug cite
1407, 1443 and 1452; the lines have moved since.)

**The new wording is true of the end state,** with one correction. In item 1 the new text replaces the rest of the cell, and with it a condition that must stay. **Add at the end of the wording for line 1457:**

> "In both cases every code message from an earlier run or case is accounted for (backed up, or recorded as not visible by T0 + 6 h), and t is compared with the code row's `date` where the shell lists the row at M4."

Without it, a message left over from an earlier case could give either line.

**Further sentences the hand-over misses:**

| Line | Sentence | What is wrong | Proposed |
|------|----------|---------------|----------|
| 1320-1321 | "The argument is `getMaxSyncedDate(SMS)`, sorted by `date` with an optional `LIMIT`" | False after this story once a watermark exists | "From U-084 on, a run reads the watermark, the marker and the record once, together, under the record's lock, and both queries use that watermark. While the record holds an entry above it the forward query has no `LIMIT`; the per-run limit is applied to the rows left after filtering." |
| 251 (A5) | "A message whose provider `date` is at or below the SMS watermark is never selected again … verified (code)" | False since U-070 | "Before U-070. Since then it is selected if it is less than six hours below the watermark and not in the record." |
| 89-91 | "the watermark only moves forward. A withheld message that keeps its original date is therefore skipped for ever" | The conclusion is false since U-070 | "(before U-070)" |
| 1332-1333 | "The watermark only moves back if the user clears the sync data" | Until this story a restore could lower it; Skip can also set a lower date | Covered by the plan's dated sentence above "What the code does, verified" |
| 1459 | "Gap not ruled out": `nothing to backup` "fits both a skip by the watermark and a delay longer than the check time" | On a build with the look-back it no longer means a skip | "On a build with U-070, `nothing to backup` at M5 means that the app did not see the message yet, or that its query failed (U-082)." |
| 1472-1475, "After the fix" | `backedUp=1`, then nothing | Still true, but weaker than it can be | "From U-084 on, `append confirmed for SMS dated <t>, watermark stays at <w>` shows that the look-back found it." |

The restore's raise under the lock is in the plan's text ("from U-084 on compared and written under the record's lock"). M3 and condition (iii) stay true.

**Timing.** I6 expects no change under designs and requirements since `START`. None of these texts may be committed or left in the working tree between the story's start and its commit.

## 8. Observations for the orchestrator

- **O-1.** The story cites "decision appendix, Record 41" for ruling 139. In the working tree the appendix ends with Record 40 (ruling 138). Add Record 41 before I0.
- **O-2.** BUG-031, item 12 cites "`plan.md`, section 10" for the observation. It stands at the end of section 9.
- **O-3.** Story U-082 says of BUG-031 "It closes with U-084", and story U-081 hands its test comments to U-084. A dated pointer to U-085 in U-085's text is enough.
- **O-4.** The unlocked first-run marker of -1 stays, as the story wants. If a restore raises the watermark between that check and its write, the watermark ends at -1 and the restored SMS can be uploaded by the next
  backup. The bug lists it under "Observations outside this bug", and no story carries it. U-085 or a decision to leave it would close the point.

## Overall Verdict

**Verdict:** PASS

**Rationale:** Every criterion has evidence that can fail. Item 8 is fixed exactly as ruled, and the split leaves no item twice or nowhere. The departures from the story's words are
covered by its note, except the sentence for QA (section 3). The requirement and the design need notes, not a different plan.

**Iteration:** 1

## Not verified

- That the code compiles, and any test result. The failing sets were read, not run.
- The start and end blobs of `RW` and `BW`: I did not apply U-081's and U-083's edits. On the `HEAD` texts of both files each old text of this plan occurs once.
- Outcome 2 of section 5 was followed in the code and seen in my model. It was not run as a test.
- Ruling 139 was read in the story and the bug only, because Record 41 is not in the appendix yet.
- The appendix as a whole, and the other approved requirements and designs in full.

## Phase Completion Report
---
story_id: "U-084"
phase: "plan-gate/contract-verification"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-084/contract-verification.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
---
