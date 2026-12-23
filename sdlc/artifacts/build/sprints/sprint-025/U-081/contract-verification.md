---
artifact_type: gate-result
gate: contract-verification
gate_id: "contract-verification"
checkpoint: plan-gate
story_id: "U-081"
verdict: PASS
severity: blocking
iteration: 1
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-23T02:50:00Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-081/plan.md (iteration 1, blob 0a60bad77a80acbd25a061084cc631a7a64f673b)"
base_commit: "9a455b6b"
contracts_checked:
  - CNTR-MODERNIZATION-004 (version 5, approved; read in full)
designs_checked:
  - DES-MODERNIZATION-005 (every line on backoff, retry, cap and attempts)
requirements_checked:
  - REQ-MODERNIZATION-005 (AC-3(b) and the note of CR-018)
blockers: 0
---

# Gate Report: contract-verification — U-081

## Verdict: PASS

- **Blockers:** none, for the planner or the orchestrator.
- After this story the code is at version 5 for everything K-3 names. X-4 can be applied when the story closes.
- No sentence of the contract, the design or the requirement describes the cap, the backoff or the failure differently from
  what the plan builds.
- **For the orchestrator:** one dated note and one frontmatter entry for the story (section 5).
- **For the planner, optional:** one command to add after the commit (O-1), one more search for X-4 (O-2).

**How this was checked.** I applied E-1 to E-9 to the `HEAD` files in a scratch folder outside the repository and extracted
the five new files from the plan. Each old text occurs once, and all eight results have the blobs the plan states. The
searches below ran on those results. WorkManager's rules were read again by me in the 2.9.1 bytecode and the 2.12.0
sources. Nothing was compiled or run with Gradle.

## 1. Criteria to steps

| Criterion | Step and evidence | Shows the criterion? |
|-----------|-------------------|----------------------|
| AC-1 | `start_afterManyAttempts_backsUp_attempt4`, `_10`, `_64` (I1, I2): success, one append, watermark, no cap line | Yes. A separate test per attempt gives the fresh provider and preferences |
| AC-2 | `start_afterManyAttempts_restores`: row inserted, success, calls `write 0`, `clear` | Yes |
| AC-3 | `ownRetry_withinCap_…` p1 to p4 at 0 to 3; `ownRetry_beyondCap_…` p1 to p4 at 4 and 64 | Yes. P2 and P4 also count one `checkSettings` call |
| AC-4 | `stoppedRun_thenAttempt4_…`: attempt 3 cancelled after its first append, then attempt 4 | Yes: every id once and in order, watermark at the newest date |
| AC-5 | `cancelledRun_atAttempt4_endsCancelled`, both workers; M-R10, M-R11 | Yes: cancelled, no `Result`, one information line, no cap line |
| AC-6 | `assertGivenUp` (one entry, `WARN`, its beginning), `appLines`; M-R9 | Yes. The three `MailException` lines are also counted in the source (`u081_check.py`) |
| AC-7 | E-9; I2 step 2 (the old test fails because the run succeeds); I5 `changed-tests-end` | Yes. E-9 touches comment and setup only; the three assertions are outside its text |
| AC-8 | I1, with the reason of each red test checked by the tool; labels in the log | Yes |
| AC-9 | I3, I4, table 4.8 | Yes. By my reading each of the 19 tests is in at least one failing set. All nine story injections are present |
| AC-10 | `$REG` and `$EIGHT` at I2; all classes at the I5 gate | Yes. `WorkManagerCancelCollectorTest` (story U-074) runs only in the gate, which is enough |
| AC-11 | I2 step 3, I5 step 3, "After the commit" | Yes. The blobs fix the content, not only the file names |
| AC-12 | Rows `AC-12 …` and `M-L…` at I0 and I5; "After the commit" | Yes. On the applied files: 1 and 4 |
| AC-13 | I0 step 2 with commit id; "After the commit"; I5 step 4 lists the names | Yes |
| AC-14 | Gates at I0 and I5; `must-be-empty-end`; `ignore-exit` | Yes, in the working-tree form. The committed form of the diff is missing (O-1) |
| AC-15 | Section 6.1 | Yes; the wording for the QA record is given |
| IC-1 | I5 step 3; "After the commit" | Yes. On the applied files: one line, in `WorkerRetry.kt` |
| IC-2 | `retryOrGiveUp(` found five times; build; M-R3 to M-R6 | Yes |
| IC-3 | Table 8.1, read again at I5 step 4 | Yes. All four rows of the story's hand-over table are covered |

**BUG-030.** Its AC-1 to AC-3 and AC-5 to AC-10 are the story's criteria under other numbers. Its AC-4 (no knowledge of what
ended the earlier starts; "The KDoc of the new helper says so") is met by the second and third paragraph of the KDoc in 3.1.
Its IC-2 (version 5 approved first) is met. **Ruling 93** is met: the start checks go (E-3, E-6), and the same rule stands
where a run asks for a retry (E-4, E-5, E-7, E-8). The extension function instead of BUG-030's sketch is a free choice; the
bug calls the sketch advisory.

## 2. Is the code at version 5 for everything K-3 names?

| K-3 says of today's code | After the plan |
|--------------------------|----------------|
| "both workers refuse a start from attempt 4 on (the fifth start) with `Result.failure()`, before any work" | Gone. `runAttemptCount` is read once in each worker, for the `starting` line |
| "return a plain `Result.retry()` at their four `MailException` catches" | Gone. All four call the helper |

| Passage K-3 lists as affected | Agrees? |
|-------------------------------|---------|
| INV-3, last sentences: "A start that resumes work the system stopped, or work whose process died, is not a retry. Its wait is WorkManager's own, at most 5h after the last enqueue." | Yes. No start is refused; the wait is `lastEnqueueTime + min(30 s × 2^(count − 1), 5 h)`, read in both versions |
| INV-3, realization: "when WorkManager would delay that retry by more than 300s, the run returns `Result.failure()` instead of `Result.retry()`. The cap never refuses a start." | Yes |
| Error Handling: "a run whose retry would be delayed by more than 300s returns `Result.failure()` instead (INV-3)" | Yes |
| Error Handling: "no number of stops refuses a start. Accepted limit: …" | Yes |

**X-4.** Its old line equals the contract's K-3 line character for character. The plan's condition (8.1) is the story
`done`, one line for `Result.retry()`, and none for `effectiveDelaySecs`. It is exact enough:
- The second search is for the old check's **variable**, which occurs only in the two old checks. The constants
  `BACKOFF_INITIAL_SECS` and `BACKOFF_MAX_SECS` stay and must not be searched for.
- The searches alone would miss a start check written in another way (M-R13 is one). The condition "`done` after its reviews
  and QA" covers that, because AC-1, AC-2 and AC-5 then passed. O-2 adds a direct search.
- K-4 stays, so the list and its first line stay.

## 3. Sentences compared

| Source | Sentence | What the plan builds | Result |
|--------|----------|----------------------|--------|
| Contract INV-3 | "exponential, 30s initial, capped at 300s" | Scheduler unchanged; `30 shl N` against 300; retries wait 30, 60, 120, 240 s | Agrees |
| Contract INV-3 | "The effective retry delay MUST never exceed 300s." | The last retry allowed is that of attempt 3, 240 s | Agrees |
| Contract, Error Handling | "For periodic work WorkManager does not record `FAILED`; the work waits for its next period." | Plan 1.2, success/failure row | Agrees |
| Contract, Breaking change policy | "the worker-side 300s cap mechanism" is non-breaking | No signature or constant changes | Agrees |
| DES-MODERNIZATION-005, mapping row | "the cap never refuses a start (CR-018)" | E-3, E-6 | Agrees |
| DES-MODERNIZATION-005, INV-3 validation row | "retries at attempts 0 to 3 and returns `Result.failure()` with the reason `backoff_cap_exceeded` at attempts 4 and 64, after it has done its work" | The same name and numbers. "After it has done its work" is asserted at P2 and P4 at both attempts, at P1 and P3 at 64; there attempt 4 must stay a guard | Agrees |
| DES-MODERNIZATION-005, same row | "a backup and a restore that start at attempt 4 with nothing failing succeed; a backup stopped at attempt 3 and started again at attempt 4 continues above the watermark" | The tests of AC-1, AC-2, AC-4 | Agrees |
| DES-MODERNIZATION-005, Trade-offs | "a run whose retry would wait longer ends as failed, and no start is refused" | The same | Agrees |
| REQ-MODERNIZATION-005, note of CR-018 | "a run whose retry would wait more than 300s ends as failed instead, and no start is refused because of the starts before it" | The same. For periodic work "failed" is the run's result; the contract states that WorkManager does not record it | Agrees |

The reason `backoff_cap_exceeded` is named in the design, the bug and the story, not in the contract. The log line is named
only in the bug and the story; its beginning is kept.

## 4. The accepted limitation, side by side

| | Story | Contract |
|---|-------|----------|
| Trigger | "after four stops by the system, the first real failure of one-time work (a mail error that would otherwise be retried)" | "after four stops by the system, the first real mail failure of one-time work" |
| Effect | "ends it without a retry, as failed with the reason `backoff_cap_exceeded`" | "ends it as failed without a retry" |
| Loss | "Nothing confirmed is lost: the next trigger continues above the watermark." | "nothing confirmed is lost, and for a backup the next trigger continues above the watermark" |
| `REGULAR` | "the next run comes one interval later" | "the work waits for its next period" (first bullet) |

The same terms in substance. The contract's "for a backup" is the more careful form, because a restore has no trigger; the
plan says so (1.2). "After k stops only 4 − k retries" stands in the plan only. It follows from the contract's sentence "Stops
therefore lengthen the delay of a later retry", and I confirmed it from the library's formula. No correction is needed.

## 5. The six scope concerns (ruling 129)

| # | Departs from a criterion or the contract? | Note needed |
|---|-------------------------------------------|-------------|
| 1 A stopped run that ends in a `MailException` writes the cap line | **No** (below). Only the heading of AC-5, "a cancelled run does not meet the cap", is wider than its text | Yes, N-1 |
| 2 Imprecise comments go to U-083 and U-084 | No. AC-11 and AC-7 forbid the files. CR-018's list of leftovers names U-076, U-081 and U-083 together for code and javadoc, so U-083 may take the scheduler's KDoc | In U-083 and U-084 |
| 3 22 Gradle runs | No. "The plan's figures govern." M-R13 is needed by AC-9 (attempt 64) | No |
| 4 A third test file | No. AC-7 allows "new files"; the table under Affected Code has working names | No |
| 5 Version 4 in the text, empty `integration_contracts` | No criterion fails: start condition 3 and IC-3 already speak of version 5. But the pipeline's check "all contracts listed are approved" checks nothing while the list is empty | Yes, N-1 and the frontmatter |
| 6 "retrying", then "backoff cap exceeded" | No. AC-6 says the `MailException` lines "stay as they are" | No |

**Concern 1, the rule.** Contract, "What the worker does when its job is cancelled": "An exception that is caught by its own
type before that (`MailException`, `RequiresLoginException`, in a backup also `SecurityException`) **keeps its mapping**, and
a run that meets no further cancellation check may finish normally; **WorkManager does not apply the `Result` of a stopped
run**." The mapping of a `MailException` is the first bullet of Error Handling: a retry, or `Result.failure()` when the retry
would wait more than 300 s.

**Decision: not contradicted.** The run follows exactly that mapping, and WorkManager drops the result (2.9.1:
`onWorkFinished` asks for the stop before `handleResult`; 2.12.0: the stop surfaces as `Resolution.Stopped`). The work
returns to `ENQUEUED` as the next bullet says. Only the log line can mislead, and ruling 85 deals with that.

**One limit of the words "although WorkManager ignores the result"** (story, Technical Context; plan 2.2). They hold only if
the stop reached WorkManager **before** `doWork` returned. When the network goes away, the socket error can come first. Then
the run is not a stopped run, and WorkManager applies the failure: at attempt 4 or later one-time work ends. The contract
is right as it stands, because it speaks of "a stopped run"; this case is its accepted limit. The other gate asks the planner
to say it (S-1).

**N-1, proposed note** for the story, under "Notes":

> **Note (2026-12-23, ruling 129).** This story is built against CNTR-MODERNIZATION-004 version 5; where its text cites
> version 4, version 5 applies. AC-5 covers a run that ends at a cancellation check. A stopped run whose stop surfaces as a
> `MailException` keeps the mapping of that exception (version 5, Error Handling): at attempt 4 or later it writes the
> `backoff cap exceeded` line and returns the failure. WorkManager ignores that result if it had already stopped the run. If
> the mail error came before the stop, it is a real mail failure, and the accepted limitation applies.

**Frontmatter:** `integration_contracts: [CNTR-MODERNIZATION-004]`.

## 6. Observations (none blocks)

- **O-1 (could).** AC-14 names `<end>`, and the story's step 6 asks for such commands on the committed state. "After the
  commit" (section 9) has them for AC-7, AC-11, AC-12, AC-13 and IC-1, not for AC-14. Add:
  `git diff --name-only $START $END -- build.gradle app/build.gradle k9mail-vendored settings.gradle gradle sdlc/artifacts/design sdlc/artifacts/requirements   # nothing`.
  Run it before X-4 is applied, since X-4 edits a file under `sdlc/artifacts/design`.
- **O-2 (could).** Add to the X-4 condition: `git grep -n "backoff_cap_exceeded" <end> -- app/src/main` prints lines of
  `WorkerRetry.kt` only (two: the KDoc and the code). It finds an old check that came back with its reason.
- **O-3.** Table 8.1 does not quote INV-3's sentence "Its wait is WorkManager's own, at most 5h after the last enqueue."
  Plan 1.2 (b) agrees with it. At I5 step 4 it should be read with the others.

## 7. Not verified

- That the Kotlin compiles and that any test has its predicted result.
- That the start state holds after stories U-071 to U-078; I0 settles it.
- The failing sets were checked by reading, not run. The plan's own tool and shell steps were not repeated.
- Other approved designs and requirements of the domain were not read in full.

## Phase Completion Report
---
story_id: "U-081"
phase: "plan-gate/contract-verification"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-081/contract-verification.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
---
