---
artifact_type: qa-results
story_id: "BUG-045"
verdict: "PASS"
agent: "QA Analyst"
timestamp: "2026-12-24T20:22:00Z"
ac_total: 8      # AC-1 to AC-7, IC-1
ac_passed: 7     # AC-6 (device) is "not run" with its reason, as the criterion allows; not counted as passed
ac_failed: 0
tests_run: 1058
tests_passed: 1056   # 2 skipped, as at the start
---

# QA Validation: BUG-045

## Verdict: PASS

Seven of the eight criteria are met on the working tree over `a569a1e4`. **AC-6 (device) is not run**, with a reason, as the criterion allows: nobody has seen the corrected text on a device. My own gate run is green. No statement in the log about a criterion says more than its evidence. Four corrections to texts are asked; none touches a criterion.

**State validated:** `MainViewModel.kt` `b70e0d004e177af6b3167c934e5537b9e0150324`, `FinishedRunScreenTest.kt` `058d5e90d46e5d6e30f244afd651e673aeead9fd`, both the same before and after my gate; `plan.md` `4e615011f9988e021aafc0c3836682d823331960`. `review-code.md` was read at the end in its **second pass** (PASS, blob `c808f0ee`).

Short names: `VM` = `activity/MainViewModel.kt`, `Row` = `activity/StatusPreference.java`, `BW` = `service/BackupWorker.kt`, `RW` = `service/RestoreWorker.kt`, all under `app/src/main/java/com/zegoggles/smssync/`. `Test` = `app/src/test/java/com/zegoggles/smssync/activity/FinishedRunScreenTest.kt`. "Read" means that no test shows it.

## Acceptance Criteria Results

Every test named passed in my own run. Each compares one text: state, two counts, headline, details line. Expected texts come from the resources, except the headline "Done", which is a literal and equals `status_done`.

| Criterion | Status | Evidence: test and what it asserts | Evidence file |
|---|---|---|---|
| **AC-1** | PASS | N = 1: `backupOfOneSms_saysOneItem` (`Test:95`), real worker, singular form. N = 2: `backupOfTwoSms_showsOneOfTwo_thenTwoItems` (`Test:113`), real worker. N = 3 of 5: `backupResultWithTwoDifferentCounts_showsTheItemsBackedUp` (`Test:102`), stand-in worker. No limit is set, so N differs from it (default -1). Code: `VM:247-251`, text in `Row:349-350` | `I1-red.txt`: all three failed on the old code with "0 of 0 … no items"; `M-1.txt`, `M-1-a2.txt`, `M-2.txt`, `M-3.txt` |
| **AC-2** | PASS | `backupOfNothing_saysNoItems` (`Test:132`), real worker, "0 of 0", no-items text (`Row:351-352`). A guard: never seen failing, and the log says so | `I1-red.txt`, `I2-suite.txt` |
| **AC-3** | PASS | `backupThatStopsAtTheLimit_saysSo` (`Test:138`), real worker, limit 2, three SMS: "2 of 2", the limit text for 2 (`Row:347-348`) | `I1-red.txt`: failed on the old code; `M-1.txt`, `M-2.txt` |
| **AC-4** | PASS | `backupResultWithoutData_saysNoItems` (`Test:147`): `Result.success()` gives "0 of 0" and the no-items text; an exception would leave the state unfinished and fail the test. My list of `BW`'s successes without data: `BW:134` and `BW:188`, both only for `INCOMING` and `REGULAR` (`BW:168-173`). The other four carry both counts: `BW:268`, `:314`, `:427-431`, `:532` | `M-4.txt` |
| **AC-5** | PASS | Diff: only the two succeeded branches and two comments change; the failed, cancelled and running branches are untouched (`VM:252-268`, `:298-311`). Tests: `failedBackup_isStillAnError` (`Test:153`); running, "1 of 2", first half of `Test:113`; cancelled, state and headline only, `WaitingBackupScreenTest.kt:155-156`. No existing test is changed (`git status`); `git diff -- app/build.gradle` is empty, so no floor moved; whole suite green | `M-8.txt`, `I5-gate-totals.txt`, my gate |
| **AC-6** (device) | **not run** | Reason: the virtual device has 331 MB free (5 %), too little for an install. The file says in plain words that nobody has seen the text on a device. It claims nothing it does not show, except one loose comparison (correction 2) | `device-check.txt` |
| **AC-7** | PASS | The plan's section 2 lists the places. My own search over `app/src/main` found no further one in production. Rows checked: see "AC-7 in detail" | `I1-red.txt`, `M-5.txt`, `M-6.txt`, `M-7.txt` |
| **IC-1** | PASS | `VM:249-250` reads `BackupWorker.PROGRESS_KEY_BACKED_UP` and `PROGRESS_KEY_ITEMS_TO_SYNC`, the constants written at `BW:428-429` (declared `BW:615`, `:617`). `BW` and `RW` have no diff | `M-3.txt` (keys swapped: detected) |

### AC-7 in detail

**The restore's mapping, field by field** (`VM:293-297`, constructor in `RestoreState.java`):

| Field of `RestoreState` | Now | Written at | Right? |
|---|---|---|---|
| `currentRestoredCount` | `PROGRESS_KEY_CURRENT_ITEM` | `RW:337` | Yes (read; no finished text shows it) |
| `itemsToRestore` | `PROGRESS_KEY_ITEMS_TO_RESTORE` | `RW:338` | Yes; asserted ("of 3") |
| `actualRestoredCount` | `PROGRESS_KEY_RESTORED_COUNT` | `RW:339`, from `RW`'s inserted ids | Yes; asserted ("2"), `restoreOfTwoSms_saysTwoItems` (`Test:164`) |
| `duplicateCount` | literal 0 | not returned | **Not right, kept by ruling 188** |

With both restore types off the result has no counts (`RW:165`); `restoreResultWithoutCounts_saysZeroItems` (`Test:173`) shows 0.

**Other rows checked against the code:**
- `MainActivity.java:311-314` uses only `isFinished()`, no count: right.
- Notifications: the only two (`BW:591-596`, `RW:697-702`) show a fixed text without a count: right.
- Observed types: `startBackup` is called with `MANUAL` or `SKIP` only (`MainActivity.java:410`, `:543`, `:557`), and the row drops background types that are not errors (`Row:234`). So an automatic backup shows nothing: right.

## Fail-First

`I1-red.txt`: nine cases, five failed, four passed. Every "but was" text is a finished state with zeros, so each failure is the defect, not a set-up error or a timeout. The raw log shows a comparison failure for all five.

**The argument that this evidence stands after session 2 is right.** Every test passes `waitForTheEnd` once (`Test:192`, `:203`, `:124`) before it reads the final text. The new assertion asks only for `isFinished`, which is true for every state that is not initial or running, `ERROR` included (`State.java:87`). All recorded texts, failed or passed, begin with such a state. A longer limit cannot change a run that ended within the shorter one.

## Injections

| Id | Failing set and texts in the evidence | Result |
|---|---|---|
| M-1, M-2 | the four backup tests, "0 of 0 … no items" | as planned |
| M-3 | two different counts, "5 of 3" | as planned |
| M-4 | no data, "-1 of 0", limit text for -1 | as planned |
| M-5, M-6 | `restoreOfTwoSms_…`, "0 of 0" and "3 of 3" | as planned |
| M-7 | restore without counts, "-2 of 0" | as planned |
| M-8 | failed backup, "ERROR 3 of 0" | as planned |

**Checked in depth: M-3, M-6, M-8.** I wrote each fault from its description, without the developer's tool, into copies outside the repository. The blobs are the ones the tool demands: `4424c58a…`, `f0464839…`, `9b23c2a7…`. M-1 and M-2 also came out as stated (`923212e0…`, `d9ab8d1f…`). By reading, each fault leads to exactly the recorded text. I did not run the faults.

**Applied and restored:** the evidence files of the injections do not hold the blob checks (correction 1). The tool stops before the run when a blob is wrong; the fixed blob is recorded afterwards in `I4-final.txt` and `I5-final.txt` and is there now. M-1 and M-2 give the same output, so the files alone do not tell them apart.

**Is M-1's repeat enough for the changed test file? Yes, by my reading.** It shows that a wrong count still gets past the new assertion to the comparison. The restore tests use the same function and `ERROR` counts as finished, so M-5 to M-8 cannot behave differently. The new assertion itself has never been seen failing; the log says so.

## My Gate

`:app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:jacocoTestReport`, one run: `exit=0`, 1 min 31 s, no refusal by a repository, no lock-file failure.

| Figure | Result | Expected |
|---|---|---|
| Tests, from the JUnit XML (107 files) | **1058, 0 failures, 0 errors, 2 skipped** | the same |
| `@Test` in the working tree | 1058 | 1058 |
| `activity` | 419 of 1023 | 390 to 420 |
| `preferences` | 481 of 574 | 481 or 476 |
| `service` | 1474 of 1645 | 1474 |
| Coverage floors | met | met |

- **Of the 30 timing-dependent lines one was missed:** `VM:312`.
- **Missed lines outside the plan's lists:** none, in `VM` or `Row`. All nine lines of the two finished branches are covered.
- Skipped: `AppTest.shouldGetVersionName` and `AuthPreferencesTest.u012_robolectricSmoke_encryptedPrefsSecretStore_migrateFromPlaintext`.
- The debug APK has the hash the log names (`d4d02fa2…`).

**Times of `FinishedRunScreenTest`, in seconds** (whole test with set-up; the wait alone is not measured):

| Test | Time |
|---|---|
| `backupOfOneSms_saysOneItem` (first in its class) | 11.423 |
| `restoreOfTwoSms_saysTwoItems` | 0.854 |
| `backupThatStopsAtTheLimit_saysSo` | 0.902 |
| `backupOfTwoSms_showsOneOfTwo_thenTwoItems` | 0.890 |
| `backupOfNothing_saysNoItems` | 0.457 |
| `failedBackup_isStillAnError` | 0.294 |
| `backupResultWithoutData_saysNoItems` | 0.273 |
| `backupResultWithTwoDifferentCounts_showsTheItemsBackedUp` | 0.286 |
| `restoreResultWithoutCounts_saysZeroItems` | 0.283 |
| The class | 17.275 |

## Requirement Traceability

The work item lists no requirement, design or contract. The plan names two contracts that touch the ground.

| Document | Scope | Implemented | Gap |
|---|---|---|---|
| BUG-045 and its note (ruling 188) | True counts after a finished backup and restore | Both | Duplicates and cancelled counts, excluded by ruling 188 |
| CNTR-MODERNIZATION-006 (the state types and `WAITING_BACKUP`; read in that part) | Fields of `BackupState` and `RestoreState` | Same types, same constructors | None |
| CNTR-MODERNIZATION-004 v6 (searched for the workers' results, not read in full) | Scheduling, one backup at a time | No diff in the scheduler or the workers | None |

## Integration Path Verification

No new production unit. Both paths are walked by the tests from the view model on; the calls in `MainActivity` are read.

| Changed code | Path | Result |
|---|---|---|
| `mapWorkInfoToBackupState` | `MainActivity.java:421` → `VM:128` `startBackup` → `VM:146` → `VM:205` → `VM:207` `emitState` → `StatusPreferenceFlowHelper` → `Row:239` → `finishedBackup` | PASS |
| `mapWorkInfoToRestoreState` | `VM:164` `startRestore` → `VM:184` → `VM:229` → `VM:231` → `StatusPreferenceFlowHelper` → `Row:209` → `finishedRestore` | PASS |

## Behavioral Contract Verification

| Contract | Expected | Actual | Result |
|---|---|---|---|
| Worker's result and the view model agree on keys and types | Same constants, integers | `BW:428-429` and `VM:249-250`; `RW:337-339` and `VM:294-296` | PASS |
| Missing data gives 0, nothing throws | 0 | Default 0 in all five reads; `Test:147`, `:173` | PASS |
| Failed, cancelled, running | Unchanged | No diff in these branches | PASS |

**Capabilities inventory of the log:** its four RETAINED rows match the code (`VM:247-251`, `:252-283`, `:292-297`, `:298-325`). Nothing is removed.

## Runtime Claims

Both claims in the log have a probe design and output, and both state their limits. The probes are adequate: the first fails without the change and when the counts are read from `progress` (`M-2.txt`). The second (the running display) is a guard, never seen failing, and the log says so. **Unverified on a device:** both, through AC-6.

## What the Tests Do Not Show

I found nothing claimed as shown that is only read. The log's lists are right:

- **Only read:** the restore's failed, cancelled and running branches; the counts of a cancelled backup; periodic work; a second tap (inferred).
- **The number of duplicates is wrong, not only untested.** In `restoreOfTwoSms_…` one message was already on the phone and the text says "(0 dups)". The log says this plainly.
- **A backup's count covers its last attempt only.** Confirmed by reading: `BW:377` starts at 0 in every `backupCursors` call, also in the one after a renewed login (`BW:530`).

The limits stated in the work item's note are not contradicted by a test or by the code.

## Scope

- Under `app` only `VM` (12 insertions, 4 deletions) and the new test. Nothing under `k9mail-vendored`, the build files, `sdlc/artifacts/design` or `sdlc/artifacts/requirements`.
- No e-mail address, host name, user name or user-profile path in the log, the evidence or the tool. No `__pycache__` under `evidence/`.

## The Log Against the Evidence

Totals, the injection table and all figures of session 2 agree with the files. The session 1 times that were not saved are declared as such; I found the Gradle times confirmed in the raw logs. No undisclosed deviation found.

## Edge Cases Tested

- Nothing to back up; success without data; count equal to the limit; one item (singular): pass.
- A failure whose data holds a count still shows "Error" without a count in the state: pass.
- A restore with one message already on the phone counts only the inserted ones: pass.

## Issues Found

### Corrections asked (texts only)

1. **`implementation-log.md`, "Test Results" and "The injections":** say that two more things of session 1 were not saved. The blob checks of each injection and restore are in no evidence file (this also holds for `M-1-a2.txt`). The totals of I2 (107 files, 1058 tests) are not in `I2-suite.txt`; I confirmed them from the result files in the work folder.
2. **`evidence/device-check.txt`:** "at the same figures" is not exact. The earlier refusal was at 329640K free, this reading is 338576K; both are 5 %. Better: "at nearly the same figures".
3. **`plan.md`, L5 (optional):** `RW` has a third success with data, `RW:422-427`, in `executeRestoreWithValues`. Only tests call it and it returns the same keys, so nothing follows from it.
4. **The work item's orchestrator note:** it still gives 389 to 419 and twelve Gradle runs; Amendment A2 has 390 to 420 and fifteen. It should also name that a backup's count covers its last attempt only (code review, S-3).

### Open, for the orchestrator at the close

- AC-6, once the virtual device has room.
- The low bug record of ruling 188, and the record for the refused `APPEND` (security review, SR-1). Until that one is fixed, "Successfully backed up N items" can include a message the server refused.

## Not Verified, and Why

- The text on a device: AC-6.
- The injected runs themselves: I rebuilt five faults and read the evidence, but ran no fault, because one Gradle run was allowed.
- How much of the first test's 11.4 s lies inside the 30 s wait: not measured by anyone.
- WorkManager's inner order (state and output stored together): read by the planner and the depth check in byte code; I rely on the tests' behaviour.
