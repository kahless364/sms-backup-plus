---
artifact_type: plan-review
story_id: "U-085"
gate_id: "plan-review"
checkpoint: "plan-gate"
verdict: "PASS"
agent: "Solution Architect (separate reviewer instance)"
timestamp: "2026-12-25T04:55:00Z"
iteration: 2
reviewed_artifact: "sdlc/artifacts/build/sprints/sprint-025/U-085/plan.md (blob 207808964a06218b3ea1643d9e459471d9b62050, iteration 3 with Amendments A1 and A2, working tree)"
base_commit: "4b0d298e"
blockers: 0
observations: 4
---

# Plan Review: U-085 (pass 2, plan with Amendments A1 and A2)

## Verdict: PASS

No Blocker, no Should. Two Could, four Observations, and three wording points for the orchestrator that do not hold up the build.

- Both Blockers of pass 1 are closed, and so are all its other findings.
- **The cure of PO-AB is sound.** I found no order of events in which it loses an SMS that the code without it would have kept, and none beyond the accepted duplicate.
- The planned code meets REQ-MODERNIZATION-020 as CR-022 has reworded it.
- The replay matched in every point.

**How it was checked**

- Read: the plan's changes since pass 1, sections 5 to 13 again in full, the story's and the requirement's changes, CR-022's close-out texts and conditions, Records 93 and 94.
- Replayed in a new scratch clone at `4b0d298e`.
- Traced by hand: the cure, the six tests of AC-14 on the start code and on the fixed code, and the failing sets of eight injections.
- **Not done:** no Gradle, compilation, test, device or network. That the code compiles, the coverage totals (1679 and 583) and the 30,000 model histories rest on section 12 of the plan.

## 1. The findings of pass 1

| Finding | State | Seen where |
|---|---|---|
| B-1, M-H15's third test | **Closed** | `WANT` and the table hold `firstRun_rowNotReadable_…`; the plan says why the model had missed it |
| B-2, approved text first | **Closed** | `4b0d298e`: AC-17, AC-21, AC-24, the Description, the Constraints, and the parenthesis in the overlap note are changed before the start |
| S-1, missing rows | **Closed** | D1 covers I0, I5 and I6; D14 takes any other difference |
| S-2, `mutation-log.md` | **Closed** | The tool writes the `APPLYING` entry with the expected set before the edit; seen in the replay |
| C-1, C-2 | **Closed** | Section 9; section 7, "Only read" |
| C-3 | **Closed** | The requirement's note names both ways an entry arises |
| O-1 | **Closed** | Coverage totals are compared after I3 |
| O-2 | **Closed** | M-H24 |
| O-3, O-4, O-5 | **Closed** | 2.1; section 7; Records 92 to 94 are committed |

## 2. The cure

`setMaxSyncedDateAfterAppend` as it will be, all under one hold of the record's lock:

1. Read the stored watermark, compute the new one, read the record.
2. If `stored <= 0 && watermark > 0`: remove every entry dated at or above the new watermark.
3. Add the uploaded row's own entry, prune, and write everything in one commit.

**Traces**

| Case | Result |
|---|---|
| Ordinary first backup, no limit | Uploads and order are unchanged: the rows are chosen before the first upload, and such a run never consults the record. Rejected rows behind the first upload are recorded again when the run reaches them |
| Loss by the limit (limit 2: S1, R1, R2, R3, S2, N) | After widening: [1, 2, 3], [4, 5], N rejected, nothing. Each SMS is uploaded once |
| Loss by a stopped upload (two of the same date) | [1], then [2, 3], then nothing |
| Cut-off restore | Its one SMS loses its entry if the first upload is dated at or before it. It is then uploaded once, and that upload records it |
| Restore beside the first upload | Only the SMS between entry and raise. A raise before the write makes `stored > 0`, so the cure does not act. Later restored rows keep their entries |
| Later backup | `stored > 0`: the cure does not act |
| MMS, call log | The method returns before the cure |
| Reset while a backup runs (not in the plan's table, see C-1) | The Reset empties the record. The next upload stores the first watermark and can only remove entries of rows rejected since. They are looked at once more; nothing is lost |

**"At or above" is right.** With "above", an SMS of the first upload's own date keeps its entry and is passed over for good (M-H26).

**E-37 does not weaken the lock test.** Its question is whether two unlocked read-modify-writes lose an entry, and both threads still write the same 600 entries. Without the edit, the first backup write could remove entries the other thread had already written.

**The six tests**

- **The two red ones fail for the stated reason.** At the start `groupWidened_recordedSmsBehindTheStop_…` uploads [1, 2], [3, 4], nothing, nothing, so SMS 5 is missing. `groupWidened_uploadStops…` finds nothing after the stop, so 2 and 3 are missing.
- **The four guards pass on both sides** and guard what they say. The plan states openly that no injection breaks the "once more at most" half of `cutOffRestore_…`.

## 3. Injections: expected sets derived from the code and the test text

| Id | Derived set | Against `WANT` |
|---|---|---|
| M-H9 | The three `firstRun_limit…`. Both `groupWidened_…` pass: the cure frees SMS 5 even with a `LIMIT` | equal |
| M-H10 | `firstRun_rejectedRowIsTriedAgain`; `groupWidened_recorded…` (SMS 1 never goes up) | equal |
| M-H24 | The three upgrade tests of AC-1 and AC-4; the two `failedSeed_upgrade_…` of U-082 | equal |
| M-H25 | Both `groupWidened_…` | equal |
| M-H26 | `groupWidened_uploadStops…`, missing SMS 2 only | equal |
| M-H27 | `laterUpload_…`, `restoreBeside…`, `groupWidened_uploadStops…` | equal |
| M-H28 | The three `firstRun_limit…`, `firstRun_withoutALimit_…` | equal |
| M-H29 | The ten tests of the table | equal |

M-H15's set of three is right too. The six new tests change no other set that I could find.

## 4. The plan against the story and the requirement

- **AC-14** is mapped in sections 2, 5, 7 and 13. Its names, labels and injections agree with the story.
- **AC-16:** the exception matches the traces above.
- **AC-17 (a) to (d) and the guard:** each has its test, with the numbers and the order the criterion states.
- **AC-21:** the first run's loop ends at the first SMS beyond the limit that the record does not hold.
- **AC-23:** nothing is removed without a watermark. The first one removes what is dated at or above it, then the pruning takes what is six hours or more below.
- **AC-24:** both exceptions are true of the code.
- **The note, its price and its five limits** describe what the code does, except for the words in point 1 below.

### The planner's three remarks

All three are right, all three concern wording, and **none needs a correction before the build.** CR-022 is implemented and its script applies all eleven close-out edits or none. So one short new change record at U-085's close should carry all three.

1. **"Entries dated before it stay".** This is too wide: those six hours or more below go in the same write. AC-23 says it rightly, and no query reaches those SMS again. *Do:* add "(those W or more below it are pruned, AC-23)".
2. **AC-24's evidence, "pass without edits".** One comment line of `BackupWorkerIntegrationTest` changes, as the story's AC-9 asks. No statement does, so the evidence keeps its value. *Do:* write "without edits to their statements", and let the QA record say the same.
3. **Z-4, the last sentence of its fourth point.** This one would make an untrue sentence approved. After a failed seeding there is a watermark and no marker, so the upload writes no marker. After a restore's raise the next backup seeds and counts the waiting SMS as backed up. *Do:* correct Z-4 with the planner's sentence **before the close-out script runs**. The script's old and new texts and its end blob change with it.

## 5. The start state

- `START` as `4b0d298e` or a later documents-only commit is checked in I0 (ancestor, and no change under `WATCH`).
- The requirement is `9ce4c75c…` and the design `1e606818…`. Both equal CR-022's table, and I6 prints both again.
- `WATCH` holds the paths AC-12 says must not change.
- **CR-022's five searches on the applied plan print 1, 1, 5, 1 and 2 lines.** The `removeIf` line stands directly below its condition.

## 6. Replay: no mismatch

- The tool `11b7a63e…`, the five new files, parts 0, 1 and 2 with every blob.
- The nine numstat pairs, among them `119 35`, `31 4` and `13 15`.
- 39 injected states and 39 restores. `mutation-log.md` had 39 `APPLYING` and 39 `restored` lines.
- `@Test` count 1106. The frozen rule's hash is unchanged. The nine `moveTo` lines stand where 2.8 says.
- `Fetcher` differs from the state of pass 1 in comments only.

## 7. Consistency after two amendments

- 33 (17 and 16), 1106, 112 files, 29 and 10, 44 as 16 and 28, 79 cases and 43 verdicts agree everywhere.
- Older figures and blobs stand only in the history of A1 and A2, and in SC-P5 (C-2).
- The decision table and the conventions keep their meaning. No command and no tool text calls the external `diff` or `cmp`.

## Open points

**C-1 (Could), section 2.9, table "Every case that passes the method".** A Reset while a backup is uploading also makes the next upload store the first watermark. The table names Reset only as a method that is not touched. Add the row; the outcome is harmless (section 2 above).

**C-2 (Could), section 11, SC-P5, line 2848.** "Eleven added injections" was right for 23. With 29 it is seventeen (M-H13 to M-H29).

**O-1.** The reason given for the kept entries, "every older row has just been looked at in this very run" (2.9; also in the requirement's note), is not exact for every row. A received SMS that a contact group's query leaves out is not looked at. Such a row has an entry only if an earlier run with another group fetched it and the converter then rejected it. Widening to everybody before the first upload covers it, so no claim of AC-14 is broken.

**O-2.** M-H27 and M-H29 run one class only, so their sets say nothing about other classes. The plan states this. It is enough for AC-11.

**O-3.** The group tests use the real converter and contact lookup for the first time in the red run. By reading they behave as the model's stand-ins do. D3 is the right row if not.

**O-4.** The coverage totals (1679 and 583) are still counted by the planner only. They are now compared at run 4 instead of the last run, so a difference costs little.

## Pass 1

Iteration 1, plan blob `a6b5281d…`, base `bbe5f6be`: **FAIL.** 2 Blockers (B-1, B-2), 2 Should (S-1, S-2), 3 Could (C-1 to C-3), 5 Observations (O-1 to O-5). All are closed; see section 1.
