---
artifact_type: implementation-log
story_id: "U-087"
verdict: "PASS"
agent: "Developer"
timestamp: "2026-12-24T06:07:46Z"
files_changed: 1
files_created: 79
tests_added: 0
tests_passing: 1015
---

# Implementation Log: U-087

- START=7ffe5ffd0f01ae3d1522a99060c6feeaa616048e

## Hand-over

- Plan blob: `f6b671be3bad1933bfc8884e7f7629daccd7a25b`
- Last finished step: I4 (the build part is complete). Next: the reviews, then QA; AC-9 is the orchestrator's.
- `state87` at the end (`evidence/I4-final.txt`): `build.gradle=changed`, numstat `7 1` for `app/build.gradle` alone, nothing before `commits-end` and `copies-end`, `tools=ok`, the three blobs; the last run `net=ok exit=1` is run 6, which has to fail.
- Gradle runs: 6, no repeat (section "Gradle runs"). Rows of section 7 that fired: none.
- Nothing is committed or staged.

## Summary

The Hilt component is back in its fast-init form. One line of `app/build.gradle` (`tasks.withType(JavaCompile) {` to `tasks.withType(JavaCompile).configureEach {`) and six comment lines above it did it. Before the edit neither Hilt compile task received `-Adagger.fastInit=enabled`; after it both do. The component went from 614 lines without `SwitchingProvider` to 722 lines with 18, the figures of U-071's increment I3. All 35 comparison checks passed; none failed.

## Files Modified

| File | Why | Blob |
|------|-----|------|
| `app/build.gradle` | the plan's one edit (3.1), made by `edit87` | `c017a4d9b47745f1377db91ea7f61d831743c639` to `82cc027eb313c39f774b33c440972c0ef26ecd74` |

## Files Created

This log, and 78 files under `sdlc/artifacts/build/sprints/sprint-025/U-087/evidence/`: 3 tools, 34 of I0, 39 of I2, `I3-inject.txt`, `I4-final.txt`. Raw logs, APKs, mappings and the saved components are in the work folder.

## Start Conditions

| # | Result (`evidence/I0-start.txt`) |
|---|--------|
| SC-1 | U-071, U-072 and U-084 `done` in the commit |
| SC-2 | Hilt 2.60.1 at the five places; the block eager, once, at `:190`; `fastInit` found nowhere outside `sdlc`; not set in the project's or the user-global properties, nor in the environment; no init script |
| SC-3 | `START` above; 1017 tests by the count command |
| SC-4 | nothing changed on the build paths; no commit on them since `START` |
| SC-5 | ruling 178: the developer commits nothing |
| SC-6 | the orchestrator's |

## Diagnosis (before the edit)

Written 2026-12-24T05:58:03Z, with `app/build.gradle` at its start blob `c017a4d9b47745f1377db91ea7f61d831743c639`.

- Reading 1, the arguments (`read87 I0 before`; `evidence/I0-args.txt`, `evidence/I0-args-check.txt`): `answer=expected`, `args-exit=0`. Both Hilt tasks receive six arguments, exactly those the plan predicted in 1.3, without `-Adagger.fastInit=enabled` and without any argument provider. The three other tasks have the option, from `HiltCommandLineArgumentProvider` (4 arguments each). The control shows: `-Werror` and `-Xlint:unchecked` stand as arguments 0 and 1 of `compileDebugJavaWithJavac` and of `compileReleaseJavaWithJavac` (four lines). All five tasks `UP-TO-DATE`; both component hashes unchanged by the reading.
- Reading 2, the component (`evidence/I0-component.txt`): `answer=expected`, `comp-exit=0`. Debug and release: 614 lines, 0 with `SwitchingProvider`, 8 with `DoubleCheck.provider`, hash `b3a885bdd5afbf24f56119df82608735eec08fd04c45da3748086daec97ede5d`.
- Judgement: the option exists in the variant and misses only Hilt's own two tasks; the form is missing in both variants. **The described cause fits; the edit may be made.**

## The Change

`edit87` at I2 step 1: `edit87=ok`, `blob=after`, numstat `7 1`, no other path changed. The body of the block, its condition on the task name and its comments are as they were.

**AC-2: met. The cause is established: this edit, and nothing else, brings the option and the form back.** By reading (plan 1.3), because the eager block configures Hilt's task before Hilt's plugin has added its argument provider. The two pairs of readings:

```text
before, arguments:
:app:hiltJavaCompileDebug UP-TO-DATE args=6 fast-init=0
:app:hiltJavaCompileRelease UP-TO-DATE args=6 fast-init=0
before, component:
debug lines=614 SwitchingProvider=0 DoubleCheck.provider=8 sha256=b3a885bdd5afbf24f56119df82608735eec08fd04c45da3748086daec97ede5d
release lines=614 SwitchingProvider=0 DoubleCheck.provider=8 sha256=b3a885bdd5afbf24f56119df82608735eec08fd04c45da3748086daec97ede5d
right after the edit, without clean:
:app:hiltJavaCompileDebug EXECUTED args=10 fast-init=1
:app:hiltJavaCompileRelease EXECUTED args=10 fast-init=1
after, following a gate from clean, arguments:
:app:hiltJavaCompileDebug UP-TO-DATE args=10 fast-init=1
:app:hiltJavaCompileRelease UP-TO-DATE args=10 fast-init=1
after, component:
debug lines=722 SwitchingProvider=18 DoubleCheck.provider=8 sha256=cca4700d753fd2a52385d6876be567ea2cfac8b090a94315209b01c875ab9faa
release lines=722 SwitchingProvider=18 DoubleCheck.provider=8 sha256=cca4700d753fd2a52385d6876be567ea2cfac8b090a94315209b01c875ab9faa
```

The short way of rulings 180 and 181 was not needed: the first reading after the edit already showed the option at both Hilt tasks.

## Acceptance Criteria

**AC-1 (baseline and diagnosis): met.** `gate87 I0 before`, `read87 I0 before`. See "Diagnosis (before the edit)". The "before" records are the `I0-` files.

**AC-2: met.** See "The Change". `I2-args-check.txt` ends `args-exit=0`, `I2-component.txt` ends `comp-exit=0`.

**AC-3 (the earlier form): met.** `ev87`, `cmp87`, `i3form`; `I2-component.txt`, `I2-wiring.txt`, `I2-i3form.txt`.
- Debug and release are identical (hash `cca4700d753fd2a52385d6876be567ea2cfac8b090a94315209b01c875ab9faa`). 8 `DoubleCheck.provider` lines and the same eight scoped bindings as at the baseline.
- 722 and 18 returned exactly. The eleven lines recorded of I3 are equal, line numbers included.
- The saved full I3 component (hash `2d437f00e929e3dc04998a7ec20f7ae379026321fe13c83aa96992132593ff47`) was given. Four lines differ from it (596, 604, 606, 610), all by two method names: `mapOf…WorkerAssistedFactoryOfBuilder` is now `…OfListenableWorkerBuilder`, and `mapOf…WorkerAssistedFactoryOf` is now `…OfListenableWorker`. Cause: Hilt 2.60.1 writes these names differently from 2.59.2. The baseline has the longer names on 4 lines too, so they are not an effect of this change.

**AC-4 (the Java rules still apply): met.**
- (a) `argdiff` in `cmp87`: the three tasks that are not Hilt's are equal as lists; both Hilt lists keep their six arguments in order and gain the four of the provider, two of which then stand twice with equal values. `hiltJavaCompileDebugUnitTest` has no source (`NO-SOURCE`) in both gates and is not read.

```text
:app:hiltJavaCompileDebug 6 -> 10, added: -Adagger.fastInit=enabled -Adagger.hilt.android.internal.disableAndroidSuperclassValidation=true -Adagger.hilt.android.internal.projectType=APP -Adagger.hilt.internal.useAggregatingRootProcessor=false
:app:hiltJavaCompileRelease 6 -> 10, added: -Adagger.fastInit=enabled -Adagger.hilt.android.internal.disableAndroidSuperclassValidation=true -Adagger.hilt.android.internal.projectType=APP -Adagger.hilt.internal.useAggregatingRootProcessor=false
:app:compileDebugJavaWithJavac EQUAL 9 9
:app:compileReleaseJavaWithJavac EQUAL 9 9
:app:compileDebugUnitTestJavaWithJavac EQUAL 7 7
arguments exit=0
```

- (b) `inject87`, `I3-inject.txt`: one unchecked call in a scratch copy of the changed tree fails the build with both messages. The copy was removed (`rmcopy=ok inject`); the fingerprint of the checkout (HEAD, refs, index, files, ignored folders, build outputs) is equal before and after. DES-MODERNIZATION-014, D3: "`:app` compiles Java with `-Werror -Xlint:unchecked`"; never remove `-Werror`, never add a suppression. The edit keeps both.

```text
unchecked=1 werror=1 task-failed=1
> Task :app:compileDebugJavaWithJavac
app\src\main\java\com\zegoggles\smssync\U087Inject.java:3: warning: [unchecked] unchecked call to add(E) as a member of the raw type List
error: warnings found and -Werror specified
> Task :app:compileDebugJavaWithJavac FAILED
BUILD FAILED in 46s
exit=1
ts-b vs ts-a exit=0
```

- (c) No new Kotlin or javac warning or note, and none gone. The logs are not blind: 33 Kotlin warnings, and javac's lines on the vendored module, in both gates.

```text
I0 kotlin-warnings exit=0
I2 kotlin-warnings exit=0
I0 javac exit=0
I2 javac exit=0
new-warnings exit=0
```

**AC-5 (R8): met.** Kept names (both lists), seeds, rule sections (`ALL EQUAL`), contract-bearing rules and manifest closure are equal. `mapping.txt`: 34 classes differ; usage: 27; all of an allowed kind. The usage core list moved by the counts of I4 in the other direction, as predicted (45 lines added, 12 removed; I4 had added 12 and removed 45; only the counts were compared). Classes and causes: next section.

**AC-6 (the APKs): met.** Packaged and merged manifests, backup descriptor and KSP file list are equal; no `.so` file. Entry lists are equal (debug 537; release 517 after translation of the two service names: `wh` to `rh`, `y20` to `q20`). Contents that differ: debug `classes18.dex`; release `classes.dex`, `assets/dexopt/baseline.prof`, `assets/dexopt/baseline.profm`. The version entry holds the same commit in both. Dex: 9 classes differ in debug, 38 in release, the component among them.

```text
pairs-I2 vs pairs-I0 exit=0
CONTENT classes18.dex (98252, 2257308144) -> (102712, 4191349293)
entries 537 -> 537, so=0
apk-debug exit=0
CONTENT assets/dexopt/baseline.prof (1406, 841291051) -> (1395, 4157791677)
CONTENT assets/dexopt/baseline.profm (207, 669310393) -> (202, 195820208)
CONTENT classes.dex (2441884, 3866789320) -> (2437736, 378918967)
entries 517 -> 517, so=0
apk-release exit=0
META-INF/version-control-info.textproto: 7ffe5ffd -> 7ffe5ffd
vcs exit=0
classes read 9942 -> 9948, members 106810 -> 106843, instructions and facts 1150326 -> 1150653
dex-debug exit=0
classes read 3525 -> 3514, members 31851 -> 31743, instructions and facts 332480 -> 332085
dex-release exit=0
```

**AC-7 (tests, coverage, classes): met.** 1017 tests, 0 failures, 0 errors, 2 skipped in both gates; the same cases by name and result; no test added or removed. All floors kept (`cov-floors-exit=0`), none changed. 472 classes in both inventories. Only the three predicted `$InstanceHolder` lines fell. Neither known flicker occurred.

```text
classes I0 472 I2 472
form FELL com/zegoggles/smssync/contacts/ContactAccessor_Factory$InstanceHolder 1/1 -> 0/1
form FELL com/zegoggles/smssync/di/CheckpointModule_Companion_ProvideRestoreInsertInterceptorFactory$InstanceHolder 1/1 -> 0/1
form FELL com/zegoggles/smssync/service/state/FlowSyncStateRepository_Factory$InstanceHolder 1/1 -> 0/1
form LINE-LOST com/zegoggles/smssync/contacts/ContactAccessor_Factory.java:40
form LINE-LOST com/zegoggles/smssync/di/CheckpointModule_Companion_ProvideRestoreInsertInterceptorFactory.java:42
form LINE-LOST com/zegoggles/smssync/service/state/FlowSyncStateRepository_Factory.java:40
activity 198/1008 -> 198/1008
preferences 476/574 -> 476/574
contacts 43/53 -> 42/53
di 3/29 -> 2/29
service.state 116/122 -> 115/122
differences [form]=6
coverage-ruled exit=0
```

**AC-8 (nothing else changes): met on the working tree** (`I4-final.txt`; the orchestrator repeats it on the commit). Numstat `7 1` for `app/build.gradle` and nothing else (ruling 178 on Scope Concern 6: the changed line and its comment); `gradle/verification-metadata.xml` unchanged; no run asked for an entry.

**AC-9: the orchestrator's.** The two APKs are below.

**IC-1: met.** Six nested `SwitchingProvider` classes in the debug dex files and six in the release mapping; none before (`I0-form.txt`, `I2-form.txt`).

**IC-2: met, read from the generated text and the dex.** The worker map names the three workers with the same factories. Each name is in the release dex as often as before (dotted 1, slashed 1), and the three keep their names in `mapping.txt`.

**IC-3: met.** No file under `app/src`, `k9mail-vendored` or `gradle` differs; all sources compile (run 4).

## The Classes That Differ

Listed by class, not line by line (`I2-compare.txt` has the member counts). `c.z.s.` stands for `com.zegoggles.smssync.`. No class `App_HiltComponents…` differs in any of the comparisons.

### Component

Cause: Hilt generates it in the other form. A nested `SwitchingProvider` for each of the three component parts replaces the factory fields; its cases create the objects.

- Debug dex:
  - `c.z.s.DaggerApp_HiltComponents_SingletonC$ActivityRetainedCImpl` (members changed=1 gone=0 new=0)
  - `c.z.s.DaggerApp_HiltComponents_SingletonC$ActivityRetainedCImpl$SwitchingProvider` (only now)
  - `c.z.s.DaggerApp_HiltComponents_SingletonC$SingletonCImpl` (members changed=2 gone=5 new=4)
  - `c.z.s.DaggerApp_HiltComponents_SingletonC$SingletonCImpl$SwitchingProvider` (only now)
  - `c.z.s.DaggerApp_HiltComponents_SingletonC$SingletonCImpl$SwitchingProvider$1` (only now)
  - `c.z.s.DaggerApp_HiltComponents_SingletonC$SingletonCImpl$SwitchingProvider$2` (only now)
  - `c.z.s.DaggerApp_HiltComponents_SingletonC$SingletonCImpl$SwitchingProvider$3` (only now)
  - `c.z.s.DaggerApp_HiltComponents_SingletonC$ViewModelCImpl` (members changed=1 gone=0 new=0)
  - `c.z.s.DaggerApp_HiltComponents_SingletonC$ViewModelCImpl$SwitchingProvider` (only now)
- Release dex: the same nine.
- `mapping.txt`:
  - `c.z.s.DaggerApp_HiltComponents_SingletonC$ActivityRetainedCImpl$SwitchingProvider` (only now)
  - `c.z.s.DaggerApp_HiltComponents_SingletonC$SingletonCImpl` (-5 +4)
  - `c.z.s.DaggerApp_HiltComponents_SingletonC$SingletonCImpl$SwitchingProvider` (only now)
  - `c.z.s.DaggerApp_HiltComponents_SingletonC$SingletonCImpl$SwitchingProvider$1` (only now)
  - `c.z.s.DaggerApp_HiltComponents_SingletonC$SingletonCImpl$SwitchingProvider$2` (only now)
  - `c.z.s.DaggerApp_HiltComponents_SingletonC$SingletonCImpl$SwitchingProvider$3` (only now)
  - `c.z.s.DaggerApp_HiltComponents_SingletonC$ViewModelCImpl$SwitchingProvider` (only now)
- Usage: none.

### Factories generated by Dagger or Hilt

Cause: the component no longer calls their `create`, constructor and `get`; it calls the constructors and the modules' static `provide…` methods itself. R8 therefore removes most of these classes whole, and of the others keeps the static method.

- `mapping.txt`:
  - `c.z.s.activity.MainViewModel_Factory` (only before)
  - `c.z.s.contacts.ContactAccessor_Factory` (only before)
  - `c.z.s.contacts.ContactAccessor_Factory$InstanceHolder` (only before)
  - `c.z.s.di.CheckpointModule_Companion_ProvideRestoreInsertInterceptorFactory` (-4 +0)
  - `c.z.s.di.CheckpointModule_Companion_ProvideRestoreInsertInterceptorFactory$InstanceHolder` (only before)
  - `c.z.s.di.MailModule_ProvideMailTransportFactoryFactory` (-6 +0)
  - `c.z.s.di.PreferencesModule_ProvideAuthPreferencesFactory` (-5 +0)
  - `c.z.s.di.PreferencesModule_ProvidePreferencesFactory` (-5 +0)
  - `c.z.s.di.SecretModule_ProvideSecretStoreFactory` (-5 +0)
  - `c.z.s.scheduler.WorkManagerScheduler_Factory` (only before)
  - `c.z.s.service.BackupWorker_AssistedFactory_Impl` (only before)
  - `c.z.s.service.BackupWorker_Factory` (only before)
  - `c.z.s.service.RestoreWorker_AssistedFactory_Impl` (only before)
  - `c.z.s.service.RestoreWorker_Factory` (only before)
  - `c.z.s.service.SharedPreferencesCheckpointStore_Factory` (only before)
  - `c.z.s.service.WorkerEngineFactory_Factory` (only before)
  - `c.z.s.service.state.FlowSyncStateRepository_Factory` (only before)
  - `c.z.s.service.state.FlowSyncStateRepository_Factory$InstanceHolder` (only before)
  - `c.z.s.worker.BackupTriggerWorker_AssistedFactory_Impl` (only before)
  - `c.z.s.worker.BackupTriggerWorker_Factory` (only before)
- Usage ("only now": R8 now removes the class or members of it; "-2 +1": formerly listed with a member, now listed as a whole class):
  - `c.z.s.activity.MainViewModel_Factory` (only now)
  - `c.z.s.contacts.ContactAccessor_Factory` (only now)
  - `c.z.s.contacts.ContactAccessor_Factory$InstanceHolder` (-2 +1)
  - `c.z.s.di.CheckpointModule_Companion_ProvideRestoreInsertInterceptorFactory` (only now)
  - `c.z.s.di.CheckpointModule_Companion_ProvideRestoreInsertInterceptorFactory$InstanceHolder` (-2 +1)
  - `c.z.s.di.MailModule_ProvideMailTransportFactoryFactory` (only now)
  - `c.z.s.di.PreferencesModule_ProvideAuthPreferencesFactory` (only now)
  - `c.z.s.di.PreferencesModule_ProvidePreferencesFactory` (only now)
  - `c.z.s.di.SecretModule_ProvideSecretStoreFactory` (only now)
  - `c.z.s.scheduler.WorkManagerScheduler_Factory` (only now)
  - `c.z.s.service.BackupWorker_AssistedFactory_Impl` (-2 +1)
  - `c.z.s.service.BackupWorker_Factory` (only now)
  - `c.z.s.service.RestoreWorker_AssistedFactory_Impl` (-2 +1)
  - `c.z.s.service.RestoreWorker_Factory` (only now)
  - `c.z.s.service.SharedPreferencesCheckpointStore_Factory` (only now)
  - `c.z.s.service.WorkerEngineFactory_Factory` (only now)
  - `c.z.s.service.state.FlowSyncStateRepository_Factory` (only now)
  - `c.z.s.service.state.FlowSyncStateRepository_Factory$InstanceHolder` (-2 +1)
  - `c.z.s.worker.BackupTriggerWorker_AssistedFactory_Impl` (-2 +1)
  - `c.z.s.worker.BackupTriggerWorker_Factory` (only now)
- Release dex:
  - `androidx.hilt.work.WorkerFactoryModule_ProvideFactoryFactory` (members changed=1 gone=0 new=0)
  - `c.z.s.activity.MainViewModel_Factory` (only before)
  - `c.z.s.contacts.ContactAccessor_Factory` (only before)
  - `c.z.s.contacts.ContactAccessor_Factory$InstanceHolder` (only before)
  - `c.z.s.di.CheckpointModule_Companion_ProvideRestoreInsertInterceptorFactory` (members changed=1 gone=4 new=0)
  - `c.z.s.di.CheckpointModule_Companion_ProvideRestoreInsertInterceptorFactory$InstanceHolder` (only before)
  - `c.z.s.di.MailModule_ProvideMailTransportFactoryFactory` (members changed=1 gone=6 new=0)
  - `c.z.s.di.PreferencesModule_ProvideAuthPreferencesFactory` (members changed=1 gone=5 new=0)
  - `c.z.s.di.PreferencesModule_ProvidePreferencesFactory` (members changed=1 gone=5 new=0)
  - `c.z.s.di.SecretModule_ProvideSecretStoreFactory` (members changed=1 gone=5 new=0)
  - `c.z.s.scheduler.WorkManagerScheduler_Factory` (only before)
  - `c.z.s.service.BackupWorker_AssistedFactory_Impl` (only before)
  - `c.z.s.service.BackupWorker_Factory` (only before)
  - `c.z.s.service.RestoreWorker_AssistedFactory_Impl` (only before)
  - `c.z.s.service.RestoreWorker_Factory` (only before)
  - `c.z.s.service.SharedPreferencesCheckpointStore_Factory` (only before)
  - `c.z.s.service.WorkerEngineFactory_Factory` (only before)
  - `c.z.s.service.state.FlowSyncStateRepository_Factory` (only before)
  - `c.z.s.service.state.FlowSyncStateRepository_Factory$InstanceHolder` (only before)
  - `c.z.s.worker.BackupTriggerWorker_AssistedFactory_Impl` (only before)
  - `c.z.s.worker.BackupTriggerWorker_Factory` (only before)
- Debug dex: none. Without R8 the factories stay in the APK.
- `androidx.hilt.work.WorkerFactoryModule_ProvideFactoryFactory`, a library's (ruling 179, SC-3): only its interface changed. It named `dagger.internal.Factory` before and names `dagger.internal.Provider`, the parent of that interface, now (read in the dex dumps), because R8 no longer keeps `Factory`.

### `dagger.*`

Cause: these helpers come or go with their only callers. `SingleCheck` is new because the assisted factories are now held through it; `Factory`, `InstanceFactory` and one `Preconditions.checkNotNull` lost their callers. `DefaultViewModelFactories_InternalFactoryFactory_Factory` changed its interface from `Factory` to `Provider`, as above.

- `mapping.txt`:
  - `dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory` (-4 +0)
  - `dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory$InstanceHolder` (only before)
  - `dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory` (-5 +0)
  - `dagger.internal.Factory` (only before)
  - `dagger.internal.InstanceFactory` (only before)
  - `dagger.internal.Preconditions` (-1 +0)
  - `dagger.internal.SingleCheck` (only now)
- Usage:
  - `dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory` (only now)
  - `dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory$InstanceHolder` (-2 +1)
  - `dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory` (only now)
  - `dagger.internal.Factory` (only now)
  - `dagger.internal.InstanceFactory` (-3 +1)
  - `dagger.internal.Preconditions` (-0 +1)
  - `dagger.internal.SingleCheck` (-1 +3)
- Release dex:
  - `dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory` (members changed=1 gone=0 new=0)
  - `dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory` (members changed=1 gone=4 new=0)
  - `dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory$InstanceHolder` (only before)
  - `dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory` (members changed=1 gone=5 new=0)
  - `dagger.internal.Factory` (only before)
  - `dagger.internal.InstanceFactory` (only before)
  - `dagger.internal.Preconditions` (members changed=0 gone=1 new=0)
  - `dagger.internal.SingleCheck` (only now)
- Debug dex: none.

### No difference by the rulings

mapping: only R8's running number in a lambda's internal name differs: 7 androidx.work.impl.WorkerUpdater$$ExternalSyntheticLambda0 androidx.work.impl.WorkerUpdater$$ExternalSyntheticLambda1 com.zegoggles.smssync.di.MailModule$$ExternalSyntheticLambda0 com.zegoggles.smssync.scheduler.WorkManagerScheduler$$ExternalSyntheticLambda0 com.zegoggles.smssync.scheduler.WorkManagerScheduler$$ExternalSyntheticLambda2 com.zegoggles.smssync.scheduler.WorkManagerScheduler$$ExternalSyntheticLambda4 com.zegoggles.smssync.service.SharedPreferencesCheckpointStore$$ExternalSyntheticLambda0 (ruling 179, SC-1). renamed only: 2461 classes have another short name; no difference by original names.

## The Wiring Table

'*': the one shared instance (DoubleCheck). SingleCheck keeps the object named in the row, here the small factory, not the worker it makes.

| Made | Scope before | Scope after | Dependencies in order, before | After |
|---|---|---|---|---|
| ActivityRetainedComponentManager_LifecycleModule.ProvideActivityRetainedLifecycle | DoubleCheck | DoubleCheck | - | equal |
| ApplicationContextModule.ProvideContext | none | absent | - | only before |
| BackupTriggerWorker | none | absent | WorkManagerScheduler*, PreferencesModule.ProvidePreferences* | only before |
| BackupTriggerWorker_AssistedFactory | none | SingleCheck | BackupTriggerWorker(WorkManagerScheduler*, PreferencesModule.ProvidePreferences*) | equal |
| BackupWorker | none | absent | PreferencesModule.ProvidePreferences*, PreferencesModule.ProvideAuthPreferences*, MailModule.ProvideMailTransportFactory, ContactAccessor, WorkerEngineFactory* | only before |
| BackupWorker_AssistedFactory | none | SingleCheck | BackupWorker(PreferencesModule.ProvidePreferences*, PreferencesModule.ProvideAuthPreferences*, MailModule.ProvideMailTransportFactory, ContactAccessor, WorkerEngineFactory*) | equal |
| FlowSyncStateRepository | DoubleCheck | DoubleCheck | - | equal |
| MailModule.ProvideMailTransportFactory | none | none | ApplicationContextModule.ProvideContext, PreferencesModule.ProvideAuthPreferences* | equal |
| MainViewModel | none | none | ApplicationContextModule.ProvideContext, FlowSyncStateRepository*, WorkManagerScheduler*, SecretModule.ProvideSecretStore* | equal |
| PreferencesModule.ProvideAuthPreferences | DoubleCheck | DoubleCheck | ApplicationContextModule.ProvideContext | equal |
| PreferencesModule.ProvidePreferences | DoubleCheck | DoubleCheck | ApplicationContextModule.ProvideContext | equal |
| RestoreWorker | none | absent | PreferencesModule.ProvidePreferences*, PreferencesModule.ProvideAuthPreferences*, MailModule.ProvideMailTransportFactory, SharedPreferencesCheckpointStore*, CheckpointModule_Companion.ProvideRestoreInsertInterceptor, ContactAccessor, WorkerEngineFactory* | only before |
| RestoreWorker_AssistedFactory | none | SingleCheck | RestoreWorker(PreferencesModule.ProvidePreferences*, PreferencesModule.ProvideAuthPreferences*, MailModule.ProvideMailTransportFactory, SharedPreferencesCheckpointStore*, CheckpointModule_Companion.ProvideRestoreInsertInterceptor, ContactAccessor, WorkerEngineFactory*) | equal |
| SecretModule.ProvideSecretStore | DoubleCheck | DoubleCheck | ApplicationContextModule.ProvideContext | equal |
| SharedPreferencesCheckpointStore | DoubleCheck | DoubleCheck | ApplicationContextModule.ProvideContext | equal |
| WorkManagerScheduler | DoubleCheck | DoubleCheck | ApplicationContextModule.ProvideContext, PreferencesModule.ProvidePreferences*, SecretModule.ProvideSecretStore* | equal |
| WorkerEngineFactory | DoubleCheck | DoubleCheck | ApplicationContextModule.ProvideContext, PreferencesModule.ProvidePreferences*, PreferencesModule.ProvideAuthPreferences* | equal |

| Map or injection | Before | After |
|---|---|---|
| worker map: com.zegoggles.smssync.worker.BackupTriggerWorker | BackupTriggerWorker_AssistedFactory | BackupTriggerWorker_AssistedFactory |
| worker map: com.zegoggles.smssync.service.BackupWorker | BackupWorker_AssistedFactory | BackupWorker_AssistedFactory |
| worker map: com.zegoggles.smssync.service.RestoreWorker | RestoreWorker_AssistedFactory | RestoreWorker_AssistedFactory |
| view-model map: MainViewModel_HiltModules_BindsModule_Binds_LazyMapKey | MainViewModel | MainViewModel |
| App: injectSyncStateRepository | FlowSyncStateRepository* | FlowSyncStateRepository* |
| App: injectPreferences | PreferencesModule.ProvidePreferences* | PreferencesModule.ProvidePreferences* |
| App: injectHiltWorkerFactory | the worker map | the worker map |
| App: injectScheduler | WorkManagerScheduler* | WorkManagerScheduler* |

Reference file sha256=2d437f00e929e3dc04998a7ec20f7ae379026321fe13c83aa96992132593ff47: bindings that differ from the changed component: none; maps and injections equal

The two components differ only in the form: cases of the `SwitchingProvider` in place of factory fields, the imports that go with it, the field `applicationContextModule`, the method `mailTransportFactory()` in place of a provider field, and the unscoped `flowSyncStateRepositoryProvider` as a field of its own. The names of the worker map's methods are the same before and after. The four rows "only before" are the expected ones: the application context and the three workers have no field of their own in this form and stand in the lists of those who use them. The three assisted factories go from no scope to `SingleCheck`: the fast-init form keeps the small factory object, not the worker; the saved I3 component has the same (last line of the table: no binding differs).

## Integration Path

No new code. The block in `app/build.gradle` acts on the Java compile tasks that Hilt's plugin registers; they compile the component that the generated `Hilt_App` uses, from which `App` receives its four injections (last rows of the wiring table).

## Contract Adherence

`integration_contracts` is empty. CNTR-MODERNIZATION-004 is a constraint only: the workers' persisted class names are unchanged (IC-2).

## Test Results

| Gate | Tests | Failures | Errors | Skipped |
|------|-------|----------|--------|---------|
| Run 1, baseline | 1017 | 0 | 0 | 2 |
| Run 4, after the edit | 1017 | 0 | 0 | 2 |

No test was added: the story forbids it (AC-7), and a guard in the build was ruled out (ruling 178, Scope Concern 6).

## Gradle Runs

One at a time, without the build cache and the configuration cache; no refresh, no writer mode, no repeat.

| # | Log | Purpose and command | Result |
|---|-----|---------------------|--------|
| 1 | `I0-gates` | baseline gate: `clean :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestReport :app:jacocoTestCoverageVerification :app:assembleRelease` | `exit=0`, `net=ok`, 2 min 50 s |
| 2 | `I0-args` | reading: `--init-script <work folder>/u087-read.init.gradle` and the five tasks | `exit=0`, `net=ok`, 15 s |
| 3 | `I2-switch-args` | the same reading right after the edit, without `clean` | `exit=0`, `net=ok`, 29 s |
| 4 | `I2-gates` | the gate of run 1 | `exit=0`, `net=ok`, 2 min 48 s |
| 5 | `I2-args` | the reading of run 2 | `exit=0`, `net=ok`, 11 s |
| 6 | `I3-inject` | in the scratch copy: `:app:compileDebugJavaWithJavac` | `exit=1` as required, `net=ok`, 46 s |

## Runtime Claims

Eight claims, each with a probe that was also seen giving the other result; no escape-hatch entry. The functions are in `evidence/tools/s87.sh`; each Gradle command stands in the section "Gradle Runs".

- **Claim:** With `tasks.withType(JavaCompile) { … }` neither Hilt compile task received `-Adagger.fastInit=enabled`; with `configureEach` both do.
  **Class:** other: build configuration order
  **Probe design:** A listener on the task graph prints `options.allCompilerArgs` when the task is about to run, directly after a gate from `clean` that ran without the listener. It would fail if the option were there before or missing after. Control: `-Werror` and `-Xlint:unchecked` for `compileDebugJavaWithJavac`.
  **Probe command + raw output:** `read87 I0 before`, then `read87 I2 after`; `I0-args.txt`, `I2-args.txt`

```text
:app:hiltJavaCompileDebug UP-TO-DATE args=6 fast-init=0
:app:hiltJavaCompileRelease UP-TO-DATE args=6 fast-init=0
:app:hiltJavaCompileDebug UP-TO-DATE args=10 fast-init=1
:app:hiltJavaCompileRelease UP-TO-DATE args=10 fast-init=1
```

  **Limits:** why the order matters is read in the plugins' sources, not observed.
- **Claim:** The reading does not change what it measures.
  **Class:** other: build tool state
  **Probe design:** Gradle finds each task up to date after the undisturbed gate. It would fail if an input differed: right after the edit it did not find them so.
  **Probe command + raw output:** `read87 I0 before`; `read87 I2-switch switch` (its Hilt lines); the hash comparisons printed by `read87 I0 before` and `read87 I2 after`

```text
:app:hiltJavaCompileDebug UP-TO-DATE args=6 fast-init=0
:app:hiltJavaCompileRelease UP-TO-DATE args=6 fast-init=0
:app:compileDebugJavaWithJavac UP-TO-DATE args=9 fast-init=1
:app:compileReleaseJavaWithJavac UP-TO-DATE args=9 fast-init=1
:app:compileDebugUnitTestJavaWithJavac UP-TO-DATE args=7 fast-init=1
right after the edit:
:app:hiltJavaCompileDebug EXECUTED args=10 fast-init=1
:app:hiltJavaCompileRelease EXECUTED args=10 fast-init=1
I0-comp-after vs I0-comp-before exit=0
I2-comp-after vs I2-comp-before exit=0
```

- **Claim:** The generated component of both variants is in the fast-init form; its eight scoped bindings are those of before, and every binding, both maps and `App`'s injections are made of the same things in the same order.
  **Class:** other: generated code
  **Probe design:** Counts and hashes of the files a gate from `clean` generated, and each binding followed to what it is made of. It fails on the baseline's files and on a component with a changed wiring (the plan's self-test, T14).
  **Probe command + raw output:** `gate87 I0 before`, `gate87 I2 after`, `cmp87`

```text
debug lines=614 SwitchingProvider=0 DoubleCheck.provider=8 sha256=b3a885bdd5afbf24f56119df82608735eec08fd04c45da3748086daec97ede5d
release lines=614 SwitchingProvider=0 DoubleCheck.provider=8 sha256=b3a885bdd5afbf24f56119df82608735eec08fd04c45da3748086daec97ede5d
debug lines=722 SwitchingProvider=18 DoubleCheck.provider=8 sha256=cca4700d753fd2a52385d6876be567ea2cfac8b090a94315209b01c875ab9faa
release lines=722 SwitchingProvider=18 DoubleCheck.provider=8 sha256=cca4700d753fd2a52385d6876be567ea2cfac8b090a94315209b01c875ab9faa
scoped bindings equal the baseline's: 8
answer=expected
comp-exit=0
bindings 17 -> 13, maps and injections 8 -> 8
wiring exit=0
```

- **Claim:** The form is in the debug APK's dex files and in the release build's mapping.
  **Class:** other: packaging
  **Probe design:** Class descriptors of the packaged dex files; class names of `mapping.txt`. Zero at the baseline.
  **Probe command + raw output:** `ev87 I0 before`, `ev87 I2 after`

```text
I0:
debug dex classes=9942 component=40 SwitchingProvider=0
release mapping classes=3528 component=13 SwitchingProvider=0
I2:
debug dex classes=9948 component=46 SwitchingProvider=6
release mapping classes=3517 component=19 SwitchingProvider=6
```

- **Claim:** A `[unchecked]` warning in the app's main Java source still fails the build.
  **Class:** other: compiler rule
  **Probe design:** One such call in a scratch copy of the changed tree; the same tree without it compiled in the gate (run 4).
  **Probe command + raw output:** `inject87`

```text
unchecked=1 werror=1 task-failed=1
> Task :app:compileDebugJavaWithJavac
app\src\main\java\com\zegoggles\smssync\U087Inject.java:3: warning: [unchecked] unchecked call to add(E) as a member of the raw type List
error: warnings found and -Werror specified
> Task :app:compileDebugJavaWithJavac FAILED
BUILD FAILED in 46s
exit=1
ts-b vs ts-a exit=0
```

- **Claim:** The three other Java compile tasks receive the same arguments as before, and the Hilt tasks lost none.
  **Class:** other: build configuration order
  **Probe design:** Both readings compared as lists; the comparison finds the added arguments of the Hilt tasks.
  **Probe command + raw output:** `cmp87` (`argdiff`)

```text
:app:hiltJavaCompileDebug 6 -> 10, added: -Adagger.fastInit=enabled -Adagger.hilt.android.internal.disableAndroidSuperclassValidation=true -Adagger.hilt.android.internal.projectType=APP -Adagger.hilt.internal.useAggregatingRootProcessor=false
:app:hiltJavaCompileRelease 6 -> 10, added: -Adagger.fastInit=enabled -Adagger.hilt.android.internal.disableAndroidSuperclassValidation=true -Adagger.hilt.android.internal.projectType=APP -Adagger.hilt.internal.useAggregatingRootProcessor=false
:app:compileDebugJavaWithJavac EQUAL 9 9
:app:compileReleaseJavaWithJavac EQUAL 9 9
:app:compileDebugUnitTestJavaWithJavac EQUAL 7 7
arguments exit=0
```

- **Claim:** In both APKs only classes of the component, generated factories and `dagger.*` classes differ.
  **Class:** other: packaging
  **Probe design:** Entries by name, size and CRC; dex files method by method, the release by original names. It would print STOP for any other class, and BLIND if the component were not found different.
  **Probe command + raw output:** `cmp87` (`apk`, `dex`, `r8`)

```text
mapping classes that differ: 34 [component]=7 [dagger]=7 [factory (generated source found)]=20
usage classes that differ: 27 [dagger]=7 [factory (generated source found)]=20
mapping-and-usage exit=0
apk-debug exit=0
apk-release exit=0
vcs exit=0
dex classes that differ: 9 [component]=9
dex-debug exit=0
dex classes that differ: 38 [component]=9 [dagger]=8 [factory (generated source found)]=20 [factory (library, by name)]=1
dex-release exit=0
```

  **Limits:** not compared: debug information, annotations, and the contents of switch and array tables (only their size). That these are equal follows from equal sources, equal generated files and equal compiler arguments, not from this comparison.
- **Claim:** The same test cases ran with the same results; coverage differs only in lines the rulings name.
  **Class:** other: test run
  **Probe design:** Case lists and per-line coverage of both gates. The coverage part would stop on any other line (the plan's self-test, T7).
  **Probe command + raw output:** `cmp87`

```text
t-I2 vs t-I0 exit=0
I2-cases.txt vs I0-cases.txt exit=0
I2-count.txt vs I0-count.txt exit=0
classes I0 472 I2 472
form FELL com/zegoggles/smssync/contacts/ContactAccessor_Factory$InstanceHolder 1/1 -> 0/1
form FELL com/zegoggles/smssync/di/CheckpointModule_Companion_ProvideRestoreInsertInterceptorFactory$InstanceHolder 1/1 -> 0/1
form FELL com/zegoggles/smssync/service/state/FlowSyncStateRepository_Factory$InstanceHolder 1/1 -> 0/1
form LINE-LOST com/zegoggles/smssync/contacts/ContactAccessor_Factory.java:40
form LINE-LOST com/zegoggles/smssync/di/CheckpointModule_Companion_ProvideRestoreInsertInterceptorFactory.java:42
form LINE-LOST com/zegoggles/smssync/service/state/FlowSyncStateRepository_Factory.java:40
activity 198/1008 -> 198/1008
preferences 476/574 -> 476/574
contacts 43/53 -> 42/53
di 3/29 -> 2/29
service.state 116/122 -> 115/122
differences [form]=6
coverage-ruled exit=0
```

**Measured** (a run's output): all eight. **Read, not observed:** why the eager block loses the option (plan 1.3, C-1 to C-5); that `allCompilerArgs` is all that javac gets from the build script and the plugins. **Read from the generated text, not run:** the wiring, and that the worker map names the three workers.

**Not claimed:**
- that the app starts faster, or by how much. AC-9 measures a debug build on a virtual device and says little about the release build (R27);
- that WorkManager has created a worker from the changed build on a device. The unit tests run on Robolectric; the device step can observe one regular backup;
- that no other build configuration would lose the option again, or that the block is the only cause that could ever do so;
- anything about the release APK at run time;
- that debug information, annotations and the contents of switch and array tables in the dex files are equal: they are not compared;
- that a difference in the start times, in either direction, is caused by the form;
- that the three workers were created through the component in a test: no unit test uses `HiltWorkerFactory` with it. The wiring is read from the generated text.

## For the Device Step (AC-9)

Both files are in the work folder. They are not to be rebuilt: a new build has another hash.

| File | Built from `app/build.gradle` blob | SHA-256 |
|------|------------------------------------|---------|
| `I0-debug.apk` (before) | `c017a4d9b47745f1377db91ea7f61d831743c639` | `4186523826d883ed1bed5ccafb913210a7eb2401198d9530a4f049755e10ef17` |
| `I2-debug.apk` (after) | `82cc027eb313c39f774b33c440972c0ef26ecd74` | `d0200547c0c0a2c1ab5ec6454846d366d589d9a2e3284219db9052f9d78de561` |

## Deviations and Remarks

- No row of the plan's section 7 fired. No deviation from its commands.
- The plan speaks of 31 known Kotlin warnings (AC-4 (c)); this baseline has 33, as has the changed build. 31 is U-072's figure. The pass condition compares with this story's own baseline.
- In both gates the evidence step ran past 180 seconds of tool time and the harness moved it to the background, after Gradle had ended. The completion notice was awaited; no other Gradle run was started.
- `gstate` lists no Gradle daemon between the runs, because this project forks a single-use daemon that ends with the build.

## Hand-overs

- **U-073 and every story that raises Hilt, Dagger or the Android plugin** (the orchestrator writes it into U-073's file at the close): "After the raise, count the lines with `SwitchingProvider` in `app/build/generated/hilt/component_sources/<variant>/com/zegoggles/smssync/DaggerApp_HiltComponents_SingletonC.java` for debug and release: 18 of 722 at U-087's end. 0 means the form is lost again. Nothing in the build notices it. With story U-087's tools: `c87 comp <debug file> <release file> after`. The published plugin 2.61 is said to add the option inside the task's own configuration (story U-087, Scope Concern 1): then the block no longer decides."
- **BUG-037:** closes with the story; its AC-5 by the device step, or noted as open.
- **BUG-039:** no debt is changed. Neither flicker occurred: `activity` 198 of 1008 and `preferences` 476 of 574 in both gates. The baseline's `I0-javac.txt` shows again the older javac warning in the unit-test compile (Hilt's options "not recognized by any processor"); it is allowed there, because test compiles have no `-Werror`.

## Verdict

**PASS** for I0 to I4: AC-1 to AC-8 and IC-1 to IC-3. AC-9: the orchestrator's.

## Phase Completion Report
---
story_id: "U-087"
phase: "implementation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-087/implementation-log.md"
story_status: "in-progress"
current_build_phase: "code-review"
files_changed:
  - "app/build.gradle"
tests_run: 1017
tests_passed: 1015
errors: []
notes: "2 tests skipped, as at the baseline. Nothing committed or staged. AC-9 is the orchestrator's."
---

Next step: the reviews.
