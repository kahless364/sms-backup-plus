---
artifact_type: gate-result
gate: contract-verification
gate_id: "contract-verification"
checkpoint: plan-gate
story_id: "U-082"
verdict: PASS
severity: blocking
iteration: 1
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-23T02:55:36Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-082/plan.md (iteration 1, blob 3279bfdd1c40281641618f31f7106ce1f53820b8)"
base_commit: "9a455b6b"
contracts_checked:
  - CNTR-MODERNIZATION-004 (version 5, approved; Error Handling and the lines on Skip)
designs_checked:
  - DES-MODERNIZATION-014 (D14 and every line on the watermark, the look-back and Skip)
requirements_checked:
  - REQ-MODERNIZATION-020 (AC-1 to AC-25)
blockers: 0
---

# Gate Report: contract-verification — U-082

## Verdict: PASS

- **Blockers:** none, for the planner or the orchestrator.
- All 15 acceptance and 2 integration criteria have a step whose evidence can show them.
- No approved text forbids what the plan builds. REQ-MODERNIZATION-020 does not say what happens when a query fails; three of
  its phrases need a dated note (section 4). That is a hand-over, not a condition for the build.
- **For the orchestrator:** the hand-over texts of section 4 and four observations (section 6).

**How this was checked.** The edits E-1 to E-9 were applied to the `HEAD` files in a scratch folder outside the repository.
Each old text occurs once. Both results, the two test files, the two tools and all 21 injections have the blobs the plan
states; `git diff --no-index --numstat` gives `96 24` and `14 0`. The resulting code was read. Nothing was compiled or run
with Gradle, and no working-tree file under `app/` was read.

## 1. Criteria to steps

| Criterion | Step and evidence | Shows the criterion? |
|-----------|-------------------|----------------------|
| AC-1 | `failedSeed_upgrade_noCursor`, `_exception` (I1 red, I2 green): only the SMS above D, no marker; the next run seeds and uploads nothing; a later SMS once | Yes |
| AC-2 | `failedSeed_skip` ×2, `failedNewest_skip` ×2, guard `emptyPhone_skip` | Yes. MMS and a call are newer than their stored watermarks, so a half-done Skip would show. The fixture's exception quotes an address and a text, so the privacy check can fail. The guard checks success, -1 and no warning |
| AC-3 | `failedWindow_nothingPassedOver` ×2 | Yes: one MMS and one call uploaded, watermark still D, then both SMS once each |
| AC-4 | `overlappingUpgradeSeeding_lateSmsUploaded` | Yes: the second backup runs at the start of the seed query and the SMS is released directly after it |
| AC-5 | `binaryNewestDate_skip`; `realBinaryNewestDate_skip` in addition | Yes. The second one uses a real SQLite cursor and proves, in I1, what the plan so far has from documentation |
| AC-6 | `lateException_window`, `lateException_forward`; M-F8, M-F9 | Yes: the exception leaves the method and both cursors are closed |
| AC-7 | `forwardRowsNotRead` ×2 | Yes: moves for 10 and 100 rows; rows and order with limit -1 and 5. These row checks also pass at the start (I1 checks the reason of the failure), which shows "the same as at `<start>`" |
| AC-8 | F-1; `tests-unchanged-exit=0` (I7) | Yes. The class comment names both things that are not modelled |
| AC-9 | I1: `RESULT run=RED … matches`, with a check of each reason; 5.1 for the labels | Yes |
| AC-10 | I5, `mutation-log.md`, sets in T-1 | Yes. M-F1 to M-F11 are the story's rows. Each of the 17 tests is in at least one failing set (computed from T-1) |
| AC-11 | I3 (all 13 named classes and one more), I7 | Yes |
| AC-12 | I7 step 3, "After the commit" | Yes, read with ruling 132 (section 2). The blobs also show that no preference key is added. One command is missing for the committed state (O-1) |
| AC-13 | I0 step 3, I7 step 3, "After the commit"; names in the log (I7 step 4) | Yes |
| AC-14 | Gates at I0 and I7; build files and existing tests unchanged | Yes. The blobs of the new files show that no `@Ignore` is added |
| AC-15 | I7 step 4, with the wording | Yes |
| IC-1 | Methods stand beside the old ones; gate | Yes. `getMostRecentTimestamp` is untouched and still answers -1 |
| IC-2 | 5.2; the `git grep` of I7 and of section 10 | Yes. On the applied file: 4 and 6 places, as stated |

## 2. Departures from the words of a criterion

| Departure | From | Covered by the story's note (ruling 132)? |
|-----------|------|-------------------------------------------|
| The marker is looked for in `seedSmsBackupRecordUnlessMarked`, a new method | AC-12: "In `Prefs` only `seedSmsBackupRecord` and its comment change" | Yes. I read the lock test: one thread seeds while the other writes the marker, and every entry must be kept. The check inside the old method would break it, so AC-11 and AC-12 cannot both be met by the letter |
| "The first backup after the upgrade" means the first whose seeding works | REQ-MODERNIZATION-020 AC-18, not a criterion of the story; the story's AC-1 asks for this behaviour | Yes |
| 17 tests, 12 injections, nine re-runs, 26 runs | "Planned size", which says "The plan's figures govern" | Yes; not a departure from a criterion |
| M-F1 and M-F5 change the reaction, not the query call | AC-10 describes the effect ("counts as empty"). M-F1 stores an empty seed with the marker; M-F5 takes the forward rows. Both are today's defect | Yes |
| Edits and injections are applied by tools | AC-10 asks for one edit, a write-ahead line, restore and proof; T-2 does each | Yes |

`failedSeed_upgrade` and other names are split into `_noCursor` and `_exception`. The story asks for both failures to be tested, so
this needs no ruling. I found no departure that the note leaves out.

## 3. BUG-031: is every item carried once?

| Item | This plan | U-084 |
|------|-----------|-------|
| 2 (a) to (d) | Yes: E-1, E-3, E-7, as rulings 92 (Q-2, Q-3) ask | - |
| 3 | Yes: E-8, E-9 | - |
| 7, row I-6 | Yes: F-1 | - |
| 9 | Yes: E-3, E-4; ruling 119, Q-2 | - |
| 4, 5, 6, 8, other rows of 7 | Not touched (2.5) | AC-1 to AC-5 |
| 10 | Not touched | Yes, but only through the dated note of ruling 124 (O-2) |

Items 2 to 10 are covered exactly once. The plan edits no line of the worker and neither of the two comments in `Fetcher` that
U-084 corrects.

## 4. Requirement, design and contract

### (a) A run whose window query failed succeeds

- **Contract: consistent.** CNTR-MODERNIZATION-004 says "A failed `doWork()` returns `Result.retry()`" and "Non-retryable
  failures return `Result.failure()`". It does not define a partly done run. Ruling 92 decides that this run is not a failed one.
  The rule "No silent swallowing across the port" speaks of failures that surface as `Failed`, and is itself marked "target; not
  met today". No change is needed.
- **Requirement: consistent in effect, not in one phrase.** AC-1 says "the first backup that completes without error after it became visible
  uploads it". The run ends with success and does not upload the SMS. The rule behind the phrase holds: the watermark stays, so
  the next run whose query works uploads it. The old behaviour lost it, so the plan brings the code closer to AC-1.
- **Is it visible?** Only as one warning in the system log. For a manual backup the screen shows "Done" and, as read in
  `MainViewModel` and `StatusPreference`, "There were no items to backup." An automatic run shows nothing. BUG-032 item 4
  covers *failed* automatic runs only, so this case is recorded nowhere. See the depth report, S-3.

### (b) A failed seeding

- DES-MODERNIZATION-014 does not describe the seed: under "Not designed here" it leaves "the handling of restore, Skip, first run
  and upgrade" to BUG-021. AC-18 of the requirement does: the first backup after the upgrade "uploads no SMS that is visible at
  its start with a date at or below the watermark".
- **The plan keeps that in the failed run:** no window rows, only rows above the watermark. No marker is written there, because the
  commit after an upload writes one only if it exists already or no watermark was stored.
- **What can be lost:** an SMS that is hidden during the failed run and becomes visible before the run that seeds. It is then recorded as
  backed up. This includes an SMS dated *above* the old watermark, if the failed run raised the watermark past it. AC-18 read by the
  letter ("An SMS that becomes visible after that first backup is uploaded as in AC-1") would require it. Ruling 132
  covers this reading, and the version before the fix lost it too.

### (c) Skip returns a failure and writes nothing

Consistent. AC-13 says what a Skip that is done means, and the README says the messages "are simply marked 'backed up'". Neither speaks of
a Skip that cannot read the phone. A half-done Skip would break AC-13; a failure keeps it. SMS is the first type, so the MMS and
call-log watermarks are unchanged too. The contract's "Non-retryable failures return `Result.failure()`" fits.

### Other criteria

AC-12 (watermark never backwards), AC-16 (restored rows; pinned by the added guard), AC-17 (no watermark: path untouched), AC-20 (MMS and
call-log queries), AC-21 and AC-22 (no query text changes) are kept.

### Hand-over: exact texts

**H-1, REQ-MODERNIZATION-020, by change record.** The phrases: AC-1 "the first backup that completes without error after it became
visible uploads it" (AC-4 repeats it); AC-14 "is uploaded by the first backup after it became visible"; AC-18 "the first backup
after the upgrade". Proposed note under "Completeness of the SMS backup":

> A backup whose look-back query got no answer from the phone takes no SMS, leaves the SMS watermark, backs up MMS and the call log
> and ends without an error (ruling 92). In AC-1, AC-4 and AC-14 "the first backup" is the first one whose SMS queries were
> answered. In AC-18 "the first backup after the upgrade" is the first one whose seeding query was answered (ruling 132). A Skip
> that cannot read the phone's SMS fails and changes nothing.

**H-2, DES-MODERNIZATION-014, D14.** No sentence contradicts the plan. "There is no look-back window…" and the Skip sentence under "What the
code does, verified" describe the code before BUG-021. But the outcomes "Gap confirmed" and "Gap not ruled out", step M1a and "After
the fix" all read the line `nothing to backup`. A failed query gives that line too. Proposed addition to the stop rule, with
U-084's correction:

> (iv) none of the backups of the run logs `SMS are left to the next backup`, `this backup does not look back` or `error querying DB`.

## 5. Is U-084's correction of D14 needed earlier?

No. That hand-over concerns the line "watermark advanced for SMS to", which this plan neither changes nor moves. H-2 can go with it.

## 6. Observations for the orchestrator

- **O-1.** Section 10 of the plan, "After the commit", lacks the third command of AC-12 for the committed state. Add:
  `git diff --name-only $START $END -- build.gradle app/build.gradle k9mail-vendored settings.gradle gradle sdlc/artifacts/design sdlc/artifacts/requirements   # nothing`.
  For the same reason H-1 and H-2 must not be committed or left in the working tree between this story's start and its commit: I7
  expects no change under designs and requirements.
- **O-2.** U-084's table of items and its IC-3 ("lists items 1 to 9 of the bug") do not name item 10. Its note of ruling 124 does.
  Correct the two places, so that BUG-031 is not closed without item 10.
- **O-3.** The story cites "decision appendix, Record 37" for ruling 132. A search of the appendix in the working tree finds no Record 37
  yet; the last one is Record 36. Add it before I0, because row D1 of the plan asks for the ruling on SC-1.
- **O-4.** The plan still calls SC-1 open (introduction, section 9, verdict). The story's note settles it; I0 step 1 can cite ruling 132.

## Overall Verdict

**Verdict:** PASS

**Rationale:** Every criterion has evidence that can fail, every departure from its words is covered by the story's note, and the bug's
items are divided without gap or overlap. Where the requirement is silent on a failed query, the plan follows rulings 92, 119 and 132.

**Iteration:** 1

## Not verified

- That the code compiles and the tests give the stated results. The failing sets were read, not run.
- The planner's figure of 150 lost entries. The reason was confirmed by reading the lock test.
- Rulings 89, 91, 92, 95 and 119 were read as single rows of the appendix; the appendix was not read as a whole.
- The state after the stories that are built before this one.

## Phase Completion Report
---
story_id: "U-082"
phase: "plan-gate/contract-verification"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-082/contract-verification.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
---
