---
artifact_type: gate-result
story_id: "U-074"
gate: plan-review
gate_id: "plan-review"
checkpoint: plan-gate
verdict: PASS
iteration: 1
agent: "Solution Architect (separate instance, plan-review)"
timestamp: "2026-12-22T21:02:53Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-074/plan.md"
artifact_blob: "7f48966656ee579bdd0f9cc934909a858b1df164"
base_commit: "708c0c407825497f265b65f930ab551147a270b3"
blockers: 0
observations: 7
---

# Gate Report: gate-result — U-074

## Gate: plan-review @ plan-gate

Verdict: PASS

There are no blockers. **O-1 should be applied before the build**: the new tests have a real race with a background thread
the app starts in every unit test. It can only turn a good test red, never a bad one green, so under ruling 73 it is an
observation. Left alone, it would put intermittently failing tests into every later story's gate. The correction is one
test helper and one expected hash, both given below.

## Blockers

None.

## Observations

**O-1 (apply before the build): the "no warning" assertions race with the app's credential migration.**
- **Where:** `WorkerLogs.kt` (plan 3.5, T3), used by every test that asserts the number of `Log.WARN` entries. K1 and K2
  are the most exposed, because their `setUp` clears the log immediately after the application is created.
- **What:** `App.onCreate` submits the credential migration to its own thread (`App.java:201-218`). Without
  `AndroidKeyStore`, `EncryptedPrefsSecretStore.migrateFromPlaintext()` writes a `Log.w` with tag `SMSBackup+`
  (`EncryptedPrefsSecretStore.java:253-261`). `AuthPreferencesTest` (`:620`, `:1066`) records that Robolectric does not
  provide that key store. Nothing orders this thread before `ShadowLog.clear()`, so the warning can land after the clear.
- **Effect:** B0 to B6, K1, K2, R1 to R8, C1 and C2 can fail intermittently with one foreign warning. The developer then
  stops at D11, D14, D18 (b) or D21. No existing test asserts the absence of warnings, so none shows the race today. I
  derived this from the code; the frequency is not measured.
- **The plan's control does not cover it:** B0 green once at I2 shows nothing about a race. Risk R14 considers lost
  entries only, not foreign ones.
- **Exact correction:** replace the T3 text with the following (16 lines, LF, blob
  `cfe7f9334f148ae34557ab8b8ca6b14c562fc836`):

```kotlin
package com.zegoggles.smssync.service

import org.robolectric.shadows.ShadowLog

/**
 * U-074 (BUG-024): the entries written with the app's log tag (SMSBackup+, the tag of both
 * workers and of WorkManagerCancelCollector) at exactly [priority] (android.util.Log.ERROR,
 * WARN, INFO, ...), in the order they were written. The tests call ShadowLog.clear() first.
 * Left out: the credential migration's own warning. App.onCreate runs that migration on a
 * background thread for every test, and without AndroidKeyStore (Robolectric) it writes one
 * warning at any moment, also after ShadowLog.clear(); it is not part of the run under test.
 */
internal fun workerLogs(priority: Int): List<ShadowLog.LogItem> =
    ShadowLog.getLogsForTag(BackupWorker.TAG).filter {
        it.type == priority && it.msg?.startsWith("EncryptedPrefsSecretStore.migrateFromPlaintext():") != true
    }
```

- Change the T3 blob and line count at plan `:873`, the expected blob at `:1736` and the value in row 14.1 (`:2335`). The
  `NEW-WL` anchor of `oldtext_check.py` (`:1405`) still matches, so the tools keep their hashes. No failing set changes.
- Waiting on `CredentialMigrationGate` is not an alternative: its "complete" flag is static and stays true from an
  earlier test in the same process.

**O-2: a REPLACE can still write the old false error line in a narrow window.**
- **What:** in WorkManager 2.9.1 the listener that cancels the worker's job runs on the serial task executor, as does the
  progress update. A REPLACE deletes the old work record inside `EnqueueRunnable`.
- **Sequence:** a `setProgress` queued while that runnable runs, but before the cancel listener is queued, finds no
  record. It fails with a real `IllegalStateException` ("Calls to setProgressAsync() must complete before…"), and the
  coroutine may resume before its job is cancelled.
- **Effect:** `rethrowIfCancelled` then correctly sees an active job, and the catch writes the error line and returns a
  failure. The library drops that result, so the recorded state is right; only the log line is wrong.
- **Scope:** a plain user cancel or a system stop does not delete the record and is not affected.
- **What is inaccurate:** plan 2.2 says the choice between `isStopped` and the job's state "changes nothing" in
  production, and 2.4 says "0 expected for any cancel or stop". The ruled design stands.
- **Action:** say in 2.4 and hand-over item 4 that an error line followed by this `IllegalStateException` text during a
  REPLACE is this window, not a regression. U-073's REPLACE test (H-2) should know it too.

**O-3: a typed exception during a cancelled restore still writes an error line.** `executeRestore`'s `MailException` catch
writes `E RestoreWorker: MailException` (start `RestoreWorker.kt:269`). The story leaves typed catches alone on purpose
(AC-9), and plan 2.7 item 3 says so, but the 2.4 table reads "Error: none" for a cancelled restore without this exception.
Add a half sentence there. The 2.4 greps do not match that line.

**O-4: no row for another story's code commit before the start.** I0 step 2 expects the `-- app` log to show "U-070's and
U-075's code commits only". Ruling 83 allows a small story on the slow test after U-070, which could land first. D2 covers a
missing commit, not an extra one. Suggested addition to D2: "a further `app` commit of a closed story is recorded; go on if
`oldtext_check.py start` passes". `C0` would then differ, which D22 already covers.

**O-5: ruling 81 (downloads) needs no correction.** No line of the plan treats a download as a stop. Line 297 ("nothing is
downloaded") concerns the Android test images and decides nothing. A verification failure makes G0 fail, which is D7, a
stop, as the ruling requires. The developer's brief should still carry ruling 81. The checksum commit touches `gradle/`, so
it must be in before the start commit; afterwards D3 or D23 would stop the story.

**O-6: section 9, shell state.** Part A step 1 reads `X` and `Y` in one call; steps 3 and part B use them in later calls,
where they are gone. Repeat `read -r X Y REST < "$OW/ui.txt"` (and `D1`, `D2`, `SER`, `ADB`) in each call. An empty
coordinate makes `input tap` fail and ends in "not run", never a pass.

**O-7: the clean-check log line.** Protocol step 6 lists several items to append. `restored:` must start its own line
(`- restored: …`, as U-070 wrote it), or the 20 = 20 count of I8 step 0 stops the story.

## What I checked, by review item

**1. Edits, blobs and line counts: all reproduced.**
- The two working-tree workers hash to `ba667c43…` and `dc84c4f5…`, so I used `app/src` as the state after U-070.
- U-075's three edits each occur once and give `3f2f0c76…` (653 lines) and `9be01b15…` (791). Its helper is `0782f85f…` (65).
- All ten U-074 edits occur once. Results: `523c77a1…` (654), `1a6a6209…` (795), `a3b5a601…` (59), `6d210473…` (844 lines,
  19 `@Test`), `913d33e1…` (776, 20).
- All seven embedded files equal the stated hashes. In a scratch repository with `core.autocrlf true`, the numstat, all
  hunks, the porcelain and the seven `rethrowIfCancelled` line numbers are as printed.

**2. Design: sound.** What reaches the catches:

| Case | What reaches the catch | Outcome |
|------|------------------------|---------|
| (a) user cancel | `CancellationException` from `setProgress` or the loop check, job cancelled | Rethrown at every site; one info line from `doWork` |
| (b) REPLACE or system stop | The same, through the cancelled worker future and its listener | The same, except the window of O-2 |
| (c) real exception, job cancelled | The exception, at the innermost matching site | One warning, then the job's `CancellationException`; outer sites rethrow silently. Typed exceptions: O-3 |
| (d) `CancellationException`, job active | The exception | Handled as today. This is correct: 2.9.1 records such a run as failed |

- A cancelled job is never seen as active once cancelled, so a real cancellation is not swallowed after that point. A real
  failure is reported as a cancel only when the job is already cancelled, which is the ruled behaviour (AC-4).
- **Cleanup:** the `finally` blocks call `closeFolders()` and `cursors?.close()`. Neither suspends, so none needs
  `NonCancellable`.
- **Collector:** its `launch` ends cancelled, which is normal completion.
- **Status screen:** `MainViewModel` maps `WorkInfo.State`, which this story does not touch; it is unchanged.
- **The twelve catches left alone:** I read eight (`BackupItemsFetcher:99`, `BackupCursors:96`, `K9MailTransport:450`,
  `BackupImapStore:95`, `EncryptedPrefsSecretStore:145` and `:253`, `MainViewModel:262`, `App:235`). None has a suspending
  call in its `try`.

**3. U-075's helper: confirmed.** Its catch starts with `if (e is CancellationException) throw e`, and both calls sit before
the workers' `try`. The two U-075 tests cancel the job, throw from the foreground request and assert a thrown
`CancellationException`, no `Result` and a cancelled job. I2 runs them before any production edit.

**4. Tests.**
- I found no compile problem reading them against the real classes and doubles. The planner's compile used stubs; D12
  covers the rest.
- **The 10/9 split follows from the code.** Today each of the nine cancelled worker runs returns a `Result`, so it fails
  at "ends by throwing"; K1 fails on the collector's warning. None of the ten can pass without the fix.
- **B0 is a real control:** same fixture and worker, no cancel, full outcome asserted.
- **K1 and coroutines 1.7.3: no race in the cancel itself.** The test cancels only after a subscriber exists. Whether the
  collector is already suspended or about to suspend, the cancellation surfaces inside `first()`, within the `try`. The
  only race is O-1.

**5. Failure injections.**
- Every mutated text occurs exactly once in the fixed tree (20 of 20).
- I derived fourteen sets from the code: M-C1 to M-C4, M-C6, M-C7, M-C9, M-1a, M-2b, M-3a, M-L11, M-L16a, M-L20 and M-L22.
  All equal the plan's.
- In M-C9, U-070's `ac10_…` passes through the mutated path but asserts no log, and `ac22_…` never reaches it.
- U-070's five recorded sets and U-067's six equal the planned ones, plus the one new test per loop for U-067.
- **Protocol:** the write-ahead entry precedes the edit, the restore precedes the evaluation, and D29 and the I8 count
  catch a cut-off run. Restore by copy and recovery by blob both gave equal hashes.

**6. Commands.** No external `diff` or `cmp`; `ls` is always `command ls`; the class variables expand to 4, 3, 6, 5, 9 and
9 test filters. The expected 92 and 48 cases add up. The base count is 771, so 839 is right if nothing else lands. The
Gradle daemon is off in the project, so the running-JVM check does not trip on a leftover idle daemon.

**7. Decision table.** Apart from O-4, each expected value has a row. No row lets the developer change a floor, an existing
test, the manifest, `app/build.gradle`, scheduling or a contract.

**8. Section 9.** No outcome row passes on an empty or unobserved log. `MSYS_NO_PATHCONV=1` stands only on the three
commands with a device path; no wait exceeds 540 s; the UI dump stays outside the repository. See O-6.

**9. Self-test rows re-run:** 14.1, 14.3, 14.4, 14.5, 14.6 (23 sections, 73 names, none unresolved), 14.7, 14.8 (17 lines
at `HEAD`), 14.9, 14.11, 14.12, 14.13, 14.15 (uniqueness only), 14.16 (one mixed log and an empty one), and the
main parts of 14.18 and 14.19. All as the plan states.

**10. Criterion map.** AC-1 to AC-17 and IC-1 to IC-3 each map to a test, hash, count or grep that can fail. Two parts rest
on a recorded reading, as the story allows: AC-10's cursor closing ("not observed") and IC-3's `WorkInfo.State`.

## What I could not check

- Anything that needs Gradle or a device: the real compile, the red and green runs, JaCoCo's line count, section 9.
- How often O-1 occurs.
- WorkManager 2.12.0's behaviour: I did not re-read those sources. For 2.9.1 I read the bytecode of the progress updater,
  `CoroutineWorker`, `WorkerWrapper.interrupt`, `EnqueueRunnable` and `CancelWorkRunnable`.
- O-2 is derived from that bytecode, not reproduced.

Scratch work stayed outside the repository; `app/build` was not read; this report is the only file written.
