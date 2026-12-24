---
artifact_type: gate-result
gate: expert-depth-check
gate_id: "expert-depth-check"
checkpoint: plan-gate
story_id: "U-087"
verdict: PASS
verdict_detail: "PASS with recommendations (0 must, 2 should, 7 could)"
severity: warning
iteration: 1
agent: "Solution Architect (separate instance)"
timestamp: "2026-12-24T05:45:00Z"
artifact_reviewed: "sdlc/artifacts/build/sprints/sprint-025/U-087/plan.md (iteration 1, working tree, blob 4f63cb47230f7f515e7357db5b50c03d0fe6b381)"
base_commit: "c0c27c61"
blockers: 0
---

# Gate Report: expert-depth-check — U-087

## Verdict: PASS with recommendations

The diagnosis is right by the classes, the reading works on Gradle 9.9.2, and the "does not disturb" proof is not blind. Nothing has to change before the build.

Two statements would claim more than their evidence shows:

- **S-1:** with no effect at all, the start-time rule prints "larger than the device varies" in about 4 of 10 measurements.
- **S-2:** the dex comparison does not see annotations or the contents of switch and array tables, and the log would not say so.

Both are wording; neither changes a tool blob or a Gradle run.

## 1. What I did

- **Read in full:** the plan, the story with its notes, `app/build.gradle`, `build.gradle`, `gradle.properties`, and Hilt's `HiltCommandLineArgumentProvider.kt`, `Tasks.kt` and `Variants.kt` (2.60.1 sources). `HiltGradlePlugin.kt` from line 60 on.
- **Read in part:** Android plugin 9.5.1 sources (`JavaCompileUtils.kt`, `JavaCompile.kt`, `OperationsRegistrar.kt`, `VariantManager.kt`, `AnnotationProcessorImpl.kt`); U-072's `s72.sh`; evidence of U-071 and U-072. That 9.5.1 equals 9.5.2 here is the plan's statement; I did not repeat that comparison.
- **Read as byte code:** Gradle 9.9.2 (task container, event register, task graph, task executor, `CompileOptions`, the deprecation listener), Hilt's compiler options, KSP's plugin.
- **Ran in a scratch folder outside the repository:** the plan's three files extracted (blobs as stated); `javac` of JDK 25 on two tiny files; a simulation of the start-time rule; `dexdump` on a copy of the debug APK's dex files; a collision count on the present `mapping.txt`.
- **Not done:** no Gradle, test, device or network. Android behaviour in section 8 is general knowledge.

## 2. Point 1: the diagnosis

**It is right.** Each link, as I found it:

| Step | Found in | State |
|------|----------|-------|
| `withType(Class, Closure)` calls `all`, which registers an eager action and subscribes to the type | `DefaultDomainObjectCollection`, `DefaultCollectionEventRegister` | read |
| A task registered with a subscribed type is realised at once | `SortedSetElementSource.addPending`: `isSubscribed`, then `realize` | read; the plan does not name this class |
| Actions of the build script run before the task's own configuration, in both forms | constructor of `AbstractDomainObjectCreatingProvider` | read |
| Hilt's task copies the variant's providers **once**, while it is configured (`filter … forEach … add`); it holds no live link | `HiltGradlePlugin.kt`, `configureJavaCompileTask` | read |
| The provider is added by the callback of `configureProcessorFlags()`, registered after that of `configureAggregatingTask()` | the same file, `configureHilt` | read |
| The Android plugin runs the callbacks of a variant in the order of registration | `OperationsRegistrar.executeOperations`, `VariantManager` | read |
| Its own compile tasks take the variant's list later, after all callbacks, and lock it | `configurePropertiesForAnnotationProcessing` | read |
| The option is on by default; a set property counts only as `true` | `isFastInitEnabled()` with `toBoolean()` | read |

**Does `configureEach` cure exactly this?** By the classes, yes: it registers a lazy action and does not subscribe, so `addPending` no longer realises the task. What remains inferred is that nothing else realises `hiltJavaCompile*` between the two callbacks.

**Is there another eager access?** Not in the build files. `withType(Test).configureEach` and both `tasks.named` are lazy. The JaCoCo tasks and `clean` are created eagerly but are not of type `JavaCompile`. `afterEvaluate` touches only the test task. There is no `whenTaskAdded`, `tasks.all` or `matching`.
In the plugins I searched for `JavaCompile` beside container calls. KSP's hit is `withType(…).named(…)`, which is lazy. Kotlin's hits are in classes for other project kinds by their names (not read further). So a failure of the cure (D7) is unlikely.

**Would I1 show another culprit?** No. It shows that the option is missing, not who configured the task. D7 then ends without a name. That is what the story wants (one cure), and one early reading does not refute the cause.

The Hilt task for unit tests exists as well: see C-1.

## 3. Point 2: the reading

**It works on this Gradle.**

- `beforeTask(Closure)` and `afterTask(Closure)` exist in 9.9.2, marked deprecated. Registering one notifies the deprecation listener, which warns only under a condition (`shouldNagAbout`); with the configuration cache it would be reported as a problem. The runs use `--no-configuration-cache` and no `--warning-mode fail`, so the worst case is one warning line.
- `beforeExecute` is called in `DefaultTaskNodeExecutor` **before** Gradle checks `onlyIf`, empty sources or up-to-date state. It is called for a task that ends `UP-TO-DATE`.
- `getAllCompilerArgs()` joins `compilerArgs` and each provider's `asArguments()`, in that order. It builds a new list and changes nothing. It is `@Internal`, so reading it is no input.
- The providers on the five tasks only read. The Android plugin's provider for Room reads a file of an earlier task, and the JDK image needs a transform: both are ready at `beforeTask`, not at `whenReady`. The plan is right to reject its candidate C.
- A `doFirst` would add a task action, and actions are part of what Gradle compares. The plan is right to reject candidate B.

No alternative is needed.

## 4. Point 3: is the "does not disturb" proof blind?

**No.** `getCompilerArgs()` is `@Input` and `getCompilerArgumentProviders()` is `@Nested`. All five properties of Hilt's provider are `@Input`, `enableFastInit` among them; the JDK image provider has two `@Classpath` properties. A changed argument therefore makes the task run again. Run 3 shows exactly this, and the component's hash is a second, independent leg.

**Can D4 stop falsely?** Hardly. The init script adds no input, action or class path to the five tasks. A stop would need an earlier task to give another output in the second run. The plan has seen two of the five up to date, and says so.

## 5. Point 4: what the form changes besides the component

| Subject | Expectation |
|---------|-------------|
| The eight scoped bindings | The same: U-071's I3 and I4 extracts name the same eight fields |
| `_Factory` classes, `Hilt_*` classes | Same source in both forms: KSP generates them, and the KSP tasks get the option already today, by a route of their own. Only who calls them changes |
| Worker map | Still a map of providers, built when `App` is injected. Today each entry is an `…_AssistedFactory_Impl`. In the fast form it is a small anonymous factory from the switching provider, wrapped in `SingleCheck` (general knowledge of Dagger; it fits the 6 nested classes the plan counted at I3). The worker is created by the same constructor when WorkManager asks |
| Debug = release | Yes: same sources, same options |
| R8 | `proguard-rules.pro` has `-dontoptimize`: no class merging, no inlining. Differences come from shrinking and renaming only, so the prediction "only component, factory and `dagger.*`" is safe |

**Leaving out R8's running number (SC-1) is sound.** The hash and the suffix stay in the name, and the dex comparison covers the code. A hidden change would need two lambdas of one class that differ only in the number. The present `mapping.txt` has 106 such lines and no collision.

One sentence of the plan about failures is wrong: C-3.

## 6. Points 5 and 6: the failing compile and the power of the comparisons

**The compile (AC-4 (b))** is right. JDK 25's `javac` on the plan's three lines, with `--release 17`, printed `U.java:3: warning: [unchecked] unchecked call to add(E) …` and `error: warnings found and -Werror specified`, exit 1. A new file is safer than a line in an existing one. KSP and Kotlin run first in the copy; both need only the Gradle user home, and U-072 measured 40 s.

**Repeated options** are harmless: `javac -Werror` with the same `-A` option twice exits 0. `projectType` is among the options Hilt's processors declare, so C-9 holds.

**What the comparisons do not show:**

- order, `-parameters`, source and target level, and the JDK image argument **are** seen by `argdiff`;
- `--system` is not expected at the Hilt tasks. The Android plugin adds it to its own tasks, not to the list Hilt copies from. C-10 is right, and allowing it is harmless;
- KSP is not touched by the block, and kapt is not used;
- the dex comparison leaves out three things: S-2.

## 7. Point 8: cost and order

The order is forced by the proof: "up to date" needs an undisturbed build before it. An earlier reading would cost one more run and save little: a gate took 1 min 39 s to 3 min 7 s in the last stories, not ten minutes. The warning recorded at U-072 already shows that the variant holds the option. **I would not change the order.**

## 8. Point 7: the start-time step

- **Size of the effect.** Both forms create the providers in `initialize`; the fast form mainly saves loading one class per factory. For about 15 factories that is probably far below the scatter of `TotalTime` on an emulator (inferred). "Not distinguishable" is the likely result.
- **The rule for reading it** is too weak for its second sentence: S-1.
- **The order before, after, before, after** is good: under a steady drift the "after" shift is half of what the two "before" medians show.
- **`am kill`** acts on background processes only; HOME and the wait provide that. A pending job does not keep the process, but a job that falls due starts it again. Switching auto backup off covers this, and `pids` plus `LaunchState: COLD` detect the rest.
- **`run-as … kill -9`** works on a debuggable build, because it runs under the app's own user. I expect the same on Android 16; the trial decides.
- **`install -r`** with the same version code and signature succeeds and keeps the data. Leaving out the first start is right: the package-replaced receiver may already have started the process, as at U-071.

## 9. Recommendations

### Must

None.

### Should

**S-1. Section 9a, step 5 (the summary script and the record).** With four series and no effect, `abs(d) > noise` is true in 39 % of cases (200,000 simulated measurements, equal and independent scatter of the medians). Taking the larger of the two repeat differences lowers this to 22 %. Two changes:

- in the script, `noise = max(abs(m['before-1'] - m['before-2']), abs(m['after-1'] - m['after-2']))`, printed as `medians of the same build differ by up to`;
- in place of `; larger than the device varies`: `; larger than two series of the same build differed here. With no effect at all this still happens in about 1 of 5 measurements: no proof of a difference`.

The criterion's own rule stays met, because a difference it calls "not distinguishable" is still called so. Add to "Not claimed" in section 5: "that a difference in the start times, in either direction, is caused by the form".

**S-2. Section 5, claim R7 and its skeleton (`**Limits:**`), and section 4.0, "Equal for an APK means".** The tool calls `dexdump -d`. This prints no annotations, and the tool drops the column that holds the contents of `packed-switch`, `sparse-switch` and `fill-array-data` tables (only their size is compared; the app's own classes have 67 matching lines). No tool change is needed: the sources, KSP outputs and compiler arguments are compared separately. Replace the limits line with: "**Limits:** not compared: debug information, annotations, and the contents of switch and array tables (only their size). That these are equal follows from equal sources, equal generated files and equal compiler arguments, not from this comparison."

### Could

**C-1. Section 4, I3 step 1, AC-4 (a), and the log.** Hilt also registers `hiltJavaCompileDebugUnitTest`. The gate runs it as `NO-SOURCE` (22 lines in U-071's and U-072's evidence), and the block's change reaches it too. Add: "`hiltJavaCompileDebugUnitTest` is not read: it has no source (`NO-SOURCE` in both gates), so its arguments have no effect. If a gate shows another outcome, record it."

**C-2. Section 5, "Read (not observed)".** Run 3 observes more than the plan claims: the line `from …HiltCommandLineArgumentProvider 4` appears at both Hilt tasks, where it was absent at I0. Add to R1: "The provider itself is absent at both Hilt tasks before the edit and present after it (`from` lines); only the reason for the order is read."

**C-3. Section 11, row "Reliability".** The first sentence is wrong. In neither form does creating a factory create the object, so the moment of a failure does not move. Replace with: "Objects are created at first use in both forms; only the way the providers are made differs."

**C-4. Section 11, row "Performance efficiency".** Replace the first half with: "One switching provider class replaces the separate factory classes, so fewer classes are loaded at the start; the providers themselves are still created there."

**C-5. Section 7, row D7.** Add: "The report says that the readings do not show who configured the task early; finding that out is a new step, and the orchestrator's decision."

**C-6. Section 4, I2 step 2.** If run 3 ends well but a Hilt task still lacks the option, the gate of run 4 can hardly change that. Allow the short way: "If both Hilt tasks ran and the option is missing, the developer may leave out the gate and go to D7 with this reading." AC-2 names `clean`, so this needs the orchestrator's word.

**C-7. Section 1.3, link C-1.** Name the class that realises the task: `SortedSetElementSource.addPending` (`isSubscribed`, then `realize`).

## 10. Scratch work

Everything lies in one folder outside the repository. One of my shell calls was refused by the harness's safety check because it held a recursive delete of a scratch folder. It did not run; I repeated the reading without any delete, and nothing was removed by it. The repository has no change from me except this file.
