---
type: story
status: done
sprint: '024'
artifact_type: user-story
priority: medium
complexity: low
parallel_eligible: false
iteration: 1
requirements: []
design_docs: []
integration_contracts: []
dependencies:
  - U-075
change_records: []
related_items:
  - U-070
  - U-074
  - U-071
  - U-075
  - REQ-MODERNIZATION-020
platforms: []
tags:
  - test-only
  - test-runtime
  - sms-backup-record
gate_additions: []
id: U-080
title: Make the 200-backup record-size test cheaper by giving its backups preferences held in memory, keeping the 200 backups of 50 SMS through the real worker and proving the test still fails without pruning (test code only)
pipeline: ''
domain: modernization
requirement_source: improvement:u-070-slow-record-size-test
updated_at: '2026-12-23T00:03:44.318Z'
resolution: done
updated_date: 2026-12-23
---

# U-080: Run the Record-Size Test on In-Memory Preferences

## Story
As the owner of this private SMS Backup+ build (who has its stories built by repeated full gate runs),
I want the 200-backup record-size test to finish in under a minute and still prove the same bound,
So that every later test run costs less time without weakening what REQ-MODERNIZATION-020 asks for.

Source: story U-070 added `SmsBackupRecordSizeTest` (one case). It takes about five minutes by itself (281.3 s in U-070's QA run), expected to be because each of its 10,000 messages ends in a real, synced preferences-file write (AC-6 confirms this first). The product owner decided on 2026-12-22: "Let the architect make it cheaper" (decision appendix `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md`, Record 26; ruling 83). The approach below is the Solution Architect's advice, given as a consultation on 2026-12-22. It wrote no file, so this story is its record. It is binding.

The requirement stays met as written. REQ-MODERNIZATION-020 AC-23 says: "Evidence: a unit test that runs 200 backups of 50 SMS each, in date order, each group dated more than W after the one before, and asserts that the size after the 200th backup is no larger than after the 2nd." No requirement or design text changes, and there is no change record.

**Not in this story:** any production change; any change to the requirement's figures; any other speed-up (fewer backups or messages, bypassing the worker, Gradle fork settings).

## Acceptance Criteria

Terms. `<start>` is the commit that closes story U-075. `<end>` is this story's last commit. "The test" is `ac20_twoHundredBackupsOfFifty_recordAfterThe200thNoLargerThanAfterThe2nd`. "The record" is the preference `SmsBackupWindow.RECORD_KEY`. "The gate" is `./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport`.

- [ ] AC-1 (in-memory preferences): Given `<end>`, then (a) in `LateVisibleSmsOverlapAndGuardsTest.kt` the class `InMemorySharedPreferences` is `internal`, stays in that file, and its comment names the record-size test as its second user; `git diff <start>..<end>` of that file shows only the declaration and its comment; (b) `SmsBackupRecordSizeTest.kt` creates one `InMemorySharedPreferences`, passes it to every backup as `h.backup(transport, sharedPreferences = memory)`, and reads both the record's entry count and its serialised length from that same object (count through `Preferences(h.context, memory).dataTypePreferences`, length through `memory.getString`). It does not read `h.dataTypePreferences` or the default preferences file. Verified by reading the diff.
- [ ] AC-2 (same scale, real worker): Given `<end>`, then the test still runs 200 backups of 50 SMS each through `BackupWorker.doWork`, in date order, each group starting `W_MS + HOUR` after the one before, and still asserts 10,000 appends and no duplicate `smsId`. Verified by reading the test; it passes in the gate.
- [ ] AC-3 (stricter assertions): Given `<end>`, then the test asserts (a) exactly 50 entries in the record after every one of the 200 backups; (b) after each backup from the 3rd to the 200th, entry count and serialised length no larger than after the 2nd. A failure message names the backup number. Verified by reading the test and by AC-4 and AC-5.
- [ ] AC-4 (still fails without pruning): Given the changed test, when U-070's M-L13 (a) is applied (in `preferences/SmsBackupWindow.java`, `prune`: `if (watermark <= 0) return;` becomes `if (true) return;`), then the test fails at backup 2. Recorded in the mutation log (Verification Steps, step 4).
- [ ] AC-5 (still fails without the upload write's prune): Given the changed test, when the line `SmsBackupWindow.prune(record, watermark);` in `setMaxSyncedDateAfterAppend` of `preferences/DataTypePreferences.java` (`:121`; the identical line at `:175`, in `setSmsWatermarkAndSeed`, stays) is deleted, then the test fails at backup 2, and U-070's B22 (`ac20_pruning_entryWMinus1msBelowKeptAndSuppresses_entryExactlyWBelowRemoved`) fails too. Recorded in the mutation log with the whole set of failing tests.
- [ ] AC-6 (cause measured first): Given `<start>`, before the test is changed, a temporary test class runs a warm-up and then 20 backups of 50 SMS on the real preferences file and 20 on in-memory preferences, and records for each: total time, time inside `commit()`, number of commits. The figures are in Implementation Notes and show whether the file writes are the cause; if they do not, the developer stops and reports to the orchestrator. The temporary class is deleted and is in no commit: `git log --name-only <start>..<end> -- app` lists only the two test files of AC-8.
- [ ] AC-7 (time): Given `<end>`, then the test's `time` in `app/build/test-results/testDebugUnitTest/TEST-com.zegoggles.smssync.service.SmsBackupRecordSizeTest.xml` is 60 s or less. Implementation Notes record that figure before and after, and the whole gate's duration before and after, from runs in which the test task executed (not UP-TO-DATE or FROM-CACHE). **Stop condition:** if the changed test takes more than 60 s, stop and report to the orchestrator before anything else is tried (the fallback would change the requirement's wording and needs a change record, which is outside this story).
- [ ] AC-8 (nothing else changes): Given `<end>`, then `git diff --name-only <start>..<end> -- . ':!sdlc'` lists exactly `app/src/test/java/com/zegoggles/smssync/service/SmsBackupRecordSizeTest.kt` and `.../service/LateVisibleSmsOverlapAndGuardsTest.kt`. So no production file and no build file changes, no coverage floor moves, and `LateVisibleSmsFixtures.kt` is byte-identical.
- [ ] AC-9 (test count and gate): Given `<start>` and `<end>`, then `git grep -h "@Test" <commit> -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"` prints the same number at both, and the gate exits 0 at both with 0 failures and no higher skipped count. All other U-070 tests, the six follow-up tests included, pass unedited. The real file's write path stays covered by the U-070 worker tests that keep using it, for example `LateVisibleSmsBackupTest.ac20_pruning_entryWMinus1msBelowKeptAndSuppresses_entryExactlyWBelowRemoved` and `LateVisibleSmsRegressionTest.ac1_lateVisibleSms_isUploadedOnceByTheNextBackup`.

**Expected, not a defect:** U-070's M-L13 (b) (pruning 1 ms too wide: `watermark - LOOK_BACK_MS + 1`) does **not** fail this test, before or after the change. The groups are more than W apart, so no entry sits on the boundary. B22, W3 and W6 catch it. Do not "fix" the test for it.

There is no device criterion.

### Integration Criteria
Not applicable: no component is created and no production call site or signature changes.

## Affected Code
Line references are at commit `806b0f99` (read with `git show 806b0f99:<path>`). Paths are under `app/src/test/java/com/zegoggles/smssync/service/`.

| File | Current Behavior | Change |
|------|-----------------|--------|
| `SmsBackupRecordSizeTest.kt` | 200 x 50 through `h.backup(transport)` on the default preferences file. Reads count from `h.dataTypePreferences` and length from the default file. Compares only the 200th backup with the 2nd, plus 50 entries after the 2nd | AC-1 (b), AC-2, AC-3 |
| `LateVisibleSmsOverlapAndGuardsTest.kt` | `private class InMemorySharedPreferences` (`:302`), used by the record-lock test; comment (`:297-301`) says "for the lock test" | `internal`; comment mentions the second use |

## Existing Behavior to Preserve
- The test's bound, scale, date spacing, 10,000 appends and no-duplicate check.
- Every other test, unedited; `LateVisibleSmsFixtures.kt` unedited (later stories' plans anchor on it, so the double is not moved into it).
- The behaviour of `InMemorySharedPreferences` (the record-lock test depends on it).

## Verification Steps
One Gradle run at a time, in a shell without `MSYS_NO_PATHCONV`. About five or six runs in all.

1. At `<start>`: record the commit id and the test count; run the gate; record the test's XML `time` and the gate's duration. If the test task would be skipped, add `--rerun` after `:app:testDebugUnitTest`.
2. Measure (AC-6). The one-word visibility edit of AC-1 may be made first so the temporary class can use the double. Delete the temporary class and confirm with `git status --porcelain -- app`.
3. Change the test. Run it alone (`:app:testDebugUnitTest --tests '*SmsBackupRecordSizeTest'`); check AC-7's limit before going on.
4. Failure injections (AC-4, AC-5), one at a time, with U-070's write-ahead and restore protocol: hash the file and keep a pristine copy; write the log entry (file, edit, expected failures) before editing; one edit; run `SmsBackupRecordSizeTest`, `LateVisibleSmsBackupTest` and `preferences.SmsBackupWindowTest`; restore at once by copying the pristine file back (never `git checkout`); check `git hash-object` and that `git status --porcelain -- app/src/main` is empty; record the failing tests. For M-L13 (a), U-070 listed B22, W3, W6 and the test. Log: `mutation-log.md` in the story's evidence folder.
5. At `<end>`: run the gate; record the XML `time` and duration (AC-7); run the commands of AC-8 and AC-9.

## Platform Work Breakdown

| Platform | Scope | Agent |
|----------|-------|-------|
| Android unit tests | All criteria | Developer |

## Technical Context
- **The harness already allows it.** `LateSmsHarness.backup(transport, skip, sharedPreferences, engine)` (`LateVisibleSmsFixtures.kt:430-431`) builds the worker's `Preferences(appContext, sharedPreferences)` when one is given (`:436`).
- **Trap.** `h.dataTypePreferences` (`:401-402`) is built on the real default file, not on the object passed to `backup`. Read through it after the change and the record looks empty (and `raw.getString` gives length 0), which would satisfy any "no larger than" assertion. Read from the in-memory object (AC-1 (b)); the exactly-50 assertion (AC-3 (a)) also catches this.
- **Only the worker's `Preferences` is replaced.** `AuthPreferences` and the harness set-up still use the real stores.
- **Why M-L13 (a) and the deleted prune show at backup 2.** After backup 1 the record holds 50 entries. Backup 2's group is more than W later, so its upload write should remove all of them; without that it holds 100.
- **Time saved on a full run is less than the test's own time.** Test classes run on four forks (`app/build.gradle:27-28`). The architect expects 2 to 5 minutes, not always 5; gates have varied between 5 min 37 s and 8 min 48 s with the same tests. Only AC-7's 60 s is a pass or fail figure; the gate durations are recorded, not judged.

### Implementation constraints
- **Order (orchestrator's ruling):** directly after story U-075 closes and before story U-074 starts. Commit between stories, never during one: the checks of U-075 and U-074 expect existing test files unchanged while they run.
- A dependency re-download that Gradle's verification accepts is not a stop. A verification failure is always a stop.
- **Comparison tools** (decision appendix Record 18): no external `diff` or `cmp`; use `git diff --no-index` or `sha256sum`. Keep shell activity modest. If a tool disappears, or a process is killed without a visible reason, stop and report.
- No e-mail address, host name, user name or profile path in any committed file or evidence.

## Supporting Documentation
- REQ-MODERNIZATION-020 AC-23 (`sdlc/artifacts/requirements/modernization/`, approved).
- Story U-070: plan `sdlc/artifacts/build/sprints/sprint-024/U-070/plan.md` (mutation protocol; M-L13; test ids B22, W3, W6, Z1) and `qa-results.md` (the 281.3 s run).
- Decision appendix: Record 18; Record 26 (the owner's answer, ruling 83); Record 28 (ruling 94).

## Integration Contract References
None.

## Implementation Notes
<!-- Added by agents during build -->

**Plan gates (2026-12-22): plan review PASS and contract verification PASS at iteration 1; the depth check failed on form at iteration 1 and passed after Amendment A1 (text and evidence commands only; no embedded file changed).** Decision appendix, Records 29 and 30 (rulings 97, 100). Binding on the developer in addition to the plan's text:

- **Start:** the commit that closes story U-075. The plan's hash and anchor check at its first step must match; a mismatch is a stop.
- **The 60-second limit** is judged by the test case's own time in the JUnit XML. That time probably includes the test JVM's start-up, because the size test is the only case of its class; nothing is subtracted; over 60 seconds is a stop, reported with the start-up bound recorded at the measurement step.
- **After any stop** (the measurement does not confirm the cause; the limit is exceeded; an injection is not detected): the developer returns both test files to the start state and proves it by hash, leaves the measurement record, and reports. Story U-074 must be able to start on a clean tree.
- **`unzip` and `zipinfo` are not on this machine** (ruling 100); no step of the plan needs them.

**Build record (2026-12-22; from `sdlc/artifacts/build/sprints/sprint-024/U-080/implementation-log.md`).**

- Start commit `aaefb4e8` (the close of story U-075); implementation commit `818ebb06`. 845 tests at both; gate 845 tests, 0 failures, 0 errors, 2 skipped at both.
- **The cause, measured before the change** (20 backups of 50 SMS each way; `evidence/I1-measure.txt`): with the real preference file 9,036 ms, of which 8,533 ms (94 %) inside the preference commits; with preferences in memory 190 ms. Cause confirmed.
- **The size test's own time:** 98.06 s in the full gate before; 5.158 s in the developer's final gate and 4.581 s in QA's gate run, against the limit of 60 s. Start-up and warm-up bound recorded at the measurement step: 9.52 s.
- **The time before was 98 s, not the "about five minutes" this story states** (story U-070 recorded 281 s and 328 s for the same test and the same code). The run conditions had changed before this story; which condition is not on record, and no criterion depends on it.
- **Both failure injections are still detected:** without the pruning at the watermark step the size test fails at backup 2 with 100 entries (4 tests fail, as planned); without the pruning at the upload step likewise (2 tests fail, as planned).
- **What the test no longer covers:** the write of the record to disk. It never read the record back from disk or in a new process; other tests of story U-070 still write the real file.
## Review Findings
<!-- Summarized from workspace artifacts -->

**Closed 2026-12-22.** Test only. The full gate now runs in about a minute and a half (QA: 1 min 24 s).

| Gate | Verdict | Report | Findings |
|------|---------|--------|----------|
| Code review | PASS | `sdlc/artifacts/build/sprints/sprint-024/U-080/review-code.md` | No Critical, High or Medium. L-1: the figures were not yet in this story's notes (done at close). Information: the in-memory class differs from Android's preferences in places this code never reaches; the shared helper lives in another test's file |
| Security review | PASS | `sdlc/artifacts/build/sprints/sprint-024/U-080/review-security.md` | None. Evidence free of personal data |
| QA | PASS | `sdlc/artifacts/build/sprints/sprint-024/U-080/qa-results.md` | 9 of 9 acceptance criteria; integration criteria not applicable (no production code). F-1: the same point as code review L-1. F-2: the story's "about five minutes" does not match the 98 s measured at the start |

## Notes

### Scope Concerns (raised, not acted on)
- **SC-1: the placement differs from ruling 94.** Record 28 orders U-074, then the early story for item 1 of BUG-031, then this slow-test story, then U-071. This story follows the orchestrator's newer ruling (after U-075, before U-074), which is not yet in the decision appendix and is to be recorded there. Ruling 83 (before U-071) holds either way.
