---
artifact_type: plan-review
story_id: "U-086"
gate_id: "plan-review"
checkpoint: "plan-gate"
verdict: "PASS"
agent: "Solution Architect (separate reviewer instance)"
timestamp: "2026-12-24T17:08:15Z"
iteration: 2
reviewed_artifact: "sdlc/artifacts/build/sprints/sprint-025/U-086/plan.md (blob 99a3365c36e4ffd3a68c62186f58ff303c52fd2f, Amendment A1, working tree)"
base_commit: "f0c5c96a"
blockers: 0
observations: 3
---

# Plan Review: U-086 (iteration 2, on Amendment A1)

## Verdict: PASS

No Blocker, no Should, two Could, three observations. The Blocker of pass 1 is closed, and so are F-2 to F-8. I found no second error of its kind.

The amendment changes no production statement. The two new tests hold what they say, the expected sets that changed are right, and the replay matches in every blob. The two Could are a comment and a sentence of the plan; the build can start without them.

**How it was checked.**
- I compared the plan's two versions line by line (`git diff --no-index`), and read each changed passage in its place.
- In a new scratch clone at `f0c5c96a`, outside the repository, I wrote the tools and files from the amended plan, applied the three parts and all 29 injected states, and restored them.
- **Not done:** no Gradle, build, test, device or network. I did not repeat the planner's compilations (S3 to S5) or its model (S6). What I say about test results is derived by reading.

## Open points

| # | Severity | Where | Finding | Suggested correction |
|---|----------|-------|---------|----------------------|
| N-1 | Could | `LateVisibleSmsOverlapAndGuardsTest.kt`, the comment above the class (not touched by E-13) | It says "The two overlap tests run one fixed interleaving each, **on one thread**". The rewritten test now has its first backup on a thread of its own. The line above it, "upload each at most twice", is still true but weaker than the test. I missed this in pass 1 | Best left to story U-085, which receives this file as a start blob: add a line to section 10. Correcting it here would change that file's blob in section 3, in `FILES` of T-1, in section 10 and in the amendment's list, and T-1's own blob with it |
| N-2 | Could | 2.4, line 131 ("The screen closed during the wait"); R10, line 2771 | The text says the stale waiting state lasts "until the process ends or another backup or restore is started there". The row cannot start either: `onBackup()` takes the cancel branch while the state counts as running, and the Restore button is disabled. In practice only the end of the process clears it. The behaviour is not new: it is the same today with `BACKUP`, and is the story's limit 5 | Say "until the process ends; from the row nothing can be started meanwhile", and hand it to PO-P's story in these words. A change of text only, no blob |

**Observations** (nothing to do)

- **O-1.** The limits sentence in 4.0 (line 2444) names the plain backups of the overlap test as bounded by the six minutes only. The same holds for the plain `backup()` calls in the three tests run below the turn, and in every older test. They can wait only if a turn was lost before.
- **O-2.** `Gate.pass()` ends by itself after 120 s. This is longer than the test's own waits, on purpose, and it matters only if a bench is never closed.
- **O-3.** `manualBackupThatWaits_…` remains the test most likely to surprise at I1. An odd result there is a stop (D6), not an adjustment.

## 1. F-1, and a search for a second error of its kind

**Closed.** Both places of E-13 now start `BROADCAST_INTENT`, which the start rule does not ask about. I checked section 14.1 against the test text, the harness and the fetch:

| Test | Busy or inner run | Auto backup | Reaches its point? |
|------|-------------------|-------------|--------------------|
| Overlap, place (a) | `BROADCAST_INTENT` | off; not asked | Yes. The `MANUAL` run before it left a marker and a record, so the window query comes first, then the forward query with the hook. The hook clears itself, so the second run does not meet it |
| Overlap, place (b) | `BROADCAST_INTENT` | off; not asked | Yes. Two late SMS are waiting, so the login is reached |
| `overlappingUpgradeSeeding_…` | outer `MANUAL`, inner below the turn | not asked | Yes. The inner fetch seeds and writes the marker; it has nothing to upload |
| `otherBackupsUploadAndPrune_…` | outer `MANUAL`, two inner below the turn | not asked | Yes. The limit of 1 is read from the same preferences |
| `twoBackupsChooseAtOnce_…` | outer `MANUAL`, inner below the turn | not asked | Yes. The inner window query meets the second hook |
| `row_whileABackupWaits_…` | none | not asked | Nothing is held |
| `manualBackupThatWaits_…` | `REGULAR` | switched on before the bench starts it | Yes. One SMS, no watermark, so the upload is reached |
| `refusedLogin_theSecondAttemptIsInsideTheTurn` | `REGULAR` | switched on by `setUp` | Yes, in the upload after the second login |

Only two new tests stand outside `BackupsWaitTest`, both on the screen; the last row is my third choice. In `BackupsWaitTest`, `setUp` switches auto backup on, and the AC-6 tests switch it off only after the busy run is held.

## 2. F-2 to F-8

| Finding | Status |
|---------|--------|
| F-2 | Closed. `arrive` records the number of waiting lines of that type before the run starts; `situation()` needs one more |
| F-3 | Closed. The sentence in 4.0 is right, and the third runs of the overlap test stand inside `bounded` (see O-1) |
| F-4 | Closed by a test and by M-22 |
| F-5 | Closed in E-8's comment, 2.4 and the hand-over to PO-P's story (wording of the closed screen: N-2) |
| F-6 | Closed in C4, in the limits and in the introduction of section 9 |
| F-7 | Closed. All work is cancelled in a `finally` before the bench closes, and the bench waits before it takes the turn away |
| F-8 | Closed. The coordinates are typed in, and the wake key comes before the SMS |

## 3. The new tests, M-22, the new assertions, the bench

**`refusedLogin_theSecondAttemptIsInsideTheTurn`.** The first login throws before any upload, so the only upload the run reaches is the one after the token refresh. It is held there, and a second backup must wait, having read nothing. Derived results:

| State | What happens | Agrees with the tool |
|-------|--------------|----------------------|
| Start, M-1, M-3 | The second backup "has ended: success" beside the held one | yes |
| M-2 | The first attempt gave the lock back when its login was refused, and the second attempt has none. The second backup finds the lock free and ends with success | yes (a reason of its own in the tool) |
| M-4, M-5 | "has ended: success", "has ended: retry" | yes |
| M-13 | The run waits for itself and never reaches the gate: "the run has not reached the gate" | yes (ruling 185) |

**`switchedOffAndOnAgainDuringTheWait_theRunWorks`.** Red at the start, because nothing waits. With the change, the run reads the setting at its turn, finds it on, and uploads the new SMS.

**M-22** is the right fault: it remembers a switch-off through a preference listener. The listener is called at once, because the test changes the setting on the main thread. The run then ends with success without an upload, and this test fails for the stated reason. Nothing else fails: the two tests that end switched off return earlier, at the unchanged check and with its one line, and `BROADCAST_INTENT` and `MANUAL` are left out of the fault.

**The two added assertions** are sound.
- *No provider query after a cancel:* counted while the busy run still stands at its gate.
- *Attempt 10:* the cap applies only where a retry is asked for, so the run works.

Moving `setMaxItemsPerSync(1)` into the wait also makes that test show that the limit is read at the turn.

**`TurnBench.close()`.**
- *It cannot wait for ever.* Each of the five rounds waits at most 2 s, so 10 s in all, plus at most 10 s for each run before and after them.
- *It cannot take a later test's turn.* It ends before the next test of that JVM starts, and it joins its runs again after the last unlock.
- *After a failed test* the turn is free for the rest of the class. If it were not, the next bench would say so by name after 5 s.
- *Under M-13* the freed run gives the turn back once too often. That throws inside the run, which ends as failed, before `close()` returns.

**The whole-way test's `finally`** cancels before the gate opens. If the manual run is served all the same, it has the turn rightfully and ends within the bench's first round.

## 4. The two production files

**Comments only.** I extracted the embedded texts of both plan versions. Without comments, `BackupTurn.kt` is identical, and so is the new text of E-8 (`StatusPreference.java`). E-8's old text is unchanged. The other changed parts are E-13, F-2, F-3 and F-4, all tests. The new comment of `take` is true.

## 5. Replay

| Step | Result |
|------|--------|
| Three tools written from the plan | the blobs of 3.3; `bash -n` exit 0 |
| `text start`, `red`, `part1`, `fixed`, with `apply` 0, 1, 2 between them | every file at its stated blob; `mismatches=0` in all four modes; `numstat` as in section 3; ten ` M`, four `??` |
| 22 injections and 7 re-runs | all 29 at their stated blobs; restored; `mismatches=0` |

**No mismatch.** T-2 has the same blob as in pass 1, where I ran it with a stand-in for Gradle.

## 6. Consistency after the amendment

- **Counts agree everywhere:** 32 (20 and 12), 30 and 2 per class, red 21 of 77, 101 other classes with 972 tests, 1049, 22 and 7, 34 as 4 and 30. The old figures occur only where the amendment says "instead of", and in the history of the model.
- **Blobs.** In the injection table every blob prefix and every number of failing tests equals the tool's, checked by script. Old blobs stand only in the amendment's list "old → new".
- **Cover.** Checked by script: all 32 tests fail under at least one injection. M-22 is the only one that breaks what the "off and on again" test is there for.
- **Decision table and conventions** are unchanged in meaning. `check SUITE` after the end gate has its row (D5).
- **`diff` and `cmp`.** No command and no tool text calls either; every use is `git diff`.
- **Runtime claims.** Still twelve. The "only read" list has seven points, as the skeleton says.
- **Library claim added to L9.** The class files of WorkManager 2.9.1 agree: `Processor.stopWork` writes "Ignored stopWork … is in foreground".
- **No e-mail address, user name or profile path** in the plan.

## Pass 1 (iteration 1, blob `0478ca42…`)

**Verdict: FAIL.** One Blocker, no Should, seven Could, five observations.

| # | Severity | Subject | Now |
|---|----------|---------|-----|
| F-1 | Blocker | The rewritten overlap test began as `REGULAR` with auto backup off and never reached its gate | closed |
| F-2 | Could | A waiting line of an earlier run could be taken for this one's | closed |
| F-3 | Could | "A whole test ends after 60 s" was not exact | closed |
| F-4 | Could | No test for off and on again during the wait | closed |
| F-5 | Could | "Until the end of the run" is untrue after a rotation | closed |
| F-6 | Could | C4 claimed more than its probe shows | closed |
| F-7 | Could | Forced unlock against a rightful holder | closed |
| F-8 | Could | The device check's coordinates and wake key | closed |

What pass 1 found sound still stands, because no production statement changed: the lock and its place, every way out, the check after the wait, the screen, Rules 3, 4b, 8 and 9, Error Handling, and the search for a sixth nested backup. The nine rulings (ruling 184) are not contradicted. That AC-12's command needs no correction is now noted for QA in section 11 of the plan.

## Artifacts Consulted

| Artifact | Purpose |
|----------|---------|
| Plan U-086, both versions; story U-086 | The amendment against pass 1 |
| `expert-depth-check.md` of this story (front matter) | Its verdict; its findings as the amendment quotes them |
| CNTR-MODERNIZATION-004 v6, -005, -006; CR-020 | From pass 1, unchanged at HEAD |
| `BackupWorker.kt`, `BackupTurn.kt`, `StatusPreference.java`, `MainViewModel.kt`, `BackupItemsFetcher.java`, `Defaults.java`; callers of `startBackup` and `startRestore` | Sections 1, 3, 4; N-2 |
| `LateVisibleSmsFixtures.kt`, `RetryCapFixtures.kt`, `LateVisibleSmsOverlapAndGuardsTest.kt`, `SmsProviderFaultsTest.kt`, `SmsRecordOverlapTest.kt`, the three new test files | Sections 1 to 3; N-1 |
| WorkManager 2.9.1 (class files); `build.gradle` | L9, L15 |
