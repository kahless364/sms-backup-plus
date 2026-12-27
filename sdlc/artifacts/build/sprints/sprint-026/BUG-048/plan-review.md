---
artifact_type: plan-review
story_id: "BUG-048"
gate_id: "plan-review"
checkpoint: "plan-gate"
verdict: "PASS"
agent: "Solution Architect (separate reviewer instance)"
timestamp: "2026-12-27T15:05:00Z"
iteration: 2
reviewed_artifact: "sdlc/artifacts/build/sprints/sprint-026/BUG-048/plan.md (blob c59398e3d9ce2c3daa4b39ec9e3b0270ac88a980, iteration 2, working tree), with evidence/tools/bug048.py (db51db63) and faults.md beside it"
base_commit: "23431bf9"
blockers: 0
shoulds: 0
coulds: 0
observations: 6
---

# Plan Review: BUG-048 (pass 2, plan corrected after ruling 258)

## Verdict: PASS

Nothing is open. All four findings of pass 1 are cured, the new texts are right as far as reading shows, and the figures of the plan agree with the tool and with each other.

**A correction to pass 1.** I wrote there that AC-3 was met and tested. That was wrong. The first plan published `BackupState()`, which the status row does not draw (`StatusPreference.java:236`; type `UNKNOWN`, `BackupState.java:17`; `BackupType.java:38`), so the error would have stayed on the screen, and its test looked only at the published state. The depth check found it (M-1), I did not.

## How it was checked

**Pass 2, read:** the plan's changed parts; all of `faults.md`; ruling 258; at HEAD `StatusPreference`, `StatusPreferenceFlowHelper`, `BackupState`, `BackupType`, `MainActivity.onBackupStateChanged` and `onRestoreStateChanged`, `SmsDefaultRoleHelper.checkDefaultSmsApp`; a search for every reader of the repository's state.

**Pass 2, run, read-only** (the tool's `list`, and its own parser on texts held in memory, writing nothing):

| Check | Result |
|---|---|
| `app`, `k9mail-vendored` and the build files, `6d001c1d` against HEAD | Equal |
| Blocks | 41, as I0 expects: 10 edits and files, F-0, 30 faults |
| E-1 to E-6, N-1 to N-4 | Each old text occurs exactly once; afterwards each new text exactly once, so `check` will say `ok` ten times; ten files |
| F-0 to F-28, each put in and taken out | Each fits; the texts afterwards are the same as before |
| Table of section 5 against `faults.md` | 30 rows; every number and every named test agrees |
| Tests | 12 and 17, so 1254; F-0 names 8 and 11; each of the 29 fails under at least one of the 30 faults |
| Contract blobs in the front matter and in I0 | `2dba3e03`, `3f63ca50`, `a89a49cf`: as at HEAD |

**Pass 1** read the whole plan, the tool, the bug record and the code around it. What did not change was not looked at again. No Gradle, no compiler and no test was run in either pass.

## 1. The findings of pass 1

| Finding | State | Seen where |
|---|---|---|
| **S-1.** AC-4 (b) tested for the password only | **Cured** | The test has a round for each of the three names. In each, the store holds that one and lacks the other two, which is more than I asked for. F-6 (password) and F-23 (refresh token) show it; see O-1 for the third |
| **C-1.** No test would notice a wrong executor in `App` | **Cured** | `appOnCreate_runsTheStart` demands that `scheduleRegular` has not been called before `idle()`; F-25 |
| **C-2.** More comments become untrue | **Cured** | E-6 (`MainViewModel.kt:127`), E-1 and E-2 (the first sentence on `isEncryptionDegraded()`), and two I had left out: E-2 (`SecretStore.java:65`), E-4 (`CredentialMigrationGate.java:119`). `MainViewModel.kt:93` goes to BUG-042 with SC-2 |
| **C-3.** Two wrong figures | **Cured** | "seven in `WorkManagerScheduler.kt`"; `FlowCollectHelper.kt:29` |

## 2. What is new

**The idle state of type `MANUAL` (N-1): right.**

- `INITIAL` with `MANUAL` passes the row's filter, and `stateChanged` calls `idle()`. The buttons go back to their default.
- **I searched all readers and found those the plan names, no others.** `MainActivity.onBackupStateChanged` does ask for `MANUAL`, but only acts if the state also carries a missing permission; this one carries no exception. The checks for a running backup or restore see a state that is not running.
- An error shown by a refused *restore* is a `RestoreState`. It is replaced by a `BackupState`, which the row draws just the same; the test covers this case.
- `BackupState()` as the first state of a process stays, as CNTR-MODERNIZATION-006, Rule 2 wants.

**The test on the real status row: right.** It inflates the real layout, binds the real `StatusPreference` to the App's repository and reads the label, for all three ways in which the error gets there. The way of building the row is that of `FinishedRunScreenTest`, `RefusedBackupScreenTest` and `WaitingBackupScreenTest`. F-22 puts M-1 back and fails exactly here.

**E-6:** one comment line in `MainViewModel.kt`, no code.

**The further faults.** There are **seven**, F-22 to F-28, not six; the plan's figures (30 faults, 32 runs) count seven. By reading, each fails the test named for it and no other:

| Fault | Why it fails there |
|---|---|
| F-22 | The row keeps the encryption error |
| F-23 | The round for the refresh token |
| F-24 | The mark is written before the store; the test now compares the order of the three writes |
| F-25 | The step runs before the main thread is free |
| F-26 | `migrate()` runs on the main thread |
| F-27 | Second half of `autoBackupOff_nothingIsRegistered`: switched off between migration and step |
| F-28 | The gate's log line is there before the migration runs |

The larger expected sets of F-2b, F-9, F-10 and F-18 follow from the stronger assertions and are right.

**Steps and decision table:** 1 + 1 + 30 = 32 runs. "41 lines", "ten times `ok`", "ten blocks", "six changed and four new files", "ten files" are all right. The order is unchanged and still sound: one full gate before the faults, and I3 proves that it holds for the end state. The new search in I3 for `emitState(` checks the condition that CR-029's script needs. The check of the contract's blob in I0 is useful and will pass.

**R7: true, and rightly accepted.** The text about a missing permission comes by an event that is not repeated. After a rotation the row draws the saved picture first and then the current state, which is now one it draws. The same happens today after a finished manual backup.

## 3. Criteria

| Criterion | Would its test fail without the edit? |
|---|---|
| AC-1 | Yes: both early returns, the same and a new object, four calls to the scheduler (F-1, F-21) |
| AC-2 | (a), (b) yes (F-3, F-21); (c), (d), (e) are guards, held by F-4, F-12, F-14, F-15, F-20, F-27 |
| AC-3 | **Yes, now on the real row** (F-21, F-22); the halves "not replaced" by F-16 and F-8 |
| AC-4 | (a) guard, F-17 and F-24; (b) **yes, for all three names** (F-6, F-23) |
| AC-5 | Guard, F-2a |
| AC-6, AC-7 | Yes (F-19, F-5) |
| AC-8, AC-9, AC-10 | Yes (F-7a, F-7b; F-9; the two log lines as whole texts) |
| IC-1 to IC-4 | CR-028 and CR-029; F-13 and a search; F-18; F-12 |

Nothing is bent, narrowed or missing. The differences from the bug record are right, and the fifth is now complete.

**From pass 1, unchanged:** `EncryptedPrefsSecretStore` does in every case A to G of the record's table what the column "Wanted" says. `App.onCreate` makes the new class after Hilt has injected and signals the gate in the outer `finally`, whatever is thrown. A healthy start, a first migration and a lasting failure behave as before. Coverage should rise in both packages; lint warnings are errors, and `ApplySharedPref` is switched off.

## 4. Scope concerns

Ruled in ruling 258 (5): SC-1 and SC-2 to BUG-042, SC-3 to BUG-038. That is what I proposed, and the plan states it so.

## 5. Observations

- **O-1.** The line for `oauth2_token` in the migration has a test but no fault of its own. The test's round for that name is the same as for the other two; no further fault is needed.
- **O-2.** `appOnCreate_runsTheStart` recognises the open gate by the log text "migration gate signalled". If that text is ever changed, this one assertion passes without checking anything. F-28 shows that it works today.
- **O-3.** The step's log line "automatic backups registered again as the settings say" is also written when auto backup is off. When reading a device log, do not take it as proof of a registration.
- **O-4.** The line "removed n readable credential entries" is written without looking at the answer of the commit; the next start would try again. Same choice as SC-2 of the bug record.
- **O-5.** The plan, the tool and `faults.md` are not committed yet. I0 expects them in the last commit.
- **O-6.** O-4 of pass 1 is settled: by section 9 of the plan the planner ran all tests and all 30 faults again outside Gradle.

## Not checked

Whether the texts compile or the tests behave as named; the threads and orders (depth check); the contract sentences and the scripts of CR-028 and CR-029 (contract gate); facts 8 and 10, which rest on compiled library code; Hilt's generated code; the real key store; anything on a device.
