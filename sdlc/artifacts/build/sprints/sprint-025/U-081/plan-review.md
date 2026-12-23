---
artifact_type: plan-review
story_id: "U-081"
gate_id: "plan-review"
checkpoint: "plan-gate"
verdict: "PASS"
agent: "Solution Architect (separate reviewer instance)"
iteration: 1
reviewed_artifact: "sdlc/artifacts/build/sprints/sprint-025/U-081/plan.md"
base_commit: "9a455b6b"
blockers: 0
observations: 6
---

# Plan Review: U-081 (plan iteration 1)

## Verdict: PASS

A developer who follows the plan literally gets the intended result. I found no step that can pass falsely, cannot run as
written, or damages the repository. No blockers; six observations, none of which needs a plan change before the build.

Reviewed: `plan.md` with SHA-256 starting `b1880cb0feb42097`, 1658 lines. Code was read at `9a455b6b` through git only. All
scratch work ran in a shared clone outside the repository, `core.autocrlf=true`. "Run" below means I executed it there;
"read" and "derived" mean I did not. No Gradle task, build or test was run.

## Blockers

None.

## What was checked

### 1. Edits and new files (run)

- The five new files, extracted from the fenced blocks, have the blobs of section 3.
- E-1 to E-9: each old text occurs exactly once. The four end blobs match (`e59f4e6d…`, `e8559614…`, `ae5fc6aa…`,
  `104a39b8…`), and so does the numstat: `5 18`, `2 10`, `8 5`.
- All 17 injection edits: each old text occurs once in the fixed file, and all 17 blobs equal table 4.8.
- Retry sites at HEAD: a search for `Result.retry`, `retry()` and `Result.Retry` over `app/src/main`, Java included, finds
  P1 to P4 and nothing else. After the edits one is left, in `WorkerRetry.kt`. `retryOrGiveUp(` gives five lines, and
  `effectiveDelaySecs` none.
- Read as code: the helper is a plain function on `ListenableWorker`, in the same package as both workers, and returns the
  type that `Result` means inside them. `runAttemptCount`, `TAG` and `KEY_FAILURE_REASON` are visible where used. The import
  removed from `BackupWorker.kt` has no remaining code or KDoc-link use; the one kept in `RestoreWorker.kt` has a KDoc link.

### 2. The cap arithmetic (computed)

| Attempt | Delay computed by the helper | Result |
|---------|------------------------------|--------|
| 0, 1, 2, 3 | 30, 60, 120, 240 s | retry |
| 4 | 480 s | gives up |
| 5, 10, 32, 63, 64, 65, 2^31 − 1 | 960 s and more; fixed from 32 on | gives up |

The shift is limited to 32, and 30 × 2^32 fits a `Long`, so no large attempt turns into a retry. No attempt gives exactly
300 s, so `<=` and `<` are the same. INV-3 of the version-5 contract says the same: "more than 300s" gives the failure, and
"The cap never refuses a start."

### 3. The library facts (read in the 2.9.1 bytecode)

- The increment statement is `UPDATE workspec SET run_attempt_count=run_attempt_count+1 WHERE id=?`. Of all classes in the
  AAR only `WorkerWrapper` calls it, once, in `trySetRunning`.
- The worker's parameters take the count at offset 363 of `runWorker`, so it sees the value from before the increment.
- `rescheduleAndResolve` (a retry) and `resolve` (a stop) do not touch the count. `resetPeriodicAndResolve` sets it to 0.
- The backoff uses `scalb(delay, count − 1)`, at most 18000000 ms. After attempt N the count is N + 1, so the delay is
  30 s × 2^N, as the plan says.
- `TestListenableWorkerBuilder` starts at 1, and `setRunAttemptCount` writes the field that goes into the worker's
  parameters. Both new `worker(...)` builders set it, and no new test builds a worker in another way.

### 4. Interaction with story U-074 (traced in the edited files)

| Site | Catch | Finding |
|------|-------|---------|
| P1, P3 | `MailException` in `doWork` | Helper after today's log line. The broad catch below still begins with `rethrowIfCancelled` |
| P2 | `MailException` in `fetchAndBackupItems` | The same. A `CancellationException` matches none of this function's catches and reaches the broad catch of `doWork` |
| P4 | `MailException` in `executeRestore` | Log, thread refresh, helper. The `IllegalStateException` catch below still begins with `rethrowIfCancelled` |

A run that ends by a cancellation reaches neither the cap line nor a failure. The one exception is a stop that surfaces as a
`MailException`, accepted by ruling 129, item 1. I found no hidden defect in it: WorkManager ignores that result.

### 5. Tests and injections (derived from the test text)

- **Red run on HEAD.** I derived the same 12 failing tests as the plan. Attempts 4 and 10 are refused; P2 and P4 at
  attempt 4 pass `assertGivenUp` and then fail on the missing `checkSettings` call; the four tests at attempt 64 get a plain
  retry, because `30L shl 64` is 30. The seven guards pass.
- **Injections.** I derived the failing sets of all 17 myself, among them M-C1, M-C2, M-1b, M-2b and M-R13. All equal the plan's.
  In particular: under M-1b, B2 and B6 keep passing because their exception comes from the append itself; under M-2b, R3 and
  R8 keep passing for the same reason; under M-C2 the U-067 loop test L2 keeps passing because it does not look at the result.
- **Coverage of the 19 tests.** Each fails under at least one injection. `…backsUp_attempt64` fails only under M-R13, so that
  addition is needed.
- **The changed test.** Only comment and setup change; the three assertions and the name are untouched. This fits
  REQ-MODERNIZATION-015 AC-13: nothing is added to or taken from the count for it. The count is 881 at HEAD and 900 with the
  new files.
- **Newer test tools.** The new tests use no Mockito and only Robolectric calls that the existing worker tests use. I found
  nothing in their text that depends on the older versions.

### 6. Tools and protocol (run, with block 4.0 as written and a stub for Gradle)

- `text start` on the start tree with the new test files already present reports only those three files; every anchor is
  right. `text end` on the fixed tree: 0 mismatches. `text start` on the fixed tree: 25. An empty folder: 48. All as stated.
- `cases RED`: the right set gives exit 0. An extra failure, a missing one, another reason, a class not run, an empty results
  folder and a missing results folder each give exit 1.
- Nine injections (M-R1, M-R2, M-R7, M-R9, M-R13, M-C1, M-C2, M-1b, M-2b) went through `clean`, edit, `tests`, `cases`, `back`. Each gave
  `clean=NO` while applied, `matches`, then `clean=yes`.
- **Restore.** It copies from pristine copies, so it is byte-exact. The files kept their CRLF working copies, the blobs were
  equal, and git listed exactly the story's three files. An empty porcelain line is not possible here, because the fix itself
  is uncommitted; the plan compares with the exact expected list instead, which is right.
- **Stale or missing files.** `tests` and `gate` delete the old results and the coverage report first, `cases` deletes its
  own outputs, `san` refuses a missing input, `clean` reports a missing file, and `back` fails without its copy. I found no
  check that passes on a stale or absent file.

### 7. Coverage expectations

They are stated per production file, and none of the helper's calls always throws. The coverage filter in `app/build.gradle`
does not exclude the helper. For a different class name see O-1.

### 8. Standing rows

All present: D11 (an accepted re-download is no stop, a verification failure is), D3 (`IDLE` is not a build in progress), D12
(lock file: one repeat, a second time is a stop). Every Gradle call goes through `gate` or `tests`, which write their own
`exit=` line, and block 4.0 unsets `MSYS_NO_PATHCONV`. No step calls `diff`, `cmp`, `unzip` or `zipinfo`.

### 9. Self-test rows run again

S1, S2, S3 and S6 in full. S4 for all 17 edits and blobs, and for nine of them the whole protocol. S8 in part (`LateVisibleSms*`
reaches Gradle unexpanded; `san` refuses a missing input). S10 except the stray file and the damaged `$RW`. S11 for the
retry and helper searches and the count. S12, and S13 for 2.9.1. Every result agrees with the table.

## Observations

| # | Where | Observation |
|---|-------|-------------|
| O-1 | I5 step 2, D5 | If the coverage report names the helper's class otherwise, the `grep` prints no line for it and nothing says what to do. The expected "at most 1 line missed" is then not shown, and the failing sets of M-R7 to M-R9 and M-R12 still prove that the code runs. The developer should treat a missing `WorkerRetryKt` line as a stop under D5 |
| O-2 | I5 step 1, D12 | A repeat after a lock-file failure adds an entry, so the two counts become 18 and 18 and the check for 17 stops falsely. Equal counts, and one conclusive entry for each of the 17 ids, are what matters |
| O-3 | Story file | The note of ruling 129, item 5 (built against contract version 5) was not in the story when I read it; the "Integration Contract References" still name v4. Ruling 129 is also not yet in the decision appendix, whose last record is 36. For the orchestrator, before the build |
| O-4 | D3 | If a start blob differs although all anchors hold, the injection blobs are no longer checked. The one-place edit and the failing set remain as checks, which is enough. An earlier story that touches a worker is best answered with new predicted blobs |
| O-5 | Section 1.1 | U-072 still has no plan, and U-071, U-072 and U-076 to U-078 are not `done`. Row D1 would stop the build today, as intended |
| O-6 | E-9, SC-2 | The section heading above the changed test (`BackupWorkerIntegrationTest.kt:166`, "early-return branch") stays wrong until U-084. Ruled; no effect on behaviour |

## Not checked

- That the Kotlin compiles, and every real Gradle, Robolectric and coverage result. The plan states the same limits.
- The rows of table 1.2 on process death, `UPDATE` and `REPLACE`, and WorkManager 2.12.0. I read only the 2.9.1 classes named above.
- The start tree after U-071, U-072 and U-076 to U-078; the plan's I0 checks it. Of their plans I searched only for the names
  of the three edited files.
- `jacoco_pkgs.py` and `jacoco_classes.py` on a new report; read only.
- Eight of the 17 injections (M-R3 to M-R6, M-R8, M-R10 to M-R12) through the whole protocol; only their edits, blobs and failing sets.

## Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| Plan, story U-081 | `sdlc/artifacts/build/sprints/sprint-025/U-081/plan.md` and the story file beside its folder | In full |
| CNTR-MODERNIZATION-004 v5 | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` | INV-3, Error Handling, K-3 (by search) |
| REQ-MODERNIZATION-015 | `sdlc/artifacts/requirements/modernization/` | AC-13 |
| Workers and helpers at HEAD | `service/BackupWorker.kt`, `service/WorkerCancellation.kt` (full); `service/RestoreWorker.kt`, `service/WorkerForeground.kt` (nearly full) | The change and its neighbours |
| Tests at HEAD | `LateVisibleSmsFixtures.kt`, `BackupWorkerCancelledRunTest.kt`, `BackupWorkerLoopCancellationTest.kt`; parts of `BackupWorkerTest.kt`, `RestoreWorkerTest.kt`, `BackupWorkerIntegrationTest.kt`, `RestoreWorkerIntegrationTest.kt`, `RestoreWorkerCheckpointTest.kt` | Failing sets |
| Build file at HEAD | `app/build.gradle` | Coverage filter and floor |
| WorkManager 2.9.1, work-testing 2.9.1 | local Gradle cache | Section 3 |
| Tools | `sanitize.py`, `junit_totals.py`, `jacoco_pkgs.py`, `jacoco_classes.py` | Read; `sanitize.py` also run |

BUG-030 and DES-MODERNIZATION-005 were not opened for this review; their content was taken from the story and the plan.

## Phase Completion Report
---
story_id: "U-081"
phase: "plan-gate/plan-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-081/plan-review.md"
errors: []
notes: "No blockers, six observations. All edits, blobs and 17 injection edits reproduced; all failing sets derived independently and equal; nine injections run through the protocol with a stub for Gradle. Nothing was built."
---
