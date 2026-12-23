---
artifact_type: implementation-log
story_id: "U-078"
verdict: "PASS"
agent: "Developer"
timestamp: "2026-12-23T21:08:00Z"
files_changed: 26
files_created: 0
tests_added: 0
tests_passing: 907
---

# Implementation Log: U-078

Plan: `sdlc/artifacts/build/sprints/sprint-025/U-078/plan.md` (iteration 1 with Amendments A1 and A2).

## Summary

**I0 to I2 are complete. Nothing is committed.** The help text of "Incoming schedule" and the README answer have the owner's
wording, and the 24 translations of the old help text are deleted. The plan's tool made all 26 edits. The final gate has 909
tests and 0 failures, lint is green with the same 51 baseline entries, and both APKs hold the new text in the default
configuration only. The device check (AC-10) has not been run; it is the orchestrator's.

No test was added, changed or deleted. No code, manifest, build, lint or verification file was changed.

| Step | State |
|------|-------|
| I0 old-text check and baseline | Done; rows D4 and D6 recorded, neither a stop |
| I1 the 26 edits | Done; every blob, numstat and hunk is the plan's |
| I2 gate, lint, APKs, final checks | Done; every check as expected |

## I0: Start State and Baseline

| Item | Read | Plan |
|------|------|------|
| `START` | `f5318efca61e710c2c7b8fb23ed64e5434e5b6ed`; descendant of `30e47603` | the commit that closes U-077 |
| Tool blob | `84e23b34dd3ed21d2a1789a214847ac888460722` | equal |
| Six earlier stories | all `done` | `done` |
| Commits on the README, the resources or `app/lint.xml` since `30e47603` | none | none |
| `git status` on the checked paths | empty | empty |
| `start` | 26 files, 24 locales, `mismatches=0`, exit 0, no `NOTE` | equal |
| The two searches (AC-3) | the hits of plan 3.4; no new one | equal |
| Test hits on the text or the string's name | none (exit 1) | none |
| Baseline entries in a `strings.xml` | **18**, all `UnusedResources`; none names this string | 0, "U-072 may change it" (row D6) |
| `C0` (at `START`) | 909 | recorded only |
| Gate | `exit=0`, 1 min 1 s | `exit=0` |
| `T0`, `S0` | 909 tests, 0 failures, 0 errors, 2 skipped | `S0` at most 2 |
| `:app:lintDebug` | `exit=0`, 35 s; no new issue, 51 filtered by the baseline | `exit=0` |

## Claim Table (AC-5), Re-read at `START`

`S` is `WorkManagerScheduler.kt`, `T` is `BackupTriggerWorker.kt`. The search gave 23 lines; the plan had 24. U-076 moved the
regular and the boot backup into one function, `registerRegular`, so `networkConstraints(BackupType.REGULAR)` is there once
and serves both. The claim is unchanged (row D4: new lines recorded).

| Claim | Source at `START` | True |
|-------|-------------------|------|
| (a) Waits N minutes after an SMS | `S:157`, called by `T:68`; `arrays.xml:92-106`; `Defaults.java:15` | yes |
| (b) Notices new messages at most about once every 15 minutes, so up to about 15 minutes later | `S:125`, `S:218`, `S:225-232`; the device times in plan 1a | yes; for 30 minutes and 1 hour together with (b2) |
| (b2) With 30 minutes or 1 hour, a further message noticed during the wait starts the wait again | `T:68`; `S:154-162` (`REPLACE`, full delay); values 60, 180, 1800, 3600, -1 (`arrays.xml:100-106`) | yes |
| (c) Android can hold the work for longer | the records cited in the plan; not read again | yes |
| (d) Opening the app lets a held backup run | the records cited in the plan; not read again | yes, for held work |
| (e) "Backup" backs up at once | `strings.xml:11`; `MainViewModel.kt:143`; `S:431-447` (`Constraints.NONE` at `S:441`, no delay) | yes |
| (f) With "Require Wifi" on, a scheduled backup also waits for Wi-Fi | `networkConstraints` `S:553-563` (`UNMETERED` at `S:558`); incoming `S:155`; regular (`S:194`) and boot (`S:273`) through `registerRegular`, `S:301`; label `strings.xml:172` | yes, for all three |
| (g) Not claimed: regular schedule as a fallback, a notification, an exemption, a restart with 1 or 3 minutes | the two new texts | correct, none is in the text |

## I1: The Edits

`apply`: `edited 26`, `mismatches=0`, exit 0. `end`: 227 used ids, `missing 0`, `mismatches=0`, exit 0. No `NOTE`.

| Files | Numstat | Hunk |
|-------|---------|------|
| `README.md` | `12	4` | `@@ -308,4 +308,12 @@` |
| `app/src/main/res/values/strings.xml` | `1	1` | `@@ -170 +170 @@` |
| 24 files `app/src/main/res/values-*/strings.xml` | `0	1` each | the string's line |

Line endings are as before in all 26 files (`git ls-files --eol`), and `values-zh-rTW/strings.xml` keeps its byte-order mark.

## I2: End

| Item | Read | Expected |
|------|------|----------|
| Gate | `exit=0`, 1 min 13 s | `exit=0` |
| Tests | 909, 0 failures, 0 errors, 2 skipped | `T0`, `S0` |
| `:app:lintDebug` | `exit=0`, 31 s; no new issue, 51 filtered; no "not found" line; the XML report equals I0's | `exit=0` |
| Debug APK | help text in 1 configuration (`default`), title in 25, `mismatches=0` | equal |
| Release APK | the same | equal |
| Final checks | `end-exit=0`; 26 files, all modified only; must-not-change list empty; 2 lines for the string; the four search hits of plan 3.4; no commit since `START` | equal |
| Count over the working tree (`git grep --untracked`) | 909 = `C0` | `C0` |

SHA-256: debug `4983db38e0a473bcf883c22c57eb25b8cfed4759150c5d0f14e2f03398796100`,
release `0d0e3593df31a1dbbe25edaf867088605e2e7831865ef4a914de8eb09178dc62`.

**Search outputs (AC-3).** At `START`: `CHANGES:21`; `README.md:308`, `:309`, `:311`; `strings.xml:144`, `:169`, `:170`. After the
edits: `CHANGES:21`; `README.md:315` (the new text); `strings.xml:144`, `:169`. The second search, run at `START`, finds call types, the table of
contents and this answer only. Full output: `evidence/I0-start.txt`, `evidence/I2-final-checks.txt`.

### Beyond the plan: the APKs and the coverage against I0

- **APKs.** By name, size and CRC, one entry differs in each: `resources.arsc` (debug 659500 to 657656 bytes, release 642424 to
  640580). In the resource table only this string differs (numstat `1	25`). The debug APK's entries are also in another
  order, the known variation since U-076.
- **Coverage.** Lines per package are equal except `activity`: 198 covered at I0, 188 at I2. That is the known variation in
  BUG-039; no code changed.

## Notes

- **A lint line in the I2 gate that is not a finding.** `:app:lintVitalRelease` says "51 errors/warnings were listed in the
  baseline file … but not found in the project". It runs only the fatal rules on the release variant, so it finds none of the
  entries. U-071's gate logs have the same line for the whole baseline of that time (26). The task was up to date at I0
  and printed nothing there. `:app:lintDebug`, the plan's check, has no such line.
- **Integration path.** `app/src/main/res/xml/preferences.xml:198` (`android:summary`) is the one use of the string and is
  unchanged.
- **Contract adherence.** `integration_contracts` is empty. CNTR-MODERNIZATION-004 is not contradicted and not edited.
- **Capabilities inventory.** Not applicable: no code is replaced.
- **Decision rows used:** D4 and D6, both recorded only. No Gradle run was repeated: 4 runs, as planned, and one `--status`.
- **Not verified:** the text on a device (AC-10); the fallback on a phone in another language; the restart of the wait in real
  time (see below).

## Runtime Claims

The story changes no behaviour. One sentence of the README states a timing that no device record shows.

- **Claim:** With a schedule of 30 minutes or 1 hour, a further message noticed during the wait starts the wait again.
- **Class:** timing/expiry
- **Probe design:** The existing tests `ac8a_triggerTwice_oneActiveIncomingWork_secondReplacesFirst` and
  `ac7_debounce_incomingWorkWaitsEnqueuedForTheIncomingDelay` run the real trigger worker and scheduler on WorkManager's test
  setup. The first shows that a second trigger replaces the waiting backup; the second that a new request carries the full
  delay. They would fail if the first request were kept. They use the 1-minute delay and do not wait in real time.
- **Probe command + raw output:** the I2 gate, `BackupTriggerWorkerTest`: 15 tests, 0 failures, 0 skipped, both tests passed.
- **Limit:** the real wait of 30 minutes or 1 hour was not observed on a device. The plan says the same in section 11.

## Files Modified

`README.md`; `app/src/main/res/values/strings.xml`; `app/src/main/res/values-*/strings.xml` for ca, cs, da, de, es, fr, gl, gr,
hu, it, ko, nb-rNO, nl, pl, pt-rPT, ru, sk, sq, sr, sv, tr, uk, zh-rCN, zh-rTW.

## Files Created

Under `sdlc/artifacts/build/sprints/sprint-025/U-078/`: this log; `evidence/tools/u078_text.py`;
`evidence/I0-{start,claims,gate,junit-totals,lint}.txt`; `evidence/I1-edits.txt`;
`evidence/I2-{gate,junit-totals,apk,lint,final-checks}.txt`.

## Phase Completion Report
---
story_id: "U-078"
phase: "implementation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-078/implementation-log.md"
story_status: "in-progress"
current_build_phase: "code-review"
files_changed:
  - "README.md"
  - "app/src/main/res/values/strings.xml"
  - "app/src/main/res/values-*/strings.xml (24 files)"
tests_run: 909
tests_passed: 907
errors: []
notes: "2 tests skipped, as at the start. Nothing committed. AC-10 is the orchestrator's."
---
