---
artifact_type: review-code
story_id: "U-074"
verdict: "PASS"
agent: "Code Reviewer"
timestamp: "2026-12-23T00:58:50Z"
blockers: 0
warnings: 2
---

# Code Review: U-074

Reviewed: commit `fa01fd7a` against its start `127482b9` (`app/` only). Line numbers are at `fa01fd7a`; production files are
in `app/src/main/java/com/zegoggles/smssync/service/` unless a path is given.

## Review Summary

The fix is correct: the state of the run's own job decides, all six catches begin with the helper, and every cleanup still
runs, because it sits in `finally` blocks that the new throw passes through. No Critical, High or Medium finding.

| Aspect | Status |
|--------|--------|
| Contract compliance (CNTR-MODERNIZATION-004 `:323`, `:331`, "Cancellation is terminal, not failure") | Met by the worker's own report |
| Test coverage | 19 new tests; 18 fail under at least one injection; the 19th is a control (I-1) |
| Code quality | Good; two Low findings, neither blocking |

## Verdict: PASS

Critical 0, High 0, Medium 0, Low 2, Info 5.

**Basis.** Read by me: the full diff, both workers, the helper, the collector, `WorkerForeground.kt`, `MainViewModel.kt`,
the mail transport, all new tests, and the recorded red run, failing sets and gate results. Spot-checked with `javap` in the
cached WorkManager 2.9.1: `WorkerWrapper.interrupt`, `CancelWorkRunnable`, `WorkProgressUpdater$1`, `CoroutineWorker`.
Not run: Gradle, tests, device. The 2.12.0 statements are the plan's; I did not re-read those sources.

## Findings

### Blockers

None.

### Warnings

- **L-1 (Low, older than this story): the cursors of the backup's token-refresh retry are never closed.**
  `BackupWorker.kt:478-483`. `handleAuthError` fetches `retryCursors` and passes them to `backupCursors`, which does not close
  cursors; the `finally` at `:291-293` closes only the first `cursors`. Scenario: the server answers 400 to an expired token,
  the token is refreshed, the retry opens new cursors, and they stay open until garbage collection, whether the retry
  succeeds, fails or is cancelled. This story neither causes nor worsens it, but it is the one cleanup that a
  cancelled run misses. Fix: wrap the use in `try { ... } finally { retryCursors.close() }`, as a small bug of its own.
  — Classification: defer-justified — outside this story's one-statement-per-catch scope (AC-17), and the fix changes resource handling, so it needs a test.
- **L-2 (Low): the helper's KDoc claims more than the code does.** `WorkerCancellation.kt:25-30` says it is "the first
  statement of each broad catch on a worker's run path" and that a cancelled run "ends cancelled, whatever was thrown".
  Two exceptions exist: `WorkerForeground.kt:47` is a broad catch on that path with its own rethrow, and the typed catches
  (`MailException` and others) never call the helper, so a `MailException` during a cancel still returns `Result.retry()`.
  Scenario: a reader trusts the KDoc and looks for a "run cancelled" line that a stop met by a mail error never writes. Fix:
  say "of the broad catches inside the workers' `try` blocks" and add "typed catches map as before (AC-9)".
  — Classification: defer-justified — the standard's stale-comment type covers only references to names that no longer exist, not wording about behaviour.

### Observations

- **I-1 (Info): 18 of the 19 tests fail under an injection, not all 19.** The control B0
  (`doWork_notCancelled_backsUpEveryRow_noWarningOrErrorLine_control`, `BackupWorkerCancelledRunTest.kt:64`) passes in all 23
  runs. That is right for a control: a successful run never enters a catch. It supports the "no warning" assertions of B1 and B2.
  — Classification: defer-justified — no change needed; recorded so the count is not overstated.
- **I-2 (Info): the unreachable last line can be avoided.** `WorkerCancellation.kt:46-54` tests `isActive`, then calls
  `ensureActive()` only to throw. This shape has no dead return and no second state check:

  ```kotlin
  try {
      currentCoroutineContext().ensureActive()
  } catch (cancelled: CancellationException) {
      if (e !is CancellationException) Log.w(tag, "...", e)
      if (logCancel) Log.i(tag, "$site: run cancelled")
      throw if (e is CancellationException) e else cancelled
  }
  ```
  — Classification: defer-justified — style only; the present code is correct, and a change would mean repeating injections M-C6, M-C7 and M-C9 to M-C11.
- **I-3 (Info): a cancelled restore can still write an error line through a typed catch.** `RestoreWorker.kt:268-272` writes
  `RestoreWorker: MailException` at error level when the connection fails during a stop. `K9MailTransport.java:307-316` likewise
  writes an error when one message's import fails. Ruled in AC-9 and documented in plan 2.4 (a).
  — Classification: defer-justified — ruled behaviour; anyone reading a device log should use plan 2.4's `stopped` check.
- **I-4 (Info): no test cancels a worker while it is really suspended.** The job's cancel is real in every test, but the
  throwing cases are simulated by a fake, because `setProgress` completes at once in the harness. B1, R1 and C1 use the real
  `ensureActive()` check. The gap is small: the helper reads only the job's state, which is the same either way.
  — Classification: defer-justified — needs the WorkManager-level test already handed to U-073 (H-2).
- **I-5 (Info): one test comment is now wrong.** The KDoc of `executeRestoreWithValues_cancelledBeforeFirstPass_insertsNothing` in
  `RestoreWorkerCheckpointTest.kt` says the catch turns the cancellation into a `Result`. Known as SC-3.
  — Classification: defer-justified — AC-11 forbids editing that test in this story.

## Answers to the Review Questions

### 1. The helper's test for "this run was cancelled"

It returns if the job of the calling coroutine is active (`:47`); the exception's type only selects what is logged and which
exception is thrown.

| Case | What the code does | Right? |
|------|--------------------|--------|
| (a) Job cancelled, `CancellationException` caught | Rethrows it; one info line from `doWork` | Yes (AC-1 to AC-3) |
| (b) Job cancelled, another exception reaches a broad catch | One warning with the exception, then the job's own `CancellationException` | Yes (AC-4) |
| (b) Job cancelled, a typed exception (`MailException`, also one wrapping `IOException` or `InterruptedException`) | The typed catch returns `retry` or a failure as before; WorkManager drops it | Yes, as ruled (AC-9); see I-3 |
| (c) `CancellationException` with the job active | Returns; handled as a failure, as before | Yes (AC-5); WorkManager would also record a failure |

- **Sites for (c):** none in the workers or what they call. There is no `withTimeout`, `async`, `runBlocking`, `withContext` or
  `coroutineScope` in `app/src/main`. The one future on the path, `TokenRefresher.java:86-92`, reports a cancel as an
  `AccountsException`, which becomes a `TokenRefreshException`.
- **(d) Blocking calls:** WorkManager 2.9.1 cancels the worker's future and does not interrupt the thread. A cancelled run stops
  at the next loop check (`BackupWorker.kt:344`, `RestoreWorker.kt:313`, `:402`) or at a `setProgress` that suspends, so after
  the mail or provider call in progress. The longest waits are the restore's message listing and the folder-open retry after
  a CREATE (about 23 s of delays). After a 400 answer, the token refresh and a new login also run first. All as before; no
  catch in between behaves differently.
- **Remaining window:** during a REPLACE on 2.9.1, `setProgress` can fail with a real `IllegalStateException` before the job is
  cancelled, and the old error line appears. I confirmed the exception in the bytecode. A user cancel does not trigger it:
  the record still exists, so the library only logs that it ignored the progress. Documented in plan 2.4.

### 2. Every catch that can receive a cancellation (IC-1)

My own search of `app/src/main` agrees with plan 2.3; no catch was missed. `WorkerForeground.kt:47-48` rethrows a cancellation
first and is unchanged; both its calls are before the workers' `try` blocks. `BackupItemsFetcher.java:99` closes its cursor and
rethrows. The broad catches in `BackupCursors.java`, `K9MailTransport.java`, `BackupImapStore.java` and
`EncryptedPrefsSecretStore.java` surround blocking calls only.

| Site | Skipped when the helper throws | Cleanup that still runs |
|------|--------------------------------|-------------------------|
| `BackupWorker.kt:173` `doWork` | Error line, `Result.failure` | Already done: `closeFolders` `:393-396`, `cursors?.close()` `:291-293` (but see L-1) |
| `RestoreWorker.kt:199` `doWork` | Error line, `Result.failure` | Already done in `executeRestore` |
| `RestoreWorker.kt:274` `executeRestore` | Error line, `Result.failure` | `closeFolders` in the `finally` `:277-280` |
| `RestoreWorker.kt:351` `runImapRestoreLoop` | Error line, `Result.failure` | The caller's `finally`, as above |
| `RestoreWorker.kt:437` `executeRestoreWithValues` | Error line, `Result.failure` | None needed; test-facing, no transport |

No old catch did any cleanup or reset any state, so nothing was lost. The thread refresh was skipped before and still is (SC-1).

### 3. State after a cancelled run

- **Status screen:** it follows WorkManager's record, not the worker's result (`MainViewModel.kt:245-268`, `:285-305`). A user
  cancel shows "Canceled", as before. `CancelWorkRunnable` sets CANCELLED before it stops the worker, so the worker's throw cannot change it.
- **System stop:** the work returns to ENQUEUED, which the screen does not map. A visible manual run keeps its last progress
  until the next start; an automatic run shows nothing. Unchanged by this story.
- **Locks and notification:** the workers hold no lock of their own; WorkManager removes the notification with the work.
- **Backup record and watermark:** written together, only after a confirmed append (`BackupWorker.kt:434-443`), so never half-written.
- **Restore checkpoint:** kept on purpose so that the restore can resume. Its write does not suspend, so a cancel cannot fall
  between an insert and its checkpoint.

### 4. The log lines

- A cancelled run writes one info line without a stack trace. B1, B2 and R1 to R4 also assert no warning and no error.
- A real exception during a cancel adds one warning with its throwable, as AC-4 requires. It carries what the old error line
  carried; the new texts contain only site names.
- The collector's warning is gone for a normal finish (K1, red at the start) and kept for a real error (K2).

### 5. Retry cap and attempt count

The code matches plan 2.7 item 8. The cap check (`BackupWorker.kt:133-142`, `RestoreWorker.kt:151-158`) is untouched and
outside the `try`. The library ignored a stopped worker's result before as well, so the next attempt is the same as before.

### 6. Tests

- **Red run:** exactly the 10 planned tests failed on the old code, nine because a `Result` was returned and K1 because of the warning.
- **Injections:** each of the 22 has a run whose failing set equals the expected one. The first M-C2 run was spoiled by a
  Robolectric lock-file error and was repeated (ruling 118).
- **Simulated cases:** a rule on the exception's type would fail B5, B6, R7 and R8 (M-C6), so the tests do separate (b) and (c).
- **Not covered:** cursor closing on a cancelled run (AC-10 allows a recorded reading; I read it too), and the state
  WorkManager records (IC-3, handed to U-073).
- **`WorkerLogs.kt`:** fine. `internal`, and its one filter removes only the credential migration's background warning.

### 7. Coverage (ruling 120)

The explanation is sound. JaCoCo marks code as run only at a probe placed after it. Line 53 always throws when it is reached, so
the probe that follows is never hit. M-C11 deletes line 53 and B6 and R8 then fail, which proves it runs. I-2 gives a shape without the dead line.

### 8. Scope and quality

Exactly the nine expected files under `app/`; 0 removed test lines; no build file changed; `@Test` count 864 at the commit
(845 + 19). Six one-line additions, no signature change. Names and idiom fit the package.

## Checklists

**Patterns:** existing patterns followed; error handling appropriate; new behaviour tested; no hardcoded configurable value; no unnecessary complexity.

**Integration:** the helper is reached from both `doWork` functions (started by WorkManager) and from `collect` (called at
`MainViewModel.kt:324`, `:332`). No registry, constructor or caller changed. `executeRestoreWithValues` stays test-facing.

**Regression check:** not applicable; nothing was replaced or deleted.

**Contract verification:** no interface, field or event changed.

**Runtime claims:** the inventory is present and says none is claimed; the log states that WorkManager's recorded state is not
shown at unit level. The criteria are unit-level, so no entry is missing. UNVERIFIED (escape-hatch) claims: none.

## Phase Completion Report
---
story_id: "U-074"
phase: "code-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-074/review-code.md"
story_status: "in-progress"
current_build_phase: "security-review"
blockers: 0
warnings: 2
errors: []
notes: "0 Critical, 0 High, 0 Medium, 2 Low, 5 Info. L-1 is older than this story and needs a bug of its own."
---
