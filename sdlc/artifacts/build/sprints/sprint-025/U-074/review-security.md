---
artifact_type: review-security
story_id: "U-074"
verdict: "PASS"                    # PASS / FAIL
agent: "Security Reviewer"
timestamp: "2026-12-23T00:58:15Z"
blockers: 0
warnings: 1
---

# Security Review: U-074

## Review Summary

Reviewed commit `fa01fd7a` (start `127482b9`), read with `git show`, not from the working tree. The change adds one helper,
`rethrowIfCancelled`, as the first statement of five worker catches and of the cancel collector's catch. It opens no new
resource leak, does not change how a real error is handled while the run is active, and adds no sensitive data to the log.
There are no Critical, High or Medium findings. The one Low finding is older than this story and is not made worse by it.

Method: static reading of the committed code and of the committed evidence. No Gradle, build, test or device command was run.

## Verdict: PASS

Verdict: PASS

## Findings

### Blockers

Critical: none. High: none.

### Warnings

Medium: none.

#### Low

- **L-1 (older than this story, outside the commit): a second cross-app way to start a backup.**
  `app/src/main/java/com/zegoggles/smssync/activity/MainActivity.java:526-532` and `:554-557`. `MainActivity` is exported and
  `requestPermissionsIfNeeded()` (called at `:161`) passes the caller's `permissions` extra to `requestPermissions`. If the
  caller names a permission that is already granted, Android returns "granted" without a dialog and the result handler calls
  `startBackup(MANUAL)`. That path does not check the "3rd party integration" preference and shows no confirmation. It
  enqueues `MANUAL` with `REPLACE` and `Constraints.NONE`, so it can replace a running manual backup and can upload over mobile
  data. Limits: the activity comes to the front (the user sees it), the caller needs to be allowed to start activities, and the
  data goes only to the user's own mail account. Derived from the code; not run on a device. BUG-032 does not record it, and a
  search of `sdlc/artifacts/stories` for the extra or the method name found nothing. Recommendation: record it as a separate
  bug. — Classification: defer-justified — the code is not touched by this story, whose AC-17 limits the change to the catches.

### Info

- **I-1: a real exception during a cancel is now a warning, not an error.**
  `service/WorkerCancellation.kt:48-50`. A `SecurityException` in a restore, or any other non-mail exception, that arrives
  while the job is already cancelled is written once with its stack trace at warning level. Before, it was written at error
  level and returned in a failure result for a stopped run. This is the intended rule (AC-4). The same throwable was already
  logged, so no new data reaches the log.
- **I-2 (older): the retry cursors are never closed.** `service/BackupWorker.kt:478-483`. `retryCursors` in `handleAuthError`
  has no `close()` on any path, cancelled or not. The first cursors are closed at `:292`. This is a resource leak, not a data
  exposure.
- **I-3 (older, unchanged): what a cancelled restore leaves.** Conversation threads are not refreshed
  (`service/RestoreWorker.kt:333` is skipped), and `body*` temporary files with message content can stay in the app-private
  cache (`:640-644` runs only every 50 items, `:329-331`). The old path (caught at the loop, returned as failure) skipped the
  same two steps.
- **I-4: the library's handling of a stopped run is not verified at run time.** The plan (section 2.2) derives from library
  bytecode that WorkManager ignores what a stopped worker returns or throws. The implementation log discloses this as
  unverified (handed to U-073). Its `## Runtime Claims` section is prose, not the per-claim shape. No acceptance criterion of
  U-074 claims a `WorkInfo.State`, so this does not block.
- **I-5: denial of backup restates BUG-032 items 1 and 2** (see section 4 below).

## Answers to the review questions

### 1. What a cancelled run leaves behind

Line numbers are at the commit, under `app/src/main/java/com/zegoggles/smssync/service/`.

| Rethrow site | What still runs after it |
|---|---|
| `BackupWorker.kt:173` (`doWork`) | Outermost catch. Before it is reached, `backupCursors`' `finally` (`:393-396`, `closeFolders`) and `fetchAndBackupItems`' `finally` (`:291-293`, `cursors?.close()`) have run, where those frames were entered. |
| `RestoreWorker.kt:199` (`doWork`) | Outermost catch. `executeRestore`'s `finally` (`:277-280`, `closeFolders`) has run, where entered. |
| `RestoreWorker.kt:274` (`executeRestore`) | The `finally` of the same `try` (`:277-280`) runs. |
| `RestoreWorker.kt:351` (`runImapRestoreLoop`) | No local resource. The caller's `finally` (`:277-280`) runs. |
| `RestoreWorker.kt:437` (`executeRestoreWithValues`) | Test-facing path; it opens no transport. |

In the token-refresh retry, the inner `executeRestore` or `backupCursors` closes the new transport in its own `finally`, and
the outer frame closes the first one. `CancellationException` is a subclass of `IllegalStateException`, and none of the typed
catches between the sites takes it.

- **IMAP connection and session:** folders are closed on every cancelled path through `closeFolders()`, which does not throw
  and does not suspend. `checkSettings()` in `backupCursors` runs before the `try`, with no folder opened by then. The commit
  does not change how k-9 pools or ends the connection underneath; I did not read the library.
- **Credentials and tokens:** no new field or cache. The transport is created per run and goes out of scope with it. The token
  refresh is not a suspension point, so a cancel cannot split it.
- **Temporary files:** see I-3. No change.
- **Partly written restore:** the provider insert and `checkpointStore.write` (`RestoreWorker.kt:469-480`, `:559-564`) have no
  suspension point that can cancel between them; per the plan the store commits synchronously. The cancellation surfaces at
  `ensureActive()` or `setProgress`, after the checkpoint. The checkpoint is cleared only on success (`:342`, `:428`), and the
  duplicate guards (`:463`, `:558`) remain. This change adds no double-insert path.
- **Backup record and watermark:** `appendBatchAndUpdateWatermark` (`BackupWorker.kt:422-445`) is not suspending, so a cancel
  cannot fall between the confirmed append and the record and watermark write. Process death there behaves as before.
- **Wake lock and Wi-Fi lock:** the workers take none; a search of the `service` package finds no `WakeLock` or `WifiLock`
  use. WorkManager holds its own.

### 2. Error handling is not weakened

- The helper returns at `WorkerCancellation.kt:47` whenever the run's job is active, whatever the exception type. In that case
  the caller's handling is unchanged, including for a `CancellationException`.
- `MailException` (which carries TLS, certificate and server errors through `K9MailTransport`), `RequiresLoginException`,
  `XOAuth2FailedException`, `TokenRefreshException` and the backup's `SecurityException` catches do not call the helper.
- A `SecurityException` in a restore reaches `RestoreWorker.kt:198` and is reported as before unless the job is cancelled
  (I-1). `EncryptionDegradedException` is raised by the scheduling and UI code, not by these workers, and none of that code
  changed.
- A mail server cannot cancel the job. A stalled or closed connection or a malformed message produces an exception, not a
  cancellation of the job. A stall long enough for the system to stop the run is a real stop, handled by WorkManager as before.
- All call sites run in the run's own coroutine (no `withContext`, `coroutineScope` or `withTimeout` around them), so the job
  asked is the run's job.
- Cancellation reported as success: a cancel that arrives after the last check can still let the function return success. That
  is unchanged by this commit (see I-4 for what the library then records).

### 3. Logging

| Added call | Content |
|---|---|
| `Log.w` at `WorkerCancellation.kt:49` | Fixed text, the site name, and the throwable, only when it is not a `CancellationException`. |
| `Log.i` at `WorkerCancellation.kt:51` | `<site>: run cancelled`. No data. |

No existing `Log.` call is edited. A cancellation's own stack trace is never logged, because the `Log.w` is skipped for it and
the helper throws before the caller's error line. The non-cancellation throwable at `:49` can carry whatever its message holds;
the same object went to `Log.e` or `Log.w` before at each of the six catches. **The cancel collector** now logs nothing when its
own job is cancelled (the helper throws before the warning, and the exception is a `CancellationException`). With the job
active it logs the same warning as before: the unique work name, a constant such as `MANUAL` or `RESTORE`, and the throwable.
If a different exception arrived while the job was cancelled, it would log the helper's warning with the throwable.

### 4. Denial of backup

- The commit changes what the worker returns or throws for a run that is **already** cancelled. It does not cancel anything.
  According to the plan's library reading (I-4, not run), the recorded state and the rescheduling of a stopped run are the same
  as before, so no run loses a retry it had.
- Visibility: before, the only extra sign was an error line in the log, which other apps cannot read; the failure result of a
  stopped run was dropped. Now there is one information line. The screen's "Canceled" or error state comes from WorkManager's
  state, which this commit does not change.
- `BackupBroadcastReceiver` (exported, gated by the preference, `REPLACE` on `BROADCAST_INTENT` only) is **not** the only
  cross-app lever: see L-1 for the `MANUAL` name. Conditions outside the user's control (a system stop, or a further incoming
  SMS that replaces the `INCOMING` run, `scheduler/WorkManagerScheduler.kt:152-153`) are as before.
- The broadcast part restates BUG-032 items 1 and 2: information only.

### 5. Manifest, permissions, build

Unchanged. `git diff --name-only 127482b9 fa01fd7a -- . ':!sdlc'` lists only nine files under `app/src`: four production and
five test files. `git show --stat fa01fd7a` shows no manifest, Gradle or resource file. No dependency was added or changed.

### 6. Tools in `evidence/tools/`

- `oldtext_check.py`: imports `os` and `sys`; reads fixed repository paths; prints; writes no file; no external program or
  network call.
- `failset.py`: imports `sys`; reads the two files named in its arguments; prints; writes no file; no external program or
  network call.
- `failsets.txt`: a data file of test names, read by `failset.py` as text and never executed (first 30 lines read, and both
  readers checked).

### 7. Tests and evidence hygiene

Searched with `git grep` at the commit over 108 files: the `U-074/` folder, the story file and the five test files.

| Pattern | Hit lines | Where (file:line) | Assessment |
|---|---|---|---|
| E-mail address | 1 | `RestoreWorkerIntegrationTest.kt:89` | Benign: synthetic address on a `.local` test domain, from the older commit `ff76595e`. |
| `Users` path | 0 | | |
| `hostname=` | 0 | | |
| Application-data folder name | 1 | `plan.md:1981` | Benign: the text of the story's own scan command. |
| Drive or home path | 1 | `implementation-log.md:292` | Benign: an elided drive-letter placeholder, no folder names. |
| Phone-like number | 3 | `RestoreWorkerIntegrationTest.kt:350`, `BackupWorkerCancelledRunTest.kt:57`, `plan.md:675` | Benign: fictional 555 numbers in test data (the third is the plan's copy of the second). |
| Host-like dotted name | 17 | Test files, story file, `plan.md`, `I0-gradle-version.txt`, the JaCoCo and message files | Benign: package and class names, the Apache licence URL and Java option names. |
| `DESKTOP-`/`LAPTOP-` machine name | 0 | | |
| Secret assignment words | 0 | | |
| Current Windows user name, computer name | 0 files each | | |

No XML file (so no JUnit report) is in the commit.

### Security Checklist

- [x] Input validation: no input handling changed
- [x] Path traversal prevention: no path handling in the change
- [x] Authentication/authorization: handling unchanged; manifest and permissions unchanged (L-1 is older)
- [x] Data exposure: no new data in the log; no new storage
- [x] Error handling (no information leakage): only a cancelled job's run is rethrown
- [x] No hardcoded credentials or secrets
- [x] Dependencies: none added or changed (no advisory lookup was made)

### Runtime Claims Verified

- [x] `## Runtime Claims` read: it claims nothing beyond the unit tests and names what is unverified (I-4)
- [x] The security-relevant behaviour of the worker (ends cancelled, folders closed, checkpoint and watermark kept, real errors
      as before) has committed evidence: red run (`I2-red-*`), green run (`I3-green-*`, 92 cases, 0 failing), mutation runs, and
      the final gate (`I8-junit-totals.txt`: 864 tests, 0 failures, 0 errors, 2 skipped). The design is in plan sections 2.6, 4
      and 5. I read the summaries and did not re-run them.
- [x] Design adequacy: the harness is adequate for what the worker itself does. It has no `WorkerWrapper`, so it shows nothing
      about the recorded state, and the log says so.
- [x] Escape-hatch entries on security-relevant claims: none
- [x] Completeness: no security-relevant acceptance criterion lacks a test. The closing of the backup cursors (AC-10) is
      disclosed as not observed; I confirmed it by reading `BackupWorker.kt:291-293`.
- [x] No reference to the sibling plugin repository in the story's evidence folder; the probes are unit tests of this repository
- UNVERIFIED (disclosed) claims: the `WorkInfo.State` that WorkManager records after a cancel, a `REPLACE` or a system stop.

## Phase Completion Report
---
story_id: "U-074"
phase: "security-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-074/review-security.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 1
errors: []
---
