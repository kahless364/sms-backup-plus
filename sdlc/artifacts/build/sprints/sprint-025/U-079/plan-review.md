---
artifact_type: gate-result
story_id: "U-079"
gate: plan-review
gate_id: "plan-review"
checkpoint: plan-gate
verdict: PASS
iteration: 1
amendment: "A1"
agent: "Solution Architect (separate instance, plan-review)"
timestamp: "2026-12-22T22:46:20Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-079/plan.md"
artifact_blob: "9bd2ea980bbf73c21ad9c5b7140dce8c1db3dcf6"
base_commit: "1c9149cbddea3d04dadcd802d9a37786777de0f4"
blockers: 0
observations: 3
superseded_iterations:
  - iteration: 1
    amendment: null
    verdict: PASS
    timestamp: "2026-12-22T22:37:44Z"
    artifact_blob: "eaf94e000c400936a316901364ad14c9f517af16"
    base_commit: "d74b77a6ca8eba0dd2e16939550908c0b7b4136b"
    blockers: 0
    observations: 4
---

# Gate Report: gate-result — U-079

## Gate: plan-review @ plan-gate

Verdict: PASS (iteration 1 with Amendment A1, delta re-check)

## Amendment A1 — Summary

**No blocker.** The fix and the seven injections are unchanged, the new test is correct and red for the right reason, and the changed counts and failing sets are right. Three observations follow; none can lead to a false pass at the end of the story.

I reviewed the difference between the plan at `d74b77a6` and the amended working copy (blob `9bd2ea98…`), and what it could break. `app/` is unchanged at `HEAD`.

## Amendment A1 — Checks

**1. Blobs.** Extracted again from the amended text:

| Item | Result |
|------|--------|
| F1 | `a9c0c628…`, equal. Three comment lines added, no code change |
| F2 | `df8de294…`, equal. 17 `@Test`: four imports, one comment line and the new test |
| F3 | `e204e6f2…`, equal. The set `REAL`, its reason rule, and M-B2 and M-B4 |
| The fix | `5b2679bf…`, unchanged; each old text occurs once |
| M-B1 to M-B7 | Each old text once; the seven blobs are the ones I verified before |

`u079_check.py text start` and `text fixed` both give `mismatches=0`.

**2. The new test `p1_realBlobInADatabase_…`.**
- **The calls are right.** `SQLiteDatabase.create(null)` opens an in-memory database. `ContentValues.put(String, byte[])` stores a BLOB, and a TEXT column does not convert it. The seven-argument `query` is unambiguous. `moveToFirst` positions the cursor before any read. `use` closes the cursor, then the database.
- **Mode.** `SQLiteModeConfigurer` in the cached 4.15.1 jar has the default `NATIVE`, with no exception for Windows. The project sets no other mode: `robolectric.properties` holds only `sdk=29`, and there is no `sqliteMode` or `@SQLiteMode`. The loader accepts Windows on x86_64.
- **The native library is in the local cache.** `nativeruntime-dist-compat` 1.0.17 is there, about 158 MB. Its zip checksums are intact, and it holds `native/windows/x86_64/robolectric-nativeruntime.dll`. The library contains "Unable to convert BLOB to string" and the class name `android/database/sqlite/SQLiteException`. The cache clean-up did not remove it. The older `sqlite4java` is also cached, but only the legacy mode uses it.
- **Existing tests already use this mode.** `EncryptionDegradedGateTest` reads WorkManager's test database (`getWorkInfosForUniqueWork`) at SDK 29 with the same settings.
- **Red at the start commit.** The first four assertions describe the platform and pass. Then `entryOf` lets the database's `SQLiteException` out, and the test fails.
- **Green after the fix.** The key is that of `+15550100001` with the body `[BLOB]`: `34fff912efb1ceac`, which I recomputed.
- **It cannot pass without the fix.** If `getString` did not throw, `assertThrows` would fail. If it throws, the unfixed reader throws too.
- **The tool's reason check works.** I fed it four messages for `p1`. It accepts `android.database.sqlite.SQLiteException: …`. It rejects a failed `assertThrows` that only names the type, an `UnsatisfiedLinkError` and a `SQLiteCantOpenDatabaseException`. Messages in U-070's and U-069's evidence have the `class: text` form that the rule needs.
- **Row D14 is exact.** It separates "cannot open the database" from "the platform behaves differently", stops in both cases before any fix, forbids changing the test, and sends a green-run failure to D7.

**3. Failing sets.** Derived by hand with `p1` (binary value in the body, normal date and address):

| Id | `p1` | Set |
|----|------|-----|
| M-B1 | Fails: the exception returns | 13 |
| M-B2 | Fails: the key is made with an empty body, so the last assertion differs | 10 |
| M-B3 | Passes: the body stays guarded | 9 |
| M-B4 | Fails: the body is not guarded | 10 |
| M-B5, M-B6, M-B7 | Passes: same exception type, no null cell, converter not used | 1, 1, 6 |

These match the plan and F3. All 17 tests fail under at least one injection.

**4. The text changes.**
- **Section 1a** is present, with patterns, anti-patterns and sources, marked as recalled (ruling 104).
- **R6 and "The shared key"** state the collision for a binary body and for a binary address, name the per-run limit, and reject the `getBlob` key for the right reason: the stored entry is made from the converter's map. The story carries the same limitation in the orchestrator's notes.
- **The date column** is corrected: Skip fails on a binary date, with a reference to item 9 of BUG-031, which exists.
- **My earlier observations** are all taken. O-1 and O-2 are in I1, D6, D7, R2 and I5 step 4: the red run does not settle R2. O-3 is in 4.8 step (3) and D2. O-4 is in the date section.
- **`S0` of 2 or less** is in I0 step 3, I5 step 2, D5 and 5.2, and matches REQ-MODERNIZATION-015 AC-13.
- **The recovery table** follows from the code in all five states.
- **The two declined tests** are declined for sound reasons.

**5. Consistency.** No stale count or old blob remains; the old numbers appear only as history in the A1 table. `files=8 tests=73` is 56 existing tests plus 17. `C0 + 17` and `T0 + 17` agree in I5, 5.2, D5 and section 9. The number of Gradle runs stays at 11. The commands are unchanged, and no line calls `unzip`, `zipinfo`, or the external `diff` or `cmp`.

## Amendment A1 — Blockers

None.

## Amendment A1 — Observations

**A1-O-1. D14 (a) lists "a download" as a stop, while D11 says a verified download is not one.** The wording means that `p1` cannot open its database because something has to be fetched. The worst case is a false stop. Suggested wording: "a download that fails".

**A1-O-2. The reason check for `p1` accepts any plain `SQLiteException`.** One thrown earlier in the test, for example by `CREATE TABLE`, would also count as the expected red. It cannot survive: the green run would fail for the same cause (D7). The developer should confirm that the message kept in `I1-red.txt` is the BLOB one, which I5 step 4 already records.

**A1-O-3. R7 can be stated as read.** It says "recalled, not read" about WorkManager's database already using SQLite in the tests. `EncryptionDegradedGateTest` shows it.

## Amendment A1 — What I ran, and what I could not check

I ran the extraction, hashes, edits, injections and `u079_check.py` in a scratch repository, with constructed results for every run id. I read the cached Robolectric jars with Python's `zipfile` and `javap`. I read Record 30, the story's notes and item 9 of BUG-031. I used no Gradle, test, device or network, and read no working-tree file under `app/`.

Not checked: the run of `p1` itself, the Kotlin compile of the changed F1 and F2 (the planner repeated it with stubs), and the planner's S17.

---

## Iteration 1 (before Amendment A1; kept as the record)

Verdict: PASS

## Summary

**No blocker.** The fix is right and covers every path. All stated hashes, counts and keys reproduce, and the red/green split and the seven failing sets follow from the code. Four observations follow. None can let a check pass that should fail.

I read the code with `git show HEAD:`. `HEAD` moved to `d74b77a6` during planning; that commit changes only plan files, and `app/` is the same as at the plan's base `9f59dd16`.

## 1. Edits and hashes

Extracted from the plan text (first fenced block after each heading, LF) and applied in a scratch repository with `core.autocrlf=true`:

| Item | Result |
|------|--------|
| F1, F2, F3 | `7d317db8…`, `f1918a55…`, `a348beea…`: equal to the plan. F2 has 16 `@Test` |
| E-1, E-2 | Each old text occurs once in `c48dcc5b…` |
| Fixed file | Blob `5b2679bfc4ee671d630a796b3e8ee6bbc5e0d6ea`; numstat `9 1`; hunks `@@ -4,0 +5 @@` and `@@ -112 +113,8 @@` |
| `u079_check.py text start`, `text fixed` | `mismatches=0`, exit 0, for both |

**Line endings.** `git ls-files --eol` shows `SmsBackupWindow.java` as LF and `MessageConverter.java` as CRLF in this checkout, as the plan says. The commands handle both forms: `git hash-object` normalises, the check tool normalises, and restores are byte copies checked with `sha256sum`.

**Start state.** The file lists of U-075 (4.9), U-074 (4.9) and U-080 (AC-8) contain none of the five files this plan edits or reads. The plan's claim holds.

## 2. The fix

- **What it absorbs.** The `try` holds only the read of one cell, and only `SQLiteException` is caught. Cursor movement stays in the callers, outside it.
- **The text.** `[BLOB]` is the converter's literal (`MessageConverter.java:233`), which is the only other occurrence under `app/`.
- **Call paths.** `BackupItemsFetcher.java:91`, `:110`, `:126`, `:166` and `DataTypePreferences.java:137` all call `entryOf(Cursor)`. The search finds no sixth cursor path. The token-refresh retry in `BackupWorker.kt` uses the same fetcher.
- **Normal rows.** A cell that does not throw gives the same value as before, so its key is unchanged. A null cell still counts as empty.
- **Date column.** A binary date becomes `[BLOB]`, is not a number, and gives no key. The converted row's map gives the same outcome.
- **Logging.** No log line and no content is added.

**Keys not made from the cursor.** I looked for any that could now disagree with a `[BLOB]` key and found none:
- *After an upload* (`DataTypePreferences.java:117`): made from the converted map, which already holds `[BLOB]`. Equal.
- *After a restore* (`:192`): the mail holds the text `[BLOB]`, so the restored row holds that text and its cursor key is equal.
- *Upgrade seeding and Skip*: made from the cursor and later compared with a cursor key. Equal.

There is no path to an upload on every run. The one possible miss (two rows with equal date and address and both bodies binary) is accepted by the story.

## 3. P-1 to P-3

- **P-1 confirmed.** In the installed SDK sources (API 34 and 36.1), `AbstractWindowedCursor.getString` calls `CursorWindow.getString`, whose documentation says a `SQLiteException` is thrown for a BLOB. `isNull` compares the type with NULL, so it is false for a BLOB. The throw itself is native code and is not in the sources, as the plan states.
- **P-2 confirmed.** `AbstractCursor.getType` answers STRING by default. `MatrixCursor` reports a byte array as a BLOB while its `getString` returns a text. Using the `catch` keeps the reader and the converter in agreement for every cursor.
- **P-3 confirmed.** `[BLOB]` is not empty, the lookup returns a person with id 0, and `includePersonInBackup` accepts everybody without a group, so the row is uploaded. With a group, id 0 is not a member and the row is rejected. The query lets a sent row through.

## 4. Fixture and tests

- **The fixture.** It throws `SQLiteException` from `getString` at the marked cell, with `isNull` false and `getType` BLOB. The exception cannot be swallowed by `performQuery`'s own `catch`, because the provider only builds the cursor and the throw comes later, at the read. The seed query, which has no `_id`, is handled through `returnedIds`. `LateVisibleSmsFixtures.kt` is not edited.
- **MMS and call log.** `ac1` and `ac2` assert the exact ordered uploads, including `MMS <id>` and `CALLLOG <id>`, so the criterion is really tested. I read the MMS path end to end (address query, recipients, group check, headers, multipart body, watermark in seconds) and found nothing that fails on the fixture's rows. The fallback is sound, with one correction of where it applies (O-1).
- **Red and guard.** I traced all 16 tests on the unfixed code. The 12 red tests meet the exception at the lines the plan's table 5.1 gives, and the 4 guards never reach it. No red test can pass without the fix, and the tool also checks that each failure carries the fixture's own message.
- **Key vectors.** I recomputed all four from the format in `SmsBackupWindow.java`, without the app's code: `d6a72b9c218f03eb`, `3706ccdcb316cbe4`, `34fff912efb1ceac`, `405f39e6f69b5545`. All equal.

## 5. Injections

Each old text occurs once, and each mutated file has the listed blob (seven of seven, `MessageConverter.java` as CRLF). I derived all seven failing sets by hand from the test text; they match:

| Id | Size | Why |
|----|------|-----|
| M-B1 | 12 | The exception returns: the red tests |
| M-B2 | 9 | `ac1` ×2, `ac3c`, `ac3d`: the stored key has `[BLOB]`, the cursor key is empty, so the row is uploaded again. `ac2` ×4: the exact record entry is missing. `ac5b`. The seeded rows agree with themselves, and a null date gives no key |
| M-B3 | 9 | Every test that reads a binary address, or a binary date (`ac6`) |
| M-B4 | 9 | Every test that reads a binary body, or a binary date (`ac6`) |
| M-B5 | 1 | `ac7` |
| M-B6 | 1 | `ac5a`: the only keyed row with a null address or body |
| M-B7 | 6 | `ac1` ×2, `ac3c`, `ac3d`, `ac4` ×2: the tests that upload a binary row |

Every test is hit at least once. The write-ahead line, the blob check after the edit, the restore "whatever the result" and the clean check are all present, and the recovery commands work (section 8).

## 6. Steps and commands

- Nothing is read before it is written. The class lists are explicit; the seven regression classes hold 56 tests at `HEAD`, so `files=8 tests=72` is right.
- Both full gates write their own `exit=` line, wait for the completion notice and forbid polling.
- **No line calls `unzip` or `zipinfo`** (ruling 100), and no line calls the external `diff` or `cmp`.
- The four reused tools under U-063 and U-069 that the plan names exist and are tracked. I read three of them (`sanitize.py`, `junit_totals.py`, `jacoco_classes.py`): they take the arguments the plan gives. I did not read `jacoco_pkgs.py`.
- Rulings 81 (row D11) and 96 (I0 step 2, row D3) are present.

## 7. Decision table, AC-12, criterion map, final checks

- Each step with an expected value cites a row, and each row says what to do. The restore comes before the stop inside an injection (D9, D10).
- **AC-12.** Each of the three lines occurs exactly once at `HEAD` as a whole line. U-074's only edit to `BackupWorker.kt` (its E-B1) inserts one other line in the `catch` of `doWork`, and U-074's own check requires the same three texts once. This story does not edit the file.
- All 16 criteria, IC-1, IC-2 and the plan obligations have a step.
- The final checks prove the single production file, the unedited tests (so also `LateVisibleSmsFixtures.kt`), the seven call lines and the count `C0 + 16`.
- SC-1 to SC-3 are applied as accepted.

## 8. Self-test rows re-run

| Row | Result |
|-----|--------|
| S1, S2, S3 | As stated (section 1). I did not run `text start` on the fixed tree |
| S4 | All seven injections: count 1 and the listed blob. The fixed file and M-B1 to M-B6 compile with `javac` against the Android 36 platform jar |
| S5 | Replaced by my own derivation by hand; same sets |
| S6 | Each run id with its right set: exit 0. Wrong reason, no failure for RED, one test missing: exit 1 |
| S7 | `1`, `1`, `1` |
| S9 | Both files damaged: `sha256sum -c` exits 1. After the recovery commands (LF form for `$WIN`, `--filters` for `$MC`): exit 0, porcelain ` M $WIN` only |
| S16 | All four keys equal |

## Blockers

None.

## Observations

**O-1. An MMS problem in the fixture shows in the green run, not the red run.** Row D6 covers "a failure only around MMS" in the red run. On the unfixed code no test gets that far: `ac1` fails in the second run's fetch, and `ac2` fails at the rejected SMS, both before any MMS is converted. The first MMS conversion is in I2 step 2, where row D7 applies (stop and report, never change an assertion). The outcome is still a safe stop. Suggested addition to D7: "a failure only around MMS (`MMS 1` missing) means the fixture needs an amendment; the fix stays in place".

**O-2. The plan says the red run ends before any production edit, so R2 is not settled there.** Following from O-1, a clean red run does not confirm risk R2 in section 8. The implementation log should not claim that it does.

**O-3. Restores change the file on disk outside the Edit tool.** After each `cp`, the tool may ask for the file to be read again before the next edit. That is not a mismatch under D2; read the file and repeat the same edit.

**O-4. Skip with a binary date, for the second BUG-031 story.** Skip reads the newest date with `cursor.getLong(0)` (`BackupItemsFetcher.java:193`), and the platform documentation says this throws `SQLiteException` for a BLOB. SQLite sorts a BLOB above every number, so such a row would be the newest and Skip would fail. The line does not go through this story's reader, and binary dates are out of its scope. Nothing to change here.

## What I ran

- `git show`, `git grep`, `git ls-files --eol`, `git log` and `git diff --stat` on the repository, read-only.
- In a scratch repository outside it: the extraction, hashes, edits, injections, `u079_check.py` in both modes, the recovery commands, and `javac` of the fixed and mutated reader with stub annotations.
- A read of the SDK's cursor sources for API 34 and 36.1.
- Records 18, 28 and 29 of the decision appendix.

I read no working-tree file under `app/` or `app/build`, and used no Gradle, test, device or network.

## What I could not check

- The behaviour of the 16 tests on Robolectric, including the first whole MMS conversion (rows D6, D7).
- The Kotlin compile of F1 and F2: I read them against the harness but did not compile them (the plan's S15 did, with stubs).
- Robolectric's own `CursorWindow` shadow, which the plan read in bytecode. The tests do not depend on it.
- The JaCoCo totals after the fix, and the start blobs as U-074 will leave them (I0 checks these).
- Self-test rows S8 and S10 to S15 as the planner ran them.
