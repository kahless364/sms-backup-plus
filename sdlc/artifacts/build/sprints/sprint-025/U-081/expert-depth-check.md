---
artifact_type: gate-result
gate: expert-depth-check
gate_id: "expert-depth-check"
checkpoint: plan-gate
pipeline: story-build
story_id: "U-081"
artifact_under_review: sdlc/artifacts/build/sprints/sprint-025/U-081/plan.md
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-081/plan.md (iteration 1, blob 0a60bad77a80acbd25a061084cc631a7a64f673b)"
producing_agent: amp/agents/solution-architect
verdict: PASS
verdict_detail: "PASS with recommendations"
severity: warning
agent: "Solution Architect"
reviewer_agent: amp/agents/solution-architect
reviewer_mode: separate_instance
iteration: 1
timestamp: "2026-12-23T02:50:00Z"
produced_at: 2026-12-23T02:50:00Z
recommendations_count: 2
criterion_results:
  - criterion: "Pattern grounding"
    verdict: satisfied
    deficit_present: false
  - criterion: "Anti-pattern recognition"
    verdict: satisfied
    deficit_present: false
  - criterion: "Trade-off articulation"
    verdict: satisfied
    deficit_present: false
  - criterion: "Citation depth"
    verdict: satisfied
    deficit_present: false
  - criterion: "NFR and quality-attribute coverage"
    verdict: satisfied_with_recommendation
    deficit_present: false
  - criterion: "Tooling evidence"
    verdict: satisfied
    deficit_present: false
  - criterion: "Sequencing rigor"
    verdict: satisfied
    deficit_present: false
  - criterion: "Anti-AI-slop check"
    verdict: satisfied_with_recommendation
    deficit_present: false
---

# Gate Report: expert-depth-check — U-081

## Verdict: PASS with recommendations

The arithmetic is right, and the cap fires at the attempt the contract means. Two "should" items are text for the plan; no
code, test or injection changes. Three "could" items are optional.

## 1. Does 30·2^N match what WorkManager waits?

**Yes, exactly.** I read `calculateNextRunTime` in the 2.9.1 bytecode and the 2.12.0 source. Both compute
`lastEnqueueTime + min(scalb(backoffDelay, runAttemptCount − 1), 5 h)`.

The two exponents differ by one, and that is correct. The library uses the **stored** count, which `trySetRunning` raised at
the start. The worker sees the value from **before** that. In attempt N the stored count is N + 1, so the library waits
30 s × 2^((N + 1) − 1) = 30 s × 2^N. A returned retry keeps the count and sets the enqueue time to now
(`rescheduleAndResolve`).

| Attempt the worker sees | Library's wait for a retry | Helper |
|---|---|---|
| 0, 1, 2, 3 | 30, 60, 120, 240 s | retry |
| 4 | 480 s | failure |
| 9 | 15,360 s | failure |
| 10 and above, also 64 | 18,000 s (5 h) | failure |

- The library's 10 s minimum does not touch a base of 30 s. The 5 h maximum begins at attempt 10, as plan 2.3 says.
- **Shift width:** the limit of 32 is needed (`30L shl 64` is 30) and safe (about 1.3 × 10^11). M-R7 proves the guard.
- The wait is the **earliest** time. Doze and the job scheduler can add to it, and the app cannot prevent that. INV-3's
  "effective retry delay" can only mean the delay WorkManager computes, and the plan uses it so.

## 2. Criteria

### Criterion 1 — Pattern grounding
**Verdict:** satisfied
**Evidence present:** Section 1a names Retry with exponential backoff and a limit, Extract Function, Test Spy and Fake Object,
each tied to a decision. "The limit belongs to the decision to try again, not to the start of an attempt whose wait is
already over" is the whole fix in one sentence.
**Evidence missing:** (none)
**Passage:** (N/A)
**Recommendation / Remediation:** (none)

### Criterion 2 — Anti-pattern recognition
**Verdict:** satisfied
**Evidence present:** 1a names Duplicated Code (removed), Unbounded retry (accepted, with the ruling), and a test that cannot
tell two designs apart. The last is why the defect passed its first review, and the new tests answer it.
**Evidence missing:** (none)
**Passage:** (N/A)
**Recommendation / Remediation:** (none)

### Criterion 3 — Trade-off articulation
**Verdict:** satisfied
**Evidence present:** 2.3 gives five rejected alternatives with reasons. 1.2 states what the fix costs (4 − k retries) and
answers whether a better signal exists: a private counter would let a retry through that waits 480 s.
**Evidence missing:** (none)
**Passage:** (N/A)
**Recommendation / Remediation:** (none)

### Criterion 4 — Citation depth
**Verdict:** satisfied
**Evidence present:** Fowler ch. 3 and ch. 6 and Meszaros ch. 23 are anchored and marked as recalled, as ruling 104 asks.
Library facts carry method names and bytecode offsets, which can be checked; those I checked are right.
**Evidence missing:** (none that counts; see C-3 for the Nygard entry)
**Passage:** (N/A)
**Recommendation / Remediation:** (none)

### Criterion 5 — NFR and quality-attribute coverage
**Verdict:** satisfied_with_recommendation
**Evidence present:** Section 11 evaluates all eight characteristics with a finding each.
**Evidence missing:** Who learns of a capped failure. For automatic backups the answer is nobody.
**Passage:** 2.1, "Result data", and section 11, Usability
**Recommendation / Remediation:** S-2.

### Criterion 6 — Tooling evidence
**Verdict:** satisfied
**Evidence present:** Bytecode of both library versions; blobs for every edit and injection; per-class coverage at I0 and I5;
a tool that also checks why a red test failed. The package's coverage figure is treated with care (ruling 121).
**Evidence missing:** (none)
**Passage:** (N/A)
**Recommendation / Remediation:** (none)

### Criterion 7 — Sequencing rigor
**Verdict:** satisfied
**Evidence present:** I0 to I5 each carry an expected result and a stop row. The old test is run before its change. Runs are
serial with the reason given. Restores come from saved copies because the fix is not committed, and that reason is stated.
**Evidence missing:** (none)
**Passage:** (N/A)
**Recommendation / Remediation:** (none)

### Criterion 8 — Anti-AI-slop check
**Verdict:** satisfied_with_recommendation
**Evidence present:** Specific throughout. It says what the fix does not solve (1.2) and what is not verified (section 10).
**Evidence missing:** The race between a mail error and the stop, which an expert would raise first.
**Passage:** 2.2, last paragraph
**Recommendation / Remediation:** S-1.

## 3. Recommendations: should

**S-1. When the mail error comes before the stop, the failure is real.** Plan 2.2 says of a run whose network goes away that
"WorkManager ignores its result". That holds only if WorkManager stopped the run before `doWork` returned. In 2.9.1
`onWorkFinished` checks for the stop at that moment, and if there is none it applies the result. A lost network breaks the
socket directly, while the stop takes a detour through the system, so the error can win. At attempt 4 or later one-time work
then ends as `FAILED`, although the cause is the same lost network that ended the earlier starts. A run that lost its network
four times is therefore likely to meet the accepted limitation in just this way. The behaviour is within the contract and
no worse than today, where the start is refused. In 2.2, replace "at attempt 4 or later it writes the cap line, and
WorkManager ignores its result." with:

> at attempt 4 or later it writes the cap line. What follows depends on the order. If WorkManager had already stopped the
> run, it ignores the result, and the work starts again. If the mail error came first, no stop is recorded when `doWork`
> returns: the failure is applied, and one-time work ends (the accepted limitation of 1.2; `REGULAR` waits for its next
> period). The log line is the same in both cases; WorkManager's own line tells them apart (ruling 85). Below attempt 4 both
> orders lead to another start.

R6 in 8.2 needs the same condition: "… although WorkManager ignored it **or was about to stop the run**".

**S-2. Say who is told.** Plan 2.1 says "The screen shows the same". That is true for work started from the screen.
BUG-032 item 4 records that a failed automatic backup is shown nowhere. The cap is one of the ways such a run ends, so add to
2.1, after "Result data":

> **Who is told.** A manual backup or a restore shows the general error. A failed automatic backup (`INCOMING`, `REGULAR`,
> `BROADCAST_INTENT`) is shown nowhere: only the log and, for one-time work, WorkManager's record have it (BUG-032 item 4,
> open question Q-2). This story does not change that. It keeps the reason `backoff_cap_exceeded`, so a later notification
> can tell this ending from a failed login.

## 4. Recommendations: could

**C-1. State why repeating a run is safe.** The plan proves one case (AC-4) and names no general rule. Add to 1.2:

> **Why a repeated run is safe.** Backup: the watermark and the look-back record move only after a confirmed append, so
> nothing is skipped. It is at-least-once: if the server stored a message and the confirmation was lost, the next run uploads
> it again. That is so today; the fix only allows more runs. Restore: the checkpoint is written after each insert, and
> `smsExists` and `callLogExists` reject a row that is already there.

**C-2. Pin the library's formula, in story U-073.** No test ties the helper to WorkManager's real delay; the plan reads the
code instead, which is enough for 2.9.1. Hand over in section 9:

> U-073: consider one test in which a worker returns a retry under the test WorkManager, and
> `WorkInfo.nextScheduleTimeMillis` lies 30 s × 2^N after the return. It would notice a change of the formula.

The getter is public in 2.9.1. Whether the test library lets the attempt number and the clock be controlled well enough was
not checked.

**C-3. Two short additions to 1a.** Nygard's stability patterns are chapter 5 of the 2nd edition (recalled), and "retry with
backoff and a limit" is not one of his named patterns. A closer source is *Site Reliability Engineering* (Beyer et al.),
ch. 22, "Addressing Cascading Failures" (recalled), which treats backoff, jitter and retry budgets. Then one line:

> **Jitter and a retry budget: not needed.** Jitter spreads many clients that fail together; this app has one user and one
> device, and WorkManager adds none. The limit on the delay acts as the budget: four retries, 450 s of waiting.

## 5. Other points an expert would raise

| Point | Finding |
|-------|---------|
| Periodic and one-time retries | Right in 1.2. A retry stays within the period, a failure resets the count, and the next run comes one interval after the failure |
| `Result.failure` data | Two short constants, far below the 10 KB limit of `Data`. No free text |
| A restore retried after some inserts | A plain retry comes only from the steps before the loop (P3, P4). A message whose import fails is skipped, not retried, as today. So a partly done restore resumes after a stop, from its checkpoint |
| A retry requested while the job is cancelled | For a cancel or `REPLACE` the record is already finished or gone, so the result has no effect; for a stop see S-1 |
| Retries inside the transport | Six tries over 23 s, only after a label was just created. On the next run the label exists, so the two levels do not multiply |
| Permanent errors are retried | "No backup types enabled" is outside the story, as the story says |

**Observation for the orchestrator, outside this story.** If the mail server is lost in the middle of a restore,
`K9MailTransport.importMessageBody` turns each fetch error into a failed import, and `RestoreWorker.importMessage` skips it. As
read, the loop then runs to its end, clears the checkpoint and returns success, although the remaining messages were not
restored. No retry is asked for, so neither the old nor the new cap plays a part. This was read, not run. It is older
than this story and deserves its own check.

## 6. Is the verification proportionate and honest?

**Proportionate, at the upper end.** Nine injections are the story's. M-R13 is required by AC-9, because the old check lets
attempt 64 through. M-R10 and M-R11 test the one order that matters for cancelled runs, and M-R12 the other off-by-one. The
four re-runs protect checks that AC-4 and AC-5 rest on. Each run is limited to eight classes. I would not add any.

**Honest.** Section 10 says that no Gradle command was run, that the Kotlin was not compiled, and that work-testing 2.12.0
was not available. It uses the word "derived" where it applies. One gap of the same kind is not in its list: no test runs
the workers under WorkManager itself, so "ignores the result" and the delays rest on reading the library. C-2 covers part.

## Overall Verdict

**Verdict:** PASS (with recommendations: S-1, S-2 should; C-1 to C-3 could)

**Rationale:** The plan names the right principle, proves its arithmetic against both library versions, explains the
limitation more precisely than the story does, and has tests that can tell the old design from the new one. S-1 corrects one
statement that is true only under a condition; S-2 adds a consequence for the user. Neither changes what is built.

**Iteration:** 1

## Not verified

- That the Kotlin compiles; any test result; the behaviour of work-testing 2.12.0.
- How often the mail error comes before the stop (S-1). The order is possible by the code; it was not observed.
- The book chapters, in the plan and here, are recalled.
- Extra delay by Doze or the job scheduler is general platform knowledge, not checked here.
- The failing sets were checked by reading. All eight blobs of section 3 were recomputed and are right; the injection blobs
  were not.

## Phase Completion Report
---
story_id: "U-081"
phase: "plan-gate/expert-depth-check"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-081/expert-depth-check.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
---
