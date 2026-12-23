---
artifact_type: review-code
story_id: "U-080"
verdict: "PASS"
agent: "Code Reviewer"
timestamp: "2026-12-23T00:01:12Z"
blockers: 0
warnings: 1
---

# Code Review: U-080

Commit `818ebb06` (start `aaefb4e8`). File and line references are at `818ebb06`. Reviewed from the committed objects. No Gradle, test or device command was run; run results are taken from the story's evidence files.

`SZ` = `app/src/test/java/com/zegoggles/smssync/service/SmsBackupRecordSizeTest.kt`
`OV` = `app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsOverlapAndGuardsTest.kt`

## Review Summary

| Aspect | Status |
|--------|--------|
| Contract compliance | No contract in scope. REQ-MODERNIZATION-020 AC-23's scale and bound are unchanged |
| Test coverage | The same bound at the same scale, with stricter assertions. Both injections fail it at backup 2 |
| Code quality | Small, clear change. No production, build or fixture change |

## Verdict: PASS

Verdict: PASS

No Critical, High or Medium finding. No acceptance criterion within code review's reach is unmet. One Low finding concerns the story record (L-1).

## Judgements

### 1. The test still proves what it proved

- **One object.** `SZ:34` creates `memory`. `SZ:45` passes it to every backup, and the harness builds the worker's `Preferences(appContext, memory)` (`LateVisibleSmsFixtures.kt:436`). `SZ:35` and `SZ:47` read from the same object. `getSmsBackupRecord()` parses the stored string on every call (`DataTypePreferences.java:89-91`), so the second `DataTypePreferences` instance holds no stale copy.
- **Production path.** The worker reaches `appendBatchAndUpdateWatermark` (`BackupWorker.kt:358`, `:442`), then `setMaxSyncedDateAfterAppend` (`DataTypePreferences.java:106-129`): read, add, `SmsBackupWindow.prune` (`:121`), one commit. `BackupQueryBuilder` gets the same object (`BackupWorker.kt:246`).
- **Wrong-store trap.** Reading another store gives 0 entries, which fails the exactly-50 assertion (`SZ:48`).
- **What the real file covered that this test no longer does.** The write of each commit to disk, including the XML serialisation. The record is one comma-separated string (`putString`, `DataTypePreferences.java:214`), not a string set, and is 1,549 characters here. The old test read back from the same process's preferences object, so it never proved a reload from XML or a read in a new process. The loss is stated in plan section 2 and story AC-9. The named real-file tests (`LateVisibleSmsBackupTest.ac20_pruning_...`, `LateVisibleSmsRegressionTest.ac1_lateVisibleSms_...`) pass no `sharedPreferences`, so they still write the real file. The loss is acceptable.
- **The fake, where it matters here.** `commit()` applies all changes under one lock (`OV:333`). `apply()` is a synchronous commit. `remove` and `putString(null)` remove the key; a later operation on the same key wins; `clear()` is applied first (`OV:332`), as on the platform. Listeners are never called; the only registration in the driven code (`DataTypePreferences.java:30`) serves a settings-screen callback that the worker does not set. See I-1 for the differences that the driven code does not reach.

### 2. The injections and a possible false pass

- Without the upload write's prune, the record holds 100 entries after backup 2 and `SZ:48` fails. `M-L13a-messages.txt` and `M-U80-messages.txt` both show `record entries after backup 2`, expected 50, was 100. The failing sets (4 and 2 cases) match the plan.
- The test cannot pass with that pruning removed. It also cannot pass with an empty record, a wrong store, or over-pruning, because the count must be exactly 50 after each backup.
- The arithmetic holds: groups are 7 h apart and each spans 49 s, so the first upload of a group puts every earlier entry at or below `watermark - W`.
- All three assertions inside the loop name the backup (`SZ:48`, `:51`, `:52`).

### 3. Visibility change

- `OV:302` goes from `private` to `internal`. The body is unchanged (diff: declaration and comment only).
- `git grep` over `app/src` shows one declaration of that name. No clash.
- The six tests of that file have no behaviour change. All six passed in `I2-cases.txt`.

### 4. Timing and shared state

- Case time 5.158 s in the full gate (`I4-time.txt`) and 14.296 s beside one other class (`I2-time.txt`), against 60 s. Before: 98.06 s (`I0-time.txt`).
- The in-memory store is local to the test, so the change reduces shared state. The dates are fixed. The only static state on the driven path is `SMS_RECORD_LOCK`, which is unchanged. The harness still sets the IMAP user in the real default file (`LateVisibleSmsFixtures.kt:411`), as before.

### 5. Scope

- `git diff --name-only aaefb4e8 818ebb06 -- . ':!sdlc'` lists `OV` and `SZ` only. The range is one commit, so no temporary class is in history.
- The `@Test` count is 845 at `818ebb06` and at `aaefb4e8`.
- Gate totals are the same before and after: 845 tests, 0 failures, 0 errors, 2 skipped.

## Acceptance Criteria

| AC | Result | Basis |
|----|--------|-------|
| 1 | Met | Diff; `OV:298-302`; `SZ:34-35`, `:45-47` |
| 2 | Met | `SZ:40-45`, `:55-56`; gate evidence |
| 3 | Met | `SZ:48-53`; injection messages |
| 4, 5 | Met | `mutation-log.md` and the case and message files |
| 6 | Met, see L-1 | `I1-measure.txt`: 94 % of the real side inside `commit()`; one-commit history |
| 7 | Met, see L-1 | `I4-time.txt`; `implementation-log.md` table |
| 8 | Met | Name-only diff |
| 9 | Met on the evidence | Counts verified by command; gate results from `I0-*` and `I4-*`. QA runs the gate independently |

## Findings

### Blockers

None. Critical: none. High: none. Medium: none.

### Warnings

- **L-1 (Low): the story's Implementation Notes do not yet hold the figures.** `sdlc/artifacts/build/sprints/sprint-024/U-080-record-size-test-runs-on-in-memory-preferences.md:120-128` has only the plan-gate notes. AC-6 and AC-7 say the measurement and the before and after times are recorded in Implementation Notes. They exist in `implementation-log.md` under "Block for the story's Implementation Notes", and plan section 9 item 2 gives the copy to the orchestrator. Copy the block before the story closes. — Classification: defer-justified — the story file is outside the story's Affected Code table and the copy is an already assigned orchestrator hand-over step.

### Observations

- **I-1 (Info): the fake differs from the platform in places the driven code does not reach.** `getStringSet` returns the live stored set (`OV:310`) and `putStringSet` keeps the caller's reference (`OV:326`). A value of the wrong type gives the default instead of `ClassCastException` (`OV:306`). An editor used for a second commit replays its earlier changes (`OV:333`). Production code at this commit uses no string set, and each record write takes a new editor. The comment at `OV:299-300` could name these limits if the double gets a third user. — Classification: defer-justified — no current caller is affected and the story requires the double's behaviour to stay as it is.
- **I-2 (Info): two assertions are partly redundant.** `SZ:51` cannot fail once `SZ:48` has passed, since `countAfter2` is then 50. The length check (`SZ:52`) still adds something: it measures the raw string, so it would catch unparsable or duplicate entries that start to accumulate after backup 2, which `getSmsBackupRecord()` filters out. `h.backup`'s result is not asserted (`SZ:45`), as before; the count and the 10,000 appends cover it. — Classification: defer-justified — story AC-3 asks for both comparisons.
- **I-3 (Info): a shared double now lives in another test's file.** `OV:302` is used by `SZ:34`. `LateVisibleSmsFixtures.kt`, or its own file, is the natural home. The plan keeps it in place because later stories' plans anchor on the fixtures file, and it does no harm. — Classification: defer-justified — the story's AC-1 and AC-8 require it to stay in that file.
- **I-4 (Info): the time figures.** Nothing in the test suite guards the 60-second limit; it is a one-time acceptance figure. The starting figure was 98 s, not the 281 to 328 s of U-070, so the saving is smaller than the story expected; the cause of that difference was not investigated. The two gate durations are not comparable (`assembleRelease` was up to date in one), as the log says. — Classification: defer-justified — no criterion depends on any of these.

## Patterns Verified

- [x] Follows existing code patterns (constructor injection through the existing harness parameter; test doubles beside the other U-070 doubles)
- [x] Error handling is appropriate (no error path added)
- [x] Tests cover new functionality (no new functionality; the changed test's power is shown by two injections)
- [x] No hardcoded values that should be configurable
- [x] No unnecessary complexity

## Integration Verified

- [x] Reachable from production entry points: `BackupWorker.doWork` through `LateSmsHarness.backup`
- [x] Registries and dispatch maps: not applicable, no new implementation
- [x] Signatures match at all call sites: no signature changed
- [x] No dead code introduced
- [x] Integration path documented in `implementation-log.md`

## Regression Check (test rewrite)

- [x] Capabilities Inventory present
- [x] Every RETAINED item present: `SZ:22-23`, `:31`, `:37-44`, `:45`, `:46-47`, `:48`, `:49-53`, `:55-56`
- [x] The one INTENTIONALLY REMOVED item (record written to the real file) cites AC-1 (b), with cover kept under AC-9
- [x] No capability missing from the inventory

## Contract Verification

Not applicable: no interface, API or event changes.

## Runtime Claims Verified

- [x] `## Runtime Claims` read: declared as none
- [x] Declared claims and escape hatches: none
- [x] Completeness: the one run-time criterion (AC-7, time) and the cause measurement (AC-6) have raw output in `evidence/`
- [x] No sibling plugin-source repository is involved
- [x] UNVERIFIED claims: None

## Phase Completion Report
---
story_id: "U-080"
phase: "code-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-024/U-080/review-code.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 1
errors: []
---
