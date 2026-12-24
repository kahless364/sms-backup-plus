---
artifact_type: review-code
story_id: "U-083"
verdict: "PASS"
agent: "Code Reviewer"
timestamp: "2026-12-24T00:14:38Z"
blockers: 0
warnings: 3
---

# Code Review: U-083

## Verdict: PASS WITH FINDINGS (second pass)

The production change is right by reading: the switch-off cancels what waits, leaves what runs, blocks nothing, and the start rule stops every later automatic run. Rule 4b is met and K-4 can go. No finding asks for a change to a production file.

**History.** The first pass (2026-12-23T23:58Z) ended in FAIL with one blocker about evidence, B-1: the order of reading, cancel and start was recorded as untestable, for a reason that did not hold. Amendment A4 answered it with a probe that was run and kept as three tests. **B-1 is closed.** Three Low findings remain, all deferred with a home. Sections not marked "second pass" are the first pass's text; its counts (46 tests, 974, 30 injections) are those of that time and are now 49, 977 and 31.

| Aspect | Status |
|--------|--------|
| Contract compliance (CNTR-MODERNIZATION-004 v5, Rule 4b) | Met |
| Production code | Sound; nothing to change |
| Test coverage | Good (49 new tests, 977 in all); gaps in W-2 and "Faults that would survive" |
| Runtime claims | Four, each with an adequate probe; limits stated |

Reviewed: the working tree on `162bdb11`. All nine files under `app/` had the expected blobs when read; the four production files had them again at 23:51Z. Second pass: the same nine blobs, and `AutoBackupOffOrderTest.kt` at `5ef3549f…`, at 00:12Z; the four production files again at 00:13Z.

## Findings

Paths without a folder: `App.java`, `BackupScheduler.java`, `WorkManagerScheduler.kt` and `BackupWorker.kt` are the four production files.

| Id | Severity | Place | Finding | Why it matters | Fix or owner |
|----|----------|-------|---------|----------------|--------------|
| B-1 | **Closed** in the second pass; was: Blocker (evidence; product risk low) | `implementation-log.md:222-224` (as it was then) | The escape-hatch reason is not true, and no narrower probe is discussed | The central race of the story rests on reading only, and is recorded as untestable | Done: `AutoBackupOffOrderTest.kt`, M-A31, the log's new entry |
| W-1 | Low | `WorkManagerScheduler.kt:538-539`; `activity/MainViewModel.kt:128-192` | A regular backup left running can now overlap a manual backup or a restore started after the switch-off. Before, the switch stopped it | An SMS can be uploaded twice; beside a restore, rarely missed | Defer: U-086 for backups; the restore half has no home |
| W-2 | Low | `activity/fragments/MainSettings.java:71`; `SMSBackupPreferenceFragment.java:35-57` | No test covers the step from the switch to the settings event | A wrong key would leave all tests green and the whole change without effect | Defer: AC-17 has passed and covers it once; the test goes to U-086 (plan 8.5) |
| W-3 | Low | `U-073-runtime-libraries-latest-stable.md:199`, `:390` | U-073's text is narrower than this plan's hand-over (section 9) | Tests can fail after the library raise for reasons nobody was told to re-read | Defer: orchestrator, at the close |

### Blockers

None open.

**B-1, closed (second pass).** The probe exists, was run, can fail, and shows both orders asked for below and a third. See "Second Pass". The text of the first pass follows unchanged.

*First pass:* **B-1. The unverified runtime claim has a reason that does not hold.** The log says WorkManager's test helper runs its task executor synchronously, so no unit test can show the order. I read the classes of work-testing 2.9.1:

- `WorkManagerTestInitHelper` has an overload with `ExecutorsMode`, and that enum contains `PRESERVE_EXECUTORS`. This mode builds a `WorkManagerTaskExecutor` over the configured task executor.
- Even the default mode installs the synchronous executors only when `Configuration.isUsingDefaultTaskExecutor()` is true. With `setTaskExecutor(...)` it wraps the given executor in a real `SerialExecutorImpl`.

A test can therefore hand WorkManager an executor whose queue it steps by hand. Inferred from the classes, not run. Two orders are worth showing with a held worker:

1. The start is queued before `cancelWaitingAutomatic()`: the entry is read as `RUNNING`, is left, and its worker is not stopped.
2. The start falls between the reading and the cancel: the entry ends `CANCELLED` and the worker is stopped, which is the contract's known limit (1).

To close: run the probe and embed its command, design and raw output in the entry. If it turns out not to be feasible, state what was tried and why a partial probe fails too. If the probe stays as a test, AC-15's count and the hand-over change with it.

### Warnings

- **W-1.** The four user cases as asked do not end worse (table below). The combination of (b) with (d) does in one respect: switch off during a long regular backup, then tap Backup or Restore. `startBackup` and `startRestore` have no guard, and the screen shows nothing of the regular run. The same overlap already exists whenever auto backup is on, and it follows from the owner's decision that a running backup finishes, so I rate it Low. Neither the story nor the plan says it. U-086 (status `ready`) closes the backup half; its decision B-4 leaves restores out. The orchestrator should add the restore half to the owner's list, since switching auto backup off before a restore is a natural precaution. — Classification: defer-justified — it needs the lock of U-086 or an owner decision, not a change here
- **W-2.** `AppSettingsEventTest` starts at the event, and no test refers to `ENABLE_AUTO_BACKUP` or `addPreferenceListener`. By reading, the wiring is right: the listener posts the event, so the value is stored first. — Classification: defer-justified — the wiring is unchanged, and AC-17 exercises it; AC-17 must therefore not be closed as "not run" (*second pass:* it passed; the tap reached the handler, which read "off", and both lines of the operation followed)
- **W-3.** U-073's hand-over item 6 names L2 to L5 only. Missing against the plan: L15 to L17, `setDelegate`, `WorkInfo`'s public constructor, the synchronous executor, the single worker thread as barrier. Missing in the plan too: L18, the stand-in's dependence on the method names of `WorkManagerImpl`, and `WorkInfo`'s `generation`, `periodicityInfo` and `initialDelayMillis`. AC-23 there names "the tests of U-083 for switching auto backup off", which does not include `RegularRegistrationTest`. *Second pass:* the plan's section 9 now holds the full list, with the probe's needs; U-073's own text is widened at the close. — Classification: defer-justified — it is an edit of another story's text

### Observations

- **O-1.** `WorkManagerScheduler.kt:515-516`: "ends it at once anyway" leaves out off-and-on within milliseconds (plan Q4). Known and ruled. — Classification: defer-justified — ruling of 2026-12-22, next edit of the file
- **O-2.** `BackupScheduler.java:177-187` does not say that the cancels take effect after the call returns, or that nothing is cancelled by state when the state cannot be read. `:59-66` lacks the condition on the fallback that `:96-98` now has. — Classification: defer-justified — both are in the plan's hand-over (R-4, R-5)
- **O-3.** "Finishes" holds only while Android lets the run go on. Automatic backups are ordinary background work; a long first backup that the system stops returns to `ENQUEUED`, and its next start ends at once. The rest waits for the next backup. This agrees with Rule 4b and loses nothing, but the owner should know it. — Classification: defer-justified — a note for the product owner's list
- **O-4.** The rule stands outside the `try` (`BackupWorker.kt:133`). If reading the setting threw, the run would fail without a line from the app. A stored value of the wrong type is the only cause I see; a periodic entry would still be registered again. — Classification: defer-justified — not reachable through the app
- **O-5.** The new scheduler tests shut down their worker thread and leave the static WorkManager delegate pointing at it. All test files that use WorkManager set up their own, so nothing breaks today. — Classification: defer-justified — a later test without its own set-up would fail visibly. *Second pass:* `AutoBackupOffOrderTest` leaves a delegate whose tasks nobody runs, so such a test would wait for ever at `.result.get()` instead of failing. I found no test class that depends on this today
- **O-6.** The committed `U-083/compiled-pipeline.json` contains a user-profile path. It is not part of this change. — Classification: defer-justified — orchestrator, framework file
- **O-7 (second pass).** Plan section 9 tells U-073 that a moved place shows as a failed "placement" assertion and not as a failed claim. That is so for O1. In O2 (`AutoBackupOffOrderTest.kt:117-118`) the claim stands before the placement, and O3 (`:130-135`) has no assertion that the start was queued at all: with a start that is never asked for, it would pass. Today M-A31 rules that out. U-073 should run M-A31 again after the library raise. — Classification: defer-justified — a sentence for U-073's hand-over

## Second Pass

**Asked:** is B-1 closed, and does the probe change anything else? **Read:** `AutoBackupOffOrderTest.kt` line by line, `evidence/I6-*.txt` except the coverage and class lists, `mutations/M-A31.txt`, the mutation log's last entry, the log's section I6 and new claim entry, Amendment A4's parts of the plan, `AC17-emulator.txt`, `AC17-log.txt`; in the byte code also `SerialExecutorImpl`, `WorkLauncherImpl`, `EnqueueRunnable`, `TestScheduler` and the test helper's task executor. Nothing was run.

**Is the order the library's own? Yes.** The configured executor receives one task at a time from WorkManager's own `SerialExecutorImpl`, first in, first out. `SteppedExecutor` (`:192-211`) only decides when the next one runs; it cannot reorder. Database, processor, start and cancel are the library's. Two things are not a phone's: the main-thread step runs at once, and the test driver stands for the end of the delay.

| Test | Queue as I derive it from the classes | Can a wrong place pass? |
|------|----------------------------------------|--------------------------|
| O1, start between reading and cancel (`:89`) | start asked, trigger cancel, two readings, **run**, **cancel** | No. Before the cancel it asserts `RUNNING`, not stopped, and one reading that saw 0 running |
| O2, start before the reading (`:108`) | start asked, marker, **run**, trigger cancel, two readings | No. `ENQUEUED` at the switch, and the reading saw 1 running. The second assertion comes after the claim, but the test passes only if both hold |
| O3, start behind the cancel (`:125`) | trigger cancel, two readings, start asked, **cancel**, run | No for a start that came early: a worker would exist. For a start never asked, see O-7 |

**Deterministic and bounded: yes.** No sleep. Every task runs on the test's thread; the only other thread is the worker's, and each hand-over is a latch or a barrier with a 10 s limit. Stepping ends with a failure when no task is left or after a thousand. A slow machine has 10 s for steps of milliseconds. `tearDown` releases the held worker, stops its thread and waits for it, in every path. The queue is not drained there, which matters only as O-5 says. `HeldRun.current` and the executor are new for each test.

**It can fail: yes, each of the three.** M-A31 swaps the states in the filter. The output shows each test failing at its claim: O1 `RUNNING` instead of `CANCELLED`, O2 `CANCELLED, worker stopped: true` instead of `RUNNING`, O3 `RUNNING` instead of `CANCELLED`. The O3 line also proves that the start really was queued.

**The log's new entry is adequate** by the checklist. Topology: the library's own queue, database and processor. Failure mode: the start is placed at each of the three points. Precondition: placement asserted, or implied by the result. Falsifiable: M-A31. Command, output and limits are given, and the limits are honest: main looper, Android's job scheduler, several threads at once, a stand-in worker.

**The three inexactnesses do not weaken the evidence.**

1. Under M-A31, O2 stops at its claim before the reading's line is checked. The failure shows the order by itself: with the states swapped, only an entry read as `RUNNING` is cancelled.
2. O3 checks its place by the stored state only. An early start would leave a worker behind and fail the test; O-7 has the one remaining gap, which M-A31 closes today.
3. O1 to O3 are listed as guards although they do not compile at the start commit. That is a label. The plan and the log both say so, and their red proof is M-A31 instead of the start commit.

**Effect on the other findings**

- *A run read as `RUNNING` cannot be cancelled by the switch-off:* was read, is now also observed for `INCOMING` (O2). `REGULAR` takes the same lines, and S5 holds it.
- *The contract's known limit (1):* observed (O1). Such a run does not come back.
- *"Off" is stored before the event is handled:* the device log supports it. The handler disabled `BootReceiver` and called the operation, both of which need the value "off".
- W-1 is unchanged; the restore half goes to the owner's list. W-2 and W-3 have their homes. No new blocker or warning; O-7 is new.

**Counts.** 49 new tests in five files, 977 `@Test` lines (928 + 49), 31 injections, end gate `tests=977 failures=0 errors=0 skipped=2`. The evidence tool I did not review, beyond its blob and its rows for the probe.

## The Change

**`cancelWaitingAutomatic()` (`WorkManagerScheduler.kt:520-542`)**

| Question | Answer |
|----------|--------|
| What it reads | The entries under the unique names `REGULAR` and `INCOMING`, no tags |
| What it cancels | `CONTENT_TRIGGER` by name; each `ENQUEUED` or `BLOCKED` entry by its id |
| What it leaves | `RUNNING` and finished entries, and every other unique name |
| Does it wait? | No. It posts a cancel and two queries and adds two listeners. Both `get()` calls are in the listener, on the completed future |
| State not readable | One warning per name with the exception's class; nothing cancelled by state; nothing thrown. The content trigger is cancelled anyway |
| Can the listener throw into the caller? | No. The future catches a `RuntimeException` of a listener, and `failureOf` handles the `ExecutionException` |
| Leak, double firing | Neither: a one-shot listener on a one-shot future |

**Can a run already `RUNNING` when the list was read be cancelled? No.** The filter leaves it out, and the cancel goes by id. WorkManager writes `RUNNING` in a transaction before the worker is started, and only from `ENQUEUED` (`WorkerWrapper.trySetRunning`). A run that read "on" was therefore `RUNNING` before the setting was stored, and the query comes later. An entry read as `ENQUEUED` that starts before its cancel is stopped (`CancelWorkRunnable` does not look at the state). It started after "off" was stored and would have ended at once, except when the switch goes on again in the same moment.

**The regular backup.** Waiting: its registration is cancelled. Running: it stays registered after its run (`resetPeriodicAndResolve`), and each later period writes `BackupWorker: skipped, auto backup is off (type=REGULAR)` and ends.

**The start rule (`BackupWorker.kt:133-136`)**

- It covers exactly `INCOMING` and `REGULAR`. Another app's backup, a run without a type tag (treated as such), `MANUAL` and `SKIP` pass; for them the setting is not even read.
- `Result.success()` is right. One-time work ends `SUCCEEDED` and does not block its name, because every later enqueue uses `REPLACE`. A periodic entry returns to `ENQUEUED`. A `failure` would not stop the periodic series either, but would record a fault that did not happen; a `retry` would come back.
- Only the type and, for user-started runs, the foreground request come before it: no message, connection or watermark. The line holds the type only. The attempt number plays no part, as U-081 asked.

**`App.java:371-386`**

| Event while | Calls |
|-------------|-------|
| auto backup off, whatever setting changed | `cancelWaitingAutomatic()` |
| auto backup on: switched on, regular schedule, incoming delay, or both | `cancelAll()`, `scheduleRegular()`, and `scheduleContentTrigger()` if the delay is above 0 |

Switching on still cancels and registers again, which stops a running regular backup (out of scope by the story). `cancelAll()` has two callers left: this branch and `scheduleBootup()` with auto backup off. Its body is unchanged.

**The port's javadoc.** Version 5, and eleven operations besides `observe`: seven that schedule, four that cancel. The new texts are true to the code, with the omissions in O-2.

## The Four User Cases

| Case | Before | After | Worse? |
|------|--------|-------|--------|
| (a) SMS arrives; switched off within the delay | The incoming backup ran anyway | It is cancelled. Nothing is shown. The SMS waits for the next backup; the watermark has not moved | No; this is the decision |
| (b) Regular backup running; switched off | Stopped in the middle; registration cancelled | It runs on unseen, without notification or progress as before. It stays registered and later starts end at once | No; see O-3, and W-1 for a backup or restore started meanwhile |
| (c) As (b), then on again while it runs | Stopped at "off"; new registration at "on" | Runs on after "off", stopped at "on" by `cancelAll()`; a new registration continues above the watermark. An upload in progress at the stop can be repeated, as before | No; stated in the story |
| (d) Auto backup off, Backup tapped | Manual backup with notification and progress | The same | No, unless a left regular run is still going (W-1) |

No case loses a confirmed message: the watermark moves only after a confirmed upload, and the skip touches nothing.

## The Contract

| CNTR-MODERNIZATION-004 v5 | Realised at |
|---------------------------|-------------|
| Rule 4b: "every automatic backup … that is waiting (`ENQUEUED` or `BLOCKED` …) MUST be cancelled" | `WorkManagerScheduler.kt:523-525`, `:538-539` |
| "and the content trigger MUST be cancelled" | `:522` |
| "an automatic backup that is running MUST NOT be stopped by the switch" | `:538` (not in the filter) |
| "run that starts while auto backup is off MUST end at once with `Result.success()`, without reading messages or connecting" | `BackupWorker.kt:133-136` |
| "`BROADCAST_INTENT`, `MANUAL`, `SKIP` and restore work are not affected" | `:523`; `BackupWorker.kt:133` |
| "`BackupType.isBackground()` … is not the test for this rule" | `BackupWorker.kt:133` names the two types |
| "The operation is then `cancelWaitingAutomatic()`", whatever emitted the event | `App.java:381-385` |
| Known limits (1), (2), (3) | True as written |
| The operation: "cancels the content trigger and every INCOMING and REGULAR entry that is waiting; leaves running entries" | `WorkManagerScheduler.kt:520-542` |
| `cancelAll()`: "also stops a running regular backup … does not touch INCOMING" | `:494-498`, unchanged |
| Rule 7: "it never stops a run it has read as running" | `:538-539` |
| Rule 1: no scheduler type in the port | `BackupScheduler.java:187` |

**K-4 is met.** X-5a, X-7, X-8 and X-5b can be applied once the story is done. Beyond BUG-043 Item 3 I found nothing in the clauses I checked that the code does not meet; the `observe()` gap is recorded in the contract itself.

## The Tests

| Class | What it runs | Judgement |
|-------|--------------|-----------|
| `AutoBackupOffSwitchTest` (13) | The real adapter on WorkManager's own database and processor; a stand-in only for the unreadable and the open state | Tests behaviour, not the text of the code |
| `AutoBackupOffRunTest` (20) | The real `doWork` over the SMS double and a recording transport | Strong: result, line, queries, transports and stored progress are all checked |
| `AppSettingsEventTest` (4) | The real `App` and its event collection; a mock scheduler | Calls compared by name and order, so an extra call fails too |
| `RegularRegistrationTest` (9) | The real adapter; two tests with open results | Closes U-076's R-1, R-3 and R-4 |

- Every test can fail for the reason in its name. S8 is the weakest: it checks only the end state.
- Waits are bounded: 10 s for latches, barriers and callers, 60 s for a held worker. `tearDown` releases the worker, stops the thread and waits for it. `HeldRun.current` is new for each test, and the stand-in is removed in `finally`.
- `BackupWorkerForegroundTest.kt:213` switches auto backup on in the set-up. No assertion changed.

**The thirty injections.** Every result file ends with its expected set. I counted 45 distinct new tests that failed under at least one; S8 is the one that did not. It is the exception AC-13 allows, the guard of AC-4. It is cheap and worth keeping, but the by-id half of AC-4 is proved by S7 and S12, not by S8.

**Faults that would survive all tests** (by reading):

| Fault | Effect |
|-------|--------|
| The switch's listener is removed or put on another key | The story has no effect (W-2); second pass: the device check would show it |
| Only the first waiting entry of a name is cancelled | None today: the app keeps one unfinished entry per name |
| Wrong counts, or no line at all, at `WorkManagerScheduler.kt:541` | A misleading log |
| The rule does not hold at attempts 2, 3 or 5 to 9 | Contrived; 0, 1, 4 and 10 are tested |
| `App` no longer disables `BootReceiver` at the switch-off (`App.onCreate` has already disabled it in the test) | A restart calls `cancelAll()`; harmless |
| The content trigger is cancelled after the queries instead of before | None: `scheduleIncoming()` declines while off |

The other faults you named are caught: `BLOCKED` left out by S7 (M-A13), a forgotten name by S1 to S4, a second registration in the same handler by A1.

## Scope

- Under `app/` only the nine files differ from HEAD. Manifest, resources, build files, vendored code, designs and requirements are unchanged.
- `WorkManagerScheduler.kt` has two hunks: three comment lines replaced by four, and 38 lines added after `cancelRegular()`. Nothing changed inside `scheduleRegular`, `scheduleBootup`, the registration path or the fallback (AC-14).
- `WorkerRetry.kt` and the places that ask for a retry are untouched.
- `@Test` lines: 928 at HEAD, 974 in the tree.

## What the Next Stories Inherit

| Item | Result |
|------|--------|
| U-082 | Edits no line of `BackupWorker.kt`; nothing to do |
| U-084 | Expects `ced4ea53…`, which is the blob. It locates its edits by text; the three anchors I checked stand once each |
| U-086 | Relies on neither cancel operation; it adds a second reading of the setting after the wait. It must also revise the comment at `WorkManagerScheduler.kt:515-518`, because a waiting run is `RUNNING` without having begun. W-1 strengthens its case |
| U-073 | W-3 |
| BUG-043 | Item 3 stands as described. For "auto backup off" the start rule makes a late registration harmless; for "Never" the window is open. The optional log change was not taken (SC-11) |
| BUG-032, BUG-035 | Not touched. BUG-032 item 3 (the encryption gate at run time) has its natural place beside the new rule |
| BUG-033 | After a disconnect, each automatic start now ends at once; the registrations stay |

## Runtime Claims Verified

- [x] Inventory read: four entries
- [x] A running entry is left running: S5 to S7, seen failing with `cancelAll()` and under M-A4. Adequate for the state decision
- [x] A restart's registration does not stop a running backup: G1, seen failing under M-A21. No process ends in it, as the log says
- [x] Nothing waits on the caller's thread: S12, G7, G8, seen failing under M-A27 to M-A30
- [x] The order of reading, cancel and start (second pass): O1 to O3 on WorkManager's own serial queue, seen failing under M-A31. Adequate. *First pass: UNVERIFIED with an inadequate justification (B-1)*
- [x] UNVERIFIED (escape-hatch) claims: none left. Not shown, and said so in the log: the real main looper, Android's job scheduler, several threads at once
- [x] Completeness against the runtime criteria (AC-3, AC-5, AC-9): no entry missing
- [x] No probe wrote outside this repository's work folders, as far as the log and commands show

## What I Checked and How

- Read in full: the nine changed files (the existing test as its diff), the story, the implementation log, the mutation log. Read in part: the plan, the depth check, the contract, CR-018, BUG-033, BUG-043, the reviews of U-076 and U-081, and the later stories, by search.
- Followed the event from the switch to `App`, and the paths of `MainViewModel`, `StatusPreference`, `BackupTriggerWorker` and the two receivers.
- Read in WorkManager 2.9.1 (byte code): `WorkManagerImpl`, `StatusRunnable`, `CancelWorkRunnable`, `WorkerWrapper`, `Processor`, `AbstractFuture`; in work-testing 2.9.1: `WorkManagerTestInitHelper` and `TestWorkManagerImplKt`.
- Counted by script: the `@Test` lines, the injections' result lines, the distinct failing tests.

## What I Did Not Check

- Nothing was built or run by me, in either pass.
- That `CheckBoxPreference` stores its value before the posted event is handled follows from the code read here and the story's reading of the library; the device log of AC-17 now supports it.
- WorkManager 2.12.0, the plan-review and contract-verification reports in full, and the evidence tool beyond its expected sets.
