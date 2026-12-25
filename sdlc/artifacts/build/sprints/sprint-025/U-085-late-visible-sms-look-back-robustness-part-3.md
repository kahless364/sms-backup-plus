---
type: story
status: done
sprint: '025'
artifact_type: user-story
priority: medium
complexity: medium
parallel_eligible: true
iteration: 1
requirements:
  - REQ-MODERNIZATION-020
design_docs:
  - DES-MODERNIZATION-014
integration_contracts: []
dependencies:
  - U-081
  - U-082
  - U-084
  - U-086
change_records:
  - CR-022
related_items:
  - BUG-031
  - BUG-010
  - BUG-021
  - BUG-032
  - BUG-038
  - U-070
  - U-073
  - U-079
  - U-083
  - REQ-MODERNIZATION-015
  - REQ-MODERNIZATION-020
  - CR-016
  - DES-MODERNIZATION-014
platforms: []
tags: []
gate_additions: []
id: U-085
title: A read of the phone's SMS that ends early is no longer taken for a complete one, a first backup with a per-run limit always gets going, and the first-run marker no longer overwrites a restore's watermark
pipeline: ''
domain: modernization
requirement_source: bug:BUG-031
updated_at: '2026-12-25T18:16:43.643Z'
resolution: done
updated_date: 2026-12-25
---

# U-085: A Read of the Phone's SMS That Ends Early Is No Longer Taken for a Complete One, a First Backup With a Per-Run Limit Always Gets Going, and the First-Run Marker No Longer Overwrites a Restore's Watermark

## Story
As the owner of this private, unpublished SMS Backup+ build (its only user),
I want a backup and Skip to notice when the phone's message store stops answering halfway, and a first backup to get past SMS it cannot convert,
So that no SMS is passed over or uploaded twice because of an incomplete answer, and backups start whatever the oldest SMS on the phone looks like.

Source: bug BUG-031 (`sdlc/artifacts/stories/BUG-031-late-visible-sms-robustness-findings-of-the-u-070-reviews.md`), what stories U-079, U-082 and U-084 leave of it, by ruling 139 (decision appendix, Record 41), and section 10 of story U-084's plan (`sdlc/artifacts/build/sprints/sprint-025/U-084/plan.md`), which is the brief for this story. **BUG-031 closes with this story** ("When BUG-031 can close").

### Scope, item by item

"P-n" is row n of the table in section 10 of U-084's plan. Short names are under "Terms".

**Taken:**

| Item | Defect in one sentence | Place (HEAD `eb7f778b` / predicted at U-084's end) | Criterion |
|------|------------------------|------------------------------------|-----------|
| BUG-031 item 11; P-1 | If the SMS provider dies between two pages, the seeding takes the rows read so far for all rows | `Fetcher:165` / `:277` | AC-1 (upgrade), AC-2 (Skip) |
| P-3 | The same in Skip's newest-date query would store "no SMS" (-1) | `Fetcher:192` / `:264` | AC-2 |
| BUG-031 item 11; P-2 | The same in the look-back's window rows: a late SMS is not seen, and newer ones raise the watermark past it | `Fetcher:90`, `:109` / `:130`, `:193` | AC-3 |
| Read error in the seed's rows (U-082, C-1); P-4, its seed half | An exception while the seed's rows are read ends the whole backup, or ends Skip without its warning and with the provider's own text in the log | `Fetcher:165-168` / `:277-280` | AC-4 |
| Marker after a failed seeding (U-082, C-5); P-5 | A backup whose seeding fails does not look back, although another backup has seeded meanwhile | not present / `Fetcher:105` | AC-5; see SC-3 |
| BUG-031 item 12; P-6 | A first run with a per-run limit never gets past rows the converter rejects | `Fetcher:51-57`, `BW:371-373` / `Fetcher:54-67`, `BW:368` | AC-6; **needs the ruling SC-1** |
| P-7 | The first-run marker of -1 is checked and written without the record's lock | `BW:270-273` / `BW:266-268` | AC-7 |
| Converter on a real binary cell (rulings 103, 124); P-8 | Nothing proves that the converter gives `[BLOB]` for a real binary cell | `MessageConverter.java:218-238` | AC-8 |
| U-081's test comments (its plan, SC-2); P-9, first three places | Two test files describe the old place of the retry cap | `BackupWorkerIntegrationTest.kt:166`; `RestoreWorkerIntegrationTest.kt:110`, `:115-116` | AC-9 |
| P-10 | "The watermark raise below is unchanged." is untrue after U-084 | `RW:467` / `:459` | AC-9 |
| P-13 | The merged cursor's class comment promises date order in each group | `LateVisibleSmsCursor.java:13-14` | AC-9 |
| P-14, its comment only | The comment of the seeding branch says it runs only after an upgrade | `Fetcher:74-76` / `:91-93` | AC-9; the behaviour is SC-4 |

**Left out, and where each goes:**

| Item | Goes to |
|------|---------|
| BUG-031 items 1; 2, 3, 9 and row I-6 of 7; 4, 5, 6, 8, 10 and the rest of 7 | Stories U-079 (done); U-082; U-084. For item 5 see also SC-1 |
| P-4, its window half: a read error in the first pass over the window rows | Not part of what ruling 139 gave this story, and it changes what a failing backup shows: SC-2 |
| P-9, fourth place: "Robolectric 4.12" in `RestoreWorkerCheckpointTest.kt:55` | BUG-038, item 13, which already lists that line |
| P-11: an SMS skipped or repeated when a result has several pages and a row is deleted or inserted during the upload | **A bug of its own, to be raised:** SC-6 |
| P-12: a running backup that notices a Reset, stores nothing and ends | The owner's decision; a later story: SC-5 |
| P-14, the behaviour: a seeding after a restore counts the phone's own SMS as backed up | The owner's list; best cured by plan section 10.5: SC-4 |
| Plan 10.1 to 10.4 | Hand-overs of U-084 itself (change records, notes) |
| Plan 10.5: a second stored date, "settled up to here" | A later story, if the owner wants it |
| Plan 10.6: backups wait for one another | Story U-086, before this one |
| Two observations of BUG-031 "outside this bug" that no story or bug carries, and one comment U-084 recorded without an addressee | SC-8 |

## Bound Decisions

| Ruling (decision appendix) | What it fixes for this story |
|--------|------------------------------|
| 89 (Record 28) | BUG-031 item 5 is an accepted, documented exception; a first run behaves as before. Its "to reverse it" names a later story that changes the first run: hence SC-1 |
| 91 (Record 28) | The six-hour look-back measured from the watermark, and the per-run limit under overlap, are accepted limits |
| 92 (Record 28) | When the look-back query fails, the run takes no SMS and leaves them to the next run |
| 119 (Record 33) | Backup and restore are not kept apart |
| 124 (Record 35), 139 (Record 41) | The converter test on a real binary cell; this story's content; BUG-031 closes with it |
| 149 (Record 46) | The outcome of a Reset during a running backup is accepted for U-084 |
| **153 (Record 49)** | **The selection rule is frozen.** This story adds no rule to the order of places (AC-12) |
| 157, 162 (Records 52, 53) | U-086 follows U-084. A restore does not take its lock (advice, to be decided there) |

## Acceptance Criteria

**Terms.** `<start>` is the commit this story starts from; `<end>` is its last commit. Short names, under `app/src/main/java/com/zegoggles/smssync/`: `Fetcher` = `service/BackupItemsFetcher.java`, `Prefs` = `preferences/DataTypePreferences.java`, `BW` = `service/BackupWorker.kt`, `RW` = `service/RestoreWorker.kt`. The plan locates every place by its text: U-086 moves lines of `BW` that no plan has predicted yet.

"The record" is the stored list of SMS already backed up; "the marker" is the preference that says the record is complete; "the watermark" is the SMS watermark; D is the fixtures' base date. *Seed query*, *window query*, *forward query* and *newest-date query* are the SMS queries as story U-082 names them. A **rejected** SMS is one the message converter returns nothing for: no address, or outside the chosen contact group (`mail/MessageGenerator.java:86`, `:89`).

**A read ends early** when the cursor's move to a next row answers false although fewer rows were read than `getCount()` announced. Rows are counted, not record entries: a row without a key (a date that is not a number) counts as read.

**Skip warning** = story U-082's: exactly one `Log.WARN` line with tag `SMSBackup+` that begins `BackupItemsFetcher: Skip not done`, with the query's name and at most an exception's class name.

**Red** = the test fails at `<start>` for the reason given. **Guard** = it passes at `<start>` and must still pass at `<end>`. All labels are derived from U-084's predicted end text, not run.

### A. Reads that end early (items 11, P-1 to P-5)

- [ ] AC-1 (the seeding after an upgrade; **red**: the marker is written with two entries, and the other three SMS are uploaded): Given a stored watermark D without a marker, five SMS within six hours below D and one above it, when the seed query's cursor announces five rows and gives two, then the run succeeds, uploads exactly the SMS above D, writes no marker, and logs one `Log.WARN` line that begins `BackupItemsFetcher: this backup does not look back`. The next run, with a complete seed, writes the marker and uploads nothing. Test `shortSeed_upgrade`.
  - **Guard** `seedRowWithoutKey_isNotAShortRead`: a complete seed in which one row has no key still writes the marker, and none of the seeded SMS is uploaded.
- [ ] AC-2 (Skip; **red**: Skip reports success): In both cases Skip returns `Result.Failure`, the Skip warning is written, and the watermark, the record and the marker are unchanged.
  - (a) The seed query announces five rows and gives two. Today the watermark is set and three of the skipped SMS are uploaded by the next backup. Test `shortSeed_skip`.
  - (b) The newest-date query announces one row and `moveToFirst()` answers false. Today -1 is stored, so the next backup uploads every SMS. Test `shortNewest_skip`. U-082's guard `emptyPhone_skip` (no SMS, count 0: success and -1) stays green.
- [ ] AC-3 (the look-back's window; **red**: the new SMS is uploaded and the late one never is): Given watermark D with a marker, a recorded SMS at D minus 5 h 30 min, a late SMS at D minus 5 h, a new SMS at D plus 2 h, and an MMS and a call waiting, when the window cursor ends early after its first row, then the run succeeds, uploads the MMS and the call but no SMS, leaves the watermark at D, closes every cursor it has opened, and logs one `Log.WARN` line that begins `BackupItemsFetcher: SMS are left to the next backup`. The next run, with a complete window, uploads the late SMS and the new one once each. Two tests, one per pass over the rows: `shortWindow_firstPass`, `shortWindow_secondPass` (the first pass is complete there).
- [ ] AC-4 (a read error in the seed's rows): Given a seed cursor that throws `SQLiteException` from a move, and in a second case `IllegalStateException` from the read of a cell, with a sender and a text in the exception's message:
  - Upgrade: the outcome is that of AC-1. **Red:** the run fails, and nothing is uploaded. Tests `seedReadError_upgrade_move`, `seedReadError_upgrade_cell`.
  - Skip: the outcome is that of AC-2. **Red** for the Skip warning and for the log: today the failure comes without the warning, and the exception's text is in the log and in the failure reason. Tests `seedReadError_skip_move`, `seedReadError_skip_cell`.
  - In every case neither the log nor the failure reason holds the sender or the text.
  - Story U-082's `lateException_window` passes unedited: an `IllegalStateException` in the *second* pass over the window rows still leaves the fetch, and the first pass still reads each text once. Read errors in the window rows keep today's outcome (SC-2).
- [ ] AC-5 (the marker after a failed seeding; **red**: the released SMS is not among the rows of this fetch): Given a stored watermark D without a marker and a hidden SMS at D minus 1 h, when, during the seed query, another writer seeds the record with its marker, the hidden SMS is released and the seed query then gives no cursor, then the same fetch returns the released SMS once. The test calls `getItemsForDataType` directly and writes the seed through a second `DataTypePreferences`: a second backup inside the first would wait for ever for U-086's lock. Test `failedSeed_markerWrittenMeanwhile_looksBack`. *Stays unless SC-3 is ruled otherwise.*

### B. The first run (items 12 and P-7)

- [ ] AC-6 (**only if SC-1 is answered (a) or (b)**; **red**: no backup ever uploads anything): Given no watermark, a per-run limit of 1, a rejected SMS (no address) at D and a normal one at D plus 1 min, when two backups run, then the second uploads the normal SMS, and a third makes no transport call. With two rejected SMS before the normal one, the third backup uploads it. Tests `firstRun_limitOne_rejectedRowFirst_laterSmsUploaded`, `firstRun_limitOne_twoRejectedRows_laterSmsUploaded`.
  - **Guards** (existing, unedited): `ac15_firstRun_sendsOnlyTodaysQuery_andUploadsEverySmsOnce` and `ac15_recordOnlyWritesKeepTheFirstRun_emptyFirstRunWritesTheSentinel` (`LateVisibleSmsBackupTest.kt:288`, `:305`).
  - **If (b) is ruled**, new test `firstRun_rejectedRowIsTriedAgain`: a row that was rejected because of the contact group is uploaded by the next first-run backup after the group is set to everybody. (Guard: that is today's outcome.)
  - If SC-1 is answered (c), this criterion is replaced by a comment at the first-run query that states the limitation, checked under AC-9.
- [ ] AC-7 (the first-run marker; **red**: the watermark ends at -1 and the next backup uploads the restored SMS): Given a phone without SMS and without any watermark, when a backup has found nothing and has checked that this is a first run, and a restore on a second thread then inserts one SMS dated D and raises the watermark before the backup writes its marker, then the watermark ends at D and the next backup uploads nothing. The check and the write of the SMS and MMS markers are one step under the record's lock. The test waits for the second thread for a bounded time only, as `restoreRaise_overlappingBackup` of story U-084 does. Test `firstRunMarker_overlappingRestore`.

### C. The converter and the comments (items P-8 to P-10, P-13, P-14)

- [ ] AC-8 (**guard**, ruling 124): Given a row from an in-memory SQLite database whose body, and in a second test whose address, is a binary value, when the app's `MessageConverter` converts it as an SMS, then the converted row holds `[BLOB]` for that column, and `SmsBackupWindow.entryOf` gives the same entry for the converted row and for the cursor. Tests `converter_realBinaryBody`, `converter_realBinaryAddress`.
- [ ] AC-9 (comments, checked by reading; the reviewer ticks each row; only comment lines change for these rows):

  | Place at HEAD | Present text | What must be true of the new text |
  |-------|--------------|-----------------------------------|
  | `LateVisibleSmsCursor.java:13-14` | "each group in the provider's ascending date order" | The rows of each group are in the order the fetch chose, normally the provider's date order; beside a raise of the watermark the forward group has two parts |
  | `RW:467` | "The watermark raise below is unchanged." | The watermark is raised below, after the insert |
  | `BackupWorkerIntegrationTest.kt:166` | "INV-3 backoff cap in doWork (covers the cap-exceeded early-return branch)" | The cap is applied where a run asks for a retry (story U-081) |
  | `RestoreWorkerIntegrationTest.kt:110` | "INV-3 backoff cap — doWork early-exit branch" | The same |
  | `RestoreWorkerIntegrationTest.kt:115-116` | "returns [Result.failure] with reason "backoff_cap_exceeded" before calling any transport methods." | The failure is returned instead of the retry the run asked for; nothing is said about transport calls |
  | `Fetcher:74-76` | "Upgrade (REQ-MODERNIZATION-020 AC-18): a watermark from the version before U-070 and no record." | A watermark without a marker also arises when a restore has raised the watermark on a phone that had none; the phone's own SMS of those six hours then count as backed up (SC-4) |
  | `Fetcher`, the comment U-084 adds at the first-run query (plan, E-5) | "Without a watermark the record is not consulted (BUG-031, item 5)." and its two reasons | True after the ruling on SC-1 |

### D. Proof, scope and gates

- [ ] AC-10 (failing first): The tests are written and run before the production edit, in new files (working names `SmsShortReadTest.kt`, `SmsFirstRunTest.kt`, and a fixture file with the cursor described here), under `app/src/test/java/com/zegoggles/smssync/service/`. The new cursor keeps its `getCount()`, and from a chosen row and a chosen pass on its move answers false or throws. Each red test fails for the reason in its criterion, not on a compile or fixture error; each guard passes. The output is kept in the story's evidence folder, and the implementation log lists every test with its label.
- [ ] AC-11 (each new test detects something): Each injection below is applied alone by the protocol of story U-070's plan, section I8 (hash first, a write-ahead `APPLYING` line with the expected failing set, one edit, one targeted run, restore from the saved copy, hash and `git status --porcelain -- app/src/main` checked, a `restored` line), and recorded in `mutation-log.md`. No injection is present at a gate, a review or a commit. The plan derives the complete failing set of each row beforehand. Met when every injection is detected and every new test fails under at least one.

  | Id | Injection (one change) | Must fail at least |
  |----|------------------------|--------------------|
  | M-H1 | the count check of the seed rows is removed | AC-1, AC-2 (a) |
  | M-H2 | entries are compared with the count instead of rows | AC-1, the guard |
  | M-H3 | `moveToFirst()` false counts as "no SMS" whatever the count | AC-2 (b) |
  | M-H4 | the count check of the first window pass is removed | AC-3, first pass |
  | M-H5 | the count check of the second window pass is removed | AC-3, second pass |
  | M-H6 | `SQLiteException` from a move of the seed rows is let through | AC-4, `_move` |
  | M-H7 | `IllegalStateException` from the seed rows is let through | AC-4, `_cell` |
  | M-H8 | the look-back stays off after a failed seeding | AC-5 |
  | M-H9 | the first-run query keeps its `LIMIT` | AC-6 |
  | M-H10 | under (b) only: the recorded rows are dropped in a first run | AC-6, `firstRun_rejectedRowIsTriedAgain` |
  | M-H11 | the marker's check stands outside the lock | AC-7 |
  | M-H12 | the converter uses another text for a binary value | AC-8 |

- [ ] AC-12 (nothing else changes):
  - Every existing test passes, and none is edited except the comment lines of AC-9: `git diff --name-status <start> <end> -- app/src/test` lists added files and, as `M`, only `BackupWorkerIntegrationTest.kt` and `RestoreWorkerIntegrationTest.kt`.
  - `git diff --name-only <start> <end> -- app/src/main` lists exactly `Fetcher`, `Prefs`, `BW`, `RW` and `service/LateVisibleSmsCursor.java`; in the last two only comment lines change. `git diff --name-only <start> <end> -- build.gradle app/build.gradle k9mail-vendored settings.gradle gradle sdlc/artifacts/design sdlc/artifacts/requirements` prints nothing. There is no new preference key.
  - **The frozen selection rule (ruling 153).** The reviewer checks three things. (1) `git show <commit>:<Fetcher path> | sed -n '/ chooseBesideARaise(@NonNull/,/^    }$/p' | sha256sum` gives the same hash at `<start>` and `<end>`, over more than ten lines. (2) Each statement that assigns `lateBefore`, `lateStored`, `remaining`, `raised`, `recordedAbove`, `first` or `asked`, and each condition in `selectRows` that takes or passes over a row, is the same text at both commits. (3) What is new in the look-back only ends the choice (no SMS in this run) or switches the look-back on (AC-5).
- [ ] AC-13 (counts, gate, device):
  - **Counts** (REQ-MODERNIZATION-015 AC-13 as amended by CR-016): `git grep -h "@Test" <commit> -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"` is recorded at `<start>` with that commit's id and at the end with the story's last commit. The difference equals this story's new tests, each listed by name; tests from other changes are listed separately. No fixed count is stated here.
  - **Gate:** `./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport` exits 0 at `<start>` and at the end, with 0 failed tests and no more skipped tests than at `<start>`. The end gate runs every test named in AC-1 to AC-8 and AC-14. No coverage floor is lowered and no test is `@Ignore`d.
  - **Device: none.** The QA record says "not run: not reachable": neither a provider that dies between two pages nor the overlap of AC-7 can be produced on purpose. No device step replaces it, and it is not reported as passed.

### E. The first upload and the record (the product owner's decision PO-AB)

- [ ] AC-14 (PO-AB, 2026-12-24, decision appendix, Record 93; REQ-MODERNIZATION-020 AC-17 as changed by CR-022; **red**: a rejected SMS that the first uploading run has not reached is never uploaded): When a backup stores the first SMS watermark above 0, with a limit per backup or without, the look-back record forgets every entry dated at or above it, except that of the uploaded SMS. So an SMS that was rejected before that upload and no longer is, because the contact group was widened before the backup that makes it began, is uploaded once, by that backup or the ones after it, also if that backup stops at its limit or its upload fails after some SMS. An ordinary first backup without a limit uploads the same SMS in the same order as before. By what the record forgets, a restored SMS is uploaded again at most once, and only the one SMS of a restore that was cut off, or is at work, between an insert and its raise of the watermark (rulings 89, 176 and 202).
  - **Red:** `groupWidened_recordedSmsBehindTheStop_uploaded` (the run stops at its limit) and `groupWidened_uploadStopsAfterTheFirstSms_theOthersUploaded` (no limit; the upload stops; one of the others has the date of the uploaded SMS).
  - **Guards:** `firstRun_withoutALimit_everySmsOnce_rejectedOnesStayRecorded` (the ordinary first backup), `laterUpload_recordedSmsAboveIt_notLookedAtAgain` (only the first watermark does it), `cutOffRestore_restoredSmsUploadedOnceMoreAtMost`, `restoreBesideTheFirstUpload_onlyTheSmsInFlightUploadedOnceMore`. All six are in `SmsFirstRunTest`.
  - **Injections,** by the protocol of AC-11, with the complete failing sets in the plan:

  | Id | Injection (one change) | Must fail at least |
  |----|------------------------|--------------------|
  | M-H25 | the record forgets nothing | both `groupWidened_…` |
  | M-H26 | only entries above the first watermark go, not those of its date | `groupWidened_uploadStops…` |
  | M-H27 | the record forgets at every upload | `laterUpload_…`, `restoreBeside…` |
  | M-H28 | the whole record goes at the first watermark | `firstRun_withoutALimit_…` |
  | M-H29 | the record forgets after the uploaded SMS has been added | `cutOffRestore_…`, `restoreBeside…`, `firstRun_withoutALimit_…`, `laterUpload_…`, both `groupWidened_…` |

### Integration Criteria

- [ ] IC-1 (no signature that an existing caller or test uses changes): New methods stand beside the old ones. `getItemsForDataType`, `skipSms`, `seedSmsBackupRecord`, `getMostRecentTimestamp` and `Preferences.isFirstBackup` keep signature and result. Checked by `:app:assembleDebug` and AC-12.
- [ ] IC-2 (the first-run marker has one way in, and the worker uses it): `git grep -n "setMaxSyncedDate(DataType\." <end> -- app/src/main` prints nothing, and `BW` calls the new `Prefs` method in the "nothing to backup" branch.
- [ ] IC-3 (every loop over SMS rows has an answer to an early end): The implementation log lists each loop and each `moveTo…` over provider rows in `Fetcher`, with what an early end does there. Seed, newest date (Skip) and both window passes report it. The forward rows, in the ordinary loop and in `chooseBesideARaise`, need no check, and the log says why: a row not read is dated no earlier than those read, so it waits above the watermark for the next backup.
- [ ] IC-4 (BUG-031 is complete): The implementation log holds the list of "When BUG-031 can close", each line with its evidence.

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java` (HEAD `:45-58`, `:71-138`, `:150-173`) | An early end counts as the end; the first-run query keeps its `LIMIT` | AC-1 to AC-6; two comments |
| `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java` (new method beside `clearLastSyncData`, HEAD `:225`) | - | Check and write of the first-run marker under the lock (AC-7); in the write after an upload, what the first watermark makes the record forget (AC-14) |
| `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` (HEAD `:269-273`) | Checks, then writes -1 twice, without the lock | Calls the new method |
| `app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt` (HEAD `:467`), `service/LateVisibleSmsCursor.java` (HEAD `:13-14`) | Untrue comments | Comment lines only |
| `app/src/test/java/com/zegoggles/smssync/service/BackupWorkerIntegrationTest.kt` (HEAD `:166`), `RestoreWorkerIntegrationTest.kt` (HEAD `:110`, `:115-116`) | Untrue comments | Comment lines only |
| New test files under `app/src/test/java/com/zegoggles/smssync/service/` (AC-10) | - | AC-1 to AC-8, AC-14 |

Read, not changed: `service/BackupQueryBuilder.java`, `service/BulkFetcher.java`, `mail/MessageConverter.java`, `preferences/SmsBackupWindow.java`, and U-082's `SmsProviderFaults.kt`, whose `answer` accepts any cursor (U-082's plan, F-1).

## Existing Behavior to Preserve

- Everything stories U-070, U-082, U-084 and U-086 deliver: a late SMS is uploaded exactly once, oldest first; recorded rows do not count against the limit; the order beside a raise; failed queries; closed cursors; one backup at a time.
- The six-hour look-back, the record's format, the key of a row and the text `[BLOB]`.
- The per-run limit still means "at most this many SMS uploaded per run"; SC-1 (b) names its one exception.
- "At most twice": no SMS is uploaded more often than stories U-070 and U-084 state for overlapping operations.
- Upload first, then save (BUG-010).
- A first run without a limit, and one with a limit as long as the record holds no entry, select their SMS as before (REQ-MODERNIZATION-020 AC-17, as changed by CR-022). New for every first run is what the first upload makes the record forget (the product owner's decision PO-AB; the same criterion). An empty phone gets the -1 marker for SMS and MMS.
- MMS and call log: queries, watermarks, Skip and paths. The one line touched is the MMS half of the first-run marker (AC-7), with the same value.
- A failed forward, MMS or call-log query counts as "nothing found". The number of queries is unchanged when nothing fails.
- No address or message text in a log line, an exception message, a failure reason or a preference.

**Changed on purpose** (not a regression):

| Moment | Until now | After this story |
|--------|-----------|------------------|
| The message store dies while the window rows are read | New SMS are uploaded, a late one can be lost | No SMS in this run; the next one catches up |
| It dies, or a row cannot be read, during the seeding after an upgrade | Half a record is written as complete, or the whole run fails | No marker; the SMS above the watermark are uploaded; the next run seeds |
| The same during Skip | Success with half a record, or a failure without the warning | A failure with the warning, nothing changed |

## Verification Steps

Run Gradle in a shell without `MSYS_NO_PATHCONV`.

1. **Start conditions** (Technical Context). Record `<start>`, the count and the hash of AC-12. Run the gate (AC-13).
2. **Failing first (AC-10).** Write the fixture and the tests; run the new classes on the unchanged code. Compare each result with its label and read the reason of each failure.
3. **Fix** in two parts, with a green run after each: reads (AC-1 to AC-5), then the first run and the comments (AC-6, AC-7, AC-9).
4. **Regression (AC-12).** Run the test classes of stories U-070, U-079, U-082, U-084 and U-086, `BackupItemsFetcherTest`, `BackupQueryBuilderTest`, `BulkFetcherTest`, `BackupCursorsTest`, `MessageConverterTest`, `PreferencesTest`, the `BackupWorker…` and the `RestoreWorker…` classes.
5. **Injections (AC-11)**, one at a time. Read `mutation-log.md`: each entry has its write-ahead line, its failing tests and its `restored` line.
6. **End.** Gate, then the commands of AC-12, AC-13 and IC-2. Commands that name `<end>` run on the committed state; before the commit the working-tree form is used and stated as such.
7. **Read** the production diff against AC-9 and AC-12, write the lists of IC-3 and IC-4, and record the device line of AC-13.

## Platform Work Breakdown

| Platform | Scope | Agent |
|----------|-------|-------|
| Android (Java and Kotlin production code; Kotlin tests with Robolectric) | The fixes, the fixture, the tests, the injections, the gates | Developer |
| Rulings on SC-1 to SC-9; the new bug (SC-6); CR-022 on REQ-MODERNIZATION-020 (Part 1 before the start, the close-out edits after the commit); closing BUG-031 | Orchestrator, with the owner where stated | Orchestrator |
| Device | None (AC-13) | - |

## Technical Context

### Facts established (read for this story)

Repository code at `eb7f778b` with `git show`; platform code in the SDK 36 sources. The predicted text of `Fetcher` was rebuilt in memory from the edits in the plans of U-082 and U-084; its blob is `a48a5138…`, as U-084's plan states, and the predicted line numbers of `Fetcher` above were read there.

1. **The count survives the provider's death.** `BulkCursorToCursorAdaptor.getCount()` returns the number the provider sent with the cursor; only `requery()` changes it. `onMove` answers false when the remote call fails, and `AbstractCursor.moveToPosition` then sets the position to -1 and answers false, as at the end of the rows. The wrapper `ContentResolver` puts around it passes `getCount()` on (`CursorWrapper`; `CrossProcessCursorWrapper` does not override it). U-084's plan had marked this last point as recalled.
2. **What the count check does not see:** a row deleted between two pages. `SQLiteCursor` keeps its first count and fills a further window by running the query again. That is SC-6.
3. **A failed seeding already has its reactions** at the predicted text: `QueryFailedException` leads to no marker and no look-back (`Fetcher:101-106`), to "no SMS" for the window (`:117-122`), and to the Skip warning (`:249-253`). AC-1 to AC-4 add causes, not reactions.
4. **The first run** (`Fetcher:51-57`): without a watermark above 0 the query has its `LIMIT` and the record is not consulted. A rejected row is recorded (`BW:371-373`), but nothing reads that. The state also exists after the -1 marker, because -1 is not above 0.
5. **While SMS stall this way, MMS and calls stall too:** `BulkFetcher.java:29-33` subtracts the rows the SMS query returned from the limit and stops at 0, and SMS come first (`mail/DataType.java:16-18`). Neither BUG-031 nor the plan names this.
6. **The default is no per-run limit** (`preferences/Defaults.java:23`, -1), and the owner's settings have none (U-084's text "For the owner, in short"). Item 12 cannot occur with them.
7. **The -1 marker** (`BW:270-273`): `Preferences.isFirstBackup()` looks for any of the three watermarks (`Preferences.java:220-227`); then two separate commits write -1. Neither holds `SMS_RECORD_LOCK` (`Prefs:86`).

### Inferred (derived from what was read, not run)

- AC-1's three SMS are uploaded already in the *same* run at `<start>`: after the incomplete seeding its window query returns them, and the record does not hold them. U-084's plan says "later"; the harm is the same.
- AC-7's harm needs the raise to be the last one of the restore. A further restored row raises the watermark again.
- In AC-3 the late SMS is lost and not only delayed: the new one lifts the watermark to D plus 2 h, seven hours above it.

### What story U-086 (a lock around a backup run) changes here

| Item | With the lock in place |
|------|------------------------|
| AC-5, marker after a failed seeding | **Moot in the app** if the lock covers backups and Skip as the brief says (plan 10.6): only a backup's upload, a backup's seeding and Skip write the marker (`Prefs:126`, `:160`, `:178`), and none can run beside a backup. SC-3 |
| AC-7, the -1 marker | The backup-against-backup half is moot. The restore half remains if a restore does not take the lock (ruling 162). If U-086 decides that it does, the red test cannot be produced through the two workers: stop for an amendment |
| AC-1 to AC-4, AC-6, AC-8, AC-9 | Unaffected |
| Tests | No test of this story starts a backup inside another through `doWork`; it would wait for ever |

### Start conditions (each with a stop rule)

1. **SC-1 is ruled before the plan is written.** Without the ruling AC-6 cannot be planned. The other concerns have a default that holds if nobody rules.
2. **Stories U-081, U-082, U-083, U-084 and U-086 are done and committed.** If one is not closed, stop and report.
3. **The place of every item is confirmed at the start.** The plan lists each place of "Taken" with its text at `<start>`, found once. `Fetcher`'s blob is `a48a5138…`, or the difference is explained by U-086 or by what a toolchain story records as forced. If an item's text is missing or its defect is gone, stop for a re-anchoring amendment; do not adapt silently.
4. **U-086's answer to "does a restore take the lock" is read** and AC-7 is confirmed against it (table above).
5. **No other story is being built** from this story's start to its commit, and the gate is green at `<start>`. If not, stop and report.

### Plan obligations (open when this story was written)

- **P-A.** Derive each red result by hand on the text at `<start>`.
- **P-B.** For AC-7, name the read after which the second thread starts. `isFirstBackup()` asks `contains` for each watermark, the call log's last, so a preferences wrapper can start it there. Show that the test fails on the unlocked code in every run.
- **P-C.** For AC-3's second pass, show that both cursors are closed when the run takes no SMS.
- **P-D.** Say which injections of U-082 (M-F1, M-F2, M-F5, M-F8) and of U-084 (M-G11, M-G16 to M-G18) anchor in lines this story changes, and re-run those.
- **P-E.** Under SC-1 (a) or (b): show that nothing in the look-back path changes, and what the shared limit leaves for MMS and calls in the run that sends no `LIMIT`.

### Implementation constraints

- No agent calls the external programs `diff` or `cmp`; comparisons use `git diff --no-index` or `sha256sum` (decision appendix, Record 18). Scratch work stays outside the repository behind a guard (ruling 116). A re-download that Gradle's verification accepts is not a stop; a verification failure always is (ruling 81).
- No dependency changes, and no production seam is added only for a test. The developer commits nothing.

### When BUG-031 can close

All of these are true, each with its evidence in the implementation log (IC-4):
1. U-079, U-082, U-084 and this story are done.
2. Items 1 to 12 each have a story and a criterion, or a ruling that names them a documented limitation: item 5 by ruling 89; item 12 only if SC-1 is answered (c).
3. The three hand-overs of ruling 139 are met: AC-4, AC-8, and AC-5 or the ruling on SC-3.
4. What the bug or section 10 named and this story leaves out has a home: the bug of SC-6 is raised, and SC-2, SC-4, SC-5 and SC-8 are ruled.

## Scope Concerns (raised, not decided)

| # | Question | Options | Recommendation | Who rules |
|---|----------|---------|----------------|-----------|
| **SC-1** | **Item 12: may the first run change?** Ruling 89 and REQ-MODERNIZATION-020 AC-17 keep it as it was | **(a)** As above a watermark: once the record holds an entry, no `LIMIT`; recorded rows are skipped; stop at the limit. Also ends item 5's duplicate. Price: a phone whose only SMS are rejected counts as "nothing to back up" and gets the -1 marker; and an SMS rejected because of the contact group is not tried again when the owner widens the group before the first upload, so it is lost until a Reset. **(b)** Once the record holds an entry, no `LIMIT`; recorded rows are tried again but do not count against the limit. Price: they are converted in every run until the first upload; if the group was widened, a run can upload more than the limit; item 5 stays as ruled. **(c)** Leave it as a documented limitation | **(b).** It keeps more of today's first run and loses nothing. The owner's own settings have no limit, so (c) is defensible | Orchestrator; the owner for (a), which can leave an SMS out |
| SC-2 | A read error in the *first pass* over the window rows (P-4): also "SMS are left to the next backup"? | (a) Leave it: the whole run fails, as today. (b) Take it: MMS and calls go on. But a row that can never be read then keeps SMS backup standing still while every run reports success | (a). A visible failure is better than a silent standstill as long as failed look-backs are not shown (BUG-032, item 4) | Orchestrator; the owner for (b) |
| SC-3 | AC-5 repairs a state that U-086's lock makes unreachable. Ruling 139 gives the item to this story, so it stands | (a) Keep: one line and one test. (b) Drop as moot, once U-086 is built and its lock covers Skip and all backups | (b), if U-086 is built as its brief says: otherwise the line guards nothing and still needs its test | Orchestrator |
| SC-4 | P-14: after a restore on a phone without a watermark, the next backup counts the phone's own SMS of the six hours below as backed up although nobody backed them up. Older ones lie below the watermark anyway | (a) State it in the comment (AC-9) and on the owner's list. (b) Treat the rows the restore did not record as late: cures the six hours only, and adds a rule beside the frozen one. (c) The second stored date of plan 10.5: cures both, needs a requirement change | (a) now, (c) if the owner wants 10.5. Until then: back up before restoring | Owner |
| SC-5 | P-12: shall a running backup that notices a Reset store nothing and end? | (a) Leave as accepted by ruling 149. (b) A story of its own: the Reset has its full effect, for one duplicate of the upload in flight. To be answered there: a restore that goes on after the Reset | (b), not here: it changes what Reset does, and it is no item of BUG-031 | Owner |
| SC-6 | P-11: during an upload of several pages, a deleted SMS makes the next one be skipped, an inserted one makes one be uploaded twice | (a) A bug of its own. (b) An item of this story | (a). It is older than U-070, also concerns MMS and calls, is not seen by the count check and needs another cure (remember the last row's date and id, or read positions first). Inside BUG-031 it would keep that bug open. Read in the SDK source, not run | Orchestrator raises the bug |
| SC-7 | Size (Estimation Guidance) | (a) One story. (b) Split: part 1 = AC-1 to AC-5 and the seeding comment (`Fetcher` only); part 2 = AC-6 to AC-8 and the other comments. Each part with AC-10 to AC-13; BUG-031 closes with part 2 | (a), in two sessions with that line as the stopping point. (b) if the plan counts more than two sessions | Orchestrator |
| SC-8 | Three leftovers without a home: Skip for MMS and calls stores -1 when the newest-date query fails (BUG-031, "Observations outside this bug"); an SMS with a binary date is uploaded by every backup (the same); the comment "the one whose entry was pruned may be: accepted limitation" (`LateVisibleSmsOverlapAndGuardsTest.kt:138-139`) describes a case that U-084 ends (its plan, P-1) | (a) The first two into the new bug of SC-6 or one beside it; the comment to U-086, which edits that file. (b) Accept them as they are | (a) | Orchestrator |
| SC-9 | Place in the sprint. Ruling 119 puts U-081 to U-084 before U-073; for U-085 no ruling was found | (a) After U-086, before U-073. (b) After U-073 | (a): U-073 changes libraries under the same classes, and the plan's texts are predicted without it | Orchestrator |

## Not Verified

1. Nothing was run for this story: no Gradle, no test, no device. "Red" and "guard" are derived; AC-10 is where they are proved.
2. Story U-086 was an empty scaffold when this was written. What is said about its lock rests on rulings 157 and 162 and on section 10.6 of U-084's plan.
3. The predicted places in `BW` and `RW` are U-084's plan's own figures; they were not rebuilt.
4. That the SMS provider of a phone ever dies between two pages, or answers `moveToFirst()` with false while announcing a row. The plan calls the second practically excluded.
5. Which exception the platform raises for a row that a further window no longer holds (recalled: `IllegalStateException`).
6. The rejection of rows as the cause of a stall was seen in U-084's planner's simulation, not on Robolectric or a phone.

## Estimation Guidance

- **Tests:** 17 new ones if SC-1 is answered (b) and AC-5 stays (13 red, 4 guards); one less under (a), three less under (c).
- **Injections:** 12, plus the re-runs of P-D. **Gradle runs:** about 18 to 20 without the re-runs: two gates, one red run, two green runs, one regression run, one run per injection. U-084's plan gives about 11 tests, 9 injections and 18 to 20 runs for its own, smaller list.
- **Two developer sessions.** Safe places to stop: after the green run of the first part, and before the first injection.
- **Complexity medium:** each change is a few lines; the fixture, the overlap of AC-7 and the proofs are the larger part. The plan's figures govern.

## Supporting Documentation

- Bug: `sdlc/artifacts/stories/BUG-031-late-visible-sms-robustness-findings-of-the-u-070-reviews.md` (items 5, 11, 12; "Where the items go"; "Observations outside this bug").
- `sdlc/artifacts/build/sprints/sprint-025/U-084/plan.md`: section 10 (the brief), 10.5, 10.6, 2.2, 2.3, 2.5, and the edits of section 3; story `sdlc/artifacts/build/sprints/sprint-025/U-084-late-visible-sms-look-back-robustness-part-2.md` (notes on rulings 124, 135, 139, 149, 153).
- `sdlc/artifacts/build/sprints/sprint-025/U-082/plan.md` (Amendment A1, rows S-1, C-1, C-5; 2.1 "A short read"; 2.5; F-1) and story `sdlc/artifacts/build/sprints/sprint-025/U-082-late-visible-sms-look-back-robustness.md`.
- `sdlc/artifacts/build/sprints/sprint-025/U-081/plan.md` (scope concern SC-2; edit E-9).
- `sdlc/artifacts/build/sprints/sprint-024/U-070/plan.md` (section I8, the injection protocol).
- `app/src/test/java/com/zegoggles/smssync/service/SmsBinaryColumnTest.kt:281` (story U-079's database test, the model for AC-8).
- Decision appendix `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md`: rulings 81, 89, 91, 92, 103, 116, 119, 124, 135, 139, 149, 153, 157, 162.
- REQ-MODERNIZATION-020 AC-1, AC-7, AC-12, AC-13, AC-15 to AC-18, AC-20 to AC-22; REQ-MODERNIZATION-015 AC-13 as amended by CR-016. **This story edits no requirement.** SC-1 is answered (b) (ruling 197): CR-022 changes AC-17 and the sentences that go with it before this story's start; its close-out edits follow after this story's commit. DES-MODERNIZATION-014, D14, reads the look-back's log lines; this story adds none and changes none of their beginnings.

## Integration Contract References

None. No port, scheduler, preference key or stored format changes.

## Implementation Notes
<!-- Added by agents during build -->

**Handed over by story U-082 at its close (2026-12-24; decision appendix, Record 69). To be planned with this story:**

1. **Tests that read the two backup warnings** of `BackupItemsFetcher` (the lines at `:88` and `:101` after U-082; the second is the only trace of a failed look-back query): no test of U-082 reads them (code review W-2).
2. **A test that sends a `SecurityException` through an SMS query** (code review W-3): a wider catch in the strict query would go unnoticed today.
3. **The row case of Skip** (this story's AC-4): when the seed query answers and a row of it cannot be read, Skip fails and changes nothing, but writes no Skip warning, and the provider's exception text reaches the log and the failure reason. U-082's log claims only the failed query (its claim was narrowed after the code review, W-1).
4. Since ruling 139 this story carries the three items U-082's first notes gave to U-084 (a provider that dies between two pages of rows; a read error during the seed's rows; looking for the marker again after a failed seeding).

**Handed over by story U-084 at its close (2026-12-24; decision appendix, Record 71). To be planned with this story:**

1. **Start blobs:** `service/BackupItemsFetcher.java` `a48a5138f3e26e44398e86c53e6480af7fbf8372` and `preferences/DataTypePreferences.java` `4c62b6bca1bfde464480518b0ce38ad82790df3c` (U-084's end blobs); `service/BackupWorker.kt` is `30479589add1695a439adfcf3de5407beefe9b6f` and `service/RestoreWorker.kt` `f5b9c5e5c2a7f12dc30c51dba15560a86c653d09`. The regression set names `SmsRecordOverlapTest` (22 tests) beside U-082's two classes.
2. **One test this story adds** (U-084 QA, F-1): the count of rows above the watermark at `BackupItemsFetcher.java:152` (`+ countAbove(stored, watermark)`); dropped, all tests pass. It matters only with a limit per backup.
3. **The account-disconnect case belongs to this story's SC-5** (security review of U-084, S-3): a backup that is still uploading when the mail account is disconnected (or Reset is pressed) stores the watermark again; a new mailbox then never gets the older SMS. Also in BUG-033.
4. **What stays of BUG-031 after U-084:** items 11 and 12 and the three leftovers ruling 139 moved here. The first-run marker (`BackupWorker.kt:267`) is the one caller that can still lower the SMS watermark by accident (code review of U-084); U-084 excluded it by its scope.
5. **This story's plan gets the refresh U-082's and U-084's got** before its build: the start state, the newer session rules, every runtime claim with a probe, a search for existing tests the change turns red with a whole-suite run before the injections, and a checking tool that judges every class that ran.

**Orchestrator note, 2026-12-24 (decision appendix, Record 73): scope concern SC-6 is settled as its option (a).** The case of P-11 (during an upload of several pages a deleted message makes the next one be skipped, an inserted one makes one be uploaded twice) is raised as a bug of its own, **BUG-047**. It is not an item of this story, and BUG-031 can be closed with this story. Of SC-8's three leftovers, the first two (Skip for MMS and calls stores -1 when the newest-date query fails; an SMS with a binary date is uploaded by every backup) are parked with BUG-047 (its AC-7); the comment at `LateVisibleSmsOverlapAndGuardsTest.kt:138-139` goes to story U-086, which edits that file, or to BUG-047's AC-7 if U-086 does not take it. REQ-MODERNIZATION-020's note of 2026-12-24 (change record CR-019) names SC-6 and SC-4 as open scope concerns of this story: when SC-4 is ruled, that sentence of the requirement is due for a correction.

**Orchestrator note, 2026-12-24 (story U-086 closed, commit `4f1d4fae`; decision appendix, Record 80): hand-overs from U-086, for this story's plan refresh.**

- **Start state.** Since U-086 one lock for the process (`service/BackupTurn.kt`) stands around the work of a backup run, taken once in `BackupWorker.doWork()` (`BackupWorker.kt` is now blob `d01ac664…`; this story's line references into it have moved). Two backups can no longer read, choose and upload at the same time; a restore, a Reset and a Skip still can beside a backup. Every case of this story that speaks of "another backup" beside a backup is to be read again against that. 1049 tests, 0 failures, 2 skipped.
- **A test must not start a backup inside another backup's callbacks on the same thread:** it would wait for a turn that its own caller holds. U-086 rewrote the five places that did (`LateVisibleSmsOverlapAndGuardsTest` twice, `SmsProviderFaultsTest`, `SmsRecordOverlapTest` twice) and offers fixtures for held and waiting runs (`BackupTurnFixtures.kt`: the gate, `arrive`, `arriveAndWait`, `bounded`, `TurnBench`; the bench fails a passing test that leaves the turn taken).
- **Code review of U-086, C-2:** older tests that run `doWork()` in a bare `runBlocking` (for example through `LateSmsHarness.backup`) have no time limit; if production code ever kept the turn, the ordinary gate would hang without naming a test. Give them a limit (`withTimeout` in the harness, or a limit for the test task in the build, which is a build change and needs its own ruling).
- **Code review of U-086, O-1 and plan review N-1:** the comment above the class `LateVisibleSmsOverlapAndGuardsTest` (`:27-32`) still says its overlap tests run "on one thread" and "at most twice", and one test's name (`:96`) still says `InsideTheFirst` and `atMostTwice`; since U-086 the first backup has a thread of its own and the upload happens once.
- **Code review of U-086, O-2:** comments in `BackupItemsFetcher.java` (`:78`, `:96`, `:147`) and `DataTypePreferences.java` (`:244`) still name an overlapping backup as a cause; only a restore, a Reset or a Skip can overlap now.
- **Story U-084's two test gaps** (its hand-over to this story) were not taken in U-086 (ruling 184, SC-8) and are still this story's.
- **Coverage figures from U-086 on:** package `preferences` 481 or 476 of 574; `activity` 295 or 294 of 1016 with the ruled ten lines; `service` 1474 of 1645.

**Orchestrator note, 2026-12-24 (BUG-045 closed, commit `0f6934be`; decision appendix, Record 83): hand-overs from BUG-045, for this story's plan refresh.**

- **Start state:** 1058 tests, 0 failures, 2 skipped. BUG-045 changed `activity/MainViewModel.kt` only (the finished states of a backup and a restore now carry the counts the workers return) and added `FinishedRunScreenTest.kt`; it touched no file of this story.
- **Coverage, to be judged by named lines and never by one figure:** package `activity` reads 390 to 420 covered lines of 1023. Thirty lines are covered or not by timing since BUG-045's tests bind the status row through running states (`MainViewModel.kt` 259, 269, 276, 277, 304-310, 312, 317-320; `StatusPreference.java` 201-208, 339-342, 402, 403; the ten lines of BUG-039, item 4, are among the older ones). A start check that finds a figure inside the range, with every missed line of those two files inside the named sets, is right; a difference inside the sets is noise and never a stop. `preferences` 481 or 476 of 574; `service` 1474 of 1645.
- **A new high bug record beside this story's subject: BUG-051** (a message the mail server refuses is counted as backed up and the watermark moves past it). It concerns the upload's confirmation, not the look-back; if the product owner places it before this story, this story's start blobs and line references are read again after it.

**Orchestrator note, 2026-12-24 (BUG-051 closed, commit `2098f2e0`; decision appendix, Record 89): hand-overs from BUG-051, for this story's plan refresh.**

- **Start state:** 1073 tests, 0 failures, 2 skipped. BUG-051 changed no file of this story: `service/BackupWorker.kt` and the look-back are as BUG-045 left them. It changed the vendored `ImapFolder.appendMessages` (a final reply to `APPEND` that is not `OK` now throws) and added `RefusedAppendTest.kt` and `ScriptedImapServer.kt`.
- **What that means for this story's cases:** an upload that the server refuses now reaches the worker as a `MailException`, exactly like a lost connection: the watermark, the look-back record and the count do not move for that message. A case of this story that assumed "an upload that returns is stored" is unchanged; a case about "what the record holds after a failed upload" now also covers a refusal.
- **Coverage:** package `mail.transport` reads 314 of 357, of which 70 lines are the tests' scripted server (BUG-039, item 10: the coverage tasks count test helpers whose names do not contain "Test"; a new fixture of this story is counted the same way unless its name does). `activity` 390 to 420 of 1023 by the named set; `preferences` 481 or 476 of 574; `service` 1474 of 1645; `mail` 600 of 746.
- **After this story comes BUG-049, then the follow-up of BUG-051** (a refused message holds back only its own kind; the reason on the screen; a notification): both work in `BackupWorker.kt`.

**Orchestrator note, 2026-12-24 (rulings 197 to 203; the product owner's decisions PO-Z, PO-AA and PO-AB; decision appendix, Records 90 and 92 to 95): the plan is written and gated.** At the first round the depth check passed and the plan review and the contract verification failed (an approved requirement had to change before the build; one failure injection's expected result was wrong); no reviewer found a fault in the planned code or tests. Change record CR-022 changed REQ-MODERNIZATION-020 (first part, commit `4b0d298e`); the plan was amended three times; at the second round all three gates passed. Binding on the developer in addition to the plan's text:

- **Planned size:** `BackupItemsFetcher.java` (a read of the phone's SMS that ends early is not taken for a complete one: rows read are counted against rows announced; the first run with a limit per backup; the condition of AC-5; comments), `DataTypePreferences.java` (the first-run marker is checked and written under the record's lock; the cure of AC-14), `BackupWorker.kt` (three lines added, five removed), comments in two further files. 33 new tests (17 fail first, 16 guards); the test harness gets a time limit of 60 s; two overlap tests are renamed and one now asks for "uploaded once"; 29 failure injections and ten re-runs of injections of stories U-082 and U-084; 44 Gradle runs in two sessions (16 and 28); 1073 tests at the start, 1106 at the end.
- **Scope concerns of this story, ruled (ruling 197; the owner for SC-4 and SC-5):** SC-1 option (b); SC-2 option (a); SC-3: AC-5 is kept; SC-4 (PO-Z): the six hours after a restore on a phone that has never backed up are stated and the advice stands: back up before you restore; SC-5 (PO-AA): a Reset during a running backup stays as it is; SC-7: one story, two sessions; SC-8: the leftovers get a bug record at the close, and the dated comments, a test's name and a time limit for older tests are taken here; story U-084's two test gaps are taken here.
- **The plan's scope concerns, ruled (rulings 198 and 200):** AC-5 is built with one more condition than this story's text, because the story's line alone would upload older SMS again when Skip's date is later than the run's watermark; a phone with at least as many rejected SMS as the limit and no other SMS still backs up neither MMS nor calls (a stated limit); if a restore writes the first watermark, SMS rejected earlier and dated above it keep their entry (a stated limit; a bug record at the close).
- **AC-14, the cure (PO-AB).** The reason of ruling 197 ("nothing is lost by it") was wrong: with a limit and a contact group, SMS rejected earlier could be passed over for good once the group was widened before the first upload. The owner decided that it is cured here if sound. The plan's cure (when a backup stores the first SMS watermark above 0, the record forgets every entry dated at or above it, except the uploaded SMS's own) was found sound by all three gates; two independent models of first-backup histories lost and doubled no SMS with it. Its price: one restored SMS can be uploaded once more when a restore is cut off, or is at work, between an insert and its raise of the watermark (rulings 89, 176 and 202).
- **Accepted with the standing advice, and gathered in one bug record at the close (rulings 199, 201 and 203):** a restore that runs while a first backup builds its query; a restore that overtakes a first backup which has not uploaded yet; a restore that raises the watermark after a seeding that failed. Each is older than this story and unchanged by it.
- **Not verified before the build:** none of the 33 tests has run on Robolectric; the group tests use the real converter and contact lookup for the first time in the red run; one half of the cure's condition (`watermark > 0`) has no test and no injection, and the log says so. A test that does not behave as planned stops the build; no test is adjusted.
- **At the close (the orchestrator's steps, plan section 10):** close-out edit Z-4 of CR-022 is corrected before the close-out script runs (ruling 203); two wording points of the requirement are corrected with the close-out; one code comment in `DataTypePreferences.java` names a restore that "was cut off" but not one still at work (noted, left so that the reviewed blobs stand).

**Orchestrator note at the close (2026-12-25).** Built in three developer sessions (45 Gradle runs) on the plan with Amendments A1 to A4; end commit `8e441332`. 33 new tests (17 failed first, 16 guards); 1106 tests, 0 failures, 2 skipped. 40 injection runs: 39 detected; the first run of M-H27 failed exactly its three planned tests but was judged "not as planned" because one expected failure text of the plan's tool was wrong by a space (the assertion library pads "but was :" when it prints a "value of:" line; the planner's model lacked the library that writes that line). **Ruling 204:** the tool's two expected texts were corrected by Amendment A4, no source or test file changed, and M-H27 was run again and detected; the earlier entry stays in the injection log as it happened. Code review, security review and QA: PASS. Device (`U-085/evidence/device-check.txt`): a regression check with "Items per backup" at 100, observed; the criteria themselves cannot be shown on a device. **QA's own gate run executed no test** (every task up to date); the orchestrator ran the gate on the end commit with the test task forced to execute (`U-085/evidence/post-commit-gate.txt`: 1106, 0, 2). **Ruling 205:** QA's session ended in an API error (the model's usage limit) after its report was written; the report is complete, its verdict and its Phase Completion Report are in the file, and it is taken as it stands. **CR-022's close-out** was applied as thirteen edits after a dated addition (ruling 203): the requirement is `88dec72c…`, the design `8c8e9164…`, both `approved`. **AC-13's device line** in the QA table ("not run: not reachable") is the developer's; the orchestrator's check is the record named above. Raised at this close: BUG-054 (a restore beside or just before a first backup: rulings 199 to 203) and BUG-055 (leftovers of the reads). BUG-031 is closed (ruling 206). Record 96.

## Review Findings
<!-- Summarized from workspace artifacts -->

- **Plan gates** (`U-085/plan-review.md`, `contract-verification.md`, `expert-depth-check.md`): round one: contract verification FAIL and plan review FAIL (the requirement had to change before the build: CR-022; one expected set of an injection was wrong); round two, on Amendments A1 to A3: all three PASS. The depth check's own model (about 16,100 first-backup histories in four settings) found no SMS lost or doubled with the cure.
- **Code review** (`U-085/review-code.md`): PASS, no blocker. W-1 (an `IllegalStateException` from the newest-date row escapes the Skip warning): BUG-055, point 1. W-2 (a limited first run whose rows end early can end in success without a log line): BUG-032, item 4. W-3 (three additions to the log's "only read" list): the log's orchestrator addendum. W-4 (four comment places incomplete, not untrue): BUG-054 and BUG-055, Technical Context. N-1, N-2 (two tests do not assert their own set-up; the order of two assertions): BUG-054, Technical Context. N-3: BUG-055, point 6. N-4: BUG-055, point 7. The half `watermark > 0` of the cure's condition may stay "only read": a missing half costs another look at rejected SMS, never a lost or doubled one.
- **Security review** (`U-085/review-security.md`): PASS; no Critical or High. S-1 (Medium): a store that always announces more rows than it gives would stop SMS backup while each run reports success, and story U-089 as written would not report it: BUG-032, item 4, and U-089's addendum; the plan's answer to R1 is corrected there. S-2 (Low, introduced): one unreadable row stops a limited first backup before it uploads: BUG-055, point 2. S-3 (Low, older): the contact group's read is not checked: BUG-055, point 3. S-4 (Low): the time before the first upload grows with the square of the number of rejected SMS: BUG-055, point 4. I-1: U-088's addendum.
- **QA** (`U-085/qa-results.md`): PASS; 18 of 18 criteria (AC-12's letter with the exception of ruling 197); all 40 injection result files compared with the log by its own script; the correction of Amendment A4 weakens no judgement. F-1 (BUG-031 named a leftover without a home, the cursors of `BulkFetcher`): BUG-055, point 7, raised before BUG-031 closed. F-2 (ruling 204 not in the decision appendix): Record 96. F-3 to F-5 (the lock around the cure is only read; Skip's privacy check never was the assertion that failed; the list of runtime claims leaves out criteria that have probes): recorded here and in BUG-055, Technical Context. F-6: BUG-054. F-7: as above. F-8: done in CR-022's addition of 2026-12-25.
- **Not verified anywhere:** a real phone's or vendor's SMS store; the two models are models, not tests of the app; the cases of BUG-054 were not run on the app.

## Notes

Questions for the orchestrator and the owner are under "Scope Concerns". Only SC-1 blocks the plan.
