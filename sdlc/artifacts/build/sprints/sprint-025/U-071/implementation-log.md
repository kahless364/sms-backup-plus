---
artifact_type: implementation-log
story_id: "U-071"
verdict: ""                        # set at S2-I14, when the story's last increment is done; sessions A to F
agent: "Developer"
timestamp: "2026-12-23T01:43:31Z"
files_changed: 0
files_created: 0
tests_added: 0
tests_passing: 879
---

# Implementation Log: U-071

Plan: `sdlc/artifacts/build/sprints/sprint-025/U-071/plan.md` (iteration 3, Amendments A1, A2, A3 with its correction).
Evidence: `sdlc/artifacts/build/sprints/sprint-025/U-071/evidence/`. Raw logs stay in the session's work folder. "Row D<n>" is
a row of the plan's section 6. Times are UTC. The log is written step by step, so a later session can resume from it.

## Session A: S2-I0, S2-I1, S2-I2

### Start conditions (evidence: `I0-start.txt`, `I0-greps.txt`, `I0-vm-counts.txt`)

- `<start>` (`START`): `2893e6a097f705142a9fff664a53065e0b705970` on `sdlc/modernization-plan`, recorded 2026-12-23T01:33:58Z.
- `C0` (authoritative `@Test` count at `<start>`): **881**. Gradle total at `<start>`: 881 (879 passed, 2 skipped, 0 failures, 0 errors).
- `@Ignore` lines: 2, the known ones (`AppTest.java:13`, `AuthPreferencesTest.java:1079`). Skipped baseline: **2**.

| Condition | Check and result |
|-----------|------------------|
| SC-1 U-067 done | `status: done`; fix commit `c12a2788` is an ancestor. New tests: class `BackupWorkerLoopCancellationTest`, additions to `RestoreWorkerIntegrationTest` and `RestoreWorkerCheckpointTest` (7 tests, 746 to 753). Mutation log: `sdlc/artifacts/build/sprints/sprint-023/U-067/evidence/mutation-log.md` |
| SC-2 U-068 done | `status: done`; `app/build.gradle:24` `minSdkVersion 24`; merged debug manifest `android:minSdkVersion="24"` once; `build.gradle:30` `reports.junitXml.required = true`; `BackupBroadcastReceiverTest.java` exists; the SDK grep finds nothing (`exit=1`); the verification file changed since U-068's start only by the maintenance commit `6739a619` (`vm-since-base-exit=0`), read as ruled (ruling 80, SC-P8) |
| SC-3 CR-015, CR-016 | both `status: implemented` |
| SC-4 start recorded | above |
| SC-5 nobody else builds | `gstate` empty (no Gradle process at all); porcelain empty on the story's paths |
| SC-6 device steps | the orchestrator's; none run here |
| SC-7 vendor pages | supplement present (`supplement-exit=0`), Q-1 to Q-17; nothing fetched |
| SC-8 order | ruled: after U-069 and U-070 (Implementation Notes, "Order"), now also after U-075, U-080, U-074, U-079 (Amendment A3) |
| SC-9 U-069, U-070 done | both `status: done`; also U-075, U-080, U-074, U-079 `done`; BUG-029 `done` |

Commits of the earlier stories and the tests each added:

| Story | Code commit | Tests added | Count after |
|-------|-------------|-------------|-------------|
| U-067 | `c12a2788` | 7 | 753 |
| U-068 | S1-I1 to S1-I7: `533e9f51`, `2aad7d70`, `853483e2`, `c8e98a7f`, `9aa84266`, `7c5e6073`, `0d490997` | 3 | 756 |
| U-069 | `d7a69974` | 15 | 771 |
| U-070 | `20035bfb`, `9d33d826` | 50 and 6 | 821, 827 |
| U-075 | `e38da720` | 18 | 845 |
| U-080 | `818ebb06` | 0 | 845 |
| U-074 | `fa01fd7a` | 19 | 864 |
| U-079 | `9d4e48bf` | 17 | 881 |

Drift since the plan's PLAN_HEAD, all as predicted: `app/build.gradle` `2 2` (`:579`, `:586`, U-069), `gradle/verification-metadata.xml`
`34 0` (`6739a619`), `code-location.md` `:28` (U-068), and 12 files under `app/src/main`: `worker/BackupTriggerWorker.kt` (U-069);
`mail/transport/MailTransport.java`, `preferences/DataTypePreferences.java`, `service/BackupItemsFetcher.java`,
`service/BackupQueryBuilder.java`, `service/LateVisibleSmsCursor.java` (U-070); `preferences/SmsBackupWindow.java` (U-070, U-079);
`service/BackupWorker.kt`, `service/RestoreWorker.kt` (U-070, U-075, U-074); `service/WorkerForeground.kt` (U-075);
`service/WorkManagerCancelCollector.kt`, `service/WorkerCancellation.kt` (U-074). Worker blobs `523c77a1…` and `1a6a6209…` as expected.
Both caches are off (`caches-on=0` twice, `gradle-opts-caches=0`). Rows D1 to D8: none fired.

### Old texts and tools (I0 steps 2, 3)

The nine tools were written with the Write tool and then compared with the plan's embedded text byte for byte: all equal, no CR
byte; `r8_check.py` has blob `dd7f88787e3694f22d730f37f4d41f72e4d26a8b` as the plan states. `oldtext_check.py`: `ALL OK`, `exit=0`
(46 entries, `I0-oldtext.txt`). The `gradlew` block's SHA-256 is `45364f3dcdb5a4a12f728c90e42c3a4f28dd0c4511527c72746feee5880ea760`.

### D1a table (AC-2; planning date 2026-11-21; source: plan section 2.1, the research and the supplement)

"At `<start>`" equals the build files (`I0-oldtext.txt`, `I0-greps.txt`). No row moved; the supplement reports no newer version
for any row (row D14 not used). MC = Maven Central `maven-metadata.xml`, GM = Google Maven `maven-metadata.xml`.

| # | Component | At `<start>` | Newest stable (published) | Source | Target | D1a rule | Increment |
|---|-----------|--------------|---------------------------|--------|--------|----------|-----------|
| 1 | Gradle wrapper | 9.5.1 `gradle/wrapper/gradle-wrapper.properties:4` | 9.9.2 (2026-11-19) | https://services.gradle.org/versions/current ; https://docs.gradle.org/9.9.2/release-notes.html | 9.9.2 | none moved | I1 |
| 2 | AGP | 9.0.1 `build.gradle:10` | 9.5.2 (2026-11-20) | GM `com/android/tools/build/gradle` ; https://developer.android.com/build/releases/agp-9-5-0-release-notes | 9.5.2 | rule 4: 9.6.0-alpha05 excluded | I3 |
| 3 | Kotlin Gradle plugin | 2.3.21 `build.gradle:14` | 2.4.21 (2026-10-08) | MC `org/jetbrains/kotlin/kotlin-gradle-plugin` ; https://kotlinlang.org/docs/releases.html | 2.4.21 | rule 4: 2.5.0-RC excluded | I5 |
| 4 | `kotlin-stdlib` | 2.3.21 `app/build.gradle:117` | 2.4.21 (2026-10-08) | MC `org/jetbrains/kotlin/kotlin-stdlib` | 2.4.21 | none | I5 |
| 5 | KSP plugin | 2.3.6 `build.gradle:17` | 2.3.14 (2026-11-13) | MC `com/google/devtools/ksp/com.google.devtools.ksp.gradle.plugin` ; https://github.com/google/ksp/releases/tag/2.3.14 | 2.3.14 | rule 5: 2.3.13 excluded | I2 |
| 6 | Hilt Gradle plugin | 2.59.2 `build.gradle:21` | 2.60.1 (2026-07-06) | MC `com/google/dagger/hilt-android-gradle-plugin` ; https://github.com/google/dagger/releases/tag/dagger-2.60.1 | 2.60.1 | none | I4 |
| 7 | `hilt-android`, `hilt-compiler` (ksp, kspTest), `hilt-android-testing` | 2.59.2 `app/build.gradle:182`, `:183`, `:187`, `:186` | 2.60.1 (2026-07-06) | MC `com/google/dagger/…` | 2.60.1 | none | I4 |
| 8 | `androidx.hilt:hilt-work`, `hilt-compiler` | 1.2.0 `app/build.gradle:184`, `:185` | 1.4.0 (2026-07-01) | GM `androidx/hilt/hilt-work` ; https://developer.android.com/jetpack/androidx/releases/hilt | 1.4.0 | none | I6 |
| 9 | JaCoCo | 0.8.14 `app/build.gradle:212` | 0.8.16 (2026-10-24) | MC `org/jacoco/org.jacoco.core` ; https://www.jacoco.org/jacoco/trunk/doc/changes.html | 0.8.16 | rule 4: 0.8.17 snapshot excluded | I12 |
| 10 | SDK Build Tools | none declared; CI `ci.yml:30` 36.0.0 | 37.0.0; AGP 9.5 minimum and default 36.0.0 | https://dl.google.com/android/repository/repository2-3.xml ; the AGP 9.5 notes | 36.0.0, unchanged | none | I13 (comments) |
| 11 | `actions/checkout` | v4 `ci.yml:17` | v7 (7.0.1) | https://github.com/actions/checkout/releases | v7 | major tag kept | I13 |
| 12 | `actions/setup-java` | v4 `ci.yml:22` | v6 (6.3.0) | https://github.com/actions/setup-java/releases | v6 | major tag kept | I13 |
| 13 | `actions/cache` | v4 `ci.yml:33`, `:41` | v6 (6.1.0) | https://github.com/actions/cache/releases | v6 | major tag kept | I13 |
| 14 | `junit:junit` | 4.13.2 `app/build.gradle:159` | 4.13.2 (2021-02-13) | MC `junit/junit` | unchanged | none | none |
| 15 | Robolectric | 4.15.1 `app/build.gradle:160` | 4.18.1 (2026-11-18) | MC `org/robolectric/robolectric` ; https://robolectric.org/compatibility_table/ | 4.18.1 | none | I7 |
| 16 | `mockito-core` | 5.18.0 `app/build.gradle:163` | 5.24.0 (2026-09-23) | MC `org/mockito/mockito-core` | 5.24.0 | none | I8 |
| 17 | Truth | 1.4.4 `app/build.gradle:161` | 1.4.5 (2025-09-10) | MC `com/google/truth/truth` | 1.4.5 | none | I9 |
| 18 | `greenmail-junit4` | 2.1.3 `app/build.gradle:173` | 2.1.15 (2026-10-25) | MC `com/icegreen/greenmail-junit4` | 2.1.15 | none | I10 |
| 19 | auto-service | 1.0 `app/build.gradle:166` | 1.1.1 (2023-06-12) | MC `com/google/auto/service/auto-service` | 1.1.1 | none | I11 |

The compatibility reading, the gaps G1 to G6 and the fallbacks are in `evidence/compatibility-record.md` (AC-3 to AC-5). No
supplied item contradicts the research (row D13 not used).

### S2-I0: baseline (AC-1; no tracked file changed, no commit)

| Run | Started | Duration | Result | Evidence |
|-----|---------|----------|--------|----------|
| VER | 01:36:57Z | 2 s | `exit=0`: Gradle 9.5.1; Daemon JVM "Compatible with Java 25 … (from gradle/gradle-daemon-jvm.properties)" | `I0-gradle-version.txt` |
| G(0) | 01:37:06Z | 166 s | `exit=0`, `BUILD SUCCESSFUL` | `I0-gates.txt`, `I0-warnings.txt` and the EV-T, EV-B files |
| L(0) | 01:40:31Z | 42 s | `exit=1` (pre-existing): 33 errors, 18 filtered by the baseline; rule IDs equal U-068 I6's file | `I0-lint.txt`, `I0-lint-ids.txt`, `I0-lint-baseline-count.txt` |
| DEP(0) release | 01:41:17Z | 10 s | `exit=0`; `TOTAL 84 MULTI 0` | `I0-deps-releaseRuntime.txt`, `I0-deps-releaseRuntime-tree.txt` |
| DEP(0) test | 01:41:30Z | 11 s | `exit=0`; `TOTAL 136 MULTI 0` | `I0-deps-debugUnitTestRuntime.txt` |
| TR(I0-probe) | 01:42:15Z | 23 s | `exit=1`: the probe does not compile (row D12, below) | `I0-probe.txt` |

- **Tests:** `files=94 tests=881 failures=0 errors=0 skipped=2`.
- **Coverage** (`I0-coverage.txt`; 18 rules, `cov-floors-exit=0`), covered/total and spare lines:

  | Package (floor) | I0 | Spare |
  |-----------------|----|-------|
  | `worker` (0.90) | 10/10 = 100 % | 1 |
  | `compat` (0.20) | 18/71 = 25.4 % | 3 |
  | `receiver` (0.50) | 39/58 = 67.2 % | 10 |
  | `scheduler` (0.60) | 137/185 = 74.1 % | 26 |
  | `activity` (0.10) | 198/1008 = 19.6 % | 97 |
  | `service` (0.70) | 1152/1316 = 87.5 % | 230 |
  | `service.exception` (0.70) | 15/19 = 78.9 % | 1 |
  | `di` (0.03) | 2/29 = 6.9 % | 1 |
  | `calendar` (0.70) | 37/50 = 74.0 % | 2 |
  | root package (0.50) | 17/29 = 58.6 % | 2 |

  Every other package is in the file. The `service` figure counts test classes that live in the same package (ruling 121).
- **Manifests:** the invariant line is `fgs=1 init=0 bbr-exported=1 bbr-action=1 minsdk=1 merged-minsdk=1` for both APKs (row D41 not used).
- **R8:** 48 kept names, nine self-mapped classes, `rules-exit=0` (all ten lines `OK`), `closure-exit=0` with 27 manifest classes in the
  mapping and `not-identity=0`; one `NOT-IN-MAPPING` line, `androidx.work.impl.background.systemalarm.UpdateProxies` (an action name);
  482 seeds and 1,780 usage entries in the contract prefixes; 28 configuration sections; R8 9.0.32, `min_api: 24`;
  the folder lists `seeds.txt` and `usage.txt` (row D98 not used).
- **APKs:** debug 536 entries, 23 dex; release 516 entries, 1 dex; `so=0` in both. Each persisted worker name appears once in the release dex.
- **Services:** three pairs; `ENTRY q4.b0` and `ENTRY v4.t` are the two coroutines interfaces.
- **Backup descriptor:** two `exclude` per APK (`credentials.xml`, `pinned_certs.xml`).
- **KSP:** 116 generated files (all variants). **javap:** majors 61, 61, 52.
- **D7 baseline:** all six counts 0 in the log and in the XML (`I0-d7.txt`).
- **Verification file:** blob `d0447c33…`; 808 components, 1,468 artifacts, 3 `<trust`, 0 `<also-trust`; SHA-256 in `I0-vm-counts.txt`.
- **android-all:** 15 instrumented jars' folders listed (`I0-android-all.txt`).
- **Warnings (debt, no error-class item):** Gradle's `propName = value` Groovy DSL deprecations (Gradle 10); javac's source/target 8 notice in
  `:k9mail-vendored`; the four Risk 9 "annotation is currently applied to the value parameter only" lines; the unrecognised
  processor options line; Conscrypt's restricted-method lines; Kotlin deprecation and "No cast needed" lines in tests.
- `git status --porcelain` after I0: this log and `evidence/` are the story's only entries.

### Probe record (plan 4.P)

- PROBE APPLYING 2026-12-23T01:42:05Z (copy of `evidence/tools/U071ProviderProbeTest.java.txt` to `app/src/test/java/com/zegoggles/smssync/mail/ssl/U071ProviderProbeTest.java`)
- PROBE removed 2026-12-23T01:42:39Z absent-ok test-porcelain-ok
- **Row D12 fired: probe unavailable.** The probe's text does not compile: `error: cannot find symbol … method getVersionStr() … class
  Provider` at its lines 32 and 37. `Provider.getVersionStr()` is not in the `android.jar` of compileSdk 35 that unit tests compile against.
  The text was not adapted and the run was not repeated. `I0-probe.txt` holds the compile error instead of probe lines. By the row, AC-12 (d) at I7
  rests on the exact-list tests and their failure messages; there is no "before" list for I7 step 8.

### Later cases of the NEW3 classes (I0 step 13; copied into `mutation-log.md` at I5)

41 cases at `<start>`: U-067's 31, none lost, and ten later ones, all from U-074 (its log, "hand-over" table, and the fixture each calls):

| Case | Class | Loop it drives | Fails under U-067 mutation |
|------|-------|----------------|----------------------------|
| R1 `doWork_imapRestore_cancelledDuringSecondImport_endsCancelledWithoutErrorLine` | `RestoreWorkerIntegrationTest` | `runImapRestoreLoop` via `doWork` (site 2) | M-2a, M-2b |
| R2 `doWork_imapRestore_cancellationFromCheckSettings_endsCancelled` | same | none (before the loop) | none |
| R3 `doWork_imapRestore_cancellationFromImport_endsCancelled` | same | site 2; the callback throws | none |
| R4 `doWork_imapRestore_cancellationFromTransportFactory_endsCancelled` | same | none (before the loop) | none |
| R5 `doWork_imapRestore_illegalStateFromImport_notCancelled_illegalState` | same | site 2; the callback throws | none |
| R6 `doWork_exceptionFromTransportFactory_notCancelled_unrecoverableFailure` | same | none (before the loop) | none |
| R7 `doWork_imapRestore_cancellationExceptionWhileActive_isIllegalStateAsToday` | same | site 2; the callback throws | none |
| R8 `doWork_imapRestore_realExceptionWhileCancelled_endsCancelledWithOneWarning` | same | site 2; the callback throws | none |
| C1 `executeRestoreWithValues_cancelledAfterThirdInsert_endsCancelledWithoutErrorLine` | `RestoreWorkerCheckpointTest` | `executeRestoreWithValues` (site 3) | M-3a, M-3b |
| C2 `executeRestoreWithValues_illegalStateFromInterceptor_notCancelled_illegalState` | same | site 3; the interceptor throws | none |

### S2-I1: Gradle wrapper 9.9.2 — STOPPED at step 4 by row D18; no commit

| Step | Started | Duration | Result | Evidence |
|------|---------|----------|--------|----------|
| 1 pre-check | 2026-12-23T01:43Z to 01:45Z | | porcelain empty on the paths; `gstate` empty | |
| 2 W1 (on 9.5.1) | 01:45:21Z | 11 s | `exit=0`; properties `2 2` (`:3` and `:4` only: the 9.9.2 checksum and URL) | `I1-wrapper-run1.txt` |
| 3 E1 | | | `LOCAL ADDITION` count 0 after the run; block re-applied; `gradlew_block.py` all `OK`, block SHA `45364f3d…ea760`; blob `63901d88…` equal to HEAD | |
| 4 VER(`I1-gradle-version-run1`) | 01:45:49Z | 7 s | `exit=0`: `Downloading https://services.gradle.org/distributions/gradle-9.9.2-bin.zip`, "Gradle 9.9.2", the Daemon JVM line citing `gradle/gradle-daemon-jvm.properties`, no loopback error | `I1-gradle-version-run1.txt` |
| 4 checksum check | 01:46Z | | **`dist-sha-match=no`: row D18, stop** | below |

**What was seen.** The step's command looks for `gradle-9.9.2-bin.zip` in the wrapper's distribution folder and hashes it. The file is not
there (`ls: cannot access … No such file or directory`), so the comparison was made with an empty value and printed `no`. No hash
was found to differ: none could be computed. The folder holds `gradle-9.9.2`, `gradle-9.9.2-bin.zip.lck` and `gradle-9.9.2-bin.zip.ok`. The five other
distributions on this machine (9.2.1, 9.5.1, 9.6.1, 9.9.1, 9.9.3) look the same: none keeps its zip. So the command would print `no` for
every version here.

**What stands for the download's integrity, and what does not.** `distributionSha256Sum` held Q-1's value before the download (step 2), and the
run succeeded. The wrapper jar in use then was the official 9.5.1 one (SHA-256 `497c8c2a…a9c7`), whose classes contain
`verifyDownloadChecksum` and the message "Verification of Gradle distribution failed" (strings read from the jar, code not analysed). This suggests that the
wrapper compared the file with the pinned value. The plan's own second check of the file has not been made and cannot be made from what is on
disk.

**What was done.** The row names this value as a stop, and ruling 65 item 3 says a check is not adapted even when the stop can only be a
false one. The checksum was not edited and nothing was downloaded by hand. The wrapper files were restored from HEAD by rows D18 and D15. All five blobs
(`gradle-wrapper.properties`, `gradle-wrapper.jar`, `gradlew`, `gradlew.bat`, `verification-metadata.xml`) equal HEAD, and porcelain on the story's paths is
empty. Steps 5 to 10 and I2 were not started.

**For the resumption (needs a plan amendment of I1 step 4 and row D18):**
- The 9.9.2 distribution is now unpacked in the wrapper's cache, so a repeated step 4 will not download again and will print no `Downloading` line.
  `I1-gradle-version-run1.txt` is the only record of that download (AC-6 (g)); a repeat of step 4 as written would overwrite it.
- Rows D15 and D18 restore `gradle-wrapper.properties` with CRLF, which `git status` then lists as modified although the content is equal
  (see Substitutions).

### Substitutions (no change of meaning)

- After the restore of rows D18 and D15, `gradle/wrapper/gradle-wrapper.properties` had HEAD's content with CRLF line endings, and porcelain listed it.
  It was restored once more with the row's own `gradlew` form (`git -c core.autocrlf=false restore --source=HEAD --worktree --`), which gives the
  LF bytes it had at `<start>` (plan L2).

- The commands of plan 4.0 are run from helper scripts in the work folder; `<k>`, `<p>` and the filters are parameters.
- `I0-probe.txt` was written by `sanitize.py` from the run's log (compile-error lines), because no probe line exists (row D12).
- `sanitize.py` is always called through a wrapper that removes the output file first and requires "written <n> lines" (observation O-30).

### Observed, not this story's

- When this log was first created, the SDLC engine changed two frontmatter lines of the story file (`updated_at`, `current_build_phase: review`).
  The developer did not touch or stage the story file. Other uncommitted document changes (CR-018 and related files) belong to other work.

### Hand-over state of session A (ended by row D18)

- Commits made: none. HEAD at the stop is `<start>`. I0's evidence, the nine tools, the compatibility record, this log and two I1 files are untracked in the
  story's folder; by the plan they go into the I1 commit.
- No probe in place, no build in progress, verification file equal to HEAD, index clean. The wrapper in effect is Gradle 9.5.1.
- Rows fired: D12 (probe unavailable), D18 (stop). Fallbacks: none. The lock-file rule (ruling 118) was not needed.

Next: I1 step 2, after the orchestrator's amendment of I1 step 4 and row D18 (resume by 4.R; LAST is START)

## Session A, resumed under Amendment A4 (ruling 127)

### Resume check (plan 4.R, 2026-12-23T02:03:56Z)

- HEAD `bcfce4a0`; `LAST` = `START` (no `U-071 S2-` commit yet). Commits since: `9bd8f37e` and `bcfce4a0`, documents only; nothing before
  `foreign-on-paths-end` or `porcelain-end`; `vm-clean-exit=0`; two `LOCAL ADDITION` lines; no probe; no build in progress; index clean.
- The first attempt's three files were renamed to `I0-probe-attempt1.txt`, `I1-wrapper-run1-attempt1.txt` and
  `I1-gradle-version-run1-attempt1.txt`: three `OK`, `attempt1-kept-exit=0` (row D105 not used).
- `dist_proof.py` (new) and the corrected `U071ProviderProbeTest.java.txt` were written with the Write tool; all ten tool blobs equal plan 4.0's list.
- VER(`resume-version`) 02:04:32Z, 2 s, `exit=0`: Gradle 9.5.1, the Daemon JVM line citing `gradle/gradle-daemon-jvm.properties`.

### Probe record, repeated (I0 step 10, start-state tree on Gradle 9.5.1)

- PROBE APPLYING 2026-12-23T02:04:35Z (copy of `evidence/tools/U071ProviderProbeTest.java.txt` to `app/src/test/java/com/zegoggles/smssync/mail/ssl/U071ProviderProbeTest.java`)
- PROBE removed 2026-12-23T02:05:19Z absent-ok test-porcelain-ok
- TR(`I0-probe`) 02:04:50Z, 28 s, `exit=0`; `I0-probe.txt` holds the eight expected lines. Row D12's second half did not fire: the "before" exists.
- What it prints: SDK 29; TLS provider `Conscrypt version 1.0`; 15 providers, among them `BC version 1.8`; enabled protocols TLSv1 to TLSv1.3; 18 enabled
  suites, 25 supported. The version text "1.0" does not identify the Conscrypt library: the cached library always reports it, so this
  record cannot show a changed Conscrypt version (plan review of A4, O-31).

### S2-I1, second attempt: Gradle wrapper 9.9.2 (AC-6)

The first attempt stopped on row D18 because its check looked for an archive that the wrapper deletes after unpacking; no differing hash was
seen. The files of that attempt are the three `-attempt1` ones. Steps 1 to 4 were repeated, because the wrapper files had been restored.

| Step | Started | Duration | Result | Evidence |
|------|---------|----------|--------|----------|
| 1 pre-check | 02:05:30Z | | porcelain empty, no build in progress | |
| 2 W1 (on 9.5.1) | 02:05:30Z | 11 s | `exit=0`; properties `:3` and `:4` only, the same two lines as in the first attempt | `I1-wrapper-run1.txt` |
| 3 E1 | | | count 0 after the run; block re-applied; `gradlew_block.py` all `OK`; blob equal to HEAD's | |
| 4 VER(`I1-gradle-version-run1`) | 02:05:58Z | 2 s | `exit=0`, Gradle 9.9.2, the Daemon JVM line, no loopback error, no `Downloading` line (as expected) | `I1-gradle-version-run1.txt` |
| 4 distribution check | 02:06Z | | `wrapper-jar-unchanged-exit=0`; eight `OK`, `ALL OK`, `proof-exit=0` | `I1-dist-proof.txt` |
| 5 W2 (on 9.9.2) | 02:06:10Z | 20 s | `exit=0` | `I1-wrapper-run2.txt` |
| 6 E1 | | | count 0 after the run; block re-applied; all `OK`; `12 0` against the generated copy; `gradlew-unchanged-exit=1` | |
| 7 VER(`I1-gradle-version`) | 02:06:42Z | 1 s | `exit=0`, Gradle 9.9.2, Daemon JVM line citing `gradle/gradle-daemon-jvm.properties`, no loopback error | `I1-gradle-version.txt` |
| 8 wrapper checks | | | jar SHA-256 `621008af…cdaf8` equals Q-2; checksum line 1, `validateDistributionUrl=true` 1; daemon criteria unchanged; `java-home-set-exit=1` | `I1-wrapper.txt` |
| 9 G(1) | 02:06:52Z | 213 s | `exit=0` (moved to the background by the tool, row D53; completion notice awaited, nothing else started) | `I1-gates.txt`, `I1-warnings.txt`, EV-T, EV-B |

**The distribution (AC-6 (g)).** The first run on the new wrapper downloaded the archive by the wrapper's own path and succeeded
(`I1-gradle-version-run1-attempt1.txt`). It was verified against `distributionSha256Sum` by the wrapper itself; this is proven by the behaviour of the same jar
and the state it left, not by a second hash of the archive. `dist_proof.py` shows that the 9.5.1 wrapper jar accepts an archive with the right sum, refuses
one with a wrong sum before unpacking it, and that the one installed 9.9.2 was completed at 01:45:55Z, inside the recorded run. **What the check rests on**
(plan review of A4, O-32): two facts come from this log's first attempt and not from the tool:
- the content of the properties file at the download: "`exit=0`; properties `2 2` (`:3` and `:4` only: the 9.9.2 checksum and URL)" (first attempt, row "2 W1");
  the repeated step 2 produced the same two lines;
- which jar did the download: "The wrapper jar in use then was the official 9.5.1 one (SHA-256 `497c8c2a…a9c7`)" (first attempt, "What stands for the
  download's integrity").

Not proven: the archive's hash was not recomputed (the archive is gone), and later changes to the unpacked files would not be seen. Checksum sources (Q-1, Q-2; fetched
2026-11-21 by the orchestrator): `https://downloads.gradle.org/distributions/gradle-9.9.2-bin.zip.sha256` and
`https://downloads.gradle.org/distributions/gradle-9.9.2-wrapper.jar.sha256` (`services.gradle.org/distributions/…` redirects there), both equal to
`https://gradle.org/release-checksums/`.

**`gradlew`.** The 9.9.2 template differs from 9.5.1's in two comment lines ("Gradle start up script" is now "gradlew start up script", "ksh Gradle" is now
"ksh gradlew"), so the file is not equal to `<start>`'s and is staged (`2 2`). The plan accepts this; the block proof is AC-6 (b)'s evidence. The block is still at
lines 117-127. **`gradlew.bat`** is the generator's (`43 13`, SHA-256 `f17917f8…db16`, not edited). Row D23: no generated properties line beyond `:3` and `:4`.

**Comparison with I0 (`I1-compare.txt`):** every line `exit=0`: manifests, kept names (both sets), seeds, usage, APK entry lists, javap, KSP list (116), cases,
JaCoCo inventory and per-class lines, totals (881, 0, 0, 2). R8: `configuration-norm` `ALL EQUAL` (28 sections), `changed=0`, services pairs equal,
27 manifest classes, `min_api: 24`. Invariant line, `so=0`, nine self-mapped classes and `backup exclude=4 sharedpref=4 credentials=2 pinned=2` as expected. The debug APK is
byte-identical to I0's; the release APK is not (4 bytes longer, equal entry list). Coverage is equal line for line (18 floors hold, `worker` 10/10).

**Warnings (debt; no error-class item).** Two deprecations are new with Gradle 9.9.2: "The Configuration.setVisible(boolean) method has been deprecated"
(removal in Gradle 11; raised while `app/build.gradle:1` applies its plugin) and "Using a Project object as a dependency notation has been deprecated"
(an error in Gradle 10; while configuring `:app`, no source line printed; the build file itself uses the string form at `:131`). The `propName = value` lines are the
known ones, printed once each. No verification entry was missing, so row D25 did not fire and VMP(1) did not run (Scope Concern 3).

**Must hold (AC-6):** gates green on Gradle 9.9.2 with AGP 9.0.1: yes. Block present and proven: yes. Jar official: yes. Daemon criteria unchanged: yes.

Commit: `U-071 S2-I1: Gradle wrapper 9.9.2 (Windows launcher block re-applied)`, 93 files listed; its id is recorded in the next entry.

### S2-I2: KSP 2.3.14 on Kotlin 2.3.21 (AC-7; G3)

I1 commit: `133f4eeabfc17ab57f969716b663d0d86599e5a8` (93 files staged, `gradlew` among them because its template changed).

| Step | Started | Duration | Result | Evidence |
|------|---------|----------|--------|----------|
| 1 E2 | | | `build.gradle` `1 1`; Kotlin lines unchanged | `I2-checks.txt` |
| VMP 1 | 02:12Z | | `rs-ok 1`, `vm-pristine-exit=0` | |
| VMP 2, WP(2) with `--refresh-dependencies` | 02:12:13Z | 219 s | `exit=1` with exactly one failed task, `:app:lintDebug` (pre-existing); no network error (moved to the background, row D53; notice awaited) | `I2-writer.txt` |
| VMP 3, proof | | | `configuration block unchanged: True`; `removed-or-altered entries: 0`; `added entries: 14` in 8 components; `proof-exit=0`; `trust=3 also-trust=0`; now 816 components, 1,482 artifacts; numstat `59 1` | `I2-vm-proof.txt`, `I2-vm-added.txt` |
| VMP 5, ENF(2) | 02:16:35Z | 11 s | `exit=0` | `I2-enforced.txt` |
| G(2) | 02:16:53Z | 144 s | `exit=0` | `I2-gates.txt`, `I2-warnings.txt`, EV-T, EV-B |
| UTD(2) | 02:19:42Z | 12 s | `exit=0`; the four tasks `UP-TO-DATE` (no debt) | `I2-uptodate.txt` |

**The one deleted text line** is the root element: Gradle 9.9.2's writer names schema `dependency-verification-1.4.xsd` where the file named `-1.3.xsd`.
The namespace, the configuration block and every entry are unchanged. By VMP step 3 the proof decides, and it passes; row D28 did not fire.

**Group review (VMP 4).**

| Group | Added | Belongs to |
|-------|-------|-----------|
| `com.google.devtools.ksp` (5) | `…ksp.gradle.plugin`, `symbol-processing-gradle-plugin`, `-api`, `-common-deps`, `-aa-embeddable`, all 2.3.14 | the raised component |
| `org.jetbrains.kotlin` (1) | `kotlin-stdlib` 2.4.0 (jar, module) | KSP's closure: named by the 2.3.14 metadata of `symbol-processing-api` and `symbol-processing-common-deps`. The declared Kotlin versions stay 2.3.21 |
| `org.jetbrains.kotlinx` (2) | `kotlinx-coroutines-core-jvm` 1.10.2 (jar, module), `kotlinx-coroutines-bom` 1.10.2 (pom) | **flagged, row D30** (not in the plan's expected groups for I2). Origin: the KSP 2.3.14 Gradle plugin's own code names `org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm:` and `1.10.2` (strings read from its cached jar; no KSP POM names it); the BOM is named by the library's module file. Kept |

No metadata-only addition from outside these groups, so the forced refresh brought in nothing else. DEP is not run at I2 (plan 2.9), so that the app's
`releaseRuntimeClasspath` is unchanged was not checked directly here; the equal APK entry lists, seeds and R8 sections show no trace of a change. The next
direct check is DEP(4).

**Comparison with I1 (decides) and I0 (`I2-compare.txt`):** every line `exit=0`, the KSP list included (116 files, G3). R8: `ALL EQUAL` against both, `changed=0`,
services pairs equal, 27 manifest classes, `min_api: 24`, `rules-exit=0`. Invariant line, `so=0`, nine self-mapped classes, majors 61, 61, 52 and the backup
descriptor as expected. The debug APK is byte-identical to I0's; the release APK's hash differs with equal size and entry list. Totals 881, 0, 0, 2. Coverage equal line for line
(18 floors hold; `worker` 10/10, `service` 1152/1316). **Warnings:** no error-class item; no new and no removed Kotlin or deprecation line against I1.

**Must hold (AC-7):** KSP tasks pass and the KSP list equals I0: yes. The reorder (row D54) did not fire. No fallback.

Commit: `U-071 S2-I2: KSP 2.3.14`, 36 files listed; its id is recorded in the next entry.

### Hand-over state of session A

- I0, I1 and I2 are complete. Rows fired in the resumed part: D53 (two backgrounded runs), D30 (one flagged group). Fallbacks: none (AC-5 "not triggered" so
  far). The lock-file rule (ruling 118) was not needed. Substitutions: none beyond the script form noted above.
- In effect: Gradle 9.9.2, KSP 2.3.14, AGP 9.0.1, Kotlin 2.3.21, Hilt 2.59.2.
- Gradle runs of session A: 8 in the first part, 11 in the resumed part (as planned: 10 and one resume VER).
- For I14: `gradle/verification-metadata.xml` now names schema 1.4 in its root element.

Next: I3 step 1 (a new session starts with 4.R)
