---
artifact_type: qa-results
story_id: "U-081"
verdict: "PASS"
agent: "QA Analyst"
timestamp: "2026-12-23T22:05:00Z"
ac_total: 18
ac_passed: 18
ac_failed: 0
tests_run: 928
tests_passed: 926
---

# QA Validation: U-081

## Verdict: PASS

All 18 criteria (AC-1 to AC-15, IC-1 to IC-3) are met, six of them with a stated reading. Neither worker refuses a start any more, and the 300 s cap is applied at the four places that ask for a retry. My own gate from a clean tree is green: 928 tests, 0 failures, 2 skipped.

Two Low findings, neither a defect of the shipped code:

- **Q-1 (tests):** the old refusal, put back for automatic backups only, passes every test.
- **Q-2 (behaviour):** with a 30-minute or 1-hour regular schedule, about ten stops in one period can now mean fewer starts for a few hours than before.

**State tested:** the uncommitted working tree on `f6f88f677dbf8e102ab772d6ac3fe83d40642344`. The seven files had the stated blobs before my first run and after my last. Nothing else under `app/` differed from HEAD, and nothing was staged.

**Commit-range commands:** where a criterion names `<start>` and `<end>`, I ran the working-tree form. The orchestrator repeats the plan's section 9, "After the commit", on the commit.

**One correction to the brief.** It asks me to confirm that at each of the four mail-error places the cancellation rethrow comes first. It does not, and it did not before: the four typed `MailException` catches contain no `rethrowIfCancelled`. That call is the first statement of the broad catches, which never reach the cap. AC-12 forbids adding calls, and ruling 129 accepts the consequence (see AC-5).

Short names: `BW`, `RW`, `WR` = `BackupWorker.kt`, `RestoreWorker.kt`, `WorkerRetry.kt` in `app/src/main/java/com/zegoggles/smssync/service/`. `BT`, `RT`, `FX`, `IT` = `BackupWorkerRetryCapTest.kt`, `RestoreWorkerRetryCapTest.kt`, `RetryCapFixtures.kt`, `BackupWorkerIntegrationTest.kt` in `app/src/test/java/com/zegoggles/smssync/service/`. `EV` = `sdlc/artifacts/build/sprints/sprint-025/U-081/evidence`.

## Acceptance Criteria Results

| AC | Status | Evidence |
|----|--------|----------|
| AC-1 a backup start is never refused | PASS (met) | `BW:129` only reads the attempt number, and `BW:135` logs it; no return stands between them and the `try`. Tests `BT:50`, `:53`, `:57` with the assertions at `BT:151-162` passed in my gate. With the old check back (my run of M-R1), attempts 4 and 10 fail. The tests use the tag `MANUAL` only: finding Q-1 |
| AC-2 nor a restore start | PASS (met) | `RW:150`, `:155`: the number is read and logged only. Test `RT:58` passed: success, one row restored, checkpoint cleared |
| AC-3 the cap holds where a run asks for a retry | PASS (met) | Helper `WR:24-32`, called at P1 `BW:158`, P2 `BW:274`, P3 `RW:189`, P4 `RW:264`. Within the cap: `BT:62`, `:69`; `RT:72`, `:79`. Beyond it: `BT:80`, `:87`, `:95`, `:98`; `RT:89`, `:96`, `:104`, `:107`. All passed. My run of M-R7 (no overflow guard) fails exactly the four cases at attempt 64 |
| AC-4 a stopped run, then the next start | PASS (met) | `BT:104` passed: attempt 3 cancelled after one confirmed append; attempt 4 sends the other two; each SMS once; watermark at the newest date. Probe embedded in the log's Runtime Claims. It fails under my M-R1 |
| AC-5 a cancelled run does not meet the cap | PASS (met) | `BW:159-160` and `RW:190-191`: `rethrowIfCancelled` is first in the broad catch, which never calls the helper. Tests `BT:125`, `RT:113` passed; M-R10 and M-R11 (developer's runs) break exactly these. Limit accepted by ruling 129: a stop that surfaces as a `MailException` does reach the helper |
| AC-6 what is logged | PASS (met) | One warning, `WR:28-29`; its text, level and number are asserted at `FX:58-65`. The three mail lines are unchanged (`BW:157`, `:273`; `RW:188`, `:262`); the `starting` lines are at `BW:135`, `RW:155` |
| AC-7 existing cap tests | PASS (met) | `git diff HEAD -- app/src/test` shows `IT` only, 8 added and 5 removed, setup and comment of one test. The three lines of its assertion block (`IT:187-189`) are unchanged. `EV/I2-old.txt`: before the edit it failed because its run succeeded |
| AC-8 failing first | PASS (met) | `EV/I1-red.txt`: 12 of 19 fail, each for its defined reason; 7 guards pass. The log lists all 19 with labels. Judged from the evidence, not repeated; see "Failing-First Evidence" |
| AC-9 each new test detects something | PASS (met) | `EV/mutation-log.md`: 17 `APPLYING`, 17 `restored … clean=yes`, 17 `detected`, no repeat. I searched the 17 result files: each of the 19 new tests fails under at least one. I repeated two injections with the same failing sets |
| AC-10 nothing lost, nothing twice | PASS (met) | The tests of U-067, U-070 and U-074 and `BackupWorkerWatermarkTest` are unedited (no diff) and passed in my gate. The watermark still follows the append: `BW:421-430` |
| AC-11 smallest change | PASS (met, working-tree form) | `BW` and `RW` modified, `WR` new, nothing else under `app/src/main`. I read the whole diff: removed checks, four returns, KDoc, one unused import (`BW:47` at HEAD). The import stays in `RW:58`, where a KDoc link at `RW:734` uses it |
| AC-12 U-074 is not undone | PASS (met, working-tree form) | `rethrowIfCancelled(`: 1 and 1 in `BW`, 4 and 4 in `RW`, HEAD and now. Each follows its `catch` line directly: `BW:160`; `RW:191`, `:266`, `:343`, `:429`. The three U-070 anchor lines occur once each as whole lines |
| AC-13 test counts | PASS (met, working-tree form) | 909 at HEAD, 928 in the working tree; the difference is the 11 tests of `BT:50-125` and the 8 of `RT:58-113`. Counted with `git grep --untracked`, which reads the files on disk, new ones included. The count at the commit is the orchestrator's |
| AC-14 gate | PASS (met with a stated reading) | My clean gate and a separate `:app:assembleRelease`, both `exit=0`; 0 failures, 2 skipped, as at the start. No `@Ignore` in the new files (`BT`, `RT`, `FX`), no change to a build file, design or requirement. The gate at `<start>` is the developer's evidence (`EV/I0-gate.txt`, `EV/I0-junit-totals.txt:1`); I did not repeat it |
| AC-15 device | PASS (met) | **not run: not required.** The criterion asks for exactly this record. In its place stand the tests at `BT:104`, `:125` and `RT:58`, `:113`, and the WorkManager 2.9.1 class files, which I read myself. Nothing here observed a real system stop |
| IC-1 no retry can bypass the cap | PASS (met, working-tree form) | `Result.retry()` occurs once in `app/src/main`: `WR:27` |
| IC-2 the helper is reached from every place | PASS (met) | `internal`, package `com.zegoggles.smssync.service` (`WR:24`); four calls, as under AC-3. No signature, constructor, binding or seam in the diff; `:app:assembleDebug` succeeded |
| IC-3 the contract says what the code does | PASS (met with a stated reading) | Compared sentence by sentence below (`WR:26-31`). Item K-3 still stands in the list of open code until close-out edit X-4, as planned |

## Integration Path Verification

| Component | Entry Point | Call Path | Verified |
|-----------|-------------|-----------|----------|
| `retryOrGiveUp` (`WR:24`), backup | `WorkManagerScheduler`: `scheduleIncoming`, `scheduleRegular` and `scheduleBootup` (through `registerRegular`), `scheduleImmediate`, `scheduleManual` | WorkManager, `BackupWorker.doWork` (`BW:117`), catch at `BW:155-158`; or `executeBackup`, `fetchAndBackupItems`, catch at `BW:271-274` | yes |
| The same, restore | `WorkManagerScheduler.scheduleRestore` | WorkManager, `RestoreWorker.doWork` (`RW:143`), catch at `RW:186-189`; or `executeRestore`, catch at `RW:260-264` | yes |

All these requests set `EXPONENTIAL` backoff from `BACKOFF_INITIAL_SECS` (30 s), so the helper's formula applies to every one of them.

## Behavioral Contract Verification

CNTR-MODERNIZATION-004, version 5.

| Clause | Implementation | Match |
|--------|----------------|-------|
| INV-3: "The effective retry delay MUST never exceed 300s." | `WR:26-27`, the only retry; at most 240 s | yes |
| INV-3: "A start that resumes work the system stopped, or work whose process died, is not a retry." | No attempt check in either `doWork`: `BW:129`, `RW:150` | yes |
| INV-3: "Its wait is WorkManager's own, at most 5h after the last enqueue." | Library: `WorkSpec.calculateNextRunTime` limits the wait to 18,000,000 ms (read in 2.9.1). The app does not touch it | yes |
| INV-3: "when WorkManager would delay that retry by more than 300s, the run returns `Result.failure()` instead of `Result.retry()`. The cap never refuses a start." | `WR:26-31`, called at P1 to P4 | yes |
| Error Handling: "no number of stops refuses a start. Accepted limit: after four stops by the system, the first real mail failure of one-time work ends it as failed without a retry" | `WR:26-31`; stated in the KDoc, `WR:17-20` | yes |

**Does the helper compute the real delay?** Yes. I read these in the 2.9.1 class files:

- The delay is 30 s × 2^(count − 1), added to the last enqueue time.
- The worker receives the count from before its start; the start then raises it by one. A retry of attempt N therefore waits 30 s × 2^N.
- A retry sets the enqueue time to now. A stop does not.
- `onWorkFinished` checks for a stop before it handles the result, so the result of a run that was already stopped is ignored.

## Requirement Scope Coverage

| Requirement | Scope Item | Covered | Evidence |
|-------------|------------|---------|----------|
| BUG-030 | Its ten criteria and two integration criteria, option (e) | yes | The table above; every item has a counterpart in the story |
| REQ-MODERNIZATION-005 AC-3(b) | "30s/300s exponential backoff" | yes | `WR:26-27`; constants unchanged in `app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt:110`, `:118` |
| REQ-MODERNIZATION-015 AC-13 (CR-016) | Counting rule | yes | AC-13 above (`BT:50-125`, `RT:58-113`) |
| DES-MODERNIZATION-005, INV-3 validation row | The cap asserted in both workers, at each place that asks for a retry | yes | `BT:80-98`, `RT:89-107` |

**Capabilities Inventory** (implementation log): every RETAINED item is in the code: the reason and the warning's beginning (`WR:28-31`), the retries at attempts 0 to 3 (`WR:27`), the `starting` lines, the mail lines, the thread refresh before the retry at P4 (`RW:263`), and `rethrowIfCancelled`. Both removals cite a criterion (AC-1, AC-2; AC-6).

**Runtime Claims:** two claims, both with a probe and its output. Both state that the job is cancelled by the test, not by WorkManager. No escape hatch was used.

## Test Results

Five Gradle builds, plus one `--stop` of the daemon they had started. No run used `--refresh-dependencies` or `--write-verification-metadata`. No log shows a refusal by a repository or a lock-file failure.

| # | Run | Duration | Result |
|---|-----|----------|--------|
| 1 | `clean :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:jacocoTestReport` | 2 min 5 s | `exit=0`; 96 classes, 928 tests, 0 failures, 0 errors, 2 skipped |
| 2 | M-R1, the eight classes | 47 s | `exit=1`, 5 of 77 failed, as expected |
| 3 | M-R7, the eight classes | 47 s | `exit=1`, 4 of 77 failed, as expected |
| 4 | Q-1, my own fault, the eight classes | 49 s | `exit=0`, 77 passed: a finding |
| 5 | `:app:assembleDebug :app:assembleRelease` on the restored tree | 56 s | `exit=0` |

**Gate against the developer's evidence**

| Item | Mine | `EV/I5-*` |
|------|------|-----------|
| JUnit totals | 928 / 0 / 0 / 2 | equal |
| New classes | 11 and 8 cases, all passed | equal |
| Package `service` | 1176 of 1342 lines | equal |
| `BackupWorker`, `RestoreWorker`, `WorkerRetryKt` (covered / missed) | 166/16, 217/42, 4/0 | equal |
| Package `preferences` | 448 of 547 | equal |
| Package `activity` | **188** of 1008 | 198: the known pattern of BUG-039, item 4. Recorded, not a finding |
| All other packages; floors | equal; all held | - |

## Injection Spot Checks

The set is the plan's `EIGHT`, which contains `TWO`. Each file was restored from my own copy.

| Id | Why chosen | Blob while applied | Failing set | Restore |
|----|-----------|--------------------|-------------|---------|
| M-R1 | It is the bug itself | `b5270cfb281ff9d6cedb82ce943a034557354199`, as the plan says | Backup `start` at 4 and 10, P2 at 4, `stoppedRun`, `cancelledRun`: equals the plan's set and `EV/mutations/M-R1.txt` | `BW` `e59f4e6dd3293c6f49102c95d4c6c0ef01f201a7`, SHA-256 equal |
| M-R7 | The guard against overflow is the one part whose loss no ordinary attempt number shows | `95f38f7f911082e4e17b0d2b8d28b79fb6f61d32`, as the plan says | P1 to P4 at 64: equals the plan's set and `EV/mutations/M-R7.txt` | `WR` `ae5fc6aa8ce74874a9f942ea973640f10f9d42c2`, SHA-256 equal |
| Q-1 | See below | `5a0fa921498f629ca025900a50191fd4e62652a3` | **None** | `BW` `e59f4e6dd3293c6f49102c95d4c6c0ef01f201a7`, SHA-256 equal |

### Q-1 (Low, test gap): the refusal of automatic backups would not be noticed

**The fault.** Directly below `BW:129` I put the old check back with one more condition, `backupType.isBackground()`. Regular, incoming and third-party backups would again be refused at the fifth start.

**The result.** All 77 tests pass. The rest of the 928 cannot catch it either (derived from a search, not run): no test outside these eight classes builds a worker at attempt 4 or later.

**Why it matters.** Automatic backups are the runs Android stops, so they are the reason for this story. All 11 new backup tests use the tag `MANUAL` (`BT:206`). The older tests at attempt 4 use no tag, which counts as automatic, but they expect a failure anyway.

**The shipped code is right:** it has no branch on the type there. But story U-083 inserts a rule for automatic backups at exactly this line.

**The test that would catch it:** `start_afterManyAttempts_backsUp` at attempt 4 with the tags `REGULAR`, `INCOMING` and `BROADCAST_INTENT`. Suggested home: U-083. The code review reached the same gap by reading (its F-1).

## Failing-First Evidence

`EV/I1-red.txt` agrees with the plan's section 5: six refused starts, two missing `checkSettings` calls and four plain retries. That is 12 failures, each for its stated reason.

**The seven guards, and what made each fail**

| Guard | Injections |
|-------|------------|
| Backup `start_afterManyAttempts_backsUp_attempt64` | M-R13 |
| `ownRetry_withinCap_retries_p1`, `_p2`, `_p3`, `_p4` | M-R8, each of the four |
| `ownRetry_beyondCap_fails_p1_attempt4` | M-R3, M-R9, M-R12 |
| `ownRetry_beyondCap_fails_p3_attempt4` | M-R5, M-R9, M-R12 |

None has the answer "none".

## Regression Results

**The edited test,** `doWork_backoffCapExceeded_returnsFailureWithReason` (`IT:177`):

- **What it asserted before and asserts now:** the same. The result is a failure with the reason `backoff_cap_exceeded`.
- **What changed:** the run it is asserted about. Before, nothing went wrong in the run and the start alone was refused, "without calling the transport at all". Now all backup types are off, so the run ends in a `MailException` and asks for a retry.
- **Right by version 5:** yes. "when WorkManager would delay that retry by more than 300s, the run returns `Result.failure()` instead of `Result.retry()`. The cap never refuses a start."

No other existing file under `app/src/test` differs from HEAD.

## The Three User Cases

Traced through the code and the library's class files; none was run on a device. The delays are WorkManager's minimum. Connection time comes on top, and Android may add its own delay.

| Case | Before | Now |
|------|--------|-----|
| **(a) Regular backup, stopped four times, then allowed to run** | Four starts. The fifth is refused without work, and the rest waits one interval (2 h by default) | **Better.** The fifth start works. It may begin 240 s after the last enqueue, which for a regular backup is the end of the previous period and so long past |
| **(b) Mail server down for an hour** | Tries at 0, 30, 90 and 210 s. The start at 450 s is refused; failed | **Same or slightly better.** The start at 450 s is a real fifth try, then failed with the same reason |
| **(c) Restore, mail error after half the messages** | One run, no retry, reported as success | **The same.** The transport turns each fetch error into a skipped message (`app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java:307-312`), so the helper is never reached |

**Lost or duplicated?**

- **(a)** Nothing is lost: each start continues above the watermark. A message whose upload was cut off before its confirmation can be sent twice, as before; more starts give slightly more occasions.
- **(b)** Nothing is lost, because the watermark does not move. After giving up, a regular backup tries again one interval later with a fresh count. An incoming one waits for the next message or the regular backup. A manual one shows a general error. With no new message the backup reports success without contacting the server.
- **(c)** The second half is missing on the phone, still on the server, and the checkpoint is cleared. A new restore starts from the beginning and skips rows already there. This is BUG-036. If the error comes while logging in or listing messages instead, the restore runs up to five times as in (b).

**The stated limitation is confirmed.** After four stops the next run is attempt 4. A mail error then gives 480 s, so `WR:28-31` returns the failure, and one-time work ends without a retry. The story tells the owner, under "Not in this story / accepted limitation". Fewer stops also cost retries: after k stops, 4 − k are left. The story says this only in general words ("stops still bring the end nearer").

### Q-2 (Low): a regular backup with a short interval and many stops

Before, the refusal at the fifth start also ended the period and set the count back to 0. Now the count goes on rising, and WorkManager makes stopped work wait: after 9, 10 and 11 starts, until 128, 256 and 300 minutes after the last enqueue.

With a 30-minute or 1-hour schedule and about ten stops within one period, a gap of up to about two hours can follow. The old code would have started again after the next interval. With the default of 2 hours the effect is small: the longest gap is 128 instead of about 120 minutes.

Nothing is lost, incoming backups are separate work, and after 300 minutes no wait is left. BUG-030 (consequence 1) accepted the waits, but its reason, "still better than today, where the work ends", is not true for periodic work with a short interval. One sentence in the close-out is enough. Ten stops in one period are unlikely; how often stops happen is not known.

## Open Items, Limitations and Hand-overs

| # | Item | Receiver |
|---|------|----------|
| 1 | "After the commit" commands of the plan's section 9 | Orchestrator, before X-4 |
| 2 | X-4 of CR-018: delete item K-3. Its old text stands exactly once as a whole line in the contract. To be applied only after item 1 | Orchestrator, at the close |
| 3 | Q-1: start tests at attempt 4 for the automatic types | U-083 (suggested) |
| 4 | Q-2: one sentence on short intervals and many stops | Decision appendix, or a note in BUG-030 |
| 5 | Its rule goes directly above `val runAttempt = runAttemptCount`; start blob of `BackupWorker.kt` as above; the outdated KDoc of `WorkManagerScheduler.kt` | U-083 (both noted in its story) |
| 6 | The retry-cap tests as regression tests; `setBackoffForSystemInterruptions()` stays off; keep a log that shows attempt 4 or later | U-073 (in its text) |
| 7 | A test that ties the helper's arithmetic to WorkManager's real delay | U-073. Its text does not contain it: my search for the delay formula and for `calculateNextRunTime` there found nothing (the code review, F-2, says the same) |
| 8 | Imprecise comments in `BackupWorkerIntegrationTest.kt:166` and `RestoreWorkerIntegrationTest.kt` | U-084 |
| 9 | `integration_contracts: []` in the story's front matter (the plan's SC-5, accepted) | Orchestrator |
| 10 | A restore that loses its connection reports success; its line references into `RestoreWorker.kt` have moved | BUG-036 |

**Accepted limitations:** stops use up the app's own retries; a stop that arrives as a mail error at attempt 4 or later writes the cap line; at attempt 4 the log says "retrying" and then "backoff cap exceeded"; nothing limits the number of starts, so a run that kills its process every time is started again and again.

**Seen during my runs, not my doing:** at 21:58:12Z the story's status changed from `in-progress` to `review`, in the story file and the sprint plan. The two review files appeared at that time.

The code review and the security review are both PASS. I read the first, and searched the second for its findings, only after my own runs; neither reports anything that contradicts a status above.

## What I Did Not Verify

- The workers under a real WorkManager, a real stop by the system, or a process death. All of this rests on reading the library.
- The gate at the start commit, the red run and 15 of the 17 injections: judged from the developer's evidence.
- That Q-1 passes the full suite: 77 tests were run, the rest is derived.
- WorkManager 2.12.0 (story U-073).
- What the screen really shows after a capped manual run; I read only the mapping to the error state.
- The commit itself: it does not exist yet.
