---
artifact_type: gate-result
story_id: "U-075"
gate: plan-review
gate_id: "plan-review"
checkpoint: plan-gate
verdict: PASS
iteration: 2
amendment: "A1"
agent: "Solution Architect (separate instance, plan-review)"
timestamp: "2026-12-22T22:32:16Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-024/U-075/plan.md"
base_commit: "e1123ecbfecf18938e65326791f67ba5fd8ff336"
blockers: 0
observations: 4
superseded_iterations:
  - iteration: 2
    amendment: null
    verdict: PASS
    timestamp: "2026-11-21T18:25:52Z"
    base_commit: "f731e70cc676094de5afa83fe6d7bfd24be10583"
    blockers: 0
    observations: 5
  - iteration: 1
    verdict: FAIL
    timestamp: "2026-11-21T17:41:58Z"
    base_commit: "acc50c94c1c635685164518731ab1b217dca76f2"
    blockers: 6
    observations: 9
---

# Gate Report: gate-result — U-075

## Gate: plan-review @ plan-gate

Verdict: PASS (iteration 2 with Amendment A1, delta re-check)

## Amendment A1 — Summary

**Scope.** I re-checked only what Amendment A1 changed and anything it could break: the A1 table, section 5.4, step I3a, rows D36 to D40, self-tests 14.21 to 14.24, and the test blobs and counts. The rules were as before. The coordinator allowed me to read the three production files under `app/src/main` and the two test files under `app/src/test` in the working tree (the developer has stopped). I read nothing under `app/build`. I ran no Gradle, build, test, device or network command and did not call `diff` or `cmp`. Scratch work stayed outside the repository.

`HEAD` is `e1123ecb`, and the start commit is `806b0f99`. In the working tree, the three production files hash to the fix blobs (`3f2f0c76…`, `9be01b15…`, `0782f85f…`). The two test files hash to the iteration-2 blobs (`3e3ea62b…`, `e69175c6…`), which is the state at the stop.

**Result: the amendment is correct and complete, and I found no blocker.** Four observations follow; each can only cause a false stop or is a matter of wording.

## Amendment A1 — Checks

**1. The cause and the fix are confirmed in the cached artifact.** The cached `work-testing-2.9.1.aar` is still present. `unzip` is missing today, so I used the `classes.jar` I extracted from that artifact in the first review and read it with `javap -c -p`:
- The constructor `TestListenableWorkerBuilder(Context, Class)` stores `iconst_1` into `mRunAttemptCount`. Its other defaults are a random `UUID` id, `Data.EMPTY`, `emptyList()` tags, new `RuntimeExtras`, the default worker factory, `InstantWorkTaskExecutor` with its serial executor, `TestProgressUpdater` and `TestForegroundUpdater`. That is exactly section 5.4 and ledger row L7.
- The Kotlin factory `TestListenableWorkerBuilderKt.TestListenableWorkerBuilder$default` also defaults the attempt to 1 (`iconst_1`, `istore_3`) and passes it to `setRunAttemptCount`.
- `setRunAttemptCount(int)` only stores its argument (`iload_1`, `putfield mRunAttemptCount`).

So a `.setRunAttemptCount(0)` chained after the factory and before `build()` wins. That is where both amended builders place it: after `.setTags(tags)` in `foregroundTestBackupWorker`, and after `.setForegroundUpdater(updater)` in `restoreWorker`.

**0 is right.** AC-2, AC-3 (a) and AC-6 name the `attempt=0` starting line, and a first run in WorkManager has attempt 0.

**No outcome depends on 0 against 1.** Both fixed workers read `runAttemptCount` only at the top of `doWork` (`BackupWorker.kt:133-148`, `RestoreWorker.kt:151-163`). `BACKOFF_INITIAL_SECS = 30L` and `BACKOFF_MAX_SECS = 300L` (`WorkManagerScheduler.kt:102`, `:110`). With 1, `30 shl 1` = 60 ≤ 300, so the cap check falls through. With 0, it is skipped. Either way the run goes on to the starting line and the `try`, and only the logged attempt differs. No test asserts a retry count or a backoff line.

**2. The new blobs match, and each file differs by exactly the inserted line.** I extracted the first fenced block after each marker, written LF:

| File | Blob | Lines | F-34 variant |
|------|------|-------|--------------|
| T1 | `4eddf9226a10d3b311334e430eea5a08dbdb0fe0` | 518, 13 `@Test` | `9d1bd53b4bbae48fff2842f465a2a613a389e28a` |
| T2 | `9dfebdfcbd6b79c4ef2d79863dbe1507593b9537` | 175, 5 `@Test` | `a4a90814c9e8debe6a93f5b3fee734dedd386d9a` |

All four equal the plan's values. Against my iteration-2 extractions, `git diff --no-index --numstat` gives `1 0` for each file. The only hunks are `@@ -158,0 +159 @@` (T1, after `.setTags(tags)`) and `@@ -171,0 +172 @@` (T2, after `.setForegroundUpdater(updater)`). Each inserted line is `.setRunAttemptCount(0) // a first run, as WorkManager starts it; the builder's default is 1`.

I also applied I3a step 2's two Edits to copies of the on-disk test files (LF, 0 CR). Each `old_string` occurs once, as a whole line, and the results are the same two blobs (14.21 reproduced).

The other seven embedded files still hash as in iteration 2. `3e3ea62b` and `e69175c6` remain in three places, all records, none an expected value:
- `:89`, the iteration-2 table, marked "superseded by Amendment A1";
- `:2475`, row 14.1, "(iteration 2: …)";
- the plan's own Phase Completion Report notes.

I1 step 2, I3a step 2 and 3.4 carry the new blobs.

**3. Section 5.4's reading of the other defaults is right, and I found no other assertion that depends on an unset default.** In the fixed workers and the helper, the only reads of worker parameters are:
- `runAttemptCount` (now set);
- `tags` (`BackupWorker.kt:521`, always set by `foregroundTestTags`; the untagged case carries the class name only and resolves to `BROADCAST_INTENT`);
- `inputData` (`RestoreWorker.kt:229`, inside `executeRestore`, after `create()`, which throws in every restore test, so it is never reached).

The id is passed to the updaters, which ignore it. The progress updater completes at once. Runtime extras and executors are not used, because the tests call `doWork()` directly. `applicationContext` is the builder's context. The test texts set the worker factory, the tags, the updater where needed and now the attempt. Each `attempt=0` assertion (F1, F3, F6, R2 by `hasDebugLine`) now matches what the workers write.

Section 5.4 cites some lines in start-commit numbering and some in post-fix numbering (O-1).

**4. I expect all four stopped tests to pass after their starting-line assertion.** I read them against the fixed workers in the working tree, the committed U-070 code at `HEAD`, and the extracted T1 and T2:
- **F1** `manual_foregroundRefused_continuesAndBacksUp`: **pass**. Its remaining check, `assertNoFixtureValueLogged`, runs over the same run as F2, which passed it on the fix in the stopped run. The only extra entry is the helper's warning, which carries a class name only.
- **F3** `skip_foregroundRefused_sameOutcomeAsAllowed`: **pass**. No passing test has yet covered the Skip path's logs under the privacy check, so I read them at `HEAD`. After the clear before the refused Skip, the run logs the warning and the starting line `type=SKIP, attempt=0`. It then logs "SKIP backup — marking max synced dates without IMAP", `BackupItemsFetcher: look-back seeded %d SMS already on the phone (skip)` (`BackupItemsFetcher.java:156-157`, a count), possibly "error querying DB" for an unregistered provider (no fixture value in its text), and "SKIP complete". `DataTypePreferences`, `SmsBackupWindow` and `LateVisibleSmsCursor` log nothing. No body, address, folder or account name is formatted into any of these.
- **F6** `automaticTypes_doNotRequestForeground`: **pass**. For each of the four cases: 0 foreground requests (the fix), one `create()` (the failing factory throws `MailException` once; no refresh path), the starting line with `type=INCOMING|REGULAR|BROADCAST_INTENT|BROADCAST_INTENT, attempt=0`, and `Result.retry()`. F7 passed the same four cases with the same factory in the stopped run.
- **R2** `restore_foregroundRefused_continues`: **pass**.
  - The run is `FOREGROUND`, then `CREATE` (`MailException`, `Result.retry()`), and then the starting line `RestoreWorker.doWork: starting restore, attempt=0` (`RestoreWorker.kt:163`).
  - The warning appears once: WARN, tag `SMSBackup+`, text `RestoreWorker: foreground start not allowed; continuing without the foreground (ForegroundServiceStartNotAllowedException)`, no throwable.
  - No `SMSBackup+` ERROR entry: the `MailException` branch logs at WARN.
  - No message contains `backup-owner`. `setImapUser` writes no log (F2 passed the same check after the same call), and the `MailException`'s own text is in the throwable, which this check does not read.

**5. Step I3a is sound, and I reproduced self-test 14.23 in a scratch repository of my own.**
- **Order.**
  - Step 1 proves the state (`app-start-head-exit`, porcelain, `sha256sum` saved, blobs written with `-w`, copies in `$A1/`).
  - Step 2 amends the tests while the fix is still in place.
  - Step 3 reaches the start state and proves it.
  - Step 4 is the red run, and D39 says "Do step 5 first".
  - Step 5 restores from the blobs and proves it with `sha256sum -c`, the blobs, the text check, the numstat and the porcelain.
  - Step 6 is the green run.
- **The window.** The APPLYING marker with its recovery line is written into the implementation log before step 3, and the `restored` line after step 5. Every failure row between them (D38, D39) restores first. D40 retries from `$A1/` once and then stops without a green run or I4. So no session can end with the workers in the start state and only the log's word for where the fix is: the log records it, and the blobs are in the object store. The resume checks do not yet name the marker (O-2).
- **Line endings.**
  - `git cat-file --filters "$START:<path>"` and `--filters --path=<path> <blob>` write CRLF for the workers under `core.autocrlf true`.
  - `git cat-file blob` writes the helper LF.
  - `sha256sum -c` decides on the raw bytes.
- **14.23 re-run.** My scratch repository had `core.autocrlf true`, and its start was the two start blobs written as CRLF working files and committed. I copied the five working-tree files in.
  - Step 1: porcelain is the five paths; the `sha256sum` prefixes are `af36208f`, `e79f58ab`, `6b652403` (the developer's values); the blobs are the fix's.
  - Step 3: `ba667c43…` and `dc84c4f5…`, `helper-absent`, `main-is-start-exit=0`, porcelain exactly the two `??` test files.
  - Step 5: three `OK`, `sha-check-exit=0`, the fix blobs, `10 6` and `5 5`, the five paths.
  - Negative: restoring the helper with `--filters` gives other bytes (`011ec7cc…` against `6b652403…`), which `sha256sum -c` catches.

  My first scratch repository committed LF working files. It showed ` M` for content-identical CRLF workers in step 3 ("needs update": the index recorded the LF size). That is an artifact of that setup, not of the real checkout (O-3).
- **Rows D36 to D40** cover every expected value of steps 1 to 5, and each is cited in its step. In D39 and D40 the restore comes before any stop. D37 keeps the fix in place. D38 has no red run.

**6. Failing sets and counts.**
- **Unchanged tables.** The rows of the mutation table hash to the same value as in iterations 1 and 2 (`471ef318…`), and so do the rows of test table 5.1 (`3e4a09d0…`).
- **Spot-checks.** All three sets are unchanged with attempt 0:
  - M-F2 {F9, F10, F12, F13, R3, R4, R5}. F1, F3 and R2 now reach `attempt=0` and pass, because the refusal is still caught and logged with the same text. F6 is unaffected.
  - M-F4 {F6, F7}. F6 fails at its first assertion, "INCOMING: foreground requests", before the starting line. F1, F3 and R2 are user-started or restore and are unaffected.
  - M-F5, 10 tests {F1, F3, F4, F5, F8, F9, F10, F11, F12, F13}. F6, F7 and R1 to R5 pass with attempt 0. F1 and F3 fail at the warning, before or regardless of the starting line.

  This confirms the planner's point: with attempt 1, F1, F3, F6 and R2 would have failed under every injection, so the sets as derived hold only with attempt 0.
- **Counts.** 18 tests, 12 injections, and 16 + 2 = 18 Gradle runs (I3a steps 4 and 6; 15 left at resume). Section 4.9 lists `A1-checks.txt`, `I2-red-a1-{cases,messages}.txt`, `I3-green-a1-cases.txt` and the stopped run's `I3-green-messages.txt`: 7 + 1 + 2 + 3 + 4 + 1 + 25 + 7 + 1 = 51 evidence files, plus 1 log and 6 tools, makes **58**, as stated.

## Amendment A1 — Observations (ruling 73: false stops or wording only)

**O-1. Mixed line numbering.** The A1 table's `BackupWorker.kt:128-137` and 5.4's `BackupWorker.kt:128` and `:517` are start-commit lines. In the fixed file the same text is at `:133-141`, `:133` and `:521`. 5.4's `:148` and `RestoreWorker.kt:163` are post-fix. The text is unambiguous, so this is wording only.

**O-2. The resume checks do not name I3a's marker, and `$A1/` is session scratch.** The 4.10 resume checks look for open `APPLYING` entries in `mutation-log.md` only. I3a's `I3a RED-RERUN APPLYING` line is in the implementation log, and `$A1/fixed.sha256` and the `$A1/` copies live in the session's work folder.

If a session is lost between steps 3 and 5, the next session's porcelain check (two paths instead of five) and I4's D35 stop it: a false stop, not a false pass. The recovery is fully possible from the blobs (written with `-w`) and the `sha256sum` values in the implementation log.

Suggested line for 4.10: "an `I3a RED-RERUN APPLYING` line without `I3a restored` → run I3a step 5 first, checking the `sha256sum` values against the implementation log's table".

**O-3. Step 3's porcelain depends on the index stat.** The expected porcelain of exactly two `??` files depends on the index recording the CRLF size of the start files. That holds in this checkout: the entries were last refreshed from the CRLF start files, and editing does not refresh them. If it ever did not hold, git would show ` M` on content-identical files, which leads to D38, then step 5, then a stop. That is a false stop only. `main-is-start-exit` and the two blob checks are the content proofs.

**O-4. Step 4's byte comparisons.** Step 4 compares the I2 and I2-a1 cases and messages files byte for byte with `git diff --no-index --quiet`. Both sides are written by the same tools in the same way (redirected Python stdout and `sanitize.py`), so the line endings match. Any message difference outside order or line numbers is a D39 stop after the restore. That is a false stop at worst.

## Amendment A1 — Archive-tool uses in the plan (`unzip` and `zipinfo` are missing today)

I did not run or propose a replacement. Only one **step** calls an archive tool:

| Where | Command | What it needs from the archive |
|-------|---------|--------------------------------|
| I6 step 4 (`plan.md:1819`, inside the release and dex checks; rows D24, D25) | `unzip -o -q app/build/outputs/apk/$v/*.apk 'classes*.dex' -d "$WORK/dex-$v"`, for `v` in `debug` and `release` | The bytes of **every** `classes*.dex` entry (`classes.dex`, `classes2.dex`, … for multidex) of each of the two APKs, written as separate files under their entry names into `$WORK/dex-debug/` and `$WORK/dex-release/`. They are read by the two `dexdump -d` loops that follow: the debug loop names each file (`basename`); the release loop concatenates the listings into `release-refs.txt`. No file list or other entry is needed. The `*.apk` glob assumes one APK per folder; the preceding `ls` line records the names. |

The other two mentions are **records of planning-time reads, not steps**: `:162` (L11, "`unzip -l` of the 34, 35, 24 and 29 jars") and `:2454` (Artifacts Consulted, "`javap`, `unzip -l`, `sha512sum`"). None of the six Python tools opens an archive (no `zipfile`). Neither does any section 9 command: `adb install` takes the APK itself. Self-tests 14.9 and 14.15 used D8 output, not an APK, so they did not depend on `unzip`. I did not check whether build-tools' `dexdump` accepts an APK as input.

## Amendment A1 — What I ran

- **The builder.** `javap -c -p` (JDK 25) on the `classes.jar` I had extracted from the cached `work-testing-2.9.1.aar` (artifact confirmed present by `Glob`): the builder's constructor, `setRunAttemptCount`, and `TestListenableWorkerBuilderKt`.
- **Hashes.** `git hash-object` of the three working-tree production files and the two test files. A marker-based extraction of all embedded files from the amended plan, with the F-34 variants; `git diff --no-index --numstat` and `-U0` against my iteration-2 extractions. The two I3a Edits simulated on copies of the on-disk tests.
- **Readings.** `grep` of the fixed workers for parameter reads. `git show HEAD:` of the Skip-path classes (log calls). `git rev-parse 806b0f99:` of the two workers.
- **14.23.** I3a steps 1, 3 and 5 in two scratch repositories (`core.autocrlf true`), plus the `--filters` negative for the helper.
- **Comparisons and the archive search.** SHA-256 of the two tables against my earlier values, and `grep` of the plan for archive tools.

## Amendment A1 — What I could not check

- The real green run (I3a step 6 is the proof; a failure there is D14).
- The real red re-run.
- Whether this checkout's index stat for the two workers is the CRLF size (O-3).

The rest is as in iteration 2.

---

## Iteration 2 (superseded in part by Amendment A1 above; kept as the record)

## Iteration 2 — Summary

**Scope.** Ruling 73 (Record 23) sets what I re-checked:
- my blockers B-1 to B-6;
- the planner's self-test table (section 14);
- everything iteration 2 added or rewrote, reviewed in full: section 9, the four orchestrator tools, rows D32 to D35, the release-dex check and the changed restore test file.

For the parts stated as unchanged, I checked the claim by hash and by comparing the text with iteration 1 (committed in `acc50c94`), rather than re-deriving everything. The rules were as before:
- no read of `app/` or `app/build` in the working tree;
- no Gradle, build, test, device or network command;
- no `diff` or `cmp`;
- scratch work only outside the repository.

`HEAD` is `f731e70c`, and `git diff --stat acc50c94 HEAD -- app` is empty.

**Result: all six blockers are closed, and I found no new blocker.** The five observations below can only cause a false stop or are matters of precision. Under ruling 73 they go to the plan's stop-and-amend route.

**The unchanged parts, checked:**
- **Production edits.** E-B1, E-B2 and E-R1, extracted by marker from the iteration-2 text, each occur once in `ba667c43…` and `dc84c4f5…`. The results are the same blobs as in iteration 1: `3f2f0c7678fab5a7ddf5d36581f2df32cd19a643` and `9be01b15210508393e750136ff127cc7eed3a968`.
- **The helper and the backup test file.** `WorkerForeground.kt` is `0782f85f…` and T1 is `3e3ea62b…`, as before.
- **Unchanged tables.** The rows of the mutation table (`| M-… |`) and the section 5.2 red-run text are byte-identical to iteration 1 (equal SHA-256 of the extracted lines). Of the `| F… |`/`| R… |` lines, only the risk-table rows R2 and R10 changed, and R15 is new. The test table 5.1 is unchanged.

## Iteration 2 — Blockers re-checked

**B-1 (blobs): closed.** I took the first fenced block after each file's marker line, wrote it LF, and hashed it with `git hash-object --no-filters` and with a SHA-1 of `blob <n>\0<data>`. The two methods agree. All nine files equal the plan's values:

| File | Blob | Lines |
|------|------|-------|
| `WorkerForeground.kt` | `0782f85f…` | 65 |
| T1 `BackupWorkerForegroundTest.kt` | `3e3ea62b…` | 517, 13 `@Test` |
| T2 `RestoreWorkerForegroundTest.kt` | `e69175c6…` | 174, 5 `@Test` |
| `oldtext_check.py` | `8d1158ec…` | 92 |
| `dex_refs.py` | `4f72cc2f…` | 19 |
| `ui_bounds.py` | `d034222c…` | 25 |
| `notif_check.py` | `0a7a889c…` | 29 |
| `dt_secs.py` | `75b37f0d…` | 13 |
| `ac12_run.py` | `6dc06eee…` | 66 |

The F-34 variants (one `@Config` line each) are `0145ee38…` and `9207950d…`, as stated. No stale iteration-1 value (`c7f765f0`, `c513ea18`, `7b5687be`) remains anywhere in the plan. I0 step 1 and I1 step 2 carry the new values.

**B-2 (section 9 against SC-1, SC-2, SC-3, SC-9): closed.**
- **SC-9.** (i) passes on `watermark=1` or more, that is, the line `BackupWorker: watermark advanced for SMS to <date>` on the run's thread between its start and its result (post-U-070 `BackupWorker.kt:439`, written only after `appendMessages` returned). There is no mailbox check.
- **SC-1.** Screenshots are dropped. The UI dump stays in `OW` and is deleted at the end. No outcome rests on either. The notification evidence is `notif_check.py` over `dumpsys notification`, and the extract goes through `sanitize.py`.
- **SC-3.** (v) is "Not run: needs a system setting".
- **SC-2.** (vi) is now the orchestrator's:
  - `Pixel_9_Pro` is stopped with `emu kill` first;
  - `Pixel_API_24` is selected by `emu avd name`; `Pixel_10_Pro` is never sent anything;
  - install-time verification lines are recorded;
  - a run passes only if it starts, with no `VerifyError` or `NoClassDefFoundError`.

  On the missing-credentials dialog, the plan now matches `MainActivity.java:391-402` at `fd70325a`. `performAction` opens `MISSING_CREDENTIALS` when `isLoginInformationSet()` is false, and `FIRST_SYNC` (or the confirmation) otherwise, so no worker runs. The plan records "no start within 60 s" as "(vi) not run: needs the owner to enter the app password", not a failure, and presses nothing in a dialog. A start line implies the helper has already run, because E-B1 puts the helper before the "starting backup" line. So a (vi) pass does observe the class loading it is about. Iteration 1's "MailException — retrying" sentence is gone.

**B-3 (no pass without the observed run): closed.** I read every outcome rule of section 9 for a path to "pass" without the run it is about:
- **(iii)** needs `start` not `none`, `result=SUCCESS` and `moved≥1` for the MANUAL run found after `-T $D3`. A second inconclusive result is "not run".
- **(i)** needs a start at least 58 s after `HOME_T` (`dt_secs.py`), the top-activity and process lines not naming the app, `result=SUCCESS`, `moved=0`, `watermark≥1` and `backedUp`. Its "no id 1 notification" condition counts only when `iii-notif.txt` parsed one of the app's records in the same session, so an unparseable format cannot produce "no record".
- **(ii)** needs the `bootup` line and a start at most 900 s after `BOOT_T`.
- **The planner's case.** An unfixed build's refused run writes no start line. It is now caught by `defect>0`, which is checked first in (i) step 5 and in (ii) "Fail first". I confirmed it on the real log: INCOMING `--after '11-21 09:46:38.000'` gives `start=none … defect=4`.
- **(iv)** is assessed only over observed off-screen runs and is "not run" with none.
- **`ac12_run.py`** refuses an empty `--pids` (`pids=missing`, exit 1). The `PIDS` derivation gives an empty list for an empty log and reply, and `4401` for a constructed `Start proc` line plus a CRLF `pidof` reply.

**B-4 (device paths): closed.** All three `adb` commands with `/sdcard` in section 9 carry `MSYS_NO_PATHCONV=1` on that command only: the dump, the `exec-out cat` and the `rm`. No other command in section 9 has a device path (`grep` of the section). It is never set for Gradle.

**B-5 (waits): closed.**
- The `timeout` values in section 9 are 60, 120 (twice), 240, 300 (three times), 450 and 540 s. None exceeds 540 s, and every call is a foreground call at 600,000 ms.
- **(i) cannot miss a start.** The two 450 s waits carry the same `-T "$D1"`, and logcat replays the buffer from that time, so the second wait finds a start that fell between the two calls.
- **No double-count.** The second wait runs only after `exit=124`, and `-m 1` ends each wait at its first match. The waits only gate the captures; every outcome is read once from the single `logcat -d` dump in step 6, through `ac12_run.py`.
- **(ii)'s waits** have no `-T` after a cold boot. They replay the whole buffer, so they cannot miss either.
- **The (ii) window still covers 900 s.** After the boot wait and the 120 s `bootup` wait, the two 450 s waits start at most about 120 s after `BOOT_T`. The 900 s rule is applied by `dt_secs.py` against `BOOT_T`.

**B-6 (rows): closed.** Each new row covers the cases I listed:
- **D32:** hashes, `PROD_DIFF`, an open `APPLYING` entry, porcelain at I6 step 0 or 5. G-F is void; restore; report.
- **D33:** `test-tracked-unchanged-exit`, `ignore-exit`, the 13/5 counts. On the extracted tests `grep -nE '@Ignore|Assume'` gives exit 1, and the counts are 13 and 5.
- **D34:** toolchain, `--version`, a running Gradle JVM, `@Ignore` lines.
- **D35:** I1 and I4 porcelain, `main-clean-exit`, `oldtext_check.py fixed` at I4.

Citations: D34 in I0 steps 2 and 4; D35 in I1 step 2 and I4 step 1; D32 in I6 steps 0 and 5; D33 in I6 step 5. My iteration-1 observations are also taken in:
- O-1 is in D29;
- O-2 is the new I6 step 0. On U-069's committed log its anchored counts are 12 and 12, while the bare `APPLYING` count is 13 (the header's recovery note), which is why the plan anchors them.
- O-5: the `awk` entry reader returns the whole M-T1 entry (8 lines) on that log.

## Iteration 2 — New and rewritten parts

- **The changed restore test (T2, `e69175c6…`).** It differs from iteration 1 by two added lines only, at the end of R2 `restore_foregroundRefused_continues`:
  `assertWithMessage("log entries carrying the configured account name").that(ShadowLog.getLogs().filter { (it.msg ?: "").contains(SmsFixture.OWNER) }).isEmpty()`.
  - **It compiles.** `ShadowLog.getLogs()` is a `List<LogItem>` with a public `msg` field (verified with `javap` in iteration 1), `SmsFixture.OWNER` is U-070's `internal const`, and Truth's `that(Iterable)` gives `isEmpty()`.
  - **The failing set is still complete.** R2 is still red at Start (the refusal escapes `doWork` before this line) and green after. The restore path logs only the starting line, the warning (prefix and class name) and "RestoreWorker: MailException — retrying" (the account name is not in a message). No injection writes the account name, so R2's failing set is unchanged: M-F1b, M-F6 and M-F7 fail it at earlier assertions.
- **`ui_bounds.py`.** I tested it on dumps of my own: `BACKUP` next to an address node, `Cancel`, a disabled button, unreadable bounds, and XML followed by the `/dev/tty` status line. The outputs are: `290 965 enabled=true label-is-backup=True` (the grep count is 1 and `read -r` gives integers despite CRLF); `label-is-backup=False`; `enabled=false`; `bounds=unreadable` exit 1; `xml=unreadable` exit 1. No dump text is printed.
- **`notif_check.py`.** I tested it on my own dumps in AOSP's `NotificationRecord(0x…: pkg=… user=… id=… …)` form:
  - the app's id 1 record next to another package's id 1 record that has the same channel and title: `records=1 id1=1 …True True` (the other package is not counted);
  - the app with `id=10` only: `id1=0`;
  - CRLF: as LF;
  - the app with id 2 "Restoring": `id1=0`;
  - an empty file or a missing file: `dump=unreadable` exit 1;
  - a header only: `records=0`.

  The one case that could falsely read as "no record" is a different real format. (i) guards against it by requiring (iii)'s parse in the same session.
- **`dt_secs.py`.** Today's pair gives `seconds=58.068`; `none` gives `time=unreadable` exit 1; a midnight crossing gives `70.500`; equal times give `0.000`.
- **`ac12_run.py` on the real log** (`sdlc/artifacts/build/research/evidence/2026-11-21-background-backup-app-log.txt`, pids 3309 and 3332; the extract filter keeps 52 of its 55 lines):
  - REGULAR: `result=SUCCESS moved=1 watermark=1 backedUp=1`;
  - first INCOMING: `result=SUCCESS moved=1 nothing=1`;
  - MANUAL: `start=none`;
  - INCOMING after the Home press: `start=none`.

  `defect=4` on the whole file, which agrees with 14.20. 14.7's `defect=2` is per run.

  The two refusal greps of section 9 give `warn=0` and `defect=4`, and the bare class name gives 4. That matches 14.20.
- **The release-dex pipeline of I6 step 4.** I ran it on a constructed mapping (`ForegroundRefusal -> a.b`, `WorkerForegroundKt -> a.ba`, a decoy `WorkerForegroundKtX -> a.bb`) and a constructed dexdump listing:
  - the descriptors are `La/b;` and `La/ba;` (the decoy is not matched), and the result is `holder-lines=1 caller-lines=0`;
  - with the caller made to name the type, `caller-lines=1`;
  - with an empty mapping, the descriptor is `L;` and `holder-lines=0`, which fails the expected value and leads to D24's "mapping line missing: stop".

  The trailing space in `grep -cF "CLASS $FRD "` keeps `La/b;` and `La/ba;` apart.
- **Self-test table (section 14).** I reproduced rows 14.1, 14.2, 14.3, 14.4, 14.7, 14.7b, 14.9, 14.10 and 14.20 myself (nine of twenty) with matching results. I did not re-run 14.1b (the compile), 14.6, 14.8, 14.11 to 14.19.

## Iteration 2 — Observations (ruling 73: false stops or precision; stop-and-amend route)

**O-1. (iv) counts three line forms, not the story's literal "any line containing the class name".** `refused-warn`, `defect` and `svc-refusal` are counted over the app's lines. I found no app-process path that writes the class name outside them:
- the helper's warning;
- WorkerWrapper's error and its stack lines, which carry the same tag and level;
- `SystemForegroundService$Api31Impl`'s "Unable to start foreground service", whose stack lines follow the counted first line.

So this is not a false-pass path with this code. Adding a fourth field (the bare class name over the `PIDS` lines, which 14.20 already computes) would make (iv) the story's criterion word for word.

**O-2. `ac12_run.py` reads a run on the start line's thread only.** In production, `setProgress` can suspend while WorkManager's progress future is pending. The coroutine can then resume on another `Dispatchers.Default` thread, so the `watermark advanced` or `backup complete` line may carry another tid. That gives `watermark=0` or `backedUp=none`, and (i) fails to pass: a false stop. The plan names the limit (3.5, "Known limits"). If it happens, the amend route is to read the run by its work id, or over the app's tids between start and result.

**O-3. (vi)'s "not run" label.** Any non-start within 60 s is recorded "needs the owner to enter the app password". On a first install on API 24 the blocker could also be the first-sync or confirmation dialog, or a runtime-permission prompt. Recording which dialog was on screen (from the UI dump's resource ids, without text) would make the record exact. It is never a pass.

**O-4. Synthetic classes in the release dex.** The expected values allow "a synthetic class R8 derived from the holder", but with obfuscation on, such a class cannot be recognised by name. D25 records and reports rather than stopping, so this is a judgement for the hand-off, not a risk of a false pass. `caller-lines=0` stays the deciding fact.

**O-5. Formats recalled, not read on the emulator.** `notif_check.py`'s record form, the process, service and scheduler dump lines, and uiautomator's dump are tested only on constructed samples (the plan's R15). Every mismatch leads to `records=0`, "not determined", "not conclusive" or "not run", never to a pass. (i)'s notification condition is guarded by (iii)'s parse.

## Iteration 2 — What I ran

- **Embedded files.** A marker-based extractor over the plan text: the first fenced block after each marker, written LF, hashed two ways. Also the three production edits re-applied to the post-U-070 blobs, and the F-34 variants.
- **Comparison with iteration 1.** `git show acc50c94:<plan>` compared with the current plan by SHA-256 of the extracted table rows and section 5.2. `git diff --no-index` was used for the T2 lines and the changed table rows.
- **The tools on my own inputs.** `ui_bounds.py` (5 dumps), `notif_check.py` (7 inputs), `dt_secs.py` (4 pairs).
- **The real log.** `ac12_run.py` (4 runs and the empty `--pids` case), the `PIDS` derivation and the extract filter, and the two refusal greps.
- **The I6 step 4 pipeline** on a constructed mapping and dexdump listing, with a negative case and an empty mapping.
- **The I0 step 3 `awk` and the I6 step 0 counts** on U-069's committed `mutation-log.md`.
- **`grep` scans of section 9** for device paths, `MSYS_NO_PATHCONV`, `timeout` values, and `diff`/`cmp`.

## Iteration 2 — What I could not check

The same as iteration 1:
- the real Gradle compile and run (N1 to N3);
- JaCoCo's line totals (N4);
- the real R8 and D8 output (N5);
- ART's verifier below API 31 (P3);
- the emulator's real `dumpsys` and uiautomator formats (O-5);
- the device steps themselves.

---

## Iteration 1 (superseded by iteration 2 above)

Verdict: FAIL (iteration 1, 2026-11-21T17:41:58Z, base `acc50c94`). Kept as the record; every blocker is closed in iteration 2.

### Iteration 1 — Summary

I reviewed iteration 1 of the plan (2,025 lines). I followed the rules for this run. I read no file under `app/` in the working tree and nothing under `app/build`. I read code only with `git show fd70325a:<path>` and from the two post-U-070 blobs (`ba667c43…` `BackupWorker.kt`, `dc84c4f5…` `RestoreWorker.kt`). I ran no Gradle, build, test, device or network command, and I did not call `diff` or `cmp`. Scratch work stayed in my session scratch folder, outside the repository. `HEAD` is now `acc50c94`, which commits the plan and the SC rulings. `git diff --stat 3770b9a4 HEAD -- app` is empty.

**The design, the production edits and the tests are sound. Every count, blob and failing set I re-derived matches the plan.** The six blockers are in one tool blob, in the decision table, and in the orchestrator's device check (section 9). Section 9 was written before rulings SC-1 to SC-9, and the plan has not been brought into line with them.

What I confirmed:

- **Edits (item 1).** I extracted E-B1, E-B2 and E-R1 from the plan by line range (`:336-340`→`:344-353`, `:358-359`→`:363`, `:370-374`→`:378-382`). Each old text occurs once in the post-U-070 blobs. Applying them gives:
  - blobs `3f2f0c76…` (653 lines) and `9be01b15…` (791 lines);
  - `--numstat` `10 6` and `5 5`;
  - hunks `@@ -119,5 +119,10 @@`, `@@ -142 +146,0 @@` and `@@ -144,5 +144,5 @@`.

  U-071's anchor M-1 is unique and moves from `:339` to `:343`. The new files hash exactly as planned: `WorkerForeground.kt` `0782f85f…` (65 lines), T1 `3e3ea62b…` (517 lines, 13 `@Test`), T2 `c513ea18…` (172 lines, 5), `oldtext_check.py` `8d1158ec…`, `dex_refs.py` `4f72cc2f…`. `ui_bounds.py` does not (B-1).
- **`oldtext_check.py`.** It prints `RESULT mode=start mismatches=0` and `RESULT mode=fixed mismatches=0` on my two simulated trees. The start tree has a CRLF copy of `BackupWorker.kt`, U-070's fixture text from its plan `:1522-1973`, and `RestoreWorkerCheckpointTest.kt` and `proguard-rules.pro` at `fd70325a`.
- **The `git grep` expectations.** `setForeground(` gives 6 lines before the fix and 5 after: the 4 comment lines plus `WorkerForeground.kt:45`. `setForegroundOrContinue` gives `BackupWorker.kt:127`, `RestoreWorker.kt:148` and `WorkerForeground.kt:39`. `git grep -n assumenosideeffects fd70325a -- app` prints nothing (exit 1).
- **The helper (item 2).** It follows the story's "exactly what is caught" and ruling 60:
  - it catches `IllegalStateException` (API 1) and rethrows a `java.util.concurrent.CancellationException` first;
  - the `SDK_INT >= S` test short-circuits before `ForegroundRefusal`, the only class that holds the `instance-of` of the API 31 type;
  - the two Android 14 type exceptions and other `IllegalStateException`s reach `throw e`; `SecurityException` and every `Error` never enter the catch;
  - it writes one `Log.w` with the tag, the site and the simple class name, with no throwable and no message text.

  On ART, an unresolvable type in `instance-of` is at worst a soft verification failure, and it is confined to a class that is never loaded below API 31. The holder argument is sound and conservative.

  F13 really does run the catch path at SDK 24. The updater throws `IllegalStateException("x")`, the helper catches it, the `SDK_INT` test is false, and the helper rethrows. On the JVM, F13 proves the short-circuit, not ART's verifier behaviour. The plan says so (2.1 (a) to (d), M-X1 informational), which matches SC-2: the unit test, the dex check, and an emulator run where possible.
- **Tests (item 3).** I checked the signatures against the cached artifacts with `javap`:
  - work-testing 2.9.1: `TestListenableWorkerBuilder` has `setWorkerFactory`, `setTags(List<String>)` and `setForegroundUpdater(ForegroundUpdater)`; there is a Kotlin factory `TestListenableWorkerBuilderKt.TestListenableWorkerBuilder(Context, …)`; `TestForegroundUpdater()` is public; `WorkManagerTestInitHelper.initializeTestWorkManager(Context, Configuration)` exists.
  - work-runtime 2.9.1: `ForegroundUpdater.setForegroundAsync(Context, UUID, ForegroundInfo)` and `CoroutineWorker.setForeground`.
  - Robolectric 4.15.1: `ShadowLog$LogItem` has public `type`, `tag`, `msg`, `throwable`.
  - App classes: the `BackupWorker` constructor (7 parameters) and the `RestoreWorker` constructor (9 parameters) in the post-U-070 blobs match the tests' factories. `MailTransportFactory` is a `fun interface`. `AuthPreferences.setImapUser` is public. The U-070 fixture API in its plan matches (`add(date, address, body, type, person, id)`, `beforeQuery`, `registerContacts()`, `watermark()`, `SmsFixture.D`, `OWNER`). The folder keys `imap_folder` and `imap_folder_calllog` (`DataType.java:66-67`) are real.
  - Kotlin is not built with warnings as errors (`-Werror` is javac only, `app/build.gradle:203`), so the mutants' unused imports compile.
- **Red at Start and green after.** Reasoning from the code gives the plan's split: 7 red (F1, F3, F4, F5, F7 and R2 with the refusal; F6 with "INCOMING: foreground requests"), 11 green, and all 18 green after the fix. No red test can pass without the fix. In the SKIP path, `create()` comes before `executeSkip` (`BackupWorker.kt:150`, `:187`), and `skipSms` queries the SMS double, so F8's order assertions hold for SKIP too.
- **SDK 35 offline (P-1).** These i7 jars are in the local Maven cache: `android-all-instrumented` `15-robolectric-12650502-i7`, `14-robolectric-10818077-i7` and `7.0.0_r1-robolectric-r1-i7`. There is no i7 jar for 31 to 33. Robolectric 4.15.1's `DefaultSdkProvider` lists 34 = `14`/`10818077` and 35 = `15`/`12650502`, and `DefaultSdk` builds the version `<android>-robolectric-<build>-i7`. The production code does not call `registerReceiver`, so SDK 34+ receiver-flag enforcement does not affect start-up.
- **Failure injections (item 4).** I derived every failing set myself from the test text. All twelve match the plan:
  - M-F1a {F1, F3, F4, F5}; M-F1b {R2};
  - M-F2 {F9, F10, F12, F13, R3, R4, R5}. F11 passes because `SecurityException` is not caught. F12 fails at "doWork() ends by throwing a CancellationException" because the job is cancelled but `doWork` returns `retry()`.
  - M-F3 {F10, R4}; M-F4 {F6, F7};
  - M-F5 {F1, F3, F4, F5, F8, F9, F10, F11, F12, F13};
  - M-F6 {F1, F3, F4, F5, R2}; M-F7 {R1 to R5}.

  Each old text is unique in the fixed tree. U-070's M-L11, M-L20 and M-L22 match U-070's plan I8 (B10/B12/B13, B17/B23, S3, over the same NEW5). U-070's story corrections (M-L8 (a), M-L4 (a)) do not touch them. FG3 passes under all three re-runs.
- **Commands (item 5).** No external `diff` or `cmp` anywhere. Every byte-for-byte comparison is between two shell-written files (`ls` listings) or uses `sha256sum` and `git hash-object` on the tracked files. No Python-written file is compared byte-for-byte. The tools the plan calls exist (`dexdump.exe` in build-tools 36.0.0, `adb`, `emulator`, the AVDs `Pixel_9_Pro` and `Pixel_API_24`).

### Iteration 1 — Blockers

**B-1. `ui_bounds.py` does not match its planned blob.**
- **Where:** 3.5 (`plan.md:1287-1310`); I0 step 1 (`:1377-1378`); row D13.
- **What:** The plan gives blob `c7f765f0af1f0696a7ef86944cbd9251137c5c8c`. The text at `:1288-1309`, written LF exactly as printed (22 lines, no CR), hashes to `c7f3601376dafcfd2443cb755948a0c447f3ddba`. Without the final newline it is `037616f6…`; with CRLF it is `f61df7da…`. None of these is `c7f765f0…`. The other five new files hash exactly as planned.
- **Why it blocks:** I0 step 1 requires `c7f765f0…`. D13 says "correct until the blob matches; never run a variant". The developer can never match it, so I0 cannot finish, and it fails before any baseline is taken.
- **Fix:** Replace the blob in 3.5 (and in I0 step 1's expected list) with `c7f3601376dafcfd2443cb755948a0c447f3ddba`. Alternatively, correct the text to the one whose blob is `c7f765f0…` and say what changed.

**B-2. Section 9 does not follow rulings SC-1, SC-2, SC-3 and SC-9, and step (vi) rests on a false claim.**
- **Where:** section 9, step (iii) Pass (`:1832-1836`), step (i) Pass (`:1859-1863`), (v) (`:1887`), (vi) (`:1889-1893`), Record (`:1895-1904`); 10.7 (`:1927`, "Rulings asked").
- **What:**
  - (a) **SC-9.** (i) Pass requires "the test SMS in the mail account's SMS folder (SC-9)". SC-9 is ruled "not done": the confirmed-append log line is the evidence. That line exists: `BackupWorker: watermark advanced for $type to $confirmedMaxDate`, `Log.d`, post-U-070 `BackupWorker.kt:439`, written only after `appendMessages` returned. The Pass rule does not ask for it.
  - (b) **SC-1.** (iii) Pass accepts the notification "in `iii-notification.txt`, or visible in the screenshot". (i) Pass adds "and none in the screenshot". Screenshots cannot enter the repository, so a pass that rests on one cannot be evidenced. SC-1 says the evidence is the sanitised `dumpsys notification` lines and the app's log lines.
  - (c) **SC-3.** (v) is "Not run (SC-3) unless the owner approves the airplane-mode change". The ruling is "not run", recorded "not run: needs a system setting".
  - (d) **SC-2.** (vi) is "only if the owner agrees", "informational; required only under row D25". The ruling makes the run the orchestrator's whenever it can be done without an account and a password. Otherwise it is recorded "not run: needs the owner to enter the app password". The plan also says that without a mail account a backup "gives MailException — retrying, which still passes the class-loading question". That is not what the code does. `MainActivity.performAction` (`MainActivity.java:391-402` at `fd70325a`) shows the `MISSING_CREDENTIALS` dialog when `isLoginInformationSet()` is false, and `FIRST_SYNC` on a first backup. No worker runs, so the helper is never reached. (vi) also gives no way to pick the `Pixel_API_24` serial: preconditions step 1 stops when two emulators run, and (vi) does not say to stop `Pixel_9_Pro` first or how to select by `emu avd name`.
  - (e) 10.7 still asks for rulings that have been made.
- **Why it blocks:** As written, the orchestrator must either do what a ruling forbids (check the mailbox, ask the owner about airplane mode), pass a step on evidence that cannot be kept, or run a (vi) that cannot reach the code it claims to test.
- **Fix:**
  - (i) Pass: replace the mailbox clause with "the line `BackupWorker: watermark advanced for SMS to <date>` between that work's start line and its `Worker result` line (SC-9; the confirmed-append evidence)".
  - (iii) and (i) Pass: the notification evidence is the `dumpsys notification` record only. Drop "or visible in the screenshot" and "and none in the screenshot". Screenshots stay in `OW` as aids and never decide an outcome. The Record keeps their SHA-256 at most.
  - (v): "Not run: needs a system setting (SC-3)."
  - (vi): run by the orchestrator under SC-2. Select the device by `emu avd name` = `Pixel_API_24`, with `Pixel_9_Pro` stopped first and `Pixel_10_Pro` never started. Install and launch. If login information is not set (the Backup button opens the missing-credentials dialog), record "not run: needs the owner to enter the app password" (not a failure). Delete the "MailException — retrying" sentence.
  - 10.7: replace with "SC-1 to SC-9 ruled (Record 23); section 9 follows them".

**B-3. Step (iv) can pass when no off-screen run was observed.**
- **Where:** section 9 (iv) (`:1883-1885`).
- **What:** (iv) passes when `ForegroundServiceStartNotAllowedException` and `foreground start not allowed` count 0 over `i-logcat.txt` and `ii-logcat.txt`. (i) can end "not run: held by the system's job quota" twice (step 5 and its one repeat). (ii) can end "not reached". In that case both logs hold no off-screen backup, the counts are 0, and (iv) "passes".
- **Why it blocks:** It lets an unobserved run count as a pass, which the story forbids ("never reported as passed").
- **Fix:** "(iv) is assessed only over runs that started off screen and were observed: the INCOMING run of (i) that met the off-screen rule, and the REGULAR run of (ii) if it started. Pass at 0 when at least one such run exists. With none: (iv) 'not run: no off-screen run observed'."

**B-4. The UI dump is read back with an `/sdcard` path that Git Bash rewrites.**
- **Where:** section 9 (iii) step 3 (`:1822`): `"$ADB" -s $SER exec-out cat /sdcard/u075-ui.xml > "$OW/u075-ui.xml"`.
- **What:** This line has an `/sdcard` path but no `MSYS_NO_PATHCONV=1`. The plan's own rule (`:1801-1802`) and CLAUDE.md both require it. Git Bash converts `/sdcard/u075-ui.xml` into a Windows path under the Git install, the device `cat` fails, and the local file is empty. `ui_bounds.py` then dies with an XML parse traceback, which is none of its documented outputs.
- **Why it blocks:** Step (iii) stops with "(iii) not run: button not found" on every run, so AC-12 (iii) and IC-3's device leg cannot be met.
- **Fix:** `MSYS_NO_PATHCONV=1 "$ADB" -s $SER exec-out cat /sdcard/u075-ui.xml > "$OW/u075-ui.xml"`.

**B-5. The 900-second waits cannot run as the plan says.**
- **Where:** section 9 (i) step 3 and (ii) step 3 (`timeout 900 … logcat …`, `:1847`, `:1873`); the rule at `:1804` ("Every `logcat` wait is a foreground call with a tool timeout above its own `timeout`"); also (ii) step 2's `timeout 600`.
- **What:** The tool's foreground ceiling is 600,000 ms, so a 900 s `timeout` cannot sit inside a larger tool timeout, and `timeout 600` cannot either. On this setup a call that long is cut off or moved to the background by the harness, which the plan's own D29 treats as unreliable for Gradle. In (i), the screenshot and `dumpsys notification` steps are chained after the wait with `&&` and are lost if the wait is cut off.
- **Why it blocks:** The 15-minute windows that AC-12 (i) and (ii) require cannot be observed as written. The orchestrator must improvise the wait.
- **Fix:** Split each long wait into calls of at most 540 s, each a foreground tool call with timeout 600,000 ms, anchored at the same `-T "$D1"` (or `$BOOT_T`) so a later call still sees an earlier match. Example: `timeout 450 … logcat -T "$D1" -m 1 -e '<re>'`, repeated once on exit 124. Then decide on the combined result. For (ii) step 2, use `timeout 540`. Alternatively, start them with the tool's background mode, each line writing an `exit=` marker, and wait for the completion notice, never polling. Say which.

**B-6. The decision table has no row for several expected-value mismatches, one of them at the final gate.**
- **Where:** section 4, I6 step 5 (`:1511-1531`, rows given: D23, D30, D31), I0 steps 2 and 4, I1 step 2, I4 step 1; section 7.
- **What:** No row covers:
  - (a) I6 step 5: blobs or `sha256sum` not equal to `HB HR HF` / `SB SR SF`; porcelain not the five paths; `test-tracked-unchanged-exit` not 0; `ignore-exit` not 1; `@Test` counts not 13 and 5.
  - (b) I0 step 2: `toolchainVersion` not 25; a Gradle JVM listed before `jps-gradle-end`; `@Ignore` lines other than the two; and I0 step 4: the Daemon JVM line not citing the criteria file or not Java 25.
  - (c) I1 step 2 and I4 step 1: porcelain not as stated, `main-clean-exit` not 0, or `oldtext_check.py fixed` not 0 at I4. D15 names I3 only.

  (a) is the case where a mutation or a stray edit is present after G-F has run, or an existing test was edited (AC-8, AC-11: "a mutation is never present at a gate").
- **Why it blocks:** At each of these points the developer has to guess. At (a) the plan would otherwise hand off a gate result over code that differs from the tested and mutated code.
- **Fix:** Add rows such as:
  - D32 for (a): "Stop; G-F is void; apply the recovery note of 4.8 to restore `SB SR SF`; report; never hand off."
  - D33 for `test-tracked-unchanged-exit`, `ignore-exit` or the counts: "Stop and report (AC-8, AC-9)."
  - D34 for (b): "Stop before any Gradle call and report (a running Gradle JVM: start nothing, D29's rule; a wrong JDK: AC-9's start condition)."
  - D35 for (c): "Stop and report; do not edit." (or extend D3/D15 to I1 and I4).

  Cite each row in its step's **Rows:** line.

### Iteration 1 — Observations

**O-1. A cut-off targeted run in I5 (D29 against 4.8 step 5).** Protocol step 5 says "Restore at once … whatever the result", but D29 says "stop and report" for a log without `exit=`. State in D29 that inside an I5 entry the restore and the clean check (steps 5 and 6) come first, then the stop. Then no reading leaves a mutation in the tree after a cut-off run.

**O-2. No clean check before G-F.** I6 step 1 starts G-F without the 4.8 clean check. Add an I6 step 0: `sha256sum $BW $RW $WF` = `SB SR SF`, `PROD_DIFF` unchanged, and `mutation-log.md` with no `APPLYING` entry lacking `restored`. The last I5 entry's check covers this in one session, but not after a resume.

**O-3. AC-2's privacy check for the restore.** R2 checks the warning and the absence of `Log.ERROR`, but not that no log entry carries the configured account name (`backup-owner`, set in `setUp`). AC-2's wording ("Checked by … AC-6's refusal test") can be read as asking for it. A one-line loop over `ShadowLog.getLogs()` for `SmsFixture.OWNER` would close the reading. If it is added, update T2's blob.

**O-4. File count in 4.9.** 1 + 3 + (7 + 1 + 2 + 2 + 1 + 25 + 7 + 1) = 50, not 51 (`:1614`).

**O-5. I0 step 3's `grep -A14`.** U-070's entries carry the write-ahead block and then the appended result lines. Fourteen lines may cut off the `failed` line. Read whole entries (up to the next `### `) and translate U-070's B/S ids to test names through its plan's table 4.8.

**O-6. The `ui_bounds.py` label check.** If the button renders in all caps, uiautomator can report `BACKUP`, which gives `label-is-Backup=False`, and step (iii) stops. That is a false stop, not a false pass. A case-insensitive comparison, or the resource id alone, would avoid it.

**O-7. The cold start in (ii).** `-no-snapshot-save` alone does not prevent a quick-boot load. The observation used the same flag and did get `BOOT_COMPLETED`, so this is not a blocker. Add: "if no `bootup` line appears after `sys.boot_completed`, record '(ii) not run: the emulator resumed from a snapshot'".

**O-8. The inconclusive repeat in (iii).** "Not conclusive … repeat steps 1 to 6 once" has no rule for a second inconclusive result. Record it as "(iii) not run: notification not captured", never as a pass.

**O-9. The test file at SDK 24 (N3, D11 (c)/(d)).** U-070's fixtures have only run at SDK 29. F13 is their first use at 24. The plan's stop rows cover a failure, and I see nothing in the fixture text that needs API 25 or later. This is noted only as the most likely place for an I2 surprise.

### Iteration 1 — What I ran

- `git show`, `git cat-file blob`, `git rev-parse`, `git diff --stat`, `git log`, `git grep` at `fd70325a` and on the two post-U-070 blobs.
- A scratch script that extracts the plan's code blocks by line range, writes them LF, hashes them with `git hash-object --no-filters`, applies E-B1, E-B2 and E-R1 to the post-U-070 blobs with occurrence counts, and reports blobs, line counts and the M-1 position. Also `git diff --no-index --numstat` and `-U0` hunk headers on the scratch copies.
- `oldtext_check.py start` and `fixed` on two simulated trees in the scratch folder.
- Variant hashes of `ui_bounds.py` (as is, without the final newline, CRLF).
- `javap` (JDK 25) on `work-testing-2.9.1` and `work-runtime-2.9.1` `classes.jar` (unzipped into scratch), `robolectric-4.15.1.jar` (`DefaultSdkProvider`, `$DefaultSdk`) and `shadows-framework-4.15.1.jar` (`ShadowLog$LogItem`).
- `Glob` of the local Maven cache's `android-all-instrumented` folder and of the Gradle cache's `androidx.work` and `org.robolectric` folders.
- Existence tests (paths not printed) for `dexdump.exe`, `adb`, `emulator`, and the AVD names.

### Iteration 1 — What I could not check

- The real Gradle compile of the two test files against the built U-070 fixtures (N1), and Robolectric's run-time behaviour at SDK 35 and 24 (N2, N3). U-070 is still being built, so its fixtures and anchors as built are checked only by the plan's I0 `oldtext_check.py start`.
- JaCoCo's line totals for the two new classes (N4), and AGP's own D8/R8 output for the dex check (N5).
- ART's verifier on API 24 to 30 (P3), and whether uiautomator reports the button label in capitals (O-6).
- WorkManager's removal of notification id 1 after a manual run (it matters for (i)'s "no record with id=1": a stale record would be a false fail, not a false pass).
- The device steps themselves.
