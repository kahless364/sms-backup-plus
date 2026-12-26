---
artifact_type: qa-results
story_id: "U-089"
verdict: "PASS"
agent: "QA Analyst"
timestamp: "2026-12-26T20:49:00Z"
ac_total: 16      # AC-1 to AC-11, IC-1 to IC-5
ac_passed: 16     # 8 met as written; 8 met by a ruling's reading, on the working tree, or as far as due; see "How I counted"
ac_failed: 0
tests_run: 1220   # QA's own gate run; the test task was executed (not up to date); the result files were written by that run
tests_passed: 1218   # 0 failures, 0 errors, 2 skipped, as at the start
---

# QA Validation: U-089

## Verdict: PASS

No criterion is unmet. Eight of the sixteen are met as they are written. Eight are met only with a reading that a ruling of the orchestrator records, on the working tree in place of a commit that does not exist yet, or as far as they are due before the close. The table names the ruling for each.

**What this PASS does not say** (in full under "Shown by Nothing"):

- **Nobody has seen the notification,** on a device or an emulator. Its text, its form for a locked screen, the tap and its removal rest on tests under Robolectric.
- **No backup failed for a day.** The 24 hours are shown with a clock that the tests set.
- **A refused notification permission on Android 13 and later was tested by nobody.** The tests switch the app's notifications off and block the channel.
- **Two attempts that end at the same moment were not tested by the build.** The plan's depth check ran them outside Gradle.
- **That no notification comes does not prove that backups work** (the contract's limits (1) to (3); security review, S-2).
- The product owner has answered none of the working assumptions WA-1 to WA-5.

**State validated:** the working tree on `b0105ea6`, uncommitted: 4 changed and 5 new files under `app`. The plan's tool (`python -B -I -X utf8 sdlc/artifacts/build/sprints/sprint-025/U-089/evidence/tools/u089.py state final`) printed nine lines `ok` each of the two times I ran it, the second time after my gate run. The code at HEAD is that of `83d6272f` (`git diff --name-only 83d6272f HEAD` over `app`, `k9mail-vendored` and the build files prints nothing). I wrote this file and `evidence/qa-gate.txt`; I staged and committed nothing, ran no injection and no device.

### How I counted

- **Met as written (8):** AC-2, AC-4, AC-5, AC-6, AC-9, AC-11, IC-3, IC-4. Clauses of AC-2, AC-4, AC-5 and AC-6 that rest on reading are named in the table. AC-11 is met by its own last clause: the part with the notification is "not run", with the reason.
- **Met by a ruling's reading, on the working tree, or as far as due (8):** AC-1 (231 (3)), AC-3 (231 (2)), AC-7 (231 (6)), AC-8 (231 (3) to (6), 234 (1)), AC-10 (231 (7); there is no end commit yet), IC-1 (231 (2)), IC-2 (231 (1)), IC-5 (234, 235, 237; the close-out waits for the close).

**Which numbers govern:** 56 tests and 41 injections (rulings 231 (5) and 234 (1)), not the story's "about 30" and 33. CNTR-MODERNIZATION-004 is at version 9 (ruling 230 (4)), where the story's C-6 leaves the number open.

## The Gate Run

One run, from the repository root, in a shell without `MSYS_NO_PATHCONV`:

`./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest --rerun :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport`

| What | Result |
|------|--------|
| Gradle | `BUILD SUCCESSFUL in 2m 7s`, exit 0; start 20:42:24Z, end 20:44:33Z. `157 actionable tasks: 4 executed, 153 up-to-date` |
| Tasks executed | `:app:testDebugUnitTest`, `:app:lintVitalRelease`, `:app:jacocoTestReport`, `:app:jacocoTestCoverageVerification`. Compile and assemble tasks were up to date |
| Were the tests executed by this run? | **Yes.** The suites' own time stamps run from 20:42:45Z to 20:44:25Z, and the 121 result files were written at 20:44:28Z, inside the run's window |
| The XML results, counted with a script of my own | 121 files, 1220 tests, 0 failures, 0 errors, 2 skipped |
| The three new classes | `BackupFailureCountTest` 36, `BackupFailureNotificationTest` 18, `FailureNoticeSwitchOffTest` 2; each 0 failures, 0 errors, 0 skipped |
| The two skipped | `AppTest.shouldGetVersionName`, `AuthPreferencesTest.u012_robolectricSmoke_encryptedPrefsSecretStore_migrateFromPlaintext` |
| The known timing fault | `AuthPreferencesTest`: 46 tests, 0 failures. No repeat was needed |
| Coverage of my run's report (lines) | `service` 1688/1845, `preferences` 533/626, `com.zegoggles.smssync` 22/29: the figures of `evidence/I6-gate-coverage.txt`. `BackupFailureNotice.kt` 78/78 lines and 44/44 branches |
| A repository's refusal | none (no 403, 429 or "Could not GET") |
| The debug APK | SHA-256 `33e63189d47e0fbdba5c7ed8bdc8e09d111fb2fe61b523997519f19b4a9163bd`: that of `evidence/I6-final.txt` and of the device record |

The output is saved through the sanitizer as `sdlc/artifacts/build/sprints/sprint-025/U-089/evidence/qa-gate.txt` (243 lines). It has JaCoCo's note that the execution data of `MainActivity` does not match, which story U-088's gate run printed too.

## Acceptance Criteria Results

Short names. Under `app/src/main/java/com/zegoggles/smssync/`: **notice** = `service/BackupFailureNotice.kt`, **worker** = `service/BackupWorker.kt`, **store** = `preferences/DataTypePreferences.java`, **app** = `App.java`. Under `app/src/test/java/com/zegoggles/smssync/`: **C** = `service/BackupFailureCountTest.kt`, **N** = `service/BackupFailureNotificationTest.kt`, **bench** = `service/BackupFailureTestBench.kt`, **A** = `FailureNoticeSwitchOffTest.kt`. "C2 `:60`" is the log's test id and the test's line. "Red" = `evidence/I1-red.txt`; M-n = `evidence/M-n.txt`. Every test named passed in my gate run.

| AC | Status | Evidence |
|----|--------|----------|
| AC-1 | **Met; (i) by ruling 231 (3):** no process is ended. | Case by case in the next table. The rule: notice `:92`, `:113-139`; auto backup is read when the attempt ends (`:92`); the notification: `:123-138` |
| AC-2 | **Met.** The restore rests on reading. | (a) One test for each reason, through `doWork`: C16 to C21 (C `:214`, `:222`, `:230`, `:233`, `:236`, `:241`), each red, and under M-23, M-1 or M-11, and M-12 for the unexpected exception. (b) C22 `:247` (M-34), C23 `:258` (M-14), C25 `:283` (M-28), C26 `:291` and C27 `:299` (M-13), C28 `:307` (M-22), C29 `:314` (M-30), C34 `:337` and C35 `:345` (a Skip and a switched-off run; M-16). **Restore, by reading:** `attemptEnded` has one caller, worker `:145`, and `RestoreWorker.kt` is unchanged |
| AC-3 | **Met; (a) by ruling 231 (2):** a success that a cancelled run returns ends no stretch. | (a) notice `:90-91`, `:101-107`; store `:415-419`. C30 to C33 (C `:324-333`), one for each type; M-7, M-15, M-29, M-35; C24 `:271` for the ruling. (b) C34, C35. (c) app `:388`, notice `:77-82`, store `:425-429`. A1 (A `:51`) with the real `App`: red, M-17; A2 (A `:60`): M-36. The count's new start: C15. (d) store `:478`, `:481-482`. C36 `:357` (M-24), N8 `:125` (M-24). **By reading:** that Reset and the account's removal call `clearLastSyncData()` (`activity/fragments/MainSettings.java:82`, `:94`), and that a complete backup removes a notification **without** a stretch (notice `:106`; Issues, 1) |
| AC-4 | **Met.** | (a) notice `:186-202`; `app/src/main/res/values/strings.xml:53-56`; the kinds' names `:294-296`. N1 `:48`, N2 `:58`, N3 `:67`, N4 `:79`: title and text compared whole. (b) notice `:88`, store `:436-443`. N5 `:91` (M-18), N6 `:101` (M-31), N7 `:111` (M-37), N8 `:125`. **By reading:** an attempt that ended on another failure dates no kind (`goneThrough` is filled only at a pass's end, worker `:907-910`). (c) N9 `:136` (M-38, with the folder's name only); nothing else goes into the text (notice `:186-202`). No file under `values-*` has the new names |
| AC-5 | **Met** as far as the app's side goes. What Android does with it, nobody has seen. | (a) notice `:162-165`, `:175-176`; N10 `:147` (M-19). (b) notice `:158-161`, `:171-172`; N11 `:154` reads the target, the immutability and the auto-cancel flag (M-39, M-27). (c) notice `:206`, `:166`; N12 `:163` (M-26 for the id). Channel and "not ongoing" stand in the same compared text and were not made to fail by themselves |
| AC-6 | **Met.** The clause "Android 13 and later: the permission is refused" rests on reading. The channel is one check in the same place, so limit 7 falls away. | notice `:124-128`, `:146-148`, `:131-136`, `:66-68`. N13 `:171` (M-20), N14 `:181` (M-20), N15 `:191` (M-33), N16 `:202` (M-40), N17 `:213` (M-21), N18 `:225` at API 35 (M-20). The same platform question covers the permission: the depth check read that in Android 15's class files; I did not. No new request: `activity/` is unchanged |
| AC-7 | **Met by ruling 231 (6):** no new test. | `BackupWorkerForegroundTest` (12 tests, `automaticTypes_doNotRequestForeground` and `userStartedTypes_requestForegroundOnce` among them) passed in my run, unedited. The foreground condition is as before (worker `:158-160`). `RestoreWorker.kt`, `MainViewModel.kt` and `StatusPreference.java` are unchanged. One `.notify(` in the app (notice `:130`) |
| AC-8 | **Met by rulings 231 (3) to (6) and 234 (1).** | See "The Injections as Proof". Clock: worker `:133`; bench `:262`; no test waits. Red run before the production edit, on a version that does nothing: 45 of 56 failed, as planned |
| AC-9 | **Met.** | `git diff --name-only HEAD -- app/src/test` prints nothing. No existing test failed in I3, I6 or my run |
| AC-10 | **Met on the working tree; the test class in the root package by ruling 231 (7).** The commands with `<end>` cannot be run yet. | See "AC-10 and IC-3 by My Own Commands" |
| AC-11 | **Met by its last clause.** I cannot check the record against a device. | `evidence/device-check.txt`. See "The Device Check" |
| IC-1 | **Met by ruling 231 (2):** a result returned while the run's job is cancelled does not pass the place either. | worker `:135-148`. `resultOf` (`:151-198`) is the only source of a result; both ends because auto backup is off (`:167`, `:221`) and the broad catch (`:193-197`) are returns of it. C21 with M-12, C35 with M-16, C22 with M-34 |
| IC-2 | **Met by ruling 231 (1):** one question to WorkManager's `Result`, whether it is a retry. | worker `:145`; the rest from `BackupAttempt` (worker `:864-911`), read at notice `:88-92`. No output data and no exception's text is read |
| IC-3 | **Met.** | `git diff --numstat HEAD` prints nothing for the named files, `activity/`, `mail/transport/` and `scheduler/`. The result is held at worker `:137` and returned at `:147`; the diff of the old body is its head, the moved first statement and one comment |
| IC-4 | **Met.** | worker `:133` (the system's time), read once at `:145`; the only place that sets it is bench `:262` (searched). The 24 hours: a private constant, notice `:208` |
| IC-5 | **Met as far as due; rulings 234, 235 and 237 name the sentences that are not right yet.** | See "Behavioral Contract Verification" and "CR-026's Close-Out" |

### AC-1, case by case

| Case | Status | Test, and where it was seen failing |
|------|--------|-------------------------------------|
| (a) | Met | C1 `:51`, a guard. M-1: `expected: none`, `but was : … @T+2h` |
| (b) | Met, both | C2 `:60` at exactly 24 h: red, M-2 (`but was : none`). C3 `:69` at 26 h: red, M-3 |
| (c) | Met | C4 `:78` and C5 `:88` (after a swipe). M-6: the notification of T+50h appears |
| (d) | Met | C6 `:98`. First line under M-1 and M-29; the stretch's new time red and under M-5 |
| (e) | Met | C7 `:109`. M-7: `but was : none` |
| (f) | Met | C8 `:119`; the fixture checks that the MMS and the call were stored. Red, M-4 |
| (g) | Met | C9 `:134`, a guard. M-5: `but was : … @T+0h` |
| (h) | Met | C10 `:143`, a guard. M-8. The complete backup that follows has no assertion behind it |
| (i) | **Met by ruling 231 (3)** | C11 `:156`: one `commit()` with the time, no `apply()`, and a second worker posts from it. Red, M-9 (`commits=[] applies=1`). No process was ended |
| (j) | Met | C12 `:168` (M-10) and C13 `:177` for the note that stays (M-6, M-10) |
| (k) | Met | C14 `:187`. Red, M-23 |
| (l) | Met | C15 `:196`; it calls the function that `App` calls, and A1 shows that `App` calls it. Red, M-28 |

## AC-10 and IC-3 by My Own Commands

| Check | Result |
|-------|--------|
| Changed and new main files (`git diff --name-only HEAD -- app/src/main`; `git status --short -- app`) | `App.java`, `preferences/DataTypePreferences.java`, `service/BackupWorker.kt`, `values/strings.xml`; new: `service/BackupFailureNotice.kt`. Each is in "Affected Code". Numstat `4 0`, `90 0`, `31 7`, `4 0` |
| New test files | four; `FailureNoticeSwitchOffTest.kt` stands in the root test package (ruling 231 (7)) |
| Must print nothing: `sdlc/artifacts/design`, `sdlc/artifacts/requirements`, `k9mail-vendored`, `gradle`, `settings.gradle`, `build.gradle`, `app/build.gradle`, the manifest, `app/lint-baseline.xml` | nothing |
| `@Test` at HEAD, and in the tree | 1164, and 1220; 36 + 18 + 2 = 56 added. All 56 names stand in the log (script) |
| New preference keys | five: `auto_backup_failing_since`, `auto_backup_failure_notified`, `backup_gone_through_at_SMS`, `backup_gone_through_at_MMS`, `backup_gone_through_at_CALLLOG` (store `:373-379`); listed by name in the log |
| Permission, channel, unique work name, dependency, setting, debug switch | none: the manifest, `scheduler/` and the build files are unchanged, and the added lines have no channel and no permission |
| Floors, `@Ignore` | `app/build.gradle` unchanged and the verification passed; no `@Ignore` or `assume` in the new files; 2 skipped tests, as at the start |
| New test helpers | `FailureTestBench`, `FailureTestAttempt`, `PostingFailsTestContext`: each name holds "Test" |
| The gate at the start and at the end | `evidence/I0-gate.txt`: 1164 / 0 failures / 2 skipped, exit 0. `evidence/I6-gate.txt` and my run: 1220 / 0 / 2, exit 0 |

**Not run, because there is no end commit:** `git diff --name-only <start> <end>` and the count at `<end>`. The working tree is the same comparison only if the commit takes exactly these nine files under `app`.

## The Injections as Proof

From the 41 evidence files and the two runs with planned failures, read by a script of my own:

- **All 41 runs** have one `APPLIED M-n`, `RESTORED`, `restore-exit=0`, `judge-exit=0` and `matches`. In each, the failed tests I counted are as many as the run's total and its expected set, and all 56 tests ran. `evidence/mutation-log.md` has 41 lines with `matches`.
- **56 of 56 new tests were seen failing,** each under at least one injection; 45 failed in the red run, 17 after the rule alone (`evidence/I2-rule.txt`).
- **The story's 33 rows:** for each, a test of every case in "Must fail at least" is among the failed ones.
- **Every asserting line was the first to fail in some run.** The files hold 55 `assertWithMessage` calls; two of them serve four tests each, which gives 61 messages. None is without a failure.
- **Failure texts read: 51 pairs of test and run, covering 49 of the 56 tests** and all 41 injections. Each shows the injected fault's own effect, for instance M-19 (the full text in the locked screen's version), M-33 (posted on a blocked channel, `warnings=0`), M-21 (the exception leaves the worker). Not read: C19, C23, C27, C31, C32, N2, N14.
- **No injection is in the tree:** nine lines `ok`, and the APK's hash.

**Parts of an assertion that have only ever passed** (no fault touched them alone):

- N9: five of the six forbidden pieces (the phone number, the message, the server's words, the account, the reason). Only the folder was seen failing (`but was : [u089-folder]`). For the text itself N1 to N4 compare every word (code review, W-2).
- C13: that the note stays. C36: that the notification stays. N11: no action and no extras. N12: the channel and "not ongoing". N1 to N4: that the opened notification has the same text. N13 and N15: the unchanged result.

Every injection ran once.

## Requirement Scope Coverage (Requirement Traceability)

The story names no requirement. The documents its text and contracts lead to:

| Referenced Doc | Scope in Doc | Scope Implemented | Gap |
|----------------|--------------|-------------------|-----|
| DES-MODERNIZATION-005, the row on this notification (`:399`, read in full), `:132-142` and `:560` | What the tests are to show, item by item; one notification posted directly and not through a foreground request | Each item held against a test's code; one direct post (notice `:130`) | None in the code. The row still says that no test shows "alert once"; N12 does now (ruling 234) |
| REQ-MODERNIZATION-001, items 12 and 27 (these read) | Every `PendingIntent` has a mutability flag; lint finds nothing on `MissingPermission` for a post | notice `:158-161`; `evidence/lint.txt`: no new issue, 0 lines for `MissingPermission` (the orchestrator's run, not repeated) | None |
| REQ-MODERNIZATION-020, AC-15 (read) | After Reset or the account's removal the app is in its first run | `clearLastSyncData()` removes five more keys in the same commit (store `:472-489`) | None |
| BUG-032 item 4, BUG-051 AC-5 | taken from the story's text; the records were not opened | One notification after a day | None by the story's words |

## Integration Path Verification

| New Component | Expected Entry Point | Path Traced | Result |
|---------------|----------------------|-------------|--------|
| `BackupFailureNotice.attemptEnded` | every attempt that WorkManager runs | `doWork` (worker `:135`) → `resultOf` (`:137`) → `:145` → notice `:63` → `count` (`:84`) → `completed` (`:101`) or `failed` (`:113`) → the store and the notification manager. The tests run it from `doWork` on; on a device, the log lines of steps 1 and 2 | PASS |
| `BackupFailureNotice.autoBackupSwitchedOff` | the settings event | `App`'s collector → `rescheduleJobs()`, second branch → app `:388` → notice `:77`. A1 emits the event to the real `App` | PASS |
| The store's functions | the notice; Reset and account removal | notice `:88`, `:105`, `:120`, `:137`, `:193`; `MainSettings.java:82`, `:94` → store `:472` | PASS |
| `BackupWorker.now` | `doWork` | worker `:145` | PASS |
| The four strings | the notification | notice `:156`, `:188`, `:195`, `:201` | PASS |
| `BackupAttempt.didBackup`, `successful`, `failedOtherwise` (story U-088's hand-over) | read by tests only until now | notice `:88-92` | PASS |

## Capabilities Inventory Verification

The story adds and replaces nothing. The log's items, held against the diff:

| Capability | Status in Log | File:Line | Result |
|------------|---------------|-----------|--------|
| The old body of `doWork`: foreground, both ends of the switch, the turn, the retry, the broad catch | RETAINED | worker `:151-198` | PASS |
| The worker's seven constructor arguments and `attempt` | RETAINED | worker `:108-126` | PASS |
| `clearLastSyncData()`: watermarks, marks, SMS record in one commit | RETAINED | store `:472-489` | PASS |
| `rescheduleJobs()`: both branches | RETAINED | app `:372-390` | PASS |

Nothing is marked INTENTIONALLY REMOVED, and I found nothing removed.

## Behavioral Contract Verification

Read: CNTR-MODERNIZATION-004's bullet "One notification after a day of failed automatic backups" (`:366`, in full), Rule 4b (`:355`), the words on this story in Rule 9 and in the refusal's bullet, the sentence on the count in "What the worker does when its job is cancelled", "Known gap" (`:372`); CNTR-MODERNIZATION-005, Error Handling (`:205-240`).

| Contract | Expected Behavior | Actual Behavior | Result |
|----------|-------------------|-----------------|--------|
| CNTR-004 v9, "What counts" | one look at each result of an active job, outside the turn; ends, failures, the post, what counts for nothing | worker `:137-147`; notice `:84-139` | PASS |
| "The clock" | read once; the 24 hours a constant; a future time becomes the current one, the note stays | worker `:145`; notice `:208`, `:115-122` | PASS |
| "Switching off, and Reset"; Rule 4b | the event forgets the stretch and removes the notification, the kinds' times stay; Reset forgets both and leaves the notification | app `:388`; notice `:77-82`; store `:425-429`, `:478-482` | PASS |
| "The notification" | id 3, the app's channel, alert once, title and text, private with a public version, a fixed immutable intent | notice `:155-202`, `:206` | PASS |
| "While the app may not post"; "The attempt's result" | two questions, one warning, nothing noted; a `RuntimeException` ends as one warning | notice `:124-135`, `:146-148`, `:64-68` | PASS |
| "What is stored" | five keys by name | store `:373-379` | PASS |
| CNTR-005, the bracket | a failed broadcast backup is not counted, a complete one ends a stretch | notice `:89-92`; C28, C33 | PASS |

**Sentences that are not right yet, each held by a ruling:** limit (3) is untrue as worded (235 (1)); limit (8) leaves out that the copied note can silence a new phone (237 (4)); the documents say that no test reads "alert once" (234 (1)); limit (11) gets two additions (234 (2)); a backup that finds nothing to send ends a stretch without asking the server, which no limit names (235 (3)); and the smaller places of ruling 235 (4). The marks "until story U-089 is done" stand in both contracts and in the design.

## CR-026's Close-Out

| Condition | My result |
|-----------|-----------|
| The searches | 1 to 16 and 18 run again by me on the working tree, each with the record's count; for 17 I read both tests in the file |
| "Other languages", "Not touched" | nothing printed |
| Count A; the end gate | 36, 18, 2; 1220 tests, 0 failed, in I6 and in my run |
| Lint; the device record | nothing for `BackupFailureNotice.kt`; the record says what was seen of the count and that the notification was not seen |
| The log | 41 injections with `matches`, where the record expects 40 |

**The conditions can be met, but not as the record stands today.** By its own rule the edits Z-3 and Z-6 do not hold as written: N12 now asserts "alert once", and there are 41 injections. The record's addition, ruled by 234, 235 and 237, has to come before the close-out. The searches are due again on the committed state.

## Runtime Claims

The log's inventory has five entries.

| Claim | Entry | My judgment |
|-------|-------|-------------|
| AC-1 (i): the first failure's time is written before the attempt returns, and a second worker posts from it | Probe C11 with raw output; M-9 | Adequate for what it claims; it says that no process ends |
| AC-1 (a), (b), (j): 24 hours by the worker's clock | Probes C1, C2, C12; M-1, M-2, M-10 | Adequate; a set clock, named as such |
| AC-2 (b), IC-1: a cancelled attempt counts for nothing | Probes C22, C23, C24; M-14, M-34 | Adequate; the cancel comes on the attempt's own thread, not from WorkManager |
| Two attempts that end at the same moment post once, no write is lost | Justification | **UNVERIFIED by the build.** The first reason was one of process and would not do; the orchestrator's addendum (ruling 237 (3)) corrects it. A probe exists: the depth check ran it outside Gradle with the code of the same tool blob, 1,750 rounds, one noted post in each, no deadlock (`expert-depth-check.md:155-168`). It had no run without the lock. No case of the story's criteria names simultaneous attempts; it is the plan obligation P-1. By reading, the lock covers the read, the post and the note (notice `:65`, `:113-139`) |
| A process that ends between the post and the note, or before the switch-off's write | Justification | **UNVERIFIED by the build.** The justification is genuine: a test cannot end its own process, and a device would need a stretch a day old, which ruling 196 forbids to write |

## The Device Check (AC-11)

From `evidence/device-check.txt` (the orchestrator's; the raw logs are outside the repository and I did not see them).

- **What it shows,** on one virtual device (API 36) over the owner's account: with a server name that does not exist, an `INCOMING` backup failed five times in 9 min 34 s; the line of the count's beginning stands once, at the first attempt; no notification came. After the address was put back, a manual backup ended in "Done" and the line of the count's end was logged; the two stored keys were gone. A normal automatic backup afterwards wrote no line of this story.
- **What is not run, with the reason:** everything that needs the notification on a screen. It needs a stretch of a day, and nothing inside the allowance makes one.
- **It claims nothing more:** it says that what a locked screen shows, and that a tap removes the notification, "were seen by nobody".
- **The allowance:** one app setting changed through the app and put back. By the record's words no system setting, no permission, no write from outside, nothing uninstalled or cleared, no force-stop.

## Edge Cases Tested

- No kind switched on: every automatic backup fails and the text is the last sentence alone (N4).
- The clock set back in a stretch that has had its notification: no second one (C13).
- A success, and a failure, returned by a cancelled attempt: neither counts (C24, C23).
- A limit per backup that leaves kinds unqueried: they keep their older time (N6).
- Notifications allowed again: the next attempt that gives up posts, at API 29 and 35 (N14, N18).
- A post that throws, with two kinds of exception: the result stays, nothing is noted (N16, N17).
- An attempt that waits for its turn while auto backup is switched off: ends as "did no backup" (worker `:221`); read, no test of this story.
- Reset between an attempt's read and its note: the note is written only while a stretch is stored (store `:403-408`); read.

## Issues Found

None blocks the story.

1. **No test shows that a complete backup removes a notification that has no stretch,** for example after a Reset (the code review's W-2 (a); ruling 237 (2)). The code does it: the `cancel` at notice `:106` stands outside the `if` of `:102`. The depth check's state probe had Reset among its events and found no notification left by a complete backup.
2. **No test has an `INCOMING` attempt that gives up and posts,** and none has a refused login, a missing permission or an unexpected exception that posts after a day; each is shown only to begin a stretch. By reading, the type and the reason are asked once (notice `:89-92`), before the one path to the post.
3. **Several comments and one log text are inaccurate in edge cases** (the code review's W-1). They stay by rulings 235 (4) and 237 (1) and go to BUG-039. I read them at notice `:121`, `:152-153` and store `:422-423` and agree that no behaviour rests on them.
4. **AC-10's commands with `<end>` and the record's searches on the committed state** are open until the commit. `sdlc/.skill-context.json` is untracked and not part of the story.
5. **By AC-4 (b) as written, the attempt that posts has just dated the kinds it went through.** At a refusal the owner reads "failing" beside a fresh time for the other kinds (the plan's SC-8, the product owner's). N1 shows this text.
6. **WA-1 to WA-5 are unanswered.** If one is overruled, the criterion that the story's table names changes.

## Shown by Nothing

No test of the app and no device run has shown any of this. It is read, reasoned, or was run only by the depth check outside Gradle, where I say so.

- **The notification on a screen:** its look, the opened text, a locked screen, the sound, a tap that removes it, its end with a restart, the silence of a second post under the same id.
- **A day of failures in real time,** and an attempt that posts under the real WorkManager.
- **A refused permission on Android 13 and later;** Robolectric's answer does not follow the permission.
- **A real end of a process** between two writes, between the post and the note, or before the switch-off's write.
- **Two attempts at once; an attempt during the settings event or Reset** (depth check, with threads); a cancel after the place has asked the job.
- **A restore** that stores and posts nothing: read.
- **A failure before the attempt has begun its work;** an attempt with another failure that dates no kind; a kind switched on or off during a run.
- **The notification below Android 8** (a probe of the depth check at API 24).
- **The screen's own Reset and account removal:** the tests call the function they call.
- **A start that the system stopped, a replaced `INCOMING` backup, a run that waited** (the plan's P-4), and the accepted limits of the contract's bullet: derived. Of limit (6) the kept older time is tested.
- **Cases in which the owner is not told although backups do not work:** backups that never start, that Android stops or that hang; a phone whose messages cannot be read; slow or always replaced backups with the schedule "Never"; a server that says OK and stores nothing; a new phone that got the old note.
- **That an existing test would notice a fault of this story:** the injection runs executed the three new classes only.

## Not Examined

- **The plan** beyond both amendments, section 1, 3.1, 3.6 to 3.8, sections 6, 8, 10, 13 (its tables and list) and the injections' table of the tool. Not its steps, its decision table or most of 3.2 to 3.5.
- **The gates' artifacts:** of `expert-depth-check.md` the passages on its set-up, the state probe and the threads; `plan-review.md` and `contract-verification.md` not at all.
- **CR-026** beyond its close-out section. **The contracts, the design and the requirements** beyond the places named. No BUG record, no decision appendix.
- **Android's, WorkManager's, androidx' and Robolectric's code.** What is said of them is the plan gates' or general knowledge.
- **The fixtures** `LateSmsHarness`, `RefusingTestTransport`, `RetryCapRun` and `CountingSharedPreferences`.
- **The evidence** beyond the result lines, the failed tests of all 43 runs by script, the 51 failure texts, and the files on the gate, the end state, lint and the device. The build's raw logs are outside the repository.

## Test Results

QA's gate run: 1220 tests in 121 result files; 0 failures, 0 errors, 2 skipped; 1218 passed.

The build's 46 runs, from the evidence: I0 1164 tests, green; I1 45 of 56 failed and I2 17 of 56 failed, as planned; I3 1220, green; 41 injections, all `matches`; I6 1220, green.

## Regression Results

- No existing test failed in my run, in I3 or in I6, and none was edited.
- The classes the story names for the regression passed in my run, among them `BackupWorkerForegroundTest` 12, `BackupWorkerRetryCapTest` 11, `AutoBackupOffRunTest` 20, `RefusedBackupResultTest` 20 and `AppSettingsEventTest` 4.
- `skipped=2` at I0, at I6 and in my run.
- On a device: two ordinary backups over the owner's account ended as complete (the device record, steps 2 and 3).

## Phase Completion Report
---
story_id: "U-089"
phase: "validation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-089/qa-results.md"
story_status: "review"
current_build_phase: "validation"
ac_passed: 16
ac_total: 16
tests_run: 1220
tests_passed: 1218
errors: []
notes: "PASS. No criterion is unmet. 8 of 16 are met as written (AC-2, AC-4, AC-5, AC-6, AC-9, AC-11, IC-3, IC-4); 8 by a ruling's reading, on the working tree, or as far as due (AC-1, AC-3, AC-7, AC-8, AC-10, IC-1, IC-2, IC-5). QA's gate run executed the tests: 121 files, 1220 tests, 0 failures, 0 errors, 2 skipped, 2m 7s. 56 of 56 new tests seen failing in the evidence; 41 injections match. UNVERIFIED by the build, disclosed: two attempts that end at the same moment (run by the depth check outside Gradle); a process that ends between two writes. The notification was seen by nobody. Open until the commit: AC-10's commands with the end commit; CR-026 needs its addition before the close-out. WA-1 to WA-5 are unanswered."
---
