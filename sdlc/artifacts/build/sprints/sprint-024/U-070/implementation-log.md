---
artifact_type: implementation-log
story_id: "U-070"
verdict: "PASS"
agent: "Developer"
timestamp: "2026-12-22T21:18:38Z"
files_changed: 7
files_created: 9
tests_added: 50
tests_passing: 819
---

# Implementation Log: U-070

Two developer sessions (plan 5.1). This file is written in session 1 (steps I0 to I7); its last entry is the hand-over block.
Nothing is committed or staged. Paths are repository-relative. Raw logs stay outside the repository; evidence under
`sdlc/artifacts/build/sprints/sprint-024/U-070/evidence/` is sanitised with the U-063 `sanitize.py`.

## Session 1

### I0 - Baseline (2026-11-21T16:31:17Z to 16:36Z)

- `START` = `fd70325ac851febe8447e428ed0192a10710a89d` (the commit that closed story U-069), branch `sdlc/modernization-plan`.
  `git status --short -- app` printed nothing.
- Descendant of `c9770c30`: `descendant-exit=0`.
- `touch-log-end` preceded by `c12a2788` (U-067) only; `u069-end` preceded by `d7a69974` (U-069). `minSdkVersion 24`. The U-067
  greps print `1`, `2`, `1`. Every anchor count is `1`. Every new path `exists=1` (absent). `foreign-app-end`: nothing.
  `toolchainVersion=25`.
- **Start count C0 = 771** (`git grep -h "@Test" fd70325a -- ...` | `grep -c "@Test"`). The plan names no absolute total for the
  start; the story brief expected 771 (756 + 15 added by U-069), and 771 is what was measured. `@Ignore` text count: 6 lines, of
  which 2 are real annotations (`AppTest.java:13` and `AuthPreferencesTest.java:1079`); the rest are comment lines. Skipped at the
  start: 2.
- Gate G at the start (`I0-gates`): `exit=0`, `BUILD SUCCESSFUL in 3m 51s`, `U063-DAEMON-JVM: java.version=25.0.5.1`,
  `files=81 tests=771 failures=0 errors=0 skipped=2`. So `<n>` = 771, `<s>` = 2.
- JaCoCo LINE at the start: `service` 674/822 = 82.0 % (floor 0.70), `preferences` 309/412 = 75.0 % (floor 0.65).
- XML source (row D2): `reports.junitXml.required = true` is already in `build.gradle:30` (U-068). The init script is still passed
  (`-I "$INIT"`): no error and no duplicate-configuration warning appeared in the log. Record: "XML: build file (U-068) and init script".
- `MailTransport.class` SHA-256, debug and release: both `f2e34262c659e5a841a69966b25dbb399c56aa50ee4220edde2b1e4a719403a9`
  (`evidence/I0-mailtransport-classes.txt`).
- Substitution (output form only): `jacoco_pkgs.py` prints package names with dots (`com.zegoggles.smssync.service 674/822 82.0%`),
  so the plan's `--grep 'smssync/(service|preferences)...'` matched nothing (written 0 lines). The same sanitiser was re-run with
  `--grep '^com\.zegoggles\.smssync\.(service|preferences) '`. No value depends on it.
- Hash of the six tracked files at START (`git hash-object`): `BackupWorker.kt` eb535f5c, `RestoreWorker.kt` ffa9c57e,
  `BackupItemsFetcher.java` 1b3a456f, `BackupQueryBuilder.java` 7275cbe1, `DataTypePreferences.java` 67440bf5,
  `MailTransport.java` b578fd46, `README.md` 289a85a3 (first eight hex characters of each).
- Not this story's, noted at the start: `sdlc/artifacts/build/sprints/sprint-025/U-071/*` (four modified files) and
  `sdlc/.skill-context.json` (untracked). Nothing under `app/`.
- Evidence: `evidence/I0-baseline.txt`, `I0-gates.txt`, `I0-gates-junit-totals.txt`, `I0-gates-jacoco.txt`, `I0-mailtransport-classes.txt`.

### I1 and I1b - Tests first on the start commit (no production edit; 2026-11-21T16:38Z to 16:50Z)

- T1 (`LateVisibleSmsFixtures.kt`) and T2 (`LateVisibleSmsRegressionTest.kt`) written as in plan 4.1 and 4.2. Both compile on `START`
  (row D7 not fired by compilation).
- **I1 red run** (`I1-red`, `EXPECTED_IN_ORDER` empty): 3 cases, 3 fail, all with `AssertionErrorWithFacts`:
  - R1 `ac1_lateVisibleSms_isUploadedOnceByTheNextBackup`: message `SMS queries of the run: [content://sms [date > 2000 AND type <> 3]
    sort=date returned=[]]`, `missing (1): 2`, `but was: []`. This is the story's AC-1 evidence (selection text and A not uploaded).
  - R2 `ac1_lateVisibleSms_afterBackupsInBetween_isUploadedOnce`: `missing (1): 3`, `but was: []` (A not uploaded). **Deviation from
    the plan's expectation:** the message reads `SMS queries of the run: []`, not `[date > 1100000 AND type <> 3]`. Cause (test text, not
    code): the plan's R2 builds the message string `"...${h.sms.queries}"` before `h.backupRecording()` runs (Kotlin evaluates the
    `assertWithMessage` argument first), after `clearQueries()`. The assertion and the reason for failure are as intended; R1 carries the
    query record. Not corrected (no decision-table row permits an edit for this); reported at hand-over.
  - R3: failed with `captured in-order sequence:`; the capture file `app/build/u070/ac6-in-order-capture.txt` exists (N4 true, row D5 not
    fired).
- **Row D7 fired once, at the capture (test text only, assertions unchanged).** The first capture held 14 lines for 9 entries: the
  folded `Content-Type` header of each uploaded message contains a raw CR LF (`text/plain;\r\n charset=utf-8`), so the plan's "paste the
  capture unchanged" would not compile (a Kotlin string literal cannot contain a line break). The generator line in T2 got two more
  calls, `.replace("\r", "\\r").replace("\n", "\\n")`, so the capture is a valid literal that denotes the identical string; then I1 was
  re-run on the start commit and that run is the evidence (`evidence/I1-red-message.txt`, `I1-ac6-capture.txt`: 9 lines, 0 CR).
  The first attempt's raw logs stay in the scratch folder.
- Cross-check (L22): the five Message-IDs `a47de147...`, `67927338...`, `c8d7686d...`, `cb725351...`, `e32b0d35...` each occur once in the
  capture (`evidence/I1-ac6-crosscheck.txt`).
- **I1b**: the nine capture lines pasted unchanged between `listOf<String>(` and `)`. `I1-start-confirm`: R3 passes, R1 and R2 fail as
  at I1. `git hash-object` of `LateVisibleSmsRegressionTest.kt` = `997a7c679463f7c6dfd2994a931d0575f570ccc3`. `git status --short --
  app/src/main` empty. `evidence/I1-start-confirm.txt`. This is the proof for "literal recorded on the start commit" (AC-6) and
  "fails on the start commit" (AC-1).

### I2 - The record layer (P1, P2) and T5

- P1 written as `app/src/main/java/com/zegoggles/smssync/preferences/SmsBackupWindow.java`; P2a, P2b, P2c applied to `DataTypePreferences.java`
  by Edit (each old text matched once). CRLF check on `DataTypePreferences.java`: 257 LF, 257 CRLF (equal; HEAD is LF, the working tree CRLF
  as the plan says). T5 `app/src/test/java/com/zegoggles/smssync/preferences/SmsBackupWindowTest.kt` written (6 tests).
- `I2` run: `BUILD SUCCESSFUL`, `exit=0`, 11 cases, 11 pass: `SmsBackupWindowTest` 6, `PreferencesTest` 5.
  **Note:** the plan says "6 + 3"; `PreferencesTest` has 5 cases at the start commit (the same 5 as in the I0 gate). No effect.
- W2's seven digest vectors matched the Java digest (row D8 not fired). Row D7 not fired.

### I3 - The queries (P3) and T6

- P3a and P3b applied to `BackupQueryBuilder.java`; T6 `BackupQueryBuilderWindowTest.kt` written (3 tests).
- `evidence/I3-hunks.txt`: exactly two hunks, `@@ -13,0 +14 @@` and `@@ -163,0 +165,59 @@` (old ranges `-13,0` and `-163,0`, as the plan
  expects). Rows D7 and D12 not fired.
- `I3` run: `exit=0`, 11 cases, 11 pass (`BackupQueryBuilderWindowTest` 3, `BackupQueryBuilderTest` 8).

### I4 - Fetch layer and worker (P4, P5, P6); T3, T4

- P4 written (`LateVisibleSmsCursor.java`), P5a and P5b applied to `BackupItemsFetcher.java`, P6a, P6b, P6c applied to `BackupWorker.kt`.
  CRLF check: `BackupItemsFetcher.java` 226/226, `BackupWorker.kt` 649/649, `BackupQueryBuilder.java` 224/224.
- `I4-existing` (`LateVisibleSmsRegressionTest`, `BackupItemsFetcherTest`, `BulkFetcherTest`, `BackupCursorsTest`,
  `BackupWorkerWatermarkTest`, `BackupWorkerIntegrationTest`, `BackupWorkerTest`, `BackupWorkerLoopCancellationTest`,
  `BackupQueryBuilderTest`): `exit=0`, 55 cases, 55 pass (Regression 3, BackupItemsFetcherTest 7, BulkFetcherTest 3, BackupCursorsTest 9,
  BackupWorkerWatermarkTest 6, BackupWorkerIntegrationTest 8, BackupWorkerTest 9, BackupWorkerLoopCancellationTest 2,
  BackupQueryBuilderTest 8; `evidence/I4-existing-cases.txt`). R1 and R2 are green; R3 is green with the start literal unchanged (AC-6).
  `git diff --stat HEAD -- app/src/test` printed nothing (no tracked test file changed).
- T3 (`LateVisibleSmsBackupTest.kt`, 26 tests) and T4 (`SmsBackupRecordSizeTest.kt`, 1 test) written. `I4-new`: `exit=0`,
  `BUILD SUCCESSFUL in 6m 41s`, 27 cases, 27 pass (26 + 1), including B3 as corrected in iteration 2 and the race test B26.
  N2 (the merged cursor under Robolectric) and N5 (`Mockito.spy` of `WorkerEngineFactory`) held: rows D9 and D10 not fired.
- **Z1 duration (D21):** `SmsBackupRecordSizeTest.ac20_twoHundredBackupsOfFifty_...` took 327.7 s (5.5 minutes) in the XML (`time=`); the
  `LateVisibleSmsBackupTest` suite took 47.1 s, of which `ac18_mmsWatermark_isWrittenAsToday_inSecondsAndOutright` 31.2 s (first test of the
  JVM, Mockito of `ImapMessage`). Under 10 minutes: not a failure. `evidence/I4-new-times.txt`.
- **Per-run-limit exception (story note, 2026-11-21): NOT applied.** The only fix on offer is the depth check's cap
  `late.size() < max - remaining` (the plan-review gives none). Applying it would change the code M-L19 (i) mutates
  (`remaining = max` would make the cap 0, no late row would be taken, and the complete failing sets of I8 would no longer hold), so it
  is not a change "every mutation row survives unchanged". The plan's code stands: when a concurrent backup or restore prunes the record
  between the two reads, the SMS rows taken can exceed the per-run limit by the number of entries pruned in between (one duplicate per
  such row, never a loss; `BulkFetcher` clamps MMS and call log with `Math.max(max - count, 0)`). The orchestrator is told at hand-over.
  A concurrent restore's pruning (plan-review O-2) has the same bound: at most one duplicate per row.

### I5 - Restore (P7); T7

- P7 applied to `RestoreWorker.kt` (the old text matched once). CRLF check: 791/791. T7 `LateVisibleSmsSkipResetRestoreTest.kt` written (11 tests).
- `I5`: `exit=0`, 53 cases, 53 pass: `LateVisibleSmsSkipResetRestoreTest` 11, `RestoreWorkerCheckpointTest` 18,
  `RestoreWorkerIntegrationTest` 11, `RestoreWorkerTest` 13. N3 (the default file is listed), N6 (re-registering the provider takes effect)
  and N7 (clearing the excluded files leaves the worker able to start) all held: row D11 not fired.

### I6 - Documents (P8, P9)

- P8 on `MailTransport.java`, P9a and P9b on `README.md` applied by Edit. CRLF: `MailTransport.java` 152/152, `README.md` 520/520.
- `evidence/I6-docs.txt`: `MailTransport.java` one hunk `@@ -74,4 +74,4 @@`; non-comment changed lines `0`; `README.md` hunks `@@ -87 +87,4 @@`
  and `@@ -276,0 +280,6 @@` (plan-review O-7). Row D13 not fired at this point (the class-byte comparison with I0 is a step of I9).

### I7 - Pre-mutation run and pristine copies

- `I7` (NEW5 + SIZE + PIN, one Gradle call, foreground then moved to the background by the tool; the result was read from the log): `exit=0`,
  `BUILD SUCCESSFUL in 7m 36s`, `files=20 cases=202 pass=202 fail=0 error=0 skip=0` (49 NEW5 + 1 SIZE + 152 PIN cases; per class in
  `evidence/I7-cases.txt`). Row D14 not fired: no PIN test failed at I4, I5 or I7. No PIN file was edited
  (`git diff --stat HEAD -- app/src/test` prints nothing).
- Pristine copies of the seven production files taken into the work folder (outside the repository). The seven blobs were written with
  `git hash-object -w` (the two untracked files give a "LF will be replaced by CRLF" notice; the stored blobs are the LF text):

  | Name | Path | Blob |
  |------|------|------|
  | SBW_NEW | `app/src/main/java/com/zegoggles/smssync/preferences/SmsBackupWindow.java` (new) | `c48dcc5b0d386c5d803e3a7a2f1bb30077032f6a` |
  | LVC_NEW | `app/src/main/java/com/zegoggles/smssync/service/LateVisibleSmsCursor.java` (new) | `f8e920a6f76251ee70e5b35f19e018646b667ecb` |
  | DTP_NEW | `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java` | `38de99619791a23222c6db1b26f6e49a6a8ae2bb` |
  | BQB_NEW | `app/src/main/java/com/zegoggles/smssync/service/BackupQueryBuilder.java` | `43a23c4b0f2360451f73958bfd3fea4f015976a7` |
  | BIF_NEW | `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java` | `6af6f4551e551b23bc056a08afef53e694a4900d` |
  | BW_NEW | `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` | `ba667c4365993121fa91520a813ba84cdc5ae8d5` |
  | RW_NEW | `app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt` | `dc84c4f50f9c49740ddf49cad2f4ac4a39f5f281` |

  Also recorded (not among the seven): `MailTransport.java` `3611bf701b1bcec1b569fdb976d6d93c86b6a39f`, `README.md`
  `bb5d76e77b0f77b728694dcfc486094d85588e0f`.
- **Line endings of the two new files:** CR count 0 (215 lines in `SmsBackupWindow.java`, 61 in `LateVisibleSmsCursor.java`): LF. Their recovery uses
  `git cat-file blob <NAME>_NEW > <path>`. The five tracked files are CRLF in the working tree (LF in HEAD) with equal LF and CRLF counts;
  their recovery uses `git cat-file --filters --path=<path> <NAME>_NEW`.
- **PROD_DIFF** = `git diff HEAD -- app/src/main | git hash-object --stdin` = `63a0f8fc078aa754f8d0d68b384a6f7c2011a2f3`. Note: it covers the
  tracked files only (the two new files are untracked and are covered by their blobs).
- `evidence/I7-handover.txt` is the sanitised output of the hand-over commands.
- AC-4 check, early: `git grep --untracked -n -E "21600000|21_600_000|6 \* 60 \* 60" -- app/src/main` prints one line, `SmsBackupWindow.java:50`.
  `git grep -n "BulkFetcher(" -- app/src/main` prints `BackupWorker.kt` two sites (and the class's own constructor).

### Substitutions for `diff` and `cmp` (binding comparison-tool rule)

None was needed in session 1: no step of I0 to I7 calls `diff` or `cmp`. For session 2, the plan's text shows them in two places and the
substitution is: S2-0 step 6 (`cmp` of each pristine copy with the working-tree file) and I9 step 2 (`diff $E/I0-mailtransport-classes.txt
$E/I9-mailtransport-classes.txt`) use `git diff --no-index --quiet <a> <b>` (exit 0 equal) or a `sha256sum` comparison; the I9 expected
`mt-classes-diff-exit` value 0 maps to `--quiet` exit 0.

### Tree state at the end of session 1 (not this story's listed separately)

- `HEAD` is now `3770b9a4fb83` (the orchestrator committed documents after `START`: `3770b9a4 U-071 plan through its gates ...`). It touches
  nothing under `app/` or `README.md` and nothing of this story's `OWN` paths (`git log START..HEAD -- app README.md` is empty). It adds
  no test (the count at HEAD is still 771).
- Not this story's: `sdlc/artifacts/build/sprints/sprint-024/U-070-late-visible-sms-are-backed-up.md` (modified by someone else after
  `START`), design, contract and requirement documents under `sdlc/artifacts/design/` and `sdlc/artifacts/requirements/` (modified,
  uncommitted), `sdlc/artifacts/build/change-records/CR-017-...` (untracked), `sdlc/.skill-context.json` (untracked),
  and the sprint-025 / U-075 folders (not touched by this session). All recorded, none a stop.

### Counts so far

- Authoritative count at `START` (`fd70325a`): **771** (`git grep -h "@Test" fd70325a -- ...`); skipped 2.
- Count at the current HEAD (tracked): 771. This story's seven new files (untracked, `git grep --untracked`): **50** `@Test`
  (Fixtures 0, Regression 3, Backup 26, Size 1, SkipResetRestore 11, BackupQueryBuilderWindow 3, SmsBackupWindow 6). Expected end count
  771 + 50 = 821; expected Gradle total at I9 = 771 + 50 + Fd (Fd = 0 so far).
  The plan states no absolute total; the figures above are re-derived from the start count and the plan's "+50".
- No tracked test file is edited. No `@Ignore`, no `Assume` in this story's files.

### Session 1 ends at 2026-11-21T17:14Z (hand-over block, plan 5.1)

- **Last finished step:** I7 (I0, I1, I1b, I2, I3, I4, I5, I6, I7 all complete).
- **Next step: S2-0** (resume, no Gradle), then I8 (mutations), I9, I10, I11. Session 2 should start within two weeks (the `<NAME>_NEW` blobs are
  unreachable loose objects; the pristine copies are rebuilt from them).
- **START** = `fd70325ac851febe8447e428ed0192a10710a89d`.
- **The seven blobs:** SBW_NEW `c48dcc5b0d386c5d803e3a7a2f1bb30077032f6a`, LVC_NEW `f8e920a6f76251ee70e5b35f19e018646b667ecb`,
  DTP_NEW `38de99619791a23222c6db1b26f6e49a6a8ae2bb`, BQB_NEW `43a23c4b0f2360451f73958bfd3fea4f015976a7`,
  BIF_NEW `6af6f4551e551b23bc056a08afef53e694a4900d`, BW_NEW `ba667c4365993121fa91520a813ba84cdc5ae8d5`,
  RW_NEW `dc84c4f50f9c49740ddf49cad2f4ac4a39f5f281`.
- **PROD_DIFF** = `63a0f8fc078aa754f8d0d68b384a6f7c2011a2f3`.
- **Counts:** `C0` = 771 at `START`; this story's new tests 50 (771 + 50 = 821 at the end); Gradle total at the I0 gate 771, skipped 2;
  JaCoCo at I0: `service` 674/822 = 82.0 %, `preferences` 309/412 = 75.0 %. The I7 targeted run: 202 cases, 0 failures.
- **Tree:** no mutation in place, no Gradle run in flight, nothing committed or staged. `git status --porcelain -- app` lists six ` M`
  production files (`MailTransport.java`, `DataTypePreferences.java`, `BackupItemsFetcher.java`, `BackupQueryBuilder.java`,
  `BackupWorker.kt`, `RestoreWorker.kt`) and nine `??` (the two new production files `SmsBackupWindow.java` and
  `LateVisibleSmsCursor.java`, and the seven new test files), plus ` M README.md`. S2-0 step 2 therefore expects seven ` M` paths (six
  under `app/` plus `README.md`) and nine `??` paths.
- **Open items for the orchestrator before session 2:** see the session report (the per-run-limit exception was not applied; the R2
  message order; the D7 literal escape; `PreferencesTest` has 5 cases; the `jacoco_pkgs.py` output form; `HEAD` moved by a documents commit).

## Session 2 (partial: S2-0 and I8; stopped at the owner's request at a safe stopping point)

### S2-0 - Resume (2026-11-21T17:16Z to 17:19Z; no Gradle)

1. `git rev-parse HEAD` at the start: `3770b9a4fb83`; `git log --oneline START..HEAD`: one documents commit (`3770b9a4`, U-071 plan). `git log START..HEAD -- app README.md` prints nothing. (At the end of the session HEAD is `2f58f927`, 7 documents commits since START; the same `git log ... -- app README.md` prints nothing.) Not row D1.
2. `git status --porcelain -- app README.md`: the seven ` M` paths and the nine `??` paths, as expected.
3. The seven files' `git hash-object` equal the seven `<NAME>_NEW` blobs (all `OK`).
4. `git diff HEAD -- app/src/main | git hash-object --stdin` = `63a0f8fc078aa754f8d0d68b384a6f7c2011a2f3` = `PROD_DIFF`.
5. No `mutation-log.md` existed, so no `APPLYING` entry without a `restored` line.
6. `pristine/` rebuilt in this session's own work folder from the blobs (`--filters` for the five tracked files, `blob` for the two new LF files). **Substitution (binding comparison-tool rule):** the plan's `cmp` of each pristine copy with the working-tree file was done with `git diff --no-index --quiet <pristine> <file>`: exit 0 for all seven, with equal `sha256sum` values. Row D22 not fired.

### I8 - Mutations (26 ids, 37 runs, all finished; 2026-11-21T17:21Z to 19:38Z)

- `evidence/mutation-log.md` holds, for every run, a write-ahead `APPLYING` line (file, hash, edit, expected set), the observed set, `expected: matches`, `verdict` and a `restored` line with the blob, diff-hash and porcelain proof; a summary table closes it. Raw evidence per run: `evidence/mutations/<id>.txt`, `<id>-cases.txt`, `<id>-message.txt` (sanitised, 111 files).
- All 37 runs: the observed failing set equals the expected set as sets (M-L8 (a) against B2, B4, B19, B21, B25, B26 and M-L4 (a) against the plan's set plus B26, as the story's iteration-2 block binds). Rows D15, D16 and D23 did not fire. AC-24 (Record 18): every id detected, every one of the 50 tests fails under at least one mutation (computed from the cases files).
- **One environmental anomaly, M-L23:** `BackupQueryBuilderWindowTest` (Q1 to Q3) did not run in that run: `classMethod` failed with `IllegalStateException: Couldn't create lock file ...robolectric-download-lock` (Robolectric's artifact-resolver lock in the home area). Case count 47. S4, the listed test, failed as expected; the mutation touches nothing Q1 to Q3 call. Not re-run (D16: no re-run to get a different set). Not a decision-table row; reported.
- One refused first attempt, M-L9 (a): the plan's one-line text occurs twice in `BackupQueryBuilder.java`; the Edit refused it and changed nothing; the plan's two-line form was applied (one line changed by `git diff --no-index --numstat`).
- M-L8 (a), M-L16 (a) and others used the plan's text unchanged. Three runs of M-L13/others ran several minutes; Z1 (SIZE) in M-L13 (a) and (b) completed within the tool's time.
- Substitutions for `diff` and `cmp`: S2-0 step 6 only (above). None in I8.
- Process note (disclosed): the write-ahead line and the production edit of M-L1 were issued in one tool block, the log edit first; from M-L2 on they were separate calls. No mutation ever stayed in the tree: the run script restores the pristine file immediately after each Gradle call and the clean check ran after every entry.

### Session 2 ends at 2026-11-21T19:40Z (hand-over block, plan 5.1)

- **Last finished step:** I8, complete. All 26 ids (37 runs) are done, each detected and as expected: M-L1, M-L2 (i), M-L2 (ii), M-L3 (3 h), M-L3 (7 h), M-L4 (a), M-L4 (b), M-L5, M-L6, M-L7, M-L8 (a), M-L8 (b), M-L9 (a), M-L9 (b), M-L10, M-L11, M-L12 (a), M-L12 (b), M-L13 (a), M-L13 (b), M-L14 (a), M-L14 (b), M-L15, M-L16 (a), M-L16 (b), M-L17, M-L18 (a), M-L18 (b), M-L19 (i), M-L19 (ii), M-L20, M-L21, M-L22, M-L23 (S4 detected; Q1 to Q3 not run, environment), M-L24, M-L25, M-L26.
- **Next step: I9** (final gate, counts and file checks), then I10 (this log's closing sections), then I11 (hygiene scan, last). No mutation id remains; this is the safe stopping point "before I9".
- **START** = `fd70325ac851febe8447e428ed0192a10710a89d`.
- **The seven blobs (confirmed by `git hash-object` at 19:39Z):** SBW_NEW `c48dcc5b0d386c5d803e3a7a2f1bb30077032f6a`, LVC_NEW `f8e920a6f76251ee70e5b35f19e018646b667ecb`, DTP_NEW `38de99619791a23222c6db1b26f6e49a6a8ae2bb`, BQB_NEW `43a23c4b0f2360451f73958bfd3fea4f015976a7`, BIF_NEW `6af6f4551e551b23bc056a08afef53e694a4900d`, BW_NEW `ba667c4365993121fa91520a813ba84cdc5ae8d5`, RW_NEW `dc84c4f50f9c49740ddf49cad2f4ac4a39f5f281`.
- **PROD_DIFF** recomputed = `63a0f8fc078aa754f8d0d68b384a6f7c2011a2f3` (equal).
- **Counts so far:** `C0` = 771 at START; this story's new tests 50; working-tree count (`git grep --untracked -h "@Test" -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt'`) = 821; expected Gradle total at I9 = 821 (771 + 50 + Fd, Fd = 0 so far); JaCoCo at I0: `service` 82.0 %, `preferences` 75.0 %. No gate has been run in session 2.
- **Tree:** no mutation in place (the I8 clean check passed at 19:39Z), nothing half-edited, no Gradle run in flight (no java process of this session is running), nothing committed or staged. `git status --porcelain -- app README.md`: seven ` M` and nine `??` paths, as at S2-0. The plan's I8 tail ("At the end, a summary table") is written in `evidence/mutation-log.md`.
- **Resume with** S2-0 (steps 1 to 5; step 6 is not needed because no mutation follows), then I9.

## Session 3 (stopped at I9: the gate failed on dependency verification, row D17)

### S2-0 - Resume, steps 1 to 5 (2026-12-22T20:42:54Z; no Gradle)

1. HEAD `3be0073facb40a87a915e367870eb1eade2cd45b`; `git log START..HEAD` lists documents commits only; `git log START..HEAD -- app README.md` prints nothing. Not row D1.
2. `git status --porcelain`: this story's seven ` M` and nine `??` paths as expected, plus `evidence/` and this log. Not this story's: the modified U-070 story file and `sdlc/.skill-context.json`.
3. The seven `git hash-object` values equal the hand-over blobs. `MailTransport.java` and `README.md` also equal their I7 values.
4. `git diff HEAD -- app/src/main | git hash-object --stdin` = `63a0f8fc078aa754f8d0d68b384a6f7c2011a2f3` = `PROD_DIFF`.
5. `evidence/mutation-log.md`: each of the 37 entries has its `restored` line.
6. Not run (no mutation follows).

### I9 - Gate G (`I9-gates`, run at about 2026-12-22T20:43Z): FAILED

- `exit=1`, `BUILD FAILED in 18s`, JVM `25.0.5.1` (`evidence/I9-gates.txt`). The failure is at project configuration: `Dependency verification failed for configuration 'classpath'`, 4 artifacts, all from `MavenRepo`: `guava-parent-33.3.1-jre.pom`, `junit-bom-5.10.2.module`, `junit-bom-5.11.0-M2.module`, `kotlinx-coroutines-bom-1.8.0.pom`. No task ran: no tests, no JaCoCo, no APK, no class files compared.
- **Decision row D17** (gate not 0): stopped. Not re-run.
- **Read-only diagnosis after the stop** (no Gradle):
  - `git diff --quiet START -- gradle build.gradle settings.gradle app/build.gradle gradle.properties` exits 0: no build file or verification metadata differs from START.
  - Gradle's HTML report gives "Checksums are missing from verification metadata" for the 4 artifacts. It is not a checksum mismatch.
  - `gradle/verification-metadata.xml` has no entry for `guava-parent` 33.3.1-jre, `kotlinx-coroutines-bom` 1.8.0, or the two `junit-bom` `.module` files. It does list the two `junit-bom` `.pom` files, and the cached `.pom` files hash to exactly those values.
  - The files of these 4 artifacts in the Gradle cache are dated at the time of this run, so this run downloaded them from the repository (network use, disclosed).
  - Inference, not verified: the machine's Gradle cache was cleaned during the month between sessions, and the committed metadata lacks entries that only a fresh resolution asks for. The START gate (I0) passed with the cache of 2026-11-21. If so, any fresh checkout fails the same way, independently of this story.
- **Not done:** I9 steps 1 (formal clean check; S2-0 steps 3 to 5 cover its content), 2 (rest), 3 and 4; I10; I11. No count, coverage, class-byte, IC-1 or file check was taken in this session.

### Session 3 ends at 2026-12-22T20:44Z (hand-over block, plan 5.1)

- **Last finished step:** S2-0 steps 1 to 5. **Next step: I9**, from its start, after the orchestrator rules on the dependency verification failure.
- **START** = `fd70325ac851febe8447e428ed0192a10710a89d`. The seven blobs and `PROD_DIFF` are unchanged from the session 2 block above.
- **Counts:** as in the session 2 block (771 at START, 50 new, 821 expected); not re-taken.
- **Tree:** no production or test file edited in this session; no mutation in place; nothing committed or staged. New in this session: `evidence/I9-gates.txt` and this section. The frontmatter `verdict` stays empty because I10 was not reached.

## Session 4 (S2-0 steps 1 to 5, I9, I10, I11)

### S2-0 - Resume, steps 1 to 5 (2026-12-22T21:10:55Z; no Gradle)

1. HEAD `6739a619f77c41682457f6a37fec6d53d5c8519a`; `git log START..HEAD -- app README.md` prints nothing. `6739a619` ("Build: add eight missing checksum entries for dependency metadata") touches `gradle/verification-metadata.xml` and one research file only. It is another's commit, not this story's (orchestrator's ruling on session 3's stop; the product owner decided the fix): not row D1, not a stop.
2. `git status --porcelain`: this story's seven ` M` and nine `??` paths, plus `evidence/` and this log. Not this story's: the modified U-070 story file, `sdlc/.skill-context.json`, five untracked gate reports under `sprint-025/U-074` and `U-076`.
3. The seven `git hash-object` values equal the hand-over blobs; `MailTransport.java` and `README.md` equal their I7 values.
4. `git diff HEAD -- app/src/main | git hash-object --stdin` = `63a0f8fc078aa754f8d0d68b384a6f7c2011a2f3` = `PROD_DIFF`.
5. `evidence/mutation-log.md`: 37 `APPLYING` entries, 37 `restored` lines. Step 6 not needed (no mutation follows).

### I9 - Final gate, counts and file checks (2026-12-22T21:11:19Z to 21:18Z)

- **Session 3's record kept:** its `evidence/I9-gates.txt` is renamed to `evidence/I9-gates-attempt1.txt` (content unchanged); the names `I9-gates*` now hold this run.
- **Gate G** (`./gradlew -I <init script> --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport`, `MSYS_NO_PATHCONV` unset, one call, moved to the background by the tool and left until its completion notice): `U063-DAEMON-JVM: java.version=25.0.5.1`, `BUILD SUCCESSFUL in 5m 37s`, `exit=0`. `assembleDebug` was UP-TO-DATE; the test, coverage and release tasks are listed as run. No dependency-verification failure.
- **JUnit totals:** `files=87 tests=821 failures=0 errors=0 skipped=2` (I0: `files=81 tests=771 ... skipped=2`). Expected `771 + 50 + Fd` with `Fd` = 0: met. This story's 50 cases all PASS (`evidence/I9-story-cases.txt`).
- **JaCoCo LINE:** `service` 1024/1174 = 87.2 % (floor 70 %; I0 82.0 %); `preferences` 446/545 = 81.8 % (floor 65 %; I0 75.0 %). Verification passed; no floor, `limit` or `minimum` edited.
- **`MailTransport.class` SHA-256**, debug and release: `f2e34262...3a9`, equal to I0. **Substitution (binding comparison-tool rule):** the plan's `diff` of the I0 and I9 class files is `git diff --no-index --quiet`; `mt-classes-diff-exit=0`. Row D13 not fired.
- **Checks** (`evidence/I9-checks.txt`):
  - Counts: tracked count at HEAD 771; this story's files 50 (0, 3, 26, 1, 11, 3, 6); working-tree count with `--untracked` 821 = `C0` + 50. No foreign test commit, untracked or modified test file.
  - Own files: the 16 paths of `OWN`, this log and `evidence/`. No commit since START touches `OWN`.
  - `BackupQueryBuilder.java`: two hunks, old ranges `-13,0` and `-163,0`. `DataTypePreferences.java`: no hunk over old lines 59-66.
  - AC-4: one definition, `SmsBackupWindow.java:50`. IC-2: `BulkFetcher(` at `BackupWorker.kt:258` and `:473`. `display-exit=0`.
  - AC-25: against START the only listed change is `gradle/verification-metadata.xml`, all of it from `6739a619` (not this story's); the working tree shows no change to any of those paths. No k9 import added. No `@Ignore` or `Assume` in this story's files. Design and requirement directories: status empty; the log shows one document commit (`74b31759`), not this story's.
  - The plan's `git grep` lines over this story's files and `app/src/main` were run with `--untracked`; without it the uncommitted new files are not searched and the check passes on nothing.
  - HEAD moved to `e2a9df01` (Record 27, documents only) while the gate ran; nothing under `app/` or `README.md`. At that time the status also showed `sprint-025/U-074/plan.md` modified and an untracked `BUG-030` story: not this story's.
  - Decision rows fired in this session: none.
- **IC-1 account** (the search output is in `I9-checks.txt`; story IC-1 and plan section 9):
  - `BackupQueryBuilder.java:113` forward SMS read, unchanged; `:120`, `:145` MMS and call-log reads, unchanged.
  - `BackupItemsFetcher.java:51` new read by the fetch layer (once per fetch; the window and seed queries take it as an argument). Skip's SMS write is now `skipSms` then `setSmsWatermarkAndSeed` (`DataTypePreferences.java:177`).
  - `BackupWorker.kt:213` Skip for MMS and call log; `:266-267` first-run sentinel, unchanged; `:438` the write after a confirmed append, now `setMaxSyncedDateAfterAppend`; `:71`, `:299`, `:304`, `:400`, `:428` comments.
  - `RestoreWorker.kt:470-471` read and raise, unchanged (write-ahead record at `:464`).
  - `DataTypePreferences.java:66-76` read and write, unchanged; `:100-206` the new methods; `:218-222` `getMostRecentSyncedDate`, unchanged; `:225-229` `clearLastSyncData`, now also removes record and marker.
  - `Preferences.java:222`, `AdvancedSettings.java:230`, `StatusPreference.java:370`, `MainSettings.java:82`, `:94`: unchanged. `DataType.java:30-78`: key definitions. `SmsBackupWindow.java:22`: comment.

### I10 - Closing sections

## Summary

A backup now looks back 6 hours below the SMS watermark and uploads SMS that are not in a local record, so an SMS that becomes visible late is backed up once. The record is written in the same commit as the watermark; Skip and upgrade seed it, restore writes ahead, Reset clears it. SMS only. All of this is shown with unit tests over a provider double; nothing was run on a device or emulator.

## Files Modified

| Path | Why |
|------|-----|
| `app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java` | Record reads and single-commit writes; Reset clears record and marker |
| `app/src/main/java/com/zegoggles/smssync/service/BackupQueryBuilder.java` | Window and seed queries |
| `app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java` | Look-back, upgrade seeding, Skip seeding |
| `app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt` | Skip for SMS; record examined rows; watermark-and-record write |
| `app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt` | Write-ahead record before the insert |
| `app/src/main/java/com/zegoggles/smssync/mail/transport/MailTransport.java` | Javadoc only |
| `README.md` | AC-26 sentences |

## Files Created

- `app/src/main/java/com/zegoggles/smssync/preferences/SmsBackupWindow.java`
- `app/src/main/java/com/zegoggles/smssync/service/LateVisibleSmsCursor.java`
- `app/src/test/java/com/zegoggles/smssync/preferences/SmsBackupWindowTest.kt`
- `app/src/test/java/com/zegoggles/smssync/service/BackupQueryBuilderWindowTest.kt`
- `app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsBackupTest.kt`
- `app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsFixtures.kt`
- `app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsRegressionTest.kt`
- `app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsSkipResetRestoreTest.kt`
- `app/src/test/java/com/zegoggles/smssync/service/SmsBackupRecordSizeTest.kt`

## Test Results

Count at the start of this story: **771** (`C0`, taken at `fd70325ac851febe8447e428ed0192a10710a89d`), skipped 2. At the end, over the working tree with `git grep --untracked`: **821**; Gradle 821, 0 failures, 0 errors, 2 skipped. 50 added, none deleted or edited; no test added by another story in between.

- `SmsBackupWindowTest` (6): `ac4_lookBackIsSixHours`, `afterAppend_sms_maxOfStoredAndConfirmed_oneCommit_markerOnlyWhenSafe`, `clearLastSyncData_removesTheRecordAndTheMarker`, `entry_isTheDateAndAStableDigest_ofLengthPrefixedFields`, `recordRestoredSms_recordsOnlyRowsTheWindowCanReach`, `record_roundTrips_prunesAtOrBelowWatermarkMinusW_countsEntriesAbove`
- `BackupQueryBuilderWindowTest` (3): `seedQuery_sameBounds_noGroupClause_keyColumnsOnly`, `windowQuery_carriesTheForwardQuerysContactGroupClause`, `windowQuery_selectsWBelowTheWatermark_draftsExcluded_sortedByDate_noLimit`
- `LateVisibleSmsBackupTest` (26): `ac10_deathAfterTheServerConfirmed_onlyThatMessageTwice_oneCommitPerRowCarriesBoth`, `ac11_backupOfOnlyAnOlderLateRow_neverLowersTheWatermark`, `ac11_confirmedDateMinusOne_leavesTheWatermarkUnchanged`, `ac15_firstRun_sendsOnlyTodaysQuery_andUploadsEverySmsOnce`, `ac15_recordOnlyWritesKeepTheFirstRun_emptyFirstRunWritesTheSentinel`, `ac16_upgrade_firstBackupUploadsExactlyTheForwardRows_laterLateRowUploaded`, `ac18_mmsAndCallLog_keepTodaysQueries_noWindowQuery_lateRowsNotSelected`, `ac18_mmsWatermark_isWrittenAsToday_inSecondsAndOutright`, `ac19_onlyRowsWithinWAreReturned_oneExtraQuery_noExtraServerCall`, `ac20_pruning_entryWMinus1msBelowKeptAndSuppresses_entryExactlyWBelowRemoved`, `ac21_rowsTheConverterRejects_recordedAsExamined_lateSmsNotStarved_noLogin`, `ac22_logLinesCarryCountsOnly_noAddressOrBodyAnywhere`, `ac2a_limitN_nPlusOneLate_firstRunUploadsN_nextRunUploadsTheLast`, `ac2b_lateRowsCountAgainstTheLimit_mmsBudgetReducedByExactlyThatNumber`, `ac2c_alreadyBackedUpWindowRows_areNotCountedAgainstTheLimit`, `ac3_lateDraftAndOutOfGroupNotUploaded_inGroupUploaded_windowCarriesTheSameClauses`, `ac5_lateRowAtWMinus1msBelowTheWatermark_isUploaded`, `ac5_rowExactlyWBelowTheWatermark_isNotReturnedByTheProvider`, `ac7_runsWithALateRow_noRowIdentityOrTripleTwice`, `ac8_rowWhoseTypeChangesFromOutboxToSent_isNotAppendedAgain`, `ac9_appendFails_nothingSaved_rowsUploadedByTheNextBackup`, `ac9_cancelledDuringTheAppend_nothingSaved_rowsUploadedByTheNextBackup`, `ac9_loginFails_nothingSaved_rowsUploadedByTheNextBackup`, `ac9_openFolderFails_nothingSaved_rowsUploadedByTheNextBackup`, `ic2_xoauthRetryPath_alsoRunsTheLookBack`, `race_restoreRecordsAndInsertsWhileTheQueriesRun_restoredRowsNotUploaded`
- `LateVisibleSmsRegressionTest` (3): `ac1_lateVisibleSms_afterBackupsInBetween_isUploadedOnce`, `ac1_lateVisibleSms_isUploadedOnceByTheNextBackup`, `ac6_inOrderSequence_isTheStartCommitSequence`
- `LateVisibleSmsSkipResetRestoreTest` (11): `ac11_skip_stillSetsTheWatermarkOutright`, `ac12_skipWithoutSms_leavesTheSmsWatermarkAndRecordUntouched`, `ac12a_skip_everySmsVisibleAtSkip_isNeverUploaded`, `ac12b_skip_smsHiddenAtSkipAndReleasedWithinW_isUploadedOnce`, `ac13_reset_backupThenUploadsEveryVisibleSmsOnce_withTheLimit`, `ac13_reset_thenSkip_nothingVisibleIsUploaded`, `ac14a_restoreFromTheServer_laterBackupUploadsNoneOfTheRestoredSms`, `ac14b_deathAfterTheInsertBeforeTheWatermarkIsRaised_rowNotUploaded`, `ac14c_lateRowBeforeARestoreThatRaisesTheWatermark_isUploaded`, `ac17_androidBackupToAnotherPhone_firstBackupThereUploadsNothingAlreadyBackedUp`, `ac17_androidBackupToAnotherPhone_smsTheOldPhoneNeverUploaded_isUploaded`
- `SmsBackupRecordSizeTest` (1): `ac20_twoHundredBackupsOfFifty_recordAfterThe200thNoLargerThanAfterThe2nd`

Mutations (AC-24): 26 ids, 37 runs, all detected (`evidence/mutation-log.md`).

## Regression Results

No existing test file is edited. The full suite passes at I9, including the pinned classes. AC-1 failed on the start commit and passes now (`evidence/I1-red-message.txt`, `I1-start-confirm.txt`); the AC-6 in-order literal was recorded on the start commit (`I1-ac6-capture.txt`) and passes unchanged.

## Integration path

- `BackupWorker.doWork` -> fetch and backup (`BulkFetcher`, `BackupWorker.kt:258`; XOAuth2 retry `:473`) -> `BackupItemsFetcher.getItemsForDataType` (`:45`) -> `getSmsItemsWithLookBack` (`:71`) -> `buildSmsSeedQuery` / `buildSmsWindowQuery` / `LateVisibleSmsCursor.of` (`:77`, `:85`, `:137`).
- `doWork` -> `executeSkip` (`BackupWorker.kt:198`) -> `skipSms` (`BackupItemsFetcher.java:150`).
- Backup loop -> `appendBatchAndUpdateWatermark` (`BackupWorker.kt:417`) -> `setMaxSyncedDateAfterAppend` (`DataTypePreferences.java:106`); rejected row -> `recordExaminedSms` (`BackupWorker.kt:367`).
- `RestoreWorker` -> `insertSmsValues` (`:447`) -> `recordRestoredSms` (`:464`).
- `MainSettings.java:82`, `:94` -> `clearLastSyncData` (`DataTypePreferences.java:225`).
- No registry or dispatch map changes. No existing signature changes; the constructors of `BackupItemsFetcher` and `BackupQueryBuilder` are unchanged.

## Capabilities Inventory

Written at I10, after the implementation and not before it (no earlier session wrote this section). It covers the modified functions.

| Capability of the start-commit code | State |
|---|---|
| One query per data type through `getItemsForDataType` | RETAINED, `BackupItemsFetcher.java:57`; SMS above watermark 0 takes the look-back path, `:53` |
| Forward SMS query text, sort, limit, group clause; MMS and call-log queries | RETAINED, `BackupQueryBuilder.java:104-148` (hunks show no edit) |
| Per-run budget shared across types | RETAINED, `BulkFetcher.java:26` unchanged |
| Newest-date query for Skip | RETAINED, `BackupItemsFetcher.java:151`, `:185` |
| Skip sets each type's watermark without IMAP; `SecurityException` gives `missing_permission` | RETAINED, `BackupWorker.kt:207-221`; SMS through `skipSms` |
| Skip and finish log lines and result data | RETAINED, `BackupWorker.kt:199`, `:223-224` |
| Rows that convert to nothing: warning, item count reduced, progress emitted | RETAINED, `BackupWorker.kt:363`, `:369`, `:374-379` |
| Calendar sync for call log; `closeFolders` in `finally` | RETAINED, `BackupWorker.kt:357-359`, `:388-390` |
| BUG-010 order: open, append, then write | RETAINED, `BackupWorker.kt:429-438` |
| Watermark written per row with `commit()`; MMS in seconds | RETAINED, `DataTypePreferences.java:75-76`, `:109`; SMS changed on purpose to never move down (AC-11) |
| Restore type filter and duplicate guard | RETAINED, `RestoreWorker.kt:456-459`, `:603` |
| Restore id tracking, watermark raise, checkpoint order, interceptor | RETAINED, `RestoreWorker.kt:467`, `:468-472`, `:476`, `:479` |
| Reset and account removal clear every watermark | RETAINED, `DataTypePreferences.java:225-229` |

Nothing is removed and nothing is a regression. The two deliberate changes of behaviour are AC-23's; the two stated differences are below.

## Contract Adherence

The story's `integration_contracts` is empty. `MailTransport` (CNTR-MODERNIZATION-007) is used as it is: no signature change; its file has a Javadoc change only, with identical class bytes.

## Notes

### Declared items

- **Upgrade (empty record):** a watermark without the marker means an installation from before this story. The first SMS fetch records the SMS visible now within 6 hours below the watermark and writes the marker, so none of them is uploaded again; an SMS that becomes visible afterwards is uploaded. A message the earlier version lost stays lost.
- **Largest expected record** (about 31 bytes per entry): under 100 entries, about 3 KB, in normal use; 1,000 messages in 6 hours about 31 KB; 5,000 about 155 KB (not measured).
- **Cumulative write cost:** each uploaded row rewrites the preferences file, record included. Over a large first backlog the record follows the watermark, so it stays at the 6-hour density (about 31 MB of added writing for 20,000 SMS, estimate). A burst of n messages within 6 hours in one run adds about 31·n²/2 bytes: 15.5 MB at 1,000, 388 MB at 5,000. Computed, not measured.
- **Departures from the story's suggested mechanism** (plan 2.2): (1) entries separated by commas, not line breaks; (2) restore prunes against the stored watermark; (3) rejected rows above the watermark are recorded too; (4) the watermark guard is in the fetch layer only; (5) the forward cursor is returned unchanged when nothing is late or filtered; (6) the record is read twice per fetch; (7) the digest input is UTF-16 code units, big-endian.
- **Stated differences for the next requirements pass:**
  - "rows the converter rejects are recorded and are not looked at again, also if the contact-group rule is changed later";
  - "rows the SQL contact-group clause excludes are never recorded, so widening the group uploads the matching SMS of the last 6 hours, which is the opposite of the rows the converter rejects".
- **AC-22 scope** (Record 18): the lines this story adds or changes. The two existing VERBOSE lines (`PersonLookup.java:76`, `MessageGenerator.java:311`) go to a separate bug.
- **Privacy of the record:** app-private preferences, carried by Android's own backup. A holder of the file learns the times and number of the SMS of the last 6 hours (dates in clear), can recover a short guessable text such as a 6-digit code by trying the code space (needs address and body), and can confirm a guessed pair. It holds no address and no text. **Key stretching:** not used; it would cost about 10 ms per entry on every run and only delay the guess of a short code; a secret key that does not travel with the file would break AC-17.
- **`MailTransport` Javadoc:** corrected, comment only.
- **IC-4:** not run.
- **Hand-over blocks:** end of sessions 1, 2 and 3 above; session 4 is the last.

### Limitations

- **Per-run limit:** rows taken can exceed the per-run limit by the number of entries a concurrent backup or restore prunes between the two record reads; at most one duplicate per such row, never a loss. The plan's code stands (orchestrator's decision).
- A concurrent restore's pruning has the same bound, and two backups that select the same row before either commits upload it twice (as today for forward rows).
- A message shown 6 hours or more after its date is not guaranteed. Recovery of earlier losses is out of scope.

### Deviations, all sessions

1. Row D7: two `.replace` calls in the AC-6 capture generator, test text only, assertions unchanged (session 1).
2. R2's failure message on the start commit reads `SMS queries of the run: []`, because the message string is built before the run (session 1).
3. `PreferencesTest` has 5 cases; the plan says 3.
4. `jacoco_pkgs.py` prints dotted package names; the sanitiser `--grep` was adjusted.
5. M-L9 (a) applied in the plan's two-line form after the one-line text was refused as not unique (session 2).
6. M-L1: write-ahead line and production edit issued in one tool block, the log edit first (session 2).
7. M-L23: Q1 to Q3 did not run (Robolectric lock-file error); S4 detected it; not re-run (session 2).
8. Session 3's gate failed on dependency verification (4 artifacts, checksums missing from the metadata; row D17) and nothing was changed; fixed outside this story by `6739a619`.
9. `diff`/`cmp` substitutions: S2-0 step 6 (session 2) and the I9 class comparison (session 4), both `git diff --no-index --quiet`. None in sessions 1 and 3.
10. I9 `git grep` lines run with `--untracked`; session 3's gate record renamed to `I9-gates-attempt1.txt` (session 4).
11. The Capabilities Inventory was written after implementation.

### Not verified

- That Android 17 hands over a withheld SMS with its original date, that a backup runs at release, and the length of the delay (S5-I1).
- Any device or emulator behaviour, including the real SMS provider (for example whether it normalises address or body on a restore insert).
- Atomicity of `commit()` under a process kill, and `SharedPreferencesImpl` on API 36 and 37.
- Two real workers or threads overlapping.
- Record size and commit cost at the stress case.
- Code review and security review of this diff (not this step's).

### For the orchestrator - commit paths

- Code and documents (16): the 7 paths of "Files Modified" and the 9 of "Files Created".
- Workspace: `sdlc/artifacts/build/sprints/sprint-024/U-070/evidence/` (whole folder) and `sdlc/artifacts/build/sprints/sprint-024/U-070/implementation-log.md`.
- Not this story's, leave out: the U-070 story file, `sdlc/.skill-context.json`, sprint-025 files and the BUG-030 story.
- AC-25 and verification step 12 read `git diff --name-only <start>..HEAD`: it lists `gradle/verification-metadata.xml` because of `6739a619`.

## Runtime Claims

All probes are unit tests under Robolectric in one JVM. Probe command for each, run at I9: `./gradlew -I sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools/junit-xml.init.gradle --console=plain :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport` (`BUILD SUCCESSFUL in 5m 37s`, `exit=0`). Result lines are quoted from `evidence/I9-story-cases.txt` (class prefix `com.zegoggles.smssync.service.` omitted) and `evidence/mutation-log.md`.

1. **Claim:** a death after the server confirms and before the save re-sends only that message; watermark and record are one commit.
   - **Class:** crash/interrupt resilience
   - **Probe design:** the transport records the second append and throws; a counting preferences wrapper counts commits; two more backups run. A thrown exception stands for process death: same persisted state, no process is killed.
   - **Probe command + raw output:** command above. `LateVisibleSmsBackupTest#ac10_deathAfterTheServerConfirmed_onlyThatMessageTwice_oneCommitPerRowCarriesBoth PASS`; M-L11 `failed 3: B10, B12, B13`, M-L12 (a) and (b) `failed 2: B13, W4`.
2. **Claim:** a failure before confirmation (folder open, append, login, cancellation) saves nothing for the row, and the next backup uploads it.
   - **Class:** crash/interrupt resilience
   - **Probe design:** the transport throws at each of the four points; watermark and record compared before and after; next backup checked.
   - **Probe command + raw output:** command above. `ac9_openFolderFails_... PASS`, `ac9_appendFails_... PASS`, `ac9_loginFails_... PASS`, `ac9_cancelledDuringTheAppend_... PASS`; M-L11 fails B10 and B12. B9 and B11 stop before the place M-L11 moves the write to, so no logged mutation shows their "nothing saved" assertions failing.
3. **Claim:** a restore that dies after the insert and before the watermark raise does not cause the row to be uploaded.
   - **Class:** crash/interrupt resilience
   - **Probe design:** the provider double stores the row and throws from `insert`; the production restore loop and then `doWork` run.
   - **Probe command + raw output:** command above. `LateVisibleSmsSkipResetRestoreTest#ac14b_deathAfterTheInsertBeforeTheWatermarkIsRaised_rowNotUploaded PASS`; M-L16 (b) `failed 1: S8`, M-L17 `failed 2: B26, S8`.
4. **Claim:** a restore that records and inserts rows while a backup's queries run does not cause them to be uploaded.
   - **Class:** concurrency/races
   - **Probe design:** a hook performs the restore's two steps at the start of each query. This fixes the interleaving on one thread; visibility across threads rests on the preferences object's lock (Android 10 code read, not probed).
   - **Probe command + raw output:** command above. `LateVisibleSmsBackupTest#race_restoreRecordsAndInsertsWhileTheQueriesRun_restoredRowsNotUploaded PASS`; M-L26 `failed 1: B26`.
5. **Claim:** a message visible less than 6 hours below the watermark is uploaded however late the backup runs; one exactly 6 hours below is not selected.
   - **Class:** timing/expiry
   - **Probe design:** fixed dates; the selection reads the watermark, never the clock.
   - **Probe command + raw output:** command above. `ac5_lateRowAtWMinus1msBelowTheWatermark_isUploaded PASS`, `ac5_rowExactlyWBelowTheWatermark_isNotReturnedByTheProvider PASS`; M-L3 (3 h), M-L3 (7 h) and M-L4 detected.
6. **Claim:** when two backups, or a backup and a pruning restore, overlap, no SMS is lost and the cost is at most one duplicate per row. **UNVERIFIED.**
   - **Class:** concurrency/races
   - **Escape-hatch justification:** reasoned from the code (plan 2.7 and 2.9); no test runs it. A narrower probe with the provider double's query hook looks feasible; it is not among the plan's tests, and this session may not add test code.
7. **Claim:** a process kill during `commit()` leaves the old or the new preferences file, never a mix. **UNVERIFIED.**
   - **Class:** crash/interrupt resilience
   - **Escape-hatch justification:** needs a process killed inside the file write on a device or emulator; Robolectric has one JVM and no such kill point, and this story runs no device. The platform code was read for Android 10 only.

## Phase Completion Report
---
story_id: "U-070"
phase: "implementation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-024/U-070/implementation-log.md"
story_status: "in-progress"
current_build_phase: "review"
files_changed:
  - README.md
  - app/src/main/java/com/zegoggles/smssync/mail/transport/MailTransport.java
  - app/src/main/java/com/zegoggles/smssync/preferences/DataTypePreferences.java
  - app/src/main/java/com/zegoggles/smssync/preferences/SmsBackupWindow.java
  - app/src/main/java/com/zegoggles/smssync/service/BackupItemsFetcher.java
  - app/src/main/java/com/zegoggles/smssync/service/BackupQueryBuilder.java
  - app/src/main/java/com/zegoggles/smssync/service/BackupWorker.kt
  - app/src/main/java/com/zegoggles/smssync/service/LateVisibleSmsCursor.java
  - app/src/main/java/com/zegoggles/smssync/service/RestoreWorker.kt
  - app/src/test/java/com/zegoggles/smssync/preferences/SmsBackupWindowTest.kt
  - app/src/test/java/com/zegoggles/smssync/service/BackupQueryBuilderWindowTest.kt
  - app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsBackupTest.kt
  - app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsFixtures.kt
  - app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsRegressionTest.kt
  - app/src/test/java/com/zegoggles/smssync/service/LateVisibleSmsSkipResetRestoreTest.kt
  - app/src/test/java/com/zegoggles/smssync/service/SmsBackupRecordSizeTest.kt
tests_run: 821
tests_passed: 819
errors: []
---

Hygiene scan: step I11, result in `evidence/I11-scan.txt`
## Correction by the orchestrator, 2026-12-22 (after the gates; decision appendix, Record 28, ruling 91)

Runtime claim 6 of this log and its limitation on the per-run limit say that overlapping runs cost "at most one duplicate per such row, never a loss". That is too strong. A probe run while the six follow-up tests were written (`evidence/followup-tests-log.md`) showed that, with a per-run limit set, a restore that prunes the record and raises the watermark by several hours during a backup can leave a late SMS more than six hours below the raised watermark, so that it is never uploaded. The code review's delta section confirms the account. The case is item 8 of BUG-031. Nothing else in this log is changed.

<!-- LOG-END -->

