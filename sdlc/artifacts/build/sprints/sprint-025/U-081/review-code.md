---
artifact_type: review-code
story_id: "U-081"
verdict: "PASS"
agent: "Code Reviewer"
timestamp: "2026-12-23T21:58:00Z"
blockers: 0
warnings: 3
---

# Code Review: U-081

## Verdict: PASS WITH FINDINGS

Neither worker refuses a start any more. All four places that ask for a retry go through one helper, whose arithmetic is right for every attempt number WorkManager can produce. Nothing Critical, High or Medium was found. None of the three user cases ends worse than before. Three Low findings are test and hand-over gaps with a home in later stories; nothing needs to change in this story's code.

| Aspect | Status |
|--------|--------|
| Contract compliance (CNTR-MODERNIZATION-004 v5) | Met; item K-3 can go (X-4) |
| Test coverage | Good; gaps in F-1 and F-3 |
| Code quality | Good |

Reviewed: the working tree on `f6f88f67`. All seven files had the expected blobs at 21:54Z, and the three production files again at 21:56Z and 21:57Z. The text was read from the orchestrator's copy, whose blobs are the same.

## Findings

Paths without a folder are under `app/src/main/java/com/zegoggles/smssync/service/` or `app/src/test/java/com/zegoggles/smssync/service/`.

### Blockers

None.

### Warnings (Low)

| Id | Severity | Place | Finding | Why it matters | Suggested fix and owner |
|----|----------|-------|---------|----------------|-------------------------|
| F-1 | Low | `BackupWorkerRetryCapTest.kt:206` | Every backup start test at attempt 4 or later uses the tag `MANUAL`. `INCOMING` and `REGULAR` are only tested at attempt 0 (`BackupWorkerForegroundTest.kt:158-159`, `:197-198`). A start check for automatic types only would pass all 928 tests. | Automatic backups are the runs the system stops, so they are the reason for this story. The code has no such branch today, but U-083 adds a type-dependent early return at exactly this line, and its planned tests with auto backup on also use attempt 0 only. | U-083: run `autoBackupOn_startingIncoming_backsUp` and `…Regular…` at attempt 4 as well. Classification: defer-justified — the shipped code is right, and U-083 edits and tests this line next |
| F-2 | Low | `sdlc/artifacts/build/sprints/sprint-025/U-073-runtime-libraries-latest-stable.md:199`, `:389` | The plan's hand-over (section 9) suggests a test that ties the helper to the library's real delay. U-073 does not contain it: AC-23 names only the existing retry-cap tests, and its hand-over item 5 only `setBackoffForSystemInterruptions()` and the device log. | If a WorkManager version changes the formula, no test notices, and INV-3 breaks silently. | U-073: add the suggestion. A simpler form exists: `WorkSpec.calculateNextRunTime` is a pure function with the same parameter list in 2.9.1 and 2.12.0. Called with count N + 1 it needs no clock and no attempt control. It is library-internal, as is the `WorkSpec` access the scheduler tests already use. Classification: defer-justified — the risk begins with U-073's library change |
| F-3 | Low | `BackupWorker.kt:267-277`, `:474-481` | No test asserts the result of `BackupWorker` for a refused login (`auth_failed`), a missing permission or a failed token refresh. `LateVisibleSmsBackupTest.kt:216-218` provokes a refused login but checks only the data. Returning `retryOrGiveUp` in those catches would pass all tests. | A wrong password would be tried five times instead of once, which can lock a mail account. Older than this story; its criterion "which exceptions lead to a retry" is protected only by reading. `RestoreWorker` has the login test (`RestoreWorkerIntegrationTest.kt:157-162`). | One test per mapping, in the next story that edits these catches (candidate: U-086, whose AC-4 already ends runs in these ways). Classification: defer-justified — lines unchanged here |

### Observations (Informational)

| Id | Place | Observation | Owner |
|----|-------|-------------|-------|
| O-1 | `BackupWorker.kt:129` | **Many stops, short interval.** Before, the refusal at the fifth start also ended the period and reset the count. Now the count keeps rising, and WorkManager holds stopped work until 8, 16, 32, 64, 128, 256 and then 300 minutes after the last enqueue (attempts 5 to 11 and later). With a 30-minute regular interval and a backlog stopped about ten times, this can give fewer starts between about hour 2 and hour 5 than before. After that no wait is left, and progress is faster than before. With the default of 2 hours I see no such window. The story and contract state the 5 h wait, but not this comparison. No message is lost. | Orchestrator: one sentence in the close-out is enough. defer-justified — accepted consequence 1 of BUG-030 |
| O-2 | `WorkerRetry.kt:26` | A negative count is not clamped: −1 to −5 give a retry, −6 a failure. WorkManager cannot produce one (it starts at 0 and only adds 1 or resets), and the plan records the choice (2.3). No exception for any `Int`. | None |
| O-3 | `RestoreWorker.kt:263` | The thread refresh before the retry at P4 is asserted by no test; only the check tool's text count protects it. By reading, no row can have been inserted when P4 is reached, because the transport turns fetch errors into skipped messages. | BUG-036's fix makes this line live and should test it |
| O-4 | `evidence/tools/u081_check.py:144-152` | In the 17 injection runs the tool compares test names only; failure reasons are checked for the RED and OLD runs. It also counts a skipped test as failed. I read all 17 result files: every failure has the reason the injection should cause, and none is a skip. | Tool of the next story |
| O-5 | `BUG-036`, `BUG-040` | Both quote `RestoreWorker.kt` lines from before this change; later lines moved up by 8. BUG-040 lists "the retry cap (`:150-158`)" as a way to leave a checkpoint behind. That way still exists, now at `:189` and `:264`. | Re-anchor when those stories are planned |
| O-6 | Story front matter, `integration_contracts: []` | Still empty, although ruling 129 accepted concern SC-5 (add CNTR-MODERNIZATION-004). | Orchestrator, at the close |
| O-7 | `BackupWorkerIntegrationTest.kt:166`; `RestoreWorkerIntegrationTest.kt:110`, `:115-116`; `WorkManagerScheduler.kt:58-62` | Comments still describe the old start check. Known (SC-2). The hand-overs exist and quote the right lines: U-084's plan, item 9, and U-083's plan, E-6. | U-084, U-083 |

## 1. The Fix

**Arithmetic.** I computed the helper for attempts 0 to 199,999 and for the largest `Int`: retry for 0 to 3, failure for everything above. `30 shl 32` does not overflow. The old check also let attempts 59 to 67 and 123 to 131 start, not only 64.

**Does it mirror WorkManager 2.9.1?** Yes. I read this in the library's class files from the local Gradle cache, not from memory:

| Fact | Where |
|------|-------|
| Delay = initial delay × 2^(count − 1), at most 18,000,000 ms (5 h), added to the last enqueue time | `WorkSpec.calculateNextRunTime`, `WorkRequest.MAX_BACKOFF_MILLIS` |
| The worker is given the count from before the start; then the count rises by 1. So after attempt N the count is N + 1 and the delay is 30 s × 2^N | `WorkerWrapper`: count read at offset 363, `trySetRunning` at 573 |
| A retry sets the enqueue time to now, so the full delay follows | `rescheduleAndResolve` |
| Success or failure of periodic work resets the count to 0 | `handleResult`, `resetPeriodicAndResolve` |
| The stop check comes before the result is handled | `onWorkFinished` |

The 2.12.0 source has the same formula. *Inferred, not observed:* the timing on a phone, where Android may add its own delay.

**The four places**

| Place | Order now | Verdict |
|-------|-----------|---------|
| P1 `BackupWorker.kt:155-158` | log line, helper | right |
| P2 `BackupWorker.kt:271-274` | log line, helper | right, same as P1 |
| P3 `RestoreWorker.kt:186-189` | log line, helper | right, same as P1 |
| P4 `RestoreWorker.kt:260-264` | log line, thread refresh, helper | right; the refresh stood there before |

These typed `MailException` catches have **no** cancellation rethrow, and had none before. The rethrow is the first statement of the broad catches, which never call the helper. A cancellation is not a `MailException`, so it cannot reach the cap. A lost network that arrives as a `MailException` can; ruling 129 accepts that.

**No start is refused.** In both `doWork` bodies `runAttempt` is only assigned and logged (`BackupWorker.kt:129`, `:135`; `RestoreWorker.kt:150`, `:155`). The only early return left is "nothing to restore" (`RestoreWorker.kt:165`).

**After four stops.** The limitation is confirmed: the first real mail error of one-time work then ends it as failed. For the periodic backup the failure resets the count, so the next period starts at attempt 0 with all four retries.

**Texts.** The reason string and the new log line hold a worker name and numbers only: no account, server name or message content.

## 2. The Three User Cases

Delays are WorkManager's minimum; connection timeouts come on top.

| Case | Before | After | Lost or duplicated | What the user is told |
|------|--------|-------|--------------------|-----------------------|
| (a) Regular backup, stopped four times, then allowed to run | Four starts. The fifth is refused without work; the rest waits for the next period (2 h by default) | The fifth start works, at the earliest 240 s after the last enqueue, and finishes. **Better** | Nothing lost. Each start continues above the watermark. An upload cut off before its confirmation can be sent twice, as before | Nothing, before and after (BUG-032) |
| (b) Mail server down for an hour | Tries at 0, 30, 90 and 210 s; the start at 450 s is refused; failed | The start at 450 s makes a real fifth try, then fails with the same reason. **Same, or better** if the server is back by then | Nothing lost: the watermark moves only after a confirmed append. A regular backup tries again one interval later with a fresh count; an incoming one waits for the next message or the regular backup | Automatic: nothing. Manual: "Error" without the reason, if the screen is still open. Same as before |
| (c) Restore, mail error after half the messages | The transport swallows the error, the remaining messages are skipped, the checkpoint is cleared, success is reported. One run, no retry | **The same.** The helper is not reached (BUG-036) | The second half is missing. A new restore starts from the beginning and skips rows already there | A finished restore, which is wrong. Same as before; the story's notes say so |
| (c′) The same restore, error while logging in or listing messages | Retries after 30, 60, 120, 240 s; fifth start refused; failed | The fifth start makes a real try. **Same or better** | Nothing. A checkpoint from an earlier stopped run stays, as before (BUG-040) | "Error" without the reason. Same as before |

## 3. The Contract, Version 5

| Sentence | Realised by |
|----------|-------------|
| INV-3: "The effective retry delay MUST never exceed 300s." | `WorkerRetry.kt:26-27`, the only retry in `app/src/main`; at most 240 s |
| INV-3: "A start that resumes work the system stopped, or work whose process died, is not a retry." | No attempt check in either `doWork` |
| INV-3: "Its wait is WorkManager's own, at most 5h after the last enqueue." | Library, confirmed in 2.9.1 |
| INV-3: "when WorkManager would delay that retry by more than 300s, the run returns `Result.failure()` instead of `Result.retry()`. The cap never refuses a start." | `WorkerRetry.kt:26-31`, called at P1 to P4 |
| Error Handling: "a run whose retry would be delayed by more than 300s returns `Result.failure()` instead (INV-3)" | The same |
| Error Handling: "no number of stops refuses a start. Accepted limit: after four stops by the system, the first real mail failure of one-time work ends it as failed without a retry" | The same; stated in the KDoc, `WorkerRetry.kt:17-20` |

- **X-4:** its old text stands exactly once in the contract (`:312`). It can be deleted after the commit, under the conditions of plan section 8.1.
- **Still open in version 5:** K-4 (U-083) and the `observe()` gap the contract itself records. I found nothing else in the sentences on retry, cap and stops. I did not re-check the rest of the contract against the code.
- REQ-MODERNIZATION-005 AC-3(b) and DES-MODERNIZATION-005 (`:288`, `:383`, `:465`) agree with the code.

## 4. The Tests

- **They use the real workers.** All 19 call `doWork()` on a worker built with `TestListenableWorkerBuilder.setRunAttemptCount`. None calls the helper or repeats its formula. P2 and P4 are proved reached by the count of `checkSettings` calls.
- **Guards.** The seven are meaningful. I checked these three against the injection results:

| Guard | Fails under | With the message |
|-------|-------------|------------------|
| `start_…_attempt64` | M-R13 | expected success, was `failure(backoff_cap_exceeded)` |
| `ownRetry_withinCap_retries_p2` | M-R8 | at attempt 3: expected retry, was the failure |
| `ownRetry_beyondCap_fails_p1_attempt4` | M-R3, M-R9, M-R12 | was retry; no cap entry; was retry |

- **The red run** has 12 failures, each for the reason its label gives.
- **The edited test:** only the setup and comments of `doWork_backoffCapExceeded_returnsFailureWithReason` changed. Its three assertions are untouched, and so is the rest of the file. The new setup matches the contract: the run now really asks for a retry.
- **Fixtures:** no shared mutable state between tests, no sleeps, and the log is cleared in `setUp` and in each loop pass. No timing risk seen.
- **Limit:** cancellation comes from the test's own job, not from WorkManager. The log says so.

## 5. The Seventeen Injections

They are the right faults, and each observed failing set supports its claim, by name and by message. M-R13 is needed: without it nothing would break `…attempt64`.

**Faults that all 928 tests would still pass** (derived by reading; none was run):

| Fault | Finding |
|-------|---------|
| A start check for `INCOMING` and `REGULAR` only | F-1 |
| `retryOrGiveUp` in the backup's login, permission or token catches | F-3 |
| The library's formula changes | F-2 |
| A clamp that treats only attempts from 64 on specially: 59 to 63 would overflow into a retry | Not worth a test; the present clamp covers them |
| The thread refresh at P4 removed | O-3 |

These would **not** pass: the helper used at three of four places (M-R3 to M-R6), an off-by-one either way (M-R8, M-R12), a changed constant (constants tests). Equivalent, so not faults: any limit of 240 to 479 s, any clamp from 4 to 58.

## 6. The Check Tool

- **Blind passes:** I found none in either mode. A missing file, class or known test, an unknown new test, and an unexpected pass or failure each make it exit 1. It cannot tell old result files from new ones; the shell function deletes them before each run.
- **By message or by name:** by message for RED and OLD, by name for the rest (O-4).
- **Truth's nested failure class:** confirmed. The class name (`Platform$ComparisonFailureWithFacts`) is only printed (`:149`), never compared, so it cannot be misread.

## 7. Scope

| Check | Result |
|-------|--------|
| Files that differ from HEAD outside `sdlc/` | The three modified and four new files, nothing else; nothing staged |
| Build, lint and verification files | Unchanged |
| `rethrowIfCancelled(`, start and now | 1 and 1; 4 and 4 |
| The three named lines of `BackupWorker.kt` | Once each, start and now |
| `Result.retry()` in `app/src/main` | Once, `WorkerRetry.kt:27` |
| `effectiveDelaySecs`; `backoff_cap_exceeded` in `app/src/main` | None; two lines, both in `WorkerRetry.kt` |
| `@Test` count | 928 = 909 + 19 |

`sdlc/.skill-context.json` is also untracked. It is not part of this story; leave it out of the commit.

## 8. What the Next Stories Inherit

| Story | State |
|-------|-------|
| U-083 | Its anchor `val runAttempt = runAttemptCount` stands once (`BackupWorker.kt:129`), and its predicted start blobs for `BackupWorker.kt` and `WorkManagerScheduler.kt` are right. See F-1 |
| U-082 | Edits no worker. The five `BackupWorker.kt` texts it relies on are still there |
| U-084 | Its start blob for `RestoreWorker.kt` is right, and its quoted comment lines are still right |
| U-086 | Expects the start check gone and the helper present: both true. It locates places by text |
| U-073 | The retry-cap tests are named; the suggested arithmetic test is missing (F-2) |
| BUG-036 | Path unchanged. Its fix can call the helper at P4 |
| BUG-040 | Slightly better: a fifth start can now finish and clear the checkpoint, where the refusal always left it. A capped failure still leaves one |

## Checklists

**Integration.** Workers are started through `WorkManagerScheduler`; the helper is called at `BackupWorker.kt:158`, `:274` and `RestoreWorker.kt:189`, `:264`. No signature, constructor or binding changed, and there is no dead code.

**Capabilities Inventory.** Present. Every RETAINED item was found in the code, and both removals cite a criterion.

**Runtime Claims.** Two claims, both with a probe that ran. The design is adequate for what is claimed: the real `doWork`, a real cancellation, and injections that make it fail. The limits (no WorkManager, no process death) are stated. The story's other criteria on runtime behaviour, AC-4 and AC-5, are covered by these two. No escape hatch was used, and no probe wrote into the sibling plugin repository. UNVERIFIED claims: none.

## What I Checked, and How

- Read in full: the story, the plan except its embedded code listings (compared through the blobs instead), the implementation log, the helper, both workers, the three new test files, the check tool, the mutation log, the red run and all 17 injection results.
- Read in part, by search: the contract, CR-018, BUG-030, BUG-036, BUG-040, the texts of U-073, U-082, U-083, U-084 and U-086, the scheduler, the view model, the mail transport and the existing worker tests.
- Computed the helper's and the old check's results in a scratch script outside the repository.
- Read WorkManager 2.9.1 class files and the 2.12.0 source from the local cache.

## What I Did Not Check

- I ran no build, test, injection or device. Test, coverage and gate results are the developer's evidence.
- Behaviour under a real WorkManager or a real system stop.
- "Who is told" beyond the mapping in `MainViewModel.kt`; the display text is the plan's reading.
- Whether the mail server lists messages in the same order on each restore run.

## Phase Completion Report
---
story_id: "U-081"
phase: "review/code-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-081/review-code.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 3
errors: []
notes: "The fix is right at all four places and no user case ends worse. Three Low findings, all deferred: automatic backups untested at high attempts (U-083), the arithmetic test missing from U-073, backup login and permission results untested."
---
