---
artifact_type: plan-review
story_id: "U-083"
gate_id: "plan-review"
checkpoint: "plan-gate"
verdict: "PASS"
agent: "Solution Architect (separate reviewer instance)"
timestamp: "2026-12-23T03:52:00Z"
iteration: 1
reviewed_artifact: "sdlc/artifacts/build/sprints/sprint-025/U-083/plan.md"
base_commit: "6df7393f"
blockers: 0
observations: 5
---

# Plan Review: U-083 (plan iteration 1)

## Verdict: PASS

A developer who follows the plan literally gets the intended result. I found no step that can pass falsely, cannot run as written, or
damages the repository. There are no blockers. Of the five observations, O-1 concerns the orchestrator's device step and is worth a one-line
correction before that step runs; none needs a plan change before the build.

Reviewed: `plan.md`, 1969 lines, SHA-256 starting `86dbd299120381fd`. Code was read at `6df7393f` through git only. HEAD moved to `df94dd41`
during the review; `app`, `k9mail-vendored`, `gradle` and `build.gradle` have no committed change between the two.

**How it was checked.** A shared scratch clone outside the repository, with a folder guard in every script that writes; WorkManager and
work-testing 2.9.1 unpacked from the local cache and read with `javap`; stand-ins for Gradle and `adb`. The Gradle stand-in did not use the plan's failing
sets: it derives them from the production text on disk with my own model of the operation, the worker's rule and `App`.

## Blockers

None.

## Observations

| # | Where | What happens | Suggested correction |
|---|-------|--------------|----------------------|
| O-1 | 9a, step 3 ("not run: no trigger … go to step 6") | Step 6 begins with `tap "Auto backup"`, which is right only after step 5. On the route from step 3 auto backup is still **on**, so that tap switches it **off**. The app is also at the home screen after step 2, so the first tap finds nothing until the app is opened. Not a false pass: step 6 requires one live `REGULAR` and trigger entry and is "not complete until both settings are back". | On the route from step 3: open the app and leave out the first tap of step 6; put back only the incoming schedule. Before any tap on "Auto backup", decide from the last database reading whether it is on |
| O-2 | 9a, step 5 | The block goes on after `NOT TAPPED: Auto backup`. The entry is then still `ENQUEUED`, which the step lists as **Fail**, although nothing was switched. It can cause only a false failure. | Read the tap line first: `NOT TAPPED` means repeat or "not run", and the Pass/Fail lines apply only after `tapped: Auto backup` |
| O-3 | 9a, `db`; section 10, S14 | `agree=yes` does not by itself exclude a short copy: with both copies ten bytes below the listed size I got `size-ok=0` and `agree=yes`. The plan's rule asks for both values, so the reading is rejected. | None needed; read `size-ok` as well as `agree` |
| O-4 | I3, recovery note | The LF form (`git cat-file blob`) gives the right blob but `clean=NO` when the pristine copies are CRLF, as on this machine. The `--filters` form gives `clean=yes`. A false stop at most. | Use the `--filters` form here |
| O-5 | 2.2, Q2 | An `INCOMING` entry that the trigger enqueues after the reading stays registered for up to its delay (one hour) and then ends at once. If auto backup is switched on again before that, it runs as an ordinary incoming backup. Both are harmless; the second is not stated. | None |

## What was checked, by item

**1. Start tree and edits.** HEAD's files plus the edits and files of U-076, U-077 and U-081 gave every predicted blob, among them the five start blobs of
section 1.1. The tool's blob is `8412e19a…`. `files` and `apply` gave each old text once and every end blob of section 3; the numstat is `5 2`, `15 2`,
`42 3`, `9 0`; the three removed scheduler lines are comments. No body outside the allowed ones changes.

**2. The operation.**
- `getWorkInfosForUniqueWork` exists in 2.9.1, runs on the serial task executor and returns a future. `cancelWorkById` and `cancelUniqueWork` go to the
  same executor in the order of the calls. `cancelWorkById` cancels the entry and its dependents, never its prerequisites, so S7's running entry is safe.
- The listener calls `get()` only on a completed future. A failed query completes the future with the exception, which `failureOf` handles.
- Leftover periodic work: `resetPeriodicAndResolve` sets `ENQUEUED`, attempt 0, period count + 1, so each later period starts. In the predicted `doWork` the
  check comes after `inferBackupType()` and the foreground request, which automatic types skip, and before the `starting` line, the transport factory and any query. It returns
  `Result.success()` with one INFO line. It stands outside the `try`, so neither U-081's `retryOrGiveUp` nor U-074's `rethrowIfCancelled` is reached.

**3. The races.**

| Case | Finding |
|------|---------|
| Read as waiting, starts before its cancel | Right. The reading is posted after the setting is stored, so that run reads "off" and does nothing, cancelled or not |
| Read as running, waits a moment later | Right. Nobody cancels it; its next start ends at once |
| Trigger enqueues `INCOMING` after the reading; U-076's late repair | Right. Both use the names `INCOMING` and `REGULAR`, which the start check covers |
| Off and on at once | Right. A late cancel holds the old id; an `UPDATE` on a `CANCELLED` entry deletes it and inserts the new request |
| A running backup cut off after a partial upload | Not possible by the switch-off. Switching **on** again still does it to a running `REGULAR` (SC-3, accepted). The state is then consistent: append and the one commit of watermark and look-back record have no suspension point between them, and the cancellation follows U-074's path |
| Automatic work under a name the operation does not read | None: only `INCOMING` and `REGULAR` carry automatic backups |
| Event handled before the setting is stored | Cannot happen on this path: the listener posts the event with `handler.post`, and the preference stores its value when the listener returns, on the same thread. If it did, `App` would see "on" and register again; every start would still end at once, and device step 5 would show the live entries |

**4. The two probes.**
- *Holding a run:* plausible. The harness replaces the default task executor with a synchronous one and keeps the configured worker executor. `Worker.startWork`
  hands `doWork` to that executor, and `RUNNING` is written before it. If the harness ran the worker on the test thread instead, the call would wait 60 seconds and the entry would be `SUCCEEDED`, so
  the precondition `RUNNING, worker stopped: false` would fail. An early release or an early end fails the same precondition. S5 and S6 therefore cannot pass for the wrong reason.
- *`App`'s handler:* plausible. `App.onCreate` uses the injected `preferences` without a null check in every Robolectric test, so injection runs. The collector is on
  `Dispatchers.Main.immediate`, no test calls `setMain`, and the field is package-private.
- *Row D6* fires on the right observation: the tool requires `CANCELLED, worker stopped: true` in S5's message and `cancelAll` in A1's.

**5. Tests and injections.** My sets equal the plan's for the red run (10), the run without the set-up line (2), the green run (0) and M-A1 to M-A15. For M-A16 I checked that the text is
U-081's M-R13 and took the set from that plan; for M-A17 I derived the two failures and their first messages from the test. 24 of the 25 tests fail under an injection; S8 fails under none, which AC-13 allows.
Only `BackupWorkerForegroundTest` runs a worker tagged `INCOMING` or `REGULAR`; its edit is one line in `setUp`. U-076's nine injections each find their text once
on the end tree, and none anchors in a changed line.

**6. Tool and protocol.** `text start`: 0 mismatches on the start tree, 14 in an empty folder. A second `files` or `apply` is refused and writes nothing. A missing class gives "DOES NOT MATCH". All 17 injections and one
repeat ended `clean=yes`: `due=18 applied=18 restored=18 detected=17`, with the four end blobs afterwards. The wrong-file restore did not come back: injections in `App.java`, the
scheduler and the worker in turn each restored their own file. A damaged file, a deleted file, a stray file and a missing pristine copy each gave `clean=NO`, and `inj` refused to start (tried with the damaged file and the missing copy). A deliberately wrong expected set gave
`not conclusive`, restored. Old results are deleted before each run.

**7. Device step.** The timing is achievable: with the "1 h" setting the backup waits an hour, not 60 seconds, and a missed trigger is recorded as "not run". A second trigger that replaces the entry removes the noted id, which is "not conclusive". Marks, times
and process ids are taken before each action; no wait is above 450 s; `MSYS_NO_PATHCONV=1` stands only on `adb` commands with a device path; other emulators get only the name query. `db`, `log`, `n`, `ui` and `tap` gave the
right answers on right and wrong inputs. The labels and the value 3600 exist in the resources. See O-1 to O-3.

**8. Close-out.** On my end tree the searches of 8.2 give 4 lines, 1, the four operations, 1 and 11; on the start tree 0, 0, three operations, 0 and 10. The
contract lists 4 open items today, so X-5b waits as the plan says.

**9. Standing rows.** Present and right: D3 (idle daemon), D11 (accepted download, verification failure, HTTP 429), D12 (one repeat, with counts that allow for it), D5
(coverage of the production files). Every Gradle call writes its own `exit=` line, block 4.0 unsets `MSYS_NO_PATHCONV`, and no forbidden program is called.

**10. Self-test table.** Repeated: S1 to S5, S7 to S9, S12 to S16; S6 for a missing class and a wrong set (not for "another reason" or a missing result folder); S11 except the evidence filters of I0 step 3. S10 was done with an independent model, S17 for the classes named above. All agree with
the plan, apart from the `agree` value in O-3, where my short copy differed from the plan's. The counts 928 and 953 are confirmed.

## Not checked

- Nothing was compiled and no real Gradle, test, emulator or device command ran. That the Kotlin and Java compile rests on reading and on precedents in the tree.
- The start state after U-072, which has no plan yet, and the final library versions of U-071.
- The set of M-A16 beyond U-081's reviewed plan; the coverage figures.
- `TwoStatePreference.onClick` was not opened; the order "listener, then store" is taken from the story's reading.
- `sdk_dir.py`, and the real screens and scroll positions.
- WorkManager 2.12.0 (story U-073).
