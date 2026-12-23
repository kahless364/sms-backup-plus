---
artifact_type: implementation-log
story_id: "U-076"
verdict: "PASS"
agent: "Developer"
timestamp: "2026-12-23T19:45:12Z"
files_changed: 2
files_created: 1
tests_added: 32
tests_passing: 32
---

# Implementation Log: U-076

Plan: `sdlc/artifacts/build/sprints/sprint-025/U-076/plan.md` (iteration 1 with Amendment A1).

## Summary

**I0 to I7 are complete. Nothing is committed.** The regular backup now has one registration path, shared by
`scheduleRegular()` and `scheduleBootup()`: `UPDATE` first, `CANCEL_AND_REENQUEUE` only when `UPDATE` fails, and nothing
registered under "Never". The 25 tests of changed behaviour were red before the fix and are green after it, the 7 guards
were green throughout, and all 9 failure injections were detected with exactly the derived failing sets. The device check
AC-21 has not been run; it is the orchestrator's.

Session 1 stopped after I2 because the plan's checker rejected four correct failures by type name. Ruling 168 corrected
one line of the checker, and session 2 continued from there.

| Step | State |
|------|-------|
| I0 start state, baseline gate | Done, as expected |
| I1 test file and probe | Done, both blobs equal the plan's |
| I2 probe, guards, red run | Run once (session 1); judged again with the corrected checker: `matches` |
| I3 fix and green run | Done: 73 of 73 pass |
| I4 pristine copies | Done |
| I5 failure injections | Done: 9 of 9 detected, each restored by hash |
| I6 final gate and checks | Done: 913 tests, 0 failures, every floor held |
| I7 log and hygiene | Done |

## I0: start state and baseline

- `START` = `ed66d4b4605d82fa89463165aa9f1fe02ec18f08` (closes U-072). `C0` = 881 `@Test` at that commit.
- S-1: U-070, U-075, U-074, U-071 and U-072 are `done`; U-077 is `in-progress`, not `done`. S-2 follows from S-1.
- S-3: no difference in `scheduler/` between `74b31759` and `START`. Blobs: scheduler
  `0194308cfcf9ff34effaf08c7990c087b0bedcbd`, port `17522557542ea87ffdec31505328741ba6e919bb`.
- S-4: `work-runtime-ktx:2.9.1`, `work-testing:2.9.1` (`app/build.gradle:155-156`).
- P-5: every anchor (W1 to W6, B1 to B4) occurs once at its `fd70325a` text.
- Toolchain, all as table 2.5 expects: Gradle 9.9.2, Kotlin 2.4.21, Robolectric 4.18.1, Mockito 5.24.0, Truth 1.4.5,
  JaCoCo 0.8.16, daemon JVM 25.
- Commits under `app/` since `PLAN_HEAD`, other than those of the five stories: U-080 (`818ebb06`) and U-079
  (`9d4e48bf`). Neither touches the scheduler, the boot path or their tests. Recorded, not a stop.
- `@Ignore`: `AppTest.java:13` and `AuthPreferencesTest.java:1079`, as the plan says.
- G0: `exit=0` in 147 s; `T0` = 881 tests, 0 failures, 0 errors, `S0` = 2 skipped.
- Coverage: scheduler 137/185 (74.1 %, floor 0.60); receiver 40/58 (69.0 %, floor 0.50; the plan's 39/58 was at
  `fd70325a`). The `floor=` that `jacoco_classes.py` prints is the measured ratio rounded down to a multiple of 0.05
  (corrected in session 2; session 1 called it a constant). It is not this package's floor in `app/build.gradle`.
- Start debug APK SHA-256: `bfeda8140111cbf9ba27966a6b7d938d892270b2673e5a31e576b494a73521c6` (kept in the story's work
  folder as `start-app-debug.apk`).
- PO-1 and PO-2: "no" (ruling 68; Record 26).

Evidence: `evidence/I0-*.txt`.

## I1: test file and probe

Blobs `d37fa56ca079a4d7a1a2acc84741d12453211208` (32 `@Test`) and `a2ecf0bc7aa06b6b05a34629babb7c0a567118fc` (6 `@Test`),
equal to the plan. Evidence: `evidence/I1-checks.txt`.

## I2: probe, guards and red run on the unchanged scheduler

One targeted run, 65 s, `exit=1` as expected (red tests), no compile error (N1 settled).
`RESULT id=RED new-cases=32 expected-fail=25 observed-fail=25 old=25/25 probe=6/6 mismatches=4 verdict=does-not-match`.

### What stopped the run

Four of the 25 expected failures are reported `FAIL-WRONG-REASON … type=Platform$ComparisonFailureWithFacts label=ok`:

- `inv1_regularAndBoot_sequence3_oneNonTerminalPeriodic` (T12)
- `fallback_autoBackupOffBeforeFallback_enqueuesNothing` (T13)
- `fallback_degradedBeforeFallback_enqueuesNothing` (T14)
- `fallback_neverBeforeFallback_enqueuesNothing` (T15)

Each fails at its expected label; only the type check rejects it. The XML type is
`com.google.common.truth.Platform$ComparisonFailureWithFacts`, a nested class of Truth 1.4.5 that extends
`org.junit.ComparisonFailure` (read with `javap`). `u076_sets.py:194` takes the text after the last dot,
`Platform$ComparisonFailureWithFacts`, and its list holds `ComparisonFailureWithFacts`.

So the failures are assertion failures, and D15's own condition ("neither Truth's nor JUnit's") is not met in substance.
Table 2.5 still sends a new type name to D15, and D14 stops on any other `does-not-match`. Both say stop.

**Suggested amendment (not applied, not run):** line 194 becomes
`type_ok = kind.replace("$", ".").rsplit(".", 1)[-1] in ASSERTION_TYPES`. The tool's blob would then be
`2341f1c460fa7b4f9267c5df568ec20fd5ca3c3f`. Without it the same false stop follows at least in M-2, M-3 and M-9, whose
expected failures include `hasSize` assertions, the form that failed here. The green run is not affected.

### Red run, test by test

| Tests | First failing assertion | Tool |
|-------|-------------------------|------|
| T1, T2, T3, T31 | "after scheduleBootup(): the entry is periodic" | as expected |
| T4 to T9 | "after the call: the entry is periodic" | as expected |
| T10, T11 | "that item is periodic" | as expected |
| T12 | "non-terminal REGULAR-tagged items" (0, not 1) | type name rejected |
| T13, T14, T15 | "the fallback ran and did not re-register (one line)" (0, not 1) | type name rejected |
| T16 to T23 | "returned job" (a job instead of `null`) | as expected |
| T32 | "the enqueues …" (`CANCEL_AND_REENQUEUE` missing) | as expected |
| T24 to T30 (guards) | none, all pass | as expected |

### Library facts (P-1 to P-4), confirmed at run time

| Point | Reading (`evidence/I2-probe-lines.txt`) |
|-------|------------------------------------------|
| P-1 (a), never run | Same id, generation 0 to 1, `lastEnqueueTime` and `periodCount` kept |
| P-1 (a), has run (`p1d`) | Same id, `periodCount` 1, next run unchanged, although the 60 s delay is stored |
| P-1 (b) | `UPDATE` over a one-time entry fails in `ENQUEUED`, `CANCELLED` and `SUCCEEDED` with `UnsupportedOperationException`, only through the `Operation`; `CANCEL_AND_REENQUEUE` replaces the entry |
| P-1 (c) | A cancelled periodic entry is replaced by the new request; an absent name is registered |
| P-2 | The result is complete when the call returns, and a direct-executor listener has run |
| P-3 | `SUCCEEDED` is reached, so AC-3 (c) is tested |
| P-4 | All accessors used by the assertions that ran exist |
| H-2 | A never-run registration's first run moves to `lastEnqueueTime` + 60 s; a later call without delay moves it back |

No probe `STOP` line failed (D11), no seed was missed (D12, D21), and N6 (T32's stand-in) works. Sources of the readings:
plan section 2.3. A `RUNNING` regular backup is not covered by a test (AC-5).

Evidence: `evidence/I2-red-cases.txt`, `I2-red-sets.txt`, `I2-red-messages.txt`, `I2-probe-lines.txt`. The JUnit XML of this
run is kept in the story's work folder, so a corrected tool can judge this same run without another Gradle run.

## Session 2: resume checks

2026-12-23T19:29:24Z, before any change: `HEAD` = `START`, no commit since, nothing staged; under `app` exactly the
probe and the new test file; both production files at their `START` blobs; test file, probe and all four tools at the
plan's blobs (`u076_sets.py` at `902c758904fe0046411b2de45b93aedec7f754cd`).

## Ruling 168 (orchestrator, 2026-12-23): the checker's type comparison

Quoted in full:

> "The red run of I2 failed exactly the 25 tests that section 5.2 names, each at its named assertion; the 7 guards passed; the probe passed 6 of 6. The plan's checker `u076_sets.py` nevertheless printed `verdict=does-not-match` with four `FAIL-WRONG-REASON` lines (T12 to T15), each with `label=ok`, because it reads the failure type's name as everything after the last dot: Truth 1.4.5 reports `com.google.common.truth.Platform$ComparisonFailureWithFacts`, a nested class, and the checker's list holds `ComparisonFailureWithFacts`. The orchestrator read the class in the Truth 1.4.5 jar: `Platform$ComparisonFailureWithFacts` extends `org.junit.ComparisonFailure`, and no top-level class `ComparisonFailureWithFacts` exists in that jar; `AssertionErrorWithFacts` extends `java.lang.AssertionError`. So the four failures are assertion failures of the type the plan means, and the checker's name comparison is wrong for a nested class. The checker is corrected in one line, line 194: `type_ok = kind.replace("$", ".").rsplit(".", 1)[-1] in ASSERTION_TYPES`. Nothing else in the tool changes; its blob afterwards is `2341f1c460fa7b4f9267c5df568ec20fd5ca3c3f` (`git hash-object --no-filters`); another blob is a stop. The first result is kept as evidence under the name `I2-red-sets-before-ruling-168.txt`; the corrected checker is run over the saved reports of the same run (no new Gradle run) and must print `verdict=matches` with 25 expected failures observed, all `FAIL-AS-EXPECTED`, and no other line changed against the first result except those four and the result line. If it prints anything else, that is row D14 or D15 as before: stop and report. The red evidence stays frozen: no test, no expectation and no label is changed. The label check (the assertion's message per test) is untouched and remains the check of the reason. The reviews and QA are asked to check this correction."

Applied:

- Tool blob before `902c758904fe0046411b2de45b93aedec7f754cd`, after `2341f1c460fa7b4f9267c5df568ec20fd5ca3c3f`.
- Corrected checker over the saved reports of the same run, no Gradle: `RESULT id=RED new-cases=32 expected-fail=25
  observed-fail=25 old=25/25 probe=6/6 mismatches=0 verdict=matches`; all 25 lines are `FAIL-AS-EXPECTED`.
- Changed against the first result: the lines of T12, T13, T14 and T15 (`FAIL-WRONG-REASON` to `FAIL-AS-EXPECTED`) and the
  result line. No other line changed.
- The `type=` field still prints `Platform$ComparisonFailureWithFacts`: the ruling does not change the print statement.

Evidence: `evidence/I2-red-sets-before-ruling-168.txt` (first result), `evidence/I2-red-sets.txt` (corrected).

## I3: the fix and the green run

- Step 0: the probe is deleted; `app` then showed only the new test file. D12 did not fire, so all 32 tests stay.
- The edits were applied by `u076_edits.py apply`: `apply-exit=0`, `fixed-exit=0`, `hunks-exit=0` (21 hunks, all in the
  places AC-15 allows, every changed port line a comment), `mutants-exit=0`.

| File | `--numstat` | Blob before | Blob after (= plan 3.1) |
|------|-------------|-------------|-------------------------|
| `WorkManagerScheduler.kt` | 134 added, 44 removed | `0194308cfcf9ff34effaf08c7990c087b0bedcbd` | `bc397dda565d19272bb8b651b9103a384bfb32be` |
| `BackupScheduler.java` | 21 added, 8 removed | `17522557542ea87ffdec31505328741ba6e919bb` | `bbb2945f5680ff5cb62c26b649907053cc46913a` |

- Green run: 61 s, `exit=0`, no compile error; 73 tests pass (32 new, 25 `WorkManagerSchedulerTest`, 1 `BootReceiverTest`, 15
  `BackupTriggerWorkerTest`). `RESULT id=GREEN new-cases=32 expected-fail=0 observed-fail=0 old=25/25 probe=-
  mismatches=0 verdict=matches`. N3 and N4 are settled by it.

Evidence: `evidence/I3-checks.txt`, `I3-green-cases.txt`, `I3-green-sets.txt`.

## I4: pristine copies

- `SW` `98f9921ecaa4f33d7b1d16e303a5f93327b59aa63f20c671a3f5f4be764e68ea`,
  `SB` `591807d2d60f2f829310e1e720c716d7845de27b70ac63203a8234a4f22d43b3`
- `HW` `bc397dda565d19272bb8b651b9103a384bfb32be`, `HB` `bbb2945f5680ff5cb62c26b649907053cc46913a`
- `PROD_DIFF` `100c1b6f54ac1052e72c8b4afa3ea0d786c7d171`

Evidence: `evidence/I4-pristine.txt`.

## I5: failure injections

One at a time, each with its write-ahead entry. Every failing set equals table 4.8, and all 25 `WorkManagerSchedulerTest`
cases passed under every injection.

| Id | Injection | Failing tests (observed = expected) | Restored (UTC) |
|----|-----------|-------------------------------------|----------------|
| M-1 | Boot path enqueues the one-time `REPLACE` request again | 12: T1, T2, T3, T7 to T10, T19 to T22, T31 | 19:32:38 |
| M-2 | The failed `UPDATE` is ignored | 10: T4 to T9, T13 to T15, T32 | 19:33:36 |
| M-3 | Boot path's first call uses `CANCEL_AND_REENQUEUE` | 5: T1, T7, T8, T9, T31 | 19:34:34 |
| M-4 | The "Never" block is removed | 8: T16 to T23 | 19:35:31 |
| M-5 | `<= 0` becomes `< 0` | 2: T17, T20 | 19:36:27 |
| M-6 | "Never" does not cancel `REGULAR` | 4: T18, T21, T22, T23 | 19:37:22 |
| M-7 | The fallback skips its gate re-check | 3: T13, T14, T15 | 19:38:18 |
| M-8 | The boot delay is dropped | 2: T2, T3 | 19:39:19 |
| M-9 | A failed fallback is not logged | 1: T32 | 19:40:17 |

After each restore, and again before the final gate, both files were at `SW SB` and the diff at `PROD_DIFF`. T11, T12
and the guards are detected by no injection, as plan 5.1 states; for T11 and T12 the red run is the detection.

Evidence: `evidence/mutation-log.md`, `evidence/mutations/`.

## I6: final gate and final checks

- G-F: `exit=0` in 121 s; 913 tests (`T0` 881 + 32), 0 failures, 0 errors, 2 skipped (= `S0`).
- Count (AC-19): `C0` 881, now 913 in the working tree with `--untracked`. The difference is this story's 32 tests (T1 to
  T32 of plan 5.1, listed by name in `evidence/I3-green-cases.txt`). No other story's test landed in between.
- Coverage: scheduler 137/185 (74.1 %) to **170/219 (77.6 %)**, floor 0.60; receiver 40/58, unchanged, floor 0.50. Every
  floor of `app/build.gradle` held and none was changed. The one added line without coverage is
  `WorkManagerScheduler.kt:374`, the last `catch` branch, as the plan predicted.
- The package `service` moved from 1152/1316 to 1154/1318. The two lines are the test helper `SucceedingSeedWorker`: the
  report's filter leaves out class names containing `Test`, and this name has none (other test helpers are counted the
  same way). No production line of that package changed. The known coverage flicker did not appear.
- AC-15: `app/src/main` differs in exactly the two scheduler files; `must-be-empty-exit=0`; AC-14:
  `tracked-tests-unchanged-exit=0`.
- AC-5: `OneTimeWorkRequest` only at `:154`, `:399`, `:440`, `:475` (incoming, immediate, manual, restore).
- IC-1: the production callers are still `App.java:377` and `BootReceiver.java:33` only. IC-2: no `"BOOT"` literal
  (`boot-literal-exit=1`).
- The two `@Ignore` lines are those of I0. The probe is absent.

Evidence: `evidence/I6-*.txt`.

## I7: hygiene

`sanitize.py` accepted every file in `evidence/` and `evidence/mutations/`; the search for mail addresses in this workspace
printed nothing (`mail-exit=1`).

## Items for the story's Implementation Notes

The developer did not edit the story file (it is not in the commit list of plan 4.9). For the orchestrator to copy:

- Start `ed66d4b4`; S-1 to S-4 met (I0). P-1 to P-4 settled with no stop condition met (I2 table); P-5: every anchor was at
  its `fd70325a` text.
- Red at Start for AC-1 to AC-4 and AC-8 to AC-10: `evidence/I2-red-sets.txt`, `I2-red-messages.txt`.
- AC-3 (c), the `SUCCEEDED` seed: tested (T6, T9).
- AC-6: proved by three tests with consecutive stubs (T13 to T15), red at Start and under M-2 and M-7.
- Counts: 881 at Start, 913 at the end (working tree). PO-1 and PO-2: "no".
- A `RUNNING` regular backup is not covered by a test (AC-5).

## Files Modified

- `app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt`: the one registration path, the "Never"
  rule, the fallback and its two listeners, five comment places, three imports.
- `app/src/main/java/com/zegoggles/smssync/scheduler/BackupScheduler.java`: javadoc only (contract version,
  `scheduleRegular`, `scheduleContentTrigger`, `scheduleBootup`).

## Files Created

- `app/src/test/java/com/zegoggles/smssync/service/WorkManagerSchedulerRegularBootTest.kt`: the 32 new tests.
- `evidence/` and this log. The probe `U076LibraryProbeTest.kt` existed only between I1 and I3 step 0.

Evidence beyond the list of plan 4.9: `evidence/I2-red-sets-before-ruling-168.txt`.

## Test Results

| Run | Tests | Passed | Failed | Skipped |
|-----|-------|--------|--------|---------|
| I0 gate | 881 | 879 | 0 | 2 |
| I2 red run | 63 | 38 | 25 (the expected red set) | 0 |
| I3 green run | 73 | 73 | 0 | 0 |
| I5, nine injections | 57 each | as table I5 | as table I5 | 0 |
| I6 final gate | 913 | 911 | 0 | 2 |

13 Gradle runs in all, as planned (session 1: 2, session 2: 11), plus session 1's `./gradlew --version`. None was repeated.
No repository refusal and no dependency-verification failure occurred, and the lock-file rule was not used.

## Regression Results

No existing test was edited, and every one passes in the final gate. No floor, dependency, build file or lint file changed.

## Contract Adherence

**CNTR-MODERNIZATION-004.** The plan cites v4; the file is at v5 (CR-018), whose changes to these clauses only add
conditions. Contract lines are those of the v5 file; code lines are `WorkManagerScheduler.kt` unless named.

| Contract item | Code | Shown by |
|---------------|------|----------|
| `scheduleRegular()` block (`:66-76`) | `:185-195`, `:285-322` | T4 to T6, T16 to T18, T24, T25 |
| `scheduleBootup()` block (`:81-91`) | `:263-274`, `:285-322` | T1 to T3, T7 to T9, T19 to T22, T27 to T31 |
| No `BOOT` unique name (`:176-177`, `:197`) | `:311`, `:349` (`REGULAR` only) | T10 to T12; IC-2 search |
| `REGULAR` row (`:188`): interval, network, backoff, tag, delay, policy | `:294`, `:301`, `:302`, `:303`, `:304-306`, `:312` | T2, T3, T24, T25 |
| `initialDelaySecs`, boot (`:218-220`) | `:273`, `:304-306` | T2, T3; M-8 |
| `ExistingPolicy` note (`:238-241`) and INV-1 (`:297`) | `UPDATE` `:312`; `CANCEL_AND_REENQUEUE` `:350`, only from the failure listener `:334-355` | T1, T4 to T15; M-1 to M-3 |
| Rule 4 (`:342`) | `:264-273`, `:334-355` | T1 to T13, T19 to T22, T27 to T31 |
| Rule 4a (`:343`) | `:287-292`; the degraded gate is first at `:186`, `:264` | T16 to T25, T28 |
| Regular example (`:424-438`) | `:287-315` | T2, T4, T16 |
| Rule 1: no scheduler type in the port | `BackupScheduler.java:72`, `:105`, signatures unchanged | IC-1 |

No deviation. All three clauses of K-1 (`:312`) are met by the code and the tests, so X-1 can be applied when the story
closes; the device check is still open. Two notes for that step: K-1 is now at `:312`, and the sentence that ruling 88
deletes with X-1 is now at `:197` and reads "Code not yet at v5".
`BackupScheduler.java:36` says v4 until the story that brings v5 updates it (plan section 10 item 13).

## Integration path

`BootReceiver.java:33` calls `scheduleBootup()`, and `App.java:377` calls `scheduleRegular()`. Both reach `registerRegular`
(`:285`); its listener is `onRegularUpdateResult` (`:334`), whose own enqueue is watched by `logFailedReRegistration`
(`:362`). There is no new registry entry, constructor parameter or signature.

## Capabilities Inventory

`WorkManagerScheduler.kt`, the two rewritten methods:

| Capability before | Result |
|-------------------|--------|
| `scheduleRegular`: degraded gate, first, `null`, warning | RETAINED `:186-189` |
| `scheduleRegular`: auto backup off, `null`, cancels nothing | RETAINED `:190-193` |
| `scheduleRegular`: interval floor of 900 s for positive values | RETAINED `:294` |
| `scheduleRegular`: -1 and 0 raised to 900 s | INTENTIONALLY REMOVED (AC-8, Rule 4a) |
| Periodic request: network, backoff, tag | RETAINED `:301-303` |
| `UPDATE` under `REGULAR` | RETAINED `:310-314` |
| `scheduleRegular`: returned job name and text | RETAINED `:321` |
| `scheduleBootup`: degraded gate, first, `null`, warning | RETAINED `:264-267` |
| `scheduleBootup`: auto backup off, `cancelAll()`, `null` | RETAINED `:268-272` |
| `scheduleBootup`: one-time request with `REPLACE` | INTENTIONALLY REMOVED (AC-1, AC-5, Rule 4) |
| `scheduleBootup`: 60 s delay | RETAINED `:273`, `:305`, as the first-run delay of the periodic work |
| `scheduleBootup`: job text `WorkManagerScheduler:bootup @ 60s` | INTENTIONALLY REMOVED (it named the one-time entry; AC-5). `BootReceiver` ignores the returned job |
| Log texts "enqueued REGULAR with interval=" and "enqueued bootup REGULAR" | INTENTIONALLY REMOVED (story Terms fix the new prefixes). No code parses them; plan section 10 item 4 lists the documents that search for them |

Every other method is unchanged (AC-15, `hunks-exit=0`). `BackupScheduler.java`: signatures unchanged, `:32-33` untouched.
No REGRESSION.

## Runtime Claims

- **Claim:** After the boot path runs over a registered regular backup, the same periodic entry remains, and a registration
  that has run keeps its next run time.
  - **Class:** crash/interrupt resilience
  - **Probe design:** T1 and T31 call `scheduleBootup()` over an entry in WorkManager 2.9.1's own database, in the
    Robolectric harness. T31's entry was driven through a real first run by the test driver. They fail on the old scheduler
    and under M-1 and M-3. The process does not restart between the two calls; that part is the next claim.
  - **Probe command + raw output:** `./gradlew --console=plain :app:testDebugUnitTest --tests "<class>"` for the four classes of
    I3, then `u076_sets.py <results> GREEN`:
    `RESULT id=GREEN new-cases=32 expected-fail=0 observed-fail=0 old=25/25 probe=- mismatches=0 verdict=matches`
- **Claim:** The registration survives a real restart of the phone, and a phone in the BUG-027 state recovers on update.
  - **Class:** crash/interrupt resilience
  - **Escape-hatch justification:** UNVERIFIED. It needs an Android device or emulator that restarts; the story gives every
    device step to the orchestrator (AC-21 (i), (ii)), and this session was not allowed to run `adb`. The narrower part that
    needs no device is the claim above.
- **Claim:** `UPDATE` does not stop a regular backup that is running.
  - **Class:** concurrency/races
  - **Escape-hatch justification:** UNVERIFIED at run time. It rests on the plan's reading of the 2.9.1 bytecode (L3). The
    harness cannot hold `BackupWorker` in `RUNNING`, because its test transport throws (L19), and AC-5 accepts the reading. A
    probe with a blocking stand-in worker was not tried: it is not in the plan, and this session could add no test.
- **Claim:** A failed `UPDATE` is repaired by the listener before the scheduler call returns (in the harness), once, and
  only while the three gates are open.
  - **Class:** concurrency/races
  - **Probe design:** T4 to T9 (repair), T13 to T15 (a gate closes between the two reads), T32 (the repair itself fails; no
    loop). M-2, M-7 and M-9 falsify each part. The harness runs WorkManager's tasks on the calling thread, so this does not
    show production's thread order; that is read only (L22), and the race of plan 2.4 item 9 stays open (R4).
  - **Probe command + raw output:** as the first claim. The falsifying runs:
    `RESULT id=M-2 ... expected-fail=10 observed-fail=10 ... verdict=matches`,
    `RESULT id=M-7 ... expected-fail=3 observed-fail=3 ... verdict=matches`,
    `RESULT id=M-9 ... expected-fail=1 observed-fail=1 ... verdict=matches` (full lines in `evidence/mutations/`).

## Limitations

Those of plan 8.5 stand. Confirmed at run time: a registration that has not run yet gets its first run moved by the boot
call (H-2, probe `p1a`), and one that has run keeps it (T31, `p1d`). The rest are read, not tested: a running one-time backup
stopped once by the repair after an upgrade (SC-4), a healthy entry replaced after an error inside WorkManager, the attempt
count that survives a restart (BUG-030), and the race R4.

## Hand-off for the device check (AC-21)

- Fixed debug APK: `app/build/outputs/apk/debug/app-debug.apk`, SHA-256 (`FIXED_APK_SHA`)
  `f64e77e3d9e6de4008669a598bc9f5a3067f75dadff1a9d95c38b134bc321634`. The next Gradle build may overwrite it.
- Start debug APK: `start-app-debug.apk` in the story's work folder, SHA-256 (`START_APK_SHA`)
  `bfeda8140111cbf9ba27966a6b7d938d892270b2673e5a31e576b494a73521c6`.
- Run plan section 9 in the order (i), (ii), (iv) optional, (iii).

## Hand-over block

- Session 1 ended 2026-12-23T19:26:48Z after I2; session 2 ended 2026-12-23T19:45:12Z (last clean check) after I7.
- All developer steps are finished; no next developer step. Every injection is restored.
- `START` `ed66d4b4605d82fa89463165aa9f1fe02ec18f08`; `C0` 881; `T0` 881; `S0` 2; `SW SB`, `HW HB`, `PROD_DIFF` as in I4.
- Files for the commit: plan 4.9, plus `evidence/I2-red-sets-before-ruling-168.txt`.
- The framework's hook changed `updated_at` and `current_build_phase` in the story file; those are not this session's changes.

## Phase Completion Report
---
story_id: "U-076"
phase: "implementation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-076/implementation-log.md"
story_status: "in-progress"
current_build_phase: "implementation"
files_changed:
  - "app/src/main/java/com/zegoggles/smssync/scheduler/WorkManagerScheduler.kt"
  - "app/src/main/java/com/zegoggles/smssync/scheduler/BackupScheduler.java"
  - "app/src/test/java/com/zegoggles/smssync/service/WorkManagerSchedulerRegularBootTest.kt"
tests_run: 913
tests_passed: 911
errors: []
---
