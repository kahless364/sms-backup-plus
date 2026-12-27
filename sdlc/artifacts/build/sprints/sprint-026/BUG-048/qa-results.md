---
artifact_type: qa-results
story_id: "BUG-048"
verdict: "PASS"
agent: "QA Analyst"
timestamp: "2026-12-27T15:50:00Z"
ac_total: 14      # AC-1 to AC-10, IC-1 to IC-4
ac_passed: 14     # AC-1 to AC-8 and AC-10 through a double of the store's opening; see "How I counted"
ac_failed: 0
tests_run: 182    # QA's own run: the two new classes and eleven existing ones, executed, not up to date
tests_passed: 181   # 0 failures, 0 errors, 1 skipped (it needs the phone's key store)
---

# QA Validation: BUG-048

## Verdict: PASS

All fourteen criteria are met. My run of 13 test classes: 182 tests, 0 failures, 1 skipped. A fault of my own was caught by exactly the two tests I expected. The figures of the log agree with the evidence. No finding asks for a change before the close.

**The cure rests on a substitute.** In every test that shows it, the opening of the store is a double. No failed opening of the phone's real key store has been seen or made, by anybody. What the device showed is that a healthy app is unharmed.

### How I counted

A criterion counts as met if a test I read asserts it, or if I checked it myself in the files. "Substitute" means that the store's opening, and with it the encryption, is a double (`CredentialFiles.kt:48-52`); scheduler, WorkManager's test form, `App`, view model and status row are the real classes.

| | Criteria |
|---|---|
| Met without a substitute | AC-9 (all but the order), IC-1, IC-3, IC-4 |
| Met by a substitute | AC-1 to AC-7, AC-8, AC-10, IC-2, the order in AC-9 |
| Of these, also seen in part on the device with the real store | AC-8, first half (no needless write); IC-2 as far as the app starts with the new class |
| Not met | none |

**State validated:** `9099daef`; `git diff c76e4d18 HEAD -- app` is empty, so the gate of I1 is the gate of this state. I changed nothing under `app/` that is still there, and committed nothing.

Short names: "store" is `app/src/main/java/com/zegoggles/smssync/preferences/EncryptedPrefsSecretStore.java`, "start" `app/src/main/java/com/zegoggles/smssync/CredentialStoreStart.kt`, "App" `app/src/main/java/com/zegoggles/smssync/App.java`; "MarkTest" `app/src/test/java/com/zegoggles/smssync/preferences/CredentialMarkAndLeftoversTest.kt`, "StartTest" `app/src/test/java/com/zegoggles/smssync/CredentialStoreStartTest.kt`. *Mark*, *marker*, *old entries* as in the bug record.

## My Runs

Extract: `evidence/QA-runs.txt`.

**Run 1, the change as it is.** `./gradlew --console=plain :app:testDebugUnitTest --rerun --tests …`: `BUILD SUCCESSFUL in 44s`, exit 0; the test task was executed, and all 13 result files are of this run.

| Classes | Tests | Failed | Skipped |
|---|---|---|---|
| The two new ones | 12 and 17 | 0 | 0 |
| Named by AC-9: `EncryptedPrefsSecretStoreDegradedTest` 4, `EncryptionDegradedGateTest` 13, `AuthPreferencesTest` 46, `CredentialMigrationGateTest` 7 | 70 | 0 | 1 |
| Scheduler: `WorkManagerSchedulerTest` 25, `WorkManagerSchedulerRegularBootTest` 32, `RegularRegistrationTest` 9 | 66 | 0 | 0 |
| Added by me for the regression: `AppSettingsEventTest` 4, `MainViewModelTest` 10, `BootReceiverTest` 1, `BackupBroadcastReceiverTest` 2 | 17 | 0 | 0 |
| **Together** | **182** | **0** | **1** |

The skipped one is `u012_robolectricSmoke_encryptedPrefsSecretStore_migrateFromPlaintext`: the only test that would open the real store.

**Run 2, one fault of my own.** If a value cannot be read from the store, `get()` returns the readable old entry instead of nothing (store, `:150`). It is in neither the 30 faults nor the depth check's X1 to X12. I chose it because it breaks what the record forbids outright: using a readable credential. I expected two tests to fail; `BUILD FAILED in 37s`, 29 tests, 2 failures:

- `openingFailsAtThreeStarts_oldEntries_markStays_fileUnchanged`: "start 1: password, expected: null, but was: old password".
- `marker_oldEntriesTheStoreLacksOrCannotDecrypt_stay_andTheMarkGoes`: the old refresh token was gone. So this fault would also have deleted the only copy of a secret.

It adds something: under the listed faults the assertion "password is null" was never the one that failed. The fault is out again: the file has the SHA-256 it had before, and `git diff --quiet HEAD -- app` is true.

**After this run `app/build` holds the classes of my fault.** The APK there is untouched (its SHA-256 is still the device record's). Run `:app:assembleDebug` before anything is installed from there.

## Acceptance Criteria Results

| AC | Status | Evidence |
|----|--------|----------|
| AC-1, the mark goes | **PASS, substitute** | Code: the first early return is gone; store `:257-261`, `:309-315`. MarkTest `:34-42` (same and new object), `:46-54` (the case of the former first return); StartTest `:87-92`: manual, incoming, broadcast and restore are first refused, then enqueued, by the real scheduler. Fails under F-1, F-21 |
| AC-2, automatic backups come back | **PASS, substitute** | Start `:36-61`. (a) StartTest `:113-117`. (b) four forced orders: event before `:120-126`, during `:130-142`, between mark and step `:145-151`, after the step `:154-159`; the real `App` handles the event, and the helper checks that it did (`:352`). (c) ids equal `:165-170`; two calls and no cancel `:214-232`. (d) `:174-186`, `:189-198`. (e) `:202-210`. Fails under F-3, F-4, F-14, F-15, F-20, F-27. At "Never" the scheduler itself removes a leftover regular backup (Rule 4a; the note under ruling 256) |
| AC-3, the screen | **PASS, substitute** | Start `:49-53`. StartTest `:251-270`: the text of the real status row changes from the error to "Idle", after the check at launch, a refused backup and a refused restore. Other states stay: `:274-284`. Mark stays, error stays: `:288-294`. Fails under F-8, F-16, F-22 |
| AC-4, failed before the migration | **PASS, substitute** | Store `:267-282`. (a) MarkTest `:58-66`, with the order store, old entries, mark. (b) `:69-79`, one round for each of the three names. Fails under F-6, F-9, F-17, F-23, F-24 |
| AC-5, lasting failure | **PASS, substitute** | Store `:238-254`. MarkTest `:83-106`: at each of three starts the mark is set, the password is null, `put` throws, the file is equal entry by entry; with and without old entries. Refusals: StartTest `:96-104`. Fails under F-2a and my fault. **No fault made the assertions on `put` and on the unchanged file the failing ones;** they are asserted, not proven able to fail. How the real library treats its file in a failed opening is read only |
| AC-6, old entries removed | **PASS, substitute** | Store `:292-306`. MarkTest `:109-116`: two values differ and one is equal; the store's stay. Old and encrypted entries stand in one file under different names (`CredentialFiles.kt:28-30`). Fails under F-19 |
| AC-7, nothing is lost | **PASS, substitute** | Store `:296`. MarkTest `:119-130`: one held, one lacking, one that cannot be decrypted; only the first goes, the mark goes, nothing is thrown. Fails under F-5 and my fault |
| AC-8, no needless write | **PASS; substitute, and in its first half also the real store** | Store `:250`, `:301`, `:310`. MarkTest `:134-139`, `:142-145`, `:149-154`. Fails under F-7a, F-7b. **Device, real key store:** both files keep their modification times over the update and two cold starts (`evidence/device-emulator.txt`) |
| AC-9, order and existing tests | **PASS** (the order by a substitute) | MarkTest `:149-154`: the double notes a write when it has returned, and marks one that is not waited for (`CredentialFiles.kt:78-82`). Since `19531d7c` three test files were added and none edited (`git diff --name-status`); `app/build.gradle` is unchanged; `@Test` 1225 and 1254, counted by me. Gate: `evidence/I1-gate.txt`; named classes: my run |
| AC-10, log | **PASS, substitute** | Store `:303-304`, `:312`; MarkTest `:157-167` compares both texts whole, over two starts. The third new line (start, `:60`) holds no value either; its wording is L-1 below |
| IC-1, contract first | **PASS** | CR-028 and CR-029 are `implemented`; committed at 07:19 and 08:35, the code at 09:05. The contract's blob is the one the plan names |
| IC-2, the entry point | **PASS, substitute** | App `:208`, `:218`, the only call. StartTest `:303-324` runs the real `App.onCreate`: other thread, gate closed during the migration, step only when the main thread is free. Fails under F-13, F-25, F-26, F-28. On the device the app started three times without a crash; the class takes no null, so Hilt did fill the new field |
| IC-3, names unchanged | **PASS** | Store `:47`, `:50`, `:68`, `:338`, `:353`: equal to `19531d7c`, compared by me. The tests write the names out (`CredentialFiles.kt:41-43`); F-18 |
| IC-4, no settings event | **PASS** | No such call in the start class (searched); StartTest `:221-231`; F-12 |

### The record's faults F-1 to F-8

All eight are caught, each also by a test of the criterion the record names, **with one difference in half of F-2:** the mark taken away *before* the opening (F-2b) is caught by tests of AC-4, AC-8 and AC-10 and not by AC-5's. That is right: a failed opening sets the mark again, so AC-5 still holds at the end. The other half (F-2a) is caught by AC-5.

## Requirement Scope Coverage (Requirement Traceability)

| Referenced document | Scope | Implemented | Gap |
|---|---|---|---|
| REQ-MODERNIZATION-004 | 1 encryption; 2 migration with rollback safety; 3 no readable value left; 4 left out of the backup; 5 signatures; 6 a test of the migration | 2 and 3 better than before: the store's value wins, leftovers go at the next start. 1, 4, 5 not touched. 6: also `EncryptedPrefsSecretStoreDegradedTest` | 3 with its dated exception (ruling 256). Older gaps in 1 and 4: security review S-1, S-4 |
| DES-MODERNIZATION-004 | The order of the migration, with CR-028's two notes | Store `:220-284` | None |
| CNTR-MODERNIZATION-003, as CR-029 left it | Migration clauses 1 to 4; the mark: set, gone, refuses, does not, after it has gone | Every clause has its code and a test, but "within a process it stays" (by reading: only `migrateFromPlaintext()` writes the mark) and the known limit | None. The note "code not yet at this text" waits for the close |
| CNTR-MODERNIZATION-004, Rules 4, 4a, 4b | Registration without a cancel; "Never"; no event at a start | Start `:54-59` calls the scheduler's own operations | None; no file of the scheduler changed |

CR-029's conditions for its close are met: the code is committed; AC-1 to AC-9 are met; the class is `CredentialStoreStart` and publishes `INITIAL` of type `MANUAL`; only it and `MainViewModel` call `emitState`.

## Capabilities Inventory Verification

| Capability | Status in the log | In the code | Result |
|---|---|---|---|
| Old values read before the opening | RETAINED | store `:227-229` before `:239` | PASS |
| Failed opening: warning, mark, old entries stay, retry | RETAINED | `:247-253` | PASS |
| With the marker nothing is migrated | RETAINED | `:257-261` | PASS |
| One synchronous commit, old entries after it, mark last | RETAINED | `:267-282` | PASS |
| `get`, `put`, `remove`, `contains`, `clear`, `getEncrypted`, `isEncryptionDegraded` | RETAINED | not in the diff but for comments | PASS |
| Migration off the main thread; gate signalled and executor shut down also on an exception | RETAINED | App `:210-227` | PASS |
| First early return | INTENTIONALLY REMOVED | - | Valid: AC-1 |
| An old value overwrites the store's | INTENTIONALLY REMOVED | - | Valid: AC-4 (b) |

## Integration Path Verification

| Component | Path, walked by me | Result |
|---|---|---|
| Start class | `App.onCreate` → executor → `credentialStoreStart.run()` (App `:218`) → `Preferences.migrate()` (`Preferences.java:293`) → `AuthPreferences.migrate()` (`:365`) → `migrateFromPlaintext()` (store `:219`) | PASS |
| The step | start `:41-42` → main executor → `storeOpensAgain()` → `scheduleRegular()`, `scheduleContentTrigger()` | PASS |
| The state | `emitState` → repository → status row, `backupStateChanged` → `idle()` (`StatusPreference.java:236`, `:392-397`); `MainActivity.java:317` does nothing with it | PASS |
| After an update | `PackageReplacedReceiver` → settings event → `rescheduleJobs()` (App `:381-399`), beside the migration | PASS |

**The trap of the record is real.** The device's log shows event and migration overlapping: cancelled at .250, gate signalled at .301, registered again at .316 of the same second. With a mark, that is the order AC-2 (b) is about.

## Behavioral Contract Verification

| Contract | Expected | Found | Result |
|---|---|---|---|
| `migrateFromPlaintext()` | Can run at every start; no exception from a failed opening | MarkTest, all; start `:38-44` | PASS |
| `get` | null for a missing or unreadable value, never a readable one | store `:142-152`; my fault | PASS |
| `isEncryptionDegraded()` | True only if the last start could not open the store | Written at store `:251` and `:311` only | PASS |
| Refusals of story U-054 | Unchanged | Scheduler not in the diff; view model: one comment | PASS |
| `CredentialMigrationGate` | Opens after the migration, always | App `:219-222`; F-28 | PASS |

## Regression Results

- **Scheduler:** no line changed; 66 scheduler tests pass. The step adds registrations only when a mark has just gone. On the device both entries kept their ids over two cold starts.
- **The screen's encryption error:** it still comes at launch, at a refused backup and at a refused restore (`EncryptionDegradedGateTest`, 13 passed), and stays as long as the mark.
- **First migration:** store first, then the old entries, no write to the mark if there is none (MarkTest `:149-154`). The four older tests pass unedited.
- **Lasting failure:** as before, with one write fewer per start. The way out is still missing (BUG-042, item 2).
- **Whole suite:** `evidence/I1-gate.txt`, 1254 tests, 0 failures, 2 skipped, on identical sources; not repeated.
- **Device:** update, cold starts, one incoming backup that the server accepted (`backedUp=1`); no crash.

## The Log Against the Evidence

| Figure | Evidence | Result |
|---|---|---|
| Red run 55 s, 8 of 12 and 11 of 17 failed; gate 2m 27s, 1254 / 0 / 0 / 2 | `I1-red.txt`, `I1-gate.txt` | right |
| 30 of 30 faults, 29 s to 55 s | the 30 files, compared by script with `mutation-log.md`: planned, listed and counted failures equal in all | right |
| Each of the 29 tests fails under at least one fault | the same script: none left over | right |
| "Two of them also under F-3" | row F-3 | right |
| Coverage 42/49, 589/675 (534/617), 455/1036 (448/1004), 20/20, 31/34; 21 packages with a floor | `I1-coverage.txt`, `I1-floors.txt` | right |
| Lint: 50 filtered, one hint | `I1-lint.txt` | right |
| Counts 1225 and 1254; ten files | counted by me | right |
| The device's APK | SHA-256 equal to the file still there, which was written at 09:02:35, in the time of the gate of I1 and so before any fault | right |

**One gap, small:** `I1-red.txt` holds only the numbers. That the 19 planned tests failed rests on the tool's verdict; the names stand in `evidence/tools/faults.md`, F-0.

## Runtime Claims

Four claims. 1 (orders), 2 (threads) and 3 (after an interruption) have a design and raw output, and each was seen failing. Claim 3 kills no process and says so; which states an ended process can leave is read in the security review, question 4.

**Claim 4 is UNVERIFIED and disclosed:** that after a failed opening of the *real* key store the next good start lifts the block. The reason is specific: no key store in the unit tests, and no permitted way to cause the failure on a device. It names the narrower probe that was made.

## The Reviews' Lows

**I agree: none needs a change now** (ruling 261). None breaks a criterion, and none was made worse by this change.

| Finding | My view |
|---|---|
| Code L-1, "registered again" also when nothing was | The only one that is in new code and untrue. Harmless: the scheduler's own lines say what was registered, and no test or check relies on it |
| Code L-2, L-3, L-5, comments | Confirmed at store `:28-31`, `:329-331`, `CredentialMigrationGate.java:32`. No effect |
| Code L-4, an exception of the migration is not logged | As before. If the start ever fails to lift a block, this would hide why; first in line for BUG-042 |
| Security S-1, the library's keys unencrypted | The weightiest. Older, very rare, one start in the app's life. BUG-042, item 2, must take it as a criterion of its own |
| Security S-2, S-3, S-4 | Older; S-3 has become smaller. S-4 gets one more write, once per phone at most |

## Edge Cases Tested

By test: the migration throws after the mark has gone; auto backup switched off between mark and step; one schedule "Never"; a value that cannot be decrypted; two starts in a row. By reading: a mark restored on a new phone goes at its first good start; a mark that is set by a start leaves no step behind, because "before" and "after" are both read (start `:37`, `:41`).

## Issues Found

**Unproven, and disclosed:**

- **U-1.** The cure with the real key store and on a phone (claim 4). The depth check ran the tidying up with the real library, but without the key store.
- **U-2.** The registrations through WorkManager's real executor; its order is read, the tests use the test form.
- **U-3.** A process that ends between mark and step leaves the backups unregistered (known limit, BUG-043).
- **U-4.** That the leftovers go with `commit()`; accepted by ruling 258 (3).

**For the close (none is a failure):**

- **Q-1.** BUG-042 and BUG-038 do not name BUG-048 yet. Until their addenda are written, the points handed over by rulings 258, 260 and 261 are tracked in this item's notes only.
- **Q-2.** `app/build` holds the classes of my fault (see "My Runs").
- **Q-3.** The record's "Review Findings" are empty, and its boxes are not ticked.
- **Q-4.** The advice on the screen is untrue (`strings.xml:85`: "blocked until credentials are re-entered"). Known, to BUG-042; the owner should hear it now.

## What the Product Owner Should Be Told

1. After a *short* failure of the phone's key store the app now repairs itself at its next start, and the automatic backups come back. This is tested with a stand-in, not seen on a phone.
2. If "Encryption error" is on the screen: **end the app completely and open it again,** or restart the phone. Entering the password again, as the text advises, does not lift the block.
3. If the error is still there after that, the failure is lasting. For that there is no way out in the app yet but clearing its data, which costs the settings and a second upload of all messages (BUG-042).
4. Still open for a decision: a notification when backups are blocked (Q-1 of the record; recommended together with BUG-042).

## Not Examined

- The full gate, lint and coverage: not repeated. No device, no key store.
- WorkManager's, Tink's and Android's code: taken from the plan and the two reviews.
- The plan was read in its sections 1, 2 and 5 to 12, not its texts in 3 and 4; the code review compared those with the diff. Of the depth check I read the fault table and the findings of the second round, of the contract verification and the plan review nothing beyond what the rulings quote.
- Known vulnerabilities of the libraries.

## Phase Completion Report
---
story_id: "BUG-048"
phase: "validation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-026/BUG-048/qa-results.md"
story_status: "in-progress"
current_build_phase: "validation"
ac_passed: 14
ac_total: 14
tests_run: 182
tests_passed: 181
errors: []
notes: "PASS. AC-1 to AC-10 and IC-1 to IC-4 met; the cure only with a double of the store's opening (claim 4, the real key store, is UNVERIFIED and disclosed). AC-8's first half was also seen on the device with the real store. QA's run: 13 classes, 182 tests, 0 failures, 1 skipped. QA's own fault (get() falls back to the readable entry) failed exactly the two expected tests and is out again. All figures of the log agree with the evidence. Agreed that none of the nine Lows needs a change now. For the close: addenda to BUG-042 and BUG-038 are not written yet; app/build holds the classes of QA's fault, so run :app:assembleDebug before an install; the record's Review Findings are empty."
---
