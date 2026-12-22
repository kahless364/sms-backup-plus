---
artifact_type: gate-result
gate: contract-verification
gate_id: "contract-verification"
checkpoint: plan-gate
story_id: "U-080"
verdict: PASS
iteration: 1
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-22T22:49:53Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-024/U-080/plan.md (iteration 1 with Amendment A1, blob f7d4aca1529cfc62ede9b97a3376c75251ba59f0; first record: blob 4734be56fb613d612bf1752e5f1f3ae045178ac2)"
base_commit: "9d2e8273"
contracts_checked:
  - CNTR-MODERNIZATION-001 to -008 (searched; none concerns this test, the record or the preferences file)
requirements_checked:
  - REQ-MODERNIZATION-020 (AC-20 to AC-25)
  - REQ-MODERNIZATION-015 (AC-13)
---

# Gate Report: contract-verification — U-080

## Re-check of Amendment A1 (2026-12-22)

Verdict: PASS

No blockers and no open observations. The first record below stands.

| Checked | Result |
|---------|--------|
| The changed test, extracted from the amended plan | Blob `29fc6f0b0e293f9aad90c71d98f6dd15f84b260c`, as before. The assertions and the AC-23 table below are therefore unchanged |
| The other three embedded files | Blobs unchanged: `e437f4af…`, `df3acec3…`, `4299dfaf…` |
| The plan's changes, read line by line | Text and evidence commands. No figure of the requirement, no contract and no production file is touched; `app/` at HEAD is unchanged since `e1123ecb` |
| The 60 s stop | Still the story's AC-7: the case's own `time`, nothing subtracted, report before anything else is tried. The change-record boundary is unchanged |
| The restore procedure (rows D4 to D7) | It only returns the two test files to the start commit and removes the temporary class after a stop. No story criterion is bypassed |
| O-1 | Answered: no change, out of scope |
| O-2 | Answered: ruling 100 is cited from Record 30, in sections 0 and 12 |

### Phase Completion Report (re-check)
---
story_id: "U-080"
phase: "plan-gate/contract-verification"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-024/U-080/contract-verification.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
---

## First record (iteration 1, plan blob `4734be56…`)

Verdict: PASS

- **Blockers:** none, for the planner or the orchestrator.
- **REQ-MODERNIZATION-020 AC-23 stays met word for word**, and the changed test asserts more than the sentence asks.
- **Nothing that today's test proves is lost.** Today's test never reads the file back.
- **`integration_contracts: []` is right,** and no change record is needed.

`app/` is identical at the plan's base (`e1123ecb`) and at `c41e97fe`. Code was read with `git show HEAD:`. "SZ" is
`SmsBackupRecordSizeTest.kt`, "FX" is `LateVisibleSmsFixtures.kt`; SZ line numbers are those of the new text in plan 3.2.

## 1. Does the changed test still satisfy the requirement?

| AC-23's evidence sentence (`REQ-MODERNIZATION-020:309-311`) | Changed test | Met |
|------|------|-----|
| "a unit test" | One `@Test`, same name | Yes |
| "runs 200 backups" | `for (run in 1..200)`, each through `h.backup`, which calls `BackupWorker.doWork` (FX:443-447) | Yes |
| "of 50 SMS each" | 50 rows added per run; 10,000 appends and no duplicate id asserted at the end | Yes |
| "in date order" | `groupStart + i * 1000`, with `groupStart` rising | Yes |
| "each group dated more than W after the one before" | Groups start W + 1 h apart and span 49 s, so the gap is W + 59 min 11 s | Yes |
| "the size after the 200th backup is no larger than after the 2nd" | Entry count and serialised length, checked for every backup from the 3rd to the 200th | Yes, stricter |

U-070's AC-20 (story `:107`) asks for the same bound on entry count and serialised length: met. Its other parts (the
boundary entries, the stated largest size, no count cap) belong to other tests and texts, which do not change.

**Is it still "a backup"?** Yes. The preferences are a constructor parameter of `Preferences` (`Preferences.java:70-74`), and the
harness already passes one to the worker (FX:436).

| Still runs | Replaced |
|------------|----------|
| `doWork`; the window and forward queries; conversion; the confirmed append; `setMaxSyncedDateAfterAppend` with its lock, prune and one `commit()` per SMS (`DataTypePreferences.java:106-130`); parsing and serialising the record | Only the platform's `SharedPreferences` below `edit()`, `commit()` and the getters: XML writing, rename, sync, delete, and change notifications |

- The worker, `BackupQueryBuilder`, `WorkerEngineFactory` and `MessageConverter` all receive the injected object, so no
  part of the backup state is split between two stores. `AuthPreferences` still uses the real store, as the story says.
- The app sets no default values in the preferences file (`git grep setDefaultValues` finds nothing in `app/src/main`), so an
  empty in-memory store gives the worker the same settings as the empty file does today.

**Is anything now unproven that was proven before?** No.
- Today the count comes from `h.dataTypePreferences` and the length from `getDefaultSharedPreferences(...).getString` (SZ at HEAD, `:35-36`).
  Both read the platform's cached object, not the file (recalled platform behaviour: one cached instance per file and process).
- The worker ignores the result of the commit (`BackupWorker.kt:438`), so a failed file write would not fail today's test either.
- What goes is incidental: 10,000 real writes that happen without an exception. No requirement or story text claims it.

**Do other tests still use the real file on the upload path?** Yes. The two that AC-9 names exist and call `h.backupRecording()`,
which passes no preferences object, so the worker uses the default file:
- `LateVisibleSmsBackupTest.ac20_pruning_entryWMinus1msBelowKeptAndSuppresses_entryExactlyWBelowRemoved` (`:420-428`);
- `LateVisibleSmsRegressionTest.ac1_lateVisibleSms_isUploadedOnceByTheNextBackup` (`:42-54`).

A third, `LateVisibleSmsBackupTest.ac10_...` (`:234-259`), checks that one commit carries watermark and record together, over the real file.

## 2. Contracts and designs

**Result: none is touched.** All eight contracts are `approved`. Searched in `sdlc/artifacts/design/contracts/` and
`sdlc/artifacts/design/modernization/`: `SmsBackupRecordSize`, `200 backups`, `record-size`, `InMemorySharedPreferences`, `sms_backup_record`,
`look-back`, `REQ-MODERNIZATION-020`, `DataTypePreferences`, `in-memory`.

| Hit | Why it is not affected |
|-----|------------------------|
| CNTR-MODERNIZATION-007 `:102-106`, `:383`, `:415` | `openFolder(type, prefs)` takes a `DataTypePreferences`; the test still passes one |
| CNTR-MODERNIZATION-003 `:162`, `:228` ("in memory") | Migration of secrets |
| DES-MODERNIZATION-014 `:114`, `:1662`, `:1665` (gate command, unit-test gate, test count) | The gate, its order and the count stay as they are |
| DES-MODERNIZATION-014 `:972` (4 forks, `forkEvery = 100`) | The plan does not change the fork settings |
| DES-MODERNIZATION-014 `:1327` ("no look-back window and no record") | Already out of date since U-070; not this story's |

CNTR-MODERNIZATION-006 (sync-state repository) is about UI state, not the watermark or the record.

## 3. "No wording changes, no change record"

**Correct.** AC-23 names figures and a comparison, not a storage. Its first sentence bounds "the local storage the fix adds";
the test measures that as the record's entries and serialised length, as it did before.

**The fallback is stated correctly as outside this story.** AC-7 and Record 29 say: over 60 s, stop, because the next option
changes the requirement's wording and needs a change record. The plan follows with row D6 (report before anything else is
tried) and rejects "fewer backups or messages" because it "needs a change record" (section 2).

REQ-MODERNIZATION-015 AC-13 (no failure, at most 2 skipped) is checked in I0 and I4.

## Observations (no action required)

- **O-1.** No test reads the record back from disk in a new process. That was so before this story and is not in its scope.
- **O-2.** The plan cites ruling 100 "from the orchestrator's message". It is now in the decision appendix, Record 30.

## Not verified

No test was run. That the changed test passes, and in 60 s or less, is for steps I2 and I4 to show.

## Phase Completion Report
---
story_id: "U-080"
phase: "plan-gate/contract-verification"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-024/U-080/contract-verification.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
---
