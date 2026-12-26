---
type: story
status: done
sprint: '025'
artifact_type: user-story
priority: medium
complexity: medium
parallel_eligible: true
iteration: 1
requirements: []
design_docs: []
integration_contracts: []
dependencies:
  - U-074
  - U-081
  - U-082
  - U-083
  - U-084
change_records:
  - CR-020
  - CR-023
  - CR-024
related_items:
  - BUG-032
  - BUG-031
  - U-070
  - U-073
  - U-075
  - U-085
  - REQ-MODERNIZATION-015
  - REQ-MODERNIZATION-020
  - CR-016
  - CR-018
  - DES-MODERNIZATION-005
  - DES-MODERNIZATION-014
  - CNTR-MODERNIZATION-004
  - CNTR-MODERNIZATION-005
  - CNTR-MODERNIZATION-006
platforms: []
tags: []
gate_additions: []
id: U-086
title: Backups wait for one another, so that two backups never read, choose and upload at the same time
pipeline: ''
domain: modernization
requirement_source: bug:BUG-032
updated_at: '2026-12-24T18:58:31.895Z'
resolution: done
updated_date: 2026-12-24
---

# U-086: Backups Wait for One Another, So That Two Backups Never Read, Choose and Upload at the Same Time

## Story
As the owner of this private, unpublished SMS Backup+ build (its only user),
I want a backup that starts while another one is running to wait until that one has ended, and then to run,
So that two backups that overlap without my doing cannot leave an SMS without a backup or upload one twice.

Source: ruling 157 (decision appendix, Record 52), from BUG-032, item 2 (`sdlc/artifacts/stories/BUG-032-automatic-backup-findings-of-the-u-075-reviews.md`). The brief is section 10.6 of story U-084's plan (`sdlc/artifacts/build/sprints/sprint-025/U-084/plan.md`; "the brief" below).

**What happens today.** Every type of backup has its own unique name in WorkManager, and nothing keeps two of them apart (`scheduler/WorkManagerScheduler.kt:153`, `:194`, `:316`, `:357`; no `Mutex`, `Semaphore` or limited executor in `app/src/main`). With auto backup on, a scheduled backup can run beside one triggered by a message, and either beside one that another app starts. All losses that story U-084's gates still found without a restore, measured against the code before U-084, come from such an overlap.

**What changes.** One lock for the whole process is held around a whole backup run. A second backup waits for it, blocks no thread while it waits, and then does its work.

**Out of scope** (none is an acceptance criterion):
- The restore: it does not take the lock (bound decision B-4). **This story does not close the cases beside a restore.**
- The root cure, a second stored date (U-084's plan, section 10.5), and any change to how a backup chooses its SMS (frozen by ruling 153), equal dates included (the brief, item (d)).
- Items 1 and 3 to 7 of BUG-032; story U-085.
- Unique names, policies, delays, constraints and backoff in the scheduler; any stored data.
- The edit of any contract, design or requirement (start condition 2; "Hand-overs").

## Bound decisions

| # | Decision | Source and reason |
|---|----------|-------------------|
| B-1 | A backup that finds another one busy **waits and then runs**. It does not fail, ask for a retry, get skipped or end with "nothing to do" | Ruling 157. A run that ended instead would drop an SMS that arrived after the busy one had asked, until the next message or schedule (the brief; depth check, "Backups that wait for one another"). BUG-032's advisory suggestion, "the second run ending as 'nothing to do'", is thereby not followed |
| B-2 | One lock in the process around the whole run, not one chain of work | Ruling 157. Periodic work cannot join a chain, and the contract gives each type its own name (CNTR-MODERNIZATION-004, INV-1) |
| B-3 | Waiting runs go in order of arrival; a manual backup does not go ahead | Ruling 162 gave this as advice to be decided here. Simple, and nobody can be starved |
| B-4 | **A restore does not take the lock** | Ruling 162 gave this as advice to be decided here. Reason from U-084, "Assessed and not chosen" (ruling 119): "One of the two would have to wait or give up. A restore can run for hours, and a first backup too." The lock would also not help: a restore that raises the watermark by six hours passes a waiting SMS beside a backup or after it |

**What B-4 leaves.** Beside a restore, U-084's kinds A, B and C stay, and D in the form "one backup after the other", because both choose beside the same restore. In the planner's simulation (orders built to provoke losses, not probabilities), backups one after another beside a restore lose more SMS than the code before U-084 / another SMS in 45 / 17 of 219,770 orders without a per-run limit and in 173 / 80 of 220,230 with one (the brief).

## Acceptance Criteria

**Terms.** `<start>` is the commit this story starts from; `<end>` is its last commit. Line references are at `eb7f778b`. Stories U-081, U-083 and U-084 change `BackupWorker.kt` before `<start>`, so every place is located by its text. Paths without a prefix are under `app/src/main/java/com/zegoggles/smssync/`; test classes are in `app/src/test/java/com/zegoggles/smssync/service/` unless a path is given.

- **The work of a run** = everything from its first reading of the watermark, the record, the per-run limit, the enabled types or the account up to its result: the second fetch and upload after a refused login included (`handleAuthError`, `service/BackupWorker.kt:453-502`). The foreground request and the check of the auto-backup setting at the start come before it. A `SKIP` run does not take the lock (ruling 182, SC-4): it never waits and never counts as busy.
- **Busy** = a run is doing its work, or was cancelled or stopped after its turn had come and has not yet returned. **Waiting** = a run has arrived at the lock and another one is busy.
- **Automatic backup** = tag `INCOMING` or `REGULAR`, as in story U-083.
- **Red** = the test fails at `<start>` for the reason given. **Guard** = it passes at `<start>` and must pass at `<end>`. The labels are derived, not run; AC-11 proves them.

### A. One at a time

- [ ] AC-1 (one at a time; **red**: both run): Given a backup that is held inside an upload, when a backup of another type starts, then the second makes no provider query, creates no transport and makes no transport call until the first has returned; afterwards it runs and ends with its own result. An SMS that both would have chosen is uploaded once. Three cases: `REGULAR` then `INCOMING`; `INCOMING` then `BROADCAST_INTENT`; `REGULAR` then `MANUAL`.
- [ ] AC-2 (what the waiting run finds):
  - (a) **Guard.** Given an SMS that arrives after the busy backup has chosen its SMS and while a second one waits, when the busy one ends, then the waiting one uploads that SMS, without a new trigger, retry or message.
  - (b) **Red** (U-084's plan, 2.5, case T1). Given a per-run limit of 1, watermark D, SMS a and b both dated D + 4 h and c dated D + 12 h, and a second backup that starts before the first has stored a, then over these two runs and the next one a, b and c are uploaded once each.
- [ ] AC-3 (order of arrival; **red**: nothing waits): Given a busy backup, when an `INCOMING`, a `REGULAR` and a `MANUAL` run arrive in this order, then they do their work in this order.
- [ ] AC-4 (the lock is always given back; **guard**): Given a run that ends (a) successfully, (b) with nothing to back up, (c) with `Result.retry()` after a `MailException`, (d) with `Result.failure()` after an unexpected exception, (e) as cancelled during an upload, or (f) after a refused login with status 400, a token refresh and a second fetch and upload, then a backup started afterwards does its work. In case (f) the run itself does not wait for its own lock. A run that waits for its backoff after (c) holds no lock.

### B. Cancel, switch-off, repeated starts

- [ ] AC-5 (cancel; **red**: nothing waits):
  - (a) Given a waiting run, when its job is cancelled, then it ends at once with a `CancellationException`, although the other one is still busy; it returns no `Result`, has made no provider query and no transport call, and writes `BackupWorker: run cancelled` once and no line `BackupWorker: unrecoverable error` (story U-074's rule). The next waiting run is served.
  - (b) Given a run that is cancelled while it is blocked inside an upload, when its replacement starts, then the replacement makes no provider query until the cancelled run has returned. The SMS whose upload was in flight and confirmed is not uploaded again.
- [ ] AC-6 (auto backup switched off while an automatic backup waits; **red**; the reading of SC-2): Given a waiting `INCOMING` run, and in a second case `REGULAR`, when auto backup is switched off before its turn, then at its turn it returns `Result.success()` with exactly one line beginning `BackupWorker: skipped, auto backup is off`, reads no message and makes no transport call, and the watermark, the record and its marker are as the busy run left them. A waiting `BROADCAST_INTENT` or `MANUAL` run does its work. The busy run is not stopped. An automatic run that starts with auto backup off still ends at once **without waiting**, also while another one is busy (contract Rule 4b).
- [ ] AC-7 (waiting is not a failed attempt; **guard**): A run never returns `Result.retry()` or `Result.failure()` because it had to wait. Given a run at attempt 4 or later that has to wait, when its turn comes, then it does its work and returns its own result (INV-3: the cap never refuses a start).

### C. What the owner sees

- [ ] AC-8 (a waiting backup from the screen; **red**; the recommended form of SC-1): Given a `MANUAL` run that waits,
  - (a) it has asked for the foreground before it waits, once, with the notification as today;
  - (b) it publishes a progress state for waiting, which `MainViewModel` maps to a backup state with `isRunning()` true, and the status row shows the waiting text, the label "Stop" on the backup button and a disabled restore button;
  - (c) pressing that button emits the cancel event and not a second backup request, and the run ends as in AC-5 (a); the screen shows "Canceled";
  - (d) a run that does not have to wait never publishes the waiting state, and after the wait the state is replaced before the first transport call or by the end of the run.

### D. The restore

- [ ] AC-9 (a restore and a Skip do not wait, and nobody waits for them; **guard**): Given a busy backup, when `RestoreWorker.doWork()` runs, then it inserts its SMS and ends while the backup is still busy. Given a restore that is held inside its work, when a backup starts, then the backup does its work and ends. Given a busy backup that is held inside an upload, when a `SKIP` run starts, then it stores its watermark and its record and ends with `Result.success()` while the backup is still busy, without a transport call. Given a Skip that is held inside its reading of the phone's SMS, when a backup starts, then the backup does its work and ends while the Skip is still held. What a backup that is still choosing makes of the SMS a Skip has marked is story U-084's and does not change (its plan, 2.1, row 14).

### E. Tests, proof and scope

- [ ] AC-10 (existing tests that change on purpose): The five places in four tests that run a backup inside another one on the same thread are rewritten as the table "Tests that change on purpose" says. Every other existing test passes unedited; if another one hangs or fails because of the lock, stop and report before editing it. Every test that can wait for the lock has a time limit or a lock of its own, so that a test that hangs fails by name and does not hold the lock for later tests of the same process. Shown by injection M-13.
- [ ] AC-11 (failing first, and each new test detects something): The new tests are written and run before the production edit; each result agrees with its label, and each red test fails for the reason given, not on a compile or fixture error. Each injection below is then applied alone by the protocol of story U-070's plan, section I8 (hash first, a write-ahead `APPLYING` line with the expected failing set, one edit, one targeted run, restore from the saved copy, hash and porcelain checked, a `restored` line), and recorded in `mutation-log.md`. Met when every injection is detected and every new test fails under at least one. No injection is present at a gate, a review or a commit.

  | Id | Injection (one change) | Must fail at least |
  |----|------------------------|--------------------|
  | M-1 | the lock is not taken | AC-1, AC-2 (b), AC-3, AC-5 |
  | M-2 | the lock is taken only around the upload, after the fetch | AC-1 |
  | M-3 | each worker has a lock of its own | AC-1 |
  | M-4 | a run that finds another one busy ends with success | AC-2 (a) |
  | M-5 | a run that finds another one busy returns `Result.retry()` | AC-7 |
  | M-6 | the lock is not given back after an exception | AC-4 |
  | M-7 | the wait stands outside the `try` of `doWork()` | AC-5 (a), the `run cancelled` line |
  | M-8 | no check of the setting after the wait | AC-6 |
  | M-9 | the check after the wait covers every type | AC-6, `BROADCAST_INTENT` and `MANUAL` |
  | M-10 | no waiting state is published | AC-8 (b) |
  | M-11 | the waiting state is always published | AC-8 (d) |
  | M-12 | `RestoreWorker` takes the lock | AC-9 |
  | M-13 | the lock is taken a second time after a refused login | AC-4 (f), by its time limit; no other test fails |
  | M-14 | a waiting `MANUAL` run goes ahead | AC-3 |
  | M-15 | a `SKIP` run takes the lock | AC-9, both Skip cases |

- [ ] AC-12 (scope, count, gate):
  - `git diff --name-only <start> <end> -- app/src/main` lists only files of the table "Affected Code". For `sdlc/artifacts/design`, `sdlc/artifacts/requirements`, `k9mail-vendored`, `gradle`, `settings.gradle`, `build.gradle` and `app/build.gradle` the same command prints nothing. There is no new preference key, unique name or dependency.
  - `git grep -h "@Test" <commit> -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"` is recorded at `<start>` and at the end, each with its commit id. The difference equals this story's added minus removed tests, each listed by name; tests of other changes are listed separately (REQ-MODERNIZATION-015 AC-13 as amended by CR-016). No fixed count is stated here.
  - `./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport` exits 0 at `<start>` and at the end, with 0 failed tests and no more skipped tests than at `<start>`. No coverage floor is lowered and no test is `@Ignore`d.
  - Device: the QA record says "not run", with the reason. How long a run waits on a phone, and when Android stops a waiting one, is not claimed.

### Integration Criteria

- [ ] IC-1 (one lock for all backups): Every run of the types `INCOMING`, `REGULAR`, `BROADCAST_INTENT` and `MANUAL` uses the same lock, whichever way WorkManager created its worker; a `SKIP` run does not take it. The lock is taken in exactly one place, on the path of `BackupWorker.doWork()`. `git grep` for its name over `app/src/main` at `<end>` shows the declaration, that one use and, if it is injected, its binding.
- [ ] IC-2 (nobody else takes it): `RestoreWorker.kt`, `worker/BackupTriggerWorker.kt` and everything under `scheduler/` are unchanged between `<start>` and `<end>`.
- [ ] IC-3 (the contract says what the code does): When the story closes, the approved texts of CNTR-MODERNIZATION-004, -005 and -006 hold the sentences of C-1 to C-6 as CR-020 words them, and the code does what they say. Checked by reading.
- [ ] IC-4 (the comments are true): The comment story U-083 put at its check ("The setting is read once …") says that the setting is read again after a wait. The comment at the lock names what it covers, that a restore and a Skip do not take it, and that it must not be taken twice.

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `service/BackupWorker.kt` (`doWork()`, `:118-177`) | Foreground request for `MANUAL` and `SKIP` (`:126-128`), then the cap check (`:133-142`; story U-081 removes it), then the `try` with the transport, the limit and the backup (`:150-167`). No lock | The lock inside the `try`, before `mailTransportFactory.create()` (`:154`); the setting checked again after the wait; the waiting state; IC-4 |
| `activity/MainViewModel.kt` (`:270-279`) | Maps the progress states `LOGIN`, `CALC`, `BACKUP`, finished and cancelled | The waiting state (SC-1) |
| `service/state/SmsSyncState.java`, `service/state/State.java` (`:77-84`) | No waiting state | One value, counted as running (SC-1) |
| `activity/StatusPreference.java` (`:228-258`, `:422-452`) | Nothing for a waiting backup | Text, colour, buttons (SC-1) |
| `app/src/main/res/values/strings.xml` | - | One English text (SC-1); other languages fall back to it |
| A file or Hilt module that holds the lock (only if the plan wants one) | - | P-2 |
| A new test class (working name `BackupsWaitTest.kt`), additions to `MainViewModelTest.kt` and `StatusPreferenceTest.java` under `app/src/test/java/com/zegoggles/smssync/activity/` | - | AC-1 to AC-9 |
| The three test files of the next table | A backup inside a backup | AC-10 |

### Tests that change on purpose
Five places in four tests (the brief; confirmed by the plan review, sixth re-check, section 4). With the lock the inner backup would wait for the outer one for ever.

| Test and place | File | Exists at `eb7f778b`? | Becomes |
|----------------|------|-----------------------|---------|
| `overlap_secondBackupInsideTheFirst_noRowLost_atMostTwice_thirdRunUploadsNothing`, two places: at the forward query (`:107`) and at the login (`:123`) | `LateVisibleSmsOverlapAndGuardsTest.kt` | yes (U-070) | The second backup starts beside the first and waits. Every row is uploaded **once** (today once or twice, `:110`, `:127-128`); the watermark assertions and the empty third run stay |
| `overlappingUpgradeSeeding_lateSmsUploaded` | `SmsProviderFaultsTest.kt` | no; story U-082 adds it | It guards the second look for the marker. It starts the second one below the lock, at the fetch, if the plan can keep the guard that way; otherwise it expects the wait, and the plan says what then guards the second look |
| `otherBackupsUploadAndPrune_newSmsUploaded` | `SmsRecordOverlapTest.kt` | no; story U-084 adds it | It guards the hearing of record entries: below the lock |
| `twoBackupsChooseAtOnce_bothHear` | `SmsRecordOverlapTest.kt` | no; story U-084 adds it | The same: below the lock |

The hearing and the record's own lock stay in the code: a restore still overlaps. After the rewrite the injections of U-082 and U-084 that these tests detect must still be detected; the plan names them from those plans and runs them again.

## Existing Behavior to Preserve

- Everything story U-084 delivers, its order of choice and upload included (frozen, ruling 153).
- Story U-074: a cancelled run is a cancellation, not a failure. Story U-081: the cap applies only where a run asks for a retry. Story U-083: at the switch-off a waiting *entry* (`ENQUEUED`, `BLOCKED`) is cancelled, a running one is not stopped.
- Story U-075: only `MANUAL` and `SKIP` ask for the foreground; a refused request does not end the run.
- `REPLACE` on a one-time type still cancels the running or waiting run of the same name.
- Upload first, then save (BUG-010); progress is saved per message.
- A backup that finds no other one busy behaves as before, with the same log lines, progress states and result.
- No address or message text in a log line, exception message or preference.

## Verification Steps

Run Gradle in a shell without `MSYS_NO_PATHCONV`.

1. **Start conditions** (Technical Context). Record `<start>` and the count; run the gate (AC-12).
2. **Failing first (AC-11).** Write the new tests; run them on the unchanged production code; compare each result with its label.
3. **Fix** in two parts, with a run after each: the lock, the cancellation and the switch-off, with the rewritten tests of AC-10 (AC-1 to AC-7, AC-9); then the screen (AC-8).
4. **Regression (AC-10).** Run the backup, restore, scheduler, view-model and status classes.
5. **Injections (AC-11)**, one at a time, and the re-runs named under "Tests that change on purpose". Read `mutation-log.md`.
6. **End.** Gate and commands of AC-12, IC-1 and IC-2. Commands that name `<end>` run on the committed state; before the commit the working-tree form is used and stated as such.
7. **Read** the production diff for IC-1 and IC-4 and the contracts for IC-3, and record the device line of AC-12.

## Platform Work Breakdown

| Platform | Scope | Agent |
|----------|-------|-------|
| Android (Kotlin and Java, coroutines, WorkManager, Robolectric) | The lock, the switch-off after a wait, the screen, the tests, the injections, the gates | Developer |
| Contract text | C-1 to C-6, by change record, **before** the build | Orchestrator, Artifact Librarian |
| Requirement text, BUG-032 | "Hand-overs", after the commit | Orchestrator |
| Device | None (AC-12) | - |

## Technical Context

### Start conditions (each with a stop rule)
1. **Stories U-074, U-081, U-082, U-083 and U-084 are done and committed,** and the plan is made against U-084's end text. U-085 has not started: it comes after this story. If not, stop and report.
2. **The contract change is approved.** Change record CR-020 takes CNTR-MODERNIZATION-004 to version 6, adds the sentence to CNTR-MODERNIZATION-005 (C-1 to C-6), as CR-018 did for version 5, and adds the state `WAITING_BACKUP` to CNTR-MODERNIZATION-006. If it is not approved and applied (`implemented`) at `<start>`, the build does not start.
3. **SC-1, SC-2 and SC-4 are ruled** before the plan. SC-2 decides the text of C-2, and SC-4 that of C-1.
4. **`doWork()` is as described:** the foreground request and U-083's check stand before the `try`; the transport is created as its first statement; the broad `catch` begins with `rethrowIfCancelled`; U-081 has removed the cap check at the start. If not, stop for a re-anchoring amendment.
5. **WorkManager is still 2.9.1 and kotlinx-coroutines 1.7.3** (`app/build.gradle:118`, `:155`). If not, the library facts are read again first.
6. **No other story is being built,** and the gate is green at `<start>`. If not, stop and report.

### Facts established (read)

| # | Fact | Source |
|---|------|--------|
| F-1 | One process: the app's manifests name no `android:process` | `git grep` over `app/src` at `eb7f778b`; U-084's plan, L4. That WorkManager starts its workers in the app's process unless told otherwise is recalled there, not read |
| F-2 | `INCOMING`, `BROADCAST_INTENT`, `MANUAL` and `SKIP` are one-time work with `REPLACE`. `REGULAR` is periodic with `UPDATE`; at HEAD the boot path still enqueues it once with `REPLACE`, until story U-076 | `WorkManagerScheduler.kt:153`, `:193-197`, `:281`, `:316`, `:357` |
| F-3 | The content trigger runs at most every 15 minutes; the incoming backup is due after a delay of its own, 1 minute by default | `WorkManagerScheduler.kt:116`, `:148`, `:232-236`; U-084's plan, 2.5 |
| F-4 | WorkManager 2.9.1 does not wait for the worker's thread when it stops or replaces a run. A run blocked in a call can therefore still store its upload beside the next run of the same name | plan review of U-084, fifth re-check, section 3 (class files) |
| F-5 | `rethrowIfCancelled` asks the state of the run's job; it writes `run cancelled` and throws again | `service/WorkerCancellation.kt:45-54`; its call in the broad `catch`, `BackupWorker.kt:172-173` |
| F-6 | After a refused login the same run fetches and uploads a second time | `BackupWorker.kt:277-279`, `:463-486` |
| F-7 | **A manual backup that waits would be invisible on the screen, and could not be stopped there.** `MainViewModel` emits nothing for a running entry without a progress state (`:254-256`), and the first state, `LOGIN`, is published after the fetch (`BackupWorker.kt:331`). The row keeps its old text. The backup button cancels only if the state is running (`StatusPreference.java:265-290`); otherwise it starts another backup, which replaces the waiting one | read at `eb7f778b` |
| F-8 | The status row ignores the states of background types except errors (`StatusPreference.java:234`), so a waiting automatic backup shows nothing, like a running one | read |
| F-9 | The button says "Stop" and the restore button is disabled only in the state `BACKUP`, not in `LOGIN` and `CALC` | `StatusPreference.java:242-244`, `:384-397` |
| F-10 | The notification of a manual backup says "Backing up" from the start of the run | `BackupWorker.kt:544-553`; `strings.xml`, `status_backup` |
| F-11 | A start is what counts as an attempt; a stop keeps the count, `REPLACE` begins at 0, and the end of a period resets `REGULAR`. WorkManager also delays stopped work, by 30 s × 2^(count − 1), at most 5 h | U-081's plan, the table of events and "What the fix does not solve" (class files of 2.9.1) |
| F-12 | IMAP: 30 s to connect, 120 s for each read. No limit for a write was found | `k9mail-vendored/src/main/java/com/fsck/k9/mail/store/RemoteStore.java:20-21`; depth check of U-084, S-13 |
| F-13 | The contract promises nothing on backups of different types | contract verification of U-084, re-check of A5, section 3 |
| F-14 | WorkManager 2.9.1's foreground service has no `onTimeout` method | depth check of story U-075 (`javap`) |

**What this story assumes of U-081** (planned, not built): the check at the start of `doWork()` is gone; a new `service/WorkerRetry.kt` with `retryOrGiveUp` decides where a run asks for a retry. A waiting run asks for none.

### What the lock removes, as a verifiable claim
U-084's four kinds, compared with the code before U-084 (U-084's plan, 2.5 and 10.6):

| Kind | Without a restore | Beside a restore | Shown by |
|------|-------------------|------------------|----------|
| A, a write inside the first reading | gone: only another backup could write there | stays | AC-1, AC-2 (b) |
| B, the upload ends early | gone: it also needs a write while the backup chooses | stays | AC-1 |
| C, an SMS appears after a backup has asked | gone in this comparison | stays | AC-2 (a) |
| D, another backup chooses meanwhile | gone | the overlapping form goes; "one after the other" stays | AC-1, AC-2 (b) |
| Two backups upload an SMS both had chosen | gone | gone | AC-1 |

*Evidence so far, all from simulation:* without a restore 0 of 200,000 orders in the planner's model and 0 of 200,000 further ones, 159,583 of them with equal dates; 0 of 500,000 in the plan review's. The tests show the mechanism; they do not repeat those orders.

**What the claim does not say.** It compares with the code before U-084. The accepted limit of the look-back stays (ruling 91): an SMS that becomes visible six hours or more below the watermark, or has to wait that long for a place of a per-run limit, is still missed. The lock can also delay a backup, and an SMS that waits longer can be passed by a restore. In 1,000,000 orders of the plan review one late SMS was lost because the second backup began later (O-E4); two of the planner's orders beside a restore are of that sort.

### Stated limits (accepted unless a scope concern is ruled otherwise)
1. **A blocked upload holds the lock** until its call returns, also after a cancel. Connecting and reading are bounded for each call (F-12); a write into a dead connection is not, nor are the token refresh, the calendar, the contacts and the provider. It can take many minutes (general knowledge, not tested). All later backups wait meanwhile; they are delayed, not lost. The lock lives in memory only, so it goes with the process. SC-6. **Corrected on 2026-12-25 by change record CR-023 (bug record BUG-049, its AC-5).** As this story was built, the second sentence was too favourable. The 120 s of F-12 hold for each single read from a connection, not for a call: a server that sent a byte before each 120 s was up kept a call, and with it the lock, without end. And a cancel did not end a blocked call, so the lock stayed taken until the call returned by itself or the process ended, and a backup started later no longer ran beside the blocked one, as it had before this story. From the close of bug record BUG-049 on, the worker closes a run's mail transport when the run is cancelled: a thread that waits for the mail server in a read or a TLS handshake returns, and the lock is free within 5 s. Not within the 5 s: a TCP connect in flight ends within its 30 s, a host-name lookup before it has the resolver's own time on top, and the adapter's pause after it has created a folder lasts up to 8 s; and a close that waits would hold the lock too (CNTR-MODERNIZATION-004, Rule 9, limit (5)). A write still has no limit, and on an encrypted connection, which is the app's default, a cancel does not end a blocked write either: for that case the first sentence of this limit holds as it stands. (Corrected on 2026-12-25 by change record CR-024, before bug record BUG-049 was built. The close at a cancel comes after a grace of 2 s in which the run's work may end by itself, and the 5 s hold that grace. After "limit (5)" this text said that no close that waits had been seen; one has been seen since, in a probe on desktop TLS: while the send buffer of an encrypted connection is full, a close does not end a read on it either, the lock is free at the earliest when that read ends by its own 120 s, and the thread that closes stays behind (Rule 9, limit (1)). A cancel can also leave a message on the server that is not recorded, so that the next backup stores it a second time: when what the run has in flight lasts longer than the 2 s (Rule 9). Added at the close of bug record BUG-049: what stays open is held by bug records BUG-056 (no watchdog for a blocked write, a full send buffer and the other calls that a close or a time limit does not end) and BUG-057 (a cancel during the first message of a backup can leave a second copy); in the check on a device of BUG-049 the pass of a backup's first message lasted 2.1 to 3.0 s, longer than the 2 s.) The server's answer then has a limit of 300 s, with the known gaps that Rule 7 of CNTR-MODERNIZATION-007 names; the token refresh, the calendar, the contacts and the provider are as stated above. The rule and its accepted limits stand in CNTR-MODERNIZATION-004 (version 7, Rule 9) and CNTR-MODERNIZATION-007 (version 4, Rule 7). Where they and this limit differ, they govern.
2. **Waiting is running, for Android.** An ordinary job may be stopped after about ten minutes, depending on version and load, and waiting also uses up the app's quota of run time (general knowledge, not tested). A stopped waiting run goes back to `ENQUEUED`, starts later and waits at the end of the line again. Behind a manual first backup of some hours an automatic one can go through this several times, each time with a longer pause (F-11). Inferred: a busy *automatic* backup is an ordinary job as well, so that Android's limit also bounds how long it normally keeps others waiting.
3. **Each such stop counts as an attempt:** after four, the first real mail failure of one-time work ends it without a retry (contract, Error Handling). SC-5.
4. **A manual backup that waits uses up its foreground time.** Android 15 allows about six hours a day for this type of service (recalled, story U-075); with F-14, what happens beyond that is not known. The wait makes it longer. This exists today for long manual backups; story U-073 raises WorkManager.
5. **A backup started from the screen is followed only while that screen lives.** `MainViewModel.onCleared()` ends the observation and the cancel path (`:340-346`). As today; a wait gives it more time to matter.

### Plan obligations
- **P-1.** Read in kotlinx-coroutines 1.7.3 that `Mutex.lock()` serves in order of arrival, can be cancelled while it waits, and passes the lock on if the waiting run is cancelled at the moment it is served. The brief and the depth check state it; it was not read for this story.
- **P-2.** Decide where the lock lives: a static object, or an injected singleton that changes the worker's constructor and the factories of the tests. IC-1 and AC-10 (a time limit or a lock per test) decide.
- **P-3.** Show how a test sees "it waits" without a fixed sleep, and that it does so in every run; for example a `doWork()` started in the test's own coroutine that has suspended when the start call returns. `LateSmsHarness.backup` uses `runBlocking` on the calling thread (`LateVisibleSmsFixtures.kt`) and cannot hold two runs.
- **P-4.** Derive AC-2 (b) by hand on U-084's end text. In T1 the first upload is stored while the second backup chooses; after the fix the second never reaches that point while the first is blocked, so the test must release the first in another way. If the case is not red at `<start>`, label it a guard and say why.
- **P-5.** Publish the waiting state only if the lock is taken, and keep the order of AC-3 although publishing suspends.
- **P-6.** Search every test for a second backup inside a first, also the tests U-081 to U-084 add; the five places are the ones known.
- **P-7.** Measure or bound the time a backup waits as far as unit tests allow, and state which sentences of the limits stay general knowledge.

### Implementation constraints
- No agent calls the external programs `diff` or `cmp` (decision appendix, Record 18). Scratch work stays outside the repository behind a guard (ruling 116). A re-download that Gradle's verification accepts is not a stop; a verification failure always is (ruling 81).
- The developer commits nothing and runs no device step.

### Placement
Sprint 025, right after U-084 (ruling 157) and before U-085.

## Scope Concerns (raised, not decided)

The criteria are written for the recommended option, SC-4 included since CR-020 (ruling 182).

| # | Question | Options | Recommendation | Who rules |
|---|----------|---------|----------------|-----------|
| **SC-1** | What does the screen show while a manual backup waits? With no change it shows nothing, and the button starts a new backup instead of stopping this one (F-7) | (a) A waiting state of its own: headline "Working", details "Waiting for another backup to finish…", button "Stop", restore button disabled. (b) Publish the existing state `CALC`: "Calculating…", can be cancelled, but untrue and the button still says "Backup". (c) No change | **(a).** Small, true, and the only one with a visible way to stop. Disabling the restore button also avoids the one overlap that is left. If (b) is ruled, AC-8 (b) and M-11 change and the five files for the screen drop out | Product owner |
| **SC-2** | Auto backup is switched off while an automatic backup waits. Is that run "running" or "waiting"? Rule 4b says a running one "MUST NOT be stopped by the switch" | *Reading 1:* it runs for WorkManager, so it goes on and uploads after its turn, perhaps long after the switch. *Reading 2:* it has not begun its work, so it counts as one that starts while auto backup is off, and ends with success at its turn | **Reading 2** (also the advice of the brief and of the contract gate). It fits the owner's decision PO-D: what waits does not run, what runs finishes. Rule 4b as written forbids it, so C-2 is needed first | Orchestrator, with the change record; the product owner is told |
| **SC-3** | The form of B-1. The brief names two that lose no SMS | (a) The second run waits. (b) It leaves a **stored** mark and ends, and the busy one looks once more before it ends; cheaper behind a backup of hours | **(a)**, bound by AC-1 and AC-2. (b) needs stored data, a rule for a dead process and one for types with different network constraints; it can be added later if limit 2 is seen on the phone | Orchestrator |
| **SC-4** | Does `SKIP` take the lock? Skip marks every SMS visible **at its turn** as backed up. It is offered only on a phone without a watermark (`MainActivity.java:395-396`), so in practice it meets a first backup that has stored nothing yet. If it then waits for that backup, an SMS that arrives meanwhile, after that backup has asked, is marked and **never uploaded**. Today Skip acts at once and that SMS is backed up. This is a new way to miss an SMS, derived by reading; the simulated orders contain no Skip | (a) Skip waits, as the brief says. (b) Skip does not take the lock: it uploads nothing, and U-084 already handles a Skip beside a running backup (its plan, 2.1, row 14) | **(b).** It keeps today's behaviour and "no new way to lose an SMS" (ruling 157). The criteria follow the brief until this is ruled; with (b) `SKIP` leaves the Terms and C-1, and AC-9 gets a Skip case | Orchestrator; the product owner is told |
| **SC-5** | Do stops while waiting count towards the limit of four? | (a) They count, stated as a limit. (b) They do not: the app would have to store its own count, because WorkManager raises it at every start | **(a).** The next trigger continues above the watermark, and each new message replaces `INCOMING` with a count of 0 (F-11) | Orchestrator, with the change record (C-3) |
| **SC-6** | Should a blocked upload be bounded? | (a) A known limit. (b) A time limit on writes in the vendored mail library, or a watchdog that closes the connection | **(a)** for this story. (b) is a change to the mail transport and a story of its own if a wait of many minutes is seen | Orchestrator |
| **SC-7** | The notification of a waiting manual backup says "Backing up" (F-10) | (a) Leave it. (b) A waiting text, changed when the turn comes | **(a).** A backup is indeed being made, by the other run, and the screen says the rest. (b) needs a second foreground request, which Android can refuse once the app is off screen | Product owner, with SC-1 |

## Not verified

1. Nothing was run for this story. "Red" and "guard" are derived.
2. The end texts of U-081 to U-084 are read from their plans, not from code: at `eb7f778b` none of the four is built.
3. The behaviour of `Mutex` (P-1), and everything marked general knowledge or recalled under "Stated limits".
4. The simulations were not repeated.
5. That the setting read after a wait is the new one: `Preferences` reads the shared preferences of the process at each call; inferred, and AC-6 shows it.

## Estimation Guidance

Production: about 20 to 40 lines in the worker, and small edits in up to five files for the screen. Tests: about 16 new ones and four rewritten; 15 injections plus the re-runs; about 20 Gradle runs in two sessions (estimated from the figures of U-083 and U-084). A safe place to stop is after the green runs, before the first injection. The hard part is a test that shows waiting reliably (P-3), not the lock. The plan's figures govern.

## Hand-overs after this story's commit (orchestrator; by change record where a text is approved)

1. **REQ-MODERNIZATION-020,** the note that U-084's plan hands over (its 10.3; not yet in the requirement at `eb7f778b`). "An SMS that two backups running at the same time have both selected" describes no case any more and goes. In "When a restore or another backup raises the watermark while a backup is choosing its SMS", "or another backup" goes too. The later sentence, "if a restore, another backup or that run itself puts the watermark six hours or more above it before the next backup", **stays**: a backup that follows can still do that. SC-4 is ruled (b): Skip can still raise the watermark beside a backup, and the note says so. The exact texts are close-out edits Z-4 to Z-7 of CR-020.
2. **DES-MODERNIZATION-014, D14:** a search at `eb7f778b` (overlap, two backups, side by side, at the same time, concurrent) and the texts of U-084's 10.2 find nothing on overlapping backups, so no correction is expected. Search again after U-084's change record. **DES-MODERNIZATION-005:** done before the build by CR-020 (its edits D-1 to D-8): the row on Rule 4b, a row on Rule 9, the port table and the binding invariants. At the close the rows are read against the tests as built.
3. **The owner's text in story U-084** ("After the next planned change (backups wait for one another) only cases beside a restore are left") becomes true, in its own sense: compared with the code before U-084. The advice to back up before a restore stays.
4. **BUG-032:** item 2 is answered (its AC-2). **Open:** items 1 and 4 (questions Q-1 and Q-2 to the product owner), 3, 5 and 6; and item 7, unless story U-074 has covered it.
5. **The contract's list "Code not yet at v6":** the item for this story (K-5) is deleted, then the list's first line, and the changelog entry is completed: close-out edits Z-1 to Z-3 of CR-020, with the conditions stated there. Z-8 removes the marker "Not yet in the code" from CNTR-MODERNIZATION-006.

## Supporting Documentation

- `sdlc/artifacts/build/sprints/sprint-025/U-084/plan.md`: 2.1, 2.5, 10.3, 10.5, **10.6**. In the same folder: `expert-depth-check.md` (re-check of A5, section 3: S-12, S-13, C-11, C-12; section 4: C-14; re-check of A4, section 4), `contract-verification.md` (re-check of A5, section 3), `plan-review.md` (sixth re-check, section 4; fifth, sections 3, 5 and 7).
- Stories U-083 and U-084 in `sdlc/artifacts/build/sprints/sprint-025/`; `sdlc/artifacts/build/sprints/sprint-025/U-081/plan.md`.
- Decision appendix `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md`: rulings 91, 119, 153, 157 and 162; Record 26 (PO-D).
- `sdlc/artifacts/build/change-records/CR-018-cntr-004-v5-cancellation-waiting-backups-retry-cap.md` (the model for the contract change).
- REQ-MODERNIZATION-020 (its bound W; the note of hand-over 1); REQ-MODERNIZATION-015 AC-13 as amended by CR-016. This story changes no criterion of a requirement.

## Integration Contract References

CNTR-MODERNIZATION-004 v6 (by CR-020; v5 when this story was written) (`sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md`), CNTR-MODERNIZATION-005 (`sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-005-backup-broadcast.md`) and CNTR-MODERNIZATION-006 (`sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-006-sync-state-repository.md`). **This story edits none of them.** The third one fixes the name and the meaning of the waiting state of AC-8, `SmsSyncState.WAITING_BACKUP` (CR-020, ruling 183); the plan chooses the name of the worker's progress constant. Change record CR-020 makes version 6 of the first; it is additive: no signature, `BackupType` value, `SchedulerState` variant or invariant changes. **The texts of the contracts, as CR-020 words them, govern; the table below is the proposal they came from,** with line numbers of an earlier state. CR-020 lists where the two differ ("How the ids map"). Proposed texts:

| # | Clause today | Change |
|---|--------------|--------|
| C-1 | Validation Rules (`:335-348`): nothing on backups of different types | New **Rule 9:** "At most one backup run reads, chooses and uploads at a time in the process, whatever its type. A run that finds another one busy MUST wait, in order of arrival, and then run; it MUST NOT fail, ask for a retry or end because another one is busy. The wait MUST be cancellable. A run that was cancelled or stopped counts as busy until it has returned. A restore neither waits nor is waited for." (With SC-4 (b): "`SKIP` likewise.") |
| C-2 | Rule 4b (`:344`): "an automatic backup that is running MUST NOT be stopped by the switch. An `INCOMING` or `REGULAR` run that starts while auto backup is off MUST end at once …" | Added after it: "A run that is waiting for its turn (Rule 9) has not begun: although WorkManager reports it as `RUNNING` and `cancelWaitingAutomatic()` leaves it alone, it counts as one that starts while auto backup is off. If auto backup is off when its turn comes, it MUST end with `Result.success()`, without reading messages or connecting." |
| C-3 | Error Handling (`:357`): "A stopped run counts as a run attempt. … after four stops by the system, the first real mail failure of one-time work ends it as failed without a retry" | Added: "Stops while a run waits for its turn (Rule 9) count too, so a long backup makes this limit easier to reach." |
| C-4 | "Immediate": `scheduleImmediate` (`:92-96`), `scheduleManual` (`:97-108`), Rules 3 and 8 (`:341`, `:348`) | One sentence at Rules 3 and 8: "'Immediate' and 'no delay' describe the enqueueing; the run itself may have to wait for its turn (Rule 9)." |
| C-5 | CNTR-MODERNIZATION-005: "enqueues an immediate backup" (`:107-109`) and the post-condition (`:224-225`) | The same sentence at the post-condition. What a sender can observe does not change |
| C-6 | Known gap (`:358`), Versioning (`:306-317`) | "A waiting run is reported as `RUNNING`; for a backup started on the screen the worker publishes a progress state for it" (per SC-1); version 6 with its changelog entry; the list "Code not yet at v5" gets the new version in its name and an item for this story, deleted when it closes |

Checked and unchanged (contract verification of U-084, re-check of A5, section 3): INV-1 to INV-4, Rules 5 and 7, and "What the worker does when its job is cancelled", which already covers a cancel while waiting.

## Implementation Notes
<!-- Added by agents during build -->

**Orchestrator note, 2026-12-23 (story U-076 closed):** the story's facts F-2 and F-3 and its opening quote cite lines of `WorkManagerScheduler.kt` as they were before U-076; F-2's "until story U-076" is over. The planner reads the file again. Story U-083 receives a waiting test worker and a test of a running regular backup under a restart's registration (ruling 169), which this story's tests can build on.

**Orchestrator note, 2026-12-23 (story U-078 closed):** the app's description of "Incoming schedule" now ends "… or tap Backup to back up now", and the README says "tap Backup to back up at once". If this story makes a manual backup wait behind a running one, both sentences are kept true or changed in the same story (code review and QA of U-078).

**Handed over by story U-083 at its close (2026-12-24; decision appendix, Record 67). To be planned with this story:**

1. **A regular backup that was left running after auto backup was switched off** (U-083, the owner's decision that a running backup finishes) **overlaps a manual backup the user starts meanwhile** (U-083 code review W-1): `startBackup` has no guard and the screen shows nothing of the regular run; an SMS can be uploaded twice. The same overlap exists whenever auto backup is on. This story's waiting closes it for backups. Its decision B-4 leaves restores out: a restore beside such a run is on the owner's list.
2. **A test of the step from the settings switch to the settings event** (U-083 code review W-2; declined there by Amendment A4): the real `MainSettings` in a themed host activity, `performClick()` on the auto-backup preference, the main looper idled, then the stored value false and `cancelWaitingAutomatic` on a mock scheduler; its injection is another key in `addPreferenceListener`. Sketch and reasons: U-083's plan, section 8.5. It would be the first test that brings a settings fragment to its resumed state. Until it exists only a device check covers that wiring.
3. **Two tests of the start rule** (U-083 QA, Q-1): a rule that also ends an automatic run when its own schedule is "Never" (the stored value -1) passes all 977 tests. One test per automatic type with auto backup on and that type's schedule at -1 would catch it: the run is not ended by the rule.

**Handed over by story U-082 at its close (2026-12-24):** BUG-035, item 2 says "with or after U-082". U-082 did not take it, because `BackupWorker.kt` was outside that story; no story carries it yet, and this one is the next to edit that code (security review of U-082). To be decided when this story is planned: taken here, or given a story of its own.

**Handed over by story U-084 at its close (2026-12-24; decision appendix, Record 71). To be planned with this story:**

1. **Two test gaps** (code review of U-084, W-2 and W-3): no test fails if the condition `raised == watermark` is removed at `BackupItemsFetcher.java:220` (it matters when a contact group is set); none fails if the record's lock is removed from Skip or from the end of a selection (both are right by reading).
2. **What this story removes and what it does not:** of the kinds of loss that remain after U-084 (ruling 162, and the order of ruling 175), those that need a second backup beside the first go when backups wait for one another; those beside a restore stay (this story's decision B-4 leaves restores out; the owner's open question, plan of U-084, SC-14: should a restore wait for, or refuse to start beside, a running automatic backup that nothing on the screen shows).
3. **Another app can start a backup and cut it off by starting it again** (security review of U-084, S-5; BUG-032 item 2, BUG-035): through the main screen this also hits the owner's own manual backup. Waiting instead of replacing changes that: say how.
4. **Start blobs after U-084:** `service/BackupWorker.kt` `30479589add1695a439adfcf3de5407beefe9b6f`, `service/RestoreWorker.kt` `f5b9c5e5c2a7f12dc30c51dba15560a86c653d09`.

**Orchestrator note, 2026-12-24 (the product owner's decisions PO-N and PO-O; ruling 182; decision appendix, Record 77): this story's scope concerns are settled. Binding on the change record, the plan and the developer.**

- **SC-1, decided by the product owner on 2026-12-24: option (a), "Waiting state".** While a manual backup waits its turn the screen shows the headline "Working", the details "Waiting for another backup to finish…", the button says "Stop" and cancels the waiting backup, and the Restore button is disabled. AC-8 stands as written.
- **SC-7, decided by the product owner on 2026-12-24: option (a), "Leave it".** The notification of a waiting manual backup keeps "Backing up"; no second foreground request.
- **SC-2 (ruling 182): reading 2.** An automatic run that is waiting for its turn has not begun: if auto backup is off when its turn comes, it ends with success without reading messages or connecting. The contract's Rule 4b gets the sentence of C-2 by the change record. The owner was told on 2026-12-24.
- **SC-3 (ruling 182): option (a).** The second run waits (AC-1, AC-2). The stored-mark form is not built.
- **SC-4 (ruling 182): option (b).** `SKIP` does not take the lock: it acts at once, as today, and story U-084 already handles a Skip beside a running backup. `SKIP` leaves the Terms and C-1 ("`SKIP` likewise" is added to Rule 9's last sentence), and AC-9 gets a Skip case. The owner was told on 2026-12-24.
- **SC-5 (ruling 182): option (a).** Stops while a run waits count as attempts; stated as a limit (C-3).
- **SC-6 (ruling 182): option (a).** A blocked upload holds the lock until its call returns; a known limit of this story. A time limit on writes in the mail transport would be a story of its own. (Added on 2026-12-25 by CR-023: bug record BUG-049 cures the cancel for a thread that waits in a read or a TLS handshake, and gives the server's answer a limit (rulings 208 to 210). A write keeps no limit, and on an encrypted connection a cancel does not end it. The limit as corrected: "Stated limits", 1.)
- **The restore (the product owner, 2026-12-24, PO-P): "Later story: show and block".** This story stays as planned for backups only (bound decision B-4). A later story makes the screen show when any backup is running, automatic ones included, and stops a Restore from starting until it has finished. Recorded in BUG-032, item 4.
- **Start (updated):** the commit that closes story U-087 or a documentation commit on it. Stories U-074, U-081, U-082, U-083 and U-084 are done; `service/BackupWorker.kt` is at U-084's end blob `30479589add1695a439adfcf3de5407beefe9b6f` and `service/RestoreWorker.kt` at `f5b9c5e5c2a7f12dc30c51dba15560a86c653d09`; 1017 tests. The contract CNTR-MODERNIZATION-004 is at version 5 **without** a list "Code not yet at v5" (story U-083's close removed it): the change record for version 6 writes the list anew for this story's item.
- **After this story:** BUG-045 (the status line after a backup) is fixed next, by the owner's decision of 2026-12-24 (PO-Q); then story U-085.

**Orchestrator note, 2026-12-24 (rulings 184 and 185; decision appendix, Record 79): the plan is written and gated.** Contract verification PASS; depth check PASS with recommendations; plan review FAIL at iteration 1 on one Blocker (a rewritten test started its busy backup as an automatic type while auto backup is off by default in that test class, so the run would never have reached the point where it is held), PASS at iteration 2 on Amendment A1. No reviewer found a fault in the production design. Binding on the developer in addition to the plan's text:

- **Planned size:** one new production file (`service/BackupTurn.kt`: one lock for the process), edits of `BackupWorker.kt` and of five files for the screen and its string, one sentence in `README.md`; 32 new tests in three new files (20 fail first, 12 guards); five places in four existing tests rewritten as this story's table says; 22 failure injections and seven re-runs of injections of stories U-082 and U-084; 34 Gradle runs in two sessions (4 and 30); 1017 tests at the start, 1049 at the end.
- **Ruling 184: the plan's scope concerns SC-1 to SC-9 are accepted as the planner recommends.** Two labels differ from this story's (AC-2 (a) has a guard and a red test; AC-7 is red); six injections beyond the fifteen; the README sentence; a second start of a manual backup shows "Calculating…" once more; the screen tests have a class of their own; the device check is done once, as optional evidence. **Not taken in this story:** the test of the settings switch that story U-083 handed over (to the later story on what the screen shows, PO-P; noted in BUG-039), BUG-035 item 2 (a small story after U-085), and story U-084's two test gaps (to story U-085).
- **Ruling 185:** a test that the second fetch and upload after a refused login stand inside the turn is added; it also fails under injection M-13, whose cell in AC-11's table ("no other test fails") is read as the least that must fail.
- **Read in the libraries by the gates, not assumed:** the lock serves waiters in order of arrival and a newcomer cannot overtake; a cancel that races with the hand-over passes the lock on; WorkManager keeps a worker's progress across a stop, so a manual run that has waited, and every start after the first of a manual run, publishes `CALC` before anything else (corrected at the close: the first start of a run that does not wait publishes nothing before its login, as before this story; code review, O-5).
- **Stated limits found by the gates (no code change; for the later story on the screen, PO-P):** if the screen is closed while a manual backup waits and the process lives on, the row shows the waiting state after reopening until the process ends; from the row nothing can be started meanwhile ("Stop" then cancels nothing, Restore stays disabled). The same happens today with a running backup's state; a wait makes it more likely. After a rotation during the first states of a run the button's label and the Restore button are as for an idle row until the next state arrives; the button still cancels.
- **Met by reading and not tested** (the log says so): a broadcast that replaces a waiting broadcast, as one sequence.
- **Not verified before the build:** none of the 32 new or the rewritten tests has run on Robolectric. The test most likely to surprise is the one that drives a waiting manual backup through WorkManager's real threads and the bound status row. A test that does not behave as planned stops the build; no test is adjusted.
- **For story U-085** (it receives `LateVisibleSmsOverlapAndGuardsTest.kt`): the comment above that class still says its two overlap tests run "on one thread"; since this story the first backup of one of them has a thread of its own (plan review, N-1).

**Orchestrator note, 2026-12-24 (story closed; rulings 186 and 187; decision appendix, Record 80).**

- **Built as planned, in three developer sessions.** Code commit `4f1d4fae`: one new production file (`service/BackupTurn.kt`), edits of `BackupWorker.kt` and of five files for the screen and its string, one sentence in `README.md`; 32 new tests in three new files; five places in four existing tests rewritten. 1049 tests, 0 failures, 2 skipped (1017 at the start). 34 failure-injection runs (25 injections, seven re-runs of injections of stories U-082 and U-084, two repeated after Amendment A2), all `detected` with exactly their planned sets. 41 Gradle runs by the developer, one by QA; no repeat.
- **Ruling 186: the code review's one "Should" was closed before the close, in the tests only (plan Amendment A2, session 3).** A turn that was not given back on the path "an automatic run waited and finds auto backup off" would have passed every test, because the test fixture freed the turn silently. Now both tests of that path end with a backup that must be served, and the fixture fails a passing test if it had to free the turn by force (32 tests use it). The whole suite stayed green with the stricter fixture, and the lines that take the turn away were never executed in the end gate. The amendment had no plan gate of its own; the code review's second pass and QA read it.
- **Ruling 187: package `preferences` reads 481 or 476 covered lines of 574 from this story on** (476 when the five timing-dependent lines of `CredentialMigrationGate.java` are missed; BUG-039, item 3). The five lines more than before are `Preferences.getMostRecentSyncedDate()` (four, through the status row the new screen tests bind) and `Preferences.java:205` (through `autoBackupOn_regularScheduleNever_backsUp`). Package `activity`: 295 or 294 of 1016 here, with the ten ruled lines of BUG-039, item 4, as before.
- **The device check (plan section 9a; optional evidence) was not run:** the virtual device had too little free storage to install the build (`evidence/device-check.txt`). Freeing storage on the device is the owner's. Nobody has seen the waiting state on a screen; the unit tests bind the status row and read its texts, buttons, icon and progress bar. AC-12's device line is "not run", as the criterion says.
- **This story's limit 1 is worded too favourably, and a bug record follows from it: BUG-049 (medium).** The limit says a blocked read ends after 120 s; that holds for each single read from the socket, not for a server command (fact F-12 says "for each read", correctly). A run whose thread is blocked in the mail library keeps the turn when it is cancelled, so every later backup waits until the app's process ends; before this story a new start ran beside the hung one. Nothing is lost; automatic backups are silently late. The owner's remedy until BUG-049 is fixed: force-stop the app, open it and back up. The corrected wording of this limit and of the contract's "Accepted limit" comes with BUG-049's change record (its AC-5): CR-023, of 2026-12-25 ("Stated limits", 1, above; CNTR-MODERNIZATION-004 version 7, Rule 9). The remedy named in this note stays after BUG-049 wherever a limit of that Rule 9 ends only with the process, above all for a backup whose upload is blocked in a write on an encrypted connection (ruling 210).
- **Hand-overs done at this close:** the contract's close-out edits Z-1 to Z-8 of change record CR-020 are applied (hand-overs 1 and 5 above); BUG-032 item 2 is answered and item 3 has an addendum; BUG-035 item 1 has an addendum; BUG-039 has the coverage figures and the test of the settings switch that this story did not take; story U-085 has the comments, the test name and the time limit for older tests; story U-073 has what must be read again when the coroutine and WorkManager libraries are raised. For the later story on what the screen shows (PO-P): the list in the decision appendix, Record 80.
- **Hand-over 2 above, read at the close:** DES-MODERNIZATION-005's rows on Rule 4b and Rule 9 name no tests (contract verification, point 8), so no text follows a test name; DES-MODERNIZATION-014 holds nothing on overlapping backups.
- **Not verified by anyone:** anything on a device, among it what Android and WorkManager do to a waiting run on a stop; the lock's fairness beyond the orders the tests force (read in the library's class files by two gates and the code review).

**Orchestrator note, 2026-12-24, after the close (decision appendix, Record 85): the device check of plan section 9a is done.** The owner allowed the orchestrator to fix the virtual device's storage. With the build of BUG-045's end commit (this story's lock, worker and status row unchanged in it), a manual backup tapped while a broadcast backup uploaded five SMS logged "waiting for another backup to finish (type=MANUAL)", and during the wait the screen showed "Working", "Waiting for another backup to finish…", the button "STOP" and a disabled "RESTORE"; the manual run went after the broadcast run had ended (`U-086/evidence/device-check.txt`, two runs). Not shown on a device: "Stop" pressed during a wait, a long wait, a stop by the system.

## Review Findings
<!-- Summarized from workspace artifacts -->

- **Plan gates** (`U-086/plan-review.md`, `contract-verification.md`, `expert-depth-check.md`): contract verification PASS; depth check PASS with recommendations; plan review FAIL at iteration 1 on one Blocker in a rewritten test (its busy backup was an automatic type while auto backup is off by default in that class), PASS at iteration 2 on Amendment A1. No fault found in the production design.
- **Code review** (`U-086/review-code.md`, two passes): PASS both times. Pass 1: one "Should" (S-1: a turn not given back on the switch-off path would pass every test) and one "Could" on the waiting row (C-1), both closed by Amendment A2 and confirmed at pass 2. Open and handed over: C-2, O-1, O-2 (story U-085). The lock is given back on every way out; five ways out are taken by no test with the fixture and leave through the same `finally`.
- **Security review** (`U-086/review-security.md`): PASS; no Critical or High. S-1 (Medium): a hung network call keeps the turn until the process ends: BUG-049. S-2 (Low, accepted): broadcasts can delay but not stop the owner's backups; each joins the end of the line. S-3 (Low): BUG-035, item 1. S-4 (Low): a waiting state that stays on a reopened screen: the later story on the screen (PO-P). I-1: BUG-032, item 3.
- **QA** (`U-086/qa-results.md`): PASS; 16 of 16 criteria; its own gate run green (1049 tests, 0 failures, 2 skipped); five injections applied to a copy and compared with the log; AC-12's device line "not run".

## Notes

**Contradictions between the sources, and which one this story follows.**
- BUG-032 suggests that the second run ends as "nothing to do"; ruling 157, the later one, forbids giving up (B-1).
- The brief puts `SKIP` under the lock, and ruling 157 speaks of "no new way to lose an SMS": the two do not go together (SC-4).
- Story U-083 says that the setting "is read once, at the start" (its AC-9). After this story it is read a second time after the lock has been obtained. A backup that has begun its work is still not cut short.
