---
type: story
status: done
sprint: '025'
artifact_type: user-story
priority: medium
complexity: low
parallel_eligible: true
iteration: 1
requirements: []
design_docs: []
integration_contracts: []
dependencies:
  - U-074
  - U-075
  - U-078
change_records: []
related_items:
  - BUG-030
  - BUG-024
  - BUG-029
  - U-015
  - U-067
  - U-070
  - U-073
  - U-076
  - U-082
  - U-083
  - U-084
  - REQ-MODERNIZATION-005
  - REQ-MODERNIZATION-015
  - CR-016
  - DES-MODERNIZATION-005
  - CNTR-MODERNIZATION-004
platforms: []
tags:
  - workmanager
  - retry
  - backoff
  - inv-3
  - run-attempt-count
  - backup
  - restore
  - bug-fix
gate_additions: []
id: U-081
title: A backup or restore is never refused at its start; the 300-second retry cap is applied only where a run asks for a retry
pipeline: ''
domain: modernization
requirement_source: bug:BUG-030
updated_at: '2026-12-23T22:07:10.357Z'
resolution: done
updated_date: 2026-12-23
---

# U-081: A Backup or Restore Is Never Refused at Its Start; the 300-Second Retry Cap Is Applied Only Where a Run Asks for a Retry

## Story
As the owner of this private, unpublished SMS Backup+ build (its only user),
I want a backup or restore that the system stopped to continue at its next start, however many starts came before it,
So that a large backlog is not given up at the fifth start, while the app's own retries still never wait more than 300 seconds.

Source: bug BUG-030 (`sdlc/artifacts/stories/BUG-030-retry-cap-counts-stopped-runs.md`), fixed by its option (e). The shape and the place of the fix are ruled: decision appendix, Record 28, ruling 93. They are not re-decided here.

**What the fix is, in one paragraph.** Both workers begin with a check that returns `Result.failure()` from attempt 4 on, before any work is done (`service/BackupWorker.kt:130-142`, `service/RestoreWorker.kt:150-158`). WorkManager counts every start, also one that ends because the system stopped the run. So the check refuses work that never failed. The story removes both checks. The same rule moves into one helper, called at the four places where a run returns `Result.retry()` today. If WorkManager would delay that retry by more than 300 s, the helper returns the failure `backoff_cap_exceeded` instead.

**Why it matters now.** Since story U-075 automatic backups are ordinary jobs, which the system may stop (BUG-029, L5 and L6). The number of messages per run is unlimited by default (`preferences/Defaults.java`, `MAX_ITEMS_PER_SYNC = -1`). A large backlog can need more than four stopped runs.

**Not in this story / accepted limitation** (none is an acceptance criterion):
- **Accepted limitation: stops still bring the end nearer.** The app does not count its own retries separately. WorkManager's attempt count also rises on every stop. So after four stops by the system, the first real failure of one-time work (a mail error that would otherwise be retried) ends it without a retry, as failed with the reason `backoff_cap_exceeded`. Nothing confirmed is lost: the next trigger continues above the watermark. For the periodic regular backup the next run comes one interval later. Ruled by rulings 93 and 119.
- A limit on the number of starts, or a guard on "no progress since the last start". BUG-030, consequence 2, recommends against it.
- WorkManager's own wait after many stops (up to 5 h; BUG-030, consequence 1), and `setBackoffForSystemInterruptions()` of WorkManager 2.12.0.
- Which exceptions lead to a retry. `MailException("No backup types enabled")` is still retried, although no retry can cure it.
- The scheduler (`WorkManagerScheduler.kt`): same policy, initial delay and constants.
- Any contract or design edit (Integration Contract References, hand-over).

## Acceptance Criteria

**Terms.** `<start>` is the commit this story starts from; `<end>` is its last commit. Line references are at commit `b39a3970`, read with `git show b39a3970:<path>`. Short names: `BW` = `service/BackupWorker.kt`, `RW` = `service/RestoreWorker.kt`, both under `app/src/main/java/com/zegoggles/smssync/`. **Attempt N** is `runAttemptCount`; the first start is attempt 0, so attempt 4 is the fifth start. A test sets it with `TestListenableWorkerBuilder.setRunAttemptCount(N)` and always sets it, because the builder's default is 1 (`BackupWorkerForegroundTest.kt:159`).

**The four places** that return a retry today, located by their text:

| Place | Line | Reached by |
|-------|------|------------|
| P1 | `BW:171`, `doWork` | a `MailException` before the fetch, for example from the transport factory |
| P2 | `BW:286`, `fetchAndBackupItems` | a `MailException` from `checkSettings`, `openFolder` or `appendMessages`, with at least one item to back up |
| P3 | `RW:197`, `doWork` | a `MailException` from the transport factory |
| P4 | `RW:271`, `executeRestore` | a `MailException` from `checkSettings`, `openFolder` or `getMessages` |

**Red** = the test fails at `<start>` because the run returns `backoff_cap_exceeded` without working. **Guard** = the test passes at `<start>` and must still pass at `<end>`.

### A. Behaviour

- [ ] AC-1 (a backup start is never refused): Given one SMS not yet backed up and a recording transport, when `BackupWorker.doWork()` runs at attempt 4, 10 and 64 (a fresh provider and fresh preferences for each), then each run returns `Result.Success`, makes exactly one append, leaves the SMS watermark at the confirmed date, and writes no log line that contains `backoff cap exceeded`. Test `start_afterManyAttempts_backsUp`. **Red** at 4 and 10; attempt 64 is a **guard**, because `30L shl 64` is 30 again and today's check lets it through.
- [ ] AC-2 (nor a restore start; **red**): Given a transport that offers one message, when `RestoreWorker.doWork()` runs at attempt 4, then it inserts that message, returns `Result.Success` and clears the checkpoint. Test `start_afterManyAttempts_restores`.
- [ ] AC-3 (the cap still holds where a run asks for a retry): Given a run that ends in a `MailException` at place P1, P2, P3 or P4, when it runs at the attempt named, then the result is:

  | Attempt | Delay WorkManager would use | Result | At `<start>` |
  |---------|-----------------------------|--------|--------------|
  | 0, 1, 2, 3 | 30, 60, 120, 240 s | `Result.Retry` | guard |
  | 4 | 480 s | `Result.Failure`, reason `backoff_cap_exceeded` | guard (today the start is refused, with the same result) |
  | 64 | 5 h, the library's maximum | `Result.Failure`, reason `backoff_cap_exceeded` | fails: a plain retry is returned |

  Tests `ownRetry_withinCap_retries` and `ownRetry_beyondCap_fails`, one case per place. The beyond-cap cases for P2 and P4 also assert that the transport's `checkSettings` was called. That call shows the run did its work before it gave up, and at `<start>` it is missing, so these two cases are red at attempt 4.
- [ ] AC-4 (a stopped run, then the next start; **red**): Given three SMS, when a backup at attempt 3 is cancelled after its first confirmed append (story U-067's harness: the job is cancelled from the transport's callback) and a second worker runs at attempt 4 on the same data, then the second run returns `Result.Success`, the two runs together append every SMS exactly once, and the watermark is at the newest date. Test `stoppedRun_thenAttempt4_continuesAboveTheWatermark`.
- [ ] AC-5 (a cancelled run does not meet the cap): Given a run at attempt 4 whose job is cancelled during the second append, or during the second import of an IMAP restore, when the loop's own check is reached, then the run ends as story U-074 defines it: a `CancellationException` is thrown, no `Result` is returned, one information line `BackupWorker: run cancelled` or `RestoreWorker: run cancelled` is written, and no line contains `backoff cap exceeded`. Tests `cancelledRun_atAttempt4_endsCancelled`, one per worker. **Red**: at `<start>` the run is refused before its first append or import.
- [ ] AC-6 (what is logged): Given a retry that is given up, then exactly one `Log.WARN` line with tag `SMSBackup+` is written that begins `BackupWorker: backoff cap exceeded at attempt N` or `RestoreWorker: backoff cap exceeded at attempt N`. That beginning is today's, so the search patterns of the device checks of stories U-074 and U-076 keep working. The lines `BackupWorker: MailException — retrying`, `RestoreWorker: MailException — retrying` and `RestoreWorker: MailException` stay as they are. A start at attempt 4 or later writes the usual `starting backup` or `starting restore` line with its attempt number. Asserted inside the tests of AC-1 to AC-3.

### B. Tests and proof

- [ ] AC-7 (existing tests of the cap): All existing tests pass unedited except `BackupWorkerIntegrationTest.doWork_backoffCapExceeded_returnsFailureWithReason` (`:177-187`). That test pins the defect: nothing fails in its run except the check. Only its **setup** changes, so that the run ends in a `MailException` (for example all backup types off, as in `doWork_mailExceptionFromNoEnabledTypes_returnsRetry`, `:108-112`), and its comment "without calling the transport at all" (`:171-172`, `:178`) is corrected. Its three assertions stay word for word. `git diff <start> <end> -- app/src/test` shows new files and that one test only.
- [ ] AC-8 (failing first): The new tests are written and run before the production edit. Each result agrees with its label above, and each red test fails for the reason defined under **Red**. The output is kept in the story's evidence folder, and the implementation log lists every test with its label.
- [ ] AC-9 (each new test detects something): Each injection below is applied alone, by the protocol of story U-070's plan, section I8 (hash first, a write-ahead `APPLYING` line with the expected failing set, one edit, one targeted run, restore from the saved copy, hash and `git status --porcelain -- app/src/main` checked, a `restored` line), and recorded in `mutation-log.md`. No injection is present at a gate, a review or a commit. The plan derives the complete failing set of each row beforehand. Met when every injection is detected and every new test fails under at least one.

  | Id | Injection (one change) | Must fail at least |
  |----|------------------------|--------------------|
  | M-R1 | put the old check back at the start of `BackupWorker.doWork` | AC-1 (4 and 10), AC-4, AC-5 (backup) |
  | M-R2 | the same in `RestoreWorker.doWork` | AC-2, AC-5 (restore) |
  | M-R3 to M-R6 | a plain `Result.retry()` at P1, P2, P3, P4 in turn | that place's beyond-cap case of AC-3 |
  | M-R7 | remove the overflow guard in the helper | AC-3 at attempt 64 |
  | M-R8 | the helper computes the delay of the next attempt (`2^(N+1)`) | AC-3 at attempt 3 |
  | M-R9 | delete the helper's log line | AC-6 |

- [ ] AC-10 (nothing lost, nothing twice): `BackupWorkerWatermarkTest`, the tests of story U-070 (`LateVisibleSms*Test`, `SmsBackupRecordSizeTest`), of story U-067 and of story U-074 pass unedited.

### C. Scope and gates

- [ ] AC-11 (smallest change): `git diff --name-only <start> <end> -- app/src/main` lists exactly `service/BackupWorker.kt`, `service/RestoreWorker.kt` and the one new file (working name `service/WorkerRetry.kt`), each under `app/src/main/java/com/zegoggles/smssync/`. In the two workers only these change: the check at the start of `doWork` (removed), the four returns, the KDoc of the cap (`BW:77-81`), and an import that becomes unused. `runAttempt` stays, for the `starting` lines (`BW:148`, `RW:163`).
- [ ] AC-12 (story U-074 is not undone): `git show <commit>:<path> | grep -c "rethrowIfCancelled("` gives the same number at `<start>` and at `<end>` for `BW` and for `RW` (1 and 4 by U-074's plan). Each call is still the first statement of its catch. The three mutation anchors of story U-070 in `BW` (`val confirmedMaxDate: Long = transport.appendMessages(folder, result)`, `if (cursor.type == DataType.SMS) {`, `if (type == DataType.SMS) {`) each still occur once as whole lines with their indentation.
- [ ] AC-13 (test counts, REQ-MODERNIZATION-015 AC-13 as amended by CR-016): `git grep -h "@Test" <commit> -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"` is recorded at `<start>` with that commit's id and at the end with the story's last commit. The difference equals this story's new tests, each listed by name. Tests from other changes are listed separately and not counted. No fixed count is stated here.
- [ ] AC-14 (gate): `./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport` exits 0 at `<start>` and at the end, with 0 failed tests and no more skipped tests than at `<start>`. No coverage floor is lowered, no test is `@Ignore`d, and `git diff --name-only <start> <end> -- build.gradle app/build.gradle k9mail-vendored settings.gradle gradle sdlc/artifacts/design sdlc/artifacts/requirements` prints nothing.
- [ ] AC-15 (device: none): The QA record says "not run: not required". The change is fully visible to unit tests, and four stops of the same work cannot be produced on the emulator with the app's own settings. If a later device check happens to show a start at attempt 4 or higher, its log is kept.

### Integration Criteria

- [ ] IC-1 (no retry can bypass the cap): `git grep -n "Result.retry()" <end> -- app/src/main` finds one line, in the helper. At `b39a3970` it finds P1 to P4 and no other call.
- [ ] IC-2 (the helper is reached from every place): The helper is `internal`, in package `com.zegoggles.smssync.service`, and is called at P1 to P4. No signature, constructor, Hilt binding or test seam changes. Checked by `:app:assembleDebug`, AC-3 and M-R3 to M-R6.
- [ ] IC-3 (the contract says what the code does): When the story closes, the approved text of CNTR-MODERNIZATION-004 INV-3 agrees with the code, sentence by sentence as listed under "Integration Contract References". Checked by reading. See start condition 3.

## Affected Code

Lines are at `b39a3970`. Story U-074 is being built and adds lines to both workers, so locate every place by its text; the plan re-anchors at `<start>`.

| File | Current Behavior | Change |
|------|-----------------|--------|
| `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` (`:130-142`, `:171`, `:286`; KDoc `:77-81`) | Refuses to start from attempt 4; returns plain retries | Check removed; the two returns go through the helper; KDoc says where the cap is applied |
| `app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt` (`:150-158`, `:197`, `:271`) | The same | The same |
| `app/src/main/java/com/zegoggles/smssync/service/WorkerRetry.kt` (new, working name) | - | The helper: compares the delay `30 s × 2^N` with 300 s, guarded against overflow, and returns the retry, or one warning and the failure |
| `app/src/test/java/com/zegoggles/smssync/service/BackupWorkerRetryCapTest.kt`, `RestoreWorkerRetryCapTest.kt` (new, working names) | - | AC-1 to AC-6 |
| `app/src/test/java/com/zegoggles/smssync/service/BackupWorkerIntegrationTest.kt` (`:169-187`) | Pins the refusal | Setup and comment of one test (AC-7) |

Read, not changed: `scheduler/WorkManagerScheduler.kt` (`:49-55`, `:102`, `:110`), `service/WorkerCancellation.kt` (story U-074), the U-070 fixtures.

## Existing Behavior to Preserve

- Exponential backoff from 30 s; the app's own retries after 30, 60, 120 and 240 s; never a retry delayed by more than 300 s.
- The failure reason `backoff_cap_exceeded` and the beginning of its log line.
- Which exceptions lead to a retry and which to a failure. A `MailException` during the token refresh stays a failure (`BW:486-489`, and the matching catch in `RW`).
- `RestoreWorker` refreshes the message threads before it asks for a retry (`RW:270`).
- The watermark moves only after a confirmed append; the restore checkpoint is unchanged.
- The cancellation behaviour of stories U-067 and U-074, and the foreground handling of story U-075 (`BW:125-128`, `RW:148`).

## Verification Steps

Run Gradle in a shell without `MSYS_NO_PATHCONV`.

1. **Start conditions** (Technical Context). Record `<start>`, the count (AC-13) and the counts of AC-12. Run the gate (AC-14).
2. **Failing first (AC-8).** Write the two test classes; run them on the unchanged code. Compare each result with its label.
3. **Fix**: the helper, the four returns, the two removed checks, the KDoc. Run the new classes; all pass (AC-1 to AC-6).
4. **Regression (AC-7, AC-10).** Run the existing cap test on the fixed code before its setup is changed and record that it now fails because the run succeeds. Then change its setup and run the existing worker tests.
5. **Injections (AC-9)**, one at a time. Read `mutation-log.md`: each entry has its write-ahead line, its failing tests and its `restored` line.
6. **End.** Gate (AC-14), then the commands of AC-7, AC-11 to AC-13 and IC-1. Commands that name `<end>` run on the committed state; before the commit the working-tree form is used and stated as such.
7. **Read** the production diff against AC-11 and AC-12, the contract against IC-3, and record AC-15.

## Platform Work Breakdown

| Platform | Scope | Agent |
|----------|-------|-------|
| Android (Kotlin production code and tests with Robolectric) | The helper, the four places, the tests, the injections, the gates | Developer |
| Contract text | The sentences listed below, in the version-5 change record | Orchestrator, Artifact Librarian |
| Device | None (AC-15) | - |

## Technical Context

### Why the worker need not tell a stop from a retry
WorkManager raises `runAttemptCount` at every start and does not lower it after a stop (BUG-030, Description, items 2 and 3, read in 2.9.1 and 2.12.0). It ignores what a stopped run returns. So a stopped run never reaches the cap in effect; only a run that asks for a retry does. After attempt N, WorkManager would delay a retry by `30 s × 2^N`, whatever ended the earlier starts. The helper's formula is therefore the real delay.

### What "a stop does not use up the cap" means exactly
- **True after the fix:** no number of stops refuses a start, and a stopped or cancelled run is never ended by the cap.
- **Not true, and not changeable by the app:** a stop still raises WorkManager's count. If a run then asks for a retry of its own at attempt 4 or later, the work ends as failed even if some earlier starts were stops, because WorkManager would delay that retry by more than 300 s. For one-time work the next trigger continues above the watermark. BUG-030 AC-4 rules this; the helper's KDoc says it.
- **A log line that can mislead:** a run that meets a stop as a `MailException` (the network goes away) at attempt 4 or later writes the `backoff cap exceeded` line although WorkManager ignores the result. Device checks decide by WorkManager's own line (ruling 85).

### Start conditions (each with a stop rule)
1. **Story U-074 is done and committed.** It adds `rethrowIfCancelled` as the first statement of the broad catches in both workers. This story edits the typed `MailException` catches next to them. If U-074 is not closed, stop and report.
2. **Story U-078 is done and committed, and no other story is being built** from this story's start to its commit. If a commit under `app/` appears in between, stop and report.
3. **The contract's version-5 text is approved,** as BUG-030 IC-2 asks, with an entry in a "Code not yet at v5" list until this story closes. If it is not approved, the build does not start: stop and report (ruling 119).
4. **The places are as described.** At `<start>`, `git grep -n "Result.retry()" -- app/src/main` finds four lines and `git grep -n "backoff_cap_exceeded" -- app/src/main` finds two. If not, stop and report.
5. **The gate is green at `<start>`.** If not, stop and report.

### Plan obligations (not verified when this story was written)
- **P-1.** Confirm by a run at `<start>` that a `MailException` from `checkSettings` reaches P2 in the U-070 harness (it needs at least one item to back up) and P4 in the restore harness. If a place cannot be reached through `doWork()`, raise a scope concern; add no seam.
- **P-2.** Decide how the restore test of AC-2 and AC-5 gets its message (`RecordingTransport.restoreItems` in `LateVisibleSmsFixtures.kt:299`, or the private fixture of `RestoreWorkerIntegrationTest.kt:431`). Existing fixture files are not edited.
- **P-3.** Re-anchor every line and name at `<start>`, after story U-074.

### Implementation constraints
- **Comparison tool (decision appendix, Record 18):** no agent calls the external programs `diff` or `cmp`; comparisons use `git diff --no-index` or `sha256sum`. If a tool disappears or a process is killed without a visible reason, stop and report.
- **Scratch work (ruling 116):** outside the repository, behind a guard that stops if the current directory is inside it.
- **Downloads (ruling 81):** a re-download that Gradle's verification accepts is not a stop; a verification failure always is.
- No dependency change, no stored state, no new library call, no production seam for a test. The developer commits nothing.

### Placement
Sprint 025, after U-078 and before U-073 (ruling 93). Order by ruling 119: **U-081**, U-083, U-082, U-084. U-083 inserts its rule at the start of `BackupWorker.doWork`, directly above the block this story deletes. With this story first, U-083 is written and tested against the final text. U-082 does not touch the workers. U-084 edits only comments, one log line and one restore statement in them, and nothing here depends on it.

## Supporting Documentation

- Bug: `sdlc/artifacts/stories/BUG-030-retry-cap-counts-stopped-runs.md` (Description items 1 to 7; Suggested Approach (e) with its three consequences; Options compared; Contract impact; Not verified).
- How the check came to stand in the wrong place: `sdlc/artifacts/build/sprints/sprint-001/U-015-coroutineworker-backup-restore-rewrite.md` (`:140`).
- Story U-074 and `sdlc/artifacts/build/sprints/sprint-025/U-074/plan.md` (2.1, 2.3, 2.4, 2.7 item 8); `contract-verification.md` in the same folder (section 3).
- Story U-075, Review Findings: `sdlc/artifacts/build/sprints/sprint-024/U-075-automatic-backup-runs-when-the-app-is-off-screen.md`.
- Decision appendix `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md`: Record 18, Record 27 (rulings 85 to 87), Record 28 (rulings 93, 94), Record 29 (ruling 99), Record 32 (ruling 116), Record 33 (ruling 119).
- REQ-MODERNIZATION-005 (`:56`, "30s/300s exponential backoff"); REQ-MODERNIZATION-015 AC-13 as amended by CR-016. This story changes no requirement.
- DES-MODERNIZATION-005 `:285`, `:380`, `:482-484` (the cap "at the worker").

## Integration Contract References

- CNTR-MODERNIZATION-004 v4 (`sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md`), INV-3 (`:280`), Error Handling (`:328`). INV-3's rule and values do not change; `:310` classes the worker-side mechanism as non-breaking.
- **This story edits no contract or design file.** Hand-over to the version-5 change record (rulings 87 and 93), as written in BUG-030, "Contract impact":

  | Place | Sentence today | Sentence in version 5 |
  |-------|----------------|-----------------------|
  | `:280`, INV-3, realization | "the **300s cap is re-imposed at the worker** by capping retry scheduling." | "the **300s cap is re-imposed at the worker, at the point where a run asks for a retry**: when WorkManager would delay that retry by more than 300s, the run returns `Result.failure()` instead of `Result.retry()`. The cap never refuses a start." |
  | `:280`, INV-3, clause, after "The effective retry delay MUST never exceed 300s." | (nothing) | "A start that resumes work the system stopped, or work whose process died, is not a retry. Its wait is WorkManager's own, at most 5h after the last enqueue." |
  | `:328` | "with the effective delay capped at 300s at the worker." | "and a run whose retry would be delayed by more than 300s returns `Result.failure()` instead (INV-3)." |
  | The text drafted for version 5 in U-074's `contract-verification.md`, section 3, second bullet, last sentence | "A stopped run counts as a run attempt, so stops count towards the worker's INV-3 cap, and the attempt that exceeds the cap returns `Result.failure()`." | "A stopped run counts as a run attempt. Stops therefore lengthen the delay of a later retry and can bring it over the INV-3 cap, but no number of stops refuses a start." |

## Implementation Notes
<!-- Added by agents during build -->

**Orchestrator notes, 2026-12-22 (ruling 129; decision appendix, Record 37): the plan's six scope concerns are accepted as the planner recommends.**

- **Contract version.** This story is built against CNTR-MODERNIZATION-004 version 5 (change record CR-018, implemented 2026-12-22). Where this story's text cites version 4, read version 5: INV-3, Error Handling, and item K-3 of the list "Code not yet at v5", which this story closes (close-out edit X-4 of CR-018).
- **A stopped run can still write the cap line.** If the system's stop surfaces as a mail exception at attempt 4 or later, the run writes the cap line and returns a failure that WorkManager ignores. The contract accepts it, and AC-12 forbids the extra call that would prevent it.
- **At attempt 4 the log says "retrying" and then "backoff cap exceeded"** (AC-6 keeps the first line).
- **Comments that become imprecise in files this story may not touch** go to story U-083 (the comment block of `WorkManagerScheduler.kt`) and story U-084 (two test files).
- **Planned size:** 19 new tests in two classes and a file of shared helpers, 17 failure injections (four of them re-runs of earlier stories' injections), 22 Gradle runs, one session.

**Plan gates (2026-12-22): plan review PASS, contract verification PASS, depth check PASS with recommendations, all at iteration 1; Amendment A1 takes every recommendation and observation and changes text and commands only (the five new files, the nine edits and the 17 injection edits are byte-equal to iteration 1).** Binding on the developer in addition to the plan's text:

- **Start:** the commit that closes story U-078. The plan's first step re-checks every old text; a mismatch is a stop for a re-anchoring amendment.
- **When WorkManager ignores a capped result.** Only if the system's stop came before the run returned. If the mail error came first, the failure is applied and one-time work ends. This can only happen to incoming and regular backups, which have a network constraint.
- **Who is told.** A capped manual backup or restore shows "Error" on the screen that started it, without the reason; a capped automatic backup is shown nowhere (BUG-032, item 4).
- **The coverage step** finds the helper by its source file name and stops only if no class of that file is listed. The injection count is 17 plus the number of repeats under the lock-file rule (ruling 118).
- **Outside this story:** a restore that loses its mail connection part-way skips the remaining messages and reports success (BUG-036). No retry is asked for there, so this story does not change it.

**Orchestrator note, 2026-12-23 (story U-076 closed):** `WorkManagerScheduler.kt` changed in U-076. The two constants this story changes keep their text, but the story's quoted lines moved: `:49-55` is now `:56-62`; `:102` and `:110` are now `:110` and `:118` (code review of U-076). The plan's start checks decide; a quoted line found at another number is recorded, a differing text stops.

**Orchestrator notes at the close, 2026-12-23 (decision appendix, Record 65).** The story is one commit, `59e7eca3`, on start commit `f6f88f67` (the commit that closes story U-078): the two workers, the new helper `WorkerRetry.kt`, one existing test's expectation, three new test files (19 tests; 909 to 928, 0 failures, 2 skipped). No decision row fired; 22 Gradle runs as planned.

- **What changed for the user:** neither worker refuses a start by its attempt number any more, so a backup that Android stopped four times runs at its fifth start. At a mail error a run asks for a retry while the next wait is within the cap of 300 s, and ends with a failure beyond it. Against a mail server that stays down, one-time work (a manual or an incoming backup, a restore) makes five real attempts, at about 0, 30, 90, 210 and 450 s, and then fails (four before, and then a refusal); the regular backup starts a fresh series at its next period. No message is lost on any changed path; the watermark and the restore checkpoint are handled as before.
- **Failing first and the injections:** 12 of the 19 new tests fail on the unchanged workers for the planned reasons and 7 pass as guards; each of the 19 fails under at least one of the seventeen injected faults, all detected by exactly the planned tests, each restore proven. QA repeated two injections with the planned failing sets.
- **The stated limitation, confirmed by both reviews and QA:** after four stops by the system the attempt count is already at the cap, so the first real mail error then ends one-time work without a retry. The regular backup is not affected beyond its current period.
- **Two consequences to know (accepted by rulings 93, 119 and 129; nothing is lost in either):** the number of starts after system stops or process deaths is no longer limited by the app (security review S-1); and with a regular schedule of 30 minutes or 1 hour and about ten stops within one period, WorkManager's own growing wait can leave a gap of up to about two hours where the old code would have started again at the next interval (code review O-1, QA Q-2).
- **AC-15 (device):** not run, as the plan's section 6.1 states; no real system stop and no real WorkManager run was observed. The behaviour of the attempt count rests on the reading of WorkManager 2.9.1's classes, which the code review repeated.
- **A point of the orchestrator's review brief that did not match the code:** the four mail-error places have no cancellation rethrow and had none before; the rethrow stands first in the broad catches, which never reach the cap. AC-12 forbids adding calls there, and ruling 129 accepts it.
- **The story's front matter** does not list the scheduler contract under `integration_contracts`, although ruling 129 accepted adding it; the contract is named throughout the story and the plan.

## Review Findings
<!-- Summarized from workspace artifacts -->

**Closed 2026-12-23.**

| Gate | Verdict | Report | Findings |
|------|---------|--------|----------|
| Code review | PASS WITH FINDINGS | `sdlc/artifacts/build/sprints/sprint-025/U-081/review-code.md` | No blocker. The helper is right for every attempt number; the backoff formula, its 5 h maximum and the count reset were confirmed in WorkManager 2.9.1's classes; contract item K-3 is met; none of three traced user cases ends worse than before. F-1 (Low): starts at attempt 4 or later are tested only for the manual type (to U-083, which changes that line). F-2: the suggested test that ties the helper to the library's real delay is not in U-073 (added to its hand-over). F-3 (older): no test asserts what the backup worker returns for a refused login, a missing permission or a failed token refresh |
| Security review | PASS WITH FINDINGS | `sdlc/artifacts/build/sprints/sprint-025/U-081/review-security.md` | Nothing Critical or High. Retries stay bounded; the helper cannot overflow or throw; no message is lost. S-1 (Low, introduced, accepted by ruling): starts after system stops are no longer limited. S-2 (Medium, older): the login in an exception text is logged once more per series (BUG-041 item 2). S-3 (Low, older): a refused login is retried when the server closes the connection right after refusing it (added to BUG-041). S-4 (Low, older): another app can start backups with no limit on how often (BUG-032 item 1, BUG-035 item 1) |
| QA | PASS | `sdlc/artifacts/build/sprints/sprint-025/U-081/qa-results.md` | All 18 criteria met, six with a stated reading. Its own gate (928 tests), two of the plan's injections with the planned failing sets, every restore proven. Q-1 (Low): the old refusal put back for automatic backups only passes every test (to U-083). Q-2 (Low): the longer gap after about ten stops with a short regular interval |

**Hand-overs recorded at close (orchestrator; decision appendix, Record 65):**

- **Contract:** the close-out edit X-4 of change record CR-018 is applied (CNTR-MODERNIZATION-004 item K-3 deleted), after the plan's checks on the commit.
- **To story U-083 (binding, with ruling 169's additions):** tests of a start at attempt 4 or later for the incoming and the regular type; its rule goes directly above `val runAttempt = runAttemptCount`, which stands once in `BackupWorker.kt` at this story's end blob `e59f4e6d…`. Until U-083 is built, automatic work that was stopped no longer ends at its fifth start after auto backup is switched off (BUG-033 is slightly worse meanwhile).
- **To story U-073 (WorkManager 2.12.0):** the two new test classes are its "retry-cap tests of U-081"; one test to consider that ties the helper's arithmetic to the library's real delay; the stops by the system are observed there.
- **To BUG-041, BUG-032 and BUG-035:** the security review's older points. **Candidate for story U-086:** tests of what the backup worker returns for a refused login, a missing permission and a failed token refresh.

## Notes

### Rulings (orchestrator, 2026-12-22; decision appendix, Record 33, ruling 119)
- **Q-1 (the words "counts only" in the file name):** the ruled fix stays. The cap is applied where a run asks for a retry, and nothing is counted separately. The limit is stated under "Not in this story / accepted limitation". The file keeps its name; the title says what the fix does.
- **Q-2 (contract version 5):** approved before this story is built (start condition 3).
- **Q-3 (the order):** U-081, U-083, U-082, U-084; all after U-078 and before U-073.

No question is open.

### Not verified
1. Nothing was run for this story. "Red" and "guard" are derived from the code at `b39a3970`; AC-8 is where they are proved.
2. The WorkManager facts are taken from BUG-030, which read them in the 2.9.1 bytecode and the 2.12.0 sources. For this story only the 2.9.1 statements that raise the count at a start and reset it at the end of a period were read again.
3. How often the system stops a backup in practice, and how large a backlog must be to need five starts.

### Size
About 9 failure injections and 14 Gradle runs, one developer session. The plan's figures govern.
