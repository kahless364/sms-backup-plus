---
artifact_type: plan-review
story_id: "U-089"
gate_id: "plan-review"
checkpoint: "plan-gate"
verdict: "PASS"
agent: "Solution Architect (separate reviewer instance)"
timestamp: "2026-12-26T18:50:00Z"
iteration: 1
reviewed_artifact: "sdlc/artifacts/build/sprints/sprint-025/U-089/plan.md (blob e87962b89210d11b56659c1356c4c4a87b270126, 4078 lines, iteration 1 with Amendment A1, working tree; tool ef85fc3dedbd639e7f1112ac4ba5ce7e90a4d7d0)"
base_commit: "29db9ff8"
blockers: 0
shoulds: 1
coulds: 4
observations: 5
---

# Plan Review: U-089 (pass 1)

## Verdict: PASS

No Blocker. One Should, four Coulds, five Observations. The Should needs words in the plan and leaves the tool and every blob as they are.

- **The edits apply and compile.** Every blob is the stated one. Main code and tests of the three states and of all 41 injected trees compile without a message.
- **I found no criterion that the planned code misses.**
- **Every expected result is the one I derive:** 45 of 56 in the red run, 17 after the rule, 0 on the complete change, and the full set of each of the 41 injections, test by test with the message and the value found. I derived them by reading and with a model of my own. 187 entries, 0 differences.
- **The steps work as written.** I ran the plan's own shell blocks from I0 to I6, the repeats included, with a stand-in for Gradle.
- **The one Should (S-1):** the plan still calls SC-12 open and "to be ruled before the build starts". Ruling 234 has ruled it. The plan also does not say that CR-026's addition must stay out of the two design folders until step I6 is done.

**No test of the app was run, by me or by anybody.** Two of the plan's named risks (R3, R4) are closed for the notification part by a probe outside the app.

## How it was checked

**Read in full:** the plan; the story with rulings 230 to 234 and its three addenda; the gates' common ground; story U-088's plan review as the form. **Read at `29db9ff8` and in the plan's end state:** `BackupWorker.kt` (from the class's head to the end), `BackupFailureNotice.kt`, `WorkerRetry.kt`, `WorkerCancellation.kt`, `BackupTurn.kt`, `BulkFetcher.java`; the parts of `DataTypePreferences.java`, `App.java`, `Preferences.java`, `BackupItemsFetcher.java`, `BackupType.java`, `DataType.java` and the settings screens that the change or a fixture reaches. **Fixtures:** `RetryCapFixtures.kt`, `BackupTurnFixtures.kt`, `WorkerLogs.kt`, `LateVisibleSmsFixtures.kt` in full; the used parts of `RefusedBackupResultTest.kt` and `SmsBinaryColumnFixtures.kt`. **Of the contracts:** the bullet of CNTR-MODERNIZATION-004 (`:366`) in full; of CR-026 its close-out searches and most of its close-out table.

**Run, in a fresh clone of `29db9ff8` outside the repository (no Gradle, no network, no device, no test of the app):**

| What | Result |
|---|---|
| The tool taken out by I0's pattern; `state start`, `tests`, `stub`, `rule`, `notification`, `state final`, `pristine`; each of the 41 faults applied and restored | Tool blob `ef85fc3d…`; no `BAD`; 41 times `APPLIED` and `RESTORED`; the numstat pairs of section 4. A second `stub` on the end state exits 1 and writes nothing |
| **Compiled:** `javac` of JDK 25 (`-Werror -Xlint:unchecked`, target 17) and the Kotlin compiler 2.4.21, against the last build's class files, with a stand-in `R` that has the four new strings | `stub`, `rule`, `final` and **all 41 injected trees**, each with the four test files: no error, no warning |
| **A model of my own** of the worker's record, the rule, the bench and the 56 tests, written from the Kotlin text, not from the plan's model or its ledger; its results held against the tool's table | 44 runs, 187 entries, 0 differences (section 4) |
| **Truth 1.4.5** on all 184 pairs of expected and found value, the expected value taken from the test files by a script; its real messages put into result files and given to the tool's `judge` | Every pair fails as it must; Truth shortens 9; `judge` says `matches` in 44 of 44 runs |
| **Robolectric 4.18.1 on a test of my own** (no class of the app; a copy of the notification code; API 29 and 35) | Section 3 |
| **The plan's shell blocks of section 7,** cut out by a script, with a stand-in for `./gradlew` that writes made-up results and coverage | Section 7 |
| JaCoCo 0.8.16's analyser on the compiled classes and on the last build's | Section 6 |

An earlier instance of this gate left a clone and logs. Nothing in this artifact rests on them.

## 1. The edits apply and compile

Every old text is found once; the tool refuses otherwise, and it refused nowhere. `1164` tests become `1220`. Not reproduced: Gradle's own compile, Hilt's generated code, the resource compile, R8, lint.

## 2. The story's criteria, read in the planned code

| Criterion | Where the code meets it | Result |
|---|---|---|
| AC-1 (a), (b), (g), (h) | `failed`: `!gaveUp \|\| now - since < DAY_MS \|\| store.isFailureNotified` returns before the post; exactly 24 hours is not "less than" | Met |
| AC-1 (c), (e) | The note is written after the post, and removed with the time in one write by `clearFailureStretch` | Met |
| AC-1 (d), (f), (k) | `count` asks `attempt.successful`; an attempt with a refusal is not; one stored time for both types | Met |
| AC-1 (i) | `setFailingSince` is one `commit()` before `doWork` returns | Met by the reading ruling 231 (3) gives it |
| AC-1 (j) | `since > now`: the time becomes now, `now - since` is 0, the note is not touched | Met |
| AC-1 (l), AC-2 (b) "auto backup off" | `preferences.isAutoBackupEnabled` is read in `count`, when the attempt has ended | Met |
| AC-2 (a) | `didBackup` and not `successful`, whatever the reason. `attempt.begin` stands before the transport is created and before the kinds are read, so "no kind switched on" counts too | Met; the one uncounted edge (an exception before `begin`) is named in the plan and in the contract |
| AC-2 (b), the rest | A thrown cancellation leaves `doWork` before the place; a returned result is not handed on when the job is cancelled; the type is asked by name; a Skip has `didBackup` false; `RestoreWorker.kt` has no call | Met |
| AC-3 (a), (b) | `completed`, for every type; the `cancel` does not ask for a stretch | Met |
| AC-3 (c) | `App.rescheduleJobs()`, in the branch "auto backup is off", after `cancelWaitingAutomatic()`; the setting's screen emits the event (`MainSettings.java:71`) | Met |
| AC-3 (d) | `clearLastSyncData()` removes all five keys in its one commit; nothing is cancelled | Met |
| AC-4 (a), (c) | `notification` and `text`; the attempt is not handed to them | Met |
| AC-4 (b) | `!attempt.failedOtherwise && !willBeRetried` dates `attempt.goneThrough`, which is empty after any other failure | Met; its consequence for the text is the plan's SC-8, the product owner's |
| AC-5 | Private, public version with title and icon; explicit immutable intent; auto-cancel; id 3; the app's channel | Met |
| AC-6 | `mayPost` (two questions), the catch at the post, the catch in `attemptEnded`; the note stands behind all three | Met. A refused permission rests on general knowledge of the platform, as the plan says |
| AC-7 | No line of the change touches the foreground request, the progress notifications or the status row | Met by reading |
| AC-8 | One clock property, read once; a red run, then one fault at a time; every new test fails under at least one fault (counted) | Met |
| AC-9, AC-10 | Section 5; I0 and I6; the five main files are in "Affected Code" | Met by reading |
| IC-1 | `doWork` has one source of a result, `resultOf(backupType)`; every `return` of the old body is now one of `resultOf` | Met |
| IC-2, IC-3, IC-4 | One comparison with `Result.retry()`; none of the named files changes; the 24 hours are a private constant | Met |
| IC-5 | The planned code against the contract's bullet, sentence by sentence | No contradiction found |
| P-1, P-2 | The place is outside the turn; `LOCK` covers read, write and post in both callers; the note is written only while the stretch's time is stored, under the store's own lock. Followed for two attempts, for the settings event and for Reset in each order | Met; reasoned |
| P-3 to P-6 | Sections 3.5, 3.7 and 10 | Present |
| Rulings 230 to 234 | Built or named as ruled | Met, but for the plan's words on SC-12 (S-1) |

## 3. The 56 tests against the planned code

**On the complete change all 56 pass; at `stub` 45 fail; at `rule` 17 fail.** Derived. Each helper was followed to the value it produces:

- **The day.** `aDayOfFailures()` fails at 0 h (attempt 1: a retry) and gives up at 25 h (attempt 4; `30 s << 4` is above the limit of 300 s). Every expected `@T+25h` and `since=T+0h` behind it is right, C24's included. In C13 the give-up at −10 h moves the time to `T-10h`, and 26 hours later the note keeps the second post away.
- **`label`** divides by minutes and prints hours and a rest: `T+0h`, `T+23h59m`, `T-10h`, `T+168h`.
- **The kinds.** The MMS are on by default and the bench switches them off; calls are off by default. So "a refused attempt has gone through no kind" is true for the bench.
- **55 asserting lines,** counted. Each is the first failing line of at least one run: the tool's table meets 61 messages, which are the 55 lines with their parameters filled in.

**What the fixtures rest on: mostly closed.** The ends the bench checks were already seen in story U-088's green suite, in tests of the same form: a new refusal asks for a retry at attempts 0 to 3 and gives up at 4; a known one fails at attempt 0; a refused manual backup fails at once; a limit of one queries the SMS only. The bench's `runToEnd` and end texts are those fixtures' own. Read, and not seen in a run by me: that a Skip fails on a provider's `SecurityException` (`queryOrFail` does not catch it, `executeSkip` does), and the results that C23 and C24 get from a cancelled run.

**The probe of the notification part** (own test, no class of the app, each line at API 29 and at API 35):

| Asked | Answer |
|---|---|
| The form read back: title, text, big text, time, private visibility, public version (title, no text), auto-cancel, "alert once", not ongoing, channel, intent (component, immutable, no action, no extras) | As N1 to N12 expect |
| The plain notification of the state `rule` | No text, no public version, no intent, not "alert once": the values the tool holds for the run after the rule |
| A mutable intent | `isImmutable` false (M-39) |
| Notifications switched off; the channel created again with importance "none" | The check says no, both times; a post made all the same is kept (M-33, and the run after the rule) |
| `NotificationManagerCompat.from` on a `ContextWrapper` with a mocked `NotificationManager` | The check says yes (the unknown channel answers `null`); `notify` throws the given exception; `cancel` does nothing. **R3 is closed** |
| The same exception through a lazily started child inside `runBlocking` and `withTimeoutOrNull` | Leaves with its type and message, as the tool expects of N16 and N17 at `rule` and of N17 under M-21 |
| Six tests in a row, each leaving a posted notification, "not allowed", a blocked channel and a stored setting behind | Each next test starts with none of them |
| A test with `@Config(sdk = [35])` in a class at 29 | Keeps its plain name, so the judge finds N18 |
| The dates of the attempts used in the texts | All distinct, none contained in another |

## 4. The injections

**All 41 as full sets over the 56 tests,** by reading and by my model; none as "the named tests only".

| Runs | Failing tests, derived by me | Tool |
|---|---|---|
| M-1 to M-10 | 10, 1, 31, 2, 2, 6, 5, 1, 1, 2 | the same tests, messages and values |
| M-11 to M-20 | 5, 1, 2, 2, 4, 2, 1, 4, 1, 4 | the same |
| M-21 to M-30 | 1, 1, 2, 2, 3, 1, 1, 2, 5, 1 | the same |
| M-31 to M-41 | 5, 1, 1, 1, 2, 1, 1, 4, 1, 1, 1 | the same |

My model's first run differed in one place, A1 under M-26. The error was mine: A1 posts under the class's constant, not under 3 (O-1).

**No injection is left uncaught, and none breaks a test the tool does not expect.** What else a fault could disturb, looked at:

- **The bench.** Its checks of an attempt's end hold under every fault: no fault changes a result of `doWork`, but for M-21 in N17.
- **A stored key that a later statement reads.** M-7 leaves the note and C7's second stretch is not posted; M-29 leaves the time, C6 posts at 25 h, and C7 passes all the same (its post at 57 h is the expected one); under M-5 the attempts that begin C7's, N1's and N3's stretches find an older time, and the post comes at the same attempt; M-13 begins a stretch in N5, which reads only the kinds' times; M-37 dates N1's kinds early, and the attempt at 25 h dates them again.
- **The notification manager.** Under M-15 C7's second post replaces the one that stayed. Under M-26 a complete `MANUAL` backup cancels the id 1 and nothing else holds it: the test library's foreground updater posts nothing (read in its class file).
- **The turn.** The place stands behind `BackupTurn.take`; M-12, M-14, M-21 and M-34 throw or go on after the turn is given back.
- **From one test into the next.** No new static state but the lock. M-9's later write goes into settings the next test does not see.

**M-24's blob of the store is the blob of `stub`,** so "Reset does not forget" is exactly the version without this story's lines.

## 5. The existing 1164 tests

Searched and read, not run: every construction of a `BackupWorker` (12 files), every reader of log lines, every counter of commits, every read of the whole settings file, every mock of the preferences, `AppSettingsEventTest`.

**I found none that the change breaks.**

- **Log lines.** `AutoBackupOffRunTest` counts the lines "BackupWorker…" of a run that ends because auto backup is off: the place writes none for it. The tests that ask for no warning have no stretch of a day. The new line "an automatic backup failed" needs auto backup on, which is off by default.
- **Commits.** `ac10_…` filters by an SMS key and asserts no `apply()`: the worker's path adds one commit of the kinds' times and no `apply()`.
- **Settings.** `moveToAnotherPhone` copies longs and booleans; the privacy test looks for an address and a body only.
- **Forced orders.** `SmsRecordOverlapTest` reacts to reads of the SMS watermark; the new reads have other keys.
- **Notifications.** No existing test reads the notification manager.
- **The settings event.** `AppSettingsEventTest` lists calls on the scheduler; the new call is none.
- **Preferences that are mocks** are not handed to a `BackupWorker` that runs.

## 6. Coverage

| File | Last build | End (counted) | Plan |
|---|---|---|---|
| `BackupWorker.kt` | 262 | 268 | the same |
| `BackupFailureNotice.kt` | – | 78 | the same |
| `DataTypePreferences.java` | 163 | 188 | the same |

- `service` 1761 becomes 1845, `preferences` 601 becomes 626. The figures at the start are those of story U-088's end gate (read).
- **Every new line returns normally in some test** (reading): the post in C2; the lines of the two catches in N16 and N17; the warning "may not post" and its return in N13; the `apply()` in A1 and C15; "not known" in N2; the branch without a kind in N4. No new line has only executions that end in an exception. So 158 and 93 (or 98) missed lines stay.
- Every new test-side class file has "Test" in its name (listed); no new production class has.
- The floors (70 % and 65 %) are far away.

## 7. The steps, the decision table, the log and scan

Run with the stand-in, in this order:

| Step | What came out |
|---|---|
| I0 with the known timing fault, then its "Repeat" | The start checks print what I0 expects (C3's four blobs, `v9`, five times `done`, `1164`); "only the known timing fault: row D4"; no coverage written. The repeat writes the `-r2` files; `I0-gate.txt` keeps its blob |
| I1, I2, each with its "Repeat" | `expected-failures=45 matches`, `expected-failures=17 matches`, twice each |
| I3 with the timing fault, then its "Repeat" | `NOT CONCLUSIVE … (row D4)`, `judge-exit=2`; `cov`, `newm` and `pris` refuse. The repeat: `matches`, `newmissed` clean, `pristine-exit=0` |
| M-1 and its "Repeat"; M-2 to M-41; the check of session 2 (that of session 3 was read) | 41 times `matches`, each restored; the check takes the later of two files |
| I6 with the timing fault, its "Repeat", the searches | `files=121 tests=1220`; **CR-026's eighteen searches print 3, 1, 2, 2, 1, 1, 1, 1, 1, 1, 1, 4, 4, 4, 1, 1, 1 and 1, 1;** nothing under "other languages" and "not touched"; 36, 18, 2, 0; the nine files |

- **`--rerun`** stands in every call that is to execute tests. No coverage line follows a failed test task.
- **The run counts are right:** 4 and 13, 17, 11 and 1, which are 17, 17 and 12.
- **The decision table answers one run in one way.** The rows D2 to D5 are asked in their order, the judge's `BAD` lines belong to its verdict, and row D6 leaves the judge out. That cures the fault story U-088's table had. Only its opening sentence is off (C-3).

## 8. The plan's "Not verified" and risks

| Item | State |
|---|---|
| 1. No test of the app was run | Open. Derived a second time, independently, with the same result |
| 2. The fixtures | Closed for the refusals, the cap and the limit by story U-088's green tests; read for the rest (section 3) |
| 3. Robolectric; R3; R4 | Closed for the notification manager, the settings, the mock and API 35 by the probe. The whole bench at API 35 was not run |
| 4, R5. The existing tests | Open; searched and read |
| 5. The platform | Open |
| 6, R8. Lint | Open: the orchestrator's one run. By reading, `ApplySharedPref`, which the store's new commits would raise, is set to `ignore` in `app/lint.xml` |
| 7, 8. Two threads, process ends, an exception behind the end of a pass | Open; I followed the same orders and found no other outcome |
| 9. WorkManager's side | Partly read: C-2 |
| R6. Truth's shortened values | Closed by the run of Truth and the judge |
| R14. The line totals | Confirmed by a second count |
| 10, 11, 12 | Not mine |

## Should

**S-1. The plan still says that SC-12 is open and must be ruled before the build, and does not say when CR-026's addition may be applied** (Amendment A1, points 6 and 7; C5; section 11; R16; SC-12; hand-over 9; the Verdict: "**It is to be ruled before the build starts**"; reading).

- Ruling 234 (1) has taken option (a). The plan's C5 names rulings 230 to 233 only. A developer who follows the plan by its letter has to ask before I0.
- The addition also changes the row of DES-MODERNIZATION-005. If that is applied before the build, C3 and I0 find another blob (row D1: stop). If it lies in the working tree during the build, I6's "not touched" prints a line (row D13: stop).

The amendment should name ruling 234 in C5 and at SC-12 (ruled, option (a)), take "to be ruled before the build starts" out of the Verdict, and say that nothing of the addition goes into `sdlc/artifacts/design` before `I6-cr.txt` is saved. The tool, the files of section 5 and all blobs stay. If the plan is not amended, the developer's brief has to say both things.

## Coulds

- **C-1.** `BackupFailureCountTest`'s head comment: "Only one test gives up at exactly 24 hours; the others take 25." C3 takes 26, C7's second day 26, C15 seven days. "25 or more" is true. This changes the blob of F-3 and so the tool, so only together with another change of the tool.
- **C-2.** Section 2.1 (a) and C24's comment: a run cancelled during its last upload "meets no further check and returns its success". Behind the upload stands `setProgress`. In work-runtime 2.9.1 it returns at once only if the update is already stored; otherwise it suspends, and a cancelled job then ends as a cancellation (read in the class files of `CoroutineWorker` and `WorkProgressUpdater`, which stores on another thread). The test library's updater answers at once, so C24 is right as a test. In production this case is rare and most such runs end cancelled. Both ends count for nothing, so the rule is not affected. The two sentences could say "if the progress update has been stored by then".
- **C-3.** Section 9: "For one Gradle run exactly one of the rows D2 to D5 applies". A run that matches has none. "At most one" is true.
- **C-4.** R3: a platform class is mocked under Robolectric "once in the project (`TokenRefresherTest`)". At least four more test classes mock `ContentResolver` (`ContactAccessorTest`, `CalendarAccessorPost40Test`, `PersonLookupTest`, `BackupItemsFetcherTest`).

## Observations

- **O-1.** M-26 changes a constant that the compiler writes into the test classes. The set {N12} needs Gradle to compile A1's class again; with an old class A1 would post under 3 and the app would cancel 1, and A1 would fail as well. Gradle's Kotlin compile is expected to follow such a change (general knowledge). If M-26 does not match with A1 failing on `shown=1`, this is the first thing to look at.
- **O-2.** The release build with R8 and the release lint see the change first at I6, the 46th run. Story U-088 did the same.
- **O-3.** `mutation-log.md` counts one line more than 41 for each repeated injection; the plan says so in brackets.
- **O-4.** The plan's R1, its main risk, could be made much smaller before the build. My probe ran Robolectric without Gradle, offline, in a scratch folder. The compiled test classes lie ready in the same way, so the 56 tests could probably be run there. The gates' common ground allows probes outside the app only, so I did not do it; it is the orchestrator's to allow.
- **O-5.** The sentences on limit (11) in section 3.3 agree with the planned code; what the settings file holds when a process ends after an `apply()` stays general knowledge.

## Not verified

- **No test of the app was run, by me or by anybody.** The red run, the run after the rule, the complete change and the 41 sets are derived by reading and by a model that is my reading written down. It does not run the worker.
- **The probe is not the app's code.** It used a copy of the notification's code with another activity and another icon, and a mock built like the plan's.
- **Gradle's own compile,** Hilt, resources, R8 and lint. The compile used a stand-in `R`.
- **The dry run's results and coverage were made up.** It shows that the commands and the tool agree with the plan's tables, not that the app does.
- **That the 1164 existing tests stay green:** searched and read, not run.
- **WorkManager's treatment of a stopped or failed work;** anything on a device; what Android shows on a locked screen or for a refused permission.
- **CR-026 beyond its close-out searches and table;** Rule 4b, Rule 9 and the known gap of CNTR-MODERNIZATION-004, CNTR-MODERNIZATION-005 and the rest of DES-MODERNIZATION-005 as sentences; the approved corpus; the device step's log lines: the other two gates'. I read neither of their artifacts.
- **The plan's line references** to code and documents were checked only where this review uses them.

## Artifacts Consulted

| Artifact | Path | Purpose |
|---|---|---|
| The plan, in full | `sdlc/artifacts/build/sprints/sprint-025/U-089/plan.md` | The reviewed artifact, its tool and its five files |
| Story U-089, in full | `sdlc/artifacts/build/sprints/sprint-025/U-089-the-owner-is-told-when-automatic-backups-have-failed-for-about-a-day.md` | Criteria, rulings 230 to 234, addenda |
| CNTR-MODERNIZATION-004 v9 (the bullet in full; its status) | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` | The rule's governing words |
| CNTR-MODERNIZATION-005 (status) and DES-MODERNIZATION-005 (part of the row `:399`) | `sdlc/artifacts/design/` | Status; what the row says of the tests |
| CR-026 (close-out searches and most of the table) | `sdlc/artifacts/build/change-records/CR-026-one-notification-after-a-day-of-failed-automatic-backups-before-u-089.md` | The eighteen searches |
| Story U-088's plan review and end evidence | `sdlc/artifacts/build/sprints/sprint-025/U-088/` | The form; the figures at the start |
| `BackupWorker.kt`, `BackupFailureNotice.kt` (planned), `WorkerRetry.kt`, `WorkerCancellation.kt`, `BackupTurn.kt`, `BulkFetcher.java`, `BackupItemsFetcher.java`, `BackupType.java` | `app/src/main/java/com/zegoggles/smssync/service/` | Every end of an attempt; the place; the rule |
| `DataTypePreferences.java`, `Preferences.java`, `App.java`, `mail/DataType.java`, `MainSettings.java`, `SMSBackupPreferenceFragment.java`, `AutoBackupSettings.java`, `strings.xml` | `app/src/main/` | The store, the settings event, Reset, the kinds' defaults |
| `RetryCapFixtures.kt`, `BackupTurnFixtures.kt`, `LateVisibleSmsFixtures.kt`, `SmsBinaryColumnFixtures.kt`, `WorkerLogs.kt`, `RefusedBackupResultTest.kt`, `AppSettingsEventTest.java`, `AutoBackupOffRunTest.kt`, `SmsRecordOverlapTest.kt` and the tests named in section 5 (parts) | `app/src/test/java/com/zegoggles/smssync/` | What the bench stands on; what the change reaches |
| `app/build.gradle`, `build.gradle`, `app/lint.xml`, `app/lint-baseline.xml` | the repository | The gate's filter and floors, the forks, lint |
| Class files of work-runtime and work-testing 2.9.1; the last build; the jars of the Gradle cache (read only) | the caches; `app/build`, `k9mail-vendored/build` | The progress update, the two test updaters, `Retry.equals`; the compiles, the count, the probes |

## Phase Completion Report
---
story_id: "U-089"
phase: "plan-gate/plan-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-089/plan-review.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "Pass 1 on plan blob e87962b8…, tool ef85fc3d…. No Blocker, one Should, four Coulds, five Observations. In a fresh clone of 29db9ff8: all edits apply, all blobs match, the three states and all 41 injected trees compile with their tests without a message. The red run (45), the run after the rule (17), the complete change (0) and all 41 injections derived as full sets by reading and by an independent model: 187 entries, 0 differences. Truth 1.4.5 run on all 184 pairs and its messages judged by the tool: 44 of 44 match. A Robolectric probe outside the app at API 29 and 35 confirms the notification's form, 'may not post', the blocked channel, the mocked notification manager and the reset between tests (closes R3 and most of R4). The plan's shell blocks I0 to I6 with the repeats run with a stand-in for Gradle; CR-026's eighteen searches print its counts. Should S-1: the plan still calls SC-12 open although ruling 234 has ruled it, and does not say that CR-026's addition must stay out of the design folders until I6 is saved. No Gradle, no test of the app, no device."
---
