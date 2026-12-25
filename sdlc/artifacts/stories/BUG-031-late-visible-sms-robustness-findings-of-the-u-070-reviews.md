---
type: bug
status: done
artifact_type: bug
severity: medium
priority: medium
complexity: medium
parallel_eligible: true
iteration: 1
requirements:
  - REQ-MODERNIZATION-020
  - REQ-MODERNIZATION-015
design_docs: []
integration_contracts: []
dependencies: []
related_items:
  - BUG-010
  - BUG-021
  - BUG-029
  - BUG-030
  - U-070
  - U-071
  - U-073
  - U-074
  - U-075
  - U-078
  - DES-MODERNIZATION-014
  - REQ-MODERNIZATION-015
  - REQ-MODERNIZATION-020
platforms: []
tags:
  - sms-backup
  - look-back
  - watermark
  - robustness
  - blob
  - cursor
  - duplicate-prevention
  - logging
id: BUG-031
title: One SMS with a binary value can stop every backup, and other robustness defects the reviews of story U-070 found in the look-back for late-visible SMS
domain: build
origin: code-review
updated_at: '2026-12-25T18:16:41.893Z'
resolution: done
---

# BUG-031: One SMS with a binary value can stop every backup, and other robustness defects the reviews of story U-070 found in the look-back for late-visible SMS

## Description

Story U-070 (commit `20035bfb`) made the app back up SMS that become visible late. It passed code review, security review and QA on 2026-12-22. The reviews also found defects in the new code that need production changes, so they were not fixed inside the story. This bug carries them as one unit of work.

The one that matters most is item 1: an SMS row that holds a binary value where text belongs makes every backup fail from then on. Before U-070 the app coped with such a row.

Sources, all in `sdlc/artifacts/build/sprints/sprint-024/U-070/`: `review-code.md` (M-1, L-1, L-2, L-4, L-5, I-1 to I-7), `qa-results.md` (F-1, F-3 to F-6) and `review-security.md` (L1 to L4, I1).

Every item was checked for this artifact against the code at `20035bfb`, and against `fd70325a`, the commit before U-070. Marks:
- **read**: seen in the app code at the named commit;
- **derived**: follows from what was read, not run;
- **not verified**.

Short names, with line numbers at `20035bfb`: `Fetcher` = `service/BackupItemsFetcher.java`, `Window` = `preferences/SmsBackupWindow.java`, `Prefs` = `preferences/DataTypePreferences.java`, `Builder` = `service/BackupQueryBuilder.java`, `BW` = `service/BackupWorker.kt`, `RW` = `service/RestoreWorker.kt`. "The record" is U-070's stored list of SMS already backed up; "the marker" is the preference that says the record is complete; W is the six-hour look-back.

| Item | Defect | Harm | Regression or new code | Proposal |
|---|---|---|---|---|
| 1 | A binary value in an SMS row stops backups | Every run fails, for all data types | **Regression** | Fix |
| 2 | A failed provider query is taken for "no SMS" | Duplicates; in two narrow cases a lost late SMS | New code; one part is older | Fix |
| 3 | Cursors leak on a late exception; the whole backlog is read once too often | Resources, time | New code | Fix |
| 4 | The restore can lower the watermark when it overlaps a backup | Duplicates | The race is older; its present effect is new | Fix, if ruled (Q-1) |
| 5 | An interrupted first restore on a phone without a watermark | One duplicate | As before U-070 | Document |
| 6 | Untrue comments and one misleading log line | Misleads a device check | New | Fix |
| 7 | Smaller observations | - | - | Per row |

### Item 1: a binary value in an SMS row stops every backup (QA F-4, security L3)

1. **The old guard** (read). `MessageConverter.java:230-233` catches the `SQLiteException` that Android raises when a binary (BLOB) column is read as text, and uses the text `[BLOB]`. Commit `7c580447` (2013-05-26, "Handle BLOB string conversion exception") added it.
2. **The new code has no such guard** (read). `Window:112` calls `row.getString(index)` for date, address and body. It is reached from five places in the fetch and one in the backup loop:

   | Place | When it throws |
   |---|---|
   | `Fetcher:91` | A window row holds a BLOB address or body. This is the normal way in |
   | `Fetcher:166`, from `:77` | The same row during the seeding after an upgrade |
   | `Fetcher:166`, from `:153` | The same row within W below the newest SMS, during Skip |
   | `Fetcher:110` | As `:91`, but `:91` throws first |
   | `Fetcher:126` | A row above the watermark, only while the record holds an entry above the watermark |
   | `Prefs:137`, from `BW:367` | A row the converter rejects: an empty address with a BLOB body, or a BLOB address the contact-group rule excludes. **The reviews did not name this place.** It needs no watermark, so it can stop a first run too |

3. **How a phone gets stuck** (derived). The first run after the message arrives uploads it as `[BLOB]` and stores an entry for it, because the entry is made from the converted text (`Prefs:117`). The next run finds the row inside the window and throws at `Fetcher:91`.
4. **What the run then does** (read).
   - The exception is a `SQLiteException`. The catches in `BW:272-285` do not match it. It reaches `BW:168-170`, which logs "unrecoverable error" and returns `Result.failure`. It is **not retried**.
   - `BulkFetcher.java:25-26` fetches all types before anything is uploaded, so **MMS and call log are not backed up either**. The reviews spoke of SMS only.
   - The next trigger starts a new run, which fails in the same way. The watermark cannot move, so the window stays where it is.
5. **What ends it** (derived). None of these is something a user would guess:
   - the row is deleted;
   - Skip, once an SMS exists that is at least six hours newer than the row;
   - Reset, if later messages carry the watermark more than six hours past the row in that run; otherwise it sticks again;
   - a restore that raises the watermark that far.

   Switching SMS backup off lets MMS and call log continue.
6. **Which columns.**
   - *Address and body:* yes, as above.
   - *Date:* hardly. SQLite sorts a BLOB above every number, so `date <= ?` never selects such a row, and it is never in the window or seed query. It can throw only at `Fetcher:126`, or at `Prefs:137` if the converter also rejects the row. (SQLite's documented ordering; not run.)

**Regression** (read): at `fd70325a` the fetch reads no row (`BackupItemsFetcher.java:37-40`), and a rejected row is only counted (`BackupWorker.kt:355-358`).

### Item 2: a failed provider query is taken for "no SMS" (code L-1, QA F-3; security I1; QA F-1)

`performQuery` returns an empty cursor when the provider returns null or throws `SQLiteException` or `NullPointerException` (`Fetcher:203-221`, read). That is older than U-070 and was harmless for the forward query: nothing was found and the next run tried again. The new callers store or act on the empty answer.

- **(a) Upgrade** (read). `Fetcher:77-78` writes the marker with no entries. The window query then treats every SMS of the last six hours as late, and all of them are uploaded again, once. The marker makes the mistake permanent.
- **(b) Skip** (read).
  - If the seed query fails (`Fetcher:153`), the watermark is set but the last six hours are not recorded. The next backup uploads messages the user chose to skip.
  - If the newest-date query fails (`Fetcher:151`), the answer is -1, and `Prefs:177` writes -1 as the watermark. The next backup then selects **every** SMS on the phone. This part is older than U-070 (`fd70325a`, `BackupWorker.kt:207-210`), but it is the same few lines.
- **(c) The window query** (security I1; derived). If it fails and the forward query succeeds, the run raises the watermark without having looked back. A late SMS near the lower edge can fall out of the window and is then never uploaded. This is a **loss**, but it needs a provider failure at one moment and a late SMS at the edge.
- **(d) Overlapping first runs after an upgrade** (QA F-1; read). `Fetcher:73-78` checks the marker, queries, and then writes, without holding the lock across the three steps. If two backups overlap there, an SMS released after the first run's window query and before the second run's seed query is recorded as backed up although nobody uploaded it. Also a **loss**, in a very short interval, once per phone. The orchestrator's list for this bug did not name F-1; it is included because the cure is one check in the method that (a) changes anyway.

New code only, except the newest-date part of (b).

### Item 3: leaked cursors and one unneeded read of the backlog (code L-5)

- **Leak** (read). The `try` that closes `window` ends at `Fetcher:102`. If anything throws at `:106-137`, neither `window` nor `forward` is closed. `BW:255` never receives them, so `BW:287` cannot close them. After item 1 is fixed, the remaining cause is an `IllegalStateException` for a row that does not fit into the cursor's window (not verified on a phone).
- **Unneeded read** (read). The loop at `Fetcher:125-129` moves through every forward row even when the record has no entry above the watermark and nothing can be filtered. With no per-run limit, the default (`Defaults.java:23`), a large backlog is read once in full before the upload starts.

New code only: at `fd70325a` the forward cursor is returned untouched.

### Item 4: the restore's watermark raise is outside the lock (code L-2)

- **The raise** (read). `RW:469-471` reads the watermark, compares, and writes. Neither step takes `SMS_RECORD_LOCK` (`Prefs:86`). If a backup commits a higher watermark in between, the restore lowers it again. The backup's commit has already pruned the record (`Prefs:121`), so rows whose entries were pruned but which lie in the new, lower window are uploaded again, once each.
- **The second read** (read). `Fetcher:51` reads the watermark for the window query, and `Builder:113` reads it again for the forward query. If a Reset or a lowering Skip lands in between, one run can select the same row in both queries.
- **Effect:** duplicates only, when two operations overlap within milliseconds (derived).
- **Regression?** No. The same unlocked raise was there at `fd70325a`, and its effect was worse: every row between the two watermarks was uploaded again. What is new is that U-070's plan says the lock covers it (section 2.7), which is not so.

Criterion AC-14 (d) of U-070 froze the restore's raise. Changing it needs a ruling: **Q-1**.

### Item 5: an interrupted first restore on a phone without a watermark (code M-1)

The record is consulted only when the watermark is above 0 (`Fetcher:51-55`, read). On a new phone a restore records its first row (`RW:464`) and inserts it (`:465`). If the process dies before `:471`, and a backup runs before the restore resumes, that one row is uploaded again. The orchestrator has ruled this an accepted, documented exception for U-070.

**Assessment of the fix the review offers** (also drop recorded rows from the forward query when the watermark is at or below 0): it is **not as safe or small as it looks**. All of this is derived.

1. **It can stall a phone with a per-run limit.** The rows are dropped after the query's `LIMIT` was applied. With a limit of N and N recorded rows at the front, every run finds nothing. With a limit of 1, one restored row is enough. Today that run uploads one duplicate and goes on. Avoiding the stall means widening the `LIMIT`, so the query text does change.
2. **It changes the first run.** The record also holds rows the converter rejected (`Prefs:136-147`), and nothing prunes it without a watermark (`Window:167`). Those rows would no longer be tried again. A phone whose only SMS is rejected would then find "nothing to backup", get the -1 watermark (`BW:265-268`) and end its first run. AC-15 says a first run behaves as before.

**Recommendation: keep it as a limitation.** The cost is one duplicate per interrupted first restore. A comment at `Fetcher:51-55` states it, with the two reasons above.

### Item 6: untrue comments and a misleading log line (code L-4, I-7; QA F-5)

All read:
- `BW:439` logs "watermark advanced for SMS to X" after every confirmed upload. For a late SMS the watermark does not move, and X is lower than the stored value.
- `BW:425-426` says the watermark becomes "EXACTLY this value". For SMS it is the higher of the two.
- `BW:71`, `:299`, `:304`, `:400` and `:428` name `setMaxSyncedDate` as the step after the upload. It is `setMaxSyncedDateAfterAppend`.
- `Fetcher:66-68` says a row restored at the same time is "never" mistaken for a late one. It can be, if the restore also raises the watermark and prunes between the two reads.
- `K9MailTransport.java:203-205` says callers use the returned date "as the watermark".

**Who reads the log line** (`git grep` over designs, sprint folders and stories):

| Reader | Use | Effect of a change |
|---|---|---|
| DES-MODERNIZATION-014, D14, **Run A**: step M3 (`:1407`), condition (iii) (`:1443`), outcome "Measured not affected" (`:1452`) | Decides the outcome of the Android 17 measurement | See the hand-over under Suggested Approach |
| D14, **Run R** | Reads only the `BackupTriggerWorker` lines, **not** this line | None |
| U-075 `plan.md:1495`, `:2156` | Its device tool looks for a line that starts with `BackupWorker: watermark advanced for SMS to ` after one new SMS | None, if that text stays for a watermark that really moved |
| Tests | None (`git grep` in `app` finds only the statement itself) | None |

### Item 7: smaller observations

| Id | Observation | Decision | Reason |
|---|---|---|---|
| Code I-1 | `skipSms` returns a count nobody uses | No action | Harmless |
| Code I-2 | The record's version number is written but never read | No action | There is only one format; a second one must add the check |
| Code I-3 | U-070's log says rows outside the contact group are "never recorded" | Document here | Correct: never recorded **by a normal backup**. The upgrade seeding and Skip do record them, as planned |
| Code I-4 | A contacts lookup that fails for a moment makes the converter reject a message, which is then recorded and not tried again | No action | Follows from the ruling on rejected rows. It needs a contact group and a contacts failure |
| Code I-5 | A branch in `LateVisibleSmsRegressionTest.kt:100-104` can no longer run | No action | It shows how the expected value was recorded |
| Code I-6 | The fixtures cannot model a null cursor, a provider exception, cursor-window paging or a closed cursor | **Fix here** | Items 1 to 3 need it (AC-11) |
| Code I-7 | Comment in `K9MailTransport.java` | **Fix here** | With item 6; comment only |
| QA F-6 | One wrong timestamp in U-070's mutation log (entry M-L1, "restored" 17:21Z) | No action | The log is evidence and is not edited; this row is the correction |
| Security L1 | U-070's plan (2.5) says a holder of the file cannot learn an address on its own | Document here | Too strong. If the text is guessable ("Ok", a code from a known template), the address can be found by trying numbers. This needs the app's private file or the owner's Android backup |
| Security L2 | The same section says the entries cover "the last 6 hours" and that the texts are in the mailbox | Document here | They cover the six hours below the watermark, and stay until a later backup prunes them. Rows recorded by Skip, by the upgrade or as rejected were never uploaded |
| Security L4 | The cost grows with the square of the number of SMS in six hours | No action | Stated and accepted in U-070's plan (2.6). It takes thousands of SMS |

## Steps to Reproduce

**None of these was reproduced by running.** The reviewers and this artifact read the code. All are at unit level, through `BackupWorker.doWork()` with `LateSmsHarness` and `RecordingTransport` from `LateVisibleSmsFixtures.kt`. D is the fixture's base date.

**What the fixtures cannot do yet.** `ProviderDouble` answers from a `MatrixCursor`, which turns a byte array into text and does not throw. A test that only stores a byte array therefore passes on the defective code. The new fixture must throw from `getString` (AC-11).

1. **Item 1.**
   1. Add an SMS at D whose body throws `SQLiteException` when it is read as text. Run a backup: it succeeds and appends `[BLOB]`.
   2. Add a normal SMS at D + 1 min and run a second backup.
   3. Observe: `Result.Failure`, no transport call, the new SMS not backed up. The same on every later run.
2. **Item 2.**
   - (a) Store watermark D without a marker, have SMS below it, and let the seed query return null. Observe: the marker is set, the record is empty and the SMS below D are uploaded.
   - (b) Do the same for Skip, once for the seed query and once for the newest-date query. Observe: success; the next backup uploads the skipped SMS.
   - (c) Let the window query return null while a late SMS at D - 5 h waits and a new one at D + 2 h exists. Observe: the new one is uploaded and the late one never is.
   - (d) At the start of the first run's seed query, run a complete second backup, then release a hidden SMS. Observe: it is recorded and never uploaded.
3. **Item 3.** Call `getItemsForDataType` directly. Let the second read of a window row throw `IllegalStateException`: neither cursor is closed. In a second case, return 100 forward rows with an empty record: the cursor has been moved about 100 times before it is returned.
4. **Item 4.** Run the restore's insert loop with preferences that, on the restore's watermark read, start a second thread that commits a higher watermark. Observe: the watermark ends at the lower value.
5. **Item 5.** Use a new phone, `dieAfterNextInsert`, then a backup. Observe: the restored row is uploaded. This is accepted.
6. **Item 6.** Back up a late SMS and read the log.

## Expected Behavior

- One unreadable value never stops a backup. The row is uploaded once, with `[BLOB]` in place of the value, as before U-070.
- A provider failure is never stored as "there are no SMS". Skip reports a failure instead of doing half its work.
- Every cursor the fetch opens is closed, and the backlog is not read once for nothing.
- A restore never lowers the SMS watermark.
- The log says the watermark advanced only when it did.

## Actual Behavior

As described per item above.

## Evidence

| Evidence | What it shows |
|---|---|
| `qa-results.md:168-172` (F-1, F-3 to F-6); `review-code.md:46-116` (M-1, L-1, L-2, L-4, L-5), `:120-126` (I-1 to I-7); `review-security.md:29-35`, `:39` | The findings |
| `Window:107-115`; `MessageConverter.java:218-238`; `Fetcher:91`, `:110`, `:126`, `:166`; `Prefs:136-147`; `BW:258`, `:272-285`, `:168-170`, `:367`; `BulkFetcher.java:25-26` | Item 1 |
| `Fetcher:73-81`, `:85`, `:150-159`, `:203-221`; `Prefs:154-182` | Item 2 |
| `Fetcher:88-137`; `BW:255-258`, `:287` | Item 3 |
| `RW:464-472`; `Prefs:75-77`, `:86`, `:111-129`; `Builder:113` | Item 4 |
| `Fetcher:51-57`; `Window:166-172`; `BW:265-268` | Item 5 |
| `fd70325a`: `BackupItemsFetcher.java:37-40`, `BackupWorker.kt:198-215`, `:355-358`, `:423-424` | The behaviour before U-070 |

## Acceptance Criteria

**Orchestrator rulings, 2026-12-22 (decision appendix, Record 28, rulings 89 to 92).** On this bug's four questions:

- **Q-1 (the restore's raise of the watermark goes under the record's lock):** yes. Story U-070's criterion that froze the raise applied to that story; the fix story states the new behaviour in its own criteria.
- **Q-2 (a failed look-back query):** yes: the run takes no SMS and leaves them to the next run; it does not treat the failure as an empty phone.
- **Q-3 (QA's finding F-1 of story U-070 belongs here):** yes.
- **Q-4 (item 1, a binary value in an SMS row stops every backup):** split off and built early. Item 1 gets its own small story, placed after story U-074 and before the toolchain story U-071, committed between stories. Items 2 to 7 are fixed by a second story after story U-078, together with BUG-030's fix. This bug closes when both stories are done.

Item 5 (an interrupted first restore on a phone with no watermark) stays a documented limitation, as the Solution Architect recommends: the cheap fix the review offered is not safe.

**Item 8, added 2026-12-22 by the orchestrator (decision appendix, Record 28, ruling 91): a restore during a backup with a per-run limit can lose a late SMS.** Found by a temporary probe while the six follow-up tests of story U-070 were written (`sdlc/artifacts/build/sprints/sprint-024/U-070/evidence/followup-tests-log.md`; the probe itself was removed and no kept test covers the case). Set-up of the probe: per-run limit 2; watermark D; rows dated D minus 5 h and D minus 5 h plus 1 min already uploaded and recorded; a late SMS dated D minus 4 h; a restore that prunes the record and raises the watermark by 3 hours while the backup's forward query runs. Result: the backup uploads the two old rows again (their entries were pruned, so they look late and use up the limit); the late SMS is then more than six hours below the raised watermark and no later run selects it. With the same restore after the backup, the late SMS is uploaded. It needs a per-run limit (off by default), an overlapping restore and a large raise at once. The second fix story assesses it with items 2 and 4; the fix to assess first is that no backup runs while a restore is running (and the reverse), which would also remove the overlap cases of item 4. A test that fails on today's code is part of that story.



"Start" is the commit the fix story starts from. "Red" means the test fails on the production code at `20035bfb`. New tests go into new classes: `SmsRowFaultsTest` (AC-1, AC-2) and `SmsProviderFaultsTest` (the rest). These are working names.

**Item 1**
- [ ] AC-1 (an unreadable value does not stop a backup). The fixture throws `SQLiteException` from `getString` for a marked cell. Each case is red:
  - `blobInWindow_nextBackupSucceeds`, once for the body and once for the address: the second backup succeeds, uploads the newer SMS and does not upload the BLOB row again. An MMS row waiting at the same time is uploaded too.
  - `blobAtUpgrade_seeded`: with a stored watermark and no marker, the first backup succeeds and the row is not uploaded.
  - `blobAtSkip_seeded`: Skip succeeds and the row is not uploaded later.
  - `blobAboveTheWatermark_withRestoredEntry`: with an entry above the watermark in the record, the row is uploaded once.
  - `blobInRejectedRow_doesNotStopTheRun`: on a first run, a row with an empty address and a BLOB body is recorded, and the next SMS is uploaded in the same run.
- [ ] AC-2 (date, and the key). `entryOf` for a cursor row whose date throws returns null and does not throw (red). For a BLOB body, the entry made from the cursor equals the entry made from the converted row.

**Item 2**
- [ ] AC-3 (upgrade). When the seed query returns null or throws `SQLiteException`, the run writes no marker, uploads exactly the SMS above the watermark, and succeeds. The next run seeds, and no SMS that was visible below the old watermark is uploaded. Test `failedSeed_upgrade`, red.
- [ ] AC-4 (Skip). When the newest-date query or the seed query fails, Skip returns `Result.Failure`, and the SMS watermark, the record and the marker are unchanged. On a phone without SMS, Skip still succeeds and writes -1 as today. Tests `failedNewest_skip` and `failedSeed_skip`, red; `emptyPhone_skip`, green at Start.
- [ ] AC-5 (window query; subject to Q-2). When it fails, the run takes no SMS and leaves the SMS watermark unchanged. Other types are backed up. The next run uploads the late SMS and the new one, once each. Test `failedWindow_nothingPassedOver`, red.
- [ ] AC-6 (overlapping first runs; subject to Q-3). In the sequence of Steps 2 (d), the released SMS is uploaded exactly once. Test `overlappingUpgradeSeeding_lateSmsUploaded`, red.

**Item 3**
- [ ] AC-7 (cursors closed). When a row read throws `IllegalStateException` in the second pass over the window, or in the pass over the forward rows, the exception still leaves the fetch and both cursors are closed. Tests `lateException_window` and `lateException_forward`, red.
- [ ] AC-8 (no unneeded read). With no entry above the watermark, the fetch does not move through the forward rows. The fixture's count of moves does not grow with the number of rows (10 and 100). Two cases: nothing late, and one late SMS. Test `forwardRowsNotRead`, red.

**Item 4** (only if Q-1 is answered yes)
- [ ] AC-9 (a restore never lowers the watermark):
  - `restoreRaise_overlappingBackup`: the commit in Steps 4 runs on a second thread, and the hook waits for it for a bounded time. A single-threaded hook would prove nothing, because Java locks can be re-entered by the same thread. The watermark ends at the higher value. Red.
  - `resetBetweenTheQueries`: a Reset at the start of the window query. No row is uploaded twice in one run. Red.

**Items 5 and 6**
- [ ] AC-10 (comments and log):
  - After an upload that leaves the SMS watermark at the confirmed date, the line is today's, unchanged: `BackupWorker: watermark advanced for SMS to <date>`.
  - After a late SMS, that text does not appear. The line is `BackupWorker: append confirmed for SMS dated <date>, watermark stays at <stored>`.
  - MMS and call log keep today's line.
  - Both lines carry dates only. Test `logLine_lateSms`, red.
  - The comments listed in item 6 are correct, and the comment of item 5 is added. Checked by reading.

**General**
- [ ] AC-11 (fixtures, code I-6). A new file, `SmsProviderFaults.kt`, wraps `ProviderDouble` and can, for a chosen query:
  - return null, or throw a given exception;
  - return a `MatrixCursor` subclass that throws a given exception for a marked cell, at the first or a later read;
  - report whether each cursor was closed and how often it was moved.

  `LateVisibleSmsFixtures.kt` is not edited. The class comment says what is still not modelled: real cursor-window paging, and SQLite's comparison of a BLOB date.
- [ ] AC-12 (nothing else changes). These pass without an edit: story U-070's 50 tests, the six follow-up tests in `LateVisibleSmsOverlapAndGuardsTest.kt`, `BackupItemsFetcherTest`, `BackupQueryBuilderTest`, `BulkFetcherTest`, `BackupCursorsTest`, `BackupWorkerWatermarkTest`, `BackupWorkerIntegrationTest`, and the restore tests. No pinned assertion is known that has to change (see Not verified 2).
- [ ] AC-13 (scope). `git diff --name-only <start> -- app/src/main` lists at most `Window`, `Fetcher`, `Prefs`, `BW`, `K9MailTransport.java` (comment only) and, if Q-1 is yes, `RW` and `Builder`.
- [ ] AC-14 (gate and counts).
  - `./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport` exits 0 at Start and at the end, with 0 failures, no more skipped tests than at Start, and no JaCoCo floor lowered.
  - The test count follows the count rule (REQ-MODERNIZATION-015 AC-13 as amended by CR-016): at Start with its commit id, and at the end with the story's last commit. The difference equals the new tests, each named. No fixed count is stated.
- [ ] AC-15 (failure injections, each applied alone and restored by hash):
  - remove the new catch in `Window`: AC-1 and AC-2 fail;
  - treat a failed seed as empty, for upgrade and for Skip: AC-3 or AC-4 fails;
  - treat a failed window query as empty: AC-5 fails;
  - remove the marker check under the lock: AC-6 fails;
  - remove each `close` in turn: AC-7 fails;
  - put the full loop back: AC-8 fails;
  - take the restore's raise out of the lock: AC-9 fails;
  - log today's line always: AC-10 fails.

### Integration Criteria (if fix modifies component boundaries)
- [ ] IC-1: No signature that an existing test calls changes. New methods are added beside the old ones.
- [ ] IC-2: If Q-1 is yes, `git grep -n "setMaxSyncedDate(DataType.SMS" -- app/src/main` finds only the first-run lines in `BW`.

**Item 9, added 2026-12-22 by the orchestrator (found by the depth-check gate of story U-079; `sdlc/artifacts/build/sprints/sprint-025/U-079/expert-depth-check.md`): a binary value in the date column makes Skip fail.** The newest date is read with `getLong` (`BackupItemsFetcher.java:193` at `806b0f99`). This is older than story U-070 and is not covered by story U-079, which guards the address and body columns only. The gate's reading rests on how the database sorts a binary value against numbers, which it recalled and did not verify. The second fix story assesses it with item 2.

**Item 1 is fixed by story U-079, closed 2026-12-22** (commit `9d4e48bf`): a binary value in the address or body is read as the text `[BLOB]` and the row is backed up once.

**Item 10, added 2026-12-22 by the orchestrator (code review W-2 and QA F-1 of story U-079; `sdlc/artifacts/build/sprints/sprint-025/U-079/review-code.md`, `qa-results.md`): with a per-run limit, rows that share one key can stall the SMS backup.** Rows above the watermark whose key is already in the record are selected and rejected on every run. If such rows fill the per-run limit (with a limit of 1, two are enough), later SMS are never selected, so the watermark does not move. The rows must share the millisecond and the other field and differ only in binary content (or be true duplicates within the look-back). Read from the code by two reviewers; not run. It comes from story U-070's selection, not from U-079. Story U-084 takes it with item 8 (the selection and the record). With it goes a test that runs the message converter on a real binary cell (code review W-1, QA F-2 of U-079).
**Item 11, added 2026-12-22 by the orchestrator (depth-check gate of story U-082's plan, recommendation S-1; `sdlc/artifacts/build/sprints/sprint-025/U-082/expert-depth-check.md`): a partial read is taken for a complete one.** If the SMS provider dies between two pages of rows, the platform's cursor returns false from its move to the next row, exactly as at the end of the rows. The seed and window loops then treat the rows read so far as all rows. Read by the gate from the platform's behaviour (partly recalled) and the loops; not run. Story U-082 makes a failed query a failure but does not cover this case; story U-084 takes it, with the question whether comparing the cursor's count with the rows read can detect it.
**Item 12, added 2026-12-22 by the orchestrator (found by the planner of story U-084; `sdlc/artifacts/build/sprints/sprint-025/U-084/plan.md`, section 10): a first run with a per-run limit can stall on rows the converter rejects.** If the oldest SMS on the phone are ones the message converter rejects (for example rows without an address) and there are at least as many of them as the per-run limit, every run selects only those rows, uploads nothing and does not move the watermark, so SMS backup never begins. Read in the code and seen in the planner's simulation; not run on Robolectric or a device. It is related to item 10 (rows that are selected and rejected on every run) but has another cause: the rejection is by the converter, not by the record. Carried by story U-085.

**Where the items go (2026-12-22, ruling 139):** item 1: story U-079 (done). Items 2, 3, 9 and one row of item 7: story U-082. Items 4, 5, 6, 8, the rest of item 7, and item 10: story U-084. Items 11 and 12, the read error during the seed's rows, the marker after a failed seeding, and the converter test on a real binary cell: story U-085, with which this bug closes.
## Impact Analysis

| # | Layer | Affected? | Where | Action |
|---|-------|-----------|-------|--------|
| 1 | Requirements | No | REQ-MODERNIZATION-020 AC-1, AC-13, AC-16 to AC-18 | None; the fix keeps them in failure cases as well |
| 2 | Contracts | No | No port, scheduler or preference key changes | None |
| 3 | Design | Text | DES-MODERNIZATION-014, D14, Run A | Hand-over to the orchestrator (change record) |
| 4 | Stories | Order | U-075, U-074, U-071, BUG-030's fix | "Placement" |
| 5 | Application code | Yes | Up to seven files | The fix |
| 6 | Tests | Yes | New classes and one new fixture file | AC-1 to AC-11 |
| 7 | Build, manifest, vendored library | No | - | None |

Scope checked with `git grep` at `20035bfb`: `skipSms` has one caller (`BW:211`); `getItemsForDataType` has one in the app (`BulkFetcher.java:26`); the SMS watermark is written at `BW:266`, `RW:471`, `Prefs:123` and `Prefs:177`, and cleared at `Prefs:229`.

## Suggested Approach

Written by the Solution Architect on 2026-12-22. Advisory until story planning.

### Per item

**Item 1.** Guard the one place that reads the cursor (`Window:107-115`):

```java
final int index = row.getColumnIndex(column);
try {
    return index < 0 || row.isNull(index) ? null : row.getString(index);
} catch (SQLiteException e) {
    return "[BLOB]"; // as MessageConverter.getMessageMap, so both ways give the same entry
}
```

- All six places are covered, because all go through this method.
- The text must be the converter's. Then the entry stored at the upload matches the one made from the cursor, and the row is not uploaded again.
- A BLOB date gives "not a number" and so no entry (`Window:85-89`).
- A phone that is already stuck recovers at its next run, without a reset.
- Accepted: two rows with the same date and address, both with a BLOB body, share one entry.
- Catch only `SQLiteException`. Any other failure to read a row also stopped the old code, in the converter.

**Item 2.** Give the new callers a query method that reports failure (for example, returns null) and leave `performQuery` as it is for the forward query, MMS and call log.
- *(a) Upgrade.* Write no marker and use an empty window for this run, so that only the forward query is used. The commit after an upload already leaves the marker away in this state (`Prefs:125`). The next run seeds below the new watermark. An SMS that becomes visible between the two runs counts as backed up, which is the outcome AC-16 of U-070 accepts for an upgrade.
- *(b) Skip.* Throw an unchecked exception from `skipSms` before anything is written. `BW:168-170` turns it into a failure, so `BW` needs no change. "The phone has no SMS" must stay distinct from "the query failed".
- *(c) Window.* Return no SMS for this run. That is how the app has always treated a failed SMS query.
- *(d) Overlap.* In `seedSmsBackupRecord`, look for the marker again under the lock; if it is there, write nothing.

**Item 3.** Extend the `try` to the end of the method and close both cursors on an exception. When `entriesAbove` is 0, take the number of accepted rows from `getCount()`, capped by the remaining limit, instead of moving through them.

**Item 4** (Q-1). Add `raiseSmsWatermark(long)` to `Prefs`: under the lock, write only if higher. Call it from `RW:469-472`. The value, the condition and the position after the insert stay, so the behaviour AC-14 (d) protects is unchanged without an overlap. Also give the forward query the watermark the window query used. That has a price: if a restore raises the watermark between the two reads, the run selects from the lower value and can upload a restored row whose entry was pruned. That is a duplicate where today a genuine SMS could be passed over, and U-070's decision DP-5 prefers the duplicate.

**Item 5.** Comment only.

**Item 6.** After the write at `BW:438`, compare the stored SMS watermark with the confirmed date and choose one of the two lines of AC-10. Compare for SMS only, because `getMaxSyncedDate` converts MMS dates (`Prefs:68-69`).

### Hand-over to the orchestrator: design D14 (by change record, not by this bug's story)

- **M3 and condition (iii)** need no new wording. SMS B is newer than the watermark, so today's line stays.
- **"Measured not affected" (`:1452`)** expects "watermark advanced" at M5 with the date of the code message. At `20035bfb` that line appears for a late SMS too, so on a build with U-070 it no longer shows that the watermark had not passed the message (derived). With the new wording the two cases differ: "watermark advanced" means the released row carries a later date, and "watermark stays" means the watermark had passed it. The design should name both lines and say which build Run A uses. Until then, compare the logged date with date(B).
- The line numbers D14 cites (`BackupWorker.kt:262`, `:313`, `:369`, `:423`) are `:269`, `:321`, `:382` and `:439` at `20035bfb`.

### Interactions

| Story | What it touches | Effect of this fix |
|---|---|---|
| **U-075** (`plan.md` section 3) | The first statements of both `doWork` functions. It re-runs U-070's mutations M-L11, M-L20 and M-L22 | No common line |
| **U-074** (`plan.md` section 3) | One line in each of five broad catches: one in `BW`, four in `RW`. It re-runs M-L11, M-L16 (a), M-L16 (b), M-L20 and M-L22 | **No fix here changes the text those mutations target**, provided that item 4 leaves `RW:464-465` alone and item 6 leaves `BW:430` alone and adds no second `if (type == DataType.SMS) {` or `if (cursor.type == DataType.SMS) {` line at the existing indentation. An unchecked exception from `skipSms` reaches a catch where U-074 rethrows only for a cancelled run |
| **BUG-030** | The attempt check and the four retries in both workers | No common line. The failures here are not retries and do not touch the cap |
| **U-071** | Mutation anchor M-1, `BW:339` | Not changed; the line number may move |

U-070's own mutations of `Fetcher` and `Prefs` (such as M-L15, M-L17 and M-L19) target lines that items 2 and 3 change. No planned story re-runs them. AC-15 replaces them for the changed lines.

### Placement

**The provisional place is right for the bug as a whole:** after U-078, together with BUG-030's fix, before U-073.

**Item 1 argues for an earlier place, and it can have one at almost no cost.** It is rare, but it ends all backups silently until the user happens on a cure, it is a regression, and it is a few lines in one file that no waiting plan edits.

| What moves earlier | What it invalidates |
|---|---|
| **Item 1 alone** (`Window`, one new test class, one new fixture file), before U-075 or before U-074 | **No anchor, and no file hash that a plan checks.** U-075's start check expects only U-070's code commits and 821 tests, and U-074's expects 839; another value is recorded, not a stop (row D22 in both). U-074 accepts a further commit of a closed story if its text check passes (row D2). U-074 names the hash of `Window` (`c48dcc5b…`) only as a source it read. U-071 accepts changed files that U-070 names (row D5), and `Window` is one. The follow-up tests being added today shift the counts in any case |
| **The whole bug**, before U-075 | No anchor, if the wording rules above are kept. But the expected start hashes of `BW` (`ba667c43…`) and `RW` (`dc84c4f5…`) change, and with them every predicted result: U-075's `3f2f0c76…` and `9be01b15…`, U-074's `523c77a1…` and `1a6a6209…`, and their line and hunk numbers. Both plans allow this (row D5), but they lose their strongest check |
| **The whole bug**, between U-075 and U-074 | The same for U-074 only |

**Recommendation (Q-4).** Split item 1 (AC-1, AC-2, its part of AC-11 and AC-15) into a small story of its own. Build it in the slot already ruled for the small story on the 200-backup test, before U-071 (ruling 83), and close it before the next story starts. Items 2 to 6 stay after U-078. Commit item 1 between stories, never during one: a code commit after a story's start is a stop in both plans (row D23).

If the split is not wanted, waiting is acceptable. The chance that a phone holds such a row is very small.

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `app/src/main/java/com/zegoggles/smssync/preferences/SmsBackupWindow.java` (`:107-115`) | Throws on a BLOB column | Item 1 |
| `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java` (`:51-55`, `:66-68`, `:73-137`, `:150-173`) | Failure taken for "empty"; leaks; full read | Items 2, 3; comments of items 5 and 6 |
| `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java` (`:154-164`; new method) | Seeds without checking the marker again | Items 2 (d) and 4 |
| `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` (`:71`, `:299-304`, `:400`, `:425-428`, `:439`) | Untrue comments and log line | Item 6 |
| `app/src/main/java/com/zegoggles/smssync/mail/transport/K9MailTransport.java` (`:203-205`) | Untrue comment | Item 6, comment only |
| `app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt` (`:469-472`) | Unlocked raise | Item 4, if Q-1 is yes |
| `app/src/main/java/com/zegoggles/smssync/service/BackupQueryBuilder.java` (`:104-117`) | Reads the watermark again | Item 4, if Q-1 is yes |
| `app/src/test/java/com/zegoggles/smssync/service/SmsProviderFaults.kt`, `SmsRowFaultsTest.kt`, `SmsProviderFaultsTest.kt` (new) | - | AC-1 to AC-11 |

Line numbers are those of `20035bfb`. The plan locates the places by their text.

## Existing Behavior to Preserve

- Everything story U-070 delivers: a late SMS is uploaded exactly once, within the per-run limit, oldest first.
- Upload first, then save (BUG-010). The SMS watermark, the record and the marker are written in one commit.
- The first run without a watermark is as before (U-070 AC-15).
- The text of every query. The number of queries is unchanged when none fails.
- A failed forward, MMS or call-log query still counts as "nothing found".
- A BLOB value is uploaded as `[BLOB]`.
- Skip connects to no server and sets the watermark outright, even to a lower date.
- The restore's duplicate check, and its raise after the insert and only to a higher date.
- No address or message text in any log line, exception message or preference.

## Verification Steps

Run Gradle in a shell without `MSYS_NO_PATHCONV`.

1. **Start (AC-14).** Run the gate; record the count with the commit id.
2. **Red run.** Write the fixture and the tests and run them on unchanged code. Every test marked red fails, for the reason its criterion gives. Check in the item 1 tests that the failure is the `SQLiteException`, not an error of the fixture.
3. **Fix** item by item, with a green run after each.
4. **Regression (AC-12).** `git diff <start> -- app/src/test` shows new files only.
5. **Failure injections (AC-15)**, each alone.
6. **Scope (AC-13, IC-2)** and the comments (AC-10), by reading.
7. **End (AC-14).** Gate and count with the story's last commit.

No device run is required. None of the conditions can be produced on a phone in a practical way.

## Root Cause Analysis

- **Item 1.** The key calculation was written as a new reader of the same columns, and the converter's guard, 13 years old, was not carried over. Neither the story nor the fixtures mention BLOB columns, and the fixtures' cursor cannot throw.
- **Item 2.** `performQuery` was written for callers for whom "failed" and "empty" have the same consequence. U-070 reused it where the answer is stored.
- **Item 3.** The `try` was drawn around the code that opens the second cursor, not around the code that reads both.
- **Item 4.** AC-14 (d) froze the restore's code, so the lock could not be extended to it, and the plan's general statement was not corrected.
- **Item 6.** The write changed its meaning, but the log line and the comments around it did not.

## Technical Context

- **Severity: medium.** Item 1 stops all backups on the affected phone, for all data types, and is a regression. It is not **high**: such a row is very rare (no text message a phone receives normally is stored that way; security L3), nothing already backed up is lost, and the SMS stay on the phone. Every other item is low by itself.
- **Priority: medium.** No known phone is affected. Item 1 is worth moving forward because it is cheap ("Placement").
- **Complexity: medium.** Each change is small. The fixtures and the overlap tests are the larger part.
- **Origin: `code-review`** (kept): found by three reviews reading the code.

## Supporting Documentation

- `sdlc/artifacts/build/sprints/sprint-024/U-070-late-visible-sms-are-backed-up.md` (AC-10 to AC-16, AC-21, AC-22; DP-5)
- `sdlc/artifacts/build/sprints/sprint-024/U-070/plan.md` (2.5, 2.6, 2.7), `review-code.md`, `review-security.md`, `qa-results.md`
- `sdlc/artifacts/requirements/modernization/REQ-MODERNIZATION-020-*.md`; REQ-MODERNIZATION-015 AC-13 as amended by CR-016 (count rule)
- `sdlc/artifacts/design/modernization/DES-MODERNIZATION-014-toolchain-runtime-libraries-platform-level-design.md` (D14, `:1349-1470`)
- `sdlc/artifacts/build/sprints/sprint-024/U-075/plan.md` (section 3; rows D5, D22, D23); `sdlc/artifacts/build/sprints/sprint-025/U-074/plan.md` (sections 3 and 4.9; rows D2, D5, D22, D23); `sdlc/artifacts/build/sprints/sprint-025/U-071/plan.md` (rows D5, D6)
- `sdlc/artifacts/stories/BUG-030-retry-cap-counts-stopped-runs.md`
- Decision appendix `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md`, Record 26 (ruling 83)

## Implementation Notes
<!-- Added by agents during build -->

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

### Questions for the orchestrator

- **Q-1 (item 4).** May the fix change the restore's watermark raise, which U-070's AC-14 (d) froze? *Recommendation: yes.* Only the lock is added, and the tests that criterion names pass unedited. If no, item 4 becomes a documented limitation: duplicates only.
- **Q-2 (item 2 c).** When the look-back query fails, should the run take no SMS, or go on with the new ones as today? *Recommendation: take none.* The next run catches up. The price: if that query failed permanently, SMS backup would stand still with only a warning in the log, as it already does when the forward query fails.
- **Q-3 (item 2 d).** Is QA's F-1 part of this bug? *Recommendation: yes.*
- **Q-4 (placement).** Is item 1 split off and built earlier? *Recommendation: yes,* as under "Placement".

### Observations outside this bug

- **Skip for MMS and call log** writes -1 when the newest-date query fails, so the next backup selects everything (`BW:213-216`; the same before U-070). Item 2 (b) cures it for SMS only.
- **The first-run marker of -1** (`BW:265-268`) is also a check followed by an unlocked write. If another backup saves its first watermark in between, it is overwritten with -1. Older than U-070; U-070's AC-15 keeps these lines unchanged. It could use the lock of item 4 if Q-1 is widened.
- **Other cursors that are not closed:** those already fetched when a later type's fetch throws (`BulkFetcher.java:24-27`), and the ones of the second attempt after a token refresh (`BW:473-481`). Both are older than U-070.
- **An SMS with a BLOB date** is above every watermark and is uploaded again by every backup, before and after U-070 (derived).

### Not verified

1. Nothing was run for this artifact: no Gradle, no test, no device. "Red" in the criteria is derived from the code.
2. `LateVisibleSmsOverlapAndGuardsTest.kt` was not read; it was being written at the time. That its six tests pass unedited after items 2 and 4 must be checked when the story is planned.
3. That Android raises `SQLiteException` for a BLOB read as text rests on the converter's guard and its comment. The platform code was not read, and it is not known whether any phone the app runs on holds such a row.
4. When the SMS provider returns null or throws in practice.
5. How long the unneeded read of item 3 takes on a phone with a large backlog.

### Closed on 2026-12-25 (ruling 206, Record 96)

The four conditions of story U-085's section "When BUG-031 can close" are met:

1. Stories U-079, U-082, U-084 and U-085 are done.
2. Items 1 to 12 each have a story and a criterion, or a ruling that names them a documented limitation (item 5: rulings 89 and 197; items 11 and 12: U-085's AC-1 to AC-3 and AC-6).
3. The three hand-overs of ruling 139 are met by U-085's AC-4, AC-8 and AC-5.
4. What this record or U-085's plan named and left out has a home: SC-2 (ruling 197), SC-4 and SC-5 (the product owner's decisions PO-Z and PO-AA), SC-6 and SC-8 (BUG-047), and of "Observations outside this bug": Skip for MMS and call log and the SMS with a binary date (BUG-047, AC-7); the first-run marker of -1 (cured by U-085, AC-7); the cursors of the retry after a token refresh (BUG-035, item 2); **the cursors already fetched when a later type's fetch throws (BUG-055, point 7, raised for this close; U-085's QA found that they had no record, F-1).**

This record was never built as one item: its fixes are the four stories. Its status is walked to `done` for the books. What the stories left is in BUG-047, BUG-054 and BUG-055.
