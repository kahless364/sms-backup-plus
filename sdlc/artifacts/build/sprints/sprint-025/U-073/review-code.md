---
artifact_type: review-code
story_id: "U-073"
verdict: "PASS"
agent: "Code Reviewer"
timestamp: "2026-12-27T04:00:00Z"
blockers: 0
warnings: 4
---

# Code Review: U-073

## Verdict: PASS

No Critical, High or Medium finding. Four are Low and four are information. The ten version lines, the vendored module's one line and the comments beside them are what the plan names. The one production edit, the removed `super.onCleared()`, has no effect in either Lifecycle version. I found nothing in the app's own code that breaks on the new libraries.

The most useful finding is L-1: no test shows that the view model's two cancel collectors end, and a comment in the BUG-005 test says that it does. The production code is right and was so before this story.

**Basis.** Commits `504ea552..eb9c3eda`. I ran no Gradle, no test and no emulator. I read the code diff, the app's code that calls the raised libraries, the three test files with their fixtures, the log, and the parts of the plan named at the end. Checked by scripts of my own:

- `gradle/verification-metadata.xml` at each of the eight commits, against the six `*-published.txt` and against the files in the Gradle cache.
- The JaCoCo report, the JUnit XML files and the two APKs that the last run left in `app/build`, against `evidence/W-coverage.txt`, `W-cases.txt` and `W-apk.txt`.
- The library archives in the Gradle cache, against `evidence/W-judged.txt`, `W-foreign.txt` and `L-judged.txt`.
- The class files of preference 1.1.0 and 1.2.1, Lifecycle 2.6.2 and 2.11.1, and WorkManager 2.9.1 and 2.12.0, in parts; the sources of WorkManager 2.12.0 and Lifecycle 2.11.1 for the paths named below.

Short names: "VM" is `app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt`; "VM test" is `app/src/test/java/com/zegoggles/smssync/activity/MainViewModelTest.kt`; "stop test" is `MainActivityFlowCollectionStopTest.kt` beside it; "state test" is `app/src/test/java/com/zegoggles/smssync/service/RecordedWorkStateTest.kt`; "log" is `implementation-log.md` in this folder.

| Aspect | Status |
|--------|--------|
| Contract compliance | Conforms. Limits (10) and (11) of CNTR-MODERNIZATION-004's Rule 9 agree with what I read in WorkManager 2.12.0 |
| Test coverage | 1220 to 1225 tests, 0 failures, 2 skipped as before. One part of `onCleared()` is shown by no test (L-1, older than this story) |
| Code quality | Good. No production logic was added |

## Findings

### Blockers

None. No Critical and no High.

### Warnings

No Medium. The four below are Low.

- **L-1 (Low). Nothing shows that the cancel collectors end with the view model, and the BUG-005 test says it does.** VM test `:180-182`; VM `:365-370`; `app/src/main/java/com/zegoggles/smssync/service/WorkManagerCancelCollector.kt:44`.
  - The comment in the test says that with the `viewModelScope` "backup/restore observers, cancel collectors" are terminated. This is true of the observers only. A collector runs in a `CoroutineScope(SupervisorJob() + Dispatchers.IO)` of its own and ends only through the two `cancel()` calls in `onCleared()`.
  - **Failure it lets through:** if those two calls were lost, no test would fail (from reading: no other test calls or clears the view model). A collector would then outlive its screen. Its next "Stop" would cancel the unique work a second time, and each screen closed during a run would leave one more.
  - **What the fault M-VM shows:** it leaves out `store.clear()`, which is a line of the test. It shows that the assertion can fail, not that the body of `onCleared()` matters.
  - **Not made worse by this story:** the old test asserted the same thing through reflection. The new one reaches the same call by public API and adds an `isSameInstanceAs`.
  - **Cure, checked by reading, not run:** a test with a `SyncStateRepository` whose `events` is a `MutableSharedFlow` (the interface has two properties and few functions) and a scheduler that returns a job. Start a backup, wait until `subscriptionCount` is 1, clear the store, and expect 0. Beside it the comment is to lose the words "cancel collectors". It needs a run and changes a file of AC-23, so it is a follow-up. — Classification: defer-justified — needs a new test and a run; the behaviour is right today.

- **L-2 (Low). In the cancel case the state test lets through an error line that AC-24 allows only at a replacement.** State test `:106`, `:170-176`, `:102`.
  - `assertNoErrorLine()` leaves out the "Calls to setProgressAsync() must complete" exception in both cases. AC-24 has that exception for (ii) only, and the report line of (i) does not print the count.
  - **Failure it lets through:** an app error line at an ordinary cancel would pass unseen. Today it cannot arise: in 2.12.0 `WorkProgressUpdater` throws only when the entry is gone, and a cancelled entry is still there; it then only logs a warning (read).
  - The recorded result of (i) therefore stands, because nothing can have been hidden.
  - **Cure, checked by reading:** let the function take the exemption as a parameter and pass it at `:131` only. — Classification: defer-justified — the proof of the change is a run of the test.

- **L-3 (Low). The state test does not check that its run gave the backup turn back.** State test `:74-79`.
  - The turn is held in a static object of the app. `tearDown` ignores the result of `awaitTermination`, and nothing asks whether the turn is free.
  - **Failure it causes:** if a run hung, the next test in the same process would fail with "the run has not reached the gate" or a wait line, in the wrong place. No flake is recorded: the three tests have passed in every run on file, in 0.6 s together against limits of 10 s and 30 s.
  - **Cure, checked by reading:** assert the result of `awaitTermination` after `gate.open()`, or use the check that `TurnBench` in `BackupTurnFixtures.kt` has. — Classification: defer-justified — changes the end of a timed test; needs a run.

- **L-4 (Low). Two records stop before the last commit.** Log `:653` says "(named after the commit is made)" for increment W; it is `eb9c3eda`. The file list in `evidence/W-final.txt` was taken before that commit and lacks the then untracked state test and the commit itself.
  - **Failure it causes:** a reader who checks AC-21 or AC-22 from the records alone misses the last increment. I made both checks on the commits, and they hold (table below).
  - **Cure:** fill in the row at the close. — Classification: defer-justified — a record that the close completes, not code.

### Observations

- **O-1. Comments that still name WorkManager 2.9.1 alone:** `app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt:359`, `BackupWorkerLoopCancellationTest.kt:38`, `WorkManagerSchedulerRegularBootTest.kt:52` and `:240`. The first still holds for 2.12.0: `launchOperation` in `Operation.kt` fails the operation and logs nothing. The log lists them as a follow-up, and AC-22 forbids the edit here. — Classification: defer-justified — outside what AC-22 lets this story change.
- **O-2. One stop that the plan does not name.** On Android 9 and 10 (API 28 and 29), WorkManager 2.12.0 reports "no network" when any matching network is lost, also while another still serves (`IndividualNetworkCallback.onLost`, read). A running automatic backup can then be stopped at a change from Wi-Fi to mobile data; it starts again later. Nothing is lost by the app's own rules. It does not concern Android 11 and later. — Classification: defer-justified — the library's behaviour on old versions; information for the close.
- **O-3. The preference library now sets a row's title colour and background back when a row is bound again** (`PreferenceViewHolder`, 1.2.1), and it asks for the keyboard in a text dialog by itself, for up to a second (`EditTextPreferenceDialogFragmentCompat`). `StatusPreference` colours only views of its own after the bind, so I expect no conflict. It is looked at on the device below. — Classification: defer-justified — can be settled only on a screen.
- **O-4. The note of open code K-9** in CNTR-MODERNIZATION-004 says "until increment W of story U-073 is committed". W is committed, so the note is out of date until the orchestrator deletes it at the close, as it says itself. — Classification: defer-justified — the contract assigns it to the close.

## What I Checked, by the Brief's Six Points

### 1. Versions and build files

- `app/build.gradle`: ten dependency lines and two comments. `core-role` 1.1.0, `annotation` 1.11.0, `preference` 1.2.1, coroutines 1.11.0 three times, Lifecycle 2.11.1 twice, WorkManager 2.12.0 twice. `k9mail-vendored/build.gradle`: `annotation` 1.11.0. All as the plan's section 1.
- The comment beside WorkManager is true: the AAR's metadata says `minCompileSdk=35` and its manifest says minSdk 24; the module has `compileSdkVersion 37`. The manifest's one changed comment is true as well: 2.12.0 still declares `InitializationProvider`.
- `git diff` is empty for the root build file, `settings.gradle`, `gradle.properties`, the wrapper, the R8 rules, the lint baseline and `.github`. No JaCoCo, SDK or toolchain line changed.
- The verification file: 995, 996, 998, 1012, 1018, 1018, 1048 and 1065 components. At every step the configuration block is the same, nothing is altered or removed, and L0 adds nothing. The 119 added files are the 119 of the six `*-published.txt`, with the same sums. All 119 are in the Gradle cache, and I computed the same SHA-256 for each.

### 2. The removed `super.onCleared()`

- **Without effect: confirmed.** In 2.11.1 `ViewModel.onCleared()` is an empty function marked `@EmptySuper`. In 2.6.2 its byte code is a single `return`. In both, `clear()` closes the view model's scope first and calls `onCleared()` after it, so the order is unchanged too.
- **Do the BUG-005 test and M-VM still show that the observers end?** For the two observers of the work's state, yes: they run in `viewModelScope`, and the test sees it active before and ended after. For the two cancel collectors, no (L-1).

### 3. The three test files

- **VM test:** not weaker than what it replaces. It asserts the same two states and the same object, and it no longer depends on a private name.
- **Stop test:** each step idles the looper, so nothing depends on time. The fault M-L0 sits in production code (STARTED to CREATED), and the test fails at its claim (2) and at no other. It asserts nothing about the block that collects the state; the log says so.
- **State test:** it shows what AC-24 asks, with the same file on 2.9.1 and 2.12.0. The gate in `appendMessages` puts the cancel and the replacement inside the upload. The new run is let through only after it has written that it waits. Its two weak spots are L-2 and L-3. One more, in theory: an error line that the old run writes after the new one has ended would be missed.

### 4. The app's code against the new libraries

- **A cancelled or stopped worker:** `rethrowIfCancelled` and the texts beside it hold in 2.12.0. A worker that cancels itself is still recorded as failed; a stop puts the work back to `ENQUEUED`. `CancellationException` is an `IllegalStateException`, and each such `catch` in `RestoreWorker.kt` (`:265`, `:342`, `:428`) asks `rethrowIfCancelled` first.
- **Foreground:** a refused request still comes back as an exception that `setForegroundOrContinue` handles. The service catches a refusal and a `SecurityException` itself; both versions have the same exception table. New in 2.12.0 is `onTimeout`, and limit (10) describes it as I read it.
- **Threads:** the app sets only a worker factory, so workers and WorkManager's own tasks share `Dispatchers.Default`. Limit (11) says this correctly.
- **Network:** beyond the plan's section 2.6 I found only O-2.
- **Creation of workers:** 2.12.0 keeps the names of worker classes and their constructors. All three workers are in `W-kept-names.txt` under their own names, which their stored work entries need.
- **Database:** version 24, with `fallbackToDestructiveMigration(dropAllTables = true)`, as the rollback record says.
- **Coroutines, Lifecycle, `core-role`, annotation:** nothing found in the calls the app makes. For coroutines I rest mainly on the tests and the six mutations.

### 5. Evidence held against the raw facts

| Record | Held against | Result |
|---|---|---|
| `mutations/W-M-1b.txt`, `W-M-2a.txt`, `W-M-A31.txt`, `M-VM.txt`, `M-L0.txt` | the definitions and expected sets in `evidence/tools/u073.py:79-97`, the tests and the production lines they change | the failed tests are those expected, each at its own claim; the files were restored to the same blob |
| `W-coverage.txt` | `jacocoTestReport.xml` of the last run, 23 packages | no figure differs (`service` 1688 of 1845, `activity` 449 of 1036) |
| `W-cases.txt` | the JUnit XML files; the count command at both ends | 1225 tests, 0 failures, 0 errors, 2 skipped; 1220 and 1225 by the count |
| `W-judged.txt` | the two `sqlite` AARs and the `tracing` 1.2.0 AAR | the two rule files hold only the comment that is quoted; `tracing` has none |
| `W-foreign.txt` | the module file of `core` 1.12.0, the cache, the three class paths | the constraint on `core-ktx` 1.12.0 is there; only metadata was fetched, no code |
| `L-judged.txt` | the AARs of `core` 1.9.0 and 1.13.1 | 32 and 76 resource files, 45 new, 1 gone |
| `W-apk.txt` | the two APKs in `app/build` | the same SHA-256, so `app-debug.apk` there is the build that the evidence describes |
| `W-lint.txt` | the lint report | the same two hints, no new issue |

A search of this folder for the user name, host name, profile path and e-mail addresses found nothing.

### 6. Acceptance criteria that need no device

| Criterion | Met | By |
|---|---|---|
| AC-1 | yes | `I0-*`; I opened only what later comparisons use |
| AC-2, AC-4 | yes | log, "Records Made Once"; one version for each family, seen in the two build files. The vendors' pages were not fetched again |
| AC-3 | yes | own search at all seven commits: no dependency line |
| AC-5, AC-6, AC-7 | yes | build file diffs, `R-`, `A-` and `P-published.txt` checked in full; the other records by the log |
| AC-8 | yes | one version on three lines; six mutations, by `mutations/` and the log |
| AC-9 | yes | stop test, `M-L0.txt` |
| AC-10 | yes, (a) by ruling 240 (1) | the VM test was edited at L0, on 2.6.2, and passes unmodified at L; `L-judged.txt` |
| AC-11, AC-13 | yes | `W-*`; no existing test changed but the VM test |
| AC-12 | yes | `W-compare.txt`: W and W0 are equal in all four manifests; the three invariants are in `W-apk.txt` |
| AC-14 | yes | own check of the verification file, point 1 |
| AC-15 | yes | 1220 + 2 (stop test) + 3 (state test) = 1225, none removed |
| AC-16 | yes | own check against the report; no floor changed |
| AC-17 | yes | `W-compare.txt`, `W-kept-names.txt`; no R8 rule file of the app changed |
| AC-18 | yes | one forced production line, VM; no suppression added |
| AC-19 | yes | `W-lint.txt`; the red lint at L was reported and cured by ruling 247 |
| AC-20 | yes | the log's table; version and setting read in the 2.12.0 sources |
| AC-21 | yes | seven commits in the plan's order, plus CR-027's; the log's last row is L-4 |
| AC-22 | yes | own list of changed files: eight outside `sdlc`, all allowed (VM and the VM test under AC-18 and AC-13) |
| AC-23 | yes | `AC23-tests.txt`, `W-cases.txt`: every class has results, no failure |
| AC-24 | yes | `AC24-cancel-replace.txt`; the state test, with L-2 |
| IC-1, IC-2 | yes | no signature changed; the stop test's 2 tests ran without a failure after L0, L and W |

**For the device step.** The plan's section 9 covers the move of the database and jobs, the content trigger, the foreground and the stop. I want these looked at in addition:

1. **Text dialogs on preference 1.2.1 (step 3):** open the server, login, folder and password entries. The keyboard comes up, the password is masked, the old value is there, and Cancel leaves it as it was. Nobody needs to type a password.
2. **The status row (steps 3 and 4):** after scrolling it out of view and back, and after a rotation during a backup, its colours, icon and text are right (O-3).
3. **Each sub-screen opens once:** one press of Back returns to the main screen.
4. **The notification itself (step 4):** besides `bad=0`, see that it is shown while the manual backup runs. `SystemForegroundService` swallows a refusal and writes only a warning, "Unable to start foreground service".
5. **Optional, for L-1, after case (b) of step 6:** if that case has put a second main screen on top, press Back while its run goes on, start a backup on the screen below and press "Stop". The line `WorkManagerCancelCollector: Cancel received` appears exactly once. Two lines mean that a collector was left behind.

## Review Checklists

### Patterns Verified
- [x] Follows existing code patterns
- [x] Error handling is appropriate (unchanged, and it holds on the new versions)
- [x] Tests cover new functionality (none added; two gaps of the evidence filled)
- [x] No hardcoded values that should be configurable
- [x] No unnecessary complexity

### Integration Verified
- [x] No new production component. `App.getWorkManagerConfiguration()` is still the one way to WorkManager
- [x] Registries and dispatch maps: none involved
- [x] No signature changed; `onCleared()` is called by the library only
- [x] No dead code introduced
- [x] Integration path documented in the log

### Regression Check
- [x] Capabilities Inventory present; this story replaces no code
- [x] RETAINED: the four cancels of `onCleared()` are at VM `:366-369`
- [x] The one removed call has its reason (AC-18, ruling 247 (1))

### Contract Verification
- [x] CNTR-MODERNIZATION-004, Rule 9, limits (10) and (11): held against WorkManager 2.12.0's sources
- [x] CNTR-MODERNIZATION-007, the changed sentences of Rule 7: agree with limit (11)
- [x] CNTR-MODERNIZATION-005: the exported receiver is unchanged in both manifests

### Runtime Claims Verified
- [x] Inventory read: five claims, each with a probe, its design and its output
- [x] Designs adequate for what they claim; each says what it does not cover
- [x] The fifth claim (tests on library internals pass more than once) rests on three runs and says itself that this does not rule out a rare failure
- [x] Completeness: AC-24 and the runtime parts of AC-8 to AC-11 have entries
- [x] No escape hatch used
- [x] No probe wrote outside this repository's working tree, by the log's statement
- [x] **UNVERIFIED, disclosed in the log:** the stop by a blocked network; the six-hour limit; the move of an existing database on a device; a device with two cores; the release build on a device. **Not disclosed there:** the end of the cancel collectors (L-1)

## What I Did Not Examine

- I ran nothing. What I say of behaviour is from reading, or from the evidence I name.
- CR-027 itself, REQ-MODERNIZATION-016 and DES-MODERNIZATION-014. I held the work against the story's criteria, which cite them.
- The plan's sections 5 to 8 and 10 to 12, apart from the tool's definitions of the mutations.
- The full comparison records of I0, R, A, P, C, L0 and L beyond the figures named here, and `P-foreign.txt`.
- The raw Gradle logs, which are outside the repository.
- The sources of coroutines 1.11.0 beyond a few parts, of `core` 1.13.1, Room 2.7.0, Fragment and Activity, and of Android.
- `review-security.md`. I did not check the new versions for known vulnerabilities.

## Phase Completion Report
---
story_id: "U-073"
phase: "code-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-073/review-code.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 4
errors: []
notes: "No Critical, High or Medium. Low: L-1 no test shows that the cancel collectors end with the view model, and a comment in the BUG-005 test says it does (older than this story, production code right); L-2 the state test exempts the REPLACE window in the cancel case too; L-3 it does not check that the turn was given back; L-4 the log's commit row for W and W-final.txt stop before eb9c3eda. At the close: fill in that row and delete note K-9 of CNTR-MODERNIZATION-004. Five additions to the device step are named under point 6. Nothing was run by this review."
---
