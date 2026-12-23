# U-074 mutation log

Protocol: U-074 plan 4.8 (story AC-15; U-067 plan I6 and U-069 AC-11 form: the production change uncommitted; every changed
production file saved and its `sha256sum` recorded first (I5 step 1); a write-ahead entry; one Edit; one targeted run; restore
by copying the saved file; the hashes shown equal to the saved ones; `git status --porcelain -- app/src/main` listing only this
story's files; a mutation is never present at a gate, a review or a commit). Repository-relative paths.

- `START` = `127482b9f96aaab0acf06084844b21ce8f114af4`
- The nine hashes (`sha256sum`, `evidence/I5-pristine.txt`):

| File | sha256 |
|------|--------|
| `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` | `7483f52b86c75d0c4389cf5c87c90e3f179a3816b9f5c4bc6660310aa959477b` |
| `app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt` | `c1c79f056a36e7fc96ecd65e4f82cdd2fdb481b393a4c0fec53db3dcc021a659` |
| `app/src/main/java/com/zegoggles/smssync/service/WorkManagerCancelCollector.kt` | `b59f6a2d87f2a06936e43b47c47000456857a88622fb9dc91202b498506e0e03` |
| `app/src/main/java/com/zegoggles/smssync/service/WorkerCancellation.kt` | `282de5135318f8a81693c2973ac130a133b2bb4b6d9b4d129e1fc8d0df994320` |
| `app/src/test/java/com/zegoggles/smssync/service/RestoreWorkerIntegrationTest.kt` | `94e67cd7e23733e60bb07b6ee7a6caa7b9da2af7b1cbb19036e742039d247e69` |
| `app/src/test/java/com/zegoggles/smssync/service/RestoreWorkerCheckpointTest.kt` | `18347e44d02df74040fad235abe4990402fc1841d8df07a18908d514ca20fb27` |
| `app/src/test/java/com/zegoggles/smssync/service/BackupWorkerCancelledRunTest.kt` | `585c80dfc26d33781070c374d2b979a1aabdd7493424fef070920572cd0a85d0` |
| `app/src/test/java/com/zegoggles/smssync/service/WorkManagerCancelCollectorTest.kt` | `0c18c9320ab5acebfbbe2201fc60542b60cf33d89cf4a8510162f7a02df81c86` |
| `app/src/test/java/com/zegoggles/smssync/service/WorkerLogs.kt` | `1ba3921f58138bfff329f24b0257ac3e9f557b9cd5fbc9f91bc5907c9e6ef544` |

- Blobs in the object store: `HB` (`BackupWorker.kt`) `523c77a11577ca976ac4c7f2f0896372c883092d`; `HR` (`RestoreWorker.kt`)
  `1a6a6209d81609f4c470fa9055cf8f351da2415d`; `HK` (`WorkManagerCancelCollector.kt`) `a3b5a601aed426ff719c2f7b52c0473dda53ff29`;
  `HC` (`WorkerCancellation.kt`) `76b4224989d70c8710c09d61784c713d9eead4c3`
- `PROD_DIFF` = `3fb682ce53cf2eeb06d0e7cf48d661f0e0b8e277`
- CR count of `WorkerCancellation.kt` at I3: 0 (LF)

**Recovery note.** If a session is lost while an entry says `APPLYING` without a `restored` line, nothing else runs until the
file of that entry is restored only by `cp` from its pristine copy, or, if that copy is lost: `BackupWorker.kt`,
`RestoreWorker.kt`, `WorkManagerCancelCollector.kt` by `git cat-file --filters --path=<path> <HB|HR|HK> > <path>`;
`WorkerCancellation.kt` by `git cat-file blob <HC> > <path>` (LF); then `sha256sum -c --quiet` of the nine hashes exits 0. Never
`git checkout` or `git restore` (they would remove the fix).

Short names: `$BW` = `BackupWorker.kt`, `$RW` = `RestoreWorker.kt`, `$KC` = `WorkManagerCancelCollector.kt`, `$WC` =
`WorkerCancellation.kt`, all in `app/src/main/java/com/zegoggles/smssync/service/`. MUT is the class set of plan 4.0
(`BackupWorkerCancelledRunTest`, `WorkManagerCancelCollectorTest`, `RestoreWorkerIntegrationTest`,
`RestoreWorkerCheckpointTest`, `BackupWorkerLoopCancellationTest`, `LateVisibleSmsBackupTest`). ` / ` separates lines.

## I5 — this story's injections (session 1)

### M-C1 APPLYING 2026-12-23T00:17:54Z
- File `$BW`, sha256 before `7483f52b86c75d0c4389cf5c87c90e3f179a3816b9f5c4bc6660310aa959477b`; clean check before: ok.
- Edit: `            rethrowIfCancelled(e, TAG, "BackupWorker", logCancel = true)` / `            Log.e(TAG, "BackupWorker: unrecoverable error", e)` → `            Log.e(TAG, "BackupWorker: unrecoverable error", e)`
- Classes MUT; compared with section `[M-C1]` of `failsets.txt` (3: B1, B2, B6); every other case passes.
- run_exit: 1 (76 tests completed, 3 failed)
- failset: run=M-C1 cases=76 failing=3 expected=3 matches=True; missing= ; extra=
- verdict: detected
- **row D17 fired after the run:** the first restore did not happen. The developer's runner script reused its variable for the file
  path in the message-extraction loop, so `cp` was given a wrong source and failed; the clean check at 2026-12-23T00:19:14Z
  and the one meant for M-C2 at 00:19:17Z showed `sha-exit=1` for `$BW` (the injection still applied). The injection stayed
  applied after its run until 00:19:28Z. No Gradle run and no other edit took place in that time. Recovery note applied: `cp`
  from the pristine copy, then the clean check below. The session stopped here and was resumed by the orchestrator's ruling 117
  after a dry run of the corrected script (implementation log, "Substitutions and deviations").
- restored: 2026-12-23T00:19:28Z sha256-ok diff-hash-ok porcelain-ok

### M-C2 APPLYING 2026-12-23T00:21:37Z
- File `$RW`, sha256 before `c1c79f056a36e7fc96ecd65e4f82cdd2fdb481b393a4c0fec53db3dcc021a659`; clean check before: ok.
- Edit: `            rethrowIfCancelled(e, TAG, "RestoreWorker", logCancel = true)` / `            Log.e(TAG, "RestoreWorker: unrecoverable error", e)` → `            Log.e(TAG, "RestoreWorker: unrecoverable error", e)`
- Classes MUT; compared with section `[M-C2]` of `failsets.txt` (5: R1, R2, R3, R4, R8); every other case passes.
- run_exit: 1 (57 tests completed, 6 failed)
- failset: run=M-C2 cases=57 failing=6 expected=5 matches=False; missing= ; extra=RestoreWorkerCheckpointTest#classMethod
- **row D18 (b), stop:** the extra case is not explained by the mutant. `RestoreWorkerCheckpointTest` failed at class level before any
  of its 20 tests ran (76 - 20 + 1 = 57 cases): `IllegalStateException: Couldn't create lock file
  <home>/.robolectric-download-lock`, caused by `FileNotFoundException … (Access is denied)`
  (`MavenDependencyResolver.java:111`). Four test JVMs (`maxParallelForks = 4`, `build.gradle:27`) started their first class within
  110 ms, and the file no longer exists after the run; a collision between them on creating and deleting the file is the likely
  cause, not proven. The same error is recorded in U-066 (M-X5 (ii), repeated once under that plan's row D33) and in U-070
  (M-L23, not repeated). This plan has no row that allows a repeat.
  The session stopped here under row D18 (b) and was resumed by the orchestrator's ruling 118 (standing rule for this error:
  close the entry, repeat once as `<id>-r2` against the same set).
- verdict: not conclusive: infrastructure (ruling 118); the 5 expected cases R1, R2, R3, R4, R8 failed, `RestoreWorkerCheckpointTest` did not run
- restored: 2026-12-23T00:22:41Z sha256-ok diff-hash-ok porcelain-ok

### M-C2-r2 APPLYING 2026-12-23T00:24:36Z
- The one repeat of M-C2 under ruling 118; judged alone.
- File `$RW`, sha256 before `c1c79f056a36e7fc96ecd65e4f82cdd2fdb481b393a4c0fec53db3dcc021a659`; clean check before: ok.
- Edit: `            rethrowIfCancelled(e, TAG, "RestoreWorker", logCancel = true)` / `            Log.e(TAG, "RestoreWorker: unrecoverable error", e)` → `            Log.e(TAG, "RestoreWorker: unrecoverable error", e)`
- Classes MUT; compared with section `[M-C2]` of `failsets.txt` (5: R1, R2, R3, R4, R8); every other case passes.
- run_exit: 1 (76 tests completed, 5 failed)
- failset: run=M-C2 (section) cases=76 failing=5 expected=5 matches=True; missing= ; extra= ; every class ran
- verdict: detected
- restored: 2026-12-23T00:25:25Z sha256-ok diff-hash-ok porcelain-ok

### M-C3 APPLYING 2026-12-23T00:25:26Z
- File `$RW`, sha256 before `c1c79f056a36e7fc96ecd65e4f82cdd2fdb481b393a4c0fec53db3dcc021a659`; clean check before: ok.
- Edit: `            rethrowIfCancelled(e, TAG, "RestoreWorker.executeRestore")` / `            Log.e(TAG, "RestoreWorker: IllegalStateException (possible memory)", e)` → `            Log.e(TAG, "RestoreWorker: IllegalStateException (possible memory)", e)`
- Classes MUT; compared with section `[M-C3]` of `failsets.txt` (4: R1, R2, R3, R8); every other case passes.
- run_exit: 1 (76 tests completed, 4 failed)
- failset: run=M-C3 cases=76 failing=4 expected=4 matches=True; missing= ; extra=
- verdict: detected
- restored: 2026-12-23T00:26:39Z sha256-ok diff-hash-ok porcelain-ok

### M-C4 APPLYING 2026-12-23T00:26:40Z
- File `$RW`, sha256 before `c1c79f056a36e7fc96ecd65e4f82cdd2fdb481b393a4c0fec53db3dcc021a659`; clean check before: ok.
- Edit: `            rethrowIfCancelled(e, TAG, "RestoreWorker.runImapRestoreLoop")` / `            Log.e(TAG, "RestoreWorker: IllegalStateException (possible memory)", e)` → `            Log.e(TAG, "RestoreWorker: IllegalStateException (possible memory)", e)`
- Classes MUT; compared with section `[M-C4]` of `failsets.txt` (3: R1, R3, R8); every other case passes.
- run_exit: 1 (76 tests completed, 3 failed)
- failset: run=M-C4 cases=76 failing=3 expected=3 matches=True; missing= ; extra=
- verdict: detected
- restored: 2026-12-23T00:27:45Z sha256-ok diff-hash-ok porcelain-ok

### M-C5 APPLYING 2026-12-23T00:27:45Z
- File `$RW`, sha256 before `c1c79f056a36e7fc96ecd65e4f82cdd2fdb481b393a4c0fec53db3dcc021a659`; clean check before: ok.
- Edit: `            rethrowIfCancelled(e, TAG, "RestoreWorker.executeRestoreWithValues")` / `            Log.e(TAG, "RestoreWorker.executeRestoreWithValues: IllegalStateException", e)` → `            Log.e(TAG, "RestoreWorker.executeRestoreWithValues: IllegalStateException", e)`
- Classes MUT; compared with section `[M-C5]` of `failsets.txt` (1: C1); every other case passes.
- run_exit: 1 (76 tests completed, 1 failed)
- failset: run=M-C5 cases=76 failing=1 expected=1 matches=True; missing= ; extra=
- verdict: detected
- restored: 2026-12-23T00:28:51Z sha256-ok diff-hash-ok porcelain-ok

### M-C6 APPLYING 2026-12-23T00:28:52Z
- File `$WC`, sha256 before `282de5135318f8a81693c2973ac130a133b2bb4b6d9b4d129e1fc8d0df994320`; clean check before: ok.
- Edit: `    if (context.isActive) return` → `    if (e !is CancellationException) return` (the rule keyed on the type)
- Classes MUT; compared with section `[M-C6]` of `failsets.txt` (5: B5, B6, R7, R8, U-070's B12 `ac9_cancelledDuringTheAppend_nothingSaved_rowsUploadedByTheNextBackup`); every other case passes.
- run_exit: 1 (76 tests completed, 5 failed)
- failset: run=M-C6 cases=76 failing=5 expected=5 matches=True; missing= ; extra=
- verdict: detected
- restored: 2026-12-23T00:29:58Z sha256-ok diff-hash-ok porcelain-ok

### M-C7 APPLYING 2026-12-23T00:29:59Z
- File `$WC`, sha256 before `282de5135318f8a81693c2973ac130a133b2bb4b6d9b4d129e1fc8d0df994320`; clean check before: ok.
- Edit: `    if (logCancel) Log.i(tag, "$site: run cancelled")` / `    if (e is CancellationException) throw e` → `    if (e is CancellationException) throw e`
- Classes MUT; compared with section `[M-C7]` of `failsets.txt` (8: B1, B2, B6, R1, R2, R3, R4, R8); every other case passes.
- run_exit: 1 (76 tests completed, 8 failed)
- failset: run=M-C7 cases=76 failing=8 expected=8 matches=True; missing= ; extra=
- verdict: detected
- restored: 2026-12-23T00:30:56Z sha256-ok diff-hash-ok porcelain-ok

### M-C8 APPLYING 2026-12-23T00:30:56Z
- File `$KC`, sha256 before `b59f6a2d87f2a06936e43b47c47000456857a88622fb9dc91202b498506e0e03`; clean check before: ok.
- Edit: `                rethrowIfCancelled(e, TAG, "WorkManagerCancelCollector")` / `                Log.w(TAG, "WorkManagerCancelCollector: error collecting cancel for $uniqueWorkName", e)` → `                Log.w(TAG, "WorkManagerCancelCollector: error collecting cancel for $uniqueWorkName", e)`
- Classes MUT; compared with section `[M-C8]` of `failsets.txt` (1: K1); every other case passes.
- run_exit: 1 (76 tests completed, 1 failed)
- failset: run=M-C8 cases=76 failing=1 expected=1 matches=True; missing= ; extra=
- verdict: detected
- restored: 2026-12-23T00:31:57Z sha256-ok diff-hash-ok porcelain-ok

### M-C9 APPLYING 2026-12-23T00:31:58Z
- File `$WC`, sha256 before `282de5135318f8a81693c2973ac130a133b2bb4b6d9b4d129e1fc8d0df994320`; clean check before: ok.
- Edit: `    if (context.isActive) return` / `    if (e !is CancellationException) {` → `    if (e !is CancellationException) {` (the guard for an active job removed)
- Classes MUT; compared with section `[M-C9]` of `failsets.txt` (9: B3, B4, B5, R5, R6, R7, C2, K2, U-070's B12); every other case passes.
- run_exit: 1 (76 tests completed, 9 failed)
- failset: run=M-C9 cases=76 failing=9 expected=9 matches=True; missing= ; extra=
- verdict: detected
- restored: 2026-12-23T00:32:59Z sha256-ok diff-hash-ok porcelain-ok

### M-C10 APPLYING 2026-12-23T00:33:00Z
- File `$WC`, sha256 before `282de5135318f8a81693c2973ac130a133b2bb4b6d9b4d129e1fc8d0df994320`; clean check before: ok.
- Edit: `    if (e !is CancellationException) {` / `        Log.w(tag, "$site: exception while the run was being cancelled; the run ends cancelled", e)` / `    }` / `    if (logCancel) Log.i(tag, "$site: run cancelled")` → `    if (logCancel) Log.i(tag, "$site: run cancelled")` (the warning removed)
- Classes MUT; compared with section `[M-C10]` of `failsets.txt` (2: B6, R8); every other case passes.
- run_exit: 1 (76 tests completed, 2 failed)
- failset: run=M-C10 cases=76 failing=2 expected=2 matches=True; missing= ; extra=
- verdict: detected
- restored: 2026-12-23T00:33:58Z sha256-ok diff-hash-ok porcelain-ok

### M-C11 APPLYING 2026-12-23T00:33:59Z
- File `$WC`, sha256 before `282de5135318f8a81693c2973ac130a133b2bb4b6d9b4d129e1fc8d0df994320`; clean check before: ok.
- Edit: `    if (e is CancellationException) throw e` / `    context.ensureActive()` → `    if (e is CancellationException) throw e` (the closing check of the job removed)
- Classes MUT; compared with section `[M-C11]` of `failsets.txt` (2: B6, R8); every other case passes.
- run_exit: 1 (76 tests completed, 2 failed)
- failset: run=M-C11 cases=76 failing=2 expected=2 matches=True; missing= ; extra=
- verdict: detected
- restored: 2026-12-23T00:34:57Z sha256-ok diff-hash-ok porcelain-ok

Session 1 ends here. Entries: 11 planned + 1 `-r2` (M-C2-r2, ruling 118) = 12, each with its closing line.

## I6 — U-067's six mutations (session 2)

### M-1a APPLYING 2026-12-23T00:36:25Z
- File `$BW`, sha256 before `7483f52b86c75d0c4389cf5c87c90e3f179a3816b9f5c4bc6660310aa959477b`; clean check before: ok.
- Edit: `                currentCoroutineContext().ensureActive()` → `                coroutineContext.ensureActive()`
- Classes MUT; compared with section `[M-1a]` of `failsets.txt` (2: U-067's `backupCursors_cancelledAfterSecondAppend_stopsAtNextPass`, B1); every other case passes.
- run_exit: 1 (76 tests completed, 2 failed)
- failset: run=M-1a cases=76 failing=2 expected=2 matches=True; missing= ; extra=
- verdict: detected
- restored: 2026-12-23T00:37:33Z sha256-ok diff-hash-ok porcelain-ok

### M-1b APPLYING 2026-12-23T00:37:34Z
- File `$BW`, sha256 before `7483f52b86c75d0c4389cf5c87c90e3f179a3816b9f5c4bc6660310aa959477b`; clean check before: ok.
- Edit: `                currentCoroutineContext().ensureActive()` → `                if (false) currentCoroutineContext().ensureActive()`
- Classes MUT; compared with section `[M-1b]` of `failsets.txt` (2: the same as M-1a); every other case passes.
- run_exit: 1 (76 tests completed, 2 failed)
- failset: run=M-1b cases=76 failing=2 expected=2 matches=True; missing= ; extra=
- verdict: detected
- restored: 2026-12-23T00:38:38Z sha256-ok diff-hash-ok porcelain-ok

### M-2a APPLYING 2026-12-23T00:38:39Z
- File `$RW`, sha256 before `c1c79f056a36e7fc96ecd65e4f82cdd2fdb481b393a4c0fec53db3dcc021a659`; clean check before: ok.
- Edit: `                    currentCoroutineContext().ensureActive()` / (empty) / `                    val item = msgs[currentRestoredItem]` → `                    coroutineContext.ensureActive()` / (empty) / `                    val item = msgs[currentRestoredItem]`
- Classes MUT; compared with section `[M-2a]` of `failsets.txt` (2: U-067's `doWork_imapRestore_cancelledDuringSecondImport_stopsAtNextPass`, R1); every other case passes.
- run_exit: 1 (76 tests completed, 2 failed)
- failset: run=M-2a cases=76 failing=2 expected=2 matches=True; missing= ; extra=
- verdict: detected
- restored: 2026-12-23T00:39:55Z sha256-ok diff-hash-ok porcelain-ok

### M-2b APPLYING 2026-12-23T00:39:56Z
- File `$RW`, sha256 before `c1c79f056a36e7fc96ecd65e4f82cdd2fdb481b393a4c0fec53db3dcc021a659`; clean check before: ok.
- Edit: `                    currentCoroutineContext().ensureActive()` / (empty) / `                    val item = msgs[currentRestoredItem]` → `                    if (false) currentCoroutineContext().ensureActive()` / (empty) / `                    val item = msgs[currentRestoredItem]`
- Classes MUT; compared with section `[M-2b]` of `failsets.txt` (2: the same as M-2a); every other case passes.
- run_exit: 1 (76 tests completed, 2 failed)
- failset: run=M-2b cases=76 failing=2 expected=2 matches=True; missing= ; extra=
- verdict: detected
- restored: 2026-12-23T00:40:59Z sha256-ok diff-hash-ok porcelain-ok

### M-3a APPLYING 2026-12-23T00:41:00Z
- File `$RW`, sha256 before `c1c79f056a36e7fc96ecd65e4f82cdd2fdb481b393a4c0fec53db3dcc021a659`; clean check before: ok.
- Edit: `                    currentCoroutineContext().ensureActive()` / (empty) / `                    val values = items[currentRestoredItem]` → `                    coroutineContext.ensureActive()` / (empty) / `                    val values = items[currentRestoredItem]`
- Classes MUT; compared with section `[M-3a]` of `failsets.txt` (3: U-067's `executeRestoreWithValues_cancelledAfterThirdInsert_stopsAtNextPass` and `executeRestoreWithValues_cancelledBeforeFirstPass_insertsNothing`, C1); every other case passes.
- run_exit: 1 (76 tests completed, 3 failed)
- failset: run=M-3a cases=76 failing=3 expected=3 matches=True; missing= ; extra=
- verdict: detected
- restored: 2026-12-23T00:42:13Z sha256-ok diff-hash-ok porcelain-ok

### M-3b APPLYING 2026-12-23T00:42:14Z
- File `$RW`, sha256 before `c1c79f056a36e7fc96ecd65e4f82cdd2fdb481b393a4c0fec53db3dcc021a659`; clean check before: ok.
- Edit: `                    currentCoroutineContext().ensureActive()` / (empty) / `                    val values = items[currentRestoredItem]` → `                    if (false) currentCoroutineContext().ensureActive()` / (empty) / `                    val values = items[currentRestoredItem]`
- Classes MUT; compared with section `[M-3b]` of `failsets.txt` (3: the same as M-3a); every other case passes.
- run_exit: 1 (76 tests completed, 3 failed)
- failset: run=M-3b cases=76 failing=3 expected=3 matches=True; missing= ; extra=
- verdict: detected
- restored: 2026-12-23T00:43:21Z sha256-ok diff-hash-ok porcelain-ok

## I7 — U-070's five rows (session 2)

Class set U70 of plan 4.0: NEW5 (`LateVisibleSmsRegressionTest`, `LateVisibleSmsBackupTest`, `LateVisibleSmsSkipResetRestoreTest`,
`BackupQueryBuilderWindowTest`, `SmsBackupWindowTest`; 49 cases) and CNEW (48 cases). U-070's recorded sets equal the planned
sections (I0 step 3).

### M-L11 APPLYING 2026-12-23T00:43:22Z
- File `$BW`, sha256 before `7483f52b86c75d0c4389cf5c87c90e3f179a3816b9f5c4bc6660310aa959477b`; clean check before: ok.
- Edit: `        val confirmedMaxDate: Long = transport.appendMessages(folder, result)` → `        dataTypePreferences.setMaxSyncedDateAfterAppend(type, DataType.Defaults.MAX_SYNCED_DATE, result.mapList)` / `        val confirmedMaxDate: Long = transport.appendMessages(folder, result)`
- Classes U70; compared with section `[M-L11]` of `failsets.txt` (3: `ac9_appendFails_…`, `ac9_cancelledDuringTheAppend_…`, `ac10_deathAfterTheServerConfirmed_…`); every other case passes.
- run_exit: 1 (97 tests completed, 3 failed)
- failset: run=M-L11 cases=97 failing=3 expected=3 matches=True; missing= ; extra=
- verdict: detected
- restored: 2026-12-23T00:44:40Z sha256-ok diff-hash-ok porcelain-ok

### M-L16a APPLYING 2026-12-23T00:44:40Z
- File `$RW`, sha256 before `c1c79f056a36e7fc96ecd65e4f82cdd2fdb481b393a4c0fec53db3dcc021a659`; clean check before: ok.
- Edit: `            preferences.dataTypePreferences.recordRestoredSms(values)` / `            val uri = ctx.contentResolver.insert(Consts.SMS_PROVIDER, values)` → `            val uri = ctx.contentResolver.insert(Consts.SMS_PROVIDER, values)`
- Classes U70; compared with section `[M-L16a]` of `failsets.txt` (3: `ac14a_…`, `ac14b_…`, `ac14c_…`); every other case passes.
- run_exit: 1 (97 tests completed, 3 failed)
- failset: run=M-L16a cases=97 failing=3 expected=3 matches=True; missing= ; extra=
- verdict: detected
- restored: 2026-12-23T00:45:53Z sha256-ok diff-hash-ok porcelain-ok

### M-L16b APPLYING 2026-12-23T00:45:54Z
- File `$RW`, sha256 before `c1c79f056a36e7fc96ecd65e4f82cdd2fdb481b393a4c0fec53db3dcc021a659`; clean check before: ok.
- Edit: `            preferences.dataTypePreferences.recordRestoredSms(values)` / `            val uri = ctx.contentResolver.insert(Consts.SMS_PROVIDER, values)` → `            val uri = ctx.contentResolver.insert(Consts.SMS_PROVIDER, values)` / `            preferences.dataTypePreferences.recordRestoredSms(values)`
- Classes U70; compared with section `[M-L16b]` of `failsets.txt` (1: `ac14b_…`); every other case passes.
- run_exit: 1 (97 tests completed, 1 failed)
- failset: run=M-L16b cases=97 failing=1 expected=1 matches=True; missing= ; extra=
- verdict: detected
- restored: 2026-12-23T00:47:02Z sha256-ok diff-hash-ok porcelain-ok

### M-L20 APPLYING 2026-12-23T00:47:02Z
- File `$BW`, sha256 before `7483f52b86c75d0c4389cf5c87c90e3f179a3816b9f5c4bc6660310aa959477b`; clean check before: ok.
- Edit: `                    if (cursor.type == DataType.SMS) {` → `                    if (false) {`
- Classes U70; compared with section `[M-L20]` of `failsets.txt` (2: `ac15_recordOnlyWritesKeepTheFirstRun_…`, `ac21_…`); every other case passes.
- run_exit: 1 (97 tests completed, 2 failed)
- failset: run=M-L20 cases=97 failing=2 expected=2 matches=True; missing= ; extra=
- verdict: detected
- restored: 2026-12-23T00:48:06Z sha256-ok diff-hash-ok porcelain-ok

### M-L22 APPLYING 2026-12-23T00:48:07Z
- File `$BW`, sha256 before `7483f52b86c75d0c4389cf5c87c90e3f179a3816b9f5c4bc6660310aa959477b`; clean check before: ok.
- Edit: `                if (type == DataType.SMS) {` → `                if (type == DataType.SMS || type == DataType.MMS) {`
- Classes U70; compared with section `[M-L22]` of `failsets.txt` (1: `ac12_skipWithoutSms_…`); every other case passes.
- run_exit: 1 (97 tests completed, 1 failed)
- failset: run=M-L22 cases=97 failing=1 expected=1 matches=True; missing= ; extra=
- verdict: detected
- restored: 2026-12-23T00:49:11Z sha256-ok diff-hash-ok porcelain-ok

## Summary

22 planned ids, all detected, each observed failing set equal to its expected set (M-C2 by its run of record M-C2-r2). Entries:
22 + 1 `-r2` (ruling 118) = 23, each closed. No invalid mutation. Row D17 fired once (after M-C1, ruling 117), row D18 (b) once
(M-C2, ruling 118). Every test of this story except the control B0 fails under at least one mutation.
