---
artifact_type: implementation-log
story_id: "U-077"
verdict: "PASS"
agent: "Developer"
timestamp: "2026-12-23T20:37:46Z"
files_changed: 5
files_created: 0
tests_added: 0
tests_passing: 907
---

# Implementation Log: U-077

Plan: `sdlc/artifacts/build/sprints/sprint-025/U-077/plan.md` (iteration 1 with Amendment A1), read with ruling 170 below.

## Summary

**I0 to I3 are complete. Nothing is committed.** The SMS-received receiver is gone: its class, manifest entry, enable/disable
in `App`, test and javadoc mention. `RECEIVE_SMS` and the default-SMS receiver stay. The final gate has 909 tests and 0 failures, lint is
green, and each merged manifest loses exactly the receiver's element. The device check IC-3 has not been run; it is the orchestrator's.

| Step | State |
|------|-------|
| I0 start state and baseline | Done; stopped on row D5 (coverage 40/58, plan 39/58), resolved by ruling 170 |
| I1 removal | Done; all blobs equal the plan's |
| I2 injection J-1 | Done; lint reports the returned entry; restored by hash |
| I3 end | Done; every check as expected, coverage as ruled |

## I0: Start State and Baseline

| Item | Read | Plan |
|------|------|------|
| `START` | `8dd46174c7df4159a6fe366754a474f08493cc74`; descendant of `818ebb06` | the commit that closes U-076 |
| Six earlier stories | all `done` | `done` |
| `git status` on the checked paths | empty | empty |
| Blob `AndroidManifest.xml` | `4d7576f65807fd4773452a24689bc241e60e9225` | equal |
| Blob `App.java` | `0d761d17ba2a44d9f76b6cc414fe0de7c249fbcc` | equal |
| Blob `BackupScheduler.java` | `bbb2945f5680ff5cb62c26b649907053cc46913a` | equal (the plan expected U-076's edit) |
| Blob `SmsBroadcastReceiver.java` | `b67a8dce742d4ecbfd6f6a1752a3b653804bd4c5` | equal |
| Blob `SmsBroadcastReceiverTest.java` | `9015ee141d6cb0625449a572c0d62bddcda99307` | equal |
| Blob `u077_check.py` | `ff8c6fdd591ca2b31495cd1fc441de2173318029` | equal |
| `text start` | exit 0, `mismatches=0` | equal |
| `text fixed` (failing first) | exit 1, `mismatches=18` | equal |
| `baseline` | 51 entries, `naming-the-receiver=0`, exit 0 | none names it |
| References outside `sdlc/` | 17 lines in 5 files | 17 |
| Registrations | 6, all `ComponentName`, none `registerReceiver` | 6 |
| `<receiver`, `uses-permission` | 6, 20 | 6, 20 |
| `C0` (at `START`) | 913 | 913 |
| R | 4 | 4 |
| Gate | `exit=0`, 1 min 49 s | `exit=0` |
| `T0`, `S0` | 913 tests, 0 failures, 0 errors, 2 skipped | `S0` at most 2 |
| Merged and packaged manifests, APKs, both variants | `mismatches=0`; `class=1 action=1 permission=1` | equal |
| `merged fixed` on the start manifests (failing first) | exit 1, three `BAD` lines per variant | equal |
| **`receiver` coverage** | **40/58; expected after the deletion 19/32 = 0.5938, `met`, `spare-lines=3`** | **39/58; 18/32 = 0.5625, `spare-lines=2`** |
| `:app:lintDebug` | `exit=0`; no new issue, 51 filtered by the baseline; no "not found" number | `exit=0` |
| `START_APK_SHA` (debug) | `98a67cdaeee8330e15ba0acbbd9dea5f02b7472c716b7a690024b8b28800ee32` | recorded |

**The stop.** Row D5 and the session's binding point 3 name a `receiver` coverage other than section 2.5's as a stop. The I0
lint was still run, because "after I0" is the first safe stopping point and that step edits nothing. The extra line is
`PackageReplacedReceiver.java:15`. I1 began after ruling 170, with the resume checks of section 9 clean.

## Ruling 170 (orchestrator, 2026-12-23): the receiver package's coverage at the start

"The plan's section 2.5 predicts the `receiver` package at 39 of 58 covered lines at the start and 18 of 32 after the deletion (56.25 %, two lines to spare). At I0 the package measures 40 of 58: `PackageReplacedReceiver` has one covered line (line 15, the class declaration) where the plan has none. The orchestrator checked the committed evidence of the two stories before this one: `U-072/evidence/I4-jacoco-packages.txt` and `U-076/evidence/I6-jacoco-packages.txt` both read `com.zegoggles.smssync.receiver 40/58 69.0%`, and the comment of coverage Rule 11 in `app/build.gradle` records the same figure for story U-071 with its cause (since Android Gradle Plugin 9.5.2 the unit-test manifest holds the app's receivers, so that line runs again). The plan took its figure from story U-075, which is older. So the start figure is 40 of 58, and the expected figure after the deletion is 19 of 32 (59.38 %, three lines to spare; the floor 0.50 is met with more room than planned, and no test has to be added under AC-8). Where the plan, its tool or a check expects 39/58 or 18/32, the accepted values are 40/58 and 19/32, with the per-class figures as measured at I0 (`SmsBroadcastReceiver` 21/26, `BackupBroadcastReceiver` 10/11, `BootReceiver` 8/10, `PackageReplacedReceiver` 1/11). **Any other figure at I3 is row D5 again: stop and report.** Nothing else of the plan changes: the edits, their blobs, the check tool, the counts and the injection J-1 do not depend on this figure.
Two texts of the plan are overtaken by the same fact and are read accordingly: (1) L6, section 2.1 and scope concern SC-5 say the unit-test manifest declares none of the app's components; since Android Gradle Plugin 9.5.2 it declares the receivers. Whether a unit test would now fail on a manifest entry without its class is not tried in this story; the injection J-1 stays as planned (the manifest task and lint), and the log says so. (2) Scope concern SC-6 quotes the Rule 11 comment as '29/58'; the comment today ends with story U-071's measurement, 40 of 58 with six receivers, which stays true as a statement about U-071. **`app/build.gradle` is not edited in this story** (the plan leaves it unedited; AC-8 allows an edit of those comment lines and does not require one); the new measurement is recorded in the log and in the story, and the missing comment line is handed to the documents record BUG-038 by the orchestrator."

**How the tool met the ruled figures:** `u077_check.py` holds no typed 39/58 or 18/32. It computes the ratio from the report and
exited 0 both times, so nothing was blocked and nothing was edited.

## I1: The Removal

The deletions came first, then the five edits with the Edit tool.

| File | Before | After | Numstat |
|------|--------|-------|---------|
| `app/src/main/AndroidManifest.xml` (E-1) | `4d7576f6…` | `c1f18f623687594ded974bed3f499c321c42389b` | `0 9` |
| `App.java` (E-2, E-3, E-4) | `0d761d17…` | `474f54a6d800c2e814934df3ae3c74e28551c2f6` | `1 3` |
| `scheduler/BackupScheduler.java` (E-5) | `bbb2945f…` | `c804cb4701f9f645036d4d76f0258a7f30cdf861` | `1 1` |
| `receiver/SmsBroadcastReceiver.java` | `b67a8dce…` | deleted | `0 111` |
| `SmsBroadcastReceiverTest.java` | `9015ee14…` | deleted | `0 78` |

All blobs and figures equal the plan's; one, three and one hunks. `text fixed`: `mismatches=0`. `inject`: ten slips, each found as
expected. Evidence: `evidence/I1-checks.txt`.

## I2: Injection J-1

The manifest entry came back without its class (`evidence/mutation-log.md`).

| Observation | Result | Plan |
|-------------|--------|------|
| `:app:processDebugManifest` | passes: the manifest merger does not check that the class exists | not stated |
| Merged manifest | `merged-exit=1`, three `BAD` lines | equal |
| `:app:lintDebug` | `exit=1`; one new error, `MissingClass`, severity `Error`, naming the receiver | equal |
| Restore | `restored: 2026-12-23T20:34:21Z sha-exit=0`; `text fixed` 0 mismatches | equal |

Lint, which CI runs, guards against the entry's return. **Not tried (ruling 170):** whether a unit test would now fail on such an
entry, given that the unit-test manifest declares the receivers.

## I3: End

| Item | Start (I0) | End (I3) |
|------|-----------|----------|
| Gate | `exit=0`, 1 min 49 s | `exit=0`, 1 min 53 s |
| Gradle tests | 913, 0 failures, 2 skipped | **909**, 0 failures, 0 errors, 2 skipped |
| `@Test` count | `C0` = 913 | 909 |
| Lint | `exit=0`, no new issue, 51 filtered | the same |
| Receivers of the app, both merged manifests | 6 | 5 |
| `RECEIVE_SMS`, both merged manifests | 1 | 1 |
| Merged manifests, I0 against I3 | | `0 9` in each variant, exactly the receiver's element |
| Class in the dex files, debug and release | present | absent; `BootReceiver` present |

The source manifest has twenty `uses-permission` lines before and after. The built manifests have 21 before and after: the build adds
`com.zegoggles.smssync.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.

`mergedinject`: four slips, each found. All final checks give the plan's values (`evidence/I3-final-checks.txt`): `references-exit=1`,
five `ComponentName` lines, `scheduleIncoming()` as at I0 without the class, and nothing under any "must be empty" path.

### Coverage (AC-8)

| Class | I0 | I3 |
|-------|----|----|
| `SmsBroadcastReceiver` | 21/26 | deleted |
| `BackupBroadcastReceiver` | 10/11 | 10/11 |
| `BootReceiver` | 8/10 | 8/10 |
| `PackageReplacedReceiver` | 1/11 | 1/11 |
| **Package `receiver`** | **40/58 = 0.6897** | **19/32 = 0.5938** |

Before the first edit: (40 - 21) / (58 - 26) = 19/32. Measured: the same, as ruled. Floor 0.50, met with three spare lines. The Rule 11
comment in `app/build.gradle` now lacks this story's measurement (five receivers; 19 of 32); that is handed to BUG-038.

`:app:jacocoTestCoverageVerification` passes, so every floor holds. The other packages (percent; floor in brackets), unchanged unless noted:
root 58.6 (50), `activity` 19.6 (10), `activity.auth` 0 (0), `activity.events` 0 (0), `activity.fragments` 12.3 (10), `auth` 78.7 (70),
`calendar` 74.0 (70), `compat` 26.8 (20), `contacts` 81.1 (70), `di` 10.3 (3), `mail` 80.4 (70), `mail.transport` 84.0 (70),
`preferences` 81.9 (65), `scheduler` 77.6 (60), `service` 87.6 (70), `service.exception` 78.9 (70), `service.state` 95.1 (70),
`tasks` 0 (0), `utils` 15.1 (10), `worker` 100 (90).

**Known flicker:** `activity` covers 197 lines at I0 and 198 at I3. BUG-039 item 4 lists both values. No row fired on it.

### APKs

| APK | SHA-256 |
|-----|---------|
| Start, debug | `98a67cdaeee8330e15ba0acbbd9dea5f02b7472c716b7a690024b8b28800ee32` |
| **End, debug** (`app/build/outputs/apk/debug/app-debug.apk`) | `a9c0e3966e54cf9c8568549086e6227aaea2fb813abb9a63c319544a32f028ce` |

Copies of both are in the developer's session scratch folder. The debug APK has not been byte-reproducible since U-076: a later build
may differ in the archive's entry order.

## Count Record (AC-12)

`C0 - R + A` = 913 - 4 + 0 = **909**. No test was added and no other test was edited. Deleted from
`com.zegoggles.smssync.receiver.SmsBroadcastReceiverTest`:

| Deleted test | Reason |
|--------------|--------|
| `shouldScheduleIncomingBackupAfterIncomingMessage` | Its subject is deleted (AC-6; CR-017 item 2; ruling 56). `BackupTriggerWorkerTest` covers the call to `scheduleIncoming()` |
| `shouldNotScheduleIfAutoBackupIsDisabled` | Subject deleted. The rule lives in `scheduleIncoming()` and is tested with the scheduler |
| `shouldNotScheduleIfLoginInformationIsNotSet` | Subject deleted. The condition existed only in the receiver (BUG-023, PO-2) |
| `shouldNotScheduleIfFirstBackupHasNotBeenRun` | The same |

## AC-10: The Stored Enabled State

As the plan states in 2.4, before the build: Android 15 and 16 drop the record of an undeclared component at the update; 7.0, 8.0,
9, 10, 13 and 14 keep the name (read in the bytecode); 7.1, 8.1, 11 and 12 are not read. A left-over name is harmless and cannot
be cleaned up. IC-3 records what Android 16 does.

## Files Modified

| File | Why |
|------|-----|
| `app/src/main/AndroidManifest.xml` | The receiver's element deleted |
| `app/src/main/java/com/zegoggles/smssync/App.java` | Its import, toggle line and name in a comment deleted |
| `app/src/main/java/com/zegoggles/smssync/scheduler/BackupScheduler.java` | Its name in the javadoc deleted |
| `app/src/main/java/com/zegoggles/smssync/receiver/SmsBroadcastReceiver.java` | Deleted |
| `app/src/test/java/com/zegoggles/smssync/receiver/SmsBroadcastReceiverTest.java` | Deleted |

## Files Created

No code file. This log, `evidence/tools/u077_check.py`, `evidence/mutation-log.md` and the `evidence/I0-*`, `I1-*`, `J-1-*`, `I3-*` files.

## Test Results

End gate: 909 tests, 907 passed, 2 skipped, 0 failures.

## Regression Results

### Capabilities Inventory

| Capability of the deleted class | State |
|---------------------------------|-------|
| `onReceive`: on `SMS_RECEIVED`, calls `scheduleIncoming()` | INTENTIONALLY REMOVED (AC-1; CR-017; ruling 56). Never delivered (BUG-023). The path stays through `worker/BackupTriggerWorker.kt:68` |
| Login and first-backup conditions, and their log messages | INTENTIONALLY REMOVED (AC-1). They existed only here; keep as is (BUG-023, PO-2) |
| Protected test seams (`getScheduler`, `getPreferences`, `getAuthPreferences`) | INTENTIONALLY REMOVED with the class (AC-1, AC-6) |

| Kept in the edited files | State |
|--------------------------|-------|
| `BootReceiver` toggle and both callers | RETAINED (`App.java:358`, `:257`, `:288`) |
| `RECEIVE_SMS`; `compat.SmsReceiver` with `SMS_DELIVER` | RETAINED (`AndroidManifest.xml:17`, `:158-162`) |
| The scheduler port's operations | RETAINED; one javadoc line changed (`BackupScheduler.java:32`) |

**Integration path.** No new code. An incoming SMS reaches the backup through the content trigger, `BackupTriggerWorker.kt:68`,
`BackupScheduler.java:56` and `WorkManagerScheduler.kt:142`.

## Contract Adherence

`CNTR-MODERNIZATION-004` v4, no deviation:
- INV-4, one incoming path: `scheduleIncoming()` has one production caller, `worker/BackupTriggerWorker.kt:68`.
- `RECEIVE_SMS` stays: `AndroidManifest.xml:17`.
- Item K-2 is now false on this tree (class, entry and toggle are gone), so edit X-2 can be applied at the close.
- No port signature changed. No contract, design or requirement file was edited.

## Runtime Claims

- **Claim:** If the receiver's manifest entry returns without its class, `:app:lintDebug` fails and names it.
  - **Class:** other (build tool behaviour)
  - **Probe design:** The real entry was put back into the real manifest while the class was absent, and the same lint task that CI's
    lint covers was run. It could have failed to show the claim: lint exiting 0 would refute it, as it exits 0 on the same tree without the entry (I3).
  - **Probe command + raw output:** `./gradlew --console=plain --continue :app:processDebugManifest :app:lintDebug`
    ```
    Lint found 1 error (and 51 errors filtered by baseline lint-baseline.xml)
    > Task :app:lintDebug FAILED
    exit=1
    ```
    The issue is in `evidence/J-1-lint.txt`.
- **Claim:** After an update from a build with the receiver, the app starts, a restart is clean, and incoming SMS are still backed up (AC-10, IC-2, IC-3).
  - **Class:** crash/interrupt resilience
  - **Escape-hatch justification:** UNVERIFIED here. It needs an installed older build, the device's package manager and a configured mail
    account. The story reserves the device check for the orchestrator, and this session may use no device or emulator. No narrower probe reaches
    the package manager's stored state. Plan section 10 is the probe.

## Notes

- **Gradle runs:** 5, the plan's number (gate and lint at I0, J-1, gate and lint at I3), plus status queries. No log shows a refused request or a download.
- **Rows fired:** D5 at I0, resolved by ruling 170. The lock-file rule was not used.
- **Not verified:** IC-3; the points of plan section 8.4 that need a device or were recalled; a unit test's behaviour on an entry without its class.
- **Hand-over:** everything is uncommitted and nothing is staged. The next steps are the reviews, the orchestrator's one commit with the
  file list of plan section 9, and IC-3.

## Phase Completion Report
---
story_id: "U-077"
phase: "implementation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-077/implementation-log.md"
story_status: "in-progress"
current_build_phase: "review"
files_changed:
  - "app/src/main/AndroidManifest.xml"
  - "app/src/main/java/com/zegoggles/smssync/App.java"
  - "app/src/main/java/com/zegoggles/smssync/scheduler/BackupScheduler.java"
  - "app/src/main/java/com/zegoggles/smssync/receiver/SmsBroadcastReceiver.java"
  - "app/src/test/java/com/zegoggles/smssync/receiver/SmsBroadcastReceiverTest.java"
tests_run: 909
tests_passed: 907
errors: []
notes: "I0 to I3 done with ruling 170 (receiver coverage 40/58 to 19/32). 5 Gradle runs. Nothing committed. IC-3 is the orchestrator's."
---
