---
artifact_type: implementation-log
story_id: "U-075"
verdict: "PASS"
agent: "Developer"
timestamp: "2026-12-22T22:59:00Z"
files_changed: 2
files_created: 61
tests_added: 18
tests_passing: 18
---

# Implementation Log: U-075

## Summary

Plan steps I0 to I7 (with Amendment A1's I3a) are done. Automatic backups no longer ask for the foreground; a manual
backup, Skip or restore still does, and a refused start now logs one warning and continues (BUG-029). Final gate: 845
tests, 0 failures, 2 skipped, all coverage floors met. Not done: AC-12, the emulator check (orchestrator).

Two points for the orchestrator before the device check: rows **D25** (release dex) and **D16 (b)** (line totals),
below. Neither is a stop.

Story: `sdlc/artifacts/build/sprints/sprint-024/U-075-automatic-backup-runs-when-the-app-is-off-screen.md`.
Plan: `sdlc/artifacts/build/sprints/sprint-024/U-075/plan.md` (iteration 2, Amendment A1).

## History of stops

| Session | Row | What happened | Resolution |
|---------|-----|---------------|------------|
| 1 | D34 | `jps` listed a Gradle daemon (PID 32432) at I0; no Gradle call made. Its log showed one build, finished, idle since 21:05:54Z | Ruling 96 (2026-12-22): D34 means a build in progress, not an idle daemon. The process stayed listed after `./gradlew --stop` because it is a Gradle 9.6.1 daemon (this wrapper is 9.5.1); left alone |
| 2 | D14 | Green run 14 pass, 4 fail (F1, F3, F6, R2 at "the starting line"): the plan's test text expected `attempt=0`, the test builder's default is 1 (read with `javap -c`) | Plan Amendment A1: `.setRunAttemptCount(0)` in both builders; red run repeated, then green (I3a) |

**Ruling 100 (orchestrator, 2026-12-22):** `unzip` and `zipinfo` are gone from this machine (Git for Windows was
replaced; no security-agent event). `diff` and `cmp` came back with the same update; they were not called.

## For the story's Implementation Notes

- **Start and counts.** `START` = `806b0f99daf4d9f0eb697904f5b77053ac04e8b5`; `C0` = 827 at that commit. End count 845
  (working-tree form with `--untracked`) = `C0 + 18`. Gradle: `T0` = 827 to 845, failures 0, errors 0, skipped `S0` = 2
  to 2. The added tests are the 18 of plan 5.1 (13 in `BackupWorkerForegroundTest.kt`, 5 in
  `RestoreWorkerForegroundTest.kt`); none deleted or changed. U-069's and U-070's tests are inside `C0`.
- **P-1.** Refusal level **35** (no fallback needed), run offline from the local Maven cache; the cache listing was equal
  after the I2, G0, I3 and I6 runs.
- **P-2 / AC-7** (recorded reading, copied from plan 2.5; the stop condition did not occur):
  1. The run continues and its result is applied; `Processor.onExecuted` removes the work from the foreground map, so it
     cannot stay `RUNNING` after `doWork` returns.
  2. No progress notification is shown for it: the refusal is thrown in `startForeground` before the notification is
     posted.
  3. Its progress still reaches the status screen (`setProgress` is independent of the foreground; `MANUAL` and `SKIP`
     are not background types in `StatusPreference`).
  4. WorkManager keeps the work in its foreground map until it ends, so a system stop is ignored; a user's cancel still
     stops it.
  5. **Not verified** (BUG-029 Not verified 5): what the platform does with the process if JobScheduler stops the job
     while such a run goes on, and how WorkManager 2.9.1 recovers a `RUNNING` spec after a process death. The watermark
     and the restore checkpoint make either case lossless.
- **P-3.** U-070's fixtures and anchors were built exactly as planned (`oldtext_check.py start`, 0 mismatches). U-070's
  recorded mutation sets (B10, B12, B13; B17, B23; S3) equal the planned values.
- **Red at Start** (I2, repeated with the amended tests in I3a, identical): 11 pass, 7 fail. F1, F3, F4, F5, F7, R2:
  `android.app.ForegroundServiceStartNotAllowedException: test`. F6: "INCOMING: foreground requests, expected: 0 but
  was: 1".
- **IC-2, for U-074's IC-1:** `WorkerForeground.kt:47` `} catch (e: IllegalStateException) {` is **left on purpose**: its
  first statement rethrows a `CancellationException` (`:48`); it continues only on
  `ForegroundServiceStartNotAllowedException` from API 31 (`:49-51`); everything else is rethrown (`:53`). The race "a
  refusal arrives after the job was cancelled" is U-074's to decide.
- **Stale comments** (not edited, AC-8): `BackupWorkerIntegrationTest.kt:40` and `:76`; the KDoc of
  `createBackupForegroundInfo()` (`BackupWorker.kt:529`) is now true for user-started runs only.
- **M-X1** (informational): without the `SDK_INT` test nothing failed; F13 still passed. So the class-loading proof on
  API 24 to 30 rests on the bytecode (dex check) and the optional device step (vi) (row D19).

## Files Modified

- `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` (plan 3.1; numstat `10 6`; blob
  `3f2f0c7678fab5a7ddf5d36581f2df32cd19a643`)
- `app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt` (plan 3.2; numstat `5 5`; blob
  `9be01b15210508393e750136ff127cc7eed3a968`)

## Files Created

- `app/src/main/java/com/zegoggles/smssync/service/WorkerForeground.kt` (blob
  `0782f85f1b3815790ac21c87b454fe1f972a34c1`)
- `app/src/test/java/com/zegoggles/smssync/service/BackupWorkerForegroundTest.kt` (blob
  `4eddf9226a10d3b311334e430eea5a08dbdb0fe0`)
- `app/src/test/java/com/zegoggles/smssync/service/RestoreWorkerForegroundTest.kt` (blob
  `9dfebdfcbd6b79c4ef2d79863dbe1507593b9537`)
- 58 files in this workspace: the list of plan 4.9.

## Test Results

| Step | Result |
|------|--------|
| G0 (I0) | `BUILD SUCCESSFUL in 4m 6s`, `exit=0`; 827 tests, 0 failures, 2 skipped |
| I1 | blobs as the iteration-2 text; 13 and 5 `@Test`; `main` clean |
| I2 | 18 cases: 11 pass, 7 fail, as planned |
| I3 | every static check as planned; green run failed (row D14, above) |
| I3a | amended blobs; workers back to start blobs `ba667c43…`, `dc84c4f5…`, helper absent; red 11/7 with cases and messages equal to I2; restore proven (3 `OK`, blobs, numstat, porcelain); green 18/18 |
| I4 | pristine copies; `SB` `af36208f…`, `SR` `e79f58ab…`, `SF` `6b652403…`; `PROD_DIFF` `8a4668563bd8643ebbcd12bb0f53c3bf6b8f6d24` |
| I5 | 12 injections, one at a time, each restored and proven (below) |
| G-F (I6) | `BUILD SUCCESSFUL in 4m 19s`, `exit=0`; 845 tests, 0 failures, 0 errors, 2 skipped; 18/18 new cases pass |

**I5** (`evidence/mutation-log.md`; 12 `APPLYING`, 12 `restored`):

| Id | Failed (= expected) | Cases run |
|----|---------------------|-----------|
| M-F1a | F1, F3, F4, F5 | 18 |
| M-F1b | R2 | 18 |
| M-F2 | F9, F10, F12, F13, R3, R4, R5 | 18 |
| M-F3 | F10, R4 | 18 |
| M-F4 | F6, F7 | 18 |
| M-F5 | F1, F3, F4, F5, F8 to F13 | 18 |
| M-F6 | F1, F3, F4, F5, R2 | 18 |
| M-F7 | R1 to R5 | 18 |
| M-X1 | none (informational) | 18 |
| M-L11 | B10, B12, B13 | 67 |
| M-L20 | B17, B23 | 67 |
| M-L22 | S3 | 67 |

**Coverage** (LINE, floor 70 %): `com.zegoggles.smssync.service` 1041/1203 (86.5 %) at G0, 1079/1239 (87.1 %) at G-F.
`WorkerForegroundKt` 9 covered, 0 missed; `ForegroundRefusal` 1 covered, 0 missed. No floor changed.

- **Row D16 (b):** the plan expected 10 and 2 lines; measured 9 and 1, all with 0 missed. Recorded; not a stop.

## Release and dex checks (`evidence/I6-release.txt`)

- APKs `app-release-unsigned.apk` and `app-debug.apk`. Mapping: `ForegroundRefusal -> h3.h`,
  `WorkerForegroundKt -> h3.r`.
- **Debug** (23 dex files): the only app class that names the refusal's type is `ForegroundRefusal`; the only other is
  the library's `SystemForegroundService$Api31Impl`.
- **Release** (1 dex file): **row D25**, `holder-lines=0` (plan: 1), `caller-lines=0`. The class that names the type is
  `h3.g`, mapped as `ForegroundRefusal$$ExternalSyntheticApiModelOutline0`: R8 outlined the `instance-of` from the holder
  into a synthetic class derived from it. Only `h3.h` (the holder) names `h3.g`; the caller `h3.r` names only `h3.h`. The
  other two lines are the library's `SystemForegroundService$e` and an R8 stub defined under the framework class's own
  name (`PUBLIC FINAL SYNTHETIC`; its static initialiser constructs `NoClassDefFoundError`).
- By plan row D25 the orchestrator then runs device step (vi) on the release build, or records why it cannot (the
  release APK is unsigned).

## Final checks (`evidence/I6-final-checks.txt`)

`oldtext_check.py fixed` 0 mismatches; blobs and hashes equal `HB HR HF` / `SB SR SF`; `app` porcelain exactly the five
paths; `git diff --name-only START -- app/src/main` lists the two workers (the helper is untracked until the commit);
tracked tests unchanged; no build file or `gradle/` change and no code commit since `START`; no uncommitted document of
others under design, requirements or change-records; one `setForeground(` call (`WorkerForeground.kt:45`), two helper
call sites; no `assumenosideeffects`; no `@Ignore` or `Assume`.

HEAD at the end is `9e9c700e`. Commits since `START` are documents only (U-075 Amendment A1, U-079, U-080, Records 29 and
30). Modified files under `sdlc/artifacts/` outside this workspace, and `sdlc/.skill-context.json`, are others' and were
left alone.

## Capabilities Inventory (the two modified `doWork()` methods)

| Capability | Status |
|------------|--------|
| Foreground request for user-started backup | RETAINED, `BackupWorker.kt:125-128` |
| Foreground request for automatic backup | INTENTIONALLY REMOVED (story AC-3, ruling 60) |
| Foreground request for restore | RETAINED, `RestoreWorker.kt:148` |
| Type inference | RETAINED, moved to `BackupWorker.kt:125` |
| Backoff cap, starting line, `try`, both catches | RETAINED (text unchanged; only the planned hunks) |
| Notification builders | RETAINED (no hunk in them) |

Integration path: `WorkManagerScheduler` to WorkManager to `BackupWorker.doWork` / `RestoreWorker.doWork` to
`setForegroundOrContinue` (`WorkerForeground.kt:39`). Contract adherence: the story lists no `integration_contracts`.

## Substitutions

- The tools (3.5), test files (3.4) and helper (3.3) were not retyped: a scratch script extracted each fenced block of
  the plan and wrote it with LF endings. Each blob check passed. A1's two test lines were made with the Edit tool.
- I6 step 4: `unzip` replaced by the Python `zipfile` line of ruling 100 (23 and 1 dex files).
- I5: the write-ahead and result entries were written by a scratch script, and the run, record, restore by `cp` and clean
  check of each injection were one shell call. Every injection was an Edit-tool change.

## Regression Results

The full suite passed with the fix (G-F). No existing test was edited.

## Runtime Claims

No claim is verified by a device or live probe here. The unit tests use a test `ForegroundUpdater` that throws the
refusal; that Android refuses the start off screen and that the run then succeeds is AC-12's subject (orchestrator).

- **Claim:** an automatic backup started while the app is off screen succeeds on Android 16.
- **Class:** timing/expiry
- **Escape-hatch justification:** it needs an emulator and the configured mail account; the developer may run no device
  or emulator command (story, plan section 11). UNVERIFIED until AC-12 is run.

## Unverified

AC-12 (all device steps); the class loading of the holder on a real ART below API 31; P-2 item 5.

## Hand-off

- Commit list: plan 4.9 (5 code files, 58 workspace files).
- APK for section 9: `app/build/outputs/apk/debug/app-debug.apk`, 6418331 bytes, `sha256`
  `95e01dd82c4cb017d99470f656d647f558e490260c2734c74480a5741f5a77b1`.
- No mutation entry lacks `restored`; no injection is in the tree.

## Phase Completion Report
---
story_id: "U-075"
phase: "implementation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-024/U-075/implementation-log.md"
story_status: "in-progress"
current_build_phase: "code-review"
files_changed:
  - "app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt"
  - "app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt"
  - "app/src/main/java/com/zegoggles/smssync/service/WorkerForeground.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/BackupWorkerForegroundTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/RestoreWorkerForegroundTest.kt"
tests_run: 845
tests_passed: 843
errors: []
---
