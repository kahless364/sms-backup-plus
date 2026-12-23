---
artifact_type: qa-results
story_id: "U-076"
verdict: "PASS"
agent: "QA Analyst"
timestamp: "2026-12-23T20:20:00Z"
ac_total: 21
ac_passed: 21
ac_failed: 0
tests_run: 913
tests_passed: 911
---

# QA Validation: U-076

## Verdict: PASS

All 21 criteria, IC-1 and IC-2 are met. AC-5 is met with a stated reading: "a running regular backup is not stopped" is read in the library and is **UNVERIFIED at run time**. My gate and both repeated injections gave the expected results.

**Four things need your attention before the close:**

1. **The debug APK's hash differs from the developer's** (Q-1). The build is not byte-reproducible, so the hash does not show that the device check covers the code to be committed. The blobs recorded at the developer's gate do support it.
2. **A blocking wait added on the caller's thread passes both scheduler test classes** (Q-2). The shipped code does not block.
3. **R-1 needs your ruling.** I judge a binding hand-over to U-083 sufficient, but U-083's present plan does not contain that test (Q-3).
4. **The story's Implementation Notes still read "None yet"** (Q-4). AC-3, AC-5 and AC-7 ask for entries there.

Line numbers without a file name are `app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt` (blob `bc397dda`). "Test" is `app/src/test/java/com/zegoggles/smssync/service/WorkManagerSchedulerRegularBootTest.kt`. `E/` is this story's `evidence/`.

## State of the tree

| Check | Before my first run | After my last run |
|-------|---------------------|-------------------|
| `WorkManagerScheduler.kt` | `bc397dda565d19272bb8b651b9103a384bfb32be` | the same |
| `BackupScheduler.java` | `bbb2945f5680ff5cb62c26b649907053cc46913a` | the same |
| `git status -- app` | the two files, plus the new test | the same |

HEAD stayed at `ed66d4b4`. During my work `sdlc/artifacts/stories/BUG-043-…md` appeared as an unfilled template. It is not mine.

## Acceptance Criteria Results

| AC | Status | What I verified, and where the proof is |
|----|--------|------------------------------------------|
| AC-1 restart keeps the registration | Met | `:273` calls the shared path; `UPDATE` at `:312`. Test `:113-123` asserts one periodic entry, 3 600 000 ms, the same id, generation + 1. Test `:138-165` adds a registration that has run: same period count and next run. Red at Start; passed in my gate; seen on the device, step (i) |
| AC-2 restart with nothing registered | Met | `:297-307`. Test `:412-436` asserts the 60 000 ms delay, tag, `UNMETERED`/`CONNECTED`, no charging, `EXPONENTIAL` 30 s, one boot line, no fallback |
| AC-3 one-time entry is replaced | Met | `:320`, `:334-355`. Six tests (`:172-193`, body `:438-449`) assert a new id, no one-time entry left and one warning. State (c) `SUCCEEDED` is tested, with a stand-in worker (SC-3). My M-2 run fails all six. Device step (ii) |
| AC-4 one work kind per name | Met | Tests `:200-220`, body `:451-461`: one non-terminal tagged item, periodic, under `REGULAR`, and no tagged id under another name |
| AC-5 restart neither cancels nor resets | Met with a stated reading | `:263-274` builds no one-time request; `OneTimeWorkRequest` occurs only at `:154`, `:399`, `:440`, `:475`. `CANCEL_AND_REENQUEUE` (`:350`) is reached only from the failure listener. Running worker: see "Judgement on R-1" |
| AC-6 fallback re-checks the gates | Met | `:336-344` reads all three again. Tests `:228-237`, body `:463-487`: the gate is open at the first read and closed at the second; seed and content trigger unchanged; the line names the closed gate. A separate case for each gate |
| AC-7 library facts settled first | Met; copy to the story open (Q-4) | Plan 2.3 with sources; probe 6 of 6 (`E/I2-red-cases.txt`), readings in `E/I2-probe-lines.txt`. No stop condition was met. I read `WorkerUpdater` in 2.9.1 myself: the type check comes before the cancelled case, and the failure only marks the `Operation` |
| AC-8 "Never" on the settings path | Met | `:287-292`. Tests `:283-289`, body `:489-505`: `null`, nothing non-terminal under the name or tag, one "Never" line. −1, 0, and −1 after 3600 without `cancelAll()` |
| AC-9 "Never" at a restart | Met | The same block, through `:273`. Tests `:292-298`. Device step (iii), second part |
| AC-10 old 15-minute backup removed | Met | Tests `:301-304`, body `:507-521`, seeded directly at 900 s |
| AC-11 positive intervals (guard) | Met | `:294`; Tests `:315-331`; the comment says what the test does not pin |
| AC-12 incoming path (guard) | Met | Test `:335-348` |
| AC-13 gates and content trigger (guard) | Met | `:186`, `:264` come first; Tests `:356-406` cover (a) to (d) |
| AC-14 existing tests unedited | Met | `git diff HEAD -- app/src/test` is empty. All 881 earlier cases ran in my gate: 879 passed, 2 skipped as before |
| AC-15 scope | Met | `git diff --name-only`: exactly the two files. I read the whole diff: every change is in an allowed place, and the port's changes are javadoc only. Tracked design, requirement, build, lint and `gradle/` files are unchanged |
| AC-16 comments | Met | (a) `:120-124`; (b) `:169-184`; (c) `:245-262`; (d) `:43-49`; (e) `:74-77`; (f) `BackupScheduler.java:36`, `:61-69`, `:76-77`, `:89-102`; (g) no old sentence left; (h) both README sentences are true, now at `README.md:241` and `:313-314` |
| AC-17 K-1 can be deleted | Met | Contract table below; every K-1 clause has code and a test |
| AC-18 gate and coverage | Met | My gate, below. `assembleRelease` and the Start gate rest on `E/I6-gates.txt` and `E/I0-gates.txt`; my command did not include them |
| AC-19 counts | Met; repeat with the commit | HEAD 881 by the project's command; working tree 913 with `git grep --untracked`. The difference is the 32 cases of the new class |
| AC-20 injections | Met | All nine logged sets equal table 4.8. I repeated M-2 and M-4 with the same result. T11, T12 and the seven guards are broken by no injection, as the plan states |
| AC-21 device | Met, on the orchestrator's record | Judged step by step below |
| IC-1 callers | Met | My grep: `App.java:377` and `BootReceiver.java:33` only; signatures unchanged (`BackupScheduler.java:71-72`, `:104-105`) |
| IC-2 identity | Met | Name, tag and class kept (`:297`, `:303`, `:311`); no `"BOOT"` literal (grep exit 1) |

**Start conditions**

| Id | Status | Basis |
|----|--------|-------|
| S-1 | Met | Predecessors done, by the log; HEAD's subject closes U-072 |
| S-2 | Met | Follows from S-1 |
| S-3 | Met | Start blob `0194308c`, recorded in `E/I0-start.txt` and the log |
| S-4 | Met | WorkManager 2.9.1 |

**Plan obligations**

| Id | Status | Basis |
|----|--------|-------|
| P-1 | Met | Probe lines and my own reading. A never-run registration's first run moves (H-2) |
| P-2 | Met | Probe passed; no test waits on time |
| P-3 | Met | `SUCCEEDED` is reached |
| P-4 | Met with correction SC-6 | The backoff is read by reflection |
| P-5 | Met | Anchors found once each, by the log |

## Integration Path Verification

| Component | Entry point | Call path | Verified |
|-----------|-------------|-----------|----------|
| `scheduleBootup()` | Restart | `BootReceiver.java:31-33` → `:263` → `registerRegular` `:285` | yes |
| `scheduleRegular()` | Settings event, app update | `App.java:290` → `rescheduleJobs()` `:373-377` → `:185` → `:285` | yes |
| `onRegularUpdateResult` | Failed `UPDATE` | `:320` → `:334` | yes; seen on the device twice |
| `logFailedReRegistration` | Failed fallback | `:354` → `:362` | yes; Test `:245-276` |

## Behavioral Contract Verification

CNTR-MODERNIZATION-004, read at v5.

| Clause | Implementation | Match |
|--------|----------------|-------|
| `scheduleRegular()` block (`:66`) | `:185-195`, `:285-322` | yes |
| `scheduleBootup()` block (`:81`) | `:263-274`, `:285-322` | yes; the "running" sentence by reading |
| `REGULAR` row (`:188`), no `BOOT` name (`:197`) | `:294-315` | yes |
| INV-1 (`:297`), `ExistingPolicy` note | `:312`, `:350` | yes |
| INV-2, INV-3 for `REGULAR` | `:301-302`, `:553-563` | yes |
| Rule 4 (`:342`) | `:264-273`, `:334-355` | yes; the exception after a WorkManager error is in the v5 text |
| Rule 4a (`:343`) | `:287-292`, with the degraded gate first | yes |
| Regular example (`:424`) | `:287-315` | yes |

K-2, K-3 and K-4 belong to U-077, U-081 and U-083 and remain open.

## Requirement Scope Coverage

| Requirement | Scope item | Covered | Evidence |
|-------------|------------|---------|----------|
| REQ-MODERNIZATION-005 | "Preserving all current scheduling behavior", as amended by CR-017 | yes | `:263-322` |
| REQ-MODERNIZATION-015 AC-13 | No failures, at most 2 skipped, count rule | yes | My gate; AC-19 |
| REQ-MODERNIZATION-016 AC-8 | Tests carried across WorkManager 2.12.0 | handed to U-073 | Its AC-23, IC-8 and hand-over 3 name this story |
| DES-MODERNIZATION-005, INV-1 row (`:381`) | Cases (1) to (4), red on the old scheduler | yes | AC-1 to AC-4; `E/I2-red-sets.txt` |
| DES-MODERNIZATION-005, "Never" row (`:385`) | Cases (1) to (3), red, plus guards | yes | AC-8 to AC-11 |

**Capabilities inventory.** I read every RETAINED row at its cited line; all are present. The four removals each cite a criterion or the story's Terms.

## Test Results

Six Gradle builds, one at a time, plus one `./gradlew --stop`. No repository refusal, no lock-file failure, no repeat.

| # | Command | Time | Result |
|---|---------|------|--------|
| 1 | `clean :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification` | 132 s | `exit=0` |
| 2 | `:app:jacocoTestReport` | 15 s | `exit=0`; tests up to date, not run again |
| 3 | M-2, new class | 42 s | `exit=1`, expected |
| 4 | M-4, new class | 37 s | `exit=1`, expected |
| 5 | QA-1, `assembleDebug` and two classes | 42 s | `exit=0`, not detected |
| 6 | `:app:assembleDebug` after the last restore | 22 s | `exit=0` |

Run 2 was needed because the gate command writes no coverage XML after a `clean`.

- **Totals:** 913 tests, 0 failures, 0 errors, 2 skipped; the 32 new cases all passed. Same as `E/I6-junit-totals.txt`.
- **Coverage:** every floor held. My per-package list equals `E/I6-jacoco-packages.txt` line for line, so neither unstable pattern appeared. Scheduler 170 of 219; the class itself 162 covered, 25 missed. The one new uncovered line is `:374`.

## Regression Results

I compared my cases with the reports of the developer's final gate: the same 913 names, each with the same status. `E/I0-*` holds totals only and no case list. The 881 therefore rest on the count, the unedited test files and this comparison.

## Q-1: the APK hash

| Build | SHA-256 |
|-------|---------|
| Developer, used on the device | `f64e77e3d9e6de4008669a598bc9f5a3067f75dadff1a9d95c38b134bc321634` |
| Mine, after `clean` | `98a67cdaeee8330e15ba0acbbd9dea5f02b7472c716b7a690024b8b28800ee32` |
| Mine, incremental, same source | `5a9d4b3d6b69187d00e516c3d38bbf57ee8c269a89bab67da170515a656cc5bb` |

- My two builds have the same source and different hashes. All 537 entries have equal checksums and sizes; only their order and the file's size differ. **So a different hash does not mean different code.**
- **I could not compare my build with the developer's.** The ordered `clean` deleted that APK, and I had not saved a copy first. That was my omission.
- **What supports the device check:** `E/I6-final-checks.txt` records the developer's hash beside the two production blobs, and those are today's blobs. That is a record, not my observation.
- **To settle it:** compare the CRC and size of each entry in your kept copy with a fresh build. Equal entries prove it. The hash is unsuitable for this in later stories too.

## Failure-Injection Spot Checks

I applied M-2 and M-4 with the table's exact texts, from my own script and my own saved copy. I chose them because they remove the two halves of the fix: the repair (BUG-027) and the "Never" rule (BUG-026).

| Id | Injected blob | Failing tests | Against table 4.8 and `E/mutations/` |
|----|---------------|---------------|--------------------------------------|
| M-2 | `658f9008` | 10: the six one-time-seed tests, the three gate tests, `fallback_itselfFails_…` | equal to both, at the named assertions |
| M-4 | `c4df6e16` | 8: three `never_…`, three `boot_never_…`, two `upgrade_…` | equal to both, at "returned job" |
| QA-1 | `69cce1c8` | **none**; 57 of 57 passed | not in the table |

**Restore proof, the same after each:** blob `bc397dda565d19272bb8b651b9103a384bfb32be`; `git diff --stat -- app/src/main` unchanged (155 insertions, 52 deletions); production diff hash `100c1b6f54ac1052e72c8b4afa3ea0d786c7d171`.

**Q-2 (Low, as the reviewer's R-3): a blocking read is not detected.** QA-1 adds `failureOf(result)`, which waits, just before the listener at `:320`. I chose it because "no blocking call" is a binding constraint, and because at a restart the wait would be on the main thread. I ran the two scheduler classes, not all 913 tests.
- **A test that would catch it:** a stand-in for WorkManager, as in Test `:245`, whose `Operation` is still incomplete. `scheduleBootup()` must return, under a test timeout. The test then fails the operation and expects exactly one `CANCEL_AND_REENQUEUE`.
- Parts (a) and (b) of R-3 I did not run.

## Judgement on R-1 (Q-3): a running regular backup

- **Is AC-5 met as worded? Yes.** It says this part rests on P-1 (a), is recorded so and is not claimed as tested. The log does that. In 2.9.1, `updateWorkImpl` skips the scheduler's cancel and the rescheduling when `Processor.isEnqueued(id)` is true, and contains no call that stops a worker.
- **The reviewer is right about the reason.** AC-5 and the log say the harness cannot hold a run. `BackupWorker` cannot be held, but a waiting stand-in worker can, by U-083's reading; that has not been run yet. The log's justification is therefore weak. I do not fail the story on it, because the criterion itself accepts the reading. **The claim stays UNVERIFIED at run time.**
- **Must this story add the test? No.** A binding hand-over to U-083 is sufficient. If the claim were false, the result would be no worse than before: the old boot path always cancelled what ran under `REGULAR`.
- **Conditions I would attach:**
  1. Write it into U-083 as a criterion before this story closes. Its tests S5 to S7 hold a run against the switch-off, not against `scheduleBootup()`.
  2. The test asserts `RUNNING`, the same id, generation + 1 and "worker not stopped".
  3. It lands before U-073, which changes the library. The present order does that.
  4. U-083's planned total (953) changes with each added test, so its plan needs an amendment.

## Ruling 168 and the red run

- **The correction is right.** In the Truth 1.4.5 jar, `Platform$ComparisonFailureWithFacts` extends `org.junit.ComparisonFailure`, and there is no top-level class of that name. The tool's blob is the ruled `2341f1c4…`.
- **Nothing else changed.** Between the two result files exactly five lines differ: the four tests and the result line.
- **The red evidence holds.** `I2-red-cases.txt` lists 25 failures and 7 passes in the new class, and the 7 are the guards. `I2-red-messages.txt` holds 25 messages, and their counts per assertion match section 5.2:

| First failing assertion | Messages |
|-------------------------|----------|
| "after scheduleBootup(): the entry is periodic" | 4 |
| "after the call: the entry is periodic" | 6 |
| "that item is periodic" | 2 |
| "non-terminal REGULAR-tagged items" | 1 |
| "the fallback ran and did not re-register" | 3 |
| "returned job" | 8 |
| "the enqueues …" | 1 |

The messages file names no tests. The link from test to assertion is in `I2-red-sets.txt`.

## AC-21: the device check, step by step

Periodicity is read from WorkManager's database, as ruling 78 says.

| Step | Pass condition in plan section 9 | Files show | Result |
|------|----------------------------------|------------|--------|
| (i) | Boot line once, no fallback | `AC21-log.txt`, i-boot: `bootup`, then "registered REGULAR (UPDATE)" at 7200 s | Met |
| (i) | Same id, generation one higher, periodic only | `0264a729` before and after; generation 0 → 1; one periodic entry, none one-time | Met |
| (i) | Schedule kept | Period count 1 and attempts 0 in both; enqueue time 1798055421805 in both | Met |
| (ii) | Broken state first | `ii-broken`: one one-time entry, `ef4eb31d` | Met |
| (ii) | Fallback once, then one periodic entry | One warning; `ii-healed`: `e31b1b1e`, periodic, none one-time | Met |
| (iii) a | "Never" on the settings path | "Never" line; `REGULAR` cancelled; content trigger alive | Met |
| (iii) b | "Never" after a restart | `bootup`, boot "Never" line, no registration; nothing non-terminal | Met |
| (iii) c | Setting restored | Registration at 7200 s; `590b8e9d` periodic, `ENQUEUED` | Met |
| (iv) optional | First run off screen succeeds | Start line, then `SUCCESS` | Met; the run had nothing to back up |

- **Consistency check.** The enqueue times in the database fit the log times in every step, for example 14:01:38.393 in both for the healed entry.
- **Limit of (iii) a:** the settings path calls `cancelAll()` first. The device therefore does not show the new cancel by itself; the unit tests do.
- **What rests on your record alone:** the raw logs and the counts taken from them, that the app was not opened, the APK hashes, the copy checks and second copies, the preference values, the end state, and the job list and diagnostics (summarised, no lines kept).

**The incident does not affect any result, and the account is sufficient.**
- It happened after step (i) was read. In step (i) the entry survived its own power-off, as the equal id shows.
- Step (ii) needs only the old build's broken state before the fixed build goes on. `ii-broken` shows it after the repeat, with the old build's boot line.
- The content trigger's enqueue time in `ii-broken` (13:59:06) fits the described reinstall.
- That the app's data came back intact rests on your record.

**Does it cover the code to be committed?** Yes by the recorded blobs, not by the hash: see Q-1.

## Open Items for the Close-Out

**Before or with the commit**

| Item | Action | Owner |
|------|--------|-------|
| Q-1 | Compare the APK entries, or accept the recorded blobs | Orchestrator |
| Q-3, R-1, SR-5 | Rule on it; add the criterion to U-083 | Orchestrator |
| Q-4 | Copy the log's "Items for the story's Implementation Notes" into the story | Orchestrator |
| AC-14, AC-15, AC-19, IC-1, IC-2 | Repeat the greps and the count with the commit id | Orchestrator |
| X-1 | As CR-018's X-1a and X-1b: delete the K-1 line (contract `:312`) and shorten `:197` to "No `BOOT` unique name is used." | Orchestrator |
| SR-1, R-2 | BUG-043's file name covers both, but the file is an empty template; fill it before it is committed | Orchestrator |
| SR-8 | Leave `sdlc/.skill-context.json` out of the commit | Orchestrator |

**Handed to other stories and records**

| Item | Receiver |
|------|----------|
| R-3 with Q-2, R-4, R-10; optional SR-6 | U-083, with a plan amendment |
| SR-2 and the plan's race R4 | U-083 (its story names it) |
| SR-3 | BUG-032, item 3 |
| R-5: the completion barrier of three tests | U-073; the code review found it missing from U-073's hand-over |
| H-1: library internals the tests rely on | U-073 (its hand-over 3 has it) |
| H-2: first run of a never-run registration | Done, in contract v5 |
| H-3 | None added |
| BUG-030: the attempt count survives a restart | U-081 |
| `sync` before each emulator shutdown | Every later device plan. U-083 installs a build in its device part, and my search found no `sync` there |
| BUG-027 step B3 names the wrong database folder; old log texts in earlier documents | Plan section 10, items 4 and 10 |

SR-4 is done: the log extract uses the narrow filter.

**Accepted limitations (plan 8.5)**
- The repair can stop a running one-time backup once per upgraded phone.
- After an error inside WorkManager, the repair can replace a healthy registration.
- A `FAILED` periodic entry is not repaired.
- A failed repair is only logged.
- A clock set back can delay the next run.

**Line numbers that moved**

| Story | Old | Now |
|-------|-----|-----|
| U-081 | `:49-55`, `:102`, `:110` | `:56-62`, `:110`, `:118` |
| U-083 | `:403-407` | `:493-497` |
| U-086, opening and F-2, F-3 | `:116`, `:148`, `:153` | `:125`, `:157`, `:162` |
| U-086 | `:193-197`, `:232-236` | `:310-314`, `:225-229` |
| U-086 | `:316`, `:357` | `:406`, `:447` |
| U-086 | `:281` (one-time boot entry) | gone; F-2's "until story U-076" ends |

`BackupScheduler.java:32-33` and `:36` did not move.

## What I Did Not Verify

- Any device step, and a real restart: AC-21 is your record.
- A running regular backup during a restart, and WorkManager's thread order in production.
- The Start gate, the release build, the red run, and injections M-1, M-3 and M-5 to M-9: read from evidence.
- R-3 (a) and (b), and QA-1 against all 913 tests.
- WorkManager 2.12.0.

## Phase Completion Report
---
story_id: "U-076"
phase: "validation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-076/qa-results.md"
story_status: "in-progress"
current_build_phase: "validation"
ac_passed: 21
ac_total: 21
tests_run: 913
tests_passed: 911
errors: []
notes: "All criteria met; AC-5's running-backup part is read in the library, not tested. The debug APK is not byte-reproducible, so its hash does not tie the device check to the commit; the recorded blobs do."
---
