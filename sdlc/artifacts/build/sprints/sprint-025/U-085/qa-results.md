---
artifact_type: qa-results
story_id: "U-085"
verdict: "PASS"
agent: "QA Analyst"
timestamp: "2026-12-25T06:30:00Z"
ac_total: 18      # AC-1 to AC-14, IC-1 to IC-4
ac_passed: 18     # AC-9, IC-1 to IC-4 by reading and search; AC-12 with an exception by ruling 197; see "How I counted"
ac_failed: 0
tests_run: 1106   # result files of the end gate (I6). In the QA gate run Gradle found the test task UP-TO-DATE: no test was executed again
tests_passed: 1104   # 2 skipped, as at the start
---

# QA Validation: U-085

## Verdict: PASS

All 14 criteria and the four integration criteria are met. No figure I checked in the evidence is untrue. One claim of the log is too wide: point 4 of "When BUG-031 can close" is **not** yet complete (F-1).

**My gate run executed no test.** It ended with `exit=0`, but Gradle reported all three tasks as `UP-TO-DATE`. It confirms that nothing Gradle counts as an input or output of these tasks has changed since the end gate. It is not a second, independent execution. The brief allows one run, so I did not start another. If an independent execution is wanted, `:app:testDebugUnitTest --rerun` on the end commit gives it.

**State validated:** the working tree on `f03483b2`. The 14 blobs equal the plan's before and after my run. `plan.md` is `6ffd1a2b…`, `evidence/tools/u085.py` is `12895412…`, the requirement `9ce4c75c…`, the design `1e606818…`.

"Fetcher" is `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java`, "Prefs" is `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java`, "BW" is `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt`. `Short` and `First` are `SmsShortReadTest.kt` and `SmsFirstRunTest.kt` under `app/src/test/java/com/zegoggles/smssync/service/`.

## The Gate Run

`./gradlew --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification`, 2026-12-25T06:27:50Z to 06:28:08Z.

| Item | Result |
|------|--------|
| End | `BUILD SUCCESSFUL in 16s`, `exit=0`, `74 actionable tasks: 74 up-to-date`; no refusal by a repository |
| Result files, counted by me | 112 files, **1106 tests, 0 failures, 0 errors, 2 skipped** |
| When those tests ran | 06:03:47Z to 06:04:56Z, after the last restore of an injection (06:03:04Z). All 112 class lines, times included, are those of `evidence/I6-gate.txt` |
| The 33 new tests | All there, all passed |
| Skipped | `AppTest.shouldGetVersionName`, `AuthPreferencesTest.u012_robolectricSmoke_…`; none is of this story |
| `@Test` count | 1106 in the working tree, 1073 at `f03483b2` |
| Debug APK | SHA-256 `ba7fd7d2…`, the hash of the log and of the device check |
| `git status --short` | The same 22 lines before and after |

## Acceptance Criteria Results

**Probe** = shown by a test or injection that was seen failing. "Red" = failed in `evidence/I1-red.txt`. I read each test's assertions, not only its name, and the failure text in the evidence.

| Criterion | Status | Kind | Evidence |
|-----------|--------|------|----------|
| AC-1 seeding after an upgrade | PASS | Probe | Fetcher `:353-357`, `:136-144`. `Short:88-110` asks for success, one upload, no marker, the exact warning, then a run that seeds and uploads nothing. Red: `[SMS 3, SMS 2, SMS 1, SMS 6]`; M-H1. Guard `Short:129`: M-H2 |
| AC-2 Skip | PASS | Probe | Fetcher `:330-336`, `:310-322`. `Short:146-173` compares watermark, record and marker before and after. Red: `Success` instead of `Failure`; M-H1, M-H3. `emptyPhone_skip` passed; M-F4 |
| AC-3 look-back window | PASS | Probe; one part by reading | Fetcher `:172`, `:267`, `:192-198`. `Short:194-228`. Red in both passes: the new SMS went up. M-H4, M-H5; cursors M-F8, M-F9. **By reading:** that the MMS and call cursors are closed (BW's `finally`; `BackupCursors.java:92-95`, with its own test `BackupCursorsTest.java:81-84`). The test asks the SMS cursors only |
| AC-4 read error in the seed's rows | PASS | Probe; one part a guard | Fetcher `:358-359`. `Short:113-123`, `:176-186`. Four red; M-H6, M-H7. The upgrade failures show the sender and text in the failure reason. **For Skip the privacy check (`Short:160`) was never the assertion that failed:** the missing warning fails first (F-4). `lateException_window` is unedited and passed |
| AC-5 marker after a failed seeding | PASS | Probe | Fetcher `:142-144`. `Short:249`: red, M-H8. Built with a second condition by **ruling 198**; `Short:269`, M-H16 |
| AC-6 first run with a limit | PASS | Probe | Fetcher `:67-70`, `:83-97`. `First:62`, `:70`, `:80`: red, M-H9, M-H15. Retry after a widened group, `First:90`: M-H10. The two `ac15_…` guards are unedited; their class passed (26 of 26) |
| AC-7 first-run marker | PASS | Probe | Prefs `:330-340`, BW `:310`. `First:250`: red and M-H11, `expected: 1700000000000`, `but was : -1`. Width of the check: M-H17. That check and write share **one** hold is read |
| AC-8 binary cell | PASS | Probe (injection) | `SmsBinaryConverterTest.kt:32-61`: a real SQLite BLOB, type asserted, entry of the converted row equal to the cursor's. M-H12 fails both |
| AC-9 comments | PASS | Reading | All seven rows of the story's table read in the diff; each new text is true of the code. Lines: `LateVisibleSmsCursor.java:14-15`, `RestoreWorker.kt:459`, `BackupWorkerIntegrationTest.kt:166`, `RestoreWorkerIntegrationTest.kt:110`, `:115-116`, Fetcher `:123-128`, `:59-66`. Two of them are incomplete, not untrue (code review, W-4) |
| AC-10 failing first | PASS | Evidence | `I1-red.txt`: 79 cases; exactly the 17 tests labelled red failed, each with the harm its criterion names; the 16 guards passed. `ShortReadTestCursor` keeps `getCount()` (`ShortReadTestFixtures.kt:28-39`) |
| AC-11 injections | PASS | Evidence | Next section |
| AC-12 nothing else changes | PASS | Search and reading; **exception by ruling 197** | Next section |
| AC-13 counts, gate, device | PASS | Evidence | 1073 to 1106 = the 33 listed tests. Start and end gate `exit=0`, 2 skipped each. No build file changed, no `@Ignore` added. **Device: "not run: not reachable"**; not reported as passed |
| AC-14 the cure | PASS | Probe; one bound a guard and reading | Own section |
| IC-1 signatures | PASS | Reading, compiler | No signature that another file uses changed; the callers compile |
| IC-2 one way in | PASS | Search | `git grep "setMaxSyncedDate(DataType\."` over `app/src/main` finds nothing; BW `:310` calls the new method in the "nothing to backup" branch |
| IC-3 every loop | PASS | Reading | All nine moves of Fetcher (`:88`, `:167`, `:237`, `:260`, `:281`, `:290`, `:333`, `:353`, `:383`) are in the log's table, and its reasons hold |
| IC-4 list for BUG-031 | PASS | Reading | The list is in the log, each line with evidence. Its claim for point 4 needs a correction (F-1) |

**How I counted.** Met by reading or search counts as passed where the criterion itself asks for reading or a search (AC-9, AC-12, IC-1 to IC-4). Elsewhere a part that is only read is named in the row. No criterion rests on the log's word.

### AC-11, the protocol

| Question | Finding |
|----------|---------|
| Write-ahead line with the expected set | In all 40 entries of `evidence/mutation-log.md`. The tool writes it before it edits (`u085.py`, `inject`) |
| Restored and checked | 40 `restored` lines with the blob and `git status` check; each comes before the next `APPLYING` |
| Counts | 40, 40, 39 `detected`, 1 `NOT AS PLANNED`: as stated |
| Failing sets | A script of mine compared all 40 result files with the log's table: every set and duration agrees. Every row of the log's list "seen failing under" agrees too, for all 33 tests |
| First entry of M-H27 | Kept as it happened, `DOES NOT MATCH`, row D4 |
| Second run | A real run: other time (25 s against 47 s) and other test times (8.858 s against 7.838 s for the class) |

**Does the correction weaken a judgement? No.**

| Run, test | Old text | New texts, both required |
|-----------|----------|--------------------------|
| M-H27, `groupWidened_uploadStops…` | `but was: [checkSettings` | `expected to be empty` and `[checkSettings` |
| M-H29, `firstRun_rejectedRowIsTriedAgain` | the same | the same two |

`[checkSettings` appears only where the list of transport calls is asserted. Each of the two tests has one such assertion (`First:150`, `:104`), so no other failure would pass. For M-H29 the old text would also have matched the real output. Which tests must fail did not change. I also read both failure texts myself.

### AC-12, the scope

- The changed files are the five production files of the story. Nothing changed under the build files, `k9mail-vendored`, `gradle`, the designs or the requirements since the start. There is no new preference key.
- **Frozen rule,** computed by me: `chooseBesideARaise` has 14 lines and hash `7716edd8…` at `f03483b2` and now. The ten lines that assign the named variables are the same text. The conditions in `selectRows` that take or pass over a row are the same; only the loop variable has another name.
- **The criterion's letter is not met in one point:** two more existing test files changed, `LateVisibleSmsFixtures.kt` (time limit) and `LateVisibleSmsOverlapAndGuardsTest.kt` (names, comments, a stricter assertion). **Ruling 197, SC-8,** takes these into the story. One further edit there, the start watermark of `recordLock_…`, is named by no ruling. It comes with the cure (plan, Amendment A1, E-37) and passed the plan gates. It does not weaken the test, which still asks whether two writers lose each other's entries.
- The commands that name `<end>` are to be repeated on the commit.

### AC-14, the cure

| Part | Shown by |
|------|----------|
| The loss, and its cure at the limit and after a stopped upload | `First:125`, `:142`: red at I1 with the loss itself (`missing (1): 5`; `missing (2): 2, 3`); again under M-H25 |
| "At or above" (Prefs `:197`) | M-H26 (`>`): the SMS of the same date is lost, `missing (1): 2` |
| Condition, half `stored <= 0` (Prefs `:196`) | M-H27: three tests fail |
| "Except that of the uploaded SMS" | M-H29: ten tests fail, own SMS go up twice |
| Entries below stay | M-H28 |
| Ordinary first backup, same SMS in the same order | `First:162` passed on the old code and passes now |
| Only the restored SMS in flight | `First:218`: fails under M-H27 and M-H29 |
| That one "at most once" | **A guard not seen failing, and reading** (`First:193`, `:219`) |
| The lock around the cure | **Read only.** Reading, removal and write stand in one `synchronized` block and one commit (Prefs `:192-213`). No injection takes this lock away. For AC-7's marker the lock is shown by M-H11 |
| Condition, half `watermark > 0` | **Read only,** no test and no injection |

**On `watermark > 0` I agree with the code review: it may stay "only read".** The criterion speaks only of a first watermark *above 0*. What happens at 0 or below is outside its words, so they are met without a probe. Without this half, an upload that stores no date above 0 would remove entries. No upload of an SMS dated above 0 stands behind such an entry, so the price is another look at rejected SMS, never a loss.

## Requirement Traceability

| Document | Scope | Implemented | Gap |
|----------|-------|-------------|-----|
| REQ-MODERNIZATION-020, first-run note | When the limit works differently; what the run does; what the first upload does; price; limits (1) to (5) | Fetcher `:67-97`, Prefs `:192-213`, `BulkFetcher.java:29-33` | Known wording: "Entries dated before it stay" (ruling 203) |
| AC-16 | The one restored SMS, once more | Prefs `:196-205`; `First:187`, `:205` | None |
| AC-17 | First run; evidence (a) to (d) and the guard | The five tests and the guard match in numbers and order | None |
| AC-21 | Extra rows of a first run end at the first SMS beyond the limit | Fetcher `:88-91` | None; second half by reading, as the criterion says |
| AC-23 | Bound of the record, before and after the first watermark | Prefs `:196-205`, `SmsBackupWindow.java:174-180` | None of weight (below) |
| AC-24 | Two exceptions | Fetcher `:67-97`, `:176-181` | Known wording: "pass without edits" (ruling 203) |
| DES-MODERNIZATION-014, D14 | The look-back's log lines keep their beginnings | Fetcher `:144`, `:212`, `:319` | None. Condition (iv) follows with D-1 to D-3 |

**CR-022's close-out conditions on the code are met.** I found the same lines in the diff and source: 1, 1, 5, 1 and 2, with the `removeIf` line below its condition and with `>=`. The search for Z-2 prints its three lines at `f03483b2`.

**Further sentences I found** (small, none contradicts the build):

1. "Two things write them" (entries before the first upload). A third way exists: an uploaded SMS dated 0 is recorded while the watermark stays at 0. Harmless; no change needed.
2. AC-17, AC-24 and AC-25 cite lines of `BackupWorker.kt` (`:257-261`, `:404`, `:369`) that are now `:308-310`, `:459` and `:424`. They were out of date before this story.

I looked for a conflict between AC-17 ("with a limit or without") and the Description, Constraints and AC-24, which name the limit only. There is none: they compare with the version before the fix, which had no record. Without a limit the cure brings the app closer to that version.

## Capabilities Inventory Verification

| Capability | In the log | File:line | Result |
|------------|-----------|-----------|--------|
| Entry of the fetch, look-back, ordinary query | RETAINED | Fetcher `:46-74` | PASS |
| Seeding, its log line; failed seeding | RETAINED | Fetcher `:117-145` | PASS |
| Failed window query; cursors closed | RETAINED | Fetcher `:155-158`, `:192-215` | PASS |
| Late rows, limit, places beside a raise | RETAINED | Fetcher `:232-294` | PASS |
| Skip, -1 on an empty phone | RETAINED | Fetcher `:310-343` | PASS |
| `entriesOf` | RETAINED; its way out on an exception INTENTIONALLY CHANGED | Fetcher `:349-364` | PASS; AC-4 asks for it |
| Write after an upload | RETAINED | Prefs `:187-214` | PASS |
| First-run marker and its log line | RETAINED | BW `:308-312` | PASS |

## Integration Path Verification

| Component | Path | Result |
|-----------|------|--------|
| `getFirstRunSmsItems` | BW `:300` → `BulkFetcher.fetch` → Fetcher `:46` → `:69` | PASS |
| `failIfEndedEarly` | The same path → Fetcher `:172`, `:267`, `:357`; Skip: BW → `skipSms` → `:334`, `:357` | PASS |
| `markFirstRunDone` | BW `:310` | PASS |
| The cure | `appendBatchAndUpdateWatermark` → BW `:481` → Prefs `:187` | PASS |

## Behavioral Contract Verification

| Contract | Actual | Result |
|----------|--------|--------|
| Upload first, then save (CNTR-MODERNIZATION-007, Rule 6) | The write after the append is still one call, BW `:481` | PASS |
| One backup at a time; restore and Skip do not wait (CNTR-MODERNIZATION-004, Rule 9) | `BackupTurn.kt` unchanged | PASS |
| MMS and call log unchanged | Prefs `:189-191`; the query builder is unchanged | PASS |
| A missing permission keeps its own reason | `Short:288`, M-H13, M-H14 | PASS |
| No address or text in a new log line | The warnings hold a query's name and a class or a fixed reason, Fetcher `:398-405` | PASS |

## Runtime Claims

The log's four claims have a design and output, and I found each quoted text in the evidence files (M-H11, M-H18, M-H19, M-H22, M-H27, M-H29). No entry uses the escape hatch.

- The section does not list AC-1 to AC-5 or the stopped upload of AC-14. Their probes and raw output exist in `I1-red.txt` and the injection files, so no claim lacks a probe; only the list is short.
- **UNVERIFIED by a probe, and disclosed:** that a restored SMS goes up *at most once* more; how a real SMS provider that dies behaves.

## Edge Cases Tested

- Row without a key: counted as read (`Short:129`).
- Empty phone, count 0: a complete read; Skip stores -1 (`emptyPhone_skip`).
- Two SMS of the same date at the first upload: both go up (`First:142`).
- Another data type already has a watermark: no marker (`First:265`).
- First-run rows that end early: not tested, by reading (code review, W-2).

## When BUG-031 Can Close

| # | Point | State |
|---|-------|-------|
| 1 | U-079, U-082, U-084 and this story are done | The three are `done` in their front matter. **Waits for the close of this story** |
| 2 | Items 1 to 12 have a story or a ruling | **Met.** The bug's own table agrees; item 5: rulings 89 and 197; items 11 and 12: AC-1 to AC-3 and AC-6 |
| 3 | The three hand-overs of ruling 139 | **Met:** AC-4, AC-8, AC-5 |
| 4 | What is left out has a home | **Not complete: F-1.** Met for SC-2 (ruling 197), SC-4 and SC-5 (PO-Z, PO-AA), SC-6 (BUG-047) and SC-8 (BUG-047, AC-7) |

## The Evidence's Honesty

Figures of the log that I looked up in a saved file; **all were found:**

| Figure | File |
|--------|------|
| 1073 tests, 0 failures, 2 skipped, 2 min 41 s | `I0-gate.txt` |
| 79 cases, 17 failed, 59 s | `I1-red.txt` |
| 7 still failing after part 1, 1 min | `I2-part1.txt` |
| 1106 tests, 2 min 9 s; 2 min 13 s | `I3-suite.txt`, `I6-gate.txt` |
| Coverage `activity` 419/1023, `mail` 600/746, `mail.transport` 314/357, `preferences` 490/583, `service` 1514/1679; I6 equal to I3 | `I6-coverage.txt`, `I3-coverage.txt` |
| Durations and failing sets of all 40 injection runs | The 40 files `M-….txt` |
| 40, 40, 39, 1 | `mutation-log.md`, `I6-final.txt` |
| Blobs and numstat of the nine files; frozen rule 14 lines, `7716edd8…` | `I6-final.txt`, and computed by me |
| 64.7 s for M-H22 | `M-H22.txt` |

The saved end gate does not show its command or tasks. That `assembleRelease` and the coverage report ran too, I took from the times of their output files (00:05 local time, right after the tests).

**The three lists.** Nothing stands in the wrong list. The addendum's three entries are right. To add: F-3 and F-4.

## The Device Check

`evidence/device-check.txt` is what the plan's section 9 asks: storage, hash, limit 100, two SMS uploaded with `backedUp=2`, none of the four warnings, nothing on the next backup, setting put back and read back. The hash equals the APK I found in the build folder. It claims nothing it does not show, and it says that the automatic backup was not read. "What this check is not" is complete; it even names AC-14, which the plan's list does not. It proves no criterion.

## Privacy

No e-mail address, host name, user name or profile path in the story's folder or in this report. The only hit is the search pattern itself (`plan.md:2818`).

## Issues Found

No failure. For the close:

| Id | Finding | Goes to |
|----|---------|---------|
| **F-1** | **BUG-031 names a leftover without a home:** the cursors already fetched when a later type's fetch throws are not closed (`BulkFetcher.java`; the bug's "Observations outside this bug"). BUG-035, item 2, holds only the cursors of the retry. The code review asked for this check (N-4). The log says point 4 is met; it is not until this has a record | The bug record of the close, **before BUG-031 closes** |
| **F-2** | **Ruling 204 is not in the decision appendix.** Only the plan and the log cite it | The Record of the close |
| F-3 | "Only read" lacks: the lock around the cure of AC-14 | The log's addendum or the Review Findings |
| F-4 | "Rests on a guard" lacks: for Skip, the check that neither log nor failure reason holds the sender or text. It never was the assertion that failed | The same |
| F-5 | The list of runtime claims leaves out AC-1 to AC-5 and the stopped upload of AC-14, which have probes | The same |
| F-6 | Tests that do not check their own set-up, and the order of the two assertions behind "at most once" (code review, N-1, N-2) | The hand-overs, with the next change of `SmsFirstRunTest.kt` |
| F-7 | The reviews' eight warnings: I read them and agree that none misses a criterion. W-1, S-2, S-3 and S-4 change behaviour; W-2 and S-1 are silent cases | W-1, S-2, S-3, S-4: the bug record of the close. W-2, S-1: BUG-032, item 4, with the plan's answer to R1 corrected |
| F-8 | Known, ruling 203: the end of Z-4's sentence, "Entries dated before it stay", "pass without edits" | The close, before the close-out script |

## Not Examined

- No test was executed by me, and no injection repeated; their results are from the evidence files.
- The two models of first-backup histories, the replay in a clone and CR-022's script were read about, not run.
- The device, a real SMS provider and a real mail server.
- The release build beyond its output files.
- The state after the commit: the commands of AC-12 and AC-13 are to be repeated there.

## Phase Completion Report
---
story_id: "U-085"
phase: "validation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-085/qa-results.md"
story_status: "in-progress"
ac_total: 18
ac_passed: 18
ac_failed: 0
tests_run: 1106
tests_passed: 1104
errors: []
notes: "QA gate exit=0 in 16 s, but all tasks UP-TO-DATE: no test was executed again; the totals are those of the end gate's result files (06:03Z), read and counted by QA. AC-12's letter: exception by ruling 197. Before BUG-031 closes: a record for the open cursors of BulkFetcher (F-1). Ruling 204 is not yet in the decision appendix (F-2)."
---
