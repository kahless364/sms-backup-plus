---
artifact_type: gate-result
gate: contract-verification
gate_id: "contract-verification"
checkpoint: plan-gate
story_id: "U-083"
verdict: PASS
severity: blocking
iteration: 1
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-23T03:45:00Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-083/plan.md (iteration 1, blob dd022b70b23f2d5874523ea95cc2a6769aa28518)"
base_commit: "df94dd41"
contracts_checked:
  - CNTR-MODERNIZATION-004 (version 5, approved)
  - CNTR-MODERNIZATION-005 (the broadcast)
designs_checked:
  - DES-MODERNIZATION-005 (every line on switching off, cancelling and the port)
blockers: 0
---

# Gate Report: contract-verification — U-083

## Verdict: PASS

- **Blockers:** none.
- All 17 acceptance and 3 integration criteria have a step whose evidence can show them.
- Both halves of the owner's decision hold at the switch-off. The accepted race is within the owner's words (section 3).
- **Off and on again** still stops a running regular backup. The story excludes it, and the decision speaks only of switching off.
  Recommendation: record it as a known limit and tell the owner; no question is needed before the build.
- After this story the code is at version 5 for everything K-4 names.
- **For the orchestrator:** four observations (section 7).

**How this was checked.** The plan's texts were extracted in a scratch folder outside the repository and compared with the code at
`HEAD` (`df94dd41`; no file under `app/`, the build files or the contracts differs from the plan's `6df7393f`).
The blobs of the three new test files, the tool and both states of `BackupWorkerForegroundTest.kt` equal the plan's. Eight of the nine
old texts of E-1 to E-8 and E-10 occur once at `HEAD`; E-3 occurs only after story U-076, as the plan says. Each of the 17 injections finds
its place once in the edited text. The close-out edits of CR-018 were applied to the contract in memory. Nothing was compiled or run with Gradle.

## 1. Criteria to steps

| Criterion | Step and evidence | Shows the criterion? |
|-----------|-------------------|----------------------|
| AC-1 | S1 (in its delay), S2 (after a retry); M-A1 | Yes. S2 first asserts `ENQUEUED after 1`, so it is a wait after a retry |
| AC-2 | S3 (starts with an empty call), S4 (one-time entry); M-A2, M-A3 | Yes |
| AC-3 | S5, S6; M-A4 | Yes. State and `isStopped` are asserted before and after the call; the end state after the release too |
| AC-4 | S7 with M-A14, S8, reading at I5 step 5 | Yes. S7 has a running and a blocked entry under one name, so a cancel by name fails it: more than the story asks |
| AC-5 | Reading at I5 step 5 | Yes. In E-7 `get()` stands only in the listener |
| AC-6 | S9, S10; M-A5 | Yes: id and state compared |
| AC-7 | A1, A2; M-A6, M-A7 | Yes. The whole list of calls is compared, in order for "on" |
| AC-8 | R1, R2; M-A8 to M-A11 | Yes: result, line, level, no query, no transport, stored progress, then a manual backup uploads the SMS. The line count covers lines that begin with `BackupWorker` (depth report, C-3) |
| AC-9 | R3 to R6; M-A8, M-A9, M-A12 | Yes. The setting changes inside the run; the next start has attempt 1 |
| AC-10 | R7 to R12; M-A10, M-A12 | Yes |
| AC-11 | 1.2; I2 steps 3 to 5; I5 gate; M-A17 | Yes. The search was repeated at `HEAD`: only `BackupWorkerForegroundTest` runs these two types |
| AC-12 | I1; the tool checks the reason of each failure | Yes |
| AC-13 | I3, I4, `mutation-log.md` | Yes. The failing sets were read against the tests and agree. Every test but S8 is in at least one set, as the criterion allows |
| AC-14 | I2 step 2, I5 step 3, section 9 | Yes. No body of an existing scheduler method changes |
| AC-15 | I0 step 2, I5 step 3, section 9 | Yes |
| AC-16 | Gates at I0 and I5, with the command of the criterion | Yes |
| AC-17 | Section 9a | Yes. The noted id must be listed as `CANCELLED`, so an empty reading is not a pass |
| IC-1 | I5 step 3 | Yes: four lines, one of them a javadoc link |
| IC-2 | E-5, `assembleDebug`, reading | Yes: no parameter, `void` |
| IC-3 | 8.1, 8.2 | Yes. All five hand-over texts are in the contract already |

## 2. Rulings and the words of the criteria

| Ruling or concern | Departs from a criterion's words? | Covered by the story's notes? |
|-------------------|-----------------------------------|-------------------------------|
| 119, another app's backup | No. Terms, AC-6 and AC-10 say it | Yes, Q-1 |
| 119, leftover regular registration | No. "Accepted limitation" and "Ends at once" say it | Yes, Q-3 |
| 137, SC-1 (three comment lines) | No. AC-14 names files and bodies; the file is on its list | Yes |
| 137, SC-2 (three test files) | No. "Affected Code" calls the names working names | Yes |
| 137, SC-3 (off and on again) | No. "Out of scope" names it | Yes |
| 137, SC-4 (17 injections, 22 runs) | No. "The plan's figures govern" | Yes |
| 137, SC-5 (the red run is the probe) | **Yes:** P-1 asks for "a throw-away probe at `<start>`" | Yes. The red run is at `<start>` and asserts both facts P-1 names |
| 137, SC-6 (frontmatter) | No | Accepted, but not carried out yet (O-1) |
| 137, SC-7 (known limit 1) | No | Accepted: no edit |

## 3. The owner's decision

"Switching auto backup off also cancels automatic backups that are waiting; a backup that is already running finishes."

| Case in the plan | First half | Second half |
|------------------|------------|-------------|
| Waiting at the switch | Cancelled | - |
| Running at the switch | - | Finishes |
| Running, then waits again (Q1, leftover) | Not cancelled, but every later start does nothing | Finishes |
| Enqueued just after the reading (Q2, Q3) | The same | - |
| State not readable | The same; a warning is logged | Finishes |
| Read as waiting, starts, is stopped (the race) | Cancelled a moment late | See below |

**The race is within the owner's words.** "Already running" means running when the switch is used. This entry was waiting then. It starts after the setting was
stored: the listener posts the event, and the preference is stored before the posted event runs. So the run reads "off" and would
have ended without reading a message. No upload is cut off. Known limit (1) of the contract accepts the case. The argument has one gap, when the
switch is turned on again within the same moment (depth report, S-1).

**Off and on again during a running regular backup (SC-3).**
- *What the story says:* out of scope is "What other settings changes do while auto backup is on: `cancelAll()` and re-registration stay as they are,
  including that a settings change then stops a running regular backup."
- *Is that consistent with the decision?* Yes, by its words. The second half says what switching **off** does, and that holds. The stop comes from
  switching **on**, as today and as with any settings change while auto backup is on. Rule 4b has the same scope.
- *But* the story's goal "none is cut off in the middle" can be read more widely, and the owner may be surprised.
- **Recommendation: record it as a known limit and tell the owner; do not hold the build.** Nothing confirmed is lost, and the new registration has no first-run
  delay, so it continues above the watermark. Text for the owner's list:

> Switching auto backup off and on again while a regular backup is running stops that backup; a new one starts at once and continues where
> it stopped. The same happens when any other automatic-backup setting is changed during a regular backup. It can be changed in a small story if you want.

## 4. Contract CNTR-MODERNIZATION-004, version 5

### Rule 4b, sentence by sentence

| Sentence | Plan |
|----------|------|
| Waiting `INCOMING` and `REGULAR` (`ENQUEUED`, `BLOCKED`, after a retry or a stop) "MUST be cancelled" | E-7: both states, by id |
| "the content trigger MUST be cancelled" | E-7: by name, first |
| Running "MUST NOT be stopped by the switch" | E-7 leaves `RUNNING`. The exception is known limit (1) |
| A start while off "MUST end at once with `Result.success()`, without reading messages or connecting" | E-8 stands before the transport is made and before any query |
| `BROADCAST_INTENT`, `MANUAL`, `SKIP`, restore "are not affected"; `isBackground()` "is not the test" | Two types named in both places; `isBackground()` not used |
| "Switched off" = `App` handles the event while the setting is false, whatever emitted it | E-1, E-2: the branch in `rescheduleJobs()`. An app update with auto backup off therefore also uses the new operation |
| "The operation is then `cancelWaitingAutomatic()`" | E-2 |
| Limits (1) to (3) | 2.2; 2.3 (leftover); 8.5 (BUG-033) |

### Other places

| Place | Finding |
|-------|---------|
| Name and signature, `cancelWaitingAutomatic(): Unit` | `void cancelWaitingAutomatic()`: equal |
| Unique names and policies; "Cancelling" below the table | No name, request or policy changes. Trigger by name, entries by id: equal |
| Rule 1 | No scheduler type in the port |
| Rule 4 (boot with auto backup off calls `cancelAll()`) | Unchanged |
| Rule 7 ("never stops a run it has read as running") | Equal |
| Consumers row | `App` is already named; true before and after |
| Caller note | Lacks the new call until X-7 |
| Port javadoc note, "eleven operations", v5 | E-3; counted: seven scheduling and four cancelling operations |

### K-4 after this story

| K-4 names | Afterwards |
|-----------|------------|
| The operation does not exist; `App` always calls `cancelAll()`; the worker does not read the setting | All three gone: E-5 and E-7; E-1 and E-2; E-8 |
| The interface block, "Surface provenance", "Cancelling", "Current version", "Backward compatibility", Rules 4b and 7 | True for the code |

**The code is then at version 5 for everything K-4 names.**

### What a run that ends at the start reports

The contract says it: `Result.success()` (Rule 4b). This fits Error Handling, which reserves retry and failure for failed runs; a retry would come back, and a
failure would claim an error. On the screen nothing changes: `MainViewModel` observes only runs started there, and the contract says the end of an `INCOMING` or
`REGULAR` run "is not observed". The watermark, from which the date of the last backup comes, is not written (R1, R2 check it).

## 5. Close-out edits of CR-018

| Edit | Old text in the contract today | Condition in 8.2 | Exact? |
|------|-------------------------------|------------------|--------|
| X-5a (restated, Amendment 1) | Once | Operation exists, is used, worker reads the setting | Yes. The plan names the restated text; the first form is superseded |
| X-7 | Once | `App` calls exactly the four operations | Yes |
| X-8 | Once | Javadoc says v5 and eleven; eleven operations counted | Yes |
| X-5b | 0 today; once after X-1a, X-2a, X-4 and X-5a | No item is left | Yes |

Applied in the record's order, every edit for this contract finds its text once. The plan is right that the `git diff` of AC-14 must run first.

## 6. Designs, the broadcast and BUG-033

- **DES-MODERNIZATION-005:** no sentence contradicts the end state. The port block, the operations table, the paragraph on cancellation and the validation row describe
  what the plan builds. The risk row on the race says "the run ends as a cancellation and cannot start again": true.
- **CNTR-MODERNIZATION-005:** "This will work even when Auto Backup is disabled" stays true. The receiver, `scheduleImmediate()` and a `BROADCAST_INTENT` run are untouched (S9, R7).
- **BUG-033 is not claimed.** Section 8.5 says "Not fixed here". What changes for it: after a disconnect, a regular or incoming run that starts
  ends at once instead of trying a login without data. The registrations still stay, and a run in progress at the disconnect is not affected.

## 7. Observations for the orchestrator

- **O-1.** The story's frontmatter still has `integration_contracts: []`, although ruling 137 accepts SC-6. Set it to `CNTR-MODERNIZATION-004` before the build. Not a blocker: the
  story's body and the plan name the contract, and it is approved.
- **O-2.** After X-5b the list "Code not yet at v5" is gone, but the changelog entry for v5, item 9, still ends "an open one is listed under "Code not yet at v5"". Correct it together
  with X-5b. Proposed: "both are done."
- **O-3.** The text for the owner's list in section 3 (off and on again).
- **O-4.** The checks of 8.2 stand in a table and carry `\|` for `|`. Copied from the raw file they fail: the X-8 count then gives 0 instead of 11. Remove the backslashes when running them.

## Overall Verdict

**Verdict:** PASS

**Rationale:** Each criterion has evidence that can fail. The plan does what Rule 4b says, sentence by sentence, under the contract's name. The only departure from the story's words, the form of
the probe, is ruled. The case the owner might not expect is outside the decision's words, excluded by the story, and is to be made known.

**Iteration:** 1

## Not verified

- That the code compiles and the tests give the stated results. The failing sets were read, not run.
- The predicted start state after stories U-076, U-077 and U-081: the old texts were checked at `HEAD`, not in that state.
- The WorkManager facts L1 to L5: taken from the plan and the story, not read again in the library.
- The device procedure: read, not run. The decision appendix: only the rows named in the brief, Record 40 and ruling 129.

## Phase Completion Report
---
story_id: "U-083"
phase: "plan-gate/contract-verification"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-083/contract-verification.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
---
