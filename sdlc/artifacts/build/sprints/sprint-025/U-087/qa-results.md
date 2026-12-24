---
artifact_type: qa-results
story_id: "U-087"
verdict: "PASS"
agent: "QA Analyst"
timestamp: "2026-12-24T06:45:00Z"
ac_total: 12     # AC-1 to AC-9, IC-1 to IC-3
ac_passed: 12    # AC-8 on the working tree; AC-9 as recorded evidence, which is all it asks for
ac_failed: 0
tests_run: 1017
tests_passed: 1015   # 2 skipped, as at the baseline
---

# QA Validation: U-087

## Verdict: PASS

All twelve criteria are met. Five carry a stated reading: AC-5, AC-7, AC-8, AC-9 and IC-2.

- **The cause was seen from both sides by QA.** With the new line both Hilt tasks receive `-Adagger.fastInit=enabled` and the component has 18 `SwitchingProvider` lines. In a scratch copy with only the old line put back, the option is missing and the component has 0. Its hash there is exactly the developer's baseline hash.
- **QA's clean build gives the developer's files again.** The component and both APKs have the same SHA-256 as the developer's changed build. The debug APK measured on the device is therefore the one this tree builds.
- **AC-9 counts as met because it asks for a record, not for a figure.** The start times show no difference.
- **Limit:** nothing here speaks for the release build at run time.

**Validated state.** HEAD `7ffe5ffd`, nothing staged or committed. `app/build.gradle` has blob `82cc027eb313c39f774b33c440972c0ef26ecd74`. No other file under the build paths differs from HEAD, `gradle/verification-metadata.xml` included.

Short names: `E/` = `sdlc/artifacts/build/sprints/sprint-025/U-087/evidence/`; "the component" = the generated `DaggerApp_HiltComponents_SingletonC.java`.

## Acceptance Criteria Results

| AC | Status | Evidence |
|----|--------|----------|
| AC-1 baseline, diagnosis | **PASS** (met) | `E/I0-args-check.txt:1-7`: both Hilt tasks 6 arguments, option missing; the three others have it; all five `UP-TO-DATE`. Control: `-Werror` and `-Xlint:unchecked` shown for the debug and the release compile. `E/I0-component.txt:1-2`: 614 lines, 0, 8. **Own proof:** the old line in a scratch copy gives the same 6 arguments and the same component hash `b3a885bd…` |
| AC-2 change, cause confirmed | **PASS** (met) | `app/build.gradle:196` is the one changed line. `E/I2-args.txt:11`, `:26`: the option at both Hilt tasks. **Own reading:** the same, 10 arguments each. **Own gate:** 18 lines in both variants |
| AC-3 the earlier form | **PASS** (met) | Own gate: 722 lines, 18, 8; debug and release identical; hash `cca4700d…9faa`, as in `E/I2-component.txt:1-2`. Same eight scoped bindings (`E/I2-component.txt:3-11`). Against I3 four lines differ, all by two method names that Hilt 2.60.1 writes longer (`E/I2-i3form.txt`). QA made the wiring table again from its own two components: equal to `E/I2-wiring.txt` except for the optional I3 reference line |
| AC-4 Java rules, warnings | **PASS** (met) | (a) Lists compared by an own script: three equal in content and order; both Hilt lists keep their six and gain the four allowed (`E/I2-compare.txt:20-26`). (b) `E/I3-inject.txt:1-9`, and **repeated by QA** with a call in `App.java`: both messages, task failed. (c) Kotlin and javac lists equal before and after, nothing new or gone (`E/I2-compare.txt:27-31`); QA's gate shows the same 33 Kotlin warnings and the same javac lines |
| AC-5 R8 | **PASS** (met with a stated reading) | Kept names, seeds, rules and closure equal (`E/I2-compare.txt:32-47`); compared again by QA except the closure. `mapping` 34 and usage 27 classes differ, all of an allowed kind (recounted). Readings: differences are listed by class, not by line; seven classes differ only by R8's running number in a lambda's name (ruling 179, SC-1) |
| AC-6 APKs | **PASS** (met) | `E/I2-compare.txt:116-183`. Entry lists and checksums compared again: debug differs in `classes18.dex` only; release in `classes.dex`, the two profile files and the service entries, two of them renamed by R8. No `.so`. Dex: 9 classes in debug, 38 in release, the component among them. Not compared by the tool: debug information, annotations, contents of switch and array tables |
| AC-7 tests, coverage, classes | **PASS** (met with a ruled reading) | Own gate: 1017 tests, 0 failures, 0 errors, 2 skipped; floors held; the 1017 case names and results equal `E/I2-cases.txt`, and `E/I0-cases.txt` equals `E/I2-cases.txt`. 472 classes. Only the three predicted `$InstanceHolder` lines fell (`E/I2-compare.txt:6-11`). QA's run reads `activity` 197 (the developer's 198): the one line is `MainViewModel.kt:266`, one of the ten named (rulings 142, 178, 179) |
| AC-8 nothing else changed | **PASS** (met on the working tree) | `git diff --numstat HEAD` over the listed paths: `7 1 app/build.gradle` and nothing else, read with the comment (ruling 178). **The orchestrator repeats the checks of plan section 8 on the commit** |
| AC-9 start times | **PASS** (met as recorded evidence) | `E/AC9-starts.txt`: four series on one boot, 44 cold starts, figures recomputed below. The third-party setting was on and was switched off under ruling 178, not found off as the criterion's text expects. No figure passes or fails the story |
| IC-1 form in the APKs | **PASS** (met) | Own gate: 6 nested classes in the debug dex files and 6 in the release `mapping.txt`; 0 and 0 before (`E/I0-form.txt:1-2`, `E/I2-form.txt:1`, `:8`) |
| IC-2 workers found | **PASS** (met; read from the build, one worker also seen at run time) | Own gate: the map names the three workers in full (component `:598-600`); each name once dotted and once slashed in the release dex, as at the baseline; the three keep their names in `mapping.txt`. `E/AC9-log.txt:1-2`: `BackupWorker` of the changed build ran to success |
| IC-3 no call site touched | **PASS** (met) | No file under `app/src` or `k9mail-vendored` differs from HEAD; all sources compile in QA's gate |

## QA's Gradle Runs

Four runs, one at a time. No refresh, no writer mode, no refusal by a repository, no Robolectric lock failure, no repeat.

| # | Where | Command | Duration | Result |
|---|-------|---------|----------|--------|
| 1 | checkout | `./gradlew --no-build-cache --no-configuration-cache clean :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease :app:jacocoTestReport` | 2 min 51 s | `exit=0` |
| 2 | checkout, directly after | the five tasks with the init script, as `read87` does | 11 s | `exit=0` |
| 3 | scratch copy, **old** line | `:app:hiltJavaCompileDebug` with the init script | 49 s | `exit=0` |
| 4 | scratch copy, new line and one unchecked call | `:app:compileDebugJavaWithJavac` | 30 s | `exit=1`, as required |

### The gate's figures

| Fact | Expected | QA's build |
|------|----------|------------|
| Tests, failures, errors, skipped | 1017, 0, 0, 2 | 1017, 0, 0, 2 |
| `SwitchingProvider`, all lines, `DoubleCheck.provider` | 18, 722, 8 | 18, 722, 8 in both variants |
| Component SHA-256 | `cca4700d753fd2a52385d6876be567ea2cfac8b090a94315209b01c875ab9faa` | the same, debug and release |
| Debug APK SHA-256 | `d0200547…de561` (`E/I2-apk.txt`) | the same |
| Release APK SHA-256 | `f238bd61…dd1ca` (`E/I2-apk.txt`) | the same |
| `preferences` | 476 or 471 of 574 | 476 |
| `activity` | 188 to 198 of 1008 | 197 |
| `contacts`, `di`, `service.state` | 42/53, 2/29, 115/122 | the same |

The equal APK hashes hold for two clean builds at the same commit. The release hash will change with the commit, because the APK holds the commit id.

### The reading and the other side

| Task | New line: outcome, arguments, option | Old line: outcome, arguments, option |
|------|--------------------------------------|--------------------------------------|
| `hiltJavaCompileDebug` | `UP-TO-DATE`, 10, there | `EXECUTED`, 6, **missing** |
| `hiltJavaCompileRelease` | `UP-TO-DATE`, 10, there | not run |
| `compileDebugJavaWithJavac` | `UP-TO-DATE`, 9, there | `EXECUTED`, 9, there |
| `compileReleaseJavaWithJavac` | `UP-TO-DATE`, 9, there | not run |
| `compileDebugUnitTestJavaWithJavac` | `UP-TO-DATE`, 7, there | not run |

- **Against the evidence:** all five lists, with settings and providers, equal `E/I2-args.txt`. The component's hashes were the same after the reading.
- **Control:** `-Werror` and `-Xlint:unchecked` are shown for both main compile tasks.
- **Old line:** Hilt's argument provider is absent at `hiltJavaCompileDebug` and present at `compileDebugJavaWithJavac` in the same run. The component has 614 lines, 0 `SwitchingProvider`, 8 `DoubleCheck.provider`, hash `b3a885bdd5afbf24f56119df82608735eec08fd04c45da3748086daec97ede5d`, as at the developer's baseline.
- **What this proves:** the comment stayed in the copy, so the code line alone makes the difference. The reason for the order inside Hilt's plugin stays a reading of its sources.

### The failing compile

`App.java:409: warning: [unchecked] unchecked call to add(E) …` and `error: warnings found and -Werror specified`, task `FAILED`. The copy's build file had the blob `82cc027e…`. That closes the security review's I-2: the developer's evidence file does not hold this blob line.

**The scratch copy** held 526 tracked files and no link. It is deleted. The fingerprint of all tracked build files is the same before the first run and after the last.

## Comparisons Recomputed from the Evidence

| Comparison | QA's result | Log's |
|------------|-------------|-------|
| Differing classes by kind, classified by an own rule | `mapping` 34 = 7 component, 20 app factories, 7 `dagger`; usage 27 = 20 and 7; debug dex 9 component; release dex 38 = 9, 20, 8 and one library factory | the same |
| Test cases by name and result | `I0` = `I2` = QA's 1017 | the same |
| Verdict lines in `E/I2-compare.txt` | 35, none bad, no `STOP` | the same |
| Warnings as lists | nothing new, nothing gone | the same |
| 14 pairs of saved files | 11 equal; release entry list two names; usage core 45 added, 12 removed; class inventory only as explained | the same |

**The 33 warnings against the plan's 31.** The comparison is sound. It sets this story's own two gates against each other line by line, and both logs show warnings, so neither is blind. The 31 is an older figure of story U-072.

**Can a tool pass blindly?** Not in the modes QA tried with wrong input:

| Input | Result |
|-------|--------|
| old form judged as "after" (`comp`) | exit 3 |
| `BackupWorker` mapped to `RestoreWorker`'s factory (`wire`) | `STOP`, exit 1 |
| reading with tasks missing (`args`) | `BLIND`, exit 1 |
| new reading judged as "before" (`args`) | exit 3 |
| `-Werror` removed from one list; no option added (`argdiff`) | `STOP`, exit 1, both times |
| class `App` removed from the mapping (`r8`) | `STOP`, exit 1 |
| one further uncovered line (`cov`) | `STOP`, exit 1 |

One mode can end well without a difference: `r8` on the same mapping twice exits 0. That has no effect here, because `dex` requires the component to differ and 34 classes did.

## Integration Path Verification

| Component | Entry Point | Call Path | Verified |
|-----------|-------------|-----------|----------|
| Lazy block, `app/build.gradle:196` | every `JavaCompile` task of `:app` | block → `hiltJavaCompile<Variant>` configured after Hilt's provider is added → option in the arguments → `SwitchingProvider` in the component → both APKs | yes, runs 1 to 3 |
| Component in the new form | app start | `App.java:169` (`super.onCreate()` injects) → `App.java:131` (`HiltWorkerFactory`) → `App.java:163`, `:233` (WorkManager set up with it) → worker map → `BackupWorker.kt:104-105` | yes: read, and `BackupWorker` seen in `E/AC9-log.txt` |

## Behavioral Contract Verification

| Contract | Clause | Implementation | Match |
|----------|--------|----------------|-------|
| CNTR-MODERNIZATION-004 (constraint only; the story lists no contract) | persisted worker class names stay | three names unchanged in map, dex and `mapping.txt` (IC-2) | yes |
| Scopes and dependencies of the bindings | same as before | `E/I2-wiring.txt`, made again by QA | yes |
| Java compiler rule for non-test code | `-Werror`, `-Xlint:unchecked` | `app/build.gradle:197`, `:209`; run 4 | yes |

## Requirement Scope Coverage

| Requirement | Scope Item | Covered | Evidence |
|-------------|------------|---------|----------|
| The story lists none; its source is BUG-037 | AC-1 to AC-6 | yes | table under "Open Items" |
| REQ-MODERNIZATION-015 AC-13 | 0 failures, at most 2 skipped | yes | QA's gate |
| REQ-MODERNIZATION-015 AC-14 | no floor lowered | yes | the diff touches no floor; `:app:jacocoTestCoverageVerification` passed |
| DES-MODERNIZATION-014, D3 (`:768-774`) | keep `-Werror -Xlint:unchecked`, add no suppression | yes | `app/build.gradle:209`; run 4 |

## AC-9: the Device Record Against Plan Section 9a

| Step | Finding |
|------|---------|
| 1 Pre-check | Device, SDK level 36, both hashes (equal to `E/I0-apk.txt` and `E/I2-apk.txt`), both settings read: `true`, `true` |
| 2 Switch off | Both read back `false`; nothing waiting in WorkManager |
| 3 Trial | Two cold starts, not counted |
| 4 Series | before, after, before, after; `install -r`; one uncounted start and ten counted ones each; process ended by HOME and `am kill`, no `force-stop` |
| 5 Log | 48 captures, all with `mark=1`, all error counts 0, "Could not create Worker" and "Could not instantiate" searched (W-3): 0 |
| 6 Put back | Both settings read back `true`; one `BackupWorker` started, one success |
| 7 End | Raw captures deleted (SR-2) |

**Recomputed from the listed lines** (milliseconds):

| Series | n | Median | Low | High |
|--------|---|--------|-----|------|
| before-1 | 10 | 732.5 | 697 | 923 |
| after-1 | 10 | 738.0 | 673 | 1417 |
| before-2 | 10 | 784.0 | 728 | 843 |
| after-2 | 10 | 752.5 | 678 | 902 |

- **Same build against itself:** 51.5 (before) and 14.5 (after). **After minus before:** -13.0.
- **The sentence "not distinguishable" is right** by the criterion's own rule: 13.0 is not larger than 51.5.
- StrictMode notices: 66 in each series. This does not say whether they are older than the toolchain change, because both builds are newer than it.

**One sentence says more than the readings show.** "The changed build runs a real regular backup" (`E/AC9-starts.txt`, "What this step shows"): the log extract shows a start and a success 71 ms later. `BackupWorker.kt:264-271` also returns success when there is nothing to back up. Shown is that WorkManager created the worker through Hilt and that it ran to success. **Not shown is that a message was sent.** The orchestrator may correct the wording; no criterion depends on it.

**Resting on the record alone:** one boot, process gone at the first try, and the counts per capture. The raw logs are deleted, as the security review asked.

## Runtime Claims

All eight have embedded output and an adequate probe; none uses the escape hatch, so none is UNVERIFIED.

| # | Claim | Supported, and no wider | Seen the other way |
|---|-------|-------------------------|--------------------|
| 1 | Option missing with the eager block, there with the lazy one | yes, repeated by QA (old side: debug only) | QA run 3 |
| 2 | The reading changes nothing | yes, repeated | `E/I2-switch-args-check.txt:1-2`: `EXECUTED` |
| 3 | Fast-init form, same bindings | yes, repeated | QA run 3; tampered map stopped |
| 4 | Form in the debug dex and the release mapping | yes, repeated | 0 at the baseline |
| 5 | An unchecked warning fails the build | yes, repeated; debug task only. For release the equal arguments speak | the gate compiles without the call |
| 6 | Other tasks' arguments equal, none lost | yes, lists compared again | `-Werror` removed: stopped |
| 7 | Only allowed classes differ | yes, with its stated limits. Counted again from the output; the dex comparison itself was not repeated | removed `App` class stopped `r8`; for `dex`, the plan's self-test T5 |
| 8 | Same cases, only ruled coverage lines | yes, repeated | one more line: stopped |

**The list "Not claimed" is right.** It covers the start time and the release build at run time. After the device step its second point is out of date for `BackupWorker` only; `RestoreWorker` and `BackupTriggerWorker` have still not been seen on a device from this build.

## Edge Cases Tested

- Old line restored, comment kept: the form is lost again.
- Unchecked call in an existing main source file, not a new one: the build fails.
- Other eager access in the build files: searched, none (`app/build.gradle:257-258`, `build.gradle:26`, `:53` are lazy or name other tasks).
- Personal data in the 80 evidence files and the story's documents: searched for user name, profile paths and mail addresses, no hit.

## Issues Found

| Id | Severity | Finding | For |
|----|----------|---------|-----|
| Q-1 | Low | The wording "a real regular backup" in `E/AC9-starts.txt` (above) | orchestrator, at the close |
| Q-2 | Low | BUG-044 (open), line 125, points to `app/build.gradle:424-432`, now `:430-438`. Neither review nor plan gate names it | orchestrator, with W-1 |
| Q-3 | Informational | Two debug builds from clean at one commit were byte-equal here. The plan (4.0) and BUG-037's note of 2026-12-23 say the debug APK is not byte-reproducible. This fits that note's guess that a clean build against an incremental one makes the difference; not established | note in BUG-037 |

## Open Items and Hand-overs for the Close

**BUG-037, criterion by criterion**

| Criterion | State |
|-----------|-------|
| AC-1 form back in both variants | met |
| AC-2 compiler flags still reach the app's tasks | met |
| AC-3 no new javac warning | met |
| AC-4 R8 comparison made and explained | met |
| AC-5 start time measured before and after, both recorded | met by the device record; no difference shown |
| AC-6 stop if the form does not come back | did not arise |
| IC-1 no boundary changes | met |

It can close with the story. "Inferred, not confirmed by any build" needs a dated note with the readings.

**Hand-overs**

| Item | Receiver |
|------|----------|
| The count after a raise: `SwitchingProvider` lines in both variants, 18 of 722 now; 0 means lost. Take it after a fresh build; a missing file is not a 0, and the 18 can change with the bindings | story U-073 and every story that raises Hilt, Dagger or the Android plugin |
| W-2, the sentence to add: "The same happens if any other build line configures `JavaCompile` tasks, or a supertype of them, eagerly." | U-073's file and BUG-039 |
| W-1, pointers moved by six. Checked by QA, right: U-073 `:194` (`:203` to `:209`) and `:192` (`:217-229` to `:223-235`); BUG-038 items 3, 9 (first range), 10, 11, 12. With Q-2 | orchestrator |
| W-3 | done in the device step |
| SR-1: a process that ends between the encrypted commit and the clearing leaves the readable password. Confirmed by reading `EncryptedPrefsSecretStore.java:267-269`, `:279`, `:282-286` against CNTR-MODERNIZATION-003 `:171-173`. The early return at `:229` has the same gap within one process | **new bug to raise** |
| SR-2 | done; the record says the raw logs were deleted |
| SR-3: no record of the shrunk release build ever started on a device | **new item for BUG-039** |
| No unit test creates a worker through `HiltWorkerFactory`, although DES-MODERNIZATION-008 `:373` asks for one. The contract verification found it; the log's hand-overs do not carry it | BUG-039 |
| DES-MODERNIZATION-008 `:240-243` still names `-Xlint:deprecation`, removed by story U-003. Also only in the contract verification | BUG-038 |
| The six StrictMode notices per start: same in both builds, age still unknown | open question of U-071's Q-5 |

**What story U-073's file must know besides:** its baseline already holds the new form. Most of the app's generated factories and `dagger.internal.Factory` are absent from the release build; that is this story's effect, not a loss through a library. Package `di` stands at 2 of 29 lines with a floor of 0.03, so it can lose one line and no more.

**For the orchestrator's commit:** the checks of plan section 8. `sdlc/.skill-context.json` does not belong to it.

## What QA Did Not Verify

- The release build at run time, and any device behaviour beyond the record. No device was used.
- The raw device logs: deleted before QA.
- The old line in the release variant: run 3 was debug only. For release the developer's `E/I0-args.txt` and `E/I0-component.txt` speak.
- The baseline APKs, mapping and full dex comparison: they are in the developer's work folder, which QA did not use. The "after" side is QA's own; the "before" side is the saved evidence.
- The plugins' and Gradle's sources: the reason for the order rests on the plan and its gates.
- That no other plugin configures these tasks early in a later version.

## State Left Behind

`app/build` holds the output of QA's gate on the unchanged working tree; the reading after it found all five tasks up to date. No Gradle process of QA's is running. In the checkout QA wrote this file only.

## Phase Completion Report
---
story_id: "U-087"
phase: "validation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-087/qa-results.md"
story_status: "in-progress"
current_build_phase: "validation"
ac_passed: 12
ac_total: 12
tests_run: 1017
tests_passed: 1015
errors: []
notes: "Own clean gate, own reading and the old line in a scratch copy confirm the cause from both sides; component and both APKs equal the developer's by hash. AC-8 is met on the working tree and is repeated on the commit; AC-9 is recorded evidence and shows no difference in start time."
---
