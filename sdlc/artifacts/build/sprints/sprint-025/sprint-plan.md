---
status: active
artifact_type: sprint-plan
execution_mode: parallel
id: sprint-025
sprint: '025'
updated_at: '2026-11-21T13:12:34.179Z'
---

# Sprint Plan: Sprint 025

## Goals
- Make a cancelled backup or restore end as cancelled, not as an error line and a failure result, by deciding on the state of the running coroutine's job, and stop the cancel collector warning on every normal finish (U-074, the fix for BUG-024).
- Make an SMS row with a binary value in its address or body no longer stop every backup; the row is backed up once with the text "[BLOB]", as before U-070 (U-079, the early fix for item 1 of BUG-031).
- Move the build toolchain, the test tooling and the CI action versions to the latest stable release of each, one component per verified increment, with the compatibility reading recorded and every gate unchanged (U-071, story S2 of DES-MODERNIZATION-014, REQ-MODERNIZATION-015).
- Raise compileSdkVersion from 35 to 37, build only, targetSdk stays 35 (U-072, story S3, REQ-MODERNIZATION-017).
- Keep the regular backup registered across a phone restart, re-register it where an earlier build left a one-time entry in its place, and make the regular schedule "Never" schedule nothing (U-076, the fix for BUG-027 and BUG-026, scheduler contract v4, CR-017).
- Remove the SMS-received receiver that never gets the system broadcast, so that the content trigger is the one incoming path in the code as in the contract (U-077, CR-017).
- Correct the incoming-schedule help text and the README so that they no longer promise a backup after the configured delay (U-078, text only, the fix for BUG-025).
- Never refuse a backup or restore at its start, and apply the 300-second retry cap only where a run asks for a retry (U-081, the fix for BUG-030).
- Make switching auto backup off cancel the automatic backups that are waiting and let one that is running finish (U-083, the product owner's decision of 2026-12-22).
- Stop taking a failed SMS query for "no SMS", make Skip fail cleanly when it cannot read the phone's messages, and close every cursor the look-back opens (U-082, BUG-031, first part).
- Make a restore or a Reset that overlaps a backup lose no late SMS, lower no watermark and select no row twice, and make the look-back's log line and comments true (U-084, BUG-031, second part).
- Bring the Hilt component back to its fast-init form, after a build has confirmed or refuted the cause, with nothing else in the build moved (U-087, BUG-037).
- Make backups wait for one another, so that two backups never read, choose and upload at the same time (U-086, BUG-032, item 2).
- Make the screen say what a finished backup did: the number of items backed up, or that the per-run limit was reached, and "no items" only when nothing was uploaded (BUG-045).
- Make an upload that the mail server refuses count as a failed upload, so that the message is not counted, the watermark does not pass it and a later backup sends it again (BUG-051).
- Stop taking a read of the phone's SMS that ends early for a complete one, get a first backup with a per-run limit past SMS it cannot convert, and keep the first-run marker from overwriting a restore's watermark (U-085, BUG-031, third part; closes BUG-031).
- Make a backup that hangs in a network call give its turn back within a bounded time, so that later backups run without the app having to be ended (BUG-049).
- Make a message the mail server refuses hold back only messages of its own kind, never skipped, and after a manual backup stop at once and show the server's reason (U-088, the follow-up of BUG-051, first part).
- Tell the owner by one notification when automatic backups have failed for about a day, counted from the first failure (U-089, the follow-up of BUG-051, second part).
- Raise the runtime libraries to latest stable, one family at a time, and show that backup, restore, scheduling and the default-SMS role behave as before (U-073, story S4, REQ-MODERNIZATION-016).
- This follows the product owner's goal "get the app completed" and the order ruled in Records 15 to 18 of the decision appendix of `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md`: BUG-024's fix after U-070 and before the toolchain story, then U-071, U-072, U-073.

## Revision, 2026-11-21

BUG-029 (every automatic backup that starts off screen fails on Android 12 and later) is fixed by story U-075, which the orchestrator's ruling 60 (decision appendix Record 21) places directly after U-070 and before U-074. U-075 is now wave 4 of sprint 024. Effects on this sprint:

- **Sprint 025 now starts after U-075 (sprint 024, wave 4) is done**, not after U-070. The start condition below is read with "U-075" in place of "U-070" as the last story of sprint 024. U-074's and U-071's dependencies on U-070 are met earlier than that; the sprint as a whole waits for U-075.
- **U-074's plan must list the new helper's catch as "left on purpose".** U-075 adds one `catch (e: IllegalStateException)` in `WorkerForeground.kt` (rethrows a `CancellationException` first, continues only on `ForegroundServiceStartNotAllowedException`). U-074's search for catch sites (its IC-1) will find it; it is "left on purpose" (U-075 IC-2, hand-over H-1 to the orchestrator). U-074's story file is not edited by this revision.
- The story files of this sprint were not moved or edited by this revision. (The three follow-on stories expected here were written and are placed by Revision 2 below.)

## Revision 2, 2026-11-21

The three stories expected in the first revision are written and `planned`. By ruling 75 (decision appendix Record 23) they run in this sprint in the order U-076, U-077, U-078, after U-072 and before U-073, each after U-075 (sprint 024, wave 4) and U-074.

- **U-076** fixes BUG-026 and BUG-027 against the scheduler contract at v4 (change record CR-017, `implemented`). Dependencies: U-072, U-075. It edits the scheduler (`WorkManagerScheduler.kt`, the `BackupScheduler.java` javadoc, `BootReceiver`) and adds tests.
- **U-077** removes `SmsBroadcastReceiver` (product owner's decision; CR-017). Dependencies: U-075, U-076. It edits `App.java`, the manifest and the `BackupScheduler.java` javadoc, and deletes one class and its test file (4 tests).
- **U-078** is text only (BUG-025): one string in `values/strings.xml`, 24 translated copies removed, one README paragraph. Dependencies: U-075, U-077 (order).
- **Waves.** The new serial order is U-074, U-071, U-072, U-076, U-077, U-078, U-073, one story per wave. Waves 1 to 3 (U-074, U-071, U-072) keep their numbers; U-076, U-077 and U-078 are waves 4, 5 and 6; U-073 is renumbered from wave 4 to wave 7 and now depends on U-078 in the execution plan.
- **U-074** gets U-075 in its `dependencies` frontmatter: U-075's helper adds a catch that U-074's catch-site search finds, and U-075's plan hands it over as "left on purpose".
- **Start condition** stays "U-075 done" (sprint 024, wave 4).
- **Planning fact: gate run time.** Since story U-070 a full gate run takes about 10 minutes (one slow test class, the 200-backup test, about five and a half minutes by itself). This lengthens every gate run of the seven stories and so the duration of the sprint; give every Gradle call a timeout to match.

## Revision 3, 2026-12-22

- **U-079 added as wave 2** (ruling 92): the early fix for item 1 of BUG-031, a regression of U-070 (very rare: a binary value in an SMS row stops every backup). One production file (`preferences/SmsBackupWindow.java`), a new test fixture file and tests. It runs after U-074 and before the toolchain story U-071. Dependency: U-074 (order only). The new serial order is U-074, U-079, U-071, U-072, U-076, U-077, U-078, U-073; U-079 is wave 2 and every later story moves down by one wave (see the wave table). The execution plan encodes the same order.
- **Start condition changed:** the sprint now starts after **U-080 is done** (sprint 024, wave 5), not after U-075. U-080 (ruling 97, the owner's decision of 2026-12-22) makes U-070's 200-backup test cheaper and runs directly after U-075 and before U-074.
- **The order, not a frontmatter edit, carries the new sequence.** U-071's story file is in planning state with a plan through its gates; its `dependencies` stay as they are, and no other story's frontmatter is changed by this revision.
- **Expected, not planned (no IDs, no waves assigned):** stories still to be written before U-073: one that cancels waiting automatic backups when auto backup is switched off (the owner's decision of 2026-12-22); one for BUG-030 (the retry cap); the second story for BUG-031 (its items 2 to 8). The change record that takes the scheduler contract to v5 is to be closed before U-073 is planned. A later revision places them.
- The Revision 2 paragraphs below stay as written; where they name a wave or "U-075 done", this revision supersedes them.

## Revision 8, 2026-12-24

The follow-up of BUG-051 is added as two stories, by the product owner's decisions PO-U to PO-Y of 2026-12-24 (decision appendix, Records 88 and 90) and the orchestrator's rulings 195 (Record 90) and 196 (Record 91). Both stories were written and reviewed the same day (`review-stories-U-088-U-089.md`). Fifteen of the eighteen work items of Revision 7 are `done`, BUG-051 the latest; U-085, BUG-049 and U-073 are `planned`.

- **U-088, wave 18 (PO-U, PO-X, PO-W):** a message the mail server refuses holds back only its own kind and is never skipped; a manual backup that is refused does not retry and the screen gives the server's reason; a refusal already known is not retried quickly. Priority and complexity medium. It works in `service/BackupWorker.kt`, the mail transport's port and adapter, the vendored mail module (a small change), and the screen's failed state and strings. Dependencies: BUG-051, U-086, U-085, BUG-049.
- **U-089, wave 19 (PO-V, PO-Y):** one notification when automatic backups have failed for about a day, counted from the first failure. Priority and complexity medium. It builds on U-088's outcome of an attempt (U-088's IC-5) and stops if that has another shape. Dependencies: U-088, U-083, U-086.
- **Two stories, not one (ruling 195).** The owner's "this sprint, before U-073" (PO-W) is met by both being here.
- **U-073 moves from wave 18 to wave 20** and depends on U-089 (order only). It stays last, because it raises the libraries under everything.
- **New order:** U-074, U-079, U-071, U-072, U-076, U-077, U-078, U-081, U-083, U-082, U-084, U-087, U-086, BUG-045, BUG-051, U-085, BUG-049, U-088, U-089, U-073: twenty work items in twenty waves, strictly serial. Waves 1 to 17 are unchanged.
- **The stories' files** are moved into the sprint directory, get the field `sprint: '025'` and the status `planned`; their text is not changed. Each names the other by its old path under `sdlc/artifacts/stories/` (U-088 under "Out of scope", U-089 under "Supporting Documentation"); the files are now beside each other in the sprint directory.
- **Change records to expect (facts for the two planners, not a gate block).** Each story's "For the change record" names the sentences of approved contracts to be changed **before its plan gates**, as CR-021 came before BUG-051's; a build does not start until that record is `implemented`. U-088: CNTR-MODERNIZATION-007 (a new exception subtype, Rule 6's known gaps, the example; the next free version), CNTR-MODERNIZATION-004 (to version 7), CNTR-MODERNIZATION-006 (stays version 1, amended in place), and rows in DES-MODERNIZATION-009 and DES-MODERNIZATION-005. U-089: CNTR-MODERNIZATION-004 (the version after U-088's), CNTR-MODERNIZATION-005 (a clause changed in place) and a row in DES-MODERNIZATION-005.
- **For U-088's planner:** its start condition 5 asks that BUG-049 has closed the pooled mail connections at the end of a run, and it stops for a ruling otherwise. BUG-049's record has this in a note ("Connections are not closed at the end of a run"), not in an acceptance criterion: BUG-049's planner should say whether it is built.
- **For U-085's planner:** the product owner's decisions PO-Z and PO-AA (Record 90) settle its scope concerns SC-4 and SC-5: the restore gap is stated in the code's comment and on the owner's list and the advice to back up before a restore stands; a Reset during a running backup stays as it is. U-085 needs no answer of the owner any more before it is planned.
- **For U-073:** its start condition SC-5a and its Verification step 1 still give an older order. The correction that Revision 7 names now has to add BUG-051, BUG-049, U-088 and U-089, before U-073 is planned. U-088 (hand-over 3) and U-089 (hand-over 6) also hand points to it. Its story file is not edited by this revision.
- **Device steps** are run again (Record 85), with `df /data` read first. They stay inside the owner's allowance (ruling 196): no permission is taken away and nothing is written into the app's data from outside; where no way exists, the step is "not run" with the reason. U-088 says the refusal itself cannot be shown on the device, and Record 91 expects that U-089's notification will not be seen there.
- **Open to the product owner, none blocking:** the working assumptions listed in U-088 and in U-089, and whether BUG-052 comes right after these two stories.
- **Expected, not planned (no waves assigned; no IDs for what is still to be written):**
  - **BUG-052** (low; new, raised when BUG-051 was closed): an MMS or call-log entry with the same date as the last stored one is never backed up. Both new stories hand it over as "right after these two stories, if the owner agrees". It is not placed; the owner has not been asked.
  - **BUG-053** (low; new): an MMS whose addresses cannot be read is skipped, and a missing attachment is uploaded empty. Not placed.
  - **BUG-039, item 10:** the coverage gate counts test code. A work item of its own if the owner wants the gate corrected before U-073; not placed.
  - **BUG-050** (low) and **the later story on what the main screen shows** (PO-P), as in Revision 7; U-088 and U-089 hand further points to that story.
  - **A small story for BUG-035, item 2,** after U-085 (ruling 184).
  - **Stories for the other open bug records,** except where a story of this sprint or a line above covers them: BUG-018, BUG-032 (item 2 is answered by U-086; the notification question of item 4 by U-089), BUG-033, BUG-034, BUG-035, BUG-036, BUG-038, BUG-039, BUG-040, BUG-041, BUG-042, BUG-043, BUG-044, BUG-046 and BUG-047, all still `ready`.
  - **BUG-048** (low; Record 76): not placed.
  - **BUG-031** is `ready` and closes with U-085.
  - The later targetSdk 37 story and the mail-library migration stay outside this sprint.
- **BUG-051's AC-5, second half,** is met when U-088 and U-089 have both closed.
- **What this revision supersedes in Revision 7:** the wave of U-073 (18), its order line and the count of eighteen work items; BUG-051 as a work item still to be built (it is `done`); the list of expected work, which the list above replaces; the order U-085, BUG-049, U-073. The earlier revision paragraphs and notes stay as written.

## Revision 7, 2026-12-24

Two bug records are added as work items of their own, by the product owner's decisions PO-R and PO-S of 2026-12-24 (decision appendix, Record 84; BUG-051 is described in Record 83, and BUG-049 was raised in Record 80, when U-086 was closed). Fourteen of the sixteen work items of the sprint are `done`, BUG-045 the latest; U-085 and U-073 are `planned`.

- **BUG-051, wave 15 (PO-R, "Next, before U-085"):** a message the mail server refuses is counted as backed up, the watermark moves past it, and it is never sent again. High severity. It is built through the story-build pipeline like a story, against its own acceptance criteria (AC-1 to AC-7, IC-1, IC-2). It depends on BUG-045 by order only.
- **U-085 moves from wave 15 to wave 16** and depends on BUG-051 by order only. BUG-051 may change `service/BackupWorker.kt` (only if its AC-5 needs it), and U-085 works in the same worker and in the look-back: its start blobs and line references are to be read again after BUG-051. **BUG-031 still closes with U-085.**
- **BUG-049, wave 17 (PO-S, "This sprint, before U-073"):** one hung network call stops all later backups until the app's process ends. Medium severity; a work item of its own, not together with BUG-051. Its criteria are AC-1 to AC-5 and IC-1. It depends on U-085 by order only: both change `BackupWorker.kt`.
- **U-073 moves from wave 16 to wave 18** and depends on BUG-049 by order only. It stays last, because it raises the libraries under everything, among them kotlinx-coroutines and WorkManager, on which U-086's lock and the finished counts of BUG-045 rest.
- **New order:** U-074, U-079, U-071, U-072, U-076, U-077, U-078, U-081, U-083, U-082, U-084, U-087, U-086, BUG-045, BUG-051, U-085, BUG-049, U-073: eighteen work items in eighteen waves, strictly serial. Waves 1 to 14 are unchanged.
- **The order, not a frontmatter edit, carries the sequence.** Both records have `dependencies: []` and `parallel_eligible: true`. This revision moves them into the sprint directory, adds the field `sprint: '025'`, sets their status to `planned` and changes none of their text. Where their Notes say the owner has not yet said when they are to be fixed, PO-R and PO-S supersede that.
- **For BUG-049's planner:** the record's line references are at the commit that closes U-086. Up to `1a22f911` no commit since then has changed `BackupWorker.kt` or the vendored module (BUG-045 changed `MainViewModel.kt` only), but BUG-051 (in `ImapFolder.appendMessages`) and U-085 run before it: read the lines again.
- **Change records to expect (facts for the two planners, not a gate block):** BUG-051's IC-2 asks for the port's contract for `appendMessages` in an approved contract, if one describes the port. CNTR-MODERNIZATION-007 (`approved`) does, and gives the operation a `void` return where the code returns a `long`. BUG-049's AC-5 asks for a change record that corrects the accepted limit in CNTR-MODERNIZATION-004, Rule 9 (and the wording of U-086's limit 1).
- **For U-073:** its start condition SC-5a and its Verification step 1 give the order as ending in BUG-045, U-085, U-073. They are due for a correction that adds BUG-051 and BUG-049, before U-073 is planned. Its story file is not edited by this revision.
- **Device steps (PO-T):** the virtual device has no room for an install, and the owner frees its storage themselves. Until the owner says the device has room, device criteria are recorded "not run" with that reason. BUG-051 and BUG-049 each say that a device check of the defect is not possible without a server that misbehaves on purpose. **Superseded the same day (Record 85):** the owner allowed the orchestrator to fix the device; its storage was freed (1.3 GB available) and the two waiting device checks (U-086's waiting state, BUG-045's AC-6) were run and observed. Device criteria are run again from here on, with `df /data` read first.
- **Expected, not planned (no waves assigned; no IDs for what is still to be written):**
  - **BUG-050** (low; raised on 2026-12-24 when BUG-045 was closed): six status texts that still show fixed or misleading numbers. It belongs with the later story on what the main screen shows.
  - **The later story on what the main screen shows** (the owner's decision PO-P): the screen shows any running backup, and a Restore cannot start until it has finished. Its points are collected in Record 80; Record 83 adds BUG-050.
  - **A small story for BUG-035, item 2,** after U-085 (ruling 184).
  - **Stories for the other open bug records,** except where a story of this sprint or a line above covers them: BUG-018 (restore reports a failure after the thread refresh; still `ready`, and left out of Revision 6's list by oversight), BUG-032 (item 2 is answered by U-086), BUG-033, BUG-034, BUG-035, BUG-036, BUG-038, BUG-039, BUG-040, BUG-041, BUG-042, BUG-043, BUG-044, BUG-046 and BUG-047, all still `ready`. What Revision 5 says they wait for was not examined again, with the exceptions Revision 6 names.
  - **BUG-048** (low; Record 76): not placed.
  - **BUG-031** is `ready` and closes with U-085.
  - The later targetSdk 37 story and the mail-library migration stay outside this sprint.
- **What this revision supersedes in Revision 6:** the waves of U-085 (15) and U-073 (16), its order line and the count of sixteen work items; BUG-049 as not placed; BUG-045 as a work item still to be built (it is `done`); Revision 6's note on the device step, which PO-T now governs. The earlier revision paragraphs and notes stay as written.

## Revision 6, 2026-12-24

One bug record is added as a work item of its own before the two stories that are still planned, by the product owner's decision PO-Q of 2026-12-24 ("Right after U-086"; decision appendix, Records 77 and 80). Thirteen of the fifteen stories of the sprint are `done`, U-086 the latest; U-085 and U-073 are `planned`.

- **BUG-045, wave 14:** after a finished backup the screen always says "There were no items to backup", also when items were uploaded. It is built through the story-build pipeline like a story, against its own acceptance criteria (AC-1 to AC-7, IC-1). It depends on U-086 by order only.
- **U-085 moves from wave 14 to wave 15** and depends on BUG-045 by order only: it does not touch `MainViewModel.kt`, and one work item is built at a time. **BUG-031 still closes with U-085.**
- **U-073 moves from wave 15 to wave 16** and depends on U-085, as before. It stays last.
- **New order:** U-074, U-079, U-071, U-072, U-076, U-077, U-078, U-081, U-083, U-082, U-084, U-087, U-086, BUG-045, U-085, U-073: sixteen work items in sixteen waves, strictly serial. Waves 1 to 13 are unchanged.
- **The order, not a frontmatter edit, carries the sequence.** The bug record has `dependencies: []` and `parallel_eligible: true`; this revision moves it into the sprint directory, sets its status to `planned` and changes none of its text.
- **For BUG-045's planner:** U-086 changed code next to the lines the record names. At `4ba54bdb`, against the record's own commit: in `activity/MainViewModel.kt` the backup mapping the record names is where it was (`:245-248`), and only the lines below `:271` moved, by one; in `activity/StatusPreference.java` `finishedBackup` moved from `:338` to `:344`; in `service/BackupWorker.kt` the result data with the two counts is now at `:419-430` (the record says `:376-386`). `BackupWorker` now also returns `Result.success()` without data where a run ends because auto backup is off (`:134`, `:188`), a case that falls under AC-4. The running mapping now handles U-086's waiting state, which AC-5 covers (CR-020).
- **Device step (AC-6):** U-086's device check was not run, because the virtual device had too little free storage (Record 80). If that has not changed, AC-6 is recorded "not run" with the reason.
- **Expected, not planned (no waves assigned; no IDs for what is still to be written):**
  - **BUG-049** (medium): a backup whose thread is blocked in a network call keeps the turn of U-086's lock until the app's process ends. Raised on 2026-12-24 from U-086's security review. When it is fixed is the product owner's to say; it is not placed.
  - **The later story on what the main screen shows** (the owner's decision PO-P): the screen shows any running backup, and a Restore cannot start until it has finished. Its points are collected in Record 80.
  - **A small story for BUG-035, item 2,** after U-085 (ruling 184).
  - **Stories for the other open bug records,** except where a story of this sprint or a line above covers them. Those Revision 5 lists that are still `ready` are BUG-032 (item 2 is answered by U-086), BUG-033, BUG-034, BUG-035, BUG-036, BUG-038, BUG-039, BUG-040, BUG-041, BUG-042, BUG-043, BUG-044, BUG-046 and BUG-047. What Revision 5 says they wait for was not examined again, except: BUG-032, item 4, no longer waits for BUG-045 to be placed; BUG-035, item 2, has the home named above; BUG-046 may now be planned after U-085 or with it.
  - **BUG-048** (low; raised when U-087 was closed, Record 76): not placed.
  - **BUG-031** is `ready` and closes with U-085.
  - The later targetSdk 37 story and the mail-library migration stay outside this sprint.
- **What this revision supersedes in Revision 5:** the waves of U-085 (14) and U-073 (15) and its order line; the version-6 change record as still to be written (it is CR-020, `implemented`); U-073's start condition SC-5a as due for correction (CR-020 corrected it, and it names BUG-045 in this order); the rulings needed before U-086 and U-087 (both are `done`); BUG-030's record as still `ready` (it is `done`); BUG-037 as covered by a story still to run (it is `done`); BUG-045 as not placed. The earlier revision paragraphs and notes stay as written.

## Revision 5, 2026-12-24

Three written stories are added before the last story, in the order the orchestrator set on 2026-12-24. The first eleven stories of the sprint are `done`; U-073 is the only earlier story still `planned`.

- **U-087, wave 12:** the Hilt component back in its fast-init form (BUG-037, which it closes). It has no open precondition in the plan, and it touches the build and the Hilt set-up, not the scheduler or the look-back. Its text wants it after U-072 and recommends a place before U-073 (its Scope Concern 2).
- **U-086, wave 13:** backups wait for one another (ruling 157; answers BUG-032, item 2). It needs its contract change record first; that record is written while U-087 is built.
- **U-085, wave 14:** the third part of the look-back's robustness (ruling 139). It depends on U-086, and **BUG-031 closes with it**. Revision 4's sentence that BUG-031 can be closed with U-084 is superseded.
- **New order:** U-074, U-079, U-071, U-072, U-076, U-077, U-078, U-081, U-083, U-082, U-084, U-087, U-086, U-085, U-073, strictly serial, one story per wave. Waves 1 to 11 are unchanged.
- **U-073 moves from wave 12 to wave 15** and now depends on U-085 in the execution plan. It stays last because it raises libraries under everything. Its story file is not edited by this revision; its start condition SC-5a still gives Revision 4's order and names the scheduler contract's version 5, and is due for a correction once version 6 is approved.
- **Difference from ruling 157:** that ruling and U-086's "Placement" say "right after U-084". With this order U-087 runs between the two. No dependency or start condition is broken by it: U-086's condition is that no other story is being built, and U-087 is closed before U-086 starts.
- **The order, not a frontmatter edit, carries the sequence.** The three new story files have `parallel_eligible: true`; this revision does not change it, and they run serially by this plan's waves, as in Revision 4.
- **Rulings needed before planning, as the stories say:** U-086: SC-1 (product owner), SC-2 and SC-4 (its start condition 3). U-085: SC-1 (its start condition 1). U-087: the commit rule (its SC-5) before its first commit.
- **Expected, not planned (no waves assigned; no IDs for what is still to be written):**
  - **The change record that takes the scheduler contract (CNTR-MODERNIZATION-004) to version 6** and adds a sentence to CNTR-MODERNIZATION-005. It is start condition 2 of U-086 and does not exist yet. It must be approved before U-086 is planned in detail and built.
  - **Stories for the open bug records** BUG-032 to BUG-047, all `ready`, except where a story of this sprint covers them:
    - BUG-032 (findings on automatic backups): item 2 is covered by U-086. Items 1 and 4 wait for the owner (Q-1, Q-2), and item 4 also for BUG-045; the other items wait for nothing named, except that item 7 is open only if U-074 has not covered it.
    - BUG-033 (disconnecting the account leaves automatic backups registered): waits for nothing; U-083, which it was to follow, is done.
    - BUG-034 (the Greek texts are in a folder Android does not read as Greek): waits for the owner (move the folder or delete it).
    - BUG-035 (another app can start a manual backup through the main screen; cursors left open after a token refresh): item 1 waits for the owner's answer to BUG-032, Q-1; item 2 waits for a decision at U-086's planning (taken there or a story of its own).
    - BUG-036 (a restore that loses its mail connection reports success): waits for nothing; U-081 is done. The record asks for a place before U-073's device checks if the sprint has room, otherwise the next sprint.
    - BUG-037 (the Hilt component lost its fast-init form): **covered by U-087**, no further story expected.
    - BUG-038 (development documents and code comments out of date): waits for nothing; U-072, which it was to follow, is done.
    - BUG-039 (build and test debts of U-071): several items are proposed for U-073 and are to be ruled when U-073 is planned; the first hosted CI run and the app log wait for the owner; the rest has no named story.
    - BUG-040 (the system kills the app when a restore gives the SMS role back; a leftover checkpoint skips messages): waits for the owner (Q-1, Q-2); item 2 is proposed together with BUG-036.
    - BUG-041 (an enrolled certificate pin is ignored for some server addresses; the password can reach the device log): waits for the owner (Q-1 to Q-3).
    - BUG-042 (the backup exclusions do not cover a device-to-device transfer): waits for the owner (Q-1, Q-2).
    - BUG-043 (automatic backup on, but nothing registered): waits for the owner (Q-1, Q-2) and needs a contract change record of its own. The record proposes its item 2 before or together with U-073.
    - BUG-044 (the browser sign-in has no state value and no PKCE): waits for the owner (Q-1, Q-2).
    - BUG-045 (a finished backup always shows "no items to backup"): waits for nothing; alone, or with BUG-032, item 4.
    - BUG-046 (one SMS dated in the future stops the SMS backup): waits for the owner (Q-1 to Q-3) and is to be planned after U-085 and U-086 or with one of them.
    - BUG-047 (a message skipped or repeated when a long backup reads several cursor pages): waits for no decision; its first criterion is a test that shows the mechanism. It concerns code U-085 also changes.
  - **BUG-030 and BUG-031:** BUG-030 is fixed by U-081 (`done`), but its record is still `ready`. BUG-031 is `ready` and closes with U-085.
  - The later targetSdk 37 story and the mail-library migration stay outside this sprint.
- The earlier revision paragraphs and notes stay as written; where they name a wave that moved (U-073 as wave 4, 7, 8 or 12) or list what is not planned, this revision supersedes them.

## Revision 4, 2026-12-22

Four stories are added before the last story (ruling 119). They are the stories Revision 3 listed as "expected, not planned"; the second story for BUG-031 was split into two.

- **U-081, wave 8:** the fix for BUG-030 (today the retry cap also counts runs the system merely stopped; rulings 93 and 119).
- **U-083, wave 9:** the product owner's decision of 2026-12-22 that switching auto backup off cancels waiting automatic backups while a running one finishes (ruling 82).
- **U-082, wave 10:** BUG-031, first part: items 2, 3, 9 and one row of item 7 (ruling 92).
- **U-084, wave 11:** BUG-031, second part: items 4, 5, 6, 8 and the rest of item 7 (rulings 89, 91 and 92). BUG-031 can be closed when it is done.
- **New order:** U-074, U-079, U-071, U-072, U-076, U-077, U-078, U-081, U-083, U-082, U-084, U-073, strictly serial, one story per wave. Waves 1 to 7 are unchanged.
- **U-073 moves from wave 8 to wave 12** and now depends on U-084 in the execution plan. Its story file is not edited by this revision; its text is corrected with the version-5 change record of the scheduler contract (ruling 87).
- **The order, not a frontmatter edit, carries the sequence for U-073.** The four new story files have `parallel_eligible: true` in their frontmatter; this revision does not change it, and they run serially by ruling 119 and by this plan's waves.
- **Expected, not planned (no IDs, no waves assigned):**
  - The change record that takes the scheduler contract (CNTR-MODERNIZATION-004) to version 5. It must be approved before U-081 is built (start condition 3 of U-081, and of U-083) and before U-073 is planned.
  - Stories for BUG-032, BUG-033 and BUG-034 are not planned. BUG-032 waits for two decisions of the product owner.
- The earlier revision paragraphs and notes stay as written; where they name a wave that moved (U-073 as wave 4, 7 or 8) or list the stories still to be written, this revision supersedes them.

## Start condition

Sprint 025 does not make any code change and does not run Gradle until sprint 024 is completed (U-068, U-069 and U-070 built, reviewed and closed). Planning and the plan gates of this sprint's stories (documents only) may be prepared earlier, as was done for sprint 024. U-074 depends on U-067 (done) and U-070 (sprint 024); U-071 on U-067, U-068 and, by ruling, U-069 and U-070 (its start condition SC-9); U-072 on U-071 and U-068; U-073 on U-067 to U-072.

## Stories

| Story ID | Title | Platforms | Dev Agent | Model | Assigned To | Depends On | Status | Priority |
|----------|-------|-----------|-----------|-------|-------------|------------|--------|----------|
| U-074 | Make a cancelled backup or restore end as cancelled, not as an error line and a failure result, and stop the cancel collector warning on every normal finish (fix for BUG-024) | - | developer | sonnet | (unassigned) | U-067 (done), U-070 (sprint 024) | done | medium |
| U-079 | An SMS row with a binary value in its address or body no longer stops every backup; the row is backed up once with the text "[BLOB]", as before story U-070 (item 1 of BUG-031) | - | developer | sonnet | (unassigned) | U-074 (order) | done | medium |
| U-071 | Move the build toolchain, the test tooling and the CI action versions to the latest stable release of each, one component per verified increment | - | developer | sonnet | (unassigned) | U-067 (done), U-068, U-069, U-070 (sprint 024) | done | high |
| U-072 | Raise compileSdkVersion from 35 to 37 (build only, targetSdk stays 35), lint baseline refreshed, Robolectric default kept at 29, CI installs the platform | - | developer | sonnet | (unassigned) | U-071, U-068 | done | high |
| U-076 | Keep the regular backup registered across a phone restart, re-register it where an earlier build left a one-time entry in its place, and make the regular schedule "Never" schedule nothing (fix for BUG-026 and BUG-027) | - | developer | sonnet | (unassigned) | U-072, U-075 (sprint 024) | done | high |
| U-077 | Remove the SMS-received receiver that never gets the system broadcast (the class, its manifest entry, its enable/disable in App, its test and its javadoc mention), keep RECEIVE_SMS and the default-SMS receiver | - | developer | sonnet | (unassigned) | U-075 (sprint 024), U-076 | done | medium |
| U-078 | Correct the Incoming schedule help text and the README so that they no longer promise a backup after the configured delay, and remove the 24 translations of the changed string (text only, fix for BUG-025) | - | developer | sonnet | (unassigned) | U-075 (sprint 024), U-077 | done | medium |
| U-081 | A backup or restore is never refused at its start; the 300-second retry cap is applied only where a run asks for a retry (fix for BUG-030) | - | developer | sonnet | (unassigned) | U-074, U-075 (sprint 024), U-078 | done | medium |
| U-083 | Switching auto backup off cancels the automatic backups that are waiting and lets one that is running finish | - | developer | sonnet | (unassigned) | U-074, U-076, U-077, U-078, U-081 | done | medium |
| U-082 | A failed SMS query is no longer taken for "no SMS", Skip fails cleanly when it cannot read the phone's messages, and the look-back closes every cursor it opens (BUG-031, first part) | - | developer | sonnet | (unassigned) | U-078, U-079, U-081, U-083 | done | medium |
| U-084 | A restore or a Reset that overlaps a backup no longer loses a late SMS, lowers the SMS watermark or selects a row twice, and the look-back's log line and comments are true (BUG-031, second part) | - | developer | sonnet | (unassigned) | U-074, U-079, U-081, U-082, U-083 | done | medium |
| U-087 | The Hilt component is back in its fast-init form: the cause confirmed or refuted by a build, the Java compile block of app/build.gradle made lazy, and nothing else in the build moved | - | developer | sonnet | (unassigned) | U-071, U-072, U-084 (order) | done | medium |
| U-086 | Backups wait for one another, so that two backups never read, choose and upload at the same time | - | developer | sonnet | (unassigned) | U-074, U-081, U-082, U-083, U-084, U-087 (order) | done | medium |
| BUG-045 | After a finished backup the screen always says "There were no items to backup", also when items were uploaded | - | developer | sonnet | (unassigned) | U-086 (order) | done | medium |
| BUG-051 | A message the mail server refuses is counted as backed up, the watermark moves past it, and it is never sent again | - | developer | sonnet | (unassigned) | BUG-045 (order) | done | high |
| U-085 | A read of the phone's SMS that ends early is no longer taken for a complete one, a first backup with a per-run limit always gets going, and the first-run marker no longer overwrites a restore's watermark | - | developer | sonnet | (unassigned) | U-081, U-082, U-084, U-086, BUG-045, BUG-051 (order) | in-progress | medium |
| BUG-049 | One hung network call stops all later backups until the app's process ends | - | developer | sonnet | (unassigned) | U-085 (order) | planned | medium |
| U-088 | A message the mail server refuses holds back only its own kind, and the screen gives the server's reason | - | developer | sonnet | (unassigned) | BUG-051, U-086, U-085, BUG-049 (order) | planned | medium |
| U-089 | The owner is told, by one notification, when automatic backups have failed for about a day | - | developer | sonnet | (unassigned) | U-088, U-083, U-086 (order) | planned | medium |
| U-073 | Raise the runtime libraries to latest stable one family at a time; confirm security-crypto, JUnit and jutf7 unchanged | - | developer | sonnet | (unassigned) | U-067 to U-072, U-074 to U-084, U-085, BUG-049, U-089 (order) | planned | medium |

## Execution Waves

| Wave | Stories | Dev Agent(s) | Can Parallel? | Gate |
|------|---------|--------------|---------------|------|
| 1 | U-074 | developer | No (single story) | wave-gate |
| 2 | U-079 | developer | No (single story) | wave-gate |
| 3 | U-071 | developer | No (single story) | wave-gate |
| 4 | U-072 | developer | No (single story) | wave-gate |
| 5 | U-076 | developer | No (single story) | wave-gate |
| 6 | U-077 | developer | No (single story) | wave-gate |
| 7 | U-078 | developer | No (single story) | wave-gate |
| 8 | U-081 | developer | No (single story) | wave-gate |
| 9 | U-083 | developer | No (single story) | wave-gate |
| 10 | U-082 | developer | No (single story) | wave-gate |
| 11 | U-084 | developer | No (single story) | wave-gate |
| 12 | U-087 | developer | No (single story) | wave-gate |
| 13 | U-086 | developer | No (single story) | wave-gate |
| 14 | BUG-045 | developer | No (single story) | wave-gate |
| 15 | BUG-051 | developer | No (single story) | wave-gate |
| 16 | U-085 | developer | No (single story) | wave-gate |
| 17 | BUG-049 | developer | No (single story) | wave-gate |
| 18 | U-088 | developer | No (single story) | wave-gate |
| 19 | U-089 | developer | No (single story) | wave-gate |
| 20 | U-073 | developer | No (single story) | wave-gate |

## Dependency Graph & Wave Assignment

- **Revision 8, 2026-12-24:** the order is now U-074 (wave 1) -> U-079 (2) -> U-071 (3) -> U-072 (4) -> U-076 (5) -> U-077 (6) -> U-078 (7) -> U-081 (8) -> U-083 (9) -> U-082 (10) -> U-084 (11) -> U-087 (12) -> U-086 (13) -> BUG-045 (14) -> BUG-051 (15) -> U-085 (16) -> BUG-049 (17) -> U-088 (18) -> U-089 (19) -> U-073 (20). In the execution plan U-088 depends on BUG-049, U-089 on U-088 and U-073 on U-089 (order only). Every dependency in the two new stories' frontmatter (U-088: BUG-051, U-086, U-085, BUG-049; U-089: U-088, U-083, U-086) points to an earlier wave, so there is no cycle. The wave numbers in the earlier notes below are superseded by this line.
- **Revision 7, 2026-12-24:** the order is now U-074 (wave 1) -> U-079 (2) -> U-071 (3) -> U-072 (4) -> U-076 (5) -> U-077 (6) -> U-078 (7) -> U-081 (8) -> U-083 (9) -> U-082 (10) -> U-084 (11) -> U-087 (12) -> U-086 (13) -> BUG-045 (14) -> BUG-051 (15) -> U-085 (16) -> BUG-049 (17) -> U-073 (18). In the execution plan BUG-051 depends on BUG-045, U-085 on BUG-051, BUG-049 on U-085 and U-073 on BUG-049 (all four order only). Neither bug record has a dependency in its frontmatter, so there is no cycle. The wave numbers in the earlier notes below are superseded by this line.
- **Revision 6, 2026-12-24:** the order is now U-074 (wave 1) -> U-079 (2) -> U-071 (3) -> U-072 (4) -> U-076 (5) -> U-077 (6) -> U-078 (7) -> U-081 (8) -> U-083 (9) -> U-082 (10) -> U-084 (11) -> U-087 (12) -> U-086 (13) -> BUG-045 (14) -> U-085 (15) -> U-073 (16). In the execution plan BUG-045 depends on U-086 (order only), U-085 on BUG-045 (order only) and U-073 on U-085 (order only). BUG-045 has no dependency in its frontmatter, so there is no cycle. The wave numbers in the earlier notes below are superseded by this line.
- **Revision 5, 2026-12-24:** the order is now U-074 (wave 1) -> U-079 (2) -> U-071 (3) -> U-072 (4) -> U-076 (5) -> U-077 (6) -> U-078 (7) -> U-081 (8) -> U-083 (9) -> U-082 (10) -> U-084 (11) -> U-087 (12) -> U-086 (13) -> U-085 (14) -> U-073 (15). In the execution plan U-087 depends on U-084 (order only), U-086 on U-087 (order only), U-085 on U-086 and U-073 on U-085 (order only). Every in-sprint dependency in the three new stories' frontmatter points to an earlier wave, so there is no cycle. The wave numbers in the earlier notes below are superseded by this line.
- **Revision 4, 2026-12-22:** the order is now U-074 (wave 1) -> U-079 (2) -> U-071 (3) -> U-072 (4) -> U-076 (5) -> U-077 (6) -> U-078 (7) -> U-081 (8) -> U-083 (9) -> U-082 (10) -> U-084 (11) -> U-073 (12). In the execution plan U-081 depends on U-078, U-083 on U-081, U-082 on U-083, U-084 on U-082 and U-073 on U-084; every in-sprint dependency in the four new stories' frontmatter points to an earlier wave, so there is no cycle. The wave numbers in the earlier notes below are superseded by this line.
- **Revision 3, 2026-12-22:** the order is now U-074 (wave 1) -> U-079 (2) -> U-071 (3) -> U-072 (4) -> U-076 (5) -> U-077 (6) -> U-078 (7) -> U-073 (8). U-079 depends on U-074 (order only); U-071 follows U-079 by ruling 92, not by a frontmatter dependency. All eight stories have `parallel_eligible: false`. The wave numbers in the earlier notes below (Revision 2 and the original paragraph) are superseded by this line.
- **Revision 2, 2026-11-21:** the order is now U-074 (wave 1) -> U-071 (2) -> U-072 (3) -> U-076 (4) -> U-077 (5) -> U-078 (6) -> U-073 (7). U-076 depends on U-072 and U-075 (sprint 024); U-077 on U-075 and U-076; U-078 on U-075 and U-077 (order); U-073 moves from wave 4 to wave 7. All seven stories have `parallel_eligible: false`. The paragraph below describes the original four-story order; read its "wave 4" for U-073 as wave 7.
- U-074 depends on U-067 (done) and U-070 (sprint 024, external, a start condition of the sprint), so it has no in-sprint dependency and is wave 1. By ruling (Records 15 to 18) it also runs before the toolchain story. U-071 depends on U-067, U-068, U-069 and U-070, all outside this sprint; it is wave 2 by ruling (not by dependency). U-072 depends on U-071 and U-068, so wave 3. U-073 depends on U-067 to U-072, so wave 4. The chain is strictly serial: U-074 -> U-071 -> U-072 -> U-073 (the execution plan encodes each step as depending on the previous). All four stories have `parallel_eligible: false`.
- No circular dependencies.
- Contract gate (Revision 8): U-088 lists CNTR-MODERNIZATION-007, CNTR-MODERNIZATION-004 and CNTR-MODERNIZATION-006; U-089 lists CNTR-MODERNIZATION-004 and CNTR-MODERNIZATION-005. All four are `approved`. No CONTRACT GATE BLOCK. **A start condition of each story, not a gate block:** the change record for the sentences named in its "For the change record" is `implemented` before its plan gates (U-088, start condition 2; U-089, start condition 3). Neither story edits a contract.
- Contract gate (Revision 7): BUG-051 lists no contract (`integration_contracts: []`). BUG-049 lists CNTR-MODERNIZATION-004, which is `approved` at version 6. No CONTRACT GATE BLOCK. **For the planners, as facts and not as a block:** BUG-051's IC-2 may need a change record for CNTR-MODERNIZATION-007 (`approved`, the `MailTransport` port), which its `integration_contracts` does not list; BUG-049's AC-5 needs one for Rule 9 of CNTR-MODERNIZATION-004. Both records may change the vendored mail module (BUG-051 IC-1, BUG-049 IC-1).
- Contract gate (Revision 6): BUG-045 lists no contract (`integration_contracts: []`). No CONTRACT GATE BLOCK. It reads the output data of a finished run inside this one app; its IC-1 keeps the worker's result and its keys unchanged.
- Contract gate (Revision 5): U-087, U-086 and U-085 list no contract (`integration_contracts: []`). No CONTRACT GATE BLOCK, with one start condition. **U-086** changes behaviour that CNTR-MODERNIZATION-004 (`approved`, version 5) and CNTR-MODERNIZATION-005 (`approved`) describe; both are in its `related_items`, and it edits neither. It is built against CNTR-MODERNIZATION-004 version 6 once the change record is approved; until then its start condition 2 stops the build. **U-085** changes no port, scheduler, preference key or stored format and crosses no contract boundary. **U-087** changes one line of the build file and crosses none; CNTR-MODERNIZATION-004 (the persisted worker class names) is only a constraint it checks (its IC-2).
- Contract gate (Revision 4): U-081, U-083, U-082 and U-084 list no contract (`integration_contracts: []`). Each changes code inside this one app and does not cross a component boundary in the sense of the gate. No CONTRACT GATE BLOCK. U-081 and U-083 touch behaviour that CNTR-MODERNIZATION-004 (`approved`, v4) describes, and U-083 adds one operation to its scheduler port; both name it in `related_items`, hand their wording to the contract's version-5 change record and edit no contract themselves. Their own start condition 3 stops the build if the version-5 text is not approved.
- Contract gate (Revision 3): U-079 lists no contract (`integration_contracts: []`), changes one production file inside this app and does not cross a component boundary. No CONTRACT GATE BLOCK.
- Contract gate (Revision 2): U-076 and U-077 list CNTR-MODERNIZATION-004, which is `approved` at v4 (CR-017 `implemented`); U-078 lists none. No CONTRACT GATE BLOCK. For the original four stories: all have `integration_contracts: []`; each changes build configuration or code inside this one app and does not cross a component boundary in the sense of the gate. No CONTRACT GATE BLOCK.
- Design coverage and completeness (Revision 8): U-088 carries requirement REQ-MODERNIZATION-020 and designs DES-MODERNIZATION-009 and DES-MODERNIZATION-005; U-089 has no requirement and carries design DES-MODERNIZATION-005 (source: BUG-032, the owner's decisions PO-V and PO-Y). The requirement and both designs are `approved`. The two stories add rows to those designs by change record; they are not slices of them, and no alignment audit was run or reported for this revision. Each wave leaves the tree valid: after U-088 a refused automatic backup is still quiet, as today, and U-089 builds on what U-088 leaves (its start condition 2); U-073 needs no artifact that U-089 produces. The Solution Architect completeness check was not run as a separate delegation for this revision; it is left to the plan gates of each work item, as before.
- Design coverage and completeness (Revision 7): BUG-051 and BUG-049 have empty `design_docs` and `requirements` (bug fixes), so no alignment audit applies to them. Each wave leaves the tree valid; U-085, BUG-049 and U-073 need no artifact that the wave before produces. The Solution Architect completeness check was not run as a separate delegation for this revision; it is left to the plan gates of each work item, as before.
- Design coverage and completeness (Revision 6): BUG-045 has empty `design_docs` and `requirements` (a bug fix), so no alignment audit applies to it. The wave leaves the tree valid, and U-085 needs nothing that BUG-045 produces. The Solution Architect completeness check was not run as a separate delegation for this revision; it is left to the plan gates of the work item, as before.
- Design coverage and completeness (Revision 5): U-087, U-086 and U-085 have empty `design_docs` and `requirements` (sources: BUG-037, BUG-032, BUG-031), so no alignment audit applies to them. The Solution Architect completeness check was not run as a separate delegation for this revision; it is left to the plan gates of each story, as before.
- Design coverage: U-071, U-072 and U-073 carry design DES-MODERNIZATION-014 (approved), slices S2, S3 and S4. Slice S1 was sprint 024 (U-068); slice S5 (targetSdk 37) is a later story and is out of this sprint on purpose. U-074 has empty `design_docs` and empty `requirements` (a bug fix). Revision 3: U-079 has empty `design_docs` and `requirements` (source: BUG-031), so no alignment audit applies. Revision 2: U-076, U-077 and U-078 have no `design_docs`, so no alignment audit applies to them. Revision 4: U-081, U-083, U-082 and U-084 have empty `design_docs` and `requirements` (sources: BUG-030, the owner's decision, BUG-031), so no alignment audit applies to them.
- Sprint completeness: each wave leaves the tree valid (every story is self-contained: change, tests, gates), and the input each later wave needs (U-071's toolchain for U-072; U-072's compileSdk 37 for U-073) is produced by an earlier wave or by sprint 024. The Solution Architect completeness check is left to the orchestrator's plan gates of each story; it was not run as a separate delegation by this manager.

### Freshness Checks (Step 4)

- REQ-MODERNIZATION-015 (U-071): `approved`. REQ-MODERNIZATION-017 (U-072): `approved`. REQ-MODERNIZATION-016 (U-073): `approved`. DES-MODERNIZATION-014: `approved`. U-074 links no requirement or design.
- Revision 8, 2026-12-24: U-088 and U-089 were `ready` and are now `planned`. REQ-MODERNIZATION-020, DES-MODERNIZATION-005, DES-MODERNIZATION-009 and CNTR-MODERNIZATION-004 to -007 are `approved` (each file's status read). CR-021 is `implemented`, with its close-out applied (Record 89). No change record in `sdlc/artifacts/build/change-records/` names U-088 or U-089 (searched), so no open one does; the records the two stories call for are still to be raised. Both stories give their line references at `001f63c5`.
- Revision 7, 2026-12-24: BUG-051 and BUG-049 were `ready` and are now `planned`. No open change record names them: the only record in `sdlc/artifacts/build/change-records/` that names either of them is CR-020 (searched), which names BUG-049 and is `implemented`; none names BUG-051.
- Revision 6, 2026-12-24: BUG-045 was `ready` and is now `planned`. No open change record names it: the only record in `sdlc/artifacts/build/change-records/` that does is CR-020 (searched), which is `implemented`, with its close-out edits Z-1 to Z-8 applied on 2026-12-24. U-086 is `done`; the line references of BUG-045 that moved with it are given in the Revision 6 section.
- Revision 5, 2026-12-24: U-087, U-086 and U-085 were `ready` and are now `planned`. **BUG-031** closes with U-085 (its items 11 and 12 and the leftovers ruling 139 moved there). **BUG-032**, item 2, is answered by U-086; its other items stay open. **BUG-037** is answered by U-087 and stays open if U-087's diagnosis stops the story. Handed to U-086 and still to be decided at its planning: BUG-035, item 2. Change records: CR-019 (`implemented`) names U-085 and U-086 and changes neither; no other record in `sdlc/artifacts/build/change-records/` mentions the three stories (searched); the version-6 record for CNTR-MODERNIZATION-004 is still to be raised. The start blobs that the hand-overs of U-084 name for `BackupItemsFetcher.java`, `DataTypePreferences.java`, `BackupWorker.kt` and `RestoreWorker.kt` are those at `a392c41e` (checked).
- Revision 4, 2026-12-22: U-081, U-083, U-082 and U-084 were `ready` and are now `planned`. BUG-030 is covered by U-081, and BUG-031 items 2 to 9 by U-082 and U-084. No change record in `sdlc/artifacts/build/change-records/` mentions the four stories (searched); the version-5 record for CNTR-MODERNIZATION-004 is still to be raised. The Solution Architect completeness check was not run as a separate delegation for this revision.
- Revision 3, 2026-12-22: U-079 was `ready` and is now `planned`; BUG-031 item 1 is covered by it, items 2 to 8 by a story still to be written. No change record applies to U-079.
- Revision 2: CR-017 is `implemented` (CNTR-MODERNIZATION-004 at v4, `approved`); BUG-025, BUG-026 and BUG-027 are covered by U-078 and U-076. U-076, U-077 and U-078 were `ready` and are now `planned`.
- Change records: CR-015 and CR-016 are `implemented`. No change record in `sdlc/artifacts/build/change-records/` mentions U-071, U-072, U-073 or U-074 (searched). No open change record applies.
- U-071, U-072 and U-073: alignment audit `passed` (as stated by the orchestrator). All four stories were `ready`.

### File-Overlap Advisories

Revision 8, 2026-12-24: every wave still holds one work item, so same-wave overlap is impossible; the `detectFileOverlaps` module was run again over the twenty work items and returned no flag (`metadata.file_overlap_flags` stays `[]`). Overlaps between the waves still to be built, from each record's or story's "Affected Code": **U-085, BUG-049, U-088 and U-089 all change `service/BackupWorker.kt`: they are serial by the plan, and each reads its line references again at its start.** Also: `preferences/DataTypePreferences.java` (U-085; U-088 and U-089, unless their plans choose a store of their own); `k9mail-vendored/.../imap/ImapFolder.java` (BUG-049 if it sets a total limit per command there, then U-088); `app/src/main/res/values/strings.xml` (U-088, U-089).

Revision 7, 2026-12-24: every wave still holds one work item, so same-wave overlap is impossible; the `detectFileOverlaps` module was run again over the eighteen work items and returned no flag (`metadata.file_overlap_flags` stays `[]`). Overlaps between the waves still to be built, from each record's or story's "Affected Code": `service/BackupWorker.kt` (BUG-051 only if its AC-5 needs it, then U-085, then BUG-049); `k9mail-vendored/.../imap/ImapFolder.java` (BUG-051, and BUG-049 if it sets a total limit per command there). These are a reason for the serial order.

Revision 6, 2026-12-24: not run again; every wave still holds one work item, so same-wave overlap is impossible (`metadata.file_overlap_flags` stays `[]`). BUG-045's "Affected Code" (paths under `app/src/main/java/com/zegoggles/smssync/`): it changes `activity/MainViewModel.kt`, last touched by U-086 (`4f1d4fae`); `activity/StatusPreference.java` is expected to stay as it is, and `service/BackupWorker.kt` is read only. U-085 does not change `MainViewModel.kt`.

Revision 5, 2026-12-24: every wave still holds one story, so same-wave overlap is impossible; the `detectFileOverlaps` module was run over the fifteen stories and returned no flag (`metadata.file_overlap_flags` stays `[]`). Production files each new story changes, from its "Affected Code" (paths under `app/src/main/java/com/zegoggles/smssync/` unless they begin with `app/`), and the story that last touched each before this revision (from `git log` at `a392c41e`):

| Story | Production file | Last touched by | Also changed in waves 12 to 14 by |
|-------|-----------------|-----------------|-----------------------------------|
| U-087 | `app/build.gradle` | U-072 | none |
| U-086 | `service/BackupWorker.kt` | U-084 | U-085 |
| U-086 | `activity/MainViewModel.kt` (SC-1) | U-054 (earlier sprint) | none |
| U-086 | `activity/StatusPreference.java` (SC-1) | U-054 (earlier sprint) | none |
| U-086 | `service/state/SmsSyncState.java` (SC-1) | no story (commit `536fb09d`, 2017) | none |
| U-086 | `service/state/State.java` (SC-1) | U-030 (earlier sprint) | none |
| U-086 | `app/src/main/res/values/strings.xml` (SC-1) | U-078 | none |
| U-086 | a file or Hilt module that holds the lock (new, only if its plan wants one) | none | none |
| U-085 | `service/BackupItemsFetcher.java` | U-084 | none |
| U-085 | `preferences/DataTypePreferences.java` | U-084 | none |
| U-085 | `service/BackupWorker.kt` | U-084 | U-086 (before it) |
| U-085 | `service/RestoreWorker.kt` (comment lines only) | U-084 | none |
| U-085 | `service/LateVisibleSmsCursor.java` (comment lines only) | U-070 (sprint 024) | none |

U-073 (wave 15) also edits `app/build.gradle`, after U-087. The files marked SC-1 depend on the owner's answer to that scope concern of U-086.

Revision 4, 2026-12-22: not run again; every wave still holds one story, so same-wave overlap is impossible (`metadata.file_overlap_flags` stays `[]`). Production files each new story changes, from its "Affected Code" (paths under `app/src/main/java/com/zegoggles/smssync/`), and the earlier stories of this sprint that change the same file:

| Story | Production file | Also changed earlier in this sprint by |
|-------|-----------------|----------------------------------------|
| U-081 | `service/BackupWorker.kt` | U-074 |
| U-081 | `service/RestoreWorker.kt` | U-074 |
| U-081 | `service/WorkerRetry.kt` (new, working name) | none |
| U-083 | `App.java` | U-077 |
| U-083 | `scheduler/BackupScheduler.java` | U-076, U-077 |
| U-083 | `scheduler/WorkManagerScheduler.kt` | U-076 |
| U-083 | `service/BackupWorker.kt` | U-074, U-081 |
| U-082 | `service/BackupItemsFetcher.java` | none |
| U-082 | `preferences/DataTypePreferences.java` | none |
| U-084 | `service/BackupItemsFetcher.java` | U-082 |
| U-084 | `preferences/DataTypePreferences.java` | U-082 |
| U-084 | `service/BackupQueryBuilder.java` | none |
| U-084 | `service/RestoreWorker.kt` | U-074, U-081 |
| U-084 | `service/BackupWorker.kt` | U-074, U-081, U-083 |
| U-084 | `mail/transport/K9MailTransport.java` (comment lines only) | none |
| U-084 | `mail/MessageConverter.java` (comment lines only) | none |

The toolchain and library stories (U-071, U-072, U-073) are not counted in the last column: any source edit of theirs is only what a newer compiler, lint or library forces.

Revision 3, 2026-12-22: not run again; every wave still holds one story, so same-wave overlap is impossible. U-079 edits `preferences/SmsBackupWindow.java` and adds a test fixture file and tests; the same file region is read by U-070 (sprint 024, done), so it is serial across sprints.

Revision 2, 2026-11-21: the check was not run again; every wave still holds one story, so same-wave overlap is impossible (`metadata.file_overlap_flags` stays `[]`). Expected overlaps between waves, which are the reason for the serial order: U-076 and U-077 both edit the `BackupScheduler.java` javadoc; U-078 and U-070 (sprint 024) both edit `README.md` (different sprints, serial).

None. Each wave holds exactly one story, and a file-overlap flag needs two or more stories in the same wave, so the result is empty by construction (`metadata.file_overlap_flags` is `[]`). The `detectFileOverlaps` module was not invoked for this trivially empty case, to keep shell use modest after the endpoint-security event. Overlaps between waves (the build files, version catalog and lint baseline shared by U-071, U-072 and U-073; the backup and restore code shared by U-074 and U-073's runtime-library work) are expected and are the reason the waves are serial.

## Notes

- **Serial, one checkout.** No parallelism: one checkout, one Gradle. Each story is committed before the next starts. Sprint 025 makes no code change before sprint 024 is completed; planning and plan gates (documents only) may be prepared earlier.
- **Device checks are run by the orchestrator only**, never by a subagent. They run on the Android 16 emulator `Pixel_9_Pro`; the emulator `Pixel_10_Pro` is never started or touched.
- **Product owner decisions.** Several device and CI criteria of U-071 and U-073 need the product owner's decisions (items PO-A, PO-B, PO-G, PO-H of Records 15 and 17). Criteria whose decision is missing are recorded "not run", by ruling 31.
- **Commits.** U-071, U-072 and U-073 use per-increment local commits by the developer (ruling 29). U-074 does not: the orchestrator commits after its reviews. No push, no merge to `master`.
- **Comparison-tool rule (Record 18, endpoint-security event of 2026-11-21).** No agent calls the external `diff` or `cmp`; comparisons use `git diff --no-index` or hashes. Shell activity is kept modest. An agent stops and reports if a tool disappears. This applies to every plan and build of this sprint.
- **Version research (ruling 30).** U-071's planning uses the version research of its planning date (`sdlc/artifacts/build/research/`), refreshed by the orchestrator if the date has changed.
- **Follow-up after this sprint:** the targetSdk 37 story (S5), the change records named by U-069 and U-074, and the Thunderbird mail-library migration.
- **Assignment:** `sdlc/config.yaml` has no named team members (single owner, private app), so Assigned To is `(unassigned)`, as in earlier sprints. Total points: 0 (the stories carry no point estimate).
- **Risk: long Gradle runs and endpoint security.** Give every Gradle call an explicit timeout above three minutes and do not set `MSYS_NO_PATHCONV=1` for Gradle. If a shell dies without a visible reason, stop and report; do not work around it.
- **Risk: the stories' scope concerns and orchestrator rulings** are recorded in each story's Implementation Notes ("Orchestrator rulings before planning") and are binding on the plans.

## Audit: Agent Resolution Log

| Artifact | Field | Priority | Source | Value |
|----------|-------|----------|--------|-------|
| U-074 | agent | 3 | {plugin_cache}/registries/pipelines/story-build/process.yaml | amp/agents/developer |
| U-074 | model | 2 | sdlc/config.yaml | sonnet |
| U-071 | agent | 3 | {plugin_cache}/registries/pipelines/story-build/process.yaml | amp/agents/developer |
| U-071 | model | 2 | sdlc/config.yaml | sonnet |
| U-072 | agent | 3 | {plugin_cache}/registries/pipelines/story-build/process.yaml | amp/agents/developer |
| U-072 | model | 2 | sdlc/config.yaml | sonnet |
| U-079 | agent | 3 | {plugin_cache}/registries/pipelines/story-build/process.yaml | amp/agents/developer |
| U-079 | model | 2 | sdlc/config.yaml | sonnet |
| U-081 | agent | 3 | {plugin_cache}/registries/pipelines/story-build/process.yaml | amp/agents/developer |
| U-081 | model | 2 | sdlc/config.yaml | sonnet |
| U-083 | agent | 3 | {plugin_cache}/registries/pipelines/story-build/process.yaml | amp/agents/developer |
| U-083 | model | 2 | sdlc/config.yaml | sonnet |
| U-082 | agent | 3 | {plugin_cache}/registries/pipelines/story-build/process.yaml | amp/agents/developer |
| U-082 | model | 2 | sdlc/config.yaml | sonnet |
| U-084 | agent | 3 | {plugin_cache}/registries/pipelines/story-build/process.yaml | amp/agents/developer |
| U-084 | model | 2 | sdlc/config.yaml | sonnet |
| U-087 | agent | 3 | {plugin_cache}/registries/pipelines/story-build/process.yaml | amp/agents/developer |
| U-087 | model | 2 | sdlc/config.yaml | sonnet |
| U-086 | agent | 3 | {plugin_cache}/registries/pipelines/story-build/process.yaml | amp/agents/developer |
| U-086 | model | 2 | sdlc/config.yaml | sonnet |
| BUG-045 | agent | 3 | {plugin_cache}/registries/pipelines/story-build/process.yaml | amp/agents/developer |
| BUG-045 | model | 2 | sdlc/config.yaml | sonnet |
| BUG-051 | agent | 3 | {plugin_cache}/registries/pipelines/story-build/process.yaml | amp/agents/developer |
| BUG-051 | model | 2 | sdlc/config.yaml | sonnet |
| U-085 | agent | 3 | {plugin_cache}/registries/pipelines/story-build/process.yaml | amp/agents/developer |
| U-085 | model | 2 | sdlc/config.yaml | sonnet |
| BUG-049 | agent | 3 | {plugin_cache}/registries/pipelines/story-build/process.yaml | amp/agents/developer |
| BUG-049 | model | 2 | sdlc/config.yaml | sonnet |
| U-088 | agent | 3 | {plugin_cache}/registries/pipelines/story-build/process.yaml | amp/agents/developer |
| U-088 | model | 2 | sdlc/config.yaml | sonnet |
| U-089 | agent | 3 | {plugin_cache}/registries/pipelines/story-build/process.yaml | amp/agents/developer |
| U-089 | model | 2 | sdlc/config.yaml | sonnet |
| U-073 | agent | 3 | {plugin_cache}/registries/pipelines/story-build/process.yaml | amp/agents/developer |
| U-076 | agent | 3 | {plugin_cache}/registries/pipelines/story-build/process.yaml | amp/agents/developer |
| U-076 | model | 2 | sdlc/config.yaml | sonnet |
| U-077 | agent | 3 | {plugin_cache}/registries/pipelines/story-build/process.yaml | amp/agents/developer |
| U-077 | model | 2 | sdlc/config.yaml | sonnet |
| U-078 | agent | 3 | {plugin_cache}/registries/pipelines/story-build/process.yaml | amp/agents/developer |
| U-078 | model | 2 | sdlc/config.yaml | sonnet |
| U-073 | model | 2 | sdlc/config.yaml | sonnet |
