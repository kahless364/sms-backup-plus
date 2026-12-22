---
artifact_type: gate-result
gate: expert-depth-check
gate_id: "expert-depth-check"
checkpoint: plan-gate
pipeline: story-build
story_id: "U-076"
artifact_under_review: sdlc/artifacts/build/sprints/sprint-025/U-076/plan.md
artifact_reviewed: sdlc/artifacts/build/sprints/sprint-025/U-076/plan.md
producing_agent: amp/agents/solution-architect
verdict: PASS
severity: warning
agent: "Solution Architect"
reviewer_agent: amp/agents/solution-architect
reviewer_mode: separate_instance
iteration: 1
re_check: "Amendment A1; the first record (FAIL, 2026-12-22T21:15:42Z) is kept below"
timestamp: "2026-12-22T21:33:50Z"
produced_at: 2026-12-22T21:33:50Z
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

# Gate Report: expert-depth-check — U-076, re-check of Amendment A1

## Verdict: PASS

**This section supersedes the first record below** (FAIL, 2026-12-22T21:15:42Z), which is kept unchanged. The frontmatter
above states the re-check. Plan checked: blob `e85bbdca2d16e667715b4fa209c1b28c6fa12eb5`.

All six "should" items and all five "could" items are in the plan and correct. No "should" item is left. Two small text
corrections remain as "could"; neither affects the build.

## Criteria after the amendment

| Criterion | First record | Now | Why |
|-----------|--------------|-----|-----|
| 1 Pattern grounding | deficient | satisfied | Section 2.0 names three patterns, each with its source, its use here and, where it matters, what is given up |
| 2 Anti-pattern recognition | deficient | satisfied | Two removed and one remaining are named and tied to code or to R4. The fallback's ignored result is now treated as the same fault |
| 4 Citation depth | deficient | satisfied | Every book source has a chapter, item or section; the one article has author and year. All are marked as recalled |
| 8 Anti-AI-slop check | satisfied with recommendation | satisfied | S-2 to S-6 are taken |
| 3, 5, 6, 7 | satisfied | satisfied | Unchanged |

## Item by item

| Item | Result | Note |
|------|--------|------|
| S-1 | Resolved | See above |
| S-2 | Resolved, and better than my text | See "T31" and "The enqueue-time rule" |
| S-3 | Resolved; I was wrong that no test can reach it | See "T32" |
| S-4 | Resolved | L7 has the backoff case first, as the bytecode does. 2.4 item 13 agrees with BUG-030: every start counts, `UPDATE` keeps the count, a refused periodic run waits one interval. BUG-030 also says the check belongs where a run asks for a retry; the plan leaves that to BUG-030 and asserts nothing about the count, so that fix will not break these tests |
| S-5 | Resolved | L22 and 2.4 item 14. All three calls post to the one serial executor. The plan says this is read, not tested |
| S-6 | Resolved | (iv) decides by WorkManager's line. The library builds the text `Work [ id=…, tags={ … } ]`, so the anchor fits, and the end-of-line match keeps out the stack line "Task was cancelled." |
| C-1 to C-5 | Resolved | 8.5; 2.1 step 3; 2.4 item 5; section 10 item 2 (g), (h); section 9 |

**T31 (a backup that has already run).** It proves what I asked for. WorkManager itself writes the state after a run. The
test checks that state first (`ENQUEUED`, period count 1, next run = last finish + interval), and after the boot call it
checks the id, generation, period count and next run time. The two added assertions make it stronger than my version.
- Section 2.3 states what it does not prove: that Android starts the next period on time, many periods, and a process
  restart in between.
- Section 4.8 says openly that no injection reaches its last two assertions, because only a library change could break
  them alone. That is right, and it is why U-073 needs them.
- Row D21 stops the build if the seed is not reached. For the owner's case that is better than the "not tested" route I
  suggested.

**The enqueue-time rule in device step (i).** The planner's departure is right and my rule was incomplete. A retry sets the
stored enqueue time without raising the period count (`rescheduleAndResolve`, 2.9.1), so my rule could have failed a
correct build. A retry does raise the attempt count, and a finished run raises the period count. If both are equal,
neither took place, and the comparison is sound. The other cases are recorded as "not shown", not as a pass.

**The log-only listener and T32.** The listener is what I meant. A warning with the class name only is a reasonable choice
over my error line with the exception, because it carries no message text. T32 is an honest test:
- The failed operation is a real one, produced by a real `UPDATE` over a one-time entry. Only the entry point is replaced,
  through a public library method, and it is restored in `finally`.
- It records the policies in order, so a third enqueue (a loop) would fail it. Without the listener it fails (M-9).
- Its limit: the second failure is the same prepared type-change failure, already complete. A real storage error, or a
  failure that arrives later on WorkManager's thread, is not exercised. The listener treats all causes alike, so this
  is enough.
- Whether the stand-in can be made in the test sandbox is open (N6) and is settled at I2, before any production edit.

**Failing sets.** I derived the changes by reading, and they agree with table 4.8: red 25, M-1 12, M-2 10, M-3 5, M-9 1.
T31 and T32 pass under every injection not listed for them.

**Proportion.** Still proportionate for one session: two tests, one probe, one injection and one targeted Gradle run were
added, and they cover the owner's case and the last silent failure. I would not add more.

## Remaining recommendations: could (not counted)

- **R-1.** Section 2.3, the `cancelUniqueWork` row, still says the stopped run "ends as U-074's 'run cancelled'". Use the
  wording of 2.4 item 5 ("normally logs").
- **R-2.** N1 says the compile used Robolectric 4.16.1. The compile check of this amendment used 4.15.1, as the
  introduction and row 14.5 say. Correct N1.

## How the re-check was done, and what I could not verify

- **Read:** Amendment A1 and the sections it changed, BUG-030's description and criteria, and the 2.9.1 bytecode for the
  delegate, the work description and the retry path.
- **Hashes:** the six embedded files, extracted from the plan text, have the blobs the plan states (E1 has 32 tests, E2 6).
- **Not checked:** the fixed scheduler's blob and the scratch compile, which I did not repeat; the run-time behaviour of
  T31, T32 and `p1d` (I2 settles it); every device step; the book chapters.
- Nothing was built or run, and no device or network was used.

## Phase Completion Report
---
artifact_id: "U-076"
phase: "plan-gate/expert-depth-check"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-076/expert-depth-check.md"
---

---

> **First record, superseded by the re-check above.** Verdict FAIL, 2026-12-22T21:15:42Z, on plan blob
> `92fc7d4ce71ef5219fa0de70fcb57a69220ed4f6`. Its criterion results were: 1, 2 and 4 deficient; 8 satisfied with
> recommendation; 3, 5, 6 and 7 satisfied. The text below is unchanged.

# Gate Report: expert-depth-check — U-076

## Verdict: FAIL (severity warning; it does not block the build)

**The design is right and I would not change it.** The FAIL comes from the gate's own rules, and one added paragraph
clears it: the plan names no canonical pattern, no anti-pattern and no source, and does not say why. The gate definition
makes each of these a deficiency (criteria 1, 2 and 4). The text to add is in S-1.

The engineering findings matter more. An amendment is already due after this gate (ruling 88), and all of this fits in it.

| Id | Level | Finding |
|----|-------|---------|
| S-1 | should (clears the FAIL) | Add the pattern, anti-pattern and source paragraph |
| S-2 | should | **No test, probe or device criterion covers a regular backup that has already run.** That is the normal case at a restart, and it is the case the owner decided on ("Just resume the schedule") |
| S-3 | should | If the fallback itself fails, nothing logs it. The plan says WorkManager's logs show it; for a database error they do not |
| S-4 | should | Retries, stops and the app's attempt cap are missing. L7 leaves out the backoff case, and the count now survives a restart |
| S-5 | should | The plan does not say why a cancel and a following registration cannot overtake each other |
| S-6 | should | "Stopped by the system" is read from a line that not every stopped run writes (ruling 85) |
| C-1 to C-5 | could | Clock set back; no flex window; what "Never" looks like to the user; hand-over to U-073; device limits |

## How this review was done

- **Read:** the plan, the story and the two other gate reports in full; the parts of the contract, BUG-027, the decision
  appendix (Records 26 and 27) and U-074's gate reports that bear on this story. BUG-030 is still an empty template.
- **Code at `HEAD`:** the scheduler, `App.java`, `BootReceiver`, `BackupWorker.kt`, the settings fragments and the event
  flow. The scheduler folder has no difference from `fd70325a`.
- **Library:** WorkManager 2.9.1 and work-testing 2.9.1 with `javap`, and the 2.12.0 sources jar, in a scratch folder.
- **Not run:** Gradle, a build, a test, a device, the network. Facts from memory are marked "recalled, not verified".
- The other gates' observations are not repeated: the first-run shift (H-2), R4's wrong end, a `FAILED` entry, the
  fallback over a healthy entry, the file-size check and the emulator restart.

## Answers to the eight questions

### 1. `UPDATE` with the fallback: right design

| Point | Finding (2.9.1 bytecode unless stated) |
|-------|-----------------------------------------|
| What is kept | Id, state, enqueue time, period count, attempt count, override. The generation rises by one. L3 is right; 2.12.0 keeps the same fields |
| When a changed interval applies | At once. The next run is the last finish plus the **new** interval, so a shortened interval never waits out the old one, and an overdue run starts as soon as constraints allow. In practice this happens only if a settings event was lost: the settings path cancels first and registers anew |
| Frequent restarts | Neither starved nor over-run. The next time does not move, and an overdue run is done once. `REPLACE` had the opposite fault |
| Settings event or app update | Cancels, registers anew, and runs at once (no delay, period count 0). Also stops a running regular backup. As today; plan 2.4 item 1 covers the restart of the schedule |
| 60 s delay on a registration that has run | Stored but without effect: the delay counts only while the period count is 0 |
| "Never resets" as a risk | Real in two narrow cases: the attempt count survives a restart (S-4), and a clock set back (C-1) |

**Where the plan differs from the library:** only L7, which leaves out the backoff case (S-4).

### 2. Periodic work after U-075

- **Flex:** none is set, and none should be (C-2).
- **Intervals:** the offered values start at 30 minutes, so the 15-minute minimum is never reached from the screen.
- **The period is a delay after the last finish**, not a fixed clock rate: every result resets the enqueue time to "now".
- **Retry:** delays of 30, 60, 120 and 240 s, then the app's cap refuses the fifth start with `failure`. For periodic
  work that is not final: it resets the count and waits **one whole interval**, up to 24 hours at the longest setting.
- **System stop:** the attempt stays counted and the enqueue time does not move, so the work is due again almost at
  once. A long first backup can therefore use up its attempts in five starts. Details in S-4.

### 3. "Never"

- **Stopping a running backup is acceptable.** Rule 4a requires the cancel, and confirmed batches stay confirmed.
- **Order is safe.** `cancelUniqueWork` and `UPDATE` both go through the same serial executor, in call order. The plan
  does not say so, and its synchronous tests cannot show it (S-5).
- **Fast changes are safe too.** The settings event is posted after the preference is stored, and a dropped event only
  merges with a later one that reads the latest value.
- **What the user sees** is not stated (C-3).

### 4. The fallback listener

- **Executor:** WorkManager's serial thread, or the caller's thread when the result is already complete. A direct
  executor is safe here: the listener reads small preference values and posts one task. It cannot deadlock.
- **Leak or process death:** no leak. If the process dies before the fallback runs, the one-time entry stays, and the
  next boot or settings event repairs it.
- **Silent failure:** yes, possible (S-3). One warning line is enough for the normal repair, but not for a failed one.

### 5. Tests

- **Synchronous results:** confirmed. `initializeTestWorkManager(context, config)` uses the legacy synchronous mode, and
  the serial executor drains on the calling thread.
- **Seeds:** sound. They are made through WorkManager and their type and state are asserted first.
- **The gap:** every periodic entry in the 30 tests and 5 probes has never run (S-2).
- **Reflection:** acceptable. It fails loudly, and H-1 lists the names. One addition in C-4.
- **Throwaway probes:** good practice. The readings are kept as evidence and the outcomes that matter are pinned by the
  committed tests, except the one in S-2.

### 6. The device check

- **Reading the database is the right choice.** The job list shows no periodic job and the diagnostics print no
  periodicity (L15, L16). A `sqlite3` program on the device is often missing or not usable through `run-as` (recalled,
  not verified), and copying avoids opening a live database.
- **Soundness:** the WAL copy, the positive control and two agreeing copies are what an expert would ask for.
- **Privacy:** handled honestly. The plan does not claim the copy is free of personal data, prints named columns only and
  deletes the copy.
- **BUG-026:** shown. **BUG-027:** shown for "same entry", but not for "same schedule" (S-2).

### 7. Proportion

Proportionate. The 30 tests are short and share helpers, each injection answers a separate question, and the ten targeted
runs leave out the slow class. Nothing needs removing. One test is missing (S-2).

### 8. What it cannot prove

Section 9 names a restart during a run, Android 11 to 15, the owner's phones, first-run timing and the race. Three items
are missing (C-5).

## Findings by criterion

### Criterion 1 — Pattern grounding

**Verdict:** deficient

**Evidence present:** Section 2.0 states four sound principles (one registration path, gates first, no blocking, contract
text as specification).

**Evidence missing:** No pattern from any catalogue is named, and no reason is given for leaving them out. The plan makes
architectural choices that have names: idempotent registration, a completion listener, an adapter behind a port.

**Passage:** Section 2.0, plan.md:118-123.

**Recommendation / Remediation:** S-1, first bullet list.

### Criterion 2 — Anti-pattern recognition

**Verdict:** deficient

**Evidence present:** The defects are described exactly (the ignored `UPDATE` result; two work kinds under one name).

**Evidence missing:** Neither is named as an anti-pattern, and there is no statement that an analysis was made. The
remaining one, the fallback's own ignored result (2.4 item 10), is therefore not recognised as the same fault (S-3).

**Passage:** Sections 2.0 to 2.2 and 2.4 item 10, plan.md:116-195 and :238.

**Recommendation / Remediation:** S-1, second bullet list, and S-3.

### Criterion 3 — Trade-off articulation

**Verdict:** satisfied

**Evidence present:** Section 2.2 compares four options against the contract, each with what it does, why it was rejected
and whether it can be tested. The costs of the chosen option are stated in 2.4 items 8 and 9, R4 and 8.5.

**Evidence missing:** (none)

**Passage:** (N/A)

**Recommendation / Remediation:** (none)

### Criterion 4 — Citation depth

**Verdict:** deficient

**Evidence present:** Library facts are anchored to class, member and bytecode offset (L1 to L17), which is stronger than
most book citations.

**Evidence missing:** There is no canonical source and no statement that none applies. The gate definition accepts either.

**Passage:** Whole plan; sections 2.0 and 13.

**Recommendation / Remediation:** S-1 gives each source with its chapter or item.

### Criterion 5 — NFR and quality-attribute coverage

**Verdict:** satisfied

**Evidence present:** Section 12 evaluates all eight characteristics with findings specific to this story.

**Evidence missing:** (none at criterion level). The Reliability row should mention the attempt cap (S-4).

**Passage:** (N/A)

**Recommendation / Remediation:** (none)

### Criterion 6 — Tooling evidence

**Verdict:** satisfied

**Evidence present:** Bytecode readings, a scratch compile of the fix and all eight injections, a second derivation of the
failing sets by a model, coverage baselines and a self-test of every command that can run offline (section 14).

**Evidence missing:** (none)

**Passage:** (N/A)

**Recommendation / Remediation:** (none)

### Criterion 7 — Sequencing rigor

**Verdict:** satisfied

**Evidence present:** I0 to I7 each name their expected result and stop rows. Probes and the red run come before the fix,
hashes before the injections, the final gate after every restore. Parallel Gradle runs are excluded with a reason, and
section 4.10 gives safe stopping points.

**Evidence missing:** (none)

**Passage:** (N/A)

**Recommendation / Remediation:** (none)

### Criterion 8 — Anti-AI-slop check

**Verdict:** satisfied_with_recommendation

**Evidence present:** Specific, falsifiable and honest about its limits. A senior engineer would accept the design as
written.

**Evidence missing:** S-2 to S-6.

**Passage:** L7 (:95); 2.4 items 5 and 10 (:233, :238); section 5.1; 8.5 (:2504-2510); section 9 (i) and (iv)
(:2606-2610, :2631-2642).

**Recommendation / Remediation:** S-2 to S-6 below.

## Recommendations: should

### S-1. Name the patterns, the anti-patterns and the sources

Add to section 2.0:

> **Patterns** (chapters as commonly given, not re-read for this plan).
> - *Idempotent Receiver* (Hohpe and Woolf, *Enterprise Integration Patterns*, ch. 10): registering under one stable name
>   with `UPDATE` may be repeated at every boot without a second effect. Given up: a boot no longer clears state left in
>   the entry (2.4, attempt count).
> - *Observer* (Gamma et al., *Design Patterns*, ch. 5): the listener on the `Operation`, instead of a blocking read on
>   the boot receiver's main thread.
> - *Ports and Adapters* (Cockburn, 2005): the policy and its fallback stay in the adapter; the port does not change.
>
> **Anti-patterns in the current code that this story removes.**
> - *Ignored failure* (Bloch, *Effective Java*, 3rd ed., Item 77, "Don't ignore exceptions"): the unread `Operation`
>   result is why BUG-027 stayed hidden.
> - *Duplicated Code* (Fowler, *Refactoring*, 2nd ed., ch. 3), removed by *Extract Function* (ch. 6): two request
>   builders for one backup had drifted into two work kinds.
>
> **Anti-pattern that remains, in a narrow form.** *Check-then-act* (Goetz et al., *Java Concurrency in Practice*,
> section 2.2): the gate re-check and the enqueue that follows it (R4).

### S-2. Prove that a registration which has already run keeps its schedule

T1, T10 and probe `p1a` all use an entry that has never run. For such an entry the next run **does** move (H-2). The rule
"MUST NOT reset a registered regular backup" and the owner's decision are about the other case, which today rests on
bytecode reading alone. M-3's detection also rests only on the id.

The harness can reach it. From the bytecode, the test driver starts a first periodic run once its constraints are met,
and a plain worker finishes it as in P-3. This has not been run, so probe it first.

**Add a committed test, T31, to E1:**

```kotlin
    /** Rule 4: a registration that has run keeps its next run time across a boot (no reset, no 60 s delay). */
    @Test
    fun boot_afterRegularHasRun_keepsNextRunTime() {
        val request = PeriodicWorkRequest.Builder(SucceedingSeedWorker::class.java, 3600L, TimeUnit.SECONDS)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .addTag(REGULAR)
            .build()
        workManager().enqueueUniquePeriodicWork(REGULAR, ExistingPeriodicWorkPolicy.UPDATE, request).result.get()
        WorkManagerTestInitHelper.getTestDriver(context)!!.setAllConstraintsMet(request.id)
        workerExecutor.submit(Runnable {}).get()
        val before = assertOnePeriodicEnqueued("precondition: after one run", 3_600_000L)
        val spec = workSpecOf(before.id)!!
        assertWithMessage("precondition: periodCount")
            .that(spec.javaClass.getMethod("getPeriodCount").invoke(spec)).isEqualTo(1)

        scheduler.scheduleBootup()

        val entry = assertOnePeriodicEnqueued("after scheduleBootup()", 3_600_000L)
        assertWithMessage("id (an in-place UPDATE keeps it)").that(entry.id).isEqualTo(before.id)
        assertWithMessage("generation").that(entry.generation).isEqualTo(before.generation + 1)
        assertWithMessage("next run time (the schedule is kept)")
            .that(entry.nextScheduleTimeMillis).isEqualTo(before.nextScheduleTimeMillis)
    }
```

- **Expected sets (derived by reading):** red at Start at "after scheduleBootup(): the entry is periodic"; fails under
  M-1 (same label) and M-3 ("id (an in-place UPDATE keeps it)"); passes under every other injection.
- **Counts:** 31 tests, 24 red at Start, M-1 12, M-3 5. Update E1, E4, 5.1, 5.3, the table in 4.8 and the blobs.
- **Probe:** add the same sequence to E2 as `p1d`, calling `UPDATE` directly. If only the seed cannot be reached, treat it
  like P-3: record "not tested", not a stop. If the next run time moves, stop under P-1 (a).

**Device step (i):** add `last_enqueue_time` and `run_attempt_count` to the reader's columns, and add to **Pass**: "if
`period_count` was at least 1 before the restart, and no run took place between the two readings (`period_count` equal),
`last_enqueue_time` is unchanged. If it was 0, record 'schedule kept: not shown, the registration had not run'."

### S-3. Log a failed fallback

Plan 2.4 item 10 says a failure of the fallback's own enqueue "is visible only in WorkManager's logs". In 2.9.1
`EnqueueRunnable.run` catches every `Throwable`, passes it to the `Operation` and logs nothing. Only some causes, such as
the 100-job limit, log elsewhere. After a database error the phone would have no regular backup, and the last line in the
log would say it is being re-registered. That is BUG-027's fault once more.

Replace the final enqueue in `onRegularUpdateResult` with one that reads its result and only logs, so there is still no
loop:

```kotlin
        val retry = WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                BackupType.REGULAR.name,
                ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
                request
            )
            .result
        retry.addListener({
            try {
                retry.get()
            } catch (e: Exception) {
                Log.e(TAG, "WorkManagerScheduler.$caller: re-registration of REGULAR failed; " +
                        "the regular backup may not be registered", e)
            }
        }, Executor { it.run() })
```

- Correct 2.4 item 10, and add this line to section 9's LOG counts with an expected count of 0.
- The new branch is not reached by a test; say so in 8.5. The anchors of M-2, M-3 and M-7 stay unique. The blobs, the
  numstat and the hunk count change.
- Add one sentence: "A `RuntimeException` thrown by the listener itself is caught by the library's future and logged
  under the library's logger, not under the app's tag."

### S-4. State how retries, stops and the attempt cap act on periodic work

**Correct L7:** "While the entry is `ENQUEUED` with an attempt count above 0, the next run is `lastEnqueueTime` + backoff
(30 s doubled per attempt, at most 5 hours). This takes precedence over the initial delay and the interval."

**Add to 2.4:**

> 13. **Retries, stops and the attempt cap.** `retry` is tried again after 30, 60, 120 and 240 s. A run stopped by the
>     system, or cut off by a restart, also keeps its counted attempt and is due again almost at once. The fifth start is
>     refused by the app's own cap (`BackupWorker.kt`, "backoff cap exceeded") and returns `failure`. For periodic work
>     that is not final: WorkManager resets the count and the next run is one whole interval later, up to 24 hours at the
>     longest setting. Confirmed batches are kept, and incoming backups still run.
>     **New with this story:** `UPDATE` keeps the attempt count across a restart. The old boot path started a new entry at
>     0. That is right for a schedule that is only resumed, but it carries BUG-030 across restarts. The fix belongs to
>     BUG-030, not here.

Add "BUG-030: the count survives a restart" to 8.5 and to the hand-over items.

### S-5. Give the argument for the order of cancel and registration

**Add to 2.4:**

> 14. **"Never" and back again quickly.** `cancelUniqueWork` and the `UPDATE` are both posted to WorkManager's one serial
>     task executor (`TaskExecutor.executeOnTaskThread` calls `getSerialTaskExecutor().execute`), and both settings events
>     are handled on the main thread. They run in call order, so a registration cannot be cancelled by an earlier "Never",
>     and a "Never" always cancels an earlier registration. The one exception is the fallback, which is posted later (item
>     9, R4). The tests run synchronously and do not show this order; it is read, not tested.

### S-6. Do not decide "stopped" by the app's "run cancelled" line

Ruling 85 says that not every stopped run writes `BackupWorker: run cancelled`: a run stopped because the network went
away can end in the `MailException` branch. Section 9 (iv) decides by that line, and 2.4 item 5 and 8.5 say every stopped
run writes it.

- **(iv), replace the "Stopped by the system" rule with:** "`grep -cE ' I WM-WorkerWrapper: .* was cancelled'` is at least
  1 for the `REGULAR` work and no `Worker result` line follows. The app's `run cancelled` line is recorded if present; its
  absence proves nothing."
- **(iv), before "Fail", add:** "`Worker result FAILURE` after `backoff cap exceeded` is BUG-030, and `Worker result
  RETRY` is a mail or network failure. Record either as 'not conclusive' with its line, not as a fail of this story."
- **2.4 item 5 and 8.5:** "normally logs" instead of "logs" and "ends as".

## Recommendations: could

- **C-1. Clock set back.** The next run is computed from the stored wall-clock time of the last finish. If a run finished
  while the clock was wrongly ahead, the next one waits until that time plus the interval, and `UPDATE` at boot keeps it.
  A settings change repairs it. Add as a limitation in 8.5.
- **C-2. Flex.** Add to 2.1: "No flex interval is set, so flex equals the interval. The contract rules one out
  ('Degenerate execution window'), and in 2.9.1 a flex would also delay the first run by interval minus flex."
- **C-3. What the user sees.** Add to 2.4 item 5: "Nothing appears on the main screen when 'Never' stops a running regular
  backup; background runs are not shown there. Messages not yet sent wait for the next incoming or manual backup."
- **C-4. Hand-over H-1.** Add `WorkSpec.getPeriodCount()` and `WorkInfo.getNextScheduleTimeMillis()` if S-2 is taken.
  Already read in 2.12.0: the same fields are kept, the type check still comes before the cancelled case, and a run's
  result still resets the attempt count.
- **C-5. Section 9, "What it does not prove".** Add: "that a second and later period run on time over days; job or
  auto-start restrictions by phone makers, including phones that hold back the boot broadcast; the attempt cap after
  repeated system stops (BUG-030)."

## What I could not verify

- Any run-time behaviour, including S-2's test: its seed and failing sets come from reading, and nothing was compiled.
- S-3's code was not compiled.
- Availability of `sqlite3` on the emulator image, and phone makers' restrictions (recalled).
- The book chapters in S-1 (recalled, not re-read).
- The device formats of section 9.

## Overall Verdict

**Verdict:** FAIL

**Rationale:** The gate definition fails a plan with any deficient criterion. Criteria 1, 2 and 4 are deficient because
the plan names no canonical pattern, anti-pattern or source and does not say that none applies. That is a gap in
documentation, not in the design: `UPDATE` first, a listener, a gate re-check and `CANCEL_AND_REENQUEUE` is what a senior
WorkManager engineer would choose, and the plan's library readings agree with mine except for the backoff case in L7. The
finding with the most weight is S-2: the behaviour the owner asked for, a schedule that continues after a restart, is
tested only on a registration that has never run.

**Iteration:** 1

**Rework routing:** To the planner, as iteration 2 or as the amendment ruling 88 already foresees. The severity is
warning, so the orchestrator decides whether this gate is run again. I recommend taking S-1 to S-6 before the build,
because S-2 and S-3 change the embedded files and their blobs.

## Phase Completion Report
---
artifact_id: "U-076"
phase: "plan-gate/expert-depth-check"
verdict: "FAIL"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-076/expert-depth-check.md"
---
