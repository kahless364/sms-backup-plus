---
artifact_type: review-code
story_id: "U-070"
verdict: "PASS"
agent: "Code Reviewer"
timestamp: "2026-12-22T21:29:04Z"
blockers: 0
warnings: 7
---

# Code Review: U-070

Verdict: PASS

Reviewed: commit `20035bfb` (story start `fd70325a`), read with `git show`. Read-only review: no Gradle, no test and no device command was run, so every statement about behaviour comes from reading the code. The six ASCII and surrogate digest vectors of `SmsBackupWindowTest` were recomputed in Python and match.

## Review Summary

| Aspect | Status |
|--------|--------|
| Correctness of the core | Holds for one backup at a time. No sequence that loses a message was found inside the stated limits. Duplicates outside the stated limits were found only in narrow failure or overlap cases (M-1, L-1, L-2) |
| The record (key, pruning, persistence) | Sound |
| Contract compliance | `MailTransport` signature unchanged, comment lines only. Consumers of the watermark are all accounted for |
| Test coverage | Strong. Three guards have no test (L-3); the overlap claim has no probe (M-2) |
| Privacy and logging | As planned |
| Scope | Exactly the 16 expected files; no existing test edited; build files, manifest and `gradle/` untouched |

| Critical | High | Medium | Low | Info |
|---|---|---|---|---|
| 0 | 0 | 2 | 5 | 7 |

## Verdict: PASS

There is no Critical or High finding. M-1 needs a ruling because two criteria pull against each other. M-2 fails this framework's own rule for unprobed claims; the reason it does not fail the review is given there.

## Findings

Line numbers are at the commit. Short names: `Fetcher` = `service/BackupItemsFetcher.java`, `Prefs` = `preferences/DataTypePreferences.java`.

### Blockers

None.

### Warnings

**M-1 (Medium): on a phone with no watermark, a restored SMS can still be uploaded again.** `Fetcher:51-57`

The record is only consulted when the watermark is above 0. Steps:

1. Fresh install, no watermark (or the -1 sentinel). The user starts a restore.
2. `RestoreWorker.kt:464` records the first row and `:465` inserts it. The process dies before `:471` raises the watermark.
3. A backup runs before the restore resumes. The watermark is still at or below 0, so `getItemsForDataType` sends today's query and ignores the record.
4. The restored row is uploaded: one duplicate.

- **Why it matters:** AC-14 (b) says the next backup does not upload that row. AC-15 says a first run behaves exactly as today. The code follows AC-15, but neither the plan (section 2.7, row 9) nor the log states the exception. Restoring on a new phone is the usual use of restore. The exposure is one message, because the first successful raise ends the state.
- **Fix:** a ruling. Either state it as a limitation, or also drop recorded rows from the forward query when the watermark is at or below 0 and the record is not empty. The second option leaves the query text unchanged.
- Classification: defer-justified — AC-14 (b) and AC-15 conflict in this state, so choosing the behaviour is a requirement decision, not a review fix.

**M-2 (Medium): the "overlapping runs" claim is unverified, and the log says a probe is feasible.** `implementation-log.md`, Runtime Claims, claim 6

- **Why it matters:** `live-verification-checklist.md` accepts an unprobed claim only if no narrower probe is feasible. The log says one "looks feasible" but was not in the plan. Under that rule this is a blocker. I grade it Medium because the log discloses it, no acceptance criterion asserts it, the review brief asks for an assessment from the code instead, and the code supports the claim (see "The two unverified claims"). The orchestrator should confirm this reading, since the QA gate applies the same checklist.
- No test or mutation covers `SMS_RECORD_LOCK` either: removing every `synchronized` would leave all 50 tests green.
- **Fix:** add the three tests listed under "The two unverified claims". The existing `beforeQuery` hook is enough for two of them.
- Classification: defer-justified — it needs new test code, which this review may not add.

**L-1 (Low): a failed seed query is recorded as a successful, empty seed.** `Fetcher:77-78`, `:151-155`, `:203-221`

`performQuery` turns a null cursor or an `SQLiteException` into an empty cursor. If the provider fails for the seed query only:

- **Upgrade:** the marker is written with no entries. The window query that follows can succeed, and every SMS of the last 6 hours is uploaded again.
- **Skip:** the newest date is set, but the last 6 hours are not recorded, so the next backup uploads messages the user chose to skip.

- **Why it matters:** the marker makes the mistake permanent. It needs a provider failure at one exact moment, so it is unlikely.
- **Fix:** let the seed path tell "failed" from "empty". On upgrade, write no marker and use only the forward query for that run. On Skip, fail the run instead of recording nothing.
- Classification: defer-justified — a behaviour change with its own test, for a rare provider failure that costs duplicates and no loss.

**L-2 (Low): the restore's watermark raise is outside the record lock.** `RestoreWorker.kt:469-471`, `Prefs:75-77`, `BackupWorker.kt:266`

Plan section 2.7 says the lock covers every read-modify-write of the SMS watermark. The restore's check-then-set and the first-run sentinel do not take it. Steps:

1. Watermark D. The restore inserts a row dated D + 1 min and reads the watermark: D is lower, so it will write.
2. Before it writes, a backup commits D + 10 min and prunes entries up to D + 10 min - 6 h.
3. The restore writes D + 1 min. The watermark has moved down.
4. Rows above it are still suppressed by their entries. Rows dated in (D + 1 min - 6 h, D + 10 min - 6 h] have lost their entries and are uploaded again, once each.

- A related case: `BackupQueryBuilder.java:113` reads the watermark again for the forward query instead of using the value the window query used. If a Reset or a lowering Skip lands between the two queries, one run can select the same rows twice.
- **Why it matters:** duplicates only, never a loss, and only when two operations overlap within milliseconds. The plan's statement is still wrong.
- **Fix:** add a "raise if higher" method in `Prefs` under the lock and call it from the restore; pass the window's watermark to the forward query.
- Classification: defer-justified — AC-14 (d) freezes the restore's raise, so changing it needs a ruling.

**L-3 (Low): three guards have no test.**

- **The widened LIMIT**, `Fetcher:97` (`+ countAbove(before, watermark)`). No test combines a per-run limit with entries above the watermark, so deleting the term leaves every test green. Without it, N recorded rows above the watermark fill `LIMIT N` on every run and newer messages are never backed up. This is the most valuable missing test.
- **A row the converter rejects above an existing watermark.** `ac21` uses rows below it, and `ac15` has no watermark.
- **Equal dates split by the limit.** The old code lost the second row; the window now picks it up. This is a real gain and nothing pins it.

- **Fix:** one test each. For the first: watermark D, limit 2, two rows with an empty address above D, then one genuine later row; the genuine row must be uploaded by the second run.
- Classification: defer-justified — these are test additions; the code itself is correct in all three cases.

**L-4 (Low): comments and one log line that are no longer true.**

- `BackupWorker.kt:439` logs "watermark advanced for SMS to X" when a late row was uploaded and the watermark did not move. X is then lower than the stored value, which will mislead anyone checking a late message on a device.
- `BackupWorker.kt:425-426` says the watermark is advanced "to EXACTLY this value"; for SMS it is now the higher of the two (`:435-437` says so).
- `BackupWorker.kt:299`, `:304`, `:400` and `:428` name `setMaxSyncedDate` as the step after the append; it is now `setMaxSyncedDateAfterAppend`.
- `Fetcher:66-68` says a concurrently restored row is "never" mistaken for a late one. It can be, if the same restore raises the watermark and prunes between the two reads. The log states this limitation; the comment does not.

- **Fix:** correct the wording; log the stored watermark, or "confirmed SMS dated X".
- Classification: defer-justified — these are changes of meaning, not dangling references, so they fall outside the in-cycle allowlist.

**L-5 (Low): the fetch can leak two cursors, and it walks the whole forward cursor when it has nothing to filter.** `Fetcher:88-137`

- The `catch` that closes `window` ends at `:102`. If `moveToPosition` or `getString` throws after that (for example a cursor-window error on a large row), neither `window` nor `forward` is closed.
- The loop at `:125-129` visits every forward row even when `entriesAbove` is 0. With no per-run limit and a large backlog, this pages all message bodies through the cursor window once more before the upload starts.

- **Fix:** put the rest of the method in the same `try` and close both cursors on failure. When nothing is late and `entriesAbove` is 0, return `forward` at once if its count is within `remaining`.
- Classification: defer-justified — both affect rare or large cases and change code that the mutation evidence was taken on.

### Observations

- **I-1:** `skipSms` returns a count that its only caller ignores (`Fetcher:150`, `BackupWorker.kt:211`). — Classification: defer-justified — harmless, and removing it changes a signature.
- **I-2:** the version number under `MARKER_KEY` is written but never read; only its presence counts (`Prefs:95`). A later format change must add the check. — Classification: defer-justified — nothing to compare against until a second format exists.
- **I-3:** the log says rows excluded by the SQL contact-group clause are "never recorded". The seed query has no group clause (`BackupQueryBuilder.java:206-215`), so upgrade and Skip do record them. This matches the plan and AC-12, but the sentence handed to the next requirements pass should say "never recorded by a normal backup". — Classification: defer-justified — a wording correction in another document.
- **I-4:** a contacts lookup that returns nothing for a moment makes the converter reject a message when a contact group is set (`PersonLookup.java`, `MessageGenerator.java:308-313`). The rejection is now recorded, so the row is not tried again. Before, it was retried until a later message was backed up. The accepted ruling covers a changed group rule, not a temporary lookup failure. — Classification: defer-justified — it follows from the ruling on rejected rows and needs a group filter plus a provider fault.
- **I-5:** the capture branch in `LateVisibleSmsRegressionTest.kt:100-104` can no longer run, because the expected list is filled. — Classification: defer-justified — it documents how the literal was recorded.
- **I-6:** the fixtures do not model a null cursor, a provider exception, cursor-window paging, or whether a cursor was closed, and their class comments do not say so. Later stories that reuse them should know. — Classification: defer-justified — a limit of the test double, recorded here.
- **I-7:** the comment at `K9MailTransport.java:203-205` still says callers use the value "as the watermark"; the port's Javadoc was corrected. — Classification: defer-justified — the file is on the story's "Not touched" list.

## Item 1: correctness of the core

Each case was traced through the fetch, the upload commit and the next fetch.

| Case | Result |
|---|---|
| Late row inside the window | Uploaded once; the entry and the watermark share one commit, and later runs drop it |
| Dated W - 1 ms, exactly W, or at the watermark | Selected; not selected; selected unless recorded. Pruning uses the same boundary (`<= watermark - W`), so no reachable entry is dropped |
| Equal dates | Different sender or text gives different keys. Identical date, sender and text share one key (accepted by ruling) |
| Watermark rising with late rows in the batch | Late rows come first and the write is `max(stored, confirmed)`. It never moves down, and forward rows stay in date order, so none is passed over |
| Batch fails part-way | The run stops at the failing row. Earlier rows are saved; that row and later ones are selected again |
| Failure after the server confirmed | One duplicate, as before the change |
| Per-run limit | Late rows count and recorded rows do not. Rows left out stay selectable, in the window or above the watermark |
| Skip, Reset | As specified; exceptions in L-1 and L-2 |
| No watermark | Today's query only (see M-1) |
| Clock set back by less than 6 h | New messages fall in the window and are uploaded; the old code lost them |
| Clock set back by 6 h or more, or a future-dated message | Not covered, as before and as the plan states |
| Time zones | Only epoch milliseconds are used. There is no local-time arithmetic |

**Loss:** I tried limits, ties, rejected rows, interrupted restores, a lowered watermark and overlapping runs. The only losses are the accepted ones: visible 6 hours or more below the watermark (including after a restore or a future-dated message raised it), identical date, sender and text, and rows the converter rejected (I-4).

## Item 2: the record

- **Key.** The input is `millis|len(address)|address|len(body)|body`, hashed as raw UTF-16 units. Each length is read before its field, so a separator inside a field cannot cause a collision. Unpaired surrogates keep distinct values. Null and empty are treated as the same on purpose. The digest is cut to 64 bits, and only entries of the same millisecond compete, so an accidental collision is negligible.
- **Size.** Pruned on every write, bounded by the window plus the few entries above the watermark.
- **Persistence.** Each write is a single `commit()`; the upload write carries watermark, record and (when allowed) marker together. The return value is ignored, as before; a failed disk write costs a duplicate after a restart, not a loss.

### The two unverified claims

**Claim 7, process death around the write: supported by the code.** Death between the server's confirmation and the commit leaves both values old, so that one message is sent again. During the commit, Android keeps a backup copy of the file until the new one is synced and restores it on the next load, so the result is all old or all new. Only killing a process on a device or emulator during the write can settle it. That is a reasonable reason to leave it unproven, and it stays UNVERIFIED.

**Claim 6, overlapping runs: supported by the code, but not tested.** Overlap can happen: each backup type has its own unique work name (`WorkManagerScheduler.kt:153`, `:281`, `:316`, `:357`). All writes that touch the record take one process-wide lock, so no entry is lost. Two runs that pick the same row before either commits upload it twice. The watermark can still be lowered by the race in L-2, which costs duplicates and no loss. It stays UNVERIFIED. These tests would settle it:

1. In the `beforeQuery` hook of the forward query, run a complete second backup. Assert that every row is uploaded at least once and at most twice, and that a third run uploads nothing.
2. The same hook, with a restore that raises the watermark by several hours and prunes. Assert no loss and at most one duplicate per row.
3. Two threads with separate `DataTypePreferences` objects, released together, each recording several hundred different rows. Assert that every entry is present. This one fails if the lock is removed.

## Items 3 to 5: workers, queries, privacy

- **Workers.** The edits are minimal. No suspension point or `ensureActive` lies between the append and the commit, so a cancellation cannot separate them. MMS and call log take the old path unchanged. The restore records a row after the type and duplicate checks and just before the insert, so skipped rows are not recorded. If the insert then fails, the leftover entry is harmless, because that message is already on the server.
- **Queries.** Dates and type are bound arguments. The only text built in is the existing group clause, made of numeric ids. The window query carries it; the seed query leaves it out by design. The forward, MMS and call-log query code is unchanged.
- **Merged cursor.** Both parts have the same columns, `getCount` is the number of accepted rows, positions start at -1, and `close` closes both sources. It implements everything `BackupCursors` and `MessageConverter` call.
- **Cost.** One more query per run, over 6 hours of rows. See L-5 for a large backlog.
- **Privacy.** The two new log lines carry counts only. The record holds dates in clear and digests. A short code can be recovered from its digest by trying all values if the sender is known. The plan accepted this and rejected a slower digest, and the code does what the plan says. The record leaves the phone only through Android's own app backup, as AC-17 requires.

## Item 6: tests

- **They test the new behaviour.** `ac1` failed on the start commit for the right reason. Tests that would also pass on the old code (`ac5` exact boundary, `ac6`, `ac15`, `ac18`) check preserved behaviour, and each is caught by at least one mutation. The mutation results I traced (M-L17, M-L19 (i), M-L25, M-L26) are what the test code should produce.
- **Fixtures.** Sound: the provider double throws an `Error` on any unknown query, which the workers do not catch. Its gaps are in I-6.

**`SmsBackupRecordSizeTest` (input for later, not a finding).** It took 327.7 s for 10,000 messages, about 33 ms each. The record logic is not the likely cause, since it handles about 50 entries at a time. Every message goes through the whole worker: contact lookup, mail message construction, logging, and one real preferences `commit()` that rewrites and syncs a file. I expect the 10,000 synced file writes to dominate, but this was not profiled. Faster ways to prove the same bound:

1. Run the 200 x 50 sequence directly against `setMaxSyncedDateAfterAppend`, over an in-memory `SharedPreferences`. The bound depends only on that method and `prune`. This removes the worker, the mail code and the file writes.
2. Keep one short run through the worker, for example 4 backups of 5 messages, to show the worker reaches that code.
3. Check the size after every group from the second on, not only after the 200th. That is stricter than today.

The requirement says "200 backups", so the owner should confirm that 200 groups of record writes satisfy it. Before changing anything, time one run with an in-memory `SharedPreferences` in the existing test, to confirm the cause.

## Items 7 and 8: quality and scope

- Naming and style match the surrounding code. The README sentences are true and keep every fact AC-26 asks for. Stale comments are in L-4.
- `git show --stat` lists the 16 expected files. W is defined once (`SmsBackupWindow.java:50`).

### Patterns Verified
- [x] Follows existing code patterns
- [x] Error handling is appropriate (exceptions: L-1, L-5)
- [x] Tests cover new functionality (gaps: L-3, M-2)
- [x] No hardcoded values that should be configurable
- [x] No unnecessary complexity

### Integration Verified
- [x] New code is reachable from production entry points: both `BulkFetcher` sites (`BackupWorker.kt:258`, `:473`), `executeSkip`, the append seam, `insertSmsValues`, `clearLastSyncData`
- [x] Registries/dispatch maps: none involved
- [x] Function signatures match at all call sites; no existing signature changed
- [x] No dead code introduced (one unused return value, I-1)
- [x] Integration path documented in implementation-log.md

### Regression Check
- [x] Capabilities Inventory present; every RETAINED item was checked against the code at the commit
- [x] Nothing is listed as removed, and the diff removes nothing else

### Contract Verification
- [x] Consumers of the SMS watermark identified, including the display-only readers, which are unchanged
- [x] No mismatch between the record's writers and its reader; no contract file affected

### Runtime Claims Verified
- [x] Inventory read; claims 1 to 5 have probes whose design fits the claim. Claim 4 fixes one interleaving on one thread, as the log says
- [ ] Every escape-hatch justification is adequate: claim 7 yes; claim 6 no (M-2)
- [x] No runtime-behaviour criterion lacks an entry
- [x] No probe wrote outside this repository's own build
- [x] UNVERIFIED claims: 6 (overlapping runs) and 7 (process kill during `commit()`)

## Phase Completion Report
---
story_id: "U-070"
phase: "code-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-024/U-070/review-code.md"
story_status: "review"
current_build_phase: "security-review"
blockers: 0
warnings: 7
errors: []
notes: "Two items need the orchestrator: a ruling on M-1 (AC-14 (b) against AC-15 when there is no watermark) and confirmation that M-2 (runtime claim 6 unprobed although a probe is feasible) does not block."
---

## Delta review, 2026-12-22

Verdict: PASS

Reviewed: commit `9d33d826`, by reading only; no Gradle, test or device command was run. `git diff --stat 20035bfb 9d33d826` over `app`, `README.md`, `gradle` and `build.gradle` shows one new file, `LateVisibleSmsOverlapAndGuardsTest.kt` (336 lines, six tests). No production, fixture or existing test file changed.

**M-2 is closed. L-3 is closed.** No Critical, High or Medium finding: 1 Low, 3 Info.

### Correction to the first review

The first review said that the only losses are the accepted ones. That was too strong. It missed:

- the binary-value defect QA found (F-4, now BUG-031 item 1), which stops every backup. I read `SmsBackupWindow.java:112` against the guarded read in `MessageConverter.java:230-233` and did not notice that the guard was missing;
- two narrow loss paths, now BUG-031 items 2 (c) and 2 (d);
- the restore-with-limit case assessed below.

The second fix I offered for M-1 is also unsafe with a per-run limit, as BUG-031 item 5 explains. The first review's text is left as it was.

### The six tests

I traced each test through the code at the commit.

| Test | Assertion right? | Could it pass on wrong code? | Deterministic? | Mutation fair? |
|---|---|---|---|---|
| 1. Second backup inside the first | Yes | Point (a) alone would not show a double upload, because the last record read already sees the inner run's entries. Point (b) does, and the test asserts that both runs uploaded a common row | Yes, one thread | M-F1: yes. It removes the rule that keeps the watermark up |
| 2. Restore inside a backup | Yes. It asserts that the prune happened, no phone row is lost, none is uploaded more than twice, and no restored row is uploaded | It does not require the duplicate to occur, which is right: a later fix may remove it | Yes, one thread | M-F2: yes. It is an added condition, but one a developer might plausibly write |
| 3. Record lock | Yes | Yes, by chance; see below | Never fails on correct code | M-F3a2 and M-F3b2: yes. Six of six runs lost 119 to 280 of 600 entries |
| 4. Widened limit | Yes | No, for the term it guards: without it the genuine row is never uploaded | Yes | M-F4: yes, it removes exactly that term |
| 5. Rejected row above the watermark | Yes | No: the "no transport call" assertion needs the row to be recorded | Yes | M-F5: yes, though older tests also catch it |
| 6. Equal dates split by the limit | Yes | No: the second row is reachable only through the window's inclusive upper bound | Yes | M-F6: yes, it makes that bound exclusive |

- There are no sleeps, no dependence on test order and no static state shared between tests. In test 3 the latches are used correctly, a failure in either thread is rethrown by `get`, and the five-minute limit only stops a hung run.
- Test 1's second point is a good addition. My proposal named only the forward query, and there nothing is uploaded twice.
- The first form of test 3 missed M-F3b. The log says so and repeats both lock mutations three times on the new form, which is the right way to handle it.

### The in-memory preferences of test 3

The stand-in honours what the production code relies on:

- each `edit()` returns a new editor with its own list of changes;
- `commit()` applies all changes under one lock and returns true;
- reads take the same lock, so both `DataTypePreferences` objects see each commit;
- a read followed by a commit is not atomic, which is the gap the production lock must close.

It differs from the platform in ways that do not matter here: listeners are never called, a value of the wrong type gives the default, and an editor used twice would repeat its changes.

**What test 3 proves:** the real, static `SMS_RECORD_LOCK` protects the record between two objects in one process, for four of the six writers that take it (upload commit, examined row, restore, seeding).

**What it does not prove:** anything about Skip and Reset, the restore's unlocked raise, or the real preferences file. If a lock were removed, detection depends on the threads colliding. Six of six runs is convincing, but not a guarantee on a very slow machine; the error would be a missed defect, never a false failure.

### What is still not covered

1. **L-2, the restore's raise outside the lock.** Not tested. BUG-031 item 4 and its AC-9 own it.
2. **Claim 7, process death during the write.** Still UNVERIFIED; it needs a device or emulator.
3. **Other interleavings.** Tests 1 and 2 fix three interleavings in total.
4. **The new restore-with-limit case**, assessed next.

### The restore-with-limit case

**The developer's account is right.** An example with a limit of 2, watermark D, and three rows in the window: R1 (D - 5 h) and R2 (D - 4.5 h), both already uploaded, and L (D - 4 h), late and not yet uploaded.

1. The backup reads the record (`BackupItemsFetcher.java:83`) and runs the window query. Only L counts as late.
2. During the forward query, a restore raises the watermark to D + 3 h. Its next record write prunes every entry up to D - 3 h, so the entries of R1 and R2 are gone.
3. The second read (`:106`) no longer knows R1 and R2. The loop at `:109-115` takes the oldest first: R1 and R2 fill the limit, and L is left out.
4. R1 and R2 are uploaded a second time. The watermark stays at D + 3 h, and L is now 7 h below it, outside the window. L is never uploaded.

It needs a per-run limit (the default is none), a restore overlapping the backup, a raise that puts L 6 hours or more below the watermark, and enough pruned rows older than L to fill the limit.

**Is it a new loss path?** It is a new way into an accepted limitation.

- The outcome is the one REQ AC-1 and AC-5 accept when a restore raises the watermark that far *before* the backup. Had the restore finished first, L would be lost too.
- The letter of AC-1 is not met. The exception covers a raise before the backup, while here it happens during one that had already found L, and L loses its place to rows that were already backed up.
- An overlapping *backup* should not cause this in practice. It raises the watermark only to dates of messages it has seen, so a message held back for three hours stays inside the window. A future-dated message is the exception.

So the statement "at most one duplicate per row, never a loss" is wrong for a restore combined with a limit. It appears in the commit message of `20035bfb` and in the implementation log's Limitations. Plan section 2.9 says the same, but only of an overlapping backup.

**Fix I would consider first: treat a row as backed up if it is in either read of the record.** After the second read, add the entries of `before` to `record`. R1 and R2 are in the first read, so they stay suppressed. L is in neither, so it keeps its place. This also removes the duplicates and the overrun of the per-run limit when a concurrent run prunes. Two details:

- Read the watermark (`:51`) and the first record in one step under the lock. Otherwise a prune between those two reads opens the same gap.
- Skip the merge if the marker has gone by the second read, so that a Reset during the fetch is respected.

**Not running a backup while a restore runs** is the more complete cure. It would also close L-2 and the case where a restored row's own entry is pruned before the second read. It changes scheduling (CNTR-MODERNIZATION-004), so it is a larger decision. The two can be combined.

Neither fix helps when more late SMS are waiting than the limit allows and a restore then raises the watermark between two backups. That is the accepted limitation itself.

### Findings

- **D-1 (Low): the implementation log is out of date on claim 6.** It still says no test runs the overlap, and it still claims that no SMS is lost. Fix: cite the new tests, and state the restore-with-limit exception in the claim and under Limitations. This is about the log, not the test commit. — Classification: defer-justified — the log belongs to the developer and the correction depends on how BUG-031 words the case.
- **D-2 (Info): the follow-up log holds no output of the final gate**, only the sentence that it ran; the commit message gives 827 tests, 0 failures, 2 skipped. The count fits 821 + 6. — Classification: defer-justified — QA runs the gate itself.
- **D-3 (Info): the line numbers in the entries M-F1 to M-F6 differ from the committed file** (for example 169 against 170), because they were taken before test 3 was changed. The log explains the change but not the shift. — Classification: defer-justified — the messages identify the assertions clearly.
- **D-4 (Info): the restore-with-limit case has no test**, and test 2 runs without a limit. — Classification: defer-justified — a test would fail on the present code, so it belongs with the fix in BUG-031.

### Test code quality

Names say what is proved, helpers are private to the file, and comments match the code, including the plain statement that each overlap test runs fixed interleavings only. Phone numbers are fictitious and there is no personal data.

### Status of the first review's findings

| Finding | Status |
|---|---|
| M-1 | Ruled an accepted, documented limitation (BUG-031 item 5) |
| M-2 | **Closed.** Claim 6 now has probes for the duplicate bound and the lock. Its "no loss" part does not hold for a restore combined with a per-run limit |
| L-3 | **Closed.** All three guards have a test that fails without them |
| L-1, L-2, L-4, L-5 | Open in BUG-031 |

Verdict: PASS

## Phase Completion Report (delta review)
---
story_id: "U-070"
phase: "code-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-024/U-070/review-code.md"
story_status: "done"
current_build_phase: "null"
blockers: 0
warnings: 1
errors: []
notes: "M-2 and L-3 closed. The restore-with-limit case is real: a new route into the accepted limitation; proposed local fix recorded for BUG-031. Claim 6 in the implementation log needs correcting (D-1)."
---
