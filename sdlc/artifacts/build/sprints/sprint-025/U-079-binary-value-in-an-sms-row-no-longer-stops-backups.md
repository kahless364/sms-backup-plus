---
type: story
status: done
sprint: '025'
artifact_type: user-story
priority: medium
complexity: low
parallel_eligible: false
iteration: 1
requirements: []
design_docs: []
integration_contracts: []
dependencies:
  - U-074
change_records: []
related_items:
  - BUG-031
  - BUG-021
  - U-070
  - U-071
  - U-075
  - REQ-MODERNIZATION-015
  - REQ-MODERNIZATION-020
  - CR-016
platforms: []
tags:
  - sms-backup
  - look-back
  - blob
  - robustness
  - regression
  - duplicate-prevention
gate_additions: []
id: U-079
title: An SMS row with a binary value in its address or body no longer stops every backup; the row is backed up once with the text "[BLOB]", as before story U-070
pipeline: ''
domain: modernization
requirement_source: bug:BUG-031
updated_at: '2026-12-23T01:30:00.348Z'
resolution: done
updated_date: 2026-12-23
---

# U-079: An SMS Row With a Binary Value in Its Address or Body No Longer Stops Every Backup; the Row Is Backed Up Once With the Text "[BLOB]", as Before Story U-070

## Story
As the owner of this private, unpublished SMS Backup+ build (its only user),
I want one SMS row whose address or body holds a binary value to be backed up once with the text "[BLOB]" in place of that value,
So that a single damaged row can no longer stop the backup of all my SMS, MMS and calls until I happen to find and delete it.

Source: bug BUG-031, **item 1 only** (`sdlc/artifacts/stories/BUG-031-late-visible-sms-robustness-findings-of-the-u-070-reviews.md`: "Item 1", the orchestrator's note under "Acceptance Criteria", answer Q-4, and "Suggested Approach", Item 1). It is a regression of story U-070 (commit `20035bfb`): very rare, severe on an affected phone. Placement and split: decision appendix Record 28, rulings 92 and 94. Those rulings are binding and are not re-decided here.

**What the fix is, in one paragraph.** The backup recognises an SMS it has already handled by a key made from the row's date, address and body. The code that reads these three columns from the provider's cursor (`preferences/SmsBackupWindow.java:107-115`) has no protection against a binary value (a BLOB). The code that converts the row for upload has one: it catches `SQLiteException` and uses the text `[BLOB]` (`mail/MessageConverter.java:223-234`). The fix gives the first the same protection with the same text. Every place that throws goes through that one method, so one `catch` covers them all, and `BackupWorker.kt` needs no edit.

**Why the key must hold the text `[BLOB]`.** After an upload the key is made from the converted row (`preferences/DataTypePreferences.java:115-118`), which already contains `[BLOB]`. On the next run the key is made from the cursor. Only if both hold the same text is the row recognised and not uploaded again. It also means that a phone that is already stuck recovers at its next backup, without a reset: the entry stored by the earlier upload matches.

**Out of scope** (one line each; none is an acceptance criterion):
- Item 2: a failed provider query taken for "no SMS". Second fix story for BUG-031.
- Item 3: cursors left open, and the unneeded read of the backlog. Second fix story.
- Item 4: the restore's raise of the watermark outside the lock. Second fix story.
- Item 5: an interrupted first restore on a phone without a watermark. Stays a documented limitation (ruling 89).
- Item 6: untrue comments and the misleading "watermark advanced" log line. Second fix story.
- Item 7: the smaller observations, including the other gaps of the fixtures (code review I-6). Second fix story, where the bug assigns them.
- Item 8: a restore during a backup with a per-run limit. Second fix story.
- Any change to queries, the six-hour look-back, the watermark, the record's format or its keys for normal rows, scheduling, or MMS and call-log handling.
- An SMS whose **date** is binary being uploaded again by every backup. Older than U-070 (BUG-031, "Observations outside this bug"); see AC-6.

BUG-031 stays open when this story is done; it closes with the second story.

## Acceptance Criteria

**Terms.** `<start>` is the commit this story starts from; `<end>` is its last commit. Line references are at commit `806b0f99`, read with `git show 806b0f99:<path>`. Short names: `Window` = `preferences/SmsBackupWindow.java`, `Prefs` = `preferences/DataTypePreferences.java`, `Fetcher` = `service/BackupItemsFetcher.java`, `BW` = `service/BackupWorker.kt`, all under `app/src/main/java/com/zegoggles/smssync/`. A **binary row** is an SMS row whose address or body throws `SQLiteException` when read with `getString`. A **rejected row** is one the converter returns nothing for. D is the fixtures' base date.

**Red** = the test fails on the unchanged code at `<start>` because the `SQLiteException` of the test cursor leaves `Window:112`. For a test through `doWork` this shows as `Result.failure` whose failure reason is that exception's message (`BW:168-170`). **Guard** = the test passes at `<start>` and must still pass at `<end>`.

### A. Behaviour

- [ ] AC-1 (the fetch, on a later run; **red**, one case for the body and one for the address): Given SMS backup, MMS backup and call-log backup on, no per-run limit, and a first backup that uploaded a normal SMS, then the binary row, then a normal SMS (three dates in that order, minutes apart), when a second backup runs with one new normal SMS, one new MMS and one new call waiting, then it returns success and uploads exactly those three. A third backup with nothing new returns success and makes no transport call. Over the three runs the binary row is uploaded exactly once, with `[BLOB]` as its body (body case) or address (address case), and every normal row exactly once with its own text. At `<start>` the second run fails at `Fetcher:91`, before any upload, and uploads nothing of any kind.
- [ ] AC-2 (the recording of a rejected row; **red**, four cases): Given a rejected binary row, followed in date order by a normal SMS, and an MMS and a call waiting in the same run, when the backup runs, then it returns success, uploads the normal SMS, the MMS and the call once each, does not upload the rejected row, and records it as examined; the next backup, with nothing new, makes no transport call. At `<start>` the run fails in `Prefs:137`, called from `BW:367`, after the fetch and before the normal SMS is uploaded.

  | Case | Row | Run |
  |------|-----|-----|
  | body, first run | empty address, binary body | no watermark stored |
  | body, later run | the same | a first backup has set the watermark and the marker |
  | address, first run | type SENT, binary address, contact group set | no watermark stored |
  | address, later run | the same | a first backup has set the watermark and the marker |

  The address cases need a contact group and a sent row: the query lets every sent row through (`service/BackupQueryBuilder.java:159-163`), and the converter then rejects an address that is not in the group (`mail/MessageGenerator.java:88-89`). Without a group, a binary address is `[BLOB]`, which is not empty, so the row is uploaded. In these two cases the normal SMS, the MMS and the call belong to a contact in the group.
- [ ] AC-3 (the other ways into the same method; **red**, one test each, with one row with a binary body and one with a binary address):
  - (a) *First backup after an upgrade* (`Fetcher:77`, `:166`): a stored watermark, no marker, both rows within six hours below the watermark. The backup succeeds and uploads neither row, as for every SMS already on the phone at the upgrade (REQ-MODERNIZATION-020 AC-18); a new SMS is uploaded.
  - (b) *Skip* (`Fetcher:153`, `:166`): both rows within six hours below the newest SMS. Skip succeeds; the next backup uploads only an SMS that arrived after it.
  - (c) *Rows above the watermark while the record holds an entry above it* (`Fetcher:126`; set up with a rejected normal row, as `LateVisibleSmsOverlapAndGuardsTest.kt:257-271` does): both rows are uploaded exactly once over the next two runs.
  - (d) *Rows that become visible late* (`Fetcher:91`, `:110`): both rows, hidden and then released within the six hours, are uploaded exactly once over the next two runs. This is the case in which the converter reads the row through the merged cursor (`service/LateVisibleSmsCursor.java`).
- [ ] AC-4 (the fetch, on a first run; **guard**, one case for the body and one for the address): Given no stored watermark, when the first backup runs with a binary row between two normal rows, then it succeeds and uploads all three once, the binary value as `[BLOB]`. This passes at `<start>`, because without a watermark the fetch makes no key (`Fetcher:51-57`); on a first run only a rejected row stops the backup (AC-2).
- [ ] AC-5 (the key), at `SmsBackupWindow.entryOf(Cursor)`:
  - (a) **Guard, pinned:** for a normal row dated 1700000000000 with address `+15550100001` and body `hello` the key is `1700000000000:d6a72b9c218f03eb`; with address and body both null it is `1700000000000:3706ccdcb316cbe4`. These are the values `SmsBackupWindowTest.kt:47-48` already pins for the text form, here asserted for the cursor form.
  - (b) **Red:** with the same date, a binary body and address `+15550100001` give `1700000000000:34fff912efb1ceac`; a binary address and body `hello` give `1700000000000:405f39e6f69b5545`. In both cases the key equals `entryOf(Map)` for the map the converter builds, which holds `[BLOB]` in that column. (Both values were computed for this story by a script that also reproduces the two values under (a).)
- [ ] AC-6 (the date column; **red**): Given a row whose date throws `SQLiteException`, then `entryOf(Cursor)` returns null and does not throw. Nothing of its own is needed for this: the guarded reader returns `[BLOB]`, which is not a number, and `Window:85-89` then returns null, meaning "no key, not recorded". Such a row is treated as it was before U-070.
- [ ] AC-7 (only this exception is absorbed; **guard**): Given a cursor that throws `IllegalStateException` when the body is read, then `entryOf(Cursor)` lets it through. The converter does not absorb it either (`mail/MessageConverter.java:230`).

### B. Tests and proof

- [ ] AC-8 (the fixture): A new test file, working name `app/src/test/java/com/zegoggles/smssync/service/SmsBinaryColumnFixtures.kt`, provides what U-070's fixtures do not model, namely a column that throws when it is read as text. A `MatrixCursor` turns a byte array into a text and does not throw, so storing a byte array would let a test pass on the defective code.
  - `LateVisibleSmsFixtures.kt` is not edited, and its `ProviderDouble` (`:101`) and `LateSmsHarness` (`:399`) are final Kotlin classes that cannot be subclassed. The new provider therefore **wraps** a `ProviderDouble`: it passes every call on, and copies the query's result into a cursor that throws a given exception from `getString` for marked cells (row id and column). For a marked cell that cursor also answers `isNull` with false and `getType` with `FIELD_TYPE_BLOB`. It is registered over the harness's own provider with `registerProvider` (`:390`).
  - It does not extend `CursorWrapper`, which Robolectric replaces (`service/LateVisibleSmsCursor.java:16-18`).
  - For the MMS of AC-1 and AC-2 it also answers the address and part queries of one MMS (`mail/MmsSupport.java:93`, `:157`), which `ProviderDouble` does not serve.
  - Its class comment says what it still does not model: cursor-window paging, and SQLite's own ordering of a binary date.
  - The file does not take the name `SmsProviderFaults.kt`, which the bug reserves for the second fix story.
- [ ] AC-9 (failing first): The tests are written and run before the production edit. Each red test fails for the reason defined under **Red**, not on a compile error or an error of the fixture; each guard passes. The output is kept in the story's evidence folder, and the implementation log lists every test with its label.
- [ ] AC-10 (each new test detects something): Each injection below is applied alone and recorded in `mutation-log.md` by the protocol of story U-070's plan, section I8: hash of the changed file recorded first, a write-ahead `APPLYING` line with the expected failing set, one edit, one targeted run, restore from the saved copy, hash and `git status --porcelain -- app/src/main` checked, a `restored` line. No injection is present at a gate, a review or a commit. The plan derives the complete failing set of each row beforehand. Met when every injection is detected and every new test fails under at least one.

  | Id | Injection (one change) | Must fail at least |
  |----|------------------------|--------------------|
  | M-B1 | `Window`: remove the new `catch` | every red test |
  | M-B2 | `Window`: return null instead of `[BLOB]` | AC-1 (row uploaded again), AC-5 (b) |
  | M-B3 | `Window`: guard the body only | the address cases |
  | M-B4 | `Window`: guard the address only | the body cases |
  | M-B5 | `Window`: catch `RuntimeException` | AC-7 |
  | M-B6 | `Window`: return `[BLOB]` for a null column too | AC-5 (a) |
  | M-B7 | `MessageConverter.java:233`: another text than `[BLOB]` | AC-4 |

- [ ] AC-11 (nothing else breaks): Story U-070's 50 tests and the six tests of `LateVisibleSmsOverlapAndGuardsTest.kt` pass unedited. `git diff --name-status <start> <end> -- app/src/test` lists added files only.
- [ ] AC-12 (story U-074's mutation targets keep their text): At `<start>` and at `<end>`, each of these three lines occurs exactly once in `BackupWorker.kt`, counted as whole lines with their indentation (`git show <commit>:app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt | grep -c -x -F -- '<line>'` prints `1`). At `806b0f99` they are at the lines given.

  | U-070 id | Line | Text (without its indentation) | Indentation |
  |----------|------|--------------------------------|-------------|
  | M-L11 | `:430` | `val confirmedMaxDate: Long = transport.appendMessages(folder, result)` | 8 spaces |
  | M-L20 | `:366` | `if (cursor.type == DataType.SMS) {` | 20 spaces |
  | M-L22 | `:207` | `if (type == DataType.SMS) {` | 16 spaces |

### C. Scope and gates

- [ ] AC-13 (smallest change): `git diff --name-only <start> <end> -- app/src/main` prints exactly `app/src/main/java/com/zegoggles/smssync/preferences/SmsBackupWindow.java`. In that file only the reader inside `entryOf(Cursor)`, the import it needs and comments change. `git diff --name-only <start> <end> -- build.gradle app/build.gradle k9mail-vendored settings.gradle gradle sdlc/artifacts/design sdlc/artifacts/requirements` prints nothing. The fix adds no log line and no preference key.
- [ ] AC-14 (test counts, REQ-MODERNIZATION-015 AC-13 as amended by CR-016): `git grep -h "@Test" <commit> -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"` is recorded at `<start>` with that commit's id and at the end with the story's last commit. The difference equals this story's new tests, each listed by name; tests from other changes are listed separately and not counted. No fixed count is stated here.
- [ ] AC-15 (gate): `./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport` exits 0 at `<start>` and at the end, with 0 failed tests and no more skipped tests than at `<start>`. No coverage floor is lowered and no test is `@Ignore`d.
- [ ] AC-16 (device: none): The QA record says "not run: not reachable without another app". A binary value cannot be put into the emulator's SMS store without a second app that writes to it. No device step replaces it, and it is not reported as passed.

### Integration Criteria

No new production component is created; the scaffold's criteria are restated for that.

- [ ] IC-1 (one reader covers all places): At `<end>`, `git grep -n "SmsBackupWindow.entryOf(" <end> -- app/src/main` shows the calls it shows at `806b0f99`: `Fetcher:91`, `:110`, `:126`, `:166` and `Prefs:137` with a cursor, `Prefs:117` with a map and `Prefs:192` with the values of a restore. A further call with a cursor, added by a story in between, uses the same method and is named in the log.
- [ ] IC-2 (no signature change): The three `entryOf` forms other code calls, and the text form, keep their signatures, so no caller changes. Checked by `:app:assembleDebug` and AC-11.

## Affected Code

Lines are at `806b0f99`. Locate every place by its text; the plan re-anchors at `<start>`.

| File | Current Behavior | Change |
|------|-----------------|--------|
| `app/src/main/java/com/zegoggles/smssync/preferences/SmsBackupWindow.java` (`:107-115`) | Reads date, address and body with `row.getString(index)`, unprotected | Catch `SQLiteException` and return `[BLOB]`, with a comment that the text must be the converter's |
| `app/src/test/java/com/zegoggles/smssync/service/SmsBinaryColumnFixtures.kt` (new, working name) | - | AC-8 |
| `app/src/test/java/com/zegoggles/smssync/service/SmsBinaryColumnTest.kt` (new, working name) | - | AC-1 to AC-7 |

Read, not changed: `BackupItemsFetcher.java`, `DataTypePreferences.java`, `BackupWorker.kt`, `LateVisibleSmsCursor.java`, `MessageConverter.java`.

## Existing Behavior to Preserve

- A normal row's key, byte for byte (AC-5 (a)). A changed key would make every recorded SMS of the last six hours look new and upload it again.
- A null address or body still counts as empty (`Window:90-91`).
- A late-visible SMS is uploaded exactly once; upload first, then save (story U-070, BUG-010).
- The converter's own handling of a binary value, for SMS, MMS and call log (`mail/MessageConverter.java:218-238`).
- A read failure other than `SQLiteException` still ends the run as a failure (AC-7).
- No address or message text in a log line, an exception message or the record.

## Verification Steps

Run Gradle in a shell without `MSYS_NO_PATHCONV`.

1. **Start conditions** (Technical Context). Record `<start>`, the count (AC-14) and the three text counts (AC-12). Run the gate (AC-15).
2. **Failing first (AC-8, AC-9).** Write the fixture and the tests; run the new test class on the unchanged code. Compare each result with its label and check the reason of each failure.
3. **Fix** `SmsBackupWindow.java`. Run the new class and U-070's test classes; all pass (AC-1 to AC-7, AC-11).
4. **Injections (AC-10)**, one at a time. Read `mutation-log.md`: each entry has its write-ahead line, its failing tests and its `restored` line.
5. **End.** Run the gate (AC-15), then the commands of AC-11 to AC-14 and IC-1. Commands that name `<end>` run on the committed state; before the commit the working-tree form is used and stated as such.
6. **Read** the production diff against AC-13, and record AC-16.

## Platform Work Breakdown

| Platform | Scope | Agent |
|----------|-------|-------|
| Android (Java production code; Kotlin tests with Robolectric) | The guard, the fixture, the tests, the injections, the gates | Developer |
| Device | None (AC-16) | - |

## Technical Context

### How the defect works
See BUG-031, "Item 1", points 2 to 5. In short: all types are fetched before anything is uploaded (`service/BulkFetcher.java:25-28`), so an exception in the SMS fetch also stops MMS and call log. The exception is not one that `BW:272-285` handles; it ends the run at `BW:168-170` as a failure without a retry, and the next trigger meets the same row.

### Start conditions
1. **U-074 is done and committed.** Order (ruling 94): sprint 025, after U-074 and before the toolchain story U-071. U-075 and U-074 both edit `BackupWorker.kt` before this story. This story does not edit that file; it only counts lines in it (AC-12), on the text as it stands after U-074. If U-074 is not closed, stop and report.
2. **Committed between stories.** No other story is being built, from this story's start to its commit.
3. **The gate is green at `<start>`**, and `Window:107-115` still reads as described. If not, stop and report.

### Plan obligations (not verified when this story was written)
- **P-1. Does Android really throw, and what?** That `getString` on a binary column throws `SQLiteException` rests on the converter's old guard and its comment (`mail/MessageConverter.java:230-233`; BUG-031, "Not verified" 3), not on platform code. The plan establishes the behaviour and the exact exception type from the SDK sources or from Robolectric's cursor classes in the local caches. If that is not possible offline, it is marked "not verified", and the plan states what the fix assumes: the same exception the converter has caught since 2013. If the sources show another exception type, the plan stops and reports, because the converter would then be affected too.
- **P-2. Could `getType()` be used instead of the exception?** The plan checks what `getType` returns for the cursors involved: the provider's own cursor, `MatrixCursor`, `MergeCursor`, and `LateVisibleSmsCursor`, which passes it on (`:54`). It records the choice with its reason. The default is the `catch`, because it is what the converter does and so treats the same rows alike. The plan also confirms that `isNull` is false for a binary value on these cursors, since `Window:112` asks it first.
- **P-3. The upload of a binary address.** That the converter really produces a message for the address `[BLOB]` was read, not run (`mail/MessageGenerator.java:84-120`; the address is URL-encoded in `mail/PersonRecord.java:83-86`). AC-4 shows it at `<start>`. If that guard fails there, stop and report: the statement that such a row was backed up before U-070 would be wrong for addresses.
- **P-4. Re-anchor** all line references and fixture names at `<start>`.

### Implementation constraints
- **Comparison tool (decision appendix, Record 18):** no agent calls the external programs `diff` or `cmp`; comparisons use `git diff --no-index` or `sha256sum`. Shell activity stays modest. If a tool disappears or a process is killed without a visible reason, stop and report. Nothing is restored from quarantine.
- **Gate runs:** a full gate takes about 9 to 10 minutes and is moved to the background by the harness. The plan handles this as the plans of U-075 and U-074 do: each Gradle call writes its own `exit=` line to its log, the developer waits for the completion notice and starts no second Gradle, and a log without `exit=` is a cut-off run and a stop.
- **Downloads (ruling 81):** a re-download of a dependency that Gradle's verification accepts is not a stop. A verification failure always is.
- **No existing test file is edited**, no dependency changes, no production seam is added for a test. The developer commits nothing.

### Accepted limitation
Two SMS with the same date and address whose bodies are both binary share one key, so if one is recorded and the other becomes visible late, the second is not uploaded (BUG-031, "Suggested Approach", Item 1). Their contents could not be told apart in the backup anyway: both would read `[BLOB]`.

## Supporting Documentation

- Bug: `sdlc/artifacts/stories/BUG-031-late-visible-sms-robustness-findings-of-the-u-070-reviews.md` (Item 1; AC-1, AC-2 and the parts of AC-11 and AC-15 for item 1, which this story replaces; "Placement"; "Not verified" 3).
- Findings, in `sdlc/artifacts/build/sprints/sprint-024/U-070/`: `qa-results.md` F-4, `review-security.md` L3, `review-code.md` I-6; the injection protocol in `plan.md`, section I8.
- Decision appendix `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md`: Record 18 (comparison tool), Record 26 (ruling 81), Record 28 (rulings 89, 92, 94).
- `sdlc/artifacts/build/sprints/sprint-025/U-074/plan.md` (the mutations it re-runs, section 4.8).
- REQ-MODERNIZATION-020 AC-7, AC-13, AC-18 (no SMS twice, Skip, upgrade); REQ-MODERNIZATION-015 AC-13 as amended by CR-016 (count rule). This story changes no requirement.

## Integration Contract References

None. No port, scheduler, preference key or stored format changes.

## Implementation Notes
<!-- Added by agents during build -->

**Orchestrator notes, 2026-12-22 (decision appendix, Record 30, ruling 103; the plan gates of iteration 1).**

- **The accepted limitation, completed.** Because every binary value is read as the same text `[BLOB]`, two rows that share the millisecond and the other field and differ only in their binary content get one key, and the second is not uploaded. That holds for a binary body with the same address and equally for a binary address with the same body; a per-run limit can cause it as well as late visibility. A key made from the binary content itself was considered and rejected: it would never match the entry stored after the upload, so the row would be uploaded on every run. The requirement does not list this loss; it is accepted here as the price of the fix and named in the plan's risks.
- **The plan's scope concerns SC-1 to SC-3** are accepted as the planner recommends.
- **Not in this story:** a binary value in the date column makes Skip fail (older than story U-070; item 9 of BUG-031).

**Plan gates (2026-12-22): plan review PASS and contract verification PASS at iteration 1; the depth check failed on form at iteration 1 and passed after Amendment A1, which plan review re-checked (PASS).** Binding on the developer in addition to the plan's text:

- **Planned figures:** 17 tests (13 fail on the code at the start, 4 are guards), 7 failure injections, 11 Gradle runs, one session. The count rule applies.
- **Start:** the commit that closes story U-074. The plan's anchor check at its first step must report no mismatch; a mismatch is a stop for a re-anchoring amendment.
- **The accepted limitation has one more case** (depth check, re-check): the second of two rows that share a `[BLOB]` key is also not uploaded when the run ends between the two (a failed upload or a stop), because each SMS is recorded on its own. The plan's risk R6 is read with that case added.
- **Downloads:** where the plan's row D14 (a) lists "a download" as a stop, ruling 81 prevails: a re-download that Gradle's verification accepts is not a stop; a verification failure always is.
- **The failing-first run of the new database test:** the developer confirms that its recorded failure shows the database's message about converting a binary value, not another exception of the same type from an earlier line of the test (plan review, observation A1-O-2).

**Build record (2026-12-22; from `sdlc/artifacts/build/sprints/sprint-025/U-079/implementation-log.md`).**

- Start commit `50480439` (the close of story U-074); implementation commit `9d4e48bf`. 864 tests at the start, 881 at the commit (17 added, none changed or deleted). Gate: 881 tests, 0 failures, 0 errors, 2 skipped, as at the start.
- **Failing at the start:** 13 of the 17 new tests, exactly the planned set; the four guards passed. The test on a real binary value in an in-memory database failed with the database's own message ("Unable to convert BLOB to string"), raised at the test's last assertion after the earlier ones had passed.
- **The fix** is the planned one: one production file (`preferences/SmsBackupWindow.java`, +9/-1); the reader catches the database's exception for one cell and returns the text `[BLOB]`; it logs nothing. The new catch is fully covered.
- **All seven failure injections** were detected with exactly the planned failing sets (13, 10, 9, 10, 1, 1, 6). No decision row fired; the lock-file rule was not needed.
- **Coverage:** `preferences` 448/547 (81.9 %; production files alone 424/523); `service` 1152/1316 (87.5 %; production files alone 750/839, 89.4 %, unchanged: the story changes no production file there).
- **Not verified:** the behaviour on a real phone, across a process boundary, with a vendor's SMS provider, or at a test level other than 29. The device check was not run: not reachable without another app (AC-16).
## Review Findings
<!-- Summarized from workspace artifacts -->

**Closed 2026-12-22.**

| Gate | Verdict | Report | Findings |
|------|---------|--------|----------|
| Code review | PASS | `sdlc/artifacts/build/sprints/sprint-025/U-079/review-code.md` | No Critical, High or Medium. Catching the database's exception is right, and the message converter reads the same cell as `[BLOB]`, so key and uploaded message agree. W-1: the database test checks the new reader, not the converter. W-2 (derived, not run): with a per-run limit, several rows that share a key above the watermark can keep later SMS from being selected at all |
| Security review | PASS | `sdlc/artifacts/build/sprints/sprint-025/U-079/review-security.md` | None above information. A crafted row needs write access to the SMS provider, which only the SMS app has; nothing but the constant `[BLOB]` reaches the mail, the headers or the log |
| QA | PASS | `sdlc/artifacts/build/sprints/sprint-025/U-079/qa-results.md` | 15 of 16 acceptance criteria and both integration criteria; AC-16 (device) not applicable as the story words it. QA repeated two injections with the planned failing sets. F-1: the same point as code review W-2. F-2: no test runs the converter on a real binary cell |

**Hand-overs recorded at close (orchestrator; decision appendix, Record 35):**

- **The accepted limitation is wider than stated above when a per-run limit is set** (code review W-2, QA F-1; read from the code, not run): rows that share one key and lie above the watermark are selected and rejected on every run; if they fill the per-run limit, later SMS are never selected. It needs several SMS with the same millisecond, the same other field and binary content, and a per-run limit; it comes from story U-070's selection, not from this fix. Carried as item 10 of BUG-031, for story U-084.
- **A test that runs the message converter on a real binary cell** (code review W-1, QA F-2) goes with the same story.
- **BUG-031 stays open:** its item 1 is fixed by this story; items 2 to 10 are stories U-082 and U-084.

## Notes

- **The bug's test names are not binding here.** BUG-031 proposes the class `SmsRowFaultsTest` and the fixture file `SmsProviderFaults.kt` for the whole bug. This story uses its own files, so that the second fix story can create its fixture without editing one of this story's.
- **Nothing was run for this story.** "Red" and "guard" are derived from the code at `806b0f99`; AC-9 is where they are proved.
