---
artifact_type: review-code
story_id: "U-077"
verdict: "PASS"
agent: "Code Reviewer"
timestamp: "2026-12-23T20:43:07Z"
blockers: 0
warnings: 4
---

# Code Review: U-077

Scope: the uncommitted working tree on `8dd46174`. `$S` is `app/src/main/java/com/zegoggles/smssync`.

## Verdict: PASS WITH FINDINGS

Nothing Critical, High or Medium is open. Four findings are Low, five are Informational. None asks for a change to the code before the commit.

- **The removal is complete and safe.** No reference to the class, its action or its toggle is left outside `sdlc/`. Nothing that something else needs went with it.
- **No working incoming path is lost on any supported level (API 24 and up).** `exported="false"` alone stops delivery there. This is platform knowledge, not a test on each level; only API 36 was observed.
- **The ten close-out edits can be applied:** X-2a to X-2i and X-9 each find their old text exactly once.
- **Still open:** the device check IC-3 (orchestrator). The claim "the app starts and is clean after an update" is UNVERIFIED until it has run.

## Findings

No blockers.

| Id | Severity | File:line | Finding | Why it matters | Suggested fix or owner |
|----|----------|-----------|---------|----------------|------------------------|
| R-1 | Low | `$S/utils/AppLog.java:36`, `:67-86`; deleted class `:89`; `README.md:206-208`, `:263`; `BUG-039…md:227`; `implementation-log.md:193` | The app log now has no writer. The deleted class held the only `new AppLog(...)`. The implementation log records its messages as removed, but not that they were the last ones. `BUG-039:227` will wrongly say one writer remains, and the README still asks for this log in bug reports | The setting and "View log" lead to a file nothing writes. In practice nothing changes: the line has not been reachable since U-001 | Correct `BUG-039:227` at the close; the owner's decision on the app log covers the rest. Classification: defer-justified — the decision to restore or remove the app log is with the product owner; home `BUG-039` |
| R-2 | Low | `app/build.gradle:522`; `$S/App.java:256`; `$S/scheduler/BackupScheduler.java:32-33`; `BUG-038` | The stale-text list (SC-6) misses one: the Rule 11 heading "SMS/MMS/boot broadcast receivers". The package now has no SMS receiver, and never had the MMS one. None of the SC-6 texts, nor the missing 19/32 measurement, is in `BUG-038` yet | A hand-over that is not written down is lost at the close | Add four entries to `BUG-038` at the close (section 5). Classification: defer-justified — AC-3, AC-4 and ruling 170 forbid these edits here; home `BUG-038` |
| R-3 | Low | `evidence/tools/u077_check.py`, modes `log` and `baseline` | `log` prints `RESULT clean`, exit 0, for a log with one harmless app line and zero for `toggle-boot`, `bootup`, `trigger` and `enqueued-incoming`. `baseline` passes on a file with no entries. I ran both | "clean" means "no crash seen", not "the step worked". Read alone, it could pass a device step in which nothing happened | In IC-3, read the counts as plan section 10 asks, never `RESULT clean` alone. The baseline result here is sound: it read 51 entries. Classification: defer-justified — the plan's pass rules already require the counts; owner: orchestrator, IC-3 |
| R-4 | Low | `implementation-log.md:97`; `.github/workflows/ci.yml:50`; `app/build.gradle:68`; `app/lint.xml` | "Lint, which CI runs, guards against the entry's return" is right for a local run and for the workflow as written, but no hosted run has passed on this toolchain, and the first is expected to stop at `aapt2` verification (`BUG-039`, item 6). A regenerated baseline could also hide `MissingClass` | The guard works only when someone runs lint, and only while the class is absent | No change here. A baseline refresh must never accept `MissingClass`. Classification: defer-justified — the hosted run already has a home, `BUG-039` item 6 |
| R-5 | Informational | `plan.md` 2.1; `BUG-023…md:401` | "`RECEIVE_SMS` is never requested" is not a second cause of non-delivery on API 24 and 25. There, granting `READ_SMS` also grants the other declared permissions of the SMS group | The conclusion holds, because `exported="false"` blocks delivery alone. Nobody should rely on the second reason for those levels | Classification: defer-justified — wording only, and the owner's phones run Android 11 or later |
| R-6 | Informational | `BackupTriggerWorker.kt:58-70`; `WorkManagerScheduler.kt:142-152` | The login and first-backup conditions of the deleted class exist nowhere on the incoming path, so no test covers them there | Known and ruled: "keep as is" (BUG-023, PO-2). This story does not change it, since the receiver never ran | Classification: defer-justified — product-owner item PO-2 |
| R-7 | Informational | `plan.md:880-883`; `implementation-log.md:205-210` | The log checks against contract v4 and names edit X-2. The contract is at v5, and CR-018 replaced X-2 with X-2a to X-2i and X-9. The plan's "whole blockquote goes" no longer applies: K-3 and K-4 are still open | Applying the old X-2 would delete two open items | Use CR-018's texts. The code also meets v5 for this story's scope. Classification: defer-justified — the orchestrator's close-out |
| R-8 | Informational | `U-083-…md:65`, `:156`, `:225`, `:248`; `U-073-…md:230`, `:318`, `:374`; `BUG-043…md:44` | Line numbers quoted by later stories have moved (section 9) | They locate by text or blob, so nothing breaks | Classification: defer-justified — each story re-reads its lines at its start |
| R-9 | Informational | `evidence/J-1-lint.txt` | The file holds the `MissingClass` issue but not the run's exit code or "Lint found 1 error" line. Those are only in the two logs | A later reader cannot check the failing exit from raw output | Classification: defer-justified — the severity `Error` in the raw excerpt supports the result |

## 1. Is the Removal Complete and Safe?

**References.** `git grep` over the whole repository outside `sdlc/` finds no `SmsBroadcastReceiver` and no `SMS_RECEIVED`. ProGuard rules, `lint.xml`, the lint baseline, resources, workflows and the root documents have none.

**What only the class used.** It used no resource. `Preferences.isFirstBackup()` and `AuthPreferences.isLoginInformationSet()` still have callers (`MainActivity.java:392`, `:395`; `BackupWorker.kt:270`). `AppLog`'s constructor and append methods have none (R-1).

**`App.java`.** Only the receiver's own line went. The remaining toggle behaves as before:

| Auto backup | `BootReceiver`, at start and on each settings event |
|-------------|------------------------------------------------------|
| On | Enabled (`App.java:257`, `:288`, `:358`) |
| Off | Disabled (same lines) |

The comment's first line is now true. Its third line, "Receivers remain enabled", is still false: `BootReceiver` is disabled when auto backup is off. That is older than this story (R-2).

**What the class did when it ran.** On `SMS_RECEIVED` it called `scheduleIncoming()` if auto backup was on, login was set and a first backup had run. Otherwise it wrote two logcat lines and, with the app log's debug option on, one "Not set up to back up" line to the app log. Any other action gave a warning.

**The app log after this story.** Confirmed: line 89 was its last writer. The viewer shows an old file if one exists, otherwise "Log is empty". The debug option still has an effect elsewhere: `App.java:262` and `BackupWorker.kt:164` read it. The owner decides about this function; it is not a defect of this story.

## 2. Is an Incoming SMS Missed That Was Caught Before?

No. At HEAD the receiver had `exported="false"`, permission `BROADCAST_SMS` and the `SMS_RECEIVED` filter.

| Statement | Basis |
|-----------|-------|
| `SMS_RECEIVED` goes to non-default apps that hold `RECEIVE_SMS` and have an **exported** receiver, on every level from 24 up. Only `SMS_DELIVER` is reserved for the default app | Known platform behaviour, not looked up here |
| The phone process sends it under its own user id, not the system server's. A non-exported component accepts only its own app, root and the system server | Known platform behaviour, not looked up here |
| So no level from 24 up delivered it to this receiver | Inferred from the two rows above. A phone maker's own build could differ |
| Observed: no `onReceive(` line on API 36 | BUG-023, one emulator |

`BootReceiver` and `PackageReplacedReceiver` are not exported either, but the system server sends their broadcasts, so they work.

**Delay of the remaining path, for comparison.** A working receiver would have waited only the "incoming schedule" (default 60 s, `Defaults.java:15`). The content trigger adds its own wait: seconds when its period is fresh, otherwise up to about 15 minutes, and longer when the system's quota holds the job (`BUG-025`). That has been the real behaviour since U-001, so this story does not change it.

## 3. The Stored Enabled State After an Update

- **The plan is right that nothing can crash.** The remaining `setComponentEnabledSetting` calls name `BootReceiver` (`App.java:365`) and `compat.SmsReceiver` (`SmsReceiver.java:95`, `:102`). Both are declared in both merged manifests.
- **Nothing is left to clean up.** A stored state only modifies a declared component, so a left-over name has no effect. The one call that could reset it is refused for an undeclared component.
- **Not confirmed by me:** the per-version table (dropped on 15 and 16, kept on earlier levels). The plan read it in bytecode; I did not repeat that. IC-3 shows it for one device.

## 4. `RECEIVE_SMS` Stays

The reason is right. The platform sends `SMS_DELIVER` only to a default SMS app that holds `RECEIVE_SMS`, and `compat/SmsReceiver` stores the messages that arrive during a restore. This is known behaviour, not tested here; U-073 reads the grant.

The app never requests the permission from the user. The run-time requests are for reading SMS, call log and contacts, for notifications, accounts and the calendar.

## 5. Comments the Removal Makes Untrue

The `BackupScheduler.java` javadoc edit is correct. These four texts belong in `BUG-038`:

| Text | State |
|------|-------|
| `BackupScheduler.java:32-33` | Names `SmsBackupService`, which is gone; omits `BackupTriggerWorker` and `MainViewModel` (older; SC-6 names the first two points) |
| `App.java:256` | False for `BootReceiver` (older; in SC-6) |
| `app/build.gradle:528-537` | True as history, but lacks 19/32 with five receivers. Leaving the file unedited is acceptable: AC-8 allows the edit and does not require it |
| `app/build.gradle:522` | "SMS/MMS/boot broadcast receivers" is wrong for this package (**not in SC-6**) |

I found no other untrue comment in the scheduler, the worker or the tests.

## 6. The Four Deleted Tests

| Test | Where its condition is tested now |
|------|-----------------------------------|
| `shouldScheduleIncomingBackupAfterIncomingMessage` | `BackupTriggerWorkerTest`: `ac1`, `ac2`, both `ac3`, `ac7`, `ac8a` to `ac8c` |
| `shouldNotScheduleIfAutoBackupIsDisabled` | `BackupTriggerWorkerTest.ac5_autoBackupOffAtRunTime_noIncomingWork_success`; `WorkManagerSchedulerTest.ac5_scheduleIncoming_autoBackupDisabled_returnsNull` |
| `shouldNotScheduleIfLoginInformationIsNotSet` | Nowhere on the incoming path: the condition is gone (R-6). What a backup does when login fails is tested at the worker (`BackupWorkerWatermarkTest`, `RequiresLoginException`) |
| `shouldNotScheduleIfFirstBackupHasNotBeenRun` | Nowhere on the incoming path: the condition is gone (R-6). `isFirstBackup()` itself is tested in `PreferencesTest` |

No behaviour that still exists lost its test.

## 7. The Check Tool and Injection J-1

- **The tool's blob equals the plan's.** On a scratch copy of the tree, `text fixed` gave 0 mismatches and `inject` found all ten slips. `mergedinject` found its four, and `merged fixed` fails on the old manifest with three `BAD` lines.
- **Blind spots:** R-3. The `text` mode searches only `app/src` and four files; my repository-wide search covers the rest.
- **J-1 is supported.** The raw excerpt shows `MissingClass`, severity `Error`, naming the receiver. The manifest is back to blob `c1f18f62…`.
- **Can the baseline hide it?** Today no: it has no `MissingClass` entry, and J-1 showed the error beside the 51 filtered ones. An entry would hide it if someone regenerated the baseline while the fault was present (R-4).

## 8. Evidence: Claims Checked

| Claim | Result |
|-------|--------|
| Merged manifests differ by exactly the receiver's nine lines | Confirmed with `git diff --no-index`, debug and release |
| Five receivers; `RECEIVE_SMS` once | Confirmed by running the tool on both committed manifests; the source manifest agrees |
| 909 tests, 2 skipped | `@Test` count in the tree is 909; the evidence reads 913 to 909, 0 failures, 2 skipped both times. No test run by me |
| `receiver` 40/58 to 19/32 | The class figures add up (10/11 + 8/10 + 1/11 = 19/32). The evidence of U-072 and U-076 also reads 40/58, as ruling 170 says |
| Class absent from the dex files | The evidence says so for both APKs, with `BootReceiver` present as a control. The APKs lie in `app/build`, so I did not open them |
| Only the five code files changed | Confirmed by `git status` and `git diff`. Build files, lint files, resources, ProGuard rules, `gradle/`, designs and requirements are unchanged; nothing is staged. The three blobs equal the plan's |

An untracked `sdlc/.skill-context.json` is present; the plan already keeps it out of the commit.

## 9. What the Next Stories Inherit

**Close-out edits (CR-018).** Counted in the working tree, and again in order with each edit applied in memory:

| Edit | File | Old text found | Line |
|------|------|----------------|------|
| X-2a | CNTR-MODERNIZATION-004 | 1 | 312 |
| X-2b | CNTR-MODERNIZATION-004 | 1 | 302 |
| X-2c | CNTR-MODERNIZATION-004 | 1 | 487 |
| X-9 | CNTR-MODERNIZATION-004 | 1 | 50 |
| X-2d | DES-MODERNIZATION-005 | 1 | 534 |
| X-2e | DES-MODERNIZATION-014 | 1 | 57 |
| X-2f | DES-MODERNIZATION-014 | 1 | 1344 |
| X-2g | DES-MODERNIZATION-014 | 1 | 1373 |
| X-2h | DES-MODERNIZATION-014 | 1 | 1428 |
| X-2i | REQ-MODERNIZATION-005 | 1 | 91 |

None is missing or doubled. K-2 is false on this tree, so X-2a can be applied.

**The plan's "For the v5 record" table** is fully covered by X-2b to X-2i. DES-MODERNIZATION-014 `:1299` and `:1837-1843` still describe the receiver as a path; CR-017 left them on purpose as history.

**Moved lines:**

| Quoted in | Quoted | Now |
|-----------|--------|-----|
| U-083, `App.rescheduleJobs()` | `App.java:373-385`, call `:290` | `:371-383`, call `:289` |
| U-083, the toggle | `App.java:358-361` | `:357-359` |
| U-083, injected fields | `App.java:120`, `:141` | `:119`, `:140` |
| U-083, "all ten operations" | `BackupScheduler.java:36` | unchanged |
| U-073, the 2.9.1 comment | `AndroidManifest.xml:242` | `:219` |
| U-073, the two WorkManager elements | `:140-143`, `:246-249` | `:126-129`, `:223-226` |

U-083's plan predicts the blobs of `App.java` and `BackupScheduler.java` after this story, and both match. U-078 and U-081 quote no moved line.

## Checklist

- **Integration:** content trigger, then `BackupTriggerWorker.kt:68`, then `WorkManagerScheduler.kt:142`. `scheduleIncoming()` has that one production caller. No signature changed.
- **Capabilities Inventory:** present. Each RETAINED item is at its cited place; each removal cites a criterion or ruling. It omits the point in R-1.
- **Contract (v5):** INV-4 is met by the content trigger alone; no port operation changed.
- **Runtime Claims:** two declared, and they cover the story's run-time criteria.
  - Lint guard: the probe is adequate. It ran the real task on the real manifest and could have failed.
  - Update, start, restart and incoming SMS: **UNVERIFIED**. The justification is specific (installed older build, device package manager, mail account; device work reserved for the orchestrator).
- **Sibling plugin repository:** no probe wrote to it.
- **Private data:** no e-mail address or profile path in the implementation log or evidence.

## What I Did Not Check

- No Gradle, build, test, lint, device or network. Those results are read from the evidence.
- I did not open the APKs, the lint report or the raw logs outside the repository.
- Platform statements in sections 2 to 4 are from knowledge, not from a source opened in this review.
- I did not repeat the plan's bytecode reading of the stored enabled state.

My scratch scripts ran outside the repository on copies. This report is the only file I wrote in the checkout.

## Phase Completion Report
---
story_id: "U-077"
phase: "review/code-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-077/review-code.md"
story_status: "in-progress"
current_build_phase: "review"
errors: []
notes: "PASS WITH FINDINGS: 0 blockers, 4 Low, 5 Informational; no code change needed before the commit. IC-3 is still open, and CR-018's X-2a to X-2i and X-9 each find their old text once."
---
