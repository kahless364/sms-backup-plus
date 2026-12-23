---
artifact_type: plan
story_id: "U-072"
gate_id: "planning"
checkpoint: "planning"
verdict: "PASS"
agent: "Solution Architect"
timestamp: "2026-12-23T08:48:55Z"
iteration: 1
amendment: "A1"   # after the plan gates, 2026-12-23
base_commit: "abddef52"   # plus U-071's comment fix of app/build.gradle (its Amendment A10); the start commit is read at S3-I0
contracts_verified:
  - CNTR-MODERNIZATION-005
risks_identified: 11
---

# Implementation Plan: U-072 — compileSdkVersion 35 to 37 (Build Only)

Story: `sdlc/artifacts/build/sprints/sprint-025/U-072-compilesdk-37.md` (story S3 of DES-MODERNIZATION-014). Method and tools:
`sdlc/artifacts/build/sprints/sprint-025/U-071/plan.md` (called "the U-071 plan").

## 1. Overview

One build line changes (`compileSdkVersion 35` to `37`), then the lint baseline, one test-configuration comment, three document lines and
one CI step. `targetSdkVersion` stays 35. No production source, no test, no dependency changes. The work is in the proof: that the app
that comes out is the same app.

| Increment | Changes | Proves | Commit |
|-----------|---------|--------|--------|
| **S3-I0** | nothing | the state before: gates, count, coverage, manifests, both APKs entry by entry, R8, lint, compiler warnings | none |
| **S3-I1** | `app/build.gradle`, one line | it compiles at 37 without a new warning; the APKs differ in the manifest's four compile-level values only | yes |
| **S3-I2** | `app/lint-baseline.xml`, by AGP's task | lint is green; every entry that came or went is accounted for; none is in the three forbidden categories | yes |
| **S3-I3** | `robolectric.properties` (comment), `code-location.md` (two lines), `DEVELOPMENT.md` (one line) | the texts are true; what the suite does on Android 17 is measured in a copy | yes |
| **S3-I4** | `.github/workflows/ci.yml`, one step | the file parses; both CI commands pass locally from a clean tree; final checks | yes |

**18 Gradle runs in three sessions**, up to 8 more under named conditions (section 9). Four local commits.

**Planned against** HEAD `abddef52` with U-071's comment fix of `app/build.gradle` applied on top. U-071 still makes commits before this story starts; how many, and what they do to
test comments, evidence and the verification file, is read at S3-I0 and typed nowhere. Fixed in advance are only the six "before" blobs of section 5. `<start>` is `HEAD` when S3-I0 runs, after U-071 is closed. Test count, verification counts, coverage and lint figures are
measured at S3-I0; figures below that come from U-071 are marked as orientation and are no condition.

## Amendment A1 (after the plan gates, 2026-12-23)

Plan review: FAIL, six blockers. Contract verification: FAIL, two blockers (the same as the first two), seven warnings. Depth check: pass, five "should", six "could". Ruling 159 answers
the scope concerns, ruling 161 the transform paths. The sections below are corrected in place; the design, the increments and the other edits stand.

### A1.1 Finding, change, place

| Finding | Change | Where |
|---------|--------|-------|
| **B-1** start state overtaken | E1's two blobs stand on U-071's comment fix. U-071's commits, the test count, the `@Config` lines and the verification counts are read at S3-I0, not typed. Another "before" blob: stop | 1, F19, E1, S3-I0 step 3, D1, D2 |
| **B-2**, ruling 159 (4) `code-location.md:82` | Added to E3b with a text that stays true at the next plugin release | 1, E3b, S3-I3 steps 7, 9, "Must hold", 13, 14, 18 |
| **B-3** second download host | One address in the copy: Maven Central under the name Gradle uses. A refusal is then in the test report; a trace of the second host stops. Host, the four files and what the record says are stated; the size cannot be established | F15, F20, 4.4, `probe_setup`, `probe_ev`, S3-I3 steps 2 to 4, D22 |
| **B-4** "not run" not committable | `probe_rec` writes both evidence files in every case; the first line is `result=run` or `result=not-run reason=…` | 4.4, S3-I3 step 6, D22, D23, D36 |
| **B-5** silent changes in the baseline | The account has unchanged, changed, removed, added, each by id and place; a changed entry shows old and new value of every attribute and the source at the new line. The `ExportedReceiver` entry passes by rule only | 4.3, `check72.py baseline`, S3-I2 step 4, D18 |
| **B-6** gaps of the fingerprint | All build outputs by name, size and time; changes anywhere outside `sdlc`; every file named `gradlew` in the checkout, which finds a copy also in `sdlc` or in an ignored folder | `tstate`, `resume72` |
| **O-1**, contract W-2 false stop when `HEAD` moves | The entry with the commit id may differ; `vcs` proves that only the id does and that it is the commit of its gate. At each session start documents may have moved `HEAD`, build files may not | 4.1, `gate`, `vcs`, S3-I0 step 6, S3-I1 steps 1, 3, D8, 9 |
| O-2 `grun` after a refused probe | A refusal in the probe's reports blocks every later run until `GO_AFTER=probe` | `probe_ev`, `grun`, D31 |
| O-3, X-4 the probe's figures | `check72.py levels` counts by level, method pins included: ran at 37, kept a pinned level, no Android level, not run | F17, 4.4, S3-I3 step 4 |
| O-4 case list overwritten | One file per run; the committed list is the run without the flag | `probe_ev`, `probe_rec` |
| O-5 ways past `grun` | `-M`, `--dependency-verification`, `-F` refused | `grun` |
| O-6 endless loop | The loop ends when the parent is the folder itself | `outside` |
| O-7 `javac-exit=1` proves nothing | Said so; the three lines count | S3-I1 step 6 |
| O-8 `k9mail-vendored/build.gradle:20` | Handed over; AC-12 forbids the edit | 14 |
| O-9 rulings | Section 13, D20 and the verdict follow rulings 159 and 161 | 13, D20 |
| W-1, H-6 both CI commands | Both run from a clean tree without `--continue`; one run more (A1.5) | S3-I4 step 3, D27 |
| W-3 rollback | All commits found by subject, fixes included. It does restore the start state, the baseline included; tried in a clone | 8 |
| W-4 contracts | All eight named, with the contract gate's three facts | 15 |
| W-5 `DEVELOPMENT.md` | Handed over | 14 |
| W-6 session B may flow into C | B ends when the account shows something new | S3-I2 step 8, 9, R4 |
| W-7 id of S3-I4 | In the hand-off message and the close-out | S3-I4 step 7 |
| X-1 diagnosis of a changed dex | `dexwhy`: references, then instructions by method, with `dexdump` of Build Tools 36.0.0. `apkanalyzer` is installed too and is not needed | 4.1, `check72.py code`, D8 |
| X-2 a finding behind another of the same id | Reports compared finding by finding; every added entry marked "at 35 too" or "ONLY AT 37" | 4.3, `findings`, S3-I2 steps 1, 4 |
| X-3, ruling 161 transform path | Stops the account; `cut` shortens that one attribute; lint's next run must still match the entry, else restore and stop | `cut`, D20 |
| X-5 lint after each plugin release | Hand-over text | A1.4 |
| X-6, X-8, X-9, X-10, X-11 | Taken: second safeguard and unread artifacts in F10; lint's contact with Google's index; out-of-memory cases "not measured"; new deprecations | F10, F21, 4.5, 4.4, D25 |
| X-7 is `NewApi` blind? | Taken, although the gate excluded the likeliest cause: one call to a newer API in the copy must be reported. One run more | 4.2, S3-I1 step 6 |

**Nothing is declined.** Two parts go another way than proposed: O-3 has no `MIXED` label, because each case is counted by itself; for O-5 `-F` is refused as well.

### A1.2 Blobs and counts

| Item | Before A1 | Now |
|------|-----------|-----|
| `check72.py` | `ea1a8e639a451de13d93e742fd54e08d7eb8539a` | `f32da07009778f983e0bc7f1dcc5acdc3fcf1790` |
| `s72.sh` | `cef1ae4003d99abab7ca1c5784676ebeff0af91e` | `0edb2b2402ab9385a6b2e3a2647204cf15b98c98` |
| E1 `app/build.gradle` | `5ec57e15…` to `dccaa0c1…` | `38384de434ed5958e4ac6425f44134cd1106d205` to `c017a4d9b47745f1377db91ea7f61d831743c639` |
| E3b `code-location.md`, after | `466ed9a5…`, `1 1` | `92250f5cbf145e2e6fecaf5253d2879e24119271`, `2 2` |
| E3a, E3c, E4 | | unchanged |
| Gradle runs; sessions | 16 (7, 4, 5); up to 7 more; 3 | **18 (8, 4, 6); up to 8 more; 3** |
| Files listed per commit | 70, 21, 19, 18 | 70, **22**, 19, **19** |
| `good=` at S3-I1; from S3-I2 on | 29; 12 | **31; 14** |

### A1.3 Self-test of the changed parts (ruling 73)

In a new clone of `abddef52` with U-071's four edits E14.16 to E14.19 applied and committed; made-up build outputs as in section 11.

| # | Case | Must pass | Must stop |
|---|------|-----------|-----------|
| 1 | U-071's edits on HEAD's file, then E1; E3b with line 82 | `38384de4…`, `c017a4d9…`, `92250f5c…`; numstat `2 2` | an old text not there exactly once |
| 2 | Robolectric's real download class, offline, "429" for the large jar only | setting of the copy: one host asked, failure, `response code: 429` in the trace | default setting: jar fetched from the second host, "429" zero times in the output |
| 3 | `probe_setup`, `probe_flag` | `level [sdk=37] one-host=1 probe-test=1`, `flag=1` | |
| 4 | `levels` on U-071's 881 cases | 610 default, 252 pinned, 19 without a level, 0 not run | a class without a source; four cases missing are listed as not run |
| 5 | `probe_ev`, `grun` | failures by level | a 429 in a report: `refusal-files=1`, the next run refused; `GO_AFTER=probe` lets it go on |
| 6 | `probe_rec` with the commit helper | `not-run timeout`: both files written, `stage=ok listed=19 staged=19` | `run` without case list; a reason that is not one of the three |
| 7 | comparison S3-I0 with S3-I1, a document commit in between | `bad=0 good=31`; next increment `bad=0 good=14` | an id that is not the gate's commit |
| 8 | `dexwhy`, `code` | equal APKs: no line | another method called: reference and code named; **another constant only: references equal, code named** |
| 9 | `findings` | equal reports: 33 same | one finding exchanged for another of the same id: one `NEW`, one `GONE`, although the count is equal; an empty report (`BLIND`) |
| 10 | `baseline` | 16 unchanged, 2 changed (`ExportedReceiver` 167 to 157, `RedundantLabel` 99 to 86) with values and source line, 8 removed, 33 added, one of them `ONLY AT 37` | receiver entry on another line, with another message, with another quoted text; `NewApi`; unreported, missing or doubled entry; receiver entry gone; machine path; transform path |
| 11 | `cut` | only the one attribute changes: the result is byte-equal to the file made with the short path; the account then passes | a second call finds nothing |
| 12 | `tstate` | no change; changed file put back with its time | new file under `app/build`; rewritten test report; a copy in `app/`, in `sdlc/` and in the ignored folder `out/` |
| 13 | `grun`, `outside` | normal run; `//x` ends | `-M`, `--dependency-verification=off`, `-F off` |
| 14 | the four commits, a fix commit, the rollback | five reverts; build paths equal to `<start>`, 26 baseline entries | |
| 15 | extraction from this file | the two blobs of A1.2 | |

**Found by this test and corrected:** the level count lost two classes, because a `/*` inside a string was taken for a comment.
**Not shown:** that lint's own run still matches a cut entry (its path comparison was run, section 11 row 9; S3-I2 step 6 decides); that Central serves the jar at the address; the real form of the version-control entry (S3-I0 step 6 shows it first).

### A1.4 Hand-over texts

- **To U-073, lint after each plugin release:** "Set `informational 'AndroidGradlePluginVersion', 'GradleDependency'` in the `lint { }` block of `app/build.gradle` and remove these ids' entries from `app/lint-baseline.xml`.
  A baselined entry of theirs names the newest version and stops matching when a newer one appears; then `warningsAsErrors` turns lint and the CI step red. As informational findings they stay visible in the
  report. That `warningsAsErrors` leaves them alone is inferred; one lint run confirms it."
- **To U-073, a comment:** "`app/build.gradle:153` says WorkManager 2.9.1 is compatible with compileSdk 35; it is 37 since U-072. Correct it with the raise of that library. After the Lifecycle raise
  `ObsoleteLintCustomCheck` and its baseline entry must be gone."
- **To the owner's item on the first hosted CI run (PO-B):** "The run will stop at dependency verification: the file lists AGP's `aapt2` for Windows only, and AGP picks the file by operating system. A way that
  was described by the depth check and **is untested**: in a scratch copy, one writer run without a forced refresh, with `-Pandroid.aapt2Platform=linux`, on a task that needs `aapt2`. The task fails on
  Windows; the file should be recorded all the same. Accept it only if exactly `aapt2-9.5.2-16666295-linux.jar` is added, and, by the owner's rule of 2026-12-22, only after its checksum was compared with the value
  the serving repository publishes. Repeat at each plugin raise."
- **To the documentation item:** "`DEVELOPMENT.md:57` says targetSdk 29 (it is 35); `:60` to `:62` tell the reader to install platform 29 and Build Tools 29.0.2 (needed: `platforms;android-37.0`, `build-tools;36.0.0`)."

### A1.5 For the gates, and one point to rule

- **Plan review re-checks:** B-1 to B-6 and O-1 with its own inputs; the new modes `vcs`, `code`, `levels`, `findings`, `cut`; `probe_setup` against Robolectric's class; the rewritten steps 2 to 6 of S3-I3.
- **Contract verification re-checks:** E1's blobs once U-071's fix is committed; E3b's line 82 and AC-12; section 15; the rollback.
- **Depth check re-checks:** `dexwhy`'s three outcomes; the figures by level; the hand-over texts.
- **To rule (A1-R1):** AC-9 words the parity command with `--continue`. H-6 asks for it without. The plan runs it without, plus the second command, and uses `--continue` only if something is red. With `exit=0` the flag has no effect.
  *Proposed:* AC-9 is read so. Otherwise one more run.

## 2. Binding inputs

| Input | Read | What binds here |
|-------|------|-----------------|
| The story, all 270 lines | whole | SC-1 to SC-7, the bound decisions, AC-1 to AC-13, IC-1 to IC-3, the rulings of Record 17, ruling 134's note |
| DES-MODERNIZATION-014 | D1a, D2 (S3), D5, D6, D12, D17, D18, D19, ledger A1 to A22 | increments, option (a) for lint, the three categories, Robolectric stays at 29, rollback |
| REQ-MODERNIZATION-017 | AC-2, AC-13 to AC-16, Constraints | compile half of AC-2; no silent change of the baseline; the manifest comparison |
| REQ-MODERNIZATION-015 | AC-13 as amended by CR-016 | the count rule |
| CNTR-MODERNIZATION-005 (`approved`) | exported state, action, Validation Rules | invariant of AC-4; the one `ExportedReceiver` baseline entry |
| Decision appendix, Records 36 to 51 | whole; rulings 100, 116, 118, 122 in their own records | 100, 116, 118, 122, 128, 131, 133, 134, 136, 138, 140 to 142, 144, 152, 154, 156 |
| The U-071 plan and log | sections 2.9 to 2.11, 4.0, 4.L, 4.R, VMP, CMP, CM, I3, I7 to I14, 6, 7, 11; A1 to A3 and A9; the findings of A4 to A8, not every self-test row; the log of session F | functions, tools, decision rows |

Read as source: `app/build.gradle`, `build.gradle`, `settings.gradle`, `gradle.properties`, `k9mail-vendored/build.gradle`, `metadata/build.gradle`,
`app/lint.xml`, `app/lint-baseline.xml`, `robolectric.properties`, `ci.yml`, `DEVELOPMENT.md`, `code-location.md`, `systems.md`, every `@Config` line under
`app/src/test`, U-071's evidence of I0, I7, I12 and I13, and the tools reused (section 6.2).

## 3. Facts

### 3.1 Established in planning (offline; nothing written to the SDK or the Gradle user home)

| # | Fact | Source |
|---|------|--------|
| F1 | `platforms/android-37.0` is installed: `Pkg.Revision=2`, `AndroidVersion.ApiLevel=37.0`, `android.jar` present. `build-tools/36.0.0` with `aapt2`, `dexdump` is installed. So SC-3 is met | the SDK folder, 2026-12-23 |
| F2 | Revision 2 is the newest stable `platforms;android-37.0`, **confirmed on 2026-11-21** (rule D1a 1) | research record, section 4.2, from Google's package list `repository2-3.xml` |
| F3 | **AGP 9.5.2 turns `37` into the platform name `android-37.0`** (assumption A13, second half), and that name finds the installed platform. The bare name `android-37` finds nothing | AGP's own classes `CompileSdkVersionImpl` and `SdkUtilsKt`, and its SDK library, run on a scratch copy of two platforms |
| F4 | AGP 9.5.2 accepts compile levels up to 37.2 without its "too new" warning | constant `MAX_RECOMMENDED_COMPILE_SDK_VERSION` in the same jar |
| F5 | AGP can download SDK packages by itself (`android.builder.sdkDownload`, on by default). Every run of this story switches that off, so a missing platform fails instead of being fetched | the same jar |
| F6 | **The packaged manifest has four compile-level values, not two:** besides `compileSdkVersion` and `compileSdkVersionCodename` also `platformBuildVersionCode` and `platformBuildVersionName` | U-071's `I12-manifest-release.txt`, lines 6, 7, 9, 10; two small APKs linked with the real `aapt2` at 35 and 37 differ in exactly these four: 35 to 37 twice, "15" to "17" twice (Scope Concern 1) |
| F7 | The merged manifests hold no compile-level value | U-071's `I12-merged-*.xml` |
| F8 | **No API in `android.jar` is marked `forRemoval`, neither at 35 nor at 37.** So javac's `[removal]` warning, the example AC-3 names, cannot come from the platform. What can break the build is an API that is gone, a changed generic signature (`[unchecked]`) or, in Kotlin, changed nullability | every class file of both jars searched for `forRemoval` |
| F9 | From 35 to 37 four classes are gone (`android.hardware.fingerprint.FingerprintManager` and its three nested ones) and eleven members (among them `Context.FINGERPRINT_SERVICE` and five old methods of `Thread`). The app, its tests and `k9mail-vendored` use none | comparison of both jars; `git grep` |
| F10 | One library class set refers to them: `FingerprintManagerCompat` in `androidx.core` 1.9.0, the version on the release classpath. Nothing in the app calls it, so R8 should drop it without a "missing class" error. The plan-review gate ran AGP's own R8 on that library: the error comes only when the class is kept. A second safeguard are AGP's default rules, which hold `-dontwarn androidx.**`. No artifact refers to a removed member | the release artifacts that have a file in the cache; without one are `annotation`, `appcompat-resources`, `collection`, `kotlin-stdlib-common` and the two coroutines artifacts (depth check). Row D9 |
| F11 | New Java methods at 37 (for example `List`-like members) can capture Kotlin calls that meant an extension and then crash on older phones. A search by method name found no call that one of them would take over; it is a search, not a proof | names of all new methods against all sources; the proof is the APK comparison, which sees every such change |
| F12 | The lint task is `updateLintBaseline` in AGP 9.5.2. All lint artifacts it needs (32.5.2) are in the verification file | the AGP jar; `gradle/verification-metadata.xml` |
| F13 | Lint can put every id it reports today into the baseline, `ObsoleteLintCustomCheck` included; only `LintBaseline*` and `LintError` are excluded | lint's own class `LintBaseline`, run |
| F14 | **A baselined `AndroidGradlePluginVersion` or `GradleDependency` entry matches only while the newest version it names stays the same.** The next AGP release makes lint red again without any change here | `LintBaseline.sameMessage` run on two such messages: `false` (Scope Concern 3) |
| F15 | Robolectric 4.18.1 knows SDK 37 as Android 17, build 16653203, and needs Java 21 for it. Its jar is **not** on this machine, so the probe downloads it. Its size is not known here (SDK 35's is 207 MB; this one is probably larger) | class `DefaultSdkProvider` in the resolved jar; the local Maven folder; U-071's `I7-android-all.txt` |
| F16 | Both APKs are reproducible: U-071's debug APK and release dex were byte-identical across increments that did not touch the app | U-071's log, I12, condition 3 |
| F17 | 35 `@Config` lines set a level: 24, 29 (also as `Q`), 35. All lie within 24 to 37. **Of the 881 cases of U-071's I14, 252 are pinned, 19 run without Robolectric, and only 610 follow the default level** | `git grep`; `check72.py levels` |
| F18 | The SDK's command-line tools are installed now (story SC-3 and design A8 say they are not) | the SDK folder (Scope Concern 9) |
| F19 | Five files of section 5 have their "before" blob at `abddef52`; `app/build.gradle` gets its one by U-071's edits E14.16 to E14.19 | `git rev-parse`; the four edits applied to HEAD's file |
| F20 | **Robolectric has a second download address.** With its default setting it asks a Google-hosted mirror as soon as Maven Central fails, and with only the large jar refused the output holds no trace of the refusal | its real class `MavenArtifactFetcher`, run offline with a stand-in for the transfer; first found by the plan-review gate |
| F21 | `Thread.getId()` and three `Locale` constructors are newly deprecated at 37. That is no javac warning here (`-Xlint:deprecation` is off) and at most a Kotlin one | depth check |

### 3.2 Shown only by a run

| Question | First shown by |
|----------|----------------|
| that the app compiles at 37, Kotlin included, and that R8 drops F10's classes | gate of S3-I1 |
| that the APKs are equal but for the manifest | comparison of S3-I1 |
| which lint ids appear at 37 | first lint run of S3-I2 |
| how lint writes the path of a finding in a library's `lint.jar` | baseline update of S3-I2 |
| whether the suite runs on SDK 37, and whether the JVM flag is needed | probes of S3-I3 |

## 4. Design

### 4.1 What must be equal, and what may differ

| Compared with S3-I0 | Prediction for S3-I1 | If not |
|---------------------|----------------------|--------|
| packaged manifests | the four values of F6, nothing else | D7 |
| merged manifests, as text | equal | D7 |
| **every entry of both APKs, by checksum** | only `AndroidManifest.xml` changes | D8 |
| entry names, `.so` count, KSP files, backup descriptor, service entries | equal, 0 | D8 |
| R8: kept names, seeds, removed members, rules by section, mapping without its header | equal | D9 |
| compiler warnings, javac and Kotlin | equal | D5, D6 |
| JUnit totals, case list, count, `@Ignore` | equal | D11 |
| coverage per class and line; class list | equal but for `activity`'s known alternation | D12 |

The checksum comparison is the centre. If the dex files, resources and assets of both APKs are byte-equal, no compiler, shrinker or
resource tool made anything of the new platform, and the behaviour of the app cannot have changed. That includes F11.

The one entry that differs without a cause in the code is the release APK's `META-INF/version-control-info.textproto`: it holds the commit id, and the orchestrator commits documents
between gates. `check72.py vcs` shows that it differs in that id only, and that each id is the one its gate ran on.

**If a dex file differs,** the developer does not judge it by eye. `dexwhy` compares, without Gradle, first what each APK refers to outside itself, then the instructions method by
method (the SDK's `dexdump`, offsets and indices left out), because the references can be equal although the code is not. Three outcomes: a new outside reference (danger); changed
code with equal references (the orchestrator reads the methods); neither (only the file layout). Each goes into the log and stops for a decision (D8).

**R8 sections.** Rules come from the libraries, AGP and the app; none comes from the platform jar. So no section may change. A member that
is kept under its own name because the platform now has a method like it would show in the mapping; that is the one explained difference D9 knows.

### 4.2 Warnings: a check that cannot pass blindly (AC-3, ruling 141)

- The gate runs **without** `--warning-mode all`, because since Kotlin 2.4.21 that flag hides the compiler's warning lines. It starts with
  `clean` and without the build cache, so everything compiles.
- `inv_check.py kwarn` (Kotlin) and `check72.py javac` read the raw gate log. Both stop if one of the compile tasks was skipped or up to
  date, and both stop as `BLIND` if the log shows no warning at all: 31 Kotlin warnings and javac's lines on the vendored module's Java 8 are known.
- **How a new one would look** is shown once with this build: at S3-I1 one unchecked call is put into a scratch copy, and the
  compilation must fail there with `warning: [unchecked]` and `error: warnings found and -Werror specified`.
- Gradle's own deprecations come from a separate run with `--warning-mode all` (AC-1 (j)). Nothing about the compilers is read from it.
- **The same for lint:** in that copy one call to an API above minSdk must be reported as `NewApi`, so that "none in the three categories" is a search that can find something.
- A new Kotlin warning is debt and is listed. A new javac warning in `:app` fails the build and stops (D5).

### 4.3 Lint: the order (AC-6, D17)

1. Lint at 37 with the **old** baseline. Ids and counts against S3-I0, then **finding by finding** (`findings`), because a new finding can replace an old one of the same id. The three forbidden categories are searched by id in the report.
2. Only then AGP's update task.
3. `check72.py baseline` accounts for every entry: **unchanged, changed (with each attribute's old and new value and what the source reads at the new line), removed, added** (each marked "at 35 too" or
   "ONLY AT 37"). Added must be exactly the reported findings, removed exactly those lint called "not found". A changed entry in one of the three categories passes by rule only: it is the
   `ExportedReceiver` entry of the manifest, with the same message, and the manifest line it names now holds `BackupBroadcastReceiver`.
4. Lint again: exit 0, and as many findings filtered as the file has entries.

Expected from U-071's state: 26 entries, 8 of them stale (5 `GradleDependency`, 3 `NonConstantResourceId`), 33 findings to add; with nothing new at 37 that
makes 51, a number for orientation. **Three of the 18 that stay will change:** `RedundantLabel` and `ExportedReceiver` moved in the manifest (`:99` to `:86`, `:167` to `:157`), and the text quoted by `DataExtractionRules` is gone. **Inherited, not caused here** (ruling 134): `ObsoleteLintCustomCheck` 1 and one `UseKtx` fewer.

**Why the stale ones are stale:** the three `NonConstantResourceId` name `switch` cases whose code changed since; two `GradleDependency` name versions no
longer declared; the other three name declared versions, but lint reports no `GradleDependency` at all today. Why it does not is not known (the check is on by
default). `OldTargetApi` stays absent because `app/lint.xml` sets it to `ignore` (Record 17). Both facts go into the log (AC-6 (d)).

### 4.4 The SDK 37 probe (AC-8): what its result means

It is a measurement in a copy outside the repository, run **before** S3-I3's edits, so that the checkout equals the S3-I2 commit.

**One download host.** By itself Robolectric would answer a refusal with another mirror, unseen (F20), against rulings 136 and 138. In the copy the setting `robolectric.dependency.repo.url` is
`https://repo.maven.apache.org/maven2`, which is Maven Central under the name Gradle uses too. With it the list has one address and a refusal shows as `response code: 429` in the test report. **What is
fetched:** four files of one artifact, `android-all-instrumented` `17-robolectric-16653203-i7`: the jar, its `.pom`, and the `.sha512` of each.

**What the record says.** Its first line is `result=run` or `result=not-run reason=<refused|timeout|level>`. Cases are counted by the level they ran at: about 610 follow the default, 252 keep their pinned
level, 19 use no Android level, and cases without a result are listed as not run. **The log speaks of "<n> of the cases that ran at SDK 37", never of "<n> of 881".** If the probe did not run, nothing is
claimed about the tests at SDK 37.

| Result | Meaning |
|--------|---------|
| tests fail that run at the default level | data for the later decision on the default; listed by class and failure type |
| the failures name `jdk.internal.access` | one more run with the flag; both counts recorded (Part B needs this) |
| a class **pinned** to 24, 29 or 35 fails | not an effect of level 37: the copy or the machine is suspect. One control run of the copy at 29 decides |
| the jar cannot be downloaded | a fault of the environment; recorded as `not-run`; the story goes on. A refusal (429) ends the session (ruling 136); how the story goes on is the orchestrator's decision |
| `OutOfMemoryError` in a report | those cases are "not measured", not failed |
| **the checkout changed** | the only result that stops the story (D17) |

A first small run loads the jar in one process and prints `SDK_INT`. It proves that the level is really 37, and it avoids four processes
fighting for Robolectric's download lock (rulings 118, 122).

### 4.5 Dependency verification: no writer pass

**No run is expected to add an entry.** Versions are declared, none depends on the compile level; the platform and its API data come from the SDK
folder, not from a repository; the lint artifacts are listed (F12); Robolectric fetches its jar past Gradle. So this plan has no writer pass, and an unchanged file
is the predicted result, not a blind zero (ruling 152). Every run here is an enforced run. Lint itself can ask Google's Maven index for newer versions; that contact is outside Gradle's verification and adds no file to the build. Should one fail on a **missing** checksum, D13 applies the protocol of AC-11.

### 4.6 Coverage

- `cov-diff` decides against this story's S3-I0: a fall, a changed total, a lost line, a class that comes or goes stops. In `activity`, falls of at most ten lines together are noise (ruling 131).
- **Bound for `activity`: 188**, that is ten below the 198 of **U-071's** I0 (ruling 142). The bound exists against a slow slide over many steps. This story's own S3-I0 can by chance
  measure 188, and a bound taken from it would allow 178. S3-I0 itself must meet the bound.
- The class list is compared with S3-I0; JaCoCo 0.8.16's classes without a counter are in it from the start (ruling 154).

### 4.7 Decisions

| Decision | Taken | Declined |
|----------|-------|----------|
| Tools of earlier stories | used in place, checked by blob at every session start; they are in the same repository, so a copy would only be a second version | copying them into this story's evidence |
| New tools | two: `check72.py` for five checks no tool makes, `s72.sh` with this plan's commands as functions, so that what was tested is what runs | command blocks to be typed from the plan |
| Copy without `.git` | `git archive`: no command in the copy can reach the repository; the release task that reads the commit id is not run there | a clone or worktree |
| Full R8 evidence at S3-I1 only | from S3-I2 on nothing changes that goes into an APK; the checksum lists against the previous increment show it | the full set five times |

## 5. Exact edits

Blobs are Git's (LF). "Before" is the state after U-071's comment fix. **Every step first compares the "before" blob; a
difference is D2, no edit is adapted.** Files are edited with the Edit tool.

| Id | File | Before | After | Numstat |
|----|------|--------|-------|---------|
| E1 | `app/build.gradle` | `38384de434ed5958e4ac6425f44134cd1106d205` | `c017a4d9b47745f1377db91ea7f61d831743c639` | `1 1` |
| E2 | `app/lint-baseline.xml` | `ff797daaccca6c2fd4b02e8a3e4f3b2e8db95349` | not predictable: written by `:app:updateLintBaseline`, judged by `check72.py baseline` | recorded |
| E3a | `app/src/test/resources/robolectric.properties` | `ccf01406a68a112f65e5107b60d8309accc7f8d4` | `3e49ee055f21a751b573cd874be84fdf96a03b30` | `4 4` |
| E3b | `sdlc/artifacts/engagement/code-location.md` | `5e57acec91b088ad0c918ca11073de6f8a95128e` | `92250f5cbf145e2e6fecaf5253d2879e24119271` | `2 2` |
| E3c | `DEVELOPMENT.md` | `f1b18baab5d2519b4eab281e1cf8f28f70247a7a` | `b2afee9809f357a91702bd5103eae0ccd5ee0f52` | `1 1` |
| E4 | `.github/workflows/ci.yml` | `c6798aea191e92a075bf38f15628fdd671e7b3bb` | `357f249a473d914581c55f1c9ec725edea3ca898` | `2 2` |

**E1**, line 21:
```
-    compileSdkVersion 35
+    compileSdkVersion 37
```
**E3a**, lines 4 to 7; lines 1 to 3 and `sdk=29` stay:
```
-# sdk=29: pins tests to run against API 29 (Android 10), matching the
-# compileSdkVersion in app/build.gradle. Robolectric 4.12.x requires an
-# explicit sdk pin when compileSdkVersion < the highest SDK Robolectric knows
-# about, to avoid resolution errors for newer shadow classes.
+# sdk=29 (Android 10) is deliberate and does not follow compileSdkVersion, which is 37.
+# Robolectric 4.18.1 runs SDK 24 to 37; the expectations of these tests were written at 29.
+# The reason the default stays at 29 is recorded in story U-072 under
+# REQ-MODERNIZATION-017 AC-13.
```
**E3b**, line 27:
```
-| compileSdk / targetSdk | 35 |
+| compileSdk / targetSdk | 37 / 35 |
```
and line 82 (ruling 159, concern 4). The new text states what was measured and why it can change, so the next AGP release does not make it false:
```
-> Known baseline state (U-060): `:app:lintDebug` fails both before and after the JDK 25 upgrade.
+> Lint state: `:app:lintDebug` passed when U-072 refreshed `app/lint-baseline.xml`. A new Android Gradle Plugin release can turn it red without a change here: one baselined finding names the newest release.
```
**E3c**, line 56; `:57` and `:58` stay:
```
-- **compileSdkVersion**: 29 (held at S2; raised to 35 at S3)
+- **compileSdkVersion**: 37 (platform package `android-37.0`; raised from 35 by U-072)
```
**E4**, the step's name and its command; the comment above it stays:
```
-      - name: Install Android SDK Build Tools 36.0.0
+      - name: Install Android SDK Build Tools 36.0.0 and platform android-37.0
         run: |
-          "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" "build-tools;36.0.0"
+          "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" "build-tools;36.0.0" "platforms;android-37.0"
```

## 6. Environment and tools

### 6.1 Every call

```bash
export WORK=<the story's work folder>; . sdlc/artifacts/build/sprints/sprint-025/U-072/evidence/tools/s72.sh
```
- From the repository root, one Gradle run per call, in the foreground with the 600000 ms limit. Shell state does not last, so every call starts with this line.
- **`WORK`** is one folder for the whole story, outside the repository, named by the orchestrator's brief (ruling 133). It is written "the work folder" in every repository file. `logs/` holds raw Gradle logs and nothing else; `out/` the rest.
- **Every Gradle run goes through `grun`** (`gate` calls it). It refuses: an existing log, a refresh, writer mode under any name but `*-writer`, a build in progress, writer mode in its short form too, weaker verification, and any run after a refusal, in Gradle's log or in the probe's reports. It appends `exit=` and runs `net` on the log.
- **Long runs:** if the harness moves a run to the background, wait for its notice; start nothing, never poll. Then read the log's last line. No `exit=` line: D15.
- **Repeating a run** needs a row that allows it and `again <log> && keeplog <log>` first. No log is overwritten.
- Never `diff` or `cmp`; compare with `eqf` or `git diff --no-index`. No `unzip`, `zipinfo`. Never `MSYS_NO_PATHCONV` with Gradle. A tool that vanishes or a process killed without a visible reason: stop (D16).

### 6.2 Tools

**Reused in place, by blob** (the list is in `tools72`, which must print `tools=ok`): U-063's `sanitize.py`, `junit_totals.py`, `junit_cases.py`, `jacoco_pkgs.py`; U-068's `sdk_dir.py`,
`jacoco_inventory.py`, `lint_ids.py`; U-071's `r8_check.py`, `inv_check.py`, `jacoco_class_lines.py`, `cov_floors.py`, `vm_proof.py`, `scan.py` and the probe text `U071ProviderProbeTest.java.txt`.
U-068's `baseline_diff.py` is not used: it was made to prune only, and it calls every added entry "never applied". `cold_meta.py` has no use without a writer pass.

**New, extracted from this plan** (S3-I0 step 1), committed with S3-I1 (both changed by Amendment A1):

| File | Blob |
|------|------|
| `check72.py` | `f32da07009778f983e0bc7f1dcc5acdc3fcf1790` |
| `s72.sh` | `0edb2b2402ab9385a6b2e3a2647204cf15b98c98` |

<!-- file: check72.py -->
```python
"""U-072: checks that no tool of U-063, U-068 or U-071 makes. Reads only; writes only <out>. Exit 0: as expected; 1: stop; 2: usage.
usage (from the repository root): python -I -X utf8 check72.py <mode> ...
  crc <apk> <out>                      one line '<crc32> <size> <entry>' per entry, sorted by name
  crcdiff <old> <new> [<entry> ...]    entries added, removed or changed; only the named entries may be changed
  refs <apk> <out>                     what the dex files refer to outside themselves: classes, methods, fields
  manifest <old dump> <new dump>       aapt2 dumps: exactly the four compile-level values 35/15 -> 37/17 differ, nothing else
  javac <raw gate log> [<raw log of the baseline>]   both :app Java compilations ran; every javac warning with its task
  vcs <old release apk> <new release apk> <old commit> <new commit>   that one entry differs in the commit id only
  code <old apk> <new apk> <dexdump> <work folder>   instructions method by method, offsets and indices left out
  levels <I0 cases> <probe cases> <test source folder>   the probe's cases by the level they ran at
  three <lint report.xml>              no finding in NewApi, ExportedReceiver, ForegroundServiceType
  findings <lint report.xml at 35> <lint report.xml at 37>   finding by finding: SAME, NEW, GONE
  baseline <old baseline> <new baseline> <report made before the refresh> <report at 35> <module folder>   the account of AC-6 (b)
  cut <baseline>                       ruling 161: shorten a path that runs through Gradle's transforms/ folder; nothing else"""
import collections, os, re, subprocess, sys, zipfile
import xml.etree.ElementTree as ET
if len(sys.argv) < 3: sys.exit(__doc__)
mode, a, bad = sys.argv[1], sys.argv[2:], []
FORBIDDEN = ('NewApi', 'ExportedReceiver', 'ForegroundServiceType')
def lines(p): return open(p, encoding='utf-8', errors='replace').read().splitlines()
def put(p, rows): open(p, 'w', encoding='utf-8', newline='\n').write(''.join(r + '\n' for r in rows))

if mode == 'crc':
    with zipfile.ZipFile(a[0]) as z:
        rows = [f'{i.CRC:08x} {i.file_size} {i.filename}' for i in sorted(z.infolist(), key=lambda i: i.filename)]
    put(a[1], rows); print('entries', len(rows))
    if not rows: bad.append('empty archive')
elif mode == 'crcdiff':
    def table(p): return {l.split(' ', 2)[2]: tuple(l.split(' ', 2)[:2]) for l in lines(p)}
    old, new = table(a[0]), table(a[1])
    if not old or not new: bad.append('an input is empty')
    for n in sorted(set(old) - set(new)): bad.append('entry gone: ' + n)
    for n in sorted(set(new) - set(old)): bad.append('entry new: ' + n)
    for n in sorted(set(old) & set(new)):
        if old[n] != new[n]:
            print('CHANGED', n, *old[n], '->', *new[n])
            if n not in a[2:]: bad.append('content changed: ' + n)
    print(f'entries {len(old)} -> {len(new)}')
elif mode == 'refs':
    def dex(d):
        u4 = lambda o: int.from_bytes(d[o:o + 4], 'little')
        u2 = lambda o: int.from_bytes(d[o:o + 2], 'little')
        def text(i):
            o = u4(u4(60) + 4 * i)
            while d[o] & 128: o += 1
            return d[o + 1:d.index(b'\0', o + 1)].decode('utf-8', 'replace')
        kind = [text(u4(u4(68) + 4 * i)) for i in range(u4(64))]
        def proto(i):
            o = u4(76) + 12 * i; p = u4(o + 8)
            return '(' + ''.join(kind[u2(p + 4 + 2 * k)] for k in range(u4(p) if p else 0)) + ')' + kind[u4(o + 4)]
        own = {kind[u4(u4(100) + 32 * i)] for i in range(u4(96))}
        use = [(k, 'class ' + k) for k in kind if k.startswith('L')]
        for i in range(u4(80)):
            o = u4(84) + 8 * i; c = kind[u2(o)]; use.append((c, f'field {c}->{text(u4(o + 4))}:{kind[u2(o + 2)]}'))
        for i in range(u4(88)):
            o = u4(92) + 8 * i; c = kind[u2(o)]; use.append((c, f'method {c}->{text(u4(o + 4))}{proto(u2(o + 2))}'))
        return own, use
    own, use = set(), []
    with zipfile.ZipFile(a[0]) as z:
        names = [n for n in z.namelist() if re.fullmatch(r'classes\d*\.dex', n)]
        for n in names:
            o, u = dex(z.read(n)); own |= o; use += u
    rows = sorted({t for c, t in use if c not in own and not c.startswith('[')})
    put(a[1], rows); print(f'dex={len(names)} own-classes={len(own)} outside-references={len(rows)}')
    if not rows: bad.append('nothing read')
elif mode == 'vcs':
    n = 'META-INF/version-control-info.textproto'
    x, y = (zipfile.ZipFile(p).read(n).decode('utf-8') for p in a[:2])
    for text, want in ((x, a[2]), (y, a[3])):
        if re.findall(r'\b[0-9a-f]{40}\b', text) != [want]: bad.append('not exactly the commit id of its gate: ' + want[:8])
    if x.replace(a[2], '') != y.replace(a[3], ''): bad.append('differs in more than the commit id')
    print(f'{n}: {a[2][:8]} -> {a[3][:8]}')
elif mode == 'code':
    def methods(apk, tag):
        out = {}
        with zipfile.ZipFile(apk) as z: names = [n for n in z.namelist() if re.fullmatch(r'classes\d*\.dex', n)]; blobs = [z.read(n) for n in names]
        for i, b in enumerate(blobs):
            p = os.path.join(a[3], f'{tag}{i}.dex'); open(p, 'wb').write(b)
            run = subprocess.run([a[2], '-d', p], capture_output=True)
            if run.returncode: sys.exit('dexdump failed')
            cls = name = kind = key = None
            for l in run.stdout.decode('utf-8', 'replace').splitlines():
                m = re.match(r"  Class descriptor  : '(.*)'", l)
                if m: cls, key = m[1], None; out.setdefault(cls, []); continue
                m = re.match(r"      (name|type|access) +: (.*)", l)
                if m:
                    if m[1] == 'name': name = m[2]
                    elif m[1] == 'type': kind = m[2]
                    else: key = f'{cls} {name} {kind}'; out[key] = [m[2]]
                    continue
                m = re.match(r'[0-9a-f]+: .*\|[0-9a-f]{4}: (.*)', l)
                if m and key: out[key].append(re.sub(r' // .*', '', m[1]))
                elif key and re.match(r' {8}0x[0-9a-f]+ - 0x[0-9a-f]+$|  +(L\S+;|<any>) -> 0x', l): out[key].append(l.strip())
        return out
    x, y = methods(a[0], 'o'), methods(a[1], 'n')
    if not x or not y: bad.append('nothing read')
    for k in sorted(set(x) ^ set(y)): bad.append(('gone: ' if k in x else 'new: ') + k)
    for k in sorted(set(x) & set(y)):
        if x[k] != y[k]:
            bad.append('changed code: ' + k)
            for s, u, v in (('-', x[k], y[k]), ('+', y[k], x[k])):
                for l in list((collections.Counter(u) - collections.Counter(v)).elements())[:6]: print('   ', s, l)
    print(f'classes and members {len(x)} -> {len(y)}')
elif mode == 'levels':
    def cases(p): return {m[1]: m[2] for m in (re.match(r'(\S+#.+) (PASS|FAIL|ERROR|SKIP)( |$)', l) for l in lines(p)) if m}
    first, probe = cases(a[0]), cases(a[1])
    src = {}
    for d, _, fs in os.walk(a[2]):
        for f in fs:
            if f.endswith(('.java', '.kt')):
                text = re.sub(r'(?ms)^[ \t]*/\*.*?\*/|^[ \t]*//[^\n]*', '', open(os.path.join(d, f), encoding='utf-8').read())
                pack = re.search(r'(?m)^package ([\w.]+)', text)
                marks = [(m.start(), m[2]) for m in re.finditer(r'(?m)^(?:(?:public|final|abstract|open|internal|private) )*(class|object) (\w+)', text)]
                for i, (at, name) in enumerate(marks):
                    head = text[:at]; head = head[max(head.rfind('\n}'), head.rfind('\nimport'), 0):]
                    body = text[at:marks[i + 1][0] if i + 1 < len(marks) else len(text)]
                    pins = set(re.findall(r'@Config\([^)]*sdk[^)]*\)(?:\s*@\w+(?:\([^)]*\))?)*\s*(?:public )?(?:void|fun) (\w+|`[^`]+`)', body))
                    src[(pack[1] + '.' if pack else '') + name] = ('PINNED' if re.search(r'@Config\([^)]*sdk', head) else 'DEFAULT' if '@RunWith(RobolectricTestRunner' in head else 'NO-ROBOLECTRIC', {p.strip('`') for p in pins})
    def level(case):
        c, n = case.split('#', 1)
        if c not in src: return 'UNKNOWN'
        kind, pins = src[c]; return 'PINNED' if kind == 'DEFAULT' and n in pins else kind
    if not first or not probe: bad.append('BLIND: a case list is empty')
    table = collections.Counter((level(c), r) for c, r in probe.items())
    for k in ('DEFAULT', 'PINNED', 'NO-ROBOLECTRIC', 'UNKNOWN'):
        n = sum(v for (l, _), v in table.items() if l == k)
        what = {'DEFAULT': 'ran at the default level of the copy', 'PINNED': 'kept their pinned level', 'NO-ROBOLECTRIC': 'run without an Android level'}.get(k, 'class not found in the sources')
        if n or k != 'UNKNOWN': print(f'{k} {what}: cases={n} ' + ' '.join(f'{r.lower()}={table[(k, r)]}' for r in ('PASS', 'FAIL', 'ERROR', 'SKIP')))
        if n and k == 'UNKNOWN': bad.append('classes without a source, their level is not known: ' + ' '.join(sorted({c.split('#')[0] for c in probe if level(c) == k})))
    lost = sorted(set(first) - set(probe)); lk = collections.Counter(level(c) for c in lost)
    print(f'NOT-RUN listed at S3-I0, no result here: cases={len(lost)} ' + ' '.join(f'{k}={v}' for k, v in sorted(lk.items())))
    for c in sorted(set(probe) - set(first)): print('EXTRA', c, probe[c])
    for (l, c), n in sorted(collections.Counter((level(c), c.split('#')[0]) for c, r in probe.items() if r in ('FAIL', 'ERROR')).items()): print('FAILING', l, c, n)
elif mode == 'cut':
    raw = open(a[0], 'rb').read(); rx = rb'(<location\s+file=")[^"]*/transforms/[^"/]+/(transformed/[^"]+")'
    new, n = re.subn(rx, rb'\1\2', raw); left = len(re.findall(rb'file="[^"]*transforms/', new))
    if n: open(a[0], 'wb').write(new)
    print(f'paths cut {n}, left {left}')
    if not n or left: bad.append('nothing to cut, or a path of another form')
elif mode == 'manifest':
    want = {'compileSdkVersion(0x01010572)=35': 'compileSdkVersion(0x01010572)=37',
            'compileSdkVersionCodename(0x01010573)="15" (Raw: "15")': 'compileSdkVersionCodename(0x01010573)="17" (Raw: "17")',
            'platformBuildVersionCode=35': 'platformBuildVersionCode=37', 'platformBuildVersionName=15': 'platformBuildVersionName=17'}
    old, new = lines(a[0]), lines(a[1]); seen = []
    if len(old) != len(new): bad.append(f'line counts differ: {len(old)} and {len(new)}')
    for n, (x, y) in enumerate(zip(old, new), 1):
        if x == y: continue
        k = next((k for k in want if x.endswith(k) and re.search(r'[: ]$', x[:-len(k)])), None)
        if k and y == x[:-len(k)] + want[k]: seen.append(k); print('EXPECTED', x.strip(), '->', y.strip())
        else: bad.append(f'line {n}: {x.strip()} -> {y.strip()}')
    for k in want:
        if seen.count(k) != 1: bad.append(f'expected change seen {seen.count(k)} times: {k}')
    for f, r in ((old, a[0]), (new, a[1])):
        for s in ('targetSdkVersion(0x01010270)=35', 'minSdkVersion(0x0101020c)=24'):
            if sum(l.endswith(s) for l in f) != 1: bad.append(f'not exactly once in {os.path.basename(r)}: {s}')
elif mode == 'javac':
    def read(p):
        ran, found, task = set(), [], '?'
        for l in lines(p):
            m = re.match(r'> Task (\S+)(.*)', l)
            if m:
                task = m[1]
                if re.search(r':compile\w*JavaWithJavac$', task) and not re.search(r'UP-TO-DATE|FROM-CACHE|NO-SOURCE|SKIPPED', m[2]): ran.add(task)
            elif re.search(r'(^|: )(warning|error): |^Note: |^\d+ (warning|error)s?$', l) and re.search(r'JavaWithJavac$|:hiltJavaCompile', task):
                found.append(task + ' ' + re.sub(r'^\S*?[/\\](?=(app|k9mail-vendored)[/\\]src[/\\])', '', l.strip()).replace('\\', '/'))
        return ran, found
    ran, now = read(a[0])
    for t in sorted(ran): print('RAN', t)
    for l in now: print(l)
    need = {':app:compileDebugJavaWithJavac', ':app:compileReleaseJavaWithJavac'}
    if need - ran: bad.append('did not compile: ' + ' '.join(sorted(need - ran)))
    if not any(' Note: ' in l or 'warning: ' in l for l in now): bad.append('BLIND: no javac output of any kind in this log')
    if len(a) > 1:
        before = read(a[1])[1]
        for l in sorted(set(now) - set(before)):
            if ' Note: ' in l: print('NEW-NOTE', l)
            else: bad.append('new javac output: ' + l)
        for l in sorted(set(before) - set(now)): print('GONE', l)
    for l in now:
        if l.startswith(':app:') and re.search(r'warning: |error: ', l) and 'UnitTest' not in l.split(' ')[0]: bad.append('app javac warning: ' + l)
elif mode in ('three', 'findings', 'baseline'):
    C = collections.Counter
    def entries(p):
        out = []
        for i in ET.parse(p).getroot().findall('issue'):
            loc = i.find('location'); loc = {} if loc is None else loc.attrib
            out.append({'id': i.get('id'), 'message': i.get('message'), 'file': loc.get('file', '').replace('\\', '/'), 'line': loc.get('line', ''), 'column': loc.get('column', ''),
                        'quoted': (i.get('errorLine1') or '').strip(), 'marker': (i.get('errorLine2') or '').strip()})
        return out
    def place(e): return re.sub(r'^.*?/(?=app/)', '', e['file']) if re.match(r'[A-Za-z]:|/', e['file']) else e['file']
    def show(e): return f"{e['id']} {os.path.basename(e['file'])}:{e['line']} | {e['message']}"
    def real(es): return [e for e in es if not e['id'].startswith('LintBaseline')]
    def take(pool, test):                      # remove and return the first entry that fits
        for i, e in enumerate(pool):
            if test(e): return pool.pop(i)
    if mode == 'three':
        rep = entries(a[0]); hit = [e for e in rep if e['id'] in FORBIDDEN]
        print(f'findings read {len(rep)}, in the three categories {len(hit)}')
        if not rep: bad.append('BLIND: the report lists nothing')
        for e in hit: bad.append(show(e))
    elif mode == 'findings':
        x, y = real(entries(a[0])), real(entries(a[1])); key = lambda e: (e['id'], place(e), e['line'], e['column'], e['message'])
        if not x or not y: bad.append('BLIND: a report lists nothing')
        cx, cy = C(map(key, x)), C(map(key, y))
        for w, d in (('NEW', cy - cx), ('GONE', cx - cy)):
            for k, n in sorted(d.items()): print(f'{w} x{n} {k[0]} {k[1]}:{k[2]}:{k[3]} | {k[4]}')
        print(f'findings {len(x)} -> {len(y)}: same {sum((cx & cy).values())}, new {sum((cy - cx).values())}, gone {sum((cx - cy).values())}')
    else:
        old, new, rep, at35 = (entries(p) for p in a[:4]); total = len(old), len(new)
        note = ' '.join(e['message'] for e in rep if e['id'] == 'LintBaselineFixed'); rep, at35 = real(rep), real(at35)
        same = lambda e, f, *ks: all(e[k] == f[k] for k in ks) and os.path.basename(e['file']) == os.path.basename(f['file'])
        ALL = ('id', 'file', 'message', 'line', 'column', 'quoted', 'marker')
        added, kept, changed = [], 0, []
        for r in rep:                          # 1. what lint reported before the refresh, each finding by its line
            e = take(new, lambda e: same(e, r, 'id', 'message', 'line'))
            if e: added.append((e, take(at35, lambda q: same(q, r, 'id', 'message', 'line', 'column'))))
            else: bad.append('reported but not baselined: ' + show(r))
        for e in new[:]:                       # 2. unchanged in every attribute
            if take(old, lambda o: all(o[k] == e[k] for k in ALL)): new.remove(e); kept += 1
        for e in sorted(new, key=lambda e: (e['id'], e['file'], int(e['line'] or 0))):   # 3. same finding, something changed
            o = take(old, lambda o: all(o[k] == e[k] for k in ('id', 'file', 'message'))) or take(old, lambda o: (o['id'], o['file']) == (e['id'], e['file']))
            if o: changed.append((o, e))
            else: bad.append('baselined but not reported before the refresh: ' + show(e))
        for e in old: print('REMOVED', show(e))
        for i in sorted({e['id'] for e, _ in added}):
            es = [(e, q) for e, q in added if e['id'] == i]; print(f'ADDED {i} {len(es)} (at compileSdk 35: {sum(q is not None for _, q in es)})')
            for e, q in es: print('  ' + ('at 35 too  ' if q else 'ONLY AT 37 ') + show(e))
        def source(e):
            p = os.path.join(a[4], e['file']); n = int(e['line'] or 0)
            return open(p, encoding='utf-8').read().splitlines()[n - 1:n + 2] if os.path.isfile(p) and n else []
        for o, e in changed:
            print('CHANGED', show(e))
            for k in ALL[2:]:
                if o[k] != e[k]: print(f'    {k}: {o[k]!r} -> {e[k]!r}')
            s = source(e); print('    the source there reads: ' + (s[0].strip() if s else '(no source file)'))
            if e['id'] in FORBIDDEN:
                ok = e['id'] == 'ExportedReceiver' and e['file'] == 'src/main/AndroidManifest.xml' and o['message'] == e['message'] \
                    and '<receiver' in ''.join(s[:1]) and 'android:name=".receiver.BackupBroadcastReceiver"' in ''.join(s[:1]) and (not e['quoted'] or 'BackupBroadcastReceiver' in e['quoted'])
                print('    contract-bound entry (CNTR-005): ' + ('the same receiver, moved in the manifest' if ok else 'NOT SHOWN to be the same receiver'))
                if not ok: bad.append('changed entry in a forbidden category: ' + show(e))
        for e, _ in added:
            if e['id'] in FORBIDDEN: bad.append('newly baselined in a forbidden category: ' + show(e))
        final = entries(a[1])
        if any(e['id'] in ('NewApi', 'ForegroundServiceType') for e in final): bad.append('NewApi or ForegroundServiceType in the baseline')
        if [e['file'] for e in final if e['id'] == 'ExportedReceiver'] != ['src/main/AndroidManifest.xml']: bad.append('ExportedReceiver is not the one manifest entry')
        m = re.match(r'(\d+) errors?/warnings?', note); n = int(m[1]) if m else 0
        if n != len(old): bad.append(f'lint did not find {n} baseline entries, the refresh removed {len(old)}')
        for e in final:
            if 'transforms/' in e['file']: bad.append('TRANSFORM path in an entry (row D20): ' + e['id'])
            elif re.search(r'^([A-Za-z]:|/)|Use' + r'rs/|App' + 'Data', e['file']): bad.append('machine path in an entry (row D20): ' + e['id'])
        print(f'entries {total[0]} -> {total[1]}: unchanged {kept}, changed {len(changed)}, removed {len(old)}, added {len(added)}')
else: sys.exit(__doc__)
for b in bad: print('STOP', b)
print(f'{mode}-exit={1 if bad else 0}')
sys.exit(1 if bad else 0)
```

<!-- file: s72.sh -->
```bash
# U-072: the plan's commands as functions. In every call, from the repository root:
#   export WORK=<the story's work folder>; . sdlc/artifacts/build/sprints/sprint-025/U-072/evidence/tools/s72.sh
unset MSYS_NO_PATHCONV
SP=sdlc/artifacts/build/sprints; W=$SP/sprint-025/U-072; E=$W/evidence; TT=$E/tools; LOG=$W/implementation-log.md
TL=$SP/sprint-025/U-071/evidence/tools; T=$SP/sprint-020/U-063/evidence/tools; T68=$SP/sprint-024/U-068/evidence/tools
R=app/build/test-results/testDebugUnitTest; JX=app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml
MD=app/build/intermediates/merged_manifests; MAP=app/build/outputs/mapping/release; LR=app/build/reports/lint-results-debug.xml
APKD=app/build/outputs/apk/debug/app-debug.apk; APKR=app/build/outputs/apk/release/app-release-unsigned.apk
NC='--no-build-cache --no-configuration-cache -Pandroid.builder.sdkDownload=false'   # the last one: AGP must never fetch an SDK package
PY='python -I -X utf8'
SRC='app k9mail-vendored metadata gradle gradlew gradlew.bat build.gradle settings.gradle gradle.properties'
BUILD="$SRC .github sdlc/artifacts/engagement/code-location.md DEVELOPMENT.md"
GA='^(BUILD |FAILURE|> Task :app:|exit=)|tests completed|FAILED$'
WR='^w: |^e: |[Ww]arning|WARNING|[Dd]eprecat|scheduled to be removed|will fail with an error|is not supported|error:'
LF='^(BUILD |FAILURE|exit=)|Lint found|listed in the baseline file|First failure|Wrote .*report'
[ -f settings.gradle ] && [ -d "$SP" ] || { echo "s72=STOP not at the repository root"; return 1; }
[ -n "$WORK" ] || { echo "s72=STOP WORK is not set"; return 1; }
SDK="$($PY $T68/sdk_dir.py | tr -d '\r')"; AAPT2="$SDK/build-tools/36.0.0/aapt2"
JDKBIN="$(command ls -d "/c/Program Files/Java/"jdk-25* | tail -n 1)/bin"
START=$(sed -n 's/^- START=\([0-9a-f]\{40\}\)$/\1/p' "$LOG" 2>/dev/null | head -n 1)

outside() { # <folder>: absolute, and neither it nor a parent is a repository
  local d r; d=$(cygpath -u "$1"); r=$(cygpath -u "$(git rev-parse --show-toplevel)")
  case "$d" in /?*) ;; *) echo "outside=no not absolute"; return 1 ;; esac
  case "$d/" in "$r"/*) echo "outside=no inside the repository"; return 1 ;; esac
  while [ "$d" != "$(dirname "$d")" ]; do [ -e "$d/.git" ] && { echo "outside=no a parent is a repository"; return 1; }; d=$(dirname "$d"); done; echo "outside=ok"; }
outside "$WORK" > /dev/null || { echo "s72=STOP WORK is inside a repository or not absolute"; return 1; }
mkdir -p "$WORK/logs" "$WORK/out" || { echo "s72=STOP WORK cannot be used"; return 1; }

# --- from the U-071 plan, 4.0 (gstate, rs, net, again, keeplog, base), shortened to this story ---
gstate() { local o f s pid cls; o=$("$JDKBIN/jps.exe" -l 2>/dev/null) || { echo "jps-failed stop"; return 1; }
  printf '%s\n' "$o" | tr -d '\r' | grep -iE 'gradle|KotlinCompileDaemon' | while read -r pid cls; do
    case "$cls" in
      *KotlinCompileDaemon) echo "kotlin-daemon recorded" ;;
      *GradleDaemon) f=$(command ls -t "$HOME"/.gradle/daemon/*/daemon-$pid.out.log 2>/dev/null | head -n 1)
        s=$(grep -oE 'Marking the daemon as (idle|busy)' "$f" 2>/dev/null | tail -n 1 | grep -oE 'idle|busy'); echo "gradle-daemon ${s:-unknown}" ;;
      *) echo "gradle-client-or-worker build" ;;
    esac; done; echo "gstate-end"; }
rs() { local f c p; git diff --cached --quiet -- "$@" || { echo "rs-refused: staged changes"; return 1; }
  for f in "$@"; do
    case "$f" in app/build.gradle|sdlc/artifacts/engagement/code-location.md) c=false ;; *) c=true ;; esac
    git -c core.autocrlf=$c restore --source=HEAD --staged --worktree -- "$f" || return 1
    [ "$(git hash-object "$f")" = "$(git rev-parse "HEAD:$f")" ] || { echo "rs-hash-differs $f"; return 1; }
  done; p=$(git status --porcelain -- "$@"); [ -z "$p" ] || { echo "$p"; return 1; }; echo "rs-ok $#"; }
net() { r=NO-LOG; [ -s "$1" ] || { echo "net=NO-LOG"; return 1; }; r=ok
  if grep -qiE '(status code|response code:?|HTTP/[0-9.]+):? *(401|403|429|5[0-9][0-9])([^0-9]|$)|too many requests|retry-after|(^|[^a-z])rate[ -]?limit(s|ed|ing|ations?|[ -]?(exceeded|reached)|[a-z]*(exception|error)|er +(rejected|denied|refused))?([^a-z]|$)|quota exceeded' "$1"; then r=REFUSED
  elif grep -qE '(Connect|Read|Connection|connect) timed out|Connection reset|UnknownHostException|No such host' "$1"; then r=FAULT
  elif grep -qE 'Could not (GET|HEAD|download|get resource)' "$1"; then r=OTHER; fi
  echo "net=$r $(tail -n 1 "$1" | grep '^exit=' || echo no-exit-line)"
  grep -E 'Could not (GET|HEAD|get resource)' "$1" | grep -oE "https?://[^' ]+" | sed -E 's#^https?://([^/]+)/.*/([^/]+)$#net-file \1 \2#' | LC_ALL=C sort -u
  [ $r = ok ]; }
again() { net "$1"; case $r in ok|FAULT) echo "again=yes" ;; *) echo "again=no $r"; return 1 ;; esac; }
keeplog() { local n=1; [ -s "$1" ] || { echo "keep=no missing or empty"; return 1; }; while [ -e "${1%.log}-attempt$n.log" ]; do n=$((n + 1)); done; mv -- "$1" "${1%.log}-attempt$n.log" && echo "keep=ok attempt$n"; }
lastrun() { local f; f=$(command ls -t "$WORK/logs" | head -n 1); [ -n "$f" ] && echo "$WORK/logs/$f"; }   # logs/ holds raw Gradle logs only
base72() { if [ -s "$WORK/$1-jacoco.xml" ] && [ "$($PY $TL/jacoco_class_lines.py "$WORK/$1-jacoco.xml" | tr -d '\r' | sha256sum)" = "$(tr -d '\r' < $E/$1-jacoco-classes.txt | sha256sum)" ]; then echo "base-ok $1"; else echo "base-MISSING $1"; return 1; fi; }

# --- every Gradle run ---
grun() { # <log name> <Gradle arguments>; GDIR: folder to run in (the copy), default the repository
  local n=$1 L g p d=${GDIR:-.}; shift; L=$WORK/logs/$n.log
  [ -e "$L" ] && { echo "grun=STOP this log exists: again and keeplog first"; return 1; }
  case " $* " in *refresh-dependencies*|*dependency-verification*|*" -F"*) echo "grun=STOP no refresh, no weaker verification (rulings 136, 138)"; return 1 ;;
    *write-verification-metadata*|*" -M"*) case "$n" in *-writer) ;; *) echo "grun=STOP writer mode"; return 1 ;; esac ;; esac
  p=$(lastrun); if [ -n "$p" ]; then net "$p" > /dev/null; case $r in ok|FAULT) ;; *) [ "$GO_AFTER" = "$(basename "$p")" ] || { echo "grun=STOP the last run ended with net=$r"; return 1; } ;; esac; fi   # GO_AFTER: only on the orchestrator's quoted decision
  [ -e "$WORK/out/PROBE-REFUSED" ] && [ "$GO_AFTER" != probe ] && { echo "grun=STOP the probe's download was refused; GO_AFTER=probe only on the orchestrator's quoted decision"; return 1; }
  g=$(gstate); printf '%s\n' "$g"; printf '%s\n' "$g" | grep -qE 'build$|busy|unknown|jps-failed' && { echo "grun=STOP a build is in progress or unknown"; return 1; }
  echo "started $(date -u +%Y-%m-%dT%H:%M:%SZ) $n"
  ( cd "$d" && ./gradlew --console=plain $NC "$@" ) > "$L" 2>&1; echo "exit=$?" >> "$L"
  echo "ended $(date -u +%Y-%m-%dT%H:%M:%SZ) $n"; net "$L"; }
gate() { git rev-parse HEAD > "$WORK/out/${1:?}-head"; grun "$1-gates" clean :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestReport :app:jacocoTestCoverageVerification :app:assembleRelease; }

# --- evidence ---
fresh() { local k=${1:?} f; shift; for f in "$@"; do rm -f -- "${E:?}/${k:?}-${f:?}"; done; }   # a failed tool must leave no file of an earlier attempt
ev_t() { local k=${1:?} b=$WORK/logs/I0-gates.log; fresh $k gates.txt cases.txt jacoco-inventory.json junit-totals.txt jacoco-packages.txt jacoco-classes.txt coverage.txt kotlin-warnings.txt javac.txt
  $PY $T/sanitize.py "$WORK/logs/$k-gates.log" $E/$k-gates.txt --grep "$GA"
  $PY $T/junit_totals.py $R > $E/$k-junit-totals.txt; cat $E/$k-junit-totals.txt
  $PY $T/junit_cases.py $R > "$WORK/out/$k-cases.raw"; $PY $T/sanitize.py "$WORK/out/$k-cases.raw" $E/$k-cases.txt
  cp $JX "$WORK/$k-jacoco.xml"; $PY $T/jacoco_pkgs.py $JX > $E/$k-jacoco-packages.txt
  $PY $T68/jacoco_inventory.py $JX $E/$k-jacoco-inventory.json; $PY $TL/jacoco_class_lines.py $JX > $E/$k-jacoco-classes.txt
  $PY $TL/cov_floors.py app/build.gradle $JX > $E/$k-coverage.txt; echo "cov-floors-exit=$?"
  [ $k = I0 ] && b=; $PY $TL/inv_check.py kwarn "$WORK/logs/$k-gates.log" ${b:+"$b"} > "$WORK/out/$k-kwarn.raw"; $PY $T/sanitize.py "$WORK/out/$k-kwarn.raw" $E/$k-kotlin-warnings.txt; tail -n 2 $E/$k-kotlin-warnings.txt
  $PY $TT/check72.py javac "$WORK/logs/$k-gates.log" ${b:+"$b"} > "$WORK/out/$k-javac.raw"; $PY $T/sanitize.py "$WORK/out/$k-javac.raw" $E/$k-javac.txt; tail -n 1 $E/$k-javac.txt
  { git grep --untracked -h "@Test" -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"; git grep -nE '^\s*@Ignore(\s|\(|$)' -- app/src/test; } > "$WORK/out/$k-count.txt"; head -n 1 "$WORK/out/$k-count.txt"; }
ev_apk() { local k=${1:?}; cp $APKD "$WORK/$k-debug.apk"; cp $APKR "$WORK/$k-release.apk"; $PY $TT/check72.py crc $APKD $E/$k-apk-crc-debug.txt; $PY $TT/check72.py crc $APKR $E/$k-apk-crc-release.txt; }
ev_b() { local k=${1:?} a f p
  fresh $k merged-debug.xml merged-release.xml configuration.txt configuration-norm.txt seeds-core.txt usage-core.txt services.txt apk-entries-debug.txt apk-entries-release.txt; ev_apk $k
  find app/build/generated/ksp -type f | sed 's#.*/generated/ksp/##' | LC_ALL=C sort > $E/$k-ksp-files.txt
  cp $MD/debug/processDebugManifest/AndroidManifest.xml $E/$k-merged-debug.xml; cp $MD/release/processReleaseManifest/AndroidManifest.xml $E/$k-merged-release.xml
  "$AAPT2" dump xmltree --file AndroidManifest.xml $APKD > $E/$k-manifest-debug.txt; "$AAPT2" dump xmltree --file AndroidManifest.xml $APKR > $E/$k-manifest-release.txt
  grep -oE '^([A-Za-z0-9_.$]+) -> \1:' $MAP/mapping.txt | sed 's/ -> .*//' | LC_ALL=C sort > $E/$k-kept-names-all.txt
  grep -E '^(com\.zegoggles\.smssync|com\.fsck\.k9|com\.google\.crypto\.tink|androidx\.work)\.' $E/$k-kept-names-all.txt > $E/$k-kept-names.txt
  $PY $T/sanitize.py $MAP/configuration.txt $E/$k-configuration.txt; $PY $TL/r8_check.py normalize $E/$k-configuration.txt $E/$k-configuration-norm.txt
  $PY $TL/r8_check.py core $MAP/seeds.txt $E/$k-seeds-core.txt; $PY $TL/r8_check.py core $MAP/usage.txt $E/$k-usage-core.txt
  $PY $TL/r8_check.py services $APKR $MAP/mapping.txt $E/$k-services.txt; cp $MAP/mapping.txt "$WORK/$k-mapping.txt"
  { for a in debug release; do f=$APKD; [ $a = release ] && f=$APKR; echo "$a $($PY $TL/r8_check.py zip-list $f $E/$k-apk-entries-$a.txt | tr -d '\r') size=$(stat -c %s $f) sha256=$(sha256sum $f | cut -d' ' -f1)"; done
    echo "mapping-lines=$(wc -l < $MAP/mapping.txt) kept-names=$(wc -l < $E/$k-kept-names.txt)"; } > $E/$k-apk.txt; cat $E/$k-apk.txt
  { command ls -1 $MAP; $PY $TL/r8_check.py rules $E/$k-configuration-norm.txt app/proguard-rules.pro; echo "rules-exit=$?"
    $PY $TL/r8_check.py closure $E/$k-manifest-release.txt $MAP/mapping.txt; echo "closure-exit=$?"; grep -E '^# (compiler|compiler_version|min_api):' $MAP/mapping.txt; } > $E/$k-r8.txt; grep -E 'exit=|^# min_api' $E/$k-r8.txt
  { for a in debug release; do f=$APKD; [ $a = release ] && f=$APKR; p=$("$AAPT2" dump resources $f | grep -A1 'xml/backup_descriptor$' | grep -o '(file) [^ ]*' | cut -d' ' -f2)
      echo "== $a"; "$AAPT2" dump xmltree --file "$p" $f | sed 's/^ *//'; done; } > $E/$k-backup-descriptor.txt; echo "backup-exclude=$(grep -c 'E: exclude' $E/$k-backup-descriptor.txt)"; }

# --- comparisons; every line with "exit=" must say 0 ---
eqf() { local x="${2##*/} vs ${1##*/}" q; [ -s "$1" ] && [ -s "$2" ] || { echo "$x exit=missing"; return 1; }; git -c core.autocrlf=false diff --no-index --quiet -- "$1" "$2"; q=$?; echo "$x exit=$q"; return $q; }
cmp_t() { local k=${1:?} p; for p in I0 $2; do sed 's/^files=[0-9]* //' $E/$p-junit-totals.txt > "$WORK/out/t-$p"; sed 's/^files=[0-9]* //' $E/$k-junit-totals.txt > "$WORK/out/t-$k"; eqf "$WORK/out/t-$p" "$WORK/out/t-$k"; eqf $E/$p-cases.txt $E/$k-cases.txt; done
  eqf "$WORK/out/I0-count.txt" "$WORK/out/$k-count.txt"
  echo "coverage vs I0:"; $PY $TL/r8_check.py cov-diff $E/I0-jacoco-classes.txt $E/$k-jacoco-classes.txt "$WORK/I0-jacoco.xml" "$WORK/$k-jacoco.xml"; echo "cov-diff exit=$?"
  $PY $TL/inv_check.py bound $SP/sprint-025/U-071/evidence/I0-coverage.txt $E/$k-coverage.txt; echo "bound exit=$?"
  echo "classes I0 $(wc -l < $E/I0-jacoco-classes.txt) $k $(wc -l < $E/$k-jacoco-classes.txt)"
  for p in $2; do git -c core.autocrlf=false diff --no-index -U0 -- $E/$p-coverage.txt $E/$k-coverage.txt | grep -E '^[-+]com' | sed "s/^/vs-$p /"; done; }
vcs() { $PY $TT/check72.py vcs "$WORK/$2-release.apk" "$WORK/$1-release.apk" "$(cat "$WORK/out/$2-head")" "$(cat "$WORK/out/$1-head")"; echo "vcs exit=$?"; }   # the one entry that holds the commit id
cmp_b() { local k=${1:?} p=I0 a f; for f in kept-names.txt kept-names-all.txt seeds-core.txt usage-core.txt apk-entries-debug.txt apk-entries-release.txt ksp-files.txt services.txt backup-descriptor.txt; do eqf $E/$p-$f $E/$k-$f; done
  for a in debug release; do $PY $TL/r8_check.py same-text $E/$p-merged-$a.xml $E/$k-merged-$a.xml; echo "merged-$a exit=$?"
    $PY $TT/check72.py manifest $E/$p-manifest-$a.txt $E/$k-manifest-$a.txt; echo "packaged-$a exit=$?"
    $PY $TT/check72.py crcdiff $E/$p-apk-crc-$a.txt $E/$k-apk-crc-$a.txt AndroidManifest.xml META-INF/version-control-info.textproto; echo "content-$a exit=$?"; done; vcs $k $p
  $PY $TL/r8_check.py compare $E/$p-configuration-norm.txt $E/$k-configuration-norm.txt | grep -v '^EQUAL'; echo "configuration-norm exit=${PIPESTATUS[0]}"
  grep -v '^#' "$WORK/$p-mapping.txt" > "$WORK/out/m-$p"; grep -v '^#' "$WORK/$k-mapping.txt" > "$WORK/out/m-$k"; eqf "$WORK/out/m-$p" "$WORK/out/m-$k"
  grep -hE '^(rules|closure)-exit=' $E/$k-r8.txt | sed 's/-exit=/ exit=/'; echo "so $(grep -o 'so=[0-9]*' $E/$k-apk.txt | paste -sd' ')"; }
cmp_a() { local k=${1:?} p=${2:?} a; for a in debug release; do $PY $TT/check72.py crcdiff $E/$p-apk-crc-$a.txt $E/$k-apk-crc-$a.txt META-INF/version-control-info.textproto; echo "content-$a vs $p exit=$?"; done; vcs $k $p; }
dexwhy() { local a k=${1:?}; mkdir -p "$WORK/out/dex"; for a in debug release; do echo "== $a: references"   # row D8; no Gradle
    $PY $TT/check72.py refs "$WORK/I0-$a.apk" "$WORK/out/refs-I0-$a" > /dev/null; $PY $TT/check72.py refs "$WORK/$k-$a.apk" "$WORK/out/refs-$k-$a" > /dev/null
    git -c core.autocrlf=false diff --no-index -U0 -- "$WORK/out/refs-I0-$a" "$WORK/out/refs-$k-$a" | grep -E '^[-+](class|field|method) '; echo "== $a: instructions"
    $PY $TT/check72.py code "$WORK/I0-$a.apk" "$WORK/$k-$a.apk" "$SDK/build-tools/36.0.0/dexdump" "$WORK/out/dex"; done; }
invariants() { local k=${1:?} a F M; for a in debug release; do F=$E/$k-manifest-$a.txt; M=$E/$k-merged-$a.xml
  echo "$k $a fgs=$(grep -A4 'android:name(0x01010003)="androidx.work.impl.foreground.SystemForegroundService"' $F | grep -c 'foregroundServiceType(0x01010599)=0x00000001') init=$(grep -c InitializationProvider $F) bbr-exported=$(grep -A2 'android:name(0x01010003)="com.zegoggles.smssync.receiver.BackupBroadcastReceiver"' $F | grep -c 'exported(0x01010010)=true') bbr-action=$(grep -A5 'android:name(0x01010003)="com.zegoggles.smssync.receiver.BackupBroadcastReceiver"' $F | grep -c '"com.zegoggles.smssync.BACKUP"') merged-fgs=$(grep -A6 'androidx.work.impl.foreground.SystemForegroundService"' $M | grep -c 'foregroundServiceType="dataSync"') merged-init=$(grep -c InitializationProvider $M) merged-bbr=$(grep -A6 'com.zegoggles.smssync.receiver.BackupBroadcastReceiver"' $M | grep -cE 'exported="true"|"com.zegoggles.smssync.BACKUP"') merged-min=$(grep -c 'android:minSdkVersion="24"' $M) merged-target=$(grep -c 'android:targetSdkVersion="35"' $M)"; done; }
greps() { grep -nE "compileSdkVersion|targetSdkVersion|minSdkVersion|versionCode" app/build.gradle; grep -n 'compileSdkVersion' k9mail-vendored/build.gradle; grep -n 'Werror' app/build.gradle | tail -n 1; grep -cE "buildToolsVersion|sdkDownload" app/build.gradle build.gradle; }
sdkls() { local d; for d in platforms build-tools system-images; do echo "== $d"; command ls -1 "$SDK/$d"; done; grep -E '^(Pkg.Revision|AndroidVersion.ApiLevel)=' "$SDK/platforms/android-37.0/source.properties" | tr -d '\r'; echo "android.jar $(sha256sum "$SDK/platforms/android-37.0/android.jar" | cut -d' ' -f1)"; }
lint_ev() { local k=${1:?} log="$WORK/logs/${2:?}.log"; fresh $k lint.txt lint-ids.txt; $PY $T/sanitize.py "$log" $E/$k-lint.txt --grep "$LF"; $PY $T68/lint_ids.py $LR > "$WORK/out/$k-lint-ids.raw"; $PY $T/sanitize.py "$WORK/out/$k-lint-ids.raw" $E/$k-lint-ids.txt; cat $E/$k-lint-ids.txt; echo "baseline-entries=$(grep -c '^ *<issue *$' app/lint-baseline.xml)"; }

lintcmp() { local a; for a in "$1" "$2"; do awk '$1 ~ /^[0-9]+$/{print $2, $1}' $E/$a-lint-ids.txt | LC_ALL=C sort > "$WORK/out/$a-ids"; [ -s "$WORK/out/$a-ids" ] || { echo "lintcmp=STOP no ids in $a"; return 1; }; done
  LC_ALL=C join -a1 -a2 -e0 -o 0,1.2,2.2 "$WORK/out/$1-ids" "$WORK/out/$2-ids" | awk -v a="$1" -v b="$2" '{print ($2==$3 ? "same" : $2==0 ? "NEW" : $3==0 ? "GONE" : "COUNT"), $1, a "=" $2, b "=" $3}'; }
wm_ev() { local k=${1:?} n; $PY $T/sanitize.py "$WORK/logs/$k-wm.log" $E/$k-warnings-all.txt --grep "$WR"
  sed -E 's/[0-9]{8,}/N/g' $E/$k-warnings-all.txt | LC_ALL=C sort -u > "$WORK/out/wm-$k"; n=$(grep -c "Properties should be assigned using" "$WORK/out/wm-$k"); echo "gradle-warnings=$n"; [ "$n" -gt 0 ] || echo "wm=BLIND"
  [ $k = I0 ] || { LC_ALL=C comm -13 "$WORK/out/wm-I0" "$WORK/out/wm-$k" | sed 's/^/NEW /'; LC_ALL=C comm -23 "$WORK/out/wm-I0" "$WORK/out/wm-$k" | sed 's/^/GONE /'; }; }

# --- the scratch copy (ruling 116, Record 17) ---
mkcopy() { # <name> <commit>: a new folder $WORK/copy-<name> with that commit's build files, no .git, no build output
  local D=$WORK/copy-${1:?} n m; outside "$D" || return 1; [ -e "$D" ] && { echo "copy=STOP it exists"; return 1; }
  mkdir "$D" && git -c core.autocrlf=false archive --format=tar "${2:?}" -- $SRC | tar -x -f - -C "$(cygpath -u "$D")" || { echo "copy=STOP archive"; return 1; }
  n=$(find "$D" -type f | wc -l); m=$(git ls-tree -r --name-only "$2" -- $SRC | wc -l); cp local.properties "$D/"
  echo "copy files=$n tracked=$m git=$(find "$D" -name .git | wc -l) outputs=$(find "$D" -type d \( -name build -o -name .gradle \) | wc -l) gradlew-cr=$(tr -cd '\r' < "$D/gradlew" | wc -c)"
  [ "$n" = "$m" ]; }
rmcopy() { case "${1:?}" in *[!a-z0-9]*) echo "rmcopy=STOP name"; return 1 ;; esac; outside "${WORK:?}/copy-${1:?}" || return 1
  rm -rf -- "${WORK:?}/copy-${1:?}"; [ -e "$WORK/copy-$1" ] && { echo "rmcopy=STOP still there"; return 1; }; echo "rmcopy=ok $1"; }
tstate() { # fingerprint of the checkout: HEAD, refs, index, tracked build files, ignored folders, the built outputs
  local f; echo "head $(git rev-parse HEAD)"; echo "refs $(git for-each-ref | sha256sum | cut -c1-16)"; echo "index $(git ls-files -s | sha256sum | cut -c1-16)"; echo "files $(git ls-files -z -- $BUILD | xargs -0 -n 200 sha256sum | sha256sum | cut -c1-16)"
  echo "porcelain [$(git status --porcelain --untracked-files=all -- $BUILD)]"; echo "ignored $(git status --porcelain --ignored -- . | grep '^!!' | sha256sum | cut -c1-16)"
  echo "elsewhere [$(git status --porcelain --untracked-files=all -- . ':!sdlc')]"; echo "gradlew-files $(find . \( -path ./.git -o -path ./app/build \) -prune -o -name gradlew -print | LC_ALL=C sort | tr '\n' ' ')"
  echo "outputs $(find app/build k9mail-vendored/build metadata/build -type f -printf '%p %s %T@\n' 2>/dev/null | LC_ALL=C sort | sha256sum | cut -c1-16)"
  for f in $APKD $JX; do [ -e $f ] && echo "$(basename $f) $(sha256sum $f | cut -c1-16) $(stat -c %Y $f)"; done; }

probe_setup() { # in copy-probe: level 37, one download host (Maven Central under the name Gradle uses), Robolectric's log on, the probe test
  local C="$WORK/copy-probe/app" g; g="$C/build.gradle"; sed -i 's/^sdk=29$/sdk=37/' "$C/src/test/resources/robolectric.properties"
  sed -i "s#^            includeAndroidResources = true\$#&\n            all { systemProperty 'robolectric.dependency.repo.url', 'https://repo.maven.apache.org/maven2'; systemProperty 'robolectric.logging.enabled', 'true' }#" "$g"
  cp $TL/U071ProviderProbeTest.java.txt "$C/src/test/java/com/zegoggles/smssync/mail/ssl/U071ProviderProbeTest.java"
  echo "level [$(grep '^sdk=' "$C/src/test/resources/robolectric.properties" | tr -d '\r')] one-host=$(grep -c "repo.url', 'https://repo.maven.apache.org/maven2'" "$g") probe-test=$(grep -c 'sdk_int' "$C/src/test/java/com/zegoggles/smssync/mail/ssl/U071ProviderProbeTest.java")"; }
probe_flag() { sed -i "s#^            all { systemProperty.*#&\n            all { jvmArgs '--add-opens=java.base/jdk.internal.access=ALL-UNNAMED' }#" "$WORK/copy-probe/app/build.gradle"; echo "flag=$(grep -c 'all { jvmArgs' "$WORK/copy-probe/app/build.gradle")"; }
probe_ev() { # <run name>: the results of that run in the copy; the test reports, not Gradle's log, hold Robolectric's messages
  local n=${1:?} D="$WORK/copy-probe/$R" C p x; C="$WORK/out/$n-cases.raw"
  ls "$D"/TEST-*.xml > /dev/null 2>&1 || { echo "run=$n no test report"; return 1; }
  echo "run=$n $($PY $T/junit_totals.py "$D" | tr -d '\r')"; $PY $T/junit_cases.py "$D" > "$C"
  x=$(grep -lE 'code: ?(403|429|5[0-9][0-9])|(403|429|5[0-9][0-9]) (for URL|Too Many)|Too Many Requests' "$D"/TEST-*.xml | wc -l); [ "$x" = 0 ] || date -u +%Y-%m-%dT%H:%M:%SZ > "$WORK/out/PROBE-REFUSED"
  echo "refusal-files=$x second-host-files=$(grep -lF 'maven-central.storage-download.googleapis.com' "$D"/TEST-*.xml | wc -l) lock-files=$(grep -lE "Couldn't create lock file|robolectric-download-lock" "$D"/TEST-*.xml | wc -l) out-of-memory-files=$(grep -lF OutOfMemoryError "$D"/TEST-*.xml | wc -l)"
  for p in 'jdk.internal.access' 'InaccessibleObjectException' 'IllegalAccessError' 'does not "opens"' 'does not "exports"' 'does not &quot;opens&quot;' 'does not &quot;exports&quot;'; do echo "pattern [$p] files=$(grep -lF -- "$p" "$D"/TEST-*.xml | wc -l)"; done
  $PY $TT/check72.py levels $E/I0-cases.txt "$C" app/src/test/java
  echo "failure types:"; grep -E ' (FAIL|ERROR)( |$)' "$C" | sed -E 's/.* (FAIL|ERROR) ?//' | LC_ALL=C sort | uniq -c | sort -rn; }
probe_rec() { # run | not-run <refused|timeout|level> : writes both evidence files whatever happened, from the parts out/probe-part-*
  local f="$WORK/out/I3-probe.raw"; case "$1" in run) echo "result=run" > "$f" ;;
    not-run) case "$2" in refused|timeout|level) echo "result=not-run reason=$2 recorded $(date -u +%Y-%m-%dT%H:%M:%SZ): nothing is known about the tests at SDK 37" > "$f" ;; *) echo "probe_rec=STOP reason"; return 1 ;; esac ;; *) echo "probe_rec=STOP result"; return 1 ;; esac
  [ "$1" = run ] && ! [ -s "$WORK/out/I3-probe2-cases.raw" ] && { echo "probe_rec=STOP no cases of the full run"; return 1; }
  cat "$WORK"/out/probe-part-* >> "$f" 2>/dev/null; [ "$1" = run ] && cat "$WORK/out/I3-probe2-cases.raw" > "$WORK/out/I3-pc.raw" || echo "result=not-run: no case ran at SDK 37" > "$WORK/out/I3-pc.raw"
  $PY $T/sanitize.py "$f" $E/I3-probe.txt && $PY $T/sanitize.py "$WORK/out/I3-pc.raw" $E/I3-probe-cases.txt && head -n 1 $E/I3-probe.txt; }

# --- commits ---
files72() { local k=${1:?} f t='gates.txt cases.txt jacoco-inventory.json junit-totals.txt jacoco-packages.txt jacoco-classes.txt coverage.txt kotlin-warnings.txt javac.txt apk-crc-debug.txt apk-crc-release.txt'
  local b='merged-debug.xml merged-release.xml manifest-debug.txt manifest-release.txt kept-names.txt kept-names-all.txt configuration.txt configuration-norm.txt seeds-core.txt usage-core.txt services.txt apk-entries-debug.txt apk-entries-release.txt ksp-files.txt apk.txt r8.txt backup-descriptor.txt'
  { echo $LOG; case $k in
    I1) echo app/build.gradle; for f in s72.sh check72.py; do echo $TT/$f; done; for f in start.txt sdk.txt version.txt warnings-all.txt lint.txt lint-ids.txt $t $b; do echo $E/I0-$f; done
        for f in $t $b compare.txt checks.txt warnings-all.txt inject.txt; do echo $E/I1-$f; done ;;
    I2) echo app/lint-baseline.xml; for f in $t compare.txt checks.txt pre-lint.txt pre-lint-ids.txt findings.txt baseline-account.txt update.txt lint.txt lint-ids.txt; do echo $E/I2-$f; done ;;
    I3) printf '%s\n' app/src/test/resources/robolectric.properties sdlc/artifacts/engagement/code-location.md DEVELOPMENT.md; for f in $t compare.txt checks.txt probe.txt probe-cases.txt; do echo $E/I3-$f; done ;;
    I4) echo .github/workflows/ci.yml; for f in $t compare.txt checks.txt yaml.txt ci-parity.txt ci-coverage.txt lint-ids.txt; do echo $E/I4-$f; done ;; esac; } | LC_ALL=C sort; }
stage72() { local k=${1:?} l e s n f; l="$WORK/out/$k-list"; e="$WORK/out/$k-expected"; s="$WORK/out/$k-staged"; git diff --cached --quiet || { echo "stage=STOP the index is not clean"; return 1; }
  files72 $k > "$l"; n=0; while read -r f; do [ -s "$f" ] || { echo "missing or empty $f"; n=1; }; done < "$l"; [ $n = 0 ] || { echo "stage=STOP files are missing"; return 1; }
  { grep "^$W/" "$l"; [ $k = I2 ] && echo app/lint-baseline.xml; } | xargs -n 100 $PY $TL/scan.py > "$WORK/out/$k-scan"; n=$?; [ $n = 0 ] && [ -s "$WORK/out/$k-scan" ] || { grep -v '^OK' "$WORK/out/$k-scan"; echo "stage=STOP scan"; return 1; }
  git status --porcelain --untracked-files=all -- $(cat "$l") | cut -c4- | LC_ALL=C sort > "$e"; LC_ALL=C comm -23 "$l" "$e" | sed 's/^/unchanged /'
  git add -- $(cat "$l") 2> /dev/null || { echo "stage=STOP git add"; return 1; }; git diff --cached --name-only | LC_ALL=C sort > "$s"
  [ -s "$s" ] && [ "$(cat "$s")" = "$(cat "$e")" ] || { echo "stage=STOP staged set differs"; return 1; }; echo "stage=ok listed=$(wc -l < "$l") staged=$(wc -l < "$s")"; }

# --- tools and resume ---
tools72() { local n=0 b f; while read -r b f; do [ "$(git hash-object "$f" 2>/dev/null)" = "$b" ] || { echo "tool-DIFFERS $f"; n=1; }; done <<LIST
c0d7be473761541285d9f4d07b66507d99aeedd1 $T/sanitize.py
f00abbea237465b2014fba23c989b5134aa66045 $T/junit_totals.py
e8bc12d93d8e3f87dd129b0a1d6a7a46914d6c4d $T/junit_cases.py
3cafc89d0ed9e0b57736471a444f0c6f674f60b9 $T/jacoco_pkgs.py
932ae9786c6ecfec0bac2de3a7dee27376f88680 $T68/sdk_dir.py
fc90292c488b1c4fd8492ad802f59fdfa17e900d $T68/jacoco_inventory.py
b595090d10fcf8f237e452e2d4d813257472855a $T68/lint_ids.py
e51fd0a265e60b93a008665d045081c5573361cd $TL/r8_check.py
522ea48bfc0a0d8cdf9f4b6edbbc95ce39345cc4 $TL/inv_check.py
6c8679cd79ce3129161da11e2aa15702236caa32 $TL/jacoco_class_lines.py
7af8647c9bef62c1d6d5975c658a601d8aa77ee5 $TL/cov_floors.py
4af9b32aa1c860a9d9706a2c3b6e8ed5eef05278 $TL/vm_proof.py
e505d41313a5ef252a9ff004be4dc6d11abdf10c $TL/scan.py
8e1c628f0ce9f0b0ed10c53ecb30d7e2a23824c4 $TL/U071ProviderProbeTest.java.txt
LIST
  [ $n = 0 ] && echo "tools=ok"; }
resume72() { local l; echo "head $(git rev-parse HEAD) start $START"; git log --format='%h %s' --grep='^U-072 S3-' $START..HEAD
  l=$(git log --format=%H --grep='^U-072 S3-' $START..HEAD | head -n 1); l=${l:-$START}; git log --format='%h %s' $l..HEAD -- $BUILD $LOG $E; echo "foreign-end"
  git status --porcelain --untracked-files=all -- $BUILD; echo "porcelain-end"; git diff --cached --quiet; echo "index exit=$?"; echo "gradlew-files $(find . \( -path ./.git -o -path ./app/build \) -prune -o -name gradlew -print | LC_ALL=C sort | tr '\n' ' ')"
  command ls -1d "$WORK"/copy-* 2>/dev/null; echo "copies-end"; tools72; l=$(lastrun); [ -n "$l" ] && net "$l"; gstate; tail -n 1 $LOG; }
```

## 7. Steps

`<k>` is the increment, `I0` to `I4`. "Log" is `implementation-log.md` in this story's folder. Raw output of a block goes to `$WORK/out/…` and into evidence through `sanitize.py`,
as written. Timestamps come from `date -u`. **An unexpected value is looked up in section 10 before anything else is done.**

### S3-I0 — Baseline (AC-1; SC-1 to SC-7; no tracked file changes)

1. **Extract the tools** (from this file; the one call that cannot source `s72.sh` yet):
   ```bash
   P=sdlc/artifacts/build/sprints/sprint-025/U-072; mkdir -p $P/evidence/tools
   python -I -X utf8 -c "import re,sys; t=open(sys.argv[1],encoding='utf-8').read(); [open(sys.argv[2]+'/'+n,'w',encoding='utf-8',newline='\n').write(b) for n,b in re.findall(r'<!-- file: (\S+) -->\n\x60{3}\w+\n(.*?\n)\x60{3}\n',t,re.S)]" $P/plan.md $P/evidence/tools
   git hash-object --no-filters $P/evidence/tools/check72.py $P/evidence/tools/s72.sh
   ```
   → the two blobs of 6.2. Another blob: extract again once; then D3.
2. **Open the log** with the Write tool. Its first lines: a title, then `- START=<git rev-parse HEAD>` on a line of its own (`s72.sh` reads it).
   The log's last line always names the next step.
3. **Start state** (one call):
   ```bash
   { date -u +%Y-%m-%dT%H:%M:%SZ; git rev-parse HEAD; git rev-parse --abbrev-ref HEAD
     grep -n '^status' $SP/sprint-025/U-071-*.md $SP/sprint-024/U-068-*.md; git log --format='%h %s' --grep='^U-071 S2-I14'
     grep -n 'com.android.tools.build:gradle:' build.gradle; grep -n 'org.robolectric:robolectric:' app/build.gradle; grep -n 'distributionUrl' gradle/wrapper/gradle-wrapper.properties; greps
     grep -rn "LOLLIPOP\|sdk = \[\?2[0-3]" app/src/test; echo "below-24-exit=$?"; grep -n 'reports.junitXml.required = true' build.gradle; grep -v '^#' gradle/gradle-daemon-jvm.properties
     for f in app/build.gradle app/lint-baseline.xml app/src/test/resources/robolectric.properties sdlc/artifacts/engagement/code-location.md DEVELOPMENT.md .github/workflows/ci.yml app/lint.xml gradle/verification-metadata.xml; do echo "$(git rev-parse HEAD:$f) $(git hash-object $f) $f"; done
     git grep -h "@Test" HEAD -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c "@Test"; git grep -nE '^\s*@Ignore(\s|\(|$)' HEAD -- app/src/test
     echo "components=$(grep -c '<component ' gradle/verification-metadata.xml) artifacts=$(grep -c '<artifact ' gradle/verification-metadata.xml)"; echo "baseline-entries=$(grep -c '^ *<issue *$' app/lint-baseline.xml)"
     git status --porcelain --untracked-files=all -- $BUILD; echo "porcelain-end"; tools72; gstate; } > "$WORK/out/I0-start.raw" 2>&1
   $PY $T/sanitize.py "$WORK/out/I0-start.raw" $E/I0-start.txt; sdkls > $E/I0-sdk.txt; cat $E/I0-start.txt $E/I0-sdk.txt
   ```
   → both stories `status: done` (if U-071 was closed without I14b, the orchestrator's ruling is quoted); its commits as printed, recorded, not counted; AGP `9.5.2`; Robolectric `4.18.1`; Gradle `9.9.2`; levels
   35, 24, 35, `1602`, vendored 35, `-Werror` line, `0` twice; `below-24-exit=1`; `toolchainVersion=25`; each file's two hashes equal and the six "before" blobs of section 5; the `@Ignore` lines (two known); nothing before
   `porcelain-end`; `tools=ok`; no build. SDK: the six platforms, `36.0.0` among the build tools, `Pkg.Revision=2`. Counts are read and recorded; none is a condition. **Rows:** D1, D2, D3, D4.
4. `grun I0-version --version`; `$PY $T/sanitize.py "$WORK/logs/I0-version.log" $E/I0-version.txt` → Gradle 9.9.2, "Daemon JVM" citing `gradle/gradle-daemon-jvm.properties`.
5. `grun I0-wm --warning-mode all clean :app:assembleDebug`; `wm_ev I0` → `exit=0`, `gradle-warnings=` above 0 (7 is orientation).
6. `gate I0`; `ev_t I0`; `ev_b I0`; `invariants I0`; `base72 I0`; `vcs I0 I0` (`ev_b` also keeps both APKs in the work folder). → `net=ok exit=0`; `failures=0 errors=0`, skipped not above 2; `vcs exit=0` (the entry has the form the tool expects); `cov-floors-exit=0`; `kwarn-exit=0` and `javac-exit=0`; `so=0` twice; `rules-exit=0`, `closure-exit=0`, `# min_api: 24`;
   `backup-exclude=4`; for both variants `fgs=1 init=0 bbr-exported=1 bbr-action=1 merged-fgs=1 merged-init=0 merged-bbr=2 merged-min=1 merged-target=1`; `base-ok I0`. Then `$PY $TL/inv_check.py bound $SP/sprint-025/U-071/evidence/I0-coverage.txt $E/I0-coverage.txt` → `bound-exit=0`. **Rows:** D11, D12.
7. `grun I0-lint :app:lintDebug`; `lint_ev I0 I0-lint`; `cp $LR "$WORK/I0-report.xml"`; `find app/build -name 'lint-results-debug*' | LC_ALL=C sort` into the log. → `exit=1` (pre-existing). The rule ids come from the XML report; the log says so (AC-1 (g)). **Row:** D14.
8. **Log:** SC-1 to SC-7 each with its check and result; F2's date and source; the figures of steps 3 to 7 by reference. No commit. `git status --porcelain` for this story's folder lists only the log and `evidence/`.

### S3-I1 — `compileSdkVersion 37` (AC-2 to AC-5)

1. `base72 I0` → `base-ok I0`; `git diff --stat $START HEAD -- $BUILD` empty: documents may have been committed since S3-I0, build files not. The hash of `app/build.gradle` is E1's "before". Apply **E1**. `git hash-object app/build.gradle` → "after"; `greps` → 37, 24, 35, 1602, vendored 35.
2. `gate I1`; `ev_t I1`; `ev_b I1`. **Rows:** D5, D6, D9, D13.
3. **Compare:** `{ cmp_t I1; cmp_b I1; invariants I1; } > $E/I1-compare.txt 2>&1; cat $E/I1-compare.txt; echo "bad=$(grep -c 'exit=[^0]' $E/I1-compare.txt) good=$(grep -c 'exit=0' $E/I1-compare.txt)"`
   → **`bad=0 good=31`**, eight `EXPECTED` lines (four values, two APKs), two `CHANGED AndroidManifest.xml` lines (a third `CHANGED` line for `version-control-info.textproto` if `HEAD` moved), `ALL EQUAL`, `so so=0 so=0`, the invariants as at S3-I0. `good` below 31 means a check did not run: D10. **Rows:** D7 to D12.
4. `grun I1-wm --warning-mode all clean :app:assembleDebug`; `wm_ev I1` → no `NEW` line; each `NEW` line is debt and goes into the log. Of the Kotlin warnings, every `NEW-WARNING` in `I1-kotlin-warnings.txt` likewise.
5. `sdkls > "$WORK/out/I1-sdk"; eqf $E/I0-sdk.txt "$WORK/out/I1-sdk"` → `exit=0`: nothing was downloaded. **Row:** D4.
6. **How a new javac warning and a `NewApi` finding look** (4.2). In a copy; the checkout is not touched:
   ```bash
   tstate > "$WORK/out/ts-a"; mkcopy inject HEAD && cp app/build.gradle "$WORK/copy-inject/app/build.gradle"
   printf 'package com.zegoggles.smssync;\n/** U-072 throwaway, only in the scratch copy. */\nfinal class U072Inject { static void f() { java.util.List l = new java.util.ArrayList(); l.add("x"); } }\n' > "$WORK/copy-inject/app/src/main/java/com/zegoggles/smssync/U072Inject.java"
   GDIR="$WORK/copy-inject" grun I1-inject :app:compileDebugJavaWithJavac
   $PY $TT/check72.py javac "$WORK/logs/I1-inject.log" > "$WORK/out/I1-inject.raw"
   printf 'package com.zegoggles.smssync;\n/** U-072 throwaway, only in the scratch copy. */\nfinal class U072Inject { static Object f() { return new android.app.NotificationChannel("a", "b", 3); } }\n' > "$WORK/copy-inject/app/src/main/java/com/zegoggles/smssync/U072Inject.java"
   GDIR="$WORK/copy-inject" grun I1-newapi :app:lintDebug; $PY $TT/check72.py three "$WORK/copy-inject/$LR" >> "$WORK/out/I1-inject.raw"
   $PY $T/sanitize.py "$WORK/out/I1-inject.raw" $E/I1-inject.txt; cat $E/I1-inject.txt
   rmcopy inject; tstate > "$WORK/out/ts-b"; eqf "$WORK/out/ts-a" "$WORK/out/ts-b"
   ```
   → `outputs=0 git=0 gradlew-cr=0`; both runs `exit=1`. **What counts for javac** are three lines (the tool's `javac-exit=1` proves nothing here, because the release variant is not compiled): `RAN :app:compileDebugJavaWithJavac`, the line `… U072Inject.java:3: warning: [unchecked] …`, `error: warnings found and -Werror specified`. **For lint:** one `STOP NewApi U072Inject.java:3 …`. Then `rmcopy=ok inject`; the fingerprint `exit=0`. **Rows:** D6, D17.
7. `{ git diff --numstat HEAD -- $BUILD; git diff -U0 HEAD -- app/build.gradle | grep -E '^[-+] '; greps; git diff HEAD -- app/build.gradle | grep -cE 'Xlint|SuppressWarnings'; } > $E/I1-checks.txt` → one file `1 1`, the two lines of E1, `0`.
8. Log entry; commit (section 8).

**Must hold:** gates green; the APKs differ in the manifest's four values only.

### S3-I2 — Lint at 37 and the baseline (AC-6, IC-2)

1. Hash of `app/lint-baseline.xml` is E2's "before". `grun I2-pre-lint :app:lintDebug` → `exit=1`; `lint_ev I2-pre I2-pre-lint`; `lintcmp I0 I2-pre`; `cp $LR "$WORK/out/I2-pre-report.xml"`.
   Then finding by finding: `$PY $TT/check72.py findings "$WORK/I0-report.xml" "$WORK/out/I2-pre-report.xml" > "$WORK/out/I2-f.raw"; $PY $T/sanitize.py "$WORK/out/I2-f.raw" $E/I2-findings.txt; cat $E/I2-findings.txt` → `findings-exit=0`.
   Every `NEW`, `GONE` and `COUNT` line of both goes into the log by name (AC-6 (a)); a `NEW` beside a `GONE` that differ only in a version number are named as one finding whose text changed. **Row:** D14.
2. `$PY $TT/check72.py three "$WORK/out/I2-pre-report.xml"` → `three-exit=0`. **Row:** D18, before any baseline is written.
3. **Refresh:** `git show HEAD:app/lint-baseline.xml > "$WORK/out/baseline-old.xml"`; `grun I2-update :app:updateLintBaseline`; `$PY $T/sanitize.py "$WORK/logs/I2-update.log" $E/I2-update.txt --grep "$LF|updateLintBaseline"` → `exit=0`. The task's name is recorded.
4. **Account:** `$PY $TT/check72.py baseline "$WORK/out/baseline-old.xml" app/lint-baseline.xml "$WORK/out/I2-pre-report.xml" "$WORK/I0-report.xml" app > "$WORK/out/I2-acc.raw"; $PY $T/sanitize.py "$WORK/out/I2-acc.raw" $E/I2-baseline-account.txt; cat $E/I2-baseline-account.txt`
   → `baseline-exit=0`. **Into the log:** the count before and after; each `REMOVED` entry with its reason (4.3); each `ADDED` id with its count, those marked `ONLY AT 37` apart; **each `CHANGED` entry with what changed and why** (the source moved, or lint words or quotes it differently), the receiver entry's rule line included; why `OldTargetApi` and `GradleDependency` are absent, if they are. **Rows:** D18, D19, D20.
5. `$PY $TL/scan.py app/lint-baseline.xml` → `OK`. **Row:** D20.
6. `grun I2-lint :app:lintDebug`; `lint_ev I2 I2-lint` → `exit=0`; no error in the ids; `NOTE LintBaseline: <n> errors were filtered out …` with `<n>` = `baseline-entries`; no `LintBaselineFixed`. **Row:** D21.
7. `gate I2`; `ev_t I2`; `ev_apk I2`; `{ cmp_t I2 I1; cmp_a I2 I1; } > $E/I2-compare.txt 2>&1`; the same `bad`/`good` line → `bad=0 good=14`.
8. `{ git diff --numstat HEAD -- $BUILD; grep -c 'id="NewApi"\|id="ForegroundServiceType"' app/lint-baseline.xml; grep -c 'id="ExportedReceiver"' app/lint-baseline.xml; git diff --stat HEAD -- app/lint.xml app/build.gradle; echo "suppression-end"; } > $E/I2-checks.txt`
   → only `app/lint-baseline.xml`; `0`; `1`; nothing before `suppression-end`. Log entry; commit. **Session B ends here** if the account has an `ONLY AT 37` line, a higher count or a changed entry in a forbidden category: the orchestrator reads it first (AC-6 (h)).

**Must hold:** `:app:lintDebug` exits 0.

### S3-I3 — Robolectric record, probe, documents (AC-7, AC-8)

**Probe first, before any edit:**
1. `git status --porcelain --untracked-files=all -- $BUILD` empty; `tstate > "$WORK/out/ts-c"`; `command ls -1 "$HOME/.m2/repository/org/robolectric/android-all-instrumented" > "$WORK/out/aa-before"`.
2. `mkcopy probe HEAD; probe_setup` → `outputs=0 git=0`; `level [sdk=37] one-host=1 probe-test=1`. **Row:** D36 for another value.
3. **Load the jar and prove the level:** `GDIR="$WORK/copy-probe" grun I3-probe1 :app:testDebugUnitTest --tests com.zegoggles.smssync.mail.ssl.U071ProviderProbeTest`; then
   ```bash
   { probe_ev I3-probe1 | sed -n '1,2p'; grep -ho 'U071-PROBE [^<]*' "$WORK/copy-probe/$R"/TEST-*U071ProviderProbeTest.xml; } > "$WORK/out/probe-part-1"; cat "$WORK/out/probe-part-1"
   command ls -1 "$HOME/.m2/repository/org/robolectric/android-all-instrumented" > "$WORK/out/aa-after"; grep -vxFf "$WORK/out/aa-before" "$WORK/out/aa-after" | sed 's/^/new-jar-folder /' >> "$WORK/out/probe-part-1"; tail -n 1 "$WORK/out/probe-part-1"
   ```
   → `refusal-files=0 second-host-files=0`, `U071-PROBE sdk_int=37`, `new-jar-folder 17-robolectric-16653203-i7`. The jar's size and its SHA-512 against its `.sha512` file go into the log. (The tool's level lines are not used here: the probe test is not in the sources it reads.) **Rows:** D22, D23, D36.
4. **The suite:** `rm -f -- "${WORK:?}/copy-probe/app/src/test/java/com/zegoggles/smssync/mail/ssl/U071ProviderProbeTest.java"`; `GDIR="$WORK/copy-probe" grun I3-probe2 :app:testDebugUnitTest`; `probe_ev I3-probe2 > "$WORK/out/probe-part-2"; cat "$WORK/out/probe-part-2"`.
   Either `exit=0` or `exit=1` is a result. `levels-exit=0`. The figure for SDK 37 is the `DEFAULT` line alone. **Rows:** D22 to D25, D36.
5. **With the flag,** only if one of the `pattern` lines counts above 0: `probe_flag` → `flag=1`; `GDIR="$WORK/copy-probe" grun I3-probe3 :app:testDebugUnitTest`; `probe_ev I3-probe3 > "$WORK/out/probe-part-3"`.
6. **Evidence and end, whatever happened:** `probe_rec run`, or `probe_rec not-run <refused|timeout|level>`; then `rmcopy probe; tstate > "$WORK/out/ts-d"; eqf "$WORK/out/ts-c" "$WORK/out/ts-d"; git diff --stat HEAD -- $BUILD`
   → the first line of the record; `rmcopy=ok probe`; `exit=0`; nothing after it. **Row:** D17. **Log:** the commands; how many cases ran at SDK 37 with what result, how many kept their pinned level, how many did not run; failing classes by name; flag needed or not; host, files and size of the download, or why there was none; the copy's `outputs=0`.

**Then the edits:**
7. The three "before" blobs; apply **E3a**, **E3b**, **E3c**; the three "after" blobs; numstat `4 4`, `2 2`, `1 1`. E3b's new line 82 holds only if S3-I2's account lists an `AndroidGradlePluginVersion` entry; if it does not, stop (D2).
8. **Record for AC-7 in the log:** (a) Robolectric 4.18.1 supports 24 to 37, and SDK 36 and 37 need Java 21: `https://robolectric.org/compatibility_table/` and `https://github.com/robolectric/robolectric/releases/tag/robolectric-4.18.1`, as quoted in the research record of 2026-11-21 (C15, C16), and the
   list in the resolved jar, read 2026-12-23 (F15; Scope Concern 6); (b) the reason the default stays at 29, design D6's three points, and the two alternatives declined; (c) the `@Config` list of step 9.
9. `{ git diff --numstat HEAD -- $BUILD; git diff -U0 HEAD -- app/src/test/resources/robolectric.properties | grep -E '^[-+][^-+#]'; echo "non-comment-end"; grep -n '^sdk=' app/src/test/resources/robolectric.properties; git diff -U0 HEAD -- DEVELOPMENT.md sdlc/artifacts/engagement/code-location.md | grep -E '^[-+][^-+]|^[-+]- '; grep -rnE "@Config\(.*(sdk|minSdk|maxSdk)" app/src/test | sed 's#^app/src/test/java/com/zegoggles/smssync/##'; } > $E/I3-checks.txt`
   → three files; nothing before `non-comment-end`; `8:sdk=29`; the three document lines before and after (one in `DEVELOPMENT.md`, two in `code-location.md`); then the `@Config` lines, every value of them 24, 29, 35, `N` or `Q`.
10. `gate I3`; `ev_t I3`; `ev_apk I3`; `{ cmp_t I3 I2; cmp_a I3 I2; } > $E/I3-compare.txt 2>&1` → `bad=0 good=14`. Log entry; commit.

**Must hold:** only comment lines in `robolectric.properties` and the three document lines changed; no trace of the probe.

### S3-I4 — CI step, parity run, final checks (AC-9 to AC-13)

1. "Before" blob; apply **E4**; "after" blob; numstat `2 2`.
2. **Parse:** `python -I -X utf8 -c "import sys, yaml; j = yaml.safe_load(open(sys.argv[1], encoding='utf-8'))['jobs']['build']; print('PyYAML', yaml.__version__); print('steps', len(j['steps'])); [print('name', s['name'], '| uses', s.get('uses'), '| run', (s.get('run') or '').strip()) for s in j['steps']]; print('runs-on', j['runs-on'])" .github/workflows/ci.yml > $E/I4-yaml.txt; cat $E/I4-yaml.txt`
   → `steps 7`; the third step with the new name and both packages; the actions `@v7`, `@v6`, `@v6`, `@v6`; both `./gradlew` commands unchanged; `ubuntu-22.04`. **Row:** D26.
3. **Parity run, from a clean tree: both commands of the workflow, as it has them, without `--continue`** (U-071's hand-over H-6): `grun I4-ci clean test lint jacocoTestReport assembleRelease`; `$PY $T/sanitize.py "$WORK/logs/I4-ci.log" $E/I4-ci-parity.txt --grep "$GA|Lint found|> Task :(k9mail-vendored|metadata):lint"`; `lint_ev I4 I4-ci` (its `I4-lint.txt` is not committed; remove it with `fresh I4 lint.txt`); then `grun I4-ci2 :app:jacocoTestCoverageVerification`; `$PY $T/sanitize.py "$WORK/logs/I4-ci2.log" $E/I4-ci-coverage.txt --grep "$GA"`
   → `exit=0` twice: the job would get past `lint` to its coverage step. AC-9 words the first command with `--continue`; where nothing fails the flag has no effect. **If the first run is red,** one more run with `--continue` shows every failing step (D27). The log lists `test`, `lint`, `jacocoTestReport`, `assembleRelease` each with its result, and says: the workflow has no `clean`, because its checkout is new; `sdkmanager` was not run; **the hosted run is "not reached"** (PO-B). **Row:** D27.
4. **Final gate:** `gate I4`; `ev_t I4`; `ev_apk I4`; `{ cmp_t I4 I3; cmp_a I4 I3; } > $E/I4-compare.txt 2>&1` → `bad=0 good=14`.
5. **Final checks:**
   ```bash
   { git log --reverse --format='%h %s' --grep='^U-072 S3-' $START..HEAD
     { git log --format= --name-only --grep='^U-072 S3-' $START..HEAD; git diff --name-only HEAD -- $BUILD; } | grep -v "^$W/" | grep . | LC_ALL=C sort -u; echo "changed-end"
     git log --format=%h --grep='^U-072 S3-' $START..HEAD -- build.gradle gradle settings.gradle gradle.properties gradlew gradlew.bat k9mail-vendored app/lint.xml app/proguard-rules.pro app/src/main app/src/test/java; echo "forbidden-end"
     git log --format='%h %s' --invert-grep --grep='^U-072 S3-' $START..HEAD -- $BUILD; echo "foreign-end"
     git diff --numstat $START -- $BUILD; git diff -U0 $START -- app/build.gradle | grep -E '^[-+] '; greps; command ls -1d "$WORK"/copy-* 2>/dev/null; echo "copies-end"; } > $E/I4-checks.txt; cat $E/I4-checks.txt
   ```
   → three subjects; six files (`.github/workflows/ci.yml`, `DEVELOPMENT.md`, `app/build.gradle`, `app/lint-baseline.xml`, `app/src/test/resources/robolectric.properties`, `code-location.md`); nothing before `forbidden-end`, `foreign-end` and `copies-end`; E1's two lines; 37, 24, 35, `1602`. **Row:** D28.
6. **Log, closing part:** count at `<start>` and at the end, equal; verification file unchanged and why (4.5); the debts; IC-1 (no caller edited), IC-2, IC-3 "the orchestrator's, optional"; the rollback (section 8); the hand-overs of section 14. Commit.
7. The hand-off message names every commit id of the story, S3-I4's included (no later log entry can hold it; the orchestrator's close-out records it, AC-13), and the debug APK's SHA-256.

## 8. Commits (SC-6; ruling 128)

`stage72 <k>` checks: clean index; every listed file exists and is not empty; hygiene scan; the staged set equals the changed listed files. It stages by explicit path and prints `stage=ok listed=<n> staged=<m>`. Then the message, written with the Write tool to `$WORK/out/msg-<k>.txt`:
the subject, a blank line, two to four lines (the change; what must hold and does; "Plan: U-072/plan.md, S3-<k>"), a blank line, the attribution line the developer's environment prescribes. `git commit -F "$WORK/out/msg-<k>.txt"`. The id goes to the top of the next log entry.
Never `--amend`, `-a`, `--no-verify`, `push`, `rebase`, `reset`, `revert`. A fault found after a commit is a further commit `U-072 S3-<k> fix: …`. **Row:** D29.

**Rollback (AC-13):** every commit of the story, later fixes included, newest first: `git revert --no-edit $(git log --format=%H --grep='^U-072 S3-' $START..HEAD)`, pushed normally. Not S3-I1 alone, because a baseline refreshed at 37 must not stay on a build at 35.
**It restores the start state,** the lint baseline included (its 26 entries, and with them the red lint of the start): tried in a clone with five commits, `git diff $START HEAD` over the build paths was empty. Two limits: a later story's edit of the same lines makes a conflict, and the revert also takes the log and the evidence out of the tree; they are then read in history. Nothing is needed on a device.

| k | Subject | Listed files |
|---|---------|--------------|
| I1 | `U-072 S3-I1: compileSdkVersion 37` | 70: `app/build.gradle`, log, 2 tools, 34 of S3-I0, 32 of S3-I1 |
| I2 | `U-072 S3-I2: lint baseline refreshed at compileSdk 37` | 22: `app/lint-baseline.xml`, log, 20 evidence files |
| I3 | `U-072 S3-I3: Robolectric level recorded, documents name compileSdk 37` | 19: three files, log, 15 evidence files |
| I4 | `U-072 S3-I4: CI installs platform android-37.0` | 19: `ci.yml`, log, 17 evidence files |

`files72 <k>` prints the exact list. The story file, this plan, the gate reports and other stories' files are never staged. An unchanged listed file is printed as `unchanged` and recorded.

## 9. Sessions and resume

| Session | Work | Runs | Ends with |
|---------|------|------|-----------|
| A | S3-I0, S3-I1 | 4 + 4 = 8 | the raise committed, or a stop with the evidence of what 37 changes |
| B | S3-I2 | 4 | lint green; the orchestrator can read the baseline account before the rest |
| C | S3-I3, S3-I4 | 3 + 3 = 6 | the story built |

**18 runs planned.** Conditional: probe with the flag (1), control run (1), lock-file repeat (1), one repeat after a network fault (1), parity run with `--continue` (1), writer pass with its enforced run and gate (3): up to 8. B and C can be one session unless S3-I2 step 8 ends B. For orientation, U-071 measured 144 to 213 s for a gate and about 60 s for lint.

**Hand-over state:** every started increment committed; index clean; no copy in the work folder; no build running; the log's last line names the next step.

**Start of every later session:** the call of 6.1, then `resume72`. Expected: the commits of this story so far; after them nothing before `foreign-end` and `porcelain-end` (documents the orchestrator commits elsewhere are normal; they move `HEAD` and with it only the commit id in the release APK, which `vcs` checks); `index exit=0`; `gradlew-files ./gradlew`, no second one; nothing before `copies-end`; `tools=ok`; the last run `net=ok` or `FAULT`; no build; the next step. Then `git hash-object --no-filters` of the two own tools (6.2) and `base72 I0`. **Row:** D30.

## 10. Decision table

"Stop" means: nothing further is edited or run; the tree is left as it is unless the row says otherwise; the log gets the verbatim output; the session reports.

| Row | Situation | Decision |
|-----|-----------|----------|
| D1 | U-071 or U-068 is not `done`; AGP, Robolectric or Gradle is not the version of step 3; the level lines or the below-24 search differ | Stop (SC-1, SC-2). An open I14b is acceptable only with the orchestrator's ruling quoted. The number of U-071's commits is recorded, not judged |
| D2 | A "before" blob of section 5 differs (for `app/build.gradle`: U-071's fix is missing or went differently), or an old text is not there exactly once | Stop. No edit is adapted; the planner re-derives it |
| D3 | A tool's blob differs after a second extraction, or `tools72` prints `tool-DIFFERS` | Stop |
| D4 | The platform or Build Tools are missing, `Pkg.Revision` is not 2, or the SDK listing changed; a foreign change on the build paths; a build in progress | Missing or changed: stop, fetch nothing (SC-3, product owner). Foreign change or build: wait or ask (SC-5) |
| D5 | **Compile level:** a compile error or a javac warning in `:app` at 37, an AAR check, or AGP naming another platform or asking for another DSL form | Stop; record it verbatim. The planner supplies the exact, behaviour-preserving edit (AC-3). `-Werror` stays, nothing is suppressed. An error that names `FingerprintManager` points to F9 |
| D6 | `kwarn-exit=1` or `javac-exit=1` for `did not compile` or `BLIND`; or the injected call at S3-I1 step 6 does not fail the build | Stop: the warning check proves nothing |
| D7 | A manifest differs beyond the four values, a merged manifest differs as text, or an invariant is not as listed | Stop (AC-4, CNTR-005) |
| D8 | `content-*` or an entry list differs beyond the manifest | Stop, after one diagnosis without Gradle: `dexwhy <k>` into the log, with the outcome of 4.1 named: new outside reference, changed code with equal references, or layout only. A new reference to a method or class that Android 7 to 16 does not have would crash there. **`vcs` not 0:** the release APK was built on another commit than recorded, or the entry has more than the id; stop. A changed dex is never waved through as "the new platform" |
| D9 | R8: a "missing class" error, or a `kept-names`, `seeds-core`, `usage-core`, `configuration-norm` or mapping line differs | Stop. Explained only if a member is now kept by name because `javap` shows the same method in a platform superclass at 37 and not at 35; the orchestrator accepts it line by line. `proguard-rules.pro` is not edited (AC-12); a missing class is expected to be F10's |
| D10 | `bad` above 0, or `good` below the number given | `bad`: the row of the line's subject. `exit=missing` or a low `good`: a check did not run; make the evidence again from the same outputs; if it stays, stop |
| D11 | A gate exits non-zero, totals, cases, count or `@Ignore` lines differ | Stop. At S3-I0: the start is not green. **Exception** (rulings 118, 122): "Couldn't create lock file … `.robolectric-download-lock`" at class level: one repeat through `again` and `keeplog`; a second time stops. The last gate must have every class run |
| D12 | `cov-diff` or `bound` not 0, or the class counts differ | Stop (rulings 131, 142, 154). `NOISE` and `LINE-NOISE` lines of `activity` are recorded. No floor is touched |
| D13 | A run fails on a **missing** checksum | AC-11's protocol: `rs gradle/verification-metadata.xml`; copy HEAD's file to `out/vm-old.xml`; `grun <k>-writer --write-verification-metadata sha256 --continue clean help test lint jacocoTestReport assembleRelease :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification`; `vm_proof.py` with 0 removed or altered and the configuration unchanged; `grep -c '<trust'` → `3`, `'<also-trust'` → `0`; each component named; `grun <k>-enforced :app:assembleDebug`; the increment's gate again. File and proof join the commit. A **mismatch** on a listed artifact: stop (possible tampering) |
| D14 | Lint: at S3-I0 or before the refresh another exit code than 1, no readable ids, or (S3-I0 only) an id U-071's last record does not have | Stop. Before the refresh new ids and higher counts are expected and named, not a stop; the three categories are D18 |
| D15 | A run is cut off: no `exit=` line | `net` first. Stop; in a later session one repeat through `again`; a second cut-off stops the story |
| D16 | A tool vanished, "bash.exe not found", a process killed without a visible reason | Stop and report (endpoint security). Work around nothing |
| D17 | A fingerprint before and after a copy differs, or `rmcopy` or `mkcopy` prints `STOP` | Differs: **stop**; compare the two files and report the line; restore nothing without a word from the orchestrator. Copy cannot be removed (a daemon holds a file): stop, name it; never kill a process |
| D18 | A finding in `NewApi`, `ExportedReceiver` or `ForegroundServiceType`, before or after the refresh; any other `STOP` line of `baseline` | Stop; `rs app/lint-baseline.xml` if it was refreshed. Such a finding is fixed at its site by an edit the planner supplies; if that would change behaviour, the story stops (Record 17) |
| D19 | The number of removed entries is not 8, or a stale entry's reason in 4.3 does not hold | Not a stop as long as `baseline-exit=0`: the tool has tied the number to lint's own "not found". Each entry is explained in the log |
| D20 | `TRANSFORM path` or `machine path`, or the scan hits the refreshed baseline | Rulings 159 (7) and 161: `$PY $TT/check72.py cut app/lint-baseline.xml` → `cut-exit=0`. It shortens the `file` attribute of such an entry to `transformed/…` and changes no other byte. Then steps 4 to 6 again. **Step 6 is the proof:** lint itself must still match the entry (`exit=0`, filtered count equal to the entries). If it does not, or the cut finds nothing, or the hit is in a message text: `rs app/lint-baseline.xml`, stop |
| D21 | Lint is not green after the refresh, or the filtered count is not the entry count | Stop; name the finding. Nothing is added by hand |
| D22 | **The probe's download fails** | **`refusal-files` above 0, or `net=REFUSED`:** D31, the session ends. Before it ends: `probe_rec not-run refused`, `rmcopy probe`, the fingerprint. Whether a later session tries again or commits this record is the orchestrator's decision. **A timeout or a lost connection:** one repeat (`again`, `keeplog`), not in the same minute; then `probe_rec not-run timeout`, and step 6 on. `second-host-files` above 0: the setting did not hold; stop |
| D23 | `sdk_int` is not 37, or no probe line | The copy's setting did not take effect: check the line, one repeat; else `probe_rec not-run level`, and step 6 on |
| D24 | A failing class is `PINNED` | One control run: set `sdk=29` in the copy, `grun I3-probe4 :app:testDebugUnitTest`. The same class fails: the copy differs from the checkout; the probe's figures count only for the others, and the log says so. It passes: recorded as found |
| D25 | `lock-files` above 0 | One repeat of that run (rulings 118, 122); a second time: recorded, those classes are "not measured". So are cases of a report with `OutOfMemoryError` |
| D26 | The YAML does not parse or shows other values | `rs .github/workflows/ci.yml`, apply E4 once more; else stop |
| D27 | A parity run is red | One run `grun I4-ci3 clean test lint jacocoTestReport assembleRelease --continue` to see every failing step; `lint`: record the ids. Stop |
| D28 | A final check differs | Stop. Orchestrator commits of documents are not a difference |
| D29 | `stage72` prints `STOP` | `missing`: find the step that did not write the file. `scan`: make the evidence again from the raw log. Index not clean: stop, someone else staged |
| D30 | `resume72` shows something else than section 9 says | Stop, except: a left-over copy after a killed session is removed with `rmcopy` and recorded |
| D31 | `net=REFUSED` on any run (rulings 136, 138, 144) | **The session ends.** No second run, no other mirror, no proxy, no download by hand. Log: the time (`date -u`), host and file name, the run. `grun` refuses from then on, after a refusal in the probe's reports too; a later session goes on only on the orchestrator's quoted decision, with `GO_AFTER=<name of that log>` (after the probe: `GO_AFTER=probe`) before the first run |
| D32 | `net=FAULT`: a timeout, a reset, an unknown host | One repeat in the session through `again` and `keeplog`; a second fault stops. `net=OTHER` or `NO-LOG`: stop |
| D33 | `clean` cannot delete a file | Stop; never kill a process, never delete by other means |
| D34 | `NEW` in `wm_ev`, or `NEW-WARNING` of Kotlin, or `NEW-NOTE` of javac | Not a stop: debt, listed in the log |
| D36 | `probe_setup`, `probe_flag` or `levels` prints another value than named | The copy is not what the probe needs. Remove it, make it again once; then `probe_rec not-run level`. An `UNKNOWN` class: the figures by level are not used; stop |
| D35 | Anything no row covers | Stop. The developer decides no scope question |

## 11. Self-test (ruling 73)

Rows 1 to 19 are iteration 1's; the rows whose tool changed were run again. Amendment A1's own rows are in A1.3.

Run on 2026-12-23 in a scratch folder outside the repository, in a clone of HEAD (`0a37e877`, for row 19 `d39a5592`). The clone's `app/build` was made up from U-071's committed evidence of I12 (881 cases, 452 classes, manifests, configuration, seeds) and small APKs linked with the real `aapt2` at 35 and at 37.

| # | Command | Must pass | Must stop |
|---|---------|-----------|-----------|
| 1 | `check72.py manifest` | two real APKs at 35 and 37; `I12-manifest-release.txt` against itself with the four values raised: exit 0 | a changed `exported`; `targetSdkVersion` 37; no change at all: exit 1 each |
| 2 | `check72.py crc`, `crcdiff` | same APK; only the manifest changed | one dex changed, made with the real `d8` |
| 3 | `check72.py refs` | lists `List.get` in one dex, `List.getFirst` in the other | the difference of the two lists is exactly this call |
| 4 | `check72.py javac` | same log | a new `[unchecked]` warning in the real compiler's wording; a task `UP-TO-DATE`; a log without any javac line (`BLIND`) |
| 5 | `inv_check.py kwarn` on a gate-form log | U-071's 31 warnings, same log | no warning (`BLIND`). A new warning is printed as `NEW-WARNING`, exit 0 |
| 6 | `check72.py three` | 33 findings, none in the three | one `NewApi`; an empty report (`BLIND`) |
| 7 | `check72.py baseline`, old file from `git show`, 33 findings | 26 to 51: 18 stay, 8 removed, 33 added; a finding `ONLY AT 37` named (changed entries: A1.3) | a `NewApi` entry; an entry nobody reported; a reported finding missing; the `ExportedReceiver` entry gone; a machine path |
| 8 | the real `javac` with `-Werror -Xlint:unchecked` against both `android.jar` files | | the injected call fails with exit 1 at both levels |
| 9 | lint's own classes | a path cut to `transformed/…/lint.jar` still matches; `ObsoleteLintCustomCheck` can be baselined | another transform folder in the path does not match; the two version messages do not (F14) |
| 10 | AGP's own classes | `37` gives `android-37.0`; the installed platform is found by it | `android-36` in a folder without it: not found |
| 11 | `ev_t`, `ev_b`, `cmp_t`, `cmp_b`, `invariants` | see A1.3, row 7 | a failed test, a lost class, a fall in coverage, a changed mapping, a changed dex, a manifest still at 35, a missing file |
| 12 | `grun`, `net`, `again`, `keeplog` with a stand-in for `gradlew` | normal run; repeat after `keeplog`; writer mode under `*-writer`; `GO_AFTER` with the right name | existing log; refresh; writer mode; any run after a 429; `GO_AFTER` with another name |
| 13 | `mkcopy`, `rmcopy`, `tstate`, `outside`, `rs` | 513 files, 513 tracked, `outputs=0 git=0 gradlew-cr=0`; fingerprint equal after the end | existing copy; a name with a path; a folder inside the repository; one byte added to `build.gradle` changes the fingerprint |
| 14 | `probe_ev` | counts, classes, `PINNED`, failure types | a report with "429 Too Many Requests" gives `refusal-files=1` |
| 15 | `files72`, `stage72`, `resume72` | 70, 22, 19, 19 files; `stage=ok listed=70 staged=70` | missing files; an address in an evidence file; an index that is not clean; a foreign commit on a build path is listed |
| 16 | `tools72`, `lintcmp`, `wm_ev`, `base72` | `tools=ok`; U-071's I0 against I12 gives one `NEW`, one `COUNT`; 7 Gradle warnings, no `NEW` | an empty ids file; a log without Gradle warnings (`BLIND`) |
| 17 | the edits of section 5 on HEAD's texts, and I14's edits before them | the blobs and numstats of section 5; the changed `ci.yml` parses, 7 steps | an old text that is not there exactly once ends the script |
| 18 | the extraction command of S3-I0 step 1 on this file | the two blobs of 6.2 | |
| 19 | the check blocks of S3-I0 step 3, S3-I3 steps 2, 5 and 9, S3-I4 steps 2 and 5, in the clone | the outputs the steps name (iteration 1's blocks; those changed by A1: A1.3) | |

**Faults this test found and that are corrected:** the file comparison printed the exit code of another command, so unequal files read as equal; the work folder was created before it was checked; one expected count (`add-opens`) missed a comment that holds the same word. **Not run:** every Gradle command, R8, lint, Robolectric, a real gate log of the new build. First shown by: gate of S3-I0 for all evidence functions, S3-I2 step 1 for lint's report, S3-I3 step 3 for the probe.

## 12. Risks

| # | Risk | Likelihood, effect | Covered by |
|---|------|--------------------|------------|
| R1 | A Kotlin or Java source does not compile at 37 (nullability, generics) | medium, one stop | D5; AC-3 |
| R2 | The new platform changes a call's target, and the app crashes on an older phone | low, severe | checksum comparison of the dex files (4.1), D8, lint's `NewApi` |
| R3 | R8 stops on the removed fingerprint classes | low, one stop | F10, D9 |
| R4 | The refresh hides more than it should | medium | exact match of added entries with the reported findings; changed entries shown attribute by attribute; the orchestrator reads the account before session C when it shows anything new (S3-I2 step 8) |
| R5 | Lint turns red again by itself when Google publishes a new AGP | **certain over time**, CI red | Scope Concern 3 |
| R6 | A refused download at the probe | medium | one process first; D22, D31; the story does not depend on the probe |
| R7 | The probe touches the checkout | low | copy without `.git`, fingerprint before and after, D17 |
| R8 | A check passes blindly | medium | controls in every search; `good` counts |
| R9 | U-071's I14b, its reviews or a fix change a file of section 5 | low | blobs in section 5, D2 |
| R10 | The baseline takes a machine path into the repository | low | scan before staging, D20 |
| R11 | The hosted CI fails on Linux for reasons this machine cannot show | likely at the first hosted run | Scope Concern 10; no CI result is claimed |

## 13. Scope concerns (**ruled: ruling 159**, Record 52: as proposed, except 4)

1. **AC-4 names two attributes; the build writes four (F6).** `platformBuildVersionCode` and `platformBuildVersionName` come from the same platform and change with it. *Proposed:* AC-4 and "packaged manifest differs only …" are read as these four.
2. **AC-3's example cannot happen, and one of its commands is blind.** (a) No platform API is marked for removal at 37 (F8). What can come needs a fix whose text nobody knows yet. *Proposed:* the developer stops and the planner supplies the edit (D5). (b) AC-1 (j) and AC-3 compare Kotlin warnings from a run with `--warning-mode all`; since ruling 141 they are read from the gate log instead, and that run gives Gradle's warnings only.
3. **"Lint green from then on" will not last (F14).** The baselined entry says "a newer version … than 9.5.2 is available: 9.5.3" or similar; the next release changes that text, the entry no longer matches, and `warningsAsErrors` makes lint and the CI step red. This story may add no `disable` and no line to `lint.xml`. *Proposed:* accept it, state it in the log, and give a later story the decision to switch `AndroidGradlePluginVersion` (and `GradleDependency`) off.
4. **Three texts become or stay wrong, and AC-12 does not allow them.** `code-location.md:82` ("`:app:lintDebug` fails both before and after …") is false after S3-I2. `app/build.gradle:153` says WorkManager 2.9.1 "is compatible with compileSdk 35". `DEVELOPMENT.md:57` and `:60` to `:62` still tell the reader to install platform 29. **Ruled:** the first is corrected here (E3b); the second by U-073, which raises that library; the third with the follow-up that ruling 20 keeps.
5. **AC-8 asks for an empty `git status --porcelain`.** The orchestrator's untracked files and this story's own log make that impossible. *Proposed:* the check covers the build paths, and a fingerprint of HEAD, refs, index, files, ignored folders and build outputs, equal before and after, stands for the rest.
6. **AC-7 (a) and SC-3 ask for sources read on the planning date.** Planning had no network. *Proposed:* the pages as quoted on 2026-11-21, with the resolved Robolectric jar (read 2026-12-23) as the stronger proof for the range. Or the orchestrator reads the two pages and the package list again before session C.
7. **If lint writes a machine path into the baseline** (for the finding in a library's `lint.jar`), it may not be committed. *Proposed:* the one-attribute cut of D20, tested against lint's own comparison. Lint knows a variable for the Gradle folder, so this is probably not needed.
8. **Flags beyond the story's commands:** the gates also run `clean` and the report task, and all runs carry the two cache flags and `sdkDownload=false`; the parity run has `clean` in front, because without it U-071's took 16 seconds and tested nothing. *Proposed:* accept.
9. **The SDK command-line tools are installed,** against SC-3 and design A8. Nothing here uses them; `sdkmanager` is not run. Recorded only.
10. **The first hosted CI run will probably stop at dependency verification.** The verification file lists AGP's `aapt2` for Windows only; a Linux runner needs the Linux file. That AGP picks it by operating system is from general knowledge, not tested. Older than this story. *Proposed:* belongs to item PO-B, before a pull request is opened.
11. **Thirteen criteria, one plan:** no split needed; recorded.

## 14. For the reviews, and hand-overs

- **Code review:** one build line; the baseline's diff read with `I2-baseline-account.txt`; the comment and the three document lines against Record 17 (no text says targetSdk is 37); the CI step.
- **Security review:** no `NewApi`, `ExportedReceiver` or `ForegroundServiceType` entry was added. **Four baselined findings concern TLS** (`CustomX509TrustManager` 2, `TrustAllX509TrustManager` 2, all present at 35): the review confirms that they are the known sites of the pinned-certificate code and that hiding them from lint is acceptable. Verification file unchanged; nothing downloaded into the SDK; the probe's jar came from Robolectric's own resolver, outside Gradle's verification (INT-004).
- **QA:** gates, lint and count again; `I1-compare.txt` with `bad=0 good=31`; the entry count of the baseline equal to lint's filtered count; the probe's figures as data, only for the cases that ran at SDK 37; IC-3 is the orchestrator's (`Pixel_9_Pro` only, `install -r`, never a gate).
- **U-073 (runtime libraries):** the line `app/build.gradle:153`; after the Lifecycle raise `ObsoleteLintCustomCheck` must be gone, and its baseline entry with it; every library raise can make baseline entries stale or lint red; any library that refers to the fingerprint classes (F9). **The cure for lint turning red at each plugin release:** text in A1.4.
- **The owner's item on the first hosted CI run (PO-B):** the Linux `aapt2` entry; text in A1.4.
- **The documentation item:** `DEVELOPMENT.md:57` and `:60` to `:62` (targetSdk 29; install platform 29).
- **Whoever next edits `k9mail-vendored/build.gradle`:** its line 20 says its level 35 "matches host project"; false after S3-I1.
- **targetSdk story (S5):** the probe's failing classes and the flag; the comment in `robolectric.properties` may then name the target level; `OldTargetApi`'s ignore; the rest of AC-2.
- **Part B:** whether `--add-opens=java.base/jdk.internal.access=ALL-UNNAMED` was needed.

## 15. Contracts

No contract is created, changed or newly reached; the story crosses no component boundary, so its empty `integration_contracts` is right. All eight contracts are `approved` (contract gate). **CNTR-MODERNIZATION-005** is checked by the invariants of every manifest comparison: the receiver stays exported with its action. For the others three facts, established by the contract gate: (1) no constant of the platform has a new value between 35 and 37, so nothing compiled into the app changes; (2) the TLS factory of CNTR-001 is in `k9mail-vendored`, which stays at 35; (3) any other effect on CNTR-001 to -004 and on the app-internal ports CNTR-006 to -008 would have to appear in a dex file, and those are compared.
**Integration points:** `app/build.gradle` `compileSdkVersion` → AGP → platform `android-37.0`; its `lint { baseline file('lint-baseline.xml') }` → the file S3-I2 writes (IC-2); `robolectric.properties` → every test without a pinned level; `ci.yml`'s `sdkmanager` step → the platform AGP then finds. Each is owned by the increment that edits it.

## 16. Constraints for the developer

1. Edit only what section 5 lists. Never: root `build.gradle`, wrapper, `gradle.properties`, `settings.gradle`, `k9mail-vendored/`, `app/lint.xml`, `proguard-rules.pro`, the manifest, any source or test, this plan, the story file.
2. No suppression of any kind; no floor, limit, `@Ignore` or `<trust>` entry touched; no hand edit of the baseline or the verification file, except D20 if ruled.
3. No refresh, no `sdkmanager`, no download by hand, nothing written to the SDK. No device, emulator or adb.
4. One Gradle run at a time; no background shells, `sleep` or polling. No process is killed, no daemon stopped.
5. Scratch scripts and copies only in the work folder; `outside` guards them.
6. No e-mail address, host name, user name or user-profile path in a repository file; raw logs stay in the work folder.
7. Local commits by section 8 only; no push.

## 17. Quality attributes (ISO/IEC 25010)

| Characteristic | Finding |
|----------------|---------|
| Functional Suitability | unchanged by intent; shown by byte-equal code and resources and the unchanged suite |
| Performance Efficiency | unchanged: same dex. The probe costs one large download and build time once |
| Compatibility | the level Part B's libraries need is available; minSdk 24 and targetSdk 35 stay; R2 covers older phones |
| Usability | not affected; no resource changes |
| Reliability | R2 is the one real danger of a compile-level raise; caught at the dex level, not only by lint |
| Security | verification enforced; no SDK download; TLS findings in the baseline named for review |
| Maintainability | lint is usable again for new findings, with the limit of Scope Concern 3; false texts corrected or handed over |
| Portability | CI installs the platform; the hosted run stays unproven (R11) |

## 18. Acceptance criteria to steps

| Criterion | Where |
|-----------|-------|
| AC-1 (a) to (l) | S3-I0: gates, JUnit, coverage, manifests, R8, APKs step 6; count, levels, versions step 3; lint step 7; warnings step 5; SDK step 3 |
| AC-2 | S3-I1 steps 1, 5, 7 |
| AC-3 | S3-I1 steps 2, 4, 6; 4.2; D5 |
| AC-4 | S3-I1 step 3; `I0-manifest-*`, `I1-manifest-*` are also REQ-017 AC-16's evidence |
| AC-5 | S3-I1 steps 2, 3 |
| AC-6, IC-2 | S3-I2 steps 1 to 8 |
| AC-7 | S3-I3 steps 7 to 9 |
| AC-8 | S3-I3 steps 1 to 6 |
| AC-9 | S3-I4 steps 1 to 3 (both workflow commands) |
| AC-10 | every gate step; S3-I4 steps 4, 6 |
| AC-11 | 4.5; D13; S3-I4 step 6 |
| AC-12, IC-1 | S3-I4 step 5; allowed lines with `code-location.md:82` (ruling 159) |
| AC-13 | section 8; S3-I4 steps 5, 6 |
| IC-3 | orchestrator, optional; else "not run (optional)" |

**Standards applied:** REQ-017 AC-14 (a) and AC-16, REQ-015 AC-13 as amended, design D5, D17 to D19. No conflict with an approved artifact was found apart from the texts named in section 13.

## 19. Artifacts consulted

| Artifact | Path | Purpose |
|----------|------|---------|
| Story U-072 | `sdlc/artifacts/build/sprints/sprint-025/U-072-compilesdk-37.md` | the work |
| DES-MODERNIZATION-014 | `sdlc/artifacts/design/modernization/DES-MODERNIZATION-014-toolchain-runtime-libraries-platform-level-design.md` | the sections named in 2 |
| REQ-MODERNIZATION-015, -017 | `sdlc/artifacts/requirements/modernization/` | the criteria named in 2 |
| CNTR-MODERNIZATION-005; status of 001 to 004 | `sdlc/artifacts/design/contracts/` | invariant; approval |
| Research record; quote supplement | `sdlc/artifacts/build/research/2026-11-21-latest-stable-versions.md`, `…/2026-11-21-u071-quote-supplement.md` | F2, F15 |
| Decision appendix | `sdlc/artifacts/build/feasibility/U-062/thunderbird-mail-libraries-feasibility-analysis.md` | Records 36 to 51 |
| U-071 plan, log, evidence, tools | `sdlc/artifacts/build/sprints/sprint-025/U-071/` | method, figures, tools |
| U-068 plan, log, tools; U-063 tools | `…/sprint-024/U-068/`, `…/sprint-020/U-063/evidence/tools/` | copy method, lint and JUnit tools |
| Build, test and document sources | listed in section 2 | text of every edit; integration points |

The three gate reports of this plan (`plan-review.md`, `contract-verification.md`, `expert-depth-check.md`) were read in full for Amendment A1. Not read in full: the design outside the named sections, REQ-016, -019, -020, CNTR-001 to -004 and -006 to -008 (through the contract gate's report), and the parts of the U-071 plan that section 2 does not name.

**Hygiene:** this file contains no e-mail address, host name, user name or user-profile path (checked with `scan.py`).

## Verdict

**PASS.** The change is one line, its effect is predicted to the byte, and each prediction has a check that was shown to fail on a wrong input. The two unknowns, what lint reports at 37 and whether every source compiles, stop at a named row. The scope concerns are ruled (159, 161); one reading is open (A1.5).

## Phase Completion Report
---
story_id: "U-072"
phase: "planning"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-072/plan.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "Iteration 1 with Amendment A1 after the plan gates: six blockers, one observation and all warnings answered. 18 Gradle runs in three sessions; no writer pass and no refresh."
---
