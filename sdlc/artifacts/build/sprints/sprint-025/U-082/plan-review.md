---
artifact_type: plan-review
story_id: "U-082"
gate_id: "plan-review"
checkpoint: "plan-gate"
verdict: "PASS"
agent: "Solution Architect (separate reviewer instance)"
iteration: 2
reviewed_artifact: "sdlc/artifacts/build/sprints/sprint-025/U-082/plan.md (Amendment A2, blob dc40885df5738842c59e59c616ef051189a7c7e2)"
base_commit: "f1c0c52e"
blockers: 0
observations: 12   # 3 Should, 4 Could, 5 Observation
---

# Plan Review: U-082, Amendment A2 (second pass)

## Verdict: PASS

No blocker. The amendment changes no production edit, and every blob it states came out of my replay. The new test works and fails in bounded time without the lock.
Three findings should be taken before the build. Two concern claim C6, whose wording says more than its probe shows. That is the kind of gap that failed U-083's first code review. The third: the plan and the story do not yet carry ruling 172 and the new counts.

Ruling 172 (SC-6 accepted) is right on the facts: the 17 earlier tests run both backups on one thread, so they pass without the lock.

"Run" means I executed it in a scratch clone at `f1c0c52e` outside the repository, behind a guard, with a stand-in for `gradlew` where the script needs one. "Derived" and "read" mean I did not. No Gradle, project test, device or network was used.

## Blockers

None.

## Findings

| # | Severity | Place | Finding | Change |
|---|----------|-------|---------|--------|
| S-1 | **Should** | 3.2, F-3, lines 1086-1091 and 1096; R10, line 1811; skeleton, line 1941 | **The second writer's arrival is not verified.** `if (otherBackup.isAlive) "waits"` is true for a thread that waits for the lock and also for one that has not got there within two seconds. Such a late writer passes as "kept out by the lock". R10 says so; the log's "Limits" do not | Take the thread's state after the `join`: `write = when (otherBackup.state) { Thread.State.TERMINATED -> "has written"; Thread.State.BLOCKED -> "waits"; else -> "has not arrived" }`. No count and no word in `WHY` changes; the blob of F-3 (3.2 and `NEW` in T-1) and the blob of T-1 (3.3) do. Then correct R10: on a stalled machine the test fails instead of passing falsely. **If declined:** put R10's limit into "Limits" of the sixth claim |
| S-2 | **Should** | 10a, C6, line 1896; skeleton, lines 1937-1941; "Not claimed", line 1904 | **C6 is worded wider than its probe.** "No other backup can write between the second look and the seeding's write" is false when the look and the write each take the lock by themselves, and the probe still passes then (the plan's own S24). The checklist's fourth question asks whether the probe would fail if the claim were false; here it would not in that case. The limit is stated correctly, but beside the claim, not in it. The row also names I1 and M-F6 as proof that it can fail; both fail because there is no second look, not because of the lock | Word the claim as what is observed: "While the seeding looks for the marker a second time it holds the record's lock: another backup's write that starts then has to wait, and ends after the seeding." Add: "That the seeding's write is under the same hold is read (one `synchronized` block)." Name M-F13 alone as the failure that shows the lock |
| S-3 | **Should** | Plan: section 9, heading and SC-6 (lines 1813, 1824), Verdict (line 2051). Story file: lines 238, 245, 248 (**orchestrator**) | **Ruling 172 and the new counts are not in the texts the developer reads.** SC-6 still says "to be ruled before I0". The story's gate note is "binding on the developer in addition to the plan's text" and says 17 tests (15 fail first), 12 injections, 26 runs, "both in the work folder session 1 created". The plan says 18 (16), 13, 27, and the folder the brief names. SC-7 covers only the half-sentence on U-084 | Planner: mark SC-6 as ruled (172). Orchestrator: with SC-7's correction, a dated note in the story: ruling 172; 18 tests (16 red), 13 injections, 27 runs; the work folder is the brief's |
| C-1 | Could | 10.1, line 1871 | "If the work folder is lost before I4, make it and `$L` again" leaves out `$WORK/pristine`. I4's `cp $FE $PR "$WORK/pristine/"` then fails (run: exit 1) and no `pristine.sha256` is written. Visible, but the developer has to guess | "make it, `$L` and `$WORK/pristine` again" |
| C-2 | Could | D11, line 1791 | The repeat is named for an injection and for `tests`, not for `gate` (I0, I7), although D5 sends a gate failure to D11 | Add `gate <name>-r2`, evidence under the same name |
| C-3 | Could | 10a, line 1898 | AC-7 describes behaviour and has no entry; the plan argues that it is a count of calls. The argument holds, but a reviewer who audits the inventory against the criteria may read it otherwise. Test and injection exist already | Make it a seventh claim (`forwardRowsNotRead` ×2; I1; M-F10), or have the log repeat the sentence of line 1898 |
| C-4 | Could | 10a, C1, line 1891; skeleton, line 1914 | AC-1's last sentence (an SMS that becomes visible after the run that seeds is uploaded once) is tested by `failedSeedAtUpgrade`, but "the next run catches up" does not say it | Add half a sentence |
| O-1 | Observation | 4.0, `REG` | `BackupWorkerForegroundTest` and `BackupWorkerCancelledRunTest` also run whole backups through the fetch and are not in `REG`. Both are older than the plan and not named by AC-11. The gate at I7 runs them | None |
| O-2 | Observation | F-3; D6, D7, D10 | No fallback for the lock test, unlike U-083's probe. **Not a Should**, see section 7 | None |
| O-3 | Observation | 10.2 | U-084's `REG` (its plan, line 1949) does not match `UpgradeSeedLockTest` by any pattern. The planner's note is right | Orchestrator: add it in U-084's next amendment |
| O-4 | Observation | 10a, line 1904 | The undetected variant is a fault that matters: another backup could write the marker between two holds. No test can force it without a hook in the production code, which the story forbids. Reading settles it for this story; a later edit of the method needs the same reading | The code review reads the method |
| O-5 | Observation | L6, D6 | Whether the platform's cursor throws for a binary date stays open until I1, as in the first pass | None |

## 1. The new test and M-F13

**How the second writer arrives.** `WatchedPreferences` wraps the preferences of the backup under test and calls a hook after `contains(marker)` has its answer and before the app gets it. The hook acts once, at the first look after the seed query (`queried`, thread state `NEW`). It starts a thread with its own preferences object over the same store and gives it two seconds. The lock is static, so both objects share it.

| State of the code | Course (derived) | Result |
|-------------------|------------------|--------|
| Fixed | the hook runs inside `synchronized`; the thread is blocked; after the seeding it writes an empty list and ends | passes, about 2 s |
| Start | one look, before the query; the hook never acts | red: "not started, no second look" |
| M-F13 | the hook runs without the lock; the thread writes and ends | fails: "has written" |
| M-F6 | the look is gone, the lock stays | fails: "no second look" |

- **Too early is excluded:** the thread is started inside the look. **Too late is not:** S-1.
- **Every wait is bounded** (2 s, then 10 s; daemon thread). Without the lock the result is a failed assertion, not a hang. A false pass needs a two-second stall.
- **No deadlock:** the in-memory store has released its own lock before the hook runs. `queried` and `write` are used by the test's thread only.
- **The correct code cannot fail by slowness** as the test stands. With S-1 it can on a stalled machine; that is the safer error.
- **M-F13 is the right fault.** It removes exactly the outer `synchronized`; `seedSmsBackupRecord` keeps its own (diff read). `overlappingUpgradeSeeding_lateSmsUploaded` still passes under it, because the look is there, so the set is the lock test alone. M-F6 takes the look away and fails both.
- The red run's set agrees: 16 of 18.

## 2. Section 10a

- **C2, derived from the test.** `skipFails` stores three watermarks, a record and no marker, and compares all of them after Skip. MMS and call log hold newer rows, so a Skip that went on would show. The exception's text quotes an address and a message, so the privacy check can fail. The probe observes the claim.
- **C4, derived.** The fault stands at the second read of a window row, which is the second pass, and at the first read of a forward row. Both cursors are asked `isClosed`. M-F8 and M-F9 separate the two. The probe observes the claim.
- **C1, C3, C5:** the named tests assert what the rows say, but for C-4. C5's single thread is a true picture of the one order it claims.
- **Not claimed:** seven lines, as the skeleton says. No criterion requires one of them. The seed cursor's `finally` is unchanged (read).
- **Criteria read one by one:** AC-1 to AC-6 have entries, AC-7 is C-3, AC-8 to AC-15 and IC-1, IC-2 hold no runtime claim. The `NullPointerException` branch is covered by the existing `BackupItemsFetcherTest`.
- **Escape-hatch reasons:** none is planned, and I found no untrue reason in the plan.

## 3. The regression set

`AutoBackupOffRunTest` (whole backups and Skip) and `BackupWorkerRetryCapTest` (whole backups) run through the fetch: true. The other test classes added since `9a455b6b` start no backup of their own; `RestoreWorkerRetryCapTest` runs restores. The 16 classes hold 145 tests (counted), and 145 + 18 = 163. The injection runs use this story's two classes or U-070's five, never `REG`, so the set affects I3 only.

## 4. Consistency

- The counts 18, 16 and 2, 13 and 9, 27 as 4 and 23, and 995 agree in all sections. The older figures stand only in Amendment A1, SC-3 and S1 to S21, which are marked as history. The exception is the story file (S-3).
- Blobs stated twice are equal. The modes and arguments used in sections 4 and 10 exist in the tools.
- D12: an accepted download and a refusal are separate cases. D11 and "not conclusive" agree, because D10 excepts D11.
- The criterion map covers AC-1 to AC-15, IC-1 and IC-2.

## 5. Replay (run)

| Step | Result |
|------|--------|
| Tools from the plan's text | `1165f066…`, `7cde151f…`, `syntax-exit=0` |
| I0 checks without Gradle | nine `done`; no difference to `b39a3970`; `mismatches=0`; 977 |
| `files`; `apply 1`; `apply 2` | three test blobs; `d19d7acd…`, `59575cd3…`, `10f5afba…`; `mismatches=0` in `red`, `part1`, `fixed`; numstat `14 0`, `96 24`; CRLF kept |
| 13 + 9 injections, each restored | all 22 blobs as stated, checked with Git as well; sets of 2, 2, 2, 1, 2, 2, 2, 2, 2, 2, 6, 1, 1 and 23, 33, 3, 2, 3, 25, 1, 3, 1 |
| End figures | 995 tests; ten lines with `performQuery(` or `queryOrFail(` |
| Script with M-F13 and a stand-in `gradlew` | right failure: `detected`; none: `survived`; other reason, skipped test, lock-file error, status 429: `not conclusive`, the last with `refusal=YES`; `r2` after the lock-file error: `detected`. A line with `SandboxTestRunner.java:403` is no refusal. Files restored each time |

**No mismatch.**

## 6. The newer rules and the hand-over

- Present and consistent: no refresh and no verification write, the refusal check after every run, the brief's work folder (D16), the hooks (D15), the three verdicts, no APK hash.
- **Coverage.** The report in `app/build` shows `preferences` 449 of 547 and `DataTypePreferences` 96 of 109. E-7 adds two executable lines, the `synchronized` and the `return`, and AC-1's and AC-4's tests run both. So 451 of 549, or 446 in the low state. Derivable.
- **Hand-over.** What is written when, the first command for each stop, and the next id by `u82 next` leave no guess, except C-1. A stop between two safe points shows as a mismatch and is D8.

## 7. The first Robolectric run

1. `realBinaryNewestDate_skip` is the most likely to differ (O-5). If `getLong` does not throw, `assertThrows` fails, the reason does not match, and D6 stops the build and names L6.
2. The lock test comes second, with low risk: it uses library calls that existing tests use, and one new decorator.
3. The Truth wording comes third. D6 allows going on only when each failure states the planned reason in other words; that is narrow enough.

**A fallback for the lock test is not needed.** Removing the file would change `NEW`, `LOCK`, three expected sets and the counts, so it is an amendment in any case. D6, D7, D10 and D10a stop cleanly, and SC-6 says what the planner would then take out.

## 8. What the contract and depth gates would look at

- **Contracts:** none is touched. Production edits, preference keys, stored format and Skip's `Result.failure()` are as in the first pass, and `integration_contracts: []` stays right.
- **U-084's start blobs** `10f5afba…` and `59575cd3…` are this story's end blobs (run; its plan, lines 511, 513, 1641, 1643). Its edits keep the look and the write under one lock, and its new look comes before the query (read), so the lock test stays true.
- **Depth:** the decorator that opens the critical moment on purpose is the right technique. S-1 is what a specialist in concurrency tests would ask for.

## What I did not check

1. Anything with Gradle or on Robolectric, and the Kotlin and Java compile (the plan's S23, S33). F-3 was read against the fixtures and signatures it uses.
2. JaCoCo's line analysis (S25) and Truth's words (S22): taken from the plan.
3. The requirement and design corpus in full; the design is unchanged since the first pass.

## First pass

Iteration 1 (base `9a455b6b`, report committed at `f1c0c52e`): PASS.
0 blockers, 9 observations; all were answered in Amendment A1.
