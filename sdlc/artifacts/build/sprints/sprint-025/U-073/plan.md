---
artifact_type: plan
story_id: "U-073"
gate_id: "planning"
checkpoint: "planning"
verdict: "PASS"
agent: "Solution Architect"
timestamp: "2026-12-27T01:26:21Z"
iteration: 4
amendment: "A3"
base_commit: "0c31586c"
contracts_verified:
  - CNTR-MODERNIZATION-004   # v9, approved; Rule 9, limits (10) and (11), by CR-027 before session 3 (rulings 240 (2), 241 (3), 242 (3))
risks_identified: 10
rulings_needed: "none; SC-1 to SC-6 are ruled (240), the amendments by 241, 242 and 244"
---

# U-073: Implementation Plan — the Runtime Libraries to Latest Stable, One Family at a Time

**In short.** No target of the story has moved since 2026-11-21. Seven increments (R, A, P, C, L0, L, W) in three developer sessions: 44 Gradle runs, of which the first is made, and after each gates run three short dependency reports. The production code does not change. Ruling 240 has decided all scope concerns: one test is changed at L0 (SC-1), and change record CR-027 is committed before session 3 (SC-2).

**What was run for this plan** (section 12). The versions C, L and W were already in the local Gradle cache, so the app's sources and tests were compiled and the whole test suite was run against them outside Gradle: 1220 tests on today's versions and on each of the three states, then 1225 with this story's tests. For Amendment A1 the whole of section 7 was run once against a stand-in for Gradle (12.4). **It is a forecast, not evidence for a criterion:** four libraries were stand-ins (12.2), and R, A and P were not tried at all.

Words used: *read* (in which source), *compiled*, *run outside the build*, *derived*, *general knowledge*. The increments' names are the design's. `E` is `sdlc/artifacts/build/sprints/sprint-025/U-073/evidence`.

---

## Amendment A1 (2026-12-26)

All three gates gave FAIL at the first round; rulings 240 and 241 bind this amendment. The text below is amended in place; this table is the only place that tells old from new. PR = plan review, CV = contract verification, DC = depth check.

| Finding | What has changed | Where |
|---|---|---|
| PR B-1: no fault run can start | `u classes` prints the arguments and nothing else, without a carriage return; `inj` and `W-again` were run against the stand-in: 57 (six times), 2, 10, 3 and 377 cases | T-1, T-2, 12.4 |
| PR B-2, CV B-1: differences missing | Section 3 written anew: each record, each increment, from the libraries' files. **The tool judges each line by that forecast** (`[as forecast]`, `[NOT-FORECAST]`, `[STOP]`); D8 split into stop, recorded, and no cause found. Resource numbers in the packaged manifest are read as names | 3, T-1, D8 |
| PR B-3, DC B-1: `db` can never agree; the state lasts 0.1 s | `u db` ends with `SUMMARY user_version=… entries=…`; run with U-083's `db`: `agree=yes`. IC-7 (c) by ruling 241 (2) | T-1, 9 |
| DC B-2, CV S-1: limit (10) untrue | One sentence from both gates' texts, each fact with its basis | 10 |
| CV S-2: shared threads touch Rule 9 | Limit (11) for CR-027 | 10 |
| PR S-1 | `state L0` knows the edited test; `resume73 L0` run: clean | T-1 |
| PR S-2: an interrupted increment | `u edit` and `u tests` say "is there already" on a second call. Every function takes a second name; the redo is a list of commands and was run | 7.0, D1, D12 |
| PR S-3: runs without a row | Rows for a failed verification, a coverage breach, Gradle in use, and "anything else"; D5 only with `cases` above 0 | 8 |
| PR S-4: the plain report | Out of the gates; three runs with `--configuration` after them | T-2, 7 |
| PR S-5, CV S-3 | Rulings written in; session 3 opens with a check for CR-027 and the changed sentence | 7, 11.2 |
| PR S-6 | `am start` with `-a android.intent.action.MAIN`, and the line `requesting permissions` | 9 |
| CV S-4 | One log search for steps 4, 5 and 7 | 9 |
| CV S-5 | Three places added to the close, the hits that stay are named | 10 |
| DC S-1 | The update over a waiting backup with the app closed | 9, step 2 |
| DC S-2, CV C-2 | A blocked network: a row in 2.6, a line in the log, step 5 | 2.6, 7.1, 9 |
| DC S-3 | `also-trust=` in `proof`, expected 0 | T-2, D6 |
| DC S-4 | Wait for the end of the `REGULAR` run after each change of a schedule | 9, step 6 |
| Ruling 241 (6) | `pub`: each added checksum against the published one; `commit73` refuses without it | T-1, T-2, D15 |
| Coulds taken | PR C-1 to C-8; CV C-1, C-3, C-4, C-5; DC C-1 (wording; the state block is a line in the log), C-2, C-3 | 2, 4, 7, 9 to 12 |

**Not taken.** DC C-1's second fault for the state block: it would prove a line of the app that no library change touches here; the log says that no test covers it. The observations of the gates ask for nothing (PR O-1 is said in 3; PR O-4 under SC-3).

**Found while section 3 was completed:** `androidx.core` moves **at L, to 1.13.1**, not at W to 1.12.0 as iteration 1 said: `savedstate-android` 1.4.0 asks for `core-ktx` 1.13.1 at run time (read in its `.module`). `annotation` 1.11.0 brings a licence file into the APK at A, so A does change the entry list.

---

## Amendment A2 (2026-12-26)

Second round: contract verification and depth check PASS, plan review FAIL on one point. Ruling 242 binds this amendment. Names as in A1; the numbers are those of the second pass.

| Finding | What has changed | Where |
|---|---|---|
| **PR B2-1, CV S2-5: `commit73` took a comparison that was cut off** | The report ends with a line `COMPLETE` that holds the blob of the verification file, and only if every file was compared well. `commit73` reads HEAD's file and the present one anew: one line for each added file, no other line, the same blob, each result `equal` or `not-published`, at least one `equal`; and `pub`'s own last line must be `published-exit=0`. Seventeen refused and three accepted cases run | T-1 (`complete`), T-2, 5, 6, D15, 12.4 |
| PR S2-1: a comparison that dies looks clean | `VERDICT` also gives `broken=` and `parts=<n>/12` | T-1, 7, D11 |
| PR S2-2: `[as forecast]` hides a surprise | **Each kept name that is gone is judged by itself;** a component's or the app's own name is `[STOP]`. **Each changed line of a rules section is printed and compared with the line forecast;** `-dontobfuscate` and the like are `[STOP]` wherever they stand | T-1, 3.5, 3.7 |
| PR S2-3: D3 before D4 and D5a | A failed dependency verification has its own row above all repeats, and `run` says `deps=FAILED: row D1a`; D3 only if the test task has run | T-2, 8 |
| PR S2-4: calls over ten minutes | The increment's block is three calls, W.2 four | 5, 7 |
| DC P2-1 | `bad73` as the gate gives it; its twelve texts run here: twelve right | 9 |
| DC P2-2, P2-5 | Step 2 starts with nothing left to back up; readings wait for `now installed version`; 0 is a failure only after `INCOMING` has ended | 9 |
| CV S2-1 to S2-3, DC P2-3; ruling 242 (3) | Limits (10) and (11) are the contract verification's sentences; (11) goes behind the sentence on every other run; no "ten" is changed | 10 |
| CV S2-4 | DES-MODERNIZATION-014, D1, second table, in the list for the close | 10 |
| Coulds | PR C2-1 (nothing equal is a stop), C2-2 (the number of manifest elements is judged), C2-3 (the APK is copied again), C2-4 (an answer that is no checksum is a fault); CV C2-1 to C2-4; DC P2-4 | T-1, 2.6, 7, 9, 10 |

**Not taken.** PR O2-1 (the tool asks a host that refused again in a later call): row D15 rules it out, and a memory of it in a file would be one more thing that can be wrong.

**Found while this was tried:** a second `u edit L0` refused instead of saying "is there already" (a part of the old text stands in the new one); the edits are now recognised by their blobs, all eight tried twice.

---

## Amendment A3 (2026-12-26)

**Why.** Session 1 stopped after I0's first run (row D13): the check for Kotlin warnings was blind. `gates` ran with `--warning-mode all`, and since Kotlin 2.4.21 that flag hides the compiler's `w: ` lines. Story U-071 had found this (ruling 141, hand-over H-13) and handed it to this story by name; iteration 1 did not take it up, and its trial of the check used a log made without the flag. Ruling 244 binds this amendment.

| What | Change | Where |
|---|---|---|
| The gates | Run without the flag. `run` refuses the flag in every run whose name does not end in `-wm`. `rec` ends with `rec=STOP` and `commit73` with `commit=STOP` if either check of the warnings is blind or fails | T-2, 7, D5a |
| Gradle's own warnings | A run of their own before the gates, `wm`: `clean :app:assembleDebug` with the flag, at I0, R, A, P, C, L0, L and W. Compared with the previous increment's record; `NEW` is debt, listed. Blind without the eight known lines | T-1 (`wm`), T-2, 7 |
| **AC-14 (f)** | At the six raises `wm` is the enforced `:app:assembleDebug`, as a run of its own, and then come the gates. **It proves:** with verification on, no writer mode and no network, every file that the debug build, its plugins and its processors resolve has the checksum the file lists. **The gates add** the unit-test and the release classpaths, the three reports each name one. **Neither covers** the lint classpath; `lint L0` and `lint W` do | 6, 11.2 |
| Records and their state | `wm` and `rec` write the blobs of the two build files and of the verification file into their records; `commit73` compares them with the files as they stand. It also asks for `vm-proof-exit=0` and `also-trust=0` (ruling 243 (1)) | T-2 |
| Lost rules | A lost or new rule that names the app, the mail library or a component of the manifest is `[STOP]` by itself (ruling 243 (2)) | T-1, 3.5 |
| L0 | Its block is cut into calls (ruling 243 (3)) | 7 |
| Android SDK | Every run has `-Pandroid.builder.sdkDownload=false`, as in U-072: the Android plugin never fetches an SDK package | T-2 |
| I0 | What of run 1 stays, and the commands for the rest | 7, "I0 again" |

**The two checks on real logs** (run for this amendment, none of them changed):

| Log | `ctx` | `kwarn` |
|---|---|---|
| This story, I0 run 1, with the flag | `kotlin-warnings=0`, `ctx=BLIND`, exit 2 | three tasks with `warnings=0`, `STOP BLIND`, `kwarn-exit=1` |
| U-087, `I2-gates`, without it | `kotlin-warnings=33 coroutineContext-in-the-workers=0`, `ctx-exit=0` | 2, 29 and 2 warnings; `kwarn-exit=0` |
| U-072, `I4-gates`, without it | 31, 0, `ctx-exit=0` | 2, 27 and 2; `kwarn-exit=0` |
| U-089, `I6-gate`, no compile of the tests | 2, 0, `ctx-exit=0` | `STOP did not compile: :app:compileDebugUnitTestKotlin`, exit 1 |
| U-087's log with one line for `BackupWorker.kt` and `coroutineContext` put in | 34, 1, `ctx-exit=1` | not asked |

So `ctx` alone could be satisfied by a partial log, and `kwarn` closes that gap; both are asked. **`wm`:** 10 warnings of 9 kinds, 8 of them assignments in the build files, on U-072's two `wm` logs; 12, 9 and 8 on this story's run 1; `BLIND` on U-087's gate.

### Every other known trap

Read for this: the plans, logs, reviews, QA records and story files of U-071 and U-072, BUG-039, rulings 80 to 177 of the decision appendix as far as they name these stories, a tool or a flag used here, and this story's own notes. "Holds" means: looked up in this plan and its tools for this table.

| Point | Stands in | This plan |
|---|---|---|
| The flag hides `w: ` lines; a count of 0 needs a warning in the same log | ruling 141, H-13, U-072 4.2 | **Changed now** |
| The Android plugin may fetch SDK packages by itself | U-072, concern 8 (ruling 159) | **Changed now** |
| Warnings of a skipped compile prove nothing | U-072 D6 | **Changed now:** `kwarn-exit=1` is a stop (D5a); it had no row |
| `clean` first and no build cache, else a gate tests nothing | U-072, concern 8; ruling 163 | Holds: `clean` in `wm`, `gates`, the writer; both caches off |
| A forced refresh meets the rate limit; a refusal ends the session, no second run, no other mirror | rulings 84, 136, 138, 144; 239 (8) | Holds: refused by `run`; D1 |
| Warm writer passes miss metadata that a cold cache needs; `cold_meta.py` sees POM relations only | rulings 80, 136; U-071 R-11 | Holds: D10, SC-3. **Said now:** a gap it cannot see is no proof of none |
| Added checksums compared with the published ones, before the entry stays | H-21, SR-1, Record 26 | Holds: `pub`, before the commit. A file published under another path is found through its `.module` |
| A writer pass that adds nothing | ruling 152 | Holds: `added entries` above 0 is asked, else D16 |
| The Linux `aapt2` entry; the first hosted run | H-6, BUG-039 item 6 | Not this story. No raise changes it |
| The lock file of Robolectric: one repeat | rulings 118, 122 | Holds: D3; every class must have run at each gates run (`ac23`, 121 files and more) |
| `AuthPreferencesTest`'s timing | BUG-039 item 11 | Holds: D3 |
| Coverage: falls, lost lines, vanished classes; new synthetic classes | rulings 131, 140, 142, 154 | **Changed now:** D9 says which `cov-diff` lines need more than a note |
| Coverage that moves by timing: thirty lines of the status row, ten of `MainViewModel`, five of `CredentialMigrationGate` | BUG-039 items 3, 4 | **Changed now:** named in D9, so that nobody stops or explains them away |
| Test helpers whose class name lacks "Test" count as covered code | BUG-039 item 10 | Holds: both new files have one class each, with "Test" in its name |
| `worker` has one spare line, `di` one, `calendar` two | H-7; I0's record | **Said now** in 11.1: inlined library code could use it up; a stop by D9 |
| Lint: a finding about a newer version is not ours; the cure is not built here | rulings 134, 167, 239 (5); U-072 F-1 | Holds: D7 |
| Lint is only seen working if it says how many entries the baseline filtered | U-072 R-6 | **Changed now:** asked at each lint record |
| `LintError` is ignored, so a lint check that crashes leaves no trace | U-072 SR-6 | **Said now** in 3.6: the new check library at P could crash unseen |
| `ObsoleteLintCustomCheck` gone after L; its two checks run again | ruling 134; H-6; U-072 O-3 | Holds: step L. The baseline is not edited, so its cut path is not touched |
| Lint must run with the network | 239 (5) | Holds |
| `app/build.gradle:153` names two wrong numbers | rulings 159, 239 (6) | Holds: edit W |
| A removed platform class (fingerprint) named by a library | U-072 F9 | Holds as far as run: R8 with the 37 platform passed on the libraries of C, L and W; P by the build |
| Hilt's fast-init form; no eager `JavaCompile` configuration; no `-Pdagger…` property | H-17, ruling 178 | Holds: `SwitchingProvider 18 18`; no build script line is added |
| One work folder; the previous coverage report must give the committed record | ruling 133 | **Changed now:** `resume73` compares it |
| An idle daemon is no build in progress; no process is ended | ruling 96 | Holds: only `BUSY` and a running wrapper count; D0 |
| Evidence must not survive a failed step | U-071 O-30 | Holds: `san` empties its target first; `rec=STOP empty record` |
| A tool that reads only its own summary line; exit codes swallowed by a wrapper | U-072 R-6; U-077 R-3 | Holds since A2: `broken=`, `parts=`; `run` is true only after `exit=0` |
| `clean` cannot delete a file; a tool vanishes, "bash.exe not found" (endpoint security) | U-072 D16, D33 | **Changed now:** named in D16 |
| Manifests: other line endings, new R8 section headers, moving resource numbers | Amendment A5 of U-071 | Holds: compared element by element, by coordinate, by name |
| Attribution line, explicit paths, no push, no amend | rulings 29, 128 | Holds: `commit73` |
| Six mutations again; M-A31; the 19 tests of U-074 and the later ones | rulings 34, 239 (2), (7) | Holds: C, W.4, `INTERNALS` |
| Mockito attaches itself (JEP 451), named for this story | H-15, ruling 156 | **Not built:** AC-22 allows no such line. To be placed: BUG-039 item 9 |
| Unused `auto-service`; eight assignments for Gradle 10 | H-18, H-19, BUG-039 items 1, 2 | Not built, for the same reason. `wm` counts the eight |
| TLS injections on the new test provider; the TLS floor on Android 11 | H-20, H-14, 239 (4) | Not built: no library here touches TLS. BUG-039 items 7, 8 |
| No check against a live advisory database | U-071 SR-9 | **Said now** in 11.3; the security review of this story could take it |
| The shrunk release build was never started on a device | U-087 SR-3 | **Said now** in 11.3: true for these libraries too |
| No unit test creates a worker through `HiltWorkerFactory` | U-087 | Holds: section 9, steps 4, 5 and 7 do, on the device |

---

## 1. Re-Resolution Record (AC-2, AC-4; D1a) — 2026-12-26

Read on 2026-12-26: GM = `https://dl.google.com/dl/android/maven2/<group path>/<artifact>/maven-metadata.xml`, MC = `https://repo1.maven.org/maven2/<group path>/<artifact>/maven-metadata.xml`, RN = `https://developer.android.com/jetpack/androidx/releases/<name>`.

| Coordinate | Today | Newest stable | Source | Newer, excluded (D1a rule 4) | Target |
|---|---|---|---|---|---|
| `androidx.core:core-role` | 1.0.0-beta01 | **1.1.0** (2025-03-12) | GM; RN `core` | none | stands |
| `androidx.annotation:annotation` | 1.1.0 (app), 1.7.1 (vendored) | **1.11.0** (2026-09-23) | GM; RN `annotation` | none | stands |
| `androidx.preference:preference` | 1.1.0 | **1.2.1** (2023-07-26) | GM; RN `preference` | 1.3.0-rc01 (listing of 2026-12-16) | stands |
| `kotlinx-coroutines-core`, `-android`, `-test` | 1.7.3 | **1.11.0** | MC; GitHub release 1.11.0 and `CHANGES.md` at that tag | 1.12.0-rc01 (listing of 2026-12-18) | stands |
| `lifecycle-runtime-ktx`, `lifecycle-viewmodel-ktx` | 2.6.2 | **2.11.1** (2026-11-18) | GM; RN `lifecycle` | 2.12.0-rc01 (listing of 2026-12-16) | stands |
| `work-runtime-ktx`, `work-testing` | 2.9.1 | **2.12.0** (2026-09-23) | GM; RN `work` | none | stands |
| `androidx.security:security-crypto` | 1.1.0 | 1.1.0 (listing of 2025-07-30) | GM; RN `security` | none | **unchanged** |
| `junit:junit` | 4.13.2 | 4.13.2 (listing of 2021-02-13) | MC | none | **unchanged** |
| `com.beetstra.jutf7:jutf7` | 1.0.0 | 1.0.0, the only version | MC | none | **unchanged** (CR-010) |

**No target moved; D1a changes nothing.** Google Maven's field `release` names the release candidate for Lifecycle and preference, and Maven Central's does so for coroutines: a tool that reads only that field picks a pre-release.

**A version that becomes stable during the build** (three candidates are out) is not taken: D1a judges on the planning date. The log notes it as a follow-up.

**Maintenance findings (AC-4).** `security-crypto`: "Deprecated all APIs in favour of existing platform APIs and direct use of Android Keystore" stands in the entries 1.1.0-alpha07 and 1.1.0-beta01 (read today). Its replacement is the owner's item PO-5/PO-F. JUnit: no release since 2021 on this line. jutf7: one version, 2011. `tink-android` 1.8.0 is not overridden. `security-crypto` itself does not move, but two libraries under it do: `annotation` at A, `collection` at L (its POM names both). No cipher library moves; IC-5 is the evidence on the device.

### 1.1 Constraints, by the vendors' own statements

| Constraint | Statement | Holds |
|---|---|---|
| Kotlin 2.4.21 with coroutines 1.11.0 | "Kotlin was updated to 2.2.20" (`CHANGES.md`, 1.11.0); its POM asks for `kotlin-stdlib` 2.2.20 (read in the cache). That a newer compiler reads it: **compiled** with 2.4.21, main and tests, no error | yes |
| Kotlin with Lifecycle and WorkManager | They ask for `kotlin-stdlib` 2.1.20 (read: `.module` files, POM) | yes |
| AGP 9.5.2, compileSdk 37 | AAR metadata (read): WorkManager 2.12.0 minCompileSdk 35, AGP 8.6.0; Lifecycle 2.11.1 minCompileSdk 34, AGP 8.1.1 | yes |
| minSdk 24 | WorkManager 2.12.0: 24 (read: its manifest, and RN "from API 23 to API 24"); Lifecycle 2.11.1: 23 | yes, WorkManager without margin |
| `:k9mail-vendored`: Java 8, compileSdk 35, minSdk 21 | annotation is a JVM jar. The classes of 1.10.0 are Java 8 class files (major 52, read); **1.11.0 was not in the cache.** Increment A's compile decides | checked at A |
| core-role 1.1.0, preference 1.2.1: minSdk 14, minCompileSdk 31 | the story's research; **not read again** | Gradle's own check at R and P decides |
| Gradle 9.9.2, JDK 25 | none of these libraries states a Gradle or JDK bound | nothing to check |

Gradle 9.9.4 is newer than the wrapper's 9.9.2 (the lint baseline holds that finding). It is a story S2 component: a follow-up (D1a rule 6).

---

## 2. What Each Raise Can Touch in This App

### 2.1 R — core-role

`RoleManagerCompat` of 1.0.0-beta01 is eight string constants and nothing else (read with `javap`); 1.1.0 adds `ROLE_SYSTEM_GALLERY`, and `ROLE_SMS` is still `"android.app.role.SMS"` (read in the published source). The compiler copies such constants into the app, so **the running app contains no code of this library.** Expected: no difference but the version on the classpath.

### 2.2 A — annotation

Annotations only. 1.11.0 "update[s] keep rules to allow shrinking items annotated with @DoNotInline" (RN), so the R8 configuration changes by that section. The app's runtime classpath has 1.8.1 today, by other libraries; it becomes 1.11.0.

### 2.3 P — preference

- **The lookup of callbacks** (read in `PreferenceFragmentCompat.java`, release source of 1.2.1): callback fragment, then parent fragments, then `getContext()`, then `getActivity()`. No fragment of the app implements the callbacks, so it still ends at `MainActivity`. New: if the context is the activity and returns `false`, the activity is asked **twice**. `MainActivity.onPreferenceStartScreen` returns `false` only for a screen that has a fragment, and then changes nothing (`:296-307`), so the second call has no effect (derived).
- **What comes with it** (read in the `build.gradle` files of the release commits): `activity-ktx`, `fragment-ktx`, `slidingpanelayout` 1.2.0, and through that `customview` 1.1.0, `transition` 1.4.1 and **`androidx.window` 1.0.0**. `fragment` and `activity` are 1.5.1 already.
- **The merged manifest gets two lines** from `androidx.window`: `<uses-library android:name="androidx.window.extensions" android:required="false"/>` and the same for `androidx.window.sidecar`. With `required="false"` a device without them installs and runs the app as before (general knowledge).
- **R8.** `androidx.window` refers to classes that only some devices have; R8 stops on a missing class **if reachable code names it** (general knowledge). The only way there is `PreferenceHeaderFragmentCompat`, which the app does not use. Another unused fragment under the same keep rule, `ListFragment`, is removed whole from today's release build (read in `usage.txt`), so this one should be too. **If R8 stops all the same, row D8:** AC-17 forbids a rule.

### 2.4 C — coroutines 1.7.3 to 1.11.0

| Point | Finding |
|---|---|
| The turn (`BackupTurn`, hand-over of U-086): fair, a cancelled waiter passes the lock on | **Read:** the two versions of `Mutex.kt` compared line by line. Same algorithm; the callback's signature and the documentation changed. The documentation of 1.11.0 now promises both: "suspended callers are resumed in first-in-first-out order"; "releases the lock if it was already acquired by this function before the CancellationException was thrown". **Run outside the build:** `BackupsWaitTest` (30), `WaitingBackupScreenTest` |
| `Job(parent)`, `invokeOnCompletion`, `complete()` (BUG-049) | 1.9.0 "Simplified the internal implementation of Job". **Run outside the build:** `HungConnectionTest` (10). A probe: the handler runs on the thread that cancels, as before |
| A dispatcher as a context key is deprecated | **Compiled:** no new Kotlin warning in main or test. The workers ask `currentCoroutineContext()`; the old binding would still warn "use withContext(...) inside doWork() instead" |
| `runTest` limit of 60 s; test API levels | 4 uses, all short. No removed name is used (compiled) |
| `SharedFlow` cancelled on both sides at once | A fix. The app's events flow gains by it |

### 2.5 L — Lifecycle 2.6.2 to 2.11.1

- **`ViewModel.clear()` has another name** (`clear$lifecycle_viewmodel`, read with `javap`). `MainViewModelTest` calls it by reflection: **that test fails, whatever this story does. SC-1.** The app does not call it.
- The `-ktx` artifacts are empty shells; the lint checks have moved into `lifecycle-runtime` (read). The keep rule for `LifecycleObserver` is gone (read: the two `proguard.txt`), so R8 names of library classes change.
- `DESTROYED` is final: moving on from it throws. Only the new test moves a registry, and it ends there.
- **What comes with it** (read in the `.module` files): `savedstate` 1.4.0, `collection` 1.5.0, `profileinstaller` 1.4.0, `core-viewtree` 1.0.0, `kotlinx-serialization-core` 1.7.3, and **`core` and `core-ktx` 1.13.1.**

### 2.6 W — WorkManager 2.9.1 to 2.12.0

Read in the library's sources (`work-runtime` 2.12.0, in the local cache), its AARs, and the release commit of `work-testing` 2.12.0 (`cbf5ea2a`, `libraryversions.toml`: `WORK = "2.12.0"`).

| Asked by | Point | 2.12.0 |
|---|---|---|
| U-067, A20 | Do `setProgress` and `setForeground` check for a cancellation? | In the test library no: both doubles still return a finished future, so mutation (b) keeps its value. **Run outside the build:** all six are caught |
| U-074 | A cancel, a replacement, a stop | `CANCELLED` is written by the cancel itself; `REPLACE` cancels and deletes; a stop goes back to `ENQUEUED` and keeps the progress (`CancelWorkRunnable`, `EnqueueRunnable`, `WorkerWrapper.resetWorkerStatus`) |
| U-074, U-076 | WorkManager's log lines | `Work [ id=…, class=…, tags={ … } ] was cancelled`: **`class=` is new** |
| U-075 | The system's stop for a worker in the foreground | Still ignored (`Processor.stopWork`: "Ignored stopWork"). **One exception is new: Android's time limit for a foreground service stops the worker** (`SystemForegroundService.onTimeout`; 2.9.1 has no such method). **SC-2** |
| U-075 | `TestForegroundUpdater`, `setForegroundUpdater` | there, unchanged |
| U-076 | The names read by reflection; `setDelegate`; the test driver; the synchronous task executor | all there. The driver has one new method |
| U-076 | `UPDATE` | keeps id, state, attempts, period count and enqueue time, and raises the generation by one. All errors go through the `Operation`. `NOT_APPLIED` still counts as success |
| U-076 R-5 | T6, T9, T31: is the state written when the worker thread is free again? | The wrapper is a coroutine now. **Run outside the build:** eight runs of the class, no failure |
| U-081 | Retry delay | the same reckoning, limit 5 h; `setBackoffForSystemInterruptions` stays off (`backOffOnSystemInterruptions == true` is needed) |
| U-083 L2 to L5 | One serial executor for readings, cancels and starts; `RUNNING` is written before `doWork`; a finished period sets `ENQUEUED`, attempt 0, period + 1 | unchanged (`StatusRunnable`, `trySetRunning`, `resetPeriodic`) |
| BUG-043 | An error in the worker factory | **`FAILED` only for one-time work. Periodic work goes back to `ENQUEUED` and waits for its next period** (read: `onWorkFailed`; run in a probe). So `REGULAR` and `CONTENT_TRIGGER` do not get stuck. With 2.9.1 the exception leaves the library and ends the process. **The other half: such an error is now silent** but for one line in the log; `doWork()` never runs, so the count of failed backups (U-089) does not see it. Section 10, close |
| nobody | A network that Android blocks for the app | **Counts as no network now** (2.12.0 follows `onBlockedStatusChanged` from Android 11 on; release notes of 2.11.1 and 2.11.2; run by the depth check in a probe). A running automatic backup is stopped (reason 7), goes back to `ENQUEUED` and starts again later; each such stop counts as an attempt. 2.9.1 let it run into a mail error. The contract names "constraints lost" as a stop already |
| BUG-045 | State and output | written in one transaction (`launch`), read in one query |
| BUG-049 | Who cancels a stopped worker's job | the thread that runs the cancel, through `awaitWithin`; never the main thread in the app |
| U-089 | `Result.retry() == Result.retry()` | true (`Retry.equals`: same class) |

**Four things nobody asked about:**

1. **Workers of the tests now run on the executor the test configures.** 2.9.1 ignored it (always `Dispatchers.Default`); 2.12.0 uses it for coroutine workers too. Every existing test configures **one** thread. Two overlapping workers in one test would block each other; run outside the build, no test has that.
2. **WorkManager's own tasks have lost their own threads.** In 2.9.1 they had a pool; now they share `Dispatchers.Default` with the workers, at least two threads, one for each processor core. A backup and a restore that both wait for the server hold two of them. **On a device with two cores a cancel would wait.** Run by the depth check: with two blocked runs a cancel took 14 ms on four threads and 5.4 s on two. SC-4; section 10, limit (11).
3. **Jobs live in a namespace of their own on Android 14 and later** (`androidx.work.systemjobscheduler`). The update moves them: migration 21 to 22 asks for a rescheduling, which cancels in both places. **On the device `cmd jobscheduler` needs `-n androidx.work.systemjobscheduler`.**
4. **The merged manifest loses six components and two actions** (read: both AARs): `SystemAlarmService`, `ConstraintProxyUpdateReceiver` and the four `ConstraintProxy$…` receivers. `RescheduleReceiver` stays and loses `TIME_SET` and `TIMEZONE_CHANGED`: a changed clock or time zone no longer starts the app's process for WorkManager. No sentence of a contract rests on that. The library's keep rules for workers are weaker (`-keepnames` instead of `-keep`); the app's three workers are reachable and keep their names (derived).

**androidx.core 1.9.0 to 1.13.1** (story U-089's code) comes at **L** on the runtime classpaths (2.5); the compile classpath goes from 1.8.0 to 1.12.0 at W (both derived from the `.module` files). The notes from 1.10 to 1.12 only add to the notification classes. `from(context)` takes the manager from the given context (read in 1.16.0). `BackupFailureNotificationTest` (18) passed outside the build with core 1.9.0 and with 1.16.0. The contract verification compared the calls of that story in 1.9.0, 1.12.0 and 1.13.1: the same on every level the app supports.

### 2.7 AC-20 (A16): going back

| Question | Answer | Where |
|---|---|---|
| Version of WorkManager's database | 2.9.1: **20**; 2.12.0: **24** | bytecode of `WorkDatabase_Impl`; `WorkDatabase.kt` |
| Can 2.9.1 open a database of version 24? | **Yes, by emptying it.** It is built with `fallbackToDestructiveMigration()`, which in Room 2.5.0 also allows a downgrade: all seven tables are dropped and made anew | bytecode of `WorkDatabase$Companion`, `RoomDatabase$Builder`, `RoomOpenHelper` |
| What is lost | the entries of WorkManager: what waits, retries, results; an interrupted restore is not resumed (its checkpoint stays, the entry that would use it does not); `REGULAR` begins anew, so a backup comes soon. Not the app's settings, records or credentials, which are in other files | read |
| Who registers the backups again | the app: `PackageReplacedReceiver` runs after `install -r` and registers `REGULAR` and the content trigger, if auto backup is on | read |

**Rollback cost of S4 on a device: "none"** (no clearing of app data, no password). Run by the depth check outside the build: 2.9.1 emptied a database of version 24 without a crash, and the app's own registration made `REGULAR` and `CONTENT_TRIGGER` anew. Not run on a device. Jobs left in the new namespace start the old build once each and find no entry (derived). Confirmed at W in the artifact that the build resolves (step W.3).

---

## 3. What Each Record Is Expected to Show

**How to read this section.** The same forecast stands in the tool (`MOVES`, `MANI`, `ENTRY`, `KEPT`, `RULES`), and `rec` marks each line of the comparison with the previous increment: `[as forecast]`, `[NOT-FORECAST]` or `[STOP]`; the last lines count them, with the comparisons that broke. The log names each `[as forecast]` group with its line here. What a `NOT-FORECAST` line needs: 3.7.

**What it rests on.** The versions: Gradle's rule (the highest requested version, constraints and BOMs included) applied outside Gradle to the published `.module` files and POMs. **For today's state this gives exactly the 83 and 133 coordinates of U-071's reports,** so the method holds; the seven other states are derived. Files, manifests and rules: read in the AAR or jar where it is cached, else in the release source. R8 names for C, L and W: the gate's R8 runner on today's app classes; for today's libraries it gives exactly today's 135 kept names.

### 3.1 Resolved coordinates (`coords`)

On all three runtime classpaths, but those marked (t) on the unit-test classpath only.

| | Moves | New | Gone | Release / unit test |
|---|---|---|---|---|
| R | `core-role` 1.0.0-beta01 to 1.1.0 | | | 83 / 133 |
| A | `annotation`, `annotation-jvm` 1.8.1 to 1.11.0 | | | 83 / 133 |
| P | `preference` 1.1.0 to 1.2.1; `customview` 1.0.0 to 1.1.0; `slidingpanelayout` 1.0.0 to 1.2.0 | `activity-ktx` 1.5.1, `fragment-ktx` 1.3.6, `collection-ktx` 1.4.2, `savedstate-ktx` 1.2.1, `lifecycle-livedata-core-ktx` 2.6.2, `transition` 1.4.1, `window` 1.0.0 | | 90 / 140 |
| C | `kotlinx-coroutines-` `core`, `core-jvm`, `android`, `bom`, (t) `test`, `test-jvm` 1.7.3 to 1.11.0; `kotlin-stdlib-jdk7`, `-jdk8` 1.8.20 to 1.8.0 (empty jars; the older coroutines asked for more) | | `kotlin-stdlib-common` | 89 / 139 |
| L0 | | | | the same |
| L | the ten `androidx.lifecycle` artifacts 2.6.2 to 2.11.1; `savedstate`, `savedstate-ktx` 1.2.1 to 1.4.0; `core`, `core-ktx` 1.9.0 to 1.13.1; `collection`, `-jvm`, `-ktx` 1.4.2 to 1.5.0; `profileinstaller` 1.3.0 to 1.4.0; `annotation-experimental` 1.3.1 to 1.4.0 | `lifecycle-common-jvm`, `lifecycle-runtime-android`, `-runtime-ktx-android`, `-viewmodel-android`, `-viewmodel-savedstate-android` 2.11.1; `savedstate-android` 1.4.0; `core-viewtree` 1.0.0; `kotlinx-serialization-` `core`, `core-jvm`, `bom` 1.7.3 | | 99 / 149 |
| W | `work-runtime`, `-ktx`, (t) `work-testing` 2.9.1 to 2.12.0; `room-common`, `room-runtime` 2.5.0 to 2.7.0; `sqlite`, `sqlite-framework` 2.3.0 to 2.5.0; `tracing` 1.0.0 to 1.2.0 (unit test: from 1.1.0); `annotation-experimental` 1.4.0 to 1.4.1 | `room-common-jvm`, `room-runtime-android` 2.7.0; `sqlite-android`, `sqlite-framework-android` 2.5.0; `concurrent-futures-ktx` 1.1.0; `tracing-ktx` 1.2.0 | `room-ktx`; `kotlin-stdlib-jdk7`, `-jdk8` | 102 / 152 |

Coroutines do not move at L or W, Lifecycle does not move at W (AC-11 (b)).

### 3.2 Components in the verification file (`comps`)

Added: **R 1, A 2, P 11, C 6, L 29, W 16; 995 becomes 1060.** They are the "moves" and "new" of 3.1 with their new versions, and two that only a compile classpath selects: `collection-ktx` 1.1.0 (P), `core` 1.12.0 (W). An `OTHER` line can come on top: a version that loses against a higher one, a BOM or parent whose metadata Gradle reads, or an artifact of the lint run. Its note says which kind; `(FOREIGN)` is row D6.

### 3.3 Manifests (`manifest`, `packaged`), both variants

| | Expected |
|---|---|
| R, A, C, L0, L | nothing. At L, `core`, `profileinstaller`, `savedstate` and the Lifecycle parts declare the same as before (compared element by element) |
| P | two `uses-library` elements, `androidx.window.extensions` and `.sidecar`, `required="false"`: 117 becomes 119 elements (the tool judges the number too) |
| W | **gone:** `SystemAlarmService`, `ConstraintProxyUpdateReceiver`, the receivers `ConstraintProxy$BatteryChargingProxy`, `$BatteryNotLowProxy`, `$StorageNotLowProxy`, `$NetworkStateProxy`, each with its filter and actions; and in `RescheduleReceiver` the actions `TIME_SET` and `TIMEZONE_CHANGED`. 119 becomes 98. **Stays:** the entries of `SystemJobService`, `SystemForegroundService`, `DiagnosticsReceiver`, `ForceStopRunnable$BroadcastReceiver` and Room's service |

**Numbers of resources.** The packaged manifest names a resource by number, and the number moves when a library brings resources: at L `core`'s six `ic_call_…` drawables move the app's icon from `@0x7f080062` to `@0x7f080068`. That is no difference: the tool reads the name of each number in the same APK's resource table and compares names. Its first line gives both counts (`rows that differ … by number, … by name`).

### 3.4 APK entries (`entries`)

| | Debug and release | Debug only (real names under `res/`) |
|---|---|---|
| R, L0 | nothing | nothing |
| A | `META-INF/androidx/annotation/annotation/LICENSE.txt` | |
| P | markers `META-INF/androidx.<…>.version` of `activity-ktx`, `fragment-ktx`, `lifecycle-livedata-core-ktx`, `savedstate-ktx`, `transition`, `window` | |
| C | nothing | |
| L | marker of `core-viewtree`; licence files of `lifecycle-common`, `collection` (and perhaps `collection-ktx`) | `drawable/ic_call_answer`, `_answer_low`, `_answer_video`, `_answer_video_low`, `_decline`, `_decline_low`; `drawable-hdpi-v4/notification_oversize_large_icon_bg.png`; `layout/ime_base_split_test_activity`, `ime_secondary_split_test_activity`: 438 becomes 447 |
| W | marker of `tracing-ktx`; the marker of `room-ktx` goes; perhaps the licence file of `room-common` | |

**Always possible, no difference:** the number of `classes*.dex` files in the debug APK; in the release the shortened names under `res/` (only their number is compared: 438, from L on 447) and R8's short names under `META-INF/services/`. A new entry under `lib/`, `assets/`, `kotlin/` or at the top is `[STOP]`. `-jvm` jars have no marker file, so nothing marks `collection` or `room-common`.

### 3.5 R8 (`kept`, `rules`, `names`)

**Judged one by one.** Each name that is gone, and each line of a section that is new or gone (comments are only counted). The forecast lines stand in `RULES`, taken from the libraries' own rule files, old against new: 3 lines at A, 11 at P, 6 at C, 28 at L, 19 at W. For the sections that are in today's build the old side was the same as R8's own output.

| | Sections of the configuration | Kept names |
|---|---|---|
| R, L0 | nothing | 135 |
| A | `androidx-annotations.pro` changes (the rule for `@DoNotInline`) | 135 |
| P | new: `window`, `transition`; `preference` keeps its text; `aapt_rules.txt` may gain classes named in the new layouts of `preference` (not read) | 135 (derived) |
| C | `coroutines.pro` of `core-jvm` changes, that of `android` not | 135 |
| L | `lifecycle-runtime` changes (the rule for `LifecycleObserver` is gone); new: `kotlinx-serialization-common.pro`, `kotlinx-serialization-r8.pro`. `core`, `lifecycle-viewmodel`, `-savedstate`, `savedstate` keep their text | 105: 30 gone, all of `androidx.activity`, `.fragment`, `.lifecycle`, `.savedstate` and Hilt's `ViewComponentManager$FragmentContextWrapper` |
| W | `work-runtime`, `room-runtime` change; new: `tracing`; `aapt_rules.txt` loses the six components of 3.3 | 96: 9 gone: the seven classes under `systemalarm`, `ArrayCreatingInputMerger`, `CombineContinuationsWorker` |

From L on R8 names a section after the `-android` part (`lifecycle-runtime-android`); `rec` writes the library's old name into the evidence file, so that the text is compared and not the name. `mapping.txt`: 520 classes of the app and the mail library before and after, no `GONE`, `NEW` or `KEPT-NAME-LOST`; "another short name" is chance and only counted.

### 3.6 Everything else

- **Invariants, at every increment:** `fgs=1/1 init=0/0 bbr=1/1 min=1 target=1` twice, `so=0`, majors `61 61 52`, `SwitchingProvider 18 18`.
- **The app's own classes** (compiled for each state): none new, none gone; 32 of 138 Kotlin class files change at C by inlined library code, 36 differ at W. So a line counter can move by a few lines without any test failing (row D9).
- **Kotlin warnings, `w: ` lines in a gates log.** **33 at I0,** 2 in each main compile (`SmsDefaultRoleHelper.kt:111`, `:116`) and 29 in the tests (counted in my own compile of today's tree; U-087's gate has the same three numbers); 33 up to L; 37 at W. None new at C and L. **Two new ones at W**, in `MainViewModel.kt:206` and `:230`: "elvis operator (?:) always returns the left operand of non-nullable type 'WorkInfo'". Two in each variant, so four `NEW-WARNING` lines or two. Debt, recorded; the code is not changed. **Javac:** seven lines, six about the mail module's Java 8 and one about processor options, at every increment. No javac warning in any state under `-Werror -Xlint:unchecked`.
- **Lint.** Up to L0 as at I0. **At L `ObsoleteLintCustomCheck` goes:** lint skipped the checks of `lifecycle-runtime-ktx` 2.6.2 because they name a class that this lint no longer has (`KtLightModifierList`); the checks of 2.11.1, now in `lifecycle-runtime`, name only classes and methods that it has (every reference looked up in the lint jars of 32.5.2). So its baseline entry is unmatched (listed, left), and `RepeatOnLifecycleWrongUsage` and `UnsafeLifecycleWhenUsage` run again; the app calls `repeatOnLifecycle` in activities from `onCreate`, the right place, so neither is expected. **At P one new check library appears:** `lifecycle-livedata-core-ktx` 2.6.2 publishes lint checks (read in its `build.gradle`). Its source tests an object against `KtLightTypeParameter`, a class this lint does not have. Lint's own check of a library looks at method and field references only (read: `LintJarVerifier` of 32.5.2 visits these two kinds), so it should accept the library; and the check itself looks at calls that set a `LiveData`, of which the app has none. **So no finding is expected.** If lint reports the library all the same, that is a red lint caused by a raise: stop and report (AC-19, row D7); its jar is not in the cache and was not read. `app/lint.xml` ignores `LintError`, so if that check crashed it would leave no trace (U-072, SR-6).
- **Gradle's own warnings** (`wm`): 10 of 9 kinds, 8 of them assignments in the build files, at every increment (U-072's figures). No library of this story adds one.
- **What the enforced runs do not resolve:** the lint classpath. The next enforced look at it is `lint L0` (for R to C) and `lint W`.

### 3.7 A line that is `NOT-FORECAST`

First the cause, in this order: the tree of that classpath (`WORK/out/<K>-<configuration>-tree.txt`) for who asks for a coordinate; the marker's name, or the file inside the AAR in the local cache, for an APK entry; the header of the section in `WORK/out/<K>-conf` for a rule.

| What the cause is | What is done |
|---|---|
| A library of the raised family, or one that the tree shows below it, and the line is a coordinate, a marker or licence file, a file under `res/`, a rules section of that library, or the kept name of a class of that library | Recorded in the log with that cause. No stop |
| `FORECAST-NOT-SEEN`, or another version than forecast, with the tree showing why | The same |
| A rule that names a package of the app or of the mail library, `-dontshrink`, `-dontobfuscate`, `-dontoptimize`, or a keep rule for every class; a lost name of the app, of the mail library or of a component that Android starts by its name | The tool says `[STOP]` itself: row D8 |
| No cause found, or a library outside the family | Stop (row D8) |

---

## 4. The Tests

### 4.1 New tests

| Class | Tests | On 2.6.2 / 2.9.1 | On 2.11.1 / 2.12.0 |
|---|---|---|---|
| `activity/MainActivityFlowCollectionStopTest.kt` (AC-9; L0) | 2: assertions (1) to (3); assertion (4) | passed outside the build | passed outside the build |
| `service/RecordedWorkStateTest.kt` (AC-24; W) | 3: the probe; (i) cancel; (ii) replace | passed; old entry `gone`, no window line | passed; the same states |

`MainActivity` can be mocked (AC-9 (d) is not needed). **AC-24's probe has its answer:** the foreground request runs through WorkManager's own code under Robolectric ("Moving WorkSpec … to the foreground"), and the backup reaches its upload. In (ii) the test also asserts the new run's line `waiting for another backup to finish`.

**Count:** 1220 at the start; 1222 after L0; 1225 after W; 2 skipped. SC-1's edit changes no number.

#### F-1 `app/src/test/java/com/zegoggles/smssync/activity/MainActivityFlowCollectionStopTest.kt`

```kotlin
package com.zegoggles.smssync.activity

import android.os.Looper
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.coroutineScope
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.preferences.SecretStore
import com.zegoggles.smssync.scheduler.BackupScheduler
import com.zegoggles.smssync.service.state.FlowSyncStateRepository
import com.zegoggles.smssync.service.state.SyncEvent
import kotlinx.coroutines.Job
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.mockito.Mockito.`when`
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

/**
 * U-073 (REQ-MODERNIZATION-016 AC-10; design DES-MODERNIZATION-014, S4, increment L0): what
 * [MainActivityFlowHelper.startCollection] collects reaches the main screen while the screen is started, not
 * while it is stopped, and the collection ends with the screen.
 *
 * The activity is a mock whose lifecycle is a [LifecycleRegistry] that the test moves; the view model and the
 * repository are the real ones. Events are used, not states: a state flow repeats its last value for each new
 * collector, the events flow does not, so an event that was emitted while nothing collected stays away.
 */
@RunWith(RobolectricTestRunner::class)
class MainActivityFlowCollectionStopTest {

    private val repository = FlowSyncStateRepository()
    private lateinit var activity: MainActivity
    private lateinit var lifecycle: LifecycleRegistry

    @Before
    fun setUp() {
        activity = Mockito.mock(MainActivity::class.java)
        lifecycle = LifecycleRegistry(activity)
        `when`(activity.lifecycle).thenReturn(lifecycle)
        val viewModel = MainViewModel(RuntimeEnvironment.getApplication(), repository,
            Mockito.mock(BackupScheduler::class.java), Mockito.mock(SecretStore::class.java))

        moveTo(Lifecycle.State.CREATED)
        MainActivityFlowHelper.startCollection(activity, viewModel)
        idle()
    }

    @Test
    fun events_reachTheScreenOnlyWhileItIsStarted() {
        moveTo(Lifecycle.State.STARTED)
        emit(SyncEvent.ThemeChanged)
        assertWithMessage("(1) events that reached the started screen").that(received())
            .containsExactly(SyncEvent.ThemeChanged)

        moveTo(Lifecycle.State.CREATED)
        emit(SyncEvent.AccountAdded)
        assertWithMessage("(2) events that reached the screen until after it was stopped").that(received())
            .containsExactly(SyncEvent.ThemeChanged)

        moveTo(Lifecycle.State.STARTED)
        emit(SyncEvent.AccountRemoved)
        assertWithMessage("(3) events that reached the screen until after it was started again").that(received())
            .containsExactly(SyncEvent.ThemeChanged, SyncEvent.AccountRemoved).inOrder()
    }

    @Test
    fun theEndOfTheScreen_endsTheCollection() {
        moveTo(Lifecycle.State.STARTED)
        val scope = lifecycle.coroutineScope.coroutineContext[Job]!!
        assertWithMessage("coroutines of the screen that wait for its states or collect").that(scope.children.count { it.isActive })
            .isEqualTo(2)

        moveTo(Lifecycle.State.DESTROYED)
        emit(SyncEvent.AccountAdded)

        assertWithMessage("(4) the scope of the screen is cancelled").that(scope.isCancelled).isTrue()
        assertWithMessage("(4) coroutines of the screen left").that(scope.children.count()).isEqualTo(0)
        assertWithMessage("(4) events that reached the ended screen").that(received()).isEmpty()
    }

    private fun moveTo(state: Lifecycle.State) {
        lifecycle.currentState = state
        idle()
    }

    private fun emit(event: SyncEvent) {
        assertWithMessage("precondition: the event was taken").that(repository.tryEmitEvent(event)).isTrue()
        idle()
    }

    /** The arguments of all calls of [MainActivity.onSyncEvent] so far, in their order. */
    private fun received(): List<Any?> = Mockito.mockingDetails(activity).invocations
        .filter { it.method.name == "onSyncEvent" }.map { it.arguments.single() }

    private fun idle() = shadowOf(Looper.getMainLooper()).idle()
}
```

#### F-2 `app/src/test/java/com/zegoggles/smssync/service/RecordedWorkStateTest.kt`

```kotlin
package com.zegoggles.smssync.service

import android.content.Context
import android.util.Log
import androidx.work.Configuration
import androidx.work.ListenableWorker
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.WorkManagerTestInitHelper
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.di.MailTransportFactory
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.preferences.SecretStore
import com.zegoggles.smssync.scheduler.WorkManagerScheduler
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/**
 * U-073 (AC-24; the hand-over H-2 of story U-074): which state WorkManager records for a backup that is cancelled
 * or replaced while it uploads, and that the app writes no error for it (CNTR-MODERNIZATION-004, Error Handling
 * and Rule 9).
 *
 * The real scheduler, the test library's WorkManager and the real worker, which runs on a thread of its own. Its
 * first transport stands still in appendMessages until the test opens the gate. Each test prints what it read
 * together with the version of WorkManager, for the story's evidence.
 *
 * Not shown: Android's job scheduler, and a stop by the system.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class RecordedWorkStateTest {

    private lateinit var context: Context
    private lateinit var scheduler: WorkManagerScheduler
    private lateinit var threads: ExecutorService
    private val gate = Gate()
    private val transports = CopyOnWriteArrayList<RecordingTransport>()

    @Before
    fun setUp() {
        @Suppress("DEPRECATION")
        context = RuntimeEnvironment.application
        val harness = LateSmsHarness(context)
        for (n in 0L..1L) harness.sms.add(SmsFixture.D + n * 1000, "+15550730001", "sms $n")

        threads = Executors.newCachedThreadPool()
        val config = Configuration.Builder()
            .setMinimumLoggingLevel(Log.DEBUG)
            .setExecutor(threads)
            .setWorkerFactory(factory)
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)
        scheduler = WorkManagerScheduler(context, Preferences(context), Mockito.mock(SecretStore::class.java))
        ShadowLog.clear()
    }

    @After
    fun tearDown() {
        gate.open()
        WorkManager.getInstance(context).cancelAllWork()
        threads.shutdown()
        threads.awaitTermination(TURN_LIMIT_MS, TimeUnit.MILLISECONDS)
    }

    /** The probe of AC-24: the request for the foreground runs through WorkManager's own code and lets the backup go on. */
    @Test
    fun manualBackup_asksForTheForeground_andReachesItsUpload() {
        val id = startedAndHeldInItsUpload()

        report("probe", "state ${state(id)}")
        assertWithMessage("WorkManager's line about the foreground")
            .that(wmLines("WM-Processor").filter { it.startsWith("Moving WorkSpec ($id) to the foreground") }).hasSize(1)
        assertWithMessage("state while the backup uploads").that(state(id)).isEqualTo("RUNNING")
    }

    /** AC-24 (i). */
    @Test
    fun cancelledInItsUpload_isRecordedAsCancelled() {
        val id = startedAndHeldInItsUpload()

        WorkManager.getInstance(context).cancelUniqueWork(BackupType.MANUAL.name).result.get(TURN_LIMIT_MS, TimeUnit.MILLISECONDS)
        val atTheCancel = state(id)
        gate.open()
        waitUntil { cancelledLines().isNotEmpty() }

        report("cancel", "state at the cancel $atTheCancel, after the run ${state(id)}")
        assertWithMessage("placement: the run has ended as cancelled").that(cancelledLines()).hasSize(1)
        assertWithMessage("state at the cancel, and after the run").that(listOf(atTheCancel, state(id)))
            .containsExactly("CANCELLED", "CANCELLED")
        assertNoErrorLine()
    }

    /** AC-24 (ii): the new request waits for the replaced run (Rule 9), then sends what that one left. */
    @Test
    fun replacedInItsUpload_isGone_andTheNewRequestDoesTheRest() {
        val old = startedAndHeldInItsUpload()

        scheduler.scheduleManual(BackupType.MANUAL)
        val entries = WorkManager.getInstance(context).getWorkInfosForUniqueWork(BackupType.MANUAL.name)
            .get(TURN_LIMIT_MS, TimeUnit.MILLISECONDS)
        val new = entries.single { it.id != old }.id
        val oldAfterwards = state(old)
        val waits = "BackupWorker: waiting for another backup to finish (type=MANUAL)"
        waitUntil { appLines(waits).isNotEmpty() }
        assertWithMessage("lines of the new run while it waits").that(appLines(waits)).isNotEmpty()
        assertWithMessage("transports while the replaced run still uploads").that(transports).hasSize(1)
        gate.open()
        waitUntil { state(new) == "SUCCEEDED" }

        report("replace", "old entry $oldAfterwards, new entry ${state(new)}, window lines ${windowLines()}")
        assertWithMessage("the old entry").that(oldAfterwards).isAnyOf("gone", "CANCELLED")
        assertWithMessage("the new entry").that(state(new)).isEqualTo("SUCCEEDED")
        assertWithMessage("SMS sent by the replaced run and by the new one").that(transports.map { t -> t.appended.map { it.smsId } })
            .containsExactly(listOf("1"), listOf("2")).inOrder()
        assertNoErrorLine()
    }

    // ---- Helpers ------------------------------------------------------------------------------------

    /** The worker's transports: the first is held in its first upload. */
    private val factory = object : WorkerFactory() {
        override fun createWorker(appContext: Context, workerClassName: String, workerParameters: WorkerParameters): ListenableWorker? {
            if (workerClassName != BackupWorker::class.java.name) return null
            val prefs = Preferences(appContext)
            val authPrefs = AuthPreferences(appContext)
            val transportFactory = MailTransportFactory {
                RecordingTransport().also { t ->
                    if (transports.isEmpty()) t.beforeAppend = { gate.pass() }
                    transports.add(t)
                }
            }
            return BackupWorker(appContext, workerParameters, prefs, authPrefs, transportFactory,
                ContactAccessor(), WorkerEngineFactory(appContext, prefs, authPrefs))
        }
    }

    private fun startedAndHeldInItsUpload(): UUID {
        scheduler.scheduleManual(BackupType.MANUAL)
        gate.awaitReached()
        return WorkManager.getInstance(context).getWorkInfosForUniqueWork(BackupType.MANUAL.name)
            .get(TURN_LIMIT_MS, TimeUnit.MILLISECONDS).single().id
    }

    private fun state(id: UUID): String {
        val info: WorkInfo? = WorkManager.getInstance(context).getWorkInfoById(id).get(TURN_LIMIT_MS, TimeUnit.MILLISECONDS)
        return info?.state?.name ?: "gone"
    }

    private fun cancelledLines() = appLines("BackupWorker: run cancelled")

    private fun wmLines(tag: String) = ShadowLog.getLogsForTag(tag).mapNotNull { it.msg }

    /** U-074's plan, 2.4: a progress state that arrives when a REPLACE has just deleted the entry. Recorded, no failure. */
    private fun isTheWindow(line: ShadowLog.LogItem) =
        line.throwable is IllegalStateException && line.throwable.message?.startsWith("Calls to setProgressAsync() must complete") == true

    private fun windowLines() = workerLogs(Log.ERROR).count { isTheWindow(it) }

    private fun assertNoErrorLine() =
        assertWithMessage("error lines of the app").that(workerLogs(Log.ERROR).filterNot { isTheWindow(it) }.map { it.msg }).isEmpty()

    private fun waitUntil(reached: () -> Boolean) {
        val end = System.nanoTime() + 3 * TURN_LIMIT_MS * 1_000_000
        while (!reached() && System.nanoTime() < end) Thread.sleep(10)
    }

    private fun report(case: String, read: String) {
        val version = javaClass.classLoader!!.getResource("META-INF/androidx.work_work-runtime.version")?.readText()?.trim()
        println("AC24 $case: WorkManager $version, $read")
    }
}
```

### 4.2 The mutations, anew on today's code

The exact old and new texts are in `FAULTS`, the messages in `EXPECT` of the tool (section 6). Each old text occurs once. **The failing sets of M-1 to M-3 were run outside the build on the whole suite with today's versions, and again on C and W with the class set:** the same each time. M-L0, M-VM and M-A31 were run on their own classes, on both versions. M-A31 also fails nine tests of `AutoBackupOffSwitchTest`, which is not in its set.

| Id | File, place | New text | Fails, and at what |
|---|---|---|---|
| M-1a | `BackupWorker.kt:433`, the check at the head of the loop | `coroutineContext.ensureActive()` | `BackupWorkerLoopCancellationTest` … `cancelledAfterSecondAppend_stopsAtNextPass`: "expected: 2 but was: 3" |
| M-1b | the same | `if (false) currentCoroutineContext()…` | the same test, the same message |
| M-2a, M-2b | `RestoreWorker.kt:305` | as above | `RestoreWorkerIntegrationTest`: `…DuringSecondImport_stopsAtNextPass` (2, was 4) and `…_endsCancelledWithoutErrorLine`; `RestoreWorkerRetryCapTest.cancelledRun_atAttempt4_endsCancelled` |
| M-3a, M-3b | `RestoreWorker.kt:394` | as above | `RestoreWorkerCheckpointTest`: `…AfterThirdInsert_stopsAtNextPass` (3, was 5), `…BeforeFirstPass_insertsNothing` (0, was 5), `…AfterThirdInsert_endsCancelledWithoutErrorLine` |
| M-L0 | `MainActivityFlowHelper.kt`, the events block | `STARTED` to `CREATED` | `events_reachTheScreenOnlyWhileItIsStarted` at assertion (2) |
| M-A31 | `WorkManagerScheduler.kt:538` | cancels what runs, leaves what waits (U-083) | the three tests of `AutoBackupOffOrderTest`, each at its claim |
| M-VM (with SC-1) | `MainViewModelTest.kt` | the store is not cleared | the BUG-005 test: "expected to be false" |

**M-1 no longer fails where U-067 saw it.** Since BUG-057 the loop has a second check right before the upload (`:460`), so a third message is **converted** (3 instead of 2) and not sent. The test catches the fault at its count of conversions. The mutation still proves the first check; it says nothing of the second.

Class set of the six: the four classes above, `BackupWorkerCancelledRunTest` and `CancelBeforeUploadTest` (57 cases).

### 4.3 Existing classes that rest on library internals (AC-23)

`AC23-tests.txt` has a line for each of them, for each increment, from the tool's list `INTERNALS` (32 classes with the two new ones). **Expected at C and W: every one passes unmodified** (run outside the build). At L: all but `MainViewModelTest`, by SC-1.

**The rule for a failure:** a stop with evidence (row D4). Never an edit, never a loosened test. The first question is what the library does now.

---

## 5. Session Rules

- **One Gradle run at a time**, in the foreground with a tool timeout of 600000 ms. No step comes near ten minutes: the longest is the writer pass (2:44 to 5:02 in story U-071, with 881 tests; 1220 now). If the harness moves a run to the background, wait for its notice. **One shell call holds one of these and no more:** a writer pass with `proof` and `lintev`; `pub` (up to about three minutes at L); `wm`; `gates` with `rec`; one `inj`; one `lint`. The code blocks of section 7 are cut so.
- **Side by side is allowed** only after a run has ended: comparing, scanning, writing the log. `rec` reads the build outputs, so the next run starts after `rec=done`. `pub` runs beside nothing.
- **Network:** only the writer passes and the two lint runs go online. Everything else says `--offline`. **`pub`** reads only checksum text files, one request a second, with a plain client name; the first 403 or 429 of a host ends the requests to it. The tool refuses `--refresh-dependencies` and a weaker verification.
- Never the programs `diff` or `cmp`; no `unzip`; `javap` by the JDK's path; Python with `-I -X utf8 -B`.
- **Commits:** by `commit73`, one for each increment, with explicit paths; no push, no amend. It refuses if any other file has changed, if a fault is not restored, if the scan finds a private name or does not run, or if the comparison of the checksums is not complete, not of this state of the file, or not clean (section 6).
- The hooks change the story's front matter, `sprint-plan.md` and `sdlc/.skill-context.json`: never staged, never edited back.
- **Never a stop between `inject` and `restore`** (`inj` does both). After an interruption: `ls "$WORK/keep"`; if a copy is there, `u restore <id> "$WORK/keep" $ML` comes first.
- **A figure in the log stands in an evidence file.** The log is written after each increment, before its commit.
- **The raw logs, `jacoco.xml`, `mapping.txt` and the resource tables of each increment stay in `WORK`** and are needed by the next one; `WORK` is the same folder in all sessions and is never named in a repository file.

---

## 6. The Tools

**Reused unchanged,** checked by blob in `tools73`: `sanitize.py`, `junit_totals.py` (U-063); `sdk_dir.py`, `lint_ids.py`, `jacoco_inventory.py` (U-068); `vm_proof.py` (the additions-only proof of U-060), `cold_meta.py`, `deps_resolved.py`, `r8_check.py`, `inv_check.py`, `jacoco_class_lines.py`, `cov_floors.py`, `scan.py` (U-071). The functions follow U-072's `s72.sh`. On the device: `ui_find.py` (U-076).

**New:** two files, written at I0 from this plan and committed with R. Every function was run in a fresh clone of `0c31586c`, with the tools taken out of this text, against a stand-in for Gradle (12.4).

| Record | Function | Compared with |
|---|---|---|
| merged and packaged manifests | `rec` → `u manifest`, `u packaged` | the previous increment, judged by section 3; and I0, listed |
| APK entries | `rec` → `u entries` | the same |
| the three runtime classpaths | `gates` → three runs of `:app:dependencies --configuration …` → `deps_resolved.py`, `u coords` | the same |
| R8 names, configuration, mapping | `rec` → `u kept`, `u rules`, `u names` | the same |
| coverage, class inventory | `cov_floors.py`, `r8_check.py cov-diff` | the same |
| the compilers' warnings | `rec`, from the gates' log: `u ctx`, `inv_check.py kwarn` | the previous increment |
| Gradle's own warnings | `wm` → `u wm`; its record is `E/<K>-gradle-warnings.txt` | the same. Nothing about the compilers is read from this run |
| lint | `lintev` → `u lint` | I0 |
| verification file | `writer`, `proof` (with `u comps`) | HEAD's; section 3.2 |
| its new checksums | `pub` → `u published` | the text files the repositories publish |

**How `pub` compares.** For each file whose entry is new it asks for `<file>.sha256`; the value must be the entry itself. If there is none it asks for `.sha512`, then `.sha1`, and compares with the digest of the cached file whose SHA-256 is the entry. A file that a module publishes under another path is asked for there (`url` in the cached `.module`). `androidx` and Android tools: Google Maven first, then Maven Central; the rest the other way round. One line for each file goes to `E/<K>-published.txt`: component, file, SHA-256, repository, kind, result. An answer that is no checksum is a fault, not a difference.

**What `commit73` asks before it commits the verification file** (`u complete`): (1) the report's last line is `COMPLETE` with the blob of the file as it stands; the line is taken away when `pub` starts and written only at a good end; (2) one line for each file that is added against HEAD, and no other; (3) every result is `equal`, or `not-published`, which is printed and goes into the log (ruling 241 (6)); (4) at least one is `equal`; (5) `pub` itself ended with `published-exit=0`. Anything else: `commit=STOP`, row D15. **And, at every increment:** both checks of the warnings passed; the records of `wm` and of the gates were made on the build files and the verification file as they stand; at a raise, the proof says `vm-proof-exit=0` and `also-trust=0`. **L0 changes no dependency:** its commit does not name the verification file, so nothing is asked; if that file has changed all the same, the commit stops because not exactly the named files have changed, and if it is named, because nothing was added.

Tried on 16 files of eight components that stand in the file today: 16 `equal`, ten by `.sha256`, six by `.sha1`; and against a local server for a wrong value, 404, 429 and no answer.

#### T-1 `sdlc/artifacts/build/sprints/sprint-025/U-073/evidence/tools/u073.py`

```python
"""U-073: the edits, the faults and the checks of this story. usage (from the repository root): python -I -X utf8 -B u073.py <mode> ...
  edit <R|A|P|C|L0|L|W|W-comment>   the edits of one increment, all or none; a second call says "is there already"
  state <start|R|A|P|C|L0|L|W|W-comment>  the build files, the manifest and the main sources are those of that increment's end
  tests <plan.md> <L0|W>            writes the new test file of that increment from the plan; a second call as with edit
  inject <id> <pristine folder> <log>   keeps a copy, writes APPLYING into the log, makes the one edit of fault <id>
  restore <id> <pristine folder> <log>  puts the copy back, compares the blob with that before the fault, writes 'restored'
  judge <id> <results folder> <raw log> the failed tests of that run are exactly the expected ones, each with its message
  suite <results folder>            whole suite: totals, and every failed test by name
  classes <id>                      the --tests arguments for fault <id> (or for the set INTERNALS), and nothing else
  ac23 <results folder>             one line for each class that rests on library internals, from the JUnit XML
Comparisons; <K> is the increment whose forecast (plan, section 3) judges each line, - for none:
  coords <old> <new> <K> [test]     resolved coordinates: MOVED, ADDED, GONE
  comps <K> <old verification file> <added components>   what the writer pass has added, against the forecast
  manifest <old.xml> <new.xml> <K>  merged manifests element by element (comments do not count)
  packaged <old dump> <new dump> <old resources> <new resources> <K>   aapt2 dumps; resource numbers are read as names
  entries <debug|release> <old list> <new list> <K>      APK entries
  kept <old names> <new names> <K>  names that R8 keeps, each one judged
  rules <old configuration> <new configuration> <K>      sections of the R8 configuration, each changed line judged; comments only counted
  names <old mapping> <new mapping> classes of the app and of the mail library: gone, new, kept name lost or gained; renamed ones counted
  verdict <compare file>            counts NOT-FORECAST and STOP lines of a comparison, and the parts that broke or are missing
  lint <old report.xml> <new report.xml>   lint findings NEW and GONE, by id and message
  ctx <raw gate log>                no Kotlin warning names coroutineContext in the two workers (exit 1 if one does, 2 if the log is blind)
  wm <raw log of a run with --warning-mode all> <record> [<previous record>]   Gradle's and the plugins' deprecations, counted; NEW and GONE; blind if there is none
  published <old file> <new file> <report>   every checksum added, against the one the repository publishes; one request a second; the report ends with COMPLETE only if all were compared
  complete <HEAD's file> <new file> <report>   the report is whole, belongs to the new file as it is now, and has no bad line
  aar <group/artifact/version>      the providers, services, receivers and permissions of an AAR's own manifest, from the local cache
  db <folder>                       WorkManager's database, copied off the device: one line for each named entry, then SUMMARY"""
import collections, glob, hashlib, json, os, re, shutil, sys, time, zipfile
import xml.etree.ElementTree as ET
sys.stdout.reconfigure(newline='\n')                                # no carriage return: the shell reads these lines
M, T = 'app/src/main/java/com/zegoggles/smssync/', 'app/src/test/java/com/zegoggles/smssync/'
GR, VG, MF = 'app/build.gradle', 'k9mail-vendored/build.gradle', 'app/src/main/AndroidManifest.xml'
VM = T + 'activity/MainViewModelTest.kt'
BW, RW, FH, WS = M + 'service/BackupWorker.kt', M + 'service/RestoreWorker.kt', M + 'activity/MainActivityFlowHelper.kt', M + 'scheduler/WorkManagerScheduler.kt'
KX, LC, WK = "'org.jetbrains.kotlinx:kotlinx-coroutines-", "'androidx.lifecycle:lifecycle-", "'androidx.work:work-"
EDITS = {
    'R': [(GR, "    implementation 'androidx.core:core-role:1.0.0-beta01'\n", "    implementation 'androidx.core:core-role:1.1.0'\n")],
    'A': [(GR, "    implementation 'androidx.annotation:annotation:1.1.0'\n", "    implementation 'androidx.annotation:annotation:1.11.0'\n"),
          (VG, "    api 'androidx.annotation:annotation:1.7.1'\n", "    api 'androidx.annotation:annotation:1.11.0'\n")],
    'P': [(GR, "    implementation 'androidx.preference:preference:1.1.0'\n", "    implementation 'androidx.preference:preference:1.2.1'\n")],
    'C': [(GR, f"    {c} {KX}{n}:1.7.3'\n", f"    {c} {KX}{n}:1.11.0'\n") for c, n in (('implementation', 'core'), ('implementation', 'android'), ('testImplementation', 'test'))],
    'L0': [(VM, 'import androidx.lifecycle.viewModelScope\n',
                   'import androidx.lifecycle.ViewModel\nimport androidx.lifecycle.ViewModelProvider\nimport androidx.lifecycle.ViewModelStore\nimport androidx.lifecycle.viewModelScope\n'),
              (VM, '''        // Simulate ViewModel destruction. ViewModel.clear() is the package-private method
        // that ViewModelStore calls to tear down each ViewModel; it calls onCleared() and
        // cancels the viewModelScope. Call via reflection to avoid access restrictions.
        val clearMethod = androidx.lifecycle.ViewModel::class.java.getDeclaredMethod("clear")
        clearMethod.isAccessible = true
        clearMethod.invoke(viewModel)

''',
                   '''        // End the ViewModel as its activity does: the store that holds it is cleared. That calls onCleared()
        // and cancels the viewModelScope. (U-073: until Lifecycle 2.6.2 this test called ViewModel.clear() by
        // reflection; the method has another name in Lifecycle 2.11.1. The store and the provider are public.)
        val store = ViewModelStore()
        val held = ViewModelProvider(store, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = viewModel as T
        })[MainViewModel::class.java]
        assertThat(held).isSameInstanceAs(viewModel)
        store.clear()

''')],
    'L': [(GR, f"    implementation {LC}{n}-ktx:2.6.2'\n", f"    implementation {LC}{n}-ktx:2.11.1'\n") for n in ('runtime', 'viewmodel')],
    'W': [(GR, f"    implementation {WK}runtime-ktx:2.9.1'\n", f"    implementation {WK}runtime-ktx:2.12.0'\n"), (GR, f"    testImplementation {WK}testing:2.9.1'\n", f"    testImplementation {WK}testing:2.12.0'\n"),
          (GR, '    // WorkManagerScheduler (work-runtime-ktx:2.9.1 below) is now the sole scheduler.\n', '    // WorkManagerScheduler (work-runtime-ktx:2.12.0 below) is now the sole scheduler.\n'),
          (GR, '    // 2.9.1 is compatible with compileSdk 35 + minSdk 24 (AGP/SDK uplift from U-003; minSdk 24 from U-068).\n',
               '    // 2.12.0 is compatible with compileSdk 37 + minSdk 24 (its AAR asks for compileSdk 35 or newer and minSdk 24; minSdk 24 from U-068, compileSdk 37 from U-072).\n')],
    'W-comment': [(MF, '            Verified: work-runtime-ktx:2.9.1 uses InitializationProvider (not the older\n', '            Verified: work-runtime-ktx:2.12.0 uses InitializationProvider (not the older\n')],
}
ORDER = ['R', 'A', 'P', 'C', 'L0', 'L', 'W', 'W-comment']
BLOBS = {}   # filled below: file -> blob at the start and after each increment that changes it
ASK, OLD, OFF = 'currentCoroutineContext().ensureActive()', 'coroutineContext.ensureActive()', 'if (false) currentCoroutineContext().ensureActive()'
S1 = '            while (cursors.hasNext()) {\n                %s\n'
S2 = '                    %s\n\n                    val item = msgs[currentRestoredItem]\n'
S3 = '                    %s\n\n                    val values = items[currentRestoredItem]\n'
EV = '            activity.repeatOnLifecycle(Lifecycle.State.%s) {\n                viewModel.events.collect { event ->\n'
WAIT = '        val waiting = infos.filter { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.BLOCKED }\n'
FAULTS = {'M-VM': (VM, '        store.clear()\n', '        // store.clear()\n'),
          'M-1a': (BW, S1 % ASK, S1 % OLD), 'M-1b': (BW, S1 % ASK, S1 % OFF), 'M-2a': (RW, S2 % ASK, S2 % OLD), 'M-2b': (RW, S2 % ASK, S2 % OFF),
          'M-3a': (RW, S3 % ASK, S3 % OLD), 'M-3b': (RW, S3 % ASK, S3 % OFF), 'M-L0': (FH, EV % 'STARTED', EV % 'CREATED'),
          'M-A31': (WS, WAIT, '        val waiting = infos.filter { it.state == WorkInfo.State.RUNNING }\n')}
LOOP, IMAP, CHK, CAP = 'BackupWorkerLoopCancellationTest', 'RestoreWorkerIntegrationTest', 'RestoreWorkerCheckpointTest', 'RestoreWorkerRetryCapTest'
ORD, STOP = 'AutoBackupOffOrderTest', 'MainActivityFlowCollectionStopTest'
F1 = {f'{LOOP}#backupCursors_cancelledAfterSecondAppend_stopsAtNextPass': r'expected: 2\s+but was\s*: 3'}
F2 = {f'{IMAP}#doWork_imapRestore_cancelledDuringSecondImport_stopsAtNextPass': r'expected: 2\s+but was\s*: 4',
      f'{IMAP}#doWork_imapRestore_cancelledDuringSecondImport_endsCancelledWithoutErrorLine': r'doWork\(\) ends by throwing a CancellationException[\s\S]*but was\s*: null',
      f'{CAP}#cancelledRun_atAttempt4_endsCancelled': r'end of the run at attempt 4\s+expected: cancelled\s+but was\s*: success'}
F3 = {f'{CHK}#executeRestoreWithValues_cancelledAfterThirdInsert_stopsAtNextPass': r'expected: 3\s+but was\s*: 5',
      f'{CHK}#executeRestoreWithValues_cancelledBeforeFirstPass_insertsNothing': r'expected: 0\s+but was\s*: 5',
      f'{CHK}#executeRestoreWithValues_cancelledAfterThirdInsert_endsCancelledWithoutErrorLine': r'ends by throwing a CancellationException[\s\S]*but was\s*: null'}
EXPECT = {'M-1a': F1, 'M-1b': F1, 'M-2a': F2, 'M-2b': F2, 'M-3a': F3, 'M-3b': F3,
          'M-L0': {f'{STOP}#events_reachTheScreenOnlyWhileItIsStarted': r'\(2\) events that reached the screen until after it was stopped'},
          'M-VM': {'MainViewModelTest#onCleared cancels viewModelScope preventing observer leak (BUG-005)': r'expected to be false'},
          'M-A31': {f'{ORD}#startBetweenTheReadingAndTheCancel_isStopped': r'the entry after its cancel[\s\S]*RUNNING, worker stopped: false',
                    f'{ORD}#startBeforeTheReading_isLeft_andFinishes': r'the entry that ran before the reading[\s\S]*CANCELLED, worker stopped: true',
                    f'{ORD}#cancelBeforeTheStart_theWorkerNeverRuns': r'the entry whose cancel came first[\s\S]*RUNNING'}}
P = 'com.zegoggles.smssync.'
CANC = [P + 'service.' + c for c in (LOOP, 'BackupWorkerCancelledRunTest', 'CancelBeforeUploadTest', IMAP, CHK, CAP)]
SETS = {'M-VM': [P + 'activity.MainViewModelTest'], 'M-L0': [P + 'activity.' + STOP], 'M-A31': [P + 'service.' + ORD]}
INTERNALS = [('U-067, U-074', [P + 'service.' + c for c in (LOOP, IMAP, CHK, 'BackupWorkerCancelledRunTest', 'WorkManagerCancelCollectorTest')]),
             ('U-069', [P + 'worker.BackupTriggerWorkerTest']), ('U-014, U-068', [P + 'service.WorkManagerSchedulerTest']),
             ('U-075', [P + 'service.BackupWorkerForegroundTest', P + 'service.RestoreWorkerForegroundTest']), ('U-076', [P + 'service.WorkManagerSchedulerRegularBootTest']),
             ('U-081', [P + 'service.BackupWorkerRetryCapTest', P + 'service.' + CAP]),
             ('U-083', [P + 'service.AutoBackupOffSwitchTest', P + 'service.AutoBackupOffRunTest', P + 'AppSettingsEventTest', P + 'service.RegularRegistrationTest', P + 'service.' + ORD]),
             ('U-086', [P + 'service.BackupsWaitTest', P + 'activity.WaitingBackupScreenTest']), ('BUG-045', [P + 'activity.FinishedRunScreenTest']),
             ('BUG-049, BUG-057', [P + 'mail.transport.HungConnectionTest', P + 'service.CancelBeforeUploadTest']),
             ('U-088', [P + 'mail.transport.RefusedKindsTest', P + 'mail.transport.RefusalTextTest', P + 'service.RefusedBackupResultTest', P + 'activity.RefusedBackupScreenTest']),
             ('U-089', [P + 'service.BackupFailureCountTest', P + 'service.BackupFailureNotificationTest', P + 'FailureNoticeSwitchOffTest']),
             ('BUG-005', [P + 'activity.MainViewModelTest']), ('U-073', [P + 'activity.' + STOP, P + 'service.RecordedWorkStateTest'])]
LATE = {P + 'activity.' + STOP, P + 'service.RecordedWorkStateTest'}   # not there before L0 and W
# --- the forecast of section 3. MOVES: "<group> <old>><new> <artifacts>", '!' = on the unit-test classpath only
MOVES = {
    'R': 'androidx.core 1.0.0-beta01>1.1.0 core-role',
    'A': 'androidx.annotation 1.8.1>1.11.0 annotation annotation-jvm',
    'P': 'androidx.activity ->1.5.1 activity-ktx; androidx.collection ->1.4.2 collection-ktx; androidx.customview 1.0.0>1.1.0 customview; androidx.fragment ->1.3.6 fragment-ktx; androidx.lifecycle ->2.6.2 lifecycle-livedata-core-ktx; androidx.preference 1.1.0>1.2.1 preference; androidx.savedstate ->1.2.1 savedstate-ktx; androidx.slidingpanelayout 1.0.0>1.2.0 slidingpanelayout; androidx.transition ->1.4.1 transition; androidx.window ->1.0.0 window',
    'C': 'org.jetbrains.kotlin 2.4.21>- kotlin-stdlib-common; org.jetbrains.kotlin 1.8.20>1.8.0 kotlin-stdlib-jdk7 kotlin-stdlib-jdk8; org.jetbrains.kotlinx 1.7.3>1.11.0 kotlinx-coroutines-android kotlinx-coroutines-bom kotlinx-coroutines-core kotlinx-coroutines-core-jvm !kotlinx-coroutines-test !kotlinx-coroutines-test-jvm',
    'L': 'androidx.annotation 1.3.1>1.4.0 annotation-experimental; androidx.collection 1.4.2>1.5.0 collection collection-jvm collection-ktx; androidx.core 1.9.0>1.13.1 core core-ktx; androidx.core ->1.0.0 core-viewtree; androidx.lifecycle 2.6.2>2.11.1 lifecycle-common lifecycle-livedata lifecycle-livedata-core lifecycle-livedata-core-ktx lifecycle-runtime lifecycle-runtime-ktx lifecycle-service lifecycle-viewmodel lifecycle-viewmodel-ktx lifecycle-viewmodel-savedstate; androidx.lifecycle ->2.11.1 lifecycle-common-jvm lifecycle-runtime-android lifecycle-runtime-ktx-android lifecycle-viewmodel-android lifecycle-viewmodel-savedstate-android; androidx.profileinstaller 1.3.0>1.4.0 profileinstaller; androidx.savedstate 1.2.1>1.4.0 savedstate savedstate-ktx; androidx.savedstate ->1.4.0 savedstate-android; org.jetbrains.kotlinx ->1.7.3 kotlinx-serialization-bom kotlinx-serialization-core kotlinx-serialization-core-jvm',
    'W': 'androidx.annotation 1.4.0>1.4.1 annotation-experimental; androidx.concurrent ->1.1.0 concurrent-futures-ktx; androidx.room 2.5.0>2.7.0 room-common room-runtime; androidx.room ->2.7.0 room-common-jvm room-runtime-android; androidx.room 2.5.0>- room-ktx; androidx.sqlite 2.3.0>2.5.0 sqlite sqlite-framework; androidx.sqlite ->2.5.0 sqlite-android sqlite-framework-android; androidx.tracing 1.0.0>1.2.0 tracing; androidx.tracing ->1.2.0 tracing-ktx; androidx.work 2.9.1>2.12.0 work-runtime work-runtime-ktx !work-testing; org.jetbrains.kotlin 1.8.0>- kotlin-stdlib-jdk7 kotlin-stdlib-jdk8',
}
EXTRA = {'P': ['androidx.collection:collection-ktx:1.1.0'], 'W': ['androidx.core:core:1.12.0']}       # on a compile classpath only
SYS = r'androidx\.work\.impl\.background\.systemalarm\.'
MANI = {'P': [r'^ADDED .*/uses-library\[androidx\.window\.(extensions|sidecar)\] .*required.: .false.', r"^\+ .*uses-library .*androidx\.window\.(extensions|sidecar).*"],
        'W': [r'^GONE .*(service|receiver)\[' + SYS + r'(SystemAlarmService|ConstraintProxyUpdateReceiver|ConstraintProxy\$\w+Proxy)\]', r'^GONE .*\[' + SYS + r'RescheduleReceiver\]/intent-filter/action\[android\.intent\.action\.(TIME_SET|TIMEZONE_CHANGED)\]$',
              r'^- .*' + SYS + r'(SystemAlarmService|ConstraintProxyUpdateReceiver|ConstraintProxy\$\w+Proxy|UpdateProxies)', r'^- receiver/intent-filter \{\}$',
              r'^- .*intent-filter/action .*(TIME_SET|TIMEZONE_CHANGED|ACTION_POWER_(DIS)?CONNECTED|BATTERY_(LOW|OKAY)|DEVICE_STORAGE_(LOW|OK)|CONNECTIVITY_CHANGE)']}
MARK, LIC = 'META-INF/androidx.%s.version', 'META-INF/androidx/%s/LICENSE.txt'
ENTRY = {'A': (['LIC annotation/annotation'], []), 'P': (['activity_activity-ktx', 'fragment_fragment-ktx', 'lifecycle_lifecycle-livedata-core-ktx', 'savedstate_savedstate-ktx', 'transition_transition', 'window_window'], []),
         'L': (['core_core-viewtree', 'LIC lifecycle/lifecycle-common', 'LIC collection/collection', 'LIC collection/collection-ktx'] + ['res/drawable/ic_call_' + n + '.xml' for n in ('answer', 'answer_low', 'answer_video', 'answer_video_low', 'decline', 'decline_low')]
               + ['res/drawable-hdpi-v4/notification_oversize_large_icon_bg.png', 'res/layout/ime_base_split_test_activity.xml', 'res/layout/ime_secondary_split_test_activity.xml'], []),
         'W': (['tracing_tracing-ktx', 'LIC room/room-common'], ['room_room-ktx'])}
# names R8 no longer keeps: a pattern, and how many; and what must keep its name (Android or a library starts it by name)
KEPT = {'L': (r'androidx\.(activity|fragment|lifecycle|savedstate)\.|dagger\.hilt\.android\.internal\.managers\.ViewComponentManager\$FragmentContextWrapper', 30),
        'W': (r'androidx\.work\.(impl\.background\.systemalarm\.(SystemAlarmService|ConstraintProxy)|ArrayCreatingInputMerger$|impl\.workers\.CombineContinuationsWorker$)', 9)}
BYNAME = r'com\.(zegoggles|fsck)\.|androidx\.work\.impl\.(background\.systemjob|foreground|diagnostics|utils\.ForceStop|background\.systemalarm\.RescheduleReceiver)|androidx\.room\.MultiInstance|androidx\.core\.app\.CoreComponentFactory|androidx\.profileinstaller\.'
ELEMENTS = {'P': 2, 'W': -21}                                      # elements of the manifest, more or fewer
BADRULE = r'\+ (-dont(shrink|obfuscate|optimize)\b|-keep\S* class \*{1,2}( *\{.*)?$)|[-+] .*(com\.(zegoggles|fsck)\.|' + BYNAME + ')'      # new or lost
RULES = {   # the changed lines of each section; '- ' gone, '+ ' new
    'A': {
        'jar-rules:lib/META-INF/proguard/androidx-annotations.pro': [
            '- -keepclassmembers,allowobfuscation class * {', '+ -keepclassmembers,allowobfuscation,allowshrinking class * {', '+ @androidx.annotation.DoNotInline <fields>;'],
    },
    'P': {
        'lib:window/proguard.txt': [
            '+ -if class androidx.window.layout.SidecarCompat {', '+ public setExtensionCallback(androidx.window.layout.ExtensionInterfaceCompat$ExtensionCallbackInterface);', '+ }', '+ }',
            '+ -keep class androidx.window.layout.SidecarCompat$TranslatingCallback,', '+ androidx.window.layout.SidecarCompat$DistinctSidecarElementCallback {',
            '+ public onDeviceStateChanged(androidx.window.sidecar.SidecarDeviceState);',
            '+ public onWindowLayoutChanged(android.os.IBinder, androidx.window.sidecar.SidecarWindowLayoutInfo);'],
        'lib:transition/proguard.txt': [
            '+ -keepclassmembers class androidx.transition.ChangeBounds$* extends android.animation.AnimatorListenerAdapter {', '+ androidx.transition.ChangeBounds$ViewBounds mViewBounds;',
            '+ }'],
    },
    'C': {
        'jar-rules:lib/META-INF/com.android.tools/r8/coroutines.pro': [
            '+ }', '+ }', '+ -keepclassmembers class kotlinx.coroutines.flow.ReadonlySharedFlow {', '+ kotlinx.coroutines.Job job;', '+ kotlinx.coroutines.Job job;',
            '+ -keepclassmembers class kotlinx.coroutines.flow.ReadonlyStateFlow {'],
    },
    'L': {
        'lib:lifecycle-runtime/proguard.txt': [
            '- -keep !interface * implements androidx.lifecycle.LifecycleObserver {', '+ -keepclasseswithmembers,allowobfuscation public class androidx.lifecycle.ReportFragment {',
            '+ public <init>();'],
        'jar-rules:lib/META-INF/com.android.tools/r8/kotlinx-serialization-common.pro': [
            '+ -if @kotlinx.serialization.Serializable class **', '+ -keepclassmembers class <1> {', '+ -keepclassmembers class <1> {', '+ static <1>$Companion Companion;', '+ }', '+ }',
            '+ }', '+ }', '+ }', '+ }', '+ -if @kotlinx.serialization.Serializable class ** {', '+ -if @kotlinx.serialization.Serializable class ** {', '+ static **$* *;',
            '+ -keepclassmembers class <2>$<3> {', '+ kotlinx.serialization.KSerializer serializer(...);', '+ kotlinx.serialization.KSerializer serializer(...);',
            '+ public static ** INSTANCE;', '+ public static <1> INSTANCE;', '+ -keepattributes RuntimeVisibleAnnotations,AnnotationDefault', '+ -dontnote kotlinx.serialization.**',
            '+ -dontwarn kotlinx.serialization.internal.ClassValueReferences', '+ -keepclassmembers public class **$$serializer {', '+ private ** descriptor;'],
        'jar-rules:lib/META-INF/com.android.tools/r8/kotlinx-serialization-r8.pro': [
            '+ -if @kotlinx.serialization.Serializable class **', '+ -keep, allowshrinking, allowoptimization, allowobfuscation, allowaccessmodification class <1>'],
    },
    'W': {
        'lib:work-runtime/proguard.txt': [
            '- -keep class * extends androidx.work.Worker', '- -keep class * extends androidx.work.InputMerger', '- -keep public class * extends androidx.work.ListenableWorker {',
            '+ -keepnames class * extends androidx.work.ListenableWorker', '+ -keepclassmembers public class * extends androidx.work.ListenableWorker {',
            '+ -keepnames class * extends androidx.work.InputMerger', '+ -keepclassmembers class * extends androidx.work.InputMerger { void <init>(); }'],
        'lib:room-runtime/proguard.txt': [
            '- -keep class * extends androidx.room.RoomDatabase', '+ -keep class * extends androidx.room.RoomDatabase { void <init>(); }', '+ -dontwarn androidx.lifecycle.LiveData'],
        'lib:tracing/proguard.txt': [
            '+ -keepclassmembernames,allowobfuscation,allowshrinking class androidx.tracing.TraceApi* {', '+ <methods>;', '+ }'],
        'aapt:aapt_rules.txt': [
            '- -keep class androidx.work.impl.background.systemalarm.ConstraintProxy$BatteryChargingProxy { <init>(); }',
            '- -keep class androidx.work.impl.background.systemalarm.ConstraintProxy$BatteryNotLowProxy { <init>(); }',
            '- -keep class androidx.work.impl.background.systemalarm.ConstraintProxy$NetworkStateProxy { <init>(); }',
            '- -keep class androidx.work.impl.background.systemalarm.ConstraintProxy$StorageNotLowProxy { <init>(); }',
            '- -keep class androidx.work.impl.background.systemalarm.ConstraintProxyUpdateReceiver { <init>(); }',
            '- -keep class androidx.work.impl.background.systemalarm.SystemAlarmService { <init>(); }'],
    },
}
bad = []
def moves(k):                                                      # coordinate -> (old, new, on the test classpath only)
    d = {}
    for part in filter(None, MOVES.get(k, '').split('; ')):
        g, v, *names = part.split(' '); o, n = v.split('>')
        for a in names: d[g + ':' + a.lstrip('!')] = (o or '-', n, a[0] == '!')
    return d
def tell(k, line, ok, stop=False): print(line + ('' if k == '-' else '  [as forecast]' if ok else '  [STOP]' if stop else '  [NOT-FORECAST]'))

def read(p):
    b = open(p, 'rb').read(); return b.decode('utf-8').replace('\r\n', '\n'), b'\r\n' in b
def write(p, text, crlf): os.makedirs(os.path.dirname(p) or '.', exist_ok=True); open(p, 'wb').write((text.replace('\n', '\r\n') if crlf else text).encode('utf-8'))
def blob(p): d = read(p)[0].encode('utf-8'); return hashlib.sha1(b'blob %d\x00' % len(d) + d).hexdigest()
def swap(p, old, new):
    text, crlf = read(p); n = text.count(old)
    if n != 1: bad.append(f'{p}: the old text occurs {n} times'); return False
    write(p, text.replace(old, new), crlf); return True
def cases(folder):
    out = {}
    for f in sorted(glob.glob(folder + '/TEST-*.xml')):
        for c in ET.parse(f).getroot().iter('testcase'):
            x = next((e for e in (c.find('failure'), c.find('error')) if e is not None), None)
            out[(c.get('classname'), c.get('name'))] = ('skip', '') if c.find('skipped') is not None else ('pass', '') if x is None else ('fail', (x.get('message') or '') + '\n' + (x.text or ''))
    return out
def short(k): return k[0].split('.')[-1] + '#' + k[1]
def say(line, log): print(line); open(log, 'a', encoding='utf-8', newline='\n').write(line + '\n')
def stamp(): return time.strftime('%Y-%m-%dT%H:%M:%SZ', time.gmtime())
def check(step):
    for p, rows in BLOBS.items():
        want = [b for s, b in rows if s == 'start' or step != 'start' and ORDER.index(s) <= ORDER.index(step)][-1]
        print('ok ' if blob(p) == want else 'BAD', blob(p), p)
        if blob(p) != want: bad.append(p + ' is not in the state ' + step)

BLOBS.update({
    GR: [('start', '82cc027eb313c39f774b33c440972c0ef26ecd74'), ('R', '7d1f4fe000691ffc4565b381dba21f3dbea61c4d'), ('A', 'c7578e974f981235301774d8f901d9dea86ab89f'), ('P', 'b5fd7d71bb7c504c3a9a75f69c3ecf1de218709d'),
         ('C', '4b59370fa205dd57bb9a65397f8e8dd0c4059ac5'), ('L', '60cbfbfd4e9916bb842813dc1af299d86bc53dbc'), ('W', '990bc839e25688303dfd5e0bfbfd999cd97a1a66')],
    VG: [('start', '6eaf1978ea09590eb0908023165e348cb8d41fab'), ('A', 'bbe105fd1d713bba8688f1edf844f4e310860fd2')],
    MF: [('start', 'c1f18f623687594ded974bed3f499c321c42389b'), ('W-comment', '20ca42466b83c3b31a2511d944218c76b8f320e8')],
    VM: [('start', 'e678679b790df7124d35f56609158c5b2dd8a2ef'), ('L0', '9e641fd55340929d11064ebe0d0ea1538ca44d52')],
    BW: [('start', '1e210b04a27696862efbe773d723b06958df57c2')], RW: [('start', 'b5b89f3789c4f2fb08d4bf072045d66cb4dc213e')],
    FH: [('start', 'e1c812f49a0c8a32a30edd9e1b3b3a42b952c74f')], WS: [('start', '352de240704597caf7ea55f7667bda053d0708e8')],
})
if len(sys.argv) < 2 or sys.argv[1] in ('-h', '--help'): sys.exit(__doc__)
mode, a = sys.argv[1], sys.argv[2:]
if mode == 'edit':
    todo = EDITS[a[0]]
    if all(blob(p) == dict(BLOBS[p])[a[0]] for p, _, _ in todo): [print('is there already', blob(p), p) for p in dict.fromkeys(p for p, _, _ in todo)]
    elif all(read(p)[0].count(o) == 1 for p, o, _ in todo):        # all or nothing
        for p, o, n in todo: swap(p, o, n)
        for p in dict.fromkeys(p for p, _, _ in todo): print('edited', blob(p), p)
    else: bad.append('an old text does not occur exactly once; nothing was written')
elif mode == 'state': check(a[0])
elif mode == 'tests':
    plan = read(a[0])[0]
    for step, name, path in (('L0', 'F-1', T + 'activity/' + STOP + '.kt'), ('W', 'F-2', T + 'service/RecordedWorkStateTest.kt')):
        if step != a[1]: continue
        m = re.search(r'^#### ' + name + r' .*?^`{3}kotlin\n(.*?)^`{3}$', plan, re.S | re.M)
        if os.path.exists(path): print('is there already', blob(path), path) if read(path)[0] == m[1] else bad.append(path + ' is there with another text')
        else: write(path, m[1], False); print('written', blob(path), path)
elif mode in ('inject', 'restore'):
    i, keep, log = a; p, old, new = FAULTS[i]; copy = os.path.join(keep, i + '-' + os.path.basename(p))
    if mode == 'inject':
        if os.path.exists(copy): bad.append('a copy of ' + i + ' is there: restore first')
        elif read(p)[0].count(old) != 1: bad.append(f'{i}: the old text does not occur exactly once; nothing was changed')
        else:
            os.makedirs(keep, exist_ok=True); shutil.copyfile(p, copy); say(f'### {i} APPLYING {stamp()}\n- file: {p}; blob before: {blob(p)}', log)
            swap(p, old, new); say(f'- blob with the fault: {blob(p)}; expected to fail: {"; ".join(EXPECT[i])}', log); print('APPLIED', i)
    elif not os.path.exists(copy): bad.append('no copy of ' + i)
    else:
        want = blob(copy); shutil.copyfile(copy, p); ok = blob(p) == want and open(p, 'rb').read() == open(copy, 'rb').read()
        say(f'- restored: {stamp()} blob {blob(p)} {"ok" if ok else "DIFFERS"}', log); os.remove(copy) if ok else bad.append('the restored file differs')
elif mode in ('judge', 'suite'):
    c = cases(a[1] if mode == 'judge' else a[0]); failed = {short(k): v[1] for k, v in c.items() if v[0] == 'fail'}
    want = EXPECT[a[0]] if mode == 'judge' else {}
    if not c: bad.append('no test result: not conclusive')
    if mode == 'judge' and re.search(r'^e: |\.java:\d+: error: ', open(a[2], encoding='utf-8', errors='replace').read(), re.M): bad.append('the fault did not compile: not conclusive')
    for n in sorted(set(want) | set(failed)):
        v = 'NOT-EXPECTED' if n not in want else 'PASSED' if n not in failed else 'as-expected' if re.search(want[n], failed[n]) else 'OTHER-MESSAGE'
        print(v, n, ' '.join(failed.get(n, '').split())[:260])
        if v != 'as-expected': bad.append(v + ' ' + n)
    if mode == 'judge': print('SET', ' '.join(f"{k.split('.')[-1]}={sum(v[0] == 'pass' for x, v in c.items() if x[0] == k)}/{sum(x[0] == k for x in c)}" for k in sorted({x[0] for x in c})))
    n = collections.Counter(v[0] for v in c.values()); print(f"RESULT {a[0] if mode == 'judge' else 'suite'} cases={len(c)} failed={n['fail']} skipped={n['skip']} {'NOT CONCLUSIVE' if not c or 'the fault did not compile: not conclusive' in bad else 'matches' if not bad else 'DOES NOT MATCH'}")
elif mode == 'classes':
    print(' '.join('--tests ' + c for c in (SETS.get(a[0]) or ([c for _, cs in INTERNALS for c in cs] if a[0] == 'INTERNALS' else CANC)))); sys.exit(0)
elif mode == 'ac23':
    c = cases(a[0])
    for who, names in INTERNALS:
        for n in names:
            v = collections.Counter(x[0] for k, x in c.items() if k[0] == n); total = sum(v.values())
            print(f"{who}: {n[len(P):]} tests={total} failed={v['fail']} skipped={v['skip']}")
            if v['fail'] or (not total and n not in LATE): bad.append(n + (' has failures' if v['fail'] else ' has no result: not conclusive'))
elif mode == 'coords':
    def table(p):
        d = collections.defaultdict(set)
        for l in read(p)[0].split('\n'):
            if l.count(':') == 2: g, n, v = l.split(':'); d[g + ':' + n].add(v)
        return d
    x, y = table(a[0]), table(a[1]); test = a[3:] == ['test']; f = {k: v for k, v in moves(a[2]).items() if test or not v[2]}; seen = set()
    if not x or not y: bad.append('an input is empty')
    for k in sorted(set(x) | set(y)):
        if x.get(k) != y.get(k):
            o, n = ('/'.join(sorted(s.get(k, ()))) or '-' for s in (x, y)); w = f.get(k); seen.add(k)
            tell(a[2], ' '.join(('ADDED' if k not in x else 'GONE' if k not in y else 'MOVED', k, o, '->', n)), w is not None and w[1] == n and (test or w[0] == o))
    for k in sorted(set(f) - seen): print('FORECAST-NOT-SEEN', k, *f[k][:2], '  [NOT-FORECAST]')
    print(f'coordinates {len(x)} -> {len(y)}')
elif mode == 'comps':
    N = '{https://schema.gradle.org/dependency-verification}'; k = a[0]
    old = {(c.get('group'), c.get('name'), c.get('version')) for c in ET.parse(a[1]).getroot().iter(N + 'component')}; new = {tuple(l.split(':')) for l in read(a[2])[0].split('\n') if l}
    want = {tuple(c.split(':')) + (v[1],) for c, v in moves(k).items() if v[1] != '-'} | {tuple(e.split(':')) for e in EXTRA.get(k, [])}; want = {w for w in want if w not in old}
    fam = {w[:2] for w in want} | {(w[0],) for w in want}
    for c in sorted(new - want): print('OTHER', ':'.join(c), '(a version of a raised library)' if c[:2] in fam else '(a BOM or parent)' if re.search(r'-(bom|parent)$|^oss-parent$', c[1]) else '(same group as a raised library)' if c[:1] in fam else '(FOREIGN)')
    for c in sorted(want - new): print('FORECAST-NOT-SEEN', ':'.join(c))
    print(f'added {len(new)}, forecast {len(want)}, both {len(new & want)}')
elif mode == 'manifest':
    N = '{http://schemas.android.com/apk/res/android}'
    def rows(p):
        out = collections.defaultdict(list)
        def walk(e, path):
            here = path + '/' + e.tag + (f"[{e.get(N + 'name')}]" if e.get(N + 'name') else ''); out[here].append(tuple(sorted((k.replace(N, ''), v) for k, v in e.attrib.items())))
            for s in e: walk(s, here)
        walk(ET.parse(p).getroot(), ''); return out
    x, y = rows(a[0]), rows(a[1])
    for k in sorted(set(x) | set(y)):
        l = 'GONE ' + k if k not in y else f'ADDED {k} {dict(y[k][0])}' if k not in x else f'CHANGED {k} {sorted(set(x[k][0]) ^ set(y[k][0]))}' if sorted(x[k]) != sorted(y[k]) else ''
        if l: tell(a[2], l, any(re.search(p, l) for p in MANI.get(a[2], [])), True)
    n, m = (sum(map(len, s.values())) for s in (x, y)); tell(a[2], f'elements {n} -> {m}', m - n == ELEMENTS.get(a[2], 0))
elif mode == 'packaged':
    def rows(p):                                                   # one row for each element: its path of tags, its name, its attributes
        out, path = [], []
        for l in read(p)[0].split('\n'):
            m = re.match(r'( *)E: (\S+)', l); n = re.match(r' *A: (\S+?)(?:\(0x[0-9a-f]+\))?=(.*)', l)
            if m: path = [q for q in path if q[0] < len(m[1])] + [(len(m[1]), m[2])]; out.append(['/'.join(q[1] for q in path[-2:]), {}])
            elif n and out: out[-1][1][n[1].split(':')[-1].split('/')[-1]] = re.sub(r' \(Raw.*', '', n[2])
        return collections.Counter(f"{k} {json.dumps(v, sort_keys=True)}" for k, v in out)
    def ids(p): return dict(re.findall(r'^\s*resource (0x[0-9a-f]{8}) (\S+)', read(p)[0], re.M))
    def named(c, i): return collections.Counter(re.sub(r'@(0x7f[0-9a-f]{6})', lambda m: '@' + i.get(m[1], m[1]), k) for k in c.elements())
    x, y = rows(a[0]), rows(a[1]); i, j = ids(a[2]), ids(a[3])
    if not x or not y or not i or not j: bad.append('an input is empty')
    raw = sum((x - y).values()); x, y = named(x, i), named(y, j); print(f'rows that differ {raw} by number, {sum((x - y).values())} by name')
    for s, c in (('-', x - y), ('+', y - x)):
        for k in sorted(c.elements()): tell(a[4], s + ' ' + k, any(re.search(p, s + ' ' + k) for p in MANI.get(a[4], [])), True)
    n, m = sum(x.values()), sum(y.values()); tell(a[4], f'elements {n} -> {m}', m - n == ELEMENTS.get(a[4], 0))
elif mode == 'entries':
    x, y = (set(filter(None, read(p)[0].split('\n'))) for p in a[1:3]); k = a[3]
    plus, minus = ({LIC % e[4:] if e.startswith('LIC ') else e if e.startswith('res/') else MARK % e for e in s} for s in ENTRY.get(k, ((), ())))
    if not x or not y: bad.append('an input is empty')
    n = lambda s: sum(e.startswith('res/') for e in s)
    hashed = a[0] == 'release'                                     # there the names under res/ are shortened: only their number says something
    for s, d, f in (('-', x - y, minus), ('+', y - x, plus)):
        for e in sorted(d):
            if hashed and e.startswith('res/'): continue
            kind = 'service file, its name is R8\'s' if hashed and re.match(r'META-INF/services/[\w-]{1,3}$', e) else 'number of dex files' if re.match(r'classes\d*\.dex$', e) else ''
            tell(k, f'{s} {e}' + (f' ({kind})' if kind else ''), e in f or bool(kind), not re.match(r'res/|META-INF/[^/]+\.version$|META-INF/.*LICENSE\.txt$|META-INF/services/', e))
    for e in sorted((plus - y) | (minus & y)):
        if not (hashed and e.startswith('res/')): print('forecast, not seen:', e)
    if hashed and n(x) != n(y): tell(k, f'res/ files {n(x)} -> {n(y)}', n(y) - n(x) == n(plus))
    print(f'entries {len(x)} -> {len(y)}, res/ {n(x)} -> {n(y)}')
elif mode == 'kept':
    x, y = (set(filter(None, read(p)[0].split('\n'))) for p in a[:2]); pat, num = KEPT.get(a[2], (None, 0))
    if not x or not y: bad.append('an input is empty')
    for e in sorted(x - y): tell(a[2], '- ' + e, bool(pat and re.match(pat, e)) and not re.match(BYNAME, e), bool(re.match(BYNAME, e)))
    for e in sorted(y - x): tell(a[2], '+ ' + e, False)
    tell(a[2], f'kept names {len(x)} -> {len(y)}: {len(y - x)} new, {len(x - y)} gone, forecast 0 and {num}', (len(y - x), len(x - y)) == (0, num))
elif mode == 'rules':
    def secs(p):
        d, cur = collections.defaultdict(list), None
        for l in read(p)[0].split('\n'):
            if l.startswith('=== '): cur = l[4:]; d[cur]
            elif cur is not None and l.strip(): d[cur].append(l.strip())
        return d
    x, y = secs(a[0]), secs(a[1]); want = RULES.get(a[2], {})
    if not x or not y: bad.append('an input is empty')
    for s in sorted(set(x) | set(y) | set(want)):
        o, n = collections.Counter(x.get(s, [])), collections.Counter(y.get(s, [])); f = collections.Counter(want.get(s, []))
        d = ['- ' + l for l in (o - n).elements()] + ['+ ' + l for l in (n - o).elements()]; notes = [l for l in d if l[2] == '#']; d = [l for l in d if l[2] != '#']
        if (s in x) == (s in y) and not d and not notes and not f: continue
        print('NEW' if s not in x else 'GONE' if s not in y else 'CHANGED' if d else 'comments' if notes else 'same', s, f'({len(notes)} comment lines)' if notes else '')
        if (s in x) != (s in y): tell(a[2], '  section ' + ('new' if s in y else 'gone'), s in want and s in y)
        for l in d: ok = f[l] > 0; f[l] -= ok; tell(a[2], '  ' + l, ok, bool(re.match(BADRULE, l)))
        if a[2] != '-':
            for l in sorted((+f).elements()): print('FORECAST-NOT-SEEN', s, l, '  [NOT-FORECAST]')
elif mode == 'verdict':
    t = read(a[0])[0].split('\n'); s = [l for l in t if l.endswith('[STOP]')]; n = [l for l in t if l.endswith('[NOT-FORECAST]')]
    b = [l for l in t if l.startswith(('Traceback', 'STOP ')) or re.match(r'(?!cov-diff)[a-z]+-exit=(?!0$)', l)]; parts = sum(bool(re.match(r'(manifest|packaged|entries|coords|kept|rules|names)-exit=0$', l)) for l in t)
    print(f"VERDICT as-forecast={sum(l.endswith('[as forecast]') for l in t)} not-forecast={len(n)} stop={len(s)} broken={len(b)} parts={parts}/12"); [print(' ', l) for l in s + n + b]
    if b or parts != 12: bad.append('a comparison broke or is missing: row D11')
elif mode == 'lint':
    def rows(p): return collections.Counter((i.get('id'), i.get('severity'), ' '.join(i.get('message').split())) for i in ET.parse(p).getroot().iter('issue') if not i.get('id').startswith('LintBaseline'))
    x, y = rows(a[0]), rows(a[1])
    for k in sorted((y - x).elements()): print('NEW', *k)
    for k in sorted((x - y).elements()): print('GONE', *k)
    print(f'findings {sum(x.values())} -> {sum(y.values())}')
elif mode == 'names':
    def table(p): return dict(re.findall(r'^((?:com\.zegoggles\.smssync|com\.fsck\.k9)\.[^ ]+) -> ([^ ]+):$', read(p)[0], re.M))
    x, y = table(a[0]), table(a[1]); moved = 0
    if not x or not y: bad.append('an input is empty')
    for k in sorted(set(x) | set(y)):
        if k not in y: print('GONE', k, ' [STOP]')
        elif k not in x: print('NEW', k, ' [STOP]')
        elif x[k] != y[k]:
            if x[k] == k or y[k] == k: print('KEPT-NAME-LOST' if x[k] == k else 'KEPT-NAME-GAINED', k, y[k], ' [STOP]' if x[k] == k else '')
            else: moved += 1
    print(f'classes {len(x)} -> {len(y)}; another short name: {moved}')
elif mode == 'ctx':
    w = [l for l in open(a[0], encoding='utf-8', errors='replace') if l.startswith('w: ')]; hit = [l for l in w if 'coroutineContext' in l and re.search(r'(Backup|Restore)Worker\.kt', l)]
    print(f'kotlin-warnings={len(w)} coroutineContext-in-the-workers={len(hit)}')
    if not w: print('ctx=BLIND'); sys.exit(2)
    if hit: bad.append('a Kotlin warning names coroutineContext in a worker')
elif mode == 'wm':
    pat = r'(has|have) been deprecated|scheduled to be removed|is (now )?deprecated and|has deprecated support|no longer supported|Deprecated Gradle features'
    def norm(l): return re.sub(r'\s+', ' ', re.sub(r"[A-Za-z]:[\\/][^\s'\"]*[\\/]", '', re.sub(r' Consult the upgrading guide.*', '', l))).strip()
    c = collections.Counter(norm(l) for l in open(a[0], encoding='utf-8', errors='replace') if re.search(pat, l) and not l.startswith('    '))   # four blanks: the text of a compiler's warning
    c.update('Problem: ' + norm(l) for l in open(a[0], encoding='utf-8', errors='replace') if l.startswith('Problem found: ') and 'Kotlin compiler' not in l)
    rows = [f'{n} {l}' for l, n in sorted(c.items())]; n = sum(v for l, v in c.items() if 'Properties should be assigned using' in l)
    head = [l for l in read(a[1])[0].split('\n') if l.startswith('state ')] if os.path.exists(a[1]) else []
    write(a[1], '\n'.join(head + rows) + '\n', False); print(f'gradle-warnings={sum(c.values())} kinds={len(c)} assignments={n}')
    if len(a) > 2:
        old = {l for l in read(a[2])[0].split('\n') if re.match(r'\d+ ', l)}
        if not old: bad.append('the previous record is empty')
        for l in sorted(set(rows) - old): print('NEW', l)
        for l in sorted(old - set(rows)): print('GONE', l)
    if not n: bad.append('BLIND: not one of the known deprecations of the build files: this log is not one of a run with --warning-mode all')
elif mode in ('published', 'complete'):
    import urllib.request, urllib.error
    report = [l for l in read(a[2])[0].split('\n') if l] if os.path.exists(a[2]) else []; last = report[-1] if report else ''; rows = [l for l in report if not l.startswith('COMPLETE')]
    if mode == 'published' and report: write(a[2], '\n'.join(rows) + '\n', False)      # from here on the report is unfinished, whatever happens
    N = '{https://schema.gradle.org/dependency-verification}'; HOME = os.path.join(os.path.expanduser('~'), '.gradle/caches/modules-2/files-2.1')
    HOST = {'google': 'https://dl.google.com/dl/android/maven2/', 'central': 'https://repo.maven.apache.org/maven2/'}
    def table(p): return {(c.get('group'), c.get('name'), c.get('version'), f.get('name')): {h.get('value') for h in f.iter(N + 'sha256')} for c in ET.parse(p).getroot().iter(N + 'component') for f in c.findall(N + 'artifact')}
    x, y = table(a[0]), table(a[1]); todo = [k for k in sorted(y) if y[k] != x.get(k)]
    if mode == 'complete':
        need = sorted((f'{g}:{n}:{v}', f, '/'.join(sorted(y[g, n, v, f]))) for g, n, v, f in todo); have = sorted(tuple(l.split('\t')[:3]) for l in rows); res = collections.Counter(l.split('\t')[-1] for l in rows)
        if not report: bad.append('there is no report, or it is empty')
        elif not last.startswith('COMPLETE\t'): bad.append('the report has no last line COMPLETE: the comparison was cut off, or did not end well')
        elif last.split('\t')[1] != 'vm=' + blob(a[1]): bad.append('the report was made for another state of the file')
        if not need: bad.append('nothing was added')
        if need != have: bad.append(f'added files without a line {len(set(need) - set(have))}, lines without an added file {len(set(have) - set(need))}')
        if set(res) - {'equal', 'not-published'}: bad.append('results that hold a commit back: ' + ', '.join(sorted(set(res) - {'equal', 'not-published'})))
        if not res['equal']: bad.append('no file was equal: nothing was compared')
        print(f"compared {len(rows)} of {len(need)}, equal {res['equal']}"); [print('not published, listed:', *l.split('\t')[:2]) for l in rows if l.endswith('\tnot-published')]
        print('complete-exit=%d' % bool(bad)); [print('STOP', b) for b in bad]; sys.exit(bool(bad))
    done = {tuple(l.split('\t')[:3]): l for l in rows if l.endswith('\tequal')}   # a second call asks only for the rest
    out, shut = [], set()
    def ask(host, path):
        time.sleep(1)
        try:
            r = urllib.request.urlopen(urllib.request.Request(HOST[host] + path, headers={'User-Agent': 'checksum-check'}), timeout=60).read(400).decode('ascii', 'replace').split()[0].lower()
            if re.fullmatch('[0-9a-f]{%d}' % {'sha1': 40, 'sha256': 64, 'sha512': 128}[path.rsplit('.', 1)[1]], r): return r
            print('FAULT the answer is no checksum', host, path); return False
        except urllib.error.HTTPError as e:
            if e.code in (403, 429): shut.add(host); print('REFUSED', host, e.code)
            elif e.code != 404: print('FAULT HTTP', e.code, host, path); return False
        except (OSError, IndexError) as e: print('FAULT', type(e).__name__, host, path); return False
        return None
    def cached(g, n, v, f, want):                                  # the file in the local cache whose SHA-256 is the entry
        for p in glob.glob(os.path.join(HOME, g, n, v, '*', '*')):
            b = open(p, 'rb').read()
            if hashlib.sha256(b).hexdigest() in want: return b
    def url(g, n, v, f):                                           # a module file can publish a file under another path
        for p in glob.glob(os.path.join(HOME, g, n, v, '*', n + '-' + v + '.module')):
            for var in json.load(open(p, encoding='utf-8'))['variants']:
                for e in var.get('files', []):
                    if e['name'] == f: return e['url']
        return f if f.startswith(n + '-' + v) or f.endswith(('.pom', '.module')) else n + '-' + v + os.path.splitext(f)[1]
    for k in todo:
        g, n, v, f = k; c = f'{g}:{n}:{v}'
        s = '/'.join(sorted(y[k])); old = done.get((c, f, s))
        if old: out.append(old); continue
        order = ['google', 'central'] if re.match(r'androidx\.|com\.android\.|com\.google\.(android|testing\.platform)', g) else ['central', 'google']; res = None
        for host in order:
            if host in shut: res = ('-', '-', 'not-asked'); continue
            path = os.path.normpath('/'.join((g.replace('.', '/'), n, v, url(g, n, v, f)))).replace('\\', '/')
            for kind in ('sha256', 'sha512', 'sha1'):
                p = ask(host, path + '.' + kind)
                if host in shut or p is False: res = ('-', '-', 'not-asked'); break
                if p:
                    if kind == 'sha256': ok = p in y[k]
                    else: b = cached(g, n, v, f, y[k]); ok = None if b is None else hashlib.new(kind, b).hexdigest() == p
                    res = (host, kind, 'equal' if ok else 'no-cached-file' if ok is None else 'DIFFERENT'); break
            if res and res[2] != 'not-asked': break
        out.append('\t'.join((c, f, s) + (res or ('-', '-', 'not-published'))))
        write(a[2], '\n'.join(out) + '\n', False)                  # after each file: an interrupted call loses nothing
    write(a[2], '\n'.join(out) + '\n', False); q = collections.Counter(l.split('\t')[-1] for l in out)
    print('PUBLISHED files=%d ' % len(todo) + ' '.join(f'{w}={q[w]}' for w in ('equal', 'DIFFERENT', 'not-published', 'no-cached-file', 'not-asked')))
    for l in out:
        if not l.endswith('\tequal'): print(' ', l)
    if q['DIFFERENT']: bad.append('a checksum is not the published one')
    if q['not-asked']: bad.append('not every file was compared: a host has refused, or a request failed')
    if not todo: bad.append('nothing was added')
    elif not q['equal']: bad.append('no file was equal: nothing was compared')
    if q['no-cached-file']: bad.append('a file could not be compared: the local cache does not hold it')
    if not bad: write(a[2], '\n'.join(out + ['\t'.join(('COMPLETE', 'vm=' + blob(a[1]), f'files={len(out)}'))]) + '\n', False)
elif mode == 'aar':
    g, n, v = a[0].split('/'); f = glob.glob(os.path.join(os.path.expanduser('~'), '.gradle/caches/modules-2/files-2.1', g, n, v, '*', '*.aar'))
    if len(f) != 1: sys.exit(f'aar=STOP {len(f)} files')
    z = zipfile.ZipFile(f[0]); print(os.path.basename(f[0]), 'sha256', hashlib.sha256(open(f[0], 'rb').read()).hexdigest())
    for e in ET.fromstring(z.read('AndroidManifest.xml')).iter():
        if e.tag in ('provider', 'service', 'receiver', 'uses-permission', 'uses-library', 'meta-data', 'uses-sdk'): print(e.tag, {k.split('}')[-1]: w for k, w in e.attrib.items() if 'tools' not in k})
elif mode == 'db':
    import sqlite3
    st = {0: 'ENQUEUED', 1: 'RUNNING', 2: 'SUCCEEDED', 3: 'FAILED', 4: 'BLOCKED', 5: 'CANCELLED'}
    try:
        con = sqlite3.connect(os.path.join(a[0], 'androidx.work.workdb')); v, n = con.execute('PRAGMA user_version').fetchone()[0], 0
        for r in con.execute('SELECT n.name, substr(s.id,1,8), s.state, s.interval_duration, s.period_count, s.generation, s.run_attempt_count, s.last_enqueue_time, s.stop_reason, s.worker_class_name FROM workname n JOIN workspec s ON s.id = n.work_spec_id ORDER BY s.last_enqueue_time'):
            n += 1; print(f"ENTRY name={r[0]} id8={r[1]} state={st.get(r[2], r[2])} periodic={'yes' if r[3] else 'no'} period_count={r[4]} generation={r[5]} run_attempts={r[6]} last_enqueue_ms={r[7]} stop_reason={r[8]} worker={r[9].split('.')[-1]}")
        con.close(); print(f'SUMMARY user_version={v} entries={n}')
    except sqlite3.Error as e: bad.append('database not readable: ' + type(e).__name__)
else: sys.exit(__doc__)
for b in bad: print('STOP', b)
print(f'{mode}-exit={1 if bad else 0}'); sys.exit(1 if bad else 0)
```

#### T-2 `sdlc/artifacts/build/sprints/sprint-025/U-073/evidence/tools/s73.sh`

```bash
# U-073: the plan's commands as functions. At the head of every call, from the repository root:
#   export WORK=<the work folder the brief names>; . sdlc/artifacts/build/sprints/sprint-025/U-073/evidence/tools/s73.sh
unset MSYS_NO_PATHCONV
SP=sdlc/artifacts/build/sprints; W=$SP/sprint-025/U-073; E=${E73:-$W/evidence}; TT=$W/evidence/tools; LOG=$W/implementation-log.md; ML=$E/mutation-log.md
T=$SP/sprint-020/U-063/evidence/tools; T68=$SP/sprint-024/U-068/evidence/tools; T71=$SP/sprint-025/U-071/evidence/tools
R=app/build/test-results/testDebugUnitTest; JX=app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml; LR=app/build/reports/lint-results-debug.xml
MD=app/build/intermediates/merged_manifests; MAP=app/build/outputs/mapping/release; VM=gradle/verification-metadata.xml
APKD=app/build/outputs/apk/debug/app-debug.apk; APKR=app/build/outputs/apk/release/app-release-unsigned.apk
CODE="app k9mail-vendored metadata build.gradle settings.gradle gradle gradle.properties gradlew gradlew.bat"
CONFS="releaseRuntimeClasspath debugRuntimeClasspath debugUnitTestRuntimeClasspath"
[ -f settings.gradle ] && [ -d "$SP" ] || { echo "s73=STOP not at the repository root"; return 1; }
[ -n "$WORK" ] || { echo "s73=STOP WORK is not set"; return 1; }
L=$WORK/logs; mkdir -p "$L" "$WORK/keep" "$WORK/out" "$E/mutations" || return 1
py() { python -B -I -X utf8 "$@"; }
u() { py "${U73:-$TT/u073.py}" "$@"; }
SDK="$(py $T68/sdk_dir.py | tr -d '\r')"; AAPT2="$SDK/build-tools/36.0.0/aapt2"; JDKBIN="$(command ls -d "/c/Program Files/Java/"jdk-25* | tail -n 1)/bin"
OFF="--console=plain --offline --no-build-cache --no-configuration-cache -Pandroid.builder.sdkDownload=false"        # every run but the writer pass and the lint run
ON="--console=plain --no-configuration-cache -Pandroid.builder.sdkDownload=false"                                      # the Android plugin never fetches an SDK package
TEST=":app:testDebugUnitTest --rerun"
GATES="clean :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestReport :app:jacocoTestCoverageVerification :app:assembleRelease"
san() { : > "$2"; py $T/sanitize.py "$@" || echo "san=STOP $2"; }                  # an empty file is a failed record
net() { local f="$L/$1.log"; if grep -qiE '(status code|response code:?|HTTP/[0-9.]+):? *(403|429)([^0-9]|$)|too many requests|retry-after' "$f"; then echo "net=REFUSED: row D1"
  elif grep -qE '(Connect|Read|Connection|connect) timed out|Connection reset|UnknownHostException|Could not (GET|HEAD)' "$f"; then echo "net=FAULT: row D2"; else echo "net=ok"; fi; }
busy() { "$JDKBIN/jps.exe" -l 2>/dev/null | tr -d '\r' | grep 'GradleWrapperMain' | sed 's/^[0-9]* //' | sort | uniq -c; ./gradlew --status 2>/dev/null | grep -E ' BUSY '; echo "busy-end"; }
passed() { [ "$(tail -n 1 "$L/$1.log")" = "exit=0" ]; }

# run <name> <Gradle arguments>: one Gradle run in the foreground; a log is never overwritten
run() { local n=$1 b; shift; RAN=no; [ -e "$L/$n.log" ] && { echo "run=STOP $n.log exists: use the Repeat command"; return 1; }
  case "$*" in *refresh-dependencies*|*dependency-verification*) echo "run=STOP not allowed in this story"; return 1 ;; esac
  case "$*" in *write-verification-metadata*) case "$n" in *-writer) ;; *) echo "run=STOP writer mode"; return 1 ;; esac ;; esac
  case "$*" in *warning-mode*) case "$n" in *-wm) ;; *) echo "run=STOP --warning-mode hides the compiler's warnings: only wm has it"; return 1 ;; esac ;; esac
  b=$(busy); [ "$b" = busy-end ] || { echo "$b"; echo "run=STOP Gradle is in use"; return 1; }
  case "$*" in *testDebugUnitTest*) rm -rf app/build/test-results/testDebugUnitTest ;; esac; RAN=yes; echo "$n started $(date -u +%H:%M:%S)"
  ./gradlew "$@" > "$L/$n.log" 2>&1; echo "exit=$?" >> "$L/$n.log"; echo "$n ended $(date -u +%H:%M:%S)"
  grep -E '^BUILD |^exit=|tests completed' "$L/$n.log"; net "$n"; case "$*" in *--offline*) grep -qE 'Dependency verification failed|No cached version|Could not resolve' "$L/$n.log" && echo "deps=FAILED: row D1a" ;; esac; if grep -lq 'robolectric-download-lock' "$L/$n.log" $R/*.xml 2>/dev/null; then echo "lock=YES: row D3"; fi; passed "$n"; }      # true only after exit=0

# --- the dependency-changing increments ---
# writer <increment> [<run prefix>]: the file is HEAD's again, then ONE writer pass
writer() { local k=$1 n=${2:-$1}; git -c core.autocrlf=true restore --source=HEAD --worktree -- $VM; [ -z "$(git status --porcelain -- $VM)" ] || { echo "writer=STOP $VM is not HEAD's"; return 1; }
  cp $VM "$WORK/$k-vm-old.xml"; run $n-writer $ON --write-verification-metadata sha256 --continue clean help test lint jacocoTestReport assembleRelease :app:assembleDebug :app:testDebugUnitTest :app:jacocoTestCoverageVerification
  [ $RAN = yes ] && [ -s $LR ] && cp $LR "$WORK/$k-lint.xml"; [ $RAN = yes ] && echo "$n-writer" > "$WORK/$k-lint-run"; }
proof() { local k=$1; { echo "components before $(grep -c '<component ' "$WORK/$k-vm-old.xml") after $(grep -c '<component ' $VM)"; py $T71/vm_proof.py "$WORK/$k-vm-old.xml" $VM $E/$k-vm-added.txt; echo "vm-proof-exit=$?"; echo "also-trust=$(grep -c 'also-trust' $VM)"
  u comps $k "$WORK/$k-vm-old.xml" $E/$k-vm-added.txt; py $T71/cold_meta.py $VM "$HOME/.gradle/caches/modules-2/files-2.1" "$WORK/$k-vm-old.xml"; echo "cold-meta-exit=$?"; } > "$WORK/out/$k-proof" 2>&1; san "$WORK/out/$k-proof" $E/$k-vm-proof.txt; cat $E/$k-vm-proof.txt; }
# pub <increment>: each added checksum against the one the repository publishes; no Gradle, no artifact; a second call asks only for what is missing
pub() { u published "$WORK/$1-vm-old.xml" $VM $E/$1-published.txt > "$WORK/out/$1-pub" 2>&1; cat "$WORK/out/$1-pub"; }
# lintev <increment>: ids and counts of its last lint result, and what is new against the baseline run I0
lintev() { local k=$1 log; log="$L/$(cat "$WORK/$k-lint-run").log"; { py $T68/lint_ids.py "$WORK/$k-lint.xml"; echo "baseline-entries $(grep -c '^ *<issue *$' app/lint-baseline.xml)"; grep -hE 'Lint found|listed in the baseline file' "$log" | sort -u; u lint "$WORK/I0-lint.xml" "$WORK/$k-lint.xml"; } > "$WORK/out/$k-lint" 2>&1
  san "$WORK/out/$k-lint" $E/$k-lint.txt; cat $E/$k-lint.txt; }
# lint <increment> [<run prefix>]
lint() { run ${2:-$1}-lint $ON :app:lintDebug; [ $RAN = yes ] || return 1; [ -s $LR ] && cp $LR "$WORK/$1-lint.xml"; echo "${2:-$1}-lint" > "$WORK/$1-lint-run"; lintev $1; }

# state73: the build files and the verification file a record was made on
state73() { echo "state $(git hash-object app/build.gradle k9mail-vendored/build.gradle $VM | cut -c1-12 | paste -sd' ')"; }
# wm <increment> <previous increment or -> [<run prefix>]: Gradle's own warnings, and at a raise AC-14 (f)'s enforced :app:assembleDebug; nothing about the compilers is read from it
wm() { local k=$1 p=${2:?} n=${3:-$1} f; f=$E/$k-gradle-warnings.txt; run $n-wm $OFF --warning-mode all clean :app:assembleDebug || return 1; state73 > "$WORK/out/$k-wm"
  u wm "$L/$n-wm.log" "$WORK/out/$k-wm" $([ "$p" = - ] || echo "$E/$p-gradle-warnings.txt") | tee "$WORK/out/$k-wm-screen"; { cat "$WORK/out/$k-wm"; grep -E '^(NEW|GONE|gradle-warnings|STOP|wm-exit)' "$WORK/out/$k-wm-screen"; echo "run $n-wm $(tail -n 1 "$L/$n-wm.log")"; } > "$WORK/out/$k-wm-all"; san "$WORK/out/$k-wm-all" $f; }

# gates <increment> [<run prefix>]: one run with every gate, then a short report for each of the three classpaths
gates() { local k=$1 n=${2:-$1} c; run $n-gates $OFF $GATES || return 1; echo "$n" > "$WORK/$k-gates-name"
  for c in $CONFS; do run $n-$c $OFF :app:dependencies --configuration $c || { echo "gates=STOP the report $c did not pass"; return 1; }; done; }

# --- the records of the last gates run: rec <increment> <previous increment or -> ---
rec() { local k=${1:?} p=${2:?} m n a f c q; [ "$p" = - ] && p=; m=$(cat "$WORK/$k-gates-name"); n=$m-gates; passed $n || { echo "rec=STOP the run $n did not pass"; return 1; }
  san "$L/$n.log" $E/$k-gates.txt --grep '^(BUILD |FAILURE|> Task :app:(assemble|testDebug|jacoco|minify)|exit=)|tests completed|FAILED$'
  { py $T/junit_totals.py $R; echo "count $(git grep --untracked -h '@Test' -- 'app/src/test/**/*.java' 'app/src/test/**/*.kt' | grep -c '@Test')"; echo "ignore $(git grep --untracked -hE '^\s*@Ignore(\s|\(|$)' -- app/src/test | wc -l)"; u ac23 $R; } > $E/$k-cases.txt
  cp $JX "$WORK/$k-jacoco.xml"; { py $T71/cov_floors.py app/build.gradle $JX; echo "floors-exit=$?"; } > $E/$k-coverage.txt; py $T71/jacoco_class_lines.py $JX > $E/$k-classes.txt; py $T68/jacoco_inventory.py $JX $E/$k-inventory.json > /dev/null
  q=; [ -n "$p" ] && q="$L/$(cat "$WORK/$p-run").log"
  { u ctx "$L/$n.log"; py $T71/inv_check.py kwarn "$L/$n.log" ${q:+"$q"}; grep -nE '^warning: |\.java:[0-9]+: warning: ' "$L/$n.log" | cut -d: -f2- | sed 's/^/JAVAC /'; } > "$WORK/out/$k-warn" 2>&1; san "$WORK/out/$k-warn" $E/$k-warnings.txt
  for a in debug release; do c=Debug; f=$APKD; [ $a = release ] && { c=Release; f=$APKR; }; cp $MD/$a/process${c}Manifest/AndroidManifest.xml $E/$k-merged-$a.xml; "$AAPT2" dump xmltree --file AndroidManifest.xml $f > $E/$k-packaged-$a.txt; "$AAPT2" dump resources $f > "$WORK/$k-res-$a.txt"
    echo "$a $(py $T71/r8_check.py zip-list $f $E/$k-entries-$a.txt | tr -d '\r') so=$(grep -c '\.so$' $E/$k-entries-$a.txt) sha256=$(sha256sum $f | cut -d' ' -f1)"; done > $E/$k-apk.txt
  { "$JDKBIN/javap" -v -cp app/build/intermediates/javac/debug/compileDebugJavaWithJavac/classes com.zegoggles.smssync.App | grep 'major'; "$JDKBIN/javap" -v -cp app/build/intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes com.zegoggles.smssync.service.BackupWorker | grep 'major'
    "$JDKBIN/javap" -v -cp k9mail-vendored/build/intermediates/javac/debug/compileDebugJavaWithJavac/classes com.fsck.k9.mail.Address | grep 'major'; } | tr -d ' \r' | paste -sd' ' >> $E/$k-apk.txt
  echo "SwitchingProvider $(for a in debug release; do grep -c SwitchingProvider app/build/generated/hilt/component_sources/$a/com/zegoggles/smssync/DaggerApp_HiltComponents_SingletonC.java; done | paste -sd' ')" >> $E/$k-apk.txt
  grep -oE '^([A-Za-z0-9_.$]+) -> \1:' $MAP/mapping.txt | sed 's/ -> .*//' | LC_ALL=C sort > $E/$k-kept-names.txt; cp $MAP/mapping.txt "$WORK/$k-mapping.txt"
  san $MAP/configuration.txt "$WORK/out/$k-conf"; py $T71/r8_check.py normalize "$WORK/out/$k-conf" "$WORK/out/$k-conf2" > /dev/null
  sed -E 's#^=== lib:(lifecycle[a-z-]*|savedstate|room-runtime)-android/#=== lib:\1/#' "$WORK/out/$k-conf2" > $E/$k-configuration.txt      # the -android part is compared with the library it was
  for c in $CONFS; do py $T71/deps_resolved.py "$L/$m-$c.log" $c $E/$k-$c.txt "$WORK/out/$k-$c-tree.txt" | sed "s/^/$c /"; done >> $E/$k-apk.txt
  inv $k >> $E/$k-apk.txt; state73 >> $E/$k-apk.txt; echo "$n" > "$WORK/$k-run"; [ -n "$p" ] && cmp73 $k $p
  head -n 3 $E/$k-cases.txt; echo "components $(grep -c '<component ' $VM)"; grep -E '^STOP|exit=' $E/$k-cases.txt; tail -n 2 $E/$k-coverage.txt; cat $E/$k-apk.txt; grep -E '^(ctx|TASK|STOP|NEW-W|GONE-W|kotlin-w|JAVAC)' $E/$k-warnings.txt
  for f in gates.txt cases.txt coverage.txt classes.txt inventory.json warnings.txt merged-debug.xml merged-release.xml packaged-debug.txt packaged-release.txt entries-debug.txt entries-release.txt apk.txt kept-names.txt configuration.txt $(printf '%s.txt ' $CONFS); do [ -s "$E/$k-$f" ] || echo "rec=STOP empty record $k-$f"; done; seen $k && echo "rec=done $k" || echo "rec=STOP the check of the compiler's warnings: row D5a, or D5 if ctx-exit=1"; }
seen() { grep -qx 'ctx-exit=0' $E/$1-warnings.txt && grep -qx 'kwarn-exit=0' $E/$1-warnings.txt; }
inv() { local k=$1 a F G S='androidx.work.impl.foreground.SystemForegroundService"' B='com.zegoggles.smssync.receiver.BackupBroadcastReceiver"'; for a in debug release; do F=$E/$k-packaged-$a.txt; G=$E/$k-merged-$a.xml
  echo "INV $a fgs=$(grep -A4 "=\"$S" $F | grep -c 'foregroundServiceType(0x01010599)=0x00000001')/$(grep -A6 "$S" $G | grep -c 'foregroundServiceType="dataSync"') init=$(grep -c InitializationProvider $F)/$(grep -c 'InitializationProvider"' $G) bbr=$(grep -A2 "=\"$B" $F | grep -c 'exported(0x01010010)=true')/$(grep -A5 "=\"$B" $F | grep -c '"com.zegoggles.smssync.BACKUP"') min=$(grep -c 'android:minSdkVersion="24"' $G) target=$(grep -c 'android:targetSdkVersion="35"' $G)"; done; }
# cmp73 <increment> <previous>: against the previous one each difference is judged by the forecast of section 3 (W0 is the raise, W only a comment); against I0 it is listed
cmp73() { local k=$1 p=$2 q a c f w; for q in $p I0; do w="$WORK/out/$k-cmp-$q"; f=$k; case $k in W0) f=W ;; W) f=none ;; esac; [ $q = $p ] || f=-
  { echo "#### $k against $q"
  for a in debug release; do echo "== merged manifest $a"; u manifest $E/$q-merged-$a.xml $E/$k-merged-$a.xml $f; echo "== packaged manifest $a"; u packaged $E/$q-packaged-$a.txt $E/$k-packaged-$a.txt "$WORK/$q-res-$a.txt" "$WORK/$k-res-$a.txt" $f; echo "== APK entries $a"; u entries $a $E/$q-entries-$a.txt $E/$k-entries-$a.txt $f; done
  for c in $CONFS; do echo "== $c"; u coords $E/$q-$c.txt $E/$k-$c.txt $f $(case $c in *UnitTest*) echo test ;; esac); done
  echo "== R8 kept names"; u kept $E/$q-kept-names.txt $E/$k-kept-names.txt $f; echo "== R8 configuration"; u rules $E/$q-configuration.txt $E/$k-configuration.txt $f
  echo "== mapping of the app and the mail library"; u names "$WORK/$q-mapping.txt" "$WORK/$k-mapping.txt"
  echo "== coverage"; py $T71/r8_check.py cov-diff $E/$q-classes.txt $E/$k-classes.txt "$WORK/$q-jacoco.xml" "$WORK/$k-jacoco.xml"; echo "cov-diff-exit=$?"; } > "$w" 2>&1; u verdict "$w" > "$w-v"; { echo; cat "$w-v"; } >> "$w"; [ $q = I0 ] && break; done
  { cat "$WORK/out/$k-cmp-$p"; [ $p = I0 ] || cat "$WORK/out/$k-cmp-I0"; } > "$WORK/out/$k-cmp"; san "$WORK/out/$k-cmp" $E/$k-compare.txt; cat "$WORK/out/$k-cmp-$p"; [ $p = I0 ] || { echo "against I0:"; grep -E '^VERDICT|broke' "$WORK/out/$k-cmp-I0-v"; }; }

# --- faults: write-ahead, one run, judge, restore, in one call: inj <id> [<name>] ---
inj() { local i=$1 n=${2:-$1}; u inject $i "$WORK/keep" $ML || { ls "$WORK/keep" | sed 's/^/NOT RESTORED /'; return 1; }
  run $n $OFF $TEST $(u classes $i); [ $RAN = yes ] && { grep -E '^BUILD |^exit=' "$L/$n.log"; u judge $i $R "$L/$n.log"; } > "$WORK/out/$n-judge" 2>&1; u restore $i "$WORK/keep" $ML
  if [ $RAN = yes ]; then san "$WORK/out/$n-judge" $E/mutations/$n.txt; { grep -E '^(RESULT|SET)' $E/mutations/$n.txt | sed "s/^/- $n: /"; echo "- $n: git diff -- app/src/main has $(git diff -- app/src/main | wc -l | tr -d ' ') lines"; } | tee -a $ML
  else echo "- $n: no run; the fault was taken out again" | tee -a $ML; echo "inj=STOP no run"; fi; git status --porcelain -- app/src/main; ls "$WORK/keep" | sed 's/^/NOT RESTORED /'; }

# --- the commit: commit73 <increment> "<message>" <files outside the story's folder>; explicit paths only ---
commit73() { local k=$1 m=$2 own; shift 2; git diff --cached --quiet || { echo "commit=STOP the index is not clean"; return 1; }
  [ -z "$(ls "$WORK/keep")" ] || { echo "commit=STOP a fault is not restored"; return 1; }
  [ "$(git status --porcelain --untracked-files=all -- $CODE | cut -c4- | LC_ALL=C sort)" = "$(printf '%s\n' "$@" | LC_ALL=C sort)" ] || { echo "commit=STOP not exactly the named files have changed:"; git status --porcelain --untracked-files=all -- $CODE; return 1; }
  own=$(git ls-files --others --modified --exclude-standard -- $E $LOG); py $T71/scan.py $own > "$WORK/out/$k-scan" 2>&1 || { cat "$WORK/out/$k-scan"; echo "commit=STOP scan"; return 1; }
  seen $k || { echo "commit=STOP the check of the compiler's warnings: row D5a, or D5 if ctx-exit=1"; return 1; }
  grep -qx "$(state73)" $E/$k-apk.txt && grep -qx "$(state73)" $E/$k-gradle-warnings.txt && grep -qx 'wm-exit=0' $E/$k-gradle-warnings.txt || { echo "commit=STOP the records of gates or wm are missing or of another state of the build files"; return 1; }
  case " $* " in *" $VM "*) grep -qx 'vm-proof-exit=0' $E/$k-vm-proof.txt && grep -qx 'also-trust=0' $E/$k-vm-proof.txt || { echo "commit=STOP the additions-only proof: row D6"; return 1; } ;; esac
  case " $* " in *" $VM "*) git show HEAD:$VM > "$WORK/out/$k-vm-head.xml"; u complete "$WORK/out/$k-vm-head.xml" $VM $E/$k-published.txt && [ "$(tail -n 1 "$WORK/out/$k-pub" 2>/dev/null)" = published-exit=0 ] || { echo "commit=STOP the comparison of the checksums: row D15"; return 1; } ;; esac
  git add -- "$@" $own 2>/dev/null; git diff --cached --name-only > "$WORK/out/$k-staged"; printf '%s\n' "$@" | grep -vxFf "$WORK/out/$k-staged" && { echo "commit=STOP not staged"; return 1; }
  git commit -q -m "U-073 $k: $m" -m "Co-Authored-By: Claude Opus 5.6 <noreply$(printf '\100')anthropic.com>"; git log -1 --format='%H %s'; git show --stat --format= HEAD -- $CODE; git status --porcelain -- $CODE; echo "commit=done $k"; }
tools73() { local b f n=0; while read -r b f; do [ "$(git hash-object "$f" 2>/dev/null)" = "$b" ] || { echo "tool-DIFFERS $f"; n=1; }; done <<LIST
c0d7be473761541285d9f4d07b66507d99aeedd1 $T/sanitize.py
f00abbea237465b2014fba23c989b5134aa66045 $T/junit_totals.py
932ae9786c6ecfec0bac2de3a7dee27376f88680 $T68/sdk_dir.py
b595090d10fcf8f237e452e2d4d813257472855a $T68/lint_ids.py
fc90292c488b1c4fd8492ad802f59fdfa17e900d $T68/jacoco_inventory.py
e51fd0a265e60b93a008665d045081c5573361cd $T71/r8_check.py
522ea48bfc0a0d8cdf9f4b6edbbc95ce39345cc4 $T71/inv_check.py
6c8679cd79ce3129161da11e2aa15702236caa32 $T71/jacoco_class_lines.py
7af8647c9bef62c1d6d5975c658a601d8aa77ee5 $T71/cov_floors.py
4af9b32aa1c860a9d9706a2c3b6e8ed5eef05278 $T71/vm_proof.py
dce2a40667c577acb946ed98022de04cd7acf554 $T71/cold_meta.py
aa71a23d3aaa5d52e0d381cf7913666d93d31e25 $T71/deps_resolved.py
e505d41313a5ef252a9ff004be4dc6d11abdf10c $T71/scan.py
LIST
  [ $n = 0 ] && echo "tools=ok"; }
# resume73 <last finished increment>: the check that opens a session
resume73() { git log --format='%h %s' --grep='^U-073 ' -n 10 | cat; git status --porcelain --untracked-files=all -- $CODE; echo "porcelain-end"; git diff --cached --name-only; echo "index-end"; ls "$WORK/keep"; echo "keep-end"; u state $(case $1 in W) echo W-comment ;; *) echo $1 ;; esac) | grep -E 'BAD|exit'; tools73
  for f in jacoco.xml mapping.txt res-debug.txt res-release.txt run; do [ -s "$WORK/$1-$f" ] && [ -s "$WORK/I0-$f" ] && echo "work $f ok" || echo "work $f MISSING: row D14"; done
  py $T71/jacoco_class_lines.py "$WORK/$1-jacoco.xml" > "$WORK/out/resume-classes" 2>/dev/null; [ "$(tr -d '\r' < "$WORK/out/resume-classes" | sha256sum)" = "$(tr -d '\r' < $E/$1-classes.txt | sha256sum)" ] && echo "work jacoco.xml gives the committed record ok" || echo "work jacoco.xml DIFFERS from the committed record: row D14"; busy; }
```

---

## 7. Steps

**The head of every shell call,** from the repository root:

```bash
export WORK="<the work folder the brief names>"; . sdlc/artifacts/build/sprints/sprint-025/U-073/evidence/tools/s73.sh
```

Durations are Gradle's own times from the logs of U-071, U-072 and U-089; `rec` adds under a minute, a dependency report 8 to 18 seconds. A `wm` run takes about 50 seconds (U-072: 46 and 47). "Run" counts the main Gradle runs: **44, the first of them made on 2026-12-26;** the three dependency reports after each gates run are not counted (30 in all, three made).

### 7.0 Repeating a step, or an increment that was interrupted

A log is never overwritten (`run=STOP … exists`). Each function takes a second name; the records always keep the increment's name:

| Step | Repeat |
|---|---|
| Gradle's warnings | `wm $K $PREV $K-r2` |
| Gates | `gates $K $K-r2 && rec $K $PREV` (`rec` takes the last gates run; `PREV` is `-` for I0, `W0` for W). At W then copy the debug APK again: the line `cp $APKD …` of W.5 |
| Writer pass | `writer $K $K-r2; proof $K; lintev $K; pub $K` (it starts from HEAD's file again) |
| Lint | `lint I0 I0-r2`, `lint L0 L0-r2`, `lint W W-r2` |
| A fault | `inj M-1a M-1a-r2` |
| `AC24-291`, `W-again` | the block of W.1 or W.4 with `N=AC24-291-r2` or `N=W-again-r2` |
| Checksums | `pub $K` again: it asks only for the files that have no `equal` line yet |

**After an interruption**, in this order (run once so with the stand-in, 12.4):

```bash
ls "$WORK/keep"                    # a copy there: u restore <id> "$WORK/keep" $ML   (before anything else)
resume73 <last committed increment>  # porcelain shows the files of the broken increment; state may say BAD for them, and only for them
u edit $K                          # "edited" or "is there already": both go on. A refusal: see below
```

Then the increment again from its writer pass (L0: from `u tests`), each step under its second name; `wm` and the gates follow every new writer pass, because `commit73` compares the state they were made on. A step that had ended with `exit=0` before the break, in the same increment and on the same files, is not repeated; `rec` alone can be called again. If `u edit` refuses, the file is in neither state: `git -c core.autocrlf=true restore --source=HEAD --worktree -- <the increment's files, by name>`, then `u edit $K`.

### Session 1 — baseline, R, A, P (runs 1 to 13; 12 to come, about 65 minutes)

#### I0 — Start and baseline (runs 1 to 4; AC-1)

**I0 again (ruling 244 (4)).** Run 1 stays in the record as what it is: a whole gate with the flag. Kept of it: its raw logs in `WORK`; its figures, which the second run must give again; `I0-warnings-blind.txt` and `I0-figures.txt`; and, copied now under names of their own, its records that `rec` writes anew. The log and the evidence folder stay. Before the two blocks below:

```bash
E=sdlc/artifacts/build/sprints/sprint-025/U-073/evidence; for f in gates cases coverage warnings apk; do cp $E/I0-$f.txt $E/I0-run1-$f.txt; done; mv $E/I0-start.txt $E/I0-run1-start.txt; command ls -1 $E | grep -c run1
```

Expected: 6. Then all of I0 from here: the tools are taken out anew (they replace the two files), the start is recorded anew (`START` is the commit with this amendment), and the runs have names that are free.

```bash
W=sdlc/artifacts/build/sprints/sprint-025/U-073; mkdir -p $W/evidence/tools
python -B -I -X utf8 -c "
import re, sys
t = open(sys.argv[1], encoding='utf-8', newline='').read().replace('\r\n', '\n')
for tag, lang, out in (('T-1', 'python', 'u073.py'), ('T-2', 'bash', 's73.sh')):
    b = re.search(r'^#### ' + tag + r' .*?^\x60{3}' + lang + r'\n(.*?)^\x60{3}$', t, re.S | re.M).group(1)
    open(sys.argv[2] + '/' + out, 'wb').write(b.encode()); print('written', out)
" $W/plan.md $W/evidence/tools
git hash-object --no-filters $W/evidence/tools/u073.py $W/evidence/tools/s73.sh
```

Expected: `written` twice, and the blobs `fae664c0d1eb3217829e2d1a0ae7559034b93ee4` and `d852337d53d9ffd03bafaca2a27a53a517563cf5`.

```bash
{ echo "START $(git rev-parse HEAD)"; git branch --show-current; git status --porcelain --untracked-files=all -- $CODE; echo "porcelain-end"; git diff --name-only 0c31586c HEAD -- $CODE; echo "changed-since-planning-end"
tools73; u state start; echo "components $(grep -c '<component ' $VM) also-trust $(grep -c 'also-trust' $VM)"; echo "waiting-marked-open $(grep -c 'Not yet in the code' sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-006-*.md)"; for r in 010 011 016 017 018 020 021 022 023 024 025 026; do echo "CR-$r $(grep -m1 '^status:' sdlc/artifacts/build/change-records/CR-$r-*.md)"; done
for s in U-067 U-068 U-069 U-070 U-071 U-072 U-074 U-075 U-076 U-077 U-078 U-079 U-080 U-081 U-082 U-083 U-084 U-085 U-086 U-087 U-088 U-089 BUG-045 BUG-049 BUG-051; do echo "$s $(grep -hm1 '^status:' $SP/sprint-02[345]/$s-*.md sdlc/artifacts/stories/$s-*.md 2>/dev/null | head -n 1)"; done
grep -c "Code not yet at v" sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md; command ls -1 $SP/sprint-023/U-067/evidence/mutation-log.md; grep -n minSdkVersion app/build.gradle
./gradlew --version | grep -E '^(Gradle|Kotlin|Daemon JVM|Launcher JVM)'; grep -n "gradle:9\|kotlin-gradle-plugin:" build.gradle; busy; } > "$WORK/out/I0-start" 2>&1; san "$WORK/out/I0-start" $E/I0-start.txt; cat $E/I0-start.txt
```

Expected: nothing before `porcelain-end` and before `changed-since-planning-end`; `tools=ok`; `state-exit=0`; `components 995 also-trust 0`; `waiting-marked-open 0`; every record `implemented`, every story `done`; `0`; the log's name; 24. Otherwise row D13.

```bash
wm I0 -                     # run 2, about 50 seconds
u wm "$L/I0-gates.log" "$WORK/out/run1-wm"; san "$WORK/out/run1-wm" $E/I0-run1-gradle-warnings.txt     # no run: what run 1's log says with the flag
```

```bash
gates I0 I0-r2 && rec I0 -  # run 3, about 4 minutes with the reports
```

```bash
lint I0                     # run 4, under a minute, online
```

Expected of `wm`: `exit=0`, `gradle-warnings=10 kinds=9 assignments=8`, `wm-exit=0`; for run 1's log 12, 9 and 8.

**Expected of the gates:** `exit=0`; `files=121 tests=1220 failures=0 errors=0 skipped=2`, `count 1220`, `ignore 2`; `ac23-exit=0`; `RULES 18`, `floors-exit=0`; the `INV` lines and figures of section 3; **`kotlin-warnings=33 coroutineContext-in-the-workers=0`, `ctx-exit=0`; three `TASK` lines with 2, 29 and 2; `kwarn-exit=0`;** seven `JAVAC` lines; `rec=done I0`, no `rec=STOP`, no `gates=STOP`. Another number of warnings above 0 is recorded with its lines and is no stop; `ctx=BLIND` or `STOP BLIND` is row D5a. The other figures equal run 1's. **Lint:** its record names how many entries the baseline has filtered (`were filtered out because they are listed in the baseline file`), a number above 0: without that line lint has seen nothing, row D7. Whatever else it says is the baseline (ruling 239 (5)); an online run can name newer versions and be red.

#### R, A, P — the pattern of a dependency increment (three runs each, 8 to 11 minutes)

With `K` = R (previous `I0`), then A (previous `R`), then P (previous `A`), in four calls, each with the head and `K=…; PREV=…`:

```bash
u edit $K                   # the version lines; all or nothing
writer $K; proof $K; lintev $K               # AC-14 (b) to (e): the file is HEAD's, ONE writer pass, the proof, the added components
```

```bash
pub $K                      # ruling 241 (6): each added checksum against the published one; no Gradle, a second for each file
```

```bash
wm $K $PREV                 # AC-14 (f): the enforced :app:assembleDebug, without writer mode; and Gradle's own warnings
```

```bash
gates $K && rec $K $PREV    # AC-14 (f), "then the gates"
```

- **`writer`:** its exit code may be 1 for lint alone (`--continue`); then its log names `:app:lintDebug` or `:app:lint` as the only failed task. Any other failed task: row D4 or D16.
- **`proof`:** `configuration block unchanged: True`, `removed-or-altered entries: 0`, `added entries` above 0, `vm-proof-exit=0`, **`also-trust=0`**. `comps`: `added … forecast … both …`, with every `OTHER` and `FORECAST-NOT-SEEN` line explained in the log by section 3.2. **Read `E/$K-vm-added.txt` line by line** all the same. `(FOREIGN)`, or `also-trust` above 0: row D6. `cold-meta`: `missing=0`, else row D10; `UNREAD-NEW` lines are recorded.
- **`lintev`:** `NEW` lines are judged by row D7.
- **`pub`:** `PUBLISHED files=<n> equal=<n> DIFFERENT=0 not-published=0 no-cached-file=0 not-asked=0`, `published-exit=0`, and the report's last line `COMPLETE`. Files to expect: 2 at R, 4 at A, about 20 at P, 14 at C, 70 at L, 35 at W. A `not-published` file is listed in the log with the paths that were asked (ruling 241 (6)); none is expected: both repositories publish these text files for every new version of this story that was asked (12.4). Everything else: row D15. `commit73` refuses anything less than a whole, clean report of this state of the file (section 6). After another writer pass `pub` is called again.
- **`wm`:** `exit=0` is the enforced run passed; no `deps=FAILED` (row D1a: stop). `gradle-warnings=10 kinds=9 assignments=8`, no `NEW` line; a `NEW` or `GONE` line is debt and goes into the log, no stop. `wm-exit=1`: `BLIND`, row D5a.
- **`gates`, `rec`:** as at I0, plus the comparison; no `NEW-WARNING` line (3.6). Expected: `VERDICT as-forecast=<n> not-forecast=0 stop=0 broken=0 parts=12/12`, and under `against I0:` the same `broken` and `parts`. A `NOT-FORECAST` line goes through 3.7; `[STOP]`: row D8; `broken` or fewer parts: row D11.

| K | Files of the commit | Blobs after `edit` | Beside the pattern |
|---|---|---|---|
| R | `app/build.gradle` `$VM` | `7d1f4fe0…` | `grep -nE "alpha\|beta\|rc[0-9]" app/build.gradle k9mail-vendored/build.gradle` shows three comment lines and no dependency (AC-3). `grep -ohE '<testsuite [^>]*MainActivityRestoreTest"[^>]*' $R/*.xml` shows `tests="5"`, no failure (AC-5) |
| A | `app/build.gradle` `k9mail-vendored/build.gradle` `$VM` | `c7578e97…`, `bbe105fd…` | Majors `61 61 52` |
| P | `app/build.gradle` `$VM` | `b5fd7d71…` | The searches of AC-7, run at `0c31586c`: `git grep -n "androidx.preference" -- 'app/src/main/**/*.kt'` finds nothing; `git grep -n "OnPreferenceStart" -- app/src/main` finds `MainActivity.java:106` and `:107` only |

```bash
commit73 R "core-role 1.0.0-beta01 to 1.1.0, the last pre-release leaves; baseline and tools of the story" app/build.gradle $VM
commit73 A "annotation 1.11.0 in the app and in the vendored mail module" app/build.gradle k9mail-vendored/build.gradle $VM
commit73 P "preference 1.1.0 to 1.2.1" app/build.gradle $VM
```

Expected: the commit's id, the named files only, `commit=done`.

**End of session 1:** after P's commit. An earlier end is allowed only after a commit.

### Session 2 — C, L0, L (runs 14 to 30; about 75 minutes)

`resume73 P` first. Expected: the three commits; nothing before `porcelain-end`, `index-end`, `keep-end`; `state-exit=0`; `tools=ok`; six times `work … ok`, the last "gives the committed record"; only `busy-end`.

#### C — coroutines (runs 14 to 22)

The pattern with `K=C`, `PREV=P`; blob `4b59370f…`. Then the stop rule (AC-8 (c), (d)):

```bash
grep -E '^(ctx|kotlin-w|TASK|kwarn|NEW-W|STOP)' $E/C-warnings.txt     # kotlin-warnings=33 coroutineContext-in-the-workers=0, ctx-exit=0, kwarn-exit=0; read before any mutation
inj M-1a      # then M-1b, M-2a, M-2b, M-3a, M-3b: one call each, about a minute
```

Expected each time: `APPLIED`; `exit=1`; `SET` with each class and how many of its tests passed; `RESULT M-… cases=57 failed=<1 or 3> skipped=0 matches`; `git diff -- app/src/main has 0 lines`; `restore-exit=0`; no `NOT RESTORED`. All of it goes into `mutation-log.md`.

At increment C the runs are named `M-1a`; at W `W-M-1a`, so that both logs stay.

```bash
commit73 C "coroutines 1.7.3 to 1.11.0 (core, android, test); the six mutations of U-067 run again" app/build.gradle $VM
```

#### L0 — the test of AC-9, no version change (runs 23 to 27)

By ruling 240 (1) `MainViewModelTest.kt` is changed here.

```bash
u tests $W/plan.md L0       # blob bc4f459be6f5d6c65ba093f2839251c3c2740ab2
u edit L0                   # SC-1: the BUG-005 test ends its ViewModel through the public store; blob 9e641fd5…
wm L0 C
```

```bash
gates L0 && rec L0 C        # 1222 tests
```

```bash
inj M-L0
```

```bash
inj M-VM
```

```bash
lint L0; git status --porcelain -- $VM
```

```bash
commit73 L0 "a test that the main screen collects nothing while it is stopped; the BUG-005 test through public API" app/src/test/java/com/zegoggles/smssync/activity/MainActivityFlowCollectionStopTest.kt app/src/test/java/com/zegoggles/smssync/activity/MainViewModelTest.kt
```

Expected: `tests=1222`; `RESULT M-L0 cases=2 failed=1 … matches`; `RESULT M-VM cases=10 failed=1 … matches`; nothing changed in `$VM`, and no `pub`: L0 adds no dependency (section 6). **So both tests are seen passing and failing on 2.6.2, before Lifecycle moves.**

#### L — Lifecycle (runs 28 to 30)

The pattern with `K=L`, `PREV=L0`; blob `60cbfbfd…`. Beside it:

- `MainActivityFlowCollectionStopTest` and `MainViewModelTest` pass unmodified (AC-10 (a)): `git diff --stat HEAD -- app/src/test` is empty.
- `git grep -nE "lifecycleScope|repeatOnLifecycle|viewModelScope|LifecycleObserver|OnLifecycleEvent" -- app/src/main` shows `MainActivityFlowHelper.kt`, `MainViewModel.kt`, `OAuth2WebAuthFlowHelper.kt` and a comment, and no observer (AC-10 (b); run at `0c31586c`).
- The log names the way of `androidx.core` to 1.13.1 from the tree: `savedstate-android` 1.4.0, `core-ktx`, `core` (WORK/out, `L-releaseRuntimeClasspath-tree.txt`).
- **Lint** (from the writer pass): `ObsoleteLintCustomCheck` is not among the findings; `listed in the baseline file but not found` rises by one.

```bash
commit73 L "Lifecycle 2.6.2 to 2.11.1" app/build.gradle $VM
```

### Session 3 — W (runs 31 to 44; about 70 minutes)

```bash
resume73 L
grep -m1 '^status:' sdlc/artifacts/build/change-records/CR-027-*.md; git log --oneline -1 -- sdlc/artifacts/build/change-records/CR-027-*.md
C4=sdlc/artifacts/design/contracts/CNTR-MODERNIZATION-004-backup-scheduler.md; echo "old-limit-10 $(grep -c 'WorkManager ignores it (read in 2.9.1)\.' $C4) limit-11 $(grep -c 'its own tasks share their threads with the workers' $C4)"
```

Expected: as in session 2, with L's commit; `status: implemented` and a commit; `old-limit-10 0`, `limit-11` at least 1 (today 1 and 0). Otherwise row D13: CR-027 is the orchestrator's and comes first (ruling 240 (2)).

**W.1 — AC-24 on 2.9.1, before the raise** (run 31):

```bash
u tests $W/plan.md W        # blob 56d7025f59a51abd2cf9c625ec1e9302b10d5be8
N=AC24-291; run $N $OFF $TEST --tests com.zegoggles.smssync.service.RecordedWorkStateTest
{ echo "== WorkManager 2.9.1"; tail -n 1 "$L/$N.log"; grep -hoE 'AC24 [a-z]+: WorkManager .*' $R/*RecordedWorkStateTest.xml; py $T/junit_totals.py $R; } > "$WORK/out/ac24"; cat "$WORK/out/ac24"
```

Expected: `exit=0`, three tests, and

```text
AC24 probe: WorkManager 2.9.1, state RUNNING
AC24 cancel: WorkManager 2.9.1, state at the cancel CANCELLED, after the run CANCELLED
AC24 replace: WorkManager 2.9.1, old entry gone, new entry SUCCEEDED, window lines 0
```

If the worker did not reach its upload: row D3.

**W.2 — the raise** (runs 32 to 34; capture W-0, the manifest's comment untouched):

```bash
u edit W                    # blob 990bc839…
writer W; proof W; lintev W
```

```bash
pub W
```

```bash
wm W L                      # AC-14 (f): enforced; the record serves W0 and W
```

```bash
gates W0 && rec W0 L        # 1225 tests; the comparison with L is judged by section 3 (line W)
{ echo "== WorkManager 2.12.0"; grep -hoE 'AC24 [a-z]+: WorkManager .*' $R/*RecordedWorkStateTest.xml; } >> "$WORK/out/ac24"; san "$WORK/out/ac24" $E/AC24-cancel-replace.txt; cat $E/AC24-cancel-replace.txt
```

```bash
grep -E 'coroutines|lifecycle' $E/W0-releaseRuntimeClasspath.txt      # 1.11.0 and 2.11.1 only (AC-11 (b))
```

**W.3 — the readings in the artifact the build has resolved** (no Gradle; AC-20, AC-12):

```bash
{ u aar androidx.work/work-runtime/2.12.0; unset A; A=$(command ls "$HOME"/.gradle/caches/modules-2/files-2.1/androidx.work/work-runtime/2.12.0/*/*.aar); mkdir -p "$WORK/wr"; py -c "import sys, zipfile; open(sys.argv[2], 'wb').write(zipfile.ZipFile(sys.argv[1]).read('classes.jar'))" "$A" "$WORK/wr/classes.jar"
"$JDKBIN/javap" -c -p -cp "$(cygpath -w "$WORK/wr/classes.jar")" 'androidx.work.impl.WorkDatabase$Companion' | grep -oE 'fallbackToDestructiveMigration[A-Za-z]*:\(Z?\)' | sort -u
"$JDKBIN/javap" -c -p -cp "$(cygpath -w "$WORK/wr/classes.jar")" 'androidx.work.impl.WorkDatabase_Impl$createOpenDelegate$_openDelegate$1' | grep -m1 -E 'bipush +24'; } > "$WORK/out/w-aar" 2>&1; san "$WORK/out/w-aar" $E/W-library.txt; cat $E/W-library.txt
```

Expected: the provider `androidx.startup.InitializationProvider` with the initializer of WorkManager (this backs the comment's "Verified"); a fallback line; `bipush 24`. (Both commands were tried on the artifact that is in the cache now.)

**W.4 — the stop rule** (runs 35 to 42):

```bash
grep -E '^(ctx|kotlin-w|TASK|kwarn|NEW-W|STOP)' $E/W0-warnings.txt     # 37, 0 in the workers; new are the two of MainViewModel.kt, in both variants; kwarn-exit=0
inj M-1a W-M-1a             # and M-1b, M-2a, M-2b, M-3a, M-3b, each as W-<id>
inj M-A31 W-M-A31           # ruling 239 (7): cases=3 failed=3 matches
N=W-again; run $N $OFF $TEST $(u classes INTERNALS); u suite $R | tail -n 3      # the classes on internals a second time
```

`W-again` answers U-076's R-5 (a test that fails only sometimes): one more run of the 32 classes: `RESULT suite cases=377 failed=0`.

**W.5 — the comment, and capture W-1** (runs 43 and 44):

```bash
u edit W-comment            # blob 20ca4246…
gates W && rec W W0         # here every difference is NOT-FORECAST or STOP: none is expected
cp $APKD "$WORK/end-app-debug.apk"; sha256sum "$WORK/end-app-debug.apk" | cut -c1-64; grep '^debug' $E/W-apk.txt      # the same hash
for f in merged-debug.xml merged-release.xml packaged-debug.txt packaged-release.txt; do git -c core.autocrlf=false diff --no-index --quiet -- $E/W0-$f $E/W-$f; echo "$f exit=$?"; done
lint W
```

Expected: four times `exit=0`. Otherwise `git -c core.autocrlf=true restore --worktree -- app/src/main/AndroidManifest.xml`, `gates W W-nocomment && rec W W0`, and the manifest is left out of the commit (AC-22).

**W.6 — end checks and commit** (no Gradle):

```bash
S0=$(sed -n 's/^START //p' $E/I0-start.txt)
{ for k in I0 R A P C L0 L W0 W; do echo "== $k"; grep -E ' tests=|exit=' $E/$k-cases.txt; done; echo "== test files changed"; git diff --stat $S0 -- app/src/test; git ls-files --others --exclude-standard -- app/src/test; } > $E/AC23-tests.txt
{ git log --oneline $S0..HEAD; git diff --name-only $S0 -- $CODE; git diff $S0 -- app/build.gradle k9mail-vendored/build.gradle app/src/main/AndroidManifest.xml | grep -E '^[-+]'; grep -nE "alpha|beta|rc[0-9]" app/build.gradle k9mail-vendored/build.gradle
git diff $S0 -- app/proguard-rules.pro app/lint.xml app/lint-baseline.xml gradle/wrapper gradle.properties settings.gradle build.gradle .github | wc -l; for k in R A P C L W; do echo "$k $(grep -h '^components' $E/$k-vm-proof.txt)"; done; } > "$WORK/out/W-final"; san "$WORK/out/W-final" $E/W-final.txt; cat $E/W-final.txt
commit73 W "WorkManager and work-testing 2.9.1 to 2.12.0; a test of the states it records; the six mutations and M-A31 run again" app/build.gradle app/src/main/AndroidManifest.xml $VM app/src/test/java/com/zegoggles/smssync/service/RecordedWorkStateTest.kt
```

Expected: 13 changed lines in the two build files (12 and 1), one in the manifest; three comment hits; `0`; the files of AC-22 and SC-1, nothing else.

**Hand-over to the orchestrator:** the seven commits; `WORK/end-app-debug.apk` with its SHA-256 (`W-apk.txt`); I0's debug APK is rebuilt from `START` only if a step needs it.

### 7.1 The implementation log

`implementation-log.md`, written as the work goes on. For each increment: its three records with file names, the "must hold" check, each difference with its line in section 3 or its cause by 3.7, the checksum comparison's last line, the numbers of the two warning checks and of `wm`, the component count before and after, repeats and rows that fired, the commit. Once: section 1 of this plan as AC-2's record; AC-4's findings with "unchanged"; AC-20's table with the word **none**; the forced changes (SC-1's edit, or "none"); SC-4 (shared threads). **What is not shown,** at least: a blocked network now stops a running automatic backup, which starts again later; no test covers the block of `MainActivityFlowHelper` that collects the state (F-1 covers the events); the behaviour after Android's six hours; two processor cores.

---

## 8. Decision Table

**Every row is binding. No row is a repair, and no two rows are for one run: the first that fits, from top to bottom, decides.** "The Repeat" is the step's line in 7.0. "Stop" means: restore a fault if one is applied, commit nothing, write the evidence into the log, end the session, report.

| Row | What is seen | What is done |
|---|---|---|
| **D0** | `run=STOP Gradle is in use` | The lines above it name the process. Nothing is ended. Wait until it is gone, at most 15 minutes, then the same call. Still there: ask the orchestrator |
| **D1** | `net=REFUSED` (HTTP 403 or 429 in a Gradle run) | Stop. No further online run for twelve hours. Then the increment again by 7.0 |
| **D1a** | `deps=FAILED` in an offline run (`wm`, `gates`, `inj` and the others): "Dependency verification failed", "No cached version … available for offline mode", "Could not resolve"; or `gates=STOP` for a dependency report | **Stop, never a repeat,** with the names of the files. This is what AC-14 (f) is there to find: the writer pass has not seen them. No entry is written by hand, no second writer pass without the orchestrator |
| **D2** | `net=FAULT` (a time-out, a broken connection) and the run failed | The step's Repeat, once. Again: stop |
| **D3** | **The test task has run** (there are files in `$R`), and: `lock=YES` (Robolectric's lock file), or a class without a result; or the **only** failed test is `AuthPreferencesTest.u035_…` (known timing fault, BUG-039 item 11); or `RecordedWorkStateTest` ends with "the run has not reached the gate" (AC-24: counts neither way) | The step's Repeat, once. Again: stop. The log names both runs. A run that was killed (no `BUILD` line) is row D12. No result at all because something did not compile is row D4 |
| **D4** | In any run but an `inj` run: a test fails, or the code no longer compiles, or javac warns under `-Werror` | Stop with the message, the library's source for the point, and the question whether the library or the app is meant. A javac warning is quoted word for word: AC-18 allows a fix at the call site, but no one was foreseen, so the orchestrator is asked first. **Never an edit of a test, `@Ignore`, an `-Xlint:-…`** |
| **D5a** | **At every increment, I0 included:** `ctx=BLIND`, `STOP BLIND`, `STOP did not compile` (`kwarn-exit=1`), `wm-exit=1`; `rec` and `commit73` then say `STOP the check of the compiler's warnings` | **Stop.** The check has seen nothing, and no count of it is worth anything. No other flags, no reading of the log by hand in its place |
| **D5** | A Kotlin warning names `coroutineContext` in a worker (`ctx-exit=1`), or an `inj` run says `DOES NOT MATCH` with `cases` above 0 (`NOT CONCLUSIVE`: row D12 if the run was cut off; if the fault did not compile, stop) | The remaining mutations are run, then stop (F-1). A fault that no longer fails its test is the finding "AC-6 unmet for <id>". |
| **D6** | `vm-proof-exit=1`, `also-trust` above 0 (a listed file has come with another content), `(FOREIGN)`, or an added component that belongs neither to the increment nor to its closure | Stop. The component is named with who asks for it (the tree in `WORK/out`). The file is never edited by hand |
| **D7** | Lint: a `NEW` finding; or a record without the number of entries the baseline filtered (stop: lint has not run) | About a newer version of something this story does not raise: recorded, no stop (ruling 239 (5)). Severity error or fatal, or anything else that a raise has caused: stop. No suppression, no change of a lint file. `GONE` and unmatched baseline entries are listed |
| **D8** | A `[STOP]` line; an `INV` figure that differs; `so` above 0; R8 stops on missing classes; a `NOT-FORECAST` line for which 3.7 says stop | Stop. No keep rule, no `-dontwarn` (AC-17). **A `NOT-FORECAST` line whose cause 3.7 finds in the raised family is recorded with that cause, no stop** |
| **D9** | Coverage: the gates' run fails at `:app:jacocoTestCoverageVerification` (then `rec=STOP`, and no floors are printed), or `floors-exit=1` | `py $T71/cov_floors.py app/build.gradle $JX` shows which floor. Stop: a floor is met with tests, and those need a decision. **`cov-diff` while every floor holds and every test passes:** (a) `TOTAL`, `NEW` and lines of code the app inlines from a library are recorded with the class (3.6; rulings 140, 154); (b) lines known to move by timing are recorded: `CredentialMigrationGate` 157, 164, 165, 172, 173, and in `activity` the lines of `MainViewModel`, its collector and `StatusPreference` (BUG-039, items 3 and 4); (c) any other lost line with an unchanged total, or a class with a line counter that is `GONE`: the gates' Repeat once; seen again, stop with the lines (ruling 131) |
| **D10** | `cold-meta` names a missing file | Recorded and listed, no stop: this machine's cache hides it, a cold one would not (ruling 240 (3)) |
| **D11** | `VERDICT` with `broken` above 0 or fewer parts than 12, `rec=STOP empty record`, `san=STOP`, `tool-DIFFERS`, `commit=STOP` for any other reason than the checksums (row D15) | The cause is looked for once with the same command. Still there: stop. No record is made by hand |
| **D12** | A usage limit or an interruption | 7.0, "After an interruption" |
| **D13** | A start condition of I0 or of session 3, a blob or a figure of the baseline is not as expected | Stop before the first run of the session or, for the baseline's figures, after it |
| **D14** | `work … MISSING` in `resume73` | The raw files of the last increment are gone: its gates' Repeat on the committed tree, before the next edit; I0's as well if they are missing (from a scratch clone at `START`) |
| **D15** | `pub`: `DIFFERENT` | Stop at once: the file in this machine's cache is not the published one. Nothing is deleted, nothing committed |
| | `commit=STOP the comparison of the checksums` | The lines above it say why. (`commit=STOP the additions-only proof`: row D6. `… the records of gates or wm …`: the step is made again under its next name.) A report that is missing, cut off, or of an earlier state of the file: `pub $K` again, once, and the commit again. Any other reason, or again: stop |
| | `pub`: `REFUSED` (403 or 429), so `not-asked` above 0 | The comparison for that host has ended. Recorded; the increment is not committed before the orchestrator has ruled (ruling 241 (6)). The other host's lines stay valid |
| | `pub`: `FAULT`, or `no-cached-file` | `pub $K` once more. Again: stop |
| **D16** | Anything else that is not "Expected"; so also: `clean` cannot delete a file; a tool has vanished, "bash.exe not found", a process has died without a visible reason (endpoint security) | Stop, report. No process is ended, no file deleted by other means, nothing worked around |

---

## 9. The Device Step (the orchestrator's, after the reviews)

`Pixel_9_Pro` only. Everything below was allowed on 2026-11-21 (Record 20, PO-G; ruling 239 (3)). Not allowed: a system setting, the password, any other device, `pm clear`, an uninstall. Also allowed, by ruling 240 (5): `cmd jobscheduler timeout` on the app's own job, and the main screen's extra that starts a manual backup. If anything would need the app's data cleared: stop and ask the owner. No screenshots in the repository; account names, message texts and numbers stay in `OW`.

**Helpers:** the shell block of U-083's plan, section 9a (`dt`, `mark`, `pids`, `log`, `n`, `ui`, `tap`), with the tag `U073`, and for the database its `db`, in which `python -I -X utf8 $TL76/workdb_rows.py "$d"` is replaced by `u db "$d"` (that tool does not print `MANUAL` entries). `u db` prints names, states, counts, times and the stop reason, no data, and ends with `SUMMARY user_version=<n> entries=<n>`. Tried on a made-up device with a real database of version 24: `agree=yes`. Before every reading: the device's log shows the mark. For the system's job list (U-083's `jobs` does not find jobs in a namespace):

```bash
jobs73() { "$ADB" -s $SER shell dumpsys jobscheduler | tr -d '\r' | grep -E "^ *JOB .*$PK/" > "$OW/jobs-$1.txt"; echo "jobs-$1 old=$(grep -cE '^ *JOB #' "$OW/jobs-$1.txt") new=$(grep -c 'JOB androidx.work.systemjobscheduler:' "$OW/jobs-$1.txt")"; }
bad73() { { grep -E "E AndroidRuntime *: Process: $PK[,:]" "$1"; grep -E ' WM-[A-Za-z]+ *: ' "$1" | grep -E 'IllegalArgumentException|SecurityException|ForegroundServiceStartNotAllowedException|Unable to start foreground|Could not (create|instantiate)|Invalid class'; } > "$OW/bad.txt"; echo "bad=$(wc -l < "$OW/bad.txt" | tr -d ' ')"; }
```

**IC-6's question, asked the same way after steps 4, 5 and 7:** the whole log since the mark goes into a file, `bad73 <file>` says `bad=0`. The app's own warning "foreground start not allowed; continuing without the foreground" is not among these lines; it is recorded. A worker that cannot be created is (2.6, row BUG-043), a crash of another app is not. Run on the depth check's twelve log texts: all twelve right.

**The order needs one restart, at the end.**

| Step | Do | For |
|---|---|---|
| **1. Before** | `df /data`: 1 GB free, else roll back stock-app updates first. Settings noted as text from the app's screens (auto backup, both schedules, the three data types, third-party integration, limits). `dumpsys package` : `versionCode`, `lastUpdateTime`. `cmd role get-role-holders android.app.role.SMS`. `db before`: **`user_version=20`** | all |
| **2. Install over a waiting backup** | See below; the app stays closed until its last line | IC-3 (first part), IC-5; ruling 241 (5) |
| **3. Screens** | Open the main screen and the six below it: Server, Backup, Call log, Auto backup, Advanced, Restore. Compare with the notes. The title is not under the status bar, and the last entry of each list can be reached (`androidx.core` also draws the edges). On the Backup screen change "Items per backup", leave, come back, read, put back, read | IC-4 |
| **4. A manual backup** | One SMS (`emu sms send`), "Backup" | IC-5, IC-6 |
| **5. A scheduled backup** | The same SMS has fired the content trigger; wait for `INCOMING` (its delay, at most 15 minutes after the last trigger). If it has nothing to send, that is still a run. Optional: `cmd jobscheduler run -f -n androidx.work.systemjobscheduler com.zegoggles.smssync <id>` (the option exists: read in Android 16's `JobSchedulerShellCommand`). A stop with reason 7 (the network) followed by a new start is no failure | IC-6 |
| **6. Cancel, replace, stop** | See below | IC-7 |
| **7. Restore** | See below | IC-3, IC-6 |
| **8. Restart** | See below; last | IC-8 |
| **9. After** | Test SMS deleted, settings compared with step 1, `sync`, 10 s, `emu kill` | |

**Pass, fail, not conclusive**

- **Step 2,** in this order:
  0. Still on the old build, ahead of the SMS: "Backup" by hand until the log says `nothing to backup`, so that no older message counts later; the APK's hash; a first `jobs73 before`.
  1. No backup is running. One SMS (`emu sms send`). `db before` again until `INCOMING` is `ENQUEUED`; `jobs73 before`. Expected: `user_version=20`, `old` above 0, `new=0`.
  2. **Within that minute** `install -r` of `end-app-debug.apk`. The app is not opened. `sync`. **The readings wait for the app's line `now installed version`;** if it does not come within two minutes, that is recorded and they are taken all the same. `db installed`, `jobs73 installed`. Pass: `Success`; same `versionCode`, newer `lastUpdateTime`; `user_version=24`; one entry each of `REGULAR`, `CONTENT_TRIGGER` and `INCOMING`, `INCOMING` with the `id8` of before unless it has run since; `old=0`, `new` above 0; the line `scheduleRegular: registered REGULAR (UPDATE)`; `bad=0`. Not conclusive: `INCOMING` had started before the install. This check can be made only once: the update is done.
  3. The app still closed. The package-replaced event registers `REGULAR` anew, as at every update, and it starts at once; `INCOMING` follows at its time. **The sum of the `backedUp=` figures of all runs since the SMS is judged when `INCOMING` has ended** (`SUCCEEDED` in the database). While it waits or is retried (after 30, 60, 120, 240 s), wait on, at most 15 minutes after it was due; then "not conclusive", with the job list. **Pass: the sum is 1.** 0 after `INCOMING` has ended is a lost message, 2 a doubled one: fail.
  4. A second SMS, the app still closed. Pass: an `INCOMING` run backs it up (the content trigger works in its new place).
  5. The app is opened. Fail at any point: a crash, or no `REGULAR` entry while auto backup is on.
- **Step 3.** Pass: every screen opens and shows the noted values; the change is there after coming back. Fail: otherwise.
- **Step 4.** Pass: `backup complete, backedUp=1`, "Done"; no `auth_failed` and no dialog about credentials (**this is IC-5: the old build's credentials were read**); `bad=0`. A login that fails: **stop,** only the owner enters a password.
- **Step 5.** Pass: `starting backup, type=INCOMING`, then `backup complete` or `nothing to backup`, then `Worker result SUCCESS`; `bad=0`. Not conclusive: not started 15 minutes after it was due and the job list shows it held (quota, network).

**Step 6 (IC-7).** Before each case fifteen new SMS are sent to the device (one took about 3.5 s with the login in U-089's check; how long fifteen take is not known). To keep the automatic backup away from (a) and (b), the app's incoming schedule is set to one hour and put back before (c). **After each of these two changes wait for `Worker result SUCCESS` of the `REGULAR` run that the change starts, and only then send the SMS:** the settings event registers `REGULAR` anew without a delay (`App.rescheduleJobs`), and that run would upload them.

| Case | Do | Pass | Not conclusive |
|---|---|---|---|
| (a) | "Backup"; when the button says "Stop", press it. `db cancel` | `MANUAL` is `CANCELLED`; the line `Work [ id=…, class=…, tags={ … } ] was cancelled`; `BackupWorker: run cancelled` | the run had ended |
| (b) | "Backup"; while it uploads: `am start -a android.intent.action.MAIN -n com.zegoggles.smssync/.activity.MainActivity --esa permissions android.permission.READ_SMS`. `db replace` before and after. **First look for the app's line `requesting permissions`:** without it Android has only brought the old screen forward, and the case has not begun | the old `id8` is gone, another runs and ends `SUCCEEDED`; its first line is `waiting for another backup to finish (type=MANUAL)`, unless the old run had ended by then | no `requesting permissions` line; or one `id8` only |
| (c) | Incoming schedule back at one minute, then the SMS; when `starting backup, type=INCOMING` appears, find the running job in `dumpsys jobscheduler` and `cmd jobscheduler timeout -n androidx.work.systemjobscheduler com.zegoggles.smssync <id>`. `db stop` at once, and `db stop-2` after the next start | By ruling 241 (2): the same `id8` before and after, `run_attempts` higher by one, `BackupWorker: run cancelled` and then a new start of `INCOMING` with the next attempt number (its first line can be `waiting for another backup to finish`), no `FAILED` or `CANCELLED`, no error line. `ENQUEUED` between the two lasts about a tenth of a second (run in a probe): recorded if a copy catches it. A `stop_reason` other than -256 is recorded | the run had ended; the command is refused (then "the system did not stop the run") |

**Fail** in any case: another state, or a line of priority E with the tag `SMSBackup+` that reports the stop (the `REPLACE` window of AC-24 is recorded, no failure). A case that is not conclusive is repeated once, then recorded so. **Why (b) does not press the button twice:** the second press cancels as soon as the screen shows the run. The trusted extra starts a manual backup when its permission is granted (BUG-035, still open; read in `onRequestPermissionsResult`). The fix of BUG-035 will take this way away; the record says that the step used it.

**Step 7 (IC-3, IC-6).** What a restore does to the phone: it reads up to the set number of messages from the mail folder and inserts each SMS that is not on the phone (compared by date, address and type). Messages that earlier checks deleted would come back.
1. "Items per restore" set to its smallest value, 100; call-log restore off. The list of SMS ids before: `content query --uri content://sms --projection _id` into `OW`.
2. One test SMS of step 4 deleted in the phone's messages app.
3. **Denied:** "Restore", the app's own explanation, then "Cancel" in Android's question. Pass: no crash, no restore started, the role holder is still the old one.
4. **Granted:** the same, with "Set as default". Pass: the role holder is the app while it restores (read then as well: `dumpsys package` for the grant of `RECEIVE_SMS`, hand-over 4); `RestoreWorker: finished`; "Done"; the test SMS is back; `bad=0`.
5. **Putting back.** The role holder is read again. If the app has not given it up, the old app is chosen again in Android's own question when that app is opened (not tried). The ids after, less those before, are the inserted ones: all but the test SMS are deleted in the messages app. If that is too many by hand, they stay and the record gives their number.

**Step 8 (IC-8).** `REGULAR` must have run once since step 2 (`period_count` at least 1), else wait for it. `db restart-1` twice, equal. `sync`, 10 s, `reboot`. **The app is not opened.** Two minutes after the boot: `db restart-2`.
- **First part, pass:** one periodic `REGULAR` entry, the same `id8`, the same `period_count`, `run_attempts` and `last_enqueue_ms` (so the same next run time), `generation` one higher (`scheduleBootup: registered REGULAR (UPDATE)`). Fail: otherwise. Not conclusive: two copies differ, no reading before, or a run in between.
- **Second part,** when it is due (up to the schedule's 2 hours): pass: `type=REGULAR` starts, no `Moving WorkSpec … to the foreground`, no refusal. Not conclusive: 15 minutes over, and the job list shows it held.
- **(b)** A refused foreground request is not provoked; expected "not conclusive: none happened".

Evidence: `IC3-to-IC6-emulator.txt`, `IC7-emulator.txt`, `IC8-emulator.txt`, through `sanitize.py`.

---

## 10. For the Change Record

**CR-027, before W is committed** (rulings 240 (2), 241 (3)). Place: CNTR-MODERNIZATION-004, Rule 9. Limit (10) today: "A stop by the system does not reach a `MANUAL` run in the foreground: WorkManager ignores it (read in 2.9.1). Such a run is cancelled only by "Stop" on the screen or by a `REPLACE`." It becomes:

> (10) A stop by the system does not reach a `MANUAL` run that has asked for the foreground, also when Android refused the request: WorkManager ignores it (read in 2.9.1 and 2.12.0). One stop does, with WorkManager 2.12.0. On Android 15 and later, for an app that targets that level, as this one does, the foreground services of the type `dataSync` may run for six hours in total within 24 hours while the app is off the screen; opening the app sets the time back (read in Android 15's source and documentation, not observed). When the time is used up, WorkManager stops every run in the foreground, a restore and a Skip included: the run's job is cancelled, it ends as a cancellation, the work goes back to `ENQUEUED`, the start has counted as an attempt, and the work is started again at once (run in a probe outside the app), or, if its last enqueue was only moments ago, when WorkManager's wait after that enqueue is over (read). While the app is off the screen Android refuses the foreground to that new start, and the run goes on without its notification and without the protection of a foreground service (read; run by nobody). (WorkManager 2.9.1 did not answer Android at all, and Android then ended the app; read.) Otherwise such a run is cancelled only by "Stop" on the screen, by `cancel(jobKind)` or by a `REPLACE`.

The sentence that follows limit (10) today, "Every other run is an ordinary job; a stop by the system, when it comes, cancels it and so closes its transports.", stays where it is. **Behind it,** before "**The owner's remedy:**", new:

> (11) With WorkManager 2.12.0 its own tasks share their threads with the workers, one thread for each processor core and at least two. On a phone with two cores a backup and a restore that both wait for the mail server hold both: a cancel, a stop or a new start is carried out only when one of the calls returns, and the 5 s count from then. A connect or a read ends at the latest by the time limits above; a call that has none can hold the cancel up for as long as it lasts (read; on two threads a probe outside the app saw a cancel wait for 5.4 s; not observed on a phone).

Both are the contract verification's sentences (ruling 242 (3)). **The count:** Rule 9 states none. "Ten" stands in the changelog entry v7 (twice) and in the note "Amended 2026-12-25 by CR-023 (v7)": history, all stay. CR-027's own entry says that there are eleven now.

| Fact | Rests on |
|---|---|
| A stop is ignored, also after a refusal | Read in 2.12.0: `Processor.startForeground` puts the run into its foreground map (`:202`) before it calls `startForegroundService` (`:205`), where Android refuses; `stopWork` ignores what is in that map (`:240`). 2.9.1: read for CR-023. **Run by the depth check on both versions:** a run that had asked and was refused went on at attempt 1 after a system stop; one that had never asked was stopped at once |
| Which runs | Read: `BackupWorker.kt:159`, `RestoreWorker.kt:148`; a Skip is a `BackupWorker` run |
| Android 15, target 35, six hours, off the screen, set back | Read by the depth check in Android 15's source, by the contract verification in the documentation; `app/build.gradle:25` targets 35. The default of six hours can be changed by a device maker (general knowledge) |
| WorkManager stops all of them | Read: `SystemForegroundDispatcher.onTimeout` (`:243-256`) stops every entry of that type |
| Started again at once | Run by the depth check: 23 ms after the stop, attempt 1. By the contract verification's reading WorkManager reckons the wait from the last enqueue; after a long run that is over; a run that began seconds before the time was used up waits for the rest of 30 s, doubled for each attempt |
| The new foreground is refused; the app goes on | Read: Android 15's source; `WorkerForeground.kt:47-52` |
| 2.9.1: Android ends the app | Read: no `onTimeout(int, int)` in 2.9.1; Android 15's source ends the app 10 s later; WorkManager's note on 2.10.0-alpha03 names the fix |
| Limit (11) | Read: `Configuration.kt:235`, `:242` (2.12.0). Run by the depth check, on two and on four threads. Limits (1) case (a), (3) and (6) to (9) name no such time limit (contract verification) |

Not known, and to be said in the record: what follows if Android lets the service start and refuses only its type.

**At the close:**

| Place | Today | Becomes |
|---|---|---|
| CNTR-004, "A message the mail server refuses" (two places) | "read in the class files of WorkManager 2.9.1"; the probe of the data class with 2.9.1 | "read in 2.9.1 and 2.12.0" for the first (`setFailed` keeps the output, `resetPeriodic` keeps none). The probe's figures (79, 298, 698, 696 bytes) stay as what was run with 2.9.1; added: "with 2.12.0 at most 692" (run by the contract verification: 75, 292, 692, 692) |
| CNTR-004, "One notification after a day" (three places) | "WorkManager 2.9.1's own reckoning"; "class files of WorkManager 2.9.1 and androidx.core 1.9.0"; "read in 2.9.1 for earlier stories" | The reckoning was run with 2.9.1; the formula was read again in 2.12.0. Equal retries: 2.12.0. Stopped run's result is not applied: read in 2.12.0. androidx.core is 1.13.1 at run time (section 3.1; the resolved version from `W-releaseRuntimeClasspath.txt`) |
| CNTR-004, the same bullet, limit (1): what never starts is not reported | a list without this case | add "a worker that cannot be created (WorkManager 2.12.0 records it and writes one line in the log)" |
| CNTR-004, "What the worker does when its job is cancelled" | "(Read in WorkManager 2.9.1 and 2.12.0.)" twice | stands |
| CNTR-004, "A cancel and a system stop end differently" | **X-6 of CR-018** | Its new text only if IC-7 has passed in all three cases. For the stop it says that the state `ENQUEUED` is **concluded from the attempt count and not read** (ruling 241 (2)). A case not observed is named in the sentence; another state: no X-6, a change record of its own |
| CNTR-004, changelog, entry v7 ("a stop by the system that does not reach a `MANUAL` run in the foreground") | restates limit (10) | history, stands |
| DES-014, D10, row WorkManager | "**Nothing stated** about the `SystemForegroundService` manifest entry, … `ForegroundInfo` …" | untrue: the notes of 2.10.0-alpha03 name the time-out of "data sync" foreground workers. A dated note |
| DES-014, D1, second table (transitive libraries) | "`androidx.core:core` 1.12.0, WorkManager 2.12.0" | resolved is 1.13.1, from increment L on, through `savedstate`. A dated note |
| DES-014: A16, D19 (row S4), Risk 4, PO-3 | "unknown", "possible" | "none": section 2.7. A dated note |
| DES-014: A20 | "not verifiable here" | read: `setProgress` awaits a future; the wait is cancellable |
| CNTR-003, -005, -006, -007 | no library version of this story (searched) | nothing |

**Hits of the old versions that stay,** because they are history or a snapshot: CNTR-004, Dependencies ("WorkManager 2.9.x+"); DES-MODERNIZATION-005 (three times "2.9.x+"); REQ-MODERNIZATION-005; EPIC-MODERNIZATION-006; the tables of REQ-MODERNIZATION-016; the "today" column of DES-MODERNIZATION-014, D1.

Not edited in this story, because AC-22 does not allow it, and all still true or plainly historical: `WorkManagerScheduler.kt:359`, `BackupWorkerLoopCancellationTest.kt:38`, `WorkManagerSchedulerRegularBootTest.kt:52` and `:240` name 2.9.1. **One comment is not true, and was not before:** `WorkerForeground.kt:31`, "the run continues as ordinary background work": WorkManager still counts a refused run as one in the foreground. For a follow-up.

---

## 11. Risks, Scope Concerns, Hand-Overs

### 11.1 Risks

| Risk | Likely / heavy | Met by |
|---|---|---|
| R8 stops on `androidx.window` at P | low / medium | 2.3; row D8 |
| A test that rests on internals fails in the real build though it passed outside it | low / medium | rows D3, D4; `W-again` |
| The real Room 2.7.0, sqlite and core 1.13.1 differ from the stand-ins | low / medium | increment W runs with the real ones |
| A cold cache misses checksums the writer did not see | medium / medium | `cold_meta.py`; SC-3 |
| The rate limit of Maven Central | low / medium | six writer passes; `pub` asks it for about 25 files in all, a second apart; everything else offline; rows D1, D15 |
| Inlined library code costs `worker` (one spare line), `di` (one) or `calendar` (two) its floor | low / medium | row D9: a stop, never a lower floor |
| On two cores WorkManager's tasks wait for blocked workers | low / medium | SC-4 |
| The artifacts C, L and W use were put into the cache earlier, by another build | low / high | The writer records what is there, so **`pub` compares each entry with the published checksum before the commit** (ruling 241 (6)) |
| `pub` or its guard passes something it should not | low / high | five conditions in `commit73`, twenty cases run (12.4) |
| The forecast of section 3 is wrong in a line | medium / low | 3.7: a line with a cause in the family is recorded; only the invariants stop |

### 11.2 Scope concerns, all ruled (ruling 240)

- **SC-1, option (a).** `MainViewModelTest`, "onCleared cancels viewModelScope preventing observer leak (BUG-005)", calls the private `ViewModel.clear()` by reflection; Lifecycle 2.11.1 has it under another name (`NoSuchMethodException`, run outside the build). At L0, on 2.6.2, the test comes to end its ViewModel as an activity does, through `ViewModelProvider` and `ViewModelStore.clear()`: the same two assertions, 13 lines added, 6 removed (edit `L0` in the tool), with fault M-VM. At L it passes unmodified. AC-10 (a), AC-13, AC-22 and AC-23 are read with this file as an allowed change.
- **SC-2.** CR-027 is committed by the orchestrator after L and before session 3, with the two limits of section 10. Session 3 looks for it first.
- **SC-3.** What `cold_meta.py` names is listed and left for a follow-up; no `--refresh-dependencies`. The build server starts cold, so it may fail until then.
- **SC-4.** WorkManager's tasks share threads with the workers: no change here, stated in the log and in limit (11), handed on. A way out is an executor of its own (`setTaskExecutor`).
- **SC-5.** Both ways of section 9, step 6, are allowed.
- **SC-6, now closer to the criterion's words (ruling 244 (1)).** AC-14 (f)'s enforced `:app:assembleDebug` is a run of its own, `wm`, and then come the gates.

**No new scope concern.** Nothing is open before increment R.

### 11.3 Hand-overs and follow-ups

- **Taken over and answered:** U-074, U-075, U-076, U-081, U-083, U-086, BUG-043, BUG-045, BUG-049, U-088, U-089 in 2.4 to 2.6; U-087's `SwitchingProvider` in every `apk.txt`; U-077's eight classes: no list of them is used here.
- **Follow-ups, not built** (ruling 239 (7)): the stop reason on the "run cancelled" line; an assertion of its own for O3 of `AutoBackupOffOrderTest`; a watch on the library's real retry delay.
- **New:** the needless `?: return@collect` in `MainViewModel.kt:206` and `:230`; a mutation for the second check of the backup loop, since M-1 no longer reaches the upload; Gradle 9.9.4; the three release candidates; comments that name 2.9.1; `lifecycle-livedata-core-ktx` and the other parts that only `preference` brings are unused by the app.
- **Named for this story by U-071 and U-072 and not built, because AC-22 allows no such line:** Mockito's agent (BUG-039 item 9, ruling 156), the unused `auto-service` (item 2), the eight assignments for Gradle 10 (item 1), the lint cure. They need a place.
- **Not shown by this story:** a check of the new versions against a live advisory database (U-071, SR-9); the shrunk release build started on a device (U-087, SR-3).
- **Stays elsewhere:** the TLS check on Android 11 (BUG-039 item 8); the lint baseline's stale entries (BUG-039); replacing `security-crypto` (PO-F).

---

## 12. What Was Tried, and What Is Not Verified

### 12.1 Run outside Gradle (JDK 25, Kotlin 2.4.21, Robolectric 4.18.1 offline; classes and resources of the last build)

| Run | Result |
|---|---|
| The whole suite on today's versions (control) | 1220, 0 failed, 2 skipped: as the build |
| on coroutines 1.11.0 | 1220, 0 failed |
| on that and Lifecycle 2.11.1 | 1220, **1 failed: SC-1** |
| on that and WorkManager 2.12.0, all Kotlin recompiled | 1220, 1 failed: the same |
| With the two new classes and SC-1's edit, on L and on W | **1225, 0 failed, 2 skipped**, both |
| Main and tests compiled for each state; Java with `-Werror -Xlint:unchecked` | no error; the warnings of section 3 |
| The six mutations: whole suite today; class set on C and on W | the sets of 4.2, each time |
| M-L0 and M-VM on 2.6.2 and 2.11.1; M-A31 on 2.9.1 and 2.12.0 | caught, as in 4.2 |
| 17 classes on internals, five more times on W | 197 cases each, 0 failed |
| Amendment A1: the two new classes after two changed messages and one more assertion, on today's versions, on L and on W | 5, 0 failed, each time |
| Probe of an error in the worker factory, a throwing and a self-cancelled worker, on both versions | 2.6, row BUG-043 |

### 12.2 Limits of these runs

- **`work-testing` 2.12.0 was compiled from its published source. Room 2.8.5 stood for 2.7.0, sqlite 2.6.2 for 2.5.0, core 1.9.0 for 1.13.1.** (With core 1.16.0 and the old resource classes, five tests failed on a missing `R` field; that is the stand-in's fault, a real build makes the class anew.)
- R, A and P were not tried: their artifacts are not in the cache.
- No lint and no manifest merge was run. R8 was run by the depth check and again for A1, on the last build's app classes with the libraries of C, L and W and the stand-ins above; it passed without a missing class. **For P neither R8 nor anything else was run.** The resolution was modelled (section 3).

### 12.3 Not verified

- The exact versions that Gradle resolves for the closures; the count of added components.
- The whole of `s73.sh` with the real Gradle (12.4).
- Every device step; the behaviour at Android's six-hour limit; a rollback on a device; devices with two cores.
- `cmd jobscheduler` on that device: `-n` exists for `run` and `timeout` in Android 16's source (read by the depth check); `cmd jobscheduler help` first.
- The approved requirements, designs and contracts of the domain beyond section 14 were not read again.

### 12.4 Section 7 against a stand-in for Gradle (Amendment A1)

A fresh clone of `0c31586c`; the tools and tests taken out of this file by the block of I0; each code block of section 7 as one shell call, in order (once for each amendment with its tools; for A3 in a clone of `82694214`, with copies of the developer's work folder, log and evidence as run 1 left them), to the commit of W, `resume73` after every session. In place of `./gradlew` a script that writes outputs in the shape of the last build's (tests, coverage, mappings, reports), changed at each increment as section 3 forecasts, with the libraries' own rule files in the R8 configuration, and that fails the test a fault is meant to fail only if that fault is in the source. **For A3 its compile output is that of real logs:** U-087's gate (33 `w: ` lines) for a run without `--warning-mode all`, at W with the four new ones; none of them in a run with the flag, with U-072's `wm` log. In place of `aapt2` a script that prints the matching dump. Everything else was real. One thing was added between L and W: a CR-027 made from the two sentences of section 10, which replaced today's sentence in the contract.

| Case | Result |
|---|---|
| R, A, P, C, L0, L, W0, W | each `rec=done`, `not-forecast=0 stop=0 broken=0 parts=12/12`; tests 1220, from L0 on 1222, from W0 on 1225; seven commits |
| Six mutations at C and at W; M-L0, M-VM; M-A31; `W-again` | 57 cases each, 2, 10, 3: every one `matches`; 377 cases, 0 failed |
| **L cut off in its writer pass** (exit 137), then the commands of 7.0 | `is there already`, the pass under `L-r2`, the same file. For A2 `pub` was then killed as well, after 10 of 72 files: `commit=STOP`; `pub L` again asked for the other 62, and the commit went through |
| `pub` at each of the six raises, against the real repositories | 146 files, 146 `equal`, no refusal. The entries carried the checksums of the libraries in the cache or of the published POM and module texts. One component of P was left out (`collection-ktx` 1.1.0: published with a SHA-1 only and not in this cache; the first try answered `no-cached-file` and the commit was refused, as it should be) |
| Session 3 before CR-027 | `old-limit-10 1 limit-11 0`: row D13; after it `0` and `1` |
| Planted at A, in an earlier clone: a file under `lib/` and a foreign marker | `[STOP]` and `[NOT-FORECAST]`, in both variants |
| In an earlier clone: a fault run cut off; a run name used twice | `NOT CONCLUSIVE`, then the Repeat; `run=STOP`, the fault taken out again, nothing judged |
| **`commit73`, refused** (four files added at A; a local server in place of the repositories) | no report; an empty one; `pub` killed before its first line; killed in the middle; two good lines beside the output of an older good run; a line taken out with `COMPLETE` left; an entry added after `pub`; the file's text changed after `pub`, its entries not; `pub` crashed after a good run; a wrong checksum; 429; 500; a page in place of a checksum; nothing published at all; only a `.sha1`, and no such file in the cache; at L0 the verification file changed, not named; the same, named |
| **`commit73`, accepted** | the whole comparison, four `equal`; three `equal` and one `not-published`, which is printed; L0 as planned, without a report |
| Planted in the comparison of L | 30 names gone, but `SystemForegroundService` among them: `[STOP]`, and one more library name `[NOT-FORECAST]`; `-dontobfuscate`, a `-dontwarn` for `com.fsck` and a keep rule for every class inside the section of `lifecycle-runtime`: three times `[STOP]`; a traceback in place of a part: `broken=1 parts=11/12`, exit 1 |
| An offline run that fails its dependency verification | `deps=FAILED: row D1a` |
| `bad73` on the depth check's twelve log texts | twelve right |
| `db`, `jobs73` with a stand-in for `adb` and a database of version 24 written by WorkManager 2.12.0 | `agree=yes`, `user_version=24 entries=4`; `old=1 new=2` for a list with one and two such jobs |

| A3 case | Result |
|---|---|
| The rest of I0 on the state run 1 left | `wm` 10, 9, 8; run 1's log 12, 9, 8; gates `I0-r2` with 33 warnings, both checks passed, `rec=done I0`; run 1's six files kept |
| R to W | `kotlin-warnings=33` up to L, 37 at W with four `NEW-WARNING` lines; `wm` without `NEW` or `GONE`; seven commits |
| The flag in a run that is not `wm` | `run=STOP --warning-mode hides the compiler's warnings` |
| `rec` on a gates log without a `w: ` line; one that names `coroutineContext` in `BackupWorker.kt` | `rec=STOP`, and the commit refused, both times |
| `wm` whose dependency verification fails | `deps=FAILED: row D1a`, no record |
| The commit after another writer pass without a new `wm`; with `also-trust=1` in the proof | `commit=STOP`, both |
| A new Gradle deprecation | `NEW` line, `wm-exit=0`, no stop |
| A lost rule that names `MainActivity`; one that names `SystemJobService` | `[STOP]`, both |

These runs found three faults of the amended tools, all cured before the last pass: a second `u edit L0` refused; `u packaged` gave the second action of a filter a wrong path (a false `[STOP]` at W), and `pub` looked for a renamed file of a module under a wrong name.

The whole pass of A3 was made with a shell tool that differed from the final one in the wording of two messages; the rest of I0, a blind gate and R to its commit were then run again with the final tools.

**What the stand-in cannot show:** that Gradle accepts these arguments and versions, how long a run takes, the real test, coverage, lint and R8 results, a real verification failure, or the metadata files the writer records beside the libraries. Its outputs at each increment were made from section 3, so "as forecast" there shows that the tool reads and judges the lines, not that the forecast is right. The libraries' checksums were real: `pub` compared them with the repositories.

---

## 13. Criteria, Test Strategy, Quality

### 13.1 Acceptance Criteria Mapping

| Criterion | Step and evidence |
|---|---|
| AC-1 (a) to (m) | I0: `I0-start` (b, m), `I0-gates` (a), `I0-cases` (b, c), `I0-coverage`, `-classes`, `-inventory` (d), `I0-merged-*`, `-packaged-*` (e), the three classpaths (f), `I0-kept-names`, `-configuration`, mapping in `WORK` with its name in the log (g), `I0-apk` (h, i), `I0-lint` (j), `I0-warnings` and `I0-gradle-warnings` (k), 995 components (l) |
| AC-2, AC-4 | Section 1, copied into the log; W.6 |
| AC-3 | R; W.6 |
| AC-5, AC-6, AC-7 | R, A, P |
| AC-8 | C with six mutations; the test-API changes: none |
| AC-9, IC-2 | L0; M-L0 |
| AC-10 | L; **(a) by SC-1** |
| AC-11 | W.2 to W.4 |
| AC-12 | `rec` at each; W-0 and W-1 in W.5 |
| AC-13, AC-23 | `AC23-tests.txt`; **one test file changed, by SC-1** |
| AC-14 | `writer`, `proof`, `pub`; (f) `wm`, then `gates`; SC-3, SC-6 |
| AC-15, AC-16 | `cases`, `coverage`, `compare` at each |
| AC-17, AC-18, AC-19 | `compare`, `warnings`, `gradle-warnings`, `lint`; rows D4, D5a, D7, D8 |
| AC-20 | 2.7; W.3 |
| AC-21, AC-22 | `commit73`; W.6 |
| AC-24 | F-2; W.1, W.2 |
| IC-1 | No production signature changes; forced edits: none but SC-1's test |
| IC-3 to IC-8 | Section 9 |

**Integration points.** No new production component. The versions are read by Gradle from the two module files; the new tests are found by `:app:testDebugUnitTest` in its source set; `App.getWorkManagerConfiguration()` stays the one entry to WorkManager.

**Contracts** (`integration_contracts` is empty, as the story explains): CNTR-MODERNIZATION-004 v9 approved, limits (10) and (11) of Rule 9 by CR-027 (SC-2, ruling 242); -003, -005, -006 and -007 approved, untouched.

**Standards.** REQ-MODERNIZATION-016 and the count rule of REQ-015 AC-13; no floor, no suppression, no `@Ignore`, no weaker verification.

### 13.2 Quality Attribute Coverage (ISO/IEC 25010)

| Attribute | What this plan does |
|---|---|
| Functional suitability | The whole suite after each family; mutations at C and W; the device step |
| Performance efficiency | Shared threads named (SC-4); the APK grows by unused library code only in the debug build |
| Compatibility | Constraints by the vendors' statements; the stored database and the jobs move with the update |
| Interaction capability | Every preference screen and the role question on the device; no text changes |
| Reliability | Cancel, replace and stop recorded in a test and on the device; repeated runs for tests that could fail only sometimes |
| Security | Additions-only proof; no `<trust>`, no `<also-trust>`; every added checksum compared with the published one; credentials read after the update; the origin of cached artifacts named |
| Maintainability | One family for each commit; a test through public API in place of a private name |
| Flexibility | A way back that costs no app data; the build works offline after each writer pass |

---

## 14. Artifacts Consulted

| Artifact | Path | Purpose |
|---|---|---|
| U-073, with rulings 239 to 244 | `sdlc/artifacts/build/sprints/sprint-025/U-073-runtime-libraries-latest-stable.md` | read in full |
| REQ-MODERNIZATION-016 | `sdlc/artifacts/requirements/modernization/` | criteria, constraints |
| DES-MODERNIZATION-014 | `sdlc/artifacts/design/modernization/` | S4, D1, D1a, D3, D5, D8 to D11, D16 to D19, A12, A16, A20, F-1 |
| CNTR-MODERNIZATION-004 v9 | `sdlc/artifacts/design/contracts/` | Rule 9 and the lines with versions; -003, -005, -006, -007: searched for versions |
| CR-018 | `sdlc/artifacts/build/change-records/` | X-6 |
| The three gate reports | `sdlc/artifacts/build/sprints/sprint-025/U-073/` (`plan-review.md`, `contract-verification.md`, `expert-depth-check.md`) | read in full for A1, their second pass for A2 |
| U-071 and U-072: story files, plans, logs, reviews, QA; BUG-039; decision appendix, rulings 80 to 177 | `sdlc/artifacts/build/sprints/sprint-025/`, `sdlc/artifacts/stories/`, `sdlc/artifacts/build/feasibility/U-062/` | for A3, searched as its table says; not read from end to end |
| The developer's log and I0's evidence | `sdlc/artifacts/build/sprints/sprint-025/U-073/` | read in full for A3 |
| U-067, U-071, U-072, U-074, U-076, U-083, U-086, U-089 | `sdlc/artifacts/build/sprints/sprint-02{3,5}/` | mutations and their log; tools and logs; hand-overs; the device steps; the form |
| Build files | `app/build.gradle`, `k9mail-vendored/build.gradle`, `build.gradle`, `gradle/verification-metadata.xml`, `app/proguard-rules.pro`, `app/lint.xml`, `app/lint-baseline.xml`, `app/src/main/AndroidManifest.xml` | the edits; the start state |
| Main sources | `service/` (`BackupWorker`, `RestoreWorker`, `BackupTurn`, `WorkerCancellation`, `WorkerRetry`, `WorkerForeground`), `scheduler/WorkManagerScheduler.kt`, `App.java`, `activity/` (`MainActivity`, `MainActivityFlowHelper`, `MainViewModel`, `SmsDefaultRoleHelper`), `receiver/`, `mail/BackupImapStore.java` | what the libraries touch |
| Tests | the classes of 4.2, `BackupTurnFixtures`, `LateVisibleSmsFixtures`, `AutoBackupOffSwitchTest`, `AutoBackupOffOrderTest`, `WorkManagerSchedulerRegularBootTest`, `WaitingBackupScreenTest`, `FinishedRunScreenTest`, `MainViewModelTest` | what they rest on |
| Libraries, local cache | `work-runtime` 2.9.1 and 2.12.0, `preference` 1.1.0, `lifecycle-*`, `savedstate`, `sqlite*`, `room-*`, `tracing*`, lint 32.5.2, `work-testing` 2.9.1, `room-runtime` 2.5.0, coroutines 1.7.3 and 1.11.0, Lifecycle 2.6.2 and 2.11.1, `core` 1.9.0 and 1.16.0, `core-role`, `fragment` 1.5.1 | sections 1 to 3 |
| Published text | the listings and release notes of section 1; `android.googlesource.com`: `work-testing` 2.12.0, `preference` 1.2.1, `core-role` 1.1.0, `slidingpanelayout` 1.2.0, `window` 1.0.0, `core` 1.13.1, `transition` 1.4.1, `customview` 1.1.0, `profileinstaller` 1.4.0, `room` 2.7.0, `sqlite` 2.5.0, `tracing` 1.2.0, `annotation` 1.11.0; `raw.githubusercontent.com`: coroutines, Lifecycle 2.6.2; POMs and `.module` files of the closures | the same |

---

## Verdict

**PASS.** The targets stand, the order is the design's, all scope concerns are ruled, every Blocker and Should of the gates' two rounds is answered above, every raise has its expected differences line by line, its stop rule and its records, and the commands were run from this text to the commit of W against a stand-in. **I0 goes on with run 2. Session 3 waits for CR-027.**

## Phase Completion Report
---
story_id: "U-073"
phase: "planning"
verdict: "PASS"
artifact_path: "sdlc/artifacts/build/sprints/sprint-025/U-073/plan.md"
story_status: "in-progress"
current_build_phase: "planning"
errors: []
notes: "Amendments A1 to A3. No target moved on 2026-12-26. 44 Gradle runs (one made) and 30 short dependency reports in three sessions (about 65, 75 and 70 minutes). All scope concerns ruled (240 to 244). The gates run without --warning-mode all; Gradle's own warnings come from a run of their own, which is also AC-14 (f)'s enforced build. A commit needs a whole, clean comparison of the added checksums that belongs to the verification file as it stands. CR-027 (limits (10) and (11) of CNTR-MODERNIZATION-004, Rule 9) is committed by the orchestrator before session 3. AC-20: rollback cost 'none'."
---
