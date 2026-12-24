---
artifact_type: qa-results
story_id: "U-083"
verdict: "PASS"
agent: "QA Analyst"
timestamp: "2026-12-24T00:28:00Z"
ac_total: 21
ac_passed: 21
ac_failed: 0
tests_run: 977
tests_passed: 975
---

# QA Validation: U-083

## Verdict: PASS

All 21 criteria are met, eight of them with a stated reading: AC-1 to AC-17, IC-1 to IC-3, and ruling 169 point 1, which the story's note of 2026-12-23 made a criterion. My own gate from a clean tree is green: 977 tests, 0 failures, 0 errors, 2 skipped.

Four Low findings. None is a defect of the shipped code:

| Id | Finding | Owner |
|----|---------|-------|
| Q-1 (tests) | A start rule that also ends a run when **its own schedule is "Never"** passes all 137 tests I ran it against. See "My own fault" | U-086 |
| Q-2 (owner's text, listed by nobody) | Story U-084 (line 266) tells the owner to switch auto backup off, press Backup, then restore. After this story a running regular backup goes on through all of that, unseen | U-084, before its text reaches the owner |
| Q-3 (record) | `AC17-emulator.txt` contains two statements its readings do not fully support. The outcome does not depend on them | Orchestrator |
| Q-4 (tests) | `cancelBeforeTheStart_theWorkerNeverRuns` does not assert that its start was queued. Only injection M-A31 shows it. Same as code review O-7 | U-073 |

**State tested.** The uncommitted working tree on `162bdb116edbf59fe2c709ed6f504a5d0853085f`. All ten blobs were as stated before my first run and after my last. Nothing else under `app/` differed from HEAD, and nothing was staged.

**Commit-range commands.** Where a criterion names `<start>` and `<end>`, I ran the working-tree form. The orchestrator repeats plan section 9, "After the commit", on the commit.

Short names:
- `APP` = `App.java`, `PORT` = `scheduler/BackupScheduler.java`, `WMS` = `scheduler/WorkManagerScheduler.kt`, `BW` = `service/BackupWorker.kt`, all under `app/src/main/java/com/zegoggles/smssync/`.
- `SW` = `service/AutoBackupOffSwitchTest.kt`, `RUN` = `service/AutoBackupOffRunTest.kt`, `REGT` = `service/RegularRegistrationTest.kt`, `ORD` = `service/AutoBackupOffOrderTest.kt`, `SET` = `AppSettingsEventTest.java`, all under `app/src/test/java/com/zegoggles/smssync/`.
- `EV` = `sdlc/artifacts/build/sprints/sprint-025/U-083/evidence`. Test ids (S1, R1, ...) are those of plan section 5.1.

## Acceptance Criteria Results

"Passed" means passed in my own gate.

| AC | Status | Evidence |
|----|--------|----------|
| AC-1 waiting incoming cancelled | PASS (met) | `WMS:523-525` reads `INCOMING`; `WMS:538-539` cancels each `ENQUEUED` or `BLOCKED` entry by id. S1 (delay), S2 (after a retry) and S13 (encryption degraded) in `SW` passed |
| AC-2 waiting regular and trigger cancelled | PASS (met) | Trigger by name at `WMS:522`; `REGULAR` at `WMS:523`, `:539`. S3 (with the empty call first) and S4 (old one-time entry) passed. My M-A2 makes both fail |
| AC-3 a running backup finishes | PASS (met) | The filter at `WMS:538` has no `RUNNING`. S5, S6 and S7 hold a real worker and assert `RUNNING, worker stopped: false`, then its own end (`ENQUEUED after 0`, `SUCCEEDED`). Passed. S5 was red at the start: `CANCELLED, worker stopped: true` (`EV/I1-red.txt`) |
| AC-4 per entry, by id | PASS (met) | The operation's only `cancelUniqueWork` names the trigger (`WMS:522`); the others are `cancelWorkById` (`WMS:539`). S8 passed. S8 shows only the end state; S7 and S12 prove the "by id" half |
| AC-5 nothing blocks the caller | PASS (met) | `WMS:520-527` posts one cancel and two queries and adds two listeners. Both `get()` calls (`WMS:531` through `failureOf`, `:537`) run in the listener, on the future whose completion started it. S12 passed |
| AC-6 other work untouched | PASS (met) | The list at `WMS:523` holds two names only. S9 (the named broadcast test) and S10 (`MANUAL`, `SKIP`, `RESTORE`) check id and state; passed |
| AC-7 used for the switch-off only | PASS (met) | `APP:371-386`. (a) A1: exactly one call, `cancelWaitingAutomatic`. (b) A2: `cancelAll`, `scheduleRegular`, `scheduleContentTrigger`, in order; A3 and A4 the other conditions. All in `SET`, on the real `App`. Passed |
| AC-8 no automatic start while off | PASS (met) | `BW:133-136`. R1, R2, R13 and R14 check the result, one INFO line, no provider query, no transport and unchanged progress, then a manual backup that uploads the SMS once. Passed. My M-A8 makes them fail |
| AC-9 holds after a run left alone | PASS (met) | One reading of the setting, `BW:133`. R3 and R4: retry, then attempt 1 ends at once. R5 and R6: a run in progress finishes. Passed |
| AC-10 only two types | PASS (met) | The two types are named at `BW:133`. R7 to R12 and R15 to R20 passed. See Q-1 for what "auto backup on" does not cover |
| AC-11 existing tests | PASS (met) | The diff of existing tests is one line, `BackupWorkerForegroundTest.kt:213`; no assertion changed. `EV/I2-noset.txt`: exactly the two named tests fail without it |
| AC-12 failing first | PASS (met, reading) | Judged from the evidence, not repeated. `EV/I1-red.txt`: 14 of 46 fail, each for the reason of plan 5.1, none on a fixture. Reading: O1 to O3 were written later and do not compile at the start, so M-A31 stands in for their red run |
| AC-13 each test detects something | PASS (met, reading) | 31 injections, 31 `APPLYING`, 31 `restored ... clean=yes`, 31 detected (`EV/mutation-log.md`). By script over `EV/mutations/`: 48 of 49 new tests failed at least once. The exception is S8, `switchOff_thenOnAgain_oneRegistrationEach`. It is "the guard test of AC-4", which the criterion exempts by those words |
| AC-14 smallest change | PASS (met, working-tree form) | Exactly the four files. The code hunks are `APP:371-386`, `PORT:187`, `WMS:520-542` and `BW:133-136`; the rest is comments. No body of `cancelAll()`, `cancelRegular()`, `cancel()`, a `schedule...` method or U-076's registration path changed. The list that must be empty is empty |
| AC-15 test counts | PASS (met, working-tree form) | 928 at `162bdb11` (`git grep -h "@Test" HEAD`). 977 in the tree (`git grep --untracked -h "@Test"`, same patterns). Difference 49 = 13 + 20 + 4 + 9 + 3, all this story's, listed by name in the log and found by my script (`SW`, `RUN`, `SET`, `REGT`, `ORD`; first at `SW:109`) |
| AC-16 gate | PASS (met, reading) | My gate: `exit=0`, 977/0/0/2. `EV/I0-gate.txt`: `exit=0`, 928 tests, 2 skipped at the start. `app/build.gradle` is unchanged, so no floor moved. The new files have no `@Ignore`; the two skipped tests are in `AppTest.java:13` and `AuthPreferencesTest.java:1079`. Reading: the start gate is the developer's |
| AC-17 device | PASS (met, reading) | `EV/AC17-emulator.txt`, `EV/AC17-log.txt:4-5`. Judged below; I used no device |
| IC-1 reachable | PASS (met) | `MainSettings.java:71`, `SMSBackupPreferenceFragment.java:35-57`, `FlowCollectHelper.kt:29-34`, `APP:280-291`, `APP:384`, `PORT:187`, `WMS:520`. `git grep` shows the call, the declaration, the implementation and one `{@link}` in a comment (`PORT:168`) |
| IC-2 port free of Android types | PASS (met) | `void cancelWaitingAutomatic()` at `PORT:187`; no signature changed; `:app:assembleDebug` passed |
| IC-3 the contract says it | PASS (met, reading) | The five listed texts are already in the approved version 5: Rule 4b with known limit (1) (`CNTR-MODERNIZATION-004-backup-scheduler.md:341`), the operation (`:120-122`), `cancelAll()` (`:116-117`), ten to eleven (`:316`). **Still open:** the note K-4 (`:312`) says the code lacks this. It becomes false with the commit and goes with the close-out edits, which I checked below |
| Ruling 169, point 1: a restart does not stop a running regular backup | PASS (met, reading) | `REGT:91-110` (G1) passed: same id, `RUNNING`, not stopped, generation + 1. Reading: it shows the registration call; no process ends in the test |

## Integration Path Verification

| Component | Entry point | Call path | Verified |
|-----------|-------------|-----------|----------|
| `cancelWaitingAutomatic()` | The "Auto backup" switch; also an app update | Listener posts the event after the value is stored, `FlowCollectHelper`, handler `APP:280-291`, `rescheduleJobs()`, `APP:384`, `WMS:520` | yes; also seen on the device (`EV/AC17-log.txt:2-5`) |
| Start rule | WorkManager starts an `INCOMING` or `REGULAR` entry | `doWork`, type from the tag (`BW:517-523`), `BW:133` | yes, by tests; a skipped start was not seen on a device |

The step from the switch to the event has no unit test (code review W-2). AC-17 covers it once.

## Behavioral Contract Verification

| Contract | Clause | Implementation | Match |
|----------|--------|----------------|-------|
| CNTR-MODERNIZATION-004 v5, Rule 4b | Waiting `INCOMING` and `REGULAR` cancelled, trigger cancelled | `WMS:522-525`, `:538-539` | yes |
| | A running one is not stopped | `WMS:538` | yes |
| | A start while off ends with success, nothing read or connected | `BW:133-136`. Before it stand only the type and the foreground request, which automatic types skip (`BW:125-127`) | yes |
| | Broadcast, manual, skip, restore not affected | `WMS:523`, `BW:133` | yes |
| | Used whenever the event is handled while off | `APP:381-385` | yes |
| Rule 1 | No scheduler type in the port | `PORT:187` | yes |
| Rule 4 | A restart does not cancel or reset a running regular backup | `WMS` boot path unchanged; G1 | yes |
| Rule 4a ("Never") | Registers no regular backup | One narrow window stays open, older than this story, accepted by ruling 171 | **known gap**, BUG-043 Item 3 |
| Rule 7 | Never stops a run read as running | `WMS:538-539`; O2 | yes |
| INV-3 | The cap refuses no start | `BW:133` does not read the attempt; R15 to R20 | yes |

**Unreadable state:** one warning per name with the exception's class, nothing cancelled by state, nothing thrown; the trigger is still cancelled (`WMS:531-536`; S11).

## Requirement Scope Coverage

The story's front matter names no requirement. I checked the related ones.

| Document | Scope that applies | Covered |
|----------|--------------------|---------|
| REQ-MODERNIZATION-005 | AC-1 (port), AC-3 (invariants), AC-4 (public broadcast), with the CR-018 note | yes: port extended (`PORT:187`), invariants untouched, broadcast not refused (R7, R19) |
| REQ-MODERNIZATION-015 | AC-13 (counting), AC-14 (floors) | yes: see AC-15, AC-16 |
| REQ-MODERNIZATION-020 | No message treated as backed up that is not | yes: the rule returns before any write (`BW:133-136`) |
| DES-MODERNIZATION-005 | Validation row "Auto backup switched off" (`:386`) | yes: each part has a test of AC-1 to AC-10 |

## My Runs

Five Gradle runs, one at a time. No repository refusal, no lock-file failure, no repeat.

| # | Run | Time | Result |
|---|-----|------|--------|
| 1 | Gate: `clean :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport` | 178 s | `exit=0`; 101 files, 977 tests, 0 failures, 0 errors, 2 skipped |
| 2 | M-A8, three classes | 39 s | `exit=1`, 6 of 37 fail |
| 3 | M-A2, three classes | 45 s | `exit=1`, 3 of 37 fail |
| 4 | M-A31, the order test | 31 s | `exit=1`, 3 of 3 fail |
| 5 | My own fault, 14 classes | 67 s | `exit=0`, 0 of 137 fail |

**Gate against `EV/I6-*`:** the totals are equal, and so is every line of the package list. New classes 13, 20, 4, 9 and 3, all passed, as in plan 5.1. `WorkManagerScheduler` 25 missed, `BackupWorker` 16 missed. No missed line lies in the operation (`WMS:520-542`) or the rule (`BW:133-136`). `activity` read 198.

**Package `preferences`: 449, and the explanation holds.**
- `Preferences.java:201` (`getIncomingTimeoutSecs()`) is covered in my report, 5 of 5 instructions. In the other tests I found the getter only as a mock.
- The five lines that come and go are **not in `Preferences.java`**. They are `CredentialMigrationGate.java:157`, `:164`, `:165`, `:172` and `:173` (BUG-039, item 3). All five were covered in my run, so mine was the high state: 448 + 1.
- **The pair to expect is now 449 or 444.** I saw 449 only; 444 is derived. BUG-039 item 3 should say so.

## Failure-Injection Spot Check

I applied each fault with my own script, and restored from my own copies, taken before the first edit.

| Injection | Blob while applied | Failing set | Against table 4.8 and `EV/mutations/` | Blob after the restore |
|-----------|--------------------|-------------|----------------------------------------|------------------------|
| M-A8, start rule removed (`BW`) | `40debb01...`, as the table | R1 to R4, R13, R14: "Success" with one item backed up | the same six, same reasons | `ced4ea5341d4608f2ab945f770ec76e10c553c28` |
| M-A2, `REGULAR` left out (`WMS`) | `3f1bfe44...`, as the table | S3, S4, S11 | the same three, same reasons | `352de240704597caf7ea55f7667bda053d0708e8` |
| M-A31, states swapped (`WMS`) | `203d1706...`, as the table | O1, O2, O3, each at its claim | the same three, same reasons | `352de240704597caf7ea55f7667bda053d0708e8` |
| Q-1, my own (`BW`) | `16263c1d...` | **none** | not in the table | `ced4ea5341d4608f2ab945f770ec76e10c553c28` |

The unfiltered hash of each file (its bytes on disk, line ends included) was also equal after each restore.

### My own fault (Q-1, Low)

The rule was changed to end a run also when its own schedule is "Never":

```kotlin
val scheduleSecs = if (backupType == BackupType.INCOMING) preferences.incomingTimeoutSecs else preferences.regularTimeoutSecs
if ((backupType == BackupType.INCOMING || backupType == BackupType.REGULAR) && (!preferences.isAutoBackupEnabled || scheduleSecs <= 0)) {
```

- **Why this one:** it is a likely "tidy" extension, and it breaks AC-10 (auto backup on: both types upload) and the last sentence of AC-7 (b) (a waiting incoming backup survives a change of any other setting).
- **What the owner would notice:** an SMS arrives, the incoming schedule is set to "Never" within the delay, and the waiting backup silently does nothing. The SMS waits for the next backup.
- **Why it survives:** the worker tests run with both schedules at their defaults. A2 to A4 set "Never" or 0, but only watch `App`'s calls.
- **What would catch it:** R11 and R12 once more with `auto_backup_incoming_schedule` and `auto_backup_schedule` at `-1`. U-086 changes this rule next (a second reading after the wait), so the two tests belong there.

## The Failing-First Evidence

- `EV/I1-red.txt`: 14 distinct failures, all new tests, exactly the red set of plan 5.1. Each message names the old behaviour: still `ENQUEUED` or `BLOCKED`, `CANCELLED, worker stopped: true`, one item backed up, `cancelAll`, no warning, `cancelUniqueWork REGULAR`.
- `EV/I2-noset.txt`: 2 of 58 fail, `automaticTypes_doNotRequestForeground` and `automaticTypes_foregroundRefused_runAsToday`, both because the run ended early.

## The Order Probe (code review B-1)

| Test | Is the place checked before the claim? |
|------|----------------------------------------|
| O1, start between reading and cancel | **Yes.** `RUNNING` and "left 0 running" are asserted before the cancel runs |
| O2, start before the reading | **Partly.** `ENQUEUED` at the switch is asserted before; "left 1 running" stands after the claim. The test passes only if both hold |
| O3, start behind the cancel | **Partly.** `ENQUEUED` is asserted before. Nothing asserts that the start was queued, so a start that never came would pass (Q-4) |

- **The evidence supports the entry.** `EV/I6-probe.txt`: 3 of 3 pass. `EV/mutations/M-A31.txt` and my own run: all three fail. Under M-A31, O3 ends as `RUNNING`, which proves that its start was queued today.
- **The statement about a phone is accurate.** Shown: the order on WorkManager 2.9.1's own queue, database and cancel. Not shown, and said so: the main looper, Android's job scheduler, several threads. The probe uses `INCOMING` only; `REGULAR` takes the same lines.
- **The three inexactnesses do not change the result.** O2's order follows from its failure under M-A31, since the swapped filter cancels only what it read as running. O3's gap is Q-4. The label "guard" for tests that cannot compile at the start is explained in the plan and the log. O3's gap matters for U-073: after the library raise, M-A31 has to be run again.

## The Device Record (AC-17)

| Required by plan 9a | In the record |
|---------------------|---------------|
| Trusted database readings | yes: both copies complete and equal, stated once for all readings |
| Step 1: auto backup on | yes: trigger 1, periodic regular 1 |
| Step 2: `NOTED`, one hour set | yes: "1 min"; `registered=1`, `mark=1 crash=0` |
| Steps 3 and 4: the backup waits, id noted | yes: `54de0292`, `ENQUEUED`, delay 3600000 ms; the regular backup was waiting |
| Step 5: tap and event | yes: `tapped: Auto backup`, `event=1` |
| Step 5: three counts 0 | yes |
| **Step 5: positive control** | **yes: `54de0292` read as `CANCELLED`, `noted-cancelled=1`** |
| Step 5: log | yes: `mark=1 crash=0`, both "cancelled 1 waiting, left 0 running" lines, `started=0`, `unreadable=0` |
| Step 6: both settings back | yes: periodic regular 1, trigger 1, `checked=1 min` read back from the screen |

**Outcome: the pass rule is met.** The build tested has the four production blobs of the final tree; I6 added only a test. The check ran at 23:55Z to 23:58Z, just before the code review's first verdict instead of after it. That changes nothing, because no production file changed afterwards.

**Log extract:** every line matches the plan's allowed pattern. No exception text, address or phone number. The one long number is part of a work id.

**Q-3, two statements the readings do not fully support:**
1. "23 to 29 ms after the settings event": the extract gives 28 and 29 ms (`.239` to `.267` and `.268`).
2. That the regular backup of 17:57:33 "took this check's test SMS" and uploaded it: this is inferred from a run of 4.6 s followed by "nothing to backup". No line shows an upload. Write "probably".

**Not shown by the device:** a running backup that finishes, a skipped start, the race. The record says the first and the third; the second is in plan 9a.

## Four User Cases, Traced

| Case | What runs, what is cancelled | Lost or uploaded twice? | Before the change |
|------|------------------------------|--------------------------|-------------------|
| **(a)** SMS arrives, switched off within the delay | The waiting `INCOMING`, the regular entry and the trigger are cancelled. Nothing runs | Not lost: the watermark has not moved, so the next backup takes it. Not twice | The incoming backup ran anyway, up to an hour later |
| **(b)** Regular backup running, switched off | It finishes, without notification or a way to stop it in the app. Its entry stays; each later start ends at once with one log line | Neither. If Android stops the run, its next start ends at once and the rest waits for the next backup | It was stopped in the middle; an upload just confirmed by the server but not yet recorded could be repeated |
| **(c)** As (b), then on again while it runs | "On" calls `cancelAll()` (`APP:373`), which stops it. A new regular backup starts without delay and goes on above the watermark | Not lost. The one message in progress at the stop can be uploaded twice | The same, but stopped already at "off" |
| **(d)** As (b), then Backup | Two backups at once under different names. Both can choose the same messages | **Can be uploaded twice.** Losing one is possible only for an SMS that becomes visible late (U-084's cases) | The regular backup had been stopped, so this overlap was rare |
| **(d)** As (b), then Restore | The backup and the restore run at once. The restore can raise the SMS watermark (`RestoreWorker.kt:466-467`) | Rarely, an SMS not yet backed up is passed over; it stays on the phone | As above: rare |

In (d) the overlap itself is not new: it exists whenever auto backup is on, and for a running incoming backup it existed after the switch-off too. New is that switching off no longer prevents it for a regular backup.

**Does the story tell the owner?**

| Case | Told? |
|------|-------|
| (b) | **Yes.** The decision, "Accepted limitation", and the notes ("goes on unseen and cannot be cancelled from the screen") |
| (c) | **Yes**, but only in an implementation note ("switching auto backup off and on again ... still stops that backup") |
| (d) | **No.** Neither the story nor the plan says it; only the code review does (W-1) |

**Q-2.** Story U-084, line 266, advises: "switch auto backup off, press Backup and wait until it is done, restore, then switch auto backup on again". With this story, a regular backup running at that moment goes on beside both. The advice should add: do this when no automatic backup is running, for example well after the last scheduled time, because the app does not show one. U-086 will make the Backup wait for the regular one, which closes the backup half; its restore half stays open by U-086's decision B-4.

## Close-Out Edits (IC-3), Checked on a Copy in Memory

| Edit | Old text now | After its predecessors | After the edit |
|------|--------------|------------------------|----------------|
| X-5a (restated), X-7, X-8 | 1 each | 1 each | old 0; new text of X-7 and X-8 once |
| X-5b | 0, as intended | 1 after X-5a | old 0, new 1 |
| X-10, X-11, X-12, X-13 | 1 each | 1 each | old 0, new 1 |

After all eight, "Code not yet at" occurs nowhere and no K item is left. X-10 to X-13 first need the dated addition to CR-018. Run AC-14's commit command before these edits: they change a design file.

## Open Items and Hand-Overs

| # | Item | Goes to |
|---|------|---------|
| 1 | Commit; then plan section 9 "After the commit" (AC-14, AC-15); then X-5a, X-7, X-8, X-5b, the addition to CR-018, X-10 to X-13 | Orchestrator |
| 2 | BUG-033 **stays open** (disconnecting the account). This story changes its effect: each later start now ends at once, and its "not verified" sentence can say so. The entries stay registered. Add S-4: a backup running at the disconnect goes on and can write the watermark again after it was cleared | BUG-033, AC-2 |
| 3 | "Never" and the failed in-place update (S-3). Closed for "off", open for "Never" | BUG-043 Item 3, AC-16 |
| 4 | W-1, backup half | U-086 |
| 5 | W-1, restore half: no home | Product owner's list |
| 6 | **Q-2: the owner's advice in U-084** | U-084 |
| 7 | W-2: test from the switch to the event | U-086 |
| 8 | **Q-1: two tests with the schedules at "Never"** | U-086 |
| 9 | W-3 and Q-4: the full list of plan section 9; `RegularRegistrationTest` and `AutoBackupOffOrderTest` in AC-23; M-A31 again after the raise. U-073 `:390` still names L2 to L5 only | U-073 |
| 10 | S-1: a running automatic backup cannot be seen or stopped | BUG-032 item 4; tell the owner |
| 11 | S-2: a waiting retry of another app's backup survives switching "3rd party integration" off | BUG-032 item 1 |
| 12 | S-5: the wrong reason in the log | Done by step I6 |
| 13 | `preferences` now reads 449 or 444 | BUG-039 item 3 |
| 14 | Comment `WMS:515-516` ("ends it at once anyway") leaves out off-and-on within milliseconds. U-086 also has to revise it | U-086, or the next edit of the file |
| 15 | Port javadoc: cancels take effect after the call returns; nothing is cancelled when the state is unreadable; `scheduleRegular()` lacks the fallback's condition | Next change of the port or contract |
| 16 | Front matter: `integration_contracts` is empty; add CNTR-MODERNIZATION-004 (ruling 137) | Orchestrator |
| 17 | Q-3: two sentences in the device record | Orchestrator |
| 18 | For the owner: (b), (c) and (d) in plain words, and that Android can end a long automatic backup, whose rest then waits | Product owner's list |

## Regression Results

- The full suite passed. U-076's `WorkManagerSchedulerRegularBootTest` (32 tests) is unedited, `boot_autoBackupOff_cancelsAll` included.
- With auto backup on, the calls and their order are unchanged (`APP:372-380`; A2 to A4).
- `cancelAll()` has two callers left: `APP:373` and the boot path with auto backup off (`WMS:271`), as the contract says.

## What I Did Not Verify

- No device, emulator or `adb`. AC-17 is judged from the record; the raw logs and database copies were not available to me.
- The red run, the run without the set-up line, and 28 of the 31 injections: judged from the evidence only.
- WorkManager's own code. That a cancel stops a running worker, and that `RUNNING` is stored before `doWork`, rest on the plan's and the code review's reading and on the tests that agree with them.
- The committed state, which does not exist yet.
- The 444 reading of `preferences`, and which single test covers line 201.
- The evidence tool, beyond checking its results with my own scripts.
- My last run left the compiled classes of fault Q-1 in the ignored folder `app/build`. The sources are restored and proven, and Gradle recompiles on the next build. **Do not install an APK or read classes from `app/build` without building first.**

## Phase Completion Report
---
story_id: "U-083"
phase: "validation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-083/qa-results.md"
story_status: "in-progress"
current_build_phase: "validation"
ac_passed: 21
ac_total: 21
tests_run: 977
tests_passed: 975
errors: []
notes: "All criteria met, eight with a stated reading; IC-3's close-out edits are checked and wait for the commit. Four Low findings: a surviving over-wide start rule (U-086), U-084's advice to the owner, two sentences of the device record, one unasserted placement."
---
