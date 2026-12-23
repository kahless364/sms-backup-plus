---
artifact_type: gate-result
gate: expert-depth-check
gate_id: "expert-depth-check"
checkpoint: plan-gate
story_id: "U-082"
verdict: PASS
verdict_detail: "PASS with recommendations (3 should, 5 could)"
severity: warning
iteration: 1
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-23T02:55:36Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-082/plan.md (iteration 1, blob 3279bfdd1c40281641618f31f7106ce1f53820b8)"
base_commit: "9a455b6b"
blockers: 0
---

# Gate Report: expert-depth-check — U-082

## Verdict: PASS with recommendations

The plan finds the real cause (one answer for two different facts), makes the compiler force each caller to decide, and proves each decision
with a test that can fail. Three things should be added, all as text; no blob, tool or test of the plan changes:

- **S-1:** a provider that dies in the middle of a read looks like the end of the rows, not like an error. The plan does not mention it.
- **S-2:** what a failed seeding can lose is stated too narrowly, and the alternative that loses less is not discussed.
- **S-3:** after a failed window query a manual backup shows "Done" and "There were no items to backup."

**Read for this report:** the plan in full; the production files at `HEAD` and with the plan's edits applied in a scratch folder;
`ContentResolver`, `AbstractCursor`, `BulkCursorToCursorAdaptor`, `CursorToBulkCursorAdaptor`, `SQLiteCursor` and `DatabaseUtils` in
the SDK 36 sources (relevant parts). Nothing was run with Gradle.

## 1. The eight self-check criteria

| # | Criterion | Finding |
|---|-----------|---------|
| 1 | Pattern grounding | **Met.** Section 2a is present (ruling 104). Special Case, double-checked test under a lock, execute-around and Decorator/Saboteur are each tied to a place in this code |
| 2 | Anti-pattern recognition | **Met.** Error hiding is named as the defect itself, with the reason why it was right for the older callers |
| 3 | Trade-off articulation | **Met, one gap.** Section 2.4 gives seven alternatives with reasons. The choice after a failed seeding is not among them (S-2) |
| 4 | Citation depth | **Met.** Items of *Effective Java* are numbered; books are marked "recalled, not opened"; platform statements rest on named sources |
| 5 | Quality attributes (ISO/IEC 25010) | **Met.** All eight are judged. The reliability row says too much ("A provider failure is never stored as a fact", S-1), and the usability row leaves out the window query (S-3) |
| 6 | Tooling evidence | **Met.** Blobs, move counts, missed lines per class, exact failing sets. "Moves are measured, time is not" is the right limit |
| 7 | Sequencing rigor | **Met.** Red run, two parts with a run after each, regression, injections, gate. The hand-over point lies before the first injection. Section 2.5 tells U-084 what moved |
| 8 | Anti-slop check | **Met.** The conflict between AC-11 and AC-12 was found by simulating the lock test. That is more than a senior reviewer would expect |

## 2. Every way a read can fail

"Caught" means turned into the plan's `QueryFailedException`.

| Failure | At the query | Later, while rows are read |
|---------|--------------|-----------------------------|
| No cursor: unknown provider, or any `RemoteException` (`DeadObjectException` included; retried once by the platform) | Caught. Confirmed in `ContentResolver.query` | **Not an error at all:** the move answers false (S-1) |
| `SQLiteException` (disk error, corrupt or locked database, unknown column) | Caught. The platform counts the rows inside `query`, so most failures appear here | Newest date: caught. Seed rows: not caught; the run or Skip fails, nothing wrong is stored (C-1). Window and forward rows: the run fails |
| `NullPointerException` | Caught, as before | The run fails |
| `SecurityException` (permission revoked) | Let through: `missing_permission`, for a backup and for Skip. Right: the user must act, and "try again" would hide it | Same |
| `IllegalArgumentException` (a vendor's provider rejects a column or a selection) | Let through: the run fails, MMS and calls included, as today | Same |
| `OperationCanceledException` | Cannot arise from the app: it passes no cancellation signal. If a provider threw it, the run would fail | Same |
| `IllegalStateException` (a row or column is not in the cursor's window) | - | Let through; both cursors are closed (AC-6). Skip fails without its own warning; the plan says so |

**Judgement.** The rule is sound: what is caught is what the old code took for "empty"; everything else already stopped the run. No
failure that *throws* can store a wrong fact, because Skip writes last and the watermark is written only after an upload. The plan says this in
two sentences (2.1, "Other exceptions"), but not kind by kind (C-2).

## 3. Recommendations: should

### S-1. The silent short read

`BulkCursorToCursorAdaptor.onMove` catches the `RemoteException` of a dead provider, writes "Unable to get window because the remote
process is dead" and returns **false**. It does the same when it gets no window. `moveToPosition`, `moveToNext` and `moveToFirst` then answer false,
exactly as at the end of the rows. So a "failed read taken for no more SMS" remains possible in the new code:

| Loop | Effect of a short read |
|------|------------------------|
| `entriesOf` (seed) | An incomplete record is stored, at an upgrade or a Skip with the marker: the missing SMS are uploaded again |
| First and second pass over the window rows | A late SMS is not seen, newer SMS raise the watermark, and it can be lost: the loss of AC-3 by another door |
| `newestSmsDate` | "No SMS", so -1 is stored. Practically excluded: a database cursor arrives with its first page |

**Why this does not block:** the story defines a failure as null, `SQLiteException` or `NullPointerException`, and the plan meets that. The case
needs a result larger than one cursor window (six hours of SMS rarely are) and a provider that dies between two pages. Android normally ends
the app as well when a provider it holds dies; the comment in `ContentResolver.query` says so. It is older than this story.

**Change (text only).** Add to section 2.1, after "Other exceptions":

> **A short read.** If the provider dies while rows are being read, or no further page can be had, the platform's cursor does not throw: the move
> returns false, as at the end of the rows (`BulkCursorToCursorAdaptor.onMove`, SDK 36). The seed and window loops then take the
> rows read so far for all rows. This is outside the story's definition of a failed query and is not cured here. It needs more rows than
> one cursor window holds. It is handed to BUG-031 for story U-084, which changes the same loops: compare the number of rows read
> with `getCount()` and treat a difference as a failed query.

In section 12, reliability row, write "A failed query is never stored as a fact" instead of "A provider failure is never stored as a fact". For
the orchestrator: add this as item 11 of BUG-031 and assign it to U-084.

### S-2. What a failed seeding can lose

R3 says "an SMS that becomes visible before the next run counts as backed up". By the code this is wider than it sounds. The run without a
seed uploads the SMS above watermark D and raises the watermark to W1. An SMS dated **between D and W1** that was hidden then and appears before the next
run is recorded as backed up by that run's seed. Taking no SMS after a failed seeding, as after a failed window query, would have kept the watermark at D, and the
forward query would have found it. The plan treats two like failures differently and does not say why.

The ruled behaviour is defensible: a seeding that failed on every run would otherwise stop SMS backup altogether, and the version before U-070 lost
this SMS too. **Change (text only).** Add a row to 2.4:

> | Take no SMS after a failed seeding, as after a failed window query | It would lose less: an SMS dated between the old and the new watermark that is hidden now and appears before the next run would still be found. But AC-1 of the story asks for the SMS above the watermark, and a seeding that fails on every run would stop SMS backup altogether. Before U-070 such an SMS was lost too |

And replace the text of R3 by:

> After a failed seeding, every SMS that becomes visible before the run that seeds, and is dated at or below the watermark *of that run*, counts as backed up. That includes SMS dated above the old watermark

with "Very rare / one or a few SMS" and "SC-2; ruling 132".

### S-3. What the user sees

R1 says "with a warning only". For a manual backup the screen says more, and it is not true: `SUCCEEDED` is mapped to a finished backup with a
count of 0, which shows "Done" and "There were no items to backup." BUG-032 item 4 does not cover this, because it is about runs
that fail. **Change (text only).** Append to R1:

> A manual backup in which this happens shows "Done" and "There were no items to backup."; an automatic one shows nothing. The only trace is the
> warning in the system log. Handed to BUG-032, item 4: the owner's decision on notifications should also cover a run that succeeded but left the SMS out.

A result key for "SMS left out" would be the cure. It belongs to that decision and not to this story, whose scope excludes the worker.

## 4. Recommendations: could

**C-1. Treat a `SQLiteException` while seed rows are read like one from the query.** Today's plan answers the same disk error in two ways: from the
query, an upgrade run goes on and Skip gives its warning; from a later page, the whole run fails, MMS and calls included, and Skip passes the
provider's own text to the log and the failure reason. In `entriesOf`, add `throws QueryFailedException` and, before `finally`:

```java
        } catch (SQLiteException e) { // a later page of the rows can fail as the query can
            throw new QueryFailedException("seed query", e);
```

Both callers already stand inside a matching `catch`. It changes the blobs of the fixed file and of the injections, so it is worth doing only if the plan is
amended anyway; otherwise it goes to U-084 with S-1.

**C-2. One table in 2.1** with the kinds of section 2 above, so that `IllegalArgumentException` and `OperationCanceledException` have a stated
reason. One more fact speaks for R1's "very low": the window query reads the same columns as the forward query, so a vendor's
provider that rejects a column fails both, and SMS backup would stand still already today.

**C-3. Say why the cursors are closed by hand.** Suggested line for 2.3:

> `try`-with-resources would fit the newest-date and seed cursors (`Cursor` is `Closeable`); `finally` is kept as in the existing code. It does not fit
> the window and forward cursors, which stay open on success because the worker closes them.

The code level is Java 17, not 8, so this is a choice of style and not a limit.

**C-4. Name two side effects of counting instead of reading.** Both are harmless:

> `getCount()` costs nothing more: the platform has already counted the rows inside `query()`. A forward row that cannot be loaded now
> fails when the upload reaches it, after the rows before it are uploaded and recorded, and no longer in the fetch, before anything is uploaded.

**C-5. After a failed seeding, look whether an overlapping backup has seeded.** `lookBack = preferences.hasSmsBackupRecordMarker();` instead of
`lookBack = false;` would let the run use that record. It needs a failed query and an overlap at once; a note for U-084 is enough.

## 5. Other points an expert would raise

| Point | Finding |
|-------|---------|
| Checked exception | A good choice for a private method with five callers. The compiler finds the caller that forgot; a null would not. It is translated once, in Skip, without its cause, because the worker logs it |
| Partial progress | Right in 2.1. The fetch ends before the first upload; the watermark follows confirmed uploads only. One wording is loose: a run may already have written a *successful* seed when a later read throws. That is harmless, the seed is true |
| Next run | Safe to repeat: failed window, seed or Skip leaves the state as it was, apart from confirmed uploads |
| Per-run limit | After a failed window query SMS use none of the limit, so MMS and calls get all of it. No harm; the next run starts with SMS again |
| Cursor ownership | One `catch` for both cursors, and `selectRows` cannot forget one. If `window.close()` itself threw, the forward cursor would stay open; not worth code |
| Large backlogs | The rows, their order and the limit stay. The list of positions still grows with the backlog, as before |
| Vendor differences | Listed as unknown ("When a phone's SMS provider fails"). That is honest; nothing here can be measured on the emulator |

## 6. Is the verification proportionate and honest?

**Proportionate, at the upper end.** Of the 17 tests, ten are the story's, the others split two failure kinds or two cases, and two are real additions: the
restored row above the watermark, and the real database, which replaces a recalled statement by a proof. M-F12 is needed, because no other injection makes the first
of these fail. The nine re-runs are the part that could go; ruling 132 keeps them, and the reason holds, since the method they anchor in is rewritten. At about 50
seconds each they are cheap. I would not add any.

**Honest.** The plan says that nothing ran on Robolectric, that the simulation's database throws "by construction", that L6 and L7 are open until
I1, and that the nine failing sets under U-070's mutations are derived by hand. Row S8 says that their replay "tests the tool, not the
behaviour". I compared the two re-anchored ones with U-070's log: M-L1 still leaves the window empty after a normal seeding, and M-L15 still gives Skip an empty
seed, so the recorded sets should hold. Missing from "Not verified" is only the short read (S-1).

## Overall Verdict

**Verdict:** PASS (with recommendations: S-1 to S-3 should; C-1 to C-5 could)

**Rationale:** The design is right for the failures the story defines, and its tests would notice each defect coming back. The three "should" items
state limits that the plan leaves out or puts too narrowly. None changes what is built, and none has to hold up I0.

**Iteration:** 1

## Not verified

- That the code compiles, and any test result.
- That Android ends the app when the SMS provider dies: from a comment in the source and general knowledge, not observed. How many SMS fill
  one cursor window is an estimate.
- The two texts on the screen were read in the code, not seen.
- The book references, which the plan also marks as recalled.
- The failing sets were checked by reading; the blobs of all 21 injections were recomputed and are right.

## Phase Completion Report
---
story_id: "U-082"
phase: "plan-gate/expert-depth-check"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-082/expert-depth-check.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
---
