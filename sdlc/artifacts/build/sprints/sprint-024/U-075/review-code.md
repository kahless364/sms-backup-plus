---
artifact_type: review-code
story_id: "U-075"
verdict: "PASS"
agent: "Code Reviewer"
timestamp: "2026-12-22T23:04:02Z"
blockers: 0
warnings: 2
---

# Code Review: U-075

Verdict: PASS

Reviewed: commit `e38da720` (story start `806b0f99`), read with `git show`. This was a read-only review: no Gradle, test or device command was run. Test and gate results are read from the developer's evidence, not reproduced. Three things were checked independently:

- the bytecode of WorkManager 2.9.1's foreground-request path (`javap` on the cached library);
- the authoritative test count at the commit (845);
- the legacy service's promotion rule (`4b966da2^`).

## Review Summary

| Aspect | Status |
|--------|--------|
| The helper | Correct. It absorbs only the refusal; a cancellation and everything else propagate |
| Class loading below API 31 | Sound in debug and release by bytecode; not observed on a device |
| The two workers | Correct and minimal |
| Contract and design compliance | Conforms: CNTR-MODERNIZATION-004 Rule 8, DES-MODERNIZATION-005 `:130-132`, DES-MODERNIZATION-014 row 16-1 (already describes the new behaviour) |
| Test coverage | Strong. The `SDK_INT` guard has no test that detects its removal (L-1) |
| Code quality | Good. One comment states the legacy behaviour wrongly (L-2) |
| Scope | Exactly the five expected files |

| Critical | High | Medium | Low | Info |
|---|---|---|---|---|
| 0 | 0 | 0 | 2 | 6 |

## Verdict: PASS

There is no Critical or High finding, and no unmet criterion within code review's reach. AC-12 (the device check) is open and UNVERIFIED. This PASS does not cover it.

## Findings

Line numbers are at the commit. Short names: `Helper` = `service/WorkerForeground.kt`, `BackupTest` = `BackupWorkerForegroundTest.kt`.

### Blockers

None.

### Warnings

**L-1 (Low): no test detects removal of the `SDK_INT` guard, and the API 24 test's comments claim more than it proves.** `BackupTest:48-49`, `:477-481`; guard at `Helper:49`

- Injection M-X1 removed the guard and all 18 cases still passed, `manual_atApi24_...` included.
- On the JVM, `instanceof` on a non-null object must resolve the class. The refusal's class was therefore found somewhere in the "SDK 24" run. Where it came from was not traced; the compile SDK's stubs on the test classpath are a likely source.
- So the comments that place the test "in a sandbox where those classes do not exist" are contradicted by this story's own evidence. The test proves only that the helper runs at SDK 24 and rethrows an ordinary `IllegalStateException`.
- **Why it matters:** a later reader may trust this test to protect API 24 to 30. The protection rests on reading `Helper:49` and on the dex checks. The implementation log says so; the test does not.
- **Fix:** in a later story, reword both comments to say what is proven and cite M-X1. No production change.
- Classification: defer-justified — the correction rewrites what a comment claims about runtime behaviour, which is outside the closed allowlist, and the log already records the limit.

**L-2 (Low): the comment "as the legacy SmsBackupService did" is wrong for Skip.** `BackupWorker.kt:119-120`

- The comment says `MANUAL` and `SKIP` ask for the foreground "as the legacy SmsBackupService did". The legacy service promoted only `MANUAL` (`SmsBackupService.java:387-388` at `4b966da2^`).
- Skip asks because it is user-started and the code before this story promoted it (ruling 66; BUG-029, option (c)). The behaviour is right; only the stated reason is wrong.
- **Why it matters:** BUG-029 itself came from a wrong reason written down in story U-049 and then followed.
- **Fix:** for example, "(MANUAL, as in the legacy SmsBackupService, and SKIP) asks for the foreground".
- Classification: defer-justified — the comment names no dangling symbol, so it does not meet the allowlist's stale-comment definition.

### Observations

**I-1 (Info): "never loaded or verified" is too strong.** `Helper:57-61`

- The `SDK_INT` test does stop the holder being loaded or initialised at run time. Ahead-of-time verification at install can still visit every class in the dex, the holder included (recalled ART behaviour, not verified here). The plan's own step (vi) expects a possible soft verification message that names only the holder.
- The design still works: any such failure is confined to the holder, and the helper's class carries no API 31 reference.
- Fix: "never loaded or run".
- Classification: defer-justified — a semantic comment change that rests on recalled platform behaviour, with no effect on the code.

**I-2 (Info): row D25, the release build, is acceptable. Record a different reason for "not run".** `evidence/I6-release.txt`

- What the evidence shows:
  - The caller (`h3.r`) does not name the API 31 class (`caller-lines=0`).
  - The holder (`h3.h`) calls the synthetic outline (`h3.g`), which holds the type check. Only the holder names the outline.
  - R8 also added a synthetic class under the framework class's own name. Its static initialiser creates a `NoClassDefFoundError`.
- Recalled, not verified: this is R8's API-model outlining and stubbing, its mechanism for references to classes newer than `minSdk`. On newer Android versions the framework's real class wins over the stub, because the boot class loader is asked first.
- **Assessment:** this is stronger than the planned state. The reference sits one class further from the caller, behind the same guard. The plan expected `holder-lines=1` because it did not foresee outlining in the release build.
- **Settings:** `-dontoptimize` (`app/proguard-rules.pro:57`) did not prevent the outlining, as the dex shows. No keep rule or other R8 setting in the project names these classes, and none is needed: nothing reaches the helper by reflection.
- **Step (vi):** row D25 lets the orchestrator record why the step cannot run, so "not run" is allowed. "The release APK is unsigned" is a weak reason alone, because an APK can be signed with a debug key for a local test. The better reason is the dex evidence above. Record both, and keep the ART claim as unverified.
- Classification: defer-justified — a wording recommendation for the orchestrator's record; no code is affected.

**I-3 (Info): known stale comments, for a later story.** `BackupWorkerIntegrationTest.kt:40`, `:76`; `BackupWorker.kt:529`

- `:40` says "Foreground notification setup (always runs in doWork)". That is now true only for user-started runs. `:76` is partly stale for the same reason.
- The KDoc of `createBackupForegroundInfo()` ("used by setForeground() at the start of doWork()") has the same limit, and the call now goes through the helper.
- Classification: defer-justified — AC-8 forbids editing existing tests and lines outside `doWork()` in this story, and the log lists all three.

**I-4 (Info): a cancellation that arrives while the request is suspended has no test.** `BackupTest:419`, `RestoreWorkerForegroundTest.kt:110`

- Both cancellation tests throw from the updater call itself. In production the usual case is a job cancelled while `setForeground` waits on its future.
- By reading, that case is correct. Cancelling the suspended continuation throws a `CancellationException`, and `Helper:48` rethrows it.
- Deleting `Helper:48` is undetectable, because `:53` would rethrow anyway. The story states this in advance.
- Fix: story U-074 can add the case cheaply with `PendingFutureForegroundUpdater`, together with the race "refusal arrives after cancellation" already handed to it.
- Classification: defer-justified — the plan declined this test with a reason, and U-074 owns cancellation behaviour.

**I-5 (Info): a second kind of background refusal would stay loud, as ruled.** `Helper:47-53`

- After an accepted start, WorkManager's task also calls `Context.startService` (`WorkForegroundUpdater$1`, offset 96), and any exception from it reaches the worker the same way.
- If Android refused that second call, the exception would be `BackgroundServiceStartNotAllowedException` on API 31 and later, or a plain `IllegalStateException` on API 26 to 30 (recalled, not verified). The helper would rethrow it and the run would fail.
- This looks unlikely: the call directly follows an accepted foreground start, made while the job is running. A refused start never reaches it. The observed defect came from the first call.
- Fix: none now. Ruling 60 fixes the caught set. If a device log ever shows this exception, this is where it comes from.
- Classification: defer-justified — the caught set is a binding ruling, and the case has not been observed.

**I-6 (Info): the Runtime Claims inventory has one entry, and it is UNVERIFIED.** `implementation-log.md`, "Runtime Claims"

- The claim that an automatic backup started off screen succeeds on Android 16 uses the escape hatch. I accept it. It names what is missing (an emulator and the configured mail account), the story reserves every device step for the orchestrator, and the log states what the narrower unit tests do and do not show.
- Class loading on real ART below API 31 is disclosed under "Unverified", not in the inventory. The manual, boot and refusal-count steps are covered there only by "AC-12 (all device steps)". I treat AC-12 as declared, so this is not an under-declaration.
- Fix: QA should carry all of these as unverified until AC-12 has run.
- Classification: defer-justified — the disclosure is present in the log, and only the device check can close it.

## Answers to the Review Questions

### 1. The helper

- **Order.** `java.util.concurrent.CancellationException` enters the `IllegalStateException` catch and is rethrown as the first statement (`Helper:48`). Both workers call the helper outside their `try`, so a cancellation leaves `doWork()` without reaching the broad catch that U-074 will change.
- **What is absorbed.** Only `ForegroundServiceStartNotAllowedException`, and only from API 31.
- **What stays loud.** The two Android 14 type exceptions are siblings of the refusal, and the parent is not tested. `SecurityException` and every `Error` never enter the catch. WorkManager's own `IllegalStateException` is rethrown.
- **Delivery.** I read this in the 2.9.1 bytecode, and it confirms the plan's three shapes:
  - a throw from the updater leaves `setForeground` unchanged;
  - an already-failed future has its `ExecutionException` unwrapped;
  - a pending future resumes the coroutine with the cause.

  No path delivers the refusal wrapped.
- **The warning.** One line per run, with the site and the exception's class name. No throwable is attached, and no content, address or account name appears. The class name is a framework name, so R8 does not rename it.

### 2. Class loading

Sound. In the debug dex the holder is the only app class that names the type. For the release build see I-2.

### 3. The two workers

- **Classification of runs.** `inferBackupType()` reads only tags. A run with no type tag, an unrecognised tag or the tag `UNKNOWN` becomes `BROADCAST_INTENT`, which is automatic, so it does not ask. Each scheduler method adds exactly one type tag.
- **Who starts what.** `scheduleManual` and `scheduleRestore` are called only from `MainViewModel` (`:143`, `:179`), so "always started from the screen" holds.
- **Dependence on the foreground.** Nothing else in `doWork()` depends on it. The workers post no other notification, `setProgress` uses a separate updater, and results do not read the helper's return value. The status screen already hides progress of automatic types (`StatusPreference.java:234`).
- **Minimal edits.** Every changed line is inside the first statements of `doWork()`. U-070's regions, U-067's cancellation check (`BackupWorker.kt:343`) and all catches are untouched.
- **Mutation anchors.** The texts of M-L11, M-L20 and M-L22 each occur exactly once.

### 4. Behaviour changes

The code does what plan section 2.6 says:

- Automatic runs never enter WorkManager's foreground map, so the system's job limits and stops now apply to them.
- A stopped run still reaches the broad catch (`BackupWorker.kt:172-175`) until U-074.
- Run size is still taken from `maxItemsPerSync`, unchanged.
- The backoff cap (`:134-142`) is unchanged. Off-screen automatic runs can now reach it, because they no longer fail before it.

### 5. Tests

- **Red run.** The 11 pass / 7 fail split follows from the old code: the refusal escaped `doWork()` in six tests, and the updater was called once for `INCOMING` in the seventh. The 11 that passed are characterisation tests by design. None of the seven can pass with the fix removed.
- **Injections.** The eight counted failing sets agree with what the test code would do. M-F2 and M-F3 show that widening the catch is detected in both workers.
- **The third delivery shape** (`BackupTest:303`) is honest about the branch that matters: `doWork()` is shown to be suspended before the future fails. It differs from production in two ways that do not change that branch. The future is Guava's, not WorkManager's own class, and it fails on the test's thread, not on WorkManager's task thread.
- **SDK 35.** Appropriate. It is the target SDK and contains all five exception classes.
- **Criteria without a test.** AC-7 rests on reading, as the story intends, and my reading of `MainViewModel.kt:198-268` agrees with it. AC-12 needs the device.

### 6. Code quality

Names are clear, the Kotlin fits the surrounding files, and there is no dead code. The helper's Boolean result is unused by both callers; the story fixes that signature. Comment issues are L-1, L-2, I-1 and I-3.

### 7. Scope

`git show --stat e38da720 -- app` lists the two workers, the helper and the two new test files. No existing test, `app/build.gradle`, manifest or `gradle/` file changed. The count at the commit is 845 (827 + 18).

## Patterns Verified

- [x] Follows existing code patterns
- [x] Error handling is appropriate
- [x] Tests cover new functionality (limit: L-1)
- [x] No hardcoded values that should be configurable
- [x] No unnecessary complexity

## Integration Verified

- [x] Reachable from production: `MainViewModel` to `WorkManagerScheduler` to WorkManager to `doWork()` to the helper
- [x] Registries and dispatch maps: not applicable (a directly called function)
- [x] Signatures match at both call sites (`BackupWorker.kt:127`, `RestoreWorker.kt:148`); one `setForeground(` call remains (`Helper:45`)
- [x] No unreachable code introduced
- [x] Integration path documented in the implementation log

## Regression Check

- [x] Capabilities Inventory present
- [x] Every RETAINED item found at its cited place
- [x] The one INTENTIONALLY REMOVED item (foreground request for automatic backups) cites AC-3 and ruling 60
- [x] No capability missing from the inventory

## Contract Verification

- [x] No interface, field or event changed. Tags, progress keys and result reasons are as before, so `MainViewModel` and `StatusPreference` need no update
- [x] CNTR-MODERNIZATION-004 Rule 8 holds: manual semantics are kept and scheduling is untouched

## Runtime Claims Verified

- [x] Inventory read: one entry, resolved by escape hatch and accepted (I-6)
- [x] No embedded probe exists, so none needed an adequacy check
- [x] No probe wrote into `../amp`
- **UNVERIFIED:** an automatic backup started off screen succeeds on Android 16 (AC-12)
- **UNVERIFIED:** the other AC-12 steps (manual with notification, boot backup, no refusal off screen)
- **UNVERIFIED:** class loading on real ART below API 31, debug and release

## Phase Completion Report
---
story_id: "U-075"
phase: "code-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-024/U-075/review-code.md"
story_status: "review"
current_build_phase: "security-review"
blockers: 0
warnings: 2
errors: []
notes: "0 Critical, 0 High, 0 Medium, 2 Low, 6 Info; all defer-justified. Row D25 accepted on the dex evidence (I-2). AC-12 and class loading on ART below API 31 remain UNVERIFIED."
---
