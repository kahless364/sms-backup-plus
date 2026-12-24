---
type: story
status: done
sprint: '025'
artifact_type: user-story
priority: medium
complexity: low
parallel_eligible: true
iteration: 1
requirements: []
design_docs: []
integration_contracts: []
dependencies:
  - U-071
  - U-072
change_records: []
related_items:
  - BUG-037
  - BUG-039
  - U-071
  - U-072
  - U-073
  - REQ-MODERNIZATION-015
platforms: []
tags: []
gate_additions: []
id: U-087
title: 'The Hilt component is back in its fast-init form: the cause confirmed or refuted by a build, the Java compile block of app/build.gradle made lazy, and nothing else in the build moved'
pipeline: ''
domain: modernization
requirement_source: bug:BUG-037
updated_at: '2026-12-24T06:46:11.979Z'
resolution: done
updated_date: 2026-12-24
---

# U-087: The Hilt Component Is Back in Its Fast-Init Form

## Story
As the owner of this private, unpublished SMS Backup+ build (its only user),
I want the component that Hilt generates for the app to have again the fast-init form it had before Hilt 2.60.1, after a build has shown why it lost that form,
So that the app does not create every factory at its start without anybody having decided so, and I know from evidence that the repair changed nothing else.

Source: BUG-037, which this story closes; it carries the done-conditions of hand-over H-17 of story U-071 (`sdlc/artifacts/build/sprints/sprint-025/U-071/plan.md`, section 8; risk R27 in section 9.3). Short names used below: "the plan of U-071" is that file; "the evidence of U-071" is `sdlc/artifacts/build/sprints/sprint-025/U-071/evidence/`; "ruling n" is a ruling in the decision appendix of `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md`; "the component" is the generated `DaggerApp_HiltComponents_SingletonC.java`; "the block" is `tasks.withType(JavaCompile) { ... }` at `app/build.gradle:190-205`.

Out of scope:
- any library or plugin version, Hilt and Dagger included;
- any other eager configuration in the build files (listed under Technical Context), unless the orchestrator rules so after a stop;
- an explicit `dagger.hilt.fastInit` setting (Scope Concern 1);
- the debts of BUG-039 (item 1, the eight Groovy assignments; items 3 and 4, the unstable coverage lines).

## Start conditions (checked and recorded in the implementation log before the first change; each has a stop rule)

- **SC-1 Stories U-071 and U-072 are done.** U-072 changes one line of `app/build.gradle` and its plan fixes that file's blob before and after (plan of U-072, section 5, edit E1: `38384de4...` to `c017a4d9...`), so this story must not come between the two. Stop rule: if either is not `done`, stop.
- **SC-2 The cause can still be tested.** At `<start>`, the Hilt lines name 2.60.1 (`build.gradle:21`; `app/build.gradle:182`, `:183`, `:186`, `:187` at HEAD `eb7f778b`), the block is still eager, and `git grep -n "fastInit" -- ':!sdlc'` finds nothing (as at HEAD `eb7f778b`). Neither the project nor the user-global Gradle properties nor the environment set `dagger.hilt.fastInit` (record "set" or "not set" only, no path). Stop rule: if one of these is not so, stop and report: another Hilt version or an explicit setting makes this a different diagnosis.
- **SC-3 The start commit and the start count are recorded.** `<start>` is `HEAD` before the first change; the count command is the "Authoritative test count" of `.claude/CLAUDE.md`. No count is written in this story. Stop rule: without both, no change is made.
- **SC-4 Nobody else uses Gradle or edits build files in this checkout.** `git status --porcelain -- app k9mail-vendored build.gradle gradle settings.gradle gradle.properties` is empty. No commit of another story that touches these paths lands between the baseline and this story's last comparison. Stop rule: wait, or ask the orchestrator; if such a commit has landed, the baseline is made again.
- **SC-5 The commit rule is confirmed by the orchestrator** (one local commit per increment, by explicit path, no push, no amend; by analogy with ruling 22 and U-072's SC-6). Stop rule: without it the developer commits nothing and the orchestrator commits.
- **SC-6 The orchestrator holds the device step (AC-9),** on the virtual device `Pixel_9_Pro` (Android 16) only. `Pixel_10_Pro` is never started or touched (Record 14, row 2). Stop rule for the device step only: if its pre-check fails, nothing is installed or started and the owner is asked. The build part does not wait for it.

## Bound decisions (recorded here so the plan does not re-decide them)

- **Diagnosis first.** No file of the build changes until AC-1's readings are recorded.
- **The fix is one line:** `tasks.withType(JavaCompile) {` becomes `tasks.withType(JavaCompile).configureEach {`. The body, its condition on the task name and its comments stay as they are.
- **One cure only.** If the form does not come back, the inference was wrong: the edit is taken back, the readings are reported and the story stops. No second cure is tried.
- **No explicit fast-init setting.** The trap (plan review of U-071, O-65): in Hilt 2.60.1 only `true` counts as on, so `-Pdagger.hilt.fastInit=enabled`, the form the plugin's own message proposes, switches the option **off**.
- **The method is U-071's, and its tools are reused in place** (plan of U-071, section 2.7, section 2.10 and the tool table in section 4.0): `r8_check.py` (sections, seeds, usage, kept names, closure, entry lists, and its `cov-diff` mode), `inv_check.py`, `jacoco_class_lines.py`, `cov_floors.py` and `scan.py` in `evidence/tools/` of U-071; `sanitize.py`, `junit_totals.py` and `junit_cases.py` in `sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools/`; `jacoco_inventory.py` in `sdlc/artifacts/build/sprints/sprint-024/U-068/evidence/tools/`; and, once U-072 is built, its `check72.py` (entry checksums, method-by-method dex comparison). `final_check.py` and `comments_only.py` are fitted to U-071's own increments and to comment-only edits; the plan says whether it uses them. A new tool needs a reason in the plan.
- **The comparison is always against this story's own baseline,** made at `<start>`. The figures of U-071's increments I3 and I4 are a reference for the form, not a pass condition by themselves.
- **Gates:** `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification :app:assembleRelease`, from `clean`, with the report task `:app:jacocoTestReport`, with the caches off, without `--warning-mode all` (ruling 141).
- **Standing rules:** no Gradle run with a forced refresh, and any refusal by a repository ends the session (rulings 136, 138); no writer pass, because no dependency changes; one work folder for the whole story (ruling 133); no floor lowered, no test changed, no `@Ignore`, no javac suppression.
- **The start time is evidence, not a pass condition** (AC-9).

## Acceptance Criteria

"Gates" are the runs named above. "Variant" means debug and release. "The five tasks" are `hiltJavaCompileDebug`, `hiltJavaCompileRelease`, `compileDebugJavaWithJavac`, `compileReleaseJavaWithJavac` and `compileDebugUnitTestJavaWithJavac`.

- [ ] AC-1 (baseline and diagnosis, before any change): Given the unchanged tree at `<start>`, when the gates and the readings run, then the log and the evidence folder hold, each with its command and saved output:
  - (a) the gates, exit 0, and every "before" record that AC-3 to AC-7 compare with;
  - (b) the compiler arguments each of the five tasks receives, those from argument providers included, read from the build without a change to any tracked file. The plan chooses the way and shows that the reading does not itself configure a task earlier than the build does (an added script that calls `withType(...) { }` or `getByName` would). **Control:** the same reading shows `-Werror` and `-Xlint:unchecked` for `compileDebugJavaWithJavac`; if it does not, the reading is blind and does not count;
  - (c) for both variants, the number of lines of the component that contain `SwitchingProvider` (`grep -c`, as U-071 counted), its line count, its hash and its number of `DoubleCheck.provider` lines. The files are `app/build/generated/hilt/component_sources/<variant>/com/zegoggles/smssync/DaggerApp_HiltComponents_SingletonC.java`.

  Expected: no `-Adagger.fastInit=enabled` for the two Hilt tasks, and 0 `SwitchingProvider` lines in both variants. **Stop rule:** if a Hilt task does receive the option, or the form is already there, the described cause does not fit; stop and report before any edit.
- [ ] AC-2 (the change, and the cause confirmed or refuted): Given AC-1, when the one line of the bound decision is changed and nothing else, and the same readings run again after `clean`, then `-Adagger.fastInit=enabled` is among the arguments of `hiltJavaCompileDebug` and `hiltJavaCompileRelease`, and the component of both variants contains `SwitchingProvider`. The log then states the cause as established, citing both readings. **Stop rule:** if either is missing in either variant, the inference is refuted or incomplete: the edit is taken back (`git diff` of `app/build.gradle` empty), the readings are reported, and nothing else is tried (Scope Concern 1).
- [ ] AC-3 (the form is the earlier one): Given AC-2, when the component is compared with the baseline and with the record of U-071's increment I3 (18 `SwitchingProvider` lines, 722 lines, 8 `DoubleCheck.provider` lines, debug and release identical), then: debug and release are identical to each other; the number of `DoubleCheck.provider` lines equals the baseline's, and the same bindings are scoped; and any difference from 18 or 722 is explained line by line by one of these: Hilt 2.60.1 instead of 2.59.2, androidx.hilt 1.4.0 instead of 1.2.0, or a binding that a story between I3 and `<start>` added or removed (named with its commit). An unexplained difference stops the story. An equal file hash is not required.
- [ ] AC-4 (the app's own Java rules still apply, and no new warning): Given AC-2, then:
  - (a) the arguments of each of the five tasks, before and after, are compared as lists. For the three tasks that are not Hilt's they are equal. For the two Hilt tasks the only additions are what the Android plugin's argument list for that variant holds (Hilt's own options: `dagger.fastInit`, `disableAndroidSuperclassValidation`, `projectType`, `useAggregatingRootProcessor`; and the JDK image argument, if it was missing before), and nothing is gone. Any other difference stops the story;
  - (b) `-Werror` and `-Xlint:unchecked` are shown to act: in a scratch copy of the changed tree outside the repository, one deliberate unchecked call in the app's main Java source makes `:app:compileDebugJavaWithJavac` fail with both `warning: [unchecked]` and `error: warnings found and -Werror specified`. The copy is then deleted and the checkout is shown to be untouched;
  - (c) no new compiler warning, javac or Kotlin, against the baseline, read from runs that compiled everything and print warnings. A log that shows no compiler warning at all is blind and stops the check (ruling 141).
- [ ] AC-5 (R8, release build): Given AC-1 and AC-2, when R8's outputs are compared with the baseline, then the kept names (both lists), the member seeds, the rule sections, the contract-bearing rules and the manifest closure are equal; and every line that differs in the usage list and in `mapping.txt` (compared by original names) belongs to a class of the component, to a factory generated by Dagger or Hilt, or to `dagger.*`. Each difference is listed with its cause. **Predicted, not known:** the usage list moves back by what the Hilt increment changed (12 lines added and 45 removed at I4). A difference in any other class, or in a kept name, a seed or a rule, stops the story.
- [ ] AC-6 (the APKs): Given AC-1 and AC-2, then, for both variants, the packaged and merged manifests are equal to the baseline's, and there is no `.so` file. The debug APK's entry list is equal. The release APK's entry list is equal after the obfuscated service names under `META-INF/services/` are translated through each build's own `mapping.txt` (they shifted at I4 and may shift again). In content, only dex files, those service entries, the baseline profile (`assets/dexopt/`) and `META-INF/version-control-info.textproto` (the commit id only) may differ. The dex files are compared class by class and method by method, the release ones after translation to original names: every class that differs is one that AC-5 allows. The log names the classes, and shows that the comparison can find a difference by the component itself being among them. A class of the app's own source, or of another library, that differs stops the story.
- [ ] AC-7 (tests, coverage, class inventory): Given the gates after the change, exit 0, then:
  - (a) the same test cases by name, and the same totals of tests, failures, errors and skipped as at the baseline, with 0 failures and 0 errors; the count follows `REQ-MODERNIZATION-015` AC-13 as amended by CR-016, with no test added or deleted by this story;
  - (b) every package is at or above its configured floor, and no floor changes;
  - (c) coverage by line is compared with the baseline. Total lines are equal. A line that is no longer covered stops the story (ruling 131), with three exceptions: the lines of the `$InstanceHolder` classes of `ContactAccessor_Factory`, `FlowSyncStateRepository_Factory` and `CheckpointModule_Companion_ProvideRestoreInsertInterceptorFactory`, which became covered when the form was lost (one line each) and are predicted to be uncovered again; the ten known lines in the `activity` package, within the bound of ruling 142; and the five lines of `CredentialMigrationGate.java` named in ruling 164, if the orchestrator extends that ruling (Scope Concern 5);
  - (d) the class inventory equals the baseline's. A class with a counter that appears, or any class that disappears, stops the story (rulings 140, 154), except a class that Hilt or Dagger generates for the component, which is listed with the task that generated it. **Predicted: no such case,** because the component's classes are outside the three class roots the report reads.
- [ ] AC-8 (nothing else changes; order and rollback): Given the story is complete, then `git diff --numstat <start>..HEAD -- app k9mail-vendored build.gradle settings.gradle gradle.properties gradle gradlew gradlew.bat .github`, limited to this story's commits, shows `app/build.gradle` with `1 1` and nothing else. `gradle/verification-metadata.xml` is therefore unchanged; if a run asks for an entry, stop: nothing in this story can need one. The change is one commit, with its evidence. Rollback is the revert of that commit, and nothing is needed on a device.
- [ ] AC-9 (start time, recorded evidence and never a pass condition; run by the orchestrator): Given the debug APKs of the baseline and of the changed tree, both identified by SHA-256, and the virtual device `Pixel_9_Pro`, when the pre-check of the plan of U-071, section 10.1, steps 1 to 4 has been **read and has passed before any further command is sent** (serial and device name, Android 16, the app's third-party-integration setting off; otherwise stop and ask the owner), and no backup is running or due during the measurement, then cold starts are measured with `am start -W` in four series, before, after, before, after, on one boot of the device:
  - in each series the APK is installed with `install -r`, the first start after the installation is made and not counted, and ten further starts are counted, each only if the output says `LaunchState: COLD`;
  - between starts the app's process is ended without `force-stop`, `pm clear` or an uninstall, and the way is recorded;
  - recorded: every `TotalTime`, and per series the median, lowest and highest value. The two "before" series show how much the device varies by itself: a difference between before and after that is no larger than the difference between the two "before" medians is recorded as "not distinguishable";
  - the log search of step 7 of that section finds no crash and no Hilt error;
  - the record says that the figures are a debug build's and say little about the release build (R27).

  No figure fails the story, a slower one included; a slower one is reported to the orchestrator. If the pre-check stops the measurement, the criterion is recorded "not run: <reason>", and the orchestrator rules whether the story closes without it (Scope Concern 3).

### Integration Criteria

No component is created and no signature changes, so the scaffold's registry criteria do not apply.

- [ ] IC-1 (the packaged app holds the restored form): the debug APK's dex files contain the nested `SwitchingProvider` classes of the component, and the release `mapping.txt` lists them, so the form reached both APKs and not only the generated source.
- [ ] IC-2 (WorkManager still finds its workers): the generated worker map still names `BackupWorker`, `RestoreWorker` and `BackupTriggerWorker` under their full class names, each name is in the release dex as often as at the baseline, and the three classes keep their names in `mapping.txt` (CNTR-MODERNIZATION-004).
- [ ] IC-3 (no call site is touched): no file under `app/src` or `k9mail-vendored` differs, and all sources compile.

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `app/build.gradle:190` (HEAD `eb7f778b`) | `tasks.withType(JavaCompile) {` configures every Java compile task of `:app` as soon as it is registered; for tasks without "test" in the name the body replaces `options.compilerArgs` with `-Werror` and `-Xlint:unchecked` (`:191`, `:203`) | `tasks.withType(JavaCompile).configureEach {`, this line only |
| Generated, not tracked: the component, debug and release | 614 lines, no `SwitchingProvider`; `initialize` creates the factories | Back in the fast-init form (AC-3) |
| This story's workspace under `sdlc/artifacts/build/sprints/` | None | Implementation log and evidence, text only |

## Existing Behavior to Preserve

- What the app does: backup, restore, scheduling, notifications. The same bindings, with the same scopes.
- Workers are created through `HiltWorkerFactory`, and the persisted worker class names stay (IC-2).
- A javac warning in the app's non-test Java still fails the build; test compile tasks are still exempt (`app/build.gradle:191`).
- Manifests, R8 rules, kept names, coverage floors, the test cases, dependency verification.

## Verification Steps

Run Gradle in a shell without `MSYS_NO_PATHCONV`, never beside another Gradle run in the checkout. Logs that print compiler arguments hold local paths: they are sanitised before they enter the evidence folder.

1. AC-1: read the arguments of the five tasks and find the control (`-Werror` for `compileDebugJavaWithJavac`). Run `grep -c SwitchingProvider` on both components: `0`. Check that the entries are dated before the story's commit.
2. AC-2: `git diff <start>..HEAD -- app/build.gradle` shows the one line. Read the arguments again: `-Adagger.fastInit=enabled` for both Hilt tasks. Run the same `grep`: not 0 in both variants.
3. AC-3: compare the two components with each other. Compare the counts with `I14-fix-extracts.txt` in the evidence of U-071, lines 2 to 14, and read the explanation of each difference.
4. AC-4: compare the argument lists; read the two lines of the failed compile in the scratch copy and the proof that the checkout is untouched; read the warning comparison and its control.
5. AC-5: read the comparison of kept names, seeds, sections, closure, usage and mapping. Check that each differing class is of an allowed kind.
6. AC-6: read the manifest and entry-list comparisons, the translated service entries and the list of differing dex classes.
7. AC-7: compare cases and totals from `app/build/test-results/testDebugUnitTest/TEST-*.xml`; read the floors, the line comparison and the inventory comparison; run the count command at `<start>` and at the last commit.
8. AC-8: run the `numstat` command of the criterion.
9. AC-9 (orchestrator): read the pre-check's result first, then the four series and their summary.
10. IC-1 to IC-3: search the debug dex and the release mapping for the nested classes; read the worker names; `git diff --stat <start>..HEAD -- app/src k9mail-vendored` shows nothing from this story.

## Platform Work Breakdown

| Platform | Scope | Agent |
|----------|-------|-------|
| Android build (Gradle) | Baseline, readings, the one line, comparisons, evidence (AC-1 to AC-8, IC-1 to IC-3) | Developer |
| Device | AC-9 on `Pixel_9_Pro` only; never a build agent | Orchestrator |
| Review and verification | The one line, the argument lists, the R8 and dex account; own gate run by QA | Code Reviewer, QA Analyst |

## Technical Context

### Facts established

Read on 2026-12-23 at HEAD `eb7f778b`. No Gradle was run by the author.

- **The loss.** With Hilt 2.59.2 (I3) the component had 722 lines, 18 of them with `SwitchingProvider`; with 2.60.1 (I4, commit `98611c40`) it has 614 and none. `DoubleCheck.provider` is on 8 lines in both. Debug and release have the same hash (`I14-fix-extracts.txt:2-24`). The generated files present in the checkout's build folder give the I4 figures and hash (read by the author).
- **How plugin 2.60.1 hands over the option** (`HiltGradlePlugin.kt` in the published 2.60.1 sources, read by the author): `configureAggregatingTask()` is called at `:107` and `configureProcessorFlags()` at `:108`. The Hilt compile task is registered at `:323-326`; when it is configured it copies the argument providers the variant holds at that moment (`:335-339`). The option is on unless the property `dagger.hilt.fastInit` says otherwise (`:553-563`; read with `toBoolean()` at `:555`).
- **The option does not travel alone.** The same provider also carries `disableAndroidSuperclassValidation`, `projectType` and `useAggregatingRootProcessor` (`HiltCommandLineArgumentProvider.kt:34-56`), and the same copy takes the JDK image argument (`:338`). Two of the options are also written into the task directly (`:353-354`). So more than one argument may appear after the fix (AC-4 (a)).
- **Plugin 2.59.2** wrote `-Adagger.fastInit=enabled` into the task itself (`I14-fix-extracts.txt:25-30`); 2.60.1 does not (`:31-35`).
- **The block assigns, it does not add:** `options.compilerArgs = ['-Werror', '-Xlint:unchecked']` (`app/build.gradle:203`). Which arguments survive therefore depends on the order in which the configuration actions run, which is why AC-4 compares whole lists.
- **Other task configuration in the build files.** The block is the only eager `withType` and the only place that names `JavaCompile`. `afterEvaluate` (`app/build.gradle:251-260`) configures `testDebugUnitTest` through `tasks.named`. `jacocoTestReport` (`:264`) and `jacocoTestCoverageVerification` (`:318`) are created eagerly with `task`, as are `clean` (`build.gradle:48`) and `lint` (`metadata/build.gradle:1`); none configures a compile task. `build.gradle:26` already uses `configureEach` (for `Test`), and `:53` uses `tasks.named`. There is no `tasks.all` and no `getByName`. If the block is not the cause, the early configuration comes from a plugin.
- **The component is outside the coverage report.** It is compiled into `app/build/intermediates/classes/<variant>/hiltJavaCompile<Variant>/`; the report reads three other folders (`app/build.gradle:217-221`), and no class name with "Dagger" is in the class lists of I3, I4 or I14. The number of listed classes was 432 at both I3 and I4, although the form changed.
- **What the change of form did at I4,** against I3 (implementation log of U-071, I4 entry; `I4-compare.txt`): seeds, kept names, rule sections, manifests and debug entry list equal; usage 12 lines added and 45 removed; two obfuscated service names in the release APK changed (`p20` to `x20`, `rh` to `wh`); the mapping gained 18 and lost 7 classes; three one-line `$InstanceHolder` classes became covered (`contacts` 42 to 43 of 53, `di` 2 to 3 of 29, `service.state` 115 to 116 of 122). I4 raised the Hilt version as well, so not all of this need be the form's doing. The usage list is the same at I14 as at I12 (`I14-compare.txt`).
- **The release APK is unsigned:** there is no `keystore.properties`, so `signingConfig` is `null` (`app/build.gradle:55`) and the output is `app-release-unsigned.apk`.
- **The launch check of U-071 stopped at its pre-check:** on `Pixel_9_Pro` the third-party-integration setting is on (Record 54). There is no start time from before or after the Hilt raise.

### Inferred, not confirmed by any build

- That the eager block configures the Hilt task before the option is in the variant's list, and is the cause (BUG-037; code review of U-071, R-2). The plan review calls it the most likely reading and adds that anything else that configures the task that early would fit too.
- That the three lines named in AC-7 (c) became covered because the component now calls these factories' `create()` (implementation log of U-071, I4 entry), and will be uncovered again.
- That a floor is not at risk from those three lines: with them uncovered the packages stand as at I3, above their floors.

## Scope Concerns (raised, not decided)

1. **What happens if the lazy block does not bring the form back.** Options: (a) look for the other early configuration, with the readings as the guide; (b) set the option explicitly, by the project property with the value `true` (never `enabled`: O-65), which helps only if the provider reaches the task at all, since the property controls that same provider, or by adding the compiler argument to the Hilt tasks; (c) wait for a later Hilt: the published sources of plugin 2.61 add the provider inside the task's own configuration (`HiltGradlePlugin.kt:419`), which by reading would not depend on the order; not tried, and a version raise with its own story. Recommendation: (a) first, and (c) before (b), since (b) hides the cause. Who rules: the orchestrator, after the stop.
2. **Order relative to U-073 and the rest of sprint 025.** U-073 is planned as the sprint's last story (its SC-5a), raises runtime libraries and excludes Hilt and androidx.hilt by its own scope. Options: (a) directly after U-072; (b) later, but before U-073; (c) after U-073. Recommendation: (a), or else (b): the start is then closest to the state U-071 recorded, fewer binding changes have to be explained in AC-3, and U-073 makes its R8 comparisons and device checks on the final form. Under (c) this story is still valid, because it compares with its own baseline. It is independent of the backup stories, but never runs beside a story that builds. Who rules: the orchestrator.
3. **The start time may not be measurable when the build part is finished.** The setting on the device is on, and the owner has been asked (Record 54). Record 20 (item PO-G) allows the orchestrator to toggle an app setting on `Pixel_9_Pro` and put it back; whether that covers this case is not said. Also, that setting only governs backups started by other apps, while the plan of U-076 (section 9) records that auto backup is on with an account on this device, so a regular backup could fall into the measurement. Options: (a) wait for the owner's answer; (b) switch the setting off under Record 20, measure, and put it back; (c) close with AC-9 "not run". Recommendation: (a), then (b) if the owner agrees; (c) only by a ruling, with BUG-037's AC-5 noted as open. Who rules: the owner on the setting, the orchestrator on closing.
4. **A figure for the release build.** The unsigned release APK cannot be installed. Options: (a) debug figures only; (b) sign a copy of both release APKs with the local debug key, outside the repository and without a build change, and measure them in the same way. (b) puts a release build over the configured app, which the standing authorisation (a debug build) does not name; and the pre-check reads the setting through `run-as`, which needs a debuggable build, so it would have to be made first. Recommendation: (a) for this story; (b) only if the owner wants the figure. Who rules: the owner.
5. **Ruling 164 covers U-071's complete pass only.** The same five timing-dependent lines of `CredentialMigrationGate.java` can fall in this story's comparison (BUG-039, item 3). Recommendation: extend the ruling to this story, for exactly these five lines. Without it such a fall stops the story. Who rules: the orchestrator.
6. **Nothing in the build would notice the next loss.** No test or gate saw the change at I4. Options: (a) no guard; (b) a comment at the block that says why it is lazy; (c) a check in the build that fails without `SwitchingProvider`. Recommendation: (b), in this commit (the diff is then one changed line and the comment, and AC-8 is read so), and the count of AC-1 (c) handed to every story that raises Hilt or the Android plugin; (c) would tie the build to a generated name. Until ruled, the diff is the one line. Who rules: the orchestrator.

## Not verified

- That `configureEach` brings the form back, that the block is the only cause, and which arguments the tasks receive today.
- Which way of reading the arguments works without changing the build (a debug-level log, a script outside the repository): for the plan to try.
- That 18 and 722 return exactly with Hilt 2.60.1, and what R8's lists will then show.
- That `check72.py` does what this story needs for the dex comparison, with translated names in particular: it exists only as text in U-072's plan.
- The effect on the start time, and whether ten starts per series are enough on this device: the number is the author's judgement; the repeated "before" series is there to show it.
- How to end the app's process between starts without `force-stop` on this device. From general knowledge, not looked up: `force-stop` also cancels an app's scheduled work until its next start.
- The state after U-072, which is not built yet.

## Estimation Guidance

Complexity: low. One line changes; the weight is in the evidence. Expect two increments (baseline with diagnosis; the change with its comparisons) and about six to nine Gradle runs: two gates, the argument readings, the failing compile in the scratch copy, and QA's own run. The device step is one session of the orchestrator's with four installations and 44 starts. It is one story and is not split. Priority: medium, as BUG-037: no functional fault is known.

Risks: (1) the inference is wrong (AC-2's stop; Scope Concern 1); (2) a reading that configures the tasks itself and so changes what it measures (AC-1 (b)); (3) an argument lost through the changed order of actions (AC-4); (4) false alarms in the release comparison through shifted obfuscated names (AC-5, AC-6); (5) false stops through timing-dependent coverage (AC-7, Scope Concern 5); (6) the device's pre-check (Scope Concern 3).

## Supporting Documentation

- `sdlc/artifacts/stories/BUG-037-hilt-component-lost-its-fast-init-form-since-hilt-2-60-1.md`. This story's criteria cover the bug's: its AC-1 by AC-2 and AC-3; AC-2 and AC-3 by AC-4; AC-4 by AC-5 and AC-6; AC-5 by AC-9; AC-6 by AC-2's stop rule.
- Story U-071 (`sdlc/artifacts/build/sprints/sprint-025/`): its plan (sections 2.7, 2.10, 4.0, 8 with H-12, H-13 and H-17, 9.3 with R27, 10.1; Amendment A11.6), `implementation-log.md` (I3, I4 and "I14 fix" entries), `review-code.md` (R-2 and "R-2 in detail"), `plan-review.md` (record on Amendment A11; O-65), and in its evidence `I14-fix-extracts.txt`, `I3-*`, `I4-*`, `I14-compare.txt`, `I14-coverage.txt`.
- Story U-072 and its plan (sections 4.1, 4.2 and 5; step S3-I1): the model for the comparisons and for the failing compile in a scratch copy.
- Decision appendix: rulings 131, 133, 136, 138, 140, 141, 142, 152, 154, 164; Records 14, 20 and 54.
- `REQ-MODERNIZATION-015`: AC-13 (count rule, as amended by CR-016) and AC-14 (floors).
- `sdlc/artifacts/stories/BUG-039-build-and-test-debts-handed-over-by-story-u-071.md`: items 1, 3 and 4.

## Integration Contract References

None is created or changed. `CNTR-MODERNIZATION-004` (the scheduler; persisted worker class names) is a constraint, checked by IC-2.

## Implementation Notes
<!-- Added by agents during build -->

**Added by the orchestrator on 2026-12-23, at the close of story U-071:** the launch check of U-071 (`sdlc/artifacts/build/sprints/sprint-025/U-071/evidence/IC4-launch.txt`) gives no cold start-time figure: the system had started the new build's process for the package-replaced receiver before the screen was opened, so the start was warm. A before-and-after run for this story has to stop the process first. The same log shows six StrictMode disk-write notices (about 200 ms each) from the key store calls of the encrypted settings on the main thread; nobody has compared them with earlier builds (QA of U-071, finding Q-5). The before-and-after runs of this story can show whether they are older than the toolchain change.

**Orchestrator notes, 2026-12-24 (rulings 177 and 178; decision appendix, Record 74): rulings on this story's scope concerns and start conditions. Binding on the plan and the developer.**

- **Place (Scope Concern 2; ruling 177):** wave 12 of sprint 025, after U-084 and before U-086, U-085 and U-073 (sprint plan, Revision 5). The start is the commit that closes story U-084 or a documentation commit on it; U-072's end blob of `app/build.gradle` is what this story finds, unless the plan's first step shows otherwise. 1017 tests at the start.
- **Commit rule (start condition SC-5; ruling 178):** as in every story since U-076, **the developer commits nothing; the orchestrator commits by explicit path after the reviews and QA.** Where a criterion speaks of "one commit per increment" or of the diff of a commit, it is read on the working tree against the start commit, and the orchestrator repeats it on the commit.
- **Scope Concern 1** (the form does not come back) stays as written: the edit is taken back, the readings are reported, the story stops, and the orchestrator rules then. No second cure is tried.
- **Scope Concern 3 (the device step, AC-9):** option (b). The owner allowed on 2026-11-21 that app settings are changed and put back on `Pixel_9_Pro` (Record 20, item PO-G; ruling 165 applied it to the third-party-integration setting). For the measurement the orchestrator may switch off "3rd party integration" and auto backup, measures, and puts both back and reads them back. The start time is evidence, not a pass condition. If the device step cannot be made conclusive, AC-9 is recorded "not run" with the reason and BUG-037's AC-5 is noted as open.
- **Scope Concern 4 (a figure for the release build):** option (a), debug figures only. A release build is not put over the configured app. If the owner wants the release figure, it is a step of its own.
- **Scope Concern 5 (ruling 164 extended; ruling 178):** in this story's coverage comparisons a difference limited to the five timing-dependent lines of `CredentialMigrationGate.java` (157, 164, 165, 172, 173; BUG-039, item 3), in either direction, is recorded with the tool's output and is not a stop. Since stories U-083 and U-084 the package `preferences` reads 476 or 471 covered lines of 574. The known pattern of package `activity` (188, 197 or 198 of 1008; BUG-039, item 4) is treated the same way. Anything else in a coverage comparison is a stop.
- **Scope Concern 6 (a guard against the next loss):** option (b): a comment at the block that says why it is lazy, in the same change; the diff is then the one changed line and the comment, and AC-8 is read so. The count of AC-1 (c) is handed to every story that raises Hilt or the Android plugin (story U-073's scope excludes Hilt; the hand-over goes into its file at this story's close).
- **The engagement's present session rules apply** (they are newer than this story's text where they differ): the work folder is named by the orchestrator's brief; no Gradle run with `--refresh-dependencies` or `--write-verification-metadata`, a repository's refusal ends the session; a session stops no process it did not start; the plan lists every runtime claim the log will make with its probe (this story's claims are about the build's output and a start time: the plan says which are measured, which are read), and its checking tools judge every class that ran.

**Orchestrator note, 2026-12-24 (rulings 179, 180 and 181; decision appendix, Record 75): the plan is written and gated.** Plan review PASS, contract verification PASS, depth check PASS with recommendations (no blocker, no "must"), all at iteration 1; Amendment A1 takes every finding. Binding on the developer in addition to the plan's text:

- **Planned size:** one edit of `app/build.gradle` (the changed line and a six-line comment; numstat `7 1`), no source file, no test; six Gradle runs in one session (two gates from `clean`, three readings, one failing compile in a scratch copy); a reading by an init script kept in the work folder, outside the repository.
- **What the gates confirmed by reading the plugins' and Gradle's classes:** the diagnosis (the eager block makes Gradle realise Hilt's compile task at its registration, before Hilt's plugin has added its argument provider); that the reading works on Gradle 9.9.2 and configures nothing early; that the proof "the reading does not disturb what it measures" is not blind (the arguments are tracked inputs). Inferred, not confirmed: that nothing else realises the task early; whether Hilt 2.60.1 writes the same form as 2.59.2 did (18 and 722).
- **Ruling 179:** the plan's scope concerns SC-1 to SC-5 are accepted as the planner recommends (a running number in R8's lambda names is left out of the comparison; package `activity` may read any value from 188 to 198 of 1008 if only the ten named lines differ; one allowed factory of `androidx.hilt` is recognised by name; StrictMode notices are counted and nothing is claimed from them; `run-as … kill -9` if `am kill` does not end the process in the device step).
- **Rulings 180 and 181 (a short way when the cure fails):** if the reading directly after the edit shows the option missing at either Hilt task, the inference is refuted, whether the two tasks ran in that reading or were found up to date (the reading prints the arguments the task is configured with in both cases; the plan's scope concern SC-6). The developer may then leave out the gate from `clean` and go to the roll-back; AC-2 is recorded as "refuted at the first reading after the edit; the gate from `clean` was not run (rulings 180, 181)". No second cure.
- **A wiring table** of the component (each provider with its dependencies in order, the assisted factories, the worker map, the view-model map, the app's four injections) is made from this story's own baseline and changed components and compared (contract verification, R-1). The full component of story U-071's increment I3 (the form before it was lost) is an optional extra input named by the orchestrator's brief.
- **The start times (AC-9) will probably show nothing:** the effect is expected far below the device's noise (depth check). The record words any difference as "no proof of a difference".

**Orchestrator notes at the close, 2026-12-24 (decision appendix, Record 76).** The story is one commit, `0164434c`, on start commit `7ffe5ffd` (a documentation commit on the commit that closes story U-084): `app/build.gradle` (numstat `7 1`: the changed line and a six-line comment; end blob `82cc027e…`), the log and 80 evidence files. No source file and no test changed (1017 tests, 0 failures, 2 skipped, the same cases before and after). One developer session, six Gradle runs, no repeat, no stop row; no repository refused.

- **The diagnosis held, and the one cure worked.** Before the edit Hilt's two compile tasks received six arguments and no `-Adagger.fastInit=enabled`, and the component had 0 `SwitchingProvider` lines in 614; after it ten arguments with the option, and 18 lines in 722, debug and release identical: the figures of story U-071's increment I3, before the form was lost. Against that increment's saved component four lines differ, all through two method names Hilt 2.60.1 writes longer. The four added arguments are Hilt's own options; the three other tasks' argument lists are equal.
- **Seen from both sides:** the developer's reading right after the edit (Hilt's tasks ran again, the app's own compile tasks stayed up to date); QA's own gate and reading; and QA's scratch copy with the old line put back, in which the option was missing again and the component had 0 `SwitchingProvider` lines, with the hash of the developer's baseline.
- **Nothing else changed:** 35 of 35 comparison checks. In R8's lists only classes of the component, generated factories and `dagger.*` differ (kept names, seeds, rules and closure equal); the APKs' entries and manifests are equal; coverage fell on the three predicted `$InstanceHolder` lines only; the class inventory is equal; the wiring table shows no dependency changed. `-Werror` and `-Xlint:unchecked` still act (a deliberate unchecked call in a scratch copy failed the compile with both messages, twice: developer and QA).
- **AC-9, the start times (orchestrator; Android 16 virtual device; 2026-12-24):** four series of ten cold starts on one boot. Medians 732.5 and 784.0 ms (before), 738.0 and 752.5 ms (after); two series of the same build differ by up to 51.5 ms; after minus before is -13 ms: **not distinguishable**, as the depth check expected. 48 log captures, all with their mark, no crash, no Hilt error, no worker that could not be created. Both changed settings ("3rd party integration", auto backup) were put back and read back; a backup worker of the changed build was created through Hilt and returned success (71 ms: it shows the worker's creation and run, not an upload). The raw captures were deleted after the record was written (security review, SR-2). Debug builds on a virtual device; this says little about the release build.
- **Not shown, said plainly:** nobody has started the shrunk release build on a device, in this story or, as far as the records show, in any earlier one (security review SR-3; added to BUG-039). The assurance is that it is built from the same generated source as the debug build, with R8's optimisations off, and that everything reached by name is kept.
- **The cure is right but not robust by itself** (code review W-2; depth check): it removes the one early access; any other build line that configures `JavaCompile` tasks, or a supertype of them, eagerly (`tasks.all`, `tasks.whenTaskAdded`, a `withType` without `configureEach`, in any build file) loses the option again, and no test fails. The comment at the block is the only guard (ruling 178).
- **Line references moved:** every line of `app/build.gradle` from old line 190 on moved by six. Corrected at the close: two references in story U-073, six in BUG-038 and one in BUG-044.

## Review Findings
<!-- Summarized from workspace artifacts -->

**Closed 2026-12-24.**

| Gate | Verdict | Report | Findings |
|------|---------|--------|----------|
| Plan gates | PASS (three) | `sdlc/artifacts/build/sprints/sprint-025/U-087/plan-review.md`, `contract-verification.md`, `expert-depth-check.md` | No blocker, no "must"; every finding taken in Amendment A1 (Record 75) |
| Code review | PASS WITH FINDINGS | `sdlc/artifacts/build/sprints/sprint-025/U-087/review-code.md` | The block's body unchanged byte for byte; the four added arguments are Hilt's own; no object of the app created earlier or later (read); all eight runtime claims have an adequate probe. W-1 (Low): line references moved by six. W-2 (Low): the comment protects only its own block. W-3 (Low): search the device log for a worker that cannot be created (taken in the device step) |
| Security review | PASS WITH FINDINGS | `sdlc/artifacts/build/sprints/sprint-025/U-087/review-security.md` | Nothing above Low. The compiler's strictness holds; no scope or dependency changed; the evidence holds no private data. SR-1 (older): an interrupted credential migration leaves readable credentials for good (now BUG-048). SR-2: the device step's raw captures to be deleted (done). SR-3 (older): no record of the release build ever started on a device (BUG-039) |
| QA | PASS | `sdlc/artifacts/build/sprints/sprint-025/U-087/qa-results.md` | 12 of 12 criteria (AC-9 as recorded evidence). Its own clean gate and reading; the old line put back in a scratch copy shows the loss; its build's APKs have the SHA-256 of the developer's. Corrections: one sentence of the device record; one more moved line reference (BUG-044); two points for the hand-overs |

**Hand-overs recorded at close (orchestrator; decision appendix, Record 76):**

- **BUG-037 is closed** by this story.
- **To every story that raises Hilt or the Android Gradle plugin** (none in this sprint: story U-073 excludes Hilt): after the raise, count the lines with `SwitchingProvider` in the generated component of both variants (18; 0 means the form is lost again), as the comment at the block says. Written into U-073's file so that it is found.
- **To BUG-039 (build debts):** the release build has never been started on a device; no unit test creates a worker through `HiltWorkerFactory`; the laziness of the Java compile block is guarded by a comment only.
- **To BUG-038 (documents out of date):** DES-MODERNIZATION-008 still names `-Xlint:deprecation` among the compiler flags.
- **New: BUG-048** (the credential migration's missing clean-up).

## Notes

- Authored on 2026-12-23 from BUG-037 and the records of U-071. Documents and published sources were read; no Gradle, test, device or network command was run.
- BUG-037 closes with this story. If AC-2 stops the story, the bug stays open and gains the readings.
