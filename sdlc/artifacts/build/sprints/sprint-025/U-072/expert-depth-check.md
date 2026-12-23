---
artifact_type: gate-result
gate: expert-depth-check
gate_id: "expert-depth-check"
checkpoint: plan-gate
pipeline: story-build
story_id: "U-072"
artifact_under_review: sdlc/artifacts/build/sprints/sprint-025/U-072/plan.md
artifact_reviewed: sdlc/artifacts/build/sprints/sprint-025/U-072/plan.md
producing_agent: amp/agents/solution-architect
verdict: PASS
verdict_detail: "PASS WITH RECOMMENDATIONS"
severity: warning
agent: "Solution Architect"
reviewer_agent: amp/agents/solution-architect
reviewer_mode: separate_instance
iteration: 2
amendment_reviewed: "A1 (2026-12-23)"
timestamp: "2026-12-23T08:56:13Z"
produced_at: 2026-12-23T08:56:13Z
base_commit: "abddef522ec8ac4337e6485c4561548dc291ffee"
findings_must: 0
findings_should: 2
findings_could: 4
recommendations_count: 2
criterion_results:
  - criterion: "Pattern grounding"
    verdict: satisfied
    deficit_present: false
  - criterion: "Anti-pattern recognition"
    verdict: satisfied
    deficit_present: false
  - criterion: "Trade-off articulation"
    verdict: satisfied
    deficit_present: false
  - criterion: "Citation depth"
    verdict: satisfied
    deficit_present: false
  - criterion: "NFR and quality-attribute coverage"
    verdict: satisfied
    deficit_present: false
  - criterion: "Tooling evidence"
    verdict: satisfied_with_recommendation
    deficit_present: false
  - criterion: "Sequencing rigor"
    verdict: satisfied
    deficit_present: false
  - criterion: "Anti-AI-slop check"
    verdict: satisfied_with_recommendation
    deficit_present: false
---

# Gate Report: expert-depth-check — U-072

## Verdict after Amendment A1: PASS WITH RECOMMENDATIONS (no "must", two "should", four "could")

Delta re-check of Amendment A1. The five "should" and six "could" of the first round are taken; one of them, the diagnosis of a changed dex file, has a gap in its third outcome. The first report stands below, unchanged.

### Should

**Y-1 The third dex outcome says more than the tool can see.** `dexwhy` calls "no new reference, no changed instruction" *layout only*. I ran the plan's `code` mode with the real `dexdump` of Build Tools 36.0.0 on small dex files that differ in one thing each:

| Difference between the two files | References | Instructions | Outcome by the plan |
|----------------------------------|------------|--------------|---------------------|
| value of a `static final int` field, 35 and 37 | equal | equal | "layout only": **wrong** |
| last value of an array constant | equal | equal | "layout only": **wrong** |
| one more interface on a class | new class listed | equal | new reference: right |
| one more annotation | new class listed | equal | new reference: right |
| another case value in a `switch`, code reordered | equal | changed | changed code: right |

Causes: the mode reads name, type and access of a field but not the `value` line; and `dexdump` cuts long array and switch data off with "...". An interface or superclass that is already referenced elsewhere would be missed in the same way, because the mode does not read those lines.
A folded constant is one of the effects a compile-level raise can have, so this is the wrong place for a false reassurance. It is not a "must": every outcome stops, and no platform constant changed value between 35 and 37 (first report, section 2).
*Do:* (a) read the `value`, `Superclass`, `Interfaces` and class access lines as well; (b) rename the third outcome to "cause not found by the tool", treat it as unexplained, and never record it as "layout only".

**Y-2 The hand-over to U-073 leaves one text behind.** When U-073 sets the two checks to `informational` and removes their entries, `code-location.md:82` becomes false ("one baselined finding names the newest release"). *Do:* add to the text in A1.4: "and correct `code-location.md:82`".

### Could

| Id | Point |
|----|-------|
| Y-3 | Self-test row 9 is right for one of lint's two path comparisons only; see "The cut". Correct the sentence, so that nobody concludes that another machine turns lint red |
| Y-4 | For the first dex outcome, say what lets the orchestrator accept a new reference: its level in the platform's `api-versions.xml` is 24 or lower, or the call is behind a version check. This turns the last judgement into a lookup |
| Y-5 | For the lint cure, the first lint run in U-073 should show that both ids appear as informational and that the exit code is 0. The text says "one lint run confirms it"; name what to look for |
| Y-6 | The wording points of R-3 in the contract report |

## What was judged

### The three outcomes for a changed dex file

- **Who judges:** the developer never does. He runs one function, names the outcome and stops; the orchestrator decides. No outcome is left to him without a rule.
- **New outside reference:** sound. **Changed code with equal references:** sound; the method names and up to six differing lines on each side are enough to find the source. **Neither:** see Y-1.

### The probe's figures

I ran the `levels` mode on U-071's committed case list and today's test sources: 610 default, 252 pinned, 19 without an Android level, none unknown. This is better than my first count (620, 242, 19), which put pins on single methods with the default level. The rule that the log speaks only of the cases that ran at SDK 37
is right, and so is the record for a probe that did not run. Out-of-memory cases are "not measured" (D25).

### The lint account

Rigorous. A finding exchanged for another of the same id now shows as `NEW` and `GONE`; every added entry is marked; a changed entry shows old and new values and the source line. I looked for a way past the weakest match (same id and file, other text): it would use up a stale entry,
and then the number of removed entries no longer equals lint's own "not found" count, which stops. The `NewApi` control in the scratch copy is worth its one run.

### The cut for a transform path (ruling 161)

**Sound, and it does what is intended.** I ran lint's own comparison code (`LintBaseline` in `lint-api-32.5.2.jar`) on a finding in the Lifecycle library's `lint.jar`. Lint compares twice: by path ending, and, for paths inside the Gradle caches, part by part with **one** differing part allowed.

| Entry in the baseline | Uncut entry matches | Cut entry matches |
|-----------------------|---------------------|-------------------|
| same Gradle, same folder | yes | yes |
| same Gradle, other transform folder (another machine, new inputs) | **yes**, one part differs | yes |
| other Gradle version, same folder | yes | yes |
| other Gradle version and other folder | **no**, two parts differ | yes |
| other version of the library | no | no, as it should be |

So the uncut entry survives another machine but can break at a Gradle upgrade; the cut entry survives both. Two limits: a later `updateLintBaseline` writes the long path again, so the cut must be repeated then; and lint's own run at S3-I2 step 6 remains the proof, as the plan says.
The entry leaves with U-073's Lifecycle raise, so the matter is short-lived.

### The hand-over texts

- **U-073, lint cure:** correct. The plugin's lint block accepts `informational` with several names (established: `LintImpl` in `gradle-9.5.2.jar`). See Y-2 and Y-5.
- **Hosted CI:** complete and honest about being untested; the comparison with the published checksum is a good addition.
- **`k9mail-vendored/build.gradle` line 20:** right to hand over, since AC-12 forbids the edit. "Whoever next edits" is a weak owner, but the module is deleted in Part B.

### My six "could"

All taken: the second safeguard and the unread artifacts (F10), the `NewApi` control, lint's own network contact (4.5), out-of-memory cases, the new deprecations (F21).

### Too much or left out

18 runs are proportionate: the two added ones prove the workflow's second command and that `NewApi` can be found. Nothing needs to be removed. Left out: Y-1 and Y-2.

### Not verified in this round

- No Gradle, lint task, R8, Robolectric or network. Lint's comparison ran on its classes, not in a lint run.
- Which path form lint will write, and whether `informational` escapes `warningsAsErrors`.
- The single download address of the probe; the plan review and the planner tested it with Robolectric's own class.
- The dex tests used small made-up classes, not the app.

## Phase Completion Report (after Amendment A1)
---
story_id: "U-072"
phase: "plan-gate/expert-depth-check"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-072/expert-depth-check.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
notes: "Pass with recommendations: no must; two should (the 'layout only' dex outcome misses changed constants and array data; U-073's hand-over must name code-location.md:82); four could."
---

---

# First report (iteration 1, before Amendment A1)

# Gate Report: expert-depth-check — U-072

## Verdict: PASS WITH RECOMMENDATIONS (no "must", five "should", six "could")

The plan has the right centre: if every entry of both APKs except the manifest is byte-equal, a compile-level raise has done nothing. My own comparison of the two platform jars supports its prediction.
The recommendations concern what happens when an entry is *not* equal, three gaps in the lint account, and what the probe's figures count. "Established" below names its source; the rest is marked as general knowledge or inference.

## 1. Findings

### Should

**X-1 A changed dex file is diagnosed by its references only, and that can come out empty.** D8 compares the outside references of the two APKs. If the instructions changed but the set of references did not (another
overload already in use, a null check added because a type's nullability changed, a different order), the difference is empty and the developer is left with "changed, reason unknown".
*Do:* add a second step to D8: `dexdump -d` from `build-tools/36.0.0` (installed) on both dex files, offsets removed, compared with `git diff --no-index`, and the list of changed methods into the log. Then use three classes: new outside reference (stop, danger);
changed instructions with equal references (stop, the orchestrator reads the methods); equal instructions with another file layout (explained by the tool). No Gradle run is needed.

**X-2 A new lint finding can hide behind an old one of the same id.** `lintcmp I0 I2-pre` compares counts per id. If one `UnusedResources` goes and another comes, the line reads `same`, and the account marks only ids as `ONLY AT 37`. The new entry is listed, but nothing says it is new.
*Do:* keep S3-I0's XML report as well (one `cp`; only S3-I2 does it now) and compare the two reports finding by finding on id, file and message. Every finding only in the second report is then named "new at 37". This makes the account rigorous. AC-6 (a) asks for ids only, so this goes beyond the criterion.

**X-3 The baseline entry for `ObsoleteLintCustomCheck` may carry a path that lasts only until the next Gradle upgrade.** The finding is located in a library's `lint.jar` under Gradle's transform folder. That folder's path contains the Gradle version and a hash
(form established from `I14-configuration.txt`: `caches/9.9.2/transforms/<hash>/transformed/…`). Lint knows the variable `GRADLE_USER_HOME` (established: string in `LintBaseline` and `LintClient`, `lint-api-32.5.2.jar`). If it writes that variable, `scan.py` and the `machine path` check
both pass, so D20 does not fire. The plan's self-test 9 shows that another transform folder does not match. So the next wrapper raise, and perhaps a Linux runner, turns lint red. Which form lint writes is not established.
*Do:* let D20 fire on any entry whose path contains `transforms/`, not only on a machine path. Ruling 159 covers the cut only for a machine path, so the orchestrator's word is needed. Otherwise record the limit beside Scope Concern 3. The entry goes when U-073 raises Lifecycle.

**X-4 The probe's totals will look better than they are.** The changed default reaches only tests without a pinned level. Of today's 881 cases, 242 are in classes pinned to 24, 29 or 35, and 19 run without Robolectric; 620 are in the remaining classes, a few of them pinned on single methods
(counted from `I14-cases.txt` and the test sources). "n of 881 pass at 37" would be wrong by about 260 cases. `probe_ev` marks `PINNED` for failures only.
*Do:* report passed and failed for the default-level cases apart from the pinned ones. Part B decides on this figure.

**X-5 The cure for the red lint after each plugin release should be handed to a named story in exact form.** See section 4. The plan leaves it to "a later story".

### Could

| Id | Finding |
|----|---------|
| X-6 | F10 rests on "R8 should drop it". There is a second safeguard: the plugin's own default rules contain `-dontwarn androidx.**` (`I14-configuration.txt:66`), and the only classes that refer to the removed ones are in `androidx`. Add it to F10 |
| X-7 | `app/lint.xml` ignores `LintError` and `InlinedApi`. If a detector fails at 37, lint says nothing. The most likely such failure is excluded (section 4). A positive control would close the rest: in a scratch copy, one unguarded call to an API newer than 24 must be reported as `NewApi`. One run; the inject copy of S3-I1 can carry it |
| X-8 | F9 and F10 can be stated more firmly: no release artifact refers to any removed *member* either, and the six artifacts without a file are named in section 2 |
| X-9 | Every lint run after a `clean` can contact Google's Maven index, outside Gradle's dependency verification. The probe is not the only such contact. One sentence in 4.5 |
| X-10 | An out-of-memory failure in the probe would be counted as a failing test. The jar for 37 is probably larger than the 207 MB one for 35, with four processes. Give `OutOfMemoryError` a pattern line in `probe_ev`, meaning "not measured" |
| X-11 | `Thread.getId()` and three `Locale` constructors are newly deprecated at 37. This is no javac error (`-Xlint:deprecation` is off) and at most a Kotlin warning. A search of the app's sources for the usual spellings found no use |

## 2. What the raise changes, checked against the two platform jars

I compared `android.jar` of `platforms/android-35` and `platforms/android-37.0` class by class: members, constants, deprecation, generic signatures, nullability annotations, supertypes, flags.

| Question | Result | Meaning |
|----------|--------|---------|
| Class-file version | 52 in both; also in `core-for-system-modules.jar` | no compiler obstacle |
| Classes | 5,981 to 6,440; four gone, all `FingerprintManager` | F9 confirmed |
| `forRemoval` | 0 and 0 | F8 confirmed |
| Constants with a new value | none (three not-a-number values only) | nothing is folded differently |
| Changed nullability | 72 members; two share member and class names with the Kotlin sources (`TextUtils.equals`, a `MediaMetadata` method). Both only gain "nullable" on parameters | no new Kotlin error or null check expected |
| Changed generic signature of a member | none named in the sources | no new `[unchecked]` expected |
| New methods that could capture a call | matches by name are unrelated classes, new overloads with other parameter types, or static methods; none on `List`, `Collection` or `Map` | F11 confirmed. By name, not by binding |
| Supertypes | mostly the order of interfaces; `ExecutorService` gains `AutoCloseable` | could matter for a call to `close`; the dex comparison shows it |

**Libraries.** I searched every class of the release artifacts that have a file in the Gradle cache. Only `FingerprintManagerCompat` and two nested classes of `androidx.core` 1.9.0 refer to a removed class; none refers to a removed member. Without a file are `annotation`, `appcompat-resources`, `collection`, `kotlin-stdlib-common`,
`kotlinx-coroutines-bom` and `kotlinx-coroutines-core`. Most of these only point to another artifact; `appcompat-resources` 1.1.0 does not, and was not checked.

**A missing library class.** javac and Kotlin do not read the bodies of library classes, so they do not notice. The debug build converts the class as it is. R8 reports a missing class only for code it keeps, and `-dontwarn` can silence it. This is general knowledge. A release build that fails would stop at D9, which is right.

**The rest (general knowledge unless noted).** The app declares no core-library desugaring, so no such API surface changes (established: `app/build.gradle`). A library's `minCompileSdk` sets a lower bound, so raising the level cannot violate it. Resource ids of the platform are stable; the plan linked two small
APKs with the real `aapt2` and found only the four manifest values. **I expect the prediction of equal dex files, resources and R8 output to hold.** The likeliest exception is R8 keeping a name that the new platform also uses, which D9 foresees.

## 3. Is checksum equality the right proof?

Yes. It is stronger than any list of suspected causes, and the plan showed that both APKs are reproducible (F16). It proves "same program", not "same behaviour of the platform towards the program". What remains is whether Android treats an app differently by the four manifest values.
I know of no behaviour of Android 11 to 16 that depends on them. The platform records the compile level and shows it in diagnostics, while its compatibility switches follow the target level. I am quite sure for 11 to 16 and less so for 17; neither was checked in platform sources. IC-3 on API 36 is a cheap look at this.

If the check fails for one entry the plan stops, which is right; X-1 improves the analysis. A false stop caused by the commit id inside the release APK is W-2 of the contract report.

## 4. Lint

**Rigour.** Good: the old baseline is run first; added entries must equal reported findings, removed ones must equal lint's own "not found" count; the three categories are searched before and after. With X-2 a new problem at 37 cannot be baselined without being named. "Named" still depends on someone reading it (W-6 of the contract report).

**Is `NewApi` blind at 37?** This would have been a "must": the new platform's `api-versions.xml` has format version 4, where 35 has version 3, and a version lint cannot read would end in a message that `app/lint.xml` may silence. It is not the case.
`ApiParser` in `lint-checks-32.5.2.jar` has `MAX_SUPPORTED_VERSION = 4`, and running that parser on the installed file succeeded.

**Red at the next plugin release.** Accepting it here is defensible: the story forbids a suppression, and the finding is harmless. Two facts to add:
- Under Gradle this check takes the newest version from Google's Maven index only, not from the local Gradle cache (`GradleDetector`: the cache lookup is skipped when the client is Gradle). So this machine and the CI should agree on the same day. AGP 9.5.3 is already in this machine's cache, so the entry will probably name it.
- An entry that no longer matches does not turn lint red by itself; `LintBaselineFixed` stays a hint although `warningsAsErrors` is on (`I12-lint-ids.txt`). Only the new text does.

**Cheapest sound cure (X-5):** `informational 'AndroidGradlePluginVersion', 'GradleDependency'` in the `lint { }` block, in story U-073, which edits that file anyway, with their baseline entries removed. `warningsAsErrors` raises warnings, not informational findings (inferred from the hints above; one lint run confirms it).
The newer version stays visible in the report and nothing turns red. `disable` would hide it.

## 5. The probe at SDK 37

- **It can tell** which default-level tests fail when `SDK_INT` is 37 on this JDK, and whether the JVM flag is needed. **It cannot tell** how the app behaves on Android 17, nor anything about target level 37.
- **Range and jar:** Robolectric 4.18.1 has SDK 37 as build 16653203 (established: `DefaultSdkProvider` in the resolved jar), and the jar is not in the local Maven folder. The download is outside Gradle's verification; the plan says so and hands it to the security review.
- **The flag question is real.** The research record quotes both Robolectric's general advice on `--add-opens` and Thunderbird's use of exactly this flag for SDK 37. Running without it first and repeating only on a matching error is the right design.
- **Meanings fixed in advance:** complete, with X-4 and X-10 added.

## 6. Dependency verification

"File unchanged" is very likely. The compile level selects a platform folder; plugin, lint, `aapt2` and R8 versions follow the plugin version, which does not change. The API database comes with the platform. Even design D5's guess of "lint models for compileSdk 37" has no basis I could find. D13 covers the other case without a forced refresh.

## 7. Hosted CI

**The inference is right.** `Aapt2FromMaven` in `gradle-9.5.2.jar` builds the dependency `com.android.tools.build:aapt2` with a classifier chosen from the operating system: `windows`, `osx`, `linux` or `linux_arm64` (established from its byte code). The verification file has only the `-windows.jar`. A Linux runner would stop there.

**Nothing else is missing by name:** a search of the verification file for operating-system and architecture names finds only the three `aapt2` files. No protobuf compiler or Kotlin/Native compiler is listed; `kotlin-native-utils` is an ordinary jar. Metadata files that only a cold cache reads are I14b's subject.

**What the owner should do before the first hosted run:** let Gradle's writer add the one file. The plugin has an option for the classifier, `android.aapt2Platform` (established: `StringOption`).
1. In a scratch copy, run the writer (`--write-verification-metadata sha256 --continue`) with `-Pandroid.aapt2Platform=linux` on a task that needs `aapt2`. The task itself will fail on Windows, because the program is a Linux one; the file is still resolved and recorded.
2. Accept the result only if exactly one artifact is added, `aapt2-9.5.2-16666295-linux.jar`, and carry it over as its own commit.

No forced refresh is needed and one file is downloaded. That the writer records it despite the failing task is inferred, not tested. The alternative is the same writer run on a Linux machine. A checksum typed by hand is not allowed (REQ-015 AC-11).
It must be repeated at each plugin raise. The first run may also meet the Windows-only selector setting in `gradle.properties`, whose own comment says that a full Linux build is not verified.

## 8. Too much, too little

- **16 runs in three sessions are justified.** Five gates are the story's own demand (AC-10 (a)), four lint runs are the minimum for a refresh that is accounted for, and the parity run and the probe are criteria. The gates at S3-I2 and S3-I3 prove least, since a baseline and a comment cannot change an APK, but dropping them needs a change of AC-10.
- **The two new tools are proportionate.** `refs` is the only specialised one, and X-1 makes it useful in the case it was written for.
- **Nothing else is over-built.** Missing: X-1 to X-5.

## 9. The eight depth criteria

The verdict follows the scale set for this gate run (FAIL only when a "must" is open). It also meets the registry's rule of at most two criteria with a recommendation.

| Criterion | Verdict | Evidence, and recommendation where one is made |
|-----------|---------|------------------------------------------------|
| 1 Pattern grounding | satisfied | A build-level change with no architectural choice; its integration points are named in section 15 |
| 2 Anti-pattern recognition | satisfied | Checks that pass blindly are named and countered (4.2, R8, self-test); suppression is excluded |
| 3 Trade-off articulation | satisfied | 4.7 gives taken and declined options with reasons; Scope Concern 3 states what is given up |
| 4 Citation depth | satisfied | Facts cite class, jar, file and line; no book is cited and none is needed |
| 5 Quality attributes | satisfied | All eight in section 17, each with a finding |
| 6 Tooling evidence | satisfied with recommendation | Self-test with pass and stop cases; X-1 and X-2 close two gaps in the tools |
| 7 Sequencing rigor | satisfied | Order, "must hold", sessions and resume are explicit; no parallel work, as design D2 says |
| 8 Generic content | satisfied with recommendation | Specific throughout; X-4 and X-5 are the two places where a figure or a hand-over is looser than the rest |

## 10. Not verified

- No Gradle, lint, R8, Robolectric or test run; `app/build` was not read. Byte equality, the lint ids at 37 and the probe's result stay predictions.
- The jar comparison matches app usage by name, not by resolved call.
- R8's treatment of missing classes and Android's treatment of the compile level are general knowledge.
- Which path form lint writes for a finding in a `lint.jar`.
- The writer procedure of section 7.
- No vendor page was read; the research record of 2026-11-21 is the source for published statements.

## Phase Completion Report
---
story_id: "U-072"
phase: "plan-gate/expert-depth-check"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-072/expert-depth-check.md"
story_status: "in-progress"
current_build_phase: "plan-gate"
errors: []
notes: "Pass with recommendations: no must, five should (dex diagnosis, lint comparison per finding, transform path in the baseline, probe denominators, lint cure handed to U-073), six could."
---
