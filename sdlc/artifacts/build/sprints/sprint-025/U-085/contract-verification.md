---
artifact_type: gate-result
gate: contract-verification
gate_id: "contract-verification"
checkpoint: plan-gate
story_id: "U-085"
verdict: PASS
severity: blocking
iteration: 2
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-25T04:46:29Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-085/plan.md (iteration 3 with Amendments A1 and A2, uncommitted, blob 207808964a06218b3ea1643d9e459471d9b62050)"
base_commit: "4b0d298e"
contracts_checked:
  - CNTR-MODERNIZATION-004 (scheduler, version 6: Rules 6 and 9)
  - CNTR-MODERNIZATION-006 (state repository; unchanged since pass 1)
  - CNTR-MODERNIZATION-007 (mail transport, version 3, Rule 6)
  - the other contracts (searched only)
designs_checked:
  - DES-MODERNIZATION-014 (D14; the record as A5 and D14 describe it)
requirements_checked:
  - REQ-MODERNIZATION-020 (blob 9ce4c75c49ff1dde586e74cb7a6b5399ba57b5bd, as changed by CR-022, Part 1)
change_records_checked:
  - CR-022 (Part 1, the close-out edits, the script's close mode, both review passes in part)
blockers: 0
recommendations: 5
---

# Gate Report: contract-verification (U-085), iteration 2

## Verdict: PASS

No approved sentence is contradicted by the planned build as the documents stand now. B-1 of pass 1 is closed. One note sentence is imprecise (R-2) and one pending close-out sentence is incomplete (R-1). Neither needs a change before the build.

**How checked.** The plan's edits were applied with the plan's tool (blob `11b7a63e…`, as stated) in a new clone of `4b0d298e` outside the repository. Parts 0, 1 and 2 applied cleanly, `state fixed` shows the plan's blobs, and the nine numstat pairs and five new files are as stated. The result was read. Nothing was built or run, so every statement about a test is about its text.

## 1. B-1: closed

All six sentences of pass 1 are changed: AC-17, the Description, the Constraints, AC-24, AC-21 and the note on overlapping operations.

### The requirement against the resulting code

| Sentence | Finding in the applied code |
|----------|-----------------------------|
| Description: the first run does not change except as AC-14, AC-16 and AC-17 (limit, record holds an entry) | Holds. The cure also acts without a limit, but it changes only what the record keeps: the first run uploads the same SMS, and later runs come closer to the version before the fix, which kept no record |
| Description: "exactly once" | The cure serves it. An SMS rejected before the first upload is no longer kept out by its entry. What remains is stated (limits (4) and (5)) or is older than the build (ruling 201, stated only at the close) |
| Constraints, "Behaviour preserved" with the AC-17 exception | Holds, for the same reason |
| Note: who writes entries before the first upload | `recordExaminedSms`, `recordRestoredSms`; the restore inserts only inbox and sent SMS and raises the watermark after each insert. True |
| Note: when the limit works differently; what the run does | `run.watermark > 0` not met, `max > 0`, record not empty; all rows in date order; recorded rows and at most `max` others; `break` at the next other one. True |
| Note: what the first upload does | `stored <= 0 && watermark > 0` removes `dateOf >= watermark` before the uploaded row is added. True. "Entries dated before it stay": see R-2 |
| Note: what follows; why; what stays | True. The marker is written by the same write, so the next run finds an SMS of the upload's own date in the window |
| Note: price and limits (1) to (5) | True. (2): `BulkFetcher` counts recorded rows. (5): `raiseSmsWatermark` forgets nothing |
| Note of open code | True of HEAD; deleted by Z-1 |
| Note on overlapping operations, "or stored its first upload" | True: while the stored watermark is not above 0, only the SMS the restore is inserting is unraised |
| AC-16 with its exception, "once more" | Holds against the cure. The forgotten entry of a restored SMS in flight is re-added if the run uploads it; if the run stops before it, a later run uploads it once. A restored SMS that was raised ends the "no watermark" state, so no second one is exposed |
| AC-17, first half and the -1 marker | True (`markFirstRunDone()`; same three keys as `isFirstBackup()`) |
| AC-17, second half | True, as above |
| AC-21 | The look-back's queries are unchanged; a first run examines further rows only on the new path and ends at the first SMS beyond the limit that is not recorded. True |
| AC-23 | Nothing is pruned while there is no watermark; at the first watermark the entries at or above it go (except the uploaded one) and, by `prune`, those W or more below. True |
| AC-24, both exceptions | True. The cure adds none: the code before the fix also tried a rejected SMS again |
| Verification Method | The loop AC-21 asks to be read is `getFirstRunSmsItems`; it ends as described |

### AC-17's evidence cases (all in `SmsFirstRunTest`)

| Case | Test | Matches the words |
|------|------|-------------------|
| (a) | `firstRun_limitOne_rejectedRowFirst_laterSmsUploaded`, `firstRun_limitOne_twoRejectedRows_laterSmsUploaded` | Yes |
| (b) | `firstRun_limitTwo_recordedRowsDoNotCount_theOthersDo` | Yes |
| (c) | `groupWidened_recordedSmsBehindTheStop_uploaded` | Yes: five uploads over four backups, then none |
| (d) | `groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded` | Yes: two of the same date, stop after the first |
| Guard | `firstRun_rejectedRowIsTriedAgain` | Yes |

The "existing first-run tests" are not edited. The one existing test that gets a start value (E-37) is the record-lock test `recordLock_twoThreadsWithSeparatePreferences_everyEntryIsKept`.

## 2. The planner's three remarks

| # | Judgement | What must happen |
|---|-----------|------------------|
| 1 "Entries dated before it stay" | **Loose.** Read by itself it is too wide: entries six hours or more older go in the same write. It stands in the bullet on what the first upload's forgetting does, AC-23 (a criterion) states the whole, and no query reaches those entries again. The pruning is there since U-070, so the build does not break anything new | Nothing before the build. R-2 at the close |
| 2 AC-24 "pass without edits" | **Right as it stands.** E-32 changes one comment line, which the story's AC-9 asks for; no statement of a test changes, and the frozen signature the sentence is about is untouched | Nothing |
| 3 Z-4, last point | **Incomplete, not yet approved text.** Each "only if" is literally true, but a reader concludes that after a failed seeding an SMS less than six hours below the raised date is taken. It is not: that upload writes no marker, the next backup seeds and counts it | Correct before `close` (R-1). The build does not depend on it |

## 3. DES-MODERNIZATION-014, D14

The planned code, cure included, contradicts no condition as written. Condition (iv) is kept; only its explanation is dated (D-3). No outcome or validation row speaks of what the record holds at the first watermark or of its pruning; "not in the record" (A5) stays true. **No D-edit must come before the build.**

## 4. Contracts for the cure

- **CNTR-007 v3, Rule 6:** "Only after a normal return may the caller, for the messages of that call, advance the watermark (from the returned date and no other), enter them into the look-back record or count them as backed up. After a throw, of whatever type, it MUST NOT." **Kept.** The removal runs inside that one write, after the return; with no stored watermark above 0 the new one is the returned date. Removing other rows' entries is nothing the rule speaks of.
- **CNTR-004 v6:** Rule 6 (restore resumable, no duplicate rows on the phone) and Rule 9 are untouched.
- **CNTR-006** and the rest: nothing met or broken. No contract governs the restore's watermark or the preferences.

## 5. Plan sections 10 and 13

True against the record and the requirement: the split before and after the build, the two facts CR-022 changed, the sentence-by-sentence table, and section 13's list of what is met. One trivial point in the plan's verdict paragraph (R-4).

**Close-out conditions.** The five searches are saved by I6 (`I6-cr022.txt`, expected 1, 1, 5, 1, 2, the line above `removeIf`, both documents' blobs). The tests the conditions name stand by name in the end gate's judged output. The rulings are in the appendix (`Ruling 199`, `Ruling 201`, `PO-Z, on story`: one line each today). Z-6 rests on Record 90 and the story's diff. Checkable.

## 6. Pass 1's recommendations

| # | State |
|---|-------|
| R-1 (note's wording) | Closed: restore entries, "among SMS", the stop are in CR-022's note |
| R-2 (PO-Z's reach) | Closed: ruling 199 |
| R-3 (dated note in DES-014) | Closed: D-2 |
| R-4 (ruling 197 not recorded) | Closed: Record 92 |
| R-5 (leftovers raised twice) | Closed |
| R-6 (hand-over to U-088 and U-089) | Closed |
| R-7 (U-089, limit 2) | Closed |
| R-8 (the lock and the turn) | Closed: section 10 |
| R-9 (AC-22) | Closed: section 13 |

## Recommendations (none blocks the build)

- **R-1 (CR-022, Z-4; plan section 10, remark 3).** Take the planner's ending: "..., and in a first run, or in a backup whose seeding failed, only if the record is marked as complete by then (ruling 201)". **The clean way:** a dated addition in CR-022 that changes Z-4's New text, with a ruling in the decision appendix, committed before `close`. By my reading this is allowed: the state machine only limits the status moves of an implemented record (to `superseded`), I found no framework rule that freezes its text, and CR-018 got four further close-out edits "as a dated addition" (X-10 to X-13). A new change record is out of proportion for one clause. The record's own rule for a new one speaks of a build that differs, which this is not. Change the text in the record itself, because the script reads it from there; do not edit the requirement by hand. Recompute REQ-020's two "After close-out" blobs: `close` does not compare its result with them, so stale values would pass unnoticed. The count of close-out edits stays 11.
- **R-2 (requirement, the note on the first run; optional, at the close).** "Entries dated before it stay" becomes "Entries dated less than six hours before it stay". It can go into the same dated addition. The script tests for exactly 11 close-out edits, so either widen an existing edit or add one and change that number.
- **R-3 (plan section 10, the facts for the bug record).** The loss behind remark 3 (failed seeding, then a restore's raise) is not covered by the words of rulings 162, 200 or 201. Let the ruling of R-1 say it is accepted or not, and put it into the same bug record.
- **R-4 (plan, `## Verdict`).** "At most one accepted duplicate for each cut-off restore": also for a restore at work when the first upload is stored (ruling 202).
- **R-5 (for the orchestrator).** Until the close, ruling 201's case stands in the decision appendix and not in the requirement (Z-2 adds it). If `close` were not run, it would have to reach the requirement another way, as CR-022 already says for Z-2, Z-6 and Z-7.

## Pass 1

**FAIL** (plan blob `a6b5281dfeee54b496711471b1906acbb4b44266`, base `bbe5f6be`). One blocker, B-1: ruling 197's first run contradicted approved sentences of REQ-MODERNIZATION-020 (AC-17, the Description, the Constraints, AC-24, AC-21, the note on overlapping operations), so the requirement had to change before the build. No contract and no plan code was at fault. Nine recommendations (section 6).

## Phase Completion Report
---
story_id: "U-085"
phase: "plan-gate/contract-verification"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-085/contract-verification.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
notes: "Iteration 2. B-1 closed by CR-022, Part 1. Five recommendations, none blocking. Verified by reading the applied edits; nothing was built or run."
---
