---
artifact_type: gate-result
gate: contract-verification
gate_id: "contract-verification"
checkpoint: plan-gate
story_id: "BUG-045"
verdict: PASS
severity: blocking
iteration: 1
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-24T19:25:00Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/BUG-045/plan.md (iteration 1, blob 750c593e5725a14d692adacf4079c0ee090e7bcd)"
base_commit: "8e7edc69"
contracts_checked:
  - CNTR-MODERNIZATION-004 (scheduler, version 6, approved)
  - CNTR-MODERNIZATION-005 (the broadcast, approved)
  - CNTR-MODERNIZATION-006 (state repository, approved)
  - CNTR-MODERNIZATION-007 and -008 (hits for "restore" only; nothing on a finished count)
designs_checked:
  - DES-MODERNIZATION-005 (scheduler; observation of runs)
  - DES-MODERNIZATION-006 (status row state)
  - DES-MODERNIZATION-007 (state repository)
  - DES-MODERNIZATION-012 (WorkInfo bridge; on-device smoke)
  - DES-MODERNIZATION-014 (searched only)
requirements_checked:
  - REQ-MODERNIZATION-007 (AC-5)
  - REQ-MODERNIZATION-013 (AC-14, AC-15)
  - REQ-MODERNIZATION-020 (searched only)
blockers: 0
recommendations: 3
---

# Gate Report: contract-verification — BUG-045

## Verdict: PASS

- **Blockers:** none. No approved sentence is contradicted, and the change makes no approved sentence untrue. **No change record is needed.**
- **The record lists no contract** (`integration_contracts: []`). No approved text says which counts the finished state carries, or what the screen shows from them.
- **Observations:** O-1 to O-5 (section 7). Three optional recommendations (section 8). None blocks.

**How this was checked.** CNTR-006 and `MainViewModel.kt` were read in full. In the other contracts, designs and requirements, the whole trees under `design/` and `requirements/` were searched for the brief's terms and related ones,
and the passages that bear on the change were read. The workers' success results and `StatusPreference`'s finished methods were read at `8e7edc69`. Nothing was built or run.

## 1. CNTR-MODERNIZATION-006 (state types and repository)

| # | Where | Sentence | Plan's place | Result |
|---|-------|----------|--------------|--------|
| 1 | `:128-131` | "it carries `BackupState` and `RestoreState` unchanged. The contract does not introduce new state semantics" | Section 3, E-2 and E-4: existing constructors, no type edit | Kept |
| 2 | `:160-166` | `BackupState`: "`int currentSyncedItems, itemsToSync`"; `RestoreState`: "`int currentRestoredCount, itemsToRestore, actualRestoredCount, duplicateCount`" | E-2, E-4; section 3 code block | **More conformant.** The fields now hold what their names say. The restore's order (current item, items to restore, restored count, 0) is that of the running branch |
| 3 | `:281-283` | "Altering the carried `State`/`BackupState`/`RestoreState` payload shape (owned by MU-000; forbidden here)." | Only values change | Kept |
| 4 | `:330-332` | "**Errors are state, not exceptions across the boundary.**" | Failed branches unchanged (section 2 table; AC-5). `Data.getInt` does not throw | Kept |
| 5 | `:176-183` | `WAITING_BACKUP`: "**Who has it.** Only a `MANUAL` backup that has to wait. `BackupWorker` publishes a progress state for the wait, and `MainViewModel` maps it to a `BackupState` with this value." | E-1 to E-4 do not touch `mapBackupProgressState` or the running branch | Kept; mapping not changed |
| 6 | `:183-185` | "After the wait it is replaced before the run's first transport call, or by the state of the run's end. A cancel during the wait gives `CANCELED_BACKUP`." | The end state of a success now carries counts; the cancelled branch is unchanged (section 9, SC-2) | Kept |
| 7 | `:186-188` | "**Automatic backups are not shown.** An automatic backup, or one that the `com.zegoggles.smssync.BACKUP` broadcast started, has no state here" | Section 2: only `MANUAL`, `SKIP` and `RESTORE` are observed; section 10 leaves the rest to the later story | Kept |
| 8 | `:307-312` | "`State` … MUST NOT mutate a carried `State` after emission." | New instances only | Kept |

- **Finished states and counts:** the contract only lists `FINISHED_BACKUP` and `FINISHED_RESTORE` in the enum (`:149`). It does not say who sets the counts, what they are, or what the screen shows.
- **A sentence saying that the finished state carries no counts:** there is none. Nothing in the text becomes untrue.

## 2. CNTR-MODERNIZATION-004 (version 6)

| # | Where | Sentence | Plan's place | Result |
|---|-------|----------|--------------|--------|
| 1 | Rule 4b, `:341` | "An `INCOMING` or `REGULAR` run that starts while auto backup is off MUST end at once with `Result.success()`, without reading messages or connecting." (and the same for a run whose turn comes) | L4; section 2, "What the owner sees after an automatic backup"; `getInt(…, 0)` | **Agrees.** Those successes carry no data (`BackupWorker.kt:134`, `:188`). Only `INCOMING` and `REGULAR` get them (`endsBecauseAutoBackupIsOff`), and neither is observed. The default 0 reaches no screen from them |
| 2 | Error Handling, Known gap, `:356` | "For a backup or restore started on the screen, `MainViewModel` maps `WorkInfo.State` to the status shown, without the failure reason; the end of any other run (`INCOMING`, `REGULAR`, `BROADCAST_INTENT`) is not observed." | E-2, E-4; section 2 | **Still true.** The status still follows `WorkInfo.State`; counts are read besides. No failure reason is read. See O-1 |
| 3 | Same bullet | "For a waiting `MANUAL` run the worker publishes a progress state, which `MainViewModel` maps to the screen's state `SmsSyncState.WAITING_BACKUP`" | Running branch unchanged | Kept |
| 4 | Error Handling, `:355` | "a `REPLACE` then deletes that record, so an observer of the unique name sees only the new work." | Section 1, "a second tap cannot show the last run's count"; R5 | Agrees with the plan's inference |

- **What the output data holds, and the result keys:** the contract states neither. It neither grants nor forbids an observer's reliance on `PROGRESS_KEY_BACKED_UP` and `PROGRESS_KEY_ITEMS_TO_SYNC` (O-1).
- **IC-1, confirmed from the edits:** E-1 to E-4 change `MainViewModel.kt` alone (`bug045.py` writes no other production file; I4 expects ` M` for that file and `??` for the test only). The keys are the companion constants of `BackupWorker` (`:615`, `:617`) and `RestoreWorker` (`:721-725`). No new key; no change to a worker's result.
- **Results read in the code:** the uploading run (`BackupWorker.kt:427-431`), nothing to do (`:314`), after a token refresh (`:532`) and Skip (`:268`) all carry both backup keys. The plan's L3 is right.

## 3. CNTR-MODERNIZATION-005 and the restore path

- CNTR-005, `:217-220`: "nothing observes the end of a run that a broadcast started, so a failure shows only in the log and in WorkManager's record". The plan adds no observer (section 2). **Still true.**
- CNTR-005 has nothing on a restore or a finished count.
- **Restore:** CNTR-004 lists `scheduleRestore`, the restore work name and Rule 6 (resumable, idempotent); CNTR-006 has `RestoreState` (section 1). Neither says anything about the restore's result data or its finished count. No sentence on the restore path is touched.
- **Read in the code:** `RestoreWorker.kt:336-341` returns current item, items to restore and restored count; `:165` returns the state only. L5 is right (O-5).

## 4. Designs and requirements

The searches for "no items", "Successfully backed up", "Successfully restored", "Maximum of", "mapWorkInfoTo" and the string names gave **no hit**. "outputData" and "output data" gave none. "FINISHED_BACKUP" hits two places (rows 2 and 3).

| # | Where | Sentence | Result |
|---|-------|----------|--------|
| 1 | REQ-007 AC-5, `:51` | "Backup/restore status updates reach the UI with no regression in observed behavior (verified by tests around the repository and a UI smoke check)." | **The plan serves it:** section 1, "Since when", shows that the zeros came in during the migration |
| 2 | REQ-013 AC-15, `:212-214` | "A scheduled (REGULAR) backup … completes successfully, confirmed by the `BackupState(FINISHED_BACKUP, ...)` state emission visible in the app log or logcat." | Untouched: E-2 changes the counts of an emission, not when one happens (O-2) |
| 3 | DES-012, `:794` | "013 AC-13/AC-14/AC-15 … logcat `WorkManagerScheduler` + worker UUID within 5s; `BackupState(FINISHED_BACKUP)`" | As row 2 |
| 4 | DES-005, `:428-429` | "Runs started on the screen are observed by `MainViewModel` through WorkManager's `WorkInfo`." | Kept |
| 5 | DES-007, `:349` | "Sticky `StateFlow` preserves the status-row-on-subscribe behavior" | Kept: a row bound again now receives the true count |

**No approved text states what the screen shows after a finished backup or restore.** The record's AC-1 to AC-3 and AC-7 are the specification, and `StatusPreference` (unchanged) holds the existing rule for the text.
No artifact with `type: standard` was found.

## 5. The plan's section 11

**True.** Each of its statements was checked: the state types and fields stay (CNTR-006); no scheduling, work name or worker result changes (CNTR-004 v6); no prescribed finished text; no `type: standard` requirement.
It is short rather than complete: it does not name REQ-007 AC-5 (which the change serves), CNTR-005 (not touched) or the unchanged `WAITING_BACKUP` mapping (shown by section 3's edit list). "No new boundary" holds: the same two
components already share these keys through `progress`. No omission hides a conflict.

## 6. U-085 and U-073

- **U-085:** no line of `MainViewModel.kt` is cited, and no criterion relies on the finished state's zeros (searched). Its note at `:366` concerns `BackupWorker.kt`, which this plan does not change. **The plan's hand-over (section 10) is enough.**
- **U-073:** no line of `MainViewModel.kt` is cited, and no expectation of "no items" or zero counts was found. AC-9 and AC-10 name `MainViewModelTest` and `MainActivityFlowCollectionStopTest`; neither depends on the change. SC-5a already requires this fix to be done. **No hand-over line is required** (R-2 is optional).

## 7. Observations

- **O-1 No contract covers the workers' data map.** The progress keys were already read across this boundary; the result keys are now read too. This is not a conflict. The new tests (the two counts differ in one; the restore's current item and restored count differ) are what guards it.
- **O-2 Already untrue before this change, and not touched by it:** REQ-013 AC-15 and DES-012 `:794` expect a `FINISHED_BACKUP` emission for a scheduled regular backup. No regular run is observed, and CNTR-004's Known gap says so.
- **O-3 Already untrue before this change:** CNTR-006 `:46` names the workers as the producer into the repository. In the code at `8e7edc69` the only caller of `emitState` outside the repository itself is `MainViewModel`.
- **O-4** The record's "Since when" and the comments' deleted classes are handled by the plan (section 1; E-1, E-3); no artifact depends on them.
- **O-5** `RestoreWorker.kt:422-427` (`executeRestoreWithValues`, the fault-injection test path) is a second success with the same four keys. L5 does not name it; nothing depends on it.

## 8. Recommendations (optional; no plan iteration needed)

- **R-1** At the next change record that touches CNTR-004, one sentence on the result: which keys a success carries, and that a success may carry none.
- **R-2** One line to U-073: the plan's reading that a finished one-time run keeps its output data and not its progress was made at WorkManager 2.9.1; increment W moves the version, and `FinishedRunScreenTest` checks it.
- **R-3** Add O-2 and O-3 to the list for the later screen story (PO-P), or to a next documentation pass.
