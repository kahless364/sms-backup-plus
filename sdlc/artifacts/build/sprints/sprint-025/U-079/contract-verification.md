---
artifact_type: gate-result
gate: contract-verification
gate_id: "contract-verification"
checkpoint: plan-gate
story_id: "U-079"
verdict: PASS
iteration: 1
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-22T22:36:00Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-079/plan.md (iteration 1, blob eaf94e000c400936a316901364ad14c9f517af16)"
base_commit: "d74b77a6"
contracts_checked:
  - CNTR-MODERNIZATION-007 (the converter clauses; searched for record, body, headers)
  - CNTR-MODERNIZATION-004 (searched for failure handling)
  - CNTR-MODERNIZATION-001 to -008 (searched for BLOB, message identity, look-back)
requirements_checked:
  - REQ-MODERNIZATION-020 (read in full)
  - REQ-MODERNIZATION-015 (AC-13)
---

# Gate Report: contract-verification — U-079

Verdict: PASS

- **Blockers:** none, for the planner or the orchestrator.
- **No requirement, design or contract sentence that is true today becomes false.** Several REQ-MODERNIZATION-020
  sentences are false today on a phone with a binary row, and the fix makes them true.
- **`integration_contracts: []` is right.** No contract speaks about this record, unreadable rows or a message's identity.
- **The two readers cannot disagree** on address or body in the code read (section 2).
- **One text correction is recommended:** the plan's accepted collision (R6) names half of the case (O-1). No code, test or
  step depends on it.

`app/` is identical at `9f59dd16` (the plan's base) and `d74b77a6`. Code was read with `git show HEAD:`. "REQ-020" below is
`sdlc/artifacts/requirements/modernization/REQ-MODERNIZATION-020-backup-completeness-for-late-visible-messages.md`.

## 1. Sentence table

| Sentence | Today | After the fix |
|----------|-------|---------------|
| REQ-020:40-43, every visible SMS is uploaded exactly once | False once a binary row is recorded: every later backup fails | Made true, except for O-1 and a binary **date** (O-2) |
| REQ-020:154-162 (AC-1), a late-visible SMS is uploaded by the first backup that completes | False with a binary row in the window | Made true (`ac3d`), except for O-1 |
| REQ-020:48-53, only two duplicates are accepted; a duplicate is preferred to a loss | True for address and body | Stays true. It accepts **no loss**, so the collision rests on rulings, not on this text (O-1) |
| REQ-020:190-192, "the same message" is judged by the mechanism; the test means the same provider row | True | Stays true. The requirement does not define the key, so a `[BLOB]` key is allowed |
| REQ-020:196-200 (AC-7), no row appended twice | Not reached: the run fails | Made true for address and body (`ac1`, `ac3c`, `ac3d`); still false for a binary date (O-2) |
| REQ-020:234-238 (AC-13), Skip | False: Skip fails on a binary row within W | Made true (`ac3b`) |
| REQ-020:253-262 (AC-16), restored SMS are not uploaded | True | Stays true: a restored message holds the text `[BLOB]`, and its entry (`DataTypePreferences.java:192`) equals the key of the inserted row and of the original binary row |
| REQ-020:267-274 (AC-18), upgrade | False: the seeding fails | Made true (`ac3a`) |
| REQ-020:275-282 (AC-19), accepted when "the platform changed the row's date, address or text" | True | Stays true. It accepts a duplicate only and does not cover two different binary rows |
| REQ-020:95 (fact 13), the e-mail identity comes from date, address and type | True | Stays true; the converter is not changed |
| REQ-020:64-65, the requirement does not say what the bookkeeping is | True | Silent on what the record holds or reveals: **it has no privacy statement** |
| REQ-020, rows the converter rejects | Silent: no sentence | Silent. "Recorded as examined" is U-070's own criterion (its AC-21) |
| REQ-020:306-311 (AC-23), size bound | True | Stays true: at most one entry per row, same length |
| REQ-020:317-323 (AC-24), same uploads as before when nothing is late | False with a binary row (a regression) | Made true |
| REQ-020:400-405, `MailTransport` port unchanged; no reliance on server de-duplication | True | Stays true |
| CNTR-MODERNIZATION-007:273-304 (C-2), what `convertMessages` throws | True | Stays true. Silent on BLOBs and Message-ID |
| CNTR-MODERNIZATION-004:328, non-retryable failures return `Result.failure()` | True | Stays true; one cause disappears |
| DES-MODERNIZATION-014:1327, "no look-back window and no record" | Out of date since U-070 | Not affected by this story |
| `SmsBackupWindow.java` class comment, "The record holds no address and no text" | True | Stays true |

**Privacy.** The entry is still a date and 16 hex digits. For a binary cell the digest covers the fixed text instead of
content, so it reveals less. At most, someone who knows the other field can work out that the cell was binary.

## 2. The two readers

| Question | Converter (`MessageConverter.java:218-238`) | Key reader after E-2 |
|----------|----------------------------------------------|----------------------|
| Which columns | Every column of the row | Date, address and body |
| When `[BLOB]` | `getString` throws `SQLiteException` | The same exception from the same call |
| Null cell | Null, which `entryOf` counts as empty | Null, counted as empty |
| Column missing | Skipped, so the map gives null | Null |
| Other exceptions | Pass through | Pass through (`ac7`) |

- **Different cursors over one row.** The window, forward and seed cursors come from the same provider and decide by the
  type of the stored cell. `LateVisibleSmsCursor` and `MergeCursor` only pass `getString` and `isNull` on. No case was found
  in which one reader sees text and the other `[BLOB]`.
- **The map is not altered** between conversion and recording: `MessageConverter.java:235` is the only write to it.
- **A cell that changes between two runs** gives a new key and one more upload, as for any changed text (REQ-020 AC-19).
- **A binary address in the mail.** `X-smssync-address` is `[BLOB]`, and the correspondent is `[BLOB]` at the
  unknown-address domain. The Message-ID is an MD5 over date, `[BLOB]v2` and type (`HeaderGenerator.java:50`), so it is the
  same in every run. The body is not part of it.
- **Two such rows** with the same date and type share one Message-ID even when their bodies differ. This is not new, and
  the app does not rely on server de-duplication.
- **Key constants.** I recomputed all four in `ac5a` and `ac5b` independently; they match.

## 3. Interfaces other stories consume

| Story | Result |
|-------|--------|
| U-074 | Correct. `BackupWorker.kt` is not edited. The three counted lines agree with U-074's own anchors (`plan.md:1421-1423`). Its plan cites `SmsBackupWindow.java` only as a source it read, and it is built first |
| U-080 | No dependence. F1 and F2 use nothing from `SmsBackupRecordSizeTest.kt` or `LateVisibleSmsOverlapAndGuardsTest.kt`. `$REG` only runs both classes, and U-080 keeps the test count. `files=8 tests=72` is right (16 + 50 + 6) |
| Second BUG-031 story | Correct. No item 2 to 8 is touched, and the fixture name reserved for it (`SmsProviderFaults.kt`) is left free. SC-3 is a reasonable hand-over |
| New names in the test package | None of F1's class and function names exists at HEAD. The plans of U-074 and U-075 define none of the four searched (`UnreadableCellCursor`, `BinaryCellProvider`, `MmsWithAddressAndText`, `smsRow`) |

## 4. The plan's list of contracts and requirements

- "No contract applies", "no `type: standard` requirement" and "DES-MODERNIZATION-014 is the only design about the
  look-back" are confirmed by search.
- The planner read REQ-020 by search only. My full reading finds nothing that contradicts the plan. It adds AC-1, AC-16 and
  AC-24 to the criteria the fix restores or keeps.
- REQ-MODERNIZATION-015 AC-13 is cited correctly for the count. See O-3 for its skip limit.

## 5. Observations (none blocks)

**O-1. R6 names half of the collision (planner; text only).**
- The key also collides for two rows with the same date and **body** whose addresses are both binary, and for two rows with
  both cells binary. A row whose text is literally `[BLOB]` collides as well.
- "Becomes visible late" is not the only way to the loss. With a per-run limit, the second row can be left for the next run,
  where its date is at the watermark and its key is already recorded.
- In one unlimited forward run both rows are uploaded, unless the record holds an entry above the watermark.
- REQ-020 accepts no such loss in words. The basis is U-070's Scope Concern 6 (same millisecond, address and text), extended
  to binary bodies by BUG-031 and the story's "Accepted limitation".
- This does not block. The rows would look the same in the mailbox apart from id, type and thread headers, and today such a
  phone backs up nothing.
- Replacement for R6: "Two SMS with the same millisecond share one key when their address and body are equal after each
  binary value is replaced by `[BLOB]` (both bodies binary, both addresses binary, or both). If one is recorded before the
  other is examined (late-visible, or left over by the per-run limit), the other is not uploaded. Extends U-070's Scope
  Concern 6; REQ-MODERNIZATION-020 does not list it."
- The orchestrator may add the address case to the story's "Accepted limitation".

**O-2. Section 8 of the plan is slightly too wide (planner; text only).** "AC-7 … now also hold for a binary row" is true for
address and body. A row with a binary **date** is still uploaded by every backup. That is older than U-070 and out of the
story's scope. Suggested: "for a row with a binary address or body".

**O-3. Skip limit.** REQ-MODERNIZATION-015 AC-13 allows at most 2 skipped tests. The plan checks only "not above `S0`". The
developer should also confirm that `S0` is 2 or less.

## 6. Not verified

- That a phone's cursor throws `SQLiteException` for a BLOB. The planner read this in the SDK and Robolectric sources; I did
  not repeat it. If another type were thrown, both readers would fail alike.
- The behaviour of the tests, the predicted failing sets and the plan's other blobs: nothing was built or run.
- The uncommitted U-075 work under `app/` was not read, as instructed. The plan's I0 checks cover the start state.
- Contracts other than the lines cited were searched, not read in full.

## Phase Completion Report

---
story_id: "U-079"
phase: "plan-gate/contract-verification"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-079/contract-verification.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
---
