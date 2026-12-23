---
artifact_type: qa-results
story_id: "U-077"
verdict: "PASS"
agent: "QA Analyst"
timestamp: "2026-12-23T20:56:00Z"
ac_total: 15
ac_passed: 15
ac_failed: 0
tests_run: 909
tests_passed: 907
---

# QA Validation: U-077

`$S` = `app/src/main/java/com/zegoggles/smssync`; `$T` = `app/src/test/java/com/zegoggles/smssync`; `$E` = `sdlc/artifacts/build/sprints/sprint-025/U-077/evidence`.
Line numbers are those of the working tree.

## Verdict: PASS

All 12 acceptance and 3 integration criteria are met on the uncommitted tree (HEAD `8dd46174` plus the five code files). I repeated the build, the tests, lint, both manifests, both APKs and the injection myself.

**Limits of this verdict:**
- **IC-3 (device)** is met on the orchestrator's record. I ran no device step.
- **Commit ranges:** criteria worded `<start>..<end>` were checked with working-tree equivalents. The orchestrator repeats the plan's section 9 "After the commit" commands on the commit.
- **Readings:** ruling 113 applies to IC-1, IC-3 step 4, AC-8 (last sentence) and AC-12; ruling 170 applies to the coverage figures.

**One correction for the close-out (F-1):** the plan, the log and the code review treat "an SMS may start a backup before login or before the first backup: keep as is" as decided. It is a recommendation. The decision appendix still lists the question as open with the owner (PO-E). It does not affect this story.

## Acceptance Criteria Results

| AC | Status | What I verified, and where |
|----|--------|----------------------------|
| AC-1 class deleted | PASS (met) | `$S/receiver/` holds three files: `BackupBroadcastReceiver.java`, `BootReceiver.java`, `PackageReplacedReceiver.java`. `git diff --diff-filter=D --name-only 8dd46174` lists exactly the class and its test, with and without `--no-renames` |
| AC-2 manifest entry | PASS (met) | One hunk, `0 9`: the eight lines of the element and one blank line; the next element is now `BootReceiver` (`app/src/main/AndroidManifest.xml:132`). No mention of the class or `SMS_RECEIVED`. `<receiver`: 6 to 5. `uses-permission`: 20 and 20 |
| AC-3 `App` | PASS (met) | `1 3`: import deleted, toggle deleted, comment replaced as worded (`$S/App.java:254`). The method holds one statement (`$S/App.java:358`). Callers `:257`, `:288` and `enableOrDisableComponent` `:361-369` are unchanged |
| AC-4 port javadoc | PASS (met) | `1 1`: `$S/scheduler/BackupScheduler.java:32`; the sentence still names the other four call sites (`:32-33`) |
| AC-5 no reference | PASS (met) | Search of the whole tree outside `sdlc/` for `SmsBroadcastReceiver` and `SMS_RECEIVED`: no hit, exit 1. That covers `app`, `README.md`, ProGuard rules and the lint baseline. The `RECEIVE_SMS` line that must stay is `app/src/main/AndroidManifest.xml:17` |
| AC-6 tests | PASS (met) | The only change under `app/src/test` is the deleted file; none of its cases is in my JUnit output. INV-4 is carried by `$T/worker/BackupTriggerWorkerTest.kt:102-303` and `$T/service/WorkManagerSchedulerTest.kt:308-380` |
| AC-7 what must not change | PASS (met) | Empty diff for every path the criterion lists, and for `app/build.gradle`, `gradle.properties` and `app/lint-baseline.xml`. `app/src/main` shows exactly four paths. `RECEIVE_SMS` (`app/src/main/AndroidManifest.xml:17`) and `compat.SmsReceiver` (`:158-164`) are intact |
| AC-8 coverage | PASS (met; ruling 170) | Computed before the first edit: (40 - 21) / (58 - 26) = 19/32 (`$E/I0-floor.txt`). **My report: 19/32 = 59.4 %.** Floor 0.50 unchanged (`app/build.gradle:537`), no exclusion added, empty diff. `jacocoTestCoverageVerification` passes, so every floor holds |
| AC-9 merged manifests | PASS (met) | Both variants built by me: class 0, action 0, `RECEIVE_SMS` 1, `SMS_DELIVER` present, five receivers of the app. Both are identical to `$E/I3-merged-debug.xml` and `$E/I3-merged-release.xml`. My packaged manifests agree. Source: `app/src/main/AndroidManifest.xml:132-175` |
| AC-10 stored state | PASS (met) | The plan states the platform's behaviour per version, labelled "read", "derived" or "not read" (`plan.md:144-149`). The device shows the name before and gone after (`$E/IC3-emulator.txt`, steps 1 and 5), with no crash line. I did not repeat the bytecode reading |
| AC-11 contract and design | PASS (met) | No diff under design, requirements or change records. The texts hold: one incoming path, one production caller (`$S/worker/BackupTriggerWorker.kt:68`), permission kept. K-2 (contract `:312`) is now false, so it can be deleted. The contract is at v5, not v4 as the story says; K-2 and INV-4 carry over |
| AC-12 gate, lint, counts | PASS (met) | My gate, lint and `assembleRelease` all exit 0; 0 failures; 2 skipped, as at the start. Baseline file unchanged. `@Test`: 913 at `8dd46174`, **909** in the tree = 913 - 4 + 0. The start runs are the developer's (`$E/I0-gate.txt`, `$E/I0-lint.txt`). Release build path: `app/build.gradle:65-68` (lint settings) and task `lintVitalRelease`, passed |

**How I counted `@Test`:** a recursive search of the `.java` and `.kt` files under `app/src/test`, and `git grep --untracked`. Both give 909. JUnit also reports 909.

### Integration criteria

| Criterion | Status | What I verified |
|-----------|--------|-----------------|
| IC-1 no registry names it | PASS (met; ruling 113) | No `registerReceiver` and no `IntentFilter` in `app/src/main/java`. Five `ComponentName` lines: `$S/App.java:23`, `:366` (called only with `BootReceiver.class`, `:358`) and `$S/compat/SmsReceiver.java:5`, `:94`, `:101` (for itself) |
| IC-2 one incoming path | PASS (met) | Every hit of `scheduleIncoming()` accounted for: port `$S/scheduler/BackupScheduler.java:56`; implementation `$S/scheduler/WorkManagerScheduler.kt:142`; call `$S/worker/BackupTriggerWorker.kt:68`; comments `:41`, `:60` |
| IC-3 device check | PASS (met on the orchestrator's record) | See "The Device Check". The components it exercises: `$S/App.java:358`, `$S/worker/BackupTriggerWorker.kt:68`, `$S/scheduler/WorkManagerScheduler.kt:142` |

## My Runs

Six Gradle invocations, one at a time; the sixth is the reserve. No log shows a refusal by a repository or a download. The lock-file rule was not needed.

| # | Command | Duration | Result |
|---|---------|----------|--------|
| 1 | `./gradlew --version` | seconds | `exit=0`; Gradle 9.9.2; daemon JVM 25 from `gradle/gradle-daemon-jvm.properties` |
| 2 | `./gradlew clean :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:jacocoTestReport` | 2 min 18 s | `exit=0`; 909 tests, 0 failures, 0 errors, 2 skipped |
| 3 | `./gradlew :app:lintDebug` | 40 s | `exit=0`; no error; `51 errors were filtered out` |
| 4 | `./gradlew --continue :app:processDebugManifest :app:lintDebug`, J-1 applied | 39 s | `exit=1`; `MissingClass` |
| 5 | `./gradlew :app:testDebugUnitTest --tests "com.zegoggles.smssync.AppTest"`, J-1 applied | 17 s | `exit=0` |
| 6 | `./gradlew :app:assembleDebug :app:assembleRelease`, manifest restored | 59 s | `exit=0` |

- **Run 2** adds `:app:jacocoTestReport`, so that the XML report is certain to be written.
- **Run 6** had two reasons. Runs 4 and 5 left manifests of the injected state in `app/build`, and it gave me a release manifest and APK of my own.
- **Skipped tests:** `AppTest.shouldGetVersionName` and `AuthPreferencesTest.u012_robolectricSmoke_encryptedPrefsSecretStore_migrateFromPlaintext`.

**Coverage:** all 23 packages equal `$E/I3-jacoco-packages.txt`. In `receiver`: `BackupBroadcastReceiver` 10/11, `BootReceiver` 8/10, `PackageReplacedReceiver` 1/11. The two unstable patterns did not differ this time (`preferences` 448, `activity` 198).

**Lint baseline:** no entry names the removed class, there is no `MissingClass` entry, and the file equals HEAD's.

## Manifests and APKs

| Check | Debug | Release |
|-------|-------|---------|
| Merged manifest: class / `SMS_RECEIVED` | 0 / 0 | 0 / 0 |
| `RECEIVE_SMS` declared | 1 | 1 |
| Receivers of the app | 5 | 5 |
| `compat.SmsReceiver`: `SMS_DELIVER`, exported, `BROADCAST_SMS` | unchanged | unchanged |
| Dex files: `SmsBroadcastReceiver` / `BootReceiver` | absent / present | absent / present |

- "Five `<receiver`" holds for the source manifest and for the app's own receivers. The merged debug manifest has 14 in all; nine come from WorkManager and the profile installer.
- The developer's start and end release manifests differ by exactly nine deleted lines.
- My debug APK (SHA-256 `b57066b8…`) differs from the device-tested one (`a9c0e396…`). That is expected since U-076. I did not compare the contents. The three blobs and the two deletions tie the device check to the code to be committed.

## Injection J-1

| Step | Result |
|------|--------|
| Copy of the fixed manifest outside the repository | Blob `c1f18f623687594ded974bed3f499c321c42389b` |
| Element put back, once | Blob `4d7576f65807fd4773452a24689bc241e60e9225`, equal to HEAD's |
| `:app:processDebugManifest` | Passes |
| `:app:lintDebug` | **Fails.** `AndroidManifest.xml:132: Error: Class referenced in the manifest, com.zegoggles.smssync.receiver.SmsBroadcastReceiver, was not found in the project or the libraries [MissingClass]`; 1 error, 51 filtered |
| `AppTest` with J-1 still applied | **Passes:** 3 cases, 2 run, 1 skipped, no failure |
| **Restore, from my copy** | **`git hash-object` = `c1f18f623687594ded974bed3f499c321c42389b`**, 20:53:00Z; SHA-256 equal as well |

**Is a manifest entry without its class caught by something the repository runs?** Yes, by lint, and only by lint.
- The manifest merger accepts it.
- The unit tests are not a second guard, as far as I tried. The unit-test manifest of that run did contain the entry, and `AppTest` still passed. I ran only that class and did not look into why.
- CI runs `lint` (`.github/workflows/ci.yml`), but no hosted run has passed on this toolchain yet (code review R-4). Until then the guard is a local lint run.

## Does Anything Now Miss an Incoming SMS?

**No.** The deleted receiver was never delivered its broadcast, and the content trigger is unchanged. The device check shows it carrying an SMS to the mail account.

**The four conditions of the deleted tests:**

| Deleted test | On the incoming path today | Tested where |
|--------------|----------------------------|--------------|
| An SMS schedules a backup | Yes: `BackupTriggerWorker.kt:68` | `BackupTriggerWorkerTest`: `ac1_…`, `ac2_…`, both `ac3_…`, `ac7_debounce_…`, `ac8a_…` to `ac8c_…` |
| Not if auto backup is off | Yes: `WorkManagerScheduler.kt:148` | `BackupTriggerWorkerTest.ac5_autoBackupOffAtRunTime_noIncomingWork_success`; `WorkManagerSchedulerTest.ac5_scheduleIncoming_autoBackupDisabled_returnsNull` |
| Not without login | **No longer a condition:** neither `BackupTriggerWorker.kt:59-71` nor `WorkManagerScheduler.kt:142-152` reads it | Not applicable. A rejected login is handled later, in the backup itself (`BackupWorker.kt:280-283`) |
| Not before the first backup | **No longer a condition:** same lines | Not applicable. `isFirstBackup()` itself is tested in `PreferencesTest` |

**Guards the path has beyond these:**

| Guard | Place | Tested where |
|-------|-------|--------------|
| Incoming schedule zero or negative | `WorkManagerScheduler.kt:148` | `BackupTriggerWorkerTest.ac6_incomingDelayZero_…`, `ac6_incomingDelayNegative_…`; `WorkManagerSchedulerTest.ac5_scheduleIncoming_zeroTimeout_returnsNull` |
| Credentials not encrypted | `WorkManagerScheduler.kt:143`, `:212` | `BackupTriggerWorkerTest.ac4_…`; `WorkManagerSchedulerTest.se002_scheduleIncoming_…`, `se002_scheduleContentTrigger_…` |
| The trigger is registered only with auto backup on and a positive incoming schedule | `App.java:374`, `:379` | **Untested directly.** No test calls `App.rescheduleJobs()`. Older than this story; the run-time guards above are tested |

**The code review's claim (R-6), checked:**
- Correct: the two conditions do not exist on the incoming path. They had no effect before this story either, because the receiver never ran.
- **Not correct: that PO-2 settles it.** The story never mentions PO-2. BUG-023 `:422` holds "Keep as is" as a recommendation to the owner. The decision appendix carries the question as PO-E, and the last entry that names it (`:2831`) still lists it as open.
- Deleting the receiver does not prejudge the answer: BUG-023 describes a gate as one condition on the trigger path.

## The Device Check (IC-3)

Judged from `$E/IC3-emulator.txt` and `$E/IC3-log.txt` against section 10 of the plan. "Log" means that raw lines are committed. "Record" means that it rests on the orchestrator's written record.

| Step | Pass condition | Stated? | Basis | Judgement |
|------|----------------|---------|-------|-----------|
| 1 Before | Receiver in the resolver table; stored state, grant and version recorded | All but `versionName` | Record | Met |
| 2 Upgrade | `Success` | Yes | Record | Met |
| 3 Start | `Status: ok`; `MainActivity` on top; marker 1; clean; `toggle-boot` at least 1 | All; `toggle-boot=2`, `component-does-not-exist=0` | Log for the two toggle lines, neither naming the removed class; the rest record | Met |
| 4 Incoming SMS | Marker 1; clean; `trigger` and `enqueued-incoming` at least 1; `SUCCESS`; `backedUp` at least 1; `unrecoverable=0` | All; 1, 1, `SUCCESS`, 1, 0 | Log for the trigger, enqueue, start, `backedUp=1` and result; off screen and clean counts from the record | Met |
| 5 After | Not in the resolver table; `BootReceiver` is; later `lastUpdateTime`; clean | All; stored state gone | Record | Met |
| 6 Restart | Device seen to go away; `Status: ok`; clean; `bootup` and `toggle-boot` at least 1 | All; `gone-exit=0`, 1, 1 | Log for the toggle, `bootup` and `scheduleBootup` lines; the rest record | Met |

- **Code review R-3 is answered.** Every count the plan asks for is stated as a number, not only `RESULT clean`.
- **A cross-check that supports step 4:** the watermark in the log (`1798058533108`) is 20:42:13 UTC. The SMS was sent at 14:42:12 device time, which is 20:42:12 UTC. So the message backed up was the test SMS.
- **Rests on the record alone:** the package state before and after, the installation and its hashes, `MainActivity` on top, the launcher in front during the backup, the absence of crash lines (the committed extract is filtered and could not show one), and that the device disconnected.
- **Not stated:** that the extract went through the sanitiser, as the story asks. I searched it: no address, host name, phone number or message text.
- The story's wording "opened from the launcher" was met with `am start`, as ruling 113 allows.
- **Not shown:** a release build on a device, Android 7 to 15, the owner's phones, a restore while an SMS arrives.

## Requirement Traceability

| Document | Scope that concerns this story | Implemented | Gap |
|----------|--------------------------------|-------------|-----|
| CR-017, items 1 to 6, and ruling 56 | Delete class, entry, toggle, test and javadoc name; keep `RECEIVE_SMS`; keep the floor; static manifest check | All | None |
| CNTR-MODERNIZATION-004 v5, K-2 | Class, entry and toggle leave the code | `$S/App.java:357-359`; `app/src/main/AndroidManifest.xml:132` | None; X-2a can be applied |
| DES-MODERNIZATION-005 D-7, D-10, D-27 | What goes, what stays, static check | All | None |
| DES-MODERNIZATION-014 E-1 to E-3 | The receiver is to be removed by its own story | Done | Texts follow by X-2e to X-2h |
| REQ-MODERNIZATION-005 | The incoming backup keeps working | `$S/worker/BackupTriggerWorker.kt:68` | None |
| REQ-MODERNIZATION-015 AC-13 (CR-016) | Count rule: each deleted test named with its reason | Log, "Count Record" | None |

## Integration Path Verification

The story adds no component. The paths it touches:

| Component | Entry point | Call path | Verified |
|-----------|-------------|-----------|----------|
| Incoming backup | SMS provider change | `WorkManagerScheduler.kt:211-240` → `BackupTriggerWorker.kt:59-68` → `WorkManagerScheduler.kt:142-162` → `BackupWorker` | Yes; device log |
| Registration of the trigger | Settings event | `App.java:280-289` → `:371-380` | Yes; device log |
| `BootReceiver` toggle | App start, settings event | `App.java:257`, `:288` → `:357-359` → `:361-369` | Yes; device log |

### Capabilities Inventory

| Item in the log | Status | Verified |
|-----------------|--------|----------|
| `BootReceiver` toggle and both callers | RETAINED | Yes, `App.java:358`, `:257`, `:288` |
| `RECEIVE_SMS`; `compat.SmsReceiver` | RETAINED | Yes, `app/src/main/AndroidManifest.xml:17`, `:158-164` |
| Port operations | RETAINED | Yes, only `BackupScheduler.java:32` changed |
| `onReceive`; test seams | INTENTIONALLY REMOVED | Justified by AC-1, AC-6 and ruling 56 |
| Login and first-backup conditions | INTENTIONALLY REMOVED | Justified by AC-1 and AC-6. The second reason given, PO-2, is not a decision (F-1) |
| Last writer of the app log | Not listed | True omission (code review R-1), without effect: the line never ran |

## Behavioral Contract Verification

| Contract | Clause | Implementation | Match |
|----------|--------|----------------|-------|
| CNTR-MODERNIZATION-004 | INV-4: the content trigger is the one incoming path, two stages | `BackupTriggerWorker.kt:68`; `WorkManagerScheduler.kt:154-162` | Yes |
| CNTR-MODERNIZATION-004 | `scheduleIncoming()` stays a port operation | `BackupScheduler.java:56` | Yes |
| CNTR-MODERNIZATION-004 | `RECEIVE_SMS` stays | `app/src/main/AndroidManifest.xml:17` | Yes |
| CNTR-MODERNIZATION-005 | The `BACKUP` broadcast receiver is unchanged | `BackupBroadcastReceiver.java`, empty diff; exported with the same action in both merged manifests | Yes |

**Runtime claims in the log:** two.
- **Lint guard:** its probe is adequate, and I repeated it.
- **Update, start, restart, incoming SMS:** the log marks it UNVERIFIED, with a specific reason. IC-3 has since supplied the observation for Android 16. For other levels it stays **unverified**.

## Findings

| Id | Severity | Finding | Where it goes |
|----|----------|---------|---------------|
| F-1 | Low | PO-2 / PO-E is cited as decided (`plan.md` section 5, `implementation-log.md:159`, `:193`, `review-code.md` R-6). It is open with the owner | Owner's question list; correct the wording in the closing record |
| F-2 | Informational | The unit tests do not catch a manifest entry without its class (tried with `AppTest`). This answers the point ruling 170 left open | Closing record |
| F-3 | Informational | No test covers the conditions in `App.rescheduleJobs()` (`App.java:371-383`). Older than this story | U-083, which changes that method |

## Open Items and Hand-Overs for the Close-Out

| # | Item | Receiver |
|---|------|----------|
| 1 | Commit the five code files as one commit; run the plan's section 9 commands on it | Orchestrator |
| 2 | Apply X-2a to X-2i and X-9. I counted each old text: found exactly once. Use CR-018's texts, not the story's X-2: K-3 and K-4 must stay | Orchestrator, CR-018 |
| 3 | The plan's table "For the v5 record" is covered by X-2b to X-2i | Nothing further |
| 4 | R-1: the app log has no writer left; the README still asks for it (`README.md:206-208`, `:263`); `BUG-039…md:227` still says one writer remains | BUG-039; the owner's decision on the app log |
| 5 | R-2: stale texts `BackupScheduler.java:32-33`, `App.java:256`, and in `app/build.gradle` the Rule 11 heading (`:522`) and the missing 19/32 measurement. None is in the record yet | BUG-038 |
| 6 | R-3: `RESULT clean` means "no crash seen", not "the step worked"; `baseline` passes on an empty file | Note for whoever reuses the tool |
| 7 | R-4: lint is the only guard; a baseline refresh must never accept `MissingClass`; no hosted run yet | BUG-039, item 6 |
| 8 | SR-2: another app can make the main screen ask for `RECEIVE_SMS`. Not in the record yet | BUG-035, item 1 |
| 9 | SR-3: browser sign-in without `state` or PKCE. `BUG-044` appeared in the tree during my run and covers it. It is not mine; it needs its own commit decision | BUG-044 |
| 10 | F-1: the open owner question PO-E | Owner |
| 11 | F-3: no test for `App.rescheduleJobs()` | U-083 |
| 12 | Moved line numbers in U-083, U-073 and BUG-043 (code review R-8) | Those stories, at their start |
| 13 | The "nine self-mapped classes" list has eight after this story (plan, section 9) | U-073's planner |
| 14 | CNTR-MODERNIZATION-006 `:44` still names the receiver as a publisher of events | Housekeeping record (CR-017, ruling 8) |
| 15 | Grant of `RECEIVE_SMS` and delivery of an SMS during a restore | U-073's device check |
| 16 | Keep `sdlc/.skill-context.json` out of the commit; check the story's status after this file (the framework may set it to done) | Orchestrator |

DES-MODERNIZATION-007 `:325` and DES-MODERNIZATION-012 `:183` also name the receiver. CR-017 left them on purpose as history, so nothing is owed there.

## What I Did Not Verify

- Any device step, and the raw dumps behind the device record.
- The start gate and start lint before the first edit; I read their evidence.
- The plan's bytecode reading of the stored enabled state, and the platform rules on the delivery of `SMS_RECEIVED` and `SMS_DELIVER`.
- Whether a unit test other than `AppTest` would fail under J-1.
- Whether my debug APK equals the device-tested one in content.
- What a backup does from end to end when no login was ever set.

## State of the Tree

Before my first run and after my last: HEAD `8dd46174`; blobs `c1f18f623687594ded974bed3f499c321c42389b` (manifest), `474f54a6d800c2e814934df3ae3c74e28551c2f6` (`App.java`), `c804cb4701f9f645036d4d76f0258a7f30cdf861` (`BackupScheduler.java`); the two files deleted; nothing else under `app/` differs; nothing staged. This file is the only one I wrote in the repository.

## Phase Completion Report
---
story_id: "U-077"
phase: "validation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-077/qa-results.md"
story_status: "in-progress"
current_build_phase: "validation"
ac_passed: 15
ac_total: 15
tests_run: 909
tests_passed: 907
errors: []
notes: "All 15 criteria met on the uncommitted tree; IC-3 rests on the orchestrator's device record. F-1: the owner question PO-E (BUG-023, PO-2) is still open, although the plan, the log and the code review cite it as decided."
---
