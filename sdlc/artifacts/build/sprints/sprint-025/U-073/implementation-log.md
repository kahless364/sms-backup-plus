---
artifact_type: implementation-log
story_id: "U-073"
verdict: "PASS"
agent: "Developer"
timestamp: "2026-12-27T03:39:01Z"
files_changed: 6
files_created: 2
tests_added: 5
tests_passing: 1223
---

# Implementation Log: U-073

## Hand-Over (kept current; read this first)

<!-- HANDOVER -->
- **All three sessions are complete:** I0, R, A, P, C, L0, L and W. W is committed together with this line; no finding is open.
- **Next, by the orchestrator:** the reviews, then the device step (plan, section 9). The debug APK for it lies in the work folder as
  `end-app-debug.apk`, SHA-256 `1508aa41001149507a89df29ca1d17270d5118ef62467a3b19bb4e7ad3c1d9e1` (`E/W-beside.txt`).
- What is left for later stands under "Follow-Ups"; what no test or run shows, under "What Is Not Shown".
<!-- /HANDOVER -->
- **The plan** is `sdlc/artifacts/build/sprints/sprint-025/U-073/plan.md`, blob
  `3c4d8c615a96b12dc12a35c55c7af13c36adb1d0` (Amendments A1, A2 and A3). Rulings 239 to 249 stand in the story.
- **`START` = `504ea552c09f27db4d8b9b429ee7cd5d11cd760c`** (`evidence/I0-start.txt`), the commit of Amendment A3. Run 1 was made
  on `82694214a3b1b261e8bc051c6dc5e3b82b34be5f` (`evidence/I0-run1-start.txt`); between the two only the plan and the story have
  changed.
- **The tools,** taken out of the plan's text by the command of I0: `evidence/tools/u073.py`, blob
  `fae664c0d1eb3217829e2d1a0ae7559034b93ee4`; `evidence/tools/s73.sh`, blob
  `d852337d53d9ffd03bafaca2a27a53a517563cf5`. Both are the blobs the plan expects. Run 1 used their versions of Amendment A2
  (`e57468a3…`, `459a60ee…`).
- Raw logs, `jacoco.xml`, `mapping.txt` and the resource tables lie in the work folder that the brief names, outside the
  repository; it is not named here. `E` below is `evidence/` beside this file.

## What Amendment A3 Changed (rulings 244 and 245)

Session 1 stopped after run 1, because the check for Kotlin warnings was blind (row D13; below). Since the amendment:

- **The gates run without `--warning-mode all`,** so their log holds the compiler's `w: ` lines. A blind check is a stop at every
  increment (row D5a), and the tool refuses the commit.
- **A run of its own, `wm`, comes before the gates** and has the flag. It records Gradle's own warnings; at R, A, P, C, L and W it
  is at the same time the enforced `:app:assembleDebug` of AC-14 (f). Nothing about the compilers is read from it.
- `commit73` asks for the proof lines of ruling 243 (1) itself, and for records made on the build files as they stand. A lost rule
  that names the app, the mail library or a component of the manifest is a `[STOP]` by itself.
- Every Gradle run has `-Pandroid.builder.sdkDownload=false`.
- **Run 1 stays in the record as what it is:** a whole gate with the flag. Its records have names of their own (`I0-run1-…`).

## I0 — Start and Baseline (AC-1; runs 1 to 4)

The start check was made twice, on the two commits above; the two records differ in the `START` line and nowhere else.

`E/I0-start.txt`, no line differs from the plan's "Expected": `START`; nothing before `porcelain-end` and before
`changed-since-planning-end`; `tools=ok`; eight files `ok`, `state-exit=0`; `components 995 also-trust 0`;
`waiting-marked-open 0`; the twelve change records `implemented`; the 25 stories and bugs `done`; `0` (no note of open
code in CNTR-MODERNIZATION-004); the mutation log of U-067 is there; `minSdkVersion 24`. Versions in use: Gradle 9.9.2,
AGP 9.5.2, Kotlin 2.4.21, JDK 25. Nobody else used Gradle (`busy-end` alone).

### Run 1: the gates with the flag, and the stop

`E/I0-run1-gates.txt`: `BUILD SUCCESSFUL in 3m 35s`, `exit=0`; the three dependency reports ended with `exit=0` as well.

| What | Found | As expected | Evidence |
|---|---|---|---|
| Tests | `files=121 tests=1220 failures=0 errors=0 skipped=2`; `count 1220`, `ignore 2` | yes | `E/I0-run1-cases.txt` |
| Classes that rest on library internals | `ac23-exit=0` | yes | `E/I0-run1-cases.txt` |
| Coverage | `RULES 18`, `floors-exit=0` (smallest spare: 0 lines) | yes | `E/I0-run1-coverage.txt` |
| Invariants, debug and release | `fgs=1/1 init=0/0 bbr=1/1 min=1 target=1` | yes | `E/I0-run1-apk.txt` |
| `.so` files; class majors; `SwitchingProvider` | 0 and 0; 61, 61, 52; 18 and 18 | yes | `E/I0-run1-apk.txt` |
| Coordinates: release, debug, unit test | 83, 83, 133. The tool's `TOTAL` says 84, 84, 135: it also counts the lines of the project's own modules | yes | `E/I0-figures.txt` |
| Kept names; manifest elements; `res/` entries; classes in the mapping | 135; 117; 438; 520 | yes | `E/I0-figures.txt` |
| **Kotlin warnings** | **`kotlin-warnings=0`, `ctx=BLIND`, and `STOP BLIND` from `kwarn`** | **no** | `E/I0-run1-warnings.txt` |

### The figure that is not as expected: row D13

The plan expects `ctx-exit=0`. The check found no line that begins with `w: ` and says `BLIND`. Row D5 names the same result
as a stop, but for C and W only; for the baseline it is row D13: stop after run 1.

**The compiler did run and did warn.** The raw log holds 27 blocks `Problem found: Kotlin compiler: …`: 15 `USELESS_CAST`,
11 `DEPRECATION`, 1 `UNNECESSARY_SAFE_CALL`. Story U-087's record of the same three tasks, from a gate without the flag, has
33 `w: ` lines. Story U-071 found the reason: `--warning-mode all` changes the form and shows at most 15 of a kind.

**What the blocks show, and what they do not.** No line of the log names `coroutineContext`, and no block lies in
`BackupWorker.kt` or `RestoreWorker.kt`. `DEPRECATION`, the kind that such a warning would have, stands at 11, below the 15.
This is a reading by hand of run 1 and no replacement for the check.

**Nothing was changed to get past it:** no edit of the tool, no second run, no other flags. `lint I0` was not run, because
row D13 ends the session after run 1.

**The decision:** ruling 244 and Amendment A3. `I0-warnings-blind.txt` and `I0-figures.txt` were made from run 1.

### Run 2: Gradle's own warnings (`wm I0 -`)

`exit=0`, `gradle-warnings=10 kinds=9 assignments=8`, `wm-exit=0` (`E/I0-gradle-warnings.txt`), as expected. The same reading of
run 1's log gives 12, 9 and 8 (`E/I0-run1-gradle-warnings.txt`), also as expected.

### Run 3: the gates again (`gates I0 I0-r2 && rec I0 -`)

`BUILD SUCCESSFUL in 3m 34s`, `exit=0` (`E/I0-gates.txt`), `rec=done I0`. **The check sees now:**
`kotlin-warnings=33 coroutineContext-in-the-workers=0`, `ctx-exit=0`; 2, 29 and 2 warnings in the three compile tasks,
`kwarn-exit=0`; the seven known `JAVAC` lines (`E/I0-warnings.txt`).

Every figure of run 1 came again: tests, coverage (line for line), coordinates, invariants, majors, `SwitchingProvider`
(`E/I0-cases.txt`, `I0-coverage.txt`, `I0-apk.txt`). One line of the record differs, the SHA-256 of the **release** APK; the
debug APK is identical. No figure of the plan is meant by it: story U-071 found the same from build to build (its log, "only
the release APK's hash differs").

### Run 4: lint (`lint I0`, online)

`exit=0`, no new issue; `51 errors were filtered out because they are listed in the baseline file`; 51 baseline entries
(`E/I0-lint.txt`). **This is the baseline:** no finding stands before the first change, so none about a newer version either.

## R — core-role 1.0.0-beta01 to 1.1.0 (runs 5 to 7; AC-3, AC-5)

**The edit** (`u edit R`): one line of `app/build.gradle`, blob `7d1f4fe0…`, as the plan states (`E/R-beside.txt`).

| Step | Result | Evidence |
|---|---|---|
| Writer pass | `BUILD SUCCESSFUL in 3m 30s`, `exit=0`, no failed task | `E/R-beside.txt`, `E/R-lint.txt` |
| Proof | configuration block unchanged, 0 entries removed or altered, 2 added; `vm-proof-exit=0`, `also-trust=0`. Ruling 243 (1): `proof good` | `E/R-vm-proof.txt`, `E/R-beside.txt` |
| Components | 995 to 996. Added 1, forecast 1, both 1: `androidx.core:core-role:1.1.0`. `missing=0`, `unread-new=0` | `E/R-vm-proof.txt`, `E/R-vm-added.txt` |
| Published checksums | `PUBLISHED files=2 equal=2 DIFFERENT=0 not-published=0 no-cached-file=0 not-asked=0`, last line `COMPLETE` | `E/R-published.txt` |
| Lint | no new issue, 51 filtered, as at I0 | `E/R-lint.txt` |
| `wm`, the enforced debug build | `exit=0`; 10 warnings, 9 kinds, 8 assignments; nothing new | `E/R-gradle-warnings.txt` |
| Gates | `BUILD SUCCESSFUL in 3m 5s`, `exit=0`; `files=121 tests=1220 failures=0 errors=0 skipped=2`; `ac23-exit=0`; 18 floors hold | `E/R-gates.txt`, `E/R-cases.txt`, `E/R-coverage.txt` |
| Compilers' warnings | 33 (2, 29, 2), none for `coroutineContext`; `ctx-exit=0`, `kwarn-exit=0`; none new | `E/R-warnings.txt` |

**The three records against I0** (`E/R-compare.txt`): `VERDICT as-forecast=8 not-forecast=0 stop=0 broken=0 parts=12/12`.

- **Manifests:** no difference, merged or packaged, debug or release. The invariants stand (`E/R-apk.txt`).
- **Classpaths:** `core-role` 1.0.0-beta01 to 1.1.0 on all three, the forecast of 3.1. Nothing else.
- **APK entries, R8, mapping, coverage:** no difference.

**Must hold.** AC-3: the search for pre-release names finds three comment lines and no dependency. AC-5: no source file is
changed; `MainActivityRestoreTest` passes with its five tests, unmodified (`E/R-beside.txt`). No repeat, no row fired.

## A — annotation 1.11.0 in both modules (runs 8 to 10; AC-6)

**The edit** (`u edit A`): one line in each of two files, `app/build.gradle` (1.1.0, blob now `c7578e97…`) and
`k9mail-vendored/build.gradle` (1.7.1, blob now `bbe105fd…`), as the plan states (`E/A-beside.txt`).

| Step | Result | Evidence |
|---|---|---|
| Writer pass | `BUILD SUCCESSFUL in 3m 53s`, `exit=0`, no failed task | `E/A-beside.txt`, `E/A-lint.txt` |
| Proof | configuration block unchanged, 0 entries removed or altered, 3 added; `vm-proof-exit=0`, `also-trust=0`. Ruling 243 (1): `proof good` | `E/A-vm-proof.txt`, `E/A-beside.txt` |
| Components | 996 to 998. Added 2, forecast 2, both 2: `annotation` and `annotation-jvm` 1.11.0. `missing=0`, `unread-new=0` | `E/A-vm-proof.txt`, `E/A-vm-added.txt` |
| Published checksums | `PUBLISHED files=3 equal=3 DIFFERENT=0 not-published=0 no-cached-file=0 not-asked=0`, last line `COMPLETE` | `E/A-published.txt` |
| Lint | no new issue, 51 filtered, as at I0 | `E/A-lint.txt` |
| `wm`, the enforced debug build | `exit=0`; 10 warnings, 9 kinds, 8 assignments; nothing new | `E/A-gradle-warnings.txt` |
| Gates | `BUILD SUCCESSFUL in 3m 6s`, `exit=0`; `files=121 tests=1220 failures=0 errors=0 skipped=2`; `ac23-exit=0`; 18 floors hold | `E/A-gates.txt`, `E/A-cases.txt`, `E/A-coverage.txt` |
| Compilers' warnings | 33 (2, 29, 2), none for `coroutineContext`; `ctx-exit=0`, `kwarn-exit=0`; none new | `E/A-warnings.txt` |

**Files: three, where the plan's estimate said four.** The writer recorded what a build asks for: the module file of
`annotation`, the module file and the jar of `annotation-jvm`. The verification file holds 1.7.1 in the same three and 1.8.1
with a fourth, a metadata jar (`E/A-beside.txt`). `pub` compared every added file, and the enforced runs missed none.

**The three records against R** (`E/A-compare.txt`): `VERDICT as-forecast=16 not-forecast=0 stop=0 broken=0 parts=12/12`;
against I0 `broken=0 parts=12/12`.

- **Manifests:** no difference. The invariants stand (`E/A-apk.txt`).
- **Classpaths:** `annotation` and `annotation-jvm` 1.8.1 to 1.11.0 on all three (3.1).
- **APK entries:** one new licence file, `META-INF/androidx/annotation/annotation/LICENSE.txt`, in both APKs (3.4).
- **R8:** the section `androidx-annotations.pro` changes in the three forecast lines (the rule for `@DoNotInline`, 3.5); 135
  names kept. In the mapping 27 classes have another short name, which is chance and only counted.
- **Coverage:** no difference.

**Must hold.** AC-6: both modules compile, the vendored one at its Java 8 level included; no javac warning under `-Werror`;
the majors are 61, 61 and 52 as before (`E/A-apk.txt`). No repeat, no row fired.

## P — preference 1.1.0 to 1.2.1 (runs 11 to 13; AC-7; stopped once by row D6, ruling 246)

**The edit** (`u edit P`): one line of `app/build.gradle`, blob `b5fd7d71…`, as the plan states.

| Step | Result | Evidence |
|---|---|---|
| Writer pass | `BUILD SUCCESSFUL in 3m 46s`, `exit=0`, no failed task. It held the unit tests, R8 and lint as well | `E/P-beside.txt`, `E/P-lint.txt` |
| Proof | configuration block unchanged, 0 entries removed or altered, 25 added; `vm-proof-exit=0`, `also-trust=0`. Ruling 243 (1): `proof good` | `E/P-vm-proof.txt`, `E/P-beside.txt` |
| Components | 998 to 1012. **Added 14, forecast 11, both 11**; no `FORECAST-NOT-SEEN`; `missing=0`, `unread-new=0` | `E/P-vm-proof.txt`, `E/P-vm-added.txt` |
| Lint | no new issue, 51 filtered, as at I0. The new check library of 3.6 is not reported | `E/P-lint.txt` |
| Published checksums | `PUBLISHED files=25 equal=25 DIFFERENT=0 not-published=0 no-cached-file=0 not-asked=0`, last line `COMPLETE`. Three of the 25 by SHA-1, the only kind published for them | `E/P-published.txt` |
| `wm`, the enforced debug build | `exit=0`; 10 warnings, 9 kinds, 8 assignments; nothing new | `E/P-gradle-warnings.txt` |
| Gates | `BUILD SUCCESSFUL in 2m 45s`, `exit=0`; `files=121 tests=1220 failures=0 errors=0 skipped=2`; `ac23-exit=0`; 18 floors hold | `E/P-gates.txt`, `E/P-cases.txt`, `E/P-coverage.txt` |
| Compilers' warnings | 33 (2, 29, 2), none for `coroutineContext`; `ctx-exit=0`, `kwarn-exit=0`; none new | `E/P-warnings.txt` |

**The three records against A** (`E/P-compare.txt`): `VERDICT as-forecast=72 not-forecast=0 stop=0 broken=0 parts=12/12`;
against I0 `broken=0 parts=12/12`. No line had to be judged by 3.7.

- **Manifests:** the two `uses-library` elements of `androidx.window`, `extensions` and `sidecar`, both `required="false"`;
  117 elements become 119 (3.3). They come from the library, and a device without them installs and runs the app as before
  (the plan, general knowledge). The invariants stand (`E/P-apk.txt`).
- **Classpaths:** three versions move (`preference`, `customview`, `slidingpanelayout`) and seven coordinates are new, each as in
  3.1; 90, 90 and 140 coordinates. `activity` and `fragment` stay at 1.5.1; `activity-ktx` is 1.5.1, `fragment-ktx` 1.3.6
  (`E/P-beside.txt`).
- **APK entries:** the six forecast version markers. In the release two service files have other short names, which R8 gives.
- **R8:** it did not stop on `androidx.window`, the risk of 11.1. New sections: `window` and `transition`, their eleven lines as
  forecast; `aapt_rules.txt` is unchanged. 135 names kept, none of the app's names lost. 427 classes have another short name,
  which is chance and only counted.
- **Coverage:** no difference.

**Must hold (AC-7, `E/P-beside.txt`).** No Kotlin file names `androidx.preference`. `MainActivity` (`:106`, `:107`) is the only
class that implements the two callbacks, so no parent fragment does, and the new lookup still ends at the activity. The tests of
the `preferences` package pass unmodified; its coverage is 0.8514 with a floor of 0.65. The screens themselves are IC-4, on the
device.

### Row D6: two components marked `(FOREIGN)`

| Added, not in the forecast | The tool's note | What is recorded of it | Who asks for it |
|---|---|---|---|
| `androidx.core:core:1.6.0` | `(FOREIGN)` | its module file only | `preference` 1.2.1 itself |
| `androidx.core:core-ktx:1.1.0` | `(FOREIGN)` | its POM only | `activity-ktx` 1.5.1 and `fragment-ktx` 1.3.6, which `preference` 1.2.1 asks for |
| `androidx.savedstate:savedstate-ktx:1.2.0` | a version of a raised library | its module file only | `activity-ktx` 1.5.1 |

Read from the module files in the local cache, without a Gradle run (`E/P-foreign.txt`). No other `androidx` module in the cache
asks for one of the three.

**So all three lie in the closure of the raise,** and they are what section 3.2 allows as `OTHER`: versions that lose against
a higher one, of which Gradle reads the metadata and takes no jar or AAR.

**Why the tool says foreign.** It knows a family by the groups that the increment's forecast names. P's forecast names nothing of
the group `androidx.core`, so each version of `core` gets that mark, whoever asks for it.

**Why it is a stop all the same.** Row D6 and section 3.2 name the mark `(FOREIGN)` itself as the stop, with no exception for a
component whose origin is found; section 3.7 is for the comparison of the records and does not speak of this list. `commit73`
does not look at the mark, so it would not have held the commit back. Nothing was adjusted, and the session ended there.

**Ruling 246 accepts the three components,** and P went on from its writer pass, which was not repeated. Its four conditions hold
for each of them, shown before the commit (`E/P-foreign.txt`, `ruling-246=good`): (a) asked for by `preference` 1.2.1 or by what
it brings; (b) one metadata file each, no jar and no AAR; (c) the three classpaths of P's gates hold `core` and `core-ktx` 1.9.0
and `savedstate-ktx` 1.2.1 in their place; (d) `equal` in `pub`.

## C — coroutines 1.7.3 to 1.11.0 (runs 14 to 22; AC-8)

**The edit** (`u edit C`): three lines of `app/build.gradle` (`core`, `android`, `test`), blob `4b59370f…`, as the plan states
(`E/C-beside.txt`).

| Step | Result | Evidence |
|---|---|---|
| Writer pass | `BUILD SUCCESSFUL in 3m 15s`, `exit=0`, no failed task. It held the unit tests, R8 and lint as well | `E/C-beside.txt`, `E/C-lint.txt` |
| Proof | configuration block unchanged, 0 entries removed or altered, 9 added; `vm-proof-exit=0`, `also-trust=0`. Ruling 243 (1): `proof good` | `E/C-vm-proof.txt`, `E/C-beside.txt` |
| Components | 1012 to 1018. Added 6, forecast 6, both 6; no `OTHER`, no `(FOREIGN)`; `missing=0`, `unread-new=0` | `E/C-vm-proof.txt`, `E/C-vm-added.txt` |
| Lint | no new issue, 51 filtered, as at I0 | `E/C-lint.txt` |
| Published checksums | `PUBLISHED files=9 equal=9 DIFFERENT=0 not-published=0 no-cached-file=0 not-asked=0`, last line `COMPLETE` | `E/C-published.txt` |
| `wm`, the enforced debug build | `exit=0`; 10 warnings, 9 kinds, 8 assignments; nothing new | `E/C-gradle-warnings.txt` |
| Gates | `BUILD SUCCESSFUL in 2m 46s`, `exit=0`; `files=121 tests=1220 failures=0 errors=0 skipped=2`; `ac23-exit=0`; 18 floors hold | `E/C-gates.txt`, `E/C-cases.txt`, `E/C-coverage.txt` |
| Compilers' warnings | 33 (2, 29, 2), none for `coroutineContext`; `ctx-exit=0`, `kwarn-exit=0`; none new | `E/C-warnings.txt` |

**Files: nine, where the plan's estimate said 14.** As at A, the writer recorded what a build asks for: the module files, the BOM's
POM and three jars.

**The three records against P** (`E/C-compare.txt`): `VERDICT as-forecast=38 not-forecast=0 stop=0 broken=0 parts=12/12`;
against I0 `broken=0 parts=12/12`. No line had to be judged by 3.7.

- **Manifests:** no difference, 119 elements. The invariants stand (`E/C-apk.txt`).
- **Classpaths (3.1):** `core`, `core-jvm`, `android` and `bom` 1.7.3 to 1.11.0, with `test` and `test-jvm` on the unit-test one.
  `kotlin-stdlib-common` is gone; `kotlin-stdlib-jdk7` and `-jdk8` go from 1.8.20 to 1.8.0. 89, 89 and 139 coordinates.
- **APK entries:** none new, none gone. In the release two service files have other short names, which R8 gives (3.4).
- **R8 (3.5):** the section `coroutines.pro` has the six forecast lines more, and three comment lines differ. 135 names kept, none
  of the app's names lost. 414 classes have another short name, which is chance and only counted.
- **Coverage:** no difference.

### The stop rule (F-1; AC-8 (c) and (d))

**The cancellation tests pass unmodified:** no file under `app/src` differs (`E/C-beside.txt`); each class of the list has its line
in `E/C-cases.txt`, `HungConnectionTest` (10) and `BackupsWaitTest` (30) among them. **No Kotlin warning names `coroutineContext` in
a worker** (`E/C-warnings.txt`). That the check can see one: on the logs of the three faults that ask the old way it finds one
each, "use withContext(...) inside doWork() instead" (`E/C-beside.txt`).

**The six mutations of U-067,** each one run of 57 tests, judged against the plan's 4.2 with the message (`E/mutations/M-….txt`; begin
and restore in `E/mutation-log.md`):

| Id | Failed, and at what | Result |
|---|---|---|
| M-1a, M-1b | `BackupWorkerLoopCancellationTest` … `cancelledAfterSecondAppend_stopsAtNextPass`: expected 2, was 3 | `cases=57 failed=1 skipped=0 matches`, both |
| M-2a, M-2b | `RestoreWorkerIntegrationTest` … `cancelledDuringSecondImport_stopsAtNextPass`: expected 2, was 4; … `_endsCancelledWithoutErrorLine`: null in place of a `CancellationException`; `RestoreWorkerRetryCapTest.cancelledRun_atAttempt4_endsCancelled`: `success` in place of `cancelled` | `cases=57 failed=3 skipped=0 matches`, both |
| M-3a, M-3b | `RestoreWorkerCheckpointTest` … `cancelledAfterThirdInsert_stopsAtNextPass`: expected 3, was 5; … `cancelledBeforeFirstPass_insertsNothing`: expected 0, was 5; … `cancelledAfterThirdInsert_endsCancelledWithoutErrorLine`: null in place of a `CancellationException` | `cases=57 failed=3 skipped=0 matches`, both |

Every fault was taken out in the same call (`restored … ok`, `git diff -- app/src/main has 0 lines`). As the plan says of M-1: it
proves the first check in the loop and says nothing of the second. No repeat, no row fired.

## L0 — the test of AC-9 and SC-1, no version change (runs 23 to 27; AC-9, AC-13)

Lifecycle is still 2.6.2. No dependency changes, so there is no writer pass and no `pub`; `gradle/verification-metadata.xml` is
HEAD's (`E/L0-beside.txt`).

- **New:** `app/src/test/java/com/zegoggles/smssync/activity/MainActivityFlowCollectionStopTest.kt`, two tests, written from the
  plan's F-1 by `u tests`, blob `bc4f459b…`.
- **SC-1 (ruling 240 (1)):** in `MainViewModelTest.kt` the BUG-005 test ends its ViewModel through the public `ViewModelProvider`
  and `ViewModelStore.clear()`, no more through the private `ViewModel.clear()`; its two assertions are unchanged, one is new (the
  store holds this ViewModel). Written by `u edit L0`, blob `9e641fd5…`. No other test file changes.

| Step | Result | Evidence |
|---|---|---|
| `wm` | `exit=0`; 10 warnings, 9 kinds, 8 assignments; nothing new | `E/L0-gradle-warnings.txt` |
| Gates | `BUILD SUCCESSFUL in 2m 54s`, `exit=0`; `files=122 tests=1222 failures=0 errors=0 skipped=2`; `ac23-exit=0`; 18 floors hold | `E/L0-gates.txt`, `E/L0-cases.txt`, `E/L0-coverage.txt` |
| Compilers' warnings | 33 (2, 29, 2), none for `coroutineContext`; `ctx-exit=0`, `kwarn-exit=0`; none new | `E/L0-warnings.txt` |
| **Fault M-L0:** the events block collects from `CREATED` on | `events_reachTheScreenOnlyWhileItIsStarted` fails at "(2) events that reached the screen until after it was stopped"; `cases=2 failed=1 skipped=0 matches` | `E/mutations/M-L0.txt` |
| **Fault M-VM:** the store is not cleared | the BUG-005 test fails, "expected to be false"; `cases=10 failed=1 skipped=0 matches` | `E/mutations/M-VM.txt` |
| Lint, online | no new issue, 51 filtered, as at I0 | `E/L0-lint.txt` |

**So both tests are seen passing and failing on Lifecycle 2.6.2, before it moves.** Both faults were taken out in the same call.

**The three records against C** (`E/L0-compare.txt`): `VERDICT as-forecast=5 not-forecast=0 stop=0 broken=0 parts=12/12`; against I0
`broken=0 parts=12/12`. No manifest, coordinate, APK entry, rule, kept name or short name differs. **Coverage** only rises: the
seven classes of `MainActivityFlowHelper` are run for the first time, 14 lines. The lines that collect the state are among them;
the test asserts nothing about them.

No repeat, no row fired.

## L — Lifecycle 2.6.2 to 2.11.1 (runs 28 to 30, and lint again; AC-10; stopped once by rows D7 and D6, ruling 247)

**The edit** (`u edit L`): two lines of `app/build.gradle`, blob `60cbfbfd…`, as the plan states. **By ruling 247 (1) one line of
production code goes as well:** `super.onCleared()` in `MainViewModel.kt`, blob now `f18c0070…`, `0 1` lines (`E/L-beside.txt`).

| Step | Result | Evidence |
|---|---|---|
| Writer pass (before the edit of `MainViewModel.kt`; stands by ruling 247 (3)) | `BUILD FAILED in 3m 21s`, `exit=1`; the only failed task is `:app:lintDebug`. The unit tests, R8, both assemblies and the floors in the same run passed | `E/L-beside.txt`, `E/L-writer-lint.txt` |
| Proof | configuration block unchanged, 0 entries removed or altered, 51 added; `vm-proof-exit=0`, `also-trust=0`. Ruling 243 (1): `proof good` | `E/L-vm-proof.txt`, `E/L-beside.txt` |
| Components | 1018 to 1048. Added 30, forecast 29, both 29; no `FORECAST-NOT-SEEN`; `missing=0`, `unread-new=0`. One `OTHER`, below | `E/L-vm-proof.txt`, `E/L-vm-added.txt` |
| **Lint after the edit** (`lint L L-r2`, online) | `exit=0`, **no new issue;** 50 filtered by the baseline (51 before), one entry unmatched | `E/L-lint.txt` |
| Published checksums | `PUBLISHED files=51 equal=51 DIFFERENT=0 not-published=0 no-cached-file=0 not-asked=0`, last line `COMPLETE` | `E/L-published.txt` |
| `wm`, the enforced debug build | `exit=0`; 10 warnings, 9 kinds, 8 assignments; nothing new | `E/L-gradle-warnings.txt` |
| Gates | `BUILD SUCCESSFUL in 2m 45s`, `exit=0`; `files=122 tests=1222 failures=0 errors=0 skipped=2`; `ac23-exit=0`; 18 floors hold | `E/L-gates.txt`, `E/L-cases.txt`, `E/L-coverage.txt` |
| Compilers' warnings | 33 (2, 29, 2), none for `coroutineContext`; `ctx-exit=0`, `kwarn-exit=0`; none new | `E/L-warnings.txt` |

### The three records against L0

`E/L-compare.txt`: `VERDICT as-forecast=167 not-forecast=46 stop=0 broken=0 parts=12/12`; against I0 `broken=0 parts=12/12`.

- **Manifests (3.3):** no difference, 119 elements. One row differs by number and none by name: the app's icon has another number.
  The invariants stand (`E/L-apk.txt`).
- **Classpaths (3.1):** nineteen versions move and ten coordinates are new on each of the three, all as forecast; 99, 99 and 149
  coordinates. **`androidx.core` comes to 1.13.1 through `savedstate-android` 1.4.0,** which asks for `core-ktx` 1.13.1, and that
  for `core` 1.13.1 (`E/L-beside.txt`).
- **APK entries (3.4):** the marker of `core-viewtree` and three licence files as forecast. The files under `res/`: below.
- **R8 (3.5):** 135 to 105 names kept, the 30 forecast ones gone, none of the app's names lost. The changed section and the two new
  ones are as forecast, line by line. Three more new sections: below. 408 classes have another short name, only counted.
- **Coverage:** `MainViewModel` 108/122 to 107/121, by the edit; below.

**The 46 lines that were not forecast, judged by 3.7** (`E/L-judged.txt`, `judged=all causes found`):

| Lines | What | Cause | Judgment |
|---|---|---|---|
| 42 | debug APK: `res/drawable-…/ic_call_….png` and `.xml`, six pictures in seven folders | files of `core` 1.13.1, which the raise brings. The plan forecast the same six pictures as one file each in `drawable/`; the library has them once for each screen density. The 45 new names in the APK are exactly the 45 that `core` 1.13.1 has and 1.9.0 has not | recorded, no stop |
| 1 | release APK: files under `res/` 438 to 483, where 447 were forecast | the same 45 files; their names are shortened there | recorded, no stop |
| 3 | R8: new sections of `collection-ktx`, `core-viewtree` and `savedstate-ktx` | libraries of the forecast. Each section is one comment line, "Intentionally empty proguard rules …", the same text as in the library, and no rule | recorded, no stop |

So the resource count for W is 483 and not the 447 of section 3.4.

**Two lines of the coverage comparison** (`coverage-not-accepted=2`): `TOTAL … MainViewModel 108/122 -> 107/121` and `LINE-GONE …
MainViewModel.kt:371`. **Cause: the line that ruling 247 took out.** With line 366 taken out of L0's report and the later lines moved
up by one, the reports of the file are the same, line by line. The package `activity` goes from 450/1037 to 449/1036, floor held.
In `mapping.txt` the section of `MainViewModel` is the same as well once that line is out and the later numbers are one lower
(short names and R8's comment lines left aside). Nothing else about `MainViewModel` differs.

### Rows D7 and D6, and ruling 247

**D7: the lint error `EmptySuperCall`** at `MainViewModel.kt:366`: "No need to call `super.onCleared`; the super method is defined
to be empty" (`E/L-writer-lint.txt`, `E/L-lint-cause.txt`). In 2.11.1 `ViewModel.onCleared()` carries `@EmptySuper`, in 2.6.2 it does
not; its body is empty in both, so the call did nothing. The plan's 3.6 had not foreseen it: it looked at the checks that the
library brings, not at lint's own checks that react to the library's annotations. The session stopped; ruling 247 (1) takes the
line out. No lint file is changed and nothing is suppressed.

**What ruling 239 (5) asks:** `ObsoleteLintCustomCheck` is gone, in both lint runs; its baseline entry is the unmatched one, listed
and left. The Lifecycle library's two checks, `RepeatOnLifecycleWrongUsage` and `UnsafeLifecycleWhenUsage`, report nothing.

**D6: `androidx.collection:collection-ktx:1.3.0`,** marked "a version of a raised library". The four conditions of ruling 246 (2), (a)
as widened by ruling 247 (2), hold (`E/L-foreign.txt`, `ruling-246=good`): (a) `collection-jvm` 1.4.2, which the file held before,
names it as a constraint, and `security-crypto` 1.1.0 still asks for `collection` 1.4.2; (b) one module file, no jar and no AAR;
(c) the three classpaths hold 1.5.0; (d) `equal` in `pub`.

**Must hold (AC-10, `E/L-beside.txt`).** (a) `MainActivityFlowCollectionStopTest` (2) and `MainViewModelTest` (10) pass; no test file
differs from HEAD. (b) The search finds `MainActivityFlowHelper.kt`, `MainViewModel.kt`, `OAuth2WebAuthFlowHelper.kt` and a comment in
`MainActivity.java`, and no observer.

## W — WorkManager and work-testing 2.9.1 to 2.12.0 (runs 31 to 44; AC-11, AC-12, AC-20, AC-24)

**Opening check** (`E/W-beside.txt`): `resume73 L` clean, `tools=ok`; CR-027 is `implemented` and committed (`5b386646`);
`old-limit-10 0 limit-11 1`.

### AC-24, first on 2.9.1 (run 31), then unmodified on 2.12.0

New: `app/src/test/java/com/zegoggles/smssync/service/RecordedWorkStateTest.kt`, three tests, written from the plan's F-2 by `u tests`,
blob `56d7025f…`; the same blob in both runs (`E/AC24-cancel-replace.txt`):

| Case | 2.9.1 | 2.12.0 |
|---|---|---|
| Probe: the foreground request of a manual backup runs through WorkManager's own code | `state RUNNING` | `state RUNNING` |
| (i) cancelled in its upload | `state at the cancel CANCELLED, after the run CANCELLED` | the same |
| (ii) replaced in its upload | `old entry gone, new entry SUCCEEDED, window lines 0` | the same |

Three tests, none failed, on both. No error line of the app was written, and the known window (an `IllegalStateException` during a
`REPLACE`) did not occur in these runs.

### The raise

**The edit** (`u edit W`): two version lines and two comments of `app/build.gradle`, blob `990bc839…`, as the plan states. The second
comment is corrected in both numbers it gives (ruling 239 (6)).

| Step | Result | Evidence |
|---|---|---|
| Writer pass | `BUILD SUCCESSFUL in 3m 12s`, `exit=0`, no failed task. It held the unit tests, R8 and lint as well | `E/W-beside.txt`, `E/W-writer-lint.txt` |
| Proof | configuration block unchanged, 0 entries removed or altered, 29 added; `vm-proof-exit=0`, `also-trust=0`. Ruling 243 (1): `proof good` | `E/W-vm-proof.txt`, `E/W-beside.txt` |
| Components | 1048 to 1065. Added 17, forecast 16, both 16; no `FORECAST-NOT-SEEN`; `missing=0`, `unread-new=0`. One `OTHER`, below | `E/W-vm-proof.txt`, `E/W-vm-added.txt` |
| Published checksums | `PUBLISHED files=29 equal=29 DIFFERENT=0 not-published=0 no-cached-file=0 not-asked=0`, last line `COMPLETE` | `E/W-published.txt` |
| `wm`, the enforced debug build | `exit=0`; 10 warnings, 9 kinds, 8 assignments; nothing new. The record serves W0 and W | `E/W-gradle-warnings.txt` |
| Gates, the manifest's comment untouched (W0) | `BUILD SUCCESSFUL in 2m 54s`, `exit=0`; `files=123 tests=1225 failures=0 errors=0 skipped=2`; `ac23-exit=0`; 18 floors hold | `E/W0-gates.txt`, `E/W0-cases.txt`, `E/W0-coverage.txt` |
| Compilers' warnings | 37 (4, 29, 4), none for `coroutineContext`; `ctx-exit=0`, `kwarn-exit=0`. New are the two of the plan's 3.6, in both variants: `MainViewModel.kt:206` and `:230`, "Elvis operator (?:) always returns the left operand of non-nullable type 'WorkInfo'". Debt; the code is not changed. No new javac line | `E/W0-warnings.txt` |

**The component outside the forecast: `androidx.core:core-ktx:1.12.0`,** marked "same group as a raised library". The four conditions
of ruling 246 (2) hold (`E/W-foreign.txt`, `ruling-246=good`): (a) `core` 1.12.0, a component of the forecast, names it as a
constraint; (b) one module file, no jar and no AAR; (c) the three classpaths hold 1.13.1; (d) `equal` in `pub`.

### The three records against L

`E/W0-compare.txt`: `VERDICT as-forecast=176 not-forecast=5 stop=0 broken=0 parts=12/12`; against I0 `broken=0 parts=12/12`.

- **Manifests (3.3):** 119 to 98 elements, debug and release, merged and packaged alike. Gone are the six components the plan names
  (`SystemAlarmService`, `ConstraintProxyUpdateReceiver`, the four `ConstraintProxy$…` receivers) with their filters, and the actions
  `TIME_SET` and `TIMEZONE_CHANGED` of `RescheduleReceiver`. They are WorkManager's own, which 2.12.0 no longer declares; no sentence
  of a contract rests on them (plan, 2.6). No permission and no provider differs. The invariants stand: `SystemForegroundService`
  with `dataSync`, no `InitializationProvider`, the exported `BACKUP` receiver (`E/W0-apk.txt`).
- **Classpaths (3.1):** as forecast, line by line; 102, 102 and 152 coordinates. **Coroutines stay at 1.11.0 and Lifecycle at 2.11.1**
  on all three (AC-11 (b), `E/W-beside.txt`).
- **APK entries (3.4):** the marker of `tracing-ktx` and the licence file of `room-common` are new, the marker of `room-ktx` is gone.
  483 files under `res/`, as at L (ruling 248 (4)). In the release two service files have other short names, which R8 gives.
- **R8 (3.5):** 105 to 96 names kept, the nine forecast ones gone, none of the app's names lost. The sections of `work-runtime`,
  `room-runtime` and `aapt_rules.txt` change as forecast. 430 classes have another short name, only counted.
- **Coverage:** no difference.

**The 5 lines that were not forecast, judged by 3.7** (`E/W-judged.txt`, `judged=all causes found`):

| Lines | What | Cause | Judgment |
|---|---|---|---|
| 2 | R8: new sections of `sqlite-android` and `sqlite-framework-android` | libraries of the forecast. Each section is one comment line, "Intentionally empty proguard rules …", the same text as in the library, and no rule | recorded, no stop |
| 3 | `FORECAST-NOT-SEEN`: three lines of a section `tracing` | the published AAR of `tracing` 1.2.0 holds no rules file, so there is no such section. 1.0.0 had none either | recorded, no stop |

### W.3: read in the artifact that the build has resolved (`E/W-library.txt`)

The AAR of `work-runtime` 2.12.0; its SHA-256 is the one in the verification file.

- **Its manifest declares `androidx.startup.InitializationProvider`** with `androidx.work.WorkManagerInitializer`. This backs the word
  "Verified" in the comment of `AndroidManifest.xml`.
- **AC-20:** the database has version 24, and it is built with `fallbackToDestructiveMigration`. The table below stands.

What the hand-overs ask to be read again in the new versions stands with its sources in the plan, 2.4 (coroutines), 2.5 (Lifecycle) and
2.6 (WorkManager). It was not read a second time here; the tests that rest on it ran three times on 2.12.0 (below).

### The stop rule (F-1; AC-11 (e))

**The cancellation tests pass unmodified:** no existing test file differs from HEAD (`E/W-beside.txt`). **No Kotlin warning names
`coroutineContext` in a worker;** the same check finds one on each of the three logs of the faults that ask the old way.

| Id | Expected to fail | Seen | Result |
|---|---|---|---|
| M-1a, M-1b | the one test of increment C | the same, with its message | `cases=57 failed=1 skipped=0 matches`, both |
| M-2a, M-2b | the three tests of increment C | the same, with their messages | `cases=57 failed=3 skipped=0 matches`, both |
| M-3a, M-3b | the three tests of increment C | the same, with their messages | `cases=57 failed=3 skipped=0 matches`, both |
| M-A31 (U-083; ruling 239 (7)) | the three tests of `AutoBackupOffOrderTest` | the same, each at its claim | `cases=3 failed=3 skipped=0 matches` |

Names and messages: `E/mutations/W-M-….txt`; begin and restore: `E/mutation-log.md`. **M-1b and its like, which take the check out, are
still caught, so 2.12.0's `setProgress` and `setForeground` do not hide a missing check in these tests.** Every fault was taken out in
the same call (`git diff -- app/src/main has 0 lines`).

**`W-again`, the 32 classes on library internals a second time** (hand-over of U-076, R-5): `cases=377 failed=0 skipped=0`
(`E/W-again.txt`).

### The comment, capture W-1, and lint

`u edit W-comment` changes one line of `AndroidManifest.xml` (`:219`; blob `20ca4246…`). Then `gates W`: `BUILD SUCCESSFUL in 2m 52s`,
`exit=0`; the same 1225 tests, 0 failed, 2 skipped; 18 floors hold (`E/W-gates.txt`, `E/W-cases.txt`, `E/W-coverage.txt`).

- **W-1 is identical to W-0 in all four manifests:** `exit=0` four times (`E/W-beside.txt`). So the edit stays.
- **W against W0** (`E/W-compare.txt`): `VERDICT as-forecast=5 not-forecast=0 stop=0 broken=0 parts=12/12`; nothing differs. Both APKs have
  the same SHA-256 in the two captures (`E/W0-apk.txt`, `E/W-apk.txt`).
- **Lint, online:** `exit=0`, no new issue, 50 filtered, one entry unmatched (`ObsoleteLintCustomCheck`), as at L (`E/W-lint.txt`).

No repeat, no row fired as a stop.

## End of the Story against `START` (`E/W-final.txt`, `E/AC23-tests.txt`)

- **AC-15:** 1220 tests at `START`, 1225 at the end (counted over the working tree before W's commit). Added, five:
  the two of `MainActivityFlowCollectionStopTest` (L0); `manualBackup_asksForTheForeground_andReachesItsUpload`,
  `cancelledInItsUpload_isRecordedAsCancelled` and `replacedInItsUpload_isGone_andTheNewRequestDoesTheRest` (W). Removed: none. Gradle
  reports the same total. Skipped 2 throughout, `@Ignore` 2 throughout.
- **AC-22:** changed outside this folder are `app/build.gradle` (12 lines), `k9mail-vendored/build.gradle` (1), one comment line of
  `AndroidManifest.xml`, the verification file (additions only), `MainViewModel.kt` (ruling 247), `MainViewModelTest.kt` (ruling 240) and
  the two new test files. The two lint files, the R8 rules, the wrapper, the root build files and the workflows: 0 lines. The commit
  of CR-027 lies between L and W; it is the orchestrator's.
- **AC-3:** three comment lines name a pre-release, no dependency. **AC-2:** each family stands at one version, the one re-resolved.
- **AC-14:** 995 components at `START`, 1065 at the end: 1, 2, 14, 6, 30 and 17 more.
- **AC-16, AC-18:** no line of a JaCoCo rule, of `-Werror` or of `-Xlint` differs. Coverage against I0 differs only where L0 and L say.
- **AC-17, against I0:** `so=0`, majors 61, 61, 52, `SwitchingProvider` 18 and 18 (the count that U-087 asked for at start and end); 520
  classes of the app and the mail library before and after, none gone and none new.

## Records Made Once

### AC-2: the versions re-resolved on 2026-12-26 (plan, section 1)

GM = Google Maven's version listing, MC = Maven Central's, RN = the library's page of release notes. Read by the planner;
this log carries the record, the developer did not ask the listings again.

| Coordinate | Today | Newest stable | Source | Newer, excluded | Target |
|---|---|---|---|---|---|
| `androidx.core:core-role` | 1.0.0-beta01 | 1.1.0 (2025-03-12) | GM; RN `core` | none | stands |
| `androidx.annotation:annotation` | 1.1.0 (app), 1.7.1 (vendored) | 1.11.0 (2026-09-23) | GM; RN `annotation` | none | stands |
| `androidx.preference:preference` | 1.1.0 | 1.2.1 (2023-07-26) | GM; RN `preference` | 1.3.0-rc01 | stands |
| `kotlinx-coroutines-core`, `-android`, `-test` | 1.7.3 | 1.11.0 | MC; GitHub release 1.11.0 | 1.12.0-rc01 | stands |
| `lifecycle-runtime-ktx`, `lifecycle-viewmodel-ktx` | 2.6.2 | 2.11.1 (2026-11-18) | GM; RN `lifecycle` | 2.12.0-rc01 | stands |
| `work-runtime-ktx`, `work-testing` | 2.9.1 | 2.12.0 (2026-09-23) | GM; RN `work` | none | stands |
| `androidx.security:security-crypto` | 1.1.0 | 1.1.0 (2025-07-30) | GM; RN `security` | none | unchanged |
| `junit:junit` | 4.13.2 | 4.13.2 (2021-02-13) | MC | none | unchanged |
| `com.beetstra.jutf7:jutf7` | 1.0.0 | 1.0.0, the only version | MC | none | unchanged |

**No target moved, so D1a decides nothing.** The three release candidates and Gradle 9.9.4 are follow-ups.

### AC-4: three libraries confirmed

- **`security-crypto` 1.1.0: unchanged.** The newest stable, and deprecated: "Deprecated all APIs in favour of existing
  platform APIs and direct use of Android Keystore" (entries 1.1.0-alpha07 and 1.1.0-beta01). Its replacement is the
  owner's open item PO-5 (PO-F) and is not begun here. `tink-android` 1.8.0 is not overridden.
- **`junit` 4.13.2: unchanged.** No newer release on this line since 2021.
- **`jutf7` 1.0.0: unchanged.** The only version published (CR-010).

### AC-20: going back (plan, section 2.7)

| Question | Answer |
|---|---|
| Version of WorkManager's database | 2.9.1: 20; 2.12.0: 24 |
| Can 2.9.1 open a database of version 24? | Yes, by emptying it (`fallbackToDestructiveMigration()`, which allows a downgrade) |
| What is lost | WorkManager's own entries only: what waits, retries, results. Not the app's settings, records or credentials |
| Who registers the backups again | the app, in `PackageReplacedReceiver`, if auto backup is on |

**Rollback cost of S4 on a device: none.** Read by the planner and run by the depth check outside the build, not on a
device. Confirmed at W in the artifact that the build resolves: version 24, and the fallback is there (`E/W-library.txt`).

### Shared threads (SC-4)

In WorkManager 2.12.0 the library's own tasks share `Dispatchers.Default` with the workers. On a device with two processor
cores two blocked runs can hold up a cancel (run by the depth check outside the build). No change here (ruling 240 (4));
CR-027 states it as a limit of the contract (Rule 9, limit (11)).

### Forced changes

1. **Test code, at L0:** SC-1's edit of the BUG-005 test in `MainViewModelTest.kt` (ruling 240 (1)).
2. **Production code, at L (AC-18, IC-1; ruling 247 (1)):** `app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt:366`,
   the call `super.onCleared()` is removed. Reason: Lifecycle 2.11.1 marks the empty method with `@EmptySuper`, and lint reports the
   call as an error. No code of the app calls `onCleared()`; it is an override that the library calls. No signature changes.

### Capabilities Inventory

This story replaces no code of the app: only version lines and comments change, and one call without effect goes
(forced changes). What must survive is
the story's section "Existing Behavior to Preserve", shown at each increment by the whole suite, the manifest invariants
and the R8 comparison.

### Integration Path

No new production code. The two new test classes, made at L0 and W, are run by `:app:testDebugUnitTest` (`E/W-cases.txt`).

### Contract Adherence

The story lists no `integration_contracts`; its one production change is the call named under the forced changes. The invariant of CNTR-MODERNIZATION-005 (the
exported `BACKUP` receiver) is the `bbr` figure in each `apk.txt`; the scheduler contract's tests run at every increment. That of
CNTR-MODERNIZATION-004, Rule 9 and its error handling for a cancelled and a replaced run, is now also seen in what WorkManager
records: `RecordedWorkStateTest.kt:94` (cancelled) and `:111` (replaced).

## Runtime Claims

None by this story at R, A and P: it adds no behaviour. That the app behaves as before is claimed only as far as the tests,
the build and the comparisons named here show it.

- **Claim:** on coroutines 1.11.0 a cancelled backup or restore still stops at the next pass of its loop.
- **Class:** crash/interrupt resilience
- **Probe design:** the existing tests of story U-067 cancel the run's job from inside the second append, import or third insert,
  the moment at which a real cancel arrives, and count what the run still does. The six mutations take the check away or make it
  ask the old way, and the tests have to fail. Not covered: Android's own stop, which is the device step.
- **Probe command + raw output:** `gates C`: `BackupWorkerLoopCancellationTest tests=2 failed=0`, `RestoreWorkerIntegrationTest
  tests=19 failed=0`, `RestoreWorkerCheckpointTest tests=20 failed=0` (`E/C-cases.txt`); `inj M-1a` to `inj M-3b`: `RESULT …
  matches` six times (`E/mutations/`).

- **Claim:** the main screen takes no event while it is stopped, and its collection ends with the screen (Lifecycle 2.6.2 at L0, 2.11.1 at L).
- **Class:** timing/expiry
- **Probe design:** the test moves a real `LifecycleRegistry` of a mocked `MainActivity` through its states and emits an event in
  each; events are not repeated for a new collector, so one that was emitted while nothing collected stays away. With the block
  set to collect from `CREATED` on, the test has to fail. Not covered: a real activity, which is the device step.
- **Probe command + raw output:** `gates L0` and `gates L`: `tests=1222 failures=0` each; the fault on 2.6.2 only: `inj M-L0`: `RESULT M-L0 cases=2 failed=1 skipped=0 matches`.

- **Claim:** on WorkManager 2.12.0 a cancelled backup or restore still stops at the next pass of its loop, and a missing check is still seen.
- **Class:** crash/interrupt resilience
- **Probe design:** the tests and mutations of increment C, on the raised library. Not covered: Android's own stop, which is the
  device step.
- **Probe command + raw output:** `gates W0` and `gates W`: `tests=1225 failures=0` each; `inj M-1a W-M-1a` to `inj M-3b W-M-3b`:
  `RESULT … matches` six times (`E/mutations/W-M-….txt`).

- **Claim:** WorkManager records a backup cancelled in its upload as `CANCELLED`, a replaced one is gone, the new request does the rest,
  and the app writes no error line (2.9.1 and 2.12.0).
- **Class:** concurrency/races
- **Probe design:** the real scheduler, WorkManager and worker, on threads of their own. The first transport stands still in
  `appendMessages` until the test opens it, so the cancel or the `REPLACE` always lands inside the upload. The replaced run is let go only
  after the new one has written that it waits. Not covered: Android's job scheduler, and a stop by the system (IC-7).
- **Probe command + raw output:** `AC24-291`, `gates W0`, `W-again` and `gates W`: three tests, 0 failed, each time; the states in
  `E/AC24-cancel-replace.txt`.

- **Claim:** the tests that rest on WorkManager's internals pass on 2.12.0 more than once (U-076, R-5).
- **Class:** concurrency/races
- **Probe design:** each of the 32 classes ran in three runs, twice in the whole suite and once by themselves. Three passes make a rare
  failure less likely and do not rule it out.
- **Probe command + raw output:** `W-again`: `RESULT suite cases=377 failed=0 skipped=0 matches`; `ac23-exit=0` at W0 and W.

## What Is Not Shown

- A network that Android blocks for the app now stops a running automatic backup, and it starts again later (plan, 2.6). No test
  covers it.
- No test asserts anything about the block of `MainActivityFlowHelper` that collects the state: the test of L0 runs its lines and
  asserts the events.
- The behaviour after Android's six-hour limit for a foreground service (CNTR-MODERNIZATION-004, Rule 9, limit (10)).
- WorkManager's move of an existing database and of its jobs on a device (IC-6 to IC-8, section 9).
- A device with two processor cores.
- The shrunk release build was never started on a device, and the new versions were not checked against a live list of known
  vulnerabilities (ruling 245 (3)).
- Every device step: it is the orchestrator's, after the reviews. The preference screens on 1.2.1 (IC-4) are among them.

## Repeats and Rows That Fired

| Step | Repeat | Row | Result |
|---|---|---|---|
| I0, run 1 | run 3, under the name `I0-r2`, by Amendment A3 | D13 | Stop: `ctx=BLIND` in place of `ctx-exit=0`; cured by the amendment |
| P, run 11 | none | D6 | Stop: `(FOREIGN)` for `core` 1.6.0 and `core-ktx` 1.1.0; accepted by ruling 246 |
| L, run 28 | lint only, as `L-r2`, after the edit of ruling 247 (1) | D7 | Stop: the new lint error `EmptySuperCall`, caused by the raise; cured by ruling 247 |
| L, run 28 | none | D6 | `collection-ktx` 1.3.0: condition (a) of ruling 246 (2) did not hold as written; accepted by ruling 247 (2) |

Session 3 had no repeat and no stop. Two rows were asked and gave none: D6 for `core-ktx` 1.12.0 (rulings 246 (2) and 247 (2)) and
D8 for the five lines of W (recorded by 3.7).

## Follow-Ups (nothing of it is built here)

- **Comments that name WorkManager 2.9.1** in five files of the app and its tests (`E/W-beside.txt`, last block); two of them name 2.12.0
  beside it. AC-22 allows none of these edits. The one in `WorkManagerScheduler.kt:359` still holds for 2.12.0: a failed enqueue only fails the operation (read in
  `EnqueueRunnable.kt` and `Operation.kt` of its sources).
- **Two Kotlin warnings,** `MainViewModel.kt:206` and `:230`: `?: return@collect` can go, because the list's elements are no longer nullable.
- The unmatched entry `ObsoleteLintCustomCheck` in `app/lint-baseline.xml` (BUG-039).
- The release candidates and Gradle 9.9.4 (AC-2), and the hand-overs that ruling 245 (2) sends to BUG-039.

## Commits

| Increment | Commit | Files outside this folder |
|---|---|---|
| R | `c1e9ec6a630a2ffa21a0aa81226599955b2e6133` | `app/build.gradle`, `gradle/verification-metadata.xml` |
| A | `b49d5f6744dfd5c628b3533007938f335d4109fc` | `app/build.gradle`, `k9mail-vendored/build.gradle`, `gradle/verification-metadata.xml` |
| P | `3dbf0fdb70d43a351beafd9c2e4189ea4bd70069` | `app/build.gradle`, `gradle/verification-metadata.xml` |
| C | `10ceff70f247495a4762af7df74b789c9ffda735` | `app/build.gradle`, `gradle/verification-metadata.xml` |
| L0 | `f5f84e67594bfd7b140d82ab7b3ac9a7a198b8ef` | the two test files `activity/MainActivityFlowCollectionStopTest.kt` and `activity/MainViewModelTest.kt` |
| L | `58e6df6c1783d06e5b26056c5b410c9cf979c87b` | `app/build.gradle`, `app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt`, `gradle/verification-metadata.xml` |
| W | `eb9c3eda` (filled in by the orchestrator at the close; `evidence/W-final.txt` was made before this commit) | `app/build.gradle`, `app/src/main/AndroidManifest.xml`, `gradle/verification-metadata.xml`, `app/src/test/java/com/zegoggles/smssync/service/RecordedWorkStateTest.kt` |

## Phase Completion Report
---
story_id: "U-073"
phase: "implementation"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-073/implementation-log.md"
story_status: "in-progress"
current_build_phase: "code-review"
files_changed:
  - "app/build.gradle"
  - "app/src/main/AndroidManifest.xml"
  - "app/src/main/java/com/zegoggles/smssync/activity/MainViewModel.kt"
  - "app/src/test/java/com/zegoggles/smssync/activity/MainActivityFlowCollectionStopTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/activity/MainViewModelTest.kt"
  - "app/src/test/java/com/zegoggles/smssync/service/RecordedWorkStateTest.kt"
  - "gradle/verification-metadata.xml"
  - "k9mail-vendored/build.gradle"
  - "sdlc/artifacts/build/sprints/sprint-025/U-073/evidence/"
  - "sdlc/artifacts/build/sprints/sprint-025/U-073/implementation-log.md"
tests_run: 1225
tests_passed: 1223
errors: []
---
