---
artifact_type: gate-result
story_id: "U-080"
gate: plan-review
gate_id: "plan-review"
checkpoint: plan-gate
verdict: PASS
iteration: 1
agent: "Solution Architect (separate instance, plan-review)"
timestamp: "2026-12-22T22:44:15Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-024/U-080/plan.md"
base_commit: "c41e97fe903f890a6f38e6e05f44ac3a76b9de56"
blockers: 0
observations: 5
---

# Plan Review: U-080 — Record-Size Test on In-Memory Preferences

Verdict: PASS

The plan's texts apply exactly as stated, the changed test proves the same bound more strictly, and neither the test nor
the checks can pass on an empty record or a run that did not happen. No blockers. Five observations; none needs a new iteration.

Code was read with `git show HEAD:` only, at `d74b77a6`; HEAD moved to `c41e97fe` during the review, with no change under `app/`. No Gradle, build, device or network was used.

## Blockers

None.

## Findings by Review Item

**1. Edits and hashes.** Each old text occurs once in HEAD's files. All blobs match the plan: double `f8daee05`, test
`29fc6f0b`, temporary class `e437f4af`, `anchor_check.py` `df3acec3`, `case_time.py` `4299dfaf`, M-L13a `5b2aca90`, M-U80 `3aa75935`.
The five "before" blobs equal HEAD's. U-075's plan 4.9 lists five code files, none of them read-for-edit or edited here.

**2. The changed test.**
- *Right object.* The harness builds the worker's `Preferences(appContext, sharedPreferences)` from the passed object, and
  gives the same instance to `WorkerEngineFactory`. The worker creates no other `Preferences` on its `doWork` path (the
  creations at `BackupWorker.kt:599` and `:634` are in test factories this harness does not use). Watermark, marker,
  record, reference id and first-backup check therefore all live in the one in-memory object.
- *The trap fails loudly.* Read through the real file, the count would be 0 and "exactly 50" would fail at backup 1. A
  worker that failed or uploaded nothing would fail the same way.
- *Figures.* An entry is 13 date digits, a colon and 16 hex characters: 30. 50 x 30 + 49 = 1,549. The dates keep 13 digits to
  the 200th backup. Running the real record code gave `50/1549` after all 200 backups.
- *Kept.* 200 x 50, date order, `W_MS + HOUR` spacing, 10,000 appends and no duplicate ids. With no stored limit the
  per-run limit is -1 (none), as with the real file.
- *The double.* `commit()` applies all changes and returns true; every `edit()` is a fresh editor; `getString`, `getLong`,
  `contains` and `remove` behave as the record code needs. It never calls listeners; nothing in a backup relies on them.

**3. The measurement.** The clock argument holds. Robolectric's `shouldInstrument` (bytecode, 4.15.1) needs an instrumented
package, a listed class or `@Instrument`, and then refuses a class with `@RunWith`; the package strings in `AndroidConfigurer`
include nothing for `com.zegoggles.`. The run also fails if `nanoTime` stands still or disagrees with `Instant`. The wrapper returns
itself from every `put`, `remove` and `clear`, so no chained `commit()` escapes the timer. The confirmation rule is sensible:
the first half shows where the time goes, the second that removing it helps. "Not confirmed" deletes the class, then stops
and reports (D4), as the story asks. Absence of the class is proven in I1 step 5, before the test changes, and again in I4.

**4. The injections.** Both anchors are unique. M-U80's three-line text selects `:121`; the resulting change removes that line only.
Failing sets, derived from the test text of the three classes (1 + 26 + 6 = 33 cases):

| Injection | Failing set | Why nothing else |
|-----------|-------------|------------------|
| M-L13a | this test (backup 2, 100 entries), B22, W3, W6 | No other case has an entry at or below its watermark minus W and asserts on it. Equals U-070's recorded set |
| M-U80 | this test (backup 2, 100 entries), B22 | W3 calls `prune` directly; W6 uses the restore write's prune (`:198`) |

Leaving out the overlap class is right: under M-L13a its restore test asserts the oldest entry at `:161-162` and would fail,
and U-070's set predates it. M-L13 (b) is correctly stated as not detected here (run in scratch; U-070's log agrees). The log-first and restore protocol is complete.

**5. Steps and commands.** Six Gradle runs (I0, I1, I2, two in I3, I4). `rm -rf` of the results, `--rerun` and the no-XML result
together mean a skipped or failed test cannot yield a time. `case_time.py` rejects a slow, failed or missing case. Gates write
their own `exit=` line, may go to the background and are not polled. No external `diff`, `cmp`, `unzip` or `zipinfo`, and no
`ls`. Rulings 81, 96 and 100 are present.

**6. Final checks.** I4 step 3 covers the two files, the fixture's blob, the count, the temporary class and the production
blobs. Rows D1 to D9 cover each mismatch. HEAD has 827 `@Test`; the expected 845 is 827 + 18, and a different number is not a stop.

## Observations

- **O-1 (I0, I2, I4).** `case_time.py ... | tee` hides the script's exit code. The plan judges the `result=` line, which is
  sound; the developer should read that line and not `$?`.
- **O-2 (3.3, I1).** `memory_200_backups_ms` is likely to be too low: the measurement clears the provider's rows, so they never
  exceed 500, while the real test's grow to 10,000 and are filtered on every query. The plan only records the figure and judges 60 s on the real test.
- **O-3 (I4 step 5).** If the developer copies the hygiene command into the implementation log, the scan matches itself: a
  false stop. Describe the scan in words there.
- **O-4 (L4).** The line `BackupWorker.kt:438` will have moved once U-075 closes. Nothing in the steps depends on it.
- **O-5 (D4, D6).** After a stop, E1 (and after D6 the changed test) stays uncommitted. The orchestrator must resolve that
  before U-074 starts, because U-074 expects a clean `app/`.

## What I Ran (scratch folder outside the repository)

| Plan row | Result |
|----------|--------|
| 14.1 | Four embedded files extracted and hashed: all match |
| 14.2 | E1, M-L13a, M-U80 applied: one occurrence each, blobs match; `1 1` for M-L13a; one line removed for M-U80 |
| 14.5 | Real `SmsBackupWindow`, `DataTypePreferences`, `DataType` compiled, 200 x 50 writes: unchanged `50/1549` throughout; M-L13a and M-U80 each first differ at backup 2 with 100 entries; M-L13 (b) `50/1549` throughout. (A first M-L13 (b) run was discarded: my scratch copy still held M-U80's edit. Repeated with both source blobs checked) |
| 14.6, 14.7 | `anchor_check.py`: 0 mismatches, exit 0; after E1, 1 mismatch |
| 14.9 | M-L13a applied, restored by `cp`: START blob, clean porcelain (LF files; the CRLF case was not repeated) |
| 14.10 | Two modified files, three lines naming the double (`:188`, `:302`, `:34`), `temporary-grep-exit=1` |
| 14.12 | 281.3 s: `STOP`, exit 1; 12.5 s: `ok`, exit 0; failed case: exit 1; no file: exit 1 |
| 14.13 | Constructed failure at backup 2: `1`; at backup 20: `0` |
| 14.15 | Four lines from CRLF output with noise |
| 14.17 | One open entry plus header text: `2` and `1` |

Also: Robolectric's instrumentation rule read with `javap`; `@Test` count at HEAD (827).

## What I Could Not Check

- That the Kotlin compiles on the real test classpath. I read it and found no error, but did not repeat the plan's scratch compile (14.3).
- That file writes are the main cost, and that the changed test takes 60 s or less. The plan measures both and stops on either.
- The state of `app/` after U-075 closes; I0 step 2 checks it.

## Artifacts Consulted

U-080 story and plan; decision appendix Records 18, 26, 29; REQ-MODERNIZATION-020 AC-23; U-075 plan (4.9, 4.10, extracts) and the
head of its plan review; U-070 `mutation-log.md` (extracts) and `mutations/M-L13a-message.txt`. At HEAD: the five files of I0 step 2,
`LateVisibleSmsBackupTest.kt`, `SmsBackupWindowTest.kt`, `WorkerEngineFactory.kt`, and the relevant parts of
`BackupWorker.kt`, `Preferences.java`, `MessageConverter.java` and `DataType.java`; U-063's three evidence tools.
