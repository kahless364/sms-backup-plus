---
artifact_type: gate-result
gate: expert-depth-check
gate_id: "expert-depth-check"
checkpoint: plan-gate
pipeline: story-build
story_id: "U-080"
artifact_under_review: sdlc/artifacts/build/sprints/sprint-024/U-080/plan.md
artifact_reviewed: sdlc/artifacts/build/sprints/sprint-024/U-080/plan.md
producing_agent: amp/agents/solution-architect
verdict: PASS
severity: warning
agent: "Solution Architect"
reviewer_agent: amp/agents/solution-architect
reviewer_mode: separate_instance
iteration: 2
timestamp: "2026-12-22T22:49:53Z"
produced_at: 2026-12-22T22:49:53Z
recommendations_count: 0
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
    verdict: satisfied
    deficit_present: false
  - criterion: "Tooling evidence"
    verdict: satisfied
    deficit_present: false
  - criterion: "Sequencing rigor"
    verdict: satisfied
    deficit_present: false
  - criterion: "Anti-AI-slop check"
    verdict: satisfied
    deficit_present: false
---

# Gate Report: expert-depth-check — U-080

## Re-check of Amendment A1 (evaluation 2, 2026-12-22)

## Verdict: PASS (severity warning, observe-only), 0 recommendations

The three deficits are cleared and the start-up recommendation is taken. All eight criteria are satisfied. The frontmatter
above gives this verdict; the first record (FAIL on form) is unchanged below.

**Checked:** the plan in the working tree (blob `f7d4aca1`), its changes against `4734be56` line by line, and the four embedded
files, whose blobs are unchanged. Nothing was built or run.

| Item | Result | Reason |
|------|--------|--------|
| Should, criteria 1, 2 and 4: "Patterns, smells and sources" | **Cleared** | Fake Object, Decorator and mutation analysis, each tied to a named class or injection; Slow Tests, Assertion Roulette and two more anti-patterns; chapters given and marked as recalled; "none in production code" stated. The planner's correction is right: the last two assertions, after the loop, name no backup |
| Should, criterion 8: start-up inside the 60 s | **Cleared; sound** | See below |
| Could 1: no older entry remains | **Declined; agreed** | AC-3 does not ask for it, B22 and W3 assert the dates in every gate, and a pinned blob would change |
| Could 2 and 3: the split; two alternatives | **Taken; correct** | - |

### The 60 s rule

- **It cannot pass wrongly.** Start-up only adds to the case time, so 60 s or less means that the backups took less.
- **It can stop wrongly, and that is the safe side.** The developer subtracts nothing, so AC-7 is applied as written. The
  orchestrator gets the figures to judge the stop.
- **The bound is right for the run it comes from.** Case time minus `nano_ms` leaves start-up, harness set-up and the ten warm-up
  backups, five of them on the real file, so it is above the true start-up.
- **It is only a guide for I2 and I4.** Those are other JVMs, and in I4 other forks compete for the machine. Row D6 records which of the
  two runs it was, which is enough.

### Plan-review's observations as taken (quick look)

**Nothing contradicts the story or opens a false pass.**
- **Exit code:** without `tee`, `case-exit=` is the script's own result. The results folder is deleted before each run, so an old
  XML cannot be judged. `I1-time.txt` is written before the next run deletes the XML.
- **Projection:** recorded only, with the two reasons why it is too low. No decision uses it.
- **Hygiene scan:** describing the command in words avoids a false finding; the scan itself is unchanged.
- **Restore procedure:** the copies are taken in I0 after the start hashes are checked. It proves the result three ways: sums,
  blobs against the start commit, and an empty status of `app/`. In D7 the production file is restored first, and a failed
  restore still stops at once. The restore is a clean-up, not another attempt, so it does not break AC-7's "before anything
  else is tried". The evidence and the pinned texts survive it.

### Remaining

- **Recommendations:** none.
- **Not verified:** the cause of the cost, the new time and the start-up share, until I1, I2 and I4 run; the book chapters.

### Phase Completion Report (re-check)
---
artifact_id: "U-080"
phase: "plan-gate/expert-depth-check"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-024/U-080/expert-depth-check.md"
---

## First record (evaluation 1, plan blob `4734be56…`)

## Verdict: FAIL on form (severity warning, observe-only)

**The engineering is sound. The test text, the injections and the pinned blobs need no change.** The gate fails because the
plan names no canonical pattern, no anti-pattern and no source, and does not say that none applies. The gate definition
makes each of those a deficiency (criteria 1, 2 and 4). One short section cures all three; its text is under Criterion 1.

There is one recommendation of substance (Criterion 8): the 60 s limit also counts the test JVM's start-up, which took about
31 s in U-070's evidence. The plan does not mention it.

| # | Criterion | Verdict |
|---|-----------|---------|
| 1 | Pattern grounding | deficient (form) |
| 2 | Anti-pattern recognition | deficient (form) |
| 3 | Trade-off articulation | satisfied |
| 4 | Citation depth | deficient (form) |
| 5 | Quality attributes | satisfied |
| 6 | Tooling evidence | satisfied |
| 7 | Sequencing rigor | satisfied |
| 8 | Anti-AI-slop check | satisfied with recommendation |

## How this review was done

- Plan and story read in full. Tests and production code read with `git show HEAD:`; `app/` is unchanged since `e1123ecb`.
- The plan's blobs were recomputed from its own text: both Kotlin files, both tools, E1, M-L13a and M-U80. **All match**, and each
  old text occurs as often as the plan says.
- `javap` on Robolectric 4.15.1's `shadows-framework` jar; the SDK's `SharedPreferencesImpl` source for API 34 and 36.1 (API 29,
  which the test uses, is not installed as source).
- Nothing was built or run.

## Answers to the six questions

### 1. The lever and the diagnosis

**Right lever, plausible diagnosis.**
- `ShadowSharedPreferences$ShadowSharedPreferencesEditorImpl.commit()` calls the real `SharedPreferencesImpl$EditorImpl.commit` (`javap`).
- For a single writer, that runs on the calling thread: rename to a backup file, write the whole XML, `FileUtils.sync`, delete the
  backup (`SharedPreferencesImpl.java`, API 34, `:691`, `:778-833`). That is several file operations per SMS, 10,000 times. A
  security scanner that hooks file operations would multiply it.
- The recorded times give 28 to 33 ms per SMS. A sync plus three or four scanned file operations can explain that; a
  50-entry parse, sort and SHA-256 cannot.

| Alternative | Would the measurement tell it apart? | Judgement |
|-------------|--------------------------------------|-----------|
| Sync, rename, scanner or XML cost | No: all are inside `commit()` | Does not matter. The in-memory store removes all of them |
| `apply()` cost (the shadow also waits for the disk) | Partly: `apply()` is counted, not timed | Enough. The upload path uses only `commit()`, so `applies` should be 0 |
| Worker construction per backup, conversion, logging | Yes: it stays in the memory side's total | Good. If it dominated, `cause=NOT-confirmed` stops the story |
| RAM-backed temporary folder | Not tested | Rightly absent: it needs machine set-up and does not travel with the repository |
| One worker context for all backups | Not tested | Would weaken "200 backups"; the memory side shows whether it is needed |

### 2. Does the in-memory store weaken the guard?

**No, for the bound.** The bound is made by `prune`, `serialise` and one `commit()`, and all three still run. Reads and commits of the
double are atomic under one lock, as the platform's are; `clear()` runs first, as on the platform; `null` removes the key.

What it does not model: change listeners, `commit()` returning false, and persistence across processes. None bears on the
bound: `DataTypePreferences` acts on a change only when a listener is set, and the worker ignores the commit's result.

That one commit carries watermark and record together is checked elsewhere, over the real file
(`LateVisibleSmsBackupTest.ac10_...`, `SmsBackupWindowTest.afterAppend_...`). The real-file upload path is also covered by the two
tests AC-9 names. Reading the record back from disk in a new process was not tested before and is not now.

### 3. The measurement

**Sound for a one-off confirmation.**
- Warm-up on both sides, then real, memory, memory, real: slow drift falls on both sides. `commit()` is timed inside the run, so the
  split does not depend on comparing two runs.
- It runs alone, so the other three test forks do not disturb it. The scanner's cost is part of the effect, not noise.
- **The thresholds are robust.** If the diagnosis is right, `commit()` should take well above half of the time, and the memory side
  well under half. A result near 50 % would mean a mixed cause, and stopping is then correct.
- The clock check is good: a frozen or simulated clock fails the run.
- **Gap:** the projection for 200 backups leaves out two things, the growth of the provider rows (each measured batch starts with
  none; probably small) and the JVM's start-up (not small; Criterion 8).

### 4. The injections and the 60 s stop

**Sufficient.** The two injections remove pruning at two levels (the function and the call), and the third grep proves that this
test fails at backup 2 with 100 entries, not merely that something failed. The listed failing sets agree with the code: W3 calls
`prune` directly and W6 uses the restore write, so both pass under M-U80.

The two additions an expert would ask for are already there: the count after the first backup is asserted, and "exactly 50"
rules out a pass on an empty or wrong store.

**One blind spot:** the test counts entries but does not look at which ones they are. A prune that kept the oldest 50 and
dropped the newest would pass here. B22 and W3 catch it, because they assert the dates. One line would close it (Could 1).

### 5. Proportion

**Six Gradle runs are right-sized.** Only two are full gates, and AC-9 requires both. The measurement and the two injections are
required by the story, and with an injection applied this test stops at its second backup. No run can be dropped without
dropping a criterion. The plan's 685 lines are long for a 30-line change, but most of it is text to paste and evidence commands.

### 6. What the plan cannot prove

Section 13 says it plainly: the real compile, the cause, the 60 s limit and the shape of the XML. Missing: the start-up share of
the 60 s, and that the full-gate saving is not predicted (the story says so; the plan says only "gains less").

## Findings

### Criterion 1 — Pattern grounding

**Verdict:** deficient

**Evidence present:** Section 2 describes the design and speaks of "the double". The fixture file itself uses the catalogue names
(`LateVisibleSmsFixtures.kt:95`, `:286`, `:365`).

**Evidence missing:** The plan selects a test-double strategy, a timing wrapper and fault injection without naming any of them, and
does not say that no pattern applies.

**Passage:** Section 2 (plan.md:63-81); 3.3 (plan.md:175-176).

**Recommendation / Remediation (should):** Add this after the alternatives table in section 2. It also cures criteria 2 and 4.

> **Patterns, smells and sources** (chapters cited as commonly given; not re-read).
> - **Fake Object** (Meszaros, *xUnit Test Patterns*, ch. 11 and 23): `InMemorySharedPreferences` is a working, lighter
>   implementation, not a stub or a mock, so the production code's reads and commits keep their meaning. It enters by
>   constructor injection, at a seam that production already has (`Preferences(Context, SharedPreferences)`).
> - **Decorator** (GoF, ch. 4): `TimedSharedPreferences`, temporary. Its editor returns itself, or chained calls would leave the decorator.
> - **Mutation analysis** (DeMillo, Lipton and Sayward, 1978): M-L13a and M-U80 show that the faster test still detects the fault.
> - **Smell removed: Slow Tests** (Meszaros, ch. 16), caused here by a slow component the test does not need, the preferences file.
> - **Anti-patterns avoided:** a test that passes on nothing (reading the wrong store; "exactly 50" prevents it); **Assertion
>   Roulette** (Meszaros, ch. 16; every message names the backup); optimising before measuring (I1 comes before I2).
> - **None in production code:** it does not change, so no architectural pattern applies.

### Criterion 2 — Anti-pattern recognition

**Verdict:** deficient

**Evidence present:** The substance is there: the slow component, and the trap of reading the wrong store (section 2, "Reading the
right object"; R1).

**Evidence missing:** Neither is named as an anti-pattern, and there is no statement that an analysis found none.

**Passage:** Section 2 (plan.md:71-73); section 8, R1 and R2 (plan.md:579-580).

**Recommendation / Remediation (should):** The two smell lines of the text under Criterion 1: Slow Tests and Assertion Roulette
(Meszaros, ch. 16), and the test that passes on nothing.

### Criterion 3 — Trade-off articulation

**Verdict:** satisfied

**Evidence present:** Section 2 states what is gained, what gives way ("What the test no longer covers: the file write itself") and five
rejected alternatives, each with its reason.

**Evidence missing:** (none)

**Passage:** (N/A)

**Recommendation / Remediation:** (none)

### Criterion 4 — Citation depth

**Verdict:** deficient

**Evidence present:** Code and library claims are anchored to file and line or to a class read with `javap` (section 1).

**Evidence missing:** No canonical source is cited, and the plan does not say that none is relevant.

**Passage:** The whole plan; section 12 lists only project artifacts and one library.

**Recommendation / Remediation (should):** The chapter references in the text under Criterion 1.

### Criterion 5 — NFR and quality-attribute coverage

**Verdict:** satisfied

**Evidence present:** Section 11 evaluates four characteristics with findings and marks the other four not applicable, with the reason.

**Evidence missing:** (none)

**Passage:** (N/A)

**Recommendation / Remediation:** (none)

### Criterion 6 — Tooling evidence

**Verdict:** satisfied

**Evidence present:** Recorded test times (L12); bytecode for the clock (L9); a scratch run of the real record code over 200 x 50 writes
(L7, L8); a scratch compile; pinned blobs, recomputed here.

**Evidence missing:** (none)

**Passage:** (N/A)

**Recommendation / Remediation:** (none)

### Criterion 7 — Sequencing rigor

**Verdict:** satisfied

**Evidence present:** I0 to I4 are ordered with gates between them (measure, then change, then inject, then the final gate); every step
names its decision rows; 4.10 gives safe stopping points; parallel runs are excluded (4.0, section 10).

**Evidence missing:** (none)

**Passage:** (N/A)

**Recommendation / Remediation:** (none)

### Criterion 8 — Anti-AI-slop check

**Verdict:** satisfied_with_recommendation

**Evidence present:** The plan is specific and falsifiable: a measured cause, exact failing sets, an expected failure message, and a
stop for each uncertain outcome.

**Evidence missing:** What the 60 s consist of. JUnit's `time` for the first test of a JVM can include Robolectric's start-up. U-070 recorded
31.2 s for a small test that was the "first test of the JVM" (its `implementation-log.md:106-108`, `evidence/I4-new-times.txt`; that
case also loads Mockito, so this test's share may be lower). `SmsBackupRecordSizeTest` has one case, so in I2 it probably pays that
cost. The room for the 200 backups may then be nearer 30 s than 60 s, and a D6 stop could be caused by start-up,
which no change to this test would reduce. As written, the report could not show the difference.

**Passage:** I1 step 4 and step 6 (plan.md:442-448); row D6 (plan.md:568); R3 (plan.md:581).

**Recommendation / Remediation (should):** Text and one command; no extra Gradle run and no new threshold.
- **I1 step 4,** add before the class is removed: `python -I -X utf8 $TL/case_time.py $R com.zegoggles.smssync.service.TemporaryRecordWriteCostTest | tee $E/I1-time.txt`,
  and add `I1-time.txt` to 4.9. Then: "Case time minus `nano_ms` is the start-up and warm-up together: an upper bound for the
  start-up. Record it beside `memory_200_backups_ms`."
- **Row D6,** add: "Report with it the start-up bound and `memory_200_backups_ms` from I1, so that the orchestrator can see whether the backups
  or the JVM's start-up take the time."
- **R3,** add: "The 60 s include the start-up of Robolectric when this test is the first of its JVM (up to about 31 s in U-070)."

## Could (not counted; for the producing agent's discretion)

1. **Which entries remain.** After the count: `assertWithMessage("entries older than group $run").that(stored.getSmsBackupRecord().count { it.substringBefore(':').toLong() < groupStart }).isEqualTo(0)`.
   It closes the blind spot of question 4. It goes beyond AC-3 and changes the pinned blob, so it is optional: B22 and W3 cover it.
2. **What the measurement does not split.** In 3.3: "It does not separate sync, rename, XML writing and the security scanner; the in-memory
   store removes all of them."
3. **Two more alternatives** in section 2: a RAM-backed temporary folder (machine set-up, not in the repository) and one shared worker
   (no longer 200 separate backups).

## What I could not verify

- The cause of the cost and the new time: nothing was run.
- How much of the 31.2 s is Robolectric and how much is Mockito; and that this test will be the first of its JVM.
- API 29's own `SharedPreferencesImpl`: read in API 34 and 36.1 only. I recall no relevant difference.
- The scanner's part in the cost: an assumption, here and in the brief.
- The book chapters in the proposed text: from memory, not re-read.
- The plan's scratch runs (section 14): not repeated, except the blobs.

## Overall Verdict

**Verdict:** FAIL

**Rationale:** Criteria 1, 2 and 4 are deficient on form: the plan applies a Fake Object, a Decorator and mutation analysis to a
Slow Tests smell, but names none of them, cites no source and does not say that none applies. The highest-severity deficit is
the missing pattern statement; the one section proposed under Criterion 1 cures all three. The substance would pass: the lever
is right, the measurement can refute the diagnosis, and the two injections prove the guard. The start-up recommendation should
go into the same edit, because it makes a D6 stop readable.

**Iteration:** 1

**Rework routing (FAIL only):** Routes to amp/agents/solution-architect at step `planning` for iteration 2. The gate has warning
severity, so it does not block the build; the edit is text and one evidence command, with no change to a pinned blob.

## Phase Completion Report
---
artifact_id: "U-080"
phase: "plan-gate/expert-depth-check"
verdict: "FAIL"
artifact_path: "sdlc/artifacts/build/sprints/sprint-024/U-080/expert-depth-check.md"
---
