---
artifact_type: gate-result
gate: expert-depth-check
gate_id: "expert-depth-check"
checkpoint: plan-gate
story_id: "U-083"
verdict: PASS
verdict_detail: "PASS with recommendations (4 should, 5 could)"
severity: warning
iteration: 1
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-23T03:45:00Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-083/plan.md (iteration 1, blob dd022b70b23f2d5874523ea95cc2a6769aa28518)"
base_commit: "df94dd41"
blockers: 0
---

# Gate Report: expert-depth-check — U-083

## Verdict: PASS with recommendations

The core is expert work. The plan sees that a check followed by a cancel cannot be made safe in WorkManager, adds a second check where the
work starts, and argues from the order of events why the two together suffice. Four things should be added. All are text in sections 2 and 11: no edit,
blob, tool or test changes.

- **S-1:** one sentence about the race is wrong for `INCOMING` when the switch is turned on again at once.
- **S-2:** alternatives a WorkManager expert would ask about are missing, and one is dismissed for a reason that does not apply to its safe form.
- **S-3:** the plan does not say what happens when the process dies before the listener runs.
- **S-4:** what the user sees and can no longer do is not stated.

**Read for this report:** the plan and the story in full; the contract's text on Rule 4b; at `HEAD` the scheduler, its port, `App`, `BackupWorker`, `BackupTriggerWorker`, the settings
fragments and `MainViewModel` (the last four in part). WorkManager's code was not read again.

## 1. The eight criteria

| # | Criterion | Finding |
|---|-----------|---------|
| 1 | Pattern grounding | **Met.** Section 2a names five patterns and ties each to a place in the change. Guard Clause and Idempotent Receiver are apt. "Observer" for a listener on a future is loose (it is a completion callback), but harmless |
| 2 | Anti-pattern recognition | **Met.** Check-then-act is named as present and unavoidable, with the reason why it is harmless. Ignored failure and sleeping test are avoided by design |
| 3 | Trade-off articulation | **Met with gaps.** Six alternatives with reasons; S-2 |
| 4 | Citation depth | **Met.** Chapter, section or item for each book, marked as recalled. The references agree with my own recollection of the books. Library facts come from the byte code, with class names |
| 5 | Quality attributes | **Met.** All eight, each with a finding. Usability is thin: S-4 |
| 6 | Tooling evidence | **Met.** Blobs, `javap`, coverage by production file, 17 injections; no figure without a use |
| 7 | Sequencing rigor | **Met.** Red run, change, old test without its new line, pristine copies, injections, gate; a stop rule for each. Close-out edits come after the check they would disturb |
| 8 | Anti-slop check | **Met.** A senior reviewer would accept section 2.2 as an argument, apart from S-1. The limits of the harness are stated, not hidden |

## 2. What a WorkManager expert would raise

| Question | Assessment |
|----------|------------|
| Is read-then-cancel plus a check at the start the established answer? | Yes. When a condition cannot be tested and acted on in one step, it is checked again at the point of use. The second check carries the guarantee; the cancel tidies up |
| Is the start check alone enough? | It would meet "no backup starts", but not "cancelled": entries stay registered, and AC-1 and Rule 4b ask for `CANCELLED`. The plan weighs it (2.6) and is right |
| `cancelAllWorkByTag`, `UPDATE`, `pruneWork` | Not weighed: S-2 |
| Should the worker cancel its own work when it finds auto backup off? | Weighed, but only for a cancel by name: S-2 |
| Periodic work is never finished; what does the leftover cost? | Named, not quantified: C-2 |
| Threading of the state read | Said: a direct executor, on WorkManager's task thread, or on the caller's thread if the future is already complete. Nothing blocks. An exception in the listener is caught, with the reason why that matters |
| The process dies before the listener runs | Not said: S-3 |
| Other emitters of the event | Covered (2.4). They do not always run with auto backup on. An app update with auto backup off now takes the new path, as Rule 4b wants; this also removes a leftover registration. With auto backup on nothing changes |
| Battery and quota | Two queries per switch-off; fewer jobs afterwards |
| Is the red run a sufficient probe? | Yes. S6 passes at the start only if an entry can be held and finishes. S5 must fail with `CANCELLED, worker stopped: true`. A2 passes only if the event reaches the handler. The tool checks the reasons. One statement about it is too wide: C-1 |

**Is the verification proportionate?** 25 tests, 17 injections and 22 runs are much for eight production edits, three of which are comments only. But the story prescribes twelve injections, each with its own run. The three added
ones each protect a decision no other injection reaches, and the two re-runs cover lines next to an edit and a changed set-up. I would not cut any. The plan is honest about what is not verified: compilation, the
harness facts, the order on a phone, the state after U-072.

## 3. Recommendations

### Should

**S-1. The race when the switch is turned on again at once (2.2).** Q4 says a late cancel "meets only the old id, which is gone". That is true for `REGULAR`: `cancelAll()` ends the old entry and the new
one has another id. It is not true for `INCOMING`, which `cancelAll()` does not touch. An `INCOMING` entry read as waiting can start after "on" was stored, pass the check and then be stopped by the late cancel. So the sentence
"the two rules together leave no case in which a backup that has begun to work is stopped by the switch" is too strong. It needs two taps within the time between a query and a cancel, and no message is lost. Replace Q4 by:

> | Q4 | Off and on again within milliseconds | `REGULAR`: a late cancel meets only the old id, which `cancelAll()` has ended; the new registration has another id (AC-4). `INCOMING`: `cancelAll()` does not touch it, so a late cancel can still end the old entry, also one that has just started and read "on". Accepted: the watermark covers only confirmed messages, and the new regular registration, or the next trigger when the regular schedule is "Never", takes the rest |

And begin the sentence before the table with "As long as auto backup is not switched on again in the same moment, the two rules together leave no case …".

**S-2. Missing alternatives (2.6), and the reason against self-cancelling (2.3).** The plan rejects self-cancelling because "a worker that cancels by name could hit a registration made a moment earlier". A cancel by
the worker's own `id` would not. The decision is still right, for other reasons. Add to 2.6:

> | The worker cancels its own entry by its `id` when it finds auto backup off | Safe against a new registration, and it would remove the leftover. But the run would end as `CANCELLED`, while the contract asks for `Result.success()` and describes the leftover (limit 2; ruling 119). The gain is only the empty starts of the leftover |
> | `cancelAllWorkByTag` | Also stops running work, like the cancel by name |
> | `UPDATE` with a long delay or a constraint that is never met | The entry stays registered instead of being cancelled, and switching on again would have to undo it |
> | `pruneWork` | Removes only records of finished work; cancels nothing |

In 2.3 replace "and a worker that cancels by name could hit a registration made a moment earlier by switching on again" by "and the run has to end with success (2.6)".

**S-3. The process dies between the call and the cancel (2.2).** The waiting work is stored in WorkManager's database and survives. Starting the process does not emit the event, so nobody repeats the cancel. Add:

> | Q5 | The process dies before the listener has run | Waiting entries, and the content trigger if its cancel had not run either, stay registered until the next settings event or app update. `scheduleIncoming()` declines while auto backup is off, and each `INCOMING` or `REGULAR` start ends at once |

**S-4. What the user sees (section 11, Usability).** The row says only that no text changes. Two consequences belong there. Until now switching off also stopped a running regular backup. The cancel
button acts only on runs started on the screen, and automatic runs show no progress. And the messages of a cancelled incoming backup are not saved until auto backup is on again or a manual backup runs. Both follow from the owner's decision. Add:

> After switching off, an automatic backup that is running goes on unseen until it ends; the app offers no way to stop it except switching on again (SC-3). Messages whose waiting backup was cancelled are saved by a
> manual backup, or after switching on again: at once by the new regular registration, or with the next message when the regular schedule is "Never".

### Could

**C-1. L9 is not fully shown at I1.** The retry half is (S2's precondition). The periodic half is not: in the red run S5 fails before the worker is released. It is first shown by S5 in the green run (I2 step 5, row D7). Change the status of L9 to
"read; the retry half shown at I1, the periodic half at I2".

**C-2. The cost of the leftover (2.3, R5).** The regular schedules are 30 minutes, 1, 2, 6 and 24 hours. Add: "At most 48 empty starts a day (30 minutes), 12 with the default of two hours; each needs the network constraint to be met, reads one setting and writes one line."

**C-3. AC-8 says "exactly one line" with the app's tag.** `assertEndsAtOnce` counts only lines that begin with `BackupWorker`. That is sensible, because `App` also logs with this tag in the background. Say so in 5.1, so that a reviewer does not take it for a gap.

**C-4. The commands of 8.2 carry `\|`** because they stand in a table. Add below it: "In the raw file `\|` stands for `|`; remove the backslash." Copied as they are, the checks report a false difference.

**C-5. A way out for SC-3, for a later story.** Story U-076's `UPDATE` does not stop a running regular backup. If the owner wants off-and-on to spare it, `App` could leave out `cancelAll()` when auto backup is on and cancel only the content trigger when the
incoming schedule is "Never". That changes AC-7 (b) and belongs in its own story. Add this one sentence to SC-3, so that the owner's list has an option and not only a limit.

## Overall Verdict

**Verdict:** PASS with recommendations

**Rationale:** The design is the established answer to a race the library cannot close, its reasoning is explicit, and the tests prove what a unit test can prove here. The recommendations correct one sentence and
complete the reasons; none changes what is built.

**Iteration:** 1

## Not verified

- WorkManager 2.9.1 and its test library were not opened again; L1 to L5, L8 and L9 rest on the plan's reading.
- The books were not opened; the references were compared from memory.
- Nothing was compiled or run. The device procedure was read only.

## Phase Completion Report
---
story_id: "U-083"
phase: "plan-gate/expert-depth-check"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-083/expert-depth-check.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
---
