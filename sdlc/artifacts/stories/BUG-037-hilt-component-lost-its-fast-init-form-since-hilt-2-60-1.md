---
type: bug
status: done
artifact_type: bug
severity: medium
priority: medium
complexity: medium
parallel_eligible: true
iteration: 1
requirements:
  - REQ-MODERNIZATION-015
design_docs: []
integration_contracts: []
dependencies: []
related_items:
  - U-071
  - U-072
  - U-073
  - BUG-039
platforms: []
tags:
  - build
  - hilt
  - fastinit
  - start-up
  - review-findings
id: BUG-037
title: Since Hilt 2.60.1 the app's generated Hilt component is no longer in its fast-init form
domain: build
origin: code-review
updated_at: '2026-12-24T06:46:09.685Z'
resolution: done
---

# BUG-037: Since Hilt 2.60.1 the app's generated Hilt component is no longer in its fast-init form

## Description

Story U-071 raised Hilt from 2.59.2 to 2.60.1 (commit `98611c40`). Since that commit the component Hilt generates for the app is no longer in the form of Dagger's `fastInit` option, in the debug and the release build alike. No criterion, requirement or design of U-071 asked for that form, so the story recorded the change and did not fix it (plan, section 9.3, R27). Found by the developer at increment I4; a likely cause was named by the code review of U-071 (R-2).

**Established: what is observed.**

- In the generated `DaggerApp_HiltComponents_SingletonC.java`, `SwitchingProvider` occurs 18 times at the increment before (I3) and 0 times at I4; the file goes from 722 to 614 lines. Debug and release have the same figures and, at each increment, the same file hash (`evidence/I14-fix-extracts.txt`).
- Before, the component held `SwitchingProvider` objects that make a binding's factory or object when asked. Since I4 it creates each factory in `initialize`, when the component is made (implementation log, I4 entry; the two extracts show the lines). A factory is not the object it makes: the security review reads that this alone creates no credential-holding object earlier, relying on the log for the generated form.
- The number of `DoubleCheck.provider` calls is 8 before and after, so scoping is unchanged. All tests pass and the coverage floors hold (implementation log, I4 entry).
- R8's usage list of the release build changed at I4: 12 lines added, 45 removed, all generated factories; the kept seeds are equal (implementation log, I4 entry, "`usage-core` (classified)"). The figure of 12 added and 72 removed is that of the whole story against its starting point (`qa-results.md`, "The eight explained differences"; `review-code.md`, section 5), not of the Hilt increment alone.

**Established: the two plugin versions hand the option to the compile task differently.** The plan's H-17 states: "plugin 2.59.2 writes `-Adagger.fastInit=enabled` into `hiltJavaCompile<Variant>` itself; 2.60.1 only copies the option from the variant's list when that task is configured, and registers the task before it adds the option". The extract lists the options each plugin version writes into `hiltJavaCompile`: `-Adagger.fastInit=enabled` is in the list of 2.59.2 and not in that of 2.60.1. In the plugin's `HiltGradlePlugin.kt` (2.60.1) the copy is at `:335-339`, the task is registered by `configureAggregatingTask()` at `:107`, and `configureProcessorFlags()`, which adds the option, is called at `:108`. Three readers confirmed this in the plugin jars: the code review (R-2), the planner (plan, A11.6) and the plan review (A11 record, check 5).

**Inferred, not confirmed by any build:** `app/build.gradle:190` uses `tasks.withType(JavaCompile) { … }`, which is eager: it configures the Hilt compile task as soon as the plugin registers it, before the option is in the list, so the task never receives it. The plan review calls this the most likely reading and notes that anything else that configures the task that early would fit as well.

## Steps to Reproduce

1. At HEAD, build the debug and the release variant.
2. Open each variant's generated `DaggerApp_HiltComponents_SingletonC.java`.
3. Observe: no `SwitchingProvider`; `initialize` calls the factories' `create(...)` for the bindings.

## Expected Behavior

The generated component of both variants is in the `fastInit` form, as with Hilt 2.59.2: it was the form the app shipped with before U-071, and it is on by default in Hilt 2.60.1 (plan review, A11 record, check 5).

## Actual Behavior

The component creates its factories when it is made. No functional difference is known.

## Evidence

- `sdlc/artifacts/build/sprints/sprint-025/U-071/evidence/I14-fix-extracts.txt`: the `SwitchingProvider` counts at I3 and I4 and the option lists of the two plugin versions.
- `sdlc/artifacts/build/sprints/sprint-025/U-071/implementation-log.md`: I4 entry; the "I14 fix" entry's correction 3 and corrected hand-over H-17.
- `sdlc/artifacts/build/sprints/sprint-025/U-071/review-code.md`: R-2 and "R-2 in detail".
- `sdlc/artifacts/build/sprints/sprint-025/U-071/plan.md`: section 8 (H-12, H-17), section 9.3 (R27), Amendment A11 (A11.5, A11.6).

## Acceptance Criteria

The done-conditions of H-17:

- [ ] AC-1: `SwitchingProvider` is back in the generated component of both the debug and the release variant (18 occurrences at I3; a different number is explained if the bindings have changed since).
- [ ] AC-2: `-Werror` and `-Xlint:unchecked` still reach the app's own (non-test) Java compile tasks.
- [ ] AC-3: the build shows no new javac warning.
- [ ] AC-4: the R8 comparison of the release build before and after is made, and each difference is explained.
- [ ] AC-5: the start time is measured before and after the change with cold starts on a virtual device, and both figures are recorded.
- [ ] AC-6: if the form does not come back, the inference above was wrong: the work stops and the cause is looked for again before anything else is changed.

### Integration Criteria (if fix modifies component boundaries)

- [ ] IC-1: none expected; no component boundary or signature changes.

## Impact Analysis

- **Start-up:** the app now does at start some work it did on first use before. The effect on start time is not measured; the plan expects it to be small (R27, "Observed / not measured").
- **Function:** no difference is known.
- **Later versions:** the same eager configuration could drop other options that a later plugin version hands to that task in the same way (review R-2; inferred).
- **The fix is not a comment or a version line:** it is a build-logic change that alters the release build. It needs a story of its own, with the R8 comparison (AC-4).

## Suggested Approach

Advisory. Use `.configureEach` on `app/build.gradle:190` (`tasks.withType(JavaCompile).configureEach { … }`), so that the block no longer configures the task at registration. The body uses `it.name`, which has to keep working in that form. Then check AC-1 before anything else.

**A trap (plan review, O-65):** do not try `-Pdagger.hilt.fastInit=enabled`, although the plugin's own message proposes that form. Hilt 2.60.1 reads the property as a Boolean and counts only `true` as on, so `enabled` switches the option **off**. Leave the property unset, or write `-Pdagger.hilt.fastInit=true`.

## Affected Code

| File | Current Behavior | Change |
|------|-----------------|--------|
| `app/build.gradle:190-205` | `tasks.withType(JavaCompile) { … }` configures every Java compile task eagerly and replaces `options.compilerArgs` for the non-test ones | Configure lazily with `.configureEach` |

## Existing Behavior to Preserve

- The app's own Java compile tasks still fail on a warning (`-Werror`, `-Xlint:unchecked`).
- The same bindings stay scoped (8 `DoubleCheck.provider` calls at I3 and I4).
- Workers are still created through `HiltWorkerFactory`; the persisted worker class names are unchanged.
- All tests pass and every coverage floor holds.

## Verification Steps

1. AC-1: count `SwitchingProvider` in the generated component of both variants.
2. AC-2: show the compiler arguments of the app's non-test Java compile tasks in a run, or show that a deliberately introduced warning fails the build and then remove it.
3. AC-3: compare the warnings of a full gate before and after.
4. AC-4: compare the R8 outputs (usage, seeds, configuration, APK entries) of the release build before and after.
5. AC-5: several cold starts of each build on one virtual device, same build type for both.

## Root Cause Analysis

See Description: the difference between the plugin versions is established; that the eager block causes the loss here is inferred and waits for a build.

## Technical Context

- Hilt 2.60.1 (plugin, runtime, compiler, testing); Android Gradle Plugin 9.5.2; Java 17 bytecode, so the plugin takes its branch for Java 9 and later (plan, A11.6).
- Dagger 2.60 had a regression with such options (issue 5203) that 2.60.1 fixes (implementation log, I4 entry, citing the research supplement); the fix did not bring the form back here.
- The KSP file list that U-071 compared at each increment holds names only, so it could not show this change.

## Supporting Documentation

- Story U-071 and its plan, reviews and evidence (see Evidence).
- REQ-MODERNIZATION-015 (the toolchain raise).

## Implementation Notes
<!-- Added by agents during build -->

**Added by the orchestrator on 2026-12-23, at the close of story U-076 (an observation, not yet an item):** the debug APK is not byte-reproducible between builds of one source. In two builds compared entry by entry, the only difference in content was one line of debug information in Hilt's generated class `DaggerApp_HiltComponents_SingletonC$SingletonCImpl` (a parameter named `app` in one build and `arg0` in the other; no instruction differs), and the order of the entries in the archive (`sdlc/artifacts/build/sprints/sprint-025/U-076/evidence/AC21-emulator.txt`, addendum). A clean build against an incremental one is the likely difference; not established. A story on this record that compares the generated component between builds should compare by content, not by the APK's hash, and can say where the name comes from.

**Closed by the orchestrator on 2026-12-24.** Fixed by story U-087 (commit `0164434c`): the Java compile block of `app/build.gradle` is configured lazily, Hilt's compile tasks receive `-Adagger.fastInit=enabled` again, and the generated component has its fast-init form in debug and release (18 `SwitchingProvider` lines in 722, as before Hilt 2.60.1). This record's criteria: AC-1 to AC-4 met by the build and its comparisons; AC-5 (start times) met as recorded evidence: four series on the Android 16 virtual device show no distinguishable difference; AC-6 did not arise (the one cure worked). What stays is in BUG-039 (the release build never started on a device; the comment as the only guard).

## Review Findings
<!-- Summarized from workspace artifacts -->

## Notes

- Severity medium: the shipped build differs from before in a way no test or check of the project sees; no functional fault is known.
- Owner: a story of its own (plan, H-17). Not yet planned. Stories U-072 and U-073 also edit `app/build.gradle`, so it should not run beside them.
- **Not verified:** that `.configureEach` brings the form back; that the eager block is the only cause; the effect on start time (the launch check of U-071 stopped before anything was installed: decision appendix, Record 54); any behaviour on a device.
