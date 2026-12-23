---
artifact_type: review-code
story_id: "U-076"
verdict: "PASS"
agent: "Code Reviewer"
timestamp: "2026-12-23T20:15:00Z"
blockers: 0
warnings: 5
---

# Code Review: U-076

Scope: the uncommitted working tree on `ed66d4b4`. Line numbers without a file name are `WorkManagerScheduler.kt` as changed.

## Verdict: PASS WITH FINDINGS

Nothing Critical or High is open. One finding is Medium, four are Low, eight are Informational. None asks for a change to the production code before the commit.

- **The fix is correct.** I read WorkManager 2.9.1's class files myself. `UPDATE` keeps the entry, fails on a one-time entry only through the `Operation`, and the fallback replaces that entry in one database transaction.
- **I found no path in this change that loses the regular backup, and none that leaves two.** One older path can leave no working registration (R-2). This change neither causes nor repairs it.
- **The point to decide is R-1.** "A running regular backup is not stopped" is untested, and the reason given for that is wrong: the harness can hold a run.
- **Not settled here:** the device check AC-21 is open, so survival of a real restart is UNVERIFIED.

| Aspect | Status |
|--------|--------|
| Contract compliance (CNTR-MODERNIZATION-004, v4 rules and v5 text) | Met; K-1 can be deleted at the close |
| Test coverage | 32 new tests; 25 seen failing before the fix; gaps in R-1, R-3, R-4 |
| Code quality | Good: one registration path, no blocking call, no new seam |
| Scope | Exactly two production files and one new test file |

## Findings

### Blockers

None.

### Warnings

| Id | Severity | File:line | Finding | Why it matters | Fix or owner |
|----|----------|-----------|---------|----------------|--------------|
| R-1 | Medium | `implementation-log.md:333-337`; story AC-5; test class (no such test) | The claim that `UPDATE` does not stop a running regular backup is untested. The log says the harness cannot hold `BackupWorker` in `RUNNING`, then says a blocking stand-in worker "was not tried". That stand-in works by reading: the new test file already runs a plain `Worker` (`:643`), and U-083's plan (L8, tests S5 to S7) holds an entry in `RUNNING` with a latch | It is half of Rule 4's "MUST NOT cancel … a running regular backup", and U-073 changes the library under it | Add one test: hold a periodic `REGULAR` run, call `scheduleBootup()`, assert `RUNNING`, same id, worker not stopped. Owner: orchestrator; natural home U-083, which builds that harness, and before U-073 |
| R-2 | Low | `:334-335`; plan 8.5 | A periodic `REGULAR` entry in state `FAILED` is not repaired. WorkManager answers `NOT_APPLIED` and reports success, so the fallback does not run and the log says "registered". `cancelAll()` does not change a `FAILED` entry either | Auto backup is on and no regular backup runs, until WorkManager prunes the entry and a boot or settings event follows. It needs a worker that cannot be created, so it is rare | Older than this story and stated in the plan, but I found it in no contract limit. Owner: orchestrator, as a bug record or a line in the contract |
| R-3 | Low | Test class `:173-181`, `:314-331`, `:438-449` | Three faults would, by reading, pass all 913 tests. (a) `scheduleRegular()` passes the 60 s delay instead of 0. (b) The fallback on the boot path loses the 60 s delay. (c) The result is read with a blocking `get()` on the caller's thread | (c) is the story's own binding constraint, and the synchronous harness cannot see it. (a) and (b) only shift a first run | Assert `initialDelayMillis` 0 after `scheduleRegular()` and 60 000 in the three boot-over-seed tests. (c) needs an `Operation` that completes later, as in T32's stand-in. Owner: U-083, the next story to change this class |
| R-4 | Low | Test class `:314-406`; `evidence/mutation-log.md` | The seven guards (T24 to T30) were never seen failing: neither the old code nor any injection breaks them. The log says so. By reading, each one can fail | A guard never seen red is weaker evidence | Two injections would cover four of them: remove the degraded gate from `scheduleBootup()` (T27, T28), and make the boot path call `cancelAll()` before registering (T29) or skip it when auto backup is off (T30). Owner: U-083's injection set |
| R-5 | Low | Test class `:148-149`, `:572-573`; `U-073-runtime-libraries-latest-stable.md:387` | The hand-over to U-073 names the internals but not the completion barrier of T6, T9 and T31. The barrier assumes the state write happens on the worker thread before the next task. In 2.12.0 `WorkerWrapper` is a coroutine on the task dispatcher, so this must be read again | After the raise these three tests could fail, or fail only sometimes, for a harness reason | Add one sentence to U-073's hand-over. Owner: U-073's planner. The 2.12.0 test library is not cached, so I could not read it |

Classifications, in the standard's form:

- R-1 — Classification: defer-justified — the fix is a new test that must be run, and AC-5 accepts the reading, which I confirmed in 2.9.1 and 2.12.0.
- R-2 — Classification: defer-justified — the behaviour is older than this story, stated in plan 8.5, and needs its own decision.
- R-3 — Classification: defer-justified — new assertions must be run, and the shipped code is right on all three points.
- R-4 — Classification: defer-justified — new injections need Gradle runs, and the guards are sound by reading.
- R-5 — Classification: defer-justified — it concerns WorkManager 2.12.0, which only U-073 brings.

**On R-1 and the framework's rule.** The review standard treats an escape hatch as a blocker when a narrower probe was feasible. I do not apply it here, for two reasons: AC-5 binds this story to the reading and forbids claiming a test, and I repeated the reading. The orchestrator may rule otherwise.

### Observations

| Id | File:line | Observation |
|----|-----------|-------------|
| R-6 | `:317-319` | The line "registered REGULAR (UPDATE)" is written before the result is known, so a failed `UPDATE` also prints it. In a device check it proves a registration only when no "UPDATE failed" line follows |
| R-7 | `:345-346` | The fallback warning prints the exception's message, while `:362-366` prints only the class on purpose. The expected message is a fixed library sentence. A storage error could name the app's database path, but no account, address or message text |
| R-8 | `:334-353` | The fallback re-reads the gates but sends the request built earlier, with the old interval and network. Over a one-time entry this corrects itself: a later settings event fails too and posts its own fallback behind this one. Only after a storage error could an old interval win, until the next boot or settings event |
| R-9 | `:334-355` | Race R4 (auto backup switched off between the gate read and the enqueue) is real and correctly stated. After U-083 such a leftover run ends at once |
| R-10 | `BackupScheduler.java:36`, `:91-97` | The port names v4, and nothing in it contradicts v5. It omits two v5 conditions: a never-run registration gets a new first run, and the fallback can replace a healthy or running registration after a WorkManager error. U-083 sets the version and can add them |
| R-11 | Test class `:643` | `SucceedingSeedWorker` counts as two covered lines in package `service` (1152/1316 to 1154/1318), because the filter skips only names containing `Test`. Other test helpers are counted the same way. Acceptable; moving it gains nothing |
| R-12 | `evidence/tools/u076_sets.py`, `u076_edits.py` | Remaining blind spots. The set checker prints but does not check the number of old-class cases, does not check that the XML is fresh, and matches labels as substrings. The edit tool prints hashes but does not compare them; the plan's steps do. None affected this story: every case list I counted holds 57 cases (M-1, M-5, M-9) |
| R-13 | `:358-360` | The comment says the regular backup "may then be gone" when the fallback fails. That is cautious: a database error rolls the transaction back and keeps the old entry |

- R-6 to R-13 — Classification: defer-justified — informational; no change is needed for this story, and R-10 already belongs to U-083.

## What I checked, by question

### 1. The production change

**Library reading.** No 2.9.1 sources jar is cached. I disassembled the cached 2.9.1 classes and read the cached 2.12.0 sources beside them.

| Point | Result |
|-------|--------|
| `UPDATE` over a periodic entry | The id, state, attempt count, last enqueue time and period count are kept; the generation rises by one |
| `UPDATE` over a one-time entry | Fails in every state, before the state is read, and only through the `Operation` |
| A running worker | Not stopped. The scheduler's cancel is skipped when `Processor.isEnqueued(id)` is true |
| `CANCEL_AND_REENQUEUE` | Maps to `REPLACE`. Cancel, delete and insert happen in one database transaction |
| Listener | Runs on WorkManager's serial thread, or at once on the caller's thread when the result is complete. `get()` never waits |

- **(a) Fallback.** All three gates are read again and each open or closed case is right. The second result is only logged, so there is no loop. It can outlive the receiver. If the process dies in between, the one-time entry stays and the next boot repairs it.
- **(b) "Never".** One read of the interval decides, and both port methods pass through it. The only later enqueue is the fallback, which reads the interval again. The narrow race left is R-9's.
- **(c) Boot.** `scheduleBootup()` no longer builds a one-time request. It replaces a healthy periodic entry only after a storage or scheduling error inside WorkManager, which v5 Rule 4 allows.
- **(d) The request.** Network, backoff, tag, worker and interval are as before; there is still no input data. The only addition is the 60 s delay on the boot path. For a never-run entry the first run moves to its original enqueue time plus 60 s. That is acceptable as stated: repeated boots cannot push it further.
- **(e) Races.** Opening the app does not register anything; `App.rescheduleJobs()` runs only on the settings event. All calls go to one serial executor in call order.
- **(f) Logs.** No account name, address or message content (R-7).

### 2. The port's javadoc

True against v5, with the two omissions of R-10. Every changed line is a comment.

### 3. The tests

- They use the real scheduler and a real test WorkManager. Only T32 uses a stand-in, and its failed `Operation` is a real one.
- Of the 32 tests, 23 are broken by at least one injection. T11 and T12 are broken by the old code only. The seven guards are broken by nothing (R-4).
- Isolation is sound: each test initialises WorkManager again, T32 restores the delegate in `finally`, and nothing sleeps or waits on time.
- The barrier of T6, T9 and T31 holds in 2.9.1. I read the test library's serial executor, which keeps its queue under one lock.

### 4. Ruling 168 and the tools

- **The correction is right and minimal.** Undoing the one expression gives exactly the old blob `902c7589…`. Only the four named lines and the result line changed in the output.
- The label check still rejects a wrong reason. The observed messages in `I2-red-messages.txt` match the expected labels.
- **I replayed `u076_edits.py` on HEAD's files outside the repository.** It produced both of the plan's blobs, which are also the blobs in the working tree.

### 5. The failure injections

The nine are the right ones for this fix, and each failing set supports its claim. The missing faults are in R-1, R-3 and R-4. The restore proof is sound: file hashes and the diff hash after each entry, and today's tree still has the same values.

### 6. Scope and contract

- `git status` shows only the two production files and the new test under `app/`. There is no change to an existing test, build file, lint file or `gradle/`. The probe is absent.
- IC-1 and IC-2 hold: the callers are `App.java:377` and `BootReceiver.java:33`, and there is no `"BOOT"` literal.
- The code meets Rules 4 and 4a as v5 words them. K-3 and K-4 (U-081, U-083) stay open and are untouched.
- **The right edit for X-1 is now CR-018's X-1a and X-1b**, which supersede the plan's text:
  - X-1a deletes the K-1 line, contract `:312`.
  - X-1b shortens `:197` to "No `BOOT` unique name is used."
  - Both old texts match the contract word for word, once each. The list and its first line stay.

### 7. Five claims of the log

| Claim | Result |
|-------|--------|
| The red set equals plan 5.2 (25 fail, 7 guards pass) | Supported by the case list, the messages and the corrected set file |
| All 21 hunks lie in allowed places | Supported; the listed ranges are inside AC-15's places |
| Scheduler coverage 137/185 to 170/219, one uncovered new line | Supported: missed lines in the class went from 24 to 25. That the new one is `:374` is by reading; it is the only added branch no test reaches |
| 881 + 32 = 913 tests | Supported; I counted 881 at HEAD and 913 in the working tree |
| Probe facts P-1 (a) to (c) | Supported by `I2-probe-lines.txt` and by the 2.9.1 classes |

### 8. What the next stories inherit

| Story | Still applies? | Re-check |
|-------|----------------|----------|
| U-077 | Yes. Its expected start blob of the port, `bbb2945f…`, is the present one, and `:32-33` did not move | Nothing in this class |
| U-081 | Yes. The two constants keep their text | The story's line numbers: `:49-55` is now `:56-62`; `:102` and `:110` are now `:110` and `:118` |
| U-083 | Yes. Its plan expects scheduler blob `bc397dda…`, the present one | The story's `:398-432` is now `:488-522` (the plan uses text anchors). Take R-1, R-3, R-4 and R-10 into account |
| U-082 | Yes. It does not touch the scheduler | Nothing |
| U-086 | No plan yet | Facts F-2 and F-3 and the opening quote old lines. F-2's "until story U-076" is over once this story closes |
| U-073 | Its hand-over text is in place | R-5, and the running-worker reading of R-1 |

Any edit to the scheduler before U-083 starts, including a test-driven one, breaks the blobs that U-083's plan checks. That is why I ask for no production change now.

## Checklists

**Integration.** New code is reachable from both callers. No signature, registry entry or constructor changed. No dead code. The capabilities inventory is present; every RETAINED row is at its cited line, and each removal cites a criterion.

**Runtime claims.** Four are declared.

| Claim | State |
|-------|-------|
| The boot path keeps a registered entry | Probe adequate |
| A failed `UPDATE` is repaired once, only with open gates | Probe adequate for the harness; the log says production's thread order is read only |
| The registration survives a real restart; an affected phone recovers | **UNVERIFIED**, escape hatch adequate (needs a device); AC-21 decides |
| A running regular backup is not stopped | **UNVERIFIED at run time**, read in the library; escape hatch weak (R-1) |

No probe wrote outside this repository's work folders, as far as the evidence shows.

## Not checked

- I ran no Gradle, test, device or network step. Test and coverage results are read from the evidence.
- The JUnit and JaCoCo XML, the pristine copies and the debug APKs are in the developer's work folder or `app/build`, which I did not read. The number of Gradle runs is the log's statement.
- `ui_find.py` and `workdb_rows.py` belong to the device check; I did not review their code.
- The WorkManager 2.12.0 test library is not in the cache.
- README lines (AC-16 (h)) are QA's.

## Phase Completion Report
---
story_id: "U-076"
phase: "review/code-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-076/review-code.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 5
errors: []
notes: "PASS WITH FINDINGS: 1 Medium, 4 Low, 8 Informational; no production change requested. The claim that a running regular backup is not stopped is read in the library, not tested (R-1), and the device check AC-21 is still open."
---
