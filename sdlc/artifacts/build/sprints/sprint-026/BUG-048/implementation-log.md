---
artifact_type: implementation-log
story_id: "BUG-048"
verdict: "PASS"
agent: "Developer"
timestamp: "2026-12-27T09:26:34-06:00"
files_changed: 6
files_created: 4
tests_added: 29
tests_passing: 1252   # gate: 1254 tests, 0 failures, 0 errors, 2 skipped
---

# Implementation Log: BUG-048

## Summary

A start of the app that opens the credential store now takes away the mark "the store could not be opened", removes the old readable entries whose secret the store holds, and registers the automatic backups again. Built as `sdlc/artifacts/build/sprints/sprint-026/BUG-048/plan.md` stands (ruling 260). Every edit, test and fault was applied by `evidence/tools/bug048.py`; no code was typed by hand.

**Verdict: PASS.** I0 to I3 ended as planned. No row of the plan's decision table fired, and no run was repeated. **The cure is shown with a double of the store, not with the real key store and not on a device.**

| Item | Value |
|------|-------|
| Start | `f909de9e`; `@Test` count 1225 |
| Commits | I1 `c76e4d18`, I2 `2934a847`, I3 the commit that holds this log |
| Gradle runs | 32: one red, one full gate with lint, 30 faults |

## Files Modified

| File | Why |
|------|-----|
| `app/src/main/java/com/zegoggles/smssync/preferences/EncryptedPrefsSecretStore.java` | One early return instead of two; with the marker it tidies up; a value in the store wins; the mark is written only on a change |
| `app/src/main/java/com/zegoggles/smssync/App.java` | Calls `CredentialStoreStart` instead of `preferences.migrate()`; the injected `SecretStore`; the field a test waits on |
| `app/src/main/java/com/zegoggles/smssync/preferences/SecretStore.java` | Comments only |
| `app/src/main/java/com/zegoggles/smssync/preferences/AuthPreferences.java` | Comment only |
| `app/src/main/java/com/zegoggles/smssync/preferences/CredentialMigrationGate.java` | Comments only |
| `app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt` | Comment only |

## Files Created

| File | Why |
|------|-----|
| `app/src/main/java/com/zegoggles/smssync/CredentialStoreStart.kt` | Runs the migration and, if the mark has gone, posts the one step to the main thread |
| `app/src/test/java/com/zegoggles/smssync/preferences/CredentialFiles.kt` | The double of the store's files |
| `app/src/test/java/com/zegoggles/smssync/preferences/CredentialMarkAndLeftoversTest.kt` | 12 tests |
| `app/src/test/java/com/zegoggles/smssync/CredentialStoreStartTest.kt` | 17 tests |

**Integration path:** `App.onCreate` makes a `CredentialStoreStart` (`App.java:208`) and calls its `run()` on the migration's thread (`:218`), the only call. No signature was changed, no test, build file or coverage floor that existed before was touched.

## Test Results

| Step | Result | Evidence (`evidence/`) |
|------|--------|------------------------|
| I1, red run (without E-1, with F-0) | `BUILD FAILED in 55s`, `gradle-exit=1`; 12 cases with 8 failed, 17 cases with 11 failed; `RESULT F-0 matches` | `I1-red.txt` |
| I1, gate | `BUILD SUCCESSFUL in 2m 27s`, `gradle-exit=0`; the 29 new tests pass; **suite tests=1254 failures=0 errors=0 skipped=2**; `RESULT GREEN matches` | `I1-gate.txt` |
| Coverage | All 21 packages with a floor are at or above it | `I1-coverage.txt`, `I1-floors.txt` |
| Lint | "No errors or warnings (and 50 errors filtered by baseline lint-baseline.xml)"; a hint that one baseline entry, `ObsoleteLintCustomCheck`, no longer occurs | `I1-lint.txt` |
| I2, 30 faults | 30 of 30 match: exactly the planned tests failed each time, and `app/` was restored after each; 29 s to 55 s each | `mutation-log.md`, `F-1.txt` to `F-28.txt` |
| I3, end checks | `same=0`: nothing under `app/` or the build files differs from the commit of I1, so its gate is the gate of the end state. `@Test` count **1254**; ten files; the three searches as planned | `I3-end.txt` |

## Regression Results

The whole suite passes; the existing tests that AC-9 names are unedited. Coverage of the packages that were changed:

| Package | Lines | Floor | Without test helpers |
|---------|-------|-------|----------------------|
| `com.zegoggles.smssync` | 42 of 49, 85.7 % | 50 % | the same; `CredentialStoreStart.kt` 20 of 20 |
| `com.zegoggles.smssync.preferences` | 589 of 675, 87.3 % | 65 % | 534 of 617 |
| `com.zegoggles.smssync.activity` | 455 of 1036, 43.9 % | 10 % | 448 of 1004 |

The coverage report counts test helpers whose file name does not contain "Test", here `CredentialFiles.kt` (31 of 34). That is the condition ruling 193 accepted and gave to BUG-039; the floors hold without them too.

## Capabilities Inventory

`EncryptedPrefsSecretStore.java`, the only class whose behavior is replaced in part:

| Capability at the start | State |
|---|---|
| Old values are read before the store is opened | RETAINED, `:227-229` before `:239` |
| A failed opening: warning, mark set, old entries stay, retry at the next start | RETAINED, `:247-253`; the mark is written only if it is not set (AC-8) |
| With the marker nothing is migrated | RETAINED, `:257-261`; it now also tidies up (AC-1, AC-6) |
| First early return, on the object's own open store | INTENTIONALLY REMOVED (AC-1: "or the first one is removed") |
| Values and marker in one synchronous commit, old entries only after it | RETAINED, `:268-275` |
| An old value overwrites the store's | INTENTIONALLY REMOVED (AC-4 (b)) |
| The mark goes after a completed migration | RETAINED, `:282` |
| `get`, `put`, `remove`, `contains`, `clear`, `getEncrypted`, `isEncryptionDegraded` | RETAINED, code unchanged |

`App.onCreate`: the migration on its own thread, the gate prepared before and signalled after it also on an exception, the executor shut down: RETAINED (`App.java:210-227`).

## Runtime Claims

**1. Order of the events**

- **Claim:** After a start at which the mark has gone, the regular backup and the trigger are both registered, whether the settings event is handled before, during or after the removal of the mark, or after the step.
- **Class:** concurrency/races
- **Probe design:** The real `App` handles the event with the real scheduler and WorkManager's test form; the step waits in the main looper until the test lets it run, so each of the four orders is forced, not timed. Event, screen check and step share the main thread in the app too, so forced orders on one thread are the real topology. Falsifiable: all four fail without the fix (red run) and under F-21; two of them also under F-3. Not reproduced: the real serial executor of WorkManager (read by the planner, not run).
- **Probe command + raw output:** `run I1-gate GREEN …` and `inj F-21`

```text
com.zegoggles.smssync.CredentialStoreStartTest cases=17 failed=0 as planned
com.zegoggles.smssync.CredentialStoreStartTest cases=17 failed=10 as planned
```

**2. Threads of the start**

- **Claim:** The migration does not run on the main thread, the step does, and the gate for the readers of the credentials opens only after the migration.
- **Class:** concurrency/races
- **Probe design:** `appOnCreate_runsTheStart` runs the real `App.onCreate` with its real executor and notes thread and gate inside the migration. Falsifiable: F-10, F-25, F-26 and F-28 break one of these each.
- **Probe command + raw output:** `inj F-26` (the start on the main thread); `F-10`, `F-25` and `F-28` in the same way

```text
gradle-exit=1
com.zegoggles.smssync.CredentialStoreStartTest cases=17 failed=1 as planned
RESULT F-26 matches
```

**3. What an interrupted migration leaves**

- **Claim:** Old entries left by a migration that was interrupted after the store's commit go at the next start, and only those the store returns a value for.
- **Class:** crash/interrupt resilience
- **Probe design:** The state after such an interruption (marker, encrypted and old entries in one file) is put in place and a start is run; no process is killed. Falsifiable: F-5 and F-19.
- **Probe command + raw output:** `inj F-19`

```text
gradle-exit=1
com.zegoggles.smssync.preferences.CredentialMarkAndLeftoversTest cases=12 failed=3 as planned
RESULT F-19 matches
```

**4. The real key store (UNVERIFIED)**

- **Claim:** After a failed opening of the real key store on a phone, the next start that opens it lifts the block.
- **Class:** crash/interrupt resilience
- **Escape-hatch justification:** The unit tests have no `AndroidKeyStore` provider, so the real store never opens there, and on a device neither a failed opening nor the mark can be brought about without writing into the app's data, which the plan forbids (section 8). The narrower probe that is possible is claim 1 with the double. This claim is not verified.

## Contract Adherence

No deviation from a contract. The tests are in the two new test classes.

| Contract | Requirement | Code | Shown by |
|---|---|---|---|
| CNTR-MODERNIZATION-003 | With the marker: nothing migrated, leftovers the store holds and the mark removed, nothing written if there is neither | `EncryptedPrefsSecretStore.java:257-261`, `:292`, `:309` | `marker_…` tests; F-5, F-7b, F-19, F-21 |
| | Without it: a value in the store wins; old entries after the commit, the mark last | `:268-282` | `noMarker_…`, `migration_…`; F-6, F-9, F-17, F-23, F-24 |
| | The mark is set only by a start that cannot open the store | `:250-251` | `openingFails…`; F-2a, F-2b, F-7a |
| | After it has gone: both registered as the settings say, no settings event; the error leaves the screen | `CredentialStoreStart.kt:36-61` | `CredentialStoreStartTest`; F-3, F-4, F-8, F-12, F-14 to F-16, F-20, F-22, F-27 |
| | Key, file and marker unchanged | `EncryptedPrefsSecretStore.java:68`, `:339`, `:355` | the tests write the names out; F-18 |
| CNTR-MODERNIZATION-004 | Rules 4, 4a, 4b: registration without cancel, no settings event at a start | `CredentialStoreStart.kt:54-59` | `bothStillRegistered_keepTheirIds`, `theStep_…`; F-4, F-12 |
| CNTR-MODERNIZATION-005 | A broadcast is refused while the mark is set | unchanged | `theMarkHasGone_…`, `theStoreNeverOpens_…` |
| CNTR-MODERNIZATION-006 | Rule 2: a process begins with `BackupState()`; the new publisher sends `INITIAL` of type `MANUAL` | `CredentialStoreStart.kt:52` | `theEncryptionErrorOnTheScreen_…`; F-22 |

## Acceptance Criteria

| Criterion | State |
|---|---|
| AC-1, AC-3, AC-6, AC-7 | Met, by tests that failed in the red run |
| AC-2 | Met: (a), (b) by tests red before; (c), (d), (e) by guards seen failing under F-4, F-15, F-20; the "Never" half of (d) red before |
| AC-4 | Met: (a) by a guard seen failing under F-17 and F-24, (b) red before |
| AC-5 | Met, by guards seen failing under F-2a |
| AC-8 | Met: the failed opening red before; the healthy start by a guard seen failing under F-7b |
| AC-9 | Met: order by F-9; the named tests unedited and green; no floor lowered; count 1254 |
| AC-10 | Met: one line each, no value in it. `CredentialStoreStart` writes one more line after the step, also without a value |

## Notes

**Deviations from the plan's text, none in code, tests or faults:**

- The opening block was read from a file in the work folder instead of being pasted into each call, and a loop around `inj` stopped at the first deviation. There was none.
- Three evidence files more than the plan names, so that these figures stand in a file: `I1-lint.txt`, `I1-floors.txt`, `I3-end.txt`. The table of the faults lies in `evidence/mutation-log.md`, as in earlier stories.
- `scan.py` over the files of I1 also reported `App.java` and `AuthPreferences.java`: lines that were there before (the author line; example login addresses in comments). The lines added by this story hold nothing of the kind. The plan's scan covers only the files of this folder.

**Not done:**

- The device check (plan, section 8) and `:app:assembleDebug` before it: `app/build` holds the classes of fault F-28.
- The close of CR-029, the note in CNTR-MODERNIZATION-006, the addendum to BUG-042, Q-1 (plan, section 10).
- Not shown by any test, as the plan says: the real key store and library; a process that ends in between; that the leftovers go with `commit()`.

## Phase Completion Report
---
story_id: "BUG-048"
phase: "implementation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-026/BUG-048/implementation-log.md"
story_status: "in-progress"
current_build_phase: "implementation"
files_changed:
  - "app/src/main/java/com/zegoggles/smssync/App.java"
  - "app/src/main/java/com/zegoggles/smssync/CredentialStoreStart.kt"
  - "app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt"
  - "app/src/main/java/com/zegoggles/smssync/preferences/AuthPreferences.java"
  - "app/src/main/java/com/zegoggles/smssync/preferences/CredentialMigrationGate.java"
  - "app/src/main/java/com/zegoggles/smssync/preferences/EncryptedPrefsSecretStore.java"
  - "app/src/main/java/com/zegoggles/smssync/preferences/SecretStore.java"
  - "app/src/test/java/com/zegoggles/smssync/CredentialStoreStartTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/preferences/CredentialFiles.kt"
  - "app/src/test/java/com/zegoggles/smssync/preferences/CredentialMarkAndLeftoversTest.kt"
tests_run: 1254
tests_passed: 1252
errors: []
notes: "32 Gradle runs, none repeated. Red 19 of 29; gate 1254 tests, 0 failures, 2 skipped; 30 of 30 faults match. The cure is shown with a double, not with the real key store. Before the device check run :app:assembleDebug: app/build holds the classes of F-28."
---
