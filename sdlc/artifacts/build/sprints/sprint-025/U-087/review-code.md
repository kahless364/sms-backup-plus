---
artifact_type: review-code
story_id: "U-087"
verdict: "PASS"
agent: "Code Reviewer"
timestamp: "2026-12-24T06:15:00Z"
blockers: 0
warnings: 3
---

# Code Review: U-087

## Verdict: PASS WITH FINDINGS

The change is right, its cause is shown by two pairs of readings, and nothing has to change before the commit. Nothing Critical, High or Medium is open. There are three Low findings, all about hand-overs and the device step, and six informational ones.

- **The change:** the body of the block is byte for byte what it was. The lazy form reaches the same tasks; only the moment changes.
- **The effect:** both Hilt tasks went from 6 to 10 arguments with `-Adagger.fastInit=enabled`, and the component is back at 722 lines with 18 `SwitchingProvider` lines.
- **The app's behaviour:** no object of the app is created earlier or later than before, by reading.
- **The limit of the cure:** it holds only while nothing else in the build touches these tasks early. Nothing does today; the comment is the only guard (ruling 178).

| Aspect | Status |
|--------|--------|
| AC-1 to AC-7, IC-1 to IC-3 | Met |
| AC-8 | Met on the working tree; the orchestrator repeats it on the commit |
| AC-9 (device) | Open, the orchestrator's |
| Runtime claims | Eight, each with an adequate probe |

**Reviewed state.** HEAD `7ffe5ffd`. `app/build.gradle` has blob `82cc027eb313c39f774b33c440972c0ef26ecd74`, numstat `7 1`. It is the only tracked file that differs: no source, test, other build file or file under `gradle/` does. `sdlc/.skill-context.json` is untracked, belongs to the framework, and does not go into the commit.

## Findings

### Blockers

None.

### Warnings

| Id | Severity | Place | Finding | Why it matters | Fix and owner |
|----|----------|-------|---------|----------------|---------------|
| W-1 | Low | `implementation-log.md:554-556`; `U-073-runtime-libraries-latest-stable.md:192`, `:194`; `BUG-038-…md:58`, `:99`, `:106`, `:113`, `:120` | The log's hand-overs do not mention that every line of `app/build.gradle` from old line 190 on moved by six. The contract verification named the two pointers in U-073. **BUG-038 (open) holds five more places that nobody has named** | U-073's AC-16 and AC-18 and BUG-038's items 3 and 9 to 12 send their reader to the wrong lines | At the close, the orchestrator corrects the pointers in the table below |
| W-2 | Low | `app/build.gradle:190-195`; `implementation-log.md:554` | The comment protects its own block only. An eager line anywhere else would lose the option in the same way: in the root `build.gradle`, for a supertype such as `AbstractCompile`, or through `tasks.all` or `tasks.whenTaskAdded` | The author of such a line has no reason to read this comment, and no test fails | Add one sentence to the hand-over text: "The same happens if any other build line configures `JavaCompile` tasks, or a supertype of them, eagerly." Home: U-073's note, and BUG-039 as a build debt. No edit of the comment is needed now |
| W-3 | Low | `plan.md`, section 9a, `count` and step 6 | The error words of the device step do not include WorkManager's own messages for a worker that cannot be made: `Could not create Worker` (`WorkerWrapper`) and `Could not instantiate` (`WorkerFactory`), both present in the 2.9.1 classes | If the restored form broke worker creation, the count would show only a missing success, which step 6 "records and fails nothing" | At AC-9 the orchestrator also searches the log of step 6 for these two texts, expected 0 |

- W-1 — Classification: defer-justified — the pointers stand in other stories' files, which this story does not edit; the orchestrator corrects them at the close.
- W-2 — Classification: defer-justified — ruling 178 chose the comment as the only guard, no such line exists today, and the added sentence belongs in the hand-over text.
- W-3 — Classification: defer-justified — it concerns the device step, which the orchestrator runs after this review; no file of the change is affected.

**Pointers for W-1:**

| Document | Old | New |
|----------|-----|-----|
| U-073, AC-18 | `:203` | `:209` |
| U-073, AC-16 | `:217-229` | `:223-235` |
| BUG-038, item 3 | `:192` | `:198` |
| BUG-038, item 9 | `:271-276`, `:321-324` | `:277-282`, `:327-330` |
| BUG-038, item 10 | `:298-299` | `:304-305` |
| BUG-038, item 11 | `:495` | `:501` |
| BUG-038, item 12 | `:499` | `:505` |

BUG-037 names `:190` and `:190-205` as the state before the fix; those stay as history. BUG-039's pointers all lie above line 190 and still hold.

### Observations

| Id | Severity | Place | Observation |
|----|----------|-------|-------------|
| O-1 | Informational | `app/build.gradle:191-192` | The comment states the order inside Hilt's plugin as fact. That order is read in the plugin's source, not observed; that nothing else realises the task early is inferred. The log says so, the comment does not. The plan review accepted this (F-9) |
| O-2 | Informational | `implementation-log.md:27` | "All 35 comparison checks" is loose. There are 35 verdict lines, but some are not before-and-after comparisons (section 8). No result changes |
| O-3 | Informational | `evidence/tools/u087_check.py`, modes `cov` and `wire` | `cov` skips a line whose first word it does not know, and does not compare its own count with the input's total. `wire` would also let `FlowSyncStateRepository` and `ProvideMailTransportFactory` disappear. Neither happened: 6 of 6 lines were judged, and the four missing rows are the expected ones |
| O-4 | Informational | `evidence/` | The full component, `mapping.txt` and the dex dumps are only in the work folder. A reader of the repository can check hashes, counts, eleven lines and the wiring table, but cannot make the table again. QA's own gate can |
| O-5 | Informational | `implementation-log.md:451-465` | The failing compile was run for the debug task. For the release task the rule rests on its equal argument list, which holds both flags |
| O-6 | Informational | `implementation-log.md:531` | The release app was not started after the change. The log says so. Section 6 says what assurance there is |

- O-1 — Classification: defer-justified — already accepted at the plan gate; the outcome the comment warns of is observed.
- O-2 — Classification: defer-justified — wording of a log whose evidence file shows the 35 lines.
- O-3 — Classification: defer-justified — no effect on this story's results; matters only if the tool is used again.
- O-4 — Classification: defer-justified — raw build output is kept out of the repository by the engagement's practice.
- O-5 — Classification: defer-justified — equal arguments settle the release task.
- O-6 — Classification: defer-justified — the owner's build on the device is a debug build, and ruling 178 excludes a release install.

## 1. The Change

**The body is unchanged.** I compared the committed file with the working file: the first 189 lines are equal, and everything after the changed line is equal. There are no CR characters.

**Nothing in the body depends on when it runs.** It uses `it.name`, which is fixed at registration, and assigns a literal list to `options.compilerArgs`. It reads no script variable, no `android` property, no other task and nothing from `afterEvaluate`.

**The assignment replaces nothing in either form.** In Gradle 9.9.2 a registered task takes over the container's actions first and adds its own configuration after them (constructor of `AbstractDomainObjectCreatingProvider`). The block therefore runs before the plugins add their arguments. The readings agree: `-Werror` and `-Xlint:unchecked` stand first in all four non-test lists.

**The two forms cover the same tasks.** Both register the same action for the same type filter. The eager form additionally subscribes to the type, and `SortedSetElementSource.addPending` then realises a matching task at once (byte code read).
The one edge is a task that is registered and never realised: it is no longer configured. That is harmless, because reading a task's options through the container realises it and runs the action. I found nothing in the build files that reads options in another way.

**The comment.**

| Sentence | True? |
|----------|-------|
| The eager form configures each task when it is registered | Yes, by Gradle's byte code |
| Hilt's tasks copy the options before the plugin has added its own | Yes, by the plugin's source: the copy is at `HiltGradlePlugin.kt:335-339`, and the two callbacks are set up at `:107` and `:108` (O-1) |
| The component has no `SwitchingProvider` and creates its factories at the start | Yes, observed |
| No test or gate notices | Yes: 1017 tests and all floors passed in both forms |
| Count the lines; 0 means lost | Right count and right path, for both variants. A missing file is not a 0, and the count must follow a fresh build |

## 2. Other Eager Configuration

None of these realises a `JavaCompile` task today.

| Place | What | Can it realise Hilt's task? | Risk |
|-------|------|------------------------------|------|
| `app/build.gradle:257-266` | `afterEvaluate` with `tasks.named('testDebugUnitTest')` | No, one test task. An edit here that asks for a compile task by name is a candidate for trouble | Low |
| `app/build.gradle:270`, `:324` | `task jacocoTestReport`, `task jacocoTestCoverageVerification` | No. They are created eagerly themselves, but name other tasks as text and class folders as paths | Low |
| `build.gradle:48` | `task clean` | No | None |
| `metadata/build.gradle:1` | `task lint` | No, another project | None |
| `build.gradle:26` | `tasks.withType(Test).configureEach` in `allprojects` | No, already lazy. **The likeliest place for a later eager line that reaches `:app`** | Low |
| `build.gradle:53` | `tasks.named('updateDaemonJvm')` | No | None |
| `k9mail-vendored/build.gradle`, `settings.gradle` | No task configuration | No | None |

There is no `tasks.all`, `whenTaskAdded`, `getByName`, `findByName`, `matching` or `tasks.each`.

**The cure is right but not robust by itself.** It removes the one early access; it does not make Hilt's plugin independent of the order. An eager subscription to `JavaCompile`, a supertype, or all tasks brings the loss back, because the subscription test is `isAssignableFrom`. Home: W-2.

## 3. The Diagnosis

I read the three saved argument lists myself.

| Task | Before | After | Difference |
|------|--------|-------|------------|
| `hiltJavaCompileDebug`, `hiltJavaCompileRelease` | 6 | 10 | the four below |
| `compileDebugJavaWithJavac`, `compileReleaseJavaWithJavac` | 9 | 9 | none, order included |
| `compileDebugUnitTestJavaWithJavac` | 7 | 7 | none, order included |

**The four added arguments,** all from `HiltCommandLineArgumentProvider`:

1. `-Adagger.fastInit=enabled`
2. `-Adagger.hilt.android.internal.disableAndroidSuperclassValidation=true`
3. `-Adagger.hilt.android.internal.projectType=APP`
4. `-Adagger.hilt.internal.useAggregatingRootProcessor=false`

Numbers 2 and 4 were there already and now stand twice with equal values. The first six arguments are the same in the same order, so nothing is gone. No JDK image argument was added. All four are allowed by AC-4 (a).

- **Control:** both flags are shown for `compileDebugJavaWithJavac`, and for the release task as well.
- **The reading disturbs nothing:** all five tasks are `UP-TO-DATE` in the readings after both gates (`I0-args-check.txt`, `I2-args-check.txt`). The equal component hashes stand in the log (`:416-417`), not in an evidence file.
- **The check can fail:** right after the edit both Hilt tasks ran (`EXECUTED`), while the two main compile tasks stayed `UP-TO-DATE` (`I2-switch-args-check.txt`).

## 4. The Form and the Wiring

- **Counts:** 614 lines and 0 before, 722 and 18 after. Debug and release have the same hash in each state. The eight scoped names are the same.
- **17 bindings became 13.** The four rows "only before" are the application context, `BackupWorker`, `RestoreWorker` and `BackupTriggerWorker`. In the eager form each had a provider field of its own. In the fast-init form the component writes the context and the workers' constructor calls directly where they are needed. All four still appear in the dependency lists, in the same order, so no binding is lost.
- **Maps and injections:** the three workers under their full names, each with its own factory; the view-model map; `App`'s four injections. All equal.
- **The comparison with I3 is plausible.** The eleven recorded lines are equal, line numbers included. The four differing lines (596, 604, 606, 610) hold only two method names that Hilt 2.60.1 writes longer.

## 5. Behaviour When the App Runs

**No first execution moves.** This rests on three things:

- **The saved lines of both forms:** every scoped binding is wrapped in `DoubleCheck.provider(…)` before and after.
- **Dagger's source:** `DoubleCheck` calls what it wraps only at the first `get()`. Creating a factory runs no code of the app.
- **The app's constructors and `@Provides` methods,** which I read: they store references, look up the default settings file or create two flows. None registers a listener, calls the scheduler, creates a channel or opens the encrypted store. Those acts stand in `App.onCreate()`.

At the start `App` asks for the state repository, the settings, the worker factory and the scheduler, and the scheduler brings the secret store. This is the same in both forms.

**Workers.** The path is the same: `HiltWorkerFactory` finds the class name in the map, gets the assisted factory and calls its `create`, which calls the same constructor. The assisted factory object itself is now made at first use and held in a `SingleCheck`; before, it was made at the start. It holds no state of a run.

**Threads.** `DoubleCheck` locks in both forms, so a shared object is made once. `SingleCheck` does not lock: two workers starting together could make two factory objects for a moment. That is harmless, because each only passes on to the shared providers.

## 6. R8 and the APKs

**Equal, compared again by me:** both kept-name lists, seeds, rules, both packaged manifests, the merged debug manifest, the KSP file list and the debug entry list. In the usage list 45 lines are added and 12 removed, all of generated factories of the app. The release APK's two renamed service entries keep their contents.

**The statement on `androidx.hilt.work.WorkerFactoryModule_ProvideFactoryFactory` is right and harmless.**

- The evidence shows a change in the class facts only, no method, and `dagger.internal.Factory` is gone from the release dex.
- `Factory` is an empty interface that extends `Provider`, so no method is lost.
- I searched the class files of `dagger`, `hilt-android`, `hilt-core`, `hilt-common`, `hilt-work` and `work-runtime`. The interface is named only as an implemented interface, never in a cast or a type test. None of the four main ones (`dagger`, `hilt-android`, `hilt-work`, `work-runtime`) holds its name as text for reflection.
- The component calls only the static `provideFactory`, so no object of this class is needed.

**What speaks for the release app starting:** its component source is identical to the debug one, whose start runs in the unit tests; `-dontoptimize` is in the rules (`app/proguard-rules.pro:57`); all 26 manifest classes keep their names; the workers' names are in the dex as before; the new form uses no reflection.
**What is missing:** nobody has started the release APK since this change.

## 7. Tests, Coverage, Inventory

- 1017 tests, 0 failures, 0 errors, 2 skipped in both gates, with identical case lists.
- 472 classes in both lists. Exactly three lines of that list differ.
- **Why the three `$InstanceHolder` lines fell:** each holds the single instance of a factory without dependencies, and is loaded only when the factory's `create()` runs. The eager form called it in `initialize`; the fast-init form calls the constructor or the module method directly. This is generated code, all floors hold, and it also shows that the tests run the app's real component.
- **The failing compile:** both messages are there, at the call and as the `-Werror` error. The fingerprint of the checkout is equal before and after (`ts-b vs ts-a exit=0`).

## 8. Tools and Init Script

**The init script only reads.** It registers two listeners on the task graph and touches no task container, action or option.

**Blind passes.** The file comparison refuses missing or empty files. `r8` and `dex` need at least 100 classes, and `dex` also needs the component among the differences. `args` needs complete readings and the control. `cov` needs a complete input. Gaps without effect here: O-3.

**`good=35`.** I counted 35 verdict lines in `I2-compare.txt`, and none is bad:

| Group | Lines |
|-------|-------|
| Tests and coverage | `t-I2`, `I2-cases`, `I2-count`, `bound`, `coverage-ruled` (5) |
| Arguments and warnings | `arguments`; `kotlin-warnings` and `javac` for I0 and I2; `new-warnings` (6) |
| R8 | `kept-names`, `kept-names-all`, `seeds-core`, `seeds`, `configuration-norm`, `rules`, `closure`, `mapping-and-usage` (8) |
| Manifests and files | `ksp-files`, `backup-descriptor`, `manifest-debug`, `manifest-release`, `merged-debug`, `merged-release`, `pairs` (7) |
| APKs | `apk-debug`, `apk-release`, `vcs`, `dex-debug`, `dex-release` (5) |
| Component | `workers`, `wiring`, `comp`, `form` (4) |

Not before-and-after comparisons: the two I0 warning lines (the baseline's own state), `rules`, `closure` and `form` (the changed build alone), and `bound` (against U-071).

**The two inexactnesses weaken nothing.** The 33 Kotlin warnings and the javac lines are the same in both gates; sorted, the lists are identical. The move to the background came after Gradle had ended, and both gate logs end with `exit=0`.

## 9. Runtime Claims Verified

The inventory was read; no escape hatch is used, and no probe wrote into another repository.

| # | Claim | Probe adequate | Seen the other way | No wider than its probe |
|---|-------|----------------|--------------------|--------------------------|
| 1 | The option is missing before, there after | Yes, real tasks after a real gate | Each reading is the other's | Yes; the reason is marked as read |
| 2 | The reading disturbs nothing | Yes | Both Hilt tasks ran right after the edit | Yes |
| 3 | Fast-init form, same wiring | Yes | Baseline; five wrong components in planning | Yes, read from generated text |
| 4 | The form is in the debug dex and the release mapping | Yes | 0 at the baseline | Yes |
| 5 | An unchecked warning still fails the build | Yes | Run 4 compiles without the call | Yes, with O-5 |
| 6 | Other tasks' arguments equal, none lost | Yes | The Hilt lists differ in the same comparison | Yes |
| 7 | Only allowed classes differ | Yes | The component is found; app classes stopped it in planning | Yes, with its stated limits |
| 8 | Same cases, only ruled coverage lines | Yes | One further line stopped it in planning | Yes |

**Completeness:** no criterion with run-time behaviour lacks an entry. AC-9 is the orchestrator's. "Not claimed" is right in all seven points.
**UNVERIFIED (escape-hatch) claims:** none.

## 10. What Follows

- **Stories that raise Hilt or the Android plugin:** the hand-over text is right. Add the sentence of W-2. 18 of 722 changes when a binding is added or removed; only 0 means lost.
- **Story U-073:**
  - Its baseline is made at its own start, so it already holds the new form.
  - Most of the app's generated factories, and `dagger.internal.Factory`, are now absent from the release build. That is normal, not a loss through a library raise.
  - It should take the count at its start and end. It costs nothing.
  - Its device runs create `BackupWorker`, and the restore if it is allowed, through the changed component. That covers what this story could not.
  - Its two line pointers: W-1.
- **BUG-037:** can close. AC-1 to AC-4 are met and AC-6 did not apply; AC-5 follows the device step. Its "Inferred, not confirmed by any build" needs a dated note with the two readings.
- **BUG-039:** no item is touched. W-2 adds one line.
- **The device step (AC-9), besides the times:**
  - no crash and no Hilt error at the first start after each installation of the changed build;
  - the main screen opens, because it is the only user of the view-model part of the component;
  - in step 6, one `BackupWorker` start with a success, and 0 of the two texts in W-3;
  - `RestoreWorker` and `BackupTriggerWorker` are not exercised there. Say so in the record.

## Checklists

- [x] Follows existing patterns (`build.gradle:26` already uses `configureEach`)
- [x] DES-MODERNIZATION-014, D3: `-Werror` and `-Xlint:unchecked` kept, no suppression added
- [x] No test needed or allowed (AC-7, ruling 178)
- [x] Integration: the block reaches Hilt's tasks, shown by the readings; the form reaches both APKs
- [x] No signature, interface or registry changed; worker class names unchanged (CNTR-MODERNIZATION-004)
- [x] Replacement check: not applicable, nothing was deleted or rewritten

## What I Checked and How

- **Read in full:** the story, the implementation log, the three gate reports, `app/build.gradle`, `build.gradle`, the other build files, the eight Hilt module files, the three tools, U-072's shell functions, BUG-037.
- **Read in part:** the plan (its reasoning, steps, claims, decision rows D1 to D4, device step and self-test), `App.java` from line 60 to the version helpers, the injected constructors, story U-073 and BUG-038 (the lines that name the build file), BUG-039 up to item 7.
- **Compared again myself:** the build file before and after, the argument lists, the coverage class list, case list, warnings, kept names, seeds, rules, manifests, usage and release checksums.
- **Read in class or source files:** Gradle 9.9.2 (`withType`, `all`, `configureEach`, the subscription, `addPending`), Hilt's plugin 2.60.1, `DoubleCheck`, `SingleCheck`, `Factory`.

## What I Did Not Check

- No Gradle, build, test, device or network. The evidence is the developer's; I did not repeat a run.
- The APKs, dex files, mappings and full components: they are in the developer's work folder. For them I rely on the saved outputs.
- The Android plugin's order of callbacks, and that no other plugin configures these tasks early: taken from the depth check.
- DES-MODERNIZATION-014, DES-MODERNIZATION-008, REQ-MODERNIZATION-015 and CNTR-MODERNIZATION-004 themselves: taken from the passages quoted in the contract verification.
- U-071's reused tools beyond how they are called.

## Phase Completion Report
---
story_id: "U-087"
phase: "review/code-review"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-087/review-code.md"
story_status: "in-progress"
current_build_phase: "review"
blockers: 0
warnings: 3
errors: []
notes: "The one-line change is right and its effect is shown by adequate probes; no blocker. Three Low findings for the orchestrator: line pointers in U-073 and BUG-038, one sentence for the hand-over, two log texts to search for in the device step."
---
