---
artifact_type: plan-review
story_id: "U-077"
gate_id: "plan-review"
checkpoint: "plan-gate"
verdict: "PASS"
agent: "Solution Architect (separate reviewer instance)"
subject: "sdlc/artifacts/build/sprints/sprint-025/U-077/plan.md (iteration 1 with Amendment A1, blob 519c5c1698d4c212c36aa6a5c2a251875bd79ca4)"
iteration: 2
blockers: 0
observations: 2
---

# Plan Review: U-077 — Re-check of Amendment A1

**Verdict: PASS, no open blocker.** B-1 is closed, the same gap is closed in the rest of the device check, and the parts reviewed before are unchanged.
The first record (iteration 1, FAIL) stays below.

Scope: the changes of A1 and what they touch (ruling 73). The plan's blob was `519c5c16…` before and after the check. HEAD was `b39a3970`; nothing under `app/` or `gradle/`
differs from `127482b9`. Scratch scripts ran in the scratch folder behind a directory guard (ruling 116).

## 1. B-1: closed

The tool taken from the plan has blob `ff8c6fdd…`. Against the first version only `log` and its help line differ. The blocks of section 10, steps 2 to 5, were taken from
the plan and run in order. A stand-in for `adb` returned only log lines at or after the requested time, so each dump held what the real one would.

| Constructed log | Step 4 | Step 5 |
|---|---|---|
| Process 1111 runs before `H` and crashes; 2222 does the backup (my first case) | `P=1111,2222,1111,2222`, `fatal=1`, `crash-by-name=1`, **`RESULT NOT CLEAN`, exit 1**, although the run line says `SUCCESS` | `NOT CLEAN`, exit 1 |
| Clean run | marker `1`, `RESULT clean`, `result=SUCCESS`, `backedUp=1` | clean |
| Another app crashes | `crash-by-name=0`, `RESULT clean` | clean |
| Start of the log lost | marker `0`, so the dump does not count, although the tool prints `clean` | marker `0` |

The first version of the tool still prints `RESULT clean` on the first case, so the change is what finds the crash.

## 2. The same gap elsewhere: no remaining false pass found

- **Between the steps:** `G` is taken before step 3's dump, and steps 4 and 5 read from `G`. The log is covered from the upgrade to step 5.
- **Missing marker:** steps 3, 4 and 5 each require the count `1`. The rule for `0` is "not conclusive, never a pass". No branch turns it into a pass.
- **The app is not running before the SMS:** no SMS is sent, and the log is still read. If the steps are repeated, step 3 reads from the same `D1`, so an earlier crash is found again.
- **Older waiting backup:** the result and the run line are read from `TT`, the trigger's own time.
- **Restart:** the step counts only after `gone-exit=0`. `toggle-boot` is the app's first line after its start, and a crash is counted by name without process ids.
- **Files from an earlier run:** `OW` is new and empty, and every file is written with `>`. A failed command leaves an empty file, and the tool does not accept an empty log.

## 3. The first review's observations

| # | Result |
|---|--------|
| O-1 | Closed. Step 6 has three calls; the longest wait is 450 s |
| O-2, O-4 | Closed. Values are typed out in every call; the text on other devices is there |
| O-3 | Closed. Row D10 needs the lint report; without it row D9 applies |
| O-5, O-6, O-8 | Taken as stated |
| O-7 | Closed. The `rm` comes first, so a refusal leaves nothing edited |

The `rm` lines (4.0 OLD, 4.0 LINT, I2, section 3) were read again. All paths are literal and relative, with no variable and no wildcard. Outside `app/build` only the story's two files are named.

## 4. Unchanged parts: confirmed

- The ten old and new texts of E-1 to E-5 are identical to those I applied in the first review. That tree still has the three predicted blobs.
- The new tool gives the same results there: `text fixed` with `mismatches=0`, ten slips found by `inject`, four by `mergedinject`, and `18/32` with two spare lines.

## 5. What A1 could have broken: nothing found

- Step numbers, row references and the criterion map agree with the text.
- **T22, T25 (clean run and other app) and T26** were run again with my own stand-in: as stated. For T29, U-075's real log of an old build still gives `toggle-of-the-receiver=2`, `NOT CLEAN`.
- The new statements that I spot-checked hold. In Android 7.0, 8.0 and 9 the refusal text is present and `restoreComponentSettings` is absent.
  `allowBackup` is true, and two files are excluded. The sentences listed "for the v5 record" are at the lines given.

## Observations (neither blocks)

| # | Where | Observation |
|---|-------|-------------|
| A-1 | Section 10, step 4, "Pass" | `trigger` and `enqueued-incoming` are now counted from `G`, so a trigger between `G` and the SMS also counts. The text "Not conclusive: no trigger after the third wait" already rules out a pass in that case. Adding "`TT` is set" to the Pass line would make it plain |
| A-2 | Section 10, "When a log dump counts" | Android keeps separate log buffers. The marker is in the main buffer, so it shows that the app's own lines are complete. Crash lines are in the crash buffer and `Start proc` lines in the system buffer (recalled). The crash buffer gets few lines, and `crash-by-name` needs no process id, so I see no practical gap. The sentence "the log then reaches back to it" is true for the main buffer only |

## Not Checked

- Any real Gradle, lint, `adb` or device result.
- Self-test rows T23, T24, T27 and T28, and the older-backup case of T25, were read but not run again.
- The planner's hash comparison of the section 4 blocks was not repeated; the section was read again.
- The contract and depth reports themselves. Their findings were seen only through the amendment's table.

---

# First Record (iteration 1, verdict FAIL)

The text below is unchanged; its front matter is now the one above (it said: verdict FAIL, 1 blocker, 8 observations).

# Plan Review: U-077 — The SMS-Received Receiver Is Removed

**Verdict: FAIL, one blocker.** It is in the orchestrator's device check (section 10, step 4), not in the developer's part. The removal,
the five edits, the check tool, the Gradle steps, the injection and the coverage prediction hold. The fix is one or two lines.

Code was read at `127482b9` with `git show` and `git archive`. HEAD moved to `30e47603` during the review (the sprint 024 retrospective; nothing under
`app/` or `gradle/`). Scratch work was outside the repository. No Gradle, device or network was used.

## Blocker

### B-1. The device check's step 4 can say `RESULT clean` although the app crashed

**Where.** Section 10, step 4, third block: `logcat -d … -T "$H" > incoming.txt`, then `P=$(pids "$OW/incoming.txt")`.

**What happens.** `pids` collects process ids from two places: the `Start proc` lines in the dump, and `pidof` after the run. In step 4 the app is
already running, because step 3 started it. Its `Start proc` line is older than `H`, so it is not in a dump that begins at `H`. If that process
crashes after the SMS and Android starts a new one that finishes the work, `pidof` returns only the new id. The tool then ignores every
line of the crashed process, including `FATAL EXCEPTION`. All of the step's pass conditions can still hold, although the story's IC-3
step 4 requires "no `FATAL EXCEPTION`".

U-075's procedure, from which this step is taken, does not have the gap: it dumps from `D1`, taken before the app is opened, and passes the
later time only as `--after`. U-077's plan changed the start of the dump to `H`.

**Reproduced** with the plan's own tool and its `pids` function (`pidof` replaced by a stand-in that returns the current id, 2222):

| Constructed log | Ids passed | Result |
|---|---|---|
| Process 1111 (alive before `H`) writes `FATAL EXCEPTION: main`; 2222 starts and writes the trigger and enqueue lines | `2222` | `fatal=0 trigger=1 enqueued-incoming=1`, **`RESULT clean`, exit 0** |
| The same, with both ids | `1111,2222` | `fatal=1`, `RESULT NOT CLEAN`, exit 1 |
| The same, dump starting before 1111's `Start proc` line, `after` = `H` | `1111,2222`, found by `pids` itself | `fatal=1`, `RESULT NOT CLEAN`, exit 1 |

**Why a blocker.** Ruling 73: a possible false pass. A crash caused by this removal would more likely show in step 3, which reads the ids correctly,
so the likelihood is low. The step still claims something it does not check.

**Fix.**
1. In step 4, before the SMS is sent, record the running process and keep it:
   `"$ADB" -s $SER shell pidof com.zegoggles.smssync | tr -d '\r' | tr ' ' ',' > "$OW/pid-before.txt"`. Stop if the file is empty.
2. Pass the union to both tools: `P="$(cat "$OW/pid-before.txt"),$(pids "$OW/incoming.txt")"`. Both ignore repeated ids.
3. Add a self-test row with the first log above: expected `NOT CLEAN`.

Dumping from step 2's `D1`, with `"$H"` still passed as `after`, also works (third row), but only while the log buffer still holds the
`Start proc` line. With up to 20 minutes of waiting, recording the id is the safer form.

## Observations (none blocks)

| # | Where | Observation |
|---|-------|-------------|
| O-1 | Section 10, step 6 | The block's waits add up to about 725 s (60 + 540 + 120 + 5). Sent as one call, that is over the 600 s call limit the section sets. Split it after the `wait-for-device` line. Effect: a false stop |
| O-2 | Section 10, "Shell" | Section 4.0 says shell state does not persist; section 10 does not repeat it. `SER`, `D1`, `H`, `OW`, `CK` and the two functions are used across calls. Say that they are typed out in each call, as U-075's procedure does |
| O-3 | I2, row D10 | "Lint exits 0, or no `MissingClass` names the receiver" is recorded as "lint does not guard this". A lint run that ended for another reason (no report file, a crash) would be recorded the same way. Record that conclusion only if `lint-results-debug.xml` exists; otherwise use row D9. No criterion depends on it |
| O-4 | Section 10, device selection | The loop asks every attached emulator for its name, so a running `Pixel_10_Pro` would get one read-only console query. U-075 has the same line, and adds "never send anything to that serial" and what to do when no or two devices match. Take over that text |
| O-5 | L11 | Can be raised from "recalled" to "read" for the lint version cached here. In `lint-checks` 32.5.3, `MissingClass` is created with severity `ERROR`, and the detector has no call that turns it off by default. The version after U-071 was not read; J-1 shows it |
| O-6 | 2.5 | The review request assumed that U-076 changes `BootReceiver`. It does not: U-076's plan requires an empty diff for `$S/receiver` and `App.java`. The prediction of 18/32 therefore stands |
| O-7 | I1 step 1 | If the `rm` is refused after the edits, the tree holds the class without its entry and toggle. That compiles and is harmless, and the plan stops there. Running the `rm` first would show a refusal before anything is edited |
| O-8 | SC-1 to SC-7 | None of the seven accepted rulings hides a defect. For SC-1, two waits of 450 s are right for a trigger that fires at most once per fifteen minutes |

## What Was Checked

### 1. Completeness of the removal: complete

- `git grep` outside `sdlc/` for the class name or `SMS_RECEIVED` gives 17 lines in 5 files, exactly the plan's list. None is missing.
- Only the removed element declares `SMS_RECEIVED`. `compat.SmsReceiver` declares `SMS_DELIVER`, which stays.
- After the edits `App.java` still uses `ComponentName`, `PackageManager`, the three static imports and `BootReceiver`. No import becomes unused and none is missing.
- `setBroadcastReceiversEnabled` keeps one statement and two callers. `isFirstBackup()` and `isLoginInformationSet()` have other callers.
- `AppLog.appendAndClose` loses its only caller in the main code. This is a harmless leftover, for housekeeping if wanted.
- The plans of U-074 and U-079 do not name the class or the broadcast.

### 2. The five edits: correct

The start tree was HEAD's files plus U-076's edits, made with that plan's own tool (blob `e1ef1740…`), with CRLF working copies.

- All five start blobs equal the plan's. Each old text occurs exactly once. The three blobs after the change equal the plan's.
- Numstat `0 9`, `1 3`, `1 1`, `0 111`, `0 78`; one, three and one hunks; three ` M` and two ` D` lines. This is what the commit list expects.

### 3. The hazard: confirmed, and no step runs on it

- **Confirmed in the Android 16 image** (`PackageManagerService` bytecode): with a target SDK of 16 or more, an undeclared component gives
  `IllegalArgumentException` "Component class … does not exist in …". The message text is also in the 10, 13, 14 and 15 images. The plan says "read", correctly.
- **Entry gone, toggle kept:** no Gradle or device step runs in this state. The edits and the deletion come before the next Gradle run, and with the class gone the compiler rejects the toggle.
- **Entry kept, toggle and class gone:** this is J-1's state. It runs only the manifest task and lint, and builds no APK. I3 removes the old outputs before its gate, after the restore.
  On a device such an entry would name a missing class; the system does not deliver this broadcast to it (BUG-023).

### 4. The stored state: the check works, as information

- `restoreComponentSettings` exists in the Android 15 and 16 images and not in 10, 13 and 14. On 16 it removes undeclared names from both lists, and `commitPackageSettings` calls it.
- With constructed dumps, a record that is kept shows `enabled-list=True` and exit 0: information, as AC-10 asks. A receiver still in the resolver table gives exit 1.

### 5. The check tool and the build outputs: sound

- The extracted tool has blob `cee09be2…`. It was read in full and writes no file.
- **Stale files:** the outputs are removed before each run and evidence is written with `>`. A missing or empty manifest gives exit 2, an empty `aapt2` text exit 1.
- **Tool paths:** `aapt2` (build-tools 36.0.0) and `adb` exist where the plan's `sdk_dir.py` line points. APKs are read with `zipfile`. `apkanalyzer` and `dexdump` are not used.
- **The `rm` lines (4.0 OLD, 4.0 LINT, I2, section 3):** every path is literal and relative, with no variable and no wildcard. The only recursive one is
  `app/build/test-results/testDebugUnitTest`. Outside `app/build` only the story's two files are deleted, as plain deletions. They were read, not run.

### 6. Lint as the guard: sound

- `MissingClass` is not in `lint.xml`, not disabled in the `lint` block, and not in the 26 baseline entries. `warningsAsErrors true` is set. CI runs `lint`.
- J-1 expects both lint's non-zero exit and a `MissingClass` issue that names the receiver, so a warning with exit 0 would not count as found.
- The plan stops if lint fails at the start (D6), and compares unmatched baseline entries with the start's own number (D7), whatever U-071 and U-072 leave.

### 7. Counts and coverage: confirmed

- The deleted test file has 4 `@Test`; the count at HEAD is 845.
- The floor is 0.50. The last committed figure is 39/58 (U-075, I0 and I6).
- Counted by hand from the sources and tests: 21/26, 10/11, 8/10 and 0/11, which add up to 39/58. After the removal: 18/32 = 56.25 %.
- The floor needs 16 lines, so two are spare. The figure depends only on two unchanged classes and their tests. A new JaCoCo or AGP version could move it; I0 measures it before the first edit and D5 stops.

### 8. Device step

Apart from B-1, O-1, O-2 and O-4 it follows the rules: `Pixel_9_Pro` only, the app's own state only, no screenshot or UI dump, no device path (so no `MSYS_NO_PATHCONV`), no
single wait above 540 s, and one SMS with two waits.

### 9. Self-test rows run again

| Row | Result |
|-----|--------|
| T1, T3, T4, T5 (first half) | As the plan states |
| T2 (blobs, text checks, baseline, counts) | As the plan states: `mismatches=0`, then `18`; 26 entries, none names the receiver |
| T6, T7 (accepting half) | As the plan states, on U-068's real manifests; the merged difference is `0 9` (debug) |
| T8 (`apk`) | As the plan states, on small constructed APKs in both states, and one without any receiver (exit 1) |
| T15, T17 | As the plan states, on constructed inputs |
| T18 | **Gap:** no row has a process that was alive before the dump began. See B-1 |
| T19 | `result=SUCCESS`, `backedUp=1` |

## Not Checked

- Any Gradle, lint, `adb` or device result. The `dumpsys package` layout was only constructed.
- The start state after U-074, U-079, U-071, U-072 and U-076, beyond their plans. The plan's I0 stops on a difference.
- `MissingClass` in the lint version that U-071 brings.
- Self-test rows T9 to T14, T16 (second half), T20 and T21 were not run again.
- The two platform rules the plan marks as recalled: `SMS_DELIVER` needs `RECEIVE_SMS`, and what the SMS role requires.

## Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| Plan U-077 | `sdlc/artifacts/build/sprints/sprint-025/U-077/plan.md` | Subject, in full |
| Story U-077 | `sdlc/artifacts/build/sprints/sprint-025/U-077-sms-received-receiver-removed.md` | Criteria, in full |
| Plan U-076 | `sdlc/artifacts/build/sprints/sprint-025/U-076/plan.md` | Its edit tool (run), its file list |
| Plans U-071, U-074, U-079; story U-072 | `sdlc/artifacts/build/sprints/sprint-025/` | Searched for this story's files, the receiver, lint and coverage |
| Plan and evidence U-075 | `sdlc/artifacts/build/sprints/sprint-024/U-075/` | Device procedure, coverage, real log, `ac12_run.py` |
| Evidence U-068 | `sdlc/artifacts/build/sprints/sprint-024/U-068/evidence/` | Merged and packaged manifests, tools |
| Tools U-063 | `sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools/` | `sanitize.py`, `jacoco_pkgs.py` |
| Source at HEAD | `app/src/main/java/com/zegoggles/smssync/receiver/` (all four), `App.java`, `scheduler/BackupScheduler.java`, `app/src/main/AndroidManifest.xml` (parts) | The removal |
| Tests at HEAD | `app/src/test/java/com/zegoggles/smssync/receiver/` | Counts, coverage |
| Build and lint configuration | `app/build.gradle` (lint block, Rule 11), `app/lint.xml`, `app/lint-baseline.xml`, `.github/workflows/ci.yml` | Sections 6 and 7 |
| Platform and lint classes | Robolectric images 10, 13, 14, 15, 16; `lint-checks` 32.5.3 | Sections 3, 4 and 6 |

The contract CNTR-MODERNIZATION-004, CR-016, CR-017 and the designs were not read again; the plan's and the story's quotations were used.
