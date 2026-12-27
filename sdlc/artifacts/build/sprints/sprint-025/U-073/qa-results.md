---
artifact_type: qa-results
story_id: "U-073"
verdict: "PASS"
agent: "QA Analyst"
timestamp: "2026-12-27T07:06:12Z"
ac_total: 32      # AC-1 to AC-24, IC-1 to IC-8
ac_passed: 32     # 21 met as written; 11 met with a limit or by a ruling's reading; see "How I counted"
ac_failed: 0
tests_run: 1225   # QA's own gate run; the test task was executed (--rerun); the result files were written by that run
tests_passed: 1223   # 0 failures, 0 errors, 2 skipped, as at the start
---

# QA Validation: U-073

## Verdict: PASS

No criterion is unmet. 21 of the 32 are met as they are written. 11 are met with a limit or with a reading that a ruling of the orchestrator records; the table names the ruling for each. One detail of IC-5 rests on my own reading and is said so.

**What this PASS does not say** (in full under "Shown by Nothing"):

- **The restore on the device did not end as a success.** It brought the message back, then reported a failure (BUG-018), and Android ended the app when the SMS role went back (BUG-040). Both are older than this story. REQ-MODERNIZATION-016, AC-13, asks for a restore that completes with no `IllegalArgumentException` in the log; in these words it is not reached on Android 16 until BUG-018 is fixed. Ruling 250 (1) accepts this for the story.
- **The state `ENQUEUED` after a stop by the system was not read.** It is concluded from the attempt count (rulings 241 (2), 250 (2)).
- **The call-log screen and the password dialog were not opened,** and nobody looked at the colours and the icon of the status row (ruling 250 (3)).
- **The shrunk release build was never started,** and no live list of known vulnerabilities was asked (ruling 245 (3)).
- **The story's close is still open:** the 27 edits and Z-1 of CR-027's addition, the entries for BUG-039, and the log's row for increment W.

**State validated:** `eb9c3edabb38703e145e6c400d64550db51c8f0c` on `sdlc/modernization-plan`. Under `app`, `k9mail-vendored`, `gradle` and the root build files the working tree equalled this commit before my first run and after my last. I wrote this file only. My faults were made in the working copy and put back byte for byte.

### How I counted

- **Met as written (21):** AC-2 to AC-9, AC-11, AC-12, AC-15 to AC-18, AC-20, AC-21, AC-24, IC-1, IC-2, IC-5, IC-8.
- **Met with a limit or by a ruling's reading (11):** AC-1 and AC-19 (244, 247 (1)), AC-10, AC-13 and AC-23 (240 (1); AC-23 also 239 (1), (2)), AC-14 (244, 246, 247 (2)), AC-22 (240 (1), 247 (1), 241 (3)), IC-3 and IC-6 (250 (1)), IC-4 (250 (3)), IC-7 (241 (2), 250 (2)).

**Which numbers govern:** version 9 of CNTR-MODERNIZATION-004 where the story says v6 (ruling 239 (1)); 995 components in the verification file at the start, where AC-1 (l) quotes an older 803.

## The Gate Run

One run, from the repository root, in a shell without `MSYS_NO_PATHCONV`, with no daemon running before it:

`./gradlew --console=plain -Pandroid.builder.sdkDownload=false :app:assembleDebug :app:testDebugUnitTest --rerun :app:jacocoTestCoverageVerification :app:jacocoTestReport :app:assembleRelease :app:lintDebug`

| What | Result |
|------|--------|
| End | exit 0, `BUILD SUCCESSFUL in 2m 21s`, 182 actionable tasks: 10 executed, 172 up to date |
| Executed | `testDebugUnitTest`, `jacocoTestCoverageVerification`, `jacocoTestReport`, `lintDebug`, `packageRelease` and `assembleRelease` among them. The compilers and R8 were up to date with the build's last run; my last run executed them after `clean` ("Regression Results") |
| Totals from the XML (`junit_totals.py`) | `files=123 tests=1225 failures=0 errors=0 skipped=2` |
| Skipped | `AppTest#shouldGetVersionName`, `AuthPreferencesTest#u012_robolectricSmoke_encryptedPrefsSecretStore_migrateFromPlaintext`; the same number as at the start |
| `@Test` by the command of `.claude/CLAUDE.md` | 1225 at HEAD, 1220 at `504ea552`; `@Ignore` 6 and 6 |
| Coverage | the 18 floors hold; lines covered and total of all 21 packages equal `evidence/W-coverage.txt` (0 of 21 differ) |
| Lint | "No errors or warnings (and 50 errors filtered by baseline lint-baseline.xml)", with the hint that one of 51 baseline entries no longer matches (`ObsoleteLintCustomCheck`) |
| Network | no HTTP 403 or 429; no dependency was refreshed |

**The APK of the device check is the build of this commit.** My clean build (`clean :app:assembleDebug`) from the commit's sources gave SHA-256 `1508aa41001149507a89df29ca1d17270d5118ef62467a3b19bb4e7ad3c1d9e1`, the value that the three device records name. The release APK of my run has another SHA-256 than `evidence/W-apk.txt` (`b13fee7a…` against `93d08898…`). It holds the commit id in `META-INF/version-control-info.textproto`, and mine names `eb9c3eda`; the recorded one was built before that commit existed. I did not have the recorded file, so I could not compare the two entry by entry.

## Acceptance Criteria Results

`E/` is `sdlc/artifacts/build/sprints/sprint-025/U-073/evidence/`. "Log" is `implementation-log.md`.

| AC | Description | Status | Evidence |
|----|-------------|--------|----------|
| AC-1 | Baseline | PASS (244) | `E/I0-gates.txt` ends with `exit=0`; `E/I0-cases.txt` 1220, 0, 0, 2; 18 floors, manifests, classpaths, kept names, `.so` 0, majors 61, 61, 52, lint 0 new issues (`E/I0-*`); log `implementation-log.md:48-111`. The gate runs without `--warning-mode all`; that flag has a run of its own |
| AC-2 | Versions resolved again; one version for each family | PASS | `implementation-log.md:496-513` (2026-12-26, no target moved). `app/build.gradle:118`, `:119`, `:150` (1.11.0), `:122`, `:123` (2.11.1), `:155`, `:156` (2.12.0), `:134` and `k9mail-vendored/build.gradle:114` (1.11.0). My own dependency reports resolve these versions. The vendors' listings were not asked again by me |
| AC-3 | No pre-release | PASS | own `git grep` at HEAD: matches only in the comments `app/build.gradle:138`, `:140`, `:144` |
| AC-4 | Three libraries unchanged | PASS | `app/build.gradle:147` (`security-crypto` 1.1.0), `:159` (`junit` 4.13.2), `k9mail-vendored/build.gradle:111` (`jutf7` 1.0.0); `implementation-log.md:515-521` with the deprecation notice |
| AC-5 | R, core-role | PASS | `app/build.gradle:136`; commit `c1e9ec6a` holds two files, no source; `MainActivityRestoreTest` 5 of 5 in my run; `E/R-compare.txt`: 8 as forecast, 0 not |
| AC-6 | A, annotation | PASS | `app/build.gradle:134`, `k9mail-vendored/build.gradle:114`, the only line of the vendored module that changes (own diff); majors 61, 61, 52 in `E/W-apk.txt` |
| AC-7 | P, preference | PASS | `app/build.gradle:135`; own search: no Kotlin file under `app/src/main` names `androidx.preference`; only `activity/MainActivity.java` names `OnPreferenceStart…`; preference tests pass in my run |
| AC-8 | C, coroutines, six mutations | PASS | `app/build.gradle:118-119`, `:150`; `E/mutations/M-1a.txt` to `M-3b.txt`: 1, 1, 3, 3, 3, 3 failures, each "matches"; no warning for `coroutineContext` (`E/C-warnings.txt`); 135 kept names, unchanged |
| AC-9 | L0, the stop test | PASS | `activity/MainActivityFlowCollectionStopTest.kt:52` and `:70`; `f5f84e67` holds two test files only; `E/mutations/M-L0.txt`: 1 failure. My fault Q3 shows the other edge. The block for the state is asserted by nothing (I-1) |
| AC-10 | L, Lifecycle | PASS (240 (1)) | `app/build.gradle:122-123`; stop test 2 of 2, `MainViewModelTest` 10 of 10, unmodified since L0 (`MainViewModelTest.kt:162-183`); own search: no `LifecycleObserver` in `app/src/main`; 135 to 105 kept names, none of the app's lost |
| AC-11 | W, WorkManager | PASS | `app/build.gradle:155-156`; coroutines stay 1.11.0 and Lifecycle 2.11.1 (own reports); `E/mutations/W-M-1a.txt` to `W-M-3b.txt` as at C; `App.java:162-166` (the worker factory); no `InitializationProvider` in my APKs |
| AC-12 | Manifests | PASS | `AndroidManifest.xml:219`; W0 and W equal in all four captures by `git hash-object`; only P (+7 lines) and W0 (-55 lines) change the merged manifests. In both APKs of my run (`aapt2 dump xmltree`): one `SystemForegroundService` with `dataSync`, no `InitializationProvider`, `BackupBroadcastReceiver` exported with `com.zegoggles.smssync.BACKUP` |
| AC-13 | Scheduler and worker tests unmodified | PASS (240 (1)) | own `git diff --stat 504ea552..HEAD -- app/src/test`: two new files and `MainViewModelTest.kt`, no scheduler or worker test. The two old assertions stay (`MainViewModelTest.kt:162-183`) |
| AC-14 | Dependency verification | PASS (244, 246, 247 (2)) | own reading of the file at all eight states: 995, 996, 998, 1012, 1018, 1018 (L0), 1048, 1065 components; 0 entries gone or altered, configuration block the same, no `also-trust`. All 119 added files hash to a file in the Gradle cache. Two builds (`gradle/verification-metadata.xml`) pass enforced |
| AC-15 | Tests and count | PASS | 1220 + 2 + 3 = 1225; `MainActivityFlowCollectionStopTest.kt:52`, `:70`, `RecordedWorkStateTest.kt:83`, `:94`, `:111`; none removed; Gradle's total equals the count |
| AC-16 | Coverage floors | PASS | my run; 18 `minimum` lines and none in the diff of `app/build.gradle`; `E/*-coverage.txt`: `RULES 18`, `floors-exit=0` at every increment |
| AC-17 | Release build | PASS | `app/build.gradle:53-54`; `assembleRelease` exit 0; `app/proguard-rules.pro` no diff; 135, 105, 96 kept names, all 39 lost ones in `androidx` or `dagger` (own list); no changed rule names the app; my APKs: 594 and 574 entries, 0 `.so`, as recorded |
| AC-18 | `-Werror` | PASS | `app/build.gradle:209` unchanged; the one forced change is `MainViewModel.kt:365` (the call to `super` is gone), found by lint and not by javac |
| AC-19 | Lint and warnings | PASS (244, 247 (1)) | my run green; `app/lint.xml` and `app/lint-baseline.xml` no diff; lint was red once at L (`E/L-writer-lint.txt`: `EmptySuperCall`), stopped, reported and cured. Two new Kotlin warnings, named in `implementation-log.md:406`: `MainViewModel.kt:206`, `:230` |
| AC-20 | Rollback record | PASS | `implementation-log.md:523-535`; read by me in the sources of 2.12.0: `WorkDatabase.kt:164` holds the destructive fallback; the device went from version 20 to 24 (`E/IC3-to-IC6-emulator.txt`, step 2) |
| AC-21 | Order and commits | PASS | own `git log`: R, A, P, C, L0, L, W, with CR-027 before W; each holds only its files. Log `implementation-log.md:653` has no id for W yet (I-5) |
| AC-22 | Nothing else changes | PASS (240 (1), 247 (1), 241 (3)) | own `git diff --name-only`: eight files outside `sdlc`, all allowed (`MainViewModel.kt:365` by 247 (1), `MainViewModelTest.kt:162` by 240 (1)); two contracts by CR-027; none of the forbidden files |
| AC-23 | Tests of the later stories | PASS (239 (1), (2); 240 (1)) | `E/AC23-tests.txt`: `ac23-exit=0` at each increment; my run: no failure in any class, `BackupWorkerCancelledRunTest`, `BackupsWaitTest` and `WorkManagerSchedulerRegularBootTest` among them. My faults Q2 and Q4 made these classes fail |
| AC-24 | Recorded state of a cancelled and a replaced run | PASS | `RecordedWorkStateTest.kt:94`, `:111`; in my run: probe `RUNNING`; cancel `CANCELLED`, `CANCELLED`; replace gone, `SUCCEEDED`, 0 window lines. On 2.9.1: `E/AC24-cancel-replace.txt`. The test lets one kind of error line pass in case (i) too; with that taken out it passed three times (below) |
| IC-1 | Call sites | PASS | no signature changes: own diff of `app/src/main` is one comment line and one call removed (`MainViewModel.kt:365-370`) |
| IC-2 | The new test runs | PASS | `MainActivityFlowCollectionStopTest.kt:32`: 2 tests, 0, 0, 0 in my XML; the same in `E/L0-cases.txt`, `E/L-cases.txt`, `E/W-cases.txt` |
| IC-3 | Install over, SMS role | PASS (250 (1)) | `E/IC3-to-IC6-emulator.txt`, steps 2 and 7: denied, no restore starts; granted, the message is back once (298 to 299) and the role goes back. The run then reports a failure at `RestoreWorker.kt:626` (BUG-018), and the process ends (BUG-040) |
| IC-4 | Preference screens | PASS (250 (3)) | same file, step 3: six screens, three text dialogs, "Items per backup" from All to 200 and back. Not opened: call-log screen, password dialog (`app/build.gradle:135`) |
| IC-5 | Credentials after the update | PASS | same file, steps 2 and 4: `backedUp=1` with `auth_failed=0` after the install over the old build. The last-update time of the old build is not in the record; its SHA-256, `versionCode` 1602 and database version 20 identify it, which is what the clause is for (my reading; `app/build.gradle:147`) |
| IC-6 | Round trip | PASS (250 (1), 239 (3)) | same file, steps 2, 4, 5: manual and scheduled backups end with `SUCCESS`, `bad=0`. The restore's log does hold an `IllegalArgumentException` (`RestoreWorker.kt:626`; I-2) |
| IC-7 | Cancelled, replaced, stopped | PASS (241 (2), 250 (2)) | `E/IC7-emulator.txt:13` (`CANCELLED`), `:36-46` (old id gone, the new one `SUCCEEDED`), `:95-100` (same id, attempt 2, then `SUCCEEDED`); code `WorkManagerCancelCollector.kt:52`, `WorkManagerScheduler.kt:448` |
| IC-8 | Regular backup after a restart | PASS | `E/IC8-emulator.txt`, step 8: same id and same `last_enqueue_ms` after the restart, due 00:28:10, started 00:30:31 without the foreground, `backedUp=2`; code `WorkManagerScheduler.kt:312-313`. Part (b) is not conclusive, as the criterion allows: no refusal happened |

## My Own Checks Against the Raw Facts

| Subject | What I did | Result |
|---|---|---|
| Resolved versions | three dependency reports of my own (`:app:dependencies --offline`), compared with `E/W-*RuntimeClasspath.txt` | 102, 102 and 152 coordinates; none only in mine, none only in the record |
| Verification file | parsed at the start and at each of the seven commits | additions only; 119 files: 2, 3, 25, 9, 0, 51, 29 |
| Checksums | SHA-256 of **all 119** added files, from the Gradle cache | 119 equal, 0 missing. Among them `work-runtime-2.12.0.aar` `a967c776…`, `lifecycle-runtime.aar` 2.11.1 `f2d47c2a…`, `kotlinx-coroutines-core-jvm-1.11.0.jar` `d1d75aa0…`, `preference-1.2.1.aar` `40ca8adf…`, `core-role-1.1.0.aar` `fbb4e329…` |
| Published checksums | counted `equal` in `E/*-published.txt` (the build's comparison; I used no network) | 119 equal, no other word |
| Mutation sets | 15 result files read, five in full | each failing set "matches"; the log shows 0 lines of difference after each |
| Device arithmetic | sums and times recomputed | (a) 15 = 2 + 13; 13 + 15 new = 28 = 8 + 20 in (b); (c) 15 = 2 + 13; 89 test messages in all; `last_enqueue_ms` 1798345690463 + 7200 s = 00:28:10 |
| Coverage | my report against `E/W-coverage.txt` | 21 packages equal |
| Manifests | `aapt2` on my two APKs | invariants hold, as in AC-12 |

## Injections as Proof (QA's own)

Six faults that the developer had not run, each against the **whole** suite (`:app:testDebugUnitTest --rerun`, 1225 tests each time). The predictions were written down before the first fault run. Each file was copied first and put back with the same SHA-256; `git status --porcelain` over the code was empty and `git diff -- app` had 0 lines after every one.

| Id | Fault | Expected to fail | Seen |
|---|---|---|---|
| Q1 | wrong work policy: `scheduleManual` uses `KEEP`, not `REPLACE` (`WorkManagerScheduler.kt:448`) | exactly `RecordedWorkStateTest#replacedInItsUpload_isGone_andTheNewRequestDoesTheRest` | exactly that, 1 failure |
| Q2 | a cancel is reported as a failure: `rethrowIfCancelled` gone (`BackupWorker.kt:194`) | at least 8 named: both cases of `RecordedWorkStateTest`, three of `BackupWorkerCancelledRunTest`, one each of `BackupWorkerRetryCapTest`, `HungConnectionTest`, `WaitingBackupScreenTest` | all 8, 19 failures in all, each at the end of a cancelled run |
| Q3 | the screen collects events in the wrong state: `RESUMED`, not `STARTED` (`MainActivityFlowHelper.kt:36`) | exactly `MainActivityFlowCollectionStopTest#events_reachTheScreenOnlyWhileItIsStarted`, at claim (1) | exactly that, at claim (1) |
| Q4 | wrong policy for the regular backup: `CANCEL_AND_REENQUEUE`, not `UPDATE` (`WorkManagerScheduler.kt:313`) | at least `WorkManagerSchedulerRegularBootTest#boot_afterRegisteredRegular_keepsSamePeriodicEntry` and `#boot_afterRegularHasRun_keepsTheSchedule` | both, 16 failures in all, the other 14 in the same class and `RegularRegistrationTest` |
| Q6 | a cancel is not passed on: `cancelUniqueWork` gone (`WorkManagerCancelCollector.kt:52`) | exactly `WaitingBackupScreenTest#manualBackupThatWaits_isShown_andStoppedFromTheScreen` | exactly that, 1 failure |
| Q5 | **a search for a gap:** the state is collected from `CREATED` on (`MainActivityFlowHelper.kt:23`), and `onCleared()` leaves the two cancel collectors running (`MainViewModel.kt:368-369`) | no test | **no test failed.** Finding I-1 |

**One more check, on AC-24 (i).** Code review L-2 is right: `assertNoErrorLine` lets a line of the `REPLACE` window pass in the cancelled case too, where the criterion allows none. I added an assertion without that exception to the working copy and ran the class three times: 3 of 3 tests passed each time. So the criterion is met today; the test alone would not notice if it stopped being so. The file was put back.

After all of this a clean build gave the APK of the device check again, and the full gate passed once more (see "Regression Results").

## Requirement Scope Coverage

| Referenced Doc | Scope in Doc | Scope Implemented | Gap |
|----------------|--------------|-------------------|-----|
| REQ-MODERNIZATION-016, AC-1 to AC-4 | latest stable versions, no pre-release, three libraries confirmed, verification by the writer | all; AC-2, AC-3, AC-4, AC-14 above | None |
| AC-5, AC-6, AC-8 | tests, floors, scheduler contract | 1225 tests, 18 floors, no scheduler test changed | None |
| AC-7 | merged manifests | every difference listed for each increment | None |
| AC-9, AC-11, AC-12 | role flow, screens, credentials on a device | IC-3, IC-4, IC-5 | Call-log screen not opened (250 (3)) |
| AC-10 | flows stop collecting; no leak | events by test, the leak by the BUG-005 test | The state flow is asserted by no test (I-1) |
| AC-13 | backup, restore, one scheduled run, without the three exceptions | both backups | **Not reached in its words for the restore** on Android 16: BUG-018, older than the story (250 (1)) |
| DES-MODERNIZATION-014, S4 | the order R, A, P, C, L0, L, W; "no more, no less" | the same | None. Its sentences on versions are corrected at the close (CR-027, E-14 to E-24) |
| CNTR-MODERNIZATION-004 v9, Rule 9 | limits (10) and (11) state what 2.12.0 changes | in the contract since `5b386646`, before W | The note K-9 (`:322`) is out of date until the close |

## Integration Path Verification

The story adds no production component. What it touches is reached so:

| Component | Entry Point | Dispatch | Path Tested | Result |
|---|---|---|---|---|
| WorkManager 2.12.0 with the app's workers | `App.onCreate` (`App.java:234`) | `HiltWorkerFactory` (`App.java:162-166`) | on the device: trigger, `INCOMING`, `REGULAR`, `MANUAL`, `RESTORE` each started | PASS |
| `MainViewModel.onCleared` without the call to `super` | the end of the screen, called by the library | override (`MainViewModel.kt:365`) | `MainViewModelTest.kt:162-183` through `ViewModelStore.clear()` | PASS |
| Collection on the main screen | `MainActivity` | `MainActivityFlowHelper.kt:20-41` | the new stop test; Q3 | PASS |
| "Stop" on the screen | the button | collector, then `cancelUniqueWork` (`WorkManagerCancelCollector.kt:52`) | `WaitingBackupScreenTest`; Q6; IC-7 (a) | PASS |
| The two new test classes | `:app:testDebugUnitTest` | JUnit | in my XML with 2 and 3 tests | PASS |

## Capabilities Inventory Verification

The story replaces no code of the app; the log says so (`implementation-log.md:548-553`). The one line removed is the call `super.onCleared()`. The library's method is empty in 2.6.2 and in 2.11.1 (ruling 247 (1)). The four cancels in `onCleared()` are still there (`MainViewModel.kt:366-369`).

## Behavioral Contract Verification

| Contract | Expected Behavior | Actual Behavior | Result |
|----------|-------------------|-----------------|--------|
| CNTR-004, a cancel | `CANCELLED`, no failure reported | the same in `RecordedWorkStateTest.kt:94` and on the device; Q2 shows that the tests see the opposite | PASS |
| CNTR-004, `REPLACE` | the old entry is gone, the new one waits, then sends the rest | `RecordedWorkStateTest.kt:111`; device: 8 + 20 messages, none twice | PASS |
| CNTR-004, `UPDATE` of `REGULAR` | the entry keeps its id and its time over a restart | device: id `1400fa31` and `last_enqueue_ms` unchanged; Q4 | PASS |
| CNTR-004, stop by the system | the same work runs again | device: attempts 1 to 2; state between concluded | PASS (241 (2)) |
| CNTR-004, INV-4, content trigger | a change starts a delayed backup | holds with the app closed by Home; not after a swipe or `am kill` | Known gap, BUG-062, seen on 2.9.1 too |
| CNTR-003, stored credentials | read by the new build | login without a prompt | PASS |
| CNTR-005, `BACKUP` receiver | exported, frozen | in both of my APKs | PASS |

## Runtime Claims

The log has five claims (`implementation-log.md:571-607`), each with a design and raw output: the loop stops after a cancel on coroutines 1.11.0 and again on WorkManager 2.12.0; the screen takes no event while stopped; the recorded states; the repeated run of the library-bound tests. None uses the escape hatch. Each design can fail, as the mutations show. The runtime clauses of IC-3 to IC-8 have their raw lines in the three device records.

## The Device Check

I read the three records line by line and started no device.

**What they show.** The update over a waiting backup keeps `INCOMING` with its id and sends its message once; the regular entry is made anew, as the app does after every update. Six preference screens, a manual backup, scheduled backups, the restore, the three cases of IC-7 and the restart.

**Rulings 250 (1) to (3) are borne out,** with these limits:

1. **250 (1), the restore.** I checked the claim that the failure is older than the story, and it holds. BUG-018 was recorded in `fabc2880` (2026-11-11) from a run on `38845a34`, whose `app/build.gradle` names coroutines 1.7.3, Lifecycle 2.6.2 and WorkManager 2.9.1. It shows the same exception, `IllegalArgumentException: Unknown URL`, a few milliseconds after "updating threads". `RestoreWorker.kt:623-629` has not changed since `3c5778bb`, and this story does not touch the file. The later restore of story U-071 is no counter-example: it restored 0 messages, so this step did not run. BUG-040 was raised in `16b6148f` on the old libraries. **Only concluded:** "from the same line". Neither record has a stack trace; the order of the log lines points to it.
2. **250 (2), IC-7.** (a) and (b) are read from the database. (c) is concluded for `ENQUEUED`, as the ruling says. The stop in (c) was asked for with `cmd jobscheduler timeout`, which ruling 240 (5) allows.
3. **250 (3).** The record names the two things not opened and the one not looked at. Nothing else is missing from IC-4.

**Not conclusive at first:** step 2 (the app had been closed with `am kill`), IC-7 (a) and (c). Each was repeated once and then passed, as the criterion asks.

**Not in the records:** that the emulator was shut down at the end. No emulator process ran while I worked.

## Edge Cases Tested

- Boundary of the screen's state: collection at `CREATED` (the developer's M-L0) and at `RESUMED` (Q3) are both caught.
- A cancel while the backup waits, uploads, opens its folder or logs in: caught by Q2 in nine test classes.
- An update while a backup waits; a restart before a backup is due; a message while the app is closed: device records.
- A denied role request: no restore starts (IC-3).
- Going back to 2.9.1: the old version empties the new database without a crash. Run outside the build by the depth check, not by me and not on a device.

## Issues Found

None blocks the story.

| Id | Severity | Finding | Where it belongs |
|---|---|---|---|
| I-1 | Low | **No test sees two faults** (Q5): the state collected while the screen is stopped, and cancel collectors that outlive the view model. The second is code review L-1; the comment in `MainViewModelTest.kt:180-182` promises more than is tested. The first stands only in the log's "What Is Not Shown" | L-1 goes to BUG-039 by ruling 250 (5); **the state block should go with it** |
| I-2 | Low | **Ruling 250 (1) names IC-3 only,** but the restore's exception also touches the words of IC-6 ("no `IllegalArgumentException`") and of REQ-016, AC-13. The `bad=0` of step 7 reads as if there were none: that count looks at crashes and WorkManager's lines, not at the app's error lines | One sentence at the close naming IC-6 and AC-13; BUG-018 should name AC-13 |
| I-3 | Low | **Findings without a home after the close:** (a) the two new Kotlin warnings, `MainViewModel.kt:206` and `:230`; (b) comments that name 2.9.1 alone (`WorkManagerScheduler.kt:359`, `BackupWorkerLoopCancellationTest.kt:38`, `WorkManagerSchedulerRegularBootTest.kt:52`, `:240`); (c) code review O-2: on Android 9 and 10 a change from Wi-Fi to mobile data can stop a running automatic backup. (a) and (b) stand in the log only, (c) in the review only; ruling 250 (5) names none of them | (a), (b): BUG-039 or BUG-038; (c): one sentence beside CR-027's E-7, or BUG-039 |
| I-4 | Low | **`IC7-emulator.txt` cuts WorkManager's line** after the class name, so the words "was cancelled", which the criterion asks for, are not in the file. I read `WorkerWrapper.kt:377` of 2.12.0: it is the only information line of that form, and no `Worker result` line stands for the stopped starts. The result holds | A note in the record at the close |
| I-5 | Info | The log's row for W has no commit id (`implementation-log.md:653`); `E/W-final.txt` was made before that commit. Known as code review L-4 | The close (250 (5)) |
| I-6 | Info | IC-7 (a) and (b) do not say in words that the app wrote no error line; only (c) does. The lines shown have none, and `RecordedWorkStateTest.kt:94`, `:111` cover both cases | None needed |
| I-7 | Info | A ready trigger job was not started by Android for more than 50 minutes; the cause is not known | BUG-062, second item |

**CLAUDE.md and the project's documents.** Nothing in `.claude/CLAUDE.md` is untrue after the change; its count command, its gates and its notes on Gradle worked as written. `sdlc/artifacts/engagement/` and `README.md` name none of the old versions. Untrue until the close, and in CR-027's list: K-9 and the sentences with 2.9.1 in CNTR-MODERNIZATION-004, and those of DES-MODERNIZATION-005 and -014. The screen's text at `strings.xml:177` ("Open the app to let a held backup run") is not true for a held trigger after a swipe; BUG-062 holds it.

**Ruling 245 (2)** sends four hand-overs to BUG-039 (Mockito's agent, `auto-service`, the assignments that Gradle 10 refuses, lint at a new release). BUG-039 has these subjects already, with U-073 named as their owner; the owner changes at the close.

## Shown by Nothing

- A restore that ends as a success on Android 16 (BUG-018).
- A phone with two processor cores (limit (11)); Android's six-hour limit (limit (10)); a network that Android blocks during a backup.
- Any version of Android but 16 on a device. The tests simulate others under Robolectric.
- The release build, started; a live check for known vulnerabilities (ruling 245 (3)).
- The way back to WorkManager 2.9.1 on a device.

## Not Examined

- The vendors' release pages and version listings (no network by the brief); I rely on the planner's record of 2026-12-26.
- The published checksums at the source; I read the build's comparison.
- `mapping.txt` of the baseline, which is not in the evidence folder; I rely on the log for the renamed classes.
- The gates of the single increments: read from their evidence, not run again. My runs are of the last commit.
- A cold verification with an empty Gradle cache (ruling 240 (3)).
- The exact texts of all 27 edits for the close: I read their conditions and E-1 to E-11.

## Test Results

| Suite | Tests | Failed | Errors | Skipped |
|---|---|---|---|---|
| Whole suite, gate run | 1225 | 0 | 0 | 2 |
| `MainActivityFlowCollectionStopTest` | 2 | 0 | 0 | 0 |
| `RecordedWorkStateTest` | 3 | 0 | 0 | 0 |
| `MainViewModelTest` | 10 | 0 | 0 | 0 |
| `WorkManagerSchedulerTest` | 25 | 0 | 0 | 0 |

## Regression Results

Nothing that passed at `504ea552` fails now: the 1220 tests of the start are all there, with the same two skipped. The suite passed again after the faults were put back (1225, 0 failed, 2 skipped). **Then the full gate ran once more after `clean`,** with the same command: exit 0, `BUILD SUCCESSFUL in 3m 55s`, 112 of 182 tasks executed, the compilers and R8 among them; 123 files, 1225 tests, 0 failed, 0 errors, 2 skipped; lint without a new finding; the debug APK again `1508aa41…`. Before the `clean`, the debug APK had another SHA-256: its 594 entries were the same but for the bytes of `classes18.dex`, which Gradle had built step by step across my faults.

**State at the end:** `git status --porcelain` over `app`, `k9mail-vendored`, `gradle` and the root build files is empty; no Gradle daemon and no emulator runs.

## Phase Completion Report

---
story_id: "U-073"
phase: "validation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-073/qa-results.md"
story_status: "review"
current_build_phase: "validation"
ac_passed: 32
ac_total: 32
tests_run: 1225
tests_passed: 1223
errors: []
notes: "21 criteria met as written, 11 with a limit covered by a ruling. Six own faults: five caught by the tests named in advance, one search for a gap caught by none, as foretold (I-1). The restore on the device ends as a failure by BUG-018, older than the story. Before the close: I-2 and I-3 need a home."
---
