---
artifact_type: review-code
story_id: "U-079"
verdict: "PASS"
agent: "Code Reviewer"
timestamp: "2026-12-23T01:26:17Z"
blockers: 0
warnings: 2
---

# Code Review: U-079

Reviewed: commit `9d4e48bf` against start `50480439`. All file:line references are at `9d4e48bf`. Nothing was built or run. Read-only git commands and reads of the local SDK sources only.

Short names: `Window` = `app/src/main/java/com/zegoggles/smssync/preferences/SmsBackupWindow.java`; `Converter` = `.../mail/MessageConverter.java`; `Fetcher` = `.../service/BackupItemsFetcher.java`; `Prefs` = `.../preferences/DataTypePreferences.java`; `BW` = `.../service/BackupWorker.kt`; `Test` = `app/src/test/java/com/zegoggles/smssync/service/SmsBinaryColumnTest.kt`.

## Review Summary

| Aspect | Status |
|--------|--------|
| Contract compliance | No contract applies (`integration_contracts` is empty). No signature, preference key or stored format changed |
| Test coverage | Good. All criteria within code review's reach are covered. One gap (W-1) |
| Code quality | Good. One `catch` around one cell read, commented, no logging |

## Verdict: PASS

Verdict: PASS

No Critical, High or Medium finding. No acceptance criterion within code review's reach is unmet.

## Findings

### Blockers

None (no Critical, no High).

### Warnings

**W-1 (Low): the agreement of the new reader and the converter is never tested on a real binary cell.**
- Where: `Test:275-292` (`p1_…`), with `Converter:218-237` and `Window:108-123`.
- Why it matters: the fix works only if both readers yield the same text for the same cell. `p1` checks a real `SQLiteCursor` against the new reader only. The converter meets a binary cell only in the hand-made `UnreadableCellCursor`, which throws whatever the fixture author chose.
- Scenario: none in production today (see "The reader" below: both call the same `getString` on the same cursor). It is a gap in the proof, not a defect.
- Fix: in `p1`, also run `MessageConverter.convertMessages(row, DataType.SMS)` on the real cursor and assert that `SmsBackupWindow.entryOf(result.mapList[0])` equals `1700000000000:34fff912efb1ceac`. This needs a converter instance in the test, and a binary-address case would be worth the same line.
- Classification: defer-justified — a new test assertion is outside the four `fix-in-cycle` types, and the code paths were confirmed to agree by reading.

**W-2 (Low): under a per-run limit, rows that share one key above the watermark can stall SMS backup, which is worse than "the second is not uploaded".** Derived from the code, not run.
- Where: `Fetcher:94-97` (the LIMIT widens by the number of distinct record entries above the watermark) and `Fetcher:124-129` (every row matching an entry is dropped).
- Scenario: the per-run limit is 1. Rows A and B have the same millisecond, an empty address and different binary bodies, so both are rejected and both have one key. A later SMS C exists. Run 1 examines A and records it; the watermark does not move. From run 2 on, LIMIT is 1 + 1 = 2, the query returns A and B, both are dropped, and C is never returned. In general it needs at least limit + 1 rows of one key that stay above the watermark.
- Why it matters: it lasts while the limit stays set and no diagnostic names it.
- Why only Low: it needs two millisecond-identical rejected rows and a small limit (default: no limit). The mechanism is from U-070 and already applies to two identical text rows; this story only widens what counts as identical. Before the fix such a phone failed on every run, so nothing gets worse than the start state.
- Fix: in BUG-031's second story (U-082 or U-084), widen the forward LIMIT by the number of rows actually dropped (query again when all rows are dropped), not by the number of entries. Alternatively, add it to the story's "Accepted limitation".
- Classification: defer-justified — it is a property of U-070's selection code, outside this story's one-file scope (AC-13).

### Observations

**I-1 (Info): the text `[BLOB]` is a literal in two classes and only one side says so.** `Window:119` and `Converter:233`; the converter's comment at `Converter:231-232` does not mention the dependency. Drift would upload a binary row again on every run. M-B7 shows that `ac1` (both), `ac3c`, `ac3d` and `ac4` (both) catch it. Fix: a shared constant, or a cross-reference comment at the converter, in the second BUG-031 story (plan SC-3).
- Classification: defer-justified — AC-13 forbids an edit to the converter in this story, and tests guard the drift.

**I-2 (Info): the fix does not cover a binary value too large for a cursor window.** Such a row fails when the cursor is positioned or with an `IllegalStateException` at the read, neither of which is absorbed (`Window:115`), so the run still fails as it did before this story. This is the right behaviour: a silent `[BLOB]` key would be wrong there. BUG-031 line 121 already mentions the oversized row.
- Classification: defer-justified — older than this story and outside its criteria.

**I-3 (Info): behaviour for a binary date changes on two paths, as AC-6 intends.** At `Fetcher:126` (only while an entry is above the watermark) and at `Prefs:137` (a rejected row), the run used to fail; now the key is null, the row is not recorded and the run continues. For an uploaded row, `ConversionResult.add` ignores the unparsable date header, so the watermark does not move and the row is uploaded again each run, as before U-070. Skip is unchanged: it fails at `getLong` (`Fetcher:193`, BUG-031 item 9). The window and seed queries (`date <= ?`) do not select such a row (SQLite ordering).
- Classification: defer-justified — intended by AC-6; the remaining effects are recorded in BUG-031.

## Answers to the review questions

### 1. The reader

**Which exception.** `Window:115` catches `android.database.sqlite.SQLiteException`, the same type as `Converter:230`.

**Established from the local SDK sources (API 36.1):**
- `AbstractWindowedCursor.getString` is `checkPosition()` followed by `mWindow.getString(mPos, column)`; `isNull` is true only for `FIELD_TYPE_NULL`. So a BLOB cell, empty or not, passes `isNull` and reaches `getString`.
- `CursorWindow.getString` calls `nativeGetString`.
- **Cross-process (the real SMS provider).** The app's cursor is a wrapper around `BulkCursorToCursorAdaptor`, which extends `AbstractWindowedCursor`. The read is made in the app's process from the shared window, so no exception crosses the process boundary at `getString`: it is the same local `CursorWindow` exception. A provider that returns a `MatrixCursor` or another in-memory cursor gives the same result across processes, because `DatabaseUtils.cursorFillWindow` puts a `FIELD_TYPE_BLOB` value into the window with `putBlob`.
- `SQLiteBlobTooBigException` extends `SQLiteException`. `CursorWindowAllocationException` and `StaleDataException` extend `RuntimeException`; `CursorIndexOutOfBoundsException` extends `IndexOutOfBoundsException`.
- **In-process `MatrixCursor` only:** `getString` returns `value.toString()` of the byte array. It does not throw and it is no `ClassCastException` (that would come from `getBlob` on a non-array). Such a key would differ between reads, but the SMS provider is always out of process.

**Seen in the story's evidence:** Robolectric's native SQLite at API 29 throws `SQLiteException` with "Unable to convert BLOB to string" (`evidence/I1-red.txt`).

**Recalled, not verifiable locally (the native C++ is not in the SDK sources):** `nativeGetString` also raises `SQLiteException` for an unknown cell type (a corrupted window), and `IllegalStateException` for a row or column that is not in the window.

**Does it swallow too much?** No in any realistic case:
- A real database error arises in the provider's query or window fill. Those run at `resolver.query` and at cursor movement, outside this `try`. A windowed `getString` does not touch the database.
- A closed or out-of-range cursor raises `IllegalStateException`, `StaleDataException` or `CursorIndexOutOfBoundsException`; none is caught.
- A window allocation failure and `OutOfMemoryError` are not caught.
- An oversized row is not turned into `[BLOB]` (I-2).
- `getColumnIndex` is outside the `try`.
- M-B5 and `ac7` show that widening to `RuntimeException` is detected.

**Would `getType` be more exact?** No. On the phone's cursor the two are equivalent. Exactness here means "the same decision as the converter", and the converter decides by the exception. `AbstractCursor.getType` answers `FIELD_TYPE_STRING` unless overridden, and an in-process `MatrixCursor` says BLOB where its `getString` succeeds. A `getType` check in one reader and a `catch` in the other could disagree and upload a row on every run. Plan P-2's choice is right.

**Null and empty.** Unchanged: the expression inside the `try` is the old one. Null gives null (counted as empty at `Window:91-92`); an empty string stays empty; an empty BLOB is a BLOB and reads as `[BLOB]` in both readers.

### 2. Consistency with the rest of the pipeline

- `getMessageMap` (`Converter:218-237`) reads every column with `getString` and substitutes `[BLOB]` on `SQLiteException`; a null stays null. For the same cursor and cell, key reader and converter agree.
- The pre-U-070 text comes from that method: confirmed at `20035bfb^`, where the same `catch` and `value = "[BLOB]"` exist.
- The stored key is made from the converted map (`Prefs:117`), and a rejected row's key from the cursor (`Prefs:137`, from `BW` via `recordExaminedSms`). Both give the same entry. The merged cursor (`LateVisibleSmsCursor`) passes `getString`, `isNull` and `getType` on to the provider's cursor.
- **No failure one step later.** A binary body becomes a `TextBody("[BLOB]")`. A binary address is not empty (`MessageGenerator.messageFromMapSms`), goes through contact lookup (URL-encoded, `IllegalArgumentException` caught), and yields an unknown person whose address is built without parsing; with a contact group it is rejected and recorded. Other binary columns reach the converter as `[BLOB]` as they did before; a binary `type` parses as -1. `ac4` (both) and `ac1` pass the converter with the recording transport. A real IMAP server and a real contacts provider were not exercised; this path is the one in use since 2013.
- I found no other reader of an SMS row's address or body on the backup path.

### 3. The accepted limitation

Confirmed. Two rows with one millisecond and one remaining field get one key. Once one is recorded, the other is skipped in the window loop (`Fetcher:109-114`) on each run: it is not uploaded, not re-selected, and the watermark is already at or past it. This also covers a per-run limit or a failed or stopped run between the two. The record is a set, so nothing grows, and pruning removes the entry in the normal way. The one further consequence is W-2, for rows above the watermark.

### 4. The date column

See I-3. Skip's behaviour is unaltered.

### 5. Tests

- **The 17 prove the behaviour.** The ten tests through `doWork` assert the uploaded ids and texts, the success result and the absence of a later upload. The pinned keys guard existing records. Every test fails under at least one injection: the 13 red ones under M-B1, `ac7` under M-B5, `ac5a` under M-B6, both `ac4` under M-B7. The recorded results in `evidence/mutations/` match the log.
- **With the fix removed** (M-B1), only the four guards pass (`ac4` twice, `ac5a`, `ac7`), by design.
- **Fixture honesty.** For a marked cell `getString` throws `SQLiteException`, `isNull` is false and `getType` is BLOB, which matches the platform as far as established above. `getLong` and `getBlob` are not modelled; the former is stated in the class comment and nothing under test calls the latter. The `MergeCursor` delegates to the fixture's cursor, so late-row reads meet the exception at the cell.
- **`p1` is sound** as a check of the platform classes: a TEXT column keeps a BLOB as a BLOB, and the read goes through `SQLiteCursor` and `CursorWindow`. It does not prove: the cross-process adaptor (established by reading only), any API level but 29, a device's native library, a vendor's provider, a binary address on a real cursor, or the converter's result on the real cell (W-1).
- **Criteria without a test:** none for AC-1 to AC-7. AC-9 and AC-10 are process evidence (present). AC-15 rests on `evidence/I5-gate.txt`; I did not re-run it. AC-16 is recorded as not run.

### 6. Scope and quality

- Under `app/`: exactly one modified production file (+9/-1) and two added test files. No existing test edited. Nothing outside `app/` and the story's workspace is in the commit.
- The comment at `Window:116-118` is accurate. Naming follows the existing style.
- The `catch` logs nothing and keeps no message content; the diff adds no log line.

## Acceptance checks repeated on the commit

| Check | Result |
|-------|--------|
| AC-11: `git diff --name-status 50480439 9d4e48bf -- app/src/test` | two added files only |
| AC-12: the three `BackupWorker.kt` lines | 1, 1, 1 |
| AC-13: production files changed | `SmsBackupWindow.java` only; no build, design or requirement file |
| AC-14: `@Test` count | 864 at start, 881 at the commit; 17 in the new class |
| IC-1: calls of `SmsBackupWindow.entryOf(` | the seven listed (`Fetcher:91`, `:110`, `:126`, `:166`; `Prefs:117`, `:137`, `:192`) |

## Patterns Verified

- [x] Follows existing code patterns (the converter's guard)
- [x] Error handling is appropriate
- [x] Tests cover new functionality
- [x] No hardcoded values that should be configurable (the duplicated literal is I-1)
- [x] No unnecessary complexity

## Integration Verified

- [x] New code is reachable from production entry points (`BackupWorker.doWork`, `BulkFetcher`, `Fetcher`, `Window`; `recordExaminedSms` to `Window`)
- [x] Registries/dispatch maps: none involved
- [x] Function signatures match at all call sites (none changed)
- [x] No dead code introduced
- [x] Integration path documented in `implementation-log.md`

## Regression Check

- [x] Capabilities Inventory present in `implementation-log.md`
- [x] Every RETAINED item verified (`Window:114-115`)
- [x] No item intentionally removed
- [x] No capability missing from the inventory (no file deleted or replaced)

## Contract Verification

Not applicable: no interface, API or event changed.

## Runtime Claims Verified

- [x] `## Runtime Claims` inventory read: declared empty
- [x] No declared claim lacks a probe. The one platform assumption (P-1) has the probe `p1`, with its raw failing output in `I1-red.txt`; its limits are stated in the log and above
- [x] No runtime-behavior criterion needs an inventory entry: AC-1 to AC-7 are deterministic behaviour covered by tests
- [x] No probe wrote into `../amp`: the probes are Gradle unit tests with in-memory data
- [x] Escape-hatch claims: none

## Phase Completion Report
---
story_id: "U-079"
phase: "code-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-079/review-code.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 2
errors: []
---
