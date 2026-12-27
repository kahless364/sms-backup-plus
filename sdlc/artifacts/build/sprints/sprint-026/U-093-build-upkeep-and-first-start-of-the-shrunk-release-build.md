---
type: story
status: planned
sprint: '026'
artifact_type: user-story
priority: medium
complexity: medium
parallel_eligible: false
iteration: 1
requirements:
  - REQ-MODERNIZATION-015
design_docs: []
integration_contracts:
  - CNTR-MODERNIZATION-003
  - CNTR-MODERNIZATION-004
dependencies:
  - U-073
  - U-090
  - U-091
  - U-092
change_records: []
related_items:
  - BUG-037
  - BUG-038
  - BUG-039
  - BUG-048
  - U-071
  - U-072
  - U-087
platforms: []
tags: []
gate_additions: []
id: U-093
title: The small debts of the build and its tests are cleared, and the shrunk release build is started once on the virtual device
pipeline: ''
domain: modernization
requirement_source: bug:BUG-039
updated_at: '2026-12-27T13:22:53.518Z'
---

# U-093: The Small Debts of the Build and Its Tests Are Cleared, and the Shrunk Release Build Is Started Once

## Story

As the owner of this private, unpublished SMS Backup+ build (its only user),
I want the small debts that the library raises left in the build files, tests and comments to be cleared, and the shrunk release build to be started once with real data on the virtual device,
So that a new release of a tool does not turn the checks red by itself, the tests catch the faults they claim to catch, and I know whether the release build works before anybody thinks of putting it on my phone.

**No behaviour of the app changes.** In the app's own code this story changes two expressions that the compiler calls superfluous, and comments.

Line numbers are those of HEAD `19531d7c`, checked by the author. Stories U-090 to U-092 are built first and will move some of them.

## What Is So Today

| | Today (read at HEAD unless marked) |
|---|---|
| **Gradle 10** | Eight assignments of the form `name value`: `build.gradle:35`; `app/build.gradle:20`, `:44`, `:55`, `:67`, `:68`; `k9mail-vendored/build.gradle:51`, `:91`. Gradle says they stop working in version 10 (count 8 in story U-073's last record, `W-gradle-warnings.txt`) |
| **Unused processor** | `app/build.gradle:166` declares `auto-service`; no source uses it (searched) |
| **Mockito** | It attaches its agent to the running JVM and says that a later JDK will forbid this. Four result files of the last test run in the build folder hold that text (searched) |
| **Lint** | Warnings are errors (`app/build.gradle:67`). One accepted finding names the newest Gradle version, 9.9.4 (`app/lint-baseline.xml:175-176`). When a newer one appears, the entry no longer matches and lint turns red with no change here. Another entry (`:5`) has matched nothing since story U-073 (`W-lint.txt`) |
| **Tests** | Four gaps and one unstable test: AC-6 to AC-10 |
| **Compiler** | Two Kotlin warnings, `MainViewModel.kt:206` and `:230` |
| **Release build** | Shrunk and renamed by R8, not optimised (`app/build.gradle:53-54`, `app/proguard-rules.pro:57`). Unsigned, because there is no `keystore.properties` (`app/build.gradle:14-17`, `:55`), so it cannot be installed. By the records it was never started on a device |

## What Is In and What Is Not

Every open item and addendum of BUG-039. **In** means: small, belongs to build, tests or comments, changes nothing the app does, and can be proven here.

| Item of BUG-039 | In? | Reason |
|---|---|---|
| 1, eight assignments for Gradle 10 | **In**, AC-1 | Eight lines; a run shows it |
| 2, unused `auto-service` | **In**, AC-2 | One line |
| 9, Mockito's agent | **In**, AC-3 | A few lines, tests only; has a stop rule |
| Lint red at a new release; the entry that matches nothing | **In**, AC-4 | Two check names, two entries |
| `ContactAccessorTest` asserts nothing | **In**, AC-9 | Two lines and two baseline entries |
| 14, cancel collectors (L-1) and state collection (I-1) | **In**, AC-6, AC-7 | The cures are written down; both faults were tried by QA |
| 14, `RecordedWorkStateTest` (L-2, L-3) | **In**, AC-8 | Same |
| 11, `AuthPreferencesTest` fails now and then | **In**, AC-10, tests only | It costs a ruling each time it fails. The cure in production code is out |
| 14, two Kotlin warnings, five comments | **In**, AC-11 | Lines, no behaviour |
| 14, first start of the release build; the addendum of U-087 | **In**, DC-1 to DC-7 | The owner's decision (Record 110) |
| No test creates a worker through `HiltWorkerFactory` | **By the device only**, DC-4 to DC-6 | The three workers are created that way in the release build. A unit test stays open |
| BUG-038, items 8 to 12 (comments in `app/build.gradle`) | **In**, AC-5, first to be cut | The file is open anyway |
| BUG-038, all other items | Out | Other files, or claims that have to be tested first |
| 3, 4, 5, coverage that varies by timing | Out | Only comparisons are disturbed. AC-10 may calm item 3; that is recorded, not promised |
| 6 and its additions, hosted CI; the Linux entry for `aapt2` | Out | The owner's "not yet" on a pull request |
| 7, the TLS tests' other injections | Out | Belongs to the story on the newer mail library, which has to repeat them anyway |
| 8, TLS floor on Android 11 | Done | Addendum of 2026-12-27 |
| 10, coverage counts test code; `MainActivity` counted as 0 lines | Out, a story of its own | All package figures move, and a floor may then fail for a real reason |
| 12, the scripted mail server | Out | With the newer mail library, whose tests will use it |
| 13, texts and cases of story U-089 | Out | One of the texts is a log line of the app. For the next edit of those files |
| Test class that cannot run above SDK 36 | Out | Belongs to the story on the target level |
| Reasons beside the four trust-manager findings | Out | Two security files that the mail library story opens anyway |
| Robolectric's platform jars unchecked; `LintError` ignored | Out | The first needs a design; what the second brings to light is not known |
| Guard for the lazy Java compile block | Out | Ties the build to a generated name; not decided |
| Tests that call `doWork()` without a time limit | Out | Many places, no fault seen |
| Settings switch driven through the screen | Out | Belongs to the later story on what the screen shows |
| App log without a writer | Out | The owner's question, already put |
| Check against a live list of known vulnerabilities | Out | Needs an outside service, not a change here. Stays open in BUG-039 |
| Weak spots of old tools, a run reported UP-TO-DATE, Android 9 and 10, two processor cores | Out | Information only |

**If the list proves too long, cut in this order:** AC-5, AC-3, AC-10. What is cut goes back to BUG-039 by name. The device part is not cut.

## Start Conditions

- **SC-1** U-090, U-091 and U-092 are done; the start commit, the test count and a complete gate run are recorded. *Otherwise:* no change is made.
- **SC-2** The start run is the control for later zeros: it shows the eight assignments, the two Kotlin warnings and Mockito's text. *Otherwise:* the search is blind and is repaired first.
- **SC-3** Lint is run at the start. If it is red only because Gradle has a newer release than 9.9.4, that is the fault AC-4 cures, and no stop. Any other new finding stops the story.

## Acceptance Criteria

"Gates": `:app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification`, with `:app:lintDebug` and `:app:assembleRelease`. "Fault" means a deliberate change that is made, run and taken back; the file is then shown to be the same as before.

**Build files**

- [ ] **AC-1 (Gradle 10).** Given the eight lines named above, when each is written `name = value`, then a build from `clean` with `--warning-mode all` prints none of these messages; the same run at the start printed eight. Other deprecations are listed and left.
- [ ] **AC-2 (unused processor).** Given `app/build.gradle:166` is removed, when the gates run, then they pass with the same test cases. `gradle/verification-metadata.xml` stays unchanged; its old entries may stay.
- [ ] **AC-3 (Mockito's agent).** Given the unit-test tasks load the resolved `mockito-core` jar as an agent, with the version still written in one place, when all tests have run, then "self-attaching" is in no `TEST-*.xml`, while the same search finds it in the results of the start run. **Stop rule:** if a test's result changes, or a coverage line that is not on the known timing lists, the item is taken back and returned to BUG-039.
- [ ] **AC-4 (lint).** Given `AndroidGradlePluginVersion` and `GradleDependency` are set to informational in the `lint` block of `app/build.gradle` and the two entries (the Gradle version, `ObsoleteLintCustomCheck`) are removed from the baseline, when `:app:lintDebug` runs, then:
  - (a) it exits 0, and the report still lists the newer Gradle version, as information. A report without that line does not count as proof;
  - (b) no baseline entry is unmatched;
  - (c) fault: with one other baseline entry removed, lint is red, so warnings are still errors;
  - (d) the sentence at `sdlc/artifacts/engagement/code-location.md:82` is corrected in the same commit.
- [ ] **AC-5 (comments in `app/build.gradle`; first to be cut).** Given items 8 to 12 of BUG-038, when their comments are corrected, then each says what is true at that commit, and apart from AC-1 to AC-4 the file differs from the start in comment lines only.

**Tests**

- [ ] **AC-6 (cancel collectors end with the view model; L-1).** Given a view model with a started backup and a started restore, and a repository whose event flow shows its number of subscribers, when the store that holds the view model is cleared, then that number goes from 2 to 0 within a stated time limit. Faults: without `backupCancelCollectorJob?.cancel()` in `onCleared()` (`MainViewModel.kt:368`) the test fails; without `restoreCancelCollectorJob?.cancel()` (`:369`) it fails too. The comment at `MainViewModelTest.kt:180-182` no longer claims the cancel collectors for a test that does not look at them.
- [ ] **AC-7 (the state reaches the screen only while it is started; I-1).** Given the bench of `MainActivityFlowCollectionStopTest`, when the screen is stopped and a new state is emitted, then the screen does not get it; when the screen is started again, it gets that state. Fault: with `CREATED` for `STARTED` at `MainActivityFlowHelper.kt:23` the test fails at the first claim.
- [ ] **AC-8 (`RecordedWorkStateTest`; L-2, L-3).**
  - (a) Only the replace case accepts the "Calls to setProgressAsync() must complete" line. Fault: the same error line written by the cancel case makes that case fail; today it passes.
  - (b) After each test the class checks that its threads have ended and that the backup turn is free. Fault: a run that is still held at the end makes that test fail with a message that names it.
- [ ] **AC-9 (`ContactAccessorTest.java:110-111`).** Given `.isTrue()` is added to both assertions and the two `CheckResult` entries leave the baseline, then the test passes and lint is green. Fault: another expected id makes the test fail; today it passes.
- [ ] **AC-10 (the test that fails now and then; item 11).** Given `AuthPreferencesTest` and `CredentialMigrationGateTest` run with a plain `android.app.Application`, so that no start-up migration of their own runs beside them, then all their tests pass. Proof by two temporary delays: the app's migration thread waits 200 ms, the test's own migration 1 s. With them, `u035_oauth2User_notLoggedOut_tokensAvailableAfterMigration` fails before the change with `but was : null` and passes after it. If it does not fail before the change, the cause is another one: stop this item and record it. The record names the limit: a thread left by an earlier test class in the same process is not excluded.

**Code and comments**

- [ ] **AC-11.** The two `?: return@collect` at `MainViewModel.kt:206` and `:230` are gone; the compiler gives no warning for that file and no new one elsewhere. The five comments are true:
  - `WorkManagerScheduler.kt:359`, `BackupWorkerLoopCancellationTest.kt:38`, `WorkManagerSchedulerRegularBootTest.kt:52` and `:240` name 2.12.0 only after the statement has been read in the 2.12.0 sources; the log gives file and line for each.
  - `WorkerForeground.kt:31` no longer says "ordinary background work". WorkManager still counts a refused run as one in the foreground and does not stop it (CNTR-MODERNIZATION-004, Rule 9, limit (10)).

**The whole**

- [ ] **AC-12 (nothing else moves).** Given the story's last commit, then:
  - (a) the gates pass, no test fails, and the count is the start count plus the tests that the log names; none is removed or ignored;
  - (b) all 18 coverage floors stand as they are and pass;
  - (c) these are unchanged: `app/proguard-rules.pro`, `gradle/verification-metadata.xml`, `gradle.properties`, the Gradle wrapper, `.github/`, the manifest, all files under `res/`, and the version of every library that stays;
  - (d) under `app/src/main` only the files of AC-11 differ;
  - (e) the class names that R8 keeps are the same as at the start.

### Integration Criteria

No component is created and no signature changes.

- [ ] **IC-1** The agent of AC-3 reaches the task that runs the tests: its JVM arguments, read from the build, name the `mockito-core` jar of the declared version, and JaCoCo's agent is still there.
- [ ] **IC-2** `signingConfig` still gives `null` without `keystore.properties`. Nothing about signing, and no key, enters the repository.

## The First Start of the Shrunk Release Build

Run by the orchestrator on `Pixel_9_Pro` (Android 16), after the reviews. No system setting is changed and no password is typed.

### How it can be installed at all

The installed app is a debug build, signed with this machine's Android debug key. Android accepts an update only with the same signature. The release build has none. **The installed app is never uninstalled and its data never cleared,** because the account would be lost with it. No key of the owner is needed or asked for.

| Way | What it proves | What it does not |
|---|---|---|
| **A. A copy of the finished release file, signed with the local debug key** by the SDK's `apksigner`, outside the repository, installed over the app with `install -r` | The very code that the build made, on the real account, settings, encrypted store, jobs and database | Nothing about a key of the owner's. A fault would meet the real data |
| **B. A trial app:** the same code with an application id of its own (`.trial`), built in a scratch copy, signed the same way, installed beside the app | That the shrunk code starts, builds its objects, opens its screens and creates, writes and reads an encrypted store. The real data is out of reach | Not the same file; no account, so no login, no mail, no backup; no update over existing data |

**Chosen: B first and briefly, then A.** B is the guard: if the encrypted store fails in the shrunk build, the app marks its encryption as "degraded", and for an account that is already migrated nothing in today's code clears that mark, so backups stay blocked even after the debug build is back (`EncryptedPrefsSecretStore.java:253-269`; BUG-048). That must not happen to the real account.

**Version:** both builds have version code 1602 (`app/build.gradle:26`). Android refuses only a lower code, so there is no downgrade in either direction and `-d` is not used.

**What is different to look at:** the release build cannot be read with `run-as`, so the database is read before and after, not during. Lines behind `LOCAL_LOGV` are missing. Exception names of the app and its libraries are shortened; the `mapping.txt` of the same build is kept beside the file to read a crash. Judgement rests on the app's own lines and WorkManager's "Worker result" lines.

### Device criteria

- [ ] **DC-1 (before).** 1 GB is free on `/data`. This story's debug build is installed, so that the two builds differ in the build type only. Noted: settings, holder of the SMS role, version code, install times, database entries, job list. "Backup" is pressed until the log says `nothing to backup`. The signed copy holds the same `classes.dex` as the unsigned file; both SHA-256 are recorded. **The signer's certificate is the same as that of the installed app; if not, stop.** With the debug build, the app's settings and database are copied inside its own private `no_backup` folder, never to the computer.
- [ ] **DC-2 (trial app, way B).** It starts; the main screen and the screens below it open. The first start writes `plaintext-to-encrypted credential migration complete` (store created and written). The second start, after its process was ended, writes neither that line nor `encrypted store unavailable` (mark read back). No crash. Then the trial app alone is removed, by its full id. **Any failure stops the check before way A.**
- [ ] **DC-3 (update, way A).** `install -r` says `Success`. The version code and first install time are the same, the update time is newer, the app is no longer marked debuggable, and `run-as` is refused (the control that this is the release build). With the app still closed, the log shows `now installed version`, `scheduleRegular: registered REGULAR` and, if set, `enqueued CONTENT_TRIGGER`; the system's job list holds the app's jobs; the regular backup that every update starts ends with `Worker result SUCCESS`.
- [ ] **DC-4 (start, store, mail).** The app opens. Every screen shows the values noted in DC-1. After one test SMS a manual backup says `backedUp=1` and "Done", with its notification while it runs. So the stored credentials were decrypted, the encrypted connection and login worked, and `BackupWorker` was created. **If the login fails: stop;** only the owner enters a password.
- [ ] **DC-5 (trigger).** The app is left with the Home key, not swiped away. A second SMS starts `BackupTriggerWorker`, and the `INCOMING` run backs it up. The two messages are each sent once in all runs together. Not conclusive if Android holds the job back for more than 15 minutes after it was due; the job list is then recorded.
- [ ] **DC-6 (restore).** With 100 items per restore and the call log off, and one test SMS deleted from the phone, a restore started on the screen brings that message back once. It ends as stories U-090 and U-091 say, result, notification and role included. So `RestoreWorker` was created.
- [ ] **DC-7 (whole log, and back).** From DC-2 to DC-6 the log shows, for the app and the trial app, no crash, no missing class, method or field, no `Could not create Worker`, no `encrypted store unavailable` and no `decrypt failure`; the app's start lines are in the same log, so the search is not blind. Then the debug build of the same commit is installed with `install -r`, followed by `sync` and a wait before the device is shut down. `run-as` works again; settings, role and database entries match DC-1 but for the app's own marks of what is backed up; one more manual backup succeeds without a password. The private copy, the test messages and the settings changed for the check are put back or deleted.

**Pass:** DC-1 to DC-7 hold. **Not conclusive:** repeat once, then record it as such.
**A fault of the shrunk build** is a finding, not a failure of the build part. The debug build goes back at once; a "degraded" mark or damaged settings are repaired from the private copy, with the app's process ended; the fault gets a bug record. The orchestrator rules whether a keep rule may be added here and the check repeated.

**What this does not show:** saving a new password, a new Google sign-in, and accepting a server's own certificate (the owner's password or another server would be needed); a restart of the phone under the release build; an Android version other than 16; the owner's phone. MMS and call log only as far as the device has any.

## Affected Code

| File | Change |
|------|--------|
| `build.gradle`, `app/build.gradle`, `k9mail-vendored/build.gradle` | AC-1 to AC-5 |
| `app/lint-baseline.xml` | Four entries leave (51 today) |
| `app/src/main/.../activity/MainViewModel.kt` | Two expressions |
| `app/src/main/.../scheduler/WorkManagerScheduler.kt`, `.../service/WorkerForeground.kt` | One comment each |
| Tests: `MainViewModelTest.kt`, `MainActivityFlowCollectionStopTest.kt`, `RecordedWorkStateTest.kt`, `ContactAccessorTest.java`, `AuthPreferencesTest.java`, `CredentialMigrationGateTest.java`; comments in `BackupWorkerLoopCancellationTest.kt`, `WorkManagerSchedulerRegularBootTest.kt` | AC-6 to AC-11 |
| `sdlc/artifacts/engagement/code-location.md` | One sentence |

## Existing Behavior to Preserve

- Everything the app does: backup, restore, schedules, notifications, texts, log lines.
- Warnings of lint and of the app's Java compiler still fail the build; no suppression is added.
- Dependency verification, the coverage floors, the R8 rules, and the lazy form of the Java compile block (`app/build.gradle:190-196`, story U-087).
- The release build stays unsigned without the owner's `keystore.properties`.
- On the virtual device: the account, the settings and the app's data.

## Verification Steps

1. AC-1, AC-11: compare the warnings of the first and last build from `clean`.
2. AC-2, AC-3, IC-1: compare the test cases; search all `TEST-*.xml` of both runs for "self-attaching"; read the JVM arguments.
3. AC-4, AC-9: read the lint report and the count of baseline entries; run the two faults.
4. AC-6 to AC-10: run each new or changed test, then each fault, and read which claim fails.
5. AC-12, IC-2: `git diff --stat` from the start commit; the count command of `.claude/CLAUDE.md`; the floors; the kept names of both `mapping.txt`.
6. DC-1 to DC-7: the orchestrator's record, checked with `scan.py` before it is committed. No screenshots, account names, numbers or message texts.

## Platform Work Breakdown

| Platform | Scope | Agent |
|----------|-------|-------|
| Android build and tests | AC-1 to AC-12, IC-1, IC-2; the unsigned release file with its `mapping.txt` | Developer |
| Device | DC-1 to DC-7 on `Pixel_9_Pro` | Orchestrator |
| Review and verification | Diff, faults, own gate run, the device record | Code Reviewer, Security Reviewer, QA Analyst |

## Technical Context

- **Read in the last release build's `mapping.txt`** (made before this story): the three workers, `App`, `MainActivity` and the settings screens that `res/xml/preferences.xml` names by class keep their names; `EncryptedSharedPreferences` is renamed. The library behind the encrypted store ships its own keep rule for fields that it reads by name (`configuration.txt`). Neither APK holds native code.
- **Read in WorkManager 2.12.0's sources:** a failed enqueue only fails the operation and logs nothing (`launchOperation` in `Operation.kt`), so the comment at `WorkManagerScheduler.kt:359` holds. `setProgress` is `setProgressAsync(data).await()`; whether `await` looks at the job when the future is already done was not read.
- **Read in the jar's manifest:** `mockito-core` 5.24.0 names a `Premain-Class`, so it can be loaded as an agent.
- **Lint:** that informational findings escape "warnings are errors" is inferred by story U-072's reviews and was never run; AC-4 (a) shows it.

## Supporting Documentation

- BUG-039 (items, addenda), BUG-038 (items 8 to 12), BUG-048.
- Record 110 and ruling 253 in the decision appendix; rulings 245 (2), 250 (5) and 252 in story U-073.
- `sdlc/artifacts/build/sprints/sprint-025/U-073/`: `review-code.md` (L-1 to L-3), `review-security.md` (S-4), `qa-results.md` (I-1, I-3), `plan.md` section 9 (device helpers), `evidence/IC3-to-IC6-emulator.txt`.

## Integration Contract References

**No contract sentence becomes untrue, so no change record is needed.** The author searched the eight contracts for lint, the release build, WorkManager 2.9.1, Mockito, `auto-service`, the cancel collectors and "ordinary background work", and read the hits; the contracts were not read in full.

- CNTR-MODERNIZATION-003 (encrypted store): checked by DC-2 and DC-4, not changed.
- CNTR-MODERNIZATION-004 (workers, schedules, Rule 9, limit (10)): checked by DC-3 to DC-6, not changed.

Outside the contracts one sentence becomes untrue, `sdlc/artifacts/engagement/code-location.md:82`: "A new Gradle release can turn it red without a change here: one baselined finding (`AndroidGradlePluginVersion`) names the newest Gradle version, 9.9.4 when it was written." AC-4 (d) corrects it.

## Questions for the Product Owner

The story does not wait for the answers.

1. **May a second, empty copy of the app (the trial app) be installed on `Pixel_9_Pro` for the check and removed afterwards?** Recommended: yes. It protects the real account and touches neither its data nor a system setting. *Working assumption: yes.* Without it, way A is run with the private copy as the only guard.
2. **After a passed check, which build should go on your phone, the debug build or the shrunk release build, and signed with which key?** Recommended: the release build, because a debug build lets a computer that the phone trusts for USB debugging read the app's private data. If the app on the phone was signed with another key than the new build, it would have to be uninstalled first, and the account entered again. *Working assumption: nothing goes on the phone in this story.*

## Scope Concerns

1. **BUG-048 weighs more than its record says.** One failed opening of the encrypted store on an account that is already migrated blocks backups for good, because the early return skips the line that clears the mark. It is a cure of a few lines, but a change of behaviour, so not here. Proposed: the next sprint.
2. **BUG-039, item 10 (the coverage gate counts test code)** should get a story of its own before the newer mail library, whose tests will bring more helpers.
3. **The live check for known vulnerabilities** has had no home since story U-071. It needs a decision on who asks which service, not a developer.
4. **Lint can turn red during U-090 to U-092** if Gradle brings out a release newer than 9.9.4. AC-4's cure could then be taken forward by a ruling.

## Implementation Notes
<!-- Added by agents during build -->

**Orchestrator note, 2026-12-27: the product owner's answers and ruling 254 (Record 111).** 
- **Question 1, answered by the product owner:** the trial app with an id of its own may be installed on `Pixel_9_Pro` and is removed afterwards.
- **Question 2** (which build goes on the phone, with which key) is put to the product owner when DC-7 has passed; until then nothing goes on the phone.
- **AC-4 may be taken forward** by a ruling if lint turns red during BUG-048 or U-090 to U-092 for no other reason than a tool's new release.
- **The encrypted store:** BUG-048 is cured first in this sprint, so a failed opening no longer blocks backups for good. The trial app still comes first.

**Ruling 255 (orchestrator), 2026-12-27, on the review of the four stories (two FAILs: one Blocker each in U-090 and U-091; ten Shoulds):** all Blockers and Shoulds are taken into the stories before their plans. For this story, for its planner: C-16 (read the quoted log lines of the encrypted store again after BUG-048), C-17 (the count of DC-4 can race with the trigger or with U-092's look), C-18 (AC-6 depends on what U-091 leaves in `MainViewModel`).

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

**Run by the author:** searches, the count command (1225 tests), a listing of the two APKs in the build folder. No Gradle, no test, no device.

**Not verified:**

- That any cure works, that any fault turns its test red, and the two delays of AC-10. All of it is from reading.
- That the agent of AC-3 works together with Robolectric and JaCoCo.
- That the installed app on `Pixel_9_Pro` carries this machine's debug key. It is assumed from how it was installed; DC-1 checks it first.
- That the settings can be put back from the private copy while the system starts the app after an update. The plan writes the steps.
- How U-090 to U-092 change `App.java`, `MainViewModel.kt` and the end of a restore; their stories were not written yet. DC-3, DC-4 and DC-6 are to be read against them.
- Which key signed the app on the owner's phone.
