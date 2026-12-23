---
artifact_type: qa-results
story_id: "U-074"
verdict: "PASS"
agent: "QA Analyst"
timestamp: "2026-12-23T01:04:22Z"
ac_total: 20
ac_passed: 20
ac_failed: 0
tests_run: 864
tests_passed: 862
---

# QA Validation: U-074

## Verdict: PASS

Verdict: PASS

All 17 acceptance criteria and 3 integration criteria are met at commit `fa01fd7a`. Three of them (AC-14, AC-15, AC-16) are met with a deviation that a ruling covers. I ran the full gate, repeated three failure injections, and checked the other evidence against the code. No finding blocks the story. What WorkManager records on a real device after a cancel stays unverified, as the story says.

Short names: `BW` = `BackupWorker.kt`, `RW` = `RestoreWorker.kt`, `KC` = `WorkManagerCancelCollector.kt`, `WC` = `WorkerCancellation.kt`, `WF` = `WorkerForeground.kt`, all in `app/src/main/java/com/zegoggles/smssync/service/`. `BT` = `BackupWorkerCancelledRunTest.kt`, `KT` = `WorkManagerCancelCollectorTest.kt`, `IT` = `RestoreWorkerIntegrationTest.kt`, `CT` = `RestoreWorkerCheckpointTest.kt`, all in `app/src/test/java/com/zegoggles/smssync/service/`. `E/` = this story's `evidence/` folder. Test ids (B1, R1, ...) are those of plan section 5.1. Line numbers are at `fa01fd7a`.

## Gate Run of Record

`git status --short -- app gradle README.md` was empty before and after the run, with `HEAD` at `fa01fd7a`. `app/build/test-results` was deleted first. The five gate tasks ran once, in the foreground. Ruling 118 was not needed.

| Item | Result |
|------|--------|
| Start and end (UTC) | 2026-12-23T00:56:46Z to 00:58:11Z |
| Build line | `BUILD SUCCESSFUL in 1m 23s`, `exit=0` |
| JUnit totals | 93 files, 864 tests, 0 failures, 0 errors, 2 skipped (as expected) |
| Skipped | `AppTest#shouldGetVersionName`, `AuthPreferencesTest#u012_robolectricSmoke_encryptedPrefsSecretStore_migrateFromPlaintext` (older than this story) |
| Tasks | `testDebugUnitTest`, `jacocoTestReport`, `assembleRelease` and `jacocoTestCoverageVerification` ran; `assembleDebug` was UP-TO-DATE |
| `service` line coverage | 1101 of 1257, 87.6 %; the floor is 70 % (`app/build.gradle:359-363`) |
| Debug APK | sha256 `06960b09c27a25b39806b581481b29cec57ce7be95a460dacf9cf12816195554`, equal to the developer's hand-off |

JaCoCo printed that the class files of `MainActivity` do not match the execution data. U-080's QA record (`qa-results.md:35`) reports the same warning, so this story did not cause it.

## Counts

| Check | `127482b9` | `fa01fd7a` |
|-------|-----------|-----------|
| `@Test` by the count rule | 845 | 864 |
| Deleted test lines (`grep -c '^-[^-]'` on the test diff) | - | 0 |
| Added `@Ignore` or `Assume` | - | 0 |

The 19 new cases all pass in my run:

- **`BackupWorkerCancelledRunTest` (7):**
  - B0 `doWork_notCancelled_backsUpEveryRow_noWarningOrErrorLine_control`
  - B1 `doWork_cancelledDuringSecondAppend_endsCancelledWithoutErrorLine`
  - B2 `doWork_cancellationThrownByAppend_endsCancelled`
  - B3 `doWork_illegalStateFromAppend_notCancelled_unrecoverableFailure`
  - B4 `doWork_exceptionWithoutMessage_notCancelled_reasonUnknown`
  - B5 `doWork_cancellationExceptionWhileActive_isAFailureAsToday`
  - B6 `doWork_realExceptionWhileCancelled_endsCancelledWithOneWarning`
- **`WorkManagerCancelCollectorTest` (2):**
  - K1 `collect_jobCancelledWhileWaiting_logsNothing`
  - K2 `collect_eventsFlowFails_logsWarning`
- **`RestoreWorkerIntegrationTest` (8):**
  - R1 `doWork_imapRestore_cancelledDuringSecondImport_endsCancelledWithoutErrorLine`
  - R2 `doWork_imapRestore_cancellationFromCheckSettings_endsCancelled`
  - R3 `doWork_imapRestore_cancellationFromImport_endsCancelled`
  - R4 `doWork_imapRestore_cancellationFromTransportFactory_endsCancelled`
  - R5 `doWork_imapRestore_illegalStateFromImport_notCancelled_illegalState`
  - R6 `doWork_exceptionFromTransportFactory_notCancelled_unrecoverableFailure`
  - R7 `doWork_imapRestore_cancellationExceptionWhileActive_isIllegalStateAsToday`
  - R8 `doWork_imapRestore_realExceptionWhileCancelled_endsCancelledWithOneWarning`
- **`RestoreWorkerCheckpointTest` (2):**
  - C1 `executeRestoreWithValues_cancelledAfterThirdInsert_endsCancelledWithoutErrorLine`
  - C2 `executeRestoreWithValues_illegalStateFromInterceptor_notCancelled_illegalState`

## Injections Repeated by QA

Each run used the plan's class set MUT: `./gradlew --console=plain :app:testDebugUnitTest` with `--tests` for `BackupWorkerCancelledRunTest`, `WorkManagerCancelCollectorTest`, `RestoreWorkerIntegrationTest`, `RestoreWorkerCheckpointTest`, `BackupWorkerLoopCancellationTest` and `LateVisibleSmsBackupTest`. In each run all six classes ran, with 76 cases (7, 2, 19, 20, 2, 26).

| Id | Edit (one line deleted, `git diff --numstat` = `0 1`) | Expected set | Observed set | Restore proof |
|----|------|--------------|--------------|---------------|
| M-C1 | `BW:173`, `rethrowIfCancelled(e, TAG, "BackupWorker", logCancel = true)` | B1, B2, B6 | B1, B2, B6 | Blob `523c77a1...` before and after; status of `app` empty; 00:59:11Z to 01:00:08Z |
| M-C3 | `RW:274`, `rethrowIfCancelled(e, TAG, "RestoreWorker.executeRestore")` | R1, R2, R3, R8 | R1, R2, R3, R8 | Blob `1a6a6209...` before and after; status of `app` empty; 01:00:23Z to 01:01:15Z |
| M-C11 | `WC:53`, `context.ensureActive()` | B6, R8 | B6, R8 | Blob `76b42249...` before and after; status of `app` empty; 01:01:28Z to 01:02:18Z |

- All nine failures are at the assertion "doWork() ends by throwing a CancellationException", which is the defect itself.
- With M-C1 applied, `BW` has the blob of the start commit (`3f2f0c76`). The tests therefore fail on exactly the old backup code.
- **Deviation from the brief:** the Edit tool was not available to me. I deleted each line with an anchored `sed` command and read the resulting `git diff` before each verdict. The Gradle run was conditional on exactly one deleted line.
- **The other twenty log entries:** I ran the comparison tool again over every stored case list. Every entry matches its planned set, except the first M-C2 run (see ruling 118). I read the planned sets against the test code and agree with them.

## Acceptance Criteria Results

| AC | Status | Evidence |
|----|--------|----------|
| AC-1 backup cancelled in the loop | PASS | Loop check in `BW` `backupCursors`, then `BW:173`. B1 (`BT:86`) asserts no result, no error line, one info line, two appends, the watermark and one close. Red at the start, green in my run |
| AC-2 IMAP restore cancelled | PASS | `RW:351`, `RW:274`, `RW:199`. R1 (`IT:428`) asserts two rows, checkpoint 1 and one close. Red at the start, green now |
| AC-3 test-facing restore loop | PASS | `RW:437`, without `logCancel`. C1 (`CT:516`) asserts no error, warning or info entry, three rows and checkpoint 2 |
| AC-4 real exception during a cancel | PASS | `WC:48-53`. B6 (`BT:163`) and R8 (`IT:549`) assert exactly one warning with the "late" throwable, for the restore from `runImapRestoreLoop`. M-C11 repeated by me |
| AC-5 `CancellationException` with an active job | PASS | `WC:47` returns. B5 (`BT:151`), R7 (`IT:536`) and U-070's unedited `ac9_cancelledDuringTheAppend_...` pass before and after |
| AC-6 every catch site reached | PASS | B2 (`BT:104`) reaches `BW:172`; R2 (`IT:445`) `RW:273`; R3 (`IT:471`) `RW:350`; R4 (`IT:492`) `RW:198`; C1 `RW:436`. My M-C3 set confirms that R2 depends on `RW:274` |
| AC-7 log table | PASS | `logCancel = true` only at `BW:173` and `RW:199`; info line at `WC:51`, warning at `WC:48-50`. Assertions in `BT:229` and `IT:622`; M-C7 and M-C10 are detected |
| AC-8 genuine failures unchanged | PASS | B3 (`BT:126`), B4 (`BT:139`), R5 (`IT:509`), R6 (`IT:524`), C2 (`CT:549`): green on the old code (`E/I2-red-cases.txt`) and now. See "Guards against rethrowing too much" |
| AC-9 typed mappings | PASS | Typed catches unchanged (`BW:168`, `:277-288`; `RW:194`, `:261-268`). All nine named tests pass in my run; no test line was deleted |
| AC-10 cleanup | PASS | Close counts, checkpoint and watermark asserted in B1, B2, B6, R1, R2, R3, R8 and C1. Cursor closing is **not observed**; it is read from `fetchAndBackupItems`' `finally { cursors?.close() }`, which the criterion allows |
| AC-11 U-067 tests and mutations | PASS | All seven tests pass unedited. The six mutations fail U-067's own recorded tests plus the new test on the same loop (B1, R1 or C1) |
| AC-12 U-070 tests and mutations | PASS | Fixture blob `e00ce4bb` unchanged. M-L11, M-L16a, M-L16b, M-L20 and M-L22 give exactly the sets U-070 recorded (`E/I0-u070-mutations.txt`), with 97 cases each |
| AC-13 run without a cancel | PASS | U-067's three control tests and B0 (`BT:64`) pass |
| AC-14 cancel collector | PASS, met with deviation (ruling 77) | `KC:54`. K1 (`KT:42`) was red at the start; K2 (`KT:60`) is green before and after. In K2 reading `events` throws, not its collection. Both land in the same catch (`KC:53`) |
| AC-15 each test detects what it names | PASS, met with deviation (rulings 77, 117, 118) | 22 ids detected with equal sets; 23 entries, each with `restored`. Three repeated by me. The sets are the plan's complete ones, larger than the story's for M-C7 (ruling 77) |
| AC-16 gates and counts | PASS, met with deviation (ruling 115) | My end gate above; 845 to 864; `app/build.gradle:363` and all build files unchanged. The start gate overlapped the manifest incident |
| AC-17 nothing else changes | PASS | Four files under `app/src/main`: 1, 4 and 1 added lines and the new `WC` (54 lines), no deleted line. No design or change-record file in the diff. No call to `diff` or `cmp` in the evidence |
| IC-1 catch sites | PASS | See "Catch Sites" |
| IC-2 function shape | PASS | `WC:45` has the required signature and decides at `WC:47` on the job's state. The diff changes no signature, constructor or factory; debug and release compile |
| IC-3 user-facing cancel path | PASS | `MainViewModel.kt` and `StatusPreference.java` are not in the diff; the `CANCELLED` mapping is as before (`MainViewModel.kt`, `mapWorkInfoToBackupState`). The unit-level limits are stated in the implementation log |

**Red run.** Ten of the 92 cases failed on the old production code, as planned. Nine failed at "... ends by throwing a CancellationException" and K1 at the collector's warning (`E/I2-red-messages.txt`). `E/I1-checks.txt` shows the production code was unchanged at that point.

**Guards against rethrowing too much.** B3, B4, B5, R5, R6, R7, C2 and K2 assert that nothing is thrown (for K2, that the job is not cancelled), that the job is active, and that the old result and log line appear with no extra line (`BT:239`, `IT:633`). A helper that always threw would fail all eight. With the active-job check removed (M-C9), exactly these eight and U-070's test fail.

## Catch Sites (IC-1)

The plan's search finds 19 lines at the commit, the same 19 as plan table 2.3.

| Lines | Status |
|-------|--------|
| `BW:172`, `RW:198`, `:273`, `:350`, `:436`, `KC:53` | Handled; the call is the first statement of each catch |
| `WF:47` (U-075) | Left on purpose. Its first statement, `if (e is CancellationException) throw e`, lets a cancel through. `foreground_cancelled_endsCancelled` and `restore_foreground_cancelled_endsCancelled` pass |
| `BackupItemsFetcher.java:99`, `BackupCursors.java:96`, `K9MailTransport.java:450`, `BackupImapStore.java:95`, `EncryptedPrefsSecretStore.java:145`, `:253` | Java code that cannot suspend |
| `App.java:235`, `MainViewModel.kt:262`, `AccountManagerAuthActivity.java:130`, `PinCertificateEnrollmentFlow.java:352`, `PeopleApiContactsAdapter.java:79`, `:135` | Not on a worker's run path or the cancel path |

The plan's pattern does not match multi-type catches, so I searched for those separately. There are three (`PinCertificateEnrollmentFlow.java:435`, `PinnedCertStore.java:77`, `EncryptedPrefsSecretStore.java:122`), and none names a type that covers a `CancellationException`.

## Integration Path Verification

| Component | Entry Point | Call Path | Verified |
|-----------|-------------|-----------|----------|
| `rethrowIfCancelled`, backup | WorkManager runs `BackupWorker.doWork` | `doWork` catch, `BW:173` | yes |
| `rethrowIfCancelled`, restore | WorkManager runs `RestoreWorker.doWork` | `doWork` to `executeRestore` to `runImapRestoreLoop`; back out through `RW:351`, `:274`, `:199` | yes |
| `rethrowIfCancelled`, collector | `MainViewModel.kt:324` and `:332` | `collect`, catch, `KC:54`; the job is cancelled at `MainViewModel.kt:141`, `:177`, `:211`, `:235`, `:323`, `:331`, `:344-345` | yes |
| `rethrowIfCancelled`, `executeRestoreWithValues` | None in production; called by tests only | `RW:437` | yes (older design; the story names it test-facing) |

## Behavioral Contract Verification

| Contract | Clause | Implementation | Match |
|----------|--------|----------------|-------|
| CNTR-MODERNIZATION-004 `:331` | "Cancellation is terminal, not failure" | `WC:47-53`: a cancelled run throws and returns no failure | yes, for the worker's own report |
| CNTR-MODERNIZATION-004 `:328` | Non-retryable failures return `Result.failure()` | Unchanged after the helper returns (`BW:174-175`, `RW:200-201`) | yes |
| CNTR-MODERNIZATION-004 Rule 7 | `cancel` is structured | The loop checks are unchanged; the cancel now leaves the worker | yes |
| CNTR-MODERNIZATION-004, `SchedulerState.Cancelled` through `observe` | Emitted for a cancelled job | `WorkManagerScheduler.kt:449` always returns `Enqueued` | no; known gap, older than this story, tracked as hand-over H-1 |

## Requirement Scope Coverage

| Requirement | Scope Item | Covered | Evidence |
|-------------|------------|---------|----------|
| BUG-024 (source) | Cancelled backup, restore and collector; genuine failures unchanged | yes | `BW:173`, `RW:199`, `:274`, `:351`, `:437`, `KC:54` |
| REQ-MODERNIZATION-015 AC-13 (CR-016) | Count rule | yes | 845 and 864, by commit |
| REQ-MODERNIZATION-016, DES-MODERNIZATION-005, DES-MODERNIZATION-014 | Context only; the story names no scope from them | not applicable | Taken from the story's and the plan's references; I did not re-read these three documents in full |

## Coverage

- **`service` package:** 87.6 % against a floor of 70 %, up from 87.2 % at the start.
- **The developer's side finding is correct.** The filter at `app/build.gradle:232-245` leaves out only class names containing `Test`, so fixtures and fakes in test files are counted. From my report, 418 of the 1257 lines come from seven test source files (351 covered).
- **Production code only:** 750 of 839 lines, 89.4 %. The floor is met without the test classes. This is older than the story.
- **The helper:** 7 lines covered, 2 missed (53 and 54), as the developer reported.

## Judgement of the Rulings

**Ruling 115 (altered manifest during the start gate): sound.**
- `818ebb06` and `127482b9` have equal trees for `app`, `gradle` and the two root build files. The manifest is identical at the start commit and at `fa01fd7a`.
- Only the release part of the developer's `E/I0-gates.txt` could carry an effect: the release manifest, lint, the release APK, and `BUILD SUCCESSFUL` as far as it covers them.
- The test and coverage figures are confirmed independently. U-080's QA run on the same tree gave the same 845 tests, 0 failures, 2 skipped and the same `service` coverage, 1080 of 1239.
- One test class reads the source manifest: `NetworkSecurityConfigTest`. The log says it does not look at the receivers, which is not right: it checks that no receiver carries `networkSecurityConfig` and that `BackupBroadcastReceiver` is unchanged (`NetworkSecurityConfigTest.java:89-100`, `:106-138`). The element removed in the incident was `SmsBroadcastReceiver`, which no assertion requires, so the result is the same with or without it. The class passes in my run.
- Only AC-16's "gate green before the first edit" touches an affected figure. U-080's run on the equal tree carries it.

**Ruling 117 (failed restore after M-C1): sound.**
- The log entry is complete and open about the fault. The injection was applied at 00:17:54Z and restored at 00:19:28Z; the next entry starts at 00:21:37Z.
- That no Gradle run took place in between rests on the log's times. The result does not depend on it, because my own M-C1 run gave the same set.
- The four production blobs at the commit equal plan section 3: `523c77a1`, `1a6a6209`, `a3b5a601`, `76b42249`.

**Ruling 118 (Robolectric lock file): sound.**
- In the first M-C2 run `RestoreWorkerCheckpointTest` has one class-level failure instead of 20 cases (57 in all), with the lock-file message.
- In the repeat all six classes ran with 76 cases, and the failing set is exactly R1, R2, R3, R4 and R8. The evidence is complete.
- The error did not occur in my four runs. Its cause is still unknown.

**Ruling 120 (helper coverage 7 and 2 instead of 8 and 1): sound.**
- My report shows the same figure. JaCoCo also marks one branch of line 52 as missed, the one that leads to line 53.
- My M-C11 run proves that line 53 is reached: deleting it makes B6 and R8 fail.
- Line 53 always throws when reached, so no JaCoCo probe after it can record it. That explanation fits all three marks, but it is inferred, not proven. Line 54 cannot be reached.

## Test Results

864 run, 862 passed, 2 skipped, 0 failed. Details are under "Gate Run of Record".

## Regression Results

| Check | Result |
|-------|--------|
| `app/build.gradle`, root build files, `gradle/`, `k9mail-vendored`, proguard rules, manifest | Unchanged between `127482b9` and `fa01fd7a` |
| U-067 | Seven tests pass |
| U-069 | `BackupTriggerWorkerTest` 15: all pass |
| U-070 | `LateVisibleSmsBackupTest` 26, `...SkipResetRestoreTest` 11, `...RegressionTest` 3, `...OverlapAndGuardsTest` 6, `BackupQueryBuilderWindowTest` 3, `SmsBackupWindowTest` 6: all pass |
| U-075 | `BackupWorkerForegroundTest` 12, `BackupWorkerForegroundApi24Test` 1, `RestoreWorkerForegroundTest` 5: all pass |
| U-080 | `SmsBackupRecordSizeTest` 1: passes |

## Findings

| # | Severity | Finding |
|---|----------|---------|
| F-1 | Low | Ruling 120 is not yet in the decision appendix; Record 33 ends at ruling 119. I judged it from the brief and the implementation log. The orchestrator should record it |
| F-2 | Low, older than this story | The `service` coverage figure counts test helper classes (see "Coverage") |
| F-3 | Low | The log's `## Runtime Claims` section says no claim is made and does not list the cancellation claims. The proof exists as executed runs (red run, green run, injections), and I repeated the key ones, so I do not treat it as missing evidence |
| F-4 | Information | The log's incident note describes `NetworkSecurityConfigTest` incompletely (see ruling 115). No figure changes |
| F-5 | Information | Some stopped runs write no "run cancelled" line: a typed mail error meeting the stop, or a cancel during the foreground request before the `try`. Plan 2.4 documents this, so a missing line in a device log is not conclusive |
| F-6 | Information | The comment at `CT:460-461` is stale since this story. It is known (SC-3), and AC-11 forbids editing it here |
| F-7 | Information, from my own runs | After the M-C11 restore, `WC` has CRLF line endings in the working tree; it had LF. The blob is unchanged and git shows no difference, but the developer's recorded `sha256sum` for that file no longer matches |
| F-8 | Information, from my own runs | The compiled debug classes and test results in `app/build` come from the M-C11 run. The debug APK is still the correct one. The next Gradle run recompiles the class |

BUG-025, BUG-026, BUG-027 and BUG-030 to BUG-033 were not counted against the story.

## Unverified

The optional device check (plan section 9, bug PO-2) has not been run. The story words it as "Not required and not a gate", so it is **not applicable** to this verdict. It needs the product owner's permission. Still unverified on a device:

- which state WorkManager records after a user cancel, a replaced run or a system stop, and whether a stopped run is rescheduled (handed to story U-073);
- what the user sees on the status screen and in the notification after a cancel;
- the real log lines of a cancelled run, and that a normal finish writes no collector warning;
- the behaviour on WorkManager 2.12.0.

Also not verified: that the backup cursors are closed on a cancelled run (read, not observed), the cause of the lock-file error, and the reason JaCoCo misses line 53.

## Phase Completion Report
---
story_id: "U-074"
phase: "validation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-074/qa-results.md"
story_status: "review"
current_build_phase: "validation"
tests_run: 864
tests_passed: 862
ac_passed: 20
ac_total: 20
errors: []
notes: "17 AC and 3 IC met; AC-14, AC-15 and AC-16 with deviations covered by rulings 77, 115, 117 and 118. Gate of record green. Injections M-C1, M-C3 and M-C11 repeated with the planned failing sets and restored. Ruling 120 still has to be recorded in the decision appendix. The optional device check was not run."
---
