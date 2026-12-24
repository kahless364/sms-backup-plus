---
artifact_type: plan
story_id: "U-087"
gate_id: "planning"
checkpoint: "planning"
verdict: "PASS"
agent: "Solution Architect"
timestamp: "2026-12-24T05:50:57Z"
iteration: 1
amendment: "A1"   # after the plan gates, 2026-12-24
base_commit: "c0c27c61"   # HEAD at planning; the start commit is read at I0
contracts_verified:
  - CNTR-MODERNIZATION-004
risks_identified: 10
---

# Implementation Plan: U-087 — The Hilt Component Is Back in Its Fast-Init Form (BUG-037)

**The change:** one line of `app/build.gradle` (`tasks.withType(JavaCompile) {` becomes `tasks.withType(JavaCompile).configureEach {`) and six comment lines above it. **The work** is to show, before the edit, what the Hilt compile tasks receive; after it, that they receive the option; and that nothing else moved.

**Six Gradle runs (three if ruling 180's short way is taken), one developer session** (it may be divided after I1 or I2). The developer commits nothing. If the form does not come back, the edit is taken back and the story stops; there is no second cure.

| Step | Changes | Gradle runs | Shows |
|------|---------|-------------|-------|
| I0 | nothing | 1 gate, 2 reading | start state; every "before" record |
| I1 | nothing | none | the cause fits, or stop |
| I2 | `app/build.gradle` | 3 reading right after the edit, 4 gate, 5 reading | the cause confirmed, or edit back and stop |
| I3 | nothing (a scratch copy) | 6 failing compile | AC-3 to AC-7, IC-1 to IC-3 |
| I4 | nothing | none | AC-8, log, APKs for the device step |

## Amendment A1 (after the plan gates, 2026-12-24; rulings 179 and 180; before the build)

Plan review, contract verification and depth check: PASS, no blocker, no "must". **Ruling 179** accepts SC-1 to SC-5 as recommended. **Ruling 180** allows the short way of C-6. Nothing asked for is declined. **The edit of `app/build.gradle` and its end blob `82cc027e…` are unchanged.** The sections below are corrected in place.

### A1.1 Findings

| Finding | Taken | Place |
|---------|-------|-------|
| Plan review F-1: exit 1 is not always a refuted cause | Yes. D7 needs `fast-init=0` in a complete reading, `SwitchingProvider=0`, or a Hilt task that fails to compile. **The tool did not tell the two apart; it does now:** a line `answer=expected`, `contrary` or `none`, and exit 3 for "contrary", exit 1 for any other stop | I1; I2 steps 2 to 4; D3, D4, D6, D7, D8a; `args`, `comp` |
| F-2, ruling 179: the range of `activity` | Yes: 188 to 198 of 1008 if only the ten named lines differ | `cov`; D15; 9.2 |
| F-3: the device log loses its beginning | Yes: one log per start and per installation, each with its own mark and counts | 9a, shell and steps 4, 5 |
| F-4: the screen may be off | Yes: `wake` | 9a |
| F-5, depth check S-2: limits of the dex comparison | Yes, the reviewer's line word for word | 4.0; section 5, R7 and skeleton; 11 |
| F-6: what Gradle tracks | Yes | 2.3 |
| F-7: an old log could be judged | Yes, for `read87`, the gate (`gate87`, new) and `inject87`: each stops if its log exists or its run was not usable | `s87.sh`; I0, I2, I3 |
| F-8 (a) `logs/I0-gates.log`; (b) commit list; (c) SC-1 to SC-5 | Yes. (b): the orchestrator commits `plan.md` and the three gate reports before the build, so the list names what the build produces | 6; 8; 9.2 |
| F-10, F-12 (observations) | Yes: differences are listed by class, and the log says so; one line in the init script's header | I3 step 1; 3.2 |
| F-9, F-11 (observations) | Nothing was asked | - |
| Contract verification R-1: the wiring inside the component | Yes, by a small reading, mode `wire`; it is exact enough (A1.2) | 3.2; I3 steps 1, 2; D13a; R3; 11 |
| R-1, as corrected: I3's full file | Yes, as an optional input; never a condition | 4.0; I3 step 2 |
| R-2, R-3: sources of the compiler rule and of the class names | Yes | 11; I4 step 3 |
| R-4: the two flags at the release task | Yes | I1 |
| R-5: `App_HiltComponents` classes apart | Yes | I3 step 1 |
| Depth check S-1: the rule for the start times | Yes, formula and wording word for word | 9a step 5; section 5, "Not claimed" |
| C-1 to C-5, C-7 | Yes, as worded | I3 step 1; R1; 11 (two rows); D7; 1.3 |
| C-6, ruling 180 | Yes. **Its condition is narrower than the likeliest refuted case:** if the edit changes nothing, the arguments stay equal and Gradle finds the Hilt tasks up to date; then they did not "run" (SC-6) | I2 step 2; 9.2 |
| Cost: a recent gate takes 1 min 39 s to 3 min 7 s | Yes. The plan named the upper figure only | I4 |

### A1.2 The wiring table

The mode `wire` reads the two saved components, before and after, of both variants. It follows each provider to what it makes, whether the text is a factory's `create(…)` or a case of a `SwitchingProvider`, and writes one row for each: what is made, the scope, the dependencies in order. The three assisted factories (with the worker each one makes and that worker's dependencies), the worker map (key and factory), the view-model map and `App`'s four injections follow. A dependency that is the one shared instance carries a `*`, so that a scoped binding replaced by its unscoped source shows.
**Expected: the same dependencies in the same order.** The table needs only this story's own files. An expression the reading does not know ends it as `BLIND`; nothing is guessed. **It was tried on U-071's saved I4 and I3, the two forms:** 17 bindings before, 13 after, no difference; the four that have no field of their own in the fast-init form are the application context and the three workers, and stand in the lists of those who use them. It stopped on each of five wrong components, among them the gate's own case (one worker mapped to another worker's factory), which `comp` passes.

### A1.3 Blobs and counts

| Item | Before | Now |
|------|--------|-----|
| `u087_check.py` | `e30ee9f2…` | `c1645f2c0ada27d8be292f2c1b394a0986973a0f` |
| `s87.sh` | `3d11c8b2…` | `2cae7650b93aa5a589c3c988ad8d5ccc3781c3b7` |
| `u087-read.init.gradle.txt` | `da023566…` | `928bd6dccb90c1f9069f1f0c8fc8174359ca1225` (one comment line) |
| `app/build.gradle`, end blob; numstat | `82cc027e…`; `7 1` | unchanged |
| `good=` in I3 step 1 | 34 | **35** |
| Evidence files | 77 | **78** (`I2-wiring.txt`) |
| Gradle runs; sessions | 6; 1 | 6, or 3 by ruling 180's short way; 1 |

### A1.4 Self-test of the changed parts: section 10, rows T12 to T18

## 0. Binding Inputs

The story in full, its orchestrator notes of 2026-12-24 first (rulings 177, 178); rulings 179 and 180; BUG-037; rulings 131, 133, 136, 138, 140 to 142, 154, 164; Records 14, 20, 54, 56, 62 to 74. Short names: "component" = the generated `DaggerApp_HiltComponents_SingletonC.java`; "block" = the edited block; "reading" = the run with the init script of 3.2; "I3/I4 of U-071" = the last increment with the form and the first without it.

**Two points in which this plan reads the story by its notes:** AC-8's numstat is `7 1`, not `1 1` (Scope Concern 6 (b), ruling 178). "One commit" is the working tree against `START` for the developer; section 8 has the commit form.

## 1. Assumption Ledger

### 1.1 Start state

| # | Fact | How known | Again at I0 |
|---|------|-----------|-------------|
| L1 | HEAD `c0c27c61`; branch `sdlc/modernization-plan`; U-071, U-072, U-084 `done` in the commit | read | yes |
| L2 | `app/build.gradle` has blob `c017a4d9b47745f1377db91ea7f61d831743c639` (U-072's end blob, as ruling 177 expects), LF in the index and in the working tree; `tasks.withType(JavaCompile) {` stands in it exactly once, at `:190` | `git rev-parse`, `git ls-files --eol`, `grep -c` | yes |
| L3 | Hilt 2.60.1 at `build.gradle:21`, `app/build.gradle:182`, `:183`, `:186`, `:187`; androidx.hilt 1.4.0 at `:184`, `:185`. The story's line numbers still hold | read | yes |
| L4 | `git grep -n "fastInit" -- ':!sdlc'` finds nothing; the user-global Gradle properties do not name it; there is no init script in the Gradle user home | run | yes |
| L5 | 1017 tests by the count command; 0 failures and 2 skipped at U-084's end gate | run; Record 71 | yes |
| L6 | The component in the checkout's build folder: 614 lines, 0 `SwitchingProvider`, 8 `DoubleCheck.provider`, hash `b3a885bd…`, debug = release. **It is byte-equal to the one of U-071's I4**, so no story since I4 has added or removed a binding | compared with the file saved by U-071 | the gate makes it anew |

### 1.2 What else is configured eagerly (listed, left alone)

`task clean` (`build.gradle:48`), `task lint` (`metadata/build.gradle:1`), `task jacocoTestReport` (`app/build.gradle:264`), `task jacocoTestCoverageVerification` (`:318`), and the `afterEvaluate` with `tasks.named('testDebugUnitTest')` (`:251`). None configures a compile task. Already lazy: `build.gradle:26` (`withType(Test).configureEach`) and `:53` (`tasks.named`). `k9mail-vendored/build.gradle` configures no task. No `tasks.all`, no `getByName`.

### 1.3 The cause, link by link (read in planning; confirmed or refuted by I2)

| # | Link | Read in | State |
|---|------|---------|-------|
| C-1 | `withType(Class, Closure)` calls `withType(Class).all(...)`; `all` registers an **eager** action, which subscribes to the type and realises matching tasks when they are registered. `configureEach` registers a **lazy** action and does not subscribe. The class that realises the task is `SortedSetElementSource.addPending` (`isSubscribed`, then `realize`; found by the depth check) | byte code of Gradle 9.9.2, `DefaultDomainObjectCollection`, `DefaultCollectionEventRegister`, `SortedSetElementSource` | read |
| C-2 | Hilt registers `hiltJavaCompile<Variant>` in the variant callback of `configureAggregatingTask()` (`HiltGradlePlugin.kt:107`). While that task is configured it copies from the variant's `annotationProcessor.argumentProviders` those that are Hilt's own or a `JdkImageInput` (`:335-339`) | published sources and byte code of the plugin 2.60.1 | read |
| C-3 | Hilt adds its provider to that list in a **second** variant callback, `configureProcessorFlags()` (`:108`; `util/Tasks.kt`, `addJavaTaskProcessorOptions`) | the same | read |
| C-4 | For each variant the Android plugin runs the callbacks one after the other, in the order in which they were added | `OperationsRegistrar.executeOperations`, called from `VariantManager`; sources of 9.5.1 and 9.5.3, whose class files are byte-equal to 9.5.2's | read |
| C-5 | So with the eager block the task is configured inside the first callback, before the second has run: the list is empty. With `configureEach` nothing in the first callback realises the task (`toAppend` uses `configure` and `flatMap`), and it is configured after both | follows from C-1 to C-4 | **inferred** |
| C-6 | No other plugin on the classpath (Kotlin 2.4.21, KSP 2.3.14, Android 9.5.2, Hilt 2.60.1) applies an eager action to `JavaCompile` | search of the class files; a search, not a proof | inferred |
| C-7 | **The variant's list does get the option today.** U-072's evidence `I0-javac.txt:26` holds javac's warning for `:app:compileDebugUnitTestJavaWithJavac`: "The following options were not recognized by any processor: '[dagger.fastInit, …projectType, …]'". The Android plugin's own tasks are configured after all callbacks and receive it; only Hilt's miss it | recorded output of a build at this toolchain | established |
| C-8 | The block's body runs **before** the task's own configuration, eager or lazy: when a task is registered, Gradle takes over all actions registered so far (both kinds are in one list) and appends the task's configuration. So `options.compilerArgs = [...]` replaces nothing the plugins add, in either form, and the arguments of the three other tasks stay equal | byte code of `AbstractDomainObjectCreatingProvider` | read; AC-4 (a) decides |
| C-9 | With the fix the two Hilt tasks also get `projectType=APP`, under `-Werror`. Hilt's processors declare every one of Hilt's options as supported, so javac's "not recognized" warning, which would fail the build, is not expected | byte code of `HiltCompilerOptions` and `JavacBaseProcessingStepProcessor`, 2.60.1 | read |
| C-10 | The JDK image argument (`--system`) is **not** expected at the Hilt tasks, before or after: the Android plugin adds its `JdkImageInput` to its own compile task (`JavaCompileUtils.kt:83`), not to the variant's list Hilt copies from | sources | read; allowed by AC-4 (a) all the same |

**Predicted reading.** Before, both Hilt tasks, six arguments: `-Werror`, `-Xlint:unchecked`, `-XDstringConcat=inline`, `-parameters`, `-Adagger.hilt.internal.useAggregatingRootProcessor=false`, `-Adagger.hilt.android.internal.disableAndroidSuperclassValidation=true`. After: the same six and then the provider's four (`dagger.fastInit=enabled`, `…disableAndroidSuperclassValidation=true`, `…projectType=APP`, `…useAggregatingRootProcessor=false`; two of them then stand twice, with equal values).

### 1.4 What U-071's I3 and I4 show about the comparisons

Planning ran this plan's tool on the outputs U-071 saved of both increments (section 10). They are the only real pair of builds with and without the form, although Hilt's version differs between them too.

- **Between them, after translation to original names, 39 of about 3,500 release classes differ, all of an allowed kind;** every other class is equal method by method. So AC-5's and AC-6's rule can be met.
- **Three things would have stopped the story falsely** and are handled: (a) `mapping.txt` writes a running number of R8's into the internal name of a lambda (`…InternalSyntheticLambda$3$<hash>`); it shifted for four classes outside the allowed kinds, two of them of `androidx.work`, although their code is equal (SC-1); (b) R8 lists its seeds in another order; (c) Dagger's two `…_LazyMapKey` classes hold the short name of another class as text.
- The kept names, seeds, rules and manifests are equal between them.

## 2. Design of the Reading (AC-1 (b))

### 2.1 Candidates

| Way | Shows | Why taken or not |
|-----|-------|------------------|
| **(A) An init script outside the repository that registers `gradle.taskGraph.beforeTask` and `afterTask`** and prints `options.allCompilerArgs` when one of the five tasks is about to run | the list Gradle hands to its compiler: `compilerArgs` and then every provider's `asArguments()`, in order, one per line; which provider class gave them; the outcome of the task | **Chosen** |
| (B) An init script that adds `doFirst` through `configureEach` | the same list | Not chosen. The action is lazy and would not realise a task, but it adds a task action. Actions are part of what Gradle compares, so the task would always run again, and the proof of 2.3 would be lost |
| (C) `taskGraph.whenReady`, reading at once | the same list, too early | Not chosen. The JDK image provider would have to run its artifact transform before execution |
| (D) `--debug` | Gradle 9.9.2 does log `Compiler arguments: …` at debug level (`NormalizingJavaCompiler.logCompilerArguments`, read), for tasks that really compile | Not chosen: a debug log of the whole build, with every path and property in it, one line joined by blanks, and only for tasks that run. `--info` does not show the line |
| (E) The generated component | the option's effect | Used as the **independent second reading** (AC-1 (c)) |

`allCompilerArgs` is what the compile specification is filled with (`MinimalJavaCompileOptions` calls `getAllCompilerArgs()`, read). Gradle itself adds the rest (class path, output folder, source level) from other properties; the script prints source and target level, release, encoding and four switches as well.

### 2.2 Why it does not configure a task early

The script calls nothing on a task container: no `tasks`, `withType`, `named`, `getByName`, `allprojects`, not even a lazy one. It registers two listeners on the task graph. They are called for tasks that are already configured and about to be executed. The order in which the build's own actions run cannot change, because none is added. The requested task names are looked up by Gradle after all projects are configured, as in the gate.

`beforeTask` and `afterTask` exist in 9.9.2 and are marked deprecated (read). A deprecation line in the log is harmless; the runs use no configuration cache, with which they would not work.

### 2.3 How the plan shows that the reading changes nothing

The gate runs from `clean` **without** the script. The reading runs directly after it, **without** `clean`, and requests only the five tasks. Each must then come out `UP-TO-DATE`: Gradle has compared the task's tracked inputs with those of the run before and found no difference. So what is printed is what the undisturbed gate used.
**What is tracked** (`getAllCompilerArgs()` itself is not; its two parts are): `compilerArgs` as `@Input`, and the providers as `@Nested`, through their own properties. `HiltCommandLineArgumentProvider`: all five values `@Input`, `enableFastInit` among them. `CommandLineArgumentProviderAdapter` (Android plugin): class names and arguments, both `@Input`. `JdkImageInput`: the image's two files as `@Classpath`. `JavaCompileOptionsForRoom`: a file and a flag, no argument here. A provider that comes or goes changes the inputs too. **Not tracked is only the path printed after `--system`;** it is covered by `argdiff`, not by the up-to-date check.
In addition the hashes of both component files are equal before and after the reading.

**The proof can fail,** and that is shown once: the first reading after the edit (run 3, "switch") must find the two Hilt tasks **not** up to date, while `compileDebugJavaWithJavac` and `compileReleaseJavaWithJavac` still are. That is also Gradle's own statement that the edit left the app's two compile tasks alone.

### 2.4 Control

The reading counts only if it shows `-Werror` and `-Xlint:unchecked` for `:app:compileDebugJavaWithJavac`, is complete for all five tasks (first line, last line, number of arguments), and all five are up to date. The tool prints `BLIND` or `STOP` otherwise. A further control: the three tasks that are not Hilt's must show `-Adagger.fastInit=enabled` already at I0 (C-7), so an absence at the Hilt tasks is not a blind spot of the script.

**Inferred until run 2:** that the listener's output looks on the real Gradle as it does in the stand-in, and that the tasks are up to date after the gate (U-071's log shows it for `hiltJavaCompileDebug` and `compileDebugJavaWithJavac` at I2 and I5, the latter with Hilt 2.60.1; not for the other three).

## 3. Exact Texts

### 3.1 The edit

File `app/build.gradle`. Old, exactly once (`:190`):
```groovy
tasks.withType(JavaCompile) {
```
New:
```groovy
// U-087: this block has to stay lazy (configureEach). Written as withType(JavaCompile) { ... } it configures every Java compile
// task the moment the task is registered. Hilt's own tasks (hiltJavaCompile<Variant>) then copy the annotation processor options
// of their variant before Hilt's plugin has added its own, and lose -Adagger.fastInit=enabled (Hilt 2.60.1; BUG-037). The
// generated component then has no SwitchingProvider and creates its factories when the app starts. No test or gate notices that:
// after a raise of Hilt or of the Android Gradle plugin, count the lines with "SwitchingProvider" (0 = lost again) in
// app/build/generated/hilt/component_sources/<variant>/com/zegoggles/smssync/DaggerApp_HiltComponents_SingletonC.java
tasks.withType(JavaCompile).configureEach {
```
Blob `c017a4d9b47745f1377db91ea7f61d831743c639` to **`82cc027eb313c39f774b33c440972c0ef26ecd74`**; numstat **`7 1`**. The body of the block, its condition and its comments stay. `edit87` (3.2) makes the edit and refuses any other start text. The comment describes the cause as I2 has to confirm it; if I2 refutes it, the comment goes with the edit.

### 3.2 Tools

**Reused unchanged,** checked by blob through `tools72`: U-063's `sanitize.py`, `junit_totals.py`, `junit_cases.py`, `jacoco_pkgs.py`; U-068's `sdk_dir.py`, `jacoco_inventory.py`; U-071's `r8_check.py`, `inv_check.py` (`kwarn`, `bound`), `jacoco_class_lines.py`, `cov_floors.py`, `scan.py`; U-072's `check72.py` (`crc`, `javac`, `vcs`) and its functions `s72.sh`.
**Not used:** `final_check.py` (knows U-071's increments only); `comments_only.py` (no comment-only edit); `inv_check.py inventory` (accepts new Kotlin classes; here none may come); `dex_facts.py` (written for four given APKs); `check72.py code` (it stops at the first changed method and knows no original names) and `manifest` (expects U-072's four values).

**New, with the reason** (blobs since Amendment A1)**:**

| File | Reason | Blob |
|------|--------|------|
| `u087_check.py` | No tool compares argument lists, judges R8's lists or dex files by original class names against allowed kinds, reads what a binding is made of, or knows this story's coverage rulings. Every failure ends in a `STOP` line and exit 1; exit 3 of `args` and `comp` means a complete reading with the contrary answer | `c1645f2c0ada27d8be292f2c1b394a0986973a0f` |
| `s87.sh` | The plan's commands as functions, so that what was tested is what runs. It sources U-072's `s72.sh` as it is and sends the evidence to this story's folder | `2cae7650b93aa5a589c3c988ad8d5ccc3781c3b7` |
| `u087-read.init.gradle.txt` | The init script. The copy in the evidence is for the reviews; the one Gradle reads lies in the work folder | `928bd6dccb90c1f9069f1f0c8fc8174359ca1225` |

<!-- file: u087-read.init.gradle.txt -->
```groovy
// U-087: prints the javac options of five tasks at the moment each is about to run or to be found up to date.
// It only listens: it touches no task container; it looks up, creates and configures no task, adds no task action and changes no option.
// Use it with --no-configuration-cache (the project's default is off, too): with that cache Gradle reports the two listeners as a problem.
def five = [':app:hiltJavaCompileDebug', ':app:hiltJavaCompileRelease', ':app:compileDebugJavaWithJavac',
            ':app:compileReleaseJavaWithJavac', ':app:compileDebugUnitTestJavaWithJavac'] as Set
gradle.taskGraph.beforeTask { t ->
    if (t.path in five) {
        def o = t.options, n = 0, out = ["U087 ${t.path} begin"]
        out << "U087 ${t.path} set source=${t.sourceCompatibility} target=${t.targetCompatibility} release=${o.release.orNull} encoding=${o.encoding}"
        out << "U087 ${t.path} set debug=${o.debug} warnings=${o.warnings} deprecation=${o.deprecation} fork=${o.fork}"
        o.compilerArgumentProviders.each { p -> out << "U087 ${t.path} from ${p.getClass().name} ${p.asArguments().size()}" }
        o.allCompilerArgs.each { a -> out << "U087 ${t.path} arg ${n++} ${a}" }
        out << "U087 ${t.path} end args=${n}"
        println out.join('\n')
    }
}
gradle.taskGraph.afterTask { t ->
    if (t.path in five) println "U087 ${t.path} outcome ${t.state.failure ? 'FAILED' : (t.state.skipMessage ?: 'EXECUTED')}"
}
```

<!-- file: u087_check.py -->
```python
"""U-087: checks no tool of U-063, U-068, U-071 or U-072 makes. Reads only; writes only <out> and <temp folder>. Exit 0: as expected; 1: stop; 2: usage;
3 (args, comp): the reading is complete and gives the contrary answer: the option or the form is there before, or missing after. The line 'answer=' says so in words.
usage (from the repository root): python -I -X utf8 u087_check.py <mode> ...
  args <raw log> <out> before|switch|after   the javac options the reading printed for the five tasks; 'before': no Hilt task has fast-init; 'after': both have it;
                                           'switch': the reading right after the edit, without clean: both Hilt tasks have it and had to run, the app's two compile tasks did not
  argdiff <old out> <new out>              AC-4 (a): three lists equal; the two Hilt lists only longer, by the Android plugin's options
  comp <debug java> <release java> before|after [<baseline java>]   AC-1 (c), AC-3: counts, hashes, scoped bindings, worker map
  wire <before debug java> <after debug java> <before release java> <after release java> <out> [<reference java>]
                                           AC-3, IC-2: what each binding is made of, in either form, compared; <out>: the table. The reference is only reported on
  r8 <old mapping> <new mapping> <old usage> <new usage> <generated root>   AC-5: both lists class by class, by original names
  apk <old apk> <new apk> [<old mapping> <new mapping>]             AC-6: entry names, and which contents differ
  dex <old apk> <new apk> <dexdump> <temp folder> <generated root> [<old mapping> <new mapping>]   AC-6: class by class, method by method
  cov <output of r8_check.py cov-diff> <old packages> <new packages>   AC-7 (c), (d): only the ruled lines may differ (rulings 142, 164, 178, 179)
  form <debug apk> <release apk> <mapping> <dexdump> <temp folder> before|after   IC-1, IC-2: nested classes, worker names"""
import collections, glob, hashlib, os, re, subprocess, sys, zipfile
if len(sys.argv) < 4: print(__doc__); sys.exit(2)
mode, a, bad, contrary, code = sys.argv[1], sys.argv[2:], [], [], 1
C = collections.Counter
HILT = (':app:hiltJavaCompileDebug', ':app:hiltJavaCompileRelease')
FIVE = HILT + (':app:compileDebugJavaWithJavac', ':app:compileReleaseJavaWithJavac', ':app:compileDebugUnitTestJavaWithJavac')
FAST = '-Adagger.fastInit=enabled'
WORKERS = ('com.zegoggles.smssync.service.BackupWorker', 'com.zegoggles.smssync.service.RestoreWorker', 'com.zegoggles.smssync.worker.BackupTriggerWorker')
COMP = r'com\.zegoggles\.smssync\.(DaggerApp_HiltComponents_SingletonC|App_HiltComponents)(\$.*)?'
def lines(p): return open(p, encoding='utf-8', errors='replace').read().splitlines()

def kind(cls, root):          # why a class may differ, or None
    if re.fullmatch(COMP, cls): return 'component'
    if cls.startswith('dagger.'): return 'dagger'
    top = cls.split('$')[0]
    if re.fullmatch(r'\w+_(\w*Factory|AssistedFactory_Impl|MembersInjector)', top.rsplit('.', 1)[-1]):
        if not cls.startswith('com.zegoggles.'): return 'factory (library, by name)'
        if glob.glob(os.path.join(glob.escape(root), 'ksp', '*', 'java', *top.split('.')) + '.java'): return 'factory (generated source found)'
    return None

def judge(diff, root, what):  # diff: class -> text
    seen = C()
    for c in sorted(diff):
        k = kind(c, root); seen[k or 'NOT ALLOWED'] += 1
        print(what, (k or 'NOT ALLOWED') + ':', c, diff[c])
        if not k: bad.append(f'{what}: a class outside the allowed kinds differs: {c}')
    print(f'{what} classes that differ: {len(diff)} ' + ' '.join(f'[{k}]={n}' for k, n in sorted(seen.items())))

def read_map(p, number=True): # original class -> (residual name, {(residual member, argument types): {original names}}, {original member lines})
    out, cur = {}, None       # number: leave out the running number R8 writes into the internal name of a lambda ('...InternalSyntheticLambda$3$<hash>'); it is no original name
    for l in lines(p):
        if number: l = re.sub(r'(\$\$InternalSynthetic\w+\$)\d+\$', r'\1N$', l)
        m = re.match(r'(\S+) -> (\S+):$', l)
        if m: cur = out[m[1]] = (m[2], {}, set()); continue
        m = re.match(r'\s+(?:\d+:\d+:)?(\S+) ([^\s(]+)(\([^)]*\))?(?::\d+)*(?::\d+)? -> (\S+)$', l)
        if m and cur:
            args = m[3] if m[3] else ':' + m[1]
            cur[1].setdefault((m[4], args), set()).add(m[2]); cur[2].add(f'{m[1]} {m[2]}{m[3] or ""}')
    return out

PRIM = dict(V='void', Z='boolean', B='byte', C='char', S='short', I='int', J='long', F='float', D='double')
class Names:                  # residual -> original names, for a release dex; without a mapping every name stays
    def __init__(s, mapping, supers):
        s.map = read_map(mapping) if mapping else {}
        s.back = {v[0]: k for k, v in s.map.items()}; s.sup = supers; s.memo = {}
    def cls(s, n): return s.back.get(n, n)
    def desc(s, d): return re.sub(r'L([^;]+);', lambda m: 'L' + s.cls(m[1].replace('/', '.')) + ';', d)
    def java(s, d):           # one translated descriptor in the mapping's spelling
        n = len(d) - len(d.lstrip('[')); d = d[n:]
        return (d[1:-1] if d[0] == 'L' else PRIM[d]) + '[]' * n
    def member(s, holder, name, sig):   # holder: residual dotted name; sig: residual descriptor
        k = (holder, name, sig)
        if k not in s.memo:
            t = s.desc(sig)
            key = '(' + ','.join(s.java(x) for x in re.findall(r'\[*(?:L[^;]+;|[A-Z])', t[1:t.index(')')])) + ')' if t[0] == '(' else ':' + s.java(t)
            found, todo, done = None, [holder], set()
            while todo and not found:
                h = todo.pop(0)
                if h in done: continue
                done.add(h); e = s.map.get(s.cls(h)); found = e and e[1].get((name, key)); todo += s.sup.get(h, [])
            s.memo[k] = ('|'.join(sorted(found)) if found else name) + t
        return s.memo[k]

def dexes(apk, tag, tool, tmp):
    with zipfile.ZipFile(apk) as z: blobs = [z.read(n) for n in sorted(z.namelist()) if re.fullmatch(r'classes\d*\.dex', n)]
    os.makedirs(tmp, exist_ok=True)
    for i, b in enumerate(blobs):
        p = os.path.join(tmp, f'{tag}{i}.dex'); open(p, 'wb').write(b)
        r = subprocess.run([tool, '-d', p], capture_output=True)
        if r.returncode: sys.exit('dexdump failed')
        yield b, r.stdout.decode('utf-8', 'replace').splitlines()

def classes(apk, tag, tool, tmp, mapping=None):   # original class -> {member: [facts and instructions]}
    raw, sup, cur, key, name, part = {}, {}, None, None, None, ''
    for _, text in dexes(apk, tag, tool, tmp):
        for l in text:
            m = re.match(r"  Class descriptor  : 'L(.*);'", l)
            if m: cur = m[1].replace('/', '.'); raw[cur] = {('', '', ''): []}; sup[cur] = []; key = None; part = ''; continue
            if cur is None: continue
            m = re.match(r"  (Access flags|Superclass) +: (.*)|    #\d+ +: '(L.*;)'$", l)
            if m:
                if m[1] != 'Access flags':
                    d = m[3] or m[2].strip("'"); sup[cur].append(d[1:-1].replace('/', '.')); raw[cur]['', '', ''].append(('d', 'super ' + d))
                else: raw[cur]['', '', ''].append(('x', m[2]))
                continue
            m = re.match(r'  (Static fields|Instance fields|Direct methods|Virtual methods) ', l)
            if m: part = m[1]; continue
            m = re.match(r'      (name|type|access|value) +: (.*)', l)
            if m:
                if m[1] == 'name': name = m[2].strip("'")
                elif m[1] == 'type': key = ('m' if 'methods' in part else 'f', name, m[2].strip("'")); raw[cur][key] = [('x', part)]
                else: raw[cur][key].append(('x', l.strip()))
                continue
            m = re.match(r'[0-9a-f]+: .*?\|[0-9a-f]{4}: (.*)', l)
            if m and key: raw[cur][key].append(('i', re.sub(r' // .*', '', m[1]))); continue
            if key and re.match(r' {8}0x[0-9a-f]+ - 0x[0-9a-f]+$', l): raw[cur][key].append(('x', l.strip()))
            m = key and re.match(r' +(L\S+;|<any>) -> (0x[0-9a-f]+)$', l)
            if m: raw[cur][key].append(('d', m[1] + ' -> ' + m[2]))
    n = Names(mapping, sup)
    def fact(t, x):
        if t == 'd': return n.desc(x)
        m = re.match(r'(const-string\S* v\d+, |value +: )(".*)$', x)
        if m: return (m[1], m[2])                    # compared raw and translated, see same()
        if t == 'x': return x
        m = re.search(r'(\[*)L([^;\s]+);\.([^\s:]+):(\S+)$', x)
        if m: return x[:m.start()] + m[1] + 'L' + n.cls(m[2].replace('/', '.')) + ';.' + n.member(m[2].replace('/', '.'), m[3], m[4])
        return n.desc(x)
    out = {}
    for c, ms in raw.items():
        out[n.cls(c)] = {(k[0] + ' ' + n.member(c, k[1], k[2]) if k[0] else 'class'): [fact(t, x) for t, x in v] for k, v in ms.items()}
    return out, n

def same(u, v, nu, nv):
    if len(u) != len(v): return False
    for x, y in zip(u, v):
        if x == y: continue
        if isinstance(x, tuple) and isinstance(y, tuple) and x[0] == y[0] and '"' + nu.cls(x[1].strip('"')) + '"' == '"' + nv.cls(y[1].strip('"')) + '"': continue
        return False
    return True

if mode == 'args':
    log, got, out = lines(a[0]), {}, []
    for l in log:
        m = re.match(r'U087 (:\S+) (begin|end|set|from|arg)(?: (.*))?$', l)
        if m: got.setdefault(m[1], []).append((m[2], m[3] or ''))
    state = {m[1]: m[2] for m in (re.match(r'U087 (:\S+) outcome (\S+)$', l) for l in log) if m}
    for t in FIVE:
        rows = got.get(t, [])
        if not rows or rows[0][0] != 'begin' or rows[-1][0] != 'end' or sum(k == 'begin' for k, _ in rows) != 1: bad.append('BLIND: no complete reading of ' + t); continue
        args = [v.split(' ', 1)[1] for k, v in rows if k == 'arg']
        if rows[-1][1] != f'args={len(args)}': bad.append('BLIND: lines are missing for ' + t)
        out += [f'{t} {k} {v}' for k, v in rows]; print(t, state.get(t, 'NO-OUTCOME'), f'args={len(args)}', 'fast-init=' + str(args.count(FAST)))
        if t in HILT and (FAST in args) != (a[2] != 'before'): contrary.append(f'{t}: fast-init is ' + ('there' if FAST in args else 'missing'))
        if a[2] == 'switch':
            if t in FIVE[:4] and state.get(t) != ('EXECUTED' if t in HILT else 'UP-TO-DATE'): bad.append(f'{t}: outcome {state.get(t)} right after the edit')
        elif state.get(t) != 'UP-TO-DATE': bad.append(f'{t}: outcome {state.get(t)}, not UP-TO-DATE: this reading does not speak of the build before it')
        if t == FIVE[2] and not {'-Werror', '-Xlint:unchecked'} <= set(args): bad.append('BLIND: the control (-Werror, -Xlint:unchecked) is not shown for ' + t)
    open(a[1], 'w', encoding='utf-8', newline='\n').write(''.join(x + '\n' for x in out))
    usable = not any(b.startswith('BLIND') for b in bad) and (a[2] != 'switch' or all(state.get(t) == 'EXECUTED' for t in HILT))
    if contrary and usable: code = 3
    print('answer=' + ('none, the reading is not usable' if not usable else 'contrary, ' + '; '.join(contrary) if contrary else 'expected')); bad += contrary
elif mode == 'argdiff':
    ALLOWED = {FAST, '-Adagger.hilt.android.internal.disableAndroidSuperclassValidation=true', '-Adagger.hilt.android.internal.projectType=APP', '-Adagger.hilt.internal.useAggregatingRootProcessor=false'}
    def read(p):
        r = {}
        for l in lines(p):
            t, k, v = (l.split(' ', 2) + [''])[:3]; r.setdefault(t, {'arg': [], 'set': []})
            if k in ('arg', 'set'): r[t][k].append(v.split(' ', 1)[1] if k == 'arg' else v)
        return r
    x, y = read(a[0]), read(a[1])
    if set(x) != set(FIVE) or set(y) != set(FIVE): bad.append('BLIND: not the five tasks in both files')
    else:
        for t in FIVE:
            o, n = x[t]['arg'], y[t]['arg']
            if x[t]['set'] != y[t]['set']: bad.append(f'{t}: another setting: {x[t]["set"]} -> {y[t]["set"]}')
            if t not in HILT:
                print(t, 'EQUAL' if o == n else 'DIFFERENT', len(o), len(n))
                if o != n: bad.append(f'{t}: gone {list((C(o) - C(n)).elements())}, new {list((C(n) - C(o)).elements())}, or another order')
                continue
            more = n[len(o):]; print(t, f'{len(o)} -> {len(n)}, added: ' + ' '.join(more))
            if n[:len(o)] != o: bad.append(f'{t}: the earlier arguments are not all there in their order')
            rest = more[:]
            if '--system' in rest: i = rest.index('--system'); del rest[i:i + 2]
            for v in rest:
                if v not in ALLOWED: bad.append(f'{t}: an argument that is not in the allowed list: {v}')
            if FAST not in more: bad.append(f'{t}: {FAST} was not added')
elif mode == 'comp':
    src = [open(p, encoding='utf-8').read() for p in a[:2]]
    def scoped(t): return sorted(re.findall(r'this\.(\w+) = DoubleCheck\.provider\(', t))
    def count(t, w): return sum(w in l for l in t.splitlines())
    for v, t in zip(('debug', 'release'), src):
        print(v, f'lines={len(t.splitlines())} SwitchingProvider={count(t, "SwitchingProvider")} DoubleCheck.provider={count(t, "DoubleCheck.provider")} sha256={hashlib.sha256(t.encode()).hexdigest()}')
        if (count(t, 'SwitchingProvider') > 0) != (a[2] == 'after'): contrary.append(f'{v}: the form is not the one expected {a[2]} the change')
        for w in WORKERS:
            if len(re.findall(r'mapBuilder\.put\("' + re.escape(w) + '"', t)) != 1: bad.append(f'{v}: the worker map does not name {w} once')
    if src[0] != src[1]: bad.append('debug and release differ')
    for n in scoped(src[0]): print('scoped', n)
    if len(a) > 3:
        old = open(a[3], encoding='utf-8').read()
        if scoped(old) != scoped(src[0]) or count(old, 'DoubleCheck.provider') != count(src[0], 'DoubleCheck.provider'): bad.append('the scoped bindings are not the baseline\'s: ' + ' '.join(scoped(old)))
        else: print('scoped bindings equal the baseline\'s:', len(scoped(old)))
    if contrary: code = 3
    print('answer=' + ('contrary, ' + '; '.join(contrary) if contrary else 'expected')); bad += contrary
elif mode == 'wire':
    class Odd(Exception): pass
    def split(s):                              # top-level arguments
        out, d, w = [], 0, ''
        for ch in s:
            d += (ch in '(<{') - (ch in ')>}')
            if ch == ',' and d == 0: out.append(w.strip()); w = ''
            else: w += ch
        return out + [w.strip()] if w.strip() else out
    def call(s):                               # 'f(x, y)' -> f, [x, y]; the whole text must be one call
        m = re.match(r'(new )?([\w.]+)(<[^()]*>)?\(', s)
        if not m or not s.endswith(')'): raise Odd(s)
        d = 0
        for i in range(m.end() - 1, len(s)):
            d += (s[i] == '(') - (s[i] == ')')
            if d == 0 and i < len(s) - 1: raise Odd(s)
        return (m[1] or '') + m[2], split(s[m.end():-1])
    def wiring(p):
        text = re.sub(r'\s+', ' ', re.sub(r'//[^\n]*', '', open(p, encoding='utf-8').read())); rows = {}
        impls = re.split(r'(?=private static final class \w+CImpl extends )', text)[1:]
        fields, cases, methods = {}, {}, {}
        for part in impls:
            own = re.match(r'private static final class (\w+)', part)[1]
            for f, e in re.findall(r'this\.(\w+Provider) = (.*?);', part): fields[f] = (own, e)
            for n, e in re.findall(r'case (\d+): return \(T\) (.*?); (?=case \d+:|default:)', part): cases[own, n] = e
            for f, e in re.findall(r'[\w>] (\w+)\( ?\) \{ return (.*?); \}', part): methods[f] = e
        def strip(e):
            e = re.sub(r'^singletonCImpl\.|^activityRetainedCImpl\.', '', e.strip())
            m = re.fullmatch(r'\(Provider\) \((.*)\)|\(\(Provider\) \((.*)\)\)', e)
            return strip(m[1] or m[2]) if m else e
        def made(e, own=None, skip=()):        # -> (type or module method, wrapper, [dependencies])
            e = strip(e)
            m = re.fullmatch(r'(DoubleCheck|SingleCheck)\.provider\((.*)\)', e)
            if m: n, _, d = made(m[2], own); return n, m[1], d
            if e in fields: o, x = fields[e]; n, w, d = made(x, o); return n, w, d
            m = re.fullmatch(r'(\w+Provider)\.get\(\)', e)
            if m: return made(m[1])
            m = re.fullmatch(r'new SwitchingProvider<\w*>\(.*, (\d+)\)', e)
            if m:
                if (own, m[1]) not in cases: raise Odd(e)
                return made(cases[own, m[1]], own)
            m = re.fullmatch(r'new (\w+_AssistedFactory)\(\) \{ @Override public (\w+) create\(([^)]*)\) \{ return (.*); \} \}', e)
            if m:
                n, _, d = made(m[4], own, tuple(x.split()[-1] for x in m[3].split(',')))
                if n != m[2]: raise Odd(e)
                return m[1], '', [n + '(' + ', '.join(d) + ')']
            f, x = call(e)
            if re.fullmatch(r'\w+_AssistedFactory_Impl\.createFactoryProvider', f):
                n, _, d = made(x[0]); return f[:-len('_Impl.createFactoryProvider')], '', [n + '(' + ', '.join(d) + ')']
            m = re.fullmatch(r'(\w+)_(Provide\w+)Factory\.(create|provide\w*)', f)
            if m:
                if m[3] != 'create' and m[3].lower() != m[2].lower(): raise Odd(e)
                x = [] if m[1] == 'ApplicationContextModule' else x   # its one argument is the module that holds the Context
                return m[1] + '.' + m[2], '', [name(y) for y in x]
            m = re.fullmatch(r'(\w+)_Factory\.create', f) or re.fullmatch(r'new (\w+)', f)
            if m:
                if skip and tuple(x[:len(skip)]) != skip: raise Odd(e)
                return m[1], '', [name(y) for y in x[len(skip):]]
            if f in methods and not x: return made(methods[f], own)
            raise Odd(e)
        def name(e): n, w, _ = made(e); return n + ('*' if w == 'DoubleCheck' else '')      # '*': the one shared instance
        for f in fields:
            n, w, d = made(f)
            if n not in rows or w == 'DoubleCheck': rows[n] = (w, d)
        for f, e in methods.items():
            if re.match(r'\w+_Provide\w+Factory\.provide', e) and 'mapOf' not in e: n, w, d = made(e); rows[n] = (w, d)
        maps = [('worker map: ' + k, name(v)) for k, v in re.findall(r'mapBuilder\.put\("([\w.]+)", (.*?)\);', text)]
        maps += [('view-model map: ' + k, name(v)) for k, v in re.findall(r'singletonMap\((\w+)\.lazyClassKeyName, (\(\(Provider\) \(\w+\)\))\)', text)]
        maps += [('App: ' + k, name(v) if v.endswith('.get()') else ('the worker map' if 'mapOfString' in methods.get(v[:-2], '') else v)) for k, v in re.findall(r'App_MembersInjector\.(\w+)\(instance, (.*?)\);', text)]
        return rows, maps
    try: t = [wiring(p) for p in a[:4]]
    except Odd as e: t = None; bad.append(f'BLIND: an expression the reading does not know: {str(e)[:200]}')
    if t:
        x, y = t[0], t[1]; show = lambda r: ', '.join(r[1]) or '-'; table = ["'*': the one shared instance (DoubleCheck). SingleCheck keeps the object named in the row, here the small factory, not the worker it makes.", '', '| Made | Scope before | Scope after | Dependencies in order, before | After |', '|---|---|---|---|---|']
        if t[2] != t[0] or t[3] != t[1]: bad.append('debug and release are wired differently')
        for k in sorted(set(x[0]) | set(y[0])):
            p, q = x[0].get(k), y[0].get(k)
            if p is None or q is None: note = 'only ' + ('after' if p is None else 'before')     # a dependency without a field of its own stands in the lists of those who ask for it
            else: note = 'equal' if p[1] == q[1] else 'DIFFERENT: ' + show(q)
            table.append(f'| {k} | {(p or ("absent",))[0] or "none"} | {(q or ("absent",))[0] or "none"} | {show(p or q)} | {note} |')
            if p and q and p[1] != q[1]: bad.append('other dependencies: ' + k)
            if ((p or ('',))[0] == 'DoubleCheck') != ((q or ('',))[0] == 'DoubleCheck'): bad.append('another scope: ' + k)
            if (p is None or q is None) and k not in ('ApplicationContextModule.ProvideContext', 'FlowSyncStateRepository', 'MailModule.ProvideMailTransportFactory') + tuple(w.rsplit('.', 1)[1] for w in WORKERS): bad.append('a binding only ' + ('after' if p is None else 'before') + ': ' + k)
        table += ['', '| Map or injection | Before | After |', '|---|---|---|'] + [f'| {k} | {v} | {dict(y[1]).get(k)} |' for k, v in x[1]]
        if x[1] != y[1]: bad.append('a map or an injection of App differs')
        n = [sum(k.startswith(w) for k, _ in x[1]) for w in ('worker map', 'view-model map', 'App')]
        if len(x[0]) < 15 or n != [3, 1, 4]: bad.append(f'BLIND: {len(x[0])} bindings, maps and injections {n}, expected at least 15 and [3, 1, 4]')
        if len(a) > 5:
            try:
                r = wiring(a[5]); d = [k for k in sorted(set(r[0]) | set(y[0])) if r[0].get(k) != y[0].get(k)]
                table += ['', f'Reference file sha256={hashlib.sha256(open(a[5], "rb").read()).hexdigest()}: bindings that differ from the changed component: {d or "none"}; maps and injections ' + ('equal' if r[1] == y[1] else 'different')]
            except (Odd, OSError) as e: table += ['', f'Reference file not readable: {type(e).__name__}']
        open(a[4], 'w', encoding='utf-8', newline='\n').write('\n'.join(table) + '\n'); print(f'bindings {len(x[0])} -> {len(y[0])}, maps and injections {len(x[1])} -> {len(y[1])}'); print(table[-1] if len(a) > 5 else 'reference: not given')
elif mode == 'r8':
    def usage(p):
        r = {}; cur = None
        for l in lines(p):
            if l and not l[0].isspace(): cur = r.setdefault(l.rstrip(':'), ['whole' if not l.endswith(':') else 'part'])
            elif l.strip(): cur.append(l.strip())
        return r
    x, y = read_map(a[0]), read_map(a[1]); u, v = usage(a[2]), usage(a[3])
    if min(map(len, (x, y, u, v))) < 100: bad.append('BLIND: an input holds fewer than 100 classes')
    def show(p, q): return 'only before' if q is None else 'only now' if p is None else f'-{len(set(p) - set(q))} +{len(set(q) - set(p))}'
    d = {c: show(x.get(c) and x[c][2], y.get(c) and y[c][2]) for c in set(x) | set(y) if (c in x) != (c in y) or x[c][2] != y[c][2]}
    judge(d, a[4], 'mapping')
    p, q = read_map(a[0], False), read_map(a[1], False)
    only = sorted(c for c in set(p) & set(q) if c not in d and p[c][2] != q[c][2]); print("mapping: only R8's running number in a lambda's internal name differs:", len(only), ' '.join(only))
    d = {c: show(u.get(c), v.get(c)) for c in set(u) | set(v) if (c in u) != (c in v) or C(u[c]) != C(v[c])}
    judge(d, a[4], 'usage')
    print('renamed only:', sum(c in y and x[c][0] != y[c][0] for c in x), 'classes have another short name; no difference by original names')
    for w in WORKERS:
        if not (w in y and y[w][0] == w): bad.append('a worker class lost its name: ' + w)
elif mode == 'apk':
    def table(p, mapping):
        back = {v[0]: k for k, v in read_map(mapping).items()} if mapping else {}
        r = {}
        with zipfile.ZipFile(p) as z:
            for i in z.infolist():
                n, body = i.filename, (i.file_size, i.CRC)
                if n.startswith('META-INF/services/') and mapping:
                    s = n[18:]; n = 'META-INF/services/' + back.get(s, s)
                    body = sorted(back.get(t.strip(), t.strip()) for t in z.read(i).decode('utf-8').splitlines() if t.strip())
                if n in r: bad.append('an entry twice: ' + n)
                r[n] = body
        return r
    x, y = (table(a[i], a[i + 2] if len(a) > 2 else None) for i in (0, 1))
    if not x or not y: bad.append('BLIND: an archive is empty')
    for n in sorted(set(x) - set(y)): bad.append('entry gone: ' + n)
    for n in sorted(set(y) - set(x)): bad.append('entry new: ' + n)
    for n in sorted(set(x) & set(y)):
        if x[n] == y[n]: continue
        ok = re.fullmatch(r'classes\d*\.dex|assets/dexopt/.*|META-INF/version-control-info\.textproto', n)
        print('CONTENT', n, x[n], '->', y[n])
        if not ok: bad.append('content differs: ' + n)
    so = sum(n.endswith('.so') for n in y); print(f'entries {len(x)} -> {len(y)}, so={so}')
    if so: bad.append('a .so file')
elif mode == 'dex':
    old, new, tool, tmp, root = a[:5]; maps = a[5:7] if len(a) > 5 else (None, None)
    (x, nx), (y, ny) = classes(old, 'o', tool, tmp, maps[0]), classes(new, 'n', tool, tmp, maps[1])
    if min(len(x), len(y)) < 100: bad.append('BLIND: fewer than 100 classes read')
    d = {}
    for c in set(x) | set(y):
        if c not in y: d[c] = 'only before'
        elif c not in x: d[c] = 'only now'
        else:
            p, q = x[c], y[c]; ch = sorted(k for k in set(p) & set(q) if not same(p[k], q[k], nx, ny)); g, n = sorted(set(p) - set(q)), sorted(set(q) - set(p))
            if ch or g or n: d[c] = f'members changed={len(ch)} gone={len(g)} new={len(n)}: ' + ' ; '.join((ch + g + n)[:4])
    judge(d, root, 'dex')
    print(f'classes read {len(x)} -> {len(y)}, members {sum(map(len, x.values()))} -> {sum(map(len, y.values()))}, instructions and facts {sum(len(v) for m in x.values() for v in m.values())} -> {sum(len(v) for m in y.values() for v in m.values())}')
    if not any(re.fullmatch(COMP, c) for c in d): bad.append('BLIND: the component is not among the classes that differ')
elif mode == 'cov':
    P = 'com/zegoggles/smssync/'
    HOLD = {P + 'contacts/ContactAccessor_Factory': '40', P + 'service/state/FlowSyncStateRepository_Factory': '40', P + 'di/CheckpointModule_Companion_ProvideRestoreInsertInterceptorFactory': '42'}
    GATE = P + 'preferences/CredentialMigrationGate'; VIEW = P + 'activity/MainViewModel'
    OK = {f'{k}.java:{v}': 'form' for k, v in HOLD.items()} | {k + '$InstanceHolder': 'form' for k in HOLD} | {GATE: 'gate'} | {f'{GATE}.java:{n}': 'gate' for n in (157, 164, 165, 172, 173)} \
        | {VIEW: 'activity', VIEW + '$observeBackupWork$1$1': 'activity'} | {f'{VIEW}.kt:{n}': 'activity' for n in (203, 204, 205, 206, 209, 213, 246, 255, 256, 266)}
    text = lines(a[0]); ends = [l for l in text if l.startswith('coverage-not-accepted=')]; seen = C()
    if len(ends) != 1: bad.append("BLIND: not one complete output of cov-diff")
    for l in text:
        m = re.match(r'(FELL|ROSE|NOISE|TOTAL|GONE|NEW|LINE-LOST|LINE-GAINED|LINE-NOISE|LINE-GONE|LINE-UNCOVERED-MOVED|LINES-NOT\S*)\s+(?:NOCOUNTER )?(\S+)(.*)', l)
        if not m: continue
        why = OK.get(m[2]) if m[1] in ('FELL', 'ROSE', 'NOISE', 'LINE-LOST', 'LINE-GAINED', 'LINE-NOISE') else None
        seen[why or 'NOT RULED'] += 1; print(why or 'NOT RULED', l)
        if not why: bad.append('a coverage or class difference outside the rulings: ' + l)
    x, y = ({l.split()[0]: l.split()[1] for l in lines(p) if l.startswith('com.')} for p in a[1:3]); short = 'com.zegoggles.smssync.'
    for n, want in (('activity', tuple(f'{i}/1008' for i in range(188, 199))), ('preferences', ('471/574', '476/574'))):
        print(n, x.get(short + n), '->', y.get(short + n))
        for p in (x, y):
            if p.get(short + n) not in want: bad.append(f'package {n} reads {p.get(short + n)}, none of the ruled values {want[0]} to {want[-1]}')
    for n in ('contacts', 'di', 'service.state'): print(n, x.get(short + n), '->', y.get(short + n))
    print('differences ' + ' '.join(f'[{k}]={v}' for k, v in sorted(seen.items())))
elif mode == 'form':
    names = [m[1].replace('/', '.') for _, t in dexes(a[0], 'd', a[3], a[4]) for m in (re.match(r"  Class descriptor  : 'L(.*);'", l) for l in t) if m]
    m = read_map(a[2]); want = a[5] == 'after'
    for what, pool in (('debug dex', names), ('release mapping', m)):
        hit = sorted(c for c in pool if re.fullmatch(COMP, c) and re.search(r'\$SwitchingProvider(\$|$)', c))
        print(what, f'classes={len(pool)} component={sum(bool(re.fullmatch(COMP, c)) for c in pool)} SwitchingProvider={len(hit)}')
        for c in hit: print('  ' + c)
        if not pool or bool(hit) != want: bad.append(f'{what}: the nested classes are ' + ('there' if hit else 'missing'))
    with zipfile.ZipFile(a[1]) as z: body = b''.join(z.read(n) for n in sorted(z.namelist()) if re.fullmatch(r'classes\d*\.dex', n))
    for w in WORKERS:
        n = [len(re.findall(re.escape(s.encode()) + rb'(?![\w$/.])', body)) for s in (w, w.replace('.', '/'))]
        print('WORKER', w, f'dotted={n[0]} slashed={n[1]} mapping={m[w][0] if w in m else None}')
        if w not in m or m[w][0] != w or not n[0]: bad.append('worker name: ' + w)
else: print(__doc__); sys.exit(2)
for b in bad: print('STOP', b)
print(f'{mode}-exit={code if bad else 0}')
sys.exit(code if bad else 0)
```

<!-- file: s87.sh -->
```bash
# U-087: the plan's commands as functions. In every call, from the repository root:
#   export WORK=<the story's work folder>; . sdlc/artifacts/build/sprints/sprint-025/U-087/evidence/tools/s87.sh
# U-072's s72.sh is sourced as it is (grun, gate, net, again, keeplog, ev_t, ev_b, cmp_t, eqf, vcs, mkcopy, rmcopy, tstate, rs); then the evidence goes to this story's folder.
. sdlc/artifacts/build/sprints/sprint-025/U-072/evidence/tools/s72.sh || return 1
W=$SP/sprint-025/U-087; E=$W/evidence; LOG=$W/implementation-log.md; T87=$E/tools; mkdir -p "$E"
START=$(sed -n 's/^- START=\([0-9a-f]\{40\}\)$/\1/p' "$LOG" 2>/dev/null | head -n 1)
BG=app/build.gradle; BG0=c017a4d9b47745f1377db91ea7f61d831743c639; BG1=82cc027eb313c39f774b33c440972c0ef26ecd74
GEN=app/build/generated; CF=com/zegoggles/smssync/DaggerApp_HiltComponents_SingletonC.java; GC=$GEN/hilt/component_sources
FIVE=':app:hiltJavaCompileDebug :app:hiltJavaCompileRelease :app:compileDebugJavaWithJavac :app:compileReleaseJavaWithJavac :app:compileDebugUnitTestJavaWithJavac'
DEXD="$SDK/build-tools/36.0.0/dexdump"; [ -x "$DEXD" ] || DEXD="$DEXD.exe"
c87() { $PY $T87/u087_check.py "$@"; }
san() { [ -s "$1" ] || { echo "san exit=no-input"; return 1; }; rm -f -- "${2:?}"; $PY $T/sanitize.py "$1" "$2" > /dev/null; echo "san $(basename "$2") exit=$?"; }
read87() { # <k> before|switch|after: the reading; one Gradle run
  local k=${1:?} s=${2:?}; [ -e "$WORK/logs/$k-args.log" ] && { echo "read87=STOP log exists"; return 1; }; cp $T87/u087-read.init.gradle.txt "$WORK/u087-read.init.gradle" || return 1
  sha256sum app/build/generated/hilt/component_sources/*/$CF > "$WORK/out/$k-comp-before"
  grun "$k-args" --init-script "$(cygpath -m "$WORK/u087-read.init.gradle")" $FIVE || { echo "read87=STOP no usable run, nothing is judged"; return 1; }
  c87 args "$WORK/logs/$k-args.log" "$WORK/out/$k-args.raw" "$s" > "$WORK/out/$k-args-check.raw"; san "$WORK/out/$k-args.raw" $E/$k-args.txt; san "$WORK/out/$k-args-check.raw" $E/$k-args-check.txt; cat $E/$k-args-check.txt
  sha256sum app/build/generated/hilt/component_sources/*/$CF > "$WORK/out/$k-comp-after"; [ "$s" = switch ] || eqf "$WORK/out/$k-comp-before" "$WORK/out/$k-comp-after"; }
ev87() { # <k> before|after: everything that is saved of one gate
  local k=${1:?} s=${2:?} v b=; mkdir -p "$WORK/$k"; ev_t $k; ev_b $k; cp $MAP/usage.txt "$WORK/$k-usage.txt"; cp $MAP/seeds.txt "$WORK/$k-seeds.txt"
  for v in debug release; do cp $GC/$v/$CF "$WORK/$k-component-$v.java"; done; [ "$k" = I0 ] || b="$WORK/I0-component-debug.java"
  c87 comp "$WORK/$k-component-debug.java" "$WORK/$k-component-release.java" "$s" ${b:+"$b"} > $E/$k-component.txt; cat $E/$k-component.txt
  grep -nE 'class SwitchingProvider|DoubleCheck\.provider' "$WORK/$k-component-debug.java" | tr -d '\r' > $E/$k-component-lines.txt
  c87 form "$WORK/$k-debug.apk" "$WORK/$k-release.apk" "$WORK/$k-mapping.txt" "$DEXD" "$WORK/out/dex" "$s" > $E/$k-form.txt; cat $E/$k-form.txt
  $PY $TL/inv_check.py bound $SP/sprint-025/U-071/evidence/I0-coverage.txt $E/$k-coverage.txt | tail -n 1; }
gate87() { # <k> before|after: the gate, and its evidence only if this very run ended well
  [ -e "$WORK/logs/${1:?}-gates.log" ] && { echo "gate87=STOP log exists"; return 1; }
  gate "$1" || { echo "gate87=STOP no usable run"; return 1; }; [ "$(tail -n 1 "$WORK/logs/$1-gates.log")" = exit=0 ] || { echo "gate87=STOP the gate failed"; return 1; }; ev87 "$1" "${2:?}"; }
cmp87() { # I2 against I0; every line with "exit=" must say 0
  local k=I2 a f x; cmp_t $k "" > "$WORK/out/cmp-t"; sed -n '/^coverage vs I0:/,/^cov-diff exit=/p' "$WORK/out/cmp-t" | grep -v '^cov-diff exit=' > $E/$k-cov-diff.txt; grep -E '^(t-I2|I2-cases|I2-count|bound exit|classes I0)' "$WORK/out/cmp-t"
  c87 cov $E/$k-cov-diff.txt $E/I0-jacoco-packages.txt $E/$k-jacoco-packages.txt; echo "coverage-ruled exit=$?"
  c87 argdiff $E/I0-args.txt $E/$k-args.txt; echo "arguments exit=$?"
  grep -hE '^(NEW-WARNING|NEW-NOTE|GONE)' $E/$k-kotlin-warnings.txt $E/$k-javac.txt; for f in kotlin-warnings javac; do for a in I0 $k; do x=$(tail -n 1 $E/$a-$f.txt | grep -oE '[01]$'); echo "$a $f exit=${x:-missing}"; done; done
  echo "new-warnings exit=$(cat $E/$k-kotlin-warnings.txt $E/$k-javac.txt | grep -cE '^(NEW-WARNING|NEW-NOTE)')"
  for f in kept-names.txt kept-names-all.txt seeds-core.txt ksp-files.txt backup-descriptor.txt manifest-debug.txt manifest-release.txt; do eqf $E/I0-$f $E/$k-$f; done; for a in I0 $k; do LC_ALL=C sort "$WORK/$a-seeds.txt" > "$WORK/out/seeds-$a"; done; eqf "$WORK/out/seeds-I0" "$WORK/out/seeds-$k"
  for a in debug release; do $PY $TL/r8_check.py same-text $E/I0-merged-$a.xml $E/$k-merged-$a.xml; echo "merged-$a exit=$?"; done
  $PY $TL/r8_check.py compare $E/I0-configuration-norm.txt $E/$k-configuration-norm.txt | grep -v '^EQUAL'; echo "configuration-norm exit=${PIPESTATUS[0]}"; grep -hE '^(rules|closure)-exit=' $E/$k-r8.txt | sed 's/-exit=/ exit=/'
  for a in I0 $k; do grep '^PAIR ' $E/$a-services.txt > "$WORK/out/pairs-$a"; done; eqf "$WORK/out/pairs-I0" "$WORK/out/pairs-$k"
  c87 r8 "$WORK/I0-mapping.txt" "$WORK/$k-mapping.txt" "$WORK/I0-usage.txt" "$WORK/$k-usage.txt" $GEN; echo "mapping-and-usage exit=$?"
  c87 apk "$WORK/I0-debug.apk" "$WORK/$k-debug.apk"; echo "apk-debug exit=$?"; c87 apk "$WORK/I0-release.apk" "$WORK/$k-release.apk" "$WORK/I0-mapping.txt" "$WORK/$k-mapping.txt"; echo "apk-release exit=$?"; vcs $k I0
  c87 dex "$WORK/I0-debug.apk" "$WORK/$k-debug.apk" "$DEXD" "$WORK/out/dex" $GEN; echo "dex-debug exit=$?"
  c87 dex "$WORK/I0-release.apk" "$WORK/$k-release.apk" "$DEXD" "$WORK/out/dex" $GEN "$WORK/I0-mapping.txt" "$WORK/$k-mapping.txt"; echo "dex-release exit=$?"
  for a in I0 $k; do grep -E '^WORKER ' $E/$a-form.txt > "$WORK/out/workers-$a"; done; eqf "$WORK/out/workers-I0" "$WORK/out/workers-$k"
  c87 wire "$WORK/I0-component-debug.java" "$WORK/$k-component-debug.java" "$WORK/I0-component-release.java" "$WORK/$k-component-release.java" "$WORK/out/wiring.raw" ${I3REF:+"$I3REF"}; echo "wiring exit=$?"; san "$WORK/out/wiring.raw" $E/$k-wiring.txt | sed 's/ exit=/ written=/'
  tail -n 1 $E/$k-component.txt | sed 's/-exit=/ exit=/'; tail -n 1 $E/$k-form.txt | sed 's/-exit=/ exit=/'; }
i3form() { # AC-3: against U-071's record of I3 (lines 2 to 14 of its extracts); prints the differing lines
  sed -n '4,14p' $SP/sprint-025/U-071/evidence/I14-fix-extracts.txt | tr -d '\r' > "$WORK/out/i3-lines"; grep -m1 '^debug ' $E/I2-component.txt | sed 's/ sha256=.*//'; echo "I3 lines=722 SwitchingProvider=18 DoubleCheck.provider=8"
  git -c core.autocrlf=false diff --no-index -U0 -- "$WORK/out/i3-lines" $E/I2-component-lines.txt | grep -E '^[-+][0-9]'; grep -q '^debug lines=722 SwitchingProvider=18 DoubleCheck.provider=8 ' $E/I2-component.txt && eqf "$WORK/out/i3-lines" $E/I2-component-lines.txt || echo "i3form exit=1"
  if [ -n "$I3REF" ] && [ -s "$I3REF" ]; then echo "full file of I3 sha256=$(sha256sum < "$I3REF" | cut -c1-64), line by line:"; git -c core.autocrlf=false diff --no-index -U0 -- "$I3REF" "$WORK/I2-component-debug.java" | grep -E '^[-+@]' | grep -vE '^(---|\+\+\+) '; echo "full-file-end"; else echo "full file of I3: not available"; fi; }
edit87() { # the one edit of section 3; refuses another start text
  $PY - "$BG" <<'PYEOF'
import sys
p = sys.argv[1]; t = open(p, 'rb').read()
old = b"tasks.withType(JavaCompile) {\n"
new = b"""// U-087: this block has to stay lazy (configureEach). Written as withType(JavaCompile) { ... } it configures every Java compile
// task the moment the task is registered. Hilt's own tasks (hiltJavaCompile<Variant>) then copy the annotation processor options
// of their variant before Hilt's plugin has added its own, and lose -Adagger.fastInit=enabled (Hilt 2.60.1; BUG-037). The
// generated component then has no SwitchingProvider and creates its factories when the app starts. No test or gate notices that:
// after a raise of Hilt or of the Android Gradle plugin, count the lines with "SwitchingProvider" (0 = lost again) in
// app/build/generated/hilt/component_sources/<variant>/com/zegoggles/smssync/DaggerApp_HiltComponents_SingletonC.java
tasks.withType(JavaCompile).configureEach {
"""
if t.count(old) != 1 or b'\r' in t: sys.exit('edit87=STOP the old line is not there exactly once, or the file has CR')
open(p, 'wb').write(t.replace(old, new)); print('edit87=ok')
PYEOF
  [ "$(git hash-object --no-filters $BG)" = "$BG1" ] && echo "blob=after" || { echo "blob=STOP"; return 1; }; }
inject87() { # AC-4 (b): one unchecked call in a scratch copy of the changed tree; one Gradle run, which has to fail
  [ -e "$WORK/logs/I3-inject.log" ] && { echo "inject87=STOP log exists"; return 1; }
  local g L="$WORK/logs/I3-inject.log" F="$WORK/copy-inject/app/src/main/java/com/zegoggles/smssync/U087Inject.java"
  tstate > "$WORK/out/ts-a"; mkcopy inject HEAD || return 1; cp $BG "$WORK/copy-inject/$BG"; echo "copy-blob $(git hash-object --no-filters "$WORK/copy-inject/$BG")"
  printf 'package com.zegoggles.smssync;\n/** U-087 throwaway, only in the scratch copy. */\nfinal class U087Inject { static void f() { java.util.List l = new java.util.ArrayList(); l.add("x"); } }\n' > "$F"
  GDIR="$WORK/copy-inject" grun I3-inject :app:compileDebugJavaWithJavac; g=$?
  [ $g = 0 ] || { rmcopy inject; echo "inject87=STOP no usable run, nothing is judged"; return 1; }
  { echo "unchecked=$(grep -cE '^[^ ].*U087Inject\.java:3: warning: \[unchecked\]' "$L") werror=$(grep -cE '^error: warnings found and -Werror specified' "$L") task-failed=$(grep -cE '^> Task :app:compileDebugJavaWithJavac FAILED' "$L")"
    grep -E '^[^ ].*U087Inject\.java:3: |^error: |^> Task :app:compileDebugJavaWithJavac|^BUILD |^exit=' "$L" | sed -E 's#^\S*[/\\]copy-inject[/\\]##'; } > "$WORK/out/I3-inject.raw"
  rmcopy inject; tstate > "$WORK/out/ts-b"; eqf "$WORK/out/ts-a" "$WORK/out/ts-b" >> "$WORK/out/I3-inject.raw"; san "$WORK/out/I3-inject.raw" $E/I3-inject.txt; cat $E/I3-inject.txt; }
state87() { local b; b=$(git hash-object --no-filters $BG); case $b in $BG0) echo "build.gradle=start" ;; $BG1) echo "build.gradle=changed" ;; *) echo "build.gradle=UNKNOWN $b" ;; esac
  git diff --numstat "${START:-HEAD}" -- $SRC .github; echo "numstat-end"; git status --porcelain --untracked-files=all -- $SRC .github; echo "porcelain-end"; git log --oneline "${START:-HEAD}..HEAD" -- $SRC .github; echo "commits-end"
  tools72; for b in u087_check.py s87.sh u087-read.init.gradle.txt; do echo "$(git hash-object --no-filters $T87/$b) $b"; done; command ls -1d "$WORK"/copy-* 2>/dev/null; echo "copies-end"; b=$(lastrun); [ -n "$b" ] && net "$b"; gstate; }
```

## 4. Steps

### 4.0 Conventions: this block opens every shell call

```bash
unset MSYS_NO_PATHCONV          # from the repository root, in every call; shell state does not persist
export WORK="<the work folder the orchestrator's brief names>"   # one folder for the whole story, outside the repository
export I3REF=""                 # optional: the path of U-071's saved I3 component, only if the brief names it; never written into a repository file
. sdlc/artifacts/build/sprints/sprint-025/U-087/evidence/tools/s87.sh
```

- **The work folder** is the one the brief names (ruling 133). Its path is never written into a repository file. A brief without one: D18. Raw logs, APKs and mappings stay there; evidence gets there through `san` or a tool that prints no path.
- **Every Gradle run goes through `grun`** (`gate87`, `read87` and `inject87` call it): one at a time, in the foreground, tool timeout 600000 ms, with `--no-build-cache --no-configuration-cache`, its own `exit=` line, and a search for a refusal (`net=`). `grun` refuses an existing log, a busy daemon, a refresh, writer mode, and any run after a refusal. **Each of the three judges the log of this very run only:** it stops if the log exists already or if `grun` did not end with `net=ok`, and `gate87` makes the evidence only after `exit=0`. If the harness moves a run to the background: wait for the notice, start nothing.
- **Never `--refresh-dependencies` or `--write-verification-metadata`** (rulings 136, 138). `net=ok` is the only good end; a bare `403` in a stack-trace line does not count as a refusal and is not matched.
- **A changed debug APK proves nothing by its hash:** it is not byte-reproducible since U-076. No step compares the hash of two builds. The SHA-256 only identifies the two files for the device step. "Equal" for an APK means: the same entries by name; each entry equal in size and CRC, except the named ones; the dex files class by class and method by method (instructions, flags, supertypes, field values), in the release after translation to original names. **Limits:** not compared: debug information, annotations, and the contents of switch and array tables (only their size). That these are equal follows from equal sources, equal generated files and equal compiler arguments, not from this comparison. **The one class known to vary by itself in a debug build,** `DaggerApp_HiltComponents_SingletonC$SingletonCImpl` (a parameter name in its debug information, Record 62), is a class of the component and allowed anyway. This touches AC-6 and IC-1 only.
- No external `diff` or `cmp` (`eqf` and `git diff --no-index` are fine), no `unzip` or `zipinfo`, `command ls` for a plain listing, never `python` writing text without a set line end.
- A removal path is never built by hand from a variable; `rmcopy` checks its name and the folder first. If the harness refuses it, write the path out in full.
- **The framework's hooks change** the story's front matter, its row in the sprint plan and `sdlc/.skill-context.json`. They are not edited back and not staged. Every `git status` here names the build paths only.
- A session stops no process it did not start. A hung command of its own is reported and left. No adb, no device.
- Git's warning "LF will be replaced by CRLF" is expected and harmless.
- **Any output that is not the expected one is looked up in section 7 before anything else is done.**

### I0 — Start state and baseline (runs 1 and 2; no tracked file changes)

1. **The tools** (the one call without the block):
```bash
P=sdlc/artifacts/build/sprints/sprint-025/U-087; mkdir -p $P/evidence/tools
python -I -X utf8 -c "
import re, sys
t = open(sys.argv[1], encoding='utf-8', newline='').read().replace('\r\n', '\n')
for n, b in re.findall(r'^<!-- file: (\S+) -->\n\x60{3}\w+\n(.*?)^\x60{3}$', t, re.S | re.M):
    open(sys.argv[2] + '/' + n, 'wb').write(b.encode()); print(n)
" $P/plan.md $P/evidence/tools
git hash-object --no-filters $P/evidence/tools/u087_check.py $P/evidence/tools/s87.sh $P/evidence/tools/u087-read.init.gradle.txt; bash -n $P/evidence/tools/s87.sh; echo "syntax-exit=$?"
```
   → three names, the three blobs of 3.2, `syntax-exit=0`. Row D2.
2. **Begin `$W/implementation-log.md`** with the Write tool: a title and, on a line of its own, `- START=<git rev-parse HEAD>` (40 digits; `s87.sh` reads it). Then the section "Hand-over" (section 6), brought up to date after every finished step.
3. **Start state:**
```bash
{ date -u +%Y-%m-%dT%H:%M:%SZ; echo "START $START"; git rev-parse --abbrev-ref HEAD; git merge-base --is-ancestor c0c27c61 HEAD; echo "plan-head-ancestor-exit=$?"
  for s in 071 072 084; do for g in $(git ls-files "$SP/sprint-025/U-$s-*.md"); do echo "U-$s $(git show "HEAD:$g" | grep -m1 '^status')"; done; done
  state87; git ls-files --eol $BG; echo "old-line=$(grep -cxF 'tasks.withType(JavaCompile) {' $BG) at $(grep -nxF 'tasks.withType(JavaCompile) {' $BG | cut -d: -f1)"
  grep -nE 'dagger.*2\.60\.1' build.gradle $BG; git grep -n "fastInit" -- ':!sdlc'; echo "fastInit-grep-exit=$?"
  for f in gradle.properties "$HOME/.gradle/gradle.properties"; do grep -qi 'fastInit' "$f" 2>/dev/null && echo "fastInit set" || echo "fastInit not set"; done
  env | grep -qi 'fastInit' && echo "environment set" || echo "environment not set"; echo "init-scripts=$(command ls "$HOME"/.gradle/init.d/ "$HOME"/.gradle/init.gradle* 2>/dev/null | grep -c .)"
  git grep -h "@Test" HEAD -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"; } > "$WORK/out/I0-start.raw" 2>&1
san "$WORK/out/I0-start.raw" $E/I0-start.txt; cat $E/I0-start.txt
```
   → `plan-head-ancestor-exit=0`; three times `status: done`; `build.gradle=start`; nothing before `numstat-end`, `porcelain-end`, `commits-end` and `copies-end`; `tools=ok`; the three blobs; `gstate-end` without a build; `i/lf    w/lf`; `old-line=1 at 190`; Hilt's five lines (root `:21`; app `:182`, `:183`, `:186`, `:187`); `fastInit-grep-exit=1`; `fastInit not set` twice; `environment not set`; `init-scripts=0`; `1017`. Rows D1, D2, D16.
4. **Run 1, the baseline gate:** `gate87 I0 before` (the gate and, after `net=ok exit=0` of this run, `ev87 I0 before`). The gate is `clean :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestReport :app:jacocoTestCoverageVerification :app:assembleRelease`, caches off, without `--warning-mode all`.
   → `net=ok exit=0`; `tests=1017 failures=0 errors=0 skipped=2`; `cov-floors-exit=0`, `kwarn-exit=0`, `javac-exit=0`, `bound-exit=0`, `rules-exit=0`, `closure-exit=0`; `so=0` twice; both components `lines=614 SwitchingProvider=0 DoubleCheck.provider=8`, eight `scoped` names, `comp-exit=0`; `SwitchingProvider=0` in the debug dex and in the mapping, three `WORKER` lines, `form-exit=0`. Rows D3, D5, D6.
5. **Run 2, the reading:** `read87 I0 before` → `net=ok exit=0`; five lines `UP-TO-DATE`; both Hilt tasks `fast-init=0`, the three others `fast-init=1`; `args-exit=0`; `I0-comp-after vs I0-comp-before exit=0`. Rows D3, D4.

**Where the "before" records lie:**

| Record | Evidence | Work folder |
|--------|----------|-------------|
| arguments of the five tasks | `I0-args.txt`, `I0-args-check.txt` | `logs/I0-args.log` |
| component | `I0-component.txt`, `I0-component-lines.txt` | `I0-component-debug.java`, `…-release.java` |
| R8 | `I0-kept-names.txt`, `-kept-names-all`, `-seeds-core`, `-usage-core`, `-configuration-norm`, `-r8`, `-services` | `I0-mapping.txt`, `I0-usage.txt`, `I0-seeds.txt` |
| APKs, manifests | `I0-apk.txt` (SHA-256), `-apk-entries-*`, `-apk-crc-*`, `-manifest-*`, `-merged-*`, `-form` | `I0-debug.apk`, `I0-release.apk` |
| tests, coverage, classes | `I0-cases.txt`, `-junit-totals`, `-jacoco-packages`, `-jacoco-classes`, `-coverage` | `I0-jacoco.xml` |
| warnings | `I0-kotlin-warnings.txt`, `I0-javac.txt` | `logs/I0-gates.log` |

`$WORK/I0-debug.apk` is the baseline APK of the device step.

### I1 — The diagnosis, judged before any edit (no run)

```bash
state87 | head -n 1; tail -n 1 $E/I0-args-check.txt; grep -hE '^(debug|release) ' $E/I0-component.txt; grep -E '^:app:hiltJavaCompile(Debug|Release) (arg|from)' $E/I0-args.txt; grep -E 'JavaWithJavac from .*Hilt' $E/I0-args.txt; grep -c 'dagger.fastInit' $E/I0-javac.txt; grep -E '^:app:compile(Debug|Release)JavaWithJavac arg [0-9]+ -(Werror|Xlint:unchecked)$' $E/I0-args.txt
```
→ `build.gradle=start`; `args-exit=0`; 614 and 0 twice; the six arguments of 1.3 for each Hilt task and no `from` line for them; one `from …HiltCommandLineArgumentProvider… 4` for each of the three other tasks; `1`; **four lines, `-Werror` and `-Xlint:unchecked` for the debug and for the release task.** All four go into the log: the tool's control asserts them for the debug task only.
**The described cause fits** when `I0-args-check.txt` and `I0-component.txt` both say `answer=expected`: the option is missing at both Hilt tasks, is there at the three others, and the form is missing in both variants. Write this into the log under "Diagnosis (before the edit)" with the UTC time and the two readings. Any other result: **D3, stop, no edit.** Arguments that differ from 1.3 in another way, with the option missing: recorded; the prediction was reading, the comparison is against this baseline.

### I2 — The change, and the cause confirmed or refuted (runs 3 to 5)

1. `edit87; state87` → `edit87=ok`, `blob=after`; `build.gradle=changed`; `7	1	app/build.gradle` alone before `numstat-end`; ` M app/build.gradle` alone before `porcelain-end`; nothing before `commits-end`. Row D2.
2. **Run 3, without `clean`:** `read87 I2-switch switch` → `net=ok exit=0`; both Hilt tasks `EXECUTED … fast-init=1`; `compileDebugJavaWithJavac` and `compileReleaseJavaWithJavac` `UP-TO-DATE`; `args-exit=0`. The unit-test compile may run or not: the component is on its class path.
   This run proves the instrument (2.3). **It judges AC-2 in one case only (ruling 180):** `args-exit=3`, that is, both Hilt tasks ran in a complete reading and the option is missing at either. Then the developer may leave out runs 4 to 6 and go to D7 with this reading; AC-2 is recorded as "refuted at the first reading after the edit; the gate from `clean` was not run (ruling 180)".
   Any other unexpected argument or outcome, `answer=none` included, is recorded, and step 3 decides. In particular, Hilt tasks found up to date **without** the option are not this case (SC-6). If a Hilt task fails to compile: D7. Any other failure of Gradle: its own row (D19 to D22, D26).
3. **Run 4:** `gate87 I2 after`. **Run 5:** `read87 I2 after`.
   → as at I0, but: both components `SwitchingProvider=` above 0 (18 and 722 lines expected), `scoped bindings equal the baseline's: 8`, `comp-exit=0`; the nested classes in the debug dex and in the mapping, `form-exit=0`; the reading `UP-TO-DATE` five times, both Hilt tasks `fast-init=1`, `args-exit=0`. Rows D3 to D7.
4. **AC-2 is met** when `I2-args-check.txt` ends `args-exit=0` and `I2-component.txt` ends `comp-exit=0`. The log then states the cause as established and cites both pairs of readings.
   **D7 applies only if** a Hilt task shows `fast-init=0` in a complete reading (`args-exit=3`), a component shows `SwitchingProvider=0` (`comp-exit=3`), or a Hilt task failed to compile. Then the roll-back below, and the story stops. **Any other `STOP` line goes to its own row** (D4 for the reading, D8a for the component), and the edit then stays.

**Roll-back (D7 only):**
```bash
rs $BG; state87 | head -n 4; git diff --quiet HEAD -- $BG; echo "diff-exit=$?"
```
→ `rs-ok 1`, `build.gradle=start`, nothing before `numstat-end`, `diff-exit=0`. This is the only restore by Git the plan allows, for this one file. The build folder still holds the changed build; the log says so.

### I3 — The comparisons (run 6)

1. **All comparisons in one call** (no Gradle; about a minute):
```bash
cmp87 > "$WORK/out/cmp.raw" 2>&1; san "$WORK/out/cmp.raw" $E/I2-compare.txt; grep -E ' exit=([1-9]|m)|^STOP' $E/I2-compare.txt; echo "bad=$(grep -cE ' exit=([1-9]|m)' $E/I2-compare.txt) good=$(grep -c ' exit=0' $E/I2-compare.txt)"
```
   → no line before it, **`bad=0 good=35`**. A lower `good` means that a check did not run: D8.

| Criterion | Lines of `I2-compare.txt` | Must read | Row |
|-----------|---------------------------|-----------|-----|
| AC-4 (a) | `:app:…`, `arguments exit` | three times `EQUAL`; both Hilt tasks `6 -> 10, added:` the four of 1.3. `hiltJavaCompileDebugUnitTest` is not read: it has no source (`NO-SOURCE` in both gates), so its arguments have no effect. If a gate shows another outcome, record it | D9 |
| AC-4 (c) | `new-warnings exit`, `… kotlin-warnings exit`, `… javac exit` | 0. The tools stop as `BLIND` on a log without any warning; the 31 known Kotlin warnings and javac's lines on the vendored module are the control | D10 |
| AC-5 | `kept-names`, `kept-names-all`, `seeds-core`, `seeds-I2`, `configuration-norm` (`ALL EQUAL`), `rules`, `closure`, `mapping-and-usage exit` | 0; every `mapping` and `usage` line of kind `component`, `factory …` or `dagger` | D11 |
| AC-6 | `manifest-*`, `merged-*`, `backup-descriptor`, `ksp-files`, `pairs-I2`, `apk-debug`, `apk-release`, `vcs`, `dex-debug`, `dex-release` | 0; `so=0`; `CONTENT` lines for dex files, the baseline profile and, if HEAD moved, the version entry only; the component among the `dex` lines (else `BLIND`) | D12, D13 |
| AC-7 (a) | `t-I2`, `I2-cases`, `I2-count` | 0 | D14 |
| AC-7 (b) | `I2-coverage.txt` from `ev87` (`cov-floors-exit=0`), `bound exit` | 0 | D5, D15 |
| AC-7 (c), (d) | `form`, `gate`, `activity` or `NOT RULED` lines, `coverage-ruled exit`, `classes I0 n I2 n` | 0; the two numbers equal. Predicted: the three `$InstanceHolder` classes 1/1 to 0/1 | D15 |
| IC-1, IC-2 | `form exit`, `comp exit`, `workers-I2` | 0 | D13 |
| AC-3, IC-2 | `bindings … -> …`, `wiring exit`; the table is `I2-wiring.txt` | 0; `17 -> 13`, `maps and injections 8 -> 8`; every row `equal` or, for the application context and the three workers, `only before` | D13a |

   **Into the log, by hand from this file:** every differing class of `mapping`, `usage` and `dex` with its kind, and one cause for each kind: the component is generated in the other form; a factory's `create`, constructor and `get` are no longer called and R8 removes them, or are called again; `dagger.*` helpers come or go with their only caller. Differences are listed by class, not line by line; the log says so. **A class `App_HiltComponents…` among them is listed apart, with a cause of its own:** its source was equal between U-071's I3 and I4, so none is expected in the debug dex.
   **The wiring table** goes into the log as it stands in `I2-wiring.txt`, with one line: the two components differ only in the form (cases of the `SwitchingProvider` in place of factory fields) and in the generated method names, which it names; or what else differs (D13a).
2. **AC-3:** `i3form > "$WORK/out/i3form.raw"; san "$WORK/out/i3form.raw" $E/I2-i3form.txt; cat $E/I2-i3form.txt` → `debug lines=722 SwitchingProvider=18 DoubleCheck.provider=8`, no `+` or `-` line, `exit=0`: the eleven recorded lines of I3 (classes, scoped bindings, line numbers) are equal. The names `…OfListenableWorker` in methods of the component (at I3 `…Of`) came with Hilt 2.60.1 and are in the baseline already; they do not change a count. Row D8a for anything else.
   **The full file of I3 is an optional extra.** The committed record has its counts and eleven lines only. If the brief names the file, set `I3REF` in 4.0 before step 1: `cmp87` adds one line to `I2-wiring.txt` (bindings that differ from I3's: none expected), and `i3form` prints every differing line after `full file of I3 sha256=2d437f00…`. Each line goes into the log with its cause: what Hilt 2.60.1 writes differently from 2.59.2. That is the line-by-line explanation AC-3 asks for if 18 or 722 is not met. If the brief names none, the output and the log say `not available`. **No step fails for its absence.**
3. **Run 6, AC-4 (b):** `inject87`. It makes `$WORK/copy-inject` from `git archive HEAD` (no `.git`, no build output) with the changed `app/build.gradle`, writes one new file `app/src/main/java/com/zegoggles/smssync/U087Inject.java` whose third line calls `add` on a raw `List`, runs `:app:compileDebugJavaWithJavac` there, removes the copy, and compares a fingerprint of the checkout (HEAD, refs, index, files, ignored folders, build outputs) before and after.
   → `outputs=0 git=0`; `copy-blob 82cc027eb313c39f774b33c440972c0ef26ecd74`; `net=ok exit=1` (**this run has to fail**); `rmcopy=ok inject`; `unchecked=1 werror=1 task-failed=1`; the lines `…U087Inject.java:3: warning: [unchecked] …` and `error: warnings found and -Werror specified`; `ts-b vs ts-a exit=0`. That the same tree compiles without the call is run 4. Row D17.

### I4 — End (no run)

1. **Final checks:**
```bash
{ date -u +%Y-%m-%dT%H:%M:%SZ; state87; git diff -U0 "$START" -- $BG | grep -E '^[-+]'; git diff --stat "$START" -- app/src k9mail-vendored gradle; echo "sources-end"; git grep --untracked -h "@Test" -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"
  for k in I0 I2; do echo "$k head=$(cut -c1-8 "$WORK/out/$k-head") debug-apk $(sha256sum < "$WORK/$k-debug.apk" | cut -c1-64) recorded=$(grep '^debug ' $E/$k-apk.txt | grep -c "$(sha256sum < "$WORK/$k-debug.apk" | cut -c1-64)")"; done; echo "blobs $BG0 $BG1"; } > "$WORK/out/I4.raw" 2>&1; san "$WORK/out/I4.raw" $E/I4-final.txt; cat $E/I4-final.txt
```
   → `build.gradle=changed`; `7	1	app/build.gradle` alone; ` M app/build.gradle` alone; nothing before `commits-end`, `copies-end` and `sources-end`; `tools=ok`; one `-` line and seven `+` lines of 3.1 (plus Git's two header lines, `---` and `+++`); `1017`; `recorded=1` twice. `net=ok exit=1` is run 6. Row D16.
2. **For the device step:** `$WORK/I0-debug.apk` (built from blob `c017a4d9…`) and `$WORK/I2-debug.apk` (blob `82cc027e…`), with their SHA-256, go into the hand-off message and the log. They are not deleted and not rebuilt: a new build has another hash.
3. **The log's sections:** Hand-over; start conditions SC-1 to SC-6 with result; Diagnosis (before the edit); The change; AC-3 to AC-8 and IC-1 to IC-3, each with command, file and reading (the AC-4 entry cites DES-MODERNIZATION-014, D3: "`:app` compiles Java with `-Werror -Xlint:unchecked`"; never remove `-Werror`, never add a suppression); the classes that differ, by kind with cause; the wiring table; coverage lines by ruling; **Runtime Claims (section 5)**; Gradle runs (number, purpose, `exit`, `net`); rows of section 7 that fired; "AC-9: the orchestrator's"; hand-overs of section 9.4. Its last lines name the next step ("reviews").
4. **Hygiene, last:** `git ls-files -o --exclude-standard -- $W | grep -v '/plan.md$' | xargs -n 100 $PY $TL/scan.py | grep -v '^OK'; echo "scan-end"` → nothing before `scan-end`. Row D18.

**Gradle runs: 6** (3 if ruling 180's short way ends the story). Measured on this machine before: a gate 1 min 39 s to 3 min 7 s in the last stories (depth check; the upper figure from `clean`, U-072), an up-to-date run 12 to 15 s (U-071), the failing compile 40 s (U-072). QA's own gate and reading come on top, so the story stays within its six to nine.

## 5. Runtime Claims of the Implementation Log

The framework's checklist asks for a probe, or a true reason, for every claim no reading can settle. **The log makes these eight and no others; each probe is seen giving the other result once. No escape hatch is used.**

| # | Claim | Probe | Seen the other way |
|---|-------|-------|--------------------|
| R1 | With the block as it was, neither `hiltJavaCompileDebug` nor `hiltJavaCompileRelease` receives `-Adagger.fastInit=enabled`; with the lazy block both do | `read87 I0 before`, `read87 I2 after` | each reading is the other's counter-example. The provider itself is absent at both Hilt tasks before the edit and present after it (`from` lines); only the reason for the order is read |
| R2 | The reading does not change what it measures | outcomes `UP-TO-DATE` in both; component hashes equal | `read87 I2-switch switch`: Hilt tasks `EXECUTED` |
| R3 | The component of both variants is in the fast-init form with the lazy block, and was not before; the eight scoped bindings are the same, and every binding, both maps and `App`'s injections are made of the same things in the same order | `ev87` in both gates: `…-component.txt`; `wire` in `cmp87`: `I2-wiring.txt` | I0; planning saw `wire` stop on five wrong components (T14) |
| R4 | The nested `SwitchingProvider` classes are in the debug APK's dex files and in the release mapping | `…-form.txt` | I0 |
| R5 | A javac `[unchecked]` warning in the app's main Java source still fails the build | `inject87` | run 4 compiles the same tree without the call |
| R6 | The arguments of the app's three other Java compile tasks are equal before and after; the Hilt tasks lost none | `argdiff` in `cmp87` | the two Hilt lists differ in the same comparison; run 3 says `UP-TO-DATE` for the two main compile tasks |
| R7 | In both APKs only classes of the component, generated factories and `dagger.*` differ; entries, manifests, kept names, seeds and rules are equal | `cmp87`: `apk`, `dex`, `r8`, `eqf` lines | the same comparison finds the component; planning saw it stop on changed app classes (section 10, T5) |
| R8 | The 1017 test cases are the same by name and result, and coverage differs only in ruled lines | `cmp87`: `t-I2`, `I2-cases`, `cov` | planning saw `cov` stop on one other line (T7) |

**Measured** (a run's output): R1 to R8. **Read** (not observed): why the eager block loses the option (1.3, C-1 to C-5); that `allCompilerArgs` is all that javac gets from the build script and the plugins. The log words the cause as: "this edit, and nothing else, brings the option and the form back; by reading, because …".
**Read from the generated text, not run:** the worker map names the three workers, and the names are in the release dex as often as before (IC-2).

**Not claimed:**
- that the app starts faster, or by how much. AC-9 measures a debug build on a virtual device and says little about the release build (R27);
- that WorkManager has created a worker from the changed build on a device. The unit tests run on Robolectric; the device step can observe one regular backup (section 9a, step 6);
- that no other build configuration would lose the option again, or that the block is the only cause that could ever do so;
- anything about the release APK at run time;
- that debug information, annotations and the contents of switch and array tables in the dex files are equal: they are not compared;
- that a difference in the start times, in either direction, is caused by the form;
- that the three workers were created through the component in a test: no unit test uses `HiltWorkerFactory` with it. The wiring is read from the generated text.

**Skeleton** (`<…>` from the evidence):
~~~markdown
## Runtime Claims

Eight claims, each with a probe that was also seen giving the other result; no escape-hatch entry. The functions are in `evidence/tools/s87.sh`; each Gradle command stands in the section "Gradle runs".

- **Claim:** With `tasks.withType(JavaCompile) { … }` neither Hilt compile task received `-Adagger.fastInit=enabled`; with `configureEach` both do.
  **Class:** other: build configuration order
  **Probe design:** A listener on the task graph prints `options.allCompilerArgs` when the task is about to run, directly after a gate from `clean` that ran without the listener. It would fail if the option were there before or missing after. Control: `-Werror` and `-Xlint:unchecked` for `compileDebugJavaWithJavac`.
  **Probe command + raw output:** `read87 I0 before`: `<two Hilt lines>`; `read87 I2 after`: `<two Hilt lines>`; `I0-args.txt`, `I2-args.txt`
  **Limits:** why the order matters is read in the plugins' sources, not observed.
- **Claim:** The reading does not change what it measures.
  **Class:** other: build tool state
  **Probe design:** Gradle finds each task up to date after the undisturbed gate. It would fail if an input differed: right after the edit it did not find them so.
  **Probe command + raw output:** `<five lines of I0-args-check.txt>`; `<Hilt lines of I2-switch-args-check.txt>`; `<two "comp-after vs comp-before" lines>`
- **Claim:** The generated component of both variants is in the fast-init form; its eight scoped bindings are those of before.
  **Class:** other: generated code
  **Probe design:** Counts and hashes of the files a gate from `clean` generated, and each binding followed to what it is made of. It fails on the baseline's files and on a component with a changed wiring.
  **Probe command + raw output:** `<debug and release line of I0-component.txt and I2-component.txt>`; `<last lines of I2-component.txt>`; `<"bindings" and "wiring exit" lines of I2-compare.txt>`
- **Claim:** The form is in the debug APK's dex files and in the release build's mapping.
  **Class:** other: packaging
  **Probe design:** Class descriptors of the packaged dex files; class names of `mapping.txt`. Zero at the baseline.
  **Probe command + raw output:** `<"debug dex" and "release mapping" lines of I0-form.txt and I2-form.txt>`
- **Claim:** A `[unchecked]` warning in the app's main Java source still fails the build.
  **Class:** other: compiler rule
  **Probe design:** One such call in a scratch copy of the changed tree; the same tree without it compiled in the gate.
  **Probe command + raw output:** `inject87`: `<I3-inject.txt>`
- **Claim:** The three other Java compile tasks receive the same arguments as before, and the Hilt tasks lost none.
  **Class:** other: build configuration order
  **Probe design:** Both readings compared as lists; the comparison finds the added arguments of the Hilt tasks.
  **Probe command + raw output:** `<five task lines of I2-compare.txt>`
- **Claim:** In both APKs only classes of the component, generated factories and `dagger.*` classes differ.
  **Class:** other: packaging
  **Probe design:** Entries by name, size and CRC; dex files method by method, the release by original names. It would print STOP for any other class, and BLIND if the component were not found different.
  **Probe command + raw output:** `cmp87`: `<"classes that differ" and "exit=" lines of apk, dex, mapping, usage>`
  **Limits:** not compared: debug information, annotations, and the contents of switch and array tables (only their size). That these are equal follows from equal sources, equal generated files and equal compiler arguments, not from this comparison.
- **Claim:** The same test cases ran with the same results; coverage differs only in lines the rulings name.
  **Class:** other: test run
  **Probe design:** Case lists and per-line coverage of both gates.
  **Probe command + raw output:** `<t-I2, I2-cases, coverage lines of I2-compare.txt>`

**Not claimed:** <the lines of plan section 5>
~~~

## 6. Sessions and Hand-over

**One session.** Six runs and one edit; the reading is this plan and the story. Safe stopping points: after I0, I1, I2 step 4, I3 step 1, I3 step 3. **Never while Gradle runs, never between `edit87` and the end of step 3 of I2 unless a row says so.** A session that knows part of its work only from a summary stops at the next of these points. The natural place to divide is after I1: up to there nothing has changed.

"Hand-over" in the log holds at any time: last finished step and next step; the blob of this plan (`git hash-object`); `START`; what `state87` printed; runs so far with `exit` and `net`; rows that fired.

**A later session runs first,** after 4.0: `state87`. It must see `tools=ok`, the three blobs, nothing before `commits-end` and `copies-end`, no build in progress, the last run `net=ok`, and:

| Stopped after | `state87` begins with | Must be in the work folder | Goes on with |
|---------------|-----------------------|----------------------------|--------------|
| I0, I1 | `build.gradle=start` | `I0-debug.apk`, `I0-release.apk`, `I0-mapping.txt`, `I0-usage.txt`, `I0-seeds.txt`, `I0-jacoco.xml`, `I0-component-debug.java`, `out/I0-head`, `out/I0-count.txt`, `logs/I0-gates.log` | I1 (repeat the judgement), then I2 |
| I2 | `build.gradle=changed`, numstat `7 1` | the same and their `I2-` counterparts | I3 step 1 |
| I3 step 1 | the same | the same | I3 step 2 |
| I3 step 3 | the same; `net=ok exit=1` | the two debug APKs | I4 |

A file of the work folder missing: D18. Another state: D16. Nothing is repaired by hand.

## 7. Decision Table

"Stop" means: nothing further is run or edited; the tree stays as it is unless the row says otherwise; the output goes into the log; the session reports. **Never a repair, never a second cure.**

| Row | Observation | What the developer does |
|-----|-------------|-------------------------|
| D1 | A story of SC-1 not `done`; HEAD not a descendant of `c0c27c61`; another Hilt version, another count than 1017, `fastInit` found or set anywhere, an init script in the Gradle user home; a change on the build paths | Stop (SC-1 to SC-4). Never stash or restore someone else's change |
| D2 | A tool blob differs after a second extraction; `tool-DIFFERS`; `app/build.gradle` is not `c017a4d9…`; `edit87=STOP` or `blob=STOP` | Stop. No text is adapted. After `blob=STOP` first the roll-back of I2 |
| D3 | **The cause does not fit** (I0, I1): `args-exit=3` or `comp-exit=3`, that is, a Hilt task has the option, or the form is there; or the three other tasks lack the option | Stop before any edit; report both readings |
| D4 | `args-exit=1` in runs 2 and 5: the reading is `BLIND` or incomplete, or a task is not `UP-TO-DATE`, also when the option is as expected; or `read87=STOP`; or a component hash changed through the reading | It does not count, and it refutes nothing: at I2 the edit stays. Stop and report the lines and Gradle's outcome. No other way of reading is tried |
| D5 | A gate fails; failures or errors above 0; skipped not 2; a package below its floor | Except D19 and D20: stop. At I2 the edit stays in the tree for the report unless D7 applies. No floor is touched |
| D6 | `ev87` prints another `exit=` than 0, `so=` above 0, or a missing file | Except where D3, D7 or D8a applies: run `ev87` once more on the same outputs. If it stays: stop |
| D7 | **The form does not come back:** `args-exit=3` in run 5 (a Hilt task shows `fast-init=0` in a complete reading); `comp-exit=3` after run 4 (a component shows `SwitchingProvider=0`); a Hilt task fails to compile in run 3 or 4 (for example "options were not recognized" under `-Werror`); or `args-exit=3` in run 3, if the short way of ruling 180 is taken. **Nothing else is D7** | Finish the readings that are possible (not after a failed compile, not on the short way), **roll back** (I2), report every reading. The report says that the readings do not show who configured the task early; finding that out is a new step, and the orchestrator's decision. The story stops, BUG-037 stays open. Nothing else is tried |
| D8 | `good` below 35 with `bad=0`, or `exit=missing` | A check did not run. `cmp87` once more; if it stays: stop |
| D8a | `comp-exit=1`: debug and release differ, a scoped binding differs or a worker is missing from the map; or the component differs from I3's record: other counts, or a `+` or `-` line of the eleven | Finish I3, record the lines and the full difference to `$WORK/I0-component-debug.java`, then stop: the orchestrator accepts each line only with one of AC-3's three reasons. By L6 no binding has changed since I4, so that reason is not expected |
| D9 | `argdiff`: an argument gone, added beyond the list, in another order, or another setting | Stop (AC-4) |
| D10 | `new-warnings` above 0; `kwarn-exit=1` or `javac-exit=1`; `BLIND` | Stop. A `GONE` line is recorded and is no stop |
| D11 | A kept name, seed, rule section or manifest class differs; or a `NOT ALLOWED` line of `mapping` or `usage` | Stop. The line "only R8's running number …" is no difference (SC-1) |
| D12 | A manifest or an entry list differs; an entry's content differs that is not a dex file, the profile or the version entry; `vcs exit=1` | Stop |
| D13 | `dex`: a `NOT ALLOWED` class, or the component not among the differing ones; `form`: nested classes missing, a worker name changed | Stop; the log gets the class and the members the tool names |
| D13a | `wiring exit=1`: another dependency, order, scope, map entry or injection; a binding that comes or goes beyond the four expected; debug and release wired differently; or `BLIND` | Stop, the edit stays. The log gets the row of `I2-wiring.txt` and the lines of both components. The option changes how the text is written, not what is bound, so a real difference would be a fault in Dagger. After `BLIND` the table is made by eye in the same form from the two files and marked as such; the orchestrator decides whether it counts |
| D14 | A test case missing, added or with another result | Except D19: stop (AC-7 (a)) |
| D15 | `NOT RULED`, or a package value outside the ruled ones; a class new or gone | Stop. **Accepted without a stop, in either direction:** the five lines of `CredentialMigrationGate.java` (`preferences` 476 or 471 of 574); the ten lines of `MainViewModel.kt` with `activity` at any value from 188 to 198 of 1008 (ruling 179); the three `$InstanceHolder` lines. If the three do **not** fall, that is recorded: a wrong prediction, no fault. |
| D16 | `state87`, a final check or the numstat differs; a commit on the build paths after `START` | Stop. Commits of documents are no matter |
| D17 | Run 6 does not fail, or one of the two messages is missing; `mkcopy` or `rmcopy` prints `STOP`; the fingerprint differs | Stop. `unchecked=0` or `werror=0` with `exit=1` means it failed for another reason: AC-4 (b) is not shown. A copy that cannot be removed is named and left; no process is killed |
| D18 | The brief names no work folder; a file of it is missing; `san` refuses; the scan finds a line | No folder: ask, start nothing. Missing "before" files: the baseline must be made again on the start text, which is the orchestrator's decision. `san` or scan: find the source of the text and make the evidence again through `san`; never edit a result |
| D19 | The only failures are class-level ones with "Couldn't create lock file … `.robolectric-download-lock`" (rulings 118, 122) | Not conclusive. Once: `again "$WORK/logs/<k>-gates.log" && keeplog "$WORK/logs/<k>-gates.log"`, then the same gate and `ev87`. A second time: stop |
| D20 | A log without `exit=` (cut-off run) | `net` on it. Stop and report; a repeat, once, only in a later session through `again` and `keeplog`, and at I2 only with the edit still in place (`state87`) |
| D21 | **`net=REFUSED`, or `OTHER` with "Could not GET" or "HEAD"** (HTTP 403 or 429 on a request, "Too Many Requests", "rate limit") | **The session ends at once** (rulings 136, 138): no second run, no other address, no download. Report host, file name and time. `grun` refuses further runs. `net=FAULT` (timeout, reset): one repeat through `again` and `keeplog`, then stop |
| D22 | A run asks for a verification entry, or verification fails | Stop. No dependency changed, so nothing here can need one |
| D23 | `grun=STOP a build is in progress or unknown` | Start nothing, stop no process, report |
| D24 | A tool disappears, "bash.exe not found", a process is killed without a visible reason | Stop and report (endpoint protection). Work around nothing. If the edit was half done, `state87` in the next session shows it |
| D25 | The story's front matter, its sprint-plan row or `sdlc/.skill-context.json` changed | The hooks did it. Leave it, go on |
| D26 | Anything no row covers | Stop. The developer decides no scope question |

## 8. The Orchestrator's Commit, and the Checks After It

**Before the build** the orchestrator commits this plan and the three gate reports (`plan-review.md`, `contract-verification.md`, `expert-depth-check.md`); `START` is that commit or a later documentation commit. The list below names only what the build produces.

**Files:** `app/build.gradle`; `$W/implementation-log.md`; everything `git ls-files -o --exclude-standard -- $W/evidence` lists (78 files if no row fired: 3 tools; 34 of I0, `I0-start` included; 39 of I2, among them the two of the reading right after the edit, `I2-compare`, `I2-wiring` and `I2-i3form`; `I3-inject`; `I4-final`); then the reviews' own files. By explicit path. Not in it: `sdlc/.skill-context.json`.

**After the commit** (`END`; 4.0 first):
```bash
git diff --numstat $START $END -- app k9mail-vendored build.gradle settings.gradle gradle.properties gradle gradlew gradlew.bat .github   # 7 1 app/build.gradle, nothing else
git rev-parse $END:app/build.gradle                              # 82cc027eb313c39f774b33c440972c0ef26ecd74
git diff --stat $START $END -- app/src k9mail-vendored            # nothing (IC-3)
git grep -h "@Test" $END -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"     # 1017
```
**Rollback:** `git revert` of that commit. It brings back the start blob; nothing is needed on a device. After it, BUG-037 is open again.

**For QA's own run:** another work folder; `gate87 QA after`, `read87 QA after` and `c87 comp` on the two generated files need nothing of the developer's. The `I0-` files of the developer's work folder allow `cmp87` to be repeated without Gradle.

## 9. Risks, Scope Concerns, Hand-overs

### 9.1 Risks

| # | Risk | Likelihood / effect | Covered by |
|---|------|---------------------|------------|
| K1 | The inference is wrong | low / the story stops | I1, D7; all links of 1.3 are read, C-7 is observed |
| K2 | The reading disturbs the build | very low / a wrong diagnosis | 2.2, 2.3; run 3 shows the proof can fail |
| K3 | The listener's output is broken up in the real log | low / one stop | complete-reading check, D4 |
| K4 | An argument is lost through the order of actions | very low / a compiler rule silent | C-8, AC-4 (a), run 6 |
| K5 | A new option fails the Hilt tasks under `-Werror` | low / one stop | C-9, D7 |
| K6 | False stops through R8's short names, order or numbers | seen in planning, handled | 1.4, SC-1 |
| K7 | False stops through timing-dependent coverage | medium / one stop | rulings 164 and 178, `cov` mode, SC-2 |
| K8 | A check passes blindly | low / a false "equal" | `BLIND` conditions, `good=35`, section 10's negative cases |
| K9 | The form is lost again by a later version | certain to be possible / unnoticed | the comment; 9.4 |
| K10 | Dagger wires a binding differently in the other form | very low / a worker with a wrong dependency | the wiring table, D13a |

### 9.2 Scope concerns for the orchestrator

**SC-1 to SC-5: ruling 179 accepts the recommendation of each.** SC-6 is new and open; the build does not wait for it.

| # | Concern | Options | Recommendation |
|---|---------|---------|----------------|
| SC-1 | AC-5 stops at any `mapping.txt` difference outside the allowed classes "by original names". R8 writes a running number into the internal names of lambdas; between I3 and I4 it shifted in four such classes with equal code | (a) the number is left out of the comparison and the classes are listed; (b) stop, and rule then | **(a),** built into the tool. The dex comparison covers the code of these classes |
| SC-2 | Ruling 178 names 188, 197 or 198 for `activity`. The ten lines can give other values in between (196 at U-071's I6) | (a) accept every value from 188 to 198 if only the ten named lines of `MainViewModel.kt` differ; (b) stop at another value | **(a)**, built into the tool by Amendment A1 |
| SC-3 | One allowed factory is a library's: `androidx.hilt.work.WorkerFactoryModule_ProvideFactoryFactory`, seen between I3 and I4 (only its supertype changed). For the app's factories the tool finds the generated source; for a library's it can go by the name only | (a) accept; (b) treat as "another library" and stop | **(a):** Dagger generates it, and AC-5 allows "a factory generated by Dagger or Hilt" |
| SC-4 | The story's note asks whether the six StrictMode notices are older than the toolchain change. Both APKs here are from after it | (a) count them per series, claim nothing; (b) build an old APK | **(a)** |
| SC-5 | How the process is ended if `am kill` does not end it (9a) | (a) `run-as … kill -9` for the whole measurement; (b) "not run" | **(a):** it ends the app's own process only, changes no setting and does not put the app into the stopped state |
| **SC-6** | Ruling 180's short way needs both Hilt tasks to have **run** in run 3. If the edit changes nothing, their arguments are equal and Gradle finds them up to date, so the likeliest refuted case is not covered | (a) run the gate then, as planned; (b) extend the ruling: both Hilt tasks up to date and the option missing at both counts as refuted too | **(b)**: "up to date" after the edit says by itself that nothing reached the tasks. Until ruled: (a), one gate and one reading more |

### 9.3 Not verified before the build

1. That the edit brings the form back: runs 4 and 5 are the first proof.
2. The init script on Gradle 9.9.2. The listener methods, the options read and `allCompilerArgs` exist there (read); the script ran with Gradle's own Groovy 4.0.33 against stand-in tasks only.
3. That all five tasks are up to date after a gate (2.4).
4. **Whether Hilt 2.60.1 writes the same form as 2.59.2 did,** so whether 18 and 722 return, and which classes R8's lists will name; and that `wire` knows every expression of the new text (else `BLIND`). The figures in 1.4 are between two Hilt versions.
5. The real output of the device log functions beyond one saved log of U-071 and a stand-in for `adb`.
6. The debug comparison on a real changed debug APK: tried on equal APKs, on APKs of two different trees, and on a pair with one added dex file.
7. Everything else of section 9a: from general knowledge and earlier device records; no device was touched.

### 9.4 Hand-overs

- **Story U-073 and every story that raises Hilt, Dagger or the Android plugin** (the orchestrator writes it into U-073's file at the close): "After the raise, count the lines with `SwitchingProvider` in `app/build/generated/hilt/component_sources/<variant>/com/zegoggles/smssync/DaggerApp_HiltComponents_SingletonC.java` for debug and release: 18 of 722 at U-087's end (put in the measured figures). 0 means the form is lost again. Nothing in the build notices it. With story U-087's tools: `c87 comp <debug file> <release file> after`. The published plugin 2.61 is said to add the option inside the task's own configuration (story U-087, Scope Concern 1): then the block no longer decides."
- **BUG-037:** closes with the story; its AC-5 by section 9a, or noted as open.
- **BUG-039:** no debt is changed. If `activity` or the credential gate flickers, one line with the values. U-072's `I0-javac.txt:26` shows a javac warning in the unit-test compile (Hilt's options "not recognized by any processor"); it is older than this story and allowed there, because test compiles have no `-Werror`.

## 9a. AC-9 — Start Times (orchestrator only, after the reviews)

**Conditions.** Only the virtual device `Pixel_9_Pro`; `Pixel_10_Pro` is never started or touched. Changed and put back: "3rd party integration" and "Auto backup" (ruling 178). No other setting, no system setting, no `force-stop`, `pm clear` or uninstall. Not while Gradle runs. One boot of the device for all four series. The figures are evidence, never a pass condition.

**Shell.** Every call opens with the block of U-083's plan, section 9a (it defines `T`, `TL76`, `SDK`, `ADB`, `PK`, `dt`, `mark`, `pids`, `log`, `db`, `ui`, `tap`), with `SER` and a **new, empty** folder `OW` outside the repository, and this:
```bash
pref() { MSYS_NO_PATHCONV=1 "$ADB" -s $SER shell run-as $PK cat shared_prefs/${PK}_preferences.xml | tr -d '\r' > "$OW/p.xml"; for k in third_party_integration enable_auto_sync; do echo "$k=$(grep -oE "name=\"$k\" value=\"(true|false)\"" "$OW/p.xml" | grep -oE 'true|false')"; done; rm -f "$OW/p.xml"; }   # prints two values only
wake() { "$ADB" -s $SER shell input keyevent KEYCODE_WAKEUP; "$ADB" -s $SER shell sleep 1; }    # a key press, no system setting
count() { python -I -X utf8 -c "
import re, sys
f, label, pids = sys.argv[1:4]
L = open(f, encoding='utf-8', errors='replace').read().splitlines(); w = [l.split(None, 6) for l in L]
own = set(pids.split()) | {m[1] for m in (re.search(r'Start proc (\d+):com\.zegoggles\.smssync/', l) for l in L) if m}
app = [l for l, x in zip(L, w) if len(x) > 5 and x[2] in own]; err = [l for l in app if not re.search(r' [VDIWEF] StrictMode *:', l)]
n = lambda p, x: sum(bool(re.search(p, l)) for l in x)
print(label, 'mark=%d' % n(r' U083 *: ' + re.escape(label) + r'\$', L), 'app-lines=%d' % len(app), 'crash=%d' % (n(r'E AndroidRuntime: Process: com\.zegoggles\.smssync', L) + n('FATAL EXCEPTION', app)),
      'hilt=%d' % n('Hilt|dagger', err), 'illegal=%d' % n('IllegalArgumentException|IllegalStateException', err), 'security=%d' % n('SecurityException', err), 'fgs=%d' % n('ForegroundServiceStartNotAllowedException', err), 'strictmode=%d' % n('StrictMode policy violation', app))
" "$1" "$2" "$3"; }
cap() { "$ADB" -s $SER logcat -d -v threadtime -T "$2" > "$OW/log-$1.txt"; count "$OW/log-$1.txt" "$1" "$(pids)" >> "$OW/counts.txt"; }    # <label> <since>: the log of this one step, and its counts
put() { local t=$(dt); mark "$2-install"; "$ADB" -s $SER install -r "$1" | tail -n 1; "$ADB" -s $SER shell sync; "$ADB" -s $SER shell sleep 15; cap "$2-install" "$t"; }    # always: flush and wait before anything else (Record 62)
end1() { "$ADB" -s $SER shell input keyevent KEYCODE_HOME; "$ADB" -s $SER shell sleep 4; for i in 1 2 3 4 5; do "$ADB" -s $SER shell am kill $PK; "$ADB" -s $SER shell sleep 2; [ -z "$(pids)" ] && return 0; done; echo "NOT-ENDED"; return 1; }
start1() { local o t=$(dt); mark "$1-$2"; o=$("$ADB" -s $SER shell am start -W -n $PK/.activity.MainActivity | tr -d '\r'); echo "$1 $2 $(echo "$o" | grep -oE '^Status: .*') $(echo "$o" | grep -oE 'LaunchState: .*') $(echo "$o" | grep -oE 'TotalTime: .*')"; "$ADB" -s $SER shell sleep 3; cap "$1-$2" "$t"; }
series() { local n; wake; end1 || return 1; start1 "$1" first; for n in 1 2 3 4 5 6 7 8 9 10; do end1 || return 1; start1 "$1" $n; done; }   # about four minutes
```
**How the process is ended.** `KEYCODE_HOME` sends the app to the background; `am kill` then ends its process, as the system does when it needs memory. Known from general use, not looked up: it acts only on background processes (hence HOME and the wait, and up to five tries), does not put the app into the "stopped" state, and so cancels no scheduled work. It does not guarantee an end while a job of the app runs; auto backup is off for that reason. `pids` must be empty before each start; the start itself must then say `LaunchState: COLD`. The task stays in the list of recent apps, so each start restores the screen from its saved state, in all series alike.
**If `NOT-ENDED` comes back twice** and SC-5 is accepted: `"$ADB" -s $SER shell run-as $PK kill -9 <pid>` in place of `am kill`, for **all** series from the beginning, never mixed.

1. **Files and device, read only.** `SER` as in U-083's section 9a; `[ -z "$(command ls -A "$OW")" ] && echo "OW empty"`. Copy `I0-debug.apk` as `before.apk` and `I2-debug.apk` as `after.apk` from the developer's work folder; `sha256sum` equals the `debug` lines of `I0-apk.txt` and `I2-apk.txt`. `getprop ro.build.version.sdk` → `36`; `pref`; `dumpsys package $PK | grep -E 'versionCode|lastUpdateTime|status='`. **Nothing further is sent until this is read.** Another device, another level, an unreadable file: not run, ask the owner.
2. **Switch off** (installed build, as in Record 56): `wake`; start the screen; `tap "Auto backup settings"; tap "3rd party integration"`; BACK; `tap "Auto backup"`; `pref`. In this order, because the settings page cannot be reached while auto backup is off. A value that was already `false` is left, and noted.
   → **the pre-check: both `false`.** `db off` → `regular-nonterminal=0 content-trigger-nonterminal=0 incoming-nonterminal=0`: no backup runs or is due (U-083's switch cancels what waits). Otherwise put back (step 6) and record "not run: <reason>".
3. **Trial, not counted:** `wake; end1; start1 trial 1; end1; start1 trial 2`; `cat "$OW/counts.txt"` → `Status: ok LaunchState: COLD` twice, with a `TotalTime`, and two lines with `mark=1`; then `rm -f "$OW/counts.txt"`. Otherwise the fall-back above, or "not run: no cold start".
4. **Four series on this boot:** one call each: `put "$OW/before.apk" before-1; series before-1` | `put "$OW/after.apk" after-1; series after-1` | `put "$OW/before.apk" before-2; series before-2` | `put "$OW/after.apk" after-2; series after-2`, each `>> "$OW/starts.txt"`. `put` prints `Success`; `INSTALL_FAILED…`: stop, never uninstall.
   Each series: `first` (made, not counted) and ten starts. A line without `LaunchState: COLD` is not counted; it is replaced by one more start at the end of that series (at most three per series, else the series is "not conclusive").
5. **Reading the log.** The device keeps too little log for four series, so `put` and `start1` each save the log of their own step at once and append one line of counts. The app's lines are found by the process id: the one noted after the step and every one the system names in `Start proc … com.zegoggles.smssync`. StrictMode's own lines are left out of the error words, because its stack traces can name Hilt's classes.
```bash
echo "captures=$(grep -c . "$OW/counts.txt") unmarked=$(grep -vc ' mark=1 ' "$OW/counts.txt") errors=$(grep -vcE ' crash=0 hilt=0 illegal=0 security=0 fgs=0 ' "$OW/counts.txt")"; for s in before-1 after-1 before-2 after-2; do echo "$s strictmode=$(grep -E "^$s-" "$OW/counts.txt" | grep -oE 'strictmode=[0-9]+' | awk -F= '{n += $2} END {print n + 0}')"; done
```
   → `captures=48` (44 starts and 4 installations; more by each replaced start), **`unmarked=0 errors=0`**. **A line counts only with `mark=1`:** without its mark the log does not reach back to the start of the step, and its zeros prove nothing; that step is then "not conclusive: the log is not complete". A line in `errors`: read `log-<label>.txt`, name the line, tell the owner; a crash or a Hilt error is what AC-9 looks for and is reported as found. `strictmode` is a number only (SC-4).
   **The figures:**
```bash
python -I -X utf8 -c "
import re, statistics as s, sys
r = {}
for l in open(sys.argv[1], encoding='utf-8'):
    m = re.match(r'((?:before|after)-\d) (\d+) Status: ok LaunchState: COLD TotalTime: (\d+)', l)
    if m: r.setdefault(m[1], []).append(int(m[3]))
for k, v in r.items(): print(k, 'n=%d' % len(v), 'median', s.median(v), 'low', min(v), 'high', max(v))
if len(r) == 4:
    m = {k: s.median(v) for k, v in r.items()}; noise = max(abs(m['before-1'] - m['before-2']), abs(m['after-1'] - m['after-2'])); d = (m['after-1'] + m['after-2'] - m['before-1'] - m['before-2']) / 2
    print('medians of the same build differ by up to', noise, '; after minus before', d, '; not distinguishable' if abs(d) <= noise else '; larger than two series of the same build differed here. With no effect at all this still happens in about 1 of 5 measurements: no proof of a difference')
" "$OW/starts.txt"
```
6. **Put back, on every route.** The build of `after-2` is installed. `wake`; start the screen; `D6=$(dt); mark U087-B; tap "Auto backup"`; `tap "Auto backup settings"; tap "3rd party integration"`, each only if it was on before; BACK; `pref` → **the values of step 1.** If that cannot be reached, tell the owner.
   Switching auto backup on registers the regular backup, which starts within seconds (Record 67). Wait 60 s; `log on "$D6" U087-B`; count `BackupWorker\.doWork: starting backup` and `WM-WorkerWrapper: Worker result SUCCESS`. **One of each shows that WorkManager created a worker of the changed build through Hilt** (IC-2 at run time); 0 is recorded and fails nothing.
7. `"$ADB" -s $SER shell sync; "$ADB" -s $SER shell sleep 10`, and only then, if the device was started for this: `emu kill`.

**Record:** `$E/AC9-starts.txt` through `sanitize.py`: UTC time, device, level, both SHA-256 with the blob beside each, the way the process was ended, the settings found and put back, every line of `starts.txt`, the summary, `counts.txt` and its summary line, and the sentence "Debug builds on a virtual device; this says little about the release build (R27)." `$E/AC9-log.txt`: only lines matching `ActivityTaskManager: Displayed com\.zegoggles\.smssync/|SMSBackup\+: BackupWorker\.doWork: starting backup|WM-WorkerWrapper: Worker result`. No other line of the app: an exception's text can hold a server name, an account or a phone number. Read the extract before it is copied. Raw files stay in `OW`.

**"Not run: <reason>"** applies if step 1 or 2 does not pass, no cold start can be made, an installation fails, or fewer than ten cold starts were counted in one of the four series. BUG-037's AC-5 is then noted as open. A slower "after" is reported and fails nothing.

## 10. Self-Test of the Plan's Commands

Run in planning in a scratch folder outside the repository, without Gradle. A clone of `c0c27c61` got a stand-in for `gradlew` that puts saved build outputs in place and prints recorded logs of U-072's real runs. "Before" is U-071's saved I4 (component, mapping, seeds, usage, release dex), "after" its I3; the debug APK, tests, coverage and manifests are those of the checkout's build folder.

| # | Tried | Result |
|---|-------|--------|
| T1 | `edit87`; a second time; `rs`; `edit87` again; `state87` | the two blobs of 3.1, numstat `7 1`; the second call refuses; back at the start blob, tree clean; changed again |
| T2 | The init script with Gradle's own Groovy 4.0.33 against stand-in tasks; `args`, `argdiff` | complete readings. Stops: option missing after, control missing, a line lost, a task that was executed, `-Werror` gone, no addition at the Hilt tasks |
| T3 | `comp`, `i3form` on U-071's files | I3: 722, 18, 8; I4: 614, 0, 8; eight scoped bindings equal; `i3form exit=0`. I4 judged as "after" stops |
| T4 | `r8`, `dex` (release) on I4 and I3 | 39 of about 3,500 classes differ, all allowed; the first version stopped on R8's lambda number, on the two `LazyMapKey` texts and on the order of the seeds, which is how 1.4 was found |
| T5 | `dex`, `apk` on APKs of two different trees (U-071's I14 and the present build); on the same APK twice | stops with the changed app classes, the manifest and `resources.arsc` by name; the same APK: `BLIND`, no class differs |
| T6 | `form` | nested classes 0 in I4's mapping, 6 in I3's; the worker names once each in both; the wrong expectation stops |
| T7 | `cov` on altered reports | the ruled lines pass in both directions (471 of 574, 197 of 1008, three holders); one further uncovered line in `ContactAccessor.java` stops |
| T8 | Warnings: a new Kotlin warning and a new javac note put into a recorded log | `NEW-WARNING`, `NEW-NOTE`; the tools themselves exit 0 on them, so `cmp87` counts these lines |
| T9 | I0 to I3 in order: `gate`, `ev87`, `read87` (three times), `cmp87`, `inject87` | `bad=1 good=33`; the one is `vcs`, because the stand-in's release APK holds another commit id than the clone. With a real gate it is `exit=0` (as in U-072), hence 34 (35 since Amendment A1). `inject87` on U-072's recorded failing compile: `unchecked=1 werror=1 task-failed=1`, copy removed, fingerprint equal |
| T10 | Every shell block of section 4, taken from this file by script and run in order; the hygiene scan of all evidence made | the three blobs, `syntax-exit=0`; the outputs named in the steps (but for `vcs`, T9); no hit; 77 evidence files |
| T11 | The summary script of 9a on made-up lines; `bash -n` on its functions | medians; a warm start is not counted; both sentences |

**Amendment A1** (the changed parts again, the same stand-ins; T1 to T11 are iteration 1's, and T9 and T10 were run again with the new files):

| # | Tried | Result |
|---|-------|--------|
| T12 | F-1: all five have the option as expected, one task is not up to date | `answer=expected`, `args-exit=1`: D4, not D7. Option missing: `answer=contrary`, `args-exit=3`. A lost line and a missing option: `answer=none`, exit 1. The same for `comp`: form missing 3, debug unlike release 1 |
| T13 | Ruling 180: right after the edit both Hilt tasks ran, the option missing; only one of them ran | exit 3; `answer=none`, exit 1 |
| T14 | `wire`, I4 as before and I3 as after; I3 also as the reference | `17 -> 13`, `8 -> 8`, exit 0; reference: no binding differs. Stops: one worker mapped to another worker's factory (`comp` passes it), a dependency on the unscoped source of a shared one, two dependencies exchanged, another object injected into `App`, an unknown expression (`BLIND`) |
| T15 | F-2: 196 of 1008 with two of the ten lines uncovered; 197 with another line of the same file | exit 0; `NOT RULED`, exit 1 |
| T16 | F-7: `read87`, `gate87`, `inject87` with their log there; a refused run | each stops before Gradle, or before judging |
| T17 | F-3: `count` on the saved log of U-071's launch check with a mark added; with another label; with a made-up crash; `put` and `series` four times with a stand-in for `adb` | `strictmode=6`, as U-071 counted, all error words 0; `mark=0`; `crash=2 hilt=1 illegal=1`; `captures=48 unmarked=0 errors=0`, 44 starts |
| T18 | S-1: the summary script on made-up lines; I0 to I4 in order once more, with and without `I3REF` | both sentences; `bad=1 good=34`, the one again being `vcs` (T9), so 35 with a real gate; 78 evidence files; `not available` without the file, no differing line with it |

**Not replayed:** Gradle, R8, KSP, Robolectric, `jps` with a running build, the device commands.

## 11. Contracts and Quality Attributes

**Contracts.** The story crosses no component boundary; `integration_contracts: []` is right. The constraint IC-2 checks, that WorkManager stores the workers' class names, stands in the source (`app/src/main/java/com/zegoggles/smssync/worker/BackupTriggerWorker.kt:48-49`) and in DES-MODERNIZATION-008 (`:114`); CNTR-MODERNIZATION-004 (`approved`) names the worker of each unique name, not the storage. No change record is needed at the close (contract verification, section 6). **Integration point:** `app/build.gradle`, the block on `tasks` → the tasks Hilt's plugin registers → the component `Hilt_App` uses. The one edit owns it end to end. No approved requirement, design or contract names the fast-init form. **The block is named:** DES-MODERNIZATION-014, D3 (`:768-774`), cites its line and gives the rule AC-4 tests: "`:app` compiles Java with `-Werror -Xlint:unchecked`", never remove `-Werror`, never add an `-Xlint:-…` suppression; the edit keeps both. REQ-MODERNIZATION-015 AC-13 (0 failures, at most 2 skipped) and AC-14 (floors) are kept. No requirement or design of type `standard` exists.

| Characteristic (ISO/IEC 25010) | Finding |
|--------------------------------|---------|
| Functional suitability | Same bindings, scopes and dependencies: read from the wiring table; that nothing outside the component moved is shown by the dex comparison, that the app still starts and works by the 1017 tests, which do not create the workers through Hilt |
| Performance efficiency | One switching provider class replaces the separate factory classes, so fewer classes are loaded at the start; the providers themselves are still created there. The gain is measured in 9a and not promised |
| Compatibility | Worker names, manifests and stored data unchanged; installs over the present build |
| Usability | Not affected; no resource changes |
| Reliability | Objects are created at first use in both forms; only the way the providers are made differs. |
| Security | No dependency, permission, component or verification entry changes; an argument listing can hold local paths, so it is sanitised |
| Maintainability | The comment gives the reason and the check; no guard in the build (ruling 178) |
| Portability | `configureEach` is Gradle's documented form since 4.9; nothing platform-dependent |

## 12. Criterion-to-Step Map

| Criterion | Where |
|-----------|-------|
| SC-1 to SC-4 / SC-5, SC-6 | I0 step 3 / rulings 178; 9a |
| AC-1 | I0 steps 4 and 5; I1 |
| AC-2 | I2 |
| AC-3 | I2 step 3 (`comp`), I3 step 1 (`wire`) and step 2 |
| AC-4 (a), (c) / (b) | I3 step 1 / step 3 |
| AC-5, AC-6, AC-7, IC-1, IC-2 | I3 step 1 |
| AC-8, IC-3 | I2 step 1, I4 step 1; section 8 |
| AC-9 | 9a |

## 13. Artifacts Consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| Story U-087 | `sdlc/artifacts/build/sprints/sprint-025/U-087-hilt-component-back-in-its-fast-init-form.md` | in full |
| BUG-037, BUG-039 | `sdlc/artifacts/stories/` | 037 to its criteria; 039 items 3 to 8 |
| Plan and evidence of U-071 | `sdlc/artifacts/build/sprints/sprint-025/U-071/` | sections 2.7, 10.1, H-17, R27; `I14-fix-extracts.txt`, `I4-compare.txt`, `IC4-launch.txt`; the log by search |
| Plan of U-072, its tools and `I0-javac.txt` | `sdlc/artifacts/build/sprints/sprint-025/U-072/` | in full; functions, tools, copy method |
| Plan of U-084 | `sdlc/artifacts/build/sprints/sprint-025/U-084/plan.md` | sections 4, 7, 11, 11a, 13: form and present rules |
| Plan and device record of U-083 | `sdlc/artifacts/build/sprints/sprint-025/U-083/` | section 9a; `AC17-emulator.txt` in part |
| Shared tools | `sdlc/artifacts/build/sprints/sprint-020/U-063/evidence/tools/`, `…/sprint-024/U-068/evidence/tools/`, `…/U-071/evidence/tools/`, `…/U-072/evidence/tools/` | every tool named in 3.2 was read |
| Decision appendix | `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md` | Records 62 to 74 in full |
| REQ-MODERNIZATION-015; all requirements, designs, contracts | `sdlc/artifacts/requirements/modernization/`, `sdlc/artifacts/design/` | 015: AC-13, AC-14; the others searched for the form, the block, `-Werror` and `type: standard`, not read in full |
| CNTR-MODERNIZATION-004 | `sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md` | status; its content through the contract gate's report |
| DES-MODERNIZATION-014 D3; DES-MODERNIZATION-008 | `sdlc/artifacts/design/modernization/` | `:764-776`; `:112-115` |
| The three gate reports | `sdlc/artifacts/build/sprints/sprint-025/U-087/plan-review.md`, `contract-verification.md` (as corrected), `expert-depth-check.md` | in full, for Amendment A1 |
| Build files | `build.gradle`, `app/build.gradle`, `k9mail-vendored/build.gradle`, `metadata/build.gradle`, `settings.gradle`, `gradle.properties`, `gradle/gradle-daemon-jvm.properties` | in full |
| Plugins and Gradle, read only from the cache | Hilt plugin 2.60.1 (sources, classes), Hilt compiler 2.60.1 (classes), Android plugin 9.5.1, 9.5.2, 9.5.3 (sources of the first and last, classes), Gradle 9.9.2 (classes) | 1.3, 2 |

## Verdict

**PASS.** The change is one line whose effect is derived link by link from the plugins and Gradle themselves; the first missing link, that the option exists in the variant today, is observed in recorded output. The reading adds no action and touches no task container, and Gradle's own up-to-date check shows that it describes the undisturbed gate. Every comparison was tried on real builds with and without the form and was seen to stop on a wrong input. Open until the build: section 9.3. SC-1 to SC-5 are ruled (179); SC-6 is open and only decides whether one gate can be saved if the cause is refuted. Amendment A1 takes every finding of the three gates; the edit is unchanged.

## Phase Completion Report
---
story_id: "U-087"
phase: "planning"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-087/plan.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "Iteration 1 with Amendment A1 after the plan gates (rulings 179, 180); every finding taken; two tools and the init script have new blobs, the edit has not. One edit (app/build.gradle, 7 1, end blob 82cc027e). Reading by a task-graph listener in an init script outside the repository; shown undisturbed by Gradle's up-to-date check. Six Gradle runs, one session. Two new tools and the init script, tried on saved builds with and without the form. Nothing was run with Gradle or on a device."
---
