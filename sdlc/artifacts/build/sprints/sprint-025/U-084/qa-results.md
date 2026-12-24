---
artifact_type: qa-results
story_id: "U-084"
verdict: "PASS"
agent: "QA Analyst"
timestamp: "2026-12-24T04:15:00Z"
ac_total: 16     # AC-1 to AC-13, IC-1 to IC-3
ac_passed: 15    # AC-13 is "not run: not reachable", as the criterion asks; it is not counted as passed
ac_failed: 0
tests_run: 1017
tests_passed: 1015   # 2 skipped, as at the start
---

# QA Validation: U-084

## Verdict: PASS

15 criteria are met: 12 as worded, three (AC-6, AC-10, IC-1) with a stated or ruled reading. None fails. AC-13 is recorded as **not run: not reachable** and is not reported as passed.

Validated on the working tree over `7f1dbd1d` (nothing committed). The orchestrator repeats the plan's "After the commit" commands on the commit.

**Three things to read before the close:**
1. **O-1, to confirm:** one very narrow order ends worse than at HEAD, and the wording of ruling 162's kind C does not cover it. It follows directly from AC-1, so I do not count it as a failure. See "The six cases", (c).
2. **F-1, a gap in the tests:** one term of the selection rule can be removed and all tests I ran stay green. It matters only with a per-backup limit.
3. **Neither owner text says** what happens when the phone is restored *before* its first backup. See (f).

Short names: `Prefs` = `preferences/DataTypePreferences.java`, `Fetcher` = `service/BackupItemsFetcher.java`, `Builder` = `service/BackupQueryBuilder.java`, `BW` = `service/BackupWorker.kt`, `RW` = `service/RestoreWorker.kt`, all under `app/src/main/java/com/zegoggles/smssync/`; `Test` = `app/src/test/java/com/zegoggles/smssync/service/SmsRecordOverlapTest.kt`. D is the fixtures' base date. "Read" means read by me, not observed in a run.

## Acceptance Criteria Results

| AC | Status | Evidence |
|----|--------|----------|
| AC-1, the raise never lowers the watermark | Met | `Prefs:167-172`: comparison and write in one `synchronized` block; the only caller is `RW:467`. `Test:98-111`. Red at the start: D + 1 h instead of D + 2 h. I saw the same failure under M-G1 |
| AC-2, one run, one watermark | Met | Read once at `Fetcher:54`; window query `:116` and forward query `:143` both get `run.watermark`; `Builder:109` takes it as a parameter. `Test:120-139` checks this run, the next one (the two recorded SMS) and a third (no call). Red at the start: five surplus uploads |
| AC-3, restore beside a backup with a limit | Met | `Fetcher:128-136`, `:150-153`. `Test:182-194`, both cases; `:172-178` checks one upload over two runs, no restored SMS, no call in a further run. Both red at the start: late SMS missing, two old ones uploaded |
| AC-4, the log line | Met | `BW:440-448`. `Test:459-478` checks all four lines, in order, literally; it reads `Log.DEBUG` with the app's tag. Compared for SMS only (`BW:443`), so MMS and calls always take the old line |
| AC-5, comments | Met | All six rows read. `BW:70`, `:300`, `:305`, `:401`, `:430`; `BW:426-428`, `:434-439`; `Fetcher:78-82` ("never" is gone); `Fetcher:59-64` (one duplicate, two reasons); `K9MailTransport.java:202-206`; `MessageConverter.java:233-235`. In the two `mail` files a filter for non-comment lines prints nothing |
| AC-6, failing first | Met, with a stated reading | `evidence/I1-red.txt`: 17 of 22 fail, each at the assertion of plan 5.1. **Reading:** the criterion says each test fails; five are guards that pass at the start, accepted by ruling 174. Two of the 17 fail because the new methods or list do not exist (`lookDuringAWrite_…`, `selectionEndsWithTheFetch_…`), so for them only M-G20 and M-G13 show the behaviour |
| AC-7, every new test detects something | Met | `mutation-log.md`: I checked all 28 entries by script; each has the write-ahead line, the edit's blob, Gradle exit 1, the proven restore and "detected". Counted from `evidence/mutations/`: **no new test failed under no injection.** Four repeated by me, below |
| AC-8, nothing else breaks | Met | My gate: 995 existing tests, 0 failures. `git diff --name-status HEAD -- app/src/test` prints nothing; the only new file is `Test` |
| AC-9, U-070's anchor lines | Met | 1, 1, 1 in `BW`; one each in `RW`, `:460` (record) directly before `:461` (insert). The same at HEAD and in the working tree |
| AC-10, scope | Met, with a ruled reading | Exactly the seven files; the list of build files, design and requirements prints nothing; no new preference key. In `RW` only the raise, in `BW` only the log statement and comments. **Reading:** the forward query loses its `LIMIT` in one state (item 10; ruling 139) |
| AC-11, test count | Met | 995 at `7f1dbd1d` (`git grep -h "@Test" HEAD`), 1017 in the working tree (`git grep --untracked -h "@Test"`, same paths). The difference, 22, is the new file's own count; the log names all 22 |
| AC-12, gate | Met | Start: `evidence/I0-gate.txt`, exit 0, 995 tests, 2 skipped. End: my own gate from a clean tree. `app/build.gradle` is unchanged, so no floor moved. `git grep "@Ignore"` finds no line in the new file, and no existing test file changed |
| AC-13, device: none | **Not run: not reachable** | An overlap within one query cannot be produced on the emulator on purpose. No device step replaces it. Not reported as passed |
| IC-1, no signature changes | Met, with a stated reading | `buildQueryForDataType` keeps its signature (`Builder:67`). `getQueryForSMS` was private with no other caller; it is now package-private with one parameter more (`Builder:109`; SC-5, accepted). Everything compiles |
| IC-2, one way to raise | Met | `setMaxSyncedDate(DataType.SMS` stands once, the first-run marker, `BW:267` |
| IC-3, items of BUG-031 | Met | The log lists items 1 to 12 with story and criterion. Items 11 and 12 go to U-085, with which the bug closes (ruling 139) |

### The lock: how I read the two methods

**Yes, one hold each, for all their steps.**
- `beginSmsSelection` (`Prefs:140-147`): one `synchronized (SMS_RECORD_LOCK)` block holds the three readings, the construction, the entry on the list and the return.
- `raiseSmsWatermark` (`Prefs:167-172`): one block around a single expression: comparison, then `commit()`.
- `tellSelectionsAndPrune` (`:153`) is called at five places (`:197`, `:218`, `:234`, `:265`, `:288`), each inside its method's one block. `entries()` (`:123`) and `close()` (`:129`) take the same lock. A Reset takes it too (`:316`).

No test shows any of this except the copy in `entries()` (M-G20) and the start (M-G9).

### Who writes the SMS watermark

| Writer | Can it lower the value? |
|--------|-------------------------|
| Upload, `Prefs:182` from `BW:440` | No: `max(stored, confirmed)`, under the lock |
| Restore, `Prefs:167` from `RW:467` | No: only a higher date, under the lock |
| Skip, `Prefs:261` from `Fetcher:254` | Yes, set outright by design, under the lock. Offered only on a phone without a watermark |
| First-run marker -1, `BW:267` | **Yes, and without the lock:** the check `isFirstBackup` and the write are two steps. A restore's raise in between is overwritten. Unchanged by this story; carried by U-085, AC-7 |
| Reset and account removal, `Prefs:315` from `MainSettings.java:82`, `:94` | Removes it, under the lock |

"The watermark is only ever raised" therefore holds for uploads and restores, which is what the story claims.

## Integration Path Verification

| Component | Entry point | Call path | Verified |
|-----------|-------------|-----------|----------|
| `beginSmsSelection`, `SmsSelection` | `BackupWorker.doWork` | `BulkFetcher.fetch` (`BW:260`), `getItemsForDataType`, `Fetcher:54` | yes |
| `getQueryForSMS` with a watermark | the same | `Fetcher:143`; a first run comes through `Builder:69` | yes |
| `chooseBesideARaise` | the same | `selectRows`, `Fetcher:208`, when the watermark was raised meanwhile | yes |
| `raiseSmsWatermark` | `RestoreWorker` | insert loop, `RW:467` | yes |
| `tellSelectionsAndPrune` | backup, restore, Skip | the five writing methods of `Prefs` | yes |

## Behavioral Contract Verification

The story references no integration contract, and I find no contract boundary crossed.

| Contract | Expected | Actual | Result |
|----------|----------|--------|--------|
| BUG-010: upload first, then save | the watermark is written only after a confirmed append | `BW:431-440`, order unchanged | PASS |
| One commit for watermark, record and marker | one `commit()` | `Prefs:198-204` | PASS |
| The restore records before it inserts | record, insert, raise | `RW:460`, `:461`, `:467` | PASS |
| First run as before | plain query, record not consulted | `Fetcher:55-67` | PASS |
| Query texts | unchanged, but for the `LIMIT` in one state | `Builder:109-122` | PASS |
| No address or text in logs | dates only | `BW:445`, `:447` | PASS |

## Requirement Scope Coverage

| Document | Scope | Covered | Gap |
|----------|-------|---------|-----|
| BUG-031, items 4, 5, 6, 8, 10 and the rest of 7 | this story | yes | none; 11 and 12 are U-085's |
| REQ-MODERNIZATION-020, AC-10, 12, 15 to 18, 21 | look-back, record, Reset, restore | yes | the requirement does not yet describe overlaps: note C-11 |
| REQ-MODERNIZATION-020, AC-9, AC-11 | nothing that waits is lost | not beside a raise by six hours or more (rulings 91, 162) | note C-11 says so |
| REQ-MODERNIZATION-015, AC-13 | count rule | yes | none |
| DES-MODERNIZATION-014, D14 | reading of the log line, query, raise | the code is ahead of the text | C-1 to C-10 |

## My Runs

**Seven Gradle runs,** one at a time. No refusal by a repository and no lock-file failure in any of them; no repeat was needed. After them one `./gradlew --version`, which builds nothing.

| Run | Time | Result |
|-----|------|--------|
| Gate: `clean :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport` | 3 min 19 s | `exit=0`; 104 classes, **1017 tests, 0 failures, 0 errors, 2 skipped**; the 22 new cases all passed |
| M-G1, M-G9, M-G19, M-G20 (22 tests each) | 46 to 49 s each | `exit=1`, as expected |
| QA-1 (207 tests) | 79 s | `exit=1`, detected |
| QA-3 (207 tests) | 81 s | `exit=0`, **not detected** |

Coverage from my gate, missed of all lines: `BackupItemsFetcher` 0 of 132, `BackupQueryBuilder` 2 of 50, `DataTypePreferences` 13 of 125, `DataTypePreferences$SmsSelection` 0 of 11, `BackupWorker` 16 of 188, `RestoreWorker` 42 of 258. Package `preferences` covers 476 of 574, `activity` 198 of 1008. Every floor held. The whole package table equals `evidence/I6-jacoco-packages.txt`.

## Injection Spot Check

I used my own edit script and my own byte copies, not the developer's script, work folder or copies. Each blob was the plan's while the injection was applied.

| Id | Blob while applied | Failed | Message | Against the plan and the developer's file |
|----|--------------------|--------|---------|-------------------------------------------|
| M-G1 | `bc504c0f…` | `restoreRaise_overlappingBackup` | `watermark after both / expected: 1700007200000 / but was: 1700003600000` | same set, same message |
| M-G9 | `8f6c2d71…` | `resetBetweenWatermarkAndRecord` | `uploads of the backup with the Reset / missing (1): 3` | same set, same message |
| | | `restorePrunes_betweenWatermarkAndRecord_lateSmsUploaded` | `uploads of this backup and the next / missing (1): 4 / unexpected (2): 1, 2` | same |
| M-G19 | `95080bae…` | `forwardQueryThrows_windowCursorClosed` | `window cursor closed / expected to be true` | same set, same message |
| M-G20 | `acfcbe64…` | `lookDuringAWrite_waitsForItsEntry` | `entries seen by a look during the write / expected: 1 / but was: 0` | same set, same message |

No lock test reported that its second thread had not arrived.

**Restores.** After each of the six injections `git hash-object` gave `4c62b6bca1bfde464480518b0ce38ad82790df3c` for `Prefs` and `a48a5138f3e26e44398e86c53e6480af7fbf8372` for `Fetcher`. After the last run all eight blobs are the stated ones, the seven production files are byte-equal to my copies, and nothing else under `app/` differs from HEAD.

## Two Faults of My Own

Each ran with the new class, the four `LateVisibleSms…` classes, `SmsProviderFaultsTest`, `UpgradeSeedLockTest`, `BackupWorker*` and `RestoreWorker*`: 20 classes, 207 tests.

| Id | Fault | Result |
|----|-------|--------|
| QA-1 | `Fetcher:151`: the places kept for SMS above a raise no longer count the late SMS (`first = max`). Beside a raise a backup could then upload more than its limit | **Detected** by `raiseDuringTheSeedQuery_olderSmsIsNotPassedOver` (`uploads of four backups / missing (1): 2`). It is caught through a missing SMS; no test checks directly that the limit holds beside a raise |
| QA-3 | `Fetcher:152`: the stored entries above the watermark are no longer added to `asked` | **Not detected: all 207 pass** |

**F-1 (from QA-3), low, about the tests; the code is right.**
- *What the term does:* it makes the new code take, beside a raise, the same SMS as the code at HEAD when a rejected row above the watermark was recorded before the backup began.
- *Why nothing sees it:* `recordedRowAboveARaise_…` writes that entry during the window query, after `stored` was read, so the term is 0 there. In `limitOne_…` it is 1, but nothing raises the watermark.
- *If the fault were real:* nothing with the owner's settings, because the term is used only with a per-backup limit. With one, a newer SMS would wait while an older one goes first, and a later raise by six hours or more could put it out of reach.
- *The test that would catch it:* limit 1; a row without an address at D + 4 h, already recorded by an earlier backup; SMS at D + 1 h and D + 9 h waiting; a restore at the window query raises to D + 3 h. This backup must upload D + 9 h. With the fault it uploads D + 1 h (derived by hand). U-085 is the natural place.

**Not run, settled by reading.** I had planned a selection that does not end when the fetch throws. `Test:392-396` asserts exactly that, separately for either query, and `:397-399` covers the failed window query. A single writing method that stays silent would show up in `Test:336-353`, where each of the five has its own SMS.

## Failing-First Evidence

- **Start (`I1-red.txt`):** 17 of 22 fail, each for the reason of plan 5.1; the five guards pass.
- **After part 1 (`I2-part1.txt`):** only `logLine_lateSms` still fails; 578 tests of 54 other classes pass.
- **Before any injection (`I3-suite.txt`):** 1017 tests, 0 failures, 2 skipped.
- **A new test that failed under no injection:** none. Fewest: five tests failed under exactly one (`restoreRaise_…`, `resetDuringTheForwardQuery`, `selectionEndsWithTheFetch_…`, `lookDuringAWrite_…`, `forwardQueryThrows_…`).

## The Eleven Runtime Claims

No claim uses an escape hatch. I compared the quoted output with the evidence files.

| # | Claim, shortened | Supported by its probe? |
|---|------------------|-------------------------|
| 1 | A higher watermark committed during the raise stays | Yes; also seen by me (M-G1). One order; the single hold is read |
| 2 | Reset or restore waits for the backup's first reading | Yes; also seen by me (M-G9) |
| 3 | Reset at either query | Yes for this backup. What the *next* backup uploads was seen in green runs only; the log says so |
| 4 | Restore at either query, and at the seed query | Yes, for these points in time |
| 5 | Every entry written meanwhile is heard | Yes. Only the seeding was switched off alone; the log says so |
| 6 | A look waits for a write in progress | Yes; also seen by me (M-G20), the only probe of it. One writer was tried, the restore |
| 7 | A backup is told only while it chooses | Yes for a first run. The other four checks were seen in green runs only; the log says so |
| 8 | Order of upload beside a raise | Yes, for four orders. F-1 names an input they do not cover |
| 9 | Recorded rows take no place of the limit | Yes |
| 10 | The log lines | Yes for the two SMS lines. MMS and call lines were seen in green runs only; the log says so |
| 11 | The window cursor is closed | Yes; also seen by me (M-G19) |

**The figure 1,139,417.** The implementation log cites it once, under "Not claimed", as a model the planner ran outside the build. The story's text for the owner says "cases on a computer, built to provoke losses" and "no forecast for your phone", but not that it was a *model*. Plan 10.4 adds "in a model"; use that text at the close.

## The Six Cases

Traced through the code; nothing here was run on a device. "Recorded" SMS are those already backed up.

| Case | Uploaded | Watermark and record afterwards | Against HEAD |
|------|----------|---------------------------------|--------------|
| **(a)** Restore between the reading of the watermark and of the record | The restore waits, then runs. Late and new SMS once; no recorded, no restored SMS | Watermark: the highest of restore and uploads. Record: the entries of the six hours below it | **Better:** HEAD uploads recorded SMS again and, with a limit, loses the late one. With a limit, kind A stays (accepted, ruling 162) |
| **(b)** Reset at the same point | Late and new SMS, once. The next backup uploads the SMS of the last six hours again | The uploads store a watermark, a record and the marker again, so older SMS are not repeated: the Reset loses part of its effect | **Better for this run:** HEAD uploads everything. HEAD thereby also catches SMS that would be missed; accepted ("Changed on purpose", rulings 119, 149) |
| **(c)** Restore raises after a limited backup has uploaded part of its rows | The rows already chosen, all of them; the order does not change | The watermark keeps the restore's higher date; the log says "stays at". An SMS left over by the limit and six hours or more below is lost | **Same,** and better where HEAD could lower the watermark. One exception: **O-1** |
| **(d)** Manual beside automatic backup | What one uploads before the other has chosen is not repeated. What both had already chosen goes up twice | The highest date uploaded; the entries of both | **Better or same.** Kind D stays, without a limit only together with B or C (accepted) |
| **(e)** First backup after the upgrade seeds while a restore writes | None of the SMS on the phone at the seeding; new ones once | The restore's date; the seeded entries within six hours of it; the marker | **Better:** HEAD uploads seeded SMS again (red test: `[1, 2]`) |
| **(f)** Owner's settings, no limit | see below | | **Better or same,** except kinds B, C and D (accepted) and O-1 |

**O-1, to be confirmed by the orchestrator: a loss outside the exact wording of kind C.**
1. A restore has inserted an SMS dated D + 1 h and read the watermark for its raise.
2. In that instant a backup stores its upload of an SMS dated D + 10 h.
3. An SMS dated D + 2 h becomes visible only after that backup has asked.

At HEAD the restore then overwrites the watermark with D + 1 h, and the next backup finds the SMS by accident. Now the watermark stays at D + 10 h, and the SMS is out of reach. This needs no limit, no broken upload and no second backup, while ruling 162's wording for kind C without a limit asks for (B) or (D) as well. Derived from the code at HEAD and now, not run.

*Why I do not count it as a failure:* AC-1 demands exactly this end value; HEAD kept the SMS only through the defect this story removes; and an SMS that shows up eight hours below the watermark is outside what the look-back promises (ruling 91). The sentence "nothing is lost … if no upload ends early and no SMS becomes visible after a backup has asked" stays true. The list of the four kinds needs half a sentence.

**(f) in plain words: when an SMS can still be missed with no limit per backup**

| Situation | Against HEAD | Said in the story's or the plan's owner text? |
|-----------|--------------|-----------------------------------------------|
| The phone holds an SMS back and shows it six hours or more behind newer, saved ones | same | partly, "held back for about six hours" |
| An SMS is not saved yet and you restore newer messages: it is passed over, also without any overlap | same | yes, "back up before you restore" |
| A restore or second backup writes while a backup picks its SMS, and the upload then breaks off early | can be worse (kind B) | yes |
| The same, and an SMS shows up late while another backup starts | can be worse (kinds C, D) | yes |
| Two SMS with exactly the same time, a second backup, and a broken upload | can be worse | yes |
| O-1 | worse, extremely rare | **no** |
| You press Reset while a backup runs | can be worse (ruling 149) | yes |
| **You restore on a phone before its first backup, or after a Reset:** the phone's own SMS that are not newer than the newest restored one are never uploaded | same | **no** |
| An SMS with a date in the future is saved: later SMS dated six hours or more before it are skipped | same | **no** |
| Two SMS with the same time, sender and text: one is saved | same | **no** |
| The phone's SMS store fails in the middle of reading (U-085), or an SMS is deleted during a very long upload | same | no |

**Are the owner's texts accurate?**
- **The story's present text** misses the unseen automatic backup and treats "until it is done" as proof that everything was saved. Plan 10.4 corrects both.
- **Plan 10.4** is accurate as far as I can check against the code: a Reset does clear SMS, MMS and calls (`Prefs:318-320`). O-1 is a small exception to its "only if all this meets".
- **I recommend one added sentence:** "On a new phone, make a backup before the first restore; otherwise the phone's own older messages are never saved." It is the most likely case of the table, and the advice as worded does not make it clear.
- **Neither text says** that the look-back covers SMS only. An MMS or call that shows up late gets no second look.

## Edge Cases Checked

- **Reset, then a lower raise:** `Math.max` at `Fetcher:141` keeps the run on its own watermark. Correct.
- **Limit filled by late SMS:** no forward query is sent (`Fetcher:137`), and the null cursor is handled. Correct.
- **Rows chosen out of date order beside a raise:** `LateVisibleSmsCursor` maps positions, so any order works. Its comment "ascending date order" is no longer exact (U-085, P-13).
- **Exception in either query:** both cursors are closed and the selection ends. Tested.

## Open Items and Hand-Overs

| # | Item | For |
|---|------|-----|
| 1 | Repeat the plan's "After the commit" commands (AC-8 to AC-11, IC-2) on the commit | orchestrator |
| 2 | **The twelve corrections, one change record after the commit.** I applied them in memory, in the plan's order, outside the repository: each old text stands exactly once now and at its turn. Start blobs `24f280d0…`, `12b5ce37…`; end blobs `d8200810caae61c0563e762175de6df87bcf38ab` and `498d1450b4795fbf1b8ade6fe9432e59a4c09f5b`, as the plan states. U-082's H-1 and H-2 are among them. **The second blob holds only while `<date>` is a placeholder:** with the real date the requirement gets another one | change record |
| 3 | Replace the owner's text by plan 10.4, with the added sentence recommended above | story U-084, at the close |
| 4 | O-1: confirm, and widen the wording of kind C | orchestrator |
| 5 | F-1: the missing test | U-085 |
| 6 | **What stays of BUG-031:** items 11 and 12; a read error in the seed's rows; the marker after a failed seeding; the first-run marker without the lock; the converter on a real binary cell; comments `RW:459` ("The watermark raise below is unchanged", untrue now), `LateVisibleSmsCursor.java:13-14` and the one in `LateVisibleSmsOverlapAndGuardsTest`. BUG-031 stays open until then | U-085 |
| 7 | **Start blobs for U-085:** its file names `Fetcher` `a48a5138…` but not `Prefs` `4c62b6bca1bfde464480518b0ce38ad82790df3c`; add it. U-086 is built first and may change neither | U-085 |
| 8 | **For U-086:** `BW` starts at `30479589…`. `otherBackupsUploadAndPrune_…` and `twoBackupsChooseAtOnce_bothHear` start a second backup inside the first and would hang under its lock; M-G11, M-G12 and M-G14 must be shown again after the rewrite | U-086 |
| 9 | "There were no items to backup" after every backup | BUG-045 |
| 10 | Nothing on the screen shows a running automatic backup or one that could not read the SMS | BUG-032, item 4 |
| 11 | **The owner's open question:** a restore beside a running automatic backup that nothing on the screen shows (SC-14) | owner, with U-086 |
| 12 | A restore before the first backup leaves the phone's own SMS unsaved (plan section 10, row 14) | owner; U-085, SC-4 |
| 13 | An SMS dated in the future raises the watermark past later ones. Known and stated as not guaranteed in REQ-MODERNIZATION-020 (also in BUG-021); only the owner's texts are silent on it | for the owner's information |
| 14 | A row skipped when an SMS is deleted during a long upload | a bug of its own (U-085, SC-6) |

## What I Did Not Verify

- Anything on a device (AC-13), and two real workers on WorkManager's own threads.
- That the lock is held once and not twice, that `close()` and the writing methods hold it, and that no deadlock is possible: read, not observed.
- The planner's model and its figures.
- The other 24 of the developer's 28 injections: read in the evidence, not repeated.
- The six cases and O-1 as a whole: traced by reading; the points the tests force are covered by the gate.
- The two reviews of the same day: they appeared while I worked, and I did not read them.
- That nothing in the repository but this file is changed by me holds for the sources. `app/build` still holds classes compiled from my last injection (QA-3), so the next build must recompile. `sprint-plan.md` changed during my session, not by me.
