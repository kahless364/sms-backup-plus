---
artifact_type: review-code
story_id: "U-085"
verdict: "PASS"
agent: "Code Reviewer"
timestamp: "2026-12-25T06:20:00Z"
blockers: 0
warnings: 4
---

# Code Review: U-085

## Verdict: PASS

No blocker. The change does what AC-1 to AC-14 and the reworded sentences of REQ-MODERNIZATION-020 ask, and no more than rulings 197 to 203 accept. I found no order of events, beyond the accepted ones, in which it loses an SMS or uploads one twice. The four warnings are for the log and for later work; none asks for a change before the commit.

**Basis.** Working tree on `f03483b2`. I read the production files, the tests, the callers and the evidence, and traced the behaviour by hand. I ran no build and no test. I computed myself:

- the 14 blobs, all equal to the log's;
- the frozen selection rule's hash, the same at HEAD and now (`7716edd8…`);
- the `@Test` count, 1073 at HEAD and 1106 now.

"Fetcher" is `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java`, "Prefs" is `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java`.

| Aspect | Status |
|--------|--------|
| Requirement and design | Conforms. AC-16, AC-17, AC-21, AC-23 and AC-24 of the requirement checked against the code. The look-back's log lines keep their beginnings (DES-MODERNIZATION-014, D14) |
| Contracts | None listed. No caller-visible signature changed |
| Tests | 17 red for the stated reasons (`evidence/I1-red.txt`), 16 guards, each seen failing under an injection |
| Code quality | Good. No dead code; the one new public method, `markFirstRunDone`, has one caller |

## Findings

### Blockers

None.

### Warnings

**W-1. An unreadable newest-date row still ends Skip without its warning and with the exception's text.**
- *Where:* Fetcher `:330-343` (`newestSmsDate`), and the Javadoc at `:308`.
- *What:* `entriesOf` (`:358`) now turns `SQLiteException` and `IllegalStateException` into a failed read. `newestSmsDate` still catches `SQLiteException` only. An `IllegalStateException` from `moveToFirst` or `getLong` leaves `skipSms` as it is, and `BackupWorker.kt:160-163` puts it and its message in the log and the failure reason. So `:308`, "the message carries no provider text", is not true for this row, nor for the other exception classes of a seed row (plan, risk R2).
- *Harm:* small. Nothing is written, Skip fails visibly, and this query returns only a date.
- *Evidence:* read and traced. Whether a phone ever raises it there is not confirmed. AC-4 speaks of the seed's rows only, so no criterion is missed. The plan and the log do not name this case.
- *Do:* add it to the bug record of the close: the same two classes at `:338`, one test, and the Javadoc.
- Classification: defer-justified — it changes behaviour and needs a test, and it lies outside AC-4.

**W-2. A first run with a limit whose rows end early can now report success without a line in the log.**
- *Where:* Fetcher `:88-91`.
- *What:* at HEAD the provider's cursor went out with the count it had announced, so a store that died showed itself as a failed upload. Now the loop keeps only the rows it could read. If those fit the page still in memory, the run uploads them and ends in success. With no row read at all, the run counts as "nothing to back up" and `markFirstRunDone` writes -1.
- *Harm:* no loss. The rest waits above the watermark, and the cure frees recorded rows; -1 is not a watermark, it only ends the offer of Skip on the screen. What is lost is the sign. The forward loop at `:281` has done the same since U-084 while the record holds an entry above the watermark.
- *Evidence:* traced, with the SDK 36 sources of `BulkCursorToCursorAdaptor`, `AbstractCursor` and `MergeCursor`. Not shown by a test. It needs a limit, which the owner does not use.
- *Do:* hand it to BUG-032, item 4 (failed look-backs are not shown): one warning line for a forward or first-run read that ends early.
- Classification: defer-justified — a new log line is outside this story, and IC-3 accepts the missing check.

**W-3. Three things are missing from the log's list "Only read".**
- *Where:* `implementation-log.md`, "What the Evidence Is Worth".
- *What to add:*
  1. That the seed cursor is closed on the new ways out (ended early, unreadable row), and the newest-date cursor when it ends early. The `finally` blocks do it (Fetcher `:360`, `:340`), but no test asks. `isClosed` is asserted for window, forward and first-run cursors, and for a newest-date cursor with a binary date.
  2. What a first run does when its rows end early (`:88`). The table of IC-3 explains it; no test covers it.
  3. That an unreadable newest-date row is not covered (W-1).
- *Evidence:* search for `isClosed` over `app/src/test`; reading of the 33 tests.
- *Do:* three lines in the log, or in the story's review findings.
- Classification: defer-justified — a record of evidence, not one of the four allowed cycle fixes.

**W-4. The comment lines that are now incomplete.**
- *Prefs `:182-183`:* "and one that a restore was inserting when it was cut off". Missing: or is inserting at this moment (ruling 202). "One" also means one for each restore that was cut off.
- *Prefs `:185`:* "the restored one may be uploaded once more". Same gap; it holds for each such SMS.
- *Fetcher `:59-61`:* "A restore on a new phone that was cut off … can therefore cause one duplicate". Missing: a restore at work while the first backup chooses (ruling 176). **The log names the Prefs place only.**
- *Fetcher `:394-395`:* the message names "the query and the class of the exception". It can also say "no cursor" or, new, "ended early".
- *Do:* correct all four places with the next change to these files. No other changed comment is untrue.
- Classification: defer-justified — the lines are incomplete rather than dangling references, and the reviewed blobs are to stand.

### Notes

**N-1. Two tests do not check that their own set-up happened.** `firstRunMarker_overlappingRestore` (`SmsFirstRunTest.kt:253`) drops the answer of `startAndWatch()`: if the restore hung elsewhere for 30 s, the test would pass without an overlap. `cutOffRestore_…` (`:191`) does not check that the first upload stopped; without a stop its sums are the same. The recorded runs show the first one working (red at I1, M-H11). Asserting `WAITS`, and one upload before the stop, would close both. — Classification: defer-justified — test edits need a run.

**N-2. Why nothing makes the "once more at most" halves fail** (`SmsFirstRunTest.kt:193`, `:219`). An upload whose entry is not stored doubles the phone's own SMS too, so the assertion one line earlier fails first. Swapping the two assertions would make the halves provable. The same entry write is guarded by the stories before, so "rests on a guard" is right. — Classification: defer-justified — test edits need a run.

**N-3. AC-5's second read has a harmless gap** (Fetcher `:142-143`). A Reset between the marker check and the date check, after a Skip with a later date, switches the look-back on, and up to six hours of old SMS go up again. A Reset asks for a full upload anyway. — Classification: defer-justified — no loss, and it needs three operations within one failing query.

**N-4. Two older cursor leaks beside the change are already recorded.** Those of the retry after a token refresh (`BackupWorker.kt:523`: BUG-035, item 2), and those already fetched when a later type's fetch throws (`BulkFetcher.java`: named in BUG-031). The first run's new cursor can be among the second kind. **BUG-031 closes with this story, so check that this item has a home.** — Classification: defer-justified — older than this story, in files it does not change.

**N-5. `sdlc/.skill-context.json` is untracked and not part of the story.** Leave it out of the commit. — Classification: defer-justified — a matter for the commit, not the code.

## 1. Correctness

### (a) Reads that end early

| Case | Result |
|---|---|
| Provider dies between two pages | Its count stays and the move answers false (SDK source): reported at all five places |
| Provider filters after it has announced a count | Taken for a short read. It then repeats in every run: SMS stand still with a warning each time (plan, R1; accepted) |
| Row without a key | Counted as read: rows are counted, not entries |
| Empty phone, count 0 | `0 < 0` is false: complete. Skip stores -1 as before |
| Count of -1 | `0 < -1` is false: complete and empty, as before. Android's cross-process cursor does not give it |
| No look-back (`emptyCursor()`) | Count 0, never reported |
| A row deleted between two pages | Passes the check: BUG-047, known |
| `SQLiteException` from a cell, not from a move | `SmsBackupWindow.entryOf` reads it as `[BLOB]` (U-079). It never reaches the new `catch`; the row counts as read |

Both window passes are checked before any row is handed out, so a short window can never let newer SMS raise the watermark.

### (b) The first run

- **Order and limit.** The provider's date order; every recorded row and at most `max` others; it stops at the first one beyond. Rows of the same date may come in another order in the next query, which ">=" in the cure makes harmless.
- **A very large phone.** The app does not read every SMS: it stops at the limit. The provider goes through all rows once, to sort and count them. Memory holds one cursor page and one number for each chosen row. The quadratic cost of many rejected SMS is plan risk R4, accepted.
- **MMS and calls** get the limit minus all SMS rows taken, never below 0 (`BulkFetcher.java`). This is the stated limit (2).
- Without a limit, or with an empty record, the query is the old one, letter for letter.

### (c) The cure (Prefs `:196-198`)

| Question | Answer |
|---|---|
| Is "at or above" right? | Yes. An SMS of the watermark's own date may not have been reached. Without its entry the next look-back window, which includes that date, takes it. M-H26 shows the loss with ">" |
| Can it lose an SMS? | No. It only removes entries, and a missing entry can only cause another look |
| Can it double one of the phone's own SMS? | No. While no watermark above 0 is stored, the record holds no uploaded SMS dated above 0 |
| Can it run twice? | Only after a Reset, which empties the record too |
| Lock and commit | The stored date, the record and the write are under one hold and in one commit. The uploaded SMS's entry is added after the removal |
| `Long.MAX_VALUE`, a date in the future | No overflow: a comparison, and a subtraction in `prune`. The first upload is the oldest SMS that converts, so a future date goes first only if nothing older converts. What such a date does afterwards is BUG-046 |
| A restore raised the watermark first | `stored > 0`, so the cure does not act (ruling 200). It does no more than the rulings say |
| `removeIf` | Needs API 24, the app's minimum. The record is a new, mutable set |

### (d) `markFirstRunDone`, and (e) `BackupWorker.kt`

- One hold of the lock covers the three checks and the write, now one commit instead of two. It asks for the same keys as `Preferences.isFirstBackup()`.
- One caller, `BackupWorker.kt:310`. The result is the same as before for an empty phone, and nothing is written beside any stored watermark. No production code calls the unlocked `setMaxSyncedDate` for SMS any more.

## 2. Locks and threads

- **No new order of locks.** `BackupTurn` is taken outside, the record's lock inside, never the other way round. A restore takes only the record's lock.
- **No provider call under the record's lock.** One `commit()` is new under it, in `markFirstRunDone`, as in every other writer of the record.
- **No path keeps a lock on an exception.** All are `synchronized` blocks; the running selection ends through try-with-resources.

## 3. Cursors

Every cursor the changed code opens is closed: seed and newest date in `finally`; window and forward through `closeBoth` on both `catch` paths; the first run's when the loop throws, otherwise by the worker through `LateVisibleSmsCursor.close()`. For what is not tested, see W-3; for the older leaks, N-4.

## 4. Tests

- **The 17 red tests prove their names.** Each failed at I1 with the harm itself (for example `[SMS 3, SMS 2, SMS 1, SMS 6]` instead of `[SMS 6]`, or -1 instead of the restored date).
- **Tests that pass without the production change** are the 16 guards, labelled as such. Each guards a real rule and was seen failing. Two are weaker than their names in one half (N-2).
- **The fixture is honest.** `ShortReadTestCursor` keeps its count and answers false; Android's cursor class does the same when the remote call fails. It does not model pages, which the log says.
- **Flakiness: low.** The two-thread tests wait for a thread state within bounds, 30 s and 60 s. The harness limit ends only a suspended run, as its comment says.
- **The developer's two remarks are right.** The bound at `SmsFirstRunTest.kt:219` belongs in "rests on a guard", and the test takes one fixed order; it is not a race.
- **The edits to older tests do not weaken them.** "Uploaded once" is stricter than before. The start watermark in the lock test keeps its question: whether two writers lose each other's entries.

## 5. The log's three lists

- Nothing stands in the wrong list. "One hold of the lock" is rightly "only read": M-H11 shows that the check needs the lock, not that check and write share one hold.
- Missing: the three lines of W-3.
- **`watermark > 0` may stay "only read".** The missing half would act only when the first uploaded SMS has the date 0 or no usable date. The record would be emptied, and rejected SMS would be looked at again. With a limit they would take its places again for some runs; without one, a first run does not read the record, so no upload changes. It costs no SMS and no second copy. A wrong value that switched the cure off would be caught by the two red tests of AC-14.

## 6. Runtime claims

| Claim | Probe | Judgement |
|---|---|---|
| A restore's date is not replaced by -1 | Real restore loop on a second thread; red at I1 and under M-H11 | Adequate |
| Skip's write and the end of a selection wait | Real lock, two threads; M-H18, M-H19 | Adequate |
| A restore beside the first upload costs at most one more upload | One fixed order. "Only the SMS in flight" was seen failing (M-H27, M-H29); "once" was not | Adequate for the first half. **"Once" is unverified by a probe,** disclosed in the log, and supported by reading and two models |
| A backup that waits for ever ends its test after 60 s | M-H22: named failure after 64.7 s | Adequate |

No runtime criterion of the story lacks an entry or a test, and no probe wrote outside this repository. The two halves of AC-13's device line are correctly "not run".

## 7. Checklist

- [x] New code is reached: `BulkFetcher` to `getItemsForDataType` to `getFirstRunSmsItems` (`:69`); `BackupWorker.kt:310` to `markFirstRunDone`; the cure in the existing write after an upload
- [x] AC-9: all seven rows of the story's table are true as changed; only comment lines changed for them
- [x] AC-12: the nine changed files are the planned ones; the frozen rule is unchanged; what is new in the look-back only ends the choice or switches it on
- [x] IC-1, IC-2, IC-3 met. IC-4 waits for the close (N-4)
- [x] Capabilities: every RETAINED row read at its line and present. The one INTENTIONALLY CHANGED row cites AC-4
- [x] No message text, address or provider message in a new log line. MMS and call log unchanged but for the first-run marker

## 8. Not examined

- Nothing was compiled or run. Test results, coverage and the injection runs are taken from the evidence files, of which I read the red run, parts of the end gate, M-H22 and the last entries of `mutation-log.md`.
- The plan's tool, except the text of a few injections; the planner's and the depth check's models; the replay in a clone.
- How a real SMS provider dies, and how a phone behaves. Of the platform I read only the cursor classes named in W-2.
- CR-022's close-out script and the texts the orchestrator edits at the close.
- Security beyond log content: the security review has it.

## Phase Completion Report
---
story_id: "U-085"
phase: "code-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-085/review-code.md"
story_status: "in-progress"
current_build_phase: "security-review"
blockers: 0
warnings: 4
errors: []
notes: "No change needed before the commit. W-1 to the bug record of the close; W-2 to BUG-032 item 4; W-3 three lines for the log; W-4 four comment places for the next change to the two files. N-4: before BUG-031 closes, check that the cursor leak in BulkFetcher has a home."
---
