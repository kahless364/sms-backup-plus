---
artifact_type: plan-review
story_id: "U-082"
gate_id: "plan-review"
checkpoint: "plan-gate"
verdict: "PASS"
agent: "Solution Architect (separate reviewer instance)"
iteration: 1
reviewed_artifact: "sdlc/artifacts/build/sprints/sprint-025/U-082/plan.md"
base_commit: "9a455b6b"
blockers: 0
observations: 9
---

# Plan Review: U-082 (plan iteration 1)

## Verdict: PASS

A developer who follows the plan literally gets the intended result. I found no step that passes falsely, cannot run as written, or
damages the repository. No blockers. Nine observations; O-1 (one line for the start of session 2) is worth adding before the build.

Reviewed: `plan.md`, SHA-256 starting `7558a7e7231b422e`, 1611 lines. Code was read at `9a455b6b` through git only. Scratch work ran outside the
repository behind the ruling 116 guard, in a repository filled from `git archive HEAD` with `core.autocrlf=true` (both files CRLF).
"Run" means I executed it there; "read" and "derived" mean I did not. No Gradle task, project test or device was used.

## Blockers

None.

## 1. The two tools (SC-5)

Run: extraction with the plan's own command gives blobs `e057adc4…` and `0c01d8ec…`, `syntax-exit=0`. Both were read in full.

**What they can write.** All repository paths are fixed relative paths, resolved against the current directory; neither tool asks git for the root.
- `u082.py`: `Fetcher`, `Prefs` (`apply`, `inject`) and the two new test files (`files`). The edits come from the plan file, but the
  destination is looked up in the tool's constants, not taken from the plan.
- `u082_inject.sh`: the same two production files, `evidence/mutation-log.md`, `evidence/mutations/<id>.txt`, `$WORK/logs/`. It removes
  `app/build/test-results/testDebugUnitTest`.

| Case (run) | Result |
|------------|--------|
| Right order: `text start`, `files`, `apply 1`, `text part1`, `apply 2`, `text fixed` | blobs as predicted; `mismatches=0` three times; numstat `14 0`, `96 24`; CRLF kept |
| `apply 2` before `apply 1` | refused, `NOT WRITTEN`, exit 1, porcelain empty |
| `apply 1`, `apply 2`, `files` a second time | refused, nothing written |
| `Fetcher` with one extra line | refused; **neither** file written, although `Prefs` alone would have matched |
| Started in `app/` | `apply` and the script refuse; `files` ends with a traceback, nothing written |
| `inject` on the start state | refused for both files |
| Killed between the two writes of `apply 1` | `Fetcher` at part 1, `Prefs` at the start; `text` reports mismatches in both modes; see O-2 |
| All 21 injections, stand-in `gradlew` | each blob correct while applied; both files back at the fixed blobs; 21 entries, 21 restored |
| Script killed while "Gradle" ran | injection left in the tree, entry open; the next id is refused; `restore` gives the fixed blobs; a second `restore` is refused |
| Damaged pristine copy | `RESTORE FAILED`, exit 1; the recovery note's `git cat-file --filters` gives files that pass `sha256sum -c` |
| Failing set differs by one test | `STOP … does not match`, files restored |

**Can an injection stay applied without the log saying so?** Only if the log cannot be written and the script is also killed (O-3); the next call's
clean check then still refuses. **Can `restore` give another state than the fixed one?** It can write a damaged copy, but never reports
success: `restored` is printed and logged only after the sha256 and porcelain checks. After a restore the porcelain is not empty: it is the two
` M` lines, because the fix is uncommitted. That is right here.

## 2. The edits

Each old text occurs once; the resulting blobs are as in section 3 (run). The fixed file, part 1 and all 21 injected files compile with
`javac --release 17 -Werror -Xlint:unchecked` against API 36 (run).

**Every query, traced in the fixed code.**

| Caller | Goes through | On failure |
|--------|--------------|-----------|
| Upgrade seed | `queryOrFail` | no marker, `lookBack=false`, empty window, forward query runs. An upload then stores no marker, because the stored watermark is above 0 and no marker exists (`Prefs:125`) |
| Window | `queryOrFail` | returns an empty cursor before the forward query; `BulkFetcher` goes on with MMS and calls; SMS watermark and record untouched; the run succeeds |
| Skip, newest date and seed | `queryOrFail` | one WARN, `IllegalStateException` without cause, before `setSmsWatermarkAndSeed`; the worker's broad catch makes it a failure, before MMS and calls are skipped |
| Forward SMS, MMS, call log, `getMostRecentTimestamp` | `performQuery` | "nothing found", as the story rules. No row means no append, so no watermark moves |

I found no path on which a null or failed query, as the story defines failure, still advances the SMS watermark, the record or the marker.
**Confirmed at HEAD:** a failed newest-date query makes Skip store -1 and report success (run: `watermark=-1`); the fix covers it, for null and for an exception.

**Cursors.** Seed and newest date: `finally`. Window and forward: one `catch (RuntimeException)` up to the return of `selectRows`; after that the
caller owns them through `BackupCursors.close()`. The only double close possible is of the window cursor (closed in `selectRows`, then an
exception from the last move), which is harmless. No use after close: the plain forward cursor is returned only when no window row is
needed. The fetch does not suspend, so no cancellation arises inside it; a `CancellationException` would be a `RuntimeException` and take the same path.

## 3. SC-1

The lock test at HEAD (`:184-229`) calls `seedSmsBackupRecord` from a second thread while the first thread's first append writes the marker, and
expects all 600 entries. A check inside that method would drop entries by design, so the plan's reading is right. With the separate method the
test still exercises what it was written for: `seedSmsBackupRecord` is byte-equal and is still the production write, called by the new method.
Two overlapping first runs seed once: check and write are under one hold of the re-entrant lock. My simulation of AC-4 passes on the fixed code
and fails at the start and under M-F6.

## 4. Tests and failing sets

I wrote my own simulation from the story's criteria, not from the planner's: the real `Fetcher`, `Builder`, `Prefs`, `Window`, `BulkFetcher`,
`BackupCursors`, `LateVisibleSmsCursor`; Android's own `MatrixCursor`, `MergeCursor` and `AbstractCursor` (an old release, 4.1.2);
stand-ins for `ContentResolver`, `Log`, preferences, provider and the worker's loop. It has 16 scenarios, one for each planned test except
`realBinaryNewestDate_skip`.

| State | Failed of 16 | Plan (of 17) |
|-------|--------------|--------------|
| start | 14, each for the reason of 5.1 | 15 |
| part 1 | 4: the cursor tests | 4 |
| fixed | 0 | 0 |
| M-F1 to M-F12 | 2, 2, 2, 1, 2, 1, 1, 2, 2, 2, 5, 1; the scenarios are those the plan names | 2, 2, 2, 1, 2, 1, **2**, 2, 2, 2, **6**, 1 |

The differences (start, M-F7, M-F11) are the one test I did not model; reading gives the plan's figure. All 12 sets agree, and every test fails under at least one injection.

**The fixture is honest.** Null and exceptions leave the provider as they would reach `ContentResolver`; an `onMove` count matches what `AbstractCursor` does.
`MatrixCursor` alone does not throw for a binary cell; the class comment and the plan say so. **The real database:** Robolectric 4.15.1's
SQLite mode default is `NATIVE` (read in the jar), and `p1_realBlobInADatabase…` already uses such a database at HEAD, for `getString` only.
If `getLong` returned 0 instead of throwing, `assertThrows` fails first, the red run reports another reason, and row D6 stops the build and names L6. The Skip
fix would then **not** be right for such a cursor: Skip would store 0 and succeed. The plan does not pass over that; it stops.

**U-070's mutations.** The recorded sets hold 23, 33, 3, 2, 3, 25, 1, 3 and 1 of 49 cases, and the five classes still have 49 tests at HEAD. Four checked against log and edits:
- *M-L1*: the recorded text (`window = emptyCursor()` after the seeding) no longer exists; `lookBack = false` has the same effect, seeding included.
- *M-L15*: the recorded text is rewritten by E-3; the new one also gives Skip an empty seed.
- *M-L18b*: same text; the new `Prefs` method then always seeds, as the old code did.
- *M-L26*: same text, four more spaces; the second read is still after both queries.

The other five anchors stand once in the fixed file. Without a failed query the changed method takes the same decisions as before, so the sets should hold; only the build proves it.

## 5. The session split

The state after I4 can be checked by hash: `u82 text fixed` covers both production files and both new tests, the script checks sha256 and
the exact porcelain lines before each injection, and the two blobs are in the object store. A commit of documents in between does no harm. If the fix were
staged or committed by mistake, the script refuses (run, staged) and the resume check lists the commit (D13).

## 6. Hand-over to U-084

Nothing U-084 owns is changed: not the restore's raise, `Builder`'s own reading of the watermark, the per-run limit, the log line or the listed comments. "One
line moves" is right for the lines U-084 changes, but not the whole picture (O-4).

## 7. Standing rows

Present and right: verified download (D12), idle daemon (D3), lock-file rule with one repeat as its own run and entry (D11), with the count check of I7
allowing for it. Every Gradle command writes its own `exit=` line and `MSYS_NO_PATHCONV` is unset. No step calls `diff`, `cmp`, `unzip` or `zipinfo`. Coverage
is judged for production classes, with ruling 120's exception. The results folder is removed before each run and a missing result file is a mismatch, so no check reads an earlier run's results.

## 8. Self-test rows

Repeated: S1, S2, S3, S4, S8, S9, S10, S14 (the nine used in I6) as stated; S5 for Java, API 36; S6 by my own simulation; the count 881 of S12.
**Not repeated:** the Kotlin compile of F-1 and F-2 (no `kotlinc` here; both read, no error seen), API 37, S7, S11, S13, the rest of S12.

## Observations

| # | Where | Observation | Suggestion |
|---|-------|-------------|------------|
| O-1 | I5, resume check | Session 2 may have a new work folder. The plan says to rebuild the copies, but not `$WORK/logs` or `pristine.sha256`, which the script needs. Without `logs`, M-F1 writes an entry, applies nothing and stops with "the edit was refused" (run). False stop, and one entry too many for I7 step 1 | Add to I5: `mkdir -p $WORK/logs $WORK/pristine`, and write `pristine.sha256` from the two lines in the log |
| O-2 | T-1, `apply` | Two files are written one after the other. After a kill between them, `apply 1` refuses, but `apply 2` prints `ok`, because it looks at `Fetcher` only. `text` then still reports `Prefs`, and the code does not compile, so nothing passes | D9 applies: stop and report. No change needed |
| O-3 | T-2 | The write-ahead entry's own success is not checked. With a read-only log the injection still ran, was restored, and the script said `RESTORE FAILED` although the files were right (run) | `… >> "$LOG" \|\| stop "log not writable"` |
| O-4 | 2.5 | More than one place moves for U-084: the comment above the second read is re-indented, the filtering now stands in the static `selectRows`, which gets the record as a parameter, and U-084's line numbers shift | U-084 locates by text already; mention `selectRows` in the hand-over |
| O-5 | 2.1 | A provider process that dies **after** answering is outside the story's definition. Android's remote cursor then ends early without an exception (recalled, not read). It matters only for a result larger than one cursor window, which six hours of SMS practically never are | None here; could go to BUG-031's "outside" list |
| O-6 | T-2, `cases` | Only the red run checks the reason of a failure. In an injection run, a listed test failing for an unrelated reason counts as detected | Read the printed `FAIL` lines, which are kept in `mutations/<id>.txt` |
| O-7 | Tests | No test shows that the seed cursor is closed when a read fails. The `finally` is unchanged, so this is no regression | None |
| O-8 | I7 step 1 | "More only for a repeat by D11" leaves out an entry repeated after an interrupted call (D9) or after O-1. False stop only | Allow repeats the orchestrator has approved |
| O-9 | I5, resume check | The commit check leaves out `k9mail-vendored`, which I7 includes | Same path list in both places |

## What I did not check

1. Anything on Robolectric or with Gradle: the 17 tests as written, the 49 cases of U-070, coverage figures, run times.
2. That Robolectric's native cursor throws from `getLong` for a binary value (open until I1, row D6).
3. The state after U-071, U-072, U-076 to U-078, U-081 and U-083. U-072 and U-083 are only planned; I0 decides.
4. The approved requirement and design corpus in full; I relied on the story, U-084 and the code.
