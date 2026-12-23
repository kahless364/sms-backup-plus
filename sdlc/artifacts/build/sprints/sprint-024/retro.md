---
artifact_type: retro
pipeline: sprint-execution
artifact_id: sprint-024
started: 2026-11-21
completed: 2026-12-22
---

# Retro: sprint-024 — Android 7.0 floor, incoming and late-visible SMS, automatic backup off screen (U-068, U-069, U-070, U-075, U-080)

Short references used below: "story" is the story file of that ID in `sdlc/artifacts/build/sprints/sprint-024/`; `U-0xx/...`
is a file in that story's workspace folder there; "Record N" is a record of the decision appendix in
`sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md`.

## Business Summary

**Objective.** Raise the minimum Android version to 7.0 (U-068); make the backup started by an incoming SMS follow the same
scheduling rules as every other incoming backup (U-069, BUG-023); back up, once, an SMS that becomes visible after newer
messages were backed up (U-070, BUG-021); make automatic backups succeed when the app is off screen (U-075, BUG-029); make
one slow test cheap (U-080). The sprint started with three stories. U-075 was added on 2026-11-21 and U-080 on 2026-12-22.
The five ran strictly one after another (`sprint-plan.md`, Goals, Dependency Graph and Notes). The order follows the product
owner's goal "get the app completed" and Records 15, 16 and 21 (`sprint-plan.md`, Goals). Work stopped on 2026-11-21 at the
product owner's request and resumed on 2026-12-22 (Records 24 and 25).

**Outcome.** All five stories are `done` and `sprint-plan.md` is `completed`.

What the owner's app does now that it did not before:

- **Android 7.0 is the minimum.** Android 5.0 to 6.0 can no longer install it (U-068 story).
- **The incoming-SMS backup honours the settings.** The content trigger started a backup before this sprint too, but without
  the network ("Wi-Fi only"), encryption-degraded and auto-backup rules. It now goes through the same scheduler function as
  other incoming backups (BUG-023; U-069 story). The fifteen-minute limit on the trigger and the system's job quota still
  delay backups (BUG-025; U-069 and U-075 stories).
- **An SMS shown late is backed up**, once, if Android shows it within 6 hours below the newest backed-up date. SMS only,
  with the accepted exceptions and the loss case under "Defects" (U-070 story; Record 28). This is shown by unit tests, not on
  a device or on Android 17. BUG-021 stays in `review`.
- **Automatic backups run with the app off screen on Android 12 and later.** They show no progress notification, by the
  product owner's decision (Record 26). Backups and restores started from the screen still do (U-075 story). The defect,
  BUG-029, was found by a device observation during this sprint (Record 21).
- **Development only:** the slow test now takes seconds (U-080 story).

### Per story

| Story | Code commits | `@Test` count | Gates | On a device | Not verified on a device |
|-------|--------------|---------------|-------|-------------|--------------------------|
| U-068 | `533e9f51`, `2aad7d70`, `853483e2`, `c8e98a7f`, `9aa84266`, `7c5e6073`, `0d490997` | 753 to 756 | Code, security, QA PASS | Android 16: install, start, and a backup of two test messages. Android 7.0 emulator: install and start | A backup on Android 7.0 (no account there); a signed release package |
| U-069 | `d7a69974` | 756 to 771 | Code, security, QA PASS | Android 16: the trigger fired, the backup was enqueued and one message was backed up, app kept on screen | A second SMS inside the trigger period; an off-screen start; a release build |
| U-070 | `20035bfb`, `9d33d826` (tests only) | 771 to 821 to 827 | Code, security, QA PASS; delta review of the follow-up tests PASS | None; the optional check IC-4 was not run | All of it |
| U-075 | `e38da720` | 827 to 845 | Code, security, QA PASS | Android 16: incoming backup off screen and manual backup on screen passed; boot backup not reached | See "Not verified" |
| U-080 | `818ebb06` (tests only) | 845 to 845 | Code, security, QA PASS | No device criterion | Not applicable |

Sources: each story's Review Findings (and, for U-080, Implementation Notes); `U-068/evidence/IC3-emulator.txt` and
`IC4-emulator-api24.txt`, `U-069/evidence/IC3-emulator.txt` and `U-075/evidence/AC12-emulator.txt` as cited by the stories.

Story detail:

- **U-068.** Seven dead code sites and two manifest permissions removed, three tests added, five retargeted and renamed, the
  lint baseline cut from 37 to 26 entries. QA met every criterion, four with deviations declared or ruled before the build.
  Security review left four Low findings deferred (U-068 story, Review Findings).
- **U-069.** 15 tests added. QA passed 14 of 14 acceptance and 4 of 4 integration criteria. QA did not re-apply a failure
  injection because its brief forbade it; the developer's runs were judged from the evidence (U-069 story, Review Findings).
- **U-070.** 50 tests, then six more. QA passed 27 of 27 acceptance criteria and IC-1 to IC-3, and recomputed 37
  failure-injection runs: each of the 50 tests fails under at least one. No critical or high finding (U-070 story, Review
  Findings; Record 28).
- **U-075.** 18 tests added, of which 7 failed on the unchanged workers. QA passed 12 of 12 acceptance criteria and IC-1 to
  IC-3, with device step (ii) not reached and not reported as passed. 11 counted failure injections detected (U-075 story).
- **U-080.** Two test files changed. QA passed 9 of 9 criteria. Both failure injections are still detected. The test no
  longer covers the write of the record to disk; other U-070 tests still write the real file (U-080 story).

## The Numbers

**Tests.** 753 at the start (`4300ffa9`), 845 at the end (`818ebb06`): 92 more. Counted for this retro at both commits with
the project's count rule (`.claude/CLAUDE.md`, "Authoritative test count"); the figures match the stories. The last recorded
gate run has 0 failures, 0 errors and 2 skipped, the same skipped number as at the start (U-080 story).

**Line coverage, as recorded.** The stories record no one figure for the whole app and no single start-of-sprint table.

| After | Figures | Source |
|-------|---------|--------|
| U-068 | `receiver` 39/58, `compat` 18/71, `scheduler` 137/185 | U-068 story |
| U-069 | `worker` 10/10; its floor raised from 0.00 to 0.90 | U-069 story |
| U-070 | `service` 87.2 %, `preferences` 81.8 % | U-070 story |
| U-075 | `service` 87.1 % (1079/1239; 86.5 % at its start), floor 70 % | `U-075/qa-results.md`, AC-9 |
| U-080 | `service` 87.2 % (1080/1239), `mail` 72.5 %, `auth` 78.7 %, `preferences` 81.8 %; every floor met | `U-080/qa-results.md` |

**Run time, before and after U-080.**

| Measure | Before | After | Source |
|---------|--------|-------|--------|
| The 200-backup test case, full gate | 98.06 s | 5.158 s (developer), 4.581 s (QA) | U-080 story; `U-080/qa-results.md`, AC-7 |
| Full gate, developer | 2 min 39 s | 1 min 41 s | `U-080/implementation-log.md` |
| Full gate, QA | — | 1 min 24 s | `U-080/qa-results.md` |

The two developer gate times are not like for like: `assembleRelease` ran in the first and was up to date in the second
(`U-080/implementation-log.md`).

The sources disagree about the earlier time. U-070 recorded 281 s and 328 s for the same test and code; the sprint 025 plan
(Revision 2) and the U-075 story give about ten minutes for a full gate; U-075's start-of-story gate took 4 min 6 s. QA could
not establish why the test measured 98 s at U-080's start (`U-080/qa-results.md`, "The Before Time"). The saving seen that day
was about 93 s of test time, not the "about five minutes" in the story's introduction.

## Defects Found and Where They Went

| Defect | Found by | Where it went |
|--------|----------|---------------|
| BUG-029 (high): automatic backups that start off screen fail on Android 12 and later | Device observation, 2026-11-21 (Record 21) | Fixed by U-075 in this sprint; `done` |
| BUG-030 (medium): the retry cap counts starts the system merely stopped, and refuses the fifth without doing work | Depth-check and contract-verification gates of U-074 (Record 27, ruling 86). It exists independently of this sprint's changes; U-075 makes it easier to reach | `ready`; fix planned after U-078 and before U-073 (Record 28, ruling 93) |
| BUG-031 (medium): robustness findings of the U-070 reviews | U-070 code review, security review, QA; later additions by the orchestrator | `ready`; item 1 to U-079, the rest to a second story after U-078 |
| BUG-032 (low): findings of the U-075 reviews, seven items | U-075 code review, security review, QA | `ready`; two items wait for the product owner |

- **The regression U-070 introduced.** An SMS row with a binary value in its address or body stops every backup, of every
  kind, at every trigger: the new look-back code lacks the guard the message converter has had since 2013. It is very rare.
  QA (F-4) and the security review (L3) found it; U-070 closed with it in place. It is BUG-031 item 1, to be fixed early by
  story U-079 in sprint 025 (Record 28, ruling 92; Record 29, ruling 98). No U-079 code commit is part of this sprint.
- **The withdrawn statement (ruling 91, Record 28).** Ruling 74 had said that pruning between a run's two reads costs "at most
  one duplicate per such row, never a loss". A probe run showed a loss: with a per-run limit set, a restore that prunes the
  record and raises the watermark by several hours during a backup can leave a late SMS never uploaded. "Never a loss" is
  withdrawn. It needs a per-run limit (off by default), an overlapping restore and a large raise at once. It is BUG-031
  item 8, with no kept test.
- **An accepted exception (ruling 89).** On a phone with no watermark, a restore killed after its first insert, followed by a
  backup, uploads that row again.
- BUG-023 was closed by U-069. BUG-021 moved to `review` and closes when the target-level story has measured Android 17.
- BUG-031 also records, as item 9, an older defect found by the U-079 depth check: a binary value in the date column makes
  Skip fail. That reading relies on recalled database sort behaviour and is not verified.

## Process Observations

**Process Compliance.** Each story ran plan, three plan gates, implementation, code and security review, QA and close. All
five stories end with passing verdicts. The plan gates were not all passed first time:

| Story | First iteration | End state | Source |
|-------|-----------------|-----------|--------|
| U-068 | Plan review FAIL (six mechanical blockers) | All three PASS at iteration 2 | U-068 story |
| U-069 | Plan review FAIL (three blockers) | Plan review PASS at iteration 3; the other two passed on iteration 2 | U-069 story |
| U-070 | Plan review FAIL (two blockers, test text and mutation table) | All three PASS at iteration 2 | U-070 story |
| U-075 | Plan review FAIL (six points); contract verification FAIL (one design sentence); depth check PASS with two recommendations | All three PASS at iteration 2; a later amendment (A1) re-checked | U-075 story; Record 30 |
| U-080 | Depth check FAIL on form; other two PASS | Depth check PASS after Amendment A1 | U-080 story |

**What stopped work, why, and what followed.**

1. **Endpoint security, 2026-11-21.** During U-068's fifth increment the endpoint-security agent quarantined Git's `diff.exe`.
   The developer stopped and reported; nothing was restored and no exclusion added. Event at about 12:36 UTC, work resumed at
   13:03 UTC (`U-068/implementation-log.md`, "Interruption" and I5). Rule: the builds continue with `git diff --no-index` or
   hashes, no step calls `diff` or `cmp`, and an agent stops if a tool disappears (Record 18, as carried in the story notes).
2. **A test helper that did not compile.** U-069's first red run failed because Room was not on the unit-test classpath. The
   developer stopped; Amendment A4 made the helper reflective (U-069 story, Developer's notes). Duration not recorded.
3. **The product owner's stop, 2026-11-21.** U-070 was left built and uncommitted, with a safety ref (Record 24). On
   2026-12-22 the recorded state was checked and matched before anything was started (Record 25).
4. **Dependency checksums after the pause.** No build had run for 31 days, the cached files had expired, and verification
   stopped U-070's final gate on four files with no checksum (Record 26). The product owner approved adding them after an
   independent check. An ordinary writer pass added one entry; a forced refresh added eight, each matched against Maven Central
   (Record 27; commit `6739a619`). Rules: a writer pass meant to be complete forces a refresh (ruling 84); a verified
   re-download is not a stop (ruling 81). Time lost is not recorded.
5. **`unzip` missing.** The U-080 planner stopped because `unzip` and `zipinfo` were gone after a Git for Windows update. The
   orchestrator found no matching security event. Plans use Python's zip module instead; the U-071 plan needed an amendment
   (Record 30, rulings 100 and 101).
6. **Two stops in U-075's build, neither a change to the fix.** (a) An idle Gradle daemon was listed, and the plan's row said
   to start nothing; ruling 96 reads the row as a build in progress. (b) Four of the 18 new tests expected the first-run log
   line, while the test library starts a worker at attempt 1; Amendment A1 changed the test builders, the gate re-checked it
   and the failing-first run was repeated (Record 30, rulings 96 and 102; `U-075/implementation-log.md`, "History of stops").
   Time lost is not recorded.

**What did not go well, and what changed.**

- **Plans failed gates on mechanical points.** Examples: wrong expected counts and a line-ending fault (U-068), a final grep
  that matched a label in the new test (U-069), a command that could not run as written (U-075). The U-071 plan, in sprint 025,
  went round four times on commands nobody had run. Changes: from U-075 the planner runs every command that can be run before
  returning and lists input, expected and observed (ruling 73, Record 23); a finding that can only cause a false stop is an
  observation (rulings 65 and 73).
- **Depth check failed on form** (no named pattern, anti-pattern or source, and no statement that none applies): the plans of
  U-076 and U-079 (ruling 104, Record 30) and of U-080 (`U-080/expert-depth-check.md`). Change: every plan carries that short
  section (ruling 104).
- **Checks could read stale output files.** The U-071 plan review found a proof that would read files left by an earlier run
  (B-9). The correction removes output files before each such command (`sprint-025/U-071/plan.md`, amendment table and
  section 2.10). No general ruling stating this was found in Records 21 to 31.
- **Facts stated without a run.** The "never a loss" statement (ruling 91) and the "about five minutes" figure were both
  overtaken by measurement.

**What worked.**

- **Failure injections found real gaps.** The first form of U-070's lock test missed one of its two mutations and was reworked
  until it caught both (Record 28, ruling 90). In U-075, removing the Android version check left all 18 tests passing; this is
  now BUG-032 item 5.
- **The device observation found BUG-029**, which no existing unit test had shown, and the same steps passed after the fix (Records 21
  and 31). It also confirmed BUG-027 on a device.
- **Reviews found BUG-031's items**, including the regression, after all of U-070's tests passed.
- **Stopping and reporting.** After the quarantine and the checksum failure, the developer changed nothing it was not allowed
  to change (Record 26; `U-068/implementation-log.md`).

## Not Verified at the End of the Sprint

- The boot backup with the app never opened: after a cold boot the system held the job for the whole fifteen-minute window
  (U-075 story, step (ii)). To be observed again in U-073's device checks, after U-076 (Record 31, ruling 108).
- A refused manual backup or restore (a recorded reading of the library only), including a system stop or process death while
  such a run goes on.
- The foreground helper on Android below 12: on the Android 7.0 emulator it did not run, because that needs an app password.
  The release APK was not installed there (ruling 105).
- Android 11 to 15, physical phones and vendor background restrictions; a system stop of a long automatic run (U-075 story).
- Android 17 behaviour for BUG-021, and anything of U-070 on a device; that the preferences write is all-or-nothing if the
  process is killed; every interleaving of overlapping runs (U-070 story).
- A backup on Android 7.0 (U-068 story), and the pre-Android 10 restore path, which has no unit test.
- The hosted CI checks: no pull request is opened (Record 26, PO-B "Not yet").

## Recommendations

- Keep the planner's command self-test and the patterns section (rulings 73 and 104), and state the "remove output files before
  a check" practice as a general rule in the planner's brief.
- After a long pause, run a forced-refresh build before the first story gate (follows ruling 84).
- Record the run conditions, or repeat the measurement, before a timing figure is put into a story or a plan.

## Carried into Sprint 025

**Stories and order** (`sprint-025/sprint-plan.md`, Revision 3 and Execution Waves): U-074, U-079, U-071, U-072, U-076, U-077,
U-078, U-073. Still to be written before U-073: the story that cancels waiting automatic backups when auto backup is switched
off, the BUG-030 story and the second BUG-031 story. The change record that takes the scheduler contract to v5 is to be closed
before U-073 is planned. The plan's story table shows several of these as `in-progress`; Record 31 says their builds were
still waiting.

**Open decisions for the product owner** (none blocks, Record 31):

| Item | Question | Recommendation on file |
|------|----------|------------------------|
| BUG-032 Q-1 | Should a backup started by another app also wait for Wi-Fi when "Require Wifi" is on? | Yes (BUG-032, Q-1) |
| BUG-032 Q-2 | Should a failed automatic backup raise a notification? | Yes, only for failures that need the user (BUG-032, Q-2) |
| PO-E | Should an incoming SMS start a backup before login or before the first backup? | Keep as it is |
| PO-F | Raise a requirement to replace the deprecated `security-crypto` library? | Raise it after the runtime-library story |
| PO-H | Start the Android 11 emulator for an optional run of the toolchain story? | Allow it |
| PO-L | Should the app ever ask to be exempted from battery optimisation? | No |

**Close-out edits of CR-017** (`sdlc/artifacts/build/change-records/`): X-1, applied when the story fixing BUG-026 and BUG-027
(U-076) closes, deletes item K-1 from the contract's "Code not yet at v4" list; X-2, applied when the receiver is removed
(U-077), deletes item K-2. X-3 was applied on 2026-12-22 at U-075's close. Record 27 (ruling 88) adds that with X-1 the second
sentence of the line pointing at that list for table rows is deleted too.

**Other hand-overs.** U-074 leaves the catch in `service/WorkerForeground.kt` as it is (U-075 story). The library stories check
the reflective test helper first if two request-equality cases of `BackupTriggerWorkerTest` fail after a WorkManager raise
(U-069 story). The design's Android 17 measurement must not rely on the "watermark advanced" log line until BUG-031 is fixed
(Record 28, ruling 95). The contract example named by U-069 was applied through CR-017 (Record 23).
