---
artifact_type: gate-result
gate: expert-depth-check
gate_id: "expert-depth-check"
checkpoint: plan-gate
pipeline: story-build
story_id: "U-079"
artifact_under_review: sdlc/artifacts/build/sprints/sprint-025/U-079/plan.md
artifact_reviewed: sdlc/artifacts/build/sprints/sprint-025/U-079/plan.md
producing_agent: amp/agents/solution-architect
verdict: PASS
severity: warning
agent: "Solution Architect"
reviewer_agent: amp/agents/solution-architect
reviewer_mode: separate_instance
iteration: 2
timestamp: "2026-12-22T22:44:51Z"
produced_at: 2026-12-22T22:44:51Z
recommendations_count: 1
criterion_results:
  - criterion: "Pattern grounding"
    verdict: satisfied
    deficit_present: false
  - criterion: "Anti-pattern recognition"
    verdict: satisfied
    deficit_present: false
  - criterion: "Trade-off articulation"
    verdict: satisfied_with_recommendation
    deficit_present: false
  - criterion: "Citation depth"
    verdict: satisfied
    deficit_present: false
  - criterion: "NFR and quality-attribute coverage"
    verdict: satisfied
    deficit_present: false
  - criterion: "Tooling evidence"
    verdict: satisfied
    deficit_present: false
  - criterion: "Sequencing rigor"
    verdict: satisfied
    deficit_present: false
  - criterion: "Anti-AI-slop check"
    verdict: satisfied
    deficit_present: false
---

# Gate Report: expert-depth-check — U-079

## Re-check of Amendment A1 (evaluation 2, 2026-12-22)

## Verdict: PASS with recommendations (severity warning, observe-only), 1 recommendation

The three deficits are cleared. One "should" remains: one more way to lose a row belongs in R6. It is plan text only and
does not hold up the build. The frontmatter above gives this verdict; the first record (FAIL) is unchanged below.

**Checked:** the plan as it stands in the working tree (blob `9bd2ea98`), its changes since `d74b77a6`, the story's
orchestrator note, BUG-031 item 9, and `app/` at HEAD (unchanged since the first check). I extracted F1, F2 and F3 from the
plan: their blobs equal the plan's, and F2 has 17 tests. Nothing was run with Gradle.

| Item | Result | Reason |
|------|--------|--------|
| Should 1: section 1a | **Cleared** (criteria 1, 2, 4) | Three patterns and two anti-patterns, each tied to a named class or test here, each with a chapter or item. Marked as recalled |
| Should 2: R6 and "The shared key" | **Cleared, with one gap** (criterion 3) | See below |
| Should 3: date, oversized row, recovery, vendors | **Cleared** (criterion 8) | See below |
| Could 1: `p1`, a real BLOB | **Taken; what I meant** | See below |
| Could 4: the fixture's comment | **Taken; correct** | It names the numeric read and what the cursor therefore cannot show |
| Could 2 and 3: declined | **Reasons sound** | See below |

### R6 and the shared key

- The columns are right: the same key arises for binary bodies, for binary addresses, or for both.
- The per-run limit is a real case, and my first record missed it. With a limit of 1, the first row raises the watermark to
  the shared date; the next run finds the second row in the window and its key in the record.
- The rejected `getBlob` key is stated with the right reasons.
- **One case is missing: a run that ends between the two rows.** Each SMS is uploaded and recorded on its own
  (`BackupWorker.kt:338-354`, `:438`). If the first is confirmed and the second fails (network, or a stop by the system),
  the next run sees the state described above and skips the second. No limit and no late visibility is needed. R6 reads as a
  complete list ("That happens when ..."), so it should name this too. The acceptance does not change.

### Date column, oversized row, recovery, vendors

- **Date:** correct. The key, the repeated upload and the failing Skip are kept apart, and BUG-031 item 9 exists. S17
  confirms the sort order on desktop SQLite and says that it is not Android's. That is enough for an effect outside this
  story.
- **Oversized row:** correct. It fails at the move, does not become `[BLOB]`, and still ends the run.
- **Recovery:** the five states are right and marked as derived.
- **Vendor providers:** listed under "Not tested".

### `p1`, the real BLOB

- It reads a byte array through a real `SQLiteCursor`, checks the type, `isNull` and the exception, and then the key. This
  tests the fixture's three assumptions against a cursor the story did not write.
- P-1 says what it does not prove: a phone, a cursor that crosses a process, another API level, a vendor's provider. It also
  says that the test has not run yet.
- Row D14 separates "the database does not open" (the test is taken out by the planner) from "the platform behaves
  differently" (the story's stop condition). That is the right split.
- The failing sets are right by my reading: `p1` fails under M-B1, M-B2 and M-B4, and passes under M-B3, because its binary
  value is in the body. The reason check accepts only the database's own exception for it.

### The two declined tests

- **Per-run limit of 1:** sound. Both window loops use the tested reader, and the counting does not depend on the kind of
  row. The best evidence is not cited, though: `ac2c_alreadyBackedUpWindowRows_areNotCountedAgainstTheLimit` tests exactly
  that recorded rows do not use up the limit.
- **Both columns binary:** sound. The reader runs once per column and keeps nothing between calls.

### Proportion

Still proportionate. The added test sits in the same class, adds no Gradle run and no injection, and replaces an assumption
with an observation.

### Criteria after A1

| # | Criterion | First record | Now |
|---|-----------|--------------|-----|
| 1 | Pattern grounding | deficient | satisfied |
| 2 | Anti-pattern recognition | deficient | satisfied |
| 3 | Trade-off articulation | satisfied with recommendation | satisfied with recommendation |
| 4 | Citation depth | deficient | satisfied |
| 5 | Quality attributes | satisfied | satisfied |
| 6 | Tooling evidence | satisfied | satisfied |
| 7 | Sequencing rigor | satisfied | satisfied |
| 8 | Anti-AI-slop check | satisfied with recommendation | satisfied |

### Remaining recommendations

- **Should (criterion 3).** In R6, after "when the per-run limit leaves it for the next run,", add: "when the run ends
  between the two (a failed upload or a stop),". The story's orchestrator note can carry the same words.
- **Could.** In the A1 row on the per-run limit, cite `ac2c` beside `ac2a`, `ac2b` and `ac21`.

### Not verified in this re-check

- That `p1` opens its database in this project; the plan says the same (row D14).
- The planner's repeated scratch runs (S1 to S8, S15 to S18), apart from the three blobs and the test count.
- The book chapters, which the plan marks as recalled.

---

# First record (iteration 1, 2026-12-22T22:36:18Z, verdict FAIL)

## Verdict: FAIL on form (severity warning, observe-only)

**The engineering is sound. The fix, the tests, the injections and the pinned blobs need no change.** The gate fails
because the plan names no canonical pattern, no anti-pattern and no source, and does not say that none applies. The gate
definition makes each of those a deficiency (criteria 1, 2 and 4). One short section cures all three; its text is under
Criterion 1.

Criteria 3 and 8 carry one recommendation each, also text only: the trade-off behind the shared key, one statement about
the date column that is not true for Skip, and three facts the plan leaves out.

| # | Criterion | Verdict |
|---|-----------|---------|
| 1 | Pattern grounding | deficient (form) |
| 2 | Anti-pattern recognition | deficient (form) |
| 3 | Trade-off articulation | satisfied with recommendation |
| 4 | Citation depth | deficient (form) |
| 5 | Quality attributes | satisfied |
| 6 | Tooling evidence | satisfied |
| 7 | Sequencing rigor | satisfied |
| 8 | Anti-AI-slop check | satisfied with recommendation |

## How this review was done

- Plan, story and BUG-031 read in full. Code read with `git show HEAD:`; `app/` is unchanged since `e1123ecb`.
- SDK sources read for API 34 and 36.1: `BulkCursorToCursorAdaptor.onMove`, `DatabaseUtils` (exception codes),
  `SQLiteCursor.fillWindow`, `SQLiteBlobTooBigException`, `StaleDataException`, `CursorWindowAllocationException`. Read in
  one of the two: `CursorWindow.getString` and `AbstractWindowedCursor` (34), `CursorWindow.getLong` and
  `CursorToBulkCursorAdaptor.getWindow` (36.1).
- Nothing was run: no Gradle, test, device or network. Platform facts from memory are marked "recalled, not verified".

## Answers to the six questions

### 1. Is the guard right and complete? Yes

| Case | What happens | Absorbed by the new guard? | Converter the same? |
|------|--------------|----------------------------|---------------------|
| BLOB cell | `getString` throws `SQLiteException` (documented; read) | Yes, gives `[BLOB]` | Yes |
| INTEGER or FLOAT cell | Converted to text (documented; read) | Not needed | Yes, same call |
| NULL cell | `isNull` is true, so null; the converter gets null from `getString` | Not needed | Yes, null in both |
| Row too big for a window | Fails while the window is **filled**, in the provider's process. `DatabaseUtils` sends any such subclass as code 9, and the app throws a plain `SQLiteException` from `BulkCursorToCursorAdaptor.onMove`, that is from `moveToPosition` (read). That the native fill throws `SQLiteBlobTooBigException` is recalled, not verified | **No.** The move is outside the guard | **No.** `BackupCursors.next()` moves the cursor before the converter runs |
| Cell missing from the window | `IllegalStateException` from `getString` (recalled, not verified) | No | No |
| Closed cursor, no window memory | `StaleDataException`, `CursorWindowAllocationException`: both extend `RuntimeException`, not `SQLiteException` (read) | No | No |

**The feared case does not arise.** An oversized text body does not become `[BLOB]`, so oversized messages do not share a
key. The reason is where the exception is thrown, not its type: `SQLiteBlobTooBigException` is a subclass of
`SQLiteException` and would be caught if it came from `getString`.

**What remains.** An oversized row inside the window still ends every run, at `BackupItemsFetcher.java:90`: the same harm
from another cause. Before U-070 such a row already stopped the forward pass, so it is not this regression. The plan says
that a move is not absorbed (P-1, last bullet), but not what follows from it.

### 2. Collisions from the constant: acceptable, but R6 misstates them

- **When a row is lost.** Only when one of the two rows is already recorded and the other is looked up later. Two such rows
  in the same first run are both uploaded, because no key is looked up (`BackupItemsFetcher.java:51-57`). The same holds
  for two new rows above the watermark (`:126` looks up only while the record holds an entry above it). R6 ("one of them
  not uploaded") reads as if it always happened.
- **How likely.** A binary body in the SMS table is rare, and needs a vendor's provider, another app's insert or a damaged
  row (recalled, not verified). Two with the same address and millisecond, visible in different runs, is rarer still.
- **A digest or length from `getBlob` is not better.** The key stored after the upload is made from the converter's map,
  which holds only `[BLOB]` (`DataTypePreferences.java:117`). A richer key on the cursor side alone would never match it,
  so the row would be uploaded on every run. Doing it on both sides means editing the converter, which AC-13 forbids, and
  the entry already stored on a stuck phone would no longer match. The two mails would also look alike: same `[BLOB]` text
  and, for equal date, address and type, the same Message-ID (`HeaderGenerator.java:108-116` does not use the body).

The constant is the right choice. The plan gives none of this reasoning; it says only "Accepted by the story".

### 3. Where the guard sits, and recovery

- **Address and body: complete.** All five cursor paths go through the one reader. The merged cursor compares no values, it
  maps positions. Sorting is done by the provider. The rejected-row log line holds no value.
- **Date: one read bypasses the reader.** `getMostRecentTimestamp` calls `cursor.getLong(0)`
  (`BackupItemsFetcher.java:193`), and `getLong` on a BLOB also throws `SQLiteException` (documented; read). The query is
  `date DESC LIMIT 1`, and SQLite sorts a BLOB above every number (recalled, not verified), so one row with a binary date
  makes every **Skip** fail. This is older than U-070, affects Skip only, and is out of scope. But the plan says "The code
  reads it through the same reader … Nothing further is needed", which is not true here.

**Recovery of a stuck phone** (derived from the code). It recovers by itself in every state, but for different reasons. The
plan gives only the first:

| State | Next run |
|-------|----------|
| Row uploaded, entry stored, row in the window | The key matches the stored entry; not uploaded again |
| Upgrade, no marker (the seeding threw before the marker was written) | Seeding succeeds; the row counts as backed up |
| Rejected row, with or without a watermark | Recorded as examined; the rows after it are uploaded |
| Row above the watermark, record holds an entry above it | Not recorded, so uploaded once |
| Per-run limit set | A recorded row does not use up the limit (`:91-94`), so new SMS are not held back |

### 4. Test design: honest and well aimed

- The double throws at `getString`, not at the move. It answers `isNull` with false and `getType` with BLOB, as the
  platform does. It wraps the existing provider, so selection and sorting stay those of U-070.
- The end-to-end tests compare the converter's text with the reader's. That is the property that matters, and M-B7 proves
  they see a drift.
- **Its limit:** the exception is the fixture's own. The link to the platform rests on documentation and on Robolectric's
  bytecode, not on a test that reads a real BLOB.
- The double leaves `getLong` alone, so it cannot show the Skip case above. The fixture's comment does not say so.
- Edge cases:

| Edge case | Assessment |
|-----------|------------|
| Both address and body binary | Not tested. Each column is guarded separately, so little risk |
| Binary date | `ac6` at the key; Skip's `getLong` is not covered |
| Below and above the watermark | Covered (`ac1`, `ac3d`; `ac3c`) |
| Last row of a batch | Covered (`ac3c`, `ac3d`: the binary address is the last row) |
| Per-run limit of 1 | Not tested. It is where a wrong key would do most harm: the row would take the whole limit on every run |
| A restore of such a row | No BLOB is involved: the restored values hold the text `[BLOB]`. Worth one sentence, no test |

### 5. Proportion

Proportionate. Two executable lines are guarded by 16 tests because the failure is silent and total, and each test covers a
separate way in or a pinned key. The seven injections are the story's own list. The two gates are required, and the nine
targeted runs are short. Nothing is redundant enough to remove.

### 6. What the plan cannot prove

It says that no phone with such a row was observed (P-1), that no device step is possible (AC-16), that the native throw was
not read, that API levels below 34 were not read, and that the tests have not been run. Not stated: vendor SMS providers may
return a cursor that behaves differently, and nothing in this story tests one.

## Findings

### Criterion 1 — Pattern grounding

**Verdict:** deficient

**Evidence present:** Patterns are used but not named: a wrapping provider (3.1), a throwing cursor (3.1), and a key that
suppresses repeated uploads (section 1).

**Evidence missing:** Any pattern name with its catalog, or a statement that none applies. A search of the plan for pattern
names and authors finds nothing.

**Passage:** Whole plan; the natural place is between sections 1 and 2.

**Recommendation / Remediation (should):** Add this section. It also cures criteria 2 and 4. Keep the note on sources,
unless the planner checks the chapters.

> ## 1a. Patterns, Anti-Patterns and Sources
>
> Chapters are cited as commonly given; the books were not re-read for this plan.
>
> **Patterns**
> - **Idempotent Receiver** (Hohpe and Woolf, *Enterprise Integration Patterns*, ch. 10). The look-back record is a list of
>   keys already handled. It works only if the key made before the upload equals the key stored after it. That is why the
>   reader must return the converter's text, and not merely avoid the exception.
> - **Decorator** (Gamma et al., *Design Patterns*, ch. 4). `BinaryCellProvider` wraps `ProviderDouble` and adds only the
>   failing cells. Subclassing is not possible, because the class is final.
> - **Test Stub, variation Saboteur** (Meszaros, *xUnit Test Patterns*, ch. 23). `UnreadableCellCursor` injects the
>   exception at the cell.
>
> **Anti-patterns**
> - **Duplicated Code** (Fowler, *Refactoring*, ch. 3). This is the cause of the defect: a second reader of the same columns
>   was written without the first one's guard. The fix leaves a small duplicate, the literal `[BLOB]` in two classes. A
>   shared constant would remove it, but AC-13 allows no edit to the converter. The comment at the `catch`, M-B7 and SC-3
>   cover the gap.
> - **Ignored exception** (Bloch, *Effective Java*, Item 77). The `catch` is limited to one type around one cell and returns
>   a defined value. `ac7` and M-B5 show that nothing wider is absorbed.

### Criterion 2 — Anti-pattern recognition

**Verdict:** deficient

**Evidence present:** The risk of the two texts drifting apart is recognised (R1, SC-3), and the width of the `catch` is
tested (`ac7`, M-B5).

**Evidence missing:** The names of those anti-patterns, or a statement that the analysis was done and found none. The
subject visibly holds one: the duplicated reader that caused the defect.

**Passage:** Section 8, R1 and SC-3; section 2, E-2.

**Recommendation / Remediation (should):** The "Anti-patterns" part of the text under Criterion 1.

### Criterion 3 — Trade-off articulation

**Verdict:** satisfied_with_recommendation

**Evidence present:** P-2 decides `catch` against `getType()` with a real reason: the reader and the converter must decide
alike for every cursor.

**Evidence missing:** The second decision, a constant instead of something taken from the BLOB. R6 gives the cost, not the
alternative or why it was rejected, and it overstates when a row is lost.

**Passage:** Section 8, R6.

**Recommendation / Remediation (should):** Replace R6's text with:

> Two SMS with equal date and address and both bodies binary share one key. If one is already recorded when the other is
> first looked up (it became visible late), the second is not uploaded; when both are new in the same run, both normally
> are. Alternative rejected: a length or digest from `getBlob`. The entry stored after the upload is made from the
> converter's map, which holds only `[BLOB]`, so a richer key would never match it and the row would be uploaded on every
> run, unless the converter changed too (AC-13). A phone that is already stuck would then not recognise its stored entry.

### Criterion 4 — Citation depth

**Verdict:** deficient

**Evidence present:** Platform and code claims are anchored very well, to file and line, SDK level and blob.

**Evidence missing:** Canonical citations, or an explicit statement that none applies. The gate definition accepts either.

**Passage:** Whole plan; section 12 lists no such source.

**Recommendation / Remediation (should):** The text under Criterion 1 gives five citations, each with a chapter or item.

### Criterion 5 — NFR and quality-attribute coverage

**Verdict:** satisfied

**Evidence present:** Section 11 evaluates all eight characteristics with findings specific to this story.

**Evidence missing:** (none)

**Passage:** (N/A)

**Recommendation / Remediation:** (none)

### Criterion 6 — Tooling evidence

**Verdict:** satisfied

**Evidence present:** The JaCoCo baseline and its expected change (L6), scratch compiles against the real libraries (S15),
failing sets derived a second time by a model (S5), key vectors computed without the app's code (S16), and a list of what
was not tested.

**Evidence missing:** (none)

**Passage:** (N/A)

**Recommendation / Remediation:** (none)

### Criterion 7 — Sequencing rigor

**Verdict:** satisfied

**Evidence present:** I0 to I5 have entry checks, expected results and decision rows. The red run comes before the
production edit, pristine copies before the injections, and the last gate after every restore. Parallel Gradle runs are
excluded, and safe stopping points are listed (section 9).

**Evidence missing:** (none)

**Passage:** (N/A)

**Recommendation / Remediation:** (none)

### Criterion 8 — Anti-AI-slop check

**Verdict:** satisfied_with_recommendation

**Evidence present:** P-1 to P-3 are answered from sources, step by step. The plan sees that a `MatrixCursor` cannot
reproduce the defect, and that `getType` differs between cursor classes. None of the nine named anti-patterns is present.

**Evidence missing:** One untrue statement (the date column) and three missing facts: the consequence of an oversized row,
recovery in the other states, and vendor providers. Details are under questions 1, 3 and 6.

**Passage:** Section 1, "The date column" and P-1, last bullet; section 11, Compatibility; "Not tested" in section 10.

**Recommendation / Remediation (should):**
- **"The date column".** Replace "The code reads it through the same reader" with "The key reads it through the same
  reader", and "Nothing further is needed (AC-6)" with:
  > Nothing further is needed for the key (AC-6). Two older effects of a binary date stay, both out of scope: the row is
  > uploaded again by every backup (BUG-031, "Observations outside this bug"), and Skip fails, because
  > `BackupItemsFetcher.java:193` reads the newest date with `getLong`, which also throws for a BLOB. The second is not yet
  > in BUG-031 and is handed to the orchestrator for its second fix story.
- **P-1, last bullet.** Add:
  > So a row too big for a cursor window is not turned into `[BLOB]`, and such rows do not share a key: the error comes from
  > the move (`BulkCursorToCursorAdaptor.onMove`), in the fetch and in the converter's loop alike. It still ends the run, as
  > before this story.
- **Section 11, Compatibility.** Replace the last sentence with the five recovery states of question 3, or one sentence that
  names them.
- **Section 10, "Not tested".** Add: "the cursor of a vendor's SMS provider".

## Could (not counted; at the planner's discretion)

- **A real BLOB.** One test that reads a BLOB from an in-memory `SQLiteDatabase` through `entryOf(Cursor)` and expects
  `1700000000000:34fff912efb1ceac`. It would replace the assumption behind the fixture with an observation, on Robolectric's
  database. I did not check that it runs in this project.
- **Per-run limit of 1.** After a recorded binary row, one new SMS is uploaded by the next run.
- **Both columns binary** in one row, as a third case of `ac5b`.
- **The fixture's comment.** Add "a numeric read (`getLong`) of a binary cell" to what is not modelled.

The first three change the counts of 16 tests, F2's blob, F3's sets and table 4.8; the fourth changes F1's blob. The
planner should weigh that. None is needed for a PASS.

## What I could not verify

- The native code that fills a window and throws for a BLOB or an oversized row; it is not in the SDK sources.
- SQLite's ordering of a BLOB date, and which phones or apps store binary bodies.
- The book chapters proposed under Criterion 1: from memory, not re-read.
- The plan's scratch results (compiles, blobs, failing sets). I did not repeat them.

## Overall Verdict

**Verdict:** FAIL

**Rationale:** The fix is right and sits in the right place, its reach equals the converter's, and the tests check the
property that matters: the key before the upload equals the key after it. The gate still fails, because the plan names no
canonical pattern (criterion 1), no anti-pattern (criterion 2) and no canonical source (criterion 4), and does not say that
none applies. The most important of the three is criterion 2: the duplicated reader is the cause of the defect and should be
named. The rework is text only. It changes no production line, test, injection, blob or Gradle run.

**Iteration:** 1

**Rework routing (FAIL only):** Routes to amp/agents/solution-architect at step `planning` for iteration 2. Cap is 3 reworks
(4 total evaluations). On cap exhaustion, escalates via AskUserQuestion. The gate's severity is warning, so the orchestrator
decides whether the build waits for it.

## Phase Completion Report
---
artifact_id: "U-079"
phase: "plan-gate/expert-depth-check"
verdict: "FAIL"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-079/expert-depth-check.md"
---

---

## Phase Completion Report (current: re-check of Amendment A1)
---
artifact_id: "U-079"
phase: "plan-gate/expert-depth-check"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-079/expert-depth-check.md"
---
